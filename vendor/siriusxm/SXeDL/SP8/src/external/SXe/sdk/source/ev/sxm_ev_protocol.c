/************************************************************************
 *                                                                      *
 *            SXM_EV_PROTOCOL.C                                         *
 *            =================                                         *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *                       Implementation of the bitstream decoder for Ev *
 *                                                                      *
 ************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_ev_protocol.c
 * \author Leslie French
 * \date 8/20/2013
 *
 * Implementation of the bitstream decoder for Ev
 *
 ******************************************************************************/

#define DEBUG_TAG "ev"

#include <stddef.h>
#include "sxm_ev_internal.h"
#include <util/sxm_image_internal.h>

#ifdef SXM_DEBUG_PKT_METRICS
SXESDK_API uint ev_packets = 0;
SXESDK_API uint ev_bytes = 0;
#endif

/************************************************************************
 *                                                                      *
 *            Private prototypes                                        *
 *            ======================                                    *
 *                                                                      *
 ************************************************************************/

static int ev_index_compare_callback(const EvFavLocation *p1,
                                     const EvFavLocation *p2);

static int ev_locations_region_compare_callback(const EvFavLocation *p1,
                                                const EvFavLocation *p2);

static void ev_check_timestamp(EvService *service, const SXMSXeTime_t time_now);

static void ev_replay(EvService *service);

static int ev_extract(EvService *service, SXMEVLocation *ret,
                      short res, uint rec_id, int hix);

static int ev_poi_extract(EvService *service, SXMEVLocation *ret,
                          uint id, ushort flags, const EvRecord *rec);

/***************************************************************************//**
 *
 * Load info about the file from EV's "F" directory
 *
 * \param[in] service    service instance 
 * \param[out] out a pointer to the image instance
 * \param[in] id the id of the logo file we wish to retrieve 
 * \param[in] type the type (S/M/L) of the image we wish to retrieve
 * \param[in] ver the version of the logo file we wish to retrieve
 *
 * \return SXM_E_OK Success or corresponding error code
 *
 ********************************************************************************/
