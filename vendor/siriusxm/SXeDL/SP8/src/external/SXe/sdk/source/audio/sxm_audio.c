/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************//**
 * \file sxm_audio.c
 * \author Leslie French (refactoring by Victor Abreu, advanced audio refactor by Eugene Lopatukhin)
 * \date 11/13/2013
 *
 * Implements the audio functionally
 ************************************************************************/
#include "sxm_build.h"

#if (!SXM_USE_GEN8)

#define DEBUG_TAG "audio"

#include "sxm_audio_internal.h"
#include "sxm_sxi.h"
#include "sxm_ir_defs.h"
#include "sxm_gz_defs.h"
#include "sxm_ts_defs.h"
#include "sxm_cs_defs.h"
#include "sxm_twn_defs.h"
#include "sxm_tm_defs.h"
#include "sxm_sf_defs.h"
#include <instantreplay/sxm_ir_incl.h>
#include <gamezone/sxm_gz_incl.h>
#include <tunescan/sxm_ts_incl.h>
#include <channelscan/sxm_cs_incl.h>
#include <tandwnow/sxm_twn_incl.h>
#include <tunemix/sxm_tm_incl.h>
#include <sportsflash/sxm_sf_incl.h>
#include <seek/sxm_seek_incl.h>
#include <hostplayback/sxm_hap_internal.h>
#include "sxm_audio_mode_tracker_incl.h"
#include "sxm_hla_audio_incl.h"
#include <util/sxm_callback_incl.h>
#include <util/sxm_noname_internal.h>
#include <util/sxm_audio_util_internal.h>
#include <sxm_cclogo.h>
#if (SXM_USE_WBMD && SXM_USE_WBMD_AUDIO)
    #include <wbmd/sxm_wbmd_internal.h>
    #include <util/sxm_retrofit.h>
#endif
#if SXM_USE_FWU
    #include <sxm_fwu.h>
#endif
#if SXM_USE_GMD
    #include <gmd/sxm_gmd_internal.h>
#endif

/*==========================> DEFINITION <====================================*/

/*==========================> MACROS <=========================================*/

/* Checks callback existence */
#define CALL_EXISTS(member) (service->acbs->member != NULL)

/* callback function call  */
#define CALL(member, type, param) (CALL_EXISTS(member) ? service->acbs->member(type, param) : (void)0)

#if SXM_USE_GMD
extern INT32 sxm_gmd_register_audio_callback(void (*callback)(int, int));
#endif

/*==========================> STATIC PARAMETERS <==============================*/

/*************************/
/* AUDIO SERVICE         */
/*************************/
static AudioService *service;

/** Thread attributes */
static const SXMThreadAttrs_t gThreadAttrs = { "sxi_audio", 0U, 0U};

/*************************/
/* AUDIO SERVICE STATUS  */
/*************************/
/* indicates whether the audio service is running or not */
static SXMStatus status = {SXM_SERVICE_STOPPED, SXM_SUBS_NONE};
/* Keeps the last error */
static SXMAudioErrno gAudioErrno;

static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;
static SXMMutex_t radiomutex = SXM_PAL_MUTEX_INITIALIZER;

#define IS_LEGACY_AUDIO_MODE()    (service ? (service->mode == LEGACY_AUDIO_MODE) : FALSE)
#define IS_RETROFIT_AUDIO_MODE()  (service ? (service->mode == RETROFIT_AUDIO_MODE) : FALSE)
#define IS_WBMD_AUDIO_MODE()      (service ? (service->mode == WBMD_AUDIO_MODE) : FALSE)


/*************************/
/* STATUS MONITOR ID     */
/*************************/
static byte smon[AUD_STATUS_MON_CNT] = { 
    SXI_MONITOR_SIGNAL_STATUS 
};


static byte smon_diag[AUD_STATUS_DIAG_MON_CNT] = { 
    SXI_MONITOR_SIGNAL_STATUS,
    SXI_MONITOR_ANTENNA_AIMING,
    SXI_MONITOR_DECODER_BITRATE,
    SXI_MONITOR_SIGNAL,
    SXI_MONITOR_OVERLAY_SIGNAL
};

/*************************/
/* FEATURE MONITOR ID    */
/*************************/
static byte fl[AUD_FEATURE_MON_CNT] = { 
    SXI_MONITOR_FEATURE_TIME,
    SXI_MONITOR_FEATURE_CHAN, 
    SXI_MONITOR_FEATURE_CAT,
    SXI_MONITOR_FEATURE_META, 
    SXI_MONITOR_FEATURE_IR_RECORD_META 
};

#if (SXM_USE_WBMD && SXM_USE_WBMD_AUDIO)

static byte flwbmd[] = {
    SXI_MONITOR_FEATURE_TIME,
    SXI_MONITOR_FEATURE_CHAN,
    SXI_MONITOR_FEATURE_META,
    SXI_MONITOR_FEATURE_IR_RECORD_META
};

#endif



/*************************/
/* GLOBAL EXT METADATA   */
/* IDLE MONITOR          */
/*************************/
static ushort gmis_idle_monitor[AUD_EXT_METADATA_GLOBAL_IDLE_MON_CNT] = {
    SXI_GMI_CHAN_METADATA_TABLE_VERSION,
    SXI_GMI_CHAN_METADATA_RECORD_COUNT,
    SXI_GMI_FEATURED_FAVORITES_TABLE_VERSION,
    SXI_GMI_FEATURED_FAVORITES_RECORD_COUNT,
    SXI_GMI_TRAFFIC_WEATHER_TABLE_VERSION,
    SXI_GMI_TRAFFIC_WEATHER_RECORD_COUNT, 
    SXI_GMI_SPORTS_TEAM_TABLE_VERSION,
    SXI_GMI_SPORTS_TEAM_RECORD_COUNT,
    SXI_GMI_SPORTS_LEAGUE_TABLE_VERSION,
    SXI_GMI_SPORTS_LEAGUE_RECORD_COUNT
};

/*************************/
/* GLOBAL EXT METADATA   */
/* COLLECTION MONITOR    */
/*************************/
static ushort gmis_collect_monitor[AUD_EXT_METADATA_GLOBAL_COLLECT_MON_CNT] = {
    SXI_GMI_CHAN_METADATA_TABLE_VERSION,
    SXI_GMI_CHAN_METADATA_RECORD_COUNT,
    SXI_GMI_FEATURED_FAVORITES_TABLE_VERSION,
    SXI_GMI_FEATURED_FAVORITES_RECORD_COUNT,
    SXI_GMI_FEATURED_FAVORITES_BANK_ORDER,
    SXI_GMI_FEATURED_FAVORITES_BANK_ID,
    SXI_GMI_FEATURED_FAVORITES_BANK_SEQUENCE,
    SXI_GMI_FEATURED_FAVORITES_BANK_TITLE_SHORT,
    SXI_GMI_FEATURED_FAVORITES_BANK_TITLE_LONG,
    SXI_GMI_FEATURED_FAVORITES_BANK_TITLE_VERBOSE,
    SXI_GMI_FEATURED_FAVORITES_BANK_DESCRIPTION,
    SXI_GMI_FEATURED_FAVORITES_BANK_PURPOSE,
    SXI_GMI_FEATURED_FAVORITES_BANK_ARRANGEMENT1,
    SXI_GMI_FEATURED_FAVORITES_BANK_ARRANGEMENT2,
    SXI_GMI_FEATURED_FAVORITES_BANK_ARRANGEMENT3,
    SXI_GMI_FEATURED_FAVORITES_BANK_ARRANGEMENT4,
    SXI_GMI_TRAFFIC_WEATHER_TABLE_VERSION,
    SXI_GMI_TRAFFIC_WEATHER_RECORD_COUNT,
    SXI_GMI_TRAFFIC_WEATHER_ID,
    SXI_GMI_TRAFFIC_WEATHER_ABBREVIATION,
    SXI_GMI_TRAFFIC_WEATHER_NAME,
    SXI_GMI_SPORTS_TEAM_TABLE_VERSION,
    SXI_GMI_SPORTS_TEAM_RECORD_COUNT,
    SXI_GMI_SPORTS_TEAM_ID,
    SXI_GMI_SPORTS_TEAM_ABBREVIATION,
    SXI_GMI_SPORTS_TEAM_NAME,
    SXI_GMI_SPORTS_TEAM_NICKNAME,
    SXI_GMI_SPORTS_TEAM_LEAGUE_ID,
    SXI_GMI_SPORTS_TEAM_TIER_LIST,
    SXI_GMI_SPORTS_LEAGUE_TABLE_VERSION,
    SXI_GMI_SPORTS_LEAGUE_RECORD_COUNT,
    SXI_GMI_SPORTS_LEAGUE_ID,
    SXI_GMI_SPORTS_LEAGUE_SHORT_NAME,
    SXI_GMI_SPORTS_LEAGUE_LONG_NAME,
    SXI_GMI_SPORTS_LEAGUE_TYPE,
    SXI_GMI_SPORTS_LEAGUE_SF_ENABLED,
    SXI_GMI_SPORTS_LEAGUE_SF_TIERS
};


/*************************/
/* GLOBAL EXT METADATA   */
/* GMD MONITOR           */
/*************************/
#if SXM_USE_GMD
static ushort gmis_gmd_monitor[AUD_EXT_METADATA_GLOBAL_COLLECT_GMD_CNT] = {
    SXI_GMI_CHAN_METADATA_TABLE_VERSION,
    SXI_GMI_CHAN_METADATA_RECORD_COUNT
};
#endif


/*************************/
/* CHANNEL EXT METADATA  */
/*************************/
static ushort cmis[AUD_EXT_METADATA_CHANNEL_MON_CNT] = {
    SXI_CMI_CHAN_SHORT_DESCRIPTION, 
    SXI_CMI_CHAN_LONG_DESCRIPTION,
    SXI_CMI_SIMILAR_CHAN_LIST, 
    SXI_CMI_CHAN_LIST_ORDER,
    SXI_CMI_PLAY_ON_SELECT, 
    SXI_CMI_CHANNEL_CONTENT_TYPE
};


/*************************/
/* TRACK EXT METADATA    */
/*************************/
static ushort tmis[] = {
    SXI_TMI_SONG_ID,
    SXI_TMI_ARTIST_ID, 
    SXI_TMI_SPORT_LEAGUE_BROADCAST_ID,
    SXI_TMI_SPORT_TEAM_BROADCAST_ID, 
    SXI_TMI_TRAFFIC_CITY_ID,
    SXI_TMI_ALBUM_NAME,
    SXI_TMI_SPORTS_BROADCAST_BIAS,
    SXI_TMI_CONTENT_INFO,
    SXI_TMI_SHOW_ID
};

#if (SXM_USE_WBMD && SXM_USE_WBMD_AUDIO)
/*************************/
/* TRACK EXT METADATA for WBMD   */
/*************************/
static ushort tmiswbmd[] = {
    SXI_TMI_SPORT_LEAGUE_BROADCAST_ID,
    SXI_TMI_SPORT_TEAM_BROADCAST_ID,
    SXI_TMI_SPORTS_BROADCAST_BIAS,
};
#endif
/*************************/
/* AUDIO SERVICE RUNNING */
/* STATE                 */
/*************************/
static int going = 0;

/*************************/
/* EXT METADATA          */
/* COLLECTION STATUS     */
/*************************/
static int global_mon_status = AUD_GLOBAL_MON_IDLE_STATUS;
static int chanext_mon_status = AUD_CHANEXT_MON_IDLE_STATUS;


/*************************/
/* TUNED CHANNEL         */
/*************************/
static int last_tune = SXM_SID_UNDEFINED;

/*************************/
/* LAST SOUND            */
/*************************/
static SXMAudioSoundObject sound;

/*************************/
/* HELPER FUNCTIONS      */
/*************************/
static BOOL sxm_audio_is_channel_ok_to_browse(UINT16 sid , UINT8 overrides);
static BOOL sxm_audio_get_browse_content_for_sid(UINT16 sid, UINT8 catId, UINT8 overrides, SXMAudioContentObject *ret);
static void sxm_audio_reset(void);

