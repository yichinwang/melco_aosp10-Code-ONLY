/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
*
*$Workfile:      sxm_audio_mode_tracker.c $
*$Author(s):     Eugene Lopatukhin $
*$Creation Date: 7/21/2014 $
*
*DESCRIPTION
*
*   Implementation file for current audio mode tracker module. This module is
*   used to track which audio mode is currently active and in focus. This helper
*   module used by audio services for operation request validation.
*******************************************************************************/
#include "sxm_build.h"

#if (!SXM_USE_GEN8)

#include <util/sxm_common_internal.h>
#include "sxm_audio_mode_tracker_incl.h"
#include "sxm_audio.h"
#include "sxm_hla_audio_incl.h"
#include <util/sxm_callback_incl.h>


/* notification callback registered by application */
void(*appCallback)(int, int);

/* current audio mode which is active and in focus*/
static CURRENT_AUDIO_MODE curAudioActiveMode = AUDIO_MODE_INDETERMINATE;
static BOOL initialModeEstablishedFlag = FALSE;

/* mutex for internal data access */
static SXMMutex_t dataMutex;

static void sxm_amt_req_app_callback(uint status);

/* Private macros */
#define DATA_LOCK() sxm_mutex_lock(&dataMutex)
#define DATA_UNLOCK() sxm_mutex_unlock(&dataMutex)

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

    curAudioActiveMode = AUDIO_MODE_INDETERMINATE;
}

/*******************************************************************************
 *
 * Function    :  sxm_audio_mode_tracker_set_active_mode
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
void sxm_audio_mode_tracker_set_active_mode(CURRENT_AUDIO_MODE curMode) {

    BOOL liveModeChannelCallbackNeeded = FALSE;

    DATA_LOCK();

    /* is there a mode change */
    if (curAudioActiveMode != curMode) {
        /* do mode exit callback */
        switch(curAudioActiveMode) {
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
            case AUDIO_MODE_TWN_ACTIVE:
                sxm_amt_req_app_callback(SET_AMT_CALLBACK_STATUS(AMT_TWN_MODE_EXITED, AMT_DETAIL_NONE));
                break;
            case AUDIO_MODE_TS_ACTIVE:
                sxm_amt_req_app_callback(SET_AMT_CALLBACK_STATUS(AMT_TS_MODE_EXITED, AMT_DETAIL_NONE));
                break;
            case AUDIO_MODE_CS_ACTIVE:
                sxm_amt_req_app_callback(SET_AMT_CALLBACK_STATUS(AMT_CS_MODE_EXITED, AMT_DETAIL_NONE));
                break;
            default:
                break;
        }

        /* when entering live mode from cold start no callback needed. Only on successive move transitions need one */
        if (curAudioActiveMode != AUDIO_MODE_INDETERMINATE) {
            liveModeChannelCallbackNeeded = TRUE;
        }

        /* set new active mode */
        curAudioActiveMode = curMode;

        /* do mode entry callback */
        switch(curAudioActiveMode) {
            case AUDIO_MODE_INDETERMINATE:
                break;
            case AUDIO_MODE_LIVE_AUDIO_ACTIVE:
                sxm_amt_req_app_callback(SET_AMT_CALLBACK_STATUS(AMT_LIVE_MODE_ENTERED, AMT_DETAIL_NONE));
                if (liveModeChannelCallbackNeeded) {
                    /* need to genarate channel update callback here */
                    sxm_audio_do_new_chan_from_mode_change_callback();
                }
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
            case AUDIO_MODE_TWN_ACTIVE:
                sxm_amt_req_app_callback(SET_AMT_CALLBACK_STATUS(AMT_TWN_MODE_ENTERED, AMT_DETAIL_NONE));
                break;
            case AUDIO_MODE_TS_ACTIVE:
                sxm_amt_req_app_callback(SET_AMT_CALLBACK_STATUS(AMT_TS_MODE_ENTERED, AMT_DETAIL_NONE));
                break;
            case AUDIO_MODE_CS_ACTIVE:
                sxm_amt_req_app_callback(SET_AMT_CALLBACK_STATUS(AMT_CS_MODE_ENTERED, AMT_DETAIL_NONE));
                break;
            default:
                break;
        }
    }

    DATA_UNLOCK();
}

/*******************************************************************************
 *
 * Function    :  sxm_audio_mode_tracker_drop_active_mode
 *
 * Description :  This function sets active audio mode to AUDIO_MODE_INDETERMINATE
 *                if the current audio mode is equal to the specified one.
 * Parameters  :
 *           1 :  curMode = current audio mode
 *
 * Returns     :
 *             :
 *
 * Note        :  Should be called in HLA thread context or under HLA service lock.
 ********************************************************************************/
void sxm_audio_mode_tracker_drop_active_mode(CURRENT_AUDIO_MODE curMode) {

    DATA_LOCK();
    if (curMode == curAudioActiveMode) {
        sxm_audio_mode_tracker_set_active_mode(AUDIO_MODE_INDETERMINATE);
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

/*******************************************************************************
 *
 * Function    :  sxm_audio_mode_tracker_set_up_initial_active_mode_if_needed
 *
 * Description :  This function establish initial mode only once when radio comes up.
 *
 * Parameters  :
 *           1 :  curMode = mode compared against currently active mode
 *
 * Returns     :  TRUE if modes match and false otherwise
 *             :
 *
 * Note        :  Should be called in HLA thread context or under HLA service lock.
 ********************************************************************************/
void sxm_audio_mode_tracker_set_up_initial_active_mode_if_needed(unsigned short indCode) {

    DATA_LOCK();

    if (!initialModeEstablishedFlag &&
        (curAudioActiveMode == AUDIO_MODE_INDETERMINATE) &&
        (indCode == IC_NOMINAL)) {
            sxm_audio_mode_tracker_set_active_mode(AUDIO_MODE_LIVE_AUDIO_ACTIVE);

        initialModeEstablishedFlag = TRUE;
    }

    DATA_UNLOCK();
}

static void sxm_amt_req_app_callback(uint status) {
    sxm_callback_req(appCallback, SXM_AUDIO_CALLBACK_AUDIO_MODE_TRACKER, status);
}

#endif /* !SXM_USE_GEN8 */

