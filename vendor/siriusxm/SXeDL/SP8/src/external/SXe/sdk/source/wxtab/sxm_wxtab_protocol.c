/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 * 
 * \file sxm_wxtab_protocol.c
 * \author Leslie French, Ilya Talantsev
 * \date 7/13/2015
 *
 * Implementation of the bitstream decoder for Tabular Weather
 *
 ******************************************************************************/

#define DEBUG_TAG "wxtab"

#include "sxm_wxtab_internal.h"

static WxTabService *service = NULL;

#ifdef SXM_DEBUG_PKT_METRICS
SXESDK_API uint wxtab_packets = 0;
SXESDK_API uint wxtab_bytes = 0;
#endif //#ifdef SXM_DEBUG_PKT_METRICS

/************************************************************************
 *                                                                      *
 *            Private prototypes                                        *
 *            ======================                                    *
 *                                                                      *
 ************************************************************************/
static void wxtab_cfile_uninit(WxTabService *s);

static int wxtab_cfile_init(WxTabService *s);

static void wxtab_cfile_check(WxTabCFile *cfile);

static void wxtab_cfile_map_init(WxTabCFile *cfile);

static int wxtab_handle_forecast(WxTabService *s, SXMBitBuff *pkt, 
    WxTabAu *au);

static int wxtab_handle_skicond(WxTabService *s, SXMBitBuff *pkt, 
    WxTabAu *au);

static void wxtab_handle_metadata(WxTabService *s, SXMBitBuff *pkt, 
    WxTabAu *au);

static void wxtab_handle_completed_au(WxTabService *s, SXMBitBuff *pkt,
    byte *buff, uint pl);

static void wxtab_add_location(WxTabExtraction *ext, uint locindex, 
    SXMFLOAT distance);

static int wxtab_get_location_data(SXMWxTabLocation *out);

static int wxtab_parse_forecast(WxTabAuCache *au_item,
    byte rstate_id, byte rlocid, SXMWXTabForecast *data);

static int wxtab_parse_ski(WxTabAuCache *au_item,
    byte rstate_id, byte rlocid, SXMWxTabSkiConditions *data);

static WxTabAuCache * wxtab_get_au_item_by_order(WxTabAuData *au_data,
    int order);

static int wxtab_states(SXMMBR *mbr, UINT32 *states_mask);

static int wxtab_next_locid(WxTabDbState *state_data, int locid, BOOL ski);

static void wxtab_read_location(WxTabDbState *state_data, int locid,
    SXMWxTabLocation *out);

static int wxtab_ppoi_compare(const void *p1, const void *p2);

static BOOL wxtab_is_uid_ppoi(UINT16 uid, byte *type_flags);

static BOOL wxtab_is_uid_in_collection(SXMPoint *point);

static int wxtab_poi_next_uid(WxTabPOIExt *ext, int type);

static int wxtab_poi_get_location_data(WxTabPOIExt *ext, SXMWxTabLocation *out);

static int wxtab_poi_verify_uid(WxTabPOIExt *ext, int type, UINT32 uid, BOOL *fits);

static int wxtab_poi_skip_to_next(WxTabPOIExt *ext);

/************************************************************************
 *
 *            Collection Layer
 *            ================
 *
 ************************************************************************/

/*******************************************************************************
 *
 * Function    :  wxtab_cfile_uninit
 *
 * Description :  Commit all changes into the CFile
 *
 ********************************************************************************/
static void wxtab_cfile_uninit(WxTabService *s)
{
    ENTER_PKT("s: %p", s);

    if (NULL != s->cfile.cycle)
    {
        (void)sxm_wxtab_cfile_commit(&s->cfile, NULL);
        sxm_cfile_close(s->cfile.cycle, NULL);
        sxe_free(s->cfile.data);
        memset(&s->cfile, 0, sizeof(s->cfile));
    }

    LEAVE_PKT("");

    return;
}

/*******************************************************************************
 *
 * Function    :  wxtab_cfile_map_init
 *
 * Description :  Initializes cycle file map
 *
 ********************************************************************************/
static void wxtab_cfile_map_init(WxTabCFile *cfile)
{
    cfile->cmap[SXM_WXTAB_FORECAST_CURRENT_CONDITIONS].data =
        &cfile->data->p0.fcst_cur[0];
    cfile->cmap[SXM_WXTAB_FORECAST_CURRENT_CONDITIONS].csectid = 0;

    cfile->cmap[SXM_WXTAB_FORECAST_0_3_HOURS].data =
        &cfile->data->p1.fcst_03h[0];
    cfile->cmap[SXM_WXTAB_FORECAST_0_3_HOURS].csectid = 1;

    cfile->cmap[SXM_WXTAB_FORECAST_3_6_HOURS].data =
        &cfile->data->p2.fcst_36h_sun[0];
    cfile->cmap[SXM_WXTAB_FORECAST_3_6_HOURS].csectid = 2;

    cfile->cmap[SXM_WXTAB_FORECAST_SUNDAY].data =
        &cfile->data->p2.fcst_36h_sun[1];
    cfile->cmap[SXM_WXTAB_FORECAST_SUNDAY].csectid = 2;

    cfile->cmap[SXM_WXTAB_FORECAST_MONDAY].data =
        &cfile->data->p3.fcst_mon_tue[0];
    cfile->cmap[SXM_WXTAB_FORECAST_MONDAY].csectid = 3;

    cfile->cmap[SXM_WXTAB_FORECAST_TUESDAY].data =
        &cfile->data->p3.fcst_mon_tue[1];
    cfile->cmap[SXM_WXTAB_FORECAST_TUESDAY].csectid = 3;

    cfile->cmap[SXM_WXTAB_FORECAST_WEDNESDAY].data =
        &cfile->data->p4.fcst_wen_thu[0];
    cfile->cmap[SXM_WXTAB_FORECAST_WEDNESDAY].csectid = 4;

    cfile->cmap[SXM_WXTAB_FORECAST_THURSDAY].data =
        &cfile->data->p4.fcst_wen_thu[1];
    cfile->cmap[SXM_WXTAB_FORECAST_THURSDAY].csectid = 4;

    cfile->cmap[SXM_WXTAB_FORECAST_FRIDAY].data =
        &cfile->data->p5.fcst_fri_sat[0];
    cfile->cmap[SXM_WXTAB_FORECAST_FRIDAY].csectid = 5;

    cfile->cmap[SXM_WXTAB_FORECAST_SATURDAY].data =
        &cfile->data->p5.fcst_fri_sat[1];
    cfile->cmap[SXM_WXTAB_FORECAST_SATURDAY].csectid = 5;

    cfile->cmap[WXTAB_CMAP_SKI_ID].data =
        &cfile->data->p6.ski_au[0];
    cfile->cmap[WXTAB_CMAP_SKI_ID].csectid = 6;

    cfile->favs = &cfile->data->p7.favs[0];

    return;
}

/*******************************************************************************
 *
 * Function    :  wxtab_cfile_init
 *
 * Description :  Initializing C-File doing all required checks
 *
 ********************************************************************************/