#define IS_SUPPORTED_AUDIO_API_IMPL(name) ((service->pimpl != NULL) && (service->pimpl->name != NULL))
#define CALL_AUDIO_IMPL(name,...) (IS_SUPPORTED_AUDIO_API_IMPL(name) ? service->pimpl->name(__VA_ARGS__) : SXM_E_UNSUPPORTED)
#define CALL_AUDIO_IMPL_LOG(rc, name, ...)  if (IS_SUPPORTED_AUDIO_API_IMPL(name)) { \
                                                rc = service->pimpl->name(__VA_ARGS__);  \
                                            } else { \
                                                WARN_API("Unsupported Audio API ("#name")"); \
                                                rc = SXM_E_UNSUPPORTED; \
                                            }

static int sxm_audio_chan_ext_metadata_collect_stop(void) {

    int chanext_collect_status;
    int rc;

    rc = sxm_sxi_global_chan_ext_metadata_collect_stop(&chanext_collect_status);
    if (SXM_E_OK == rc) {
        DEBUG_PKT("Finish channel extended metadata collection");
        /* do not disable extended metadata monitor, it will continue collecting channel metadata in background */
        sxm_audio_do_callback_ext_metadata();
    }

    return rc;
}

/* ======== Internal Audio Callbacks ======= */

static void audio_sxi_callback_error(int t, int v)
{
    UNUSED_VAR(t);
    UNUSED_VAR(v);

    ERROR_PKT("(i: %d, v: %d)", t, v);

    sxm_audio_reset();
}

static void audio_sxi_callback_radio(int t, int v)
{
    UNUSED_VAR(t);
    UNUSED_VAR(v);

    LOCK(radiomutex);
    service->radio |= SXM_AUDIO_RADIO_RADIO;
    UNLOCK(radiomutex);
}

static void audio_sxi_callback_package(int t, int v)
{
    ushort param;

    UNUSED_VAR(t);
    UNUSED_VAR(v);

    LOCK(radiomutex);
    param = service->radio |= SXM_AUDIO_RADIO_PACKAGE;
    UNLOCK(radiomutex);
    CALL(radio, SXM_AUDIO_CALLBACK_RADIO, param);
}

static void audio_sxi_callback_subs(int t, int v)
{
    ushort param;

    UNUSED_VAR(t);
    UNUSED_VAR(v);

    LOCK(radiomutex);
    param = service->radio |= SXM_AUDIO_RADIO_SUBS;
    UNLOCK(radiomutex);
    CALL(radio, SXM_AUDIO_CALLBACK_RADIO, param);
}

static void audio_sxi_callback_time(int t, int v)
{
    ushort param;
    int chanext_collect_status;

    UNUSED_VAR(t);
    UNUSED_VAR(v);

    LOCK(radiomutex);
    param = service->radio |= SXM_AUDIO_RADIO_TIME;
    UNLOCK(radiomutex);
    CALL(radio, SXM_AUDIO_CALLBACK_RADIO, param);

    if (IS_LEGACY_AUDIO_MODE() &&
        sxm_sxi_global_chan_ext_metadata_collect_status(&chanext_collect_status) == SXM_E_OK &&
        chanext_collect_status ==  EXT_METADATA_STOP_REQ) {

        sxm_audio_chan_ext_metadata_collect_stop();
    }
}

static void audio_sxi_callback_smon(int t, int v)
{
    ushort param;

    UNUSED_VAR(t);
    /* only support signal-strength */
    if ((v == SXI_MONITOR_SIGNAL_STATUS) || (v == SXI_MONITOR_ANTENNA_AIMING) ||
        (v == SXI_MONITOR_DECODER_BITRATE) || (v == SXI_MONITOR_SIGNAL) ||
        (v == SXI_MONITOR_OVERLAY_SIGNAL) || (v == SXI_MONITOR_MODULE_VERSION)) {
        LOCK(radiomutex);
        param = service->radio |= SXM_AUDIO_RADIO_SIGNAL;
        UNLOCK(radiomutex);
        CALL(radio, SXM_AUDIO_CALLBACK_RADIO, param);
    } else {
        CALL(low, SXM_AUDIO_CALLBACK_SMON, v);
    }
}

static void audio_sxi_callback_event(int t, int v)
{
    ushort param;

    UNUSED_VAR(t);
    UNUSED_VAR(v);

    LOCK(radiomutex);
    param = service->radio |= SXM_AUDIO_RADIO_EVENT;
    UNLOCK(radiomutex);
    CALL(radio, SXM_AUDIO_CALLBACK_RADIO, param);
}

static void audio_sxi_callback_display(int t, int v)
{
    ushort param;

    UNUSED_VAR(t);
    UNUSED_VAR(v);

    LOCK(radiomutex);
    param = service->radio |= SXM_AUDIO_RADIO_DISPLAY;
    UNLOCK(radiomutex);
    CALL(radio, SXM_AUDIO_CALLBACK_RADIO, param);
}

void audio_sxi_callback_channel(int t, int v)
{
    AUDIO_SERVICE_MODE callback_audio_mode = (AUDIO_SERVICE_MODE)t;
    int sid = SXM_SXI_CHANNEL_UNPACK_SID(v);
    int action = SXM_SXI_CHANNEL_UNPACK_ACTION(v);
    int chanext_collect_status;

#if SXM_USE_WBMD_AUDIO
    SXM_WBMD_CHANNEL_ENTRY ch;
#endif

    if (SXM_SXI_CHANNEL_LINEUP == action) {
        BITSET(service->lineupCompleted, callback_audio_mode);
#if SXM_USE_WBMD_AUDIO
        /* in Retrofit audio mode we have to wait for legacy channel lineup is completed
           to prevent the cases when channel attributes (delivered via indications) are
           not received yet which would cause the channel to be assumed as not available */
        if (IS_RETROFIT_AUDIO_MODE() &&
            (!ISBITSET(service->lineupCompleted, LEGACY_AUDIO_MODE) || !ISBITSET(service->lineupCompleted, service->mode))) {
            /* lineup is not completed yet */
            return;
        }
    } else if (service->mode != callback_audio_mode) {
        /* block callbacks inappropriate for current audio mode
           except 'channel modified' and 'channel added' ones because
           some channel attributes go via ChanInfoInd only */
         if (action == SXM_SXI_CHANNEL_ADDED) {
             action = SXM_SXI_CHANNEL_UDPATED;
         } else if (action != SXM_SXI_CHANNEL_UDPATED) {
                return;
         } 

         if (SXM_E_OK != sxm_wbmd_ch_entry_extract_sid((UINT16)sid, &ch)) {
             return;
         }

#endif
    }

    if (sid == last_tune) {
        CALL(navigation, SXM_AUDIO_CALLBACK_CURRENT, sid);
    }
    if (sid < MAX_AUDIO_CHAN) {
        int ver = -1;
        if (CALL_EXISTS(lineup)) {

            switch (action) {
                case SXM_SXI_CHANNEL_ADDED:
                    CALL(lineup, SXM_AUDIO_CALLBACK_CHANNEL_ADDED, sid);
                    break;
                case SXM_SXI_CHANNEL_REMOVED:
                    CALL(lineup, SXM_AUDIO_CALLBACK_CHANNEL_REMOVED, sid);
                    break;
                case SXM_SXI_CHANNEL_UDPATED:
                    CALL(lineup, SXM_AUDIO_CALLBACK_CHANNEL_MODIFY, sid);
                    break;
                case SXM_SXI_CHANNEL_LINEUP:
                    CALL(lineup, SXM_AUDIO_CALLBACK_CHANNEL_LINEUP, 0);
                    break;
                case SXM_SXI_CHANNEL_UNKNOWN:
                    break;
            }
        }
        else {
            CALL(navigation, SXM_AUDIO_CALLBACK_OTHER, sid);
        }

        if (IS_LEGACY_AUDIO_MODE() &&
            sxm_sxi_global_chan_ext_metadata_collect_status(&chanext_collect_status) == SXM_E_OK &&
            chanext_collect_status == EXT_METADATA_STOP_REQ) {

            sxm_audio_chan_ext_metadata_collect_stop();

        } else if ((action == SXM_SXI_CHANNEL_LINEUP) && (CALL_AUDIO_IMPL(extract_chmeta_ver, &ver) == SXM_E_OK)) {

            /* EXT Metadata can be collected before lineup complete. Notify app if needed */
            CALL(navigation, SXM_AUDIO_CALLBACK_EXT_METADATA, ver);
        }
    }
}

static void audio_wbmd_ch_table_update(int t, int v) {

    UNUSED_VAR(t);
    UNUSED_VAR(v);
#if (SXM_USE_WBMD && SXM_USE_WBMD_AUDIO)
    BITSET(service->lineupCompleted, WBMD_AUDIO_MODE);
    if (CALL_EXISTS(lineup)) {
        CALL(lineup, SXM_AUDIO_CALLBACK_CHANNEL_LINEUP_UPDATE_WBMD, 0);
    }
#endif
    return;
}

void sxm_audio_do_callback_wbmd_ch_table_update(void) {
    int t = 0, p = 0;

    /* Be sure callback will be called from audio thread */
    audio_ring_post(audio_wbmd_ch_table_update, t, p);
    return;
}

static void audio_wbmd_ch_table_update_partial(int t, int v) {

    UNUSED_VAR(t);
    UNUSED_VAR(v);
#if (SXM_USE_WBMD && SXM_USE_WBMD_AUDIO)
    if (CALL_EXISTS(lineup)) {
        CALL(lineup, SXM_AUDIO_CALLBACK_CHANNEL_LINEUP_PARTIAL_UPDATE_WBMD, 0);
    }
#endif
    return;
}

void sxm_audio_do_callback_wbmd_ch_table_update_partial(void) {
    int t = 0, p = 0;

    /* Be sure callback will be called from audio thread */
    audio_ring_post(audio_wbmd_ch_table_update_partial, t, p);
    return;
}

void sxm_audio_do_callback_ext_metadata(void) {
    int version = -1;
    if ((audio_is_lineup_completed() == TRUE) && (CALL_AUDIO_IMPL(extract_chmeta_ver, &version) == SXM_E_OK)) {
        CALL(navigation, SXM_AUDIO_CALLBACK_EXT_METADATA, version);
    }
    return;
}

void audio_sxi_callback_ext_channel(int t, int v)
{
    int chanext_collect_status;

    UNUSED_VAR(t);

    /******************************************/
    /* CHANNEL EXTENDED METADATA TABLE        */
    /* COLLECTION STATUS (STOP)               */
    /******************************************/
    /* check if a new channel extended metadata table collection is completed  */
    if (IS_LEGACY_AUDIO_MODE() &&
        sxm_sxi_global_chan_ext_metadata_collect_status(&chanext_collect_status) == SXM_E_OK &&
        chanext_collect_status == EXT_METADATA_STOP_REQ)
    {
        sxm_audio_chan_ext_metadata_collect_stop();
    }

    /* inform the applicaiton of new extended metadata */
    if (v == last_tune) {
            CALL(navigation, SXM_AUDIO_CALLBACK_EXT_CURRENT, v);
    } else {
            CALL(navigation, SXM_AUDIO_CALLBACK_EXT_OTHER, v);
    }
}

void audio_sxi_callback_category(int t, int v)
{
    UNUSED_VAR(t);

    CALL(navigation, SXM_AUDIO_CALLBACK_CATEGORY, v);
}

static void audio_sxi_callback_tune(int t, int v)
{
    ushort indcode;

    UNUSED_VAR(t);

    /* need to check if channel tune actually took place. If not don't fire off callback */
    if ((sxm_sxi_extract_tune_code(&indcode) == SXM_E_OK) &&
        (indcode == IC_NOMINAL) &&
        ((v >= 0) && (v < MAX_AUDIO_CHAN))) {
            last_tune = v;
            service->sid[v] |= SXM_AUDIO_CONTENT_CHANNEL;
            CALL(content, SXM_AUDIO_CALLBACK_CURRENT, v);
#if (SXM_USE_WBMD)
            /* special case for WBMD channel 0, force MRef trigger
               for Radio ID */
            if (v == 0) {
                sxm_wbmd_send_message(NULL, 0, WBMD_CH0_TRIGGER_MSG);
            }
#endif
    }
}

void audio_sxi_callback_pad(int t, int v)
{
    UNUSED_VAR(t);

    if ((v >= 0) && (v < MAX_AUDIO_CHAN)) {
        service->sid[v] |= SXM_AUDIO_CONTENT_PAD;
        if(v == last_tune) {
            CALL(content, SXM_AUDIO_CALLBACK_CURRENT, v);
        } else {
            CALL(content, SXM_AUDIO_CALLBACK_OTHER, v);
        }
    }
}

static void audio_sxi_callback_global(int t, int v)
{
#if SXM_USE_GMD
    /* for WBMD GEN7.5, use the global data services */
    int gmd_service_status;
    if ((gmd_service_status = sxm_gmd_service_status()) != SXM_SERVICE_OK)
#endif
    {
        typedef struct
        {
            const char * name;
            int(*start)(int*);
            int(*stop)(int*);
            int(*get_status)(int*);
            int(*get_version)(int*);
            int cbtype;
        } collection_type;

        static const collection_type collections[] = {
            { "league", sxm_sxi_global_league_collect_start, sxm_sxi_global_league_collect_stop,
            sxm_sxi_global_league_collect_status, sxm_sxi_global_league_version, SXM_AUDIO_CALLBACK_SPORT_LEAGUE },

            { "team", sxm_sxi_global_team_collect_start, sxm_sxi_global_team_collect_stop,
            sxm_sxi_global_team_collect_status, sxm_sxi_global_team_version, SXM_AUDIO_CALLBACK_SPORT_TEAM },

            { "traffic/weather", sxm_sxi_global_traffic_collect_start, sxm_sxi_global_traffic_collect_stop,
            sxm_sxi_global_traffic_collect_status, sxm_sxi_global_traffic_version, SXM_AUDIO_CALLBACK_TRAFFIC },

            { "preset (featured favorite)", sxm_sxi_global_preset_collect_start, sxm_sxi_global_preset_collect_stop,
            sxm_sxi_global_preset_collect_status, sxm_sxi_global_preset_version, SXM_AUDIO_CALLBACK_PRESET }
        };

        typedef struct
        {
            int status;
            int ver;
        } collect_info;

        collect_info info[ARRAY_SIZE(collections)];

        BOOL collecting = FALSE;
        BOOL idle = TRUE;
        size_t i;

        UNUSED_VAR(v);
        UNUSED_VAR(t);

        for (i = 0; i < ARRAY_SIZE(collections); i++) {

            const collection_type * col = &collections[i];
            collect_info * inf = &info[i];

            if (col->get_status(&inf->status) == SXM_E_OK) {
                if (inf->status == EXT_METADATA_START_REQ) {
                    DEBUG_PKT("Starting %s table collection", col->name);
                    col->start(&inf->status);
                }
                if (inf->status == EXT_METADATA_STOP_REQ) {
                    DEBUG_PKT("Finish %s table collection", col->name);
                    col->stop(&inf->status);
                    if (col->get_version(&inf->ver) == SXM_E_OK) {
                        CALL(navigation, col->cbtype, inf->ver);
                    }
                }
                collecting = collecting || (EXT_METADATA_COLLECTING == inf->status);
                idle = idle && (EXT_METADATA_IDLE == inf->status);
                DEBUG_PKT("%s = %d", col->name, inf->status);
            }
        }

        /* TRANSITION (IDLE TO COLLECT or COLLECT TO IDLE) */
        if (global_mon_status == AUD_GLOBAL_MON_IDLE_STATUS) {
            if (collecting) {
                DEBUG_PKT("\n\nENTERING COLLECT COLLECT COLLECT COLLECT\n");
                sxm_sxi_extmon(SXI_EXT_GLOBAL_MON, SXI_MONITOR_DISABLED, AUD_EXT_METADATA_GLOBAL_IDLE_MON_CNT, gmis_idle_monitor);
                sxm_sxi_extmon(SXI_EXT_GLOBAL_MON, SXI_MONITOR_ENABLED, AUD_EXT_METADATA_GLOBAL_COLLECT_MON_CNT, gmis_collect_monitor);
                global_mon_status = AUD_GLOBAL_MON_COLLECT_STATUS;
            }
        } else if (global_mon_status == AUD_GLOBAL_MON_COLLECT_STATUS) {
            if (idle) {
                DEBUG_PKT("\n\nRETURNING BACK TO IDLE IDLE IDLE IDLE IDLE\n");
                sxm_sxi_extmon(SXI_EXT_GLOBAL_MON, SXI_MONITOR_DISABLED, AUD_EXT_METADATA_GLOBAL_COLLECT_MON_CNT, gmis_collect_monitor);
                sxm_sxi_extmon(SXI_EXT_GLOBAL_MON, SXI_MONITOR_ENABLED, AUD_EXT_METADATA_GLOBAL_IDLE_MON_CNT, gmis_idle_monitor);
                global_mon_status = AUD_GLOBAL_MON_IDLE_STATUS;
            }
        }
    }

    {
        int st;

        /* CHANNEL EXTENDED METADATA TABLE COLLECTION STATUS (START ONLY) */
        if (sxm_sxi_global_chan_ext_metadata_collect_status(&st) == SXM_E_OK && st == EXT_METADATA_START_REQ) {
            if (sxm_sxi_global_chan_ext_metadata_collect_start(&st) == SXM_E_OK) {
                DEBUG_PKT("Start channel extended metadata collection");

                if (chanext_mon_status != AUD_CHANEXT_MON_IDLE_STATUS) {
                    /* monitor already enabled, disable it to be sure that metadata table is re-collected completely */
                    sxm_sxi_extmon(SXI_EXT_CHAN_MON_ALL, SXI_MONITOR_DISABLED, AUD_EXT_METADATA_CHANNEL_MON_CNT, cmis);
                }
                sxm_sxi_extmon(SXI_EXT_CHAN_MON_ALL, SXI_MONITOR_ENABLED, AUD_EXT_METADATA_CHANNEL_MON_CNT, cmis);
                chanext_mon_status = AUD_CHANEXT_MON_COLLECT_STATUS;
            }
        }
    }
}

static void audio_sxi_callback_auth(int t, int v) {
    CALL(auth, t, v);
}

void audio_sxi_callback_low(int t, int v) {
    CALL(low, t, v);
}

/*******************************************************************************//**
 * Checks if lineup for current audio mode has been already completed.
 *
 * \param    None
 *
 * \return TRUE if lineup has been completed
 **********************************************************************************/
BOOL audio_is_lineup_completed(void) {
    BOOL rc = FALSE;
    if (service != NULL) {
        if (IS_RETROFIT_AUDIO_MODE()) {
            rc = (ISBITSET(service->lineupCompleted, LEGACY_AUDIO_MODE) && ISBITSET(service->lineupCompleted, service->mode))
                    ? TRUE : FALSE;
        } else {
            rc = ISBITSET(service->lineupCompleted, service->mode) ? TRUE : FALSE;
        }
    }
    return rc;
}

static void audio_sxi_callback(int t, int v) {

    switch (t) {
        case SXM_SXI_CALLBACK_ERROR:
            audio_sxi_callback_error(0, v);
            break;
        case SXM_SXI_CALLBACK_RADIO:
            audio_sxi_callback_radio(0, v);
            break;
        case SXM_SXI_CALLBACK_PACKAGE:
            audio_sxi_callback_package(0, v);
            break;
        case SXM_SXI_CALLBACK_SUBS:
            audio_sxi_callback_subs(0, v);
            break;
        case SXM_SXI_CALLBACK_TIME:
            audio_sxi_callback_time(0, v);
            break;
        case SXM_SXI_CALLBACK_SMON:
            audio_sxi_callback_smon(0, v);
            break;
        case SXM_SXI_CALLBACK_EVENT:
            audio_sxi_callback_event(0, v);
            break;
        case SXM_SXI_CALLBACK_DISPLAY:
            audio_sxi_callback_display(0, v);
            break;
        case SXM_SXI_CALLBACK_CHANNEL:
            audio_sxi_callback_channel(LEGACY_AUDIO_MODE, v);
            break;
        case SXM_SXI_CALLBACK_CATEGORY:
            audio_sxi_callback_category(LEGACY_AUDIO_MODE, v);
            break;
        case SXM_SXI_CALLBACK_TUNE:
            audio_sxi_callback_tune(0, v);
            break;
        case SXM_SXI_CALLBACK_PAD:
            audio_sxi_callback_pad(LEGACY_AUDIO_MODE, v);
            break;
        case SXM_SXI_CALLBACK_LOOKAHEAD:
            audio_sxi_callback_low(SXM_AUDIO_CALLBACK_LOOKAHEAD, v);
            break;
        case SXM_SXI_CALLBACK_GLOBAL:
            audio_sxi_callback_global(0, v);
            break;
        case SXM_SXI_CALLBACK_DEBUG:
            audio_sxi_callback_low(SXM_AUDIO_CALLBACK_DEBUG, v);
            break;
        case SXM_SXI_CALLBACK_MEMORY:
            audio_sxi_callback_low(SXM_AUDIO_CALLBACK_MEMORY, v);
            break;
        case SXM_SXI_CALLBACK_FA:
            audio_sxi_callback_low(SXM_AUDIO_CALLBACK_FA, v);
            break;
        case SXM_SXI_CALLBACK_BROWSE:
            audio_sxi_callback_low(SXM_AUDIO_CALLBACK_BROWSE, v);
            break;
        case SXM_SXI_CALLBACK_EXT_CHANNEL:
            audio_sxi_callback_ext_channel(LEGACY_AUDIO_MODE, v);
            break;
        case SXM_SXI_CALLBACK_IPDEVAUTH:
            audio_sxi_callback_auth(SXM_AUDIO_CALLBACK_IPDEVAUTH, v);
            break;
        case SXM_SXI_CALLBACK_CMD_TIMEOUT:
            audio_sxi_callback_low(SXM_AUDIO_CALLBACK_CMD_TIMEOUT, v);
            break;
        case SXM_SXI_CALLBACK_AUTHSTATE:
            audio_sxi_callback_auth(SXM_AUDIO_CALLBACK_AUTHSTATE, v);
            break;
        default:
            /* not processed */
            break;
    }
}

#if SXM_USE_GMD
static void audio_gmd_callback(int t, int v) {
    int st;
    int ver;
    UNUSED_VAR(t);
    switch (v) {
        /******************************************/
        /* GMD STARTED                            */
        /* GMD DATA SERVICE NOTIFICATION          */
        /******************************************/
        case GMD_EVENT_SERVICE_START:
            /* stop collecting all SXI global data */
            sxm_sxi_extmon(SXI_EXT_GLOBAL_MON, SXI_MONITOR_DISABLED, AUD_EXT_METADATA_GLOBAL_COLLECT_MON_CNT, gmis_collect_monitor);
            sxm_sxi_global_league_collect_stop(&st);
            sxm_sxi_global_team_collect_stop(&st);
            sxm_sxi_global_traffic_collect_stop(&st);
            sxm_sxi_global_preset_collect_stop(&st);

            /* enable GMD state */
            sxm_sxi_extmon(SXI_EXT_GLOBAL_MON, SXI_MONITOR_ENABLED, AUD_EXT_METADATA_GLOBAL_COLLECT_GMD_CNT, gmis_gmd_monitor);
            global_mon_status = AUD_GLOBAL_MON_GMD_COLLECT_STATUS;
            break;

        /******************************************/
        /* LEAGUE TABLE                           */
        /* GMD DATA SERVICE NOTIFICATION          */
        /******************************************/
        case GMD_EVENT_SPORT_LEAGUE_NEW_VER:
            sxm_gmd_table_begin();
            if (sxm_gmd_league_version_extract(&ver) == SXM_E_OK) {
                /* report the new league table version to application */
                CALL(navigation, SXM_AUDIO_CALLBACK_SPORT_LEAGUE, ver);
            }
            sxm_gmd_table_end();
            break;
        /******************************************/
        /* TEAM TABLE                             */
        /* GMD DATA SERVICE NOTIFICATION          */
        /******************************************/
        case GMD_EVENT_SPORT_TEAM_NEW_VER:
            sxm_gmd_table_begin();
            if (sxm_gmd_team_version_extract(&ver) == SXM_E_OK) {
                /* report the new team table version to application */
                CALL(navigation, SXM_AUDIO_CALLBACK_SPORT_TEAM, ver);
            }
            sxm_gmd_table_end();
            break;
        /******************************************/
        /* TRAFFIC/WEATHER TABLE                  */
        /* GMD DATA SERVICE NOTIFICATION          */
        /******************************************/
        case GMD_EVENT_SPORT_TRAFFIC_NEW_VER:
            sxm_gmd_table_begin();
            if (sxm_gmd_traffic_version_extract(&ver) == SXM_E_OK) {
                /* report the new traffic table version to application */
                CALL(navigation, SXM_AUDIO_CALLBACK_TRAFFIC, ver);
            }
            sxm_gmd_table_end();
            break;
        /******************************************/
        /* PRESET (FAVORITE FEATURED) TABLE       */
        /* GMD DATA SERVICE NOTIFICATION          */
        /******************************************/
        case GMD_EVENT_PRESET_NEW_VER:
            sxm_gmd_table_begin();
            if (sxm_gmd_preset_version_extract(&ver) == SXM_E_OK) {
                /* report the new preset table version to application */
                CALL(navigation, SXM_AUDIO_CALLBACK_PRESET, ver);
            }
            sxm_gmd_table_end();
            break;
        /******************************************/
        /* GMD STOPPED                            */
        /* GMD DATA SERVICE NOTIFICATION          */
        /******************************************/
        case GMD_EVENT_SERVICE_STOP:
            /* disable GMD state */
            sxm_sxi_extmon(SXI_EXT_GLOBAL_MON, SXI_MONITOR_DISABLED, AUD_EXT_METADATA_GLOBAL_COLLECT_GMD_CNT, gmis_gmd_monitor);

            /* enter the global metadata idle state */
            sxm_sxi_extmon(SXI_EXT_GLOBAL_MON, SXI_MONITOR_ENABLED, AUD_EXT_METADATA_GLOBAL_IDLE_MON_CNT, gmis_idle_monitor);
            global_mon_status = AUD_GLOBAL_MON_IDLE_STATUS;
            break;

        default:
            break;
    }
}
#endif

/*******************************************************************************
 *
 * Function    :  audio_ring_read
 *
 * Description :  Reads the next event from the ring buffer.
 *
 *
 * Parameters  : ev EventRing with current event 
 *
 * Returns     :  None
 *
 *******************************************************************************/
static void audio_ring_read(EventRing *ev) {
    *ev = service->ring[service->b_rp];

    /* next event for processing */
    service->b_rp = (service->b_rp + 1) % AUD_RING_BUFFER_SIZE;
}

/*******************************************************************************
 *
 * Function    :  audio_ring_write
 *
 * Description :  Posts new event to the ring buffer.
 *
 *
 * Parameters  : sender - event sender
 *             : type   - event type
 *             : param  - event parameter
 *
 * Returns     :  None
 *
 *******************************************************************************/
static void audio_ring_write(SXMAudioCallback callback, int type, int param) {
    if (service->b_rp == ((service->b_wp + 1) % AUD_RING_BUFFER_SIZE)) {
        EventRing ev;
        audio_ring_read(&ev);

        PLOG_PKT("Audio Ring Buffer overflow detected "
            "drop{%p, %d, %d} for new{%p, %d, %d}",
            ev.callback, ev.type, ev.param, callback, type, param);
    }

    service->ring[service->b_wp].callback = callback;
    service->ring[service->b_wp].type   = type;
    service->ring[service->b_wp].param  = param;

    /* next available instance in the ring buffer */
    service->b_wp = (service->b_wp + 1) % AUD_RING_BUFFER_SIZE;
}

void audio_ring_post(SXMAudioCallback callback, int type, int param) {
    /* Collect messages even if service thread is not running.
       Such messages will be processed as soon as the thread is started */
    if (service) {
        LOCK(service->ring_mutex);
        audio_ring_write(callback, type, param);
        UNLOCK(service->ring_mutex);
        sxm_sem_post(&service->semvar);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_audio_reset
 *
 * Description : The purpose of this function is to reset or abort the audio services
 *               due to a error in either link layer or SXI layer or etc
 *
 * Parameters  :
 *
 *
 * Returns     :  None
 *
 *
 *******************************************************************************/

static void sxm_audio_reset(void) {

    void (*cb)(int, int) = NULL;
    int service_temp;

    LOCK(apimutex);

    if (going != 0) {
        going = 0;

        /* get the current status of the service. It is needed due to */
        /* call below to sxm_audio_abort() may change it */
        service_temp = status.service;

        /* get the callback for error before aborting the audio layer */
        if (NULL != service) {
            
            cb = service->callback;

           /* service thread has to be detached because it cannot join itself */
           sxm_thread_detach(service->pid);
        }

        UNLOCK(apimutex);

        /* Since an ERROR like a "link loss" was detected, then to abort the audio thread */
        sxm_audio_abort();

        /* Is there a callback ? */
        if ((service_temp == SXM_SERVICE_OK) && (NULL != cb)) {
            /* inform the application of an error and the need to reset the SXe */
            cb(SXM_CALLBACK_ERROR, SXM_E_RESET);
        }

    }
    else {
        UNLOCK(apimutex);
    }

}

/*******************************************************************************
 *
 * Function    :  sxm_audio_thread
 *
 * Description : The sole purpose of this thread is to run audio callbacks into
 *               the user application It ensures that the user never makes SXi
 *               calls while running on the SXi thread
 *
 *
 * Parameters  : dummy -     not used
 *
 *
 * Returns     :  None
 *
 *
 *******************************************************************************/

static void sxm_audio_thread(ptr dummy) {

    /* prevent compiler warning */
    (void)dummy;

    /* start processing audio callback while the audio service is running */
    while (going) {
        /* wait for a request to invoke an audio service callback */
        sxm_sem_wait(&service->semvar);

        /* Is the audio service still running ? */
        /* Is there an event in the ring buffer to invoke a call back ? */
        while (going && service->b_rp != service->b_wp) {

            EventRing ev;

            /* YES - then is event in the ring buffer to process */
            LOCK(service->ring_mutex);
            audio_ring_read(&ev);
            UNLOCK(service->ring_mutex);

            if (status.service != SXM_SERVICE_STOPPING) {
                ev.callback(ev.type, ev.param);
            }
        }
    }

    return;
}

/*******************************************************************************
 *
 * Function    :  sxi_callback
 *
 * Description : it is called from the SXi thread, so it posts the event
 *               into the audio thread and returns (quickly). The event posts are mainly
 *               notification of SXI message receptions by the host (this micro)
 *
 * Parameters  : type -      callback type.
 *               param -     callback parameter
 *
 *
 * Returns     :  None
 *
 *
 *******************************************************************************/

static void sxi_callback(int type, int param) {
    audio_ring_post(audio_sxi_callback, type, param);
}

#if SXM_USE_GMD
/*******************************************************************************
 *
 * Function    :  gmd_callback
 *
 * Description : it is called from the GMD service thread, so it posts the event
 *               into the audio thread and returns (quickly).
 *
 * Parameters  : type -      callback type.
 *               param -     callback parameter
 *
 *
 * Returns     :  None
 *
 *
 *******************************************************************************/

static void gmd_callback(int type, int param) {
    audio_ring_post(audio_gmd_callback, type, param);
}
#endif

/*******************************************************************************
 *
 * Function    :  create_service
 *
 * Description : This function creates the audio service.
 *
 * Parameters  : callback -  a user-supplied routine that will receive audio event indications
 *               cbs      -  a pointer to a list of custom callbacks.
 *               debugLevel    -  the debug level for the audio module.
 *
 *
 * Returns     : status  -   See Core audio documentation
 *
 *
 *******************************************************************************/

static int create_service(AUDIO_SERVICE_MODE mode, const AUDIO_API_IMPL * mode_impl,
                          void (*callback)(int, int), SXMAudioCallbacks *cbs, int debugLevel) {
    int rc;

    /********************************************/
    /* ALLOCATE SPACE FOR AUDIO SERVICE         */
    /********************************************/
    service = (AudioService*)sxe_calloc(1, sizeof(*service));
    if (NULL != service) {

        /********************************************/
        /* INTIALIZE THE AUDIO SERVICE              */
        /*         STRUCTURE                        */
        /********************************************/

        /* save the audio callback function which will notify the higher
            thread of status changes in the audio service. */
        service->callback = callback;

        /* Save the SXI Message and Link Messages handler function pointer */
        service->acbs = cbs;

        /* audio status reporting parameters */
        service->status = &status;

        /* initialize the audio debugging levels */
        service->debug_level = (uint)debugLevel;

        /* Save audio mode */
        service->mode = mode;
        /* ring mutex is used by SXI layer callback function (callback_audio)
            and the Link layer callback function (callback_link) to get access and store
            the "callback type" and "callback parameter" into the ring buffer. The "callback type"
            is an index to a callback function given by the higher layer to the audio service.
            The ring mutex allows only one layer (either SXI layer or SXM link layer) access to
            the ring buffer */
        if (SXM_EPAL_OK == sxm_mutex_init(&service->ring_mutex, SXM_MUTEX_TYPE_REGULAR)) {
            /* The semaphore is used to inform the audio thread that a event is available in
                the ring buffer from either the SXI layer or SXM link layer. The audio thread will
                wake up and process the event in the ring buffer */
            rc = sxm_result_from_pal_result(sxm_sem_init(&service->semvar, 0));
            if (SXM_E_OK == rc) {
                /* Initialize audio mode implementation */
                service->pimpl = mode_impl;
                rc = CALL_AUDIO_IMPL(initialize);
                if (SXM_E_UNSUPPORTED == rc || SXM_E_OK == rc) {
                    return SXM_E_OK;
                }
                else {
                    ERROR_API("Failed to initialize the implementation of audio mode %d", mode);
                }
                sxm_sem_destroy(&service->semvar);
            }
            else {
                ERROR_API("Failed to initialize semvar");
            }
            sxm_mutex_destroy(&service->ring_mutex);
        }
        else {
            ERROR_API("Failed to initialize ring mutex");
            rc = SXM_E_RESOURCE;
        }
        sxe_free(service);
        service = NULL;
    }
    else {
        ERROR_API("Failed to allocate AudioService");
        rc = SXM_E_NOMEM;
    }

    return rc;
}

static void destroy_service(void) {

    if (NULL != service) {
        (void)CALL_AUDIO_IMPL(destroy);
        sxm_sem_destroy(&service->semvar);
        sxm_mutex_destroy(&service->ring_mutex);
        sxe_free(service);
        service = NULL;
    }
}

static int configure_audio(void) {

    int rc;

    /********************************************/
    /* STEP 1: CONFIGURE TIME ZONE              */
    /********************************************/
    /* initialize the last time zone and daylight saving time */
    /* default to select UTC and disable daylight saving adjustment */
    if ((rc = sxm_sxi_time(SXI_UTC_TIME_ZONE, SXI_DISABLE_DST_ADJUSTMENT)) != SXM_E_OK) {
        ERROR_API("Time configuration failed");
        return rc;
    }
    /* Restore the UTC time */
    if ((rc = sxm_time_set_utc_offset(0 * MINUTES_IN_HOUR)) != SXM_E_OK) {
        ERROR_API("UTC offset setting failed");
        return rc;
    }

    /********************************************/
    /* STEP 2: ENABLE FEATURE MONITOR           */
    /********************************************/
    /* default feature monitor to all which includes changes to time, channel, category, metadata,
     and IR metadata */
#if (SXM_USE_WBMD_AUDIO)
    if (!IS_LEGACY_AUDIO_MODE()) {
        rc = sxm_sxi_feature_mon(SXI_MONITOR_OP_FULL, ARRAY_SIZE(flwbmd), flwbmd);
    }
    else
#endif
    {
        rc = sxm_sxi_feature_mon(SXI_MONITOR_OP_FULL, ARRAY_SIZE(fl), fl);
    }
    if (rc != SXM_E_OK) {
        ERROR_API("Feature Monitor failed");
        return rc;
    }

    /********************************************/
    /* STEP 3: ENABLE STATUS MONITOR            */
    /********************************************/
    /* default status monitor to signal strength */
    if ((rc = sxm_sxi_status_mon(SXI_MONITOR_ENABLED, ARRAY_SIZE(smon), smon)) != SXM_E_OK) {
        ERROR_API("Status Monitor failed");
        return rc;
    }

    /********************************************/
    /* STEP 4: ENABLE EXTENDED METADATA MONITOR */
    /********************************************/
    /*************************/
    /* CHN EXT METADATA      */
    /*************************/
    chanext_mon_status = AUD_CHANEXT_MON_IDLE_STATUS;

#if (SXM_USE_WBMD && SXM_USE_WBMD_AUDIO)
    if (!IS_LEGACY_AUDIO_MODE()) {
        /*************************/
        /* TRACK EXT METADATA    */
        /*************************/
        /* default the monitoring of TRACK extended metadata to Sport Broadcast,
         Sport Team ID, Sport League ID */
        /* FOR ALL CHANNELS */
        rc = sxm_sxi_extmon(SXI_EXT_TRACK_MON_ALL, SXI_MONITOR_ENABLED, ARRAY_SIZE(tmiswbmd), tmiswbmd);
        if (rc != SXM_E_OK) {
            ERROR_API("Track Extended Metadata Monitor failed");
            return rc;
        }
    }
    else
#endif
    {
        /*************************/
        /* TRACK EXT METADATA    */
        /*************************/
        /* default the monitoring of TRACK extended metadata to song ID, Artist ID, Sport Broadcast,
         Sport Team ID, traffic city */
         /* FOR ALL CHANNELS */
        if ((rc = sxm_sxi_extmon(SXI_EXT_TRACK_MON_ALL, SXI_MONITOR_ENABLED, ARRAY_SIZE(tmis), tmis)) != SXM_E_OK) {
            ERROR_API("Track Extended Metadata Monitor failed");
            return rc;
        }

        /* FOR ACTIVE CHANNELS - needed for track extended metadata to be report in the
         SXI channel selection indication */
        if ((rc = sxm_sxi_extmon(SXI_EXT_TRACK_MON_ACTIVE_BROWSED, SXI_MONITOR_ENABLED, ARRAY_SIZE(tmis), tmis)) != SXM_E_OK) {
            ERROR_API("Active Channels Extended Metadata Monitor failed");
            return rc;
        }
    }

    /*************************/
    /* GLOBAL EXT METADATA   */
    /*************************/
    global_mon_status = AUD_GLOBAL_MON_IDLE_STATUS;
    if (IS_LEGACY_AUDIO_MODE()) {
        /* default the monitoring of GLOBAL extended metadata to all items (traffic, sports,...etc) */
        if ((rc = sxm_sxi_extmon(SXI_EXT_GLOBAL_MON, SXI_MONITOR_ENABLED, ARRAY_SIZE(gmis_idle_monitor), gmis_idle_monitor)) != SXM_E_OK) {
            ERROR_API("Global Extended Metadata Monitor failed");
            return rc;
        }

        /*************************/
        /* LOOK AHEAD            */
        /* TRACK EXT METADATA    */
        /*************************/
        /* default the monitoring of  LOOKAHEAD TRACK extended metadata to song ID, Artist ID,
         Sport Broadcast, Sport Team ID, traffic city */
        if ((rc = sxm_sxi_extmon(SXI_EXT_LOOK_AHEAD_TRACK_MON, SXI_MONITOR_ENABLED, ARRAY_SIZE(tmis), tmis)) != SXM_E_OK) {
            ERROR_API("Lookahead Extended Metadata Monitor failed");
            return rc;
        }
    }

    return SXM_E_OK;
}

static int audio_service_stop(BOOL locked)
{
    int rc = SXM_E_STATE;

    if (service != NULL && going != 0) {
        SXMThread_t localPid = service->pid;

        /* YES - audio thread is still running. lets stop it */
        going = 0;

        /* wake up the audio thread */
        sxm_sem_post(&service->semvar);

        if (locked == TRUE) {
            /* we have to unlock the mutex to join b/c audio thread
             * might be waiting on the mutex (e.g. in the
             * sxm_audio_abort() function)
             */
            UNLOCK(apimutex);
        }

        /* wait for the audio thread to stop */
        sxm_thread_join(localPid);

        if (locked == TRUE) {
            LOCK(apimutex);
        }

        status.service = SXM_SERVICE_STOPPED;
        rc = SXM_E_OK;
    }

    return rc;
}

#if SXM_USE_WBMD
static int audio_service_stop_unlocked(void)
{
    return audio_service_stop(FALSE);
}
#endif

/***************************************************************************//**
 * This starts the audio service.
 * \return SXM_E_OK for successful, else failure.
 *******************************************************************************/
static int audio_service_start(void) {

    int rc = SXM_E_OK;

    /********************************************/
    /* STEP 0: CREATE THE AUDIO THREAD          */
    /********************************************/

    /* Mark the service as running in advance because
       the thread can process blocked messages immediately */
    going = 1;
    status.service = SXM_SERVICE_OK;
    if (sxm_thread_create(&service->pid, &gThreadAttrs, &sxm_audio_thread, NULL) != SXM_EPAL_OK) {
        status.service = SXM_SERVICE_STOPPED;
        going = 0;
        ERROR_API("Thread creation failed");
        return SXM_E_THREAD;
    }

    rc = configure_audio();
    if (SXM_E_OK != rc) {
        audio_service_stop(FALSE);
    }

    return rc;
}

/*******************************************************************************//**
 * Adjusts debug level by filtering it out by SXMSdkConfig::audioStartDebugFilter
 * configuration parameter.
 *
 * \param[in] debugLevel  debug level for the audio module
 *
 * \return Adjusted debug level value or value of debugLevel,
 *         if failed to read SDK configuration parameters.
 *
 **********************************************************************************/
static uint audio_adjusted_debug_level(uint debugLevel) {

    int rc;
    SXMSdkConfig sdkConfig;

    rc = sxm_sdk_get_config(&sdkConfig);
    if (SXM_E_OK == rc) {
        debugLevel &= sdkConfig.audioStartDebugFilter;
    }
    else {
        ERROR_API("Failed to get SDK Config (rc=%d)", rc);
    }

    return debugLevel;
}

/*******************************************************************************//**
 * Initializes the audio service
 *
 * \param[in] mode        audio mode
 * \param[in] callback    a user-supplied routine that will receive audio event indications
 * \param[in] cbs         a pointer to a list of custom callbacks
 * \param[in] debugLevel  the debug level for the audio module
 * \param[in] startParam  audio start params in case if the caller wishes to make a tune
 *                        as soon as the SXe allows it, or configure the audio.
 *                        Passing \p NULL means no extra actions on start.
 *
 * \return result code
 **********************************************************************************/
static int audio_init_internal(AUDIO_SERVICE_MODE mode,
                               const AUDIO_API_IMPL * mode_impl,
                               void (*callback)(int, int),
                               SXMAudioCallbacks *cbs,
                               const SXMAudioStartParam *startParam,
                               int debugLevel)
{
    int rc;
    BOOL destroy_audio_service = FALSE;
    BOOL destroy_hla = FALSE;
    BOOL stop_sxi = FALSE;
    SXMStatus sxmstatus;

    ENTER_START_API(debugLevel,
                    "(mode: %d, callback: %p, cbs: %p, tuneParam: %p, debugLevel: %d)",
                    mode, callback, cbs, startParam, debugLevel);

    /********************************************/
    /* CHECK IF AUDIO SERVICE IS STARTED        */
    /********************************************/
    /* As the audio service previously started ? */
    if (status.service != SXM_SERVICE_STOPPED) {
        /* YES - audio service previously started  ERROR */
        ERROR_API("Already started");
        LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(SXM_E_STATE));
        return SXM_E_STATE;
    }

    /***********************************************/
    /* CHECK IF HIGHER THREAD CALLBACK IS PROVIDED */
    /* (USED FOR NOTIFICATION)                     */
    /***********************************************/
    if (callback == NULL) {
        ERROR_API(" NULL callback provided");
        LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(SXM_E_FAULT));
        return SXM_E_FAULT;
    }

    /********************************************/
    /* CHECK IF SDK IS STARTED                  */
    /********************************************/
    if ((sxm_sdk_status(&sxmstatus) != SXM_E_OK) || (sxmstatus.service != SXM_SERVICE_OK)) {
        ERROR_API("SDK not started");
        LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(SXM_E_STATE));
        return SXM_E_STATE;
    }

    switch (0) { default: {

        SXMStatus sxiStatus;

        SXiStartParam sxiStartParam = {
            FALSE,  /* disableMRefs */
            0, /* sid */
            SXI_OVERRIDE_ALL_DISABLED, /*overrides */
            0, /* volume -- -96 to +24 dB, default is 0*/
            SXI_MUTE_AUDIO, /* mute -- 0 for unmute, 1 for mute, set default to mute */
            /* tone */
            0,  /* BASS - legal range  -12 to 12db, default is zero */
            0, /* TREBLE - legal range  -12 to 12db, default is zero */
            /* equ, BAND GAIN - legal range:  -12 to 12 dB, default is zero */
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0}
        };
        SXiStartParam *pSxiStartParam = (startParam == NULL) ? NULL : &sxiStartParam;

        /***********************************************/
        /* CHECK SXI status.                           */
        /* If SXi is started (e.g. by Firmware Update) */
        /* Audio service cannot be started.            */
        /***********************************************/
        rc = sxm_sxi_status(&sxiStatus);
        if (SXM_E_OK == rc) {
            if (SXM_SERVICE_STOPPED != sxiStatus.service) {
                WARN_API("SXi is currently started");
                rc = SXM_E_STATE;
                break;
            }
        }
        else {
            ERROR_API("Failed to get SXi status");
            break;
        }

        /********************************************/
        /* CREATE THE AUDIO SERVICE                 */
        /********************************************/
        rc = create_service(mode, mode_impl, callback, cbs, debugLevel);
        if (rc != SXM_E_OK) {
            ERROR_API("Failed to create service");
            break;
        }
        destroy_audio_service = TRUE;

        /********************************************/
        /* INTIALIZE LAST TUNED CHANNEL             */
        /********************************************/
        last_tune = SXM_SID_UNDEFINED;

        /********************************************/
        /* INTIALIZE SOUND                          */
        /********************************************/
        /* provide the SXI layer with the audio thread callback function
           which process SXI layer events and debugging level */
#if SXM_USE_WBMD_AUDIO
        if (IS_LEGACY_AUDIO_MODE()) {
            pSxiStartParam = &sxiStartParam;
            pSxiStartParam->disableMRefs = TRUE;
        }
#endif
        if (startParam != NULL) {
            pSxiStartParam->sid = startParam->sid;
            pSxiStartParam->overrides = startParam->overrides;
            pSxiStartParam->volume = startParam->audio.volume;
            pSxiStartParam->mute = startParam->audio.mute;
            pSxiStartParam->bass = startParam->audio.tone[BASS_OFFSET];
            pSxiStartParam->treble = startParam->audio.tone[TREBLE_OFFSET];
            memcpy(&pSxiStartParam->equ[0], &startParam->audio.equ[0], sizeof(pSxiStartParam->equ));
        }
        sound.volume = sxiStartParam.volume;
        sound.mute = sxiStartParam.mute;
        sound.tone[BASS_OFFSET] = sxiStartParam.bass;
        sound.tone[TREBLE_OFFSET] = sxiStartParam.treble;
        memcpy(&sound.equ[0], &sxiStartParam.equ[0], sizeof(sound.equ));

        /* only attempt to start advanced audio subsystems if have valid callback
         * pointer for advanced functionality */
        if (CALL_EXISTS(content)) {
            /********************************************/
            /* INITIALIZE HLA AUDIO SERVICE             */
            /* to allow collecting messages             */
            /********************************************/
            rc = sxm_hla_audio_init();
            if (rc != SXM_E_OK) {
                ERROR_API("Failed to initialize HLA");
                break;
            }
            destroy_hla = TRUE;
        }

        /********************************************/
        /* START THE SXI (LINK AND SXI)             */
        /********************************************/

        rc = sxm_sxi_start(&sxi_callback, pSxiStartParam,
                (int)audio_adjusted_debug_level((uint)debugLevel));
        if (rc != SXM_E_OK) {
            ERROR_API("Failed to start SXi (rc=%d)", rc);
            break;
        }
        stop_sxi = TRUE;

        /********************************************/
        /* GMD REGISTER CALLBACK FUNCTION           */
        /********************************************/
#if SXM_USE_GMD
        (void) sxm_gmd_register_audio_callback(gmd_callback);
#endif
    }}

    if (SXM_E_OK != rc) {
        if (stop_sxi == TRUE) {
            sxm_sxi_stop();
        }
        if (destroy_hla == TRUE) {
            sxm_hla_audio_destroy();
        }
        if (destroy_audio_service == TRUE) {
            destroy_service();
        }
    }

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));

    return rc;
}

