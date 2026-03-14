/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
*
*$Workfile:      sxm_audio8_mode_tracker.c $
*$Author(s):     Eugene Lopatukhin/Sergei Morenkov/Victor Abreu $
*$Creation Date: 4/11/2017 $
*
*DESCRIPTION
*
*   Implementation file for current audio mode tracker module. This module is
*   used to track which audio mode is currently active and in focus. This helper
*   module used by audio services for operation request validation.
*******************************************************************************/

#include "sxm_build.h"

#if (SXM_USE_GEN8)

#include <util/sxm_common_internal.h>
#include "sxm_audio8_mode_tracker_incl.h"
#include "sxm_audio8.h"
#include "sxm_hla_audio8_incl.h"
#include <util/sxm_callback_incl.h>
#include <channelscan8/sxm_cs8_incl.h>
#include "sxm_audio8_advisory_incl.h"

/* notification callback registered by application */
void(*appCallback)(int, int);

/* current audio mode which is active and in focus*/
static CURRENT_AUDIO_MODE curAudioActiveMode = AUDIO_MODE_INDETERMINATE;

/* previously active audio mode */
static CURRENT_AUDIO_MODE prevAudioActiveMode = AUDIO_MODE_INDETERMINATE;

static BOOL initialModeEstablishedFlag = FALSE;

/* mutex for internal data access */
static SXMMutex_t dataMutex;

static void sxm_amt_req_app_callback(uint status);

/* Private macros */
#define DATA_LOCK() sxm_mutex_lock(&dataMutex)
#define DATA_UNLOCK() sxm_mutex_unlock(&dataMutex)

/* internal helper routines */
static void sxm_audio_mode_tracker_set_active_mode_int(CURRENT_AUDIO_MODE curMode);
static CURRENT_AUDIO_MODE sxm_audio_mode_tracker_get_mode_from_state_int(UINT8 serviceState);