static int wxtab_cfile_init(WxTabService *s)
{
    int rc = SXM_E_OK;
    WxTabCFile *cfile = &s->cfile;
    SXMCFileValidationResult validationResult = SXM_CFILE_INVALID;

    ENTER_PKT("s: %p", s);

    cfile->cycle = sxm_cfile_open_validated(WXTAB_SERVICE_NAME,
                        WXTAB_SERVICE_CFILE_NAME, sizeof(WxTabCycle),
                        (ptr*)&cfile->data, WXTAB_SERVICE_NAME,
                        WXTAB_CFILE_SCHEMA_VERSION, &validationResult, &rc);
    if (NULL != cfile->cycle)
    {
        cfile->root = &cfile->data->sFileRoot;

        if (SXM_CFILE_PARTIALY_VALID == validationResult)
        {
            uint sectionIdx;
            // means that root CRC is ok but section CRC is wrong,
            // need to check sections CRC to find invalid
            for (sectionIdx = 0; sectionIdx < WXTAB_CFILE_SECTIONS_NUM; ++sectionIdx)
            {
                if (sxm_cfile_check(cfile->root, sectionIdx, FALSE) == 0)
                {
                    // if section CRC check if failed, just clear
                    // all the data in the section
                    rc = sxm_cfile_clear_section(cfile->root, sectionIdx);
                    if (SXM_E_OK == rc)
                    {
                        WARN_PKT("Cleared CFile section[%u]", sectionIdx);
                        BITSET(cfile->umask, sectionIdx);
                    }
                    else
                    {
                        ERROR_PKT("Failed to clear CFile section[%u] (%s)",
                                  sectionIdx, sxm_sdk_format_result(rc));
                        break;
                    }
                }
            }

            if (SXM_E_OK == rc)
            {
                wxtab_cfile_map_init(cfile);
                wxtab_cfile_check(cfile);
            }
        }
        else if (SXM_CFILE_FULLY_VALID == validationResult)
        {
            wxtab_cfile_map_init(cfile);
            wxtab_cfile_check(cfile);
        }
        else
        {
            /* Set the error here to reset the whole file below */
            rc = SXM_E_CORRUPT;
        }

        while (SXM_E_OK != rc)
        {
            /* Need to restart from the beginning
               and collect all the sections again */

            memset(cfile->data, 0, sizeof(WxTabCycle));
            sxm_cfile_set_format(cfile->root,
                                 WXTAB_SERVICE_NAME,
                                 WXTAB_CFILE_SCHEMA_VERSION);

            /* Add sections */

            rc = sxm_cfile_add_section(cfile->root, 0, CSIZE(WxTabAuData, 1));
            if (SXM_E_OK != rc)
            {
                ERROR_PKT("Failed to add CFile section[0] (%s)",
                          sxm_sdk_format_result(rc));
                break;
            }

            rc = sxm_cfile_add_section(cfile->root, 1, CSIZE(WxTabAuData, 1));
            if (SXM_E_OK != rc)
            {
                ERROR_PKT("Failed to add CFile section[1] (%s)",
                          sxm_sdk_format_result(rc));
                break;
            }

            rc = sxm_cfile_add_section(cfile->root, 2, CSIZE(WxTabAuData, 2));
            if (SXM_E_OK != rc)
            {
                ERROR_PKT("Failed to add CFile section[2] (%s)",
                          sxm_sdk_format_result(rc));
                break;
            }

            rc = sxm_cfile_add_section(cfile->root, 3, CSIZE(WxTabAuData, 2));
            if (SXM_E_OK != rc)
            {
                ERROR_PKT("Failed to add CFile section[3] (%s)",
                          sxm_sdk_format_result(rc));
                break;
            }

            rc = sxm_cfile_add_section(cfile->root, 4, CSIZE(WxTabAuData, 2));
            if (SXM_E_OK != rc)
            {
                ERROR_PKT("Failed to add CFile section[4] (%s)",
                          sxm_sdk_format_result(rc));
                break;
            }

            rc = sxm_cfile_add_section(cfile->root, 5, CSIZE(WxTabAuData, 2));
            if (SXM_E_OK != rc)
            {
                ERROR_PKT("Failed to add CFile section[5] (%s)",
                          sxm_sdk_format_result(rc));
                break;
            }

            rc = sxm_cfile_add_section(cfile->root, 6, CSIZE(WxTabAuData, 1));
            if (SXM_E_OK != rc)
            {
                ERROR_PKT("Failed to add CFile section[6] (%s)",
                          sxm_sdk_format_result(rc));
                break;
            }

            rc = sxm_cfile_add_section(cfile->root, 7, CSIZE(WxTabFavsData, 1));
            if (SXM_E_OK != rc)
            {
                ERROR_PKT("Failed to add CFile section[7] (%s)",
                          sxm_sdk_format_result(rc));
                break;
            }

            cfile->umask = (uint)(~(cfile->umask & 0));

            wxtab_cfile_map_init(cfile);

            if (SXM_CFILE_NOT_INITIALIZED == validationResult)
            {
                DEBUG_PKT("Created CFile");
            }
            else
            {
                WARN_PKT("Reset CFile");
            }
        }

        if (SXM_E_OK != rc)
        {
            /* Cleanup */
            wxtab_cfile_uninit(s);
        }
    }
    else
    {
        ERROR_PKT("Failed to load CFile (%s)", sxm_sdk_format_result(rc));
    }

    LEAVE_PKT("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*******************************************************************************
 *
 * Function    :  wxtab_handle_forecast
 *
 * Description : Process forecast AU type
 *
 ********************************************************************************/
static int wxtab_handle_forecast(WxTabService *s, SXMBitBuff *pkt, WxTabAu *au)
{
    int rc = SXM_E_OK;
    byte fcst, aseq;
    WxTabHash hash;
    BOOL notify = FALSE;

    ENTER_PKT("s: %p, pkt: %p, au: %p", s, pkt, au);

    memset(&hash, 0, sizeof(hash));

    do
    {
        int i, found = 0;
        WxTabAuCache *au_cache;
        SXMSXeTime_t time;

        // reading FCST
        NEXT_TO(byte, fcst, WXTAB_FCST_BITLEN);
        if (fcst > SXM_WXTAB_FORECAST_MAX)
        {
            ERROR_PKT("FCST out of range: %u", fcst);
            rc = SXM_E_ERROR;
            break;
        }

        // reading ASEQ
        NEXT_TO(byte, aseq, WXTAB_ASEQ_BITLEN);
        NEXT_TO(byte, hash.state, WXTAB_STATE_BITLEN);

        if (aseq == WXTAB_ASEQ_NEW_STATE_NEW_LOC)
        {
            NEXT_TO(byte, hash.locid, WXTAB_LOCID_BITLEN);
        }
        else if (aseq == WXTAB_ASEQ_NEW_STATE_FIRST_LOC)
        {
            hash.locid = 1;
        }
        else
        {
            ERROR_PKT("Invalid ASEQ for Weather Report first location: %d", aseq);
            rc = SXM_E_ERROR;
            break;
        }

        if (0 != pkt->err)
        {
            ERROR_PKT("Failed to read Weather Report Data header");
            rc = SXM_E_ERROR;
            break;
        }

        // initializing our UTC time
        time = sxm_sxe_time_now_utc();

        // Reading crc to hash
        hash.crc32 = sxm_crc32_get(au->data, au->len);
        au_cache = s->cfile.cmap[fcst].data->au_item;

        LOCK(s->service_mutex);

        // Searching for hash in CFile
        for (i = 0; i < WXTAB_STORED_AU_ITEMS_MAX; i++)
        {
            if ((au_cache[i].timestamp + WXTAB_AU_TIMEOUT) > time)
            {
                if ((au_cache[i].hash.crc32 == hash.crc32) &&
                   (au_cache[i].hash.state == hash.state) &&
                   (au_cache[i].hash.locid == hash.locid))
                {
                    // hash is the same, lets update timestamp

                    DEBUG_PKT("Found existing hash, updating timestamp.");

                    found = 1;
                    au_cache[i].timestamp = sxm_sxe_time_now_utc();

                    // checking if last received AU has been updated again
                    if (s->cfile.cmap[fcst].data->order[i] == 1)
                    {
                        DEBUG_PKT("Updating timestamp fcst %d hash number "
                            "%d again", fcst, i);
                    }
                    else
                    {
                        int j;

                        DEBUG_PKT("Latest fcst %d update changed "
                            "to hash number %d", fcst, i);

                        // locking data to avoid changes during the extraction
                        LOCK(s->coll.mutex);
                        LOCK(s->poicoll.mutex);

                        s->cfile.cmap[fcst].data->order[i] = 1;

                        // need to increase order number for other AUs
                        // but only if order number is not 0 (not used)
                        for (j = 0; j < WXTAB_STORED_AU_ITEMS_MAX; j++)
                        {
                            if ((i != j) && 
                                (s->cfile.cmap[fcst].data->order[j]))
                            {
                                s->cfile.cmap[fcst].data->order[j]++;
                            }
                        }

                        UNLOCK(s->poicoll.mutex);
                        UNLOCK(s->coll.mutex);

                        notify = TRUE;
                    }

                    break;
                }
            }
        }

        if (!found)
        {
            uint ret = sxm_crc32_check(au->data, au->len, &au->crc);
            if (ret == 0) {
                WARN_PKT("CRC check failed. AU CRC: 0x%X", au->crc);
                rc = SXM_E_BAD_CRC;
                UNLOCK(s->service_mutex);
                break;
            }

            au->len -= WXTAB_CRC_BYTELEN;

            // looking for free AU cache item
            found = -1;
            for (i = 0; i < WXTAB_STORED_AU_ITEMS_MAX; i++)
            {
                if ((au_cache[i].timestamp + WXTAB_AU_TIMEOUT) < time)
                {
                    DEBUG_PKT("Found free cache slot %d", i);
                    found = i;
                    break;
                }
            }

            // free cache item found ?
            if (found < 0)
            {
                SXMSXeTime_t timestamp = time;

                // skipping found to 0 since most recent packet
                // should be stored anyway
                found = 0;
                // looking for oldest item
                for (i = 0; i < WXTAB_STORED_AU_ITEMS_MAX; i++)
                {
                    if (au_cache[i].timestamp < timestamp)
                    {
                        found = i;
                        timestamp = au_cache[i].timestamp;
                    }
                }

                DEBUG_PKT("Found cache slot %d with timestamp %u", i, 
                    timestamp);
            }

            // locking data to avoid changes during the extraction 
            LOCK(s->coll.mutex);
            LOCK(s->poicoll.mutex);

            // storing the data to cache
            au_cache[found].hash = hash;
            au_cache[found].len = au->len;
            au_cache[found].timestamp = time;
            memcpy(au_cache[found].data, au->data, au->len);

            DEBUG_PKT("SAVED Weather Report "
                "(Forecast Type: %u, State: %u, LocId: %u, size: %u)",
                fcst, hash.state, hash.locid, au->len);

            // updating the order; found item should be the 1st
            s->cfile.cmap[fcst].data->order[found] = 1;

            // need to increase order number for other AUs
            // but only if order number is not 0 (means not used)
            for (i = 0; i < WXTAB_STORED_AU_ITEMS_MAX; i++)
            {
                if ((i != found) && 
                    (s->cfile.cmap[fcst].data->order[i]))
                {
                    s->cfile.cmap[fcst].data->order[i]++;
                }
            }

            UNLOCK(s->poicoll.mutex);
            UNLOCK(s->coll.mutex);

            notify = TRUE;
        }

        // need to update forecast data in CFile
        BITSET(s->cfile.umask, s->cfile.cmap[fcst].csectid);

        UNLOCK(s->service_mutex);
    } while (FALSE);

    if (rc == SXM_E_OK)
    {
        if (notify == TRUE)
        {
            LOCK(s->coll.mutex);
            if (s->coll.state)
            {
                s->coll.notification(&s->coll, s->coll.usercx);
            }
            UNLOCK(s->coll.mutex);

            LOCK(s->poicoll.mutex);
            if ((s->poicoll.state) && (s->poicoll.notification))
            {
                s->poicoll.notification(s->poicoll.usercx, 0xFF);
            }
            UNLOCK(s->poicoll.mutex);
        }
    }
    else if (SXM_E_BAD_CRC != rc)
    {
        ERROR_PKT("Weather Report processing failed (Forecast Type: %u) (%s)",
                  fcst, sxm_sdk_format_result(rc));
    }

    LEAVE_PKT("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*******************************************************************************
 *
 * Function    :  wxtab_handle_skicond
 *
 * Description : Process ski conditions AU type
 *
 ********************************************************************************/
static int wxtab_handle_skicond(WxTabService *s, SXMBitBuff *pkt, WxTabAu *au)
{
    byte aseq;
    WxTabHash hash;
    int rc = SXM_E_OK;
    BOOL notify = FALSE;

    ENTER_PKT("pkt: %p, au: %p", pkt, au);

    memset(&hash, 0, sizeof(hash));

    do
    {
        int i, found = 0;
        WxTabAuCache *au_cache;
        SXMSXeTime_t time;

        // reading ASEQ
        NEXT_TO(byte, aseq, WXTAB_ASEQ_BITLEN);
        NEXT_TO(byte, hash.state, WXTAB_STATE_BITLEN);

        if (aseq == WXTAB_ASEQ_NEW_STATE_NEW_LOC)
        {
            NEXT_TO(byte, hash.locid, WXTAB_LOCID_BITLEN);
        }
        else if (aseq == WXTAB_ASEQ_NEW_STATE_FIRST_LOC)
        {
            hash.locid = 1;
        }
        else
        {
            ERROR_PKT("Invalid ASEQ for Ski Conditions first location: %d", aseq);
            rc = SXM_E_ERROR;
            break;
        }

        if (0 != pkt->err)
        {
            ERROR_PKT("Failed to read Ski Conditions header");
            rc = SXM_E_ERROR;
            break;
        }

        // initializing our UTC time
        time = sxm_sxe_time_now_utc();

        // Copying crc to hash
        hash.crc32 = sxm_crc32_get(au->data, au->len);
        au_cache = s->cfile.cmap[WXTAB_CMAP_SKI_ID].data->au_item;

        LOCK(s->service_mutex);

        // Searching for hash in CFile
        for (i = 0; i < WXTAB_STORED_AU_ITEMS_MAX; i++)
        {
            if ((au_cache[i].timestamp + WXTAB_AU_TIMEOUT) > time)
            {
                if ((au_cache[i].hash.crc32 == hash.crc32) &&
                    (au_cache[i].hash.state == hash.state) &&
                    (au_cache[i].hash.locid == hash.locid))
                {
                    // hash is the same, lets update timestamp
                    DEBUG_PKT("Found existing hash, updating timestamp.");

                    found = 1;
                    au_cache[i].timestamp = time;

                    // checking if last received AU has been updated again
                    if (s->cfile.cmap[WXTAB_CMAP_SKI_ID].data->order[i] == 1)
                    {
                        DEBUG_PKT("Updating timestamp ski hash number "
                            "%d again", i);
                    }
                    else
                    {
                        int j;

                        DEBUG_PKT("Latest ski update changed "
                            "to hash number %d", i);

                        LOCK(s->coll.mutex);
                        LOCK(s->poicoll.mutex);

                        s->cfile.cmap[WXTAB_CMAP_SKI_ID].data->order[i] = 1;

                        // need to increase order number for other AUs
                        // but only if order number is not 0 (not used)
                        for (j = 0; j < WXTAB_STORED_AU_ITEMS_MAX; j++)
                        {
                            if ((i != j) && 
                                (s->cfile.cmap[WXTAB_CMAP_SKI_ID].data->order[j]))
                            {
                                s->cfile.cmap[WXTAB_CMAP_SKI_ID].data->order[j]++;
                            }
                        }

                        UNLOCK(s->poicoll.mutex);
                        UNLOCK(s->coll.mutex);

                        notify = TRUE;
                    }

                    break;
                }
            }
        }

        if (!found)
        {
            uint ret = sxm_crc32_check(au->data, au->len, &au->crc);
            if (ret == 0) {
                WARN_PKT("CRC check failed. AU CRC: 0x%X", au->crc);
                rc = SXM_E_BAD_CRC;
                UNLOCK(s->service_mutex);
                break;
            }

            au->len -= WXTAB_CRC_BYTELEN;

            // looking for free AU cache item
            found = -1;
            for (i = 0; i < WXTAB_STORED_AU_ITEMS_MAX; i++)
            {
                if ((au_cache[i].timestamp + WXTAB_AU_TIMEOUT) < time)
                {
                    DEBUG_PKT("Found free cache slot %d", i);
                    found = i;
                    break;
                }
            }

            // free cache item found ?
            if (found < 0)
            {
                SXMSXeTime_t timestamp = time;

                // skipping found to 0 since most recent packet
                // should be stored anyway
                found = 0;
                // looking for oldest item
                for (i = 0; i < WXTAB_STORED_AU_ITEMS_MAX; i++)
                {
                    if (au_cache[i].timestamp < timestamp)
                    {
                        found = i;
                        timestamp = au_cache[i].timestamp;
                        DEBUG_PKT("Found oldest cache slot %d with "
                            "timestamp %u", i, timestamp);
                    }
                }
            }

            LOCK(s->coll.mutex);
            LOCK(s->poicoll.mutex);

            // storing the data to cache
            au_cache[found].hash = hash;
            au_cache[found].len = au->len;
            au_cache[found].timestamp = time;
            memcpy(au_cache[found].data, au->data, au->len);

            DEBUG_PKT("SAVED Ski Condition (State: %u, LocId: %u, size: %u)",
                      hash.locid, hash.locid, au->len);

            // updating the order; found item should be the 1st
            s->cfile.cmap[WXTAB_CMAP_SKI_ID].data->order[found] = 1;

            // need to increase order number for other AUs
            // but only if order number is not 0 (means not used)
            for (i = 0; i < WXTAB_STORED_AU_ITEMS_MAX; i++)
            {
                if ((i != found) && 
                    (s->cfile.cmap[WXTAB_CMAP_SKI_ID].data->order[i]))
                {
                    s->cfile.cmap[WXTAB_CMAP_SKI_ID].data->order[i]++;
                }
            }

            UNLOCK(s->poicoll.mutex);
            UNLOCK(s->coll.mutex);

            notify = TRUE;
        }

        // Updating stored data
        BITSET(s->cfile.umask, s->cfile.cmap[WXTAB_CMAP_SKI_ID].csectid);

        UNLOCK(s->service_mutex);
    } while (FALSE);

    if (SXM_E_OK == rc)
    {
        if (notify == TRUE)
        {
            LOCK(s->coll.mutex);
            if (s->coll.state)
            {
                s->coll.notification(&s->coll, s->coll.usercx);
            }
            UNLOCK(s->coll.mutex);

            LOCK(s->poicoll.mutex);
            if ((s->poicoll.state) && (s->poicoll.notification))
            {
                s->poicoll.notification(s->poicoll.usercx, 0xFF);
            }
            UNLOCK(s->poicoll.mutex);
        }
    }
    else if (SXM_E_BAD_CRC != rc)
    {
        ERROR_PKT("Ski Condition processing failed (%s)", sxm_sdk_format_result(rc));
    }

    LEAVE_PKT("%s", sxm_sdk_format_result(SXM_E_OK));

    return rc;
}

/*******************************************************************************
 *
 * Function    : wxtab_handle_metadata
 *
 * Description : Process rfd metadata packet
 *
 ********************************************************************************/
static void wxtab_handle_metadata(WxTabService *s, SXMBitBuff *pkt, WxTabAu *au)
{
    do
    {
        SXMRfdMetadata rfd;
        int cur_version, upd_version, baseline, result = 0;
        uint ret;

        if (s->rfd.state != WXTAB_RFD_STATE_IDLE)
        {
            return;
        }

        if (s->rfd.received == TRUE) {
            uint crc = sxm_crc32_get(au->data, au->len);
            if (crc == s->rfd.crc) {
                DEBUG_PKT("Metadata already processed. AU CRC: 0x%X", crc);
                return;
            }
        }

        ret = sxm_crc32_check(au->data, au->len, &au->crc);
        if (ret == 0) {
            WARN_PKT("CRC check failed. AU CRC: 0x%X", au->crc);
            return;
        }

        au->len -= WXTAB_CRC_BYTELEN;

        if (0 != sxm_rfd_parse(pkt, &rfd))
        {
            ERROR_PKT("Failed to parse RFD Metadata");
            break;
        }
        // assigning AU CRC to metadata for future use
        rfd.crc = au->crc;

        // lets check current version and update version
        // if this update could be applied
        cur_version = sxm_wxtab_db_version(&s->db);
        upd_version = sxm_wxtab_get_metadata_version(&rfd.name[0], &baseline);
        if (upd_version == -1)
        {
            s->rfd.received = TRUE;
            s->rfd.crc = au->crc;
            ERROR_PKT("Unsupported update '%s'", rfd.name);
            break;
        }
        if (cur_version == upd_version)
        {
            s->rfd.received = TRUE;
            s->rfd.crc = au->crc;
            DEBUG_PKT("RFD update %s from %d to %d is not needed for version %d",
                rfd.name, baseline, upd_version, cur_version);
            break;
        }

        // baseline and update versions are ok, lets start
        // collecting RFD data
        DEBUG_PKT("Starting RFD %s", rfd.name);
        result = sxm_lli_rfd_start(service->lli, &rfd);

        DEBUG_PKT("Start RFD update returned result %s",
                  sxm_sdk_format_result(result));

        if (result == SXM_E_NOENT)
        {
            // no free slots, need to start cleanup
            int i;
            SXMRfdMetadata coll_rfd;

            for (i = 0; i < (int)service->rfd.rfd_options.nslots; i++)
            {
                result = sxm_lli_rfd_status(service->lli, i, &coll_rfd);

                if (result == SXM_E_OK)
                {
                        (void)sxm_lli_rfd_remove(service->lli, i);
                }
                else
                {
                    // cannot access slot status, skipping
                    break;
                }
            }

            if (result != SXM_E_OK)
            {
                WARN_PKT("Cannot access slot status (%s)",
                        sxm_sdk_format_result(result));
                break;
            }

            result = sxm_lli_rfd_start(service->lli, &rfd);
            DEBUG_PKT("Starting RFD update second time returned %s",
                      sxm_sdk_format_result(result));
        }
        else if (result == SXM_E_NOMEM)
        {
            ERROR_PKT("Not enough memory to start update, waiting for next packet.");
        }

        if (result != SXM_E_OK)
        {
            ERROR_PKT("Failed to start update %s", &rfd.name[0]);
            break;
        }

        s->rfd.state = WXTAB_RFD_STATE_COLLECTING;
        s->rfd.received = TRUE;
        s->rfd.crc = au->crc;

        EVENT_PKT("STARTED COLLECTING: CARID: %u, FILE: %s",
                  rfd.carid, &rfd.name[0]);

    } while (FALSE);

    return;
}

/*******************************************************************************
 *
 * Function    :  wxtab_handle_completed_au
 *
 * Description :  Process the complete AU
 *
 ********************************************************************************/
static void wxtab_handle_completed_au(WxTabService *s, SXMBitBuff *pkt,
    byte *buff, uint pl)
{
    ENTER_PKT("pkt: %p, buff: %p, pl: %u", pkt, buff, pl);

    DEBUG_PKT("====================="
              " WXTAB AU PROCESSING "
              "=====================");

    do
    {
        int rc = SXM_E_OK;
        byte pvn, carid;
        WxTabAu au;

        // PVN
        NEXT_TO(byte, pvn, WXTAB_PVN_BITLEN);
        if (pvn != WXTAB_PVN)
        {
            ERROR_PKT("Unsupported PVN: %d != %d", pvn, WXTAB_PVN);
            break;
        }

        // CARID
        NEXT_TO(byte, carid, WXTAB_CARID_BITLEN);
        DEBUG_PKT("CARID is %d", carid);

        // Prepare the buffer desc
        au.data = buff;
        au.len = pl;

        switch (carid)
        {
            case WXTAB_CARID_FORECAST:
            {
                if ((s->coll.state == WXTAB_COLLECTION_STATE_ACTIVE &&
                    s->poicoll.state == WXTAB_COLLECTION_STATE_IDLE) ||
                    (s->poicoll.state == WXTAB_COLLECTION_STATE_ACTIVE &&
                    s->coll.state == WXTAB_COLLECTION_STATE_IDLE) ||
                    (s->poicoll.state == WXTAB_COLLECTION_STATE_ACTIVE &&
                    s->coll.state == WXTAB_COLLECTION_STATE_ACTIVE))
                {
                    rc = wxtab_handle_forecast(s, pkt, &au);
                }
            }
            break;

            case WXTAB_CARID_SKICOND:
            {
                if ((s->coll.state == WXTAB_COLLECTION_STATE_ACTIVE &&
                    s->poicoll.state == WXTAB_COLLECTION_STATE_IDLE) ||
                    (s->poicoll.state == WXTAB_COLLECTION_STATE_ACTIVE &&
                    s->coll.state == WXTAB_COLLECTION_STATE_IDLE) ||
                    (s->poicoll.state == WXTAB_COLLECTION_STATE_ACTIVE &&
                    s->coll.state == WXTAB_COLLECTION_STATE_ACTIVE))
                {
                    rc = wxtab_handle_skicond(s, pkt, &au);
                }
            }
            break;

            case WXTAB_CARID_RFD_UPDATE:
            {
                if (s->rfd.state == WXTAB_RFD_STATE_COLLECTING)
                {
                    uint ret = sxm_crc32_check(au.data, au.len, &au.crc);
                    if (ret == 0) {
                        WARN_PKT("CRC check failed. AU CRC: 0x%X", au.crc);
                        rc = SXM_E_BAD_CRC;
                    }
                    else {
                        rc = sxm_lli_rfd_add(service->lli, au.data, (int)au.len);
                        if (SXM_E_OK == rc) {
                            EVENT_PKT("Added RFD packet (CARID: %u, size: %u)", carid, au.len);
                        }
                        else {
                            ERROR_PKT("Failed to add RFD packet (CARID: %u) (%s)",
                                carid, sxm_sdk_format_result(rc));
                        }
                    }
                }
                else
                {
                    DEBUG_PKT("Ignore the package since no RFD "
                        "collection in progress");
                    rc = SXM_E_NOENT;
                }
            }
            break;

            case WXTAB_CARID_RFD_METADATA:
            {
                wxtab_handle_metadata(s, pkt, &au);
                rc = SXM_E_OK;
            }
            break;

            default:
            {
                ERROR_PKT("Unsupported CARID %d", carid);
                rc = SXM_E_ERROR;
            }
            break;
        }

        DEBUG_PKT("Payload processing result: %s", sxm_sdk_format_result(rc));

    } while (FALSE);

    LEAVE_PKT("");

    return;
}

/*******************************************************************************
 *
 * Function    :  sxm_wxtab_complete_au
 *
 * Description :  Callback function called by the framework for each WxTab
 *                data packed received over the SXi.
 *
 ********************************************************************************/
void sxm_wxtab_complete_au(byte *buff, int pl, ptr dsuser)
{
    SXMBitBuff bitBuffer;

    UNUSED_VAR(dsuser);

    ENTER_PKT("buff: %p, pl: %d", buff, pl);

#ifdef SXM_DEBUG_PKT_METRICS
    // Update statistics
    ++wxtab_packets;
    wxtab_bytes += pl;
#endif //#ifdef SXM_DEBUG_PKT_METRICS

    // initializing bitbuff with received data; crc is skipped for bitbuff
    sxm_bitbuff_setup(&bitBuffer, buff, (uint)(pl - WXTAB_CRC_BYTELEN));
    wxtab_handle_completed_au(service, &bitBuffer, buff, (uint)pl);

    LEAVE_PKT("");
}

/************************************************************************
 *
 *            Protocol Level
 *            ==============
 *
 ************************************************************************/
/*******************************************************************************
 *
 * Function    :  sxm_wxtab_protocol_start
 *
 * Description :  function is called to start the service protocol
 *
 * Parameters  :
 *          1  :  s = pointer to the Service struct
 *
 * Returns     :  SXM_E_PIPE failed to open/create the C-File
 *
 ********************************************************************************/
int sxm_wxtab_protocol_start(WxTabService *s)
{
    int rc;

    service = s;

    ENTER_API("s: %p", s);

    if ((rc = sxm_states_register()) == SXM_E_OK)
    {
        // Initialize c-file
        if ((rc = wxtab_cfile_init(s)) == SXM_E_OK)
        {
            // checking status of ppoi data
            if (s->cfile.favs->count)
            {
                s->poicoll.state = WXTAB_COLLECTION_STATE_ACTIVE;
            }
        }
        else
        {
            sxm_states_unregister();
            ERROR_PKT("Failed to init CFile (%s)", sxm_sdk_format_result(rc));
        }
    }

    LEAVE_PKT("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_wxtab_protocol_stop
 *
 * Description :  function is called to stop the service protocol
 *
 * Parameters  :
 *          1  : s - service instance
 *
 * Returns     :  NONE
 *
 ********************************************************************************/
void sxm_wxtab_protocol_stop(WxTabService *s)
{
    if (s && service)
    {
        ENTER_PKT("s: %p", s);

        wxtab_cfile_uninit(s);

        sxm_states_unregister();

        LEAVE_PKT("");

        service = NULL;
    }

    return;
}

/*******************************************************************************
 *
 * Function    : sxm_wxtab_get_metadata_version
 *
 * Description : Extract metadata version from rfd file name
 *
 * Parameters  :
 *          1  : name - rfd metadata file name
 *          2  : baseline - pointer to variable where baseline version of
 *                          the update (FROM) will be stored
 *
 * Returns     : update version (TO)
 *
 *******************************************************************************/
int sxm_wxtab_get_metadata_version(const char *name, int *baseline)
{
    int version = -1;
    char acBuffer[WXTAB_UPDATE_VER_LEN + 1] = {0};

    ENTER_PKT("name: %s", name);

    do
    {
        // Verify file name length
        if (strlen(name) != WXTAB_UPDATE_NAME_LEN)
        {
            break;
        }

        // Verify that the first character is 'U'
        if (*name != WXTAB_UPDATE_NAME_START_CHAR)
        {
            break;
        }

        // reading baseline version
        strncpy(acBuffer, ++name, WXTAB_UPDATE_VER_LEN);
        *baseline = atoi(acBuffer);

        name += WXTAB_UPDATE_VER_LEN;

        // reading update version
        version = atoi(name);
    } while (FALSE);

    LEAVE_PKT("version: %d", version);

    return version;
}

/*******************************************************************************
 *
 * Function    : wxtab_states
 *
 * Description : Executes states lookup for requested MBR and returns number of
 *               found states with states mask
 *
 * Parameters  :
 *          1  : mbr - requested MBR
 *          2  : states_mask - pointer to variable where states mask will be stored
 *                             Array of 4 UINT32.
 *
 * Returns     : count of states
 *
 *******************************************************************************/
int wxtab_states(SXMMBR *mbr, UINT32 *states_mask)
{
    int count = 0, i;
    UINT32 temp_mask;

    sxm_states_lookup(mbr, states_mask, 0);

    for (i = 0; i < 4; i++)
    {
        temp_mask = states_mask[i];
        for (; temp_mask; count++)
            temp_mask &= temp_mask - 1;
    }

    return count;
}

/************************************************************************
 *
 *            User Collection and WxTabCollection Requests
 *            ============================================
 *
 ************************************************************************/
/*******************************************************************************
 *
 * Function    : sxm_wxtab_user_request
 *
 * Description : Creating request for data
 *
 * Parameters  :
 *          1  : coll - collection pointer
 *
 *******************************************************************************/
int sxm_wxtab_user_request(WxTabCollection *coll)
{
    int rc = SXM_E_OK, count;

    ENTER_REQ("coll: %p", coll);

    LOCK(coll->mutex);

    coll->state = WXTAB_COLLECTION_STATE_ACTIVE;

    // copying app MBR to to real MBR for initial request
    coll->real_mbr = coll->mbr;

    while ((count = wxtab_states(&coll->real_mbr, coll->states_mask)) >
        WXTAB_NUM_LOADED_STATES_MAX)
    {
        sxm_mbr_reduce(&coll->real_mbr, WXTAB_MBR_SHRINK_FACTOR,
            &coll->center, &coll->real_mbr);
    }

    UNLOCK(coll->mutex);

    rc = sxm_wxtab_db_reload_states(&service->db, coll->states_mask);

    LEAVE_REQ("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*******************************************************************************
 *
 * Function    : sxm_wxtab_user_modify
 *
 * Description : Modifying MBR and center point for existing request
 *
 * Parameters  :
 *          1  : coll - collection pointer
 *          2  : mbr  - new rectangle (area of interest)
 *          3  : center - location defining sort order of weather stations/
 *                        ski resorts during extraction
 *
 *******************************************************************************/
int sxm_wxtab_user_modify(WxTabCollection *coll, const SXMMBR *mbr,
    const SXMPoint *center)
{
    int rc = SXM_E_OK;
    BOOL load_states = FALSE;

    ENTER_REQ("coll: %p, mbr: %p, center: %p", coll, mbr, center);

    LOCK(coll->mutex);

    // checking if mbr has been decreased before
    if (memcmp(&coll->mbr, &coll->real_mbr, sizeof(coll->mbr)))
    {
        // checking all the params - if any of them has been changed,
        // need to recalculate region
        if ((center && memcmp(&coll->center, center, sizeof(coll->center))) || 
            (mbr && (memcmp(&coll->mbr, mbr, sizeof(coll->mbr)))))
        {
            int count;
            UINT32 states_mask[4];

            if (mbr)
            {
                coll->mbr = *mbr;
            }

            if (center)
            {
                coll->center = *center;
            }

            // copying app MBR to to real MBR for initial request
            coll->real_mbr = coll->mbr;

            while ((count = wxtab_states(&coll->real_mbr, states_mask)) > 
                WXTAB_NUM_LOADED_STATES_MAX)
            {
                sxm_mbr_reduce(&coll->real_mbr, WXTAB_MBR_SHRINK_FACTOR,
                    &coll->center, &coll->real_mbr);
            }

            if (memcmp(coll->states_mask, states_mask, sizeof(coll->states_mask)))
            {
                memcpy(coll->states_mask, states_mask, sizeof(coll->states_mask));
                load_states = TRUE;
            }
        }
    }
    else if (mbr && memcmp(mbr, &coll->mbr, sizeof(*mbr)))
    {
        UINT32 states_mask[4];
        int count;

        coll->mbr = *mbr;
        coll->real_mbr = *mbr;

        if (center)
        {
            memcpy(&coll->center, center, sizeof(coll->center));
        }

        while ((count = wxtab_states(&coll->real_mbr, states_mask)) >
            WXTAB_NUM_LOADED_STATES_MAX)
        {
            sxm_mbr_reduce(&coll->real_mbr, WXTAB_MBR_SHRINK_FACTOR,
                &coll->center, &coll->real_mbr);
        }

        if (memcmp(coll->states_mask, states_mask, sizeof(coll->states_mask)))
        {
            memcpy(coll->states_mask, states_mask, sizeof(coll->states_mask));
            load_states = TRUE;
        }
    }
    else if (center)
    {
        memcpy(&coll->center, center, sizeof(coll->center));
    }

    // reloading states if DB has been updated
    if (coll->db_update || load_states)
    {
        load_states = TRUE;
        coll->db_update = FALSE;
    }

    UNLOCK(coll->mutex);

    if (load_states)
    {
        rc = sxm_wxtab_db_reload_states(&service->db, coll->states_mask);
    }

    LEAVE_REQ("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*******************************************************************************
 *
 * Function    : sxm_wxtab_user_begin
 *
 * Description : Creating request for data
 *
 * Parameters  :
 *          1  : type - type of data to extract
 *          2  : coll - collection pointer  
 *          3  : location - center point for this extraction
 *
 * Return      : SXM_E_OK if success
 *               SXM_E_NOMEM if allocation failed
 *
 *******************************************************************************/
int sxm_wxtab_user_begin(int type, WxTabCollection *coll, const SXMPoint *location)
{
    int rc = SXM_E_OK;

    ENTER_EXT("type: %d, coll: %p, location: %p", type, coll, location);

    LOCK(coll->mutex);

    if (type == SXM_WXTAB_EXTRACT_WEATHER)
    {
        // updating collection state
        coll->state = WXTAB_COLLECTION_STATE_EXTRACT_WEATHER;
    }
    else
    {
        coll->state = WXTAB_COLLECTION_STATE_EXTRACT_SKI;
    }

    do
    {
        int locid;
        SXMFLOAT distance;
        SXMPoint locpoint;
        uint locindex, i;

        service->ext = (WxTabExtraction *)sxe_calloc(1, sizeof(WxTabExtraction));
        if (!service->ext)
        {
            rc = SXM_E_NOMEM;
            break;
        }

        memset(service->ext->locindex, 0xFF,
            sizeof(service->ext->locindex));

        if (location)
        {
            coll->center = *location;
        }

        for (i = 0; i < WXTAB_NUM_LOADED_STATES_MAX; i++)
        {
            if (service->db.ro.states[i].state_id == 0)
            {
                // if state is not loaded, skip it
                continue;
            }

            locid = -1;

            while ((locid = wxtab_next_locid(service->db.ro.states[i].state_data,
                locid, ((type == SXM_WXTAB_EXTRACT_WEATHER) ? FALSE : TRUE))) != -1)
            {

                WXTAB_COORD_CONVERT(locpoint.lat, locpoint.lon,
                    service->db.ro.states[i].state_data->locs[locid].lat,
                    service->db.ro.states[i].state_data->locs[locid].lon);

                if (sxm_mbr_inside(&coll->mbr, &locpoint))
                {
                    distance = sxm_point_distance(&coll->center, &locpoint);
                    locindex = WXTAB_LOCINDEX_CREATE(i, (uint)locid);

                    wxtab_add_location(service->ext, locindex, distance);
                }
            }
        }
    } while (FALSE);

    if ((rc == SXM_E_OK) && (service->ext->counter == 0))
    {
        // in case if there are no locations for this area in DB
        // lets stop an extraction process
        sxe_free(service->ext);
        service->ext = NULL;
        service->coll.state = WXTAB_COLLECTION_STATE_ACTIVE;
        rc = SXM_E_NOENT;
    }

    UNLOCK(coll->mutex);

    LEAVE_EXT("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*******************************************************************************
 *
 * Function    : sxm_wxtab_user_extract_weather
 *
 * Description : Extracting weather conditions data
 *
 * Parameters  :
 *          1  : coll - collection pointer
 *          2  : time_mask - mask of forecasts to extract
 *          3  : out - storage object
 *
 * Return      : SXM_E_OK if success
 *               SXM_E_NOENT if no data
 *
 *******************************************************************************/
int sxm_wxtab_user_extract_weather(WxTabCollection *coll, uint time_mask,
    SXMWXTabWeatherObject *out)
{
    int rc, i;

    ENTER_EXT("coll: %p, time_mask: 0x%x, out: %p", coll, time_mask, out);

    LOCK(coll->mutex);

    rc = wxtab_get_location_data(&out->location);

    if (rc == SXM_E_OK)
    {
        // based on time_mask, lets look for forecast data
        for (i = 0; i <= SXM_WXTAB_FORECAST_MAX; i++)
        {
            // pre-skipping validity field for this Weather data
            out->data[i].valid = 0;

            if (ISBITSET(time_mask, i))
            {
                int j;

                // looking for stored AUs starting from 1st
                // using the order array
                for(j = 1; j <= WXTAB_STORED_AU_ITEMS_MAX; j++)
                {
                    WxTabAuCache *au_item;

                    au_item = wxtab_get_au_item_by_order(
                        service->cfile.cmap[i].data, j);
                    if (!au_item)
                    {
                        DEBUG_EXT("AU item forecast %d order %d "
                            "has not been found.", i, j);
                        break;
                    }

                    DEBUG_EXT("Parsing AU item forecast %d order %d",
                        i, j);
                    wxtab_parse_forecast(au_item, out->location.state,
                        WXTAB_UNIQID_LOCID(out->location.id), &out->data[i]);
                    if (out->data[i].valid)
                    {
                        // looks like data has been extracted, skipping other
                        // au items
                        break;
                    }
                }
            }
        }

        service->ext->index++;
    }

    UNLOCK(coll->mutex);

    LEAVE_EXT("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*******************************************************************************
 *
 * Function    : sxm_wxtab_user_extract_ski
 *
 * Description : Extracting ski conditions data
 *
 * Parameters  :
 *          1  : coll - collection pointer
 *          2  : out - storage object
 *
 * Return      : SXM_E_OK if success
 *               SXM_E_NOENT if no data
 *
 *******************************************************************************/
int sxm_wxtab_user_extract_ski(WxTabCollection *coll,
    SXMWXTabSkiObject *out)
{
    int rc;

    ENTER_EXT("coll: %p, out: %p", coll, out);

    LOCK(coll->mutex);

    rc = wxtab_get_location_data(&out->location);

    if (rc == SXM_E_OK)
    {
        int j;

        // pre-skipping validity field for ski conditions data
        out->conditions.valid = 0;

        // looking for stored AUs starting from 1st
        // using the order array
        for(j = 1; j <= WXTAB_STORED_AU_ITEMS_MAX; j++)
        {
            WxTabAuCache *au_item;

            au_item = wxtab_get_au_item_by_order(
                service->cfile.cmap[WXTAB_CMAP_SKI_ID].data, j);
            if (!au_item)
            {
                DEBUG_EXT("Ski conditions AU item order %d "
                    "has not been found.", j);
                break;
            }

            DEBUG_EXT("Parsing ski conditions AU item order %d", j);
            wxtab_parse_ski(au_item, out->location.state,
                WXTAB_UNIQID_LOCID(out->location.id), &out->conditions);
            if (out->conditions.valid)
            {
                // looks like data has been extracted, skipping other
                // au items
                break;
            }
        }

        service->ext->index++;
    }

    UNLOCK(coll->mutex);

    LEAVE_EXT("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*******************************************************************************
 *
 * Function    : sxm_wxtab_user_end
 *
 * Description : Completes extraction process
 *
 * Parameters  :
 *          1  : service pointer
 *
 *******************************************************************************/
void sxm_wxtab_user_end(WxTabService *s)
{
    LOCK(s->coll.mutex);

    sxe_free(s->ext);
    s->ext = NULL;

    s->coll.state = WXTAB_COLLECTION_STATE_ACTIVE;

    UNLOCK(s->coll.mutex);

    return;
}

/**********************************************************************//**
 *
 * Deletes request and all related data.
 *
 * \param[in] s Service structure pointer
 * 
 * \retval SXM_E_OK   removed
 * \retval SXM_E_BUSY cannot remove request right now
 *
 ************************************************************************/
int sxm_wxtab_user_remove(WxTabService *s)
{
    ENTER_REQ("s: %p", s);

    LOCK(service->coll.mutex);

    if (service->locext || (service->poiext && 
        ISBITSET(service->poiext->attr, WXTAB_POI_EXT_COLL_LOCS)))
    {
        // cannot remove request due to dependency
        UNLOCK(service->coll.mutex);
        LEAVE_REQ("%s", sxm_sdk_format_result(SXM_E_BUSY));
        return SXM_E_BUSY;
    }

    service->coll.state = WXTAB_COLLECTION_STATE_IDLE;
    service->coll.db_update = FALSE;
    service->coll.notification = NULL;
    service->coll.usercx = NULL;
    memset(&service->coll.mbr, 0, sizeof(SXMMBR));
    memset(&service->coll.center, 0, sizeof(SXMPoint));
    UNLOCK(service->coll.mutex);

    sxm_wxtab_db_data_unload(&service->db);

    LEAVE_REQ("%s", sxm_sdk_format_result(SXM_E_OK));

    return SXM_E_OK;
}

/**********************************************************************//**
 *
 * Returns next location id for state using provided location id and ski flag.
 *
 * \param[in] state_data    WxTabDbState pointer to locations in the state
 * \param[in] locid         Location id which sets search start point.
 *                              It will be incremented inside to next value,
 *                              so, if search should be started from
 *                              location id 0, need to provide -1 value.
 * \param[in] ski           Flag indicating extraction mode: weather
 *                              reporting locations or ski areas.
 *
 * \retval -1       Location id not found.
 * \retval positive Found location id.
 *
 ************************************************************************/
static int wxtab_next_locid(WxTabDbState *state_data, int locid, BOOL ski)
{
    int rc = -1, j;

    for (j = locid + 1; j < WXTAB_LOCATIONS_NUMBER_MAX; j++)
    {
        if (!ISBITSET(state_data->locs[j].flags,
            WXTAB_LOCATION_FLAG_VALID))
        {
            continue;
        }

        if ((ski && (!ISBITSET(state_data->locs[j].flags,
            WXTAB_LOCATION_FLAG_SKI))) ||
            (!ski && ISBITSET(state_data->locs[j].flags,
            WXTAB_LOCATION_FLAG_SKI)))
        {
            continue;
        }

        rc = j;
        break;
    }

    return rc;
}

/**********************************************************************//**
 *
 * Initializes extraction of weather reporting locations or ski areas.
 *
 * \param[in] locext    Location extraction data pointer.
 * \param[in] type      Type of locations to be extracted: 
 *                          \ref SXM_WXTAB_EXTRACT_WEATHER for weather
 *                          reporting locations;
 *                          \ref SXM_WXTAB_EXTRACT_SKI for ski areas
 * \param[in] state_id  A state ID containing required locations or 0 for 
 *                          full locations list.
 *
 * \retval SXM_E_OK     Operation successful.
 * \retval SXM_E_NOENT  No locations of certain type for this state.
 * \retval SXM_E_BAD_DB Cannot read database.
 * \retval SXM_E_NOMEM  Not enough memory for operation.
 *
 ************************************************************************/
int sxm_wxtab_user_locations_begin(WxTabLocationExt **locext, int type,
    int state_id)
{
    int rc = SXM_E_NOENT;

    ENTER_EXT("locext: %p, type: %d, state_id: %d", locext, type, state_id);

    if (state_id > WXTAB_STATES_NUMBER_MAX)
    {
        LEAVE_EXT("%s", sxm_sdk_format_result(SXM_E_NOENT));
        return SXM_E_NOENT;
    }

    *locext = (WxTabLocationExt*)sxe_calloc(1, sizeof(WxTabLocationExt));
    if (!(*locext))
    {
        LEAVE_EXT("%s", sxm_sdk_format_result(SXM_E_NOMEM));
        return SXM_E_NOMEM;
    }

    if (state_id == 0)
    {
        (*locext)->full = TRUE;
        (*locext)->state_id = 1;
    }
    else
    {
        (*locext)->full = FALSE;
        (*locext)->state_id = (UINT8)state_id;
    }

    // updating extraction state
    if (type == SXM_WXTAB_EXTRACT_WEATHER)
    {
        (*locext)->state = WXTAB_LOCATIONS_STATE_EXTRACT_WEATHER;
    }
    else
    {
        (*locext)->state = WXTAB_LOCATIONS_STATE_EXTRACT_SKI;
    }

    (*locext)->locid = -1;

    do
    {
        rc = sxm_wxtab_db_load_state(&service->db, &(*locext)->state_id, (*locext)->full, 
            &((*locext)->data.state_data));
        if (rc == SXM_E_NOENT)
        {
            continue;
        }
        else if (rc == SXM_E_BAD_DB)
        {
            ERROR_EXT("Failed to load state.");
            break;
        }

        // checking if we have at least one location of certain type
        (*locext)->locid = wxtab_next_locid(&((*locext)->data.state_data),
            (*locext)->locid, ((type == SXM_WXTAB_EXTRACT_WEATHER) ? FALSE : TRUE));
        if ((*locext)->locid == -1)
        {
            rc = SXM_E_NOENT;
            continue;
        }

        rc = SXM_E_OK;

    } while (((*locext)->full) && ((*locext)->locid == -1) &&
        (++((*locext)->state_id) <= WXTAB_STATES_NUMBER_MAX));

    if (rc != SXM_E_OK)
    {
        sxe_free(*locext);
        *locext = NULL;
    }

    LEAVE_EXT("%s", sxm_sdk_format_result(rc));

    return rc;
}

/**********************************************************************//**
 *
 * Commits CFile to disk based on mask settings
 *
 * \param[in] cfile Pointer to service structure  containing information
 *                      about Cfile of \ref WxTabCFile type
 * \param[out] pStat I/O statistics if requested
 *
 * \retval SXM_E_OK     Operation successful.
 * \retval SXM_E_PIPE   Error writing file
 *
 ************************************************************************/
int sxm_wxtab_cfile_commit(WxTabCFile *cfile, SXMIOStat *pStat)
{
    int rc = SXM_E_OK, num_written;
    BOOL updated = FALSE;
    uint i;

    ENTER_PKT("cfile: %p, pState: %p", cfile, pStat);

    for (i = 0; i < WXTAB_CFILE_SECTIONS_NUM; i++)
    {
        if (ISBITSET(cfile->umask, i))
        {
            num_written = sxm_cfile_secure(cfile->cycle, cfile->root, i, pStat);
            if (num_written <= 0)
            {
                ERROR_PKT("unable to store C-File section %u", i);
                rc = SXM_E_PIPE;
            }
            else
            {
                BITCLR(cfile->umask, i);
                updated = TRUE;
            }
        }
    }

    if (updated)
    {
        num_written = sxm_cfile_commit(cfile->cycle, cfile->root, pStat);
        if (num_written <= 0)
        {
            ERROR_PKT("unable to commit C-File");
            rc = SXM_E_PIPE;
        }
    }

    LEAVE_PKT("%s", sxm_sdk_format_result(rc));

    return rc;
}

/**********************************************************************//**
 *
 * Extracts weather reporting location or ski area information.
 *
 * \param[in]   locext  Location extraction data pointer.
 * \param[out]  out     A pointer to SXMWxTabLocation structure to be filled
 *                          by location information.
 *
 * \retval SXM_E_OK     Operation successful.
 * \retval SXM_E_NOENT  End of list.
 * \retval SXM_E_BAD_DB Cannot read database.
 *
 ************************************************************************/
int sxm_wxtab_user_locations_extract(WxTabLocationExt *locext,
    SXMWxTabLocation *out)
{
    int rc = SXM_E_OK;

    ENTER_EXT("locext: %p, out: %p", locext, out);

    if ((locext->locid == -1) && (locext->full))
    {
        while ((locext->locid == -1) && 
            (locext->state_id < WXTAB_STATES_NUMBER_MAX))
        {
            locext->state_id++;
            rc = sxm_wxtab_db_load_state(&service->db, &locext->state_id, 
                TRUE, &locext->data.state_data);
            if (rc != SXM_E_OK)
            {
                break;
            }

            // checking if we have at least one location of certain type
            locext->locid = wxtab_next_locid(&locext->data.state_data, locext->locid,
                ((locext->state == WXTAB_LOCATIONS_STATE_EXTRACT_SKI) ?
                TRUE : FALSE));
        }
    }

    if (rc == SXM_E_OK)
    {
        if (locext->locid == -1)
        {
            rc = SXM_E_NOENT;
        }
        else 
        {
            SXMPoint point;
            byte user_flags;

            out->state = locext->state_id;
            out->id = WXTAB_UNIQID_CREATE(out->state, locext->locid);

            // no distance
            out->valid &= (byte)(~(1 << SXM_WXTAB_LOCATION_DISTANCE_VALID));

            // reading DB location data
            wxtab_read_location(&locext->data.state_data, locext->locid, out);

            // updating flags
            if (wxtab_is_uid_ppoi(out->id, &user_flags))
            {
                out->user_flag |= (ushort)(user_flags | SXM_LOCATION_IS_IN_PPOIS);
            }

            point.lat = out->lat;
            point.lon = out->lon;

            if (wxtab_is_uid_in_collection(&point))
            {
                out->user_flag |= (SXM_LOCATION_IS_IN_COLLECTION | 
                    SXM_LOCATION_IS_IN_EXTRACTION);
            }

            locext->locid = wxtab_next_locid(&locext->data.state_data, locext->locid,
                ((locext->state == WXTAB_LOCATIONS_STATE_EXTRACT_SKI) ?
                TRUE : FALSE));
        }
    }

    LEAVE_EXT("%s", sxm_sdk_format_result(rc));

    return rc;
}

/**********************************************************************//**
 *
 * Completes extraction of weather reporting locations or ski areas
 * and deallocates resources.
 *
 * \param[in] locext    Location extraction data pointer.
 *
 ************************************************************************/
void sxm_wxtab_user_locations_end(WxTabLocationExt **locext)
{
    sxe_free(*locext);
    *locext = NULL;

    return;
}

/*****************************************************************************
 *
 * Function    :  sxm_wxtab_timer_callback
 *
 * Description :  timer's callback wrapper
 *
 * Parameters  :
 *          1  : callback argument
 *
 * Returns     :  Nothing
 *
 *****************************************************************************/
void sxm_wxtab_timer_callback(void *pArg)
{
    UNUSED_VAR(pArg);
    ENTER_PKT("");

    if (service->cfile.cycle)
    {
        uint i, j;
        BOOL updated = FALSE;

        // initializing our UTC time
        SXMSXeTime_t time = sxm_sxe_time_now_utc();

        for (i = 0; i < WXTAB_CMAP_SIZE; i++)
        {
            for (j = 0; j < WXTAB_STORED_AU_ITEMS_MAX; j++)
            {
                if (service->cfile.cmap[i].data->au_item[j].timestamp && 
                    (service->cfile.cmap[i].data->au_item[j].timestamp < 
                    (time - WXTAB_AU_TIMEOUT)))
                {
                    LOCK(service->service_mutex);
                    LOCK(service->coll.mutex);
                    LOCK(service->poicoll.mutex);

                    service->cfile.cmap[i].data->au_item[j].timestamp = 0;
                    service->cfile.cmap[i].data->order[j] = 0;
                    // access unit is expired; notification is needed
                    BITSET(service->cfile.umask, i);

                    UNLOCK(service->poicoll.mutex);
                    UNLOCK(service->coll.mutex);
                    UNLOCK(service->service_mutex);

                    updated = TRUE;
                }

            }
        }

        // sending notification
        if (updated)
        {
            LOCK(service->coll.mutex);
            if (service->coll.state == WXTAB_COLLECTION_STATE_ACTIVE)
            {
                service->coll.notification(&service->coll, 
                    service->coll.usercx);
            }
            UNLOCK(service->coll.mutex);

            LOCK(service->poicoll.mutex);
            if ((service->poicoll.state) && (service->poicoll.notification))
            {
                service->poicoll.notification(service->poicoll.usercx, 0xFF);
            }
            UNLOCK(service->poicoll.mutex);
        }
    }

    LEAVE_PKT("");

    return;
}

/**********************************************************************//**
 *
 * Sets or clears a list of POIs
 *
 * \param[in]  count
 * \param[in]  specs
 * \param[in]  notification
 * \param[in]  usercx
 *
 * \retval  SXM_E_OK
 * \retval  SXM_E_ERROR
 *
 ************************************************************************/
int sxm_wxtab_user_set_ppoi_list(uint count, const PPOISpec * specs,
    void (*notification)(ptr, uint), ptr usercx)
{
    ENTER_REQ("count: %u, specs: %p, notification: %p, usercs: %p",
        count, specs, notification, usercx);

    LOCK(service->poicoll.mutex);

    if (!count)
    {
        // just clean anything from favorites
        service->cfile.favs->count = 0;
        service->poicoll.state = WXTAB_COLLECTION_STATE_IDLE;
    }
    else
    {
        service->poicoll.notification = notification;
        service->poicoll.usercx = usercx;
        service->poicoll.state = WXTAB_COLLECTION_STATE_ACTIVE;
        memcpy(service->cfile.favs->specs, specs, sizeof(PPOISpec) * count);
        qsort(service->cfile.favs->specs, count, sizeof(PPOISpec), wxtab_ppoi_compare);
        service->cfile.favs->count = count;
    }

    BITSET(service->cfile.umask, WXTAB_CFILE_PPOI_SECTION_ID);

    UNLOCK(service->poicoll.mutex);

    LEAVE_REQ("%s", sxm_sdk_format_result(SXM_E_OK));

    return SXM_E_OK;
}

/**********************************************************************//**
 *
 * Starts extraction for POI interface
 *
 * \param[in]  count
 * \param[in]  specs
 * \param[in]  notification
 * \param[in]  usercx
 *
 * \retval  SXM_E_OK
 * \retval  SXM_E_NOENT
 * \retval  SXM_E_NOMEM
 *
 ************************************************************************/
int sxm_wxtab_user_poi_begin(const SXMMBR *mbr, ushort filter, int type)
{
    int rc = SXM_E_OK;
    WxTabPOIExt *poiext;
    SXMMBR tmpmbr;

    ENTER_EXT("mbr: %p, filter: %x, type: %d", mbr, filter, type);

    memset(&tmpmbr, 0, sizeof(tmpmbr));

    LOCK(service->poicoll.mutex);

    poiext = (WxTabPOIExt *)sxe_calloc(1, sizeof(WxTabPOIExt));
    if (!poiext)
    {
        rc = SXM_E_NOMEM;
        LEAVE_EXT("%s", sxm_sdk_format_result(rc));
        return rc;
    }

    if (mbr)
    {
        BITSET(poiext->attr, WXTAB_POI_EXT_HAS_MBR);
        poiext->mbr = *mbr;
    }

    if ((filter & WXTAB_POI_SERVICE_MASK) == SXM_LOCATION_ALL)
    {
        BITSET(poiext->attr, WXTAB_POI_EXT_ALL_LOCS);
    }

    if (filter & SXM_LOCATION_IS_IN_PPOIS)
    {
        BITSET(poiext->attr, WXTAB_POI_EXT_POI_LOCS);
        poiext->user_flags = (byte)filter;
    }

    if ((filter & (SXM_LOCATION_IS_IN_COLLECTION | SXM_LOCATION_IS_IN_EXTRACTION)) &&
        service->coll.state)
    {
        if (mbr)
        {
            if (sxm_mbr_intersects_get(mbr, &service->coll.real_mbr, &tmpmbr))
            {
                BITSET(poiext->attr, WXTAB_POI_EXT_COLL_LOCS);
            }
        }
        else
        {
            tmpmbr = service->coll.real_mbr;
            BITSET(poiext->attr, WXTAB_POI_EXT_COLL_LOCS);
        }
    }

    if (ISBITSET(poiext->attr, WXTAB_POI_EXT_COLL_LOCS) && 
        (!ISBITSET(poiext->attr, WXTAB_POI_EXT_POI_LOCS)))
    {
        // extracting just collection locations
        poiext->mbr = tmpmbr;
        sxm_states_lookup(&poiext->mbr, poiext->states_mask, 0);
        BITSET(poiext->attr, WXTAB_POI_EXT_HAS_MBR);
    }
    else if (ISBITSET(poiext->attr, WXTAB_POI_EXT_COLL_LOCS) && 
        (ISBITSET(poiext->attr, WXTAB_POI_EXT_POI_LOCS)))
    {
        poiext->crossmbr = tmpmbr;
    }

    if ((!ISBITSET(poiext->attr, WXTAB_POI_EXT_COLL_LOCS)) &&
        (!ISBITSET(poiext->attr, WXTAB_POI_EXT_POI_LOCS)) &&
        (!ISBITSET(poiext->attr, WXTAB_POI_EXT_ALL_LOCS)))
    {
        //nothing to extract
        rc = SXM_E_NOENT;
    }

    if (rc == SXM_E_OK)
    {
        if (ISBITSET(poiext->attr, WXTAB_POI_EXT_HAS_MBR))
        {
            sxm_states_lookup(&poiext->mbr, poiext->states_mask, 0);
        }
        else
        {
            // let's set all bits in states mask
            memset(poiext->states_mask, 0xFF, sizeof(poiext->states_mask));
        }

        service->poiext = poiext;

        if (type == SXM_WXTAB_EXTRACT_SKI)
        {
            service->poicoll.state = WXTAB_COLLECTION_STATE_EXTRACT_SKI;
        }
        else
        {
            service->poicoll.state =
                WXTAB_COLLECTION_STATE_EXTRACT_WEATHER;
        }

    }
    else
    {
        sxe_free(poiext);
    }

    UNLOCK(service->poicoll.mutex);

    LEAVE_EXT("%s", sxm_sdk_format_result(rc));

    return rc;
}

 /*******************************************************************************
 *
 * Extracts weather conditions data
 *
 * \param[in]   ext        POI extraction pointer
 * \param[in]   time_mask  mask of forecast types to extract
 * \param[out]  out        storage object pointer
 *
 * \retval SXM_E_OK if success
 * \retval SXM_E_NOENT if no locations to extract
 * \retval other error codes for specific errors
 *
 *******************************************************************************/
int sxm_wxtab_user_poi_extract_weather(WxTabPOIExt *ext, uint time_mask,
    SXMWXTabWeatherObject *out)
{
    int rc, i;

    ENTER_EXT("ext: %p, time_mask: 0x%x, out: %p", ext, time_mask, out);

    LOCK(service->poicoll.mutex);

    rc = wxtab_poi_next_uid(ext, SXM_WXTAB_EXTRACT_WEATHER);
    if (rc != SXM_E_OK)
    {
        UNLOCK(service->poicoll.mutex);

        LEAVE_EXT("%s", sxm_sdk_format_result(rc));

        return rc;
    }

    rc = wxtab_poi_get_location_data(ext, &out->location);
    if (rc == SXM_E_OK)
    {
        // based on time_mask, lets look for forecast data
        for (i = 0; i <= SXM_WXTAB_FORECAST_MAX; i++)
        {
            // pre-skipping validity field for this Weather data
            out->data[i].valid = 0;

            if (ISBITSET(time_mask, i))
            {
                int j;

                // looking for stored AUs starting from 1st
                // using the order array
                for(j = 1; j <= WXTAB_STORED_AU_ITEMS_MAX; j++)
                {
                    WxTabAuCache *au_item;

                    au_item = wxtab_get_au_item_by_order(
                        service->cfile.cmap[i].data, j);
                    if (!au_item)
                    {
                        DEBUG_EXT("AU item forecast %d order %d "
                            "has not been found.", i, j);
                        break;
                    }

                    DEBUG_EXT("Parsing AU item forecast %d order %d", i, j);

                    wxtab_parse_forecast(au_item, out->location.state,
                        WXTAB_UNIQID_LOCID(out->location.id), &out->data[i]);
                    if (out->data[i].valid)
                    {
                        // looks like data has been extracted, skipping other
                        // au items
                        break;
                    }
                }
            }
        }

        ext->index++;
    }

    UNLOCK(service->poicoll.mutex);

    LEAVE_EXT("%s", sxm_sdk_format_result(rc));

    return rc;
}

 /*******************************************************************************
 *
 * Extracts ski conditions data
 *
 * \param[in]   ext        POI extraction pointer
 * \param[out]  out        storage object pointer
 *
 * \retval SXM_E_OK if success
 * \retval SXM_E_NOENT if no locations to extract
 * \retval other error codes for specific errors
 *
 *******************************************************************************/
int sxm_wxtab_user_poi_extract_ski(WxTabPOIExt *ext, SXMWXTabSkiObject *out)
{
    int rc;

    ENTER_EXT("ext: %p, out: %p", ext, out);

    LOCK(service->poicoll.mutex);

    rc = wxtab_poi_next_uid(ext, SXM_WXTAB_EXTRACT_SKI);
    if (rc != SXM_E_OK)
    {
        UNLOCK(service->poicoll.mutex);
        LEAVE_EXT("%s", sxm_sdk_format_result(rc));
        return rc;
    }

    rc = wxtab_poi_get_location_data(ext, &out->location);

    if (rc == SXM_E_OK)
    {
        int j;

        // pre-skipping validity field for ski conditions data
        out->conditions.valid = 0;

        // looking for stored AUs starting from 1st
        // using the order array
        for(j = 1; j <= WXTAB_STORED_AU_ITEMS_MAX; j++)
        {
            WxTabAuCache *au_item;

            au_item = wxtab_get_au_item_by_order(
                service->cfile.cmap[WXTAB_CMAP_SKI_ID].data, j);
            if (!au_item)
            {
                DEBUG_EXT("Ski conditions AU item order %d "
                    "has not been found.", j);
                break;
            }

            DEBUG_EXT("Parsing ski conditions AU item order %d", j);
            wxtab_parse_ski(au_item, out->location.state,
                WXTAB_UNIQID_LOCID(out->location.id), &out->conditions);
            if (out->conditions.valid)
            {
                // looks like data has been extracted, skipping other
                // au items
                break;
            }
        }

        service->poiext->index++;
    }

    UNLOCK(service->poicoll.mutex);
    LEAVE_EXT("%s", sxm_sdk_format_result(rc));

    return rc;
}

 /*******************************************************************************
 *
 * Completes extraction for POI interface
 *
 * \param[in]   s        Service pointer
 *
 * \retval SXM_E_OK Success
 *
 *******************************************************************************/
int sxm_wxtab_user_poi_end(WxTabService *s)
{
    ENTER_REQ("s: %p", s);

    LOCK(service->poicoll.mutex);

    if (s->poiext)
    {
        sxe_free(s->poiext);
        s->poiext = NULL;
    }

    if (s->cfile.favs->count)
    {
        s->poicoll.state = WXTAB_COLLECTION_STATE_ACTIVE;
    }
    else
    {
        s->poicoll.state = WXTAB_COLLECTION_STATE_IDLE;
    }

    UNLOCK(service->poicoll.mutex);

    LEAVE_EXT("%s", sxm_sdk_format_result(SXM_E_OK));
    return SXM_E_OK;
}

 /*******************************************************************************
 *
 * Sets UID of requested type for POI interface
 *
 * \param[in]   ext        POI extraction structure pointer
 * \param[in]   type       Location type
 *
 * \retval SXM_E_OK Success
 * \retval other values for specific errors
 *
 *******************************************************************************/
static int wxtab_poi_next_uid(WxTabPOIExt *ext, int type)
{
    int rc = SXM_E_OK;
    BOOL fits = FALSE;
    UINT32 poi = 0;

    while (!fits)
    {
        UINT8 locid, state;

        // checking favs flag
        if (ISBITSET(ext->attr, WXTAB_POI_EXT_POI_LOCS))
        {
            if (ext->index >= service->cfile.favs->count)
            {
                DEBUG_EXT("End of favorites list (%u)",
                    service->cfile.favs->count);
                if (!ISBITSET(ext->attr, WXTAB_POI_EXT_COLL_LOCS))
                {
                    rc = SXM_E_NOENT;
                    break;
                }
                else
                {
                    BITCLRT(UINT8, ext->attr, WXTAB_POI_EXT_POI_LOCS);
                    BITSETT(UINT8, ext->attr, WXTAB_POI_EXT_FILTER_POI_LOCS);
                    ext->index = 0;
                    poi = 0;
                    if (!ISBITSET(ext->attr, WXTAB_POI_EXT_HAS_MBR))
                    {
                        BITSET(ext->attr, WXTAB_POI_EXT_HAS_MBR);
                        ext->mbr = ext->crossmbr;
                        sxm_states_lookup(&ext->mbr, ext->states_mask, 0);
                    }

                    continue;
                }
            }

            // checking if user flag allows this ppoi
            if (ext->user_flags && !(service->cfile.favs->specs[ext->index].type_flags &
                ext->user_flags))
            {
                DEBUG_EXT("Filtered out by flags (location has %x, "
                    "app requested %x)",
                    service->cfile.favs->specs[ext->index].type_flags,
                    ext->user_flags);
                ext->index++;
                continue;
            }

            poi = service->cfile.favs->specs[ext->index].ppoi_id;

            // checking if state contains valid number
            state = WXTAB_UNIQID_STATE(poi);
            if ((state < WXTAB_FIRST_STATE_NUMBER) ||
                (state > WXTAB_STATES_NUMBER_MAX))
            {
                DEBUG_EXT("State is out of valid range (%u)", state);
                // moving to next
                ext->index++;
                continue;
            }

            locid = WXTAB_UNIQID_LOCID(poi);
            // checking locid range
            if ((locid < WXTAB_FIRST_LOCATION_NUMBER) || 
                (locid >= WXTAB_LOCATIONS_NUMBER_MAX))
            {
                DEBUG_EXT("locid is out of valid range (%u)", locid);
                // moving to next
                ext->index++;
                continue;
            }
        }

        if (poi)
        {
            // in case if uid is taken from favorites
            rc = wxtab_poi_verify_uid(ext, type, poi, &fits);
            if (rc != SXM_E_OK)
            {
                break;
            }
        }
        else
        {
            rc = wxtab_poi_skip_to_next(ext);
            if (rc != SXM_E_OK)
            {
                // end of locations
                break;
            }

            if (ISBITSET(ext->attr, WXTAB_POI_EXT_FILTER_POI_LOCS) &&
                wxtab_is_uid_ppoi((UINT16)ext->index, NULL))
            {
                ext->index++;
                continue;
            }

            rc = wxtab_poi_verify_uid(ext, type, ext->index, &fits);
            if (rc != SXM_E_OK)
            {
                // no locations
                break;
            }
        }

        if (!fits)
        {
            ext->index++;
        }
    }

    return rc;
}

 /*******************************************************************************
 *
 * Verifies UID if it passes all the requested conditions
 *
 * \param[in]   ext        POI extraction structure pointer
 * \param[in]   type       Location type
 * \param[in]   uid        UID to check
 * \param[out]  fits       Result of verification
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_NOENT  Verification is out of valid values scope
 * \retval other values for specific errors
 *
 *******************************************************************************/
static int wxtab_poi_verify_uid(WxTabPOIExt *ext, int type, UINT32 uid, BOOL *fits)
{
    int rc = SXM_E_OK;
    UINT8 state = WXTAB_UNIQID_STATE(uid);
    UINT8 locid = WXTAB_UNIQID_LOCID(uid);

    *fits = FALSE;

    switch (0) { default: {
        if (!BITP(ext->states_mask, state))
        {
            DEBUG_EXT("State %u is not in states mask", state);
            break;
        }

        if (ext->state != state)
        {
            // need to load state and check location existence
            rc = sxm_wxtab_db_load_state(&service->db, &state,
                FALSE, &ext->data.state_data);
            if (rc == SXM_E_NOENT)
            {
                DEBUG_EXT("State %u doesn't exist in db, "
                    "moving to next.", state);
                // looks like state doesn't exist, let's skip it
                if (++state > WXTAB_STATES_NUMBER_MAX)
                {
                    DEBUG_EXT("No more states, stopping");
                    break;
                }

                // location doesn't fit, need to continue
                rc = SXM_E_OK;
                break;
            }
            else if (rc != SXM_E_OK)
            {
                // critical issue
                ERROR_EXT("Critical failure, "
                    "stopping. (%s)", sxm_sdk_format_result(rc));
                break;
            }
            ext->state = state;
        }

        // checking locations from state data
        if (!ISBITSET(ext->data.state_data.locs[locid].flags,
            WXTAB_LOCATION_FLAG_VALID))
        {
            // moving to next location
            break;
        }

        // checking location type
        if (((type == SXM_WXTAB_EXTRACT_SKI) &&
            (!ISBITSET(ext->data.state_data.locs[locid].flags, WXTAB_LOCATION_FLAG_SKI))) ||
            ((type == SXM_WXTAB_EXTRACT_WEATHER) &&
            (ISBITSET(ext->data.state_data.locs[locid].flags, WXTAB_LOCATION_FLAG_SKI))))
        {
            // locid has another type, moving to next
            DEBUG_EXT("Another type is needed (found type %u)",
                ISBITSET(ext->data.state_data.locs[locid].flags, WXTAB_LOCATION_FLAG_SKI));
            break;
        }

        if (ISBITSET(ext->attr, WXTAB_POI_EXT_HAS_MBR))
        {
            SXMPoint point;

            WXTAB_COORD_CONVERT(point.lat, point.lon,
                ext->data.state_data.locs[locid].lat,
                ext->data.state_data.locs[locid].lon);
            if (!sxm_mbr_inside(&ext->mbr, &point))
            {
                // no such locid in the state, moving to next
                DEBUG_EXT("uid is out of MBR.");
                break;
            }
        }

        *fits = TRUE;
    }}

    return rc;
}

 /*******************************************************************************
 *
 * Changes extraction index to next valid candidate
 *
 * \param[in]   ext        POI extraction structure pointer
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_NOENT  Index is out of valid values scope
 * \retval other values for specific errors
 *
 *******************************************************************************/
static int wxtab_poi_skip_to_next(WxTabPOIExt *ext)
{
    UINT8 locid, state;
    int rc = SXM_E_OK;

    do
    {
        locid = WXTAB_UNIQID_LOCID(ext->index);
        state = WXTAB_UNIQID_STATE(ext->index);
        if (locid < WXTAB_FIRST_LOCATION_NUMBER)
        {
            locid = WXTAB_FIRST_LOCATION_NUMBER;
        }
        else if (locid >= WXTAB_LOCATIONS_NUMBER_MAX)
        {
            locid = WXTAB_FIRST_LOCATION_NUMBER;
            state++;
        }

        if (state < WXTAB_FIRST_STATE_NUMBER)
        {
            state = WXTAB_FIRST_STATE_NUMBER;
        }
        else if (state > WXTAB_STATES_NUMBER_MAX)
        {
            rc = SXM_E_NOENT;
            break;
        }

        // just load the state from states mask
        if (ext->state != state)
        {
            UINT8 i;
            for (i = state; i <= WXTAB_STATES_NUMBER_MAX; i++)
            {
                if (BITP(ext->states_mask, i))
                {
                    DEBUG_EXT("Found state %u in states mask.", i);
                    break;
                }
            }

            if (i > WXTAB_STATES_NUMBER_MAX)
            {
                DEBUG_EXT("Cannot find any entry in states "
                    "mask, stopping.");
                rc = SXM_E_NOENT;
                break;
            }

            state = i;

            rc = sxm_wxtab_db_load_state(&service->db, &state,
                FALSE, &ext->data.state_data);
            if (rc == SXM_E_NOENT)
            {
                DEBUG_EXT("State %u doesn't exist in db, "
                    "moving to next.", state);
                ext->index = WXTAB_UNIQID_CREATE(++state, 
                    WXTAB_FIRST_LOCATION_NUMBER);
                continue;
            }
            else if (rc != SXM_E_OK)
            {
                // critical issue
                ERROR_EXT("Critical failure, "
                    "stopping. (%s)", sxm_sdk_format_result(rc));
                break;
            }

            ext->state = state;
            ext->index = 
                WXTAB_UNIQID_CREATE(ext->state, WXTAB_FIRST_LOCATION_NUMBER);
        }
    } while (rc != SXM_E_OK);

    return rc;
}

 /*******************************************************************************
 *
 * Qsort comparator function for PPOI values
 *
 * \param[in]   p1        1st value to compare
 * \param[in]   p2        2nd value to compare
 *
 * \return Comparison result -1, 0, or 1
 *
 *******************************************************************************/
static int wxtab_ppoi_compare(const void *p1, const void *p2)
{
    if (((const PPOISpec *)p2)->ppoi_id > ((const PPOISpec *)p1)->ppoi_id)
    {
        return -1;
    }
    else if (((const PPOISpec *)p1)->ppoi_id > ((const PPOISpec *)p2)->ppoi_id)
    {
        return 1;
    }
    else
    {
        return 0;
    }
}

 /*******************************************************************************
 *
 * Returns status of UID - is it in PPOI list or not
 *
 * \param[in]   uid         UID to check
 * \param[out]  type_flags  User flags for this PPOI
 *
 * \retval TRUE if UID is PPOI
 * \retval FALSE if UID is not in PPOI list
 *
 *******************************************************************************/
static BOOL wxtab_is_uid_ppoi(UINT16 uid, byte *type_flags)
{
    BOOL result = FALSE;

    if (service->cfile.favs->count)
    {
        PPOISpec spec, *found;
        spec.ppoi_id = uid;
        found = (PPOISpec*)bsearch(&spec, service->cfile.favs->specs,
            service->cfile.favs->count, sizeof(PPOISpec),
            wxtab_ppoi_compare);
        if (found != NULL)
        {
            if (type_flags != NULL)
            {
                *type_flags = found->type_flags;
            }
            result = TRUE;
        }
    }

    return result;
}

 /*******************************************************************************
 *
 * Returns status of UID - is it in current collection or not
 *
 * \param[in]   point   UID coordinates
 *
 * \retval TRUE     if UID is in collection
 * \retval FALSE    if UID is not in collection
 *
 *******************************************************************************/
static BOOL wxtab_is_uid_in_collection(SXMPoint *point)
{
    BOOL result = FALSE;

    if ((service->coll.state) && (sxm_mbr_inside(&service->coll.real_mbr, point)))
    {
        result = TRUE;
    }

    return result;
}

/*****************************************************************************
 *
 * Function    :  wxtab_cfile_check
 *
 * Description :  Checking expired items in file after loading
 *
 * Parameters  :  cfile - pointer to WxTabCFile structure
 *
 * Returns     :  Nothing
 *
 *****************************************************************************/
static void wxtab_cfile_check(WxTabCFile *cfile)
{
    uint i, j;

    // initializing our UTC time
    SXMSXeTime_t time = sxm_sxe_time_now_utc();

    ENTER_PKT("cfile: %p", cfile);

    for (i = 0; i < WXTAB_CMAP_SIZE; i++)
    {
        for (j = 0; j < WXTAB_STORED_AU_ITEMS_MAX; j++)
        {
            if (cfile->cmap[i].data->au_item[j].timestamp && 
                (cfile->cmap[i].data->au_item[j].timestamp < 
                (time - WXTAB_AU_TIMEOUT)))
            {
                DEBUG_API("CFile map element %u AU number %u is "
                    "expired (timestamp %u)", i, j,
                    cfile->cmap[i].data->au_item[j].timestamp);
                cfile->cmap[i].data->au_item[j].timestamp = 0;
                cfile->cmap[i].data->order[j] = 0;
                BITSET(cfile->umask, cfile->cmap[i].csectid);
            }
        }
    }

    LEAVE_PKT("");

    return;
}

/*****************************************************************************
 *
 * Function    :  wxtab_add_location
 *
 * Description :  adding location to extraction list
 *
 *****************************************************************************/
static void wxtab_add_location(WxTabExtraction *ext, uint locindex, SXMFLOAT distance)
{
    ENTER_EXT("ext: %p, locindex: %u, distance: %f", ext, locindex, distance);

    if (ext->counter > 0)
    {
        uint i, index = ext->counter - 1;
        SXMFLOAT temp_dist;
        uint temp_locindex;

        // looking for a place to insert
        while ((index > 0) && (ext->distance[index] > distance))
        {
            index >>= 1;
        }

        if (ext->distance[index] > distance)
        {
            // then place element before this, otherwise after
            temp_dist = ext->distance[index];
            temp_locindex = ext->locindex[index];
            ext->distance[index] = distance;
            ext->locindex[index] = locindex;
        }
        else
        {
            index++;
            temp_dist = ext->distance[index];
            temp_locindex = ext->locindex[index];
            ext->distance[index] = distance;
            ext->locindex[index] = locindex;
        }

        index++;

        // now we need to shift array
        for (i = ext->counter; i > index; i--)
        {
            ext->distance[i] = ext->distance[i - 1];
            ext->locindex[i] = ext->locindex[i - 1];
        }

        ext->counter++;
        ext->distance[index] = temp_dist;
        ext->locindex[index] = temp_locindex;
    }
    else
    {
        ext->locindex[0] = locindex;
        ext->distance[ext->counter++] = distance;
    }

    LEAVE_EXT("");

    return;
}

/*****************************************************************************
 *
 * Function    :  wxtab_parse_forecast
 *
 * Description :  Parsing forecast data stored in cfile
 *
 * \retval SXM_E_OK    Success
 *
 *****************************************************************************/
static int wxtab_parse_forecast(WxTabAuCache *au_item,
    byte rstate_id, byte rlocid, SXMWXTabForecast *data)
{
    int rc = SXM_E_OK;
    SXMBitBuff buffer;
    SXMBitBuff *pkt = &buffer;
    byte readVal, state = 0, locid = 0;

    ENTER_EXT("au_item: %p, rstate_id: %u, rlocid: %u, data: %p)",
              au_item, rstate_id, rlocid, data);

    // initializing buffer
    sxm_bitbuff_setup(pkt, au_item->data, au_item->len);

    // skipping header
    SKIP(WXTAB_PVN_BITLEN + WXTAB_CARID_BITLEN + WXTAB_FCST_BITLEN);

    do
    {
        // reading ASEQ
        NEXT_TO(byte, readVal, WXTAB_ASEQ_BITLEN);
        if (0 != pkt->err)
        {
            /* This is normal exit due to end of data */
            break;
        }

        switch (readVal)
        {
            case WXTAB_ASEQ_NEW_STATE_NEW_LOC:
            {
                NEXT_TO(byte, state, WXTAB_STATE_BITLEN);
                NEXT_TO(byte, locid, WXTAB_LOCID_BITLEN);
            }
            break;

            case WXTAB_ASEQ_NEW_STATE_FIRST_LOC:
            {
                NEXT_TO(byte, state, WXTAB_STATE_BITLEN);
                locid = 1;
            }
            break;

            case WXTAB_ASEQ_SAME_STATE_NEW_LOC:
            {
                NEXT_TO(byte, locid, WXTAB_LOCID_BITLEN);
            }
            break;

            case WXTAB_ASEQ_SAME_STATE_NEXT_LOC:
            {
                locid++;
            }
            break;
        }

        if (state > SXM_STATES_INDEX_MAX)
        {
            WARN_PKT("Unsupported State: %u > %u",
                     state, SXM_STATES_INDEX_MAX);
        }

        DEBUG_EXT("ASEQ: %u, STATE: %u, LOCID: %u", readVal,
                  state, locid);

        if ((state == rstate_id) && (rlocid == locid))
        {
            NEXT_TO(byte, data->event, WXTAB_WEATHER_EVENT_BITLEN);
            /* Checking if we are not in bit stuffing
               (ASEQ (2 bits) + EVENT (6 bits) > 7 bits stuff) */
            if (0 != pkt->err)
            {
                /* This is normal exit due to end of data */
                break;
            }

            DEBUG_EXT("Found State: %u, LocId: %u", state, locid);

            if (data->event > WXTAB_EVENT_CODE_MAX)
            {
                WARN_PKT("Unsupported Event Code: %u > %u",
                         data->event, SXM_STATES_INDEX_MAX);
            }

            // setting validity bit for this forecast
            BITSET(data->valid, SXM_WXTAB_FORECAST_VALID);

            if (FLAG())
            {
                NEXT_TO(INT8, data->temp_cur, WXTAB_WEATHER_TEMP_BITLEN);
                BITSET(data->valid, SXM_WXTAB_WEATHER_TEMP_VALID);
            }

            if (FLAG())
            {
                NEXT_TO(INT8, data->temp_max, WXTAB_WEATHER_TMAX_BITLEN);
                BITSET(data->valid, SXM_WXTAB_WEATHER_TMAX_VALID);
            }

            if (FLAG())
            {
                NEXT_TO(INT8, data->temp_min, WXTAB_WEATHER_TMIN_BITLEN);
                BITSET(data->valid, SXM_WXTAB_WEATHER_TMIN_VALID);
            }

            if (FLAG())
            {
                NEXT_TO(byte, data->pop, WXTAB_WEATHER_POP_BITLEN);
                BITSET(data->valid, SXM_WXTAB_WEATHER_POP_VALID);
            }

            if (FLAG())
            {
                NEXT_TO(byte, data->ptype, WXTAB_WEATHER_PTYPE_BITLEN);
                NEXT_TO(byte, data->amount,
                    WXTAB_WEATHER_PAMOUNT_BITLEN);
                BITSET(data->valid, SXM_WXTAB_WEATHER_PRECIP_VALID);
            }

            if (FLAG())
            {
                NEXT_TO(byte, data->wdir, WXTAB_WEATHER_DIR_BITLEN);
                NEXT_TO(byte, data->wspeed,
                    WXTAB_WEATHER_SPEED_BITLEN);
                BITSET(data->valid, SXM_WXTAB_WEATHER_WIND_VALID);
            }

            if (FLAG())
            {
                NEXT_TO(byte, data->humidity,
                    WXTAB_WEATHER_HUMID_BITLEN);
                BITSET(data->valid, SXM_WXTAB_WEATHER_HUMID_VALID);
            }

            if (FLAG())
            {
                NEXT_TO(byte, data->cloud,
                    WXTAB_WEATHER_CLOUD_BITLEN);
                if (data->cloud > WXTAB_CLOUD_COVER_MAX)
                {
                    WARN_PKT("Unsupported Cloud Cover: %u > %u",
                             data->cloud, WXTAB_CLOUD_COVER_MAX);
                }
                else {
                    BITSET(data->valid, SXM_WXTAB_WEATHER_CLOUD_VALID);
                }
            }

            if (FLAG())
            {
                NEXT_TO(byte, data->uv,
                    WXTAB_WEATHER_UV_BITLEN);
                BITSET(data->valid, SXM_WXTAB_WEATHER_UV_VALID);
            }

            if (FLAG())
            {
                NEXT_TO(byte, data->airq,
                    WXTAB_WEATHER_AIR_BITLEN);
                if (data->airq == WXTAB_AIRQ_RESERVED)
                {
                    WARN_PKT("Unsupported AIR Quality: %u",
                        data->airq);
                }
                else {
                    BITSET(data->valid, SXM_WXTAB_WEATHER_AIR_VALID);
                }
            }

            if (FLAG())
            {
                NEXT_TO(byte, data->pollen,
                    WXTAB_WEATHER_POLLEN_BITLEN);
                if (data->pollen > WXTAB_POLLEN_LEVEL_MAX)
                {
                    WARN_PKT("Unsupported Pollen Level: %u > %u",
                             data->pollen, WXTAB_POLLEN_LEVEL_MAX);
                }
                else {
                    BITSET(data->valid, SXM_WXTAB_WEATHER_POLLEN_VALID);
                }
            }

            break;
        }

        // Here we just skip the data

        NEXT_TO(byte, readVal, WXTAB_WEATHER_EVENT_BITLEN);
        /* Checking if we are not in bit stuffing
           (ASEQ (2 bits) + EVENT (6 bits) > 7 bits stuff) */
        if (0 != pkt->err)
        {
            /* This is normal exit due to end of data */
            break;
        }

        if (readVal > WXTAB_EVENT_CODE_MAX)
        {
            WARN_PKT("Unsupported Event Code: %u > %u",
                     readVal, WXTAB_EVENT_CODE_MAX);
        }

        if (FLAG())
        {
            SKIP(WXTAB_WEATHER_TEMP_BITLEN);
        }

        if (FLAG())
        {
            SKIP(WXTAB_WEATHER_TMAX_BITLEN);
        }

        if (FLAG())
        {
            SKIP(WXTAB_WEATHER_TMIN_BITLEN);
        }

        if (FLAG())
        {
            SKIP(WXTAB_WEATHER_POP_BITLEN);
        }

        if (FLAG())
        {
            SKIP(WXTAB_WEATHER_PRECIP_BITLEN);
        }

        if (FLAG())
        {
            SKIP(WXTAB_WEATHER_WIND_BITLEN);
        }

        if (FLAG())
        {
            SKIP(WXTAB_WEATHER_HUMID_BITLEN);
        }

        if (FLAG())
        {
            NEXT_TO(byte, readVal, WXTAB_WEATHER_CLOUD_BITLEN);
            if (readVal > WXTAB_CLOUD_COVER_MAX)
            {
                WARN_PKT("Unsupported Cloud Cover: %u > %u",
                         readVal, WXTAB_CLOUD_COVER_MAX);
            }
        }

        if (FLAG())
        {
            SKIP(WXTAB_WEATHER_UV_BITLEN);
        }

        if (FLAG())
        {
            NEXT_TO(byte, readVal, WXTAB_WEATHER_AIR_BITLEN);
            if (readVal == WXTAB_AIRQ_RESERVED)
            {
                WARN_PKT("Unsupported AIR Quality: %u",
                    readVal);
            }
        }

        if (FLAG())
        {
            NEXT_TO(byte, readVal, WXTAB_WEATHER_POLLEN_BITLEN);
            if (readVal > WXTAB_POLLEN_LEVEL_MAX)
            {
                WARN_PKT("Unsupported Pollen Level: %u > %u",
                         readVal, WXTAB_POLLEN_LEVEL_MAX);
            }
        }

        if (FLAG())
        {
            NEXT_TO(byte, readVal, WXTAB_WEATHER_EXTCNT_BITLEN);
            SKIPBYTES(readVal + 1);
        }

        if (0 != pkt->err)
        {
            ERROR_PKT("Forecast parsing failed (unexpected end of data)");
            rc = SXM_E_ERROR;
            break;
        }

    } while (TRUE);

    LEAVE_EXT("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*****************************************************************************
 *
 * Function    :  wxtab_parse_ski
 *
 * Description :  Parsing ski conditions data stored in cfile
 *
 * \retval SXM_E_OK    Success
 *
 *****************************************************************************/
static int wxtab_parse_ski(WxTabAuCache *au_item,
    byte rstate_id, byte rlocid, SXMWxTabSkiConditions *data)
{
    int rc = SXM_E_OK;
    SXMBitBuff buffer;
    SXMBitBuff *pkt = &buffer;
    byte readVal, state = 0, locid = 0;

    ENTER_EXT("au_item: %p, rstate_id: %u, rlocid: %u, data: %p)",
              au_item, rstate_id, rlocid, data);

    // initializing buffer
    sxm_bitbuff_setup(pkt, au_item->data, au_item->len);

    // skipping header
    SKIP(WXTAB_PVN_BITLEN + WXTAB_CARID_BITLEN);

    do
    {
        // reading ASEQ
        NEXT_TO(byte, readVal, WXTAB_ASEQ_BITLEN);
        if (pkt->err != 0)
        {
            /* This is normal exit due to end of data */
            break;
        }

        switch (readVal)
        {
            case WXTAB_ASEQ_NEW_STATE_NEW_LOC:
            {
                NEXT_TO(byte, state, WXTAB_STATE_BITLEN);
                NEXT_TO(byte, locid, WXTAB_LOCID_BITLEN);
            }
            break;

            case WXTAB_ASEQ_NEW_STATE_FIRST_LOC:
            {
                NEXT_TO(byte, state, WXTAB_STATE_BITLEN);
                locid = 1;
            }
            break;

            case WXTAB_ASEQ_SAME_STATE_NEW_LOC:
            {
                NEXT_TO(byte, locid, WXTAB_LOCID_BITLEN);
            }
            break;

            case WXTAB_ASEQ_SAME_STATE_NEXT_LOC:
            {
                locid++;
            }
            break;
        }

        if (state > SXM_STATES_INDEX_MAX)
        {
            WARN_PKT("Unsupported State value: %u > %u",
                     state, SXM_STATES_INDEX_MAX);
        }

        DEBUG_EXT("ASEQ: %u, STATE: %u, LOCID: %u", readVal, state, locid);

        if ((state == rstate_id) && (rlocid == locid))
        {
            if (FLAG())
            {
                NEXT_TO(byte, data->status, 1);
                BITSET(data->valid, 
                    SXM_WXTAB_SKI_CONDITIONS_OPSTAT_VALID);
            }

            if (FLAG())
            {
                NEXT_TO(byte, data->event, WXTAB_SKI_EVENT_BITLEN);
                if (data->event > WXTAB_EVENT_CODE_MAX)
                {
                    WARN_PKT("Unsupported Event Code: %u > %u",
                             data->event, WXTAB_EVENT_CODE_MAX);
                }
                else {
                    BITSET(data->valid,
                        SXM_WXTAB_SKI_CONDITIONS_EVENT_VALID);
                }
            }

            if (FLAG())
            {
                NEXT_TO(INT8, data->temp, WXTAB_SKI_TEMP_BITLEN);
                BITSET(data->valid, 
                    SXM_WXTAB_SKI_CONDITIONS_TEMP_VALID);
            }

            if (FLAG())
            {
                NEXT_TO(byte, data->wind, WXTAB_SKI_SWIND_BITLEN);
                if (data->wind > WXTAB_SWIND_MAX)
                {
                    WARN_PKT("Unsupported Wind Conditions: %u > %u",
                             data->wind, WXTAB_SWIND_MAX);
                }
                else {
                    BITSET(data->valid,
                        SXM_WXTAB_SKI_CONDITIONS_SWIND_VALID);
                }
            }

            if (FLAG())
            {
                NEXT_TO(byte, data->snow, WXTAB_SKI_SNOW_BITLEN);
                BITSET(data->valid, 
                    SXM_WXTAB_SKI_CONDITIONS_SNOW_VALID);
            }

            if (FLAG())
            {
                NEXT_TO(byte, data->bmin, WXTAB_SKI_BMIN_BITLEN);
                BITSET(data->valid, 
                    SXM_WXTAB_SKI_CONDITIONS_BMIN_VALID);
            }

            /* checking bit stuffing (ASEQ (2 bits) + 6 FLAGs) */
            if (pkt->err != 0)
            {
                /* This is normal exit due to end of data */
                break;
            }

            DEBUG_EXT("Found State %u LocId %u in packet", state, locid);

            // setting validity bit for this forecast
            BITSET(data->valid, SXM_WXTAB_SKI_CONDITIONS_VALID);

            if (FLAG())
            {
                NEXT_TO(byte, data->bmax, WXTAB_SKI_BMAX_BITLEN);
                BITSET(data->valid, 
                    SXM_WXTAB_SKI_CONDITIONS_BMAX_VALID);
            }

            if (FLAG())
            {
                NEXT_TO(byte, data->new_snow, WXTAB_SKI_NEW_BITLEN);
                BITSET(data->valid, 
                    SXM_WXTAB_SKI_CONDITIONS_NEW_VALID);
            }

            if (FLAG())
            {
                NEXT_TO(byte, data->lifts, WXTAB_SKI_LIFT_BITLEN);
                BITSET(data->valid, 
                    SXM_WXTAB_SKI_CONDITIONS_LIFT_VALID);
            }

            if (FLAG())
            {
                NEXT_TO(byte, data->trails, WXTAB_SKI_TRAIL_BITLEN);
                BITSET(data->valid, 
                    SXM_WXTAB_SKI_CONDITIONS_TRAIL_VALID);
            }

            if (FLAG())
            {
                NEXT_TO(byte, data->making, 1);
                BITSET(data->valid, 
                    SXM_WXTAB_SKI_CONDITIONS_MAKE_VALID);
            }

            if (FLAG())
            {
                NEXT_TO(byte, data->grooming, 1);
                BITSET(data->valid, 
                    SXM_WXTAB_SKI_CONDITIONS_GROOM_VALID);
            }

            if (FLAG())
            {
                NEXT_TO(byte, data->night, 1);
                BITSET(data->valid, 
                    SXM_WXTAB_SKI_CONDITIONS_NIGHT_VALID);
            }

            if (FLAG())
            {
                NEXT_TO(byte, data->boarding, 1);
                BITSET(data->valid, 
                    SXM_WXTAB_SKI_CONDITIONS_BOARD_VALID);
            }

            break;
        }

        // here we just skip the data
        if (FLAG())
        {
            SKIP(1);
        }

        if (FLAG())
        {
            NEXT_TO(byte, readVal, WXTAB_SKI_EVENT_BITLEN);
            if (readVal > WXTAB_EVENT_CODE_MAX)
            {
                WARN_PKT("Unsupported Event Code: %u > %u",
                         readVal, WXTAB_EVENT_CODE_MAX);
            }
        }

        if (FLAG())
        {
            SKIP(WXTAB_SKI_TEMP_BITLEN);
        }

        if (FLAG())
        {
            NEXT_TO(byte, readVal, WXTAB_SKI_SWIND_BITLEN);
            if (readVal > WXTAB_SWIND_MAX)
            {
                WARN_PKT("Unsupported Wind Conditions: %u > %u",
                         readVal, WXTAB_SWIND_MAX);
            }
        }

        if (FLAG())
        {
            SKIP(WXTAB_SKI_SNOW_BITLEN);
        }

        if (FLAG())
        {
            SKIP(WXTAB_SKI_BMIN_BITLEN);
        }

        /* checking bit stuffing (ASEQ (2 bits) + 6 FLAGs) */
        if (pkt->err != 0)
        {
            /* This is normal exit due to end of data */
            break;
        }

        if (FLAG())
        {
            SKIP(WXTAB_SKI_BMAX_BITLEN);
        }

        if (FLAG())
        {
            SKIP(WXTAB_SKI_NEW_BITLEN);
        }

        if (FLAG())
        {
            SKIP(WXTAB_SKI_LIFT_BITLEN);
        }

        if (FLAG())
        {
            SKIP(WXTAB_SKI_TRAIL_BITLEN);
        }

        if (FLAG())
        {
            SKIP(1);
        }

        if (FLAG())
        {
            SKIP(1);
        }

        if (FLAG())
        {
            SKIP(1);
        }

        if (FLAG())
        {
            SKIP(1);
        }

        if (FLAG())
        {
            NEXT_TO(byte, readVal, WXTAB_SKI_EXTCNT_BITLEN);
            SKIPBYTES(readVal + 1);
        }

        if (0 != pkt->err)
        {
            ERROR_PKT("Ski parsing failed (unexpected end of data)");
            rc = SXM_E_ERROR;
            break;
        }

    } while (TRUE);

    LEAVE_EXT("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*****************************************************************************
 *
 * Function    :  wxtab_poi_get_location_data
 *
 * Description :  Reading poi location data from preloaded state
 *
 *****************************************************************************/
static int wxtab_poi_get_location_data(WxTabPOIExt *ext, SXMWxTabLocation *out)
{
    ENTER_EXT("out: %p", out);

    memset(out, 0, sizeof(*out));

    // 1 - getting uid and flags
    if (ISBITSET(ext->attr, WXTAB_POI_EXT_POI_LOCS))
    {
        out->id = (UINT16)service->cfile.favs->specs[ext->index].ppoi_id;
        out->user_flag = (ushort)(service->cfile.favs->specs[ext->index].type_flags | 
            SXM_LOCATION_IS_IN_PPOIS);
    }
    else
    {
        byte flags;
        out->id = (UINT16)ext->index;
        // looking if this is ppoi location
        if (wxtab_is_uid_ppoi(out->id, &flags))
        {
            out->user_flag |= (ushort)(SXM_LOCATION_IS_IN_PPOIS | flags);
        }
    }

    // 2 - getting state
    out->state = WXTAB_UNIQID_STATE(out->id);

    // 3 - getting DB data
    wxtab_read_location(&ext->data.state_data,
        WXTAB_UNIQID_LOCID(out->id), out);

    if (ISBITSET(ext->attr, WXTAB_POI_EXT_COLL_LOCS))
    {
        out->user_flag |= (SXM_LOCATION_IS_IN_COLLECTION | SXM_LOCATION_IS_IN_EXTRACTION);
    }
    else
    {
        SXMPoint point;
        point.lat = out->lat;
        point.lon = out->lon;
        if (wxtab_is_uid_in_collection(&point))
        {
            out->user_flag |= (SXM_LOCATION_IS_IN_COLLECTION | SXM_LOCATION_IS_IN_EXTRACTION);
        }
    }

    LEAVE_EXT("%s", sxm_sdk_format_result(SXM_E_OK));

    return SXM_E_OK;
}

/*****************************************************************************
 *
 * Function    :  wxtab_get_location_data
 *
 * Description :  Reading location data from preloaded state
 *
 *****************************************************************************/
static int wxtab_get_location_data(SXMWxTabLocation *out)
{
    byte state_idx, ppoi_flags;

    ENTER_EXT("out: %p", out);

    // 1 - need to check if we are in range
    if (service->ext->index >= service->ext->counter)
    {
        LEAVE_EXT("%s", sxm_sdk_format_result(SXM_E_NOENT));
        return SXM_E_NOENT;
    }

    // 2 - getting state
    state_idx = (byte)
        WXTAB_LOCINDEX_STATE(service->ext->locindex[service->ext->index]);
    out->state = service->db.ro.states[state_idx].state_id;

    // 3 - getting id
    out->id = WXTAB_UNIQID_CREATE(out->state,
        WXTAB_LOCINDEX_LOCID(service->ext->locindex[service->ext->index]));

    // 4 - setting distance
    out->distance = sxm_point_true_distance(
        service->ext->distance[service->ext->index]);
    BITSET(out->valid, SXM_WXTAB_LOCATION_DISTANCE_VALID);

    // 5 - getting DB data
    wxtab_read_location(service->db.ro.states[state_idx].state_data,
        WXTAB_LOCINDEX_LOCID(service->ext->locindex[service->ext->index]), out);

    // 6 - setting flags
    out->user_flag = (SXM_LOCATION_IS_IN_COLLECTION | SXM_LOCATION_IS_IN_EXTRACTION);
    if (wxtab_is_uid_ppoi(out->id, &ppoi_flags))
    {
        out->user_flag |= (ushort)(SXM_LOCATION_IS_IN_PPOIS | ppoi_flags);
    }

    LEAVE_EXT("%s", sxm_sdk_format_result(SXM_E_OK));

    return SXM_E_OK;
}

/**********************************************************************//**
 *
 * Reads and converts location data from database.
 *
 * \param[in]   state_data  Database state data.
 * \param[in]   locid       Location ID to be read from database.
 * \param[out]  out         Pointer where location data will be stored
 *
 ************************************************************************/
static void wxtab_read_location(WxTabDbState *state_data, int locid,
    SXMWxTabLocation *out)
{
    memcpy(out->name, state_data->locs[locid].name,
        sizeof(out->name));
    memcpy(out->icao, state_data->locs[locid].icao,
        sizeof(out->icao));
#if SXM_USE_FIX
    out->lat = state_data->locs[locid].lat;
    out->lon = state_data->locs[locid].lon;
#else
    out->lat = fix2float(state_data->locs[locid].lat);
    out->lon = fix2float(state_data->locs[locid].lon);
#endif

    // if distance flag is set, let's provide distance to icao
    if (ISBITSET(state_data->locs[locid].flags,
        WXTAB_LOCATION_FLAG_DISTANCE))
    {
#if SXM_USE_FIX
        out->icod = state_data->locs[locid].icao_dist;
#else
        out->icod = fix2float(state_data->locs[locid].icao_dist);
#endif
        out->valid |= (byte)(1 << SXM_WXTAB_LOCATION_ICOD_VALID);
    }
    else
    {
        out->valid &= (byte)(~(1 << SXM_WXTAB_LOCATION_ICOD_VALID));
    }

    return;
}

/*******************************************************************************
 *
 * Function    :  wxtab_get_au_item_by_order
 *
 * Description :  Returns AU item by its order
 *
 ********************************************************************************/
static WxTabAuCache * wxtab_get_au_item_by_order(WxTabAuData *au_data, int order)
{
    WxTabAuCache *result = NULL;
    int i;

    for (i = 0; i < WXTAB_STORED_AU_ITEMS_MAX; i++)
    {
        if (au_data->order[i] == order)
        {
            result = &au_data->au_item[i];
            break;
        }
    }

    return result;
}

/*******************************************************************************
* This is the Service Message handler.
* This function runs once the message has come to via the service's monitor
* queue. Possible messages include:
*
* #WXTAB_RFD_DONE - this indicates an RFD collection has taken place and all
* related data have been released.
*
* \param[in] msgType message type
* \param[in] msgSize message size
* \param[in] pData   Pointer to message data.
*
********************************************************************************/
void sxm_wxtab_msg_hander(uint msgType, uint msgSize, void *pData) {
    UNUSED_VAR(msgSize);
    UNUSED_VAR(pData);

    if (msgType == WXTAB_RFD_DONE) {
        /* Move back to idle state */
        service->rfd.state = WXTAB_RFD_STATE_IDLE;
    }
    else {
        DEBUG_API("Unknown message %u", msgType);
    }
}
