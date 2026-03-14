/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*****************************************************************************//**
 * \file sxm_audio8.c
 * $Author(s):     Eugene Lopatukhin/Sergei Morenkov/Victor Abreu $
 * \date 04/7/2017
 *
 * Implementation of the SiriusXM SDK GEN8 audio API.
 ********************************************************************************/


#include "sxm_build.h"

#define DEBUG_TAG "audio8"

#if (SXM_USE_GEN8)
#include "sxm_hla_audio8_incl.h"
#include "sxm_audio8_internal.h"
#include "util/sxm_audio_util_internal.h"
#include "sxm_audio8.h"
#include <wbmd/sxm_wbmd_cat_internal.h>
#include "sxm_gmd.h"
#include "sxm_fcads8.h"
#include <gmd/sxm_gmd_internal.h>
#include <util/sxm_retrofit.h>
#include "sxm_wbmd.h"
#include "wbmd/sxm_wbmd_ch_internal.h"
#include "sxm_audio8_advisory_incl.h"
#include <hostplayback8/sxm_hap8_internal.h>
#include "util/sxm_common_internal.h"
#include "cuds8/sxm_cuds8_internal.h"
#include "smcu8/sxm_smcu8_internal.h"

 /*==========================> MACROS <=========================================*/
 /* Checks callback existence */
#define CALL_EXISTS(member) (service->acbs->member != NULL)

/* callback function call  */
#define CALL(member, type, param) (CALL_EXISTS(member) ? service->acbs->member(type, (int)param) : (void)0)

static void audio_wbmd_started_callback(int t, int v);
static void sxm_stop_service(INT32(*sxm_status)(SXMStatus *), INT32(*sxm_stop)(void));
static void audio_callback_pad(int t, int v);
static void audio_callback_display(int t, int v);
static void sxm_audio_wbmd_callback(UINT32 type, UINT32 param);
static void audio_wbmd_ch_update(int t, int v);
static void audio_wbmd_cat_update(int t, int v);
static void sxm_stop_all_audio_services(void);

static void sxm_audio_reset(void);
static INT32 sxm_audio_stop_link_loss(void);
static void sxm_data_service_stop_link_loss(void);
static void sxm_audio_hla_callback(int type, int param);
static void sxm_audio_ring_post(SXMAudioCallback callback, INT32 type, INT32 param);

extern INT32 sxm_gmd_register_audio_callback(void(*callback)(int, int));

/* For Pad data, keep track of last mRef shown for each type of data
   this is to prevent repeats */
enum {
    SXM_SXI_CUT,
    SXM_SXI_PROGRAM,
    SXM_SXI_SEGMENT,
};

/*==========================> STATIC PARAMETERS <==============================*/
/*
 * Status indicates if the audio service is running, and if the service is Subscribed.
 */
static SXMStatus status = { SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN };

/*
 * Keeps the last error
 */
static SXMAudioErrno gAudioErrno;

/*
* This is used to safety stop the link8 thread
*/
static INT32 going = 0;

/*
 * A pointer to the service structure for audio.
 */
static Audio8Service *service = NULL;

/*************************/
/* TUNED CHANNEL               */
/*************************/
static UINT16 last_tune = 0;

/*
* storage of the last sound setting
*/
static SXMAudioSoundObject sound;

/*
 * A mutex used to ensure serial execution of the Service commands.
 */
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;
static SXMMutex_t radiomutex = SXM_PAL_MUTEX_INITIALIZER;
static SXMMutex_t dataMutex = SXM_PAL_MUTEX_INITIALIZER;

static void audio8_smcu_callback(int t, int v);

/*
 * Thread attributes
 */
static const SXMThreadAttrs_t gThreadAttrs = { "sxi_audio", 0U, 0U};

/* audio mode currently running in */
typedef enum {
    UNKNOWN_MODE,
    RETROFIT_MODE,
    WBMD_MODE
} CUR_AUDIO_MODE;

static CUR_AUDIO_MODE curAudioMode = UNKNOWN_MODE;

#define GET_CUR_AUDIO_MODE(_m) {LOCK(dataMutex); _m = curAudioMode; UNLOCK(dataMutex);}
#define SET_AUDIO_MODE_WBMD() {LOCK(dataMutex); curAudioMode = WBMD_MODE; UNLOCK(dataMutex);}
#define SET_AUDIO_MODE_RETROFIT() {LOCK(dataMutex); curAudioMode = RETROFIT_MODE; UNLOCK(dataMutex);}


static void sxm_audio_sxi8_callback_error(int t, int v);
static void sxm_audio_sxi8_callback_subs(int t, int v);
static void sxm_audio_sxi8_callback_time(int t, int v);
static void sxm_audio_sxi8_callback_smon(int t, int v);
static void sxm_audio_sxi8_callback_event(int t, int v);
static void sxm_audio_sxi8_callback_chstatus(int t, int v);
static void sxm_audio_sxi8_callback_dispatch_timeout(int t, int v);
static void sxm_audio_sxi8_callback_auth_status(int t, int v);
static void sxm_audio_sxi8_callback_auth_detailed_status(int t, int v);
static void sxm_audio_sxi8_callback_debug(int t, int v);
static void sxm_audio_sxi8_callback_ip_dev_auth(int t, int v);
static void sxm_audio_sxi8_callback_auth_state(int t, int v);

static void sxm_audio8_cuds8_callback(INT32 type, INT32 param);
static void sxm_audio8_smcu_callback(INT32 type, INT32 param);

/*
* API's to expose internal objects/api to internal audio source files.
*/

SXMStatus get_audio8_service_status(void) { SXMStatus retSxmStatus; LOCK(dataMutex); retSxmStatus = status; UNLOCK(dataMutex); return retSxmStatus; }
Audio8Service *get_audio8_service_object(void) { return service; }

SXMMutex_t *get_audio8_service_api_mutex(void) { return &apimutex; }
SXMMutex_t *get_audio8_service_data_mutex(void) { return &dataMutex; }
SXMMutex_t *get_audio8_service_radio_mutex(void) { return &radiomutex; }
void *get_audio8_smcu_callback(void) { return (void*)&sxm_audio8_smcu_callback; }

INT32 get_audio8_going_flag(void);
void set_audio8_going_flag(INT32 goingFlag);


UINT16 get_last_tune_sid(void) { 
    UINT16 ret_last_tune;    
    LOCK(dataMutex);
    ret_last_tune = last_tune; 
    UNLOCK(dataMutex);
    return ret_last_tune;
}

void set_last_tune_sid(UINT16 sid) { 
    LOCK(dataMutex);
    last_tune = sid; 
    UNLOCK(dataMutex);
}

SXMAudioErrno get_audio_error_no(void) { return gAudioErrno; }
SXMAudioSoundObject *get_sound(void) { return &sound; }

#define SET_OVERRIDES(_o) { LOCK(dataMutex); service->overrides = _o; UNLOCK(dataMutex); }
#define GET_OVERRIDES(_p) { LOCK(dataMutex); *_p = service->overrides; UNLOCK(dataMutex); }

#define INIT_TUNESTART_ENABLE()  { LOCK(dataMutex); service->smartFav.tuneStartEnableOption = TRUE; UNLOCK(dataMutex); }

UINT8 sxm_audio8_get_overrides(void) {
    UINT8 overrides = 0;
    if (IS_AUDIO_SERVICE_RUNNING_OK()) {
        GET_OVERRIDES(&overrides);
    }
    return overrides;
}


UINT8 sxm_audio8_get_overrides_1(void) {
    UINT8 overrides = 0;
    GET_OVERRIDES(&overrides);
    return overrides;
}

void sxm_audio8_set_overrides(UINT8 overrides) {
    if (IS_AUDIO_SERVICE_RUNNING_OK()) {
        SET_OVERRIDES(overrides);
    }
}

/* mutex protected api to access going flag */
INT32 get_audio8_going_flag(void) { INT32 retGoingFlag; LOCK(dataMutex); retGoingFlag = going; UNLOCK(dataMutex); return retGoingFlag; }
void set_audio8_going_flag(INT32 goingFlag) { LOCK(dataMutex); going = goingFlag; UNLOCK(dataMutex);}

/**************************************************************
 ****************** Audio Reset Timer *************************
 **************************************************************/
/* 24 hour reset timer, start when FWU successfully programs COP, CAP, or first part of Coupled program,
   if the timer expires then the radio must reset */
typedef struct {
    UINT32 timerHandle;
    UINT32 counter;
} AudioResetTimer;

static AudioResetTimer resetTimer;
/* Reset Timer defines */
/* Timer duration in seconds */
#define SXM_AUDIO_RESET_TIME             43200
#define SXM_AUDIO_BAD_CAP_RESET_TIME     1
/* number of times for timer to expire before reaching Reset time */
#define SXM_AUDIO_RESET_COUNT            2

/***********************************************************************************/
/***************  Audio Reset Timer Functions   ************************************/
/***********************************************************************************/

/***************************************************************************//**
  *
  * Reset Audio callback. 
  *
  * A reset timer timeout has occurred and this Audio Service callback has been
  * called to reset the Audio Service.
  *
  * \param[in] t    Unused, part of the standard callback function format.
  * \param[in] v    Unused, part of the standard callback function format.
  *
  ******************************************************************************/
static void sxm_audio_callback_reset(int t, int v) {
    UNUSED_VAR(t);
    UNUSED_VAR(v);

    sxm_audio_reset();
}

 /***************************************************************************//**
  *
  * Reset timer timeout callback. 
  *
  * The desired reset timer time is too long for the timer service to handle so
  * it is broken into two times. The second time this function is called then
  * the timer is expired and the radio is reset.
  *
  ******************************************************************************/
static void sxm_audio_reset_timer_timeout(ptr pArg) {
    UNUSED_VAR(pArg);

    resetTimer.counter = resetTimer.counter + 1;
    if (resetTimer.counter == SXM_AUDIO_RESET_COUNT) {
        /* notify audio service to reset */
        sxm_audio_ring_post(sxm_audio_callback_reset, 0, 0);
    }
}

 /***************************************************************************//**
  *
  * Start the reset timer. 
  *
  * The timer is started when the FWU service completes a successful update of some
  * file. If the timer expires it will force a radio reset, ensuring the update
  * will be programmed and further updates can then be received.
  *
  ******************************************************************************/
static void sxm_audio_start_reset_timer(uint resetTime) {
    /* there should only be one reset timer running, guard against additional timers */
    if (resetTimer.timerHandle != 0) {
        /* if timer already running then restart existing timer */
        sxm_timers_stop_timer(resetTimer.timerHandle);
        sxm_timers_set_new_interval(resetTimer.timerHandle, resetTime, sxm_audio_reset_timer_timeout);
        if (sxm_timers_restart_timer(resetTimer.timerHandle) == FALSE) {
            ERROR_PKT("Failed to restart Audio 24 hour timer");
        }
    }
    else {
        /* create the 24 hr reset timer */
        if (sxm_timers_create_timer(resetTime,
            &(resetTimer.timerHandle), REARMING,
            sxm_audio_reset_timer_timeout, NULL) == FALSE)
        {
            ERROR_PKT("Failed to create Audio 24 hour timer");
        }
        else {
            sxm_timers_start_timer(resetTimer.timerHandle);
        }
    }
}

