/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
 *
 *$Workfile:      sxm_hla_audio8.c $
 * $Author(s):    Eugene Lopatukhin/Sergei Morenkov/Victor Abreu $
 *$Creation Date: 04/11/2017 $
 *
 *DESCRIPTION
 *
 *    Implementation file for processing of hla audio8 services.
 *
 *******************************************************************************/
#include "sxm_build.h"

#if (SXM_USE_GEN8)


#include "sxm_typ.h" 
#include "sxm_audio8_internal.h"
#include "sxm_hla_audio8_incl.h"
#include "sxm_audio8_advisory_incl.h"
#include <util/sxm_noname_internal.h>
#include "sxm_audio8_mode_tracker_incl.h"
#include <hostplayback8/sxm_hap8_internal.h>
#include "sxm_ir8_defs.h"
#include <instantreplay8/sxm_ir8_incl.h>
#include <sportsflash8/sxm_sf8_incl.h>
#include <tunemix8/sxm_tm8_incl.h>
#include "sxm_tm8_defs.h"
#include <channelscan8/sxm_cs8_incl.h>
#include <wbmd/sxm_wbmd_cut_internal.h>
#include <sxm_gmd.h>
#include <util/sxm_retrofit.h>
#include <seek8/sxm_seek8_incl.h>
#include <gamezone8/sxm_gz8_incl.h>


#include <util/sxm_msg_queue_incl.h>
#include <util/sxm_callback_incl.h>


 /* Will use direct access to service rwlock and status here */
#undef IS_SERVICE_RUNNING_OK
#undef SERVICE_LOCK_SHARED
#undef SERVICE_UNLOCK

 /* hla audio service status */
static SXMStatus status = { SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN };

#define IS_SERVICE_INITIALIZED() (msgQueue != NULL)
#define IS_SERVICE_RUNNING_OK() (status.service == SXM_SERVICE_OK) /* implies initialized */
#define IS_SERVICE_STOPPED() (status.service == SXM_SERVICE_STOPPED)

/* hla audio8 thread */
static SXMThread_t thread;

/* message queue for hla audio8 service thread */
static MSG_QUEUE_STRUCT *msgQueue = NULL;

/* queue mutex */
static SXMMutex_t queueMutex = SXM_PAL_MUTEX_INITIALIZER;

/* status lock -- controls access to service status
and the existence of service's internal data structures
since they are created/destroyed together with changing the status */
static SXMRWLock_t statusLock = SXM_PAL_RWLOCK_INITIALIZER;

/** Thread attributes */
static const SXMThreadAttrs_t gThreadAttrs = { HLA_AUDIO_THREAD_NAME, 0U, 0U};

/* Shared lock guarantees that service does not change its status
and its internal structures are not destroyed in the middle of operation
while locked this way.
Multiple threads simultaneous access is allowed. Recursive locks are allowed. */
#define SERVICE_LOCK_SHARED() sxm_rwlock_rdlock(&statusLock)

/* Exclusive lock is for changing the service status (to start or stop the service).
It guarantees that no thread with shared or exclusive lock accesses the service
and its internal data structures.
IMPORTANT: All the code executed under exclusive lock must not try to use
either shared or exclusive lock because it leads to undefined behavior. */
#define SERVICE_LOCK_EXCLUSIVE() sxm_rwlock_wrlock(&statusLock)

/* Unlocks either shared or exclusive lock */
#define SERVICE_UNLOCK() sxm_rwlock_unlock(&statusLock)

/* Private functions */
static void sxm_hla_process(uint msgType, const void * msgData, uint msgSize);
static void sxm_hla_audio_thread(void *pData);
static void sxm_hla_wbmd_cut_callback(int type, int mref);

#define MAKE_MSG_TYPE(klass,type) (((uint)klass << 24) | (uint)type)
#define GET_MSG_CLASS(msg) ((HLA_MSG_CLASS)((uint)msg >> 24))
#define GET_MSG_TYPE(msg) ((uint)msg & 0x00FFFFFFu)

/* HLA WBMD cut notification */
typedef struct {
    UINT32 cutType;
    UINT32 mref; 
} HLA_WBMD_CUT_NOTIFY;

