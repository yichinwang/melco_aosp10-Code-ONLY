/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
*
*$Workfile:      sxm_audio8_advisory.c $
*$Author(s):     Eugene Lopatukhin$
*$Creation Date: 9/21/2017 $
*
*DESCRIPTION
*
*   Implementation file for current audio advisory module. This module is used to track 
*   and report display advisories simulating legacy module behavior.  In Gen8 implementation
*   advisories are handled by SXe compared to legacy implementation where this function was performed
*   by the module.
*******************************************************************************/
#include <sxm_build.h>

#if (SXM_USE_GEN8)
#include "sxm_sxi8.h"
#include "sxm_wbmd.h"
#include "sxm_audio8_advisory_incl.h"
#include <util/sxm_audio_util_internal.h>
#include "sxm_hla_audio8_incl.h"
#include "sxm_audio8_internal.h"
#include "sxi8/sxm_sxi8_internal.h"
#include "sxm_audio8_mode_tracker_defs.h"
#include "sxm_audio8_mode_tracker_incl.h"
#include <sportsflash8/sxm_sf8_incl.h>
#include <cuds8/sxm_cuds8_internal.h>


/* for now mapping is one to one so recast for now. If change will add remapping function */
#define GET_STATE_FROM_ADVISORY_TYPE(_t) ((AUDIO_ADVISORY_STATE)(_t))

/* Types of supported advisories. (Important!: cant change order of these enumerations) Arranged in priority and map one to one in internal state machine states. */
typedef enum {
    NOMINAL_TYPE = 0,
    SUB_UPDATE_TYPE,
    CHANNEL_UNAVAIL_FROM_CHAN_SELECT_TYPE,
    CHANNEL_UNSUB_FROM_CHAN_SELECT_TYPE,
    CHANNEL_MATURE_TYPE,
    CHANNEL_LOCKED_TYPE,
    L2_RECONFIG_TYPE,
    CHECK_ANTENNA_TYPE,
    NO_SIGNAL_TYPE,
    CHANNEL_UNAVAIL_CUR_CHANNEL_TYPE,
    CHANNEL_UNSUB_CUR_CHANNEL_TYPE,
    MAX_ADVISORY_TYPE_COUNT,
} DISPLAY_ADVISORY_TYPE;

/* Internal state machine states for audio advisories handling. In current design maps one to one to advisory type. Do not change order */
typedef enum {
    NOMINAL_STATE = 0,
    SUB_UPDATE_STATE,
    CHANNEL_UNAVAIL_FROM_CHAN_SELECT_STATE,
    CHANNEL_UNSUB_FROM_CHAN_SELECT_STATE,
    CHANNEL_MATURE_STATE,
    CHANNEL_LOCKED_STATE,
    L2_RECONFIG_STATE,
    CHECK_ANTENNA_STATE,
    NO_SIGNAL_STATE,
    CHANNEL_UNAVAIL_CUR_CHANNEL_STATE,
    CHANNEL_UNSUB_CUR_CHANNEL_STATE,
    MAX_ADVISORY_STATE_COUNT,
    UNKNOWN_ADVISORY_STATE
} AUDIO_ADVISORY_STATE;

/* signal status */
 typedef enum {
    UNKNOWN_SIGNAL_STATUS = 0,
    NO_SIGNAL_STATUS,
    OK_SIGNAL_STATUS
 } CUR_SIGNAL_STATUS;

 /* antenna status */
 typedef enum {
     UNKNOWN_ANTENNA_STATUS = 0,
     CHECK_ANTENNA_STATUS,
     OK_ANTENNA_STATUS
 } CUR_ANTENNA_STATUS;

 /* channel status */      
 typedef enum {
     UNKNOWN_CH_STATUS = 0,
     CH_UNAVAIL_STATUS,
     OK_CH_STATUS
 } CUR_CH_STATUS;

 /* l2 reconfig status */
 typedef enum {
     UNKNOWN_L2_RECONFIG_STATUS = 0,
     L2_RECONFIG_TRUE,
     L2_RECONFIG_FALSE
 } CUR_L2_RECONFIG_STATUS;

/* Audio advisory service structure */
typedef struct {
    /* operational state of audio advisory service */
    AUDIO_ADVISORY_STATE state;

    /* currently active audio advisories (in priority order high to low) */
    BOOL curActiveAdvisoryTable[MAX_ADVISORY_TYPE_COUNT];

    /* keep track of current signal status */
    CUR_SIGNAL_STATUS curSignalStatus;

    /* keep track of current antenna status */
    CUR_ANTENNA_STATUS curAntennaStatus;

    /* keep track of current channel status */
    CUR_CH_STATUS curChStatus;

    /* keep track of current l2 reconfig status */
    CUR_L2_RECONFIG_STATUS curL2RecofnigStatus;

    /* flag that keeps track if service is up and running */
    BOOL upAndRunning;
 
} AUDIO_ADVISORY_SERVICE_STRUCT;

/* private data */
static AUDIO_ADVISORY_SERVICE_STRUCT service;

