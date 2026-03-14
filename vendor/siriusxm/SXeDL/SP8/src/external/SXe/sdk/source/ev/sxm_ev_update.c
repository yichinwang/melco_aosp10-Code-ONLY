/************************************************************************
 *                                                                      *
 *            SXM_EV_UPDATE.C                                           *
 *            ===============                                           *
 *                                                                      *
 *  Copyright 2014 Sirius XM Radio, Inc.                                *
 *  All Rights Reserved.                                                *
 *  Licensed Materials - Property of Sirius XM Radio, Inc.              *
 *                                                                      *
 *    Apply the update file to the saved database                       *
 *                                                                      *
 ************************************************************************/

#define DEBUG_TAG "ev"

#include "sxm_ev_internal.h"

/** Keeps reference to the service only for RFD callback */
static EvService *gService = NULL;

/***************************************************************************//**
 * This function is called to parse over a EV Station record in the update
 * file without processing any of the data.  Essentially, a single record is
 * discarded or 'skipped over', because it contains invalid data.  For example,
 * the EV Station ID of the incoming record exceeds the maximum allowed by
 * the architecture.
 *
 * \param[in] pkt   SXMBitBuff address
 * \param[in] ut    update type
 * 
 *  \note: this function runs in RFD thread context
 *
 ******************************************************************************/
static void ev_skip_station(SXMBitBuff *pkt, EvUpdateTypes ut)
{
    if (EV_UTYPE_DELETE != ut) {
        uint loc;

        NEXT(loc, 2);    // LOC
        if (loc == 3) SKIP(8);
        if (loc == 2 || loc == 3) SKIP(8);
        if (loc != 0) SKIP(12);

        if (FLAG()) SKIP(8);    // F+BRCODE
        if (FLAG()) BSKIP(0);   // F+CSNAME
        if (FLAG()) SKIP(9);    // F+LOGOID
        if (FLAG()) BSKIP(0);   // F+DESC
        if (FLAG()) BSKIP(1);   // F+ADDRESS
        if (FLAG()) BSKIP(0);   // F+CITY

        if (FLAG()) SKIP(7);    // F+STATE

        if (FLAG()) {   // F+ZIP
            if (!FLAG()) {
                SKIP(17);
            }
            else {
                BSKIP(0);
            }
        }

        if  (FLAG()) {   // F+PHONE
            SKIP(10 /* AREA */ + 10 /* EXCH */ + 14 /* NUM */);
        }

        if (FLAG()) {  // F+CHTYPEARR
            uint eno;
            NEXT(eno, 3) + 1;
            SKIP(6 * eno);
        }

        if (FLAG()) {   // F+CHNUMARR
            uint eno;
            NEXT(eno, 3) + 1;
            SKIP(7 * eno);
        }

        if (FLAG()) SKIP(16);    // F+AM1
        if (FLAG()) SKIP(16);    // F+AM2
    }

    if (FLAG()) {  // F+EXT_SIZE
        byte esize;
        NEXT_TO(byte, esize, 8);
        SKIP(SXM_ARCH_BITS_IN_BYTE * esize);
    }

    return;
}

/************************************************************************
 *                                                                      *
 * ev_save_text_baselines                                               *
 * ======================                                               *
 *                                                                      *
 * Saves the new text baselines to the TFile / DB; needs to be called   *
 * from an ongoing update.                                              *
 *                                                                      *
 *    The block addresses are store in the TFile root area              *
 *                                                                      *
 ************************************************************************/
static int ev_save_text_baselines(EvService *service)
{
    // The cur_data_pointer starts at the beginning of the temp buffer and
    // advances as we fill in data.
    byte text_idx;
    EvUpdate * const upd = service->dbupd.upd;
    int rc;
    uint new_block_count, new_block_start;
    uint *locIndex = &upd->grid.index_area[0];
    SXMTFileStream *stream;

    if (upd->grid.stream) {
        rc = sxm_tstream_clean(upd->grid.stream);
    }
    else {
        rc = sxm_tstream_create(upd->grid.dbfile, &upd->grid.stream);
    }

    if (rc != SXM_E_OK) {
        ERROR_UPD("Failed to prepare t-streams (%s)", sxm_sdk_format_result(rc));
        return rc;
    }
    stream = upd->grid.stream;

    // Reset all the indices to 0xFF and set [0] (the tally) to zero as well.
    memset(&locIndex[0], 0xFF, sizeof(*upd->grid.index_area) * upd->grid.region_size);
    locIndex[0] = upd->num_desc_strings;

    for (text_idx = 0; text_idx < upd->num_desc_strings; ++text_idx) {
        // Set this index for this item
        locIndex[text_idx + 1] = (uint)sxm_tstream_tell(stream);

        // Copies the brand type (matches the current loop index)
        sxm_tstream_put(stream, upd->chtype_ver[text_idx]);
        sxm_tstream_puts(stream, upd->short_desc_ptrs[text_idx]);
        sxm_tstream_puts(stream, upd->long_desc_ptrs[text_idx]);

        // Align to the next int
        sxm_tstream_alignup(stream, sizeof(uint));
    }

    if (sxm_tstream_state(stream) != SXM_TFILE_STREAM_OK) {
        ERROR_UPD("T-Stream state is not ok, stop saving text");
        return SXM_E_PIPE;
    }

    // Note: the extra + 1 is for the record count itself.
    // Put the index area on top
    sxm_tstream_write(stream, &locIndex[0],
                     (locIndex[0] + 1) * sizeof(uint), TRUE);

    // commit the stream to the t-file and get info back in case
    // of success.
    rc = sxm_tstream_commit(stream, &new_block_start, &new_block_count);
    if (rc == SXM_E_OK) {
        uint * const other_user = sxm_tfile_other_user(upd->grid.dbfile);
        if (other_user) {
            if (service->text_chain) {
                rc = sxm_tfile_free(upd->grid.dbfile, service->text_chain);
                if (rc != SXM_E_OK) {
                    ERROR_UPD("Failed to free %u blocks since %u",
                        sxm_tfile_chain_count(service->text_chain),
                        sxm_tfile_chain_start(service->text_chain));
                }
                sxm_tfile_chain_free(service->text_chain);
                service->text_chain = NULL;
            }
            other_user[EV_TEXT_BLOCK_INDEX] = new_block_start;
            other_user[EV_TEXT_COUNT_INDEX] = new_block_count;
            DEBUG_UPD("Updated Text Baselines; new # of records: %4d", locIndex[0]);
        }
        else {
            ERROR_UPD("Failed to get user data");
        }
    }
    else {
        PLOG_UPD("TFile block allocation error for %d blocks", new_block_count);
    }
    return rc;
}

