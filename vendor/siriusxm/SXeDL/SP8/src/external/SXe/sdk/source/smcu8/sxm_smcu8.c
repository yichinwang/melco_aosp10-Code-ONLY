/************************************************************************
*                                                                      *
*            SXM_SMCU8.C                                               *
*            ============                                              *
*                                                                      *
*           Copyright 2013 Sirius XM Radio, Inc.                       *
*                  All Rights Reserved.                                *
*    Licensed Materials - Property of Sirius XM Radio, Inc.            *
*                                                                      *
*    Implementation of the Satellite Module Code Update Service (SMCU) *
*                                                                      *
************************************************************************//**
* \file sxm_smcu8.c
* \author SXM
* \date 08/22/2018
*
* Implementation of SMCU module
*
************************************************************************/
#include "sxm_build.h"

#if (SXM_USE_SMCU8)

/** Debugging related definitions */
#ifdef DEBUG_VAR
#undef  DEBUG_VAR
#endif
#define DEBUG_VAR ((service) ? service->debug_level : (uint)(-1))
#ifdef DEBUG_TAG
#undef DEBUG_TAG
#endif
#define DEBUG_TAG   "smcu"

#include "sxm_smcu8_internal.h"
#include "sxm_audio8.h"
#include <fwu8/sxm_fwu8_internal.h>
#include <util/sxm_audio_util_internal.h>

/** A pointer to the service structure for SMCU.*/
static SmcuService *service;
static APPLY_STATUS_TYPE sxmSMCUApplyStatus;
static SMCU_State smcuState;

/** Status indicates if the service is running, and if
*  the service is Subscribed.
*/
static SXMStatus status = { SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN };

/** A mutex used to ensure serial execution of the Service commands. */
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;

/** A mutex used to ensure no data read-write collisions. */
static SXMMutex_t dataMutex = SXM_PAL_MUTEX_INITIALIZER;

/** Thread attributes */
static const SXMThreadAttrs_t gThreadAttrs = { SMCU_THREAD_NAME, 0U, 0U };

SXMSem_t *pSemSMCURestart;
/** save thread ID, when stopping in standalone mode this ID is needed to join the SMCU thread */
SXMThread_t smcuThreadID = 0;

/******************************/
/*  CALLBACK FUNCTION         */
/******************************/
/* a function pointer passed into the SMCU thread by an audio level
thread. The SMCU thread uses the function pointer to report back
status or error conditions to the audio thread */
static void(*audio_callback)(INT32, INT32) = NULL;

static void smcu_no_audio_callback(int t, int v);
void *get_smcu_callback(void) { return smcu_no_audio_callback; }


#define DATA_LOCK() sxm_mutex_lock(&(dataMutex))
#define DATA_UNLOCK() sxm_mutex_unlock(&(dataMutex))
#define GET_SMCU_STATE(_a) (_a = smcuState)
#define PUT_SMCU_STATE(_a) (smcuState = _a)
#define SXM_SMCU_NEXT_STATE() (smcuState = smcuState + 1)
#define IS_SERVICE_RUNNING_OK() (status.service == SXM_SERVICE_OK)
#define IS_SERVICE_STOPPED() (status.service == SXM_SERVICE_STOPPED)
#define IS_UPDATE_DONE() (fwuStatus.substate == SXM_E_OK)
#define SMCU_MAKE_PTR(_p) _p = (char *)sxe_malloc(SXE_FILE_PATH_MAX_SIZE);\
            if (_p == NULL) {\
                rc = SXM_E_NOMEM;\
                bStopService = TRUE;\
                break;}
#define SMCU_STOP_UPDATE() sxm_smcu_send_message(NULL, 0, SMCU_FWU_MSG_STOP)
/* This is used in places where an update has finished. In cases where the reset timer needs to be started
   then set _startTimer to TRUE */
#define NOTIFY_SMCU_COMPLETE(_startTimer) { status.substate = SXM_E_OK;\
                                            DATA_UNLOCK();\
                                            SMCU_STOP_UPDATE();\
                                            if (_startTimer == TRUE) {\
                                                sxm_smcu_start_reset_timer(SMCU_EVENT_START_TIMER); }\
                                            DATA_LOCK();    }
/* This is used in places where a CAP (CAP only or coupled) update has completed successfully. In these 
   cases the reset timer must be started, but the status of CAPFWOp must be checked to determine how
   long the reset timer should be. Do not use for unsuccessful update cases or any case not involving
   the CAP. */
#define NOTIFY_SMCU_COMPLETE_WITH_CAP_CHECK() { status.substate = SXM_E_OK;\
                                                DATA_UNLOCK();\
                                                SMCU_STOP_UPDATE();\
                                                if (sxm_audio_is_capfwop_bad() == TRUE) {\
                                                    sxm_smcu_start_reset_timer(SMCU_EVENT_START_BAD_CAP_TIMER); }\
                                                else {\
                                                    sxm_smcu_start_reset_timer(SMCU_EVENT_START_TIMER); }\
                                                DATA_LOCK(); }

/******************************/
/*   HELPER FUNCTIONs         */
/******************************/

/*****************************************************************************//**
 * This function stops various parts of the service when stopping.
 *
 * First stop the FWU service, then delete any files created as there is no need to
 * keep them any more, stop the thread and queues, mutexes, etc, update the status
 * and free service memory. and free service memory. 
 * 
 ********************************************************************************/
static void sxm_smcu_cleanup(void) {
    void(*callback)(int, int);

    DATA_LOCK();
    status.service = SXM_SERVICE_STOPPING;
    if (NULL != service)
    {
        DATA_UNLOCK();
        /* if FWU is running then we must stop it here */
        sxm_fwu_stop();
        DATA_LOCK();
        /* if in Standalone mode we will need to notify the app when done so save the pointer to the callback */
        callback = service->callback;

        /* remove copied files as needed and stop service */
        sxm_file_remove(SMCU_FILE_TYPE, SMCU_SERVICE_NAME, SXM_SMCU_COP_FILE);
        sxm_file_remove(SMCU_FILE_TYPE, SMCU_SERVICE_NAME, SXM_SMCU_CAP_FILE);

        /* when the service stops itself the following is not needed */
        if (SXM_EPAL_OK != sxm_thread_isme(smcuThreadID)) {
            /* Tell the thread to kill itself */
            sxm_smcu_send_message(NULL, 0, SMCU_APP_MSG_STOP);
            /* wait for thread completion */
            DATA_UNLOCK();
            sxm_thread_join(smcuThreadID);
            DATA_LOCK();
            smcuThreadID = 0;
        }

        sxm_queue_destroy(&service->smcu_msgQueue);
        sxm_mutex_destroy(&service->smcu_queueMutex);

        /* close open file and free resources */
        if (sxmSMCUApplyStatus.state == SXM_USTATE_APPLYING) {
            /* if in the middle of applying an update (% complete not 0 or 100.0) then we must change
               the state to Done and update the status of any file in the middle of being updated */
            sxmSMCUApplyStatus.state = SXM_USTATE_DONE;
            if (IS_IN_RANGE(sxmSMCUApplyStatus.CAPFileComplete, SXM_SMCU_MIN_APPLYING, SXM_SMCU_MAX_APPLYING) == TRUE) {
                sxmSMCUApplyStatus.CAPFileStatus = SXM_FILESTATE_FAIL;
            }
            if (IS_IN_RANGE(sxmSMCUApplyStatus.COPFileComplete, SXM_SMCU_MIN_APPLYING, SXM_SMCU_MAX_APPLYING) == TRUE) {
                sxmSMCUApplyStatus.COPFileStatus = SXM_FILESTATE_FAIL;
            }
        }
        /* if not in Standalone mode notify SMCU is done and other services (CUDS) pending on FWU can proceed */
        if ((service->bIsStandalone == FALSE) && (audio_callback != NULL)) {
            DATA_UNLOCK();
            (*audio_callback)(SMCU_EVENT_FW_UPDATE, 0);
            DATA_LOCK();
        }

        sxe_free(service);
        service = NULL;
        /* if this is Standalone mode (callback defined) then notify the app SMCU is done */
        if (callback != NULL) {
            DATA_UNLOCK();
            (*callback)(SXM_AUDIO_CALLBACK_SMCU_DONE, 0);
            DATA_LOCK();
        }
    }
    /* calling function has locked mutex already so this is protected */
    status.service = SXM_SERVICE_STOPPED;
    DATA_UNLOCK();

    /* if needed post semaphore to indicate SMCU has stopped */
    sxm_smcu_post_audio_init_sem();
    LEAVE_UTL("");
    return;

}