static int audio_destroy_internal(void) {
    sxm_sxi_stop();
    sxm_hla_audio_destroy();
    destroy_service();
    return SXM_E_OK;
}

/*******************************************************************************//**
 * Runs the audio startup sequence on the user thread.
 * Assumes the service is properly initialized.
 *
 * \param restoreSound whether or not sound settings are to be restored at this stage
 *
 * \return result code
 **********************************************************************************/
 static int audio_start_internal(BOOL restoreSound, int debugLevel)
{
    int rc;
    BOOL audio_started = FALSE;
    BOOL hla_started = FALSE;

    ENTER_START_API(service->debug_level, "()");

    switch (0) { default: {

        /********************************************/
        /* START AUDIO SERVICE                      */
        /********************************************/
        rc = audio_service_start();
        if (rc != SXM_E_OK) {
            ERROR_API("Failed to start audio in mode %d", service->mode);
            break;
        }

        /* initialize internal audio helper utilities */
        sxm_audio_util_init();

        audio_started = TRUE;

        /* only attempt to start advanced audio subsystems if have valid callback
         * pointer for advanced functionality */
        if (CALL_EXISTS(content)) {
            /********************************************/
            /* START HLA AUDIO SERVICE                  */
            /********************************************/
            rc = sxm_hla_audio_start(service->acbs->content, debugLevel);
            if (rc != SXM_E_OK) {
                ERROR_API("Failed to start HLA");
                break;
            }
        }
        hla_started = TRUE;

        if (restoreSound) {
            /********************************************/
            /* SET SOUND FROM HERE EXPLICITELY          */
            /********************************************/
            /* restore sound controls values */
            rc = sxm_sxi_volume(sound.volume);
            if (rc == SXM_E_OK) {
                rc = sxm_sxi_tone(sound.tone[BASS_OFFSET], sound.tone[TREBLE_OFFSET]);
                if (rc == SXM_E_OK) {
                    rc = sxm_sxi_equalizer(&sound.equ[0]);
                }
            }
        }
    }}

    if (SXM_E_OK != rc) {
        if (hla_started == TRUE) {
            sxm_hla_audio_stop();
        }
        if (audio_started == TRUE) {
            audio_service_stop(FALSE);
        }
    }

    LEAVE_START_API(service->debug_level, "%s", sxm_sdk_format_result(rc));

    return rc;
}

/*******************************************************************************//**
 * Stops the audio service and related data services based on required mode
 *
 * \param[in] powermode  the SXM Module power down mode
 *
 * \return SXM_E_OK for successful, else failure code of the first failure in stop sequence
 *
 * \note
 * A normal power down (PowerMode=0) stores current values of persistent
 * parameters to NVM. A factory default power down (PowerMode=1) clears all
 * persistent parameters to their factory default values.
 *
 *******************************************************************************/
