/************************************************************************
 *                                                                      *
 *            SXM_PARKING_UPDATE.C                                      *
 *            ====================                                      *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *                         Apply the update file to the saved database  *
 *                                                                      *
 ************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_parking_update.c
 * \author Leslie French
 * \date 8/20/2013
 *
 * Apply the update file to the saved database
 *
 ******************************************************************************/

#define DEBUG_TAG "parking"

#include "sxm_parking_internal.h"

/** Keeps reference to the service only for RFD callback */
static ParkingService *gService = NULL;

/***************************************************************************//**
 * This function is called to parse over a Parking Station record in the update
 * file without processing any of the data.  Essentially, a single record is
 * discarded or 'skipped over', because it contains invalid data.  For example,
 * the Parking Station ID of the incoming record exceeds the maximum allowed by
 * the architecture.
 *
 * \param[in] pkt   SXMBitBuff address
 * \param[in] ut    update type
 * 
 * \note this function runs in RFD thread context
 *
 ******************************************************************************/
static void parking_skip_station(SXMBitBuff *pkt, ParkingUpdateTypes ut)
{
    if (ut != PARKING_UTYPE_DELETE) {
        if (FLAG()) {   // F+LOC
            uint loc;
            NEXT(loc, 2);
            if  (loc == 3) SKIP(8);
            if  (loc == 2 || loc == 3) SKIP(8);
            if  (loc != 0) SKIP(12);
        }

        if (FLAG()) SKIP(16);    // F+LOC2

        if (FLAG()) BSKIP(0);    // F+PNAME
        if (FLAG()) BSKIP(1);    // F+ADDRESS1
        if (FLAG()) BSKIP(1);    // F+ADDRESS2
        if (FLAG()) BSKIP(0);    // F+CITY
        if (FLAG()) SKIP(7);     // F+STATE

        if (FLAG()) {            // F+ZIP
            if (!FLAG()) {
                SKIP(17);
            }
            else {
                BSKIP(0);
            }
        }

        if (FLAG()) SKIP(34);   // F+PHONE
        if (FLAG()) SKIP(7);    // F+HGT1
        if (FLAG()) SKIP(7);    // F+HGT2
        if (FLAG()) SKIP(16);   // F+SPACES

        if (FLAG()) {           // F+OPERATION

            int i;
            for (i = 0; i < 7; i++) {
                uint uvalue;
                NEXT(uvalue, 2);
                if (uvalue == 2) {
                    SKIP(14);
                }
            }
        }
        if (FLAG()) SKIP(8);     // F+PRICE
        if (FLAG()) BSKIP(1);    // F+COMM
        if (FLAG()) SKIP(16);    // F+AM1
        if (FLAG()) SKIP(16);    // F+AM2
    }
    if (FLAG()) {                // F+EXT_SIZE
        uint esize;
        NEXT(esize, 8);
        SKIP(esize * SXM_ARCH_BITS_IN_BYTE);
    }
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
static void parking_merge1(SXMGridService *service, SXMTFileStream *stream, const char *rec) {
    int j;
    const char *prec = rec +
        sizeof(fix) /* lon */ + sizeof(fix) /* lat */ +
        sizeof(fix) /* dlon */ + sizeof(fix) /* dlat */ + 
        sizeof(ushort) /* ver */ +
        sizeof(ushort) /* hgt1 */ + sizeof(ushort) /* hgt2 */ +
        sizeof(ushort) /* spaces */ + sizeof(ushort) /* prices */ +
        sizeof(ushort) /* amen1 */ + sizeof(ushort) /* amen2 */ + 
        SXM_GRID_PHONE_BYTELEN;

    UNUSED_VAR(service);

    /* name, address1, address2, city, state, zip, operation, comm.
     * The order doesn't matter since all those fields are nil-terminated strings
     * and can be copied over regardless their real meaning.
     */
    for (j = 0; j < 8 /* eight c-strings */; ++j) {
        prec += strlen(prec) + 1;
    }

    /* put whole record */
    sxm_tstream_putb(stream, rec, (size_t)(prec - rec));
    /* round up */
    sxm_tstream_alignup(stream, sizeof(uint));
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
static int skipRegion(ParkingService *service, SXMBitBuff *pkt) {
    uint psize;
    ParkingUpdateTypes ut;
    int rc = SXM_E_OK;

    ENTER_UPD("service: %p, pkt: %p", service, pkt);

    SKIP(11); // region
    NEXT_TO_ADD(uint, psize, 4, 1);

    while ((pkt->err == 0) && ((NEXT_TO(ParkingUpdateTypes, ut, 2)) != 
        PARKING_UTYPE_EOL)) {
        //  csuid and version are always present
        SKIP(psize); // psuid
        SKIP(10); // version
        parking_skip_station(pkt, ut);
    }

    if (pkt->err != 0) {
        rc = SXM_E_CORRUPT;
    }

    LEAVE_UPD("(%s)", sxm_sdk_format_result(rc));

    return rc;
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
static int processRegionUpdate(ParkingService *service, ParkingUpdate *upd, 
    SXMBitBuff *pkt) {
    uint i, j, psize, psuid;
    uint omax;
    ParkingUpdateTypes ut;
    int section;
    char ptemp[128];
    int rc = SXM_E_ERROR;
    SXMGridUpdate * const gupd = &service->upd->grid;

    int version, loc;
    ushort region;
    int subr = 0, div = 0, subd = 0;
    uint bix, zip;
    fix lon = 0, lat = 0, d1;
    SXMTFileStreamState ss;
    
    //To prevent db reload while update 
    LOCK(service->grid.dbmutex);

    do {

        NEXT_TO(ushort, region, 11);
        NEXT(psize, 4) + 1;
        DEBUG_UPD("starting update for region %d. (psize+1)=%d", region, psize);

        rc = sxm_grid_load_region(&service->grid, &service->upd->grid.base, region, TRUE);
        if (rc != SXM_E_OK) {
            if (rc == SXM_E_INVAL) {
                ERROR_UPD("Unsupported Region %u, ignoring this record", region);
                rc = SXM_E_OK;
                break; /* goto exit; */
            }
            ERROR_UPD("Region %u loading failed", region);
            rc = SXM_E_PIPE;
            break; /* goto exit; */
        }

        // Clean out our new & delete flags
        memset(gupd->nw, 0, gupd->map_size);
        memset(gupd->del, 0, gupd->map_size);

        section = 0;
        omax = gupd->base.dbentry[0];
        if (gupd->stream) {
            rc = sxm_tstream_clean(gupd->stream);
        }
        else {
            rc = sxm_tstream_create(gupd->dbfile, &gupd->stream);
        }
        if (rc != SXM_E_OK) {
            ERROR_UPD("Failed to init tfile stream");
            rc = SXM_E_PIPE;
            break; /* goto exit; */
        }

        memset(&gupd->index_area[0], 0xFF, sizeof(*gupd->index_area) * gupd->region_size);
        gupd->maxs = 0;

        while ((pkt->err == 0) &&
            (sxm_tstream_state(gupd->stream) == SXM_TFILE_STREAM_OK) &&
            (NEXT_TO(ParkingUpdateTypes, ut, 2)) != PARKING_UTYPE_EOL)
        {
            ushort ustmp;
            char term = ' ';

            //  psuid and version are always present
            NEXT(psuid, psize);
            NEXT_TO(int, version, 10);

            // ignore station IDs that are out of range
            if ((psuid < PARKING_MIN_STATION_ID) || (psuid > PARKING_MAX_STATION_ID)) {
                parking_skip_station(pkt, ut);
                ERROR_UPD("Unsupported Station ID: %u, region %u", psuid, region);
                continue;
            }

            if (ut == PARKING_UTYPE_DELETE) {
                BITS(gupd->del, psuid);
                DEBUG_UPD("Deleting id %d", psuid);
                parking_skip_station(pkt, ut);
                continue;
            }

            BITS(gupd->nw, psuid);
            gupd->index_area[psuid] = (uint)sxm_tstream_tell(gupd->stream);

            DEBUG_UPD("Update id %d, type %d", psuid, ut);
            if (psuid > gupd->maxs) {
                gupd->maxs = psuid;
            }

            // Clear out our working location
            memset(&upd->fs, 0, sizeof(upd->fs));
            memset(&upd->location, 0, sizeof(upd->location));

            //  load any existing values into an SXMLocationStation entry if modify;
            if ((ut == PARKING_UTYPE_MODIFY) && (psuid <= gupd->base.dbentry[0]) &&
                (gupd->base.dbentry[psuid] != SXM_DB_INVALID_ENTRY) )
            {
                SXMByteBuff obb;
                if (sxm_bytebuff_init(&obb, gupd->base.base, (int)gupd->base.size, (int)gupd->base.dbentry[psuid]) == NULL)
                {
                    DEBUG_UPD("Failed to init buffer");
                    break; // stop doing the update
                }

                DEBUG_UPD("Loading old values");

                upd->location.lon = (fix)sxm_bytebuff_g4(&obb);
                upd->location.lat = (fix)sxm_bytebuff_g4(&obb);
                upd->location.dlon = (fix)sxm_bytebuff_g4(&obb);
                upd->location.dlat = (fix)sxm_bytebuff_g4(&obb);

                upd->fs.version = sxm_bytebuff_g2(&obb);
                upd->fs.height = sxm_bytebuff_g2(&obb);
                upd->fs.height_sec = sxm_bytebuff_g2(&obb);
                upd->fs.capacity = sxm_bytebuff_g2(&obb);
                ustmp = sxm_bytebuff_g2(&obb);
                upd->fs.price_hour = (byte)(ustmp / 10);
                upd->fs.price_day = (byte)(ustmp % 10);
                upd->fs.amen = (uint)sxm_bytebuff_g2(&obb) << 16;
                upd->fs.amen |= (uint)sxm_bytebuff_g2(&obb);
                sxm_bytebuff_blob(&obb, &upd->fs.phone[0], SXM_GRID_PHONE_BYTELEN);
                sxm_bytebuff_string(&obb, &upd->fs.name[0], sizeof(upd->fs.name) - 1);
                sxm_bytebuff_string(&obb, &upd->fs.address[0], sizeof(upd->fs.address) - 1);
                sxm_bytebuff_string(&obb, &upd->fs.address_sec[0], sizeof(upd->fs.address_sec) - 1);
                sxm_bytebuff_string(&obb, &upd->fs.city[0], sizeof(upd->fs.city) - 1);
                sxm_bytebuff_string(&obb, &upd->fs.state[0], sizeof(upd->fs.state) - 1);
                sxm_bytebuff_string(&obb, &upd->fs.zip[0], sizeof(upd->fs.zip) - 1);

                //  opening times
                sxm_bytebuff_string(&obb, &ptemp[0], sizeof(ptemp) - 1);
                for (i = 0, j= 0; i < 7; ++i) {
                    char *t = upd->fs.days[i].times;
                    while (ptemp[j]) {
                        if (ptemp[j] == ' ') {
                            ++j;
                            break;
                        } 
                        *t++ = ptemp[j++];
                    }
                }
                sxm_bytebuff_string(&obb, &upd->fs.comment[0], sizeof(upd->fs.comment) - 1);
                DEBUG_UPD("Loaded old values");
            }

            //  now process all the fields in the update record
            upd->fs.version = (ushort)version;

            DEBUG_UPD("New version %d", version);
            if (FLAG()) {
                //  update location
                NEXT_TO(int, loc, 2);
                if (loc == 3) {
                    NEXT_TO(int, subr, 8);
                }
                if ((loc == 2) || (loc == 3)) {
                    NEXT_TO(int, div, 8);
                }
                if (loc != 0) {
                    NEXT_TO(int, subd, 12);
                }
                //  convert to longitude and latitude
                if (loc != 0) {
                    section = 1;
                }

                //  only apply lon/lat changes once we have a valid location
                if (section == 1) {
                    lon = sxm_fix_int(-168 + 2 * (int)SXM_GRID_REGION_LON_UNPACK(region));
                    lat = sxm_fix_int(12 + 2 * SXM_GRID_REGION_LAT_UNPACK(region));

                    d1 = sxm_fix_int(1) >> 3;
                    lat += (subr & 15)*d1;
                    lon += (subr >> 4)*d1;
                    d1 >>= 4;
                    lat += (div & 15)*d1;
                    lon += (div >> 4)*d1;
                    d1 >>= 6;
                    lat += (subd & 63)*d1;
                    lon += (subd >> 6)*d1;
                }

                upd->location.lon = lon;
                upd->location.lat = lat;
                DEBUG_UPD("Modified location %d %d", lon, lat);
            }

            if (FLAG()) {
                signed char dlat, dlon;
                //  update secondary location

                NEXT_TO(signed char, dlat, 8);
                NEXT_TO(signed char, dlon, 8);

                upd->location.dlon = 4 * dlon; //4: convert 1/8192 to fix
                upd->location.dlat = 4 * dlat;

                DEBUG_UPD("Modified location offset %d %d",
                    upd->location.dlon, upd->location.dlat);
            }

            if (FLAG()) {
                BAUDOT(upd->fs.name, BAUDOT_MODE_START_WITH_LETTERS,
                    54, sizeof(upd->fs.name));
            }
            if (FLAG()) {
                BAUDOT(upd->fs.address, BAUDOT_MODE_START_WITH_SYMBOLS,
                    54, sizeof(upd->fs.address));
            }
            if (FLAG()) {
                BAUDOT(upd->fs.address_sec, BAUDOT_MODE_START_WITH_SYMBOLS,
                    54, sizeof(upd->fs.address_sec));
            }

            DEBUG_UPD("%s %s/%s", upd->fs.name, upd->fs.address, upd->fs.address_sec);

            if  (FLAG())
                BAUDOT(upd->fs.city, BAUDOT_MODE_START_WITH_LETTERS,
                    54, sizeof(upd->fs.city));

            if (FLAG()) {
                NEXT(bix, 7);
                strncpy(&upd->fs.state[0], sxm_states_abbr((int)bix), sizeof(upd->fs.state) - 1);
                upd->fs.state[sizeof(upd->fs.state) - 1] = '\0';
            }
            if (FLAG()) {
                if (!FLAG()) {
                    NEXT(zip, 17);
                    sxm_sprintf(&upd->fs.zip[0], "%05d", zip);
                }
                else {
                    BAUDOT(upd->fs.zip, BAUDOT_MODE_START_WITH_LETTERS,
                        15, sizeof(upd->fs.zip));
                }
            }
            DEBUG_UPD("%s, %s, %s", upd->fs.city, upd->fs.state, upd->fs.zip);

            if (FLAG()) {
                ushort area, exch, num;
                NEXT_TO(ushort, area, 10);
                NEXT_TO(ushort, exch, 10);
                NEXT_TO(ushort, num, 14);
                if ((area <= PARKING_MAX_PHONE_AREA) && (exch <= PARKING_MAX_PHONE_EXCH) &&
                    (num <= PARKING_MAX_PHONE_NUM))
                {
                    sxm_grid_encode_phone((byte*)&upd->fs.phone[0], area, exch, num);
                }
                else {
                    ERROR_UPD("Phone number (%03u)%03u-%04u is invalid",
                        area, exch, num);
                }
            }
            DEBUG_UPD("phone=%x%x%x%x%x",
                upd->fs.phone[1], upd->fs.phone[1], upd->fs.phone[2],
                upd->fs.phone[3], upd->fs.phone[4]);

            if (FLAG()) {
                NEXT_TO(ushort, upd->fs.height, 7);
                upd->fs.height = (ushort)(upd->fs.height + 72);
            }
            if (FLAG()) {
                NEXT_TO(ushort, upd->fs.height_sec, 7);
                upd->fs.height_sec = (ushort)(upd->fs.height_sec + 72);
            }
            if (FLAG()) {
                NEXT_TO(ushort, upd->fs.capacity, 16);
            }

            DEBUG_UPD("height=%d height_sec=%d capacity=%d",
                upd->fs.height, upd->fs.height_sec, upd->fs.capacity);

            if (FLAG()) {
                //  hours of operation
                for (i = 0; i < 7; i++)
                {
                    uint code, o1, c1;

                    NEXT(code, 2);
                    if (code == 0) {
                        strcpy(upd->fs.days[i].times, "C");
                    }
                    else if (code == 1) {
                        strcpy(upd->fs.days[i].times, "O");
                    }
                    else if (code == 2) {
                        NEXT(o1, 7);
                        NEXT(c1, 7);
                        sxm_snprintf(upd->fs.days[i].times, sizeof(upd->fs.days[i].times),
                            "%02d:%02d-%02d:%02d",
                            o1 >> 2, (o1 & 3) * 15, c1 >> 2, (c1 & 3) * 15);
                    }
                    DEBUG_UPD("times[%d] (Code %d): %s", i, code, upd->fs.days[i].times);
                }
            }

            if (FLAG()) {
                NEXT_TO(byte, upd->fs.price_hour, 4);
                NEXT_TO(byte, upd->fs.price_day, 4);
            }
            DEBUG_UPD("price-ranges: %d/hr %d/day", upd->fs.price_hour, upd->fs.price_day);

            if (FLAG()) {
                BAUDOT(upd->fs.comment, BAUDOT_MODE_START_WITH_SYMBOLS,
                    350, sizeof(upd->fs.comment));
            }
            DEBUG_UPD("comment %s", upd->fs.comment);

            if (FLAG()) {
                uint amen;
                NEXT(amen, 16) << 16;
                upd->fs.amen = (upd->fs.amen & 0x0000ffff) | amen;
            }

            if (FLAG()) {
                uint amen;
                NEXT(amen, 16);
                upd->fs.amen = (upd->fs.amen & 0xffff0000) | amen;
            }
            DEBUG_UPD("amen <%08x>", upd->fs.amen);

            if (FLAG()) {    // F+EXT_SIZE
                uint esize;
                NEXT(esize, 8);
                SKIP(esize * SXM_ARCH_BITS_IN_BYTE);
            }

            sxm_tstream_put(gupd->stream, upd->location.lon);
            sxm_tstream_put(gupd->stream, upd->location.lat);
            sxm_tstream_put(gupd->stream, upd->location.dlon);
            sxm_tstream_put(gupd->stream, upd->location.dlat);
            sxm_tstream_put(gupd->stream, upd->fs.version);
            sxm_tstream_put(gupd->stream, upd->fs.height);
            sxm_tstream_put(gupd->stream, upd->fs.height_sec);
            sxm_tstream_put(gupd->stream, upd->fs.capacity);
            ustmp = (ushort)(upd->fs.price_hour * 10 + upd->fs.price_day);
            sxm_tstream_put(gupd->stream, ustmp);
            ustmp = (ushort)(upd->fs.amen >> 16);
            sxm_tstream_put(gupd->stream, ustmp);
            ustmp = (ushort)(upd->fs.amen & 0xFFFF);
            sxm_tstream_put(gupd->stream, ustmp);
            sxm_tstream_putb(gupd->stream, &upd->fs.phone[0], SXM_GRID_PHONE_BYTELEN);
            sxm_tstream_puts(gupd->stream, &upd->fs.name[0]);
            sxm_tstream_puts(gupd->stream, &upd->fs.address[0]);
            sxm_tstream_puts(gupd->stream, &upd->fs.address_sec[0]);
            sxm_tstream_puts(gupd->stream, &upd->fs.city[0]);
            sxm_tstream_puts(gupd->stream, &upd->fs.state[0]);
            sxm_tstream_puts(gupd->stream, &upd->fs.zip[0]);

            for (i = 0; i < ARRAY_SIZE(upd->fs.days); ++i) {
                if (i > 0) {
                    sxm_tstream_put(gupd->stream, term);
                }
                sxm_tstream_putb(gupd->stream,
                    &upd->fs.days[i].times[0],
                    (uint)strlen(&upd->fs.days[i].times[0]));
            }
            term = '\0';
            sxm_tstream_put(gupd->stream, term);
            sxm_tstream_puts(gupd->stream, &upd->fs.comment[0]);
            sxm_tstream_alignup(gupd->stream, sizeof(uint));

            DEBUG_UPD("Updated id %d", psuid);
        }

        if (sxm_tstream_state(gupd->stream) != SXM_TFILE_STREAM_OK) {
            PLOG_UPD("Output stream error detected. Aborting");
            rc = SXM_E_PIPE;
            break; /* goto exit; */
        }

        if (pkt->err) {
            PLOG_UPD("Parsing error in data file. Aborting");
            /* updating success flag to delete this update */
            rc = SXM_E_CORRUPT;
            break; /* goto exit; */
        }

        //  find largest non-deleted old value
        if (gupd->maxs < omax) {
            while ((omax > 0) && BITP(gupd->del, omax)) {
                --omax;
            }
        }

        (void)sxm_tfile_start(gupd->dbfile);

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

    //Release DB mutex so user thread can reload db now
    UNLOCK(service->grid.dbmutex);

/* exit: */
    sxm_tfile_chain_free(gupd->base.chain);
    gupd->base.chain = NULL;
    sxe_free(gupd->base.dbentry);
    gupd->base.dbentry = NULL;
    upd->result = rc;
    LEAVE_UPD("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 * This function is called to perform the update of single region.  
 * The logic sequence can be described as follows:
 *
 *    Process Update Logic
 *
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
 *  \param[in] rfd      RFD metadata
 *  \param[in] pkt      SXMBitBuff address
 *  \param[in] pArg     User data pointer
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
int sxm_parking_update_process(const SXMRfdMetadata *rfd, SXMBitBuff *pkt, 
    ptr pArg) {
    ParkingService *const service = gService;
    ParkingUpdate *upd = service->upd;
    SXMGridUpdate * const gupd = &service->upd->grid;
    SXMStatus status;
    
    UNUSED_VAR(rfd);
    UNUSED_VAR(pArg);

    ENTER_UPD("");
    upd->result = SXM_E_ERROR;

    (void)sxm_parking_status(&status);
    if (status.service == SXM_SERVICE_STOPPING) {
        upd->result = SXM_E_STATE;
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_STATE));
        return SXM_E_STATE;
    }

    if (upd->rcount-- == 0) {
        // processing completed
        upd->result = SXM_E_NOENT;
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_NOENT));
        return SXM_E_NOENT;
    }

    if ((gupd->stored.status == TRUE) && (gupd->ridx <= gupd->stored.ridx)) {
        /* the region is processed, need to skip and move to next */
        upd->result = skipRegion(service, pkt);
    }
    else {
        upd->result = processRegionUpdate(service, upd, pkt);
    }

    gupd->ridx++;

    LEAVE_UPD("%s", sxm_sdk_format_result(upd->result));
    return upd->result;
}

/***************************************************************************//**
 * This function is invoked by the RFD thread to start the update.
 *
 * Once the indexes and records are written to the TFile, the blocks holding
 * the stale records are released.
 *
 * \param[in] rfd   SXMRfdMetadata address
 * \param[in] pkt   Update data bitbuffer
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
int sxm_parking_update_start(const SXMRfdMetadata *rfd, SXMBitBuff *pkt,
    ptr pArg) {
    ParkingService *const service = gService;
    ParkingUpdate *upd;
    int rc = SXM_E_ERROR;

    UNUSED_VAR(pArg);

    ENTER_UPD("(rfd->name: %s)", rfd->name);
    DEBUG_UPD("File %s: size %d. Compression mode %d", rfd->name, rfd->size, rfd->comp);

    if (service->upd) {
        ERROR_UPD("Update in progress");
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_STATE));
        return SXM_E_STATE;
    }

    service->upd = (ParkingUpdate *)sxe_calloc(1, sizeof(ParkingUpdate));
    if (!service->upd) {
        PLOG_UPD("ParkingUpdate allocation failed");
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_NOMEM));
        return SXM_E_NOMEM;
    }
    upd = service->upd;

    rc = sxm_grid_database_open(&service->grid, &upd->grid.dbfile, "r+b",
        PARKING_TFILE_SCHEMA_VERSION);
    if (rc != SXM_E_OK) {
        PLOG_UPD("Unable to open DB for update (%s)", sxm_sdk_format_result(rc));
        rc = SXM_E_PIPE;
        sxe_free(service->upd);
        service->upd = NULL;
    }
    else {
        rc = sxm_grid_update_init(&service->grid, &upd->grid,
            PARKING_MAX_STATIONS, rfd);
        if (rc == SXM_E_OK) {
            upd->grid.merge_record = &parking_merge1;
            NEXT(upd->rcount, 11);
            DEBUG_UPD("Processing %d regions", upd->rcount);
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
int sxm_parking_update_apply(const SXMRfdMetadata *rfd, ptr pArg) {
    ParkingService *const service = gService;
    SXMGridUpdate *gupd = &service->upd->grid;
    int rc = service->upd->result;

    UNUSED_VAR(pArg);

    ENTER_UPD("(rfd->name: %s)", rfd->name);
    //To prevent user thread from reloading db
    LOCK(service->grid.dbmutex);

    if (gupd->base.dbentry) {
        sxe_free(gupd->base.dbentry);
        gupd->base.dbentry = NULL;
    }

    /* commit any lingering transaction */
    if (sxm_tfile_transaction_state(gupd->dbfile) == TRUE) {
        (void)sxm_tfile_commit(gupd->dbfile);
    }

    if (service->upd->result == SXM_E_NOENT) /* update fully applied */ {
        DEBUG_UPD("Completed all regions");

        /* cleaning stored update status */
        memset(&gupd->stored, 0, sizeof(SXMGridUpdateStatus));
        rc = sxm_grid_store_upd_status(gupd->dbfile, &gupd->stored);
        if (rc != SXM_E_OK) {
            PLOG_UPD("Failed to store update status (%s)",
                sxm_sdk_format_result(rc));
        }

        /* now update the database version */
        (void)sxm_tfile_start(gupd->dbfile);
        (void)sxm_tfile_update_version(gupd->dbfile, 
            (uint)(atoi(rfd->name+1) % 1000));
        (void)sxm_tfile_commit(gupd->dbfile);
        DEBUG_UPD("version = %d", service->upd->nver);

        DEBUG_UPD("New version: %u -> %u",
            service->grid.db_version, service->upd->nver);

        service->upd->is_db_updated = 1;

        rc = SXM_E_OK;
    }
    else {
        ERROR_UPD("Update '%s' processing failed (%s)",
            &rfd->name[0], sxm_sdk_format_result(rc));

        if (service->upd->result == SXM_E_CORRUPT) {
            /* returning OK to remove corrupted update */
            rc = SXM_E_OK;
        }
    }

    if (service->upd->is_db_updated == 1) {
        (void)sxm_parking_database_restart(service);
        LOCK(service->grid.service_mutex);
        sxm_grid_reload_state(&service->grid);
        UNLOCK(service->grid.service_mutex);
    }

    (void)sxm_grid_update_uninit(&service->grid, &service->upd->grid);
    sxm_tfile_close(service->upd->grid.dbfile);

    if (service->upd->is_db_updated == 1) {
        sxm_lli_rfd_set_db_updated(service->grid.lli);
    }

    sxe_free(service->upd);
    service->upd = NULL;

    //Release DB mutex so user thread can reload db now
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
 *
 ******************************************************************************/
void sxm_parking_rfd_done(const SXMRfdMetadata *rfd, ptr pArg)
{
    ParkingService *const service = gService;
    UNUSED_VAR(pArg);
    UNUSED_VAR(rfd);

    /* make sure the LLI is ready to accept the messages */
    if ((service != NULL))
    {
        int rc;
        rc = sxm_lli_send_event(service->grid.lli, &service, PARKING_RFD_DONE, sizeof(ptr));
        if (rc != SXM_E_OK)
        {
            ERROR_LLI("Failed to send PARKING_RFD_DONE message, rc=%d", rc);
        }
    }
}

/***************************************************************************//**
 * This function is invoked by the sxm_parking_start() function.  Global variables
 * initialized and the service is registered to use the states database.
 *
 * \param[in] service   service structure address
 * \retval SXM_E_OK  Success
 * \retval SXM_E_NO_STATES No states DB
 * \retval SXM_E_BAD_STATES The Db file exists but it's cannot be used
 * 
 ******************************************************************************/
int sxm_parking_update_init(ParkingService *service)
{
    const int rc = sxm_states_register();
    if (rc == SXM_E_OK) {
        gService = service;
    }
    CALLR_UPD("service: %p", service);
    return rc;
}

/***************************************************************************//**
 * This function is invoked by the sxm_parking_stop() function.  Global variables
 * initialized and the service is unregistered to use the states database.
 *
 * \param[in] service service instance
 *
 ******************************************************************************/
void sxm_parking_update_uninit(ParkingService *service)
{
    if (service && service->upd) {
        sxm_grid_update_uninit(&service->grid, &service->upd->grid);
        sxe_free(service->upd);
        service->upd = NULL;
    }
    gService = NULL;
    sxm_states_unregister();

    CALLR_UPD("");
}
