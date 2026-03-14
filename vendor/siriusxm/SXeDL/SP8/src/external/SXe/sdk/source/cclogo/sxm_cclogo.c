/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_cclogo.c
 * \author David Franklin
 * \date 3/22/2016
 *
 * Implementation of the SXM SDK for Integrated Channel/Category Logo Service
 *
 ********************************************************************************/
         
#include <sxm_build.h>

#if (SXM_USE_CCLOGO)

#if SXM_USE_HQCCLOGO
#define DEBUG_TAG "hqcclogo"
#include "sxm_hqcclogo_internal.h"
#include "wbmd/sxm_wbmd_internal.h"
#define CUR_SERVICE_TYPE                HQCCLogoService
#define CUR_MSG_HANDLER                 sxm_hqcclogo_msg_handler
#define CUR_MAX_AU_SIZE                 SXM_HQCCLOGO_AU_SIZE_MAX
#define CUR_COPLETE_AU_FUNCT            sxm_hqcclogo_complete_au
#define CUR_CYCLE_DATA_STRUCT           hqccLogoCycleData
#define CUR_DSI                         SXM_HQCCLOGO_DSI
#define CUR_CFILE_COMMIT                sxm_hqcclogo_cfile_commit
#define CUR_SERVICE_NAME                SXM_HQCCLOGO_SERVICE_NAME
#define CUR_PROTOCOL_START_FUNCT        sxm_hqcclogo_protocol_start
#define CUR_PROTOCOL_STOP_FUNCT         sxm_hqcclogo_protocol_stop
#define CUR_SERVICE_NAME                SXM_HQCCLOGO_SERVICE_NAME 
#define CUR_CYLCLE_FILE_NAME            SXM_HQCCLOGO_CYCLE_FILE_NAME
#define CUR_PROTOCOL_VERSION            sxm_hqcclogo_protocol_get_version
#define CUR_PROTOCOL_RESET_VER          sxm_hqcclogo_protocol_reset_version
#define CUR_PROTOCOL_EXTRACT_IMG        sxm_hqlogo_protocol_extract_image
#define CUR_PROTOCOL_EXTRACT_IMG_BY_ID  sxm_hqlogo_protocol_extract_image_by_id
#define CUR_PROTOCOL_EXTRACT_ASSIGN     sxm_hqcclogo_protocol_extract_assignment
#define CUR_MAX_CH_ENTRIES              MAX_CHANNELS   
#define CUR_MAX_SCAT_ENTRIES            SXM_HQCCLOGO_SUPERCAT_MAX_ENTRIES
#define CUR_MAX_CAT_ENTRIES             SXM_HQCCLOGO_CAT_MAX_ENTRIES
#define CUR_CH_LOGO_ID_MAX              SXM_HQCCLOGO_CHAN_LOGOID_MAX    
#define CUR_SCAT_LOGO_ID_MAX            SXM_HQCCLOGO_SUPERCAT_LOGOID_MAX 
#define CUR_CAT_LOGO_ID_MAX             SXM_HQCCLOGO_CAT_LOGOID_MAX
#define CUR_VERSION_UPDATE              HQCCLOGO_VERSION_UPDATE
#define IS_LOGO_TYPE_VALID(type)        ((type == SXM_CCLOGO_CHANNEL_TABLE) || (type == SXM_CCLOGO_SUPER_CATEGORY_TABLE) || (type == SXM_CCLOGO_CATEGORY_TABLE))
#else
#define DEBUG_TAG "cclogo"
#include "sxm_cclogo_internal.h"
#include "wbmd/sxm_wbmd_internal.h"
#define CUR_SERVICE_TYPE                CCLogoService
#define CUR_MSG_HANDLER                 sxm_cclogo_msg_handler
#define CUR_MAX_AU_SIZE                 SXM_CCLOGO_AU_SIZE_MAX
#define CUR_COPLETE_AU_FUNCT            sxm_cclogo_complete_au
#define CUR_CYCLE_DATA_STRUCT           ccLogoCycleData
#define CUR_DSI                         SXM_CCLOGO_DSI_CLASS_A
#define CUR_CFILE_COMMIT                sxm_cclogo_cfile_commit
#define CUR_SERVICE_NAME                SXM_CCLOGO_SERVICE_NAME
#define CUR_PROTOCOL_START_FUNCT        sxm_cclogo_protocol_start
#define CUR_PROTOCOL_STOP_FUNCT         sxm_cclogo_protocol_stop
#define CUR_SERVICE_NAME                SXM_CCLOGO_SERVICE_NAME 
#define CUR_CYLCLE_FILE_NAME            SXM_CCLOGO_CYCLE_FILE_NAME
#define CUR_PROTOCOL_VERSION            sxm_cclogo_protocol_get_version
#define CUR_PROTOCOL_RESET_VER          sxm_cclogo_protocol_reset_version
#define CUR_PROTOCOL_EXTRACT_IMG        sxm_logo_protocol_extract_image
#define CUR_PROTOCOL_EXTRACT_IMG_BY_ID  sxm_logo_protocol_extract_image_by_id
#define CUR_PROTOCOL_EXTRACT_ASSIGN     sxm_cclogo_protocol_extract_assignment
#define CUR_MAX_CH_ENTRIES              SXM_CCLOGO_CHAN_MAX_ENTRIES
#define CUR_MAX_SCAT_ENTRIES            SXM_CCLOGO_SUPERCAT_MAX_ENTRIES
#define CUR_MAX_CAT_ENTRIES             SXM_CCLOGO_CAT_MAX_ENTRIES
#define CUR_CH_LOGO_ID_MAX              SXM_CCLOGO_CHAN_LOGOID_MAX    
#define CUR_SCAT_LOGO_ID_MAX            SXM_CCLOGO_SUPERCAT_LOGOID_MAX 
#define CUR_CAT_LOGO_ID_MAX             SXM_CCLOGO_CAT_LOGOID_MAX
#define CUR_VERSION_UPDATE              CCLOGO_VERSION_UPDATE
#define IS_LOGO_TYPE_VALID(type)        (type <= (SXM_CCLOGO_MAX_TABLE_SIZE - SXM_CCLOGO_OFFSET_ASSIGNMENT_ID))

