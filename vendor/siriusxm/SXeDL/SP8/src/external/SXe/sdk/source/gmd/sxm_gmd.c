/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*****************************************************************************//**
 * \file sxm_gmd.c
 * \author David Franklin
 * \date 6/30/2016
 *
 * Implementation of the SiriusXM SDK for Global Metadata tables. This includes all
 * API's needed to implement using SXe.
 ********************************************************************************/

#include <sxm_build.h>

#if SXM_USE_GMD

#define DEBUG_TAG "gmd"
#include "sxm_gmd_internal.h"

 /*
 * Status indicates if the WBMD service is running, and if the service is Subscribed.
 */
static SXMStatus status = {SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN};
/*
 * A pointer to the service structure for Wide Band Metadata.
 */
static gmdService *service = NULL;

/*
 * A mutex used to ensure serial execution of the Service commands.
 */
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;

/*
 * Forward declarations
 */
static INT32 gmd_save_data(SXMIOStat *pStat, void *pArg);

#define DATA_LOCK() sxm_mutex_lock(&(service->service_mutex))
#define DATA_UNLOCK() sxm_mutex_unlock(&(service->service_mutex))

/******************************/
/*  CALLBACK FUNCTION         */
/******************************/
/* a function pointer passed into the GMD thread by an audio level 
thread. The GMD thread uses the function pointer to report back 
status or error conditions to the audio thread */
static void (*audio_callback)(int, int) = NULL;

/******************************/
/*  FUNCTION PROTOTYPES       */
/******************************/
INT32 sxm_gmd_notify_version(SXM_WBMD_VER *pVer);

/*******************************************************************************//**
 * This function calls the defined callback function for the function sxm_gmd_start.
 * The module-level callback is described in the “Error Detection and Reporting” section 
 * of the SX-9845-0340 Introduction Design Guide. 
 *
 * \param[in] type      Item passed to the callback function.
 * \param[in] param     Item passed to the callback function.
 * \param[in] dsuser    Optional, not used here.
 *
 ********************************************************************************/
static void sxm_gmd_report_up(int type, int param, ptr dsuser) {
    UNUSED_VAR(dsuser);
    
    CALLB_API("type: %d, param: %d, dsuser: %p", type, param, dsuser);

    service->callback(type, param);
}

