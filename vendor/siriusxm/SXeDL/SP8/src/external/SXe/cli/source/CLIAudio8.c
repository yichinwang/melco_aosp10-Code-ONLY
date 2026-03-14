/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*****************************************************************************//**
 * \file CLIAudio8.c
 * \author Victor Abreu
 * \date 04/7/2017
 *
 * Implementation of the SiriusXM SDK GEN8 CLI audio API.
 ********************************************************************************/

#include <sxm_build.h>

#if (SXM_USE_GEN8)

#include "CLIImageInternal.h"
#include <sxm_sdk_cli.h>
#include <sxm_audio8.h>
#include "sxm_audio8_mode_tracker_defs.h"
#include "sxm_hap8.h"
#include "sxm_ir8_defs.h"
#include "sxm_tm8_defs.h"
#include "sxm_gz8_defs.h"
#if SXM_USE_BCATIMAGE
#include "sxm_bcatimage.h"
#endif
#include "sxm_sf8_defs.h"
#include "sxm_cs8_defs.h"
#include "sxm_seek8_defs.h"
#include <cuds8/sxm_cuds8_internal.h>

 // userd for testing only should be false in production 
#define DOING_USER_CAT_TESTING      (0)

typedef void(**CBLS)(int, int);

int gTunedSID = -1;

#define CASE_CONST_STR(constant) case constant: return #constant

/* =============== Legacy Audio Retrofit ===================> */
static BOOL channel_lineup_completion_status = FALSE;
static SXMAudioChannelList channel_list;
static SXMAudioChannelIdList channel_id_list;
static SXMAudioChannelIdNameList channel_id_name_list;
static SXMAudioCategoryList category_list;
static SXMAudioCategoryObject category_object;

static SXMAudioRadioAllObject radio_all;
static SXMAudioContentObject content;

static SXMBcatImage im_bcatbackground;
static ccLogoImage im_cclogo;
#if SXM_USE_PIX 
static SXMPixImage im_pix;
#endif

static int lastpad = -1;
static uint series = 0, program = 0;

static uint cats[8]; // 0 .. 255
static uint sids[12]; // 0 .. 383

// game zone
#define MAX_GZ_LEAGUE_LIST_SIZE     (20)
#define MAX_GZ_GAME_LIST_SIZE       (20)
#define MAX_SF_LEAGUE_LIST_SIZE     (20)
#define MAX_SF_GAME_LIST_SIZE       (20)

// instant replay
static uint irplayinfodispon = 0;
static uint ircallbackdispon = 0;
static uint irlistentrycount = 0;

static SF_LEAGUE_INFO_STRUCT sfLeagueInfoList[MAX_SF_LEAGUE_LIST_SIZE];
static SF_GAME_INFO_STRUCT sfGameInfoList[MAX_SF_GAME_LIST_SIZE];


/* game zone */
static uint gzlistdispon = 0;
static uint gzcallbackdispon = 0;
static LEAGUE_INFO_STRUCT leagueInfoList[MAX_GZ_LEAGUE_LIST_SIZE];
static GAME_INFO_STRUCT gameInfoList[MAX_GZ_GAME_LIST_SIZE];


// sports flash
static uint sfcallbackdispon = 0;
static uint sfnplayinfodispon = 0;
SXMFlashStatus statusInfo[100];

////////////////////////////////////////////////////////////////
// wbmd


//SXMBcatImage bCatImage;
#define dirPathCat "c:\\temp\\bcatimages\\"
#define dirPathChan "c:\\temp\\channels\\"
#define dirPathContent "c:\\temp\\content\\"

#define ALLOC_OBJECT(_o) (_o *)sxe_calloc(1,sizeof(_o));
#define FREE_OBJECT(_o) if(_o) {sxe_free(_o);}

/* CLI can be started a number of different ways allowing testing for
various customer setups.
UNKNOWN  -      Not a known setup
WBMD_INTERNAL   Use WBMD Data with internal SXe callback
RETROFIT        Use WBMD data internally and present in Legacy Gen 7 Data format
WBMD_MANUAL     Application handles all callbacks and extracts data */
typedef enum {
    UNKNOWN,
    WBMD_INTERNAL,
    RETROFIT,
    WBMD_MANUAL
} CUR_AUDIO_START_MODE;
CUR_AUDIO_START_MODE curAudioStartMode = UNKNOWN;


////////////////////////////////////////////////////////////////

// signal strength
static uint signalstrengthdispon = 0;
static uint diagsignalstrenghdispon = 0;
// debug 
static uint sxidebugon = 0;

static const char * audio_ir_callback_detail_to_string(uint detail);
static const char * audio_tm_callback_detail_to_string(uint detail);
static const char * audio_sf_callback_detail_to_string(uint detail);
static const char * audio_cs_callback_detail_to_string(uint detail);

static const char * audio_atu_detail_to_string(uint detail);
static const char * audio_seek_detail_to_string(uint detail);

static const char * audio_ir_req_status_to_string(IR_REQ_STATUS status);
static const char * audio_tm_req_status_to_string(TM_REQ_STATUS status);
static const char * audio_sf_req_status_to_string(SF_REQ_STATUS status);
static const char * audio_cs_req_status_to_string(CS_REQ_STATUS status);
static const char * audio_atu_req_status_to_string(ATU_REQ_STATUS status);

static const char * audio_rc_to_string(int rc);

/* GZ display */
static void audio_display_gz_list(void);
static void audio_display_gz_league(INT32 i);

// Host Audio Playback
static HAP_AUDIO_DATA *hapAudioData = NULL;
static uint hapNumAudioFiles = 0;
static BOOL hapProgressReportingEnabled = FALSE;

static void handle_hap_callback(int param);


static const char * audio_indication_code_to_string(uint code);

static const char * cur_audio_mode_to_string(uint curAudioMode);

extern void cli_wbmd_request_callback(uint type, uint param);
extern void cli_cclogo_request_complete(uint type, uint param, ushort id, byte version, ptr usercx);
extern void cli_bcatimage_request_complete(uint type, uint param, byte catId, ptr usercx);
#if SXM_USE_HQ_SPORTSLOGO
extern void cli_sportslogo_request_complete(uint type, uint param, uint logoId, byte logoVer, ptr usercx);
#else
extern void cli_sportslogo_request_complete(uint type, uint param, byte logoId, byte logoVer, ptr usercx);
#endif
extern void pix_request_complete(ushort sid, uint pid);
static void audio_display_sf_list(void);

#define CASE_CONST_STR(constant) case constant: return #constant

/* =============== End Legacy Audio Retrofit ===================> */

/*******************************************************************************//**
 *
 * \brief This function provides a means of processing Legacy Retrofit navigation related
 * callbacks. It is used when operating in RETROFIT mode. In this mode channel
 * and category table changes will be passed to the application when available.
 *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void hla_nav_retrofit(int type, int param) {
    SXMAudioChannelObject c;
    int rc;
    uint sids_previous_i;

    memset(&c, 0, sizeof(c));

    /**********************/
    /* CATEGORY           */
    /**********************/
    if (type == SXM_AUDIO_CALLBACK_CATEGORY) {
        CLI_BITS(cats, param);
        /* get the new category information */
        if ((rc = sxm_audio_extract_category((byte)param, &category_object)) == SXM_E_OK) {
            /* display the new category */
            cli_printf("Catid: %3d ChnNum: %3d, Names: '%s'/'%s'/'%s'",
                       category_object.cat.id, category_object.count,
                       category_object.cat.cats, category_object.cat.catm,
                       category_object.cat.catl);
        } else {
            cli_sdk_error("Category callback failure", rc);
        }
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
        if (rc == SXM_E_OK) {
            /* Is the channel unsubscribed ? */
            if (c.channel.attr & SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED) {
                /* channel is unsubscribed */
                /* channel is removed from the channel lineup */
                CLI_BITC(sids, param);

                if ((channel_lineup_completion_status == TRUE) && sids_previous_i) {
                    cli_printf("   Channel Unsubscribed (sid) %d", param);
                }
            }

            /* Is the channel unavailable ? */
            else if (c.channel.attr & SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE) {
                /* channel is unavailable */
                /* channel is removed from the channel lineup */
                CLI_BITC(sids, param);

                if ((channel_lineup_completion_status == TRUE) && sids_previous_i) {
                    cli_printf("   Channel Unavailable (sid) %d", param);
                }
            } else {
                /* channel is valid */
                CLI_BITS(sids, param);

                /* Is the channel lineup list completed for first time ?
                Is it new channel ? */
                if ((channel_lineup_completion_status == TRUE) && !sids_previous_i) {
                    /* a new channel was received */
                    cli_printf("   Channel Added (sid) %d", param);
                }
            }
        } else if (rc == SXM_E_NOENT) {
            /* channel is removed from the channel lineup */
            CLI_BITC(sids, param);

            /* report updates to the channel lineup */
            if (channel_lineup_completion_status == TRUE) {
                cli_printf("   Channel Removed, No Data (sid) %d", param);
            }
        } else {
            /* error in channel extraction */
            cli_sdk_error("   Error in extract channel", rc);
        }
    }
}

/*******************************************************************************//**
 *
 * \brief This function provides a means of processing navigation related
 * callbacks. It is used when operating in MANUAL mode. In this mode channel
 * and category table changes will be passed to the application when available.
 *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void hla_nav_manual(int type, int param) {
    /* TODO: add code as needed */
    UNUSED_VAR(type);
    UNUSED_VAR(param);
}

/*******************************************************************************//**
 *
 * \brief This function provides a means of processing navigation related
 * callbacks. It is used when operating in INTERNAL mode. In this mode channel
 * and category table changes will be passed to the application when available.
 *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void hla_nav_internal(int type, int param) {
    /* TODO: add code as needed */
    UNUSED_VAR(type);
    UNUSED_VAR(param);
}

/*******************************************************************************//**
 *
 * \brief This function provides a means of processing Legacy Retrofit lineup related callbacks.
 * It is used when operating in RETROFIT mode. In this mode channel lineup changes will
 * be passed to the application when available.
 *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void hla_lineup_retrofit(int type, int param) {
    SXMAudioChannelObject c;
    ccLogoImage cclogoImage;
    SXMBcatImage bcatImage;
    int rc;

    /* initialize image pointers */
    c.logo = &cclogoImage;
    c.background = &bcatImage;

    switch (type) {
        case SXM_AUDIO_CALLBACK_CHANNEL_LINEUP_UPDATE_WBMD:
            cli_printf("... Channel List Updated (wbmd)");
            break;
        case SXM_AUDIO_CALLBACK_CHANNEL_LINEUP_PARTIAL_UPDATE_WBMD:
            cli_printf("... Channel List Partially Updated (wbmd)");
            break;
        case SXM_AUDIO_CALLBACK_CHANNEL_ADDED:
            /* a new channel was received */
            cli_printf("   Channel Added (sid) %d [lineup]", param);
            break;
        case SXM_AUDIO_CALLBACK_CHANNEL_MODIFY:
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
                else if (c.channel.attr & SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE) {
                    /* channel is unavailable */
                    if (channel_lineup_completion_status == TRUE) {
                        cli_printf("   Channel Unavailable (sid) %d [lineup]", param);
                    }
                }
            } else if (rc == SXM_E_NOENT) {
                /* Apparently the channel has been removed, thus, another callback
                * will be received with SXM_AUDIO_CALLBACK_CHANNEL_REMOVED
                * for it shortly
                */
                cli_printf("... Channel (sid) %d has been removed at this moment [lineup]", param);
            } else {
                cli_printf("... Cannot get data for sid %d, rc=%d [lineup]", param, rc);
            }
            break;

        case SXM_AUDIO_CALLBACK_CHANNEL_REMOVED:
            /* an existing channel was removed */
            cli_printf("   Channel Removed (sid) %d [lineup]", param);
            break;

        case SXM_AUDIO_CALLBACK_CHANNEL_LINEUP:
            /* CHECK FOR CHANNEL LINEUP COMPLETION */
            cli_printf("... Channel List Completed [lineup]");
            channel_lineup_completion_status = TRUE;
            break;

        default:
            cli_printf("... Unknown callback type (%d) [lineup]", type);
            break;
    }
}

/*******************************************************************************//**
 *
 * \brief This function provides a means of processing lineup related callbacks.
 * It is used when operating in MANUAL mode. In this mode channel lineup changes will
 * be passed to the application when available.
 *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void hla_lineup_manual(int type, int param) {
    /* TODO: add code as needed */
    UNUSED_VAR(type);
    UNUSED_VAR(param);
}

/*******************************************************************************//**
 *
 * \brief This function provides a means of processing lineup related callbacks.
 * It is used when operating in INTERNAL mode. In this mode channel lineup changes will
 * be passed to the application when available.
 *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void hla_lineup_internal(int type, int param) {
    /* TODO: add code as needed */
    UNUSED_VAR(type);
    UNUSED_VAR(param);
}

/*******************************************************************************//**
 *
 * \brief This function provides a means of processing Legacy Retrofit content related callbacks.
 * It is used when operating in RETROFIT mode. In this mode the content will
 * be formatted to Legacy formats then passed to the application when available.
 *
 * \param[in] param         SID
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 * \retval SXM_E_INVAL  invalid parameter provided
 *
 ********************************************************************************/
