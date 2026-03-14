/************************************************************************
 *                                                                      *
 *            SXM_WXAGW_PROTOCOL.C                                      *
 *            ==================                                        *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Implementation of the bitstream decoder for automotive graphical  *
 *    weather.                                                          *
 *                                                                      *
 ************************************************************************/

#define DEBUG_TAG "wxagw"

#include "sxm_wxagw_internal.h"

static WxAgwService *service = NULL;

#ifdef SXM_DEBUG_PKT_METRICS
SXESDK_API uint wxagw_packets = 0;
SXESDK_API uint wxagw_bytes = 0;
#endif //#ifdef SXM_DEBUG_PKT_METRICS

/*******************************************************************************
 *
 * Function    :  send_all_products
 *
 * Description :  Send product notification(s) to application's data service 
 *                callback.
 *
 * Parameters  :  req = pointer to information pertaining to a product request
 *
 * Returns     :  nothing
 *
 * Note        :  This is used at startup and after a request is modified
 *
 ********************************************************************************/

static void send_all_products(WXAGWRequest *req)
{
    uint i, j;
    SXMMBR mbr;
    SXMIGraphwxProduct tiles[256];

    for (i = 0; i < service->graphwx.config.max_product; i++)
    {
        if (BITP(req->pset.pset, i) && service->graphwx.product_buf_map[i].start != SXM_GRAPHWX_LINK_INVAL) {
            sxm_fragged_buffer_read(service->graphwx.link_buf, service->graphwx.product_buf_map[i].start, 
                (UINT32)(service->graphwx.product_buf_map[i].maxTile * sizeof(SXMIGraphwxProduct)), (byte*)tiles);
            for (j = 0; j < service->graphwx.product_buf_map[i].maxTile; j++) {
                if (tiles[j].start != SXM_GRAPHWX_SHIFT_INVAL) {
                    //  convert graphwx mbr into external fix/float mbr
                    // then test for inclusion in request
                    sxm_graphwx_convert_mbr(&tiles[j].mbr, &mbr);
                    if (sxm_mbr_intersects(&mbr, &req->mbr))
                    {
                        req->callback(req->cx, (i << 16) | (uint)(service->graphwx.product_buf_map[i].maxTile << 8) | j);
                    }
                }
            }
        }
    }
    req->initial = 0;
}

/*******************************************************************************
 *
 * Function    :  setup_product_map
 *
 * Description :  See if any received products have timed out based on the 
 *                'valid' time of the product.  If product has timed out, remove
 *                it from NVM
 *
 * Parameters  :  none
 *
 * Returns     :  nothing
 *
 * Note        :  The statistics packets are different in AGW and M+A and we do 
 *             :  not need the special product-34 handler  
 *
 ********************************************************************************/

static BOOL setup_product_map(void)
{
    int i, j, lim;
    byte *b = service->product_map;
    WXAGWRequest *req;
    SXMIGraphwxProduct tiles[256];
    BOOL isChanged = FALSE;

    //  year and counter
    service->base_year = (UINT16)((b[1] << 8) | b[0]);
    lim = ((int)b[3] << 8) | b[2];
    b += 4;
    b[23 * 2 + 1] = 1; //Fix tile count for SXM_WX_LEGACY_STATS
    //  see if the map is the same as the saved one
    //  if pmap is zero the last cfile wasn't saved properly
    for (i = 0; i < lim && i < service->graphwx.config.max_product; i++, b += 2)
    {
        if (service->graphwx.product_buf_map[i].maxTile != b[1]) {
            int block;

            if (service->graphwx.product_buf_map[i].start != SXM_GRAPHWX_LINK_INVAL) {
                sxm_fragged_buffer_read(service->graphwx.link_buf, service->graphwx.product_buf_map[i].start, 
                    (UINT32)(service->graphwx.product_buf_map[i].maxTile * sizeof(SXMIGraphwxProduct)), (byte*)tiles);
                for (j = 0; j < service->graphwx.product_buf_map[i].maxTile; j++) {
                    if (tiles[j].start != SXM_GRAPHWX_SHIFT_INVAL) {
                        sxm_fragged_buffer_remove(service->graphwx.data_buf, tiles[j].start, NULL);
                    }
                }
                sxm_fragged_buffer_remove(service->graphwx.link_buf, service->graphwx.product_buf_map[i].start, NULL);
            }
            service->graphwx.product_buf_map[i].maxTile = b[1];
            isChanged = TRUE;

            if (service->graphwx.product_buf_map[i].maxTile == 0) {
                continue;
            }

            block = sxm_fragged_buffer_allocate(service->graphwx.link_buf, 
                (UINT32)(service->graphwx.product_buf_map[i].maxTile * sizeof(SXMIGraphwxProduct)), 0xFF, NULL);
            if (block < 0 || block > UINT16MAX) {
                PLOG_PKT("Error allocating buffer for product map. sxm_fragged_buffer_allocate returned %d", block);
                service->graphwx.product_buf_map[i].start = SXM_GRAPHWX_LINK_INVAL;
            }
            else {
                service->graphwx.product_buf_map[i].start = (UINT16)block;
            }
        }
    }

    //  now go through all the requests that are still in the initial state
    service->done_time_check = 1;
    LOCK(service->service_mutex);
    for (i = 0; i < WXAGW_MAX_REQUESTS; i++)
    {
        if ((req = service->req[i]) != NULL && req->initial)
        {
            req->flags |= WXAGW_REQUEST_FLAG_IN_USE;
            UNLOCK(service->service_mutex);
            send_all_products(req);
            LOCK(service->service_mutex);
            req->flags = (uint)(req->flags & ~((uint)WXAGW_REQUEST_FLAG_IN_USE));
        }
    }
    UNLOCK(service->service_mutex);
    return isChanged;
}

