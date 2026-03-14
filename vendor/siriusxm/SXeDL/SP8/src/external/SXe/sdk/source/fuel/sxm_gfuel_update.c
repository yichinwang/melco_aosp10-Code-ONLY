/************************************************************************
 *                                                                      *
 *            SXM_GFUEL_UPDATE.C                                        *
 *            ==================                                        *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *                         Apply the update file to the saved database  *
 *                                                                      *
 ************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_gfuel_update.c
 * \author Leslie French, Phillip Arnao
 * \date 8/20/2013
 *
 * Apply the update file to the saved database
 *
 ******************************************************************************/

#include "sxm_gfuel_internal.h"

/***************************************************************************//**
 * This function is called to parse over a Fuel Station record in the update
 * file without processing any of the data. Essentially, a single record is
 * discarded or 'skipped over', because it contains invalid data. For example,
 * the Fuel Station ID of the incoming record exceeds the maximum allowed by
 * the architecture.
 *
 * \param[in] pkt   SXMBitBuff address
 *
 * \note this function runs in RFD thread context
 *
 ******************************************************************************/
static void gfuel_skip_station(SXMBitBuff *pkt) {
    uint loc;

    NEXT(loc, 2);           /* LOC */
    if (loc == 3) SKIP(8);
    if (loc == 2 || loc == 3) SKIP(8);
    if (loc != 0) SKIP(12);
    if (FLAG()) SKIP(7);    /* F+BRCODE */
    if (FLAG()) BSKIP(0);   /* F+FSNAME */
    if (FLAG()) BSKIP(1);   /* F+ADDRESS */
    if (FLAG()) BSKIP(0);   /* F+CITY */
    if (FLAG()) SKIP(7);    /* F+STATE */

    if (FLAG()) {           /* F+ZIP */
        if (FLAG() == 0) {
            SKIP(17);
        }
        else {
            BSKIP(0);
        }
    }

    if (FLAG()) {           /* F+PHONE */
        SKIP(10 /* AREA */ + 10 /* EXCH */ + 14 /* NUM */);
    }

    if (FLAG()) SKIP(16);    /* F+AM1 */
    if (FLAG()) SKIP(16);    /* F+AM2 */

    if (FLAG()) { /* F+EXT_SIZE */
        uint esize;
        NEXT(esize, 8);
        SKIP(esize * SXM_ARCH_BITS_IN_BYTE);
    }
}

/***************************************************************************//**
 * This function is called to parse the Fuel Station Header in the update
 * file.  The Fuel Station Header contains the brand information which is
 * used to populate the the data base records with brand info as they are
 * built and merged into the database.
 *
 * \param[in] service    service instance
 * \param[in] pkt        SXMBitBuff address
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_UNSUPPORTED The brand table has unsupported values
 * \retval SXM_E_ERROR Stream error
 *
 * \note: this function runs in RFD thread context
 *
 ******************************************************************************/