/*******************************************************************************//**
 *
 * \brief Starts the SXM GMD (Global Meta Data) service
 *
 * First it checks to see if the service has already started. If not then it
 * initializes information about the WBMD service, then starts the SXM WBMD protocol
 * decoder and low level functions. When successful wide band metadata collection will start.
 * 
 * \param[in] callback      A callback function defined by the OEM developer to be called
 *                          when the service needs to report some information after a successful start.
 * \param[in] debugLevel    Set the service debug level. This should be set to 0 for release code.
 *
 * \retval SXM_E_OK         Start completed successfully.
 * \retval SXM_E_STATE      Service is already running, or SDK framework has not been initialized,
 *                          or Link has not been established.
 * \retval SXM_E_PIPE       Failed due to Low Level Interface Pipe error.
 * \retval SXM_E_FAULT      Service pointer is NULL.
 * \retval SXM_E_NOMEM      Memory could not be allocated for the service.
 * \retval SXM_E_NO_DB      Database does not exist.
 * \retval SXM_E_BAD_DB     Database is corrupt.
 * \retval SXM_E_THREAD     Failed due to error starting the wbmd thread.
 * \retval SXM_E_RESOURCE   Resource unavailable. For example, A queue creation or 
 *                          mutex initialization failure. Possible causes: service structure 
 *                          not initialized correctly, queue size is 0, 
 *                          not able to initialize the mutex/semaphore
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_gmd_start(void (*callback)(int, int), int debugLevel) {
    INT32 rc = SXM_E_OK;
    SXMStatus sxe_status;
    SXMStatus wbmd_status;

    LOCK(apimutex);
    ENTER_START_API(debugLevel,
                    "callback: %p, debugLevel: %d",
                    callback, debugLevel);

    do {
        if (callback == NULL) {
            ERROR_API("NULL callback");
            rc = SXM_E_FAULT;
            break;
        }
        /* the SDK must be OK, otherwise return "state" error */
        sxm_sdk_status(&sxe_status);
        if (sxe_status.service != SXM_SERVICE_OK) {
            ERROR_API("SDK not started");
            rc = SXM_E_STATE;
            break;
        }
        sxm_sxi_status(&sxe_status);
        if (sxe_status.service != SXM_SERVICE_OK) {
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

        /* before starting, verify service not already running and there is sufficient memory */
        if (status.service != SXM_SERVICE_STOPPED) {
            ERROR_API("Service already started");
            rc = SXM_E_STATE;
            break;
        }

        service = (gmdService *)sxe_calloc(1, sizeof(gmdService));
        if (service == NULL) {
            ERROR_API("Failed to allocate gmdService");
            rc = SXM_E_NOMEM;
            break;
        }
        /* initialize the debug level */
        service->ds.debug_level = (UINT32)debugLevel;

        /* initialize service and create the wbmd service object */
        service->ds.status = &status;
        service->ds.substate_mutex = &apimutex;
        service->callback = callback;
        service->ds.maxau = SXM_GMD_AU;
        service->ds.minau = CRC_BYTELEN + 1; /* CRC + PVN + CARID */
        service->ds.report = &sxm_gmd_report_up;
        service->ds.complete = &sxm_gmd_complete_au;
        service->ds.iom.pFunc = &gmd_save_data;
        service->ds.iom.tQuota = sizeof(gmdCycleData);
        service->ds.dsis[0].dsi = SXM_GMD_DSI;
        BITSALL(service->ds.dsis[0].filter);
        strncpy(service->ds.service, "gmd", sizeof(service->ds.service) - 1);

        rc = sxm_mutex_init(&service->service_mutex, SXM_MUTEX_TYPE_REGULAR);
        if (rc != SXM_EPAL_OK) {
            ERROR_API("Failed to init the mutex (errno=%d)", errno);
            sxe_free(service);
            service = NULL;
            rc = SXM_E_THREAD;
            break;
        }

        // Initialize message queue
        rc = sxm_mutex_init(&service->msgQueueMutex, SXM_MUTEX_TYPE_REGULAR);
        if (rc != SXM_EPAL_OK) {
            ERROR_API("Failed to init the queue mutex (errno=%d)", errno);
            sxm_mutex_destroy(&service->service_mutex);
            sxe_free(service);
            service = NULL;
            rc = SXM_E_THREAD;
            break;
        }
        rc = sxm_queue_create(&service->msgQueue, SXM_GMD_MSG_QUEUE_SIZE, &service->msgQueueMutex,
                              SXM_QUEUE_RESERVE_LEGACY, "gmd_msg_queue", &service->ds.debug_level);
        if (rc != SXM_E_OK) {
            sxm_mutex_destroy(&(service->msgQueueMutex));
            sxm_mutex_destroy(&service->service_mutex);
            ERROR_API("Failed to create queue (rc=%d)", rc);
            sxe_free(service);
            service = NULL;
            rc = SXM_E_RESOURCE;
            break;
        }

           /* start the  service protocol, if this is successful then start the
              low level interface as well, if either procedure fails then the appropriate
              error code will be returned */
           rc = sxm_gmd_protocol_start(service);
           if  (rc != SXM_E_OK) {
            sxm_queue_destroy(&service->msgQueue);
            sxm_mutex_destroy(&(service->msgQueueMutex));
            sxm_mutex_destroy(&service->service_mutex);
            ERROR_API("Protocol start failed (rc=%d)", rc);
            sxe_free(service);
            service = NULL;
            break;
        }

        /* inform the AUDIO thread that the GMD data service is started */
        sxm_gmd_invoke_audio_callback(GMD_EVENT_SERVICE_START);
        rc = sxm_gmd_lli_start(service);
        if (rc != SXM_E_OK) {
            ERROR_API("LLI start failed (rc=%d)", rc);
            sxm_gmd_invoke_audio_callback(GMD_EVENT_SERVICE_STOP);
            sxm_gmd_protocol_stop();
            sxm_queue_destroy(&service->msgQueue);
            sxm_mutex_destroy(&(service->msgQueueMutex));
            sxm_mutex_destroy(&service->service_mutex);
            sxe_free(service);
            service = NULL;
            break;
        }
    } while (0);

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
SXESDK_API INT32 sxm_gmd_cfile_clean(void) {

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
        rc = sxm_file_remove('T', SXM_GMD_SERVICE_NAME, GMD_CYCLE_FILE_NAME);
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
SXESDK_API INT32 sxm_gmd_status(SXMStatus *ret) {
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

/*****************************************************************************//**
 *
 * \brief returns the service status
 * 

 * \retval SXM_SERVICE_OK       GMD service is running
 * \retval SXM_SERVICE_STOPPED  GMD service is stopped
 * \retval SXM_SERVICE_STOPPING GMD service is stopping
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_gmd_service_status(void) {

    return status.service;
}

/*****************************************************************************//**
 *
 * \brief Stops the Global Metadata service
 * 
 * This function stops the service and cleans up memory.
 *
 * \retval SXM_E_OK     Service stopped successfully.
 * \retval SXM_E_BUSY   Attempt to stop the service from its own callback thread.
 * \retval SXM_E_STATE  Service already stopped.
 * \retval SXM_E_FAULT  NULL pointer for service encountered.
 * \retval SXM_E_PIPE   Unable to commit C-File or error writing SXi data to file system.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_gmd_stop(void) {
    INT32 rc;
    uint debugLevel = DEBUG_VAR;

    UNUSED_VAR(debugLevel);

    LOCK(apimutex);
    ENTER_API("");

    do {
        /* if service already stopped then there is nothing to do */
        if  (status.service != SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
            ERROR_API("Service not running");
            break;
        }
        /* stop the service protocol and low level interface and free memory */
        status.service = SXM_SERVICE_STOPPING;
        UNLOCK(apimutex);
        rc = sxm_gmd_lli_stop();
        if (rc != SXM_E_OK) {
            ERROR_API("LLI stop failed (rc=%d)", rc);
            status.service = SXM_SERVICE_OK;
            break;
        }
        rc = sxm_gmd_protocol_stop();
        if (rc != SXM_E_OK) {
            ERROR_API("Protocol stop failed (rc=%d)", rc);
            break;
        }
        LOCK(apimutex);
        sxm_queue_destroy(&service->msgQueue);
        sxm_mutex_destroy(&(service->msgQueueMutex));
        sxm_mutex_destroy(&(service->service_mutex));
        sxe_free(service);
        service = NULL;

        // service is stopped
        status.service = SXM_SERVICE_STOPPED;
        status.substate = SXM_SUBS_UNKNOWN;

        /* inform the audio thread the GMD task is stopping */
        sxm_gmd_invoke_audio_callback(GMD_EVENT_SERVICE_STOP);
    } while (0);

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*********************************************************************//**
 *
 * This function allows the audio thread to register a callback with the 
 * GMD service
 *
 *
 * \param[in] callback   audio callback function to register 
 *
 * \retval  SXM_E_OK     audio callback is register
 *
************************************************************************/
INT32 sxm_gmd_register_audio_callback(void (*callback)(int, int)) {
    
    audio_callback = callback;
    return SXM_E_OK;
}

/*********************************************************************//**
 *
 * This function invokes the audio callback to notify audio thread of 
 * GMD events. 
 *
 *
 * \param[in] gmd_event_param       audio callback function to register 
 *
 * \retval  SXM_E_OK     invoking of the callback was successful
 * \retval  SXM_E_FAULT  audio callback pointer is NULL
 *
************************************************************************/
INT32 sxm_gmd_invoke_audio_callback(INT32 gmd_event) {

    INT32 rc;

    if(audio_callback != NULL) {
        (*audio_callback)(SXM_CALLBACK_GMD, gmd_event);
        rc = SXM_E_OK;
    } else {
        rc = SXM_E_FAULT;
    }

    return rc;
}

/*********************************************************************//**
 *
 * This function allows the application to extract the league count
 * from the Global Metadata service table data
 *
 *
 * \param[out] pLeagueCnt  a pointer to return the count 
 *                         of leagues stored in the table
 *
 * \retval SXM_E_OK      league count returned successfully.
 * \retval SXM_E_FAULT   NULL pointer for output parameter encountered 
 * \retval SXM_E_STATE   Service data not available
 * \retval SXM_E_NOENT   No valid table exists, so no valid size 
 *
************************************************************************/
SXESDK_API INT32 sxm_gmd_league_count_extract(UINT32 *pLeagueCnt) {
    INT32 rc;

    ENTER_API("pLeagueCnt: %p", pLeagueCnt);

    /* Is the GMD service started ? */
    if( status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;
    /* Is the league count pointer non null ? */
    else if(pLeagueCnt == NULL)
        rc = SXM_E_FAULT;
    else {
        DATA_LOCK();
        if (service->pLeagueCurr) {
            *pLeagueCnt = service->pLeagueCurr->header.entcnt;
            rc = SXM_E_OK;
        }
        else
            rc = SXM_E_NOENT;
        DATA_UNLOCK();
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*********************************************************************//**
 *
 * This function allows the application to extract the league instance
 * for the given league identifier
 *
 *
 * \param[in] leagueId   league idenitfier
 * \param[out] pLeague   league instance
 *
 * \retval SXM_E_OK      league instance returned successfully. 
 * \retval SXM_E_FAULT   NULL pointer for output parameter encountered 
 * \retval SXM_E_STATE   Service data not available
 * \retval SXM_NO_ENT    No league instance available. 
 *
************************************************************************/
SXESDK_API INT32 sxm_gmd_league_extract(INT32 leagueId, SXMLeague *pLeague) {
    INT32 rc;
    INT32 i;
    SXMLeague *pLeague_i;

    ENTER_API("leagueId: %d, pLeague: %p", leagueId, pLeague);

    /* Is the GMD service started ? */
    if (status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;
    /* Is league instance pointer a valid pointer ? */
    else if(pLeague == NULL)
        rc = SXM_E_FAULT;
    else {
        /* accessing shared data */
        DATA_LOCK();

        rc = SXM_E_NOENT;

        /* Is there at least one league instance available ? */
        if(service->pLeagueCurr) {

            /* YES - collection of the sports league table is completed */
             /* search the sports league records for the given league ID */
            pLeague_i = service->pLeagueCurr->gmdLeague;

            for  (i = 0; i < service->pLeagueCurr->header.entcnt; i++, pLeague_i++) {
                /* Is the there a match in the league ID ? */
                if  (pLeague_i->id == leagueId) {
                    memcpy(pLeague,pLeague_i,sizeof(SXMLeague));
                    rc = SXM_E_OK;
                    break;
                }
            }
        }

        /* done accessing shared data */
        DATA_UNLOCK();
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*********************************************************************//**
 *
 * This function allows the application to extract the league instance
 * for the given league index
 *
 *
 * \param[in] ix         league index
 * \param[out] pLeague   league instance
 *
 * \retval SXM_E_OK      league instance returned successfully.
 * \retval SXM_E_FAULT   NULL pointer for output parameter encountered 
 * \retval SXM_E_STATE   Service data not available
 * \retval SXM_NO_ENT    No league instance available. 
 * \retval SXM_E_INVAL   league index is out of range
 *
************************************************************************/
SXESDK_API INT32 sxm_gmd_league_ix_extract(INT32 ix, SXMLeague *pLeague) {
    INT32 rc;

    ENTER_API("ix: %d, pLeague: %p", ix, pLeague);

    /* Is the GMD service started ? */
    if (status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;
    /* Is the league a valid pointer ? */
    else if(pLeague == NULL)
        rc = SXM_E_FAULT;
    else if (ix < 0)
        rc = SXM_E_INVAL;
     else {

          /* accessing shared data */
          DATA_LOCK();

          /* Is there at least one league instance available ? */
          if(service->pLeagueCurr) {
              if (ix >= service->pLeagueCurr->header.entcnt)
                  rc = SXM_E_INVAL;
              else {
                  /* get the league instance */
                   memcpy(pLeague, &(service->pLeagueCurr->gmdLeague[ix]),sizeof(SXMLeague));
                  rc = SXM_E_OK;
              }
          }
          else {
              /* no league table available */
              rc = SXM_E_NOENT;
         }

         /* done accessing shared data */
         DATA_UNLOCK();
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*********************************************************************//**
 *
 * This function allows the application to extract the league version
 * from the Global Metadata service table data
 *
 * \param[out] pVerLeague  pointer to get the league version.
 *
 * \retval SXM_E_OK      league version returned successfully.
 * \retval SXM_E_FAULT   NULL pointer for league version parameter encountered 
 * \retval SXM_E_STATE   Service data not available
 * \retval SXM_NO_ENT    No league version available. 
 *
************************************************************************/
SXESDK_API INT32 sxm_gmd_league_version_extract(INT32 *pVerLeague) {
   INT32 rc;

    ENTER_API("pVerLeague: %p", pVerLeague);

    /* Is the GMD service started ? */
    if (status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;
    /* Is the league version pointer non NULL ? */
    else if(pVerLeague == NULL)
        rc = SXM_E_FAULT;
    else {
       DATA_LOCK();
       rc = sxm_gmd_ver_league_extract(pVerLeague);
       DATA_UNLOCK();
   }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    /* status code  */
    return rc;
}

/*********************************************************************//**
 *
  * This function allows the application to determine if a given league 
 * identifier is valid
 *
 *
 * \param[in] leagueId   league idenitfier
 *
 * \retval SXM_E_OK      league instance returned successfully. 
 * \retval SXM_E_FAULT   NULL pointer for output parameter encountered 
 * \retval SXM_E_STATE   Service data not available
 * \retval SXM_NO_ENT    league id not found. 
 *
************************************************************************/
SXESDK_API INT32 sxm_gmd_league_id_valid(INT32 leagueId) {
    INT32 rc;
    INT32 i;
    SXMLeague *pLeague_i;

    ENTER_API("leagueId: %d", leagueId);

    /* Is the GMD service started ? */
    if (status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;
    else {
        /* accessing shared data */
        DATA_LOCK();

        rc = SXM_E_NOENT;

        /* Is there at least one league instance available ? */
        if(service->pLeagueCurr) {

            /* YES - collection of the sports league table is completed */
             /* search the sports league records for the given league ID */
            pLeague_i = service->pLeagueCurr->gmdLeague;

            for  (i = 0; i < service->pLeagueCurr->header.entcnt; i++, pLeague_i++) {
                /* Is the there a match in the league ID ? */
                if  (pLeague_i->id == leagueId) {
                    rc = SXM_E_OK;
                    break;
                }
            }
        }

        /* done accessing shared data */
        DATA_UNLOCK();
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*********************************************************************//**
 *
 * This function allows the application to extract the team count
 * from the Global Metadata service table data
 *
 *
 * \param[out] pTeamCnt   a pointer to return the count 
 *                         of teams stored in the table
 *
 * \retval SXM_E_OK      team count returned successfully.
 * \retval SXM_E_FAULT   NULL pointer for output parameter encountered 
 * \retval SXM_E_STATE   Service data not available
 * \retval SXM_E_NOENT   No valid table exists, so no valid size 
 *
************************************************************************/
SXESDK_API INT32 sxm_gmd_team_count_extract(INT32 *pTeamCnt) {
    INT32 rc;

    ENTER_API("pTeamCnt %p", pTeamCnt);

    /* Is the GMD service started ? */
    if( status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;
    /* Is the team count pointer non null ? */
    else if(pTeamCnt == NULL)
        rc = SXM_E_FAULT;
    else {
        DATA_LOCK();
        if (service->pTeamCurr) {
            *pTeamCnt = service->pTeamCurr->header.entcnt;
            rc = SXM_E_OK;
        }
        else
            rc = SXM_E_NOENT;
        DATA_UNLOCK();
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*********************************************************************//**
 *
 * This function allows the application to extract the team instance
 * for the given team identifier and league identifier
 *
 *
 * \param[in] teamId     team idenitfier
 * \param[in] leagueId   league idenitfier
 * \param[out] pLeague   team instance
 *
 * \retval SXM_E_OK      team instance returned successfully. 
 * \retval SXM_E_FAULT   NULL pointer for output parameter encountered 
 * \retval SXM_E_STATE   Service data not available
 * \retval SXM_NO_ENT    No team instance available. 
 *
************************************************************************/
SXESDK_API INT32 sxm_gmd_team_extract(INT32 teamId, INT32 leagueId, SXMTeam *pTeam) {
    INT32 rc;
    INT32 i;
    SXMTeam *pTeam_i;

    ENTER_API("teamId: %d, leagueId: %d, pTeam: %p", teamId, leagueId, pTeam);

    /* Is the GMD service started ? */
    if( status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;
    /* Is the team pointer a valid pointer */
    else if(pTeam == NULL)
        rc = SXM_E_FAULT;
    else {
        rc = SXM_E_NOENT;

        /* accessing shared data */
        DATA_LOCK();

        /* Is there at least one team instance available ? */
        if(service->pTeamCurr) {

            /* YES - collection of the sports team table is completed */
             /* search the sports team records for the given team ID and league ID */
            pTeam_i = service->pTeamCurr->gmdTeam;

            /* lets search for a given team */
            for  (i = 0; i < service->pTeamCurr->header.entcnt; i++, pTeam_i++) {

                /* Is there a match in the sports team ID ? */
                /* Is there a match in the sports league ID ? */
                if  ((pTeam_i->id == teamId) && (sxm_gmd_team_in_league(pTeam_i,leagueId)== SXM_E_OK)) {
                    
                    /* found the sports team in a given sports league */
                    memcpy(pTeam,pTeam_i,sizeof(SXMTeam));
                    rc = SXM_E_OK;
                    break;
                }
            }
        }

        /* done accessing shared data */
        DATA_UNLOCK();
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*********************************************************************//**
 *
 * This function allows the application to extract the team instance
 * for the given team index
 *
 *
 * \param[in] ix         team index
 * \param[out] pLeague   team instance
 *
 * \retval SXM_E_OK      team instance returned successfully.
 * \retval SXM_E_FAULT   NULL pointer for output parameter encountered 
 * \retval SXM_E_STATE   Service data not available
 * \retval SXM_NO_ENT    No team instance available. 
 * \retval SXM_E_INVAL   team index is out of range
 *
************************************************************************/
SXESDK_API INT32 sxm_gmd_team_ix_extract(INT32 ix, SXMTeam *pTeam) {
    INT32 rc;

    ENTER_API("ix: %d, pTeam: %p", ix, pTeam);

    /* Is the GMD service started ? */
    if( status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;
    /* Is team pointer non-null ?*/
    else if(pTeam == NULL)
        rc = SXM_E_FAULT;
    /* Is the array index within the correct range ? */
    else if (ix < 0)
        rc = SXM_E_INVAL;
    else {
         /* accessing shared data */
         DATA_LOCK();
        
         /* Is there at least one team instance available ? */
         if(service->pTeamCurr) {
             if (ix >= service->pTeamCurr->header.entcnt)
                 rc = SXM_E_NOENT;
             else {
                 /* get the team instance */
                  memcpy(pTeam,&(service->pTeamCurr->gmdTeam[ix]),sizeof(SXMTeam));
                 rc = SXM_E_OK;
             }
         }
         else {
             /* no team table available */
             rc = SXM_E_NOENT;
        }
         
        /* done accessing shared data */
        DATA_UNLOCK();

    }
    
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    /* return code */
    return rc;
    
}

/*********************************************************************//**
 *
 * This function allows the application to extract the team version
 * from the Global Metadata service table data
 *
 * \param[out] pVerTeam  pointer to get the team version.
 *
 * \retval SXM_E_OK      team version returned successfully.
 * \retval SXM_E_FAULT   NULL pointer for team version parameter encountered 
 * \retval SXM_E_STATE   Service data not available
 * \retval SXM_NO_ENT    No team version available. 
 *
************************************************************************/
SXESDK_API INT32 sxm_gmd_team_version_extract(INT32 *pVerTeam) {
    INT32 rc;

    ENTER_API("pVerTeam: %p", pVerTeam);

    /* Is the GMD service started ? */
    if( status.service != SXM_SERVICE_OK)
        rc =  SXM_E_STATE;
    /* Is the team version pointer non null ? */
    else if(pVerTeam == NULL)
        rc = SXM_E_FAULT;
    else {
        DATA_LOCK();
       rc = sxm_gmd_ver_team_extract(pVerTeam);
       DATA_UNLOCK();
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*********************************************************************//**
 *
 * This function allows the application to determine if a team is in 
 * a given league
 *
 * \param[in] pTeam      pointer to the team instance
 * \param[in] leagueId  league identifer 
 *
 * \retval SXM_E_OK      team instance in given league.
 * \retval SXM_E_NOENT   team league is NOT in the given league. 
 * \retval SXM_E_STATE   service not running. 
 * \retval SXM_E_FAULT   NULL pointer for team parameter encountered 
 *
************************************************************************/
SXESDK_API INT32 sxm_gmd_team_in_league(SXMTeam *pTeam, INT32 leagueId) {
    INT32 rc = SXM_E_NOENT;
    INT32 i, leagueCount;

    ENTER_API("pTeam: %p, leagueId: %d", pTeam, leagueId);

    /* Is the GMD service started ? */
    if( status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;
    /* Is the team version pointer non null ? */
    else if(pTeam == NULL)
        rc = SXM_E_FAULT;
    else {
        leagueCount = pTeam->cnt;
        for (i = 0; i < leagueCount; i++) {
            if (pTeam->sports[i] == leagueId) {
                rc = SXM_E_OK;
                break;
            }
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*********************************************************************//**
 *
 * This function allows the application to determine if a team is in 
 * a given league and the tier allows sport flash events
 *
 * \param[in] pTeam      pointer to the team instance
 * \param[in] pLeague    pointer to the league instance
 *
 * \retval SXM_E_OK      team instance in given league and is good for 
 *                       sport flash events.
 * \retval SXM_E_NOENT   team league is NOT in the given league or 
 *                       NOT good for sport flash events. 
 * \retval SXM_E_FAULT   NULL pointer for parameter encountered 
 *
************************************************************************/
SXESDK_API INT32 sxm_gmd_team_in_league_and_tier_good_for_sf(SXMTeam *pTeam, SXMLeague *pLeague) {
    INT32 rc = SXM_E_NOENT;
    INT32 i;

    ENTER_API("pTeam: %p, pLeague: %p", pTeam, pLeague);

    /* Is the GMD service started ? */
    if( status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;
    else if(pTeam == NULL)
        rc = SXM_E_FAULT;
    else if(pLeague == NULL)
        rc = SXM_E_FAULT;
    else {
        for (i = 0; i < pTeam->cnt; i++) {
            if (pTeam->sports[i] == pLeague->id) {
                if (pTeam->tiers[i] <= pLeague->sft) {
                    rc = SXM_E_OK;
                }
                break;
            }
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*********************************************************************//**
 *
 * This function allows the application to extract the preset count
 * from the Global Metadata service table data
 *
 *
 * \param[out] pPresetCnt  a pointer to return the count 
 *                         of presets stored in the table
 *
 * \retval SXM_E_OK      preset count returned successfully.
 * \retval SXM_E_FAULT   NULL pointer for output parameter encountered 
 * \retval SXM_E_STATE   Service data not available
 
 *
************************************************************************/
SXESDK_API INT32 sxm_gmd_preset_count_extract(INT32 *pPresetCnt) {
    INT32 rc;

    ENTER_API("pPresetCnt: %p", pPresetCnt);

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;
    /* Is the out pointer non null ? */
    else if(pPresetCnt == NULL)
        rc = SXM_E_FAULT;
    else {
        DATA_LOCK();
        if (service->pPresetCurr) {
            *pPresetCnt = service->pPresetCurr->header.entcnt;
            rc = SXM_E_OK;
        }
        else
            rc = SXM_E_NOENT;
        DATA_UNLOCK();
   }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*********************************************************************//**
 *
 * This function allows the application to extract the preset bank
 * for the given preset bank identifier
 *
 *
 * \param[in] presetId   preset bank idenitfier
 * \param[out] pPreset   preset bank instance
 *
 * \retval SXM_E_OK      preset bank instance returned successfully. 
 * \retval SXM_E_FAULT   NULL pointer for output parameter encountered 
 * \retval SXM_E_STATE   Service data not available
 * \retval SXM_NO_ENT    No preset bank instance available. 
 *
************************************************************************/
SXESDK_API INT32 sxm_gmd_preset_extract(INT32 presetId, SXMPreset *pPreset) {
    INT32 rc;
    INT32 i;
    SXMPreset *pPreset_i;

    ENTER_API("presetId: %d, pPreset: %p", presetId, pPreset);

    /* Is the GMD service started ? */
    if (status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;
   /* Is the preset output pointer non null ? */
   else if(pPreset == NULL)
        rc = SXM_E_FAULT;
    else {
        rc = SXM_E_NOENT;

        /* accessing shared data */
        DATA_LOCK();

        /* Is there at least one preset instance available ? */
        if(service->pPresetCurr) {

            /* YES - collection of the featured favorite table is completed */
             /* search the featured favorite records for the given bank ID */
            pPreset_i = service->pPresetCurr->gmdPreset;

            for  (i = 0; i < service->pPresetCurr->header.entcnt; i++, pPreset_i++) {
                /* Is the there a match in the preset record ID ? */
                if  (pPreset_i->id == presetId) {
                    memcpy(pPreset,pPreset_i,sizeof(SXMPreset));
                    rc = SXM_E_OK;
                    break;
                }
            }
        }

        /* done accessing shared data */
        DATA_UNLOCK();
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*********************************************************************//**
 *
 * This function allows the application to extract the preset bank
 * for the given preset bank index
 *
 *
 * \param[in] ix         preset bank index
 * \param[out] pPreset   preset bank instance
 *
 * \retval SXM_E_OK      preset bank instance returned successfully.
 * \retval SXM_E_FAULT   NULL pointer for output parameter encountered 
 * \retval SXM_E_STATE   Service data not available
 * \retval SXM_NO_ENT    No preset bank instance available. 
 * \retval SXM_E_INVAL   preset bank index is out of range
 *
************************************************************************/
SXESDK_API INT32 sxm_gmd_preset_ix_extract(INT32 ix, SXMPreset *pPreset) {

    INT32 rc;

    ENTER_API("ix: %d, pPreset: %p", ix, pPreset);

    /* Is the GMD service started ? */
    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* Is the preset instance pointer non null ? */
    else if(pPreset == NULL) {
        ERROR_API("NULL pPreset");
        rc = SXM_E_FAULT;
    }
    else if (ix < 0) {
        ERROR_API("Invalid ix: %d", ix);
        rc = SXM_E_INVAL;
    }
    else {
        /* accessing shared data */
        DATA_LOCK();

        /* Is there at least one preset instance available ? */
        if(service->pPresetCurr) {
            if (ix >= service->pPresetCurr->header.entcnt) {
                ERROR_API("Invalid ix: %d >= %u",
                          ix, service->pPresetCurr->header.entcnt);
                rc = SXM_E_INVAL;
            }
            else {
                /* get the featured favorite list */
                 memcpy(pPreset,&(service->pPresetCurr->gmdPreset[ix]),sizeof(SXMPreset));
                rc = SXM_E_OK;
            }
        }
        else {
            DEBUG_API("No preset bank instance available");
            rc = SXM_E_NOENT;
       }

       /* done accessing shared data */
       DATA_UNLOCK();
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*********************************************************************//**
 *
 * This function allows the application to extract the preset version
 * from the Global Metadata service table data
 *
 * \param[out] pVerPreset pointer to get the preset version.
 *
 * \retval SXM_E_OK      preset version returned successfully.
 * \retval SXM_E_FAULT   NULL pointer for preset version parameter encountered 
 * \retval SXM_E_STATE   Service data not available
 * \retval SXM_NO_ENT    No preset bank version available. 
 *
************************************************************************/
SXESDK_API INT32 sxm_gmd_preset_version_extract(INT32 *pVerPreset) {
    INT32 rc;

    ENTER_API("pVerPreset: %p", pVerPreset);

    /* Is the GMD service started ? */
    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* Is the preset version pointer non NULL ?*/
    else if(pVerPreset == NULL) {
        ERROR_API("NULL pVerPreset");
        rc = SXM_E_FAULT;
    }
    else {
       DATA_LOCK();
       rc = sxm_gmd_ver_preset_extract(pVerPreset);
       DATA_UNLOCK();
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}
/*********************************************************************//**
 *
 * This function allows the application to extract the traffic count
 * from the Global Metadata service table data
 *
 *
 * \param[out] pTrafficCnt  a pointer to return the count 
 *                         of traffic city stored in the table
 *
 * \retval SXM_E_OK      traffic count returned successfully.
 * \retval SXM_E_FAULT   NULL pointer for output parameter encountered 
 * \retval SXM_E_STATE   Service data not available
 * \retval SXM_E_NOENT   No valid table exists, so no valid size 
 *
************************************************************************/
SXESDK_API INT32 sxm_gmd_traffic_count_extract(INT32 *pTrafficCnt) {
    INT32 rc;

    ENTER_API("pTrafficCnt: %d", pTrafficCnt);

    /* Is the GMD service started ? */
    if( status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;
    /* Is the traffic pointer non null ? */
    else if(pTrafficCnt == NULL)
        rc = SXM_E_FAULT;
    else {
        DATA_LOCK();
        if (service->pTrafficCurr) {
            *pTrafficCnt = service->pTrafficCurr->header.entcnt;
            rc = SXM_E_OK;
        }
        else
            rc = SXM_E_NOENT;
        DATA_UNLOCK();
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*********************************************************************//**
 *
 * This function allows the application to extract the traffic city
 * for the given city name
 *
 *
 * \param[in] abbrOrFullNameSelect traffic city abreviation or full name selection
 * \param[in] cityName             traffic city name. Could be city abbreviation or city full name. 
 * \param[out] pTraffic            traffic  instance
 *
 * \retval SXM_E_OK      traffic instance returned successfully. 
 * \retval SXM_E_FAULT   NULL pointer for output parameter encountered 
 * \retval SXM_E_STATE   Service data not available
 * \retval SXM_NO_ENT    No traffic instance available. 
 *
************************************************************************/
SXESDK_API INT32 sxm_gmd_traffic_extract(INT32 abbrOrFullNameSelect, const char *cityName, SXMTraffic *pTraffic) {
    INT32 rc;
    INT32 i;
    SXMTraffic *pTraffic_i;

    ENTER_API("abbrOrFullNameSelect: %d, cityName: %s, pTraffic: %p",
        abbrOrFullNameSelect, cityName ? cityName : "(null)", pTraffic);

    /* Is the GMD service started ? */
    if (status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;
    /* Are traffic instance and city name valid output pointers ?*/
    else if ((pTraffic == NULL) || (cityName == NULL))
        rc = SXM_E_FAULT;
    else {
        rc = SXM_E_NOENT;

        /* accessing shared data */
        DATA_LOCK();

        /* Is there at least one traffic/weather instance available ? */
        if(service->pTrafficCurr) {

            /* search the traffic/weather table for city name */
            pTraffic_i = service->pTrafficCurr->gmdTraffic;

            /* search for the traffic/weather city table for either 
            the city's abbreviation or city's full name. */
            /* once there is match, then return traffic/weather city information */
            for  (i = 0; i < service->pTrafficCurr->header.entcnt; i++, pTraffic_i++) {

                    /* Is there a match in the city abbreviation or city name ? */
                    if  (((abbrOrFullNameSelect == GMD_TRAFFIC_ABBR_NAME_SELECT) && 
                            strequ(pTraffic_i->abbr, cityName)) || 
                          ((abbrOrFullNameSelect == GMD_TRAFFIC_FULL_NAME_SELECT) && 
                          strequ(pTraffic_i->full, cityName))) {

                        /* found a match on either the city abbreviation or city name */
                        memcpy(pTraffic,pTraffic_i,sizeof(SXMTraffic));

                        rc = SXM_E_OK;
                        break;
                   }
            }
       }

       /* done accessing shared data */
       DATA_UNLOCK();
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*********************************************************************//**
 *
 * This function allows the application to extract the traffic instance
 * for the given traffic index
 *
 *
 * \param[in] ix         traffic index
 * \param[out] pTraffic  traffic instance
 *
 * \retval SXM_E_OK      traffic instance returned successfully.
 * \retval SXM_E_FAULT   NULL pointer for output parameter encountered 
 * \retval SXM_E_STATE   Service data not available
 * \retval SXM_NO_ENT    No traffic instance available. 
 * \retval SXM_E_INVAL   traffic index is out of range
 *
************************************************************************/
SXESDK_API INT32 sxm_gmd_traffic_ix_extract(INT32 ix, SXMTraffic *pTraffic) {
    INT32 rc;

    ENTER_API("ix: %d, pTraffic: %p", ix, pTraffic);

    /* Is the GMD service started ? */
    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* Is traffic a valid output pointer ?*/
    else if(pTraffic == NULL) {
        ERROR_API("NULL pTraffic");
        rc = SXM_E_FAULT;
    }
    /* Is the index within range ? */
    else if (ix < 0) {
        ERROR_API("Invalid ix: %d", ix);
        rc = SXM_E_INVAL;
    }
    else {
         /* accessing shared data */
         DATA_LOCK();
        
         /* Is there at least one traffic instance available ? */
         if(service->pTrafficCurr) {
             if (ix >= service->pTrafficCurr->header.entcnt) {
                 ERROR_API("Invalid ix: %d >= %u",
                           ix, service->pTrafficCurr->header.entcnt);
                rc = SXM_E_INVAL;
            }
             else {
                 /* get the traffic instance */
                  memcpy(pTraffic, &(service->pTrafficCurr->gmdTraffic[ix]),sizeof(SXMTraffic));
                 rc = SXM_E_OK;
             }
         }
         else {
             /* no traffic table available */
             rc = SXM_E_NOENT;
        }

        /* done accessing shared data */
        DATA_UNLOCK();
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*********************************************************************//**
 *
 * This function allows the application to extract the traffic instance
 * for the given preset bank identifier
 *
 *
 * \param[in] trafficId  traffic identifier
 * \param[out] pTraffic  traffic instance
 *
 * \retval SXM_E_OK      traffic instance instance returned successfully. 
 * \retval SXM_E_FAULT   NULL pointer for output parameter encountered 
 * \retval SXM_E_STATE   Service data not available
 * \retval SXM_NO_ENT    No traffic instance available. 
 *
************************************************************************/
SXESDK_API INT32 sxm_gmd_traffic_id_extract(INT32 trafficId, SXMTraffic *pTraffic) {
    INT32 rc;
    INT32 i;
    SXMTraffic *pTraffic_i;

    ENTER_API("trafficId: %d, pTraffic: %p", trafficId, pTraffic);

    /* Is the GMD service started ? */
    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* Is traffic a valid output pointer ? */
    else if(pTraffic == NULL) {
        ERROR_API("NULL pTraffic");
        rc = SXM_E_FAULT;
    }
    else {
        rc = SXM_E_NOENT;

        /* accessing shared data */
        DATA_LOCK();

        /* Is there at least one traffic/weather instance available ? */
        if(service->pTrafficCurr) {

            /* search the traffic/weather table for city ID */
            pTraffic_i = service->pTrafficCurr->gmdTraffic;

            for  (i = 0; i < service->pTrafficCurr->header.entcnt; i++, pTraffic_i++) {

                if (pTraffic_i->id == trafficId) {
                    memcpy(pTraffic,pTraffic_i,sizeof(SXMTraffic));
                    rc = SXM_E_OK;
                    break;
                }
            }
        }

        /* done accessing shared data */
        DATA_UNLOCK();
   }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*********************************************************************//**
 *
 * This function allows the application to extract the traffic version
 * from the Global Metadata service table data
 *
 * \param[out] pVerTraffic  pointer to get the preset version.
 *
 * \retval SXM_E_OK      traffic version returned successfully.
 * \retval SXM_E_FAULT   NULL pointer for traffic version parameter encountered 
 * \retval SXM_E_STATE   Service data not available
 * \retval SXM_NO_ENT    No traffic version available. 
 *
************************************************************************/
SXESDK_API INT32 sxm_gmd_traffic_version_extract(INT32 *pVerTraffic) {
    INT32 rc;

    ENTER_API("pVerTraffic: %p", pVerTraffic);

    /* Is the GMD service started ? */
    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* Is the traffic version pointer non null ? */
    else if(pVerTraffic == NULL) {
        ERROR_API("NULL pVerTraffic");
        rc = SXM_E_FAULT;
    }
    else {
        DATA_LOCK();
        rc = sxm_gmd_ver_traffic_extract(pVerTraffic);
        DATA_UNLOCK();
   }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*********************************************************************//**
 *
 * This function allows the application to inquire if a market id is avaliable 
 * in the traffic table. 
 *
 *
 * \param[in] trafficId  traffic identifier 
 *
 * \retval SXM_E_OK      traffic instance instance returned successfully.  
 * \retval SXM_E_STATE   Service data not available
 * \retval SXM_NO_ENT    No traffic instance available. 
 *
************************************************************************/
SXESDK_API INT32 sxm_gmd_traffic_is_valid_market_id(INT32 trafficId) {
    INT32 rc;
    INT32 i;
    SXMTraffic *pTraffic_i;

    ENTER_API("trafficId: %d", trafficId);

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else {
        rc = SXM_E_NOENT;

        /* accessing shared data */
        DATA_LOCK();

        /* Is there at least one traffic/weather instance available ? */
        if(service->pTrafficCurr) {

            /* search the traffic/weather table for city ID */
            pTraffic_i = service->pTrafficCurr->gmdTraffic;

            for  (i = 0; i < service->pTrafficCurr->header.entcnt; i++, pTraffic_i++) {

                if (pTraffic_i->id == trafficId) {
                    rc = SXM_E_OK;
                    break;
                }
            }
        }

        /* done accessing shared data */
        DATA_UNLOCK();
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*********************************************************************//**
 *
 * This function allows the module to collect the version numbers
 * for the GMD tables. 
 *
 *
 * \param[in]            SXM_WBMD_VER, version numbers  
 *
 * \retval  SXM_E_OK     Request to save data on stop is successful.
 * \retval  SXM_E_STATE  Service data not available
 *
************************************************************************/
INT32 sxm_gmd_notify_version(SXM_WBMD_VER *pVer) {

    INT32 rc = SXM_E_OK;

    sxm_gmd_send_message(pVer, sizeof(SXM_WBMD_VER), GMD_VERSION_UPDATE);

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Start GMD Table extraction and prevent version updates.
 * 
 * GMD Table extractions may involve multiple extractions of different data (ex:
 * extract table size, extract element 1, extract element 2, etc.). To prevent 
 * issues of tables being updated in the middle of these extractions, this function
 * must be called before performing GMD Table extractions
 *
 * \retval SXM_E_OK     Service locked, extractions may be done.
 * \retval SXM_E_STATE  Service not running.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_gmd_table_begin(void) {
    INT32 rc = (INT32)SXM_E_OK;

    /* serialize this API */
    LOCK(apimutex);
    ENTER_API("");

     do {
        /* ignore command if service is not running */
        if (SXM_SERVICE_OK != status.service)
        {
            ERROR_API("Not started");
            rc = (INT32)SXM_E_STATE;
            break;
        }
        /* lock out updates while performing extractions */
        sxm_gmd_protocol_lock();

    } while (0);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Finish GMD Table extraction and allow version updates.
 * 
 * GMD Table extractions may involve multiple extractions of different data (ex:
 * extract table size, extract element 1, extract element 2, etc.). When done
 * extracting data this function must be called to allow GMD Table updates to 
 * be performed as needed.
 *
 * \retval SXM_E_OK     Service unlocked, table updates may be done.
 * \retval SXM_E_STATE  Service not running.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_gmd_table_end() {
    INT32 rc = (INT32)SXM_E_OK;

    /* serialize this API */
    LOCK(apimutex);
    ENTER_API("");

    do {
        /* ignore command if service is not running */
        if (SXM_SERVICE_OK != status.service)
        {
            ERROR_API("Not started");
            rc = SXM_E_STATE;
            break;
        }

        sxm_gmd_protocol_unlock();

    } while (0);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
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
 * logging level on the gmd module once it has been initialized.
 *
 *
 * \param[in]           debugLevel  Level of debugging desired.
 *
 * \retval SXM_E_OK     set debug successful
 * \retval SXM_E_STATE  if service is not running
 *
 ************************************************************************/
SXESDK_API INT32 sxm_gmd_set_debug(int debugLevel)
{
    INT32 rc = SXM_E_OK;

    // serialize this API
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
SXESDK_API INT32 sxm_gmd_get_debug(INT32 *pDebugLevel)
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
 * The routine flushes any cached gmd service data required to be persisted over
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
static INT32 gmd_save_data(SXMIOStat *pStat, void *pArg) {
    INT32 rc;
    UNUSED_VAR(pArg);
    DATA_LOCK();
    rc = sxm_gmd_cfile_commit(pStat);
    DATA_UNLOCK();
    return rc;
}

#endif
