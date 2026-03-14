/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file CLIIvsm.c
 * \author Sergey Kotov
 * \date 8/18/2015
 *
 * Test Program for the SXM IVSM SDK
 *
 ******************************************************************************/

#include <sxm_build.h>
#if SXM_USE_IVSM
#include <sxm_ivsm.h>
#if (SXM_USE_GEN8)
#include <sxm_hap8.h>
#else
#include <sxm_hap.h>
#endif

#include <sxm_sdk_cli.h>

static SXMIVSMMessage retMsg;
static SXMIVSMAudioLogo retLogo;
static SXMIVSMAudioClip retClip;

static char textBuf[260];

static void ivsm_status_callback(int type, int param)
{
    cli_print_status("IVSM", type, param);
}

static void ivsm_update_callback(ptr dummy, byte updateMask)
{
    UNUSED_VAR(dummy);

    cli_printf("\n=================="
               "\nIVSM UPDATE: 0x%02X:"
               "\n==================",
               updateMask);

    if (0 != (updateMask & SXM_IVSM_UPDATE_TYPE_ASSIGNMENT))
    {
         cli_printf("ASSIGNMENT");
    }

    if (0 != (updateMask & SXM_IVSM_UPDATE_TYPE_MAIN_RECIPE))
    {
         cli_printf("MAIN_RECIPE");
    }

    if (0 != (updateMask & SXM_IVSM_UPDATE_TYPE_FTA_RECIPE))
    {
         cli_printf("FTA_RECIPE");
    }

    if (0 != (updateMask & SXM_IVSM_UPDATE_TYPE_AUDIO_CLIP))
    {
         cli_printf("AUDIO_CLIP");
    }

    if (0 != (updateMask & SXM_IVSM_UPDATE_TYPE_MESSAGE))
    {
         cli_printf("MESSAGE");
    }

    if (0 != (updateMask & SXM_IVSM_UPDATE_TYPE_CONFIG))
    {
         cli_printf("CONFIG");
    }

    if (0 != (updateMask & SXM_IVSM_UPDATE_TYPE_HIDE_FLAGS))
    {
         cli_printf("HIDE_FLAGS");
    }

    cli_printf("");
}

