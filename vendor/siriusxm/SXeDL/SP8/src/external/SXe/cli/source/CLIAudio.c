/************************************************************************
 *                                                                      *
 *            CLIAUDIO.C                                                *
 *            ==========                                                *
 *                                                                      *
 *  Copyright 2013 Sirius XM Radio, Inc.                                *
 *  All Rights Reserved.                                                *
 *  Licensed Materials - Property of Sirius XM Radio, Inc.              *
 *                                                                      *
 *    Audio Module Commands                                             *
 *                                                                      *
 ************************************************************************/

#include <sxm_build.h>

#if (!SXM_USE_GEN8)


#include <sxm_sdk_cli.h>
#include <sxm_audio.h>
#include "sxm_ir_defs.h"
#include "sxm_ir_list_defs.h"
#include "sxm_gz_defs.h"
#include "sxm_ts_defs.h"
#include "sxm_cs_defs.h"
#include "sxm_twn_defs.h"
#include "sxm_tm_defs.h"
#include "sxm_sf_defs.h"
#include "sxm_seek_defs.h"
#include "sxm_hap.h"
#include "sxm_audio_mode_tracker_defs.h"
#include "sxm_sdk.h"
#include "CLIImageInternal.h"                         
typedef void (**CBLS)(int, int);

int gTunedSID = -1;

static BOOL channel_lineup_completion_status  = FALSE;
static SXMAudioChannelList channel_list;
static SXMAudioChannelIdList channel_id_list;
static SXMAudioChannelIdNameList channel_id_name_list;
static SXMAudioCategoryList category_list;
static SXMAudioCategoryObject category_object;

static SXMAudioRadioAllObject radio_all;
static SXMAudioSoundObject sound;
static SXMAudioContentObject content;

#if SXM_USE_IGS
static SXMIgsImage im_background;
static SXMIgsImage im_logo;
#endif
#if SXM_USE_PIX
static SXMPixImage im_pix;
#endif

#if SXM_USE_EPG
static SXMEPGProgram im_rogram;
static SXMEPGProgram epg_program;
#endif

static uint utc, prev, curr;
static int timestate = -1;
static int dtime;

static int lastpad = -1;
static uint series = 0, program = 0;

static uint cats[8]; // 0 .. 255
static uint sids[12]; // 0 .. 383

static uint svc_available = 0;
static uint svc_needed = 0;

static SXMAudioLockObject lock_skip_attr = {
    { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
    { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 }
};


// game zone
#define MAX_GZ_LEAGUE_LIST_SIZE     (20)
#define MAX_GZ_GAME_LIST_SIZE       (20)
#define MAX_SF_LEAGUE_LIST_SIZE     (20)
#define MAX_SF_GAME_LIST_SIZE       (20)

static uint gzlistdispon = 0;
static uint gzcallbackdispon = 0;
static LEAGUE_INFO_STRUCT leagueInfoList[MAX_GZ_LEAGUE_LIST_SIZE];
static GAME_INFO_STRUCT gameInfoList[MAX_GZ_GAME_LIST_SIZE];

static SF_LEAGUE_INFO_STRUCT sfLeagueInfoList[MAX_SF_LEAGUE_LIST_SIZE];
static SF_GAME_INFO_STRUCT sfGameInfoList[MAX_SF_GAME_LIST_SIZE];

// instant replay
static uint irlisdispon = 0;
static uint irplayinfodispon = 0;
static uint ircallbackdispon = 0;
static uint irlistentrycount = 0;

static IR_STORED_TRACK_INFO_STRUCT *pIrEntryList;
static IR_CUR_CHANNEL_INFO_STRUCT irChannelInfo;
#if SXM_USE_IGS
static SXMIgsImage logo;
static SXMIgsImage background;
#endif
// tune mix
static uint tmirlisdispon = 0;
static uint tmirplayinfodispon = 0;

// traffic and weather
static uint twnplayinfodispon = 0;

// sports flash
static uint sfcallbackdispon = 0;
static uint sfnplayinfodispon = 0;
SXMFlashStatus statusInfo[100];


////////////////////////////////////////////////////////////////
// wbmd
#if (SXM_USE_WBMD && SXM_USE_WBMD_AUDIO)

static SXMAudioContentObjectWbmd content_wbmd;
//SXMBcatImage bCatImage;
#define dirPathCat "c:\\temp\\bcatimages\\"
#define dirPathChan "c:\\temp\\channels\\"
#define dirPathContent "c:\\temp\\content\\"

#define ALLOC_OBJECT(_o) (_o *)sxe_calloc(1,sizeof(_o));
#define FREE_OBJECT(_o) if(_o) {sxe_free(_o);}

typedef enum {
    UNKNOWN,
    LEGACY,
    RETROFIT,
    WBMD
} CUR_AUDIO_START_MODE;
CUR_AUDIO_START_MODE curAudioStartMode = UNKNOWN;
#endif

////////////////////////////////////////////////////////////////


// TODO: for now turned these prints off. Will add a menu where they get turned on through CLI (el)
// signal strength
static uint signalstrengthdispon = 0;
static uint diagsignalstrenghdispon = 0;
// time
static uint timedispon = 0;

// Host Audio Playback
static HAP_AUDIO_DATA *hapAudioData = NULL;
static uint hapNumAudioFiles = 0;
static BOOL hapProgressReportingEnabled = FALSE;

#define SXI_REPORT_CMD_TIMEOUT 0x00000001u
#define SXI_REPORT_LOOK_AHEAD  0x00000002u
#define SXI_REPORT_IPDEVAUTH   0x00000004u
#define SXI_REPORT_AUTHSTATE   0x00000008u
#define SXI_REPORT_SMON        0x00000010u
#define SXI_REPORT_DEBUG       0x00000020u
#define SXI_REPORT_MEMORY      0x00000040u
#define SXI_REPORT_FA          0x00000080u
#define SXI_REPORT_NONE        0u
#define SXI_REPORT_ALL         (~SXI_REPORT_NONE)

static uint sxi_report_cfg = SXI_REPORT_ALL & ~SXI_REPORT_LOOK_AHEAD;

static void audio_display_ir_list(void);
static void audio_display_gz_league(INT32 i);
static void audio_display_gz_list(void);
static void audio_display_sf_list(void);
static void audio_display_tm_ir_list(void);
static const char * audio_ir_callback_detail_to_string(uint detail);
static const char * audio_ts_callback_detail_to_string(uint detail);
static const char * audio_cs_callback_detail_to_string(uint detail);
static const char * audio_twn_callback_detail_to_string(uint detail);
static const char * audio_tm_callback_detail_to_string(uint detail);
static const char * audio_sf_callback_detail_to_string(uint detail);

static const char * audio_ts_req_status_to_string(TS_REQ_STATUS status);
static const char * audio_cs_req_status_to_string(CS_REQ_STATUS status);
static const char * audio_ir_req_status_to_string(IR_REQ_STATUS status);
static const char * audio_tm_req_status_to_string(TM_REQ_STATUS status);
static const char * audio_sf_req_status_to_string(SF_REQ_STATUS status);
static const char * audio_twn_bulletin_status_to_string(TWN_BULLETIN_STATUS status);
static const char * audio_atu_req_status_to_string(ATU_REQ_STATUS status);
static const char * audio_atu_detail_to_string(uint detail);
static const char * audio_seek_detail_to_string(uint detail);
static const char * audio_indication_code_to_string(uint code);
static const char * cur_audio_mode_to_string(uint curAudioMode);


#define CASE_CONST_STR(constant) case constant: return #constant

/************************************************************************
 *                                                                      *
 *            Low-Level Audio Callback Event Handlers                   *
 *            =======================================                   *
 *                                                                      *
 ************************************************************************/

static void cli_callback_audio(int type, int param) {

    UNUSED_VAR(type);
    UNUSED_VAR(param);

    cli_sdk_error("CLI Monitor: Audio reports error", param);
}

#if (SXM_USE_WBMD && SXM_USE_WBMD_AUDIO)
static void cli_callback_wbmd(int type, int param) {
    cli_print_status("WBMD callback", type, param);
}

static void cli_callback_cclogo(int type, int param) {
    cli_print_status("CCLogo callback", type, param);
}

static void cli_callback_bcatimage(int type, int param) {
    cli_print_status("BCatImage callback", type, param);
}

static void cli_callback_sportslogo(int type, int param) {
    cli_print_status("SportsLogo callback", type, param);
}

static void cli_callback_gmd(int type, int param) {
    cli_print_status("Gmd callback", type, param);
}

#if SXM_USE_PIX
static void cli_callback_pix(int type, int param) {
    cli_print_status("Pix callback", type, param);
}
#endif
#endif

static void cli_callback_test(int type, int param) {

    UNUSED_VAR(type);
    cli_sdk_error("CLI Callback Test: Audio reports error", param);
}

#if SXM_USE_WBMD
/* In order to have the same callback style this function is taken form the WBMD CLI part */
extern void cli_wbmd_request_callback(uint type, uint param);
#if (SXM_USE_CCLOGO)
/* In order to have the same callback style this function is taken form the CCLOGO CLI part */
extern void cli_cclogo_request_complete(uint type, uint param, ushort id, byte version, ptr usercx);
#endif
#if SXM_USE_BCATIMAGE
/* In order to have the same callback style this function is taken form the BCATIMAGE CLI part */
extern void cli_bcatimage_request_complete(uint type, uint param, byte catId, ptr usercx);
#endif
#if SXM_USE_SPORTSLOGO
/* In order to have the same callback style this function is taken form the SPORTSLOGO CLI part */
#if SXM_USE_HQ_SPORTSLOGO
extern void cli_sportslogo_request_complete(uint type, uint param, uint logoId, byte logoVer, ptr usercx);
#else
extern void cli_sportslogo_request_complete(uint type, uint param, byte logoId, byte logoVer, ptr usercx);
#endif
#endif
#endif


/************************************************************************
 *                                                                      *
 *            CallBacks                                                 *
 *            =========                                                 *
 *                                                                      *
 ************************************************************************/
#ifdef SXM_CLI_AUTO_START_SERVICES
static void epg_callback(int type, int param) {
    cli_print_status("EPG", type, param);
    lastpad = -1;
    svc_available |= 1;
}

static void igs_callback(int type, int param) {
    cli_print_status("IGS", type, param);
    svc_available |= 2;
}

static void pix_callback(int type, int param) {
    cli_print_status("PIX", type, param);
    svc_available |= 4;
}
#endif

#if defined(SXM_CLI_AUTO_START_SERVICES) || (SXM_USE_WBMD && SXM_USE_WBMD_AUDIO && SXM_USE_PIX)
static void pix_updated(ushort sid, uint pid) {
    cli_printf("Pix collection updated, SID = %i, PID = %i", sid, pid);
    if (sid == gTunedSID) {
        lastpad = -1;
    }
    return;
}
#endif


/*******************************************************************************
*
* Function    :  hla_radio
*
* Description :  
*
*
* Parameters  : 
*             
*
* Returns     :  None
*
*
*******************************************************************************/
static void hla_radio(int type, int param) {
    int rc;
    uint try_value;

    UNUSED_VAR(type);
    UNUSED_VAR(param);

    if ((rc = sxm_audio_extract_radio_all(&radio_all)) != SXM_E_OK) {
        cli_sdk_error("callback radio error", rc);
        return;
    }

    try_value = radio_all.updated & radio_all.valid;
    if (try_value & SXM_AUDIO_RADIO_RADIO)
        show_radio(&radio_all.radio);
    if (try_value & SXM_AUDIO_RADIO_PACKAGE)
        show_package(&radio_all.package);
    if (try_value & SXM_AUDIO_RADIO_SUBS)
        show_subscription(&radio_all.subscription);
    if (try_value & SXM_AUDIO_RADIO_TIME) {
        //  work out the difference between user time and UTC
        timestate++;
        if (timestate == 1) {
            utc = (uint)sxm_time_now();
        } else if (timestate == 2) {
            prev = (uint)sxm_time_now();
            dtime = (int) prev - (int) utc;
            if (timedispon) {
                show_time(&radio_all.time);
            }
            prev = (uint)sxm_time_now();
        } else {
            curr = (uint)sxm_time_now();
            if (timedispon) {
                show_time(&radio_all.time);
            }
            //  restart on excessive time change
            if (curr - prev > 10)
                timestate = -1;
            prev = curr;
        }
    }
    if (try_value & SXM_AUDIO_RADIO_DISPLAY)
        show_display(&radio_all.display);

    if (try_value & SXM_AUDIO_RADIO_SIGNAL) {
        if (signalstrengthdispon) {
            cli_printf("Signal %d bars", radio_all.signal.bars);
            switch(radio_all.signal.antenna) {
                case SXI_ANTENNA_OK:
                     cli_printf("Ant    %d Ok",radio_all.signal.antenna);
                     break;
                case SXI_ANTENNA_DISCONNECTED:
                     cli_printf("Ant    %d disconnected",radio_all.signal.antenna);
                     break;
                case SXI_ANTENNA_SHORTED:
                     cli_printf("Ant    %d shorted",radio_all.signal.antenna);
                     break;
               default:
                     cli_printf("Ant    %d ",radio_all.signal.antenna);
                     break;
            }        
        }

        /* Is diagnostic signal strength on ? */
        if(diagsignalstrenghdispon)
            show_signal(&radio_all.signal);
    }

    if (try_value & SXM_AUDIO_RADIO_EVENT)
        show_event(&radio_all.event);

}

/*******************************************************************************
*
* Function    :  hla_navigation
*
* Description :  
*
*
* Parameters  : t       - callback type
*               param   - sid or category identifier
*
*
* Returns     :  None
*
*
*******************************************************************************/

//
//  The audio layer first reports all the channels,
//  then it reports all the categories, ending with category 255.
//  Once we've got cat 255, we send the catmap to the remote application
//  This triggers the loading of the category and channel maps
//
static void hla_navigation(int type, int param) {

    SXMAudioChannelObject c;
    int rc; 
    uint sids_previous_i;

    memset(&c, 0, sizeof(c));

    /**********************/
    /* CATEGORY           */
    /**********************/
    if (type == SXM_AUDIO_CALLBACK_CATEGORY) {
        CLI_BITS(cats, param);

#ifdef DISPLAY_CAT_CALLBACK
        /* get the new category information */
        if((rc = sxm_audio_extract_category(param,&category_object)) == SXM_E_OK) {
            /* display the new category */
            cli_printf("Catid: %3d ChnNum: %3d, Names: '%s'/'%s'/'%s'",
                category_object.cat.id, category_object.count,
                category_object.cat.cats,category_object.cat.catm, 
                category_object.cat.catl);
        }
        else {
            cli_sdk_error("Category callback failure", rc);
        }
#endif

    } 
    /**********************/
    /* CHANNEL LINEUP     */
    /**********************/
    else if (type == SXM_AUDIO_CALLBACK_OTHER || type == SXM_AUDIO_CALLBACK_CURRENT) {

        /* get the channel status */
        rc = sxm_audio_extract_channel((ushort)param, &c);

        /* previous sid bitmask */
        sids_previous_i = CLI_BITP(sids, param);

        /* Is it a UPDATE channel or NEW channel ? */
        if(rc == SXM_E_OK) {

            /* Is the channel unsubscribed ? */
            if(c.channel.attr & SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED) {
                /* channel is unsubscribed */
                /* channel is removed from the channel lineup */
                CLI_BITC(sids, param);

                if((channel_lineup_completion_status == TRUE) && sids_previous_i) {
                    cli_printf("   Channel Unsubscribed (sid) %d", param);
                }
            }
            /* Is the channel unavailable ? */
            else if(c.channel.attr & SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE){
                /* channel is unavailable */
                /* channel is removed from the channel lineup */
                CLI_BITC(sids, param);

                if((channel_lineup_completion_status == TRUE) && sids_previous_i) {
                    cli_printf("   Channel Unavailable (sid) %d", param);
                }
                else {

                    /* channel is valid */
                    CLI_BITS(sids, param);

                    /* Is the channel lineup list completed for first time ? 
                    Is it new channel ? */
                    if ((channel_lineup_completion_status == TRUE) && !sids_previous_i) {
                        /* a new channel was received */
                        cli_printf("   Channel Added (sid) %d", param);
                    }
                } 
            }
            else if (rc == SXM_E_NOENT) {
                /* channel is removed from the channel lineup */
                CLI_BITC(sids, param);

                /* report updates to the channel lineup */
                if (channel_lineup_completion_status == TRUE) {
                    cli_printf("   Channel Removed, No Data (sid) %d", param);
                }
            }
            else if (rc != SXM_E_OK) {
                /* error in channel extraction */
                cli_sdk_error("   Error in extract channel",rc);
            }

            /* CHECK FOR CHANNEL LINEUP COMPLETION */
            /* Is it channel zero ? */
            if ((param == 0) && (channel_lineup_completion_status == FALSE)) {
                /* channel zero is the last channel reported by the SXM module at power up, 
                therefore this indicate all valid channels have been reported and 
                channel lineup is now completed. From now on, SXM module will report 
                only updates to channel lineup From now on, only if a channel 
                is removed from the lineup or if a channel is added to the lineup 
                or if a channel metadata (aka channel name) is changed, then it is the only 
                reason to received this type event again. */
                channel_lineup_completion_status = TRUE;
                cli_printf("... Channel List Completed");
            }
        }
    }

    /**********************/
    /* SPORT LEAGUE       */
    /**********************/
    else if (type == SXM_AUDIO_CALLBACK_SPORT_LEAGUE) {
        cli_printf("   New sport league version %d", param);
    }

    /**********************/
    /* SPORT TEAM         */
    /**********************/
    else if (type == SXM_AUDIO_CALLBACK_SPORT_TEAM) {
        cli_printf("   New sport team version %d", param);
    }

    /**********************/
    /* TRAFFIC             */
    /**********************/
    else if (type == SXM_AUDIO_CALLBACK_TRAFFIC) {
        cli_printf("   New traffic version %d", param);
    }

    /**********************/
    /* PRESET             */
    /**********************/
    else if (type == SXM_AUDIO_CALLBACK_PRESET) {
        cli_printf("   New preset version %d", param);
    }

    /**********************/
    /* CHAN EXT METADATA */
    /**********************/
    else if (type == SXM_AUDIO_CALLBACK_EXT_METADATA) {
        cli_printf("   New Extended Channel Metadata version %d", param);
    }
}

/* Channel line up modifications callback function to let application
 * keep in sync with current broadcast channels map
 */
static void hla_lineup(int type, int param) {
    switch (type) {

#if (SXM_USE_WBMD && SXM_USE_WBMD_AUDIO)
        case SXM_AUDIO_CALLBACK_CHANNEL_LINEUP_UPDATE_WBMD:
            cli_printf("... Channel List Updated (wbmd)");
            break;
        case SXM_AUDIO_CALLBACK_CHANNEL_LINEUP_PARTIAL_UPDATE_WBMD:
            cli_printf("... Channel List Partially Updated (wbmd)");
            break;
#endif
        case SXM_AUDIO_CALLBACK_CHANNEL_ADDED: {
            /* a new channel was received */
            cli_printf("   Channel Added (sid) %d [lineup]", param);
        }
        break;
        case SXM_AUDIO_CALLBACK_CHANNEL_MODIFY: {
            int rc;
            SXMAudioChannelObject c;
            memset(&c, 0, sizeof(c));
#if SXM_USE_IGS
            c.background = &im_background;
            c.logo = &im_logo;
#endif
            /* an existing channel was modified */
            cli_printf("   Channel Modified (sid) %d [lineup]", param);
            /* get the channel status */
            rc = sxm_audio_extract_channel((ushort)param, &c);

            if (rc == SXM_E_OK) {
                /* Is the channel unsubscribed ? */
                if (c.channel.attr & SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED) {
                    /* channel is unsubscribed */
                    if (channel_lineup_completion_status == TRUE) {
                        cli_printf("   Channel Unsubscribed (sid) %d [lineup]", param);
                    }
                }
                /* Is the channel unavailable ? */
                else if (c.channel.attr & SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE){
                    /* channel is unavailable */
                    if (channel_lineup_completion_status == TRUE) {
                        cli_printf("   Channel Unavailable (sid) %d [lineup]", param);
                    }
                }
            }
            else if (rc == SXM_E_NOENT) {
                /* Apparently the channel has been removed, thus, another callback
                 * will be received with SXM_AUDIO_CALLBACK_CHANNEL_REMOVED
                 * for it shortly
                 */
                cli_printf("... Channel (sid) %d has been removed at this moment [lineup]", param);
            }
            else {
                cli_printf("... Cannot get data for sid %d, rc=%d [lineup]", param, rc);
            }
        }
        break;
        case SXM_AUDIO_CALLBACK_CHANNEL_REMOVED: {
            /* an existing channel was removed */
            cli_printf("   Channel Removed (sid) %d [lineup]", param);
        }
        break;
        case SXM_AUDIO_CALLBACK_CHANNEL_LINEUP: {
            /* CHECK FOR CHANNEL LINEUP COMPLETION */
            cli_printf("... Channel List Completed [lineup]");
            channel_lineup_completion_status = TRUE;
        }
        break;

        default: {
            cli_printf("... Unknown callback type (%d) [lineup]", type);
        }
        break;
    }
}

// Host Audio Playback implementation

static const char *hapOpResultText(HAP_OPERATION_RESULT result)
{
    const char *ret = "";

    switch (result)
    {
        case HAP_RESULT_SUCCESS:
        {
            ret = "HAP_RESULT_SUCCESS";
        }
        break;

        case HAP_RESULT_FAIL_GENERAL:
        {
            ret = "HAP_RESULT_FAIL_GENERAL";
        }
        break;

        case HAP_RESULT_FAIL_SXI_TIMEOUT:
        {
            ret = "HAP_RESULT_FAIL_SXI_TIMEOUT";
        }
        break;

        case HAP_RESULT_FAIL_NOT_ALLOWED:
        {
            ret = "HAP_RESULT_FAIL_NOT_ALLOWED";
        }
        break;

        default:
        {
            ret = "!INVALID!";
        }
        break;
    };

    return ret;
}

static void hap_delete_audio_data(void)
{
    if (NULL != hapAudioData)
    {
        while (hapNumAudioFiles > 0)
        {
            hapNumAudioFiles--;

            if (NULL != hapAudioData[hapNumAudioFiles].pData)
            {
                sxe_free(hapAudioData[hapNumAudioFiles].pData);
                hapAudioData[hapNumAudioFiles].pData = NULL;
            }
        }

        sxe_free(hapAudioData);
        hapAudioData = NULL;
    }
}

static int hap_show_playback_info(void)
{
    // Get progress
    HAP_PLAYBACK_INFO_STRUCT info;
    int rc = sxm_hap_extract_playback_info(&info);

    if (SXM_E_OK == rc)
    {
        // Print progress
        cli_printf("HAP: Playback progress (percent):"
                    " fragment %u:%03u overall: %03u",
                    info.currentFragmentIndex,
                    info.currentProgress,
                    info.overallProgress);
    }
    else
    {
        cli_sdk_error("sxm_hap_extract_playback_info", rc);
    }

    return rc;
}

static void handle_hap_callback(int param)
{
    HAP_OPERATION_TYPE type = GET_HAP_OPERATION_TYPE(param);
    HAP_OPERATION_RESULT result = GET_HAP_OPERATION_RESULT(param);

    switch (type)
    {
        case HAP_OP_SERVICE_STOP:
        {
            if (HAP_RESULT_SUCCESS == result)
            {
                cli_printf("HAP: Service Stopped");
            }
            else
            {
                cli_printf("HAP: Service stop failed: %s",
                           hapOpResultText(result));
            }
        }
        break;

        case HAP_OP_PLAYBACK_START:
        {
            if (HAP_RESULT_SUCCESS == result)
            {
                cli_printf("HAP: Playback started");
            }
            else
            {
                cli_printf("HAP: Playback start failed: %s",
                           hapOpResultText(result));
            }
        }
        break;

        case HAP_OP_PLAYBACK_ABORT:
        {
            if (HAP_RESULT_SUCCESS == result)
            {
                cli_printf("HAP: Playback aborted");
            }
            else
            {
                cli_printf("HAP: Playback abort failed: %s",
                           hapOpResultText(result));
            }
        }
        break;

        case HAP_OP_PLAYBACK_PAUSE:
        {
            if (HAP_RESULT_SUCCESS == result)
            {
                cli_printf("HAP: Playback paused");
            }
            else
            {
                cli_printf("HAP: Playback pause failed: %s",
                           hapOpResultText(result));
            }
        }
        break;

        case HAP_OP_PLAYBACK_RESUME:
        {
            if (HAP_RESULT_SUCCESS == result)
            {
                cli_printf("HAP: Playback resumed");
            }
            else
            {
                cli_printf("HAP: Playback resume failed: %s",
                           hapOpResultText(result));
            }
        }
        break;

        case HAP_OP_PLAYBACK_PROGRESS:
        {
            if (HAP_RESULT_SUCCESS == result)
            {
                if (TRUE == hapProgressReportingEnabled)
                {
                    hap_show_playback_info();
                }
            }
            else
            {
                cli_printf("HAP: Playback failed: %s",
                           hapOpResultText(result));
            }
        }
        break;

        case HAP_OP_PLAYBACK_COMPLETE:
        {
            if (HAP_RESULT_SUCCESS == result)
            {
                cli_printf("HAP: Playback completed");
            }
            else
            {
                cli_printf("HAP: Playback failed: %s",
                           hapOpResultText(result));
            }
        }
        break;

        default:
            cli_printf("HAP: ERROR: Unknown operation type: %d", type);
        break;
    };
}

static Value *hap_read_file(CliParserDesc parserDesc,
                            int si, HAP_AUDIO_DATA *pAudioData)
{
    char *filePath = NULL;
    SXM_FILE *pFile;
    size_t numDataBytes;
    int bitrate;

    ARG_UINT(0, hap_read_file, bitrate);
    pAudioData->bitrate = (byte)bitrate;
    ARG_QSTRING(1, hap_read_file, filePath);

    // Get file size
    if (sxm_fsize(filePath, &numDataBytes) != 0) {
        cli_parser_error("Failed to get audio file size: %s", filePath);
        CLI_RET_ERROR(PARSE_ERROR);
    }

    // Open file
    pFile = sxm_fopen(filePath, "rb");
    if (NULL == pFile)
    {
        cli_parser_error("Failed to open audio file: %s", filePath);
        CLI_RET_ERROR(PARSE_ERROR);
    }

    pAudioData->numDataBytes = (uint)numDataBytes;

    if (0 == pAudioData->numDataBytes)
    {
        cli_parser_error("Insufficient data size");
        sxm_fclose(pFile);
        CLI_RET_ERROR(PARSE_ERROR);
    }

    // Allocate data buffer
    pAudioData->pData = (byte*)sxe_malloc(pAudioData->numDataBytes);
    if (NULL == pAudioData->pData)
    {
        cli_parser_error("Failed to allocate data buffer");
        sxm_fclose(pFile);
        CLI_RET_ERROR(PARSE_ERROR);
    }

    // Read data
    if (pAudioData->numDataBytes != sxm_fread(pAudioData->pData, 1, pAudioData->numDataBytes, pFile))
    {
        cli_parser_error("Failed to read data from file");
        sxe_free(pAudioData->pData);
        pAudioData->pData = NULL;
        sxm_fclose(pFile);
        CLI_RET_ERROR(PARSE_ERROR);
    }

    sxm_fclose(pFile);

    pAudioData->deepCopy = TRUE;
    pAudioData->encoderType = 0x06; // USAC

    CLI_RET_INT(SXM_E_OK);
}

static Value *hap_help_command(CliParserDesc parserDesc, int si);

static Value *hap_start_command(CliParserDesc parserDesc, int si)
{
    Value *pRetVal;
    byte idx = 0;
    int rc = SXM_E_OK;

    if (TRUE == sxm_hap_is_playback_in_progress())
    {
        cli_printf("ERROR: HAP Playback is currently in progress");
        CLI_RET_ERROR(PARSE_E_CALL);
    }

    ARG_UINT(0, hap_start, hapNumAudioFiles);

    // Allocate audio data entries array
    hapAudioData = (HAP_AUDIO_DATA*)sxe_calloc(hapNumAudioFiles, sizeof(HAP_AUDIO_DATA));
    if (NULL == hapAudioData)
    {
        cli_parser_error("Failed to allocate memory for %u audio data entries",
                         hapNumAudioFiles);
        CLI_RET_ERROR(PARSE_ERROR);
    }

    si++;

    // Read files
    while (idx < hapNumAudioFiles)
    {
        pRetVal = hap_read_file(parserDesc, si, &hapAudioData[idx]);
        if (CLI_VAL_IS_ERROR(pRetVal))
        {
            hap_delete_audio_data();
            return pRetVal;
        }

        si += 2;
        idx++;
    }

    rc = sxm_hap_start_playback(hapAudioData, (byte)hapNumAudioFiles);
    if (SXM_E_OK != rc)
    {
        cli_sdk_error("sxm_hap_start_playback", rc);
    }

    hap_delete_audio_data();

    CLI_RET_INT(rc);
}

static Value *hap_abort_command(CliParserDesc parserDesc, int si)
{
    int rc;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    rc = sxm_hap_abort_playback();
    if (SXM_E_OK != rc)
    {
        cli_sdk_error("sxm_hap_abort_playback", rc);
    }

    CLI_RET_INT(rc);
}

static Value *hap_pause_command(CliParserDesc parserDesc, int si)
{
    int rc;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    rc = sxm_hap_pause_playback();
    if (SXM_E_OK != rc)
    {
        cli_sdk_error("sxm_hap_pause_playback", rc);
    }

    CLI_RET_INT(rc);
}

static Value *hap_resume_command(CliParserDesc parserDesc, int si)
{
    int rc;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    rc = sxm_hap_resume_playback();
    if (SXM_E_OK != rc)
    {
        cli_sdk_error("sxm_hap_resume_playback", rc);
    }

    CLI_RET_INT(rc);
}

static Value *hap_extract_command(CliParserDesc parserDesc, int si)
{
    int rc = hap_show_playback_info();

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    CLI_RET_INT(rc);
}

static Value *hap_callback_command(CliParserDesc parserDesc, int si)
{
    char *action;
    int rc = SXM_E_OK;

    // Get mandatory argument
    ARG_WORD(0, hap_progress, action);

    // Check action argument
    if (0 == strcmp("enable", action))
    {
        rc = sxm_hap_application_callback_enable(TRUE);
    }
    else if (0 == strcmp("disable", action))
    {
        rc = sxm_hap_application_callback_enable(FALSE);
    }
    else
    {
        cli_parser_error("Invalid action argument");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if (SXM_E_OK != rc)
    {
        cli_sdk_error("sxm_hap_application_callback_enable", rc);
    }

    CLI_RET_INT(rc);
}

static Value *hap_progress_command(CliParserDesc parserDesc, int si)
{
    char *action;

    // Get mandatory argument
    ARG_WORD(0, hap_progress, action);

    // Check action argument
    if (0 == strcmp("enable", action))
    {
        hapProgressReportingEnabled = TRUE;
    }
    else if (0 == strcmp("disable", action))
    {
        hapProgressReportingEnabled = FALSE;
    }
    else
    {
        cli_parser_error("Invalid action argument");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    CLI_RET_INT(SXM_E_OK);
}

static Prefix hap_commands[] =
{
    {"help",     hap_help_command,     "                                          print this text"},
    {"start",    hap_start_command,    "[numFiles] [[bitrate] \"[file path]\"] ...  start host playback from file(s)"},
    {"abort",    hap_abort_command,    "                                          abort ongoing host playback"},
    {"pause",    hap_pause_command,    "                                          pause ongoing host playback"},
    {"resume",   hap_resume_command,   "                                          resume paused host playback"},
    {"extract",  hap_extract_command,  "                                          extract playback info"},
    {"callback", hap_callback_command, "['enable'|'disable']                      enable|disable HAP callback"},
    {"progress", hap_progress_command, "['enable'|'disable']                      enable|disable progress reporting"},
    { NULL, NULL, NULL }
};

static Value *hap_help_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(hap_commands);
    return NULL;
}

static Value *hap_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "audio hap", si, hap_commands);
}