static int ev_load(EvService *service, SXMEVLogo *out, int id, EvLogoType type, int ver) {
    int rc;
    ENTER_EXT("id: %d, type: %d, ver:%d", id, type, ver);

    sxm_snprintf(&out->desc.file[0], sizeof(out->desc.file), EV_LOGO_FILENAME_FMT, id, type, ver);

    out->format = SXM_IMAGE_PNG;
    rc = sxm_image_init(out, 'F', EV_SERVICE_NAME, NULL, SXM_IMAGE_UNKNOWN_SIZE);

    LEAVE_EXT("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 *
 * Handle availability packet.
 *
 * Parses availability data from an incoming packet (AU) and updates
 * the corresponding record structure in the service.
 *
 * \param[in] service service instance
 * \param[in] pkt pointer to the SXMBitBuff containing packet data.
 * \param[in] fp SXMPacket (AU) pointer
 * \param[in] pUpdated optional. If not provided (i.e. \p NULL) the notification
 *                     will be sent via corresponding callbacks if any piece of
 *                     data has been changed. If provided - the notification shall
 *                     be issued by the caller depending on the value of \p pUpdated
 *                     returned by the function. I.e. *pUpdated == TRUE the data
 *                     has been updated and the notification shall be called by
 *                     the caller;  *pUpdated == FALSE means no notification needed
 *                     since no updates detected.
 *
 ********************************************************************************/
static void ev_handle_availability_packet(EvService *service, SXMBitBuff *pkt,
                                          SXMPacket *fp, BOOL *pUpdated)
{
    ushort atypesize, ctauver, cssize, numsize, pkt_time, region;
    int region_idx = SXM_GRID_REGION_INVAL_IDX;
    int rc = SXM_E_OK;
    uint ctsize, autot, aucnt;
    uint csuid = 0;
    EvRecord *pih = NULL;
    EvFavLocation *ifav = NULL;

    NEXT_TO(ushort, region, 11);

    DEBUG_PKT("Region: %u", region);

    // If we don't have this region loaded, there's no point in handling the
    // availability data in this AU.
    region_idx = sxm_grid_baseix(&service->grid, region);
    if ((region_idx == SXM_GRID_REGION_INVAL_IDX) &&
        (0 == sxm_grid_is_favorite_region(&service->grid, region))) {
            DEBUG_PKT("Ignore AU since it doesn't belong to neither GRID nor PPOI");
            return;
    }

    // Stop here if neither regular nor favorite points exists
    if ((service->grid.sp == 0) && (service->fav_data->count == 0)) {
        DEBUG_PKT("No low-level processing since no one is interested in it");
        return;
    }

    // Time in minutes since 00:00 UTC
    NEXT_TO(ushort, pkt_time, 11);

    // Read, and then check the ctauver against our text versions
    NEXT_TO(ushort, ctauver, 8);
    if ((ctauver != service->grid.root->sections[EV_TEXT1].version) &&
        (ctauver != service->grid.root->sections[EV_TEXT2].version)) {
        DEBUG_PKT("Ignored textver (have: %d/%d, incoming: %d)",
            service->grid.root->sections[EV_TEXT1].version,
            service->grid.root->sections[EV_TEXT2].version, ctauver);
        return;
    }

    NEXT_TO_ADD(ushort, cssize, 4, 1);
    NEXT_TO_ADD(ushort, atypesize, 3, 1);
    NEXT_TO_ADD(ushort, numsize, 4, 1);

    // one or more AUs for this region if 'ctsize' is present
    if (FLAG()) {
        NEXT(ctsize, 4) + 1;
        NEXT(autot, ctsize) + 1;
        NEXT(aucnt, ctsize);
    }
    else {
        autot = 1;
        aucnt = 0;  // only one AU for this region
    }

    if (0 != pkt->err) {
        ERROR_PKT("Availability AU Header reading failed");
        return;
    }

    if (cssize > EV_MAX_CSSIZE_VALUE) {
        ERROR_PKT("Unsupported CSSIZE value %02x", cssize);
        return;
    }

    if (atypesize > EV_MAX_ATYPESIZE) {
        ERROR_PKT("Unsupported ATYPESIZE value %02x", atypesize);
        return;
    }

    if (region_idx != SXM_GRID_REGION_INVAL_IDX) {
        LOCK(service->grid.service_mutex);
        // cache the AU in the CFile (if room) and if it passes CRC check
        rc = sxm_grid_aucheck(&service->grid, (uint)region_idx, fp, aucnt);
        if ((rc == SXM_E_OK) || (rc == SXM_E_NOENT)) {
            // Either all content or timestamp only has been updated
            BITSET(service->grid.sections_update, EV_BASE);
            if (rc == SXM_E_OK) {
                BITSET(service->grid.sections_update, EV_HEAP);
            }
        }
        UNLOCK(service->grid.service_mutex);
        if (rc == SXM_E_INVAL) {
            // Nothing to process further
            return;
        }
        // Check the availability time
        if (pkt_time != service->avail_au[region_idx].new_group_au_flag)
        {
            // erase any accumulated working copy information
            memset(&service->avail_au[region_idx], 0, sizeof(SXMGridDataAU));

            service->avail_au[region_idx].new_group_au_flag = pkt_time;
            DEBUG_PKT("New Availability time %d found", pkt_time);
        }

        if (aucnt < SXM_GRID_AUS_PER_REGION) {
            BITSET(service->avail_au[region_idx].au_cnt, aucnt);
        }
        // Set the total value
        service->avail_au[region_idx].tot_au = SXM_GRID_COMPLETE_AU_MASK(autot);
    }
    else if (sxm_crc32_check(fp->packet, fp->pl, &fp->crc) == 0) {
        WARN_PKT("CRC check failed. AU CRC: 0x%X", fp->crc);
        return;
    }

    if (rc == SXM_E_OK) {
        LOCK(service->grid.service_mutex);
        // While there's still data left in the packet, process another charge station
        while (pkt->b <= pkt->e) {
            uint delta = 0;
            uint code;
            EvRecord *rec = NULL;

            if (FLAG() == 1)
                delta = 1;
            else if (FLAG() == 1)
                delta = 2;
            else if (FLAG() == 1)
                delta = 3;
            else if (FLAG() == 1)
                delta = 4;
            else if (FLAG() == 1)
                delta = 5;
            else if (FLAG() == 1)
                delta = 6;
            else
                NEXT(csuid, cssize);

            if (0 != pkt->err) {
                /* This section means that we try to read the data out of the
                 * but the buffer has only padding bits
                 */
                DEBUG_PKT("CSUID reading failed "
                    "(AU %u/%u, region: %u, time: %u, version: %u)",
                    aucnt, autot, region, pkt_time, ctauver);
                rc = SXM_E_OK;
                break;
            }

            csuid += delta;
            code = SXM_GRID_ID_PACK(region, csuid);

            //  find the heap record for this station, if it is in the scan list
            if (region_idx != SXM_GRID_REGION_INVAL_IDX) {
                pih = (EvRecord *)sxm_grid_get_poi_data(&service->grid, code, region_idx);
                if (pih) {
                    rec = &service->staged;        // staged record
                    *rec = *pih;   // copy current record contents
                }
            }
            ifav = (EvFavLocation*)sxm_grid_is_poi_from_favorite_list(&service->grid, code);
            if ((NULL != ifav) && (NULL == rec)) {
                rec = &service->staged;
                *rec = ifav->fav_station;
            }

            // We still need to parse out the availability, even if we are ignoring the location!

            if (NULL != rec) { // clear existing availability data
                int i;
                for (i = 0; i < rec->chargec; i++) { 
                    memset(&rec->chargers[i], 0, sizeof(rec->chargers[i]));
                }
                rec->chargec = 0;
            }

            if (FLAG()) {
                uint eno = 0, chnum = 0;

                NEXT(eno, 3) + 1U;

                // If we have a record that matches, update the time
                // and charger count right now (just in case we don't have
                // any chargers); note that we may not have found a heap record
                // for this location, in which case we'll still have to read the
                // packet data even if we don't update any records.

                if (rec) {
                    rec->chargec = (byte)eno;
                }

                for (chnum = 0; chnum < eno; ++chnum) {
                    ushort numavail, numinuse, numoff;
                    byte type;

                    NEXT_TO(byte, type, atypesize);
                    NEXT_TO(ushort, numavail, numsize);
                    NEXT_TO(ushort, numinuse, numsize);

                    // The number of plugs offline is optional, however
                    if (FLAG()) {
                        NEXT_TO(ushort, numoff, numsize);
                    }
                    else {
                        numoff = 0;
                    }

                    // If we have a record for this station, then save off our data.
                    if (rec) {
                        SXMEVCharger *charge_ptr = &rec->chargers[chnum];

                        charge_ptr->type = type;
                        charge_ptr->valid = EV_VALID_FULL_MASK;
                        charge_ptr->available = numavail;
                        charge_ptr->inuse = numinuse;
                        charge_ptr->offline = numoff;
                        charge_ptr->total = numavail + numinuse + numoff;
                    }

                    if (0 != pkt->err) {
                        ERROR_PKT("Failed to parse Availability entry[%u] "
                            "(AU %u/%u, region: %u, time: %u, version: %u, csuid: %u)",
                            chnum, aucnt, autot, region, pkt_time, ctauver, csuid);
                        rc = SXM_E_ERROR;
                        break;
                    }
                }
            }

            // See if the extension is present
            if (FLAG()) {
                uint extsize;
                NEXT(extsize, 7) + 1;
                // Skip past any extension data
                SKIP(extsize);
            }

            if (NULL != rec) {
                rec->time = pkt_time;
                rec->ctauver = ctauver;
                // if record has changed, update it and set the dirty flag
                if (pih && (memcmp(rec, pih, sizeof(EvRecord)) != 0))
                {
                    // if record has changed, update it and set the dirty flag
                    *pih = *rec;  // copy changed record
                    service->grid.stations.dirty_flag = TRUE;
                }
                if (ifav && (memcmp(rec, &ifav->fav_station, sizeof(EvRecord)) != 0))
                {
                    // if record has changed, update it and set the dirty flag
                    ifav->fav_station = *rec;
                    service->grid.fav.dirty_flag = TRUE;
                    service->grid.fav.user_flags |= ifav->ppoi_spec.type_flags;
                    BITSET(service->grid.sections_update, EV_PPOI);
                }
            }
        }
        UNLOCK(service->grid.service_mutex);
    }

    // If the region containing our extraction point is updated and we have completed all the AUs
    // belonging to that update group, and a station record has been updated,
    // then issue a notification
    // Set au_flag to TRUE when we processed all the AUs for the region 
    if (region_idx != SXM_GRID_REGION_INVAL_IDX)
    {
        if (service->avail_au[region_idx].au_cnt == service->avail_au[region_idx].tot_au)
        {
            service->grid.stations.au_flag = TRUE;
        }
    }

    sxm_grid_notify_new_data(&service->grid, pUpdated);

    if (SXM_E_OK == rc) {
        EVENT_PKT("PROCESSED AVAILABILITY "
            "(AU %u/%u, region: %u, time: %u, version: %u)",
            aucnt, autot, region, pkt_time, ctauver);
    }
    else {
        ERROR_PKT("Availability processing failed"
            "(AU %u/%u, region: %u, time: %u, version: %u)",
            aucnt, autot, region, pkt_time, ctauver);
    }

    return;
}

/***************************************************************************//**
 *
 * Parses text data from an incoming packet and updates the corresponding
 * structure in the service.
 *
 * \param[in] service service instance
 * \param[in] pkt pointer to the SXM BitBuff containing packet data.
 *
 ********************************************************************************/
static void ev_handle_text_packet(EvService *service, SXMBitBuff *pkt)
{
    ushort ctauver;
    uint text1_ver, text2_ver, atypesize;

    LOCK(service->grid.service_mutex);

    text1_ver = service->grid.root->sections[EV_TEXT1].version;
    text2_ver = service->grid.root->sections[EV_TEXT2].version;

    NEXT_TO(ushort, ctauver, 8);

    // Check to see if we already have this
    if ((ctauver == text1_ver) || (ctauver == text2_ver)) {
        DEBUG_PKT("Ignored already saved version: %u", ctauver);
    }
    else if ((NEXT(atypesize, EV_CHTYPE_ATYPESIZE_BITLEN) + 1) > EV_MAX_ATYPESIZE) {
        ERROR_PKT("Unsupported ATYPESIZE value %02x", atypesize);
    }
    else {
        const int text1_invalid     = (text1_ver == EV_MAX_INVALID_TEXT);
        const int text2_not_invalid = (text2_ver != EV_MAX_INVALID_TEXT);
        uint sec_to_replace, record_idx;
        ushort chtype_num, chtype, oldver;
        EvChargerTypes *types_working;

        // This is new, so we'll have to bump one of the old versions; note that 
        // ev_greater_or_rollover will ensure EV_TEXT2 gets updated in the case that
        // it is currently set to EV_INVALID_TEXT_VER
        if  (text1_invalid ||
            (text2_not_invalid && ((text2_ver > text1_ver) || ((text2_ver < 127) && (text1_ver >= 127))))) {
                sec_to_replace = EV_TEXT1;
                types_working = &service->data->texts1.texts1[0];
        } else {
            sec_to_replace = EV_TEXT2;
            types_working = &service->data->texts2.texts2[0];
        }

        NEXT_TO_ADD(ushort, chtype_num, EV_CHTYPE_CHTYPE_NUM_BITLEN, 1);

        oldver = service->grid.root->sections[sec_to_replace].version;
        service->grid.root->sections[sec_to_replace].version = ctauver;
        service->grid.root->sections[sec_to_replace].count = chtype_num;

        // Clean out the area for the incoming text data.
        sxm_cfile_clear_section(service->grid.root, sec_to_replace);

        for (chtype = 0; chtype < chtype_num; chtype++) {
            BOOL short_name_flag = FALSE;
            BOOL long_name_flag = FALSE;
            const char *baseline_short_text_ptr = NULL;
            const char *baseline_long_text_ptr = NULL;

            byte atype;
            NEXT_TO(byte, atype, atypesize);
            types_working[atype].atype = atype;
            NEXT_TO(byte, types_working[atype].chtype, EV_CHTYPE_CHTYPE_BITLEN);

            if (FLAG()) {
                short_name_flag = TRUE;
                BAUDOT(types_working[atype].shortName, BAUDOT_MODE_START_WITH_LETTERS,
                36, sizeof(types_working[atype].shortName));
            }
            if (FLAG()) {
                long_name_flag = TRUE;
                BAUDOT(types_working[atype].longName, BAUDOT_MODE_START_WITH_LETTERS,
                196, sizeof(types_working[atype].longName));
            }

            if (0 != pkt->err) {
                ERROR_PKT("Failed to parse Charger Type [%u] (version: %u)", chtype, ctauver);
                break;
            }

            if (!(short_name_flag && long_name_flag)) {
                sxm_ev_get_text_from_baseline(service, types_working[atype].chtype, &baseline_short_text_ptr, &baseline_long_text_ptr, NULL);
            }
            if (!short_name_flag && baseline_short_text_ptr) {
                strncpy(types_working[atype].shortName, baseline_short_text_ptr, sizeof(types_working[atype].shortName) - 1);
                types_working[atype].shortName[sizeof(types_working[atype].shortName) - 1] = '\0';
            }
            if (!long_name_flag && baseline_long_text_ptr) {
                strncpy(types_working[atype].longName, baseline_long_text_ptr, sizeof(types_working[atype].longName) - 1);
                types_working[atype].longName[sizeof(types_working[atype].longName) - 1] = '\0';
            }
        }

        if (0 == pkt->err) {
            // Remove any availability data using the old version; this should 
            // (hypothetically) do nothing,as there should not be a situation where
            //  3 different charge type sets are being used simultaneously.
            // When purging the charge data for a version, it is sufficient to just set
            // the chargec to zero, as the absence of any charge count data in the
            // record is the trigger to pull the charge data from the baseline
            // during extraction.
            for (record_idx = 0; record_idx < service->grid.sp; record_idx++) {
                EvRecord *record_ptr = &(service->stations.items[record_idx]);

                if (record_ptr->ctauver == oldver) {
                    record_ptr->time = 0;
                    record_ptr->ctauver = EV_MAX_INVALID_TEXT;
                    record_ptr->chargec = 0;
                }
            }

            // By this point, sec_to_replace indicates either the EV_TEXT1 or
            // EV_TEXT2 has been updated
            BITSET(service->grid.sections_update, sec_to_replace);
            DEBUG_PKT("Replaced text version %d with %d)", (int)oldver, (int)ctauver);

            EVENT_PKT("PROCESSED CHARGER TYPE (version: %u)", ctauver);
        }
        else {
            /* Invalidate the section */
            service->grid.root->sections[sec_to_replace].version = EV_MAX_INVALID_TEXT;
            service->grid.root->sections[sec_to_replace].count = 0U;
            /* Clean out the area for the incoming text data. */
            sxm_cfile_clear_section(service->grid.root, sec_to_replace);
            ERROR_PKT("Charger Type processing failed (version: %u)", ctauver);
        }
    }

    UNLOCK(service->grid.service_mutex);

    return;
}

/***************************************************************************//**
 *
 * Parses logo data from an incoming packet and updates the corresponding
 * structure in the service.
 *
 * \param[in] service service instance
 * \param[in] pkt pointer to the SXM BitBuff containing packet data.
 *
 ********************************************************************************/
static void ev_handle_logo_packet(EvService *service, SXMBitBuff *pkt) {
    EvLogoType logotype;
    EvLogoUpdateType operation;
    uint ctsize, autot, aucnt, image_size;
    byte version;
    ushort logoid;

    SKIP(8);     // Update Version Number
    NEXT_TO(ushort, logoid, 9);    // 0 is reserved to be a "default logo"
    NEXT_TO(EvLogoType, logotype, 2);  // 0 - low, 1 - med, 2 - high, 3 - undef
    NEXT_TO(EvLogoUpdateType, operation, 1); // 0 - delete the logo file (no payload) , 1 - replace or new
    NEXT_TO(byte, version, 8);   // use this to keep track of what's been update

    // one or more AUs for this region if 'ctsize' is present
    if (FLAG()) {
        NEXT(ctsize, 4) + 1;
        NEXT(autot, ctsize);
        NEXT(aucnt, ctsize);
    }
    else {
        autot = aucnt = 0;  // only one AU for this region
    }
    // If we're here, we updating or creating a new version of an image.
    // Image data starts on the next byte, so perform an alignment.
    ALIGN();
    image_size = (uint)(pkt->e - pkt->b);

    if (0 != pkt->err) {
        ERROR_PKT("Failed to read Logo AU Header");
        return;
    }

    // ignore this AU if it belongs to a group of more than EV_MAX_LOGO_AU
    if ((autot + 1U) > EV_MAX_LOGO_AU) {
        ERROR_PKT("EV Logo Image AUTOT (%d) exceeds maximum AU count (%d)",
                  autot + 1U, EV_MAX_LOGO_AU);
        return;
    }

    // Ignore this AU if the image content less that the smallest
    // allowed image
    if ((operation != EV_LOGO_DELETE) && (image_size < EV_MIN_LOGO_SIZE)) {
        ERROR_PKT("EV Logo Image exceeds minimum size %u",
            image_size);
        return;
    }

    // ignore this AU if the type is unsupported
    if (logotype >= EV_LOGO_COUNT) {
        ERROR_PKT("EV Logo Image has unsupported type %d",
            logotype);
        return;
    }

    if (operation == EV_LOGO_DELETE) {
        if (logoid != EV_LOGO_DEFAULT_ID) {
            char filename[EV_LOGO_FILENAME_LEN];

            // Generate the filename to delete
            sxm_snprintf(filename, sizeof(filename),
                     EV_LOGO_FILENAME_FMT,
                     logoid, logotype, version);

            // Remove file; if doesn't exists - that is fine.
            sxm_file_remove(EV_LOGOS_FILE_TYPE, EV_SERVICE_NAME, filename);
            sxm_ev_update_logo_ver(service, service->logo_base, logoid, logotype, -1);

            EVENT_PKT("PROCESSED LOGO DELETION: %s", filename);
        }
        else {
            DEBUG_PKT("Ignored Default Logo deletion");
        }
        return;
    }

    // Is this the start of a new image series?
    if (aucnt == 0) {
        service->image.offset = 0;
        service->image.last_auct = 0;
        service->image.last_logo_id = logoid;
        service->image.overflow = FALSE;
    }
    else {
        // Otherwise, make sure this AU follows in sequence
        if (((uint)(service->image.last_auct + 1) != aucnt) ||
            (service->image.last_logo_id != logoid)) {
            // Nothing we can do ... wait to re-sync
            DEBUG_PKT("Ignored out-of-sequence AU[%u] "
                      "(logoid: %u, type: %u, version: %u)",
                      aucnt, logoid, logotype, version);
            return;
        }

        service->image.last_auct = (byte)(aucnt & 0xFF);
    }

    // Now, copy the image data from the AU into the service's work area
    if ((ushort)(service->image.offset + image_size) <= sizeof(service->image.data)) {
        memcpy(&(service->image.data[service->image.offset]), pkt->b, (size_t)(image_size));
        service->image.offset = (ushort)(service->image.offset + pkt->e - pkt->b);
        DEBUG_PKT("SAVED Logo AU[%u] (logoid: %u, type: %u, version: %u, size: %u)",
                  aucnt, logoid, logotype, version, (pkt->e - pkt->b));
    }
    else {
        // Otherwise, the image exceeds the buffer size, mark overflow condition.
        service->image.overflow = TRUE;
        ERROR_PKT("EV Logo Image too large (logoid: %u, type: %u, version: %u, size: %u)",
                  logoid, logotype, version, (service->image.offset + (ushort)(image_size)));
        return;
    }

    // If the image is complete, then do a write to disk
    if ((aucnt == autot) && (service->image.overflow == FALSE)) {
        // Do we have this version? In accordance with the protocol specification
        // the NEW-REPLACE command shall do check for
        // the version (5.1.6 Operation (OPER))
        if (sxm_ev_get_logo_version_from_baseline(service, logoid, logotype) != version) {
            char filename[EV_LOGO_FILENAME_LEN];
            int retval;

            sxm_snprintf(filename, sizeof(filename) - 1, EV_LOGO_FILENAME_FMT,
                logoid, logotype, version);

            // Save off our image to the "F" folder
            retval = sxm_file_save(EV_SERVICE_NAME,         // module
                                   filename,                // file
                                   service->image.data,     // buffer
                                   service->image.offset);  // size (bytes)
            if (retval == 0) {
                // Now that we've saved this off, update our T-File/DB for future use
                retval = sxm_ev_update_logo_ver(service, service->logo_base, logoid, logotype, version);
                if (retval == SXM_E_OK) {
                    // notify new/updated logo is available
                    service->grid.ds.report(SXM_CALLBACK_EV_LOGO_UPDATED, logoid, service->grid.ds.dsuser);
                }
                else {
                    WARN_PKT("Failed to update logos table(%s)", sxm_sdk_format_result(retval));
                }

                EVENT_PKT("SAVED LOGO: %s", filename);
            }
            else {
                ERROR_PKT("Failed to save Logo: %s", filename);
            }
        }
        else {
            DEBUG_PKT("Skipped existing Logo saving "
                "(logoid: %u, type: %u, version: %u)",
                logoid, logotype, version);
        }
    }

    return;
}

/********************************************************************//**
 *
 * Qualifies RFD metadata and provides corresponding version if it's ok.
 *
 * \param[in] service service instance
 * \param[in] rfd parsed RFD metadata instance
 * \param[out] old_version extracted old/from version
 * \param[out] upd_version extracted upd/to version
 *
 * \retval SXM_E_OK Update is good and versions provided
 * \retval SXM_E_INVAL Update seems incorrect
 *
 ************************************************************************/
static int ev_qualify_metadata(EvService *service, const SXMRfdMetadata *rfd,
                               uint *old_version, uint *upd_version)
{
    int rc;
    ENTER_PKT("");

    // check to see if we support this update file by looking at the prefix/size
    if ((rfd->name[0] != EV_UPDATE_FNAME_PREFIX) ||
        (strlen(rfd->name) != EV_UPDATE_FNAME_SIZE)) {
        ERROR_PKT("Invalid update filename: %s.", rfd->name);
        rc = SXM_E_INVAL;
    }
    else {
        // For EV, the updates come in the form Uxxxyyy; we can do some
        // simple arithmetic to get the old & new versions from the name.
        *old_version = (uint)atoi(rfd->name + 1);
        *upd_version = *old_version % 1000;
        *old_version = *old_version / 1000;
        rc = SXM_E_OK;
    }

    LEAVE_PKT("%s", sxm_sdk_format_result(rc));
    return rc;
}

/************************************************************************
 *                                                                      *
 *            Collection Layer                                          *
 *            ================                                          *
 *                                                                      *
 ************************************************************************/

/********************************************************************//**
 * The complete function is called when a complete AU is
 * received. The complete function determines the type of
 * AU for the service and passes it to the appropriate function.
 *
 * \param[in] service service instance
 * \param[in] pkt buffer instance associated with the data
 * \param[in] packet buffer with the raw data 
 * \param[in] pl size of the data available via \p packet
 * \param[in] ts timestamp of the AU which is being processed
 * \param[in] pUpdated optional. If not provided (i.e. \p NULL) the notification
 *                     will be sent via corresponding callbacks if any piece of
 *                     data has been changed. If provided - the notification shall
 *                     be issued by the caller depending on the value of \p pUpdated
 *                     returned by the function. I.e. *pUpdated == TRUE the data
 *                     has been updated and the notification shall be called by
 *                     the caller;  *pUpdated == FALSE means no notification needed
 *                     since no updates detected.
 ************************************************************************/
static void ev_complete(EvService *service, SXMBitBuff *pkt, byte *packet, uint pl,
                        SXMSXeTime_t ts, BOOL *pUpdated)
{
    SXMPacket fp;
    uint pvn;
    EvCarouselIDs cid;

    UNUSED_VAR(ts);

    ENTER_PKT("");

    DEBUG_PKT("=================="
              " EV AU PROCESSING "
              "==================");

    //  if it's the wrong PVN we can stop now
    if ((NEXT(pvn, 4)) != 1) {
        ERROR_PKT("(wrong PVN: %u != 1)", pvn);
        LEAVE_PKT("");
        return;
    }

    NEXT_TO(EvCarouselIDs, cid, 3);

    // don't check CRC on data until we know we need it
    fp.packet = packet;
    fp.pl = pl;
    switch (cid) {
        case EV_CARID_PLUG_AVAL1:
        /* Fall thru */
        case EV_CARID_PLUG_AVAL2: {
            if ((service->grid.state == SXM_GRID_STATE_ALL) ||
                ((service->grid.state == SXM_GRID_STATE_READY) && (0 != service->fav_data->count))) {
                ev_handle_availability_packet(service, pkt, &fp, pUpdated);
            }
        }
        break;

        case EV_CARID_RFD_METADATA: {
            sxm_grid_rfd_handle_metadata(&service->grid,
                    service->rfd_options.nslots, pkt, &fp);
        }
        break;

        case EV_CARID_RFD_DATA: {
            sxm_grid_lli_rfd_add(&service->grid, packet, (int)pl);
        }
        break;

        case EV_CARID_LOGOS: {
            if (sxm_crc32_check(packet, pl, &fp.crc) == 0) {
                WARN_PKT("CRC check failed. AU CRC: 0x%X, CARID: %d", fp.crc, cid);
                break;
            }
            ev_handle_logo_packet(service, pkt);
        }
        break;

        case EV_CARID_CHTYPE: {
            if (sxm_crc32_check(packet, pl, &fp.crc) == 0) {
                WARN_PKT("CRC check failed. AU CRC: 0x%X, CARID: %d", fp.crc, cid);
                break;
            }
            ev_handle_text_packet(service, pkt);
        }
        break;

        default: {
            ERROR_PKT("Unsupported Carousel ID: %d", cid);
        }
        break;
    }

    return;
}

/***************************************************************************//**
 * Dispatch AU for processing.
 * Called by the monitor thread when a new Access Unit (AU) is ready for processing.
 *
 * \param[in] pBuff points to buffer containing the AU
 * \param[in] pl packet (AU) length in bytes
 * \param[in] dsuser service instance
 *
 ********************************************************************************/
void sxm_ev_complete_au(byte *buff, int pl, ptr dsuser) {
    SXMBitBuff pkt;
    EvService *service = (EvService*)dsuser;

#ifdef SXM_DEBUG_PKT_METRICS
    // Update statistics
    ev_packets++;
    ev_bytes += (uint)pl;
#endif

    sxm_bitbuff_setup(&pkt, buff, (uint)(pl - CRC_BYTELEN));
    ev_complete(service, &pkt, buff, (uint)pl, sxm_sxe_time_now(), NULL);

    return;
}

/********************************************************************//**
 * The function initializes the necessary service information.
 *
 * \param[in] service service instance
 *
 ************************************************************************/
int sxm_ev_protocol_start(EvService *service) {
    uint i, j;
    int rc;
    SXMCFileValidationResult validationResult = SXM_CFILE_INVALID;

    ENTER_PKT("service: %p", service);

    // Initialize the grid part
    rc = sxm_grid_init(&service->grid, (void**)&service->data, sizeof(EvSave));
    if (rc != SXM_E_OK) {
        if (rc == SXM_E_NOENT) {
            /* Check if the file is invalid or just created */
            validationResult = sxm_cfile_validate(&service->data->root);
        }
        else {
            ERROR_PKT("sxm_grid_init failed (%s)", sxm_sdk_format_result(rc));
            LEAVE_PKT("%s", sxm_sdk_format_result(rc));
            return rc;
        }
    }

    service->grid.root = &service->data->root;
    service->grid.heap_sec = EV_HEAP;
    service->grid.heap = &(service->data->heap.heap[0].heap);
    service->texts1 = &service->data->texts1.texts1[0];
    service->texts2 = &service->data->texts2.texts2[0];
    for (i = 0; i < ARRAY_SIZE(service->grid.bptr); ++i) {
        service->grid.bptr[i] = &service->data->baseb.baseb[i];
    }
    service->fav_data = &service->data->fav_loc.fav_loc[0];

    // Initialize the PPOI part of the grid
    service->grid.fav.count = &service->fav_data->count;
    service->grid.fav.capacity = ARRAY_SIZE(service->fav_data->locations);
    service->grid.fav.item_size = sizeof(EvFavLocation);
    service->grid.fav.index_compare_callback =
        (SXMGridCompareCallaback_t)&ev_index_compare_callback;
    service->grid.fav.region_compare_callback =
        (SXMGridCompareCallaback_t)&ev_locations_region_compare_callback;
    service->grid.fav.data = &service->fav_data->locations[0];
    service->grid.fav.ppoispec_offset = offsetof(EvFavLocation, ppoi_spec);
    service->grid.fav.data_offset = offsetof(EvFavLocation, fav_station);
    service->grid.fav.key = &service->key;

    service->grid.check_timestamp = (SXMGridCheckTimeStamp_t)ev_check_timestamp;
    service->grid.replay = (SXMGridReplay_t)&ev_replay;
    service->grid.extract = (SXMGridExtract_t)&ev_extract;
    service->grid.poi_extract = (SXMGridPOIExtract_t)&ev_poi_extract;

    service->grid.stations.min_id = EV_MIN_STATION_ID;
    service->grid.stations.items = (byte*)&service->stations.items[0];
    service->grid.stations.item_size = sizeof(service->stations.items[0]);
    service->grid.stations.capacity = ARRAY_SIZE(service->stations.items);
    service->grid.stations.ids = &service->stations.ids[0];

    service->grid.rfd.qualify = (SXMGridQualify_t)&ev_qualify_metadata;

    // Now see if we need to do anything to fix up the CFile;
    // check to see if we got the right # of sectors from
    // the CFile; if so, we double-check the CRCS
    if (rc == SXM_E_OK) {

        uint schema;

        rc = sxm_cfile_check_format(service->grid.root, EV_SERVICE_NAME, &schema);
        if (rc == SXM_E_OK) {
            validationResult = sxm_cfile_validate(service->grid.root);
            if ((SXM_CFILE_INVALID != validationResult) &&
                (SXM_CFILE_NOT_INITIALIZED != validationResult) &&
                (EV_CFILE_SCHEMA_VERSION != schema)) {
                validationResult = SXM_CFILE_INVALID;
            }
        }

        if (SXM_CFILE_PARTIALY_VALID == validationResult) {

            if ((sxm_cfile_check(service->grid.root, EV_TEXT1, FALSE) == 0) ||
                (sxm_cfile_check(service->grid.root, EV_TEXT2, FALSE) == 0)) {
                rc = SXM_E_CORRUPT; // force a rebuild
            }

            // See if we can keep any data
            if ((SXM_E_OK == rc) &&
                (sxm_cfile_check(service->grid.root, EV_PPOI, FALSE) == 0)) {
                rc = sxm_cfile_clear_section(service->grid.root, EV_PPOI);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:PPOI", EV_PPOI);

                    BITSET(service->grid.sections_update, EV_PPOI);
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:PPOI", EV_PPOI);
                }
            }

            // can we keep the texts at least ?
            if ((SXM_E_OK == rc) &&
                ((sxm_cfile_check(service->grid.root, EV_BASE, FALSE) == 0) ||
                 (sxm_cfile_check(service->grid.root, EV_HEAP, FALSE) == 0))) {
                //  kill off the saved AUs
                rc = sxm_cfile_clear_section(service->grid.root, EV_BASE);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:BASE", EV_BASE);

                    rc = sxm_cfile_map_init(service->grid.root, EV_HEAP, 0);
                    if (SXM_E_OK == rc) {
                        for (i = 0; i < ARRAY_SIZE(service->grid.bptr); ++i) {
                            memset(service->grid.bptr[i], 0,
                                   sizeof(*(service->grid.bptr[i])));
                        }

                        BITSET(service->grid.sections_update, EV_BASE);
                    }
                    else {
                        ERROR_PKT("Failed to init map for CFile section[%u]:HEAP (%s)",
                                  EV_HEAP, sxm_sdk_format_result(rc));
                    }
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:BASE (%s)",
                              EV_BASE, sxm_sdk_format_result(rc));
                }
            }
        }
        else if (SXM_CFILE_FULLY_VALID == validationResult) {
            for (i = 0; i < ARRAY_SIZE(service->grid.bptr); ++i) {
                SXMGridBaseLine * const bptr = service->grid.bptr[i];
                if (sxm_grid_load_region(&service->grid, bptr, bptr->region, FALSE) == SXM_E_OK) {
                    //  convert index values back into pointers
                    for (j = 0; j < ARRAY_SIZE(bptr->safe); ++j) {
                        SXMGridSavedAU * const safe = &bptr->safe[j];
                        if (safe->pl) {
                            safe->pkt = (byte *)&service->data->heap.heap[safe->pktix];
                        }
                    }
                }
                else {
                    memset(bptr, 0, sizeof(*bptr));
                }
            }
        }
        else {
            /* Set the error here to reset the whole file below */
            rc = SXM_E_NOENT;
        }
    }

    if (rc != SXM_E_OK) {
        /* Reset the whole file */
        uint section;

        memset(service->data, 0, sizeof(*(service->data)));
        sxm_cfile_set_format(service->grid.root,
                             EV_SERVICE_NAME,
                             EV_CFILE_SCHEMA_VERSION);

        /* IMPORTANT NOTE: Sections must be added in the certain order */
        for (section = EV_SECTION_FIRST; section < EV_SECTIONS_COUNT; ++section) {
            switch (section) {
                case EV_TEXT1: {
                    rc = sxm_cfile_add_section(service->grid.root, section,
                            CSIZE(EvChargerTypes, 1 << EV_CHTYPE_CHTYPE_BITLEN));
                }
                break;

                case EV_TEXT2: {
                    rc = sxm_cfile_add_section(service->grid.root, section,
                            CSIZE(EvChargerTypes, 1 << EV_CHTYPE_CHTYPE_BITLEN));
                }
                break;

                case EV_BASE: {
                    rc = sxm_cfile_add_section(service->grid.root, section,
                            CSIZE(SXMGridBaseLine, ARRAY_SIZE(service->data->baseb.baseb)));
                }
                break;

                case EV_HEAP: {
                    rc = sxm_cfile_add_dsection(service->grid.root, section,
                            sizeof(SXMGridAU), ARRAY_SIZE(service->data->heap.heap));
                }

                break;

                case EV_PPOI: {
                    rc = sxm_cfile_add_section(service->grid.root, section,
                            CSIZE(EvFavPersData, ARRAY_SIZE(service->data->fav_loc.fav_loc)));
                }
                break;
            }

            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u] (%s)",
                          section, sxm_sdk_format_result(rc));
                break;
            }
        }

        if (SXM_E_OK == rc) {
            // initialize text sections to invalid version which will force a reload
            service->grid.root->sections[EV_TEXT1].version = EV_MAX_INVALID_TEXT;
            service->grid.root->sections[EV_TEXT2].version = EV_MAX_INVALID_TEXT;
            // setup the pointers
            service->grid.heap_sec = EV_HEAP;
            service->grid.heap = &(service->data->heap.heap[0].heap);

            for (i = 0; i < ARRAY_SIZE(service->grid.bptr); ++i) {
                service->grid.bptr[i] = &service->data->baseb.baseb[i];
            }

            // now mark all CFILE sections for update
            service->grid.sections_update = EV_UPDATE_ALL;

            if (SXM_CFILE_NOT_INITIALIZED == validationResult) {
                DEBUG_PKT("Created CFile");
            }
            else {
                WARN_PKT("Reset CFile");
            }
        }
    }

    if (SXM_E_OK != rc) {
        /* Cleanup */
        sxm_grid_uninit(SXM_2GRID(service), service->data);
    }

    LEAVE_PKT("%s", sxm_sdk_format_result(rc));
    return rc;
}

