/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_wxalerts_protocol.c
 * \author Leslie French, Alexander Pylchagin
 * \date 8/20/2013
 *
 * Implementation of the bitstream decoder for W/S Alerts
 *
 ******************************************************************************/

#define DEBUG_TAG "wxalerts"

#include <ctype.h>
#include "sxm_wxalerts_internal.h"

/* Special debug macros */
#define SXM_WXALERTS_LOG_AU_PACKET(_carId, _size) \
    DEBUG_PKT("Incoming AU (CARID: %u, Size: %u)", (uint)(_carId), (uint)(_size))

#define SXM_WXALERTS_LOG_ALERT_MESSAGE_AU(_carId, _auct, _autot, _state, _lang, _ver) \
    DEBUG_PKT("Alert Message AU %u/%u (CARID: %u, STATEFLAG: %u, STATE: %u, LANG: %u, STVER: %u)", \
              (uint)(_auct), (uint)(_autot), (uint)(_carId), (uint)((_state) >> WXA_STATE_BITLEN), \
              (uint)((_state) & 0x7F), (uint)(_lang), (uint)(_ver))

#define SXM_WXALERTS_LOG_ALERT_MESSAGE_DATA_COMPLETE(_carId, _state, _lang, _ver, _msgsig, _acode, _stime, _rtime) \
    EVENT_PKT("PROCESSED ALERT MESSAGE " \
              "(CARID: %u, STATE: %u, LANG: %u, VERSION: %u, MSGSIG: %u, ACODE: %u, STIME: %u, RTIME: %u)", \
              (uint)(_carId), (uint)(_state), (uint)(_lang), (uint)(_ver), (uint)(_msgsig), (uint)(_acode), \
              (uint)(_stime), (uint)(_rtime))

#define SXM_WXALERTS_LOG_METADATA_AU(_updateCarId, _fileName) \
    DEBUG_UPD("Received metadata (CARID: %u, FILE: %s)", (uint)(_updateCarId), (_fileName))

#define SXM_WXALERTS_LOG_RFD_DATA_AU(_carId, _size) \
    DEBUG_UPD("Added RFD packet (CARID: %u, Size: %u)", (uint)(_carId), (_size))

/** A pointer to the service structure for WxAlerts.
 */
static WxaService *service = NULL;

#ifdef SXM_DEBUG_PKT_METRICS
/**
 * \name Protocol statistics
 * The following two items HAVE to be here in the global namespace
 * (and not in the service struct) as they're referenced by a stats
 * macro over in CLIList.c
 * @{
 */
/** Number of processed access units */
SXESDK_API uint wxalerts_packets = 0;
/** Number of processed  bytes within processed access units */
SXESDK_API uint wxalerts_bytes = 0;
/** @} */
#endif //#ifdef SXM_DEBUG_PKT_METRICS

/************************************************************************
 *                                                                      *
 *            Private Predefinitions                                    *
 *            ======================                                    *
 *                                                                      *
 ************************************************************************/
static SXMResultCode wxa_cfile_init(WxaService *s);

static void wxa_cfile_uninit(WxaService *s);

static SXMResultCode wxa_cfile_au_append(WxaService *s,
                               const WxaAUHeader *hdr,
                               const WxaPacket *wxapacket,
                               byte *au_id);

static void wxa_cfile_coll_release(WxaService *s,
                                   WxaCFileAUCollection *coll);

static SXMResultCode wxa_cfile_coll_restart(WxaService *s,
                                  WxaCFileAUCollection *coll,
                                  const WxaAUHeader *hdr,
                                  const WxaPacket *wxapacket);

static SXMResultCode wxa_cfile_coll_parse(WxaService *s,
                                const WxaCFileAUCollection *coll);

static SXMResultCode wxa_cfile_coll_parse_all(WxaService *s);

static void wxa_handle_completed_packet(WxaService *s, SXMBitBuff *pkt,
                                        byte *buff, uint pl);

static SXMResultCode wxa_handle_meta_packet(WxaService *s, SXMBitBuff *pkt,
                                            WxaPacket *wxapacket);

static SXMResultCode wxa_au_message_payload_handle(WxaService *s, SXMBitBuff *pkt,
                                         WxaPacket *wxapacket);

static SXMResultCode wxa_au_header_parse(WxaService *s,
                               SXMBitBuff *pkt, WxaAUHeader *hdr);

static SXMResultCode wxa_au_header_store(WxaService *s,
                               const WxaAUHeader *hdr,
                               WxaPacket *wxapacket,
                               WxaCFileAUCollection **coll_new,
                               WxaCFileAUCollection **coll_old);

static SXMResultCode wxa_msg_elem_has_intersection(WxaDB *db,
                                         const WxaAUHeader *hdr,
                                         const WxaMsgElem *elem,
                                         const SXMMBR *mbr);

static SXMResultCode wxa_msg_store(WxaService *s, const WxaProtocolMsg *msg,
                         const WxaCFileAUCollection *coll,
                         const WxaAUHeader *hdr);

static SXMResultCode wxa_msg_parser(WxaService *s, SXMBitBuff *pkt,
                          const WxaCFileAUCollection* coll,
                          const WxaAUHeader *hdr);

static void wxa_msg_elem_destroy(WxaMsgElem *elem, ushort count);

static void wxa_msg_destroy(WxaMsg *msg);

static const WxaMessageTable* wxa_au_header_table(const WxaAUHeader *hdr,
                                                  ushort tid);

static byte wxa_au_header_param_size(const WxaAUHeader *hdr, ushort tid);

static void wxa_collection_clean_messages(WxaCollection *collection,
                                          const WxaCFileAUCollection *coll);

static SXMResultCode wxa_collection_add_msg(WxaCollection *collection, WxaMsg *msg);

static void wxa_protocol_rfd_clean(WxaService *s);

/***************************************************************************//**
 * Initializes service's c-file.
 *
 * \param[in]  s  Pointer to the WxAlerts Service information.
 *
 * \retval  SXM_E_OK        Initialized successfully.
 * \retval  SXM_E_NOMEM     Memory could not be allocated to load the c-file.
 *
 ******************************************************************************/