/*******************************************************************************
*
* Function    :  hla_content
*
* Description :  
*
*
* Parameters  
*
*
* Returns     :
*
*
*******************************************************************************/
void hla_content(int type, int param) {
    int rc;
    uint try_value;
    int full = 0;
    static int lastTunedChannel;
    int listDisplayNeeded = 1;
    uint callbackType;
    uint callbackDetail;
    uint callbackSidCh;
    TM_CUR_CHANNEL_INFO_STRUCT tmChannel;
    static IR_CUR_PLAYBACK_META_INFO_STRUCT irPlaybackMetadataInfo;
    static TM_CUR_PLAYBACK_META_INFO_STRUCT tmPlaybackMetadataInfo;
    static TWN_CUR_PLAYBACK_META_INFO_STRUCT twnPlaybackMetadataInfo;
    static IR_CUR_PLAYBACK_PROGRESS_INFO_STRUCT irProgInfo;
    static TM_CUR_PLAYBACK_PROGRESS_INFO_STRUCT tmProgInfo;
    static TWN_CUR_PLAYBACK_PROGRESS_INFO_STRUCT twnProgInfo;
    static TS_CUR_TRACK_META_INFO_STRUCT tsMetaInfo;
    static CS_CUR_TRACK_META_INFO_STRUCT csMetaInfo;
    TWN_BULLETIN_STATUS status;
    SXMStatus audioStatus;
#if SXM_USE_WBMD_AUDIO
    static SXM_WBMD_CUT wcut;
    static SXM_WBMD_PROGRAM wprogram;
    static SXM_WBMD_SEGMENT wsegment;
#endif

#if SXM_USE_IGS
    /* set up data storage */
    tmChannel.irChannelObj.background = &im_background;
    tmChannel.irChannelObj.logo = &im_logo;
#endif
#if SXM_USE_PIX
    csMetaInfo.pPix = tsMetaInfo.pPix = twnPlaybackMetadataInfo.pPix = irPlaybackMetadataInfo.pPix = tmPlaybackMetadataInfo.pPix = &im_pix;
#endif
#if SXM_USE_IGS
    csMetaInfo.pBackground = tsMetaInfo.pBackground = twnPlaybackMetadataInfo.pBackground = irPlaybackMetadataInfo.pBackground = tmPlaybackMetadataInfo.pBackground = &im_background;
    csMetaInfo.pLogo = tsMetaInfo.pLogo = twnPlaybackMetadataInfo.pLogo = irPlaybackMetadataInfo.pLogo = tmPlaybackMetadataInfo.pLogo = &im_logo;
#endif
#if SXM_USE_EPG
    csMetaInfo.pProgram = tsMetaInfo.pProgram = twnPlaybackMetadataInfo.pProgram = irPlaybackMetadataInfo.pProgram = tmPlaybackMetadataInfo.pProgram = &im_rogram;
#endif
#if SXM_USE_WBMD_AUDIO
    irPlaybackMetadataInfo.pWbmdCutInfo = tmPlaybackMetadataInfo.pWbmdCutInfo
        = twnPlaybackMetadataInfo.pWbmdCutInfo = tsMetaInfo.pWbmdCutInfo = csMetaInfo.pWbmdCutInfo = &wcut;
    irPlaybackMetadataInfo.pWbmdProgInfo = tmPlaybackMetadataInfo.pWbmdProgInfo
        = twnPlaybackMetadataInfo.pWbmdProgInfo = tsMetaInfo.pWbmdProgInfo = csMetaInfo.pWbmdProgInfo = &wprogram;
    irPlaybackMetadataInfo.pWbmdSegInfo = tmPlaybackMetadataInfo.pWbmdSegInfo
        = twnPlaybackMetadataInfo.pWbmdSegInfo = tsMetaInfo.pWbmdSegInfo = csMetaInfo.pWbmdSegInfo = &wsegment;
#endif

    if (type == SXM_AUDIO_CALLBACK_INSTANT_REPLAY) {

        callbackType = GET_IR_CALLBACK_TYPE(param);
        callbackDetail = GET_IR_CALLBACK_DETAIL(param);

        switch (callbackType) {
            case IR_LIST_NEW_ENTRY_ADDED:
                irlistentrycount = (uint)callbackDetail;
                if (ircallbackdispon) {
                    cli_printf("IR: Callback IR_LIST_NEW_ENTRY_ADDED Entry count = %d", irlistentrycount);
                }
                break;
            case IR_LIST_ONE_OR_MORE_OLD_ENTRY_REMOVED:
                irlistentrycount = (uint)callbackDetail;
                if (ircallbackdispon) {
                    cli_printf("IR: Callback IR_LIST_ONE_OR_MORE_OLD_ENTRY_REMOVED Entry count = %d", irlistentrycount);
                }
                break;
            case IR_LIST_NEW_ENTRY_UPDATED:
                if (ircallbackdispon) {
                    cli_printf("IR: Callback IR_LIST_NEW_ENTRY_UPDATED");
                }
                break;
            case IR_LIST_OLDEST_ENTRY_UPDATED:
                if (ircallbackdispon) {
                    cli_printf("IR: Callback IR_LIST_OLDEST_ENTRY_UPDATED");
                }
                break;
            case IR_CH_CHANGE_LIST_FLUSHED:
                listDisplayNeeded = 0;
                irlistentrycount = (uint)callbackDetail;
                cli_printf("IR: Callback IR_CH_CHANGE_LIST_FLUSHED");
                break;
            case IR_PLAYBACK_METADATA:
                cli_printf("IR: Callback IR_PLAYBACK_METADATA");

                if (sxm_ir_extract_cur_playback_meta_info(&irPlaybackMetadataInfo) == SXM_E_OK) {
                    show_track_id_status(&irPlaybackMetadataInfo.is);
                    show_channel(sxm_sxi_chno_to_sid(irPlaybackMetadataInfo.c.id), &irPlaybackMetadataInfo.c);
                    show_pad(sxm_sxi_chno_to_sid(irPlaybackMetadataInfo.c.id), &irPlaybackMetadataInfo.p);
#if SXM_USE_WBMD_AUDIO
                    show_cut_object(irPlaybackMetadataInfo.pWbmdCutInfo);
                    show_seg_object(irPlaybackMetadataInfo.pWbmdSegInfo);
                    show_pg_object(irPlaybackMetadataInfo.pWbmdProgInfo);
#endif
                } else {
                    cli_printf("IR: Unable to extract playback track metadata.");
                }
                break;
            case IR_PLAYBACK_INFO:
                if (irplayinfodispon) {
                    cli_printf("IR: Callback IR_PLAYBACK_INFO");
                    if (sxm_ir_extract_cur_playback_progress_info(&irProgInfo) == SXM_E_OK) {
                        show_replay(irPlaybackMetadataInfo.c.id, &irProgInfo.r);
                    } else {
                        cli_printf("IR: Unable to extract playback progress info.");
                    }
                }
                break;
            case IR_OPERATION_SUCCESS:
                cli_printf("IR: Callback IR_OPERATION_SUCCESS Detail: %s", audio_ir_callback_detail_to_string((uint)callbackDetail));
                break;
            case IR_OPERATION_FAIL:
                cli_printf("IR: Callback IR_OPERATION_FAIL Detail: %s", audio_ir_callback_detail_to_string((uint)callbackDetail));
                break;
            case IR_SERVICE_STOPPED:
                cli_printf("IR: Callback IR_SERVICE_STOPPED");
                break;
            default:
                cli_printf("IR: ERROR invalid service callback argument...");
                listDisplayNeeded = 0;
                break;
        }

        /* display ir list if needed */
        if (listDisplayNeeded && irlisdispon) {
            audio_display_ir_list();
        }
        return;
    }

    if (type == SXM_AUDIO_CALLBACK_GAME_ZONE) {

        BOOL displayCompleteList = FALSE;

        switch (GET_GZ_CALLBACK_TYPE(param)) {
            case GZ_ENTRY_ADDED:
                if (gzcallbackdispon) {
                    cli_printf("GZ: Callback GZ_ENTRY_ADDED");
                }
                break;
            case GZ_ENTRY_REMOVED:
                if (gzcallbackdispon) {
                    cli_printf("GZ: Callback GZ_ENTRY_REMOVED");
                }
                break;
            case GZ_SPORTS_LEAGUE_INFO_UPDATE_OTA:
                cli_printf("GZ: GZ_SPORTS_LEAGUE_INFO_UPDATE_OTA");
                displayCompleteList = TRUE;
                break;
            case GZ_SPORTS_TEAM_INFO_UPDATE_OTA:
                cli_printf("GZ: GZ_SPORTS_TEAM_INFO_UPDATE_OTA");
                displayCompleteList = TRUE;
                break;
            case GZ_SERVICE_STOPPED:
                cli_printf("GZ: Callback GZ_SERVICE_STOPPED");
                break;
            default:
                cli_printf("GZ: ERROR invalid service callback argument...");
                return;
        }

        /* if list was updated display complete list otherwise just the league which changed */
        if (displayCompleteList && gzlistdispon) {
            audio_display_gz_list();
        } else {
            if (gzlistdispon) {
                INT32 ix = (INT32)GET_GZ_LEAGUE_ID(param);
                audio_display_gz_league(ix);
            }
        }

        return;
    }

    if (type == SXM_AUDIO_CALLBACK_TUNE_SCAN) {

        callbackType = GET_TS_CALLBACK_TYPE(param);
        callbackDetail = GET_TS_CALLBACK_DETAIL(param);
        callbackSidCh = GET_TS_CALLBACK_SID_CH(param);

        switch (callbackType) {
            case TS_SERVICE_CONFIG_SUCCESS:
                cli_printf("TS: Callback TS_SERVICE_CONFIG_SUCCESS");
                break;
            case TS_SERVICE_CONFIG_FAIL:
                cli_printf("TS: Callback TS_SERVICE_CONFIG_FAIL. Detail: %s", audio_ts_callback_detail_to_string(callbackDetail));
                break;
            case TS_OPERATION_REQ_SUCCESS:
                cli_printf("TS: Callback TS_OPERATION_REQ_SUCCESS Detail: %s", audio_ts_callback_detail_to_string(callbackDetail));
                if (callbackDetail == TS_START_SUCCESS) {
                    cli_printf("TS: Tune Scan started on sid: %d", callbackSidCh);
                }
                break;
            case TS_OPERATION_REQ_FAIL:
                cli_printf("TS: Callback TS_OPERATION_REQ_FAIL Detail: %s", audio_ts_callback_detail_to_string(callbackDetail));
                break;
            case TS_TRACK_METADATA_AVAILABLE:
                if (sxm_ts_extract_cur_track_meta_info(&tsMetaInfo)== SXM_E_OK) {
                    cli_printf("TS: Callback TS_TRACK_METADATA_AVAILABLE for sid %d channel: %d", callbackSidCh, tsMetaInfo.c.id);
                    show_pad(sxm_sxi_chno_to_sid(tsMetaInfo.c.id), &tsMetaInfo.p);
#if SXM_USE_WBMD_AUDIO
                    show_cut_object(tsMetaInfo.pWbmdCutInfo);
                    show_seg_object(tsMetaInfo.pWbmdSegInfo);
                    show_pg_object(tsMetaInfo.pWbmdProgInfo);
#endif
                } else {
                    cli_printf("TS: Callback TS_TRACK_METADATA_AVAILABLE extracting error");
                }
                break;
            case TS_TRACK_COUNT_AVAILABLE:
                cli_printf("TS: Callback TS_NEW_TRACK_COUNT_AVAILABLE: count = %d", callbackDetail);
                break;
            case TS_ABORTED_BY_MODULE:
                cli_printf("TS: Callback TS_ABORTED_BY_MODULE");
                break;
            case TS_SERVICE_STOPPED:
                cli_printf("TS: Callback TS_SERVICE_STOPPED");
                break;
            default:
                cli_printf("TS: ERROR invalid service callback argument...");
                break;
        }

        return;
    }

    if (type == SXM_AUDIO_CALLBACK_CHANNEL_SCAN) {

        callbackType = GET_CS_CALLBACK_TYPE(param);
        callbackDetail = GET_CS_CALLBACK_DETAIL(param);
        callbackSidCh = GET_CS_CALLBACK_SID_CH(param);

        switch (callbackType) {
            case CS_OPERATION_REQ_SUCCESS:
                cli_printf("CS: Callback CS_OPERATION_REQ_SUCCESS Detail: %s", audio_cs_callback_detail_to_string(callbackDetail));
                if (callbackDetail == CS_START_SUCCESS) {
                    cli_printf("CS: Channel Scan started on sid: %d", callbackSidCh);
                }
                break;
            case CS_OPERATION_REQ_FAIL:
                cli_printf("CS: Callback CS_OPERATION_REQ_FAIL Detail: %s", audio_cs_callback_detail_to_string(callbackDetail));
                break;
            case CS_NO_SCAN_CONTENT_AVAILABLE:
                cli_printf("CS: Callback CS_NO_SCAN_CONTENT_AVAILABLE");
                break;
            case CS_TRACK_METADATA_AVAILABLE:
                if (sxm_cs_extract_cur_track_meta_info(&csMetaInfo)== SXM_E_OK) {
                    cli_printf("CS: Callback CS_TRACK_METADATA_AVAILABLE for channel: %d", csMetaInfo.cb.id);
                    show_pad(sxm_sxi_chno_to_sid(csMetaInfo.cb.id), &csMetaInfo.p);
#if SXM_USE_WBMD_AUDIO
                    show_cut_object(csMetaInfo.pWbmdCutInfo);
                    show_seg_object(csMetaInfo.pWbmdSegInfo);
                    show_pg_object(csMetaInfo.pWbmdProgInfo);
#endif
                } else {
                    cli_printf("CS: Callback CS_TRACK_METADATA_AVAILABLE extracting error");
                }
                break;
            case CS_ABORTED_BY_MODULE:
                cli_printf("CS: Callback CS_ABORTED_BY_MODULE");
                break;
            case CS_SERVICE_STOPPED:
                cli_printf("CS: Callback CS_SERVICE_STOPPED");
                break;
            default:
                cli_printf("CS: ERROR invalid service callback argument...");
                break;
        }

        return;
    }

    if (type == SXM_AUDIO_CALLBACK_TRAFF_AND_WEATHER) {

        callbackType = GET_TWN_CALLBACK_TYPE(param);
        callbackDetail = GET_TWN_CALLBACK_DETAIL(param);

        switch (callbackType) {
            case TWN_SERVICE_CONFIG_SUCCESS:
                cli_printf("TWN: Callback TWN_SERVICE_CONFIG_SUCCESS");
                break;
            case TWN_SERVICE_CONFIG_FAIL:
                cli_printf("TWN: Callback TWN_SERVICE_CONFIG_FAIL Detail: %s", audio_twn_callback_detail_to_string(callbackDetail));
                break;
            case TWN_OPERATION_REQ_SUCCESS:
                cli_printf("TWN: Callback TWN_OPERATION_REQ_SUCCESS Detail: %s", audio_twn_callback_detail_to_string(callbackDetail));
                break;
            case TWN_OPERATION_REQ_FAIL:
                cli_printf("TWN: Callback TWN_OPERATION_REQ_FAIL Detail: %s", audio_twn_callback_detail_to_string(callbackDetail));
                break;
            case TWN_PLAYBACK_INFO:
                if (twnplayinfodispon) {
                    cli_printf("TWN: Callback TWN_PLAYBACK_INFO");
                    if (sxm_twn_extract_cur_playback_progress_info(&twnProgInfo) == SXM_E_OK) {
                        show_replay(twnPlaybackMetadataInfo.c.id, &twnProgInfo.r);
                    } else {
                        cli_printf("TWN: Unable to extrack playback progress info.");
                    }
                }
                break;
            case TWN_PLAYBACK_METADATA:
                cli_printf("TWN: Callback TWN_PLAYBACK_METADATA");
                /* get metadata and display it */
                if (sxm_twn_extract_cur_playback_meta_info(&twnPlaybackMetadataInfo) == SXM_E_OK) {
                    show_track_id_status(&twnPlaybackMetadataInfo.is);
                    show_channel(sxm_sxi_chno_to_sid(twnPlaybackMetadataInfo.c.id), &twnPlaybackMetadataInfo.c);
                    show_pad(sxm_sxi_chno_to_sid(twnPlaybackMetadataInfo.c.id), &twnPlaybackMetadataInfo.p);
#if SXM_USE_WBMD_AUDIO
                    show_cut_object(twnPlaybackMetadataInfo.pWbmdCutInfo);
                    show_seg_object(twnPlaybackMetadataInfo.pWbmdSegInfo);
                    show_pg_object(twnPlaybackMetadataInfo.pWbmdProgInfo);
#endif
                } else {
                    cli_printf("TWN: Unable to extract playback track metadata.");
                }
                break;
            case TWN_BULLETIN_STATUS_UPDATE:
                if (sxm_twn_extract_bulletin_status(&status) == SXM_E_OK) {
                    cli_printf("TWN: Callback TWN_BULLETIN_STATUS_UPDATE");
                    cli_printf("TWN bulletin status: %s", audio_twn_bulletin_status_to_string(status));

                } else {
                    cli_printf("TWN: Unable to extract bulletin status.");
                }
                break;
            case TWN_BULLETIN_MODE_EXITED:
                cli_printf("TWN: Callback TWN_BULLETIN_MODE_EXITED");
                break;
            case TWN_TRAFFIC_AND_WETHER_TABLES_OTA_UPDATE:
                cli_printf("TWN: Callback TWN_TRAFFIC_AND_WETHER_TABLES_OTA_UPDATE");
                break;
            case TWN_SERVICE_STOPPED:
                cli_printf("TWN: Callback TWN_SERVICE_STOPPED");
                break;
            default:
                cli_printf("TWN: ERROR invalid service callback argument...");
                break;
        }

        return;
    }

    if (type == SXM_AUDIO_CALLBACK_TUNE_MIX) {

        callbackType = GET_TM_CALLBACK_TYPE(param);
        callbackDetail = GET_TM_CALLBACK_DETAIL(param);

        switch (callbackType) {
            case TM_LIST_NEW_ENTRY_ADDED:
                irlistentrycount = callbackDetail;
                cli_printf("TM: Callback TM_LIST_NEW_ENTRY_ADDED Entry count = %d", irlistentrycount);
                break;
            case TM_LIST_ONE_OR_MORE_OLD_ENTRY_REMOVED:
                irlistentrycount = callbackDetail;
                cli_printf("TM: Callback TM_LIST_ONE_OR_MORE_OLD_ENTRY_REMOVED Entry count = %d", irlistentrycount);
                break;
            case TM_LIST_NEW_ENTRY_UPDATED:
                if (ircallbackdispon) {
                    cli_printf("TM: Callback TM_LIST_NEW_ENTRY_UPDATED");
                }
                break;
            case TM_LIST_OLDEST_ENTRY_UPDATED:
                if (ircallbackdispon) {
                    cli_printf("TM: Callback TM_LIST_OLDEST_ENTRY_UPDATED");
                }
                break;
            case TM_IR_LIST_FLUSHED:
                listDisplayNeeded = 0;
                cli_printf("TM: Callback TM_IR_LIST_FLUSHED");
                break;
            case TM_PLAYBACK_METADATA:
                cli_printf("TM: Callback TM_PLAYBACK_METADATA");
                /* get metadata and display it */
                if (sxm_tm_extract_cur_playback_meta_info(&tmPlaybackMetadataInfo) == SXM_E_OK) {
                    show_track_id_status(&tmPlaybackMetadataInfo.is);
                    show_channel(0xffff, &tmPlaybackMetadataInfo.c);
                    show_pad(0xffff, &tmPlaybackMetadataInfo.p);
#if SXM_USE_WBMD_AUDIO
                    show_cut_object(tmPlaybackMetadataInfo.pWbmdCutInfo);
                    show_seg_object(tmPlaybackMetadataInfo.pWbmdSegInfo);
                    show_pg_object(tmPlaybackMetadataInfo.pWbmdProgInfo);
#endif

                    /* also check if copy of local channel info is correct */
                    cli_printf("TM: Locally to TM service channel info");
                    if (sxm_tm_extract_cur_tm_channel(&tmChannel) == SXM_E_OK) {
                        show_channel(0xffff, &tmChannel.irChannelObj.channel);
                    } else {
                        cli_printf("TM: Error unable to extract channel info using sxm_tm_extract_cur_tm_channel");
                    }

                } else {
                    cli_printf("TM: Unable to extract playback track metadata.");
                }
                break;
            case TM_PLAYBACK_INFO:
                if (tmirplayinfodispon) {
                    cli_printf("TM: Callback TM_PLAYBACK_INFO");
                    if (sxm_tm_extract_cur_playback_progress_info(&tmProgInfo) == SXM_E_OK) {
                        show_replay(irPlaybackMetadataInfo.c.id, &tmProgInfo.r);
                    } else {
                        cli_printf("TM: Unable to extract playback progress info.");
                    }
                }
                break;
            case TM_MODE_SUSPENDED_CH_UNAVAILABLE:
                cli_printf("TM: Callback module in tune mix suspended mode channel unavailable.");
                break;
            case TM_OPERATION_SUCCESS:
                if (callbackDetail == TM_CHANNEL_SELECT_SUCCESS) {
                    cli_printf("TM: Callback TM_OPERATION_SUCCESS Detail: %s Secondary Id: %d", audio_tm_callback_detail_to_string(callbackDetail),
                            GET_TM_CALLBACK_SID_CH(param));
                } else {
                    cli_printf("TM: Callback TM_OPERATION_SUCCESS Detail: %s", audio_tm_callback_detail_to_string(callbackDetail));
                
                    
                    switch(callbackDetail) {
                        case TM_PLAY_SUCCESS:
                        case TM_PAUSE_SUCCESS: 
                        case TM_NEXT_SUCCESS: 
                        case TM_PREV_SUCCESS: 
                        case TM_JUMP_TO_START_SUCCESS: 
                        case TM_JUMP_TO_PLAYBACK_ID_SUCCESS: 
                        case TM_JUMP_TO_TIME_OFFSET_SUCCESS: 
                        case TM_JUMP_NEXT_RESUME_SUCCESS: 
                        case TM_JUMP_PREV_RESUME_SUCCESS:
                        case TM_JUMP_TO_START_RESUME_SUCCESS:
                        case TM_JUMP_TO_PLAYBACK_ID_RESUME_SUCCESS: 
                        case TM_JUMP_TO_TIME_OFFSET_RESUME_SUCCESS:
#if SXM_USE_WBMD_AUDIO
                        case TM_JUMP_TO_MREF_SUCCESS:
                        case TM_JUMP_TO_MREF_RESUME_SUCCESS:
#endif
                            /* get metadata and display it */
                            if (sxm_tm_extract_cur_playback_meta_info(&tmPlaybackMetadataInfo) == SXM_E_OK) {
                                show_track_id_status(&tmPlaybackMetadataInfo.is);
                                show_channel(0xffff, &tmPlaybackMetadataInfo.c);
                                show_pad(0xffff, &tmPlaybackMetadataInfo.p);

                                /* also check if copy of local channel info is correct */
                                cli_printf("TM: Locally to TM service channel info");
                                if (sxm_tm_extract_cur_tm_channel(&tmChannel) == SXM_E_OK) {
                                    show_channel(0xffff, &tmChannel.irChannelObj.channel);
                                } else {
                                    cli_printf("TM: Error unable to extract channel info using sxm_tm_extract_cur_tm_channel");
                                }

                            } else {
                                cli_printf("TM: Unable to extract playback track metadata.");
                            }

                            break;
                        default:
                            break;
                    }                
                }
                break;
            case TM_OPERATION_FAIL:
                cli_printf("TM: Callback TM_OPERATION_FAIL Detail: %s", audio_tm_callback_detail_to_string(callbackDetail));
                break;
            case TM_SERVICE_STOPPED:
                cli_printf("TM: Callback TM_SERVICE_STOPPED");
                break;
            default:
                cli_printf("TM: ERROR invalid service callback argument...");
                listDisplayNeeded = 0;
                break;
        }

        return;
    }

    if (type == SXM_AUDIO_CALLBACK_SPORTS_FLASH) {

        callbackType = GET_SF_CALLBACK_TYPE(param);
        callbackDetail = GET_SF_CALLBACK_DETAIL(param);

        switch (callbackType) {
            case SF_SERVICE_CONFIG_SUCCESS:
                cli_printf("SF: Callback SF_SERVICE_CONFIG_SUCCESS");
                break;
            case SF_SERVICE_CONFIG_FAIL:
                cli_printf("SF: Callback SF_SERVICE_CONFIG_FAIL Detail: %s", audio_sf_callback_detail_to_string(callbackDetail));
                break;
            case SF_OPERATION_REQ_SUCCESS:
                cli_printf("SF: Callback SF_OPERATION_REQ_SUCCESS Detail: %s", audio_sf_callback_detail_to_string(callbackDetail));
                break;
            case SF_OPERATION_REQ_FAIL:
                cli_printf("SF: Callback SF_OPERATION_REQ_FAIL Detail: %s", audio_sf_callback_detail_to_string(callbackDetail));
                break;
            case SF_PLAYBACK_INFO:
                if (sfnplayinfodispon) {
                    cli_printf("SF: Callback SF_PLAYBACK_INFO");
                }
                break;
            case SF_PLAYBACK_METADATA:
                if (sfcallbackdispon) {
                    cli_printf("SF: Callback SF_PLAYBACK_METADATA");
                }
                break;
            case SF_SPORTS_FLASH_EVENT_ADDED:
                cli_printf("SF: Callback SF_SPORTS_FLASH_EVENT_ADDED");
                break;
            case SF_SPORTS_FLASH_EVENT_REMOVED:
                cli_printf("SF: Callback SF_SPORTS_FLASH_EVENT_REMOVED");
                break;
            case SF_SPORTS_FLASH_EVENT_PLAYED:
                cli_printf("SF: Callback SF_SPORTS_FLASH_EVENT_PLAYED");
                break;
            case SF_SPORTS_FLASH_PLAYBACK_MODE_EXITED:
                cli_printf("SF: Callback SF_SPORTS_FLASH_PLAYBACK_MODE_EXITED");
                break;
            case SF_SPORTS_LEAGUE_TABLES_OTA_UPDATE:
                cli_printf("SF: Callback SF_SPORTS_LEAGUE_TABLES_OTA_UPDATE");
                break;
           case SF_SPORTS_TEAM_TABLES_OTA_UPDATE:
                cli_printf("SF: Callback SF_SPORTS_TEAM_TABLES_OTA_UPDATE");
                break;
           case SF_ENTRY_ADDED:
                //cli_printf("SF: Callback SF_ENTRY_ADDED");
                //audio_display_sf_list();
                break;
           case SF_ENTRY_REMOVED:
                //cli_printf("SF: Callback SF_ENTRY_REMOVED");
                //audio_display_sf_list();
                break;
            case SF_SERVICE_STOPPED:
                cli_printf("SF: Callback SF_SERVICE_STOPPED");
                break;
            default:
                cli_printf("SF: ERROR invalid service callback argument...");
                break;
        }
        return;
    }

    if (type == SXM_AUDIO_CALLBACK_AUDIO_TUNE) {

        callbackType = GET_ATU_CALLBACK_TYPE(param);
        callbackDetail = GET_ATU_CALLBACK_DETAIL(param);
        callbackSidCh = GET_ATU_CALLBACK_VALUE(param);

        switch (callbackType) {
            case ATU_OPERATION_SUCCESS:
                switch (callbackDetail) {
                    case ATU_CHANNEL_SELECT_SUCCESS:
                    {
                        SXMAudioSoundObject atu_sound;
                        cli_printf("ATU: Callback ATU_OPERATION_SUCCESS, detail: %s, sid = %d",
                                   audio_atu_detail_to_string(callbackDetail), callbackSidCh);

                        if (SXM_E_OK == (rc = sxm_audio_get_sound(&atu_sound)) && SXI_UNMUTE != atu_sound.mute) {
                            atu_sound.mute = SXI_UNMUTE;
                            if (SXM_E_OK == (rc = sxm_audio_set_sound(&atu_sound))) {
                                cli_printf("Audio unmuted");
                            }
                        }

                        if (SXM_E_OK != rc) {
                            cli_printf("Audio unmute error: %d", rc);
                        }
                    }
                    break;
                    default:
                        cli_printf("ATU: Callback ATU_OPERATION_SUCCESS, detail: %s",
                                   audio_atu_detail_to_string(callbackDetail));
                        break;
                }
                break;
            case ATU_OPERATION_FAIL:
                switch (callbackDetail) {
                    case ATU_CHANNEL_SELECT_FAIL:
                        cli_printf("ATU: Callback ATU_OPERATION_FAIL, detail: %s, reason = %d, %s",
                                   audio_atu_detail_to_string(callbackDetail),
                                   callbackSidCh, audio_indication_code_to_string(callbackSidCh));
                        break;
                    default:
                        cli_printf("ATU: Callback ATU_OPERATION_FAIL, detail: %s",
                                   audio_atu_detail_to_string(callbackDetail));
                        break;
                }
                break;
            default:
                cli_printf("ATU: ERROR invalid service callback argument...");
                break;
        }
        return;
    }

    if (type == SXM_AUDIO_CALLBACK_SEEK) {
        callbackType = GET_SEEK_CALLBACK_TYPE(param);
        callbackDetail = GET_SEEK_CALLBACK_DETAIL(param);
        callbackSidCh = GET_SEEK_CALLBACK_VALUE(param);

        switch (callbackType) {
            case SEEK_MATCH_FOUND:
                cli_printf("SEEK: Callback SEEK_MATCH_FOUND, detail: %s, match id = %u", audio_seek_detail_to_string(callbackDetail), callbackSidCh);
                break;
            case SEEK_MATCH_UPDATED:
                cli_printf("SEEK: Callback SEEK_MATCH_UPDATED, detail: %s, match id = %u", audio_seek_detail_to_string(callbackDetail), callbackSidCh);
                break;
            case SEEK_MATCH_EXPIRED:
                cli_printf("SEEK: Callback SEEK_MATCH_EXPIRED, detail: %s, match id = %u", audio_seek_detail_to_string(callbackDetail), callbackSidCh);
                break;
            case SEEK_MATCHES_GROUP_REMOVED:
                if (callbackDetail == SEEK_DETAIL_GROUP_ALL) {
                    cli_printf("SEEK: Callback SEEK_MATCHES_GROUP_REMOVED, detail: %s", audio_seek_detail_to_string(callbackDetail));
                } else {
                    cli_printf("SEEK: Callback SEEK_MATCHES_GROUP_REMOVED, detail: %s, monitor id = %u", audio_seek_detail_to_string(callbackDetail), callbackSidCh);
                }
                break;
            case SEEK_SERVICE_STOPPED:
                cli_printf("SEEK: Callback SEEK_SERVICE_STOPPED");
                break;
            default:
                cli_printf("SEEK: ERROR unexpected service callback argument %u", callbackType);
                break;
        }
        return;
    }

    if (type == SXM_AUDIO_CALLBACK_AUDIO_MODE_TRACKER) {

        callbackType = GET_AMT_CALLBACK_TYPE(param);
        callbackDetail = GET_AMT_CALLBACK_DETAIL(param);
        
        switch (callbackType) {
            case AMT_LIVE_MODE_ENTERED:
                cli_printf("AMT: Callback AMT_LIVE_MODE_ENTERED");
                break;
            case AMT_LIVE_MODE_EXITED:
                cli_printf("AMT: Callback AMT_LIVE_MODE_EXITED");
                break;
            case AMT_IR_MODE_ENTERED:
                cli_printf("AMT: Callback AMT_IR_MODE_ENTERED");
                break;
            case AMT_IR_MODE_EXITED:
                cli_printf("AMT: Callback AMT_IR_MODE_EXITED");
                break;
            case AMT_TM_MODE_ENTERED:
                cli_printf("AMT: Callback AMT_TM_MODE_ENTERED");
                break;
            case AMT_TM_MODE_EXITED:
                cli_printf("AMT: Callback AMT_TM_MODE_EXITED");
                break;
            case AMT_SF_MODE_ENTERED:
                cli_printf("AMT: Callback AMT_SF_MODE_ENTERED");
                break;
            case AMT_SF_MODE_EXITED:
                cli_printf("AMT: Callback AMT_SF_MODE_EXITED");
                break;
            case AMT_TWN_MODE_ENTERED:
                cli_printf("AMT: Callback AMT_TWN_MODE_ENTERED");
                break;
            case AMT_TWN_MODE_EXITED:
                cli_printf("AMT: Callback AMT_TWN_MODE_EXITED");
                break;
            case AMT_TS_MODE_ENTERED:
                cli_printf("AMT: Callback AMT_TS_MODE_ENTERED");
                break;
            case AMT_TS_MODE_EXITED:
                cli_printf("AMT: Callback AMT_TS_MODE_EXITED");
                break;
            case AMT_CS_MODE_ENTERED:
                cli_printf("AMT: Callback AMT_CS_MODE_ENTERED");
                break;
            case AMT_CS_MODE_EXITED:
                cli_printf("AMT: Callback AMT_CS_MODE_EXITED");
                break;
            default:
                cli_printf("AMT: ERROR invalid service callback argument...");
                break;
        }
        return;
    }

    if (type == SXM_AUDIO_CALLBACK_HOST_AUDIO_PLAYBACK)
    {
        handle_hap_callback(param);
        return;
    }

    if (param >= 384)
        return;

    //  only process the current channel
    if (type != SXM_AUDIO_CALLBACK_CURRENT)
        return;

    // Do not extract content if audio is stopping
    rc = sxm_audio_status(&audioStatus);
    if (rc == SXM_E_OK) {
        if (audioStatus.service == SXM_SERVICE_STOPPING)
            return;
    } else {
        cli_sdk_error("audio status error", rc);
        return;
    }

    memset(&content, 0, sizeof(content));

    if (param != gTunedSID || svc_needed != 0) {
        //  channel change -- request everything, including logos

        // display channel change message only when channel change took place
        if (lastTunedChannel != param) {
            cli_printf("***changed channel: %u Sid: %u", sxm_sxi_sid_to_chno((ushort)param), param);
            lastTunedChannel = param;
        }
        /* set up data storage */
#if SXM_USE_IGS
        content.channel.logo = &im_logo;
        content.channel.background = &im_background;
#endif
#if SXM_USE_PIX
        content.pix = &im_pix;
#endif
#if SXM_USE_EPG
        content.program = &epg_program;
#endif
        series = program = 0;
        if (svc_available != 7)
            svc_needed = 7;
        else
            svc_needed = 0;
        full = 1;
    } else {
        // only get album art and EPG
#if SXM_USE_PIX
        if (lastpad == -1)
            content.pix = &im_pix;
#endif
#if SXM_USE_EPG
        content.program = &epg_program;
#endif
    }

#if (SXM_USE_WBMD && SXM_USE_WBMD_AUDIO)
    if (curAudioStartMode == LEGACY || curAudioStartMode == RETROFIT) {
        rc = sxm_audio_extract_content((ushort)param, &content);
    }

    if (curAudioStartMode == WBMD) {
        rc = sxm_audio_extract_content_wbmd((ushort)param, &content_wbmd, TRUE, SXM_CCLOGO_BCKGND_LIGHT);
    }
#else
    rc = sxm_audio_extract_content((ushort)param, &content);
#endif

    if (rc != SXM_E_OK) {
        cli_sdk_error("callback content error", rc);
        return;
    }

#if SXM_USE_PIX
    if (content.pix) {
        lastpad = (int)content.pad.pid;
    } else
#endif
    {
        if (lastpad != (int)content.pad.pid)
        lastpad = -1;
    }

    try_value = content.updated & content.valid;

    //  Start by showing the channel on the display

    if (try_value & SXM_AUDIO_CONTENT_CHANNEL)
        show_channel(param, &content.channel.channel);

    if (!full) {
        if (try_value & SXM_AUDIO_CONTENT_PAD) {
            show_pad((ushort)param, &content.pad);
        }
        if (try_value & SXM_AUDIO_CONTENT_LAPAD) {
            show_lapad((ushort)param, &content.lapad);
        }
    }

#if SXM_USE_EPG == 1
    if (content.program && (content.valid & SXM_AUDIO_CONTENT_EPG))
        if (epg_program.series_id != series || epg_program.program_id != program) {
            show_epg(content.program);
            series = epg_program.series_id;
            program = epg_program.program_id;
        }
#endif
    gTunedSID = param;
}