/***********************************************************************************/
/****   MACROS with mutex protection when setting/getting service status data   ****/
/***********************************************************************************/
#define GET_STATUS(_s) {LOCK(dataMutex); _s = status; UNLOCK(dataMutex);}
#define SET_STATUS(_s, _b) {LOCK(dataMutex); status.service = _s; status.substate = _b; UNLOCK(dataMutex);}
#define GET_SERVICE(_s) { LOCK(dataMutex); _s = status.service; UNLOCK(dataMutex); }
#define SET_SERVICE(_s) { LOCK(dataMutex); status.service = _s; UNLOCK(dataMutex); }
#define GET_SUBSTATE(_s) { LOCK(dataMutex); _s = status.substate; UNLOCK(dataMutex); }
#define SET_SUBSTATE(_s) { LOCK(dataMutex); status.substate = _s; UNLOCK(dataMutex); }

/***********************************************************************************/
/**** Functions with mutex protection when setting/getting service status data *****/
/***********************************************************************************/
static int sxm_audio8_get_service(void) { int lservice; GET_SERVICE(lservice); return lservice; }
/*******************************************************************************/


static BOOL is_event_in_ring_buffer(void) {
    BOOL rc = FALSE;
    LOCK(service->ring_mutex);
    if (service->b_rp != service->b_wp) {
        rc = TRUE;
    }
    UNLOCK(service->ring_mutex);
    return rc;
}

/* ======== Internal Audio Callbacks ======= */

/*******************************************************************************
 *
 * \brief Callback for Error messages.
 *
 * \param[in] t
 * \param[in] v
 *
 *******************************************************************************/
static void sxm_audio_sxi8_callback_error(int t, int v) {
    UNUSED_VAR(t);
    switch (v) {
        case SXM_E_RESET:
            /* final sanity check before pulling the plug */
            if (sxm_sxi8_is_to_module_dispatch_timeout_detected()) {
                DEBUG_PKT("Critical module messaging timeout");
                sxm_audio_reset();
            } else {
                /* do additional check using this message as a ping */
                if (sxm_sxi8_status_monitor_dispatch(SXI8_STATUS_MONITOR_ENABLE, CHANNEL_INFO_DISPATCH) == SXM_E_TIMEOUT) {
                    DEBUG_PKT("Critical module messaging timeout");
                    sxm_audio_reset();
                }
            }
            break;
        case SXM_E_MOD_TEMP_CRITICAL:
            DEBUG_PKT("Critical module temerature");
            service->callback(SXM_CALLBACK_ERROR, SXM_E_MOD_TEMP_CRITICAL);
            sxm_audio_reset();
            break;
        case SXM_E_MOD_RECONFIGURAION:
            DEBUG_PKT("Module Reconfiguration Event (for firmware with SXi8 messages protocol"
                      " below version 1.28 could be just random debug message)");
            service->callback(SXM_CALLBACK_NOTIFICATION, SXM_E_MOD_RECONFIGURAION);
            break;
        case SXM_E_PIPE:
            DEBUG_PKT("Critical module communication error");
            sxm_audio_reset();
            break;
        default:
            break;
    }
}

/*******************************************************************************
 *
 * \brief Callback for Subscription Status messages.
 *
 * \param[in] t     Unused
 * \param[in] v     Unused
 *
 ********************************************************************************/