/* private helper methods */
static BOOL sxm_audio_advisory_send_message(DISPLAY_ADVISORY_TYPE msgType, const void *msgData, uint msgSize);
static void sxm_audio_advisory_process_nominal(const UINT16 *pSid);
static void sxm_audio_advisory_process_sub_update(void);
static void sxm_audio_advisory_process_chan_unavail_from_chan_sel(const UINT16 *pSid);
static void sxm_audio_advisory_process_chan_unsub(const UINT16 *pSid);
static void sxm_audio_advisory_process_chan_mature(const UINT16 *pSid);
static void sxm_audio_advisory_process_chan_locked(const UINT16 *pSid);
static void sxm_audio_advisory_process_check_antenna(void);
static void sxm_audio_advisory_process_good_antenna(void);
static void sxm_audio_advisory_process_no_signal(void);
static void sxm_audio_advisory_process_good_signal(void);
static void sxm_audio_advisory_process_unavail_cur_channel(void);
static void sxm_audio_advisory_process_unsub_cur_channel(void);
static void sxm_audio_advisory_process_channel_table_update(void);
static void sxm_audio_advisory_process_live_mode_entered(void);
static void sxm_audio_advisory_process_l2_config_playback_blocked(void);
static void sxm_audio_advisory_process_l2_config_playback_good(void);
static BOOL sxm_audio_get_active_advisory(DISPLAY_ADVISORY_TYPE *pAdvisory);
static BOOL sxm_audio_advisory_process_pending(void);
static void sxm_audio_advisory_build(SXMDisplay *pDisiplay, DISPLAY_ADVISORY_TYPE type, UINT16 sid);
static void sxm_audio_advisory_build_with_chan_info(SXMDisplay *pDisiplay, byte indCode, UINT16 sid);
static void sxm_audio_advisory_build_no_chan_info(SXMDisplay *pDisiplay, byte indCode);
static void sxm_audio_do_advisory_processing(const UINT16 *pSid, DISPLAY_ADVISORY_TYPE advisoryType);
static void sxm_audio_advisory_process_good(DISPLAY_ADVISORY_TYPE advisoryType);

/*******************************************************************************
*
* Function    :  sxm_audio_advisory_service_start
*
* Description :  This function starts audio advisory module.
*
* Parameters  :
*
* Returns     :  SXM_E_OK on successful start and error code otherwise.
*             :
*
* Note        :  A part of HLA initialization procedure
*             :  Executed under exclusive lock. Must be free of other HLA locks.
********************************************************************************/
int sxm_audio_advisory_start(void) {
    service.state = UNKNOWN_ADVISORY_STATE;

    /* no active advisories */
    memset(service.curActiveAdvisoryTable, FALSE, sizeof(service.curActiveAdvisoryTable));

    /* initially unknown */
    service.curSignalStatus = UNKNOWN_SIGNAL_STATUS;
    service.curAntennaStatus = UNKNOWN_ANTENNA_STATUS;
    service.curChStatus = UNKNOWN_CH_STATUS;
    service.curL2RecofnigStatus = UNKNOWN_L2_RECONFIG_STATUS;

    /* Advisory service is up and operational */
    service.upAndRunning = TRUE;

    return SXM_E_OK;
}

/*******************************************************************************
*
* Function    :  sxm_audio_advisory_stop
*
* Description :  This function stops audio advisory module.
*
* Parameters  :
*
* Returns     :
*
* Note        :  A part of HLA termination procedure
*             :  Executed under exclusive lock. Must be free of other HLA locks.
********************************************************************************/
void sxm_audio_advisory_stop(void) {
    /* Advisory service is stopped */
    service.upAndRunning = FALSE;
}

/*******************************************************************************
*
* Function    :  sxm_audio_advisory_process
*
* Description :  Audio advisory service processing done here.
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
*                needed here and in the callers.
********************************************************************************/
void sxm_audio_advisory_process(uint msgType, const void * msgData, uint msgSize) {

    /* only handle messages if service is up and running */
    if (service.upAndRunning) {
        switch (msgType) {
            case NOMINAL_MSG:
                if (NULL != msgData && sizeof(UINT16) == msgSize) {
                    sxm_audio_advisory_process_nominal((const UINT16 *)msgData);
                }
                break;
            case SUB_UPDATE_MSG:
                sxm_audio_advisory_process_sub_update();
                break;
            case CHANNEL_UNAVAIL_FROM_CHAN_SELECT_MSG:
                if (NULL != msgData && sizeof(UINT16) == msgSize) {
                    sxm_audio_advisory_process_chan_unavail_from_chan_sel((const UINT16 *)msgData);
                }
                break;
            case CHANNEL_UNSUB_FROM_CHAN_SELECT_MSG:
                if (NULL != msgData && sizeof(UINT16) == msgSize) {
                    sxm_audio_advisory_process_chan_unsub((const UINT16 *)msgData);
                }
                break;
            case CHANNEL_MATURE_MSG:
                if (NULL != msgData && sizeof(UINT16) == msgSize) {
                    sxm_audio_advisory_process_chan_mature((const UINT16 *)msgData);
                }
                break;
            case CHANNEL_LOCKED_MSG:
                if (NULL != msgData && sizeof(UINT16) == msgSize) {
                    sxm_audio_advisory_process_chan_locked((const UINT16 *)msgData);
                }
                break;
            case CHECK_ANTENNA_MSG:
                sxm_audio_advisory_process_check_antenna();
                break;
            case OK_ANTENNA_MSG:
                sxm_audio_advisory_process_good_antenna();
                break;
            case NO_SIGNAL_MSG:
                sxm_audio_advisory_process_no_signal();
                break;
            case OK_SIGNAL_MSG:
                sxm_audio_advisory_process_good_signal();
                break;
            case CHANNEL_UNAVAIL_CUR_CHANNEL_MSG:
                sxm_audio_advisory_process_unavail_cur_channel();
                break;
            case CHANNEL_UNSUB_CUR_CHANNEL_MSG:
                sxm_audio_advisory_process_unsub_cur_channel();
                break;
           case CHANNEL_TABLE_UPDATE_MSG:
           case CHANNEL_TABLE_UPDATE_PARTIAL_MSG:
               sxm_audio_advisory_process_channel_table_update();
               break;
            case LIVE_MODE_ENTERED_MSG:
                sxm_audio_advisory_process_live_mode_entered();
                break;
            case L2_RECONFIG_STATUS_PLAYBACK_BLOCKED:
                sxm_audio_advisory_process_l2_config_playback_blocked();
                break;
            case L2_RECONFIG_STATUS_PLAYBACK_GOOD:
                sxm_audio_advisory_process_l2_config_playback_good();
                break;
            default:
                break;
        }
    }
}