/************************************************************************
 *                                                                      *
 * ev_read_header                                                       *
 * ==============                                                       *
 *                                                                      *
 * Parses the header information from a baseline update                 *
 *                                                                      *
 * *pkt: pointer to the update packet whose header we'll be reading     *
 *                                                                      *
 *                                                                      *
 ************************************************************************/
static int ev_read_header(EvService *service, EvUpdate *upd, SXMBitBuff *pkt)
{
    uint brand, chtype_num, br_num, chtype_idx;
    byte chtype;
    SXMByteBuff brandbb, shortbb, longbb;
    int rc;
    char temp[132];            // temporary strings

    ENTER_UPD("");

    sxm_bytebuff_init(&brandbb, (byte*)&upd->brand_code_strings[0], sizeof(upd->brand_code_strings), 0);
    sxm_bytebuff_init(&shortbb, (byte*)&upd->short_desc_strings[0], sizeof(upd->short_desc_strings), 0);
    sxm_bytebuff_init(&longbb, (byte*)&upd->long_desc_strings[0], sizeof(upd->long_desc_strings), 0);

    // Set the index 0 values to "Unknown" as defined in the protocol
    // in the case that info doesn't come OTA
    upd->short_desc_ptrs[0] = (char*)sxm_bytebuff_align(&shortbb);
    sxm_bytebuff_pstring(&shortbb, "Unknown");
    upd->long_desc_ptrs[0] = (char*)sxm_bytebuff_align(&longbb);
    sxm_bytebuff_pstring(&longbb, "Unknown");
    upd->brand_string_ptrs[0] = (char*)sxm_bytebuff_align(&brandbb);
    sxm_bytebuff_pstring(&brandbb, EV_BRAND_TYPE_UNKNOWN);

    NEXT(chtype_num, 6) + 1;
    upd->num_desc_strings = chtype_num;

    // Now grab the type (number), version, and text for each charger
    for (chtype_idx = 0; chtype_idx < chtype_num; ++chtype_idx) {
        NEXT_TO(byte, chtype, 6);
        NEXT_TO(byte, upd->chtype_ver[chtype], 8);

        if (FLAG()) {
            BAUDOT(temp, BAUDOT_MODE_START_WITH_LETTERS,
                36, EV_CHTYPE_SDESC_SIZE_MAX); // 36 baudot; 24 chars
            if (pkt->err != 0) {
                ERROR_UPD("CHTYPE_SDESC reading error");
                break;
            }
            upd->short_desc_ptrs[chtype] = (char*)sxm_bytebuff_align(&shortbb);
            sxm_bytebuff_pstring(&shortbb, temp);
            DEBUG_UPD("    Short Desc for %2d:  '%s'", chtype, &temp[0]);
        }

        if (FLAG()) {
            BAUDOT(temp, BAUDOT_MODE_START_WITH_LETTERS,
                196, EV_CHTYPE_LDESC_SIZE_MAX); // 196 baudot; 128 chars
            if (pkt->err != 0) {
                ERROR_UPD("CHTYPE_LDESC reading error");
                break;
            }
            upd->long_desc_ptrs[chtype] = (char*)sxm_bytebuff_align(&longbb);
            sxm_bytebuff_pstring(&longbb, temp);
            DEBUG_UPD("    Long Desc for %2d:  '%s'", chtype, temp);
        }
    }

    NEXT(br_num, 8) + 1;
    upd->num_brand_strings = br_num;

    // Now grab the code and text for each brand
    for (brand = 0; (brand < br_num) && (pkt->err == 0); ++brand) {
        byte brcode;

        NEXT_TO(byte, brcode, 8);
        BAUDOT(temp, BAUDOT_MODE_START_WITH_LETTERS,
            36, EV_BRAND_SIZE_MAX); //  36 baudot; 24 chars
        if (pkt->err != 0) {
            ERROR_UPD("BRNAME reading error");
            break;
        }

        // only add if brcode is in valid range (0x1-0x7f)
        if (IS_IN_RANGE(brcode, EV_MIN_BRCODE, EV_MAX_BRCODE)) {
            upd->brand_string_ptrs[brcode] = (char*)sxm_bytebuff_align(&brandbb);
            sxm_bytebuff_pstring(&brandbb, temp);
            DEBUG_UPD("    Brand code %2d:  '%s'", brcode, temp);
        }
        else {
            WARN_UPD("Unsupported BRCODE %u", brcode);
        }
    }

    if (0 != pkt->err) {
        ERROR_UPD("Bitbuf reading error");
        rc = SXM_E_ERROR;
    }
    else if ((sxm_bytebuff_state(&brandbb) != SXM_BYTEBUFF_STATE_OK) ||
        (sxm_bytebuff_state(&shortbb) != SXM_BYTEBUFF_STATE_OK) ||
        (sxm_bytebuff_state(&longbb) != SXM_BYTEBUFF_STATE_OK)) {

        ERROR_UPD("Reading failed (T-Stream(s) state not OK)");
        rc = SXM_E_PIPE;
    }
    else {
        rc = SXM_E_OK;
    }

    LEAVE_UPD("%s", sxm_sdk_format_result(rc));

    return rc;
}

/***************************************************************************//**
 * This function is called to merge a single unmodified and undeleted record
 * from the about-to-be deleted blocks with the records in the new blocks.
 *
 * \param[in] service   service instance
 * \param[in] stream    active stream
 * \param[in] rec       byte address of old record
 *
 * \note this function runs in RFD thread context
 * 
 ******************************************************************************/
