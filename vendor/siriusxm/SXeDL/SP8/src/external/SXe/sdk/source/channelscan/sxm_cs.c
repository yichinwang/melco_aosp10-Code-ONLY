/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
 *
 *$Workfile:      sxm_cs.c $
 *$Author(s):     Eugene Lopatukhin $
 *$Creation Date: 4/27/2015 $
 *
 *DESCRIPTION
 *
 *      Implementation file for Channel Scan service.
 *
 *******************************************************************************/

#include "sxm_build.h"

#if (!SXM_USE_GEN8)

#include "sxm_cs_defs.h"
#include "sxm_cs_incl.h"
#include "sxm_audio.h"
#include <util/sxm_noname_internal.h>
#include <util/sxm_common_internal.h>
#include <util/sxm_audio_util_internal.h>
#include <util/sxm_callback_incl.h>
#include <audio/sxm_audio_mode_tracker_incl.h>
#include <audio/sxm_hla_audio_incl.h>
#include <audio/sxm_audio_internal.h>
#include <sxi/sxm_sxi_internal.h>
#include <tunescan/sxm_ts_incl.h>

/* CS service message types */
typedef enum {
    CS_MODE_START,
    CS_MODE_STOP,
    CS_MODE_ABORT,
    CS_MODE_SKIP_FW,
    CS_MODE_SKIP_BK,
} CS_MSG_TYPE;

/* CS service state operational state */
typedef enum {
    CS_IN_IDLE_MODE = 0,                /**< inactive */
    CS_SCAN_STARTING_IN_PROGRESS,       /**< starting */
    CS_SCAN_IN_PROGRESS,                /**< scanning */
} CS_OP_STATE;

typedef enum {
    START_ALL_CHAN_SCAN,
    START_CATEGORY_SCAN,
    START_CHAN_LIST_SCAN
} SCAN_START_TYPE;

/* Channel Scan Configuration data */
typedef struct {
    int selType;
    int playSeconds;
    int catId;
    int sidCount;
    ushort sidList[SXI_SP_MAX_SID];
} CS_CONFIG_SCAN;

/* Channel Scan service structure */
typedef struct
{
    /* operational state of channel scan service */
    CS_OP_STATE state;

    /* previous state of channel scan service */
    CS_OP_STATE prevState;

    /* currently palying sid */
    UINT16 sid;

    /* currently playing pid */
    uint pid;

    /* overrides for channel scan -- should be of type (u)int to allow atomic read/write
       use volatile keyword to turn off compiler optimizations on it */
    volatile uint overrides;

    /* protection from multiple tread simultaneous access */
    SXMMutex_t dataMutex;

    /* notification callback registered by application */
    void(*appCallback)(int, int);

    /* controls if application callbacks are turned on */
    BOOL appCallbackEnabled;

} CS_SERVICE_STRUCT;


/* private data */
/* cs service attributes */
static CS_SERVICE_STRUCT service;

/* check if cs is idle */
#define IS_CS_IDLE() (service.state == CS_IN_IDLE_MODE)

/* check if cs is starting */
#define IS_CS_STARTING_IN_PROGRESS() (service.state == CS_SCAN_STARTING_IN_PROGRESS)

/* check if cs is currently running in steady state */
#define IS_CS_IN_SCAN_STATE() (service.state == CS_SCAN_IN_PROGRESS)

/* check if cs is currently handling request */
#define IS_CS_CUR_PROCESSING_REQ_STATE() (service.state == CS_SCAN_STARTING_IN_PROGRESS)

/* check if cs is active */
#define IS_CS_MODE_CURRENTLY_ON() \
    (IS_CS_IN_SCAN_STATE() || \
     (service.state == CS_SCAN_STARTING_IN_PROGRESS && \
      service.prevState == CS_SCAN_IN_PROGRESS))

#define CHANGE_SERVICE_STATE(newState) ((service.prevState = service.state), (service.state = newState))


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

/* processing under application call context (very fast/non blocking) */
static CS_REQ_STATUS sxm_cs_process_stop_req(void);
static CS_REQ_STATUS sxm_cs_process_abort_req(void);
static CS_REQ_STATUS sxm_cs_process_skip_forward_req(void);
static CS_REQ_STATUS sxm_cs_process_skip_back_req(void);

