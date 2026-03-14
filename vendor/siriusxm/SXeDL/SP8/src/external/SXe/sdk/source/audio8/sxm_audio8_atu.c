/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*****************************************************************************//**
 * \file sxm_audio8_atu.c
 * $Author(s):     Eugene Lopatukhin/Sergei Morenkov/Victor Abreu $
 * \date 04/7/2017
 *
 * Implementation of the SiriusXM SDK GEN8 audio tunning service API's.
 ********************************************************************************/


#include "sxm_build.h"

#define DEBUG_TAG "audio8"

#if (SXM_USE_GEN8)
#include "sxm_hla_audio8_incl.h"
#include "sxm_audio8_internal.h"
#include "sxm_audio8_advisory_incl.h"
#include "sxm_audio8.h"
#include "sxm_gmd.h"
#include <gmd/sxm_gmd_internal.h>
#include "sxm_wbmd.h"
#include <util/sxm_callback_incl.h>
#include <hostplayback8/sxm_hap8_internal.h>
#include <channelscan8/sxm_cs8_incl.h>
#include "util/sxm_audio_util_internal.h"

 /* Checks callback existence */
#define CALL_EXISTS(member) (service->acbs->member != NULL)

 /* callback function call  */
#define CALL(member, type, param) (CALL_EXISTS(member) ? service->acbs->member(type, param) : (void)0)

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

/* how is channel selection performed */
typedef enum {
    CHAN,
    SID,
    CHAN_UP_IN_CAT,
    CHAN_DOWN_IN_CAT,
    SID_UP,
    SID_DOWN
} TUNE_TYPE;

typedef struct {
    TUNE_TYPE tuneType;
    UINT16 chOrSid;
    INT32 cat;
    INT32 overrides;
} ATU_CONFIG_TUNE;

typedef struct {
    ATU_OP_STATE state;
    void(*callback)(int, int);
    BOOL callbackEnabled;
    UINT16 tuneSid;
} ATU_SERVICE_STRUCT;

static ATU_SERVICE_STRUCT atu;

#define IS_ATU_CURRENTLY_ON() (atu.state != ATU_IDLE_MODE)
#define IS_ATU_CUR_PROCESSING_REQ_STATE() (atu.state == ATU_CH_TUNE_IN_PROGRESS)
#define CHANGE_SERVICE_STATE(newState) {atu.state = newState; nowPlayingDispatchCount = 0;}


static BOOL sxm_atu_send_message(ATU_MSG_TYPE msgType, const void * msgData, uint msgSize);
static ATU_REQ_STATUS sxm_audio_tune_sid_generic(INT32 sid, INT32 overrides, TUNE_TYPE tuneType);
static ATU_REQ_STATUS sxm_audio_tune_ch_generic(INT32 chan, int cat, INT32 overrides, TUNE_TYPE tuneType);
static UINT32 sxm_get_legacy_advisory_ind_code(CHANNEL_OP_NOT_OK_REASON chTuneNotOkReason);

#define ATU_SEND(_t, _d, _s) sxm_atu_send_message(_t, (const void *)_d, _s)
#define NOTIFY(t,d,v) sxm_atu_req_app_callback(SET_ATU_CALLBACK_STATUS_VAL(t,d,v))


#define SET_CH_SID_0_IN_MAP(_map) (BITSET(_map.chAvailMap[CH_AVAIL_MAP_SIZE_BYTES - 1], 0))


static UINT8 nowPlayingDispatchCount = 0;

