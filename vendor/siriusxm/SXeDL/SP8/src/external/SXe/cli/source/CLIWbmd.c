/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
 *
 *   $Workfile:      CLIWbmd.c $
 *   $Author(s):     Victor Abreu, David Franklin, , Eugene Lopatukhin
 *   $Creation Date: 11/10/2015 $
 *
 *   DESCRIPTION
 *
 *
 *  Test code for Wide Band Metadata.

 ********************************************************************************/

#include <sxm_build.h>

#if SXM_USE_WBMD
#include <sxm_wbmd.h>
#include <sxm_typ.h>
#include <sxm_sdk_cli.h>
#if (SXM_USE_GEN8)
#include <sxm_audio8_mode_tracker_defs.h>
#endif

/* internal test items */
//#define _DEBUG_SXM
#ifdef _DEBUG_SXM
extern void sxm_wbmd_print_cut_row(UINT16 row);
#endif

extern int gTunedSID;

/* category object data */
static SXM_WBMD_SUPERCAT superCatObject;
static SXM_WBMD_ALL_SUPERCAT superCatAllObject;
static SXM_WBMD_CAT catObject;
static SXM_WBMD_ALL_CAT catAllObject;


/* channel table data */
static SXM_WBMD_CHANNEL chTable;
static SXM_WBMD_CHANNEL_HEADER chTableHeader;
static SXM_WBMD_CHANNEL_ENTRY chTableEntry;
static SXM_WBMD_CHANNEL_ENTRY chTableEntryList[SXI_SP_MAX_SID + 1];


/* extended channel table data */
#if SXM_USE_WBMD_EXT_IP
static SXM_WBMD_EXT_CHANNEL extChTable;
#endif

static SXM_WBMD_CHANNEL_ATTR chAttr;

/* event table data */
static SXM_WBMD_EVT evtObject;
static SXM_WBMD_ALL_EVT evtAllObject;

/* Function prototypes */
static Value *help_command(CliParserDesc parserDesc, int si);
void cli_wbmd_request_callback(uint type, uint param);

