/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*****************************************************************************//**
 * \file sxm_link8.c
 * \author Victor Abreu
 * \date 02/28/2017
 *
 * Implementation of the SiriusXM SDK GEN8 link layer API. 
 ********************************************************************************/
#include <sxm_build.h>

#if SXM_USE_GEN8

#define DEBUG_TAG "link8"

#include <util/sxm_common_internal.h>
#include "sxm_link8_internal.h"

/** Status indicates if the service is running, and if
 * the service is Subscribed.
 */
static SXMStatus status = {SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN};

/*
 * A pointer to the service structure.
 */
static Link8ServiceType *service;

/*
 * A mutex used to ensure serial execution of the Service commands.
 */
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;

/* protects shared data */
static SXMMutex_t data_mutex = SXM_PAL_MUTEX_INITIALIZER;



/* Link thread debugging level */
INT32 sxm_link8_debug_level = 0;


INT32 sxm_link8_get_debug_level(void) {
    INT32 dl;
    LOCK(data_mutex);
    dl = sxm_link8_debug_level;
    UNLOCK(data_mutex);
    return dl;
}

/*******************************************************************************//**
 *
 * \brief Starts the link8 data service
 *
 * This function starts the link8 data service
  
 * \param[in] device_path   device path to communication port for GEN8 module
 * \param[in] debugLevel    Set the service debug level. This should be set to 0 for release code.
 *
 * \retval SXM_E_OK         Start completed successfully.
 * \retval SXM_E_STATE      Service is already running, or SDK framework has not been initialized,
 *                          or Link has not been established.
 * \retval SXM_E_FAULT      Service pointer is NULL.
 * \retval SXM_E_NOMEM      Memory could not be allocated for the service.
 * \retval SXM_E_RESOURCE   Resource unavailable.
 *
 ********************************************************************************/
SXESDK_INTERNAL_API INT32 sxm_link8_start(const char* device_path, INT32 debugLevel) {

    SXMStatus sdk_status;
    INT32 mutexInitialized = 0;
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);

    /* set the debug level */
    LOCK(data_mutex);
    sxm_link8_debug_level = debugLevel;
    UNLOCK(data_mutex);

    ENTER_LLI("(device_path: %s, debugLevel: %d)", ((device_path != NULL) ? device_path : "(null)"), debugLevel);

    do {

        /* link service needs to be in stopped state to start it */
        if  (status.service != SXM_SERVICE_STOPPED) {
            ERROR_LLI("Not startable (state=%d)", status.service);
            rc = SXM_E_STATE;
            break;
        }

        /* SDK needs to be started before starting this service */
        sxm_sdk_status(&sdk_status);
        if(sdk_status.service != SXM_SERVICE_OK) {
            ERROR_LLI("SDK not started");
            rc = SXM_E_STATE;
            break;
        }

        /* allocate memory for Link8 service */
        service = (Link8ServiceType *)sxe_calloc(1, sizeof(Link8ServiceType));
        if (service == NULL) {
             ERROR_LLI("Unable to allocate memory for data service");
             rc = SXM_E_NOMEM;
             break;
         }

        /* service mutex is used when accessing shared critical area
        between processing SXe8 data reception and high level APIs */
        if (sxm_mutex_init(&service->service_mutex, SXM_MUTEX_TYPE_REGULAR)!= SXM_EPAL_OK) {
            ERROR_LLI("Mutex init failed");
            rc = SXM_E_RESOURCE;
            break;
        }
        mutexInitialized++;

        /* Initialize Link8 protocol start */
        rc = sxm_link8_protocol_start(service, device_path);
        if (rc != SXM_E_OK) {
            ERROR_LLI("Unable to initialize protocol (rc=%d)", rc);
            break;
        }

        /* link service is now running */
        status.service = SXM_SERVICE_OK;

    } while (0);

     /* Is there a failure ? */
     /* Is the service partially started ? */
     if (rc != SXM_E_OK) {

         /* was the service mutex  initialized ? */
         if(mutexInitialized) {
             sxm_mutex_destroy(&service->service_mutex);
         }

         /* was the service memory allocated ? */
         if(service != NULL) {
             sxe_free(service);
            service = NULL;
         }
         status.service = SXM_SERVICE_STOPPED;
         ERROR_LLI("Link8 fail to start (rc=%d)", rc);
     }

     LEAVE_LLI("%s", sxm_sdk_format_result(rc));
     UNLOCK(apimutex);
     return rc;
}

/*****************************************************************************//**
 *
 * \brief stops the link8 data service
 * 
 * This function stops the link8 data service
 *
 * \param[in] none
 *
 * \retval SXM_E_OK         device was successfully stopped
 *
 ********************************************************************************/