static SXMMutex_t dataMutex = SXM_PAL_MUTEX_INITIALIZER;
static SXMMutex_t apiMutex = SXM_PAL_MUTEX_INITIALIZER;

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
SXESDK_INTERNAL_API int sxm_atu_start(void(*callback)(int, int)) {
    atu.state = ATU_IDLE_MODE;
    atu.callback = callback;
    atu.callbackEnabled = TRUE;
    atu.tuneSid = 0;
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
SXESDK_INTERNAL_API void sxm_atu_stop(void) {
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
SXESDK_API void sxm_audio_tune_application_callback_enable(BOOL enable) {
    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        LOCK(dataMutex);
        atu.callbackEnabled = enable;
        UNLOCK(dataMutex);
    }
    SERVICE_UNLOCK();
}

/*******************************************************************************//**
*
* \brief Queues the request for audio tune to the channel specified by its SID
*
* \param[in] sid       sid of the channel to be tuned to
*
* \return request queueing status
*
* \note This function does not require application to pass overrides. This is the
*       prefered method for tuning a SID.
*
*******************************************************************************/
SXESDK_API ATU_REQ_STATUS sxm_audio_tune_sid_ex(INT32 sid) {
    ATU_REQ_STATUS rc;

    LOCK(apiMutex);
    rc = sxm_audio_tune_sid_generic(sid, sxm_audio8_get_overrides(), SID);
    UNLOCK(apiMutex);
    return rc;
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
* \note This function requires application to pass overrides. This function is for
*       Legacy systems that do not wish to change code.
*
*******************************************************************************/
SXESDK_API ATU_REQ_STATUS sxm_audio_tune_sid(INT32 sid, INT32 overrides) {
    ATU_REQ_STATUS rc;

    LOCK(apiMutex);
    sxm_audio8_set_overrides((UINT8)overrides);
    rc = sxm_audio_tune_sid_generic(sid, overrides, SID);
    UNLOCK(apiMutex);
    
    return rc;
}

/*******************************************************************************//**
*
* \brief Queues the request for audio tune up to next SID relative to current
*
* \param[in] sid       sid reference value from which to tune up.
*
* \return request queueing status
*
* \note This function does not require application to pass overrides. This is the
*       prefered method for tuning a SID.
*
*******************************************************************************/
SXESDK_API ATU_REQ_STATUS sxm_audio_tune_sid_up_ex(INT32 sid) {
    ATU_REQ_STATUS rc;

    LOCK(apiMutex);
    /* need this since generic routine is used for channel tuning but for this API sid 0 is not valid */
    if (sid == 0) {
        rc = ATU_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM;
    } else {
        rc = sxm_audio_tune_sid_generic(sid, sxm_audio8_get_overrides(), SID_UP);
    }
    UNLOCK(apiMutex);
    return rc;
}

/*******************************************************************************//**
*
* \brief Queues the request for audio tune up to next SID relative to current
*
* \param[in] sid       sid reference value from which to tune up.
* \param[in] overrides overrides channel selection limits
*
* \return request queueing status
*
* \note This function requires application to pass overrides. This function is for
*       Legacy systems that do not wish to change code.
*
*******************************************************************************/
SXESDK_API ATU_REQ_STATUS sxm_audio_tune_sid_up(INT32 sid, INT32 overrides) {
    ATU_REQ_STATUS rc;

    LOCK(apiMutex);
    sxm_audio8_set_overrides((UINT8)overrides);
    /* need this since generic routine is used for channel tuning but for this API sid 0 is not valid */
    if (sid == 0) {
        rc = ATU_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM;
    } else {
        rc = sxm_audio_tune_sid_generic(sid, overrides, SID_UP);
    }
    UNLOCK(apiMutex);
    
    return rc;
}

/*******************************************************************************//**
*
* \brief Queues the request for audio tune down to next SID relative to current
*
* \param[in] sid       sid reference value from which to tune down.
*
* \return request queueing status
*
* \note This function does not require application to pass overrides. This is the
*       prefered method for tuning a SID.
*
*******************************************************************************/
SXESDK_API ATU_REQ_STATUS sxm_audio_tune_sid_down_ex(INT32 sid) {
    ATU_REQ_STATUS rc;

    LOCK(apiMutex);
    /* need this since generic routine is used for channel tuning but for this API sid 0 is not valid */
    if (sid == 0) {
        rc = ATU_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM;
    } else {
        rc = sxm_audio_tune_sid_generic(sid, sxm_audio8_get_overrides(), SID_DOWN);
    }
    UNLOCK(apiMutex);
    
    return rc;
}

/*******************************************************************************//**
*
* \brief Queues the request for audio tune down to next SID relative to current
*
* \param[in] sid       sid reference value from which to tune down.
* \param[in] overrides overrides channel selection limits
*
* \return request queueing status
*
* \note This function requires application to pass overrides. This function is for
*       Legacy systems that do not wish to change code.
*
*******************************************************************************/
SXESDK_API ATU_REQ_STATUS sxm_audio_tune_sid_down(INT32 sid, INT32 overrides) {
    ATU_REQ_STATUS rc;

    LOCK(apiMutex);
    sxm_audio8_set_overrides((UINT8)overrides);
    /* need this since generic routine is used for channel tuning but for this API sid 0 is not valid */
    if (sid == 0) {
        rc = ATU_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM;
    } else {
        rc = sxm_audio_tune_sid_generic(sid, overrides, SID_DOWN);
    }
    UNLOCK(apiMutex);
    return rc;
}

/*******************************************************************************//**
*
* \brief Generic routine handling audio tuning by sid
*
* \param[in] sid         sid
* \param[in] overrides   overrides for sid being tuned
* \param[in] tuneType    specifies type of tuning being performed. Refer to "TUNE_TYPE" enum
*                        for supported types of tuning.
*
* \return request queueing status
*
*******************************************************************************/
static ATU_REQ_STATUS sxm_audio_tune_sid_generic(INT32 sid, INT32 overrides, TUNE_TYPE tuneType) {

    ATU_REQ_STATUS rc = ATU_REQ_SUCCESS;
    ATU_CONFIG_TUNE tune;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        if (((sid >= 0) && (sid <= SXI8_SID_MAX)) && !(overrides & ~SXI_OVERRIDE_MASK)) {

            tune.tuneType = tuneType;
            tune.chOrSid = (UINT16)sid;
            tune.cat = 0;
            tune.overrides = overrides;

            if (!ATU_SEND(ATU_CHANNEL_SELECT, &tune, sizeof(tune))) {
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
*
* \return request queueing status
*
* \note This function does not require application to pass overrides. This is the
*       prefered method for tuning a SID.
*
*******************************************************************************/
SXESDK_API ATU_REQ_STATUS sxm_audio_tune_ex(int chan) {
    ATU_REQ_STATUS rc;
    
    LOCK(apiMutex);
    rc = sxm_audio_tune_ch_generic(chan, SXM_WBMD_CAT_ALL_NUM, sxm_audio8_get_overrides(), CHAN);
    UNLOCK(apiMutex);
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
* \note This function requires application to pass overrides. This function is for
*       Legacy systems that do not wish to change code.
*
*******************************************************************************/
SXESDK_API ATU_REQ_STATUS sxm_audio_tune(int chan, int overrides) {
    ATU_REQ_STATUS rc;
    
    LOCK(apiMutex);
    sxm_audio8_set_overrides((UINT8)overrides);
    rc = sxm_audio_tune_ch_generic(chan, SXM_WBMD_CAT_ALL_NUM, overrides, CHAN);
    UNLOCK(apiMutex);
    
    return rc;
}

/*******************************************************************************//**
*
* \brief Queues the request for audio tune to the next accessible channel
*        in the specified category
*
* \param[in] chan      base channel id
* \param[in] cat       category id
*
* \return request queueing status
*
* \note This function does not require application to pass overrides. This is the
*       prefered method for tuning a SID.
*
*******************************************************************************/
SXESDK_API ATU_REQ_STATUS sxm_audio_tune_chan_up_ex(int chan, int cat) {
    ATU_REQ_STATUS rc;

    LOCK(apiMutex);
    rc = sxm_audio_tune_ch_generic(chan, cat, sxm_audio8_get_overrides(), CHAN_UP_IN_CAT);
    UNLOCK(apiMutex);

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
* \note This function requires application to pass overrides. This function is for
*       Legacy systems that do not wish to change code.
*
*******************************************************************************/
SXESDK_API ATU_REQ_STATUS sxm_audio_tune_chan_up(int chan, int cat, int overrides) {
    ATU_REQ_STATUS rc;

    LOCK(apiMutex);
    sxm_audio8_set_overrides((UINT8)overrides);
    rc = sxm_audio_tune_ch_generic(chan, cat, overrides, CHAN_UP_IN_CAT);
    UNLOCK(apiMutex);

    return  rc;
}

/*******************************************************************************//**
*
* \brief Queues the request for audio tune to the previous accessible channel
*        in the specified category
*
* \param[in] chan      base channel id
* \param[in] cat       category id
*
* \return request queueing status
*
* \note This function does not require application to pass overrides. This is the
*       prefered method for tuning a SID.
*
*******************************************************************************/
SXESDK_API ATU_REQ_STATUS sxm_audio_tune_chan_dn_ex(int chan, int cat) {
    ATU_REQ_STATUS rc;
    
    LOCK(apiMutex);
    rc = sxm_audio_tune_ch_generic(chan, cat, sxm_audio8_get_overrides(), CHAN_DOWN_IN_CAT);
    UNLOCK(apiMutex);
    
    return rc;
}

/*******************************************************************************//**
*
* \brief Queues the request for audio tune to the previous accessible channel
*        in the specified category
*
* \param[in] chan      base channel id
* \param[in] cat       category id
* \param[in] overrides overrides channel selection limits
*   2
* \return request queueing status
*
* \note This function requires application to pass overrides. This function is for
*       Legacy systems that do not wish to change code.
*
*******************************************************************************/
SXESDK_API ATU_REQ_STATUS sxm_audio_tune_chan_dn(int chan, int cat, int overrides) {
    ATU_REQ_STATUS rc;
    Audio8Service *service = get_audio8_service_object();

    LOCK(apiMutex);
    sxm_audio8_set_overrides((UINT8)overrides);
    rc = sxm_audio_tune_ch_generic(chan, cat, overrides, CHAN_DOWN_IN_CAT);
    UNLOCK(apiMutex);
    return rc;
}

/*******************************************************************************//**
*
* \brief Generic routine handling audio tuning by channel
*
* \param[in] chan        channel #
* \param[in] overrides   overrides for sid being tuned
* \param[in] tuneType    specifies type of tuning being performed. Refer to "TUNE_TYPE" enum
*                        for supported types of tuning.
*
* \return request queueing status
*
*******************************************************************************/
static ATU_REQ_STATUS sxm_audio_tune_ch_generic(INT32 chan, int cat, INT32 overrides, TUNE_TYPE tuneType) {

    ATU_REQ_STATUS rc = ATU_REQ_SUCCESS;
    ATU_CONFIG_TUNE tune;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        if (((chan >= 0) && (chan <= WB_CH_MAX)) &&
            ((cat == SXM_WBMD_CAT_ALL_NUM) || ((cat <= SXM_WBMD_CAT_MAX_NUM + NUM_OF_USER_CATS) && (cat != 0))) && !(overrides & ~SXI_OVERRIDE_MASK)) {

            tune.tuneType = tuneType;
            tune.chOrSid = (UINT16)chan;
            tune.cat = cat;
            tune.overrides = overrides;

            if (!ATU_SEND(ATU_CHANNEL_SELECT, &tune, sizeof(tune))) {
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
    BOOL callbackEnabled;

    LOCK(dataMutex);
    callbackEnabled = atu.callbackEnabled;
    UNLOCK(dataMutex);

    if (callbackEnabled) {
        sxm_callback_req(atu.callback, SXM_AUDIO_CALLBACK_AUDIO_TUNE, cb_status);
    }
}

static void sxm_atu_simulate_ch0_tune(void) {
    SXMAudioSoundObject sound;
    Audio8Service *service = get_audio8_service_object();
    
    /* abort the channel scan if it is running */
    sxm_cs_internal_abort_req();

    /* mute audio if unmuted and now radio id is part of channel 0 */
    if ((sxm_audio_get_sound(&sound) == SXM_E_OK) && (sound.mute == SXI_UNMUTE)) {
        sound.mute = SXI_MUTE_AUDIO;
        sxm_audio_set_sound(&sound);
    }

    /* newly tuned virtual channel is 0 simulate audio tune callback */
    sxm_audio_sxi8_callback_tune(SXM_SXI8_CALLBACK_TUNE, 0);

    NOTIFY(ATU_OPERATION_SUCCESS, ATU_CHANNEL_SELECT_SUCCESS, 0);

    /* notify audio advisory handler */
    sxm_audio_advisory_notify(NOMINAL_MSG, 0);

    /* simulate pad callback with radio ID  which is stored in channel 0 */
    CALL(navigation, SXM_AUDIO_CALLBACK_CURRENT, 0);
}

/*******************************************************************************//**
*
* \brief Routine which handles actual tuning under the context of hla tread.
*
* \param[in] tune        Tuning configuration information
*
* \return None
*
*******************************************************************************/
static void sxm_atu_process_channel_select_req_int(const ATU_CONFIG_TUNE *tune) {
    UINT16 sidToTune = 0;
    BOOL okToTune = TRUE;
    SXMModuleChannelStatusDispatch chStatus;
    SXM_WBMD_CHANNEL_ATTR chAttrib;
    UINT16 chAttribCount;
    CHANNEL_OP_NOT_OK_REASON chTuneNotOkReason;
    INT32 rc = SXM_E_OK;
    UINT16 sid = 0;
    SXMModuleSystemStatusDispatch moduleSystemStatusDispatch;

    /* Tune is not allowed during Host Playback */
    if (TRUE == sxm_hap_is_playback_in_progress()) {
        NOTIFY(ATU_OPERATION_FAIL, ATU_OPERATION_INVAL_FOR_CUR_MODULE_ACTIVE_MODE, 0);
    } else if (!IS_ATU_CUR_PROCESSING_REQ_STATE()) {
        /* special case of getting radio id (virtual channel 0 for legacy compatibility) */
        if ((tune->chOrSid == 0) && ((tune->tuneType == CHAN) || (tune->tuneType == SID))) {
            sxm_atu_simulate_ch0_tune();
        } else {
            /* tuning non zero channel */
            switch (tune->tuneType) {
                case SID:
                    /* case of channel table not decoded allow sid 1 to go through */
                    if (tune->chOrSid == 1) {
                        /* ok to proceed to tune sid */
                        sidToTune = tune->chOrSid;
                    } else {
                        if ((rc = sxm_sxi8_channel_status_dispatch_extract(&chStatus)) == SXM_E_OK) {
                            if ((rc = sxm_audio_util_is_sid_operation_ok(tune->chOrSid, (UINT8 *)chStatus.chAvailMap, (UINT8)tune->overrides, TRUE, &chTuneNotOkReason)) == SXM_E_OK) {
                                /* ok to proceed to tune sid */
                                sidToTune = tune->chOrSid;
                            } else {
                                okToTune = FALSE;
                                /* figure out callback info since channel can't be tuned */
                                if (rc == SXM_E_NOENT) {

                                    NOTIFY(ATU_OPERATION_FAIL, ATU_CHANNEL_SELECT_FAIL, sxm_get_legacy_advisory_ind_code(chTuneNotOkReason));

                                    /* notify audio advisory handler */
                                    sxm_audio_advisory_notify(sxm_get_advisory_msg_from_tune_not_ok(chTuneNotOkReason), tune->chOrSid);

                                } else {
                                    /* something wrong internally with SXe just simulate CHAN_UNAVAIL */
                                    NOTIFY(ATU_OPERATION_FAIL, ATU_CHANNEL_SELECT_FAIL, sxm_get_legacy_advisory_ind_code(CHAN_UNAVAIL));

                                    /* notify audio advisory handler */
                                    sxm_audio_advisory_notify(sxm_get_advisory_msg_from_tune_not_ok(CHAN_UNAVAIL), tune->chOrSid);
                                }
                            }
                        } else {
                            okToTune = FALSE;
                            /* something wrong internally with SXe just simulate CHAN_UNAVAIL */
                            NOTIFY(ATU_OPERATION_FAIL, ATU_CHANNEL_SELECT_FAIL, sxm_get_legacy_advisory_ind_code(CHAN_UNAVAIL));

                            /* notify audio advisory handler */
                            sxm_audio_advisory_notify(sxm_get_advisory_msg_from_tune_not_ok(CHAN_UNAVAIL), tune->chOrSid);
                        }
                    }
                    break;
                case CHAN:
                    /* case of channel table not decoded allow channel 1 to go through */
                    if (tune->chOrSid == 1) {
                        /* ok to proceed to tune sid */
                        sidToTune = tune->chOrSid;
                    } else {

                        if ((rc = sxm_sxi8_channel_status_dispatch_extract(&chStatus)) == SXM_E_OK) {
                            if ((rc = sxm_audio_util_is_ch_operation_ok(tune->chOrSid, (UINT8 *)chStatus.chAvailMap, (UINT8)tune->overrides, &sidToTune, TRUE, &chTuneNotOkReason)) == SXM_E_OK) {
                                /* ok to proceed to tune sid */
                            } else {
                                okToTune = FALSE;
                                /* figure out callback info since channel can't be tuned */
                                if (rc == SXM_E_NOENT) {
                                    NOTIFY(ATU_OPERATION_FAIL, ATU_CHANNEL_SELECT_FAIL, sxm_get_legacy_advisory_ind_code(chTuneNotOkReason));

                                    /* notify audio advisory handler */
                                    sxm_wbmd_ch_entry_extract_sid_value(tune->chOrSid, &sid);
                                    sxm_audio_advisory_notify(sxm_get_advisory_msg_from_tune_not_ok(chTuneNotOkReason), sid);

                                } else {
                                    /* something wrong internally with SXe just simulate CHAN_UNAVAIL */
                                    NOTIFY(ATU_OPERATION_FAIL, ATU_CHANNEL_SELECT_FAIL, sxm_get_legacy_advisory_ind_code(CHAN_UNAVAIL));
                                    /* notify audio advisory handler */
                                    sxm_wbmd_ch_entry_extract_sid_value(tune->chOrSid, &sid);
                                    sxm_audio_advisory_notify(sxm_get_advisory_msg_from_tune_not_ok(CHAN_UNAVAIL), sid);
                                }
                            }
                        } else {
                            okToTune = FALSE;
                            /* something wrong internally with SXe just simulate CHAN_UNAVAIL */
                            NOTIFY(ATU_OPERATION_FAIL, ATU_CHANNEL_SELECT_FAIL, sxm_get_legacy_advisory_ind_code(CHAN_UNAVAIL));
                            /* notify audio advisory handler */
                            sxm_wbmd_ch_entry_extract_sid_value(tune->chOrSid, &sid);
                            sxm_audio_advisory_notify(sxm_get_advisory_msg_from_tune_not_ok(CHAN_UNAVAIL), sid);
                        }
                    }
                    break;
                case SID_UP:
                    if (sxm_sxi8_channel_status_dispatch_extract(&chStatus) == SXM_E_OK) {
                        SET_CH_SID_0_IN_MAP(chStatus);
                        if (sxm_wbmd_ch_wattr_sort_sidnum_sidmap_extract(SXM_WBMD_CAT_ALL_NUM,
                            (UINT8)tune->overrides, (UINT8 *)chStatus.chAvailMap, &chAttribCount, &chAttrib) == SXM_E_OK) {

                            if (!sxm_get_sid_to_tune(tune->chOrSid, &sidToTune, TRUE, TRUE, chAttribCount, &chAttrib)) {
                                okToTune = FALSE;
                                NOTIFY(ATU_OPERATION_FAIL, ATU_CHANNEL_SELECT_FAIL, sxm_get_legacy_advisory_ind_code(CHAN_UNAVAIL));
                                /* notify audio advisory handler */
                                sxm_audio_advisory_notify(sxm_get_advisory_msg_from_tune_not_ok(CHAN_UNAVAIL), 0);
                            }

                        } else {
                            okToTune = FALSE;
                            NOTIFY(ATU_OPERATION_FAIL, ATU_CHANNEL_SELECT_FAIL, sxm_get_legacy_advisory_ind_code(CHAN_UNAVAIL));
                            /* notify audio advisory handler */
                            sxm_audio_advisory_notify(sxm_get_advisory_msg_from_tune_not_ok(CHAN_UNAVAIL), 0);
                        }
                    } else {
                        okToTune = FALSE;
                        NOTIFY(ATU_OPERATION_FAIL, ATU_CHANNEL_SELECT_FAIL, sxm_get_legacy_advisory_ind_code(CHAN_UNAVAIL));
                        /* notify audio advisory handler */
                        sxm_audio_advisory_notify(sxm_get_advisory_msg_from_tune_not_ok(CHAN_UNAVAIL), 0);
                    }
                    break;                                                                         
                case SID_DOWN:
                    if (sxm_sxi8_channel_status_dispatch_extract(&chStatus) == SXM_E_OK) {
                        SET_CH_SID_0_IN_MAP(chStatus);
                        if (sxm_wbmd_ch_wattr_sort_sidnum_sidmap_extract(SXM_WBMD_CAT_ALL_NUM,
                            (UINT8)tune->overrides, (UINT8 *)chStatus.chAvailMap, &chAttribCount, &chAttrib) == SXM_E_OK) {

                            if (!sxm_get_sid_to_tune(tune->chOrSid, &sidToTune, TRUE, FALSE, chAttribCount, &chAttrib)) {
                                okToTune = FALSE;
                                NOTIFY(ATU_OPERATION_FAIL, ATU_CHANNEL_SELECT_FAIL, sxm_get_legacy_advisory_ind_code(CHAN_UNAVAIL));
                                /* notify audio advisory handler */
                                sxm_audio_advisory_notify(sxm_get_advisory_msg_from_tune_not_ok(CHAN_UNAVAIL), 0);
                            }

                        } else {
                            okToTune = FALSE;
                            NOTIFY(ATU_OPERATION_FAIL, ATU_CHANNEL_SELECT_FAIL, sxm_get_legacy_advisory_ind_code(CHAN_UNAVAIL));
                            /* notify audio advisory handler */
                            sxm_audio_advisory_notify(sxm_get_advisory_msg_from_tune_not_ok(CHAN_UNAVAIL), 0);

                        }
                    } else {
                        okToTune = FALSE;
                        NOTIFY(ATU_OPERATION_FAIL, ATU_CHANNEL_SELECT_FAIL, sxm_get_legacy_advisory_ind_code(CHAN_UNAVAIL));
                        /* notify audio advisory handler */
                        sxm_audio_advisory_notify(sxm_get_advisory_msg_from_tune_not_ok(CHAN_UNAVAIL), 0);
                    }
                    break;
                case CHAN_UP_IN_CAT:
                    if (sxm_sxi8_channel_status_dispatch_extract(&chStatus) == SXM_E_OK) {
                        SET_CH_SID_0_IN_MAP(chStatus);
                        rc = sxm_audio_extract_ch_wattr_sort_chnum((UINT8)tune->cat, (UINT8)tune->overrides, (UINT8 *)chStatus.chAvailMap, &chAttribCount, &chAttrib);

                        if (rc == SXM_E_OK) {
                            if (!sxm_get_sid_to_tune(tune->chOrSid, &sidToTune, FALSE, TRUE, chAttribCount, &chAttrib)) {
                                okToTune = FALSE;
                                NOTIFY(ATU_OPERATION_FAIL, ATU_CHANNEL_SELECT_FAIL, sxm_get_legacy_advisory_ind_code(CHAN_UNAVAIL));
                                /* notify audio advisory handler */
                                sxm_audio_advisory_notify(sxm_get_advisory_msg_from_tune_not_ok(CHAN_UNAVAIL), 0);
                            }
                        } else {
                            okToTune = FALSE;
                            NOTIFY(ATU_OPERATION_FAIL, ATU_CHANNEL_SELECT_FAIL, sxm_get_legacy_advisory_ind_code(CHAN_UNAVAIL));
                            /* notify audio advisory handler */
                            sxm_audio_advisory_notify(sxm_get_advisory_msg_from_tune_not_ok(CHAN_UNAVAIL), 0);
                        }
                    } else {
                        okToTune = FALSE;
                        NOTIFY(ATU_OPERATION_FAIL, ATU_CHANNEL_SELECT_FAIL, sxm_get_legacy_advisory_ind_code(CHAN_UNAVAIL));
                        /* notify audio advisory handler */
                        sxm_audio_advisory_notify(sxm_get_advisory_msg_from_tune_not_ok(CHAN_UNAVAIL), 0);
                    }
                    break;
                case CHAN_DOWN_IN_CAT:
                    if (sxm_sxi8_channel_status_dispatch_extract(&chStatus) == SXM_E_OK) {
                        SET_CH_SID_0_IN_MAP(chStatus);
                        rc = sxm_audio_extract_ch_wattr_sort_chnum((UINT8)tune->cat, (UINT8)tune->overrides, (UINT8 *)chStatus.chAvailMap, &chAttribCount, &chAttrib);

                        if (rc == SXM_E_OK) {
                            if (!sxm_get_sid_to_tune(tune->chOrSid, &sidToTune, FALSE, FALSE, chAttribCount, &chAttrib)) {
                                okToTune = FALSE;
                                NOTIFY(ATU_OPERATION_FAIL, ATU_CHANNEL_SELECT_FAIL, sxm_get_legacy_advisory_ind_code(CHAN_UNAVAIL));
                                /* notify audio advisory handler */
                                sxm_audio_advisory_notify(sxm_get_advisory_msg_from_tune_not_ok(CHAN_UNAVAIL), 0);
                            }
                        } else {
                            okToTune = FALSE;
                            NOTIFY(ATU_OPERATION_FAIL, ATU_CHANNEL_SELECT_FAIL, sxm_get_legacy_advisory_ind_code(CHAN_UNAVAIL));
                            /* notify audio advisory handler */
                            sxm_audio_advisory_notify(sxm_get_advisory_msg_from_tune_not_ok(CHAN_UNAVAIL), 0);
                        }
                    } else {
                        okToTune = FALSE;
                        NOTIFY(ATU_OPERATION_FAIL, ATU_CHANNEL_SELECT_FAIL, sxm_get_legacy_advisory_ind_code(CHAN_UNAVAIL));
                        /* notify audio advisory handler */
                        sxm_audio_advisory_notify(sxm_get_advisory_msg_from_tune_not_ok(CHAN_UNAVAIL), 0);
                    }
                    break;
                default:
                    okToTune = FALSE;
                    NOTIFY(ATU_OPERATION_FAIL, ATU_CHANNEL_SELECT_FAIL, sxm_get_legacy_advisory_ind_code(CHAN_UNAVAIL));
                    /* notify audio advisory handler */
                    sxm_audio_advisory_notify(sxm_get_advisory_msg_from_tune_not_ok(CHAN_UNAVAIL), 0);
                    break;
            }

            /* is good sid for tuning found ?*/
            if (okToTune) {

                if (sidToTune == 0) {
                    sxm_atu_simulate_ch0_tune();
                } else {
                    switch (sxm_sxi8_audio_select_dispatch(SXI8_BEGIN_SEQUENTIAL_PLAYBACK_TUNE_START, sidToTune,
                                                            sxm_hap_get_audio_dispatch_extcmd(), 0, 0, 0, 0, 0, 0)) {
                        case SXM_E_OK: 
                            /* handling for special corner case (surgical strike) of being in no signal environment and doing channel tune. */
                            /* when sxm_sxi8_audio_select_dispatch is sent for channel tune per EMMA request */
                            if ((sxm_sxi8_system_status_dispatch_extract(&moduleSystemStatusDispatch) == SXM_E_OK) && 
                                (GET_SIGNAL(moduleSystemStatusDispatch.summaryStatus) == NUM_BARS_VERY_WEAK_OR_NO_SIGNAL)) {

                               /* in this case channel tune is always good */
                               /* abort the channel scan if it is running */
                                sxm_cs_internal_abort_req();

                                CHANGE_SERVICE_STATE(ATU_IDLE_MODE);

                                /* simulate audio tune callback */
                                sxm_audio_sxi8_callback_tune(SXM_SXI8_CALLBACK_TUNE, sidToTune);

                                /* do atu callback */
                                NOTIFY(ATU_OPERATION_SUCCESS, ATU_CHANNEL_SELECT_SUCCESS, sidToTune);

                                /* notify audio advisory handler */
                                sxm_audio_advisory_notify(NOMINAL_MSG, sidToTune);
                                /* update tuned channel */
                                set_last_tune_sid(sidToTune);

                            } else {
                                /* follow normal good signal flow */
                                atu.tuneSid = sidToTune;
                                CHANGE_SERVICE_STATE(ATU_CH_TUNE_IN_PROGRESS);
                                /* wait for now playing dispatch to consider channel tune operation completed. */
                            }
                            
                            break;
                        case SXM_E_TIMEOUT:
                            NOTIFY(ATU_OPERATION_FAIL, ATU_FAIL_SXI_ERROR, 0);
                            break;
                        case SXM_E_ERROR:
                            NOTIFY(ATU_OPERATION_FAIL, ATU_CHANNEL_SELECT_FAIL, sxm_get_legacy_advisory_ind_code(CHAN_UNAVAIL));
                            /* notify audio advisory handler */
                            sxm_audio_advisory_notify(sxm_get_advisory_msg_from_tune_not_ok(CHAN_UNAVAIL), 0);
                            break;
                        default:
                            break;
                    }
                }
            }
        }
    } else {
        NOTIFY(ATU_OPERATION_FAIL, ATU_BUSY_PROCESSING_PREV_REQ, 0);
    }
}

/*******************************************************************************//**
*
* \brief Routine which remaps channel not tuned reason into legacy indication code.
*        This is done for backwards compatibility.
*
* \param[in] chTuneNotOkReason        Reason why channel tune did not work.
*
* \return Legacy indication code.
*
*******************************************************************************/
static UINT32 sxm_get_legacy_advisory_ind_code(CHANNEL_OP_NOT_OK_REASON chTuneNotOkReason) {
    UINT32 indCode;
    switch (chTuneNotOkReason) {
        case CHAN_UNAVAIL:
            indCode = IC_CHAN_UNAVAIL;
            break;
        case CHAN_UNSUB:
            indCode = IC_CHAN_UNSUB;
            break;
        case CHAN_MATURE:
            indCode = IC_CHAN_MATURE;
            break;
        case CHAN_LOCKED:
            indCode = IC_CHAN_LOCKED;
            break;
        case CHAN_SKIPPED:
        default:
            /* ignore these and just put nominal */
            indCode = IC_NOMINAL;
            break;
    }

    return indCode;
}

/*******************************************************************************//**
*
* \brief Routine which handles processing of now playing dispatch when channel tuning
*        operation is in progress.
*
* \param[in] pDispatch         Pointer to now playing dispatch data.
*
* \return None
*
*
*******************************************************************************/
SXESDK_INTERNAL_API void sxm_atu_process_now_playing_dispatch(const SXMModuleNowPlayingDispatch *pDispatch) {
    switch (atu.state) {
        case ATU_IDLE_MODE:
            break;
        case ATU_CH_TUNE_IN_PROGRESS:
            if ((GET_NOW_PLAYING_SERVICE(pDispatch->serviceState) == SEQUENTIAL_PLAYING) &&
                (GET_NOW_PLAYING_STATE(pDispatch->serviceState) != NO_AUDIO_SELECTED) &&
                (atu.tuneSid == pDispatch->sid)) {

                /* abort the channel scan if it is running */
                sxm_cs_internal_abort_req();

                CHANGE_SERVICE_STATE(ATU_IDLE_MODE);

                /* simulate audio tune callback */
                sxm_audio_sxi8_callback_tune(SXM_SXI8_CALLBACK_TUNE, pDispatch->sid);

                /* do atu callback */
                NOTIFY(ATU_OPERATION_SUCCESS, ATU_CHANNEL_SELECT_SUCCESS, pDispatch->sid);

                /* notify audio advisory handler */
                sxm_audio_advisory_notify(NOMINAL_MSG, pDispatch->sid);
                /* update tuned channel */
                set_last_tune_sid(pDispatch->sid);

            } else {
                nowPlayingDispatchCount++;
                if (nowPlayingDispatchCount == NOW_PLAYING_DISPATCH_COUNT_FOR_FAIL) {
                    CHANGE_SERVICE_STATE(ATU_IDLE_MODE);
                    NOTIFY(ATU_OPERATION_FAIL, ATU_CHANNEL_SELECT_FAIL, sxm_get_legacy_advisory_ind_code(CHAN_UNAVAIL));
                    /* notify audio advisory handler */
                    sxm_audio_advisory_notify(sxm_get_advisory_msg_from_tune_not_ok(CHAN_UNAVAIL), pDispatch->sid);
                }
            }
            break;
        default:
            break;
    }
}

SXESDK_INTERNAL_API void sxm_atu_process(uint msgType, const void * msgData, uint msgSize) {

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
static BOOL sxm_atu_send_message(ATU_MSG_TYPE msgType, const void * msgData, uint msgSize) {
    return sxm_hla_audio_send_any_message(HLA_ATU_SPECIFIC, msgType, msgData, msgSize, FALSE);
}
#endif /* SXM_USE_GEN8 */