/* internal processing under hla audio thread context */
static void sxm_cs_process_start_req_int(const CS_CONFIG_SCAN *);
static void sxm_cs_process_stop_req_int(void);
static void sxm_cs_process_abort_req_int(void);
static void sxm_cs_process_skip_forward_req_int(void);
static void sxm_cs_process_skip_back_req_int(void);
static void sxm_cs_process_mode_req_generic_int(CS_CALLBACK_DETAIL successDetail, int chanSelCmd);

/* application callback handling */
static void sxm_cs_req_app_callback(uint status);

/* Private macros */
#define DATA_LOCK() sxm_mutex_lock(&service.dataMutex)
#define DATA_UNLOCK() sxm_mutex_unlock(&service.dataMutex)

#define ARG_TYPE(...) EXPAND(GET_ARG_1(__VA_ARGS__))
#define ARG_DETAIL(...) EXPAND(GET_ARG_2(__VA_ARGS__,CS_DETAIL_NONE))
#define ARG_SID(...) EXPAND(GET_ARG_3(__VA_ARGS__,0,0))

#define NOTIFY_APP(t,d,s) sxm_cs_req_app_callback(SET_CS_CALLBACK_STATUS_SID_CH(t,d,s))
#define NOTIFY(...) EXPAND(NOTIFY_APP(ARG_TYPE(__VA_ARGS__),ARG_DETAIL(__VA_ARGS__),ARG_SID(__VA_ARGS__)))

