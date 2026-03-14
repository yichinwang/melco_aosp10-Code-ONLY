/************************************************************************
*                                                                      *
*            SXM_CUDS8_UPDATE.C                                        *
*            ===============                                           *
*                                                                      *
*  Copyright 2014 Sirius XM Radio, Inc.                                *
*  All Rights Reserved.                                                *
*  Licensed Materials - Property of Sirius XM Radio, Inc.              *
*                                                                      *
*  Download the firmware update file to the module                     *
*                                                                      *
************************************************************************//** 
* \file sxm_cuds8_update.c
* \author SXM
* \date 04/17/2019
*
* Implementation of CUDS file update.
*
************************************************************************/
#include "sxm_build.h"

#define DEBUG_TAG "cuds"

#include "sxm_cuds8_internal.h"
#include <fcads8/sxm_fcads8_internal.h>
#include <fwu8/sxm_fwu8_internal.h>
#include "sxm_audio8.h"
#include <util/sxm_audio_util_internal.h>

/* Special debug macros */
#define SXM_CUDS_LOG_RFD_DATA_COMPLETE(_fileName, _dmi) \
    EVENT_UPD("PROCESSED UPDATE (FILE: %s, DMI: %d)", (_fileName), (_dmi))

/** CUDS thread attributes */
static const SXMThreadAttrs_t gCudsThreadAttrs = { CUDS_THREAD_NAME, 0U, 0U };

/** Keeps reference to the service only for RFD callback */
static CudsService *service = NULL;

/** CUDS Update Apply Status */
static APPLY_STATUS_TYPE sxmCUDSApplyStatus;

#define IS_UPDATE_DONE() (fwuStatus.substate == SXM_E_OK)
#define SXM_CUDS_NEXT_STATE() (service->state = service->state + 1)

#define DATA_LOCK()         sxm_mutex_lock(&service->service_mutex)
#define DATA_UNLOCK()       sxm_mutex_unlock(&service->service_mutex)

/*********************************************************************//**
 *
 * This function updates a local copy of the SMCU Apply Status.
 *
 * This allows for a protected write of individual fields of the Apply Status.
 * If a file name is set to NULL then that string is cleared.
 *
 * \param[in] state             file to be copied (input file)
 * \param[in] fail_code         return code for sxm_fwu_start if it fails or SXM_E_OK 
 * \param[in] COPFileName       filename of the COP update file, or NULL
 * \param[in] COPFleStatus      COP update file status
 * \param[in] ModFwuCopErrorCode error code from module if an invalid COP file is detected 
 * \param[in] CAPFileName       filename of the CAP update file, or NULL
 * \param[in] CAPFileStatus     CAP update file status
 * \param[in] ModFwuCapErrorCode error code from module if an invalid CAP file is detected 
 *
 ************************************************************************/
static void sxm_audio_update_cuds_status(SXM_APPLY_STATUS_STATE state,
                                        INT32 fail_code,
                                        char *COPFileName,
                                        SXM_APPLY_STATUS_FILE_STATUS COPFileStatus,
                                        UINT8 ModFwuCopErrorCode,
                                        char *CAPFileName,
                                        SXM_APPLY_STATUS_FILE_STATUS CAPFileStatus,
                                        UINT8 ModFwuCapErrorCode) {

    sxmCUDSApplyStatus.state = state;
    sxmCUDSApplyStatus.fail_code = fail_code;
    memset(sxmCUDSApplyStatus.COPFileName, 0, SXM_UPDATE_FILENAME_MAX_SIZE);
    /* if the file name exists then report it here, add "CUDS_" to the start of the file name as required */
    if (*COPFileName != '\0') {
        strncpy(sxmCUDSApplyStatus.COPFileName, SXM_CUDS_FILE_APPEND_TEXT, SXM_CUDS_APPEND_TEXT_SIZE);
        strncat(sxmCUDSApplyStatus.COPFileName, COPFileName, SXM_UPDATE_NAME_SIZE);
    }
    sxmCUDSApplyStatus.COPFileStatus = COPFileStatus;
    sxmCUDSApplyStatus.ModFwuCopErrorCode = ModFwuCopErrorCode;
    memset(sxmCUDSApplyStatus.CAPFileName, 0, SXM_UPDATE_FILENAME_MAX_SIZE);
    /* if the file name exists then report it here, add "CUDS_" to the start of the file name as required */
    if (*CAPFileName != '\0') {
        strncpy(sxmCUDSApplyStatus.CAPFileName, SXM_CUDS_FILE_APPEND_TEXT, SXM_CUDS_APPEND_TEXT_SIZE);
        strncat(sxmCUDSApplyStatus.CAPFileName, CAPFileName, SXM_UPDATE_NAME_SIZE);
    }
    sxmCUDSApplyStatus.CAPFileStatus = CAPFileStatus;
    sxmCUDSApplyStatus.ModFwuCapErrorCode = ModFwuCapErrorCode;
}

/*****************************************************************************//**
 * This function passes the current status of the CUDS update service.
 *
 * The current state of the service is read and this is translated into a status value
 * known to the application. In some cases file names of successful updates will also
 * be provided.
 *
 * \param[out] ret       Pointer to memory provided by the developer. This structure
 *                       is filled with the Apply Status data.
 *
 * \retval SXM_E_OK      Operation completed successfully.
 * \retval SXM_E_STATE   Service not running.
 * \retval SXM_E_FAULT   Invalid pointer to return memory.
 *
 ********************************************************************************/