/********************************************************************//**
 * The function persists identified content as well as frees up the service.
 *
 * \param[in] service service instance
 *
 ************************************************************************/
int sxm_ev_protocol_stop(EvService *service) {
    int rc;

    ENTER_REQ("()");

    if (service) {
        rc = sxm_grid_uninit(SXM_2GRID(service), service->data);
        if (service->text_base) {
            sxe_free(service->text_base);
            service->text_base = NULL;
        }
        if (service->logo_base) {
            sxe_free(service->logo_base);
            service->logo_base = NULL;
        }
    }
    else {
        rc = SXM_E_STATE;
    }

    LEAVE_REQ("%s", sxm_sdk_format_result(rc));
    return rc;
}

/************************************************************************
 * Replays all cached data through the service parser to update current
 * collection.
 *
 * \param[in] service service instance
 *
 ************************************************************************/
static void ev_replay(EvService *service) {
    uint ix;
    BOOL bUpdated = FALSE;
    DEBUG_REQ(": reply AUs");

    if (service != NULL) {
        /* Remove any previous saved availability data */
        memset(&service->stations.items[0], 0,
            sizeof(service->stations.items[0]) * service->grid.sp);

        //  re-process any saved access units for the different regions
        for (ix = 0; ix < ARRAY_SIZE(service->grid.bptr); ++ix) {
            uint j;
            SXMBitBuff pkt;
            for (j = 0; j < ARRAY_SIZE(service->grid.bptr[ix]->safe); ++j) {
                SXMGridSavedAU * const safe = &(service->grid.bptr[ix]->safe[j]);
                if (safe->pl) {
                    sxm_bitbuff_setup(&pkt, safe->pkt, safe->pl);
                    ev_complete(service, &pkt, safe->pkt, safe->pl, safe->ts, &bUpdated);
                }
            }
        }

        if (bUpdated == TRUE) {
            sxm_grid_notify_new_data(SXM_2GRID(service), NULL);
        }
    }
    return;
}