static void sxm_audio_sxi8_callback_subs(int t, int v) {
    SXMStatus sxiStatus;
    ushort param;
    SXMModCapFwOpStatus capFwOpStatus;
    INT32 rc;

    UNUSED_VAR(t);
    UNUSED_VAR(v);

    /* get the SXi8 subscription status */
    if (sxm_sxi8_status(&sxiStatus) == SXM_E_OK) {
        /* lets update the audio subscription state which is the same as
                the SXI state */
        SET_SUBSTATE(sxiStatus.substate);
    }
    /* check the CAP FW Op status, if CAP is bad then notify the application */
    rc = sxm_sxi_extract_mod_capfwop_status(&capFwOpStatus);

    /* inform the application of the new subscription message  */
    LOCK(radiomutex);
    service->radio |= SXM_AUDIO_RADIO_SUBS;
    /* if CAP Inoperable then inform the application of this as well */
    if (SXM_E_OK == rc) {
        if (capFwOpStatus.capFwOpStatusChanged == TRUE) {
            service->radio |= SXM_AUDIO_RADIO_CAP_INOP_UPDATE;
            /* notify update services that CAP is bad, if one of these services has 
               performed a valid CAP update during this power cycle then reset the module 
               to try and fix the bad CAP issue */
            if (capFwOpStatus.modCapFwOpStatus == MOD_CAPFW_INOPERABLE) {
                sxm_audio8_cuds8_callback(CUDS_EVENT_CAP_IS_BAD, 0);
                sxm_audio8_smcu_callback(SMCU_EVENT_CAP_IS_BAD, 0);
            }
        }
    }
    param = service->radio;
    UNLOCK(radiomutex); 
    CALL(radio, SXM_AUDIO_CALLBACK_RADIO, param);

}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void sxm_audio_sxi8_callback_time(int t, int v) {
    ushort param;

    UNUSED_VAR(t);
    UNUSED_VAR(v);

    LOCK(radiomutex);
    param = service->radio |= SXM_AUDIO_RADIO_TIME;
    UNLOCK(radiomutex);
    CALL(radio, SXM_AUDIO_CALLBACK_RADIO, param);
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
SXESDK_INTERNAL_API void sxm_audio_sxi8_package(int t, int v) {
    ushort param;

    UNUSED_VAR(t);
    UNUSED_VAR(v);

    LOCK(radiomutex);
    param = service->radio |= SXM_AUDIO_RADIO_PACKAGE;
    UNLOCK(radiomutex);
    CALL(radio, SXM_AUDIO_CALLBACK_RADIO, param);
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void sxm_audio_sxi8_callback_smon(int t, int v) {
    ushort param;
    SXMModTempStatus tempStatus;

    UNUSED_VAR(t);
    /* only support signal-strength */
    if (v == SYSTEM_STATUS_DISPATCH) {
        LOCK(radiomutex);
        param = service->radio |= SXM_AUDIO_RADIO_SIGNAL;

        /* only report temperature status is status changed */
        if ((sxm_sxi_extract_mod_temp_status(&tempStatus) == SXM_E_OK) && tempStatus.tempReadingChanged) {
            param = service->radio |= SXM_AUDIO_RADIO_MOD_TEMP_UPDATE;
        }

        UNLOCK(radiomutex);
        CALL(radio, SXM_AUDIO_CALLBACK_RADIO, param);

    } else if ((v == ANTENNA_AIMING_DISPATCH) ||
               (v == AUDIO_DECODER_STATUS_DISPATCH) || 
               (v == HIGH_BAND_SIGNAL_QUALITY_DISPATCH) ||
               (v == LOW_BAND_SIGNAL_QUALITY_DISPATCH)) {
        LOCK(radiomutex);
        param = service->radio |= SXM_AUDIO_RADIO_SIGNAL;
        UNLOCK(radiomutex);
        CALL(radio, SXM_AUDIO_CALLBACK_RADIO, param);
    } else {
        CALL(low, SXM_AUDIO_CALLBACK_SMON, v);
    }
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void sxm_audio_sxi8_callback_event(int t, int v) {
    ushort param;

    UNUSED_VAR(t);
    UNUSED_VAR(v);

    LOCK(radiomutex);
    param = service->radio |= SXM_AUDIO_RADIO_EVENT;
    UNLOCK(radiomutex);
    CALL(radio, SXM_AUDIO_CALLBACK_RADIO, param);
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void sxm_audio_sxi8_callback_chstatus(int t, int v) {
    UINT32 i, j, k, sid;
    UINT8 changedAvailAndNotSubscribedMap[CH_AVAIL_MAP_SIZE_BYTES];
    SXMModuleChannelStatusDispatch newChStatusDispatch;
    SXM_WBMD_CAT cat;
    SXM_WBMD_SUPERCAT superCat;
    SXMAudioChannelIdList chIdList;
    SXMSdkConfig config;
    UNUSED_VAR(t);
    UNUSED_VAR(v);

    /* get new channel map */
    if (sxm_sxi8_channel_status_dispatch_extract(&newChStatusDispatch) == SXM_E_OK) {
        /* did we have previous channel map? Only then look for deltas */
        if (service->chMapValid) {

            /* set up map changes from previous map for available and not subscribed */
            for (i = 0; i < sizeof(service->chMapInfo.chAvailMap); i++) {
                changedAvailAndNotSubscribedMap[i] = ((service->chMapInfo.chAvailMap[i] ^ newChStatusDispatch.chAvailMap[i]) |
                                                      (service->chMapInfo.chNotSubscribedMap[i] ^ newChStatusDispatch.chNotSubscribedMap[i]));
            }

            /* update service data with the latest channel map */
            memcpy(&service->chMapInfo, &newChStatusDispatch, sizeof(SXMModuleChannelStatusDispatch));

            /* generate callback for each sid which was added or removed after new map received */
            for (sid = 0; sid < SXM_ARCH_NUM_SIDS; sid++) {
                if (IS_BIT_SET_IN_MAP(sid, changedAvailAndNotSubscribedMap, sizeof(changedAvailAndNotSubscribedMap))) {
                    /* determine if modification was channel added or removed */
                    if (IS_BIT_SET_IN_MAP(sid, newChStatusDispatch.chAvailMap, sizeof(newChStatusDispatch.chAvailMap))) {
                        sxm_audio_basic_callback((int)BASIC_CHANNEL_UPDATE_CALLBACK, SXM_SXI8_CHANNEL_PACK(SXM_SXI8_CHANNEL_ADDED, sid));
                    } else {
                        sxm_audio_basic_callback((int)BASIC_CHANNEL_UPDATE_CALLBACK, SXM_SXI8_CHANNEL_PACK(SXM_SXI8_CHANNEL_REMOVED, sid));
                    }
                }
            }

            /******************************************************************************************************/
            /* subscription vector changes may also effect category/supercategory so add additional callbacks to  */
            /* simplify application logic in determining category/supercategoris effected by subscription changes */
            /******************************************************************************************************/

            /* handle supercategory changes */
            for (i = 1; i <= SXM_WBMD_SUPER_CAT_MAX_NUM; i++) {
                /* make sure supercategory contains catagory with at least one sid subscriptin change then generate callback */
                if (sxm_wbmd_super_cat_extract((UINT8)i, &superCat) == SXM_E_OK) {
                    for (j = 0; j < superCat.catNum; j++) {
                        if (sxm_wbmd_cat_extract_sat(superCat.catList[j].catId, &cat) == SXM_E_OK) {
                            for (k = 0; k < cat.sidNum; k++) {
                                if (IS_BIT_SET_IN_MAP(cat.sidList[k].sid, changedAvailAndNotSubscribedMap, sizeof(changedAvailAndNotSubscribedMap))) {
                                    break;
                                }
                            }

                            /* if at least one sid effected generate callback */
                            if (k < cat.sidNum) {
                                CALL(navigation, SXM_AUDIO_CALLBACK_SUPER_CATEGORY, (int)i);
                            }
                        }
                    }
                }
            }

            /* handle category changes callbacks */
            for (i = 1; i <= SXM_WBMD_CAT_MAX_NUM; i++) {
                /* make sure category has at least one subscribed sid only then generate callback */
                if (sxm_wbmd_cat_extract_sat((UINT8)i, &cat) == SXM_E_OK) {
                    for (j = 0; j < cat.sidNum; j++) {
                        if (IS_BIT_SET_IN_MAP(cat.sidList[j].sid, changedAvailAndNotSubscribedMap, sizeof(changedAvailAndNotSubscribedMap))) {
                            break;
                        }
                    }
                    /* if at least one sid effected generate callback */
                    if (j < cat.sidNum) {
                        sxm_audio_basic_callback(BASIC_CATEGORY_UPDATE_CALLBACK, (int)i);
                    }
                }
            }

            /* handle user category changes callbacks */
            for (i = USER_CATID_MIN_NUM; i <= USER_CATID_MAX_NUM; i++) {
                if (sxm_audio_extract_channel_id_list_user((byte)i, &chIdList) == SXM_E_OK) {
                    /* check if any of the sids in current user category was effected by subscription vector change */
                    for (j = 0; j < chIdList.count; j++) {
                        if (IS_BIT_SET_IN_MAP(chIdList.chn[j].sid, changedAvailAndNotSubscribedMap, sizeof(changedAvailAndNotSubscribedMap))) {
                            break;
                        }
                    }
                        
                    /* if at least one sid effected generate callback */
                    if (j < chIdList.count) {
                        sxm_audio_basic_callback(BASIC_CATEGORY_UPDATE_CALLBACK, (int)i);
                    }
                }
            }

        } else {

            /* update service data with the latest channel map */
            memcpy(&service->chMapInfo, &newChStatusDispatch, sizeof(SXMModuleChannelStatusDispatch));
            service->chMapValid = TRUE;

            /* do channel added callback if enabled */
            if ((sxm_sdk_get_config(&config) == SXM_E_OK) &&
                (config.flags & SXM_SDK_CONFIG_COLD_START_CB_MODE) &&
                (config.cbControl == SXM_SDK_CALLBACK_ENABLED)) {

                /* first channel map reported by module simulate channel added callbacks (legacy behavior on startup) */
                for (sid = 0; sid < SXM_ARCH_NUM_SIDS; sid++) {
                    if (IS_BIT_SET_IN_MAP(sid, newChStatusDispatch.chAvailMap, sizeof(newChStatusDispatch.chAvailMap))) {
                        sxm_audio_basic_callback(BASIC_CHANNEL_UPDATE_CALLBACK, SXM_SXI8_CHANNEL_PACK(SXM_SXI8_CHANNEL_ADDED, sid));
                    }
                }
            }

            /* is channel wbmd table availabe */
            if (sxm_wbmd_ch_is_complete_channel_table_available()) {
                /* simulate complete lineup callback (legacy behavior on startup) */
                sxm_audio_basic_callback(BASIC_CHANNEL_UPDATE_CALLBACK, SXM_SXI8_CHANNEL_PACK(SXM_SXI8_CHANNEL_LINEUP, 0));
            }
        }
    }
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void sxm_audio_sxi8_callback_dispatch_timeout(int t, int v) {
    CALL(low, t, v);
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void sxm_audio_sxi8_callback_auth_status(int t, int v) {
    ushort param;

    UNUSED_VAR(t);
    UNUSED_VAR(v);

    LOCK(radiomutex);
    param = service->radio |= SXM_AUDIO_RADIO_AUTH_STATUS;
    UNLOCK(radiomutex);
    CALL(radio, SXM_AUDIO_CALLBACK_RADIO, param);
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void sxm_audio_sxi8_callback_auth_detailed_status(int t, int v) {
    ushort param;

    UNUSED_VAR(t);
    UNUSED_VAR(v);

    LOCK(radiomutex);
    param = service->radio |= SXM_AUDIO_RADIO_AUTH_DETAILED_STATUS;
    UNLOCK(radiomutex);
    CALL(radio, SXM_AUDIO_CALLBACK_RADIO, param);
}

/*******************************************************************************
 *
 * \brief Callback for Tune messages.
 *
 * \param[in] t
 * \param[in] v
 *
 *******************************************************************************/
void sxm_audio_sxi8_callback_tune(int t, int v) {
    UNUSED_VAR(t);
    /* need to check if channel tune actually took place. If not don't fire off callback */
    if ((v >= 0) && (v < SXM_ARCH_NUM_SIDS)) {
        set_last_tune_sid((UINT16)v);
        service->sid[v] |= SXM_AUDIO_CONTENT_CHANNEL;
        CALL(content, SXM_AUDIO_CALLBACK_CURRENT, v);
    }
}

/*******************************************************************************
 *
 * \brief Callback for sxi debug message .
 *
 * \param[in] t
 * \param[in] v
 *
 *******************************************************************************/
static void sxm_audio_sxi8_callback_debug(int t, int v) {
    CALL(low, t, v);
}

/*******************************************************************************
*
* \brief Callback for sxi ip device auth message.
*
* \param[in] t
* \param[in] v
*
*******************************************************************************/
static void sxm_audio_sxi8_callback_ip_dev_auth(int t, int v) {
    CALL(auth, t, v);
}

/*******************************************************************************
*
* \brief Callback for sxi auth state msg.
*
* \param[in] t
* \param[in] v
*
*******************************************************************************/
static void sxm_audio_sxi8_callback_auth_state(int t, int v) {
    CALL(auth, t, v);
}


/*******************************************************************************//**
 *
 * \brief Callback for Audio related events.
 * *
 * \param[in] t             indicates which function in callback to execute
 * \param[in] v             value used by the callback function called
 *
 * \retval
 *
 ********************************************************************************/
static void audio_sxi8_callback(int t, int v) {

    typedef struct {
        SXMAudioCallback callback;
        int type;
    } CallbackWithType;

    static const CallbackWithType cbs[] = {
        { sxm_audio_sxi8_callback_error, 0 },
        { sxm_audio_sxi8_package, 0 },                  /* currently unused leaving it as place holder. May be removed at a later time (el) */
        { sxm_audio_sxi8_callback_subs, 0 },
        { sxm_audio_sxi8_callback_time, 0 },
        { sxm_audio_sxi8_callback_tune, 0 },
        { sxm_audio_sxi8_callback_smon, 0 },
        { sxm_audio_sxi8_callback_event, 0 },
        { sxm_audio_sxi8_callback_chstatus, 0 },
        { sxm_audio_sxi8_callback_dispatch_timeout, SXM_AUDIO_CALLBACK_CMD_TIMEOUT },
        { sxm_audio_sxi8_callback_auth_status, 0 },
        { sxm_audio_sxi8_callback_auth_detailed_status, 0 },
        { sxm_audio_sxi8_callback_debug, SXM_AUDIO_CALLBACK_DEBUG},
        { sxm_audio_sxi8_callback_ip_dev_auth, SXM_AUDIO_CALLBACK_IPDEVAUTH},
        { sxm_audio_sxi8_callback_auth_state, SXM_AUDIO_CALLBACK_AUTHSTATE },
    };

    ARRAY_SIZE_STATIC_ASSERT(cbs, SXM_SXI8_CALLBACK_COUNT);

    if (0 <= t && (size_t)t < ARRAY_SIZE(cbs) && cbs[t].callback != NULL) {
        cbs[t].callback(cbs[t].type, v);
    }
}

/*******************************************************************************//**
 *
 * \brief Callback for CUDS related events.
 * *
 * \param[in] t             CUDS event type
 * \param[in] v             value used by the callback function called
 *
 * \retval
 *
 *******************************************************************************/
static void audio8_cuds8_callback(int t, int v) {
    ushort param;
    APPLY_STATUS_TYPE cudsStatus;

    UNUSED_VAR(v);

    switch (t) {
        case CUDS_EVENT_FW_UPDATE:
            LOCK(radiomutex);
            param = service->radio |= (ushort)SXM_AUDIO_RADIO_CUDS_FW_UPDATE;
            UNLOCK(radiomutex);
            CALL(radio, SXM_AUDIO_CALLBACK_RADIO, param);
            break;

        case CUDS_EVENT_START_TIMER:
            sxm_audio_start_reset_timer(SXM_AUDIO_RESET_TIME);
            break;

        case CUDS_EVENT_START_BAD_CAP_TIMER:
            sxm_audio_start_reset_timer(SXM_AUDIO_BAD_CAP_RESET_TIME);
            break;

        case CUDS_EVENT_CAP_IS_BAD:
            /* CAP is bad, if CUDS has completed a new CAP update
               then force a reset now */
            sxm_cuds_extract_apply_status(&cudsStatus);
            if (cudsStatus.CAPFileStatus == SXM_FILESTATE_SUCCESS) {
                sxm_audio_start_reset_timer(SXM_AUDIO_BAD_CAP_RESET_TIME);
            }
            break;

        case CUDS_EVENT_FWU_STOPPED:
            /* CUDS done with FWU, notify SMCU service in case it was waiting for FWU */
            sxm_smcu_continue_update();
            break;

        default:
            LOCK(radiomutex);
            param = service->radio;
            UNLOCK(radiomutex);
            CALL(radio, SXM_AUDIO_CALLBACK_RADIO, param); param = service->radio;
    }
}

/***************************************************************************//**
  *
  * Stop the SMCU service. 
  *
  * The SMCU service has notified the audio service it is done. The audio service
  * must then stop the SMCU service.
  *
  * \param[in] t    Unused, part of the standard callback function format.
  * \param[in] v    Unused, part of the standard callback function format.
  *
  ******************************************************************************/
static void sxm_audio_callback_smcu_stop(int t, int v) {
    UNUSED_VAR(t);
    UNUSED_VAR(v);

    sxm_smcu_stop();
    return;
}

/*******************************************************************************//**
 *
 * \brief Callback for SMCU related events.
 * 
 * This will provide a general notification to the application. Further detail must
 * be obtained through an extraction API to be provided by the SMCU service.
 *
 * \param[in] t             SMCU event type
 * \param[in] v             value used by the callback function called
 *
 * \retval
 *
 *******************************************************************************/
static void audio8_smcu_callback(int t, int v) {
    ushort param;
    APPLY_STATUS_TYPE smcuStatus;

    UNUSED_VAR(v);

    switch (t) {
        case SMCU_EVENT_FW_UPDATE:
            LOCK(radiomutex);
            param = service->radio |= (ushort)SXM_AUDIO_RADIO_SMCU_FW_UPDATE;
            UNLOCK(radiomutex);
            CALL(radio, SXM_AUDIO_CALLBACK_RADIO, param);

            break;

        case SMCU_EVENT_START_TIMER:
            sxm_audio_start_reset_timer(SXM_AUDIO_RESET_TIME);
            break;

        case SMCU_EVENT_START_BAD_CAP_TIMER:
            sxm_audio_start_reset_timer(SXM_AUDIO_BAD_CAP_RESET_TIME);
            break;

        case SMCU_EVENT_CAP_IS_BAD:
            /* CAP is bad, if SMCU has completed a new CAP update
               then force a reset now */
            sxm_smcu_extract_apply_status(&smcuStatus);
            if (smcuStatus.CAPFileStatus == SXM_FILESTATE_SUCCESS) {
                sxm_audio_start_reset_timer(SXM_AUDIO_BAD_CAP_RESET_TIME);
            }
            break;

        case SMCU_EVENT_FWU_STOPPED:
            /* additional processing when update is complete */
            sxm_smcu_extract_apply_status(&smcuStatus);
            /* notify audio service that SMCU is done and can be stopped */
            if ((smcuStatus.state != SXM_USTATE_APPLYING) && (smcuStatus.state != SXM_USTATE_WAITING)) {
                sxm_audio_ring_post(sxm_audio_callback_smcu_stop, 0, 0);
            }            
            /* SMCU done with FWU, notify CUDS service in case it was waiting for FWU */
            sxm_cuds_continue_update();
            break;

        default:
            LOCK(radiomutex);
            param = service->radio;
            UNLOCK(radiomutex);
            CALL(radio, SXM_AUDIO_CALLBACK_RADIO, param);
    }
}

/*******************************************************************************
 *
 * \brief Callback for Cut/Program/Segment Pad data.
 * This function directs all Cut/Program/Segment Pad data to the appropriate user
 * defined content callback function.
 *
 * \param[in] t         callback message type
 * \param[in] v         mref for cut data
 *
 *******************************************************************************/
static void audio_callback_pad(int t, int v) {
    ushort sid = SXM_GET_MREF_WSID((UINT32)v);
    BOOL bNowPlay = FALSE;

    /* validate SID before using */
    if (sid < SXM_ARCH_NUM_SIDS) {
        switch (t) {
            case SXM_WBMD_TYPE_CUT_PLAY_NOW_SENT:
            case SXM_WBMD_TYPE_PROGRAM_PLAY_NOW_SENT:
            case SXM_WBMD_TYPE_SEGMENT_PLAY_NOW_SENT:
            case SXM_WBMD_TYPE_ALL_PLAY_NOW_SENT:
                bNowPlay = TRUE;
                break;
        }

        if (bNowPlay == TRUE) {
            service->sid[sid] |= SXM_AUDIO_CONTENT_PAD;
            CALL(content, SXM_AUDIO_CALLBACK_CURRENT, sid);
        } else {
            service->sid[sid] |= SXM_AUDIO_CONTENT_PAD;
            CALL(content, SXM_AUDIO_CALLBACK_OTHER, sid);
        }
    }
}

/*******************************************************************************
*
* \brief Callback for display advisory.
* This function informs that display advisory state has changed.
*
* \param[in] t         callback message type
* \param[in] v         mref for cut data
*
*******************************************************************************/
static void audio_callback_display(int t, int v) {
    ushort param;

    UNUSED_VAR(t);
    UNUSED_VAR(v);

    LOCK(radiomutex);
    param = service->radio |= SXM_AUDIO_RADIO_DISPLAY;
    UNLOCK(radiomutex);
    CALL(radio, SXM_AUDIO_CALLBACK_RADIO, param);
}

/*******************************************************************************//**
 *
 * \brief Callback for Cut/Program/Segment Look Ahead Pad data.
 * This function directs all Cut/Program/Segment Pad data to the appropriate user
 * defined content callback function.
 *
 * \param[in] t         callback message type
 * \param[in] v         mref for cut data
 *
 *******************************************************************************/
static void audio_callback_lapad(int t, int v) {
    ushort sid = SXM_GET_MREF_WSID((UINT32)v);
    SXM_WBMD_MREF_NOTIFICATION ret;
    INT32 rc;

    /* validate SID before using */
    if (sid < SXM_ARCH_NUM_SIDS) {
        switch (t) {
            case SXM_WBMD_TYPE_CUT_ARM_SENT:
                rc = sxm_wbmd_cut_notification_extract((UINT32)v, SXM_ARM_CACHE, &ret);
                break;
            case SXM_WBMD_TYPE_PROGRAM_ARM_SENT:
                rc = sxm_wbmd_pg_notification_extract((UINT32)v, SXM_ARM_CACHE, &ret);
                break;
            case SXM_WBMD_TYPE_SEGMENT_ARM_SENT:
                rc = sxm_wbmd_seg_notification_extract((UINT32)v, SXM_ARM_CACHE, &ret);
                break;
            default:
                rc = SXM_E_ERROR;
                break;
        }
        if (rc == SXM_E_OK) {
            /* determine if this is currently playing item */
            service->sid[sid] |= SXM_AUDIO_CONTENT_LAPAD;
            CALL(low, SXM_AUDIO_CALLBACK_LOOKAHEAD, sid);
        }
    }
}

/*******************************************************************************//**
 *
 * \brief Callback for WBMD Event data.
 *
 * \param[in] t         unused, needed as callbacks have fixed format
 * \param[in] v         mref for cut data
 *
 *******************************************************************************/
static void audio_wbmd_event_update(int t, int v) {
    const int sid = SXM_SXI8_CHANNEL_UNPACK_SID(v);

    UNUSED_VAR(t);
    UNUSED_VAR(v);

    /* validate SID before using */
    if (sid < SXM_ARCH_NUM_SIDS) {
        CALL(content, SXM_AUDIO_CALLBACK_EVENT_UPDATE, sid);
    }
}

/*******************************************************************************//**
 *
 * \brief Callback for GMD data (Teams, Leagues, Cities, Favorites).
 * GMD (Global Metadata) is used by several High Level Audio functions.
 * *
 * \param[in] type              unused
 * \param[in] param             type of GMD callback
 *
 * \retval
 *
 ********************************************************************************/
static void sxm_audio_gmd_callback(int type, int param) {
    int ver;

    UNUSED_VAR(type);

    switch (param) {
        /******************************************/
        /* GMD STARTED                            */
        /* GMD DATA SERVICE NOTIFICATION          */
        /******************************************/
        case GMD_EVENT_SERVICE_START:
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
            break;

        default:
            break;
    }
}

/*******************************************************************************//**
 *
 * \brief Callback for Channel related events.
 * *
 * \param[in] t             Current Audio mode (WBMD, RETROFIT)
 * \param[in] v             The type of event
 *
 * \retval
 *
 ********************************************************************************/
void audio_callback_channel(int t, int v) {
    const UINT16 sid = (UINT16)SXM_SXI8_CHANNEL_UNPACK_SID(v);
    const int action = SXM_SXI8_CHANNEL_UNPACK_ACTION(v);
    UNUSED_VAR(t);

    if (sid < SXI_SP_MAX_SID_CNT) {
        if (sid == get_last_tune_sid()) {
            CALL(navigation, SXM_AUDIO_CALLBACK_CURRENT, sid);
        } 

        if (CALL_EXISTS(lineup)) {
            switch (action) {
                case SXM_SXI8_CHANNEL_ADDED:
                    CALL(lineup, SXM_AUDIO_CALLBACK_CHANNEL_ADDED, sid);
                    break;
                case SXM_SXI8_CHANNEL_REMOVED:
                    CALL(lineup, SXM_AUDIO_CALLBACK_CHANNEL_REMOVED, sid);
                    break;
                case SXM_SXI8_CHANNEL_UDPATED:
                    CALL(lineup, SXM_AUDIO_CALLBACK_CHANNEL_MODIFY, sid);
                    break;
                case SXM_SXI8_CHANNEL_LINEUP:
                    CALL(lineup, SXM_AUDIO_CALLBACK_CHANNEL_LINEUP, 0);
                    break;
                case SXM_SXI8_CHANNEL_UNKNOWN:
                    break;
            }
        } else {
            CALL(navigation, SXM_AUDIO_CALLBACK_OTHER, sid);
        }
    }
}

/*******************************************************************************//**
 *
 * \brief high level audio callback
 * *
 * \param[in] t             type
 * \param[in] v             parameter
 *
 * \retval
 *
 ********************************************************************************/
static void audio_hla_callback(int t, int v) {

    UINT16 sid = (UINT16)SXM_HLA_UNPACK_SID(v);
    HLA_CALLBACK_ACTION action = SXM_HLA_UNPACK_ACTION(v);

    /* which hla audio module is requesting an action ? */
    switch (t) {
        case HLA_CS_CALLBACK:
            /* It is the channel scan hla module */
            /* Was the channel successfully tune by channel scan module ? */
            if (action == SXM_CS_CHANNEL_TUNE_SUCCESS) {

                /* update the last tune channel */
                set_last_tune_sid((UINT16)sid);

                /* inform the advisory module that channel tune was successful */
                sxm_audio_advisory_notify(NOMINAL_MSG, sid);
            } else if (action == SXM_CS_CHANNEL_TUNE_FAIL) {
                /* inform the advisory module that channel tune was not successful */
                sxm_audio_advisory_notify(sxm_get_advisory_msg_from_tune_not_ok(CHAN_UNAVAIL), sid);
            }
            break;

        default:
            break;
    }
}

/*******************************************************************************//**
 *
 * \brief basic audio callback
 * *
 * \param[in] t             type
 * \param[in] v             parameter
 *
 * \retval
 *
 ********************************************************************************/
static void audio_basic_callback(int t, int v) {
    switch (t) {
        case BASIC_CATEGORY_UPDATE_CALLBACK: 
            audio_sxi_callback_category(0, v);
            break;
        case BASIC_CHANNEL_UPDATE_CALLBACK:
            audio_callback_channel(0, v);
            break;
        default:
            break;
    }
}


/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void sxm_audio_ring_read(EventRing *ev) {
    *ev = service->ring[service->b_rp];

    /* next event for processing */
    service->b_rp = (service->b_rp + 1) % AUD8_RING_BUFFER_SIZE;
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void sxm_audio_ring_write(SXMAudioCallback callback, INT32 type, INT32 param) {
    if (service->b_rp == ((service->b_wp + 1) % AUD8_RING_BUFFER_SIZE)) {
        EventRing ev;
        sxm_audio_ring_read(&ev);

        PLOG_PKT("Audio Ring Buffer overflow detected "
                 "drop{%p, %d, %d} for new{%p, %d, %d}",
                 ev.callback, ev.type, ev.param, callback, type, param);
    }

    service->ring[service->b_wp].callback = callback;
    service->ring[service->b_wp].type = type;
    service->ring[service->b_wp].param = param;

    /* next available instance in the ring buffer */
    service->b_wp = (service->b_wp + 1) % AUD8_RING_BUFFER_SIZE;
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void sxm_audio_ring_post(SXMAudioCallback callback, INT32 type, INT32 param) {

    /* Collect messages even if service thread is not running.
       Such messages will be processed as soon as the thread is started */
    if (service) {
        LOCK(service->ring_mutex);
        sxm_audio_ring_write(callback, type, param);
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
    void(*cb)(int, int) = NULL;
    int service_temp;

    LOCK(apimutex);

    if (get_audio8_going_flag() != 0) {
        set_audio8_going_flag(0);

        /* get the current status of the service. It is needed due to */
        /* call below to sxm_audio_abort() may change it */
        GET_SERVICE(service_temp);

        /* get the callback for error before aborting the audio layer */
        if (NULL != service) {
            
            cb = service->callback;

            /* service thread has to be detached because it cannot join itself */
            sxm_thread_detach(service->pid);
        }

        UNLOCK(apimutex);

        /* Since an ERROR like a "link loss" was detected, then to abort the audio thread */
        sxm_audio_stop_link_loss();

        /* Have all non related data services report an error and have application restart them */
        sxm_data_service_stop_link_loss();

        /* Is there a callback ? */
        if ((service_temp == SXM_SERVICE_OK) && (NULL != cb)) {
            /* inform the application of an error and the need to reset the SXe */
            cb(SXM_CALLBACK_ERROR, SXM_E_RESET);
        }

    } else {
        UNLOCK(apimutex);
    }
}

/*******************************************************************************
*
* Function    :  sxm_data_service_stop_link_loss
*
* Description : The purpose of this function is to stop non audio releated data services.
*
* Parameters  :
*
*
* Returns     :  None
*
*
*******************************************************************************/
static void sxm_data_service_stop_link_loss(void) {
    sxm_lli_handle_link_loss_for_non_audio_data_services();
}

/*******************************************************************************//**
 *
 * \brief This function handles WBMD callbacks internally.
 *  This function is called to handle WBMD data internally without application
 * intervention. In this case it will call appropriate functions to convert
 * the given WBMD data into a Legacy style format. This is useful for applications
 * already using Legacy data that do not have a need to update.
 *
 * \param[in] type          The type of WBMD message that generated the callback.
 * \param[in] param         mRef associated with the callback.
 *
 ********************************************************************************/
static void sxm_audio_wbmd_callback(UINT32 type, UINT32 param) {

    /* filter out not interesting events */
    switch (type) {
        case SXM_WBMD_TYPE_CHN_UPDATED:
            sxm_audio_ring_post(audio_wbmd_ch_update, (int)type, (int)param);
            break;
        case SXM_WBMD_TYPE_CAT_UPDATED:
            sxm_audio_ring_post(audio_wbmd_cat_update, (int)type, (int)param);
            break;
        case SXM_WBMD_TYPE_EVT_UPDATED:
            sxm_audio_ring_post(audio_wbmd_event_update, (int)type, (int)param);
            break;
        case (UINT32)SXM_WBMD_TYPE_CUT_PLAY_NOW_SENT:
        case SXM_WBMD_TYPE_PROGRAM_PLAY_NOW_SENT:
        case SXM_WBMD_TYPE_SEGMENT_PLAY_NOW_SENT:
        case SXM_WBMD_TYPE_ALL_PLAY_NOW_SENT:
            sxm_audio_ring_post(audio_callback_pad, (int)type, (int)param);
            break;
        case (UINT32)SXM_WBMD_TYPE_CUT_TRIGGER_SENT:
        case SXM_WBMD_TYPE_ALL_TRIGGER_SENT:
            sxm_audio_ring_post(audio_callback_pad, (int)type, (int)param);
            break;
        case (UINT32)SXM_WBMD_TYPE_PROGRAM_TRIGGER_SENT:
        case SXM_WBMD_TYPE_SEGMENT_TRIGGER_SENT:
            sxm_audio_ring_post(audio_callback_pad, (int)type, (int)param);
            break;
        case (UINT32)SXM_WBMD_TYPE_CUT_ARM_SENT:
            sxm_audio_ring_post(audio_callback_lapad, (int)type, (int)param);
            break;
        case (UINT32)SXM_WBMD_TYPE_PROGRAM_ARM_SENT:
        case SXM_WBMD_TYPE_SEGMENT_ARM_SENT:
            sxm_audio_ring_post(audio_callback_lapad, (int)type, (int)param);
            break;
        case SXM_WBMD_TYPE_SEGMENT_ARM_PEND:
            break;
        case SXM_WBMD_TYPE_PROGRAM_TRIGGER_PEND:
            break;
        case SXM_WBMD_TYPE_PROGRAM_ARM_PEND:
            break;
        default:
            break;
    }
}

/*******************************************************************************
 *
 * \brief This function handles display advisory callbacks internally.
 *  This function is called to handle display advisory internally.
 *
 ********************************************************************************/
void sxm_audio_notify_display_advisory(void) {
    sxm_audio_ring_post(audio_callback_display, 0, 0);
}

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
    sxm_audio_ring_post(sxm_audio_gmd_callback, type, param);
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void sxm_audio_sxi8_callback(int type, int param) {
    sxm_audio_ring_post(audio_sxi8_callback, type, param);
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]   type    callback type
 * \param[in]   param   callback
 *
 * \retval  NONE
 *
 ********************************************************************************/
static void sxm_audio8_cuds8_callback(INT32 type, INT32 param) {
    sxm_audio_ring_post(audio8_cuds8_callback, type, param);
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]   type    callback type
 * \param[in]   param   callback
 *
 * \retval  NONE
 *
 ********************************************************************************/
static void sxm_audio8_smcu_callback(INT32 type, INT32 param) {
    sxm_audio_ring_post(audio8_smcu_callback, type, param);
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void sxm_audio_hla_callback(int type, int param) {
    sxm_audio_ring_post(audio_hla_callback, type, param);
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
void sxm_audio_basic_callback(int type, int param) {
    sxm_audio_ring_post(audio_basic_callback, type, param);
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void sxm_audio_thread(ptr dummy) {
    /* prevent compiler warning */
    (void)dummy;

    /* start processing audio callback while the audio service is running */
    while (get_audio8_going_flag()) {
        /* wait for a request to invoke an audio service callback */
        sxm_sem_wait(&service->semvar);

        /* Is the audio service still running ? */
        /* Is there an event in the ring buffer to invoke a call back ? */
        while (get_audio8_going_flag() && is_event_in_ring_buffer()) {

            EventRing ev;

            /* YES - then is event in the ring buffer to process */
            LOCK(service->ring_mutex);
            sxm_audio_ring_read(&ev);
            UNLOCK(service->ring_mutex);

            if (sxm_audio8_get_service() != SXM_SERVICE_STOPPING) {
                ev.callback(ev.type, ev.param);
            }
        }
    }

    return;
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static INT32 sxm_audio_create(void(*callback)(INT32, INT32), SXMAudioCallbacks *cbs, int debugLevel) {

    INT32 rc;
    INT32 mutexInitialized = 0;
    INT32 semInitialized = 0;
    SXMStatus sxmstatus;

    do {
        /********************************************/
        /* ALLOCATE SPACE FOR AUDIO SERVICE         */
        /********************************************/
        if ((service = (Audio8Service*)sxe_calloc(1, sizeof(Audio8Service))) == NULL) {
            rc = SXM_E_NOMEM;
            break;
        }

        /********************************************/
        /* INTIALIZE THE AUDIO SERVICE              */
        /*         STRUCTURE                        */
        /********************************************/
        /* save the audio callback function which will notify the higher
             thread of status changes in the audio service. */
        service->callback = callback;

        /* Save the SXI Message and Link Messages handler function pointer */
        service->acbs = cbs;

        /* comes from module on startup. initially do not have it */
        service->chMapValid = FALSE;

        /* initialize the audio debugging levels */
        service->debug_level = (uint)debugLevel;

        /* before we can use mutexes we must make sure SDK is running, otherwise we may be using
           uninitialized variables during sxm_mutex_init */
        if ((sxm_sdk_status(&sxmstatus) != SXM_E_OK) || (sxmstatus.service != SXM_SERVICE_OK)) {
            rc = SXM_E_STATE;
            break;
        }

        /* ring mutex is used by SXI8 layer callback function (callback_audio)
             to get access and store the "callback type" and "callback parameter" into the ring buffer.
             The "callback type" is an index to a callback function given by the higher layer to the audio service.
             The ring mutex allows only one layer access to the ring buffer */
        if (sxm_mutex_init(&service->ring_mutex, SXM_MUTEX_TYPE_REGULAR) != SXM_EPAL_OK) {
            rc = SXM_E_RESOURCE;
            break;
        }
        mutexInitialized++;

        /* The semaphore is used to inform the audio thread that an event is available in
             the ring buffer from the SXI8 layer. The audio thread will
             wake up and process the event in the ring buffer */
        if (sxm_sem_init(&service->semvar, 0) != SXM_EPAL_OK) {
            rc = SXM_E_RESOURCE;
            break;
        }
        semInitialized++;

        rc = SXM_E_OK;

    } while (FALSE);

    /* Is there a failure ? */
     /* Is the service partially started ? */
    if (rc != SXM_E_OK) {

        /* was the ring mutex  initialized ? */
        if (mutexInitialized) {
            sxm_mutex_destroy(&service->ring_mutex);
        }

        /* was the service mutex  initialized ? */
        if (semInitialized) {
            sxm_sem_destroy(&service->semvar);
        }

        /* was the service memory allocated ? */
        if (service != NULL) {
            sxe_free(service);
        }

        SET_STATUS(SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN);

        service = NULL;
        set_audio8_going_flag(0);
    }

    return rc;
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void sxm_audio_destroy(void) {

    /*******************************************/
    /* STEP 1: SET AUDIO8 STATUS TO STOPPING   */
    /*******************************************/
    SET_SERVICE(SXM_SERVICE_STOPPING);

    /*******************************************/
    /* STEP 2: STOP AUDIO8 LAYER               */
    /*******************************************/
    /* Is the audio thread still running ? */
    if ((service != NULL) && (&(service->pid) != 0) && get_audio8_going_flag()) {

        /* YES - audio thread is still running. lets stop it */
        set_audio8_going_flag(0);

        /* wake up the audio thread */
        sxm_sem_post(&service->semvar);

        /* wait for the audio thread to stop */
        sxm_thread_join(service->pid);
    }

    /*******************************************/
    /* STEP 3: RELEASE RESOURCES AND CLEANUP   */
    /*******************************************/
    /* audio thread is now stopped, clean up and change status to stopped */
    if (service != NULL) {

        /* cleanup the mutex and semaphore and release the service memory */
        sxm_sem_destroy(&service->semvar);
        sxm_mutex_destroy(&service->ring_mutex);
        sxe_free(service);
    }

    service = NULL;

    /* update status information */
    SET_STATUS(SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN);
}

/*******************************************************************************
 *
 * This function provides a basic callback function for services that
 * are required but are not assigned a callback by the application.
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void audio_default_callback(int t, int i) {
    DEBUG_API("(type: %d, param: %d)", t, i);
}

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
    set_audio8_going_flag(1);

    SET_SERVICE(SXM_SERVICE_OK);

    if (sxm_thread_create(&service->pid, &gThreadAttrs, &sxm_audio_thread, NULL) != SXM_EPAL_OK) {
        SET_STATUS(SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN);

        set_audio8_going_flag(0);
        ERROR_API("Thread creation failed");
        return SXM_E_THREAD;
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
 * Runs the audio startup sequence on the user thread
 *
 * \param[in] callback    a user-supplied routine that will receive audio event indications
 * \param[in] cbs         a pointer to a list of custom callbacks
 * \param[in] debugLevel  the debug level for the audio module
 * \param[in] startParam  audio start params in case if the caller wishes to make a tune
 *                        as soon as the SXe allows it, or configure the audio.
 *                        Passing \p NULL means no extra actions on start.
 * \param[out] err        Details about internal start error if the function fails
 *
 * \retval SXM_E_OK     Start was successful.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_STATE  Service already started, or another service using SXI already started.
 * \retval SXM_E_INVAL  User-provided parameter out of range.
 *
 **********************************************************************************/
static int sxm_audio_init_internal(void(*callback)(int, int),
                                   SXMAudioCallbacks *cbs,
                                   const SXMAudio8StartParam *startParam,
                                   int debugLevel,
                                   SXMAudioErrno *err) {
    int rc;
    BOOL audio8Create = FALSE;
    SXMSdkConfig config;


    /* init the error collector */
    err->data.audioStart.component = SXM_AUDIO_STC_INIT;

    /********************************************/
    /* CHECK IF AUDIO SERVICE IS STARTED        */
    /********************************************/
    /* As the audio service previously started ? */
    if (sxm_audio8_get_service() != SXM_SERVICE_STOPPED) {
        /* YES - audio service previously started  ERROR */
        ERROR_API("Already started");
        return SXM_E_STATE;
    }

    /***********************************************/
    /* CHECK IF HIGHER THREAD CALLBACK IS PROVIDED */
    /* (USED FOR NOTIFICATION)                     */
    /***********************************************/
    if ((callback == NULL) || (cbs == NULL)) {
        ERROR_API("NULL callback provided");
        return SXM_E_FAULT;
    }

    /***********************************************/
    /* CHECK IF VALID SID VALUE IS PROVIDED        */
    /***********************************************/
    if ((startParam != NULL) && (startParam->sid < 0 || startParam->sid > SXI_SP_MAX_SID)) {
        ERROR_API("Invalid initial tune sid value provided");
        return SXM_E_INVAL;
    }

    switch (0) {
        default:
        {
            const int adjustedDebugLevel = (int)audio_adjusted_debug_level((uint)debugLevel);
            SXi8StartParam sxiStartParam = {
                1, /* sid */
                SXI_OVERRIDE_ALL_DISABLED, /*overrides */
                0, /* volume -- -96 to +24 dB, default is 0*/
                SXI_MUTE_AUDIO, /* mute -- 0 for unmute, 1 for mute, set default to mute */
                                /* tone */
                                0,  /* BASS - legal range  -12 to 12db, default is zero */
                                0, /* TREBLE - legal range  -12 to 12db, default is zero */
                                   /* equ, BAND GAIN - legal range:  -12 to 12 dB, default is zero */
                                { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 }
            };
            SXi8StartParam *pSxiStartParam = &sxiStartParam;

            /* only attempt to start advanced audio subsystems if have valid callback
            * pointer for advanced functionality */
            if (cbs->content) {
                /********************************************/
                /* INITIALIZE HLA AUDIO SERVICE             */
                /* to allow collecting messages             */
                /********************************************/
                rc = sxm_hla_audio_init();
                if (rc != SXM_E_OK) {
                    ERROR_API("Failed to initialize HLA");
                    break;
                }
            }

            /*********************************************/
            /* CREATE AUDIO SERVICE                      */
            /*********************************************/
            rc = sxm_audio_create(callback, cbs, debugLevel);
            if (rc != SXM_E_OK) {
                ERROR_API("Failed to create audio (rc=%d)", rc);
                break;
            }
            audio8Create = TRUE;
            /* if service started okay and start parameters have been provided then
               save the override input parameter to the service */
            if (startParam != NULL) {
                SET_OVERRIDES((UINT8)startParam->overrides);
            } else {
                SET_OVERRIDES(SXI_OVERRIDE_ALL_DISABLED);
            }

            ENTER_API("(callback=%p, cbs=%p, tuneParam=%p, debugLevel=%d)",
                       callback, cbs, startParam, debugLevel);

            /********************************************/
            /* INTIALIZE LAST TUNED CHANNEL Set to 1 as */
            /* this is the module default if no channel */
            /* is selected.                             */
            /********************************************/
            set_last_tune_sid(1);

            /*********************************************/
            /* INITIALIZE TUNE START TO ENABLE           */
            /*********************************************/
            INIT_TUNESTART_ENABLE();

            /*********************************************/
            /* INITIALIZE THE SOUND                      */
            /*********************************************/
            /* provide the SXI layer with the audio thread callback function
            which process SXI layer events and debugging level */
            if (startParam != NULL) {
                pSxiStartParam->sid = (UINT16)startParam->sid;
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

            /*********************************************/
            /* IINITIALIZE THE SMCU SERVICE              */
            /*********************************************/
            rc = sxm_smcu_init();
            if (rc != SXM_E_OK) {
                ERROR_API("Failed to initialize SMCU (rc=%d)", rc);
                break;
            }

            /*********************************************/
            /* START THE SXI8/LINKS SERVICE              */
            /*********************************************/
            rc = sxm_sxi8_start(sxm_audio_sxi8_callback, pSxiStartParam, adjustedDebugLevel);
            if (rc != SXM_E_OK) {
                ERROR_API("Failed to start SXi (rc=%d)", rc);
                break;
            }

            /* if we are starting with valid start parameters then set the channel number */
            if (pSxiStartParam != NULL) {
                if ((pSxiStartParam->sid > 0) && (pSxiStartParam->sid < SXI_SP_MAX_SID_CNT)) {                       
                    service->sid[get_last_tune_sid()] |= SXM_AUDIO_CONTENT_CHANNEL;
                }
            }

            /*********************************************/
            /* START THE CUDS SERVICE                    */
            /* (CUDS == Code Update Data service)        */
            /*********************************************/
            /* start the CUDS service and register the notification callback */
            (void)sxm_cuds8_register_audio_callback(sxm_audio8_cuds8_callback);
            rc = sxm_cuds8_start(audio_default_callback, adjustedDebugLevel);
            if (rc != SXM_E_OK) {
                ERROR_API("Failed to start CUDS (rc=%d)", rc);
                break;
            }

            /*********************************************/
            /* START THE WBMD SERVICE                    */
            /*********************************************/
            /* start the WBMD services and submitted the request */
            err->data.audioStart.component = SXM_AUDIO_STC_WBMD;
            if (!CALL_EXISTS(wbmd)) {
                cbs->wbmd = audio_default_callback;
            }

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
                ERROR_API("Failed to start WBMD (rc=%d)", rc);
                break;
            }
            if (cbs->wbmd_request != NULL) {
                rc = sxm_wbmd_request(cbs->wbmd_request, cbs->wbmd_request_filter);
                if (rc != SXM_E_OK) {
                    ERROR_API("Failed to set WBMD request, rc=%d", rc);
                    break;
                } else {
                    SET_AUDIO_MODE_WBMD();
                }
            } else {                                       
                /* we are going to transform wbmd events to audio callbacks
                   WBMD data filters set as follows: Do not notify for repeats.
                   Sends additional SXM_WBMD_TYPE_EVT_UPDATED event when all mrefs
                   are in PG cache. Triggers will result in a single Notification for
                   all WBMD objects (Cut, Segment, Trigger). */
                if ((rc = sxm_wbmd_request(sxm_audio_wbmd_callback,
                    (SXM_WBMD_FILTER_REPEAT_MREF |
                     SXM_WBMD_FILTER_FOLLOWUP_EVT |
                     SXM_WBMD_FILTER_INDIVIDUAL_MREF_CB))) != SXM_E_OK) {
                    break;
                } else {
                    SET_AUDIO_MODE_RETROFIT();
                }
            }

            /*********************************************/
            /* START THE GMD  SERVICE                    */
            /* (GMD == Global Metadata Data service)     */
            /*********************************************/
            /* start the GMD services and submitted the request */
            err->data.audioStart.component = SXM_AUDIO_STC_GMD;
            if (!CALL_EXISTS(gmd)) {
                cbs->gmd = audio_default_callback;
            }
            rc = sxm_gmd_start(cbs->gmd, adjustedDebugLevel);
            if (rc != SXM_E_OK) {
                ERROR_API("Failed to start GMD (rc=%d)", rc);
                break;
            }
            (void)sxm_gmd_register_audio_callback(gmd_callback);

#if (SXM_USE_CCLOGO)
            /*********************************************/
            /* STEP 8: START THE CCLOGO  SERVICE         */
            /*********************************************/
            if (CALL_EXISTS(cclogo)) {
                err->data.audioStart.component = SXM_AUDIO_STC_CCLOGO;
                rc = sxm_cclogo_start(cbs->cclogo, adjustedDebugLevel);
                if (rc != SXM_E_OK) {
                    ERROR_API("Failed to start CCLOGO (rc=%d)", rc);
                    break;
                }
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
            /*********************************************/
            /* STEP 9: START THE BCATIMAGE  SERVICE      */
            /*********************************************/
            if (CALL_EXISTS(bcatimage)) {
                err->data.audioStart.component = SXM_AUDIO_STC_BCATIMAGE;
                rc = sxm_bcatimage_start(cbs->bcatimage, adjustedDebugLevel);
                if (rc != SXM_E_OK) {
                    ERROR_API("Failed to start BCATIMAGE (rc=%d)", rc);
                    break;
                }
                if (cbs->bcatimage_request != NULL) {
                    rc = sxm_bcatimage_request(cbs->bcatimage_request, cbs->bcatimage_request_ctx);
                    if (rc != SXM_E_OK) {
                        ERROR_API("Failed to set BCatImage request, rc=%d", rc);
                        break;
                    }
                }
            }
#endif

#if SXM_USE_SPORTSLOGO
            /*********************************************/
            /* STEP 10: START THE Sports Logo SERVICE    */
            /*********************************************/
            if (CALL_EXISTS(slogo)) {
                err->data.audioStart.component = SXM_AUDIO_STC_SPORTSLOGOS;
                rc = sxm_sportslogo_start(cbs->slogo, adjustedDebugLevel);
                if (rc != SXM_E_OK) {
                    ERROR_API("Failed to start BCATIMAGE (rc=%d)", rc);
                    break;
                }
                if (cbs->slogo_request != NULL) {
                    rc = sxm_sportslogo_request(cbs->slogo_request, cbs->slogo_request_ctx);
                    if (rc != SXM_E_OK) {
                        ERROR_API("Failed to set Sports Logo request, rc=%d", rc);
                        break;
                    }
                }
            }
#endif

#if SXM_USE_PIX
            /*********************************************/
            /* STEP 11: START THE Pix SERVICE            */
            /*********************************************/
            err->data.audioStart.component = SXM_AUDIO_STC_PIX;
            if (CALL_EXISTS(pix)) {
                rc = sxm_pix_start(cbs->pix, adjustedDebugLevel);
                if (rc != SXM_E_OK) {
                    ERROR_API("Failed to start PIX (rc=%d)", rc);
                    break;
                }
            }
            if (cbs->pix_request != NULL) {
                rc = sxm_pix_request(cbs->pix_request, cbs->pix_request_filter);
                if (rc != SXM_E_OK) {
                    ERROR_API("Failed to set Pix request, rc=%d", rc);
                    break;
                }
            }
#endif
        }
    }


    if (rc != SXM_E_OK) {
        /* error -- lets cleanup and abort the audio services */
        /* reset the audio */
        /* clean up if something in start sequence failed to start */
        sxm_stop_all_audio_services();

        sxm_stop_service(&sxm_hla_audio_status, &sxm_hla_audio_stop);
        sxm_hla_audio_destroy();

        if (audio8Create) {
            sxm_audio_destroy();
        }

        /* stop SXI related activity */
        sxm_sxi8_power_down_dispatch(SXI8_POWER_DOWN_NORMAL_SHUTDOWN);
        sxm_sxi8_stop();
    } else {
        /* post that initial channel has been tuned */
        if (startParam != NULL) {
            sxm_audio_ring_post(sxm_audio_sxi8_callback_tune, 0, get_last_tune_sid());
        }

        /* all services started post wbmd start - up event to analyze wbmd initial data */
        sxm_audio_ring_post(audio_wbmd_started_callback, 0, 0);
    }
    LEAVE_API("(rc=%d)", rc);

    return rc;
}

/*******************************************************************************//**
 * Runs the audio startup sequence on the user thread.
 * Assumes the service is properly initialized.
 *
 * \param restoreSound whether or not sound settings are to be restored at this stage
 *
 * \return result code
 **********************************************************************************/
static int audio_start_internal(BOOL restoreSound) {
    int rc;

    ENTER_START_API(service->debug_level, "()");

    switch (0) {
        default:
        {

            /********************************************/
            /* START AUDIO SERVICE                      */
            /********************************************/
            rc = audio_service_start();
            if (rc != SXM_E_OK) {
                ERROR_API("Failed to start audio");
                break;
            }

            /* initialize internal audio helper utilities */
            sxm_audio_util_init();

            /* only attempt to start advanced audio subsystems if have valid callback
             * pointer for advanced functionality */
            if (CALL_EXISTS(content)) {
                /********************************************/
                /* START HLA AUDIO SERVICE                  */
                /********************************************/
                rc = sxm_hla_audio_start(service->acbs->content, (int)service->debug_level);
                if (rc != SXM_E_OK) {
                    ERROR_API("Failed to start HLA (rc=%d)", rc);
                    break;
                }
                sxm_hla_audio_request(sxm_audio_hla_callback, 0);
            }

            if (restoreSound) {
                /********************************************/
                /* SET SOUND FROM HERE EXPLICITELY          */
                /********************************************/
                /* restore sound controls values */

                rc = sxm_sxi8_audio_volume_dispatch(sound.volume);
                if (rc == SXM_E_OK) {
                    rc = sxm_sxi8_audio_tone_dispatch(sound.tone[BASS_OFFSET], sound.tone[TREBLE_OFFSET]);
                    if (rc == SXM_E_OK) {
                        rc = sxm_sxi8_equalizer_dispatch(&sound.equ[0]);
                    }
                }
            }

            /* Configure Channel Info dispatches for getting channel attributes */
            rc = sxm_sxi8_status_monitor_dispatch(SXI8_STATUS_MONITOR_ENABLE, CHANNEL_INFO_DISPATCH);
        }
    }

    LEAVE_START_API(service->debug_level, "%s", sxm_sdk_format_result(rc));

    return rc;
}

/*******************************************************************************//**
 *
 * \brief This function determines if the Audio service is running.It checks the 
 * service status. If the status indicates the service is stopped then it returns
 * an error indicating the service is not running.
 * *
 *
 * \retval  SXM_E_OK        Service not stopped
 * \retval  SXM_E_STATE     Service is stopped
 *
 ********************************************************************************/
SXESDK_INTERNAL_API INT32 sxm_is_audio_running(void) {
    int rc = SXM_E_OK;

    /* get the audio status */
    LOCK(dataMutex);
    if (status.service == SXM_SERVICE_STOPPED) {
        rc = SXM_E_STATE;
    }
    UNLOCK(dataMutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Normal Gen 8 SXe Audio services start.
 *
 * The routine starts the audio services as needed, including hla audio, wbmd, bcatlogo,
 * sportslogo, cclogo and gmd. A channel is tuned, audio levels set, etc.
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
 * The module-level callback is described in the “Error Detection and Reporting”
 * section of the SX-9845-0340 Introduction Design Guide is invoked with two
 * parameters - type and param - where type is one of several SDK Callback (event)
 * types defined in sxm_sdk.h, and param is a context (type) sensitive parameter,
 * such as an SXE error code.
 *
 * \param[in] callback    a user-supplied routine that will receive audio event indications
 * \param[in] cbs         a pointer to a list of custom callbacks
 * \param[in] startParam  a pointer to audio parameters to tune, including channel, volume and mute
 * \param[in] debugLevel  the debug level for the audio module
 *
 * \retval SXM_E_OK       success
 * \retval SXM_E_STATE    already started, or another service using SXI already started.
 * \retval SXM_E_ERROR    general error
 * \retval SXM_E_FAULT    null parameter
 * \retval SXM_E_NOMEM    memory allocation failed
 * \retval SXM_E_THREAD   thread creation failed
 * \retval SXM_E_PIPE     no radio device
 * \retval SXM_E_TIMEOUT  timeout waiting for response from module
 * \retval SXM_E_INVAL    parameter not in the expected range
 * \retval SXM_E_RESET    audio service was not able to be created
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_audio_start_ex(void(*callback)(INT32, INT32), SXMAudioCallbacks *cbs, const SXMAudio8StartParam *startParam, INT32 debugLevel) {

    INT32 rc = SXM_E_OK;
    SXMAudioErrno err;
    
    LOCK(apimutex);

    rc = sxm_audio_init_internal(callback, cbs, startParam, debugLevel, &err);
    if (rc == SXM_E_OK) {
        err.data.audioStart.component = SXM_AUDIO_STC_START;
        rc = audio_start_internal((startParam == NULL) ? TRUE : FALSE);
    }

    if (rc != SXM_E_OK) {
        /* if attempting to start already running service then no need to stop */
        if (rc != SXM_E_STATE) {
            /* error -- lets cleanup and abort the audio services */
            /* reset the audio */
            sxm_audio_abort_internal();
        }
        err.type = SXM_AUDIO_ERRNO_TYPE_START;
        err.data.audioStart.code = rc;
        gAudioErrno = err;
    } else {
        gAudioErrno.type = SXM_AUDIO_ERRNO_TYPE_NONE;
    }

    UNLOCK(apimutex);

    return rc;
}

/*******************************************************************************
 *
 * \brief Stop an SXe service.
 * This function calls the status function passed in to determine if the
 * service is running. If the service is running it then calls the stop
 * function passed in.
 * *
 * \param[in] sxm_status       Pointer to a function that checks service status.
 * \param[in] sxm_stop         Pointer to a function that stops the service.
 *
 ********************************************************************************/
static void sxm_stop_service(INT32(*sxm_status)(SXMStatus *), INT32(*sxm_stop)(void)) {
    SXMStatus currStatus;

    if (sxm_status != NULL) {
        (*sxm_status)(&currStatus);
        if (currStatus.service == SXM_SERVICE_OK) {
            (*sxm_stop)();
        }
    }
}

/*******************************************************************************
 *
 * \brief Stop all audio related SXe services.
 *
 ********************************************************************************/
static void sxm_stop_all_audio_services(void) {

#if SXM_USE_PIX
    sxm_stop_service(&sxm_pix_status, &sxm_pix_stop);
#endif

#if (SXM_USE_CCLOGO)
    sxm_stop_service(&sxm_cclogo_status, &sxm_cclogo_stop);
#endif

#if SXM_USE_SPORTSLOGO
    sxm_stop_service(&sxm_sportslogo_status, &sxm_sportslogo_stop);
#endif

#if SXM_USE_BCATIMAGE
    sxm_stop_service(&sxm_bcatimage_status, &sxm_bcatimage_stop);
#endif

    sxm_stop_service(&sxm_gmd_status, &sxm_gmd_stop);

    sxm_stop_service(&sxm_wbmd_status, &sxm_wbmd_stop);

#if SXM_USE_SMCU8
    sxm_stop_service(&sxm_smcu_status, &sxm_smcu_stop);
#endif

    sxm_stop_service(&sxm_cuds8_status, &sxm_cuds8_stop);
}

/*******************************************************************************//**
 *
 * \brief Stop all SXe services.
 * *
 * \param[in] command       Power Down Command for the Module.
 *
 * \retval SXM_E_OK     Power down successful
 * \retval SXM_E_STATE  Audio already stopped
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_audio_stop(INT32 command) {
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);

    do {

        /********************************************/
        /* VERIFY AUDIO SERVICE IS RUNNING          */
        /********************************************/
        if (IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) {
            rc = SXM_E_STATE;
            break;
        }

        /*******************************************/
        /* SET AUDIO STATUS TO STOPPING            */
        /*******************************************/
        SET_STATUS(SXM_SERVICE_STOPPING, SXM_SUBS_UNKNOWN);

        /* Unlocking API mutex. It is not needed any more after state change is done */
        UNLOCK(apimutex);

        /********************************************/
        /* STOP HIGH LEVEL AUDIO                    */
        /********************************************/
        sxm_stop_service(&sxm_hla_audio_status, &sxm_hla_audio_stop);
        sxm_hla_audio_destroy();

        /********************************************/
        /* STOP ALL DATA SERVICES                   */
        /********************************************/
        sxm_stop_all_audio_services();

        /********************************************/
        /* POWER DOWN SXM MODULE                    */
        /********************************************/
        sxm_sxi8_power_down_dispatch((UINT8)command);

        /********************************************/
        /* STOP SXM SXI/LINK LAYER                  */
        /********************************************/
        rc = sxm_sxi8_stop();

        /********************************************/
        /* CLEAN UP AUDIO INSTANCE                  */
        /********************************************/
        LOCK(apimutex);

        sxm_audio_destroy();

    } while (FALSE);

    UNLOCK(apimutex);

    /* this the status from the SXI thread which tells us if the SXM Module was
     powered down successfully or not */
    return rc;
}

/*******************************************************************************//**
 *
 * \brief Stop all SXe services.
 * *
 * \param[in]
 *
 * \retval SXM_E_OK     Power down successful
 * \retval SXM_E_STATE  Audio already stopped
 *
 ********************************************************************************/
static INT32 sxm_audio_stop_link_loss(void) {
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);

    do {

        /********************************************/
        /* STEP 1: VERIFY AUDIO SERVICE IS RUNNING  */
        /********************************************/
        if (IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) {
            rc = SXM_E_STATE;
            break;
        }

        /*******************************************/
        /* STEP 2: SET AUDIO8 STATUS TO STOPPING   */
        /*******************************************/
        SET_STATUS(SXM_SERVICE_STOPPING, SXM_SUBS_UNKNOWN);

        /* Unlocking API mutex. It is not needed any more after state change is done */
        UNLOCK(apimutex);

        /* Audio layer made final determination that there is communication link loss condition active */
        sxm_sxi8_notify_link_loss_condition();

        /********************************************/
        /* STEP 3: STOP ALL DATA SERVICES           */
        /********************************************/
        sxm_stop_all_audio_services();

        /********************************************/
        /* STEP 5: STOP SXM SXI/LINK LAYER          */
        /********************************************/
        /* stop the SXI8 thread */
        rc = sxm_sxi8_stop();

        /* stop high level audio */
        sxm_stop_service(&sxm_hla_audio_status, &sxm_hla_audio_stop);
        sxm_hla_audio_destroy();

        /********************************************/
        /* STEP 6: CLEAN UP AUDIO INSTANCE          */
        /********************************************/
        LOCK(apimutex);

        sxm_audio_destroy();

    } while (FALSE);

    UNLOCK(apimutex);

    /* this the status from the SXI thread which tells us if the SXM Module was
     powered down successfully or not */
    return rc;
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_audio_abort(void) {
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);

    /*******************************************/
    /* STEP 1: SET AUDIO8 STATUS TO STOPPING   */
    /*******************************************/
    SET_STATUS(SXM_SERVICE_STOPPING, SXM_SUBS_UNKNOWN);

    /* Unlocking API mutex. It is not needed any more after state change is done */
    UNLOCK(apimutex);

    /********************************************/
    /* STEP 2: STOP DATA SERVICES               */
    /********************************************/
    sxm_stop_all_audio_services();

    /********************************************/
    /* STEP 3: ABORT SXM SXI/LINK LAYER         */
    /********************************************/
    /* stop the SXI8 thread */
    rc = sxm_sxi8_abort();

    /* stop high level audio */
    sxm_stop_service(&sxm_hla_audio_status, &sxm_hla_audio_stop);
    sxm_hla_audio_destroy();

    /********************************************/
    /* STEP 4: CLEAN UP AUDIO INSTANCE          */
    /********************************************/
    LOCK(apimutex);

    sxm_audio_destroy();

    UNLOCK(apimutex);

    /* this the status from the SXI thread which tells us if the SXM Module was
    powered down successfully or not */
    return rc;
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *       NOTE: this functin has no apimutex protection and is for internal use only
 ********************************************************************************/
SXESDK_INTERNAL_API INT32 sxm_audio_abort_internal(void) {
    INT32 rc = SXM_E_OK;

    /*******************************************/
    /* STEP 1: SET AUDIO8 STATUS TO STOPPING   */
    /*******************************************/
    SET_STATUS(SXM_SERVICE_STOPPING, SXM_SUBS_UNKNOWN);

    /********************************************/
    /* STEP 2: STOP DATA SERVICES               */
    /********************************************/
    sxm_stop_all_audio_services();

    /********************************************/
    /* STEP 3: ABORT SXM SXI/LINK LAYER         */
    /********************************************/
    /* stop the SXI8 thread */
    rc = sxm_sxi8_abort();

    /* stop high level audio */
    sxm_stop_service(&sxm_hla_audio_status, &sxm_hla_audio_stop);
    sxm_hla_audio_destroy();

    /********************************************/
    /* STEP 4: CLEAN UP AUDIO INSTANCE          */
    /********************************************/
    sxm_audio_destroy();

    /* this the status from the SXI thread which tells us if the SXM Module was
    powered down successfully or not */
    return rc;
}


/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_audio_status(SXMStatus *pStatus) {
    int rc = SXM_E_OK;

    LOCK(apimutex);
    
    if (pStatus != NULL) {
        /* get the audio status */
        GET_STATUS(*pStatus);
    } else {
        rc = SXM_E_FAULT;
    }
    
    UNLOCK(apimutex);
    
    return rc;
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
void sxm_audio_do_callback_wbmd_ch_table_update(void) {
    CUR_AUDIO_MODE cMode;
    if (CALL_EXISTS(lineup)) {
        CALL(lineup, SXM_AUDIO_CALLBACK_CHANNEL_LINEUP_UPDATE_WBMD, 0);
    }
    GET_CUR_AUDIO_MODE(cMode);
    if (cMode == WBMD_MODE) { 
        /* if in wbmd mode need to inform HLA on channel table update */
        sxm_hla_audio_send_hla_message(HLA_WBMD_CH_TABLE_UPDATED, NULL, 0);
    }
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
void sxm_audio_do_callback_wbmd_ch_table_update_partial(void) {
    CUR_AUDIO_MODE cMode;
    
    if (CALL_EXISTS(lineup)) {
        CALL(lineup, SXM_AUDIO_CALLBACK_CHANNEL_LINEUP_PARTIAL_UPDATE_WBMD, 0);
    }

    GET_CUR_AUDIO_MODE(cMode);
    if (cMode == WBMD_MODE) {
        /* inform HLA on partial channel table update */
        sxm_hla_audio_send_hla_message(HLA_WBMD_CH_TABLE_UPDATED_PARTIAL, NULL, 0);
    }
    /* inform audio advisory service on partial channel table update */
    sxm_audio_advisory_notify(CHANNEL_TABLE_UPDATE_PARTIAL_MSG, 0);
}

void audio_sxi_callback_category(int t, int v) {
    UNUSED_VAR(t);

    CALL(navigation, SXM_AUDIO_CALLBACK_CATEGORY, v);
}


static void audio_wbmd_cat_update(int t, int v) {
    SXM_WBMD_VER_CAT cat_ver;
    WbmdCatUpdatedInfoAfterTableSwitch updatedInfo;
    int i;

    UNUSED_VAR(t);
    UNUSED_VAR(v);

    do {
        if (!CALL_EXISTS(navigation)) {
            /* not subscribed */
            break;
        }

        if (SXM_E_OK != sxm_wbmd_cat_ver_extract(&cat_ver)) {
            break;
        }
        if (cat_ver.catTabState != SXM_WBMD_TABLE_STATE_AVAIL ||
            cat_ver.catMemTabState != SXM_WBMD_TABLE_STATE_AVAIL) {
            /* not the actual set of tables */
            break;
        }

        /* get cat/supercat updated info */
        if ((sxm_wbmd_cat_updated_info_extract(&updatedInfo) != SXM_E_OK) ||
            ((updatedInfo.wbmdCatUpdatedInfo.valid == FALSE) && (updatedInfo.wbmdCatMemberUpdatedInfo.valid == FALSE))) {
            break;
        }

        /* handle supercategory changes */
        for (i = 1; i <= SXM_WBMD_SUPER_CAT_MAX_NUM; i++) {
            if ((updatedInfo.wbmdCatUpdatedInfo.valid && IS_BIT_SET_IN_MAP((i - 1), updatedInfo.wbmdCatUpdatedInfo.updatedMapSuperCat, sizeof(updatedInfo.wbmdCatUpdatedInfo.updatedMapSuperCat))) ||
                (updatedInfo.wbmdCatMemberUpdatedInfo.valid && IS_BIT_SET_IN_MAP((i - 1), updatedInfo.wbmdCatMemberUpdatedInfo.updatedMapSuperCat, sizeof(updatedInfo.wbmdCatMemberUpdatedInfo.updatedMapSuperCat)))) {
                CALL(navigation, SXM_AUDIO_CALLBACK_SUPER_CATEGORY, i);
            }
        }

        /* handle category changes */
        for (i = 1; i <= SXM_WBMD_CAT_MAX_NUM; i++) {
            if ((updatedInfo.wbmdCatUpdatedInfo.valid && IS_BIT_SET_IN_MAP((i - 1), updatedInfo.wbmdCatUpdatedInfo.updatedMapCat, sizeof(updatedInfo.wbmdCatUpdatedInfo.updatedMapCat))) ||
                (updatedInfo.wbmdCatMemberUpdatedInfo.valid && IS_BIT_SET_IN_MAP((i - 1), updatedInfo.wbmdCatMemberUpdatedInfo.updatedMapCat, sizeof(updatedInfo.wbmdCatMemberUpdatedInfo.updatedMapCat)))) {
                sxm_audio_basic_callback(BASIC_CATEGORY_UPDATE_CALLBACK, i);
            }
        }
    } while (FALSE);
}

static void audio_wbmd_ch_update(int t, int v) {
    int sid;
    WbmdChUpdatedInfo chUpdatedInfo;
    SXMModuleChannelStatusDispatch chStatus;
    SXM_WBMD_VER_CH ch_ver;
    UNUSED_VAR(t);
    UNUSED_VAR(v);

    do {
        if (!CALL_EXISTS(lineup) && !CALL_EXISTS(navigation)) {
            /* not subscribed */
            break;
        }

        if (SXM_E_OK != sxm_wbmd_ch_ver_extract(&ch_ver)) {
            break;
        }

        if (ch_ver.chTabState != SXM_WBMD_TABLE_STATE_AVAIL) {
            /* not the actual set of tables */
            break;
        }

        /* Make sure have subscription vector */
        if (sxm_sxi8_channel_status_dispatch_extract(&chStatus) != SXM_E_OK) {
            break;
        }

        if ((sxm_wbmd_ch_updated_info_extract(&chUpdatedInfo) != SXM_E_OK) || chUpdatedInfo.valid == FALSE) {
            break;
        }

        /* Do basic/extended channel metadata updated callbacks for each sid updated */
        for (sid = 0; sid < SXM_ARCH_NUM_SIDS; sid++) {
            /* only do callbacks for currently subscribed channels */
            if (IS_BIT_SET_IN_MAP(sid, chStatus.chAvailMap, sizeof(chStatus.chAvailMap))) {
                /* basic callbacks */
                if (IS_BIT_SET_IN_MAP(sid, chUpdatedInfo.updatedMapBasic, sizeof(chUpdatedInfo.updatedMapBasic))) {
                    sxm_audio_basic_callback(BASIC_CHANNEL_UPDATE_CALLBACK, SXM_SXI8_CHANNEL_PACK(SXM_SXI8_CHANNEL_UDPATED, sid));
                }
                /* extended callbacks */
                if (IS_BIT_SET_IN_MAP(sid, chUpdatedInfo.updatedMapExtended, sizeof(chUpdatedInfo.updatedMapExtended))) {
                    /* inform the applicaiton of new extended metadata */
                    if (sid == get_last_tune_sid()) {
                        CALL(navigation, SXM_AUDIO_CALLBACK_EXT_CURRENT, sid);
                    } else {
                        CALL(navigation, SXM_AUDIO_CALLBACK_EXT_OTHER, sid);
                    }
                }
            }
        }

        /* do audio callbacks corresponding to new channel table selection */
        sxm_audio_basic_callback(BASIC_CHANNEL_UPDATE_CALLBACK, SXM_SXI8_CHANNEL_PACK(SXM_SXI8_CHANNEL_LINEUP, 0));
        CALL(navigation, SXM_AUDIO_CALLBACK_EXT_METADATA, chUpdatedInfo.chTabCurVer);

        /* channel table updated, notify other services that may be interested */
        sxm_hla_audio_send_hla_message(HLA_WBMD_CH_TABLE_UPDATED, NULL, 0);

    } while (FALSE);
}

static void audio_wbmd_cut_def_update(int t, int v) {

    UNUSED_VAR(t);
    UNUSED_VAR(v);

    return;
}

/*******************************************************************************//**
*
* \brief Generated channel change callback on live mode entry
*
*
*******************************************************************************/
void sxm_audio_do_new_chan_from_mode_change_callback(void) {
    CALL(content, SXM_AUDIO_CALLBACK_CURRENT, get_last_tune_sid());
}

static void audio_wbmd_started_callback(int t, int v) {

    /* when WBMD is just started, some data can be loaded from cfile;
    try extracting and analyzing them */

    audio_wbmd_ch_update(t, v);
    audio_wbmd_cat_update(t, v);
    audio_wbmd_cut_def_update(t, v);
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
SXESDK_API INT32 sxm_audio_set_debug(INT32 debugLevel) {

    INT32 rc;

    LOCK(apimutex);

    /* Is there an audio service running ? */
    if (IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) {
        rc = SXM_E_STATE;
    } else {
        /* set the audio service thread debugging level */
        service->debug_level = (uint)debugLevel;
        DEBUG_API("debugLevel=%d", debugLevel);

        /* set the SXI thread debugging level */
        sxm_sxi8_set_debug(debugLevel);

        rc = SXM_E_OK;
    }

    LEAVE_API("(rc=%d)", rc);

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
SXESDK_API INT32 sxm_audio_get_debug(INT32 *pDebugLevel) {
    INT32 rc;

    LOCK(apimutex);

    ENTER_API("(pDebugLevel: %p)", pDebugLevel);

    if (IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) {
        rc = SXM_E_STATE;
    } else if (NULL == pDebugLevel) {
        rc = SXM_E_FAULT;
    } else {
        *pDebugLevel = (int)service->debug_level;
        DEBUG_API("debugLevel: %d", *pDebugLevel);
        rc = SXM_E_OK;
    }

    LEAVE_API("(): %d", rc);

    UNLOCK(apimutex);

    return rc;
}

#endif /* SXM_USE_GEN8 */


