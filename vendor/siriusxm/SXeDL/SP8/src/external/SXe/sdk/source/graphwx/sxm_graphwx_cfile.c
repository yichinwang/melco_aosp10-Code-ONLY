/************************************************************************
 *                                                                      *
 *            SXM_GRAPHWX_CFILE.C                                       *
 *            ===================                                       *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Common Cycle File implementation for Graphical Weather Products   *
 *                                                                      *
 ************************************************************************/

#define DEBUG_TAG "graphwx"
#define DEBUG_VAR svc->debug_level

#include "sxm_graphwx_internal.h"
#include <util/sxm_noname_internal.h>
#include <util/sxm_common_internal.h>

 /*******************************************************************************
 *
 * Function    :  map_sections
 *
 * Description :  Initializes cfile related pointers in the weather service 
 *             :  description structure
 *
 * Parameters  :  
 *          1  :  svc = description of weather service including pointers to 
 *             :  cfile file handle
 *
 * Returns     :  nothing
 *
 * Note        :  
 *
 ********************************************************************************/

static void map_sections(GraphWxService *svc)
{
    svc->product_buf_map = (GraphWXProductMapIndex *) sxm_cfile_base_section(svc->root, SECTION_PRODUCT_MAP);
    svc->link_buf = (SXMFraggedBuffer*)sxm_cfile_base_section(svc->root, SECTION_LINK);
    sxm_fragged_buffer_load_in(svc->link_buf);
    svc->data_buf = (SXMFraggedBuffer*)sxm_cfile_base_section(svc->root, SECTION_DATA);
    sxm_fragged_buffer_load_in(svc->data_buf);
}

/*******************************************************************************
 *
 * Function    :  reset_sections
 *
 * Description :  Initializes cfile related pointers when new product map is
 *                received or first time graphical weather is started
 *
 * Parameters  :  
 *          1  :  svc = description of weather service including pointers to 
 *             :  cfile file handle
 *
 * Returns     :  SXM_E_OK on success, error code otherwise
 *
 * Note        :  
 *
 ********************************************************************************/