static SXMResultCode gfuel_read_brand_table(FuelService *service, SXMBitBuff *pkt)
{
    SXMByteBuff stb;
    SXMResultCode rc = SXM_E_OK;
    FuelUpdate *upd = service->upd;

    ENTER_UPD("service: %p, pkt: %p", service, pkt);

    if (sxm_bytebuff_init(&stb, (byte*)&upd->bbc[0], sizeof(upd->bbc), 0) != NULL) {
        uint i, br_num;
        upd->brand[0] = ""; /* Empty string for "Brand Unknown" case */
        NEXT(br_num, 7) + 1;
        for (i = 0; i < br_num; i++) {
            char bname[FUEL_MAX_BRAND_LEN];
            uint brcode;

            memset(bname, 0, sizeof(bname));
            NEXT(brcode, 7);
            BAUDOT(bname, BAUDOT_MODE_START_WITH_LETTERS,
                FUEL_MAX_BRAND_LEN, sizeof(bname));
            if (pkt->err != 0) {
                if (pkt->err == 2) {
                    ERROR_UPD("BRTEXT is out of %d symbols range: brcode=%d brtext=\"%s\"", FUEL_MAX_BRAND_LEN, i, bname);
                    rc = SXM_E_UNSUPPORTED;
                } 
                else {
                    ERROR_UPD("Failed to read BRTEXT: rc=%d brcode=%d brtext=\"%s\"", pkt->err, i, bname);
                    rc = SXM_E_CORRUPT;
                }
                break;
            }

            upd->brand[brcode] = (const char*)sxm_bytebuff_align(&stb);
            /* in accordance with the protocol the id 0 shall be
             * always associated with the default brand type
             */
            if (brcode == FUEL_BRAND_TYPE_UNKNOWN_ID) {
                DEBUG_UPD("Brand id %u moved back to default from '%s'",
                    brcode, &bname[0]);
                bname[0] = '\0';
            }
            sxm_bytebuff_pstring(&stb, bname);
            DEBUG_UPD("Brand code %2d: '%s'", brcode, bname);
        }
    }
    else {
        ERROR_UPD("Failed to init the reading stream");
        rc = SXM_E_ERROR;
    }

    LEAVE_UPD("(%s)", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 * This function is called to merge a single unmodified and undeleted record
 * from the about-to-be deleted blocks with the records in the new blocks.
 *
 * \note In order to make merge procedure fast the real data content is not read
 * and verified - it just based on knowledge of the record structure (refer to
 * \ref fuel_record and \ref SXMFuelStation) copies the number of bytes measured
 * in accordance with records structure into the t-file stream.
 *
 * \param[in] service   service instance
 * \param[in] stream    active stream
 * \param[in] rec       byte address of old record
 *
 ******************************************************************************/
static void gfuel_merge1(SXMGridService *service, SXMTFileStream *stream, const char *rec) {
    int j;
    const char *prec;

    UNUSED_VAR(service);

    /* lon:4 lat:4 ver:2 amen1:2 amen2:2 phone:5 */
    prec = rec +
        sizeof(fix) + sizeof(fix) + sizeof(ushort) + sizeof(ushort) + sizeof(ushort) + SXM_GRID_PHONE_BYTELEN;
    /* brand, name, address, city, state, zip. The order doesn't matter since
     * all those fields are nil-terminated strings and can be copied over
     * regardless their real meaning.
     */
    for (j = 0; j < 6 /* six c-strings */; ++j) {
        prec += strlen(prec) + 1;
    }

    /* put all data together */
    sxm_tstream_putb(stream, rec, (size_t)(prec - rec));

    /* round up */
    sxm_tstream_alignup(stream, sizeof(uint));
}

/***************************************************************************//**
 * This function skips a single region data from bitstream
 *
 * \param[in] service   service instance
 * \param[in] pkt       bitstream
 * \param[in] region    region id. if this is an invalid one the function reads it
 * \param[in] fssize    pre-read FSSIZE. ignored if \p region is 0
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_CORRUPT Bitstream contains corrupted data
 *
 ******************************************************************************/
static int skipRegion(FuelService *service, SXMBitBuff *pkt, uint region, uint fssize) {
    FuelUpdateTypes ut;
    if (!SXM_GRID_REGION_IS_VALID(region)) {
        SKIP(11);   // region
        NEXT(fssize, 4) + 1;
    }

    while ((pkt->err == 0) &&
        (NEXT_TO(FuelUpdateTypes, ut, 2)) != FUEL_UTYPE_EOL)
    {
        SKIP(fssize);   //fsuid
        /* skip station data*/
        if (ut != FUEL_UTYPE_DELETE) {
            gfuel_skip_station(pkt);
        }
    }

    if (pkt->err != 0) {
        ERROR_UPD("Parsing error happened");
        return SXM_E_CORRUPT;
    }

    return SXM_E_OK;
}

/***************************************************************************//**
 * This function processes and stores a single region data from bitstream
 *
 * \param[in] service   service instance
 * \param[in] upd       Update related data structure
 * \param[in] pkt       bitstream
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_CORRUPT Bitstream contains unsupported data
 * \retval SXM_E_PIPE Cannot store data
 *
 ******************************************************************************/
static int processRegionUpdate(FuelService *service, FuelUpdate *upd, SXMBitBuff *pkt) {
    int rc = -1;
    SXMGridUpdate * const gupd = &upd->grid;
    //To prevent user thread from reloading db
    LOCK(service->grid.dbmutex);
    do { /* Not a loop, just a scope for break. */

        int subr = 0, div = 0, subd = 0, loc;
        ushort region;
        int section = 0;
        uint zip, fssize, bix, omax;
        fix lon = 0, lat = 0, d1;
        FuelUpdateTypes ut;
        SXMTFileStreamState ss;

        NEXT_TO(ushort, region, 11);
        NEXT(fssize, 4) + 1;
        DEBUG_UPD("Starting update for region %u. (fssize+1)=%u", region, fssize);
        if ((fssize - 1U) > FUEL_MAX_RFD_FFSIZE) {
            ERROR_PKT("Fuel RFD provides unsupported fssize(FSREGION: %u, FFSIZE: %u)",
                region, fssize);
            skipRegion(service, pkt, region, fssize);
            rc = SXM_E_OK;
            break; /* jump to exit; */
        }

        rc = sxm_grid_load_region(&service->grid, &upd->grid.base, region, TRUE);
        if (rc != SXM_E_OK) {
            if (rc == SXM_E_INVAL) {
                WARN_UPD("Unsupported Region %u, ignoring this record",
                    region);
                rc = SXM_E_OK;
                break; /* jump to exit; */
            }

            ERROR_UPD("Failed to load region %u", region);
            break; /* jump to exit; */
        }

        /* Clean out our new & delete flags */
        memset(gupd->nw, 0, gupd->map_size);
        memset(gupd->del, 0, gupd->map_size);
        section = 0;
        /* Grab the old max # of locations for this region,
        and set up our temp / working pointer */
        omax = gupd->base.dbentry[0];
        if (gupd->stream) {
            rc = sxm_tstream_clean(gupd->stream);
        }
        else {
            rc = sxm_tstream_create(gupd->dbfile, &gupd->stream);
        }
        if (rc != SXM_E_OK) {
            ERROR_UPD("Failed to init tfile stream");
            upd->update_result = rc;
            break; /* jump to exit; */
        }
        memset(&gupd->index_area[0], 0xFF,
            sizeof(*gupd->index_area) * gupd->region_size);
        gupd->maxs = 0;

        while ((pkt->err == 0) &&
            (sxm_tstream_state(gupd->stream) == SXM_TFILE_STREAM_OK) &&
            (NEXT_TO(FuelUpdateTypes, ut, 2)) != FUEL_UTYPE_EOL)
        {
            ushort ustmp;
            uint fsuid;
            NEXT(fsuid, fssize);

            /* ignore station IDs that are out of range */
            if ((fsuid < FUEL_MIN_STATION_ID) || (fsuid > FUEL_MAX_STATION_ID)) {
                if (ut != FUEL_UTYPE_DELETE) {
                    gfuel_skip_station(pkt);
                }
                WARN_UPD("Unsupported Station ID: %u, region %u",
                    fsuid, region);
                continue;
            }

            if (ut == FUEL_UTYPE_DELETE) {
                BITS(gupd->del, fsuid);
                continue;
            }

            BITS(gupd->nw, fsuid);
            gupd->index_area[fsuid] = (uint)sxm_tstream_tell(gupd->stream);

            if (fsuid > gupd->maxs) {
                gupd->maxs = fsuid;
            }

            /* Clear out our working location */
            memset(&upd->fs, 0, sizeof(upd->fs));

            /* load any existing values into an SXMFuelStation entry; */
            if ((ut == FUEL_UTYPE_MODIFY) && (fsuid <= gupd->base.dbentry[0]) &&
                (gupd->base.dbentry[fsuid] != SXM_DB_INVALID_ENTRY)) {
                SXMByteBuff obb;

                if (NULL != sxm_bytebuff_init(&obb, gupd->base.base,
                    (int)gupd->base.size,
                    (int)gupd->base.dbentry[fsuid])) {
                    lon = (fix)sxm_bytebuff_g4(&obb);
                    lat = (fix)sxm_bytebuff_g4(&obb);
                    upd->fs.version = sxm_bytebuff_g2(&obb);
                    upd->fs.amen = (uint)sxm_bytebuff_g2(&obb) << 16;
                    upd->fs.amen |= (uint)sxm_bytebuff_g2(&obb);
                    sxm_bytebuff_blob(&obb, &upd->fs.phone[0], SXM_GRID_PHONE_BYTELEN);
                    sxm_bytebuff_string(&obb, &upd->fs.brand[0], sizeof(upd->fs.brand) - 1);
                    sxm_bytebuff_string(&obb, &upd->fs.name[0], sizeof(upd->fs.name) - 1);
                    sxm_bytebuff_string(&obb, &upd->fs.address[0], sizeof(upd->fs.address) - 1);
                    sxm_bytebuff_string(&obb, &upd->fs.city[0], sizeof(upd->fs.city) - 1);
                    sxm_bytebuff_string(&obb, &upd->fs.state[0], sizeof(upd->fs.state) - 1);
                    sxm_bytebuff_string(&obb, &upd->fs.zip[0], sizeof(upd->fs.zip) - 1);

                    DEBUG_UPD("Current version for %u:%u is %u",
                        region, fsuid, upd->fs.version);
                }
                else {
                    ERROR_UPD("Failed to init reading byte buffer");
                }
            }

            /* Just in case put the over all db version in case if RFD record
            has no specified version in EXTDATA (section 7.2.3.14.1). We
            definitely don't want to have version stays 0 in case if the
            record has no version in optional field EXTDATA */
            upd->fs.version = upd->nver;

            NEXT_TO(int, loc, 2);
            if (loc == 3) {
                NEXT_TO(int, subr, 8);
            }
            if ((loc == 2) || (loc == 3)) {
                NEXT_TO(int, div, 8);
            }
            if (loc != 0) {
                NEXT_TO(int, subd, 12);
                /* convert to longitude and latitude */
                section = 1;
            }

            /* only apply lon/lat changes once we have a valid location */
            if (section == 1) {
                lon = sxm_fix_int(-168 + 2 * (int)SXM_GRID_REGION_LON_UNPACK(region));
                lat = sxm_fix_int(12 + 2 * SXM_GRID_REGION_LAT_UNPACK(region));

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

            /* merge in any new or changed values */
            if (FLAG()) {
                NEXT(bix, 7);
                if (!upd->brand[bix]) {
                    /* If there is no such type, use default one */
                    bix = 0;
                }
                if (*(upd->brand[bix]) == '\0') {
                    upd->fs.brand[0] = '\0';
                }
                else {
                    strncpy(&upd->fs.brand[0], upd->brand[bix], sizeof(upd->fs.brand) - 1);
                }
            }
            if (FLAG()) {
                BAUDOT(&upd->fs.name[0], BAUDOT_MODE_START_WITH_LETTERS,
                    48, sizeof(upd->fs.name));
            }

            if (FLAG()) {
                BAUDOT(&upd->fs.address[0], BAUDOT_MODE_START_WITH_SYMBOLS,
                    32, sizeof(upd->fs.address));
            }

            if (FLAG()) {
                BAUDOT(&upd->fs.city[0], BAUDOT_MODE_START_WITH_LETTERS,
                    24, sizeof(upd->fs.city));
            }

            if (FLAG()) {
                NEXT(bix, 7);
                strncpy(&upd->fs.state[0], sxm_states_abbr((int)bix), sizeof(upd->fs.state));
                upd->fs.state[sizeof(upd->fs.state) - 1] = '\0';
            }
            if (FLAG()) {
                if (!FLAG()) {
                    NEXT(zip, 17);
                    if (zip <= FUEL_MAX_ZIP_NUMERICAL) {
                        sxm_snprintf(upd->fs.zip, sizeof(upd->fs.zip), "%05d", zip);
                    }
                    else {
                        ERROR_UPD("unexpected numerical zip code %d", zip);
                    }
                }
                else {
                    BAUDOT(upd->fs.zip, BAUDOT_MODE_START_WITH_LETTERS,
                        FUEL_ZIP_SIZE_MAX, sizeof(upd->fs.zip));
                }
            }

            if (FLAG()) {
                ushort area, exch, num;
                NEXT_TO(ushort, area, 10); /* 3 digits */
                NEXT_TO(ushort, exch, 10); /* 3 digits */
                NEXT_TO(ushort, num, 14);  /* 4 digits */
                if ((area <= FUEL_MAX_PHONE_AREA) && (exch <= FUEL_MAX_PHONE_EXCH) &&
                    (num <= FUEL_MAX_PHONE_NUM))
                {
                    sxm_grid_encode_phone((byte*)&upd->fs.phone[0], area, exch, num);
                }
                else {
                    ERROR_UPD("Phone number (%03u)%03u-%04u is invalid",
                        area, exch, num);
                }
            }

            if (FLAG()) {
                uint amen;
                NEXT(amen, 16);
                upd->fs.amen = (upd->fs.amen & 0x0000ffff) | (amen << 16);
            }

            if (FLAG()) {
                uint amen;
                NEXT(amen, 16);
                upd->fs.amen = (upd->fs.amen & 0xffff0000) | amen;
            }
            if (FLAG()) {
                byte esize;
                NEXT_TO(byte, esize, 8);
                if (esize > 0) {
                    /* Read the version which is the first element */
                    NEXT_TO(ushort, upd->fs.version, 7);
                    SKIP(1U + /* Skip one bit till the next octet */
                              /* Skip remaining */
                        (uint)(esize - 1) * SXM_ARCH_BITS_IN_BYTE);
                }
            }

            /* now copy the new data into the temporary buffer */
            sxm_tstream_put(gupd->stream, lon);
            sxm_tstream_put(gupd->stream, lat);
            sxm_tstream_put(gupd->stream, upd->fs.version);
            ustmp = (ushort)(upd->fs.amen >> 16);
            sxm_tstream_put(gupd->stream, ustmp);
            ustmp = (ushort)(upd->fs.amen & 0xFFFF);
            sxm_tstream_put(gupd->stream, ustmp);
            sxm_tstream_putb(gupd->stream, &upd->fs.phone[0], SXM_GRID_PHONE_BYTELEN);
            sxm_tstream_puts(gupd->stream, &upd->fs.brand[0]);
            sxm_tstream_puts(gupd->stream, &upd->fs.name[0]);
            sxm_tstream_puts(gupd->stream, &upd->fs.address[0]);
            sxm_tstream_puts(gupd->stream, &upd->fs.city[0]);
            sxm_tstream_puts(gupd->stream, &upd->fs.state[0]);
            sxm_tstream_puts(gupd->stream, &upd->fs.zip[0]);
            sxm_tstream_alignup(gupd->stream, sizeof(uint));
        }

        if (sxm_tstream_state(gupd->stream) != SXM_TFILE_STREAM_OK) {
            ERROR_UPD("Output stream error detected, aborting");
            rc = SXM_E_PIPE;
            break; /* jump to exit; */
        }

        if (pkt->err) {
            ERROR_UPD("Parsing error in data file, aborting");
            rc = SXM_E_CORRUPT;
            break; /* jump to exit; */
        }

        /* find largest non-deleted old value */
        if (gupd->maxs < omax) {
            while ((omax > 0) && BITP(gupd->del, omax)) {
                --omax;
            }
        }

        if (sxm_tfile_transaction_state(gupd->dbfile) == FALSE) {
            sxm_tfile_start(gupd->dbfile);
        }

        (void)sxm_grid_merge_data(&service->grid, gupd, omax, region);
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
            (void)sxm_tfile_commit(gupd->dbfile);
            service->grid.dbupdated = TRUE;
            upd->is_db_updated = 1;
        }

    } while (FALSE);
    //User thread can reload db now
    UNLOCK(service->grid.dbmutex);

/* exit: */
    sxe_free(gupd->base.dbentry);
    gupd->base.dbentry = NULL;
    sxm_tfile_chain_free(gupd->base.chain);
    gupd->base.chain = NULL;
    LEAVE_UPD("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 * This function is called to perform the update of a single region. The logic 
 * sequence can be described as follows:
 *
 * \par Process Update Logic
 *    - load region from database; initialise record pointers
 *    - process update from file; update record pointers
 *    - start transaction
 *    - allocate blocks for new region
 *    - write new region records
 *    - delete old blocks
 *    - secure transaction
 *    - update file pointers for next region
 *
 *  \param[in] rfd       RFD metadata 
 *  \param[in] pkt       SXMBitBuff address
 *  \param[in] pArg      User data pointer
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
int sxm_gfuel_update_process(const SXMRfdMetadata *rfd,
    SXMBitBuff *pkt, ptr pArg)
{
    FuelService *service = (FuelService *)pArg;
    FuelUpdate * upd = service->upd;
    SXMGridUpdate * const gupd = &upd->grid;

    UNUSED_VAR(rfd);

    ENTER_UPD("service: %p, rfd: %p, pkt: %p", service, rfd, pkt);

    if (service->grid.ds.status->service == SXM_SERVICE_STOPPING) {
        upd->update_result = SXM_E_STATE;
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_STATE));
        return SXM_E_STATE;
    }

    if (upd->rcount-- == 0) {
        upd->update_result = SXM_E_NOENT;
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_NOENT));
        return SXM_E_NOENT;
    }

    if ((gupd->stored.status == TRUE) && (gupd->ridx <= gupd->stored.ridx)) {
        /* the region is processed, need to skip and move to next */
        upd->update_result = skipRegion(service, pkt, SXM_GRID_REGION_INVALID, 0U);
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
 * \param[in] pkt   Update bit buffer
 * \param[in] pArg  User data pointer
 *
 * \retval SXM_E_OK     update successfully completed
 * \retval SXM_E_NOMEM  heap memory allocation failed
 * \retval SXM_E_PIPE   failed to open file
 * \retval SXM_E_BAD_DB database schema mismatch
 * \retval SXM_E_STATE  the callback has been called in wrong state
 * \retval SXM_E_UNSUPPORTED The file appeared to be unsupported after reading
 *
 * \note this function runs in RFD thread context
 *
 ******************************************************************************/
int sxm_gfuel_update_start(const SXMRfdMetadata *rfd, SXMBitBuff *pkt, ptr pArg)
{
    int rc;
    FuelUpdate *upd;
    FuelService *service = (FuelService *)pArg;

    ENTER_UPD("service: %p, rfd: %p, pkt: %p", service, rfd, pkt);

    DEBUG_UPD("File %s: size %u. Compression mode %u",
              rfd->name, rfd->size, rfd->comp);

    if (service->upd != NULL) {
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_STATE));
        return SXM_E_STATE;
    }
    service->upd = (FuelUpdate*)sxe_calloc(1, sizeof(FuelUpdate));
    if (service->upd == NULL) {
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_NOMEM));
        return SXM_E_NOMEM;
    }
    upd = service->upd;

    rc = sxm_grid_database_open(&service->grid, &upd->grid.dbfile, "r+b",
                                service->aux.tfile_schema);
    if (rc != SXM_E_OK) {
        ERROR_UPD("Unable to open database for update (%s)",
            sxm_sdk_format_result(rc));
        rc = SXM_E_PIPE;
        sxe_free(service->upd);
        service->upd = NULL;
    }
    else {
        rc = sxm_grid_update_init(&service->grid, &upd->grid,
            FUEL_MAX_STATIONS, rfd);
        if (rc == SXM_E_OK) {
            upd->grid.merge_record = &gfuel_merge1;
            upd->nver = (ushort)(atoi(rfd->name + 1) % 100);

            rc = gfuel_read_brand_table(service, pkt);
            if (rc != SXM_E_OK) {
                ERROR_UPD("Update '%s' processing failed (%s)",
                          &rfd->name[0], sxm_sdk_format_result(rc));
                /* Move the service to the collecting state to let it
                 * re-evaluate the rfd collection on the next start
                 * to follow the logic the service has now
                 */
                service->grid.rfd.state = SXM_GRID_RFD_STATE_IDLE;
                sxm_grid_update_uninit(&service->grid, &upd->grid);
                sxm_tfile_close(upd->grid.dbfile);
                sxe_free(service->upd);
                service->upd = NULL;
                return rc;
            }

            NEXT(upd->rcount, 11);
            DEBUG_UPD("Updating %u region(s)", upd->rcount);

            return SXM_E_OK;
        }
        else {
            sxm_tfile_close(upd->grid.dbfile);
            sxe_free(service->upd);
            service->upd = NULL;
        }
    }

    LEAVE_UPD("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 * This function is invoked by the RFD thread to apply the update and
 * deallocate resources
 *
 * \param[in] rfd   SXMRfdMetadata address
 * \param[in] pArg  User data pointer
 *
 *  \retval SXM_E_OK      Processing completed, remove update
 *  \retval SXM_E_STATE   Service is stopping, need to interrupt
 *  \retval SXM_E_NOMEM   Not enough memory to proceed
 *  \retval SXM_E_PIPE    Cannot read or store file contents
 *
 * \note this function runs in RFD thread context
 *
 ******************************************************************************/
int sxm_gfuel_update_apply(const SXMRfdMetadata *rfd, ptr pArg) {
    int rc;
    FuelService *service = (FuelService *)pArg;
    FuelUpdate * upd = service->upd;
    SXMGridUpdate * const gupd = &service->upd->grid;

    ENTER_UPD("service: %p, rfd: %p", service, rfd);
    LOCK(service->grid.dbmutex);
    if (gupd->base.dbentry) {
        sxe_free(gupd->base.dbentry);
        gupd->base.dbentry = NULL;
    }

    /* commit any lingering transaction */
    if (sxm_tfile_transaction_state(gupd->dbfile) == TRUE) {
        (void)sxm_tfile_commit(gupd->dbfile);
    }

    if (upd->update_result == SXM_E_NOENT) {
        /* now update the database version */
        (void)sxm_tfile_start(gupd->dbfile);
        if (sxm_tfile_update_version(gupd->dbfile, upd->nver) == SXM_E_OK) {
            upd->is_db_updated = 1;
        }

        /* cleaning stored update status */
        memset(&gupd->stored, 0, sizeof(SXMGridUpdateStatus));
        rc = sxm_grid_store_upd_status(gupd->dbfile, &gupd->stored);
        if (rc != SXM_E_OK) {
            PLOG_UPD("Failed to store update status (%s)",
                sxm_sdk_format_result(rc));
        }

        (void)sxm_tfile_commit(gupd->dbfile);
        upd->update_result = SXM_E_OK;
    }
    else {
        ERROR_UPD("Update '%s' processing failed (%s)",
            &rfd->name[0], sxm_sdk_format_result(upd->update_result));

        if (upd->update_result == SXM_E_CORRUPT) {
            /* returning OK to remove corrupted update */
            upd->update_result = SXM_E_OK;
        }
    }

    if (upd->is_db_updated == 1) {
        (void)sxm_gfuel_database_restart(service);
    }

    /* cleanup */
    sxm_grid_update_uninit(&service->grid, &upd->grid);

    sxm_tfile_close(upd->grid.dbfile);

    if (upd->is_db_updated == 1) {
        sxm_lli_rfd_set_db_updated(service->grid.lli);
    }

    rc = upd->update_result;

    sxe_free(service->upd);
    service->upd = NULL;
    UNLOCK(service->grid.dbmutex);
    LEAVE_UPD("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 * This function is called to complete update after RFD resources been released
 *
 * \param[in] rfd   SXMRfdMetadata address
 * \param[in] pArg  User data pointer
 *
 *  \retval None
 * \note this function runs in RFD thread context
 *
 ******************************************************************************/
void sxm_gfuel_rfd_done(const SXMRfdMetadata *rfd, ptr pArg) {

    FuelService *service = (FuelService *)pArg;

    UNUSED_VAR(rfd);

    /* make sure the LLI is ready to accept the messages */
    if ((service != NULL))
    {
        int rc;
        rc = sxm_lli_send_event(service->grid.lli, &service, GFUEL_RFD_DONE, sizeof(ptr));
        if (rc != SXM_E_OK)
        {
            ERROR_LLI("Failed to send GFUEL_RFD_DONE message, rc=%d", rc);
        }
    }
}

/***************************************************************************//**
 * This function is invoked by the sxm_fuel_start() function.  Global variables
 * initialized and the service is registered to use the states database.
 *
 * \param[in] service   service structure address
 * \retval SXM_E_NO_STATES No states DB
 * \retval SXM_E_BAD_STATES The Db file exists but it's cannot be used
 *
 ******************************************************************************/
int sxm_gfuel_update_init(FuelService *service) {
    const int rc = sxm_states_register();
    CALLR_UPD("service: %p", service);
    return rc;
}

/***************************************************************************//**
 * Uninitializes the updater
 *
 * \param[in] service   service structure address
 *
 ******************************************************************************/
void sxm_gfuel_update_uninit(FuelService *service) {

    CALLR_UPD("(service: %p)", service);

    if (service && service->upd) {
        sxm_grid_update_uninit(&service->grid, &service->upd->grid);
        sxe_free(service->upd);
        service->upd = NULL;
    }
    sxm_states_unregister();
}