/*******************************************************************************
*
* Function    :  sxm_audio_advisory_process_nominal
*
* Description :  Handle channel selection processing
*
* Parameters  :  msgType       - message type
*                msgData       - pointer to message data
*                msgSize       - message data size in bytes
*
* Returns     :  Returns TRUE if successful and FALSE otherwise.
*                Assumes the service is running.
********************************************************************************/
static void sxm_audio_advisory_process_nominal(const UINT16 *pSid) {
    SXMDisplay display;

    /* ignore if no active advisories active */
    if (service.state != NOMINAL_STATE) {

        /* synthesize display object with new message data */
        sxm_audio_advisory_build(&display, NOMINAL_TYPE, *pSid);

        /* clear out advisory flags which may be set active due to failed channel selection */
        service.curActiveAdvisoryTable[CHANNEL_UNAVAIL_FROM_CHAN_SELECT_TYPE] = FALSE;
        service.curActiveAdvisoryTable[CHANNEL_UNSUB_FROM_CHAN_SELECT_TYPE] = FALSE;
        service.curActiveAdvisoryTable[CHANNEL_MATURE_TYPE] = FALSE;
        service.curActiveAdvisoryTable[CHANNEL_LOCKED_TYPE] = FALSE;
        service.curActiveAdvisoryTable[CHANNEL_UNAVAIL_CUR_CHANNEL_TYPE] = FALSE;
        service.curActiveAdvisoryTable[CHANNEL_UNSUB_CUR_CHANNEL_TYPE] = FALSE;
        service.curActiveAdvisoryTable[SUB_UPDATE_TYPE] = FALSE;
 

        /* channel is good */
        service.curChStatus = OK_CH_STATUS;

        /* update legacy with new display object */
        sxm_sxi_update_display_from(&display);

        /* fire off callback to force legacy processing flow */
        sxm_audio_notify_display_advisory();

        /* update state */
        service.state = GET_STATE_FROM_ADVISORY_TYPE(NOMINAL_TYPE);

        /* process possible pending advisory */
        sxm_audio_advisory_process_pending();
    }
}

