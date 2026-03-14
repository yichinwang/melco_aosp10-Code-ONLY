/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************//**
 * \file sxm_twn.c
 * \author Eugene Lopatukhin
 * \date 3/25/2014
 *
 * Implementation file for Traffic and Weather Now service
 ******************************************************************************/
#include "sxm_build.h"

#if (!SXM_USE_GEN8)


#include "sxm_sxi.h"
#include "sxm_twn_defs.h"
#include "sxm_twn_incl.h"
#include <util/sxm_callback_incl.h>
#include "sxm_audio.h"
#include <util/sxm_noname_internal.h>
#include <util/sxm_common_internal.h>
#include <util/sxm_audio_util_internal.h>
#include <sxm_audio_mode_tracker_defs.h>
#include <audio/sxm_audio_mode_tracker_incl.h>
#include <audio/sxm_hla_audio_incl.h>
#include <audio/sxm_audio_internal.h>
#include <util/sxm_timers_incl.h>
#include <sxi/sxm_sxi_internal.h>

/* TWN service message types */
typedef enum {
    TWN_SERVICE_CONFIG,
    TWN_PLAY_BULLETIN,
    TWN_ABORT_BULLETIN,
    TWN_OP_LIVE,
    TWN_OP_PLAY,
    TWN_OP_PAUSE,
    TWN_OP_NEXT,
    TWN_OP_PREV,
    TWN_OP_JUMP_TO_START,
    TWN_OP_JUMP_TO_TIME_OFFSET,
    TWN_OP_JUMP_NEXT_RESUME,
    TWM_OP_JUMP_PREV_RESUME,
    TWN_OP_JUMP_TO_START_RESUME,
    TWN_OP_JUMP_TO_TIME_OFFSET_RESUME,
    TWN_TABLES_OTA_UPDATE,
} TWN_MSG_TYPE;


/* TWN service state operational state */
typedef enum {

    TWN_SERVICE_NOT_CONFIGURED,         /**< not configured and inactive */
    TWN_IN_IDLE_MODE,                   /**< inactive */
    TWN_PLAY_BULLETIN_OP_IN_PROGRESS,   /**< starting bulletin playback, transitional state */
    TWN_PLAY_MODE,                      /**< service active, in playing a bulletin */
} TWN_OP_STATE;

/* current traffic and weather now bulletin information */
typedef struct  {
    /* bulletin status information */
    UINT8 bulletinStatus;
    UINT16 bulletinEventId;
    UINT16 bulletinMarketId;
} TWN_CUR_BULLETIN_INFO;

/* Traffic and Weather now service structure */
typedef struct
{
    /* operational state of traffic and weather now service */
    TWN_OP_STATE state;

    /* previous operational state of traffic and weather now service */
    TWN_OP_STATE prevState;

    /* for current traffic/weather market */
    UINT16 marketBroadcastId;

    /* information for traffic and weather now bulletin */
    TWN_CUR_BULLETIN_INFO curBulletinInfo;

    /* overrides for Traffic/Weather Now -- should be of type (u)int to allow atomic read/write
       use volatile keyword to turn off compiler optimizations on it */
    volatile uint overrides;

    /* sid of channel the last IrPlaybackMetadataInd is received for */
    ushort sid;

    /* pid of track the last IrPlaybackMetadataInd is received for */
    uint pid;

    /* protection from multiple tread simultaneous access */
    SXMMutex_t dataMutex;

    /* controls if application callbacks are turned on */
    BOOL appCallbackEnabled;

    /* notification callback registered by application */
    void(*appCallback)(int, int);

} TWN_SERVICE_STRUCT;


/* twn service attributes */
static TWN_SERVICE_STRUCT service;

/* check if twn has been configured */
#define IS_TWN_CONFIGURED() ((service.state != TWN_SERVICE_NOT_CONFIGURED))

/* check if twn playback is on */
#define IS_TWN_PLAYBACK_ON() (service.state == TWN_PLAY_MODE)

/* check if twn is active */
#define IS_TWN_MODE_CURRENTLY_ON() \
    (IS_TWN_PLAYBACK_ON() || \
     (service.state == TWN_PLAY_BULLETIN_OP_IN_PROGRESS && \
      service.prevState == TWN_PLAY_MODE))

/* check if twn is currently handling request */
#define IS_TWN_CUR_PROCESSING_REQ_STATE() (service.state == TWN_PLAY_BULLETIN_OP_IN_PROGRESS)

#define IS_TWN_BULLETIN_AVAIL_TO_PLAY() (service.curBulletinInfo.bulletinStatus != NO_BULLETIN_AVAILABLE)

#define CHANGE_SERVICE_STATE(newState) ((service.prevState = service.state), (service.state = newState))


/* Helper macros for sending messages to the service
   1. TWN_SEND(msg, var) to send a service specific message with data from 'var'
   2. TWN_SEND(msg) to send a service specific message with no data
*/
#define TWN_SEND(...) sxm_twn_send_message( \
    HLA_MSG_ARG_TYPE(__VA_ARGS__), \
    HLA_MSG_ARG_DATA_PTR(__VA_ARGS__), \
    HLA_MSG_ARG_DATA_SIZE(__VA_ARGS__))

#define TWN_SEND_RET(...) (EXPAND(TWN_SEND(__VA_ARGS__)) ? TWN_REQ_SUCCESS : TWN_REQ_FAIL_PROBLEM_QUEUEING_REQUEST)

static BOOL sxm_twn_send_message(TWN_MSG_TYPE msgType, const void *msgData, uint msgSize);

/* private functions */

/* internal table update notifications */
static void sxm_twn_process_table_update(void);

/* service level request processing */
static void sxm_twn_process_service_config_req_int(UINT16 marketBroadcastId);

/* internal processing traffic and weather now hla audio context */
static void sxm_twn_process_play_bulletin_req_int(void);
static void sxm_twn_process_abort_bulletin_req_int(void);
static void sxm_twn_process_play_req_int(void);
static void sxm_twn_process_pause_req_int(void);
static void sxm_twn_process_next_req_int(void);
static void sxm_twn_process_prev_req_int(void);
static void sxm_twn_process_jump_to_start_req_int(void);
static void sxm_twn_process_jump_to_time_offset_req_int(INT16 timeOffset);
static void sxm_twn_process_jump_next_resume_req_int(void);
static void sxm_twn_process_jump_prev_resume_req_int(void);
static void sxm_twn_process_jump_to_start_resume_req_int(void);
static void sxm_twn_process_jump_to_time_offset_resume_req_int(INT16 timeOffset);

