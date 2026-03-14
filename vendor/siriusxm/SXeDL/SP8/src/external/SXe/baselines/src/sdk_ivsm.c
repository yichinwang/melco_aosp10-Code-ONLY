/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sdk_ivsm.c
 * \author Sergey Kotov
 * \date 8/18/2015
 *
 * Helper Routines for checking IVSM CFile
 *
 ******************************************************************************/

#define DEBUG_TAG "ivsm"

#include "sdkfiles.h"

/** NB: TO BE SURE THAT ALL INTERNAL DATA STRUCTURES AND MACROSES ARE THE SAME **/
#define SDKFILES_BUILDER
#include <ivsm/sxm_ivsm_internal.h>
#undef SDKFILES_BUILDER

#ifdef SDKFILES_STANDALONE_BUILD
/* Formatted Output
   ================*/

/* Radio Assignment */

#define IVSM_DBG_SIGNATURE_COL_WIDTH            (12) /* SIGNATURE */
#define IVSM_DBG_RECIPE_ID_COL_WIDTH            (17) /* RECIPE ID */
#define IVSM_DBG_TIMESTAMP_COL_WIDTH            (32) /* Receipt time & Ref Dates */

#define IVSM_DBG_RECIPE_ASSIGNMENT_FOOTER_WIDTH (IVSM_DBG_TIMESTAMP_COL_WIDTH + \
                                                 IVSM_DBG_RECIPE_ID_COL_WIDTH + \
                                                 IVSM_DBG_SIGNATURE_COL_WIDTH)

#define IVSM_DBG_REF_DATES_FOOTER_WIDTH (2 * IVSM_DBG_TIMESTAMP_COL_WIDTH)

static void printRecipeAssignment(const char *pName,
                                  ushort recipeId,
                                  uint signature,
                                  SXMTime_t receiptTime)
{
    if (0 == receiptTime)
    {
        DEBUG_SDK("\n%s RECIPE ASSIGNMENT: N/A", pName);
    }
    else
    {
        SXMTime t;

        DEBUG_SDK("\n%s RECIPE ASSIGNMENT:", pName);
        /* Print header */
        DEBUG_SDK("-----------------------------------------------------------"
            "---");
        DEBUG_SDK("|%*s|%*s|%*s|",
            IVSM_DBG_RECIPE_ID_COL_WIDTH, "RECIPE ID",
            IVSM_DBG_SIGNATURE_COL_WIDTH, "SIGNATURE",
            IVSM_DBG_TIMESTAMP_COL_WIDTH, "TIMESTAMP (UTC UNIX TIME)");
        DEBUG_SDK("-----------------------------------------------------------"
            "---");

        /* Print values */
        sxm_time_decode(receiptTime, &t);

        DEBUG_SDK("|%*u|%*u|%04u-%02u-%02u %02u:%02u (%13u)|",
            IVSM_DBG_RECIPE_ID_COL_WIDTH, recipeId,
            IVSM_DBG_SIGNATURE_COL_WIDTH, signature,
            t.year, t.mon, t.day, t.hour, t.min, (uint)receiptTime);

        /* Print footer */
        DEBUG_SDK("-----------------------------------------------------------"
            "---");
    }
}