/********************************************************************//**
 * The function checks the timestamp and invalidates expired data
 * notifying application via request callback if available and required.
 *
 * \param[in] service service instance
 * \param[in] time_now value of the NOW time in minutes
 *
 ************************************************************************/
static void ev_check_timestamp(EvService *service, const SXMSXeTime_t time_now) {
    uint i, j;
    ENTER_REQ("()");

    // prune cycle file, remove saved availability AUs that are too old
    for (i = 0; i < ARRAY_SIZE(service->grid.bptr); i++) {
        for (j = 0; j < ARRAY_SIZE(service->grid.bptr[i]->safe); j++) {
            if (service->grid.bptr[i]->safe[j].pkt) {
                if (time_now < service->grid.bptr[i]->safe[j].ts) {
                    DEBUG_PKT("Ignore this check since section's time is in future (%u < %u), i=%d, j=%d",
                        time_now, service->grid.bptr[i]->safe[j].ts, i, j);
                }
                else {
                    const int auage = (int)(time_now - service->grid.bptr[i]->safe[j].ts);
                    if (auage >= EV_MAX_AV_AGE) {
                        sxm_cfile_map_free(service->grid.root, service->grid.heap_sec,
                            service->grid.bptr[i]->safe[j].pktix, 1);
                        memset(&service->grid.bptr[i]->safe[j], 0,
                            sizeof(service->grid.bptr[i]->safe[j]));
                        BITSET(service->grid.sections_update, EV_BASE);
                    }
                }
            }
        }
    }

    LEAVE_REQ("()");
}