INT32 sxm_cuds_extract_apply_status(APPLY_STATUS_TYPE *ret)
{
    INT32 rc = SXM_E_OK;

    do {
        /* if service pointer not defined then assume service not running and exit */
        if (service == NULL) {
            rc = SXM_E_STATE;
            break;
        }
        /* if calling function did not provide valid memory in ret pointer then exit */
        if (ret == NULL) {
            rc = SXM_E_FAULT;
            break;
        }

        /* protect data while service is running, nothing else will write data when service not running */
        DATA_LOCK();
        /* always have a state to report */
        ret->state = sxmCUDSApplyStatus.state;
        ret->CAPFileStatus = sxmCUDSApplyStatus.CAPFileStatus;
        ret->CAPFileComplete = sxmCUDSApplyStatus.CAPFileComplete;
        ret->ModFwuCapErrorCode = sxmCUDSApplyStatus.ModFwuCapErrorCode;
        ret->COPFileStatus = sxmCUDSApplyStatus.COPFileStatus;
        ret->COPFileComplete = sxmCUDSApplyStatus.COPFileComplete;
        ret->ModFwuCopErrorCode = sxmCUDSApplyStatus.ModFwuCopErrorCode;
        /* only show file names when done with update */
        if (sxmCUDSApplyStatus.state == SXM_USTATE_DONE) {
            strncpy(ret->CAPFileName, sxmCUDSApplyStatus.CAPFileName, SXM_UPDATE_FILENAME_MAX_SIZE);
            strncpy(ret->COPFileName, sxmCUDSApplyStatus.COPFileName, SXM_UPDATE_FILENAME_MAX_SIZE);
        }
        else {
            memset(ret->CAPFileName, 0, SXM_UPDATE_FILENAME_MAX_SIZE);
            memset(ret->COPFileName, 0, SXM_UPDATE_FILENAME_MAX_SIZE);
        }
        DATA_UNLOCK();
    } while (FALSE);

    return rc;
}

/***************************************************************************//**
 *
 * CUDS FW Update callback function
 *
 * \retval NULL
 *
 ******************************************************************************/
