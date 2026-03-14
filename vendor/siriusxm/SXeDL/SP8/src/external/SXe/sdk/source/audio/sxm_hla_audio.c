/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
 *
 *$Workfile:      sxm_hla_audio.c $
 *$Author(s):     Eugene Lopatukhin $
 *$Creation Date: 10/23/2014 $
 *
 *DESCRIPTION
 *
 *    Implementation file for processing of hla audio services.
 *
 *******************************************************************************/
#include "sxm_build.h"

#if (!SXM_USE_GEN8)

#include "sxm_typ.h" 
#include "sxm_audio_internal.h"
#include "sxm_hla_audio_incl.h"
#include <util/sxm_noname_internal.h>
#include <util/sxm_common_internal.h>
#include "sxm_audio_mode_tracker_incl.h"
#include "sxm_ir_defs.h"
#include <instantreplay/sxm_ir_incl.h>
#include <gamezone/sxm_gz_incl.h>
#include <tunescan/sxm_ts_incl.h>
#include <channelscan/sxm_cs_incl.h>
#include <tandwnow/sxm_twn_incl.h>
#include "sxm_tm_defs.h"
#include <tunemix/sxm_tm_incl.h>
#include "sxm_sf_defs.h"
#include <sportsflash/sxm_sf_incl.h>
#include <seek/sxm_seek_incl.h>
#include <hostplayback/sxm_hap_internal.h>
#include <util/sxm_msg_queue_incl.h>
#include <util/sxm_callback_incl.h>
#include <wbmd/sxm_wbmd_cut_internal.h>

/* Will use direct access to service rwlock and status here */
#undef IS_SERVICE_RUNNING_OK
#undef SERVICE_LOCK_SHARED
#undef SERVICE_UNLOCK

/* hla audio service status */
static SXMStatus status = { SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN };

#define IS_SERVICE_INITIALIZED() (msgQueue != NULL)
#define IS_SERVICE_RUNNING_OK() (status.service == SXM_SERVICE_OK)      /* implies initialized */
#define IS_SERVICE_STOPPED() (status.service == SXM_SERVICE_STOPPED)

/* hla audio thread */
static SXMThread_t thread;

/* message queue for hla audio service thread */
static MSG_QUEUE_STRUCT * msgQueue = NULL;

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

/* Private funcitons */
static void sxm_hla_process(uint msgType, const void * msgData, uint msgSize);
static void sxm_hla_audio_thread(void *pData);

#if (SXM_USE_WBMD && SXM_USE_WBMD_AUDIO)
static void sxm_hla_wbmd_cut_callback(int type, int mref);

/* HLA WBMD cut notification */
typedef struct {
    UINT32 cutType;
    UINT32 mref;
} HLA_WBMD_CUT_NOTIFY;
#endif