static void ev_merge1(SXMGridService *service, SXMTFileStream *stream, const char *rec) {
    int j;
    const char *prec = rec +
        sizeof(fix) /* lon */ + sizeof(fix) /* lat */ +
        sizeof(ushort) /* ver */ + 
        sizeof(ushort) /* amen1 */ + sizeof(ushort) /* amen2 */ +
        sizeof(ushort) /* logo */; 

    UNUSED_VAR(service);

    // Copy over the charge types
    // 1 byte for the count, + 1 byte per type
    // 1st byte is the charge type count itself
    prec += (*prec) + 1;

    // Copy over the charge numbers
    // 1 byte for the count, + 1 byte per type
    // 1st byte is the charge num count itself
    prec += (*prec) + 1;

    // Copy over phone number
    prec += SXM_GRID_PHONE_BYTELEN;

    // 7 strings (brand, name, desc, addr, city, state, zip)
    for (j = 0; j < 7 /* seven c-strings */; ++j) {
        prec += strlen(prec) + 1;
    }

    /* put whole record */
    sxm_tstream_putb(stream, rec, (size_t)(prec - rec));
    /* round up */
    sxm_tstream_alignup(stream, sizeof(uint));

    return;
}

/***************************************************************************//**
* This function saves the descriptions and brands from the header
* to the T-File / DB. In accordance with the protocol this section has
* data for sure, thus, T-File content will be updated for sure regardless
* what kind of data available later for the regions.
*
* \note this function runs in RFD thread context
*
* \param[in] service    service instance
* \param[in] upd        update structure containing update related data
*
* \retval SXM_E_OK  header correctly saved to DB
* \retval SXM_E_PIPE file read/write failed
* \retval SXM_E_NOMEM Not enough heap
*
******************************************************************************/
static int storeHeader(EvService *service, EvUpdate *upd) {
    int rc;

    ENTER_UPD("service: %p, upd: %p", service, upd);

    rc = sxm_tfile_start(upd->grid.dbfile);
    if (rc == SXM_E_OK) {
        rc = ev_save_text_baselines(service);
        if (rc != SXM_E_OK) {
            (void)sxm_tfile_cancel(upd->grid.dbfile);
            ERROR_UPD("Text baseline saving failed");
            /* just return OK here to go to version update */
            rc = SXM_E_OK;
        }
        else {
            LOCK(service->grid.dbmutex);
            (void)sxm_tfile_commit(upd->grid.dbfile);
            service->grid.dbupdated = TRUE;
            UNLOCK(service->grid.dbmutex);
        }
    }

    LEAVE_UPD("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 * This function skips a single region data from bitstream
 *
 * \param[in] service   service instance
 * \param[in] pkt       bitstream
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_CORRUPT Bitstream contains corrupted data
 *
 ******************************************************************************/
static int skipRegion(EvService *service, SXMBitBuff *pkt) {
    uint cssize;
    EvUpdateTypes ut;
    int rc = SXM_E_OK;

    ENTER_UPD("service: %p, pkt: %p", service, pkt);

    SKIP(11); // region
    NEXT_TO_ADD(uint, cssize, 4, 1);

    while ((pkt->err == 0) && ((NEXT_TO(EvUpdateTypes, ut, 2)) != 
        EV_UTYPE_EOL)) {
        //  csuid and version are always present
        SKIP(cssize); // csuid
        SKIP(10); // version
        ev_skip_station(pkt, ut);
    }

    if (pkt->err != 0) {
        rc = SXM_E_CORRUPT;
    }

    LEAVE_UPD("(%s)", sxm_sdk_format_result(rc));

    return rc;
}

/***************************************************************************//**
 * This function performs the update of single region
 *
 * \param[in] service   service instance
 * \param[in] upd       update related data structure
 * \param[in] pkt       bitstream
 * \param[in] cssize    size of csuid field
 *
 *  \retval SXM_E_OK      Region update passed successfully
 *  \retval SXM_E_PIPE    Cannot read or store file contents
 *  \retval SXM_E_CORRUPT Cannot read update
 *  \retval SXM_E_NOMEM   Cannot allocate memory from heap
 *
 ******************************************************************************/
static int updateRegion(EvService *service, EvUpdate *upd, SXMBitBuff *pkt, uint cssize) {
    int rc = SXM_E_OK;

    SXMGridUpdate * const gupd = &upd->grid;
    uint section = 0, old_max;
    uint *locIndex = &upd->grid.index_area[0];
    ushort region = gupd->base.region;

    uint csuid;
    EvUpdateTypes ut;
    SXMTFileStreamState ss;

    int subr = 0, div = 0, subd = 0, loc = 0;
    byte numchnums = 0;
    uint brand_code, state, zip, am1, am2;
    ushort version;
    fix lon = 0, lat = 0, d1;

    // Clean out our new & delete flags
    memset(gupd->nw, 0, gupd->map_size);
    memset(gupd->del, 0, gupd->map_size);

    // Grab the old max # of locations for this region, and set up our
    // temp / working pointer
    old_max = gupd->base.dbentry[0];
    if (gupd->stream) {
        rc = sxm_tstream_clean(gupd->stream);
    }
    else {
        rc = sxm_tstream_create(gupd->dbfile, &gupd->stream);
    }

    if (rc != SXM_E_OK) {
        ERROR_UPD("Failed to init tfile stream (%s)", sxm_sdk_format_result(rc));
        LEAVE_UPD("%s", sxm_sdk_format_result(rc));
        return rc;
    }

    memset(locIndex, (byte)(SXM_DB_INVALID_ENTRY & 0xFF),
        sizeof(*gupd->index_area) * gupd->region_size);
    gupd->maxs = 0;

    while ((pkt->err == 0) &&
        (sxm_tstream_state(gupd->stream) == SXM_TFILE_STREAM_OK) &&
        (NEXT_TO(EvUpdateTypes, ut, 2)) != EV_UTYPE_EOL)
    {
        ushort ustmp;
        uint i;

        //  csuid and version are always present
        NEXT(csuid, cssize);
        NEXT_TO(ushort, version, 10);

        // ignore station IDs that are out of range
        if ((csuid < EV_MIN_STATION_ID) || (csuid > EV_MAX_STATION_ID))
        {
            ev_skip_station(pkt, ut);
            ERROR_UPD("Unsupported Station ID: %u, region %u", csuid, region);
            continue;
        }

        // Ignore invalid version number
        if (version > EV_MAX_EVER) {
            ev_skip_station(pkt, ut);
            ERROR_UPD("Unsupported Version: %u, region %u", version, region);
            continue;
        }

        // If we're deleting, just read out any remaining fields (per 6.2.3.1, this means
        // reading F+EXTSIZE, and any EXT octets as well.)
        if (ut == EV_UTYPE_DELETE)
        {
            BITS(gupd->del, csuid);
            if (FLAG()) {
                byte esize;
                NEXT_TO(byte, esize, 8);
                SKIP(SXM_ARCH_BITS_IN_BYTE * esize);
            }
            continue;
        }

        // If we're adding or modifying, just set the "new" bit for this CSUID
        BITS(gupd->nw, csuid);
        locIndex[csuid] = (uint)sxm_tstream_tell(gupd->stream);

        if (csuid > gupd->maxs)
        {
            gupd->maxs = csuid;
        }
        // Clear out our working location
        memset(&upd->fs, 0, sizeof(SXMEVLocation));

        //  load any existing values into an SXMLocationStation entry if modify;
        if  ((ut == EV_UTYPE_MODIFY) && (csuid <= gupd->base.dbentry[0]) &&
            (gupd->base.dbentry[csuid] != SXM_DB_INVALID_ENTRY))
        {
            SXMByteBuff obb;
            byte numchtypes;

            DEBUG_UPD("Loading old values");

            if (sxm_bytebuff_init(&obb, gupd->base.base, (int)gupd->base.size,
                (int)gupd->base.dbentry[csuid]) == NULL)
            {
                ERROR_UPD("Failed to init buffer");
                break;
            }

            lon = (fix)sxm_bytebuff_g4(&obb);
            lat = (fix)sxm_bytebuff_g4(&obb);
            sxm_bytebuff_skip(&obb, sizeof(ushort)); // ever: Entry Version
            upd->fs.amenity = (uint)sxm_bytebuff_g2(&obb) << 16;
            upd->fs.amenity |= (uint)sxm_bytebuff_g2(&obb);
            upd->fs.logo = sxm_bytebuff_g2(&obb);

            numchtypes = sxm_bytebuff_b1(&obb);

            // Sanity check
            if (numchtypes > EV_LOC_NUM_CHTYPES_MAX) {
                ERROR_UPD("Charge Types is Greater Than Max: %u > %u",
                    numchtypes, EV_LOC_NUM_CHTYPES_MAX);
                rc = SXM_E_PIPE;
                break;
            }

            for (i = 0; i < numchtypes; i++) {
                upd->fs.charger[i].type = sxm_bytebuff_b1(&obb);
            }
            upd->fs.chargec = numchtypes;

            numchnums = sxm_bytebuff_b1(&obb);

            // Sanity check
            if (numchnums > 8) {
                ERROR_UPD("Charge Numbers is Greater Max: %u > %u", numchnums, 8);
                rc = SXM_E_PIPE;
                break;
            }

            for (i = 0; i < numchnums; i++) {
                upd->fs.charger[i].total = sxm_bytebuff_b1(&obb);
            }
            sxm_bytebuff_blob(&obb, &upd->fs.phone[0], SXM_GRID_PHONE_BYTELEN);
            sxm_bytebuff_string(&obb, &upd->fs.brand[0], EV_BRAND_SIZE_MAX - 1);
            sxm_bytebuff_string(&obb, &upd->fs.name[0], EV_LOC_NAME_SIZE_MAX - 1);
            sxm_bytebuff_string(&obb, &upd->fs.ldesc[0], EV_LOC_DESC_SIZE_MAX - 1);
            sxm_bytebuff_string(&obb, &upd->fs.addr[0], EV_LOC_ADDR_SIZE_MAX - 1);
            sxm_bytebuff_string(&obb, &upd->fs.city[0], EV_LOC_CITY_SIZE_MAX - 1);
            sxm_bytebuff_string(&obb, &upd->fs.state[0], EV_LOC_STATE_SIZE_MAX - 1);
            sxm_bytebuff_string(&obb, &upd->fs.zip[0], EV_LOC_ZIP_SIZE_MAX - 1);
        }

        upd->fs.version = version; // Entry version

        NEXT_TO(int, loc, 2);

        //  interpret location code according to the protocol
        if (loc == 3) { // change subregion
            NEXT_TO(int, subr, 8);
        }
        if ((loc == 2) || (loc == 3)) { // change division
            NEXT_TO(int, div, 8);
        }
        if (loc != 0) { // change sub-division
            NEXT_TO(int, subd, 12);
        }

        //  convert to longitude and latitude
        if (loc != 0) { //  change required
            section = 1;
        }

        //  only apply lon/lat changes once we have a valid location
        if (section == 1) {
            lon = sxm_fix_int(-168 + 2 * (region >> 5));
            lat = sxm_fix_int(12 + 2 * (region & 31));

            d1 = sxm_fix_int(1) >> 3;
            lat += (subr & 15) * d1;
            lon += (subr >> 4) * d1;
            d1 >>= 4;
            lat += (div & 15) * d1;
            lon += (div >> 4) * d1;
            d1 >>= 6;
            lat += (subd & 63) * d1;
            lon += (subd >> 6) * d1;
        }

        if (FLAG()) {
            NEXT(brand_code, 8);
            if (!IS_IN_RANGE(brand_code, EV_MIN_BRCODE, EV_MAX_BRCODE)) {
                WARN_UPD("BRCODE is out of range, value %u", brand_code);
                brand_code = 0U;
            }
            else if (upd->brand_string_ptrs[brand_code] == NULL) {
                WARN_UPD("BRCODE has no associated string, value %u", brand_code);
                brand_code = 0U; // Use "unknown"
            }
            strncpy(upd->fs.brand, upd->brand_string_ptrs[brand_code], EV_BRAND_SIZE_MAX - 1);  
        }

        if (FLAG())
            BAUDOT(upd->fs.name, BAUDOT_MODE_START_WITH_LETTERS,
                144, sizeof(upd->fs.name));

        if (FLAG())
            NEXT_TO(ushort, upd->fs.logo, 9);

        if (FLAG())
            BAUDOT(upd->fs.ldesc, BAUDOT_MODE_START_WITH_LETTERS,
                384, sizeof(upd->fs.ldesc));

        if (FLAG())
            BAUDOT(upd->fs.addr, BAUDOT_MODE_START_WITH_SYMBOLS,
                144, sizeof(upd->fs.addr));

        if (FLAG())
            BAUDOT(upd->fs.city, BAUDOT_MODE_START_WITH_LETTERS,
                54, sizeof(upd->fs.city));

        if (FLAG()) { 
            NEXT(state, 7);
            strncpy(upd->fs.state, sxm_states_abbr((int)state), EV_LOC_STATE_SIZE_MAX - 1);
        }

        if (FLAG()) {
            if (!FLAG()) { // Ztype ... if 1, is baudot coded
                NEXT(zip, 17);
                if (zip > EV_MAX_NUM_ZIP) {
                    ERROR_UPD("Unsupported numerical ZIP %u", zip);
                    memset(&upd->fs.zip[0], '\0', sizeof(upd->fs.zip));
                }
                else {
                    sxm_snprintf(&upd->fs.zip[0], sizeof(upd->fs.zip), "%05d", zip);
                }
            }
            else {
                BAUDOT(upd->fs.zip, BAUDOT_MODE_START_WITH_LETTERS,
                    15, sizeof(upd->fs.zip));
            }
        }

        if (FLAG()) {
            ushort area, exch, num;

            NEXT_TO(ushort, area, 10);
            NEXT_TO(ushort, exch, 10);
            NEXT_TO(ushort, num, 14);
            if ((area <= EV_MAX_PHONE_AREA) && (exch <= EV_MAX_PHONE_EXCH) &&
                (num <= EV_MAX_PHONE_NUM))
            {
                sxm_grid_encode_phone((byte*)&upd->fs.phone[0], area, exch, num);
            }
            else {
                ERROR_UPD("Phone number (%03u)%03u-%04u is invalid",
                    area, exch, num);
            }
        }

        if (FLAG()) {
            SXMEVCharger empty;
            uint eno;
            memset(&empty, 0, sizeof(empty));
            NEXT(eno, 3) + 1;

            // Clean out the existing charger info to make room for the new types
            for (i = 0; i < EV_LOC_NUM_CHTYPES_MAX; i++) { // 8 chargers max
                upd->fs.charger[i] = empty;
            }
            for(i = 0; i < eno; i++) {
                NEXT_TO(byte, upd->fs.charger[i].type, 6);
            }
            // Set the charger count to eno (the # of chargers)
            upd->fs.chargec = (byte)eno;
        }

        if (FLAG()) {
            uint eno;

            NEXT(eno, 3) + 1;

            for (i = 0; i < eno; i++) {
                NEXT_TO(ushort, upd->fs.charger[i].total, 7);
                upd->fs.charger[i].valid = 0x8; // Just total is valid so far
            }

            numchnums = (byte)eno; // We'll need this later
        }

        if (FLAG())
            NEXT(am1, 16);
        else
            am1 = 0;

        if (FLAG())
            NEXT(am2, 16);
        else
            am2 = 0;

        upd->fs.amenity = (am1 << 16) | am2;

        if (FLAG()) {
            byte esize;
            NEXT_TO(byte, esize, 8);
            SKIP(SXM_ARCH_BITS_IN_BYTE * esize); // Unused right now
        }

        //  now copy the new data into the temporary buffer
        sxm_tstream_put(upd->grid.stream, lon);
        sxm_tstream_put(upd->grid.stream, lat);
        sxm_tstream_put(upd->grid.stream, upd->fs.version);
        ustmp = (ushort)(upd->fs.amenity >> 16);
        sxm_tstream_put(upd->grid.stream, ustmp);
        ustmp = (ushort)(upd->fs.amenity & 0xFFFF);
        sxm_tstream_put(upd->grid.stream, ustmp);
        sxm_tstream_put(upd->grid.stream, upd->fs.logo);

        sxm_tstream_put(upd->grid.stream, upd->fs.chargec);
        for (i = 0; i < upd->fs.chargec; i++)
        {
            sxm_tstream_put(upd->grid.stream, upd->fs.charger[i].type);
        }

        sxm_tstream_put(upd->grid.stream, numchnums);
        for (i = 0; i < numchnums; i++) {
            const byte tmp = (byte)upd->fs.charger[i].total;
            sxm_tstream_put(upd->grid.stream, tmp);
        }
        sxm_tstream_putb(upd->grid.stream, &upd->fs.phone[0], SXM_GRID_PHONE_BYTELEN);
        sxm_tstream_puts(upd->grid.stream, &upd->fs.brand[0]);
        sxm_tstream_puts(upd->grid.stream, &upd->fs.name[0]);
        sxm_tstream_puts(upd->grid.stream, &upd->fs.ldesc[0]);
        sxm_tstream_puts(upd->grid.stream, &upd->fs.addr[0]);
        sxm_tstream_puts(upd->grid.stream, &upd->fs.city[0]);
        sxm_tstream_puts(upd->grid.stream, &upd->fs.state[0]);
        sxm_tstream_puts(upd->grid.stream, &upd->fs.zip[0]);

        // Align temp to the next int boundary
        sxm_tstream_alignup(upd->grid.stream, sizeof(uint));
    }

    if (rc != SXM_E_OK) {
        LEAVE_UPD("%s", sxm_sdk_format_result(rc));
        return rc;
    }

    ss = sxm_tstream_state(upd->grid.stream);
    if (ss != SXM_TFILE_STREAM_OK) {
        PLOG_UPD("Output stream error detected. Aborting");
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_PIPE));
        return SXM_E_PIPE;
    }

    if (0 != pkt->err) {
        ERROR_UPD("Parsing error in data file. Aborting");
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_CORRUPT));
        return SXM_E_CORRUPT;
    }

    //  find largest non-deleted old value
    if (gupd->maxs < old_max) {
        while ((old_max > 0) && BITP(gupd->del, old_max)) {
            --old_max;
        }
    }

    rc = sxm_tfile_start(gupd->dbfile);
    if (rc != SXM_E_OK) {
        PLOG_UPD("Failed to start transaction. Aborting.");
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_PIPE));
        return SXM_E_PIPE;
    }

    // Add existing non-modified entries to the end of the buffer
    // and write updated data to the file
    (void)sxm_grid_merge_data(&service->grid, gupd, old_max, region);
    ss = sxm_tstream_state(gupd->stream);
    if (ss != SXM_TFILE_STREAM_OK) {
        (void)sxm_grid_stream_commit(&service->grid, gupd, region);
    }

    ss = sxm_tstream_state(gupd->stream);
    if (ss != SXM_TFILE_STREAM_OK) {
        DEBUG_UPD("Region buffer is not ok after merge, aborting");
        (void)sxm_tfile_cancel(gupd->dbfile);
    }
    else {
        gupd->stored.ridx = gupd->ridx;
        gupd->stored.status = TRUE;

        rc = sxm_grid_store_upd_status(gupd->dbfile, &gupd->stored);
        if (rc != SXM_E_OK) {
            PLOG_UPD("Failed to store update status (%s)",
                sxm_sdk_format_result(rc));
        }

        LOCK(service->grid.dbmutex);
        (void)sxm_tfile_commit(gupd->dbfile);
        service->grid.dbupdated = TRUE;
        UNLOCK(service->grid.dbmutex);
        upd->is_db_updated = 1;
    }
    return rc;
}
/***************************************************************************//**
 * This function performs the update of single region
 *
 * \param[in] service   service instance
 * \param[in] upd       update related data structure
 * \param[in] pkt       bitstream
 *
 *  \retval SXM_E_OK      Region update passed successfully
 *  \retval SXM_E_PIPE    Cannot read or store file contents
 *  \retval SXM_E_CORRUPT Cannot read update
 *  \retval SXM_E_NOMEM   Cannot allocate memory from heap
 *
 ******************************************************************************/