static int audio_stop_internal(int powermode) {
    int rc = SXM_E_OK;

    LOCK(apimutex);

    /********************************************/
    /* VERIFY AUDIO SERVICE IS RUNNING          */
    /********************************************/
    if (status.service != SXM_SERVICE_OK) {
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

#if SXM_USE_FWU
    /* Make sure that ongoing FWU is aborted before shutdown */
    sxm_fwu_stop();
#endif

    /* doing the stop */
    status.service = SXM_SERVICE_STOPPING;

    /* Unlocking API mutex. It is not needed any more after state change is done */
    UNLOCK(apimutex);

    /********************************************/
    /* STOP ALL HL AUDIO SERVICES               */
    /********************************************/
    sxm_hla_audio_stop();
    sxm_hla_audio_destroy();

#if (SXM_USE_WBMD && SXM_USE_WBMD_AUDIO)
    /********************************************/
    /* STOP WBMD COMPONENTS                     */
    /********************************************/
    if (!IS_LEGACY_AUDIO_MODE()) {
#if SXM_USE_PIX
        sxm_pix_stop();
#endif
        sxm_gmd_stop();
        sxm_sportslogo_stop();
        sxm_bcatimage_stop();
#if (SXM_USE_CCLOGO)
        sxm_cclogo_stop();
#endif
        sxm_wbmd_stop();
    }
#endif

    /********************************************/
    /* POWER DOWN SXM MODULE                    */
    /********************************************/
    sxm_sxi_power(powermode);

    /********************************************/
    /* STOP SXM SXI LAYER                       */
    /********************************************/
    rc = sxm_sxi_stop();

    /********************************************/
    /* STOP AUDIO LAYER                         */
    /********************************************/
    audio_service_stop(FALSE);

    /********************************************/
    /* RELEASE RESOURCES AND CLEANUP            */
    /********************************************/
    LOCK(apimutex);

    destroy_service();
    status.service = SXM_SERVICE_STOPPED;
    status.substate = SXM_SUBS_NONE;

    UNLOCK(apimutex);

    /* this the status from the SXI thread which tells us if the SXM Module was
       powered down successfully or not */
    return rc;
}

/*******************************************************************************//**
 *
 * \brief Runs the audio startup sequence on the user thread
 * 
 * The routine starts the basic Audio and optionally the high level audio services.
 * The high level audio services are enabled by having a valid callback for
 * the CONTENT function defined, see SXMAudioCallbacks *cbs for more information.
 * For the High Level Audio (HLA), the application developer needs to adopt the design 
 * methodology to synchronize each High Level Audio (HLA) operation with the corresponding 
 * callback before any other request is to be issued. This also applies to direct SXi 
 * requests while HLA is in transitional states waiting for operation to complete. An 
 * application designer ignoring this methodology will result in HLA race conditions 
 * and other undesirable behavior.
 * 
 * It will enable the Satellite Module using the configured GPIO lines described
 * in the Installation Design Guide. Issuing a sxm_audio_stop command will disable
 * the Satellite Module using the same GPIO lines.
 * 
 * The module-level callback is described in the "Error Detection and Reporting"    
 * section of the SX-9845-0340 Introduction Design Guide is invoked with two
 * parameters - type and param - where type is one of several SDK Callback (event)
 * types defined in sxm_sdk.h, and param is a context (type) sensitive parameter,
 * such as an SXE error code.
 *
 * \param[in] callback    a user-supplied routine that will receive audio event indications
 * \param[in] cbs         a pointer to a list of custom callbacks
 * \param[in] debugLevel  the debug level for the audio module
 * \param[in] tuneParam   audio tune params in case if the caller wishes to make a tune
 *                        as soon as the SXe allows it. Passing \p NULL means no
 *                        initial tune.
 * 
 * \retval SXM_E_OK       success
 * \retval SXM_E_STATE    already started
 * \retval SXM_E_ERROR    general error
 * \retval SXM_E_FAULT    null parameter
 * \retval SXM_E_NOMEM    memory allocation failed
 * \retval SXM_E_THREAD   thread creation failed
 * \retval SXM_E_PIPE     no radio device 
 * \retval SXM_E_TIMEOUT  timeout waiting for response from module
 * \retval SXM_E_INVAL    parameter not in the expected range
 * \retval SXM_E_RESET    audio service was not able to be created
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_start_ex(void (*callback)(int, int), SXMAudioCallbacks *cbs,
                                 const SXMAudioStartParam *tuneParam, int debugLevel)
{
    int rc;
    SXMAudioErrno err;
    memset(&err, 0, sizeof(err));
    err.type = SXM_AUDIO_ERRNO_TYPE_START;
    err.data.audioStart.component = SXM_AUDIO_STC_INIT;
    rc = audio_init_internal(LEGACY_AUDIO_MODE, &sxm_audio_legacy_impl, callback, cbs, tuneParam, debugLevel);
    if (rc == SXM_E_OK) {
        err.data.audioStart.component = SXM_AUDIO_STC_START;
        rc = audio_start_internal(tuneParam == NULL, debugLevel);
        if (rc != SXM_E_OK) {
            audio_destroy_internal();
        }
    }

    if (rc != SXM_E_OK) {
        err.data.audioStart.code = rc;
        gAudioErrno = err;
    }
    else {
        gAudioErrno.type = SXM_AUDIO_ERRNO_TYPE_NONE;
    }

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Runs the audio startup sequence on the user thread
 * 
 * The routine starts the basic Audio and optionally the high level audio services.
 * The high level audio services are enabled by having a valid callback for
 * the CONTENT function defined, see SXMAudioCallbacks *cbs for more information.
 * For the High Level Audio (HLA), the application developer needs to adopt the design 
 * methodology to synchronize each High Level Audio (HLA) operation with the corresponding 
 * callback before any other request is to be issued. This also applies to direct SXi 
 * requests while HLA is in transitional states waiting for operation to complete. An 
 * application designer ignoring this methodology will result in HLA race conditions 
 * and other undesirable behavior.
 * 
 * It will enable the Satellite Module using the configured GPIO lines described
 * in the Installation Design Guide. Issuing a sxm_audio_stop command will disable
 * the Satellite Module using the same GPIO lines.
 * 
 * The module-level callback is described in the "Error Detection and Reporting"    
 * section of the SX-9845-0340 Introduction Design Guide is invoked with two
 * parameters - type and param - where type is one of several SDK Callback (event)
 * types defined in sxm_sdk.h, and param is a context (type) sensitive parameter,
 * such as an SXE error code.
 *
 * \param[in] callback    a user-supplied routine that will receive audio event indications
 * \param[in] cbs         a pointer to a list of custom callbacks
 * \param[in] debugLevel  the debug level for the audio module
 * 
 * \retval SXM_E_OK       success
 * \retval SXM_E_STATE    already started
 * \retval SXM_E_ERROR    general error
 * \retval SXM_E_FAULT    null parameter
 * \retval SXM_E_NOMEM    memory allocation failed
 * \retval SXM_E_THREAD   thread creation failed
 * \retval SXM_E_PIPE     no radio device 
 * \retval SXM_E_TIMEOUT  timeout waiting for response from module
 * \retval SXM_E_INVAL    parameter not in the expected range
 * \retval SXM_E_RESET    audio service was not able to be created
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_start(void (*callback)(int, int), SXMAudioCallbacks *cbs, int debugLevel) {
    return sxm_audio_start_ex(callback, cbs, NULL, debugLevel);
}

/*******************************************************************************//**
 *
 * \brief Gets the status of the audio thread
 * 
 * The routine updates the SXMStatus structure with the service state and
 * subscription level of the audio service when the return code is \b SXM_E_OK.
 * Otherwise, \b SXM_E_FAULT is returned indicating the SXMStatus structure
 * was not updated.
 *
 * \param[out] pStatus  a pointer to a status structure; used to report the
 *                      status of the audio thread (running or not)
 *
 * \retval SXM_E_OK     audio thread status is successfully extracted
 * \retval SXM_E_FAULT  null pointer is passed for \a pStatus
 * 
 * \note
 * The SXMStatus structure for the audio service can be examined to determine
 * the service state and subscription level for the service. 
 * 
 * Service States:
 * State               | Description
 * --------------------| -----------
 * SXM_SERVICE_OK      | Service is running and available for use
 * SXM_SERVICE_STOPPED | Service is stopped and is not available for use
 * 
 * Service Subscription Levels:
 * Subscription Level | Description
 * ------------------ | -----------
 * SXM_SUBS_NONE      | Service is unsubscribed
 * SXM_SUBS_PARTIAL   | Service is partially subscribed
 * SXM_SUBS_FULL      | Service is fully subscribed and all content is available
 * SXM_SUBS_UNKNOWN   | Subscription status is unknown
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_status(SXMStatus *pStatus) {
    int rc = SXM_E_OK;

    if (pStatus != NULL) {
        /* fill the caller-supplied memory with the current status via
           SXi first */
        sxm_sxi_status(pStatus);
        /* Update only known by Audio part */
        pStatus->service = status.service;
    } else {
        rc = SXM_E_FAULT;
    }

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Stops the audio thread
 * 
 * The function will disable the Satellite Module using the configured GPIO lines
 * described in the Installation Design Guide. Issuing a ::sxm_audio_start command
 * will enable the Satellite Module using the same GPIO lines.
 * 
 * The ::sxm_audio_status and ::sxm_audio_stop routines are the same entry points
 * as the low-level interface. 
 * 
 * The application interfacing to the SXe SDK must not use the audio service
 * callback thread to initiate a sxm_audio_stop(). In this context, the api
 * is designed to return \b SXM_E_BUSY and shall never return \b SXM_E_OK. 
 *
 * \param[in] powermode  the SXM Module power down mode
 *
 * \return SXM_E_OK for successful, else failure code
 * \retval SXM_E_OK       success
 * \retval SXM_E_STATE    audio service is not started
 * 
 * \note
 * A normal power down (PowerMode=0) stores current values of persistent
 * parameters to NVM. A factory default power down (PowerMode=1) clears all
 * persistent parameters to their factory default values.
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_stop(int powermode) {
    return audio_stop_internal(powermode);
}

/*******************************************************************************//**
 *
 * \brief Aborts the audio thread
 * 
 * This function aborts the audio thread (including high level features).
 *
 * \return SXM_E_OK for successful, else failure code
 * \retval SXM_E_OK       success
 * \retval SXM_E_STATE    audio service is not started
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_abort(void) {

    if (status.service != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }

    LOCK(apimutex);

    ENTER_API("");

    if (service == NULL) {
        LEAVE_API("%s", sxm_sdk_format_result(SXM_E_STATE));
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    /* doing the stop */
    status.service = SXM_SERVICE_STOPPING;

#if (SXM_USE_WBMD && SXM_USE_WBMD_AUDIO)
    /*****************************************************/
    /* STEP 1: STOP WBMD COMPONENTS                      */
    /*****************************************************/
    if (!IS_LEGACY_AUDIO_MODE()) {
#if SXM_USE_PIX
        sxm_pix_stop();
#endif
        sxm_gmd_stop();
        sxm_sportslogo_stop();
        sxm_bcatimage_stop();
        sxm_cclogo_stop();
        sxm_wbmd_stop();
    }
#endif

    /********************************************/
    /* STEP 2: STOP ALL HL AUDIO SERVICES       */
    /********************************************/
    sxm_hla_audio_stop();
    sxm_hla_audio_destroy();

    /********************************************/
    /* STEP 3: ABORT SXM SXI LAYER              */
    /********************************************/
    /* abort the SXI thread */
    sxm_sxi_abort();

    /*******************************************/
    /* STEP 4: STOP AUDIO LAYER                */
    /*******************************************/
    /* Is the audio thread still running ? */
    if ((service != NULL) && going) {

        /* YES - audio thread is still running. lets stop it */
        going = 0;

        /* wake up the audio thread */
        sxm_sem_post(&service->semvar);
        
        //we have to unlock the mutex to join b/c audio thread
        //might be waiting on the mutex (e.g. in the
        //sxm_audio_stop() function)
        UNLOCK(apimutex);
        /* wait for the audio thread to stop */
        sxm_thread_join(service->pid);

        //check if the audio thread already stopped the
        //service (e.g. via the sxm_audio_stop() function)
        LOCK(apimutex);
        if (status.service == SXM_SERVICE_STOPPED) {
            UNLOCK(apimutex);
            return SXM_E_OK;
        } 
    }

    /*******************************************/
    /* STEP 6: RELEASE RESOURCES AND CLEANUP   */
    /*******************************************/
    /* audio thread is now stopped, clean up and change status to stopped */
    destroy_service();

    /* update status information */
    status.service = SXM_SERVICE_STOPPED;
    status.substate = SXM_SUBS_NONE;

    LEAVE_API("%s", sxm_sdk_format_result(SXM_E_OK));

    UNLOCK(apimutex);

    /* this the status from the SXI thread which tells us if the SXM Module was
     powered down successfully or not */
    return SXM_E_OK;
    
}

/*******************************************************************************
 *
 * Function    :  sxm_audio_service
 *
 * Description :  Returns pointer to current audio service structure.
 *
 * Parameters  :  None
 *
 * Returns     :  The pointer to current audio service structure.
 *
 * Note        :  For internal use. No locks.
 *
 *******************************************************************************/
AudioService * sxm_audio_service(void) {
    return service;
}

/*******************************************************************************
 *
 * Function    :  sxm_audio_extract_now_playing_sid_internal
 *
 * Description :  Extracts now playing sid.
 *
 * Parameters  :  sid - the extraction output location
 *
 * Returns     :  SXM return code
 *
 * Note        :  For internal use. No parameters validation, no locks.
 *
 *******************************************************************************/