SXESDK_INTERNAL_API INT32 sxm_link8_stop(void) {

    INT32 rc = SXM_E_OK;

    LOCK(apimutex);

    ENTER_LLI("");

    /* stop link8 protocol  */
    sxm_link8_protocol_stop();

    if(service != NULL) {
        /* done with the mutex */
        sxm_mutex_destroy(&service->service_mutex);

        /* free service memory */
        sxe_free(service);
   }

    /* wbmd link8 service is stopped */
    status.service = SXM_SERVICE_STOPPED;

    /* service is no longer running */
    service = NULL;

    LEAVE_LLI("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Attempts to write nbytes bytes to the module from the buffer 
 * 
 * This function Attempts to write nbytes bytes to the module from the buffer 
 *
 * \param[in] pPayload      A pointer to a SXe8 message payload that contains the data 
 *                          you want to write. 
 * \param[in] nPayloadSize  The size of the payload 
 *
 * \retval SXM_E_OK         device was successfully subscribed 
 * \retval SXM_E_STATE      Service is stopped.
 * \retval SXM_E_FAULT      NULL pointer for service encountered.
 * \retval SXM_E_INVAL      Invalid parameter passed in. 
 *
 ********************************************************************************/
SXESDK_INTERNAL_API INT32 sxm_link8_write(UINT8 *pPayload, UINT16 nPayloadSize){

    INT32 rc = SXM_E_OK;

    LOCK(apimutex);

    ENTER_LLI("");

    do {

        /* Is the link service running ? */
        if ((service == NULL) || (status.service == SXM_SERVICE_STOPPED)) {
            ERROR_LLI("Link module is in inappropriate state: %d", status.service);
            rc = SXM_E_STATE;
            break;
        }

        /* Is it a valid buffer pointer ? */
        if (pPayload == NULL ) {
            ERROR_LLI("NULL buffer pointer");
            rc = SXM_E_FAULT;
            break;
        }

        /* Is the message size (number of bytes) within range ? */
        if (nPayloadSize > LNK8_PAYLOAD_TX_MAX_SIZE) {
            ERROR_LLI("Input packet (%u bytes) exceeds %u bytes",
                      nPayloadSize, LNK8_PAYLOAD_TX_MAX_SIZE);
            rc = SXM_E_INVAL;
            break;
        }

        /* build and transmit the packet (SXe8 message = header + payload) */
         sxm_link8_build_and_tx_packet(pPayload,nPayloadSize);

    } while (0);

    LEAVE_LLI("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief subscribe a callback for a given type and handle 
 * 
 * This function subscribe a callback for a given type and handle  
 *
 * \param[in] type          The type of messages you want to subscribe to. 
 *                          (SXe control or SXe data)
 * \param[in] handle        The pointer to the container that will receive the
 *                           handle to control the subscription.
 * \param[in] cb             The callback function.
 * \param[in] user           The user defined pointer provided to callback
 *
 * \retval SXM_E_OK         device was successfully subscribed 
 * \retval SXM_E_STATE      Service is stopped.
 * \retval SXM_E_FAULT      NULL pointer for service encountered.
 * \retval SXM_E_INVAL      Invalid parameter passed in. 
 * \retval SXM_E_RESOURCE   No empty instance found to store the subscription request
 * \retval SXM_E_NOENT      The instance to modify the callback function is not found
 *
 ********************************************************************************/
SXESDK_INTERNAL_API INT32 sxm_link8_subscribe(UINT8 type, UINT32 *handle, sxm_link8_message_callback cb, void *user) {

    UINT32 device_i = 0;
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);
    
    ENTER_LLI("");

    do {

        /* Is the link service running ? */
        if((service == NULL) || (status.service == SXM_SERVICE_STOPPED)) {
            ERROR_LLI("Link module is in inappropriate state: %d", status.service);
            rc = SXM_E_STATE;
            break;
        }

        /* type parameter verfication */
        if(type >= SXE8_MSG_TYPE_MAX_NUM) {
            ERROR_LLI("Invalid message type specified: %d", type);
            rc = SXM_E_INVAL;
            break;
        }

        /* function pointer verfication */
        if((handle == NULL) || (cb == NULL)) {
            ERROR_LLI("NULL pointer provided");
            rc = SXM_E_FAULT;
            break;
        }

        /* accessing shared memory (Device list) */
        LOCK(service->service_mutex);

        /* Is the request for a new device instance ? */
        if(*handle == 0) {
            
            /* YES - NEW DEVICE INSTANCE */
            /* search for an instance in the device array to add this new instance */
            for(device_i = 0; device_i < LNK8_DEV_MAX_NUM; device_i++ ) {
                if (service->sDevicesList[device_i].handle == 0) {
                    *handle =(UINT32)++(service->sNextHandle);
                    service->sDevicesList[device_i].handle = *handle;
                    service->sDevicesList[device_i].cbs[type] = cb;
                    service->sDevicesList[device_i].users[type] = user;
                    break;
                }
            }

            /* Was an instance available in the device array ? */
            if (*handle == 0) {
                ERROR_LLI("Message handlers list overflow! Max list length = [%d]", LNK8_DEV_MAX_NUM);
                rc = SXM_E_RESOURCE;
            }
        }else {

            /* NO - PREVIOUS DEVICE INSTANCE (MODIFICATION) */
            /* search for the device instance and modify it */
            for(device_i = 0; device_i < LNK8_DEV_MAX_NUM; device_i++ ) {
                if ( *handle == service->sDevicesList[device_i].handle ) {
                    service->sDevicesList[device_i].cbs[type] = cb;
                    service->sDevicesList[device_i].users[type] = user;
                    break;
                }
            }

            /* Was the instance found ? */
            if (device_i == LNK8_DEV_MAX_NUM) {
                ERROR_LLI("Could not find message handler [%d] in the handlers list", *handle);
                rc = SXM_E_NOENT;
            }
        }

        /* done accessing shared memory */
        UNLOCK(service->service_mutex);

        DEBUG_LLI("Returns handle [%d] for message type [%d]", *handle, type);

    } while(0);

    LEAVE_LLI("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief unsubscribe all callbacks for the given handle
 * 
 * This function unsubscrible all callbacks for the given handle
 *
 * \param[in] handle        a handle to a previous subscribe device 
 *
 * \retval SXM_E_OK         device was successfully unsubscribed 
 * \retval SXM_E_STATE      Service is stopped.
 * \retval SXM_E_NOENT      No device found for the given handle. 
 *
 ********************************************************************************/
SXESDK_INTERNAL_API INT32 sxm_link8_unsubscribe_all(UINT32 handle) {

    UINT32 device_i = 0;
    INT32 rc = SXM_E_OK;

     LOCK(apimutex);
     ENTER_LLI("");

     do {
         /* Is the link service running ? */
         if((service == NULL) || (status.service == SXM_SERVICE_STOPPED)) {
             ERROR_API("Link module is in inappropriate state: %d", status.service);
             rc = SXM_E_STATE;
             break;
         }

         /* accessing shared memory (Device list) */
         LOCK(service->service_mutex);

        /* search for the device with the input handle */
        for (device_i = 0; device_i < LNK8_DEV_MAX_NUM; device_i++) {
            /* Is this the instance with the correct handle ? */
            if(service->sDevicesList[device_i].handle == handle) {
                break;
            }
        }

        /* Was the device found ? */
        if(device_i == LNK8_DEV_MAX_NUM) {
            /* no device found to unsubscribe */
            rc  = SXM_E_NOENT;
        } else {
            if(device_i < (LNK8_DEV_MAX_NUM - 1)) {
                /* move all the instance below up by one */
                memmove(&service->sDevicesList[device_i],
                        &service->sDevicesList[device_i+1], 
                        sizeof(LnkDevice) * (LNK8_DEV_MAX_NUM - device_i - 1));
            }

            /* clear the last entry */
            memset(&service->sDevicesList[LNK8_DEV_MAX_NUM - 1], 0, sizeof(LnkDevice));
        }

        /* done accessing shared memory */
        UNLOCK(service->service_mutex);

    } while(0);

    LEAVE_LLI("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Sets the link8 debug level
 * 
 * This function gets the link8 debug level
 *
 * \param[in] debugLevel    debug level to set. 
 *
 * \retval SXM_E_OK         debug level set
 * \retval SXM_E_STATE      Service is stopped.
 *
 ********************************************************************************/
SXESDK_INTERNAL_API INT32 sxm_link8_set_debug(INT32 debugLevel) {

    INT32 rc;

    LOCK(apimutex);

    /* Is the link service running ? */
    if ((service == NULL) || (status.service == SXM_SERVICE_STOPPED)) {
        rc = SXM_E_STATE;
    }
    else {
        LOCK(data_mutex);
        sxm_link8_debug_level = debugLevel;
        UNLOCK(data_mutex);
        DEBUG_LLI("debugLevel=%d", debugLevel);
        rc = SXM_E_OK;
    }

    UNLOCK(apimutex);

    return rc;
}

#endif