static int hla_content_retrofit(int param) {
    int rc;
    uint try_value;

    rc = sxm_audio_extract_content((ushort)param, &content);
    if (rc == SXM_E_OK) {
        try_value = content.updated & content.valid;

        /* Start by showing the channel on the display */

        if (try_value & SXM_AUDIO_CONTENT_CHANNEL)
            show_channel(param, &content.channel.channel);

        /* show Pad data as needed */
        if (try_value & SXM_AUDIO_CONTENT_PAD) {
            show_pad((ushort)param, &content.pad);
        }
        if (try_value & SXM_AUDIO_CONTENT_LAPAD) {
            show_lapad((ushort)param, &content.lapad);
            /* if the offset time to PAD data is known then display with rest of LAPAD data */
            if (content.lapad.offset != SXM_AUDIO_LAPAD_OFFSET_UNKNOWN) {
                cli_printf("         Offset: %d seconds", content.lapad.offset);
            }
        }
    }
    return rc;
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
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

            rc = sxm_audio_extract_category_wbmd((byte)catwbmd, pCategoryObjectWbmd, filter);

            /* display wbmd the category and save background cat image to file */
            if (rc == SXM_E_OK) {

                show_cat_object(&pCategoryObjectWbmd->catInfo);

                sxm_sprintf(fName, "%scat%02d.jpg", dirPathCat, catwbmd);

                cli_image_show(&pCategoryObjectWbmd->pBcatImage->img);
                rc = cli_image_write(fName, &pCategoryObjectWbmd->pBcatImage->img);
                if (rc != SXM_E_OK) {
                    cli_printf("Unable to create file %s, rc=%d\n", fName, rc);
                } else {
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

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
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

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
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

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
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


/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static Value *audio_channel_list_command_wbmd(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;
    SXMAudioChannelListWbmd *pChannelListObjectWbmd;
    int catwbmd, filter;
    uint i;
    BOOL notAvail, notSub, mature, locked, skipped;

    ARG_INT(0, channel_list_object_num, catwbmd);
    ARG_INT(1, channel_list_object_num, filter);

    /* allocate object memory */
    pChannelListObjectWbmd = ALLOC_OBJECT(SXMAudioChannelListWbmd);
    if (pChannelListObjectWbmd) {

        if ((rc = sxm_audio_extract_channel_list_wbmd((byte)catwbmd, pChannelListObjectWbmd, (BOOL)filter)) == SXM_E_OK) {
            show_ch_table_all(&pChannelListObjectWbmd->channelInfo);
            cli_printf("------------------------------------------------------");
            cli_printf("Channel Attributes per sid:");
            cli_printf("%-6s%-6s%-6s%-6s%-6s%-6s%-6s", "sid", "ATTR", "NAVL", "NSUB", "MTR", "LOCK", "SKIP");
            for (i = 0; i < (sizeof(pChannelListObjectWbmd->attribInfo) / sizeof(pChannelListObjectWbmd->attribInfo[0])); i++) {

                if (pChannelListObjectWbmd->attribInfo[i].bAttribValid) {

                    if (pChannelListObjectWbmd->attribInfo[i].attrib & SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE) notAvail = 1; else notAvail = 0;
                    if (pChannelListObjectWbmd->attribInfo[i].attrib & SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED)notSub = 1;  else notSub = 0;
                    if (pChannelListObjectWbmd->attribInfo[i].attrib & SXI_CHAN_ATTRIBUTE_MATURE)        mature = 1;  else mature = 0;
                    if (pChannelListObjectWbmd->attribInfo[i].attrib & SXI_CHAN_ATTRIBUTE_LOCKED)        locked = 1;  else locked = 0;
                    if (pChannelListObjectWbmd->attribInfo[i].attrib & SXI_CHAN_ATTRIBUTE_SKIPPED)       skipped = 1; else skipped = 0;

                    cli_printf("%-6u%-6x%-6d%-6d%-6d%-6d%-6d", i,
                               pChannelListObjectWbmd->attribInfo[i].attrib,
                               notAvail, notSub, mature, locked, skipped);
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


/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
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
        pChannelObjectWbmd->pCatLogo = ALLOC_OBJECT(ccLogoImage);
        pChannelObjectWbmd->pScatLogo = ALLOC_OBJECT(ccLogoImage);
#endif
        if (pChannelObjectWbmd->pChanLogo && pChannelObjectWbmd->pCatLogo && pChannelObjectWbmd->pScatLogo) {
            if ((rc = sxm_audio_extract_channel_wbmd((ushort)sid, pChannelObjectWbmd, (BOOL)filter, (UINT8)bckgnd)) == SXM_E_OK) {
                cli_printf("------------------------------------------------------");
                if (pChannelObjectWbmd->attribInfo.bAttribValid) {
                    show_attributes(pChannelObjectWbmd->attribInfo.attrib);
                } else {
                    cli_printf("     Channel Attributes:  %s", "UNKNOWN");
                }
                cli_printf("------------------------------------------------------");

                show_ch_table_header(&pChannelObjectWbmd->chHeader);
                show_ch_table_entry(&pChannelObjectWbmd->chEntry);
#if (SXM_USE_CCLOGO)
                if (pChannelObjectWbmd->bChanLogoValid) {
                    sxm_sprintf(fName, "%ssid%02dChan.jpg", dirPathChan, sid);
                    cli_image_show(&pChannelObjectWbmd->pChanLogo->img);
                    cli_image_write(fName, &pChannelObjectWbmd->pChanLogo->img);
                }
                if (pChannelObjectWbmd->bCatLogoValid) {
                    sxm_sprintf(fName, "%ssid%02dCat.jpg", dirPathChan, sid);
                    cli_image_show(&pChannelObjectWbmd->pCatLogo->img);
                    cli_image_write(fName, &pChannelObjectWbmd->pCatLogo->img);
                }
                if (pChannelObjectWbmd->bScatLogoValid) {
                    sxm_sprintf(fName, "%ssid%02dScat.jpg", dirPathChan, sid);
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


/*******************************************************************************//**
 *
 * \brief This function provides a means of processing WBMD content related callbacks.
 * It is used when operating in WBMD_INTERNAL mode. In this mode the content will
 * be passed to the application when available.
 *
 * \param[in] param         SID
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 * \retval SXM_E_NOENT  No entries
 * \retval SXM_E_INVAL  Invalid SID value passed in param[in] sid
 *
 ********************************************************************************/
static int hla_content_wbmd_internal(int param) {
    int rc;
    SXMAudioContentObjectWbmd content_wbmd;
    SXM_WBMD_CUT cut, cutLA;
    SXM_WBMD_PROGRAM pgm;
    SXM_WBMD_SEGMENT seg;
    ccLogoImage chLogo;
    ccLogoImage catLogo;
    ccLogoImage sCatLogo;
    SXMBcatImage bckgnd;
#if SXM_USE_PIX 
    SXMPixImage pix;
#endif

    UNUSED_VAR(param);

    /* initialize return object including pointers to desired elements of the object */
    memset(&content_wbmd, 0, sizeof(SXMAudioContentObjectWbmd));

    content_wbmd.pCut = &cut;
    content_wbmd.pCutLA = &cutLA;
    content_wbmd.pProg = &pgm;
    content_wbmd.pSeg = &seg;
    content_wbmd.ch.pChanLogo = &chLogo;
    content_wbmd.ch.pCatLogo = &catLogo;
    content_wbmd.ch.pScatLogo = &sCatLogo;
    content_wbmd.ch.background = &bckgnd;
#if SXM_USE_PIX 
    content_wbmd.pPix = &pix;
#endif

    /* get content, assume Subscribed Filter on and background is Light*/
    rc = sxm_audio_extract_now_playing_content_wbmd(&content_wbmd, SXM_CCLOGO_BCKGND_LIGHT);
    if (rc == SXM_E_OK) {
        if (content_wbmd.updated & SXM_AUDIO_CONTENT_CHANNEL) {
            show_ch_table_entry(&content_wbmd.ch.chEntry);
            /* add channel logo images */
            if (content_wbmd.ch.bChanLogoValid == TRUE) {
                cli_printf("Channel Logo found");
            }
            if (content_wbmd.ch.bCatLogoValid == TRUE) {
                cli_printf("Category Logo found");
            }
            if (content_wbmd.ch.bScatLogoValid == TRUE) {
                cli_printf("SuperCat Logo found");
            }
            if (content_wbmd.ch.bBckgndValid == TRUE) {
                cli_printf("Background Image found");
            }
        }
        if (content_wbmd.updated & SXM_AUDIO_CONTENT_PAD) {
            if (content_wbmd.bCutValid == TRUE) {
                show_cut_object(content_wbmd.pCut);
            }
            if (content_wbmd.bSegValid == TRUE) {
                show_seg_object(content_wbmd.pSeg);
            }
            if (content_wbmd.bProgValid == TRUE) {
                show_pg_object(content_wbmd.pProg);
            }
        }
        if (content_wbmd.updated & SXM_AUDIO_CONTENT_LAPAD) {
            if (content_wbmd.bCutLAValid == TRUE) {
                show_cut_object(content_wbmd.pCutLA);
            }
            if ((content_wbmd.bSegLAValid == TRUE) && (content_wbmd.pSegLA != NULL)) {
                show_seg_object(content_wbmd.pSegLA);
            }
            if ((content_wbmd.bProgLAValid == TRUE) && (content_wbmd.pProgLA != NULL)) {
                show_pg_object(content_wbmd.pProgLA);
            }
        }
    } else {
        cli_sdk_error("content wbmd extract error", rc);
    }
    return rc;
}

/*******************************************************************************//**
 *
 * \brief This function provides a means of processing WBMD content related callbacks.
 * It is used when operating in WBMD_MANUAL mode. In this mode the content will
 * be passed to the application when available.
 *
 * \param[in] param         SID
 *
 * \retval
 *
 ********************************************************************************/
static int hla_content_wbmd_manual(int param) {
    int rc = SXM_E_OK;
    SXMAudioContentObjectWbmd contentData;

    /* always a good idea to initialize memory that is to be filled by a function */
    memset(&contentData, 0, sizeof(SXMAudioContentObjectWbmd));

    cli_printf("content request callback, SID = %d", param);

    /* get the content, if the channel entry is valid then display it */
    rc = sxm_audio_extract_content_wbmd((ushort)param, &contentData, TRUE, SXM_CCLOGO_BCKGND_LIGHT);
    if ((rc == SXM_E_OK) && (contentData.ch.chEntry.valid)) {
        show_ch_table_entry(&contentData.ch.chEntry);
    }
    return rc;
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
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

/*******************************************************************************//**
 *
 * \brief
 * This function is used by Legacy code in Retrofit mode.
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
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

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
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

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static const char * audio_seek_detail_to_string(uint detail) {
    switch (detail) {
        CASE_CONST_STR(SEEK_DETAIL_NONE);
        CASE_CONST_STR(SEEK_DETAIL_GROUP_MONITOR_ID);
        CASE_CONST_STR(SEEK_DETAIL_GROUP_ALL);
        default:
            break;
    }

    return "Unexpected seek detail!";
}


/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void cli_audio_callback(int type, int param) {

    UNUSED_VAR(type);

    cli_sdk_error("CLI Monitor: Audio reports error", param);
}


/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void hla_radio(int type, int param) {

    int rc;
    uint try_value;

    UNUSED_VAR(type);
    UNUSED_VAR(param);

    if ((rc = sxm_audio_extract_radio_all(&radio_all)) != SXM_E_OK) {
        cli_sdk_error("callback radio error", rc);
    } else {

        try_value = radio_all.updated & radio_all.valid;

        if (try_value & SXM_AUDIO_RADIO_CAP_INOP_UPDATE) {
            if (radio_all.CAPStatus == SXM_CAPFW_INOPERABLE) {
                 cli_printf("CAP is Inoperable");
             }
             else {
                 cli_printf("CAP is Operable");
             }
        }

        if (try_value & SXM_AUDIO_RADIO_RADIO) {
            show_radio(&radio_all.radio);
        }

        if (try_value & SXM_AUDIO_RADIO_SUBS) {
            show_subscription(&radio_all.subscription);
        }

        if (try_value & SXM_AUDIO_RADIO_PACKAGE) {
            show_package(&radio_all.package);
        }

        if (try_value & SXM_AUDIO_RADIO_SIGNAL) {
            if (signalstrengthdispon) {
                show_signal_bar_antenna(&radio_all.signal);
            }
        }

        if (try_value & SXM_AUDIO_RADIO_DISPLAY) {
            show_display(&radio_all.display);
        }

        if (try_value & SXM_AUDIO_RADIO_EVENT) {
            show_event(&radio_all.event);
        }

        if (try_value & SXM_AUDIO_RADIO_AUTH_STATUS) {
            show_auth_status(&radio_all.auth_status);
        }

        if (try_value & SXM_AUDIO_RADIO_AUTH_DETAILED_STATUS) {
            show_auth_detailed_status(&radio_all.auth_detailed_status);
        }

        if (try_value & SXM_AUDIO_RADIO_CUDS_FW_UPDATE) {
            cli_printf("Module Firmware Updated");
            show_update_apply_status(&radio_all.cuds_update);
        }

        if (try_value & SXM_AUDIO_RADIO_SMCU_FW_UPDATE) {
            show_update_apply_status(&radio_all.smcu_update);
        }

        /* Is diagnostic signal strength on ? */
        if (diagsignalstrenghdispon) {
            show_signal(&radio_all.signal);
        }

    }
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void hla_navigation(int type, int param) {


    /**********************/
    /* SPORT LEAGUE            */
    /**********************/
    if (type == SXM_AUDIO_CALLBACK_SPORT_LEAGUE) {
        cli_printf("   New sport league version %d", param);
    }

    /**********************/
    /* SPORT TEAM              */
    /**********************/
    else if (type == SXM_AUDIO_CALLBACK_SPORT_TEAM) {
        cli_printf("   New sport team version %d", param);
    }

    /**********************/
    /* TRAFFIC                     */
    /**********************/
    else if (type == SXM_AUDIO_CALLBACK_TRAFFIC) {
        cli_printf("   New traffic version %d", param);
    }

    /**********************/
    /* PRESET                       */
    /**********************/
    else if (type == SXM_AUDIO_CALLBACK_PRESET) {
        cli_printf("   New preset version %d", param);

    } else {

        /**********************/
        /* CATEGORY                  */
        /**********************/
        /**********************/
        /* CHANNEL LINEUP          */
        /**********************/
        switch (curAudioStartMode) {
            case RETROFIT:
                hla_nav_retrofit(type, param);
                break;

            case WBMD_MANUAL:
                hla_nav_manual(type, param);
                break;

            case WBMD_INTERNAL:
                hla_nav_internal(type, param);
                break;

            default:
                cli_printf("Power Mode %d not supported", curAudioStartMode);
                break;
        }

    }
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void hla_lineup(int type, int param) {

    switch (curAudioStartMode) {
        case RETROFIT:
            hla_lineup_retrofit(type, param);
            break;

        case WBMD_MANUAL:
            hla_lineup_manual(type, param);
            break;

        case WBMD_INTERNAL:
            hla_lineup_internal(type, param);
            break;

        default:
            cli_printf("Power Mode %d not supported", curAudioStartMode);
    }
}
/*******************************************************************************//**
 *
 * \brief
 * This function is used in Retrofit mode to display Legacy data as needed.
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
void hla_content(int type, int param) {
    int rc;
    uint callbackType;
    uint callbackDetail;
    SXMStatus audioStatus;
    UINT16 chan, sid, league;
    static IR_CUR_PLAYBACK_PROGRESS_INFO_STRUCT irProgInfo;
    static IR_CUR_PLAYBACK_META_INFO_STRUCT irPlaybackMetadataInfo;
    UINT16 callbackSidCh;
    static TM_CUR_PLAYBACK_META_INFO_STRUCT tmPlaybackMetadataInfo;
    static TM_CUR_PLAYBACK_PROGRESS_INFO_STRUCT tmProgInfo;
    static CS_CUR_TRACK_META_INFO_STRUCT csMetaInfo;
    SXMAudioContentObjectWbmd contentData;
    SXM_WBMD_CUT cutData;
    SXM_WBMD_PROGRAM pgData;
    SXM_WBMD_SEGMENT segData;
    SXMPixImage pixImage;
    ccLogoImage chLogo;
    SXMAudioSoundObject sSound;

    /**************************************************************************/
    /****************************** INSTANT REPLAY CALLBACK  *******************/
    /**************************************************************************/
    if (type == SXM_AUDIO_CALLBACK_INSTANT_REPLAY) {

        callbackType = GET_IR_CALLBACK_TYPE(param);
        callbackDetail = GET_IR_CALLBACK_DETAIL(param);

        switch (callbackType) {
            case IR_PLAYBACK_INFO:
                if (irplayinfodispon) {
                    cli_printf("IR: Callback IR_PLAYBACK_INFO");
                    if (sxm_ir_extract_cur_playback_progress_info(&irProgInfo) == SXM_E_OK) {
                        show_track_object(&irProgInfo);
                    } else {
                        cli_printf("IR: Unable to extract playback progress info.");
                    }
                }
                break;
            case IR_CH_CHANGE_LIST_FLUSHED:
                if (ircallbackdispon) {
                    cli_printf("IR: Callback IR_LIST_FLUSHED");
                }
                break;
            case IR_PLAYBACK_METADATA:
                cli_printf("IR: Callback IR_PLAYBACK_METADATA");

                if (sxm_ir_extract_cur_playback_meta_info(&irPlaybackMetadataInfo) == SXM_E_OK) {
                    /* initialize pointers for everything we want to extract, all others must be
                       set to NULL */
                    contentData.pCut = &cutData;
                    contentData.pCutLA = NULL;
                    contentData.pSeg = &segData;
                    contentData.pSegLA = NULL;
                    contentData.pProg = &pgData;
                    contentData.pProgLA = NULL;
                    contentData.ch.pChanLogo = &chLogo;
                    contentData.ch.pCatLogo = NULL;
                    contentData.ch.pScatLogo = NULL;
                    contentData.ch.background = NULL;
                    contentData.pPix = &pixImage;
                    rc = sxm_audio_extract_now_playing_content_wbmd(&contentData, SXM_CCLOGO_BCKGND_LIGHT);
                    if (rc != SXM_E_OK)
                        cli_sdk_error("sxm_audio_extract_now_playing_content_wbmd", rc);
                    else {
                        if (contentData.bCutValid == TRUE) {
                            show_cut_object(contentData.pCut);
                        }
                        if (contentData.bSegValid == TRUE) {
                            show_seg_object(contentData.pSeg);
                        }
                        if (contentData.bProgValid == TRUE) {
                            show_pg_object(contentData.pProg);
                        }
                    }
#if 0
                    show_track_id_status(&irPlaybackMetadataInfo.is);
                    show_channel(sxm_sxi_chno_to_sid(irPlaybackMetadataInfo.c.id), &irPlaybackMetadataInfo.c);
                    show_pad(sxm_sxi_chno_to_sid(irPlaybackMetadataInfo.c.id), &irPlaybackMetadataInfo.p);
#endif
                } else {
                    cli_printf("IR: Unable to extract playback track metadata.");
                }
                break;
            case IR_OPERATION_SUCCESS:
                cli_printf("IR: Callback IR_OPERATION_SUCCESS Detail: %s", audio_ir_callback_detail_to_string((uint)callbackDetail));
                break;
            case IR_OPERATION_FAIL:
                cli_printf("IR: Callback IR_OPERATION_FAIL Detail: %s", audio_ir_callback_detail_to_string((uint)callbackDetail));
                break;
            case IR_LIST_NEW_ENTRY_ADDED:
                if (ircallbackdispon) {
                    cli_printf("IR: Callback IR_LIST_NEW_ENTRY_ADDED: Added %d entries", callbackDetail);
                }
                break;
            case IR_LIST_ONE_OR_MORE_OLD_ENTRY_REMOVED:
                if (ircallbackdispon) {
                    cli_printf("IR: Callback IR_LIST_ONE_OR_MORE_OLD_ENTRY_REMOVED: Removed %d entries", callbackDetail);
                }
                break;
            default:
                cli_printf("IR: ERROR invalid service callback argument...");
                break;
        }
        return;
    }


    /**************************************************************************/
    /****************************** GAMEZONE CALLBACK  ************************/
    /**************************************************************************/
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
            default:
                cli_printf("GZ: ERROR invalid service callback argument...");
                return;
        }

        /* if list was updated display complete list otherwise just the league which changed */
        if (displayCompleteList && gzlistdispon) {
            cli_printf("Game Zone Display List Start");
            audio_display_gz_list();
            cli_printf("Game Zone Display List End");
        } else {
            if (gzlistdispon) {
                INT32 ix = (INT32)GET_GZ_LEAGUE_ID(param);
                cli_printf("Game Zone Display League Start");
                audio_display_gz_league(ix);
                cli_printf("Game Zone Display League End");
            }
        }

        return;
    }

    /**************************************************************************/
    /****************************** CHANNEL SCAN CALLBACK  ********************/
    /**************************************************************************/
    if (type == SXM_AUDIO_CALLBACK_CHANNEL_SCAN) {

        callbackType = GET_CS_CALLBACK_TYPE(param);
        callbackDetail = GET_CS_CALLBACK_DETAIL(param);
        callbackSidCh = GET_CS_CALLBACK_SID_CH(param);

        switch (callbackType) {
            case CS_OPERATION_REQ_SUCCESS:
                if (sxm_cs_extract_cur_track_meta_info(&csMetaInfo) == SXM_E_OK) {
                    cli_printf("CS: Callback CS_OPERATION_REQ_SUCCESS Detail: %s - channel %d sid: %d",
                               audio_cs_callback_detail_to_string(callbackDetail), csMetaInfo.cb.id, callbackSidCh);
                } else {
                    cli_printf("CS: Callback CS_OPERATION_REQ_SUCCESS Detail: %s - sid %d",
                               audio_cs_callback_detail_to_string(callbackDetail), callbackSidCh);
                }
                break;
            case CS_OPERATION_REQ_FAIL:
                cli_printf("CS: Callback CS_OPERATION_REQ_FAIL Detail: %s", audio_cs_callback_detail_to_string(callbackDetail));
                break;
            case CS_OPERATION_NEXT_CHN_IN_PROGRESS:
                if (sxm_cs_extract_cur_track_meta_info(&csMetaInfo) == SXM_E_OK) {
                    cli_printf("CS: Callback CS_OPERATION_NEXT_CHN_IN_PROGRESS Detail: %s - channel %d sid: %d",
                               audio_cs_callback_detail_to_string(callbackDetail), csMetaInfo.cb.id, callbackSidCh);
                } else {
                    cli_printf("CS:Callback CS_OPERATION_NEXT_CHN_IN_PROGRESS Detail: %s - sid %d",
                               audio_cs_callback_detail_to_string(callbackDetail), callbackSidCh);
                }
                break;
            case CS_OPERATION_NEXT_CHN_SUCCESS:
                if (sxm_cs_extract_cur_track_meta_info(&csMetaInfo) == SXM_E_OK) {
                    cli_printf("CS: Callback CS_OPERATION_NEXT_CHN_SUCCESS Detail: %s - channel: %d sid: %d",
                               audio_cs_callback_detail_to_string(callbackDetail), csMetaInfo.cb.id, callbackSidCh);
                } else {
                    cli_printf("CS:Callback CS_OPERATION_NEXT_CHN_SUCCESS Detail: %s - sid %d",
                               audio_cs_callback_detail_to_string(callbackDetail), callbackSidCh);
                }
                break;
            case CS_OPERATION_NEXT_CHN_FAIL:
                cli_printf("CS: Callback CS_OPERATION_NEXT_CHN_FAIL Detail: %s", audio_cs_callback_detail_to_string(callbackDetail));
                break;
            case CS_NO_SCAN_CONTENT_AVAILABLE:
                cli_printf("CS: Callback CS_NO_SCAN_CONTENT_AVAILABLE");
                break;
            case CS_TRACK_METADATA_AVAILABLE:
                if (sxm_cs_extract_cur_track_meta_info(&csMetaInfo) == SXM_E_OK) {
                    cli_printf("CS: Callback CS_TRACK_METADATA_AVAILABLE:- channel: %d sid: %d", csMetaInfo.cb.id, callbackSidCh);
                } else {
                    cli_printf("CS: Callback CS_TRACK_METADATA_AVAILABLE extracting error");
                }
                break;
            case CS_ABORTED_BY_MODULE:
                cli_printf("CS: Callback CS_ABORTED_BY_MODULE");
                break;
            default:
                cli_printf("CS: ERROR invalid service callback argument");
                break;
        }

        return;
    }

    /**************************************************************************/
    /****************************** TUNE MIX CALLBACK  *************************/
    /**************************************************************************/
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
            case TM_IR_LIST_FLUSHED:
                cli_printf("TM: Callback TM_IR_LIST_FLUSHED");
                break;
            case TM_PLAYBACK_METADATA:
                cli_printf("TM: Callback TM_PLAYBACK_METADATA");
                if (curAudioStartMode == RETROFIT) {
                    /* get metadata and display it */
                    if (sxm_tm_extract_cur_playback_meta_info(&tmPlaybackMetadataInfo) == SXM_E_OK) {
                        show_track_id_status(&tmPlaybackMetadataInfo.is);
                        show_channel(0xffff, &tmPlaybackMetadataInfo.c);
                        show_pad(0xffff, &tmPlaybackMetadataInfo.p);
                    } else {
                        cli_printf("TM: Unable to extract playback track metadata.");
                    }
                }
                break;
            case TM_PLAYBACK_INFO:
                cli_printf("TM: Callback TM_PLAYBACK_INFO");
                if (sxm_tm_extract_cur_playback_progress_info(&tmProgInfo) == SXM_E_OK) {
                    show_track_object(&tmProgInfo);
                } else {
                    cli_printf("TM: Unable to extract playback progress info.");
                }
                break;
            case TM_MODE_SUSPENDED_CH_UNAVAILABLE:
                cli_printf("TM: Callback module in tune mix suspended mode channel unavailable.");
                break;
            case TM_OPERATION_SUCCESS:
                if (callbackDetail == TM_CHANNEL_SELECT_SUCCESS) {
                    cli_printf("TM: Callback TM_OPERATION_SUCCESS Detail: %s", audio_tm_callback_detail_to_string(callbackDetail));
                } else {
                    cli_printf("TM: Callback TM_OPERATION_SUCCESS Detail: %s", audio_tm_callback_detail_to_string(callbackDetail));

                    if (curAudioStartMode == RETROFIT) {
                        switch (callbackDetail) {
                            case TM_PLAY_SUCCESS:
                            case TM_PAUSE_SUCCESS:
                            case TM_NEXT_SUCCESS:
                            case TM_PREV_SUCCESS:
                            case TM_JUMP_TO_START_SUCCESS:
                            case TM_JUMP_TO_TIME_OFFSET_SUCCESS:
                            case TM_JUMP_NEXT_RESUME_SUCCESS:
                            case TM_JUMP_PREV_RESUME_SUCCESS:
                            case TM_JUMP_TO_START_RESUME_SUCCESS:
                            case TM_JUMP_TO_TIME_OFFSET_RESUME_SUCCESS:

                                /* get metadata and display it */
                                if (sxm_tm_extract_cur_playback_meta_info(&tmPlaybackMetadataInfo) == SXM_E_OK) {
                                    show_track_id_status(&tmPlaybackMetadataInfo.is);
                                    show_channel(0xffff, &tmPlaybackMetadataInfo.c);
                                    show_pad(0xffff, &tmPlaybackMetadataInfo.p);
                                } else {
                                    cli_printf("TM: Unable to extract playback track metadata.");
                                }

                                break;
                            default:
                                break;
                        }
                    }
                }
                break;
            case TM_OPERATION_FAIL:
                cli_printf("TM: Callback TM_OPERATION_FAIL Detail: %s", audio_tm_callback_detail_to_string(callbackDetail));
                break;
            default:
                cli_printf("TM: ERROR invalid service callback argument...");
                break;
        }

        return;
    }


    /**************************************************************************/
    /****************************** SPORTS FLASH CALLBACK  ********************/
    /**************************************************************************/
    if (type == SXM_AUDIO_CALLBACK_SPORTS_FLASH) {

        callbackType = GET_SF_CALLBACK_TYPE(param);
        callbackDetail = GET_SF_CALLBACK_DETAIL(param);
        sid = GET_SF_CALLBACK_SID(param);
        league = GET_SF_CALLBACK_EVENT_ID(param);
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
                    if (sxm_sf_extract_cur_playback_progress_info(&irProgInfo) == SXM_E_OK) {
                        cli_printf("<><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><>");
                        show_track_object(&(irProgInfo));
                        cli_printf("<><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><>");
                    } else {
                        cli_printf("SF: Unable to extract playback progress info.");
                    }
                }
                break;
            case SF_PLAYBACK_METADATA:
                if (sfcallbackdispon) {
                    cli_printf("SF: Callback SF_PLAYBACK_METADATA");
                    if (sxm_sf_extract_cur_playback_meta_info(&irPlaybackMetadataInfo) == SXM_E_OK) {
                        UINT16 sid1 = 0;

                        sxm_wbmd_ch_entry_extract_sid_value(irPlaybackMetadataInfo.c.id, &sid1);

                        cli_printf("<><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><>");
                        show_track_id_status(&irPlaybackMetadataInfo.is);
                        show_channel(sid1, &irPlaybackMetadataInfo.c);
                        show_pad(sid1, &irPlaybackMetadataInfo.p);
                        cli_printf("<><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><><>");
                    } else {
                        cli_printf("SF: Unable to extract playback track metadata.");
                    }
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
                cli_printf("SF: Callback SF_ENTRY_ADDED league = %d, sid = %d\n,", league, sid);
                cli_printf("SF: New active game list");
                audio_display_sf_list();
                break;
            case SF_ENTRY_REMOVED:
                cli_printf("SF: Callback SF_ENTRY_REMOVED league = %d, sid = %d\n,", league, sid);
                cli_printf("SF: New active game list");
                audio_display_sf_list();
                break;
            default:
                cli_printf("SF: ERROR invalid service callback argument...");
                break;
        }
        return;
    }

    /**************************************************************************/
    /****************************** AUDIO TUNE CALLBACK  **********************/
    /**************************************************************************/
    if (type == SXM_AUDIO_CALLBACK_AUDIO_TUNE) {

        callbackType = GET_ATU_CALLBACK_TYPE(param);
        callbackDetail = GET_ATU_CALLBACK_DETAIL(param);
        callbackSidCh = GET_ATU_CALLBACK_VALUE(param);

        switch (callbackType) {
            case ATU_OPERATION_SUCCESS:
                switch (callbackDetail) {
                    case ATU_CHANNEL_SELECT_SUCCESS:
                        chan = 0;
                        sxm_wbmd_ch_entry_extract_channel_value(callbackSidCh, &chan);

                        cli_printf("ATU: Callback ATU_OPERATION_SUCCESS, detail: %s, sid = %u chan = %u",
                                   audio_atu_detail_to_string(callbackDetail), callbackSidCh, chan);

                        if (callbackSidCh != 0) {
                            if (SXM_E_OK == (rc = sxm_audio_get_sound(&sSound)) && SXI_UNMUTE != sSound.mute) {
                                sSound.mute = SXI_UNMUTE;
                                if (SXM_E_OK == (rc = sxm_audio_set_sound(&sSound))) {
                                    cli_printf("Audio unmuted");
                                }
                            }

                            if (SXM_E_OK != rc) {
                                cli_sdk_error("Audio unmute error:", rc);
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
                        cli_printf("ATU: Callback ATU_OPERATION_FAIL, detail: %s, reason = %u, %s",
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


    /**************************************************************************/
    /****************************** SEEK CALLBACK  *****************************/
    /**************************************************************************/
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
            default:
                cli_printf("SEEK: ERROR unexpected service callback argument %u", callbackType);
                break;
        }
        return;
    }

    /**************************************************************************/
    /****************************** MODE TRACKER CALLBACK  ********************/
    /**************************************************************************/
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
            case AMT_CS_MODE_ENTERED:
                cli_printf("AMT: Callback AMT_CS_MODE_ENTERED");
                break;
            case AMT_CS_MODE_EXITED:
                cli_printf("AMT: Callback AMT_CS_MODE_EXITED");
                break;
            case AMT_ALERT_MODE_ENTERED:
                cli_printf("AMT: Callback AMT_ALERT_MODE_ENTERED");
                break;
            case AMT_ALERT_MODE_EXITED:
                cli_printf("AMT: Callback AMT_ALERT_MODE_EXITED");
                break;
            case AMT_TONE_MODE_ENTERED:
                cli_printf("AMT: Callback AMT_TONE_MODE_ENTERED");
                break;
            case AMT_TONE_MODE_EXITED:
                cli_printf("AMT: Callback AMT_TONE_MODE_EXITED");
                break;
            case AMT_AD_MODE_ENTERED:
                 cli_printf("AMT: Callback AMT_AD_MODE_ENTERED");
                 break;
             case AMT_AD_MODE_EXITED:
                 cli_printf("AMT: Callback AMT_AD_MODE_EXITED");
                 break;
            default:
                cli_printf("AMT: ERROR invalid service callback argument...");
                break;
        }
        return;
    }

    if (type == SXM_AUDIO_CALLBACK_HOST_AUDIO_PLAYBACK) {
        handle_hap_callback(param);
        return;
    }

    if (param >= SXI_SP_MAX_SID)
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

    if (param != gTunedSID) {
        //  channel change -- request everything, including logos
        // display channel change message only when channel change took place
        UINT16 chno;
        if (sxm_wbmd_ch_entry_extract_channel_value((UINT16)param, &chno) == SXM_E_OK) {
            cli_printf("***Changed channel: %d sid: %d", chno, param);
        } else {
            cli_printf("***Unable to extract channel corresponding to: sid: %d", param);
        }
        
        /* set up data storage */
        content.channel.logo = &im_cclogo;
        content.channel.background = &im_bcatbackground;
#if SXM_USE_PIX
        content.pix = &im_pix;
#endif
        series = program = 0;
    } else {
        // only get album art and EPG
#if SXM_USE_PIX
        if (lastpad == -1)
            content.pix = &im_pix;
#endif
    }

    switch (curAudioStartMode) {
        case WBMD_INTERNAL:
            rc = hla_content_wbmd_internal(param);
            break;

        case RETROFIT:
            rc = hla_content_retrofit(param);
            break;

        case WBMD_MANUAL:
            rc = hla_content_wbmd_manual(param);
            break;

        case UNKNOWN:
            // Error: unknown startup mode
            break;
    }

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

    gTunedSID = param;
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void audio_auth(int t, int i) {

    cli_print_status("Audio CALLBACK", t, i);

}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void wbmd_auth(int t, int i) {

    cli_print_status("WBMD CALLBACK", t, i);

}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void audio_cclogo(int t, int i) {

    cli_print_status("CCLOGO CALLBACK", t, i);

}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void audio_bcat(int t, int i) {

    cli_print_status("BCatImage CALLBACK", t, i);

}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void audio_slogo(int t, int i) {

    cli_print_status("Sports Logo CALLBACK", t, i);

}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void audio_pix(int t, int i) {

    cli_print_status("Pix CALLBACK", t, i);

}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void audio_gmd(int t, int i) {

    cli_print_status("GMD CALLBACK", t, i);

}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void audio_cuds(int t, int i) {

    cli_print_status("CUDS CALLBACK", t, i);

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


/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void audio_low(int t, int i) {
    int rc;
    uint try_value;
    SXMAudioDebugObject sxmAudioDebugObject;

    switch (t) {
        case SXM_AUDIO_CALLBACK_CMD_TIMEOUT:
            cli_printf("Audio: SXi8 Dispatch Timeout Detected");
            break;
        case SXM_AUDIO_CALLBACK_LOOKAHEAD:
            rc = sxm_audio_extract_content((ushort)i, &content);
            if (rc == SXM_E_OK) {
                try_value = content.updated & content.valid;
                if (try_value & SXM_AUDIO_CONTENT_LAPAD) {
                    if (i == gTunedSID) {
                        show_lapad((ushort)i, &content.lapad);
                    }
                }
            }
            break;
        case  SXM_AUDIO_CALLBACK_DEBUG:
            if(sxidebugon) {
                rc = sxm_audio_extract_debug(&sxmAudioDebugObject);
                if (rc == SXM_E_OK) { 
                    cli_printf("SXI8 Debug: %s",sxmAudioDebugObject.sxi8DebugText);
                }
            }
            break;
        default:
            break;
    }

}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static SXMAudioCallbacks cbs;

/* callbacks for use when running in WBMD_MANUAL mode. In this mode the application will
   determine what services it wishes to run and manually start those services and
   provide callback functions through requests */
static const SXMAudioCallbacks cbsl = {
    hla_radio,
    hla_lineup,
    hla_navigation,
    hla_content,
    audio_auth,
    audio_low,
    wbmd_auth,
    NULL,
    NULL,
    audio_bcat,
    NULL,
    NULL,
    NULL,
    cli_wbmd_request_callback,
    SXM_WBMD_FILTER_REPEAT_MREF,
    NULL,
    NULL,
    NULL,
    NULL,
    NULL,
    NULL,
#if SXM_USE_PIX 
    NULL,
    0
#endif
};

/* callbacks for use when running in WBMD_INTERNAL or RETROFIT mode. In these modes
   SXe will set up all needed services. The application will provide any callback
   functions here */
static const SXMAudioCallbacks cbs2 = {
    hla_radio,
    hla_lineup,
    hla_navigation,
    hla_content,
    audio_auth,
    audio_low,
    wbmd_auth,
    audio_gmd,
    audio_cclogo,
    audio_bcat,
    audio_slogo,
    audio_pix,
    audio_cuds,
    NULL,
    0,
    cli_cclogo_request_complete,
    NULL,
    cli_bcatimage_request_complete,
    NULL,
    cli_sportslogo_request_complete,
    NULL,
#if SXM_USE_PIX
    pix_request_complete,
    SXM_PIX_REQUEST_FILTER_CURRENT
#endif
};

/*******************************************************************************//**
 *
 * \brief This function performs a start of the SXe SDK (no audio). 
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static Value *cli_audio_start_sdk_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    const char *workingDir;

    UNUSED_VAR(si);

    /* if SDK not yet started, start it*/
    if (!sdk_started()) {
        rc = sxm_sdk_start(port_path, cli_makepath, cli_sxe_log, NULL);
    }
    if (rc == SXM_E_OK) {
        workingDir = cli_get_working_dir();
        cli_printf("SDK Started, Port = %s, File Path = %s", port_path, workingDir);
    }
    else {
        cli_error("SDK failed to start, error = %d", rc);
    }
    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief This function performs a start sequence for "WBMD_MANUAL" mode.
 * In this mode the application will provide its own callback function for all
 * WBMD related callbacks (Cut/Program/Segment, Channel, Category, Version Table, etc.
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static Value *cli_audio_start_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int isContentGood;
    int debugLevel = 0;
    SXMStatus audioStatus;
    SXMAudio8StartParam startParam;
    SXMAudio8StartParam *pStartParam = NULL;
    SXMAudioContentObjectWbmd contentData;

    memset(&startParam, 0, sizeof(startParam));

    ARG_DEBUG_LEVEL_OPT(0, int, debugLevel, 0);
    if (cli_parser_get_int(parserDesc, si + 1, &startParam.sid) != 0) {
        pStartParam = &startParam;
        ARG_INT_OPT(2, int, startParam.overrides, SXI_OVERRIDE_MATURE_ENABLED);
        ARG_INT_OPT(3, INT8, startParam.audio.volume, 0);
        ARG_INT_OPT(4, byte, startParam.audio.mute, SXI_MUTE_AUDIO);
    }

    /* if SDK not yet started, start it*/
    if (!sdk_started()) {
        rc = sxm_sdk_start(port_path, cli_makepath, cli_sxe_log, NULL);
    }

    /* SDK started successfully, check the audio service is already started */
    if (rc == SXM_E_OK) {

        sxm_audio_status(&audioStatus);

        /* Is the audio service is started ? */
        if (audioStatus.service == SXM_SERVICE_OK) {

            /* audio service is already started, no need to re-start it */
            rc = SXM_E_STATE;
        } else {
            /* audio service not started, lets try to start it */
            gTunedSID = -1;
            cbs = cbsl;
            curAudioStartMode = WBMD_MANUAL;
            rc = sxm_audio_start_wbmd(cli_audio_callback, &cbs, pStartParam, debugLevel);
            if (rc == SXM_E_OK) {
                /* if we have pre-tuned a channel then set the tuned SID and get all content for it */
                if (pStartParam != NULL) {
                    gTunedSID = pStartParam->sid;
                    memset(&contentData, 0, sizeof(SXMAudioContentObjectWbmd));
                    isContentGood = sxm_audio_extract_content_wbmd((ushort)gTunedSID, &contentData, TRUE, SXM_CCLOGO_BCKGND_LIGHT);
                    if (isContentGood == SXM_E_OK) {
                        show_ch_table_entry(&contentData.ch.chEntry);
                    }
                }
            }
        }
    }

    if (rc != SXM_E_OK) {
        SXMAudioErrno err;
        /* if attempting to start already running service then no need to stop */
        if (rc != SXM_E_STATE) {
            curAudioStartMode = UNKNOWN;
        }
        if (sxm_audio_extract_errno(&err) == SXM_E_OK) {
            show_audio_errno(&err);
        }
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief This function performs a start sequence for "WBMD Internal" mode.
 * In this mode data is extracted in its native WBMD format and passed to the
 * application with existing callback functions.
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static Value *cli_audio_start_wbmd_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int debugLevel = 0;
    SXMStatus audioStatus;
    SXMAudio8StartParam startParam;
    SXMAudio8StartParam *pStartParam = NULL;
    SXMAudioContentObjectWbmd contentData;
    int isContentGood;

    memset(&startParam, 0, sizeof(startParam));

    ARG_DEBUG_LEVEL_OPT(0, int, debugLevel, 0);
    if (cli_parser_get_int(parserDesc, si + 1, &startParam.sid) != 0) {
        pStartParam = &startParam;
        ARG_INT_OPT(2, int, startParam.overrides, SXI_OVERRIDE_MATURE_ENABLED);
        ARG_INT_OPT(3, INT8, startParam.audio.volume, 0);
        ARG_INT_OPT(4, byte, startParam.audio.mute, SXI_MUTE_AUDIO);
    }

    /* if SDK not yet started, start it*/
    if (!sdk_started()) {
        rc = sxm_sdk_start(port_path, cli_makepath, cli_sxe_log, NULL);
    }

    /* SDK started successfully, check the audio service is already started */
    if (rc == SXM_E_OK) {

        sxm_audio_status(&audioStatus);

        /* Is the audio service is started ? */
        if (audioStatus.service == SXM_SERVICE_OK) {

            /* audio service is already started, no need to re-start it */
            rc = SXM_E_STATE;
        } else {
            /* audio service not started, lets try to start it */
            gTunedSID = -1;
            cbs = cbs2;

            curAudioStartMode = WBMD_INTERNAL;
            rc = sxm_audio_start_wbmd(cli_audio_callback, &cbs, pStartParam, debugLevel);
            if (rc == SXM_E_OK) {
                if (pStartParam != NULL) {
                    gTunedSID = pStartParam->sid;
                    memset(&contentData, 0, sizeof(SXMAudioContentObjectWbmd));
                    isContentGood = sxm_audio_extract_content_wbmd((ushort)gTunedSID, &contentData, TRUE, SXM_CCLOGO_BCKGND_LIGHT);
                    if (isContentGood == SXM_E_OK) {
                        show_ch_table_entry(&contentData.ch.chEntry);
                    }
                }
            }
        }
    }

    if (rc != SXM_E_OK) {
        SXMAudioErrno err;
        /* if attempting to start already running service then no need to stop */
        if (rc != SXM_E_STATE) {
            curAudioStartMode = UNKNOWN;
        }
        if (sxm_audio_extract_errno(&err) == SXM_E_OK) {
            show_audio_errno(&err);
        }
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief This function performs a start sequence for "RETROFIT" mode.
 * In this mode the application extracts data in a Legacy format. This simulates
 * older Legacy mode data using Gen8 data for input. This allows applications
 * based on previous systems to reuse existing code with minimal changes.
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static Value *cli_audio_start_retrofit_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int isContentGood;
    int debugLevel = 0;
    SXMStatus audioStatus;
    SXMAudio8StartParam startParam;
    SXMAudio8StartParam *pStartParam = NULL;

    memset(&startParam, 0, sizeof(startParam));

    ARG_DEBUG_LEVEL_OPT(0, int, debugLevel, 0);
    if (cli_parser_get_int(parserDesc, si + 1, &startParam.sid) != 0) {
        pStartParam = &startParam;
        ARG_INT_OPT(2, int, startParam.overrides, SXI_OVERRIDE_MATURE_ENABLED);
        ARG_INT_OPT(3, INT8, startParam.audio.volume, 0);
        ARG_INT_OPT(4, byte, startParam.audio.mute, SXI_MUTE_AUDIO);
    }

    /* if SDK not yet started, start it*/
    if (!sdk_started()) {
        rc = sxm_sdk_start(port_path, cli_makepath, cli_sxe_log, NULL);
    }

    /* SDK started successfully, check the audio service is already started */
    if (rc == SXM_E_OK) {

        sxm_audio_status(&audioStatus);

        /* Is the audio service is started ? */
        if (audioStatus.service == SXM_SERVICE_OK) {

            /* audio service is already started, no need to re-start it */
            rc = SXM_E_STATE;
        } else {
            /* audio service not started, lets try to start it */
            gTunedSID = -1;
            cbs = cbs2;

            curAudioStartMode = RETROFIT;
            if ((rc = sxm_audio_start_ex(cli_audio_callback, &cbs, pStartParam, debugLevel)) == SXM_E_OK) {
                if (pStartParam != NULL) {
                    gTunedSID = pStartParam->sid;
                    isContentGood = sxm_audio_extract_content((ushort)gTunedSID, &content);
                    if (isContentGood == SXM_E_OK) {
                        show_channel(gTunedSID, &content.channel.channel);
                    }
                }
            }
        }
    }

    if (rc != SXM_E_OK) {
        SXMAudioErrno err;
        /* if attempting to start already running service then no need to stop */
        if (rc != SXM_E_STATE) {
            curAudioStartMode = UNKNOWN;
        }
        if (sxm_audio_extract_errno(&err) == SXM_E_OK) {
            show_audio_errno(&err);
        }
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static Value *cli_audio_status_command(CliParserDesc parserDesc, int si) {

    SXMStatus status;
    INT32 rc = sxm_audio_status(&status);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_audio_status", rc);
    } else {
        show_status(&status);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static Value *cli_audio_stop_command(CliParserDesc parserDesc, int si) {
    INT32 powermode, rc;

    gTunedSID = -1;

    ARG_INT(0, powermode_input, powermode);

    if ((rc = sxm_audio_stop(powermode)) != SXM_E_OK) {
        cli_sdk_error("sxm_audio_stop", rc);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief Perform audio tuning by sid number.
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static Value *cli_audio_tune_command(CliParserDesc parserDesc, int si) {
    INT32 sid;
    ATU_REQ_STATUS status;

    ARG_INT(0, tune_sid, sid);

    status = sxm_audio_tune_sid_ex(sid);

    if (status == ATU_REQ_SUCCESS) {
        cli_printf("Audio channel request tune successful.");
    } else {
        cli_printf("Audio channel tune request failure. Error: %s", audio_atu_req_status_to_string(status));
    }

    CLI_RET_INT(status);
}

/*******************************************************************************//**
 *
 * \brief Perform audio tuning by channel number.
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static Value *cli_audio_tune_command_ch(CliParserDesc parserDesc, int si) {
    INT32 ch;
    ATU_REQ_STATUS status;

    ARG_INT(0, tune_ch, ch);

    status = sxm_audio_tune_ex(ch);

    if (status == ATU_REQ_SUCCESS) {
        cli_printf("Audio channel request tune successful.");
    } else {
        cli_printf("Audio channel tune request failure. Error: %s", audio_atu_req_status_to_string(status));
    }

    CLI_RET_INT(status);
}

/*******************************************************************************//**
 *
 * \brief Perform advanced audio tuning.
 *
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 *
 ********************************************************************************/
static Value *audio_tune_command_adv(CliParserDesc parserDesc, int si) {

    SXMAudioChannelObject c;
    char *type = cli_parser_get_word(parserDesc, si);
    int value = 0;
    int rc = 0;
    int cat;

    ARG_INT(1, tune_command_adv, cat);

    if (type == NULL) {
        cli_parser_error("Expected tune type");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    memset(&c, 0, sizeof(c));
    rc = sxm_audio_extract_channel((ushort)gTunedSID, &c);
    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_sxi_extract_channel", rc);
        cli_printf("Unable to extract channel for SID %d", gTunedSID);
        CLI_RET_INT(rc);
    }

    if (strequ(type, "catup"))
        rc = (sxm_audio_tune_chan_up_ex(c.channel.id, c.channel.catid) == ATU_REQ_SUCCESS) ? SXM_E_OK : SXM_E_ERROR;
    else if (strequ(type, "catdown"))
        rc = (sxm_audio_tune_chan_dn_ex(c.channel.id, c.channel.catid) == ATU_REQ_SUCCESS) ? SXM_E_OK : SXM_E_ERROR;
    else if (strequ(type, "catupu"))
        rc = (sxm_audio_tune_chan_up_ex(c.channel.id, cat) == ATU_REQ_SUCCESS) ? SXM_E_OK : SXM_E_ERROR;
    else if (strequ(type, "catdownu"))
        rc = (sxm_audio_tune_chan_dn_ex(c.channel.id, cat) == ATU_REQ_SUCCESS) ? SXM_E_OK : SXM_E_ERROR;
    else if (strequ(type, "chup"))
        rc = (sxm_audio_tune_chan_up_ex(c.channel.id, 255) == ATU_REQ_SUCCESS) ? SXM_E_OK : SXM_E_ERROR;
    else if (strequ(type, "chdown"))
        rc = (sxm_audio_tune_chan_dn_ex(c.channel.id, 255) == ATU_REQ_SUCCESS) ? SXM_E_OK : SXM_E_ERROR;
    else if (strequ(type, "chequ")) {
        cli_parser_get_int(parserDesc, si + 1, (int *)&value);
        rc = (sxm_audio_tune_ex(value) == ATU_REQ_SUCCESS) ? SXM_E_OK : SXM_E_ERROR;
    } else if (strequ(type, "sidequ")) {
        cli_parser_get_int(parserDesc, si + 1, (int *)&value);
        rc = (sxm_audio_tune_sid_ex(value) == ATU_REQ_SUCCESS) ? SXM_E_OK : SXM_E_ERROR;
    } else if (strequ(type, "sidup")) {
        rc = (sxm_audio_tune_sid_up_ex(gTunedSID) == ATU_REQ_SUCCESS) ? SXM_E_OK : SXM_E_ERROR;
    } else if (strequ(type, "siddown")) {
        rc = (sxm_audio_tune_sid_down_ex(gTunedSID) == ATU_REQ_SUCCESS) ? SXM_E_OK : SXM_E_ERROR;
    } else {
        cli_printf("Invalid command");
        CLI_RET_INT(SXM_E_INVAL);
    }

    CLI_RET_INT(rc);

}

/*******************************************************************************
*
* Function    :  audio_chan_lock_command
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
static Value *audio_chan_lock_command(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;
    int sidCount, i;
    uint sidList[SXI_SP_MAX_SID];
    SXMAudioLockObject lock;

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

    if ((rc = sxm_audio_get_lock(&lock)) != SXM_E_OK) {
        cli_sdk_error("sxm_audio_get_lock", rc);
    } else {
        memset(lock.locked, 0, sizeof(lock.locked));

        if (sidCount != 0) {
            for (i = 0; i < sidCount; i++) {
                uint index, bit;

                cli_printf("Locking %d", sidList[i]);
                index = ((uint)CLI_ARRAY_SIZE(lock.locked) - 1u - (sidList[i] / ((uint)sizeof(lock.locked[0]) * 8u)));
                bit = sidList[i] % (sizeof(lock.locked[0]) * 8);
                CLI_BITSET(lock.locked[index], bit);
            }
        } else {
            cli_printf("Unlocking all");
        }

        if ((rc = sxm_audio_set_lock(&lock)) != SXM_E_OK) {
            cli_sdk_error("sxm_audio_set_lock", rc);
        }
    }
    CLI_RET_INT(rc);
}

/*******************************************************************************
*
* Function    :  audio_chan_get_lock_command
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
static Value *audio_chan_get_lock_command(CliParserDesc parserDesc, int si) {

    uint sidCount = 0, i;
    uint sidList[SXI_SP_MAX_SID];
    SXMAudioLockObject lock;
    int rc = SXM_E_OK;

    UNUSED_VAR(si);

    rc = sxm_audio_get_lock(&lock);
    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_audio_get_lock", rc);
    } else {
        for (i = 0; i < SXI_SP_MAX_SID; i++) {
            uint index, bit;

            index = ((uint)CLI_ARRAY_SIZE(lock.locked) - 1u - (i / ((uint)sizeof(lock.locked[0]) * 8u)));
            bit = i % (sizeof(lock.locked[0]) * 8u);
            if (CLI_ISBITSET(lock.locked[index], bit)) {
                sidList[sidCount++] = i;
            }
        }

        if (sidCount != 0) {
            cli_printf("Locked %d SIDs:", sidCount);

            for (i = 0; i < sidCount; i++) {
                cli_printf("SID %d", sidList[i]);
            }
        } else {
            cli_printf("No SIDs locked");
        }
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
*
* Function    :  audio_chan_skip_command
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
static Value *audio_chan_skip_command(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;
    int sidCount, i;
    uint sidList[SXI_SP_MAX_SID];
    SXMAudioLockObject skip;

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

    if ((rc = sxm_audio_get_lock(&skip)) != SXM_E_OK) {
        cli_sdk_error("sxm_audio_get_lock", rc);
    } else {
        memset(skip.skipped, 0, sizeof(skip.skipped));

        if (sidCount != 0) {
            for (i = 0; i < sidCount; i++) {
                uint index, bit;

                cli_printf("Skipping %d", sidList[i]);
                index = ((uint)CLI_ARRAY_SIZE(skip.skipped) - 1u - (sidList[i] / ((uint)sizeof(skip.skipped[0]) * 8u)));
                bit = sidList[i] % (sizeof(skip.skipped[0]) * 8);
                CLI_BITSET(skip.skipped[index], bit);
            }
        } else {
            cli_printf("Unskipping all");
        }

        if ((rc = sxm_audio_set_lock(&skip)) != SXM_E_OK) {
            cli_sdk_error("sxm_audio_set_lock", rc);
        }
    }
    CLI_RET_INT(rc);
}

/*******************************************************************************
*
* Function    :  audio_chan_get_skip_command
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
static Value *audio_chan_get_skip_command(CliParserDesc parserDesc, int si) {

    uint sidCount = 0, i;
    uint sidList[SXI_SP_MAX_SID];
    SXMAudioLockObject skip;
    int rc = SXM_E_OK;

    UNUSED_VAR(si);

    rc = sxm_audio_get_lock(&skip);
    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_audio_get_lock", rc);
    } else {
        for (i = 0; i < SXI_SP_MAX_SID; i++) {
            uint index, bit;

            index = ((uint)CLI_ARRAY_SIZE(skip.skipped) - 1u - (i / ((uint)sizeof(skip.skipped[0]) * 8u)));
            bit = i % (sizeof(skip.skipped[0]) * 8u);
            if (CLI_ISBITSET(skip.skipped[index], bit)) {
                sidList[sidCount++] = i;
            }
        }

        if (sidCount != 0) {
            cli_printf("Skipped %d SIDs:", sidCount);

            for (i = 0; i < sidCount; i++) {
                cli_printf("SID %d", sidList[i]);
            }
        } else {
            cli_printf("No SIDs skipped");
        }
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
    int rc = SXM_E_OK;
    int sid, sidCount;
    UINT16 sfSidList[MAX_SMART_FAVORITE_COUNT];

    /* assume none*/
    memset(sfSidList, 0, sizeof(sfSidList));

    for (sidCount = 0; sidCount < MAX_SMART_FAVORITE_COUNT; sidCount++) {
        if ((cli_parser_get_int(parserDesc, si + 1 + sidCount, &sid)) == 0) {
            break;
        }
        sfSidList[sidCount] = (ushort)sid;
    }

    if (sidCount == 0) {
        cli_printf("Empty sid list in request. Deleting all smart favorites");
    }

    if ((rc = sxm_audio_set_smart_favorite(sidCount, sfSidList)) == SXM_E_OK) {
        cli_printf("%d Smart Favorites configured.", sidCount);
    } else {
        cli_printf("Smart Favorites config failed.");
    }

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

    rc = sxm_audio_extract_channel_browse((CHAN_BROWSE_TYPE)browseType,
        (UINT16)chidOrSid,
                                          (UINT8)catId,
                                          (UINT8)overrides,
                                          &audioContent);
    if (rc == SXM_E_OK) {
        show_content(&audioContent);
    } else {
        cli_sdk_error("sxm_audio_extract_channel_browse", rc);
    }

    CLI_RET_INT(rc);
}


/*******************************************************************************
 *
 * Function    :  audio_channel_scan_cat_command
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
static Value *audio_channel_scan_cat_command(CliParserDesc parserDesc, int si) {

    int cat;
    int playSeconds;
    int rc = SXM_E_OK;

    ARG_INT(0, scanplaysec, playSeconds);
    ARG_INT(1, scancat, cat);

    if ((rc = sxm_cs_start_category_scan((UINT8)playSeconds, cat)) != SXM_E_OK)
        cli_sdk_error("sxm_cs_start_channel_list_scan", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  audio_channel_scan_all_chn_command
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
static Value *audio_channel_scan_all_chn_command(CliParserDesc parserDesc, int si) {

    int playSeconds;
    int rc = SXM_E_OK;

    ARG_INT(0, scanplaysec, playSeconds);

    if (CS_REQ_SUCCESS != sxm_cs_set_overrides(TRUE, TRUE) ||
        CS_REQ_SUCCESS != sxm_cs_start_all_chan_scan((UINT8)playSeconds)) {
        rc = SXM_E_ERROR;
        cli_sdk_error("Not Able to start the scan", rc);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  audio_channel_scan_list_command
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
static Value *audio_channel_scan_list_command(CliParserDesc parserDesc, int si) {

    int count;
    Array *aSids;
    int playSeconds;
    int rc = SXM_E_OK;

    ARG_INT(0, scanplaysec, playSeconds);
    ARG_INT(1, scanlist_list, count);
    ARG_ARRAY(2, scanlist_list, aSids);

    if (aSids->size != 2 || aSids->count < count) {
        cli_parser_error("Scan List: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if ((rc = sxm_cs_start_channel_list_scan((UINT8)playSeconds, count, aSids->array.s)) != SXM_E_OK)
        cli_sdk_error("sxm_cs_start_channel_list_scan", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  channel_id_compare (helper function for scanning first channel in all the category)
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
static int channel_id_compare(const void * v1, const void * v2) {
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
    int playSeconds;
    int rc = SXM_E_OK;

    ARG_INT(0, scanplaysec, playSeconds);

    if (SXM_E_OK == (rc = sxm_audio_extract_channel_id_list(SXI_CATID_ALL_NUM, &chlist))) {
        int i;
        int last_cat;
        UINT16 aSids[SXI_CATID_MAX_NUM_CNT];
        INT32 sids_count;

        qsort(chlist.chn, chlist.count, sizeof(chlist.chn[0]), channel_id_compare);

        last_cat = SXI_CATID_MIN_NUM - 1;
        sids_count = 0;
        for (i = 0; i < chlist.count; i++) {
            int catid = chlist.chn[i].catid;
            if (catid != last_cat &&
                SXI_CATID_MIN_NUM <= catid && catid <= SXI_CATID_MAX_NUM &&
                sids_count < SXI_CATID_MAX_NUM_CNT) {
                aSids[sids_count++] = chlist.chn[i].sid;
                last_cat = catid;
            }
        }

        if (sids_count >= 2) {
            if (CS_REQ_SUCCESS != sxm_cs_set_overrides(TRUE, TRUE) ||
                CS_REQ_SUCCESS != sxm_cs_start_channel_list_scan((UINT8)playSeconds, sids_count, aSids)) {
                rc = SXM_E_ERROR;
                cli_sdk_error("Not Able to start the scan", rc);
            }
        } else {
            rc = SXM_E_NOENT;
            cli_sdk_error("No Categories Available at this time", rc);
        }
    } else {
        cli_sdk_error("Error while extracting channels", rc);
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

    if (CS_REQ_SUCCESS != sxm_cs_issue_op_req(CS_SKIP_FORWARD)) {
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

    if (CS_REQ_SUCCESS != sxm_cs_issue_op_req(CS_SKIP_BACK)) {
        rc = SXM_E_ERROR;
        cli_sdk_error("Scan reverse error", rc);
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

    if (CS_REQ_SUCCESS != sxm_cs_issue_op_req(CS_STOP_SCAN)) {
        rc = SXM_E_ERROR;
        cli_sdk_error("Scan stop error", rc);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  audio_channel_scan_abort_command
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
static Value *audio_channel_scan_abort_command(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;

    UNUSED_VAR(si);

    if (CS_REQ_SUCCESS != sxm_cs_issue_op_req(CS_ABORT_SCAN)) {
        rc = SXM_E_ERROR;
        cli_sdk_error("Scan abort error", rc);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static Value *cli_audio_unmute_command(CliParserDesc parserDesc, int si) {

    INT32 rc;
    SXMAudioSoundObject soundObj;

    UNUSED_VAR(si);

    /* obtain the current sound settings */
    if ((rc = sxm_audio_get_sound(&soundObj)) == SXM_E_OK) {

        /* unmute the audio */
        soundObj.mute = SXM_AUDIO_UNMUTE;
        if ((rc = sxm_audio_set_sound(&soundObj)) != SXM_E_OK) {
            cli_sdk_error("sxm_audio_set_sound", rc);
        }
    } else {
        cli_sdk_error("sxm_audio_get_sound", rc);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static Value *cli_audio_mute_command(CliParserDesc parserDesc, int si) {

    INT32 rc;
    SXMAudioSoundObject soundObj;

    UNUSED_VAR(si);

    /* obtain the current sound settings */
    if ((rc = sxm_audio_get_sound(&soundObj)) == SXM_E_OK) {

        /* unmute the audio */
        soundObj.mute = SXM_AUDIO_MUTE;
        if ((rc = sxm_audio_set_sound(&soundObj)) != SXM_E_OK) {
            cli_sdk_error("sxm_audio_set_sound", rc);
        }
    } else {
        cli_sdk_error("sxm_audio_get_sound", rc);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static Value *cli_audio_set_volume_command(CliParserDesc parserDesc, int si) {

    INT32 volume;
    int rc;
    SXMAudioSoundObject soundObj;

    /* obtain the current sound settings */
    if ((rc = sxm_audio_get_sound(&soundObj)) == SXM_E_OK) {

        /* get the volume input from the user and do range check  */
        ARG_INT(0, volume_input, volume);

        /* VOLUME - legal range:  -96 to +24 dB, default is 0 */
        if ((volume < SXM_AUDIO_VOLUMEADJ_MIN_NUM) || (volume > SXM_AUDIO_VOLUMEADJ_MAX_NUM)) {
            /* ERROR - volume input out of range */
            cli_parser_error("volume input out of range");
            CLI_RET_ERROR(PARSE_E_ARG);
        } else {
            /* set the new volume level */
            soundObj.volume = (INT8)volume;
        }

        /* use the audio high level volume setting function */
        if ((rc = sxm_audio_set_sound(&soundObj)) != SXM_E_OK) {
            cli_sdk_error("sxm_audio_set_sound", rc);
        }
    } else {
        cli_sdk_error("sxm_audio_get_sound", rc);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static Value *cli_audio_update_content_command(CliParserDesc parserDesc, int si) {

    int rc;
    int sid;
    int mask;
    SXMAudioContentObject sContent;

    /* get the volume input from the user and do range check  */
    ARG_INT(0, sid_input, sid);
    ARG_INT_OPT(1, int, mask, 0xff);

    memset(&sContent, 0, sizeof(sContent));

    rc = sxm_audio_update_content((ushort)sid, mask, &sContent);
    if (rc == SXM_E_OK) {
        show_content(&sContent);
    } else {
        cli_sdk_error("sxm_audio_update_content", rc);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static Value *cli_audio_content_command(CliParserDesc parserDesc, int si) {

    int rc;
    int sid;
    SXMAudioContentObject sContent;
    SXMPixImage pixImage;

    /* get the volume input from the user and do range check  */
    ARG_INT(0, sid_input, sid);

    memset(&sContent, 0, sizeof(sContent));
    sContent.pix = &pixImage;
    rc = sxm_audio_extract_content((ushort)sid, &sContent);
    if (rc == SXM_E_OK) {
        show_content(&sContent);
    } else {
        cli_sdk_error("sxm_audio_extract_content", rc);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief Display WBMD content data, including channel, cut, program, segment and
 * related images.
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static Value *cli_audio_update_contentwbmd_command(CliParserDesc parserDesc, int si) {

    int rc;
    int sid;
    UINT8 bckgnd;
    BOOL subFilter;
    SXMAudioContentObjectWbmd contentWBMD;
    SXM_WBMD_CUT cut;
    SXM_WBMD_PROGRAM pgm;
    SXM_WBMD_SEGMENT seg;
    ccLogoImage chLogo;
    ccLogoImage catLogo;
    ccLogoImage sCatLogo;
#if SXM_USE_PIX
    SXMPixImage pix;
#endif
    /* get the SID  */
    ARG_INT(0, sid_input, sid);
    /* optionally get the subscribed filter*/
    ARG_INT_OPT(1, BOOL, subFilter, FALSE);
    /* optionally get the background type */
    ARG_INT_OPT(2, UINT8, bckgnd, 0);

    memset(&contentWBMD, 0, sizeof(contentWBMD));
    contentWBMD.pCut = &cut;
    contentWBMD.pProg = &pgm;
    contentWBMD.pSeg = &seg;
    contentWBMD.ch.pChanLogo = &chLogo;
    contentWBMD.ch.pCatLogo = &catLogo;
    contentWBMD.ch.pScatLogo = &sCatLogo;
#if SXM_USE_PIX
    contentWBMD.pPix = &pix;
#endif
    rc = sxm_audio_extract_content_wbmd((ushort)sid, &contentWBMD, subFilter, bckgnd);
    if (rc == SXM_E_OK) {
        show_ch_table_entry(&contentWBMD.ch.chEntry);
        /* add channel logo images */
        if (contentWBMD.ch.bChanLogoValid == TRUE) {
            cli_printf("Channel Logo found");
        }
        if (contentWBMD.ch.bCatLogoValid == TRUE) {
            cli_printf("Category Logo found");
        }
        if (contentWBMD.ch.bScatLogoValid == TRUE) {
            cli_printf("SuperCat Logo found");
        }
        /* add valid WBMD data */
        if (contentWBMD.bCutValid == TRUE) {
            show_cut_object(contentWBMD.pCut);
        }
        if (contentWBMD.bSegValid == TRUE) {
            show_seg_object(contentWBMD.pSeg);
        }
        if (contentWBMD.bProgValid == TRUE) {
            show_pg_object(contentWBMD.pProg);
        }
    } else {
        cli_sdk_error("sxm_audio_update_content", rc);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief Display WBMD content data, including channel, cut, program, segment and
 * related images.
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static Value *cli_audio_update_content_wbmd_now_play_command(CliParserDesc parserDesc, int si) {

    int rc;
    UINT8 bckgnd;
    SXMAudioContentObjectWbmd contentWBMD;
    SXM_WBMD_CUT cut;
    SXM_WBMD_PROGRAM pgm;
    SXM_WBMD_SEGMENT seg;
    ccLogoImage chLogo;
    ccLogoImage catLogo;
    ccLogoImage sCatLogo;
#if SXM_USE_PIX
    SXMPixImage pix;
#endif

    /* optionally get the background type */
    ARG_INT_OPT(0, UINT8, bckgnd, 0);

    memset(&contentWBMD, 0, sizeof(contentWBMD));
    contentWBMD.pCut = &cut;
    contentWBMD.pProg = &pgm;
    contentWBMD.pSeg = &seg;
    contentWBMD.ch.pChanLogo = &chLogo;
    contentWBMD.ch.pCatLogo = &catLogo;
    contentWBMD.ch.pScatLogo = &sCatLogo;
#if SXM_USE_PIX
    contentWBMD.pPix = &pix;
#endif
    rc = sxm_audio_extract_now_playing_content_wbmd(&contentWBMD, bckgnd);
    if (rc == SXM_E_OK) {
        show_ch_table_entry(&contentWBMD.ch.chEntry);
        /* add channel logo images */
        if (contentWBMD.ch.bChanLogoValid == TRUE) {
            cli_printf("Channel Logo found");
        }
        if (contentWBMD.ch.bCatLogoValid == TRUE) {
            cli_printf("Category Logo found");
        }
        if (contentWBMD.ch.bScatLogoValid == TRUE) {
            cli_printf("SuperCat Logo found");
        }
#if SXM_USE_PIX
        if (contentWBMD.bPixValid == TRUE) {
            cli_printf("Pix Image found");
        }
#endif
        /* add valid WBMD data */
        if (contentWBMD.bCutValid == TRUE) {
            show_cut_object(contentWBMD.pCut);
        }
        if (contentWBMD.bSegValid == TRUE) {
            show_seg_object(contentWBMD.pSeg);
        }
        if (contentWBMD.bProgValid == TRUE) {
            show_pg_object(contentWBMD.pProg);
        }
    } else {
        cli_sdk_error("sxm_audio_update_content", rc);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  cli_audio_get_radio_subscription_command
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
static Value *cli_audio_get_radio_subscription_command(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;
    SXMAudioSubscriptionObject ret;

    UNUSED_VAR(si);

    if ((rc = sxm_audio_extract_subscription(&ret)) != SXM_E_OK) {
        CLI_RET_INT(rc);
    }

    if (ret.valid & SXM_AUDIO_RADIO_SUBS) {

        if (ret.updated & SXM_AUDIO_RADIO_SUBS)
            cli_printf("Subscription Updated");
        else
            cli_printf("Subscription Not Updated");

        show_subscription(&ret.subscription);
    } else {
        cli_printf("Subscription Not Valid");
    }

    CLI_RET_INT(rc);
}


/*******************************************************************************//**
 *
 * \brief This CLI function extracts the SXMAudioTimeObject
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static Value *cli_audio_get_radio_time_command(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;
    SXMAudioTimeObject ret;

    UNUSED_VAR(si);

    if ((rc = sxm_audio_extract_time(&ret)) != SXM_E_OK) {
        CLI_RET_INT(rc);
    }

    if (ret.valid & SXM_AUDIO_RADIO_TIME) {

        if (ret.updated & SXM_AUDIO_RADIO_TIME)
            cli_printf("Time Updated");
        else
            cli_printf("Time Not Updated");

        show_time(&ret.time);
    } else {
        cli_printf("Time Not Vaild");
    }


    CLI_RET_INT(rc);

}

/*******************************************************************************//**
 *
 * \brief This CLI function extracts the SXMAudioSignalObject
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static Value *cli_audio_get_radio_signal_command(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;
    SXMAudioSignalObject ret;

    UNUSED_VAR(si);

    if ((rc = sxm_audio_extract_signal(&ret)) != SXM_E_OK) {
        CLI_RET_INT(rc);
    }

    if (ret.valid & SXM_AUDIO_RADIO_SIGNAL) {

        if (ret.updated & SXM_AUDIO_RADIO_SIGNAL)
            cli_printf("Signal Updated");
        else
            cli_printf("Signal Not Updated");

        show_signal(&ret.signal);
    } else {
        cli_printf("Signal Not Vaild");
    }

    CLI_RET_INT(rc);

}

/*******************************************************************************//**
 *
 * \brief This CLI function extracts the SXMAudioAuthorizationStatusObject
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static Value *cli_audio_get_radio_auth_status_command(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;
    SXMAudioAuthorizationStatusObject ret;

    UNUSED_VAR(si);

    if ((rc = sxm_audio_extract_authorization_status(&ret)) != SXM_E_OK) {
        CLI_RET_INT(rc);
    }

    if (ret.valid & SXM_AUDIO_RADIO_AUTH_STATUS) {

        if (ret.updated & SXM_AUDIO_RADIO_AUTH_STATUS)
            cli_printf("Authorization Status Updated");
        else
            cli_printf("Authorization Status Not Updated");

        show_auth_status(&ret.auth_status);
    } else {
        cli_printf("Authorization Status Not Vaild");
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief This CLI function extracts the SXMAudioCAPFWOpObject
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static Value *cli_audio_get_radio_cap_status_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    SXMAudioCAPFWOpObject ret;

    UNUSED_VAR(si);

    if ((rc = sxm_audio_extract_CAP_status(&ret)) != SXM_E_OK) {
        CLI_RET_INT(rc);
    }

    if (ret.valid & SXM_AUDIO_RADIO_CAP_INOP_UPDATE) {

        if (ret.updated & SXM_AUDIO_RADIO_CAP_INOP_UPDATE)
            cli_printf("CAPFWOp Status Updated");
        else
            cli_printf("CAPFWOp Status Not Updated");

        if (ret.CAPStatus == SXM_CAPFW_INOPERABLE) {
            cli_printf("CAP is Inoperable");
        }
        else {
            cli_printf("CAP is Operable");
        }

    } else {
        cli_printf("CAPFWOp Status Not Vaild");
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief This CLI function extracts the SXMAudioAuthorizationStatusDetailedObject
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static Value *cli_audio_get_radio_auth_detailed_status_command(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;
    SXMAudioAuthorizationDetailedStatusObject ret;

    UNUSED_VAR(si);

    if ((rc = sxm_audio_extract_authorization_detailed_status(&ret)) != SXM_E_OK) {
        CLI_RET_INT(rc);
    }

    if (ret.valid & SXM_AUDIO_RADIO_AUTH_DETAILED_STATUS) {

        if (ret.updated & SXM_AUDIO_RADIO_AUTH_DETAILED_STATUS)
            cli_printf("Authorization Detailed Status Updated");
        else
            cli_printf("Authorization Detailed Status Not Updated");

        show_auth_detailed_status(&ret.auth_status_dtl);
    } else {
        cli_printf("Authorization Detailed Status Not Vaild");
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief This CLI function extracts the SXMAudioDisplayObject
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static Value *cli_audio_get_radio_display_command(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;
    SXMAudioDisplayObject ret;

    UNUSED_VAR(si);

    if ((rc = sxm_audio_extract_display(&ret)) != SXM_E_OK) {
        CLI_RET_INT(rc);
    }

    if (ret.valid & SXM_AUDIO_RADIO_DISPLAY) {

        if (ret.updated & SXM_AUDIO_RADIO_DISPLAY)
            cli_printf("Display Updated");
        else
            cli_printf("Display Not Updated");

        show_display(&ret.display);
    } else {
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

        if (ret.updated & SXM_AUDIO_RADIO_EVENT)
            cli_printf("Event Updated");
        else
            cli_printf("Event Not Updated");

        show_event(&ret.event);
    } else {
        cli_printf("Event Not Vaild");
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
static Value *cli_audio_get_radio_radio_command(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;
    SXMAudioRadioObject ret;

    UNUSED_VAR(si);

    if ((rc = sxm_audio_extract_radio(&ret)) != SXM_E_OK) {
        CLI_RET_INT(rc);
    }

    if (ret.valid & SXM_AUDIO_RADIO_RADIO) {

        if (ret.updated & SXM_AUDIO_RADIO_RADIO)
            cli_printf("Radio Updated");
        else
            cli_printf("Radio Not Updated");

        show_radio(&ret.radio);
    } else {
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

        if (ret.updated & SXM_AUDIO_RADIO_PACKAGE)
            cli_printf("Package Updated");
        else
            cli_printf("Package Not Updated");

        show_package(&ret.packageGen8);
        show_package_retrofit(&ret.package);
    } else {
        cli_printf("Package Not Vaild");
    }

    CLI_RET_INT(rc);
}


/*******************************************************************************
 *
 * Function    :  cli_audio_select_package_command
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
static Value *cli_audio_select_package_command(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;
    int command, index;
    SXMAudioPackageErrorObject packageError;

    /* get the command */
    ARG_INT(0, command_input, command);

    /* get the index */
    ARG_INT(1, index_input, index);

    rc = sxm_audio_select_package((UINT8)command, (UINT8)index, &packageError);


    CLI_RET_INT(rc);
}


/********************************************************************************/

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
    rc = sxm_audio_extract_channel_list((byte)category, &channel_list);
    if (rc == SXM_E_OK) {

        cli_printf("channel list count: %d", channel_list.count);

        for (i = 0; i < channel_list.count; i++)
            /* display the channel line up */
            cli_printf("chn num %4d, sid %4d",
                       channel_list.idsid[i].id, channel_list.idsid[i].sid);
    } else {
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
    rc = sxm_audio_extract_channel_id_list((byte)category, &channel_id_list);
    if (rc == SXM_E_OK) {

        cli_printf("channel list count: %d", channel_id_list.count);

        for (i = 0; i < channel_id_list.count; i++)
            /* display the channel line up */
            cli_printf("chn num %4d, sid %4d, cat %2d, attr %2x",
                       channel_id_list.chn[i].id, channel_id_list.chn[i].sid,
                       channel_id_list.chn[i].catid, channel_id_list.chn[i].attr);
    } else {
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
    rc = sxm_audio_extract_channel_id_name_list((byte)category, &channel_id_name_list);
    if (rc == SXM_E_OK) {

        cli_printf("channel list count: %d", channel_id_name_list.count);

        for (i = 0; i < channel_id_name_list.count; i++)
            /* display the channel line up */
            cli_printf("chn num %4d, sid %4d, cat %2d, attr %2x name %s",
                       channel_id_name_list.chn[i].id, channel_id_name_list.chn[i].sid,
                       channel_id_name_list.chn[i].catid, channel_id_name_list.chn[i].attr,
                       channel_id_name_list.chn[i].namel);
    } else {
        cli_sdk_error("channel list error", rc);
    }

    CLI_RET_INT(rc);
}


/*******************************************************************************
*
* Function    :  cli_audio_get_filtercat_command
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

static Value *cli_audio_get_filtercat_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int catId;
    SXMAudioCategoryObject catObj;
    BOOL subscribedSidOnlyFilter;

    ARG_INT(0, audio_cat_obj, catId);
    ARG_INT(1, audio_cat_filter, subscribedSidOnlyFilter);

    /* lets not request the category background image */
    catObj.background = NULL;

    if ((rc = sxm_audio_extract_category_filtered((byte)catId, &catObj,subscribedSidOnlyFilter)) == SXM_E_OK) {
        cli_printf("category retrieved successfully.");
        show_category_object(&catObj);

    } else {
        cli_sdk_error("Error getting category", rc);
    }

    CLI_RET_INT(rc);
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
    int rc = SXM_E_OK;
    int catId;
    SXMAudioCategoryObject catObj;

    ARG_INT(0, audio_cat_obj, catId);


    /* lets not request the category background image */
    catObj.background = NULL;

    if ((rc = sxm_audio_extract_category((byte)catId, &catObj)) == SXM_E_OK) {
        cli_printf("category retrieved successfully.");
        show_category_object(&catObj);

    } else {
        cli_sdk_error("Error getting category", rc);
    }

    CLI_RET_INT(rc);
}



/********************************************************************************/


/*******************************************************************************//**
 *
 * \brief This CLI function enables signal diagnostic parameters
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static Value *cli_audio_enable_diag_signal_command(CliParserDesc parserDesc, int si) {

    int rc;

    UNUSED_VAR(si);

    /* enable diagnostic signal status collection */
    rc = sxm_audio_enable_diag_signal_status();

    if (rc == SXM_E_OK)
        diagsignalstrenghdispon = 1;
    else
        cli_printf("FAILURE: Signal Enable Diagnostic Mode Command");

    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief This CLI function disableas signal diagnostic parameters
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static Value *cli_audio_disable_diag_signal_command(CliParserDesc parserDesc, int si) {

    int rc;

    UNUSED_VAR(si);

    /* disable diagnostic signal status collection */
    rc = sxm_audio_disable_diag_signal_status();
    diagsignalstrenghdispon = 0;

    if (rc != SXM_E_OK)
        cli_printf("FAILURE: Signal Disable Diagnostic Mode Command");

    CLI_RET_INT(rc);
}

/*******************************************************************************/
/*******************************************************************************/
/****************************** CUDS SECTION ***********************************/
/*******************************************************************************/
/*******************************************************************************/

static Value *cli_cuds_help_command(CliParserDesc parserDesc, int si);

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static Value *cli_cuds_status_command(CliParserDesc parserDesc, int si) {

    SXMStatus status;
    INT32 rc = sxm_cuds8_status(&status);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_cuds8_status", rc);
    }
    else {
        show_status(&status);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
*
* Function    :  cli_cuds_debug_command
*
* Description :
*
* Parameters  :
*
* Returns     :
*
* Note        :
*
********************************************************************************/
static Value *cli_cuds_debug_command(CliParserDesc parserDesc, int si) {
    int rc = 0;

    cli_parser_get_debug_level(parserDesc, si, &rc);

    rc = sxm_cuds8_set_debug(rc);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_cuds8_set_debug", rc);

    CLI_RET_INT(rc);
}

static Value *cli_cuds_get_debug_command(CliParserDesc parserDesc, int si) {
    int rc = 0;
    INT32 debugLevel;
    UNUSED_VAR(si);

    rc = sxm_cuds8_get_debug(&debugLevel);
    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_cuds8_get_debug", rc);
    }
    else {
        cli_printf("CUDS debug level = %d", debugLevel);
    }
    CLI_RET_INT(rc);
}

static Value *cli_cuds_updatestatus_command(CliParserDesc parserDesc, int si) {
    int rc = 0;
    SXMUpdateApplyStatusObject ret;

    UNUSED_VAR(si);

    rc = sxm_audio_extract_cuds_update_apply_status(&ret);
    if (rc == SXM_E_OK) {
        show_update_apply_status(&ret.apply_status);
    }
    else {
        cli_error("CUDS Module Apply Status:Extraction Failed, Error code = %d", rc);
    }

    CLI_RET_INT(rc);
}

static Prefix cli_cuds_commands[] =
{
    { "help",     cli_cuds_help_command,   "print this text" },
    { "status",   cli_cuds_status_command, "show the status of the cuds module" },
    { "debug",    cli_cuds_debug_command, "[debug].  change the debug level on the CUDS module" },
    { "getdebug",    cli_cuds_get_debug_command, "read the debug level on the CUDS module" },
    { "updatestatus", cli_cuds_updatestatus_command, "CUDS update Apply Status" },

    { NULL, NULL, NULL }
};

static Value *cli_cuds_help_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(cli_cuds_commands);
    return NULL;
}

Value *cli_cuds_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "audio cuds", si, cli_cuds_commands);
}

/*******************************************************************************/
/*******************************************************************************/
/****************************** Module Update SECTION **************************/
/*******************************************************************************/
/*******************************************************************************/

/*******************************************************************************
*
* Function    :  cli_audio_smcu_code_translate
*
* Description :  Helper function to convert file status into text.
*
********************************************************************************/
static char *cli_audio_smcu_code_translate(INT32 code) {
    char *ret = NULL;

    switch (code) {
    case SXM_E_OK:
        ret = " File good";
        break;
    case SXM_E_NOENT:
        ret = " No file provided";
        break;
    case SXM_E_INVAL:
        ret = " Invalid file type received";
        break;
    case SXM_E_UNSUPPORTED:
        ret = " File type not supported";
        break;
    case SXM_E_CORRUPT:
        ret = " File corrupt";
        break;
    case SXM_E_NOMEM:
        ret = " Failed to allocate memory";
        break;    
    case SXM_E_PIPE:
        ret = " File I/O Operation failed";
        break;
    default:
        ret = " code unknown";
        break;
    }
    return ret;
}

/*******************************************************************************
*
* Function    :  cli_audio_smcu_return_code_display
*
* Description :  Helper function to display return codes for Update Module.
*
********************************************************************************/
static void cli_audio_smcu_return_code_display(INT32 rc, SXM_AUDIO_UPDATE_VALID ret) {
    switch (rc) {
    case SXM_E_OK:
        cli_printf("Audio Update Module:Transfer complete");
        break;
    case SXM_E_STATE:
        cli_printf("Audio Update Module: Update service failed to start or already updated");
        break;
    case SXM_E_FAULT:
        cli_printf("Audio Update Module:Invalid pointer passed to the function");
        break;
    case SXM_E_PIPE:
        cli_printf("Audio Update Module:File I/O error occurred");
        cli_printf("COP File: %s", cli_audio_smcu_code_translate(ret.COPResult));
        cli_printf("CAP File: %s", cli_audio_smcu_code_translate(ret.CAPResult));
        break;
    case SXM_E_ERROR:
        cli_printf("Audio Update Module:CAP file update needed, must be included");
        break;
    case SXM_E_INVAL:
        cli_printf("Audio Update Module:Failed: File status:");
        cli_printf("COP File: %s", cli_audio_smcu_code_translate(ret.COPResult));
        cli_printf("CAP File: %s", cli_audio_smcu_code_translate(ret.CAPResult));
        break;
    default:
        cli_error("Audio Update Module: Unknown return code rc = %d", rc);
    }

}

/*******************************************************************************
*
* Function    :  cli_audio_update_module_command
*
* Description :  Send module update files to SXe to download
*
********************************************************************************/
static Value *cli_audio_update_module_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    char *pFilePath1;
    char *pFilePath2;
    SXM_AUDIO_UPDATE_VALID ret;

    /* must provide path for each file, if either input does not have a file then look for empty string */
    ARG_QSTRING(0, audio_update_module_command, pFilePath1);
    ARG_QSTRING(1, audio_update_module_command, pFilePath2);

    if (strcmp(pFilePath1, "\0") == 0) {
        pFilePath1 = NULL;
    }
    if (strcmp(pFilePath2, "\0") == 0) {
        pFilePath2 = NULL;
    }
    rc = sxm_audio_update_host_apply(pFilePath1, pFilePath2, &ret, NULL);
    cli_audio_smcu_return_code_display(rc, ret);

    CLI_RET_INT(rc);
}

/*******************************************************************************
*
* Function    :  cli_smcu_callback
*
* Description :  Example callback for Update service when Audio not running.
*
********************************************************************************/
static void cli_smcu_callback(int type, int param) {
    SXMUpdateApplyStatusObject smcuStatus;
    INT32 rc;

    /* make sure we got the right callback type */
    if ((type == SXM_AUDIO_CALLBACK_RADIO) && (param == SXM_AUDIO_RADIO_SMCU_FW_UPDATE)) {
        /* read the apply status */
        rc = sxm_audio_extract_smcu_update_apply_status(&smcuStatus);
        if (rc != SXM_E_OK) {
            cli_error("sxm_audio_extract_smcu_update_apply_status() returned %s", sxm_sdk_format_result(rc));
        }
        else {
            show_update_apply_status(&smcuStatus.apply_status);
        }
    }
    else if (type == SXM_AUDIO_CALLBACK_SMCU_DONE) {
        cli_printf("SMCU Service stopped");
    }
}

/*******************************************************************************
*
* Function    :  cli_audio_update_module_with_callback_command
*
* Description :  Send module update files to SXe to download with a specified
*                callback function. Used when Audio is not running.
*
********************************************************************************/
static Value *cli_audio_update_module_with_callback_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    char *pFilePath1;
    char *pFilePath2;
    SXM_AUDIO_UPDATE_VALID ret;

    /* must provide path for each file, if either input does not have a file then look for empty string */
    ARG_QSTRING(0, audio_update_module_command, pFilePath1);
    ARG_QSTRING(1, audio_update_module_command, pFilePath2);

    if (strcmp(pFilePath1, "\0") == 0) {
        pFilePath1 = NULL;
    }
    if (strcmp(pFilePath2, "\0") == 0) {
        pFilePath2 = NULL;
    }

    rc = sxm_audio_update_host_apply(pFilePath1, pFilePath2, &ret, cli_smcu_callback);
    cli_audio_smcu_return_code_display(rc, ret);

    CLI_RET_INT(rc);
}

/*******************************************************************************
*
* Function    :  cli_audio_update_module_status_command
*
* Description :  Read the Update Apply Status for the Update service.
*
********************************************************************************/
static Value *cli_audio_update_module_status_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    SXMUpdateApplyStatusObject ret;

    UNUSED_VAR(si);

    rc = sxm_audio_extract_smcu_update_apply_status(&ret);
    if (rc == SXM_E_OK) {
        show_update_apply_status(&ret.apply_status);
    }
    else {
        cli_error("Audio Update Module Status:Extraction Failed, Error code = %d", rc);
    }
    CLI_RET_INT(rc);

}

/*******************************************************************************
*
* Function    :  cli_audio_update_module_radio_command
*
* Description :  Read the Radio information for the Update service.
*
********************************************************************************/
static Value *cli_audio_update_module_radio_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    SXMRadio ret;

    UNUSED_VAR(si);

    rc = sxm_audio_extract_smcu_update_radio(&ret);
    if (rc == SXM_E_OK) {
        show_radio(&ret);
    }
    else {
        cli_error("Audio Update Module Status:Extraction Failed, Error code = %d", rc);
    }
    CLI_RET_INT(rc);

}

/*******************************************************************************/
/*******************************************************************************/
/****************************** HOST AUDIO PLAYBACK SECTION ********************/
/*******************************************************************************/
/*******************************************************************************/

static const char *hapOpResultText(HAP_OPERATION_RESULT result) {
    const char *ret = "";

    switch (result) {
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

        case HAP_RESULT_FAIL_SXI_ERROR:
        {
            ret = "HAP_RESULT_FAIL_SXI_ERROR";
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

static void hap_delete_audio_data(void) {
    if (NULL != hapAudioData) {
        while (hapNumAudioFiles > 0) {
            hapNumAudioFiles--;

            if (NULL != hapAudioData[hapNumAudioFiles].pData) {
                sxe_free(hapAudioData[hapNumAudioFiles].pData);
                hapAudioData[hapNumAudioFiles].pData = NULL;
            }
        }

        sxe_free(hapAudioData);
        hapAudioData = NULL;
    }
}

static int hap_show_playback_info(void) {
    // Get progress
    HAP_PLAYBACK_INFO_STRUCT info;
    int rc = sxm_hap_extract_playback_info(&info);

    if (SXM_E_OK == rc) {
        // Print state
        switch (info.playbackStatus) {
            case HAP_PLAYBACK_STOPPED:
                cli_printf("HAP: Playback state: STOPPED");
                break;
            case HAP_PLAYBACK_PLAYING:
                cli_printf("HAP: Playback state: PLAYING");
                break;
            case HAP_PLAYBACK_PAUSED:
                cli_printf("HAP: Playback state: PAUSED");
                break;
            default:
                cli_printf("HAP: Playback state: UNKNOWN");
        }

        /* print the current mode */
        cli_printf("HAP: Current Audio Mode %s", cur_audio_mode_to_string(info.curMode));

        /* Is it an AD playing  ? */
        if(AUDIO_MODE_AD_ACTIVE == info.curMode) {

            /* display the AD parameters */
            cli_printf("order:                %u", info.currentFragmentIndex);
            cli_printf("adID                  %u", info.adId);
            cli_printf("sid:                  %u", info.sid);
            cli_printf("progress              %u", info.currentProgress);
            cli_printf("durationOfTrack:      %u", info.durationOfTrack);
            cli_printf("timeFromStartOfTrack: %u", info.timeFromStartOfTrack);
            cli_printf("timeRemaining:        %u", info.timeRemaining);
            cli_printf("timeBefore:           %u", info.timeBefore);

        } else {

            /* display the alert parameters */
            cli_printf("HAP: Alert ID %u Playback progress: %03u%%",
                   info.currentFragmentIndex, info.currentProgress,
                   info.overallProgress);
        }
        
    } else {
        cli_sdk_error("sxm_hap_extract_playback_info", rc);
    }

    return rc;
}

static void handle_hap_callback(int param) {
    HAP_OPERATION_TYPE type = GET_HAP_OPERATION_TYPE(param);
    HAP_OPERATION_RESULT result = GET_HAP_OPERATION_RESULT(param);

    switch (type) {
        case HAP_OP_SERVICE_STOP:
        {
            if (HAP_RESULT_SUCCESS == result) {
                cli_printf("HAP: Service Stopped");
                if (TRUE == hapProgressReportingEnabled) {
                        hap_show_playback_info();
                 }
                
            } else {
                cli_printf("HAP: Service stop failed: %s",
                           hapOpResultText(result));
            }
        }
        break;

        case HAP_OP_PLAYBACK_START:
        {
            if (HAP_RESULT_SUCCESS == result) {
                cli_printf("HAP: Playback started");
            } else {
                cli_printf("HAP: Playback start failed: %s",
                           hapOpResultText(result));
            }
        }
        break;

        case HAP_OP_PLAYBACK_ABORT:
        {
            if (HAP_RESULT_SUCCESS == result) {
                cli_printf("HAP: Playback aborted");
            } else {
                cli_printf("HAP: Playback abort failed: %s",
                           hapOpResultText(result));
            }
        }
        break;

        case HAP_OP_PLAYBACK_PAUSE:
        {
            if (HAP_RESULT_SUCCESS == result) {
                cli_printf("HAP: Playback paused");
            } else {
                cli_printf("HAP: Playback pause failed: %s",
                           hapOpResultText(result));
            }
        }
        break;

        case HAP_OP_PLAYBACK_RESUME:
        {
            if (HAP_RESULT_SUCCESS == result) {
                cli_printf("HAP: Playback resumed");
            } else {
                cli_printf("HAP: Playback resume failed: %s",
                           hapOpResultText(result));
            }
        }
        break;

        case HAP_OP_PLAYBACK_PROGRESS:
        {
            if (HAP_RESULT_SUCCESS == result) {
                if (TRUE == hapProgressReportingEnabled) {
                    hap_show_playback_info();
                }
            } else {
                cli_printf("HAP: Playback failed: %s",
                           hapOpResultText(result));
            }
        }
        break;

        case HAP_OP_PLAYBACK_COMPLETE:
        {
            if (HAP_RESULT_SUCCESS == result) {
                cli_printf("HAP: Playback completed");
            } else {
                cli_printf("HAP: Playback failed: %s",
                           hapOpResultText(result));
            }
        }
        break;

    case HAP_OP_PLAYBACK_AD_SCHEDULE:
      {
          if (HAP_RESULT_SUCCESS == result)
          {
              cli_printf("HAP: Playback AD schedule completed");
          }
          else
          {
              cli_printf("HAP: Playback AD schedule failed: %s",
                         hapOpResultText(result));
          }
      }
      break;

      case HAP_OP_PLAYBACK_AD_SCHEDULE_CONFIRM:
         {
             if (HAP_RESULT_SUCCESS == result)
             {
                 cli_printf("HAP: Playback AD schedule module confirmation");
             }
             else
             {
                 cli_printf("HAP: Playback AD schedule module failed: %s",
                            hapOpResultText(result));
             }
         }
         break;

       case HAP_OP_PLAYBACK_AD_IMMINENT:
         {
             if (HAP_RESULT_SUCCESS == result)
             {
                 cli_printf("HAP: Playback AD Imminent");
             }
             else
             {
                 cli_printf("HAP: Playback AD Imminent failed: %s",
                            hapOpResultText(result));
             }
         }
         break;

      case HAP_OP_PLAYBACK_AD_START:
      {
          if (HAP_RESULT_SUCCESS == result)
          {
              cli_printf("HAP: Playback AD Start");
              if (TRUE == hapProgressReportingEnabled) {
                     hap_show_playback_info();
              }
          }
          else
          {
              cli_printf("HAP: Playback AD  Start failed: %s",
                         hapOpResultText(result));
          }
      }
      break;
    
      case HAP_OP_PLAYBACK_AD_CANCEL:
       {
           if (HAP_RESULT_SUCCESS == result)
           {
               cli_printf("HAP: Playback AD Cancel");
           }
           else
           {
               cli_printf("HAP: Playback AD Cancel failed: %s",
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
                            int si, HAP_AUDIO_DATA *pAudioData) {
    char *pFilePath = NULL;
    const char *pFullPath = NULL;
    char fullPathBuf[CLI_MAX_PATH + 1];
    SXM_FILE *pFile;
    size_t numDataBytes;
    int bitrate;

    ARG_UINT(0, hap_read_file, bitrate);
    pAudioData->bitrate = (byte)bitrate;
    ARG_QSTRING(1, hap_read_file, pFilePath);

    pFullPath = cli_get_file_path(&fullPathBuf[0],
                                  CLI_MAX_PATH, pFilePath);

    if (pFullPath == NULL) {
        cli_parser_error("Failed to get full file path");
        CLI_RET_ERROR(PARSE_ERROR);
    }

    // Get file size
    // Get file size
    if (sxm_fsize(pFullPath, &numDataBytes) != 0) {
        cli_parser_error("Failed to get audio file size: %s", pFullPath);
        CLI_RET_ERROR(PARSE_ERROR);
    }

    // Open file
    pFile = sxm_fopen(pFullPath, "rb");
    if (NULL == pFile) {
        cli_parser_error("Failed to open audio file: %s", pFullPath);
        CLI_RET_ERROR(PARSE_ERROR);
    }

    pAudioData->numDataBytes = (uint)numDataBytes;

    if (0 == pAudioData->numDataBytes) {
        cli_parser_error("Insufficient data size");
        sxm_fclose(pFile);
        CLI_RET_ERROR(PARSE_ERROR);
    }

    // Allocate data buffer
    pAudioData->pData = (byte*)sxe_malloc(pAudioData->numDataBytes);
    if (NULL == pAudioData->pData) {
        cli_parser_error("Failed to allocate data buffer");
        sxm_fclose(pFile);
        CLI_RET_ERROR(PARSE_ERROR);
    }

    // Read data
    if (pAudioData->numDataBytes != sxm_fread(pAudioData->pData, 1, pAudioData->numDataBytes, pFile)) {
        cli_parser_error("Failed to read data from file");
        sxe_free(pAudioData->pData);
        pAudioData->pData = NULL;
        sxm_fclose(pFile);
        CLI_RET_ERROR(PARSE_ERROR);
    }

    sxm_fclose(pFile);

    pAudioData->deepCopy = TRUE;
    pAudioData->encoderType = 0; // HAWAII

    CLI_RET_INT(SXM_E_OK);
}

static Value *hap_help_command(CliParserDesc parserDesc, int si);

static Value *hap_load_command(CliParserDesc parserDesc, int si) {
    Value *pRetVal;
    byte idx = 0;
    int rc = SXM_E_OK;
    HAP_ALERT_ID alertId = HAP_ALERT_ID_INVALID;

    ARG_UINT(0, hap_load, hapNumAudioFiles);

    // Allocate audio data entries array
    hapAudioData = (HAP_AUDIO_DATA*)sxe_calloc(hapNumAudioFiles, sizeof(HAP_AUDIO_DATA));
    if (NULL == hapAudioData) {
        cli_parser_error("Failed to allocate memory for %u audio data entries",
                         hapNumAudioFiles);
        CLI_RET_ERROR(PARSE_ERROR);
    }

    ++si;

    // Read files
    while (idx < hapNumAudioFiles) {
        pRetVal = hap_read_file(parserDesc, si, &hapAudioData[idx]);
        if (CLI_VAL_IS_ERROR(pRetVal)) {
            hap_delete_audio_data();
            return pRetVal;
        }

        si += 2;
        ++idx;
    }

    alertId = sxm_hap_load_audio_data(hapAudioData, (byte)hapNumAudioFiles, &rc);
    if (SXM_E_OK == rc) {
        cli_printf("HAP: Loaded Alert ID: %d", alertId);
    } else {
        cli_sdk_error("sxm_hap_load_audio_data", rc);
    }

    hap_delete_audio_data();

    CLI_RET_INT(rc);
}

static Value *hap_release_command(CliParserDesc parserDesc, int si) {
    int alertId;
    int rc = SXM_E_OK;

    ARG_INT(0, hap_release, alertId);

    rc = sxm_hap_release_audio_data((HAP_ALERT_ID)alertId);
    if (SXM_E_OK != rc) {
        cli_sdk_error("sxm_hap_release_audio_data", rc);
    }

    CLI_RET_INT(rc);
}

static Value *hap_start_command(CliParserDesc parserDesc, int si) {
    Value *pRetVal;
    byte idx = 0;
    int rc = SXM_E_OK;

    if (TRUE == sxm_hap_is_playback_in_progress()) {
        cli_printf("ERROR: HAP Playback is currently in progress");
        CLI_RET_ERROR(PARSE_E_CALL);
    }

    ARG_UINT(0, hap_start, hapNumAudioFiles);

    // Allocate audio data entries array
    hapAudioData = (HAP_AUDIO_DATA*)sxe_calloc(hapNumAudioFiles, sizeof(HAP_AUDIO_DATA));
    if (NULL == hapAudioData) {
        cli_parser_error("Failed to allocate memory for %u audio data entries",
                         hapNumAudioFiles);
        CLI_RET_ERROR(PARSE_ERROR);
    }

    si++;

    // Read files
    while (idx < hapNumAudioFiles) {
        pRetVal = hap_read_file(parserDesc, si, &hapAudioData[idx]);
        if (CLI_VAL_IS_ERROR(pRetVal)) {
            hap_delete_audio_data();
            return pRetVal;
        }

        si += 2;
        ++idx;
    }

    rc = sxm_hap_start_playback(hapAudioData, (byte)hapNumAudioFiles);
    if (SXM_E_OK != rc) {
        cli_sdk_error("sxm_hap_start_playback", rc);
    }

    hap_delete_audio_data();

    CLI_RET_INT(rc);
}

static Value *hap_start_id_command(CliParserDesc parserDesc, int si) {
    int alertId;
    int rc = SXM_E_OK;

    ARG_INT(0, hap_start_id, alertId);

    rc = sxm_hap_start_playback_by_id((HAP_ALERT_ID)alertId);
    if (SXM_E_OK != rc) {
        cli_sdk_error("sxm_hap_start_playback_by_id", rc);
    }

    CLI_RET_INT(rc);
}

static Value *hap_abort_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    rc = sxm_hap_abort_playback();
    if (SXM_E_OK != rc) {
        cli_sdk_error("sxm_hap_abort_playback", rc);
    }

    CLI_RET_INT(rc);
}

static Value *hap_pause_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    rc = sxm_hap_pause_playback();
    if (SXM_E_OK != rc) {
        cli_sdk_error("sxm_hap_pause_playback", rc);
    }

    CLI_RET_INT(rc);
}

static Value *hap_resume_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    rc = sxm_hap_resume_playback();
    if (SXM_E_OK != rc) {
        cli_sdk_error("sxm_hap_resume_playback", rc);
    }

    CLI_RET_INT(rc);
}

static Value *hap_extract_command(CliParserDesc parserDesc, int si) {
    int rc = hap_show_playback_info();

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    CLI_RET_INT(rc);
}

static Value *hap_callback_command(CliParserDesc parserDesc, int si) {
    char *action;
    int rc = SXM_E_OK;

    // Get mandatory argument
    ARG_WORD(0, hap_progress, action);

    // Check action argument
    if (0 == strcmp("enable", action)) {
        rc = sxm_hap_application_callback_enable(TRUE);
    } else if (0 == strcmp("disable", action)) {
        rc = sxm_hap_application_callback_enable(FALSE);
    } else {
        cli_parser_error("Invalid action argument");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if (SXM_E_OK != rc) {
        cli_sdk_error("sxm_hap_application_callback_enable", rc);
    }

    CLI_RET_INT(rc);
}

static Value *hap_progress_command(CliParserDesc parserDesc, int si) {
    char *action;

    // Get mandatory argument
    ARG_WORD(0, hap_progress, action);

    // Check action argument
    if (0 == strcmp("enable", action)) {
        hapProgressReportingEnabled = TRUE;
    } else if (0 == strcmp("disable", action)) {
        hapProgressReportingEnabled = FALSE;
    } else {
        cli_parser_error("Invalid action argument");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    CLI_RET_INT(SXM_E_OK);
}

static Value *hap_volume_command(CliParserDesc parserDesc, int si) {
    int volume;
    int rc = SXM_E_OK;

    // Get mandatory argument
    ARG_INT(0, hap_volume, volume);

    rc = sxm_hap_set_volume_adjustment((INT8)volume);
    if (SXM_E_OK != rc) {
        cli_sdk_error("sxm_hap_set_volume_adjustment", rc);
    }

    CLI_RET_INT(rc);
}

static Value *hap_load_ad_command(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;
    UINT32 order;
    UINT32 adId;
    UINT32 bitrate;
    char *pFilePath = NULL;
    size_t numDataBytes;
    const char *pFullPath = NULL;
    char fullPathBuf[CLI_MAX_PATH + 1];
    SXM_FILE *pFile;
    HAP_AUDIO_AD_DATA hapAudioAdData;

    /* get the order, adId, bitrate, and file path */
    ARG_UINT(0, hap_ad_order, order);
    ARG_UINT(1, hap_ad_adId, adId);
    ARG_UINT(2, hap_ad_bitrate, bitrate);
    ARG_QSTRING(3, hap_ad_filepath, pFilePath);

    /* save the order to play the AD in the sequence */
    hapAudioAdData.order = (UINT8) order;

    /* save the AD id which is an identification/handle for the AD */
    hapAudioAdData.adId = adId;

    /* for now default the encoder type to HAWAII */
    hapAudioAdData.encoderType = 0;

    /*  save the audio AD bitrate */
    hapAudioAdData.bitrate = (byte) bitrate; 

    /* for now default the volume level */
    hapAudioAdData.volAdj = 0;

    /* get the audio AD ile path */
    pFullPath = cli_get_file_path(&fullPathBuf[0],
                                  CLI_MAX_PATH, pFilePath);

    if (pFullPath == NULL) {
        cli_parser_error("Failed to get full file path");
        CLI_RET_ERROR(PARSE_ERROR);
    }

    /* get the audio AD file size */
    if (sxm_fsize(pFullPath, &numDataBytes) != 0) {
        cli_parser_error("Failed to get audio AD file size: %s", pFullPath);
        CLI_RET_ERROR(PARSE_ERROR);
    }

    /* lets open the audio AD file */
    pFile = sxm_fopen(pFullPath, "rb");
    if (NULL == pFile) {
        cli_parser_error("Failed to open audio AD file: %s", pFullPath);
        CLI_RET_ERROR(PARSE_ERROR);
    }

    /* save the number of byes in the data file */
    hapAudioAdData.numDataBytes = (uint)numDataBytes;

    if (0 == hapAudioAdData.numDataBytes) {
        cli_parser_error("Insufficient data size");
        sxm_fclose(pFile);
        CLI_RET_ERROR(PARSE_ERROR);
    }

    /* allocate the memory to read the file data */
    hapAudioAdData.pData = (byte*)sxe_malloc(hapAudioAdData.numDataBytes);

    /* Was the memory allocated successfully ? */
    if (NULL == hapAudioAdData.pData) {
        cli_parser_error("Failed to allocate data buffer");
        sxm_fclose(pFile);
        CLI_RET_ERROR(PARSE_ERROR);
    }

    // Read data
    if (hapAudioAdData.numDataBytes != sxm_fread((byte *) hapAudioAdData.pData, 1, hapAudioAdData.numDataBytes, pFile)) {
        cli_parser_error("Failed to read data from file");
        sxe_free((byte *) hapAudioAdData.pData);
        sxm_fclose(pFile);
        CLI_RET_ERROR(PARSE_ERROR);
    }

    /* Done reading the audio AD data to memory */
    sxm_fclose(pFile);
    
    /* lets load the ad into the module */
    rc = sxm_hap_load_audio_ad_data(&hapAudioAdData);
    
    if (SXM_E_OK == rc) {
        cli_printf("HAP: Loaded Ad, order: %d AdId: %d", order, adId);
    } else {
        cli_sdk_error("sxm_hap_load_audio_ad_data", rc);
    }

    CLI_RET_INT(rc);
}


static Value *hap_sch_ad_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;

     UNUSED_VAR(parserDesc);
     UNUSED_VAR(si);

    rc = sxm_hap_schedule_audio_ad_playback();
    if (SXM_E_OK != rc) {
        cli_sdk_error("sxm_hap_schedule_audio_ad_playback", rc);
    }

    CLI_RET_INT(rc);
}


static Value *hap_cancel_ad_command(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;
 
     UNUSED_VAR(parserDesc);
     UNUSED_VAR(si);

    rc = sxm_hap_cancel_audio_ad_playback();
    if (SXM_E_OK != rc) {
        cli_sdk_error("sxm_hap_cancel_audio_ad_playback", rc);
    }

    CLI_RET_INT(rc);
}

static Prefix hap_commands[] =
{
    {"help",     hap_help_command,     "                                          print this text"},
    {"load",     hap_load_command,     "[numFiles] [[bitrate] \"[file path]\"] ...  load audio data from file(s)"},
    {"release",  hap_release_command,  "[Alert ID]                                release loaded audio data"},
    {"start",    hap_start_command,    "[numFiles] [[bitrate] \"[file path]\"] ...  start host playback from file(s)"},
    {"start_id", hap_start_id_command, "[Alert ID]                                start host playback by Alert ID"},
    {"abort",    hap_abort_command,    "                                          abort ongoing host playback"},
    {"pause",    hap_pause_command,    "                                          pause ongoing host playback"},
    {"resume",   hap_resume_command,   "                                          resume paused host playback"},
    {"extract",  hap_extract_command,  "                                          extract playback info"},
    {"callback", hap_callback_command, "['enable'|'disable']                      enable|disable HAP callback"},
    {"progress", hap_progress_command, "['enable'|'disable']                      enable|disable progress reporting"},
    {"volume",   hap_volume_command,   "[volume adjustment (-20 to 20 Db)]        set playback volume adjustment"},
    {"loadAd",   hap_load_ad_command,  "[order] [[AdId] [bitrate]\"[file path]\"] load audio AD data from file(s)"},
    {"schAd",    hap_sch_ad_command,   "                                          Schedule an AD to be played"},
    {"canAd",    hap_cancel_ad_command,"                                          Cancel an AD to be played"},

    {NULL, NULL, NULL}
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


/*******************************************************************************/
/*******************************************************************************/
/****************************** AUDIO TUNING SECTION ***************************/
/*******************************************************************************/
/*******************************************************************************/


/********************************************************************/
/***********************      AMT Command Section    *****************/
/********************************************************************/
static const char * cur_audio_mode_to_string(uint curAudioMode) {

    switch (curAudioMode) {
        CASE_CONST_STR(AUDIO_MODE_INDETERMINATE);
        CASE_CONST_STR(AUDIO_MODE_LIVE_AUDIO_ACTIVE);
        CASE_CONST_STR(AUDIO_MODE_IR_ACTIVE);
        CASE_CONST_STR(AUDIO_MODE_SF_ACTIVE);
        CASE_CONST_STR(AUDIO_MODE_TM_ACTIVE);
        CASE_CONST_STR(AUDIO_MODE_TS_ACTIVE);
        CASE_CONST_STR(AUDIO_MODE_CS_ACTIVE);
        CASE_CONST_STR(AUDIO_MODE_ALERT_ACTIVE);
        CASE_CONST_STR(AUDIO_MODE_TONE_ACTIVE);
        CASE_CONST_STR(AUDIO_MODE_AD_ACTIVE);
        default:
            break;
    }

    return "Unexpected audio mode!";
}
/*******************************************************************************//**
 *
 * \brief Show the current Audio Mode.
 *
 ********************************************************************************/
static Value *amt_show_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    CURRENT_AUDIO_MODE curAudioMode;
    BOOL isFound;

    UNUSED_VAR(si);

    isFound = sxm_audio_mode_tracker_get_active_mode(&curAudioMode);
    if (isFound == TRUE) {
        cli_printf("AMT: Current Audio Mode %s", cur_audio_mode_to_string(curAudioMode));
    } else {
        cli_printf("AMT: Unable to get current audio mode");
    }
    CLI_RET_INT(rc);
}

static Value *help_amt_command(CliParserDesc parserDesc, int si);

/* used for audio mode tracker help sub menu */
static Prefix amt_commands[] = {
    { "show", amt_show_command, "show current audio mode" },
    { "help", help_amt_command, "print this text" },
    { NULL, NULL, NULL }
};

/*******************************************************************************//**
 *
 * \brief Execute Audio Mode Tracker commands.
 *
 ********************************************************************************/
static Value *amt_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "amt", si, amt_commands);
}

/*******************************************************************************//**
 *
 * \brief Display Audio Mode Tracker commands and brief descriptions.
 *
 ********************************************************************************/
static Value *help_amt_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(amt_commands);
    return NULL;
}

/*******************************************************************************/
/*******************************************************************************/
/****************************** INSTANT REPLAY SECTION **************************/
/*******************************************************************************/
/*******************************************************************************/



/********************************************************************/
/***********************      IR Command Section    *****************/
/********************************************************************/
static const char * audio_ir_req_status_to_string(IR_REQ_STATUS status) {

    switch (status) {
        CASE_CONST_STR(IR_REQ_SUCCESS);
        CASE_CONST_STR(IR_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM);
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
        CASE_CONST_STR(IR_LIVE_FAIL);
        CASE_CONST_STR(IR_LIVE_SUCCESS);
        CASE_CONST_STR(IR_PLAY_FAIL);
        CASE_CONST_STR(IR_PLAY_SUCCESS);
        CASE_CONST_STR(IR_PAUSE_FAIL);
        CASE_CONST_STR(IR_PAUSE_SUCCESS);
        CASE_CONST_STR(IR_NEXT_FAIL);
        CASE_CONST_STR(IR_NEXT_SUCCESS);
        CASE_CONST_STR(IR_PREV_FAIL);
        CASE_CONST_STR(IR_PREV_SUCCESS);
        CASE_CONST_STR(IR_JUMP_TO_START_FAIL);
        CASE_CONST_STR(IR_JUMP_TO_START_SUCCESS);
        CASE_CONST_STR(IR_JUMP_TO_PLAYBACK_ID_FAIL);
        CASE_CONST_STR(IR_JUMP_TO_PLAYBACK_ID_SUCCESS);
        CASE_CONST_STR(IR_JUMP_TO_TIME_OFFSET_FAIL);
        CASE_CONST_STR(IR_JUMP_TO_TIME_OFFSET_SUCCESS);
        CASE_CONST_STR(IR_JUMP_NEXT_RESUME_FAIL);
        CASE_CONST_STR(IR_JUMP_NEXT_RESUME_SUCCESS);
        CASE_CONST_STR(IR_JUMP_PREV_RESUME_FAIL);
        CASE_CONST_STR(IR_JUMP_PREV_RESUME_SUCCESS);
        CASE_CONST_STR(IR_JUMP_TO_START_RESUME_FAIL);
        CASE_CONST_STR(IR_JUMP_TO_START_RESUME_SUCCESS);
        CASE_CONST_STR(IR_JUMP_TO_PLAYBACK_ID_RESUME_FAIL);
        CASE_CONST_STR(IR_JUMP_TO_PLAYBACK_ID_RESUME_SUCCESS);
        CASE_CONST_STR(IR_JUMP_TO_TIME_OFFSET_RESUME_FAIL);
        CASE_CONST_STR(IR_JUMP_TO_TIME_OFFSET_RESUME_SUCCESS);
        CASE_CONST_STR(IR_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
        CASE_CONST_STR(IR_JUMP_TO_MREF_RESUME_FAIL);
        CASE_CONST_STR(IR_JUMP_TO_MREF_RESUME_SUCCESS);
        default:
            break;
    }

    return "Unexpected ir callback detail!";
}

/*******************************************************************************
*
* \brief  Convert IR error codes into readable text.
*
*******************************************************************************/
#if 0
static const char * audio_ir_callback_module_detail_to_string(uint detail) {

    switch (detail) {
        CASE_CONST_STR(CTRL_OUT_OF_RANGE);
        CASE_CONST_STR(CTRL_INVALID_FOR_CUR_AUDIO_SERVICE);
        CASE_CONST_STR(AUDIO_PLAYBACK_IS_PAUSE);
        CASE_CONST_STR(AUDIO_PLAYBACK_IN_PROGRESS);
        CASE_CONST_STR(AUDIO_ALREADY_PLAYED_FROM_START);
        CASE_CONST_STR(AUDIO_ALREADY_PLAYED_FROM_LIVE);
        CASE_CONST_STR(JUMP_TO_TIME_OFFSET_0_IGNORED);
        default:
            break;
    }

    return "Unexpected ir callback detail!";
}
#endif

/*******************************************************************************
*
* \brief  Issue a command to the Instant Replay service to return to Live mode.
*
*******************************************************************************/
static Value *ir_req_live(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    rc = sxm_ir_issue_op_req_wbmd(IR_LIVE, 0, 0);
    if (rc == IR_REQ_SUCCESS) {
        cli_printf("IR: LIVE request good.");
    } else {
        cli_printf("IR request failed: Error: %s", audio_ir_req_status_to_string((IR_REQ_STATUS)rc));
    }
    CLI_RET_INT(rc);

}

/*******************************************************************************
*
* \brief  Issue a command to the Instant Replay service to resume play if paused.
*
*******************************************************************************/
static Value *ir_req_play(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    rc = sxm_ir_issue_op_req_wbmd(IR_PLAY, 0, 0);
    if (rc == IR_REQ_SUCCESS) {
        cli_printf("IR: PLAY request good.");
    } else {
        cli_printf("IR request failed: Error: %s", audio_ir_req_status_to_string((IR_REQ_STATUS)rc));
    }
    CLI_RET_INT(rc);

}

/*******************************************************************************
*
* \brief  Issue a command to the Instant Replay service to pause play back.
*
*******************************************************************************/
static Value *ir_req_pause(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    rc = sxm_ir_issue_op_req_wbmd(IR_PAUSE, 0, 0);
    if (rc == IR_REQ_SUCCESS) {
        cli_printf("IR: PAUSE request good.");
    } else {
        cli_printf("IR request failed: Error: %s", audio_ir_req_status_to_string((IR_REQ_STATUS)rc));
    }
    CLI_RET_INT(rc);

}

/*******************************************************************************
*
* \brief  Issue a command to the Instant Replay service to jump to the next cut
* and pause playback.
*
*******************************************************************************/
static Value *ir_req_next(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    rc = sxm_ir_issue_op_req_wbmd(IR_NEXT, 0, 0);
    if (rc == IR_REQ_SUCCESS) {
        cli_printf("IR: NEXT request good.");
    } else {
        cli_printf("IR request failed: Error: %s", audio_ir_req_status_to_string((IR_REQ_STATUS)rc));
    }
    CLI_RET_INT(rc);

}

/*******************************************************************************
*
* \brief  Issue a command to the Instant Replay service to jump to the start
* of the replay buffer and pause playback.
*
*******************************************************************************/
static Value *ir_req_start(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    rc = sxm_ir_issue_op_req_wbmd(IR_JUMP_TO_START, 0, 0);
    if (rc == IR_REQ_SUCCESS) {
        cli_printf("IR: START request good.");
    } else {
        cli_printf("IR request failed: Error: %s", audio_ir_req_status_to_string((IR_REQ_STATUS)rc));
    }
    CLI_RET_INT(rc);

}

/*******************************************************************************
*
* \brief  Issue a command to the Instant Replay service to jump to the previous
* cut and pause playback.
*
*******************************************************************************/
static Value *ir_req_prev(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    rc = sxm_ir_issue_op_req_wbmd(IR_PREV, 0, 0);
    if (rc == IR_REQ_SUCCESS) {
        cli_printf("IR: PREV request good.");
    } else {
        cli_printf("IR request failed: Error: %s", audio_ir_req_status_to_string((IR_REQ_STATUS)rc));
    }
    CLI_RET_INT(rc);

}

/*******************************************************************************
*
* \brief  Issue a command to the Instant Replay service to set the play point at
* the given time offset (in +/- seconds) and pause. If the new play point would
* be before the start of the stored playback content then jump to the start of
* the stored content. If the new play point would be after the end of the stored
* content then treat this as a Live command and perform the appropriate processing
* for the current audio service. The Host implements a Live command by using the
* Jump To Time Offset command with a large, positive time offset (e.g., 32767).
*
*******************************************************************************/
static Value *ir_req_toff(CliParserDesc parserDesc, int si) {
    int rc;
    int toff;

    ARG_INT(0, timeOffset, toff);

    rc = sxm_ir_issue_op_req_wbmd(IR_JUMP_TO_TIME_OFFSET, (INT16)toff, 0);
    if (rc == IR_REQ_SUCCESS) {
        cli_printf("IR: PREV request good.");
    } else {
        cli_printf("IR request failed: Error: %s", audio_ir_req_status_to_string((IR_REQ_STATUS)rc));
    }
    CLI_RET_INT(rc);

}

/*******************************************************************************
*
* \brief  Issue a command to the Instant Replay service to jump to the next cut
* and resume playback.
*
*******************************************************************************/
static Value *ir_req_next_res(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    rc = sxm_ir_issue_op_req_wbmd(IR_JUMP_NEXT_RESUME, 0, 0);
    if (rc == IR_REQ_SUCCESS) {
        cli_printf("IR: NEXT RESUME request good.");
    } else {
        cli_printf("IR request failed: Error: %s", audio_ir_req_status_to_string((IR_REQ_STATUS)rc));
    }
    CLI_RET_INT(rc);

}

/*******************************************************************************
*
* \brief  Issue a command to the Instant Replay service to jump to the previous
* cut and resume playback.
*
*******************************************************************************/
static Value *ir_req_prev_res(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    rc = sxm_ir_issue_op_req_wbmd(IR_JUMP_PREV_RESUME, 0, 0);
    if (rc == IR_REQ_SUCCESS) {
        cli_printf("IR: PREV RESUME request good.");
    } else {
        cli_printf("IR request failed: Error: %s", audio_ir_req_status_to_string((IR_REQ_STATUS)rc));
    }
    CLI_RET_INT(rc);

}

/*******************************************************************************
*
* \brief  Issue a command to the Instant Replay service to jump to the start
* of the replay buffer and resume playback.
*
*******************************************************************************/
static Value *ir_req_start_res(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    rc = sxm_ir_issue_op_req_wbmd(IR_JUMP_TO_START_RESUME, 0, 0);
    if (rc == IR_REQ_SUCCESS) {
        cli_printf("IR: START RESUME request good.");
    } else {
        cli_printf("IR request failed: Error: %s", audio_ir_req_status_to_string((IR_REQ_STATUS)rc));
    }
    CLI_RET_INT(rc);

}

/*******************************************************************************
*
* \brief  Issue a command to the Instant Replay service to set the play point at
* the given time offset (in +/- seconds) and play. If the new play point would
* be before the start of the stored playback content then jump to the start of
* the stored content. If the new play point would be after the end of the stored
* content then treat this as a Live command and perform the appropriate processing
* for the current audio service. The Host implements a Live command by using the
* Jump To Time Offset command with a large, positive time offset (e.g., 32767).
*
*******************************************************************************/
static Value *ir_req_toff_res(CliParserDesc parserDesc, int si) {
    int rc;
    int toff;

    ARG_INT(0, timeOffset, toff);

    rc = sxm_ir_issue_op_req_wbmd(IR_JUMP_TO_TIME_OFFSET_RESUME, (INT16)toff, 0);
    if (rc == IR_REQ_SUCCESS) {
        cli_printf("IR: PREV request good.");
    } else {
        cli_printf("IR request failed: Error: %s", audio_ir_req_status_to_string((IR_REQ_STATUS)rc));
    }
    CLI_RET_INT(rc);

}

/*******************************************************************************
*
* \brief  Issue a command to the Instant Replay service to set the play point at
* the start of the cut for the given mref.
*
*******************************************************************************/
static Value *ir_req_mref_res(CliParserDesc parserDesc, int si) {
    int rc;
    int mref;

    ARG_INT(0, mrefValue, mref);

    rc = sxm_ir_issue_op_req_wbmd(IR_JUMP_TO_MREF_RESUME, 0, (UINT32)mref);
    if (rc == IR_REQ_SUCCESS) {
        cli_printf("IR: PREV request good.");
    } else {
        cli_printf("IR request failed: Error: %s", audio_ir_req_status_to_string((IR_REQ_STATUS)rc));
    }
    CLI_RET_INT(rc);

}

static Value *help_ir_req_command(CliParserDesc parserDesc, int si);

/* used for ir help sub menu */
static Prefix ir_req_commands[] = {
    { "live", ir_req_live, "exit IR and return to Live on last SID selected" },
    { "play", ir_req_play, "enter IR if needed and start/resume playback from the play point" },
    { "pause", ir_req_pause, "pause playback at the playpoint" },
    { "next", ir_req_next, "jump to the next track boundary or return to Live mode if there is no next track and pause" },
    { "prev", ir_req_prev, "enter IR if needed and jump to the previous track boundary and pause" },
    { "start", ir_req_start, "enter IR if needed and jump to the start of the play back buffer and pause" },
    { "toff", ir_req_toff, "jump to the time offset (in +/- seconds) and pause" },
    { "nextres", ir_req_next_res, "jump to the next track boundary or return to Live mode if there is no next track and resume play" },
    { "prevres", ir_req_prev_res, "enter IR if needed and jump to the previous track boundary and resume play" },
    { "startres", ir_req_start_res, "enter IR if needed and jump to the start of the play back buffer and resume play" },
    { "toffres", ir_req_toff_res, "jump to the time offset (in +/- seconds) and resume play" },
    { "mrefres", ir_req_mref_res, "jump to the start of the selected cut mref and resume play" },
    { "help", help_ir_req_command, "print this text" },
    { NULL, NULL, NULL }
};

/*******************************************************************************//**
 *
 * \brief Display Instant Replay commands and brief descriptions.
 *
 ********************************************************************************/
static Value *help_ir_req_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(ir_req_commands);
    return NULL;
}

/*******************************************************************************//**
 *
 * \brief Process Instant Replay Request commands.
 *
 ********************************************************************************/
static Value *ir_req_cmd(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "req", si, ir_req_commands);

}

/*******************************************************************************//**
 *
 * \brief Enable IR callbacks.
 *
 ********************************************************************************/
#if 0
static Value *ir_callback_on_cmd(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;

    UNUSED_VAR(si);
    sxm_ir_application_callback_enable(TRUE);
    cli_printf("IR service callback turned on");
    CLI_RET_INT(rc);
}
#endif

/*******************************************************************************//**
 *
 * \brief Disable IR callbacks. IR service continues to run.
 *
 ********************************************************************************/
static Value *ir_callback_off_cmd(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;

    UNUSED_VAR(si);
    sxm_ir_application_callback_enable(FALSE);
    cli_printf("IR service callback turned off");
    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief Display navigable items in IR list. Order is oldest to newest.
 *
 ********************************************************************************/
static Value *audio_display_ir_list(CliParserDesc parserDesc, int si) {
    UINT16 actCount = 0;
    UINT16 i;
    uint irListEntryCount = sxm_ir_get_list_entry_count();
    int rc = SXM_E_OK;
    IR_STORED_TRACK_INFO_STRUCT *pEntry = NULL;
    UINT16 sid;
    UNUSED_VAR(si);
    cli_printf(" ");
    cli_printf("===============IR Channel Entry List=============");
    cli_printf("Number of Entries = %d", irListEntryCount);

    if (irListEntryCount > 0) {
        if ((pEntry = (IR_STORED_TRACK_INFO_STRUCT *)sxe_malloc(sizeof(IR_STORED_TRACK_INFO_STRUCT) * irListEntryCount)) != NULL) {
            rc = sxm_ir_extract_ir_list(pEntry, (UINT16)irListEntryCount, &actCount);
            if ((rc == SXM_E_OK) || (rc == SXM_E_RESOURCE)) {
                if (actCount != 0) {
                    for (i = 0; i < actCount; i++) {
                        cli_printf("Entry #%d, Channel %d", i + 1, pEntry[i].chNum);

                        show_cut_object(&pEntry[i].wbmdCutInfo);
                        show_seg_object(&pEntry[i].wbmdSegInfo);
                        show_pg_object(&pEntry[i].wbmdProgInfo);

                        show_track_id_status(&pEntry[i].ris);

                        if (sxm_wbmd_ch_entry_extract_sid_value(pEntry[i].chNum, &sid) == SXM_E_OK) {
                            show_pad(sid, &pEntry[i].rp);
                        } else {
                            cli_printf("Error: Unable to get sid value for channel %d", pEntry[i].chNum);
                        }
                    }
                }
                /* if only partial list displayed then show error message */
                if (rc == SXM_E_RESOURCE) {
                    cli_printf("Error: Insufficient size allocated for number of items in list.");
                }
            }
            sxe_free(pEntry);
        } else {
            cli_printf("Internal error! Unable to allocate memory for list.");
        }
    } else {
        cli_printf("Error: No items found");
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief Display IR Channel information.
 *
 ********************************************************************************/
static Value *audio_display_ir_ch(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    SXMChannel channel;
    UINT16 sid;

    UNUSED_VAR(si);

    memset(&channel, 0, sizeof(SXMChannel));
    rc = sxm_ir_extract_ir_channel(&channel);
    if (rc == SXM_E_OK) {
        sxm_wbmd_ch_entry_extract_sid_value(channel.id, &sid);
        show_channel(sid, &channel);
    } else {
        cli_error("Channel extraction error %d", rc);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief Turn off Display IR Playing information.
 *
 ********************************************************************************/
static Value *audio_display_ir_ldispoff(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;

    UNUSED_VAR(si);

    irplayinfodispon = 0;
    cli_printf("IR Playback Information will not be displayed.");
    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief Turn on Display IR Playing information.
 *
 ********************************************************************************/
static Value *audio_display_ir_ldispon(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;

    UNUSED_VAR(si);

    irplayinfodispon = 1;
    cli_printf("IR Playback Information will be displayed.");

    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief Turn off Display IR Callback information.
 *
 ********************************************************************************/
static Value *audio_display_ir_pbdispoff(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;

    UNUSED_VAR(si);

    ircallbackdispon = 0;
    cli_printf("IR Callback Information will not be displayed.");

    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief Turn on Display IR Callback information.
 *
 ********************************************************************************/
static Value *audio_display_ir_pbdispon(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;

    UNUSED_VAR(si);

    ircallbackdispon = 1;
    cli_printf("IR Callback Information will be displayed.");

    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief Display IR Playback information.
 *
 ********************************************************************************/
static Value *audio_display_ir_pb(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    IR_CUR_PLAYBACK_PROGRESS_INFO_STRUCT pbInfo;
    UNUSED_VAR(si);

    rc = sxm_ir_extract_cur_playback_progress_info(&pbInfo);
    if (rc == SXM_E_OK) {
        switch (pbInfo.r.state) {
        case NO_AUDIO_SELECTED:
            cli_printf("IR Playback Info: state = NO_AUDIO_SELECTED");
            break;
        case PLAYING_FROM_LIVE_POINT:
            cli_printf("IR Playback Info: state = PLAYING_FROM_LIVE_POINT");
            break;
        case PLAYING_FROM_STORED_AUDIO:
            cli_printf("IR Playback Info: state = PLAYING_FROM_STORED_AUDIO");
            break;
        case PAUSED:
            cli_printf("IR Playback Info: state = PAUSED");
            break;
        }
        cli_printf("IR Playback Info: duration = %d", pbInfo.r.duration);
        cli_printf("IR Playback Info: timeb = %d", pbInfo.r.timeb);
        cli_printf("IR Playback Info: timer = %d", pbInfo.r.timer);
        cli_printf("IR Playback Info: times = %d", pbInfo.r.times);
        cli_printf("IR Playback Info: tracks = %d", pbInfo.r.tracks);
    }
    else {
        cli_error("IR Playback Info: Invalid Return %d", rc);
    }
    CLI_RET_INT(rc);
}

static Value *help_ir_command(CliParserDesc parserDesc, int si);

/* used for ir help sub menu */
static Prefix ir_commands[] = {
    { "cboff", ir_callback_off_cmd, "turn off ir application level callbacks" },
    { "cbon", ir_callback_off_cmd, "turn on ir application level callbacks" },
    { "ldispoff", audio_display_ir_ldispoff, "don't display ir buffer contents every time content changes" },
    { "ldispon", audio_display_ir_ldispon, "display ir buffer contents every time content changes" },
    { "pbdispoff", audio_display_ir_pbdispoff, "don't display ir playback progress info" },
    { "pbdispon", audio_display_ir_pbdispon, "display ir playback progress info" },
    { "req", ir_req_cmd, "issue request [live][play][pause][next][prev][toff][nres][mref]" },
    { "show", audio_display_ir_list, "display ir buffer contents" },
    { "showch", audio_display_ir_ch, "display ir channel contents" },
    { "showpb", audio_display_ir_pb, "display ir playback info contents" },
    { "help", help_ir_command, "print this text" },
    { NULL, NULL, NULL }
};

/*******************************************************************************//**
 *
 * \brief Display Instant Replay commands and brief descriptions.
 *
 ********************************************************************************/
static Value *help_ir_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(ir_commands);
    return NULL;
}

/*******************************************************************************//**
 *
 * \brief Process Instant Replay commands.
 *
 ********************************************************************************/
static Value *ir_command(CliParserDesc parserDesc, int si) {

    return cli_parser_dispatch(parserDesc, "ir", si, ir_commands);
}

/*******************************************************************************/
/*******************************************************************************/
/****************************** TUNE MIX SECTION ********************************/
/*******************************************************************************/
/*******************************************************************************/

static const char * audio_tm_callback_detail_to_string(uint detail) {

    switch (detail) {
        CASE_CONST_STR(TM_DETAIL_NONE);
        CASE_CONST_STR(TM_CH_DEFINE_FAIL);
        CASE_CONST_STR(TM_CH_DEFINE_SUCCESS);
        CASE_CONST_STR(TM_CH_UNDEFINE_FAIL);
        CASE_CONST_STR(TM_CH_UNDEFINE_SUCCESS);
        CASE_CONST_STR(TM_FAIL_SXI_TIMEOUT);
        CASE_CONST_STR(TM_REQ_FAIL_NOT_IN_TM_MODE);
        CASE_CONST_STR(TM_CHANNEL_SELECT_FAIL);
        CASE_CONST_STR(TM_CHANNEL_SELECT_SUCCESS);
        CASE_CONST_STR(TM_PLAY_FAIL);
        CASE_CONST_STR(TM_PLAY_SUCCESS);
        CASE_CONST_STR(TM_LIVE_FAIL);
        CASE_CONST_STR(TM_LIVE_SUCCESS);
        CASE_CONST_STR(TM_PAUSE_FAIL);
        CASE_CONST_STR(TM_PAUSE_SUCCESS);
        CASE_CONST_STR(TM_NEXT_FAIL);
        CASE_CONST_STR(TM_NEXT_SUCCESS);
        CASE_CONST_STR(TM_PREV_FAIL);
        CASE_CONST_STR(TM_PREV_SUCCESS);
        CASE_CONST_STR(TM_JUMP_TO_START_FAIL);
        CASE_CONST_STR(TM_JUMP_TO_START_SUCCESS);
        CASE_CONST_STR(TM_JUMP_TO_TIME_OFFSET_FAIL);
        CASE_CONST_STR(TM_JUMP_TO_TIME_OFFSET_SUCCESS);
        CASE_CONST_STR(TM_JUMP_NEXT_RESUME_FAIL);
        CASE_CONST_STR(TM_JUMP_NEXT_RESUME_SUCCESS);
        CASE_CONST_STR(TM_JUMP_PREV_RESUME_FAIL);
        CASE_CONST_STR(TM_JUMP_PREV_RESUME_SUCCESS);
        CASE_CONST_STR(TM_JUMP_TO_START_RESUME_FAIL);
        CASE_CONST_STR(TM_JUMP_TO_START_RESUME_SUCCESS);
        CASE_CONST_STR(TM_JUMP_TO_TIME_OFFSET_RESUME_FAIL);
        CASE_CONST_STR(TM_JUMP_TO_TIME_OFFSET_RESUME_SUCCESS);
        CASE_CONST_STR(TM_INVALID_TUNE_MIX_CHANNEL);
        CASE_CONST_STR(TM_BUSY_PROCESSING_PREV_REQ);
        CASE_CONST_STR(TM_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
        default:
            break;
    };

    return "Unexpected tm detail!";
}


/*******************************************************************************//**
 *
 * \brief Convert TuneMix Status to a readable String.
 *
 ********************************************************************************/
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

/*******************************************************************************
*
* \brief  Issue a command to the TuneMix service to return to Live mode.
*
*******************************************************************************/
static Value *tm_req_live(CliParserDesc parserDesc, int si) {
    TM_REQ_STATUS rc;

    UNUSED_VAR(si);

    rc = sxm_tm_issue_op_req_wbmd(TM_LIVE, 0, 0);
    if (rc == TM_REQ_SUCCESS) {
        cli_printf("TM: LIVE request good.");
    } else {
        cli_printf("TM: LIVE request failed: Error: %s", audio_tm_req_status_to_string(rc));
    }
    CLI_RET_INT(rc);

}

/*******************************************************************************
*
* \brief  Issue a command to the TuneMix service to resume play if paused.
*
*******************************************************************************/
static Value *tm_req_play(CliParserDesc parserDesc, int si) {
    TM_REQ_STATUS rc;

    UNUSED_VAR(si);

    rc = sxm_tm_issue_op_req_wbmd(TM_PLAY, 0, 0);
    if (rc == TM_REQ_SUCCESS) {
        cli_printf("TM: PLAY request good.");
    } else {
        cli_printf("TM: PLAY request failed: Error: %s", audio_tm_req_status_to_string(rc));
    }
    CLI_RET_INT(rc);

}

/*******************************************************************************
*
* \brief  Issue a command to the TuneMix service to pause.
*
*******************************************************************************/
static Value *tm_req_pause(CliParserDesc parserDesc, int si) {
    TM_REQ_STATUS rc;

    UNUSED_VAR(si);

    rc = sxm_tm_issue_op_req_wbmd(TM_PAUSE, 0, 0);
    if (rc == TM_REQ_SUCCESS) {
        cli_printf("TM: PAUSE request good.");
    } else {
        cli_printf("TM: PAUSE request failed: Error: %s", audio_tm_req_status_to_string(rc));
    }
    CLI_RET_INT(rc);

}

/*******************************************************************************
*
* \brief  Issue a command to the TuneMix service to got to the next track.
*
*******************************************************************************/
static Value *tm_req_next(CliParserDesc parserDesc, int si) {
    TM_REQ_STATUS rc;

    UNUSED_VAR(si);

    rc = sxm_tm_issue_op_req_wbmd(TM_NEXT, 0, 0);
    if (rc == TM_REQ_SUCCESS) {
        cli_printf("TM: NEXT request good.");
    } else {
        cli_printf("TM: NEXT request failed: Error: %s", audio_tm_req_status_to_string(rc));
    }
    CLI_RET_INT(rc);

}

/*******************************************************************************
*
* \brief  Issue a command to the TuneMix service to got to the previous track.
*
*******************************************************************************/
static Value *tm_req_prev(CliParserDesc parserDesc, int si) {
    TM_REQ_STATUS rc;

    UNUSED_VAR(si);

    rc = sxm_tm_issue_op_req_wbmd(TM_PREV, 0, 0);
    if (rc == TM_REQ_SUCCESS) {
        cli_printf("TM: PREV request good.");
    } else {
        cli_printf("TM: PREV request failed: Error: %s", audio_tm_req_status_to_string(rc));
    }
    CLI_RET_INT(rc);

}

/*******************************************************************************
*
* \brief  Issue a command to the TuneMix service to got to the start of the TuneMix buffer.
*
*******************************************************************************/
static Value *tm_req_start(CliParserDesc parserDesc, int si) {
    TM_REQ_STATUS rc;

    UNUSED_VAR(si);

    rc = sxm_tm_issue_op_req_wbmd(TM_JUMP_TO_START, 0, 0);
    if (rc == TM_REQ_SUCCESS) {
        cli_printf("TM: START request good.");
    } else {
        cli_printf("TM: START request failed: Error: %s", audio_tm_req_status_to_string(rc));
    }
    CLI_RET_INT(rc);

}

/*******************************************************************************
*
* \brief  Issue a command to the TuneMix service to got to the specified time offset in seconds.
*
*******************************************************************************/
static Value *tm_req_toff(CliParserDesc parserDesc, int si) {
    TM_REQ_STATUS rc;
    int timeOffset;

    ARG_INT(0, tmData, timeOffset);

    rc = sxm_tm_issue_op_req_wbmd(TM_JUMP_TO_TIME_OFFSET, (INT16)timeOffset, 0);
    if (rc == TM_REQ_SUCCESS) {
        cli_printf("TM: TIME request good.");
    } else {
        cli_printf("TM: TIME request failed: Error: %s", audio_tm_req_status_to_string(rc));
    }
    CLI_RET_INT(rc);

}

/*******************************************************************************
*
* \brief  Issue a command to the TuneMix service to got to the next track and resume play.
*
*******************************************************************************/
static Value *tm_req_next_res(CliParserDesc parserDesc, int si) {
    TM_REQ_STATUS rc;

    UNUSED_VAR(si);

    rc = sxm_tm_issue_op_req_wbmd(TM_JUMP_NEXT_RESUME, 0, 0);
    if (rc == TM_REQ_SUCCESS) {
        cli_printf("TM: NEXT request good.");
    } else {
        cli_printf("TM: NEXT request failed: Error: %s", audio_tm_req_status_to_string(rc));
    }
    CLI_RET_INT(rc);

}

/*******************************************************************************
*
* \brief  Issue a command to the TuneMix service to got to the previous track and resume play.
*
*******************************************************************************/
static Value *tm_req_prev_res(CliParserDesc parserDesc, int si) {
    TM_REQ_STATUS rc;

    UNUSED_VAR(si);

    rc = sxm_tm_issue_op_req_wbmd(TM_JUMP_PREV_RESUME, 0, 0);
    if (rc == TM_REQ_SUCCESS) {
        cli_printf("TM: PREV request good.");
    } else {
        cli_printf("TM: PREV request failed: Error: %s", audio_tm_req_status_to_string(rc));
    }
    CLI_RET_INT(rc);

}

/*******************************************************************************
*
* \brief  Issue a command to the TuneMix service to got to the start of the TuneMix buffer and resume play.
*
*******************************************************************************/
static Value *tm_req_start_res(CliParserDesc parserDesc, int si) {
    TM_REQ_STATUS rc;

    UNUSED_VAR(si);

    rc = sxm_tm_issue_op_req_wbmd(TM_JUMP_TO_START_RESUME, 0, 0);
    if (rc == TM_REQ_SUCCESS) {
        cli_printf("TM: START request good.");
    } else {
        cli_printf("TM: START request failed: Error: %s", audio_tm_req_status_to_string(rc));
    }
    CLI_RET_INT(rc);

}

/*******************************************************************************
*
* \brief  Issue a command to the TuneMix service to got to the specified time offset in seconds and resume play.
*
*******************************************************************************/
static Value *tm_req_toff_res(CliParserDesc parserDesc, int si) {
    TM_REQ_STATUS rc;
    int timeOffset;

    ARG_INT(0, tmData, timeOffset);

    rc = sxm_tm_issue_op_req_wbmd(TM_JUMP_TO_TIME_OFFSET_RESUME, (INT16)timeOffset, 0);
    if (rc == TM_REQ_SUCCESS) {
        cli_printf("TM: TIME request good.");
    } else {
        cli_printf("TM: TIME request failed: Error: %s", audio_tm_req_status_to_string(rc));
    }
    CLI_RET_INT(rc);

}

static Value *help_tm_req_command(CliParserDesc parserDesc, int si);

/* used for tm help sub menu */
static Prefix tm_req_commands[] = {
    { "live", tm_req_live, "exit TM and return to Live on last SID selected" },
    { "play", tm_req_play, "enter TM if needed and start/resume playback from the play point" },
    { "pause", tm_req_pause, "pause playback at the playpoint" },
    { "next", tm_req_next, "jump to the next track boundary or return to Live mode if there is no next track and pause" },
    { "prev", tm_req_prev, "enter TM if needed and jump to the previous track boundary and pause" },
    { "start", tm_req_start, "enter TM if needed and jump to the start of the play back buffer and pause" },
    { "toff", tm_req_toff, "jump to the time offset (in +/- seconds) and pause" },
    { "nextres", tm_req_next_res, "jump to the next track boundary or return to Live mode if there is no next track and resume play" },
    { "prevres", tm_req_prev_res, "enter TM if needed and jump to the previous track boundary and resume play" },
    { "startres", tm_req_start_res, "enter TM if needed and jump to the start of the play back buffer and resume play" },
    { "toffres", tm_req_toff_res, "jump to the time offset (in +/- seconds) and resume play" },
    { "help", help_tm_req_command, "print this text" },
    { NULL, NULL, NULL }
};

/*******************************************************************************//**
 *
 * \brief Display TuneMix commands.
 *
 ********************************************************************************/
static Value *help_tm_req_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(tm_req_commands);
    return NULL;
}

/*******************************************************************************//**
 *
 * \brief Enable TuneMix callbacks.
 *
 ********************************************************************************/
static Value *tm_callback_on_cmd(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    rc = sxm_tm_application_callback_enable(TRUE);
    if (rc == SXM_E_OK) {
        cli_printf("Callbacks enabled");
    } else {
        cli_printf("Operation failed: Service Not Running");
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief Disable TuneMix callbacks.
 *
 ********************************************************************************/
static Value *tm_callback_off_cmd(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    rc = sxm_tm_application_callback_enable(FALSE);
    if (rc == SXM_E_OK) {
        cli_printf("Callbacks disabled");
    } else {
        cli_printf("Operation failed: Service Not Running");
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief Process TuneMix Request commands.
 *
 ********************************************************************************/
static Value *tm_req_cmd(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "req", si, tm_req_commands);

}

/*******************************************************************************//**
 *
 * \brief Process TuneMix Define TuneMix Channel command.
 *
 ********************************************************************************/
static Value *tm_def_cmd(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;
    int sidCount;
    UINT16 aSids[TM_MAX_SID_COUNT_PER_TUNEMIX_CH];
    int badSidCount;
    UINT16 badSids[TM_MAX_SID_COUNT_PER_TUNEMIX_CH];
    TM_REQ_STATUS status;

    for (sidCount = 0; sidCount < TM_MAX_SID_COUNT_PER_TUNEMIX_CH; sidCount++) {
        int sid;

        if ((cli_parser_get_int(parserDesc, si + sidCount, &sid)) == 0) {
            break;
        }
        aSids[sidCount] = (ushort)sid;
    }

    if (sidCount == 0) {
        cli_printf("Empty sid list in request.");
    }

    /* issue configuration request */
    status = sxm_tm_channel_define(sidCount, &aSids[0], &badSidCount, &badSids[0]);
    if (status == TM_REQ_SUCCESS) {
        cli_printf("TM channel define good.");
    } else {
        cli_printf("TM channel define failed. Error: %s", audio_tm_req_status_to_string(status));
        rc = SXM_E_ERROR;
    }
    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief Process TuneMix Undefine TuneMix Channel command.
 *
 ********************************************************************************/
static Value *tm_undef_cmd(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    TM_REQ_STATUS status;

    UNUSED_VAR(si);

    status = sxm_tm_channel_undefine();
    if (status == TM_REQ_SUCCESS) {
        cli_printf("TM channel undefine good.");
    } else {
        cli_printf("TM channel undefine failed. Error: %s", audio_tm_req_status_to_string(status));
    }
    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief Process TuneMix Undefine TuneMix Channel command.
 *
 ********************************************************************************/
static Value *tm_tune_cmd(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    TM_REQ_STATUS status;

    UNUSED_VAR(si);

    status = sxm_tm_channel_tune();
    if (status == TM_REQ_SUCCESS) {
        cli_printf("TM channel tune good.");
    } else {
        cli_printf("TM channel tune failed. Error: %s", audio_tm_req_status_to_string(status));
    }
    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief Process TuneMix Undefine TuneMix Channel command.
 *
 ********************************************************************************/
static Value *tm_show_ch_cmd(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    TM_CUR_CHANNEL_INFO_STRUCT chInfo;
    UNUSED_VAR(si);

    rc = sxm_tm_extract_cur_tm_channel(&chInfo);
    if (rc == SXM_E_OK) {
        cli_printf("TM channel extracted.");
    } else {
        cli_printf("Error extracting TM channel, error = %d", rc);
    }
    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief Process TuneMix Show command.
 *
 ********************************************************************************/
static Value *tm_show_cmd(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    IR_STORED_TRACK_INFO_STRUCT entry[TM_MAX_SID_COUNT_PER_TUNEMIX_CH];
    UINT32 count;
    UINT32 actCount = 0;

    UNUSED_VAR(si);


    /* get current count of entries in TM list */
    count = sxm_tm_get_list_entry_count();
    if (count == 0) {
        cli_printf("No data available for this TM channel");
    } else {
        rc = sxm_tm_extract_ir_list(entry, count, &actCount);
        if (rc == SXM_E_OK) {
            show_tm_list(entry, actCount);
        }
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief Check to see if SID is a qualified music channel.
 *
 ********************************************************************************/
static Value *tm_is_ch_qual_cmd(CliParserDesc parserDesc, int si) {
    int sid;
    BOOL bChnValid;

    ARG_INT(0, tmsid, sid);

    bChnValid = sxm_tm_is_qualified_music_ch(sid);
    if (bChnValid == TRUE) {
        cli_printf("SID %d is a valid music channel", sid);
    } else {
        cli_printf("SID %d is a not a valid music channel", sid);
    }
    CLI_RET_INT(SXM_E_OK);
}

/*******************************************************************************//**
 *
 * \brief Provide a list of qualified music channels.
 *
 ********************************************************************************/
static Value *tm_list_qual_cmd(CliParserDesc parserDesc, int si) {
    TM_QUALIFIED_MUSIC_CHAN_INFO_STRUCT chList;
    TM_REQ_STATUS status;
    int count;

    UNUSED_VAR(si);

    status = sxm_tm_get_qual_music_ch_list(&chList);
    switch (status) {
        case TM_REQ_SUCCESS:
            for (count = 0; count < chList.sidCount; count++) {
                cli_printf("#%d:SID %d", count, chList.sidList[count]);
            }
            break;
        case TM_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM:
            cli_printf("Invalid input parameter");
            break;
        case TM_REQ_FAIL_SERVICE_NOT_RUNNING_OK:
            cli_printf("TM Service not running");
            break;
        default:
            cli_printf("Unknown return value");
            break;

    }
    CLI_RET_INT(SXM_E_OK);
}

/*******************************************************************************//**
 *
 * \brief Set overrides for a given TM channel.
 *
 ********************************************************************************/
static Value *tm_set_override_cmd(CliParserDesc parserDesc, int si) {
    TM_REQ_STATUS status;
    BOOL skp;
    BOOL lck;
    BOOL mat;
    BOOL uns;
    BOOL unr;

    ARG_INT_OPT(0, BOOL, skp, FALSE);
    ARG_INT_OPT(1, BOOL, lck, FALSE);
    ARG_INT_OPT(2, BOOL, mat, FALSE);
    ARG_INT_OPT(3, BOOL, uns, FALSE);
    ARG_INT_OPT(4, BOOL, unr, FALSE);

    status = sxm_tm_set_overrides(skp, lck, mat, uns, unr);
    switch (status) {
        case TM_REQ_SUCCESS:
            cli_printf("TM overrides set for TM Channel");
            break;
        case TM_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM:
            cli_printf("TM Channel  is not valid");
            break;
        case TM_REQ_FAIL_SERVICE_NOT_RUNNING_OK:
            cli_printf("TM Service not running");
            break;
        default:
            cli_printf("Unknown return value");
            break;

    }
    CLI_RET_INT(SXM_E_OK);
}

/*******************************************************************************//**
 *
 * \brief Get overrides for a given TM channel.
 *
 ********************************************************************************/
static Value *tm_get_override_cmd(CliParserDesc parserDesc, int si) {
    TM_REQ_STATUS status;
    BOOL skp;
    BOOL lck;
    BOOL mat;
    BOOL uns;
    BOOL unr;
    UNUSED_VAR(si);

    status = sxm_tm_get_overrides(&skp, &lck, &mat, &uns, &unr);
    switch (status) {
        case TM_REQ_SUCCESS:
            cli_printf("TM overrides for TM Channel");
            if (skp == TRUE) {
                cli_printf("Skipped Channel Override");
            }
            if (lck == TRUE) {
                cli_printf("Locked Channel Override");
            }
            if (mat == TRUE) {
                cli_printf("Mature Channel Override");
            }
            if (uns == TRUE) {
                cli_printf("Unsubscribed Channel Override");
            }
            if (unr == TRUE) {
                cli_printf("Unrestricted Channel Override");
            }
            break;
        case TM_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM:
            cli_printf("TM Channelis not valid");
            break;
        case TM_REQ_FAIL_SERVICE_NOT_RUNNING_OK:
            cli_printf("TM Service not running");
            break;
        default:
            cli_printf("Unknown return value");
            break;

    }
    CLI_RET_INT(SXM_E_OK);
}

static Value *help_tm_command(CliParserDesc parserDesc, int si);

/* used for tm help sub menu */
static Prefix tm_commands[] = {
    { "cbon", tm_callback_on_cmd, "turn on tm application level callbacks" },
    { "cboff", tm_callback_off_cmd, "turn off tm application level callbacks" },
    { "show", tm_show_cmd, "display tm ir buffer contents" },
    { "def", tm_def_cmd, "define tm channel" },
    { "undef", tm_undef_cmd, "undefine tm channel" },
    { "tune", tm_tune_cmd, "tune tm channel" },
    { "chshow", tm_show_ch_cmd, "show currently playing tm channel" },
    { "isqual", tm_is_ch_qual_cmd, "[SID] return TRUE if SID is a qualified music channel" },
    { "listqual", tm_list_qual_cmd, "show list of qualified music channels" },
    { "req", tm_req_cmd, "issue request [live][play][pause][next][prev][start][pbid][toff][nres][pres][sres][pidres][tres][mref][mrefres]" },
    { "overset", tm_set_override_cmd, "set overrides[skp][lck][mat][uns]" },
    { "overget", tm_get_override_cmd,"get overrided[skp][lck][mat][uns]" },
    { "help", help_tm_command, "print this text" },
    { NULL, NULL, NULL }
};

/*******************************************************************************//**
 *
 * \brief Display TuneMix commands and brief descriptions.
 *
 ********************************************************************************/
static Value *help_tm_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(tm_commands);
    return NULL;
}

/*******************************************************************************//**
 *
 * \brief Process TuneMix commands.
 *
 ********************************************************************************/
static Value *tm_command(CliParserDesc parserDesc, int si) {

    return cli_parser_dispatch(parserDesc, "tm", si, tm_commands);
}

/*******************************************************************************/
/*******************************************************************************/
/****************************** GAME ZONE SECTION *****************************/
/*******************************************************************************/
/*******************************************************************************/

/*******************************************************************************//**
 *
 * \brief Turn on printing of GZ callbacks.
 *
 ********************************************************************************/
static Value *gz_cbon_cmd(CliParserDesc parserDesc, int si) {
    UNUSED_VAR(si);

    gzcallbackdispon = 1;
    sxm_gz_application_callback_enable(TRUE);
    cli_printf(" GZ callbacks enabled");
    CLI_RET_INT(SXM_E_OK);
}

/*******************************************************************************//**
 *
 * \brief Turn off printing of GZ callbacks.
 *
 ********************************************************************************/
static Value *gz_cboff_cmd(CliParserDesc parserDesc, int si) {
    UNUSED_VAR(si);

    gzcallbackdispon = 0;
    sxm_gz_application_callback_enable(FALSE);
    cli_printf(" GZ callbacks disabled");
    CLI_RET_INT(SXM_E_OK);
}

/*******************************************************************************//**
 *
 * \brief Turn on printing of GZ lists.
 *
 ********************************************************************************/
static Value *gz_ldispon_cmd(CliParserDesc parserDesc, int si) {
    UNUSED_VAR(si);

    gzlistdispon = 1;
    cli_printf(" GZ list display enabled");

    CLI_RET_INT(SXM_E_OK);
}

/*******************************************************************************//**
 *
 * \brief Configure list of teams to include in GZ lists.
 *
 ********************************************************************************/
static Value *gz_config_cmd(CliParserDesc parserDesc, int si) {
    int team;
    UINT32 *pTeams = NULL;
    int count, teamCount;
    int rc;

    ARG_INT(0, gz, teamCount);

    /* if first parameter = 0, then configure for all teams (*pTeams = NULL) */
    if (teamCount > 0) {
        if ((pTeams = sxe_malloc(sizeof(uint) * (size_t)teamCount)) != NULL) {
            for (count = 0; count < teamCount; count++) {
                if ((cli_parser_get_int(parserDesc, si + 1 + count, &team)) == 0) {
                    break;
                }
                pTeams[count] = (UINT32)team;
            }
        }
    }

    rc = sxm_gz_configure((UINT16)teamCount, pTeams);
    if (rc == SXM_E_OK) {
        cli_printf("GZ Team List Configured successfully");
    } else {
        cli_error("Error configuring GZ Team List", rc);
    }

    if (pTeams != NULL) {
        sxe_free(pTeams);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief Turn off printing of GZ lists.
 *
 ********************************************************************************/
static Value *gz_ldispoff_cmd(CliParserDesc parserDesc, int si) {
    UNUSED_VAR(si);

    gzlistdispon = 0;
    cli_printf(" GZ list display disabled");

    CLI_RET_INT(SXM_E_OK);
}

/*******************************************************************************//**
 *
 * \brief Display GZ list.
 *
 ********************************************************************************/
static Value *gz_show_cmd(CliParserDesc parserDesc, int si) {
    int rc = 0;
    int result;
    int leagueID = 0;
    uint maxCount;
    uint actCount;
    uint x;
    GAME_INFO_STRUCT *gameList = NULL;
    SXMTeam team;

    ARG_INT(0, gz, leagueID);

    /* start GZ table extractions */
    rc = sxm_gz_begin();
    if (rc == SXM_E_OK) {
        /* get number of games available */
        rc = sxm_gz_extract_game_count(leagueID, &maxCount);
        if (rc == SXM_E_OK) {
            /* allocate memory for the list */
            gameList = (GAME_INFO_STRUCT *)sxe_malloc(sizeof(GAME_INFO_STRUCT) * maxCount);
            if (gameList != NULL) {
                /* get the list */
                rc = sxm_gz_extract_game_list(leagueID, gameList, maxCount, &actCount);
                /* display the list */
                if (rc == SXM_E_OK) {
                    for (x = 0; x < actCount; x++) {
                        cli_printf("Game %d, SID = %d, Channel = %d, Bias = %d, Team 1 ID = %d, Team 2 ID = %d",
                                   x, gameList[x].sid, gameList[x].chanID, gameList[x].sportsTeamBroadcastBias, gameList[x].sportsTeamBroadcastIds[0], gameList[x].sportsTeamBroadcastIds[1]);
                        result = sxm_gz_extract_team_info(gameList[x].sportsTeamBroadcastIds[0], &team);
                        if (result == SXM_E_OK) {
                            cli_printf("Visitor = %s", team.ln);
                        }
                        result = sxm_gz_extract_team_info(gameList[x].sportsTeamBroadcastIds[1], &team);
                        if (result == SXM_E_OK) {
                            cli_printf("Home = %s", team.ln);
                        }
                    }
                } else {
                    cli_error("Could not read list, error = %d", rc);
                }
                sxe_free(gameList);
            } else {
                cli_error("Could not allocate memory for the list");
            }
        } else {
            cli_error("Could not read list size, error = %d", rc);
        }
        rc = sxm_gz_end();
        if (rc != SXM_E_OK) {
            cli_error("Could not end GZ table read, error = %d", rc);
        }
    } else {
        cli_error("Could not read GZ table, error = %d", rc);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief Display GZ League list.
 *
 ********************************************************************************/
static Value *gz_show_league_cmd(CliParserDesc parserDesc, int si) {
    int rc;
    uint actCount = 0;
    uint maxCount = 0;
    uint x;
    SXMLeague *leagueList = NULL;
    UNUSED_VAR(si);

    /* start GZ table extractions */
    rc = sxm_gz_begin();
    if (rc == SXM_E_OK) {
        /* get number of leagues available */
        rc = sxm_gz_extract_league_count(&maxCount);
        if (rc == SXM_E_OK) {
            /* allocate memory to extract the list into */
            leagueList = (SXMLeague *)sxe_malloc(sizeof(SXMLeague) * maxCount);
            if (leagueList != NULL) {
                /* get the list of leagues */
                rc = sxm_gz_extract_league_info(leagueList, maxCount, &actCount);
                /* if at least one league was found then display list */
                if (actCount > 0) {
                    /* make sure we can display all items found */
                    if (actCount <= maxCount) {
                        if (rc == SXM_E_OK) {
                            for (x = 0; x < actCount; x++) {
                                cli_printf("League %d, id = %d, Short Name = %s, Long Name = %s, Type = %s, Enabled = %d, Tiers = %d",
                                           x, leagueList[x].id, leagueList[x].sn, leagueList[x].ln, leagueList[x].lt, leagueList[x].sfe, leagueList[x].sft);
                            }
                        }
                    } else {
                        cli_error("Actual Count > Max list count");
                    }
                } else {
                    cli_error("No League information available");
                }

                sxe_free(leagueList);

            } else {
                cli_error("Could not allocate memory to store list");
            }
        } else {
            cli_error("Failed to get league information, error = %d", rc);
        }
        rc = sxm_gz_end();
        if (rc != SXM_E_OK) {
            cli_error("Could not end GZ table read, error = %d", rc);
        }
    } else {
        cli_error("Could not read GZ table, error = %d", rc);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief Display GZ Team list.
 *
 ********************************************************************************/
static Value *gz_show_team_cmd(CliParserDesc parserDesc, int si) {
    int rc;
    int actCount = 0;
    int maxCount = 0;
    int x;
    SXMTeam *teamList = NULL;
    int leagueID = 0;

    ARG_INT(0, gz, leagueID);

    /* start GZ table extractions */
    rc = sxm_gz_begin();
    if (rc == SXM_E_OK) {
        /* get maximum number of teams available for the selected league */
        rc = sxm_gz_extract_team_count(&maxCount, leagueID);
        if (rc == SXM_E_OK) {
       
            /* allocate memory to extract the list into */
            teamList = (SXMTeam *)sxe_malloc(sizeof(SXMLeague) * (size_t)maxCount);
            
            if (teamList != NULL) {
                
                /* get the list of teams */
                rc = sxm_gz_extract_team_info_for_league(teamList, leagueID, maxCount, &actCount);
                /* if at least one team was found then display list */
                if (actCount > 0) {
                    /* make sure we can display all items found */
                    if (actCount <= maxCount) {
                        if (rc == SXM_E_OK) {
                            for (x = 0; x < actCount; x++) {
                                cli_printf("Team %d, id = %d, Short Name = %s, Nickname = %s, Long Name = %s, Tiers = %d",
                                           x, teamList[x].id, teamList[x].sn, teamList[x].mn, teamList[x].ln, teamList[x].cnt);
                            }
                        }
                    } else {
                        cli_error("Actual Count > Max list count");
                    }
                } else {
                    cli_error("No Team information available");
                }

                /* free memory */ 
                sxe_free(teamList);

            } else {
                cli_error("Could not allocate memory to store list");
            }
        } else {
            cli_error("Failed to get Team information, error = %d", rc);
        }
        rc = sxm_gmd_table_end();
        if (rc != SXM_E_OK) {
            cli_error("Could not end GZ table read, error = %d", rc);
        }
    } else {
        cli_error("Could not read GZ table, error = %d", rc);
    }

    CLI_RET_INT(rc);
}


static Value *help_gz_command(CliParserDesc parserDesc, int si);

/* used for gz help sub menu */
static Prefix gz_commands[] = {
    { "cbon", gz_cbon_cmd, "turn on display of gz application level callbacks" },
    { "cboff", gz_cboff_cmd, "turn off display of gz application level callbacks" },
    { "ldispon", gz_ldispon_cmd, "turn on display of gz lists" },
    { "ldispoff", gz_ldispoff_cmd, "turn on display of gz lists" },
    { "config", gz_config_cmd, "configure list of teams to include in gz" },
    { "show", gz_show_cmd, "show gz list" },
    { "showleaguelist", gz_show_league_cmd, "show list of leagues with information for each league" },
    { "showteamlist", gz_show_team_cmd, "show list of leagues with information for each league" },
    { "help", help_gz_command, "print this text" },
    { NULL, NULL, NULL }
};

/*******************************************************************************//**
 *
 * \brief Display Game Zone commands and brief descriptions.
 *
 ********************************************************************************/
static Value *help_gz_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(gz_commands);
    return NULL;
}

/*******************************************************************************//**
 *
 * \brief Process Game Zone commands.
 *
 ********************************************************************************/
static Value *gz_command(CliParserDesc parserDesc, int si) {

    return cli_parser_dispatch(parserDesc, "gz", si, gz_commands);
}


/*******************************************************************************/
/*******************************************************************************/
/********************** CONDITIONAL ACCESS SECTION *****************************/
/*******************************************************************************/
/*******************************************************************************/

/*******************************************************************************//**
 *
 * \brief Process CA container set.
 *
 ********************************************************************************/
static Value *ca_container_set_command(CliParserDesc parserDesc, int si) {
    INT32 rc;
    INT32 i, numBytes;
    UINT8 *pCaContainer = NULL;
    INT32 *pCaContainerTemp = NULL;
    SXMAudioCaContainerErrorObject caError;

    ARG_INT(0, ca_container, numBytes);

    if (numBytes != 0) {
        /* allocate memory */
        if (((pCaContainer = (UINT8 *)sxe_malloc(numBytes)) != NULL) &&
            ((pCaContainerTemp = (INT32 *)sxe_malloc((size_t)numBytes * sizeof(INT32))) != NULL)) {
            /* get container payload */
            for (i = 0; i < numBytes; i++) {
                if ((cli_parser_get_int(parserDesc, si + 1 + i, (pCaContainerTemp + i))) == 0) {
                    break;
                }
            }

            /* check if data parsed correctly */
            if (i == numBytes) {
                /* convert to byte array */
                for (i = 0; i < numBytes; i++) {
                    pCaContainer[i] = (UINT8)pCaContainerTemp[i];
                }
                /* send container to module */
                rc = sxm_audio_ca_container_set((UINT16)numBytes, pCaContainer, &caError);

                switch (rc) {
                    case SXM_E_OK:
                        cli_printf("Ca Container set ok");
                        break;
                    case SXM_E_ERROR:
                        cli_printf("Ca Container set error");
                        cli_printf("Error Code: %d Error Text: %s", caError.errorCode, caError.errortext);
                        break;
                    default:
                        cli_printf("Ca Container set internal SXe error");
                        break;
                }
            } else {
                cli_parser_error("Invalid ca container data");
                rc = PARSE_E_ARG;

            }
        } else {

            cli_parser_error("Memory allocation failed");
            rc = PARSE_ERROR;
        }
    } else {
        cli_parser_error("Invalid ca container byte size");
        rc = PARSE_E_ARG;
    }

    if (pCaContainer != NULL) {
        sxe_free(pCaContainer);
    }
    if (pCaContainerTemp != NULL) {
        sxe_free(pCaContainerTemp);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief Process CA authorization pellet command.
 *
 ********************************************************************************/
static Value *ca_authpellet_get_command(CliParserDesc parserDesc, int si) {
    INT32 rc;
    SXMAudioAuthPelletObject authPelletObject;
    SXMAudioAuthPelletErrorObject authPelletErrorObject;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    rc = sxm_audio_auth_pellet_get(&authPelletObject, &authPelletErrorObject);

    switch (rc) {
        case SXM_E_OK:
            cli_printf("Ca Auth pellet get ok");
            show_byte_array_data(authPelletObject.authStatePellet, sizeof(authPelletObject.authStatePellet), 8);
            break;
        case SXM_E_ERROR:
            cli_printf("Ca Auth pellet get error");
            cli_printf("Error Code: %d Error Text: %s", authPelletErrorObject.errorCode, authPelletErrorObject.errortext);
            break;
        default:
            cli_printf("Ca Authorization Pellet SXe error");
            break;
    }
    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief Process CA ip authorization get.
 *
 ********************************************************************************/
static Value *ca_ipauth_get_command(CliParserDesc parserDesc, int si) {
    int i;
    INT32 rc;
    UINT8 challengeReq[SXM_AUDIO_CHALLENGE_REQUEST_LEN];
    INT32 challengeReqInt[SXM_AUDIO_CHALLENGE_REQUEST_LEN];
    SXMAudioIpDeviceAuthObject ipAuthObject;
    SXMAudioIpDeviceAuthErrorObject ipAuthErrorObject;
    
    UNUSED_VAR(si);
    
    for (i = 0; i < (int)sizeof(challengeReq); i++) {
        if ((cli_parser_get_int(parserDesc, si + i, (&challengeReqInt[i]))) == 0) {
            break;
        }
    }

    if (i == (int)sizeof(challengeReq)) {
        for (i = 0; i < (int)sizeof(challengeReq); i++) {
            challengeReq[i] = (UINT8)challengeReqInt[i];
        }
        
        rc = sxm_audio_ip_device_auth_get(challengeReq, &ipAuthObject, &ipAuthErrorObject);
        
        switch (rc) {
            case SXM_E_OK:
                cli_printf("Ca ip authentication get ok");
                show_byte_array_data(ipAuthObject.challengeResponse, sizeof(ipAuthObject.challengeResponse), 10);
                break;
            case SXM_E_ERROR:
                cli_printf("Ca ip authentication get error");
                cli_printf("Error Code: %d Error Text: %s", ipAuthErrorObject.errorCode, ipAuthErrorObject.errortext);
                break;
            default:
                cli_printf("Ca authentication  SXe error");
                break;
        }

    } else {
        cli_parser_error("Invalid data for challenge request");
        rc = PARSE_E_ARG;
    }

    CLI_RET_INT(rc);
}


/*******************************************************************************/
/*******************************************************************************/
/****************************** SPORT FLASH SECTION ****************************/
/*******************************************************************************/
/*******************************************************************************/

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

            if (cli_parser_get_int(parserDesc, si + 2, (int *)&temp)) {
                reqType = SF_SPORTS_FLASH_EVENT_PLAYBACK_START;
                flashEventId = (UINT16)temp;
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
            if (cli_parser_get_int(parserDesc, si + 2, (int *)&temp)) {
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
            if (cli_parser_get_int(parserDesc, si + 2, (int *)&temp)) {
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

                                if (sxm_sf_extract_sports_team_count(&teamCount, pLeagueInfo[i].id) == SXM_E_OK) {

                                    if (teamCount != 0) {

                                        if ((pTeamInfo = (SXMTeam *)sxe_malloc(teamCount * sizeof(SXMTeam))) != NULL) {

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
        CASE_CONST_STR(SF_FLASH_EVENT_REMAIN_ON_CHANNEL_FAIL);
        CASE_CONST_STR(SF_FLASH_EVENT_PLAYBACK_ABORT_SUCCESS);
        CASE_CONST_STR(SF_FLASH_EVENT_PLAYBACK_ABORT_FAIL);
        CASE_CONST_STR(SF_FLASH_EVENT_INVALID_FLASH_EVENT_ID);
        CASE_CONST_STR(SF_LIVE_SUCCESS);
        CASE_CONST_STR(SF_LIVE_FAIL);
        CASE_CONST_STR(SF_PLAY_SUCCESS);
        CASE_CONST_STR(SF_PLAY_FAIL);
        CASE_CONST_STR(SF_PAUSE_SUCCESS);
        CASE_CONST_STR(SF_PAUSE_FAIL);
        CASE_CONST_STR(SF_NEXT_SUCCESS);
        CASE_CONST_STR(SF_NEXT_FAIL);
        CASE_CONST_STR(SF_PREV_SUCCESS);
        CASE_CONST_STR(SF_PREV_FAIL);
        CASE_CONST_STR(SF_JUMP_TO_START_SUCCESS);
        CASE_CONST_STR(SF_JUMP_TO_START_FAIL);
        CASE_CONST_STR(SF_JUMP_TO_TIME_OFFSET_SUCCESS);
        CASE_CONST_STR(SF_JUMP_TO_TIME_OFFSET_FAIL);
        CASE_CONST_STR(SF_JUMP_NEXT_RESUME_SUCCESS);
        CASE_CONST_STR(SF_JUMP_NEXT_RESUME_FAIL);
        CASE_CONST_STR(SF_JUMP_PREV_RESUME_SUCCESS);
        CASE_CONST_STR(SF_JUMP_PREV_RESUME_FAIL);
        CASE_CONST_STR(SF_JUMP_TO_START_RESUME_SUCCESS);
        CASE_CONST_STR(SF_JUMP_TO_START_RESUME_FAIL);
        CASE_CONST_STR(SF_JUMP_TO_TIME_OFFSET_RESUME_SUCCESS);
        CASE_CONST_STR(SF_JUMP_TO_TIME_OFFSET_RESUME_FAIL);
        CASE_CONST_STR(SF_BUSY_PROCESSING_PREV_REQ);
        CASE_CONST_STR(SF_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
        default:
            break;
    }

    return "Unexpected sf callback detail!";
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

        /* display program (game) list */
        for (j = 0; j < actCnt1; j++) {
            show_pg_object(&sfGameInfoList[j].gameInfo);
        }
    }

}

/*******************************************************************************/
/*******************************************************************************/
/****************************** CHANNEL SCAN SECTION ***************************/
/*******************************************************************************/
/*******************************************************************************/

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
        if (cli_parser_get_int(parserDesc, si + 1, (int *)&playSec) &&
            cli_parser_get_int(parserDesc, si + 2, (int *)&catId)) {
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
            if ((status1 = sxm_cs_start_channel_list_scan((UINT8)playSec, sidCount, aSids)) == SXM_E_OK) {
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
        CASE_CONST_STR(CS_NEXT_CHN_IN_PROGRESS);
        CASE_CONST_STR(CS_NEXT_CHN_SUCCESS);
        CASE_CONST_STR(CS_NEXT_CHN_FAIL);
        CASE_CONST_STR(CS_SKIP_FORWARD_SUCCESS);
        CASE_CONST_STR(CS_SKIP_FORWARD_FAIL);
        CASE_CONST_STR(CS_SKIP_BACK_SUCCESS);
        CASE_CONST_STR(CS_SKIP_BACK_FAIL);
        CASE_CONST_STR(CS_STOP_SUCCESS);
        CASE_CONST_STR(CS_ABORT_SUCCESS);
        CASE_CONST_STR(CS_ABORT_FAIL);
        CASE_CONST_STR(CS_ABORT_TUNEMIX);
        CASE_CONST_STR(CS_BUSY_PROCESSING_PREV_REQ);
        CASE_CONST_STR(CS_FAIL_SXI_ERROR);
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

/*******************************************************************************/
/*******************************************************************************/
/****************************** SEEK SECTION ***********************************/
/*******************************************************************************/
/*******************************************************************************/

/*******************************************************************************
 *
 * Function    :  seek_cbon_command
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
static Value *seek_cbon_command(CliParserDesc parserDesc, int si) {
    UNUSED_VAR(si);
    sxm_seek_application_callback_enable(TRUE);
    cli_printf("SEEK service callback turned on");
    CLI_RET_INT(0);
}

/*******************************************************************************
 *
 * Function    :  seek_cboff_command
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
static Value *seek_cboff_command(CliParserDesc parserDesc, int si) {
    UNUSED_VAR(si);
    sxm_seek_application_callback_enable(FALSE);
    cli_printf("SEEK service callback turned off");
    CLI_RET_INT(0);
}


/*******************************************************************************
 *
 * Function    :  seek_def_command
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
static Value *seek_def_command(CliParserDesc parserDesc, int si) {
    typedef struct {
        const char * name;
        SEEK_MONITORING_TMI tmi;
    } TagNameTmi;

    static const TagNameTmi tag_tmi[] = {
        { "song", SEEK_MON_TMI_SONG_ID },
        { "artist", SEEK_MON_TMI_ARTIST_ID },
        { "league", SEEK_MON_TMI_LEAGUE_BCAST_ID },
        { "team", SEEK_MON_TMI_TEAM_BCAST_ID },
    };

    int mon_id;
    const char * word;
    SEEK_MONITORING_TMI tmi = SEEK_MON_TMIS_COUNT;
    int val;
    uint values[SEEK_MAX_MONITORING_VALUES_COUNT];
    size_t count;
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

    rc = sxm_seek_define((byte)mon_id, tmi, count, values);

    if (SXM_E_OK == rc) {
        cli_printf("SEEK: monitor %d (re)defined successfully.", mon_id);
    } else {
        cli_printf("SEEK: monitor %d (re)definition failed. Error: %s", mon_id, audio_rc_to_string(rc));
    }

    CLI_RET_INT(0);
}


/*******************************************************************************
 *
 * Function    :  seek_undef_command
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


/*******************************************************************************
 *
 * Function    :  seek_undef_command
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
static Value *seek_overrides_command(CliParserDesc parserDesc, int si) {

    int lock, mature; 
    int confirm_lock, confirm_mature;
 

    ARG_INT(0, seek_lock, lock);
    ARG_INT(1, seek_mature,mature);

    /* lets set the seek lock and mature overrides */
    if(sxm_seek_set_overrides(( BOOL) lock, (BOOL) mature) == SXM_E_OK) { 

        /* lets confirm the seek overrides were applied correctly */
        if(sxm_seek_get_overrides((BOOL *) &confirm_lock, (BOOL *) &confirm_mature) == SXM_E_OK) {

            /* Is the override confirmed ? */
            if((lock == confirm_lock) && (mature == confirm_mature)) {
                cli_printf("seek overides set sucessfully, lock = %i, mature = %i", lock, mature);
            } else {
                cli_printf("seek overides set failed");
            }
        }
    }
    else {
        cli_printf("seek overides set failed");
    }

    CLI_RET_INT(0);

}

/*******************************************************************************
 *
 * Function    :  seek_show_command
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


/*******************************************************************************
 *
 * Function    :  seek_count_command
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


/*******************************************************************************
 *
 * Function    :  seek_help_command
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
static Value *seek_help_command(CliParserDesc parserDesc, int si);

/* used for seek help sub menu */
static Prefix seek_commands[] = {
    { "cbon", seek_cbon_command, "turn on seek application level callbacks" },
    { "cboff", seek_cboff_command, "turn off seek application level callbacks" },
    { "def", seek_def_command, "define seek monitor (<monitor-id> song|artist|league|team|market <values...> [all][song][artist][album][ci][league][team][bias][market])" },
    { "undef", seek_undef_command, "undefine a seek monitor or all monitors (<monitor-id>|all)" },
    { "setride", seek_overrides_command, "set the overrides [locked] [mature]"},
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

/*******************************************************************************
 *
 * Function    :  seek_command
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
static Value *seek_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "audio seek", si, seek_commands);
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


/*******************************************************************************//**
 *
 * \brief Set Audio Overrides. Six override values. Enter 1 to set, 0 to clear.
 *
 ********************************************************************************/
static Value *cli_audio_set_overrides_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int skip;
    int lock;
    int mat;
    int uns;
    int unr;

    ARG_INT(0, audio_override, skip);
    ARG_INT(1, audio_override, lock);
    ARG_INT(2, audio_override, mat);
    ARG_INT(3, audio_override, uns);
    ARG_INT(4, audio_override, unr);

    rc = sxm_audio_set_overrides(skip, lock, mat, uns, unr);
    if (rc == SXM_E_OK) {
        cli_printf("Overrides set");
    } else {
        cli_error("Error setting overrides, error = %d", rc);
    }
    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief Get Audio Overrides.
 *
 ********************************************************************************/
static Value *cli_audio_get_overrides_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    BOOL skip;
    BOOL lock;
    BOOL mat;
    BOOL uns;
    BOOL unr;

    UNUSED_VAR(si);

    rc = sxm_audio_get_overrides(&skip, &lock, &mat, &uns, &unr);
    if (rc == SXM_E_OK) {
        if (skip == TRUE)
            cli_printf("SKIP: TRUE");
        else
            cli_printf("SKIP: FALSE");
        if (lock == TRUE)
            cli_printf("LOCK: TRUE");
        else
            cli_printf("LOCK: FALSE");
        if (mat == TRUE)
            cli_printf("MATURE: TRUE");
        else
            cli_printf("MATURE: FALSE");
        if (uns == TRUE)
            cli_printf("UNSUBSCRIBED: TRUE");
        else
            cli_printf("UNSUBSCRIBED: FALSE");
        if (unr == TRUE)
            cli_printf("TM UNRESTRICTED: TRUE");
        else
            cli_printf("TM UNRESTRICTED: FALSE");
    } else {
        cli_error("Error getting overrides, error = %d", rc);
    }
    CLI_RET_INT(rc);
}

static Value *cli_audio8_set_usercat_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK, i;
    int catId, sidMap;
    uint sidCount;
    char *pName = NULL;
    SXMAudioSetCategoryObject userCat;


#if DOING_USER_CAT_TESTING
    memset(&userCat, 0xff, sizeof(userCat));
#else
    memset(&userCat, 0, sizeof(userCat));
#endif

    ARG_INT(0, audio_user_cat, catId);
    ARG_QSTRING(1, audio_user_cat, pName);
    
 
    for (i = 0; i < (SXM_CAT_NAME_LONG_MAX-1); i++) {
        userCat.catl[i] = pName[i];
    }
    userCat.catl[SXM_CAT_NAME_LONG_MAX-1] = '\0';



    for (sidCount = 0; sidCount < USER_CATEGORY_MAP_SIZE; sidCount++) {
        if ((cli_parser_get_int(parserDesc, si + 2 + (int)sidCount, &sidMap)) == 0) {
            break;
        }
        userCat.sids[sidCount] = (UINT32)sidMap;
    }

    if ((rc = sxm_audio_set_category((byte)catId, &userCat)) == SXM_E_OK) {
        cli_printf("User category %d set successfully.", catId);
    } else {
        cli_error("Error setting user category, error = %d", rc);
    }

    CLI_RET_INT(rc);
}

static Value *cli_audio8_get_usercat_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int catId;
    SXMAudioGetCategoryObject userCat;

    ARG_INT(0, audio_user_cat, catId);

    if ((rc = sxm_audio_get_category((byte)catId, &userCat)) == SXM_E_OK) {
        cli_printf("User category retrieved successfully.");
        show_user_category(&userCat);

#if DOING_USER_CAT_TESTING
        // just test code here for unit testing new api's
        {
            SXMAudioCategoryObject userCatTest;
            SXMAudioChannelIdList idList;
            SXMAudioChannelIdNameList idNameList;
            SXMBcatImage image;
            SXMAudioCategoryList catList;

            userCatTest.background = &image;

            sxm_audio_extract_category_filtered(49, &userCatTest, TRUE);
            sxm_audio_extract_channel_id_list(49, &idList);
            sxm_audio_extract_channel_id_name_list(49, &idNameList);
            sxm_audio_extract_category_list_filtered(&catList, TRUE);
}
#endif
    } else {
        cli_error("Error getting user category, error = %d", rc);
    }

    CLI_RET_INT(rc);
}

static Value *cli_audio8_del_usercat_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int catId;
    SXMAudioSetCategoryObject userCat;

    ARG_INT(0, audio_user_cat, catId);

    memset(&userCat, 0, sizeof(SXMAudioSetCategoryObject));
    if ((rc = sxm_audio_set_category((byte)catId, &userCat)) == SXM_E_OK) {
        cli_printf("User category %d deleted successfully.", catId);
    } else {
        cli_error("Error deleting user category, error = %d", rc);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************//**
 *
 * \brief Validate input list of SIDs and provide output list of valid SIDs.
 *
 ********************************************************************************/
static Value *cli_audio_check_overrides_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int sidCount;
    UINT16 aSids[256];
    UINT16 bSids[256];
    UINT32 bCount;

    for (sidCount = 0; sidCount < 256; sidCount++) {
        int sid;

        if ((cli_parser_get_int(parserDesc, si + sidCount, &sid)) == 0) {
            break;
        }
        aSids[sidCount] = (ushort)sid;
    }
    if (sidCount > 0) {
        rc = sxm_audio_get_valid_sids_from_list(&aSids[0], (UINT32)sidCount, &bSids[0], &bCount);
        if (rc == SXM_E_OK) {
            if (bCount == 0) {
                cli_printf("No valid SIDs found");
            } else {
                for (sidCount = 0; sidCount < (int)bCount; sidCount++) {
                    cli_printf("Next Valid SID = %d", bSids[sidCount]);
                }
            }
        } else {
            cli_printf("Error %d", rc);
        }
    } else {
        cli_printf("No SIDs input, provide a list of 1 or more SIDs to check.");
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
static Value *cli_audio8_show_sid_command(CliParserDesc parserDesc, int si) {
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

        if (radio_all.updated & SXM_AUDIO_RADIO_RADIO)
            cli_printf("Radio Updated");
        else
            cli_printf("Radio Not Updated");

        show_radio(&radio_all.radio);
    }


    if (radio_all.valid & SXM_AUDIO_RADIO_PACKAGE) {

        if (radio_all.updated & SXM_AUDIO_RADIO_PACKAGE)
            cli_printf("Package Updated");
        else
            cli_printf("Package Not Updated");

        show_package(&radio_all.package);
    }

    if (radio_all.valid & SXM_AUDIO_RADIO_SUBS) {

        if (radio_all.updated & SXM_AUDIO_RADIO_SUBS)
            cli_printf("Subscription Updated");
        else
            cli_printf("Subscription Not Updated");

        show_subscription(&radio_all.subscription);
    }

    if (radio_all.valid & SXM_AUDIO_RADIO_TIME) {

        if (radio_all.updated & SXM_AUDIO_RADIO_TIME)
            cli_printf("Time Updated");
        else
            cli_printf("Time Not Updated");

        show_time(&radio_all.time);
    }

    if (radio_all.valid & SXM_AUDIO_RADIO_DISPLAY) {

        if (radio_all.updated & SXM_AUDIO_RADIO_DISPLAY)
            cli_printf("Display Updated");
        else
            cli_printf("Display Not Updated");

        show_display(&radio_all.display);
    }

    if (radio_all.valid & SXM_AUDIO_RADIO_SIGNAL) {

        if (radio_all.updated & SXM_AUDIO_RADIO_SIGNAL)
            cli_printf("Signal Updated");
        else
            cli_printf("Signal Not Updated");

        cli_printf("Signal %d bars", radio_all.signal.bars);
        switch (radio_all.signal.antenna) {
            case SXI_ANTENNA_OK:
                cli_printf("Ant    %d Ok", radio_all.signal.antenna);
                break;
            case SXI_ANTENNA_DISCONNECTED:
                cli_printf("Ant    %d disconnected", radio_all.signal.antenna);
                break;
            case SXI_ANTENNA_SHORTED:
                cli_printf("Ant    %d shorted", radio_all.signal.antenna);
                break;
            default:
                cli_printf("Ant    %d ", radio_all.signal.antenna);
                break;
        }
        show_signal(&radio_all.signal);
    }

    if (radio_all.valid & SXM_AUDIO_RADIO_EVENT) {

        if (radio_all.updated & SXM_AUDIO_RADIO_EVENT) {
            cli_printf("Event Updated");
        } else {
            cli_printf("Event Not Updated");
        }

        show_event(&radio_all.event);
    }

    if (radio_all.valid & SXM_AUDIO_RADIO_SMCU_FW_UPDATE) {

        if (radio_all.updated & SXM_AUDIO_RADIO_SMCU_FW_UPDATE) {
            cli_printf("SMCU Apply status Updated");
        } else {
            cli_printf("SMCU Apply status Not Updated");
        }
        show_update_apply_status(&radio_all.smcu_update);
    }

    if (radio_all.valid & SXM_AUDIO_RADIO_CUDS_FW_UPDATE) {

        if (radio_all.updated & SXM_AUDIO_RADIO_CUDS_FW_UPDATE) {
            cli_printf("CUDS Apply status Updated");
        } else {
            cli_printf("CUDS Apply status Not Updated");
        }
        show_update_apply_status(&radio_all.cuds_update);
    }
    CLI_RET_INT(rc);

}

/*******************************************************************************
 *
 * Function    :  audio_get_radio_update_all_command
 *
 * Description :
 *
 *
 * Parameters  : mask - set given bit in the radio mask to determine which 
 *                      radio objects to return
 *
 * Returns     :
 *
 *
 *******************************************************************************/

static Value *audio_get_radio_update_all_command(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;
    int mask;

    ARG_INT(0, radio_update_all, mask);

    if ((rc = sxm_audio_update_radio_all(mask, &radio_all)) != SXM_E_OK) {
        CLI_RET_INT(rc);
    }

    if ((mask & SXM_AUDIO_RADIO_RADIO) && (radio_all.valid & SXM_AUDIO_RADIO_RADIO)) {

        if (radio_all.updated & SXM_AUDIO_RADIO_RADIO)
            cli_printf("Radio Updated");
        else
            cli_printf("Radio Not Updated");

        show_radio(&radio_all.radio);
    }


    if ((mask & SXM_AUDIO_RADIO_PACKAGE) && (radio_all.valid & SXM_AUDIO_RADIO_PACKAGE)) {

        if (radio_all.updated & SXM_AUDIO_RADIO_PACKAGE)
            cli_printf("Package Updated");
        else
            cli_printf("Package Not Updated");

        show_package(&radio_all.package);
    }

    if ((mask & SXM_AUDIO_RADIO_SUBS) && (radio_all.valid & SXM_AUDIO_RADIO_SUBS)) {

        if (radio_all.updated & SXM_AUDIO_RADIO_SUBS)
            cli_printf("Subscription Updated");
        else
            cli_printf("Subscription Not Updated");

        show_subscription(&radio_all.subscription);
    }


    if ((mask & SXM_AUDIO_RADIO_CAP_INOP_UPDATE) && (radio_all.valid & SXM_AUDIO_RADIO_CAP_INOP_UPDATE)) {

        if (radio_all.updated & SXM_AUDIO_RADIO_CAP_INOP_UPDATE)
            cli_printf("CAP OP Status Updated");
        else
            cli_printf("CAP OP Status Not Updated");

        if (radio_all.CAPStatus == SXM_CAPFW_INOPERABLE) {
            cli_printf("CAP is Inoperable");
        }
        else {
            cli_printf("CAP is Operable");
        }
    }
    

    if ((mask & SXM_AUDIO_RADIO_TIME) && (radio_all.valid & SXM_AUDIO_RADIO_TIME)) {

        if (radio_all.updated & SXM_AUDIO_RADIO_TIME)
            cli_printf("Time Updated");
        else
            cli_printf("Time Not Updated");

        show_time(&radio_all.time);
    }

    if ((mask & SXM_AUDIO_RADIO_DISPLAY) && (radio_all.valid & SXM_AUDIO_RADIO_DISPLAY)) {

        if (radio_all.updated & SXM_AUDIO_RADIO_DISPLAY)
            cli_printf("Display Updated");
        else
            cli_printf("Display Not Updated");

        show_display(&radio_all.display);
    }

    if ((mask & SXM_AUDIO_RADIO_SIGNAL) && (radio_all.valid & SXM_AUDIO_RADIO_SIGNAL)) {

        if (radio_all.updated & SXM_AUDIO_RADIO_SIGNAL)
            cli_printf("Signal Updated");
        else
            cli_printf("Signal Not Updated");

        cli_printf("Signal %d bars", radio_all.signal.bars);
        switch (radio_all.signal.antenna) {
            case SXI_ANTENNA_OK:
                cli_printf("Ant    %d Ok", radio_all.signal.antenna);
                break;
            case SXI_ANTENNA_DISCONNECTED:
                cli_printf("Ant    %d disconnected", radio_all.signal.antenna);
                break;
            case SXI_ANTENNA_SHORTED:
                cli_printf("Ant    %d shorted", radio_all.signal.antenna);
                break;
            default:
                cli_printf("Ant    %d ", radio_all.signal.antenna);
                break;
        }
        show_signal(&radio_all.signal);
    }

    if ((mask & SXM_AUDIO_RADIO_EVENT) && (radio_all.valid & SXM_AUDIO_RADIO_EVENT)) {

        if (radio_all.updated & SXM_AUDIO_RADIO_EVENT) {
            cli_printf("Event Updated");
        } else {
            cli_printf("Event Not Updated");
        }

        show_event(&radio_all.event);
    }

    if ((mask & SXM_AUDIO_RADIO_SMCU_FW_UPDATE) && (radio_all.valid & SXM_AUDIO_RADIO_SMCU_FW_UPDATE)) {

        if (radio_all.updated & SXM_AUDIO_RADIO_SMCU_FW_UPDATE) {
            cli_printf("SMCU Apply status Updated");
        } else {
            cli_printf("SMCU Apply status Not Updated");
        }
        show_update_apply_status(&radio_all.smcu_update);
    }

    if ((mask & SXM_AUDIO_RADIO_CUDS_FW_UPDATE) && (radio_all.valid & SXM_AUDIO_RADIO_CUDS_FW_UPDATE)) {

        if (radio_all.updated & SXM_AUDIO_RADIO_CUDS_FW_UPDATE) {
            cli_printf("CUDS Apply status Updated");
        } else {
            cli_printf("CUDS Apply status Not Updated");
        }
        show_update_apply_status(&radio_all.cuds_update);
    }

    if (mask == 0) {
        cli_printf("No radio items selected");
    }

    CLI_RET_INT(rc);

}

static Value *cli_get_cat_list_command(CliParserDesc parserDesc, int si) {
    SXMAudioCategoryList catList;
    int rc;
    uint x;
    BOOL subscribedSidOnlyFiter;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    ARG_INT(0, audio_catlist_filter, subscribedSidOnlyFiter);

    rc = sxm_audio_extract_category_list_filtered(&catList, subscribedSidOnlyFiter);
    /* display wbmd category list */
    if (rc == SXM_E_OK) {
        for (x = 0; x < catList.count; x++) {
            cli_printf("Category %d, ID = %d, name = %s", x, catList.cat[x].id, catList.cat[x].catl);
        }
    }
    else {
        cli_sdk_error("Failed to extract list", rc);
    }

    CLI_RET_INT(rc);
}

/************************************/
/* AUDIO8 COMMANDS                  */
/************************************/
static Value *help_command(CliParserDesc, int);

static Prefix commands[] = {
    {"help", help_command, "print this text"},
    {"startsdk", cli_audio_start_sdk_command, "start the SDK service"},
    {"start", cli_audio_start_command, "[debug] start the audio service"},
    {"startr", cli_audio_start_retrofit_command, "[debug] start the audio service for Legacy Retrofit" },
    {"startwbmd", cli_audio_start_wbmd_command, "[debug] start the audio service for internal WBMD processing" },
    {"status", cli_audio_status_command, "show the status of the audio module"},
    {"stop", cli_audio_stop_command, "[power mode] stop the audio service"},
    {"tune", cli_audio_tune_command, "[sid] tune to a sid"},
    {"tunech", cli_audio_tune_command_ch, "[ch] tune to a channel" },
    {"tuneadv", audio_tune_command_adv, "advanced tune to a channel [catup][catdown][catupu][cutdownu][chup][chdown][[chequ][ch#]][[sidequ][sid#]][sidup][siddown]" },
    {"chnlock", audio_chan_lock_command, "lock list of sids" },
    {"chnlockget", audio_chan_get_lock_command, "get the list of locked sids" },
    {"chnskip", audio_chan_skip_command, "skip list sids" },
    {"chnskipget", audio_chan_get_skip_command, "get the list of skipped sids" },
    {"tunesten", audio_enable_tune_start_command, "Enable Tune Start" },
    {"tunestds", audio_disable_tune_start_command, "Disable Tune Start" },
    {"setfav", audio_set_smart_favorite_command, "set smart favorite [count of sf], [list of sf sids]" },
    {"chbrowse", audio_channel_browse_command, "browse channels [browse_type(0-bysid,1-bych,2-nchincat,3-pchincat,4-1stchinnextcat,5-1stchinprevcat)][chnOrSid][catId][overrides]" },
    {"scanst", audio_channel_scan_all_chn_command, "[play seconds] start channel scan for all channels"},
    {"scancat", audio_channel_scan_cat_command, "[play seconds (2 - 15 seconds)] [cat id] scan channel in a given category"},
    {"scanlist", audio_channel_scan_list_command, " [play seconds (2 - 15 seconds)] [count of channel] [list of sids] channel list scan"},
    {"scan1cat", audio_channel_scan_first_channel_in_cat_command, "[play seconds (2 - 15 seconds)] scan the first channel in each category"},
    {"scanfwd", audio_channel_scan_forward_command, "forward  scan direction"},
    {"scanrev", audio_channel_scan_reverse_command, "reverse scan direction"},
    {"scansp", audio_channel_scan_stop_command, "stop channel scan"},\
    {"scanabt", audio_channel_scan_abort_command, "abort channel scan"},
    {"unmute", cli_audio_unmute_command, "audio unmute"},
    {"mute", cli_audio_mute_command, "audio mute"},
    {"volume", cli_audio_set_volume_command, "[volume] Set the volume" },
    {"content", cli_audio_update_content_command, "update content: params: SID (required) mask (optional)"},
    {"showcontent", cli_audio_content_command, "show content for SID: params: SID"},
    {"chnlist", audio_channel_list_command, " get channel list command [category]"},
    {"chnidlist", audio_channel_id_list_command, " get channel ID list command [category]"},
    {"chnidNamelist", audio_channel_id_name_list_command, " get channel ID/Name list command [category]"},
    {"catfilter", cli_audio_get_filtercat_command, "get category and filter for subscriber channel [category] [filter flag]"},
    {"catlist", audio_category_list_command, " get category list command"},
    {"cat", audio_category_command, " get category command [category]"},
    {"catwbmd", audio_category_command_wbmd, "Get category command [category][(filter subsribed sid's) 1-yes 0 - no]"},
    {"catlistwbmd", audio_category_list_command_wbmd, "Get category list command [(filter subsribed sid's) 1-yes 0 - no]"},
    {"getcatlistf", cli_get_cat_list_command, "Get list of categories with SIDs filtered by subscribed SID [(filter subsribed sid's) 1-yes 0 - no]" },
    {"scatwbmd", audio_supercategory_command_wbmd, "Get super category command [supercategory]"},
    {"scatlistwbmd", audio_supercategory_list_command_wbmd, "Get supercategory list command"},
    {"chnlistwbmd", audio_channel_list_command_wbmd, "Get channel list for a specific category [category]"},
    {"chnwbmd", audio_channel_command_wbmd, "Get channel for a specific sid [sid][subFiter 0-no 1-yes][bckgnd 0-light 1-dark]"},
    {"contentwbmdnowplay", cli_audio_update_content_wbmd_now_play_command, "update now playing content: params: background (optional)"},
    {"contentwbmd", cli_audio_update_contentwbmd_command, "update content: params: SID (required) Subscribe Filter (optional) background (optional)"},
    {"radrad",cli_audio_get_radio_radio_command,"Get SXMRadioObject" },
    {"radpack",audio_get_radio_package_command,"Get SXMAudioPackageObject"},
    {"radsub",cli_audio_get_radio_subscription_command, "Get SXMAudioSubscriptionObject"},
    {"radtime",cli_audio_get_radio_time_command, "Get SXMAudioTimeObject"},
    {"radsig",cli_audio_get_radio_signal_command, "Get SXMAudioSignalObject"},
    {"radauth",cli_audio_get_radio_auth_status_command, "Get SXMAudioAuthStatusObject" },
    {"radcap",cli_audio_get_radio_cap_status_command, "Get SXMAudioCAPFWOpObject" },
    {"radauthdtl",cli_audio_get_radio_auth_detailed_status_command, "Get SXMAudioAuthDetailedStatusObject" },
    {"raddisplay",cli_audio_get_radio_display_command,"Get SXMAudioDisplayObject" },
    {"radevent",audio_get_radio_event_command,"Get SXMAudioEventObject"},
    {"radselpack",cli_audio_select_package_command,"select factory activation package [command] [index]" },
    {"diagsigen",cli_audio_enable_diag_signal_command, "Enable Diagnostic Signal Status" },
    {"overset",cli_audio_set_overrides_command, "Set Audio Overrides, order skp, lck, mat, uns, unr" },
    {"overget",cli_audio_get_overrides_command, "Set Audio Overrides" },
    {"overcheck",cli_audio_check_overrides_command, "Check a list of SIDs for valid SIDs (no attributes or overridden)" },
    {"diagsigds",cli_audio_disable_diag_signal_command, "Disable Diagnostic Signal Status" },
    {"usercatset",cli_audio8_set_usercat_command, "Set Audio User Category param: userCatId, userCatName, userCatSidMapList" },
    {"usercatget",cli_audio8_get_usercat_command, "Get Audio User Category param: userCatId" },
    {"usercatdel",cli_audio8_del_usercat_command, "Delete Audio User Category param: userCatId" },
    {"showsid",cli_audio8_show_sid_command, "Show current tuned SID" },
    {"hap", hap_command, "Host Audio Playback commands" },
    {"amt", amt_command, "Audio Mode Tracker commands" },
    {"ir", ir_command, "Instant Replay commands" },
    {"sf", sf_command, "Sports Flash commands" },
    {"tm", tm_command, "TuneMix commands" },
    {"cs", cs_command, "Channel Scan commands" },
    {"seek", seek_command, "Seek commands" },
    { "radall",audio_get_radio_all_command,"Get all the radio objects"},
    { "radupdate",audio_get_radio_update_all_command,"Get all the radio objects requested by a filter mask [mask]"},
    { "gz", gz_command, "Game Zone commands" },
    { "cacontset", ca_container_set_command, "CA container set [numOfBytes] [Data Payload]"},
    { "caauthget", ca_authpellet_get_command, "CA authorization pellet get" },
    { "caipauth", ca_ipauth_get_command, "CA ip authentication get [challenge request]" },
    { "cuds", cli_cuds_command, "CUDS commands" },
#if SXM_USE_SMCU8
    { "updatemod", cli_audio_update_module_command, "Update Module [COP File or empty string] [CAP File or empty string]" },
    { "updatemodcb", cli_audio_update_module_with_callback_command, "Update Module with alternate callback [COP File or empty string] [CAP File or empty string]" },
    { "updatestatus", cli_audio_update_module_status_command, "Read Update Module status" },
    { "updateradio", cli_audio_update_module_radio_command, "Read Radio data" },
#endif
    {NULL, NULL, NULL }
};

/*******************************************************************************//**
 *
 * \brief Display Audio commands and brief descriptions.
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static Value *help_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

/*******************************************************************************//**
 *
 * \brief
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
Value *cli_audio_command(CliParserDesc parserDesc, int si) {

    return cli_parser_dispatch(parserDesc, "audio", si, commands);
}


#endif /* !SXM_USE_GEN8 */