/*******************************************************************************
 *
 * Function    :  stats_packet
 *
 * Description :  Decompress and consume a received statistics packet
 *
 * Parameters  :  
 *          1  :  pkt = the compressed, raw received data
 *
 * Returns     :  nothing
 *
 * Note        :  
 *
 ********************************************************************************/

static BOOL stats_packet(SXMBitBuff *pkt)
{
    byte icf, ocf;
    uint sectionl;
    int rc;

    rc = sxm_graphwx_get_section(pkt, &icf, &ocf, &sectionl);

    if (SXM_E_OK == rc)
    {
        SKIP(16);

        (void)sxm_deflate(pkt, service->product_map, sizeof(service->product_map));
        return setup_product_map();
    }
    return FALSE;
}

static BOOL check_image_size(const SXMBitBuff *srcpkt) {
    SXMBitBuff chkpkt = *srcpkt;
    SXMBitBuff *pkt = &chkpkt;
    ushort nrows;
    ushort ncols;
    NEXT_TO(ushort, nrows, 13);
    NEXT_TO(ushort, ncols, 13);
    if (nrows > WXAGW_MAX_NROWS) {
        ERROR_PKT("Unsupported nrows (%u > %u)", nrows, WXAGW_MAX_NROWS);
        return FALSE;
    }
    if (ncols > WXAGW_MAX_NCOLS) {
        ERROR_PKT("Unsupported ncols (%u > %u)", ncols, WXAGW_MAX_NCOLS);
        return FALSE;
    }
    return TRUE;
}

/*******************************************************************************
 *
 * Function    :  sxm_wxagw_complete_au
 *
 * Description :  Process a full automotive graphical weather au.  Store data
 *                in NVM and then determine if data is of interest to the 
 *                application.  Send notification to application via callback
 *                function as necessary.
 *
 * Parameters  :  
 *          1  :  buff = pointer to the compressed, raw received data
 *          2  :  pl = amount of data received
 *          3  :  dsuser = optional, not used here
 *
 * Returns     :  nothing
 *
 * Note        :  
 *
 ********************************************************************************/

