/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_fcads8.c
 * \author SXM
 * \date 06/07/2017
 *
 * Implementation for processing of Gen8 FCADS Update
 *
 ******************************************************************************/
#include <sxm_build.h>

#if (SXM_USE_FCADS8)

/** Debugging related definitions */
#define DEBUG_VAR ((fcads8_service) ? fcads8_service->debug_level : (uint)(-1))
#ifdef DEBUG_TAG
#undef DEBUG_TAG
#endif
#define DEBUG_TAG   "FCADS8"

#define IS_SERVICE_RUNNING_OK() (status.service == SXM_SERVICE_OK)
#define IS_SERVICE_STOPPED() (status.service == SXM_SERVICE_STOPPED)

/* define percent complete values */
#define PROGRESS_1_PERCENT              10U
#define PROGRESS_100_PERCENT            1000U

#include <stdio.h>
#include <sxm_stdtrace.h>
#include <util/sxm_common_internal.h>
#include <util/sxm_noname_internal.h>
#include <sxi8/sxm_sxi8_internal.h>
#include "sxm_fcads8_internal.h"

/** convenience macros for reading buffer */
#define FCADS8_READ_CONTAINER_COUNT(buf, pos)	((UINT8)(buf[pos]))
#define FCADS8_READ_CONTAINER_LENGTH(buf, pos)	(x2(buf,pos))	

/** Status indicates whether the FCADS service is running or not */
static SXMStatus status = { SXM_SERVICE_STOPPED, SXM_SUBS_NONE };

/** A pointer to the service structure for Firmware Update service */
static FCADS8Service *fcads8_service;

/** A mutex used to ensure serial execution of the Service commands */
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;

/** A mutex used to protect shared data read and write */
static SXMMutex_t datamutex = SXM_PAL_MUTEX_INITIALIZER;

/** Update thread ID */
static SXMThread_t fcads8_threadId;

/** CUDS thread attributes */
static const SXMThreadAttrs_t gFcads8ThreadAttrs = { FCADS8_THREAD_NAME, 0U, 0U };

#define DATA_LOCK()         sxm_mutex_lock(&datamutex)
#define DATA_UNLOCK()       sxm_mutex_unlock(&datamutex)

/******************************************************************************
*                                                                            *
*            Internal functions                                              *
*            ==================                                              *
*                                                                            *
******************************************************************************/

/***************************************************************************//**
 *
 * The function validates FCADS CA File.
 *
 * \retval SXM_E_OK Success
 *
 * \param[in] pCAFilePath   CA File pathname pointer
 *
 * \retval SXM_E_OK         validation sucessful
 * \retval SXM_E_CORRUPT    validation failed
 *
 ******************************************************************************/