/***************************************************************************//**
 *
 * Extract Ev station location service object.
 *
 * Returns the next closest Ev location entry sorted by distance from location.
 *
 * \param[in] service service instance
 * \param[in] ret points to the buffer receiving the service object.
 * \param[in] res the loc index of the next closest object
 * \param[in] rec_id location's unique id
 * \param[in] hix region data storage index
 *
 * \retval SXM_E_OK if service object found
 * \retval SXM_E_NOENT if service object not found
 * \retval SXM_E_PIPE if failed to access location data within DB
 *
 ********************************************************************************/
static int ev_extract(EvService *service, SXMEVLocation *ret,
    short res, uint rec_id, int hix) {
    SXMGridBaseLine *b;
    EvRecord *rec;
    byte charge_types, charge_count, record;
    BOOL use_tfile = FALSE;
    SXMByteBuff dbrecb;
    const uint csuid = SXM_GRID_UNPACK_UID(rec_id);
    EvFavLocation *ifav;

    ENTER_EXT("");

    rec = &service->stations.items[res];
    b = service->grid.bptr[hix];

    if (csuid > b->dbentry[0]) {
        LEAVE_EXT("(NOENT)");
        return SXM_E_NOENT;
    }
    else if (b->dbentry[csuid] == SXM_DB_INVALID_ENTRY) {
        LEAVE_EXT("(NOENT)");
        return SXM_E_NOENT;
    }

    if (sxm_bytebuff_init(&dbrecb, b->base, (int)b->size, (int)b->dbentry[csuid]) == NULL) {
        LEAVE_EXT("(BUFFER PIPE)");
        return SXM_E_PIPE;
    }

    ret->id = rec_id;
    // Copy over what we can from the service record; we'll extract from the DB block next
    ret->lon = service->grid.ploc[res].p.lon;
    ret->lat = service->grid.ploc[res].p.lat;
    ret->distance = sxm_point_true_distance(service->grid.ploc[res].distance);
    sxm_bytebuff_skip(&dbrecb, sizeof(fix)/*lon*/ + sizeof(fix) /* lat */);

    ret->user_flag = SXM_LOCATION_IS_IN_COLLECTION | SXM_LOCATION_IS_IN_EXTRACTION;
    if (service->grid.fav.active &&
        ((ifav = (EvFavLocation*)sxm_grid_is_poi_from_favorite_list(&service->grid, ret->id)) != NULL))
    {
        ret->user_flag |= (ushort)(SXM_LOCATION_IS_IN_PPOIS | ifav->ppoi_spec.type_flags);
        // NOTE: Assumption that the ppoi storage should have better or the same data
        //       in comparison to the regular location. This is happening due to sync
        //       between regular locations and ppoi storages during AU processing from
        //       either set ppoi routine or broadcast data processing by *complete* function.
        DEBUG_EXT(": using ppoi dynamic data");
        rec = &ifav->fav_station;
    }

    ret->time = rec->time;
    ret->chargec = rec->chargec;
    ret->ctauver = rec->ctauver;

    // Totals are displayed using TNUM from the Charge Station Location
    // Database at first. After receiving Availability Data OTA, we'll populate
    // TNUM with the total number of plugs calculated using (NUMAVAIL + NUMINUSE +
    // NUMOFF).

    for (record = 0; record < rec->chargec; record++)
        ret->charger[record] = rec->chargers[record];

    // Grab everything else that we need from the DB / TFile
    ret->version = sxm_bytebuff_g2(&dbrecb);
    ret->amenity = (uint)sxm_bytebuff_g2(&dbrecb) << 16;
    ret->amenity |= (uint)sxm_bytebuff_g2(&dbrecb);
    ret->logo = sxm_bytebuff_g2(&dbrecb);

    // If we don't have any OTA data for the chargers, we'll populate that information using the
    // data from the TFile instead; either way, we have to increment past the data in the record

    charge_types = sxm_bytebuff_b1(&dbrecb);

    if (ret->chargec == 0) {
        use_tfile = TRUE;
        ret->chargec = charge_types;
    }

    if (use_tfile == TRUE) {
        for (record = 0; record < charge_types; ++record) {
            ret->charger[record].type = sxm_bytebuff_b1(&dbrecb);
        }
    }
    else {
        sxm_bytebuff_skip(&dbrecb, charge_types * sizeof(byte));
    }

    charge_count = sxm_bytebuff_b1(&dbrecb);

    // The database file only includes a total number of this type of charger (no available/
    // in use/offline), so mark the record as such.
    if (use_tfile == TRUE) {
        for (record = 0; record < charge_count; ++record) {
            ret->charger[record].total = sxm_bytebuff_b1(&dbrecb);
            ret->charger[record].valid = EV_VALID_TOTAL;
        }
    }
    else {
        sxm_bytebuff_skip(&dbrecb, charge_count * sizeof(byte));
    }

    sxm_grid_decode_phone(&dbrecb, &ret->phone[0], sizeof(ret->phone));
    sxm_bytebuff_string(&dbrecb, &ret->brand[0], EV_BRAND_SIZE_MAX - 1);
    sxm_bytebuff_string(&dbrecb, &ret->name[0], EV_LOC_NAME_SIZE_MAX - 1);
    sxm_bytebuff_string(&dbrecb, &ret->ldesc[0], EV_LOC_DESC_SIZE_MAX - 1);
    sxm_bytebuff_string(&dbrecb, &ret->addr[0], EV_LOC_ADDR_SIZE_MAX - 1);
    sxm_bytebuff_string(&dbrecb, &ret->city[0], EV_LOC_CITY_SIZE_MAX - 1);
    sxm_bytebuff_string(&dbrecb, &ret->state[0], EV_LOC_STATE_SIZE_MAX - 1);
    sxm_bytebuff_string(&dbrecb, &ret->zip[0], EV_LOC_ZIP_SIZE_MAX - 1);

    if (ret->brand[0] == '\0') {
        strncpy(&ret->brand[0], EV_BRAND_TYPE_UNKNOWN,
            sizeof(ret->brand) - 1);
        ret->brand[sizeof(ret->brand) - 1] = '\0';
    }

    if (sxm_bytebuff_state(&dbrecb) != SXM_BYTEBUFF_STATE_OK) {
        LEAVE_EXT("(PIPE)");
        return SXM_E_PIPE;
    }

    LEAVE_EXT("(OK)");
    return SXM_E_OK;
}