/************************************************************************
* Name: wbmd_request_callback
* 
* Description : This function is a test callback function for a WBMD
*               request. When a request is successful this function will be called
*               and we can test or simulate possible Host actions here.
*
* Parameters  :
*           1 : type - ushort indicating which subservice has generated the callback.
*           2 : param - uint indicating a parameter that is passed as part of the callback.
* 
************************************************************************/
void cli_wbmd_request_callback(uint type, uint param) {
    int i;
    SXM_WBMD_CUT cutData;
    SXM_WBMD_PROGRAM pgData;
    SXM_WBMD_SEGMENT segData;
    SXM_WBMD_MREF_NOTIFICATION mrefData;
    SXMAudioContentObjectWbmd contentData;
    int rc = SXM_E_OK;
    UINT16 sid;

    /* always a good idea to initialize memory that is to be filled by a function */
    memset(&contentData, 0, sizeof(SXMAudioContentObjectWbmd));

     /* lets process the different types of WBMD callback */
     switch(type) {
        /* Is it a category table update notification ? */
        /************************************************************************/
        /* WBMD TABLE UPDATE NOTIFICATION                                       */
        /************************************************************************/
        case SXM_WBMD_TYPE_CAT_UPDATED: {
            SXM_WBMD_ALL_CAT *cats = (SXM_WBMD_ALL_CAT*)sxe_calloc(1, sizeof(*cats));
            cli_printf("\nWBMD CAT TABLE UPDATED, cat table version %d, cat member table version %d",
                SXM_WBMD_PARSE_FIRST_PARAM(param), SXM_WBMD_PARSE_SECOND_PARAM(param));
            rc = sxm_wbmd_cat_all_extract(cats);
            if (rc != SXM_E_OK) {
                cli_sdk_error("sxm_wbmd_cat_all_extract", rc);
            }
            sxe_free(cats);
        }
        break;
        case SXM_WBMD_TYPE_CHN_UPDATED: {
            SXM_WBMD_CHANNEL *chans = (SXM_WBMD_CHANNEL*)sxe_calloc(1, sizeof(*chans));
            if(SXM_WBMD_PARSE_SECOND_PARAM(param) == SXM_WBMD_PARAM_CHN_UPDATED_FULL) {
                cli_printf("\nWBMD CHANNEL TABLE UPDATED, channel table version %d, collect status: Completed", 
                    SXM_WBMD_PARSE_FIRST_PARAM(param));
            } else {
                cli_printf("\nWBMD CHANNEL TABLE UPDATED, channel table version %d, collect status: Partial", 
                    SXM_WBMD_PARSE_FIRST_PARAM(param));
            }
            /* Just do the extraction */
            rc = sxm_wbmd_ch_all_extract(chans);
            if (rc != SXM_E_OK) {
                cli_sdk_error("sxm_wbmd_ch_all_extract", rc);
            }
            sxe_free(chans);
        }
        break;
#if SXM_USE_WBMD_EXT_IP
        case SXM_WBMD_TYPE_EXT_CHN_UPDATED: {
            SXM_WBMD_EXT_CHANNEL *chans = (SXM_WBMD_EXT_CHANNEL*)sxe_calloc(1, sizeof(*chans));
            cli_printf("\nWBMD EXTERNAL CHANNEL TABLE UPDATED, extended IP channel table version %d",
                       SXM_WBMD_PARSE_FIRST_PARAM(param));
            /* Just do the extraction */
            rc = sxm_wbmd_ext_ch_all_extract(chans);
           
            if (rc != SXM_E_OK) {
                cli_sdk_error("sxm_wbmd_ext_ch_all_extract", rc);
            } 
            sxe_free(chans);
        }
        break;
#endif
        case SXM_WBMD_TYPE_ACTION_UPDATED:
        {
            /* Action table service generates callback after action AU has been processed by action service and non-duplicate entries contained in AU added */
            /* to the action table cache. Example below shows how to get all the table info for each sid which contains action mrefs associated with it     */

            /* go through all the rows (sids) and see if have action entries associated with sid */
            UINT16 actEntryCount;
            UINT16 retActEntryCount;
            for (sid = 0; sid <= SXI_SP_MAX_SID; sid++) {
                if (sxm_wbmd_act_count_for_list_extract(sid, &actEntryCount) == SXM_E_OK) {
                    /* check if any actions associated with a given sid */
                    if (actEntryCount != 0)  {
                        /* have action entries associated with sid extract them */
                        SXM_WBMD_ACT *pActions;
                        if ((pActions = (SXM_WBMD_ACT *)sxe_calloc(actEntryCount, sizeof(SXM_WBMD_ACT))) != NULL) {
                            if (sxm_wbmd_act_list_extract(sid, actEntryCount, &retActEntryCount, pActions) == SXM_E_OK) {
                                for (i = 0; i < retActEntryCount; i++) {
                                    /* go through extracted actions and display them */
                                    show_action_object(&pActions[i]);
                                }
                            } else {
                                cli_sdk_error("sxm_wbmd_act_list_extract", rc);
                            }
                            sxe_free(pActions);
                        } else {
                            cli_sdk_error("Action table memory allocation failed", 0);
                        }
                    }
                } 
            }
        }         
        break;
        case SXM_WBMD_TYPE_VER_UPDATED: {
            SXM_WBMD_VER *ver = (SXM_WBMD_VER *)sxe_calloc(1, sizeof(*ver));
            cli_printf("\nWBMD VERSION TABLE UPDATED, version table version %d",
                       SXM_WBMD_PARSE_FIRST_PARAM(param));
            /* Just do the extraction */
            rc = sxm_wbmd_ver_extract(ver);
            if (rc != SXM_E_OK) {
                cli_sdk_error("sxm_wbmd_ver_extract", rc);
            }
            sxe_free(ver);
        }
        break;

#if SXM_USE_WBMD_EXT_IP
        case SXM_WBMD_TYPE_EXT_VER_UPDATED: {
            SXM_WBMD_EXT_VER *extVer = (SXM_WBMD_EXT_VER *)sxe_calloc(1, sizeof(*extVer));
            cli_printf("\nWBMD EXTENDED VERSION TABLE UPDATED, extended version table version %d",
                       SXM_WBMD_PARSE_FIRST_PARAM(param));
            /* Just do the extraction */
            rc = sxm_wbmd_ext_ver_extract(extVer);
            if (rc != SXM_E_OK) {
                cli_sdk_error("sxm_wbmd_ext_ver_extract", rc);
            }
            sxe_free(extVer);
        }
        break;
#endif

        case SXM_WBMD_TYPE_EVT_UPDATED:
            cli_printf("\nWBMD EVENT TABLE UPDATED, event entry updated count: %d",
                    SXM_WBMD_PARSE_FIRST_PARAM(param));
        break;

#if SXM_USE_WBMD_EXT_IP
        case SXM_WBMD_TYPE_EXT_CUT_UPDATED:
            cli_printf("\nWBMD EXT CUT UPDATED, PlayTime: %d", param);
        break;
#endif

#if SXM_USE_WBMD_EXT_IP
        case SXM_WBMD_TYPE_EXT_PROGRAM_UPDATED:
            cli_printf("\nWBMD EXT PROGRAM UPDATED, PlayTime: %d", param);
        break;
#endif

        /************************************************************************/
        /* MREF ARM and TRIGGER SENT NOTIFICATIONS (YES WBMD DATA AVALABLE)     */
        /************************************************************************/

        /******************************/
        /* MREF ALL NOTIFICATIONS     */
        /******************************/
              /* data related to the Now Playing audio has been updated */
        case (int)SXM_WBMD_TYPE_ALL_PLAY_NOW_SENT:
            cli_printf("\nNOTIFY - NOW PLAYING");
            /* these pointers must be defined for the function to populate them */
            contentData.pCut = &cutData;
            contentData.pProg = &pgData;
            contentData.pSeg = &segData;

            /* get all content of interest */
            rc = sxm_audio_extract_now_playing_content_wbmd(&contentData, SXM_CCLOGO_BCKGND_LIGHT);
            if (rc != SXM_E_OK)
                cli_sdk_error("sxm_audio_extract_now_playing_content_wbmd", rc);
            else {
                if (contentData.bCutValid == TRUE)
                    show_cut_object(contentData.pCut);
                if (contentData.bSegValid == TRUE)
                    show_seg_object(contentData.pSeg);
                if (contentData.bProgValid == TRUE)
                    show_pg_object(contentData.pProg);
                gTunedSID = contentData.ch.chEntry.sid;
            }
            cli_printf("\nNOTIFY - END NOW PLAYING");
            break;
            /* a new Trigger has been received, update all desired fields as needed */
        case (int)SXM_WBMD_TYPE_ALL_TRIGGER_SENT:
            /* these pointers must be defined for the function to populate them */
            contentData.pCut = &cutData;
            contentData.pProg = &pgData;
            contentData.pSeg = &segData;
            /* get all content of interest */
            sxm_audio_extract_content_wbmd(SXM_GET_MREF_WSID((UINT32)param), &contentData, TRUE, SXM_CCLOGO_BCKGND_LIGHT);
            break;

        /******************************/
        /* MREF CUT NOTIFICATIONS     */
        /******************************/
        case (int)SXM_WBMD_TYPE_CUT_PLAY_NOW_SENT:
            /* Is it is the tuned SID, get the notification object to determine if it is the playpoint */
            rc = sxm_wbmd_cut_notification_extract((UINT32)param,SXM_NOW_PLAY_CACHE,&mrefData);
            if(rc != SXM_E_OK){
                cli_sdk_error("sxm_wbmd_cut_notification_extract: %d", rc);
            }
            else {
                if (SXM_IS_MREF_CLEAR(param)) {
                    cli_printf("\nNOTIFY - WBMD CUT NOW PLAYING - CLEAR DISPLAY");
                    show_cut_not_object(&mrefData);
                }
                else {
                    cli_printf("\nNOTIFY - WBMD CUT NOW PLAYING");
                    show_cut_not_object(&mrefData);
                    if ((rc = sxm_wbmd_cut_extract(param, &cutData)) == SXM_E_OK) {
                        show_cut_object(&cutData);
                    }
                    else {
                        cli_sdk_error("sxm_wbmd_cut_extract: %d", rc);
                    }
                }
            }
            break;

        case (int)SXM_WBMD_TYPE_CUT_TRIGGER_SENT:
            rc = sxm_wbmd_cut_notification_extract((UINT32)param,SXM_TRIGGER_CACHE,&mrefData);
            if (rc == SXM_E_OK) {
                if (!SXM_IS_MREF_CLEAR(param)) {
                    rc = sxm_wbmd_cut_extract(param, &cutData);
                }
            }
            break;
        case (int)SXM_AUDIO_CALLBACK_LOOKAHEAD:
        case (int)SXM_WBMD_TYPE_CUT_ARM_SENT:
                sid = (UINT16)SXM_GET_MREF_WSID(param);
                /* Is it the tuned SID ? */
                if(sid == gTunedSID) {
                    /* Is it is the tuned SID, get the notification object to determine if it is the playpoint */
                    rc = sxm_wbmd_cut_notification_extract((UINT32)param,SXM_ARM_CACHE,&mrefData);
                    if(rc != SXM_E_OK){
                        cli_printf_for_sid(sid,"WBMD Cut Mref Data Extract Error: %d", rc);
                    } else {
                        if(SXM_IS_MREF_CLEAR(param)) {
                            cli_printf_for_sid(sid,"\nNOTIFY - WBMD CUT ARM - CLEAR DISPLAY");
                            show_cut_notla_object(&mrefData);
                        }else {
                            cli_printf_for_sid(sid,"\nNOTIFY - WBMD CUT ARM");
                            show_cut_notla_object(&mrefData);
                             if ((rc = sxm_wbmd_cut_extract(param, &cutData)) == SXM_E_OK) {
                                 show_cut_object(&cutData);
                             }
                             else {
                                 cli_printf_for_sid(sid,"WBMD Cut Table Extract Error: %d", rc);
                             }
                        }
                    }
                }
            break;

        /******************************/
        /* MREF PROGRAM NOTIFICATIONS */
        /******************************/
        case (int)SXM_WBMD_TYPE_PROGRAM_PLAY_NOW_SENT:
            /* Is it is the tuned SID, get the notification object to determine if it is the playpoint */
            rc = sxm_wbmd_pg_notification_extract((UINT32)param,SXM_NOW_PLAY_CACHE,&mrefData);
            if(rc != SXM_E_OK) {
                cli_sdk_error("sxm_wbmd_pg_notification_extract: %d", rc);
            }
            else {
                if (SXM_IS_MREF_CLEAR(param)) {
                    cli_printf("\nNOTIFY - WBMD PROGRAM NOW PLAYING - CLEAR DISPLAY");
                    show_pg_not_object(&mrefData);
                }
                else {
                    cli_printf("\nNOTIFY - WBMD PROGRAM NOW PLAYING");
                    show_pg_not_object(&mrefData);
                     if ((rc =  sxm_wbmd_pg_for_mref_extract(param, &pgData)) == SXM_E_OK) {
                         show_pg_object(&pgData);
                     }
                     else {
                        cli_sdk_error("sxm_wbmd_pg_for_mref_extract: %d", rc);
                     }
                }
            }
            break;

        case (int)SXM_WBMD_TYPE_PROGRAM_TRIGGER_SENT:
            rc = sxm_wbmd_pg_notification_extract((UINT32)param,SXM_TRIGGER_CACHE,&mrefData);
            if (rc == SXM_E_OK) {
                if (!SXM_IS_MREF_CLEAR(param)) {
                    rc = sxm_wbmd_pg_for_mref_extract(param, &pgData);
                }
            }
            break;

        case (int)SXM_WBMD_TYPE_PROGRAM_ARM_SENT:
                sid = (UINT16)SXM_GET_MREF_WSID(param);
                /* Is it the tuned SID ? */
                if(sid == gTunedSID) {
                    /* Is it is the tuned SID, get the notification object to determine if it is the playpoint */
                    rc = sxm_wbmd_pg_notification_extract((UINT32)param,SXM_ARM_CACHE,&mrefData);
                    if(rc != SXM_E_OK){
                        cli_printf_for_sid(sid,"WBMD Program Mref Data Extract Error: %d", rc);
                    } else {
                        if(SXM_IS_MREF_CLEAR(param)) {
                            cli_printf_for_sid(sid,"\nNOTIFY - WBMD PROGRAM ARM - CLEAR DISPLAY");
                            show_pg_notla_object(&mrefData);
                        }else {
                            cli_printf_for_sid(sid,"\nNOTIFY - WBMD PROGRAM ARM");
                            show_pg_notla_object(&mrefData);
                             if ((rc = sxm_wbmd_pg_for_mref_extract(param, &pgData)) == SXM_E_OK) {
                                 show_pg_object(&pgData);
                             }
                             else {
                                 cli_printf_for_sid(sid,"WBMD Program Table Extract Error: %d", rc);
                             }
                        }
                    }
                }
             break;

        /******************************/
        /* MREF SEGMENT NOTIFICATIONS */
        /******************************/
        case (int)SXM_WBMD_TYPE_SEGMENT_PLAY_NOW_SENT:
            /* Is it is the tuned SID, get the notification object to determine if it is the playpoint */
            rc = sxm_wbmd_seg_notification_extract((UINT32)param,SXM_NOW_PLAY_CACHE,&mrefData);
            if(rc != SXM_E_OK) {
                cli_sdk_error("sxm_wbmd_seg_notification_extract: %d", rc);
            }
            else {
                if (SXM_IS_MREF_CLEAR(param)) {
                    cli_printf("\nNOTIFY - WBMD SEGMENT NOW PLAYING - CLEAR DISPLAY");
                    show_seg_not_object(&mrefData);
                }
                else {
                    cli_printf("\nNOTIFY - WBMD SEGMENT NOW PLAYING");
                    show_seg_not_object(&mrefData);
                     if ((rc =  sxm_wbmd_seg_for_mref_extract(param, &segData)) == SXM_E_OK) {
                         show_seg_object(&segData);
                     }
                     else {
                        cli_sdk_error("sxm_wbmd_seg_for_mref_extract: %d", rc);
                     }
                }
            }
            break;

        case (int)SXM_WBMD_TYPE_SEGMENT_TRIGGER_SENT:
            rc = sxm_wbmd_seg_notification_extract((UINT32)param,SXM_TRIGGER_CACHE,&mrefData);
            if (rc == SXM_E_OK) {
                if (!SXM_IS_MREF_CLEAR(param)) {
                    rc = sxm_wbmd_seg_for_mref_extract(param, &segData);
                }
            }
            break;

        case (int)SXM_WBMD_TYPE_SEGMENT_ARM_SENT:
                sid = (UINT16)SXM_GET_MREF_WSID(param);
                /* Is it the tuned SID ? */
                if(sid == gTunedSID) {
                    /* Is it is the tuned SID, get the notification object to determine if it is the playpoint */
                    rc = sxm_wbmd_seg_notification_extract((UINT32)param,SXM_ARM_CACHE,&mrefData);
                    if(rc != SXM_E_OK){
                        cli_printf_for_sid(sid,"WBMD Segment Mref Data Extract Error: %d", rc);
                    } else {
                        if(SXM_IS_MREF_CLEAR(param)) {
                            cli_printf_for_sid(sid,"\nNOTIFY - WBMD SEGMENT ARM - CLEAR DISPLAY");
                            show_seg_notla_object(&mrefData);
                        }else {
                            cli_printf_for_sid(sid,"\nNOTIFY - WBMD SEGMENT ARM");
                            show_seg_notla_object(&mrefData);
                             if ((rc = sxm_wbmd_seg_for_mref_extract(param, &segData)) == SXM_E_OK) {
                                 show_seg_object(&segData);
                             }
                             else {
                                 cli_printf_for_sid(sid,"WBMD Segment Table Extract Error: %d", rc);
                             }
                        }
                    }
                }
            break;

        /************************************************************************/
        /* MREF ARM and TRIGGER PEND NOTIFICATIONS (NO WBMD DATA AVALABLE)      */
        /************************************************************************/
        case (int)SXM_WBMD_TYPE_CUT_TRIGGER_PEND:
                sid = (UINT16)SXM_GET_MREF_WSID(param);
                if(sid == gTunedSID) {
                    cli_printf_for_sid(sid,"\nPEND -   WBMD CUT TRIGGER");
                    show_wbmd_mref(param);
                }
            break;
        case (int)SXM_WBMD_TYPE_CUT_ARM_PEND:
                sid = (UINT16)SXM_GET_MREF_WSID(param);
                if(sid == gTunedSID) {
                    cli_printf_for_sid(sid,"\nPEND -   WBMD CUT ARM");
                    show_wbmd_mref(param);
                }
            break;
        case (int)SXM_WBMD_TYPE_PROGRAM_TRIGGER_PEND:
                sid = (UINT16)SXM_GET_MREF_WSID(param);
                if(sid == gTunedSID) {
                    cli_printf_for_sid(sid,"\nPEND -   WBMD PROGRAM TRIGGER");
                    show_wbmd_mref(param);
                }
            break;
        case (int)SXM_WBMD_TYPE_PROGRAM_ARM_PEND:
                sid = (UINT16)SXM_GET_MREF_WSID(param);
                if(sid == gTunedSID) {
                    cli_printf_for_sid(sid,"\nPEND -   WBMD PROGRAM ARM");
                    show_wbmd_mref(param);
                }
            break;
        case (int)SXM_WBMD_TYPE_SEGMENT_TRIGGER_PEND:
                sid = (UINT16)SXM_GET_MREF_WSID(param);
                if(sid == gTunedSID) {
                    cli_printf_for_sid(sid,"\nPEND -   WBMD SEGMENT TRIGGER");
                    show_wbmd_mref(param);
                }
            break;
        case (int)SXM_WBMD_TYPE_SEGMENT_ARM_PEND:
                sid = (UINT16)SXM_GET_MREF_WSID(param);
                if(sid == gTunedSID) {
                    cli_printf_for_sid(sid,"\nPEND -   WBMD SEGMENT ARM");
                    show_wbmd_mref(param);
                }
            break;
       /************************************************************************/
       /* WBMD DATA NOTIFICATION (WBMD DATA RECEIVED, BUT WAITING FOR MREF)    */
       /************************************************************************/
       case (int)SXM_WBMD_TYPE_CUT_DATA:
                sid = (UINT16)SXM_GET_MREF_WSID(param);
               if(sid == gTunedSID) {
                    cli_printf_for_sid(sid,"\nDATA -   WBMD CUT TABLE DATA RECEIVED");
                    rc = sxm_wbmd_cut_extract(param, &cutData);
                    if (rc == SXM_E_OK) {
                        show_cut_object(&cutData);
                    }
                    else {
                        cli_printf_for_sid(sid,"WBMD Cut Extract Error: %d", rc);
                    }
               }
           break;
       case (int)SXM_WBMD_TYPE_PROGRAM_DATA:
               sid = (UINT16)SXM_GET_MREF_WSID(param);
               if(sid == gTunedSID) {
                   cli_printf_for_sid(sid,"\nDATA -   WBMD PROGRAM TABLE DATA RECEIVED");
                   rc = sxm_wbmd_pg_for_mref_extract(param, &pgData);
                   if (rc == SXM_E_OK) {
                        show_pg_object(&pgData);
                    }
                    else {
                         cli_printf_for_sid(sid,"WBMD Program Extract Error: %d", rc);
                    }
                }
           break;
       case (int)SXM_WBMD_TYPE_SEGMENT_DATA:
               sid = (UINT16)SXM_GET_MREF_WSID(param);
               if(sid == gTunedSID) {
                   cli_printf_for_sid(sid,"\nDATA -   WBMD SEGMENT TABLE DATA RECEIVED");
                    rc = sxm_wbmd_seg_for_mref_extract(param, &segData);
                    if (rc == SXM_E_OK) {
                        show_seg_object(&segData);
                    }
                    else {
                        cli_printf_for_sid(sid,"WBMD Segment Extract Error: %d", rc);
                    }
                }
           break;
       /************************************************************************/
       /* WBMD ERROR NOTIFICATION                                              */
       /************************************************************************/
       case SXM_WBMD_TYPE_ERROR_NOTIFICATION:
           cli_printf("\n<<<----ERROR MESSAGE---->>>");
           cli_printf("Error #%d", param);
             switch (param) {
                 case SXM_WBMD_ERROR_BAD_CUT_MREF:
                     cli_printf("Invalid Cut Mref Type Received");
                 break;
                 case SXM_WBMD_ERROR_BAD_SEG_MREF:
                     cli_printf("Invalid Segment Mref Type Received");
                 break;
                 case SXM_WBMD_ERROR_BAD_PG_MREF:
                     cli_printf("Invalid Program Mref Type Received");
                 break;
             }           
             break;
       default:
             cli_print_status("WBMD REQUEST", (int)type, (int)param);
         break;
     }

}