/*********************************************************************//**
 *
 * This function updates a local copy of the SMCU Apply Status.
 *
 * This allows for a protected write of individual fields of the Apply Status.
 * If a file name is set to NULL then that string is cleared.
 *
 * \param[in] state             current state of the Apply operation
 * \param[in] fail_code         return code for sxm_fwu_start if it fails or SXM_E_OK 
 * \param[in] COPFileName       pointer to string with the COP file name or NULL 
 * \param[in] COPFileStatus     status of the COP Apply operation 
 * \param[in] CAPFileName       pointer to string with the CAP file name or NULL 
 * \param[in] CAPFileStatus     status of the CAP Apply operation 
 *
 * \note This function is called when there are changes to the  
 *       update file names. All fields are updated.
 *
 ************************************************************************/
static void sxm_audio_update_smcu_status(SXM_APPLY_STATUS_STATE state,
                                             INT32 fail_code,
                                             char *pCOPFileName, 
                                             SXM_APPLY_STATUS_FILE_STATUS COPFileStatus, 
                                             char *pCAPFileName, 
                                             SXM_APPLY_STATUS_FILE_STATUS CAPFileStatus) {

    sxmSMCUApplyStatus.state = state;
    sxmSMCUApplyStatus.fail_code = fail_code;
    if (pCOPFileName != NULL) {
        strncpy(sxmSMCUApplyStatus.COPFileName, pCOPFileName, SXM_UPDATE_FILENAME_MAX_SIZE);
    }
    else {
        memset(sxmSMCUApplyStatus.COPFileName, 0, SXM_UPDATE_FILENAME_MAX_SIZE);
    }    sxmSMCUApplyStatus.COPFileStatus = COPFileStatus;
    if (pCAPFileName != NULL) {
        strncpy(sxmSMCUApplyStatus.CAPFileName, pCAPFileName, SXM_UPDATE_FILENAME_MAX_SIZE);
    }
    else {
        memset(sxmSMCUApplyStatus.CAPFileName, 0, SXM_UPDATE_FILENAME_MAX_SIZE);
    }
    sxmSMCUApplyStatus.CAPFileStatus = CAPFileStatus;
    return;
}

/*********************************************************************//**
 *
 * This function updates a local copy of the SMCU Apply Status.
 *
 * This allows for a protected write of individual fields of the Apply Status.
 *
 * \param[in] state             current state of the Apply operation
 * \param[in] fail_code         return code for sxm_fwu_start if it fails or SXM_E_OK 
 * \param[in] COPFileStatus     status of the COP Apply operation 
 * \param[in] ModFwuCopErrorCode error code from module if an invalid COP file is detected 
 * \param[in] CAPFileStatus     status of the CAP Apply operation 
 * \param[in] ModFwuCapErrorCode error code from module if an invalid CAP file is detected 
 *
 * \note This function is called when there is no change to any of the 
 *       update file names. It just updates status fields.
 *
 ************************************************************************/
static void sxm_smcu_update_status_only(SXM_APPLY_STATUS_STATE state,
                                         INT32 fail_code,
                                         SXM_APPLY_STATUS_FILE_STATUS COPFileStatus, 
                                         UINT8 ModFwuCopErrorCode,
                                         SXM_APPLY_STATUS_FILE_STATUS CAPFileStatus,
                                         UINT8 ModFwuCapErrorCode) {

    sxmSMCUApplyStatus.state = state;
    sxmSMCUApplyStatus.fail_code = fail_code;
    sxmSMCUApplyStatus.COPFileStatus = COPFileStatus;
    sxmSMCUApplyStatus.ModFwuCopErrorCode = ModFwuCopErrorCode;
    sxmSMCUApplyStatus.CAPFileStatus = CAPFileStatus;
    sxmSMCUApplyStatus.ModFwuCapErrorCode = ModFwuCapErrorCode;
    return;
}

/*********************************************************************//**
 *
 * This function copies files passed to the SMCU service.
 *
 * Any files passed in are copied to a local SXe directory where they can
 * then be used for updating the module. They are copied here to free up
 * the Application without fear of losing the files before updating can
 * occur.
 *
 * \param[in] fromFileName      file to be copied (input file)
 * \param[in] toFileName        internal file to copy the input file to 
 * \param[out] ret              Pointer to return codes for file type being
 *                              opened. If there is a file I/O error then return
 *                              an appropriate error code for the given type.
 *
 * \retval  SXM_E_OK                copy completed 
 * \retval  SXM_E_PIPE              file operation failed
 * \retval  SXM_E_INVAL             file invalid
 *
 ************************************************************************/
static INT32 sxm_smcu_copy_file(const char *fromFileName, const char *toFileName, INT32 *ret) {
    INT32 rc = SXM_E_OK;
    byte *readBuf = NULL;
    SXM_FILE *pToFile = NULL;
    SXM_FILE *pFromFile = NULL;
    size_t bytesRead;

    DATA_LOCK();
    do {
        readBuf = (byte *)sxe_malloc(SXM_ARCH_FILE_SECTOR_SIZE);
        if (readBuf == NULL) {
            *ret = SXM_E_NOMEM;
            rc = SXM_E_INVAL;
            break;
        }
        /* open the new to file and prepare to copy */
        pToFile = sxm_file_open(SMCU_FILE_TYPE, SMCU_SERVICE_NAME, toFileName, "wb");
        if (pToFile == NULL) {
            *ret = SXM_E_PIPE;
            rc = SXM_E_PIPE;
            break;
        }
        pFromFile = sxm_fopen(fromFileName, "rb");
        if (pFromFile == NULL) {
            sxm_fclose(pToFile);
            *ret = SXM_E_NOENT;
            rc = SXM_E_PIPE;
            break;
        }
        /* copy the input file to a temporary internal file */
        while ((bytesRead = sxm_fread(readBuf, 1, SXM_ARCH_FILE_SECTOR_SIZE, pFromFile)) > 0) {
            if (sxm_fwrite(readBuf, bytesRead, 1, pToFile) != 1)
            {
                *ret = SXM_E_PIPE;
                rc = SXM_E_PIPE;
                break;
            }
        }
        sxm_fclose(pToFile);
        sxm_fclose(pFromFile);
    } while (FALSE);

    if (rc == SXM_E_OK) {
        /* file copy was a success */
        *ret = SXM_E_OK;
    }
    /* if to file created but copy failed for some reason then delete the file */
    else if (pToFile != NULL) {
        sxm_file_remove(SMCU_FILE_TYPE, SMCU_SERVICE_NAME, toFileName);
    }
    DATA_UNLOCK();
    sxe_free(readBuf);
    return rc;
}


