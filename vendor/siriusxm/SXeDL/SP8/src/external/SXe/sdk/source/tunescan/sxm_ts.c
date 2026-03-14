/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************//**
 * \file sxm_ts.c
 * \author Eugene Lopatukhin
 * \date 2/11/2014
 *
 * Implementation file for Tune Scan service
 ******************************************************************************/

#include "sxm_build.h"

#if (!SXM_USE_GEN8)

#include "sxm_sxi.h"
#include "sxm_ts_defs.h"
#include "sxm_ts_incl.h"
#include "sxm_audio.h"
#include <util/sxm_noname_internal.h>
#include <util/sxm_common_internal.h>
#include <util/sxm_callback_incl.h>
#include <util/sxm_audio_util_internal.h>
#include <audio/sxm_audio_mode_tracker_incl.h>
#include <audio/sxm_hla_audio_incl.h>
#include <audio/sxm_audio_internal.h>
#include <sxi/sxm_sxi_internal.h>
#include <channelscan/sxm_cs_incl.h>


// TODO: When ts service is stopped and restarted the number of available tune scan tracks is lost. Need to wait
// for additional indication to get this count updated. Problem is until this comes in there is not way to know
// if enough items to enter ts service. Need to re-visit case of starting/stopping and restarting service and then
// going into tune scan. Maybee dont bother with count.?????

/* TS service message types */
typedef enum {
    TS_SERVICE_CONFIG,
    TS_MODE_START_SF,
    TS_MODE_START_MO,
    TS_MODE_STOP,
    TS_MODE_ABORT,
    TS_MODE_SKIP_FW,
    TS_MODE_SKIP_BK,
    TS_MODE_SKIP_OPP_SCAN_DIR
} TS_MSG_TYPE;

/* TS service state operational state */
typedef enum {
    TS_SERVICE_NOT_CONFIGURED = 0,      /**< not yet configured, inactive */
    TS_IN_IDLE_MODE,                    /**< configured but inactive */
    TS_SCAN_STARTING_IN_PROGRESS,       /**< starting */
    TS_SCAN_IN_PROGRESS,                /**< scanning */
} TS_OP_STATE;

/* Service Configuration data */
typedef struct {
    UINT8 playSeconds;
    INT32 sidCount;
    UINT16 sidList[SXI_SP_MAX_SID];
} TS_CONFIGURATION;

/* Tune Scan service structure */
typedef struct
{
    /* operational state of tune scan service */
    TS_OP_STATE state;

    /* previous state of tune scan service */
    TS_OP_STATE prevState;

    /* overrides for tune scan -- should be of type (u)int to allow atomic read/write
       use volatile keyword to turn off compiler optimizations on it */
    volatile uint overrides;

    /* sid of channel the last IrPlaybackMetadataInd is received for */
    ushort sid;

    /* pid of track the last IrPlaybackMetadataInd is received for */
    uint pid;

    /* protection from multiple tread simultaneous access */
    SXMMutex_t dataMutex;

    /* notification callback registered by application */
    void(*appCallback)(int, int);

    /* controls if application callbacks are turned on */
    BOOL appCallbackEnabled;

} TS_SERVICE_STRUCT;


/* private data */
/* ts service attributes */
static TS_SERVICE_STRUCT service;

/* check if ts is idle */
#define IS_TS_IDLE() (service.state == TS_IN_IDLE_MODE)

/* check if ts has been configured */
#define IS_TS_CONFIGURED() (service.state != TS_SERVICE_NOT_CONFIGURED)

/* check if ts is starting */
#define IS_TS_STARTING_IN_PROGRESS() (service.state == TS_SCAN_STARTING_IN_PROGRESS)

/* check if ts is currently running in steady state */
#define IS_TS_IN_SCAN_STATE() (service.state == TS_SCAN_IN_PROGRESS)

/* check if ts is currently on in any state including transitional states */
#define IS_TS_CONFIGURED_AND_NOT_IDLE() ((service.state != TS_SERVICE_NOT_CONFIGURED) && \
                                         (service.state != TS_IN_IDLE_MODE))

/* check if ts is currently handling request */
#define IS_TS_CUR_PROCESSING_REQ_STATE() (service.state == TS_SCAN_STARTING_IN_PROGRESS)

/* check if ts is active */
#define IS_TS_MODE_CURRENTLY_ON() \
    (IS_TS_IN_SCAN_STATE() || \
     (service.state == TS_SCAN_STARTING_IN_PROGRESS && \
      service.prevState == TS_SCAN_IN_PROGRESS))

#define CHANGE_SERVICE_STATE(newState) ((service.prevState = service.state), (service.state = newState))


