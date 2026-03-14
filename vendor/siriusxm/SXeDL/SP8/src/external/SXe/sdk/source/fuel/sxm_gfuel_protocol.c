/************************************************************************
 *                                                                      *
 *            SXM_GFUEL_PROTOCOL.C                                      *
 *            ====================                                      *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *      Implementation of the bitstream decoder for Fuel/CanFuel prices *
 *                                                                      *
 ************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_gfuel_protocol.c
 * \author Leslie French, Phillip Arnao
 * \date 8/20/2013
 *
 * Implementation of the bitstream decoder for Fuel/CanFuel prices
 *
 ******************************************************************************/

#include <stddef.h>
#include "sxm_gfuel_internal.h"

/************************************************************************
 *                                                                      *
 *            Private prototypes                                        *
 *            ======================                                    *
 *                                                                      *
 ************************************************************************/

static int gfuel_read_station_info(FuelService *service, SXMFuelStation *fuel_st,
                                   SXMGridBaseLine *base, ushort puid);

static void gfuel_read_prices_info(FuelService *service, SXMFuelStation *fuel_st,
                                   const FuelRecord *rec);

static int gfuel_index_compare_callback(const FuelFavLocation *p1,
                                        const FuelFavLocation *p2);

static int gfuel_locations_region_compare_callback(const FuelFavLocation *p1,
                                                   const FuelFavLocation *p2);

static void gfuel_check_timestamp(FuelService *service, const SXMSXeTime_t time_now);

static void gfuel_data_exp_callback(FuelService *service);

static void gfuel_replay(FuelService *service);

static int gfuel_extract(FuelService *service, SXMFuelStation *pStation,
                         short res, uint rec_id, int hix);

static int gfuel_poi_extract(FuelService *service, SXMFuelStation *ret,
                             uint id, ushort flags, const FuelRecord *rec);

static void gfuel_find_exp_data(FuelService * service, const SXMSXeTime_t time_now);

static byte gfuel_find_fav_exp_data(FuelService *service, const SXMSXeTime_t time_now);

/************************************************************************
 *                                                                      *
 *            Carousel Handlers                                         *
 *            =================                                         *
 *                                                                      *
 ************************************************************************/
/***************************************************************************//**
 *
 * Processes the Fuel Price Carousel.
 *
 * Parses Fuel Price AU packets for each region being monitored, and updates
 * the price data in the service objects.
 *
 * \param[in] service service instance
 * \param[in] pkt SXMBitBuff pointer
 * \param[in] fp SXMPacket (AU) pointer
 * \param[in] ts SXMPacket (AU) time stamp
 * \param[in] pUpdated optional. If not provided (i.e. \p NULL) the notification
 *                     will be sent via corresponding callbacks if any piece of
 *                     data has been changed. If provided - the notification shall
 *                     be issued by the caller depending on the value of \p pUpdated
 *                     returned by the function. I.e. *pUpdated == TRUE the data
 *                     has been updated and the notification shall be called by
 *                     the caller;  *pUpdated == FALSE means no notification needed
 *                     since no updates detected.
 *
 * \note  Notifies application via callback when station gets new price data.
 *
 ********************************************************************************/