/*********************************************************************//**
 *
 * This function generates a useful file name to report.
 *
 * A full path file name is passed in. The path portion is stripped to 
 * leave just a file name. The string "app_" is appended to the start
 * of the file name to indicate that this file was provided by the Application
 * and is thus an SMCU operation. The resultant file name is then used 
 * when reporting update status to the Application.
 *
 * \param[in] fromFileName      pointer to the full file path to use
 * \param[in] toFileName        pointer to the memory where the file name is saved
 *
 ************************************************************************/
static void sxm_smcu_get_file_name(const char *fromFileName, char *toFileName) {
    const char *pEditName;
    const char *pCurr;

    pCurr = fromFileName;
    pEditName = fromFileName;
    do {
        if (*pCurr == '/' || *pCurr == '\\') {
            pEditName = pCurr + 1;
        }
        pCurr = pCurr + 1;
    } while (*pCurr != '\0');
    memset(toFileName, '\0', SXM_UPDATE_FILENAME_MAX_SIZE);
    strncpy(toFileName, SXM_SMCU_FILE_APPEND_TEXT, SXM_UPDATE_NAME_APPEND_MAX_SIZE);
    strncat(toFileName, pEditName, SXM_UPDATE_NAME_SIZE - 1);
    return;
}

/*********************************************************************//**
 *
 * This function handles smcu callbacks when audio is not running.
 *
 * \param[in] type             SMCU event type
 * \param[in] param            value used by the callback function called
 *
 ************************************************************************/
static void smcu_no_audio_callback(int type, int param) {
    void (*cb)(int, int);

    /* function called with data mutex locked */
    cb = service->callback;
    DATA_UNLOCK();
    switch (type) {
        case SMCU_EVENT_FW_UPDATE:
        case SMCU_EVENT_FWU_STOPPED:
            /* make sure the application has provided a callback in place of the radio callback as
               that callback is not available (audio not running) */
            if (cb != NULL) {
                cb(SXM_AUDIO_CALLBACK_RADIO, SXM_AUDIO_RADIO_SMCU_FW_UPDATE);
            }
            /* callback and service status is not SXM_E_BUSY then update is done and the service can stop */
            DATA_LOCK();
            if (status.substate != SXM_E_BUSY) {
                sxm_smcu_send_message(NULL, 0, SMCU_APP_MSG_STOP);
            }
            DATA_UNLOCK();
            break;
        case SMCU_EVENT_PROGRESS:
            /* make sure the application has provided a callback in place of the radio callback as
               that callback is not available (audio not running) */
            if (cb != NULL) {
                cb(SXM_AUDIO_CALLBACK_RADIO, SXM_AUDIO_RADIO_SMCU_FW_UPDATE);
            }
            break;
        default:
            /* unknown callback code do nothing */
            break;
    }
    /* since this function is called with mutex locked, it should exit in the same state */
    DATA_LOCK();
    return;
}

/*********************************************************************//**
 *
 * This function allows the audio thread to register a callback with the
 * SMCU service
 *
 *
 * \param[in] callback   audio callback function to register
 *
 * \retval  SXM_E_OK     audio callback is register
 *
 ************************************************************************/
INT32 sxm_smcu_register_audio_callback(void(*callback)(INT32, INT32)) {

    DATA_LOCK();
    audio_callback = callback;
    DATA_UNLOCK();
    return SXM_E_OK;
}

/***********************************************************************************
* This function is used to forward messages to the SMCU update thread
* for processing.
*
* \param[in]    pData      Pointer to message data.
* \param[in]    msgSize    Size of message in bytes.
* \param[in]    msgType    Type of message.
*
* \retval       TRUE       Message was sent to the service->
* \retval       FALSE      Message failed to be sent to the service->
*
***********************************************************************************/
BOOL sxm_smcu_send_message(ptr pData, UINT32 msgSize, UINT32 msgType)
{
    BOOL rc = FALSE;

    /* if service is not running ignore it */
    if (service != NULL) {
        if (sxm_queue_put(&service->smcu_msgQueue, pData, msgType, msgSize, MSG_PRIO_NORMAL) == SXM_E_OK) {
            rc = TRUE;
        }
    }
    return rc;
}

/*********************************************************************//**
 *
 * This function invokes the audio callback to notify audio thread of
 * SMCU events.
 *
 *
 * \param[in] type      the type of callback (radio)
 * \param[in] param     callback parameter (smcu update)
 *
 * \retval  SXM_E_OK     invoking of the callback was successful
 * \retval  SXM_E_FAULT  audio callback pointer is NULL
 * \retval  SXM_E_BUSY   audio service is not running
 *
************************************************************************/
static INT32 sxm_smcu_invoke_audio_callback(INT32 type, INT32 param) {
    INT32 rc;

    /* prevent unwanted callbacks when stopping */
    if (IS_SERVICE_RUNNING_OK()) {
        if (audio_callback != NULL) {
            (*audio_callback)(type, param);
            rc = SXM_E_OK;
        }
        else {
            rc = SXM_E_FAULT;
        }
    }
    else {
        rc = SXM_E_BUSY;
    }
    return rc;
}

/***************************************************************************//**
 *
 * Start the Reset Timer if needed.
 *
 * This function is called when the reset timer needs to be started. It is 
 * needed after a successful update or when the first part of a coupled 
 * update is successful but the second part fails. If the audio service is 
 * not running then this is update does not need the timer.
 *
 * \param[in]            tEvent The reset timer related event to execute.
 *
 ******************************************************************************/
static void sxm_smcu_start_reset_timer(SXM_SMCU_EVENT tEvent) {
    INT32 rc;
    SXMStatus audioStatus;

    rc = sxm_audio_status(&audioStatus);
    if ((rc == SXM_E_OK) && (audioStatus.service == SXM_SERVICE_OK)) {
        sxm_smcu_invoke_audio_callback(tEvent, 0);
    }
    return;
}

/***************************************************************************//**
 *
 * SMCU FW Update callback function
 *
 * This is a callback function that is called when the FWU service is complete.
 * THe FWU uses this function to report whether or not the update was successful.
 * The result can then be forwarded to the Application as needed to inform it
 * of the results.
 *
 * \param[in] type      The reason for the callback. i.e. progress, result, etc.
 * \param[in] param     For progress the percent complete, for result the result code.
 *
 ******************************************************************************/