/* Helper macros for sending messages to the service
   1. TS_SEND(msg, var) to send a service specific message with data from 'var'
   2. TS_SEND(msg) to send a service specific message with no data
*/
#define TS_SEND(...) sxm_ts_send_message( \
    HLA_MSG_ARG_TYPE(__VA_ARGS__), \
    HLA_MSG_ARG_DATA_PTR(__VA_ARGS__), \
    HLA_MSG_ARG_DATA_SIZE(__VA_ARGS__))

#define TS_SEND_RET(...) (EXPAND(TS_SEND(__VA_ARGS__)) ? TS_REQ_SUCCESS : TS_REQ_FAIL_PROBLEM_QUEUEING_REQUEST)

static BOOL sxm_ts_send_message(TS_MSG_TYPE msgType, const void *msgData, uint msgSize);

/* private functions */

/* service level request processing */
static void sxm_ts_process_service_config_req_int(const TS_CONFIGURATION *);
/* processing under application call context (very fast/non blocking) */
static TS_REQ_STATUS sxm_ts_process_start_sf_req(void);
static TS_REQ_STATUS sxm_ts_process_start_mo_req(void);
static TS_REQ_STATUS sxm_ts_process_stop_req(void);
static TS_REQ_STATUS sxm_ts_process_abort_req(void);
static TS_REQ_STATUS sxm_ts_process_skip_forward_req(void);
static TS_REQ_STATUS sxm_ts_process_skip_back_req(void);
static TS_REQ_STATUS sxm_ts_process_skip_opp_dir_req(void);

/* internal processing under hla audio thread context */
static void sxm_ts_process_start_sf_req_int(void);
static void sxm_ts_process_start_mo_req_int(void);
static void sxm_ts_process_stop_req_int(void);
static void sxm_ts_process_abort_req_int(void);
static void sxm_ts_process_skip_forward_req_int(void);
static void sxm_ts_process_skip_back_req_int(void);
static void sxm_ts_process_skip_opp_dir_req_int(void);
static void sxm_ts_process_mode_start_req_generic_int(TS_OP_STATE newState, int chanSelCmd);
static void sxm_ts_process_mode_req_generic_int(TS_CALLBACK_DETAIL successDetail, int chanSelCmd);
static BOOL sxm_ts_is_sid_list_only_music_channels(INT32 sidCount, UINT16 *sidList);

/* application callback handling */
static void sxm_ts_req_app_callback(uint status);

/* Private macros */
#define DATA_LOCK() sxm_mutex_lock(&service.dataMutex)
#define DATA_UNLOCK() sxm_mutex_unlock(&service.dataMutex)

#define ARG_TYPE(...) EXPAND(GET_ARG_1(__VA_ARGS__))
#define ARG_DETAIL(...) EXPAND(GET_ARG_2(__VA_ARGS__,TS_DETAIL_NONE))
#define ARG_SID(...) EXPAND(GET_ARG_3(__VA_ARGS__,0,0))

#define NOTIFY_APP(t,d,s) sxm_ts_req_app_callback(SET_TS_CALLBACK_STATUS_SID_CH(t,d,s))
#define NOTIFY(...) EXPAND(NOTIFY_APP(ARG_TYPE(__VA_ARGS__),ARG_DETAIL(__VA_ARGS__),ARG_SID(__VA_ARGS__)))

/*******************************************************************************
 *
 * Function    :  sxm_ts_start
 *
 * Description :  This function starts Tune Scan service.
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
int sxm_ts_start(void(*callback)(int, int)) {

    int rc = SXM_E_NOMEM;

    /* initialize service memory */
    memset(&service, 0, sizeof(service));

    /* create data protection mutex (recursive) */
    if (sxm_mutex_init(&service.dataMutex, SXM_MUTEX_TYPE_RECURSIVE) == SXM_EPAL_OK) {

        service.appCallback = callback;
        service.appCallbackEnabled = TRUE;
        service.state = TS_SERVICE_NOT_CONFIGURED;
        service.prevState = TS_SERVICE_NOT_CONFIGURED;
        rc = SXM_E_OK;
    }

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_ts_stop
 *
 * Description :  This function stops Tune Scan service and frees up its resources.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :  A part of HLA termination procedure
 *             :  Executed under exclusive lock. Must be free of other HLA locks.
 ********************************************************************************/
void sxm_ts_stop(void) {

    /* free up mutex */
    sxm_mutex_destroy(&service.dataMutex);

    /* inform app service is stopped */
    NOTIFY(TS_SERVICE_STOPPED);
    service.appCallbackEnabled = FALSE;
}

