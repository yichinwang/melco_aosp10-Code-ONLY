
/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
 *
 *$Workfile:      sxm_cs8.c $
 *$Author(s):     Victor Abreu $
 *$Creation Date: 4/7/2018 $
 *
 *DESCRIPTION
 *
 *      Implementation file for Channel Scan service for GEN8.
 *
 *******************************************************************************/

#include "sxm_build.h"

#if (SXM_USE_GEN8)
#include "sxm_sxi8.h"
#include "sxm_cs8_defs.h"
#include "sxm_cs8_incl.h"
#include <audio8/sxm_hla_audio8_incl.h>
#include <util/sxm_callback_incl.h>
#include "util/sxm_audio_util_internal.h"
#include "util/sxm_retrofit.h"
#include <util/sxm_timers_incl.h>
#include <tunemix8/sxm_tm8_incl.h>
#include <hostplayback8/sxm_hap8_internal.h>


/* CS service message types */
typedef enum {
    CS_MODE_START,
    CS_MODE_STOP,
    CS_MODE_ABORT,
    CS_MODE_SKIP_FW,
    CS_MODE_SKIP_BK,
    CS_MODE_TIMER_EXP,
    CS_MODE_INTERNAL_ABORT, 
} CS_MSG_TYPE;

/* CS service state operational state */
typedef enum {
    CS_IN_IDLE_MODE = 0,                /** <inactive */
    CS_SCAN_STARTING_IN_PROGRESS,       /** <starting */
    CS_SCAN_NEXT_CHN_IN_PROGRESS,       /** <next channel to scan */
    CS_SCAN_FORWARD_IN_PROGRESS,        /** <forward operation  */
    CS_SCAN_BACK_IN_PROGRESS,           /** <forward operation  */
    CS_SCAN_IN_PROGRESS,                /** <scanning */
    CS_SCAN_ABORT_IN_PROGRESS,          /** <aborting the scan */
} CS_OP_STATE;


#define IS_CHAN_SCAN_IN_PROGRESS() ((service.state == CS_SCAN_IN_PROGRESS) || \
                                    (service.state == CS_SCAN_NEXT_CHN_IN_PROGRESS) || \
                                    (service.state == CS_SCAN_FORWARD_IN_PROGRESS) || \
                                    (service.state == CS_SCAN_BACK_IN_PROGRESS))

/* Channel Scan Configuration data */
typedef struct {
     UINT8 selType;
     UINT8 playSeconds;
     UINT8 catId;
     UINT8 scanDirection; 
     UINT8 chScanMap[CH_AVAIL_MAP_SIZE_BYTES];
} CS_CONFIG_SCAN;

/* Channel Scan service structure */
typedef struct
{
    /* operational state of channel scan service */
    CS_OP_STATE state;

    /* mechanism for stale state timeout */
    UINT8 nowPlayingDispatchCount;

    /* Now playing dispatch data */
    SXMModuleNowPlayingDispatch lastNowPlayingDispatch;

    /* playback timer handle */
    uint csTimerHandle;
    
    /* channel scan configuration */
    CS_CONFIG_SCAN configScan;

    /* starting SID */
    UINT16 startSid;

    /* scan channel and scan sid */
    UINT16 curScanChn;
    UINT16 curScanSid; 

    /* scratch pad area to get list of subscribed channels */
    SXMModuleChannelStatusDispatch chStatus;

    /* scratch pad area to get the list of tunable channels */
    UINT16 chAttribIndex;
    UINT16 chAttribCount;
    SXM_WBMD_CHANNEL_ATTR chAttrib;

    /* protection from multiple tread simultaneous access */
    SXMMutex_t dataMutex;

    /* A Caller-Defined function called when a CS Request has completed. */
    void(*request)(int, int);

    /* filter to control the number of WBMD callbacks*/
    byte filter;

    /* internal abort status */
    UINT8 internalAbortStatus; 

    /* TuneMix Play Status */
    BOOL tmInPlayStatus;

    /* notification callback registered by application */
    void(*appCallback)(int, int);

    /* controls if application callbacks are turned on */
    BOOL appCallbackEnabled;

} CS_SERVICE_STRUCT;


/* private data */
/* cs service attributes */
static CS_SERVICE_STRUCT service;

/* Helper macros for sending messages to the service
   1. CS_SEND(msg, var) to send a service specific message with data from 'var'
   2. CS_SEND(msg) to send a service specific message with no data
*/
#define CS_SEND(...) sxm_cs_send_message( \
    HLA_MSG_ARG_TYPE(__VA_ARGS__), \
    HLA_MSG_ARG_DATA_PTR(__VA_ARGS__), \
    HLA_MSG_ARG_DATA_SIZE(__VA_ARGS__))

#define CS_SEND_RET(...) (EXPAND(CS_SEND(__VA_ARGS__)) ? CS_REQ_SUCCESS : CS_REQ_FAIL_PROBLEM_QUEUEING_REQUEST)

static BOOL sxm_cs_send_message(CS_MSG_TYPE msgType, const void *msgData, uint msgSize);


/* private functions */
/* internal processing under hla audio thread context */
static void sxm_cs_process_start_req_int(const CS_CONFIG_SCAN *);
static void sxm_cs_process_stop_req_int(void);
static void sxm_cs_process_abort_req_int(void);
static void sxm_cs_process_internal_abort_req_int(void);
static void sxm_cs_process_skip_forward_req_int(void);
static void sxm_cs_process_skip_back_req_int(void);
static void sxm_cs_process_timer_expired_int(const UINT16 *pSid);

/* timer functions */
static void sxm_cs_timer_expired(void*);

/* application callback handling */
static void sxm_cs_req_app_callback(uint status);

/* helper search function */
static UINT32 sxm_cs_get_next_channel_list(void);
static UINT32 sxm_cs_find_next_channel(void);
static UINT32 sxm_cs_tune_next_channel(void);
static UINT32 sxm_cs_tune_start_channel(void);
static void sxm_cs_verify_channel_tuning_in_progress(const SXMModuleNowPlayingDispatch *pDispatch, CS_CALLBACK_TYPE typeSuccess, CS_CALLBACK_DETAIL detailSuccess, CS_CALLBACK_TYPE typeFail, CS_CALLBACK_DETAIL detailFail);
static void sxm_cs_verify_scan_in_progress(const SXMModuleNowPlayingDispatch *pDispatch);
static void sxm_cs_verify_abort_in_progress(const SXMModuleNowPlayingDispatch *pDispatch);
static void sxm_cs_go_idle(void);

void sxm_cs_stop_cs_duration_timer(void);

/* Private macros */
#define DATA_LOCK() sxm_mutex_lock(&service.dataMutex)
#define DATA_UNLOCK() sxm_mutex_unlock(&service.dataMutex)

#define ARG_TYPE(...) EXPAND(GET_ARG_1(__VA_ARGS__))
#define ARG_DETAIL(...) EXPAND(GET_ARG_2(__VA_ARGS__,CS_DETAIL_NONE))
#define ARG_SID(...) EXPAND(GET_ARG_3(__VA_ARGS__,0,0))

#define NOTIFY_APP(t,d,s) sxm_cs_req_app_callback(SET_CS_CALLBACK_STATUS_SID_CH(t,d,s))
#define NOTIFY(...) EXPAND(NOTIFY_APP(ARG_TYPE(__VA_ARGS__),ARG_DETAIL(__VA_ARGS__),ARG_SID(__VA_ARGS__)))


/* private definitions */
/* scan type */
#define CS_SCAN_CHAN_IN_CATID               0x04
#define CS_SCAN_INCLUDE_LIST                0x05

/* scan direction */
#define CS_SCAN_SKIP_BACK                   0x08
#define CS_SCAN_SKIP_FORWARD                0x09


/* scan channel found status */
#define CS_SCAN_CHN_NOT_FOUND               0x00
#define CS_SCAN_CHN_FOUND                   0x01