/************************************************************************
 *                                                                      *
 * sxm_ev_user_get_chargerdesc                                          *
 * ===========================                                          *
 *                                                                      *
 * Extracts and EVLocation and returns it to the caller                 *
 *                                                                      *
 * charger_type: the type of charger we'd like to retrieve text for     *
 * returns: an SXE return code indicating success or a specific error.  *
 *                                                                      *
 ************************************************************************/
int sxm_ev_user_get_chargerdesc(EvService *service, byte charger_type,
                                uint version, SXMEVChargerDesc *out) {
    const char *short_text_ptr = NULL;
    const char *long_text_ptr = NULL;
    uint max_avail_type;

    ENTER_EXT("()");
    
    LOCK(service->grid.service_mutex);
    
    // Check to see if we have OTA data for this version in the CFile text 1 or text 2
    // Otherwise, we default to the baseline in the TFile
    if (service->grid.root->sections[EV_TEXT1].version == version) {
        long_text_ptr  = service->texts1[charger_type].longName;
        short_text_ptr = service->texts1[charger_type].shortName;
        max_avail_type = service->grid.root->sections[EV_TEXT1].count;
    }
    else if (service->grid.root->sections[EV_TEXT2].version == version) {
        long_text_ptr  = service->texts2[charger_type].longName;
        short_text_ptr = service->texts2[charger_type].shortName;
        max_avail_type = service->grid.root->sections[EV_TEXT2].count;
    }
    else {
        sxm_ev_get_text_from_baseline(service, charger_type, &short_text_ptr, &long_text_ptr, NULL);
        max_avail_type = *(uint*)((void*)service->text_base);
    }

    // Make sure we know about this type
    if (charger_type >= max_avail_type) {
        strncpy(out->sdesc, "Unknown", sizeof(out->sdesc) - 1);
        strncpy(out->ldesc, "Unknown", sizeof(out->ldesc) - 1);
    }
    else {
        if (short_text_ptr) {
            strncpy(out->sdesc, short_text_ptr, sizeof(out->sdesc) - 1);
        }
        else {
            out->sdesc[0] = '\0';
        }
        if (long_text_ptr) {
            strncpy(out->ldesc, long_text_ptr, sizeof(out->ldesc) - 1);
        }
        else {
            out->ldesc[0] = '\0';
        }
    }
    out->sdesc[sizeof(out->sdesc) - 1] = '\0';
    out->ldesc[sizeof(out->ldesc) - 1] = '\0';

    UNLOCK(service->grid.service_mutex);
    LEAVE_EXT("%s", sxm_sdk_format_result(SXM_E_OK));

    return SXM_E_OK;
}