static const char* mtypeText(ushort mtype)
{
    const char *ret = "!INVALID!";

    switch (mtype)
    {
        case SXM_IVSM_MTYPE_UNDEFINED:
        {
            ret = "UNDEFINED";
        }
        break;

        case SXM_IVSM_MTYPE_TRIAL_WELCOME:
        {
            ret = "TRIAL_WELCOME";
        }
        break;

        case SXM_IVSM_MTYPE_END_OF_TRIAL:
        {
            ret = "END_OF_TRIAL";
        }
        break;

        case SXM_IVSM_MTYPE_WINBACK_GAWB:
        {
            ret = "WINBACK_GAWB";
        }
        break;

        case SXM_IVSM_MTYPE_FTA:
        {
            ret = "FTA";
        }
        break;

        case SXM_IVSM_MTYPE_SELF_ACTIVATE_TRIAL:
        {
            ret = "SELF_ACTIVATE_TRIAL";
        }
        break;

        case SXM_IVSM_MTYPE_SELF_PAY_ONBOARDING:
        {
            ret = "SELF_PAY_ONBOARDING";
        }
        break;

        case SXM_IVSM_MTYPE_SELF_PAY_ENGAGEMENT:
        {
            ret = "SELF_PAY_ENGAGEMENT";
        }
        break;

        case SXM_IVSM_MTYPE_SELF_PAY_NON_PAY:
        {
            ret = "SELF_PAY_NON_PAY";
        }
        break;

        case SXM_IVSM_MTYPE_SPECIAL_OFFER:
        {
            ret = "SPECIAL_OFFER";
        }
        break;

        case SXM_IVSM_MTYPE_SELF_PAY:
        {
            ret = "SELF_PAY";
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

static const char *dispTypeText(SXMIVSMMessageDisplayType type)
{
    const char *ret = "";

    switch (type)
    {
        case SXM_IVSM_DISP_TYPE_SUBS_NOTIFICATION:
        {
            ret = "SUBSCRIBER NOTIFICATION";
        }
        break;

        case SXM_IVSM_DISP_TYPE_ONE_TOUCH:
        {
            ret = "ONE TOUCH";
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

static const char * clipStatusText(SXMIVSMClipStatus status)
{
    const char *ret = "";

    switch (status)
    {
        case SXM_IVSM_CLIP_STATUS_EMPTY:
        {
            ret = "NOT SPECIFIED";
        }
        break;

        case SXM_IVSM_CLIP_STATUS_PENDING:
        {
            ret = "BEING COLLECTED";
        }
        break;

        case SXM_IVSM_CLIP_STATUS_COLLECTED:
        {
            ret = "AVAILABLE";
        }
        break;

        default:
        {
            ret = "!INVALID STATUS!";
        }
        break;
    };

    return ret;
}

static const char * ackTypeText(SXMIVSMAckType ackType)
{
    const char *ret = "";

    switch (ackType)
    {
        case SXM_IVSM_ACK_NORMAL:
        {
            ret = "NORMAL";
        }
        break;

        case SXM_IVSM_ACK_HIDE:
        {
            ret = "HIDE";
        }
        break;

        case SXM_IVSM_ACK_NONE:
        {
            ret = "NONE";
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

static int show_ivsm_assignment(const SXMIVSMAssignmentInfo *pInfo)
{
    int rc;
    SXMAudioSubscriptionObject subs;

    rc = sxm_audio_extract_subscription(&subs);
    if ((SXM_E_OK != rc) || (0 == (SXM_AUDIO_RADIO_SUBS & subs.valid)))
    {
        cli_sdk_error("sxm_audio_extract_subscription", rc);
    }
    else
    {
        SXMTime time;

        cli_printf("\nRECIPE ASSIGNMENT INFO:");

        if (0 == pInfo->assignmentReceiptTime)
        {
            cli_printf(" N/A");
        }
        else
        {
        cli_printf("=======================");

#if (!SXM_USE_GEN8)
        cli_printf("Radio ID:                   %s", subs.subscription.id);
        cli_printf("IVSM ID:                    0x%x", subs.subscription.ivsm_id);
#else
        cli_printf("Radio ID:                   %s", subs.subscription.idString);
        cli_printf("IVSM ID:                    0x%2x%02x%02x%02x%02x",
                   subs.subscription.ivsm_id[0], subs.subscription.ivsm_id[1],
                   subs.subscription.ivsm_id[2], subs.subscription.ivsm_id[3],
                   subs.subscription.ivsm_id[4]);
#endif

        sxm_time_decode(pInfo->assignmentReceiptTime, &time);
        cli_printf("Receipt Time:               %u (%02u/%02u/%04u %02u:%02u:%02u)",
                   (uint)pInfo->assignmentReceiptTime, time.mon, time.day,
                   time.year, time.hour, time.min, time.sec);

        cli_printf("Main Assignment Signature:  %u", pInfo->mainAssignmentSignature);
        cli_printf("Main Recipe ID:             %u", pInfo->mainRecipeId);
        cli_printf("Main Recipe Signature:      %u", pInfo->mainRecipeSignature);

        cli_printf("FTA Recipe ID:              %u", pInfo->ftaRecipeId);
        cli_printf("FTA Recipe Signature:       %u", pInfo->ftaRecipeSignature);

        sxm_time_decode(pInfo->audioRefDate, &time);
        cli_printf("Audio Ref Date:             %u (%02u/%02u/%04u %02u:%02u:%02u)",
                   pInfo->audioRefDate, time.mon, time.day, time.year,
                   time.hour, time.min, time.sec);

        sxm_time_decode(pInfo->dataRefDate, &time);
        cli_printf("Data Ref Date:              %u (%02u/%02u/%02u %02u:%02u:%02u)",
                   pInfo->dataRefDate, time.mon, time.day, time.year,
                   time.hour, time.min, time.sec);

        cli_printf("Saved FLAGS:                0x%X", pInfo->savedHideFlags);
        }

        cli_printf("\nHIDE FLAGS ASSIGNMENT INFO:");

        if (0 == pInfo->hideFlagsReceiptTime)
        {
            cli_printf(" N/A");
        }
        else
        {
        cli_printf("===========================");

        sxm_time_decode(pInfo->hideFlagsReceiptTime, &time);
        cli_printf("Receipt Time:   %u (%02u/%02u/%04u %02u:%02u:%02u)",
                   (uint)pInfo->assignmentReceiptTime, time.mon, time.day,
                   time.year, time.hour, time.min, time.sec);

        cli_printf("Signature:      %u", pInfo->hideFlagsSignature);

        cli_printf("Received FLAGS: 0x%X", pInfo->receivedHideFlags);
        }

        cli_printf("");
    }

    return rc;
}

static void show_ivsm_message(const SXMIVSMMessage *pMessage,
                              SXMIVSMAckType ackType,
                              const SXMIVSMAudioLogo *pLogo,
                              const SXMIVSMAudioClip *pClip)
{
    cli_printf("recipeId:   %u", pMessage->recipeId);
    cli_printf("seqNum:     %u", pMessage->seqNum);
    cli_printf("msgUid:     %u (MSG_ID: %u)",
               pMessage->msgUid, SXM_IVSM_UID_TO_MSG_ID(pMessage->msgUid));
    cli_printf("ackType:    %s", ackTypeText(ackType));

    if (0 != pMessage->endTime)
    {
        SXMTime time;
        sxm_time_decode(pMessage->endTime, &time);
        cli_printf("endTime:    %u (%02u/%02u/%04u %02u:%02u:%02u)",
               pMessage->endTime, time.mon, time.day, time.year,
               time.hour, time.min, time.sec);
    }
    else
    {
        cli_printf("endTime:    N/A");
    }

    cli_printf("msgType:    %s", mtypeText(pMessage->msgType));
    cli_printf("textShort:  %s", pMessage->textShort);
    cli_printf("textLong:   %s", pMessage->textLong);
    cli_printf("phone:      %s", pMessage->phone);
    cli_printf("tuneSid:    %u", pMessage->tuneSid);
    cli_printf("AUDIO LOGO IS %s", clipStatusText(pLogo->props.status));
    cli_printf("AUDIO CLIP IS %s", clipStatusText(pClip->props.status));
}

static void add_audio_data(const SXMIVSMAudioProps *pProps,
                           byte *pAudioData,
                           HAP_AUDIO_DATA *pHapAudioData)
{
    pHapAudioData->bitrate = pProps->bitrate;
    pHapAudioData->encoderType = pProps->encoderType;
    pHapAudioData->numDataBytes = pProps->numDataBytes;
    pHapAudioData->pData = pAudioData;

    pHapAudioData->deepCopy = FALSE;
}

static int extract_ivsm_message(SXMIVSMMessageDisplayType type)
{
    int rc;

    /* Abort previous playback */
    sxm_hap_abort_playback();

    rc = sxm_ivsm_extract_message(type, &retMsg, &retLogo, &retClip);
    if (rc == SXM_E_NOENT)
    {
        cli_printf("NO IVSM MESSAGE AVAILABLE");
    }
    else if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_ivsm_extract_message", rc);
    }
    else
    {
        HAP_AUDIO_DATA audioData[2];
        byte numAudioDataEntries = 0;
        SXMIVSMAckType ackType = sxm_ivsm_current_acknowledgment_type();

        cli_printf("%s message:", dispTypeText(type));
        show_ivsm_message(&retMsg, ackType, &retLogo, &retClip);

        /* Prepare audio logo and audio clip data for Host Audio Playback */
        if (SXM_IVSM_CLIP_STATUS_COLLECTED == retLogo.props.status)
        {
            add_audio_data(&retLogo.props,
                           retLogo.data,
                           &audioData[numAudioDataEntries++]);
        }
        if (SXM_IVSM_CLIP_STATUS_COLLECTED == retClip.props.status)
        {
            add_audio_data(&retClip.props,
                           retClip.data,
                           &audioData[numAudioDataEntries++]);
        }

        if (0 != numAudioDataEntries)
        {
            rc = sxm_hap_start_playback(audioData, numAudioDataEntries);
            if (rc != SXM_E_OK)
            {
                cli_sdk_error("sxm_hap_start_playback", rc);
            }
        }
    }

    return rc;
}

static int extract_int_cfgparam(SXMIVSMCfgIntParam cfgParam)
{
    int intParamVal;
    int rc = sxm_ivsm_config_get_int_param(cfgParam, &intParamVal);

    if (SXM_E_OK == rc)
    {
        cli_printf("Integer param value: %d", intParamVal);
    }
    else if (SXM_E_NOENT == rc)
    {
        cli_printf("CONFIGURATION PARAMETER IS NOT YET AVAILABLE");
    }
    else
    {
        cli_sdk_error("sxm_ivsm_config_get_int_param", rc);
    }

    return rc;
}

static int extract_text_cfgparam(SXMIVSMCfgTextParam cfgParam)
{
    int rc = sxm_ivsm_config_get_text_param(cfgParam,
                                            textBuf,
                                            CLI_ARRAY_SIZE(textBuf));
    if (SXM_E_OK == rc)
    {
        cli_printf("Text param value: %s", textBuf);
    }
    else if (SXM_E_NOENT == rc)
    {
        cli_printf("CONFIGURATION PARAMETER IS NOT YET AVAILABLE");
    }
    else
    {
        cli_sdk_error("sxm_ivsm_config_get_text_param", rc);
    }

    return rc;
}

static Value *help_command(CliParserDesc, int);

static Value *ivsm_debug_command(CliParserDesc parserDesc, int si)
{
    int rc, level = 0;

    ARG_DEBUG_LEVEL(0, ivsm_debug, level);

    rc = sxm_ivsm_set_debug(level);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_ivsm_set_debug", rc);
    }

    CLI_RET_INT(rc);
}

static Value *ivsm_start_command(CliParserDesc parserDesc, int si)
{
    char *subsTypeStr;
    SXMIVSMSubsType subsType;
    int newStart;
    int level = 0;
    int rc;

    /* Get mandatory arguments */
    ARG_WORD(0, ivsm_start, subsTypeStr);
    ARG_INT(1, ivsm_start, newStart);
    /* Get oprional argument */
    cli_parser_get_debug_level(parserDesc, si + 2, &level);

    /* Check subscription type argument */
    if (0 == strcmp("audio", subsTypeStr))
    {
        subsType = SXM_IVSM_SUBS_TYPE_AUDIO;
    }
    else if (0 == strcmp("data", subsTypeStr))
    {
        subsType = SXM_IVSM_SUBS_TYPE_DATA;
    }
    else if (0 == strcmp("all", subsTypeStr))
    {
        subsType = SXM_IVSM_SUBS_TYPE_ALL;
    }
    else
    {
        cli_parser_error("Invalid sybscription type argument");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    rc = sxm_ivsm_start(subsType, (BOOL)newStart, ivsm_status_callback, level);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_ivsm_start", rc);
    }

    CLI_RET_INT(rc);
}

static Value *ivsm_status_command(CliParserDesc parserDesc, int si)
{
    SXMStatus status;
    int rc = sxm_ivsm_status(&status);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_ivsm_status", rc);
    }
    else
    {
        show_status(&status);
    }

    CLI_RET_INT(rc);
}

static Value *ivsm_stop_command(CliParserDesc parserDesc, int si)
{
    int rc = sxm_ivsm_stop();

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_ivsm_stop", rc);
    }

    CLI_RET_INT(rc);
}

static Value *request_help_command(CliParserDesc parserDesc, int si);

static int ivsm_request(byte requestedUpdateMask)
{
    int rc = sxm_ivsm_request(requestedUpdateMask, ivsm_update_callback, NULL);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_ivsm_request", rc);
    }

    return rc;
}

static Value *request_none_command(CliParserDesc parserDesc, int si)
{
    int rc = ivsm_request(SXM_IVSM_UPDATE_TYPE_NONE);

    UNUSED_VAR(si);

    CLI_RET_INT(rc);
}

static Value *request_assignment_command(CliParserDesc parserDesc, int si)
{
    int rc = ivsm_request(SXM_IVSM_UPDATE_TYPE_ASSIGNMENT);

    UNUSED_VAR(si);

    CLI_RET_INT(rc);
}

static Value *request_main_command(CliParserDesc parserDesc, int si)
{
    int rc = ivsm_request(SXM_IVSM_UPDATE_TYPE_MAIN_RECIPE);

    UNUSED_VAR(si);

    CLI_RET_INT(rc);
}

static Value *request_fta_command(CliParserDesc parserDesc, int si)
{
    int rc = ivsm_request(SXM_IVSM_UPDATE_TYPE_FTA_RECIPE);

    UNUSED_VAR(si);

    CLI_RET_INT(rc);
}

static Value *request_clip_command(CliParserDesc parserDesc, int si)
{
    int rc = ivsm_request(SXM_IVSM_UPDATE_TYPE_AUDIO_CLIP);

    UNUSED_VAR(si);

    CLI_RET_INT(rc);
}

static Value *request_message_command(CliParserDesc parserDesc, int si)
{
    int rc = ivsm_request(SXM_IVSM_UPDATE_TYPE_MESSAGE);

    UNUSED_VAR(si);

    CLI_RET_INT(rc);
}

static Value *request_config_command(CliParserDesc parserDesc, int si)
{
    int rc = ivsm_request(SXM_IVSM_UPDATE_TYPE_CONFIG);

    UNUSED_VAR(si);

    CLI_RET_INT(rc);
}

static Value *request_hide_flags_command(CliParserDesc parserDesc, int si)
{
    int rc = ivsm_request(SXM_IVSM_UPDATE_TYPE_HIDE_FLAGS);

    UNUSED_VAR(si);

    CLI_RET_INT(rc);
}

static Value *request_all_command(CliParserDesc parserDesc, int si)
{
    int rc = ivsm_request(SXM_IVSM_UPDATE_TYPE_ALL);

    UNUSED_VAR(si);

    CLI_RET_INT(rc);
}

static Prefix request_commands[] =
{
    {"help",        request_help_command,       "  print this text"},
    {"none",        request_none_command,       "  disable notification"},
    {"assignment",  request_assignment_command, "  assignment update"},
    {"main",        request_main_command,       "  Main Recipe update"},
    {"fta",         request_fta_command,        "  FTA Recipe update"},
    {"clip",        request_clip_command,       "  Audio Clip update"},
    {"message",     request_message_command,    "  IVSM Message update"},
    {"config",      request_config_command,     "  Config update"},
    {"hflags",      request_hide_flags_command, "  Hide Flags update"},
    {"all",         request_all_command,        "  all updates"},
    {NULL, NULL, NULL}
};

static Value *request_help_command(CliParserDesc parserDesc, int si)
{
    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(request_commands);
    return NULL;
}

static Value *ivsm_request_command(CliParserDesc parserDesc, int si)
{
    return cli_parser_dispatch(parserDesc, "ivsm request", si, request_commands);
}

static Value *ivsm_assignment_command(CliParserDesc parserDesc, int si)
{
    SXMIVSMAssignmentInfo info;
    int rc;

    UNUSED_VAR(si);

    rc = sxm_ivsm_get_assignment_info(&info);
    if (SXM_E_OK == rc)
    {
        rc = show_ivsm_assignment(&info);
    }
    else if (SXM_E_NOENT == rc)
    {
        cli_printf("NO ASSIGNMENT INFO AVAILABLE YET");
    }
    else
    {
        cli_sdk_error("sxm_ivsm_get_assignment_info", rc);
    }

    CLI_RET_INT(rc);
}

static Value *ivsm_extract_command(CliParserDesc parserDesc, int si)
{
    char *dispTypeStr;
    SXMIVSMMessageDisplayType dispType;
    int rc;

    /* Get mandatory argument */
    ARG_WORD(0, ivsm_extract, dispTypeStr);

    /* Check message display type */
    if (0 == strcmp("sn", dispTypeStr))
    {
        dispType = SXM_IVSM_DISP_TYPE_SUBS_NOTIFICATION;
    }
    else if(0 == strcmp("ot", dispTypeStr))
    {
        dispType = SXM_IVSM_DISP_TYPE_ONE_TOUCH;
    }
    else
    {
        cli_parser_error("Invalid message display type argument");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    rc = extract_ivsm_message(dispType);
    CLI_RET_INT(rc);
}

static Value *ivsm_ack_command(CliParserDesc parserDesc, int si)
{
    int msgUid;
    char *ackTypeStr;
    SXMIVSMAckType ackType;
    int rc;

    /* Get mandatory arguments */
    ARG_INT(0, ivsm_ack, msgUid);
    ARG_WORD(1, ivsm_ack, ackTypeStr);

    /* Check ack type argument */
    if (0 == strcmp("normal", ackTypeStr))
    {
        ackType = SXM_IVSM_ACK_NORMAL;
    }
    else if(0 == strcmp("hide", ackTypeStr))
    {
        ackType = SXM_IVSM_ACK_HIDE;
    }
    else
    {
        cli_parser_error("Invalid ack type argument");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    rc = sxm_ivsm_acknowledge((uint)msgUid, ackType);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_ivsm_acknowledge", rc);
    }

    CLI_RET_INT(rc);
}

static Value *ivsm_ack_type_command(CliParserDesc parserDesc, int si)
{
    SXMIVSMAckType ackType = sxm_ivsm_current_acknowledgment_type();

    UNUSED_VAR(si);

    cli_printf("Current Acknowledgement Type: %s", ackTypeText(ackType));

    CLI_RET_INT(SXM_E_OK);
}

static Value *help_param_command(CliParserDesc parserDesc, int si);

static Value *reminder_param_command(CliParserDesc parserDesc, int si)
{
    int rc = extract_int_cfgparam(SXM_IVSM_CFG_PARAM_REMIND_ME_LATER_DELAY);

    UNUSED_VAR(si);

    CLI_RET_INT(rc);
}

static Value *tune_sid_param_command(CliParserDesc parserDesc, int si)
{
    int rc = extract_int_cfgparam(SXM_IVSM_CFG_PARAM_DEFAULT_TUNE_SID);

    UNUSED_VAR(si);

    CLI_RET_INT(rc);
}

static Value *ipurl_param_command(CliParserDesc parserDesc, int si)
{
    int rc = extract_text_cfgparam(SXM_IVSM_CFG_PARAM_IP_URL);

    UNUSED_VAR(si);

    CLI_RET_INT(rc);
}

static Value *pagurl_param_command(CliParserDesc parserDesc, int si)
{
    int rc = extract_text_cfgparam(SXM_IVSM_CFG_PARAM_PAG_URL);

    UNUSED_VAR(si);

    CLI_RET_INT(rc);
}

static Prefix param_commands[] =
{
    {"help",                help_param_command,     "  print this text"},
    {"remindmelaterdelay",  reminder_param_command, "  show RemindMeLaterDelay parameter's value"},
    {"defaulttunesid",      tune_sid_param_command, "  show DefaultTuneSid parameter's value"},
    {"ivsmipurl",           ipurl_param_command,    "  show IvsmIpUrl parameter's value"},
    {"ivsmpagurl",          pagurl_param_command,   "  show IvsmPagUrl parameter's value"},
    {NULL, NULL, NULL}
};

static Value *help_param_command(CliParserDesc parserDesc, int si)
{
    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(param_commands);
    return NULL;
}

static Value *ivsm_cfgparam_command(CliParserDesc parserDesc, int si)
{
    return cli_parser_dispatch(parserDesc, "ivsm cfgparam", si, param_commands);
}

static Prefix commands[] =
{
    {"help",        help_command,            "                                      print this text"},
    {"start",       ivsm_start_command,      "['audio'|'data'|'all'] [0|1] <debug>  start the IVSM service"},
    {"status",      ivsm_status_command,     "                                      show the status of the IVSM module"},
    {"stop",        ivsm_stop_command,       "                                      stop the IVSM service"},
    {"request",     ivsm_request_command,    "[update type] | help                  enable/disable update notification(s)"},
    {"assignment",  ivsm_assignment_command, "                                      show IVSM assignment information"},
    {"extract",     ivsm_extract_command,    "['sn'|'ot']                           extract currently available IVSM message"},
    {"ack",         ivsm_ack_command,        "[msgUid] ['normal'|'hide']            acknowledge IVSM message by message UID"},
    {"acktype",     ivsm_ack_type_command,   "                                      get current message's acknowledgement type"},
    {"cfgparam",    ivsm_cfgparam_command,   "[param name (lower case)] | help      get config parameter value by parameter name"},
    {"debug",       ivsm_debug_command,      "[debug]                               change the debug level on the IVSM module"},
    {NULL, NULL, NULL}
};

static Value *help_command(CliParserDesc parserDesc, int si)
{
    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

Value *cli_ivsm_command(CliParserDesc parserDesc, int si)
{
    return cli_parser_dispatch(parserDesc, "ivsm", si, commands);
}

#endif /* SXM_USE_IVSM */