/************************************************************************
* Name: wbmd_status_command
* 
* Description: This function retrieves the current status of the 
* service and displays it on the debug interface.
*
* Parameters:
* si - int
* 
* Returns:
* Value showing the status of the service.
*
************************************************************************/
static Value *wbmd_status_command(CliParserDesc parserDesc, int si) {

    SXMStatus status;
    int rc = sxm_wbmd_status(&status);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_wbmd_status", rc);
    }
    else
    {
        show_status(&status);
    }

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: wbmd_showsupercat
* 
* Description: This function displays super category object for specific super category.
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *wbmd_showsupercat(CliParserDesc parserDesc, int si) {
    int rc; 
    int intCatNum;
    UINT8 superCatNum;
 
    if (cli_parser_get_int(parserDesc, si, &intCatNum) != 0) {
        if (0 <= intCatNum && intCatNum <= UINT8MAX) {
            superCatNum = (UINT8)intCatNum;
            if ((rc = sxm_wbmd_super_cat_extract(superCatNum, &superCatObject)) == SXM_E_OK) {
                show_super_cat_object(&superCatObject);
            } else {
                cli_sdk_error("sxm_wbmd_super_cat_extract", rc); 
            } 
        } else {
            rc = SXM_E_INVAL;
            cli_sdk_error("category number is out of range ", SXM_E_INVAL);
        }
    } else {
        rc = SXM_E_ERROR;
        cli_sdk_error("wbmd_supercat error calling cli_parser_get_int ", SXM_E_ERROR);
    }

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: wbmd_showsupercatall
* 
* Description: This function displays super category objects for all super category.
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *wbmd_showsupercatall(CliParserDesc parserDesc, int si) {
    int rc;
    UNUSED_VAR(si);

    if ((rc = sxm_wbmd_super_cat_all_extract(&superCatAllObject))== SXM_E_OK) {
        show_super_cat_all_object(&superCatAllObject);
    } else {
         cli_sdk_error("sxm_wbmd_super_cat_all_extract", rc);
    }

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: wbmd_showcat
* 
* Description: This function displays category object for specific category.
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *wbmd_showcat(CliParserDesc parserDesc, int si) {
    int rc;
    int intCatNum;
    UINT8 catNum;
 
    if (cli_parser_get_int(parserDesc, si, &intCatNum) != 0) {
        if (0 <= intCatNum && intCatNum <= UINT8MAX) {
            catNum = (UINT8)intCatNum;
            if ((rc = sxm_wbmd_cat_extract(catNum, &catObject)) == SXM_E_OK) {
                show_cat_object(&catObject);
            } else {
                cli_sdk_error("sxm_wbmd_cat_extract", rc);
            } 
        } else {
            rc = SXM_E_INVAL;
            cli_sdk_error("category number is out of range ", SXM_E_INVAL);
        }
    } else {
        rc = SXM_E_ERROR;
        cli_sdk_error("wbmd_showcat error calling cli_parser_get_int ", SXM_E_ERROR);
    }

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: wbmd_showsupercatall
* 
* Description: This function displays super category objects for all super category.
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *wbmd_showcatall(CliParserDesc parserDesc, int si) {
    int rc;
    UNUSED_VAR(si);
    
    if ((rc = sxm_wbmd_cat_all_extract(&catAllObject)) == SXM_E_OK) {
            show_cat_all_object(&catAllObject);
    }
    else {
         cli_sdk_error("sxm_wbmd_cat_all_extract", rc);
    }

    CLI_RET_INT(rc);
}


/************************************************************************
* Name: wbmd_showsupercatId
* 
* Description: This function displays super category ID for a given category 
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *wbmd_showsupercatId(CliParserDesc parserDesc, int si) {
    int rc;
    int catId;
    SXM_WBMD_SUPERCATID_LIST catIdList;

    
    ARG_INT(0, showsupercatid, catId);
    
    if ((rc = sxm_wbmd_cat_get_supercat_id_extract((UINT8) catId, &catIdList)) == SXM_E_OK) {
            show_supercatid_object((UINT8) catId, &catIdList);
    }
    else {
         cli_sdk_error("sxm_wbmd_cat_get_supercat_id_extract", rc);
    }

    CLI_RET_INT(rc);
}


/************************************************************************
* Name: wbmd_showcatver
* 
* Description: This function displays channel table version.
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *wbmd_showcatver(CliParserDesc parserDesc, int si) {
    int rc;
    SXM_WBMD_VER_CAT catVer;
    UNUSED_VAR(si);
    
    if ((rc = sxm_wbmd_cat_ver_extract(&catVer)) == SXM_E_OK) {
        show_cat_table_ver(&catVer);
    }
    else {
         cli_sdk_error("wbmd_showcatver", rc);
    }

    CLI_RET_INT(rc);
}


/************************************************************************
* Name: wbmd_showch
* 
* Description: This function displays channel table info for specific channel.
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *wbmd_showch(CliParserDesc parserDesc, int si) {
    int rc;  
    int intChNum;
    UINT16 chNum;
 
    if (cli_parser_get_int(parserDesc, si, &intChNum) != 0) {
        if (0 <= intChNum && intChNum <= UINT16MAX) {
            chNum = (UINT16)intChNum;
            if ((rc = sxm_wbmd_ch_entry_extract_ch(chNum, &chTableEntry)) == SXM_E_OK) {
                show_ch_table_entry(&chTableEntry);
            }  
        } else {
            rc = SXM_E_INVAL;
            cli_sdk_error("channel number is out of range ", SXM_E_INVAL);
        }
    } else {
        rc = SXM_E_ERROR;
        cli_sdk_error("wbmd_showch error calling cli_parser_get_int ", SXM_E_ERROR);
    }

    CLI_RET_INT(rc);
}


/************************************************************************
* Name: wbmd_showchbysid
* 
* Description: This function displays channel table info for specific sid.
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *wbmd_showchbysid(CliParserDesc parserDesc, int si) {
    int rc;  
    int intSidNum;
    UINT16 sidNum;
 
    if (cli_parser_get_int(parserDesc, si, &intSidNum) != 0) {
        if (0 <= intSidNum && intSidNum <= UINT16MAX) {
            sidNum = (UINT16)intSidNum;
            if ((rc = sxm_wbmd_ch_entry_extract_sid(sidNum, &chTableEntry)) == SXM_E_OK) {
                show_ch_table_entry(&chTableEntry);
            }  
        } else {
            rc = SXM_E_INVAL;
            cli_sdk_error("channel number is out of range ", SXM_E_INVAL);
        }
    } else {
        rc = SXM_E_ERROR;
        cli_sdk_error("wbmd_showch error calling cli_parser_get_int ", SXM_E_ERROR);
    }

    CLI_RET_INT(rc);
}


/************************************************************************
* Name: wbmd_showchchlist
* 
* Description: This function displays channel table info for  channel list.
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *wbmd_showchchlist(CliParserDesc parserDesc, int si) {
     INT32 rc;
     UINT16 ch_index;
     Array *chs;

    ARG_ARRAY(0, chlist_entry, chs);
    
     if  ((chs->size != 2) || (chs->count == 0) || (chs->count > (SXI_SP_MAX_SID + 1))) {
         cli_parser_error(" channel list: invalid array");
         CLI_RET_ERROR(PARSE_E_ARG);
     }

     rc = sxm_wbmd_ch_entry_chlist_extract((UINT16)chs->count,chs->array.s,chTableEntryList);
         
     if(rc == SXM_E_OK) {

        /* display the channels */
        for(ch_index = 0; ch_index < chs->count; ch_index++) {

            if(CLI_ISBITSET(chTableEntryList[ch_index].valid, SXM_CH_WSID_VALID)) {
                show_ch_table_entry(&chTableEntryList[ch_index]);
            }
            else { 

                cli_printf("  channel not available:  %d", chs->array.s[ch_index]);
            }
        }
     }
     else {
         
         cli_sdk_error("wbmd_showchchlist", rc);
    }
    
    CLI_RET_INT(rc);
}

/************************************************************************
* Name: wbmd_showchsidlist
* 
* Description: This function displays channel table info for  channel list.
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *wbmd_showchsidlist(CliParserDesc parserDesc, int si) {
     INT32 rc;
     UINT16 sid_index;
     Array *sids;

    ARG_ARRAY(0, chsidlist_entry, sids);
    
     if  ((sids->size != 2) || (sids->count == 0) || (sids->count > (SXI_SP_MAX_SID + 1))) {
         cli_parser_error(" channel list: invalid array");
         CLI_RET_ERROR(PARSE_E_ARG);
     }

     rc = sxm_wbmd_ch_entry_sidlist_extract((UINT16)sids->count,sids->array.s,chTableEntryList);
         
     if(rc == SXM_E_OK) {

        /* display the channels */
        for(sid_index = 0; sid_index < sids->count; sid_index++) {

            if(CLI_ISBITSET(chTableEntryList[sid_index].valid, SXM_CH_WSID_VALID)) {
                show_ch_table_entry(&chTableEntryList[sid_index]);
            }
            else { 

                cli_printf("  sid not available:  %d", sids->array.s[sid_index]);
            }
        }
     }
     else {
         
         cli_sdk_error("wbmd_showchsidlist", rc);
    }
    
    CLI_RET_INT(rc);
}