static void gfuel_prices(FuelService *service, SXMBitBuff *pkt, SXMPacket *fp,
                         SXMSXeTime_t ts, BOOL *pUpdated)
{
    ushort txtver;
    ushort region;
    uint ctsize, autot, aucnt, fssize;
    byte ftype[64];
    ushort min[64];
    byte fpscale[64];
    byte rng[64];
    int i = 0, j;
    uint fsuid = 0;
    int hix;
    int rc = SXM_E_OK;
    FuelRecord *pih = NULL;
    FuelFavLocation *ifav = NULL;

    NEXT_TO(ushort, txtver, 8);
    NEXT_TO(ushort, region, 11);

    if (0 != pkt->err) {
        ERROR_PKT("Failed to read TXTVER or FSREGION");
        return;
    }

    DEBUG_PKT("FSREGION: %u, TXTVER: %u", region, txtver);

    LOCK(service->grid.service_mutex);

    /* Stop here if neither regular nor favorite points exists */
    if ((service->grid.sp == 0) && (service->fav_data->count == 0))
    {
        DEBUG_PKT("No low-level processing since no one is interested in it");
        UNLOCK(service->grid.service_mutex);
        return;
    }

    /* Text version must match, otherwise ignore AU */
    if (txtver != service->texts->version) {
        DEBUG_PKT("TXTVER mismatch (%u not %u)",
                  txtver, service->texts->version);
        UNLOCK(service->grid.service_mutex);
        return;
    }

    /* If the region of this AU is not one of the regions
       we're collecting, ignore it */
    hix = sxm_grid_baseix(&service->grid, region);
    if ((hix == SXM_GRID_REGION_INVAL_IDX) &&
        (0 == sxm_grid_is_favorite_region(&service->grid, region))) {
            DEBUG_PKT("Ignore AUs since it doesn't belong"
                      " to neither GRID nor PPOI (FSREGION: %u)", region);
            UNLOCK(service->grid.service_mutex);
            return;
    }

    /* One or more AUs for this region if 'ctsize' is present */
    if (FLAG()) {
        NEXT(ctsize, 4) + 1;
        NEXT(autot, ctsize) + 1;
        NEXT(aucnt, ctsize);
    }
    else {
        autot = 1;
        aucnt = 0;  // only one AU for this region
    }
    NEXT(fssize, 4);

    if (0 != pkt->err) {
        ERROR_PKT("Fuel Price AU Header reading failed "
            "(FSREGION: %u, TXTVER: %u)", region, txtver);
        UNLOCK(service->grid.service_mutex);
        return;
    }
    if (fssize > FUEL_MAX_FFSIZE) {
        ERROR_PKT("Fuel Price AU Header provides unsupported fssize"
            "(FSREGION: %u, FFSIZE: %u)", region, fssize);
        UNLOCK(service->grid.service_mutex);
        return;
    }

    if (hix != SXM_GRID_REGION_INVAL_IDX) {
        /* Cache the AU in the CFile (if room) and if it passes CRC check */
        rc = sxm_grid_aucheck(&service->grid, (uint)hix, fp, aucnt);
        if ((rc == SXM_E_OK) || (rc == SXM_E_NOENT)) {
            /* Either all content or timestamp only has been updated */
            BITSET(service->grid.sections_update, FUEL_BASE);
            if (rc == SXM_E_OK) {
                BITSET(service->grid.sections_update, FUEL_HEAP);
            }
        }
        if (rc == SXM_E_INVAL) {
            /* Nothing to process further */
            DEBUG_PKT("AU check failed (no further processing required)");
            UNLOCK(service->grid.service_mutex);
            return;
        }

        /* Set the total value */
        if (service->price_au[hix].tot_au != SXM_GRID_COMPLETE_AU_MASK(autot)) {
            memset(&service->price_au[hix], 0, sizeof(SXMGridDataAU));
            service->price_au[hix].tot_au = SXM_GRID_COMPLETE_AU_MASK(autot);
        }

        if (aucnt < SXM_GRID_AUS_PER_REGION) {
            BITSET(service->price_au[hix].au_cnt, aucnt);
        }
    }
    else if (sxm_crc32_check(fp->packet, fp->pl, &fp->crc) == 0) {
        WARN_PKT("CRC check failed. AU CRC: 0x%X", fp->crc);
        UNLOCK(service->grid.service_mutex);
        return;
    }

    if (rc == SXM_E_OK) {
        /* Parse info for all fuel types,
           whether they are supported or not */
        i = 0;
        do {
            NEXT_TO(byte, ftype[i], 6);
            NEXT_TO(byte, fpscale[i], 2);
            NEXT_TO(ushort, min[i], 12);
            NEXT_TO(byte, rng[i], 4);
            rng[i] = (byte)(rng[i] + 2);

            if  (ftype[i] >= SXM_FUEL_MAX_TYPE) {
                WARN_PKT("Unexpected fuel type %u "
                    "(AU %u/%u, FSREGION: %u, TXTVER: %u)",
                    ftype[i], aucnt, autot, region, txtver);
            }
            ++i;
        }
        while (FLAG());

        if (0 != pkt->err) {
            ERROR_PKT("Failed to read Fuel Price AU Header "
                      "(AU %u/%u, FSREGION: %u, TXTVER: %u)",
                      aucnt, autot, region, txtver);
            rc = SXM_E_ERROR;
        }

        while (pkt->b <= pkt->e) {
            uint delta = 0;
            uint code;
            FuelRecord *rec = NULL;
            SXMSXeTime_t older_price_age = 0U;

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
                NEXT(fsuid, fssize);

            if (0 != pkt->err) {
                /* This section means that we try to read the data out of the
                 * but the buffer has only padding bits
                 */
                DEBUG_PKT("FSUID reading failed due to lack of data"
                    "(AU %u/%u, FSREGION: %u, TXTVER: %u)",
                    aucnt, autot, region, txtver);
                rc = SXM_E_OK;
                break;
            }

            fsuid += delta;
            code = SXM_GRID_ID_PACK(region, fsuid);

            /* find the heap record for this station,
               if it is in the scan list */
            if (hix != SXM_GRID_REGION_INVAL_IDX) {
                pih = (FuelRecord*)sxm_grid_get_poi_data(&service->grid, code, hix);
                if (NULL != pih) {
                    rec = &service->staged; /* staged record */
                    *rec = *pih;            /* copy current record contents */
                }
            }
            ifav = (FuelFavLocation*)sxm_grid_is_poi_from_favorite_list(&service->grid, code);
            if ((NULL != ifav) && (NULL ==rec)) {
                rec = &service->staged;
                *rec = ifav->fav_station;
            }

            /* Still need to parse out the prices,
               even if we are ignoring the station */

            //1. check age for all types of prices if they have been saved before
            if ((rec) && (rec->au_ts != 0)) {
                for (j = 0; j < SXM_FUEL_MAX_TYPE; j++) {
                    SXMSXeTime_t new_age;

                    uint temp = rec->prices[j];
                    SXMSXeTime_t prev_age = (temp >> 24) & 0xf;
                    SXMSXeTime_t prev_ts = rec->au_ts;

                    new_age = (ts - prev_ts)/ MINUTES_IN_DAY + prev_age;
                    // we will save new value of price age. It should not be more than 4 bits
                    if (new_age > SXM_FUEL_OUT) {
                        new_age = SXM_FUEL_OUT;
                    }
                    temp |= (new_age << 24);
                    rec->prices[j] = temp;
                }
            }

            //2. get new value of prices
            for (j = 0; j < i; ++j) {
                if (FLAG()) {
                    uint age, price, outmask;
                    SXMSXeTime_t time_exp;
                    SXMSXeTime_t curr_time = sxm_sxe_time_now();

                    /* all bits set means 'out of fuel' */
                    outmask = (1U << rng[j]) - 1;

                    NEXT(age, 2);
                    NEXT(price, rng[j]);

                    // time expiration for current type of price 
                    time_exp = ts - age * MINUTES_IN_DAY + FUEL_MAX_MINUTES;

                    if (time_exp > curr_time) {
                        /*
                        * populate fuel price in station record if it is for a supported fuel type
                        * and if the station is in the area of interest - MBR
                        */
                        if (rec && (ftype[j] < SXM_FUEL_MAX_TYPE)) {
                            uint temp;
                            // save AU timestamp for current station
                            rec->au_ts = ts;

                            // set the price 'known' flag
                            temp = BIT(31);

                            temp |= ((uint)fpscale[j] << 28);
                            // if out of fuel
                            if (price == outmask) {
                                temp |= ((uint)SXM_FUEL_OUT << 24);
                            }
                            else {
                                temp |= (age << 24) | (price + min[j]);
                            }

                            // if the price info has changed, update it
                            if (temp != rec->prices[ftype[j]])
                            {
                                rec->prices[ftype[j]] = temp;
                            }
                        }
                        older_price_age = (older_price_age == 0) ? time_exp : MIN(older_price_age, time_exp);
                    }
                }
            }

            if (NULL != rec) {
                if ((NULL != pih) && (memcmp(rec, pih, sizeof(FuelRecord)) != 0)) {
                    /* if record has changed, update it and set the dirty flag */
                    *pih = *rec;  /* copy changed record */
                    service->grid.stations.dirty_flag = TRUE;
                    service->price_exp_ts = (service->price_exp_ts == 0) ?
                             older_price_age : MIN(service->price_exp_ts, older_price_age);
                }
                if ((NULL != ifav) &&
                    (memcmp(rec, &ifav->fav_station, sizeof(ifav->fav_station)) != 0)) {
                    /* if record has changed, update it and set the dirty flag */
                    ifav->fav_station = *rec;
                    service->grid.fav.dirty_flag = TRUE;
                    service->grid.fav.user_flags |= ifav->ppoi_spec.type_flags;
                    BITSET(service->grid.sections_update, FUEL_PPOI);
                    service->price_fav_exp_ts = (service->price_fav_exp_ts == 0) ?
                        older_price_age : MIN(service->price_fav_exp_ts, older_price_age);
                }
            }

            if (0 != pkt->err) {
                ERROR_PKT("Failed to read Fuel Price AU Payload "
                    "(AU %u/%u, FSREGION: %u, TXTVER: %u, FSUID: %u)",
                    aucnt, autot, region, txtver, fsuid);
                rc = SXM_E_ERROR;
                break;
            }
        }
    }

    /* Set au_flag to TRUE when we processed all the AUs for the region */
    if (hix != SXM_GRID_REGION_INVAL_IDX)
    {
        if (service->price_au[hix].au_cnt == service->price_au[hix].tot_au)
        {
            service->grid.stations.au_flag = TRUE;
        }
    }

    UNLOCK(service->grid.service_mutex);

    sxm_grid_notify_new_data(&service->grid, pUpdated);

    if (SXM_E_OK == rc) {
        EVENT_PKT("PROCESSED FUEL PRICE "
                  "(AU %u/%u, FSREGION: %u, TXTVER: %u)",
                  aucnt, autot, region, txtver);
    }
    else {
        ERROR_PKT("FUEL PRICE  processing failed "
                  "(AU %u/%u, FSREGION: %u, TXTVER: %u)",
                  aucnt, autot, region, txtver);
    }

    LEAVE_PKT("");
    return;
}

/***************************************************************************//**
 *
 * Processes the Fuel Text Carousel.
 *
 * Parses Fuel Text AU packets and updates the service texts in the cycle file.
 *
 * \param[in] service service instance
 * \param[in] pkt SXMBitBuff pointer
 *
 * \return void
 *
 * \note R/W lock is used to synchronize reading and writing the texts
 *
 ********************************************************************************/