/*******************************************************************************
*
* Function    :  sxm_audio_mode_tracker_start
*
* Description :  This function starts audio mode tracker module.
*
* Parameters  :
*
* Returns     :  SXM_E_OK on successful start and error code otherwise.
*             :
*
* Note        :  A part of HLA initialization procedure
*             :  Executed under exclusive lock. Must be free of other HLA locks.
********************************************************************************/
int sxm_audio_mode_tracker_start(void(*callback)(int, int)) {
    int rc = SXM_E_NOMEM;

    /* create data protection mutex (recursive) */
    if (sxm_mutex_init(&dataMutex, SXM_MUTEX_TYPE_RECURSIVE) == SXM_EPAL_OK) {

        appCallback = callback;
        curAudioActiveMode = AUDIO_MODE_INDETERMINATE;
        prevAudioActiveMode = AUDIO_MODE_INDETERMINATE;
        initialModeEstablishedFlag = FALSE;
        rc = SXM_E_OK;
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  sxm_audio_mode_tracker_stop
*
* Description :  This function stops audio mode tracker module.
*
* Parameters  :
*
* Returns     :
*
* Note        :  A part of HLA termination procedure
*             :  Executed under exclusive lock. Must be free of other HLA locks.
********************************************************************************/
void sxm_audio_mode_tracker_stop(void) {

    sxm_mutex_destroy(&dataMutex);

    curAudioActiveMode = prevAudioActiveMode = AUDIO_MODE_INDETERMINATE; 
}

/*******************************************************************************
*
* Function    :  sxm_audio_mode_tracker_set_active_mode
*
* Description :  This function set active mode based on reported service state.
*
* Parameters  :
*
* Returns     :
*
* Note        :  Executed under exclusive lock. Must be free of other HLA locks.
*             
********************************************************************************/
void sxm_audio_mode_tracker_set_active_mode(UINT8 serviceState) {
    CURRENT_AUDIO_MODE curMode;

    DATA_LOCK();
    if ((curMode = sxm_audio_mode_tracker_get_mode_from_state_int(serviceState)) != AUDIO_MODE_INVALID) {
        /* set new mode and generate appropriate callbacks if new mode is different then current mode */
        sxm_audio_mode_tracker_set_active_mode_int(curMode);
    }
    DATA_UNLOCK();
}

/*******************************************************************************
*
* Function    :  sxm_audio_mode_tracker_get_mode_from_state_int
*
* Description :  This helper function figures out mode from now playing dispatch state.
*
* Parameters  :
*
* Returns     :
*
* Note        :  
*
********************************************************************************/
static CURRENT_AUDIO_MODE sxm_audio_mode_tracker_get_mode_from_state_int(UINT8 serviceState) {
    CURRENT_AUDIO_MODE curMode = AUDIO_MODE_INVALID;
    UINT8 service = serviceState & NOW_PLAYING_SERVICE_MASK;
    UINT8 state = (serviceState & NOW_PLAYING_STATE_MASK) >> NOW_PLAYING_STATE_SHIFT;

    
    switch (service) {
        case NO_AUDIO_SERVICE_SELECTED:
            curMode = AUDIO_MODE_INDETERMINATE;
            break;
        case SEQUENTIAL_PLAYING:
            switch (state) {
                case NO_AUDIO_SELECTED:
                    // something wrong ignore
                    break;
                case PLAYING_FROM_LIVE_POINT:
                    if (sxm_cs_is_cs_active()) {
                        curMode = AUDIO_MODE_CS_ACTIVE;
                    } else {
                        curMode = AUDIO_MODE_LIVE_AUDIO_ACTIVE;
                    }
                    break;
                case PLAYING_FROM_STORED_AUDIO:
                case PAUSED:
                    if (sxm_cs_is_cs_active()) {
                        curMode = AUDIO_MODE_CS_ACTIVE;
                    } else {
                        curMode = AUDIO_MODE_IR_ACTIVE;
                    }
                    break;
            }
            break;
        case TUNEMIX_PLAYING:
            curMode = AUDIO_MODE_TM_ACTIVE;
            break;
        case SPORTSFLASH_PLAYING:
            curMode = AUDIO_MODE_SF_ACTIVE;
            break;
        case TUNESCAN_PLAYING:
            curMode = AUDIO_MODE_TS_ACTIVE;
            break;
        case ALERT_PLAYING:
            curMode = AUDIO_MODE_ALERT_ACTIVE;
            break;
        case TONE_PLAYING:
            curMode = AUDIO_MODE_TONE_ACTIVE;
            break;
        case SEQUENTIAL_AD_ALERT_SEQUENCE:
            curMode = AUDIO_MODE_AD_ACTIVE;
            break;
        default:
            break;
    }
    return curMode;
}

/*******************************************************************************
*
* Function    :  sxm_audio_mode_tracker_set_active_mode_int
*
* Description :  This function sets active audio mode.
*
* Parameters  :
*           1 :  curMode = current audio mode
*
* Returns     :
*             :
*
* Note        :  Should be called in HLA thread context or under HLA service lock.
********************************************************************************/
static void sxm_audio_mode_tracker_set_active_mode_int(CURRENT_AUDIO_MODE curMode) {

    BOOL liveModeChannelCallbackNeeded = FALSE;

    DATA_LOCK();

    /* is there a mode change */
    if (curAudioActiveMode != curMode) {
        /* do mode exit callback */
        switch (curAudioActiveMode) {
            case AUDIO_MODE_INDETERMINATE:
                break;
            case AUDIO_MODE_LIVE_AUDIO_ACTIVE:
                sxm_amt_req_app_callback(SET_AMT_CALLBACK_STATUS(AMT_LIVE_MODE_EXITED, AMT_DETAIL_NONE));
                break;
            case AUDIO_MODE_IR_ACTIVE:
                sxm_amt_req_app_callback(SET_AMT_CALLBACK_STATUS(AMT_IR_MODE_EXITED, AMT_DETAIL_NONE));
                break;
            case AUDIO_MODE_SF_ACTIVE:
                sxm_amt_req_app_callback(SET_AMT_CALLBACK_STATUS(AMT_SF_MODE_EXITED, AMT_DETAIL_NONE));
                break;
            case AUDIO_MODE_TM_ACTIVE:
                sxm_amt_req_app_callback(SET_AMT_CALLBACK_STATUS(AMT_TM_MODE_EXITED, AMT_DETAIL_NONE));
                break;
            case AUDIO_MODE_CS_ACTIVE:
                sxm_amt_req_app_callback(SET_AMT_CALLBACK_STATUS(AMT_CS_MODE_EXITED, AMT_DETAIL_NONE));
                break;
            case AUDIO_MODE_ALERT_ACTIVE:
                sxm_amt_req_app_callback(SET_AMT_CALLBACK_STATUS(AMT_ALERT_MODE_EXITED, AMT_DETAIL_NONE));
                break;
            case AUDIO_MODE_TONE_ACTIVE:
                sxm_amt_req_app_callback(SET_AMT_CALLBACK_STATUS(AMT_TONE_MODE_EXITED, AMT_DETAIL_NONE));
                break;
            case AUDIO_MODE_AD_ACTIVE:
                sxm_amt_req_app_callback(SET_AMT_CALLBACK_STATUS(AMT_AD_MODE_EXITED, AMT_DETAIL_NONE));
                break;
           default:
                break;
        }

        /* when entering live mode from cold start no callback needed. Only on successive move transitions need one */
        if (curAudioActiveMode != AUDIO_MODE_INDETERMINATE) {
            liveModeChannelCallbackNeeded = TRUE;
        }
        
        /* save previous active mode */
        prevAudioActiveMode = curAudioActiveMode;
        /* set new active mode */
        curAudioActiveMode = curMode;

        /* do mode entry callback */
        switch (curAudioActiveMode) {
            case AUDIO_MODE_INDETERMINATE:
                break;
            case AUDIO_MODE_LIVE_AUDIO_ACTIVE:
                sxm_amt_req_app_callback(SET_AMT_CALLBACK_STATUS(AMT_LIVE_MODE_ENTERED, AMT_DETAIL_NONE));

                if (liveModeChannelCallbackNeeded) {
                    /* need to generate channel update callback here */
                    sxm_audio_do_new_chan_from_mode_change_callback();
                }

                /* inform audio advisory service */
                sxm_audio_advisory_notify(LIVE_MODE_ENTERED_MSG, 0);

                break;
            case AUDIO_MODE_IR_ACTIVE:
                sxm_amt_req_app_callback(SET_AMT_CALLBACK_STATUS(AMT_IR_MODE_ENTERED, AMT_DETAIL_NONE));
                break;
            case AUDIO_MODE_SF_ACTIVE:
                sxm_amt_req_app_callback(SET_AMT_CALLBACK_STATUS(AMT_SF_MODE_ENTERED, AMT_DETAIL_NONE));
                break;
            case AUDIO_MODE_TM_ACTIVE:
                sxm_amt_req_app_callback(SET_AMT_CALLBACK_STATUS(AMT_TM_MODE_ENTERED, AMT_DETAIL_NONE));
                break;
            case AUDIO_MODE_CS_ACTIVE:
                sxm_amt_req_app_callback(SET_AMT_CALLBACK_STATUS(AMT_CS_MODE_ENTERED, AMT_DETAIL_NONE));

                if (liveModeChannelCallbackNeeded) {
                    /* need to generate channel update callback here */
                    sxm_audio_do_new_chan_from_mode_change_callback();
                }

                /* inform audio advisory service */
                sxm_audio_advisory_notify(LIVE_MODE_ENTERED_MSG, 0);
                
                break;
            case AUDIO_MODE_ALERT_ACTIVE:
                sxm_amt_req_app_callback(SET_AMT_CALLBACK_STATUS(AMT_ALERT_MODE_ENTERED, AMT_DETAIL_NONE));
                break;
            case AUDIO_MODE_TONE_ACTIVE:
                sxm_amt_req_app_callback(SET_AMT_CALLBACK_STATUS(AMT_ALERT_MODE_ENTERED, AMT_DETAIL_NONE));
                break;
            case AUDIO_MODE_AD_ACTIVE:
                 sxm_amt_req_app_callback(SET_AMT_CALLBACK_STATUS(AMT_AD_MODE_ENTERED, AMT_DETAIL_NONE));
                 break;

            default:
                break;
        }
    }

    DATA_UNLOCK();
}

/*******************************************************************************
*
* Function    :  sxm_audio_mode_tracker_get_active_mode
*
* Description :  This function gets active audio mode.
*
* Parameters  :
*           1 :  pCurMode = pointer which gets populated with current audio mode
*
* Returns     :  TRUE on successful get and FALSE otherwise.
*             :
*
* Note        :
********************************************************************************/
BOOL sxm_audio_mode_tracker_get_active_mode(CURRENT_AUDIO_MODE *pCurMode) {

    BOOL rc = TRUE;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK() && (pCurMode != NULL)) {
        DATA_LOCK();
        *pCurMode = curAudioActiveMode;
        DATA_UNLOCK();
    } else {
        rc = FALSE;
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************
*
* Function    :  sxm_audio_mode_tracker_get_prev_active_mode
*
* Description :  This function gets previously active audio mode.
*
* Parameters  :
*           1 :  pCurMode = pointer which gets populated with previously active audio mode
*
* Returns     :  TRUE on successful get and FALSE otherwise.
*             :
*
* Note        :
********************************************************************************/
BOOL sxm_audio_mode_tracker_get_prev_active_mode(CURRENT_AUDIO_MODE *pCurMode) {

    BOOL rc = TRUE;
    if (pCurMode != NULL) {
        SERVICE_LOCK_SHARED();
        if (IS_SERVICE_RUNNING_OK()) {
            DATA_LOCK();
            *pCurMode = prevAudioActiveMode;
            DATA_UNLOCK();
        } else {
            rc = FALSE;
        }
        SERVICE_UNLOCK();
    } else {
        rc = FALSE;
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  sxm_audio_mode_tracker_is_active_mode
*
* Description :  This function compares active mode against the mode supplied and returns true if modes match.
*
* Parameters  :
*           1 :  curMode = mode compared against currently active mode
*
* Returns     :  TRUE if modes match and false otherwise
*             :
*
* Note        :  Is intended for use from HLA thread context or under HLA service lock.
*             :  In other cases it is better to use sxm_audio_mode_tracker_get_active_mode()
*             :  instead.
********************************************************************************/
BOOL sxm_audio_mode_tracker_is_active_mode(CURRENT_AUDIO_MODE curMode) {

    BOOL rc = FALSE;

    if (IS_SERVICE_RUNNING_OK()) {
        DATA_LOCK();
        if (curMode == curAudioActiveMode) {
            rc = TRUE;
        }
        DATA_UNLOCK();
    }

    return rc;
}


static void sxm_amt_req_app_callback(uint status) {
    sxm_callback_req(appCallback, SXM_AUDIO_CALLBACK_AUDIO_MODE_TRACKER, status);
}

#endif /* SXM_USE_GEN8 */