static int processRegionUpdate(EvService *service, EvUpdate *upd, 
    SXMBitBuff *pkt) {
    uint cssize;
    EvUpdateTypes ut;
    SXMGridUpdate * const gupd = &upd->grid;
    int rc = SXM_E_OK;

    ushort region;

    ENTER_UPD("service: %p, upd: %p, pkt: %p", service, upd, pkt);

    NEXT_TO(ushort, region, 11);
    NEXT(cssize, 4) + 1;
    DEBUG_UPD("Starting update for region %d.  (cssize+1)=%d", region, cssize);

    rc = sxm_grid_load_region(&service->grid, &upd->grid.base, region, TRUE);
    if (rc != SXM_E_OK) {
        if (rc == SXM_E_INVAL) {

            ERROR_UPD("Unsupported Region %u, ignoring this record", region);

            while ((pkt->err == 0) && ((NEXT_TO(EvUpdateTypes, ut, 2)) != 
                EV_UTYPE_EOL)) {
                //  csuid and version are always present
                SKIP(cssize); // csuid
                SKIP(10); // version
                ev_skip_station(pkt, ut);
            }

            rc = (pkt->err == 0) ? SXM_E_OK : SXM_E_CORRUPT;
        }
        ERROR_UPD("Region %u loading failed", region);
        LEAVE_UPD("%s", sxm_sdk_format_result(rc));
        return rc;
    }

    rc = updateRegion(service, upd, pkt, cssize);

    sxm_tfile_chain_free(gupd->base.chain);
    gupd->base.chain = NULL;
    sxe_free(gupd->base.dbentry);
    gupd->base.dbentry = NULL;

    return rc;
}