static void gfuel_text(FuelService *service, SXMBitBuff *pkt) {
    ushort txtver;
    uint lang;
    uint langIdx = 0U;
    SXMByteBuff textb;

    NEXT_TO(ushort, txtver, 8);
    if (0 != pkt->err) {
        ERROR_PKT("Failed to read TXTVER");
        return;
    }

    DEBUG_PKT("TXTVER: %u",txtver);

    if (txtver == service->texts->version) {
        DEBUG_PKT("Ignored already saved TEXT version %u", txtver);
        return;
    }

    sxm_bytebuff_init(&textb, (byte*)&service->texts->text[0],
        sizeof(service->texts->text), 0);
    SKIP(6);

    LOCK(service->rw);

    /* Clean-up the text storage */
    memset(service->texts->ix, (byte)(FUEL_TYPE_INVAL_OFFSET & 0xFF), sizeof(service->texts->ix));
    /* Read-out new types */
    while (((NEXT(lang, 3)) != 7) && (pkt->err == 0) && ((uint)(pkt->e - pkt->b) > 1)) {

        uint count;
        NEXT_TO_ADD(uint, count, 6, 1);
        while (count-- > 0) {
            char text[FUEL_TYPE_TEXT_MAX];
            uint type;
            NEXT(type, 6);
            BAUDOT(text, BAUDOT_MODE_START_WITH_LETTERS, FUEL_TYPE_TEXT_MAX, sizeof(text));

            /* Supported fuel types and languages only */
            if ((type < ARRAY_SIZE(service->texts->ix[0])) &&
                (lang < ARRAY_SIZE(service->texts->ix))) {
                    service->texts->ix[lang][type] = (ushort)sxm_bytebuff_tell(&textb);
                    sxm_bytebuff_pstring(&textb, &text[0]);
            }
            else {
                WARN_PKT("Unsupported fuel type (%u) or language (%u)", type, lang);
            }
        }

        if (0 != pkt->err) {
            ERROR_PKT("Failed to read Text Entries "
                      "for Language Group[%u] (err: %u, lang: %u)",
                      langIdx, pkt->err, lang);
        }

        ++langIdx;
    }

    if (0 != pkt->err) {
        ERROR_PKT("TEXT (version: %u) read error (err: %u, lang: %u)",
                  txtver, pkt->err, lang);
    }
    else if (7 != lang) {
        ERROR_PKT("TEXT (version: %u) processing failed. "
                  "Unexpected end of data (err: %u, lang: %u, remaining size: %u)",
                  txtver, pkt->err, lang, (uint)(pkt->e - pkt->b));
    }
    else {
        uint typeIdx;
        DEBUG_PKT("Updating TEXT version %u -> %u", service->texts->version, txtver);
        /* Need to patch all existing languages' tables by English variation
         * if some of translations are absent.
         */
        for (langIdx = FUEL_TYPE_LANG_ENGLISH + 1;
             langIdx < ARRAY_SIZE(service->texts->ix); ++langIdx)
        {
            ushort *typeItr = &(service->texts->ix[langIdx][0]); 
            for (typeIdx = 0U; typeIdx < ARRAY_SIZE(service->texts->ix[langIdx]); ++typeIdx) {
                if (*typeItr == FUEL_TYPE_INVAL_OFFSET) {
                    *typeItr = service->texts->ix[FUEL_TYPE_LANG_ENGLISH][typeIdx];
                }
            }
        }

        /* new version */
        service->texts->version = txtver;

        BITSET(service->grid.sections_update, FUEL_TEXT);

        /* Remove any pricing data using the old text version */
        memset(&service->stations.items[0], 0,
            sizeof(service->stations.items[0]) * service->grid.sp);

        /* set the 'dirty' flag to force notification */
        service->grid.stations.dirty_flag = TRUE;

        EVENT_PKT("PROCESSED TEXT (version: %u)", txtver);
    }

    /* release R/W mutex */
    UNLOCK(service->rw);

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
static int gfuel_qualify_metadata(FuelService *service,
                                  const SXMRfdMetadata *rfd,
                                  uint *old_version, uint *upd_version)
{
    int rc;

    // check to see if we support this update file by looking at the prefix/size
    if ((rfd->name[0] != FUEL_UPDATE_FNAME_PREFIX) ||
        (strlen(rfd->name) != FUEL_UPDATE_FNAME_SIZE)) {
        ERROR_PKT("Invalid update filename %s.", rfd->name);
        rc = SXM_E_INVAL;
    }
    else {
        // For FUEL, the updates come in the form Uxxyy; we can do some
        // simple arithmetic to get the old & new versions from the name.
        *old_version = (uint)atoi(rfd->name + 1);
        *upd_version = *old_version % 100;
        *old_version = *old_version / 100;
        rc = SXM_E_OK;
    }

    return rc;
}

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
static void gfuel_complete(FuelService *service, SXMBitBuff *pkt,
                           const void *packet, uint pl, SXMSXeTime_t ts,
                           BOOL *pUpdated)
{
    SXMPacket fp;
    uint pvn;
    FuelCarouselIDs cid;

    ENTER_PKT("service: %p, pkt: %p, packet: %p, pl: %u, ts: %u",
              service, pkt, packet, pl, ts);

    DEBUG_PKT("========== %s AU PROCESSING ==========", DEBUG_TAG);

    //  if it's the wrong PVN we can stop now
    NEXT(pvn, 4);
    if (pvn != 1) {
        WARN_PKT("Unsupported PVN: %u != 1", pvn);
        LEAVE_PKT("");
        return;
    }
    LOCK(service->grid.service_mutex);
    NEXT_TO(FuelCarouselIDs, cid, 3);

    // don't check CRC on prices until we know we need it

    fp.packet = (byte*)packet;
    fp.pl = pl;
    switch (cid) {
        case FUEL_CARID_PRICE: {
            //  only collect if we are ready for it.
            if ((service->grid.state == SXM_GRID_STATE_ALL) ||
                ((service->grid.state == SXM_GRID_STATE_READY) && (0 != service->fav_data->count))) {
                    gfuel_prices(service, pkt, &fp, ts, pUpdated);
            }
        }
        break;
        case FUEL_CARID_RFD_METADATA: {
            sxm_grid_rfd_handle_metadata(&service->grid, 
                service->rfd_options.nslots, pkt, &fp);
        }
        break;

        case FUEL_CARID_RFD_DATA: {
            sxm_grid_lli_rfd_add(&service->grid, packet, (int)pl);
        }
        break;

        case FUEL_CARID_TEXT: {
            if (sxm_crc32_check(packet, pl, &fp.crc) == 0) {
                WARN_PKT("CRC check failed. AU CRC: 0x%X, CARID: %d", fp.crc, cid);
                break;
            }
            gfuel_text(service, pkt);
        }
        break;
        default: {
            ERROR_PKT("Unsupported Carousel: %d", cid);
        }
        break;
    }
    UNLOCK(service->grid.service_mutex);
    LEAVE_PKT("");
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
static void gfuel_complete_au(byte *buff, int pl, ptr dsuser) {
    SXMBitBuff pkt;
    FuelService *service = (FuelService*)dsuser;

#ifdef SXM_DEBUG_PKT_METRICS
    // Update statistics
    (*service->aux.packets)++;
    (*service->aux.bytes) += (uint)pl;
#endif

    sxm_bitbuff_setup(&pkt, buff, (uint)(pl - CRC_BYTELEN));
    gfuel_complete(service, &pkt, buff, (uint)pl, sxm_sxe_time_now(), NULL);

    return;
}

/********************************************************************//**
 * The function initializes the necessary service information.
 *
 * \param[in] service service instance
 *
 ************************************************************************/
int sxm_gfuel_protocol_start(FuelService *service) {
    uint i, j;
    int rc;
    SXMCFileValidationResult validationResult = SXM_CFILE_INVALID;

    ENTER_PKT("service: %p", service);

    /* Initialize the grid part */
    rc = sxm_grid_init(&service->grid,
                       (void**)&service->data,
                       sizeof(FuelSave));
    if (rc != SXM_E_OK) {
        if (rc == SXM_E_NOENT) {
            /* Check if the file is invalid or just created */
            validationResult = sxm_cfile_validate(&service->data->g);
        }
        else {
            ERROR_PKT("Grid init failed (%s)", sxm_sdk_format_result(rc));
            LEAVE_PKT("%s", sxm_sdk_format_result(rc));
            return rc;
        }
    }

    service->grid.root = &service->data->g;
    service->grid.heap_sec = FUEL_HEAP;
    service->grid.heap = &(service->data->heap.heap[0].heap);
    for (i = 0; i < ARRAY_SIZE(service->grid.bptr); ++i) {
        service->grid.bptr[i] = &service->data->baseb.baseb[i];
    }
    service->texts = &service->data->texts.texts[0];
    service->fav_data = &service->data->fav_loc.fav_loc[0];

    service->grid.fav.count = &service->fav_data->count;
    service->grid.fav.capacity = ARRAY_SIZE(service->fav_data->locations);
    service->grid.fav.item_size = sizeof(FuelFavLocation);
    service->grid.fav.region_compare_callback =
        (SXMGridCompareCallaback_t) &gfuel_locations_region_compare_callback;
    service->grid.fav.index_compare_callback =
        (SXMGridCompareCallaback_t) &gfuel_index_compare_callback;
    service->grid.fav.data = &service->fav_data->locations[0];
    service->grid.fav.ppoispec_offset = offsetof(FuelFavLocation, ppoi_spec);
    service->grid.fav.data_offset = offsetof(FuelFavLocation, fav_station);
    service->grid.fav.key = &service->key;

    service->grid.check_timestamp = (SXMGridCheckTimeStamp_t)&gfuel_check_timestamp;
    service->grid.data_exp_callback = (SXMGridCheckDataExpiration_t)&gfuel_data_exp_callback;
    service->grid.replay = (SXMGridReplay_t)&gfuel_replay;
    service->grid.extract = (SXMGridExtract_t) &gfuel_extract;
    service->grid.poi_extract = (SXMGridPOIExtract_t) &gfuel_poi_extract;
    service->grid.ds.complete = &gfuel_complete_au;

    service->grid.stations.min_id = FUEL_MIN_STATION_ID;
    service->grid.stations.items = (byte*)&service->stations.items[0];
    service->grid.stations.item_size = sizeof(service->stations.items[0]);
    service->grid.stations.capacity = ARRAY_SIZE(service->stations.items);
    service->grid.stations.ids = &service->stations.ids[0];

    service->grid.rfd.qualify = (SXMGridQualify_t)&gfuel_qualify_metadata;

    if (rc == SXM_E_OK) {

        uint schema;

        rc = sxm_cfile_check_format(service->grid.root,
                &service->grid.ds.service[0], &schema);
        if (rc == SXM_E_OK) {
            validationResult = sxm_cfile_validate(service->grid.root);
            if ((SXM_CFILE_INVALID != validationResult) &&
                (SXM_CFILE_NOT_INITIALIZED != validationResult) &&
                (schema != service->aux.cfile_schema)) {
                validationResult = SXM_CFILE_INVALID;
            }
        }

        if (SXM_CFILE_PARTIALY_VALID == validationResult) {
            /* See if we can keep any data */

            /* can we keep the texts at least? */
            if (sxm_cfile_check(service->grid.root, FUEL_TEXT, FALSE) == 0) {
                rc = SXM_E_NOENT; // force a rebuild
            }

            if ((SXM_E_OK == rc) &&
                (sxm_cfile_check(service->grid.root, FUEL_PPOI, FALSE) == 0)) {
                rc = sxm_cfile_clear_section(service->grid.root, FUEL_PPOI);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:PPOI", FUEL_PPOI);

                    BITSET(service->grid.sections_update, FUEL_PPOI);
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:PPOI", FUEL_PPOI);
                }
            }

            if ((SXM_E_OK == rc) &&
                ((sxm_cfile_check(service->grid.root, FUEL_BASE, FALSE) == 0) ||
                 (sxm_cfile_check(service->grid.root, FUEL_HEAP, FALSE) == 0))) {
                sxm_cfile_clear_section(service->grid.root, FUEL_BASE);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:BASE", FUEL_BASE);

                    rc = sxm_cfile_map_init(service->grid.root, FUEL_HEAP, 0);
                    if (SXM_E_OK == rc) {
                for (j = 0; j < ARRAY_SIZE(service->grid.bptr); ++j) {
                    memset(service->grid.bptr[j], 0, sizeof(*service->grid.bptr[j]));
                }

                BITSET(service->grid.sections_update, FUEL_BASE);
            }
                    else {
                        ERROR_PKT("Failed to init map for CFile section[%u]:HEAP (%s)",
                                  FUEL_HEAP, sxm_sdk_format_result(rc));
                    }
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:BASE (%s)",
                              FUEL_BASE, sxm_sdk_format_result(rc));
                }
            }
        }
        else if (SXM_CFILE_FULLY_VALID == validationResult) {
            for (i = 0; i < ARRAY_SIZE(service->grid.bptr); ++i) {
                SXMGridBaseLine * const bptr = service->grid.bptr[i];
                if (sxm_grid_load_region(&service->grid, bptr, bptr->region, FALSE) == SXM_E_OK) {
                    /* convert index values back into pointers */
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
                             &service->grid.ds.service[0],
                             service->aux.cfile_schema);

        /* IMPORTANT NOTE: Sections must be added in the certain order */
        for (section = FUEL_SECTION_FIRST; section < FUEL_SECTIONS_COUNT; ++section) {
            switch (section) {
                case FUEL_BASE: {
                    rc = sxm_cfile_add_section(service->grid.root, section,
                        CSIZE(SXMGridBaseLine, ARRAY_SIZE(service->data->baseb.baseb)));
                }
                break;
                case FUEL_TEXT: {
                    rc = sxm_cfile_add_section(service->grid.root, section,
                        CSIZE(FuelTexts, ARRAY_SIZE(service->data->texts.texts)));
                    /* Clean-up the text storage */
                    memset(service->texts->ix, FUEL_TYPE_INVAL_OFFSET, sizeof(service->texts->ix));
                }
                break;

                case FUEL_HEAP: {
                    rc = sxm_cfile_add_dsection(service->grid.root, section,
                        sizeof(SXMGridAU), ARRAY_SIZE(service->data->heap.heap));
                }
                break;

                case FUEL_PPOI: {
                    rc = sxm_cfile_add_section(service->grid.root, section,
                        CSIZE(FuelFavPersData, ARRAY_SIZE(service->data->fav_loc.fav_loc)));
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
        service->texts->version = FUEL_TYPE_INVAL_VERSION;

        /* now mark all CFILE sections for update */
        service->grid.sections_update = FUEL_UPDATE_ALL;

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
int sxm_gfuel_protocol_stop(FuelService *service) {
    int rc;

    ENTER_PKT("service: %p", service);

    rc = sxm_grid_uninit(SXM_2GRID(service), service->data);

    LEAVE_PKT("%s", sxm_sdk_format_result(rc));
    return rc;
}

/************************************************************************
 * Replays all cached data through the service parser to update current
 * collection.
 *
 * \param[in] service service instance
 *
 ************************************************************************/
static void gfuel_replay(FuelService *service)
{
    uint ix;
    BOOL bUpdated = FALSE;
    DEBUG_REQ("Replay AUs");

    if (service != NULL) {
        /* Remove any previous saved pricing data */
        memset(&service->stations.items[0], 0,
            sizeof(service->stations.items[0]) * service->grid.sp);

        LOCK(service->grid.service_mutex);

        //  re-process any saved access units for the different regions
        for (ix = 0; ix < ARRAY_SIZE(service->grid.bptr); ++ix) {
            uint j;
            for (j = 0; j < ARRAY_SIZE(service->grid.bptr[ix]->safe); ++j) {
                SXMGridSavedAU * const safe = &(service->grid.bptr[ix]->safe[j]);
                if (safe->pl) {
                    SXMBitBuff pkt;
                    sxm_bitbuff_setup(&pkt, safe->pkt, safe->pl - CRC_BYTELEN);
                    gfuel_complete(service, &pkt, safe->pkt, safe->pl, safe->ts, &bUpdated);
                }
            }
        }

        UNLOCK(service->grid.service_mutex);

        if (bUpdated == TRUE) {
            sxm_grid_notify_new_data(SXM_2GRID(service), NULL);
        }
    }
    return;
}

/********************************************************************//**
* The function checks the current time and notifies application via request 
* callback if available and required in case of existing of expired data.
*
* \param[in] service service instance
*
************************************************************************/
static void gfuel_data_exp_callback(FuelService *service)
{
    SXMSXeTime_t curr_time = sxm_sxe_time_now();
    BOOL need_notify = FALSE;

    LOCK(service->grid.service_mutex);
    if ((service->price_exp_ts != 0) && (service->price_exp_ts <= curr_time)) {
        DEBUG_REQ("There is too old price data");
        gfuel_find_exp_data(service, curr_time);
        service->grid.stations.dirty_flag = TRUE;
        service->grid.stations.au_flag = TRUE;
        need_notify = TRUE;
    }

    if ((service->price_fav_exp_ts != 0) && (service->price_fav_exp_ts <= curr_time)) {
        DEBUG_REQ("There is too old price data for favorite stations");
        service->grid.fav.user_flags = gfuel_find_fav_exp_data(service, curr_time);
        service->grid.fav.dirty_flag = TRUE;
        need_notify = TRUE;
    }

    UNLOCK(service->grid.service_mutex);
    if (need_notify) {
        sxm_grid_notify_new_data(&service->grid, NULL);
    }

    return;
}

/********************************************************************//**
* The function checks the current time and find in the collected stations
* the nearest time when price data will be expired.
*
* \param[in] service service instance
* \param[in] time_now value of the NOW time in minutes
*
************************************************************************/
static void gfuel_find_exp_data(FuelService *service, const SXMSXeTime_t time_now)
{
    uint ix, i;
    SXMSXeTime_t oldest_time = 0U, time_exp = 0U;

    for (ix = 0; ix < ARRAY_SIZE(service->stations.items); ix++) {
        FuelRecord *rec = &service->stations.items[ix];

        for (i = 0; i < ARRAY_SIZE(rec->prices); ++i) {
            uint age = (rec->prices[i] >> 24) & 0xf;
            if (rec->au_ts != 0) {
                time_exp = rec->au_ts - age *  MINUTES_IN_DAY + FUEL_MAX_MINUTES;
                if (time_exp > time_now) {
                    oldest_time = (oldest_time == 0) ? time_exp : MIN(oldest_time, time_exp);
                }
            }
        }
    }
    service->price_exp_ts = oldest_time;

    return;
}

/********************************************************************//**
* The function checks the current time and find in the favorite stations
* the nearest time when price data will be expired. Also it collects ppoi user flag
* for already expired data to notify application.
*
* \param[in] service service instance
* \param[in] time_now value of the NOW time in minutes
* \return returns ppoi flags for stations which have already expired data
*
************************************************************************/
static byte gfuel_find_fav_exp_data(FuelService *service, const SXMSXeTime_t time_now)
{
    uint ix, i;
    SXMSXeTime_t oldest_time = 0U;
    SXMSXeTime_t time_exp = 0U;
    byte user_flag = 0;

    for (ix = 0; ix < ARRAY_SIZE(service->fav_data->locations); ix++) {
        FuelRecord *rec = &service->fav_data->locations[ix].fav_station;

        for (i = 0; i < ARRAY_SIZE(rec->prices); ++i) {
            uint age = (rec->prices[i] >> 24) & 0xf;
            if (rec->au_ts != 0U) {
                time_exp = rec->au_ts - age *  MINUTES_IN_DAY + FUEL_MAX_MINUTES;
                if (time_exp > time_now) {
                    oldest_time = (oldest_time == 0U) ? time_exp : MIN(oldest_time, time_exp);
                }
                else {
                    user_flag |= service->fav_data->locations[ix].ppoi_spec.type_flags;
                }
            }
        }
    }
    service->price_fav_exp_ts = oldest_time;
    return user_flag;
}

/********************************************************************//**
 * The function checks the timestamp and invalidates expired data
 * notifying application via request callback if available and required.
 *
 * \param[in] service service instance
 * \param[in] time_now value of the NOW time in minutes
 *
 ************************************************************************/
static void gfuel_check_timestamp(FuelService *service, const SXMSXeTime_t time_now) {
    ENTER_REQ("service: %p, time_now: %u", service, time_now);

    if (time_now < service->grid.root->sections[FUEL_HEAP].ts) {
        DEBUG_PKT("Ignore this check since section's time is in future (%u < %u)",
            time_now, service->grid.root->ts);
    }
    else {
        //  check the timestamp  (< FUEL_MAX_DAYS old)
        const SXMSXeTime_t age = time_now - service->grid.root->sections[FUEL_HEAP].ts;

        if (age > FUEL_MAX_MINUTES) {
            size_t idx, n_idx;

            DEBUG_REQ("File is too old (%u)", age);
            LOCK(service->grid.service_mutex);
            for (idx = 0; idx < ARRAY_SIZE(service->grid.bptr); idx++) {
                /* Need to find out whenever the dbentry pointer was properly initialized. Initially
                   loaded old (or alien) cfile could contain obsolete addresses */
                for (n_idx = 0; n_idx < ARRAY_SIZE(service->grid.needed); ++n_idx) {
                    if ((service->grid.needed[n_idx] != 0) &&
                        (service->grid.needed[n_idx] == service->grid.bptr[idx]->region)) {
                        /* Clean out only if it was 'needed' once */
                        DEBUG_REQ("Cleaning up dbentry for region %d", service->grid.bptr[idx]->region);
                        sxe_free(service->grid.bptr[idx]->dbentry);
                        service->grid.bptr[idx]->dbentry = NULL;
                        break;
                    }
                }
                service->grid.bptr[idx]->region = 0;
                memset(service->grid.bptr[idx]->safe, 0, sizeof(service->grid.bptr[idx]->safe));
            }
            sxm_cfile_clear_section(service->grid.root, FUEL_BASE);
            sxm_cfile_clear_section(service->grid.root, FUEL_PPOI);
            BITSET(service->grid.sections_update, FUEL_BASE);
            BITSET(service->grid.sections_update, FUEL_PPOI);
            sxm_cfile_map_init(service->grid.root, FUEL_HEAP, 0);
            UNLOCK(service->grid.service_mutex);
        }
    }

    LEAVE_REQ("");
    return;
}

/************************************************************************
 *                                                                      *
 *            User Collection and Extraction Requests                   *
 *            =======================================                   *
 *                                                                      *
 ************************************************************************/

/***************************************************************************//**
 *
 * Extract fuel station service object.
 *
 * Returns the next closest fuel station entry sorted by distance from location.
 *
 * \param[in] service service instance
 * \param[in] pStation points to the buffer receiving the service object.
 * \param[in] res the loc index of the next closest object
 * \param[in] rec_id location's unique id
 * \param[in] hix region data storage index
 *
 * \retval SXM_E_OK if service object found
 * \retval SXM_E_NOENT if service object not found
 * \retval SXM_E_PIPE if failed to access location data within DB
 *
 ********************************************************************************/
static int gfuel_extract(FuelService *service, SXMFuelStation *pStation,
                         short res, uint rec_id, int hix) {
    SXMGridBaseLine *b;
    int rc;
    FuelRecord *rec;
    FuelFavLocation *ifav;

    ENTER_EXT("");
    rec = &service->stations.items[res];
    b = service->grid.bptr[hix];

    rc = gfuel_read_station_info(service, pStation, b, SXM_GRID_UNPACK_UID(rec_id)); 
    if (rc != SXM_E_OK) {
        if (rc == SXM_E_INVAL) {
            // Let's consider this case as NOENT
            rc = SXM_E_NOENT;
        }
        LEAVE_EXT("%s", sxm_sdk_format_result(rc));
        return rc;
    }
    // Fill up remaining fields
    pStation->id = rec_id;
    pStation->distance = sxm_point_true_distance(service->grid.ploc[res].distance);
    pStation->user_flag = SXM_LOCATION_IS_IN_COLLECTION | SXM_LOCATION_IS_IN_EXTRACTION;
    if (service->grid.fav.active &&
        ((ifav = (FuelFavLocation*)sxm_grid_is_poi_from_favorite_list(&service->grid, pStation->id)) != NULL))
    {
        pStation->user_flag |= (ushort)(SXM_LOCATION_IS_IN_PPOIS | ifav->ppoi_spec.type_flags);
        // NOTE: Assumption that the ppoi storage should have better or the same data
        //       in comparison to the regular location. This is happening due to sync
        //       between regular locations and ppoi storages during AU processing from
        //       either set ppoi routine or broadcast data processing by *complete* function.
        DEBUG_EXT("Using ppoi dynamic data");
        rec = &ifav->fav_station;
    }

    gfuel_read_prices_info(service, pStation, rec);

    if (pStation->brand[0] == '\0') {
        strncpy(&pStation->brand[0], FUEL_BRAND_TYPE_UNKNOWN,
                sizeof(pStation->brand) - 1);
        pStation->brand[sizeof(pStation->brand) - 1] = '\0';
    }

    LEAVE_EXT("%s", sxm_sdk_format_result(SXM_E_OK));
    return SXM_E_OK;
}

/*********************************************************************//**
 *
 * The sxm_gfuel_user_string_type routine will return the string associated
 * with the fuel type code and language specified by the caller.  A fuel
 * type string of "Unknown" will be returned if the specified fuel type
 * and/or language was not found in the service texts table, or if the
 * service text table has not yet been populated from the broadcast.
 *
 * \param[in] pBuffer   buffer pointer used to return the fuel type string
 * \param[in] lang      language code
 * \param[in] type      fuel type code
 *
 * \retval  pBuffer points to fuel type string or "Unknown"
 *
 ************************************************************************/
const char *sxm_gfuel_user_string_type(FuelService *service, char *pBuffer, int lang, int type) {

    const char *txt = "Unknown";

    ENTER_EXT("service: %p, lang: %d, type: %d", service, lang, type);

    if ((0 <= lang) && (lang < (int)ARRAY_SIZE(service->texts->ix)) &&
        (0 <= type) && (type < (int)ARRAY_SIZE(service->texts->ix[0]))) {
        LOCK(service->rw);
        // if version == FUEL_TYPE_INVAL_VERSION, no texts have been received yet
        if (service->texts->version != FUEL_TYPE_INVAL_VERSION) {
            const ushort ix = service->texts->ix[lang][type];
            if ((ix != FUEL_TYPE_INVAL_OFFSET) && (ix < sizeof(service->texts->text))) {
                txt = &service->texts->text[0] + ix;
            }
        }
        strcpy(pBuffer, txt);
        UNLOCK(service->rw);
    }
    else {
        strcpy(pBuffer, txt);
    }
    LEAVE_EXT("");
    return pBuffer;
}

/***************************************************************************//**
 * Helper function to perform fuel location id comparison over
 * FuelFavLocation.
 *
 * \param[in] p1 the first object to compare
 * \param[in] p2 the second object to compare
 * \return returns the difference between p1 and p2. Value can be positive or
 *                 negative.
 *
 ******************************************************************************/
static int gfuel_index_compare_callback(const FuelFavLocation *p1,
                                        const FuelFavLocation *p2)
{
    return (int)(p1->ppoi_spec.ppoi_id - p2->ppoi_spec.ppoi_id);
}

/***************************************************************************//**
 * Helper function to perform fuel location region comparison over
 * FuelFavLocation.
 *
 * \param[in] p1 the first object to compare
 * \param[in] p2 the second object to compare
 * \return returns the difference between p1 and p2. Value can be positive or
 *                 negative.
 *
 ******************************************************************************/
static int gfuel_locations_region_compare_callback(const FuelFavLocation *p1,
                                                   const FuelFavLocation *p2) {
    return (SXM_GRID_UNPACK_REGION(p1->ppoi_spec.ppoi_id) -
            SXM_GRID_UNPACK_REGION(p2->ppoi_spec.ppoi_id));
}

/***************************************************************************//**
 * The function populates the Fuel extraction structure \ref SXMFuelStation with
 * price information from \ref FuelRecord
 *
 * \param[in] service        service instance
 * \param[out] fuel_st       a pointer to an SXM Fuel Station that will be
 *                           filled up with fuel data, see \ref SXMFuelStation
 * \param[in]  base          the information collection for a single grid square,
 *                           see \ref SXMGridBaseLine
 * \param[in]  puid          fuel id identical to ID field in the baseline
 *
 * \retval SXM_E_OK    if data has been extracted
 * \retval SXM_E_NOENT if no entry found for the provided fuel id.
 * \retval SXM_E_INVAL if found entry is out of expected POI MBR
 *
 ******************************************************************************/
static void gfuel_read_prices_info(FuelService *service, SXMFuelStation *fuel_st,
                                   const FuelRecord *rec)
{
    uint i;
    SXMSXeTime_t curr_time = sxm_sxe_time_now();

    LOCK(service->grid.service_mutex);

    for  (i = 0; i < ARRAY_SIZE(rec->prices); ++i) {
        uint pp = rec->prices[i] & 0xffffff;
        SXMSXeTime_t age = (rec->prices[i] >> 24) & 0xf;
        uint scale = (rec->prices[i] >> 28) & 0x3;

        // if the fuel price for this fuel type is not known, skip it
        if (ISBITSET(rec->prices[i], 31)) {
            fuel_st->prices[i].known = TRUE;

            if (age != SXM_FUEL_OUT) {
                age = age + (curr_time - rec->au_ts) / MINUTES_IN_DAY;
            }

            fuel_st->prices[i].age = (byte)age;

            if (age == SXM_FUEL_OUT) {
                strcpy(fuel_st->prices[i].priceprint, "Out of Fuel");
                fuel_st->prices[i].price = 0;
            }
            else if (scale == 0 || scale == 2) {
                if (scale == 2) {
                    pp *= 10;
                }
#if SXM_USE_FIX
                fuel_st->prices[i].price = sxm_fix_int(pp);
#else
                fuel_st->prices[i].price = (float)(pp);
#endif
                sxm_snprintf(fuel_st->prices[i].priceprint, sizeof(fuel_st->prices[i].priceprint) - 1 ,
                    "%d.%02d", pp / 100, pp % 100);
            }
            else if (scale == 3) {
#if SXM_USE_FIX
                fuel_st->prices[i].price = sxm_fix_div(sxm_fix_int(pp), sxm_fix_int(10));
#else
                fuel_st->prices[i].price = (SXMFLOAT)pp / (SXMFLOAT)10.0;
#endif
                fuel_st->prices[i].dpvalid = 1;
                sxm_snprintf(fuel_st->prices[i].priceprint, sizeof(fuel_st->prices[i].priceprint) - 1 ,
                    "%d.%03d", pp / 1000, pp % 1000);
            }
            else {
                /* since the scale type 1 is not supported we cannot provide the price
                 * and cannot treat it as a known value.
                 */
                fuel_st->prices[i].known = FALSE;
            }
        }
        else {
            fuel_st->prices[i].known = FALSE;
        }

        if (FALSE == fuel_st->prices[i].known) {
            strcpy(fuel_st->prices[i].priceprint, "Unknown");
            DEBUG_EXT("Fuel price unkown for fuel type: %u", i);
        }
    }

    UNLOCK(service->grid.service_mutex);

    return;
}

/***************************************************************************//**
 * This function reads the Fuel station information for fuel with id
 * from the fuel service database.
 *
 * \param[in] service        service instance
 * \param[out] fuel_st       a pointer to an SXM Fuel Station that will be
 *                           filled up with fuel data, see \ref SXMFuelStation
 * \param[in]  base          the information collection for a single grid square,
 *                           see \ref SXMGridBaseLine
 * \param[in]  puid          fuel id identical to ID field in the baseline
 *
 * \retval SXM_E_OK    if data has been extracted
 * \retval SXM_E_NOENT if no entry found for the provided fuel id.
 * \retval SXM_E_INVAL if found entry is out of expected POI MBR
 * \retval SXM_E_PIPE  if failed to load station data from the t-file
 *
 ******************************************************************************/
static int gfuel_read_station_info(FuelService *service, SXMFuelStation *fuel_st,
                                   SXMGridBaseLine *base, ushort puid)
{
    int rc = SXM_E_NOENT;

    DEBUG_EXT("Extracting  station info for puid = 0x%X", puid);

    if  ((uint)puid <= base->dbentry[0]) {
        if (base->dbentry[puid] != SXM_DB_INVALID_ENTRY) {
            SXMByteBuff dbrecb , *pdbrecb;

            pdbrecb = sxm_bytebuff_init(&dbrecb, base->base, (int)base->size, (int)base->dbentry[puid]);
            if (pdbrecb) {
#if SXM_USE_FIX
                fuel_st->lon = (fix)sxm_bytebuff_g4(pdbrecb);
                fuel_st->lat = (fix)sxm_bytebuff_g4(pdbrecb);
#else
                fuel_st->lon = fix2float((fix)sxm_bytebuff_g4(pdbrecb));
                fuel_st->lat = fix2float((fix)sxm_bytebuff_g4(pdbrecb));
#endif
                fuel_st->version = sxm_bytebuff_g2(pdbrecb);
                fuel_st->amen = (uint)sxm_bytebuff_g2(pdbrecb) << 16;
                fuel_st->amen |= (uint)sxm_bytebuff_g2(pdbrecb);

                sxm_grid_decode_phone(pdbrecb, &fuel_st->phone[0], sizeof(fuel_st->phone));
                sxm_bytebuff_string(pdbrecb, &fuel_st->brand[0], sizeof(fuel_st->brand) - 1);
                sxm_bytebuff_string(pdbrecb, &fuel_st->name[0], sizeof(fuel_st->name) - 1);
                sxm_bytebuff_string(pdbrecb, &fuel_st->address[0], sizeof(fuel_st->address) - 1);
                sxm_bytebuff_string(pdbrecb, &fuel_st->city[0], sizeof(fuel_st->city) - 1);
                sxm_bytebuff_string(pdbrecb, &fuel_st->state[0], sizeof(fuel_st->state) - 1);
                sxm_bytebuff_string(pdbrecb, &fuel_st->zip[0], sizeof(fuel_st->zip) - 1);

                rc = (sxm_bytebuff_state(pdbrecb) == SXM_BYTEBUFF_STATE_OK) ? SXM_E_OK : SXM_E_PIPE;
            }
            else {
                rc = SXM_E_PIPE;
            }
        }
        else {
            rc = SXM_E_INVAL;
        }
    }
    return rc;
}

/***************************************************************************//**
 * This function extracts an individual fuel location with the POI filter
 * settings and from expected POI extracted MBR
 *
 * \param[in] service service instance
 * \param[out] ret a pointer to an SXM Fuel Location that will be
 *                   filled up with fuel data, see \ref SXMFuelStation
 * \param[in] id unique location id
 * \param[in] flags collection of POI flags
 * \param[in] rec dynamic data if exists, NULL if there is no data for the location
 *
 * \retval SXM_E_OK    if data has been extracted
 * \retval SXM_E_NOENT if no entry found
 * \retval SXM_E_INVAL if found entry is out of expected POI MBR
 *
 ******************************************************************************/
static int gfuel_poi_extract(FuelService *service, SXMFuelStation *ret,
                             uint id, ushort flags, const FuelRecord *rec)
{
    int rc;

    ENTER_EXT("service: %p, ret: %p, id: %08x, flags: %04x, rec: %p",
              service, ret, id, flags, rec);

    memset(ret, 0, sizeof(*ret));

    rc = gfuel_read_station_info(service, ret, service->grid.PoiExtract.p_grid_base,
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
            gfuel_read_prices_info(service, ret, rec);
        }
    }
    else {
        DEBUG_EXT("Failed to load uid %u", SXM_GRID_UNPACK_UID(id));
    }

    LEAVE_EXT("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*********************************************************************//**
 * Retrieves the fuel types which are known by the service.
 *
 * \param[in] service  service instance
 * \param[in,out] out  preallocated array of the structure to keep result in case 
 *                     of success, can be \p NULL if called wishes to learn how many
 *                     items the array shall be to accommodate all types.
 * \param[in] size     size of the \p out in elements, ignored if \p out is \p NULL;
 * \param[in] lang     language code
 * \param[out] count   obligatory argument to provide caller how many items
 *                     the service contains to populate, this number can be bigger
 *                     then \p size. If \p out is not enough to accommodate all
 *                     types the \p count still will have number of known
 *                     items, but the \p out will be utilized by not more than
 *                     \p size elements.
 *               
 * \retval  SXM_E_OK Success
 *
 ************************************************************************/
int sxm_gfuel_user_get_types_list(FuelService *service, SXMFuelTypes *out,
                                  size_t size, size_t *count, FuelTypeEnum lang)
{
    uint idx;

    LOCK(service->grid.service_mutex);
    ENTER_EXT("service: %p, out: %p, size: %u, count: %u, lang: %d",
              service, out, size, count, lang);

    /* Initialize the value */
    *count = 0;

    // if version == FUEL_TYPE_INVAL_VERSION, no texts have been received yet
    if (service->texts->version != FUEL_TYPE_INVAL_VERSION) {
        for (idx = 0; idx < SXM_FUEL_MAX_TYPE; idx++) {
            const ushort ix = service->texts->ix[lang][idx];
            if (ix != FUEL_TYPE_INVAL_OFFSET) {
                if (sizeof(service->texts->text) > ix) {
                    const char *bname;
                    bname = &service->texts->text[ix];
                    if (out && ((*count) < size)) {
                        strncpy(&out->text[0], bname, sizeof(out->text) - 1);
                        out->text[sizeof(out->text) - 1] = '\0';
                        out->type = (int)idx;
                        ++out;
                    }
                    ++(*count);
                }
                else {
                    DEBUG_EXT("Ouffset out of the buffer, ix=%u, continue", ix);
                }
            }
        }
    }

    LEAVE_EXT("%s", sxm_sdk_format_result(SXM_E_OK));
    UNLOCK(service->grid.service_mutex);
    return SXM_E_OK;
}

/*********************************************************************//**
 * Retrieves the fuel brands which are known by the service.
 *
 * \param[in] service  service instance
 * \param[in,out] out  preallocated array of the structure to keep result in case 
 *                     of success, can be \p NULL if called wishes to learn how many
 *                     items the array shall be to accommodate all brands.
 * \param[in] size     size of the \p out in elements, ignored if \p out is \p NULL;
 * \param[out] count   obligatory argument to provide caller how many items
 *                     the service contains to populate, this number can be bigger
 *                     then \p size. If \p out is not enough to accommodate all
 *                     brands the \p count still will have number of known
 *                     items, but the \p out will be utilized by not more than
 *                     \p size elements.
 *               
 * \retval  SXM_E_OK     Success
 * \retval  SXM_E_NOMEM  Memory allocation failure 
 ************************************************************************/
int sxm_gfuel_user_get_brands_list(FuelService *service, SXMFuelBrands *out,
                                     size_t size, size_t *count)
{
    ushort i;
    int rc = SXM_E_OK;
    char *brands;
    size_t brands_count = 0;
    char *found = NULL;

    size_t count_rec = 0;

    LOCK(service->grid.service_mutex);
    ENTER_EXT("service: %p, out: %p, size: %u, count: %p",
              service, out, size, count);

    brands = (char *)sxe_calloc(FUEL_MAX_BRAND_DB, FUEL_MAX_BRAND_LEN);

    if (brands) {
        for (i = 0; 
            (i < SXM_GRID_REGION_ID_MAX) && (brands_count < FUEL_MAX_BRAND_DB) && (rc == SXM_E_OK); 
            ++i) {
            SXMGridBaseLine base;
            memset(&base, 0, sizeof(base));

            if (sxm_grid_load_region(&service->grid, &base, i, FALSE) == SXM_E_OK) {
                uint fsuid;
                for (fsuid = 1; 
                    (fsuid <= base.dbentry[0]) && (brands_count < FUEL_MAX_BRAND_DB) && (rc == SXM_E_OK);
                    ++fsuid) {
                    char bname[FUEL_MAX_BRAND_LEN];

                    if (base.dbentry[fsuid] != SXM_DB_INVALID_ENTRY) {
                        SXMByteBuff dbrecb , *pdbrecb;
                        pdbrecb = sxm_bytebuff_init(&dbrecb, base.base, (int)base.size, (int)base.dbentry[fsuid]);

                        if (pdbrecb) {
                            sxm_bytebuff_skip(&dbrecb, sizeof(fix)/*lon*/ + sizeof(fix) /* lat */ + 
                                              sizeof(ushort) /*version*/ + sizeof(ushort) /*amen1*/ + 
                                              sizeof(ushort) /*amen2*/+ SXM_GRID_PHONE_BYTELEN /*phone*/);

                            memset(bname, 0, sizeof(bname));
                            sxm_bytebuff_string(pdbrecb, &bname[0], sizeof(bname) - 1);

                            found = (char *)bsearch(bname, &brands[0], brands_count, FUEL_MAX_BRAND_LEN, 
                                                    (int (*)(const void*, const void*))strcmp);

                            if(found == NULL) {
                                strcpy(&brands[brands_count * FUEL_MAX_BRAND_LEN], &bname[0]);
                                brands_count++;
                                qsort(brands, brands_count, FUEL_MAX_BRAND_LEN,
                                    (int (*)(const void*, const void*))strcmp);
                            }
                        }
                        else {
                            ERROR_EXT("Failed to init buffer for region = %d and fsuid = %d", i, fsuid);
                        }
                    }
                }

                sxe_free(base.dbentry);
            }
            else {
                ERROR_EXT("Unable to load entry table for region = %d", i);
            }
        }
    }
    else {
        ERROR_EXT("Failed to allocate memory for brands array");
        rc = SXM_E_NOMEM;
    }

    count_rec = MIN(brands_count, size);
    *count = brands_count;
    if (out) {
        for (i = 0; i < count_rec; ++i) {
            strncpy(out[i].text, &brands[i * FUEL_MAX_BRAND_LEN], sizeof(out[i].text) - 1);
            out[i].text[sizeof(out[i].text) - 1] = '\0';
        }
    }

    if (brands) {
        sxe_free(brands);
    }

    LEAVE_EXT("%s", sxm_sdk_format_result(rc));
    UNLOCK(service->grid.service_mutex);
    return rc;
}

/*******************************************************************************
* This is the Service Message handler.
* This function runs once the message has come to via the service's monitor
* queue. Possible messages include:
*
* #GFUEL_RFD_DONE - this indicates an RFD collection has taken place and all
* related data have been released.
*
* \param[in] msgType message type
* \param[in] msgSize message size
* \param[in] pData   Pointer to message data.
*
********************************************************************************/
void sxm_gfuel_msg_hander(uint msgType, uint msgSize, void *pData) {
    FuelService *service = *((FuelService **)pData);
    
    UNUSED_VAR(msgSize);

    if (msgType == GFUEL_RFD_DONE) {
        /* Move back to idle state */
        service->grid.rfd.state = SXM_GRID_RFD_STATE_IDLE;
    }
    else {
        DEBUG_API("Unknown message %u", msgType);
    }
}