/************************************************************************
* Name: wbmd_showchall
* 
* Description: This function displays channel  table for all channels.
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *wbmd_showchall(CliParserDesc parserDesc, int si) {
    int rc;
    UNUSED_VAR(si);

    if ((rc = sxm_wbmd_ch_all_extract(&chTable)) == SXM_E_OK) {
        show_ch_table_all(&chTable);
    }

    CLI_RET_INT(rc);
}


/************************************************************************
* Name: wbmd_showextchall
*
* Description: This function displays extended channel  table for all channels.
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
#if SXM_USE_WBMD_EXT_IP
static Value *wbmd_showextchall(CliParserDesc parserDesc, int si) {
    int rc;
    UNUSED_VAR(si);

    if ((rc = sxm_wbmd_ext_ch_all_extract(&extChTable)) == SXM_E_OK) {
        show_ext_ch_table_all(&extChTable);
    }

    CLI_RET_INT(rc);
}
#endif

/************************************************************************
* Name: wbmd_showchall
* 
* Description: This function displays channel table header.
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *wbmd_showchhdr(CliParserDesc parserDesc, int si) {
    int rc;
    UNUSED_VAR(si);

    if ((rc = sxm_wbmd_ch_header_extract(&chTableHeader)) == SXM_E_OK) {
        show_ch_table_header(&chTableHeader);
    }

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: wbmd_sortsidlist
* 
* Description: This function displays channel table sorted by sid number
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *wbmd_sortsidlist(CliParserDesc parserDesc, int si) {
    INT32 rc;
    INT32 catId, sidListNum;
    INT32 overRides;
    Array *sids;
    UINT16 chNumRet;

    
    ARG_INT(0, sortsid_list, catId);
    ARG_INT(1, sortsid_list, overRides);
    ARG_INT(2, sortsid_list, sidListNum);
    ARG_ARRAY(3, sortsid_list, sids);

    if  ((catId != SXM_WBMD_CAT_ALL_NUM) && (sidListNum != 0) && ((sids->size != 2) || (sids->count < sidListNum))) {
        cli_parser_error("SID sorted list: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if(sidListNum == 0) {
        rc = sxm_wbmd_ch_entry_sort_sidnum_sidlist_extract((UINT8) catId, (UINT8) overRides,(UINT16) sidListNum,NULL,&chNumRet, &chTable);
    }
    else { 
        rc = sxm_wbmd_ch_entry_sort_sidnum_sidlist_extract((UINT8) catId, (UINT8) overRides,(UINT16) sidListNum,sids->array.s,&chNumRet, &chTable);
    }
    if(rc == SXM_E_OK) {
        cli_printf("WBMD Channel Number: %d", chNumRet);
        if(chNumRet > 0) {
            show_ch_table_all(&chTable);
        }
    }
    else {
        
        cli_sdk_error("wbmd_sortsidlist", rc);
   }

   CLI_RET_INT(rc);

}


/************************************************************************
* Name: wbmd_sortsidmap
* 
* Description: This function displays channel table sorted by sid number
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *wbmd_sortsidmap(CliParserDesc parserDesc, int si) {
    INT32 rc;
    INT32 catId;
    INT32 overRides;
    Array *sids;
    UINT16 chNumRet;
  
    ARG_INT(0, sortsid_map, catId);
    ARG_INT(1, sortsid_map, overRides);
    ARG_ARRAY(2, sortsid_map, sids);

    if  ((catId != SXM_WBMD_CAT_ALL_NUM) && ((sids->size != 1) || (sids->count != ((SXI_SP_MAX_SID + 1)/8)))) {
        cli_parser_error("channel sorted map: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    rc = sxm_wbmd_ch_entry_sort_sidnum_sidmap_extract((UINT8) catId, (UINT8) overRides,sids->array.b,&chNumRet, &chTable);

 
    if(rc == SXM_E_OK) {
        cli_printf("WBMD Channel Number: %d", chNumRet);
        if(chNumRet > 0) {
            show_ch_table_all(&chTable);
        }
    }
    else {
        
        cli_sdk_error("wbmd_sortsidmap", rc);
   }

   CLI_RET_INT(rc);

}


/************************************************************************
* Name: wbmd_sortchlist
* 
* Description: This function displays channel table sorted by channel number
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *wbmd_sortchlist(CliParserDesc parserDesc, int si) {
    INT32 rc;
    INT32 catId, sidListNum;
    INT32 overRides;
    Array *sids;
    UINT16 chNumRet;

    
    ARG_INT(0, sortch_list, catId);
    ARG_INT(1, sortch_list, overRides);
    ARG_INT(2, sortch_list, sidListNum);
    ARG_ARRAY(3, sortch_list, sids);

    if  ((catId != SXM_WBMD_CAT_ALL_NUM) && (sidListNum != 0) && ((sids->size != 2) || (sids->count < sidListNum))) {
        cli_parser_error("channel sorted list: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if(sidListNum == 0) {
        rc = sxm_wbmd_ch_entry_sort_chnum_sidlist_extract((UINT8) catId, (UINT8) overRides,(UINT16) sidListNum,NULL,&chNumRet, &chTable);
    }
    else { 
        rc = sxm_wbmd_ch_entry_sort_chnum_sidlist_extract((UINT8) catId, (UINT8) overRides,(UINT16) sidListNum,sids->array.s,&chNumRet, &chTable);
    }
    if(rc == SXM_E_OK) {
        cli_printf("WBMD Channel Number: %d", chNumRet);
        if(chNumRet > 0) {
            show_ch_table_all(&chTable);
        }
    }
    else {
        
        cli_sdk_error("wbmd_sortchlist", rc);
   }

   CLI_RET_INT(rc);

}


/************************************************************************
* Name: wbmd_sortchmap
* 
* Description: This function displays channel table sorted by channel number
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *wbmd_sortchmap(CliParserDesc parserDesc, int si) {
    INT32 rc;
    INT32 catId;
    INT32 overRides;
    Array *sids;
    UINT16 chNumRet;
  
    ARG_INT(0, sortch_map, catId);
    ARG_INT(1, sortch_map, overRides);
    ARG_ARRAY(2, sortch_map, sids);

    if  ((catId != SXM_WBMD_CAT_ALL_NUM) && ((sids->size != 1) || (sids->count != ((SXI_SP_MAX_SID + 1)/8)))) {
        cli_parser_error("channel sorted map: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    rc = sxm_wbmd_ch_entry_sort_chnum_sidmap_extract((UINT8) catId, (UINT8) overRides,sids->array.b,&chNumRet, &chTable);

 
    if(rc == SXM_E_OK) {
        cli_printf("WBMD Channel Number: %d", chNumRet);
        if(chNumRet > 0) {
            show_ch_table_all(&chTable);
        }
    }
    else {
        
        cli_sdk_error("wbmd_sortchmap", rc);
   }

   CLI_RET_INT(rc);

}

/************************************************************************
* Name: wbmd_sortsidattrlist
* 
* Description: This function displays channel attributes table sorted by sid number
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *wbmd_sortsidattrlist(CliParserDesc parserDesc, int si) {
    INT32 rc;
    INT32 catId, sidListNum;
    INT32 overRides;
    Array *sids;
    UINT16 chNumRet;

    
    ARG_INT(0, sortsidattr_list, catId);
    ARG_INT(1, sortsidattr_list, overRides);
    ARG_INT(2, sortsidattr_list, sidListNum);
    ARG_ARRAY(3, sortsidattr_list, sids);

    if  ((catId != SXM_WBMD_CAT_ALL_NUM) && (sidListNum != 0) && ((sids->size != 2) || (sids->count < sidListNum))) {
        cli_parser_error("channel sorted attribute list: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if(sidListNum == 0) {
        rc = sxm_wbmd_ch_wattr_sort_sidnum_sidlist_extract((UINT8) catId, (UINT8) overRides,(UINT16) sidListNum,NULL,&chNumRet, &chAttr);
    }
    else { 
        rc = sxm_wbmd_ch_wattr_sort_sidnum_sidlist_extract((UINT8) catId, (UINT8) overRides,(UINT16) sidListNum,sids->array.s,&chNumRet, &chAttr);
    }
    if(rc == SXM_E_OK) {
        cli_printf("WBMD Channel Number: %d", chNumRet);
        if(chNumRet > 0) {
            show_ch_attr_all(chNumRet, &chAttr);
        }
    }
    else {
        
        cli_sdk_error("wbmd_sortsidattrlist", rc);
   }

   CLI_RET_INT(rc);

}


/************************************************************************
* Name: wbmd_sortsidattrmap
* 
* Description: This function displays channel attributes table sorted by sid number
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *wbmd_sortsidattrmap(CliParserDesc parserDesc, int si) {
    INT32 rc;
    INT32 catId;
    INT32 overRides;
    Array *sids;
    UINT16 chNumRet;
  
    ARG_INT(0, sortsidattr_map, catId);
    ARG_INT(1, sortsidattr_map, overRides);
    ARG_ARRAY(2, sortsidattr_map, sids);

    if  ((catId != SXM_WBMD_CAT_ALL_NUM) && ((sids->size != 1) || (sids->count != ((SXI_SP_MAX_SID + 1)/8)))) {
        cli_parser_error("channel sorted map: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    rc = sxm_wbmd_ch_wattr_sort_sidnum_sidmap_extract((UINT8) catId, (UINT8) overRides,sids->array.b,&chNumRet, &chAttr);

 
    if(rc == SXM_E_OK) {
        cli_printf("WBMD Channel Number: %d", chNumRet);
        if(chNumRet > 0) {
            show_ch_attr_all(chNumRet, &chAttr);
        }
    }
    else {
        
        cli_sdk_error("wbmd_sortsidattrmap", rc);
   }

   CLI_RET_INT(rc);

}


/************************************************************************
* Name: wbmd_sortchattrlist
* 
* Description: This function displays channel attributes table sorted by channel number
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *wbmd_sortchattrlist(CliParserDesc parserDesc, int si) {
    INT32 rc;
    INT32 catId, sidListNum;
    INT32 overRides;
    Array *sids;
    UINT16 chNumRet;

    
    ARG_INT(0, sortchattr_list, catId);
    ARG_INT(1, sortchattr_list, overRides);
    ARG_INT(2, sortchattr_list, sidListNum);
    ARG_ARRAY(3, sortchattr_list, sids);

    if  ((catId != SXM_WBMD_CAT_ALL_NUM) && (sidListNum != 0) && ((sids->size != 2) || (sids->count < sidListNum))) {
        cli_parser_error("channel sorted attribute list: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if(sidListNum == 0) {
        rc = sxm_wbmd_ch_wattr_sort_chnum_sidlist_extract((UINT8) catId, (UINT8) overRides,(UINT16) sidListNum,NULL,&chNumRet, &chAttr);
    }
    else { 
        rc = sxm_wbmd_ch_wattr_sort_chnum_sidlist_extract((UINT8) catId, (UINT8) overRides,(UINT16) sidListNum,sids->array.s,&chNumRet, &chAttr);
    }
    if(rc == SXM_E_OK) {
        cli_printf("WBMD Channel Number: %d", chNumRet);
        if(chNumRet > 0) {
            show_ch_attr_all(chNumRet, &chAttr);
        }
    }
    else {
        
        cli_sdk_error("wbmd_sortchattrlist", rc);
   }

   CLI_RET_INT(rc);

}


/************************************************************************
* Name: wbmd_sortchmap
* 
* Description: This function displays channel attributes table sorted by channel number
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *wbmd_sortchattrmap(CliParserDesc parserDesc, int si) {
    INT32 rc;
    INT32 catId;
    INT32 overRides;
    Array *sids;
    UINT16 chNumRet;
  
    ARG_INT(0, sortchattr_map, catId);
    ARG_INT(1, sortchattr_map, overRides);
    ARG_ARRAY(2, sortchattr_map, sids);

    if  ((catId != SXM_WBMD_CAT_ALL_NUM) && ((sids->size != 1) || (sids->count != ((SXI_SP_MAX_SID + 1)/8)))) {
        cli_parser_error("channel sorted map: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    rc = sxm_wbmd_ch_wattr_sort_chnum_sidmap_extract((UINT8) catId, (UINT8) overRides,sids->array.b,&chNumRet, &chAttr);

 
    if(rc == SXM_E_OK) {
        cli_printf("WBMD Channel Number: %d", chNumRet);
        if(chNumRet > 0) {
            show_ch_attr_all(chNumRet, &chAttr);
        }
    }
    else {
        
        cli_sdk_error("wbmd_sortchattrmap", rc);
   }

   CLI_RET_INT(rc);

}


/************************************************************************
* Name: wbmd_showchver
* 
* Description: This function displays channel table version.
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *wbmd_showchver(CliParserDesc parserDesc, int si) {
    int rc;
    SXM_WBMD_VER_CH chVer;
    UNUSED_VAR(si);
    
    if ((rc = sxm_wbmd_ch_ver_extract(&chVer)) == SXM_E_OK) {
        show_ch_table_ver(&chVer);
    } else {
         cli_sdk_error("wbmd_showchver", rc);
    }

    CLI_RET_INT(rc);
}

#ifdef _DEBUG_SXM
/************************************************************************
* Name: wbmd_showcut
* 
* Description: This function displays cut table info for specific row.
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *wbmd_showcut(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;  

    int row;
 
    ARG_INT(0, wbmd, row);
    if (row < 1024) {
        sxm_wbmd_print_cut_row(row);
    }
    else {
        rc = SXM_E_ERROR;
    }

    CLI_RET_INT(rc);
}
#endif

/************************************************************************
* Name: wbmd_cut_extract_command
* 
* Description: 
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the command.
*
************************************************************************/
static Value *wbmd_cut_extract_command(CliParserDesc parserDesc, int si) {
    SXM_WBMD_CUT cutData;
    INT32 rc = SXM_E_OK;
    int mRef;

    ARG_INT(0, wbmd, mRef);

    memset(&cutData, 0, sizeof(SXM_WBMD_CUT));
    rc = sxm_wbmd_cut_extract((UINT32)mRef, &cutData);
    if (rc == SXM_E_OK) {
        show_cut_object(&cutData);
    } else {
        cli_printf("WBMD Cut Extract Error: %d", rc);
    }
    
    CLI_RET_INT(rc);
}