static void sxm_smcu_fwu_callback(int type, int param)
{
    SMCU_State currState;

    CALLB_API("(type: %d, param: %d)", type, param);
    DATA_LOCK();
    GET_SMCU_STATE(currState);

    switch (type)
    {
    case SXM_CALLBACK_FWU_PROGRESS:
    {
        CALLB_API("Programming is %5.1f%% complete", param / 10.0);
        /* determine which file is in progress and update the progress value */
        switch (currState) {
            case SXM_SMCU_COP_BUSY:
            case SXM_SMCU_COUPLED_1_BUSY:
                sxmSMCUApplyStatus.COPFileComplete = (INT16)param;
                break;
            case SXM_SMCU_CAP_BUSY:
            case SXM_SMCU_COUPLED_2_BUSY:
                sxmSMCUApplyStatus.CAPFileComplete = (INT16)param;
                break;
            /* if not in an applying state then do nothing */
            default:
                DEBUG_API("Progress Update in non-updating condition");
                break;
        }
        /* provide progress updates for standalone mode, application may want a progress bar in this case */
        if ((service != NULL) && (service->bIsStandalone == TRUE)) {
            sxm_smcu_invoke_audio_callback(SMCU_EVENT_PROGRESS, 0);
        }
    }
    break;

    case SXM_CALLBACK_FWU_RESULT:
    {
        /* Update completed successfully */
        if (param == SXM_E_OK)
        {
            CALLB_API("Programming is successful");
            switch (currState) {
                /* COP update complete success, start reset timer */
            case SXM_SMCU_COP_BUSY:
                PUT_SMCU_STATE(SXM_SMCU_DONE);
                sxm_smcu_update_status_only(SXM_USTATE_DONE,
                                                SXM_E_OK,
                                                SXM_FILESTATE_SUCCESS, 
                                                SXM_APPLY_PKT_ERR_DEFAULT,
                                                SXM_FILESTATE_NOT_ATTEMPTED,
                                                SXM_APPLY_PKT_ERR_DEFAULT);
                NOTIFY_SMCU_COMPLETE(TRUE);
                break;
                /* CAP update complete success, start reset timer */
            case SXM_SMCU_CAP_BUSY:
                PUT_SMCU_STATE(SXM_SMCU_DONE);
                sxm_smcu_update_status_only(SXM_USTATE_DONE, 
                                                SXM_E_OK,
                                                SXM_FILESTATE_NOT_ATTEMPTED, 
                                                SXM_APPLY_PKT_ERR_DEFAULT,
                                                SXM_FILESTATE_SUCCESS,
                                                SXM_APPLY_PKT_ERR_DEFAULT);
                NOTIFY_SMCU_COMPLETE_WITH_CAP_CHECK();
                break;
                /* coupled update file 1 success */
            case SXM_SMCU_COUPLED_1_BUSY:
                PUT_SMCU_STATE(SXM_SMCU_COUPLED_2_BUSY);
                sxm_smcu_update_status_only(SXM_USTATE_APPLYING, 
                                                SXM_E_OK,
                                                SXM_FILESTATE_SUCCESS, 
                                                SXM_APPLY_PKT_ERR_DEFAULT,
                                                SXM_FILESTATE_NOT_ATTEMPTED,
                                                SXM_APPLY_PKT_ERR_DEFAULT);
                break;
                /* coupled update file 2 success, start reset timer */
            case SXM_SMCU_COUPLED_2_BUSY:
                PUT_SMCU_STATE(SXM_SMCU_DONE);
                sxm_smcu_update_status_only(SXM_USTATE_DONE, 
                                                SXM_E_OK,
                                                SXM_FILESTATE_SUCCESS, 
                                                SXM_APPLY_PKT_ERR_DEFAULT,
                                                SXM_FILESTATE_SUCCESS,
                                                SXM_APPLY_PKT_ERR_DEFAULT);
                NOTIFY_SMCU_COMPLETE_WITH_CAP_CHECK();
                break;

            default:
                CALLB_API("SMCU: Programming in Invalid state");
                break;
            }
        }
        /* Update did not complete successfully */
        else {
            SXM_APPLY_STATUS_FILE_STATUS fileStatus;
            SXMModuleFwuPacketErrorResponse pktError;
            UINT8 modError = SXM_APPLY_PKT_ERR_DEFAULT;
            INT32 rc;

            /* a file passed in for update was invalid */
            if (param == SXM_E_INVAL) {
                CALLB_API("File invalid");
                fileStatus = SXM_FILESTATE_INVALID;
                rc = sxm_sxi8_fwu_packet_error_response_extract(&pktError);
                if (rc == SXM_E_OK) {
                    modError = pktError.errorCode;
                }
            }
            /* FWU had an internal file operation error */
            else if (param == SXM_E_PIPE) {
                PUT_SMCU_STATE(SXM_SMCU_IDLE);
                sxm_audio_update_smcu_status(SXM_SMCU_IDLE, 
                                             SXM_E_OK,
                                             NULL, 
                                             SXM_FILESTATE_NOT_ATTEMPTED, 
                                             NULL, 
                                             SXM_FILESTATE_NOT_ATTEMPTED);
                NOTIFY_SMCU_COMPLETE(FALSE);
                break;
            }
            /* update failed */
            else {
                CALLB_API("Programming failed");
                fileStatus = SXM_FILESTATE_FAIL;
            }
            switch (currState) {
                /* COP update failed */
            case SXM_SMCU_COP_BUSY:
                PUT_SMCU_STATE(SXM_SMCU_DONE);
                sxm_smcu_update_status_only(SXM_USTATE_DONE,
                                            SXM_E_OK,
                                            fileStatus,
                                            modError,
                                            SXM_FILESTATE_NOT_ATTEMPTED,
                                            SXM_APPLY_PKT_ERR_DEFAULT);
                NOTIFY_SMCU_COMPLETE(FALSE);
                break;

                /* CAP update failed */
            case SXM_SMCU_CAP_BUSY:
                PUT_SMCU_STATE(SXM_SMCU_DONE);
                sxm_smcu_update_status_only(SXM_USTATE_DONE,
                                            SXM_E_OK,
                                            SXM_FILESTATE_NOT_ATTEMPTED,
                                            SXM_APPLY_PKT_ERR_DEFAULT,
                                            fileStatus,
                                            modError);
                NOTIFY_SMCU_COMPLETE(FALSE);
                break;

                /* coupled update file 1 failed */
            case SXM_SMCU_COUPLED_1_BUSY:
                PUT_SMCU_STATE(SXM_SMCU_DONE);
                sxm_smcu_update_status_only(SXM_USTATE_DONE,
                                            SXM_E_OK,
                                            fileStatus,
                                            modError,
                                            SXM_FILESTATE_NOT_ATTEMPTED,
                                            SXM_APPLY_PKT_ERR_DEFAULT);
                NOTIFY_SMCU_COMPLETE(FALSE);
                break;

                /* coupled update file 2 failed, start reset timer */
            case SXM_SMCU_COUPLED_2_BUSY:
                PUT_SMCU_STATE(SXM_SMCU_DONE);
                sxm_smcu_update_status_only(SXM_USTATE_DONE,
                                            SXM_E_OK,
                                            SXM_FILESTATE_SUCCESS,
                                            SXM_APPLY_PKT_ERR_DEFAULT,
                                            fileStatus,
                                            modError);
                NOTIFY_SMCU_COMPLETE(TRUE);
                break;

            default:
                CALLB_API("SMCU: Programming in Invalid state");
                break;
            }
        }
    }
    break;

    default:
    {
        CALLB_API("FWU callback: %d, %d", type, param);
    }
    break;

    }
    DATA_UNLOCK();
    return;
}

/***************************************************************************//**
 *
 * SMCU thread function - deliver update messages.
 *
 * \param[in] pData unused partameter
 *
 *****************************************************************************/