/* scan list found status */
#define CS_SCAN_CHN_LIST_NOT_FOUND          0x00
#define CS_SCAN_CHN_LIST_FOUND              0x01

/* channel tune status */
#define CS_SCAN_CHN_TUNE_NO_GOOD            0x00
#define CS_SCAN_CHN_TUNE_IN_PROGRESS        0x01

/* internal abort status */
#define CS_SCAN_INTERNAL_ABORT_NO_REQUEST   0x00
#define CS_SCAN_INTERNAL_ABORT_REQUEST      0x01



/*******************************************************************************
 *
 * Function    :  sxm_cs_start
 *
 * Description :  This function starts Channel Scan service.
 *
 * Parameters  :
 *             :  callback = pointer to callback function which will get called when application
 *             :  need to be notified by the service.
 *
 * Returns     :  SXM_E_OK on successful start error code otherwise
 *
 * Note        :  A part of HLA initialization procedure
 *             :  Executed under exclusive lock. Must be free of other HLA locks.
 ********************************************************************************/
int sxm_cs_start(void(*callback)(int, int)) {

    int rc = SXM_E_NOMEM;

    /* initialize service memory */
    memset(&service, 0, sizeof(service));

    if (sxm_mutex_init(&service.dataMutex, SXM_MUTEX_TYPE_RECURSIVE) == SXM_EPAL_OK) {
        /* now create scan timer */
        if (sxm_timers_create_timer(PLAY_SEC_MAX, &service.csTimerHandle, ONESHOT, sxm_cs_timer_expired, NULL)) {

            /* data mutex and timer successfully created */
            service.appCallback = callback;
            service.appCallbackEnabled = TRUE;
            service.internalAbortStatus = CS_SCAN_INTERNAL_ABORT_NO_REQUEST;
            service.state = CS_IN_IDLE_MODE;
            rc = SXM_E_OK;
        }
        else {

            /* timer creation failure */
            sxm_mutex_destroy(&service.dataMutex);
        }        
    }

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_cs_stop
 *
 * Description :  This function stops Channel Scan service and frees up its resources.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :  A part of HLA termination procedure
 *             :  Executed under exclusive lock. Must be free of other HLA locks.
 ********************************************************************************/
void sxm_cs_stop(void) {

    /* set state back to idle */
    service.state = CS_IN_IDLE_MODE;

    /* free up mutex */
    sxm_mutex_destroy(&service.dataMutex);

    /* free up the timer */
    sxm_timers_stop_timer(service.csTimerHandle);
    sxm_timers_delete_timer(service.csTimerHandle);

    service.request = NULL;
    service.appCallbackEnabled = FALSE;
}


/*******************************************************************************
 *
 * Function    :  sxm_cs_request
 *
 * Description :  This function is used to get a callback function to the basic audio thread to 
 *                      to inform of new channel change 
 *
 * Parameters  :
 *
 * Returns     :
 *
*
 ********************************************************************************/
int sxm_cs_request(void(*request)(int, int), UINT8 filter) {

    int rc = SXM_E_OK;

    if(request == NULL) {
        rc = SXM_E_FAULT;
    } else {
        DATA_LOCK();
       service.request = request; 
       service.filter = filter;
       DATA_UNLOCK();
    }

    return rc; 
}

/*******************************************************************************
 *
 * Function    :  sxm_cs_is_cs_active
 *
 * Description :  This function whether the CS is in the active state 
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        : 
 *
 ********************************************************************************/
BOOL sxm_cs_is_cs_active(void) { 

    BOOL csActive;

    if(service.state == CS_IN_IDLE_MODE) {
        /* there is no active scanning in progress */
        csActive = FALSE; 
    } 
    else {
        /* scanning in progress  */
        csActive = TRUE; 
        
    }
    
    return csActive; 
}

/***************************************************************************//**
 *
 * \brief Starts channel scan for all channels.
 *
 *  This is a non-blocking call. Callback will be used to notify application
 *  start was successfull.
 *
 * \param[in] playSeconds time is sec for each scan item to be played
 *
 * \return SXM_E_OK if request was valid and parameters were validated and
 *         service is in the right state for this operation. Error code otherwise.
 *
 ********************************************************************************/
CS_REQ_STATUS sxm_cs_start_all_chan_scan(UINT8 playSeconds) {

    return sxm_cs_start_category_scan(playSeconds,SXI_CATID_ALL_NUM);
    
}

/***************************************************************************//**
 *
 * \brief Starts channel scan for all channels.
 *
 *  This is a non-blocking call. Callback will be used to notify application
 *  start was successfull.
 *
 * \param[in] playSeconds time is sec for each scan item to be played
 * \param[in] catId       category to be scanned
 *
 * \return SXM_E_OK if request was valid and parameters were validated and
 *         service is in the right state for this operation. Error code otherwise.
 *
 ********************************************************************************/
CS_REQ_STATUS sxm_cs_start_category_scan(UINT8 playSeconds, INT32 catId) {

    CS_REQ_STATUS rc = CS_REQ_SUCCESS;
    CS_CONFIG_SCAN configScan;
    
     /* make sure service is up and running */
     SERVICE_LOCK_SHARED();
     if (IS_SERVICE_RUNNING_OK()) {
    
         if (IS_IN_RANGE(playSeconds, PLAY_SEC_MIN, PLAY_SEC_MAX) &&
            (((catId >= SXI_CATID_MIN_NUM) && (catId <= SXI_CATID_MAX_NUM)) || (catId == SXI_CATID_ALL_NUM)))  {
             
             configScan.selType = CS_SCAN_CHAN_IN_CATID;
             configScan.playSeconds = playSeconds;
             configScan.catId = (UINT8)catId;
             memset(configScan.chScanMap, 0xFF, CH_AVAIL_MAP_SIZE_BYTES);
    
             /* issue request to do start of all channel scan */
             if (!CS_SEND(CS_MODE_START, configScan)) {
                 rc = CS_REQ_FAIL_PROBLEM_QUEUEING_REQUEST;
             }
 
         } else {
             rc = CS_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM;
         }
         
     } else {
         rc = CS_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
     }
     
     SERVICE_UNLOCK();
    
     return rc;

}

/***************************************************************************//**
 *
 * \brief Starts list channel scan.
 *
 *  This is a non-blocking call. Callback will be used to notify application
 *  start was successfull.
 *
 * \param[in] playSeconds time is sec for each scan item to be played
 * \param[in] sidCount    number of entries in array of SID's
 * \param[in] sidList     pointer to array of SID's
 *
 * \return SXM_E_OK if request was valid and parameters were validated and
 *         service is in the right state for this operation. Error code otherwise.
 *
 ********************************************************************************/
CS_REQ_STATUS sxm_cs_start_channel_list_scan(UINT8 playSeconds, INT32 sidCount, UINT16 *sidList) {

    CS_REQ_STATUS rc = CS_REQ_SUCCESS;
    CS_CONFIG_SCAN configScan;
    UINT16 sid, sid_index, totalSidAdded;
    UINT8 byteToSet, maskToSet;

    /* make sure service is up and running */
    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        if ((IS_IN_RANGE(playSeconds, PLAY_SEC_MIN, PLAY_SEC_MAX)) &&
            (IS_IN_RANGE(sidCount, CONFIG_MIN_SID_COUNT, SXI_SP_MAX_SID)) &&
            (sidList != NULL)) {

            configScan.selType = CS_SCAN_INCLUDE_LIST;
            configScan.playSeconds = playSeconds;
            configScan.catId = SXI_CATID_ALL_NUM;
            memset(configScan.chScanMap, 0, CH_AVAIL_MAP_SIZE_BYTES);

            totalSidAdded = 0;
            
            for (sid_index = 0; sid_index < sidCount; sid_index++) {
            
                sid = sidList[sid_index];
            
                if ((sid > 0) && (sid <= SXI_SP_MAX_SID)) {
                    byteToSet = (UINT8)((CH_AVAIL_MAP_SIZE_BYTES - 1) - (sid >> 3));
                    maskToSet = (UINT8)(0x01 << (sid & 0x07));
                    configScan.chScanMap[byteToSet] |= maskToSet;
                    totalSidAdded++;
                }
            }

            /* issue request to do start of all channel scan */
            if(totalSidAdded >= CONFIG_MIN_SID_COUNT) {
                if (!CS_SEND(CS_MODE_START, configScan)) {
                    rc = CS_REQ_FAIL_PROBLEM_QUEUEING_REQUEST;
                }
            }
            else {

                rc = CS_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM;
            }
            
        } else {
            rc = CS_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM;
        }
    } else {
        rc = CS_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
    }
    SERVICE_UNLOCK();

    return rc;

}