/************************************************************************
* Name: wbmd_cut_notification_extract_command
* 
* Description: Extract data for the Cut Trigger Notification.
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the command.
*
************************************************************************/
static Value *wbmd_cut_notification_extract_command(CliParserDesc parserDesc, int si) {
    SXM_WBMD_MREF_NOTIFICATION data;
    INT32 rc = SXM_E_OK;
    int mRef;
    int type;

    /* user-entered mRef to extract */
    ARG_INT(0, wbmd, mRef);
    ARG_INT(1, wbmd, type);

    memset(&data, 0, sizeof(SXM_WBMD_MREF_NOTIFICATION));
    rc = sxm_wbmd_cut_notification_extract((UINT32)mRef, (CACHE_TYPE_SPECIFIER)type, &data);
    if (rc == SXM_E_OK) {
        if (type == SXM_TRIGGER_CACHE) {
            show_cut_not_object(&data);
        }
        else {
            show_cut_notla_object(&data);
        }
    }
    else {
        cli_printf("WBMD Cut Notification Extract Error: %d", rc);
    }
    
    CLI_RET_INT(rc);
}

/************************************************************************
* Name: wbmd_cut_notification_extract_by_sid_command
* 
* Description: Extract data for the Cut Notification using SID to look up item.
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the command.
*
************************************************************************/
static Value *wbmd_cut_notification_extract_by_sid_command(CliParserDesc parserDesc, int si) {
    SXM_WBMD_MREF_NOTIFICATION data;
    INT32 rc = SXM_E_OK;
    int sid;
    int type;

    /* user-entered mRef to extract */
    ARG_INT(0, wbmd, sid);
    ARG_INT(1, wbmd, type);

    memset(&data, 0, sizeof(SXM_WBMD_MREF_NOTIFICATION));
    rc = sxm_wbmd_cut_not_extract_by_sid((UINT16)sid, (CACHE_TYPE_SPECIFIER)type, &data);
    if (rc == SXM_E_OK) {
        if (type == SXM_TRIGGER_CACHE) {
            show_cut_not_object(&data);
        }
        else {
            show_cut_notla_object(&data);
        }
    }
    else {
        cli_printf("WBMD Cut Notification Extract By SID Error: %d", rc);
    }
    
    CLI_RET_INT(rc);
}

/************************************************************************
* Name: wbmd_cut_show_list_sid
* 
* Description: 
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the command.
*
************************************************************************/
static Value *wbmd_cut_show_list_sid(CliParserDesc parserDesc, int si) {
    INT32 rc = SXM_E_OK;
    int intsid, i;
    UINT16 count = 0, sid; 
    UINT16 actCount;
    SXM_WBMD_CUT *pCutList = NULL;

    ARG_INT(0, wbmd, intsid);
    if (intsid < 0 || intsid > UINT16MAX) {
        cli_printf("Invalid SID %d", intsid);
        CLI_RET_INT(SXM_E_INVAL);
    }

    sid = (UINT16)intsid;

    /* expected number of entries can be determined with this function or set as app requires */
    rc = sxm_wbmd_cut_count_for_list_extract(sid, &count);
    if (rc == SXM_E_OK) {
        if ((pCutList = (SXM_WBMD_CUT *)sxe_malloc(sizeof(SXM_WBMD_CUT) * count)) != NULL) {
            rc = sxm_wbmd_cut_list_extract(sid, count, &actCount, pCutList);

            if (rc == SXM_E_OK) {
                if (actCount != 0) {
                   for (i = 0; i < actCount; i++) {
                       show_cut_object(&pCutList[i]);
                   }
                } else {
                    cli_printf("No cuts for sid: %d available.", sid);
                }
            } else {
                /* not enough memory allocated, show partial list and indicate problem */
                if (rc == SXM_E_RESOURCE) {
                    if (actCount != 0) {
                       for (i = 0; i < actCount; i++) {
                           show_cut_object(&pCutList[i]);
                       }
                    }
                    cli_printf("Insufficient size allocated for number of items in list.");
                }
                else if (rc == SXM_E_NOENT) {
                    cli_printf("No entries found for SID %d.", sid);
                }
                else {
                    cli_printf("Problem extracting cut list for sid: %d  rc: %d.", sid, rc);
                }
            }

        } else {
            cli_printf("Internal error! Unable to allocate memory for list.");
        }
    }
    else {
        cli_printf("Unable to determine size to allocate.");
    }
    if (pCutList != NULL) {
        sxe_free(pCutList);
    }

    CLI_RET_INT(rc); 
}

/************************************************************************
* Name: wbmd_ext_cut_extract_list
* 
* Description: 
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the command.
*
************************************************************************/
#if SXM_USE_WBMD_EXT_IP
static Value *wbmd_ext_cut_extract_list(CliParserDesc parserDesc, int si) {
    INT32 rc = SXM_E_OK;
    int eSid_int, playTime_int, newFlag_int; 
    BOOL newFlag; 
    UINT32 playTime;
    UINT16 eSid;
    UINT16 count_i, count;
    UINT16 actCount;
    SXM_EXT_EXTRACT_FILTER extExtractFilter; 
    SXM_WBMD_EXT_CUT *pExtCutList = NULL;

    ARG_INT(0, extNewFlag, newFlag_int);
    ARG_INT(1, extplayTime, playTime_int);
    ARG_INT(2, exteSid, eSid_int);

    /* range check the new flag */
    if((newFlag_int != 0) && (newFlag_int != 1)) {
        cli_printf("Invalid New Flag %d", newFlag_int);
        CLI_RET_INT(SXM_E_INVAL);
    }

    newFlag = (BOOL) newFlag_int;
    eSid = (UINT16) eSid_int; 
    playTime = (UINT32) playTime_int;
    
    /* Is the request to extract only new entries that have not previously 
        been extracted by the application ? */
   if(newFlag == TRUE) {
        /* extract new enties only (not previously extracted) */
        if((playTime == 0) && (eSid == 0)) {
            extExtractFilter = SXM_WBMD_EXT_EXTRACT_FILTER_NEW;
        } else if((playTime > 0) && (eSid == 0)) {
            extExtractFilter = SXM_WBMD_EXT_EXTRACT_FILTER_NEW_PLAYTIME; 
        } else if((playTime == 0) && (eSid > 0)) {
            extExtractFilter = SXM_WBMD_EXT_EXTRACT_FILTER_NEW_ESID;
        } else {
            extExtractFilter = SXM_WBMD_EXT_EXTRACT_FILTER_NEW_ESID_AND_PLAYTIME;
        }
    } else {
       /* extract all entries for the given filter */
       if((playTime == 0) && (eSid == 0)) {
           extExtractFilter = SXM_WBMD_EXT_EXTRACT_FILTER_NONE;
       } else if((playTime > 0) && (eSid == 0)) {
           extExtractFilter = SXM_WBMD_EXT_EXTRACT_FILTER_PLAYTIME; 
       } else if((playTime == 0) && (eSid > 0)) {
           extExtractFilter = SXM_WBMD_EXT_EXTRACT_FILTER_ESID;
       } else {
           extExtractFilter = SXM_WBMD_EXT_EXTRACT_FILTER_ESID_AND_PLAYTIME;
       }
    }


    /* range check the eSid */
    if (((extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_ESID) ||
              (extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_ESID_AND_PLAYTIME) || 
              (extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_NEW_ESID) ||
              (extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_NEW_ESID_AND_PLAYTIME)) &&
              ((eSid < SXM_ARCH_NUM_EXT_SAT_SIDS) || (eSid >= SXM_ARCH_NUM_EXT_IP_SIDS))) {
        cli_printf("Invalid eSID %d", eSid);
        CLI_RET_INT(SXM_E_INVAL);
    }


    /* expected number of entries can be determined with this function or set as app requires */
    rc = sxm_wbmd_ext_cut_count_for_list_extract(extExtractFilter, playTime, eSid, &count);

    /* got cut, now lets do the extraction of the extended cut table */
    if (rc == SXM_E_OK) {
        if ((pExtCutList = (SXM_WBMD_EXT_CUT *)sxe_malloc(sizeof(SXM_WBMD_EXT_CUT) * count)) != NULL) {
            rc = sxm_wbmd_ext_cut_list_extract(extExtractFilter, playTime, eSid, count, &actCount, pExtCutList);

            /* successfully extracted extended list */
            if (rc == SXM_E_OK) {
                if (actCount != 0) {
                   for (count_i = 0; count_i < actCount; count_i++) {
                       show_ext_cut_object(&pExtCutList[count_i]);
                   }
                } else {
                    cli_printf("count_i available.");
                }
            } else {
            /* not enough memory allocated, show partial list and indicate problem */
                if (rc == SXM_E_RESOURCE) {
                    if (actCount != 0) {
                       for (count_i = 0; count_i< actCount; count_i++) {
                           show_ext_cut_object(&pExtCutList[count_i]);
                       }
                    }
                    cli_printf("Insufficient size allocated for number of items in list.");
                }
                else if (rc == SXM_E_NOENT) {
                    cli_printf("No entries found for newFlag %d, playTime %d, eSid %d.", 
                        newFlag, playTime, eSid);
                }
                else {
                    cli_printf("Problem extracting cut list for newFlag %d, playTime %d, eSid %d,  rc: %d.", 
                        newFlag, playTime, eSid, rc);
                }
            }

        } else {
            cli_printf("Internal error! Unable to allocate memory for list.");
        }
    }
    else {
        cli_printf("Unable to determine size to allocate.");
    }
    if (pExtCutList != NULL) {
        sxe_free(pExtCutList);
    }

    CLI_RET_INT(rc); 

}
#endif


