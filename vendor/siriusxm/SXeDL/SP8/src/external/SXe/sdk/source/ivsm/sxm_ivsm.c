/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_ivsm.c
 * \author Sergey Kotov
 * \date 8/18/2015
 *
 * Implementation of the SXM SDK for In-Vehicle Subscription Messaging
 *
 ******************************************************************************/

#define DEBUG_TAG "ivsm"

#include "sxm_ivsm_internal.h"

SIZE_GE_STATIC_ASSERT(SXM_IVSM_SHORT_TEXT_SIZE_MAX, IVSM_SN_SHORT_TEXT_SIZE_MAX);
SIZE_GE_STATIC_ASSERT(SXM_IVSM_SHORT_TEXT_SIZE_MAX, IVSM_OT_SHORT_TEXT_SIZE_MAX);
SIZE_GE_STATIC_ASSERT(SXM_IVSM_LONG_TEXT_SIZE_MAX, IVSM_SN_LONG_TEXT_SIZE_MAX);
SIZE_GE_STATIC_ASSERT(SXM_IVSM_LONG_TEXT_SIZE_MAX, IVSM_OT_LONG_TEXT_SIZE_MAX);

/** Status indicates if the service is running,
 * and if the service is Subscribed.
 */
static SXMStatus status = {SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN};

/** A pointer to the service structure for IVSM */
static IvsmService *service = NULL;

/** A mutex used to ensure serial execution of the Service commands */
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;

/******************************************************************************
 *                                                                            *
 *            Internal functions                                              *
 *            ==================                                              *
 *                                                                            *
 ******************************************************************************/

/***************************************************************************//**
 *
 * This function calls the defined callback function for the
 * function sxm_ivsm_start.
 * The module-level callback is described in the "Error Detection and Reporting"
 * section of the SX-9845-0340 Introduction Design Guide.
 *
 * \param[in] type      Item passed to the callback function.
 * \param[in] param     Item passed to the callback function.
 * \param[in] dsuser    Optional, not used here.
 *
 ******************************************************************************/
static void sxm_ivsm_report_up(int type, int param, ptr dsuser)
{
    UNUSED_VAR(dsuser);

    CALLB_API("type: %d, param: %d", type, param);

    service->callback(type, param);
}

/***************************************************************************//**
 *
 * This function verifies that the Module supports IVSM feature
 * based on Module's SXi version.
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE SDK is not started
 * \retval SXM_E_NOENT SXi version info is unavailable
 * \retval SXM_E_UNSUPPORTED IVSM is not supported by the Module
 *
 ******************************************************************************/
static int sxm_ivsm_verify_sxi_version(void)
{
#if (!SXM_USE_GEN8)
    SXMRadio radioInfo;
    int rc = sxm_sxi_extract_radio(&radioInfo);

    if (SXM_E_OK == rc)
    {
        uint radioVersion = (uint)((radioInfo.sxi_rev[0] << 16) |
                                   (radioInfo.sxi_rev[1] << 8)  |
                                    radioInfo.sxi_rev[2]);

        if (radioVersion < IVSM_SXI_MIN_SUPPORTED_VERSION)
        {
            rc = SXM_E_UNSUPPORTED;
        }
    }

    return rc;
#else
    return SXM_E_OK;
#endif
}

/***************************************************************************//**
 * The routine flushes any cached IVSM service data required to be persisted
 * over power-cycles.
 *
 * \param[in,out] pStat the I/O statistics to update
 * \param[in] pArg the callback argument
 *
 * \retval  SXM_E_OK     Data has been written to file system successfully.
 * \retval  SXM_E_STATE  Service data not available
 * \retval  SXM_E_PIPE   Error writing service data to file system
 *
 ********************************************************************************/