static void sxm_smcu_thread(void *pData)
{
    int rc = SXM_E_OK;
    SXMQueueMsg msg;
    SXMStatus fwuStatus;
    SMCU_State currState;

    UNUSED_VAR(pData);

    do
    {
        /* get next message */
        rc = sxm_queue_get(&service->smcu_msgQueue, &msg, SXM_QUEUE_INFINITE_TIMEOUT);
        if (SXM_E_OK != rc)
        {
            ERROR_PKT("Failed to get message from the SMCU queue: %d", rc);
            rc = SXM_E_ERROR;
            break;
        }

        DATA_LOCK();
        /* Process message */
        switch (msg.msgType)
        {
        case SMCU_APP_MSG_UPDATE:
            /* Start */
            DEBUG_PKT("Received SMCU_APP_MSG_UPDATE");

            rc = sxm_fwu_start(sxm_smcu_fwu_callback,
                               (INT32)service->debug_level,
                               service->smcu_UpdFilePath);
            /* update has started */
            if (rc == SXM_E_OK) {
                status.substate = SXM_E_BUSY;
                DEBUG_PKT("SMCU_APP_MSG_UPDATE FWU Started");
                sxm_audio_update_smcu_status(SXM_USTATE_APPLYING, 
                                                SXM_E_OK,
                                                service->COPFileNameSave, 
                                                SXM_FILESTATE_NOT_ATTEMPTED, 
                                                service->CAPFileNameSave, 
                                                SXM_FILESTATE_NOT_ATTEMPTED);
                /* notify the application when programming has tried to start */
                sxm_smcu_invoke_audio_callback(SMCU_EVENT_FW_UPDATE, 0);
                /* set state to BUSY (READY state + 1) */
                SXM_SMCU_NEXT_STATE();
            }
            /* update cannot run at this time */
            else {
                DEBUG_PKT("SMCU_APP_MSG_UPDATE FWU Failed to Start rc = %d", rc);
                /* if FWU is busy we will wait, otherwise done */
                if (rc != SXM_E_BUSY) {
                    DATA_UNLOCK();
                    sxm_smcu_update_status_only(SXM_USTATE_IDLE, 
                                                    rc,
                                                    SXM_FILESTATE_NOT_ATTEMPTED, 
                                                    SXM_APPLY_PKT_ERR_DEFAULT,
                                                    SXM_FILESTATE_NOT_ATTEMPTED,
                                                    SXM_APPLY_PKT_ERR_DEFAULT);
                    PUT_SMCU_STATE(SXM_SMCU_IDLE);
                    DATA_LOCK();
                    /* notify the application programming is stopped */
                    sxm_smcu_invoke_audio_callback(SMCU_EVENT_FW_UPDATE, 0);
                    /* clean up and stop service */
                    sxm_smcu_send_message(NULL, 0, SMCU_APP_MSG_ABORT);
                }
                else {
                    DATA_UNLOCK();
                    sxm_smcu_update_status_only(SXM_USTATE_WAITING, 
                                                    SXM_E_OK,
                                                    SXM_FILESTATE_NOT_ATTEMPTED, 
                                                    SXM_APPLY_PKT_ERR_DEFAULT,
                                                    SXM_FILESTATE_NOT_ATTEMPTED,
                                                    SXM_APPLY_PKT_ERR_DEFAULT);
                    /* notify the application when programming has tried to start */
                    DATA_LOCK();
                    sxm_smcu_invoke_audio_callback(SMCU_EVENT_FW_UPDATE, 0);
                }
            }
            break;

        case SMCU_APP_MSG_FWU_FREE:
            /* check Apply Status before proceeding, if already updated then do not apply */
            rc = sxm_fwu_status(&fwuStatus);
            if (rc == SXM_E_OK) {
                /* if something already updated then do not run again */
                if (IS_UPDATE_DONE()) {
                    /* change state to indicate this attempt was preempted and notify the application */
                    DATA_UNLOCK();
                    sxm_smcu_update_status_only(SXM_USTATE_PREEMPTED, 
                                                    SXM_E_OK,
                                                    SXM_FILESTATE_NOT_ATTEMPTED, 
                                                    SXM_APPLY_PKT_ERR_DEFAULT,
                                                    SXM_FILESTATE_NOT_ATTEMPTED,
                                                    SXM_APPLY_PKT_ERR_DEFAULT);
                    DATA_LOCK();
                    sxm_smcu_invoke_audio_callback(SMCU_EVENT_FW_UPDATE, 0);
                    PUT_SMCU_STATE(SXM_SMCU_IDLE);
                    /* clean up and stop service */
                    SMCU_STOP_UPDATE();
                    break;
                }
            }

            /* if waiting to start update then start it now */
            GET_SMCU_STATE(currState);
            if ((currState == SXM_SMCU_COP_READY) || 
                (currState == SXM_SMCU_CAP_READY) || 
                (currState == SXM_SMCU_COUPLED_1_READY)) {
                rc = sxm_fwu_start(sxm_smcu_fwu_callback,
                                   (INT32)service->debug_level,
                                   service->smcu_UpdFilePath);
                if (rc == SXM_E_OK) {
                    DEBUG_PKT("SMCU_APP_MSG_UPDATE FWU Started");
                    sxm_audio_update_smcu_status(SXM_USTATE_APPLYING, 
                                                    SXM_E_OK,
                                                    service->COPFileNameSave, 
                                                    SXM_FILESTATE_NOT_ATTEMPTED, 
                                                    service->CAPFileNameSave, 
                                                    SXM_FILESTATE_NOT_ATTEMPTED);
                    /* notify the application when programming has tried to start */
                    sxm_smcu_invoke_audio_callback(SMCU_EVENT_FW_UPDATE, 0);
                    /* set state to BUSY (READY state + 1) */
                    SXM_SMCU_NEXT_STATE();
                }
                else {
                    DEBUG_PKT("SMCU_APP_MSG_UPDATE FWU Failed to Start rc = %d", rc);
                    DATA_UNLOCK();
                    sxm_smcu_update_status_only(SXM_USTATE_IDLE, 
                                                    SXM_E_OK,
                                                    SXM_FILESTATE_NOT_ATTEMPTED, 
                                                    SXM_APPLY_PKT_ERR_DEFAULT,
                                                    SXM_FILESTATE_NOT_ATTEMPTED,
                                                    SXM_APPLY_PKT_ERR_DEFAULT);
                    DATA_LOCK();
                    PUT_SMCU_STATE(SXM_SMCU_IDLE);
                    /* notify the application when programming has tried to start */
                    sxm_smcu_invoke_audio_callback(SMCU_EVENT_FW_UPDATE, 0);
                    /* clean up and stop service */
                    sxm_smcu_send_message(NULL, 0, SMCU_APP_MSG_STOP);
                }
            }
            break;

        case SMCU_FWU_MSG_STOP:
            DATA_UNLOCK();
            sxm_fwu_stop();
            DATA_LOCK();
            sxm_smcu_invoke_audio_callback(SMCU_EVENT_FWU_STOPPED, 0);
            break;

        case SMCU_APP_MSG_STOP:
            break;

        case SMCU_APP_MSG_ABORT:
            DATA_UNLOCK();
            sxm_smcu_cleanup();
            DATA_LOCK();
            break;

        default:
            ERROR_PKT("Unexpected message type: %d", msg.msgType);
            rc = SXM_E_ERROR;
        }
        DATA_UNLOCK();

        /* Free message memory */
        sxm_queue_msg_release(&msg);
    } while ((msg.msgType != SMCU_APP_MSG_STOP) && (msg.msgType != SMCU_APP_MSG_ABORT));
    return;
}

/*****************************************************************************//**
 * This function starts an update if the service had been waiting.
 *
 * If FWU is busy (in use by CUDS) when an SMCU update is started then the service 
 * will wait. When the other service is complete and FWU is available then the 
 * other service will notify SMCU by calling this function. If the SMCU service
 * is running then it has been waiting for FWU. If so then send a message to the 
 * SMCU thread notifying it that it may proceed with the update.
 *
 ********************************************************************************/