/************************************************************************
* Name: wbmd_ext_cachetime_command
* 
* Description: 
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the command.
*
************************************************************************/
#if SXM_USE_WBMD_EXT_IP
static Value *wbmd_ext_cachetime_command(CliParserDesc parserDesc, int si) {
    INT32 rc = SXM_E_OK;
    INT32 extCacheEntryDurationTime_int;
    UINT16 extCacheEntryDurationTime;
    
    ARG_INT(0, extCacheEntryDurTime, extCacheEntryDurationTime_int);

    /* range check the extended cache time*/
    if ((extCacheEntryDurationTime_int <= SXM_EXT_CACHE_MIN_DURATION_TO_KEEP) ||
        (extCacheEntryDurationTime_int > SXM_EXT_CACHE_MAX_DURATION_TO_KEEP)) {
        cli_printf("Invalid Cache Duration Time %d", extCacheEntryDurationTime_int);
        CLI_RET_INT(SXM_E_INVAL);
    }

    extCacheEntryDurationTime = (UINT16) extCacheEntryDurationTime_int; 
    
    rc = sxm_wbmd_ext_cache_time_set(extCacheEntryDurationTime);

    if(rc == SXM_E_OK) {
        cli_printf("SUCCESSFUL: New Extended Cache Duration Time = %d",extCacheEntryDurationTime);
    } else {
        cli_printf("FAILURE: Could not set the Cache Duration Time");
    }
    
    CLI_RET_INT(rc);

}
#endif

/************************************************************************
* Name: wbmd_pg_show
* 
* Description: 
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the command.
*
************************************************************************/
static Value *wbmd_pg_show(CliParserDesc parserDesc, int si) {
    SXM_WBMD_PROGRAM pgData;
    INT32 rc = SXM_E_OK;
    int mRef;

    ARG_INT(0, wbmd, mRef);

    memset(&pgData, 0, sizeof(SXM_WBMD_PROGRAM));
    rc = sxm_wbmd_pg_for_mref_extract((UINT32)mRef, &pgData);

    if (rc == SXM_E_OK) {
      show_pg_object(&pgData);
    }
    else {
        cli_printf("WBMD Program Extract Error: %d", rc);
    }
    
    CLI_RET_INT(rc);
}

/************************************************************************
* Name: wbmd_pg_show_list_mref
* 
* Description: 
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the command.
*
************************************************************************/
static Value *wbmd_pg_show_list_mref(CliParserDesc parserDesc, int si) {
    #define MAX_MREF_LIST_SIZE (30) // arbitrary # for illustration purposes.
    int rc = SXM_E_OK;    
    UINT32 mRefCount, i;
    UINT32 mRefList[MAX_MREF_LIST_SIZE];
    BOOL *pMrefFoundList = NULL;
    SXM_WBMD_PROGRAM *pProgList = NULL;
    
    for (mRefCount = 0; mRefCount < MAX_MREF_LIST_SIZE; mRefCount++) {
        if ((cli_parser_get_int(parserDesc, si + (int)mRefCount, (int *)&mRefList[mRefCount])) == 0) {
            break;
        }
    }
           
    if (mRefCount != 0) {

        if ((pMrefFoundList = (BOOL *)sxe_malloc(sizeof(BOOL) * mRefCount)) != NULL) {

            if ((pProgList = (SXM_WBMD_PROGRAM *)sxe_malloc(sizeof(SXM_WBMD_PROGRAM) * mRefCount)) != NULL) {

                rc = sxm_wbmd_pg_for_mref_list_extract(mRefList, mRefCount, pProgList, pMrefFoundList);
                
                for (i = 0; i < mRefCount; i++) {

                    cli_printf("--------------------- entry: %d mRef: %d ---------------------", i, mRefList[i]);
                    if(pMrefFoundList[i]) {
                        show_pg_object(&pProgList[i]);
                    } else {
                        cli_printf("Entry not found.");
                    }
                }
            } else {
                cli_printf("Internal error! Unable to allocate memory for pMrefFoundList.");
            }
        } else {
             cli_printf("Internal error! Unable to allocate memory for pProgList.");
        }
    } else {
        cli_printf("Empty mRef list in request.");
    }

    if (pMrefFoundList != NULL) {
        sxe_free(pMrefFoundList);
    }
    if (pProgList != NULL) {
        sxe_free(pProgList);
    }

    CLI_RET_INT(rc); 
}

/************************************************************************
* Name: wbmd_pg_show_notif_list
* 
* Description: 
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the command.
*
************************************************************************/
static Value *wbmd_pg_show_notif_list(CliParserDesc parserDesc, int si) {
    INT32 rc = SXM_E_OK;
    int intmRef, inttype;
    CACHE_TYPE_SPECIFIER type;
    UINT32 mRef;
    SXM_WBMD_MREF_NOTIFICATION mrefNotification;

    ARG_INT(0, wbmd, intmRef);
    ARG_INT(1, wbmd, inttype);
    type = (CACHE_TYPE_SPECIFIER)inttype;
    mRef = (UINT32)intmRef;

    switch(rc) {
    default:
        if (mRef == 0) {
            cli_printf("mRef value of 0 is invalid");
            break;
        }
        if ((type != SXM_TRIGGER_CACHE) && (type != SXM_ARM_CACHE)) {
            cli_printf("Invalid type specified. Valid ranges are (0 = Trigger, 1 = Arm)");
            break;
        }

        rc = sxm_wbmd_pg_notification_extract(mRef, type, &mrefNotification);

        if (rc == SXM_E_OK) {
            if (type == SXM_TRIGGER_CACHE) {
                show_nt_object(&mrefNotification);
            }
            else {
                show_ntla_object(&mrefNotification);
            }
        } else if (rc == SXM_E_NOENT) {
            cli_printf("Notification not available for mRef: %d type: %d", mRef, type);
        } else {
            cli_printf("Unable to extract notification info for mRef: %d type: %d rc: %d", mRef, type, rc);
        }
    }

    CLI_RET_INT(rc); 
}

/************************************************************************
* Name: wbmd_pg_show_notif_list_by_sid
* 
* Description: 
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the command.
*
************************************************************************/
static Value *wbmd_pg_show_notif_list_by_sid(CliParserDesc parserDesc, int si) {
    INT32 rc = SXM_E_OK;
    int intsid, inttype;
    CACHE_TYPE_SPECIFIER type;
    UINT16 sid;
    SXM_WBMD_MREF_NOTIFICATION mrefNotification;

    ARG_INT(0, wbmd, intsid);
    ARG_INT(1, wbmd, inttype);
    type = (CACHE_TYPE_SPECIFIER)inttype;
    sid = (UINT16)intsid;

    if (sid == 0) {
        cli_printf("SID value of 0 is invalid");
    }
    else if ((type != SXM_TRIGGER_CACHE) && (type != SXM_ARM_CACHE)) {
            cli_printf("Invalid type specified. Valid ranges are (0 = Trigger, 1 = Arm)");
    }
    else {
        rc = sxm_wbmd_pg_not_extract_by_sid(sid, type, &mrefNotification);

        if (rc == SXM_E_OK) {
            if (type == SXM_TRIGGER_CACHE) {
                show_nt_object(&mrefNotification);
            }
            else {
                show_ntla_object(&mrefNotification);
            }
        } else if (rc == SXM_E_NOENT) {
            cli_printf("Notification not available for SID: %d type: %d", sid, type);
        } else {
            cli_printf("Unable to extract notification info for SID: %d type: %d rc: %d", sid, type, rc);
        }
    }

    CLI_RET_INT(rc); 
}

/************************************************************************
* Name: wbmd_pg_show_count
* 
* Description: 
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the command.
*
************************************************************************/
static Value *wbmd_pg_show_count(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int sid;
    UINT16 count;

    ARG_INT(0, wbmd, sid);

    rc = sxm_wbmd_pg_count_for_sid_extract((UINT16)sid, &count);

    if (rc == SXM_E_OK) {
        cli_printf("Program entry count: %d for sid: %d", count, sid);
    } else {
        cli_printf("Internal error! Unable to extract count for sid: %d.", sid);
    }

    CLI_RET_INT(rc); 
}


/************************************************************************
* Name: wbmd_pg_show_list_sid
* 
* Description: 
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the command.
*
************************************************************************/
static Value *wbmd_pg_show_list_sid(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int intsid, i;
    UINT16 count, actCount, sid;
    SXM_WBMD_PROGRAM *pProgList = NULL;


    ARG_INT(0, wbmd, intsid);
    if (intsid < 0 || intsid > UINT16MAX) {
        cli_printf("Invalid SID %d", intsid);
        CLI_RET_INT(SXM_E_INVAL);
    }

    sid = (UINT16)intsid;

    rc = sxm_wbmd_pg_count_for_sid_extract(sid, &count);
   
    if ((rc == SXM_E_OK) && (count != 0)) {
                 
        if ((pProgList = (SXM_WBMD_PROGRAM *)sxe_malloc(sizeof(SXM_WBMD_PROGRAM) * count)) != NULL) {
            
            rc = sxm_wbmd_pg_list_for_sid_extract(sid, count, &actCount, pProgList);

            if (rc == SXM_E_OK) {
                if (actCount != 0) {
                   for (i = 0; i < actCount; i++) {
                       show_pg_object(&pProgList[i]);
                   }
                } else {
                    cli_printf("No programs for sid: %d available.", sid);
                }
            } else {
                cli_printf("Problem extracting program list for sid: %d  rc: %d.", sid, rc);
            }

        } else {
            cli_printf("Internal error! Unable to allocate memory for pProgList.");
        }
    } else {

        cli_printf("Programs for sid: %d not available.", sid);
    }

    if (pProgList != NULL) {
        sxe_free(pProgList);
    }

    CLI_RET_INT(rc); 
}