void sxm_wxagw_complete_au(byte *buff, int pl, ptr dsuser)
{
    SXMBitBuff apkt, *pkt;
    SXMIGraphwxHeader hdr;
    SXMMBR mbr;
    WXAGWRequest *req;
    uint pvn, cid;
    int rc, i;
    uint id = 0;
    uint crc;

    UNUSED_VAR(dsuser);

#ifdef SXM_DEBUG_PKT_METRICS
    // Update statistics
    wxagw_packets++;
    wxagw_bytes += (uint)pl;
#endif //#ifdef SXM_DEBUG_PKT_METRICS

    sxm_bitbuff_setup(&apkt, buff, (uint)(pl-4));
    pkt = &apkt;

    NEXT(pvn, 4);
    NEXT(cid, 4);

    if ((pvn != 1) || (cid != 0))
    {
        ERROR_PKT("Unsupported PVN (%u != 1) or CARID (%u != 0)", pvn, cid);
        return;
    }

    if (sxm_crc32_check(buff, (uint)pl, &crc) == 0)
    {
        WARN_PKT("CRC check failed. AU CRC: 0x%X", crc);
        return;
    }

    hdr.base_year = service->base_year;

    rc = sxm_graphwx_get_header(pkt, &hdr);
    if (rc != SXM_E_OK)
    {
        ERROR_PKT("Header error %d on product %d", rc, hdr.id);
        return;
    }

    //  deal with the special product first (STATS)
    //  then the generic ones (only after we have the product map)
    if  (hdr.id == SXM_WX_LEGACY_STATS)
    {
        void *b = pkt->b;
        if (stats_packet(pkt)) {
            pkt->b = b;
            id = sxm_graphwx_cfile_save_product(&service->graphwx, pkt, &hdr);
        }
    }
    else
    {
        if ((hdr.type & 1) && (!check_image_size(pkt)))
        {
            return;
        }
        id = sxm_graphwx_cfile_save_product(&service->graphwx, pkt, &hdr);
    }

    //  notification -- need to check product map bitset, and MBR
    //  but only after we have completed the initial time check

    if (id && service->done_time_check)
    {
        LOCK(service->service_mutex);
        for  (i = 0; i < WXAGW_MAX_REQUESTS; i++)
        {
            if  ((req = service->req[i]) != NULL)
            {
                req->flags |= WXAGW_REQUEST_FLAG_IN_USE;
                UNLOCK(service->service_mutex);
                if  (req->initial)
                {
                    send_all_products(req);
                }
                else if  (BITP(req->pset.pset, hdr.id))
                {
                    //  convert graphwx mbr into external fix/float mbr
                    sxm_graphwx_convert_mbr(&hdr.mbr, &mbr);
                    // then test for inclusion in request
                    if  (sxm_mbr_intersects(&mbr, &req->mbr))
                    {
                        req->callback(req->cx, (uint)id);
                    }
                }
                LOCK(service->service_mutex);
                req->flags = (uint)(req->flags & ~((uint)WXAGW_REQUEST_FLAG_IN_USE));
            }
        }
        UNLOCK(service->service_mutex);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_wxagw_check_all_requests
 *
 * Description :  Evaluates requests against previously received weather
 *                products.  This is used when new requests are made or
 *                when existing requests are modified.  This minimizes the
 *                time it takes to respond to new requests or modifications
 *                in cases where pertinent weather products have already
 *                been received.
 *
 * Parameters  :
 *          1  : callback argument
 *
 * Returns     :  nothing
 *
 * Note        :  This is called from sxm_monitor(), the same thread which 
 *                calls sxm_wxagw_complete_au().  Consider that 
 *                sxm_wxagw_complete_au is the typical method in which weather
 *                callbacks are made.
 *
 ********************************************************************************/

void sxm_wxagw_check_all_requests(void)
{
    int i;
    WXAGWRequest *req;

    /* see if system date/time is valid */
    if (sxm_time_now_utc()) {
        /* Let's see if any requests need callbacks.
           Stop the timer callback here and this function will
           no longer be called, until a new or updated request occurs */
        service->done_time_check = 1;
        /* Scan through all possible requests.  If they are new then the initial
           flag is set */
        LOCK(service->service_mutex);
        for (i = 0; i < WXAGW_MAX_REQUESTS; i++) {
            if ((req = service->req[i]) != NULL) {
                req->flags |= WXAGW_REQUEST_FLAG_IN_USE;
                UNLOCK(service->service_mutex);
                if (req->initial) {
                    send_all_products(req);
                }
                LOCK(service->service_mutex);
                req->flags = (uint)(req->flags & ~((uint)WXAGW_REQUEST_FLAG_IN_USE));
            }
        }
        UNLOCK(service->service_mutex);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_wxagw_protocol_start
 *
 * Description :  Validate and open data files related to the data service
 *
 * Parameters  :  
 *          1  :  ims = pointer to information about the data service
 *
 * Returns     :  SXM_E_PIPE = file system error
 *             :  SXM_E_NOMEM = memory allocation failed
 *             :  SXM_E_OK = storage validated and opened
 *
 * Note        :  
 *
 ********************************************************************************/

int sxm_wxagw_protocol_start(WxAgwService *ims)
{
    int rc;
    service = ims;
    //  set up the common graphwx structure;

    strcpy(service->graphwx.service, "wxagw");
    sxm_mutex_init(&service->graphwx.update_mutex, SXM_MUTEX_TYPE_REGULAR);

    service->base_year = NOW_YEAR;

    rc = sxm_graphwx_cfile_start(&service->graphwx);

    if (rc != SXM_E_OK) {
        sxm_mutex_destroy(&service->graphwx.update_mutex);
    }

	return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_wxagw_protocol_stop
 *
 * Description :  Close data files related to the data service
 *
 * Parameters  :  
 *          1  :  none
 *
 * Returns     :  nothing
 *
 * Note        :  
 *
 ********************************************************************************/

void sxm_wxagw_protocol_stop(void)
{
    if (service->graphwx.cycle)
    {
        sxm_graphwx_cfile_stop(&service->graphwx);
        service->graphwx.cycle = NULL;
    }
    sxm_mutex_destroy(&service->graphwx.update_mutex);
    if (service->graphwx.data != NULL)
    {
        sxe_free(service->graphwx.data);
    }
    service = NULL;
}

/*******************************************************************************
 *
 * Function    :  sxm_wxagw_protocol_extract
 *
 * Description :  Requests the compressed tile for a received weather product.
 *                Called after a request is checked for errors.
 *
 * Parameters  :  
 *          1  :  code = notification code for a product (received during 
 *             :  data service callback
 *          2  :  out = pointer to a SXMWxagwProduct Record which is filled in 
 *             :  by the call
 *
 * Returns     :  SXM_E_NOENT = weather product was not requested by 
 *             :  by a call to sxm_wxagw_request() or product not found or
 *             :  product has not been received yet
 *             :  SXM_E_OK = product extracted
 *             :  SXM_E_FAULT = Caller-provided pointer is NULL.
 * 
 * Note        :  
 *
 ********************************************************************************/

int sxm_wxagw_protocol_extract(uint code, SXMWxagwProduct *out)
{    
    SXMWxagwProductHeader header;
    int rc;
    if (out == NULL) {
        return SXM_E_FAULT;
    }

    rc = sxm_graphwx_extract(&service->graphwx, code,
                               (SXMWxmaProductHeader *)&header, out->packed);
    if (rc == SXM_E_OK) {
        out->header = header.header;
        if (header.header.type & 1) {
            out->raster = header.raster;
        }
        out->datalength = header.datalength;
    }
    return rc;
}


/*******************************************************************************
*
* Function    :  sxm_wxagw_protocol_extract_separate
*
* Description :  Requests the product header.
*
* Parameters  :
*          1  :  code = notification code for a product (received during
*             :  data service callback
*          2  :  header = pointer to a SXMWxagwProductHeader Record which is filled in
*             :  by the call
*          3  :  data = pointer to buffer wich is filled by packed data. If this NULL, 
*                will be extracted only header
*
* Returns     :  SXM_E_NOENT = weather product was not requested by
*             :  by a call to sxm_wxagw_request() or product not found or
*             :  product has not been received yet
*             :  SXM_E_OK = product extracted
*             :  SXM_E_FAULT = Caller-provided pointer is NULL.
*
* Note        :
*
********************************************************************************/
int sxm_wxagw_protocol_extract_separate(uint code, SXMWxagwProductHeader *header, byte *data)
{
    return sxm_graphwx_extract(&service->graphwx, code,
        (SXMWxmaProductHeader *)header, data);
}

/*******************************************************************************
*
* Function    :  sxm_wxagw_queue_callback
*
* Description :  Handler function for processing custom data service event
*
* Parameters  :
*          1  :  msgType - message type
*          2  :  msgSize - message size
*          3  :  pData   - Pointer to message data.
*
* Returns     :  nothing
*
********************************************************************************/
void sxm_wxagw_queue_callback(uint msgType, uint msgSize, void *pData)
{
    UNUSED_VAR(msgSize);
    UNUSED_VAR(pData);

    switch (msgType) {
    case WXAGW_SEND_PRODUCT_EVENT: {
        if (service != NULL) {
            sxm_wxagw_check_all_requests();
        }
        break;
    }
    default:
        break;
    }
}