static void printRefDates(const IvsmRadioAssignment *pAssignment)
{
    /* Print header */
    DEBUG_SDK("\nREF DATES:");
    if (0 == pAssignment->assignmentReceiptTime)
    {
        DEBUG_SDK(" N/A");
    }
    else
    {
        SXMTime t1, t2;

        DEBUG_SDK("----------------------------"
            "-------------------------------------");
        DEBUG_SDK("|%*s|%*s|", IVSM_DBG_TIMESTAMP_COL_WIDTH,
            "AUDIO REF DATE (EPOCH)", IVSM_DBG_TIMESTAMP_COL_WIDTH,
            "DATA REF DATE (EPOCH)");
        DEBUG_SDK("----------------------------"
            "-------------------------------------");

        /* Print values */
        sxm_sxe_time_decode(
            sxm_sxe_time_epoch_to_time(pAssignment->audioRefDate), &t1);
        sxm_sxe_time_decode(
            sxm_sxe_time_epoch_to_time(pAssignment->dataRefDate), &t2);
        DEBUG_SDK("|                %04u-%02u-%02u %02u:%02u|"
            "                %04u-%02u-%02u %02u:%02u|",t1.year, t1.mon,
            t1.day, t1.hour, t1.min, t2.year, t2.mon, t2.day, t2.hour, t2.min);

        /* Print footer */
        DEBUG_SDK("----------------------------"
            "-------------------------------------");
    }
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

        case SXM_IVSM_MTYPE_UNSUPPORTED:
        {
            ret = "UNSUPPORTED";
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

static void printHideFlags(const char *pName, ushort hideFlags)
{
    DEBUG_SDK("%-8s HIDE FLAGS = 0x%X:", pName, hideFlags);

    if (SXM_IVSM_MTYPE_UNDEFINED == hideFlags)
    {
        DEBUG_SDK("                      %s",
               mtypeText(SXM_IVSM_MTYPE_UNDEFINED));
        return;
    }

    if (SXM_IVSM_MTYPE_TRIAL_WELCOME & hideFlags)
    {
        DEBUG_SDK("                      %s",
               mtypeText(SXM_IVSM_MTYPE_TRIAL_WELCOME));
    }

    if (SXM_IVSM_MTYPE_END_OF_TRIAL & hideFlags)
    {
        DEBUG_SDK("                      %s",
               mtypeText(SXM_IVSM_MTYPE_END_OF_TRIAL));
    }

    if (SXM_IVSM_MTYPE_WINBACK_GAWB & hideFlags)
    {
        DEBUG_SDK("                      %s",
               mtypeText(SXM_IVSM_MTYPE_WINBACK_GAWB));
    }

    if (SXM_IVSM_MTYPE_FTA & hideFlags)
    {
        DEBUG_SDK("                      %s",
               mtypeText(SXM_IVSM_MTYPE_FTA));
    }

    if (SXM_IVSM_MTYPE_SELF_ACTIVATE_TRIAL & hideFlags)
    {
        DEBUG_SDK("                      %s",
               mtypeText(SXM_IVSM_MTYPE_SELF_ACTIVATE_TRIAL));
    }

    if (SXM_IVSM_MTYPE_SELF_PAY_ONBOARDING & hideFlags)
    {
        DEBUG_SDK("                      %s",
               mtypeText(SXM_IVSM_MTYPE_SELF_PAY_ONBOARDING));
    }

    if (SXM_IVSM_MTYPE_SELF_PAY_ENGAGEMENT & hideFlags)
    {
        DEBUG_SDK("                      %s",
               mtypeText(SXM_IVSM_MTYPE_SELF_PAY_ENGAGEMENT));
    }

    if (SXM_IVSM_MTYPE_SELF_PAY_NON_PAY & hideFlags)
    {
        DEBUG_SDK("                      %s",
               mtypeText(SXM_IVSM_MTYPE_SELF_PAY_NON_PAY));
    }

    if (SXM_IVSM_MTYPE_SELF_PAY & hideFlags)
    {
        DEBUG_SDK("                      %s",
               mtypeText(SXM_IVSM_MTYPE_SELF_PAY));
    }
}

static void printHideFlagsAssignment(const IvsmRadioAssignment *pAssignment)
{
    if (0 == pAssignment->hideFlagsReceiptTime)
    {
        DEBUG_SDK("\nHIDE FLAGS ASSIGNMENT: N/A");
    }
    else
    {
        SXMTime t;

        DEBUG_SDK("\nHIDE FLAGS ASSIGNMENT:");
        DEBUG_SDK("----------------------");

        sxm_time_decode(pAssignment->hideFlagsReceiptTime, &t);

        DEBUG_SDK("RECEIPT TIME:         %04u-%02u-%02u %02u:%02u (%u)",
            t.year, t.mon, t.day, t.hour, t.min,
            pAssignment->hideFlagsReceiptTime);
        DEBUG_SDK("SIGNATURE:            %u", pAssignment->hideFlagsSignature);
        printHideFlags("RECEIVED", pAssignment->receivedHideFlags);
    }
}

static void printRadioAssignment(const IvsmRadioAssignment *pAssignment)
{
    printRecipeAssignment("MAIN", pAssignment->mainRecipeId,
                          pAssignment->mainAssignmentSignature,
                          pAssignment->assignmentReceiptTime);

    printRecipeAssignment("FTA", pAssignment->ftaRecipeId,
                          pAssignment->ftaAssignmentSignature,
                          pAssignment->assignmentReceiptTime);

    printHideFlagsAssignment(pAssignment);

    printRefDates(pAssignment);
}

/* Saved flags */

static const char* campaignFlagText(ushort campaignFlag)
{
    const char *ret = "!INVALID!";

    switch (campaignFlag)
    {
        case SXM_IVSM_FLAG_UNDEFINED:
        {
            ret = "UNDEFINED";
        }
        break;

        case SXM_IVSM_FLAG_FTA:
        {
            ret = "FTA";
        }
        break;

        case SXM_IVSM_FLAG_TRIAL:
        {
            ret = "TRIAL";
        }
        break;

        case SXM_IVSM_FLAG_SELF_PAY:
        {
            ret = "SELF_PAY";
        }
        break;

        case SXM_IVSM_FLAG_SELF_PAY_ENGAGEMENT:
        {
            ret = "SELF_PAY_ENGAGEMENT";
        }
        break;

        case SXM_IVSM_FLAG_SUSPEND:
        {
            ret = "SUSPEND";
        }
        break;

        case SXM_IVSM_FLAG_NON_PAY:
        {
            ret = "NON_PAY";
        }
        break;

        case SXM_IVSM_FLAG_UNSUPPORTED:
        {
            ret = "NON_UNSUPPORTED";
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

static void printCampaignFlags(ushort campaignFlags)
{
    DEBUG_SDK("\nCAMPAIGN FLAGS = 0x%X:", campaignFlags);

    if (SXM_IVSM_FLAG_UNDEFINED == campaignFlags)
    {
        DEBUG_SDK("                 %s",
               campaignFlagText(SXM_IVSM_FLAG_UNDEFINED));
        return;
    }

    if (SXM_IVSM_FLAG_FTA & campaignFlags)
    {
        DEBUG_SDK("                 %s",
               campaignFlagText(SXM_IVSM_FLAG_FTA));
    }

    if (SXM_IVSM_FLAG_TRIAL & campaignFlags)
    {
        DEBUG_SDK("                 %s",
               campaignFlagText(SXM_IVSM_FLAG_TRIAL));
    }

    if (SXM_IVSM_FLAG_SELF_PAY & campaignFlags)
    {
        DEBUG_SDK("                 %s",
               campaignFlagText(SXM_IVSM_FLAG_SELF_PAY));
    }

    if (SXM_IVSM_FLAG_SELF_PAY_ENGAGEMENT & campaignFlags)
    {
        DEBUG_SDK("                 %s",
               campaignFlagText(SXM_IVSM_FLAG_SELF_PAY_ENGAGEMENT));
    }

    if (SXM_IVSM_FLAG_SUSPEND & campaignFlags)
    {
        DEBUG_SDK("                 %s",
               campaignFlagText(SXM_IVSM_FLAG_SUSPEND));
    }

    if (SXM_IVSM_FLAG_NON_PAY & campaignFlags)
    {
        DEBUG_SDK("                 %s",
               campaignFlagText(SXM_IVSM_FLAG_NON_PAY));
    }
}

static void printMsgUid(uint msgUid)
{
    if (0 != msgUid)
    {
        DEBUG_SDK("\nMSG UID = %u (%u:%u-%u-%u)", msgUid,
                  IVSM_MSG_UID_TO_COUNTER(msgUid),
                  IVSM_MSG_UID_TO_RECIPE_TYPE(msgUid),
                  IVSM_MSG_UID_TO_ROW_IDX(msgUid),
                  SXM_IVSM_UID_TO_MSG_ID(msgUid));
    }
    else
    {
        DEBUG_SDK("\nMSG UID = N/A");
    }
}

/* Recipes */

static const char* subsTypeText(SXMIVSMSubsType subscriptionType)
{
    const char *ret = "!INVALID!";

    switch (subscriptionType)
    {
        case SXM_IVSM_SUBS_TYPE_AUDIO:
        {
            ret = "AUDIO";
        }
        break;

        case SXM_IVSM_SUBS_TYPE_DATA:
        {
            ret = "DATA";
        }
        break;

        case SXM_IVSM_SUBS_TYPE_ALL:
        {
            ret = "ALL";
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

static const char* trigText(char trigType)
{
    const char *ret = "!INVALID!";

    switch (trigType)
    {
        case IVSM_TRIG_VAL_UNSUPPORTED:
        {
            ret = "UNSUPPORTED";
        }
        break;

        case IVSM_TRIG_VAL_AT:
        {
            ret = "AT";
        }
        break;

        case IVSM_TRIG_VAL_ON:
        {
            ret = "ON";
        }
        break;

        case IVSM_TRIG_VAL_DO:
        {
            ret = "DO";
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

static const char* eventText(char msgEvent)
{
    const char *ret = "!INVALID!";

    switch (msgEvent)
    {
        case IVSM_EVENT_VAL_UNSUPPORTED:
        {
            ret = "UNSUPPORTED";
        }
        break;

        case IVSM_EVENT_VAL_GRAB:
        {
            ret = "GRAB";
        }
        break;

        case IVSM_EVENT_VAL_NULL:
        {
            ret = "NULL";
        }
        break;

        case IVSM_EVENT_VAL_PLAY:
        {
            ret = "PLAY";
        }
        break;

        case IVSM_EVENT_VAL_SWITCH:
        {
            ret = "SWITCH";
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

static void printRecipeRow(const IvsmRecipeRow *pRow)
{
    DEBUG_SDK("SEQ:      %u", pRow->seqNum);
    DEBUG_SDK("FLAGS:    %s", campaignFlagText(pRow->flag));
    DEBUG_SDK("FVAL:     %s", pRow->flagVal ? "TRUE" : "FALSE");
    DEBUG_SDK("STYPE:    %s", subsTypeText(pRow->subsType));
    DEBUG_SDK("TRIG:     %s", trigText(pRow->trigger));

    if (0 != pRow->startDate)
    {
        SXMTime t;

        sxm_sxe_time_decode(sxm_sxe_time_epoch_to_time(pRow->startDate), &t);
        DEBUG_SDK("START:    %04u-%02u-%02u %02u:%02u", t.year, t.mon,
            t.day, t.hour, t.min);
    }
    else
    {
        DEBUG_SDK("START:    N/A");
    }

    if (0 != pRow->endDate)
    {
        SXMTime t;

        sxm_sxe_time_decode(sxm_sxe_time_epoch_to_time(pRow->endDate), &t);

        DEBUG_SDK("END:      %04u-%02u-%02u %02u:%02u", t.year, t.mon,
            t.day, t.hour, t.min);
    }
    else
    {
        DEBUG_SDK("END:      N/A");
    }

    DEBUG_SDK("EVENT:    %s", eventText(pRow->msgEvent));

    if (IVSM_EVENT_VAL_SWITCH == pRow->msgEvent)
    {
        DEBUG_SDK("ARG:      %u", pRow->eventArg);
    }
    else
    {
        DEBUG_SDK("ARG:      N/A");
    }

    DEBUG_SDK("MTYPE:    %s", mtypeText(pRow->mType));
    DEBUG_SDK("MSG_ID:   %u", pRow->msgId);
    DEBUG_SDK("SN_SHORT: %s", pRow->snTextShort);
    DEBUG_SDK("SN_LONG:  %s", pRow->snTextLong);
    DEBUG_SDK("SN_CLIP:  %u", pRow->snClipId);
    DEBUG_SDK("OT_SHORT: %s", pRow->otTextShort);
    DEBUG_SDK("OT_LONG:  %s", pRow->otTextLong);
    DEBUG_SDK("OT_CLIP:  %u", pRow->otClipId);
    DEBUG_SDK("PHONE:    %s", pRow->phone);
    DEBUG_SDK("TUNE:     %u", pRow->tuneSid);
}

static void printRecipe(const char *recipeName,
                        const IvsmRecipe *pRecipe)
{
    if (0 == pRecipe->numRows)
    {
        DEBUG_SDK("\n%s RECIPE: N/A", recipeName);
    }
    else
    {
        ushort rowIdx = 0;

        DEBUG_SDK("\n==============================");
        DEBUG_SDK("RECIPE ID: %u", pRecipe->recipeId);
        DEBUG_SDK("  COUNTER: %u", pRecipe->recipeCounter);
        DEBUG_SDK("SIGNATURE: %u", pRecipe->signature);
        DEBUG_SDK(" NUM ROWS: %u", pRecipe->numRows);
        DEBUG_SDK(" NEXT ROW: %u", pRecipe->nextSequenceNumber);
        if (pRecipe->nextSequenceNumber >= pRecipe->numRows)
        {
            DEBUG_SDK(" (End Of Recipe)");
        }

        for (rowIdx = 0; rowIdx < pRecipe->numRows; rowIdx++)
        {
            DEBUG_SDK("------------------------------\n"
                      "ROW %u\n"
                      "------------------------------", rowIdx);
            printRecipeRow(&pRecipe->rows[rowIdx]);
        }
    }

    return;
}

static void printRecipes(IvsmInfoIndex *pIndex)
{
    printRecipe("FTA", &pIndex->ftaRecipe);
    printRecipe("MAIN", &pIndex->mainRecipe);
}

/* Configuration parameters */

#define IVSM_DBG_PARAM_NAME_COL_WIDTH       (40) /* PARAMETER */
#define IVSM_DBG_PARAM_VALUE_COL_WIDTH      (43) /* VALUE */
#define IVSM_DBG_CONFIG_FOOTER_WIDTH        (IVSM_DBG_PARAM_NAME_COL_WIDTH + \
                                             IVSM_DBG_PARAM_VALUE_COL_WIDTH)

static void printTextParam(const char *paramName, const char *paramVal)
{
    /* Print columns */
    DEBUG_SDK("|%*s|%*s|", IVSM_DBG_PARAM_NAME_COL_WIDTH, paramName,
        IVSM_DBG_PARAM_VALUE_COL_WIDTH, paramVal);
    DEBUG_SDK("------------------------------------------"
              "------------------------------------------");
}

static void printIntParam(const char *paramName, int paramVal)
{
    /* Print columns */
    DEBUG_SDK("|%*s|%*d|", IVSM_DBG_PARAM_NAME_COL_WIDTH, paramName,
        IVSM_DBG_PARAM_VALUE_COL_WIDTH, paramVal);
    DEBUG_SDK("------------------------------------------"
              "------------------------------------------");
}

static void printConfig(const IvsmConfig *pConfig)
{
    /* Print header */
    if (0 == pConfig->signature)
    {
        DEBUG_SDK("\nCONFIGURATION PARAMETERS (SIGNATURE = N/A):");
    }
    else
    {
         DEBUG_SDK("\nCONFIGURATION PARAMETERS (SIGNATURE = %u):",
             pConfig->signature);
    }
    DEBUG_SDK("------------------------------------------"
              "------------------------------------------");
    DEBUG_SDK("|%*s|%*s|", IVSM_DBG_PARAM_NAME_COL_WIDTH, "PARAMETER",
        IVSM_DBG_PARAM_VALUE_COL_WIDTH, "VALUE");
    DEBUG_SDK("------------------------------------------"
              "------------------------------------------");

    /* Print values */
    printIntParam("IVSM_CFG_PARAM_REMIND_ME_LATER_DELAY",
                  pConfig->reminderDelay);
    printIntParam("SXM_IVSM_CFG_PARAM_DEFAULT_TUNE_SID",
                  pConfig->defaultTuneSid);
    printTextParam("IVSM_CFG_PARAM_IP_URL",
                   '\0' != pConfig->ipUrl[0] ? pConfig->ipUrl : "N/A");
    printTextParam("IVSM_CFG_PARAM_PAG_URL",
                   '\0' != pConfig->pagUrl[0] ? pConfig->pagUrl : "N/A");
}

/* Audio Clips properties */

#define IVSM_DBG_CLIP_SLOT_IDX_COL_WIDTH    (7)  /* SLOT */
#define IVSM_DBG_CLIP_STATUS_COL_WIDTH      (12) /* STATUS */
#define IVSM_DBG_CLIP_ID_COL_WIDTH          (6)  /* ID */
#define IVSM_DBG_CLIP_SIGNATURE_COL_WIDTH   (12) /* SIGNATURE */
#define IVSM_DBG_CLIP_ENCODER_COL_WIDTH     (10) /* ENCODER */
#define IVSM_DBG_CLIP_BITRATE_COL_WIDTH     (10) /* BITRATE */
#define IVSM_DBG_CLIP_NUM_BYTES_COL_WIDTH   (8)  /* SIZE */
#define IVSM_DBG_CLIP_RECIPE_COL_WIDTH      (9)  /* RECIPE */
#define IVSM_DBG_CLIP_EVENT_COL_WIDTH       (8)  /* EVENT */
#define IVSM_DBG_CLIP_EPOCH_COL_WIDTH       (8)  /* EPOCH */
#define IVSM_DBG_CLIP_PROPS_FOOTER_WIDTH    (IVSM_DBG_CLIP_SLOT_IDX_COL_WIDTH + \
                                             IVSM_DBG_CLIP_STATUS_COL_WIDTH + \
                                             IVSM_DBG_CLIP_ID_COL_WIDTH + \
                                             IVSM_DBG_CLIP_SIGNATURE_COL_WIDTH + \
                                             IVSM_DBG_CLIP_ENCODER_COL_WIDTH + \
                                             IVSM_DBG_CLIP_BITRATE_COL_WIDTH + \
                                             IVSM_DBG_CLIP_NUM_BYTES_COL_WIDTH + \
                                             IVSM_DBG_CLIP_RECIPE_COL_WIDTH + \
                                             IVSM_DBG_CLIP_EVENT_COL_WIDTH + \
                                             IVSM_DBG_CLIP_EPOCH_COL_WIDTH)

static const char* clipStatusText(SXMIVSMClipStatus status)
{
    const char *ret = "!INVALID!";

    switch (status)
    {
        case SXM_IVSM_CLIP_STATUS_EMPTY:
        {
            ret = "EMPTY";
        }
        break;

        case SXM_IVSM_CLIP_STATUS_PENDING:
        {
            ret = "PENDING";
        }
        break;

        case SXM_IVSM_CLIP_STATUS_COLLECTED:
        {
            ret = "COLLECTED";
        }
        break;

        default:
        {
            ret = "!INVALID!";
        }
        break;
    };

    return ret;
};

static void printLogo(const IvsmAudioLogoEntry *pLogo)
{
    DEBUG_SDK("|%*s|%*s|%*s|%*u|%*u|%*u|%*u|%*s|%*s|%*s|",
        IVSM_DBG_CLIP_SLOT_IDX_COL_WIDTH, "--", 
        IVSM_DBG_CLIP_ID_COL_WIDTH, "0", IVSM_DBG_CLIP_STATUS_COL_WIDTH,
        clipStatusText(pLogo->props.status), IVSM_DBG_CLIP_SIGNATURE_COL_WIDTH,
        pLogo->signature, IVSM_DBG_CLIP_ENCODER_COL_WIDTH,
        pLogo->props.encoderType, IVSM_DBG_CLIP_BITRATE_COL_WIDTH, 
        pLogo->props.bitrate, IVSM_DBG_CLIP_NUM_BYTES_COL_WIDTH,
        pLogo->props.numDataBytes, IVSM_DBG_CLIP_RECIPE_COL_WIDTH, "N/A",
        IVSM_DBG_CLIP_EVENT_COL_WIDTH, "N/A", IVSM_DBG_CLIP_EPOCH_COL_WIDTH,
        "N/A");

    DEBUG_SDK("----------------------------------------------"
              "---------------------------------------------");
}

static void printClipRow(ushort idx, const IvsmAudioClipEntry *pClip)
{
    DEBUG_SDK("|%*u|%*u|%*s|%*u|%*u|%*u|%*u|%*s|%*c|%*u|",
        IVSM_DBG_CLIP_SLOT_IDX_COL_WIDTH, idx,
        IVSM_DBG_CLIP_ID_COL_WIDTH, pClip->clipId,
        IVSM_DBG_CLIP_STATUS_COL_WIDTH, clipStatusText(pClip->props.status),
        IVSM_DBG_CLIP_SIGNATURE_COL_WIDTH, pClip->signature,
        IVSM_DBG_CLIP_ENCODER_COL_WIDTH, pClip->props.encoderType,
        IVSM_DBG_CLIP_BITRATE_COL_WIDTH, pClip->props.bitrate,
        IVSM_DBG_CLIP_NUM_BYTES_COL_WIDTH, pClip->props.numDataBytes,
        IVSM_DBG_CLIP_RECIPE_COL_WIDTH,
        IVSM_RECIPE_TYPE_MAIN == pClip->recipeType ? "MAIN" :
        IVSM_RECIPE_TYPE_FTA == pClip->recipeType ? "FTA" : "N/A",
        IVSM_DBG_CLIP_EVENT_COL_WIDTH, pClip->eventType,
        IVSM_DBG_CLIP_EPOCH_COL_WIDTH, pClip->startEpoch);

    DEBUG_SDK("----------------------------------------------"
              "---------------------------------------------");
}

static void printClipsCollection(const IvsmClipsCollection *pClipsCollection)
{
    if (0 == pClipsCollection->numClips)
    {
        DEBUG_SDK("AUDIO CLIPS: N/A");
    }
    else
    {
        ushort clipSlotIdx = 0;

        DEBUG_SDK("----------------------------------------------"
                  "---------------------------------------------");
        DEBUG_SDK("AUDIO CLIPS: (LOGO + %u CLIPS MAX):",
               IVSM_NUM_SAVED_AUDIO_CLIPS_MAX);
        DEBUG_SDK("|%*s|%*s|%*s|%*s|%*s|%*s|%*s|%*s|%*s|%*s|",
            IVSM_DBG_CLIP_SLOT_IDX_COL_WIDTH, "SLOT",
            IVSM_DBG_CLIP_ID_COL_WIDTH, "ID",
            IVSM_DBG_CLIP_STATUS_COL_WIDTH, "STATUS",
            IVSM_DBG_CLIP_SIGNATURE_COL_WIDTH, "SIGNATURE",
            IVSM_DBG_CLIP_ENCODER_COL_WIDTH, "ENCODER",
            IVSM_DBG_CLIP_BITRATE_COL_WIDTH, "BITRATE",
            IVSM_DBG_CLIP_NUM_BYTES_COL_WIDTH, "SIZE",
            IVSM_DBG_CLIP_RECIPE_COL_WIDTH, "RECIPE",
            IVSM_DBG_CLIP_EVENT_COL_WIDTH, "EVENT",
            IVSM_DBG_CLIP_EPOCH_COL_WIDTH, "EPOCH");
        DEBUG_SDK("----------------------------------------------"
                  "---------------------------------------------");

        /* Print Logo */
        printLogo(&pClipsCollection->logo);

        /* Print Clips */
        for (clipSlotIdx = 0;
             clipSlotIdx < pClipsCollection->numClips;
             clipSlotIdx++)
        {
            printClipRow(clipSlotIdx, &pClipsCollection->clips[clipSlotIdx]);
        }
    }
}

void ivsm_check_cfile(SXMMakePathCallback_t makePath)
{
    SXMCFile *pCycleFile = NULL;
    int rc = SXM_E_OK;
    IvsmCycleData *pCycleData = NULL;
    uint schema;
    SXMCFileValidationResult vc = SXM_CFILE_INVALID;
    IvsmInfoIndex *pIndex = NULL;

    switch(0) { default: {

        pCycleFile = sxm_cfile_open_ro(IVSM_SERVICE_NAME,
                                       IVSM_CYCLE_FILE_NAME,
                                       makePath);
        if (NULL == pCycleFile)
        {
            WARN_SDK("Failed to open CFile");
            break;
        }

        rc = sxm_cfile_alloc_and_load(pCycleFile,
                                      sizeof(IvsmCycleData),
                                      (ptr*)&pCycleData);
        if (NULL == pCycleData)
        {
            WARN_SDK("Failed to load CFile content");
            break;
        }

        rc = sxm_cfile_check_format(&pCycleData->sFileRoot,
                                    IVSM_SERVICE_NAME, &schema);
        if (SXM_E_OK != rc)
        {
            WARN_SDK("CFile format (%s) verification failed (%s)",
                     IVSM_SERVICE_NAME, sxm_sdk_format_result(rc));
            break;
        }

        DEBUG_SDK("Schema version %u", schema);

        if (IVSM_CFILE_SCHEMA_VERSION != schema)
        {
            WARN_SDK("Unsupported schema version %u", schema);
            break;
        }

        vc = sxm_cfile_validate(&pCycleData->sFileRoot);
        if (SXM_CFILE_FULLY_VALID != vc)
        {
            WARN_SDK("CFile validation failed with result: %d", vc);
            break;
        }

        /* Check INDEX section */
        if (!sxm_cfile_check(&pCycleData->sFileRoot, IVSM_INDEX_SECTION_OFFSET, FALSE))
        {
            WARN_SDK("Index section (%u) is corrupted via light check",
                      IVSM_INDEX_SECTION_OFFSET);
            break;
        }

        if (!sxm_cfile_check(&pCycleData->sFileRoot, IVSM_INDEX_SECTION_OFFSET, TRUE))
        {
            WARN_SDK("Index section (%u) is corrupted via deep check",
                      IVSM_INDEX_SECTION_OFFSET);
            break;
        }

        pIndex = pCycleData->uIndex.index;

        DEBUG_SDK("\nIVSM SERVICE DATA");
        DEBUG_SDK("=================");

        printRadioAssignment(&pIndex->assignment);
        DEBUG_SDK(" ");
        printHideFlags("SAVED", pIndex->hideFlags);
        printCampaignFlags(pIndex->campaignFlags);
        printMsgUid(pIndex->currentMsgUid);
        printConfig(&pIndex->config);
        printRecipes(pIndex);
        printClipsCollection(&pIndex->clipsCollection);
    }}

    if (pCycleData)
    {
        sxe_free(pCycleData);
    }

    if (pCycleFile)
    {
        sxm_cfile_close(pCycleFile, NULL);
    }
}
#endif /* #ifdef SDKFILES_STANDALONE_BUILD */