SXESDK_INTERNAL_API void sxm_smcu_continue_update(void) {

    /* if service running then we should proceed with update */
    DATA_LOCK();
    if (IS_SERVICE_RUNNING_OK()) {
        sxm_smcu_send_message(NULL, 0, SMCU_APP_MSG_FWU_FREE);
    }
    DATA_UNLOCK();
    return;
}

/*****************************************************************************//**
 * This function creates a semaphore used to restart audio if needed in Standalone mode.
 *
 * If SMCU is running in Standalone mode and the audio service tries to start then
 * this semaphore will be used to signal when it is okay for the SMCU service to
 * initialize.
 *
 ********************************************************************************/
static INT32 sxm_smcu_create_restart_sem(void) {
    INT32 rc = SXM_E_OK;
    SXMPALResultCode prc;

    pSemSMCURestart = (SXMSem_t *)sxe_malloc(sizeof(SXMSem_t));
    if (pSemSMCURestart != NULL) {
        prc = sxm_sem_init(pSemSMCURestart, 0);
        if (SXM_EPAL_OK != prc) {
            sxe_free(pSemSMCURestart);
            rc = SXM_E_ERROR;
        }
    }
    else {
        rc = SXM_E_FAULT;
    }

    return rc;
}

/*****************************************************************************//**
 * This function destroys a semaphore used to restart audio if needed in Standalone mode.
 *
 ********************************************************************************/
static void sxm_smcu_destroy_restart_sem(void) {
    sxm_sem_destroy(pSemSMCURestart);
    sxe_free(pSemSMCURestart);
    pSemSMCURestart = NULL;
}

/*****************************************************************************//**
 * This function posts a semaphore used to restart audio if needed in Standalone mode.
 *
 * If an Audio Start command is sent during an SMCU Standalone update then the update
 * must be canceled. This semaphore is posted when the FWU and SMCU threads are stopped.
 * This prevents the Start from continuing until those threads are stopped. Each 
 * thread will call this function when done stopping.
 *
 ********************************************************************************/
SXESDK_INTERNAL_API void sxm_smcu_post_audio_init_sem(void) {
    if (pSemSMCURestart != NULL) {
        sxm_sem_post(pSemSMCURestart);
    }
}

/*****************************************************************************//**
 * This function stops a Standalone update when restarting audio.
 *
 * This function is called when the Audio service starts in the middle of a 
 * Standalone update. It will attempt to stop the SMCU service thread
 * so the Audio service can start normally.
 *
 * \retval      SXM_E_OK        Update canceled successfully
 * \retval      SXM_E_STATE     Update not canceled 
 * 
 ********************************************************************************/
SXESDK_INTERNAL_API INT32 sxm_smcu_cancel(void) {
    INT32 rcSem = SXM_E_OK;
    SXMPALResultCode prc;
    INT32 rc;

    do {
        /* first create a semaphore to be used to insure an orderly stop of the update */
        rcSem = sxm_smcu_create_restart_sem();
        if (SXM_E_OK != rcSem) {
            rc = SXM_E_STATE;
            break;
        }

        /* stop the SMCU */
        rc = sxm_smcu_stop();
        /* if stop does not work then an error must be returned */
        if ((rc != SXM_E_OK) && (rc != SXM_E_STATE)) {
            ERROR_API("Failed to stop FWU (rc=%d)", rc);
            rc = SXM_E_STATE;
            break;
        }
        /* wait for the semaphore to confirm FWU stopped */
        prc = sxm_sem_timedwait(pSemSMCURestart, SXM_SMCU_SEM_WAIT_TIME);
        if (SXM_EPAL_OK != prc) {
            rc = SXM_E_STATE;
            break;
        }
    } while (FALSE);
 
    /* when done the semaphore is no longer needed */
    if (SXM_E_OK == rcSem) {
        sxm_smcu_destroy_restart_sem();
    }
    return rc;
}

/*****************************************************************************//**
 * This function initializes SMCU variables after Module reset.
 *
 * This function needs to run one time after initial power up and before the 
 * service runs the first time to make sure the service will start in a known
 * state the first time it is run.
 *
 * \retval      SXM_E_OK        Data initialized successfully
 * \retval      SXM_E_STATE     Could not stop an already running service
 * 
 ********************************************************************************/
SXESDK_INTERNAL_API INT32 sxm_smcu_init(void) {
    SXMStatus smcuStatus;
    INT32 rc = SXM_E_OK;

    /* if SMCU already running (ex: started in Standalone mode then audio start command issued)
       then stop it here */
    rc = sxm_smcu_status(&smcuStatus);
    /* if we cannot read status then assume SMCU not running and initialize variables and done */
    if (rc != SXM_E_OK) {
        ERROR_API("Failed to extract SMCU status (rc=%d)", rc);
    }
    else {
        /* SMCU running, stop the update process */
        if (smcuStatus.service == SXM_SERVICE_OK) {
            rc = sxm_smcu_cancel();
        }
    }
    sxmSMCUApplyStatus.state = SXM_USTATE_IDLE;
    sxmSMCUApplyStatus.fail_code = SXM_E_OK;
    memset(sxmSMCUApplyStatus.CAPFileName, 0, SXM_UPDATE_FILENAME_MAX_SIZE);
    memset(sxmSMCUApplyStatus.COPFileName, 0, SXM_UPDATE_FILENAME_MAX_SIZE);
    sxmSMCUApplyStatus.CAPFileComplete = 0;
    sxmSMCUApplyStatus.COPFileComplete = 0;
    sxmSMCUApplyStatus.CAPFileStatus = SXM_FILESTATE_NOT_ATTEMPTED;
    sxmSMCUApplyStatus.COPFileStatus = SXM_FILESTATE_NOT_ATTEMPTED;
    sxmSMCUApplyStatus.ModFwuCapErrorCode = SXM_APPLY_PKT_ERR_DEFAULT;
    sxmSMCUApplyStatus.ModFwuCopErrorCode = SXM_APPLY_PKT_ERR_DEFAULT;
    return rc;
}

/*****************************************************************************//**
 * This function starts the SXM Code Update (SMCU) service.
 *
 * First it checks to see if the service has already started. If not, it then
 * initializes information about the SMCU service, then starts the SXM SMCU
 * protocol decoder and low level functions. When successful, SMCU data collection
 * will start.
 *
 * \param[in] callback    A callback function defined by the application to be
 *                        called when the service needs to report some information
 *                        after a successful start.
 * \param[in] debugLevel  Set the service debug level. This should be set to 0
 *                        for release code.
 *
 * \retval SXM_E_OK       Start completed successfully.
 * \retval SXM_E_STATE    Service is already running.
 * \retval SXM_E_FAULT    NULL callback argument
 * \retval SXM_E_NOMEM    Memory could not be allocated for the service->
 * \retval SXM_E_PIPE     Failed due to Low Level Interface Pipe error.
 * \retval SXM_E_THREAD   Failed due to error starting the update thread.
 *
 ********************************************************************************/