/* processing under application call context (very fast/non blocking) */
static TWN_REQ_STATUS sxm_twn_process_playback_start_req(void);
static TWN_REQ_STATUS sxm_twn_process_playback_abort_req(void);
static TWN_REQ_STATUS sxm_twn_process_play_req(void);
static TWN_REQ_STATUS sxm_twn_process_pause_req(void);
static TWN_REQ_STATUS sxm_twn_process_next_req(void);
static TWN_REQ_STATUS sxm_twn_process_prev_req(void);
static TWN_REQ_STATUS sxm_twn_process_jump_to_start_req(void);
static TWN_REQ_STATUS sxm_twn_process_jump_to_time_offset_req(INT16 timeOffset);
static TWN_REQ_STATUS sxm_twn_process_jump_next_resume_req(void);
static TWN_REQ_STATUS sxm_twn_process_jump_prev_resume_req(void);
static TWN_REQ_STATUS sxm_twn_process_jump_to_start_resume_req(void);
static TWN_REQ_STATUS sxm_twn_process_jump_to_time_offset_resume_req(INT16 timeOffset);

static void sxm_twn_process_bulletin_op_req_generic_int(TWN_CALLBACK_DETAIL successDetail, int cmd, INT16 timeOffset);

/* application callback handling */
static void sxm_twn_req_app_callback(uint status);

/* Private macros */
#define DATA_LOCK() sxm_mutex_lock(&service.dataMutex)
#define DATA_UNLOCK() sxm_mutex_unlock(&service.dataMutex)

#define ARG_TYPE(...) EXPAND(GET_ARG_1(__VA_ARGS__))
#define ARG_DETAIL(...) EXPAND(GET_ARG_2(__VA_ARGS__,TWN_DETAIL_NONE))

#define NOTIFY_APP(t,d) sxm_twn_req_app_callback(SET_TWN_CALLBACK_STATUS(t,d))
#define NOTIFY(...) EXPAND(NOTIFY_APP(ARG_TYPE(__VA_ARGS__),ARG_DETAIL(__VA_ARGS__)))

/*******************************************************************************
 *
 * Function    :  sxm_twn_start
 *
 * Description :  This function starts Traffic and Weather Now service.
 *
 * Parameters  :
 *          1  :  callback = pointer to callback function which will get called when application
 *             :  need to be notified by the service.
 *
 * Returns     :  SXM_E_OK on successful start error code otherwise
 *
 * Note        :  A part of HLA initialization procedure
 *             :  Executed under exclusive lock. Must be free of other HLA locks.
 ********************************************************************************/