/************************************************************************
* Name: wbmd_ext_pg_extract_list
* 
* Description: 
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the command.
*
************************************************************************/
#if SXM_USE_WBMD_EXT_IP
static Value *wbmd_ext_pg_extract_list(CliParserDesc parserDesc, int si) {
    INT32 rc = SXM_E_OK;
    int eSid_int, playTime_int, newFlag_int; 
    BOOL newFlag; 
    UINT32 playTime;
    UINT16 eSid;
    UINT16 count_i, count;
    UINT16 actCount;
    SXM_EXT_EXTRACT_FILTER extExtractFilter; 
    SXM_WBMD_EXT_PROGRAM *pExtPgList = NULL;

    ARG_INT(0, extNewFlag, newFlag_int);
    ARG_INT(1, extplayTime, playTime_int);
    ARG_INT(2, exteSid, eSid_int);

    /* range check the new flag */
    if((newFlag_int != 0) && (newFlag_int != 1)) {
        cli_printf("Invalid New Flag %d", newFlag_int);
        CLI_RET_INT(SXM_E_INVAL);
    }

    newFlag = (BOOL) newFlag_int;
    eSid = (UINT16) eSid_int; 
    playTime = (UINT32) playTime_int;
    
    /* Is the request to extract only new entries that have not previously 
        been extracted by the application ? */
   if(newFlag == TRUE) {
        /* extract new enties only (not previously extracted) */
        if((playTime == 0) && (eSid == 0)) {
            extExtractFilter = SXM_WBMD_EXT_EXTRACT_FILTER_NEW;
        } else if((playTime > 0) && (eSid == 0)) {
            extExtractFilter = SXM_WBMD_EXT_EXTRACT_FILTER_NEW_PLAYTIME; 
        } else if((playTime == 0) && (eSid > 0)) {
            extExtractFilter = SXM_WBMD_EXT_EXTRACT_FILTER_NEW_ESID;
        } else {
            extExtractFilter = SXM_WBMD_EXT_EXTRACT_FILTER_NEW_ESID_AND_PLAYTIME;
        }
    } else {
       /* extract all entries for the given filter */
       if((playTime == 0) && (eSid == 0)) {
           extExtractFilter = SXM_WBMD_EXT_EXTRACT_FILTER_NONE;
       } else if((playTime > 0) && (eSid == 0)) {
           extExtractFilter = SXM_WBMD_EXT_EXTRACT_FILTER_PLAYTIME; 
       } else if((playTime == 0) && (eSid > 0)) {
           extExtractFilter = SXM_WBMD_EXT_EXTRACT_FILTER_ESID;
       } else {
           extExtractFilter = SXM_WBMD_EXT_EXTRACT_FILTER_ESID_AND_PLAYTIME;
       }
    }
    
    /* range check the eSid */
    if (((extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_ESID) ||
              (extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_ESID_AND_PLAYTIME) || 
              (extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_NEW_ESID) ||
              (extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_NEW_ESID_AND_PLAYTIME)) &&
              ((eSid < SXM_ARCH_NUM_EXT_SAT_SIDS) || (eSid >= SXM_ARCH_NUM_EXT_IP_SIDS))) {
        cli_printf("Invalid eSID %d", eSid);
        CLI_RET_INT(SXM_E_INVAL);
    }

    /* expected number of entries can be determined with this function or set as app requires */
    rc = sxm_wbmd_ext_pg_count_for_list_extract(extExtractFilter, playTime, eSid, &count);

    /* got cut, now lets do the extraction of the extended cut table */
    if (rc == SXM_E_OK) {
        if ((pExtPgList = (SXM_WBMD_EXT_PROGRAM *)sxe_malloc(sizeof(SXM_WBMD_EXT_PROGRAM) * count)) != NULL) {
            rc = sxm_wbmd_ext_pg_list_extract(extExtractFilter, playTime, eSid, count, &actCount, pExtPgList);

            /* successfully extracted extended list */
            if (rc == SXM_E_OK) {
                if (actCount != 0) {
                   for (count_i = 0; count_i < actCount; count_i++) {
                       show_ext_pg_object(&pExtPgList[count_i]);
                   }
                } else {
                    cli_printf("count_i available.");
                }
            } else {
            /* not enough memory allocated, show partial list and indicate problem */
                if (rc == SXM_E_RESOURCE) {
                    if (actCount != 0) {
                       for (count_i = 0; count_i< actCount; count_i++) {
                           show_ext_pg_object(&pExtPgList[count_i]);
                       }
                    }
                    cli_printf("Insufficient size allocated for number of items in list.");
                }
                else if (rc == SXM_E_NOENT) {
                    cli_printf("No entries found for newFlag %d, playTime %d, eSid %d.", 
                        newFlag, playTime, eSid);
                }
                else {
                    cli_printf("Problem extracting program list for newFlag %d, playTime %d, eSid %d,  rc: %d.", 
                        newFlag, playTime, eSid, rc);
                }
            }

        } else {
            cli_printf("Internal error! Unable to allocate memory for list.");
        }
    }
    else {
        cli_printf("Unable to determine size to allocate.");
    }
    if (pExtPgList != NULL) {
        sxe_free(pExtPgList);
    }

    CLI_RET_INT(rc); 

}
#endif

/************************************************************************
* Name: wbmd_seg_show
* 
* Description: 
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the command.
*
************************************************************************/
static Value *wbmd_seg_show(CliParserDesc parserDesc, int si) {
    SXM_WBMD_SEGMENT segData;
    int rc = SXM_E_OK;
    int mRef;

    ARG_INT(0, wbmd, mRef);

    memset(&segData, 0, sizeof(SXM_WBMD_SEGMENT));
    rc = sxm_wbmd_seg_for_mref_extract((UINT32)mRef, &segData);

    if (rc == SXM_E_OK) {
      show_seg_object(&segData);
    }
    else {
        cli_printf("WBMD Segment Extract Error: %d", rc);
    }
    
    CLI_RET_INT(rc);
}

/************************************************************************
* Name: wbmd_seg_show_list_mref
* 
* Description: 
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the command.
*
************************************************************************/
static Value *wbmd_seg_show_list_mref(CliParserDesc parserDesc, int si) {
    #define MAX_MREF_SEG_LIST_SIZE (30) // arbitrary # for illustration purposes.
    int rc = SXM_E_OK;    
    UINT32 mRefCount, i;
    UINT32 mRefList[MAX_MREF_SEG_LIST_SIZE];
    BOOL *pMrefFoundList = NULL;
    SXM_WBMD_SEGMENT *pSegList = NULL;
    
    for (mRefCount = 0; mRefCount < MAX_MREF_SEG_LIST_SIZE; mRefCount++) {
        if ((cli_parser_get_int(parserDesc, si + (int)mRefCount, (int *)&mRefList[mRefCount])) == 0) {
            break;
        }
    }
           
    if (mRefCount != 0) {

        if ((pMrefFoundList = (BOOL *)sxe_malloc(sizeof(BOOL) * mRefCount)) != NULL) {

            if ((pSegList = (SXM_WBMD_SEGMENT *)sxe_malloc(sizeof(SXM_WBMD_SEGMENT) * mRefCount)) != NULL) {

                rc = sxm_wbmd_seg_for_mref_list_extract(mRefList, mRefCount, pSegList, pMrefFoundList);
                
                for (i = 0; i < mRefCount; i++) {

                    cli_printf("--------------------- entry: %d mRef: %d ---------------------", i, mRefList[i]);
                    if(pMrefFoundList[i]) {
                        show_seg_object(&pSegList[i]);
                    } else {
                        cli_printf("Entry not found.");
                    }
                }
            } else {
                cli_printf("Internal error! Unable to allocate memory for pMrefFoundList.");
            }
        } else {
             cli_printf("Internal error! Unable to allocate memory for pSegList.");
        }
    } else {
        cli_printf("Empty mRef list in request.");
    }

    if (pMrefFoundList != NULL) {
        sxe_free(pMrefFoundList);
    }
    if (pSegList != NULL) {
        sxe_free(pSegList);
    }

    CLI_RET_INT(rc); 
}

/************************************************************************
* Name: wbmd_seg_show_notif_list
* 
* Description: 
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the command.
*
************************************************************************/
static Value *wbmd_seg_show_notif_list(CliParserDesc parserDesc, int si) {
    INT32 rc = SXM_E_OK;
    int intmRef, inttype;
    CACHE_TYPE_SPECIFIER type;
    UINT32 mRef;
    SXM_WBMD_MREF_NOTIFICATION mrefNotification;

    ARG_INT(0, wbmd, intmRef);
    ARG_INT(1, wbmd, inttype);
    type = (CACHE_TYPE_SPECIFIER)inttype;
    mRef = (UINT32)intmRef;

    if (mRef == 0) {
        cli_printf("mRef value of 0 is invalid");
    }
    else if ((type != SXM_TRIGGER_CACHE) && (type != SXM_ARM_CACHE)) {
        cli_printf("Invalid type specified. Valid ranges are (0 = Trigger, 1 = Arm)");
    }
    else {
        rc = sxm_wbmd_seg_notification_extract(mRef, type, &mrefNotification);

        if (rc == SXM_E_OK) {
            if (type == SXM_TRIGGER_CACHE) {
                show_nt_object(&mrefNotification);
            }
            else {
                show_ntla_object(&mrefNotification);
            }
        } else if (rc == SXM_E_NOENT) {
            cli_printf("Notification not available for mRef: %d type: %d", mRef, type);
        } else {
            cli_printf("Unable to extract notification info for mRef: %d type: %d rc: %d", mRef, type, rc);
        }
    }

    CLI_RET_INT(rc); 
}


/************************************************************************
* Name: wbmd_seg_show_notif_list_by_sid
* 
* Description: 
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the command.
*
************************************************************************/
static Value *wbmd_seg_show_notif_list_by_sid(CliParserDesc parserDesc, int si) {
    INT32 rc = SXM_E_OK;
    int intsid, inttype;
    CACHE_TYPE_SPECIFIER type;
    UINT16 sid;
    SXM_WBMD_MREF_NOTIFICATION mrefNotification;

    ARG_INT(0, wbmd, intsid);
    ARG_INT(1, wbmd, inttype);
    type = (CACHE_TYPE_SPECIFIER)inttype;
    sid = (UINT16)intsid;

    if (sid == 0) {
        cli_printf("sid value of 0 is invalid");
    }
    else if ((type != SXM_TRIGGER_CACHE) && (type != SXM_ARM_CACHE)) {
        cli_printf("Invalid type specified. Valid ranges are (0 = Trigger, 1 = Arm)");
    }
    else {
        rc = sxm_wbmd_seg_not_extract_by_sid(sid, type, &mrefNotification);

        if (rc == SXM_E_OK) {
            if (type == SXM_TRIGGER_CACHE) {
                show_nt_object(&mrefNotification);
            }
            else {
                show_ntla_object(&mrefNotification);
            }
        } else if (rc == SXM_E_NOENT) {
            cli_printf("Notification not available for sid: %d type: %d", sid, type);
        } else {
            cli_printf("Unable to extract notification info for sid: %d type: %d rc: %d", sid, type, rc);
        }
    }

    CLI_RET_INT(rc); 
}

/************************************************************************
* Name: wbmd_seg_show_count
* 
* Description: 
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the command.
*
************************************************************************/
static Value *wbmd_seg_show_count(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int sid;
    UINT16 count;

    ARG_INT(0, wbmd, sid);

    rc = sxm_wbmd_seg_count_for_sid_extract((UINT16)sid, &count);

    if (rc == SXM_E_OK) {
        cli_printf("Segment entry count: %d for sid: %d", count, sid);
    } else {
        cli_printf("Internal error! Unable to extract count for sid: %d.", sid);
    }

    CLI_RET_INT(rc); 
}