extern void sxm_sf_stop_sf_duration_timer(void);
extern void sxm_cs_stop_cs_duration_timer(void);
/*******************************************************************************
*
* Function    :  sxm_hla_audio_allocate_service_resources
*
* Description :  This function allocates some of the resource needed for service.
*
* Parameters  :
*
* Returns     :  SXM_E_OK if successful and error code otherwise
*
* Note        :  A part of HLA initialization procedure
*             :  Executed under exclusive lock. Must be free of other HLA locks.
********************************************************************************/
static int sxm_hla_audio_allocate_service_resources(void) {

    int rc;

    msgQueue = (MSG_QUEUE_STRUCT *)sxe_calloc(1, sizeof(*msgQueue));
    if (NULL == msgQueue) {
        return SXM_E_NOMEM;
    }

    rc = sxm_queue_create(msgQueue, HLA_AUDIO_MSG_QUEUE_SIZE, &queueMutex, SXM_QUEUE_RESERVE_LEGACY, "hla", NULL);
    if (SXM_E_OK != rc) {
        sxe_free(msgQueue);
        msgQueue = NULL;
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  sxm_hla_audio_free_service_resources
*
* Description :  This function frees some of the resource needed for service.
*
* Parameters  :
*
* Returns     :
*
* Note        :  A part of HLA termination procedure
*             :  Executed under exclusive lock. Must be free of other HLA locks.
********************************************************************************/
static void sxm_hla_audio_free_service_resources(void) {

    sxm_queue_destroy(msgQueue);
    sxe_free(msgQueue);
    msgQueue = NULL;
}

/*******************************************************************************
*
* Function    :  sxm_hla_start_subservices
*
* Description :  Starts all HLA subservices.
*
* Parameters  :
*
* Returns     :  Returns SXM_E_OK if successful and error code otherwise
*
* Note        :  A part of HLA initialization procedure
*             :  Executed under exclusive lock. Must be free of other HLA locks.
********************************************************************************/
static int sxm_hla_start_subservices(SXMAudioCallback callback, int debugLevel) {

    int rc;

    do {

        if ((rc = sxm_audio_mode_tracker_start(callback)) == SXM_E_OK) {

            if ((rc = sxm_ir_start(callback)) == SXM_E_OK) {

                if ((rc = sxm_gz_start(callback)) == SXM_E_OK) {
                        
                    if ((rc = sxm_cs_start(callback)) == SXM_E_OK) {

                        if ((rc = sxm_tm_start(callback)) == SXM_E_OK) {

                            if ((rc = sxm_sf_start(callback)) == SXM_E_OK) {

                                if ((rc = sxm_hap_start(callback, debugLevel)) == SXM_E_OK) {
                                    
                                    if ((rc = sxm_seek_start(callback)) == SXM_E_OK) {
                                        
                                        if ((rc = sxm_atu_start(callback)) == SXM_E_OK) {

                                            if ((rc = sxm_audio_advisory_start()) == SXM_E_OK) {
                                                break;
                                            }
                                            sxm_atu_stop();
                                        }
                                        
                                        sxm_seek_stop();
                                    }
                                    
                                    sxm_hap_stop();
                                }

                                sxm_sf_stop();
                            }

                            sxm_tm_stop();
                        }

                        sxm_cs_stop();
                        
                    }

                    sxm_gz_stop();
                }

                sxm_ir_stop();
            }

            sxm_audio_mode_tracker_stop();
        }
    } while (FALSE);

    return rc;
}

/*******************************************************************************
*
* Function    :  sxm_hla_stop_subservices
*
* Description :  Stops all HLA subservices.
*
* Parameters  :
*
* Returns     :
*
* Note        :  A part of HLA termination procedure
*             :  Executed under exclusive lock. Must be free of other HLA locks.
********************************************************************************/
static void sxm_hla_stop_subservices(void) {

    sxm_atu_stop();
    sxm_seek_stop();
    sxm_hap_stop();
    sxm_sf_stop();
    sxm_tm_stop();
    sxm_cs_stop();
    sxm_gz_stop();
    sxm_ir_stop();
    sxm_audio_advisory_stop();
    sxm_audio_mode_tracker_stop();
}


/*******************************************************************************
*
* Function    :  sxm_hla_audio_init
*
* Description :  This function initializes HLA audio service.
*
* Parameters  :
*
* Returns     :  SXM_E_OK on successful initialization and error code otherwise.
*             :
*
* Note        :
********************************************************************************/
int sxm_hla_audio_init(void) {

    int rc = SXM_E_STATE;

    /* service resources are going to be initialized, exclusive lock needed */
    SERVICE_LOCK_EXCLUSIVE();

    if (!IS_SERVICE_INITIALIZED()) {
        rc = sxm_hla_audio_allocate_service_resources();
    }

    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************
*
* Function    :  sxm_hla_audio_destroy
*
* Description :  This function destroys HLA audio service internal data.
*
* Parameters  :
*
* Returns     :
*
* Note        :
********************************************************************************/
void sxm_hla_audio_destroy(void) {

    /* service resources are going to be destroyed, exclusive lock needed */
    SERVICE_LOCK_EXCLUSIVE();

    if (IS_SERVICE_INITIALIZED() && IS_SERVICE_STOPPED()) {
        sxm_hla_audio_free_service_resources();
    }

    SERVICE_UNLOCK();
}


/*******************************************************************************
*
* Function    :  sxm_hla_audio_start
*
* Description :  This function starts HLA audio service.
*
* Parameters  :
*
* Returns     :  SXM_E_OK on successful start and error code otherwise.
*             :
*
* Note        :  Service has to be initialized
********************************************************************************/
int sxm_hla_audio_start(SXMAudioCallback callback, int debugLevel) {

    int rc = SXM_E_STATE;

    /* service status is going to be changed, exclusive lock needed */
    SERVICE_LOCK_EXCLUSIVE();

    /* make sure not running before starting */
    if (IS_SERVICE_INITIALIZED() && IS_SERVICE_STOPPED()) {
        do {
            if ((rc = sxm_hla_start_subservices(callback, debugLevel)) == SXM_E_OK) {
                if ((rc = sxm_callback_start()) == SXM_E_OK) {
                    if (sxm_thread_create(&thread, &gThreadAttrs, &sxm_hla_audio_thread, NULL) == SXM_EPAL_OK) {

                        sxm_wbmd_cut_register_hla_audio_callback(sxm_hla_wbmd_cut_callback);

                        status.service = SXM_SERVICE_OK;
                        break;
                    }
                    rc = SXM_E_THREAD;
                    // hla thread not started, nobody else puts messages to callback's thread -- can stop it under lock
                    sxm_callback_stop();
                }
                sxm_hla_stop_subservices();
            }
        } while (FALSE);
    }

    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************
*
* Function    :  sxm_hla_audio_stop
*
* Description :  This function stops HLA audio service and frees up its resources.
*
* Parameters  :
*
* Returns     :  SXM_E_OK on successful stop and error code otherwise.
*             :
*
* Note        :  It doesn't destroy internal service data
********************************************************************************/
int sxm_hla_audio_stop(void) {

    int rc = SXM_E_STATE;

    /* make sure service is running */
    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {

        /* We are under HLA service lock. Put high priority message directly to the message queue. */
        rc = sxm_queue_put(msgQueue, NULL, MAKE_MSG_TYPE(HLA_GENERAL_PURPOSE, HLA_SERVICE_STOP), 0, MSG_PRIO_HIGH);
        if (SXM_E_OK == rc) {

            /* Wait for the service thread to be stopped before destroying the service's
            internal data and subcomponents because the service thread assumes that
            the service is operational. */
            SERVICE_UNLOCK();
            sxm_thread_join(thread);

            /* service status is going to be changed, exclusive lock needed */
            SERVICE_LOCK_EXCLUSIVE();

            /* Assume there is no possibility to call this function from different threads at the same time.
            So, the service status did not change while was waiting on sxm_thread_join().
            At the moment all calls are protected by audio apimutex which guarantees sequential calls. */

            sxm_hla_stop_subservices();

            status.service = SXM_SERVICE_STOPPED;
        }
    }
    SERVICE_UNLOCK();

    if (SXM_E_OK == rc) {
        sxm_callback_stop();
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  sxm_hla_audio_request
*
* Description :  This function provides a callback request pointer to communicate from hla module 
*                      back to the audio task 
*
* Parameters  :
*
* Returns     :  SXM_E_OK on successful stop and error code otherwise.
*             :
*
* Note        :  It doesn't destroy internal service data
********************************************************************************/
int sxm_hla_audio_request(void(*request)(int, int), UINT8 filter) {

    int rc = SXM_E_OK;

    if(request == NULL) {
        rc = SXM_E_FAULT;
    } else {
        /* current only the CS needs to communicate with the audio module */
        rc = sxm_cs_request(request,filter);
    }

    return rc; 
    
}

/*****************************************************************************//**
 * Gets the service status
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
INT32 sxm_hla_audio_status(SXMStatus *ret) {
    SXMResultCode rc;

    if (ret != NULL) {
        SERVICE_LOCK_SHARED();
        /* fill the caller-supplied memory with the current status */
        *ret = status;
        SERVICE_UNLOCK();
        rc = SXM_E_OK;
    } else {
        rc = SXM_E_FAULT;
    }
    return rc;
}

/*******************************************************************************
*
* Function    :  sxm_hla_service_shared_lock
*
* Description :  Acquires HLA service's shared lock. Allows multiple
*                threads to acquire the lock simultaneously.
*
*                Under this lock it is guaranteed that HLA doesn't change
*                its status and will not destroy any private data in
*                background in the middle of a operation.
*
*                Is intended for use in HLA and subservices' API functions
*                which can be called form other threads.
*
* Parameters  :
*
* Returns     :  pthread's result code
*
* Note        :  Callers have to release the acquired lock
*                by sxm_hla_service_unlock()
********************************************************************************/
int sxm_hla_service_shared_lock() {
    return SERVICE_LOCK_SHARED();
}

/*******************************************************************************
*
* Function    :  sxm_hla_service_unlock
*
* Description :  Releases HLA service's shared lock.
*                Is intended for use as a pair to sxm_hla_service_shared_lock().
*
* Parameters  :
*
* Returns     :  pthread's result code
l ********************************************************************************/
int sxm_hla_service_unlock() {
    return SERVICE_UNLOCK();
}

/*******************************************************************************
*
* Function    :  sxm_hla_audio_is_started
*
* Description :  This function checks if hla audio has been started.
*
* Parameters  :
*
* Returns     :  TRUE if hla audio started and false otherwise
*
* Note        :  Is intended for use under HLA service's lock
********************************************************************************/
BOOL sxm_hla_audio_is_started(void) {
    BOOL rc;
    SERVICE_LOCK_SHARED();
    rc = IS_SERVICE_RUNNING_OK();
    SERVICE_UNLOCK();
    return rc;
}

static void sxm_hla_process_system_status_dispatch(const SXMModuleSystemStatusDispatch *pDispatch) {
    sxm_audio_advisory_process_system_status_dispatch(pDispatch);
    sxm_tm_process_summary_status_dispatch(pDispatch);
    sxm_hap_process_system_status_dispatch(pDispatch);
}

static void sxm_hla_process_now_playing_dispatch(const SXMModuleNowPlayingDispatch *pDispatch) {
    sxm_atu_process_now_playing_dispatch(pDispatch);
    sxm_ir_process_now_playing_dispatch(pDispatch);
    sxm_sf_process_now_playing_dispatch(pDispatch);
    sxm_hap_process_now_playing_dispatch(pDispatch);
    sxm_tm_process_now_playing_dispatch(pDispatch);
    sxm_cs_process_now_playing_dispatch(pDispatch);
    
    /* send to WBMD thread for processing */
    sxm_wbmd_send_message((SXMModuleNowPlayingDispatch *)pDispatch,
        (UINT32)sizeof(SXMModuleNowPlayingDispatch), WBMD_PLAYING_NOW_MSG);
}

static void sxm_hla_process_sportsflash_event_dispatch(const SXMModuleSportsFlashEventDispatch *pDispatch) {
    sxm_sf_process_sportsflash_event_dispatch(pDispatch);
}

static void sxm_hla_process_sequential_content_dispatch(const SXMModuleSequentialContentDispatch *pDispatch) {
    /* if this is the current tuned channel then we have to report additions and subtractions from the list */
    sxm_ir_process_seq_content_dispatch(pDispatch);

}

static void sxm_hla_process_channel_status_dispatch(const SXMModuleChannelStatusDispatch *pDispatch) {
    sxm_cs_process_channel_status_dispatch(pDispatch);
    sxm_seek_process_channel_status_dispatch(pDispatch);
    sxm_audio_advisory_process_channel_status_dispatch(pDispatch);
    
}


static void sxm_hla_process_tm_content_dispatch(const SXMModuleTuneMixContentDispatch *pDispatch) {
    sxm_tm_process_content_dispatch(pDispatch);
}

static void sxm_hla_process_audio_select_error(const SXMModuleAudioSelectErrorResponse *error) {
    UNUSED_VAR(error);
}

static void sxm_hla_process_subscription_status_dispatch(const SXMModuleSubscriptionStatusDispatch *pDispatch) {
    sxm_audio_advisory_process_subscription_status_dispatch(pDispatch);
    /* subscription status changed so TM channels may need to update */
    sxm_tm_update_ch_def();
}

static void sxm_hla_process_attributes_changed(void) {
    sxm_seek_update_overide();
}

static void sxm_hla_process_ch_table_update(void) {
    /* channel definitions changed so TM channels may need to update */
    sxm_tm_update_ch_def();
    sxm_seek_update_ch_table();
}

/*******************************************************************************
*
* Function    :  sxm_hla_process_wbmd_cut_notification
*
* Description :  this function process cut notification (type, mref) given to HLA from WBMD cut module 
*
* Parameters  :pCutNotify -  cut notification that includes type (SXM_WBMD_TYPE_CUT_TRIGGER_SENT,
*                                       SXM_WBMD_TYPE_CUT_ARM_SENT,...,etc) and mref
*
* Returns     :N/A
*
********************************************************************************/
static void sxm_hla_process_wbmd_cut_notification(const HLA_WBMD_CUT_NOTIFY *pCutNotify) {

    /* seek needs this notification */
    sxm_seek_process_wbmd_cut_notificaton(pCutNotify->cutType, pCutNotify->mref);

    /* sf needs this notification */
    sxm_sf_process_wbmd_cut_notificaton(pCutNotify->cutType, pCutNotify->mref);

    /* gz needs this notification */
    sxm_gz_process_wbmd_cut_notificaton(pCutNotify->cutType, pCutNotify->mref);

}

/*******************************************************************************
*
* Function    :  sxm_hla_audio_thread
*
* Description :  Service thread.
*
* Parameters  :
*
* Returns     :
*
* Note        :  In the context of HLA service thread all HLA private data
*                are valid and HLA service is running for sure. No extra checks
*                needed here and in the callers.
********************************************************************************/
static void sxm_hla_audio_thread(void *pData) {

    SXMQueueMsg msg;

    UNUSED_VAR(pData);

    do {
        if (sxm_queue_get(msgQueue, &msg, SXM_QUEUE_INFINITE_TIMEOUT) == SXM_E_OK) {

            HLA_MSG_CLASS msgClass = GET_MSG_CLASS(msg.msgType);
            uint msgType = GET_MSG_TYPE(msg.msgType);
            const void * msgData = sxm_queue_msg_data(&msg);

            switch (msgClass) {
                case HLA_GENERAL_PURPOSE:
                    sxm_hla_process(msgType, msgData, msg.msgSize);
                    break;
                case HLA_ATU_SPECIFIC:
                    sxm_atu_process(msgType, msgData, msg.msgSize);
                    break;
                case HLA_IR_SPECIFIC:
                    sxm_ir_process(msgType, msgData, msg.msgSize);
                    break;
                case HLA_CS_SPECIFIC:
                    sxm_cs_process(msgType, msgData, msg.msgSize);
                    break;
                case HLA_TM_SPECIFIC:
                    sxm_tm_process(msgType, msgData, msg.msgSize);
                    break;
                case HLA_SF_SPECIFIC:
                    sxm_sf_process(msgType, msgData, msg.msgSize);
                    break;
                case HLA_GZ_SPECIFIC:
                    sxm_gz_process(msgType, msgData, msg.msgSize);
                    break;
                case HLA_HAP_SPECIFIC:
                    sxm_hap_process(msgType, msgData, msg.msgSize);
                    break;
                case HLA_SEEK_SPECIFIC:
                    sxm_seek_process(msgType, msgData, msg.msgSize);
                    break;
                case HLA_IVSM_SPECIFIC:
                    //TBD:
                    break;
                case HLA_ALERT_SPECIFIC:
                    //TBD:
                    break;
                case HLA_AUDIO_ADV_SPECIFIC:
                    sxm_audio_advisory_process(msgType, msgData, msg.msgSize);
                    break;
                default:
                    break;
            }

            sxm_queue_msg_release(&msg);
        }
    } while (msg.msgType != MAKE_MSG_TYPE(HLA_GENERAL_PURPOSE, HLA_SERVICE_STOP));

    return;
}

/*******************************************************************************
*
* Function    :  sxm_hla_audio_send_any_message
*
* Description :  Sends messages to any hla service
*
* Parameters  :  msgClass      - message class, specifies the service receiving the message
*                msgType       - message type, specific for each service
*                msgData       - pointer to message data
*                msgSize       - message data size in bytes
*                msgHiPriority - specifies whether the message is of high priority
*
* Returns     :  Returns TRUE if successful and FALSE otherwise
*
* Note        :  Should be used either in HLA thread context or under HLA service lock
********************************************************************************/
BOOL sxm_hla_audio_send_any_message(HLA_MSG_CLASS msgClass, uint msgType, const void * msgData, uint msgSize, BOOL msgHiPriority) {
    uint type = MAKE_MSG_TYPE(msgClass, msgType);
    SXMQueueMsgPriority prio = msgHiPriority ? MSG_PRIO_NORMAL_PLUS : MSG_PRIO_NORMAL;
    return sxm_queue_put(msgQueue, msgData, type, msgSize, prio) == SXM_E_OK ? TRUE : FALSE;
}

/*******************************************************************************
*
* Function    :  sxm_hla_audio_send_hla_message
*
* Description :  Sends a service-specific message
*
* Parameters  :  msgType       - message type
*                msgData       - pointer to message data
*                msgSize       - message data size in bytes
*
* Returns     :  Returns TRUE if successful and FALSE otherwise
*
* Note        :  Can be called from arbitrary thread context.
********************************************************************************/
BOOL sxm_hla_audio_send_hla_message(HLA_MSG_TYPE msgType, const void * msgData, uint msgSize) {
    BOOL res = FALSE;
    BOOL msgPriority = FALSE;

    /* Need to be sure that HLA service is running before accessing its message queue. */
    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_INITIALIZED()) {
        if (msgType == HLA_NOW_PLAYING_DISPATCH) {
            msgPriority = TRUE;
        }
        
        res = sxm_hla_audio_send_any_message(HLA_GENERAL_PURPOSE, msgType, msgData, msgSize, msgPriority);
    }
    SERVICE_UNLOCK();
    return res;
}

/*******************************************************************************
*
* Function    :  sxm_hla_process
*
* Description :  
*
* Parameters  :  msgType       - message type
*                msgData       - pointer to message data
*                msgSize       - message data size in bytes
*
* Returns     :  N/A
*
********************************************************************************/
void sxm_hla_process(uint msgType, const void * msgData, uint msgSize) {

    switch (msgType) {
        case HLA_SERVICE_STOP:
            sxm_sf_stop_sf_duration_timer();
            sxm_cs_stop_cs_duration_timer();
            break;
        case HLA_SYSTEM_STATUS_DISPATCH:
            if (NULL != msgData && sizeof(SXMModuleSystemStatusDispatch) == msgSize) {
                sxm_hla_process_system_status_dispatch((const SXMModuleSystemStatusDispatch *)msgData);
            }
            break;
        case HLA_NOW_PLAYING_DISPATCH:
            if (NULL != msgData && sizeof(SXMModuleNowPlayingDispatch) == msgSize) {
                /* update current audio mode based on service state reported by module */
                sxm_audio_mode_tracker_set_active_mode(((SXMModuleNowPlayingDispatch *)msgData)->serviceState);

                sxm_hla_process_now_playing_dispatch((const SXMModuleNowPlayingDispatch *)msgData);
            }
            break;
        case HLA_SPORTSFLASH_EVENT_DISPATCH:
            if (NULL != msgData && sizeof(SXMModuleSportsFlashEventDispatch) == msgSize) {
                sxm_hla_process_sportsflash_event_dispatch((const SXMModuleSportsFlashEventDispatch *)msgData);
            }
            break;
        case HLA_SEQUENTIAL_CONTENT_DISPATCH:
            if (NULL != msgData && sizeof(SXMModuleSequentialContentDispatch) == msgSize) {
                sxm_hla_process_sequential_content_dispatch((const SXMModuleSequentialContentDispatch *)msgData);
            }
            break;
        case HLA_CHANNEL_STATUS_DISPATCH:
            if (NULL != msgData && sizeof(SXMModuleChannelStatusDispatch) == msgSize) {
                sxm_hla_process_channel_status_dispatch((const SXMModuleChannelStatusDispatch *)msgData);
                /* channel status change could affect TM channel definition */
                sxm_tm_update_ch_def();
            }
            break;
        case HLA_TUNEMIX_CONTENT_DISPATCH:
            if (NULL != msgData && sizeof(SXMModuleTuneMixContentDispatch) == msgSize) {
                sxm_hla_process_tm_content_dispatch((const SXMModuleTuneMixContentDispatch *)msgData);
            }
            break;
        case HLA_AUDIO_SELECT_ERROR_RESPONSE:
            if (NULL != msgData && sizeof(SXMModuleAudioSelectErrorResponse) == msgSize) {
                sxm_hla_process_audio_select_error((const SXMModuleAudioSelectErrorResponse *)msgData);
            }
            break;
        case HLA_SUBSCRIPTION_STATUS_DISPATCH:
            if (NULL != msgData && sizeof(SXMModuleSubscriptionStatusDispatch) == msgSize) {
                sxm_hla_process_subscription_status_dispatch((const SXMModuleSubscriptionStatusDispatch *)msgData);
            }
            break;
        case HLA_WBMD_CUT_CALLBACK_NOTIFY:
            if (NULL != msgData && sizeof(HLA_WBMD_CUT_NOTIFY) == msgSize) {
                sxm_hla_process_wbmd_cut_notification((const HLA_WBMD_CUT_NOTIFY *)msgData);
            }
            break;
        case HLA_ATTR_CHANGED:
            sxm_hla_process_attributes_changed();
            break;
        case HLA_WBMD_CH_TABLE_UPDATED:
        case HLA_WBMD_CH_TABLE_UPDATED_PARTIAL:
            sxm_hla_process_ch_table_update();
            break;
        default:
            break;
    }
}

/*******************************************************************************
*
* Function    :  sxm_hla_wbmd_cut_callback
*
* Description :  a callback from the WBMD cut module to the HLA module 
*
* Parameters  :  msgType       - cut notification (SXM_WBMD_TYPE_CUT_TRIGGER_SENT,
*                                                                    SXM_WBMD_TYPE_CUT_ARM_SENT,...,etc)
*                       mref             - cut MREF 
* 
*
* Returns     : N/A
*
********************************************************************************/
static void sxm_hla_wbmd_cut_callback(int type, int mref) {

    HLA_WBMD_CUT_NOTIFY cutNotify; 

    cutNotify.cutType = (UINT32) type; 
    cutNotify.mref = (UINT32) mref; 

    sxm_hla_audio_send_hla_message(HLA_WBMD_CUT_CALLBACK_NOTIFY, (void *)&cutNotify, sizeof(HLA_WBMD_CUT_NOTIFY));

}

#endif /* SXM_USE_GEN8 */