/***************************************************************************//**
 * This function is called to perform the update of single region
 *
 * \par Process Update Logic
 *    - get region number from update file
 *    - load region from database; initialise record pointers
 *    - process update from file; update record pointers
 *    - start transaction
 *    - allocate blocks for new region
 *    - write new region records
 *    - delete old blocks
 *    - secure transaction
 *    - update file pointers for next region
 *
 * \param[in] rfd   SXMRfdMetadata address
 * \param[in] pkt   Update in bitbuffer
 * \param[in] pArg  User data pointer
 *
 *  \retval SXM_E_OK      Iteration passed successfully
 *  \retval SXM_E_STATE   Service is stopping, need to interrupt
 *  \retval SXM_E_NOENT   Update is fully processed
 *  \retval SXM_E_PIPE    Cannot read or store file contents
 *  \retval SXM_E_CORRUPT Cannot read update
 *
 *  \note this function runs in RFD thread context
 *
 ************************************************************************/
int sxm_ev_update_process(const SXMRfdMetadata *rfd, SXMBitBuff *pkt, ptr pArg)
{
    EvService * const service = gService;
    EvUpdate * upd = service->dbupd.upd;
    SXMGridUpdate * const gupd = &upd->grid;
    SXMStatus status;

    UNUSED_VAR(rfd);
    UNUSED_VAR(pArg);

    ENTER_UPD("");

    (void)sxm_ev_status(&status);

    if (status.service == SXM_SERVICE_STOPPING) {
        DEBUG_UPD("Service is stopping");
        upd->update_result = SXM_E_STATE;
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_STATE));
        return SXM_E_STATE;
    }

    if (upd->rcount-- == 0) {
        DEBUG_UPD("All regions processed");
        upd->update_result = SXM_E_NOENT;
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_NOENT));
        return SXM_E_NOENT;
    }

    if ((gupd->stored.status == TRUE) && (gupd->ridx <= gupd->stored.ridx)) {
        /* the region is processed, need to skip and move to next */
        upd->update_result = skipRegion(service, pkt);
    }
    else {
        upd->update_result = processRegionUpdate(service, upd, pkt);
    }

    gupd->ridx++;

    LEAVE_UPD("%s", sxm_sdk_format_result(upd->update_result));
    return upd->update_result;
}