static void sxm_cuds8_fwu_callback(int type, int param)
{

    CALLB_API("(type: %d, param: %d)", type, param);

    if (service != NULL) {
        DATA_LOCK();
        switch (type)
        {
        case SXM_CALLBACK_FWU_PROGRESS:
        {
            CALLB_API("Programming is %5.1f% complete", param / 10.0);
            /* determine which file is in progress and update the progress value */
            switch (service->state) {
            case SXM_CUDS_COP_BUSY:
            case SXM_CUDS_COUPLED_1_BUSY:
                sxmCUDSApplyStatus.COPFileComplete = (INT16)param;
                break;
            case SXM_CUDS_CAP_BUSY:
            case SXM_CUDS_COUPLED_2_BUSY:
                sxmCUDSApplyStatus.CAPFileComplete = (INT16)param;
                break;
                /* if not in an applying state then do nothing */
            default:
                DEBUG_API("Progress Update in non-updating condition");
                break;
            }
        }
        break;

        case SXM_CALLBACK_FWU_RESULT:
        {
            if (param == SXM_E_OK) {
                CALLB_API("Programming is successful");
                switch (service->state) {
                case SXM_CUDS_COP_BUSY:
                    service->state = SXM_CUDS_DONE;
                    sxm_audio_update_cuds_status(SXM_USTATE_DONE,
                        SXM_E_OK,
                        service->pCycleTable->copFileName,
                        SXM_FILESTATE_SUCCESS,
                        SXM_APPLY_PKT_ERR_DEFAULT,
                        service->pCycleTable->capFileName,
                        SXM_FILESTATE_NOT_ATTEMPTED,
                        SXM_APPLY_PKT_ERR_DEFAULT);
                    DATA_UNLOCK();
                    sxm_cuds_invoke_audio_callback(CUDS_EVENT_FW_UPDATE, 0);
                    sxm_cuds8_start_reset_timer(CUDS_EVENT_START_TIMER);
                    DATA_LOCK();
                    break;
                case SXM_CUDS_CAP_BUSY:
                    service->state = SXM_CUDS_DONE;
                    sxm_audio_update_cuds_status(SXM_USTATE_DONE,
                        SXM_E_OK,
                        service->pCycleTable->copFileName,
                        SXM_FILESTATE_NOT_ATTEMPTED,
                        SXM_APPLY_PKT_ERR_DEFAULT,
                        service->pCycleTable->capFileName,
                        SXM_FILESTATE_SUCCESS,
                        SXM_APPLY_PKT_ERR_DEFAULT);
                    DATA_UNLOCK();
                    sxm_cuds_invoke_audio_callback(CUDS_EVENT_FW_UPDATE, 0);
                    /* when updating CAP, check the status and if CAP is inoperable then reset immediately */
                    if (sxm_audio_is_capfwop_bad() == TRUE) {
                        sxm_cuds8_start_reset_timer(CUDS_EVENT_START_BAD_CAP_TIMER); 
                    }
                    else {
                        sxm_cuds8_start_reset_timer(CUDS_EVENT_START_TIMER);
                    }
                    DATA_LOCK();
                    break;
                case SXM_CUDS_COUPLED_1_BUSY:
                    service->state = SXM_CUDS_COUPLED_2_BUSY;
                    sxm_audio_update_cuds_status(SXM_USTATE_APPLYING,
                        SXM_E_OK,
                        service->pCycleTable->copFileName,
                        SXM_FILESTATE_SUCCESS,
                        SXM_APPLY_PKT_ERR_DEFAULT,
                        service->pCycleTable->capFileName,
                        SXM_FILESTATE_NOT_ATTEMPTED,
                        SXM_APPLY_PKT_ERR_DEFAULT);
                    break;
                case SXM_CUDS_COUPLED_2_BUSY:
                    service->state = SXM_CUDS_DONE;
                    sxm_audio_update_cuds_status(SXM_USTATE_DONE,
                        SXM_E_OK,
                        service->pCycleTable->copFileName,
                        SXM_FILESTATE_SUCCESS,
                        SXM_APPLY_PKT_ERR_DEFAULT,
                        service->pCycleTable->capFileName,
                        SXM_FILESTATE_SUCCESS,
                        SXM_APPLY_PKT_ERR_DEFAULT);
                    DATA_UNLOCK();
                    sxm_cuds_invoke_audio_callback(CUDS_EVENT_FW_UPDATE, 0);
                    /* when updating CAP, check the status and if CAP is inoperable then reset immediately */
                    if (sxm_audio_is_capfwop_bad() == TRUE) {
                        sxm_cuds8_start_reset_timer(CUDS_EVENT_START_BAD_CAP_TIMER); 
                    }
                    else {
                        sxm_cuds8_start_reset_timer(CUDS_EVENT_START_TIMER);
                    }
                    DATA_LOCK();
                    break;
                default:
                    ERROR_API("Unexpected state in CUDS callback");
                    break;
                }
            }
            else {
                INT32 rc;
                SXMModuleFwuPacketErrorResponse pktError;
                UINT8 modError = SXM_APPLY_PKT_ERR_DEFAULT;
                SXM_APPLY_STATUS_FILE_STATUS fileStatus;

                if (param == SXM_E_INVAL) {
                    fileStatus = SXM_FILESTATE_INVALID;
                    rc = sxm_sxi8_fwu_packet_error_response_extract(&pktError);
                    if (rc == SXM_E_OK) {
                        modError = pktError.errorCode;
                    }
                }
                else {
                    fileStatus = SXM_FILESTATE_FAIL;
                }
                switch (service->state) {
                case SXM_CUDS_COP_BUSY:
                    service->state = SXM_CUDS_DONE;
                    sxm_audio_update_cuds_status(SXM_USTATE_DONE,
                        SXM_E_OK,
                        service->pCycleTable->copFileName,
                        fileStatus,
                        modError,
                        service->pCycleTable->capFileName,
                        SXM_FILESTATE_NOT_ATTEMPTED,
                        SXM_APPLY_PKT_ERR_DEFAULT);
                    sxm_cuds_invoke_audio_callback(CUDS_EVENT_FW_UPDATE, 0);
                    break;
                case SXM_CUDS_CAP_BUSY:
                    service->state = SXM_CUDS_DONE;
                    sxm_audio_update_cuds_status(SXM_USTATE_DONE,
                        SXM_E_OK,
                        service->pCycleTable->copFileName,
                        SXM_FILESTATE_NOT_ATTEMPTED,
                        SXM_APPLY_PKT_ERR_DEFAULT,
                        service->pCycleTable->capFileName,
                        fileStatus,
                        modError);
                    DATA_UNLOCK();
                    sxm_cuds_invoke_audio_callback(CUDS_EVENT_FW_UPDATE, 0);
                    sxm_cuds8_start_reset_timer(CUDS_EVENT_START_TIMER);
                    DATA_LOCK();
                    break;
                case SXM_CUDS_COUPLED_1_BUSY:
                    service->state = SXM_CUDS_DONE;
                    sxm_audio_update_cuds_status(SXM_USTATE_DONE,
                        SXM_E_OK,
                        service->pCycleTable->copFileName,
                        fileStatus,
                        modError,
                        service->pCycleTable->capFileName,
                        SXM_FILESTATE_NOT_ATTEMPTED,
                        SXM_APPLY_PKT_ERR_DEFAULT);
                    sxm_cuds_invoke_audio_callback(CUDS_EVENT_FW_UPDATE, 0);
                    break;
                case SXM_CUDS_COUPLED_2_BUSY:
                    service->state = SXM_CUDS_DONE;
                    sxm_audio_update_cuds_status(SXM_USTATE_DONE,
                        SXM_E_OK,
                        service->pCycleTable->copFileName,
                        SXM_FILESTATE_SUCCESS,
                        SXM_APPLY_PKT_ERR_DEFAULT,
                        service->pCycleTable->capFileName,
                        fileStatus,
                        modError);
                    DATA_UNLOCK();
                    sxm_cuds_invoke_audio_callback(CUDS_EVENT_FW_UPDATE, 0);
                    sxm_cuds8_start_reset_timer(CUDS_EVENT_START_TIMER);
                    DATA_LOCK();
                    break;
                default:
                    ERROR_API("Unexpected state in CUDS callback");
                    break;
                }
            }

            /* if there is no more need for the service (nothing else can be programmed this cycle) then stop the thread */
            if (service->state == SXM_CUDS_DONE) {
                /* wake up the update thread */
                sxm_queue_put(&service->cuds_msgQueue, NULL, CUDS_MSG_FWU_DONE, 0, MSG_PRIO_NORMAL);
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
    }
}

/***************************************************************************//**
 *
 * CUDS FCADS Update callback function
 *
 * \retval NULL
 *
 ******************************************************************************/
static void sxm_cuds8_fcads_callback(int type, int param)
{
    CALLB_API("(type: %d, param: %d)", type, param);

    switch (type)
    {

    case SXM_CALLBACK_FCADS_PROGRESS:
    {
        CALLB_API("Programming is %5.1f% complete", param / 10.0);
    }
    break;

    case SXM_CALLBACK_FCADS_RESULT:
    {
        if (param == SXM_E_OK)
        {
            CALLB_API("Programming is successfull");
        }
        sxm_queue_put(&service->cuds_msgQueue, NULL, CUDS_MSG_FCADS_DONE, 0, MSG_PRIO_NORMAL);
    }
    break;

    default:
    {
        CALLB_API("FCADS callback: %d, %d", type, param);
    }
    break;
    }
}

/***************************************************************************//**
 *
 * Build the final CUDS file name with full path for the location of the saved file.
 *
 * \param[in] pFilePath     Pointer to the file path of the file.
 * \param[out] pSaveName    Pointer to the generic name of the file to be saved.
 *
 * \retval pPathName - Pointer to the full path name.
 *
 ******************************************************************************/
static char *sxm_cuds_add_file(char *pFilePath, char *pSaveName) {
    char *pPathName = NULL;

    pPathName = sxm_file_make_path(CUDS_FILE_TYPE,
                                   CUDS_SERVICE_NAME,
                                   pSaveName, pFilePath,
                                   (SXE_FILE_PATH_MAX_SIZE + 1));
    return pPathName;
}

/***************************************************************************//**
 *
 * Delete a CUDS file and saved file name in the C-File.
 *
 * \param[in] pFileName      Pointer to name of the generic file name to delete.
 * \param[in] pSavedFile     Pointer to the saved file name in the C-File.
 *
 ******************************************************************************/
void sxm_cuds_remove_file(char *pFileName, char *pSavedFile) {

    /* remove the physical file */
    sxm_file_remove(CUDS_FILE_TYPE, CUDS_SERVICE_NAME, pFileName);
    /* remove the file name from the C-File */
    memset(pSavedFile, 0, SXM_CUDS_FILE_NAME_MAX_SIZE);
    /* indicate C-File updated */
    SXM_CUDS_SAVE_FILES;
    return;
}

/***************************************************************************//**
 *
 * Clean up at the end of a CUDS update.
 *
 * If the update was successful then remove the Action from the list and remove
 * any files created.
 * If a file or files were invalid then remove the invalid file(s) and start
 * collecting again.
 * If the update failed then determine if the update should be retried. If there 
 * are no more retries left then keep the files, no need to recollect.
 *
 * \param[in] result      Outcome of the update.
 * \param[in] pAction     Pointer to the Action in the Action list.
 *
 ******************************************************************************/
static void sxm_cuds_update_done(INT32 result, CudsAction *pAction) {

    sxm_fwu_stop();
    /* once FWU is stopped then notify SMCU, in case it is pending waiting to update */
    sxm_cuds_invoke_audio_callback(CUDS_EVENT_FWU_STOPPED, 0);

    /* free list entry if OK, otherwise recycle it */
    if (result == SXM_E_OK)
    {
        DATA_LOCK();
        /* since we are done with this Action we can delete any saved files */
        sxm_cuds_remove_file(SXM_CUDS_COP_FNAME, service->pCycleTable->copFileName);
        sxm_cuds_remove_file(SXM_CUDS_CAP_FNAME, service->pCycleTable->capFileName);
        DATA_UNLOCK();
    }
    else if (result == SXM_E_INVAL) {
        /* file(s) invalid, remove, stay targeted and recollect */
        DATA_LOCK();
        if (sxmCUDSApplyStatus.COPFileStatus == SXM_FILESTATE_INVALID) {
            sxm_cuds_remove_file(SXM_CUDS_COP_FNAME, service->pCycleTable->copFileName);
        }
        if (sxmCUDSApplyStatus.CAPFileStatus == SXM_FILESTATE_INVALID) {
            sxm_cuds_remove_file(SXM_CUDS_CAP_FNAME, service->pCycleTable->capFileName);
        }
        /* start recollection if necessary */
        if (pAction != NULL) {
            pAction->collecting = FALSE;
        }
        DATA_UNLOCK();
    }
    return;
}

/***************************************************************************//**
 *
 * Clean up at the end of a FCADS update.
 *
 * If the update was successful then remove the Action from the list and remove
 * any files created.
 * If the update was unsuccessful then remove the file(s) and start
 * collecting again.
 *
 * \param[in] result        Outcome of the update.
 * \param[in] bForceDelete  If TRUE then delete FCADS file if present. If FALSE then
 *                          delete file if present and FCADS is running.
 *
 ******************************************************************************/
static void sxm_fcads_update_done(INT32 result, BOOL bForceDelete) {
    int rc;

    /* stop the FCADS service */
    rc = sxm_fcads_stop();
    DATA_LOCK();
    /* if FCADS was running (stop call above ran) and if there is a file present then delete it */
    if (((rc == SXM_E_OK) || (bForceDelete == TRUE)) && (service->currFcadsAction.name[0] != '\0')) {
        /* remove update file */
        sxm_file_remove(FCADS_FILE_TYPE, FCADS_SERVICE_NAME, service->currFcadsAction.name);
        /* update failed, restart collection */
        if (result != SXM_E_OK) {
            service->currFcadsAction.collecting = FALSE;
        }
    }
    DATA_UNLOCK();
    return;
}

/***************************************************************************//**
 *
 * CUDS thread function - deliver CUDS update
 *
 * \param[in] pData unused parameter
 *
 ******************************************************************************/
static void sxm_cuds8_cuds_thread(void *pData)
{
    int rc = SXM_E_OK;
    SXMQueueMsg msg;
    char *pPathName = service->cuds_UpdFilePath;
    size_t fsize;
    CudsAction *pcurrCAPAction = NULL;
    CudsAction *pCurrFcadsAction = NULL;
    UNUSED_VAR(pData);

    do
    {
        CudsAction *pCudsAction = NULL;
        CudsAction **ppCudsAction = NULL;
        char *pCopPathName = NULL;
        char *pCapPathName = NULL;
        CudsAction *pFcadsAction = NULL;
        CudsAction **ppFcadsAction = NULL;
        char *pFcadsPathName = NULL;

        /* get next message */
        rc = sxm_queue_get(&service->cuds_msgQueue, &msg,
                           SXM_QUEUE_INFINITE_TIMEOUT);
        if (SXM_E_OK != rc)
        {
            ERROR_UTL("Failed to get message from the CUDS queue (%s)",
                      sxm_sdk_format_result(rc));
            break;
        }
        DATA_LOCK();
        /* Process message */
        switch (msg.msgType)
        {
            case CUDS_MSG_UPDATE:

                /* Start */
                DEBUG_UTL("Received CUDS_MSG_UPDATE");

                /* message */
                ppCudsAction = (CudsAction**)sxm_queue_msg_data(&msg);
                if (NULL == ppCudsAction)
                {
                    ERROR_UTL("Unexpected NULL message pointer");
                    break;
                }

                /* message reference */
                if (NULL == (pCudsAction = *ppCudsAction))
                {
                    ERROR_UTL("Unexpected NULL action list pointer");
                    break;
                }

                /* build the update file pathname(s) */
                if (pCudsAction->ImgType == FWU8_COP_IMAGE)
                {
                    /* make path for the COP update file */
                    pCopPathName = sxm_cuds_add_file(service->cuds_CopFilePath, SXM_CUDS_COP_FNAME);
                    if (pCopPathName == NULL)
                    {
                        ERROR_UTL("Failed to build path for COP update file: %s",
                            SXM_CUDS_COP_FNAME);
                        rc = SXM_E_ERROR;
                        break;
                    }

                    /* couple update */
                    if (pCudsAction->UpdType == CUDS_COUPLED_UPDATE)
                    {
                        /* make path for the CAP partner update file */
                        pCapPathName = sxm_cuds_add_file(service->cuds_CapFilePath, SXM_CUDS_CAP_FNAME);
                        if (pCapPathName == NULL)
                        {
                            ERROR_UTL("Failed to build path for CAP update file: %s",
                                SXM_CUDS_CAP_FNAME);
                            rc = SXM_E_ERROR;
                            break;
                        }
                    }
                }

                /* build the CAP update file pathname */
                else
                {
                    pCapPathName = sxm_cuds_add_file(service->cuds_CapFilePath, SXM_CUDS_CAP_FNAME);
                    if (pCapPathName == NULL)
                    {
                        ERROR_UTL("Failed to build path for CAP update file: %s",
                            SXM_CUDS_CAP_FNAME);
                        rc = SXM_E_ERROR;
                        break;
                    }

                    /* couple update */
                    if (pCudsAction->UpdType == CUDS_COUPLED_UPDATE)
                    {
                         rc = sxm_file_size(CUDS_FILE_TYPE,
                                            CUDS_SERVICE_NAME,
                                            SXM_CUDS_COP_FNAME,
                                            &fsize);
                         if (rc != SXM_E_OK) {
                             break;
                         }
                         else {

                             /* save the partner file name (if already received) for use in the Apply Status structure */
                             pCopPathName = sxm_cuds_add_file(service->cuds_CopFilePath, SXM_CUDS_COP_FNAME);
                             if (pCopPathName == NULL)
                             {
                                 ERROR_UTL("Failed to build path for COP update file: %s",
                                     service->cuds_CopFilePath);
                                 rc = SXM_E_ERROR;
                                 break;
                             }
                         }
                    }
                }

                /* build final update pathname */
                if (pCudsAction->UpdType == CUDS_COUPLED_UPDATE)
                {
                    pPathName[0] = '\0';
                    strcat(pPathName, pCopPathName);
                    strcat(pPathName, "+");
                    strcat(pPathName, pCapPathName);
                }
                else if (pCudsAction->ImgType == FWU8_COP_IMAGE)
                {
                    pPathName = pCopPathName;
                }
                else
                {
                    pPathName = pCapPathName;
                }

                /* update the state to keep track of the update process */
                if (pCudsAction->UpdType == CUDS_COUPLED_UPDATE) {
                    service->state = SXM_CUDS_COUPLED_1_READY;
                }
                else {
                    if (pCudsAction->ImgType == FWU8_COP_IMAGE)
                    {
                        service->state = SXM_CUDS_COP_READY;
                    }
                    else
                    {
                        service->state = SXM_CUDS_CAP_READY;
                    }
                }

            case CUDS_MSG_RETRY:
                /* start the CUDS update */
                rc = sxm_fwu_start(sxm_cuds8_fwu_callback,
                                   (int)service->ds.debug_level,
                                   pPathName);
                if (rc != SXM_E_OK)
                {
                    if (rc != SXM_E_BUSY) {
                        ERROR_API("FWU service start failed (%s)",
                                  sxm_sdk_format_result(rc));
                        /* failed to start, return state to idle */
                        service->state = SXM_CUDS_IDLE;
                    }
                    else {
                        DATA_UNLOCK();
                        sxm_audio_update_cuds_status(SXM_USTATE_WAITING,
                                                     rc,
                                                     service->pCycleTable->copFileName,
                                                     SXM_FILESTATE_NOT_ATTEMPTED,
                                                     SXM_APPLY_PKT_ERR_DEFAULT,
                                                     service->pCycleTable->capFileName,
                                                     SXM_FILESTATE_NOT_ATTEMPTED,
                                                     SXM_APPLY_PKT_ERR_DEFAULT);
                        DATA_LOCK();
                    }
                }
                else
                {
                    /* FWU started, update the state */
                    SXM_CUDS_NEXT_STATE();

                    DEBUG_UPD("FWU service started, for path %s", pPathName);
                    pcurrCAPAction = pCudsAction;
                }

                break;

            case CUDS_APP_MSG_FWU_FREE:
            {
                SXMStatus fwuStatus;
                /* check Apply Status before proceeding, if already updated then do not apply */
                rc = sxm_fwu_status(&fwuStatus);
                if (rc == SXM_E_OK) {
                    /* if something already updated then do not run again */
                    if (IS_UPDATE_DONE()) {
                        /* change state to indicate this attempt was preempted */
                        DATA_UNLOCK();
                        sxm_audio_update_cuds_status(SXM_USTATE_PREEMPTED,
                                                    SXM_E_OK,
                                                    service->pCycleTable->copFileName,
                                                    SXM_FILESTATE_NOT_ATTEMPTED,
                                                    SXM_APPLY_PKT_ERR_DEFAULT,
                                                    service->pCycleTable->capFileName,
                                                    SXM_FILESTATE_NOT_ATTEMPTED,
                                                    SXM_APPLY_PKT_ERR_DEFAULT);
                        DATA_LOCK();
                        service->state = SXM_CUDS_IDLE;
                        break;
                    }
                }
                /* if waiting to start update then start it now */
                if ((service->state == SXM_CUDS_COP_READY) ||
                    (service->state == SXM_CUDS_CAP_READY) ||
                    (service->state == SXM_CUDS_COUPLED_1_READY)) {
                    rc = sxm_queue_put(&service->cuds_msgQueue,
                                       &pCudsAction,
                                       CUDS_MSG_RETRY,
                                       sizeof(pCudsAction),
                                       MSG_PRIO_NORMAL);
                    if (rc != SXM_E_OK) {
                        ERROR_UTL("Failed to put CUDS_MSG_RETRY (%s)",
                                  sxm_sdk_format_result(rc));
                        /* failed to start, return state to idle */
                        service->state = SXM_CUDS_IDLE;
                    }
                }
            }
                break;

        case CUDS_MSG_FCADS_UPDATE:
        {
            /* Start */
            DEBUG_UTL("Received FCADS_MSG_UPDATE");

            /* message */
            ppFcadsAction = sxm_queue_msg_data(&msg);
            if (NULL == ppFcadsAction)
            {
                ERROR_UTL("Unexpected NULL message pointer");
                sxm_queue_msg_release(&msg);
                rc = SXM_E_ERROR;
                break;
            }

            /* message reference */
            pFcadsAction = *ppFcadsAction;
            if (NULL == pFcadsAction)
            {
                ERROR_UTL("Unexpected NULL action list pointer");
                sxm_queue_msg_release(&msg);
                rc = SXM_E_ERROR;
                break;
            }

            /* build the update file pathname */
            if ((pFcadsPathName = sxm_file_make_path(FCADS_FILE_TYPE, FCADS_SERVICE_NAME,
                pFcadsAction->name, service->fcads_UpdFilePath,
                sizeof(service->fcads_UpdFilePath))) == NULL)
            {
                ERROR_UTL("Failed to build path for update file: %s", pFcadsAction->name);
                rc = SXM_E_ERROR;
            }
            pCurrFcadsAction = pFcadsAction;
            rc = sxm_fcads_start(sxm_cuds8_fcads_callback,
                                 (int)service->ds.debug_level,
                                 pFcadsPathName);
            if (rc != SXM_E_OK)
            {
                ERROR_API("FCADS service start failed (%s)",
                          sxm_sdk_format_result(rc));
                /* remove the update file and recollect */
                DATA_UNLOCK();
                sxm_fcads_update_done(rc, TRUE);
                DATA_LOCK();
            }
        }
        break;

            case CUDS_MSG_FWU_DONE:
            {
                SXMStatus status;

                sxm_fwu_status(&status);
                rc = status.substate;
                DATA_UNLOCK();
                sxm_cuds_update_done(rc, pcurrCAPAction);
                DATA_LOCK();
            }
                break;

            case CUDS_MSG_FCADS_DONE:
            {
                SXMStatus status;

                sxm_fcads_status(&status);
                rc = status.substate;
                if (pCurrFcadsAction != NULL) {
                    DATA_UNLOCK();
                    sxm_fcads_update_done(rc, FALSE);
                    DATA_LOCK();
                }

            }
                break;

            case CUDS_MSG_STOP:
            {
                break;
            }

            case CUDS_MSG_GOOD_SIGNAL:
            case CUDS_MSG_NO_SIGNAL:
                sxm_cuds_update_protocol_timers();
                break;

            default:
                ERROR_UTL("Unexpected message type: %d", msg.msgType);

        } /* end switch */
        DATA_UNLOCK();

        /* Free message memory */
        sxm_queue_msg_release(&msg);

    } while (msg.msgType != CUDS_MSG_STOP);

    LEAVE_UPD("%s", sxm_sdk_format_result(rc));
    return;
}

/*****************************************************************************//**
 * This function copies a completed file from RFD and saves it for the update.
 *
 * As part of preparing to deliver an update the received RFD file will be saved
 * as either a COP or CAP file with a fixed file name.
 *
 * /param[in]    pType    Pointer to the file type (CAP or COP).
 * /param[in]    pRfd     Pointer to the RFD file metadata.
 *
 ********************************************************************************/
static INT32 sxm_cuds_save_file(Fwu8ImageType *pType, SXMRfdMetadata *pRfd) {
    INT32 rc = SXM_E_OK;

    do {
        /* Copy/Inflate CUDS update file */
        if (*pType == FWU8_COP_IMAGE) {
            strncpy(pRfd->name, SXM_CUDS_COP_FNAME, SXM_RFD_METADATA_FILE_NAME_LEN_MAX);
        }
        else if (*pType == FWU8_CAP_IMAGE) {
            strncpy(pRfd->name, SXM_CUDS_CAP_FNAME, SXM_RFD_METADATA_FILE_NAME_LEN_MAX);
        }
        else {
            ERROR_PKT_EXT("SXM-1490478", "Unknown Update File type: %d", *pType);
            break;
        }
        rc = sxm_rfd_file_copy(service->lli, pRfd, CUDS_FILE_TYPE, CUDS_SERVICE_NAME, pRfd->name);
    } while (FALSE);

    return rc;
}

/*****************************************************************************//**
 * This function is called when a file is ready for update.
 *
 * First confirm the Action is for this RFD file. If so and all needed files are
 * present (2 files needed for Coupled update) then notify the thread that it 
 * can start the update process.
 *
 * /param[in]    pAction  Pointer to the Action.
 * /param[in]    pRfd     Pointer to the RFD file metadata.
 *
 ********************************************************************************/
static BOOL sxm_cuds_start_delivery(CudsAction *pAction, SXMRfdMetadata *pRfd)
{
    BOOL rc = FALSE;
    int lrc;
    size_t sz;
    BOOL bCollected = FALSE;

    if ((strequ(pRfd->name, pAction->name))) {
        if (pAction->UpdType != CUDS_FCADS_UPDATE) {
            lrc = sxm_cuds_save_file(&pAction->ImgType, pRfd);
            /* if file saved then it has been collected */
            if (lrc == 0) {
                if (pAction->ImgType == FWU8_CAP_IMAGE) {
                    strncpy(service->pCycleTable->capFileName,
                            pAction->name,
                            SXM_RFD_METADATA_FILE_NAME_LEN_MAX);
                }
                else {
                    strncpy(service->pCycleTable->copFileName,
                            pAction->name,
                            SXM_RFD_METADATA_FILE_NAME_LEN_MAX);
                }
                SXM_CUDS_SAVE_FILES;
                rc = TRUE;
            }
            /* if this is a coupled update then see if partner file has been collected */
            if (pAction->UpdType == CUDS_COUPLED_UPDATE) {
                if (pAction->ImgType == FWU8_CAP_IMAGE) {
                    lrc = sxm_file_size(CUDS_FILE_TYPE, CUDS_SERVICE_NAME, SXM_CUDS_COP_FNAME, &sz);
                }
                else {
                    lrc = sxm_file_size(CUDS_FILE_TYPE, CUDS_SERVICE_NAME, SXM_CUDS_CAP_FNAME, &sz);
                }
                if (lrc == 0) {
                    bCollected = TRUE;
                }
            }
            else {
                bCollected = TRUE;
            }
            /* if all files needed have been collected then start update */
            if (bCollected == TRUE) {
                /* Action List entry to the CUDS update thread */
                lrc = sxm_queue_put(&service->cuds_msgQueue,
                                    &pAction,
                                    CUDS_MSG_UPDATE,
                                    sizeof(pAction),
                                    MSG_PRIO_NORMAL);
                if (SXM_E_OK != lrc)
                {
                    ERROR_UTL("Failed to put CUDS_MSG_UPDATE (%s)",
                              sxm_sdk_format_result(lrc));
                }
            }
        }
        /* FCADS Target List */
        else
        {
            /* Copy/Inflate FCADS update file */
            lrc = sxm_rfd_file_copy(service->lli, pRfd,
                                    FCADS_FILE_TYPE,
                                    FCADS_SERVICE_NAME,
                                    pRfd->name);
            if (lrc != SXM_E_OK)
            {
                ERROR_UPD("Failed to extract FCADS update file (%s)",
                          sxm_sdk_format_result(lrc));
            }
            else
            {
                /* next Action List entry to the FCADS update thread */
                lrc = sxm_queue_put(&service->cuds_msgQueue,
                                    &pAction,
                                    CUDS_MSG_FCADS_UPDATE,
                                    sizeof(pAction),
                                    MSG_PRIO_NORMAL);
            }
        }
    }
    return rc;
}

/*****************************************************************************//**
 * This function starts an update if the service had been waiting.
 *
 * If FWU is busy (in use by SMCU) when a CUDS update is started then the service 
 * will wait. When the other service is complete and FWU is available then the 
 * other service will notify CUDS by calling this function. If the SMCU service
 * is running then it has been waiting for FWU. If so then send a message to the 
 * CUDS thread notifying it that it may proceed with the update.
 *
 ********************************************************************************/
SXESDK_INTERNAL_API void sxm_cuds_continue_update(void) {

    /* if service running then we should proceed with update */
    DATA_LOCK();
    if (service != NULL) {
        sxm_cuds_send_message(NULL, 0, CUDS_APP_MSG_FWU_FREE);
    }
    DATA_UNLOCK();
}

/*****************************************************************************//**
 * This function stops FCADS when stopping SXe.
 *
 * First get FCADS thread status then call the internal function to stop FCADS with
 * the status substate and the Force Delete flag set to FALSE. The stop FCADS 
 * function will then use the status to determine if it must delete the file. This
 * is done to ensure the file is deleted if FCADS was interrupted, but prevents a 
 * double delete if the file has already been removed.
 *
 ********************************************************************************/
SXESDK_INTERNAL_API void sxm_cuds_fcads_stop(void) {
    SXMStatus fcadsStatus;

    sxm_fcads_status(&fcadsStatus);
    sxm_fcads_update_done(fcadsStatus.substate, FALSE);
}

/***************************************************************************//**
 * This function is invoked by the RFD processing thread when an update file
 * is available.
 *
 * \param[in] rfd   address of SXMRfdMetadata
 * \param[in] arg   unused for this service
 *
 * \retval SXM_E_OK update processed
 *
 * \note this function runs in RFD processing thread context
 *
 ******************************************************************************/
int sxm_cuds8_update_start(SXMRfdMetadata *pRfd, ptr arg)
{
    int rc = SXM_E_OK;
    BOOL result;

    UNUSED_VAR(arg);

    ENTER_UPD("(%s)", pRfd->name);
    DEBUG_UPD("RFD File %s: size %d. Compression mode %d",
              pRfd->name, pRfd->size, pRfd->comp);

    /* lock and iterate Action List to start update file delivery */
    DATA_LOCK();
    SXM_CUDS_LOG_RFD_DATA_COMPLETE(pRfd->name, pRfd->dmi);

    result = sxm_cuds_start_delivery(&service->currCAPAction, pRfd);
    if (result == FALSE) {
        result = sxm_cuds_start_delivery(&service->currCOPAction, pRfd);
    }
    if (result == FALSE) {
        sxm_cuds_start_delivery(&service->currFcadsAction, pRfd);
    }
    DATA_UNLOCK();

    LEAVE_UPD("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 * This function is invoked by the sxm_cuds_start() function.  Global variables
 * initialized and the service queues and threads are created.
 *
 * \param[in] svc           service structure address
 *
 * \retval SXM_E_OK         update initialized successfully.
 * \retval SXM_E_ERROR      update initialization failed
 *
 ******************************************************************************/
int sxm_cuds8_update_init(CudsService *svc)
{
    int rc = SXM_E_OK;

    /* initialize the global pointer to the service structure */
    service = svc;

    do
    {
        /* Create CUDS thread message queue mutex */
        rc = sxm_mutex_init(&service->cuds_queueMutex, SXM_MUTEX_TYPE_REGULAR);
        if (SXM_EPAL_OK != rc)
        {
            ERROR_PAL("CUDS thread queue mutex init failed (%d)", rc);
            rc = SXM_E_ERROR;
            break;
        }

        /* Create CUDS thread message queue */
        rc = sxm_queue_create(&service->cuds_msgQueue,
                              CUDS_MSG_QUEUE_SIZE,
                              &service->cuds_queueMutex,
                              SXM_QUEUE_RESERVE_LEGACY,
                              CUDS_QUEUE_NAME,
                              &service->ds.debug_level);
        if (SXM_E_OK != rc)
        {
            ERROR_UTL("Failed to create the CUDS thread message queue (%s)",
                      sxm_sdk_format_result(rc));
            sxm_mutex_destroy(&service->cuds_queueMutex);
            break;
        }

        /* Create the CUDS thread */
        rc = sxm_thread_create(&service->cuds_threadId,
                               &gCudsThreadAttrs,
                               &sxm_cuds8_cuds_thread, NULL);
        if (SXM_EPAL_OK != rc)
        {
            ERROR_PAL("Failed to create CUDS thread (%d)", rc);
            sxm_queue_destroy(&service->cuds_msgQueue);
            sxm_mutex_destroy(&service->cuds_queueMutex);
            rc = SXM_E_THREAD;
            break;
        }

        /* init the apply status */
        sxmCUDSApplyStatus.state = SXM_USTATE_IDLE;
        memset(sxmCUDSApplyStatus.CAPFileName, 0, SXM_UPDATE_FILENAME_MAX_SIZE);
        memset(sxmCUDSApplyStatus.COPFileName, 0, SXM_UPDATE_FILENAME_MAX_SIZE);
        sxmCUDSApplyStatus.CAPFileStatus = SXM_FILESTATE_NOT_ATTEMPTED;
        sxmCUDSApplyStatus.COPFileStatus = SXM_FILESTATE_NOT_ATTEMPTED;
        sxmCUDSApplyStatus.CAPFileComplete = 0;
        sxmCUDSApplyStatus.COPFileComplete = 0;
        sxmCUDSApplyStatus.ModFwuCapErrorCode = SXM_APPLY_PKT_ERR_DEFAULT;
        sxmCUDSApplyStatus.ModFwuCopErrorCode = SXM_APPLY_PKT_ERR_DEFAULT;
        rc = SXM_E_OK;

    } while (FALSE);

    CALLR_UPD("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 *
 * This function is invoked to uninitialize the update infrastructure.
 *
 * The thread is stopped, update resources are destroyed, and the global variables 
 * uninitialized. The CUDS thread is notified to stop, which should perform all
 * needed cleanup. If this fails then the function will attempt to clean up as
 * best as it can.
 *
 * \retval SXM_E_OK         Thread notified to stop.
 * \retval SXM_E_THREAD     Failed thread shutdown.
 * \retval SXM_E_RESOURCE   Failed mutex destruction.
 *
 ******************************************************************************/
INT32 sxm_cuds8_update_uninit(void)
{
    INT32 rc = SXM_E_OK;
    SXMPALResultCode prc;

    CALLR_UPD("()");

    /* stop the CUDS thread */
    DEBUG_API("Stop CUDS thread");
    rc = sxm_queue_put(&service->cuds_msgQueue, NULL, CUDS_MSG_STOP, 0, MSG_PRIO_NORMAL);

    DEBUG_API("Join CUDS thread");
    prc = sxm_thread_join(service->cuds_threadId);
    if (prc != SXM_EPAL_OK) {
        rc = SXM_E_THREAD;
    }

    DEBUG_API("CUDS cleanup");
    sxm_queue_destroy(&service->cuds_msgQueue);
    prc = sxm_mutex_destroy(&service->cuds_queueMutex);
    if (prc != SXM_EPAL_OK) {
        rc = SXM_E_RESOURCE;
    }
    prc = sxm_mutex_destroy(&service->service_mutex);
    if (prc != SXM_EPAL_OK) {
        rc = SXM_E_RESOURCE;
    }
    service = NULL;
    return rc;
}