/***************************************************************************//**
 *
 * \brief Requests a operation to be performed by the channel scan service.
 *
 * \param[in] reqType type of supported request.
 *
 * \return SXM_E_OK on successful request command and error code otherwise.
 *
 * \note This is non blocking call and callback is used to notify application
 *       after request is fully processed.
 *
 ********************************************************************************/
CS_REQ_STATUS sxm_cs_issue_op_req(CS_REQ_TYPE reqType) {

    CS_REQ_STATUS reqStatus;

    /* make sure service is running ok */
    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        switch (reqType) {
            case CS_STOP_SCAN:
                reqStatus = CS_SEND_RET(CS_MODE_STOP);
                break;
            case CS_ABORT_SCAN:
                reqStatus = CS_SEND_RET(CS_MODE_ABORT);
                break;
            case CS_SKIP_FORWARD:
                reqStatus = CS_SEND_RET(CS_MODE_SKIP_FW);
                break;
            case CS_SKIP_BACK:
                reqStatus = CS_SEND_RET(CS_MODE_SKIP_BK);
                break;
            default:
                reqStatus = CS_REQ_FAIL_NOT_SUPPORTED;
                break;
        }
    } else {
        reqStatus = CS_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
    }
    SERVICE_UNLOCK();

    return reqStatus;
}


/*******************************************************************************
 *
 * Function    :  sxm_cs_internal_abort_req
 *
 * Description :  This function handles expiry of channel scan timer
 *
 * Parameters  :
 *
 * Returns     :
 *             :
 * Note        :
 ********************************************************************************/
void sxm_cs_internal_abort_req(void) {
    CS_REQ_STATUS reqStatus;

    if(service.state != CS_IN_IDLE_MODE) {
        service.internalAbortStatus = CS_SCAN_INTERNAL_ABORT_REQUEST;
        reqStatus = CS_SEND_RET(CS_MODE_INTERNAL_ABORT);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_cs_timer_expired
 *
 * Description :  This function handles expiry of channel scan timer
 *
 * Parameters  :
 *
 * Returns     :
 *             :
 * Note        :
 ********************************************************************************/
static void sxm_cs_timer_expired(void *pArg) {

     UINT16 sid; 
    
    /* It is time to scan another channel */
    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {

        sid =(UINT16)(size_t)pArg;
        CS_SEND(CS_MODE_TIMER_EXP, sid);

    }
    
    SERVICE_UNLOCK();
}

/*******************************************************************************
 *
 * Function    :  sxm_cs_process
 *
 * Description :  CS service processing done here.
 *
 * Parameters  :
 *             :  msgType = type of message
 *             :  msgData = message data
 *             :  msgSize = message data size
 *
 * Returns     :
 *
 * Note        :  Executed in the context of HLA service thread, all private data
 *                are valid and HLA is running for sure. No extra checks
 *                needed here and in the callees.
 ********************************************************************************/
void sxm_cs_process(uint msgType, const void * msgData, uint msgSize) {

    switch(msgType) {
        case CS_MODE_START:
            if (NULL != msgData && sizeof(CS_CONFIG_SCAN) == msgSize) {
                sxm_cs_process_start_req_int((const CS_CONFIG_SCAN *)msgData);
            }
            break;
        case CS_MODE_TIMER_EXP:
            if (NULL != msgData && sizeof(UINT16) == msgSize) {
                sxm_cs_process_timer_expired_int((const UINT16 *)msgData);
            }
            break;
        case CS_MODE_SKIP_FW:
            sxm_cs_process_skip_forward_req_int();
            break;
        case CS_MODE_SKIP_BK:
            sxm_cs_process_skip_back_req_int();
            break;
        case CS_MODE_STOP:
            sxm_cs_process_stop_req_int();
            break;
        case CS_MODE_ABORT:
            sxm_cs_process_abort_req_int();
            break;
       case CS_MODE_INTERNAL_ABORT:
           sxm_cs_process_internal_abort_req_int();
           break;

        default:
            break;
    }
}


/*******************************************************************************
 *
 * Function    :  sxm_cs_process_start_req_int
 *
 * Description :  This function does actual starting of list channel scan mode for a category.
 *
 * Parameters  :  pData = pointer to start configuration
 *             :  scanStartType = type of scan being started
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_cs_process_start_req_int(const CS_CONFIG_SCAN *configScan) {

    UINT16 curScanChn;
    UINT16 curScanSid;
    UINT8 curScanCat; 

    /* make sure not in a middle of processing previous request */
    if (service.state == CS_IN_IDLE_MODE) {

        /* save the new scan configuration */
        service.configScan = *configScan;

        /* extract the current playing sid and save it just in case the user aborts the scan and 
             need to return back to the current playing sid */
        if(sxm_audio_extract_sid(&curScanSid) == SXM_E_OK) {

            /* got a current playing sid */
            service.startSid = curScanSid;
            
        } else {
        
            /* fail to get a current playing sid, lets default to sid 1 */
            service.startSid = 1; 
         }

        /* get tunemix status */
        service.tmInPlayStatus = sxm_tm_in_play_on();

        /* initialize the scan channel number and sid */
        service.curScanChn = 0;
        service.curScanSid = 0;

        /* lets get the starting sid number  --
             FOR ALL CHANNELS  (CS_SCAN_CHAN_IN_CATID,SXI_CATID_ALL_NUM)  --  the start scan channel number is current tuned channel  */
        if((curScanSid != 0) &&
            ((service.configScan.selType == CS_SCAN_CHAN_IN_CATID) && (service.configScan.catId == SXI_CATID_ALL_NUM)) &&
            (sxm_wbmd_ch_entry_extract_channel_value(curScanSid, &curScanChn) == SXM_E_OK)) {
            service.curScanChn = curScanChn;
            service.curScanSid = curScanSid;
        } 
        
        /* default scanning at start to always to the forward direction */
        service.configScan.scanDirection = CS_SCAN_SKIP_FORWARD;

        /* lets try to tune the next channel */
        if(sxm_cs_tune_next_channel() == CS_SCAN_CHN_TUNE_IN_PROGRESS) {

            /* channel tuned successful , but lets wait for the now playing dispatch for confirmation */
            service.state = CS_SCAN_STARTING_IN_PROGRESS;
        }
        else {
            
            NOTIFY(CS_OPERATION_REQ_FAIL, CS_START_FAIL);
        }
        
    }
    /* If scanning is already started and the user wants to change the scanning configuration (category ID, scanning selection, etc),
        then lets restart scanning with the new configuration */
    else if (((service.state == CS_SCAN_NEXT_CHN_IN_PROGRESS) || (service.state == CS_SCAN_IN_PROGRESS)) &&
              (service.internalAbortStatus == CS_SCAN_INTERNAL_ABORT_NO_REQUEST)) {

       /* temp save the current scan category */
       curScanCat = service.configScan.catId;

        /* first lets default scanning back to the default state of IDLE */
        sxm_cs_go_idle();

        /* save the new scan configuration */
        service.configScan = *configScan;

        /* initialize the scan channel number and sid */
        if((service.configScan.selType == CS_SCAN_INCLUDE_LIST) ||
            ((service.configScan.selType == CS_SCAN_CHAN_IN_CATID) && (service.configScan.catId != curScanCat))) {

            /* reset the current scan intialization channel and sid so to start on top of the category list or provided user list */
            service.curScanChn = 0;
            service.curScanSid = 0;
        }
        
        /* default scanning at start to always to the forward direction */
        service.configScan.scanDirection = CS_SCAN_SKIP_FORWARD;

        /* lets try to tune the next channel */
        if(sxm_cs_tune_next_channel() == CS_SCAN_CHN_TUNE_IN_PROGRESS) {
        
            /* channel tuned successful , but lets wait for the now playing dispatch for confirmation */
            service.state = CS_SCAN_STARTING_IN_PROGRESS;
        }
        else {
            
            NOTIFY(CS_OPERATION_REQ_FAIL, CS_START_FAIL);
        }
    }
    else { 
        
        NOTIFY(CS_OPERATION_REQ_FAIL, CS_BUSY_PROCESSING_PREV_REQ);
    }
    
}


/*******************************************************************************
 *
 * Function    :  sxm_cs_process_timer_expired_int
 *
 * Description :  This function does actual starting of list channel scan mode for a category.
 *
 * Parameters  :  pData = pointer to start configuration
 *             :  scanStartType = type of scan being started
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_cs_process_timer_expired_int(const UINT16 *pSid) {

    /* Is it scanning ? */
    /* Is it scanning the same SID for the given scan interval ? */
    if ((service.state == CS_SCAN_IN_PROGRESS) && (service.curScanSid == *pSid)) {

        /* lets try to tune the next channel */
        if(sxm_cs_tune_next_channel() == CS_SCAN_CHN_TUNE_IN_PROGRESS) {
            
            /* channel tuned successful , but lets wait for the now playing dispatch for confirmation */
            service.state = CS_SCAN_NEXT_CHN_IN_PROGRESS;
            NOTIFY(CS_OPERATION_NEXT_CHN_IN_PROGRESS,CS_NEXT_CHN_IN_PROGRESS,service.curScanSid);
            
        }
        else {

            /* channel tuned failed, lets abort the scan */
            sxm_cs_go_idle();
            NOTIFY(CS_ABORTED_BY_MODULE);
        }
    }
}