#define MAKE_MSG_TYPE(klass,type) (((uint)klass << 24) | (uint)type)
#define GET_MSG_CLASS(msg) ((HLA_MSG_CLASS)((uint)msg >> 24))
#define GET_MSG_TYPE(msg) ((uint)msg & 0x00FFFFFFu)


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

                    if ((rc = sxm_ts_start(callback)) == SXM_E_OK) {

                        if ((rc = sxm_cs_start(callback)) == SXM_E_OK) {

                            if ((rc = sxm_twn_start(callback)) == SXM_E_OK) {

                                if ((rc = sxm_tm_start(callback)) == SXM_E_OK) {

                                    if ((rc = sxm_sf_start(callback)) == SXM_E_OK) {

                                        if ((rc = sxm_hap_start(callback, debugLevel)) == SXM_E_OK) {

                                            if ((rc = sxm_seek_start(callback)) == SXM_E_OK) {

                                                if ((rc = sxm_atu_start(callback)) == SXM_E_OK) {
                                                    break;
                                                }
                                                sxm_seek_stop();
                                            }
                                            sxm_hap_stop();
                                        }
                                        sxm_sf_stop();
                                    }
                                    sxm_tm_stop();
                                }
                                sxm_twn_stop();
                            }
                            sxm_cs_stop();
                        }
                        sxm_ts_stop();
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
    sxm_twn_stop();
    sxm_cs_stop();
    sxm_ts_stop();
    sxm_gz_stop();
    sxm_ir_stop();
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

                        status.service = SXM_SERVICE_OK;

#if (SXM_USE_WBMD && SXM_USE_WBMD_AUDIO)
                        (void)sxm_wbmd_cut_register_hla_audio_callback(sxm_hla_wbmd_cut_callback);
#endif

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

        /* We are under HLA service lock. Put high prtiority message directly to the message queue. */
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
               At the moment all calls are protected by audio apimutex which guarantees sequental calls. */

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
int sxm_hla_service_shared_lock()
{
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
int sxm_hla_service_unlock()
{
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
 * Note        :  Is indended for use under HLA service's lock
 ********************************************************************************/
BOOL sxm_hla_audio_is_started(void) {

    return IS_SERVICE_RUNNING_OK();
}

static void sxm_hla_audio_process_display_advisory_ind(const SXMDisplay * ind) {

    sxm_tm_process_display_advisory_ind(ind);
    sxm_sf_process_display_advisory_ind(ind);
    sxm_atu_process_display_advisory_ind(ind);
}

static void sxm_hla_audio_process_channel_select_ind(const AudioTune * ind) {

    /* ChanSelectInd means host playback completion */
    sxm_hap_process_chan_select_ind(ind);

    /* establish initial module mode on startup */
    sxm_audio_mode_tracker_set_up_initial_active_mode_if_needed(ind->code);

    sxm_ts_process_channel_select_ind(ind);
    sxm_cs_process_channel_select_ind(ind);
    sxm_twn_process_channel_select_ind(ind);
    sxm_sf_process_channel_select_ind(ind);
    sxm_tm_process_channel_select_ind(ind);
    sxm_atu_process_channel_select_ind(ind);
    sxm_ir_process_channel_select_ind(ind);
}

static void sxm_hla_audio_process_chan_info_ind(const ChanInfoInd * ind) {

    sxm_gz_process_chan_info_ind(ind);
    sxm_sf_process_chan_info_ind(ind);
}

static void sxm_hla_audio_process_metada_ind(const MetadataInd * ind) {

    sxm_gz_process_metada_ind(ind);
    sxm_sf_process_metada_ind(ind);
}

static void sxm_hla_audio_process_ir_playback_info_ind(const IRPlaybackInfoInd * ind) {

    sxm_tm_process_ir_playback_info_ind(ind);
    sxm_twn_process_ir_playback_info_ind(ind);
    sxm_sf_process_ir_playback_info_ind(ind);
    sxm_ir_process_ir_playback_info_ind(ind);
}

static void sxm_hla_audio_process_ir_playback_metadata_ind(const IRPlaybackMetadataInd * ind) {

    sxm_tm_process_ir_playback_metadata_ind(ind);
    sxm_twn_process_ir_playback_metadata_ind(ind);
    sxm_sf_process_ir_playback_metadata_ind(ind);
    sxm_ts_process_ir_playback_metadata_ind(ind);
    sxm_ir_process_ir_playback_metadata_ind(ind);
}

static void sxm_hla_audio_process_ir_record_info_ind(const IRRecordInfoInd * ind) {

    sxm_tm_process_ir_record_info_ind(ind);
    sxm_ir_process_ir_record_info_ind(ind);
}

static void sxm_hla_audio_process_ir_record_metadata_ind(const IRRecordMetadataInd * ind) {

    sxm_tm_process_ir_record_metadata_ind(ind);
    sxm_ir_process_ir_record_metadata_ind(ind);
}

#if (SXM_USE_WBMD && SXM_USE_WBMD_AUDIO)
static void sxm_hla_audio_process_wbmd_update(const UINT32 *mRef) {
#if SXM_USE_WBMD_IR
    UINT16 tunedSid;
     CURRENT_AUDIO_MODE curMode;

     if (sxm_audio_mode_tracker_get_active_mode(&curMode)) {
         if (AUDIO_MODE_LIVE_AUDIO_ACTIVE == curMode ||
             AUDIO_MODE_IR_ACTIVE == curMode ||
             AUDIO_MODE_TM_ACTIVE == curMode) {
             if ((sxm_sxi_extract_tune_sid(&tunedSid) == SXM_E_OK) &&
                 (tunedSid != 0) &&
                 (tunedSid != SXM_GET_MREF_WSID(*mRef))) {

                 sxm_ir_process_wbmd_update(mRef);
                 sxm_tm_process_wbmd_update(mRef);
             }
         }
     }
#endif
}
#endif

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
 *                needed here and in the callees.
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
                case HLA_TS_SPECIFIC:
                    sxm_ts_process(msgType, msgData, msg.msgSize);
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
                case HLA_TWN_SPECIFIC:
                    sxm_twn_process(msgType, msgData, msg.msgSize);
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
* Parameters  :  msgClass      - message class, specifies the service receving the message
*                msgType       - message type, specific for each service
*                msgData       - pointer to message data
*                msgSize       - message data size in bytes
*                msgHiPriority - specifies whether the message is of high priority
*
* Returns     :  Returns TRUE if successful and FALSE otherwise
*
* Note        :  Should be used either in HLA thread context or under HLA service lock
********************************************************************************/
BOOL sxm_hla_audio_send_any_message(HLA_MSG_CLASS msgClass, uint msgType, const void * msgData, uint msgSize, BOOL msgHiPriority)
{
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
BOOL sxm_hla_audio_send_hla_message(HLA_MSG_TYPE msgType, const void * msgData, uint msgSize)
{
    BOOL res = FALSE;

    /* Need to be sure that HLA service is initialized before accessing its message queue.
       HLA service can be stopped or not yet started to allow the queue collecting messages. */
    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_INITIALIZED()) {
        res = sxm_hla_audio_send_any_message(HLA_GENERAL_PURPOSE, msgType, msgData, msgSize, FALSE);
    }
    SERVICE_UNLOCK();
    return res;
}

/*******************************************************************************
*
* Function    :  sxm_hla_audio_send_hla_message_legacy
*
* Description :  Sends a service-specific message that is applicable only for Legacy mode
*
* Parameters  :  msgType       - message type
*                msgData       - pointer to message data
*                msgSize       - message data size in bytes
*
* Returns     :  Returns TRUE if successful and FALSE otherwise
*
* Note        :  Can be called from arbitrary thread context.
********************************************************************************/
BOOL sxm_hla_audio_send_hla_message_legacy(HLA_MSG_TYPE msgType, const void * msgData, uint msgSize)
{
    BOOL res = FALSE;

    /* Need to be sure that HLA service is initialized before accessing its message queue
     * and current audio mode is not Retrofit.
       HLA service can be stopped or not yet started to allow the queue collecting messages. */
    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_INITIALIZED() && (sxm_audio_service()->mode != RETROFIT_AUDIO_MODE)) {
        res = sxm_hla_audio_send_any_message(HLA_GENERAL_PURPOSE, msgType, msgData, msgSize, FALSE);
    }
    SERVICE_UNLOCK();
    return res;
}
/*******************************************************************************
*
* Function    :  sxm_hla_process
*
* Description : This function takes care of processing sxi messages related to hla services.
*
*
* Parameters  : msgType   -         the message type
*             : msgData   -         pointer to byte buffer containing the message data
*             : msgSize   -         length of the message data
*
* Returns     : NONE
*
* Note        :  Executed in the context of HLA service thread, all private data
*                are valid and HLA is running for sure. No extra checks
*                needed here and in the callees.
*******************************************************************************/
void sxm_hla_process(uint msgType, const void * msgData, uint msgSize) {

    switch (msgType) {
        case HLA_SCAN_ITEMS_IND:
            if (NULL != msgData && sizeof(SXMScanItems) == msgSize) {
                sxm_ts_process_scan_items_ind((const SXMScanItems *)msgData);
            }
            break;
        case HLA_DISP_ADVISORY_IND:
            if (NULL != msgData && sizeof(SXMDisplay) == msgSize) {
                sxm_hla_audio_process_display_advisory_ind((const SXMDisplay *)msgData);
            }
            break;
        case HLA_CHAN_SELECT_IND:
            if (NULL != msgData && sizeof(AudioTune) == msgSize) {
                sxm_hla_audio_process_channel_select_ind((const AudioTune *)msgData);
            }
            break;
        case HLA_CHAN_INFO_IND:
            if (NULL != msgData && sizeof(ChanInfoInd) == msgSize) {
                sxm_hla_audio_process_chan_info_ind((const ChanInfoInd *)msgData);
            }
            break;
        case HLA_META_DATA_IND:
            if (NULL != msgData && sizeof(MetadataInd) == msgSize) {
                sxm_hla_audio_process_metada_ind((const MetadataInd *)msgData);
            }
            break;
        case HLA_IR_PLAYBACK_INFO_IND:
            if (NULL != msgData && sizeof(IRPlaybackInfoInd) == msgSize) {
                sxm_hla_audio_process_ir_playback_info_ind((const IRPlaybackInfoInd *)msgData);
            }
            break;
        case HLA_IR_PLAYBACK_METADATA_IND:
            if (NULL != msgData && sizeof(IRPlaybackMetadataInd) == msgSize) {
                sxm_hla_audio_process_ir_playback_metadata_ind((const IRPlaybackMetadataInd *)msgData);
            }
            break;
        case HLA_IR_RECORD_INFO_IND:
            if (NULL != msgData && sizeof(IRRecordInfoInd) == msgSize) {
                sxm_hla_audio_process_ir_record_info_ind((const IRRecordInfoInd *)msgData);
            }
            break;
        case HLA_IR_RECORD_METADATA_IND:
            if (NULL != msgData && sizeof(IRRecordMetadataInd) == msgSize) {
                sxm_hla_audio_process_ir_record_metadata_ind((const IRRecordMetadataInd *)msgData);
            }
            break;
        case HLA_BULLETIN_STATUS_IND:
            if (NULL != msgData && sizeof(BulletinStatusInd) == msgSize) {
                sxm_twn_process_bulletin_status_ind((const BulletinStatusInd *)msgData);
            }
            break;
        case HLA_FLASH_IND:
            if (NULL != msgData && sizeof(FlashInd) == msgSize) {
                sxm_sf_process_flash_ind((const FlashInd *)msgData);
            }
            break;
        case HLA_AUDIO_REQUEST_IND:
            if (NULL != msgData && sizeof(AudioRequestInd) == msgSize) {
                sxm_hap_process_audio_request_ind((const AudioRequestInd *)msgData);
            }
            break;
        case HLA_SEEK_IND:
            if (NULL != msgData && sizeof(SXMSeek) == msgSize) {
                sxm_seek_process_seek_ind((const SXMSeek *)msgData);
            }
            break;
#if (SXM_USE_WBMD && SXM_USE_WBMD_AUDIO)
        case HLA_WBMD_UPDATE:
            if (NULL != msgData && sizeof(UINT32) == msgSize) {
                sxm_hla_audio_process_wbmd_update((const UINT32 *)msgData);
            }
            break;
        case HLA_WBMD_CUT_CALLBACK_NOTIFY:
            if (NULL != msgData && sizeof(HLA_WBMD_CUT_NOTIFY) == msgSize) {
                sxm_seek_process_wbmd_cut_notification(((const HLA_WBMD_CUT_NOTIFY *)msgData)->cutType,
                        ((const HLA_WBMD_CUT_NOTIFY *)msgData)->mref);
            }
            break;
#endif
        default:
            break;
    }
}

#if (SXM_USE_WBMD && SXM_USE_WBMD_AUDIO)
void sxm_hla_audio_notify_wbmd_update_took_place(UINT32 mRef) {
    HLA_SEND(HLA_WBMD_UPDATE, mRef);
}

/*******************************************************************************
*
* Function    :  sxm_hla_wbmd_cut_callback
*
* Description :  a callback from the WBMD cut module to the HLA module
*
* Parameters  :  msgType - cut notification (SXM_WBMD_TYPE_CUT_TRIGGER_SENT,
*                          SXM_WBMD_TYPE_CUT_ARM_SENT,...,etc)
*                mref    - cut MREF
*
* Returns     : N/A
*
********************************************************************************/
static void sxm_hla_wbmd_cut_callback(int type, int mref) {

    HLA_WBMD_CUT_NOTIFY cutNotify;

    cutNotify.cutType = (UINT32) type;
    cutNotify.mref = (UINT32) mref;

    sxm_hla_audio_send_hla_message(HLA_WBMD_CUT_CALLBACK_NOTIFY, &cutNotify, sizeof(HLA_WBMD_CUT_NOTIFY));

}
#endif /* (SXM_USE_WBMD && SXM_USE_WBMD_AUDIO) */


#endif /* !SXM_USE_GEN8 */