static int ivsm_save_data(SXMIOStat *pStat, void *pArg)
{
    SXMResultCode rc;

    UNUSED_VAR(pArg);

    LOCK(apimutex);
    ENTER_LLI("pStat: %p, pArg: %p", pStat, pArg);

    if (status.service != SXM_SERVICE_OK)
    {
        ERROR_LLI("Not started");
        rc = SXM_E_STATE;
    }
    else
    {
        rc = sxm_ivsm_commit(service, pStat);
    }

    LEAVE_LLI("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return (int)rc;
}

/******************************************************************************
 *                                                                            *
 *            Application Interface                                           *
 *            =====================                                           *
 *                                                                            *
 ******************************************************************************/

/***************************************************************************//**
 *
 * The start routine starts the IVSM service
 *
 * \param[in] subscriptionType subscription type supported by the application
 * \param[in] newStart TRUE if the service is started the first time
 *                     after power cycle
 * \param[in] callback a routine that will receive IVSM module-level
 *                     event indications (see \ref SXM_IVSM_EVENT_CALLBACK
 *                     description)
 * \param[in] debugLevel the debug level for the IVSM module (refer to the section
 *                       "Debug Levels" in SX-9845-0339 - Core Design Guide)
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE SDK is not started or IVSM service is already started
 * \retval SXM_E_INVAL Invalid parameter
 * \retval SXM_E_FAULT NULL callback parameter
 * \retval SXM_E_NOMEM Memory allocation failed
 * \retval SXM_E_PIPE No radio device
 * \retval SXM_E_ERROR General error
 * \retval SXM_E_THREAD Thread creation failed
 * \retval SXM_E_UNSUPPORTED IVSM is not supported by the Module
 *
 ******************************************************************************/
SXESDK_API int sxm_ivsm_start(SXMIVSMSubsType subscriptionType,
                              BOOL newStart,
                              SXM_IVSM_EVENT_CALLBACK callback,
                              int debugLevel)
{
    int rc;
    SXMStatus sdk_status;
    SXMStatus lli_status = {SXM_SERVICE_OK, SXM_SUBS_FULL};

    LOCK(apimutex);
    ENTER_START_API(debugLevel, "subscriptionType: %d, newStart: %d,"
                    " callback: %p, debugLevel: %d",
                    subscriptionType, newStart, callback, debugLevel);

    sxm_sdk_status(&sdk_status);
    sxm_sxi_status(&lli_status);

    if (status.service != SXM_SERVICE_STOPPED)
    {
        ERROR_API("Already started");
        rc = SXM_E_STATE;
    }
    else if ((sdk_status.service != SXM_SERVICE_OK) ||
             (lli_status.service != SXM_SERVICE_OK))
    {
        ERROR_API("SDK or link are not initialized");
        rc = SXM_E_STATE;
    }
    else if (subscriptionType > SXM_IVSM_SUBS_TYPE_ALL)
    {
        ERROR_API("Invalid subscriptionType: %d",
                  subscriptionType);
        rc = SXM_E_INVAL;
    }
    else if (callback == NULL)
    {
        ERROR_API("Callback is not specified");
        rc = SXM_E_FAULT;
    }
    else if ((rc = sxm_ivsm_verify_sxi_version()) != SXM_E_OK)
    {
        ERROR_API("SXi version verification failed");
    }
    else if ((service = (IvsmService *)sxe_calloc(1, sizeof(IvsmService))) == NULL)
    {
        ERROR_API("Failed to allocate service object");
        rc = SXM_E_NOMEM;
    }
    else
    {
        /* Init the IVSM service object */
        service->ds.debug_level = (uint)debugLevel;
        service->ds.status = &status;
        service->ds.substate_mutex = &apimutex;
        service->ds.maxau = IVSM_AU_SIZE_MAX;
        service->ds.minau = CRC_BYTELEN + 1; /* CRC + PVN + CARID */
        service->ds.report = sxm_ivsm_report_up;
        service->ds.complete = sxm_ivsm_complete_au;
        service->ds.iom.pFunc = &ivsm_save_data;
        service->ds.iom.tQuota = sizeof(IvsmCycleData);
        service->ds.dsis[0].dsi = IVSM_DSI;
        BITSALL(service->ds.dsis[0].filter);
        strcpy(service->ds.service, IVSM_SERVICE_NAME);
        service->callback = callback;
        service->supportedSubsType = subscriptionType;
        service->newStart = newStart;

        switch (0) { default: {

            if (SXM_EPAL_OK != sxm_mutex_init(&service->serviceMutex, SXM_MUTEX_TYPE_REGULAR))
            {
                ERROR_API("Failed to init service mutex");
                rc = SXM_E_ERROR;
                break;
            }

            rc = sxm_ivsm_protocol_start(service);
            if (SXM_E_OK != rc)
            {
                sxm_mutex_destroy(&service->serviceMutex);
                break;
            }

            rc = sxm_ivsm_lli_start(service);
            if (SXM_E_OK != rc)
            {
                ERROR_API("Failed to start service");
                sxm_ivsm_protocol_stop();
                sxm_mutex_destroy(&service->serviceMutex);
                break;
            }
        }}

        if (SXM_E_OK != rc)
        {
            sxe_free(service);
            service = NULL;
        }
    }

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * This function removes the engine-cycle file.
 *
 * \retval SXM_E_OK     Request accepted.
 * \retval SXM_E_STATE  Service is active.
 * \retval SXM_E_NOENT  Cycle file does not exist
 *
 * \note  If the service is inactive, the cycle file is removed if it exists.
 *
 ********************************************************************************/
SXESDK_API int sxm_ivsm_cfile_clean(void) {

    int rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("");

    // service must be inactive, otherwise return "state" error
    if (status.service != SXM_SERVICE_STOPPED) {
        rc = SXM_E_STATE;
    }
    else {
        // remove the cycle file
        rc = sxm_file_remove('T', IVSM_SERVICE_NAME, IVSM_CYCLE_FILE_NAME);
        if (rc == -1) {
            rc = SXM_E_NOENT;
        }
        else {
            rc = SXM_E_OK;
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * This function passes the current state and subscription status of the service
 * to the OEM developer.
 *
 * First validate the provided pointer. If it is good then populate it with the
 * current status information. Possible values are shown in sxm_common.h
 *
 * \param[out] pStatus pointer to the status structure
 *
 * \return SXe error code
 * \retval SXM_E_OK the status structure SXMStatus
 *                  has been successfully updated
 * \retval SXM_E_FAULT NULL pStatus parameter
 *
 ******************************************************************************/
SXESDK_API int sxm_ivsm_status(SXMStatus *pStatus)
{
    int rc;

    if (NULL != pStatus)
    {
        LOCK(apimutex);
        *pStatus = status;
        UNLOCK(apimutex);
        rc = SXM_E_OK;
    }
    else
    {
        rc = SXM_E_FAULT;
    }

    return rc;
}

/***************************************************************************//**
 *
 * This function stops the IVSM service and releases all allocated resources.
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Service has not been started
 * \retval SXM_E_BUSY Attempt to stop the service from its own callback
 *
 ******************************************************************************/
SXESDK_API int sxm_ivsm_stop(void)
{
    int rc;
    uint debugLevel = DEBUG_VAR;

    UNUSED_VAR(debugLevel);

    LOCK(apimutex);
    ENTER_API("");

    if (SXM_SERVICE_OK != status.service)
    {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else
    {
        status.service = SXM_SERVICE_STOPPING;
        UNLOCK(apimutex);
        rc = sxm_ivsm_lli_stop();
        LOCK(apimutex);
        if (SXM_E_OK == rc)
        {
            sxm_ivsm_protocol_stop();
            sxm_mutex_destroy(&service->serviceMutex);

            sxe_free(service);
            service = NULL;

            /* Service is stopped */
            status.service = SXM_SERVICE_STOPPED;
            status.substate = SXM_SUBS_UNKNOWN;
        }
        else
        {
            status.service = SXM_SERVICE_OK;
        }
    }

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * This function establishes the callback routine which shall be called
 * whenever IVSM data is updated.
 * Reported update type is specified by requestedUpdateMask parameter.
 *
 * \param[in] requestedUpdateMask bitmask combination of SXM_IVSM_UPDATE_TYPE_...
 * \param[in] callback callback function called on IVSM data update
 *                     (can be NULL to disable update notification)
 * \param[in] usercx a pointer to a data provided by caller
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Service has not been started
 * \retval SXM_E_INVAL Invalid requestedUpdateMask parameter
 * \retval SXM_E_FAULT NULL callback parameter
 *
 ******************************************************************************/
SXESDK_API int sxm_ivsm_request(byte requestedUpdateMask,
                                IVSM_UPDATE_CALLBACK callback,
                                ptr usercx)
{
    int rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("requestedUpdateMask: 0x%X, callback: %p, usercx: %p",
              requestedUpdateMask, callback, usercx);

    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    else if (SXM_IVSM_UPDATE_TYPE_NONE == requestedUpdateMask)
    {
        LOCK(service->serviceMutex);
        service->requestedUpdateMask = SXM_IVSM_UPDATE_TYPE_NONE;
        UNLOCK(service->serviceMutex);
    }
    else if (0 == (SXM_IVSM_UPDATE_TYPE_ALL & requestedUpdateMask))
    {
        rc = SXM_E_INVAL;
    }
    else if (NULL == callback)
    {
        rc = SXM_E_FAULT;
    }
    else
    {
        LOCK(service->serviceMutex);

        service->pUpdateArg = usercx;
        service->updateCallback = callback;
        service->requestedUpdateMask = requestedUpdateMask;

        UNLOCK(service->serviceMutex);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * Extracts IVSM assignment information
 *
 * \param[out] pRetInfo a pointer to a SXMIVSMAssignmentInfo structure
 *                      which is filled in by the call.
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE IVSM Service has not been started
 * \retval SXM_E_FAULT NULL parameter
 * \retval SXM_E_NOENT No IVSM assignment has been received yet
 *                     or IVSM ID info is unavailable
 *
 ******************************************************************************/
SXESDK_API int sxm_ivsm_get_assignment_info(SXMIVSMAssignmentInfo *pRetInfo)
{
    int rc;

    LOCK(apimutex);
    ENTER_API("pRetInfo: %p", pRetInfo);

    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    else if (NULL == pRetInfo)
    {
        rc = SXM_E_FAULT;
    }
    else
    {
       rc = sxm_ivsm_protocol_get_assignment(pRetInfo);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * Extracts an IVSM message to display
 *
 * \param[in] type IVSM message display type
 * \param[out] pRetMsg a pointer to a SXMIVSMMessage structure
 *                     which is filled in by the call. Can be NULL for checking
 *                     of the message availability without actual extraction.
 * \param[out] pRetLogo a pointer to a SXMIVSMAudioClipData structure
 *                      which is filled in by the call.
 *                      Can be NULL if Audio Logo is not required.
 * \param[out] pRetClip a pointer to a SXMIVSMAudioClipData structure
 *                      which is filled in by the call.
 *                      Can be NULL if Audio Clip is not required.
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Service has not been started
 * \retval SXM_E_INVAL Invalid parameter
 * \retval SXM_E_NOENT There is no message to display
 *
 ******************************************************************************/
SXESDK_API int sxm_ivsm_extract_message(SXMIVSMMessageDisplayType type,
                                        SXMIVSMMessage *pRetMsg,
                                        SXMIVSMAudioLogo *pRetLogo,
                                        SXMIVSMAudioClip *pRetClip)
{
    int rc;

    LOCK(apimutex);
    ENTER_API("type: %d, pRetMsg: %p, pRetLogo: %p, pRetClip: %p",
              type, pRetMsg, pRetLogo, pRetClip);

    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    else
    {
       rc = sxm_ivsm_protocol_extract(type, pRetMsg, pRetLogo, pRetClip);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * Reports acknowledgement for a specified IVSM message.
 * Note: Message having MTYPE=SXM_IVSM_MTYPE_TRIAL_WELCOME is always acknowledged
         with SXM_IVSM_ACK_HIDE ack type (ackType argument is ignored).
 *
 * \param[in] msgUid unique ID used to identify the message within the service
 * \param[in] ackType IVSM Message acknowledgment type
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Service has not been started
 * \retval SXM_E_INVAL Invalid msgUid parameter
 * \retval SXM_E_NOENT Currently available IVSM Message has been already acknowledged
 *                     or no IVSM Message is currently available
 *
 ******************************************************************************/
SXESDK_API int sxm_ivsm_acknowledge(uint msgUid, SXMIVSMAckType ackType)
{
    int rc;

    LOCK(apimutex);
    ENTER_API("msgUid: %u, ackType: %d", msgUid, ackType);

    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    else
    {
       rc = sxm_ivsm_protocol_acknowledge(msgUid, ackType);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * This function returns the type of acknowledgment for the currently
 * available IVSM message.
 * If the service is not started or if there is no available IVSM message,
 * the function returns SXM_IVSM_ACK_NONE.
 *
 * \retval SXM_IVSM_ACK_NONE Service is not started or currently available
 *                           IVSM message is not acknowledged
 *                           or there is no available IVSM message.
 * \retval SXM_IVSM_ACK_NORMAL Currently available IVSM Message
 *                             has been acknowledged with SXM_IVSM_ACK_NORMAL.
 * \retval SXM_IVSM_ACK_HIDE Currently available IVSM Message
 *                           has been acknowledged with SXM_IVSM_ACK_HIDE.
 *
 ******************************************************************************/
SXESDK_API SXMIVSMAckType sxm_ivsm_current_acknowledgment_type(void)
{
    SXMIVSMAckType ret = SXM_IVSM_ACK_NONE;

    LOCK(apimutex);
    ENTER_API("");

    if (SXM_SERVICE_OK == status.service)
    {
        ret = sxm_ivsm_protocol_get_saved_acknowledgment_type();
    }

    LEAVE_API("%d", ret);
    UNLOCK(apimutex);
    return ret;
}

/***************************************************************************//**
 *
 * This function retrieves appropriate integer configuration value
 * specified by param argument.
 *
 * \param[in] param parameter id
 * \param[out] pRet pointer to the returned value
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Service has not been started
 * \retval SXM_E_FAULT NULL pRet parameter
 * \retval SXM_E_INVAL Invalid parameter
 *
 ******************************************************************************/
SXESDK_API int sxm_ivsm_config_get_int_param(SXMIVSMCfgIntParam param, int *pRet)
{
    int rc;

    LOCK(apimutex);
    ENTER_API("param: %d, pRet: %p", param, pRet);

    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    else if (NULL == pRet)
    {
        rc = SXM_E_FAULT;
    }
    else
    {
       rc = sxm_ivsm_protocol_get_config_int_param(param, pRet);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * This function retrieves appropriate text configuration value
 * specified by param argument.
 *
 * \param[in] param parameter id
 * \param[out] pRet destination string buffer pointer
 * \param[in] dstBufSize destination buffer size
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Service has not been started
 * \retval SXM_E_FAULT NULL pDstBuf parameter
 * \retval SXM_E_INVAL Invalid parameter or insufficient destination buffer size
 * \retval SXM_E_NOENT Parameter has no default value
 *                     and it is not yet received from the broadcast
 *
 ******************************************************************************/
SXESDK_API int sxm_ivsm_config_get_text_param(SXMIVSMCfgTextParam param,
                                              char *pDstBuf, uint dstBufSize)
{
    int rc;

    LOCK(apimutex);
    ENTER_API("param: %d, pDstBuf: %p, dstBufSize: %u",
              param, pDstBuf, dstBufSize);

    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    else if (NULL == pDstBuf)
    {
        rc = SXM_E_FAULT;
    }
    else if (0 == dstBufSize)
    {
        rc = SXM_E_INVAL;
    }
    else
    {
       rc = sxm_ivsm_protocol_get_config_text_param(param, pDstBuf, dstBufSize);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * This function can be used to aid in debugging
 * by setting the desired debug level for the service.
 * This will enable Trace information.
 *
 * \param[in] debugLevel the debug level for the module
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Service has not been started
 *
 ******************************************************************************/
SXESDK_API int sxm_ivsm_set_debug(int debugLevel)
{
    int rc;

    LOCK(apimutex);

    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    else
    {
        service->ds.debug_level = (uint)debugLevel;
        DEBUG_API("debugLevel = %d", debugLevel);
        rc = SXM_E_OK;
    }

    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * This function reports the debug level for the service.
 *
 * \param[out] pDebugLevel returned debug level for the module
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Service has not been started
 * \retval SXM_E_FAULT NULL pDebugLevel parameter
 *
 ******************************************************************************/
int sxm_ivsm_get_debug(int *pDebugLevel)
{
    int rc;

    LOCK(apimutex);
    ENTER_API("pDebugLevel: %p", pDebugLevel);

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
        *pDebugLevel = (int)service->ds.debug_level;
        DEBUG_API("debugLevel: %d", *pDebugLevel);
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}