/*******************************************************************************
 *
 * Function    :  sxm_ts_process
 *
 * Description :  TS service processing done here.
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
void sxm_ts_process(uint msgType, const void * msgData, uint msgSize) {

    switch(msgType) {
        case TS_SERVICE_CONFIG:
            if (NULL != msgData && sizeof(TS_CONFIGURATION) == msgSize) {
                sxm_ts_process_service_config_req_int((const TS_CONFIGURATION *)msgData);
            }
            break;
        case TS_MODE_START_SF:
            sxm_ts_process_start_sf_req_int();
            break;
        case TS_MODE_START_MO:
            sxm_ts_process_start_mo_req_int();
            break;
        case TS_MODE_STOP:
            sxm_ts_process_stop_req_int();
            break;
        case TS_MODE_ABORT:
            sxm_ts_process_abort_req_int();
            break;
        case TS_MODE_SKIP_FW:
            sxm_ts_process_skip_forward_req_int();
            break;
        case TS_MODE_SKIP_BK:
            sxm_ts_process_skip_back_req_int();
            break;
        case TS_MODE_SKIP_OPP_SCAN_DIR:
            sxm_ts_process_skip_opp_dir_req_int();
            break;
        default:
            break;
    }
}

/*******************************************************************************//**
 *
 * \brief Configures service before it can be used
 * 
 * Service must be configured before it can be used.
 * This is a non-blocking call. Callback will be used to notify application
 * if configuration was successful or not.
 *
 * \param[in] playSeconds  time is sec for each scan item to be played
 * \param[in] sidCount     number of entries in array of SID's
 * \param[in] sidList      pointer to array of SID's
 * 
 * \retval TS_REQ_SUCCESS
 * configuration request was good
 * \retval TS_REQ_FAIL_PROBLEM_QUEUEING_REQUEST
 * was unable to process request due to queueing issue
 * \retval TS_REQ_FAIL_SERVICE_NOT_RUNNING_OK
 * service is not running correctly
 * \retval TS_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM
 * parameter out of range
 *
 ********************************************************************************/