/***************************************************************************//**
 * This function is invoked by the RFD thread to start the update.
 *
 * Once the indexes and records are written to the TFile, the blocks holding
 * the stale records are released.
 *
 * \param[in] rfd   SXMRfdMetadata address
 * \param[in] pkt   Update in bitbuffer
 * \param[in] pArg  User data pointer
 *
 * \retval SXM_E_OK     update successfully completed
 * \retval SXM_E_NOMEM  heap memory allocation failed
 * \retval SXM_E_PIPE   failed to open file
 * \retval SXM_E_BAD_DB database schema mismatch
 * \retval SXM_E_STATE  the callback has been called in wrong state
 *
 * \note this function runs in RFD thread context
 *
 ******************************************************************************/
int sxm_ev_update_start(const SXMRfdMetadata *rfd, SXMBitBuff *pkt, ptr pArg)
{
    int rc;
    EvService * const service = gService;

    UNUSED_VAR(pArg);

    ENTER_UPD("rfd: %p, pkt: %p", rfd, pkt);

    DEBUG_UPD("File %s: size %u, compression mode %u",
              rfd->name, rfd->size, rfd->comp);

    sxm_ev_database_update_lock(service);

    if (service->dbupd.upd) {
        sxm_ev_database_update_unlock(service);
        return SXM_E_STATE;
    }

    service->dbupd.upd = (EvUpdate*)sxe_calloc(1, sizeof(EvUpdate));
    if (!service->dbupd.upd) {
        ERROR_UPD("EvUpdate allocation failed");
        sxm_ev_database_update_unlock(service);
        return SXM_E_NOMEM;
    }

    rc = sxm_ev_database_update_init(service);
    if (rc != SXM_E_OK) {
        ERROR_UPD("DB update init failed (%s)", sxm_sdk_format_result(rc));
        rc = SXM_E_PIPE;
        sxe_free(service->dbupd.upd);
        service->dbupd.upd = NULL;
    }
    else {
        EvUpdate *upd = service->dbupd.upd;
        upd->grid.dbfile = service->dbupd.dbfile;
        rc = sxm_grid_update_init(&service->grid, &upd->grid, EV_MAX_STATIONS,
            rfd);
        if (rc == SXM_E_OK) {
            upd->grid.merge_record = &ev_merge1;
            upd->update_result = SXM_E_ERROR;

            /* reading strings from update file */
            rc = ev_read_header(service, upd, pkt);
            if (rc == SXM_E_OK) {
                if (upd->grid.stored.status != TRUE) {
                    /* if header is not updated yet, store it to TFile */
                    rc = storeHeader(service, upd);
                }
            }
        }

        if (rc != SXM_E_OK) {
            (void)sxm_grid_update_uninit(&service->grid, &upd->grid);
            upd->grid.dbfile = NULL; // Real file will be controlled by Ev own function
            (void)sxm_ev_database_update_uninit(service, TRUE);
            sxe_free(service->dbupd.upd);
            service->dbupd.upd = NULL;

            sxm_ev_database_update_unlock(service);
        }
        else {
            // Then, look through each provided region to update records as necessary
            // Rcount is 11 bits per SX-9845-0219, sec 6.2.1
            NEXT(upd->rcount, 11);
        }
    }

    LEAVE_UPD("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 * This function is called to apply the update and deallocate resources
 *
 *  \param[in] rfd   Update metadata
 *  \param[in] pArg  User data pointer
 *
 *  \retval SXM_E_OK      Processing completed, remove update
 *  \retval SXM_E_STATE   Service is stopping, need to interrupt
 *  \retval SXM_E_NOMEM   Not enough memory to proceed
 *  \retval SXM_E_PIPE    Cannot read or store file contents
 *
 *  \note this function runs in RFD thread context
 *
 ************************************************************************/
int sxm_ev_update_apply(const SXMRfdMetadata *rfd, ptr pArg) {
    EvService * const service = gService;
    SXMGridUpdate *gupd = &service->dbupd.upd->grid;
    EvUpdate * upd = service->dbupd.upd;
    int rc = upd->update_result;

    UNUSED_VAR(pArg);

    if (gupd->base.dbentry) {
        sxe_free(gupd->base.dbentry);
        gupd->base.dbentry = NULL;
    }

    //  commit any lingering transaction
    if (sxm_tfile_transaction_state(gupd->dbfile) == TRUE) {
        (void)sxm_tfile_start(gupd->dbfile);
        (void)sxm_tfile_commit(gupd->dbfile);
    }

    if (upd->update_result == SXM_E_NOENT) {
        uint newVersion = (uint)atoi(rfd->name + 1) % 1000;

        DEBUG_UPD("Completed all regions");
        /* cleaning stored update status */
        memset(&gupd->stored, 0, sizeof(SXMGridUpdateStatus));
        rc = sxm_grid_store_upd_status(gupd->dbfile, &gupd->stored);
        if (rc != SXM_E_OK) {
            PLOG_UPD("Failed to store update status (%s)",
                sxm_sdk_format_result(rc));
        }

        // now update the database version
        (void)sxm_tfile_start(gupd->dbfile);
        (void)sxm_tfile_update_version(gupd->dbfile, newVersion);
        LOCK(service->grid.dbmutex);
        service->grid.dbupdated = TRUE;
        (void)sxm_tfile_commit(gupd->dbfile);
        UNLOCK(service->grid.dbmutex);

        upd->is_db_updated = 1;

        DEBUG_UPD("New version: %u -> %u",
            service->grid.db_version, newVersion);

        rc = SXM_E_OK;
    }
    else {
        ERROR_UPD("Update '%s' processing failed (%s)",
            &rfd->name[0], sxm_sdk_format_result(upd->update_result));

        if (upd->update_result == SXM_E_CORRUPT) {
            /* returning OK to remove corrupted update */
            rc = SXM_E_OK;
        }
    }

    (void)sxm_grid_update_uninit(&service->grid, &service->dbupd.upd->grid);
    /* Real file will be controlled by Ev own function */
    service->dbupd.upd->grid.dbfile = NULL;
    sxm_ev_database_update_uninit(service, TRUE);

    if (upd->is_db_updated == 1) {
        sxm_lli_rfd_set_db_updated(service->grid.lli);
    }

    sxe_free(service->dbupd.upd);
    service->dbupd.upd = NULL;

    sxm_ev_database_update_unlock(service);

    return rc;
}

/***************************************************************************//**
 * This function is called to complete update after RFD resources been released
 *
 *  \param[in] rfd   Update metadata
 *  \param[in] pArg  User data pointer
 *
 *  \retval None
 *
 *  \note this function runs in RFD thread context
 *
 ************************************************************************/
void sxm_ev_rfd_done(const SXMRfdMetadata *rfd, ptr pArg) {
    EvService *service;
    UNUSED_VAR(pArg);
    UNUSED_VAR(rfd);

    service = gService;
    /* make sure the LLI is ready to accept the messages */
    if ((service != NULL))
    {
        int rc;
        rc = sxm_lli_send_event(gService->grid.lli, &service, EV_RFD_DONE, sizeof(ptr));
        if (rc != SXM_E_OK)
        {
            ERROR_LLI("Failed to send EV_RFD_DONE message, rc=%d", rc);
        }
    }
}

/************************************************************************
 *                                                                      *
 * ev_update_logo_ver                                                   *
 * ==================                                                   *
 *                                                                      *
 * Updates a particular logo id to a new version (in the logo_base data *
 * stored in the Tfile / db.                                            *
 *                                                                      *
 * *logo_base: a pointer to the logo baseline data                      *
 * logo_id: the ID of the logo being updated                            *
 * logo_type: the type of the logo (S/M/L) being updated                 *
 * version: the new version number                                      *
 *                                                                      *
 * returns: an int SXE return code                                      *
 *                                                                      *
 ************************************************************************/
int sxm_ev_update_logo_ver(EvService *service, EvLogo *logo_base, ushort logo_id,
                           EvLogoType logo_type, short version)
{
    int ret_val;

    DEBUG_UPD("logo_id: %d, logo_type: %d, version: %d", logo_id, logo_type, version);

    ret_val = sxm_ev_database_update_trylock(service);
    if (ret_val == SXM_E_OK) {

        ret_val = sxm_ev_database_update_init(service);
        // We can't do anything if our dbfile isn't available for opening
        if (ret_val == SXM_E_OK) {
            int rc_tmp;
            SXMTFileChain *chain = NULL;
            switch (0) {
                default:
                {
                    uint *other_user;
                    EvLogo * const logo = &logo_base[logo_id];
                    uint curr_mask = logo->mask;
                    SXMTFile *dbfile = service->dbupd.dbfile;
                    // Start the transaction
                    ret_val = sxm_tfile_start(dbfile);
                    if (ret_val != SXM_E_OK) {
                        break;
                    }

                    // Update corresponding version. In accordance with the protocol
                    // version since 0 though 255 are valid use this knowledge to either update
                    // version or mark image as removed one.
                    if (version >= 0) {
                        // valid version
                        logo->version[logo_type] = (byte)version;
                        BITSET(curr_mask, logo_type);
                    }
                    else {
                        // Remove version
                        logo->version[logo_type] = 0U /* doesn't matter */;
                        BITCLR(curr_mask, logo_type);
                    }
                    logo->mask = (byte)curr_mask;
                    other_user = sxm_tfile_other_user(dbfile);
                    if (!other_user) {
                        ret_val = SXM_E_BAD_DB;
                        break;
                    }
                    // Only required number of blocks needed for logo indices
                    ret_val =
                        sxm_tfile_alloc(dbfile,
                            sxm_tfile_chain_count(service->logo_chain), &chain);
                    if (ret_val != SXM_E_OK) {
                        break;
                    }

                    // Only 1 block needed for logo data; return the # of blocks written
                    ret_val = sxm_tfile_write(dbfile, chain, (uint)-1, logo_base);
                    if ((uint)ret_val != sxm_tfile_chain_count(chain)) {
                        ret_val = SXM_E_PIPE;
                        break;
                    }
                    //  release old blocks
                    ret_val = sxm_tfile_free(dbfile, service->logo_chain);
                    if (ret_val != SXM_E_OK) {
                        break;
                    }
                    // Chain is not longer valid - release it
                    sxm_tfile_chain_free(service->logo_chain);
                    service->logo_chain = NULL;

                    // Now update the logo index in the root with the new block location.
                    DEBUG_UPD("Updated Logo [%4d/%4d] to %d", logo_id, logo_type, version);
                    other_user[EV_LOGO_BLOCK_INDEX] = sxm_tfile_chain_start(chain);
                    other_user[EV_LOGO_COUNT_INDEX] = sxm_tfile_chain_count(chain);
                }
            }
            sxm_tfile_chain_free(chain);

            // Now commit, close up shop
            DEBUG_UPD(": section update is done, rc=%d", ret_val);
            if (ret_val == SXM_E_OK) {
                LOCK(service->grid.dbmutex);
                service->grid.dbupdated = TRUE;
                rc_tmp = sxm_tfile_commit(service->dbupd.dbfile);
                UNLOCK(service->grid.dbmutex);
            }
            else {
                rc_tmp = sxm_tfile_cancel(service->dbupd.dbfile);
            }

            ret_val = sxm_ev_database_update_uninit(service, ((ret_val == SXM_E_OK) ? TRUE : FALSE));
            if (ret_val == SXM_E_OK) {
                ret_val = rc_tmp;
            }


        }

        sxm_ev_database_update_unlock(service);

        if (SXM_E_OK != ret_val) {
            ERROR_UPD("Logo Version update failed (%s)",
                sxm_sdk_format_result(ret_val));
        }
    }
    else {
        WARN_UPD("Cannot lock DB for logo update (%s)",
            sxm_sdk_format_result(ret_val));
    }

    LEAVE_UPD("%s", sxm_sdk_format_result(ret_val));
    return ret_val;
}

/***************************************************************************//**
 * This function is invoked by the sxm_ev_start() function.  Global variables
 * initialized and the service is registered to use the states database.
 *
 * \param[in] service   service structure address
 * \retval SXM_E_OK  Success
 * \retval SXM_E_NO_STATES No states DB
 * \retval SXM_E_BAD_STATES The Db file exists but it's cannot be used
 *
 ******************************************************************************/
int sxm_ev_update_init(EvService *service)
{
    int rc = sxm_states_register();
    if (rc == SXM_E_OK) {
        gService = service;
    }
    CALLR_UPD("");

    return rc;
}

/***************************************************************************//**
 * This function is invoked by the sxm_ev_stop() function. Global variables
 * initialized and the service is unregistered to use the states database.
 *
 * \param[in] service service instance
 *
 ******************************************************************************/
void sxm_ev_update_uninit(EvService *service)
{
    gService = NULL;
    if (service->dbupd.upd) {
        (void)sxm_grid_update_uninit(&service->grid, &service->dbupd.upd->grid);
        if (service->dbupd.upd->grid.base.chain) {
            sxm_tfile_chain_free(service->dbupd.upd->grid.base.chain);
            service->dbupd.upd->grid.base.chain = NULL;
        }
        sxe_free(service->dbupd.upd);
        service->dbupd.upd = NULL;
    }
    sxm_states_unregister();

    CALLR_UPD("");

    return;
}