/************************************************************************
 *                                                                      *
 * ev_user_get_chargerdesc                                              *
 * ===========================                                          *
 *                                                                      *
 * Extracts charger descriptions from one required c-file section       *
 *                                                                      *
 ************************************************************************/
static void ev_user_get_chargerdesc(EvService *service, SXMEVChargerDescFull **out,
                                    size_t size, size_t *count, EvCFileSections sec,
                                   const EvChargerTypes *types) {
    const ushort ver = service->grid.root->sections[sec].version;
    if (ver != EV_MAX_INVALID_TEXT) {
        ushort idx;
        for (idx = 0; idx < service->grid.root->sections[sec].count; ++idx) {
            const EvChargerTypes *chtype = &types[idx];
            if ((chtype->shortName[0] != '\0') || (chtype->longName[0] != '\0')) {
                if ((*out) && ((*count) < size)) {
                    (*out)->type = (byte)idx;
                    (*out)->version = ver;
                    strncpy((*out)->desc.sdesc, chtype->shortName, sizeof((*out)->desc.sdesc) - 1);
                    strncpy((*out)->desc.ldesc, chtype->longName, sizeof((*out)->desc.ldesc) - 1);
                    ++(*out);
                }
                ++(*count);
            }
        }
    }
}

/*********************************************************************//**
 * Retrieves the charger descriptions which are known by the service.        
 *             
 * \param[in] service  service instance
 * \param[in,out] out  preallocated array of the structure to keep result in case 
 *                     of success, can be \p NULL if called wishes to learn how many
 *                     items the array shall be to accommodate all descriptions.
 * \param[in] size     size of the \p out in elements, ignored if \p out is \p NULL;
 * \param[out] count   obligatory argument to provide caller how many items
 *                     the service contains to populate, this number can be bigger
 *                     then \p size. If \p out is not enough to accommodate all
 *                     descriptions the \p count still will have number of known
 *                     items, but the \p out will be utilized by not more than
 *                     \p size elements.                                       
 *               
 * \retval  SXM_E_OK Success
 *
 ************************************************************************/
int sxm_ev_user_get_chargerdesc_list(EvService *service, SXMEVChargerDescFull *out,
                                     size_t size, size_t *count)
{
    uint idx;

    LOCK(service->grid.service_mutex);
    ENTER_EXT("()");    

    /* Initialize the value */
    *count = 0;

    /* Read out for the first version */
    ev_user_get_chargerdesc(service, &out, size, count, EV_TEXT1, service->texts1);

    /* Read out for the second version */
    ev_user_get_chargerdesc(service, &out, size, count, EV_TEXT2, service->texts2);

    /* Read out from the baseline */
    for (idx = 0; idx < *(uint*)((void*)service->text_base); ++idx) {
        const char *sname;
        const char *lname;
        byte ver = 0;
        sxm_ev_get_text_from_baseline(service, idx, &sname, &lname, &ver);
        if ((sname[0] != '\0') || (lname[0] != '\0')) {
            if (out && ((*count) < size)) {
                out->type = (byte)idx;
                out->version = ver;
                strncpy(out->desc.sdesc, sname, sizeof(out->desc.sdesc) - 1);
                strncpy(out->desc.ldesc, lname, sizeof(out->desc.ldesc) - 1);
                ++out;
            }
            ++(*count);
        }
    }
    
    UNLOCK(service->grid.service_mutex);
    LEAVE_EXT("(%s)", sxm_sdk_format_result(SXM_E_OK));
    return SXM_E_OK;
}

/************************************************************************
 *                                                                      *
 * sxm_ev_user_get_logo                                                 *
 * ====================                                                 *
 *                                                                      *
 * Extracts an EV Logo and returns it to the caller; the logo_id and    *
 * logo_type are verified one level up; we assume they are valid if     *
 * this function has been called.                                       *
 *                                                                      *
 * logo_id: the id of the logo we'd like to retrieve                    *
 * type: the type (S/M/L) of the logo we'd like to retrieve             *
 * returns: an SXE return code indicating success or a specific error.  *
 *                                                                      *
 ************************************************************************/