static void audio_display_ir_list(void) {

    uint actCount, i;
    uint irListEntryCount = sxm_ir_get_list_entry_count();

    /* make sure have list to display */
    if (irListEntryCount != 0) {
#if SXM_USE_IGS
        /* set up storage for logo and background info */
        irChannelInfo.irChannelObj.logo = &logo;
        irChannelInfo.irChannelObj.background = &background;
#endif
        /* get channel info */
        if (sxm_ir_extract_ir_channel(&irChannelInfo) == SXM_E_OK) {

            if ((pIrEntryList = (IR_STORED_TRACK_INFO_STRUCT *) sxe_malloc(sizeof(IR_STORED_TRACK_INFO_STRUCT) * irListEntryCount)) != NULL) {

                /* get ir list */
                if (sxm_ir_extract_ir_list(pIrEntryList, OLDEST, 0, PLAYBACK_ID_NOT_USED, irListEntryCount, &actCount) == SXM_E_OK) {
                    /* display channel */
                    show_channel(sxm_sxi_chno_to_sid(irChannelInfo.irChannelObj.channel.id), &irChannelInfo.irChannelObj.channel);
                    /* display list */
                    for (i = 0; i < actCount; i++) {
                        UINT16 sid = sxm_sxi_chno_to_sid(irChannelInfo.irChannelObj.channel.id);

                        cli_printf("***********************************");
                        cli_printf("IR: entry %d: Duration = %d Playback Id: %d", i, pIrEntryList[i].rd.duration, pIrEntryList[i].ris.id);
                        show_pad(sid, &pIrEntryList[i].rp);
#if SXM_USE_WBMD_IR
                        show_cut_object(&(pIrEntryList[i].wbmdCutInfo));
                        show_seg_object(&(pIrEntryList[i].wbmdSegInfo));
                        show_pg_object(&(pIrEntryList[i].wbmdProgInfo));
#endif
                        cli_printf("***********************************");
                    }
                } else {
                    cli_printf("IR: ERROR! unable to extract entries from IR list.");
                }
                                    
                /* free list memory after displaying the list */
                sxe_free(pIrEntryList);

            } else {
                cli_printf("IR: ERROR! CLI unable to allocate memory for IR list.");
            }

        } else {
            cli_printf("IR: ERROR! unable to extract channel info.");
        }

    } else {
        cli_printf("IR: IR list empty.");
    }
}

static void audio_display_tm_ir_list(void) {

    uint actCount, i;
    uint tmIrListEntryCount = sxm_tm_get_list_entry_count();

    /* make sure have list to display */
    if (tmIrListEntryCount != 0) {

        if ((pIrEntryList = (IR_STORED_TRACK_INFO_STRUCT *) sxe_malloc(sizeof(IR_STORED_TRACK_INFO_STRUCT) * tmIrListEntryCount)) != NULL) {

            /* get ir list */
            if (sxm_tm_extract_ir_list(pIrEntryList, OLDEST, 0, PLAYBACK_ID_NOT_USED, tmIrListEntryCount, &actCount) == SXM_E_OK) {

                /* display list */
                for (i = 0; i < actCount; i++) {
                    cli_printf("TM: entry %d: Duration = %d Playback Id: %d", i, pIrEntryList[i].rd.duration, pIrEntryList[i].ris.id);
                    show_pad(sxm_sxi_chno_to_sid(pIrEntryList[i].chNum), &pIrEntryList[i].rp);
#if SXM_USE_WBMD_IR
                    show_cut_object(&(pIrEntryList[i].wbmdCutInfo));
                    show_seg_object(&(pIrEntryList[i].wbmdSegInfo));
                    show_pg_object(&(pIrEntryList[i].wbmdProgInfo));
#endif
                }
            } else {
                cli_printf("TM: ERROR! unable to extract entries from IR list.");
            }
            
            /* free list memory after displaying the list */
            sxe_free(pIrEntryList);

        } else {
            cli_printf("TM: ERROR! CLI unable to allocate memory for IR list.");
        }

    } else {
        cli_printf("TM: IR list empty.");
    }
}

static void audio_display_gz_league(INT32 i) {
    uint j, actCnt, actCnt1, leagueCount, gameCount;
    SXMTeam teamInfo0, teamInfo1;

    if (sxm_gz_begin() != SXM_E_OK) {
        cli_printf("GZ: ERROR sxm_gz_begin() returned error");
        return;
    }
    if (sxm_gz_extract_league_count(&leagueCount) != SXM_E_OK) {
        printf("GZ: ERROR unable to extract league count\n");
        sxm_gz_end();
        return;
    }

    if (sxm_gz_extract_league_list(leagueInfoList, leagueCount, &actCnt) != SXM_E_OK) {
        printf("GZ: ERROR unable to extract leagues list\n");
        sxm_gz_end();
        return;
    }
    if (sxm_gz_end() != SXM_E_OK) {
        cli_printf("GZ: ERROR sxm_gz_end() returned error");
        return;
    }

    cli_printf("%d %s %s", leagueInfoList[i].league.id, leagueInfoList[i].league.ln, leagueInfoList[i].league.sn);

    if (sxm_gz_extract_game_count(i, &gameCount) != SXM_E_OK) {
        printf("GZ: ERROR unable to extract games count\n");
        return;
    }

    /* get game list */
    if (sxm_gz_extract_game_list(i, gameInfoList, gameCount, &actCnt1) != SXM_E_OK) {
            printf("GZ: ERROR unable to extract games list\n");
            return;
    }

    if (sxm_gz_begin() != SXM_E_OK) {
        cli_printf("GZ: ERROR sxm_gz_begin() returned error");
        return;
    }
    for (j = 0; j < actCnt1; j++) {
        if ((sxm_gz_extract_team_info(gameInfoList[j].sportsTeamBroadcastIds[0], &teamInfo0) == SXM_E_OK) && 
            (sxm_gz_extract_team_info(gameInfoList[j].sportsTeamBroadcastIds[1], &teamInfo1) == SXM_E_OK)) {

            cli_printf("ch = %d sid = %d\nteam0_ln = %s  team0_mn = %s  team0_sn = %s\nteam1_ln = %s  team1_mn = %s  team1_sn = %s\n",
                gameInfoList[j].chanID, gameInfoList[j].sid, teamInfo0.ln, teamInfo0.mn, teamInfo0.sn, teamInfo1.ln, teamInfo1.mn,
                teamInfo1.sn);
        }
    }
    if (sxm_gz_end() != SXM_E_OK) {
        cli_printf("GZ: ERROR sxm_gz_end() returned error");
        return;
    }
}

static void audio_display_gz_list(void) {
    uint i, j, actCnt, actCnt1, leagueCount;

    sxm_gz_end();
    if (sxm_gz_extract_league_count(&leagueCount) != SXM_E_OK) {
        printf("GZ: ERROR unable to extract league count\n");
        sxm_gz_end();
        return;
    }

    /* display list */
    if (sxm_gz_extract_league_list(leagueInfoList, leagueCount, &actCnt) != SXM_E_OK) {
        printf("GZ: ERROR unable to extract leagues list\n");
        sxm_gz_end();
        return;
    }
    sxm_gz_end();

    /* go through each league */
    for (i = 0; i < actCnt; i++) {
        cli_printf("%d %s %s", leagueInfoList[i].league.id, leagueInfoList[i].league.ln, leagueInfoList[i].league.sn);

        /* get game list */
        if (sxm_gz_extract_game_list((INT32)i, gameInfoList, MAX_GZ_GAME_LIST_SIZE, &actCnt1) != SXM_E_OK) {
            printf("GZ: ERROR unable to extract games list\n");
            return;
        }

        for (j = 0; j < actCnt1; j++) {
            cli_printf("ch = %d sid = %d team1 = %d team2 = %d", gameInfoList[j].chanID, gameInfoList[j].sid,
                    gameInfoList[j].sportsTeamBroadcastIds[0], gameInfoList[j].sportsTeamBroadcastIds[1]);
        }
    }
}


static void audio_display_sf_list(void) {
    uint i, j, actCnt, actCnt1, leagueCount;

    if (sxm_sf_begin() != SXM_E_OK) {
        cli_printf("SF: ERROR sxm_sf_begin returned error");
        return;
    }
    if (sxm_sf_extract_sports_league_count(&leagueCount) != SXM_E_OK) {
        printf("SF: ERROR unable to extract league count\n");
        sxm_sf_end();
        return;
    }

    /* display list */
    sxm_sf_extract_league_list(sfLeagueInfoList, leagueCount, &actCnt);
    if (sxm_sf_end() != SXM_E_OK) {
        cli_printf("SF: ERROR sxm_sf_end returned error");
        return;
    }

    /* go through each league */
    for (i = 0; i < actCnt; i++) {
        cli_printf("%d %s %s", sfLeagueInfoList[i].league.id, sfLeagueInfoList[i].league.ln, sfLeagueInfoList[i].league.sn);

        /* get game list */
        sxm_sf_extract_game_list((INT32)i, sfGameInfoList, MAX_SF_GAME_LIST_SIZE, &actCnt1);

        for (j = 0; j < actCnt1; j++) {
            cli_printf("ch = %d sid = %d team1 = %d team2 = %d", sfGameInfoList[j].chanID, sfGameInfoList[j].sid,
                    sfGameInfoList[j].sportsTeamBroadcastIds[0], sfGameInfoList[j].sportsTeamBroadcastIds[1]);
        }
    }

}

static void audio_auth(int t, int i) {
    UNUSED_VAR(i);

    switch(t) {
        case SXM_AUDIO_CALLBACK_IPDEVAUTH:
            if (0 != (sxi_report_cfg & SXI_REPORT_IPDEVAUTH)) {
                cli_printf("Audio: IP Device Auth");
            }
            break;
        case SXM_AUDIO_CALLBACK_AUTHSTATE:
            if (0 != (sxi_report_cfg & SXI_REPORT_AUTHSTATE)) {
                cli_printf("Audio: Auth State");
            }
            break;
        default:
            break;
    }
}

static void audio_low(int t, int i) {
    switch(t) {
        case SXM_AUDIO_CALLBACK_CMD_TIMEOUT:
            if (0 != (sxi_report_cfg & SXI_REPORT_CMD_TIMEOUT)) {
                cli_printf("Audio: SXi Command Timeout Detected");
            }
            break;
        case SXM_AUDIO_CALLBACK_LOOKAHEAD:
            if (0 != (sxi_report_cfg & SXI_REPORT_LOOK_AHEAD)) {
                cli_printf("Audio: SXI reports lookahead %d", i);
            }
            break;
        case SXM_AUDIO_CALLBACK_SMON:
            if (0 != (sxi_report_cfg & SXI_REPORT_SMON)) {
                cli_printf("Audio: SXI reports smon %d", i);
            }
            break;
        case SXM_AUDIO_CALLBACK_DEBUG:
            if (0 != (sxi_report_cfg & SXI_REPORT_DEBUG)) {
                cli_printf("Audio: SXI reports debug %d", i);
            }
            break;
        case SXM_AUDIO_CALLBACK_MEMORY:
            if (0 != (sxi_report_cfg & SXI_REPORT_MEMORY)) {
                cli_printf("Audio: SXI reports memory %d", i);
            }
            break;
        case SXM_AUDIO_CALLBACK_FA:
            if (0 != (sxi_report_cfg & SXI_REPORT_FA)) {
                cli_printf("Audio: SXI reports fa %d", i);
            }
            break;
        default:
            break;
    }
}

/************************************************************************
 *                                                                      *
 *            Audio Module Commands                                     *
 *            =====================                                     *
 *                                                                      *
 ************************************************************************/

static Value *help_command(CliParserDesc, int);

static SXMAudioCallbacks cbs;

static const SXMAudioCallbacks cbsl = {
    hla_radio,
    hla_lineup,
    hla_navigation,
    hla_content,
    audio_auth,
    audio_low,
#if (SXM_USE_WBMD && SXM_USE_WBMD_AUDIO)
    NULL, /* audio */
    NULL, /* wbmd */
#if (SXM_USE_CCLOGO)
    NULL, /* cclogo */
#endif
#if SXM_USE_BCATIMAGE
    NULL, /* bcatimage */
#endif
#if SXM_USE_SPORTSLOGO
    NULL, /* slogo */
#endif
#if SXM_USE_GMD
    NULL, /* gmd */
#endif
#if SXM_USE_PIX
    NULL, /* pix */
#endif
    NULL, /* wbmd_request */
    0U, /* wbmd_request_filter */
#if (SXM_USE_CCLOGO)
    NULL, /* cclogo_request */
    NULL, /* cclogo_request_ctx */
#endif
#if SXM_USE_BCATIMAGE
    NULL, /* bcatimage_request */
    NULL, /* bcatimage_request_ctx */
#endif
#if SXM_USE_SPORTSLOGO
    NULL, /* slogo_request */
    NULL, /* slogo_request_ctx */
#endif
#if SXM_USE_PIX
    NULL, /* pix_request */
    0U, /* pix_request_filter */
#endif
#endif
};

static Value *audio_debug_command(CliParserDesc parserDesc, int si) {
    int rc = 0;

    cli_parser_get_debug_level(parserDesc, si, &rc);

    rc = sxm_audio_set_debug(rc);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_audio_set_debug", rc);
    }

    CLI_RET_INT(rc);
}

static Value *audio_start_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int level = 0;
    BOOL hasParam = FALSE;
    SXMAudioStartParam startParam;
    memset(&startParam, 0, sizeof(startParam));

    ARG_DEBUG_LEVEL_OPT(0, int, level, 0);
    if (cli_parser_get_int(parserDesc, si + 1, &startParam.sid) != 0) {
        hasParam = TRUE;
        ARG_INT_OPT(2, int, startParam.overrides, SXI_OVERRIDE_MATURE_ENABLED);
        ARG_INT_OPT(3, INT8, startParam.audio.volume, 0);
        ARG_INT_OPT(4, byte, startParam.audio.mute, SXI_MUTE_AUDIO);
    }

    /* if SDK not yet started, start it*/
    if (!sdk_started()) {
        rc = sxm_sdk_start(port_path, cli_makepath, cli_sxe_log, NULL);
    }
    if (rc == SXM_E_OK) {
        SXMStatus audioStatus;
        sxm_audio_status(&audioStatus);

        if (audioStatus.service != SXM_SERVICE_OK) {

            gTunedSID = -1;
            lastpad = -1;
            series = 0;
            program = 0;

            /* initialize callbacks */
            cbs = cbsl;

            /* the complete channel lineup has not been received */
            channel_lineup_completion_status = FALSE;
        }
        else {
            rc = SXM_E_STATE;
        }
    }

    if (rc == SXM_E_OK) {
#if (SXM_USE_WBMD && SXM_USE_WBMD_AUDIO)
        curAudioStartMode = LEGACY;
#endif
        if (hasParam == TRUE) {
            rc = sxm_audio_start_ex(&cli_callback_audio, &cbs, &startParam, level);
        }
        else {
            rc = sxm_audio_start(&cli_callback_audio, &cbs, level);
            if (rc == SXM_E_OK) {
                if (ATU_REQ_SUCCESS != sxm_audio_tune_sid(1, SXI_OVERRIDE_MATURE_ENABLED)) {
                    rc = SXM_E_ERROR;
                }
            }
        }
        if (rc == SXM_E_OK) {
            /* Initialize LOCKED and SKIPPED attribute vectors */
            memset(&lock_skip_attr, 0, sizeof(lock_skip_attr));
            rc = sxm_time_set_utc_offset(-5 * MINUTES_IN_HOUR);
        }
        else {
            SXMAudioErrno err;
            if (sxm_audio_extract_errno(&err) == SXM_E_OK) {
                show_audio_errno(&err);
            }
        }
    }

    if(rc != SXM_E_OK){
#if (SXM_USE_WBMD && SXM_USE_WBMD_AUDIO)
        curAudioStartMode = UNKNOWN;
#endif
        cli_sdk_error("audio start", rc);
    }
    // If we failed to start audio, we're going to return (and not start epg/igs/pix, etc) as this will
    // give the user a chance to fix whatever's broken (such as a missing /sirius-xm/T/audio directory).
    // On Windows (and possibly other OSes), a failed audio start will leave certain mutexes uninitialized,
    // which will cause a (somewhat confusing) segfault when used with pthread calls. If this were a head unit,
    // we'd instead attempt to keep running with whatever functionality we can muster.

#ifdef SXM_CLI_AUTO_START_SERVICES
    
    if ((rc = sxm_epg_start(EPG_NUM_DAYS_TOTAL_MAX, epg_callback, 0)) != SXM_E_OK) {
        cli_sdk_error("fullstart: failed to start EPG", rc);
    } else if ((rc = sxm_igs_start(igs_callback, 0)) != SXM_E_OK) {
        cli_sdk_error("fullstart: failed to start IGS", rc);
    } else if ((rc = sxm_pix_start(pix_callback, 0)) != SXM_E_OK) {
        cli_sdk_error("fullstart: failed to start PIX", rc);
    } else {
        // first input is request callback function, second input is filter, setting filter to 0 will result in
        // the callback being called for all pix requests
        sxm_pix_request(pix_updated, 0);
    }

    cli_stoplist_push(sxm_epg_stop);
    cli_stoplist_push(sxm_igs_stop);
    cli_stoplist_push(sxm_pix_stop);
#endif

    CLI_RET_INT(rc);
}

#if (SXM_USE_WBMD && SXM_USE_WBMD_AUDIO)

static Value * cli_audio_start_wbmd_or_retrofit(CliParserDesc parserDesc, int si, BOOL retrofit) {
    int rc = SXM_E_OK;
    int level = 0;
    BOOL hasParam = FALSE;
    SXMAudioStartParam startParam;
    memset(&startParam, 0, sizeof(startParam));

    ARG_DEBUG_LEVEL_OPT(0, int, level, 0);
    if (cli_parser_get_int(parserDesc, si + 1, &startParam.sid) != 0) {
        hasParam = TRUE;
        ARG_INT_OPT(2, int, startParam.overrides, SXI_OVERRIDE_MATURE_ENABLED);
        ARG_INT_OPT(3, INT8, startParam.audio.volume, 0);
        ARG_INT_OPT(4, byte, startParam.audio.mute, SXI_MUTE_AUDIO);
    }

    /* if SDK not yet started, start it*/
    if (!sdk_started()) {
        rc = sxm_sdk_start(port_path, cli_makepath, cli_sxe_log, NULL);
    }
    if (rc == SXM_E_OK) {
        SXMStatus audioStatus;
        sxm_audio_status(&audioStatus);

        if (audioStatus.service != SXM_SERVICE_OK) {
            memset(&cbs, 0, sizeof(cbs));

            gTunedSID = -1;
            lastpad = -1;
            series = 0;
            program = 0;

            /* set up callback functions for advanced audio */
            cbs.lineup = &hla_lineup;
            cbs.radio = &hla_radio;
            cbs.navigation = &hla_navigation;
            cbs.content = &hla_content;

            /* set up several generic callbacks */
            cbs.low = cbsl.low;

            /* set up audio callback */
            cbs.audio = &cli_callback_audio;

            /* set up wbmd audio callbacks and arguments if required */
            cbs.wbmd = &cli_callback_wbmd;

            if (retrofit) {
                cbs.wbmd_request = NULL;
                cbs.wbmd_request_filter = 0;
            }
            else {
                cbs.wbmd_request = &cli_wbmd_request_callback;
                cbs.wbmd_request_filter = SXM_WBMD_FILTER_REPEAT_MREF;
            }

#if SXM_USE_GMD
            cbs.gmd = &cli_callback_gmd;
#endif

#if (SXM_USE_CCLOGO)
            cbs.cclogo = &cli_callback_cclogo;
            cbs.cclogo_request = &cli_cclogo_request_complete;
            cbs.cclogo_request_ctx = NULL;
#endif
#if SXM_USE_BCATIMAGE
            cbs.bcatimage = &cli_callback_bcatimage;
            cbs.bcatimage_request = &cli_bcatimage_request_complete;
            cbs.bcatimage_request_ctx = NULL;
#endif
#if SXM_USE_SPORTSLOGO
            cbs.slogo = &cli_callback_sportslogo;
            cbs.slogo_request = &cli_sportslogo_request_complete;
            cbs.slogo_request_ctx = NULL;
#endif

#if SXM_USE_PIX
            cbs.pix = &cli_callback_pix;
            cbs.pix_request = &pix_updated;
            cbs.pix_request_filter = 0;
#endif

            /* the complete channel lineup has not been received */
            channel_lineup_completion_status = FALSE;
        }
        else {
            rc = SXM_E_STATE;
        }
    }

    if (rc == SXM_E_OK) {
        curAudioStartMode = retrofit ? RETROFIT : WBMD;
        if (hasParam == TRUE) {
            rc = sxm_audio_start_wbmd(&cli_callback_audio, &cbs, &startParam, level);
        }
        else {
            rc = sxm_audio_start_wbmd(&cli_callback_audio, &cbs, NULL, level);
            if (rc == SXM_E_OK) {
                if (ATU_REQ_SUCCESS != sxm_audio_tune_sid(1, SXI_OVERRIDE_MATURE_ENABLED)) {
                    rc = SXM_E_ERROR;
                }
            }
        }
        if (rc == SXM_E_OK) {
            /* Initialize LOCKED and SKIPPED attribute vectors */
            memset(&lock_skip_attr, 0, sizeof(lock_skip_attr));
            rc = sxm_time_set_utc_offset(-5 * MINUTES_IN_HOUR);
        }
        else {
            SXMAudioErrno err;
            if (sxm_audio_extract_errno(&err) == SXM_E_OK) {
                show_audio_errno(&err);
            }
        }
    }

    if(rc != SXM_E_OK){
        curAudioStartMode = UNKNOWN;
        cli_sdk_error("audio wbmd start", rc);
    }

    // If we failed to start audio, we're going to return (and not start epg/igs/pix, etc) as this will
    // give the user a chance to fix whatever's broken (such as a missing /sirius-xm/T/audio directory).
    // On Windows (and possibly other OSes), a failed audio start will leave certain mutexes uninitialized,
    // which will cause a (somewhat confusing) segfault when used with pthread calls. If this were a head unit,
    // we'd instead attempt to keep running with whatever functionality we can muster.

#ifdef SXM_CLI_AUTO_START_SERVICES

    if ((rc = sxm_epg_start(EPG_NUM_DAYS_TOTAL_MAX, epg_callback, 0)) != SXM_E_OK) {
        cli_sdk_error("fullstart: failed to start EPG", rc);
    } else if ((rc = sxm_igs_start(igs_callback, 0)) != SXM_E_OK) {
        cli_sdk_error("fullstart: failed to start IGS", rc);
    } else if ((rc = sxm_pix_start(pix_callback, 0)) != SXM_E_OK) {
        cli_sdk_error("fullstart: failed to start PIX", rc);
    } else {
        // first input is request callback function, second input is filter, setting filter to 0 will result in
        // the callback being called for all pix requests
        sxm_pix_request(pix_updated, 0);
    }

    cli_stoplist_push(sxm_epg_stop);
    cli_stoplist_push(sxm_igs_stop);
    cli_stoplist_push(sxm_pix_stop);
#endif

    CLI_RET_INT(rc);
}