INT32 sxm_smcu_start(void(*callback)(INT32, INT32), UINT32 debugLevel)
{
    INT32 rc = SXM_E_OK;

    ENTER_START_API(debugLevel,
        "callback: %p, debugLevel: %d",
        callback, debugLevel);

    /* if service already running do not start again */
    DATA_LOCK();
    if (!IS_SERVICE_STOPPED()) {
        rc = SXM_E_STATE;
    }
    else {
        do
        {
            /* create service pointer */
            service = (SmcuService *)sxe_calloc(1, sizeof(SmcuService));
            if (service == NULL)
            {
                ERROR_API("SMCU service pointer failed to allocate memory");
                rc = SXM_E_NOMEM;
                break;
            }
            /* inherit debug level from calling service (audio) */
            service->debug_level = debugLevel;

            /* if audio service not running then assume this is standalone update mode */
            if (sxm_is_audio_running() != SXM_E_OK) {
                service->bIsStandalone = TRUE;
                /* must have a non-NULL callback argument, application must provide a callback to use */
                if (callback == NULL)
                {
                    ERROR_API("NULL callback");
                    rc = SXM_E_FAULT;
                    break;
                }
                service->callback = callback;
            }
            /* audio service is running */
            else {
                service->bIsStandalone = FALSE;
            }

            /* initialize the state to indicate service is waiting for something to happen */
            PUT_SMCU_STATE(SXM_SMCU_IDLE);
            /* Create thread message queue mutex */
            if (SXM_EPAL_OK != sxm_mutex_init(&service->smcu_queueMutex, SXM_MUTEX_TYPE_REGULAR))
            {
                ERROR_API("Failed to init the SMCU thread message queue mutex");
                rc = SXM_E_ERROR;
                break;
            }
            /* Create thread message queue */
            rc = sxm_queue_create(&service->smcu_msgQueue,
                SMCU_MSG_QUEUE_SIZE,
                &service->smcu_queueMutex,
                SXM_QUEUE_RESERVE_LEGACY,
                SMCU_QUEUE_NAME,
                &service->debug_level);
            if (SXM_E_OK != rc)
            {
                ERROR_API("Failed to create the SMCU thread message queue");
                sxm_mutex_destroy(&service->smcu_queueMutex);
                break;
            }

            /* Create the thread */
            rc = sxm_thread_create(&service->smcu_threadId, &gThreadAttrs,
                &sxm_smcu_thread, NULL);
            if (SXM_EPAL_OK != rc)
            {
                ERROR_API("Failed to create SMCU thread");
                sxm_queue_destroy(&service->smcu_msgQueue);
                sxm_mutex_destroy(&service->smcu_queueMutex);
                rc = SXM_E_THREAD;
                break;
            }
            smcuThreadID = service->smcu_threadId;

            memset(service->CAPFileNameSave, 0, SXM_UPDATE_FILENAME_MAX_SIZE);
            memset(service->COPFileNameSave, 0, SXM_UPDATE_FILENAME_MAX_SIZE);
            memset(service->smcu_UpdFilePath, 0, SXM_SMCU_UPDATE_PATH_SIZE);

            /* Update status */
            status.service = SXM_SERVICE_OK;
            PUT_SMCU_STATE(SXM_SMCU_IDLE);
            rc = SXM_E_OK;

        } while (FALSE);

        /* handle startup error */
        if (rc != SXM_E_OK)
        {
            /* service status */
            status.service = SXM_SERVICE_STOPPED;
            status.substate = SXM_SUBS_UNKNOWN;
            sxe_free(service);
        }
    }
    DATA_UNLOCK();
    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));

    return rc;
}

/*****************************************************************************//**
 * This function passes the current state and subscription status of the service
 * to the OEM developer.
 *
 * First validate the provided pointer. If it is good then populate it with the
 * current status information. Possible values are shown in sxm_common.h.
 *
 * \param[out] ret       SXMStatus pointer provided by the developer. This structure
 *                       is filled with the service system level and substate level states.
 *
 * \retval SXM_E_OK      Operation completed successfully.
 * \retval SXM_E_FAULT   Null argument.
 *
 ********************************************************************************/
INT32 sxm_smcu_status(SXMStatus *ret)
{
    INT32 rc;

    if (ret != NULL)
    {
        /* return the current status */
        DATA_LOCK();
        *ret = status;
        DATA_UNLOCK();
        rc = SXM_E_OK;
    }
    else
    {
        rc = SXM_E_FAULT;
    }

    return rc;
}

/***********************************************************************//**
 *
 * \brief Stops SMCU service
 *
 * \retval SXM_E_OK      service stopped successfully
 * \retval SXM_E_STATE   service is already stopped
 * \retval SXM_E_BUSY    service cannot be stopped from its own thread
 *
 ***********************************************************************/
INT32 sxm_smcu_stop(void) {
    INT32 rc = SXM_E_OK;
    SXMStatus currStatus;

    do {
        /* if service not running then done */
        rc = sxm_smcu_status(&currStatus);
        if (rc != SXM_E_OK) {
            break;
        }
        if (currStatus.service == SXM_SERVICE_STOPPED) {
            rc = SXM_E_STATE;
            break;
        }
        /* Prevent the thread from stopping and killing itself */
        DATA_LOCK();
        if (SXM_EPAL_OK == sxm_thread_isme(service->smcu_threadId)) {
            DATA_UNLOCK();
            ERROR_API("API call from the service thread");
            rc = SXM_E_BUSY;
            break;
        }
        DATA_UNLOCK();
        sxm_smcu_cleanup();
    } while (FALSE);
    return rc;
}

/***********************************************************************//**
 *
 * \brief Receive files from Application and start Update process.
 *
 * \param[in] pCOPFile  pointer to a COP file to update.
 * \param[in] pCAPFile  pointer to a CAP file to update or NULL.
 *
 * \retval SXM_E_OK                 file(s) received successfully
 * \retval SXM_E_STATE              Update already done, cannot do another
 * \retval SXM_E_PIPE               file operation failed
 * \retval SXM_E_ERROR              failed, a CAP file must be included
 *
 ************************************************************************/
