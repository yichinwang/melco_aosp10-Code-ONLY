/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
 *
 * \file sxm_igs_protocol.c
 * \author Leslie French
 * \date 12/16/2013
 *
 *   Implementation of the bitstream decoder for igs.
 ********************************************************************************/

#define DEBUG_TAG "igs"

#include "sxm_igs_internal.h"
#include <util/sxm_image_internal.h>

static IgService *service = NULL;

#ifdef SXM_DEBUG_PKT_METRICS
SXESDK_API uint igs_packets = 0;
SXESDK_API uint igs_bytes = 0;
#endif //#ifdef SXM_DEBUG_PKT_METRICS

/*******************************************************************************
 *
 * This private function to commit IGS cycle file sections.
 *
 * \param[out] pStat I/O statistics if requested
 *
 * \retval SXM_E_PIPE       Unable to commit C-File.
 * \retval  SXM_E_OK     Data has been written to file system successfully.
 * \retval  SXM_E_PIPE   Error writing service data to file system
 *
 * \note        The requested section is written to disk, the section
 *              values are updated in the root block, and the root block is the
 *              written.
 *
 ********************************************************************************/
int sxm_igs_commit(SXMIOStat *pStat)
{
    int num;
    uint sec;
    int rc = SXM_E_OK;
    byte sections_update = service->sections_update;

    ENTER_DBF("pStat: %p", pStat);

    /* secure the appropriate section */
    for (sec = IGS_SECTION_FIRST; sec < IGS_SECTION_LAST; ++sec)
    {
        if (ISBITSET(service->sections_update, sec))
        {
            num = sxm_cfile_secure(service->cycle, service->croot, sec, pStat);
            if (num <= 0)
            {
                ERROR_PKT("Unable to store C-File section #%d", sec);
                BITCLRT(byte, service->sections_update, sec);
            }
        }
    }

    /* commit */
    if (service->sections_update != IGS_UPDATE_NONE)
    {
        num = sxm_cfile_commit(service->cycle, service->croot, pStat);
        if (num <= 0)
        {
            rc = SXM_E_PIPE;
        }
    }

    if (sections_update != service->sections_update)
    {
        rc = SXM_E_PIPE;
    }
    service->sections_update ^= sections_update;

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*******************************************************************************
 *
 * This private function to save the contents of image file to the file.
 *
 * \param[in]   where   Pointer to image buffer.
 * \param[in]   fmt     Printf-type format forming file name.
 * \param[in]   id      Reference ID.
 * \param[in]   len     Length in bytes of image file to save.
 *
 * \retval    SXM_E_OK      On success.
 * \retval    SXM_E_PIPE    On failure.
 *
 * \note        The current image file associated with _id_ is opened
 *              and truncated (or created if it does not exist), and the
 *              image contents are (re)written.
 *
 ********************************************************************************/
static int saveImage(byte *where, const char *fmt, int id, int len) {

    int rc = SXM_E_OK;
    char fname[32];

    ENTER_PKT("where: %p, fmt: %s, id: %d, len: %d", where, fmt, id, len);

    sxm_snprintf(&fname[0], sizeof(fname), fmt, id);

    rc = sxm_file_save(IGS_SERVICE_NAME, fname, where, (size_t)len);
    if (rc != 0) {
        rc = SXM_E_PIPE;
        ERROR_PKT("Failed to save image file: %s", fname);
    }

    LEAVE_PKT("%s", sxm_sdk_format_result(rc));

    return rc;
}

/************************************************************************
 *
 *            Collection Layer
 *            ================
 *
 ************************************************************************/

/*******************************************************************************
 *
 * This private function to process OTA Service Reference Messages.
 *
 * \param[in]   pkt         Pointer to bit buffer - SXMBitBuff.
 * \param[out]  ele         Pointer to the database element to be updated.
 * \param[in]   mti         Message type identifier.
 * \param[out]  cb_data     Pointer to the structure with callback data - CbData.
 *
 * \note        Both base layer and overlay layer (static and dynamic) service
 *              reference messages are processed.  The _ele_ argument is a pointer to the
 *              database element that the Service Reference Message is intended to update.
 *              The database is locked on entry to this function.
 *
 ********************************************************************************/
static void service_reference_message(SXMBitBuff *pkt, void *ele, int mti, int *pIndex) {

    uint n, sid;
    ushort q;
    SidRef *ota;
    byte l, k;
    uint i, h, m;
    ushort old_lid;
    byte old_bgid, old_lseq, old_bseq;
    byte old_valid = 1;
    BOOL updateRequired = FALSE;

    ENTER_PKT("mti: %d", mti);

    /* points to OTA static or OTA dynamic SRT */
    ota = (SidRef *) ele;

    /* message sequence number */
    NEXT_TO(ushort, q, 8);

    /* number of SIDs in the message */
    NEXT(n, 8);
    /* length (in bytes) of ref variable data */
    NEXT_TO(byte, l, 8);
    /* length (in bytes) of message header variable data */
    NEXT_TO(byte, h, 8);

    /* process header variable data - device mask */
    if ((h >= 5) && ((NEXT_TO(byte, k,8)) == 0x43 )) {
        NEXT(m, 32);
        SKIP((h - 5) * SXM_ARCH_BITS_IN_BYTE);
    } else if (h >= 5) {
        m = (uint)-1;
        SKIP((h - 1) * SXM_ARCH_BITS_IN_BYTE);
    } else {
        m = (uint)-1;
        SKIP(h * SXM_ARCH_BITS_IN_BYTE);
    }

    if (0 != pkt->err) {
        ERROR_PKT("Failed to parse Service Reference header (mti: %d)", mti);
        return;
    }

    /* ignore message if not for my radio device group */
    if (0 == (m & SXM_IGS_DEVMASK)) {
        DEBUG_PKT("Ignored inappropriate radio device group (0x%x)"
                  " message (mti: %d, seq: %u)", m, mti, q);
        LEAVE_PKT("mti: %d", mti);
        return;
    }

    /* if same sequence number as last time..ignore it, unless it is */
    /* the first one since the service started */
    switch (mti) {

        /* base layer static SRM */
        case 2: {
            if (q == service->srmb) {
                DEBUG_PKT("Duplicate message ignored (mti: %d, seq: %u)", mti, q);
            } else {
                service->srmb = q;
                updateRequired = TRUE;
            }
            break;
        }

        /* overlay layer Static SRM */
        case 112: {
            if (q == service->srmo) {
                DEBUG_PKT("Duplicate message ignored (mti: %d, seq: %u)", mti, q);
            } else {
                service->srmo = q;
                updateRequired = TRUE;
            }
            break;
        }

        /* base layer Dynamic SRM */
        case 8: {
            if (q == service->dsrmb) {
                DEBUG_PKT("Duplicate message ignored (mti: %d, seq: %u)", mti, q);
            } else {
                service->dsrmb = q;
                updateRequired = TRUE;
            }
            break;
        }

        /* overlay layer Dynamic SRM */
        case 118: {
            if (q == service->dsrmo) {
                DEBUG_PKT("Dplicate message ignored (mti: %d, seq: %u)", mti, q);
            } else {
                service->dsrmo = q;
                updateRequired = TRUE;
            }
            break;
        }

        default: {
            WARN_PKT("Dropping unrecognized message (mti: %d)", mti);
            break;
        }
    }

    if (TRUE == updateRequired)
    {
        /* update the service reference table */
        for (i = 0; (i < n) && (i < IGS_MAX_NUMBER_SID_IN_LIST); i++) {
            SidRef s;

            NEXT(sid, 8);
            if ((mti == 112) || (mti == 118))
                sid += 256;
            if (sid >= IGS_SID_MAX)
            {
                WARN_PKT("Max SID is exceeded (%u >= %u)"
                         " in table entry[%u] (mti: %d)",
                         sid, IGS_SID_MAX, i, mti);
                //LID+CHSEARCH+LSEQ+BGID+BSEARCH+BSEQ
                SKIP(8 + 1 + 7 + 8 + 1 + 7);
                /* skip over variable data */
                SKIP(l * SXM_ARCH_BITS_IN_BYTE);
                continue;
            }

            NEXT_TO(ushort, s.lid, 8);
            if (((mti == 112) || (mti == 118)) && (s.lid < 128))
                s.lid = (ushort)(s.lid + 256);
            NEXT_TO(byte, s.search, 1);
            NEXT_TO(byte, s.lseq, 7);
            NEXT_TO(byte, s.bgid, 8);
            NEXT_TO(byte, s.bsearch, 1);
            NEXT_TO(byte, s.bseq, 7);

            if (ota[sid].valid != 0)
            {
                /* from cycle file */
                old_lid = ota[sid].lid;
                old_bgid = ota[sid].bgid;
                old_lseq = ota[sid].lseq;
                old_bseq = ota[sid].bseq;
            }
            else
            {
                /* first OTA */
                old_valid = 0;
                /* from baseline */
                old_lid = service->layout.s[sid].lid;
                old_bgid = service->layout.s[sid].bgid;
                old_lseq = service->layout.s[sid].lseq;
                old_bseq = service->layout.s[sid].bseq;
            }

            /* skip over variable data */
            SKIP(l * SXM_ARCH_BITS_IN_BYTE);

            if (0 != pkt->err)
            {
                ERROR_PKT("Failed to parse table entry[%u] (mti: %d)", i, mti);
                break;
            }

            s.valid = 1;
            ota[sid] = s;

            /* callback */
            if (service->request_callback)
            {
                /* ref id is changed or sequence number is changed or the first OTA msg then callback*/
                BOOL cb_l = FALSE, cb_b = FALSE;
                if ((s.lid != old_lid) || (s.lseq != old_lseq))
                {
                    cb_l = TRUE;
                }

                if ((s.bgid != old_bgid) || (s.bseq != old_bseq))
                {
                    cb_b = TRUE;
                }

                /* notify on change with or no request filter */
                if ((service->request == NULL) ||
                    IGS_SID_ISBITSET(sid))
                {
                    if ((cb_l == TRUE) || ((cb_b == FALSE) && (old_valid == 0)))
                    {
                        IGS_SET_CB_DATA(pIndex, SXM_IMAGE_CHANNEL, SXM_IGS_PRIMARY, sid);
                    }
                    if (cb_b == TRUE)
                    {
                        IGS_SET_CB_DATA(pIndex, SXM_IMAGE_CHANNEL, SXM_IGS_BACKGROUND, sid);
                    }
                }
            }

            BITSET(service->sections_update, IGS_SECTION_SIDREF);
        }

        if (0 == pkt->err) {
            EVENT_PKT("PROCESSED Service Reference Message"
                      " (mti: %d, seq: %u)", mti, q);
        }
        else {
            ERROR_PKT("Failed to parse Service Reference Message"
                      " (mti: %d, seq: %u)", mti, q);
        }
    }

    LEAVE_PKT("mti: %d", mti);

    return;
}

/*******************************************************************************
 *
 * This private function to Process Category Reference Message.
 *
 * \param[in]   pkt           Pointer to bit buffer - SXMBitBuff.
 * \param[out]  ele           Pointer to the database element to be updated.
 * \param[in]   mti           Message type identifier.
 * \param[out]  pIndex        Pointer to the structure with callback data - CbData.
 *
 * \note        If the sequence number of the current message equals the
 *                sequence number of the message previously processed, the
 *                message is ignored, unless it is the first message since
 *                the service has been started.
 *                The graphics database is locked on entry to this function.
 *
 ********************************************************************************/
static void category_reference_message(SXMBitBuff *pkt, void *ele, int mti, int *pIndex) {

    ushort s, n;
    CatRef *ota;
    byte l, cid, k;
    uint i, h, m;

    ENTER_PKT("mti: %d", mti);

    /* points to OTA Category Reference Table */
    ota = (CatRef *) ele;

    /* message sequence number */
    NEXT_TO(ushort, s, 8);

    /* number of categories */
    NEXT_TO(ushort, n, 8);
    /* length (in bytes) of ref entry variable data */
    NEXT_TO(byte, l, 8);
    /* length (in bytes) of header variable data */
    NEXT(h, 8);

    /* process header variable data - device mask */
    if ((h >= 5) && ((NEXT_TO(byte, k, 8)) == 0x43 )) {
        NEXT(m, 32);
        SKIP((h - 5) * SXM_ARCH_BITS_IN_BYTE);
    } else if (h >= 5) {
        m = (uint)-1;
        SKIP((h - 1) * SXM_ARCH_BITS_IN_BYTE);
    } else {
        m = (uint)-1;
        SKIP(h * SXM_ARCH_BITS_IN_BYTE);
    }

    if (0 != pkt->err) {
        ERROR_PKT("Failed to parse Category Reference header (mti: %d)", mti);
    }
    /* ignore message if not for my radio device group */
    else if (0 == (m & SXM_IGS_DEVMASK)) {
        DEBUG_PKT("Ignored inappropriate radio device group (0x%x)"
                  " message (mti: %d, seq: %u)", m, mti, s);
    }
    /* if same sequence number as last time..ignore it, unless it is */
    /* the first one since the service started */
    else if (s == service->crm) {
        DEBUG_PKT("Ignored duplicate message (mti: %d, seq: %u)", mti, s);
    }
    else {
        byte old_valid = 1;
        byte old_id, old_seq;

        /* update the category reference table */
        for (i = 0; (i < n) && (i < IGS_MAX_NUMBER_CAT_IN_LIST); i++) {
            CatRef c;

            NEXT_TO(byte, cid, 8);
            if (cid >= IGS_CAT_MAX)
            {
                WARN_PKT("Max Category ID is exceeded (%u >= %u)"
                         " in table entry[%u] (mti: %d)",
                         cid, IGS_CAT_MAX, i, mti);
                //ID+SEARCH+SEQ
                SKIP(8 + 1 + 7);
                /* skip over variable data */
                SKIP(l * SXM_ARCH_BITS_IN_BYTE);
                continue;
            }
            NEXT_TO(byte, c.id, 8);
            NEXT_TO(byte, c.search, 1);
            NEXT_TO(byte, c.seq, 7);

            if (ota[cid].valid != 0)
            {
                /* from cycle file */
                old_id = ota[cid].id;
                old_seq = ota[cid].seq;
            }
            else
            {
                old_valid = 0;
                /* from baseline */
                old_id = service->layout.c[cid].id;
                old_seq = service->layout.c[cid].seq;
            }

            /* skip over variable data */
            SKIP(l * SXM_ARCH_BITS_IN_BYTE);

            if (0 != pkt->err)
            {
                ERROR_PKT("Failed to parse table entry[%u] (mti: %d)", i, mti);
                break;
            }

            /* save data */
            c.valid = 1;
            ota[cid] = c;

            /* callback if anything changed */
            if (service->request_callback)
            {
                /* ref id is changed or sequence number is changed or the first OTA msg*/
                if ((c.id != old_id) || (c.seq != old_seq) || (old_valid == 0))
                {
                    /* notify on change with or no request filter */
                    if ((service->request == NULL) ||
                        IGS_CID_ISBITSET(cid))
                    {
                        IGS_SET_CB_DATA(pIndex, SXM_IMAGE_CATEGORY, SXM_IGS_BACKGROUND, cid);
                    }
                }
            }

            BITSET(service->sections_update, IGS_SECTION_CATREF);
        }

        if (0 == pkt->err) {
            /* record the message sequence number */
            service->crm = s;

            EVENT_PKT("PROCESSED Category Reference Message"
                      " (mti: %d, seq: %u)", mti, s);
        }
        else {
            ERROR_PKT("Failed to parse Category Reference Message"
                      " (mti: %d, seq: %u)", mti, s);
        }
    }

    LEAVE_PKT("mti: %d", mti);

    return;
}

/*******************************************************************************
 *
 * This private function to Process Large PNG Channel Logo Messages.
 *
 * \param[in]   pkt           Pointer to bit buffer - SXMBitBuff.
 * \param[out]   ele          Pointer to the database element to be updated.
 * \param[in]   mti           Message type identifier.
 * \param[out]   cb_data      Pointer to the structure with callback data - CbData.
 *
 * \note        Both base layer and overlay layer logo messages are processed.
 *              The graphics database is locked on entry to this function.
 *
 ********************************************************************************/
static void logo_message(SXMBitBuff *pkt, void *ele, int mti, int *pIndex) {

    ushort id;
    Logo *ota, l;
    byte k;
    uint m, h;
    int rc = SXM_E_OK;

    ENTER_PKT("mti: %d", mti);

    /* points to OTA Logo Image Info Table */
    ota = (Logo *) ele;

    /* image reference ID */
    NEXT_TO(ushort, id, 8);
    if (mti == 119)
        id = (ushort)(id + 256);

    if (id >= IGS_LOGO_MAX)
    {
        WARN_PKT("Max Logo ID is exceeded (%u >= %u) (mti: %d)",
                 id, IGS_LOGO_MAX, mti);
        LEAVE_PKT("mti: %d", mti);
        return;
    }

    /* build a database entry */
    memset((void *) &l, 0, sizeof(Logo));

    SKIP(1);
    NEXT_TO(byte, l.seq, 7);
    NEXT_TO(byte, l.rev, 8);
    /* bmi */
    SKIP(8);
    /*.r */
    SKIP(8);
    /* g */
    SKIP(8);
    /* b */
    SKIP(8);
    SKIP(1);

    SKIP(1);
    SKIP(6);

    /* length (in bytes) of header variable data */
    NEXT(h, 8);

    /* process header variable data - device mask */
    if ((h >= 5) && ((NEXT_TO(byte, k,8)) == 0x43 )) {
        NEXT(m, 32);
        SKIP((h - 5) * SXM_ARCH_BITS_IN_BYTE);
    } else if (h >= 5) {
        m = (uint)-1;
        SKIP((h - 1) * SXM_ARCH_BITS_IN_BYTE);
    } else {
        m = (uint)-1;
        SKIP(h * SXM_ARCH_BITS_IN_BYTE);
    }

    /* ignore message if not for my radio device group */
    if (0 == (m & SXM_IGS_DEVMASK)) {
        DEBUG_PKT("Ignored inappropriate radio device group (0x%x)"
                  " message (mti: %d)", m, mti);
        LEAVE_PKT("mti: %d", mti);
        return;
    }

    /* length of image in bytes */
    NEXT_TO(ushort, l.len1, 16);

    /* update the table and image file if needed */
    if ((ota[id].valid == 0) || ((ota[id].rev != l.rev) || (ota[id].seq != l.seq))) {

        /* if fail to get an image buffer,.ignore this message */
        byte *pImageData = (byte *)sxe_malloc(l.len1);
        if (pImageData != NULL) {

            /* read logo primary image */
            if (l.len1 == sxm_bitbuff_read_bytes(pkt, l.len1, pImageData)) {

                rc = saveImage(pImageData, "LGOTA%03u.png", id, l.len1);
                if (SXM_E_OK == rc) {

                    ota[id] = l;
                    ota[id].valid = 1;

                    /* callback */
                    if (service->request_callback)
                    {
                        uint i;
                        SidRef *src = (SidRef *) &service->data->p1;
                        SidRef *d = (SidRef *) service->dyn;

                        /* SID references */
                        for (i = 1; i < 384; i++)
                        {
                            if (((d[i].valid) && (d[i].lseq != 127) && (d[i].lid == id)) ||
                                ((src[i].valid) && (src[i].lseq != 127) && (src[i].lid == id)))
                            {
                                /* notify on change with or no request filter */
                                if ((service->request == NULL) ||
                                    IGS_SID_ISBITSET(i))
                                {
                                    IGS_SET_CB_DATA(pIndex, SXM_IMAGE_CHANNEL, SXM_IGS_PRIMARY, i);
                                }
                            }
                        }
                    }

                    BITSET(service->sections_update, IGS_SECTION_LOGO);

                    EVENT_PKT("PROCESSED LOGO image id: %u, seq: %u, rev: %u",
                              id, l.seq, l.rev);
                }
            }
            else {
                ERROR_PKT("Failed to read LOGO primary image"
                    " id: %u, seq: %u, rev: %u",
                    id, ota[id].seq, ota[id].rev);
                rc = SXM_E_ERROR;
            }

            sxe_free(pImageData);
        }
        else {
            ERROR_PKT("Memory allocation error:"
                " failed to get image buffer,"
                " dropping LGOTA%03u.png", id);
            rc = SXM_E_NOMEM;
        }
    }
    else {
        DEBUG_PKT("Image LGOTA%03u.png is already stored (seq: %u, rev: %u)",
                  id, l.seq, l.rev);
    }

    LEAVE_PKT("mti: %d", mti);

    return;
}

/*******************************************************************************
 *
 * This private function to Process Wide Background Image Messages.
 *
 * \param[in]   pkt           Pointer to bit buffer - SXMBitBuff.
 * \param[out]   ele          Pointer to the database element to be updated.
 * \param[in]   mti           Message type identifier.
 * \param[out]   cb_data      Pointer to the structure with callback data - CbData.
 *
 * \note        A Wide Background Image message transports a Wide Background
 *              Image corresponding to a particular Background Image Reference ID
 *              (0-63).  The transported Wide Background Image updates the OTA
 *              Image database. The graphics database is locked on entry to this
 *              function.
 *
 ********************************************************************************/
static void background_message(SXMBitBuff *pkt, void *ele, int mti, int *pIndex) {

    ushort id;
    Back *ota, b;
    byte k;
    uint m, h;
    int rc = SXM_E_OK;

    ENTER_PKT("mti: %d", mti);

    /* points to OTA Background Image Info Table */
    ota = (Back *) ele;

    /* image reference ID */
    NEXT_TO(ushort, id, 8);
    if (id >= IGS_BACK_MAX)
    {
        WARN_PKT("Max Background ID is exceeded (%u >= %u) (mti: %d)",
                 id, IGS_BACK_MAX, mti);
        LEAVE_PKT("mti: %d", mti);
        return;
    }

    /* build a database entry */
    memset((void *) &b, 0, sizeof(Back));

    SKIP(1);
    /* sequence number */
    NEXT_TO(byte, b.seq, 7);
    /* revision */
    NEXT_TO(byte, b.rev, 8);
    /* r */
    SKIP(8);
    /* g */
    SKIP(8);
    /* b */
    SKIP(8);

    /* length (in bytes) of header variable data */
    NEXT(h, 8);

    /* process header variable data - device mask */
    if ((h >= 5) && ((NEXT_TO(byte, k,8)) == 0x43 )) {
        NEXT(m, 32);
        SKIP((h - 5) * SXM_ARCH_BITS_IN_BYTE);
    } else if (h >= 5) {
        m = (uint)-1;
        SKIP((h - 1) * SXM_ARCH_BITS_IN_BYTE);
    } else {
        m = (uint)-1;
        SKIP(h * SXM_ARCH_BITS_IN_BYTE);
    }

    /* ignore message if not for my radio device group */
    if (0 == (m & SXM_IGS_DEVMASK)) {
        DEBUG_PKT("Ignored inappropriate radio device group (0x%x)"
                  " message (mti: %d)", m, mti);
        LEAVE_PKT("mti: %d", mti);
        return;
    }

    /* image length in bytes */
    NEXT_TO(ushort, b.len, 16);

    /* update the table and the image file */
    if ((ota[id].valid == 0) || ((ota[id].rev != b.rev) || (ota[id].seq != b.seq)))
    {
        /* if fail to get an image buffer,.ignore this message */
        byte *pImageData = (byte *) sxe_malloc(b.len);
        if (pImageData != NULL) {

            /* read the image */
            if (b.len == sxm_bitbuff_read_bytes(pkt, b.len, pImageData)) {

                rc = saveImage(pImageData, "BGOTA%03u.jpg", id, b.len);
                if (SXM_E_OK == rc) {

                    ota[id] = b;
                    ota[id].valid = 1;

                    /* callback */
                    if (service->request_callback)
                    {
                        CatRef *c = (void *) &service->data->p0;
                        SidRef *s = (void *) &service->data->p1;
                        SidRef *d = (void *) service->dyn;
                        uint cid, sid;

                        /* category references */
                        for (cid = 1; cid < 32; cid++)
                        {
                            if ((c[cid].valid) && (c[cid].seq != 127) && (c[cid].id == id))
                            {
                                /* notify on change with or no request filter */
                                if ((service->request == NULL) ||
                                    (IGS_CID_ISBITSET(cid)))
                                {
                                    IGS_SET_CB_DATA(pIndex, SXM_IMAGE_CATEGORY, SXM_IGS_BACKGROUND, cid);
                                }
                            }
                        }

                        /* SID references */
                        for (sid = 1; sid < 384; sid++)
                        {
                            if (((d[sid].valid) && (d[sid].bseq != 127) && (d[sid].bgid == id)) ||
                                ((s[sid].valid) && (s[sid].bseq != 127) && (s[sid].bgid == id)))
                            {
                                /* notify on change with or no request filter */
                                if ((service->request == NULL) ||
                                    (IGS_SID_ISBITSET(sid)))
                                {
                                    IGS_SET_CB_DATA(pIndex, SXM_IMAGE_CHANNEL, SXM_IGS_BACKGROUND, sid);
                                }
                            }
                        }
                    }

                    BITSET(service->sections_update, IGS_SECTION_BACK);

                    EVENT_PKT("PROCESSED BACKGROUND image id: %u, seq: %u, rev: %u",
                              id, b.seq, b.rev);
                }
            }
            else {
                ERROR_PKT("Failed to read BACKGROUND image"
                    " id: %u, seq: %u, rev: %u",
                    (int)id, (int)ota[id].seq, (int)ota[id].rev);
            }

            sxe_free(pImageData);
        }
        else {
            ERROR_PKT("Memory allocation error: "
                      "failed to get image buffer,"
                      " dropping BGOTA%03u.jpg", id);
        }
    } else {
        DEBUG_PKT("Ignoring BGOTA%03u.jpg, image is already stored", id);
    }

    LEAVE_PKT("mti: %d", mti);

    return;
}

/*******************************************************************************
 *
 *  This callback function called by the data service collection thread.
 *
 * \param[in]   buff          Pointer to the data buffer.
 * \param[in]   pl            Payload length in bytes.
 * \param[in]   dsuser        Optional, not used here.
 *
 ********************************************************************************/
void sxm_igs_complete_au(byte *buff, int pl, ptr dsuser) {

    SXMBitBuff apkt;
    SXMBitBuff *pkt = &apkt;
    uint crc, plen = (uint)pl;
    int pvn, carid, mti, i, cb_index;
    void *ele;

    ENTER_API("pl: %d", pl);

    UNUSED_VAR(dsuser);

#ifdef SXM_DEBUG_PKT_METRICS
    // Update statistics
    igs_packets++;
    igs_bytes += plen;
#endif //#ifdef SXM_DEBUG_PKT_METRICS

    sxm_bitbuff_setup(pkt, buff, plen - CRC_BYTELEN);
    NEXT_TO(int, pvn, 4);
    NEXT_TO(int, carid, 3);
    SKIP(1);
    if (pvn != 1 || carid != 0) {
        ERROR_PKT("Invalid pvn (%d != 1) or CarId (%d != 0)", pvn, carid);
        return;
    }

    if (sxm_crc32_check(buff, plen, &crc) == 0) {
        WARN_PKT("CRC check failed. AU CRC: 0x%x", crc);
        return;
    }

    /* message type */
    NEXT_TO(int, mti, 8);

    memset(cb_data, 0, sizeof(cb_data));
    cb_index = 0;

    /* lock the database */
    LOCK(service->service_mutex);

    switch (mti) {

    /* Category Reference Table */
    case 1:
        ele = (CatRef *) &service->data->p0;
        category_reference_message(pkt, ele, mti, &cb_index);
        break;

    /* Static Service Reference Message */
    /* base */
    case 2:
    /* overlay */
    case 112:
        ele = (void *) &service->data->p1;
        service_reference_message(pkt, ele, mti, &cb_index);
        break;

    /* Dynamic Service Reference Message */
    /* base */
    case 8:
    /* overlay */
    case 118:
        ele = (void *) service->dyn;
        service_reference_message(pkt, ele, mti, &cb_index);
        break;

    /* Large PNG Channel Logo Message */
    /* base */
    case 9:
    /* overlay */
    case 119:
        ele = (void *) &service->data->p3;
        logo_message(pkt, ele,mti, &cb_index);
        break;

    /* Wide Background Image Message */
    case 10:
    case 110:
        ele = (void *) &service->data->p2;
        background_message(pkt, ele, mti, &cb_index);
        break;

    default:
        break;
    }

    /* unlock the database */
    UNLOCK(service->service_mutex);

    LOCK(service->request_mutex);
    for (i = 0; (i < cb_index) && (service->request_callback != NULL); i++)
    {
        service->request_callback(cb_data[i].img_class,
            cb_data[i].img_type, cb_data[i].img_id);
    }
    UNLOCK(service->request_mutex);

    LEAVE_API("");

    return;
}

/************************************************************************
 *
 *            Protocol Level
 *            ==============
 *
 ************************************************************************/
/*******************************************************************************
 *
 * This function is called to check and load database file.
 *
 * \param[in]   s             Pointer to the IGS Service Object.
 *
 * \retval    SXM_E_NO_DB     If transaction file is missing.
 * \retval    SXM_E_BAD_DB    If transaction file is corrupt.
 * \retval    SXM_E_OK        If success.
 *
 ********************************************************************************/
static int igs_load_dbfile(IgService *s) {

    uint schema;
    int rc;
    uint *pUser;
    Layout *p_root;

    ENTER_DBF("");

    s->dbfile = sxm_tfile_open(IGS_DB_FILE_TYPE, IGS_SERVICE_NAME, "igs", "rb",
                               IGS_SERVICE_NAME, &schema, &rc);

    if (s->dbfile == NULL)
    {
        ERROR_DBF("Failed to open %s file (rc=%d)", IGS_SERVICE_NAME, rc);
    }
    else
    {
        if (schema != IGS_TFILE_SCHEMA_VERSION)
        {
            ERROR_DBF("Failed to open transaction file %d vs expected %d",
                      (int)schema, IGS_TFILE_SCHEMA_VERSION);
            rc = SXM_E_BAD_DB;
        }
        else
        {
            p_root = (Layout *)(void*)sxm_tfile_root(service->dbfile);
            if (p_root == NULL)
            {
                ERROR_DBF("Failed to get root of tfile");
                rc = SXM_E_BAD_DB;
            }
            else
            {
                s->layout = *p_root;
                pUser = sxm_tfile_user(s->dbfile);
                s->db_version = pUser[0];
            }
        }
        sxm_tfile_close(s->dbfile);
        s->dbfile = NULL;
    }

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*******************************************************************************
 *
 * This function is called to start the IGS protocol.
 *
 * \param[in]   ims           Pointer to the IGS Service Object.
 *
 * \retval    SXM_E_NO_DB     If transaction file is missing.
 * \retval    SXM_E_BAD_DB    If transaction file is corrupt.
 * \retval    SXM_E_PIPE      If unable to open/create cycle file.
 * \retval    SXM_E_NOMEM      Out of memory.
 *
 ********************************************************************************/
int sxm_igs_protocol_start(IgService *ims) {

    int rc = SXM_E_OK;

    service = ims;

    ENTER_PKT("ims: %p", ims);

    rc = igs_load_dbfile(ims);

    if (rc == SXM_E_OK) {

        SXMCFileValidationResult validationResult = SXM_CFILE_INVALID;

        service->cycle = sxm_cfile_open_validated(IGS_SERVICE_NAME,
                                    IGS_CFILE_NAME, sizeof(IgsSave),
                                    (ptr*)&service->data, IGS_SERVICE_NAME,
                                    IGS_CFILE_SCHEMA_VERSION,
                                    &validationResult, &rc);
        if (NULL != service->cycle) {

            service->croot = &service->data->g;

            if (SXM_CFILE_FULLY_VALID != validationResult) {

                size_t sz;
                int i;
                char fname[128];

                memset(service->data, 0, sizeof(*(service->data)));

                /* Remove all the stale OTA logo images */
                for (i = 0; i < 384; i++) {
                    sxm_sprintf(fname, "LGOTA%03d.png", i);
                    rc = sxm_file_size(IGS_IMAGE_FILE_TYPE, IGS_SERVICE_NAME, fname, &sz);
                    if (rc != -1) {
                        rc = sxm_file_remove(IGS_IMAGE_FILE_TYPE, IGS_SERVICE_NAME, fname);
                        DEBUG_PKT("Removing OTA image %s (sz=%d)(rc=%d)",
                            fname, sz, rc);
                    }
                }

                /* Remove all the stale OTA background images */
                for (i = 0; i < 64; i++) {
                    sxm_sprintf(fname, "BGOTA%03d.jpg", i);
                    rc = sxm_file_size(IGS_IMAGE_FILE_TYPE, IGS_SERVICE_NAME, fname, &sz);
                    if (rc != -1) {
                        rc = sxm_file_remove(IGS_IMAGE_FILE_TYPE, IGS_SERVICE_NAME, fname);
                        DEBUG_PKT("Removing OTA image %s (sz=%d)(rc=%d)",
                            fname, sz, rc);
                    }
                }

                sxm_cfile_set_format(service->croot,
                                     IGS_SERVICE_NAME,
                                     IGS_CFILE_SCHEMA_VERSION);

                rc = sxm_cfile_add_section(service->croot, 0, CSIZE(CatRef, 32));

                if (SXM_E_OK == rc) {
                    rc = sxm_cfile_add_section(service->croot, 1, CSIZE(SidRef, 384));
                }

                if (SXM_E_OK == rc) {
                    rc = sxm_cfile_add_section(service->croot, 2, CSIZE(Back, 64));
                }

                if (SXM_E_OK == rc) {
                    rc = sxm_cfile_add_section(service->croot, 3, CSIZE(Logo, 384));
                }

                if (SXM_E_OK == rc) {
                    rc = sxm_cfile_secure_all(service->cycle, service->croot, NULL);
                }

                if (SXM_E_OK == rc) {
                    if (SXM_CFILE_NOT_INITIALIZED == validationResult) {
                        DEBUG_PKT("Created CFile");
                    }
                    else {
                        WARN_PKT("Reset CFile");
                    }
                }
                else {
                    ERROR_PKT("Failed to reset CFile (%s)", sxm_sdk_format_result(rc));

                    /* Cleanup */
                    sxe_free(service->data);
                    service->data = NULL;

                    sxm_cfile_close(service->cycle, NULL);
                    service->cycle = NULL;
                }
            }
        }
        else {
            ERROR_PKT("Failed to load CFile (%s)", sxm_sdk_format_result(rc));
        }
    }

    LEAVE_PKT("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*******************************************************************************
 *
 * This function is called to stop the IGS protocol.
 *
 ********************************************************************************/
void sxm_igs_protocol_stop(void) {

    ENTER_PKT("");

    /* cycle file */
    if (service->cycle) {
        /* commit this database table */
        if (sxm_igs_commit(NULL) != SXM_E_OK)
        {
            ERROR_PKT("Unable to store C-File");
        }
        sxm_cfile_close(service->cycle, NULL);
        service->cycle = NULL;
        sxe_free(service->data);
    }

    LEAVE_PKT("");

    service = NULL;
}

/************************************************************************
 *                                                                      *
 *            User Collection and Extraction Requests                   *
 *            =======================================                   *
 *                                                                      *
 ************************************************************************/
/***************************************************************************//**
 *
 * This private Function to load the contents of an image file
 * from the default or OTA database.
 *
 * \param[out]  out           Pointer to the image instance.
 * \param[in]   fname         File name.
 * \param[in]   len           Length in bytes of image file to load.
 *
 * \retval    SXM_E_OK       On success.
 * \retval    SXM_E_NOENT    On failure.
 *
 ********************************************************************************/
static int igs_load(SXMIgsImage *out, const char *fname, size_t len) {
    int err;

    ENTER_EXT("out: %p, fname: %s", out, fname);

    err = sxm_image_init(&out->img, 'F', IGS_SERVICE_NAME, fname, SXM_IMAGE_UNKNOWN_SIZE);
    if (err != SXM_E_OK) {
        DEBUG_EXT("Unable to load file %s", fname);
        err = SXM_E_NOENT;
    }
    else {
        if (len < out->img.size) {
            WARN_EXT("File %s has unexpectd size", fname);
            out->img.size = 0U;
            err = SXM_E_NOENT;
        }
    }

    LEAVE_EXT("%s", sxm_sdk_format_result(err));

    return err;
}

/*******************************************************************************
 *
 * This function processes Get Image Requests.
 *
 * \param[in]   class         Image class.
 * \param[in]   type          Image type.
 * \param[in]   id            Category ID or SID.
 * \param[out]   ret          Pointer to SXMIgsImage container.
 * \param[in]   only_meta     Include or not the image itself.
 *
 * \retval    SXM_E_OK        SXMIgsImage is filled in.
 * \retval    SXM_E_INVAL     If image class or type is invalid.
 * \retval    SXM_E_NOENT     No image entry found.
 *
 ********************************************************************************/
int sxm_igs_protocol_get_image(SXMIgsImageClass sxm_class, SXMIgsImageType type,
                               int id, SXMIgsImage *ret, BOOL only_meta)
{
    int err = SXM_E_INVAL;

    /* trace */
    ENTER_PKT("class: %d, type: %d, id: %d, ret: %p, only_meta: %u",
              sxm_class, type, id, ret, only_meta);

        switch (sxm_class)
        {
            case SXM_IMAGE_CATEGORY:
                err = sxm_igs_protocol_get_category(id, ret, only_meta);
                break;
            case SXM_IMAGE_CHANNEL:
                /* validate the SID */
                if ((id < 1) || (id > SXI_SP_MAX_SID))
                {
                    ERROR_EXT("Invalid Service ID: %d", id);
                    err = SXM_E_INVAL;
                }
                else switch (type)
                {
                    case SXM_IGS_PRIMARY:
                        err = sxm_igs_protocol_get_channel1(id, ret, only_meta);
                        break;
                    case SXM_IGS_SECONDARY:
                        /* Not supported */
                        err = SXM_E_NOENT;
                        break;
                    case SXM_IGS_BACKGROUND:
                        err = sxm_igs_protocol_get_channelb(id, ret, only_meta);
                        break;
                    default:
                        break;
                }
            default:
                break;
        }

    LEAVE_PKT("%s", sxm_sdk_format_result(err));
    return err;
}

/*******************************************************************************
 *
 * This function loads background image to SXMIgsImage container.
 *
 * \param[in]   rid           Background reference id.
 * \param[in]   b             Pointer to background table.
 * \param[in]   d             Default image or not.
 * \param[out]   ret          Pointer to SXMIgsImage container.
 * \param[in]   only_meta     Include or not the image itself.
 *
 * \retval    SXM_E_OK        SXMIgsImage is filled in.
 * \retval    SXM_E_NOENT     No image entry found.
 *
 ********************************************************************************/
int sxm_igs_protocol_load_image_b(SXMIgsImageClass img_class, int id, ushort rid, Back *b,
    BOOL d, SXMIgsImage *ret, BOOL only_meta)
{
    int err = SXM_E_OK;
    char fname[32];

    if (d == TRUE)
    {
        sxm_snprintf(&fname[0], sizeof(fname), "B%03dV%03d.jpg", rid, b->rev);
    }
    else
    {
        sxm_snprintf(&fname[0], sizeof(fname), "BGOTA%03d.jpg", rid);
    }

    if (only_meta == FALSE)
    {
        err = igs_load(ret, fname, b->len);

        /* if load failed on non-default image, then try the default image */
        if ((err != SXM_E_OK) && (rid != 0U))
        {
            rid = 0U;
            b = &service->layout.b[0];
            sxm_snprintf(&fname[0], sizeof(fname), "B000V%03d.jpg", b->rev);
            err = igs_load(ret, fname, b->len);
            DEBUG_EXT("DEFAULT image selected (CID: %d)", id);
        }

        /* if load failed, return SXM_E_NOENT */
        if (err != SXM_E_OK)
        {
            ERROR_EXT("Image load failed (CID: %d)" , id);
            err = SXM_E_NOENT;
        }
        else
        {
            DEBUG_EXT("Extracting image %s (seq: %d, rev: %d, rid: %d)",
                fname, b->seq, b->rev, rid);
        }
    }
    else
    {
        DEBUG_EXT("Meta data of %s (seq: %d, rev: %d, rid: %d)",
                  fname, b->seq, b->rev, rid);
    }

    if (err == SXM_E_OK)
    {
        ret->imageClass = img_class;
        ret->id = (ushort)id;
        ret->img.format = SXM_IMAGE_JPEG;
        ret->imageID.ref_id = rid;
        ret->imageID.seq_num = b->seq;
        ret->imageID.rev_num = b->rev;
        ret->imageID.image_spec = (SXM_IGS_BACKGROUND << 4) | (byte)img_class;
    }

    return err;
}

/*******************************************************************************
 *
 * This function loads logo image to SXMIgsImage container.
 *
 * \param[in]   rid           Logo reference id.
 * \param[in]   b             Pointer to background table.
 * \param[in]   d             Default image or not.
 * \param[out]   ret          pointer to SXMIgsImage container.
 * \param[in]   only_meta     Include or not the image itself.
 *
 * \retval    SXM_E_OK        SXMIgsImage is filled in.
 * \retval    SXM_E_NOENT     No image entry found.
 *
 ********************************************************************************/
int sxm_igs_protocol_load_image_l(SXMIgsImageClass img_class, int id, ushort rid, Logo *l, BOOL d,
    SXMIgsImage *ret, BOOL only_meta)
{
    int err = SXM_E_OK;
    char fname[32];

    if (d == TRUE)
    {
        sxm_snprintf(&fname[0], sizeof(fname), "L%03dV%03d.png", rid, l->rev);
    }
    else
    {
        sxm_snprintf(&fname[0], sizeof(fname), "LGOTA%03d.png", rid);
    }

    if (only_meta == FALSE)
    {
        err = igs_load(ret, &fname[0], l->len1);

        /* if load failed on non-default image, then try the default image */
        if ((err != SXM_E_OK) && (rid != 0))
        {
            rid = 0;
            l = &service->layout.l[0];
            sxm_snprintf(&fname[0], sizeof(fname), "L000V%03d.png", l->rev);
            err = igs_load(ret, &fname[0], l->len1);
            DEBUG_EXT("DEFAULT image selected (SID: %d)", id);
        }

        /* if load failed, return SXM_E_NOENT */
        if (err != SXM_E_OK)
        {
            ERROR_EXT("Image load failed (SID: %d)" , id);
            err = SXM_E_NOENT;
        }
        else
        {
            DEBUG_EXT("Extracting image %s (seq: %d, rev: %d, rid: %d)",
                fname, l->seq, l->rev, rid);
        }
    }
    else
    {
        DEBUG_EXT("Meta data of %s (seq: %d, rev: %d, rid: %d)",
            fname, l->seq, l->rev, rid);
    }

    if (err == SXM_E_OK)
    {
        ret->imageClass = img_class;
        ret->id = (ushort)id;
        ret->img.format = SXM_IMAGE_PNG;
        ret->imageID.ref_id = rid;
        ret->imageID.seq_num = l->seq;
        ret->imageID.rev_num = l->rev;
        ret->imageID.image_spec = (SXM_IGS_PRIMARY << 4) | (byte)img_class;
    }

    return err;
}

/*******************************************************************************
 *
 * This function processes Get Image Requests by reference ID.
 *
 * \param[in]   image_id      Pointer to SXMIgsImageId.
 * \param[out]  ret           Pointer to SXMIgsImage container.
 *
 * \retval    SXM_E_OK        SXMIgsImage is filled in.
 * \retval    SXM_E_INVAL     If image class or type is invalid.
 * \retval    SXM_E_NOENT     No image entry found.
 *
 ********************************************************************************/
int sxm_igs_protocol_get_image_by_ref(const SXMIgsImageId *image_id, SXMIgsImage *ret)
{
    int err = SXM_E_INVAL;
    ushort rid = image_id->ref_id;
    BOOL d = FALSE;
    SXMIgsImageType img_type = (SXMIgsImageType)((image_id->image_spec >> 4) & 0x0F);
    SXMIgsImageClass img_class = (SXMIgsImageClass)(image_id->image_spec & 0x0F);

    /* trace */
    ENTER_EXT("");

    LOCK(service->service_mutex);

    if ( (img_type == SXM_IGS_PRIMARY) && (img_class == SXM_IMAGE_CHANNEL))
    {
        if (rid > (IGS_LOGO_MAX - 1))
        {
            ERROR_EXT("Invalid LOGO reference ID: %d", rid);
        }
        else
        {
            Logo *l = NULL;
            /* OTA image */
            if (service->data->p3.logo[rid].valid)
            {
                l = &service->data->p3.logo[rid];
                DEBUG_EXT("OTA image selected (RID: %d)", rid);
            }
            /* BASELINE image */
            else if (service->layout.l[rid].valid)
            {
                l = &service->layout.l[rid];
                d = TRUE;
                DEBUG_EXT("BASELINE image selected (RID: %d)", rid);
            }
            if (l != NULL)
            {
                err = sxm_igs_protocol_load_image_l(img_class,
                    SXM_IGS_INVALID_ID, rid, l, d, ret, FALSE);
            }
            else
            {
                err = SXM_E_NOENT;
                DEBUG_EXT("There are no logo image with reference id %d", rid);
            }
        }
    }
    else if ((img_type == SXM_IGS_BACKGROUND && img_class == SXM_IMAGE_CHANNEL) ||
        (img_type == SXM_IGS_BACKGROUND && img_class == SXM_IMAGE_CATEGORY))
     {
        if (rid > (IGS_BACK_MAX - 1))
        {
            ERROR_EXT("Invalid BACKGROUND reference ID: %d", rid);
        }
        else
        {
            Back *b = NULL;
            /* OTA table */
            if (service->data->p2.back[rid].valid)
            {
                b = &service->data->p2.back[rid];
                DEBUG_EXT("OTA image selected (RID: %d)", rid);
            }
            /* BASELINE table */
            else if (service->layout.b[rid].valid)
            {
                b = &service->layout.b[rid];
                d = TRUE;
                DEBUG_EXT("BASELINE image selected (RID: %d)", rid);
            }
            if (b != NULL)
            {
                err = sxm_igs_protocol_load_image_b(img_class,
                    SXM_IGS_INVALID_ID, rid, b, d, ret, FALSE);
            }
            else
            {
                err = SXM_E_NOENT;
                DEBUG_EXT("There are no background image with reference id %d", rid);
            }
        }
    }

    UNLOCK(service->service_mutex);

    LEAVE_EXT("%s", sxm_sdk_format_result(err));
    return err;
}

/*******************************************************************************
 *
 * This function processes Category Image Requests.
 *
 * \param[in]   id            Category ID associated with Category Image.
 * \param[out]   ret          Pointer to SXMIgsImage container.
 * \param[in]   only_meta     Include or not the image itself.
 *
 * \retval    SXM_E_OK        SXMIgsImage is filled in.
 * \retval    SXM_E_INVAL     Invalid category ID.
 * \retval    SXM_E_NOENT     No image entry found.
 *
 * \note        The Category Reference Tables are searched in the following order:
 *              1) OTA Category Reference Table
 *              2) Default Category Reference Table.
 *
 ********************************************************************************/
int sxm_igs_protocol_get_category(int cid, SXMIgsImage *ret, BOOL only_meta) {

    Back *b;
    CatRef *c;
    byte rid;
    BOOL d;
    int err = SXM_E_OK;

    ENTER_EXT("cid: %d", cid);

    /* validate the id */
    if (cid < 1 || cid >= 32) {
        err = SXM_E_INVAL;
        ERROR_EXT("Invalid Category ID: %d", cid);
        LEAVE_EXT("%s", sxm_sdk_format_result(err));
        return err;
    }

    /* lock the database */
    LOCK(service->service_mutex);

    /* OTA Category Reference Table */
    if ((c = &service->data->p0.catref[cid])->valid) {

        /* seq == 127 means UNREFERENCED...select default image */
        if (c->seq == 127) {
            d = TRUE;
            rid = 0;
            b = &service->layout.b[rid];
            DEBUG_EXT("Image unreferenced in OTA CRT (CID: %d)", cid);
            DEBUG_EXT("DEFAULT image selected (RID: %d)", rid);

            /* OTA Background Info Table */
        } else if ((service->data->p2.back[c->id].valid)
                && (service->data->p2.back[c->id].seq == c->seq)) {
            b = &service->data->p2.back[c->id];
            rid = c->id;
            d = FALSE;
            DEBUG_EXT("Image referenced in OTA CRT (CID: %d)", cid);
            DEBUG_EXT("OTA image selected (RID: %d)", rid);

            /* Default Background Info Table */
        } else if ( (service->layout.b[c->id].valid) &&
            (service->layout.b[c->id].seq == c->seq) ) {
            b = &service->layout.b[c->id];
            rid = c->id;
            d = TRUE;
            DEBUG_EXT("Image referenced in OTA CRT (CID: %d)", cid);
            DEBUG_EXT("Image selected from DEFAULT database (RID: %d)", rid);

            /* Default image */
        } else {
            d = TRUE;
            rid = 0;
            b = &service->layout.b[rid];
            DEBUG_EXT("Image referenced in OTA CRT not found (CID: %d)", cid);
            DEBUG_EXT("DEFAULT image selected (RID: %d)", rid);
        }

        /* Default Category Reference Table */
    } else if ((c = &service->layout.c[cid])->valid) {

        /* seq == 127 means UNREFERENCED...select default image */
        if (c->seq == 127) {
            d = TRUE;
            rid = 0;
            b = &service->layout.b[rid];
            DEBUG_EXT("Image unreferenced in DEFAULT CRT (CID: %d)", cid);
            DEBUG_EXT("DEFAULT image selected (RID: %d)", rid);

        /* Default Background Info Table */
        } else if ( (service->layout.b[c->id].valid) &&
            (service->layout.b[c->id].seq == c->seq) ) {
            b = &service->layout.b[c->id];
            rid = c->id;
            d = TRUE;
            DEBUG_EXT("Image referenced in DEFAULT CRT (CID: %d)", cid);
            DEBUG_EXT("Image selected from DEFAULT database (RID: %d)", rid);

            /* Default image */
        } else {
            d = TRUE;
            rid = 0;
            b = &service->layout.b[rid];
            DEBUG_EXT("Image referenced in DEFAULT CRT but not found (CID: %d)", cid);
            DEBUG_EXT("DEFAULT image selected (RID: %d)", rid);
        }

        /* default image */
    } else {

        d = TRUE;
        rid = 0;
        b = &service->layout.b[rid];
        DEBUG_EXT("Image reference not found (CID: %d)", cid);
        DEBUG_EXT("DEFAULT image selected (RID: %d)", rid);
    }

    err = sxm_igs_protocol_load_image_b(SXM_IMAGE_CATEGORY, cid, rid, b, d, ret, only_meta);

    /* unlock the database and return */
    UNLOCK(service->service_mutex);

    LEAVE_EXT("%s", sxm_sdk_format_result(err));

    return err;
}

/*******************************************************************************
 *
 * This function processes Channel Logo Primary Image Requests.
 *
 * \param[in]   sid           Service ID for Channel Logo Primary Image.
 * \param[out]   ret          Pointer to SXMIgsImage container.
 * \param[in]   only_meta     Include or not the image itself.
 *
 * \retval    SXM_E_OK        SXMIgsImage is filled in.
 * \retval    SXM_E_INVAL     Invalid service ID.
 * \retval    SXM_E_NOENT     No image entry found.
 *
 * \note        The Service Reference Tables are searched in the following order:
 *              1) OTA Dynamic Service Reference Table
 *              2) OTA Static Service Reference Table
 *              3) Default Service Reference Table.
 *
 ********************************************************************************/
int sxm_igs_protocol_get_channel1(int sid, SXMIgsImage *ret, BOOL only_meta)
{

    SidRef *s;
    Logo *l;
    /* default database */
    BOOL d = TRUE;
    ushort rid = 0;
    int err = SXM_E_OK;

    ENTER_EXT("sid: %d", sid);

    /* lock the database */
    LOCK(service->service_mutex);

    /* OTA Dynamic Service Reference Table */
    if ((s = &service->dyn[sid])->valid) {

        /* seq == 127 means UNREFERENCED...select default image */
        if (s->lseq == 127) {
            l = &service->layout.l[rid];
            DEBUG_EXT("Image unreferenced in OTA dynamic SRT (SID: %d)", sid);
            DEBUG_EXT("DEFAULT image selected (RID: %d)", rid);

            /* OTA Logo Info Table */
        } else if ((service->data->p3.logo[s->lid].valid)
                && (service->data->p3.logo[s->lid].seq == s->lseq)) {
            l = &service->data->p3.logo[s->lid];
            rid = s->lid;
            d = FALSE;
            DEBUG_EXT("Image referenced in OTA dynamic SRT (SID: %d)", sid);
            DEBUG_EXT("OTA image selected (RID: %d)", rid);

            /* Default Logo Info Table */
        } else if ((service->layout.l[s->lid].valid)
                && (service->layout.l[s->lid].seq
                        == s->lseq)) {
            rid = s->lid;
            l = &service->layout.l[rid];
            DEBUG_EXT("Image referenced in OTA dynamic SRT (SID: %d)", sid);
            DEBUG_EXT("BASELINE image selected (RID: %d)", rid);

            /* default image */
        } else {
            l = &service->layout.l[rid];
            DEBUG_EXT("Image referenced in OTA dynamic SRT (SID: %d)", sid);
            DEBUG_EXT("DEFAULT image selected (RID: %d)", rid);
        }

        /* OTA Static Service Reference Table */
    } else if ((s = &service->data->p1.sidref[sid])->valid) {

        /* seq == 127 means UNREFERENCED...select default image */
        if (s->lseq == 127) {
            l = &service->layout.l[rid];
            DEBUG_EXT("Image unreferenced in OTA static SRT (SID: %d)", sid);
            DEBUG_EXT("DEFAULT image selected (RID: %d)", rid);

            /* OTA Logo Info Table */
        } else if ((service->data->p3.logo[s->lid].valid)
                && (service->data->p3.logo[s->lid].seq == s->lseq)) {
            l = &service->data->p3.logo[s->lid];
            d = FALSE;
            rid = s->lid;
            DEBUG_EXT("Image referenced in OTA static SRT (SID: %d)", sid);
            DEBUG_EXT("OTA image selected (RID: %d)", rid);

            /* Default Logo Info Table */
        } else if ((service->layout.l[s->lid].valid)
                && (service->layout.l[s->lid].seq
                        == s->lseq)) {
            l = &service->layout.l[s->lid];
            rid = s->lid;
            DEBUG_EXT("Image referenced in OTA static SRT (SID: %d)", sid);
            DEBUG_EXT("BASELINE image selected (RID: %d)", rid);

        } else {

            /* default image */
            l = &service->layout.l[rid];
            DEBUG_EXT("Image referenced in static SRT (SID: %d)", sid);
            DEBUG_EXT("DEFAULT image selected (RID: %d)", rid);
        }

        /* Default Service Reference Table */
    } else if ((s = &service->layout.s[sid])->valid) {

        /* seq == 127 means UNREFERENCED...select default image */
        if (s->lseq == 127) {
            l = &service->layout.l[rid];
            DEBUG_EXT("Image unreferenced in default SRT (SID: %d)", sid);
            DEBUG_EXT("DEFAULT image selected (RID: %d)", rid);

            /* Default Logo Info Table */
        } else if (service->layout.l[s->lid].valid) {
            l = &service->layout.l[s->lid];
            rid = s->lid;
            DEBUG_EXT("Image referenced in default SRT (SID: %d)", sid);
            DEBUG_EXT("BASELINE image found (RID: %d)", rid);

        } else {

            /* Default Image */
            l = &service->layout.l[rid];
            DEBUG_EXT("Image not found (SID: %d)", sid);
            DEBUG_EXT("DEFAULT image selected (RID: %d)", rid);
        }

    } else {

        /* Default Image */
        l = &service->layout.l[rid];
        DEBUG_EXT("Image reference not found (SID: %d)", sid);
        DEBUG_EXT("DEFAULT image selected (RID: %d)", rid);
    }

    /* load image */
    ret->imageClass = SXM_IMAGE_CHANNEL;
    ret->id = (ushort)sid;

    err = sxm_igs_protocol_load_image_l(SXM_IMAGE_CHANNEL, sid, rid, l, d, ret, only_meta);

    /* unlock the database */
    UNLOCK(service->service_mutex);

    LEAVE_EXT("%s", sxm_sdk_format_result(err));

    return err;
}

/*******************************************************************************
 *
 * This function processes Channel Background Image Requests.
 *
 * \param[in]   sid           SID associated with Channel Background Image.
 * \param[in]   only_meta     Include or not the image itself.
 * \param[out]   ret          Pointer to SXMIgsImage container.
 *
 * \retval    SXM_E_OK        SXMIgsImage is filled in.
 * \retval    SXM_E_INVAL     Invalid service ID.
 * \retval    SXM_E_NOENT     No image entry found.
 *
 * \note        The Service Reference Tables are searched in the following order:
 *              1) OTA Dynamic Service Reference Table
 *              2) OTA Static Service Reference Table
 *              3) Default Service Reference Table.
 *
 ********************************************************************************/
int sxm_igs_protocol_get_channelb(int sid, SXMIgsImage *ret, BOOL only_meta) {

    SidRef *s;
    Back *b;
    byte rid;
    /* default database */
    BOOL d;
    int err = SXM_E_OK;

    ENTER_EXT("sid: %d", sid);

    /* lock the database */
    LOCK(service->service_mutex);

    /* OTA Dynamic Service Reference Table */
    if ((s = &service->dyn[sid])->valid) {

        /* seq == 127 means UNREFERENCED...select default image */
        if (s->bseq == 127) {
            d = TRUE;
            rid = 0;
            b = &service->layout.b[rid];
            DEBUG_EXT("Image unreferenced in OTA dynamic SRT (SID: %d)", sid);
            DEBUG_EXT("DEFAULT image selected (RID: %d)", rid );

            /* OTA Background Info Table */
        } else if ((service->data->p2.back[s->bgid].valid)
                && (service->data->p2.back[s->bgid].seq == s->bseq)) {
            b = &service->data->p2.back[s->bgid];
            rid = s->bgid;
            d = FALSE;
            DEBUG_EXT("Image referenced in OTA dynamic SRT (SID: %d)", sid);
            DEBUG_EXT("OTA image selected (RID: %d)", rid);

            /* Default Background Info Table */
        } else if ((service->layout.b[s->bgid].valid)
                && (service->layout.b[s->bgid].seq
                        == s->bseq)) {
            b = &service->layout.b[s->bgid];
            d = TRUE;
            rid = s->bgid;
            DEBUG_EXT("Image referenced in OTA dynamic SRT (SID: %d)", sid);
            DEBUG_EXT("BASELINE image selected (RID: %d)", rid);

            /* default image */
        } else {
            d = TRUE;
            rid = 0;
            b = &service->layout.b[rid];
            DEBUG_EXT("Image referenced in OTA dynamic SRT (SID: %d)", sid);
            DEBUG_EXT("DEFAULT image selected (RID: %d)", rid);
        }
    }

    /* OTA Static Service Reference Table */
    else if ((s = &service->data->p1.sidref[sid])->valid) {

        /* seq == 127 means UNREFERENCED...select default image */
        if (s->bseq == 127) {
            d = TRUE;
            rid = 0;
            b = &service->layout.b[rid];
            DEBUG_EXT("Image unreferenced in OTA static SRT (SID: %d)", sid);
            DEBUG_EXT("DEFAULT image selected (RID: %d)", rid);

            /* OTA Background Info Table */
        } else if ((service->data->p2.back[s->bgid].valid)
                && (service->data->p2.back[s->bgid].seq == s->bseq)) {
            b = &service->data->p2.back[s->bgid];
            rid = s->bgid;
            d = FALSE;
            DEBUG_EXT("Image referenced in OTA static SRT (SID: %d)", sid);
            DEBUG_EXT("OTA image selected (RID: %d)", rid);

            /* Default Background Info Table */
        } else if ((service->layout.b[s->bgid].valid)
                && (service->layout.b[s->bgid].seq
                        == s->bseq)) {
            b = &service->layout.b[s->bgid];
            d = TRUE;
            rid = s->bgid;
            DEBUG_EXT("Image referenced in OTA static SRT (SID: %d)", sid);
            DEBUG_EXT("BASELINE image selected (RID: %d)", rid);

            /* default image */
        } else {
            d = TRUE;
            rid = 0;
            b = &service->layout.b[rid];
            DEBUG_EXT("Image referenced in OTA static SRT (SID: %d)", sid);
            DEBUG_EXT("DEFAULT image selected (RID: %d)", rid);
        }
    }

    /* Default Service Reference Table */
    else if ((s = &service->layout.s[sid])->valid) {

        /* seq == 127 means UNREFERENCED...select default image */
        if (s->bseq == 127) {
            d = TRUE;
            rid = 0;
            b = &service->layout.b[rid];
            DEBUG_EXT("Image unreferenced in DEFAULT SRT (SID: %d)", sid);
            DEBUG_EXT("DEFAULT image selected (RID: %d)", rid);

            /* Default Background Info Table */
        } else if ((service->layout.b[s->bgid].valid)
                && (service->layout.b[s->bgid].seq
                        == s->bseq)) {
            b = &service->layout.b[s->bgid];
            d = TRUE;
            rid = s->bgid;
            DEBUG_EXT("Image referenced in default SRT (SID: %d)", sid);
            DEBUG_EXT("BASELINE image selected (RID: %d)", rid);

            /* default image */
        } else {
            d = TRUE;
            rid = 0;
            b = &service->layout.b[rid];
            DEBUG_EXT("Image referenced in default SRT (SID: %d)", sid);
            DEBUG_EXT("DEFAULT image selected (RID: %d)", rid);
        }

        /* default image */
    } else {

        d = TRUE;
        rid = 0;
        b = &service->layout.b[rid];
        DEBUG_EXT("Image reference not found (SID: %d)", sid);
        DEBUG_EXT("DEFAULT image selected (RID: %d)", rid);
    }

    err = sxm_igs_protocol_load_image_b(SXM_IMAGE_CHANNEL, sid, rid, b, d, ret, only_meta);

    /* unlock the database */
    UNLOCK(service->service_mutex);

    LEAVE_EXT("%s", sxm_sdk_format_result(err));

    return err;
}