/*******************************************************************************
 *
 * Function    :  sxm_cs_process_skip_forward_req_int
 *
 * Description :  This function does actual skipping forward channel scan mode when it is active.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :  Successful callback only occurs after indication is received and it is good.
 ********************************************************************************/
static void sxm_cs_process_skip_forward_req_int(void) {

    /* Is it scanning in process ? */
    /* Is it selecting the next channel  (scan timer previously expired) ? */
    if (service.state == CS_SCAN_IN_PROGRESS) {

        /* change the direction in the "forward" direction  */
        service.configScan.scanDirection = CS_SCAN_SKIP_FORWARD;

        /* lets try to tune the next channel */
        if(sxm_cs_tune_next_channel() == CS_SCAN_CHN_TUNE_IN_PROGRESS) {

            /* stop the timer */
            sxm_timers_stop_timer(service.csTimerHandle);
            
            /* channel tuned successful , but lets wait for the now playing dispatch for confirmation */
            service.state = CS_SCAN_FORWARD_IN_PROGRESS;
       }
       else {

            NOTIFY(CS_OPERATION_REQ_FAIL, CS_SKIP_FORWARD_FAIL, service.curScanSid);
        }
        
    }
    else { 
        
        NOTIFY(CS_OPERATION_REQ_FAIL, CS_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE, service.curScanSid);
    }
    
}

/*******************************************************************************
 *
 * Function    :  sxm_cs_process_skip_back_req_int
 *
 * Description :  This function does actual skipping back channel scan mode when it is active.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :  Successful callback only occurs after indication is received and it is good.
 ********************************************************************************/
static void sxm_cs_process_skip_back_req_int(void) {

    /* Is it scanning in process ? */
    /* Is it selecting the next channel  (scan timer previously expired) ? */
    if (service.state == CS_SCAN_IN_PROGRESS) {

        /* change the direction in the "back" direction  */
        service.configScan.scanDirection = CS_SCAN_SKIP_BACK;

        /* lets try to tune the next channel */
        if(sxm_cs_tune_next_channel() == CS_SCAN_CHN_TUNE_IN_PROGRESS) {

            /* stop the timer */
            sxm_timers_stop_timer(service.csTimerHandle);
            
            /* channel tuned successful , but lets wait for the now playing dispatch for confirmation */
            service.state = CS_SCAN_BACK_IN_PROGRESS;

        } else {

            NOTIFY(CS_OPERATION_REQ_FAIL, CS_SKIP_BACK_FAIL);
        }
        
    }
    else { 
        
        NOTIFY(CS_OPERATION_REQ_FAIL, CS_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE, service.curScanSid);
    }

}

/*******************************************************************************
 *
 * Function    :  sxm_cs_process_stop_req_int
 *
 * Description :  This function does actual stopping of channel scan mode when it is active.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :  Successful callback only occurs after indication is received and it is good.
 ********************************************************************************/