static int sxm_fcads8_validate_binary(const char *pCAFilePath)
{
    int rc = SXM_E_OK;

    ENTER_UTL("");

    /* validate the CA file */
    switch (0) {
    default: {

        size_t items;
        UINT8 i;

        /* rewind to start-of-file */
        rc = sxm_fseek(fcads8_service->attr.pCAFile, 0L, SXM_FILE_SEEK_SET);
        if (rc != 0)
        {
            ERROR_API("fseek() failed (rc = %d) on CA File: %s",
                rc, pCAFilePath);
            break;
        }

        /* Read CA File Container Count - 1 */
        items = sxm_fread(&fcads8_service->attr.numContainers,
            sizeof(fcads8_service->attr.numContainers), 1,
            fcads8_service->attr.pCAFile);
        if (1 != items)
        {
            ERROR_UTL("CA File read failed or EOF");
            break;
        }

        /* scan through the file and validate */
        for (i = 0; i <= fcads8_service->attr.numContainers; i++)
        {
            /* length in CA file is BIG ENDIAN */
            union {
                UINT16 w;
                UINT8  b[2];
            } len;

            /* length */
            UINT16 length;
        
            /* next container length */
            items = sxm_fread(&len.w, sizeof(len.w), 1,
                fcads8_service->attr.pCAFile);
            if (1 != items)
            {
                ERROR_UTL("CA File read failed or EOF");
                break;
            }

            /* adjust container length for endianness */
            length =(UINT16)FCADS8_READ_CONTAINER_LENGTH(len.b, 0);

            /* validate the container length */
            if ( (length == 0) || (length > FCADS8_BYTES_IN_CONTAINER) )
            {
                ERROR_UTL("invalid container length of %d bytes", length);
                break;
            }

            /* move to next container  */
            rc = sxm_fseek(fcads8_service->attr.pCAFile, length, SXM_FILE_SEEK_CUR);
            if (rc != 0)
            {
                ERROR_UTL("fseek() failed (rc = %d) on CA File: %s",
                    rc, pCAFilePath);
                break;
            }
            else
            {
                fcads8_service->containerLength[i] = length;
            }
        }
    }
    }

    /* if current file position matches total file size, validation successful */
    if (sxm_ftell(fcads8_service->attr.pCAFile) == (long)fcads8_service->attr.numCaFileBytes)
    {
        DEBUG_UTL("CA File %s validated, has %d containers", pCAFilePath,
            fcads8_service->attr.numContainers + 1);
        rc = SXM_E_OK;
    }
    else
    {
        ERROR_UTL("CA File: %s failed validation", pCAFilePath);
        rc = SXM_E_CORRUPT;
    }

    LEAVE_UTL("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 *
 * The function releases resources allocated by FCADS Service
 *
 * \param[in] mutexInitialized      Boolean to indicate if the FCADS mutex exists
 * \param[in] threadInitialized     Boolean to indicate if the FCADS thread exists
 *
 ******************************************************************************/
static void sxm_fcads_cleanup(INT8 mutexInitialized, BOOL threadInitialized)
{
    ENTER_UTL("");

    DATA_LOCK();
    status.service = SXM_SERVICE_STOPPING;
    if (NULL != fcads8_service)
    {
        /* Tell the thread to kill itself */
        sxm_queue_put(&fcads8_service->msgQueue, NULL, FCADS8_MSG_STOP, 0, MSG_PRIO_HIGH);
        if (threadInitialized == TRUE) {
            /* wait for thread completion */
            DATA_UNLOCK();
            sxm_thread_join(fcads8_threadId);
            DATA_LOCK();
        }
        sxm_queue_destroy(&fcads8_service->msgQueue);

        if (ISBITSET(mutexInitialized, FCADS8_QUEUE_MUTEX_BIT))
        {
            sxm_mutex_destroy(&fcads8_service->queueMutex);
            BITCLR(mutexInitialized, FCADS8_QUEUE_MUTEX_BIT);
        }

        /* close open file and free resources */
        if (NULL != fcads8_service->attr.pCAFile)
        {
            sxm_fclose(fcads8_service->attr.pCAFile);
        }
        sxe_free(fcads8_service);
        fcads8_service = NULL;
    }
    status.service = SXM_SERVICE_STOPPED;
    DATA_UNLOCK();

    LEAVE_UTL("");

    return;
}

/***************************************************************************//**
 *
 * The function issues the FCADS CA Container Dispatch to deliver the next container
 * to the module.
 *
 * \param[in] pCaContainerDisp		container dispatch message pointer
 * \param[in] pCaContainerErrResp   container error dispatch message pointer
 *
 * \retval SXM_E_OK       Dispatch Success - CA Container transmitted successfully.
 * \retval SXM_E_ERROR    Dispatch Success - CA Container Error Response received.
 * \retval SXM_E_TIMEOUT  Dispatch Failed  - time out
 * \retval SXM_E_PIPE     Dispatch Failed  - I/O error to the radio module
 * \retval SXM_E_STATE    Dispatch Failed  - SXi8 service not running
 * \retval SXM_E_FAULT    Dispatch Failed  - NULL pointer argument
 *
 ******************************************************************************/
static int sxm_fcads_container_dispatch(SXMModuleCaContainerDispatch *pCaContainerDisp,
    SXMModuleCaContainerErrorResponse *pCaContainerErrResp)
{
    int rc;

    ENTER_UTL("(pCaContainerDisp:%p), (pCaContainerErrResp:%p)",
        pCaContainerDisp, pCaContainerErrResp);

    /* Transmit container */
    rc = sxm_sxi8_ca_container_dispatch(pCaContainerDisp->numBytes,
        pCaContainerDisp->pData);

    /* container dispatch returns error */
    if (SXM_E_ERROR == rc)
    {
        /* extract error response */
        rc = sxm_sxi8_ca_container_error_response_extract(pCaContainerErrResp);

        /* process error respoonse */
        if (SXM_E_OK == rc)
        {
            switch (pCaContainerErrResp->errorCode)
            {
                /* TBD */
            case CA_CONT_ERROR_NO_FRAGMENTS_OR_NULL_POINTER:
            case CA_CONT_ERROR_CAP_RETURNED_AN_ERROR_CODE:
            case CA_CONT_ERROR_CAP_DID_NOT_RESPOND_TO_COMMAND:
            case CA_CONT_ERROR_CAP_FATALLY_UNRESPONSIVE:
            case CA_CONT_ERROR_CAP_FAILED_TO_BOOT_OR_INITIALIZE:
                ERROR_UTL("FCADS CA Container Error Response Extract Failed: error (%d)", pCaContainerErrResp->errorCode);
                break;
            default:
                rc = SXM_E_ERROR;
                ERROR_UTL("FCADS CA Container Error Response Extract Failed: "
                    "undefined error (%d) ", rc);
            }

        }
        else
        {
            ERROR_PKT("CA Container Error Response Extraction failed (rc = %d)", rc);
        }
    }

    /* CA Container Packet Dispatch returns OK */
    else if (SXM_E_OK == rc)
    {
        DEBUG_PKT("CA Container Dispatch success (rc = %d)", rc);
    }
    else
    {
        DEBUG_PKT("CA Container Dispatch failed (rc = %d)", rc);
    }

    LEAVE_UTL("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
*
* FCADS Service thread function
*
* FCADS containers delivered to the module until all expected containers are sent.
* When done the service status.substate is set as follows:
* SXM_E_OK      success
* SXM_E_PIPE    File I/O error
* SXM_E_ERROR   Error reading message queue or unknown message
* SXM_E_STATE   Service stopping
*
* \param[in] pData unused partameter
*
******************************************************************************/
static void sxm_fcads_thread(void *pData)
{
    int rc;
    SXMQueueMsg msg;
    BOOL sendNextContainer = TRUE;
    UINT32 percentageCompleted;

    SXMModuleCaContainerErrorResponse fcads8_ca_container_dispatch_error;
    SXMModuleCaContainerDispatch fcads8_ca_container_dispatch;

    UNUSED_VAR(pData);

    /* set the CA File position to start of first container */
    DATA_LOCK();
    rc = sxm_fseek(fcads8_service->attr.pCAFile, FCADS8_CA_FILE_HEADER_SIZE, SXM_FILE_SEEK_SET);
    if (rc != 0)
    {
        ERROR_API("fseek() failed (rc = %d) on CA File", rc);
        status.substate = SXM_E_PIPE;

    }
    else
    {
        /* Initialize the progress completion global */
        fcads8_service->percentageCompleted = 0;
        /* Initialize the progress dispatch message */
        fcads8_service->fcads8_progress_object.progress.state = FCADS8_STATE_IN_PROGRESS;
        fcads8_service->fcads8_progress_object.progress.numContainers = 0;
        fcads8_service->fcads8_progress_object.progress.totalContainers = fcads8_service->attr.numContainers + 1;
        /* Initialize the dynamic container counter */
        fcads8_service->curContainer = 0;
        /* Intialize FCADS Abort Flag */
        fcads8_service->fcadsAbort = FALSE;
        /* good to go */
        rc = SXM_E_OK;
    }
    DATA_UNLOCK();

    /* download the CA File */
    do
    {
        /* get next message */
        rc = sxm_queue_get(&fcads8_service->msgQueue, &msg, SXM_QUEUE_INFINITE_TIMEOUT);
        if (SXM_E_OK != rc) {
            ERROR_PKT("Failed to get message from the queue: %d", rc);
            DATA_LOCK();
            status.substate = SXM_E_ERROR;
            DATA_UNLOCK();
            break;
        }
        DATA_LOCK();

        /* Process message */
        switch (msg.msgType)
        {
        case FCADS8_MSG_STOP:
        {
            /* Service is no longer running. Service status
            must be SXM_SERVICE_STOPPING at this point. */
            DEBUG_PKT("Received FCADS8_MSG_STOP");
        }
        break;

        case FCADS8_MSG_NEXT_CONTAINER:
        {
            DEBUG_PKT("Received FCADS8_MSG_NEXT_CONTAINER");

            /* Check if FCADS8 is aborted */
            if (SXM_SERVICE_STOPPING == status.service)
            {
                /* set 'state' return code */
                status.substate = SXM_E_STATE;
                break;
            }

            /* Check for update to proceed */
            if (FALSE == sendNextContainer)
            {
                break;
            }

            /* skip the size bytes, we already checked this during validation */
            rc = sxm_fseek(fcads8_service->attr.pCAFile, FCADS8_CA_FILE_CONTAINER_LENGTH,
                SXM_FILE_SEEK_CUR);
            if (rc != 0)
            {
                ERROR_API("fseek() failed (rc = %d) on CA File", rc);
                status.substate = SXM_E_PIPE;
                /* Report FCADS failure */
                DATA_UNLOCK();
                fcads8_service->callback(SXM_CALLBACK_FCADS_RESULT, status.substate);
                DATA_LOCK();
                break;
            }

            /* Read in next container from file */
            sxm_fread(fcads8_service->containerData,
                fcads8_service->containerLength[fcads8_service->curContainer], 
                1,
                fcads8_service->attr.pCAFile);

            /* check for error or EOF */
            if (sxm_ferror(fcads8_service->attr.pCAFile))
            {
                ERROR_PKT("Container reading failed or EOF");
                /* Report FCADS result */
                status.substate = SXM_E_PIPE;
                DATA_UNLOCK();
                fcads8_service->callback(SXM_CALLBACK_FCADS_RESULT, status.substate);
                DATA_LOCK();
                break;
            }

            /* set up the dispatch message */
            fcads8_ca_container_dispatch.numBytes =
                fcads8_service->containerLength[fcads8_service->curContainer];
            fcads8_ca_container_dispatch.pData = fcads8_service->containerData;

            /* Container Dispatch */
            DATA_UNLOCK();
            rc = sxm_fcads_container_dispatch(&fcads8_ca_container_dispatch,
                &fcads8_ca_container_dispatch_error);
            DATA_LOCK();

            /* packet dispatch returns OK then update progress and continue, if there
               was an error then move on to the next container */
            if (SXM_E_OK == rc)
            {
                /* container count */
                fcads8_service->curContainer++;

                /* update progress info */
                fcads8_service->fcads8_progress_object.progress.numContainers++;
                fcads8_service->fcads8_progress_object.progress.length =
                    fcads8_ca_container_dispatch.numBytes;

                /* Calculate current progress in tenth percent */
                percentageCompleted = (fcads8_service->curContainer * (UINT32)PROGRESS_100_PERCENT)
                    / ((UINT32)fcads8_service->attr.numContainers + (UINT32)1);

                /* Call callback function every 1% of the progress */
                if (percentageCompleted - fcads8_service->percentageCompleted >= PROGRESS_1_PERCENT)
                {
                    fcads8_service->percentageCompleted = percentageCompleted;

                    /* Depending on the size of the CA File this value can be 1000,
                    and if it is, we dont want to send progress information
                    for 1000 here since it will be down below after verification. */
                    if (fcads8_service->percentageCompleted < PROGRESS_100_PERCENT)
                    {
                        DATA_UNLOCK();
                        fcads8_service->callback(SXM_CALLBACK_FCADS_PROGRESS,
                            (int)fcads8_service->percentageCompleted);
                        DATA_LOCK();
                    }
                }

            }
            else
            {
                DEBUG_PKT("FCADS Container Dispatch failed (rc = %d), Error Code = %d, CAP Error Code = %d", 
                            rc, 
                            fcads8_ca_container_dispatch_error.errorCode,
                            fcads8_ca_container_dispatch_error.capErrorCode);
            }

            /* Check if all the containers have been sent out */
            if (fcads8_service->curContainer >
                fcads8_service->attr.numContainers)
            {
                /* Send final progress information */
                fcads8_service->percentageCompleted = PROGRESS_100_PERCENT;
                DATA_UNLOCK();
                fcads8_service->callback(SXM_CALLBACK_FCADS_PROGRESS,
                    (int)fcads8_service->percentageCompleted);
                DATA_LOCK();
                fcads8_service->fcads8_progress_object.progress.state
                    = FCADS8_STATE_COMPLETED_SUCCESSFULLY;
                status.substate = SXM_E_OK;
                /* Report FCADS result */
                DATA_UNLOCK();
                fcads8_service->callback(SXM_CALLBACK_FCADS_RESULT, status.substate);
                DATA_LOCK();
                break;
            }

            /* Tell the thread to start sending next FCADS data */
            rc = sxm_queue_put(&fcads8_service->msgQueue,
                NULL, FCADS8_MSG_NEXT_CONTAINER, 0,
                MSG_PRIO_NORMAL);
            if (SXM_E_OK != rc)
            {
                ERROR_API("Failed to put FCADS_MSG_NEXT_PACKET");
                break;
            }
        }
        break;

        case FCADS8_MSG_HAP_STARTED:
        {
            /* Suspend container sending */
            DEBUG_PKT("Received FCADS8_MSG_HAP_STARTED");
            sendNextContainer = FALSE;
        }
        break;

        case FCADS8_MSG_HAP_STOPPED:
        {
            /* Resume container sending */
            DEBUG_PKT("Received fcads8_MSG_HAP_STOPPED");
            sendNextContainer = TRUE;
        }
        break;

        default:
        {
            ERROR_PKT("Unexpected message type: %d", msg.msgType);
            rc = SXM_E_ERROR;
        }
        break;
        }
        DATA_UNLOCK();

        /* Free message memory */
        sxm_queue_msg_release(&msg);

    } while (msg.msgType != FCADS8_MSG_STOP);

    return;
}

/******************************************************************************
*                                                                            *
*            Application Interface                                           *
*            =====================                                           *
*                                                                            *
******************************************************************************/

/***************************************************************************//**
 *
 * This function starts FCADS update service.
 *
 * \param[in] callback pointer to callback function to be called
 * \param[in] debugLevel the debug level for the FCADS module
 * \param[in] pCAFilePath path pointer to the CA File to be programmed
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Already started
 * \retval SXM_E_NOMEM Memory allocation failed
 * \retval SXM_E_PIPE Failed to open CA file
 * \retval SXM_E_CORRUPT Image file CRC verification failed
 * \retval SXM_E_FAULT NULL parameter
 * \retval SXM_E_THREAD Thread creation Failed
 * \retval SXM_E_UNSUPPORTED CA File is incompatible with module hardware
 * \retval SXM_E_ERROR General error
 * \retval SXM_E_INVAL invalid CAFilePath
 *
 ******************************************************************************/
SXESDK_INTERNAL_API int sxm_fcads_start(FCADS_EVENT_CALLBACK pCallback,
    int debugLevel,
    const char *pCAFilePath)
{
    int rc = SXM_E_OK;

    SXMStatus extStatus = { SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN };
    INT8 mutexInitialized = 0;
    BOOL threadInitialized = FALSE;

    /* serialize the FCADS service APIs */
    LOCK(apimutex);

    ENTER_START_API(debugLevel, "(pCallback: %p, debugLevel: %d, pCAFilePath: %p)",
        pCallback, debugLevel, pCAFilePath);

    DATA_LOCK();
    /* service must be in STOPPED state */
    if (!IS_SERVICE_STOPPED())
    {
        DATA_UNLOCK();
        ERROR_API("is already started");
        LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc = SXM_E_STATE));
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    switch (0)
    {
        default:
        {

            /* callback must be specified */
            if (NULL == pCallback)
            {
                ERROR_API("Callback is not specified");
                rc = SXM_E_FAULT;
                break;
            }

            /* The SDK status */
            rc = sxm_sdk_status(&extStatus);
            if (SXM_E_OK != rc)
            {
                ERROR_API("Failed to get SDK status");
                break;
            }

            /* the SDK must be started */
            if (extStatus.service != SXM_SERVICE_OK)
            {
                ERROR_API("SDK is not started");
                rc = SXM_E_STATE;
                break;
            }

            /* Get SXi status */
            rc = sxm_sxi8_status(&extStatus);
            if (SXM_E_OK != rc)
            {
                ERROR_API("Failed to get SXI status");
                break;
            }

            /* Allocate service structure */
            fcads8_service = (FCADS8Service*)sxe_calloc(1, sizeof(FCADS8Service));
            if (NULL == fcads8_service)
            {
                ERROR_API("FCADS8Service memory allocation failed");
                rc = SXM_E_NOMEM;
                break;
            }

            /* Initialize debugging levels */
            fcads8_service->debug_level = (uint)debugLevel;
            /* Save the FCADS callback function which will notify the caller
            of status changes in the FCADS service. */
            fcads8_service->callback = pCallback;
            if (NULL == pCAFilePath)
            {
                /* This is special case when
                the application requests radio information.
                Just invoke the callback with type SXM_CALLBACK_FCADS_RADIO_INFO,
                to inform the application about radio info availability.
                The application shall then use sxm_sxi_extract_radio() API
                called from within the callback to retrieve radio module information. */
                pCallback(SXM_CALLBACK_FCADS_RADIO_INFO, SXM_E_OK);
                break;
            }
            else
            {

            /* Open CA File */
            fcads8_service->attr.pCAFile = sxm_fopen(pCAFilePath, "rb");
            if (NULL == fcads8_service->attr.pCAFile)
            {
                ERROR_API("Cannot open CA File: %s", pCAFilePath);
                rc = SXM_E_PIPE;
                break;
            }

            /* move offset to end-of-file to report file size */
            rc = sxm_fseek(fcads8_service->attr.pCAFile, 0, SXM_FILE_SEEK_END);
            if (rc != 0)
            {
                ERROR_API("fseek() failed (rc = %d) on CA File: %s",
                    rc, pCAFilePath);
                rc = SXM_E_PIPE;
                break;
            }

            /* Number of bytes in CA File */
            rc = (int)sxm_ftell(fcads8_service->attr.pCAFile);
            if (rc == -1)
            {
                ERROR_API("ftell() failed (rc = %d) on CA File: %s",
                    rc, pCAFilePath);
                rc = SXM_E_PIPE;
                break;
            }

            /* set file size in bytes */
            fcads8_service->attr.numCaFileBytes = (UINT32)rc;

            /* Validate Binary */
            rc = sxm_fcads8_validate_binary(pCAFilePath);

            /* set the CA File position to start of first container */
            if (rc == SXM_E_OK)
            {
                rc = sxm_fseek(fcads8_service->attr.pCAFile, FCADS8_CA_FILE_HEADER_SIZE,
                    SXM_FILE_SEEK_SET);
                if (rc != 0)
                {
                    ERROR_API("fseek() failed (rc = %d) on CA File: %s",
                        rc, pCAFilePath);
                    rc = SXM_E_PIPE;
                    break;
                }
            }
        }

        /* check for errors */
        if (SXM_E_OK != rc)
            break;

        /* Create thread's queue mutex */
        if (SXM_EPAL_OK != sxm_mutex_init(&fcads8_service->queueMutex, SXM_MUTEX_TYPE_REGULAR))
        {
            ERROR_API("Failed to init the queue mutex");
            rc = SXM_E_ERROR;
            break;
        }
        else
        {
            BITSET(mutexInitialized, FCADS8_QUEUE_MUTEX_BIT);
        }

        /* Create thread's message queue */
        rc = sxm_queue_create(&fcads8_service->msgQueue,
            FCADS8_MSG_QUEUE_SIZE,
            &fcads8_service->queueMutex,
            SXM_QUEUE_RESERVE_LEGACY,
            FCADS8_QUEUE_NAME,
            &fcads8_service->debug_level);
        if (SXM_E_OK != rc)
        {
            ERROR_API("Failed to create the FCADS queue");
            break;
        }

        /* Create FCADS thread */
        rc = sxm_thread_create(&fcads8_threadId, &gFcads8ThreadAttrs,
            &sxm_fcads_thread, NULL);
        if (SXM_EPAL_OK != rc)
        {
            ERROR_API("Failed to create the FCADS thread");
            rc = SXM_E_THREAD;
            break;
        }
        threadInitialized = TRUE;

        /* Tell the thread to start sending FCADS data */
        rc = sxm_queue_put(&fcads8_service->msgQueue,
            NULL, FCADS8_MSG_NEXT_CONTAINER, 0,
            MSG_PRIO_NORMAL);
        if (SXM_E_OK != rc)
        {
            ERROR_API("Failed to put FCADS_MSG_NEXT_CONTAINER");
            break;
        }

        /* Update status */
        status.service = SXM_SERVICE_OK;
        }
    }
    DATA_UNLOCK();

    /* Cleanup if required */
    if ((SXM_E_OK != rc) || (NULL == pCAFilePath))
    {
        sxm_fcads_cleanup(mutexInitialized, threadInitialized);
    }

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/***************************************************************************//**
 *
 * The sxm_fcads_status function checks the status of the FCADS service
 *
 * \param[out] pStatus pointer to the status structure
 *
 * \retval SXM_E_OK the status structure SXMStatus
 *                  has been successfully updated
 * \retval SXM_E_FAULT NULL pStatus parameter
 *
 ******************************************************************************/
SXESDK_INTERNAL_API int sxm_fcads_status(SXMStatus *pStatus)
{
    int rc = SXM_E_OK;

    /* guard against NULL pointer argument */
    if (NULL == pStatus)
    {
        rc = SXM_E_FAULT;
    }
    else
    {
        /* return status info */
        DATA_LOCK();
        *pStatus = status;
        DATA_UNLOCK();
    }

    return rc;
}

/***************************************************************************//**
 *
 * The sxm_fcads_progress function shows the progress of the fcads8 service.
 *
 * \param[out] pfcads8Progress pointer to the fcads8 progress object
 *
 * \retval SXM_E_OK       on success
 * \retval SXM_E_STATE    if service is not running
 * \retval SXM_E_FAULT    if pfcads8Progress is NULL
 * \retval SXM_E_NOENT    if progress message has not been received
 *
 ******************************************************************************/
SXESDK_INTERNAL_API int sxm_fcads_progress(SXMModuleFCADS8ProgressObject *pfcads8Progress)
{

    int rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("(pfcads8Progress: %p)", pfcads8Progress);

    DATA_LOCK();
    /* fcads8 service must be started */
    if (!IS_SERVICE_RUNNING_OK())
    {
        ERROR_API("service is stopped");
        rc = SXM_E_STATE;
    }

    /* progress object pointer must be non-NULL */
    else if (NULL == pfcads8Progress)
    {
        ERROR_API("NULL progress object pointer");
        rc = SXM_E_FAULT;
    }

    /* make sure progess information is available */
    else if (fcads8_service->fcads8_progress_object.progress.state >= FCADS8_STATE_LAST)
    {
        DEBUG_API("no progess information available");
        rc = SXM_E_NOENT;
    }

    /* populate the progress object */
    else
    {
        pfcads8Progress->progress = fcads8_service->fcads8_progress_object.progress;
    }
    DATA_UNLOCK();
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * The sxm_fcads_stop function stops FCADS Update service.
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_STATE  The service is not running
 * \retval SXM_E_BUSY   Attempt to stop the service from its own callback
 *
 ******************************************************************************/
SXESDK_INTERNAL_API int sxm_fcads_stop(void)
{
    int rc = SXM_E_OK;
    INT8 mutexInitialized = 0;

    LOCK(apimutex);

    do {
        DATA_LOCK();
        /* the service must not be active */
        if (!IS_SERVICE_RUNNING_OK())
        {
            DATA_UNLOCK();
            rc = SXM_E_STATE;
            break;
        }

        /* Prevent the thread from stopping and killing itself */
        if (SXM_EPAL_OK == sxm_thread_isme(fcads8_threadId))
        {
            DATA_UNLOCK();
            ERROR_API("API call from the service thread");
            rc = SXM_E_BUSY;
            break;
        }
        DATA_UNLOCK();
        BITSET(mutexInitialized, FCADS8_SERVICE_MUTEX_BIT);
        BITSET(mutexInitialized, FCADS8_QUEUE_MUTEX_BIT);
        sxm_fcads_cleanup(mutexInitialized, TRUE);
    } while (FALSE);
    UNLOCK(apimutex);

    return rc;
}

/***************************************************************************//**
 *
 * The function sxm_fcads_set_debug allows the application to change the
 * logging level on the FCADS module once it has been initialized.
 *
 * \param[in] debugLevel Level of debugging desired
 *
 * \retval SXM_E_OK     set debug successful
 * \retval SXM_E_STATE  if service is not running
 *
 ******************************************************************************/
SXESDK_INTERNAL_API int sxm_fcads_set_debug(int debugLevel)
{

    int rc = SXM_E_OK;

    LOCK(apimutex);

    ENTER_API("(debugLevel: %d)", debugLevel);

    DATA_LOCK();
    if (!IS_SERVICE_RUNNING_OK())
    {
        DATA_UNLOCK();
        rc = SXM_E_STATE;
    }
    else
    {
        fcads8_service->debug_level = (uint)debugLevel;
        DATA_UNLOCK();
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * The sxm_fcads_get_debug function is used to get the debug level for the service.
 *
 * \param[out] pDebugLevel returned debug level
 *
 * \retval SXM_E_OK     on success
 * \retval SXM_E_STATE  if service is not running
 * \retval SXM_E_FAULT  if pDebugLevel is NULL
 *
 ******************************************************************************/
SXESDK_INTERNAL_API int sxm_fcads_get_debug(int *pDebugLevel)
{
    int rc = SXM_E_OK;

   LOCK(apimutex);
    ENTER_API("(pDebugLevel: %p)", pDebugLevel);

    DATA_LOCK();
    if (!IS_SERVICE_RUNNING_OK())
    {
        DATA_UNLOCK();
        rc = SXM_E_STATE;
    }
    else if (NULL == pDebugLevel)
    {
        DATA_UNLOCK();
        rc = SXM_E_FAULT;
    }
    else
    {
        *pDebugLevel = (int)fcads8_service->debug_level;
        DATA_UNLOCK();
        DEBUG_API("(*pDebugLevel: %d)", *pDebugLevel);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

#endif /* SXM_USE_FCADS8 */