/*******************************************************************************
 *
 * Function    :  sxm_cs_start
 *
 * Description :  This function starts Channel Scan service.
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
int sxm_cs_start(void(*callback)(int, int)) {

    int rc = SXM_E_NOMEM;

    /* initialize service memory */
    memset(&service, 0, sizeof(service));

    /* create data protection mutex (recursive) */
    if (sxm_mutex_init(&service.dataMutex, SXM_MUTEX_TYPE_RECURSIVE) == SXM_EPAL_OK) {

        service.appCallback = callback;
        service.appCallbackEnabled = TRUE;
        service.state = CS_IN_IDLE_MODE;
        service.prevState = CS_IN_IDLE_MODE;
        rc = SXM_E_OK;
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

    /* free up mutex */
    sxm_mutex_destroy(&service.dataMutex);

    /* inform app service is stopped */
    NOTIFY(CS_SERVICE_STOPPED);
    service.appCallbackEnabled = FALSE;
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
        case CS_MODE_STOP:
            sxm_cs_process_stop_req_int();
            break;
        case CS_MODE_ABORT:
            sxm_cs_process_abort_req_int();
            break;
        case CS_MODE_SKIP_FW:
            sxm_cs_process_skip_forward_req_int();
            break;
        case CS_MODE_SKIP_BK:
            sxm_cs_process_skip_back_req_int();
            break;
        default:
            break;
    }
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

    CS_REQ_STATUS rc = CS_REQ_SUCCESS;
    CS_CONFIG_SCAN config;

    /* make sure service is up and running */
    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {

        if (IS_IN_RANGE(playSeconds, PLAY_SEC_MIN, PLAY_SEC_MAX)) {
            config.selType = SXI_SCAN_CHAN_IN_CATID;
            config.playSeconds = playSeconds;
            config.catId = SXI_CATID_ALL_NUM;
            config.sidCount = 0;
            /* issue request to do start of all channel scan */
            if (!CS_SEND(CS_MODE_START, config)) {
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
    CS_CONFIG_SCAN config;

    /* make sure service is up and running */
    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {

        if (IS_IN_RANGE(playSeconds, PLAY_SEC_MIN, PLAY_SEC_MAX) &&
            (((catId >= SXI_CATID_MIN_NUM) && (catId <= SXI_CATID_MAX_NUM)) || (catId == SXI_CATID_ALL_NUM))) {
            config.selType = SXI_SCAN_CHAN_IN_CATID;
            config.playSeconds = playSeconds;
            config.catId = catId;
            config.sidCount = 0;

            /* issue request to do start of all channel scan */
            if (!CS_SEND(CS_MODE_START, config)) {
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
    CS_CONFIG_SCAN config;
    int i;

    /* make sure service is up and running */
    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        if ((IS_IN_RANGE(playSeconds, PLAY_SEC_MIN, PLAY_SEC_MAX)) &&
            (IS_IN_RANGE(sidCount, CONFIG_MIN_SID_COUNT, SXI_SP_MAX_SID)) &&
            (sidList != NULL)) {

            config.selType = SXI_SCAN_INCLUDE_LIST;
            config.playSeconds = playSeconds;
            config.catId = 0;
            config.sidCount = sidCount;
            for (i = 0; i < sidCount; i++) {
                config.sidList[i] = sidList[i];
            }

            /* issue request to do start of all channel scan */
            if (!CS_SEND(CS_MODE_START, config)) {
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
                reqStatus = sxm_cs_process_stop_req();
                break;
            case CS_ABORT_SCAN:
                reqStatus = sxm_cs_process_abort_req();
                break;
            case CS_SKIP_FORWARD:
                reqStatus = sxm_cs_process_skip_forward_req();
                break;
            case CS_SKIP_BACK:
                reqStatus = sxm_cs_process_skip_back_req();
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
 * Function    :  sxm_cs_process_stop_req
 *
 * Description :  This function handles stopping channel scan when it is in progress. It is a non blocking
 *             :  call and callback will be used to notify application if Channel Scan was stopped successfully.
 *
 * Parameters  :
 *
 * Returns     :  CS_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static CS_REQ_STATUS sxm_cs_process_stop_req(void) {
    return CS_SEND_RET(CS_MODE_STOP);
}

/*******************************************************************************
 *
 * Function    :  sxm_cs_process_abort_req
 *
 * Description :  This function handles aborting channel scan when it is in progress. It is a non blocking
 *             :  call and callback will be used to notify application if Channel Scan was stopped successfully.
 *
 * Parameters  :
 *
 * Returns     :  CS_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static CS_REQ_STATUS sxm_cs_process_abort_req(void) {
    return CS_SEND_RET(CS_MODE_ABORT);
}

/*******************************************************************************
 *
 * Function    :  sxm_cs_process_skip_forward_req
 *
 * Description :  This function handles skipping forward  when channel scan is in progress. It is a non blocking
 *             :  call and callback will be used to notify application if operation was successful.
 *
 * Parameters  :
 *
 * Returns     :  CS_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static CS_REQ_STATUS sxm_cs_process_skip_forward_req(void) {
    return CS_SEND_RET(CS_MODE_SKIP_FW);
}

/*******************************************************************************
 *
 * Function    :  sxm_cs_process_skip_back_req
 *
 * Description :  This function handles skipping back when channel scan is in progress. It is a non blocking
 *             :  call and callback will be used to notify application if operation was successful.
 *
 * Parameters  :
 *
 * Returns     :  CS_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static CS_REQ_STATUS sxm_cs_process_skip_back_req(void) {
    return CS_SEND_RET(CS_MODE_SKIP_BK);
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
static void sxm_cs_process_start_req_int(const CS_CONFIG_SCAN * config) {

    ChanSelectCfg chanSelectCfg;

    /* make sure not in a middle of processing previous request */
    if (!IS_CS_CUR_PROCESSING_REQ_STATE()) {

        /* get the current channel select configuration */
        if (sxm_sxi_get_chan_select_cfg(&chanSelectCfg) == SXM_E_OK) {

            /* configure channel selection command */
            if (sxm_sxi_chan_select_cfg(chanSelectCfg.FeatureControl, chanSelectCfg.PlayPoint,
                config->playSeconds, chanSelectCfg.ChannelScanInclude,
                chanSelectCfg.ChannelScanExclude) == SXM_E_OK) {

                /* set up sid list only if needed */
                if (config->sidCount) {
                    /* apply channel scan attributes to specified SID list */
                    if (sxm_sxi_chan_attrib_list(SXI_ATTRIBUTE_APPLY_SCAN_INCLUDE, config->sidCount, config->sidList) == SXM_E_OK) {
                        /* perform selection  */
                        if (sxm_sxi_tune(config->selType, 0, config->catId, (int)service.overrides, SXI_I2S_PATH_ENABLED) != SXM_E_OK) {
                            NOTIFY(CS_OPERATION_REQ_FAIL, CS_FAIL_SXI_TIMEOUT);
                        } else {
                            /* request ok update state */
                            CHANGE_SERVICE_STATE(CS_SCAN_STARTING_IN_PROGRESS);
                        }
                    } else {
                         NOTIFY(CS_OPERATION_REQ_FAIL, CS_FAIL_SXI_TIMEOUT);
                    }
                } else {
                    /* perform selection  */
                    if (sxm_sxi_tune(config->selType, 0, config->catId, (int)service.overrides, SXI_I2S_PATH_ENABLED) != SXM_E_OK) {
                        NOTIFY(CS_OPERATION_REQ_FAIL, CS_FAIL_SXI_TIMEOUT);
                    } else {
                        /* request ok update state */
                        CHANGE_SERVICE_STATE(CS_SCAN_STARTING_IN_PROGRESS);
                    }
                }
            } else {
                NOTIFY(CS_OPERATION_REQ_FAIL, CS_FAIL_SXI_TIMEOUT);
            }
        } else {
            NOTIFY(CS_OPERATION_REQ_FAIL);
        }
    } else {
         NOTIFY(CS_OPERATION_REQ_FAIL, CS_BUSY_PROCESSING_PREV_REQ);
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

    sxm_cs_process_mode_req_generic_int(CS_STOP_SUCCESS, SXI_SCAN_STOP_CURRENT_TRACK);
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

    sxm_cs_process_mode_req_generic_int(CS_ABORT_SUCCESS, SXI_SCAN_ABORT_RESUME_PLAYBACK);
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

    sxm_cs_process_mode_req_generic_int(CS_SKIP_FORWARD_SUCCESS, SXI_SCAN_SKIP_FORWARD);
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

    sxm_cs_process_mode_req_generic_int(CS_SKIP_BACK_SUCCESS, SXI_SCAN_SKIP_BACK);
}

/*******************************************************************************
 *
 * Function    :  sxm_cs_process_mode_req_generic_int
 *
 * Description :  This generic channel scan navigation function.
 *
 * Parameters  :
 *          1  :  successDetail = success notification detail value
 *          2  :  chanSelCmd = sxi command to perform operation
 * Returns     :
 *
 * Note        :  Successful callback only occurs after command response is received.
 ********************************************************************************/
static void sxm_cs_process_mode_req_generic_int(CS_CALLBACK_DETAIL successDetail, int chanSelCmd) {

    if (IS_CS_CUR_PROCESSING_REQ_STATE()) {
        NOTIFY(CS_OPERATION_REQ_FAIL, CS_BUSY_PROCESSING_PREV_REQ);
        return;
    }

    if (!IS_CS_IN_SCAN_STATE()) {
        NOTIFY(CS_OPERATION_REQ_FAIL, CS_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
        return;
    }

    if (sxm_sxi_tune(chanSelCmd, 0, 0, (int)service.overrides, SXI_I2S_PATH_ENABLED) != SXM_E_OK) {

        /* problem performing selection (assume sxi msg did not make it) */
        NOTIFY(CS_OPERATION_REQ_FAIL, CS_FAIL_SXI_TIMEOUT);
    }

    /* req went out ok
       module is always right !!!
       since it has accepted the request, it will process it as appropriate
       report success */
    NOTIFY(CS_OPERATION_REQ_SUCCESS, successDetail);
}

/*******************************************************************************
 *
 * Function    :  sxm_cs_go_idle
 *
 * Description :  Moves the service to IDLE state with informing the application.
 *
 * Parameters  :  None
 *
 * Returns     :  None
 *
 * Note        :
 ********************************************************************************/
static void sxm_cs_go_idle(void)
{
    DATA_LOCK();
    service.sid = 0;
    service.pid = 0;
    DATA_UNLOCK();
    CHANGE_SERVICE_STATE(CS_IN_IDLE_MODE);
    NOTIFY(CS_ABORTED_BY_MODULE);
    NOTIFY(CS_NO_SCAN_CONTENT_AVAILABLE);
    sxm_audio_mode_tracker_drop_active_mode(AUDIO_MODE_CS_ACTIVE);
}

/*******************************************************************************
 *
 * Function    :  sxm_cs_force_idle
 *
 * Description :  Forces the service to move from SCANNING to IDLE state.
 *
 * Parameters  :  None
 *
 * Returns     :  None
 *
 * Note        :  Should be used in either HLA thread context or under HLA service lock
 ********************************************************************************/
void sxm_cs_force_idle(void)
{
    if (IS_CS_IN_SCAN_STATE()) {
        sxm_cs_go_idle();
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_cs_process_channel_select_ind
 *
 * Description :  This function processing of channel select indication sxi message.
 *
 * Parameters  :
 *          1  :  ind = pointer to parsed indication
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
void sxm_cs_process_channel_select_ind(const AudioTune * ind) {

    CS_OP_STATE prev;

    switch (service.state) {
        case CS_IN_IDLE_MODE:
            /* ignore maybe doing other types of scan */
            break;
        case CS_SCAN_STARTING_IN_PROGRESS:
            switch (ind->code) {
                case IC_SCAN_NOMINAL:
                    /* shut down TS since CS becomes active */
                    sxm_ts_force_idle();
                    /* channel scan started successfully */
                    DATA_LOCK();
                    service.sid = ind->sid;
                    service.pid = ind->p.pid;
                    DATA_UNLOCK();
                    CHANGE_SERVICE_STATE(CS_SCAN_IN_PROGRESS);
                    NOTIFY(CS_OPERATION_REQ_SUCCESS, CS_START_SUCCESS, ind->sid);
                    sxm_audio_mode_tracker_set_active_mode(AUDIO_MODE_CS_ACTIVE);
                    NOTIFY(CS_TRACK_METADATA_AVAILABLE);
                    break;
                case IC_NO_CHAN:
                    /* Going to previous state because the request could be sent from another Channel Scan */
                    prev = service.prevState;
                    CHANGE_SERVICE_STATE(prev);
                    NOTIFY(CS_OPERATION_REQ_FAIL, CS_START_FAIL);
                    break;
                default:
                    /* ignore this indication because it shouldn't be a result of scan start,
                       but it can be a delayed/repeated indication generated as a result of
                       previous commands */
                    break;
            }
            break;
        case CS_SCAN_IN_PROGRESS:
            switch (ind->code) {
                case IC_SCAN_NOMINAL:
                    DATA_LOCK();
                    service.sid = ind->sid;
                    service.pid = ind->p.pid;
                    DATA_UNLOCK();
                    NOTIFY(CS_TRACK_METADATA_AVAILABLE);
                    break;
                case IC_NO_CHAN:
                case IC_SCAN_ABORTED:
                case IC_NOMINAL:
                case IC_TUNEMIX_NOMINAL:
                case IC_BULLETIN_NOMINAL:
                case IC_FLASH_EVENT_NOMINAL:
                    sxm_cs_go_idle();
                    break;
                default:
                    break;
            }
            break;
        default:
            break;
    }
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

    /* make sure valid pointer */
    if (pMetaInfo != NULL) {

        /* make sure service is running */
        SERVICE_LOCK_SHARED();
        if (IS_SERVICE_RUNNING_OK() && IS_CS_MODE_CURRENTLY_ON()) {

            ushort sid;
            uint pid;

            DATA_LOCK();
            sid = service.sid;
            pid = service.pid;
            DATA_UNLOCK();

            rc = HLA_AUDIO_IMPL(extract_cs_cur_play_info, sid, pid, pMetaInfo);
            if (SXM_E_OK != rc) {

                validBitInfo.pixBit = CS_PIX;
                validBitInfo.logoBit = CS_LOGO;
                validBitInfo.backgroundBit = CS_BACKGROUND;
                validBitInfo.programBit = CS_PROGRAM;

                /* get image and program data */
                sxm_audio_util_extract_image_and_program_data(pMetaInfo->cb.id, pMetaInfo->p.pid,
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

/***************************************************************************//**
 *
 * \brief Sets overrides for channel scan.
 *
 * \param[in] fta boolean free to air value
 * \param[in] skp boolean skipped value
 * \param[in] lck boolean locked value
 * \param[in] mat boolean mature value
 * \param[in] uns boolean unsubscribed value
 *
 * \return CS_REQ_SUCCESS if operation successfull and error code otherwise
 *
 ********************************************************************************/
CS_REQ_STATUS sxm_cs_set_overrides(BOOL fta, BOOL skp, BOOL lck, BOOL mat, BOOL uns) {

    CS_REQ_STATUS rc = CS_REQ_SUCCESS;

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
        rc = CS_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
    }
    SERVICE_UNLOCK();

    return rc;
}

/***************************************************************************//**
 *
 * \brief Gets overrides for channel scan.
 *
 * \param[out] pFta pointer to boolen free to air value
 * \param[out] pSkp pointer to boolean skipped value
 * \param[out] pLck pointer to boolean locked value
 * \param[out] pMat pointer to boolean mature value
 * \param[out] pUns pointer to boolean unsubscribed value
 *
 * \return CS_REQ_SUCCESS if operation successfull and error code otherwise
 *
 ********************************************************************************/
CS_REQ_STATUS sxm_cs_get_overrides(BOOL *pFta, BOOL *pSkp, BOOL *pLck, BOOL *pMat, BOOL *pUns) {
    CS_REQ_STATUS rc = CS_REQ_SUCCESS;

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

#endif /* !SXM_USE_GEN8 */