static void sxm_cs_process_stop_req_int(void) {

    if (IS_CHAN_SCAN_IN_PROGRESS()) {

        /* back to idle mode */
        sxm_cs_go_idle();

        NOTIFY(CS_OPERATION_REQ_SUCCESS, CS_STOP_SUCCESS, service.curScanSid);
    }
    else { 
        
        NOTIFY(CS_OPERATION_REQ_FAIL, CS_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_cs_process_abort_req_int
 *
 * Description :  This function does actual aborting of channel scan mode when it is active.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :  Successful callback only occurs after indication is received and it is good.
 ********************************************************************************/
static void sxm_cs_process_abort_req_int(void) {

    if (service.state != CS_IN_IDLE_MODE) {
        
        /* stop the timer */
        sxm_timers_stop_timer(service.csTimerHandle);

        /* application requested abortion of the CS scan, lets try to tune the channel before 
        we started  the scan */
        /* Was the tunemix channel playing when channel scan was started ? */
        if (service.tmInPlayStatus == TRUE) {

            /* returning back to tunemix, lets put channel scan in idle mode */
            sxm_cs_go_idle();

            NOTIFY(CS_OPERATION_REQ_SUCCESS,CS_ABORT_TUNEMIX);

            /* lets try to return back to the tunemix channel that was playing before 
                    channel scan */
           sxm_tm_restart_channel_tune();
            
        /* Is it possible to return back to the channel before we start the scan ? */
        } else if(sxm_cs_tune_start_channel() == CS_SCAN_CHN_TUNE_IN_PROGRESS) {
            
            /* YES  -- it is possible to return back to channel before the scan*/
            service.state = CS_SCAN_ABORT_IN_PROGRESS;

       } else {

            /*  Not able to return back to chback to idle mode */
            sxm_cs_go_idle();

            NOTIFY(CS_OPERATION_REQ_FAIL,CS_ABORT_FAIL,service.startSid);
        }

    } else { 
        
        NOTIFY(CS_OPERATION_REQ_FAIL, CS_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
    }
    
}

/*******************************************************************************
 *
 * Function    :  sxm_cs_process_internal_abort_req_int
 *
 * Description :  This function does actual aborting of channel scan mode when it is active.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :  Successful callback only occurs after indication is received and it is good.
 ********************************************************************************/
static void sxm_cs_process_internal_abort_req_int(void) {

     if (service.state != CS_IN_IDLE_MODE) {
        
        /* back to idle mode */
        sxm_cs_go_idle();

       /* report exit to application */
       NOTIFY(CS_ABORTED_BY_MODULE);
        
    } else {
    
        /* for roboutness, make sure the internal stop flag is cleared */
        service.internalAbortStatus = CS_SCAN_INTERNAL_ABORT_NO_REQUEST;
        
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_cs_tune_next_channel
 *
 * Description :  This function tunes to the next channel 
 *
 * Parameters  : None
 *
 * Returns     : None
 *
 * Note        :
 ********************************************************************************/
static UINT32 sxm_cs_tune_next_channel(void) {

    UINT32 nextChnTuneStatus = CS_SCAN_CHN_TUNE_NO_GOOD;

    /* get subscriber channel bitmap */
    /* sorted the channel bitmap list for a given category and return back the sorted list with sid for channels */
    /* Is there at least two channels to scan ? */
    /* Tune is not allowed during Host Playback */   
    if ((sxm_hap_is_playback_in_progress() == FALSE) && 
        (service.internalAbortStatus == CS_SCAN_INTERNAL_ABORT_NO_REQUEST) && 
        (sxm_cs_find_next_channel() == CS_SCAN_CHN_FOUND)) {

         /* lets tune to the next channel */
         switch (sxm_sxi8_audio_select_dispatch(SXI8_BEGIN_SEQUENTIAL_PLAYBACK_TUNE_START,
                                                service.chAttrib.id[service.chAttribIndex].sid, 
                                                sxm_hap_get_audio_dispatch_extcmd(), 0, 0, 0, 0, 0, 0)) {
             case SXM_E_OK:
                 /* wait for now playing dispatch to consider channel tune operation completed. */
                 DATA_LOCK();
                 service.curScanChn = service.chAttrib.id[service.chAttribIndex].chnNum;
                 service.curScanSid = service.chAttrib.id[service.chAttribIndex].sid;
                 DATA_UNLOCK();
                 service.nowPlayingDispatchCount = 0;
                 nextChnTuneStatus = CS_SCAN_CHN_TUNE_IN_PROGRESS;
                 break;
                 
             case SXM_E_TIMEOUT:
                 NOTIFY(CS_OPERATION_REQ_FAIL,CS_FAIL_SXI_TIMEOUT,service.curScanSid);
                 break;
              
             case SXM_E_ERROR:
             default:
                 NOTIFY(CS_OPERATION_REQ_FAIL,CS_FAIL_SXI_ERROR, service.curScanSid);
                 break;
         }
         
    } else {
    
        /* insufficient channels to scan  (less than two channels to scan) */
        NOTIFY(CS_NO_SCAN_CONTENT_AVAILABLE,CS_DETAIL_NONE,service.curScanSid);
    }

    return nextChnTuneStatus;
    
} 

/*******************************************************************************
 *
 * Function    :  sxm_cs_find_next_channel
 *
 * Description :  This function finds the next channel to scan 
 *
 * Parameters  : None
 *
 * Returns     : None
 *
 * Note        :
 ********************************************************************************/
static UINT32 sxm_cs_find_next_channel(void) {

    UINT32 nextChnFoundStatus = CS_SCAN_CHN_NOT_FOUND; 

    /* get subscriber channel bitmap */
    /* sorted the channel bitmap list for a given category and return back the sorted list with sid for channels */
    /* Is there at least two channels to scan ? */
    if (sxm_cs_get_next_channel_list() == CS_SCAN_CHN_LIST_FOUND) {
        /****************************************************************************************/
        /* CASE # 1: THE NEW CHANNEL LIST SHIFTED TO HIGHER CHANNEL NUMBERS (shifted to bottom of list) */
        /****************************************************************************************/
        /****************************************************************************************/
        /* CASE # 2: THE NEW CHANNEL LIST SHIFTED TO LOWER CHANNEL NUMBERS (shifted to top of list)        */
        /****************************************************************************************/
        /* Is the current scan channel number outside the range of the new list  ? */
        /* Did the entire new channel list shifted down  or shifted up ? */
        if((service.curScanChn < service.chAttrib.id[0].chnNum)|| (service.curScanChn > service.chAttrib.id[service.chAttribCount - 1].chnNum)) {

             /* FORWARD DIRECTON SCANNING */
            if(service.configScan.scanDirection == CS_SCAN_SKIP_FORWARD) {
                /* to top of new list */
                service.chAttribIndex = 0;
            } 
            /* BACKWARD DIRECTON SCANNING  */
            else {
                service.chAttribIndex = (UINT16)(service.chAttribCount - 1);
            }

            /* FOUND NEXT CHANNEL TO TUNE */
            nextChnFoundStatus = CS_SCAN_CHN_FOUND;
        }    
        /****************************************************************************************/
        /* CASE # 3: THE NEW CHANNEL LIST IN SIMILIAR RANGE AS BEFORE                                                   */
        /****************************************************************************************/
        else {
            /* FIND THE NEXT CHANNEL TO SCAN --- using the current scan channels as starting reference  */
            for (service.chAttribIndex = 0; service.chAttribIndex < service.chAttribCount; service.chAttribIndex++) {
                
                /* Is the current channel scan  present ? */
                if (service.curScanChn == service.chAttrib.id[service.chAttribIndex].chnNum) {
                    /***********************************/
                    /* CURRENT SCAN CHANNEL IS PRESENT */
                    /***********************************/
                   if(service.configScan.scanDirection == CS_SCAN_SKIP_FORWARD) {
                        /* FORWARD DIRECTON SCANNING */
                        if(service.chAttribIndex  == service.chAttribCount -1) {
                            /* to the top of the list */
                            service.chAttribIndex = 0;
                        }
                        else {
                            service.chAttribIndex++;
                        }
                    } 
                    else {
                        /* BACKWARD DIRECTON SCANNING  */
                        if(service.chAttribIndex == 0) {
                            /* to the bottom of the list */
                            service.chAttribIndex = (UINT16)(service.chAttribCount - 1);  
                       }
                       else {
                            /* next less channel number */
                           service.chAttribIndex--;
                       }
                   }
                    
                   /* FOUND NEXT CHANNEL TO TUNE */
                   nextChnFoundStatus = CS_SCAN_CHN_FOUND;
                   break;
                }
                
                /* Is it greater than the current channel ? */
                else if(service.curScanChn < service.chAttrib.id[service.chAttribIndex].chnNum) {
                    /***********************************/
                    /* CURRENT SCAN CHANNEL IS MISSING */
                    /***********************************/
                    /* It seems the previous scan channel was missing from the new updated channel list */

                    /* FORWARD DIRECTON SCANNING  ---
                                  Since this channel on the list  is greater than the previous scan channel, found the next channel in 
                                  the forward directon */
                   /* NO FURTHER PROCESSING NEEDED FOR FORWARD DIRECTION, ALREADY GOT CORRECT INDEX */
                    
                    /* BACKWARD DIRECTON SCANNING  */
                    if(service.configScan.scanDirection == CS_SCAN_SKIP_BACK) {

                        if(service.chAttribIndex == 0) {
                            service.chAttribIndex = (UINT16)(service.chAttribCount - 1); 
                       }
                        else {
                            service.chAttribIndex--;
                       }
                    }

                    /* FOUND NEXT CHANNEL TO TUNE */
                    nextChnFoundStatus = CS_SCAN_CHN_FOUND;
                    break;
                }
            }
        }
    }

    return nextChnFoundStatus;
    
}

/*******************************************************************************
 *
 * Function    :  sxm_cs_get_channel_list
 *
 * Description :  This function finds the next channel to scan 
 *
 * Parameters  : None
 *
 * Returns     : None
 *
 * Note        :
 ********************************************************************************/
static UINT32 sxm_cs_get_next_channel_list(void) {

    UINT32 nextChnListStatus = CS_SCAN_CHN_LIST_NOT_FOUND;
    UINT8 sidlist_index;
    UINT8 overrides = SXI_OVERRIDE_ALL_DISABLED;

    /* get all subscripted channels */
    /* Is there subscripted channels ? */
    if (sxm_sxi8_channel_status_dispatch_extract(&service.chStatus) == SXM_E_OK) {

        /* YES -- At least some subscribed */
        /* Is there additional filtering list inputted by the user ? */
        if(service.configScan.selType == CS_SCAN_INCLUDE_LIST) {
            /*lets further filter the list */
            for(sidlist_index = 0; sidlist_index < CH_AVAIL_MAP_SIZE_BYTES; sidlist_index++) {

                service.chStatus.chAvailMap[sidlist_index] = 
                    service.chStatus.chAvailMap[sidlist_index] & 
                    service.configScan.chScanMap[sidlist_index];
            }
        }

        /* out of Abundance of caution, make sure channel 0 is not include in the scan list */
        service.chStatus.chAvailMap[CH_AVAIL_MAP_SIZE_BYTES - 1] = 
            service.chStatus.chAvailMap[CH_AVAIL_MAP_SIZE_BYTES - 1] & 0xFE;

        /* for all channel scan, also remove channel 1 */
        if((service.configScan.selType == CS_SCAN_CHAN_IN_CATID) && (service.configScan.catId == SXI_CATID_ALL_NUM)) {
            /* in all channel scan, lets remove channel 1 from the list */
            service.chStatus.chAvailMap[CH_AVAIL_MAP_SIZE_BYTES - 1] = 
                service.chStatus.chAvailMap[CH_AVAIL_MAP_SIZE_BYTES - 1] & 0xFC;
        }

        /* filter the subscripted channels list for a given category */
        sxm_audio_extract_overrides_internal(&overrides);

        /*Since skip and unrestricted filtering is NOT allowed  when returning to start channel, then lets automatically overrides skip and unrestricted 
                 By automatically overriding then there is NO filtering for skip or unrestricted channels */
        overrides = (UINT8)(overrides | ((1<<SKP_BIT) | (1<<UNR_BIT)));
        overrides = (UINT8)(overrides & (~(1<< UNS_BIT)));
        
        if (sxm_audio_extract_ch_wattr_sort_chnum(service.configScan.catId, overrides, 
            (UINT8 *)service.chStatus.chAvailMap, &service.chAttribCount, &service.chAttrib) == SXM_E_OK) {

            /* Is there a least two channels in the list ? */
            if(service.chAttribCount >= CONFIG_MIN_SID_COUNT) {
                nextChnListStatus = CS_SCAN_CHN_LIST_FOUND;
            }
        }
    }
    
    return nextChnListStatus;

}


/*******************************************************************************
 *
 * Function    :  sxm_cs_tune_start_channel
 *
 * Description :  This function tunes to the start channel 
 *
 * Parameters  : None
 *
 * Returns     : None
 *
 * Note        :
 ********************************************************************************/
static UINT32 sxm_cs_tune_start_channel(void) {

    UINT32 startChnTuneStatus = CS_SCAN_CHN_TUNE_NO_GOOD;
    UINT8 overrides = SXI_OVERRIDE_ALL_DISABLED;
    BOOL startSidFound = FALSE;
    UINT16 chAttribIndex; 

    /* Is hap playing ?  */
    if ((sxm_hap_is_playback_in_progress() == FALSE) && 
        (service.internalAbortStatus == CS_SCAN_INTERNAL_ABORT_NO_REQUEST)) {

         /* get all subscripted channels */
         /* Is there subscripted channels ? */
         if ((service.startSid != 0) && (sxm_sxi8_channel_status_dispatch_extract(&service.chStatus) == SXM_E_OK)) {

            /* out of Abundance of caution, make sure channel 0 is not include in the scan list */
            service.chStatus.chAvailMap[CH_AVAIL_MAP_SIZE_BYTES - 1] = 
                service.chStatus.chAvailMap[CH_AVAIL_MAP_SIZE_BYTES - 1] & 0xFE;
            
             /* lets get othe overrides   */
             sxm_audio_extract_overrides_internal(&overrides);

             /*Since skip and unrestricted filtering is NOT allowed  when returning to start channel, then lets automatically overrides skip and unrestricted 
                     By automatically overriding then there is NO filtering for skip or unrestricted channels */
            overrides = (UINT8)(overrides | ((1<<SKP_BIT) | (1<<UNR_BIT)));
            overrides = (UINT8)(overrides & (~(1<< UNS_BIT)));
            
             if (sxm_audio_extract_ch_wattr_sort_chnum(SXI_CATID_ALL_NUM, overrides, 
                 (UINT8 *)service.chStatus.chAvailMap, &service.chAttribCount, &service.chAttrib) == SXM_E_OK) {

                 /* Is start channel on the list ? */
                 for(chAttribIndex = 0; chAttribIndex < service.chAttribCount; chAttribIndex++) {
                    
                    /* Is the sid in the list ? */
                   if(service.chAttrib.id[chAttribIndex].sid == service.startSid) {
                        startSidFound = TRUE;
                        break;
                    }
                }
            }
        }


         /* if start sid is missing from the channel lineup, then lets select channel 1 */
         if(startSidFound == FALSE) {
            service.startSid = 1; 
         }
  
         /* lets tune to the first channel */
         switch (sxm_sxi8_audio_select_dispatch(SXI8_BEGIN_SEQUENTIAL_PLAYBACK_TUNE_START, service.startSid, 
                                                sxm_hap_get_audio_dispatch_extcmd(), 0, 0, 0, 0, 0, 0)) {
            
             case SXM_E_OK:
                 /* wait for now playing dispatch to consider channel tune operation completed. */
                 service.nowPlayingDispatchCount = 0;
                 startChnTuneStatus = CS_SCAN_CHN_TUNE_IN_PROGRESS;
                 break;
                 
             case SXM_E_TIMEOUT:
                 NOTIFY(CS_OPERATION_REQ_FAIL,CS_FAIL_SXI_TIMEOUT,service.startSid);
                 break;
              
             case SXM_E_ERROR:
             default:
                 NOTIFY(CS_OPERATION_REQ_FAIL,CS_FAIL_SXI_ERROR, service.startSid);
                 break;
         }
    }

    return startChnTuneStatus;
    
} 


/*******************************************************************************
 *
 * \brief This function processes a Now Playing dispatch.
 *
 * The function determines which CS state is current and takes appropriate 
 * action based on that state. If CS is playing and the dispatch has new Cut
 * or Progress data then notify the user. If TS is trying to tune a channel
 * then determine if it was successful or not.
 *
 * \param[in] pDispatch     Now Playing dispatch data.
 *
 ********************************************************************************/
void sxm_cs_process_now_playing_dispatch(const SXMModuleNowPlayingDispatch *pDispatch) {

 
    switch (service.state) {

        /* starting the scan operation */
        case CS_SCAN_STARTING_IN_PROGRESS:
            sxm_cs_verify_channel_tuning_in_progress(pDispatch,
                CS_OPERATION_REQ_SUCCESS,CS_START_SUCCESS, 
                CS_OPERATION_REQ_FAIL, CS_START_FAIL);
            break;

        /*  next channel scan operation */
        case CS_SCAN_NEXT_CHN_IN_PROGRESS:
            sxm_cs_verify_channel_tuning_in_progress(pDispatch,
                CS_OPERATION_NEXT_CHN_SUCCESS, CS_NEXT_CHN_SUCCESS, 
                CS_OPERATION_NEXT_CHN_FAIL,CS_NEXT_CHN_FAIL);
            break;

        /* skip forward scan operation */
        case CS_SCAN_FORWARD_IN_PROGRESS:
            sxm_cs_verify_channel_tuning_in_progress(pDispatch,
                CS_OPERATION_REQ_SUCCESS,CS_SKIP_FORWARD_SUCCESS, 
                CS_OPERATION_REQ_FAIL, CS_SKIP_FORWARD_FAIL);
            break;

        /* skip backward scan operation */
        case CS_SCAN_BACK_IN_PROGRESS:
            sxm_cs_verify_channel_tuning_in_progress(pDispatch,
                CS_OPERATION_REQ_SUCCESS, CS_SKIP_BACK_SUCCESS, 
                CS_OPERATION_REQ_FAIL, CS_SKIP_BACK_FAIL);
            break;

        /* channel scanning in progress */
        case CS_SCAN_IN_PROGRESS:
            sxm_cs_verify_scan_in_progress(pDispatch);
            break;

        /* channel scanning aborting */
        case CS_SCAN_ABORT_IN_PROGRESS:
            sxm_cs_verify_abort_in_progress(pDispatch);
            break;
                
        default:
            break;
    }
    
}


/*******************************************************************************
 *
 * \brief This function verify that the scan operation in progress was completed 
 *
 *
 *
 * \param[in] pDispatch         Now Playing dispatch data.
 * \param[in]  detailSuccess   successful detail value of the operation 
 * \param[in]  detailFail          fail detail value of the operation 
 *
 ********************************************************************************/
static void sxm_cs_verify_channel_tuning_in_progress(const SXMModuleNowPlayingDispatch *pDispatch, CS_CALLBACK_TYPE typeSuccess, CS_CALLBACK_DETAIL detailSuccess, CS_CALLBACK_TYPE typeFail, CS_CALLBACK_DETAIL detailFail) {

    void *pcurScanSid;
    void(*request)(int, int) = NULL;
    
    if((GET_NOW_PLAYING_SERVICE(pDispatch->serviceState) == SEQUENTIAL_PLAYING) &&
       (GET_NOW_PLAYING_STATE(pDispatch->serviceState) != NO_AUDIO_SELECTED) &&
       (service.curScanSid == pDispatch->sid)) {

        /* YES -- entered channel scan mode */
        DATA_LOCK();
        service.lastNowPlayingDispatch = *pDispatch;

        /* simulate audio tune callback */
        request = service.request;
       DATA_UNLOCK();

        service.state = CS_SCAN_IN_PROGRESS;

        /* inform basic audio that a new channel was selected */
        if (request != NULL) {
            request((int)HLA_CS_CALLBACK, SXM_HLA_ACTION_SID_PACK(SXM_CS_CHANNEL_TUNE_SUCCESS, service.curScanSid));
        }

        NOTIFY(typeSuccess,detailSuccess,service.curScanSid);
        NOTIFY(CS_TRACK_METADATA_AVAILABLE, CS_DETAIL_NONE, service.curScanSid);

        /* set up expected transaction id for current dispatch */
        pcurScanSid = (void *)(size_t)service.curScanSid;


        /* assume success, initialize the timer interval */
        sxm_timers_set_new_interval(service.csTimerHandle, (uint)(service.configScan.playSeconds) * 1000, 
            pcurScanSid);

        /* start scan interval  timer */
        sxm_timers_start_timer(service.csTimerHandle);
       
    } 
    else  {
        /* NO  -- not in channel selection mode */
        service.nowPlayingDispatchCount++;
        
        /* Can we still wait for mode change ? */
        if(service.nowPlayingDispatchCount == NOW_PLAYING_DISPATCH_COUNT_FOR_FAIL) {

            /* NOPE -- time is up */
            DATA_LOCK();
            /* simulate audio tune callback */
            request = service.request;
            DATA_UNLOCK();

            if (request != NULL) {
                /* inform basic audio that a new channel was selected */
                request((int)HLA_CS_CALLBACK, SXM_HLA_ACTION_SID_PACK(SXM_CS_CHANNEL_TUNE_FAIL,service.curScanSid));
            }
            
            sxm_cs_go_idle();
            
            NOTIFY(typeFail, detailFail, service.curScanSid);

            /* report exit to application */
            NOTIFY(CS_ABORTED_BY_MODULE);
        }
    }
}

/*******************************************************************************
 *
 * \brief This function verify that the scan in progress status 
 *
 *
 *
 * \param[in] pDispatch         Now Playing dispatch data.
 *
 *
 *
 ********************************************************************************/
static void sxm_cs_verify_scan_in_progress(const SXMModuleNowPlayingDispatch *pDispatch) {

    /* checking module is still in tune scan mode */
    /* Is module still in tune scan mode ? */
    if((GET_NOW_PLAYING_SERVICE(pDispatch->serviceState) != SEQUENTIAL_PLAYING) ||
       (GET_NOW_PLAYING_STATE(pDispatch->serviceState) == NO_AUDIO_SELECTED) ||
       (service.curScanSid != pDispatch->sid)) {

        /* NO --- back to idle state   */
        /* return back to idle mode  */
        sxm_cs_go_idle();

        /* report exit to application */
        NOTIFY(CS_ABORTED_BY_MODULE);
        
    } 
    else {
        
        /* YES -- still in channel scan mode */
        /* Is there changes in the metadata ? */
        /* did metadata information change */
        if (sxm_audio_util_did_playback_metadata_change(
                                        (const SXMModuleNowPlayingDispatch *)&service.lastNowPlayingDispatch, 
                                        pDispatch) == TRUE)  {

            /* YES -- there is new metadata */
            service.lastNowPlayingDispatch = *pDispatch;
            NOTIFY(CS_TRACK_METADATA_AVAILABLE, CS_DETAIL_NONE,service.curScanSid);
        }
    }
    
}

/*******************************************************************************
 *
 * \brief This function verify the aborting is completed
 *
 *
 *
 * \param[in] pDispatch         Now Playing dispatch data.
 *
 *
 *
 ********************************************************************************/
static void sxm_cs_verify_abort_in_progress(const SXMModuleNowPlayingDispatch *pDispatch) {

    void(*request)(int, int) = NULL;

    if((GET_NOW_PLAYING_SERVICE(pDispatch->serviceState) == SEQUENTIAL_PLAYING) &&
       (GET_NOW_PLAYING_STATE(pDispatch->serviceState) != NO_AUDIO_SELECTED) &&
       (service.startSid == pDispatch->sid)) {

        /* YES -- entered channel scan mode */
        DATA_LOCK();
        service.lastNowPlayingDispatch = *pDispatch;

        /* simulate audio tune callback */
        request = service.request;
       DATA_UNLOCK();

        /* inform basic audio that a new channel was selected */
        if (request != NULL) {
            request((int)HLA_CS_CALLBACK, SXM_HLA_ACTION_SID_PACK(SXM_CS_CHANNEL_TUNE_SUCCESS, service.startSid));
        }

        sxm_cs_go_idle();

        NOTIFY(CS_OPERATION_REQ_SUCCESS,CS_ABORT_SUCCESS,service.startSid);
       
    } 
    else  {
        
        /* NO  -- not in channel selection mode */
        service.nowPlayingDispatchCount++;
        
        /* Can we still wait for mode change ? */
        if(service.nowPlayingDispatchCount == NOW_PLAYING_DISPATCH_COUNT_FOR_FAIL) {

            /* NOPE -- time is up */
            DATA_LOCK();
            /* simulate audio tune callback */
            request = service.request;
            DATA_UNLOCK();

            if (request != NULL) {
                /* inform basic audio that a new channel was selected */
                request((int)HLA_CS_CALLBACK, SXM_HLA_ACTION_SID_PACK(SXM_CS_CHANNEL_TUNE_FAIL,service.startSid));
            }
            
            sxm_cs_go_idle();
            
            NOTIFY(CS_OPERATION_REQ_FAIL, CS_ABORT_FAIL, service.startSid);
        }
    }

}


/*******************************************************************************
 *
 * \brief This function processes a channel status dispatch.
 *
 *
 *
 * \param[in] pDispatch     channel status dispatch data.
 *
 ********************************************************************************/
void sxm_cs_process_channel_status_dispatch(const SXMModuleChannelStatusDispatch *pDispatch) {

    UINT8 byteToTest, maskToTest;

    /* Is the channel scan active ? */
    if(service.state != CS_IN_IDLE_MODE) {

        DATA_LOCK();
        byteToTest = (UINT8)((CH_AVAIL_MAP_SIZE_BYTES - 1) - (service.curScanSid >> 3));
        maskToTest = (UINT8)(0x01 << (service.curScanSid & 0x07));
        DATA_UNLOCK();

       /* Is the current scan channel availiable still avaliable ? */
       if((pDispatch->chAvailMap[byteToTest] & maskToTest) == 0) {

            /* current channel scan is no longer avaliable , abort the scan */
            sxm_cs_go_idle();

            /* report exit to application */
            NOTIFY(CS_ABORTED_BY_MODULE);

        }
   }
    
}

/*******************************************************************************
 *
 * Function    :  sxm_cs_go_idle
 *
 * Description :  Moves the service to IDLE state 
 *
 * Parameters  :  None
 *
 * Returns     :  None
 *
 * Note        :
 ********************************************************************************/
static void sxm_cs_go_idle(void) {

    /* stop the timer */
    sxm_timers_stop_timer(service.csTimerHandle);

    /* clear the internal abort request */
    service.internalAbortStatus = CS_SCAN_INTERNAL_ABORT_NO_REQUEST;

    /* back to idle mode */
    service.state = CS_IN_IDLE_MODE;

}

/*******************************************************************************//**
 *
 * \brief Enables/disables application level callbacks
 *
 * Provides ability to turn on/off application level callbacks. The service will
 * continue to run even if application callbacks are disabled. This is used to
 * save CPU cycles where application may be in mode where callbacks for a particular
 * service are not needed. Internally to the service it will eliminate additional
 * context switches associated with performing callback.
 *
 * \param[in] enable  TRUE service callbacks are enabled and FALSE otherwise
 *
 ********************************************************************************/
void sxm_cs_application_callback_enable(BOOL enable) {

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        service.appCallbackEnabled = enable;
    }
    SERVICE_UNLOCK();
}

/***************************************************************************//**
 *
 * \brief Extracts currently playing channel scan track metadata info.
 *
 * \param[out] pMetaInfo pointer to metadata information structure which
 *                       will get populated.
 *
 * \return SXM_E_OK on successful extraction and error code otherwise.
 *
 ********************************************************************************/
int sxm_cs_extract_cur_track_meta_info(CS_CUR_TRACK_META_INFO_STRUCT *pMetaInfo) {

    int rc = SXM_E_OK;
    VALID_BIT_POSITION_STRUCT validBitInfo;
    SXM_NOW_PLAYING_TYPE nowPlaying;
    UINT16 curScanChn, curScanSid;
    
    SERVICE_LOCK_SHARED();
    do {
        /* make sure valid pointer */
        if (pMetaInfo == NULL) {
            rc = SXM_E_FAULT;
            break;
        }

        /* make sure service is running */
        if (!IS_SERVICE_RUNNING_OK() || (service.state == CS_IN_IDLE_MODE)) {
            rc = SXM_E_STATE;
            break;
        }

        /* intialize the meta information  */
        memset(pMetaInfo,0,sizeof(CS_CUR_TRACK_META_INFO_STRUCT));

        NOW_PLAYING_READ(nowPlaying);

        DATA_LOCK();
        curScanSid = service.curScanSid;
        curScanChn = service.curScanChn;
        DATA_UNLOCK();

        sxm_retrofit_extract_chbas_for_sid(curScanSid, &pMetaInfo->cb);

        /* Is the now playing dispatch matches the requested scan channel ? */
        if(curScanSid == nowPlaying.sid) {

            /* YES, we recevied the now playing dispatch for the channel we want to scan */
            sxm_wbmd_cut_extract(nowPlaying.mRef[SXM_CUT_MREF_TYPE], pMetaInfo->pWbmdCutInfo);
            sxm_wbmd_pg_for_mref_extract(nowPlaying.mRef[SXM_PGM_MREF_TYPE], pMetaInfo->pWbmdProgInfo);
            sxm_wbmd_seg_for_mref_extract(nowPlaying.mRef[SXM_SEG_MREF_TYPE], pMetaInfo->pWbmdSegInfo);
            sxm_retrofit_extract_pad_for_sid((UINT16)nowPlaying.sid, &pMetaInfo->p);

           /* get additional image data */
           if (pMetaInfo->pPix != NULL) {
                validBitInfo.pixBit = CS_PIX;
            }
        }

        if (pMetaInfo->pLogo != NULL) {
            validBitInfo.logoBit = CS_LOGO;
        }
        
        if (pMetaInfo->pBackground != NULL) {
            validBitInfo.backgroundBit = CS_BACKGROUND;
        }

        /* get image and program data */
        sxm_audio_util_extract_image_and_program_data(curScanChn,
            pMetaInfo->p.pid,
            pMetaInfo->pPix,
            pMetaInfo->pBackground,
            pMetaInfo->pLogo,
            &pMetaInfo->valid,
            &validBitInfo);
    } while (FALSE);
    
    SERVICE_UNLOCK();

    return rc;

}

/***************************************************************************//**
 *
 * \brief Sets overrides for channel scan.
 *
 * \param[in] skp boolean skipped value
 * \param[in] lck boolean locked value
 * \param[in] mat boolean mature value
 * \param[in] uns boolean unsubscribed value
 *
 * \return CS_REQ_SUCCESS if operation successfull and error code otherwise
 *
 ********************************************************************************/
CS_REQ_STATUS sxm_cs_set_overrides(BOOL lck, BOOL mat) {

    CS_REQ_STATUS rc;
    BOOL skp, uns;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        if((sxm_audio_get_overrides(&skp,NULL,NULL,&uns,NULL) == SXM_E_OK) &&
            (sxm_audio_set_overrides_no_unr(skp, lck, mat, uns) == SXM_E_OK)) {
            rc = CS_REQ_SUCCESS;
        } else {
            rc = CS_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM;
        }
        
    } else {
        rc = CS_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
    }
    SERVICE_UNLOCK();

    return rc;
}

/***************************************************************************//**
 *
 * \brief Gets overrides for channel scan.
 *
 * \param[out] pSkp pointer to boolean skipped value
 * \param[out] pLck pointer to boolean locked value
 * \param[out] pMat pointer to boolean mature value
 * \param[out] pUns pointer to boolean unsubscribed value
 *
 * \return CS_REQ_SUCCESS if operation successfull and error code otherwise
 *
 ********************************************************************************/
CS_REQ_STATUS sxm_cs_get_overrides(BOOL *pLck, BOOL *pMat) {
    CS_REQ_STATUS rc = CS_REQ_SUCCESS;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        if ((pLck != NULL) && (pMat != NULL)) {
            if (sxm_audio_get_overrides(NULL, pLck, pMat, NULL, NULL) != SXM_E_OK) {
                    rc = CS_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
            }
        } else {
            rc = CS_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM;
        }
    } else {
        rc = CS_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
    }
    SERVICE_UNLOCK();

    return rc;
}
/*******************************************************************************
 *
 * Function    :  sxm_cs_req_app_callback
 *
 * Description :  This function informs application that some CS change took place.
 *
 * Parameters  :
 *          1  :  changeType = type of operation change in Channel Scan service
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_cs_req_app_callback(uint status) {

    /* if callbacks enabled pass on to callback service */
    if (service.appCallbackEnabled) {
        sxm_callback_req(service.appCallback, SXM_AUDIO_CALLBACK_CHANNEL_SCAN, status);
    }
}

/*******************************************************************************
*
* Function    :  sxm_cs_send_message
*
* Description :  Sends a service-specific message
*
* Parameters  :  msgType       - message type
*                msgData       - pointer to message data
*                msgSize       - message data size in bytes
*
* Returns     :  Returns TRUE if successful and FALSE otherwise
********************************************************************************/
static BOOL sxm_cs_send_message(CS_MSG_TYPE msgType, const void *msgData, uint msgSize)
{
    return sxm_hla_audio_send_any_message(HLA_CS_SPECIFIC, msgType, msgData, msgSize, FALSE);
}

/*******************************************************************************
*
* Function    :  sxm_cs_stop_cs_duration_timer
*
* Description :  This function stops channel scan playback duration timer.
*
* Parameters  :
*
* Returns     :
*             :
* Note        :
********************************************************************************/
void sxm_cs_stop_cs_duration_timer(void) {
    sxm_timers_stop_timer(service.csTimerHandle);
}
#endif /* SXM_USE_GEN8 */