TS_REQ_STATUS sxm_ts_configure(UINT8 playSeconds, INT32 sidCount, UINT16 *sidList) {

    TS_REQ_STATUS rc = TS_REQ_SUCCESS;
    TS_CONFIGURATION config;
    int i;

    /* make sure service is up and running and not in the middle processing request */
    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {

        /* make sure data is good */
        if ((sidList != NULL) && 
            (IS_IN_RANGE(sidCount, 0, SXI_SP_MAX_SID)) && 
            (IS_IN_RANGE(playSeconds, PLAY_SEC_MIN, PLAY_SEC_MAX)) &&
            (sxm_ts_is_sid_list_only_music_channels(sidCount, sidList))) {

            /* copy configuration data */
            config.playSeconds = playSeconds;
            config.sidCount = sidCount;
            for (i = 0; i < sidCount; i++) {
                config.sidList[i] = sidList[i];
            }

            /* issue request to do tune scan configuration */
            if (!TS_SEND(TS_SERVICE_CONFIG, config)) {
                rc = TS_REQ_FAIL_PROBLEM_QUEUEING_REQUEST;
            }
        } else {
            rc = TS_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM;
        }
    } else {
        rc = TS_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_ts_is_sid_list_only_music_channels
 *
 * Description :  This function checks sid list to make sure all sids correspond to
 *             :  music channels.
 *
 * Parameters  :
 *          1  :  sidCount = number of entries in array of SID's
 *          2  :  sidList = pointer to array of SID's
 *
 * Returns     :  TRUE if all sids correspond to music channels and FALSE otherwise.
 *
 * Note        :
 ********************************************************************************/
static BOOL sxm_ts_is_sid_list_only_music_channels(INT32 sidCount, UINT16 *sidList) {
    BOOL rc = TRUE;
    int i;

    for(i = 0; i < sidCount; i++) {
        if (sxm_sxi_is_sid_in_smart_favorite_list(sidList[i]) != SXM_E_OK) {
            rc = FALSE;
            break;
        }
    }

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Requests operation to be performed by the tune scan service
 * 
 * The routine provides ability for application to control TS operation.
 * The application will be notified in the form of callback if request was
 * successfully processed or not.
 *
 * \param[in] reqType  type of supported request
 * 
 * \return return code
 *
 ********************************************************************************/
TS_REQ_STATUS sxm_ts_issue_op_req(TS_REQ_TYPE reqType) {

    TS_REQ_STATUS reqStatus;
    /* make sure service is running ok */
    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        /* make sure service is configured */
        if (IS_TS_CONFIGURED()) {
            switch (reqType) {
                case TS_START_SCAN_SF:
                    reqStatus = sxm_ts_process_start_sf_req();
                    break;
                case TS_START_SCAN_SF_MUSIC_ONLY:
                    reqStatus = sxm_ts_process_start_mo_req();
                    break;
                case TS_STOP_SCAN:
                    reqStatus = sxm_ts_process_stop_req();
                    break;
                case TS_ABORT_SCAN:
                    reqStatus = sxm_ts_process_abort_req();
                    break;
                case TS_SKIP_BACK:
                    reqStatus = sxm_ts_process_skip_back_req();
                    break;
                case TS_SKIP_FORWARD:
                    reqStatus = sxm_ts_process_skip_forward_req();
                    break;
                case TS_SKIP_OPPOSITE_TO_SCAN_DIR:
                    reqStatus = sxm_ts_process_skip_opp_dir_req();
                    break;
                default:
                    reqStatus = TS_REQ_FAIL_NOT_SUPPORTED;
                    break;
            }
        } else {
            reqStatus = TS_REQ_FAIL_SERVICE_NOT_CONFIGURED;
        }
    } else {
        reqStatus = TS_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
    }
    SERVICE_UNLOCK();

    return reqStatus;
}

/*******************************************************************************
 *
 * Function    :  sxm_ts_process_start_sf_req
 *
 * Description :  This function handles starting tune scan for smart favories. It is a non blocking call and
 *             :  callback will be used to notify application if Tune Scan was started successfully.
 *
 * Parameters  :
 *
 * Returns     :  TS_REQ_SUCCESS on success and error code otherwise. When TS_REQ_SUCCESS is returned
 *             :  it means everything is in order to enter tune scan mode.
 *
 * Note        :
 ********************************************************************************/
static TS_REQ_STATUS sxm_ts_process_start_sf_req(void) {
    return TS_SEND_RET(TS_MODE_START_SF);
}


/*******************************************************************************
 *
 * Function    :  sxm_ts_process_start_mo_req
 *
 * Description :  This function handles starting tune scan for music only smart favories. It is a 
 *             :  non blocking call and callback will be used to notify application if Tune Scan was 
 *             :  started successfully.
 *
 * Parameters  :
 *
 * Returns     :  TS_REQ_SUCCESS on success and error code otherwise. When TS_REQ_SUCCESS is returned
 *             :  it means everything is in order to enter tune scan mode.
 *
 * Note        :
 ********************************************************************************/
static TS_REQ_STATUS sxm_ts_process_start_mo_req(void) {
    return TS_SEND_RET(TS_MODE_START_MO);
}

/*******************************************************************************
 *
 * Function    :  sxm_ts_process_stop_req
 *
 * Description :  This function handles stopping tune scan when it is in progress. It is a non blocking
 *             :  call and callback will be used to notify application if Tune Scan was stopped successfully.
 *
 * Parameters  :
 *
 * Returns     :  TS_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static TS_REQ_STATUS sxm_ts_process_stop_req(void) {
    return TS_SEND_RET(TS_MODE_STOP);
}

/*******************************************************************************
 *
 * Function    :  sxm_ts_process_abort_req
 *
 * Description :  This function handles aborting tune scan when it is in progress. It is a non blocking
 *             :  call and callback will be used to notify application if Tune Scan was aborted successfully.
 *
 * Parameters  :
 *
 * Returns     :  TS_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static TS_REQ_STATUS sxm_ts_process_abort_req(void) {
    return TS_SEND_RET(TS_MODE_ABORT);
}

/*******************************************************************************
 *
 * Function    :  sxm_ts_process_skip_forward_req
 *
 * Description :  This function handles skipping forward  when tune scan is in progress. It is a non blocking
 *             :  call and callback will be used to notify application if operation was successful.
 *
 * Parameters  :
 *
 * Returns     :  TS_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static TS_REQ_STATUS sxm_ts_process_skip_forward_req(void) {
    return TS_SEND_RET(TS_MODE_SKIP_FW);
}

/*******************************************************************************
 *
 * Function    :  sxm_ts_process_skip_back_req
 *
 * Description :  This function handles skipping back  when tune scan is in progress. It is a non blocking
 *             :  call and callback will be used to notify application if operation was successful.
 *
 * Parameters  :
 *
 * Returns     :  TS_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static TS_REQ_STATUS sxm_ts_process_skip_back_req(void) {
    return TS_SEND_RET(TS_MODE_SKIP_BK);
}

/*******************************************************************************
 *
 * Function    :  sxm_ts_process_skip_opp_dir_req
 *
 * Description :  This function handles skipping opposite direction when tune scan is in progress. It is a non blocking
 *             :  call and callback will be used to notify application if operation was successful.
 *
 * Parameters  :
 *
 * Returns     :  TS_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static TS_REQ_STATUS sxm_ts_process_skip_opp_dir_req(void) {
    return TS_SEND_RET(TS_MODE_SKIP_OPP_SCAN_DIR);
}

/*******************************************************************************
 *
 * Function    :  sxm_ts_process_service_config_req_int
 *
 * Description :  This function does actual module configuration for tune scan operation done under context
 *                of hla audio thread.
 *
 * Parameters  :  pData =  pointer to configuration data
 *
 * Returns     :
 *
 * Note        :  Upon completion it performs a callback to notify application on request status
 ********************************************************************************/
static void sxm_ts_process_service_config_req_int(const TS_CONFIGURATION * pConfig) {

    UINT8 statusMonitorItem = SXI_MONITOR_SCAN_AVAILABLE_ITEMS;
    ChanSelectCfg chanSelectCfg;

    /* make sure not in a middle of processing previous request */
    if (!IS_TS_CUR_PROCESSING_REQ_STATE()) {

        /* enable Status Monitor for Tune Scan track availability */
        if (sxm_sxi_status_mon(SXI_MONITOR_ENABLED, 1, &statusMonitorItem) == SXM_E_OK) {

            /* get the current channel select configuration */
            sxm_sxi_get_chan_select_cfg(&chanSelectCfg);

            /* configure channel selection command */
            if (sxm_sxi_chan_select_cfg(chanSelectCfg.FeatureControl, chanSelectCfg.PlayPoint,
                pConfig->playSeconds, chanSelectCfg.ChannelScanInclude,
                chanSelectCfg.ChannelScanExclude) == SXM_E_OK) {

                /* apply smart favorite scan attributes to specified SID list */
                if (sxm_sxi_chan_attrib_list(SXI_ATTRIBUTE_APPLY_SMART_FAVORITE_SCAN, pConfig->sidCount,
                        pConfig->sidList) == SXM_E_OK) {

                    /* tune scan configuration was successful */
                    if (!IS_TS_CONFIGURED())
                        CHANGE_SERVICE_STATE(TS_IN_IDLE_MODE);

                    NOTIFY(TS_SERVICE_CONFIG_SUCCESS);
                } else {
                    NOTIFY(TS_SERVICE_CONFIG_FAIL, TS_FAIL_SXI_TIMEOUT);
                }
            } else {
                NOTIFY(TS_SERVICE_CONFIG_FAIL, TS_FAIL_SXI_TIMEOUT);
            }
        } else {
            NOTIFY(TS_SERVICE_CONFIG_FAIL, TS_FAIL_SXI_TIMEOUT);
        }
    } else {
        NOTIFY(TS_SERVICE_CONFIG_FAIL, TS_BUSY_PROCESSING_PREV_REQ);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_ts_process_start_sf_req_int
 *
 * Description :  This function does actual starting of smart favorietes tune scan mode.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :  Successful callback only occurs after indication is received and it is good.
 ********************************************************************************/
static void sxm_ts_process_start_sf_req_int(void) {

    sxm_ts_process_mode_start_req_generic_int(TS_SCAN_STARTING_IN_PROGRESS, SXI_SCAN_SMART_FAVORITE_CONTENT);
}

/*******************************************************************************
 *
 * Function    :  sxm_ts_process_start_mo_req_int
 *
 * Description :  This function does actual starting of music only tune scan mode.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :  Successful callback only occurs after indication is received and it is good.
 ********************************************************************************/
static void sxm_ts_process_start_mo_req_int(void) {

    sxm_ts_process_mode_start_req_generic_int(TS_SCAN_STARTING_IN_PROGRESS, SXI_SCAN_SMART_FAVORITE_MUSIC);
}

/*******************************************************************************
 *
 * Function    :  sxm_ts_process_stop_req_int
 *
 * Description :  This function does actual stopping of tune scan mode when it is active.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :  Successful callback only occurs after indication is received and it is good.
 ********************************************************************************/
static void sxm_ts_process_stop_req_int(void) {

    sxm_ts_process_mode_req_generic_int(TS_STOP_SUCCESS, SXI_SCAN_STOP_CURRENT_TRACK);
}

/*******************************************************************************
 *
 * Function    :  sxm_ts_process_abort_req_int
 *
 * Description :  This function does actual aborting of tune scan mode when it is active.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :  Successful callback only occurs after indication is received and it is good.
 ********************************************************************************/
static void sxm_ts_process_abort_req_int(void) {

    sxm_ts_process_mode_req_generic_int(TS_ABORT_SUCCESS, SXI_SCAN_ABORT_RESUME_PLAYBACK);
}

/*******************************************************************************
 *
 * Function    :  sxm_ts_process_skip_forward_req_int
 *
 * Description :  This function does actual skipping forward tune scan mode when it is active.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :  Successful callback only occurs after indication is received and it is good.
 ********************************************************************************/
static void sxm_ts_process_skip_forward_req_int(void) {

    sxm_ts_process_mode_req_generic_int(TS_SKIP_FORWARD_SUCCESS, SXI_SCAN_SKIP_FORWARD);
}

/*******************************************************************************
 *
 * Function    :  sxm_ts_process_skip_back_req_int
 *
 * Description :  This function does actual skipping back tune scan mode when it is active.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :  Successful callback only occurs after indication is received and it is good.
 ********************************************************************************/
static void sxm_ts_process_skip_back_req_int(void) {

    sxm_ts_process_mode_req_generic_int(TS_SKIP_BACK_SUCCESS, SXI_SCAN_SKIP_BACK);
}

/*******************************************************************************
 *
 * Function    :  sxm_ts_process_skip_opp_dir_req_int
 *
 * Description :  This function does actual skipping opposite direction tune scan mode when it is active.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :  Successful callback only occurs after indication is received and it is good.
 ********************************************************************************/
static void sxm_ts_process_skip_opp_dir_req_int(void) {

    sxm_ts_process_mode_req_generic_int(TS_SKIP_OPP_DIR_SUCCESS, SXI_SCAN_SKIP_ONE_APPOS_OF_CUR_DIRECTION);
}

/*******************************************************************************
 *
 * Function    :  sxm_ts_process_mode_start_req_generic_int
 *
 * Description :  This generic tune scan start function.
 *
 * Parameters  :
 *          1  :  newState = new state for request
 *          2  :  chanSelCmd = sxi command to perform operation
 * Returns     :
 *
 * Note        :  Successful callback only occurs after indication is received and it is good.
 ********************************************************************************/
static void sxm_ts_process_mode_start_req_generic_int(TS_OP_STATE newState, int chanSelCmd) {

    if (IS_TS_CUR_PROCESSING_REQ_STATE()) {
        NOTIFY(TS_OPERATION_REQ_FAIL, TS_BUSY_PROCESSING_PREV_REQ);
        return;
    }

    if (sxm_sxi_tune(chanSelCmd, 0, 0, (int)service.overrides, SXI_I2S_PATH_ENABLED) != SXM_E_OK) {

        /* problem performing selection (assume sxi msg did not make it) */
        NOTIFY(TS_OPERATION_REQ_FAIL, TS_FAIL_SXI_TIMEOUT);
        return;
    }

    /* request ok update state */
    CHANGE_SERVICE_STATE(newState);
    return;
}

/*******************************************************************************
 * 
 * Function    :  sxm_ts_process_mode_req_generic_int
 *
 * Description :  This generic tune scan navigation function.
 *
 * Parameters  :
 *          1  :  successDetail = success notification detail value
 *          2  :  chanSelCmd = sxi command to perform operation
 * Returns     :
 *
 * Note        :  Successful callback occurs after command response is received.
 ********************************************************************************/
static void sxm_ts_process_mode_req_generic_int(TS_CALLBACK_DETAIL successDetail, int chanSelCmd) {

    if (IS_TS_CUR_PROCESSING_REQ_STATE()) {
        NOTIFY(TS_OPERATION_REQ_FAIL, TS_BUSY_PROCESSING_PREV_REQ);
        return;
    }

    if (!IS_TS_IN_SCAN_STATE()) {
        NOTIFY(TS_OPERATION_REQ_FAIL, TS_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
        return;
    }

    if (sxm_sxi_tune(chanSelCmd, 0, 0, (int)service.overrides, SXI_I2S_PATH_ENABLED) != SXM_E_OK) {

        /* problem performing selection (assume sxi msg did not make it) */
        NOTIFY(TS_OPERATION_REQ_FAIL, TS_FAIL_SXI_TIMEOUT);
        return;
    }

    /* req went out ok
       module is always right !!!
       since it has accepted the request, it will process it as appropriate
       report success */
    NOTIFY(TS_OPERATION_REQ_SUCCESS, successDetail);
}

/*******************************************************************************
 *
 * Function    :  sxm_ts_go_idle
 *
 * Description :  Moves the service to IDLE state with informing the application.
 *
 * Parameters  :  None
 *
 * Returns     :  None
 *
 * Note        :
 ********************************************************************************/
static void sxm_ts_go_idle(void)
{
    DATA_LOCK();
    service.sid = 0;
    service.pid = 0;
    DATA_UNLOCK();
    CHANGE_SERVICE_STATE(TS_IN_IDLE_MODE);
    NOTIFY(TS_ABORTED_BY_MODULE);
    sxm_audio_mode_tracker_drop_active_mode(AUDIO_MODE_TS_ACTIVE);
}

/*******************************************************************************
 *
 * Function    :  sxm_ts_force_idle
 *
 * Description :  Forces the service to move from SCANNING to IDLE state.
 *
 * Parameters  :  None
 *
 * Returns     :  None
 *
 * Note        :
 ********************************************************************************/
void sxm_ts_force_idle(void)
{
    if (IS_TS_IN_SCAN_STATE()) {
        sxm_ts_go_idle();
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_ts_process_channel_select_ind
 *
 * Description :  This function processing of channel select indication sxi message.
 *
 * Parameters  :
 *          1  :  ind = pointer to parsed indication
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
void sxm_ts_process_channel_select_ind(const AudioTune * ind) {

    TS_OP_STATE prev;

    switch (service.state) {
        case TS_SERVICE_NOT_CONFIGURED:
        case TS_IN_IDLE_MODE:
            /* ignore maybe doing other types of scan */
            break;
        case TS_SCAN_STARTING_IN_PROGRESS:
            switch (ind->code) {
                case IC_SCAN_NOMINAL:
                    /* shut down CS since TS becomes active */
                    sxm_cs_force_idle();
                    DATA_LOCK();
                    service.sid = ind->sid;
                    service.pid = ind->p.pid;
                    DATA_UNLOCK();
                    /* tune scan started successfully */
                    CHANGE_SERVICE_STATE(TS_SCAN_IN_PROGRESS);
                    NOTIFY(TS_OPERATION_REQ_SUCCESS, TS_START_SUCCESS, ind->sid);
                    sxm_audio_mode_tracker_set_active_mode(AUDIO_MODE_TS_ACTIVE);
                    break;
                case IC_NO_TRACKS:
                case IC_NO_CHAN:
                    /* Going to previous state because the request could be sent from another Tune Scan */
                    prev = service.prevState;
                    CHANGE_SERVICE_STATE(prev);
                    NOTIFY(TS_OPERATION_REQ_FAIL, TS_START_FAIL);
                    break;
                default:
                    /* ignore this indication because it shouldn't be a result of scan start,
                       but it can be a delayed/repeated indication generated as a result of
                       previous commands */
                    break;
            }
            break;
        case TS_SCAN_IN_PROGRESS:
            switch (ind->code) {
                case IC_NO_TRACKS:
                case IC_SCAN_ABORTED:
                case IC_NOMINAL:
                case IC_TUNEMIX_NOMINAL:
                case IC_BULLETIN_NOMINAL:
                case IC_FLASH_EVENT_NOMINAL:
                    sxm_ts_go_idle();
                    break;
                case IC_SCAN_NOMINAL:
                    DATA_LOCK();
                    service.sid = ind->sid;
                    service.pid = ind->p.pid;
                    DATA_UNLOCK();
                    break;
                default:
                    break;
            }
            break;
        default:
            break;
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_ts_process_status_ind
 *
 * Description :  This function processing of status indication sxi message.
 *
 * Parameters  :
 *          1  :  ind = pointer to parsed indication
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
void sxm_ts_process_scan_items_ind(const SXMScanItems * ind) {

    /* inform application that new track count for tune scan is available */
    NOTIFY(TS_TRACK_COUNT_AVAILABLE, ind->unplaytrack);
}
 
/*******************************************************************************
 *
 * Function    :  sxm_ts_process_ir_playback_metadata_ind
 *
 * Description :  This function processing of ir playback metadata indication sxi message.
 *
 * Parameters  :
 *          1  :  ind = pointer to parsed indication
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
void sxm_ts_process_ir_playback_metadata_ind(const IRPlaybackMetadataInd * ind) {

    /* must be in tune scan to check this message */
    if ((ind->code == IC_NOMINAL) && IS_TS_CONFIGURED_AND_NOT_IDLE()) {
        DATA_LOCK();
        service.sid = ind->sid;
        service.pid = ind->p.pid;
        DATA_UNLOCK();
        NOTIFY(TS_TRACK_METADATA_AVAILABLE, TS_DETAIL_NONE, ind->sid);
    }
}


/*******************************************************************************//**
 *
 * \brief Enables/disables application level callbacks
 * 
 * The routine provides ability to turn on/off application level callbacks. The
 * service will continue to run even if application callbacks are disabled. This
 * is used to save CPU cycles where application may be in mode where callbacks for
 * a particular service are not needed. Internally to the service it will eliminate
 * additional context switches associated with performing callback.
 *
 * \param[in] enable  TRUE list change callbacks are enabled and FALSE otherwise
 *
 ********************************************************************************/
void sxm_ts_application_callback_enable(BOOL enable) {

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        service.appCallbackEnabled = enable;
    }
    SERVICE_UNLOCK();
}

/*******************************************************************************//**
 *
 * \brief Extracts currently playing tune scan track metadata info
 *
 * \param[out] pMetaInfo  pointer to metadata information structure which will
 *                        get populated
 * 
 * \retval SXM_E_OK     metadata info provided
 * \retval SXM_E_STATE  service not running OK
 * \retval SXM_E_NOENT  data not available
 * \retval SXM_E_FAULT  bad function parameter
 *
 ********************************************************************************/
int sxm_ts_extract_cur_track_meta_info(TS_CUR_TRACK_META_INFO_STRUCT * pMetaInfo) {

    int rc = SXM_E_OK;
    VALID_BIT_POSITION_STRUCT validBitInfo;

    /* make sure valid pointer */
    if (pMetaInfo != NULL) {

        /* make sure service is running */
        SERVICE_LOCK_SHARED();
        if (IS_SERVICE_RUNNING_OK() && IS_TS_MODE_CURRENTLY_ON()) {

            ushort sid;
            uint pid;

            DATA_LOCK();
            sid = service.sid;
            pid = service.pid;
            DATA_UNLOCK();

            rc = HLA_AUDIO_IMPL(extract_ts_cur_play_info, sid, pid, pMetaInfo);
            if (rc == SXM_E_OK) {

                validBitInfo.pixBit = TS_PIX;
                validBitInfo.logoBit = TS_LOGO;
                validBitInfo.backgroundBit = TS_BACKGROUND;
                validBitInfo.programBit = TS_PROGRAM;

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
 * \brief Sets overrides for tune scan
 * 
 * The routine sets up overrides for a tune scan.
 *
 * \param[in] fta  free to air channel override value
 * \param[in] skp  skipped channel override value
 * \param[in] lck  locked channel override value
 * \param[in] mat  mature channel override value
 * \param[in] uns  unsubscribed channel override value
 * 
 * \retval TS_REQ_SUCCESS
 * configuration request was good
 * \retval TS_REQ_FAIL_SERVICE_NOT_RUNNING_OK
 * service is not running correctly
 *
 ********************************************************************************/
SXESDK_API TS_REQ_STATUS sxm_ts_set_overrides(BOOL fta, BOOL skp, BOOL lck, BOOL mat, BOOL uns) {

    TS_REQ_STATUS rc = TS_REQ_SUCCESS;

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
        rc = TS_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Gets overrides for tune scan
 * 
 * The routine retrieves overrides for tune scan. 
 *
 * \param[out] pFta  pointer to free to air channel override value
 * \param[out] pSkp  pointer to skipped channel override value
 * \param[out] pLck  pointer to locked channel override value
 * \param[out] pMat  pointer to mature channel override value
 * \param[out] pUns  pointer to unsubscribed channel override value
 * 
 * \retval TS_REQ_SUCCESS
 * configuration request was good
 * \retval TS_REQ_FAIL_SERVICE_NOT_RUNNING_OK
 * service is not running correctly
 * \retval TS_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM
 * parameter out of range
 *
 ********************************************************************************/
SXESDK_API TS_REQ_STATUS sxm_ts_get_overrides(BOOL *pFta, BOOL *pSkp, BOOL *pLck, BOOL *pMat, BOOL *pUns) {
    TS_REQ_STATUS rc = TS_REQ_SUCCESS;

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
            rc = TS_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM;
        }
    } else {
        rc = TS_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
    }
    SERVICE_UNLOCK();

    return rc;
}
/*******************************************************************************
 *
 * Function    :  sxm_ts_req_app_callback
 *
 * Description :  This function informs application that some TS change took place.
 *
 * Parameters  :
 *          1  :  changeType = type of operation change in Tune Scan service
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_ts_req_app_callback(uint status) {

    /* if callbacks enabled pass on to callback service */
    if (service.appCallbackEnabled) {
        sxm_callback_req(service.appCallback, SXM_AUDIO_CALLBACK_TUNE_SCAN, status);
    }
}

/*******************************************************************************
*
* Function    :  sxm_ts_send_message
*
* Description :  Sends a service-specific message
*
* Parameters  :  msgType       - message type
*                msgData       - pointer to message data
*                msgSize       - message data size in bytes
*
* Returns     :  Returns TRUE if successful and FALSE otherwise
********************************************************************************/
static BOOL sxm_ts_send_message(TS_MSG_TYPE msgType, const void *msgData, uint msgSize)
{
    return sxm_hla_audio_send_any_message(HLA_TS_SPECIFIC, msgType, msgData, msgSize, FALSE);
}

#endif /* !SXM_USE_GEN8 */