int sxm_twn_start(void(*callback)(int, int)) {

    int rc = SXM_E_NOMEM;

    /* initialize service memory */
    memset(&service, 0, sizeof(service));

    /* create data protection mutex (recursive) */
    if (sxm_mutex_init(&service.dataMutex, SXM_MUTEX_TYPE_RECURSIVE) == SXM_EPAL_OK) {

        service.appCallback = callback;
        service.appCallbackEnabled = TRUE;
        service.curBulletinInfo.bulletinStatus = NO_BULLETIN_AVAILABLE;
        service.state = TWN_SERVICE_NOT_CONFIGURED;
        service.prevState = TWN_SERVICE_NOT_CONFIGURED;
        rc = SXM_E_OK;
    }

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_stop
 *
 * Description :  This function stops Traffic and Weather now service and frees up its resources.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :  A part of HLA termination procedure
 *             :  Executed under exclusive lock. Must be free of other HLA locks.
 ********************************************************************************/
void sxm_twn_stop(void) {

    /* free up mutex */
    sxm_mutex_destroy(&service.dataMutex);

    /* inform app service is stopped */
    NOTIFY(TWN_SERVICE_STOPPED);
    service.appCallbackEnabled = FALSE;
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_process_play_bulletin_req_int
 *
 * Description :  This function starts Traffic and Weather Now bulletin playback.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :  Successful callback only occurs after indication is received and it is good.
 ********************************************************************************/
static void sxm_twn_process_play_bulletin_req_int(void) {

    /* are in the middle of processing request */
    if (IS_TWN_CUR_PROCESSING_REQ_STATE()) {
        NOTIFY(TWN_OPERATION_REQ_FAIL, TWN_BUSY_PROCESSING_PREV_REQ);
        return;
    }

    /* perform selection  */
    if (sxm_sxi_tune(SXI_PLAY_BULLETIN, service.curBulletinInfo.bulletinEventId, 0, (int)service.overrides, SXI_I2S_PATH_ENABLED) != SXM_E_OK) {

        /* problem performing selection (assume sxi msg did not make it) */
        NOTIFY(TWN_OPERATION_REQ_FAIL, TWN_FAIL_SXI_TIMEOUT);
        return;

    }

    /* request ok update state */
    CHANGE_SERVICE_STATE(TWN_PLAY_BULLETIN_OP_IN_PROGRESS);
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_process_abort_bulletin_req_int
 *
 * Description :  This function stops Traffic and Weather Now bulletin playback.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :  Successful callback occurs after command response is received.
 ********************************************************************************/
static void sxm_twn_process_abort_bulletin_req_int(void) {

    /* are in the middle of processing request */
    if (IS_TWN_CUR_PROCESSING_REQ_STATE()) {
        NOTIFY(TWN_OPERATION_REQ_FAIL, TWN_BUSY_PROCESSING_PREV_REQ);
        return;
    }

    if (!IS_TWN_PLAYBACK_ON()) {
        NOTIFY(TWN_OPERATION_REQ_FAIL, TWN_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
        return;
    }

    /* perform selection  */
    if (sxm_sxi_tune(SXI_ABORT_BULLETIN, 0, 0, 0, SXI_I2S_PATH_ENABLED) != SXM_E_OK) {

        /* problem performing selection (assume sxi msg did not make it) */
        NOTIFY(TWN_OPERATION_REQ_FAIL, TWN_FAIL_SXI_TIMEOUT);
        return;

    }

    /* req went out ok
       module is always right !!!
       since it has accepted the request, it will process it as appropriate
       report success */
    NOTIFY(TWN_OPERATION_REQ_SUCCESS, TWN_BULLETIN_ABORT_SUCCESS);
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_process_play_req_int
 *
 * Description :  This function starts playing Traffic and Weather Now bulletin when it is paused.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_twn_process_play_req_int(void) {

    sxm_twn_process_bulletin_op_req_generic_int(TWN_PLAY_SUCCESS, SXI_PLAY, 0);
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_process_pause_req_int
 *
 * Description :  This function paused Traffic and Weather Now bulletin when it is playing.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_twn_process_pause_req_int(void) {

    sxm_twn_process_bulletin_op_req_generic_int(TWN_PAUSE_SUCCESS, SXI_PAUSE, 0);
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_process_next_req_int
 *
 * Description :  This function got to next track of Traffic and Weather Now bulletin.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_twn_process_next_req_int(void) {

    sxm_twn_process_bulletin_op_req_generic_int(TWN_NEXT_SUCCESS, SXI_NEXT, 0);
}
/*******************************************************************************
 *
 * Function    :  sxm_twn_process_prev_req_int
 *
 * Description :  This function got to prev track of Traffic and Weather Now bulletin.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_twn_process_prev_req_int(void) {

    sxm_twn_process_bulletin_op_req_generic_int(TWN_PREV_SUCCESS, SXI_PREVIOUS, 0);
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_process_jump_to_start_req_int
 *
 * Description :  This function jumps to start of Traffic and Weather Now bulletin.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_twn_process_jump_to_start_req_int(void) {

    sxm_twn_process_bulletin_op_req_generic_int(TWN_JUMP_TO_START_SUCCESS, SXI_JUMP_TO_START, 0);
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_process_jump_to_time_offset_req_int
 *
 * Description :  This function jumps to time offset of Traffic and Weather Now bulletin.
 *
 * Parameters  :
 *          1  :  pData = pointer to time offset where navigating to
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_twn_process_jump_to_time_offset_req_int(INT16 timeOffset) {

    sxm_twn_process_bulletin_op_req_generic_int(TWN_JUMP_TO_TIME_OFFSET_SUCCESS, SXI_JUMP_TO_TIMEOFFSET, timeOffset);
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_process_jump_next_resume_req_int
 *
 * Description :  This function jumps to next track of Traffic and Weather Now bulletin and resumes playback.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_twn_process_jump_next_resume_req_int(void) {

    sxm_twn_process_bulletin_op_req_generic_int(TWN_JUMP_NEXT_RESUME_SUCCESS, SXI_NEXT_RESUME, 0);
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_process_jump_prev_resume_req_int
 *
 * Description :  This function jumps to prev track of Traffic and Weather Now bulletin and resumes playback.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_twn_process_jump_prev_resume_req_int(void) {

    sxm_twn_process_bulletin_op_req_generic_int(TWN_JUMP_PREV_RESUME_SUCCESS, SXI_PREVIOUS_RESUME, 0);
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_process_jump_to_start_resume_req_int
 *
 * Description :  This function jumps to start of Traffic and Weather Now bulletin and resumes playback.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_twn_process_jump_to_start_resume_req_int(void) {

    sxm_twn_process_bulletin_op_req_generic_int(TWN_JUMP_TO_START_RESUME_SUCCESS, SXI_JUMP_TO_START_RESUME, 0);
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_process_jump_to_time_offset_resume_req_int
 *
 * Description :  This function jumps to time offset of Traffic and Weather Now bulletin and resumes playback.
 *
 * Parameters  :
 *          1  :  pData = pointer to time offset where navigating to
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_twn_process_jump_to_time_offset_resume_req_int(INT16 timeOffset) {

    sxm_twn_process_bulletin_op_req_generic_int(TWN_JUMP_TO_TIME_OFFSET_RESUME_SUCCESS, SXI_JUMP_TO_TIMEOFFSET_RESUME, timeOffset);
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_process_table_update
 *
 * Description :  This function handles internal table updates related to Traffic and Weather Now.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_twn_process_table_update(void) {

    NOTIFY(TWN_TRAFFIC_AND_WETHER_TABLES_OTA_UPDATE);
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_process_bulletin_op_req_generic_int
 *
 * Description :  This generic traffic and weather now function.
 *
 * Parameters  :
 *          1  :  successDetail = notification detail value for success case
 *          2  :  controlCmd = sxi command to perform operation
 *          3  :  timeOffset = time offset for applicable commands
 * Returns     :
 *
 * Note        :  Successful callback occurs after command response is received.
 ********************************************************************************/
static void sxm_twn_process_bulletin_op_req_generic_int(TWN_CALLBACK_DETAIL successDetail, int cmd, INT16 timeOffset) {

    /* are in the middle of processing request */
    if (IS_TWN_CUR_PROCESSING_REQ_STATE()) {
        NOTIFY(TWN_OPERATION_REQ_FAIL, TWN_BUSY_PROCESSING_PREV_REQ);
        return;
    }

    if (!IS_TWN_PLAYBACK_ON()) {
        NOTIFY(TWN_OPERATION_REQ_FAIL, TWN_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
        return;
    }

    if (sxm_sxi_ir_playback_control(cmd, timeOffset, 0) != SXM_E_OK) {

        /* problem performing selection (assume sxi msg did not make it) */
        NOTIFY(TWN_OPERATION_REQ_FAIL, TWN_FAIL_SXI_TIMEOUT);
        return;
    }

    /* req went out ok
       module is always right !!!
       since it has accepted the request, it will process it as appropriate
       report success */
    NOTIFY(TWN_OPERATION_REQ_SUCCESS, successDetail);
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_process
 *
 * Description :  TWN service processing done here.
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
void sxm_twn_process(uint msgType, const void * msgData, uint msgSize) {

    switch(msgType) {
        case TWN_SERVICE_CONFIG:
            if (NULL != msgData && sizeof(UINT16) == msgSize) {
                sxm_twn_process_service_config_req_int(*(UINT16 *)msgData);
            }
            break;
        case TWN_PLAY_BULLETIN:
            sxm_twn_process_play_bulletin_req_int();
            break;
        case TWN_ABORT_BULLETIN:
            sxm_twn_process_abort_bulletin_req_int();
            break;
        case TWN_OP_PLAY:
            sxm_twn_process_play_req_int();
            break;
        case TWN_OP_PAUSE:
            sxm_twn_process_pause_req_int();
            break;
        case TWN_OP_NEXT:
            sxm_twn_process_next_req_int();
            break;
        case TWN_OP_PREV:
            sxm_twn_process_prev_req_int();
            break;
        case TWN_OP_JUMP_TO_START:
            sxm_twn_process_jump_to_start_req_int();
            break;
        case TWN_OP_JUMP_TO_TIME_OFFSET:
            if (NULL != msgData && sizeof(INT16) == msgSize) {
                sxm_twn_process_jump_to_time_offset_req_int(*(INT16 *)msgData);
            }
            break;
        case TWN_OP_JUMP_NEXT_RESUME:
            sxm_twn_process_jump_next_resume_req_int();
            break;
        case TWM_OP_JUMP_PREV_RESUME:
            sxm_twn_process_jump_prev_resume_req_int();
            break;
        case TWN_OP_JUMP_TO_START_RESUME:
            sxm_twn_process_jump_to_start_resume_req_int();
            break;
        case TWN_OP_JUMP_TO_TIME_OFFSET_RESUME:
            if (NULL != msgData && sizeof(INT16) == msgSize) {
                sxm_twn_process_jump_to_time_offset_resume_req_int(*(INT16 *)msgData);
            }
            break;
        case TWN_TABLES_OTA_UPDATE:
            sxm_twn_process_table_update();
            break;
        default:
            break;
    }
}

/*******************************************************************************//**
 *
 * \brief Configures service before it can be used.
 *
 * The Traffic and Weather Now (TWN) service provides ability for application
 * to configure its operation. The sxm_twn_configure configures Traffic and
 * Weather Now (TWN) service operation for a specified market. Service must be
 * configured before it can be used.
 * 
 * This is a non-blocking call. Callback will be used to notify application
 * if configuration was successful or not.
 * 
 * \param[in] marketBroadcastId  traffic/weather market broadcast id
 * 
 * \retval TS_REQ_SUCCESS
 * configuration request was good
 * \retval TS_REQ_FAIL_PROBLEM_QUEUEING_REQUEST
 * was unable to process request due to a queueing issue
 * \retval TS_REQ_FAIL_SERVICE_NOT_RUNNING_OK
 * service is not running correctly
 * \retval TS_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM
 * parameter out of range
 *
 ********************************************************************************/
TWN_REQ_STATUS sxm_twn_configure(UINT16 marketBroadcastId) {

    TWN_REQ_STATUS rc = TWN_REQ_SUCCESS;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {

        /* make sure valid market broadcast id */
        if ((marketBroadcastId == TWN_CONFIGURE_MARKET_BROADCAST_ID_NONE) ||
            sxm_sxi_global_traffic_is_valid_market_id(marketBroadcastId) == SXM_E_OK) {

            /* issue request to do twn configuration */
            if (!TWN_SEND(TWN_SERVICE_CONFIG, marketBroadcastId)) {
                rc = TWN_REQ_FAIL_PROBLEM_QUEUEING_REQUEST;
            }

        } else {
            rc = TWN_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM;
        }
    } else {
        rc = TWN_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Requests operation by be performed by TWN service
 * 
 * The routine provides ability for application to control TWN playback
 * functionality through a set of operation requests.
 *
 * \param[in] reqType    type of supported request
 * \param[in] timeOffset time offset in sec when applicable for operation requested
 * 
 * \retval TWN_REQ_SUCCESS
 * request was accepted by TWN service
 * \retval TWN_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM
 * request rejected by TWN service due to bad parameters
 * \retval TWN_REQ_FAIL_SERVICE_NOT_RUNNING_OK
 * request rejected by TWN service due to service not running OK
 * \retval TWN_REQ_FAIL_SERVICE_NOT_CONFIGURED
 * request rejected by TWN service due to service not being configured
 * \retval TWN_REQ_FAIL_NO_BULLETIN_AVAILABLE
 * request rejected by TWN service due to no bulletin available for playback
 * \retval TWN_REQ_FAIL_PROBLEM_QEUING_REQUEST
 * request rejected by TWN service due internal service problem queueing the request
 * \retval TWN_REQ_FAIL_NOT_SUPPORTED
 * Invalid request
 *
 ********************************************************************************/
TWN_REQ_STATUS sxm_twn_issue_op_req(TWN_REQ_TYPE reqType, INT16 timeOffset) {

    TWN_REQ_STATUS reqStatus;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        /* make sure service is configured */
        if (IS_TWN_CONFIGURED()) {
            switch (reqType) {
                case TWN_BULLETIN_PLAYBACK_START:
                    reqStatus = sxm_twn_process_playback_start_req();
                    break;
                case TWN_BULLETIN_PLAYBACK_ABORT:
                    reqStatus = sxm_twn_process_playback_abort_req();
                    break;
                case TWN_PLAY:
                    reqStatus = sxm_twn_process_play_req();
                    break;
                case TWN_PAUSE:
                    reqStatus = sxm_twn_process_pause_req();
                    break;
                case TWN_NEXT:
                    reqStatus = sxm_twn_process_next_req();
                    break;
                case TWN_PREV:
                    reqStatus = sxm_twn_process_prev_req();
                    break;
                case TWN_JUMP_TO_START:
                    reqStatus = sxm_twn_process_jump_to_start_req();
                    break;
                case TWN_JUMP_TO_TIME_OFFSET:
                    reqStatus = sxm_twn_process_jump_to_time_offset_req(timeOffset);
                    break;
                case TWN_JUMP_NEXT_RESUME:
                    reqStatus = sxm_twn_process_jump_next_resume_req();
                    break;
                case TWN_JUMP_PREV_RESUME:
                    reqStatus = sxm_twn_process_jump_prev_resume_req();
                    break;
                case TWN_JUMP_TO_START_RESUME:
                    reqStatus = sxm_twn_process_jump_to_start_resume_req();
                    break;
                case TWN_JUMP_TO_TIME_OFFSET_RESUME:
                    reqStatus = sxm_twn_process_jump_to_time_offset_resume_req(timeOffset);
                    break;
                default:
                    reqStatus = TWN_REQ_FAIL_NOT_SUPPORTED;
                    break;
            }
        } else {
            reqStatus = TWN_REQ_FAIL_SERVICE_NOT_CONFIGURED;
        }
    } else {
        reqStatus = TWN_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
    }
    SERVICE_UNLOCK();

    return reqStatus;
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_notify_traffic_and_weather_update_ota
 *
 * Description :  This function is used to notify TWN service that traffic and weather tables
 *                received over the air.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
void sxm_twn_notify_traffic_and_weather_update_ota(void) {

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        /* message is just a signal payload is don't care */
        TWN_SEND(TWN_TABLES_OTA_UPDATE);
    }
    SERVICE_UNLOCK();
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_process_playback_start_req
 *
 * Description :  This function handles starting traffic and weather now playback. It is a non blocking
 *             :  call and callback will be used to notify application if Traffic and Weather now was
 *             :  started successfully.
 *
 * Parameters  :
 *
 * Returns     :  TWN_REQ_SUCCESS on success and error code otherwise. When TWN_REQ_SUCCESS is returned
 *             :  it means everything is in order to enter traffic and weather now.
 *
 * Note        :
 ********************************************************************************/
static TWN_REQ_STATUS sxm_twn_process_playback_start_req(void) {

    TWN_REQ_STATUS status = TWN_REQ_SUCCESS;

    /* make sure have bulletin available */
    DATA_LOCK();
    if (IS_TWN_BULLETIN_AVAIL_TO_PLAY()) {
        status = TWN_SEND_RET(TWN_PLAY_BULLETIN);
    } else {
        status = TWN_REQ_FAIL_NO_BULLETIN_AVAILABLE;
    }
    DATA_UNLOCK();

    return status;
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_process_playback_abort_req
 *
 * Description :  This function handles aborting traffic and weather now playback. It is a non blocking
 *             :  call and callback will be used to notify application if Traffic and Weather now was
 *             :  started successfully.
 *
 * Parameters  :
 *
 * Returns     :  TWN_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static TWN_REQ_STATUS sxm_twn_process_playback_abort_req(void) {
    return TWN_SEND_RET(TWN_ABORT_BULLETIN);
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_process_play_req
 *
 * Description : This function handles resuming twn playback if it was paused. It is a non blocking
 *             : call and callback will be used to notify application if it was successful.
 *
 * Parameters  :
 *
 * Returns     :  TWN_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static TWN_REQ_STATUS sxm_twn_process_play_req(void) {
    return TWN_SEND_RET(TWN_OP_PLAY);
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_process_pause_req
 *
 * Description : This function handles pausing twn playback. It is a non blocking
 *             : call and callback will be used to notify application if it was successful.
 *
 * Parameters  :
 *
 * Returns     :  TWN_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static TWN_REQ_STATUS sxm_twn_process_pause_req(void) {
    return TWN_SEND_RET(TWN_OP_PAUSE);
}
/*******************************************************************************
 *
 * Function    :  sxm_twn_process_next_req
 *
 * Description : This function handles next track transition. It is a non blocking
 *             : call and callback will be used to notify application if it was successful.
 *
 * Parameters  :
 *
 * Returns     :  TWN_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static TWN_REQ_STATUS sxm_twn_process_next_req(void) {
    return TWN_SEND_RET(TWN_OP_NEXT);
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_process_prev_req
 *
 * Description : This function handles prev track transition. It is a non blocking
 *             : call and callback will be used to notify application if it was successful.
 *
 * Parameters  :
 *
 * Returns     :  TWN_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static TWN_REQ_STATUS sxm_twn_process_prev_req(void) {
    return TWN_SEND_RET(TWN_OP_PREV);
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_process_jump_to_start_req
 *
 * Description : This function handles jumping to start of buffer. It is a non blocking
 *             : call and callback will be used to notify application if it was successful.
 *
 * Parameters  :
 *
 * Returns     :  TWN_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static TWN_REQ_STATUS sxm_twn_process_jump_to_start_req(void) {
    return TWN_SEND_RET(TWN_OP_JUMP_TO_START);
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_process_jump_to_time_offset_req
 *
 * Description : This function handles time navigation. It is a non blocking
 *             : call and callback will be used to notify application if it was successful.
 *
 * Parameters  :
 *
 * Returns     :  TWN_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static TWN_REQ_STATUS sxm_twn_process_jump_to_time_offset_req(INT16 timeOffset) {
    return TWN_SEND_RET(TWN_OP_JUMP_TO_TIME_OFFSET, timeOffset);
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_process_jump_next_resume_req
 *
 * Description : This function handles jumping to next track and resuming playback. It is a non blocking
 *             : call and callback will be used to notify application if it was successful.
 *
 * Parameters  :
 *
 * Returns     :  TWN_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static TWN_REQ_STATUS sxm_twn_process_jump_next_resume_req(void) {
    return TWN_SEND_RET(TWN_OP_JUMP_NEXT_RESUME);
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_process_jump_prev_resume_req
 *
 * Description : This function handles jumping to previous track and resuming playback. It is a non blocking
 *             : call and callback will be used to notify application if it was successful.
 *
 * Parameters  :
 *
 * Returns     :  TWN_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static TWN_REQ_STATUS sxm_twn_process_jump_prev_resume_req(void) {
    return TWN_SEND_RET(TWM_OP_JUMP_PREV_RESUME);
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_process_jump_to_start_resume_req
 *
 * Description : This function handles jumping to start of buffer and resuming playback. It is a non blocking
 *             : call and callback will be used to notify application if it was successful.
 *
 * Parameters  :
 *
 * Returns     :  TWN_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static TWN_REQ_STATUS sxm_twn_process_jump_to_start_resume_req(void) {
    return TWN_SEND_RET(TWN_OP_JUMP_TO_START_RESUME);
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_process_jump_to_time_offset_resume_req
 *
 * Description : This function handles jumping time offset and resuming playback. It is a non blocking
 *             : call and callback will be used to notify application if it was successful.
 *
 * Parameters  :
 *
 * Returns     :  TWN_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static TWN_REQ_STATUS sxm_twn_process_jump_to_time_offset_resume_req(INT16 timeOffset) {
    return TWN_SEND_RET(TWN_OP_JUMP_TO_TIME_OFFSET_RESUME, timeOffset);
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_process_service_config_req_int
 *
 * Description :  This function handles Traffic and Weather Now configuration.
 *
 * Parameters  :
 *          1  :  pData = pointer to market broadcast id being set up
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_twn_process_service_config_req_int(UINT16 marketBroadcastId) {

    int paramCount = 1;

    /* make sure not in a middle of processing previous request */
    if (!IS_TWN_CUR_PROCESSING_REQ_STATE()) {

        /* determine if monitoring is suspended */
        if (marketBroadcastId == TWN_CONFIGURE_MARKET_BROADCAST_ID_NONE) {
            paramCount = 0;
        } 

        /* configure twn operation */
        if (sxm_sxi_bulletin_mon(SXI_TRAFFIC_WEATHER_NOW, paramCount, &marketBroadcastId) == SXM_E_OK) {

            /* copy configuration data */
            service.marketBroadcastId = marketBroadcastId;

            /* twn configuration was successful */
            if (!IS_TWN_CONFIGURED()) {
                CHANGE_SERVICE_STATE(TWN_IN_IDLE_MODE);
            }

            NOTIFY(TWN_SERVICE_CONFIG_SUCCESS);

        } else {
            NOTIFY(TWN_SERVICE_CONFIG_FAIL, TWN_FAIL_SXI_TIMEOUT);
        }
    } else {
        NOTIFY(TWN_SERVICE_CONFIG_FAIL, TWN_BUSY_PROCESSING_PREV_REQ);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_process_bulletin_status_ind
 *
 * Description :  This function processing of bulletin status indication sxi message.
 *
 * Parameters  :
 *          1  :  pData = pointer to message structure
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
void sxm_twn_process_bulletin_status_ind(const BulletinStatusInd * data) {

    if ((data->code == IC_NOMINAL) && (data->bs.type == SXI_STATUS_IND_BULLETIN_TYPE_TWN)) {

        DATA_LOCK();
        service.curBulletinInfo.bulletinMarketId = data->bs.paraml;
        service.curBulletinInfo.bulletinEventId = data->bs.eventid;
        service.curBulletinInfo.bulletinStatus = data->bs.status;
        DATA_UNLOCK();

        NOTIFY(TWN_BULLETIN_STATUS_UPDATE);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_process_channel_select_ind
 *
 * Description :  This function processing of channel select indication sxi message.
 *
 * Parameters  :
 *          1  :  ind = pointer to message structure
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
void sxm_twn_process_channel_select_ind(const AudioTune * ind) {

    switch (service.state) {
        case TWN_SERVICE_NOT_CONFIGURED:
        case TWN_IN_IDLE_MODE:
            break;
        case TWN_PLAY_BULLETIN_OP_IN_PROGRESS:
            switch (ind->code) {
                case IC_BULLETIN_NOMINAL:
                    if (ind->secid == service.curBulletinInfo.bulletinEventId) {
                        service.sid = ind->sid;
                        service.pid = ind->p.pid;
                        CHANGE_SERVICE_STATE(TWN_PLAY_MODE);
                        NOTIFY(TWN_OPERATION_REQ_SUCCESS, TWN_BULLETIN_START_SUCCESS);
                        sxm_audio_mode_tracker_set_active_mode(AUDIO_MODE_TWN_ACTIVE);
                    }
                    break;
                case IC_BULLETIN_UNAVAIL:
                    if (ind->secid == service.curBulletinInfo.bulletinEventId) {
                        /* Going to previous state because the request could be sent from another TWN playback */
                        TWN_OP_STATE prev = service.prevState;
                        CHANGE_SERVICE_STATE(prev);
                        NOTIFY(TWN_OPERATION_REQ_FAIL, TWN_BULLETIN_START_FAIL);
                    }
                    break;
                default:
                    break;
            }
            break;
        case TWN_PLAY_MODE:
            switch (ind->code) {
                case IC_NOMINAL:
                case IC_TUNEMIX_NOMINAL:
                case IC_SCAN_NOMINAL:
                case IC_FLASH_EVENT_NOMINAL:
                    CHANGE_SERVICE_STATE(TWN_IN_IDLE_MODE);
                    NOTIFY(TWN_BULLETIN_MODE_EXITED);
                    sxm_audio_mode_tracker_drop_active_mode(AUDIO_MODE_TWN_ACTIVE);
                    break;
                default:
                    break;
            }
        default:
            break;
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_process_ir_playback_info_ind
 *
 * Description :  This function processing of playback info indication sxi message.
 *
 * Parameters  :
 *          1  :  ind = pointer to message structure
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
void sxm_twn_process_ir_playback_info_ind(const IRPlaybackInfoInd * ind) {

    if (IC_BULLETIN_NOMINAL == ind->code) {
        /* inform application that new ir playback progress info is available */
        NOTIFY(TWN_PLAYBACK_INFO);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_process_ir_playback_metadata_ind
 *
 * Description :  This function processing of playback metadata indication sxi message.
 *
 * Parameters  :
 *          1  :  pData = pointer to message structure
 * Returns     :
 *
 * Note        :  This can happen at any time tune scan is ON.
 ********************************************************************************/
void sxm_twn_process_ir_playback_metadata_ind(const IRPlaybackMetadataInd * ind) {

    if (ind->code == IC_BULLETIN_NOMINAL) {
        DATA_LOCK();
        service.sid = ind->sid;
        service.pid = ind->p.pid;
        DATA_UNLOCK();
        /* inform application that new ir playback metadata is available */
        NOTIFY(TWN_PLAYBACK_METADATA);
    }
}

/*******************************************************************************//**
 *
 * \brief Enables/disables application level callbacks
 * 
 * The routine provides ability to turn on/off application level callbacks. The
 * service will continue to run even if application callbacks are disabled. This
 * is used to save CPU cycles where application may be in mode where callbacks
 * for a particular service are not needed. Internally to the service it will
 * eliminate additional context switches associated with performing callback.
 *
 * \param[in] enable  TRUE list change callbacks are enabled and FALSE otherwise
 *
 ********************************************************************************/
void sxm_twn_application_callback_enable(BOOL enable) {

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        service.appCallbackEnabled = enable;
    }
    SERVICE_UNLOCK();
}

/*****************************************************************************//**
 *
 * \brief This function begins a TWN extraction.
 *
 * \retval      SXM_E_OK - extractions done.
 * \retval      SXM_E_STATE - needed service not running.
 *
 ********************************************************************************/
int sxm_twn_begin(void) {
    int rc = SXM_E_STATE;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        rc = sxm_sxi_global_table_begin();
    }
    SERVICE_UNLOCK();

    return rc;
}

/*****************************************************************************//**
 *
 * \brief This function ends a TWN extraction.
 *
 * \retval      SXM_E_OK - extractions done.
 * \retval      SXM_E_STATE - needed service not running.
 *
 ********************************************************************************/
int sxm_twn_end(void) {
    int rc = SXM_E_STATE;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        rc = sxm_sxi_global_table_end();
    }
    SERVICE_UNLOCK();

    return rc;
}
/*******************************************************************************//**
 *
 * \brief Extracts current twn playback metadata information
 * 
 * The routine provides metadata information for currently playing Traffic
 * and Weather Now bulletin.
 *
 * \param[out] pMetaInfo  pointer to metadata information structure which will
 *                        get populated
 * 
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  service is not started or running OK
 * \retval SXM_E_FAULT  NULL argument
 *
 ********************************************************************************/
int sxm_twn_extract_cur_playback_meta_info(TWN_CUR_PLAYBACK_META_INFO_STRUCT * pMetaInfo) {

    int rc = SXM_E_OK;
    VALID_BIT_POSITION_STRUCT validBitInfo;

    /* make sure valid pointer */
    if (pMetaInfo != NULL) {

        /* make sure service is running */
        SERVICE_LOCK_SHARED();
        if (IS_SERVICE_RUNNING_OK() && IS_TWN_MODE_CURRENTLY_ON()) {

            ushort sid;
            uint pid;

            DATA_LOCK();
            sid = service.sid;
            pid = service.pid;
            DATA_UNLOCK();

            rc = HLA_AUDIO_IMPL(extract_twn_cur_play_info, sid, pid, pMetaInfo);
            if (rc == SXM_E_OK) {

                validBitInfo.pixBit = TWN_PIX;
                validBitInfo.logoBit = TWN_LOGO;
                validBitInfo.backgroundBit = TWN_BACKGROUND;
                validBitInfo.programBit = TWN_PROGRAM;

                /* get image and program data */
                sxm_audio_util_extract_image_and_program_data(pMetaInfo->c.id, pMetaInfo->p.pid,
                    HLA_PIX_FIELD(pMetaInfo->pPix), HLA_IGS_FIELD(pMetaInfo->pBackground), HLA_IGS_FIELD(pMetaInfo->pLogo), HLA_EPG_FIELD(pMetaInfo->pProgram),
                    &pMetaInfo->valid, &validBitInfo);
            }
        } else {
            rc = SXM_E_STATE;
        }
        SERVICE_UNLOCK();

    } else {
        rc = SXM_E_FAULT;
    }

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts current twn playback progress information
 * 
 * The routine provides playback progress information for currently playing
 * Traffic and Weather Now bulletin.
 *
 * \param[out] pProgInfo  pointer to progress information structure which will
 *                        get populated
 * 
 * \retval SXM_E_OK success
 * \retval SXM_E_BUSY service not started or running OK
 * \retval SXM_E_NOENT data not available
 *
 ********************************************************************************/
int sxm_twn_extract_cur_playback_progress_info(TWN_CUR_PLAYBACK_PROGRESS_INFO_STRUCT * pProgInfo) {

    int rc;

    /* make sure valid pointer */
    if (pProgInfo != NULL) {

        /* make sure service is running */
        SERVICE_LOCK_SHARED();
        if (IS_SERVICE_RUNNING_OK() &&
            IS_TWN_MODE_CURRENTLY_ON()) {
          
            /* get current playback progress info */
            rc = sxm_sxi_extract_ir_replay(&pProgInfo->r);
        } else {
            rc = SXM_E_STATE;
        }
        SERVICE_UNLOCK();

     } else {
        rc = SXM_E_FAULT;
    }
    return rc;
}

/*******************************************************************************//**
 *
 * \brief P Provides current traffic and weather now bulletin status
 * 
 * The routine provides current bulletin status.
 *
 * \param[out] pStatus  pointer to where status will be populated
 * 
 * \retval SXM_E_OK    success
 * \retval SXM_E_FAULT null pointer
 * \retval SXM_E_STATE service not running
 *
 ********************************************************************************/
int sxm_twn_extract_bulletin_status(TWN_BULLETIN_STATUS *pStatus) {

    int rc = SXM_E_OK;

    /* make sure valid pointer */
    if (pStatus != NULL) {
        /* make sure service is running */
        SERVICE_LOCK_SHARED();
        if (IS_SERVICE_RUNNING_OK()) {

            DATA_LOCK();
            *pStatus = (TWN_BULLETIN_STATUS)service.curBulletinInfo.bulletinStatus;
            DATA_UNLOCK();

        } else {
            rc = SXM_E_STATE;
        }
        SERVICE_UNLOCK();

     } else {
        rc = SXM_E_FAULT;
    }

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_twn_req_app_callback
 *
 * Description :  This function informs application that some TWN change took place.
 *
 * Parameters  :
 *          1  :  changeType = type of operation change in Traffic and Weather Now service
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_twn_req_app_callback(uint status) {

    /* if callbacks enabled pass on to callback service */
    if (service.appCallbackEnabled) {
        sxm_callback_req(service.appCallback, SXM_AUDIO_CALLBACK_TRAFF_AND_WEATHER, status);
    }
}

/*******************************************************************************//**
 *
 * \brief Provides traffic and weather market id count
 * 
 * The routine provides current count of Traffic and Weather Now market id’s.
 *
 * \param[out] pCount  pointer to where count will be populated
 * 
 * \retval SXM_E_OK    success
 * \retval SXM_E_FAULT null pointer
 * \retval SXM_E_STATE service not running
 *
 ********************************************************************************/
int sxm_twn_extract_market_id_count(int *pCount) {
        
    int rc = SXM_E_OK;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
         if (pCount != NULL) {
             *pCount = 0;
              sxm_sxi_global_traffic_count(pCount);
         } else {
            rc = SXM_E_FAULT;
         }
    } else {
        rc = SXM_E_STATE;
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Sets overrides for Traffic/Weather Now
 *
 * The routine sets up overrides for a Traffic/Weather Now.
 *
 * \param[in] fta  free to air channel override value
 * \param[in] skp  skipped channel override value
 * \param[in] lck  locked channel override value
 * \param[in] mat  mature channel override value
 * \param[in] uns  unsubscribed channel override value
 *
 * \retval TS_REQ_SUCCESS  configuration request was good
 * \retval TS_REQ_FAIL_SERVICE_NOT_RUNNING_OK  service is not running correctly
 *
 ********************************************************************************/
SXESDK_API TWN_REQ_STATUS sxm_twn_set_overrides(BOOL fta, BOOL skp, BOOL lck, BOOL mat, BOOL uns) {

    TWN_REQ_STATUS rc = TWN_REQ_SUCCESS;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        uint overrides = 0;

        /* set overrides */
        if (fta) BITSET(overrides, FTA_BIT);
        if (skp) BITSET(overrides, SKP_BIT);
        if (lck) BITSET(overrides, LCK_BIT);
        if (mat) BITSET(overrides, MAT_BIT);
        if (uns) BITSET(overrides, UNS_BIT);

        /* temporary variable is used to guarantee atomic write to service.overrides and omit using DATA_LOCK for that */
        service.overrides = overrides;
    } else {
        rc = TWN_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Gets overrides for Traffic/Weather Now
 *
 * The routine retrieves overrides for Traffic/Weather Now.
 *
 * \param[out] pFta  pointer to free to air channel override value
 * \param[out] pSkp  pointer to skipped channel override value
 * \param[out] pLck  pointer to locked channel override value
 * \param[out] pMat  pointer to mature channel override value
 * \param[out] pUns  pointer to unsubscribed channel override value
 *
 * \retval TS_REQ_SUCCESS  configuration request was good
 * \retval TS_REQ_FAIL_SERVICE_NOT_RUNNING_OK  service is not running correctly
 * \retval TS_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM  parameter out of range
 *
 ********************************************************************************/
SXESDK_API TWN_REQ_STATUS sxm_twn_get_overrides(BOOL *pFta, BOOL *pSkp, BOOL *pLck, BOOL *pMat, BOOL *pUns) {
    TWN_REQ_STATUS rc = TWN_REQ_SUCCESS;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        if ((pFta != NULL) &&
            (pSkp != NULL) &&
            (pLck != NULL) &&
            (pMat != NULL) &&
            (pUns != NULL)) {

            /* temporary variable is used to guarantee atomic read from service.overrides and omit using DATA_LOCK for that */
            uint overrides = service.overrides;

            ISBITSET(overrides, FTA_BIT) ? (*pFta = TRUE) : (*pFta = FALSE);
            ISBITSET(overrides, SKP_BIT) ? (*pSkp = TRUE) : (*pSkp = FALSE);
            ISBITSET(overrides, LCK_BIT) ? (*pLck = TRUE) : (*pLck = FALSE);
            ISBITSET(overrides, MAT_BIT) ? (*pMat = TRUE) : (*pMat = FALSE);
            ISBITSET(overrides, UNS_BIT) ? (*pUns = TRUE) : (*pUns = FALSE);

        } else {
            rc = TWN_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM;
        }
    } else {
        rc = TWN_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Populates market info list
 * 
 * The routine provides market info for Traffic and Weather Now service.
 *
 * \param[out] pInfo     pointer to the array of info structs  which will
 *                       get populated
 * \param[in]  maxCount  maximum number of entries which can be copied
 * \param[out] actCount  actual number of entries copied.
 *
 * \retval SXM_E_OK    success
 * \retval SXM_E_FAULT null pointer
 * \retval SXM_E_INVAL invalid parameter
 * \retval SXM_E_STATE service not running
 *
 ********************************************************************************/

SXESDK_API int sxm_twn_extract_market_info(SXMTraffic *pInfo, int maxCount, int *actCount) {

    int rc = SXM_E_OK;
    SXMTraffic traffic;
    int i;

    SERVICE_LOCK_SHARED();
    if (!IS_SERVICE_RUNNING_OK()) {
        rc = SXM_E_STATE;
    }
    /* validate parameters */
    else if ((pInfo == NULL) || (actCount == NULL)) {
        rc = SXM_E_FAULT;
    }
    else if (maxCount == 0) {
        rc = SXM_E_INVAL;
    }
    else {
        /* start count of how many entries are actually retrieved */
        *actCount = 0;

        /* populate market id's going trough the list */
        for (i = 0; i < maxCount; i++) {
            /* get market info */
            if (sxm_sxi_global_traffic_ix(i, &traffic) == SXM_E_OK) {

                /* populate market info */
                pInfo[*actCount] = traffic;

                /* advance market id count */
                (*actCount)++;
            }
            else {
                break;
            }
        }
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Populates market id list
 * 
 * The routine provides market id list for Traffic and Weather Now service.
 *
 * \param[out] pMarketIdList  pointer to the array of market id's which will
 *                            get populated
 * \param[in]  maxCount       maximum number of entries which can be copied
 * \param[out] actCount       actual number of entries copied.
 *
 * \retval SXM_E_OK    success
 * \retval SXM_E_FAULT null pointer
 * \retval SXM_E_INVAL invalid parameter
 * \retval SXM_E_STATE service not running
 *
 ********************************************************************************/
int sxm_twn_extract_market_id_list(UINT16 *pMarketIdList, int maxCount, int *actCount) {

    int rc = SXM_E_OK;
    SXMTraffic traffic;
    int i;

    SERVICE_LOCK_SHARED();
    if (!IS_SERVICE_RUNNING_OK()) {
        rc = SXM_E_STATE;
    }
    /* validate parameters */
    else if ((pMarketIdList == NULL) || (actCount == NULL)) {
        rc = SXM_E_FAULT;
    }
    else if (maxCount == 0) {
        rc = SXM_E_INVAL;
    }
    else {
        /* start count of how many entries are actually retrieved */
        *actCount = 0;

        /* populate market id's going trough the list */
        for (i = 0; i < maxCount; i++) {
            /* get market info */
            if (sxm_sxi_global_traffic_ix(i, &traffic) == SXM_E_OK) {

                /* populate market id */
                pMarketIdList[*actCount] = traffic.id;

                /* advance market id count */
                (*actCount)++;
            }
            else {
                break;
            }
        }
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Populates market name corresponding to market id
 * 
 * The routine provides market name corresponding to market id provided.
 *
 * \param[out] pName     pointer to maket name which will get populated
 * \param[in]  marketId  market id for which name is retrieved
 *
 * \retval SXM_E_OK    success
 * \retval SXM_E_FAULT null pointer
 * \retval SXM_E_STATE service not running
 *
 ********************************************************************************/
int sxm_twn_extract_market_name(char *pName, UINT16 marketId) {
    int rc = SXM_E_OK;
    SXMTraffic traffic;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        /* validate parameters */
        if (pName != NULL) {
            
            if (sxm_sxi_global_traffic_id(marketId, &traffic) == SXM_E_OK) {
                memcpy(pName, traffic.full, sizeof(traffic.full));
            } else {
                rc = SXM_E_NOENT;
            }
        } else {
            rc = SXM_E_FAULT;
        }
    } else {
        rc = SXM_E_STATE;
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************
*
* Function    :  sxm_twn_send_message
*
* Description :  Sends a service-specific message
*
* Parameters  :  msgType       - message type
*                msgData       - pointer to message data
*                msgSize       - message data size in bytes
*
* Returns     :  Returns TRUE if successful and FALSE otherwise
********************************************************************************/
static BOOL sxm_twn_send_message(TWN_MSG_TYPE msgType, const void *msgData, uint msgSize)
{
    return sxm_hla_audio_send_any_message(HLA_TWN_SPECIFIC, msgType, msgData, msgSize, FALSE);
}

#endif /* !SXM_USE_GEN8 */