static Value *audio_start_command_retrofit(CliParserDesc parserDesc, int si) {

    return cli_audio_start_wbmd_or_retrofit(parserDesc, si, TRUE);
}

static Value *audio_start_command_wbmd(CliParserDesc parserDesc, int si) {

    return cli_audio_start_wbmd_or_retrofit(parserDesc, si, FALSE);
}
#endif

static Value *audio_test_command(CliParserDesc parserDesc, int si) {
    int level = 0;
    int rc;

    cli_parser_get_int(parserDesc, si, &level);
    memset(&cbs, 0, sizeof(cbs));

    if ((rc = sxm_audio_start(cli_callback_test, &cbs, level)) == SXM_E_OK) {
        rc = (ATU_REQ_SUCCESS == sxm_audio_tune_sid(1,SXI_OVERRIDE_MATURE_ENABLED)) ? SXM_E_OK : SXM_E_ERROR;
        if (rc == SXM_E_OK) {
            /* Initialize LOCKED and SKIPPED attribute vectors */
            memset(&lock_skip_attr, 0, sizeof(lock_skip_attr));
            rc = sxm_time_set_utc_offset(-5 * MINUTES_IN_HOUR);
        }
    }
    else {
        SXMAudioErrno err;
        if (sxm_audio_extract_errno(&err) == SXM_E_OK) {
            show_audio_errno(&err);
        }
    }

    if(rc != SXM_E_OK) {
        cli_sdk_error("audio_test_command", rc);
    }

    CLI_RET_INT(rc);
}

static Value *audio_collect_command(CliParserDesc parserDesc, int si) {
    int callback;
    CBLS in = (CBLS) &cbsl;
    CBLS out = (CBLS) &cbs;

    ARG_INT(0, collect, callback);

    if (callback) {
        out[callback - 1] = in[callback - 1];
    }
    CLI_RET_INT(0);
}

static Value *audio_ignore_command(CliParserDesc parserDesc, int si) {
    int callback;
    CBLS out = (CBLS) &cbs;

    ARG_INT(0, collect, callback);

    if (callback) {
        out[callback - 1] = NULL;
    }
    CLI_RET_INT(0);
}

static Value *audio_status_command(CliParserDesc parserDesc, int si) {

    SXMStatus status;
    int rc = sxm_audio_status(&status);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_audio_status", rc);
    }
    else
    {
        show_status(&status);
    }

    CLI_RET_INT(rc);
}

static Value *audio_stop_command(CliParserDesc parserDesc, int si) {
    int powermode, rc;
    const char *is_all = NULL;

    gTunedSID = -1;
    lastpad = -1;
    series = 0;
    program = 0;

    if (!cli_parser_get_int(parserDesc, si, &powermode)) {
        powermode = 0;
        is_all = cli_parser_get_any_string(parserDesc, si);
    }
    else {
        is_all = cli_parser_get_any_string(parserDesc, si + 1);
    }
    if (is_all && (strcmp(is_all, "/all") == 0)) {
        cli_stoplist_do();
    }
    
    if ((rc = sxm_audio_stop(powermode)) != SXM_E_OK) {
        cli_sdk_error("sxm_audio_stop", rc);
    } else {
#if (SXM_USE_WBMD && SXM_USE_WBMD_AUDIO)
        curAudioStartMode = UNKNOWN;
#endif
    }

    CLI_RET_INT(rc);
}

#if (SXM_USE_WBMD && SXM_USE_WBMD_AUDIO)

static Value *audio_stop_command_wbmd(CliParserDesc parserDesc, int si) {
    int powermode, rc;
    const char *is_all = NULL;

    gTunedSID = -1;
    lastpad = -1;
    series = 0;
    program = 0;

    if (!cli_parser_get_int(parserDesc, si, &powermode)) {
        powermode = 0;
        is_all = cli_parser_get_any_string(parserDesc, si);
    }
    else {
        is_all = cli_parser_get_any_string(parserDesc, si + 1);
    }
    if (is_all && (strcmp(is_all, "/all") == 0)) {
        cli_stoplist_do();
    }

    if ((rc = sxm_audio_stop_wbmd(powermode)) != SXM_E_OK) {
        cli_sdk_error("sxm_audio_stop_wbmd", rc);
    } else {
         curAudioStartMode = UNKNOWN;
    }

    CLI_RET_INT(rc);
}



/*******************************************************************************
*
* Function    :  audio_category_command_wbmd
*
* Description :  
*
*
* Parameters  : 
*             
*
* Returns     :  None
*
*
*******************************************************************************/