static SXMResultCode wxa_cfile_init(WxaService *s)
{
    SXMResultCode rc;

    ENTER_API("s: %p", s);

    // Allocate memory for the data
    s->cfile.data = (WxaDynamicData *)sxe_calloc(1U, sizeof(*s->cfile.data));
    if (!s->cfile.data) {
        PLOG_PAL("WxaDynamicData allocation failed");
        rc = SXM_E_NOMEM;
        wxa_cfile_uninit(s);// Just in case for future use call do uninit
    }
    else  {
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    return rc;
}

/***************************************************************************//**
 * Releases all resources allocated for the c-file data
 *
 * \param[in]  s  Pointer to the WxAlerts Service information.
 *
 ******************************************************************************/
static void wxa_cfile_uninit(WxaService *s)
{
    ENTER_API("s: %p", s);

    if (s->cfile.data) {
        sxe_free(s->cfile.data);
        s->cfile.data = NULL;
    }

    LEAVE_API("");

    return;
}

/***************************************************************************//**
 * Find the empty AU and put the AU into the CFile.
 *
 * \param[in] s  Pointer to the WxAlerts Service information.
 * \param[in] hdr Parser AU header
 * \param[in] wxapacket AU data
 * \param[out] au_id found empty AU slot in case of success
 *
 * \retval  SXM_E_OK  in case of success.
 * \retval  SXM_E_NOMEM  There is no more empty slots
 *
 ******************************************************************************/
static SXMResultCode wxa_cfile_au_append(WxaService *s,
                                         const WxaAUHeader *hdr,
                                         const WxaPacket *wxapacket,
                                         byte *au_id)
{
    byte au_iter;
    SXMResultCode rc = SXM_E_NOMEM;

    // Find the empty AU
    for (au_iter = 0;
         (au_iter < WXA_CFILE_AU_SEC_COUNT) && (rc != SXM_E_OK);
         ++au_iter)
    {
        if (WXA_CFILE_AU_IS_EMPTY(&s->cfile.data->p0.hdr[0], au_iter))
        {
            *au_id = au_iter;
            rc = SXM_E_OK;
        }
    }
    if (rc == SXM_E_OK)
    {
        // To avoid redundant header parser the UA within CFile
        // doesn't have as much data as header requires in full bytes.
        // Additions offset in bits is kept by the header to let
        // AU payload parser take it into account at the beginning
        // of the parsing process.
        WxaCFileAU *au = &s->cfile.data->p2.au[*au_id];
        const uint header_bytelen = hdr->offset / SXM_ARCH_BITS_IN_BYTE;
        au->header = *hdr;
        au->header.offset = hdr->offset % SXM_ARCH_BITS_IN_BYTE;
        au->crc = wxapacket->crc;
        au->size = wxapacket->len - header_bytelen;
        memcpy(au->data,
               wxapacket->buff + header_bytelen,
               (size_t)au->size);
        WXA_CFILE_AU_USE(&s->cfile.data->p0.hdr[0], *au_id);
    }

    return rc;
}

/***************************************************************************//**
 * Releases whole collection including attached AUs
 *
 * \param[in] s  Pointer to the WxAlerts Service information.
 * \param[in] coll Active AU collection
 *
 * \retval  SXM_E_OK  in case of success.
 * \retval  SXM_E_NOMEM  There is no more empty slots
 *
 ******************************************************************************/
static void wxa_cfile_coll_release(WxaService *s,
                                   WxaCFileAUCollection *coll)
{
    WxaCFileHeader *hdr = &s->cfile.data->p0.hdr[0];
    if ((coll->coll_state == WXA_COLL_STATE_DONE) ||
        (coll->coll_state == WXA_COLL_STATE_IN_PROGRESS))
    {
        int au_iter;
        int au_released = coll->blocks_count;

        // For collection in PROGRESS state this step is redundant since
        // based on the service logic this collection shall not have
        // messages within the collection area because payloads parsing
        // takes places only for DONE collections, i.e. then all AUs are
        // collected and valid
        if (coll->coll_state == WXA_COLL_STATE_DONE)
        {
            LOCK(s->collection.coll_mutex);
            // Remove all entries which are referenced to the cfile collection
            wxa_collection_clean_messages(&s->collection, coll);
            UNLOCK(s->collection.coll_mutex);
        }

        // Release all AU keepers which belong to the collection
        for (au_iter = 0;
             (au_iter < WXA_CFILE_AU_SEC_COUNT) && au_released;
            ++au_iter)
        {
            if (!WXA_COLL_BLOCK_IS_EMPTY(coll, au_iter))
            {
                // This block is used by the collection. Release is
                WXA_CFILE_AU_RELEASE(hdr, WXA_COLL_BLOCK_AU_ID(coll, au_iter));
                --au_released;
            }
        }

        // Collection is ready to be reused
        memset(coll, 0, sizeof(*coll));
        coll->coll_state = WXA_COLL_STATE_EMPTY;
    }

    return;
}

/***************************************************************************//**
 * Restarts whole collection
 *
 * \param[in] s  Pointer to the WxAlerts Service information.
 * \param[in] coll Active AU collection to be restarted
 * \param[in] hdr parsed AU header
 * \param[in] wxapacket AU data
 *
 * \retval  SXM_E_OK  in case of success.
 * \retval  SXM_E_NOMEM  There is no more empty slots for the collection
 *
 ******************************************************************************/
static SXMResultCode wxa_cfile_coll_restart(WxaService *s,
                                            WxaCFileAUCollection *coll,
                                            const WxaAUHeader *hdr,
                                            const WxaPacket *wxapacket)
{
    SXMResultCode rc;
    byte au_id;

    if (coll->coll_state == WXA_COLL_STATE_EMPTY)
    {
        DEBUG_DBF("Start collection for %d", hdr->state);
    }
    else
    {
        wxa_cfile_coll_release(s, coll);
        DEBUG_DBF("Re-start collection for %d", hdr->state);
    }

    // Try to append AU into the CFile
    rc = wxa_cfile_au_append(s, hdr, wxapacket, &au_id);
    if (rc == SXM_E_OK)
    {
        // Register the collection slot
        memset(coll, 0, sizeof(*coll));
        coll->state = hdr->state;
        coll->carid = hdr->carid;
        coll->state_version = hdr->state_version;
        coll->au_total = hdr->au_total;
        ++coll->blocks_count;
        WXA_COLL_BLOCK_AU_STORE(coll, hdr->au_seq, au_id);
        if (coll->blocks_count < hdr->au_total)
        {
            DEBUG_DBF("Need more AU for %d (%d of %d)",
                (int)hdr->state, (int)coll->blocks_count, (int)hdr->au_total);
            coll->coll_state = WXA_COLL_STATE_IN_PROGRESS;
        }
        else
        {
            DEBUG_DBF("All AUs for %d collected (%d AU(s))",
                (int)hdr->state, (int)coll->blocks_count);
            coll->coll_state = WXA_COLL_STATE_DONE;
        }
    }
    else
    {
        WARN_DBF("There is no more AU slots (%s)", sxm_sdk_format_result(rc));
    }

    return rc;
}

/***************************************************************************//**
 * Process the complete AU from the AU collection
 *
 * \param[in] s Pointer to the WxAlerts Service information.
 * \param[in] coll AU collection to be parsed
 *
 * \retval SXM_E_OK the collection has something the user needs
 * \retval SXM_E_NOENT the collection has to be rejected
 * \retval SXM_E_ERROR something bad has happened
 *
 ******************************************************************************/
static SXMResultCode wxa_cfile_coll_parse(WxaService *s,
                                          const WxaCFileAUCollection *coll)
{
    SXMResultCode rc = SXM_E_OK;
    ushort au_iter, needed_aus = 0;
    SXMBitBuff bit_buff;
    SXMBitBuff *pkt = &bit_buff;

    for (au_iter = 0; au_iter < coll->blocks_count; ++au_iter)
    {
        byte au_id = WXA_COLL_BLOCK_AU_ID(coll, au_iter);
        WxaCFileAU *au = &s->cfile.data->p2.au[au_id];
        const WxaAUHeader *hdr = &au->header;

        DEBUG_PKT("STATE %d, CARID %d, parse AU #%d of %d [AU ID %d]",
                  (int)coll->state, (int)coll->carid, (int)au_iter,
                  (int)coll->blocks_count, (int)au_id);

        sxm_bitbuff_setup(pkt, au->data, (uint)au->size);

        // Skip all header from the payload till the data
        SKIP(hdr->offset);

#if defined(_DEBUG) && !defined(SXM_DEBUG_PRODUCTION)
        if (hdr->tables_count)
        {
            const WxaMessageTable *tbl = hdr->tables;
            ushort table;
            for (table = 0; table < hdr->tables_count; ++table, ++tbl)
            {
                DEBUG_PKT("ID:%3d, C:%d, TID:%3d, "
                          "TS:%3d, MIN:%3d, TID:%3d",
                    tbl->index_ref, tbl->cls, tbl->id, tbl->param_size,
                    tbl->min_version, tbl->tab_index);
            }
        }
#endif

        DEBUG_PKT("Parse payload from AU");
        rc = wxa_msg_parser(s, &bit_buff, coll, &au->header);
        if (rc == SXM_E_NOENT)
        {
            DEBUG_PKT("AU has nothing for the collection");
        }
        else if (rc == SXM_E_OK)
        {
            ++needed_aus;
            DEBUG_PKT("#%d AU needed as well as collection", au_iter);
        }
        else
        {
            ERROR_PKT("Failed to parse the payload (%s)",
                      sxm_sdk_format_result(rc));
            break;
        }
    }

    // Prepare proper return value
    if ((rc == SXM_E_NOENT) && (0 != needed_aus))
    {
        rc = SXM_E_OK;
    }

    return rc;
}

/***************************************************************************//**
 * Look through all collection and AU to parse them to try
 * fit them into the collection area. If not one of the AU from
 * certain collection has data for the MBR this collection shall
 * be remove from the c-file
 *
 * \param[in] s Pointer to the WxAlerts Service information.
 *
 ******************************************************************************/
static SXMResultCode wxa_cfile_coll_parse_all(WxaService *s)
{
    SXMResultCode rc = SXM_E_OK;
    WxaCFileAUCollection *coll, *coll_end;

    ENTER_REQ("");

    // Looking through all collection slots to find some related to the
    // state which is addressed by the passed header
    for (coll = &s->cfile.data->p1.coll[0],
             coll_end = &s->cfile.data->p1.coll[WXA_CFILE_COLL_SEC_COUNT];
         coll < coll_end;
         ++coll)
    {
        if (coll->coll_state == WXA_COLL_STATE_DONE)
        {
            DEBUG_REQ("State's #%d (CARID %d) FULL collection",
                    (int)coll->state, (int)coll->carid);
            rc = wxa_cfile_coll_parse(s, coll);
            if (rc != SXM_E_OK)
            {
                DEBUG_REQ("Release collection due to parse ret code %s",
                          sxm_sdk_format_result(rc));
                wxa_cfile_coll_release(s, coll);
                if (rc != SXM_E_NOENT)
                {
                    break;
                }
            }
        }
        else if (coll->coll_state == WXA_COLL_STATE_IN_PROGRESS)
        {
            DEBUG_REQ("State's #%d PARTIAL collection", (int)coll->state);
        }
    }

    LEAVE_REQ("%s", sxm_sdk_format_result(rc));

    return rc;
}

/***************************************************************************//**
 * Process the complete AU
 *
 * \param[in] s Pointer to the WxAlerts Service information.
 * \param[in] pkt Parsed AU header where the message element exists
 * \param[in] buff raw AU data
 * \param[in] pl raw AU data size in bytes
 *
 ******************************************************************************/
static void wxa_handle_completed_packet(WxaService *s,
                                        SXMBitBuff *pkt, byte *buff, uint pl)
{
    byte pvn;

    ENTER_PKT("pkt: %p,buff: %p, pl: %u", pkt, buff, pl);

    DEBUG_PKT("========================"
              " WXALERTS AU PROCESSING "
              "========================");

    // PVN
    NEXT_TO(byte, pvn, WXA_PVN_BITLEN);
    if (pvn != WXA_PVN) {
        ERROR_PKT_EXT("SXM-1348691",
            "Unsupported PVN (%u != %u)", pvn, WXA_PVN);
    }
    else {
        WxaPacket wxapacket;
        SXMResultCode rc;

        // CARID
        NEXT_TO(byte, wxapacket.carid, WXA_CARID_BITLEN);

        DEBUG_PKT("CARID: %u", wxapacket.carid);

        wxapacket.buff = buff;
        wxapacket.len = pl;

        switch (wxapacket.carid) {
            case WXA_CARID_HIGH:
            case WXA_CARID_NORMAL: {
                // Processing of this packet makes sense
                // if the request has been created only.
                if (s->collection.state == WXA_COLLECTION_STATE_IDLE) {
                    DEBUG_PKT("Ignored the package since the request is absent");
                    rc = SXM_E_NOENT;
                    break;
                }

                if (sxm_crc32_check(buff, pl, &wxapacket.crc) != 0) {
                    wxapacket.len = pl - WXA_CRC_BYTELEN;
                    rc = wxa_au_message_payload_handle(s, pkt, &wxapacket);
                }
                else {
                    WARN_PKT_EXT("SXM-1351159",
                        "CRC check failed. AU CRC: 0x%X, CARID: %u",
                        wxapacket.crc, (uint)wxapacket.carid);
                    rc = SXM_E_BAD_CRC;
                }
            }
            break;

            case WXA_CARID_RFD_UPDATE: {
                if (s->rfd.state == WXA_RFD_STATE_COLLECTING) {
                    // It makes sense in processing RFD data chunks if the
                    // service in RFD active collection state.
                    if (sxm_crc32_check(buff, pl, &wxapacket.crc) != 0) {
                        rc = (SXMResultCode)sxm_lli_rfd_add(service->lli,
                                                            buff, (int)pl);
                        if (SXM_E_OK == rc) {
                            SXM_WXALERTS_LOG_RFD_DATA_AU(wxapacket.carid, wxapacket.len);
                        }
                        else {
                            ERROR_LLI("Failed to add RFD packet (CAR ID: %u) (%s)",
                                      (uint)wxapacket.carid, sxm_sdk_format_result((int)rc));
                        }
                    }
                    else {
                        WARN_UPD_EXT("SXM-1490501",
                            "CRC check failed. AU CRC: 0x%X, CARID: %u",
                            wxapacket.crc, (uint)wxapacket.carid);
                        rc = SXM_E_BAD_CRC;
                    }
                }
                else
                {
                    DEBUG_UPD("Ignored the package since "
                              "no RFD collection in progress");
                    rc = SXM_E_NOENT;
                }
            }
            break;

            case WXA_CARID_RFD_METADATA: {
                rc = wxa_handle_meta_packet(s, pkt, &wxapacket);
            }
            break;

            default: {
                ERROR_PKT_EXT("SXM-1348693",
                    "Unsupported CARID: %u", (uint)wxapacket.carid);
                rc = SXM_E_ERROR;
            }
            break;
        }

        SXM_WXALERTS_LOG_AU_PACKET(wxapacket.carid, pl);

        DEBUG_PKT("AU processing result: %s", sxm_sdk_format_result(rc));
    }

    LEAVE_PKT("");
    return;
}

/***************************************************************************//**
 * Parses the payload
 *
 * \param[in] s Pointer to the WxAlerts Service information.
 * \param[in] pkt bitstream associated with AU
 * \param[out] wxapacket parsed AU data
 *
 * \retval SXM_E_OK in case of success
 * \retval SXM_E_ERROR in case of generic error
 * 
 ******************************************************************************/
static SXMResultCode wxa_au_message_payload_handle(WxaService *s, SXMBitBuff *pkt,
                                                   WxaPacket *wxapacket)
{
    SXMResultCode rc;
    WxaAUHeader hdr;

    memset(&hdr, 0, sizeof(hdr));

    rc = wxa_au_header_parse(s, pkt, &hdr);
    if (rc != SXM_E_OK)
    {
        ERROR_PKT("Failed to parse AU header (%s)", sxm_sdk_format_result(rc));
    }
    else
    {
        WxaCFileAUCollection *coll_new, *coll_old;

        hdr.carid = wxapacket->carid;

        SXM_WXALERTS_LOG_ALERT_MESSAGE_AU(hdr.carid, hdr.au_seq, hdr.au_total,
                                          hdr.state, hdr.laguage, hdr.state_version);

        rc = wxa_au_header_store(s, &hdr, wxapacket, &coll_new, &coll_old);
        if (rc != SXM_E_OK)
        {
            ERROR_PKT("Failed to store AU for %u (%s)",
                    hdr.state, sxm_sdk_format_result(rc));
        }
        else
        {
            DEBUG_PKT("STATE %d -> old(%p), new(%p)",
                (int)hdr.state, coll_old, coll_new);
            if (NULL != coll_new)
            {
                SXMWXAlertsStateAction action = SXM_WXALERTS_ADDED;
                BOOL bDoNotification = FALSE;

                if (NULL != coll_old)
                {
                    // Remove all messages which are belong to the old
                    // collection and release resources used for the collection
                    // within C-File
                    wxa_cfile_coll_release(s, coll_old);
                    bDoNotification = TRUE;
                    action = SXM_WXALERTS_REMOVED;
                }

                // Process new collection for the state
                rc = wxa_cfile_coll_parse(s, coll_new);
                if (rc == SXM_E_OK)
                {
                    if (action == SXM_WXALERTS_REMOVED)
                    {
                        action = SXM_WXALERTS_MODIFIED;
                    }
                    else
                    {
                        bDoNotification = TRUE;
                    }
                }
                else
                {
                    if (SXM_E_NOENT == rc)
                    {
                        DEBUG_PKT("Rejected collection (%s)",
                                  sxm_sdk_format_result(rc));
                    }
                    else
                    {
                        ERROR_PKT("Failed to parse collection (%s)",
                                  sxm_sdk_format_result(rc));
                    }

                    wxa_cfile_coll_release(s, coll_new);
                }

                if (bDoNotification == TRUE)
                {
                    // Application notification
                    s->collection.notification(
                                (ptr)&s->collection,
                                hdr.state, action, s->collection.userctx);
                }
            }
        }
    }

    return rc;
}

/***************************************************************************//**
 * Parses the payload as AU  header
 *
 * \param[in] s Pointer to the WxAlerts Service information.
 * \param[in] pkt bitstream associated with the AU
 * \param[out] hdr place for AU header data in case of success
 *
 * \retval SXM_E_OK in case of success
 * \retval SXM_E_ERROR in case of generic error
 * \retval SXM_E_NOMEM in case of lack of memory to complete the request
 * \retval SXM_E_NOENT in case of one of the attached tables is unknown
 *                     by the service
 * \retval SXM_E_INVAL Invalid data in accordance with the protocol
 * 
 ******************************************************************************/
static SXMResultCode wxa_au_header_parse(WxaService *s, SXMBitBuff *pkt,
                                         WxaAUHeader *hdr)
{
    SXMResultCode rc = SXM_E_OK;
    byte state, state_flag;

    // Init the header
    memset(hdr, 0, sizeof(*hdr));

    hdr->offset += WXA_PVN_BITLEN +  // PVN
                   WXA_CARID_BITLEN; // CARID

    state_flag = (byte)FLAG(); // STATEFLAG

    NEXT_TO(byte, state, WXA_STATE_BITLEN); // STATE

    hdr->state = (byte)WXA_STATE_PACK(state_flag, state);

    NEXT_TO(byte, hdr->laguage, WXA_LANG_BITLEN); // LANG

    NEXT_TO(byte, hdr->state_version, WXA_STVER_BITLEN); // STVER

    hdr->offset += 1U +               // STATEFLAG
                   WXA_STATE_BITLEN + // STATE
                   WXA_LANG_BITLEN +  // LANG
                   WXA_STVER_BITLEN + // STVER
                   1U;                // AU FLAG

    if (FLAG()) // AU FLAG
    {
        byte ctsize;

        NEXT_TO_ADD(byte, ctsize, WXA_CTSIZE_BITLEN, 1); // CTSIZE

        NEXT_TO_ADD(ushort, hdr->au_total, ctsize, 1); // AUTOT

        NEXT_TO(ushort, hdr->au_seq, ctsize); // AUTCT

        if (hdr->au_total > WXA_CFILE_AU_COUNT) {
            ERROR_PKT_EXT("SXM-1349479",
                "Unsupported AUTOT: %u", (uint)hdr->au_total);
            rc = SXM_E_INVAL;
        }
        else if (hdr->au_seq >= WXA_CFILE_AU_COUNT) {
            ERROR_PKT_EXT("SXM-1349494",
                "Unsupported AUCT: %u", (uint)hdr->au_seq);
            rc = SXM_E_INVAL;
        }
        else
        {
            hdr->offset += WXA_CTSIZE_BITLEN + // CTSIZE
                                      ctsize + // AUTOT
                                      ctsize;  //AUTCT
        }
    }
    else
    {
        // Only this payload sent for the state
        hdr->au_total = 1U;
        hdr->au_seq = 0U;
    }

    if (rc == SXM_E_OK)
    {
        NEXT_TO(ushort, hdr->epoch, WXA_EPOCH_BITLEN); // EPOCH

        NEXT_TO(byte, hdr->epoch_offset, WXA_ETIME_BITLEN); // ETIME

        NEXT_TO_ADD(byte, hdr->index_size, WXA_ISIZE_BITLEN, 1); // ISIZE

        NEXT_TO_ADD(byte, hdr->tables_count, hdr->index_size, 1); // TABNO

        hdr->offset += WXA_EPOCH_BITLEN + // EPOCH
                       WXA_ETIME_BITLEN + // ETIME
                       WXA_ISIZE_BITLEN + // ISIZE
                       hdr->index_size;   // TABNO

        DEBUG_PKT("(%s) %2d->L:%d, V:%2d, AU:%d/%d, EP:%4X",
            SXM_WXALERTS_IS_MARINE(hdr->state) ? "*" : " ",
            SXM_WXALERTS_STATE(hdr->state),
            hdr->laguage, hdr->state_version,
            hdr->au_seq, hdr->au_total, hdr->epoch);
    }

    if (rc != SXM_E_OK) {
        DEBUG_PKT("Skip the AU");
    }
    else if (hdr->epoch_offset > WXA_ETIME_MAX)
    {
        WARN_PKT_EXT("SXM-1349502",
            "Unsupported ETIME: %u > max (%u)",
            (uint)hdr->epoch_offset, WXA_ETIME_MAX);
        rc = SXM_E_INVAL;
    }
    else if ((hdr->tables_count > 0) &&
             (hdr->tables_count <= WXA_HEADER_TABLES_MAX))
    {
        WxaMessageTable *tbl;
        byte table;

        for (table = 0, tbl = hdr->tables;
             (table < hdr->tables_count) && (rc == SXM_E_OK);
             ++table, ++tbl)
        {
            WxaTable *ptable;

            NEXT_TO(ushort, tbl->index_ref, hdr->index_size); //INDEX
            if (tbl->index_ref == 0) {
                /* This is a reserved value for Special Nase Message. Should never come OTA */
                WARN_PKT_EXT("SXM-1350716",
                    "Unsupported INDEX value %u", (uint)tbl->index_ref);
                rc = SXM_E_INVAL;
                break;
            }

            NEXT_TO(byte, tbl->cls, WXA_CLASS_BITLEN); // CLASS

            NEXT_TO(byte, tbl->id, WXA_TABID_BITLEN); // TABID

            NEXT_TO(byte, tbl->param_size, WXA_TPSIZE_BITLEN); // TPSIZE

            NEXT_TO(byte, tbl->min_version, WXA_TVMIN_BITLEN); // TVMIN

            hdr->offset += hdr->index_size +   // INDEX
                           WXA_CLASS_BITLEN +  // CLASS
                           WXA_TABID_BITLEN +  // TABID
                           WXA_TPSIZE_BITLEN + // TPSIZE
                           WXA_TVMIN_BITLEN +  // TVMIN
                           1U;                 // TABINDEX FLAG
            if (FLAG()) // TABINDEX FLAG
            {
                NEXT_TO(ushort, tbl->tab_index, WXA_TABINDEX_BITLEN); // TABINDEX

                WXA_FIELD_SET(tbl->tab_index);

                hdr->offset += WXA_TABINDEX_BITLEN; // TABINDEX
            }

            DEBUG_PKT("Found partition to update C%03dT%03dL%03d",
                      (int)tbl->cls, (int)tbl->id, (int)hdr->laguage);

            // Check the version
            rc = sxm_wxa_db_get_table(&s->db.stable, tbl->cls,
                                      tbl->id, hdr->laguage, &ptable);
            if (rc == SXM_E_OK)
            {
                if (ptable->version < tbl->min_version)
                {
                    DEBUG_PKT("Version %d is older than min-required %d",
                              ptable->version, tbl->min_version);
                }
                else
                {
                    DEBUG_PKT("Version %d is good enough for %d",
                              ptable->version, tbl->min_version);
                }
            }
            else
            {
                DEBUG_PKT("There is no suitable table (%s)",
                          sxm_sdk_format_result(rc));
            }
        }

        DEBUG_PKT("Header is %u bit(s) / %u full byte(s) length",
                  hdr->offset, hdr->offset / SXM_ARCH_BITS_IN_BYTE);
    }
    else
    {
        WARN_PKT("There is no more slots for referenced tables");
        rc = SXM_E_NOMEM;
    }

    // Make sure we're ok after this
    if ((rc == SXM_E_OK) && (0 != pkt->err))
    {
        rc = SXM_E_ERROR;
    }

    return rc;
}

/***************************************************************************//**
 * Extract the DB based on the INDEX
 *
 * \param[in] hdr Parsed AU header where the message element exists
 * \param[in] tid table id to search it inside message's attached tables
 *
 * \return reference to the corresponded table or NULL in case of failure.
 * 
 ******************************************************************************/
static const WxaMessageTable* wxa_au_header_table(const WxaAUHeader *hdr, ushort tid)
{
    int table_iter;
    const WxaMessageTable *table = &hdr->tables[0];
    for (table_iter = 0; table_iter < hdr->tables_count;
         ++table_iter, ++table)
    {
        if (table->index_ref == tid)
        {
            return table;
        }
    }
    return NULL;
}

/***************************************************************************//**
 * Provides the TPSIZE based on table INDEX
 *
 * \param[in] hdr Parsed AU header where the message element exists
 * \param[in] tid table id to search it inside message's attached tables
 *
 * \return size of the table param size
 * 
 ******************************************************************************/
static byte wxa_au_header_param_size(const WxaAUHeader *hdr, ushort tid)
{
    byte result = WXA_TPARAM_SIZE_DEFAULT;
    if (tid)
    {
        const WxaMessageTable *table = wxa_au_header_table(hdr, tid);
        if (table)
        {
            result = table->param_size;
        }
    }

    return result;
}

/***************************************************************************//**
 * Stores the payload into the CFile and notify caller about
 * further possible actions with
 *
 * \param[in] s Pointer to the WxAlerts Service information.
 * \param[in] hdr Parsed AU header where the message element exists
 * \param[in] wxapacket preprocessed AU data
 * \param[out] coll_new reference to the new AU collection if the AU belongs
 *                      to new set of AUs
 * \param[out] coll_old reference to the old AU collection if the AU belongs
 *                      to existing AU collection.
 * 
 * \retval SXM_E_OK in case of success
 * \retval SXM_E_NOMEM there is memory to complete the request
 * 
 ******************************************************************************/
static SXMResultCode wxa_au_header_store(WxaService *s,
                                         const WxaAUHeader *hdr,
                                         WxaPacket *wxapacket,
                                         WxaCFileAUCollection **coll_new,
                                         WxaCFileAUCollection **coll_old)
{
    SXMResultCode rc = SXM_E_OK;
    int coll_iter;
    WxaCFileAUCollection *coll,
                         // The first empty collection slot
                         *coll_empty = NULL,
                         // The DONE collection for the state
                         *coll_done = NULL,
                         // The PROGRESS collection for the state
                         *coll_progress = NULL;

    // Initialize output
    *coll_new = NULL;
    *coll_old = NULL;

    DEBUG_PKT("");

    // Looking through all collection slots to find some related to the
    // state which is addressed by the passed header
    coll = &s->cfile.data->p1.coll[0];
    for (coll_iter = 0;
         (coll_iter < WXA_CFILE_COLL_SEC_COUNT) &&
            !(coll_done && coll_progress && coll_empty);
         ++coll_iter, ++coll)
    {
        switch (coll->coll_state)
        {
            case WXA_COLL_STATE_EMPTY:
            {
                if (!coll_empty)
                {
                    coll_empty = coll;
                }
            }
            break;
            case WXA_COLL_STATE_DONE:
            {
                if ((coll->state == hdr->state) &&
                    (coll->carid == hdr->carid))
                {
                    if (coll_done)
                    {
                        ERROR_PKT("File corruption due to two collection for %d",
                            hdr->state);
                    }
                    coll_done = coll;
                }
            }
            break;
            case WXA_COLL_STATE_IN_PROGRESS:
            {
                if ((coll->state == hdr->state) &&
                    (coll->carid == hdr->carid))
                {
                    if (coll_progress)
                    {
                        ERROR_PKT("File corruption due to two collection for %d",
                            hdr->state);
                    }
                    coll_progress = coll;
                }
            }
            break;
        }
    }

    if (!coll_progress) // Does it have in-progress collection?
    {
        BOOL start_collection = TRUE;

        DEBUG_PKT("Not in-progress for %d", hdr->state);

        // Make sure that this is not a block for completed collection
        if (coll_done &&
            (coll_done->state_version == hdr->state_version) &&
            (coll_done->au_total == hdr->au_total) &&
            (!WXA_COLL_BLOCK_IS_EMPTY(coll_done, hdr->au_seq)))
        {
            byte au_id = WXA_COLL_BLOCK_AU_ID(coll_done, hdr->au_seq);
            // Check the CRC to make sure this is the same block
            if (s->cfile.data->p2.au[au_id].crc == wxapacket->crc)
            {
                start_collection = FALSE;
            }
        }

        // This is a new STATE for the CFile.
        if (TRUE == start_collection)
        {
            if (coll_empty) // Does it have empty collection slot?
            {
                DEBUG_PKT("There is an unused AU slot. use it");
                rc = wxa_cfile_coll_restart(s, coll_empty, hdr, wxapacket);
                if ((rc == SXM_E_OK) &&
                    (coll_empty->coll_state == WXA_COLL_STATE_DONE))
                {
                    // Populate to the caller new COMPLETED collection
                    *coll_new = coll_empty;
                    *coll_old = coll_done;
                }
            }
            else
            {
                ERROR_PKT("There is no more collection slots");
                rc = SXM_E_NOMEM;
            }
        }
        else
        {
            DEBUG_PKT("Ignore the AU - it is in DONE collection");
            *coll_old = coll_done;
        }
    }
    else // if there is an active collection for this state
    {
        BOOL append_au = TRUE,
             restart_collection = FALSE;

        // Is this AU for the in-progress collection?
        if ((coll_progress->state_version == hdr->state_version) &&
            (coll_progress->au_total == hdr->au_total))
        {
            if (!WXA_COLL_BLOCK_IS_EMPTY(coll_progress, hdr->au_seq))
            {
                byte au_id = WXA_COLL_BLOCK_AU_ID(coll_progress, hdr->au_seq);
                // Check the CRC to make sure this is the same block
                if (s->cfile.data->p2.au[au_id].crc == wxapacket->crc)
                {
                    DEBUG_PKT("Skip this AU as duplicate");
                    append_au = FALSE;
                }
                else
                {
                    // Restart the in-progress collection since with the same
                    // version but au with the same seq has different CRC
                    DEBUG_PKT("Re-start active collection due to CRC");
                    restart_collection = TRUE;
                }
            }
        }
        else
        {
            // Restart the in-progress collection since neither au-total
            // nor version is not the same as current in-progress collection
            // is working on.
            DEBUG_PKT("Re-start active collection due to version or au-total");
            restart_collection = TRUE;
        }

        if (TRUE == restart_collection)
        {
            rc = wxa_cfile_coll_restart(s, coll_progress, hdr, wxapacket);
            if (rc == SXM_E_OK)
            {
                if (coll_progress->coll_state == WXA_COLL_STATE_DONE)
                {
                    // Populate to the caller new COMPLETED collection
                    *coll_new = coll_progress;
                }
                *coll_old = coll_done;
            }
            else
            {
                ERROR_PKT("Failed to restart collection (%s)",
                          sxm_sdk_format_result(rc));
            }
        }
        else if (TRUE == append_au)
        {
            byte au_id;

            DEBUG_PKT("Appending AU %d for %d", hdr->au_seq, hdr->state);

            // Try to append AU into the CFile
            rc = wxa_cfile_au_append(s, hdr, wxapacket, &au_id);
            if (rc == SXM_E_OK)
            {
                ++coll_progress->blocks_count;
                WXA_COLL_BLOCK_AU_STORE(coll_progress, hdr->au_seq, au_id);
                if (coll_progress->blocks_count < hdr->au_total)
                {
                    DEBUG_PKT("Need more AU for STATE %d (%d of %d)",
                        (int)hdr->state, (int)coll_progress->blocks_count,
                        (int)hdr->au_total);
                    coll_progress->coll_state = WXA_COLL_STATE_IN_PROGRESS;
                }
                else
                {
                    DEBUG_PKT("All AU for STATE %d collected (%d AU(s)",
                        (int)hdr->state, (int)coll_progress->blocks_count);
                    coll_progress->coll_state = WXA_COLL_STATE_DONE;

                    // Populate to the caller new COMPLETED collection
                    *coll_new = coll_progress;
                }
                *coll_old = coll_done;
            }
            else
            {
                ERROR_PKT("Failed to append AU, let's restart");
                rc = wxa_cfile_coll_restart(s, coll_progress, hdr, wxapacket);
                if (rc == SXM_E_OK)
                {
                    if (coll_progress->coll_state == WXA_COLL_STATE_DONE)
                    {
                        // Populate to the caller new COMPLETED collection
                        *coll_new = coll_progress;
                    }
                    *coll_old = coll_done;
                }
                else
                {
                    ERROR_PKT("Failed to restart collection (%s)",
                              sxm_sdk_format_result(rc));
                }
            }
        }
    }

    return rc;
}

/***************************************************************************//**
 * Performs deep intersection check between MBR and polygon
 *
 * \param[in] mbr reference to the MBR with the application area of interest
 * \param[in] polygon_bb polygon's bounding box
 * \param[in] points polygon geo-points
 * \param[in] points_count number of point addressed by \c points
 *
 * \retval SXM_E_OK in case of success
 * \retval SXM_E_NOENT there is no intersection
 * 
 ******************************************************************************/
static SXMResultCode wxa_mbr_vs_polygon(const SXMMBR *mbr, const SXMMBR *polygon_bb,
                                        const SXMPoint *points, uint points_count)
{
    SXMResultCode rc = SXM_E_NOENT;

    // Check simple intersection first
    if (sxm_mbr_intersects((SXMMBR*)mbr, (SXMMBR*)polygon_bb))
    {
        rc = SXM_E_OK;
        // If the polygon MBR fully inside the collection MBR there is
        // no need to do the accurate intersection check.
        if (!sxm_mbr_inside_mbr((SXMMBR*)mbr, (SXMMBR*)polygon_bb))
        {
            // Element's bounding box has intersection , but not fully
            // lay inside the MBR. Thus, need to perform accurate
            // intersection check
            if (!sxm_mbr_intersects_polygon((SXMMBR*)mbr,
                                            (SXMPoint*)points, points_count, 1))
            {
                // Definitely no intersection
                rc = SXM_E_NOENT;
            }
        }
    }
    return rc;
}

/***************************************************************************//**
 * Checks the intersection between message element and MBR
 *
 * \param[in] db Active DB descriptor.
 * \param[in] hdr Parsed AU header where the message element exists
 * \param[in] elem reference to the message element with location data.
 * \param[in] mbr reference to the MBR with the application area of interest
 *
 * \retval SXM_E_OK in case of success
 * \retval SXM_E_NOENT there is no intersection
 * \retval SXM_E_ERROR in case of general error
 * 
 ******************************************************************************/
static SXMResultCode wxa_msg_elem_has_intersection(WxaDB *db, const WxaAUHeader *hdr,
                                                   const WxaMsgElem *elem,
                                                   const SXMMBR *mbr)
{
    SXMResultCode rc = SXM_E_NOENT;

    if (!elem->id)
    {
        if (elem->par == WXA_ME_POLYGON_DEFINITION)
        {
            rc = wxa_mbr_vs_polygon(mbr, &elem->uData.polygon->bb,
                        elem->uData.polygon->polygon.points,
                        elem->uData.polygon->polygon.points_count);
        }
        else
        {
            ERROR_PKT("Element type %d shall provided for the check",
                elem->par);
            rc = SXM_E_ERROR;
        }
    }
    else
    {
        const WxaMessageTable *table;

        // Find the table based on the ref-id
        table = wxa_au_header_table(hdr, elem->id);
        if (!table)
        {
            // We cannot process this message since the element
            // reference some table out of the message's tables
            ERROR_PKT("Failed to find table for %d. Skip message",
                elem->id);
            rc = SXM_E_ERROR;
        }
        else if (table->cls == WXA_TFILE_TABLE_CLASS_ALERT_LOCATION)
        {
            ushort tabindex;

            tabindex =
                WXA_FIELD_EXISTS(table->tab_index) ?
                // If the TABINDEX specified use it directly
                WXA_FIELD_VAL(table->tab_index) :
                // If the TABINDEX is not specified use the STATE field
                // from the AU header.
                SXM_WXALERTS_STATE(hdr->state);

            DEBUG_PKT("Check CLASS 1 for TABINDEX %d and LCODE %d",
                tabindex, elem->par);

            // Check the location area against collection
            WXA_DB_LOCK(db);
            rc =
                sxm_wxa_db_match_cls1(db, &db->stable, table->id, hdr->laguage,
                                      tabindex, elem->par, mbr);
            WXA_DB_UNLOCK(db);
            if (rc == SXM_E_OK)
            {
                DEBUG_PKT("Message belong to the collection "
                          "due to CLASS 1 location");
            }
            else if (rc != SXM_E_NOENT)
            {
                ERROR_PKT("Failed to match location (%s)",
                          sxm_sdk_format_result(rc));
            }
        }
    }

    return rc;
}

/***************************************************************************//**
 * Puts message into the collection
 *
 * \param[in] s Pointer to the WxAlerts Service information.
 * \param[in] msg protocol level message instance which represents the message
 *                data which should be stored
 * \param[in] coll reference to the AU collection which has that message.
 * \param[in] hdr parser AU header
 *
 * \retval SXM_E_OK in case of success
 * \retval SXM_E_NOMEM there is no memory to complete the request
 *
 ******************************************************************************/
static SXMResultCode wxa_msg_store(WxaService *s, const WxaProtocolMsg *msg,
                                   const WxaCFileAUCollection *coll,
                                   const WxaAUHeader *hdr)
{
    SXMResultCode rc;
    WxaMsg *newMsg;

    newMsg =
        (WxaMsg*)sxm_list_allocate(sizeof(WxaMsg) +
            sizeof(WxaMsgElem) * (msg->elements_count - 1U));
    if (!newMsg)
    {
        ERROR_UTL("Failed to allocate memory for Message");
        rc = SXM_E_NOMEM;
    }
    else
    {
        WxaCollection *collection = &s->collection;

        // Copy message from Protocol into the application's message
        newMsg->elements_count = msg->elements_count;
        memcpy(newMsg->elements,
            msg->elements, msg->elements_count * sizeof(WxaMsgElem));

        // Attach references to corresponded collection and header
        newMsg->coll = coll;
        newMsg->hdr = hdr;

        // Adjust time elements
        newMsg->start_time = (msg->start_time) ?
            &newMsg->elements[0] + (msg->elements - msg->end_time) : NULL;
        newMsg->end_time = (msg->end_time) ?
            &newMsg->elements[0] + (msg->elements - msg->end_time) : NULL;
        // Signature
        newMsg->msgsig = msg->msgsig; 

        // Put message into the collection
        LOCK(collection->coll_mutex);
        rc = wxa_collection_add_msg(collection, newMsg);
        UNLOCK(collection->coll_mutex);
        if (rc != SXM_E_OK)
        {
            ERROR_UTL("Failed to add message (%s)",
                      sxm_sdk_format_result(rc));

            // Don't try to remove content. The caller shall do it
            newMsg->elements_count = 0;
            wxa_msg_destroy(newMsg);
        }
    }

    return rc;
}

/***************************************************************************//**
 * Parser the free polygon related element
 *
 * \param[in] pkt bitstream attached to the AU data
 * \param[in] elem the message's item which address the polygon related data.
 *
 * \retval SXM_E_OK in case of success
 * \retval SXM_E_NOMEM there is no memory to complete the parsing
 * 
 ******************************************************************************/
static SXMResultCode wxa_msg_parse_polygon(SXMBitBuff *pkt, WxaMsgElem *elem)
{
    SXMResultCode rc = SXM_E_OK;

    DEBUG_PKT("POLYGON (%d)", (int)elem->par);

    // Allocate the memory for the polygon
    elem->uData.polygon =
        (WxaMsgElemPolygon *)sxe_calloc(1U, sizeof(WxaMsgElemPolygon));
    if (elem->uData.polygon == NULL)
    {
        ERROR_PAL("Failed to allocated POLYGON keeper");
        rc = SXM_E_NOMEM;
    }
    else
    {
        SXMPoint *pnt;
        WxaMsgElemPolygon *polygon = elem->uData.polygon;

        pnt = &polygon->polygon.points[0];

        /* The amount of points which can be a part of the polygon is calculated
         * as ANCHOR point + offset-based ones. Amount of relavite points defined as
         * the LOCNO+1, thus, in total the polygon may have LOCNO+2 points
         */
        NEXT_TO_ADD(byte, polygon->polygon.points_count, WXA_LOCNO_BITLEN, 2);

        if (!IS_IN_RANGE(polygon->polygon.points_count,
                         SXM_WXALERTS_POLYGON_POINTS_MIN - 1,
                         SXM_WXALERTS_POLYGON_POINTS_MAX - 1))
        {
            ERROR_PKT_EXT("SXM-1351999",
                "Polygon has more points that the protocol supports");
            sxe_free(elem->uData.polygon);
            elem->uData.polygon = NULL;
            rc = SXM_E_NOMEM;
        }
        else
        {
            ushort point, alat, alon;

            NEXT_TO(ushort, alat, WXA_ANCHOR_LAT_BITLEN);

            NEXT_TO(ushort, alon, WXA_ANCHOR_LON_BITLEN);

            pnt->lat = WXA_POLY_ANCHOR_LAT(alat);
            pnt->lon = WXA_POLY_ANCHOR_LON(alon);

            // Initialize the MBR
            polygon->bb.ll.lat = polygon->bb.ur.lat = pnt->lat;
            polygon->bb.ll.lon = polygon->bb.ur.lon = pnt->lon;

            DEBUG_PKT("POLYGON (%d) %d, [%f,%f]",
                (int)elem->par, polygon->polygon.points_count,
                WXA_POLY_TO_FLOAT(pnt->lat),
                WXA_POLY_TO_FLOAT(pnt->lon));

            for (point = 1, ++pnt;
                 point < polygon->polygon.points_count;
                 ++point, ++pnt)
            {
                short lat, lon;

                NEXT_SHORT(lat, WXA_DELTAP_LAT_BITLEN);

                NEXT_SHORT(lon, WXA_DELTAP_LON_BITLEN);

                pnt->lat = (pnt - 1)->lat + WXA_POLY_DELTA_LAT(lat);
                pnt->lon = (pnt - 1)->lon + WXA_POLY_DELTA_LON(lon);

                // Update the bounding box
                polygon->bb.ll.lat = MIN(polygon->bb.ll.lat, pnt->lat);
                polygon->bb.ur.lat = MAX(polygon->bb.ur.lat, pnt->lat);
                polygon->bb.ll.lon = MIN(polygon->bb.ll.lon, pnt->lon);
                polygon->bb.ur.lon = MAX(polygon->bb.ur.lon, pnt->lon);
            }

            rc = SXM_E_OK;
        }
    }
    return rc;
}

/***************************************************************************//**
 * Parser the free text related element
 *
 * \param[in] s Pointer to the WxAlerts Service information.
 * \param[in] pkt bitstream attached to the AU data
 * \param[in] elem the message's item which address the text related data.
 *
 * \retval SXM_E_OK in case of success
 * \retval SXM_E_ERROR in case of general parsing error
 * \retval SXM_E_NOMEM there is no memory to complete the parsing
 *
 ******************************************************************************/
static SXMResultCode wxa_msg_parse_free_text(WxaService *s, SXMBitBuff *pkt,
                                             WxaMsgElem *elem)
{
    uint baudotState;
    int res;
    SXMResultCode rc;
    char *out_buf;

    DEBUG_PKT("TEXT (%d)", (int)elem->par);

    // Set up reference
    out_buf = &s->collection.tmp.free_text[0];

    // Find proper BAUDOT format
    if (elem->par == WXA_ME_TEXT_LTR_LC)
    {
        /* lower-letter */
        baudotState = BAUDOT_MODE_START_WITH_LOWER_LETTERS;
    }
    else if (elem->par == WXA_ME_TEXT_FIG)
    {
        /* digits */
        baudotState = BAUDOT_MODE_START_WITH_SYMBOLS;
    }
    else
    {
        /* upper-letter */
        baudotState = BAUDOT_MODE_START_WITH_LETTERS;
    }

    // Do BAUDOT extraction
    res = BAUDOT(out_buf, baudotState,
                 WXA_FREE_TEXT_LENGHT_MAX,
                 WXA_FREE_TEXT_LENGHT_MAX);
    if (0 != res)
    {
        ERROR_PKT_EXT(SXM_GLOBAL_ID(elem->par,
                            WXA_ME_TEXT_LTR, "SXM-1355073",
                            WXA_ME_TEXT_LTR_LC, "SXM-1355303",
                            WXA_ME_TEXT_FIG, "SXM-1355306"),
                      "Failed to decode BAUDOT for FREE text");
        rc = SXM_E_ERROR;
    }
    else
    {
        const size_t len = strlen(out_buf) + 1;
        const size_t copy_len = MIN(len, WXA_FREE_TEXT_LENGHT_MAX);
        elem->uData.text = (char*)sxe_malloc(copy_len);
        if (elem->uData.text)
        {
            strncpy(elem->uData.text, out_buf, copy_len);
            DEBUG_PKT("\"%s\"", elem->uData.text);
            rc = SXM_E_OK;
        }
        else
        {
            rc = SXM_E_NOMEM;
            ERROR_PAL("Failed allocate memory for string");
        }
    }

    return rc;
}

/***************************************************************************//**
 * Parser the time related element
 *
 * \param[in] pkt bitstream attached to the AU data
 * \param[in] msg the protocol level message which will be updated in case
 *                time element represents message level data
 *                (i.e. start or end times)
 * \param[in] elem the message's item which address the time related data.
 * \param[in] hdr AU header information
 *
 * \retval SXM_E_OK in case of success
 * \retval SXM_E_ERROR in case of general parsing error
 *
 ******************************************************************************/
static SXMResultCode wxa_msg_parse_time(SXMBitBuff *pkt, WxaProtocolMsg *msg,
                                        WxaMsgElem *elem, const WxaAUHeader *hdr)
{
    SXMResultCode rc = SXM_E_OK;

    DEBUG_PKT("TIME (%d)", (int)elem->par);

    if (elem->par == WXA_ME_ALERT_EVENT_START)
    {
        if (msg->start_time)
        {
            ERROR_PKT_EXT("SXM-1380729",
                "Message may have only one start time");
            rc = SXM_E_ERROR;
        }
        else
        {
            msg->start_time = elem;
        }
    }
    else if (elem->par == WXA_ME_ALERT_EVENT_END)
    {
        if (msg->end_time)
        {
            ERROR_PKT_EXT("SXM-1380730",
                "Message may have only one end time");
            rc = SXM_E_ERROR;
        }
        else
        {
            msg->end_time = elem;
        }
    }

    if (rc == SXM_E_OK)
    {
        byte osize;
        uint toffset;

        // OSIZE
        NEXT_TO(byte, osize, WXA_OSIZE_BITLEN);

        // TOFFSET
        toffset = WXA_ME_TIME_TOFFSET(osize);
        NEXT_TO(SXMTime_t, elem->uData.time, toffset);

        elem->uData.time =
            (SXMTime_t)WXA_GET_TIME(hdr->epoch, hdr->epoch_offset,
            elem->uData.time);
    }

    return rc;
}

/***************************************************************************//**
 * Processes the payload as Message's payload
 *
 * \param[in] s Pointer to the WxAlerts Service information.
 * \param[in] pkt bitstream attached to the AU data
 * \param[in] coll AU collection to provide some set of information
 * \param[in] hdr parser AU header
 *
 * \retval SXM_E_OK in case of success
 * \retval SXM_E_ERROR in case of general parsing error
 * \retval SXM_E_NOENT if the AU has nothing for the collection area, thus
 *                     the caller should ignore it.
 *
 ******************************************************************************/
static SXMResultCode wxa_msg_parser(WxaService *s, SXMBitBuff *pkt,
                                    const WxaCFileAUCollection* coll,
                                    const WxaAUHeader *hdr)
{
    SXMResultCode rc = SXM_E_OK;
    WxaCollection *collection = &s->collection;
    WxaProtocolMsg *msg;
    WxaMsgElem *msgElem = NULL;
    BOOL bStartMsg = TRUE,
         bNeededMsg = FALSE,
         bAuNeeded = FALSE;

    // Initialize fast access
    msg = &collection->tmp.msg;

    do
    {
        byte parSize;
        BOOL bSkippedElem = FALSE;
        BOOL bLocationElement = FALSE;

        // Start new message
        if (bStartMsg == TRUE)
        {
            DEBUG_PKT("Start new message");
            msgElem = &msg->elements[0];
            wxa_msg_elem_destroy(&msg->stashElement, 1U);
            wxa_msg_elem_destroy(msgElem, msg->elements_count);
            memset(msg, 0, sizeof(*msg));
            bStartMsg = FALSE;
            bNeededMsg = FALSE;
        }
        else if ((msgElem != &msg->stashElement) &&
                 (msgElem < &msg->elements[ARRAY_SIZE(msg->elements) - 1]))
        {
            ++msgElem;
        }
        else
        {
            msgElem = &msg->stashElement;
            wxa_msg_elem_destroy(msgElem, 1U);
            memset(msgElem, 0, sizeof(*msgElem));
            DEBUG_PKT("Message has more elements than allowed, dump reading");
        }

        NEXT_TO(ushort, msgElem->id, hdr->index_size); // INDEX

        parSize = wxa_au_header_param_size(hdr, msgElem->id);
        NEXT_TO(ushort, msgElem->par, parSize); // PAR

        if (!((msgElem->id == 0) && (msgElem->par == 0)))
        {
            NEXT_TO(byte, msgElem->fmt, WXA_FMT_BITLEN); // FMT
        }

        if (0 == msgElem->id)
        {
            // Process the elements
            switch (msgElem->par)
            {
                case WXA_ME_DELIMITER:
                {
                    // MSGSIG
                    DEBUG_PKT("DELIMITER (%d)", WXA_ME_DELIMITER);
                    NEXT_TO(ushort, msg->msgsig, WXA_MSGSIG_BITLEN);
                    bStartMsg = TRUE;
                }
                break;

                case WXA_ME_ALERT_EVENT_START:
                case WXA_ME_ALERT_EVENT_END:
                case WXA_ME_GENERIC_TIME:
                {
                    rc = wxa_msg_parse_time(pkt, msg, msgElem, hdr);
                    if (rc != SXM_E_OK)
                    {
                        ERROR_PKT_EXT(SXM_GLOBAL_ID(msgElem->par,
                                            WXA_ME_ALERT_EVENT_START, "SXM-1351760",
                                            WXA_ME_ALERT_EVENT_END, "SXM-1351791",
                                            WXA_ME_GENERIC_TIME, "SXM-1351795"),
                                      "Failed to parse Time for PAR %u (%s)",
                                      msgElem->par, sxm_sdk_format_result(rc));
                    }
                }
                break;

                case WXA_ME_POLYGON_DEFINITION:
                {
                    rc = wxa_msg_parse_polygon(pkt, msgElem);
                    if (rc != SXM_E_OK)
                    {
                        ERROR_PKT_EXT("SXM-1351834",
                                      "Failed to parse the polygon (%s)",
                                      sxm_sdk_format_result(rc));
                    }
                    else
                    {
                        bLocationElement = TRUE;
                    }
                }
                break;

                case WXA_ME_TEXT_LTR:
                case WXA_ME_TEXT_LTR_LC:
                case WXA_ME_TEXT_FIG:
                {
                    rc = wxa_msg_parse_free_text(s, pkt, msgElem);
                    if (rc != SXM_E_OK)
                    {
                        ERROR_PKT_EXT(SXM_GLOBAL_ID(msgElem->par,
                                            WXA_ME_TEXT_LTR, "SXM-1355043",
                                            WXA_ME_TEXT_LTR_LC, "SXM-1355300",
                                            WXA_ME_TEXT_FIG, "SXM-1355304"),
                                      "Failed to parse Free Text for PAR %u (%s)",
                                      msgElem->par, sxm_sdk_format_result(rc));
                    }
                }
                break;

                case WXA_ME_PHONEME:
                {
                    byte len;

                    DEBUG_PKT("PHONEME (%d) SKIP", WXA_ME_PHONEME);
                    NEXT_TO(byte, len, WXA_PHONEME_LENGTH_BITLEN); // L
                    SKIP(WXA_PHONEME_BITLEN(len)); // PHON
                    bSkippedElem = TRUE;
                }
                break;

                case WXA_ME_LARGE_CONTAINER:
                {
                    byte len;
                    DEBUG_PKT("LARGE_CONTAINER (%d) SKIP", WXA_ME_LARGE_CONTAINER);
                    NEXT_TO(byte, len, WXA_LARGE_CONTAINER_LENGTH_BITLEN); // L
                    SKIP(WXA_LARGE_CONTAINER_BITLEN(len));
                    bSkippedElem = TRUE;
                }
                break;

                case WXA_ME_SMALL_CONTAINER:
                {
                    byte len;
                    DEBUG_PKT("CONTAINER (%d) SKIP", WXA_ME_SMALL_CONTAINER);
                    NEXT_TO(byte, len, WXA_SMALL_CONTAINER_LENGTH_BITLEN); // L
                    SKIP(WXA_SMALL_CONTAINER_BITLEN(len)); // UNKNOWN
                    bSkippedElem = TRUE;
                }
                break;

                case WXA_ME_FILE_LINK:
                {
                    BSKIP(2 /* upper-letter */); // FLINK
                    bSkippedElem = TRUE;
                }
                break;

                case WXA_ME_PHONE_NUMBER:
                {
                    WxaMsgElemPhone *phone = &msgElem->uData.phone;

                    DEBUG_PKT("PHONE_NUMBER (%d) ", (int)msgElem->par);

                    NEXT_TO(byte, phone->int_id, WXA_PHONE_NUMBER_INT_BITLEN);

                    NEXT_TO(ushort, phone->area_code, WXA_PHONE_NUMBER_AREA_BITLEN);

                    NEXT_TO(ushort, phone->exch_code, WXA_PHONE_NUMBER_EXCH_BITLEN);

                    NEXT_TO(ushort, phone->number, WXA_PHONE_NUMBER_NUM_BITLEN);

                    if ((phone->int_id != WXA_PHONE_NUMBER_INT_US) &&
                        (phone->int_id != WXA_PHONE_NUMBER_INT_CANADA) &&
                        (phone->int_id != WXA_PHONE_NUMBER_INT_MEXICO))
                    {
                        ERROR_PKT_EXT("SXM-1356002",
                                  "Unsupported phone international-code %u",
                                  (uint)phone->int_id);
                        rc = SXM_E_ERROR;
                        break;
                    }
                }
                break;

                case WXA_ME_SYSTEM_PRIORITY:
                {
                    NEXT_TO(byte, msgElem->uData.system_priority,
                            WXA_SYSTEM_PRIORITY_BITLEN);

                    DEBUG_PKT("SYSTEM_PRIORITY (%d) %u",
                              WXA_ME_SYSTEM_PRIORITY,
                              (uint)msgElem->uData.system_priority);
                }
                break;

                default:
                {
                    ERROR_PKT_EXT("SXM-1378689",
                        "Unknown parameter %u", msgElem->par);
                    rc = SXM_E_ERROR;
                }
                break;
            }
        }
        else
        {
            DEBUG_PKT("ELEM ID %d, FMT: %02X, PAR %04X",
                msgElem->id, msgElem->fmt, msgElem->par);

            // Theoretically the element may have reference to
            // LUT CLASS 1 table thus assume we want to do the
            // intersection check
            bLocationElement = TRUE;
        }

        // Check the error over here since in certain condition
        // if the string error occurs and current element is a
        // first element in the message
        if ((0 != pkt->err) && (msgElem == &msg->elements[0]))
        {
            // This is a first message element after the message
            // delimiter and let' assume this is a stuffing bits
            rc = SXM_E_OK;
            break;
        }

        if (rc != SXM_E_OK)
        {
            // Stop parsing due to error
            ERROR_PKT("Parsing has been interrupted (%s)",
                      sxm_sdk_format_result(rc));
            break;
        }

        // Check the intersection if the element is applicable for this
        if ((bNeededMsg == FALSE) && (bLocationElement == TRUE))
        {
            rc = wxa_msg_elem_has_intersection(&s->db, hdr, msgElem,
                                               &s->collection.mbr);
            if (rc == SXM_E_OK)
            {
                bNeededMsg = TRUE;
            }
            else if (rc == SXM_E_NOENT)
            {
                // Since the error code is not bad, but simply says that
                // location has no intersection with MBR we may continue
                DEBUG_PKT("This location has no intersection, but its' fine");
                rc = SXM_E_OK;
            }
            else
            {
                ERROR_PKT("Failed to do match via LUT (%s)",
                          sxm_sdk_format_result(rc));
            }
        }

        if (bSkippedElem == TRUE)
        {
            DEBUG_PKT("Skip element");
            // Skip the element
            if (msgElem == &msg->stashElement)
            {
                wxa_msg_elem_destroy(msgElem, 1U);
                memset(msgElem, 0, sizeof(*msgElem));
            }
            else
            {
                --msgElem;
            }
            if (0 != pkt->err)
            {
                wxa_msg_elem_destroy(&msg->elements[0], msg->elements_count);
            }
        }
        else if (bStartMsg == TRUE)
        {
            // Count the elements
            if (msgElem == &msg->stashElement)
            {
                msg->elements_count = (ushort)ARRAY_SIZE(msg->elements);
                wxa_msg_elem_destroy(msgElem, 1U);
                memset(msgElem, 0, sizeof(*msgElem));
            }
            else
            {
                msg->elements_count = (ushort)(msgElem - &msg->elements[0] + 1);
            }

            if (bNeededMsg == TRUE)
            {
                DEBUG_PKT("Message is needed");

                rc = wxa_msg_store(s, msg, coll, hdr);
                if (rc != SXM_E_OK)
                {
                    wxa_msg_elem_destroy(&msg->elements[0], msg->elements_count);
                    ERROR_UTL("Failed to store message (%s)",
                              sxm_sdk_format_result(rc));
                    break;
                }
                else
                {
                    // Since this point ownership of the messages went to the
                    // collection.
                    msg->elements_count = 0;
                    // The AU is needed since it has at least one message
                    // for the collection area
                    bAuNeeded = TRUE;
                }
            }
            else
            {
                wxa_msg_elem_destroy(&msg->elements[0], msg->elements_count);
                DEBUG_PKT("Reject the message");
            }
        }
    } while (!pkt->err);

    SXM_WXALERTS_LOG_ALERT_MESSAGE_DATA_COMPLETE(hdr->carid, hdr->state, hdr->laguage,
                                                 hdr->state_version, 0, 0, 0, 0);

    if ((rc == SXM_E_OK) && (bAuNeeded == FALSE))
    {
        rc = SXM_E_NOENT;
    }

    return rc;
}

/***************************************************************************//**
 *  Destroys the single message item
 *
 * \param[in] elem address of the array of message elements
 * \param[in] count number of elements addressed by \c elem.
 *
 ******************************************************************************/
static void wxa_msg_elem_destroy(WxaMsgElem *elem, ushort count)
{
    while (count --> 0)
    {
        if (0 == elem->id)
        {
            void *mem_to_free = NULL;
            switch (elem->par)
            {
                case WXA_ME_POLYGON_DEFINITION:
                    mem_to_free = elem->uData.polygon;
                    elem->uData.polygon = NULL;
                    break;
                case WXA_ME_TEXT_FIG:
                case WXA_ME_TEXT_LTR:
                case WXA_ME_TEXT_LTR_LC:
                    mem_to_free = elem->uData.text;
                    elem->uData.text = NULL;
                    break;
            }

            if (NULL != mem_to_free)
            {
                sxe_free(mem_to_free);
            }
        }

        ++elem;
    }

    return;
}

/***************************************************************************//**
 *  Destroys the messages and all associated items
 *
 * \param[in] msg reference to a valid message to be destroyed.
 * 
 ******************************************************************************/
static void wxa_msg_destroy(WxaMsg *msg)
{
    wxa_msg_elem_destroy(&msg->elements[0], msg->elements_count);
    sxm_list_free(msg);
}

/***************************************************************************//**
 *  Perform the LUT related data extraction for the element
 *
 * \param[in] bld active message builder
 * \param[in] len element's length which has been process and the format should
 *                be applied for.
 *
 ******************************************************************************/
static void wxa_msg_apply_format(WxaMsgBulder *bld, size_t len)
{
    static const WxaFmtTailSymbol tail_symbols[] =
    {
        /* 00 */ {""  , 0},
        /* 01 */ {" " , 1},
        /* 10 */ {", ", 2},
        /* 11 */ {". ", 2}
    };
    const WxaFmtTailSymbol *tail_symbol;

    // BIT 3 (CAP)
    if (WXA_MSG_FMT_IS_CAP(bld->elem->fmt))
    {
        *(bld->out_iter - len) = (char)toupper(*(bld->out_iter - len));
    }

    // BIT 2-1 (TAIL)
    tail_symbol = &tail_symbols[WXA_MSG_FMT_TAIL(bld->elem->fmt)];
    if (tail_symbol->len)
    {
        // Add *tail* sequence
        len = (size_t)(bld->out_end - bld->out_iter);
        if (len > tail_symbol->len)
        {
            len = tail_symbol->len;
        }
        if (len)
        {
            memcpy(bld->out_iter, tail_symbol->text, len);
            bld->out_iter += len;
        }
    }

    // BIT 0 (BKR)
    if (WXA_MSG_FMT_BRK(bld->elem->fmt))
    {
        const size_t size_to_write =
            MIN((sizeof("\n") - 1),
                (size_t)(bld->out_end - bld->out_iter));
        if (size_to_write > 0)
        {
            memcpy(bld->out_iter, "\n", size_to_write);
            bld->out_iter += size_to_write;
        }
        else
        {
            DEBUG_EXT("Not enough space to put the EOL symbol");
        }
    }

    return;
}

/***************************************************************************//**
 *  Perform the LUT related data extraction for the element
 *
 * \param[in] s Pointer to the WxAlerts Service information.
 * \param[in] bld active message builder
 *
 * \retval SXM_E_OK in case of success
 * \retval SXM_E_ERROR there is no table associated with the message item which
 *                     is being extracted from LUT.
 * \retval SXM_E_NOENT there is no data inside the table for the message
 *                     item which is being extracted from LUT.
 *
 ******************************************************************************/
static SXMResultCode wxa_msg_extract_lut(WxaService *s,
                                         WxaMsgBulder *bld)
{
    SXMResultCode rc = SXM_E_OK;
    const WxaMessageTable *table;

    WXA_DB_LOCK(&s->db);

    // Find the table based on the ref-id
    table = wxa_au_header_table(bld->msg->hdr, bld->elem->id);
    if (NULL == table)
    {
        // We cannot process this message since the element
        // reference some table out of the message's tables
        ERROR_PKT("Failed to find table for %d. Skip message",
            bld->elem->id);
        rc = SXM_E_ERROR;
    }
    else
    {
        const char *str_item = NULL;
        switch (table->cls)
        {
            case WXA_TFILE_TABLE_CLASS_ALERT_TYPE:
            {
                WxaDBRowClass0 row;
                rc = sxm_wxa_db_query_cls0(&s->db,&s->db.stable, table->id,
                    bld->msg->hdr->laguage, bld->elem->par, &row, NULL);
                if (rc == SXM_E_OK)
                {
                    str_item = row.atext;
                    if (bld->out->alerts.count < SXM_WXALERTS_MSG_ALERT_TYPES_MAX)
                    {
                        bld->out->alerts.items[bld->out->alerts.count++] =
                            WXA_ALERT_TYPE_PACK(table->id, bld->elem->par);
                    }
                    else
                    {
                        ERROR_PKT("No more room for alert types");
                    }
                }
                else
                {
                    ERROR_PKT("Failed to extract CLASS 0 (%s)",
                              sxm_sdk_format_result(rc));
                }
            }
            break;
            case WXA_TFILE_TABLE_CLASS_ALERT_LOCATION:
            {
                ushort tabindex;
                WxaDBRowClass1 row;

                tabindex =
                    WXA_FIELD_EXISTS(table->tab_index) ?
                        // If the TABINDEX specified use it directly
                        WXA_FIELD_VAL(table->tab_index) :
                        // If the TABINDEX is not specified use the STATE field
                        // from the AU header.
                        SXM_WXALERTS_STATE(bld->msg->hdr->state);

                rc = sxm_wxa_db_query_cls1(&s->db, &s->db.stable, table->id,
                                           bld->msg->hdr->laguage,
                                           tabindex, bld->elem->par, &row, NULL, NULL);
                if (rc == SXM_E_OK)
                {
                    str_item = row.ltext;

                    if (bld->out->locations.count < SXM_WXALERTS_MSG_LOCATION_MAX)
                    {
                        bld->out->locations.items[bld->out->locations.count++] =
                            WXA_ALERT_LOCATION_PACK(table->id,
                                                    tabindex, bld->elem->par);
                    }
                }
                else
                {
                    ERROR_PKT("Failed to extract CLASS 1 (%s)",
                              sxm_sdk_format_result(rc));
                }
            }
            break;
            case WXA_TFILE_TABLE_CLASS_PHRASE:
            {
                WxaDBRowClass2 row;
                rc = sxm_wxa_db_query_cls2(&s->db, &s->db.stable, table->id,
                        bld->msg->hdr->laguage, bld->elem->par, &row, NULL);
                if (rc == SXM_E_OK)
                {
                    str_item = row.cptext;
                }
                else
                {
                    ERROR_PKT("Failed to extract CLASS 2 (%s)",
                              sxm_sdk_format_result(rc));
                }
            }
            break;
        }

        if ((rc == SXM_E_OK) && (NULL != str_item))
        {
            const size_t size_to_write =
                MIN(strlen(str_item), (size_t)(bld->out_end - bld->out_iter));
            if (size_to_write > 0)
            {
                memcpy(bld->out_iter, str_item, size_to_write);
                bld->out_iter += size_to_write;
                wxa_msg_apply_format(bld, size_to_write);
            }
            else
            {
                ERROR_PKT("Not enough space to put string '%s'", str_item);
            }
        }
        else
        {
            ERROR_PKT("LUT extraction has been failed");
        }
    }

    WXA_DB_UNLOCK(&s->db);

    return rc;
}

/***************************************************************************//**
 *  Perform the not-LUT related data extraction for the element
 *
 * \param[in] bld active message builder
 *
 ******************************************************************************/
static void wxa_msg_extract_index0(WxaMsgBulder *bld)
{
    int written_len;
    const SXMTime_t timeval = bld->elem->uData.time + (SXMTime_t)sxm_time_get_utc_offset() * SECONDS_IN_MINUTE;

    switch (bld->elem->par)
    {
        case WXA_ME_ALERT_EVENT_START:
        {
            bld->out->mask |= SXM_WXALERTS_MASK_START_TIME;
            bld->out->start_time = bld->elem->uData.time;
        } /* LET PASS THROUGH */
        case WXA_ME_ALERT_EVENT_END:
        {
            if (bld->elem->par == WXA_ME_ALERT_EVENT_END)
            {
                bld->out->mask |= SXM_WXALERTS_MASK_END_TIME;
                bld->out->end_time = bld->elem->uData.time;
            }
        } /* LET PASS THROUGH */
        case WXA_ME_GENERIC_TIME:
        {
            SXMTime timeinfo;
            memset(&timeinfo, 0, sizeof(timeinfo));

            sxm_time_decode(timeval, &timeinfo);
            written_len =
                sxm_snprintf(bld->out_iter, (size_t)(bld->out_end - bld->out_iter),
                    WXA_ME_TIME_FRMT,
                    timeinfo.mon, timeinfo.day, timeinfo.year % 100,
                    timeinfo.hour, timeinfo.min, timeinfo.sec);
            if ((bld->out_iter + written_len) < bld->out_end)
            {
                bld->out_iter += written_len;
            }
            else
            {
                bld->out_iter = bld->out_end;
            }
            
            wxa_msg_apply_format(bld, (size_t)written_len);
        }
        break;
        case WXA_ME_POLYGON_DEFINITION:
        {
            if (bld->out->polygons.count < SXM_WXALERTS_MSG_POLYGON_MAX)
            {
                SXMWXAlertPolygon *item =
                    &bld->out->polygons.items[bld->out->polygons.count++];
                *item = bld->elem->uData.polygon->polygon;
            }
            else
            {
                ERROR_PKT("No more room for free polygons");
            }
        }
        break;
        case WXA_ME_TEXT_LTR:
        case WXA_ME_TEXT_LTR_LC:
        case WXA_ME_TEXT_FIG:
        {
            const size_t size_to_write =
                MIN(strlen(bld->elem->uData.text),
                    (size_t)(bld->out_end - bld->out_iter));
            if (size_to_write > 0)
            {
                memcpy(bld->out_iter, bld->elem->uData.text, size_to_write);
                bld->out_iter += size_to_write;
                wxa_msg_apply_format(bld, size_to_write);
            }
            else
            {
                ERROR_PKT("Not enough space to put string '%s'",
                    bld->elem->uData.text);
            }
        }
        break;
        case WXA_ME_PHONE_NUMBER:
        {
            const WxaMsgElemPhone *phone = &bld->elem->uData.phone;
            const char *int_code_s = "";
            if ((phone->int_id == WXA_PHONE_NUMBER_INT_US) ||
                (phone->int_id == WXA_PHONE_NUMBER_INT_CANADA))
            {
                int_code_s = WXA_PHONE_NUMBER_INT_US_CAN_S;
            }
            else if (phone->int_id == WXA_PHONE_NUMBER_INT_MEXICO)
            {
                int_code_s = WXA_PHONE_NUMBER_INT_MEXICO_S;
            }
            written_len = sxm_snprintf(bld->out_iter,
                            (size_t)(bld->out_end - bld->out_iter),
                            WXA_PHONE_NUMBER_FRMT,
                            int_code_s, (int)phone->area_code,
                            (int)phone->exch_code, (int)phone->number);
            if ((bld->out_iter + written_len) < bld->out_end)
            {
                bld->out_iter += written_len;
            }
            else
            {
                bld->out_iter = bld->out_end;
            }
            wxa_msg_apply_format(bld, (size_t)written_len);
        }
        break;
        case WXA_ME_SYSTEM_PRIORITY:
        {
            bld->out->mask |= SXM_WXALERTS_MASK_PRIORITY;
            bld->out->priority = bld->elem->uData.system_priority;
        }
        break;
    }

    return;
}

/***************************************************************************//**
 *  Adds message to the collection
 *
 * \param[in] collection reference to the active collection instance
 * \param[in] msg reference to the message which should be added to the collection
 * 
 * \retval SXM_E_OK in case of success
 * \retval SXM_E_NOMEM in case of lack of memory to complete the operation
 * \retval SXM_E_STATE the collection is in the wrong state
 *
 ******************************************************************************/
static SXMResultCode wxa_collection_add_msg(WxaCollection *collection, WxaMsg *msg)
{
    SXMResultCode rc;
    if (collection->state > WXA_COLLECTION_STATE_IDLE)
    {
        rc = (SXMResultCode)sxm_list_add(&collection->messages, (ptr)msg, TRUE, NULL);
    }
    else
    {
        rc = SXM_E_STATE;
    }

    return rc;
}

/***************************************************************************//**
 *  Remove all messages which are belong to collection. In case
 *  if c-file collection provided only messages which are belong
 *  to this collection will be removed
 *
 * \param[in] collection reference to the active collection instance
 * \param[in] coll the AU collection which has messages to be removed
 *
 ******************************************************************************/
static void wxa_collection_clean_messages(WxaCollection *collection,
                                          const WxaCFileAUCollection *coll)
{
    SXMListEntry *entry = sxm_list_first(&collection->messages);

    while (entry)
    {
        WxaMsg *msg = (WxaMsg*)sxm_list_data(entry);
        SXMListEntry *entry_to_remove = entry;

        entry = sxm_list_next(entry);
        if (!coll || (coll == msg->coll))
        {
            SXMResultCode rc;
            rc = (SXMResultCode)sxm_list_remove(&collection->messages, entry_to_remove);
            if (rc != SXM_E_OK)
            {
                ERROR_UTL("Failed to remove message from the list (%s)",
                          sxm_sdk_format_result(rc));
            }
            wxa_msg_destroy(msg);
        }
    }

    return;
}

/***************************************************************************//**
 *  Callback function called by the framework for each W/S
 *                Alerts data packed received over the SXi.
 *
 * \param[in] buff address to the memory where the complete AU lays
 * \param[in] pl size of the AU addressed by \c buff
 * \param[in] dsuser optional, not used here
 *
 ******************************************************************************/
void sxm_wxa_complete_au(byte *buff, int pl, ptr dsuser)
{
    SXMBitBuff bitBuffer;
    SXMBitBuff *pkt = &bitBuffer;

    UNUSED_VAR(dsuser);

    ENTER_PKT("buff: %p, pl: %d", buff, pl);

#ifdef SXM_DEBUG_PKT_METRICS
    // Update statistics
    ++wxalerts_packets;
    wxalerts_bytes += pl;
#endif //#ifdef SXM_DEBUG_PKT_METRICS

    sxm_bitbuff_setup(pkt, buff, (uint)pl - CRC_BYTELEN);
    wxa_handle_completed_packet(service, pkt, buff, (uint)pl);

    LEAVE_PKT("");

    return;
}

/***************************************************************************//**
 *  This function starts the W/S Alerts protocol
 *
 * \param[in] s Pointer to the WxAlerts Service information.
 *
 * \retval SXM_E_OK the protocol part has been started
 * \retval SXM_E_PIPE c-file creation procedure has been failed due to I/O issues
 * \retval SXM_E_NOMEM there is not enough memory to start the protocol
 *
 ******************************************************************************/
SXMResultCode sxm_wxa_protocol_start(WxaService *s)
{
    SXMResultCode rc;

    service = s;

    ENTER_PKT("s: %p", s);

    // Initialize collection
    sxm_mutex_init(&s->collection.coll_mutex, SXM_MUTEX_TYPE_REGULAR);
    sxm_list_create(&s->collection.messages, SXM_LIST_PREALLOCATED);

    // Initialize Update
    sxm_wxa_update_init(s);

    // No RFD is received so far
    s->rfd.state = WXA_RFD_STATE_IDLE;

    // Initialize c-file
    rc = wxa_cfile_init(service);
    if (rc != SXM_E_OK)
    {
        ERROR_PKT("Failed to init CFile (%s)", sxm_sdk_format_result(rc));
    }

    LEAVE_PKT("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 *  This function stops the W/S Alerts protocol
 *
 * \param[in] s Pointer to the WxAlerts Service information.
 *
 ******************************************************************************/
void sxm_wxa_protocol_stop(WxaService *s)
{
    if ((NULL != s) && (NULL != service))
    {
        ENTER_PKT("");

        if (s->collection.state != WXA_COLLECTION_STATE_IDLE)
        {
            sxm_wxa_protocol_remove(s);
        }

        wxa_cfile_uninit(s);

        /* Remove collection */
        sxm_list_destroy(&s->collection.messages);
        sxm_mutex_destroy(&s->collection.coll_mutex);

        LEAVE_PKT("");

        service = NULL;
    }

    return;
}

/***************************************************************************//**
 * Creates new request
 *
 * \param[in] s Pointer to the WxAlerts Service information.
 * \param[in] mbr a pointer to a Map Rectangle over \b which data are collected
 * \param[in] notification a pointer to the notification callback routine
 * \param[in] userctx a user context value supplied on the callback.
 *
 ******************************************************************************/
void sxm_wxa_protocol_request(WxaService *s, const SXMMBR *mbr,
                              SXMWXAlertsNotification notification,
                              ptr userctx)
{
    ENTER_REQ("s: %p, mbr: %p", s, mbr);

    LOCK(s->collection.coll_mutex);

    s->collection.notification = notification;
    s->collection.userctx = userctx;
    s->collection.mbr = *mbr;
    s->collection.state = WXA_COLLECTION_STATE_ACTIVE;

    UNLOCK(s->collection.coll_mutex);

    LEAVE_REQ("");

    return;
}

/***************************************************************************//**
 * Modifies current request
 *
 * \param[in] s Pointer to the WxAlerts Service information.
 * \param[in] mbr new collection area
 *
 * \retval SXM_E_OK modification has been done
 *
 ******************************************************************************/
SXMResultCode sxm_wxa_protocol_modify(WxaService *s, const SXMMBR *mbr)
{
    SXMResultCode rc;

    ENTER_REQ("s: %p, mbr: %p", s, mbr);

    LOCK(s->collection.coll_mutex);

    // Set up new MBR
    s->collection.mbr = *mbr;

    // TODO: We may check the new MBR lays within the previous one, thus
    //       we need to check only existing messages and remove those of them which
    //       are not needed for the new MBR
    wxa_collection_clean_messages(&s->collection, NULL);

    UNLOCK(s->collection.coll_mutex);

    // Recreate the collection's messages looking trough all AUs
    rc = wxa_cfile_coll_parse_all(s);
    if (rc == SXM_E_NOENT)
    {
        // API is good, but nothing to see
        rc = SXM_E_OK;
    }

    LEAVE_REQ("%s", sxm_sdk_format_result(rc));

    return rc;
}

/***************************************************************************//**
 * Removes current request
 *
 * \param[in] s Pointer to the WxAlerts Service information.
 *
 ******************************************************************************/
void sxm_wxa_protocol_remove(WxaService *s)
{
    WxaCollection *collection = &s->collection;
    ENTER_REQ("s: %p", s);

    LOCK(collection->coll_mutex);

    s->collection.state = WXA_COLLECTION_STATE_IDLE;

    // Clean up application's input
    collection->notification = NULL;
    collection->userctx = NULL;
    memset(&collection->mbr, 0, sizeof(SXMMBR));

    // Remove all messages which are associated with the collection to release
    // additional resources.
    collection->extraction_iter = NULL;
    wxa_collection_clean_messages(collection, NULL);

    UNLOCK(collection->coll_mutex);

    // Remove all resources allocated for the DB. Since we have no idea
    // why the application removes the collection there is an assumption
    // it wants to release some resources for other needs and all we shall
    // do in this case release as many resources as the service can. In case
    // if new collection is created right after the removal all DB data will
    // be loaded in the usual way.
    WXA_DB_LOCK(&s->db);
    sxm_wxa_db_unload(&s->db);
    WXA_DB_UNLOCK(&s->db);

    LEAVE_REQ("");

    return;
}

/***************************************************************************//**
 * Begins extraction
 *
 * \param[in] s Pointer to the WxAlerts Service information.
 *
 ******************************************************************************/
void sxm_wxa_protocol_begin(WxaService *s)
{
    LOCK(s->collection.coll_mutex);

    s->collection.state = WXA_COLLECTION_STATE_EXTRACTING;

    s->collection.extraction_iter =
        sxm_list_first(&s->collection.messages);

    UNLOCK(s->collection.coll_mutex);

    return;
}

/***************************************************************************//**
 * Extracts the next message from the collection
 *
 * \param[in] s Pointer to the WxAlerts Service information.
 * \param[out] msg a pointer to a WxAlerts structure to be filled up
 *                 by the service
 * \retval SXM_E_OK message has been extracted
 * \retval SXM_E_NOENT the end-of-least reached. No more messages to extract.
 *
 ******************************************************************************/
SXMResultCode sxm_wxa_protocol_extract(WxaService *s, SXMWXAlertObject *msg)
{
    SXMResultCode rc = SXM_E_OK;

    LOCK(s->collection.coll_mutex);

    if (NULL == s->collection.extraction_iter)
    {
        rc = SXM_E_NOENT;
    }
    else
    {
        WxaMsgBulder bld;
        ushort elem_iter;

        // Initialize the builder
        memset(msg, 0, sizeof(*msg));
        bld.msg =
            (const WxaMsg*)sxm_list_data(s->collection.extraction_iter);
        bld.elem = &bld.msg->elements[0];

        bld.out = msg;
        bld.out->state = bld.msg->hdr->state;
        bld.out->language = (SXMWXAlertsLang)bld.msg->hdr->laguage;

        bld.out_iter = msg->text;
        bld.out_end = msg->text + sizeof(msg->text) - 1;

        // Make sure the buffer contains zeros in order
        // to be able to use strncpy and similar function
        // w/ no additional code for appending nil-terminators.
        memset(bld.out_iter, 0, sizeof(msg->text));

        s->collection.extraction_iter =
            sxm_list_next(s->collection.extraction_iter);

        // Look through all elements to build up the message
        for (elem_iter = 0;
             (elem_iter < bld.msg->elements_count) && (rc == SXM_E_OK);
             ++elem_iter, ++bld.elem)
        {
            if (!bld.elem->id)
            {
                wxa_msg_extract_index0(&bld);
                rc = SXM_E_OK;
            }
            else
            {
                rc = wxa_msg_extract_lut(s, &bld);
            }
        }

        if (rc != SXM_E_OK)
        {
            memset(msg, 0, sizeof(*msg));
        }
        else
        {
            // Create enhanced message signature based on state and broadcasted
            // signature value in order to aid application in detecting unchanged
            // messages
            bld.out->signature = ((uint)bld.msg->hdr->state << 16U) | bld.msg->msgsig;
        }
    }

    UNLOCK(s->collection.coll_mutex);

    return rc;
}

/***************************************************************************//**
 * Ends active extraction
 *
 * \param[in] s  Pointer to the WxAlerts Service information.
 *
 ******************************************************************************/
void sxm_wxa_protocol_end(WxaService *s)
{
    LOCK(s->collection.coll_mutex);

    s->collection.state = WXA_COLLECTION_STATE_ACTIVE;

    s->collection.extraction_iter = NULL;

    UNLOCK(s->collection.coll_mutex);

    return;
}

/***************************************************************************//**
 * Parses RFD update metadata from an incoming packet
 * and updates the corresponding structure in the service.
 *
 * \param[in] s  Pointer to the WxAlerts Service information.
 * \param[in] pkt the SXM BitBuff containing packet data
 * \param[in] wxapacket a pointer to an W/S Alerts Packet
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_ERROR  Parsing error
 *
 ******************************************************************************/
static SXMResultCode wxa_handle_meta_packet(WxaService *s, SXMBitBuff *pkt,
                                            WxaPacket *wxapacket)
{
    SXMRfdMetadata rfd;
    SXMResultCode rc = SXM_E_OK;
    uint ret;

    ENTER_UPD("");

    if (s->rfd.state != WXA_RFD_STATE_IDLE) {
        DEBUG_UPD("Ignored metadata since RFD collection in progress");
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_NOENT));
        return SXM_E_NOENT;
    }

    if (service->rfd.received == TRUE) {
        uint crc = sxm_crc32_get(wxapacket->buff, wxapacket->len);
        if (crc == service->rfd.meta_crc) {
            DEBUG_UPD("Metadata already processed. AU CRC 0x%X", crc);
            LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_NOENT));
            return SXM_E_NOENT;
        }
    }

    ret = sxm_crc32_check(wxapacket->buff, wxapacket->len, &wxapacket->crc);
    if (ret == 0) {
        WARN_UPD_EXT("SXM-1490535",
            "Metadata CRC check failed. AU CRC: 0x%X, CARID: %u",
            wxapacket->crc, (uint)wxapacket->carid);
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_BAD_CRC));
        return SXM_E_BAD_CRC;
    }

    if (0 != sxm_rfd_parse(pkt, &rfd)) {
        ERROR_UPD_EXT("SXM-1490540", "Failed to parse RFD metadata");
        rc = SXM_E_ERROR;
    }
    else if (rfd.name[0] != WXA_UPDATE_PREFIX) {
        // Read the version from the name
        ERROR_UPD_EXT("SXM-1490507",
            "Incorrect file name '%s'", &rfd.name[0]);
        rc = SXM_E_ERROR;
        service->rfd.received = TRUE;
        service->rfd.meta_crc = wxapacket->crc;
    }
    else {
        const uint newVer = (uint)strtol(&rfd.name[1], NULL, 10);

        SXM_WXALERTS_LOG_METADATA_AU(rfd.carid, &rfd.name[0]);

        if (sxm_wxa_db_get_version(&s->db.stable) == newVer) {
            DEBUG_UPD("Version %u is the current one", newVer);
            service->rfd.received = TRUE;
            service->rfd.meta_crc = wxapacket->crc;
        }
        else {
            // Update CRC for the RFD storage
            rfd.crc = wxapacket->crc;
            // Start collecting RFD data
            rc = (SXMResultCode)sxm_lli_rfd_start(s->lli, &rfd);
            if (rc == SXM_E_OK) {
                s->rfd.state = WXA_RFD_STATE_COLLECTING;
                s->rfd.version = newVer;
                EVENT_UPD("STARTED COLLECTING: CARID: %u, FILE: %s",
                          (uint)rfd.carid, &rfd.name[0]);
            }
            else if (rc == SXM_E_NOENT) {
                DEBUG_LLI("Not enough free slots, starting cleanup");
                wxa_protocol_rfd_clean(s);
                rc = (SXMResultCode)sxm_lli_rfd_start(s->lli, &rfd);
                if (rc == SXM_E_OK) {
                    s->rfd.state = WXA_RFD_STATE_COLLECTING;
                    service->rfd.received = TRUE;
                    service->rfd.meta_crc = wxapacket->crc;
                    s->rfd.version = newVer;
                    EVENT_UPD("STARTED COLLECTING: CARID: %u, FILE: %s",
                              (uint)rfd.carid, &rfd.name[0]);
                }
                else {
                    ERROR_UPD("Failed to start update %s (%s)",
                        &rfd.name[0], sxm_sdk_format_result((int)rc));
                    rc = SXM_E_ERROR;
                }
            }
        }
    }

    LEAVE_UPD("%s", sxm_sdk_format_result((int)rc));

    return rc;
}