static int reset_sections(GraphWxService *svc)
{
    int rc = SXM_E_OK;

    uint block_count = CSIZE(byte, sxm_graphwx_cfile_size(svc));


    memset(svc->data, 0, (size_t)(block_count * sizeof(SXMSector)));
    sxm_cfile_set_format(svc->root,
                         svc->service,
                         svc->config.schema_version);

    rc = sxm_cfile_add_section(svc->root, SECTION_PRODUCT_MAP, CSIZE(GraphWXProductMapIndex, svc->config.max_product));
    if (SXM_E_OK == rc)
    {
        rc = sxm_cfile_add_section(svc->root, SECTION_LINK, CSIZE(SXMIGraphwxProduct, svc->config.link_count));
    }
    if (SXM_E_OK == rc)
    {
        sxm_fragged_buffer_init(sxm_cfile_base_section(svc->root, SECTION_LINK), (UINT32)(CSIZE(SXMIGraphwxProduct, svc->config.link_count) * sizeof(SXMSector)), 128+sizeof(int), IN_BUFFER_INIT);
        rc = sxm_cfile_add_section(svc->root, SECTION_DATA, CSIZE(byte, svc->config.data_buf_size));
    }

    if (SXM_E_OK == rc)
    {
        sxm_fragged_buffer_init(sxm_cfile_base_section(svc->root, SECTION_DATA), (UINT32)(CSIZE(byte, svc->config.data_buf_size) * sizeof(SXMSector)), 512, IN_BUFFER_INIT);
        svc->root->sections[0].count = svc->config.max_product;
        memset(sxm_cfile_base_section(svc->root, SECTION_PRODUCT_MAP), 0xFF, CSIZE(GraphWXProductMapIndex, svc->config.max_product) * sizeof(SXMSector));
        map_sections(svc);
    }

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_graphwx_cfile_save_block
 *
 * Description :  commit received product to nvm
 *
 * Parameters  :  
 *          1  :  svc = description of weather service including pointers to 
 *             :  cfile file handle
 *          2  :  pkt = pointer to the raw data and description of data 
 *             :  (such as pointer to the start and end of raw data)
 *          3  :  hdr = pointer to a generic weather product header
 *          4  :  base = pointer to information about received product
 *
 * Returns     :  0 = the product was not updated (already received)
 *             :  1 = the product was updated
 *
 * Note        :  
 *
 ********************************************************************************/

int sxm_graphwx_cfile_save_block(GraphWxService *svc, SXMBitBuff *pkt, SXMIGraphwxHeader *hdr, SXMIGraphwxProduct *base)
{
    ushort sig;
    UINT32 nl = (UINT32)(pkt->e-pkt->b);
    int link = 0;

    if ((sig = sxm_crc16_calculate(pkt->b, nl)) == 0)
    {
        sig = 0xffff;
    }

// Defeat duplicate content check, if desired.
#ifndef WX_PASS_DUPLICATE_CONTENT
    if  (sig == base->sig)
    {
        DEBUG_PKT("Refresh only");
        base->issue = hdr->issue;
        base->valid = hdr->valid;
        return 0;       //  just a refresh
    }
#endif

    LOCK(svc->update_mutex);

    if (base->start != SXM_GRAPHWX_SHIFT_INVAL) {
        sxm_fragged_buffer_remove(svc->data_buf, base->start, NULL);
    }
    link = sxm_fragged_buffer_write(svc->data_buf, pkt->b, nl, NULL);
    if (link < 0) {
        PLOG_PKT("No memory to save tile");
        UNLOCK(svc->update_mutex);
        return 0;
    }
    base->start = (UINT32)link;
    base->type = hdr->type;
    base->length = nl;
    base->sig = sig;
    memcpy(&base->mbr, &hdr->mbr, sizeof(SXMIGraphwxMBR));
    base->issue = hdr->issue;
    base->valid = hdr->valid;

    UNLOCK(svc->update_mutex);
    return 1;
}

/*******************************************************************************
 *
 * Function    :  sxm_graphwx_cfile_save_product
 *
 * Description :  examine received product and commit to nvm if it is an update
 *                or is new
 *
 * Parameters  :  
 *          1  :  svc = description of weather service including pointers to 
 *             :  cfile file handle
 *          2  :  pkt = pointer to the raw data and description of data 
 *             :  (such as pointer to the start and end of raw data)
 *          3  :  hdr = pointer to a generic weather product header
 *
 * Returns     :  0 = the product was not updated, or simply refreshed
 *             :  (product << 16) | index = the product was updated
 *
 * Note        :  
 *
 ********************************************************************************/

uint sxm_graphwx_cfile_save_product(GraphWxService *svc, SXMBitBuff *pkt, SXMIGraphwxHeader *hdr)
{
    SXMIGraphwxProduct tiles[256];
    uint id = hdr->id;
    uint i;
    uint ret = 0;
    
    //see if product definition has been received 
    if  (svc->product_buf_map[id].start == SXM_GRAPHWX_LINK_INVAL)
    {
        DEBUG_PKT("Product %d has no stats allocation", hdr->id);
        return 0;
    }

    sxm_fragged_buffer_read(svc->link_buf, svc->product_buf_map[id].start, (UINT32)(svc->product_buf_map[id].maxTile * sizeof(SXMIGraphwxProduct)), (byte*)tiles);
    for (i = 0; i < svc->product_buf_map[id].maxTile; i++) {
        if (tiles[i].start != SXM_GRAPHWX_SHIFT_INVAL) {
            if (memcmp(&tiles[i].mbr, &hdr->mbr, sizeof(SXMIGraphwxMBR)) == 0)
            {
                DEBUG_PKT("Update %d[%d]", hdr->id, i);
                if (sxm_graphwx_cfile_save_block(svc, pkt, hdr, &tiles[i]) == 1)
                {
                    ret = ((uint)hdr->id << 16) | ((uint)svc->product_buf_map[id].maxTile << 8) | i;
                    sxm_fragged_buffer_replace(svc->link_buf, svc->product_buf_map[id].start, (UINT32)(i * sizeof(SXMIGraphwxProduct)), (byte*)&tiles[i], sizeof(SXMIGraphwxProduct), NULL);
                }
                break;
            }
        }
    }
   
    if  (i == svc->product_buf_map[id].maxTile)
    {
        SXMIGraphwxProduct *tile = NULL;
        for (i = 0; i < svc->product_buf_map[id].maxTile; i++) {
            if (tiles[i].start == SXM_GRAPHWX_SHIFT_INVAL) {
                tile = &tiles[i];
                break;
            }
        }
        if  (tile == NULL)
        {
            int j;
            DEBUG_PKT("Product %d overflow (of %d)", hdr->id, svc->product_buf_map[id].maxTile);

            DEBUG_PKT("Trying to insert product at %d %d %d %d",
                      hdr->mbr.ll_lon, hdr->mbr.ll_lat, hdr->mbr.ur_lon, hdr->mbr.ur_lat);
            for  (j = 0; j < svc->product_buf_map[id].maxTile; j++)
                DEBUG_PKT("%2d: %d %d %d %d", j,
                    tiles[i].mbr.ll_lon, tiles[i].mbr.ll_lat, tiles[i].mbr.ur_lon, tiles[i].mbr.ur_lat);
        }
        else
        {
            //new product received 
            DEBUG_PKT("Save %d", hdr->id);
            if (sxm_graphwx_cfile_save_block(svc, pkt, hdr, tile) == 1)
            {
                ret = ((uint)hdr->id << 16) | ((uint)svc->product_buf_map[id].maxTile << 8) | i;
                sxm_fragged_buffer_replace(svc->link_buf, svc->product_buf_map[id].start, (UINT32)(i * sizeof(SXMIGraphwxProduct)), (byte*)tile, sizeof(SXMIGraphwxProduct), NULL);
            }
        }
    }

    return ret;
}

/*******************************************************************************
 *
 * Function    :  sxm_graphwx_convert_mbr
 *
 * Description :  convert mbr to format used by application
 *
 * Parameters  :  
 *          1  :  in  = pointer to mbr as received over the air
 *          2  :  out = pointer to structure that will hold converted mbr
 *
 * Returns     :  nothing
 * 
 * Note        :  
 *
 ********************************************************************************/

void sxm_graphwx_convert_mbr(SXMIGraphwxMBR *in, SXMMBR *out)
{
#if SXM_USE_FIX
    out->ll.lon = sxm_fix_div(sxm_fix_int(in->ll_lon), sxm_fix_int(100));
    out->ll.lat = sxm_fix_div(sxm_fix_int(in->ll_lat), sxm_fix_int(100));
    out->ur.lon = sxm_fix_div(sxm_fix_int(in->ur_lon), sxm_fix_int(100));
    out->ur.lat = sxm_fix_div(sxm_fix_int(in->ur_lat), sxm_fix_int(100));
#else
    out->ll.lon = (SXMFLOAT)in->ll_lon/100.0f;
    out->ll.lat = (SXMFLOAT)in->ll_lat/100.0f;
    out->ur.lon = (SXMFLOAT)in->ur_lon/100.0f;
    out->ur.lat = (SXMFLOAT)in->ur_lat/100.0f;
#endif
}

/*******************************************************************************
 *
 * Function    :  sxm_graphwx_extract
 *
 * Description :  Retrieves the raw data of a received weather product.
 *
 * Parameters  :  
 *          1  :  svc = description of weather service including pointers to 
 *             :  cfile file handle
 *          2  :  code = notification code for a product (received during 
 *             :  data service callback
 *          3  :  header = pointer to structure with data header
 *          4  :  out = pointer to structure that will be populated with raw 
 *             :  data
 *
 * Returns     :  SXM_E_OK = success
 *             :  SXM_E_NOENT = product definition has not been received or
 *             :  requested product has not been received
 *             :  SXM_E_STATE = service has not been started
 *             :  SXM_E_FAULT = Caller-provided pointer is NULL.
 * 
 * Note        :  
 *
 ********************************************************************************/

int sxm_graphwx_extract(GraphWxService *svc, uint code, SXMWxmaProductHeader *header, byte* data)
{
    int pid = (int)(code >> 16);
    uint ix = code & 0xff;
    SXMIGraphwxProduct base;
    SXMBitBuff apkt;
    uint data_shift = 0;    
    if (svc == NULL) 
    {
        return SXM_E_STATE;
    }    

    if (header == NULL) 
    {
        return SXM_E_FAULT;
    }

    LOCK(svc->update_mutex);

    //see if product definition has been received 
    if (svc->product_buf_map[pid].start == SXM_GRAPHWX_LINK_INVAL || ix >= svc->product_buf_map[pid].maxTile)
    {
        DEBUG_PKT("Product %d has no stats allocation", pid);
        UNLOCK(svc->update_mutex);
        return SXM_E_NOENT;
    }
    sxm_fragged_buffer_read_shift(svc->link_buf, svc->product_buf_map[pid].start, (UINT32)(sizeof(SXMIGraphwxProduct) * ix), sizeof(SXMIGraphwxProduct), (byte*)&base);

    //guard against a premature request of a product
    if (base.start == SXM_GRAPHWX_SHIFT_INVAL)
    {
        DEBUG_PKT("Product %d was requested but not received.", pid);
        UNLOCK(svc->update_mutex);
        return SXM_E_NOENT;
    }

    //  convert the product into the external representation
    //  populate the "out" structure with necessary information such as the
    //  start pointer and end pointer of data received
    header->header.type = base.type;
    header->header.id = (ushort)pid;
    header->header.issue = base.issue;
    header->header.valid = base.valid;

    sxm_graphwx_convert_mbr(&base.mbr, &header->header.mbr);

    //  expand raster header, if present (updates pkt as well)
    if  (header->header.type & 1)
    {
        byte header_raw[SXM_GRAPHWX_MAX_RASTER_HEADER_BYTE];    //20 is max of raster header size
        if (base.length < SXM_GRAPHWX_MIN_RASTER_HEADER_BYTE) {  //4 is minimum of raster header size
            UNLOCK(svc->update_mutex);
            return SXM_E_NOENT;
        }
        sxm_fragged_buffer_read(svc->data_buf, base.start, MIN(SXM_GRAPHWX_MAX_RASTER_HEADER_BYTE, base.length), header_raw);
        sxm_bitbuff_setup(&apkt, header_raw, SXM_GRAPHWX_MAX_RASTER_HEADER_BYTE);
        sxm_graphwx_get_raster(&apkt, (SXMIGraphwxRaster *)&header->raster);
        data_shift = (uint)(apkt.b - apkt.ob);
    }

    header->datalength = base.length - data_shift;


    if (data != NULL) {
        //copy the raw data to the "out" structure
        sxm_fragged_buffer_read_shift(svc->data_buf, base.start, data_shift, header->datalength, data);
    }

    UNLOCK(svc->update_mutex);
    return SXM_E_OK;
}

 /*******************************************************************************
 *
 * Function    :  sxm_graphwx_cfile_start
 *
 * Description :  Validate and open data files related to the data service
 *
 * Parameters  :  
 *          1  :  svc = description of weather service including pointers to 
 *             :  cfile file handle
 *
 * Returns     :  SXM_E_OK = success
 *             :  SXM_E_NOMEM = memory allocation failed
 *             :  SXM_E_PIPE = files system error
 * 
 * Note        :  
 *
 ********************************************************************************/

int sxm_graphwx_cfile_start(GraphWxService *svc)
{
    int rc = SXM_E_OK;
    SXMCFileValidationResult validationResult = SXM_CFILE_INVALID;

    svc->cycle = sxm_cfile_open_validated(svc->service,
                                          GRAPHWX_CFILE_NAME,
                                          (size_t)sxm_graphwx_cfile_size(svc),
                                          (ptr*)&svc->data, svc->service,
                                          svc->config.schema_version,
                                          &validationResult, &rc);
    if (NULL != svc->cycle)
    {
        svc->root = (SXMCFileRootBlock *)(void*)svc->data;

        if (SXM_CFILE_FULLY_VALID != validationResult)
        {
            rc = reset_sections(svc);
            if (SXM_E_OK == rc)
            {
                if (SXM_CFILE_NOT_INITIALIZED == validationResult)
                {
                    DEBUG_PKT("Created CFile");
                }
                else
                {
                    WARN_PKT("Reset CFile");
                }

                rc = sxm_cfile_secure_all(svc->cycle, svc->root, NULL);
                if (SXM_E_OK == rc)
                {
                    DEBUG_PKT("Saved CFile to correct corruption");
                }
                else
                {
                    ERROR_PKT("Failed to save CFile (%s)", sxm_sdk_format_result(rc));
                }
            }
            else
            {
                ERROR_PKT("Failed to reset CFile (%s)", sxm_sdk_format_result(rc));
            }
        }

        if (SXM_E_OK == rc)
        {
            /* Set the pointers within svc to point at the allocated sections */
            map_sections(svc);
        }
        else
        {
            /* Cleanup */
            sxe_free(svc->data);
            svc->data = NULL;

            sxm_cfile_close(svc->cycle, NULL);
            svc->cycle = NULL;
        }
    }
    else
    {
        ERROR_PKT("Failed to load CFile (%s)", sxm_sdk_format_result(rc));
    }

    return rc;
}


uint sxm_graphwx_cfile_size(GraphWxService *svc) {
    uint block_count = SXM_CSECTORCNT(SXMCFileRootBlock) +
        CSIZE(GraphWXProductMapIndex, svc->config.max_product) +
        CSIZE(SXMIGraphwxProduct, svc->config.link_count) +
        CSIZE(byte, svc->config.data_buf_size);
    return (uint)(block_count * sizeof(SXMSector));
}

/*******************************************************************************
 *
 * Function    :  sxm_graphwx_cfile_stop
 *
 * Description :  Closes cfile associated with automotive or marine graphical
 *                weather data service.
 *
 * Parameters  :  
 *          1  :  svc = description of weather service including pointers to 
 *             :  cfile file handle
 *
 * Returns     :  nothing
 * 
 * Note        :  Called when data service is being turned off by application
 *
 ********************************************************************************/

void sxm_graphwx_cfile_stop(GraphWxService *svc)
{
    sxm_cfile_shutdown(svc->cycle, svc->root);
}