/************************************************************************
* Name: wbmd_seg_show_list_sid
* 
* Description: 
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the command.
*
************************************************************************/
static Value *wbmd_seg_show_list_sid(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int intsid, i;
    UINT16 count, actCount, sid;
    SXM_WBMD_SEGMENT *pSegList = NULL;


    ARG_INT(0, wbmd, intsid);
    if (intsid < 0 || intsid > UINT16MAX) {
        cli_printf("Invalid SID %d", intsid);
        CLI_RET_INT(SXM_E_INVAL);
    }

    sid = (UINT16)intsid;

    rc = sxm_wbmd_seg_count_for_sid_extract(sid, &count);
   
    if ((rc == SXM_E_OK) && (count != 0)) {
                 
        if ((pSegList = (SXM_WBMD_SEGMENT *)sxe_malloc(sizeof(SXM_WBMD_SEGMENT) * count)) != NULL) {
            
            rc = sxm_wbmd_seg_list_for_sid_extract(sid, count, &actCount, pSegList);

            if (rc == SXM_E_OK) {
                if (actCount != 0) {
                   for (i = 0; i < actCount; i++) {
                       show_seg_object(&pSegList[i]);
                   }
                } else {
                    cli_printf("No segments for sid: %d available.", sid);
                }
            } else {
                cli_printf("Problem extracting segment list for sid: %d  rc: %d.", sid, rc);
            }

        } else {
            cli_printf("Internal error! Unable to allocate memory for pSegList.");
        }
    } else {

        cli_printf("Segments for sid: %d not available.", sid);
    }

    if (pSegList != NULL) {
        sxe_free(pSegList);
    }

    CLI_RET_INT(rc); 
}

/************************************************************************
* Name: wbmd_ver_show
* 
* Description: Show uplink reported current versions of the WBMD tables
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the command.
*
************************************************************************/
static Value *wbmd_ver_show(CliParserDesc parserDesc, int si) {
    int rc;
    SXM_WBMD_VER ver;
    UNUSED_VAR(si);

    if ((rc = sxm_wbmd_ver_extract(&ver)) == SXM_E_OK) {
        show_ver_table(&ver);
    }
    else {
         cli_sdk_error("wbmd_ver_show", rc);
    }

    CLI_RET_INT(rc);

}

/************************************************************************
* Name: wbmd_ext_ver_show
* 
* Description: Show uplink reported current extended versions of the WBMD tables
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the command.
*
************************************************************************/
#if SXM_USE_WBMD_EXT_IP
static Value *wbmd_ext_ver_show(CliParserDesc parserDesc, int si) {
    int rc;
    SXM_WBMD_EXT_VER extver;
    UNUSED_VAR(si);

    if ((rc = sxm_wbmd_ext_ver_extract(&extver)) == SXM_E_OK) {
        show_ext_ver_table(&extver);
    }
    else {
         cli_sdk_error("wbmd_ver_show", rc);
    }

    CLI_RET_INT(rc);

}
#endif


/************************************************************************
* Name: wbmd_showevt
* 
* Description: This function displays event object for specific event.
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *wbmd_showevt(CliParserDesc parserDesc, int si) {
    int rc;  
    int intEvtNum;
    UINT16 evtNum;
 
    if (cli_parser_get_int(parserDesc, si, &intEvtNum) != 0) {
        if (0 <= intEvtNum && intEvtNum <= UINT16MAX) {
            evtNum = (UINT16)intEvtNum;
            if ((rc = sxm_wbmd_evt_extract(evtNum, &evtObject)) == SXM_E_OK) {
                show_evt_object(&evtObject);
            } else {
                cli_sdk_error("sxm_wbmd_evt_extract", rc);
            } 
        } else {
            rc = SXM_E_INVAL;
            cli_sdk_error("Invalid event number ", SXM_E_INVAL);
        }
    } else {
        rc = SXM_E_ERROR;
        cli_sdk_error("wbmd_showevt error calling cli_parser_get_int ", SXM_E_ERROR);
    }

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: wbmd_showevtall
* 
* Description: This function displays event objects for all events.
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *wbmd_showevtall(CliParserDesc parserDesc, int si) {
    int rc;
    UNUSED_VAR(si);
    
    if ((rc = sxm_wbmd_evt_all_extract(&evtAllObject)) == SXM_E_OK) {
            show_evt_all_object(&evtAllObject);
    }
    else {
         cli_sdk_error("sxm_wbmd_evt_all_extract", rc);
    }

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: wbmd_showsid_command
*
* Description : This function returns SID for given channel number
*
* Parameters  :
*           1 : channel id - int
*
************************************************************************/
static Value *wbmd_showsid_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int chId = 0;
    UINT16 sid = 0;

    if (cli_parser_get_int(parserDesc, si, &chId) != 0) {
        rc = sxm_wbmd_ch_entry_extract_sid_value((UINT16)chId, &sid);
        if (rc == SXM_E_OK) {
            cli_printf("Channel %d = SID %d", chId, sid);
        }
        else {
            cli_sdk_error("sxm_wbmd_ch_entry_extract_sid_value", rc);
        }
    }
    else {
        cli_parser_error("Missing channel ID");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: wbmd_debug_command
* 
* Description : This function sets the debug level for the Wbmd service.
*
* Parameters  :
*           1 : si - int
* 
************************************************************************/
static Value *wbmd_debug_command(CliParserDesc parserDesc, int si) {
    int rc = 0;

    cli_parser_get_debug_level(parserDesc, si, &rc);

    rc = sxm_wbmd_set_debug(rc);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_wbmd_set_debug", rc);

    CLI_RET_INT(rc);
}

static Prefix commands[] = {
    {"help", help_command, "print this text"},
    // service
    {"status", wbmd_status_command, "show the status of the wide band metadata service"},
    {"debug", wbmd_debug_command, "[debug]. change the debug level on the wbmd module"},
    // channel
    {"showch", wbmd_showch, "display channel table info for specific channel [ChnNum]"},
    {"showchbysid", wbmd_showchbysid, "display channel table info for specific sid [sidNum]"},
    {"showchlist", wbmd_showchchlist, "display channel table info for channel list $vec"},
    {"showchsidlist", wbmd_showchsidlist, "display channel table info for sid list $vec"},
    {"showchall", wbmd_showchall, "display channel table info for all channels"},
#if SXM_USE_WBMD_EXT_IP
    { "showextchall", wbmd_showextchall, "display extended channel table info for all channels" },
#endif
    {"showchhdr", wbmd_showchhdr, "display channel table header"},
    {"showchsortsidl", wbmd_sortsidlist, "display channel lineup sorted by sid (input list) - [catid] [overrides] [count] $vec"},
    {"showchsortsidm", wbmd_sortsidmap, "display channel lineup sorted by sid (input map)- [catid] [overrides] $vec"},
    {"showchsortchl", wbmd_sortchlist, "display channel lineup sorted by channel (input list) - [catid] [overrides] [count] $vec"},
    {"showchsortchm", wbmd_sortchmap, "display channel lineup sorted by channel (input map)- [catid] [overrides] $vec"},
    {"showchsortsidattrl", wbmd_sortsidattrlist, "display channel attribute sorted by sid (input list) - [catid] [overrides] [count] $vec"},
    {"showchsortsidattrm", wbmd_sortsidattrmap, "display channel attribute sorted by sid (input map)- [catid] [overrides] $vec"},
    {"showchsortchattrl", wbmd_sortchattrlist, "display channel attribute sorted by channel (input list) - [catid] [overrides] [count] $vec"},
    {"showchsortchattrm", wbmd_sortchattrmap, "display channel attribute sorted by channel (input map)- [catid] [overrides] $vec"},
    {"showchver", wbmd_showchver, "display channel table version"},

    // category
    {"showsupercat", wbmd_showsupercat, "display super category object for specific super category"},
    {"showsupercatall", wbmd_showsupercatall, "display super category object for all super category"},
    {"showcat", wbmd_showcat, "display category object for specific category"},
    {"showcatall", wbmd_showcatall, "display category object for all category"},
    {"showsupercatid", wbmd_showsupercatId, "display super category ID for a given category [catId]"},
    {"showcatver", wbmd_showcatver, "display category tables version"},
    // cut
    {"extractcut", wbmd_cut_extract_command, "extract function for the wide band metadata service cut table"},
    {"extractcutnot", wbmd_cut_notification_extract_command, "[mRef][Type(0 = Trigger, 1 = Arm)] Show notification info for specific mref and type"},
    {"extractcutnotsid", wbmd_cut_notification_extract_by_sid_command, "[sid][Type(0 = Trigger, 1 = Arm)] Show notification info for specific SID and type"},
    {"extractcutlist", wbmd_cut_show_list_sid, "[sid]Show cut list for specific sid"},
#if SXM_USE_WBMD_EXT_IP
    // extended cut
    {"extractextcutlist", wbmd_ext_cut_extract_list, "[New (0 = all entry, 1 = only new entry)] [Playtime] [eSid] Extract extended cut entries"},
#endif
    // program 
    {"showpg", wbmd_pg_show, "[mRef] Show program for specific mref"},
    {"showpglistmref", wbmd_pg_show_list_mref, "[mRefList] Show program list for specific mref list"},
    {"showpgnotiflist", wbmd_pg_show_notif_list, "[mRef][Type(0 = Trigger, 1 = Arm)] Show notification info for specific mref and type"},
    {"showpgnotiflistbysid", wbmd_pg_show_notif_list_by_sid, "[sid][Type(0 = Trigger, 1 = Arm)] Show notification info for specific SID and type"},
    {"showpgcount", wbmd_pg_show_count, "[sid] Show count of program entries for specific sid"},
    {"showpglistsid", wbmd_pg_show_list_sid, "[sid]Show program list for specific sid"},
#if SXM_USE_WBMD_EXT_IP
    // extended program
    {"extractextpglist", wbmd_ext_pg_extract_list, "[New (0 = all entry, 1 = only new entry)] [Playtime] [eSid] Extract extended program entries"},
#endif
    // segment 
    {"showseg", wbmd_seg_show, "[mRef] Show segment for specific mref"},
    {"showseglistmref", wbmd_seg_show_list_mref, "[mRefList] Show segment list for specific mref list"},
    {"showsegnotiflist", wbmd_seg_show_notif_list, "[mRef][Type(0 = Trigger, 1 = Arm)] Show notification info for specific mref and type"},
    {"showsegnotiflistbysid", wbmd_seg_show_notif_list_by_sid, "[sid][Type(0 = Trigger, 1 = Arm)] Show notification info for specific SID and type"},
    {"showsegcount", wbmd_seg_show_count, "[sid] Show count of segment entries for specific sid"},
    {"showseglistsid", wbmd_seg_show_list_sid, "[sid]Show segment list for specific sid"},

    //version 
    {"showver", wbmd_ver_show, "Show uplink reported current versions of the WBMD tables"},
#if SXM_USE_WBMD_EXT_IP
    {"showextver", wbmd_ext_ver_show, "Show uplink reported current extended versions of the WBMD tables"},
#endif
    //event
    {"showevt", wbmd_showevt, "display event object for specific event"},
    {"showevtall", wbmd_showevtall, "display event object for all event"},
    // common    
    {"showsid", wbmd_showsid_command, "[channel ID] display SID for given channel ID" },

#if SXM_USE_WBMD_EXT_IP
    // extended cut
    {"extcachetime", wbmd_ext_cachetime_command, "[Cache Duration Time]"},
#endif

    // test
#ifdef _DEBUG_SXM
    {"test_cut", wbmd_cut_test_command, "test function for the wide band metadata service"},
    {"showcut", wbmd_showcut, "display cut table for a given SID"},
#endif
    {NULL, NULL, NULL}
};

static Value *help_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}


Value *cli_wbmd_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "wbmd", si, commands);
}

#endif