int sxm_ev_user_get_logo(EvService *service, ushort logo_id,
                         EvLogoType logo_type, SXMEVLogo *out) {
    int rc = SXM_E_NOENT;

    ENTER_EXT("(logo_id: %d, logo_type: %d)", (int)logo_id, (int)logo_type);
    // Do we have requested logo?
    if (ISBITSET(service->logo_base[logo_id].mask, logo_type)) {
        // Try to load it, then
        const int logo_ver = service->logo_base[logo_id].version[logo_type];
        rc = ev_load(service, out, logo_id, logo_type, logo_ver);
        if (rc != SXM_E_OK) {
            DEBUG_EXT("Failed to load particular image, try to load default");
        }
    }

    // If the file is failed to be loaded try to provided default (0) image
    if ((rc != SXM_E_OK) && (logo_id != EV_LOGO_DEFAULT_ID)) {
        const int logo_ver = service->logo_base[EV_LOGO_DEFAULT_ID].version[logo_type];
        rc = ev_load(service, out, EV_LOGO_DEFAULT_ID, logo_type, logo_ver);
        if (rc != SXM_E_OK) {
            ERROR_EXT("Failed to load default image");
        }
    }

    if (rc != SXM_E_OK) {
        memset(out, 0, sizeof(*out));
    }

    LEAVE_EXT("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 * Helper function to perform Ev location id comparison over
 * EvFavLocation.
 *
 * \param[in] p1 the first object to compare
 * \param[in] p2 the second object to compare
 * \return returns the difference between p1 and p2. Value can be positive or
 *                 negative.
 *
 ******************************************************************************/
static int ev_index_compare_callback(const EvFavLocation *p1,
                                     const EvFavLocation *p2)
{
    return (int)(p1->ppoi_spec.ppoi_id - p2->ppoi_spec.ppoi_id);
}

/***************************************************************************//**
 * Helper function to perform ev location region comparison over
 * EvFavLocation.
 *
 * \param[in] p1 the first object to compare
 * \param[in] p2 the second object to compare
 * \return returns the difference between p1 and p2. Value can be positive or
 *                 negative.
 *
 ******************************************************************************/
static int ev_locations_region_compare_callback(const EvFavLocation *p1,
                                                const EvFavLocation *p2)
{
    return (SXM_GRID_UNPACK_REGION(p1->ppoi_spec.ppoi_id) -
            SXM_GRID_UNPACK_REGION(p2->ppoi_spec.ppoi_id));
}

/***************************************************************************//**
 * This function reads the Ev location information for Ev with id
 * from the Ev service database.
 *
 * \param[in]  service     service instance
 * \param[out] ev_loc      a pointer to an SXM Ev Location that will be
 *                         filled up with Ev data, see \ref SXMEVLocation
 * \param[in]  base        the information collection for a single grid square,
 *                         see \ref SXMGridBaseLine
 * \param[in]  id          Ev id identical to ID field in the baseline
 *
 * \retval SXM_E_OK    data has been extracted
 * \retval SXM_E_NOENT no entry found for the provided Ev id.
 * \retval SXM_E_INVAL found entry is out of expected POI MBR
 * \retval SXM_E_PIPE  failed to load station data from the t-file
 *
 ******************************************************************************/
static int ev_read_location_info(EvService *service, SXMEVLocation *ev_loc,
                                 SXMGridBaseLine *base, ushort id)
{
    int rc = SXM_E_NOENT;

    memset(ev_loc, 0, sizeof(*ev_loc));

    DEBUG_EXT(": extracting  station info for id = 0x%X", id);
    if ((uint)id <= base->dbentry[0]) {
        if (base->dbentry[id] != SXM_DB_INVALID_ENTRY) {
            SXMByteBuff dbrecb;

            if (sxm_bytebuff_init(&dbrecb, base->base, (int)base->size, (int)base->dbentry[id]) == NULL) {
                rc = SXM_E_PIPE;
            }
            else {
                byte i, charge_count;
#if SXM_USE_FIX
                ev_loc->lon = (fix)sxm_bytebuff_g4(&dbrecb);
                ev_loc->lat = (fix)sxm_bytebuff_g4(&dbrecb);
#else
                ev_loc->lon = fix2float((fix)sxm_bytebuff_g4(&dbrecb));
                ev_loc->lat = fix2float((fix)sxm_bytebuff_g4(&dbrecb));
#endif
                ev_loc->version = sxm_bytebuff_g2(&dbrecb);
                ev_loc->amenity = (uint)sxm_bytebuff_g2(&dbrecb) << 16;
                ev_loc->amenity |= (uint)sxm_bytebuff_g2(&dbrecb);
                ev_loc->logo    = sxm_bytebuff_g2(&dbrecb);

                ev_loc->chargec = sxm_bytebuff_b1(&dbrecb);
                for (i = 0; i < ev_loc->chargec; ++i) {
                    ev_loc->charger[i].type = sxm_bytebuff_b1(&dbrecb);
                }

                charge_count = sxm_bytebuff_b1(&dbrecb);
                for (i = 0; i < charge_count; ++i) {
                    ev_loc->charger[i].total = sxm_bytebuff_b1(&dbrecb);
                    ev_loc->charger[i].valid = EV_VALID_TOTAL;
                }

                sxm_grid_decode_phone(&dbrecb, &ev_loc->phone[0], sizeof(ev_loc->phone));
                sxm_bytebuff_string(&dbrecb, &ev_loc->brand[0], EV_BRAND_SIZE_MAX - 1);
                sxm_bytebuff_string(&dbrecb, &ev_loc->name[0], EV_LOC_NAME_SIZE_MAX - 1);
                sxm_bytebuff_string(&dbrecb, &ev_loc->ldesc[0], EV_LOC_DESC_SIZE_MAX - 1);
                sxm_bytebuff_string(&dbrecb, &ev_loc->addr[0], EV_LOC_ADDR_SIZE_MAX - 1);
                sxm_bytebuff_string(&dbrecb, &ev_loc->city[0], EV_LOC_CITY_SIZE_MAX - 1);
                sxm_bytebuff_string(&dbrecb, &ev_loc->state[0], EV_LOC_STATE_SIZE_MAX - 1);
                sxm_bytebuff_string(&dbrecb, &ev_loc->zip[0], EV_LOC_ZIP_SIZE_MAX - 1);

                rc = (sxm_bytebuff_state(&dbrecb) == SXM_BYTEBUFF_STATE_OK) ? SXM_E_OK : SXM_E_PIPE;
            }
        }
        else {
            rc = SXM_E_INVAL;
        }
    }
    return rc;
}

/***************************************************************************//**
 * This function extracts an individual Ev location with the POI filter
 * settings and from expected POI extracted MBR
 *
 * \param[in] service service instance
 * \param[out] ret a pointer to an SXM Ev Location that will be
 *                   filled up with Ev data, see \ref SXMEVLocation
 * \param[in] id unique location id
 * \param[in] flags collection of POI flags
 * \param[in] rec dynamic data if exists, NULL if there is no data for the location
 *
 * \retval SXM_E_OK    if data has been extracted
 * \retval SXM_E_NOENT if no entry found
 * \retval SXM_E_INVAL if found entry is out of expected POI MBR
 *
 ******************************************************************************/
static int ev_poi_extract(EvService *service, SXMEVLocation *ret,
                          uint id, ushort flags, const EvRecord *rec)
{
    int rc;

    ENTER_EXT("(ret=%p, id=%08x, flags=%04x, rec=%p", ret, id, flags, rec);

    memset(ret, 0, sizeof(*ret));

    rc = ev_read_location_info(service, ret, service->grid.PoiExtract.p_grid_base,
                               SXM_GRID_UNPACK_UID(id));
    if (rc == SXM_E_OK) {
        ret->id = id;
        ret->user_flag = flags;
        /* no distance even if available */
#if SXM_USE_FIX
        ret->distance = sxm_fix_int(-1);
#else
        ret->distance = -1;
#endif

        if (rec) {
            // time and ctauver
            ret->time = rec->time;
            ret->ctauver = rec->ctauver;

            // override database info if we have OTA availability
            if (rec->chargec) {
                byte i;
                for  (i = 0; i < rec->chargec; i++) {
                    ret->charger[i].type = rec->chargers[i].type;
                    ret->charger[i].valid = EV_VALID_FULL_MASK;
                    ret->charger[i].available = rec->chargers[i].available;
                    ret->charger[i].inuse = rec->chargers[i].inuse;
                    ret->charger[i].offline = rec->chargers[i].offline;
                    ret->charger[i].total = (ushort)(rec->chargers[i].available +
                        rec->chargers[i].inuse + rec->chargers[i].offline);
                }
                ret->chargec = rec->chargec;
            }
        }
    }
    else {
        DEBUG_EXT(": failed to load uid %u", SXM_GRID_UNPACK_UID(id));
    }

    LEAVE_EXT("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*******************************************************************************
* This is the Service Message handler.
* This function runs once the message has come to via the service's monitor
* queue. Possible messages include:
*
* #EV_RFD_DONE - this indicates an RFD collection has taken place and all
* related data have been released.
*
* \param[in] msgType message type
* \param[in] msgSize message size
* \param[in] pData   Pointer to message data.
*
********************************************************************************/
void sxm_ev_msg_hander(uint msgType, uint msgSize, void *pData) {
    EvService *service = *((EvService **)pData);

    UNUSED_VAR(msgSize);

    if (msgType == EV_RFD_DONE) {
        /* Move back to idle state */
        service->grid.rfd.state = SXM_GRID_RFD_STATE_IDLE;
    }
    else {
        DEBUG_API("Unknown message %u", msgType);
    }
}