/***************************************************************************//**
 * This function cleans RFD slots
 *
 * \param[in] s Pointer to the WxAlerts Service information.
 *
 ******************************************************************************/
static void wxa_protocol_rfd_clean(WxaService *s)
{
    int idx;

    ENTER_UPD("s: %p", s);
    for (idx = 0; idx < (int)s->rfd.rfd_options.nslots; ++idx) {
        if (sxm_lli_rfd_status(s->lli, idx, NULL) == SXM_E_OK) {
            sxm_lli_rfd_remove(s->lli, idx);
        }
    }
    LEAVE_UPD("");
    return;
}

/*******************************************************************************
* This is the Service Message handler.
* This function runs once the message has come to via the service's monitor
* queue. Possible messages include:
*
* #WXA_RFD_DONE - this indicates an RFD collection has taken place and all
* related data have been released.
*
* \param[in] msgType message type
* \param[in] msgSize message size
* \param[in] pData   Pointer to message data.
*
********************************************************************************/
void sxm_wxa_msg_hander(uint msgType, uint msgSize, void *pData) {
    UNUSED_VAR(msgSize);
    UNUSED_VAR(pData);

    if (msgType == WXA_RFD_DONE) {
        /* Move back to idle state */
        service->rfd.state = WXA_RFD_STATE_IDLE;
    }
    else {
        DEBUG_API("Unknown message %u", msgType);
    }
}