#endif


/** Status indicates if the service is running, and if
    the service is Subscribed. **/
static SXMStatus status = {SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN};

/** A pointer to the service structure for CCLogo. **/
static CUR_SERVICE_TYPE *service = NULL;

/** A mutex used to ensure serial execution of the Service commands. **/
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;

/** Forward declaration **/
static INT32 cclogo_save_data(SXMIOStat *pStat, void *pArg);

/***************************************************************************//**
 * This function calls the defined callback function for the
 * function sxm_cclogo_start.
 *
 * \param[in] type      Item passed to the callback function.
 * \param[in] param     Item passed to the callback function.
 * \param[in] dsuser    Optional, not used here.
 *
 ******************************************************************************/
static void sxm_cclogo_report_up(int type, int param, ptr dsuser) {

    UNUSED_VAR(dsuser);

    CALLB_API("(type: %d, param: %d, dsuser: %p)", type, param, dsuser);

    if (service->callback)
        service->callback(type, param);
}

/************************************************************************
 *                                                                      *
 *            Module-Level operations                                   *
 *            =======================                                   *
 *                                                                      *
 *    start                                                             *
 *    status                                                            *
 *    stop                                                              *
 *                                                                      *
 ************************************************************************/
/***************************************************************************//**
 *
 * The start routine starts the channel logo service.
 *
 * For the service to start successfully, the service must be currently inactive,
 * the SXM SDK must have been started. The Engine-cycle file
 * (cycle file for short) may or may not be present at the time the service
 * is started.  The cycle file retains the OTA database which may be rebuilt
 * from the broadcast if it is not available (or corrupted) when the service 
 * s started.  After a successful return from the start() function, the service
 * is actively receiving the broadcast protocol messages, but it is not until
 * the application invokes the request() function that the OTA database is updated.
 * A valid callback argument (non-NULL) must be specified or the service will not
 * start and an error will be returned.  Note that this callback is for reporting service
 * level status, and as such, is unrelated to the notification callback which is
 * registered by the sxm_cclogo_request routine.
 *
 * \param[in] callback      A routine that will receive IGS service event indications.
 * \param[in] debugLevel    The debug level for the IGS service.
 *
 * \retval SXM_E_OK         Service is available.
 * \retval SXM_E_STATE      Service is already running or SDK is not started.
 * \retval SXM_E_NOMEM      Memory could not be allocated for the service.
 * \retval SXM_E_PIPE       Failed due to Low Level Interface Pipe error or failed to create cycle file.
 * \retval SXM_E_FAULT      NULL callback argument.
 * \retval SXM_E_THREAD     Thread creation failed.
 * \retval  SXM_E_RESOURCE  Message queue creation failed.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_cclogo_start(void(*callback)(int, int), int debugLevel) {

    int rc;

    SXMStatus sdk_status;
    SXMStatus wbmd_status;
    SXMStatus link_status;

    int state;

    /* serialize this API */
    LOCK(apimutex);
    ENTER_START_API(debugLevel, "callback: %p, debugLevel: %d", callback, debugLevel);

    /* service can only be started from stopped or error state */
    state = status.service;
    if  (state != SXM_SERVICE_STOPPED) {
        ERROR_API("Not startable (state=%d)", state);
        LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(SXM_E_STATE));
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    switch (0) { default: {
        /* the SDK must be OK, otherwise return "state" error */
        sxm_sdk_status(&sdk_status);
        if (sdk_status.service != SXM_SERVICE_OK) {
            ERROR_API("SDK not started");
            rc = SXM_E_STATE;
            break;
        }

        /* the SXi Link must be OK, otherwise return "state" error */
        sxm_sxi_status(&link_status);
        if (link_status.service != SXM_SERVICE_OK) {
            ERROR_API("SXi not started");
            rc = SXM_E_STATE;
            break;
        }

        /* design decision for now is that the channel-category logo data services 
        and background category image data service is part of the WBMD feature set. 
        Therefore, WBMD complier switch controls whether these data services 
        are enabled or disabled. */
#if (SXM_USE_WBMD  == 0)
        rc = SXM_E_STATE;
        break;
#else
        /* the WBMD must be OK, otherwise return "state" error */
        sxm_wbmd_status(&wbmd_status);
        if (wbmd_status.service != SXM_SERVICE_OK) {
            ERROR_API("WBMD not started");
            rc = SXM_E_STATE;
            break;
        }
#endif

        /* callback must not be NULL */
        if (callback == NULL) {
            ERROR_API("NULL callback");
            rc = SXM_E_FAULT;
            break;
        }
        /* allocate and zero the service structure */
        if ((service = (CUR_SERVICE_TYPE *)sxe_calloc(1, sizeof(CUR_SERVICE_TYPE))) == NULL) {
            ERROR_API("CCLogoService allocation failed");
            rc = SXM_E_NOMEM;
            break;
        }

        /* create data protection mutex */
        if (sxm_mutex_init(&service->service_mutex, SXM_MUTEX_TYPE_REGULAR) != SXM_EPAL_OK) {
            ERROR_API("Failed to init data mutex");
            rc =  SXM_E_RESOURCE;
            break;
        }

        if (sxm_mutex_init(&service->request_mutex, SXM_MUTEX_TYPE_RECURSIVE) != SXM_EPAL_OK) {
            sxm_mutex_destroy(&service->service_mutex);
            ERROR_API("Failed to init request mutex");
            rc = SXM_E_RESOURCE;
            break;
        }

        /* set the debug level */
        service->ds.debug_level = (uint)debugLevel;

        service->ds.status = &status;
        service->ds.substate_mutex = &apimutex;
        service->callback = callback;
        service->ds.queue_callback = &CUR_MSG_HANDLER;

        /* create the channel and category logo object */
        service->ds.maxau = CUR_MAX_AU_SIZE;
        service->ds.minau = CRC_BYTELEN + 1; /* CRC + PVN + CARID */
        service->ds.report = &sxm_cclogo_report_up;
        service->ds.complete = &CUR_COPLETE_AU_FUNCT;
        service->ds.iom.pFunc = &cclogo_save_data;
        service->ds.iom.tQuota = sizeof(CUR_CYCLE_DATA_STRUCT);
        service->ds.dsis[0].dsi = CUR_DSI;
        BITSALL(service->ds.dsis[0].filter);
#if (!(SXM_USE_HQCCLOGO))
        /*  only enable second DSI for class B receiver */
        if (sxm_wbmd_get_receiver_class_control() == SXM_SDK_RECEIVER_CLASS_B) {
            service->ds.dsis[1].dsi = SXM_CCLOGO_DSI_CLASS_B;
            BITSALL(service->ds.dsis[1].filter);
        }
#endif

        strncpy(service->ds.service, CUR_SERVICE_NAME, sizeof(service->ds.service) - 1);

        /* if protocol starts,..start the lli */
        rc = CUR_PROTOCOL_START_FUNCT(service);
        if (rc != SXM_E_OK) {
            ERROR_API("Protocol start failed (rc=%d)", rc);
            CUR_PROTOCOL_STOP_FUNCT(service);
            sxm_mutex_destroy(&service->request_mutex);
            sxm_mutex_destroy(&service->service_mutex);
            break;
        }
        rc = sxm_cclogo_lli_start(service);
        if (rc != SXM_E_OK) {
            ERROR_API("LLI start failed (rc=%d)", rc);
            CUR_PROTOCOL_STOP_FUNCT(service);
            sxm_mutex_destroy(&service->request_mutex);
            sxm_mutex_destroy(&service->service_mutex);
            break;
        }
    }};

    if (rc != SXM_E_OK) {
        if (service != NULL) {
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
SXESDK_API INT32 sxm_cclogo_cfile_clean(void) {

    INT32 rc = SXM_E_OK;

    // trace
    ENTER_API("");

    // serialize this API
    LOCK(apimutex);

    // service must be inactive, otherwise return "state" error
    if (status.service != SXM_SERVICE_STOPPED) {
        rc = SXM_E_STATE;
    }
    else {
        // remove the cycle file
        rc = sxm_file_remove('T', CUR_SERVICE_NAME, CUR_CYLCLE_FILE_NAME);
        if (rc == -1) {
            rc = SXM_E_NOENT;
        }
        else {
            rc = SXM_E_OK;
        }
    }
    UNLOCK(apimutex);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Gets the service status
 * 
 * This function passes the current state and subscription status of the service 
 * to the OEM developer.
 * First validate the provided pointer. If it is good then populate it with the
 * current status information. Possible values are shown in sxm_common.h
 * 
 * \param[out] ret   SXMStatus pointer - provided by the developer. This structure is filled
 *                   with the service system level and substate level states.
 *
 * \retval SXM_E_OK     Operation completed successfully.
 * \retval SXM_E_FAULT  NULL parameter passed to the function.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_cclogo_status(SXMStatus *ret) {
    INT32 rc;

    if (ret != NULL) {
        /* fill the caller-supplied memory with the current status */
        LOCK(apimutex);
        *ret = status;
        UNLOCK(apimutex);
        rc = SXM_E_OK;
    }
    else {
        rc = SXM_E_FAULT;
    }
    return rc;
}

/**********************************************************************//**
 *
 * \brief Reports the current version of the selected Assignment Table.
 *
 * This function finds the current version number for the given type
 * of Assignment Table (SXM_CCLOGO_CHANNEL_TABLE, SXM_CCLOGO_SUPER_CATEGORY_TABLE,
 * SXM_CCLOGO_CATEGORY_TABLE), if a current valid table exists.
 *
 * \param[in] type      The Logo type:  SXM_CCLOGO_CHANNEL_TABLE, 
 *                                      SXM_CCLOGO_SUPER_CATEGORY_TABLE,
 *                                      SXM_CCLOGO_CATEGORY_TABLE
 * \param[out] pVersion  A place holder for the DB version.
 *
 * \retval SXM_E_OK     Version was provided.
 * \retval SXM_E_INVAL  Invalid Table type passed in.
 * \retval SXM_E_FAULT  NULL pointer passed in.
 * \retval SXM_E_STATE  The service has not been started.
 * \retval SXM_E_NOENT  No valid Version was found.
 *
 ************************************************************************/
SXESDK_API INT32 sxm_cclogo_get_version(UINT8 type, uint *pVersion) {
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("type: %u, pVersion: %p", type, pVersion);

    do {
        /* validate inputs */
        if (!IS_LOGO_TYPE_VALID(type)) {
            ERROR_API("Invalid type: %u", type);
            rc = SXM_E_INVAL;
            break;
        }

        if (NULL == pVersion) {
            ERROR_API("NULL pVersion");
            rc = SXM_E_FAULT;
            break;
        }

        /* make sure service running */
        if (status.service != SXM_SERVICE_OK) {
            ERROR_API("Not started");
            rc = SXM_E_STATE;
            break;
        }

        *pVersion = 0;
        /* return database version */
        rc = CUR_PROTOCOL_VERSION(type, pVersion);
        DEBUG_API("Table = %d, version=%d", type, *pVersion);

    } while (0);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/**********************************************************************//**
 *
 * \brief Resets the Assignment Table to it's default state.
 *
 * This function sets all Assignment Tables (SXM_CCLOGO_CHANNEL_TABLE, 
 * SXM_CCLOGO_SUPER_CATEGORY_TABLE, SXM_CCLOGO_CATEGORY_TABLE) to Invalid. 
 * This returns the service to it's original default state, showing default
 * images only, until the Version of Version Tables (part of the Integrated
 * Metadata Service) is updated.
 *
 * Note: This function should be used to meet the Channel and Category
 * Logo Protocol requirement to revert to Default logos if the receiver
 * has not been turned on for more than 90 days.
 *
 * \param  None
 *
 * \retval SXM_E_OK     Reset provided.
 * \retval SXM_E_STATE  The service has not been started.
 *
 ************************************************************************/
SXESDK_API INT32 sxm_cclogo_reset_version_table(void) {
    INT32 rc = SXM_E_OK;
    LOCK(apimutex);
    ENTER_API("");

    do {
        /* make sure service running */
        if (status.service != SXM_SERVICE_OK) {
            ERROR_API("Not started");
            rc = SXM_E_STATE;
            break;
        }

        /* return database version */
        rc = CUR_PROTOCOL_RESET_VER();
    } while (0);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Stops the Channel/Category Logo service
 * 
 * This function stops the Channel/Category Logo service and cleans up memory.
 *
 * \retval SXM_E_OK     Service stopped successfully.
 * \retval SXM_E_BUSY   Attempt to stop the service from its own callback thread.
 * \retval SXM_E_STATE  Service already stopped.
 * \retval SXM_E_FAULT  NULL pointer for service encountered.
 * \retval SXM_E_PIPE   Unable to commit C-File or error writing SXi data to file system.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_cclogo_stop(void) {
    INT32 rc;
    uint debugLevel = DEBUG_VAR;

    UNUSED_VAR(debugLevel);

    LOCK(apimutex);
    ENTER_API("");

    do {
        /* if service already stopped then there is nothing to do */
        if  (status.service != SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
            ERROR_API("service not running (rc=%d)", rc);
            break;
        }
        /* stop the service protocol and low level interface and free memory */
        status.service = SXM_SERVICE_STOPPING;
        UNLOCK(apimutex);
        rc = sxm_cclogo_lli_stop(service);
        LOCK(apimutex);
        if (rc != SXM_E_OK) {
            ERROR_API("LLI stop failed (rc=%d)", rc);
            status.service = SXM_SERVICE_OK;
            break;
        }
        rc = CUR_PROTOCOL_STOP_FUNCT(service);
        if (rc != SXM_E_OK) {
            ERROR_API("Protocol stop failed (rc=%d)", rc);
            break;
        }
        sxm_mutex_destroy(&service->request_mutex);
        sxm_mutex_destroy(&(service->service_mutex));
        sxe_free(service);
        service = NULL;

        /* service is stopped */
        status.service = SXM_SERVICE_STOPPED;
        status.substate = SXM_SUBS_UNKNOWN;
    } while (0);

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Sets up a service request
 * 
 * This function sets up a callback function for the service. 
 * No user interaction is required once the service has started. The callback is 
 * defined by the developer.
 *
 * \param[in] request       The OEM Developer provided callback function for this service.
 * \param[in] usercx        Pointer to user-provided memory from the OEM developer. 
 *
 * \retval SXM_E_OK     Callback set up correctly.
 * \retval SXM_E_STATE  Service is not running.
 * \retval SXM_E_FAULT  Invalid filter.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_cclogo_request(SXMCCLogoRequestCallback request, ptr usercx) {
    SXMResultCode rc;

    LOCK(apimutex);
    ENTER_API("callback: %p, usercx: %p", request, usercx);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else if (request == NULL) {
        ERROR_API("NULL request");
        rc = SXM_E_FAULT;
    }
    else {
        LOCK(service->request_mutex);
        service->request = request;
        service->usercx = usercx;
        UNLOCK(service->request_mutex);
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extracts a image
 * 
 * This function handles finding a SXM Channel Logo image for the requested ID.
 *
 * \param[in] type      Indicates the image type: SXM_CCLOGO_CHANNEL_TABLE, 
 *                                                SXM_CCLOGO_SUPER_CATEGORY_TABLE,
 *                                                SXM_CCLOGO_CATEGORY_TABLE.
 * \param[in] id        For a Channel Image, indicates the SXM SID being requested. For a Category
 *                      or Super Category, indicates the (Super)Cat number.
 * \param[in] bckgnd    Indicates whether the image being requested is dark background 
 *                      (SXM_CCLOGO_BCKGND_DARK) or light (SXM_CCLOGO_BCKGND_LIGHT).
 * \param[out] ret      Provided by the OEM developer as free space to copy the selected image into.
 *
 * \retval SXM_E_OK         Image found.
 * \retval SXM_E_FAULT      User-provided SXIImage memory is NULL.
 * \retval SXM_E_INVAL      Invalid input provided.
 * \retval SXM_E_STATE      Service is not running.
 * \retval SXM_E_NOENT      No image found.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_cclogo_extract_image(logoTypes type, UINT16 id, logoBckgndTypes bckgnd, ccLogoImage *ret) {
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("");

    /* service not running */
    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* invalid user memory passed in */
    else if (ret == NULL) {
        ERROR_API("NULL ret");
        rc = SXM_E_FAULT;
    }
#if SXM_USE_HQCCLOGO
    else if (!IS_LOGO_TYPE_VALID(type)) {
        ERROR_API("Invalid type: %u", type);
        rc = SXM_E_INVAL;
    }
#endif
    /* validate ID */
    else {
        switch (type) {
            case SXM_CCLOGO_CHANNEL_TABLE:
                if (id >= CUR_MAX_CH_ENTRIES) {
                    ERROR_API("Invalid CHANNEL_TABLE id: %u", id);
                    rc = SXM_E_INVAL;
                }
                break;
            case SXM_CCLOGO_SUPER_CATEGORY_TABLE:
                if (id >= CUR_MAX_SCAT_ENTRIES) {
                    ERROR_API("Invalid SUPER_CATEGORY_TABLE id: %u", id);
                    rc = SXM_E_INVAL;
                }
                break;
            case SXM_CCLOGO_CATEGORY_TABLE:
                if (id >= CUR_MAX_CAT_ENTRIES) {
                    ERROR_API("Invalid CATEGORY_TABLE id: %u", id);
                    rc = SXM_E_INVAL;
                }
                break;
            case SXM_CCLOGO_FALLBACK:
                /* only one valid ID for Fallback */
                if (id != 0) {
                    ERROR_API("Invalid FALLBACK id: %u", id);
                    rc = SXM_E_INVAL;
                }
                break;
            default:
                ERROR_API("Invalid Logo Type: %u", type);
                rc = SXM_E_INVAL;
                break;
        }
        /* if ID is invalid then return error */
        if (rc == SXM_E_OK) {
            /* invalid background */
            if (bckgnd > (SXM_CCLOGO_MAX_BCKGND_SIZE - 1)) {
                ERROR_API("Invalid bckgnd: %d", bckgnd);
                rc = SXM_E_INVAL;
            }
            else {
                rc = CUR_PROTOCOL_EXTRACT_IMG(type, id, bckgnd, ret);
            }
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extracts a image based on ID and Version.
 * 
 * This function handles finding a SXM Channel Logo image for the requested ID and Version.
 *
 * \param[in] type      Indicates the image type: SXM_CCLOGO_CHANNEL_TABLE,
 *                                                SXM_CCLOGO_SUPER_CATEGORY_TABLE,
 *                                                SXM_CCLOGO_CATEGORY_TABLE,
 *                                                SXM_CCLOGO_FALLBACK.
 * \param[in] id        Logo Image ID.
 * \param[in] bckgnd    Indicates whether the image being requested is dark background 
 *                      (SXM_CCLOGO_BCKGND_DARK) or light (SXM_CCLOGO_BCKGND_LIGHT).
 * \param[out] ret      Provided by the OEM developer as free space to copy the selected image into.
 *
 * \retval SXM_E_OK         Image found.
 * \retval SXM_E_FAULT      User-provided SXIImage memory is NULL.
 * \retval SXM_E_INVAL      Invalid input provided.
 * \retval SXM_E_STATE      Service is not running.
 * \retval SXM_E_NOENT      No image found.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_cclogo_extract_image_by_id(logoTypes type, UINT16 id, logoBckgndTypes bckgnd, UINT8 version, ccLogoImage *ret) {
    INT32 rc;

    LOCK(apimutex);
    ENTER_API("");

    /* service not running */
    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* invalid user memory passed in */
    else if (ret == NULL) {
        ERROR_API("NULL ret");
        rc = SXM_E_FAULT;
    }
    /* invalid image type */
    else if (type > (SXM_CCLOGO_MAX_TABLE_SIZE - SXM_CCLOGO_OFFSET_TYPE_ID)) {
        ERROR_API("Invalid type: %u", type);
        rc = SXM_E_INVAL;
    }
    else {
        rc = SXM_E_OK;
        /* validate ID */
        switch (type) {
            case SXM_CCLOGO_CHANNEL_TABLE:
                if (id > CUR_CH_LOGO_ID_MAX) {
                    ERROR_API("Invalid CHANNEL LOGO ID: %u", id);
                    rc = SXM_E_INVAL;
                }
                break;
            case SXM_CCLOGO_SUPER_CATEGORY_TABLE:
                if (id > CUR_SCAT_LOGO_ID_MAX) {
                    ERROR_API("Invalid SUPER CATEGORY LOGO ID: %u", id);
                    rc = SXM_E_INVAL;
                }
                break;
            case SXM_CCLOGO_CATEGORY_TABLE:
                if (id > CUR_CAT_LOGO_ID_MAX) {
                    ERROR_API("Invalid CATEGORY LOGO ID: %u", id);
                    rc = SXM_E_INVAL;
                }
                break;
            case SXM_CCLOGO_FALLBACK:
                /* only one valid ID for Fallback */
                if (id != 0) {
                    ERROR_API("Invalid FALLBACK LOGO ID: %u", id);
                    rc = SXM_E_INVAL;
                }
                break;
            default:
                ERROR_API("Invalid Logo Type: %u", type);
                rc = SXM_E_INVAL;
                break;
        }
        /* if ID is invalid then return error */
        if (rc == SXM_E_OK) {
            /* invalid background */
            if (bckgnd > (SXM_CCLOGO_MAX_BCKGND_SIZE - 1)) {
                ERROR_API("Invalid bckgnd: %d", bckgnd);
                rc = SXM_E_INVAL;
            }
            else {
                rc = CUR_PROTOCOL_EXTRACT_IMG_BY_ID(type, id, bckgnd, version, ret);
            }
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}
    
/*********************************************************************//**
 *
 * This function allows the application to retrieve the Logo Assignment
 * Table, which contains all current ID's and Version Numbers for all
 * Channel, Category, and Super-Category logos.
 *
 * \param[out]          Application-provided memory for the Assignment Table copy.
 *
 * \retval SXM_E_OK     Extraction successful
 * \retval SXM_E_STATE  if service is not running
 * \retval SXM_E_FAULT  Application-provided memory is not valid
 *
 ************************************************************************/
SXESDK_API INT32 sxm_cclogo_extract_assignment_table(ccLogoAssignmentTable *ret) {
    INT32 rc = SXM_E_OK;

    ENTER_API("ret: %p", ret);

    do {
        /* service not running */
        if (status.service != SXM_SERVICE_OK) {
            ERROR_API("Not started");
            rc = SXM_E_STATE;
            break;
        }
        /* invalid user memory passed in */
        if (ret == NULL) {
            ERROR_API("NULL ret");
            rc = SXM_E_FAULT;
            break;
        }
        CUR_PROTOCOL_EXTRACT_ASSIGN(ret);
    } while (0);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

/************************************************************************
 *                                                                      *
 *            Engineering Layer                                         *
 *            =================                                         *
 *                                                                      *
 ************************************************************************/

/*********************************************************************//**
 *
 * This function allows the application to change the 
 * logging level on the cclogo module once it has been initialized.
 *
 *
 * \param[in]           debugLevel  Level of debugging desired.
 *
 * \retval SXM_E_OK     set debug successful
 * \retval SXM_E_STATE  if service is not running
 *
 ************************************************************************/
SXESDK_API INT32 sxm_cclogo_set_debug(int debugLevel)
{
    INT32 rc = SXM_E_OK;

    /* serialize this API */
    LOCK(apimutex);

    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    else
    {
        service->ds.debug_level = (uint)debugLevel;
        DEBUG_API("debugLevel=%d", debugLevel);
    }

    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 * 
 * \brief Gets debugging level
 * 
 * This function reports the debug level for the service, if it has been set.
 *
 * \param[out] pDebugLevel  Caller-provided pointer for the returned debug level.
 *
 * \retval SXM_E_OK     Debug Level found.
 * \retval SXM_E_STATE  Service is not running.
 * \retval SXM_E_FAULT  Caller-provided pointer is NULL.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_cclogo_get_debug(INT32 *pDebugLevel)
{
    INT32 rc;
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
        *pDebugLevel = (INT32)service->ds.debug_level;
        DEBUG_API("debugLevel: %d", *pDebugLevel);
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 * The routine flushes any cached cclogo service data required to be persisted over
 * power-cycles to the persisted file system such as non-volatile memory (NVM). 
 *
 * \param[in,out] pStat the I/O statistics to update
 * \param[in] pArg the callback argument
 *
 * \retval  SXM_E_OK     Data has been written to file system successfully.
 * \retval  SXM_E_STATE  Service data not available
 * \retval  SXM_E_PIPE   Error writing service data to file system
 *
 ********************************************************************************/
static INT32 cclogo_save_data(SXMIOStat *pStat, void *pArg) {
    INT32 rc;
    UNUSED_VAR(pArg);
    LOCK(service->service_mutex);
    rc = CUR_CFILE_COMMIT(pStat);
    UNLOCK(service->service_mutex);
    return rc;
}

/*********************************************************************//**
 *
 * This function allows the logo module to collect the version numbers
 * for the cc tables. 
 *
 *
 * \param[in]            SXM_WBMD_VER, version numbers  
 *
 * \retval  SXM_E_OK     Request to save data on stop is successful.
 * \retval  SXM_E_STATE  Service data not available
 *
************************************************************************/
INT32 sxm_cclogo_notify_version(SXM_WBMD_VER *pVer) {
    INT32 rc;

    rc = sxm_cclogo_lli_send(service, pVer, sizeof(*pVer), CUR_VERSION_UPDATE);
    if (rc != SXM_E_OK) {
        ERROR_API("Failed to send event %d (rc=%d)", CUR_VERSION_UPDATE, rc);
        rc = SXM_E_STATE;
    }
    return rc;
}
#endif /* #if (SXM_USE_CCLOGO) */