static Value *audio_category_command_wbmd(CliParserDesc parserDesc, int si) {
    int catwbmd, filter;
    int rc = SXM_E_OK;
    char fName[196];    
    SXMAudioCategoryObjectWbmd *pCategoryObjectWbmd;
    
    ARG_INT(0, category_object_num, catwbmd);
    ARG_INT(1, category_object_num, filter);

    /* allocate object memory */
    pCategoryObjectWbmd = ALLOC_OBJECT(SXMAudioCategoryObjectWbmd);
    if (pCategoryObjectWbmd) {
        /* allocate image memory */
        pCategoryObjectWbmd->pBcatImage = ALLOC_OBJECT(SXMBcatImage);
        if (pCategoryObjectWbmd->pBcatImage) {

            rc = sxm_audio_extract_category_wbmd((byte) catwbmd, pCategoryObjectWbmd, filter);

            /* display wbmd the category and save background cat image to file */
            if (rc == SXM_E_OK) {
         
                show_cat_object(&pCategoryObjectWbmd->catInfo);

                sprintf(fName,"%scat%02d.jpg", dirPathCat, catwbmd);
                
                cli_image_show(&pCategoryObjectWbmd->pBcatImage->img);
                rc = cli_image_write(fName, &pCategoryObjectWbmd->pBcatImage->img);
                if (rc != SXM_E_OK) {
                    cli_printf("Unable to create file %s, rc=%d\n", fName, rc);
                }
                else {
                    cli_printf("Image extracted to %s\n", fName);
                }
            } else {
                cli_sdk_error("category wbmd extract error", rc);
            }

            /* free allocated memory */
            FREE_OBJECT(pCategoryObjectWbmd->pBcatImage);
            FREE_OBJECT(pCategoryObjectWbmd);
        } else {
            /* free allocated memory */
            FREE_OBJECT(pCategoryObjectWbmd);
            cli_printf("category wbmd extract error malloc for image data failed");
        }
    } else {
        cli_printf("category wbmd extract error malloc for object data failed");
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
*
* Function    :  audio_category_list_command_wbmd
*
* Description :  
*
*
* Parameters  : 
*             
*
* Returns     :  None
*
*
*******************************************************************************/

static Value *audio_category_list_command_wbmd(CliParserDesc parserDesc, int si) {
    SXMAudioCategoryListWbmd *pCategoryListWbmd;
    int rc = SXM_E_OK, filter;
    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    ARG_INT(0, category_object_num, filter);
    
    /* allocate object memory */
    pCategoryListWbmd = ALLOC_OBJECT(SXMAudioCategoryListWbmd);
    if (pCategoryListWbmd) {
        
        rc = sxm_audio_extract_category_list_wbmd(pCategoryListWbmd, filter);
        /* display wbmd category list */
        if (rc == SXM_E_OK) {
            show_cat_all_object(&pCategoryListWbmd->catList);
        } else {
            cli_sdk_error("category list wbmd extract error", rc);
        }
        /* free allocated memory */
        FREE_OBJECT(pCategoryListWbmd);
    } else {
        cli_printf("category list wbmd extract error malloc for object data failed");
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
*
* Function    :  audio_supercategory_command_wbmd
*
* Description :  
*
*
* Parameters  : 
*             
*
* Returns     :  None
*
*
*******************************************************************************/
static Value *audio_supercategory_command_wbmd(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int supercatwbmd;
    SXMAudioSuperCategoryObjectWbmd *pSuperCategoryObjectWbmd;

    ARG_INT(0, super_category_object_num, supercatwbmd);

    /* allocate object memory */
    pSuperCategoryObjectWbmd = ALLOC_OBJECT(SXMAudioSuperCategoryObjectWbmd);
    if (pSuperCategoryObjectWbmd) {

        if ((rc = sxm_audio_extract_super_category_wbmd((byte)supercatwbmd, pSuperCategoryObjectWbmd)) == SXM_E_OK) {
            show_super_cat_object(&pSuperCategoryObjectWbmd->superCatInfo);
        } else {
            cli_sdk_error("supercategory wbmd extract error", rc);
        }

        /* free allocated memory */            
        FREE_OBJECT(pSuperCategoryObjectWbmd);

    } else {
        cli_printf("supercategory wbmd extract error malloc for object data failed");
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
*
* Function    :  audio_supercategory_list_command_wbmd
*
* Description :  
*
*
* Parameters  : 
*             
*
* Returns     :  None
*
*
*******************************************************************************/
static Value *audio_supercategory_list_command_wbmd(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;
    SXMAudioSuperCategoryListWbmd *pSuperCategoryListObjectWbmd;

    UNUSED_VAR(si);

    /* allocate object memory */
    pSuperCategoryListObjectWbmd = ALLOC_OBJECT(SXMAudioSuperCategoryListWbmd);
    if (pSuperCategoryListObjectWbmd) {

        if ((rc = sxm_audio_extract_super_category_list_wbmd(pSuperCategoryListObjectWbmd)) == SXM_E_OK) {
            show_super_cat_all_object(&pSuperCategoryListObjectWbmd->superCatList);
        } else {
            cli_sdk_error("supercategory list wbmd extract error", rc);
        }

        /* free allocated memory */            
        FREE_OBJECT(pSuperCategoryListObjectWbmd);

    } else {
        cli_printf("supercategory list wbmd extract error malloc for object data failed");
    }

    CLI_RET_INT(rc);
}


/*******************************************************************************
*
* Function    :  audio_channel_list_command_wbmd
*
* Description :  
*
*
* Parameters  : 
*             
*
* Returns     :  None
*
*
*******************************************************************************/
static Value *audio_channel_list_command_wbmd(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;
    SXMAudioChannelListWbmd *pChannelListObjectWbmd;
    int catwbmd, filter;    
    uint i;
    BOOL notAvail, notSub,mature, locked, skipped, fta;                        

    ARG_INT(0, channel_list_object_num, catwbmd);
    ARG_INT(1, channel_list_object_num, filter);

    /* allocate object memory */
    pChannelListObjectWbmd = ALLOC_OBJECT(SXMAudioChannelListWbmd);
    if (pChannelListObjectWbmd) {

        if ((rc = sxm_audio_extract_channel_list_wbmd((byte)catwbmd, pChannelListObjectWbmd, (BOOL)filter)) == SXM_E_OK) {
            show_ch_table_all(&pChannelListObjectWbmd->channelInfo);
            cli_printf("------------------------------------------------------");
            cli_printf("Channel Attributes per sid:");
            cli_printf("%-6s%-6s%-6s%-6s%-6s%-6s%-6s%-6s","sid","ATTR","NAVL","NSUB","MTR","LOCK","SKIP" ,"FTA");
            for (i = 0; i < (sizeof(pChannelListObjectWbmd->attribInfo)/sizeof(pChannelListObjectWbmd->attribInfo[0])); i++) {
                
                if (pChannelListObjectWbmd->attribInfo[i].bAttribValid) {

                    if(pChannelListObjectWbmd->attribInfo[i].attrib & SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE) notAvail = 1;else notAvail = 0;     
                    if(pChannelListObjectWbmd->attribInfo[i].attrib & SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED)notSub = 1;  else notSub = 0; 
                    if(pChannelListObjectWbmd->attribInfo[i].attrib & SXI_CHAN_ATTRIBUTE_MATURE)        mature = 1;  else mature = 0; 
                    if(pChannelListObjectWbmd->attribInfo[i].attrib & SXI_CHAN_ATTRIBUTE_LOCKED)        locked = 1;  else locked = 0; 
                    if(pChannelListObjectWbmd->attribInfo[i].attrib & SXI_CHAN_ATTRIBUTE_SKIPPED)       skipped = 1; else skipped = 0; 
                    if(pChannelListObjectWbmd->attribInfo[i].attrib & SXI_CHAN_ATTRIBUTE_FREE_TO_AIR)   fta = 1;     else fta = 0;                         
                        
                    cli_printf("%-6u%-6x%-6d%-6d%-6d%-6d%-6d%-6d", i, 
                        pChannelListObjectWbmd->attribInfo[i].attrib, 
                        notAvail, notSub, mature, locked, skipped, fta);
                } else {
                    cli_printf("%03u UNKNOWN", i);
                }
            }
            cli_printf("------------------------------------------------------");
        } else {
            cli_sdk_error("channel list wbmd extract error", rc);
        }

        /* free allocated memory */            
        FREE_OBJECT(pChannelListObjectWbmd);

    } else {
        cli_printf("channel list wbmd extract error malloc for object data failed");
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
*
* Function    :  audio_channel_command_wbmd
*
* Description :  
*
*
* Parameters  : 
*             
*
* Returns     :  None
*
*
*******************************************************************************/
static Value *audio_channel_command_wbmd(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int sid, filter, bckgnd;
    SXMAudioChannelObjectWbmd *pChannelObjectWbmd;
    char fName[196];  

    ARG_INT(0, channel_object_num, sid);
    ARG_INT(1, channel_object_num, filter);
    ARG_INT(2, channel_object_num, bckgnd);

    /* allocate object memory */
    pChannelObjectWbmd = ALLOC_OBJECT(SXMAudioChannelObjectWbmd);
    if (pChannelObjectWbmd) {
#if (SXM_USE_CCLOGO)
        pChannelObjectWbmd->pChanLogo = ALLOC_OBJECT(ccLogoImage);
        pChannelObjectWbmd->pCatLogo  = ALLOC_OBJECT(ccLogoImage);
        pChannelObjectWbmd->pScatLogo = ALLOC_OBJECT(ccLogoImage);
#endif
        if (pChannelObjectWbmd->pChanLogo && pChannelObjectWbmd->pCatLogo && pChannelObjectWbmd->pScatLogo) {
            if ((rc = sxm_audio_extract_channel_wbmd((ushort)sid, pChannelObjectWbmd, (BOOL)filter, (UINT8)bckgnd)) == SXM_E_OK) {
                cli_printf("------------------------------------------------------");
                if (pChannelObjectWbmd->attribInfo.bAttribValid) {
                    show_attributes(pChannelObjectWbmd->attribInfo.attrib);
                }
                else {
                    cli_printf("     Channel Attributes:  %s", "UNKNOWN");
                }
                cli_printf("------------------------------------------------------");
                show_ch_table_header(&pChannelObjectWbmd->chHeader);
                show_ch_table_entry(&pChannelObjectWbmd->chEntry);
#if (SXM_USE_CCLOGO)
                if (pChannelObjectWbmd->bChanLogoValid) {
                    sprintf(fName,"%ssid%02dChan.jpg", dirPathChan, sid);
                    cli_image_show(&pChannelObjectWbmd->pChanLogo->img);
                    cli_image_write(fName, &pChannelObjectWbmd->pChanLogo->img);
                }
                if (pChannelObjectWbmd->bCatLogoValid) {
                    sprintf(fName,"%ssid%02dCat.jpg", dirPathChan, sid);
                    cli_image_show(&pChannelObjectWbmd->pCatLogo->img);
                    cli_image_write(fName, &pChannelObjectWbmd->pCatLogo->img);
                }
                if (pChannelObjectWbmd->bScatLogoValid) {
                    sprintf(fName,"%ssid%02dScat.jpg", dirPathChan, sid);
                    cli_image_show(&pChannelObjectWbmd->pScatLogo->img);
                    cli_image_write(fName, &pChannelObjectWbmd->pScatLogo->img);
                }
#endif
            } else {
                cli_printf("channel wbmd extract error extraction failed");
            }

        } else {
            rc = SXM_E_NOMEM;
            cli_printf("channel wbmd extract error malloc for object data failed");
        }
        FREE_OBJECT(pChannelObjectWbmd->pChanLogo);
        FREE_OBJECT(pChannelObjectWbmd->pCatLogo);
        FREE_OBJECT(pChannelObjectWbmd->pScatLogo);
        FREE_OBJECT(pChannelObjectWbmd);
 

    } else {
        rc = SXM_E_NOMEM;
        cli_printf("channel wbmd extract error malloc for object data failed");
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
*
* Function    :  audio_get_content_command_wbmd
*
* Description :  
*
*
* Parameters  : 
*             
*
* Returns     :  None
*
*
*******************************************************************************/
static Value *audio_get_content_command_wbmd(CliParserDesc parserDesc, int si) {
   int rc = SXM_E_OK;
   SXMAudioContentObjectWbmd *pContentWbmd;
   int sid, bckgnd;
   BOOL bFilter;
   char fName[196];  

    ARG_INT(0, channel_object_num, sid);
    ARG_INT_OPT(1, BOOL, bFilter, FALSE);
    ARG_INT_OPT(2, int, bckgnd, SXM_CCLOGO_BCKGND_LIGHT);

    /* allocate object memory */
    pContentWbmd = ALLOC_OBJECT(SXMAudioContentObjectWbmd);
    if (pContentWbmd) {
        /* allocate internal member memory */
        pContentWbmd->pCut = ALLOC_OBJECT(SXM_WBMD_CUT);
        pContentWbmd->pSeg = ALLOC_OBJECT(SXM_WBMD_SEGMENT);
        pContentWbmd->pProg = ALLOC_OBJECT(SXM_WBMD_PROGRAM);
        pContentWbmd->pCutLA = ALLOC_OBJECT(SXM_WBMD_CUT);
        pContentWbmd->pSegLA = ALLOC_OBJECT(SXM_WBMD_SEGMENT);
        pContentWbmd->pProgLA = ALLOC_OBJECT(SXM_WBMD_PROGRAM);
#if (SXM_USE_CCLOGO)
        pContentWbmd->ch.pChanLogo = ALLOC_OBJECT(ccLogoImage);
        pContentWbmd->ch.pCatLogo  = ALLOC_OBJECT(ccLogoImage);
        pContentWbmd->ch.pScatLogo = ALLOC_OBJECT(ccLogoImage);
#endif
#if SXM_USE_PIX
        pContentWbmd->pPix      = ALLOC_OBJECT(SXMPixImage);
#endif
    
        if (pContentWbmd->pCut && 
            pContentWbmd->pSeg && 
            pContentWbmd->pProg &&
            pContentWbmd->pCutLA && 
            pContentWbmd->pSegLA && 
            pContentWbmd->pProgLA
#if (SXM_USE_CCLOGO)
            && pContentWbmd->ch.pChanLogo && 
            pContentWbmd->ch.pCatLogo && 
            pContentWbmd->ch.pScatLogo
#endif
#if SXM_USE_PIX
            && pContentWbmd->pPix
#endif
            )  {

            if ((rc = sxm_audio_extract_content_wbmd((ushort)sid, pContentWbmd, bFilter, (UINT8)bckgnd)) == SXM_E_OK) {

                if (pContentWbmd->bCutValid) {
                     show_cut_object(pContentWbmd->pCut);
                }
                if (pContentWbmd->bCutLAValid) {
                     show_cutla_object(pContentWbmd->pCutLA);
                }
                if (pContentWbmd->bSegValid) {
                    show_seg_object(pContentWbmd->pSeg);
                }
                if (pContentWbmd->bSegLAValid) {
                    show_segla_object(pContentWbmd->pSegLA);
                }
                if (pContentWbmd->bProgValid) {
                    show_pg_object(pContentWbmd->pProg);
                }
                if (pContentWbmd->bProgLAValid) {
                    show_pgla_object(pContentWbmd->pProgLA);
                }
#if (SXM_USE_CCLOGO)
                if (pContentWbmd->ch.bChanLogoValid) {
                    sprintf(fName,"%ssid%02dChan.jpg", dirPathContent, sid);
                    cli_image_show(&pContentWbmd->ch.pChanLogo->img);
                    cli_image_write(fName, &pContentWbmd->ch.pChanLogo->img);
                }
                if (pContentWbmd->ch.bCatLogoValid) {
                    sprintf(fName,"%ssid%02dCat.jpg", dirPathContent, sid);
                    cli_image_show(&pContentWbmd->ch.pCatLogo->img);
                    cli_image_write(fName, &pContentWbmd->ch.pCatLogo->img);
                }
                if (pContentWbmd->ch.bScatLogoValid) {
                    sprintf(fName,"%ssid%02dScat.jpg", dirPathContent, sid);
                    cli_image_show(&pContentWbmd->ch.pScatLogo->img);
                    cli_image_write(fName, &pContentWbmd->ch.pScatLogo->img);
                }
#endif
#if SXM_USE_PIX
                if (pContentWbmd->bPixValid) {
                    sprintf(fName,"%ssid%02dPix.jpg", dirPathContent, sid);
                    cli_image_show(&pContentWbmd->pPix->img);
                    cli_image_write(fName, &pContentWbmd->pPix->img);
                }
#endif
            }
            else {
                cli_printf("content wbmd extract error = %s", sxm_sdk_format_result(rc));
            }
        } else {
            rc = SXM_E_NOMEM;
            cli_printf("content wbmd extract error malloc for object data failed");
        }

        FREE_OBJECT(pContentWbmd->pCut);
        FREE_OBJECT(pContentWbmd->pSeg);
        FREE_OBJECT(pContentWbmd->pProg);
        FREE_OBJECT(pContentWbmd->pCutLA);
        FREE_OBJECT(pContentWbmd->pSegLA);
        FREE_OBJECT(pContentWbmd->pProgLA);
        FREE_OBJECT(pContentWbmd->ch.pChanLogo);
        FREE_OBJECT(pContentWbmd->ch.pCatLogo);
        FREE_OBJECT(pContentWbmd->ch.pScatLogo);
#if SXM_USE_PIX
        FREE_OBJECT(pContentWbmd->pPix);
#endif
        FREE_OBJECT(pContentWbmd);
     
    } else {
        rc = SXM_E_NOMEM;
        cli_printf("content wbmd extract error malloc for object data failed");
    }

    CLI_RET_INT(rc);
}
#endif

#if (SXM_USE_WBMD && SXM_USE_WBMD_AUDIO)
static Value *audio_get_now_play_content_command_wbmd(CliParserDesc parserDesc, int si) {
   int rc = SXM_E_OK;
   SXMAudioContentObjectWbmd *pContentWbmd;
   int bckgnd;
   char fName[196];  

    ARG_INT(0, channel_object_num, bckgnd);

    /* allocate object memory */
    pContentWbmd = ALLOC_OBJECT(SXMAudioContentObjectWbmd);
    if (pContentWbmd) {
        /* allocate internal member memory */
        pContentWbmd->pCut = ALLOC_OBJECT(SXM_WBMD_CUT);
        pContentWbmd->pSeg = ALLOC_OBJECT(SXM_WBMD_SEGMENT);
        pContentWbmd->pProg = ALLOC_OBJECT(SXM_WBMD_PROGRAM);
        pContentWbmd->pCutLA = ALLOC_OBJECT(SXM_WBMD_CUT);
        pContentWbmd->pSegLA = ALLOC_OBJECT(SXM_WBMD_SEGMENT);
        pContentWbmd->pProgLA = ALLOC_OBJECT(SXM_WBMD_PROGRAM);
#if (SXM_USE_CCLOGO)
        pContentWbmd->ch.pChanLogo = ALLOC_OBJECT(ccLogoImage);
        pContentWbmd->ch.pCatLogo = ALLOC_OBJECT(ccLogoImage);
        pContentWbmd->ch.pScatLogo = ALLOC_OBJECT(ccLogoImage);
#endif
#if SXM_USE_PIX
        pContentWbmd->pPix = ALLOC_OBJECT(SXMPixImage);
#endif

        if (pContentWbmd->pCut &&
            pContentWbmd->pSeg &&
            pContentWbmd->pProg &&
            pContentWbmd->pCutLA &&
            pContentWbmd->pSegLA &&
            pContentWbmd->pProgLA
#if (SXM_USE_CCLOGO)
            && pContentWbmd->ch.pChanLogo &&
            pContentWbmd->ch.pCatLogo &&
            pContentWbmd->ch.pScatLogo
#endif
#if SXM_USE_PIX
            && pContentWbmd->pPix
#endif
            ) {

            rc = sxm_audio_extract_now_playing_content_wbmd(pContentWbmd, (UINT8)bckgnd);
            if (rc == SXM_E_OK) {

                if (pContentWbmd->bCutValid) {
                    show_cut_object(pContentWbmd->pCut);
                }
                if (pContentWbmd->bCutLAValid) {
                    show_cutla_object(pContentWbmd->pCutLA);
                }
                if (pContentWbmd->bSegValid) {
                    show_seg_object(pContentWbmd->pSeg);
                }
                if (pContentWbmd->bSegLAValid) {
                    show_segla_object(pContentWbmd->pSegLA);
                }
                if (pContentWbmd->bProgValid) {
                    show_pg_object(pContentWbmd->pProg);
                }
                if (pContentWbmd->bProgLAValid) {
                    show_pgla_object(pContentWbmd->pProgLA);
                }
#if (SXM_USE_CCLOGO)
                if (pContentWbmd->ch.bChanLogoValid) {
                    sprintf(fName, "%ssidNowPlayChan.jpg", dirPathContent);
                    cli_image_show(&pContentWbmd->ch.pChanLogo->img);
                    cli_image_write(fName, &pContentWbmd->ch.pChanLogo->img);
                }
                if (pContentWbmd->ch.bCatLogoValid) {
                    sprintf(fName, "%ssidNowPlayCat.jpg", dirPathContent);
                    cli_image_show(&pContentWbmd->ch.pCatLogo->img);
                    cli_image_write(fName, &pContentWbmd->ch.pCatLogo->img);
                }
                if (pContentWbmd->ch.bScatLogoValid) {
                    sprintf(fName, "%ssidNowPlayScat.jpg", dirPathContent);
                    cli_image_show(&pContentWbmd->ch.pScatLogo->img);
                    cli_image_write(fName, &pContentWbmd->ch.pScatLogo->img);
                }
#endif
#if SXM_USE_PIX
                if (pContentWbmd->bPixValid) {
                    sprintf(fName, "%ssidNowPlayPix.jpg", dirPathContent);
                    cli_image_show(&pContentWbmd->pPix->img);
                    cli_image_write(fName, &pContentWbmd->pPix->img);
                }
#endif
            }
            else {
                cli_printf("content wbmd extract error = %d", rc);
            }
        } 
        else {
            rc = SXM_E_NOMEM;
            cli_printf("content wbmd extract error malloc for object data failed");
        }

        FREE_OBJECT(pContentWbmd->pCut);
        FREE_OBJECT(pContentWbmd->pSeg);
        FREE_OBJECT(pContentWbmd->pProg);
        FREE_OBJECT(pContentWbmd->pCutLA);
        FREE_OBJECT(pContentWbmd->pSegLA);
        FREE_OBJECT(pContentWbmd->pProgLA);
        FREE_OBJECT(pContentWbmd->ch.pChanLogo);
        FREE_OBJECT(pContentWbmd->ch.pCatLogo);
        FREE_OBJECT(pContentWbmd->ch.pScatLogo);
#if SXM_USE_PIX
        FREE_OBJECT(pContentWbmd->pPix);
#endif
        FREE_OBJECT(pContentWbmd);
     
    } 
    else {
        rc = SXM_E_NOMEM;
        cli_printf("content wbmd extract error malloc for object data failed");
    }

    CLI_RET_INT(rc);
}
#endif

static Value *audio_time_command(CliParserDesc parserDesc, int si) {
    int offset, rc;

    ARG_INT(0, offset, offset);

    if ((rc = sxm_time_set_utc_offset(offset)) != SXM_E_OK) {
        cli_sdk_error("sxm_time_set_utc_offset", rc);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  cli_audio8_show_sid_command
 *
 * Description :
 *
 *
 * Parameters  :
 *
 * Returns     :
 *
 *
 *******************************************************************************/
static Value *audio_show_sid_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    ushort sid;

    UNUSED_VAR(si);

    rc = sxm_audio_extract_sid(&sid);
    if (rc == SXM_E_OK) {
        cli_printf("Current SID = %d", sid);
    } else {
        cli_error("Show SID failed", rc);
    }
    CLI_RET_INT(rc);
}

static Value *audio_tune_command(CliParserDesc parserDesc, int si) {
    int sid;
    ATU_REQ_STATUS status;
    byte override = SXI_OVERRIDE_MATURE_ENABLED;

    ARG_INT(0, tune, sid);
    
    status = sxm_audio_tune_sid(sid,override);
    if (status == ATU_REQ_SUCCESS) {
        cli_printf("Audio channel tune request sent.");
    } else {
        cli_printf("Audio channel tune request failure. Error: %s", audio_atu_req_status_to_string(status));
    }

    CLI_RET_INT(status);
}
/*******************************************************************************
*
* Function    :  audio_category_list_command
*
* Description :  
*
*
* Parameters  : 
*             
*
* Returns     :  None
*
*
*******************************************************************************/

static Value *audio_category_list_command(CliParserDesc parserDesc, int si) {
    ushort i;
    int rc;

   UNUSED_VAR(si);

    rc = sxm_audio_extract_category_list(&category_list);

    /* display the category */
    if (rc == SXM_E_OK) {

       /* display the number of  categories */
       cli_printf("category list count: %d", category_list.count);
       
        for(i = 0; i < category_list.count; i++)
            /* display the category list */
            cli_printf("ID: %3d, Names: '%s'/'%s'/'%s'", category_list.cat[i].id,
                category_list.cat[i].cats, category_list.cat[i].catm, 
                category_list.cat[i].catl);
    }
    else {
        cli_sdk_error("category list extract error", rc);
   }

    CLI_RET_INT(rc);

}



/*******************************************************************************
*
* Function    :  audio_category_command
*
* Description :  
*
*
* Parameters  : 
*             
*
* Returns     :  None
*
*
*******************************************************************************/

static Value *audio_category_command(CliParserDesc parserDesc, int si) {
    int category;
    ushort i;
    int rc;

    ARG_INT(0, category_object_num, category);


    rc = sxm_audio_extract_category((byte) category, &category_object);

    /* display the category */
    if (rc == SXM_E_OK) {

       /* display the category names */
       show_category(category,&category_object.cat);

       /* display the number of channels in the category */
       cli_printf("channel list count: %d", category_object.count);
       
        for(i = 0; i < category_object.count; i++)
            /* display the channel line up */
            cli_printf("chn num %4d, sid %4d",
                category_object.idsid[i].id,category_object.idsid[i].sid);
    }
    else {
        cli_sdk_error("category extract error", rc);
   }

    CLI_RET_INT(rc);
 
}


/*******************************************************************************
*
* Function    :  audio_channel_id_list_command
*
* Description :  
*
*
* Parameters  : 
*             
*
* Returns     :  None
*
*
*******************************************************************************/

static Value *audio_channel_list_command(CliParserDesc parserDesc, int si) {

    int category;
    ushort i;
    int rc;

    ARG_INT(0, channel_list_category, category);

    /* get the channel lineup */
    rc = sxm_audio_extract_channel_list((byte) category,&channel_list);
    if (rc == SXM_E_OK) {

        cli_printf("channel list count: %d", channel_list.count);

        for(i = 0; i < channel_list.count; i++)
            /* display the channel line up */
            cli_printf("chn num %4d, sid %4d",
                channel_list.idsid[i].id,channel_list.idsid[i].sid);
    }
    else {
        cli_sdk_error("channel list error", rc);
   }

    CLI_RET_INT(rc);
    
}

/*******************************************************************************
*
* Function    :  audio_channel_id_list_command
*
* Description :  
*
*
* Parameters  : 
*             
*
* Returns     :  None
*
*
*******************************************************************************/

static Value *audio_channel_id_list_command(CliParserDesc parserDesc, int si) {

    int category;
    ushort i;
    int rc;

    ARG_INT(0, channel_list_category, category);

    /* get the channel lineup */
    rc = sxm_audio_extract_channel_id_list((byte) category,&channel_id_list);
    if (rc == SXM_E_OK) {

        cli_printf("channel list count: %d", channel_id_list.count);

        for(i = 0; i < channel_id_list.count; i++)
            /* display the channel line up */
            cli_printf("chn num %4d, sid %4d, cat %2d, attr %2x",
                channel_id_list.chn[i].id,channel_id_list.chn[i].sid,
                channel_id_list.chn[i].catid, channel_id_list.chn[i].attr);
    }
    else {
        cli_sdk_error("channel list error", rc);
   }

    CLI_RET_INT(rc);
}

/*******************************************************************************
*
* Function    :  audio_channel_id_name_list_command
*
* Description :  
*
*
* Parameters  : 
*             
*
* Returns     :  None
*
*
*******************************************************************************/

static Value *audio_channel_id_name_list_command(CliParserDesc parserDesc, int si) {

    int category;
    ushort i;
    int rc;

    ARG_INT(0, channel_list_category, category);
  
    /* get the channel lineup */
    rc = sxm_audio_extract_channel_id_name_list((byte) category,&channel_id_name_list);
    if (rc == SXM_E_OK) {

        cli_printf("channel list count: %d", channel_id_name_list.count);

        for(i = 0; i < channel_id_name_list.count; i++)
            /* display the channel line up */
            cli_printf("chn num %4d, sid %4d, cat %2d, attr %2x name %s",
                channel_id_name_list.chn[i].id,channel_id_name_list.chn[i].sid,
                channel_id_name_list.chn[i].catid, channel_id_name_list.chn[i].attr,
                channel_id_name_list.chn[i].namel);
    }
    else {
            cli_sdk_error("channel list error", rc);
   }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  audio_tune_command_adv
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static Value *audio_tune_command_adv(CliParserDesc parserDesc, int si) {
    SXMAudioChannelObject c;
    char *type = cli_parser_get_word(parserDesc, si);
    int value = 0;
    int rc = 0;

    byte override = SXI_OVERRIDE_MATURE_ENABLED;

    if (type == NULL) {
        cli_parser_error("Expected tune type");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    memset(&c, 0, sizeof(c));

    if (strequ(type, "catup")) {
        rc = sxm_audio_extract_channel((ushort)gTunedSID, &c);
        if (rc != SXM_E_OK) {
            cli_sdk_error("sxm_sxi_extract_channel", rc);
            cli_printf("Unable to extract channel for SID %d", gTunedSID);
            CLI_RET_INT(rc);
        }
        rc = (sxm_audio_tune_chan_up(c.channel.id, c.channel.catid, override) == ATU_REQ_SUCCESS) ? SXM_E_OK : SXM_E_ERROR;
    }
    else if (strequ(type, "catdown")) {
        rc = sxm_audio_extract_channel((ushort)gTunedSID, &c);
        if (rc != SXM_E_OK) {
            cli_sdk_error("sxm_sxi_extract_channel", rc);
            cli_printf("Unable to extract channel for SID %d", gTunedSID);
            CLI_RET_INT(rc);
        }
        rc = (sxm_audio_tune_chan_dn(c.channel.id, c.channel.catid, override) == ATU_REQ_SUCCESS) ? SXM_E_OK : SXM_E_ERROR;
    }
    else if (strequ(type, "chup")) {
        rc = sxm_audio_extract_channel((ushort)gTunedSID, &c);
        if (rc != SXM_E_OK) {
            cli_sdk_error("sxm_sxi_extract_channel", rc);
            cli_printf("Unable to extract channel for SID %d", gTunedSID);
            CLI_RET_INT(rc);
        }
        rc = (sxm_audio_tune_chan_up(c.channel.id, 255, override) == ATU_REQ_SUCCESS) ? SXM_E_OK : SXM_E_ERROR;
    }
    else if (strequ(type, "chdown")) {
        rc = sxm_audio_extract_channel((ushort)gTunedSID, &c);
        if (rc != SXM_E_OK) {
            cli_sdk_error("sxm_sxi_extract_channel", rc);
            cli_printf("Unable to extract channel for SID %d", gTunedSID);
            CLI_RET_INT(rc);
        }
        rc = (sxm_audio_tune_chan_dn(c.channel.id, 255, override) == ATU_REQ_SUCCESS) ? SXM_E_OK : SXM_E_ERROR;
    }
    else if (strequ(type, "chequ")) {
        cli_parser_get_int(parserDesc, si + 1, (int *) &value);
        rc = (sxm_audio_tune(value, override) == ATU_REQ_SUCCESS) ? SXM_E_OK : SXM_E_ERROR;
    } else if (strequ(type, "sidequ")) {
        cli_parser_get_int(parserDesc, si + 1, (int *) &value);
        rc = (sxm_audio_tune_sid(value, override) == ATU_REQ_SUCCESS) ? SXM_E_OK : SXM_E_ERROR;
    } else if (strequ(type, "sidup")) {
        rc = (sxm_audio_tune_sid((gTunedSID + 1) % 384, override) == ATU_REQ_SUCCESS) ? SXM_E_OK : SXM_E_ERROR;
    } else if (strequ(type, "siddown")) {
        rc = (sxm_audio_tune_sid((gTunedSID - 1) % 384, override) == ATU_REQ_SUCCESS) ? SXM_E_OK : SXM_E_ERROR;
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  set_volume_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static Value *audio_set_volume_command(CliParserDesc parserDesc, int si) {

    int i;
    int rc = SXM_E_OK;
    int mute_input;
    SXMAudioSoundObject sSound;

    ARG_INT(0, sound_mute_input, mute_input);

    /* default the sound object */
    /* VOLUME - legal range:  -96 to +24 dB, default is 0 */
    sSound.volume = 0;

    /* MUTE - 0 for unmute, 1 for mute, set default to ummute */
    if(mute_input == SXI_UNMUTE)
        sSound.mute = SXI_UNMUTE;
    else 
       sSound.mute = SXI_MUTE_AUDIO;
    
    /* BASS - legal range  -12 to 12db, default is zero */
    sSound.tone[BASS_OFFSET] = 0;

   /* TREBLE - legal range  -12 to 12db, default is zero */
    sSound.tone[TREBLE_OFFSET] = 0;

   /* BAND GAIN - legal range:  -12 to 12 dB, default is zero */
   for(i = 0; i < EQUALIZER_SIZE; i++)
        sSound.equ[i] = 0;

  /* get the volume input from the user and do range check  */
  cli_parser_get_int(parserDesc, si, &i);
  if((i < SXI_VOLUMEADJ_MIN_NUM) || (i > SXI_VOLUMEADJ_MAX_NUM)) {
        /* ERROR - volume input out of range */
        cli_parser_error("volume input out of range");
        CLI_RET_ERROR(PARSE_E_ARG);
    } 
    else {
        /* set the new volume level */
        sSound.volume = (INT8)i; 
   }

   /* use the audio high level volume setting function */
    if((rc = sxm_audio_set_sound(&sSound)) != SXM_E_OK)
        cli_sdk_error("sxm_audio_set_sound", rc);

   CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  audio_get_channel_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static Value *audio_get_channel_command(CliParserDesc parserDesc, int si) {
    int sid, rc = SXM_E_INVAL;
    SXMAudioChannelObject ct;
#if SXM_USE_IGS
    SXMIgsImage im_ch_background;
    SXMIgsImage im_ch_logo;
#endif
    ARG_INT(0, getchannel, sid);

    if (sid <= 0 || sid >= SXI_SP_MAX_SID_CNT)
    {
        cli_parser_error(" input sid out of range");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    /* initialize the contents pointers */
#if SXM_USE_IGS
    ct.logo = &im_ch_logo;
    ct.background = &im_ch_background;
#endif
    /* get the content for this sid */
    rc = sxm_audio_extract_channel((ushort)sid, &ct);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_audio_extract_channel", rc);
    }
    else
    {
        //  Start by showing the channel on the display
        show_channel(sid, &ct.channel);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  audio_get_content_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static Value *audio_get_content_command(CliParserDesc parserDesc, int si) {
    int sid, rc = SXM_E_INVAL;
    SXMAudioContentObject ct;
#if SXM_USE_IGS
    SXMIgsImage im_ct_background;
    SXMIgsImage im_ct_logo;
#endif
#if SXM_USE_PIX
    SXMPixImage im_ct_pix;
#endif
#if SXM_USE_EPG
    SXMEPGProgram epg_ct_program;
#endif

    ARG_INT(0, getcontent, sid);

    if((sid > 0) && (sid < SXI_SP_MAX_SID_CNT))  {

        /* initialize the contents pointers */
        memset(&ct, 0, sizeof(ct));
#if SXM_USE_IGS
        ct.channel.logo = &im_ct_logo;
        ct.channel.background = &im_ct_background;
#endif
#if SXM_USE_PIX
        ct.pix = &im_ct_pix;
#endif
#if SXM_USE_EPG
        ct.program = &epg_ct_program;
#endif

        /* get the content for this sid */
        if ((rc = sxm_audio_extract_content((ushort)sid, &ct)) != SXM_E_OK) {
            cli_sdk_error("sxm_audio_extract_content", rc);
            CLI_RET_INT(rc);
        }
        
        //  Start by showing the channel on the display
        if (ct.valid & SXM_AUDIO_CONTENT_CHANNEL)
            show_channel(sid, &ct.channel.channel);

        if (ct.valid & SXM_AUDIO_CONTENT_PAD) {
            show_pad((ushort)sid, &ct.pad);
        }
        if (ct.valid & SXM_AUDIO_CONTENT_LAPAD) {
            show_lapad((ushort)sid, &ct.lapad);
        }
        
#if SXM_USE_EPG == 1
        if (ct.program && (ct.valid & SXM_AUDIO_CONTENT_EPG))
                show_epg(ct.program);
#endif
    } else
         cli_sdk_error(" input sid out of range", rc); 

    CLI_RET_INT(rc);
}



/*******************************************************************************
 *
 * Function    :  audio_get_radio_all_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static Value *audio_get_radio_all_command(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;

    UNUSED_VAR(si);

    if ((rc = sxm_audio_extract_radio_all(&radio_all)) != SXM_E_OK) {
            CLI_RET_INT(rc);
    }

    if (radio_all.valid & SXM_AUDIO_RADIO_RADIO) {
        
        if(radio_all.updated & SXM_AUDIO_RADIO_RADIO) 
            cli_printf("Radio Updated");
        else
            cli_printf("Radio Not Updated");

        show_radio(&radio_all.radio);
    }

    if (radio_all.valid & SXM_AUDIO_RADIO_PACKAGE) {

        if(radio_all.updated & SXM_AUDIO_RADIO_PACKAGE) 
            cli_printf("Package Updated");
        else
            cli_printf("Package Not Updated");
        
        show_package(&radio_all.package);
    }

    if (radio_all.valid & SXM_AUDIO_RADIO_SUBS) {

        if(radio_all.updated & SXM_AUDIO_RADIO_SUBS) 
            cli_printf("Subscription Updated");
        else
            cli_printf("Subscription Not Updated");
        
        show_subscription(&radio_all.subscription);
    }

    if (radio_all.valid & SXM_AUDIO_RADIO_TIME) {

        if(radio_all.updated & SXM_AUDIO_RADIO_TIME) 
            cli_printf("Time Updated");
        else
            cli_printf("Time Not Updated");

        show_time(&radio_all.time);
    }
 
    if (radio_all.valid & SXM_AUDIO_RADIO_DISPLAY) {

        if(radio_all.updated & SXM_AUDIO_RADIO_DISPLAY) 
             cli_printf("Display Updated");
         else
             cli_printf("Display Not Updated");

        show_display(&radio_all.display);
    }

    if (radio_all.valid & SXM_AUDIO_RADIO_SIGNAL) {

            if(radio_all.updated & SXM_AUDIO_RADIO_SIGNAL) 
                 cli_printf("Signal Updated");
             else
                 cli_printf("Signal Not Updated");

            cli_printf("Signal %d bars", radio_all.signal.bars);
            switch(radio_all.signal.antenna) {
                case SXI_ANTENNA_OK:
                     cli_printf("Ant    %d Ok",radio_all.signal.antenna);
                     break;
                case SXI_ANTENNA_DISCONNECTED:
                     cli_printf("Ant    %d disconnected",radio_all.signal.antenna);
                     break;
                case SXI_ANTENNA_SHORTED:
                     cli_printf("Ant    %d shorted",radio_all.signal.antenna);
                     break;
               default:
                     cli_printf("Ant    %d ",radio_all.signal.antenna);
                     break;
            }
            show_signal(&radio_all.signal);
    }

    if (radio_all.valid & SXM_AUDIO_RADIO_EVENT) {

        if (radio_all.updated & SXM_AUDIO_RADIO_EVENT) {
            cli_printf("Event Updated");
        }
        else {
            cli_printf("Event Not Updated");
        }

        show_event(&radio_all.event);
    }

    CLI_RET_INT(rc);

}

/*******************************************************************************
 *
 * Function    :  audio_get_radio_radio_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static Value *audio_get_radio_radio_command(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;
    SXMAudioRadioObject ret;

    UNUSED_VAR(si);

    if ((rc = sxm_audio_extract_radio(&ret)) != SXM_E_OK) {
            CLI_RET_INT(rc);
    }

    if (ret.valid & SXM_AUDIO_RADIO_RADIO) {
        
        if(ret.updated & SXM_AUDIO_RADIO_RADIO) 
            cli_printf("Radio Updated");
        else
            cli_printf("Radio Not Updated");

        show_radio(&ret.radio);
    }
    else {
         cli_printf("Radio Not Vaild");
     }

    CLI_RET_INT(rc);

}

/*******************************************************************************
 *
 * Function    :  audio_get_radio_package_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static Value *audio_get_radio_package_command(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;
    SXMAudioPackageObject ret;

    UNUSED_VAR(si);

    if ((rc = sxm_audio_extract_package(&ret)) != SXM_E_OK) {
        CLI_RET_INT(rc);
    }

    if (ret.valid & SXM_AUDIO_RADIO_PACKAGE) {

        if(ret.updated & SXM_AUDIO_RADIO_PACKAGE) 
            cli_printf("Package Updated");
        else
            cli_printf("Package Not Updated");

        show_package(&ret.package);
    }
    else {
        cli_printf("Package Not Vaild");
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  audio_get_radio_subscription_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static Value *audio_get_radio_subscription_command(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;
    SXMAudioSubscriptionObject ret;

    UNUSED_VAR(si);

     if ((rc = sxm_audio_extract_subscription(&ret)) != SXM_E_OK) {
             CLI_RET_INT(rc);
     }

     if (ret.valid & SXM_AUDIO_RADIO_SUBS) {

         if(ret.updated & SXM_AUDIO_RADIO_SUBS) 
             cli_printf("Subscription Updated");
         else
             cli_printf("Subscription Not Updated");
         
         show_subscription(&ret.subscription);
     }
     else {
          cli_printf("Subscription Not Valid");
      }

     CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  audio_get_radio_time_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static Value *audio_get_radio_time_command(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;
    SXMAudioTimeObject ret;

    UNUSED_VAR(si);

     if ((rc = sxm_audio_extract_time(&ret)) != SXM_E_OK) {
             CLI_RET_INT(rc);
     }

     if (ret.valid & SXM_AUDIO_RADIO_TIME) {
     
         if(ret.updated & SXM_AUDIO_RADIO_TIME) 
             cli_printf("Time Updated");
         else
             cli_printf("Time Not Updated");
         
         show_time(&ret.time);
     }
     else {
          cli_printf("Time Not Vaild");
      }

     
     CLI_RET_INT(rc);

}


/*******************************************************************************
 *
 * Function    :  audio_get_radio_display_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static Value *audio_get_radio_display_command(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;
    SXMAudioDisplayObject ret;

    UNUSED_VAR(si);

     if ((rc = sxm_audio_extract_display(&ret)) != SXM_E_OK) {
             CLI_RET_INT(rc);
     }

     if (ret.valid & SXM_AUDIO_RADIO_DISPLAY) {
     
         if(ret.updated & SXM_AUDIO_RADIO_DISPLAY) 
             cli_printf("Display Updated");
         else
             cli_printf("Display Not Updated");
         
         show_display(&ret.display);
     }
     else {
          cli_printf("Display Not Vaild");
      }

     
     
     CLI_RET_INT(rc);

}

/*******************************************************************************
 *
 * Function    :  audio_get_radio_event_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static Value *audio_get_radio_event_command(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;
    SXMAudioEventObject ret;

    UNUSED_VAR(si);

     if ((rc = sxm_audio_extract_event(&ret)) != SXM_E_OK) {
             CLI_RET_INT(rc);
     }

     if (ret.valid & SXM_AUDIO_RADIO_EVENT) {
     
         if(ret.updated & SXM_AUDIO_RADIO_EVENT) 
             cli_printf("Event Updated");
         else
             cli_printf("Event Not Updated");
         
         show_event(&ret.event);
     }
     else {
         cli_printf("Event Not Vaild");
     }

     
     CLI_RET_INT(rc);

}

/*******************************************************************************
 *
 * Function    :  audio_get_radio_signal_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static Value *audio_get_radio_signal_command(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;
    SXMAudioSignalObject ret;

    UNUSED_VAR(si);

     if ((rc = sxm_audio_extract_signal(&ret)) != SXM_E_OK) {
             CLI_RET_INT(rc);
     }

     if (ret.valid & SXM_AUDIO_RADIO_SIGNAL) {
     
         if(ret.updated & SXM_AUDIO_RADIO_SIGNAL) 
             cli_printf("Signal Updated");
         else
             cli_printf("Signal Not Updated");
         
         show_signal(&ret.signal);
     }
     else {
        cli_printf("Signal Not Vaild");
    }
     
     CLI_RET_INT(rc);

}

/*******************************************************************************
 *
 * Function    :  audio_enable_tune_start_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static Value *audio_enable_tune_start_command(CliParserDesc parserDesc, int si) {

    int rc;

    UNUSED_VAR(si);

    /* enable tune start */
    if((rc = sxm_audio_enable_tune_start()) == SXM_E_OK) {
        cli_printf("Tune Start is enabled");
    } 
    else {
        cli_sdk_error("sxm_audio_enable_tune_start", rc);
   }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  audio_disable_tune_start_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static Value *audio_disable_tune_start_command(CliParserDesc parserDesc, int si) {

    int rc;

    UNUSED_VAR(si);

    /* disable tune start */
    if((rc = sxm_audio_disable_tune_start()) == SXM_E_OK) {
        
        cli_printf("Tune Start is disabled");
    }
    else {
        cli_sdk_error("sxm_audio_disable_tune_start", rc);
    }

    CLI_RET_INT(rc);
}


/*******************************************************************************
 *
 * Function    :  audio_set_smart_favorite_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static Value *audio_set_smart_favorite_command(CliParserDesc parserDesc, int si) {

    int count;
    Array *aSids;
    int rc;

    ARG_INT(0, smartfav_list, count);
    ARG_ARRAY(1, smartfav_list, aSids);

    if  (aSids->size != 2 || aSids->count < count) {
        cli_parser_error("Smart Favorite List: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if ((rc = sxm_audio_set_smart_favorite(count, aSids->array.s)) != SXM_E_OK)
        cli_sdk_error("sxm_audio_set_smart_favorite", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  audio_channel_browse_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static Value *audio_channel_browse_command(CliParserDesc parserDesc, int si) {
    int rc;
    int browseType, chidOrSid, catId, overrides;
    SXMAudioContentObject audioContent;

    ARG_INT(0, chbrowse, browseType);
    ARG_INT(1, chbrowse, chidOrSid);
    ARG_INT(2, chbrowse, catId);
    ARG_INT(3, chbrowse, overrides);

    memset(&audioContent, 0, sizeof(audioContent));

    rc = sxm_audio_extract_channel_browse((CHAN_BROWSE_TYPE)browseType,
                                          (UINT16)chidOrSid,
                                          (UINT8)catId,
                                          (UINT8)overrides,
                                          &audioContent);
    if (rc == SXM_E_OK)
    {
        show_content(&audioContent);
    }
    else
    {
        cli_sdk_error("sxm_audio_extract_channel_browse", rc);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  audio_channel_scan_start_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static Value *audio_channel_scan_start_command(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;

    UNUSED_VAR(si);

    if (CS_REQ_SUCCESS != sxm_cs_set_overrides(FALSE, TRUE, TRUE, TRUE, FALSE) ||
        CS_REQ_SUCCESS != sxm_cs_start_all_chan_scan(10))
    {
        rc = SXM_E_ERROR;
        cli_sdk_error("Not Able to start the scan", rc);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  audio_channel_scan_stop_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static Value *audio_channel_scan_stop_command(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;

    UNUSED_VAR(si);

    if (CS_REQ_SUCCESS != sxm_cs_issue_op_req(CS_STOP_SCAN))
    {
        rc = SXM_E_ERROR;
        cli_sdk_error("Scan stop error", rc);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  audio_channel_scan_forward_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static Value *audio_channel_scan_forward_command(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;

    UNUSED_VAR(si);

    if (CS_REQ_SUCCESS != sxm_cs_issue_op_req(CS_SKIP_FORWARD))
    {
        rc = SXM_E_ERROR;
        cli_sdk_error("Scan forward error", rc);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  audio_channel_scan_reverse_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static Value *audio_channel_scan_reverse_command(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;

    UNUSED_VAR(si);

    if (CS_REQ_SUCCESS != sxm_cs_issue_op_req(CS_SKIP_BACK))
    {
        rc = SXM_E_ERROR;
        cli_sdk_error("Scan reverse error", rc);
    }

    CLI_RET_INT(rc);
}

static int channel_id_compare(const void * v1, const void * v2)
{
    SXMChannelId * c1 = (SXMChannelId*)v1;
    SXMChannelId * c2 = (SXMChannelId*)v2;
    int catid_diff = c1->catid - c2->catid;
    return catid_diff != 0 ? catid_diff : c1->id - c2->id;
}

/*******************************************************************************
 *
 * Function    :  audio_channel_scan_first_channel_in_cat_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static Value *audio_channel_scan_first_channel_in_cat_command(CliParserDesc parserDesc, int si) {

    SXMAudioChannelIdList chlist;
    int rc;

    UNUSED_VAR(si);

    if (SXM_E_OK == (rc = sxm_audio_extract_channel_id_list(SXI_CATID_ALL_NUM, &chlist)))
    {
        int i;
        int last_cat;
        UINT16 aSids[SXI_CATID_MAX_NUM_CNT];
        INT32 sids_count;

        qsort(chlist.chn, chlist.count, sizeof(chlist.chn[0]), channel_id_compare);

        last_cat = SXI_CATID_MIN_NUM - 1;
        sids_count = 0;
        for (i = 0; i < chlist.count; i++)
        {
            int catid = chlist.chn[i].catid;
            if (catid != last_cat && 
                SXI_CATID_MIN_NUM <= catid && catid <= SXI_CATID_MAX_NUM &&
                sids_count < SXI_CATID_MAX_NUM_CNT)
            {
                aSids[sids_count++] = chlist.chn[i].sid;
                last_cat = catid;
            }
        }

        if (sids_count >= 2)
        {
            if (CS_REQ_SUCCESS != sxm_cs_set_overrides(FALSE, TRUE, TRUE, TRUE, FALSE) ||
                CS_REQ_SUCCESS != sxm_cs_start_channel_list_scan(10, sids_count, aSids))
            {
                rc = SXM_E_ERROR;
                cli_sdk_error("Not Able to start the scan", rc);
            }
        }
        else
        {
            rc = SXM_E_NOENT;
            cli_sdk_error("No Categories Available at this time", rc);
        }
    }
    else
    {
        cli_sdk_error("Error while extracting channels", rc);
    }

    CLI_RET_INT(rc);
}

static Value *audio_reset_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(si);

    cli_stoplist_do();
    sxm_audio_stop(SXI_PWR_MODE_DOWN);

    gTunedSID = -1;
    lastpad = -1;
    series = 0;
    program = 0;
    CLI_RET_INT(0);
}

static Value *get_command(CliParserDesc parserDesc, int si) {
    char *what = cli_parser_get_word(parserDesc, si);
    int rc = 0;

    if (what == NULL) {
        cli_parser_error("Expected get object-type");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if (strequ(what, "sound"))
    {
        rc = sxm_audio_get_sound(&sound);
    }

    CLI_RET_INT(rc);
}

/* used for ts help sub menu */
static Prefix ts_commands[] = {
    { "config", NULL,"config ts service ([play seconds] [list of sids])" }, 
    { "configsfav", NULL, "config smart favorites ([list of sids])" }, 
    { "req", NULL,"issue request [startsf][startmo][stop][abort][skipbk][skipfw][skipopp]" }, 
    { "cbon", NULL, "turn on ir application level callbacks" }, 
    { "cboff", NULL, "turn off ir application level callbacks" }, 
    { "help", NULL, "print this text" }, 
    { NULL, NULL, NULL } 
};


static Value *ts_command(CliParserDesc parserDesc, int si) {

    int rc = 0;
    int playSec;
    ushort aSids[SXI_SP_MAX_SID];
    int sid, sidCount;
    TS_REQ_STATUS status;
    uint status1;

    char *cmd = cli_parser_get_word(parserDesc, si);

    if (cmd == NULL) {
        cli_parser_error("Expected command");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if (strequ(cmd, "config")) {

        if (cli_parser_get_int(parserDesc, si + 1, &playSec)) {
            for (sidCount = 0; sidCount < SXI_SP_MAX_SID; sidCount++) {
                if ((cli_parser_get_int(parserDesc, si + 2 + sidCount, &sid)) == 0) {
                    break;
                }
                aSids[sidCount] = (ushort)sid;
            }

            if (sidCount == 0) {
                cli_printf("Empty sid list in request.");
            }

            /* issue configuration request */
            if ((status1 = sxm_ts_configure((UINT8) playSec, sidCount, aSids)) == SXM_E_OK) {
                cli_printf("TS service configure request good.");
            } else {
                cli_printf("TS service configure request failed. Error: %s", audio_ts_req_status_to_string(status1));
            }
        } else {
            cli_printf("Invalid value for play seconds field.");
        }
    } else if (strequ(cmd, "configsfav")) {
        for (sidCount = 0; sidCount < SXI_SP_MAX_SID; sidCount++) {
            if ((cli_parser_get_int(parserDesc, si + 1 + sidCount, &sid)) == 0) {
                break;
            }
            aSids[sidCount] = (ushort)sid;
        }

        if (sidCount == 0) {
            cli_printf("Empty sid list in request.");
        }

        if (sxm_audio_set_smart_favorite(sidCount, aSids) == SXM_E_OK) {
            cli_printf("%d Smart Favorites configured.", sidCount);
        } else {
            cli_printf("Smart Favorites config failed.");
        }
    } else if (strequ(cmd, "req")) {

        char *pCmd = cli_parser_get_word(parserDesc, si + 1);
        TS_REQ_TYPE reqType;

        if (pCmd == NULL) {
            cli_parser_error("Expected request type");
            CLI_RET_ERROR(PARSE_E_ARG);
        }

        if (strequ(pCmd, "startsf")) {
            reqType = TS_START_SCAN_SF;
        } else if (strequ(pCmd, "startmo")) {
            reqType = TS_START_SCAN_SF_MUSIC_ONLY;
        } else if (strequ(pCmd, "stop")) {
            reqType = TS_STOP_SCAN;
        } else if (strequ(pCmd, "abort")) {
            reqType = TS_ABORT_SCAN;
        } else if (strequ(pCmd, "skipbk")) {
            reqType = TS_SKIP_BACK;
        } else if (strequ(pCmd, "skipfw")) {
            reqType = TS_SKIP_FORWARD;
        } else if (strequ(pCmd, "skipopp")) {
            reqType = TS_SKIP_OPPOSITE_TO_SCAN_DIR;
        } else {
            cli_parser_error("Invalid request");
            CLI_RET_ERROR(PARSE_E_ARG);
        }

        status = sxm_ts_issue_op_req(reqType);

        if (status == TS_REQ_SUCCESS) {
            cli_printf("TS service request good.");
        } else {
            cli_printf("TS service request failed: Error: %s", audio_ts_req_status_to_string(status));
            CLI_RET_INT(SXM_E_INVAL);
        }

    } else if (strequ(cmd, "cbon")) {
        sxm_ts_application_callback_enable(TRUE);
        cli_printf("TS service callback turned on");
    } else if (strequ(cmd, "cboff")) {
        sxm_ts_application_callback_enable(FALSE);
        cli_printf("TS service callback turned off"); 
    } else if (strequ(cmd, "help")) {
        cli_print_help(ts_commands);
    } else {
        cli_printf("Invalid command");
        CLI_RET_INT(SXM_E_INVAL);
    }

    CLI_RET_INT(rc);
}

static const char * audio_ts_req_status_to_string(TS_REQ_STATUS status) {

    switch (status) {
        CASE_CONST_STR(TS_REQ_SUCCESS);
        CASE_CONST_STR(TS_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM);
        CASE_CONST_STR(TS_REQ_FAIL_SERVICE_NOT_RUNNING_OK);
        CASE_CONST_STR(TS_REQ_FAIL_SERVICE_NOT_CONFIGURED);
        CASE_CONST_STR(TS_REQ_FAIL_PROBLEM_QUEUEING_REQUEST);
        CASE_CONST_STR(TS_REQ_FAIL_NOT_SUPPORTED);
        default:
            break;
    }

    return "Unexpected ts request status!";
}

static const char * audio_ts_callback_detail_to_string(uint detail) {

    switch (detail) {
        CASE_CONST_STR(TS_DETAIL_NONE);
        CASE_CONST_STR(TS_FAIL_SXI_TIMEOUT);
        CASE_CONST_STR(TS_START_SUCCESS);
        CASE_CONST_STR(TS_START_FAIL);
        CASE_CONST_STR(TS_STOP_SUCCESS);
        CASE_CONST_STR(TS_ABORT_SUCCESS);
        CASE_CONST_STR(TS_SKIP_FORWARD_SUCCESS);
        CASE_CONST_STR(TS_SKIP_BACK_SUCCESS);
        CASE_CONST_STR(TS_SKIP_OPP_DIR_SUCCESS);
        CASE_CONST_STR(TS_BUSY_PROCESSING_PREV_REQ);
        CASE_CONST_STR(TS_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
        default:
            break;
    }

    return "Unexpected ts detail!";
}


/* used for cs help sub menu */
static Prefix cs_commands[] = {
    { "startall", NULL,"start all channel scan" }, 
    { "startcat", NULL,"issue request to start category scan" }, 
    { "startlist", NULL,"issue request to start sid list scan" },  
    { "req", NULL,"issue request [stop][abort][skipbk][skipfw]" }, 
    { "cbon", NULL, "turn on ir application level callbacks" }, 
    { "cboff", NULL, "turn off ir application level callbacks" }, 
    { "help", NULL, "print this text" }, 
    { NULL, NULL, NULL } 
};

static Value *cs_command(CliParserDesc parserDesc, int si) {

    int rc = 0;
    int playSec;
    int catId;
    ushort aSids[SXI_SP_MAX_SID];
    int sidCount;
    CS_REQ_STATUS status;
    uint status1;

    char *cmd = cli_parser_get_word(parserDesc, si);

    if (cmd == NULL) {
        cli_parser_error("Expected command");
        CLI_RET_ERROR(PARSE_E_ARG);
    }
    
    if (strequ(cmd, "startall")) {
        if (cli_parser_get_int(parserDesc, si + 1, (int *)&playSec)) {
           if ((status = sxm_cs_start_all_chan_scan((UINT8)playSec)) == CS_REQ_SUCCESS) {
                cli_printf("CS service request good.");
           } else {
                cli_printf("CS service request failed: Error: %s", audio_cs_req_status_to_string(status));
                CLI_RET_INT(SXM_E_INVAL);
           }
        } else {
            cli_printf("Invalid value for playSec id field.");
        }

    } else if (strequ(cmd, "startcat")) {
        if (cli_parser_get_int(parserDesc, si + 1, (int *) &playSec) &&
            cli_parser_get_int(parserDesc, si + 2, (int *) &catId)) {
           if ((status = sxm_cs_start_category_scan((UINT8)playSec, catId)) == CS_REQ_SUCCESS) {
                cli_printf("CS service request good.");
           } else {
                cli_printf("CS service request failed: Error: %s", audio_cs_req_status_to_string(status));
                CLI_RET_INT(SXM_E_INVAL);
           }
        } else {
            cli_printf("Invalid value for playSec id field.");
        }

    } else if (strequ(cmd, "startlist")) {

        if (cli_parser_get_int(parserDesc, si + 1, &playSec)) {

            for (sidCount = 0; sidCount < SXI_SP_MAX_SID; sidCount++) {
                int sid;

                if ((cli_parser_get_int(parserDesc, si + 1 + sidCount, &sid)) == 0) {
                    break;
                }
                aSids[sidCount] = (ushort)sid;
            }

            if (sidCount == 0) {
                cli_printf("Empty sid list in request.");
            } else if (sidCount < 2) {
                 cli_printf("Not enough sid entries in request.");
            }

            /* issue configuration request */
            if ((status1 = sxm_cs_start_channel_list_scan((UINT8) playSec, sidCount, aSids)) == SXM_E_OK) {
                cli_printf("CS service scan channel list request good.");
            } else {
                cli_printf("CS service scan channel list failed. Error: %s", audio_cs_req_status_to_string(status1));
            }
        } else {
            cli_printf("Invalid value for play seconds field.");
        }
    } else if (strequ(cmd, "req")) {

        char *pCmd = cli_parser_get_word(parserDesc, si + 1);
        CS_REQ_TYPE reqType;

        if (pCmd == NULL) {
            cli_parser_error("Expected request type");
            CLI_RET_ERROR(PARSE_E_ARG);
        }
       if (strequ(pCmd, "stop")) {
            reqType = CS_STOP_SCAN;
        } else if (strequ(pCmd, "abort")) {
            reqType = CS_ABORT_SCAN;
        } else if (strequ(pCmd, "skipbk")) {
            reqType = CS_SKIP_BACK;
        } else if (strequ(pCmd, "skipfw")) {
            reqType = CS_SKIP_FORWARD;
        } else {
            cli_parser_error("Invalid request");
            CLI_RET_ERROR(PARSE_E_ARG);
        }

        status = sxm_cs_issue_op_req(reqType);

        if (status == CS_REQ_SUCCESS) {
            cli_printf("CS service request good.");
        } else {
            cli_printf("CS service request failed: Error: %s", audio_cs_req_status_to_string(status));
            CLI_RET_INT(SXM_E_INVAL);
        }
    } else if (strequ(cmd, "cbon")) {
        sxm_cs_application_callback_enable(TRUE);
        cli_printf("CS service callback turned on");
    } else if (strequ(cmd, "cboff")) {
        sxm_cs_application_callback_enable(FALSE);
        cli_printf("CS service callback turned off"); 
    } else if (strequ(cmd, "help")) {
        cli_print_help(cs_commands);
    } else {
        cli_printf("Invalid command");
        CLI_RET_INT(SXM_E_INVAL);
    }

    CLI_RET_INT(rc);
}

static const char * audio_cs_callback_detail_to_string(uint detail) {

    switch (detail) {
        CASE_CONST_STR(CS_DETAIL_NONE);
        CASE_CONST_STR(CS_FAIL_SXI_TIMEOUT);
        CASE_CONST_STR(CS_START_SUCCESS);
        CASE_CONST_STR(CS_START_FAIL);
        CASE_CONST_STR(CS_STOP_SUCCESS);
        CASE_CONST_STR(CS_ABORT_SUCCESS);
        CASE_CONST_STR(CS_SKIP_FORWARD_SUCCESS);
        CASE_CONST_STR(CS_SKIP_BACK_SUCCESS);
        CASE_CONST_STR(CS_BUSY_PROCESSING_PREV_REQ);
        CASE_CONST_STR(CS_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
        default:
            break;
    }

    return "Unexpected cs detail!";
}

static const char * audio_cs_req_status_to_string(CS_REQ_STATUS status) {

    switch (status) {
        CASE_CONST_STR(CS_REQ_SUCCESS);
        CASE_CONST_STR(CS_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM);
        CASE_CONST_STR(CS_REQ_FAIL_SERVICE_NOT_RUNNING_OK);
        CASE_CONST_STR(CS_REQ_FAIL_PROBLEM_QUEUEING_REQUEST);
        CASE_CONST_STR(CS_REQ_FAIL_NOT_SUPPORTED);
        default:
            break;
    }

    return "Unexpected cs request status!";
}

static const char * audio_ir_req_status_to_string(IR_REQ_STATUS status) {

    switch (status) {
        CASE_CONST_STR(IR_REQ_SUCCESS);
        CASE_CONST_STR(IR_REQ_FAIL_SERVICE_NOT_RUNNING_OK);
        CASE_CONST_STR(IR_REQ_FAIL_PROBLEM_QUEUEING_REQUEST);
        CASE_CONST_STR(IR_REQ_FAIL_CUR_CH_INVALID_FOR_REQ);
        CASE_CONST_STR(IR_REQ_FAIL_NOT_SUPPORTED);
        default:
            break;
    }

    return "Unexpected ir request status!";
}

static const char * audio_ir_callback_detail_to_string(uint detail) {

    switch (detail) {
        CASE_CONST_STR(IR_DETAIL_NONE);
        CASE_CONST_STR(IR_FAIL_SXI_TIMEOUT);
        CASE_CONST_STR(IR_LIVE_SUCCESS);
        CASE_CONST_STR(IR_PLAY_SUCCESS);
        CASE_CONST_STR(IR_PAUSE_SUCCESS);
        CASE_CONST_STR(IR_NEXT_SUCCESS);
        CASE_CONST_STR(IR_PREV_SUCCESS);
        CASE_CONST_STR(IR_JUMP_TO_START_SUCCESS);
        CASE_CONST_STR(IR_JUMP_TO_PLAYBACK_ID_SUCCESS);
        CASE_CONST_STR(IR_JUMP_TO_TIME_OFFSET_SUCCESS);
        CASE_CONST_STR(IR_JUMP_NEXT_RESUME_SUCCESS);
        CASE_CONST_STR(IR_JUMP_PREV_RESUME_SUCCESS);
        CASE_CONST_STR(IR_JUMP_TO_START_RESUME_SUCCESS);
        CASE_CONST_STR(IR_JUMP_TO_PLAYBACK_ID_RESUME_SUCCESS);
        CASE_CONST_STR(IR_JUMP_TO_TIME_OFFSET_RESUME_SUCCESS);
        CASE_CONST_STR(IR_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
#if SXM_USE_WBMD_IR
        CASE_CONST_STR(IR_JUMP_TO_MREF_FAIL);
        CASE_CONST_STR(IR_JUMP_TO_MREF_SUCCESS);
        CASE_CONST_STR(IR_JUMP_TO_MREF_RESUME_FAIL);
        CASE_CONST_STR(IR_JUMP_TO_MREF_RESUME_SUCCESS);
#endif
        default:
            break;
    }

    return "Unexpected ir callback detail!";
}

static const char * audio_twn_req_status_to_string(TWN_REQ_STATUS status) {

    switch (status) {
        CASE_CONST_STR(TWN_REQ_SUCCESS);
        CASE_CONST_STR(TWN_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM);
        CASE_CONST_STR(TWN_REQ_FAIL_SERVICE_NOT_RUNNING_OK);
        CASE_CONST_STR(TWN_REQ_FAIL_SERVICE_NOT_CONFIGURED);
        CASE_CONST_STR(TWN_REQ_FAIL_NO_BULLETIN_AVAILABLE);
        CASE_CONST_STR(TWN_REQ_FAIL_PROBLEM_QUEUEING_REQUEST);
        CASE_CONST_STR(TWN_REQ_FAIL_NOT_SUPPORTED);
        default:
            break;
    }

    return "Unexpected twn request status!";
}

static const char * audio_twn_callback_detail_to_string(uint detail) {

    switch (detail) {
        CASE_CONST_STR(TWN_DETAIL_NONE);
        CASE_CONST_STR(TWN_FAIL_SXI_TIMEOUT);
        CASE_CONST_STR(TWN_BULLETIN_START_SUCCESS);
        CASE_CONST_STR(TWN_BULLETIN_START_FAIL);
        CASE_CONST_STR(TWN_BULLETIN_ABORT_SUCCESS);
        CASE_CONST_STR(TWN_PLAY_SUCCESS);
        CASE_CONST_STR(TWN_PAUSE_SUCCESS);
        CASE_CONST_STR(TWN_NEXT_SUCCESS);
        CASE_CONST_STR(TWN_PREV_SUCCESS);
        CASE_CONST_STR(TWN_JUMP_TO_START_SUCCESS);
        CASE_CONST_STR(TWN_JUMP_TO_TIME_OFFSET_SUCCESS);
        CASE_CONST_STR(TWN_JUMP_NEXT_RESUME_SUCCESS);
        CASE_CONST_STR(TWN_JUMP_PREV_RESUME_SUCCESS);
        CASE_CONST_STR(TWN_JUMP_TO_START_RESUME_SUCCESS);
        CASE_CONST_STR(TWN_JUMP_TO_TIME_OFFSET_RESUME_SUCCESS);
        CASE_CONST_STR(TWN_BUSY_PROCESSING_PREV_REQ);
        CASE_CONST_STR(TWN_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
        default:
            break;
    }

    return "Unexpected twn detail!";
}

static const char * audio_twn_bulletin_status_to_string(TWN_BULLETIN_STATUS status) {

    switch (status) {
        CASE_CONST_STR(NO_BULLETIN_AVAILABLE);
        CASE_CONST_STR(NEW_BULLETN_AVAILABLE);
        CASE_CONST_STR(PLAYED_BULLETIN_AVAILABLE);
        default:
            break;
    }

    return "Unexpected bulleting status!";
}


static const char * cur_audio_mode_to_string(uint curAudioMode) {

    switch (curAudioMode) {
        CASE_CONST_STR(AUDIO_MODE_INDETERMINATE);
        CASE_CONST_STR(AUDIO_MODE_LIVE_AUDIO_ACTIVE);
        CASE_CONST_STR(AUDIO_MODE_IR_ACTIVE);
        CASE_CONST_STR(AUDIO_MODE_SF_ACTIVE);
        CASE_CONST_STR(AUDIO_MODE_TM_ACTIVE);
        CASE_CONST_STR(AUDIO_MODE_TWN_ACTIVE);
        CASE_CONST_STR(AUDIO_MODE_TS_ACTIVE);
        CASE_CONST_STR(AUDIO_MODE_CS_ACTIVE);
        default:
            break;
    }

    return "Unexpected audio mode!";
}

static const char * audio_atu_req_status_to_string(ATU_REQ_STATUS status) {

    switch (status) {
        CASE_CONST_STR(ATU_REQ_SUCCESS);
        CASE_CONST_STR(ATU_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM);
        CASE_CONST_STR(ATU_REQ_FAIL_SERVICE_NOT_RUNNING_OK);
        CASE_CONST_STR(ATU_REQ_FAIL_PROBLEM_QUEUEING_REQUEST);
        default:
            break;
    }

    return "Unexpected atu request status!";
}

static const char * audio_atu_detail_to_string(uint detail) {

    switch (detail) {
        CASE_CONST_STR(ATU_DETAIL_NONE);
        CASE_CONST_STR(ATU_FAIL_SXI_ERROR);
        CASE_CONST_STR(ATU_CHANNEL_SELECT_FAIL);
        CASE_CONST_STR(ATU_CHANNEL_SELECT_SUCCESS);
        CASE_CONST_STR(ATU_BUSY_PROCESSING_PREV_REQ);
        CASE_CONST_STR(ATU_OPERATION_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
        default:
            break;
    }

    return "Unexpected atu detail!";
}

static const char * audio_seek_detail_to_string(uint detail)
{
    switch (detail) {
        CASE_CONST_STR(SEEK_DETAIL_NONE);
        CASE_CONST_STR(SEEK_DETAIL_GROUP_MONITOR_ID);
        CASE_CONST_STR(SEEK_DETAIL_GROUP_ALL);
        CASE_CONST_STR(SEEK_DETAIL_GC);
        default:
            break;
    }

    return "Unexpected seek detail!";
}

static const char * audio_indication_code_to_string(uint code) {
    static char * strings[] = {
        "OK",
        "Channel or Category Added or Updated",
        "Channel or Category Deleted",
        "Requested Operation Failed",
        "Not Available - No Channels Meet Request",
        "Check Antenna",
        "No Signal",
        "Subscription Update",
        "Channel Unavailable",
        "Channel Unsubscribed",
        "Channel Locked",
        "Channel Mature",
        "Package Already Selected",
        "Package Array Invalid",
        "Package Invalid due to over the air message",
        "Package Index Invalid",
        "Package Selection Required",
        "0x11","0x12", "0x13", "0x14", "0x15", "0x16", "0x17",
        "SDEC Master I2C communication error with EEPROM",
        "0x19",
        "Crypto image error in NVM",
        "Unbound",
        "Critical chip error, one time programmable register value is invalid",
        "Package Array Crypto Error",
        "Insufficient Resources to exectute the requested channel selection",
        "Insufficient number of tracks available to scan; scan aborted",
        "The indicated channel was tuned to as part of a scan",
        "Background recorded channel redirected to secondary payload channel; no audio available for recording",
        "The requested channel selection for background recording failed",
        "The Module aborted the scan to send a DispAdvisoryInd to the Host and preserve proper operation",
        "The indicated channel/track is tuned/played as part of a TuneMix",
        "The indicated Bulletin content was successfully selected for playback",
        "The indicated Bulletin content was Unavailable for playback",
        "The indicated FlashEvent content was successfully selected for playback",
        "The indicated FlashEvent content was Unavailable for playback",
        "A previously reported seek EMI match has ended"
    };

    const char * text = code < CLI_ARRAY_SIZE(strings) ? strings[code] : "Unexpected indication code!";
    return text;
}

static const char * audio_tm_callback_detail_to_string(uint detail) {

    switch (detail) {
        CASE_CONST_STR(TM_DETAIL_NONE);
        CASE_CONST_STR(TM_CH_DEFINE_FAIL);
        CASE_CONST_STR(TM_CH_DEFINE_SUCCESS);
        CASE_CONST_STR(TM_CH_UNDEFINE_SUCCESS);
        CASE_CONST_STR(TM_FAIL_SXI_TIMEOUT);
        CASE_CONST_STR(TM_CHANNEL_SELECT_FAIL);
        CASE_CONST_STR(TM_CHANNEL_SELECT_SUCCESS);
        CASE_CONST_STR(TM_PLAY_SUCCESS);
        CASE_CONST_STR(TM_LIVE_SUCCESS);
        CASE_CONST_STR(TM_PAUSE_SUCCESS);
        CASE_CONST_STR(TM_NEXT_SUCCESS);
        CASE_CONST_STR(TM_PREV_SUCCESS);
        CASE_CONST_STR(TM_JUMP_TO_START_SUCCESS);
        CASE_CONST_STR(TM_JUMP_TO_PLAYBACK_ID_SUCCESS);
        CASE_CONST_STR(TM_JUMP_TO_TIME_OFFSET_SUCCESS);
        CASE_CONST_STR(TM_JUMP_NEXT_RESUME_SUCCESS);
        CASE_CONST_STR(TM_JUMP_PREV_RESUME_SUCCESS);
        CASE_CONST_STR(TM_JUMP_TO_START_RESUME_SUCCESS);
        CASE_CONST_STR(TM_JUMP_TO_PLAYBACK_ID_RESUME_SUCCESS);
        CASE_CONST_STR(TM_JUMP_TO_TIME_OFFSET_RESUME_SUCCESS);
        CASE_CONST_STR(TM_INVALID_TUNE_MIX_CHANNEL);
        CASE_CONST_STR(TM_BUSY_PROCESSING_PREV_REQ);
        CASE_CONST_STR(TM_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
#if SXM_USE_WBMD_IR
//////////////////////////////////////////////////////////////////////////////////////////
// this is only relevant when SXM_USE_WBMD_IR is defined. Otherwise it is not used by SXe.
        CASE_CONST_STR(TM_JUMP_TO_MREF_FAIL);
        CASE_CONST_STR(TM_JUMP_TO_MREF_SUCCESS);
        CASE_CONST_STR(TM_JUMP_TO_MREF_RESUME_FAIL);
        CASE_CONST_STR(TM_JUMP_TO_MREF_RESUME_SUCCESS);
//////////////////////////////////////////////////////////////////////////////////////////
#endif
        default:
            break;
    };

    return "Unexpected tm detail!";
}

static const char * audio_sf_req_status_to_string(SF_REQ_STATUS status) {

    switch (status) {
        CASE_CONST_STR(SF_REQ_SUCCESS);
        CASE_CONST_STR(SF_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM);
        CASE_CONST_STR(SF_REQ_FAIL_SERVICE_NOT_RUNNING_OK);
        CASE_CONST_STR(SF_REQ_FAIL_SERVICE_NOT_CONFIGURED);
        CASE_CONST_STR(SF_REQ_FAIL_PROBLEM_QUEUEING_REQUEST);
        CASE_CONST_STR(SF_REQ_FAIL_NOT_SUPPORTED);
        default:
            break;
    }

    return "Unexpected sf request!";
}

static const char * audio_sf_callback_detail_to_string(uint detail) {

    switch (detail) {
        CASE_CONST_STR(SF_DETAIL_NONE);
        CASE_CONST_STR(SF_FAIL_SXI_TIMEOUT);
        CASE_CONST_STR(SF_CONFIG_SUCCESS);
        CASE_CONST_STR(SF_FLASH_EVENT_PLAYBACK_START_SUCCESS);
        CASE_CONST_STR(SF_FLASH_EVENT_PLAYBACK_START_FAIL);
        CASE_CONST_STR(SF_FLASH_EVENT_REMAIN_ON_CHANNEL_SUCCESS);
        CASE_CONST_STR(SF_FLASH_EVENT_PLAYBACK_ABORT_SUCCESS);
        CASE_CONST_STR(SF_FLASH_EVENT_INVALID_FLASH_EVENT_ID);
        CASE_CONST_STR(SF_LIVE_SUCCESS);
        CASE_CONST_STR(SF_PLAY_SUCCESS);
        CASE_CONST_STR(SF_PAUSE_SUCCESS);
        CASE_CONST_STR(SF_NEXT_SUCCESS);
        CASE_CONST_STR(SF_PREV_SUCCESS);
        CASE_CONST_STR(SF_JUMP_TO_START_SUCCESS);
        CASE_CONST_STR(SF_JUMP_TO_TIME_OFFSET_SUCCESS);
        CASE_CONST_STR(SF_JUMP_NEXT_RESUME_SUCCESS);
        CASE_CONST_STR(SF_JUMP_PREV_RESUME_SUCCESS);
        CASE_CONST_STR(SF_JUMP_TO_START_RESUME_SUCCESS);
        CASE_CONST_STR(SF_JUMP_TO_TIME_OFFSET_RESUME_SUCCESS);
        CASE_CONST_STR(SF_BUSY_PROCESSING_PREV_REQ);
        CASE_CONST_STR(SF_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
        default:
            break;
    }

    return "Unexpected sf callback detail!";
}

static const char * audio_tm_req_status_to_string(TM_REQ_STATUS status) {

    switch (status) {
        CASE_CONST_STR(TM_REQ_SUCCESS);
        CASE_CONST_STR(TM_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM);
        CASE_CONST_STR(TM_REQ_FAIL_SERVICE_NOT_RUNNING_OK);
        CASE_CONST_STR(TM_REQ_FAIL_PROBLEM_QUEUEING_REQUEST);
        CASE_CONST_STR(TM_REQ_FAIL_NOT_ENOUGH_QUALIFIED_MUSIC_CHANNELS);
        CASE_CONST_STR(TM_REQ_FAIL_NOT_SUPPORTED);
        default:
            break;
    }

    return "Unexpected tm request status!";
}

static const char * audio_rc_to_string(int rc) {

    switch (rc) {
        CASE_CONST_STR(SXM_E_OK);
        CASE_CONST_STR(SXM_E_BUSY);
        CASE_CONST_STR(SXM_E_ERROR);
        CASE_CONST_STR(SXM_E_FAULT);
        CASE_CONST_STR(SXM_E_INVAL);
        CASE_CONST_STR(SXM_E_NOENT);
        CASE_CONST_STR(SXM_E_NOMEM);
        CASE_CONST_STR(SXM_E_PIPE);
        CASE_CONST_STR(SXM_E_STATE);
        CASE_CONST_STR(SXM_E_THREAD);
        CASE_CONST_STR(SXM_E_TIMEOUT);
        CASE_CONST_STR(SXM_E_CORRUPT);
        CASE_CONST_STR(SXM_E_UNSUPPORTED);
        CASE_CONST_STR(SXM_E_RESOURCE);
        CASE_CONST_STR(SXM_E_UPDATING);
        CASE_CONST_STR(SXM_E_RESET);
        CASE_CONST_STR(SXM_E_NO_DB);
        default:
            break;
    };

    return "Unexpected return code!";
}

/* used for ir help sub menu */
static Prefix ir_commands[] = { 
    { "cbon", NULL, "turn on ir application level callbacks" }, 
    { "cboff", NULL, "turn off ir application level callbacks" }, 
    { "show", NULL, "display ir buffer contents" }, 
#if SXM_USE_WBMD_IR
    { "req", NULL, "issue request [live][play][pause][next][prev][start][pbid][toff][nres][pres][sres][pidres][tres][mref][mrefres]" },
#else 
    { "req", NULL, "issue request [live][play][pause][next][prev][start][pbid][toff][nres][pres][sres][pidres][tres]" },
#endif
    { "ldispon", NULL, "display ir buffer contents every time content changes" }, 
    { "ldispoff", NULL, "don't display ir buffer contents every time content changes" }, 
    { "pbdispon", NULL, "display ir playback progress info" }, 
    { "pbdispoff", NULL, "don't display ir playback progress info" }, 
    { "help", NULL, "print this text" }, 
    { NULL, NULL, NULL } 
};

static Value *ir_command(CliParserDesc parserDesc, int si) {
    int rc = 0;
    INT16 timeOffset = 0;
    UINT16 playbackId = 0;
#if SXM_USE_WBMD_IR
    UINT32 mref = 0;
#endif
    IR_REQ_STATUS status;
    int temp;
        
    char *cmd = cli_parser_get_word(parserDesc, si);

    if (cmd == NULL) {
        cli_parser_error("Expected command");
        CLI_RET_ERROR(PARSE_E_ARG);
    }


    if (strequ(cmd, "cbon")) {
        sxm_ir_application_callback_enable(TRUE);
        cli_printf("IR service callback turned on");
    } else if (strequ(cmd, "cboff")) {
        sxm_ir_application_callback_enable(FALSE);
        cli_printf("IR service callback turned off");
    } else if (strequ(cmd, "show")) {
        
        /* display current ir list */
        audio_display_ir_list();

    } else if (strequ(cmd, "req")) {
        char *pCmd = cli_parser_get_word(parserDesc, si + 1);
        IR_REQ_TYPE reqType;

        if (pCmd == NULL) {
            cli_parser_error("Expected request type");
            CLI_RET_ERROR(PARSE_E_ARG);
        }

        if (strequ(pCmd, "live")) {
            reqType = IR_LIVE;
        } else if (strequ(pCmd, "play")) {
            reqType = IR_PLAY;
        } else if (strequ(pCmd, "pause")) {
            reqType = IR_PAUSE;
        } else if (strequ(pCmd, "next")) {
            reqType = IR_NEXT;
        } else if (strequ(pCmd, "prev")) {
            reqType = IR_PREV;
        } else if (strequ(pCmd, "start")) {
            reqType = IR_JUMP_TO_START;
        } else if (strequ(pCmd, "pbid")) {
            if (cli_parser_get_int(parserDesc, si + 2, (int *) &temp)) {
                reqType = IR_JUMP_TO_PLAYBACK_ID;
                playbackId = (UINT16) temp;
            } else {
                cli_printf("IR: Invalid value for playback id field.");
                CLI_RET_INT(SXM_E_INVAL);
            }
#if SXM_USE_WBMD_IR
        } else if (strequ(pCmd, "mref")) {
            if (cli_parser_get_int(parserDesc, si + 2, (int *) &temp)) {
                reqType = IR_JUMP_TO_MREF;
                mref = (UINT32)temp;
            } else {
                cli_printf("IR: Invalid value for mref field.");
                CLI_RET_INT(SXM_E_INVAL);
            }
#endif
        } else if (strequ(pCmd, "toff")) {
            if (cli_parser_get_int(parserDesc, si + 2, (int *) &temp)) {
                reqType = IR_JUMP_TO_TIME_OFFSET;
                timeOffset = (INT16)temp;
            } else {
                cli_parser_error("IR: Invalid value for time offset field.");
                CLI_RET_ERROR(PARSE_E_ARG);
            }
        } else if (strequ(pCmd, "nres")) {
            reqType = IR_JUMP_NEXT_RESUME;
        } else if (strequ(pCmd, "pres")) {
            reqType = IR_JUMP_PREV_RESUME;
        } else if (strequ(pCmd, "sres")) {
            reqType = IR_JUMP_TO_START_RESUME;
        } else if (strequ(pCmd, "pidres")) {
            if (cli_parser_get_int(parserDesc, si + 2, (int *) &temp)) {
                reqType = IR_JUMP_TO_PLAYBACK_ID_RESUME;
                playbackId = (UINT16) temp;
            } else {
                cli_parser_error("IR: Invalid value for playback id field.");
                CLI_RET_ERROR(PARSE_E_ARG);
            }
#if SXM_USE_WBMD_IR
        } else if (strequ(pCmd, "mrefres")) {
            if (cli_parser_get_int(parserDesc, si + 2, (int *) &temp)) {
                reqType = IR_JUMP_TO_MREF_RESUME;
                mref = (UINT32)temp;
            } else {
                cli_parser_error("IR: Invalid value for mref field.");
                CLI_RET_ERROR(PARSE_E_ARG);
            }
#endif
        } else if (strequ(pCmd, "tres")) {
            if (cli_parser_get_int(parserDesc, si + 2, (int *) &temp)) {
                reqType = IR_JUMP_TO_TIME_OFFSET_RESUME;
                timeOffset = (INT16)temp;
            } else {
                cli_parser_error("IR: Invalid value for time offset field.");
                CLI_RET_ERROR(PARSE_E_ARG);
            }
        } else {
            cli_parser_error("Invalid request");
            CLI_RET_ERROR(PARSE_E_ARG);
        }

#if SXM_USE_WBMD_IR
        status = sxm_ir_issue_op_req_wbmd(reqType, timeOffset, playbackId, mref);
#else
        status = sxm_ir_issue_op_req(reqType, timeOffset, playbackId);
#endif
        if (status == IR_REQ_SUCCESS) {
            cli_printf("IR: mode request good.");
        } else {
            cli_printf("IR mode request failed: Error: %s", audio_ir_req_status_to_string(status));
            CLI_RET_INT(SXM_E_INVAL);
        }
    } else if (strequ(cmd, "ldispon")) {
        irlisdispon = 1;
        cli_printf("IR service automatic list display turned on when list content updated");
    } else if (strequ(cmd, "ldispoff")) {
        irlisdispon = 0;
        cli_printf("IR service automatic list display turned off when list content updated");

    } else if (strequ(cmd, "pbdispoff")) {
        irplayinfodispon = 0;
        cli_printf("IR service automatic playback info display turned off");
    } else if (strequ(cmd, "pbdispon")) {
        irplayinfodispon = 1;
        cli_printf("IR service automatic playback info display turned on");
    } else if (strequ(cmd, "help")) {
        cli_print_help(ir_commands);
    } else {
        cli_printf("Invalid command");
        CLI_RET_INT(SXM_E_INVAL);
    }

    CLI_RET_INT(rc);
}

/* used for sf help sub menu */
static Prefix sf_commands[] = { 
    { "cbon", NULL, "turn on sf application level callbacks" }, 
    { "cboff", NULL, "turn off sf application level callbacks" }, 
    { "config", NULL, "config sf service ([list of sids])" }, 
    { "req", NULL, "issue request [pbstart][pbabort][pbremain][play][pause][next][prev][start][toff][nres][pres][sres][tres]" }, 
    { "show", NULL, "display sports flash event list" }, 
    { "showgame", NULL, "show sf active game list" }, 
    { "count", NULL, "get sf event count" }, 
    { "showleague", NULL, "show league info for supported by sports flash" },
    { "showteam", NULL, "show team info for each league supported by sports flash" },
    { "help", NULL, "print this text" }, 
    { NULL, NULL, NULL } 
};

static Value *sf_command(CliParserDesc parserDesc, int si) {
    int rc = 0, temp;
    INT16 timeOffset = 0;
    uint i, j, actCount, count;
    uint sidCount, leagueCount, teamCount, actLeagueCount, actTeamCount;
    UINT16 aSids[MAX_SPORTS_FLASH_CH_MONITOR_CNT + 1]; 
    SF_REQ_STATUS status;
    UINT16 flashEventId = 0;
    SXMLeague *pLeagueInfo;
    SXMTeam * pTeamInfo;


    char *cmd = cli_parser_get_word(parserDesc, si);

    if (cmd == NULL) {
        cli_parser_error("Expected command");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if (strequ(cmd, "cbon")) {
        sxm_sf_application_callback_enable(TRUE);
        cli_printf("SF service callback turned on");
    } else if (strequ(cmd, "cboff")) {
        sxm_sf_application_callback_enable(FALSE);
        cli_printf("SF service callback turned off");
    } else if (strequ(cmd, "config")) {

        for (sidCount = 0; sidCount < MAX_SPORTS_FLASH_CH_MONITOR_CNT; sidCount++) {
            int sid;

            if (0 == cli_parser_get_int(parserDesc, si + 1 + (int)sidCount, &sid)) {
                break;
            }
            aSids[sidCount] = (UINT16)sid;
        }

        if (sidCount == 0) {
            cli_printf("Empty sid list in request.");
        }

        /* issue configuration request */
        if ((status = sxm_sf_configure(sidCount, aSids)) == SF_REQ_SUCCESS) {
            cli_printf("SF service configure request good.");
        } else {
            cli_printf("SF service configure request failed. Error: %s", audio_sf_req_status_to_string(status));
        }

    } else if (strequ(cmd, "req")) {
        char *pCmd = cli_parser_get_word(parserDesc, si + 1);
        SF_REQ_TYPE reqType;

        if (pCmd == NULL) {
            cli_parser_error("Expected request type");
            CLI_RET_ERROR(PARSE_E_ARG);
        }

        if (strequ(pCmd, "pbstart")) {

            if (cli_parser_get_int(parserDesc, si + 2, (int *) &temp)) {
                reqType = SF_SPORTS_FLASH_EVENT_PLAYBACK_START;
                flashEventId = (UINT16) temp;
            } else {
                cli_parser_error("SF: Invalid value for flash event id field.");
                CLI_RET_ERROR(PARSE_E_ARG);
            }
        } else if (strequ(pCmd, "pbabort")) {
            reqType = SF_SPORTS_FLASH_EVENT_PLAYBACK_ABORT;
        } else if (strequ(pCmd, "pbremain")) {
            reqType = SF_SPORTS_FLASH_EVENT_REMAIN_ON_CHANNEL;
        } else if (strequ(pCmd, "play")) {
            reqType = SF_PLAY;
        } else if (strequ(pCmd, "pause")) {
            reqType = SF_PAUSE;
        } else if (strequ(pCmd, "next")) {
            reqType = SF_NEXT;
        } else if (strequ(pCmd, "prev")) {
            reqType = SF_PREV;
        } else if (strequ(pCmd, "start")) {
            reqType = SF_JUMP_TO_START;
        } else if (strequ(pCmd, "toff")) {
            if (cli_parser_get_int(parserDesc, si + 2, (int *) &temp)) {
                reqType = SF_JUMP_TO_TIME_OFFSET;
                timeOffset = (INT16)temp;
            } else {
                cli_parser_error("SF: Invalid value for time offset field.");
                CLI_RET_ERROR(PARSE_E_ARG);
            }
        } else if (strequ(pCmd, "nres")) {
            reqType = SF_JUMP_NEXT_RESUME;
        } else if (strequ(pCmd, "pres")) {
            reqType = SF_JUMP_PREV_RESUME;
        } else if (strequ(pCmd, "sres")) {
            reqType = SF_JUMP_TO_START_RESUME;
        } else if (strequ(pCmd, "tres")) {
            if (cli_parser_get_int(parserDesc, si + 2, (int *) &temp)) {
                reqType = SF_JUMP_TO_TIME_OFFSET_RESUME;
                timeOffset = (INT16)temp;
            } else {
                cli_parser_error("SF: Invalid value for time offset field.");
                CLI_RET_ERROR(PARSE_E_ARG);
            }
        } else {
            cli_parser_error("Invalid request");
            CLI_RET_ERROR(PARSE_E_ARG);
        }

        status = sxm_sf_issue_op_req(reqType, flashEventId, timeOffset);

        if (status == SF_REQ_SUCCESS) {
            cli_printf("SF: operation request good.");
        } else {
            cli_printf("SF operation request failed: Error: %s", audio_sf_req_status_to_string(status));
            CLI_RET_INT(SXM_E_INVAL);
        }
    } else if (strequ(cmd, "show")) {
        count = sxm_sf_list_get_event_count(FLASH_EVENT_ALL);
        if (count) {
            if (sxm_sf_extract_event_list(statusInfo, count, &actCount, FLASH_EVENT_ALL) == SXM_E_OK) {
                for (i = 0; i < actCount; i++) {
                    show_flashstatus(&statusInfo[i]);
                }
            } else {
                cli_printf("Unable to extract sports flash event list.");
                CLI_RET_INT(SXM_E_INVAL);
            }
        } else {
            cli_printf("Sports Flash event list empty.");
            CLI_RET_INT(SXM_E_INVAL);
        }
    } else if (strequ(cmd, "showgame")) {
        audio_display_sf_list();
    } else if (strequ(cmd, "count")) {
        cli_printf("SF event count new = %u played = %u all = %u", sxm_sf_list_get_event_count(FLASH_EVENT_NEW), sxm_sf_list_get_event_count(
                FLASH_EVENT_PLAYED), sxm_sf_list_get_event_count(FLASH_EVENT_ALL));
    
    } else if (strequ(cmd, "showleague")) {
        if (sxm_sf_begin() == SXM_E_OK) {
            if (sxm_sf_extract_sports_league_count(&leagueCount) == SXM_E_OK) {

                cli_printf("SF: Total Sports League count is: %d", leagueCount);

                if (leagueCount != 0) {

                    if ((pLeagueInfo = (SXMLeague *)sxe_malloc(leagueCount * sizeof(SXMLeague))) != NULL) {
                
                        if (sxm_sf_extract_sports_league_info(pLeagueInfo, leagueCount, &actLeagueCount) == SXM_E_OK) {
                            cli_printf("SF: Number of league supported by sports flash: %d\n", actLeagueCount);
                            for (i = 0; i < actLeagueCount; i++) {
                                show_league(&pLeagueInfo[i]);
                            }                         
                        } else {
                            cli_printf("SF: ERROR! unable to extract league info.");
                        }

                        /* free league memory */
                        sxe_free(pLeagueInfo);
                    } else {
                        cli_printf("SF: ERROR! unable to allocate memory for league info.");
                    }    
                }
            } else {
                cli_printf("SF: ERROR! unable to extract sports league count.");
            }
            if (sxm_sf_end() != SXM_E_OK) {
                cli_printf("SF: ERROR! sxm_sf_end returned error.");
            }
        } else {
            cli_printf("SF: ERROR! sxm_sf_begin returned error.");
        }
    } else if (strequ(cmd, "showteam")) {
        if (sxm_sf_begin() == SXM_E_OK) {
            if (sxm_sf_extract_sports_league_count(&leagueCount) == SXM_E_OK) {

                if (leagueCount != 0) {
                    if ((pLeagueInfo = (SXMLeague *)sxe_malloc(leagueCount * sizeof(SXMLeague))) != NULL) {
                
                        if (sxm_sf_extract_sports_league_info(pLeagueInfo, leagueCount, &actLeagueCount) == SXM_E_OK) {
                                            
                            /* show team list for each league */
                            for (i = 0; i < actLeagueCount; i++) {
                            
                                cli_printf("**************LEAGUE INFO**************");
                                /* show league */    
                                show_league(&pLeagueInfo[i]);

                                if (sxm_sf_extract_sports_team_count(&teamCount,  pLeagueInfo[i].id) == SXM_E_OK) {
                               
                                    if (teamCount != 0) {

                                        if ((pTeamInfo = (SXMTeam *) sxe_malloc (teamCount * sizeof(SXMTeam))) != NULL) {

                                            if (sxm_sf_extract_sports_team_info(pTeamInfo, pLeagueInfo[i].id, teamCount, &actTeamCount) == SXM_E_OK) {
                                             
                                                cli_printf("**************TEAM INFO**************");
                                                for (j = 0; j < actTeamCount; j++) {
                                                    show_team(&pTeamInfo[j]);
                                                }
                                            } else {
                                                cli_printf("SF: ERROR! unable to extract team info.");   
                                            }

                                            sxe_free(pTeamInfo);
                                        } 
                                    }
                                } else {
                                    cli_printf("SF: Unable to get team count for league id %d", pLeagueInfo[i].id);
                                }
                            }
                        } else {
                            cli_printf("SF: ERROR! unable to extract league info.");
                        }


                        /* free league memory */
                        sxe_free(pLeagueInfo);

                    } else {
                        cli_printf("SF: ERROR! unable to allocate memory for league info.");
                    }    
                }
            
            } else {
                cli_printf("SF: ERROR! unable to extract sports league count.");
            }
            if (sxm_sf_end() != SXM_E_OK) {
                cli_printf("SF: ERROR! sxm_sf_end() returned error.");
            }
        } else {
            cli_printf("SF: ERROR! sxm_sf_begin() returned error.");
        }
    } else if (strequ(cmd, "help")) {
        cli_print_help(sf_commands);
    } else {
        cli_parser_error("Invalid command");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    CLI_RET_INT(rc);
}

static Value *seek_cbon_command(CliParserDesc parserDesc, int si) {
    UNUSED_VAR(si);
    sxm_seek_application_callback_enable(TRUE);
    cli_printf("SEEK service callback turned on");
    CLI_RET_INT(0);
}

static Value *seek_cboff_command(CliParserDesc parserDesc, int si) {
    UNUSED_VAR(si);
    sxm_seek_application_callback_enable(FALSE);
    cli_printf("SEEK service callback turned off");
    CLI_RET_INT(0);
}

static Value *seek_def_command(CliParserDesc parserDesc, int si) {
    typedef struct {
        const char * name;
        SEEK_MONITORING_TMI tmi;
    } TagNameTmi;

    typedef struct {
        const char * name;
        uint mask;
    } TagNameMask;

    static const TagNameTmi tag_tmi[] = {
        { "song", SEEK_MON_TMI_SONG_ID },
        { "artist", SEEK_MON_TMI_ARTIST_ID },
        { "league", SEEK_MON_TMI_LEAGUE_BCAST_ID },
        { "team", SEEK_MON_TMI_TEAM_BCAST_ID },
        { "market", SEEK_MON_TMI_MARKET_BCAST_ID }
    };

    static const TagNameMask tag_mask[] = {
        { "all", SEEK_REP_TMI_ALL },
        { "song", SEEK_REP_TMI_SONG_ID },
        { "artist", SEEK_REP_TMI_ARTIST_ID },
        { "album", SEEK_REP_TMI_ALBUM_NAME },
        { "ci", SEEK_REP_TMI_CONTENT_INFO },
        { "show", SEEK_REP_TMI_SHOW_ID },
        { "league", SEEK_REP_TMI_LEAGUE_BCAST_ID },
        { "team", SEEK_REP_TMI_TEAM_BCAST_IDS },
        { "bias", SEEK_REP_TMI_SPORTS_BCAST_BIAS },
        { "market", SEEK_REP_TMI_MARKET_BCAST_ID }
    };

    int mon_id;
    const char * word;
    SEEK_MONITORING_TMI tmi = SEEK_MON_TMIS_COUNT;
    int val;
    uint values[SEEK_MAX_MONITORING_VALUES_COUNT];
    size_t count;
    uint mask;
    int rc;

    if (!cli_parser_get_int(parserDesc, si++, &mon_id) || mon_id < SEEK_MIN_MONITOR_ID || SEEK_MAX_MONITOR_ID < mon_id) {
        cli_parser_error("Expected seek monitor id: %d..%d", SEEK_MIN_MONITOR_ID, SEEK_MAX_MONITOR_ID);
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if (NULL != (word = cli_parser_get_word(parserDesc, si++))) {
        size_t i;
        for (i = 0; i < CLI_ARRAY_SIZE(tag_tmi); i++) {
            if (strequ(word, tag_tmi[i].name)) {
                tmi = tag_tmi[i].tmi;
                break;
            }
        }
    }
    if (tmi >= SEEK_MON_TMIS_COUNT) {
        cli_parser_error("Expected monitoring TMI tag: song, artist, league, team or market");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    for (count = 0; count < CLI_ARRAY_SIZE(values) && cli_parser_get_int(parserDesc, si, &val); si++, count++) {
        if (val < 0) {
            cli_parser_error("Expected all seek monitoring TMI values to be non-negative");
            CLI_RET_ERROR(PARSE_E_ARG);
        }
        values[count] = (uint)val;
    }
    if (0 == count) {
        cli_parser_error("Expected TMI values list");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    for (mask = 0; NULL != (word = cli_parser_get_word(parserDesc, si++));) {
        size_t i;
        for (i = 0; i < CLI_ARRAY_SIZE(tag_mask); i++) {
            if (strequ(word, tag_mask[i].name)) {
                mask |= tag_mask[i].mask;
                break;
            }
        }
        if (i >= CLI_ARRAY_SIZE(tag_mask)) {
            cli_parser_error("Expected reporing TMI tags, any combination of: song, artist, album, ci, league, team, bias, market, all");
            CLI_RET_ERROR(PARSE_E_ARG);
        }
    }

    rc = sxm_seek_define((byte)mon_id, tmi, count, values, mask);

    if (SXM_E_OK == rc) {
        cli_printf("SEEK: monitor %d (re)defined successfully.", mon_id);
    } else {
        cli_printf("SEEK: monitor %d (re)definition failed. Error: %s", mon_id, audio_rc_to_string(rc));
    }

    CLI_RET_INT(0);
}

static Value *seek_undef_command(CliParserDesc parserDesc, int si) {
    int mon_id;
    const char * word;
    int rc;

    if (!cli_parser_get_int(parserDesc, si, &mon_id)) {
        if (NULL != (word = cli_parser_get_word(parserDesc, si)) && strequ("all", word)) {
            rc = sxm_seek_undefine_all();
            if (SXM_E_OK == rc) {
                cli_printf("SEEK: all monitors undefined successfully.");
            } else {
                cli_printf("SEEK: error undefining all monitors: %s", audio_rc_to_string(rc));
            }
        } else {
            cli_parser_error("Expected command argument: 'all' or a seek monitor id");
            CLI_RET_ERROR(PARSE_E_ARG);
        }
    } else {
        if (mon_id < SEEK_MIN_MONITOR_ID || SEEK_MAX_MONITOR_ID < mon_id) {
            cli_parser_error("Expected seek monitor id: %d..%d", SEEK_MIN_MONITOR_ID, SEEK_MAX_MONITOR_ID);
            CLI_RET_ERROR(PARSE_E_ARG);
        }
        rc = sxm_seek_undefine((byte)mon_id);
        if (SXM_E_OK == rc) {
            cli_printf("SEEK: monitor %d undefined successfully.", mon_id);
        } else {
            cli_printf("SEEK: error undefining monitor %d: %s", mon_id, audio_rc_to_string(rc));
        }
    }

    CLI_RET_INT(0);
}

static Value *seek_show_command(CliParserDesc parserDesc, int si) {
    int match_id;
    const char * word;
    int rc;

    if (!cli_parser_get_int(parserDesc, si, &match_id)) {
        if (NULL == (word = cli_parser_get_word(parserDesc, si)) || strequ("all", word)) {
            size_t count;
            rc = sxm_seek_extract_match_count(&count);
            if (SXM_E_OK == rc) {
                if (0 < count) {
                    SEEK_MATCH_STRUCT * matches = (SEEK_MATCH_STRUCT *)sxe_malloc(count * sizeof(*matches));
                    if (NULL != matches) {
                        size_t ext_count, i;
                        rc = sxm_seek_extract_match_list(matches, count, &ext_count);
                        if (SXM_E_OK == rc) {
                            cli_printf("SEEK: %u of %u matches extracted", ext_count, count);
                            for (i = 0; i < ext_count; i++) {
                                cli_printf("SEEK: record #%u, match %u:", i, matches[i].id);
                                show_seek(&matches[i].seek);
                            }
                        } else {
                            cli_printf("SEEK: error while extracting the list of %u matches: %s", count, audio_rc_to_string(rc));
                        }
                        sxe_free(matches);
                    } else {
                        cli_printf("SEEK: not enough memory to allocate a buffer for a list of %u matches", count);
                    }
                } else {
                    cli_printf("SEEK: no active matches, list is empty");
                }
            } else {
                cli_printf("SEEK: error while extracting the count of active matches: %s", audio_rc_to_string(rc));
            }
        } else {
            cli_parser_error("Expected command argument: 'all' or a list of match ids");
            CLI_RET_ERROR(PARSE_E_ARG);
        }
    } else {
        /* the first argument was a number (a match id), all others have to be numbers as well */
        SEEK_MATCH_STRUCT match;
        int i;

        for (i = si; NULL != cli_parser_get(parserDesc, i); i++) {
            if (!cli_parser_get_int(parserDesc, i, &match_id) || match_id < 0) {
                cli_parser_error("All match ids have to be non-negative numbers");
                CLI_RET_ERROR(PARSE_E_ARG);
            }
        }

        while (cli_parser_get_int(parserDesc, si++, &match_id)) {
            rc = sxm_seek_extract_match((uint)match_id, &match);
            if (SXM_E_OK == rc) {
                cli_printf("SEEK: match %d:", match_id);
                show_seek(&match.seek);
            } else {
                cli_printf("SEEK: error while extracting the match %d: %s", match_id, audio_rc_to_string(rc));
            }
        }
    }

    CLI_RET_INT(0);
}

static Value *seek_count_command(CliParserDesc parserDesc, int si) {
    int rc;
    size_t count;
    UNUSED_VAR(si);
    rc = sxm_seek_extract_match_count(&count);
    if (SXM_E_OK == rc) {
        cli_printf("SEEK: there are %u active matches", count);
    } else {
        cli_printf("SEEK: error while extracting the count of active matches: %s", audio_rc_to_string(rc));
    }

    CLI_RET_INT(0);
}

static Value *seek_help_command(CliParserDesc parserDesc, int si);

/* used for seek help sub menu */
static Prefix seek_commands[] = {
    { "cbon", seek_cbon_command, "turn on seek application level callbacks" },
    { "cboff", seek_cboff_command, "turn off seek application level callbacks" },
    { "def", seek_def_command, "define seek monitor (<monitor-id> song|artist|league|team|market <values...> [all][song][artist][album][ci][league][team][bias][market])" },
    { "undef", seek_undef_command, "undefine a seek monitor or all monitors (<monitor-id>|all)" },
    { "show", seek_show_command, "show a match or all matches ([<match-id>|all]), 'all' is the default option" },
    { "count", seek_count_command, "get active seek matches count" },
    { "help", seek_help_command, "print this text" },
    { NULL, NULL, NULL }
};

static Value *seek_help_command(CliParserDesc parserDesc, int si) {
    UNUSED_VAR(si);

    cli_print_help(seek_commands);
    CLI_RET_INT(0);
}

static Value *seek_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "audio seek", si, seek_commands);
}

/* used for tm help sub menu */
static Prefix tm_commands[] = {
    { "cbon", NULL, "turn on tm application level callbacks" },
    { "cboff", NULL, "turn off tm application level callbacks" },
    { "show", NULL, "display tm ir buffer contents" },
    { "def", NULL, "define tm channel" },
    { "undef", NULL, "undefine tm channel" },
    { "tune", NULL, "tune tm channel" },
    { "chshow", NULL, "show currently playing tm channel" },
#if SXM_USE_WBMD_IR
    { "req", NULL, "issue request [live][play][pause][next][prev][start][pbid][toff][nres][pres][sres][pidres][tres][mref][mrefres]" },
#else 
    { "req", NULL, "issue request [live][play][pause][next][prev][start][pbid][toff][nres][pres][sres][pidres][tres]" },
#endif
    { "ldispon", NULL, "display tm ir buffer contents every time content changes" },
    { "ldispoff", NULL, "don't display tm ir buffer contents every time content changes" },
    { "pbdispon", NULL, "display tm playback progress info" },
    { "pbdispoff", NULL, "don't display tm ir playback progress info" },
    { "overrset", NULL, "set overrides[tmChNum][fta][skp][lck][mat][uns]" },
    { "overrget", NULL,"get overrided[tmChNum][fta][skp][lck][mat][uns]" },
    { "help", NULL, "print this text" },
    { NULL, NULL, NULL }
};

static Value *tm_command(CliParserDesc parserDesc, int si) {

    int rc = 0;
    INT16 timeOffset = 0;
    UINT16 playbackId = 0;
#if SXM_USE_WBMD_IR
    UINT16 mref = 0;
#endif
    TM_REQ_STATUS status;
    int status1;
    int temp;
    int tmChanNum;
    ushort aSids[TM_MAX_SID_COUNT_PER_TUNEMIX_CH];
    ushort badSids[TM_MAX_SID_COUNT_PER_TUNEMIX_CH];
    int sidCount, badSidCount;
    TM_CUR_CHANNEL_INFO_STRUCT tmChannel;
    int fta, skp, lck, mat, uns, punr;
    char *cmd = cli_parser_get_word(parserDesc, si);
        
#if SXM_USE_IGS
    /* set up data storage */    
    tmChannel.irChannelObj.logo = &im_logo;
    tmChannel.irChannelObj.background = &im_background;
#endif

    if (cmd == NULL) {
        cli_parser_error("Expected command");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if (strequ(cmd, "cbon")) {
        sxm_tm_application_callback_enable(TRUE);
        cli_printf("TM service callback turned on");
    } else if (strequ(cmd, "cboff")) {
        sxm_tm_application_callback_enable(FALSE);
        cli_printf("TM service callback turned off");
    } else if (strequ(cmd, "show")) {
        /* display current tm ir list */
        audio_display_tm_ir_list();

    } else if (strequ(cmd, "def")) {
        if (cli_parser_get_int(parserDesc, si + 1, (int *) &tmChanNum)) {
            for (sidCount = 0; sidCount < TM_MAX_SID_COUNT_PER_TUNEMIX_CH; sidCount++) {
                int sid;

                if ((cli_parser_get_int(parserDesc, si + 2 + sidCount, &sid)) == 0) {
                    break;
                }
                aSids[sidCount] = (ushort)sid;
            }

            if (sidCount == 0) {
                cli_printf("Empty sid list in request.");
            }

            /* issue configuration request */
            status = sxm_tm_channel_define((UINT8) tmChanNum, sidCount, aSids, &badSidCount, badSids);
            if (status == TM_REQ_SUCCESS) {
                cli_printf("TM channel define good.");
            } else {
                cli_printf("TM channel define failed. Error: %s", audio_tm_req_status_to_string(status));
            }
        } else {
            cli_printf("Invalid value for tune mix channel field.");
        }
    } else if (strequ(cmd, "undef")) {
        if (cli_parser_get_int(parserDesc, si + 1, (int *) &tmChanNum)) {
            status = sxm_tm_channel_undefine((UINT8)tmChanNum);
            if (status == TM_REQ_SUCCESS) {
                cli_printf("TM channel undefine good.");
            } else {
                cli_printf("TM channel undefine failed. Error: %s", audio_tm_req_status_to_string(status));
            }
        } else {
            cli_printf("Invalid value for tune mix channel field.");
        }
    } else if (strequ(cmd, "tune")) {
        if (cli_parser_get_int(parserDesc, si + 1, (int *) &tmChanNum)) {
            status = sxm_tm_channel_tune((UINT8)tmChanNum);
            if (status == TM_REQ_SUCCESS) {
                cli_printf("TM channel tune good.");
            } else {
                cli_printf("TM channel tune failed. Error: %s", audio_tm_req_status_to_string(status));
            }
        } else {
            cli_printf("Invalid value for tune mix channel field.");
        }
    } else if (strequ(cmd, "chshow")) {
        status1 = sxm_tm_extract_cur_tm_channel(&tmChannel);
        if (status1 == SXM_E_OK) {
            /* display channel */
            show_channel(sxm_sxi_chno_to_sid(tmChannel.irChannelObj.channel.id), &tmChannel.irChannelObj.channel);
        } else {
            cli_printf("TM cur channel extract failed. Error: %s", audio_rc_to_string(status1));
        }
    } else if (strequ(cmd, "req")) {
        char *pCmd = cli_parser_get_word(parserDesc, si + 1);
        TM_REQ_TYPE reqType;

        if (pCmd == NULL) {
            cli_parser_error("Expected request type");
            CLI_RET_ERROR(PARSE_E_ARG);
        }

        if (strequ(pCmd, "live")) {
            reqType = TM_LIVE;
        } else if (strequ(pCmd, "play")) {
            reqType = TM_PLAY;
        } else if (strequ(pCmd, "pause")) {
            reqType = TM_PAUSE;
        } else if (strequ(pCmd, "next")) {
            reqType = TM_NEXT;
        } else if (strequ(pCmd, "prev")) {
            reqType = TM_PREV;
        } else if (strequ(pCmd, "start")) {
            reqType = TM_JUMP_TO_START;
        } else if (strequ(pCmd, "pbid")) {
            if (cli_parser_get_int(parserDesc, si + 2, (int *) &temp)) {
                reqType = TM_JUMP_TO_PLAYBACK_ID;
                playbackId = (UINT16) temp;
            } else {
                cli_parser_error("TM: Invalid value for playback id field.");
                CLI_RET_ERROR(PARSE_E_ARG);
            }
#if SXM_USE_WBMD_IR
        } else if (strequ(pCmd, "mref")) {
            if (cli_parser_get_int(parserDesc, si + 2, (int *) &temp)) {
                reqType = TM_JUMP_TO_MREF;
                mref = (UINT16)temp;
            } else {
                cli_parser_error("TM: Invalid value for mref field.");
                CLI_RET_ERROR(PARSE_E_ARG);
            }
#endif
        } else if (strequ(pCmd, "toff")) {
            if (cli_parser_get_int(parserDesc, si + 2, (int *) &temp)) {
                reqType = TM_JUMP_TO_TIME_OFFSET;
                timeOffset = (INT16)temp;
            } else {
                cli_parser_error("TM: Invalid value for time offset field.");
                CLI_RET_ERROR(PARSE_E_ARG);
            }
        } else if (strequ(pCmd, "nres")) {
            reqType = TM_JUMP_NEXT_RESUME;
        } else if (strequ(pCmd, "pres")) {
            reqType = TM_JUMP_PREV_RESUME;
        } else if (strequ(pCmd, "sres")) {
            reqType = TM_JUMP_TO_START_RESUME;
        } else if (strequ(pCmd, "pidres")) {
            if (cli_parser_get_int(parserDesc, si + 2, (int *) &temp)) {
                reqType = TM_JUMP_TO_PLAYBACK_ID_RESUME;
                playbackId = (UINT16) temp;
            } else {
                cli_parser_error("TM: Invalid value for playback id field.");
                CLI_RET_ERROR(PARSE_E_ARG);
            }
#if SXM_USE_WBMD_IR
        } else if (strequ(pCmd, "mrefres")) {
             if (cli_parser_get_int(parserDesc, si + 2, (int *) &temp)) {
                reqType = TM_JUMP_TO_MREF_RESUME;
                mref = (UINT16)temp;
            } else {
                cli_parser_error("TM: Invalid value for mref field.");
                CLI_RET_ERROR(PARSE_E_ARG);
            }
#endif
        } else if (strequ(pCmd, "tres")) {
            if (cli_parser_get_int(parserDesc, si + 2, (int *) &temp)) {
                reqType = TM_JUMP_TO_TIME_OFFSET_RESUME;
                timeOffset = (INT16)temp;
            } else {
                cli_parser_error("TM: Invalid value for time offset field.");
                CLI_RET_ERROR(PARSE_E_ARG);
            }
        } else {
            cli_parser_error("Invalid request");
            CLI_RET_ERROR(PARSE_E_ARG);
        }

#if SXM_USE_WBMD_IR
        status = sxm_tm_issue_op_req_wbmd(reqType, timeOffset, playbackId, mref);
#else
        status = sxm_tm_issue_op_req(reqType, timeOffset, playbackId);
#endif
        if (status == TM_REQ_SUCCESS) {
            cli_printf("TM: mode request good.");
        } else {
            cli_printf("TM mode request failed: Error: %s", audio_tm_req_status_to_string(status));
            CLI_RET_INT(SXM_E_INVAL);
        }
    } else if (strequ(cmd, "ldispon")) {
        tmirlisdispon = 1;
        cli_printf("TM service automatic IR list display turned on when list content updated");
    } else if (strequ(cmd, "ldispoff")) {
        tmirlisdispon = 0;
        cli_printf("TM service automatic IR list display turned off when list content updated");

    } else if (strequ(cmd, "pbdispoff")) {
        tmirplayinfodispon = 0;
        cli_printf("TM service automatic IR playback info display turned off");
    } else if (strequ(cmd, "pbdispon")) {
        tmirplayinfodispon = 1;
        cli_printf("TM service automatic IR playback info display turned on");
    } else if (strequ(cmd, "overrset")) {

        if (cli_parser_get_int(parserDesc, si + 1, (int *) &tmChanNum)) {

            if ((cli_parser_get_int(parserDesc, si + 2, (int *) &fta)) && (cli_parser_get_int(parserDesc, si + 3, (int *) &skp)) && (cli_parser_get_int(parserDesc, si + 4, (int *) &lck))
                    && (cli_parser_get_int(parserDesc, si + 5, (int *) &mat)) && (cli_parser_get_int(parserDesc, si + 6, (int *) &uns))
                    && (cli_parser_get_int(parserDesc, si + 6, (int *) &punr))) {

                status1 = sxm_tm_set_overrides((UINT8) tmChanNum, (BOOL) fta, (BOOL) skp, (BOOL) lck, (BOOL) mat, (BOOL) uns, (BOOL) punr);
                if (status1 == TM_REQ_SUCCESS) {
                    cli_printf("TM overrides set good.");
                } else {
                    cli_printf("TM overrides set failed. Error: %s", audio_tm_req_status_to_string((TM_REQ_STATUS)status1));
                }
            } else {
                cli_printf("Invalid value for tune mix overrides field.");
            }
        } else {
            cli_printf("Invalid value for tune mix channel field.");
        }
    } else if (strequ(cmd, "overrget")) {
        if (cli_parser_get_int(parserDesc, si + 1, (int *) &tmChanNum)) {
            if ((status = sxm_tm_get_overrides((UINT8) tmChanNum, (BOOL *) &fta, (BOOL *) &skp, (BOOL *) &lck, (BOOL *) &mat, (BOOL *) &uns,
                    (BOOL *) &punr)) == TM_REQ_SUCCESS) {
                cli_printf("TM overrides get good. fta = %x skp = %x lck = %x mat = %x uns = %x punr = %x", fta, skp, lck, mat, uns, punr);
            } else {
                cli_printf("TM overrides get failed. Error: %s", audio_tm_req_status_to_string(status));
            }
        } else {
            cli_printf("Invalid value for tune mix channel field.");
        }
    } else if (strequ(cmd, "help")) {
        cli_print_help(tm_commands);
    } else {
        cli_parser_error("Invalid command");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    CLI_RET_INT(rc);
}

/* used for twn help sub menu */
static Prefix twn_commands[] = { 
    { "config", NULL, "config twn service ([market broadcast id])" }, 
    { "cbon", NULL, "turn on twn application level callbacks" }, 
    { "cboff", NULL, "turn off twn application level callbacks" }, 
    { "status", NULL, "check twn bulletin status" }, 
    { "req", NULL, "issue request [bulstart][bulabort][play][pause][next][prev][start][toff][nres][pres][sres][tres]" }, 
    { "pbdispon", NULL, "display twn playback progress info" }, 
    { "pbdispoff", NULL, "don't display twn playback progress info" }, 
    { "show", NULL, "display market id/name info" }, 
    { "show1", NULL, "display complete market id/name info" }, 
    { "help", NULL, "print this text" }, 
    { NULL, NULL, NULL } 
};

static Value *twn_command(CliParserDesc parserDesc, int si) {
#define MAX_MARET_ID_LIST_SIZE 100
    int rc = 0, i;
    int marketIdCount;
    int actMarketIdListSize;
    UINT16 marketIdList[MAX_MARET_ID_LIST_SIZE];
    char marketName[SXI_TRAFFIC_WEATHER_NAME_MAX];
    INT16 timeOffset = 0;
    TWN_REQ_STATUS status;
    int marketBroadcastId;
    int temp;
    SXMTraffic *pInfo;
    TWN_BULLETIN_STATUS status1;

    char *cmd = cli_parser_get_word(parserDesc, si);

    if (cmd == NULL) {
        cli_parser_error("Expected command");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if (strequ(cmd, "config")) {
        if (cli_parser_get_int(parserDesc, si + 1, (int *) &marketBroadcastId)) {
            /* issue configuration request */
            status = sxm_twn_configure((UINT16) marketBroadcastId);
            if (status == TWN_REQ_SUCCESS) {
                cli_printf("TWN service configure request good.");
            } else {
                cli_printf("TWN service configure request failed.");
            }
        } else {
            cli_printf("Invalid value for market broadcast id.");
        }
    } else if (strequ(cmd, "cbon")) {
        sxm_twn_application_callback_enable(TRUE);
        cli_printf("TWN service callback turned on");
    } else if (strequ(cmd, "cboff")) {
        sxm_twn_application_callback_enable(FALSE);
        cli_printf("TWN service callback turned off");
    } else if (strequ(cmd, "status")) {
        if (sxm_twn_extract_bulletin_status(&status1) == SXM_E_OK) {
            cli_printf("TWN bulletin status: %s", audio_twn_bulletin_status_to_string(status1));
        } else {
            cli_printf("TWN: Unable to extract bulletin status.");
        }
    } else if (strequ(cmd, "req")) {
        char *pCmd = cli_parser_get_word(parserDesc, si + 1);
        TWN_REQ_TYPE reqType;

        if (pCmd == NULL) {
            cli_parser_error("Expected request type");
            CLI_RET_ERROR(PARSE_E_ARG);
        }
        if (strequ(pCmd, "bulstart")) {
            reqType = TWN_BULLETIN_PLAYBACK_START;
        } else if (strequ(pCmd, "bulabort")) {
            reqType = TWN_BULLETIN_PLAYBACK_ABORT;
        } else if (strequ(pCmd, "play")) {
            reqType = TWN_PLAY;
        } else if (strequ(pCmd, "pause")) {
            reqType = TWN_PAUSE;
        } else if (strequ(pCmd, "next")) {
            reqType = TWN_NEXT;
        } else if (strequ(pCmd, "prev")) {
            reqType = TWN_PREV;
        } else if (strequ(pCmd, "start")) {
            reqType = TWN_JUMP_TO_START;
        } else if (strequ(pCmd, "toff")) {
            if (cli_parser_get_int(parserDesc, si + 2, (int *) &temp)) {
                reqType = TWN_JUMP_TO_TIME_OFFSET;
                timeOffset = (INT16)temp;
            } else {
                cli_parser_error("TWN: Invalid value for time offset field.");
                CLI_RET_ERROR(PARSE_E_ARG);
            }
        } else if (strequ(pCmd, "nres")) {
            reqType = TWN_JUMP_NEXT_RESUME;
        } else if (strequ(pCmd, "pres")) {
            reqType = TWN_JUMP_PREV_RESUME;
        } else if (strequ(pCmd, "sres")) {
            reqType = TWN_JUMP_TO_START_RESUME;
        } else if (strequ(pCmd, "tres")) {
            if (cli_parser_get_int(parserDesc, si + 2, (int *) &temp)) {
                reqType = TWN_JUMP_TO_TIME_OFFSET_RESUME;
                timeOffset = (INT16)temp;
            } else {
                cli_parser_error("TWN: Invalid value for time offset field.");
                CLI_RET_ERROR(PARSE_E_ARG);
            }
        } else {
            cli_parser_error("Invalid request");
            CLI_RET_ERROR(PARSE_E_ARG);
        }

        status = sxm_twn_issue_op_req(reqType, timeOffset);

        if (status == TWN_REQ_SUCCESS) {
            cli_printf("TWN: mode request good.");
        } else {
            cli_printf("TWN mode request failed: Error: %s", audio_twn_req_status_to_string(status));
            CLI_RET_INT(SXM_E_INVAL);
        }
    } else if (strequ(cmd, "pbdispoff")) {
        twnplayinfodispon = 0;
        cli_printf("TWN service automatic playback info display turned off");
    } else if (strequ(cmd, "pbdispon")) {
        twnplayinfodispon = 1;
        cli_printf("TWN service automatic playback info display turned on");
    } else if (strequ(cmd, "show")) {
       
        if (sxm_twn_begin() == SXM_E_OK) {
            if (sxm_twn_extract_market_id_count(&marketIdCount) == SXM_E_OK) {
                if (sxm_twn_extract_market_id_list(marketIdList, MAX_MARET_ID_LIST_SIZE, &actMarketIdListSize) == SXM_E_OK) {
                    cli_printf("TWN: Market Count = %d", actMarketIdListSize);
                    for (i = 0; i < actMarketIdListSize; i++) {
                        if (sxm_twn_extract_market_name(marketName, marketIdList[i]) == SXM_E_OK) {
                            cli_printf("TWN: market id = %d market name = %s", marketIdList[i], marketName);
                        } else {
                            cli_printf("TWN: unable to retrieve market id name for maket id %d", marketIdList[i]);
                        }
                    }
                } else {
                    cli_printf("TWN: unable to retrieve market id list");
                }
            } else {
                 cli_printf("TWN: unable to retrieve market id count");
            }
            if (sxm_twn_end() != SXM_E_OK) {
                cli_printf("TWN: sxm_twn_end() returned error");
            }
        } else {
            cli_printf("TWN: sxm_twn_begin() returned error");
        }
    } else if (strequ(cmd, "show1")) {
       
        if (sxm_twn_begin() == SXM_E_OK) {
            if (sxm_twn_extract_market_id_count(&marketIdCount) == SXM_E_OK) {

                pInfo = (SXMTraffic *)sxe_malloc((uint)marketIdCount * sizeof(SXMTraffic));
                if (pInfo != NULL) {

                    if (sxm_twn_extract_market_info(pInfo, marketIdCount, &actMarketIdListSize) == SXM_E_OK) {
                        for (i = 0; i < actMarketIdListSize; i++) {
                            cli_printf("TWN: # = %d id = %d full = %s abr = %s",i, pInfo[i].id, pInfo[i].full, pInfo[i].abbr); 
                        }
                    } else {
                        cli_printf("TWN: unable to extract market info");
                    }

                    sxe_free(pInfo);

                } else {
                    cli_printf("TWN: unable to allocate market info");
                }
            } else {
                 cli_printf("TWN: unable to retrieve market id count");
            }
            if (sxm_twn_end() != SXM_E_OK) {
                cli_printf("TWN: sxm_twn_end() returned error");
            }
        } else {
            cli_printf("TWN: sxm_twn_begin() returned error");
        }
    } else if (strequ(cmd, "help")) {
        cli_print_help(twn_commands);
    } else {
        cli_parser_error("Invalid command");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    CLI_RET_INT(rc);
}

/* used for gz help sub menu */
static Prefix gz_commands[] = { 
    { "cbon", NULL, "turn on gz application level callbacks" }, 
    { "cboff", NULL, "turn off gz application level callbacks" },
    { "show", NULL, "show gz list" }, 
    { "help", NULL, "print this text" }, 
    { NULL, NULL, NULL } 
};

static Value *gz_command(CliParserDesc parserDesc, int si) {

    int rc = 0;

    char *cmd = cli_parser_get_word(parserDesc, si);

    if (cmd == NULL) {
        cli_parser_error("Expected command");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if (strequ(cmd, "cbon")) {
        sxm_gz_application_callback_enable(TRUE);
        cli_printf("GZ service callback turned on");
    } else if (strequ(cmd, "cboff")) {
        sxm_gz_application_callback_enable(FALSE);
        cli_printf("GZ service callback turned off");
    } else if (strequ(cmd, "show")) {
        /* display current ir list */
        audio_display_gz_list();
    } else if (strequ(cmd, "help")) {
        cli_print_help(gz_commands);
    }

    CLI_RET_INT(rc);
}


/* used for audio mode tracker help sub menu */
static Prefix amt_commands[] = { 
    { "show", NULL, "show current audio mode" }, 
    { "help", NULL, "print this text" }, 
    { NULL, NULL, NULL } 
};

static Value *amt_command(CliParserDesc parserDesc, int si) {

    int rc = 0;
    CURRENT_AUDIO_MODE curAudioMode;
    char *cmd = cli_parser_get_word(parserDesc, si);

    if (cmd == NULL) {
        cli_parser_error("Expected command");
        CLI_RET_ERROR(PARSE_E_ARG);
    }
    
    if (strequ(cmd, "show")) {
            if (sxm_audio_mode_tracker_get_active_mode(&curAudioMode)) {
                cli_printf("AMT: Current Audio Mode %s", cur_audio_mode_to_string(curAudioMode));
            } else {
                cli_printf("AMT: Unable to get current audio mode");
                CLI_RET_INT(SXM_E_INVAL);
            }
    } else if (strequ(cmd, "help")) {
        cli_print_help(amt_commands);
    }

    CLI_RET_INT(rc);
}


static Value *audio_enable_diag_signal_command(CliParserDesc parserDesc, int si) {

    int rc;

    UNUSED_VAR(si);

    /* enable diagnostic signal status collection */
    rc = sxm_audio_enable_diag_signal_status();

       if(rc == SXM_E_OK)
            diagsignalstrenghdispon = 1;
       else
        cli_printf("FAILURE: Signal Enable Diagnostic Mode Command");

    CLI_RET_INT(rc);
}


static Value *audio_disable_diag_signal_command(CliParserDesc parserDesc, int si) {

   int rc;

    UNUSED_VAR(si);

    /* disable diagnostic signal status collection */
    rc = sxm_audio_disable_diag_signal_status();
    diagsignalstrenghdispon = 0;

    if(rc != SXM_E_OK)
        cli_printf("FAILURE: Signal Disable Diagnostic Mode Command");

    CLI_RET_INT(rc);
}

static Value *audio_chan_lock_command(CliParserDesc parserDesc, int si) {

    int rc = 0;
    int sidCount, i;
    uint sidList[SXI_SP_MAX_SID];

    for (sidCount = 0; sidCount < SXI_SP_MAX_SID; sidCount++) {
        int sid;

        if ((cli_parser_get_int(parserDesc, si + sidCount, &sid)) == 0) {
            break;
        }
        if ((0 < sid) && (sid <= SXI_SP_MAX_SID)) {
            sidList[sidCount] = (uint)sid;
        } else {
            cli_printf("Invalid SID %d", sid);
            CLI_RET_INT(SXM_E_INVAL);
        }
    }

    memset(&(lock_skip_attr.locked), 0, sizeof(lock_skip_attr.locked));

    if (sidCount != 0) {
        for (i = 0; i < sidCount; i++) {
            uint index, bit;

            cli_printf("Locking %d", sidList[i]);
            index = ((uint)CLI_ARRAY_SIZE(lock_skip_attr.locked) - 1u - (sidList[i] / ((uint)sizeof(lock_skip_attr.locked[0]) * 8u)));
            bit = sidList[i] % (sizeof(lock_skip_attr.locked[0]) * 8u);
            CLI_BITSET(lock_skip_attr.locked[index], bit);
        }
    } else {
        cli_printf("Unlocking all");
    }

    if ((rc = sxm_audio_set_lock(&lock_skip_attr)) != SXM_E_OK) {
        cli_sdk_error("sxm_audio_set_lock", rc);
    }

    CLI_RET_INT(rc);
}

static Value *audio_chan_get_lock_command(CliParserDesc parserDesc, int si) {

    uint sidCount = 0, i, sidList[SXI_SP_MAX_SID];

    UNUSED_VAR(si);

    for (i = 0; i < SXI_SP_MAX_SID; i++) {
        uint index, bit;

        index = ((uint)CLI_ARRAY_SIZE(lock_skip_attr.locked) - 1u - (i / ((uint)sizeof(lock_skip_attr.locked[0]) * 8u)));
        bit = i % (sizeof(lock_skip_attr.locked[0]) * 8u);
        if (CLI_ISBITSET(lock_skip_attr.locked[index], bit)) {
            sidList[sidCount++] = i;
        }
    }

    if (sidCount != 0) {
        cli_printf("Locked %d SIDs:", sidCount);

        for (i = 0; i < sidCount; i++) {
            cli_printf("SID %d", sidList[i]);
        }
    }
    else {
        cli_printf("No SIDs locked");
    }

    CLI_RET_INT(SXM_E_OK);
}

static Value *audio_chan_skip_command(CliParserDesc parserDesc, int si) {

    int rc = 0;
    int sidCount, i;
    uint sidList[SXI_SP_MAX_SID];

    for (sidCount = 0; sidCount < SXI_SP_MAX_SID; sidCount++) {
        int sid;

        if ((cli_parser_get_int(parserDesc, si + sidCount, &sid)) == 0) {
            break;
        }
        if ((0 < sid) && (sid <= SXI_SP_MAX_SID)) {
            sidList[sidCount] = (uint)sid;
        }
        else {
            cli_printf("Invalid SID %d", sid);
            CLI_RET_INT(SXM_E_INVAL);
        }
    }

    memset(&(lock_skip_attr.skipped), 0, sizeof(lock_skip_attr.skipped));

    if (sidCount != 0) {
        for (i = 0; i < sidCount; i++) {
            uint index, bit;

            cli_printf("Skipping %d", sidList[i]);
            index = ((uint)CLI_ARRAY_SIZE(lock_skip_attr.skipped) - 1u - (sidList[i] / ((uint)sizeof(lock_skip_attr.skipped[0]) * 8u)));
            bit = sidList[i] % (sizeof(lock_skip_attr.skipped[0]) * 8);
            CLI_BITSET(lock_skip_attr.skipped[index], bit);
        }
    }
    else {
        cli_printf("Unskipping all");
    }

    if ((rc = sxm_audio_set_lock(&lock_skip_attr)) != SXM_E_OK) {
        cli_sdk_error("sxm_audio_set_lock", rc);
    }

    CLI_RET_INT(rc);
}

static Value *audio_chan_get_skip_command(CliParserDesc parserDesc, int si) {

    uint sidCount = 0, i, sidList[SXI_SP_MAX_SID];

    UNUSED_VAR(si);
    for (i = 0; i < SXI_SP_MAX_SID; i++) {
        uint index, bit;

        index = ((uint)CLI_ARRAY_SIZE(lock_skip_attr.skipped) - 1u - (i / ((uint)sizeof(lock_skip_attr.skipped[0]) * 8u)));
        bit = i % (sizeof(lock_skip_attr.skipped[0]) * 8u);
        if (CLI_ISBITSET(lock_skip_attr.skipped[index], bit)) {
            sidList[sidCount++] = i;
        }
    }

    if (sidCount != 0) {
        cli_printf("Skipped %d SIDs:", sidCount);

        for (i = 0; i < sidCount; i++) {
            cli_printf("SID %d", sidList[i]);
        }
    }
    else {
        cli_printf("No SIDs skipped");
    }

    CLI_RET_INT(SXM_E_OK);
}

static Value *sxi_report_command(CliParserDesc parserDesc, int si) {

    typedef struct {
        const char * option;
        uint mask;
    } OptionMask;

    static const OptionMask options[] = {
        { "timeout",    SXI_REPORT_CMD_TIMEOUT },
        { "la",         SXI_REPORT_LOOK_AHEAD },
        { "ipdau",      SXI_REPORT_IPDEVAUTH },
        { "aust",       SXI_REPORT_AUTHSTATE },
        { "smon",       SXI_REPORT_SMON },
        { "dbg",        SXI_REPORT_DEBUG },
        { "mem",        SXI_REPORT_MEMORY },
        { "fa",         SXI_REPORT_FA },
        { "none",       SXI_REPORT_NONE },
    };

    const char * word;
    uint mask = SXI_REPORT_NONE;
    uint xor_mask = SXI_REPORT_NONE;
    size_t i;

    if (NULL != (word = cli_parser_get_word(parserDesc, si))) {
        if (strequ("all", word)) {
            word = cli_parser_get_word(parserDesc, ++si);
            if (NULL == word) {
                mask = SXI_REPORT_ALL;
            } else if (strequ("but", word)) {
                if (NULL == cli_parser_get_word(parserDesc, ++si)) {
                    cli_parser_error("At least one argument expected after 'but'");
                    CLI_RET_ERROR(PARSE_E_ARG);
                }
                xor_mask = SXI_REPORT_ALL;      /* negative logic will be applied */
            } else {
                cli_parser_error("Expected 'but' or nothing after 'all'");
                CLI_RET_ERROR(PARSE_E_ARG);
            }
        }
        while (NULL != (word = cli_parser_get_word(parserDesc, si++))) {
            for (i = 0; i < CLI_ARRAY_SIZE(options); i++) {
                if (strequ(options[i].option, word)) {
                    mask |= options[i].mask;
                    break;
                }
            }
            if (i >= CLI_ARRAY_SIZE(options)) {
                cli_parser_error("Invalid argument '%s'", word);
                CLI_RET_ERROR(PARSE_E_ARG);
            }
        }

        sxi_report_cfg = mask ^ xor_mask;
        cli_printf("New SXi reporting mask applied");
    }

    CLI_RET_INT(0);
}

static Prefix commands[] = {
    {"collect", audio_collect_command, "[int].  display various callbacks"},
    {"debug", audio_debug_command, "[debug].  change the debug level on the audio module"},
    {"help", help_command, "print this text"},
    {"ignore", audio_ignore_command, "[int].  stop displaying various callbacks"},
    {"start", audio_start_command, "[debug][sid][overrides][volume][mute].  start the audio service"},
    {"status", audio_status_command, "show the status of the audio module"},
    {"stop", audio_stop_command, "[power mode] [/all]. stop the audio service and all other started services, if '/all' specified"},
    { "getcontent", audio_get_content_command, "Get content object for a sid" }, 
    { "getchannel", audio_get_channel_command, "Get channel object for a sid" }, 
    { "setvolume", audio_set_volume_command, "Set the volume" },
    { "tunesten", audio_enable_tune_start_command, "Enable Tune Start" },
    { "tunestds", audio_disable_tune_start_command, "Disable Tune Start" },
    { "setfav", audio_set_smart_favorite_command, "set smart favorite" },
    { "chbrowse", audio_channel_browse_command, "browse channels" },
    { "reset", audio_reset_command, "reset audio" },
    {"time", audio_time_command, "UTC offset"},
    {"tune", audio_tune_command, "tune to a channel"},
    {"test", audio_test_command, "general test command"},
    {"scanst", audio_channel_scan_start_command, "start channel scan"},
    {"scanfwd", audio_channel_scan_forward_command, "forward  scan direction"},
    {"scanrev", audio_channel_scan_reverse_command, "forward  scan direction"},
    {"scansp", audio_channel_scan_stop_command, "stop channel scan"},
    {"scan1cat", audio_channel_scan_first_channel_in_cat_command, "scan the first channel in each category"},
    { "catlist", audio_category_list_command, " get category list command"},
    { "cat", audio_category_command, " get category command [category]"},
    { "chnlist", audio_channel_list_command, " get channel list command [category]"},
    { "chnidlist", audio_channel_id_list_command, " get channel ID list command [category]"},
    { "chnidNamelist", audio_channel_id_name_list_command, " get channel ID/Name list command [category]"},
    { "tuneadv", audio_tune_command_adv, "advanced tune to a channel [catup][catdown][chup][chdown][[chequ][ch#]][[sidequ][sid#]][sidup][siddown]"},
    {"showsid",audio_show_sid_command, "Show current tuned SID" },
    { "get", get_command, "what. request object" },
    { "ir", ir_command, "Instant Replay commands" },
    { "ts", ts_command, "Tune Scan commands" },
    { "cs", cs_command, "Channel Scan commands" },
    { "twn", twn_command, "Traffic And Weather Now commands" },
    { "gz", gz_command, "Game Zone commands" },
    { "tm", tm_command, "Tune Mix commands" },
    { "sf", sf_command, "Sports Flash commands" },
    { "seek", seek_command, "Seek commands" },
    { "amt", amt_command, "Audio mode tracker commands" },
    { "radall",audio_get_radio_all_command,"Get all the radio objects"},
    { "radrad",audio_get_radio_radio_command,"Get SXMRadioObject"},
    { "radpack",audio_get_radio_package_command,"Get SXMAudioPackageObject"},
    { "radsub",audio_get_radio_subscription_command,"Get SXMAudioSubscriptionObject"},
    { "radtime",audio_get_radio_time_command,"Get SXMAudioTimeObject"},
    { "raddisplay",audio_get_radio_display_command,"Get SXMAudioDisplayObject"},
    { "radevent",audio_get_radio_event_command,"Get SXMAudioEventObject"},
    { "radsig",audio_get_radio_signal_command,"Get SXMAudioSignalObject"},
    { "diagsigen", audio_enable_diag_signal_command, "Enable Diagnostic Signal Status" },
    { "diagsigds", audio_disable_diag_signal_command, "Disable Diagnostic Signal Status" },
    { "chnlock", audio_chan_lock_command, "lock list of sids" },
    { "chnlockget", audio_chan_get_lock_command, "get the list of locked sids" },
    { "chnskip", audio_chan_skip_command, "skip list sids" },
    { "chnskipget", audio_chan_get_skip_command, "get the list of skipped sids" },
    { "hap", hap_command, "Host Audio Playback commands" },
    { "sxirepcfg", sxi_report_command, "Configures SXi reporting messages (all)|([all but] [timeout][la][ipdau][aust][smon][dbg][mem][fa][none])" },

    /////////////////////////////////////////////// wbmd stuff ///////////////////////////////////////////////
#if (SXM_USE_WBMD && SXM_USE_WBMD_AUDIO)
    { "startr", audio_start_command_retrofit, "[debug][sid][overrides][volume][mute].  start the audio retrofit service"},
    { "stopr", audio_stop_command_wbmd, "[power mode] [/all]. stop the audio retrofit service and all other started services, if '/all' specified"},
    { "startwbmd", audio_start_command_wbmd, "[debug][sid][overrides][volume][mute].  start the audio wbmd service"},
    { "stopwbmd", audio_stop_command_wbmd, "[power mode] [/all]. stop the audio wbmd service and all other started services, if '/all' specified"},
    { "catwbmd", audio_category_command_wbmd, "Get category command [category][(filter subsribed sid's) 1-yes 0 - no]"},
    { "catlistwbmd", audio_category_list_command_wbmd, "Get category list command [(filter subsribed sid's) 1-yes 0 - no]"},
    { "scatwbmd", audio_supercategory_command_wbmd, "Get super category command [supercategory]"},
    { "scatlistwbmd", audio_supercategory_list_command_wbmd, "Get supercategory list command"},
    { "chnlistwbmd", audio_channel_list_command_wbmd, "Get channel list for a specific category [category]"},
    { "chnwbmd", audio_channel_command_wbmd, "Get channel for a specific sid [sid][subFiter 0-no 1-yes][bckgnd 0-light 1-dark]"},
    { "getcontentwbmd", audio_get_content_command_wbmd, "Get content object for a specific sid [sid][backgn 0-light 1- dark]"}, 
    { "getnowplaycontentwbmd", audio_get_now_play_content_command_wbmd, "Get content for Now Playing object [backgn 0-light 1- dark]"}, 
#endif
    /////////////////////////////////////////////// wbmd stuff ///////////////////////////////////////////////
   
    { NULL, NULL, NULL }
};

static Value *help_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

Value *cli_audio_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "audio", si, commands);
}


#endif /* !SXM_USE_GEN8 */