/*******************************************************************************
*
* Function    :  sxm_audio_advisory_process_pending
*
* Description :  Generic routine to handle pending advisory processing
*
* Parameters  :
*
* Returns     :  TRUE if another advisory fired and FALSE otherwise
********************************************************************************/
static BOOL sxm_audio_advisory_process_pending(void) {
    BOOL rc = FALSE;
    SXMDisplay display;
    DISPLAY_ADVISORY_TYPE nextActiveAdvisory;

    /* Determine if another lower priority advisory becomes active due to previously being eclipsed by higher priority advisory. */
    if (sxm_audio_get_active_advisory(&nextActiveAdvisory)) {

        if (GET_STATE_FROM_ADVISORY_TYPE(nextActiveAdvisory) != service.state) {

            /* have another advisory pending */
            sxm_audio_advisory_build(&display, nextActiveAdvisory, 0);

            /* update legacy with new display object */
            sxm_sxi_update_display_from(&display);

            /* fire off callback to force legacy processing flow */
            sxm_audio_notify_display_advisory();

            /* set new state based on new active advisory */
            service.state = GET_STATE_FROM_ADVISORY_TYPE(nextActiveAdvisory);

        }           
        
        rc = TRUE;
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  sxm_audio_advisory_process_sub_update
*
* Description :  Handle subscription update processing
*
* Parameters  :
*
* Returns     :
********************************************************************************/
static void sxm_audio_advisory_process_sub_update(void) {
    sxm_audio_do_advisory_processing(0, SUB_UPDATE_TYPE);
}

/*******************************************************************************
*
* Function    :  sxm_audio_advisory_process_chan_unavail_from_chan_sel
*
* Description :  Handle unsuccessful channel selection of unavailable channel processing
*
* Parameters  :
*
* Returns     :
********************************************************************************/
static void sxm_audio_advisory_process_chan_unavail_from_chan_sel(const UINT16 *pSid) {
    sxm_audio_do_advisory_processing(pSid, CHANNEL_UNAVAIL_FROM_CHAN_SELECT_TYPE);
}

/*******************************************************************************
*
* Function    :  sxm_audio_advisory_process_chan_unsub
*
* Description :  Handle unsuccessful channel selection of unsubscribed channel processing
*
* Parameters  :
*
* Returns     :
********************************************************************************/
static void sxm_audio_advisory_process_chan_unsub(const UINT16 *pSid) {
    sxm_audio_do_advisory_processing(pSid, CHANNEL_UNSUB_FROM_CHAN_SELECT_TYPE);
}

/*******************************************************************************
*
* Function    :  sxm_audio_advisory_process_chan_mature
*
* Description :  Handle unsuccessful channel selection of mature channel processing
*
* Parameters  :
*
* Returns     :
********************************************************************************/
static void sxm_audio_advisory_process_chan_mature(const UINT16 *pSid) {
    sxm_audio_do_advisory_processing(pSid, CHANNEL_MATURE_TYPE);
}

/*******************************************************************************
*
* Function    :  sxm_audio_advisory_process_chan_locked
*
* Description :  Handle unsuccessful channel selection of locked channel processing
*
* Parameters  :
*
* Returns     :
********************************************************************************/
static void sxm_audio_advisory_process_chan_locked(const UINT16 *pSid) {
    sxm_audio_do_advisory_processing(pSid, CHANNEL_LOCKED_TYPE);
}

/*******************************************************************************
*
* Function    :  sxm_audio_advisory_process_check_antenna
*
* Description :  Handle check antenna processing
*
* Parameters  :
*
* Returns     :
********************************************************************************/
static void sxm_audio_advisory_process_check_antenna(void) {

    /* store current signal status */
    service.curAntennaStatus = CHECK_ANTENNA_STATUS;

    /* handle only in live mode */
    if (sxm_audio_mode_tracker_is_active_mode(AUDIO_MODE_LIVE_AUDIO_ACTIVE) || 
        sxm_audio_mode_tracker_is_active_mode(AUDIO_MODE_INDETERMINATE)) {
        sxm_audio_do_advisory_processing(0, CHECK_ANTENNA_TYPE);
    }
}

/*******************************************************************************
*
* Function    :  sxm_audio_advisory_process_good_antenna
*
* Description :  Handle good antenna processing
*
* Parameters  :
*
* Returns     :
********************************************************************************/
static void sxm_audio_advisory_process_good_antenna(void) {

    /* store current signal status */
    service.curAntennaStatus = OK_ANTENNA_STATUS;

    /* handle only in live mode */
    if (sxm_audio_mode_tracker_is_active_mode(AUDIO_MODE_LIVE_AUDIO_ACTIVE) ||
        sxm_audio_mode_tracker_is_active_mode(AUDIO_MODE_INDETERMINATE)) {
        sxm_audio_advisory_process_good(CHECK_ANTENNA_TYPE);
    }
}

/*******************************************************************************
*
* Function    :  sxm_audio_advisory_process_no_signal
*
* Description :  Handle no signal condition processing
*
* Parameters  :
*
* Returns     :
********************************************************************************/
static void sxm_audio_advisory_process_no_signal(void) {
    /* store current signal status */
    service.curSignalStatus = NO_SIGNAL_STATUS;
    
    /* handle only in live mode */
    if (sxm_audio_mode_tracker_is_active_mode(AUDIO_MODE_LIVE_AUDIO_ACTIVE) ||
        sxm_audio_mode_tracker_is_active_mode(AUDIO_MODE_INDETERMINATE)) {
        sxm_audio_do_advisory_processing(0, NO_SIGNAL_TYPE);
    }
    /* notify CUDS service as it may need to stop a reset timer in no signal condition */
    sxm_cuds_send_message(NULL, 0, CUDS_MSG_NO_SIGNAL);
}

/*******************************************************************************
*
* Function    :  sxm_audio_advisory_process_good_signal
*
* Description :  Handle good signal condition processing
*
* Parameters  :
*
* Returns     :
********************************************************************************/
static void sxm_audio_advisory_process_good_signal(void) {
    
    /* store current signal status */
    service.curSignalStatus = OK_SIGNAL_STATUS;

    /* handle only in live mode */
    if (sxm_audio_mode_tracker_is_active_mode(AUDIO_MODE_LIVE_AUDIO_ACTIVE) ||
        sxm_audio_mode_tracker_is_active_mode(AUDIO_MODE_INDETERMINATE)) {
        sxm_audio_advisory_process_good(NO_SIGNAL_TYPE);
    }
    /* notify CUDS service as it may need to restart a reset timer in good signal condition */
    sxm_cuds_send_message(NULL, 0, CUDS_MSG_GOOD_SIGNAL);
}

/*******************************************************************************
*
* Function    :  sxm_audio_advisory_process_unavail_cur_channel
*
* Description :  Handle currently listened to channel becoming unavailable processing
*
* Parameters  :
*
* Returns     :
********************************************************************************/
static void sxm_audio_advisory_process_unavail_cur_channel(void) {
    /* handle only in live mode */
    if (sxm_audio_mode_tracker_is_active_mode(AUDIO_MODE_LIVE_AUDIO_ACTIVE)) {
        sxm_audio_do_advisory_processing(0, CHANNEL_UNAVAIL_CUR_CHANNEL_TYPE);
    }  else {
        service.curChStatus = CH_UNAVAIL_STATUS;
    }
}

/*******************************************************************************
*
* Function    :  sxm_audio_advisory_process_unsub_cur_channel
*
* Description :  Handle currently listened to channel becoming unsubscribed processing
*
* Parameters  :
*
* Returns     :
********************************************************************************/
static void sxm_audio_advisory_process_unsub_cur_channel(void) {
    sxm_audio_do_advisory_processing(0, CHANNEL_UNSUB_CUR_CHANNEL_TYPE);
}

/*******************************************************************************
*
* Function    :  sxm_audio_advisory_process_channel_table_update
*
* Description :  Handle channel table update
*
* Parameters  :
*
* Returns     :
********************************************************************************/
static void sxm_audio_advisory_process_channel_table_update(void) { 
    UINT16 sid;
    UINT16 ch;

    /* get last currently tuned sid */
    if (sxm_audio_extract_sid(&sid) == SXM_E_OK) {
        /* is sid in channel table ? */
        if (sxm_wbmd_ch_entry_extract_channel_value(sid, &ch) == SXM_E_NOENT) {
            sxm_audio_advisory_notify(CHANNEL_UNAVAIL_CUR_CHANNEL_MSG, 0);
        }
    }
}

/*******************************************************************************
*
* Function    :  sxm_audio_advisory_process_live_mode_entered
*
* Description :  Handle live mode entry. These advisories are ignored in IR mode.
*
* Parameters  :
*
* Returns     :
********************************************************************************/
static void sxm_audio_advisory_process_live_mode_entered(void) {

     /* additional check just to be safe */
    if (sxm_audio_mode_tracker_is_active_mode(AUDIO_MODE_LIVE_AUDIO_ACTIVE)) {

        /* These checks must be in order of priority to avoid redundant advisories. Do not move. */
        if (service.curAntennaStatus == CHECK_ANTENNA_STATUS) {
            sxm_audio_do_advisory_processing(0, CHECK_ANTENNA_TYPE);
        }

        if (service.curSignalStatus == NO_SIGNAL_STATUS) {
            sxm_audio_do_advisory_processing(0, NO_SIGNAL_TYPE);
        }

        if (service.curChStatus == CH_UNAVAIL_STATUS) {
            sxm_audio_advisory_process_unavail_cur_channel();
        }
    }
}

/*******************************************************************************
*
* Function    :  sxm_audio_advisory_process_l2_reconfig_playback_effected
*
* Description :  Handle L2_reconfig playback effected
*
* Parameters  :
*
* Returns     :
********************************************************************************/
static void sxm_audio_advisory_process_l2_config_playback_blocked(void) {
    sxm_audio_do_advisory_processing(0, L2_RECONFIG_TYPE);
}

/*******************************************************************************
*
* Function    :  sxm_audio_advisory_process_l2_reconfig_playback_not_effected
*
* Description :  Handle L2_reconfig playback not effected
*
* Parameters  :
*
* Returns     :
********************************************************************************/
static void sxm_audio_advisory_process_l2_config_playback_good(void) {
    sxm_audio_advisory_process_good(L2_RECONFIG_TYPE);
}


/*******************************************************************************
*
* Function    :  sxm_audio_advisory_process_good
*
* Description :  Generic routine for good antenna and good signal processing
*
* Parameters  :
*
* Returns     :
********************************************************************************/
static void sxm_audio_advisory_process_good(DISPLAY_ADVISORY_TYPE advisoryType) {
    SXMDisplay display;
    UINT16 sid = 0;

    if (advisoryType == CHECK_ANTENNA_TYPE || advisoryType == NO_SIGNAL_TYPE || advisoryType == L2_RECONFIG_TYPE) {

        if (service.curActiveAdvisoryTable[advisoryType]) {

            /* clear advisory */
            service.curActiveAdvisoryTable[advisoryType] = FALSE;

            /* if nothing pending fire off nominal */
            if (!sxm_audio_advisory_process_pending()) {

                /* get last tuned sid*/
                sxm_audio_extract_sid(&sid);

                /* build advisory display object */
                sxm_audio_advisory_build(&display, NOMINAL_TYPE, (UINT16)sid);

                /* update legacy with new display object */
                sxm_sxi_update_display_from(&display);

                /* fire off callback to force legacy processing flow */
                sxm_audio_notify_display_advisory();

                /* set new state based on no new active advisory */
                service.state = GET_STATE_FROM_ADVISORY_TYPE(NOMINAL_TYPE);
            }
        }
    }
}

/*******************************************************************************
*
* Function    :  sxm_audio_do_advisory_processing
*
* Description :  Generic processing routine for different advisory conditions.
*
* Parameters  :
*
* Returns     :
********************************************************************************/
static void sxm_audio_do_advisory_processing(const UINT16 *pSid, DISPLAY_ADVISORY_TYPE advisoryType) {

    DISPLAY_ADVISORY_TYPE activeAdvisory;
    BOOL higherPriOrCurrAdvisoryActive = FALSE;
    SXMDisplay display;
    UINT16 sid = 0;

    /* if channel selection was perfomed always clear out SUB_UPDATE_TYPE advisory */
    /* since it has been acknowledged by chan selection attempt */
    if ((advisoryType == CHANNEL_UNAVAIL_FROM_CHAN_SELECT_TYPE) ||
        (advisoryType == CHANNEL_UNSUB_FROM_CHAN_SELECT_TYPE)   ||
        (advisoryType == CHANNEL_MATURE_TYPE) ||
        (advisoryType == CHANNEL_LOCKED_TYPE)) {

        service.curActiveAdvisoryTable[SUB_UPDATE_TYPE] = FALSE;
    }

    /* is there higher priority advisory currently active */
    if (sxm_audio_get_active_advisory(&activeAdvisory)) {
        if (activeAdvisory <= advisoryType) {
            higherPriOrCurrAdvisoryActive = TRUE;
        }
    }

    /* mark new incoming advisory */
    service.curActiveAdvisoryTable[advisoryType] = TRUE;

    /* if higher priority advisory or current not active fire of current one */
    if (!higherPriOrCurrAdvisoryActive) {

        if (pSid != NULL) {
            sid = *pSid;
        }

        /* build advisory display object */
        sxm_audio_advisory_build(&display, advisoryType, sid);

        /* update legacy with new display object */
        sxm_sxi_update_display_from(&display);

        /* fire off callback to force legacy processing flow */
        sxm_audio_notify_display_advisory();

        /* set new state based on new active advisory */
        service.state = GET_STATE_FROM_ADVISORY_TYPE(advisoryType);
    }
}

/*******************************************************************************
*
* Function    :  sxm_audio_get_active_advisory
*
* Description :  This functions provided next active advisory if it exists
*
* Parameters  :  pAdvisory - pointer which is populated with next advisory if it is found
*
* Returns     :  Returns TRUE if advisory found and FALSE otherwise.
********************************************************************************/
static BOOL sxm_audio_get_active_advisory(DISPLAY_ADVISORY_TYPE *pAdvisory) {
    BOOL rc = FALSE;
    int i;

    for (i = 0; (i < MAX_ADVISORY_TYPE_COUNT) && (rc == FALSE); i++) {
        if (service.curActiveAdvisoryTable[i]) {

            *pAdvisory = (DISPLAY_ADVISORY_TYPE)i;
            rc = TRUE;
        }
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  sxm_audio_advisory_build
*
* Description :  Builds legacy display advisory message so that it can pass through legacy processing.
*
* Parameters  :  pDisiplay  - pointer to display advisory object being built
*                type       - type of advisory being build
*                sid        - sid value
*
* Returns     :
********************************************************************************/
static void sxm_audio_advisory_build(SXMDisplay *pDisiplay, DISPLAY_ADVISORY_TYPE type, UINT16 sid) {

    switch (type) {
        case NOMINAL_TYPE:
            sxm_audio_advisory_build_with_chan_info(pDisiplay, IC_NOMINAL, sid);
            break;
        case SUB_UPDATE_TYPE:
            sxm_audio_advisory_build_no_chan_info(pDisiplay, IC_SUB_UPDATE);
            break;
        case CHANNEL_UNAVAIL_FROM_CHAN_SELECT_TYPE:
            sxm_audio_advisory_build_no_chan_info(pDisiplay, IC_CHAN_UNAVAIL);
            break;
        case CHANNEL_UNSUB_FROM_CHAN_SELECT_TYPE:
            sxm_audio_advisory_build_with_chan_info(pDisiplay, IC_CHAN_UNSUB, sid);
            break;
        case CHANNEL_MATURE_TYPE:
            sxm_audio_advisory_build_with_chan_info(pDisiplay, IC_CHAN_MATURE, sid);
            break;
        case CHANNEL_LOCKED_TYPE:
            sxm_audio_advisory_build_with_chan_info(pDisiplay, IC_CHAN_LOCKED, sid);
            break;
        case L2_RECONFIG_TYPE:
            sxm_audio_advisory_build_no_chan_info(pDisiplay, IC_L2_RECONFIG);
            break;
        case CHECK_ANTENNA_TYPE:
            sxm_audio_advisory_build_no_chan_info(pDisiplay, IC_CHECK_ANTENNA);
            break;
        case NO_SIGNAL_TYPE:
            sxm_audio_advisory_build_no_chan_info(pDisiplay, IC_NO_SIGNAL);
            break;
        case CHANNEL_UNAVAIL_CUR_CHANNEL_TYPE:
            sxm_audio_advisory_build_with_chan_info(pDisiplay, IC_CHAN_UNAVAIL, sid);
            break;
        case CHANNEL_UNSUB_CUR_CHANNEL_TYPE:
            sxm_audio_advisory_build_with_chan_info(pDisiplay, IC_CHAN_UNAVAIL, sid);
            break;
        default:
            break;
    }
}

/*******************************************************************************
*
* Function    :  sxm_audio_advisory_build_with_chan_info
*
* Description :  Builds legacy display advisory message with channel info populated.
*
* Parameters  :  pDisiplay  - pointer to display advisory object being built
*                type       - type of advisory being build
*                sid        - sid value
*
* Returns     :   TRUE if good build, FALSE otherwise
********************************************************************************/
static void sxm_audio_advisory_build_with_chan_info(SXMDisplay *pDisiplay, byte indCode, UINT16 sid) {
    SXM_WBMD_CHANNEL_ENTRY chEntry;

    if ((sid != 0) &&
        (sxm_wbmd_ch_entry_extract_channel_value(sid, &(pDisiplay->id)) == SXM_E_OK) &&
        (sxm_wbmd_ch_entry_extract_sid(sid, &chEntry) == SXM_E_OK)) {

        pDisiplay->code = indCode;
        pDisiplay->valid = 1;
        memcpy(pDisiplay->names, chEntry.chnName, sizeof(pDisiplay->names));
        memcpy(pDisiplay->namem, chEntry.chnName, sizeof(pDisiplay->namem));
        memcpy(pDisiplay->namel, chEntry.chnName, sizeof(pDisiplay->namel));
    } else {
        sxm_audio_advisory_build_no_chan_info(pDisiplay, indCode);
    }
}

/*******************************************************************************
*
* Function    :  sxm_audio_advisory_build_no_chan_info
*
* Description :  Builds legacy display advisory message with channel info not populated.
*
* Parameters  :  pDisiplay  - pointer to display advisory object being built
*                indCode    - legacy indication code
*
* Returns     :
********************************************************************************/
static void sxm_audio_advisory_build_no_chan_info(SXMDisplay *pDisiplay, byte indCode) {
    pDisiplay->code = indCode;
    pDisiplay->id = 0;
    pDisiplay->valid = 0;
    memset(pDisiplay->names, 0, sizeof(pDisiplay->names));
    memset(pDisiplay->namem, 0, sizeof(pDisiplay->namem));
    memset(pDisiplay->namel, 0, sizeof(pDisiplay->namel));
}

/*******************************************************************************
*
* Function    :  sxm_audio_advisory_send_message
*
* Description :  Sends a service-specific message
*
* Parameters  :  msgType       - message type
*                msgData       - pointer to message data
*                msgSize       - message data size in bytes
*
* Returns     :  Returns TRUE if successful and FALSE otherwise.
*                Assumes the service is running.
********************************************************************************/
static BOOL sxm_audio_advisory_send_message(DISPLAY_ADVISORY_TYPE msgType, const void *msgData, uint msgSize) {
    return sxm_hla_audio_send_any_message(HLA_AUDIO_ADV_SPECIFIC, msgType, msgData, msgSize, FALSE);
}

/*******************************************************************************
*
* Function    :  sxm_audio_advisory_notify
*
* Description :  Used to notify audio advisory service with new advisory condition.
*
* Parameters  :  msgType  - type of notification
*                sid        - sid value
*
* Returns     :
********************************************************************************/
void sxm_audio_advisory_notify(DISPLAY_ADVISORY_MSG msgType, UINT16 sid) {
    sxm_audio_advisory_send_message(msgType, &sid, sizeof(sid));
}

/*******************************************************************************
*
* Function    :  sxm_audio_advisory_process_system_status_dispatch
*
* Description :  Used to process system status dispatch.
*
* Parameters  :  pDispatch  - status dispatch data
*
* Returns     :
********************************************************************************/
void sxm_audio_advisory_process_system_status_dispatch(const SXMModuleSystemStatusDispatch *pDispatch) {
    SXMDisplay display;
    if (service.upAndRunning) {
        /* process antenna specific info */
        switch (GET_ANTENNA_STATUS(pDispatch->summaryStatus)) {
            case ANTENNA_OK:
                sxm_audio_advisory_process(OK_ANTENNA_MSG, NULL, 0);
                break;
            case ANTENNA_DICONNECTED: 
                /* suppress advisory in good signal condition. In Gen7 this was done inside the module. */
                /* in Gen8 this is done by SXe8 */
                if (GET_SIGNAL(pDispatch->summaryStatus) != NUM_BARS_GOOD_SIGNAL) {
                    sxm_audio_advisory_process(CHECK_ANTENNA_MSG, NULL, 0);
                }
                break;
            case ANTENNA_SHORTED:
                sxm_audio_advisory_process(CHECK_ANTENNA_MSG, NULL, 0);
                break;
            default:
                break;
        }

        /* process signal specific info */
        switch (GET_SIGNAL(pDispatch->summaryStatus)) {
            case NUM_BARS_VERY_WEAK_OR_NO_SIGNAL:
                sxm_audio_advisory_process(NO_SIGNAL_MSG, NULL, 0);
                break;
            case NUM_BARS_WEAK_SIGNAL:
            case NUM_BARS_MARGINAL_SIGNAL:
            case NUM_BARS_GOOD_SIGNAL:
                sxm_audio_advisory_process(OK_SIGNAL_MSG, NULL, 0);
                break;
            default:
                break;
        }

        /* if state was not set in two checks above means we did fresh start and are in nominal */
        if (service.state == UNKNOWN_ADVISORY_STATE) {

            /* go to nominal state */
            service.state = NOMINAL_STATE;

            /* build startup advisory */
            sxm_audio_advisory_build_no_chan_info(&display, IC_NOMINAL);

            /* update legacy with new display object */
            sxm_sxi_update_display_from(&display);

            /* fire off nominal advisory with all empty info on start (emulate legacy module behavior) */
            sxm_audio_notify_display_advisory();
        }
    }
}

/*******************************************************************************
*
* Function    :  sxm_audio_advisory_process_channel_status_dispatch
*
* Description :  Used to process channel status dispatch.
*
* Parameters  :  pDispatch  - status dispatch data
*
* Returns     :
********************************************************************************/
void sxm_audio_advisory_process_channel_status_dispatch(const SXMModuleChannelStatusDispatch *pDispatch) {
    UINT16 sid;
    UNUSED_VAR(pDispatch);
    if (service.upAndRunning) {
        /* handle only in live mode */
        if (sxm_audio_mode_tracker_is_active_mode(AUDIO_MODE_LIVE_AUDIO_ACTIVE)) {
            /* get last currently tuned sid */
            if (sxm_audio_extract_sid(&sid) == SXM_E_OK) {
                /* Is current listened to sid subscribed */
                if (!sxm_audio_util_is_sid_subscribed(sid) && !sxm_audio_util_is_sid_fta(sid)) {
                    sxm_audio_advisory_notify(CHANNEL_UNSUB_CUR_CHANNEL_MSG, 0);
                }
            }
        } else if (sxm_audio_mode_tracker_is_active_mode(AUDIO_MODE_SF_ACTIVE)) {
            /* get currently playing sf sid */
            if (sxm_sf_audio_extract_now_playing_sid(&sid) == SXM_E_OK) {
                if (!sxm_audio_util_is_sid_subscribed(sid) && !sxm_audio_util_is_sid_fta(sid)) {
                    sxm_sf_notify_chan_unavailable(sid);
                }
            }
        }
    }
}

/*******************************************************************************
*
* Function    :  sxm_audio_advisory_process_subscription_status_dispatch
*
* Description :  Used to process channel status dispatch.
*
* Parameters  :  pDispatch  - status dispatch data
*
* Returns     :
********************************************************************************/
void sxm_audio_advisory_process_subscription_status_dispatch(const SXMModuleSubscriptionStatusDispatch *pDispatch) {
    CUR_L2_RECONFIG_STATUS curl2ReconfigStatus;
    DISPLAY_ADVISORY_MSG msgType;

    if (pDispatch->subscriptionStatus & SUB_UPDATE_MASK) {
        /* subscription update tooks place */
        sxm_audio_advisory_notify(SUB_UPDATE_MSG, 0);
    }

    if(pDispatch->subscriptionStatus & L2RCONFIG_MASK) {
        curl2ReconfigStatus = L2_RECONFIG_TRUE;
        msgType = L2_RECONFIG_STATUS_PLAYBACK_BLOCKED;
    } else {
        curl2ReconfigStatus = L2_RECONFIG_FALSE;
        msgType = L2_RECONFIG_STATUS_PLAYBACK_GOOD;
    }
             
    /* did l2recofig status change or first report report */
    if (service.curL2RecofnigStatus != curl2ReconfigStatus) {
        service.curL2RecofnigStatus = curl2ReconfigStatus;
        sxm_audio_advisory_notify(msgType, 0);
    }
}

/*******************************************************************************//**
*
* \brief Routine which handles mapping CHANNEL_OP_NOT_OK_REASON into advisory handler message.
*
* \param[in] chTuneNotOkReason        Reason why channel was not tuned.
*
* \return None
*
*******************************************************************************/
DISPLAY_ADVISORY_MSG sxm_get_advisory_msg_from_tune_not_ok(CHANNEL_OP_NOT_OK_REASON chTuneNotOkReason) {

    DISPLAY_ADVISORY_MSG displayAdvisoryMsg = NOMINAL_MSG;

    switch (chTuneNotOkReason) {
    case CHAN_UNAVAIL:
        displayAdvisoryMsg = CHANNEL_UNAVAIL_FROM_CHAN_SELECT_MSG;
        break;
    case CHAN_UNSUB:
        displayAdvisoryMsg = CHANNEL_UNSUB_FROM_CHAN_SELECT_MSG;
        break;
    case CHAN_MATURE:
        displayAdvisoryMsg = CHANNEL_MATURE_MSG;
        break;
    case CHAN_LOCKED:
        displayAdvisoryMsg = CHANNEL_LOCKED_MSG;
        break;
    case CHAN_SKIPPED:      /* ONLY APPLIES TO BROWSING AND NOT TUNING, TUNNING SKIPPED CHANNELS IS OK */
    default:
        break;
    }

    return displayAdvisoryMsg;
}

#endif /* SXM_USE_GEN8 */