SXESDK_INTERNAL_API INT32 sxm_smcu_write_file(const char *pCOPFile, const char *pCAPFile, SXM_AUDIO_UPDATE_VALID *ret) {
    INT32 rc = SXM_E_OK;
    char *fileName = NULL;
    SXMStatus fwuStatus;
    BOOL bStopService = FALSE;
    BOOL bIsCOPGood = FALSE;
    BOOL bIsCAPGood = FALSE;

    do {
        rc = sxm_fwu_status(&fwuStatus);
        if (rc == SXM_E_OK) {
            /* if something has already been updated then do not do another update */
            DATA_LOCK();
            if (IS_UPDATE_DONE()) {
                rc = SXM_E_STATE;
                bStopService = TRUE;
                /* if update already happened then change state to Preempted */
                sxm_smcu_update_status_only(SXM_USTATE_PREEMPTED, 
                                                SXM_E_OK,
                                                SXM_FILESTATE_NOT_ATTEMPTED,
                                                SXM_APPLY_PKT_ERR_DEFAULT,
                                                SXM_FILESTATE_NOT_ATTEMPTED,
                                                SXM_APPLY_PKT_ERR_DEFAULT);
                DATA_UNLOCK();
                break;
            }
            DATA_UNLOCK();
        }
        /* if the current loaded CAP is bad and there is no CAP included here then return an error and exit */
        if (pCAPFile == NULL) {
            UINT32 OldCAPStatus;
            INT32 result;
            result = sxm_audio_get_capfwop(&OldCAPStatus);
            if ((result == SXM_E_OK) && (OldCAPStatus == SXM_CAPFW_INOPERABLE)) {
                rc = SXM_E_ERROR;
                break;
            }
        }

        /* one or both validated, proceed to copy the image(s) for use in the FWU service */
        if (pCOPFile != NULL) {
            /* if a COP file was passed in then make a temp file to hold it, this will free up the
               host while SMCU decides what to do */
            rc = sxm_smcu_copy_file(pCOPFile, SXM_SMCU_COP_FILE, &ret->COPResult);
            if (rc != SXM_E_OK) {
                bStopService = TRUE;
                break;
            }
            bIsCOPGood = TRUE;
        }

        if (pCAPFile != NULL) {
            /* if a CAP file was passed in then make a temp file to hold it, this will free up the
               host while SMCU decides what to do */
            rc = sxm_smcu_copy_file(pCAPFile, SXM_SMCU_CAP_FILE, &ret->CAPResult);
            if (rc != SXM_E_OK) {
                bStopService = TRUE;
                break;
            }
            bIsCAPGood = TRUE;
        }
        /* build string to pass to FWU service, either COP file, CAP File or Coupled (both files) */
        if ((bIsCOPGood == TRUE) && (bIsCAPGood == FALSE)) {
            SMCU_MAKE_PTR(fileName);
            sxm_file_make_path(SMCU_FILE_TYPE, 
                                SMCU_SERVICE_NAME, 
                                SXM_SMCU_COP_FILE, 
                                fileName, 
                                SXE_FILE_PATH_MAX_SIZE);
            DATA_LOCK();
            sxm_smcu_get_file_name(pCOPFile, service->COPFileNameSave);
            memcpy(service->smcu_UpdFilePath, fileName, SXE_FILE_PATH_MAX_SIZE);
            PUT_SMCU_STATE(SXM_SMCU_COP_READY);
            DATA_UNLOCK();
            sxe_free(fileName);
        }
        else if ((bIsCOPGood == FALSE) && (bIsCAPGood == TRUE)) {
            SMCU_MAKE_PTR(fileName);
            sxm_file_make_path(SMCU_FILE_TYPE, 
                                SMCU_SERVICE_NAME, 
                                SXM_SMCU_CAP_FILE, 
                                fileName, 
                                SXE_FILE_PATH_MAX_SIZE);
            DATA_LOCK();
            sxm_smcu_get_file_name(pCAPFile, service->CAPFileNameSave);
            memcpy(service->smcu_UpdFilePath, fileName, SXE_FILE_PATH_MAX_SIZE);
            PUT_SMCU_STATE(SXM_SMCU_CAP_READY);
            DATA_UNLOCK();
            sxe_free(fileName);
        }
        else if ((bIsCOPGood == TRUE) && (bIsCAPGood == TRUE)){
            SMCU_MAKE_PTR(fileName);
            sxm_file_make_path(SMCU_FILE_TYPE, SMCU_SERVICE_NAME, 
                                SXM_SMCU_COP_FILE, 
                                fileName, 
                                SXE_FILE_PATH_MAX_SIZE);
            DATA_LOCK();
            strcpy(service->smcu_UpdFilePath, fileName);
            strncat(service->smcu_UpdFilePath, SXM_FWU_FILE_DELIMITER, SXM_FWU_FILE_DELIMITER_SIZE);
            sxm_file_make_path(SMCU_FILE_TYPE, 
                                SMCU_SERVICE_NAME, 
                                SXM_SMCU_CAP_FILE, 
                                fileName, 
                                SXE_FILE_PATH_MAX_SIZE);
            strncat(service->smcu_UpdFilePath, fileName, SXE_FILE_PATH_MAX_SIZE);
            /* both files good, this is a coupled update */
            PUT_SMCU_STATE(SXM_SMCU_COUPLED_1_READY);
            sxm_smcu_get_file_name(pCOPFile, service->COPFileNameSave);
            sxm_smcu_get_file_name(pCAPFile, service->CAPFileNameSave);
            DATA_UNLOCK();
            sxe_free(fileName);
        }

        /* if file(s) copied successfully then we can begin Update, send file name to thread to start the process */
        DATA_LOCK();
        sxm_smcu_send_message(NULL, 0, SMCU_APP_MSG_UPDATE);
        DATA_UNLOCK();
    } while (FALSE);

    /* if update failed to start then notify the service to stop */
    if (bStopService == TRUE) {
        SMCU_STOP_UPDATE();
    }
    return rc;
}

/*****************************************************************************//**
 * This function passes the current status of the SMCU update service.
 *
 * The current state of the service is read and this is translated into a status value
 * known to the application. In some cases file names of successful updates will also
 * be provided.
 *
 * \param[out] ret       Pointer to memory provided by the developer. This structure
 *                       is filled with the Apply Status data.
 *
 * \retval SXM_E_OK      Operation completed successfully.
 *
 ********************************************************************************/
INT32 sxm_smcu_extract_apply_status(APPLY_STATUS_TYPE *ret) {
    INT32 rc = SXM_E_OK;

    /* protect data while service is running, nothing else will write data when service not running */
    DATA_LOCK();
    /* always have a state to report */
    ret->state = sxmSMCUApplyStatus.state;
    ret->fail_code = sxmSMCUApplyStatus.fail_code;
    ret->CAPFileComplete = sxmSMCUApplyStatus.CAPFileComplete;
    ret->COPFileComplete = sxmSMCUApplyStatus.COPFileComplete;
    ret->CAPFileStatus = sxmSMCUApplyStatus.CAPFileStatus;
    ret->COPFileStatus = sxmSMCUApplyStatus.COPFileStatus;
    ret->ModFwuCapErrorCode = sxmSMCUApplyStatus.ModFwuCapErrorCode;
    ret->ModFwuCopErrorCode = sxmSMCUApplyStatus.ModFwuCopErrorCode;
    strncpy(ret->CAPFileName, sxmSMCUApplyStatus.CAPFileName, SXM_UPDATE_FILENAME_MAX_SIZE);
    strncpy(ret->COPFileName, sxmSMCUApplyStatus.COPFileName, SXM_UPDATE_FILENAME_MAX_SIZE);
    DATA_UNLOCK();

    return rc;
}

/***********************************************************************//**
 *
 * \brief Sets debugging level
 *
 * \param[in] debugLevel  debug level to set
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  service is not running
 *
 ************************************************************************/
INT32 sxm_smcu_set_debug(UINT32 debugLevel)
{
    INT32 rc;

    /* serialize the service APIs */
    LOCK(apimutex);

    /* the service must be running */
    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    else
    {
        /* set the debug level */
        DATA_LOCK();
        service->debug_level = debugLevel;
        DATA_UNLOCK();
        DEBUG_API("debugLevel=%d", debugLevel);
        rc = SXM_E_OK;
    }

    UNLOCK(apimutex);
    return rc;
}

/***********************************************************************//**
 *
 * \brief Gets debugging level
 *
 * \param[out] pDebugLevel  current debug level
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  service is not running
 * \retval SXM_E_FAULT  pointer to debug level is NULL
 *
 ************************************************************************/
INT32 sxm_smcu_get_debug(UINT32 *pDebugLevel)
{
    INT32 rc;

    /* serialize the service APIs */
    LOCK(apimutex);
    ENTER_API("(pDebugLevel: %p)", pDebugLevel);

    /* service must be running */
    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    /* check for NULL pointer */
    else if (NULL == pDebugLevel)
    {
        rc = SXM_E_FAULT;
    }
    /* fetch the current debug level */
    else
    {
        DATA_LOCK();
        *pDebugLevel = service->debug_level;
        DATA_UNLOCK();
        DEBUG_API("debugLevel: %d", *pDebugLevel);
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}
#endif /* SXM_USE_SMCU8 */