int sxm_audio_extract_now_playing_sid_internal(ushort * sid) {
    int rc = SXM_E_OK;

    *sid = (ushort)last_tune;

    // Check if now playing sid is defined.
    if (SXM_SID_UNDEFINED == last_tune) {
        rc = SXM_E_NOENT;
    }

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Gets last tuned SID
 *
 * \param[out] sid  user-provided memory to store the last tuned SID
 *
 * \retval SXM_E_OK       success
 * \retval SXM_E_STATE    audio service is not started
 * \retval SXM_E_FAULT    NULL argument provided
 *
 *******************************************************************************/
SXESDK_API INT32 sxm_audio_extract_sid(UINT16 *sid) {
    SXMResultCode rc;

    LOCK(apimutex);

    ENTER_API("(ret: %p, SID: %d)", sid, last_tune);

    /* for robustness, initialize the count */
    if (sid == NULL) {
        rc = SXM_E_FAULT;
    }
    else if (status.service != SXM_SERVICE_OK) {
        /* service is not started */
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else {
        *sid = 0;
        rc = CALL_AUDIO_IMPL(extract_now_playing_sid, sid);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);
    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_audio_extract_category_internal
 *
 * Description :  Extracts Audio Category in legacy way.
 *
 * Parameters  :  category  category number corresponding to the one extracted
 *                ret       pointer to category object which will get populated
 *                subscribedSidOnlyFiter   include only subscribed sid's in data
 *
 * Returns     :  SXM return code
 *
 * Note        :  For internal use. No parameters validation, no locks.
 *
 *******************************************************************************/
static int sxm_audio_extract_category_internal(byte category, SXMAudioCategoryObject *ret, BOOL subscribedSidOnlyFiter) {
    int rc;

    rc = CALL_AUDIO_IMPL(extract_category, category, ret, subscribedSidOnlyFiter);
#if SXM_USE_IGS
    if (rc == SXM_E_OK && ret->background != NULL) {
        /* get background IGS image if available */
        SXMStatus IGSstatus;
        if ((sxm_igs_status(&IGSstatus) == SXM_E_OK) && (IGSstatus.service == SXM_SERVICE_OK)) {
            if (sxm_igs_get_graphic(SXM_IMAGE_CATEGORY, SXM_IGS_BACKGROUND, category, ret->background) == SXM_E_OK) {
                ret->valid |= SXM_AUDIO_CATEGORY_BG_VALID_MASK;
            }
        }
    }
#endif
    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts category object with optional filtration of subscribed channels only
 *
 * The returned object lists the SIDs that are part of that category.
 * For SXM-defined categories, each SID is a member of zero or one category.
 * A SID may be a member of multiple user categories at the same time.
 *
 * \param[in]  category  category number corresponding to the one extracted
 * \param[out] ret       pointer to category object which will get populated
 * \param[in]  subscribedSidOnlyFiter   include only subscribed sid's in data
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 * \retval SXM_E_INVAL  invalid category id provided
 * \retval SXM_E_NOENT  No entries
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_category_filtered(byte category, SXMAudioCategoryObject *ret, BOOL subscribedSidOnlyFiter) {
    int rc = SXM_E_OK;

    LOCK(apimutex);

    ENTER_API("(category: %d, ret: %p, subscribedSidOnlyFiter: %d)",
              category, ret, subscribedSidOnlyFiter);

    if (status.service != SXM_SERVICE_OK) {
        /* service is not started */
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */    
    else if (!ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;
    }
    else if ((category != SXI_CATID_ALL_NUM) && ((category < SXI_CATID_MIN_NUM) || (category > SXI_CATID_MAX_NUM))) {
        ERROR_API("Invalid Category Id: %u", category);
        rc = SXM_E_INVAL;
    }
    else if (!IS_SUPPORTED_AUDIO_API_IMPL(extract_category)) {
        WARN_API("Unsupported Audio API (extract_category)");
        rc = SXM_E_UNSUPPORTED;
    }
    else {
        rc = sxm_audio_extract_category_internal(category, ret, subscribedSidOnlyFiter);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts category object
 *
 * The returned object lists the SIDs that are part of that category.
 * For SXM-defined categories, each SID is a member of zero or one category.
 * A SID may be a member of multiple user categories at the same time.
 *
 * \param[in]  category  category number corresponding to the one extracted
 * \param[out] ret       pointer to category object which will get populated
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 * \retval SXM_E_INVAL  invalid category id provided
 * \retval SXM_E_NOENT  No entries
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_category(byte category, SXMAudioCategoryObject *ret) {

    return sxm_audio_extract_category_filtered(category, ret, FALSE);
}

/*******************************************************************************//**
 *
 * \brief Extracts category list with optional filtration of subscribed channels only
 * 
 * The routine returns a bitmap of valid (in-use) categories.
 * This can be used to select one of sixty four categories for display.
 *
 * \param[out] map  category map
 * \param[in]  subscribedSidOnlyFiter   include only subscribed sid's in data
 *
 * \retval SXM_E_OK     success 
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 * \retval SXM_E_NOENT  No entries
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_category_list_filtered(SXMAudioCategoryList *ret, BOOL subscribedSidOnlyFiter) {

    int rc;

    LOCK(apimutex);

    ENTER_API("(ret: %p, subscribedSidOnlyFiter: %d)", ret, subscribedSidOnlyFiter);

    if (NULL == ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;
    }
    /* validate service is started */
    else if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else {
        CALL_AUDIO_IMPL_LOG(rc, extract_category_list, ret, subscribedSidOnlyFiter);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts category list
 *
 * The routine returns a bitmap of valid (in-use) categories.
 * This can be used to select one of sixty four categories for display.
 *
 * \param[out] map  category map
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 * \retval SXM_E_NOENT  No entries
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_category_list(SXMAudioCategoryList *ret) {

    return sxm_audio_extract_category_list_filtered(ret, FALSE);
}

/*******************************************************************************//**
 *
 * \brief Extracts channel list with optional filtration of subscribed channels only
 * 
 * The application can extract lists of user channel numbers for categories using
 * this function. All of the SDK operations use the SID value for storage and
 * selection. However, users see the Channel Number (or ChannelID) which is not
 * the SID.
 * 
 * The returned structure contains a list of user channel numbers for that category
 * (or for all channels). The current overrides are applied to the list, so
 * inappropriate channels will not appear, even in the 'full' listing.
 *
 * \param[in]  category  category for which channel list is extracted 
 * \param[out] ret       pointer to channel list object which will get populated
 * \param[in]  subscribedSidOnlyFiter   include only subscribed sid's in data
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null pointer is provided
 * \retval SXM_E_INVAL  invalid category id is provided
 * \retval SXM_E_NOENT  channel list is empty
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_channel_list_filtered(byte category, SXMAudioChannelList *ret, BOOL subscribedSidOnlyFiter) {
    int rc;

    LOCK(apimutex);

    ENTER_API("(category: %u, ret: %p, subscribedSidOnlyFiter: %d)",
              category, ret, subscribedSidOnlyFiter);

    /* validate service is started */
    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */
    else if (NULL == ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;
    }
    /* validate category id is in valid range */
    else if ((category != SXI_CATID_ALL_NUM) &&((category < SXI_CATID_MIN_NUM) || (category > SXI_CATID_MAX_NUM))) {
        ERROR_API("Invalid categoty: %u", category);
        rc = SXM_E_INVAL;
    }
    else {
        CALL_AUDIO_IMPL_LOG(rc, extract_channel_list, category, ret, subscribedSidOnlyFiter);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts channel list
 *
 * The application can extract lists of user channel numbers for categories using
 * this function. All of the SDK operations use the SID value for storage and
 * selection. However, users see the Channel Number (or ChannelID) which is not
 * the SID.
 *
 * The returned structure contains a list of user channel numbers for that category
 * (or for all channels). The current overrides are applied to the list, so
 * inappropriate channels will not appear, even in the 'full' listing.
 *
 * \param[in]  category  category for which channel list is extracted
 * \param[out] ret       pointer to channel list object which will get populated
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null pointer is provided
 * \retval SXM_E_INVAL  invalid category id is provided
 * \retval SXM_E_NOENT  channel list is empty
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_channel_list(byte category, SXMAudioChannelList *ret) {

    return sxm_audio_extract_channel_list_filtered(category, ret, FALSE);
}

/*******************************************************************************//**
 *
 * \brief Extracts channel Id List
 *
 * This function extracts channel Id List which includes channel number (id),
 * SID, CatID, channel attriubutes.
 *
 * \param[in]  category  category for which channel list is extracted 
 * \param[out] ret       pointer to channel list object which will get populated
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null pointer is provided
 * \retval SXM_E_INVAL  invalid category id is provided
 * \retval SXM_E_NOENT  channel list is empty
 * 
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_channel_id_list(byte category, SXMAudioChannelIdList *ret) {
    int rc;

    LOCK(apimutex);

    ENTER_API("(category: %u, ret: %p)", category, ret);

    /* validate service is started */
    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;

    /* validate pointer not NULL */
    } else if (NULL == ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;

    /* validate category id is in valid range */
    } else if((category != SXI_CATID_ALL_NUM) &&((category < SXI_CATID_MIN_NUM) || (category > SXI_CATID_MAX_NUM))) {
        ERROR_API("Invalid categoty: %u", category);
        rc = SXM_E_INVAL;

    /* get the channel line up */
    } else {
        CALL_AUDIO_IMPL_LOG(rc, extract_channel_id_list, category, ret);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}


/*******************************************************************************//**
 *
 * \brief Extracts Channel Id Name list
 *
 * This function extracts channel Id Name List which includes channel number (id),
 * SID, CatID, channel attriubutes, and channel name.
 *
 * \param[in]  category  category for which channel list is extracted 
 * \param[out] ret       pointer to channel list object which will get populated
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null pointer is provided
 * \retval SXM_E_INVAL  invalid category id is provided
 * \retval SXM_E_NOENT  channel list is empty
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_channel_id_name_list(byte category, SXMAudioChannelIdNameList *ret) {
    int rc;

    LOCK(apimutex);

    ENTER_API("(category: %u, ret: %p)", category, ret);

    /* validate service is started */
    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;

    /* validate pointer not NULL */
    } else if (NULL == ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;

    /* validate category id is in valid range */
    } else if((category < SXI_CATID_MIN_NUM) || ((category != SXI_CATID_ALL_NUM) && (category> SXI_CATID_MAX_NUM))) {
        ERROR_API("Invalid categoty: %u", category);
        rc = SXM_E_INVAL;

    /* get the channel line up */
    } else {
        CALL_AUDIO_IMPL_LOG(rc, extract_channel_id_name_list, category, ret);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

int sxm_audio_extract_channel_internal(ushort sid, SXMAudioChannelObject *ret) {

    int rc = CALL_AUDIO_IMPL(extract_channel, sid, &ret->channel);
    ret->valid = 0;

#if SXM_USE_IGS
    if (rc == SXM_E_OK && (ret->background != NULL || ret->logo != NULL)) {
        SXMStatus igsStatus;
        /* get background/logo for sid if available */
        if ((sxm_igs_status(&igsStatus) == SXM_E_OK) && (igsStatus.service == SXM_SERVICE_OK)) {
            /* is background info requested */
            if (ret->background && sxm_igs_get_graphic(SXM_IMAGE_CHANNEL, SXM_IGS_BACKGROUND, sid, ret->background) == SXM_E_OK) {
                ret->valid |= SXM_AUDIO_CHANNEL_BG_VALID_MASK;
            }
            /* is channel logo info requested */
            if (ret->logo && sxm_igs_get_graphic(SXM_IMAGE_CHANNEL, SXM_IGS_PRIMARY, sid, ret->logo) == SXM_E_OK) {
                ret->valid |= SXM_AUDIO_CHANNEL_LOGO_VALID_MASK;
            }
        }
    }
#endif

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts SXM Audio Channel Object
 *
 * \param[in]  sid  service identifier
 * \param[out] ret  SXMAudioChannelObject 
 *
 * \retval SXM_E_OK     success 
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 * \retval SXM_E_INVAL  invalid parameter provided
 *
 *******************************************************************************/
 SXESDK_API int sxm_audio_extract_channel(ushort sid, SXMAudioChannelObject *ret) {
    int rc;

    LOCK(apimutex);

    ENTER_API("(sid: %u, ret: %p)", sid, ret);
        
    /* validate pointer not NULL */   
    if (NULL == ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;
    /* validate service is started */
    } else if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else if (!(IS_LEGACY_AUDIO_MODE() || IS_RETROFIT_AUDIO_MODE())) {
        WARN_API("Unsupported Mode (not Legacy nor Retrofit)");
        rc = SXM_E_UNSUPPORTED;
    }
    else {
        rc = sxm_audio_extract_channel_internal(sid, ret);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc; 
}

/*******************************************************************************
 *
 * Function    :  sxm_audio_extract_channel_browse_internal
 *
 * Description :  Extracts SXM Audio Channel Object according to specified browsing criteria
 *
 * Parameters  :  browseType  type of channel browsing performed
 *                chidOrSid   depending on browsing type this can be either channel or sid
 *                catId       category identifier used for some of the browsing.
 *                overrides   for channel browsing filters. Applies to every type of browsing specified by browseType
 *                ret         SXMAudioContentObject
 *
 * Returns     :  SXM return code
 *
 * Note        :  For internal use. No parameters validation, no locks.
 *
 *******************************************************************************/
int sxm_audio_extract_channel_browse_internal(CHAN_BROWSE_TYPE browseType, UINT16 chidOrSid, UINT8 catId,
                                              UINT8 overrides, SXMAudioContentObject *ret) {
    int rc = SXM_E_OK;
    UINT16 sid = 0;
    int i, j;
    BOOL found = FALSE;
    UINT8 searchCatId;
    SXMAudioChannelIdList *pChIdList;

    switch(browseType) {
        case BROWSE_BY_SID:
            /* make sure ok to browse when checked against overrides */
            if (sxm_audio_is_channel_ok_to_browse(chidOrSid, overrides)) {
                /* get content for sid */
                if (sxm_audio_extract_content(chidOrSid, ret) == SXM_E_OK) {
                    found = TRUE;
                }
            }
            break;
        case BROWSE_BY_CHANID:
            /* get sid from channel */
            if (SXM_E_OK == CALL_AUDIO_IMPL(chno_to_sid, chidOrSid, &sid)) {
                /* make sure ok to browse when checked against overrides */
                if (sxm_audio_is_channel_ok_to_browse(sid, overrides)) {
                    /* get content for sid */
                    if (sxm_audio_extract_content(sid, ret) == SXM_E_OK) {
                        found = TRUE;
                    }
                }
            }
            break;
        case BROWSE_NEXT_CHAN_IN_CAT:
            if ((pChIdList = (SXMAudioChannelIdList *)sxe_malloc(sizeof(SXMAudioChannelIdList))) != NULL) {
                /* get list of channels for category */
                if(sxm_audio_extract_channel_id_list(catId, pChIdList) == SXM_E_OK) {
                    /* go through channel list looking for reference channel */
                    for (i = 0; i < pChIdList->count && !found; i++) {
                        /* check for reference channel */
                        if (pChIdList->chn[i].id == chidOrSid) {
                            /* found reference channel loop through lineup once */
                            for (j = 0; (j < pChIdList->count) && !found; j++) {
                                /* pick next channel to start the search*/
                                if (i == (pChIdList->count - 1)) {
                                    i = 0;
                                    sid = pChIdList->chn[0].sid;
                                } else {
                                    i++;
                                    sid = pChIdList->chn[i].sid;
                                }

                                /* get content */
                                found = sxm_audio_get_browse_content_for_sid(sid, catId, overrides, ret);
                            }
                        }
                    }
                }
                sxe_free(pChIdList);
            }
            break;
        case BROWSE_PREV_CHAN_IN_CAT:
            if ((pChIdList = (SXMAudioChannelIdList *)sxe_malloc(sizeof(SXMAudioChannelIdList))) != NULL) {
                /* get list of channels for category */
                if(sxm_audio_extract_channel_id_list(catId, pChIdList) == SXM_E_OK) {
                    /* go through channel list looking for reference channel */
                    for (i = 0; i < pChIdList->count && !found; i++) {
                        /* check for reference channel */
                        if (pChIdList->chn[i].id == chidOrSid) {
                            /* found reference channel loop through lineup once */
                            for (j = 0; (j < pChIdList->count) && !found; j++) {
                                /* pick prev channel */
                                if (i == 0) {
                                    i = pChIdList->count - 1;
                                    sid = pChIdList->chn[i].sid;
                                } else {
                                    i--;
                                    sid = pChIdList->chn[i].sid;
                                }

                                /* get content */
                                found = sxm_audio_get_browse_content_for_sid(sid, catId, overrides, ret);
                            }
                        }
                    }
                }
                sxe_free(pChIdList);
            }
            break;
        case BROWSE_FIRST_CHAN_IN_NEXT_CAT:
            if ((pChIdList = (SXMAudioChannelIdList *)sxe_malloc(sizeof(SXMAudioChannelIdList))) != NULL) {
                /* set up next cat id to search */
                searchCatId = (catId == SXI_CATID_MAX_NUM) ? SXI_CATID_MIN_NUM : (UINT8)(catId + 1);

                /* keep looking until find one or get back to the same category */
                while (!found && (searchCatId != catId)) {
                    if(sxm_audio_extract_channel_id_list(searchCatId, pChIdList) == SXM_E_OK) {
                        if(pChIdList->count != 0) {
                            found = sxm_audio_get_browse_content_for_sid(pChIdList->chn[0].sid, searchCatId, overrides, ret);
                        }
                    }
                    /* set up next cat id to search */
                    (searchCatId == SXI_CATID_MAX_NUM) ? (searchCatId = SXI_CATID_MIN_NUM) : searchCatId++;
                }
                sxe_free(pChIdList);
            }
            break;
        case BROWSE_FIRST_CHAN_IN_PREV_CAT:
            if ((pChIdList = (SXMAudioChannelIdList *)sxe_malloc(sizeof(SXMAudioChannelIdList))) != NULL) {
                /* set up prev cat id to search */
                searchCatId = (catId == SXI_CATID_MIN_NUM) ? SXI_CATID_MAX_NUM : (UINT8)(catId - 1);

                /* keep looking untill find one or get back to the same category */
                while (!found && (searchCatId != catId)) {
                    if(sxm_audio_extract_channel_id_list(searchCatId, pChIdList) == SXM_E_OK) {
                        if(pChIdList->count != 0) {
                            found = sxm_audio_get_browse_content_for_sid(pChIdList->chn[0].sid, searchCatId, overrides, ret);
                        }
                    }
                    /* set up prev cat id to search */
                    (searchCatId == SXI_CATID_MIN_NUM) ? (searchCatId = SXI_CATID_MAX_NUM) : (searchCatId--);
                }
                sxe_free(pChIdList);
            }
            break;
        default:
            break;
    }

    /* did all go well but did not find anything */
    if ((rc == SXM_E_OK) && (!found)) {
        DEBUG_API("Nothing found");
        rc = SXM_E_NOENT;
    }

    return rc;
}


 /*******************************************************************************//**
 *
 * \brief Extracts SXM Audio Channel Object according to specified browsing criteria
 *
 * \param[in]  browseType  type of channel browsing performed
 * \param[in]  chidOrSid   depending on browsing type this can be either channel or sid
 * \param[in]  catId       category identifier used for some of the browsing.
 * \param[in]  overrides   for channel browsing filters. Applies to every type of browsing specified by browseType
 * \param[out] ret         SXMAudioContentObject
 * 
 * The following browse types are supported:
 * 
 * browseType value              | Description
 * ----------------------------- | -----------
 * BROWSE_BY_SID                 | browse the SID specified in the \a ChanIDorSid parameter
 * BROWSE_BY_CHANID              | browse the ChanID specified in the \a ChanIDorSid parameter
 * BROWSE_NEXT_CHAN_IN_CAT       | browse next accessible channel in the specified category relative to specified channel number
 * BROWSE_PREV_CHAN_IN_CAT       | browse previous accessible channel in the specified category relative to specified channel number
 * BROWSE_FIRST_CHAN_IN_NEXT_CAT | browse first channel in the next category containing accessible channels
 * BROWSE_FIRST_CHAN_IN_PREV_CAT | browse first channel in the prev category containing accessible channels
 *
 * The following \a chidOrSid meanings are specified based on \a browseType value:
 * 
 * browseType value              | chidOrSid meaning
 * ----------------------------- | -----------------
 * BROWSE_BY_SID                 | specifies sid
 * BROWSE_BY_CHANID              | specifies channel number
 * BROWSE_NEXT_CHAN_IN_CAT       | specifies channel number
 * BROWSE_PREV_CHAN_IN_CAT       | specifies channel number
 * BROWSE_FIRST_CHAN_IN_NEXT_CAT | don't care
 * BROWSE_FIRST_CHAN_IN_PREV_CAT | don't care
 *
 * The following \a catId meanings are specified based on \a browseType value:
 * 
 * browseType value              | catId meaning
 * ----------------------------- | -----------------
 * BROWSE_BY_SID                 | don't care
 * BROWSE_BY_CHANID              | don't care
 * BROWSE_NEXT_CHAN_IN_CAT       | specifies category being browsed
 * BROWSE_PREV_CHAN_IN_CAT       | specifies category being browsed
 * BROWSE_FIRST_CHAN_IN_NEXT_CAT | specifies reference category for next category to be browsed
 * BROWSE_FIRST_CHAN_IN_PREV_CAT | specifies reference category for previous category to be browsed
 * 
 * \retval SXM_E_OK     success 
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 * \retval SXM_E_INVAL  invalid parameter provided
 * \retval SXM_E_NOENT  no entry found
 * 
 * \note
 * \a catId value of \b CAT_ID_TO_BROWSE_ALL_AVAIL_CHAN_CATEGORY is used to specify
 * all channels category. It applies to \b BROWSE_NEXT_CHAN_IN_CAT and
 * \b BROWSE_PREV_CHAN_IN_CAT only.
 *
 *******************************************************************************/
int sxm_audio_extract_channel_browse(CHAN_BROWSE_TYPE browseType, UINT16 chidOrSid, UINT8 catId,
                                     UINT8 overrides, SXMAudioContentObject *ret) {
    int rc = SXM_E_OK;

    ENTER_API("(browseType: %d, chidOrSid: %u, catId: %u, overrides: %u, ret: %p)",
              browseType, chidOrSid, catId, overrides, ret);
    
    /* validate service running ok */ 
    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    } 
    /* validate pointer not NULL */ 
    else if (!ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;

    } else if (browseType >= BROWSE_TYPE_MAX) {
        ERROR_API("Invalid browseType: %d", browseType);
        rc = SXM_E_INVAL;
    }
    /* validate chidOrSid is valid for type of browsing requested */
    else if (((browseType == BROWSE_BY_SID) && ((chidOrSid == 0) || (chidOrSid > SXI_SP_MAX_SID))) || 
             ((browseType == BROWSE_BY_CHANID) && (chidOrSid > SXI_SP_MAX_CHANID))) {
        ERROR_API("Invalid browseType (%d) and chidOrSid (%u)", browseType, chidOrSid);
        rc = SXM_E_INVAL;
    } 
    /* validate chidOrSid and catID is valid for type of browsing requested */
    else if (((browseType == BROWSE_NEXT_CHAN_IN_CAT) || (browseType == BROWSE_PREV_CHAN_IN_CAT)) && 
             ((chidOrSid > SXI_SP_MAX_CHANID) || (!IS_IN_RANGE(catId, SXI_CATID_MIN_NUM, SXI_CATID_MAX_NUM) && catId != CAT_ID_TO_BROWSE_ALL_AVAIL_CHAN_CATEGORY))) {
        ERROR_API("Invalid browseType (%d), chidOrSid (%u) and catId (%u)",
                  browseType, chidOrSid, catId);
        rc = SXM_E_INVAL;
    }
    /* validate cat id is valid for type of browsing requested */
    else if (((browseType == BROWSE_FIRST_CHAN_IN_NEXT_CAT) || (browseType == BROWSE_FIRST_CHAN_IN_PREV_CAT)) && 
              (!IS_IN_RANGE(catId, SXI_CATID_MIN_NUM, SXI_CATID_MAX_NUM))) {
        ERROR_API("Invalid browseType (%d) and catId (%u)",
                  browseType, catId);
        rc = SXM_E_INVAL;
    } 
    /* all paramenter validation passed */
    else {
        rc = CALL_AUDIO_IMPL(extract_channel_browse, browseType, chidOrSid, catId, overrides, ret);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

 /*******************************************************************************
 *
 * Function     : sxm_audio_get_browse_content_for_sid
 *
 * Description : This function extracts SXM Audio Channel Object if available.
 *
 * Parameters  :  
 *
 *             :  sid - SID
 *             :  catId - category identifier used for channel #.
 *             :  overrides - for channel browsing filters. Applies to every type of browsing
 *
 * Returns     : TRUE on success and FALSE otherwise. 
 *******************************************************************************/

static BOOL sxm_audio_get_browse_content_for_sid(UINT16 sid, UINT8 catId, UINT8 overrides, SXMAudioContentObject *ret) {

    BOOL rc = FALSE;
    UINT8 curChCatId = 0;

    if (sxm_audio_is_channel_ok_to_browse(sid, overrides)) {
        if (catId == CAT_ID_TO_BROWSE_ALL_AVAIL_CHAN_CATEGORY) {
            if (CALL_AUDIO_IMPL(extract_content, sid, ret) == SXM_E_OK) {
                rc = TRUE;
            }
        } else {
            if (CALL_AUDIO_IMPL(extract_channel_category, sid, &curChCatId) == SXM_E_OK) {
                if (curChCatId == catId) {
                    if (CALL_AUDIO_IMPL(extract_content, sid, ret) == SXM_E_OK) {
                        rc = TRUE;
                    }
                }
            }
        }
    }
    return rc;
}

 /*******************************************************************************
 *
 * Function     : sxm_audio_is_channel_ok_to_browse
 *
 * Description : This function determines if channel is ok to browse based on channel attributes and overrides.
 *
 * Parameters  :  sid - sid for channel
 *             :  overrides - overrides for channel
 *
 * Returns     : TRUE if channel is OK to browse and FALSE otherwise
 *******************************************************************************/
static BOOL sxm_audio_is_channel_ok_to_browse(UINT16 sid , UINT8 overrides) {

    BOOL rc = FALSE;
    byte chAttrib = 0;

    if (CALL_AUDIO_IMPL(extract_channel_attributes, sid, &chAttrib) == SXM_E_OK) {
        /* make final decision if OK to browse */
        if (!((byte)~overrides & chAttrib & (BIT(SKP_BIT) | BIT(LCK_BIT) | BIT(MAT_BIT) | BIT(UNS_BIT)))) {
            rc = TRUE;
        }
    } 

    return rc;
}

#if SXM_USE_PIX
/*******************************************************************************
 *
 * Function    :  sxm_audio_extract_pix_image_valid_internal
 *
 * Description :  Extracts Pix Image with updating 'valid' flag.
 *
 * Parameters  :  sid - Service Identifier
 *                image - The extraction output location
 *                valid - The flag to update
 *
 * Returns     :  None
 *
 * Note        :  For internal use. No parameters validation, no locks.
 *
 *******************************************************************************/
static void sxm_audio_extract_pix_image_valid_internal(ushort sid, uint pid, SXMPixImage * image, uint * valid) {

    if (image != NULL) {
        SXMStatus local_status;
        if ((sxm_pix_status(&local_status) == SXM_E_OK) && local_status.service == SXM_SERVICE_OK) {
            /* get image for sid */
            if (sxm_pix_extract_image(sid, pid, image) == SXM_E_OK) {
                /* pix info was successfully retrieved mark valid bit */
                *valid |= SXM_AUDIO_CONTENT_PIX;
            }
        }
    }
}
#endif

#if SXM_USE_EPG
/*******************************************************************************
 *
 * Function    :  sxm_audio_extract_epg_program_valid_internal
 *
 * Description :  Extracts EPG Program with updating 'valid' flag.
 *
 * Parameters  :  sid - Service Identifier
 *                prog - The extraction output location
 *                valid - The flag to update
 *
 * Returns     :  None
 *
 * Note        :  For internal use. No parameters validation, no locks.
 *
 *******************************************************************************/
static void sxm_audio_extract_epg_program_valid_internal(ushort sid, SXMEPGProgram * prog, uint * valid) {

    if (prog != NULL) {
        SXMStatus local_status;
        if (sxm_epg_status(&local_status) == SXM_E_OK && local_status.service == SXM_SERVICE_OK) {
            /* Get current time UTC */
            uint timeSeconds = (uint)sxm_time_now_utc();
            if (timeSeconds != 0) {
                /* Calculate number of seconds from the beginning of the day */
                timeSeconds -=
                    (uint)sxm_time_epoch_to_time(sxm_time_epoch_from_time(timeSeconds));
                /* get epg info for sid */
                if (sxm_epg_get_program(0, sid, timeSeconds, prog) == SXM_E_OK) {
                    /* epg info was successfully retrieved mark valid bit */
                    *valid |= SXM_AUDIO_CONTENT_EPG;
                }
            }
        }
    }
}
#endif

/*******************************************************************************
 *
 * Function    :  sxm_audio_extract_pad_valid_internal
 *
 * Description :  Extracts Pad in Legacy way with updating 'valid' flag.
 *
 * Parameters  :  sid - Service Identifier
 *                pad - The extraction output location
 *                valid - The flag to update
 *
 * Returns     :  None
 *
 * Note        :  For internal use. No parameters validation, no locks.
 *
 *******************************************************************************/
static void sxm_audio_extract_pad_valid_internal(ushort sid, SXMPad * pad, uint * valid) {

    if (CALL_AUDIO_IMPL(extract_pad, sid, pad) == SXM_E_OK) {
        /* pad info was successfully retrieved mark valid bit */
        *valid |= SXM_AUDIO_CONTENT_PAD;
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_audio_extract_lapad_valid_internal
 *
 * Description :  Extracts Look-Ahead Pad in Legacy way with updating 'valid' flag.
 *
 * Parameters  :  sid - Service Identifier
 *                lapad - The extraction output location
 *                valid - The flag to update
 *
 * Returns     :  None
 *
 * Note        :  For internal use. No parameters validation, no locks.
 *
 *******************************************************************************/
static void sxm_audio_extract_lapad_valid_internal(ushort sid, SXMLAPad * lapad, uint * valid) {

    if (CALL_AUDIO_IMPL(extract_lapad, sid, lapad) == SXM_E_OK) {
        /* pad info was successfully retrieved mark valid bit */
        *valid |= SXM_AUDIO_CONTENT_LAPAD;
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_audio_extract_content_internal
 *
 * Description :  Extracts audio content in Legacy way.
 *
 * Parameters  :  sid - Service Identifier
 *                ret - The extraction output location
 *
 * Returns     :  SXM return code
 *
 * Note        :  For internal use. No parameters validation, no locks.
 *
 *******************************************************************************/
int sxm_audio_extract_content_internal(ushort sid, SXMAudioContentObject *ret) {
    int rc = SXM_E_OK;

    if (SXM_E_OK == (rc = sxm_audio_extract_channel_internal(sid, &ret->channel))) {

        ret->valid = SXM_AUDIO_CONTENT_CHANNEL;
        ret->updated = service->sid[sid];
        service->sid[sid] = 0;

        sxm_audio_extract_pad_valid_internal(sid, &ret->pad, &ret->valid);
        sxm_audio_extract_lapad_valid_internal(sid, &ret->lapad, &ret->valid);

#if SXM_USE_PIX
        sxm_audio_extract_pix_image_valid_internal(sid, ret->pad.pid, ret->pix, &ret->valid);
#endif
#if SXM_USE_EPG
        sxm_audio_extract_epg_program_valid_internal(sid, ret->program, &ret->valid);
#endif
    }

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts contend object
 * 
 * The routine returns the 'now-playing' information for a single channel, by SID.
 *
 * \param[in]  sid  sid for which content is extracted 
 * \param[out] ret  pointer to content object which will get populated
 *
 * \retval SXM_E_OK     success 
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 * \retval SXM_E_INVAL  invalid parameter provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_content(ushort sid, SXMAudioContentObject *ret) {

    int rc = SXM_E_OK;

    LOCK(apimutex);

    ENTER_API("(sid: %u, ret: %p)", sid, ret);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    /* validate pointer not NULL */ 
    } else if (!ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;
    /* need to handle -1 -2 -3 */
    } else if (sid >= MAX_AUDIO_CHAN) {
        ERROR_API("Invalid sid: %u", sid);
        rc = SXM_E_INVAL;
    /* get channel for sid */
    } else {
        CALL_AUDIO_IMPL_LOG(rc, extract_content, sid, ret);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts all radio object
 *
 * \param[out] ret  pointer to radio object which will get populated
 *
 * \retval SXM_E_OK     success 
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_radio_all(SXMAudioRadioAllObject *ret) {
    
    int rc = SXM_E_OK;

    LOCK(apimutex);

    ENTER_API("(ret: %p)", ret);
        
    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */ 
    else if (!ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;
    }
    else {
        /* initialize the radio object (display advisory, signal, time, subscription, ...) */
        memset(ret, 0, sizeof(*ret));
        LOCK(radiomutex);
        ret->updated = service->radio;
        service->radio = 0;
        UNLOCK(radiomutex);

        /* extract SXMRadio - data from the SXI Module Configuration Indication message -
        SXI_MODULE_CFG_IND */
        if (sxm_sxi_extract_radio(&ret->radio) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_RADIO;
        }

        /* extract SXMPackage - data from the SXI Factory Activation Package Indication message -
        SXI_FA_PKG_IND */
        if (sxm_sxi_extract_package(&ret->package) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_PACKAGE;
        }

        /* extract SXMSubscription - data from the SXI Subscription Status Indication message
        SXI_SUB_STATUS_IND */
        if (sxm_sxi_extract_subscription(&ret->subscription) == SXM_E_OK){
            ret->valid |= SXM_AUDIO_RADIO_SUBS;
        }

        /* extract SXMTime - data from the SXI time Indication message -
        SXI_TIME_IND */
        if (sxm_sxi_extract_time(&ret->time) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_TIME;
        }

        /* extract SXMDisplay - data from the SXI Display Advisory Indication message -
        SXI_DISP_ADVISORY_IND */
        if (sxm_sxi_extract_display(&ret->display) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_DISPLAY;
        }

        /* extract SXMSignal - data from the SXI Status Indication message -
        SXI_STATUS_IND -
        includes the following monitor status monitor items -
        SXI_MONITOR_SIGNAL_STATUS, SXI_MONITOR_ANTENNA_AIMING, SXI_MONITOR_DECODER_BITRATE,
        SXI_MONITOR_SIGNAL, SXI_MONITOR_OVERLAY_SIGNAL */
        if (sxm_sxi_extract_signal(&ret->signal) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_SIGNAL;
        }

        /* extract SXMEvent - data from SXI Event Indication message -
        SXI_EVENT_IND */
        if (sxm_sxi_extract_event(&ret->event) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_EVENT;
        }
    }
            
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    
    UNLOCK(apimutex);
    
    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts radio object
 *
 * \param[out] ret  pointer to package object which will get populated
 *
 * \retval SXM_E_OK     success 
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_radio(SXMAudioRadioObject *ret) {
    
    int rc = SXM_E_OK;

    LOCK(apimutex);

    ENTER_API("(ret: %p)", ret);
        
    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */ 
    else if (!ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;
    }

    else {
        /* initialize the radio object (display advisory, signal, time, subscription, ...) */
        memset(ret, 0, sizeof(SXMAudioRadioObject));
        LOCK(radiomutex);
        ret->updated = service->radio;
        service->radio &= (ushort)~SXM_AUDIO_RADIO_RADIO;
        UNLOCK(radiomutex);

        /* extract SXMRadio - data from the SXI Module Configuration Indication message -
        SXI_MODULE_CFG_IND */
        if (sxm_sxi_extract_radio(&ret->radio) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_RADIO;
        }

    }
            
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    
    UNLOCK(apimutex);
    
    return rc;

}

/*******************************************************************************//**
 *
 * \brief Extracts radio package object
 *
 * \param[out] ret  pointer to package object which will get populated
 *
 * \retval SXM_E_OK     success 
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_package(SXMAudioPackageObject *ret) {
    
    int rc = SXM_E_OK;

    LOCK(apimutex);

    ENTER_API("(ret: %p)", ret);
        
    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */ 
    else if (!ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;
    }
    else {
        /* initialize the radio object (display advisory, signal, time, subscription, ...) */
        memset(ret, 0, sizeof(SXMAudioPackageObject));
        LOCK(radiomutex);
        ret->updated = service->radio;
        service->radio &= (ushort)~SXM_AUDIO_RADIO_PACKAGE;
        UNLOCK(radiomutex);

        /* extract SXMPackage - data from the SXI Factory Activation Package Indication message -
        SXI_FA_PKG_IND */
        if (sxm_sxi_extract_package(&ret->package) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_PACKAGE;
        }

    }
            
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    
    UNLOCK(apimutex);
    
    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts subscription object
 *
 * \param[out] ret  pointer to package object which will get populated
 *
 * \retval SXM_E_OK     success 
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_subscription(SXMAudioSubscriptionObject *ret) {
    
    int rc = SXM_E_OK;

    LOCK(apimutex);

    ENTER_API("(ret: %p)", ret);
        
    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */ 
    else if (!ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;
    }
    else {
        /* initialize the radio object (display advisory, signal, time, subscription, ...) */
        memset(ret, 0, sizeof(SXMAudioSubscriptionObject));
        LOCK(radiomutex);
        ret->updated = service->radio;
        service->radio &= (ushort)~SXM_AUDIO_RADIO_SUBS;
        UNLOCK(radiomutex);

        /* extract SXMSubscription - data from the SXI Subscription Status Indication message
        SXI_SUB_STATUS_IND */
        if (sxm_sxi_extract_subscription(&ret->subscription) == SXM_E_OK)
            ret->valid |= SXM_AUDIO_RADIO_SUBS;


    }
            
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    
    UNLOCK(apimutex);
    
    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts time object
 *
 * \param[out] ret  pointer to display object which will get populated
 *
 * \retval SXM_E_OK     success 
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_time(SXMAudioTimeObject *ret) {
    
    int rc = SXM_E_OK;

    LOCK(apimutex);

    ENTER_API("(ret: %p)", ret);
        
    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */ 
    else if (!ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;
    }
    else {
        /* initialize the radio object (display advisory, signal, time, subscription, ...) */
        memset(ret, 0, sizeof(SXMAudioTimeObject));
        LOCK(radiomutex);
        ret->updated = service->radio;
        service->radio &= (ushort)~SXM_AUDIO_RADIO_TIME;
        UNLOCK(radiomutex);

        /* extract SXMTime - data from the SXI time Indication message -
        SXI_TIME_IND */
        if (sxm_sxi_extract_time(&ret->time) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_TIME;
        }
    }
            
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    
    UNLOCK(apimutex);
    
    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts display object
 *
 * \param[out] ret  pointer to display object which will get populated
 *
 * \retval SXM_E_OK     success 
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_display(SXMAudioDisplayObject *ret) {
    
    int rc = SXM_E_OK;

    LOCK(apimutex);

    ENTER_API("(ret: %p)", ret);
        
    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */ 
    else if (!ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;
    }
    else {
        /* initialize the radio object (display advisory, signal, time, subscription, ...) */
        memset(ret, 0, sizeof(SXMAudioDisplayObject));
        LOCK(radiomutex);
        ret->updated = service->radio;
        service->radio &= (ushort)~SXM_AUDIO_RADIO_DISPLAY;
        UNLOCK(radiomutex);

        /* extract SXMDisplay - data from the SXI Display Advisory Indication message -
        SXI_DISP_ADVISORY_IND */
        if (sxm_sxi_extract_display(&ret->display) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_DISPLAY;
        }

    }
            
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    
    UNLOCK(apimutex);
    
    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts signal object
 *
 * \param[out] ret  pointer to signal object which will get populated
 *
 * \retval SXM_E_OK     success 
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_signal(SXMAudioSignalObject *ret) {
    
    int rc = SXM_E_OK;

    LOCK(apimutex);

    ENTER_API("(ret: %p)", ret);
        
    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */ 
    else if (!ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;
    }
    else {
        /* initialize the radio object (display advisory, signal, time, subscription, ...) */
        memset(ret, 0, sizeof(SXMAudioSignalObject));
        LOCK(radiomutex);
        ret->updated = service->radio;
        service->radio &= (ushort)~SXM_AUDIO_RADIO_SIGNAL;
        UNLOCK(radiomutex);

        /* extract SXMSignal - data from the SXI Status Indication message -
         SXI_STATUS_IND -
         includes the following monitor status monitor items -
         SXI_MONITOR_SIGNAL_STATUS, SXI_MONITOR_ANTENNA_AIMING, SXI_MONITOR_DECODER_BITRATE,
         SXI_MONITOR_SIGNAL, SXI_MONITOR_OVERLAY_SIGNAL */
         if (sxm_sxi_extract_signal(&ret->signal) == SXM_E_OK) {
             ret->valid |= SXM_AUDIO_RADIO_SIGNAL;
         }
    }
            
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    
    UNLOCK(apimutex);
    
    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts event object
 *
 * \param[out] ret  pointer to event object which will get populated
 *
 * \retval SXM_E_OK     success 
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_event(SXMAudioEventObject *ret) {
    
    int rc = SXM_E_OK;

    LOCK(apimutex);

    ENTER_API("(ret: %p)", ret);
        
    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */ 
    else if (!ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;
    }
    else {
        /* initialize the radio object (display advisory, signal, time, subscription, ...) */
        memset(ret, 0, sizeof(SXMAudioEventObject));
        LOCK(radiomutex);
        ret->updated = service->radio;
        service->radio &= (ushort)~SXM_AUDIO_RADIO_EVENT;
        UNLOCK(radiomutex);

        /* extract SXMEvent - data from SXI Event Indication message -
        SXI_EVENT_IND */
        if (sxm_sxi_extract_event(&ret->event) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_EVENT;
        }
    }
            
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    
    UNLOCK(apimutex);
    
    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts audio errno object
 *
 * \param[out] ret  pointer to event object which will get populated
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_FAULT  null argument provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_errno(SXMAudioErrno *ret) {
    int rc = SXM_E_OK;
    LOCK(apimutex);
    ENTER_API("ret: %p", ret);
    if (ret == NULL) {
        rc = SXM_E_FAULT;
    }
    else {
        *ret = gAudioErrno;
        rc = SXM_E_OK;
    }
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*******************************************************************************//**
 *
 * \brief Maps SXMAudioStartComponent name to SDKFiles' SXMSdkfilesServicesFilter type
 *
 * \param[in] component                component name from SXMAudioStartComponent enum
 *
 * \retval SXMSdkfilesServicesFilter   mask corresponding to SDKFile's list of 
 *                                     dataservices
 *
 *******************************************************************************/
SXESDK_API SXMSdkfilesServicesFilter sxm_audio_map_resources_type(SXMAudioStartComponent component)
{
    SXMSdkfilesServicesFilter ret = SXM_SDKFILES_SERVICES_FILTER_NONE;

    switch (component)
    {
        case SXM_AUDIO_STC_GMD:
            SXM_SDKFILES_SERVICES_FILTER_ADD(ret, SXM_GMD);
            break;
        case SXM_AUDIO_STC_WBMD:
            SXM_SDKFILES_SERVICES_FILTER_ADD(ret, SXM_WBMDCAT);
            SXM_SDKFILES_SERVICES_FILTER_ADD(ret, SXM_WBMDCH);
            SXM_SDKFILES_SERVICES_FILTER_ADD(ret, SXM_WBMDCUT);
            SXM_SDKFILES_SERVICES_FILTER_ADD(ret, SXM_WBMDPG);
            SXM_SDKFILES_SERVICES_FILTER_ADD(ret, SXM_WBMDSEG);
            SXM_SDKFILES_SERVICES_FILTER_ADD(ret, SXM_WBMDEVT);
            SXM_SDKFILES_SERVICES_FILTER_ADD(ret, SXM_WBMDVER);
            break;
        case SXM_AUDIO_STC_CCLOGO:
            SXM_SDKFILES_SERVICES_FILTER_ADD(ret, SXM_CCLOGO);
            break;
        case SXM_AUDIO_STC_BCATIMAGE:
            SXM_SDKFILES_SERVICES_FILTER_ADD(ret, SXM_BCATIMAGE);
            break;
        case SXM_AUDIO_STC_SPORTSLOGOS:
            SXM_SDKFILES_SERVICES_FILTER_ADD(ret, SXM_SPORTSLOGO);
            break;
        case SXM_AUDIO_STC_PIX:
            SXM_SDKFILES_SERVICES_FILTER_ADD(ret, SXM_PIX);
            break;
        default:
            break;
    }

    return ret;
}

/*******************************************************************************//**
 *
 * \brief Extracts sound object
 *
 * \param[out] ret  pointer to sound object which will get populated
 *
 * \retval SXM_E_OK on success 
 * \retval SXM_E_STATE - audio service is not started
 * \retval SXM_E_FAULT - null argument provided
 *
 *******************************************************************************/

SXESDK_API int sxm_audio_get_sound(SXMAudioSoundObject *ret) {
    int rc = SXM_E_OK;

    LOCK(apimutex);

    ENTER_API("(ret: %p)", ret);
        
    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */ 
    else if (!ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;
    }

    /* populate pointer with object data */
    else {
        memcpy(ret, &sound, sizeof(SXMAudioSoundObject));
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Sets audio category object
 * 
 * A user category is created or modified by calling this routine.
 *
 * \param[in] id   category number
 * \param[in] set  category object
 *
 * \retval SXM_E_OK          success 
 * \retval SXM_E_STATE       audio service is not started
 * \retval SXM_E_FAULT       null argument provided
 * \retval SXM_E_INVAL       invalid argument
 * \retval SXM_E_PIPE        no radio device
 * \retval SXM_E_TIMEOUT     operation timed out
 * \retval SXM_E_UNSUPPORTED User Catogories are not supported
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_set_category(byte id, SXMAudioSetCategoryObject *set) {

    int rc = SXM_E_OK;

    LOCK(apimutex);

    ENTER_API("(id: %u, set: %p)", id, set);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */ 
    else if (!set) {
        ERROR_API("NULL set parameter");
        rc = SXM_E_FAULT;
    }
    /* set fields provided */
    else if (IS_WBMD_AUDIO_MODE()) {
        /* in WBMD mode User Catogories are not supported */
        rc = SXM_E_UNSUPPORTED;
    }
    else {
        CALL_AUDIO_IMPL_LOG(rc, set_category, id, set);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Sets lock object
 *
 * \param[in] set  lock object data to be set
 *
 * \retval SXM_E_OK     success 
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_set_lock(SXMAudioLockObject *set) {
    int rc;

    LOCK(apimutex);
    
    ENTER_API("(set: %p)", set);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */ 
    else if (set == NULL) {
        ERROR_API("NULL set parameter");
        rc = SXM_E_FAULT;
    }
    else {
 
        /* write lock object data to module */
        sxm_sxi_chan_attrib_cfg(SXI_ATTRIBUTE_APPLY_SKIP, set->skipped);
        sxm_sxi_chan_attrib_cfg(SXI_ATTRIBUTE_APPLY_LOCK, set->locked);
        
        rc = sxm_audio_util_set_channel_lock_attributes(set);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Gets lock object
 *
 * \param[in] get  lock object data to be get
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_get_lock(SXMAudioLockObject *get) {

    int rc;

    LOCK(apimutex);

    ENTER_API("(get: %p)", get);
    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else {
        rc = sxm_audio_util_get_channel_lock_attributes(get);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}


/*******************************************************************************//**
*
* \brief Sets sound object
*
* \param[in] self  sound object data to be set
*
* \retval SXM_E_OK     success 
* \retval SXM_E_STATE  audio service is not started
* \retval SXM_E_FAULT  null argument provided
* \retval SXM_E_INVAL  invalid parameter provided
*
*******************************************************************************/
SXESDK_API int sxm_audio_set_sound(SXMAudioSoundObject *self) {

    int rc = SXM_E_OK;
    int mute_status;

    LOCK(apimutex);
    
    ENTER_API("(self: %p)", self);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */
    else if (!self) {
        ERROR_API("NULL self parameter");
        rc = SXM_E_FAULT;
    }

    else {
        /* is new volume different from what is currently set */
        if (sound.volume != self->volume) {
        /* set new volume volume on the module */
            if ((rc = sxm_sxi_volume(self->volume)) == SXM_E_OK) {
                /* volume set OK update internal service volume value with data which was set */
                sound.volume = self->volume;
            } else {
                /* problem setting on module get out */
                ERROR_API("sxm_sxi_volume failed with %s", sxm_sdk_format_result(rc));
            }
        }
        /* is new tone data different from what is currently set */
        if ((rc == SXM_E_OK) && (memcmp(sound.tone, self->tone, TONE_SIZE) != 0)) {
        /*  set new tone values on module */
            if ((rc = sxm_sxi_tone(self->tone[BASS_OFFSET], self->tone[TREBLE_OFFSET])) == SXM_E_OK) {
                /* tone set OK update internal service tone value with data which was set */
                memcpy(sound.tone, self->tone, TONE_SIZE);
            } else {
                /* problem setting on module get out */
                ERROR_API("sxm_sxi_tone failed with %s", sxm_sdk_format_result(rc));
            }
        }
        /* is new equalizer data different from what is currently set */
        if ((rc == SXM_E_OK) && (memcmp(sound.equ, self->equ, EQUALIZER_SIZE) != 0)) {
            /* set new equalizer values on module */
            if ((rc = sxm_sxi_equalizer((INT8 *)self->equ)) == SXM_E_OK) {
                /* equalizer set OK update internal service tone value with data which was set */
                memcpy(sound.equ, self->equ, EQUALIZER_SIZE);
            } else {
                /* problem setting on module get out */
                ERROR_API("sxm_sxi_equalizer failed with %s", sxm_sdk_format_result(rc));
            }
        }

        /* is new mute data different from what is currently set */
        if  ((rc == SXM_E_OK) && ((rc = sxm_sxi_get_mute_status(&mute_status)) == SXM_E_OK) &&
                (self->mute != mute_status)) {
            /* set new mute values on module */
            if ((rc = sxm_sxi_mute(self->mute)) == SXM_E_OK) {
                /* mute set OK update internal service mute values with data which was set */
                sound.mute = self->mute;
            } else {
                /* problem setting on module get out */
                ERROR_API("sxm_sxi_mute failed with %s", sxm_sdk_format_result(rc));
            }
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    
    UNLOCK(apimutex);

    return rc;
} 


/*******************************************************************************//**
*
* \brief Enables tune start 
*
* \retval SXM_E_OK     success 
* \retval SXM_E_STATE  audio service is not started
*
*******************************************************************************/
SXESDK_API int sxm_audio_enable_tune_start(void) 
{
    int rc; 
    ChanSelectCfg chanSelectCfg;
    
    LOCK(apimutex);
    
    ENTER_API("");

    /* Is audio running ? */
    if(status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else {

        /* get the current channel select configuration */
        if((rc = sxm_sxi_get_chan_select_cfg(&chanSelectCfg)) == SXM_E_OK) {

            /* enable tune start (PlayPoint set to  SXI_ADV_IR_AUTO_SELECT) */
            rc = sxm_sxi_chan_select_cfg(chanSelectCfg.FeatureControl,SXI_ADV_IR_AUTO_SELECT, 
                chanSelectCfg.PlaySeconds,chanSelectCfg.ChannelScanInclude,
                chanSelectCfg.ChannelScanExclude);
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    
    UNLOCK(apimutex);

    return rc;
}

/*******************************************************************************//**
*
* \brief Disables tune start 
*
* \retval SXM_E_OK     success 
* \retval SXM_E_STATE  audio service is not started
*
*******************************************************************************/
SXESDK_API int sxm_audio_disable_tune_start(void) 
{
    int rc; 
    ChanSelectCfg chanSelectCfg;
    
    LOCK(apimutex);

    ENTER_API("");

    /* Is audio running ? */
    if(status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else {

        /* get the current channel select configuration */
        if((rc = sxm_sxi_get_chan_select_cfg(&chanSelectCfg)) == SXM_E_OK) {

            /* disable tune start (PlayPoint set to  SXI_ADV_IR_PLAY_AT_LIVE) */
            rc = sxm_sxi_chan_select_cfg(chanSelectCfg.FeatureControl,SXI_ADV_IR_PLAY_AT_LIVE, 
                chanSelectCfg.PlaySeconds, chanSelectCfg.ChannelScanInclude,
                chanSelectCfg.ChannelScanExclude);
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    
    UNLOCK(apimutex);
    
    return rc;
}


/*******************************************************************************//**
*
* \brief Sets the smart favorite channels
*
* \param[in] sidCount  a number of SIDs to be set
* \param[in] sids      an array of SIDs to be set
*
* \retval SXM_E_OK     success 
* \retval SXM_E_STATE  audio service is not started
* \retval SXM_E_FAULT  null argument provided
* \retval SXM_E_INVAL  invalid parameter provided
*
*******************************************************************************/
SXESDK_API int sxm_audio_set_smart_favorite(int sidCount, ushort *sids) 
{    
    int rc;
    
    LOCK(apimutex);

    ENTER_API("(sidCount: %d, sids: %p)", sidCount, sids);

	/* Is audio running ? */
	if (status.service != SXM_SERVICE_OK) {
		ERROR_API("Not started");
		rc = SXM_E_STATE;
	}
	else if ((sids == NULL) && (sidCount != 0)) {
		ERROR_API("NULL pointer provided");
		rc = SXM_E_FAULT;
	}
	else {
		/* set the smart favorite channels */
		rc = sxm_sxi_chan_attrib_list(SXI_ATTRIBUTE_APPLY_SMART_FAVORITE, sidCount, sids);
	}

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);

    return rc;
}

/*******************************************************************************//**
*
* \brief Enables Diagnostic Signal Mode
*
* \retval SXM_E_OK     success 
* \retval SXM_E_STATE  audio service is not started
*
*******************************************************************************/
SXESDK_API int sxm_audio_enable_diag_signal_status(void)
{
    int rc;

    LOCK(apimutex);

    ENTER_API("");

    /********************************************/
    /* STEP 1: DISABLE STATUS MONITOR           */
    /********************************************/
    /* disable default status monitor to signal strength */
    rc = sxm_sxi_status_mon(SXI_MONITOR_DISABLED, AUD_STATUS_MON_CNT, smon);


    /********************************************/
    /* STEP 2: ENABLE DIAGNOSTIC STATUS MONITOR */
    /********************************************/
    if(rc == SXM_E_OK)
        /* disable default status monitor to signal strength */
        rc = sxm_sxi_status_mon(SXI_MONITOR_ENABLED, AUD_STATUS_DIAG_MON_CNT, smon_diag);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);

    return rc; 
    
}


/*******************************************************************************//**
*
* \brief Disable Diagnostic Signal Mode
*
* \retval SXM_E_OK     success 
* \retval SXM_E_STATE  audio service is not started
*
*******************************************************************************/
SXESDK_API int sxm_audio_disable_diag_signal_status(void)
{
    int rc;

    LOCK(apimutex);

    ENTER_API("");

    /*********************************************/
    /* STEP 1: DISABLE DIAGNOSTIC STATUS MONITOR */
    /*********************************************/
    /* disable default status monitor to signal strength */
    rc = sxm_sxi_status_mon(SXI_MONITOR_DISABLED, AUD_STATUS_DIAG_MON_CNT, smon_diag);

    /********************************************/
    /* STEP 2: ENABLE STATUS MONITOR           */
    /********************************************/
    /* disable default status monitor to signal strength */
    if(rc == SXM_E_OK)
        rc = sxm_sxi_status_mon(SXI_MONITOR_ENABLED, AUD_STATUS_MON_CNT, smon);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);

    return rc; 

}

/*******************************************************************************//**
 *
 * \brief Sets the debugging level for the audio, sxi and link threads
 *
 * \param[in] debugLevel  debug level
 *
 * \retval SXM_E_OK    success
 * \retval SXM_E_STATE audio service is not running
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_set_debug(int debugLevel)
{
    int rc;

    LOCK(apimutex);

    /* Is there an audio service running ? */
    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    else
    {
        /* set the audio service thread debugging level */
        service->debug_level = (uint)debugLevel;
        DEBUG_API("debugLevel = %d", debugLevel);

        /* set the SXI thread debugging level */
        sxm_sxi_set_debug(debugLevel);

        rc = SXM_E_OK;
    }

    UNLOCK(apimutex);

    return rc;
}

/*******************************************************************************//**
*
* \brief Gets the debugging level for the audio, sxi and link threads
*
* \param[out] pDebugLevel  returned debug level
*
* \retval SXM_E_OK     success
* \retval SXM_E_STATE  audio service is not running
* \retval SXM_E_FAULT  null argument provided
*
*******************************************************************************/
SXESDK_API int sxm_audio_get_debug(int *pDebugLevel)
{
    int rc;

    LOCK(apimutex);

    ENTER_API("(pDebugLevel: %p)", pDebugLevel);

    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    else if (NULL == pDebugLevel)
    {
        rc = SXM_E_FAULT;
    }
    else
    {
        *pDebugLevel = (int)service->debug_level;
        DEBUG_API("debugLevel: %d", *pDebugLevel);
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
        
    UNLOCK(apimutex);

    return rc;
}


/************************************************************************
 *                                                                      *
 *            Update Interface                                          *
 *            ================                                          *
 *                                                                      *
 *    Only update selected parts of the data structures                 *
 *                                                                      *
 ************************************************************************/

/*******************************************************************************//**
*
* \brief Updates audio content object with fields requested
*
* \param[in]  sid   sid to update
* \param[in]  mask  specifies which fields of audio object need updating
* \param[out] ret   audio object which will get populated with fields requested
*
* \retval SXM_E_OK     success 
* \retval SXM_E_STATE  audio service is not started
* \retval SXM_E_FAULT  null argument provided
* \retval SXM_E_INVAL  invalid parameter provided
*
*******************************************************************************/
int sxm_audio_update_content(ushort sid, int mask, SXMAudioContentObject *ret) {

    int rc = SXM_E_OK;
    
    LOCK(apimutex);
    
    ENTER_API("(sid: %u, mask: %d, ret: %p)", sid, mask, ret);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }

    /* validate pointer not NULL */
    else if (!ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;
    /* need to handle -1 -2 -3 */
    } else if (sid >= MAX_AUDIO_CHAN) {
        ERROR_API("Invalid sid: %u", sid);
        rc = SXM_E_INVAL;
    /* this function can be used only if supported in current audio mode */
    } else if (!IS_SUPPORTED_AUDIO_API_IMPL(extract_pad)) {
        WARN_API("Unsupported Audio API (extract_pad)");
        rc = SXM_E_UNSUPPORTED;
    } else {
        /* NOTE: never do channel, use extract for that */

        /* update regular pad data if requested */
        if (mask & SXM_AUDIO_CONTENT_PAD) {
            sxm_audio_extract_pad_valid_internal(sid, &ret->pad, &ret->valid);
        }
        /* update extended pad data if requested */
        if ((mask & SXM_AUDIO_CONTENT_LAPAD)) {
            sxm_audio_extract_lapad_valid_internal(sid, &ret->lapad, &ret->valid);
        }

#if SXM_USE_PIX
        if (mask & SXM_AUDIO_CONTENT_PIX) {
            sxm_audio_extract_pix_image_valid_internal(sid, ret->pad.pid, ret->pix, &ret->valid);
        }
#endif
#if SXM_USE_EPG
        if (mask & SXM_AUDIO_CONTENT_EPG) {
            sxm_audio_extract_epg_program_valid_internal(sid, ret->program, &ret->valid);
        }
#endif
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    
    UNLOCK(apimutex);
    
    return rc;
}

/*******************************************************************************//**
*
* \brief Updates radio content object with fields requested
*
* \param[in]  mask  specifies which fields of radio object need updating
* \param[out] ret   radio object which will get populated with fields requested
*
* \retval SXM_E_OK     success 
* \retval SXM_E_STATE  audio service is not started
* \retval SXM_E_FAULT  null argument provided
*
*******************************************************************************/
int sxm_audio_update_radio_all(int mask, SXMAudioRadioAllObject *ret) {

    int rc = SXM_E_OK;

    LOCK(apimutex);

    ENTER_API("(mask: %d, ret: %p)", mask, ret);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */
    else if (!ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;
    } else {
        /* update the filed as it done for regular extraction */
        LOCK(radiomutex);
        ret->updated = service->radio;
        UNLOCK(radiomutex);

        /* update radio information if requested */
        if ((mask & SXM_AUDIO_RADIO_RADIO) && sxm_sxi_extract_radio(&ret->radio) == SXM_E_OK) {
            /* radio fields data successfully updated and is valid */
            ret->valid |= SXM_AUDIO_RADIO_RADIO;
        }
        /* update package information if requested */
        if ((mask & SXM_AUDIO_RADIO_PACKAGE) && sxm_sxi_extract_package(&ret->package) == SXM_E_OK) {
            /* package fields data successfully updated and is valid */
            ret->valid |= SXM_AUDIO_RADIO_PACKAGE;
        }
        /* update subscription information if requested */
        if ((mask & SXM_AUDIO_RADIO_SUBS) && sxm_sxi_extract_subscription(&ret->subscription) == SXM_E_OK) {
            /* subscription fields data successfully updated and is valid */
            ret->valid |= SXM_AUDIO_RADIO_SUBS;
        }
        /* update time information if requested */
        if ((mask & SXM_AUDIO_RADIO_TIME) && sxm_sxi_extract_time(&ret->time) == SXM_E_OK) {
            /* time fields data successfully updated and is valid */
            ret->valid |= SXM_AUDIO_RADIO_TIME;
        }
        /* update display information if requested */
        if ((mask & SXM_AUDIO_RADIO_DISPLAY) && sxm_sxi_extract_display(&ret->display) == SXM_E_OK) {
            /* display fields data successfully updated and is valid */
            ret->valid |= SXM_AUDIO_RADIO_DISPLAY;
        }
        /* update signal information if requested */
        if ((mask & SXM_AUDIO_RADIO_SIGNAL) && sxm_sxi_extract_signal(&ret->signal) == SXM_E_OK) {
            /* signal fields data successfully updated and is valid */
            ret->valid |= SXM_AUDIO_RADIO_SIGNAL;
        }
        /* update event information if requested */
        if ((mask & SXM_AUDIO_RADIO_EVENT) && sxm_sxi_extract_event(&ret->event) == SXM_E_OK) {
            /* event fields data successfully updated and is valid */
            ret->valid |= SXM_AUDIO_RADIO_EVENT;
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    
    UNLOCK(apimutex);
    
    return rc;
}


/*******************************************************************************//**
*
* \brief Generated channel change callback on live mode entry
*
*
*******************************************************************************/
void sxm_audio_do_new_chan_from_mode_change_callback(void) {
    CALL(content, SXM_AUDIO_CALLBACK_CURRENT, last_tune);
}


/*******************************************************************************
 *
 *                              Audio Tune
 *
 ******************************************************************************/

/* The service as a part of HLA doesn't have its own status, it uses HLA status. */
#define IS_SERVICE_RUNNING_OK() sxm_hla_audio_is_started()

/* In order to be sure that HLA is not stopped in the middle of operation, shared lock has to be used */
#define SERVICE_LOCK_SHARED() sxm_hla_service_shared_lock()
#define SERVICE_UNLOCK() sxm_hla_service_unlock()


/* Audio Tune operational states */
typedef enum {
    /* steady states */
    ATU_IDLE_MODE,
    /* channel tune transitional state */
    ATU_CH_TUNE_IN_PROGRESS,
} ATU_OP_STATE;

/* Audio Tune message types */
typedef enum {
    ATU_CHANNEL_SELECT,
} ATU_MSG_TYPE;

typedef struct {
    int type;
    int id;
    int cat;
    int overrides;
    int routing;
} ATU_CONFIG_TUNE;

typedef struct {
    ATU_OP_STATE state;
    void(*callback)(int, int);
    BOOL callbackEnabled;
} ATU_SERVICE_STRUCT;

static ATU_SERVICE_STRUCT atu;

/* Helper macros for sending messages to the service
   1. ATU_SEND(msg, var) to send a service specific message with data from 'var'
   2. ATU_SEND(msg) to send a service specific message with no data
*/
#define ATU_SEND(...) sxm_atu_send_message( \
    HLA_MSG_ARG_TYPE(__VA_ARGS__), \
    HLA_MSG_ARG_DATA_PTR(__VA_ARGS__), \
    HLA_MSG_ARG_DATA_SIZE(__VA_ARGS__))

static BOOL sxm_atu_send_message(ATU_MSG_TYPE msgType, const void * msgData, uint msgSize);

#define IS_ATU_CURRENTLY_ON() (atu.state != ATU_IDLE_MODE)
#define IS_ATU_CUR_PROCESSING_REQ_STATE() (atu.state == ATU_CH_TUNE_IN_PROGRESS)

#define CHANGE_SERVICE_STATE(newState) (atu.state = newState)

#define ARG_TYPE(...) EXPAND(GET_ARG_1(__VA_ARGS__))
#define ARG_DETAIL(...) EXPAND(GET_ARG_2(__VA_ARGS__,ATU_DETAIL_NONE))
#define ARG_VALUE(...) EXPAND(GET_ARG_3(__VA_ARGS__,0,0))

#define NOTIFY_APP(t,d,v) sxm_atu_req_app_callback(SET_ATU_CALLBACK_STATUS_VAL(t,d,v))
#define NOTIFY(...) EXPAND(NOTIFY_APP(ARG_TYPE(__VA_ARGS__),ARG_DETAIL(__VA_ARGS__),ARG_VALUE(__VA_ARGS__)))

/*******************************************************************************
 *
 * Function    :  sxm_atu_start
 *
 * Description :  This function starts Audio Tune service.
 *
 * Parameters  :
 *          1  :  callback = pointer to callback function which will get called when application
 *             :  need to be notified by the service.
 *
 * Returns     :  SXM_E_OK on successful start error code otherwise
 *
 * Note        :  A part of HLA initialization procedure
 *             :  Executed under exclusive lock. Must be free of other HLA locks.
 ********************************************************************************/
int sxm_atu_start(void(*callback)(int, int)) {

    atu.state = ATU_IDLE_MODE;
    atu.callback = callback;
    atu.callbackEnabled = TRUE;

    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  sxm_atu_stop
 *
 * Description :  This function stops Audio Tune service and frees up its resources.
 *
 * Parameters  :
 *
 * Returns     :
 *             :
 *
 * Note        :  A part of HLA termination procedure
 *             :  Executed under exclusive lock. Must be free of other HLA locks.
 ********************************************************************************/
void sxm_atu_stop(void) {

    atu.callbackEnabled = FALSE;
}

/*******************************************************************************//**
 *
 * \brief Enables/disables application level callbacks
 *
 * The routine provides ability to turn on/off application level callbacks. The
 * service will continue to run even if application callbacks are disabled. This
 * is used to save CPU cycles where application may be in mode where callbacks for
 * a particular service are not needed. Internally to the service it will eliminate
 * additional context switches associated with performing callback.
 *
 * \param[in] enable  TRUE list change callbacks are enabled and FALSE otherwise
 *
 ********************************************************************************/
void sxm_audio_tune_application_callback_enable(BOOL enable) {

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        atu.callbackEnabled = enable;
    }
    SERVICE_UNLOCK();
}

/*******************************************************************************//**
*
* \brief Queues the request for audio tune to the channel specified by its SID
*
* \param[in] sid       sid of the channel to be tuned to
* \param[in] overrides overrides channel selection limits
*
* \return request queueing status
*
*******************************************************************************/
ATU_REQ_STATUS sxm_audio_tune_sid(int sid, int overrides)
{
    ATU_REQ_STATUS rc = ATU_REQ_SUCCESS;
    ATU_CONFIG_TUNE tune;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        if (SXI_CHANIDORSID_MIN_NUM <= sid && sid <= SXI_SP_MAX_SID && !(overrides & ~SXI_OVERRIDE_MASK)) {

            tune.type = SXI_USE_SID_TO_TUNE;
            tune.id = sid;
            tune.cat = 0;
            tune.overrides = overrides;
            tune.routing = SXI_I2S_PATH_ENABLED;

            if (!ATU_SEND(ATU_CHANNEL_SELECT, tune)) {
                rc = ATU_REQ_FAIL_PROBLEM_QUEUEING_REQUEST;
            }
        } else {
            rc = ATU_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM;
        }
    } else {
        rc = ATU_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************//**
*
* \brief Queues the request for audio tune to the channel specified by its Channel ID
*
* \param[in] chan      channel id of the channel to be tuned to
* \param[in] overrides overrides channel selection limits
*
* \return request queueing status
*
*******************************************************************************/
ATU_REQ_STATUS sxm_audio_tune(int chan, int overrides)
{
    ATU_REQ_STATUS rc = ATU_REQ_SUCCESS;
    ATU_CONFIG_TUNE tune;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        if (SXI_CHANIDORSID_MIN_NUM <= chan && chan <= SXI_SP_MAX_CHANID && !(overrides & ~SXI_OVERRIDE_MASK)) {

            tune.type = SXI_USE_CHAN_TO_TUNE;
            tune.id = chan;
            tune.cat = 0;
            tune.overrides = overrides;
            tune.routing = SXI_I2S_PATH_ENABLED;

            if (!ATU_SEND(ATU_CHANNEL_SELECT, tune)) {
                rc = ATU_REQ_FAIL_PROBLEM_QUEUEING_REQUEST;
            }
        } else {
            rc = ATU_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM;
        }
    } else {
        rc = ATU_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************//**
*
* \brief Queues the request for audio tune to the next accessible channel
*        in the specified category
*
* \param[in] chan      base channel id
* \param[in] cat       category id
* \param[in] overrides overrides channel selection limits
*
* \return request queueing status
*
*******************************************************************************/
ATU_REQ_STATUS sxm_audio_tune_chan_up(int chan, int cat, int overrides)
{
    ATU_REQ_STATUS rc = ATU_REQ_SUCCESS;
    ATU_CONFIG_TUNE tune;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        if (SXI_CHANIDORSID_MIN_NUM <= chan && chan <= SXI_SP_MAX_CHANID && !(overrides & ~SXI_OVERRIDE_MASK) &&
            ((SXI_CATID_MIN_NUM <= cat && cat <= SXI_CATID_MAX_NUM) || SXI_CATID_ALL_NUM == cat)) {

            tune.type = SXI_CAT_UP_TUNE;
            tune.id = chan;
            tune.cat = cat;
            tune.overrides = overrides;
            tune.routing = SXI_I2S_PATH_ENABLED;

            if (!ATU_SEND(ATU_CHANNEL_SELECT, tune)) {
                rc = ATU_REQ_FAIL_PROBLEM_QUEUEING_REQUEST;
            }
        } else {
            rc = ATU_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM;
        }
    } else {
        rc = ATU_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************//**
*
* \brief Queues the request for audio tune to the previos accessible channel
*        in the specified category
*
* \param[in] chan      base channel id
* \param[in] cat       category id
* \param[in] overrides overrides channel selection limits
*
* \return request queueing status
*
*******************************************************************************/
ATU_REQ_STATUS sxm_audio_tune_chan_dn(int chan, int cat, int overrides)
{
    ATU_REQ_STATUS rc = ATU_REQ_SUCCESS;
    ATU_CONFIG_TUNE tune;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        if (SXI_CHANIDORSID_MIN_NUM <= chan && chan <= SXI_SP_MAX_CHANID && !(overrides & ~SXI_OVERRIDE_MASK) &&
            ((SXI_CATID_MIN_NUM <= cat && cat <= SXI_CATID_MAX_NUM) || SXI_CATID_ALL_NUM == cat)) {

            tune.type = SXI_CAT_DWN_TUNE;
            tune.id = chan;
            tune.cat = cat;
            tune.overrides = overrides;
            tune.routing = SXI_I2S_PATH_ENABLED;

            if (!ATU_SEND(ATU_CHANNEL_SELECT, tune)) {
                rc = ATU_REQ_FAIL_PROBLEM_QUEUEING_REQUEST;
            }
        } else {
            rc = ATU_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM;
        }
    } else {
        rc = ATU_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
    }
    SERVICE_UNLOCK();

    return rc;
}

static void sxm_atu_req_app_callback(uint cb_status) {

    if (atu.callbackEnabled) {
        sxm_callback_req(atu.callback, SXM_AUDIO_CALLBACK_AUDIO_TUNE, cb_status);
    }
}

static void sxm_atu_process_channel_select_req_int(const ATU_CONFIG_TUNE * tune)
{
    /* Tune is not allowed during Host Playback */
    if (TRUE == sxm_hap_is_playback_in_progress()) {
        NOTIFY(ATU_OPERATION_FAIL, ATU_OPERATION_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
    } else if (!IS_ATU_CUR_PROCESSING_REQ_STATE()) {
        if (sxm_sxi_tune(tune->type, tune->id, tune->cat, tune->overrides, tune->routing) == SXM_E_OK) {
            CHANGE_SERVICE_STATE(ATU_CH_TUNE_IN_PROGRESS);
        } else {
            NOTIFY(ATU_OPERATION_FAIL, ATU_FAIL_SXI_ERROR);
        }
    } else {
        NOTIFY(ATU_OPERATION_FAIL, ATU_BUSY_PROCESSING_PREV_REQ);
    }
}

void sxm_atu_process_channel_select_ind(const AudioTune * ind) {

    switch (atu.state) {
        case ATU_CH_TUNE_IN_PROGRESS:
            switch (ind->code) {
                case IC_NOMINAL:
                    CHANGE_SERVICE_STATE(ATU_IDLE_MODE);
                    NOTIFY(ATU_OPERATION_SUCCESS, ATU_CHANNEL_SELECT_SUCCESS, ind->sid);
                    /* update tuned channel */
                    last_tune = ind->sid;
                    break;
                case IC_NO_CHAN:
                    CHANGE_SERVICE_STATE(ATU_IDLE_MODE);
                    NOTIFY(ATU_OPERATION_FAIL, ATU_CHANNEL_SELECT_FAIL, ind->code);
                    break;
                default:
                    /* ignore this indication because it shouldn't be a result of audio tune,
                        but it can be a delayed/repeated indication generated as a result of
                        previous commands */
                    break;
            }
            break;
        default:
            break;
    }
}

void sxm_atu_process_display_advisory_ind(const SXMDisplay * ind) {

    switch(ind->code) {
        case IC_CHAN_UNAVAIL:
        case IC_CHAN_UNSUB:
        case IC_CHAN_LOCKED:
        case IC_CHAN_MATURE:
        case IC_SUB_UPDATE:
            switch (atu.state) {
                case ATU_CH_TUNE_IN_PROGRESS:
                    CHANGE_SERVICE_STATE(ATU_IDLE_MODE);
                    NOTIFY(ATU_OPERATION_FAIL, ATU_CHANNEL_SELECT_FAIL, ind->code);
                    break;
                default:
                    break;
            }
            break;
        default:
            break;
    }
}

void sxm_atu_process(uint msgType, const void * msgData, uint msgSize)
{
    switch (msgType) {
        case ATU_CHANNEL_SELECT:
            if (NULL != msgData && sizeof(ATU_CONFIG_TUNE) == msgSize) {
                sxm_atu_process_channel_select_req_int((const ATU_CONFIG_TUNE *)msgData);
            }
            break;
        default:
            break;
    }
}

/*******************************************************************************
*
* Function    :  sxm_atu_send_message
*
* Description :  Sends a service-specific message
*
* Parameters  :  msgType       - message type
*                msgData       - pointer to message data
*                msgSize       - message data size in bytes
*
* Returns     :  Returns TRUE if successful and FALSE otherwise
********************************************************************************/
BOOL sxm_atu_send_message(ATU_MSG_TYPE msgType, const void * msgData, uint msgSize)
{
    return sxm_hla_audio_send_any_message(HLA_ATU_SPECIFIC, msgType, msgData, msgSize, FALSE);
}


/////////////////////////////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////////////////////////////////////////////////////////////////////////////////////////
/////////////////////////////////////////////////////////////////////////////////////////////////////////////////

#if (SXM_USE_WBMD && SXM_USE_WBMD_AUDIO)

/*******************************************************************************//**
 *
 * \brief Runs the audio startup sequence on the user thread
 * 
 * The routine starts the wmbd audio services including hla audio, wbmd, bcatlogo, sportslogo, cclogo and gmd.
 * The high level audio services are enabled by having a valid callback for
 * the CONTENT function defined, see SXMAudioCallbacks *cbs for more information.
 * For the High Level Audio (HLA), the application developer needs to adopt the design 
 * methodology to synchronize each High Level Audio (HLA) operation with the corresponding 
 * callback before any other request is to be issued. This also applies to direct SXi 
 * requests while HLA is in transitional states waiting for operation to complete. An 
 * application designer ignoring this methodology will result in HLA race conditions 
 * and other undesirable behavior.
 * 
 * It will enable the Satellite Module using the configured GPIO lines described
 * in the Installation Design Guide. Issuing a sxm_audio_stop command will disable
 * the Satellite Module using the same GPIO lines.
 * 
 * The module-level callback is described in the "Error Detection and Reporting"    
 * section of the SX-9845-0340 Introduction Design Guide is invoked with two
 * parameters - type and param - where type is one of several SDK Callback (event)
 * types defined in sxm_sdk.h, and param is a context (type) sensitive parameter,
 * such as an SXE error code.
 *
 * \param[in] callback    a user-supplied routine that will receive audio event indications
 * \param[in] cbs         a pointer to a list of custom callbacks
 * \param[in] debugLevel  the debug level for the audio module
 * \param[in] startParam  audio start params in case if the caller wishes to make a tune
 *                        as soon as the SXe allows it. Passing \p NULL means no
 *                        initial tune.
 * 
 * \retval SXM_E_OK       success
 * \retval SXM_E_STATE    already started
 * \retval SXM_E_ERROR    general error
 * \retval SXM_E_FAULT    null parameter
 * \retval SXM_E_NOMEM    memory allocation failed
 * \retval SXM_E_THREAD   thread creation failed
 * \retval SXM_E_PIPE     no radio device 
 * \retval SXM_E_TIMEOUT  timeout waiting for response from module
 * \retval SXM_E_INVAL    parameter not in the expected range
 * \retval SXM_E_RESET    audio service was not able to be created
 * \retval SXM_E_UNSUPPORTED the WBMD Mode is not supported
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_start_wbmd(void (*callback)(int, int), SXMAudioCallbacks *cbs,
                                    const SXMAudioStartParam *startParam, int debugLevel)
{
    int rc;
    SXMAudioStartComponent comp = SXM_AUDIO_STC_INIT;
    SXMSdkConfig config;
    /* keeps stopper functions for: wbmd, cclogo, bcatimage, slogo, gmd and pix */
    INT32 (*aStoppers[AUD_WBMD_SERVICES_COUNT + 3])(void) = {NULL, NULL, NULL, NULL, NULL, NULL};
    int idx = 0;
    int adjustedDebugLevel = (int)audio_adjusted_debug_level((uint)debugLevel);

    ENTER_START_API(debugLevel,
                    "(callback: %p, cbs: %p, startParam: %p, debugLevel: %d)"
                    " adjustedDebugLevel: %d",
                    callback, cbs, startParam, debugLevel, adjustedDebugLevel);

    switch (0) { default: {
        AUDIO_SERVICE_MODE mode;
        SXMWBMDRequestCallback wbmd_req_cb;
        UINT8 wbmd_req_filter;
        const AUDIO_API_IMPL * mode_impl;

        /* WBMD and GMD callbacks are mandatory */
        if ((cbs == NULL) || (cbs->wbmd == NULL) || (cbs->gmd == NULL)) {
            ERROR_API("Mandatory callbacks are not provided");
            rc = SXM_E_FAULT;
            break;
        }

        if (cbs->wbmd_request != NULL) {
            mode = WBMD_AUDIO_MODE;
            wbmd_req_cb = cbs->wbmd_request;
            wbmd_req_filter = cbs->wbmd_request_filter;
            mode_impl = &sxm_audio_wbmd_impl;
        }
        else {
            mode = RETROFIT_AUDIO_MODE;
            wbmd_req_cb = sxm_audio_retrofit_callback;
            wbmd_req_filter = SXM_WBMD_FILTER_REPEAT_MREF | SXM_WBMD_FILTER_FOLLOWUP_EVT;
            mode_impl = &sxm_audio_retrofit_impl;
        }

        /* start AUDIO */
        rc = audio_init_internal(mode, mode_impl, callback, cbs, startParam, debugLevel);
        if (rc != SXM_E_OK) {
            ERROR_API("Failed to initialize Audio, rc=%d", rc);
            break;
        }
        aStoppers[idx++] = &audio_destroy_internal;

        /* start WBMD */
        comp = SXM_AUDIO_STC_WBMD;

        /* Delay before WBMD start to work around radio's "service not subscribed" issue */
        rc = sxm_sdk_get_config(&config);
        if (rc != SXM_E_OK) {
            /* Cannot read config... strange, but whatever */
            config.wbmdDelayTime = 0;
        }

        if (config.wbmdDelayTime > 0) {
            sxm_usleep(config.wbmdDelayTime * SXM_MICROSEC_PER_MILLISEC);
        }

        rc = sxm_wbmd_start(cbs->wbmd, adjustedDebugLevel);
        if (rc != SXM_E_OK) {
            ERROR_API("Failed to start WBMD, rc=%d", rc);
            break;
        }
        aStoppers[idx++] = &sxm_wbmd_stop;
        rc = sxm_wbmd_request(wbmd_req_cb, wbmd_req_filter);
        if (rc != SXM_E_OK) {
            ERROR_API("Failed to set WBMD request, rc=%d", rc);
            break;
        }
#if SXM_USE_GMD
        /* start GMD */
        comp = SXM_AUDIO_STC_GMD;
        rc = sxm_gmd_start(cbs->gmd, adjustedDebugLevel);
        if (rc != SXM_E_OK) {
            ERROR_API("Failed to start GMD, rc=%d", rc);
            break;
        }
        aStoppers[idx++] = &sxm_gmd_stop;
#endif

        comp = SXM_AUDIO_STC_START;
        rc = audio_start_internal(startParam == NULL, debugLevel);
        if (rc != SXM_E_OK) {
            ERROR_API("Failed to start Audio, rc=%d", rc);
            break;
        }
        aStoppers[idx++] = &sxm_hla_audio_stop;
        aStoppers[idx++] = &audio_service_stop_unlocked;

#if (SXM_USE_CCLOGO)
        /* start CCLOGO */
        if (cbs->cclogo != NULL) {
            comp = SXM_AUDIO_STC_CCLOGO;
            rc = sxm_cclogo_start(cbs->cclogo, adjustedDebugLevel);
            if (rc != SXM_E_OK) {
                ERROR_API("Failed to start CCLOGO, rc=%d", rc);
                break;
            }
            aStoppers[idx++] = &sxm_cclogo_stop;
            /* Set the request callback if it has been provided */
            if (cbs->cclogo_request != NULL) {
                rc = sxm_cclogo_request(cbs->cclogo_request, cbs->cclogo_request_ctx);
                if (rc != SXM_E_OK) {
                    ERROR_API("Failed to set CCLOGO request, rc=%d", rc);
                    break;
                }
            }
        }
#endif
#if SXM_USE_BCATIMAGE
        /* start BCATIMAGE */
        if (cbs->bcatimage != NULL) {
            comp = SXM_AUDIO_STC_BCATIMAGE;
            rc = sxm_bcatimage_start(cbs->bcatimage, adjustedDebugLevel);
            if (rc != SXM_E_OK) {
                ERROR_API("Failed to start BCATIMAGE, rc=%d", rc);
                break;
            }
            aStoppers[idx++] = &sxm_bcatimage_stop;
            /* Set the request callback if it has been provided */
            if (cbs->bcatimage_request != NULL) {
                rc = sxm_bcatimage_request(cbs->bcatimage_request, cbs->bcatimage_request_ctx);
                if (rc != SXM_E_OK) {
                    ERROR_API("Failed to set BCATIMAGE request, rc=%d", rc);
                    break;
                }
            }
        }
#endif
#if SXM_USE_SPORTSLOGO
        /* start SPORTSLOGO */
        if (cbs->slogo != NULL) {
            comp = SXM_AUDIO_STC_SPORTSLOGOS;
            rc = sxm_sportslogo_start(cbs->slogo, adjustedDebugLevel);
            if (rc != SXM_E_OK) {
                ERROR_API("Failed to start SPORTSLOGO, rc=%d", rc);
                break;
            }
            aStoppers[idx++] = &sxm_sportslogo_stop;
            /* Set the request callback if it has been provided */
            if (cbs->slogo_request != NULL) {
                rc = sxm_sportslogo_request(cbs->slogo_request, cbs->slogo_request_ctx);
                if (rc != SXM_E_OK) {
                    ERROR_API("Failed to set SPORTSLOGO request, rc=%d", rc);
                    break;
                }
            }
        }
#endif
#if SXM_USE_PIX
        /* start PIX */
        if (cbs->pix != NULL) {
            comp = SXM_AUDIO_STC_PIX;
            rc = sxm_pix_start(cbs->pix, adjustedDebugLevel);
            if (rc != SXM_E_OK) {
                ERROR_API("Failed to start PIX, rc=%d", rc);
                break;
            }
            aStoppers[idx++] = &sxm_pix_stop;
            /* Set the request callback if it has been provided */
            if (cbs->pix_request != NULL) {
                rc = sxm_pix_request(cbs->pix_request, cbs->pix_request_filter);
                if (rc != SXM_E_OK) {
                    ERROR_API("Failed to set PIX request, rc=%d", rc);
                    break;
                }
            }
        }
#endif
    }}

    /* clean up if something in start sequence failed to start */
    if (rc != SXM_E_OK) {
        SXMAudioErrno err;
        err.type = SXM_AUDIO_ERRNO_TYPE_START;
        err.data.audioStart.component = comp;
        err.data.audioStart.code = rc;
        gAudioErrno = err;
        /* call the stop function in reversed order */
        while (idx-- > 0) {
            const INT32 localRc = aStoppers[idx]();
            if (localRc != SXM_E_OK) {
                ERROR_API("Function %p [idx=%d] returned %d",
                    aStoppers[idx], idx, localRc);
            }
        }
    }
    else {
        gAudioErrno.type = SXM_AUDIO_ERRNO_TYPE_NONE;
    }

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Stops the wbmd audio service
 * 
 * The function will disable the Satellite Module using the configured GPIO lines
 * described in the Installation Design Guide. Issuing a ::sxm_audio_start command
 * will enable the Satellite Module using the same GPIO lines.
 * 
 * The ::sxm_audio_status and ::sxm_audio_stop routines are the same entry points
 * as the low-level interface. 
 * 
 * The application interfacing to the SXe SDK must not use the audio service
 * callback thread to initiate a sxm_audio_stop(). In this context, the api
 * is designed to return \b SXM_E_BUSY and shall never return \b SXM_E_OK. 
 *
 * \param[in] powermode  the SXM Module power down mode
 *
 * \return SXM_E_OK for successful, else failure code of the first failure in stop sequence
 * 
 * \note
 * A normal power down (PowerMode=0) stores current values of persistent
 * parameters to NVM. A factory default power down (PowerMode=1) clears all
 * persistent parameters to their factory default values.
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_stop_wbmd(int powermode) {
    return audio_stop_internal(powermode);
}

/*******************************************************************************//**
 *
 * \brief Extracts WBMD category object 
 * 
 * The returned category object for specified category.
 *
 * \param[in]  category                 category number corresponding to the one extracted
 * \param[out] ret                      pointer to category object which will get populated
 * \param[in]  subscribedSidOnlyFiter   include only subscribed sid's in data
 *
 * \retval SXM_E_OK     success 
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 * \retval SXM_E_INVAL  invalid category id provided
 * \retval SXM_E_NOENT  No entries
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_category_wbmd(byte category, SXMAudioCategoryObjectWbmd *ret, BOOL subscribedSidOnlyFiter) {
    int rc = SXM_E_OK;

    LOCK(apimutex);

    ENTER_API("(category: %u, ret: %p, subscribedSidOnlyFiter: %d)",
              category, ret, subscribedSidOnlyFiter);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else if (NULL == ret) {
        ERROR_API("NULL ret");
        rc = SXM_E_FAULT;
    }
    else {
        CALL_AUDIO_IMPL_LOG(rc, extract_category_wbmd, category, &ret->catInfo, subscribedSidOnlyFiter);
#if SXM_USE_BCATIMAGE
        if (SXM_E_OK == rc) {
            /* check if need background image as well */
            ret->bCatImageValid = FALSE;
            if (ret->pBcatImage != NULL) {
                if (sxm_bcatimage_extract_image(category, ret->pBcatImage) == SXM_E_OK) {
                    ret->bCatImageValid = TRUE;
                }
            }
        }
#endif
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts WBMD category list
 * 
 * The routine returns a list of  categories.
 *
 * \param[out] ret  category list
 * \param[in]  subscribedSidOnlyFiter   include only subscribed sid's in data
 *
 * \retval SXM_E_OK     success 
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 * \retval SXM_E_NOENT  No entries
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_category_list_wbmd(SXMAudioCategoryListWbmd *ret, BOOL subscribedSidOnlyFiter) {
    int rc = SXM_E_OK;

    LOCK(apimutex);

    ENTER_API("(ret: %p, subscribedSidOnlyFiter: %d)", ret, subscribedSidOnlyFiter);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else if (ret == NULL) {
        ERROR_API("NULL ret");
        rc = SXM_E_FAULT;
    }
    else {
        CALL_AUDIO_IMPL_LOG(rc, extract_category_list_wbmd, ret, subscribedSidOnlyFiter);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts WBMD super category object 
 * 
 * The returned super category object for specified super category.
 *
 * \param[in]  scategory super category number corresponding to the one extracted
 * \param[out] ret       pointer to super category object which will get populated
 *
 * \retval SXM_E_OK     success 
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 * \retval SXM_E_INVAL  invalid category id provided
 * \retval SXM_E_NOENT  No entries
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_super_category_wbmd(byte scategory, SXMAudioSuperCategoryObjectWbmd *ret) {
    int rc = SXM_E_OK;

    LOCK(apimutex);

    ENTER_API("(supercategory: %u, ret: %p)", scategory, ret);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else if (NULL == ret) {
        ERROR_API("NULL ret");
        rc = SXM_E_FAULT;
    }
    else {
        CALL_AUDIO_IMPL_LOG(rc, extract_super_category_wbmd, scategory, &ret->superCatInfo);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts WBMD super category list
 * 
 * The routine returns a list of super categories.
 *
 * \param[out] ret  super category list
 *
 * \retval SXM_E_OK     success 
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 * \retval SXM_E_NOENT  No entries
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_super_category_list_wbmd(SXMAudioSuperCategoryListWbmd *ret) {
    int rc = SXM_E_OK;

    LOCK(apimutex);

    ENTER_API("(ret: %p)", ret);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else if (ret == NULL) {
        ERROR_API("NULL ret");
        rc = SXM_E_FAULT;
    }
    else {
        CALL_AUDIO_IMPL_LOG(rc, extract_super_category_list_wbmd, &ret->superCatList);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts WBMD channel list for specific category
 * 
 * The routine returns a list of channels.
 *
 * \param[in]  category  category for which channel list is compiled (0xff all categories)
 * \param[out] ret  channel  list
 * \param[in]  subscribedSidOnlyFiter   include only subscribed sid's in data
 *
 * \retval SXM_E_OK     success 
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 * \retval SXM_E_NOENT  No entries
 * \retval SXM_E_INVAL  invalid argument value provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_channel_list_wbmd(byte category, SXMAudioChannelListWbmd *ret, BOOL subscribedSidOnlyFiter) {
    int rc = SXM_E_OK;

    LOCK(apimutex);

    ENTER_API("(category: %u, ret: %p, subscribedSidOnlyFiter: %d)",
              category, ret, subscribedSidOnlyFiter);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else if (!ret) {
        ERROR_API("NULL ret");
        rc = SXM_E_FAULT;
    }
    else {
        CALL_AUDIO_IMPL_LOG(rc, extract_channel_list_wbmd, category, ret, subscribedSidOnlyFiter);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts WBMD channel for specific sid
 * 
 * The routine returns a channel object.
 *
 * \param[in]  sid
 * \param[out] ret  channel  
 * \param[in]  subscribedSidOnlyFiter include only subscribed sid's in data
 * \param[in] bckgnd    Indicates whether the image being requested is dark background 
 *                      (SXM_CCLOGO_BCKGND_DARK) or light (SXM_CCLOGO_BCKGND_LIGHT).
 *
 * \retval SXM_E_OK     success 
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 * \retval SXM_E_NOENT  No entries
 *
 *******************************************************************************/

SXESDK_API int sxm_audio_extract_channel_wbmd(ushort sid, SXMAudioChannelObjectWbmd *ret, BOOL subscribedSidOnlyFiter, UINT8 bckgnd) {
    int rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("(sid: %u, ret: %p, subscribedSidOnlyFiter: %d, bckgnd: %u)",
              sid, ret, subscribedSidOnlyFiter, bckgnd);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    } else if (!ret) {
        ERROR_API("NULL ret");
        rc = SXM_E_FAULT;
    } else {
        CALL_AUDIO_IMPL_LOG(rc, extract_channel_wbmd, sid, ret, subscribedSidOnlyFiter, bckgnd);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts WBMD content for selected SID.
 * 
 * The routine returns a Wideband Metadata (WBMD) content object for a given SID.
 *
 * \param[in] sid                       SID to read. 
 * \param[out] ret                      Pointer to user memory to save results in. 
 * \param[in]  subscribedSidOnlyFiter   include only subscribed sid's in data
 * \param[in] bckgnd                    Indicates whether the image being requested is dark background 
 *                                      (SXM_CCLOGO_BCKGND_DARK) or light (SXM_CCLOGO_BCKGND_LIGHT).
 *
 * \retval SXM_E_OK                     success 
 * \retval SXM_E_STATE                  audio service is not started
 * \retval SXM_E_FAULT                  null argument provided
 * \retval SXM_E_NOENT                  No entries
 * \retval SXM_E_INVAL                  Invalid SID value provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_content_wbmd(ushort sid, 
                                                SXMAudioContentObjectWbmd *ret,
                                                BOOL subscribedSidOnlyFiter, 
                                                UINT8 bckgnd) {
    int rc;

    LOCK(apimutex);
    ENTER_API("(sid: %u, ret: %p, bckgnd: %u)", sid, ret, bckgnd);
    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Service is not started");
        rc = SXM_E_STATE;
    }
    else if (ret == NULL) {
        ERROR_API("Zero return pointer");
        rc = SXM_E_FAULT;
    }
    else if (sid > SXI_SP_MAX_SID) {
        ERROR_API("SID is out of range");
        rc = SXM_E_INVAL;
    }
    else {
        CALL_AUDIO_IMPL_LOG(rc, extract_content_wbmd, sid, SXM_TRIGGER_CACHE, ret, subscribedSidOnlyFiter, bckgnd);
    }
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts WBMD content for selected PID on SID.
 *
 * The routine returns a Wideband Metadata (WBMD) track information for a given SID/PID.
 *
 * \param[in] sid                       SID to read
 * \param[in] pid                       PID of track to extract
 * \param[out] p                        Parsed legacy PAD structure, if valid (non-NULL) pointer is provided
 * \param[out] cut                      Extracted SXM_WBMD_CUT structure, if valid (non-NULL) pointer is provided
 * \param[out] prog                     Extracted SXM_WBMD_PROGRAM structure, if valid (non-NULL) pointer is provided
 * \param[out] seg                      Extracted SXM_WBMD_SEGMENT structure, if valid (non-NULL) pointer is provided
 *
 * \retval SXM_E_OK                     success
 * \retval SXM_E_STATE                  audio service is not started
 * \retval SXM_E_NOENT                  No corresponding entry found
 * \retval SXM_E_INVAL                  Invalid SID value provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_track_info_wbmd( ushort sid, 
    uint pid,
    SXMPad *p,
    SXM_WBMD_CUT *cut,
    SXM_WBMD_PROGRAM *prog,
    SXM_WBMD_SEGMENT *seg)
{
    int rc;

    LOCK(apimutex);
    ENTER_API("sid: %u, pid: %u, pad: %p, cut: %p, prog: %p, seg: %p", 
        sid, pid, p, cut, prog, seg);
    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Service is not started");
        rc = SXM_E_STATE;
    }
    else if (sid > SXI_SP_MAX_SID) {
        ERROR_API("SID is out of range");
        rc = SXM_E_INVAL;
    }
    else {
        CALL_AUDIO_IMPL_LOG(rc, extract_track_info_wbmd, sid, pid, p, cut, prog, seg);
    }
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts WBMD content for Play Point.
 * 
 * The routine returns a content object.
 *
 * \param[out] ret                      Pointer to user memory to save results in. 
 * \param[in] bckgnd                    Indicates whether the image being requested is dark background 
 *                                      (SXM_CCLOGO_BCKGND_DARK) or light (SXM_CCLOGO_BCKGND_LIGHT).
 *
 * \retval SXM_E_OK                     success 
 * \retval SXM_E_STATE                  audio service is not started
 * \retval SXM_E_FAULT                  null argument provided
 * \retval SXM_E_NOENT                  No entries
 * \retval SXM_E_INVAL                  Invalid SID value 
 *
 *******************************************************************************/
SXESDK_API INT32 sxm_audio_extract_now_playing_content_wbmd(SXMAudioContentObjectWbmd *ret,
                                                            UINT8 bckgnd) {
    INT32 rc;

    LOCK(apimutex);
    ENTER_API("(ret: %p, bckgnd: %u)", ret, bckgnd);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else if (ret == NULL) {
        ERROR_API("NULL ret");
        rc = SXM_E_FAULT;
    }
    else if (!IS_SUPPORTED_AUDIO_API_IMPL(extract_content_wbmd)) {
        WARN_API("Unsupported Audio API (extract_content_wbmd)");
        rc = SXM_E_UNSUPPORTED;
    }
    else {
        ushort sid = 0;

        rc = CALL_AUDIO_IMPL(extract_now_playing_sid, &sid);
        if (SXM_E_OK == rc) {
            rc = CALL_AUDIO_IMPL(extract_content_wbmd, sid, SXM_NOW_PLAY_CACHE, ret, FALSE, bckgnd);
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}
#endif /* SXM_USE_WBMD && SXM_USE_WBMD_AUDIO */

#endif /* !SXM_USE_GEN8 */

