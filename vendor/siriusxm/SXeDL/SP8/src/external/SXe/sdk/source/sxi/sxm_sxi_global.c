/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
*
*   $Workfile:      sxm_sxi_global.c $
*   $Author(s):     Leslie French (refactoring by Victor Abreu)$
*   $Creation Date: 01/22/2014 $
*
*   DESCRIPTION
*
*
********************************************************************************/

#include "sxm_build.h"

#if (!SXM_USE_GEN8)

#define DEBUG_VAR sxm_sxi_debug_level
#define DEBUG_TAG "sxi_glob"

/*==========================> INCLUDES <=======================================*/

#include <sxm_sdk.h>
#include <util/sxm_common_internal.h>
#include <gamezone/sxm_gz_incl.h>
#include <tandwnow/sxm_twn_incl.h>
#include "sxm_sf_defs.h"
#include <sportsflash/sxm_sf_incl.h>
#include <util/sxm_iomanager_internal.h>

#if SXM_USE_GMD
    #include "sxm_gmd.h"
#endif

#if SXM_USE_WBMD
    #include <sxm_wbmd.h>
#endif

#if SXM_USE_SUBNOTIFICATION
    #include "sxm_sn_defs.h"
#endif

#ifndef WIN32
    #include <unistd.h>
#endif

#include <util/sxm_noname_internal.h>
#include "sxm_sxi_internal.h"
#include "sxm_sxi.h"

/*==========================> DEFINITION <====================================*/

/*************************/
/* SXI GLOBAL STATUS     */
/*************************/
/* used to report the state of the SXI thread to 
the higher layer. Is it running or stopped ?  */
static SXMStatus status = {SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN};

/*************************/
/* SXI CYCLE INDEX ROOT  */
/* DATA                  */
/*************************/
/* sports league global metadata */
#define lc           root->u[0]
#define l_coll_      root->u[1]
#define l_coll       (const int)l_coll_
#define l_coll_s(_v) l_coll_ = (uint)(_v)

/* sports team global metadata */
#define tc           root->u[2]
#define t_coll_      root->u[3]
#define t_coll       (const int)t_coll_
#define t_coll_s(_v) t_coll_ = (uint)(_v)

/* traffic city global metadata */
#define uc           root->u[4]
#define u_coll_      root->u[5]
#define u_coll       (const int)u_coll_
#define u_coll_s(_v) u_coll_ = (uint)(_v)

/* preset (featured favorite) global metadata */
#define pc           root->u[6]
#define p_coll_      root->u[7]
#define p_coll       (const int)p_coll_
#define p_coll_s(_v) p_coll_ = (uint)(_v)

/* channel extended metadata */
#define chc           root->u[10]
#define ch_coll_      root->u[11]
#define ch_coll       (const int)ch_coll_
#define ch_coll_s(_v) ch_coll_ = (uint)(_v)


/*************************/
/* SXI CYCLE SECTION     */
/* DATA                  */
/*************************/

typedef struct {
    ushort ver;                 /* version of the channel extended metadata */
    SXMChannelExt ce;           /* extended channel metadata */
} SXMChannelExtVer;

/*************************/
/* SXI CYCLE FILE FORMAT */
/*************************/
typedef struct {
    SXMCFileRootBlock g;
    CSECT(SXMLeague, league, MAX_LEAGUE) p0;
    CSECT(SXMTeam, team, MAX_TEAM) p1;
    CSECT(SXMTraffic, traffic, MAX_TRAFFIC) p2; 
    CSECT(SXMPreset, preset, MAX_PRESET) p3; 
    CSECT(SXMChannelExtVer,ce_metadata,MAX_CHAN) p5;
}SXICycle;

/**********************************/
/* SXI CYCLE FILE SIZE IN BLOCKS  */
/**********************************/
#define SXI_CFILE_BLOCKS        (sizeof(SXICycle) >> 9)

/***************************/
/* AUDIO CHANNEL           */
/* (Chan & track metadata) */
/***************************/
typedef struct {
    /* channel basic metadata like channel number, channel names,...,etc */
    SXMChannelBas cb;                       //  BIT(0)

    /* normal PAD data like artist name, song title,...,etc  */
    SXMPad p;                               //  BIT(1)

    /* lookahead PAD data */
    SXMLAPad l;                             //  BIT(2)
    
    byte valid;
}AudioChannel;


typedef struct {
    BOOL valid;

    /* channel basic metadata like channel number, channel names,...,etc */
    SXMChannelBas cb;

    /* normal PAD data like artist name, song title,...,etc  */
    SXMPad p;                               
}ChannelScanPad;

/*************************/
/* AUDIO BROWSE          */
/*************************/
/* Audio tune channel */
typedef struct {

    /* indication code from channel selection indication */
    byte code;                              //  BIT(0)

    /* sid of the tune channel */
    ushort sid;

    /* channel number, channel name,...,etc */
    SXMChannelBas cb;                       //  BIT(0)

    /* channel extended metadata - (channel descriptions, channel list order, play on select,...) */
    SXMChannelExt ce;

    /* normal PAD data like artist name, song title,...,etc  */
    SXMPad p;                               //  BIT(0)

    byte valid;
}AudioBrowse;



/*************************/
/* REPLAY                */
/*************************/
typedef struct {
    //  the Instant-Replay Song/Track Currently Playing (IR stream is active)
    SXMTrackIdStatus is;                    //  BIT(0) - SXI_IR_PLAYBACK_METADATA_IND
    SXMChannelBas cb;                       //  BIT(0) - SXI_IR_PLAYBACK_METADATA_IND
    SXMChannelExt ce;                       //  BIT(0) - SXI_IR_PLAYBACK_METADATA_IND
    SXMPad p;                               //  BIT(0) - SXI_IR_PLAYBACK_METADATA_IND
    SXMReplay r;                            //  BIT(1) - SXI_IR_PLAYBACK_INFO_IND

    //  the Instant-Replay Songs/Tracks Stored in IR Buffer.
    SXMTrackIdStatus ris;                   //  BIT(2) - SXI_IR_RECORD_METADATA_IND
    SXMChannelBas rcb;                      //  BIT(2) - SXI_IR_RECORD_METADATA_IND
    SXMChannelExt rce;                      //  BIT(2) - SXI_IR_RECORD_METADATA_IND
    SXMPad rp;                              //  BIT(2) - SXI_IR_RECORD_METADATA_IND
    SXMTrackDur rd;                         //  BIT(2) - SXI_IR_RECORD_METADATA_IND
    SXMReplayInfo ri;                       //  BIT(3) - SXI_IR_RECORD_INFO_IND


    // Bulletins  status (for example Traffic/Weather Now).
    SXMBulletinStatus bs;                   //  BIT(4) - SXI_BULLETIN_STATUS_IND

    // Flash status (Sports Flash)
    SXMFlashStatus fs;                      //  BIT(5) - SXI_FLASH_IND

    byte valid;
}Replay;

/*==========================> STATIC PARAMETERS <==============================*/

/*************************/
/* CFILE HANDLER         */
/*************************/
static void sxi_cfile_stop(void);
static int sxi_cfile_commit(SXMIOStat *pStat);
static int sxi_save_data(SXMIOStat *pStat, void *pArg);

static SXICycle *cycle = NULL;
static SXMCFile *cfile = NULL;
static uint cfile_sections_update = 0U;
static const SXMIOManagerRegInfo gsRegInfo =
    { &sxi_save_data, NULL, sizeof(SXICycle), DEBUG_TAG };

/* sports league global metadata */
static ushort leaguever;
static ushort lcount;

/* sports team global metadata */
static ushort teamver;
static ushort tcount;

/* traffic city global metadata */
static ushort trafficver;
static ushort ucount;

/* preset (featured favorite) global metadata */
static ushort presetver;
static ushort pcount;

/* channel extended metadata */
static ushort chanver;
static ushort chcount;

#define IS_SELECTABLE(attr) \
    (!((attr) & SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE) && \
     ((attr) & (SXI_CHAN_ATTRIBUTE_FREE_TO_AIR | SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED)) != SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED)

#define HAS_METADATA(sid) \
    (chanver != 0xffffu && ce_metadata != NULL && ce_metadata[sid].ver == chanver && ce_metadata[sid].ce.valid != NO_EXT_CHANNEL_METADATA)

#define CH_META_COLLECT_TIMEOUT_INIT 6  /* number of TimeInds without ChanMetadataInd between them to abort the Channel Metadata collection ~= (CH_META_COLLECT_TIMEOUT-1) minutes */

static ushort ch_sel_no_meta_cnt;       /* number of selectable channels without metadata */
static ushort ch_meta_collect_timeout;  /* channel metadata collection timeout in TimeInd indications */

/*************************/
/* CFILE POINTERS        */
/*************************/
static SXMCFileRootBlock *root = NULL;
static SXMLeague *league = NULL;
static SXMTeam *team = NULL;
static SXMTraffic *traffic = NULL;
static SXMPreset *preset = NULL;
static SXMChannelExtVer *ce_metadata = NULL;

/*************************/
/* CATEGORY LIST         */
/*************************/
static SXMCategory category[SXI_CATID_MAX_NUM_CNT];
static SXMCategory category_allchan;

/*************************/
/* AUDIO CHANNEL         */
/*************************/
static AudioChannel channel[SXI_SP_MAX_SID_CNT];
/* This flag indicates that the lineup has been fully received.
 * Once it's moved to TRUE the application will start getting
 * notification about incremental updates for the channels
 * via ADD/REMOVE/MODIFY callbacks.
 */
static BOOL bIsLineupReceived = FALSE;

/*************************/
/* CHANNEL SCAN_PAD      */
/*************************/
static ChannelScanPad chscanpad;

/*************************/
/* CHANNEL TUNE          */
/*************************/
static AudioTune audtune;

/*************************/
/* CHANNEL TUNE          */
/*************************/
static AudioTune audbrowse;

/*************************/
/* DMI LIST              */
/*************************/
static SXMDMIList *dmis[SXI_SP_MAX_DSI_CNT];

/*****************************/
/* NORMAL REPORT OBJECTS     */
/*****************************/
static uint dvalid = 0;
static SXMDisplay display;                  //  BIT(1)
static SXMEvent event;                      //  BIT(2)
static SXMFactory fa;                       //  BIT(3)
static SXMGPS gps;                          //  BIT(4)
static SXMLink sxm_link;                    //  BIT(5)
static SXMPackage package;                  //  BIT(6)
static SXMRadio radio;                      //  BIT(7)
static SXMSignal sxm_signal;                //  BIT(9)
static SXMSubscription subs;                //  BIT(10)
static SXMTime sxmtime;                     //  BIT(11)
static SXMPwrMode pwrmode;                  //  BIT(12)
                                            //  BIT(13)
static SXMScanItems scanitems;              //  BIT(14)
static SXMIPDeviceAuth ipauth;              //  BIT(15)
static SXMAuthState  authstate;             //  BIT(16)


static Replay replay;                       //  instant-replay feature (songs/tracks stored in SXM Module SRAM)

/******************************/
/* GLOBAL METADATA OBJECTS    */
/******************************/
static SXMLeague ll;
static SXMPreset pp;
static SXMTeam tt;
static SXMTraffic uu;

/******************************/
/* ENGINEERING REPORT OBJECTS */
/******************************/
static uint evalid = 0;
static SXMEngAudioDecoder eng_audio_dec;    //  BIT(0)
static SXMEngDataLayer eng_data;            //  BIT(1)
static SXMEngDebug eng_debug;               //  BIT(2)
static SXMEngDecoder eng_dec;               //  BIT(3)
static uint eng_mfc;                        //  BIT(4)
static SXMEngOffset eng_offset;             //  BIT(5)
static SXMEngPipe eng_pipe;                 //  BIT(6)
static SXMEngQuality eng_quality;           //  BIT(7)
static SXMEngQueue eng_queue;               //  BIT(8)
static SXMEngUPC eng_upc;                   //  BIT(9)
static SXMEngMemory eng_memory;             //  BIT(10)


/******************************/
/* CATEGORY valid FLAGS       */
/******************************/
static uint cat_valid[SXM_CATEGORY_MAP_SIZE];

/******************************/
/* UPDATE MUTEX               */
/******************************/
/* The update lock must be held by any thread that wants to 
read or update a global SXi data structure.  This ensures that a 
thread extracting the data will see a consistent structure */
static SXMMutex_t update = SXM_PAL_MUTEX_INITIALIZER;

extern int sxm_decode_pid(uint pid, SXMPid *out);

/***************************************************************************//**
* This function initializes the sxi global mask which indicates 
* when a reporting object like AudioPad (artist name, song title,
* content,..) is available or valid for the higher thread (application layer) 
* to receive the reporting object 
*
* \param[in] initStorage initialize c-file related variables
*
*******************************************************************************/

static void sxm_sxi_global_init(BOOL initStorage) {

    int i;

    /* get the update mutex. This prevents conflicts when purging Cfiles 
     and higher thread accessing the same Cfiles */
    LOCK(update);

    /*************************/
    /* CHANNEL METADATA      */
    /*************************/
    /* since the SXM module is powered down, the channel lineup 
    (artist name, song title...,etc is no longer valid */
    for(i = 0; i < SXI_SP_MAX_SID_CNT; i++) {

        /* track extended metadata initialization */
        channel[i].p.m.valid = 0;
        channel[i].l.m.valid = 0;

        /* channel is not available in the lineup */
        channel[i].valid = 0;
    }
    /* No lineup */
    bIsLineupReceived = FALSE;
    ch_sel_no_meta_cnt = 0;
    ch_meta_collect_timeout = 0;

    /*************************/
    /* CHANNEL TUNE          */
    /*************************/
    audtune.code = IC_CHAN_UNAVAIL;
    audtune.sid = 0;
    audtune.valid = 0;
    audtune.ce.valid = 0;
    audtune.p.m.valid = 0;

    /*************************/
    /* CHANNEL BROWSE        */
    /*************************/
    audbrowse.code = IC_NO_CHAN;
    audbrowse.sid = 0;
    audbrowse.valid = 0;
    audbrowse.ce.valid = 0;
    audbrowse.p.m.valid = 0;

    /*************************/
    /* SIGNAL                */
    /*************************/
    sxm_signal.valid = 0;

    /*************************/
    /* DMI LIST              */
    /*************************/
    /* since the SXM module is powered down, the DMI for each given data service (DSI)
    is no longer valid */
    for(i = 0; i < SXI_SP_MAX_DSI_CNT; i++) {
        if(dmis[i] != NULL) {
            sxe_free(dmis[i]);
            dmis[i] = NULL;
        }
    }
    
    /*************************/
    /* REPLAY                */
    /*************************/
    /* since the SXM module is powered down, the replay buffer list is no longer 
    valid */
    replay.valid = 0;
    replay.ce.valid = 0;
    replay.rce.valid = 0;

    /*****************************/
    /* NORMAL REPORT OBJECTS     */
    /*****************************/
    /* since SXM module is powered down, the normal reporting objects like 
    SXMSignal, SXMSubscription, SXMEvent,..., etc are no longer valid */
    dvalid = 0;

    /******************************/
    /* ENGINEERING REPORT OBJECTS */
    /******************************/
    /* since the SXM module is powered down, the engineering reporting objects 
    like SXMEngAudioDecoder, SXMEngDataLayer, ..,etc are no longer valid */
    evalid = 0;

    /******************************/
    /* CATEGORY valid FLAGS       */
    /******************************/
    /* since the SXM module is powered down, the category names are no longer valid */
    memset(cat_valid,0,sizeof(cat_valid));

    /* Reset epoch bias */
    sxm_sxe_time_set_epoch_bias(0);

    /******************************/
    /* C-FILE                     */
    /******************************/
    if (initStorage == TRUE) {
        /* Initialize c-file commit triggers */
        cfile_sections_update = 0U;

        cfile = NULL;
        root = NULL;
        cycle = NULL;

        league = NULL;
        team = NULL;
        traffic = NULL;
        preset = NULL;
        ce_metadata = NULL;
    }

    /* done and allow higher thread access to Cycle file */
    UNLOCK(update);

    return;
}

/*******************************************************************************
*
* Function    : sxm_sxi_init_chan_extmetadata_ver
*
* Description : This function initializes the channel metadata version number 
*               for each channel.
*
* Parameters  : None.
*
*
* Returns     : None.
*
*******************************************************************************/

static void sxm_sxi_init_chan_extmetadata_ver(void) {

    ushort i;

    /* initialize the extended channel metadata mask 
    (channel descriptions, channel list order, play on select,...)*/
    for(i = 0; i < SXI_SP_MAX_SID_CNT; i++) {
        ce_metadata[i].ver = (ushort) -1;
    }
}


/*******************************************************************************
*
* Function    : sxm_sxi_set_chan_extmetadata_vaild_mask
*
* Description : This function sets the channel metadata version number 
*               for each channel.
*
* Parameters  : None.
*
*
* Returns     : None.
*
*******************************************************************************/

static void sxm_sxi_set_chan_extmetadata_vaild_mask(ushort ver) {

    ushort i;

    /* initialize the extended channel metadata mask 
    (channel descriptions, channel list order, play on select,...)*/
    for(i = 0; i < SXI_SP_MAX_SID_CNT; i++) {
        
        if(ce_metadata[i].ver != ver)
            ce_metadata[i].ce.valid = 0;
    }
}

/*******************************************************************************
*
* Function    : sxm_sxi_set_selectable_chan_without_metadata_counter
*
* Description : This function sets the counter of selectable channels without metadata.
*
* Parameters  : None.
*
*
* Returns     : None.
*
*******************************************************************************/
static void sxm_sxi_set_selectable_chan_without_metadata_counter(void) {

    ushort i;

    ch_sel_no_meta_cnt = 0;
    for (i = 1; i < SXI_SP_MAX_SID_CNT; i++) {  /* sid 0 is ignored */
        if (ISBITSET(channel[i].valid, 0) && IS_SELECTABLE(channel[i].cb.attr) && !HAS_METADATA(i)) {
            ch_sel_no_meta_cnt++;
        }
    }
}


/*******************************************************************************
*
* Function    : load_default_metadata
*
* Description : This function opens and loads TFile data for SXI Sports League
*               table, Sports Team table, Traffic/Weather City table. 
*
* Parameters  : None 
*
* Returns     : status -    SXM_E_OK for successful reading
*                           SXM_E_BAD_DB for unsupported TFile
*                           SXM_E_CORRUPT for corrupted TFile
*                           SXM_E_NOENT cannot open TFile
*                           SXM_E_NOMEM insufficient memory
*
*******************************************************************************/
static int load_default_metadata(void) {
    SXMTFile *metadef = NULL;
    const void *block= NULL;
    int ret = SXM_E_OK;

    switch(0) { default: {
        uint schema, bsize;
        size_t blocks, size;
        int rc;
        const SXIRootHeader *metaroot;

        metadef = sxm_tfile_open(SXI_TFILE_TYPE,
                                 SXI_MODULE_MANE,
                                 SXI_TFILE_NAME, "rb",
                                 SXI_FILE_FORMAT,
                                 &schema, &ret);

        if ((ret != SXM_E_OK) || (metadef == NULL)) {
            ERROR_PKT("Failed to open sxi metadata file: %s",
                      sxm_sdk_format_result(ret));
            break;
        }

        if (schema != SXI_TFILE_SCHEMA_VERSION) {
            ERROR_PKT("Sxi metadata file unsupported"
                      " schema version: %u", schema);
            ret = SXM_E_BAD_DB;
            break;
        }

        metaroot = (const SXIRootHeader *)sxm_tfile_root(metadef);
        if (NULL == metaroot) {
            ret = SXM_E_BAD_DB;
            ERROR_PKT("Failed to load root block");
            break;
        }

        bsize = sxm_tfile_bsize(metadef);

        DEBUG_PKT("Metadata file version: %u, block size: %u",
                  metaroot->version, bsize);

        if (trafficver == (ushort)(-1)) {
            // loading traffic markets
            size = metaroot->meta_map[SXI_TFILE_SECT_TRAFFIC].count * sizeof(SXMTraffic);
            blocks = (size + bsize - 1) / bsize;
            block = sxm_tfile_alloc_and_read(metadef, metaroot->meta_map[SXI_TFILE_SECT_TRAFFIC].idx, (uint)blocks, NULL, &rc);
            if (!block) {
                DEBUG_PKT("Failed to read default traffic data, rc=%d", rc);
                break;
            }
            memcpy(traffic, block, size);
            trafficver = 
                metaroot->meta_map[SXI_TFILE_SECT_TRAFFIC].version;
            ucount = 
                metaroot->meta_map[SXI_TFILE_SECT_TRAFFIC].count;

            DEBUG_PKT("Loaded traffic markets data ver %u, count %u",
                      trafficver, ucount);

            sxe_free((void*)block);
            block = NULL;
        }

        if (leaguever == (ushort)(-1)) {
            size = metaroot->meta_map[SXI_TFILE_SECT_LEAGUES].count * sizeof(SXMLeague);
            blocks = (size + bsize - 1) / bsize;
            block = sxm_tfile_alloc_and_read(metadef, metaroot->meta_map[SXI_TFILE_SECT_LEAGUES].idx, (uint)blocks, NULL, &rc);
            if (!block) {
                ERROR_PKT("Failed to read default leagues data (rc=%d)", rc);
                break;
            }
            memcpy(league, block, size);
            leaguever = 
                metaroot->meta_map[SXI_TFILE_SECT_LEAGUES].version;
            lcount = 
                metaroot->meta_map[SXI_TFILE_SECT_LEAGUES].count;

            DEBUG_PKT("Loaded leagues data ver %u, count %u",
                      leaguever, lcount);

            sxe_free((void*)block);
            block = NULL;
        }

        if (teamver == (ushort)(-1)) {
            size = metaroot->meta_map[SXI_TFILE_SECT_TEAMS].count * sizeof(SXMTeam);
            blocks = (size + bsize - 1) / bsize;
            block = sxm_tfile_alloc_and_read(metadef, metaroot->meta_map[SXI_TFILE_SECT_TEAMS].idx, (uint)blocks, NULL, &rc);
            if (!block) {
                ERROR_PKT("Failed to read default teams data (rc=%d)", rc);
                break;
            }
            memcpy(team, block, size);
            teamver = 
                metaroot->meta_map[SXI_TFILE_SECT_TEAMS].version;
            tcount = 
                metaroot->meta_map[SXI_TFILE_SECT_TEAMS].count;

            DEBUG_PKT("Loaded teams data ver %u, count %u",
                      teamver, tcount);
            sxe_free((void*)block);
            block = NULL;
        }
    }}

    if (metadef != NULL) {
        sxm_tfile_close(metadef);
    }

    return ret;
}


/*******************************************************************************
*
* Function    : sxm_sxi_cfile_start
*
* Description : This function opens and loads Cfile data for SXI Sports League table,
*               Sports Team table, Traffic/Weather City table, and featured favorite table. 
*
*
* Parameters  : None 
*
*
* Returns     : status -    SXM_E_NOENT for failure or SXM_E_OK for successful 
*                           initialization which is reading and loading Cfile. 
*
*******************************************************************************/

static int sxm_sxi_cfile_start(void) {

    int rc;
    SXMCFileValidationResult validationResult = SXM_CFILE_INVALID;

    LOCK(update);

    cfile = sxm_cfile_open_validated(SXI_MODULE_MANE,
                                     SXI_CFILE_NAME, sizeof(SXICycle),
                                     (ptr*)&cycle, SXI_FILE_FORMAT,
                                     SXI_CFILE_SCHEMA_VERSION,
                                     &validationResult, &rc);
    if (NULL != cfile) {

        /* pointer to the root block */
        root = &cycle->g;

        /* Check validation result */
        if (SXM_CFILE_PARTIALY_VALID == validationResult) {
            /* check 1: league base section */
            if (sxm_cfile_check(root, SECTION_LEAGUE, FALSE) == 0) {
                /* corruption detected on league section */
                rc = sxm_cfile_clear_section(root, SECTION_LEAGUE);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:LEAGUE", SECTION_LEAGUE);

                    /* make sure it will be on the file system after this clear op */
                    BITSET(cfile_sections_update, SECTION_LEAGUE);
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:LEAGUE", SECTION_LEAGUE);
                }
            }

            /* check 1:  team base section */
            if ((SXM_E_OK == rc) &&
                (sxm_cfile_check(root, SECTION_TEAM, FALSE) == 0)) {
                /* corruption detected on team section */
                rc = sxm_cfile_clear_section(root, SECTION_TEAM);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:TEAM", SECTION_TEAM);

                    /* make sure it will be on the file system after this clear op */
                    BITSET(cfile_sections_update, SECTION_TEAM);
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:TEAM", SECTION_TEAM);
                }
            }

            /* check 1:  traffic base section */
            if ((SXM_E_OK == rc) &&
                (sxm_cfile_check(root, SECTION_TRAFFIC, FALSE) == 0)) {
                /* corruption detected on traffic section */
                rc = sxm_cfile_clear_section(root, SECTION_TRAFFIC);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:TRAFFIC", SECTION_TRAFFIC);

                    /* make sure it will be on the file system after this clear op */
                    BITSET(cfile_sections_update, SECTION_TRAFFIC);
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:TRAFFIC", SECTION_TRAFFIC);
                }
            }

            /* check 1:  preset base section */
            if ((SXM_E_OK == rc) &&
                (sxm_cfile_check(root, SECTION_PRESET, FALSE) == 0)) {
                /* corruption detected on preset section */
                rc = sxm_cfile_clear_section(root, SECTION_PRESET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:PRESET", SECTION_PRESET);

                    /* make sure it will be on the file system after this clear op */
                    BITSET(cfile_sections_update, SECTION_PRESET);
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:PRESET", SECTION_PRESET);
                }
            }


            /* check 1:  channel base section */
            if ((SXM_E_OK == rc) &&
                (sxm_cfile_check(root, SECTION_CHAN, FALSE) == 0)) {
                /* corruption detected on channel section */
                rc = sxm_cfile_clear_section(root, SECTION_CHAN);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:CHAN", SECTION_CHAN);
                    root->sections[SECTION_CHAN].count = 0;
                    /* make sure it will be on the file system after this clear op */
                    BITSET(cfile_sections_update, SECTION_CHAN);
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:CHAN", SECTION_CHAN);
                }
            }
        }
        else if (SXM_CFILE_FULLY_VALID != validationResult) {
            /* Set the error here to reset the whole file below */
            rc = SXM_E_CORRUPT;
        }

        while (SXM_E_OK != rc) {
            /* Need to restart from the beginning
               and collect all the sections again */

            memset(cycle, 0, sizeof(SXICycle));
            sxm_cfile_set_format(root, SXI_FILE_FORMAT,
                                 SXI_CFILE_SCHEMA_VERSION);

            rc = sxm_cfile_add_section(root, SECTION_LEAGUE, CSIZE(SXMLeague, MAX_LEAGUE));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:LEAGUE (%s)",
                          SECTION_LEAGUE, sxm_sdk_format_result(rc));
                break;
            }

            rc = sxm_cfile_add_section(root, SECTION_TEAM, CSIZE(SXMTeam, MAX_TEAM));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:TEAM (%s)",
                          SECTION_TEAM, sxm_sdk_format_result(rc));
                break;
            }

            rc = sxm_cfile_add_section(root, SECTION_TRAFFIC, CSIZE(SXMTraffic, MAX_TRAFFIC));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:TRAFFIC (%s)",
                          SECTION_TRAFFIC, sxm_sdk_format_result(rc));
                break;
            }

            rc = sxm_cfile_add_section(root, SECTION_PRESET, CSIZE(SXMPreset, MAX_PRESET));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:PRESET (%s)",
                          SECTION_PRESET, sxm_sdk_format_result(rc));
                break;
            }

            rc = sxm_cfile_add_section(root, SECTION_CHAN, CSIZE(SXMChannelExtVer, MAX_CHAN));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:CHAN (%s)",
                          SECTION_CHAN, sxm_sdk_format_result(rc));
                break;
            }

            if (SXM_CFILE_NOT_INITIALIZED == validationResult) {
                DEBUG_PKT("Created CFile");
            }
            else {
                WARN_PKT("Reset CFile");
            }
        }

        if (SXM_E_OK == rc) {

            int ldefault = 0;

            /* for all validations, do the following checks */
            /* check 2: league base section */
            league = (SXMLeague *)sxm_cfile_base_section(root, SECTION_LEAGUE);
            lcount = root->sections[SECTION_LEAGUE].count;
            leaguever = root->sections[SECTION_LEAGUE].version;
            if  ((lcount == 0)|| (lcount > MAX_LEAGUE) || (league[0].sn[0] == '\0')) {
                DEBUG_PKT("Need load default leagues extended "
                          "metadata table");
                leaguever = (ushort)-1;
                ldefault = 1;
                BITSET(cfile_sections_update, SECTION_LEAGUE);
            }

            /* check 2: team base section */
            team = (SXMTeam *) sxm_cfile_base_section(root, SECTION_TEAM);
            tcount = root->sections[SECTION_TEAM].count;
            teamver = root->sections[SECTION_TEAM].version;
            if  ((tcount == 0) || (tcount > MAX_TEAM) || (team[0].sn[0] == '\0')) {
                DEBUG_PKT("Need load default teams extended "
                          "metadata table");
                teamver = (ushort)-1;
                ldefault = 1;
                BITSET(cfile_sections_update, SECTION_TEAM);
            }

            /* check 2: traffic base section */
            traffic = (SXMTraffic *) sxm_cfile_base_section(root, SECTION_TRAFFIC);
            ucount = root->sections[SECTION_TRAFFIC].count;
            trafficver = root->sections[SECTION_TRAFFIC].version;
            if  ((ucount == 0) || (ucount > MAX_TRAFFIC) || (traffic[0].abbr[0] == '\0')) {
                DEBUG_PKT("Need load default traffic extended metadata table");
                trafficver = (ushort)-1;
                ldefault = 1;
                BITSET(cfile_sections_update, SECTION_TRAFFIC);
            }

            /* load default metadata if needed*/
            if (ldefault == 1) {
                (void)load_default_metadata();
            }

            /* check 2: preset base section */
            preset = (SXMPreset *) sxm_cfile_base_section(root, SECTION_PRESET);
            pcount = root->sections[SECTION_PRESET].count;
            presetver = root->sections[SECTION_PRESET].version;
            if  ((pcount == 0) || (pcount > MAX_PRESET) || ((preset) && (preset[0].sn[0] == '\0'))) {
                DEBUG_PKT("Need new presets extended metadata table");
                presetver = (ushort)-1;
                BITSET(cfile_sections_update, SECTION_PRESET);
            }

            /* check 2: channel base section */
            ce_metadata = (SXMChannelExtVer *) sxm_cfile_base_section(root, SECTION_CHAN);
            chcount = root->sections[SECTION_CHAN].count;
            chanver = root->sections[SECTION_CHAN].version;
            if  ((chcount == 0) || (chcount > MAX_CHAN) || (ce_metadata[0].ver != (ushort)(chanver + 1U))) {
                DEBUG_PKT("Need new extended channel metadata (channel lineup)");
                chanver = (ushort)-1;
                chcount = 0;
                chc = 0;
                BITSET(cfile_sections_update, SECTION_CHAN);
            }
            sxm_sxi_set_selectable_chan_without_metadata_counter();

            /* initialize the collection status to idle at start up */
            l_coll_s(EXT_METADATA_IDLE);
            t_coll_s(EXT_METADATA_IDLE);
            u_coll_s(EXT_METADATA_IDLE);
            p_coll_s(EXT_METADATA_IDLE);
            ch_coll_s(EXT_METADATA_IDLE);
        }

        UNLOCK(update);

        /* Check if the file was corrupted */
        if ((SXM_E_OK == rc) && (SXM_CFILE_FULLY_VALID != validationResult)) {
            rc = sxm_cfile_secure_all(cfile, root, NULL);
            if (SXM_E_OK == rc) {
                DEBUG_PKT("Saved CFile to correct corruption");
            }
            else {
                ERROR_PKT("Failed to save CFile (%s)", sxm_sdk_format_result(rc));
            }
        }

        if (SXM_E_OK != rc) {
            /* Cleanup */
            sxe_free(cycle);
            cycle = NULL;

            sxm_cfile_close(cfile, NULL);
            cfile = NULL;
        }
    }
    else {
        ERROR_PKT("Failed to load CFile (%s)", sxm_sdk_format_result(rc));
        UNLOCK(update);
    }

    return rc;
}

/***************************************************************************//**
 * The routine flushes any cached sports service data required to be persisted over
 * power-cycles to the persisted file system such as non-volatile memory (NVM). 
 *
 * \param[in,out] pStat the I/O statistics to update
 * \param[in] pArg the callback argument
 *
 * \retval  SXM_E_OK     Data has been written to file system successfully.
 * \retval  SXM_E_STATE  Service data not available
 * \retval  SXM_E_PIPE   Error writing service data to file system
 *
 ********************************************************************************/
static int sxi_save_data(SXMIOStat *pStat, void *pArg)
{
    int rc;
    UNUSED_VAR(pArg);
    if (status.service != SXM_SERVICE_OK) {
        rc = SXM_E_STATE;
    }
    else {
        rc = sxi_cfile_commit(pStat);
    }
    return rc;
}

/***************************************************************************//**
 *
 * This private function to commit SXi cycle file sections.
 *
 * \param[out] pStat I/O statistics if requested
 *
 * \retval SXM_E_PIPE  Unable to commit C-File.
 * \retval SXM_E_OK    Data has been written to file system successfully.
 * \retval SXM_E_PIPE  Error writing SXi data to file system
 *
 * \note  The requested section is written to disk, the section
 *        values are updated in the root block, and the root block is the
 *        written.
 *
 ******************************************************************************/
static int sxi_cfile_commit(SXMIOStat *pStat)
{
    int rc = SXM_E_OK, num;
    uint sections_update = cfile_sections_update;

    /***********************************/
    /* SAVING SECTIONS                 */
    /***********************************/
    /* Is there collection of leagues ongoing ? */
    if (ISBITSET(cfile_sections_update, SECTION_LEAGUE) &&
        (cycle != NULL) && (cfile != NULL) && (root != NULL) &&
        (league != NULL) && (lcount <= MAX_LEAGUE)) {
            /* save what has been collected so far*/
            num = sxm_cfile_secure(cfile, root, SECTION_LEAGUE, pStat);
            if (num <= 0) {
                ERROR_PKT("Unable to store LEAGUE C-File section");
                BITCLR(cfile_sections_update, SECTION_LEAGUE);
                rc = SXM_E_PIPE;
            }
    }

    /* Is there collection of team ongoing ? */
    if (ISBITSET(cfile_sections_update, SECTION_TEAM) &&
        (cycle != NULL) && (cfile != NULL) && (root != NULL) &&
        (team != NULL) && (tcount <= MAX_TEAM)) {
            /* save what has been collected so far*/
            num = sxm_cfile_secure(cfile, root, SECTION_TEAM, pStat);
            if (num <= 0) {
                ERROR_PKT("Unable to store TEAM C-File section");
                BITCLR(cfile_sections_update, SECTION_TEAM);
                rc = SXM_E_PIPE;
            }
    }

    /* Is there collection of traffic/weather ongoing ? */
    if (ISBITSET(cfile_sections_update, SECTION_TRAFFIC) &&
        (cycle != NULL) && (cfile != NULL) && (root != NULL) &&
        (traffic != NULL) && (ucount <= MAX_TRAFFIC)) {
            /* save what has been collected so far*/
            num = sxm_cfile_secure(cfile, root, SECTION_TRAFFIC, pStat);
            if (num <= 0) {
                ERROR_PKT("Unable to store TRAFFIC C-File section");
                BITCLR(cfile_sections_update, SECTION_TRAFFIC);
                rc = SXM_E_PIPE;
            }
    }

    /* Is there collection of preset (featured favorite) ongoing ? */
    if (ISBITSET(cfile_sections_update, SECTION_PRESET) &&
        (cycle != NULL) && (cfile != NULL) && (root != NULL) &&
        (preset != NULL) && (pcount <= MAX_PRESET)) {
            /* save what has been collected so far*/
            num = sxm_cfile_secure(cfile, root, SECTION_PRESET, pStat);
            if (num <= 0) {
                ERROR_PKT("Unable to store PRESETS C-File section");
                BITCLR(cfile_sections_update, SECTION_PRESET);
                rc = SXM_E_PIPE;
            }
    }

    /* Is there collection of the  channel extended metadata  ? */
    if (ISBITSET(cfile_sections_update, SECTION_CHAN) &&
        (cycle != NULL) && (cfile != NULL) && (root != NULL) &&
        (ce_metadata != NULL ) && (chcount <= MAX_CHAN)) {
            /* check and set the channel extended metadata valid field */
            sxm_sxi_set_chan_extmetadata_vaild_mask(chanver);

            /* save what has been collected */
            num = sxm_cfile_secure(cfile, root, SECTION_CHAN, pStat);
            if (num <= 0) {
                ERROR_PKT("Unable to store ChanExtMtd C-File section");
                BITCLR(cfile_sections_update, SECTION_CHAN);
                rc = SXM_E_PIPE;
            }
    }

    /***********************************/
    /* SAVING ROOT                     */
    /***********************************/
    /* safety check on the section total counts before saving root */
    if (cfile_sections_update && (root != NULL)) {
        if(ISBITSET(cfile_sections_update, SECTION_LEAGUE) && (lcount <= MAX_LEAGUE)){
            root->sections[SECTION_LEAGUE].count = lcount;
            root->sections[SECTION_LEAGUE].version = leaguever;
        }
        if(ISBITSET(cfile_sections_update, SECTION_TEAM) && (tcount <= MAX_TEAM)){
            root->sections[SECTION_TEAM].count = tcount;
            root->sections[SECTION_TEAM].version = teamver;
        }
        if(ISBITSET(cfile_sections_update, SECTION_TRAFFIC) && (ucount <= MAX_TRAFFIC)){
            root->sections[SECTION_TRAFFIC].count = ucount;
            root->sections[SECTION_TRAFFIC].version = trafficver;
        }
        if(ISBITSET(cfile_sections_update, SECTION_PRESET) && (pcount <= MAX_PRESET)){
            root->sections[SECTION_PRESET].count = pcount;
            root->sections[SECTION_PRESET].version = presetver;
        }
        if(ISBITSET(cfile_sections_update, SECTION_CHAN) && (chcount <= MAX_CHAN)){
            root->sections[SECTION_CHAN].count = chcount;
            root->sections[SECTION_CHAN].version = chanver;
        }
        /* Is it necessary to save root ? */
        if ((cycle != NULL) && (cfile != NULL)) {
            sxm_cfile_commit(cfile, root, pStat);
        }
    }

    if (sections_update != cfile_sections_update) {
        rc = SXM_E_PIPE;
    }
    cfile_sections_update ^= sections_update;

    return rc;
}

/*******************************************************************************
*
* Function    : sxi_cfile_stop
*
* Description : This function gratefully closes the SXI cfile. 
*
* Parameters  : None
*
* Returns     : None. 
*
*******************************************************************************/
static void sxi_cfile_stop(void) {

    if (cfile != NULL) {
        sxi_cfile_commit(NULL);
        sxm_cfile_close(cfile, NULL);
    }

    LOCK(update);
    root = NULL;
    cfile = NULL;

    cfile = NULL;
    root = NULL;
    league = NULL;
    team = NULL;
    traffic = NULL;
    preset = NULL;
    ce_metadata = NULL;

    /* free cycle file memory */
    if (cycle != NULL) {
        sxe_free(cycle);
        cycle = NULL;
    }
    UNLOCK(update);
}

/*******************************************************************************
*
* Function    : sxm_sxi_cfile_clean
*
* Description : This function deletes SXI cycle file. 
*
* Parameters  : None 
* Returns     : SXM_E_OK    - cycle file is removed 
*               SXM_E_STATE - service is running
*               SXM_E_NOENT - cycle file does not exist or cannot be removed
*
*******************************************************************************/
int sxm_sxi_cfile_clean(void) {

    int rc;

    if (status.service == SXM_SERVICE_OK) {
        /* Cannot manipulate running service */
        rc = SXM_E_STATE;
    }
    else {
        if (cfile != NULL) {
            sxi_cfile_stop();
        }

        /* Remove the C file */
        rc = sxm_file_remove(SXI_CFILE_TYPE, SXI_MODULE_MANE, SXI_CFILE_NAME);
        if (rc == -1) {
            /* Error while removing file */
            rc = SXM_E_NOENT;
        }
        else {
            rc = SXM_E_OK;
        }
    }

    return rc;
}

/***************************************************************************//**
* This function initializes the extended channel metadata. 
* 
* \param[in] ce where to store the extended channel metadata.
*
*******************************************************************************/

static void update_channel_meta_init(SXMChannelExt *ce) {

    memset(ce, 0, sizeof(*ce));
}

/***************************************************************************//**
* This function process the extended channel metadata. 
*
* \param[in] ce where to store the extended channel metadata.
* \param[in] cmd count of the extended channel metadata available
* \param[in] bp parsing parameters used to extract the metadata
*
* \return  SXM_E_OK if channel metadata parsed successfully
*          SXM_E_ERROR if error is happened
*******************************************************************************/

static int update_channel_meta(SXMChannelExt *ce, ushort cmc, SXMByteBuff *bp) {
    int i;
    ushort cmi;

    /* initialize the extended channel metadata */
    update_channel_meta_init(ce);

    /* start processing the channel extended metadata */
    for  (i = 0; (i < cmc) && (bp->state == SXM_BYTEBUFF_STATE_OK); i++) {

        /* safety check if the Cfiles is still in memory */
        if(root == NULL)
            break;

        /* get the channel metadata identifier */
        cmi = b2();

        switch (cmi) {

            /* Channel Short Description */
            case SXI_CMI_CHAN_SHORT_DESCRIPTION:
                sxm_bytebuff_read_restricted_string(bp, ce->descs, sizeof(ce->descs));
                BITSET(ce->valid, CH_SHORT_VALID_BIT);
                break;

            /* Channel Long Description */
            case SXI_CMI_CHAN_LONG_DESCRIPTION:
                sxm_bytebuff_read_restricted_string(bp, ce->descl, sizeof(ce->descl));
                BITSET(ce->valid, CH_LONG_VALID_BIT);
                break;

            /* Related Channel List */
            case SXI_CMI_SIMILAR_CHAN_LIST: {
                uint j, count = b4();

                /* SAFETY CHECK - the channel related list should be less 
                than max count */
               if(count <= SXI_RELATED_CHAN_LIST_MAX) {

                        /* copy over the new channel related list data */
                        for  (j = 0; j < count; j++) {
                            ce->ymal[j] = b2();
                        }

                        /* Is there new data ? */
                        if (count) {
                             BITSET(ce->valid, RELATED_CH_LIST_VALID_BIT);
                        }
                }
                break;
            }

            /* Channel List Order */
            case SXI_CMI_CHAN_LIST_ORDER:
                ce->clo = b2();
                BITSET(ce->valid, CH_LIST_ORDER_VALID_BIT);
                break;

            /* Play On Select */
            case SXI_CMI_PLAY_ON_SELECT:
                ce->pos = b1();
                BITSET(ce->valid, PLAY_ON_SELECT_VALID_BIT);
               break;

            /* Channel Content Type */
            case SXI_CMI_CHANNEL_CONTENT_TYPE:
                ce->cct = b1();
                BITSET(ce->valid, CH_CONTENT_TYPE_VALID_BIT);
                break;

            /* Playback Navigation Class */
            case SXI_CMI_PLAYBACK_NAVIGATION_CLASS:
                ce->irnc = b1();
                BITSET(ce->valid, PB_NAV_CLASS_VALID_BIT);
                break;

            /* Shadow Record Class */
            case SXI_CMI_SHADOW_RECORD_CLASS:
                ce->src = b1();
                BITSET(ce->valid, SHADOW_REC_CLASS_VALID_BIT);
                break;

            default:
                WARN_PKT("Unknown channel metadata code %d", cmi);
                bp->state = SXM_BYTEBUFF_STATE_UNKNOWN;
                break;
        }
    }
    return (bp->state == SXM_BYTEBUFF_STATE_OK) ? SXM_E_OK : SXM_E_ERROR;
}


/***************************************************************************//**
* This function initializes the extended track metadata
*
* \param[in] m where to stored the extended track metadata
*
*******************************************************************************/

static void update_track_meta_init(SXMPadMeta *m) {

    /* mark all fields empty */
    memset(m, 0, sizeof(*m));
}

/***************************************************************************//**
* This function process the extended track metadata
*
* \param[in] m where to stored the extended track metadata
* \param[in] cmd count of the extended track metadata available.
* \param[in] bp parsing parameters used to extract the metadata
*
*******************************************************************************/

static void update_track_meta(SXMPadMeta *m, ushort cmc, SXMByteBuff *bp) {
    int i;
    int keepProcessing = 1;

    for  (i = 0; (i < cmc) && keepProcessing; i++) {
        ushort tmi = b2();

        switch (tmi) {

            /* Song Identifier */
            case SXI_TMI_SONG_ID:
                m->songid = b4();
                BITSET(m->valid, SONG_ID_VALID_BIT);
                break;

            /* Artist Identifier */
            case SXI_TMI_ARTIST_ID:
                m->artistid = b4();
                BITSET(m->valid, ARTIST_ID_VALID_BIT);
                break;

            /* Album Name */
            case SXI_TMI_ALBUM_NAME:
                bstring(m->albumname);
                BITSET(m->valid, ALBUM_NAME_VALID_BIT);
                break;

            /* Sport League Broadcast Identifier */
            case SXI_TMI_SPORT_LEAGUE_BROADCAST_ID:
                m->leaguebroadcastid = b1();
                BITSET(m->valid, SPORTS_LEAGUE_VALID_BIT);
                break;

            /* Sport Team Broadcast Identifiers (two IDs, one for
            home team and one for visitor team) */
            case SXI_TMI_SPORT_TEAM_BROADCAST_ID: {
                const uint sv = b4();
                uint j;

                /* the max number of sport team broadcast ID is 2,
                as a safety check make sure the received array size
                is not greater than the 2 */
                if(sv <= SXI_SPORT_TEAM_BROADCAST_ID_MAX) {

                    /* get the new team broadcast ID data */
                    for  (j = 0; j < sv; j++) {
                        m->teambroadcastid[j] = b4();
                    }

                    /* Is there new team broadcast data ? */
                    if (sv) {
                        BITSET(m->valid, SPORTS_TEAM_VALID_BIT);
                    }
                }
                break;
            }

            case SXI_TMI_SPORTS_BROADCAST_BIAS:
                m->teambroadcastbias = b1();
                BITSET(m->valid, SPORTS_TEAM_BIAS_VALID_BIT);
                break;

            /* Traffic Weather Market Broadcast Identifiers */
            case SXI_TMI_TRAFFIC_CITY_ID:
                m->traffic = b1();
                BITSET(m->valid, TRAFFIC_WEATHER_VALID_BIT);
                break;

            /* Content Info */
            case SXI_TMI_CONTENT_INFO:
                bstring(m->content);
                BITSET(m->valid, CONTENT_INFO_VALID_BIT);
                break;

            /* Show ID */
            case SXI_TMI_SHOW_ID:
                m->showid = b4();
                BITSET(m->valid, SHOW_ID_VALID_BIT);
                break;

            case SXI_TMI_ITUNES_SONG_ID:
                break;

            default:
                WARN_PKT("Unknown track metadata code %d", tmi);
                keepProcessing = 0;
                break;
        }
    }
}

/*******************************************************************************
*
* Function    : update_channel
*
* Description : This function process the basic channel information (channel name,
*               category name, artist name,...).
*
*
* Parameters  : SXMChannelBas - where to store the basic channel metadata.
*               SXMChannelExt - where to store the extended channel metadata
*               SXMPad -        where to stored the basic PAD data like artist name, song title, ...,etc.
*               bp -            parsing parameters used to extract the metadata.
*
* Returns     : None.
*
*******************************************************************************/

static void update_channel(SXMChannelBas *cb, SXMChannelExt *ce, SXMPad *p, SXMByteBuff *bp) {

    int ext_count;

    /* clear the previous track extended metadata */
    update_track_meta_init(&p->m);

    /* Channel Name, Short format */
    bstring(cb->names);

    /* Channel Name, Medium format */
    bstring(cb->namem);

    /* Channel Name, Long format */
    bstring(cb->namel);

    /* Category Name associated with CatID, Short format */
    bstring(cb->cats);

    /* Category Name associated with CatID, Medium format */
    bstring(cb->catm);

    /* Category Name associated with CatID, Long format */
    bstring(cb->catl);

    /* Artist Name, Basic format */
    bstring(p->artistb);

    /* Song Title, Basic format */
    bstring(p->songb);

    /* Artist Name, Extended format */
    bstring(p->artiste);

    /* Song Title, Extended format */
    bstring(p->songe);

    /* Content Information -- kept in track metadata */
    bstring(p->m.content);
    if (0 != p->m.content[0]) {
        BITSET(p->m.valid, CONTENT_INFO_VALID_BIT);
    }

    /* Is there extended channel metadata ? */
    if  ((ext_count = b1()) > 0)
        /* process the channel extended metadata */
        update_channel_meta(ce, (ushort)ext_count, bp);
    else
        /* clear the previous channel extended metadata */
        update_channel_meta_init(ce);

    /* Is there extended track metadata ? */
    if  ((ext_count = b1()) > 0)
        /* process the track metadata */
        update_track_meta(&p->m, (ushort)ext_count, bp);
}


/*******************************************************************************
*
* Function    : sxm_sxi_update_category
*
* Description : This function process the SXI category Information Indication message. 
*
*
* Parameters  : b -     Buffer holding the SXI indication message.
*               pl -    Size of the SXI indication message. 
*
*
*
* Returns     : None. 
*
*******************************************************************************/

void sxm_sxi_update_category(byte *b, int pl) {                     //SXI_CAT_INFO_IND

    SXMByteBuff bparse, *bp;
    int id, sid;
    
    /* lets skip over the SXI message opcode (2 bytes), transaction ID (1 byte), and 
     status code (1 byte) and start parsing the indication payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI_IND_PAYLOAD_OFFSET);

    /* get the category identifier */
    id = b1();

    /* Range check for category identifier,
       Is the category identifier greater than max value ? */
    if  ((id != SXI_CATID_ALL_NUM) && (id > SXI_CATID_MAX_NUM)) {
        /* the SXI message failure */
        ERROR_PKT("Category ID (%d) is out of range");
        return;
    }

    /* get the update mutex. This prevents conflicts when updating 
    the channel information and higher thread accessing the same channel 
    information */
    LOCK(update);

    /* Is it the all channel category ? */
    if(id == SXI_CATID_ALL_NUM) {

        /* ALL CHANNEL category */
        category_allchan.id = (byte)id;

        /* Category Name associated with All channel, Short format */
        bstring(category_allchan.cats);

        /* Category Name associated with All channel, Medium format */
        bstring(category_allchan.catm);

        /* Category Name associated with All channel, Long format */
        bstring(category_allchan.catl);

        /* SXMCategory information for the given category ID is valid */
        BITS(cat_valid, id);
         
    } else {

        category[id].id = (byte)id;

        /* Category Name associated with CatID, Short format */
        bstring(category[id].cats);

        /* Category Name associated with CatID, Medium format */
        bstring(category[id].catm);

        /* Category Name associated with CatID, Long format */
        bstring(category[id].catl);

        /* SXMCategory information for the given category ID is valid */
        BITS(cat_valid, id);

        /* lets save the category names in the channel structure */
        for (sid = 0; sid < SXI_SP_MAX_SID_CNT; sid++) {

            /* Is there a match on category id ? */
            if(channel[sid].cb.catid == id) {

                /* Category Name associated with CatID, Short format */
                memcpy(channel[sid].cb.cats,category[id].cats,SXI_CAT_NAME_SHORT_MAX);
                
                /* Category Name associated with CatID, Medium format */
                memcpy(channel[sid].cb.catm,category[id].catm,SXI_CAT_NAME_MED_MAX);
                
                /* Category Name associated with CatID, Long format */
                memcpy(channel[sid].cb.catl,category[id].catl,SXI_CAT_NAME_LONG_MAX);
           }
        }

   }

    /* done with updating. release the mutex so higher thread can access 
    the channel and pad information */
    UNLOCK(update);

}



/*******************************************************************************
*
* Function    : sxm_sxi_update_channel_tune
*
* Description : This function process the SXI Channel Browse Indication and 
*               SXI Channel Select Indication. The data from the indications 
*               are stored in SXMChannelBas and SXMChannelExt structure 
*               (channel name, channel number,..,etc) and the SXMPad structure 
*               (artist name, song, title,...,etc)
*
*
* Parameters  : b -     Buffer holding the SXI indication message.
*               pl -    Size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/
void sxm_sxi_update_channel_tune_from(const AudioTune * from) {

    /* get the update mutex. This prevents conflicts when updating 
    the channel information and higher thread accessing the same channel 
    information */
    LOCK(update);

    audtune = *from;    /* just keep the parsed data */

    /*SXMChannel, SXMChannelExt,  and SXMPad is now valid */
    audtune.valid |= BIT(0);

    /* Is it possible to update the channel list with this given channel tune metadata */
    if  (audtune.code == IC_NOMINAL) {
        AudioChannel * chan = &channel[audtune.sid];

        /* YES - lets update the channel structure (basic and extended)*/
        chan->cb = audtune.cb;

        /* lets update the pad data */
        chan->p = audtune.p;

        /* pad metadata is valid and available for processing */
        chan->valid |= BIT(0) | BIT(1);
    } else if (audtune.code == IC_SCAN_NOMINAL) {

        /* lets update the channel structure */
        chscanpad.cb = audtune.cb;
        /* lets update the pad data */
        chscanpad.p =  audtune.p;
        chscanpad.valid = TRUE;
    }

    /* pad for channel scan is valid only when in channel scan mode otherwise invalid */
    if (audtune.code != IC_SCAN_NOMINAL) {
        chscanpad.valid = FALSE;
    }

    /* done with updating. release the mutex so higher thread can access 
    the channel and pad information */
    UNLOCK(update);
}

/*******************************************************************************
*
* Function    : sxm_sxi_update_channel_browse
*
* Description : This function process the SXI Channel Browse Indication 
*               The data from the indications  are stored in SXMChannelBas and
*               SXMChannelExt structure (channel name, channel number,..
*               ,etc) and the SXMPad structure (artist name, song, title,...,etc)
*
*
* Parameters  : b -     Buffer holding the SXI indication message.
*               pl -    Size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/


void sxm_sxi_update_channel_browse(byte *b, int pl) {      //SXI_CHAN_BROWSE_IND

    SXMByteBuff bparse, *bp;
    ushort id, sid;

    /*the buffer holds either SXI channel browse indication */
    /* lets skip over the SXI message opcode (2 bytes), transaction ID (1 byte), and 
    status code (1 byte) and start parsing the indication payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI_IND_PAYLOAD_OFFSET);

    /* get the channel number from the SXI indication */
    id = b2();

    /* get the SID from the SXI indication */
    sid = b2();

    /* range check for SID, Is SID greater the max number of SID supported ? */
    if (sid > SXI_SP_MAX_SID) {
        /* error - SID exceeds the maximum supported */
        ERROR_PKT("SID exceeds maximum value (%d > %d)",
                  sid, SXI_SP_MAX_SID);
        return;
    }

    /* get the update mutex. This prevents conflicts when updating 
    the channel information and higher thread accessing the same channel 
    information */
    LOCK(update);

    /* lets update the audio tuning reporting object 
    (SID, Indication code, channel information, pad information, and secondary ID)   */
    audbrowse.code = b[SXI_IND_STATUS_CODE_OFFSET];
    audbrowse.sid = sid;

    /* Save the Channel Identifier (aka Channel number)*/
    audbrowse.cb.id = id;

    /* Save Network Category Identifier */
    audbrowse.cb.catid = b1();

    /* Save Reference Category Identifier */
    audbrowse.cb.refcat = b1();

    /* Save the Program Identifier */
    audbrowse.p.pid = b4();

    /* Save Attributes of the channel and content */
    audbrowse.cb.attr = b1();

    /* Save Recording restriction flags */
    audbrowse.cb.rr = b1();

    /* Save the channel metadata and pad metadata 
    (channel name, artist name, song title,...,etc) */
    update_channel(&audbrowse.cb, &audbrowse.ce, &audbrowse.p, bp);

    /* updating the the channel extended metadata (SXMChannelExt) */
    /* did the browse indication report any extended channel metadata ? */
    if  ((audbrowse.code == IC_NOMINAL) && (audbrowse.ce.valid == NO_EXT_CHANNEL_METADATA))
        audbrowse.ce = ce_metadata[sid].ce;

    /* SXMChannelBas, SXMChannelExt, and SXMPad is now valid */
    audbrowse.valid |= BIT(0);

        /* Is it possible to update the channel list with this given channel browse metadata */
    if  (audbrowse.code == IC_NOMINAL) {
        
        /* YES - lets update the basic channel metadata structure (SXMChannelBas)*/
         channel[sid].cb = audbrowse.cb;

        /* lets update the pad data */
        channel[sid].p = audbrowse.p;

        /* channel metadata and pad metadata is valid and available for processing */
        channel[sid].valid |= BIT(0);
        channel[sid].valid |= BIT(1);
    } 

    /* done with updating. release the mutex so higher thread can access 
    the channel and pad information */
    UNLOCK(update);

}

/*******************************************************************************
*
* Function    : sxm_sxi_ch_meta_table_complete
*
* Description : Ends channel metadata table collection
*
* Parameters  : None
*
*
* Returns     : None
*
*******************************************************************************/
static void sxm_sxi_ch_meta_table_complete(void)
{
    /* YES - save the channel metadata table */
    sxm_sxi_set_chan_extmetadata_vaild_mask(chanver);
    sxm_sxi_set_selectable_chan_without_metadata_counter();
    ce_metadata[0].ver = (ushort)(chanver + 1U);

    /* done with the collection channel metadata table */
    ch_coll_s(EXT_METADATA_STOP_REQ);

    ch_meta_collect_timeout = 0;    /* reset collection timeout */

    /* save the channel extended metadata */
    BITSET(cfile_sections_update, SECTION_CHAN);
    DEBUG_PKT("Metadata collection end, %u of %u records received, %u selectable channels without metadata", chc, chcount, ch_sel_no_meta_cnt);
}

/*******************************************************************************
*
* Function    : sxm_sxi_update_channel_info
*
* Description : This function process the SXI Channel Information Indication. 
*               The data from the indications are stored in SXMChannelBas and 
*               SXMChannelExt structure (channel name, channel number,...,etc)
*
*
* Parameters  : b -     Buffer holding the SXI indication message.
*               pl -    Size of the SXI indication message. 
*
*
* Returns     : 
*               SXM_SXI_CHANNEL_ADDED - the channel has been added
*               SXM_SXI_CHANNEL_REMOVED - existing channel has been removed
*               SXM_SXI_CHANNEL_UDPATED - existing channel has been updated
*               SXM_SXI_CHANNEL_LINEUP - lineup has been  received
*               SXM_SXI_CHANNEL_UNKNOWN - in case of error
*
*******************************************************************************/
SXMSXiChannelAction sxm_sxi_update_channel_info_from(const ChanInfoInd * from) {

    SXMSXiChannelAction rc = SXM_SXI_CHANNEL_UNKNOWN;
    AudioChannel * chan = &channel[from->sid];

    /* get the update mutex. This prevents conflicts when updating
    the channel information and higher thread accessing the same channel 
    information */
    LOCK(update);

    /* was the channel removed from the line up ? */
    if (from->code == IC_DELETE) {
        /* CHANNEL DELETION */
        if (from->sid > 0 && ISBITSET(chan->valid, 0) && IS_SELECTABLE(chan->cb.attr) && !HAS_METADATA(from->sid)) {
            --ch_sel_no_meta_cnt;
        }

        /* initialization  channel metadata to invalid */
        if ((bIsLineupReceived == TRUE) && ISBITSET(chan->valid, 0)) {
            rc = SXM_SXI_CHANNEL_REMOVED;
        }
        memset(chan, 0, sizeof(*chan));
    } else {
        /* CHANNEL UPDATE */

        if (from->sid > 0 && !HAS_METADATA(from->sid)) {
            ushort was_selectable = (ISBITSET(chan->valid, 0) && IS_SELECTABLE(chan->cb.attr)) ? 1 : 0;
            ushort now_selectable = IS_SELECTABLE(from->attr) ? 1 : 0;
            ch_sel_no_meta_cnt = ch_sel_no_meta_cnt + now_selectable - was_selectable;
        }

        chan->cb.id = from->id;
        chan->cb.attr = from->attr;
        chan->cb.rr = from->rr;
        chan->cb.catid = from->catid;
        strncpy(&chan->cb.names[0], &from->names[0], sizeof(chan->cb.names) - 1);
        strncpy(&chan->cb.namem[0], &from->namem[0], sizeof(chan->cb.namem) - 1);
        strncpy(&chan->cb.namel[0], &from->namel[0], sizeof(chan->cb.namel) - 1);

        if (bIsLineupReceived == TRUE) {
            /* SXMChannelBas data is valid */
            if (ISBITSET(chan->valid, 0)) {
                rc = SXM_SXI_CHANNEL_UDPATED;
            }
            else {
                rc = SXM_SXI_CHANNEL_ADDED;
            }
        }
        /* Is it channel zero ? */
        else if (from->sid == 0) {
            /* channel zero is the last channel reported by the SXM module at power up,
            therefore this indicate all valid channels have been reported and
            channel lineup is now completed. From now on, SXM module will report
            only updates to channel lineup From now on, only if a channel
            is removed from the lineup or if a channel is added to the lineup
            or if a channel metadata (aka channel name) is changed, then it is the only
            reason to received this type event again. */
            rc = SXM_SXI_CHANNEL_LINEUP;
            bIsLineupReceived = TRUE;
        }

        BITSET(chan->valid, 0);

        /* need to add the category names */
        if (BITP(cat_valid, from->catid)) {
            const SXMCategory * cat = &category[from->catid];
            
            /* Category Name associated with CatID, Short format */
            memcpy(chan->cb.cats, cat->cats, sizeof(chan->cb.cats));
            
            /* Category Name associated with CatID, Medium format */
            memcpy(chan->cb.catm, cat->catm, sizeof(chan->cb.catm));
            
            /* Category Name associated with CatID, Long format */
            memcpy(chan->cb.catl, cat->catl, sizeof(chan->cb.catl));
        }
        else {

            /* since the category is not valid, lets clear the category names */
            memset(chan->cb.cats, 0, sizeof(chan->cb.cats));
            memset(chan->cb.catm, 0, sizeof(chan->cb.catm));
            memset(chan->cb.catl, 0, sizeof(chan->cb.catl));
        }

        /* Is it possible to update the channel list with this given channel metadata */
        if  ((audtune.code == IC_NOMINAL) && (audtune.sid == from->sid)) {
            
            /* YES - lets update the channel list */
            audtune.cb = chan->cb;
            BITSET(audtune.valid, 0);
        } 
    }

    if (bIsLineupReceived && (root != NULL) && (ch_coll == EXT_METADATA_COLLECTING) && (ch_sel_no_meta_cnt == 0)) {
        DEBUG_PKT("Lineup completed and all selectable channels have metadata. Stop collecting metadata.");
        sxm_sxi_ch_meta_table_complete();
    }

    /* done with updating. release the mutex so higher thread can access
    the channel information */
    UNLOCK(update);
    
    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_update_channel_meta
*
* Description : This function process the SXI Channel Metadata Indication 
*               message. This message contains channel extended metadata such as
*               Channel Description, Channel List Order, Play On Select...,etc. 
*
*
* Parameters  : b -     Buffer holding the SXI indication message.
*               pl -    Size of the SXI indication message.  
*
*
* Returns     : SXM_E_OK - the channel metadata indication is parsed successfully
                SXM_E_ERROR - the error is happened during the indication parsing
*
*******************************************************************************/

int sxm_sxi_update_channel_meta(byte *b, int pl) {         //SXI_CHAN_METADATA_IND

    SXMByteBuff bparse, *bp;
    ushort id, sid, cmc;
    SXMChannelExt local_ce;
    int rc = SXM_E_OK;

    /* lets skip over the SXI message opcode (2 bytes), transaction ID (1 byte), and 
     status code (1 byte) and start parsing the indication payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI_IND_PAYLOAD_OFFSET);

     /* get the channel number from the SXI indication */
    id = b2();

    /* get the SID from the SXI indication */
    sid = b2();

    /* range check for SID, Is SID greater the max number of SID supported ? */
    if (sid > SXI_SP_MAX_SID) {
        /* the SXI message status code indicate failure */
        ERROR_PKT("SID exceeds maximum value (%d > %d)",
                  sid, SXI_SP_MAX_SID);
		rc = SXM_E_INVAL;
        return rc;
    }

    /* get the count or number of channel extended metadata */
    cmc = b1();

    /* update metadata collection timeout */
    ch_meta_collect_timeout = CH_META_COLLECT_TIMEOUT_INIT;

    /* save the channel extended metadata */
    /* Is there extended channel metadata ? */
    if(root && (cmc  > 0)) {

        /* get the update mutex. This prevents conflicts when updating 
        the channel information and higher thread accessing the same channel 
        information */
        LOCK(update);

        /* process the channel extended metadata */
        rc = update_channel_meta(&local_ce, cmc, bp);
        
        /* collected one more record */
        /* make sure to count only unique records */
        if ((ce_metadata[sid].ver != chanver) && (rc == SXM_E_OK)) {

            if (sid > 0 && ISBITSET(channel[sid].valid, 0) && IS_SELECTABLE(channel[sid].cb.attr) && (local_ce.valid != NO_EXT_CHANNEL_METADATA)) {
                --ch_sel_no_meta_cnt;
            }

            /* Save the Channel Identifier (aka Channel number) */
            channel[sid].cb.id = id;

            memcpy(&ce_metadata[sid].ce, &local_ce, sizeof(SXMChannelExt));

            /* got one more metadata */
            chc++;

            /* add the channel extended metadata version */
            ce_metadata[sid].ver = chanver;

            if (ch_coll != EXT_METADATA_COLLECTING) {
                DEBUG_PKT("Received channel metadata in background for sid %u", sid);
                BITSET(cfile_sections_update, SECTION_CHAN);
            }
        }

        /* Is the channel extended metadata table collection completed ? */
        if ((ch_coll == EXT_METADATA_COLLECTING) && ((chcount == chc) || (bIsLineupReceived && ch_sel_no_meta_cnt == 0))) {
            sxm_sxi_ch_meta_table_complete();
        }

        /* done with updating. release the mutex so higher thread can access
        the channel information */
        UNLOCK(update);
    }

    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_update_display_from
*
* Description : Updates global information with the given parsed
*               DispAdvisoryInd data.
*
* Parameters  : from - The parsed indication data.
*
* Returns     : None.
*
*******************************************************************************/

void sxm_sxi_update_display_from(const SXMDisplay * from) {

    /* get the update mutex. This prevents conflicts when updating 
    the channel information and higher thread accessing the same channel 
    information */
    LOCK(update);

    display = *from;    /* just keep the parsed data */

    /* display advisory message was received and it is valid */
    dvalid |= BIT(1);

    /* lets updated the tune channel status */
    if ((display.code == IC_CHAN_UNAVAIL) || (display.code == IC_CHAN_UNSUB) ||
        (display.code == IC_CHAN_MATURE) || (display.code == IC_CHAN_LOCKED)) {

        /* tuned channel is no longer available */
        audtune.code = display.code;

        memset(&audtune.cb,0,sizeof(SXMChannelBas));
        memset(&audtune.ce,0,sizeof(SXMChannelExt));
        memset(&audtune.p,0,sizeof(SXMPad));

        /* Is the channel number valid ? */
        if (display.valid) {

            /* got sid, initialize the channel and pad */

            STATIC_ASSERT(sizeof(audtune.cb.names) >= sizeof(display.names), insufficient_size_of_names);
            STATIC_ASSERT(sizeof(audtune.cb.namem) >= sizeof(display.namem), insufficient_size_of_namem);
            STATIC_ASSERT(sizeof(audtune.cb.namel) >= sizeof(display.namel), insufficient_size_of_namel);

            /* try to get the sid, channel number, channel names  */
            audtune.sid = sxm_sxi_chno_to_sid(display.id);
            audtune.cb.id = display.id;

            memcpy(audtune.cb.names,display.names,sizeof(display.names));
            memcpy(audtune.cb.namem,display.namem,sizeof(display.namem));
            memcpy(audtune.cb.namel,display.namel,sizeof(display.namel));
            audtune.valid |= BIT(0);

         } else {

            /* YES - channel in */
            audtune.sid = 0;
            audtune.valid = 0;
        }
     }

    /* done with updating. release the mutex so higher thread can access 
    the channel information */
    UNLOCK(update);
}

/*******************************************************************************
*
* Function    : sxm_sxi_update_dmilist
*
* Description : This function process the SXI Service Status Indication 
*
*
* Parameters  : b -     Buffer holding the SXI indication message.
*               pl -    Size of the SXI indication message.  
*
*
* Returns     : None. 
*
*******************************************************************************/

void sxm_sxi_update_dmilist(byte *b, int pl) {          //SXI_DATA_SERVICE_STATUS_IND

    SXMByteBuff bparse, *bp;
    int dmic, dsi;

    /* lets skip over the SXI message opcode (2 bytes), transaction ID (1 byte), and 
     status code (1 byte) and start parsing the indication payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI_IND_PAYLOAD_OFFSET);

    /* get the Data Service Identifier (DSI) associated with this data service
    by SiriusXM */
    dsi = b2();

    /* range check on the DSI */
    if  (dsi < SXI_SP_MAX_DSI_CNT) {

        /* get the update mutex. This prevents conflicts when updating 
        the channel information and higher thread accessing the same channel 
        information */
        LOCK(update);

        /* IS there memory space allocated to store the DMI for this given DSI ? */
        if  (dmis[dsi] == NULL)
            /* NO memory space allocated, lets allocate it now */
            dmis[dsi] = (SXMDMIList*)sxe_calloc(1, sizeof(SXMDMIList));

        /* Save the data service status, Is it subscribed or not ? */
        dmis[dsi]->status = b1();

        /* Save the number of DMI (Data Multiplex Indices) for this DSI */
        dmis[dsi]->dmic = b1();

        /* safety check on the count */
        if(dmis[dsi]->dmic > SXI_SP_MAX_DMI_CNT)
            dmis[dsi]->dmic = SXI_SP_MAX_DMI_CNT;

        /* Save the DMIs for the given DSI */
        for (dmic = 0; dmic < dmis[dsi]->dmic; dmic++)
            dmis[dsi]->dmis[dmic] = b2();
        
        /* done with updating. release the mutex so higher thread can access
        the channel information */
        UNLOCK(update);

    }
}

/*******************************************************************************
*
* Function    : sxm_is_league_list_same
*
* Description : This function check if two teams have the same league list. 
*
*
* Parameters  : pTeam1 -    pointer to team 1
*               pTeam2 -    pointer to team 2
*
*
* Returns     : None. 
*
*******************************************************************************/
static int sxm_is_league_list_same (SXMTeam *pTeam1, SXMTeam *pTeam2) {
    int rc = 1;
    
    if (pTeam1->cnt == pTeam2->cnt) {
        int i;
        for (i = 0; i < pTeam1->cnt; i++) {
            if ( pTeam1->sports[i] != pTeam2->sports[i]) {
                rc = 0;
                break;
            }
        }
    } else {
        rc = 0;
    }

    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_update_global
*
* Description : This function processes the SXI Extended Global Metadata Indication. 
*
*
* Parameters  : b -     Buffer holding the SXI indication message.
*               pl -    Size of the SXI indication message.  
*
*
* Returns     : None. 
*
*******************************************************************************/

void sxm_sxi_update_global(byte *b, int pl) {           //SXI_GLOBAL_METADATA_IND

    SXMByteBuff bparse, *bp;
    int count;
    int i;
    uint k, j;
    ushort sv;
#if SXM_USE_GMD
    int gmd_service_status;
#endif

    /* initialize the assembling area for Sports League, Sports Team, Traffic/Weather.and
    Featured Favorites record structure */
    memset(&ll, 0, sizeof(SXMLeague));
    memset(&pp, 0, sizeof(SXMPreset));
    memset(&tt, 0, sizeof(SXMTeam));
    memset(&uu, 0, sizeof(SXMTraffic));


#if SXM_USE_GMD
        /* for WBMD GEN7.5, use the global data services */
        gmd_service_status = sxm_gmd_service_status();
#endif


    /* lets skip over the SXI message opcode (2 bytes), transaction ID (1 byte), and 
     status code (1 byte) and start parsing the indication payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI_IND_PAYLOAD_OFFSET);

    /* get the Number of extended global metadata fields */
    count = b1();

    /* get the update mutex. This prevents conflicts when updating 
    the channel information and higher thread accessing the same channel 
    information */
    LOCK(update);

    /***********************************/
    /* GMI PROCESSING                  */
    /***********************************/
    /* determine which GMI is in the SXI message */
    for (i = 0; i < count; i++) {

        /* get the extended Global Metadata Identifier */
        ushort gmi = b2();

        DEBUG_PKT("GMI: %u", gmi);

        /* process the extended Global Metadata Identifier */
        switch (gmi) {

            /***********************************/
            /* TRAFFIC WEATHER TABLE VERSION   */
            /***********************************/
            case SXI_GMI_TRAFFIC_WEATHER_TABLE_VERSION:
 
                /* get the traffic/weather table version number */
                sv = b2();

#if SXM_USE_GMD
                if(gmd_service_status != SXM_SERVICE_OK) {
#endif
                    DEBUG_PKT("SXI_GMI_TRAFFIC_WEATHER_TABLE_VERSION: %u", sv);

                    /* Is there a new traffic/weather table being transmitted ? */
                    if  (root && traffic) {
                        if(sv != trafficver) {
                            /* YES - new traffic weather table, then lets clear the old 
                            traffic/weather table and start collecting the new records 
                            for the new traffic weather table */
                            DEBUG_PKT("New Traffic/Weather Table collected detected");
                            sxm_cfile_clear_section(root, SECTION_TRAFFIC);
                            uc = 0;

                            /* Don't save any data until the whole update will be received  */
                            BITCLR(cfile_sections_update, SECTION_TRAFFIC);

                            /* traffic/weather table total record number, lets clear it */
                            ucount = 0;

                            /* save the new version number for the traffic/weather table */
                            trafficver = sv;

                            /* collecting the traffic/weather table */
                            u_coll_s(EXT_METADATA_WAIT_COUNT);

                        /* Is there a partially collected table ? */
                        } else if((u_coll == EXT_METADATA_IDLE) && 
                                ((uc == 0) || (ucount != uc) || (traffic[0].abbr[0] == '\0'))) {
                            /* detected a partially collected table */
                            /* restart the collecting the traffic/weather table */
                            DEBUG_PKT("Partially Traffic/Weather Table collected detected");
                            u_coll_s(EXT_METADATA_WAIT_COUNT);

                            /* Don't save any data until the whole update will be received  */
                            BITCLR(cfile_sections_update, SECTION_TRAFFIC);
                       }
                        else {
                              /* traffic/weather table is totally collected */
                               DEBUG_PKT("Traffic/Weather Table is already collected");
                        }
                  }
#if SXM_USE_GMD
              }
#endif
              break;


            /***********************************/
            /* SPORTS TEAM TABLE VERSION       */
            /***********************************/
            case SXI_GMI_SPORTS_TEAM_TABLE_VERSION:
                /* get the sports team table version number */
                sv = b2();

#if SXM_USE_GMD
                if(gmd_service_status != SXM_SERVICE_OK) {
#endif

                    DEBUG_PKT("SXI_GMI_SPORTS_TEAM_TABLE_VERSION: %u", sv);

                    if  (root && team) {
                        if(sv != teamver) {
                            /* Is there a new sports team table being transmitted ? */
                            /* YES - new sports team table, then lest clear the old 
                            sports team table and start collecting the new records for 
                            new sports team table */
                            DEBUG_PKT("New Sports Team table collected detected");
                            sxm_cfile_clear_section(root, SECTION_TEAM);
                            tc = 0;

                            /* Don't save any data until the whole update will be received  */
                            BITCLR(cfile_sections_update, SECTION_TEAM);

                            /* sports team table total record number. lets clear it */
                            tcount = 0;

                            /* save the new version number for the sports team table */
                            teamver = sv;

                            /* collecting the sports team table */
                            t_coll_s(EXT_METADATA_WAIT_COUNT);
                            
                        } else if((t_coll == EXT_METADATA_IDLE) && 
                                ((tc == 0) || (tcount != tc) || (team[0].sn[0] == '\0'))) {
                            /* detected a partially collected table */
                            /* restart the collecting the traffic/weather table */
                            DEBUG_PKT("Partially Sports Team table collected detected");
                            t_coll_s(EXT_METADATA_WAIT_COUNT);

                            /* Don't save any data until the whole update will be received  */
                            BITCLR(cfile_sections_update, SECTION_TEAM);
                       }
                       else {
                            /* sports team table is totally collected */
                             DEBUG_PKT("Sports Team Table is already collected");
                        }
                            
                   }
#if SXM_USE_GMD
              }
#endif
               break;
               

            /***********************************/
            /* SPORTS LEAGUE TABLE VERSION     */
            /***********************************/
            case SXI_GMI_SPORTS_LEAGUE_TABLE_VERSION:
                /* get the sports league table version number */
                sv = b2();

#if SXM_USE_GMD
                if(gmd_service_status != SXM_SERVICE_OK) {
#endif
                    DEBUG_PKT("SXI_GMI_SPORTS_LEAGUE_TABLE_VERSION: %u", sv);

                    /* Is there a new sports league table being transmitted ? */
                    if  (root && league) {
                        if(sv != leaguever) {
                            /* YES - new sports league table, then lets clear the old 
                            sports league table and start collecting new records for 
                            new sports league table */
                            DEBUG_PKT("New Sports League Table collected detected");
                            sxm_cfile_clear_section(root, SECTION_LEAGUE);
                            lc = 0;

                            /* Don't save any data until the whole update will be received  */
                            BITCLR(cfile_sections_update, SECTION_LEAGUE);

                            /* sports league table total record number, lets clear it */
                            lcount = 0;

                            /* save the new version number for the sports league table */
                            leaguever = sv;

                            /* collecting the new sports league table */
                            l_coll_s(EXT_METADATA_WAIT_COUNT);
                            
                         } else if((l_coll == EXT_METADATA_IDLE) && 
                                 ((lc == 0) || (lcount != lc) || (league[0].sn[0] == '\0'))) {
                             /* detected a partially collected table */
                             /* restart the collecting the traffic/weather table */
                             DEBUG_PKT("Partially League Table collected detected");
                             l_coll_s(EXT_METADATA_WAIT_COUNT);

                            /* Don't save any data until the whole update will be received  */
                            BITCLR(cfile_sections_update, SECTION_LEAGUE);
                        }
                         else {
                                /* league table is totally collected */
                                DEBUG_PKT("League Table is already collected");
                         }

                    }
#if SXM_USE_GMD
                }
#endif
                break;


            /************************************/
            /* FEATURED FAVORITES TABLE VERSION */
            /************************************/
            case SXI_GMI_FEATURED_FAVORITES_TABLE_VERSION:
                /* get the featured favorite table version number */
                sv = b2();

#if SXM_USE_GMD
                if(gmd_service_status != SXM_SERVICE_OK) {
#endif
                    DEBUG_PKT("SXI_GMI_FEATURED_FAVORITES_TABLE_VERSION: %u", sv);

                    /* Is there a new feature favorites table being transmitted ? */
                    if  (root && preset) {
                        if(sv != presetver) {
                            /* YES - new featured favorite table, then lets clear the old 
                            feature favorites table (aka preset table) and start collecting new 
                            records for new featured favorites table */
                            DEBUG_PKT("New Preset Table collected detected");
                            sxm_cfile_clear_section(root, SECTION_PRESET);
                            pc = 0;

                            /* Don't save any data until the whole update will be received  */
                            BITCLR(cfile_sections_update, SECTION_PRESET);

                            /* feature favorites table total record number, lets clear it */
                            pcount = 0;

                            /* save the new version number for the feature favorites table */
                            presetver = sv;

                            /* collecting new feature favorites table */
                            p_coll_s(EXT_METADATA_WAIT_COUNT);

                        } else if((p_coll == EXT_METADATA_IDLE) && 
                                 ((pc == 0) || (pcount != pc) || (preset[0].sn[0] == '\0'))) {
                             /* detected a partially collected table */
                             /* restart the collecting the traffic/weather table */
                             DEBUG_PKT("Partially Preset Table collected detected");
                             p_coll_s(EXT_METADATA_WAIT_COUNT);

                            /* Don't save any data until the whole update will be received  */
                            BITCLR(cfile_sections_update, SECTION_PRESET);
                        }
                         else {
                                /* preset table is totally collected */
                                DEBUG_PKT("Preset Table is already collected");
                         }
                    }

#if SXM_USE_GMD
                }
#endif
                break;
                

            /***********************************/
            /* CHANNEL METADATA VERSION        */
            /***********************************/
            case SXI_GMI_CHAN_METADATA_TABLE_VERSION:

                /* get the channel metadata table version number */
                sv = b2();

                DEBUG_PKT("SXI_GMI_CHAN_METADATA_TABLE_VERSION: %u", sv);

                /* Is there a new sports league table being transmitted ? */
                if  (root && ce_metadata) {
                    if(sv != chanver) {
                        /* YES - new channel extended metadata table, then lets clear the old 
                           channel extended metadata table and start collecting new 
                           records for new channel extended metadata table */
                        DEBUG_PKT("New Channel Extended Metadata Table detected");
                        sxm_cfile_clear_section(root, SECTION_CHAN);
                        sxm_sxi_init_chan_extmetadata_ver();
                        sxm_sxi_set_selectable_chan_without_metadata_counter();
                        chc = 0;

                        /* Don't save any data until the whole update will be received  */
                        BITCLR(cfile_sections_update, SECTION_CHAN);

                        /* lets the number of total channels which has extended metadata */
                        chcount = 0;

                        /* save the new version number for the channel metadata */
                        chanver = sv;

                        /* collecting the channel metadata table */
                        ch_coll_s(EXT_METADATA_WAIT_COUNT);

                    } else if((ch_coll == EXT_METADATA_IDLE) && 
                             ((chc == 0) || (chcount != chc && !(bIsLineupReceived && ch_sel_no_meta_cnt == 0)) || (ce_metadata[0].ver != (chanver + 1)))) {
                         /* detected a partially collected table */
                         /* restart the collecting the table */
                         DEBUG_PKT("Incomplete Channel Extended Metadata Table detected");
                         ch_coll_s(EXT_METADATA_WAIT_COUNT);

                        /* Don't save any data until the whole update will be received  */
                        BITCLR(cfile_sections_update, SECTION_CHAN);

                    } else {
                        /* channel extended metadata table is totally collected */
                        DEBUG_PKT("Channel Extended Metadata Table is already collected");
                    }
                }
                break;


            /***********************************/
            /* TRAFFIC WEATHER RECORD COUNT    */
            /***********************************/
            case SXI_GMI_TRAFFIC_WEATHER_RECORD_COUNT:
                /* get the total number of records in the traffic/weather table */
                sv = b2();

#if SXM_USE_GMD
                if(gmd_service_status != SXM_SERVICE_OK) {
#endif
                    DEBUG_PKT("SXI_GMI_TRAFFIC_WEATHER_RECORD_COUNT: %u", sv);

                    /* Is the traffic weather table currently being collected ? */
                    if  ((sv <= MAX_TRAFFIC) && root && (u_coll == EXT_METADATA_WAIT_COUNT)) {
                        
                        /* YES - then save the total number of records in the traffic/weather table */
                        ucount = sv;

                        /* start collecting the traffic weather */
                        u_coll_s(EXT_METADATA_START_REQ);

                        /* Don't save any data until the whole update will be received  */
                        BITCLR(cfile_sections_update, SECTION_TRAFFIC);
                    }

#if SXM_USE_GMD
                }
#endif
                break;


            /***********************************/
            /* SPORTS TEAM RECORD COUNT        */
            /***********************************/
            case SXI_GMI_SPORTS_TEAM_RECORD_COUNT:
                /* get the total number of records in the sports team table */
                sv = b2();

#if SXM_USE_GMD
                if(gmd_service_status != SXM_SERVICE_OK) {
#endif
                    DEBUG_PKT("SXI_GMI_SPORTS_TEAM_RECORD_COUNT: %u", sv);

                    /* Is the sports team table currently being collected ? */
                    if  ((sv <= MAX_TEAM) && root && (t_coll == EXT_METADATA_WAIT_COUNT))  {
                        /* YES - then save the total number of records in the sports team table */
                        tcount = sv;
                        
                        /* start collecting the sports team */
                        t_coll_s(EXT_METADATA_START_REQ);

                        /* Don't save any data until the whole update will be received  */
                        BITCLR(cfile_sections_update, SECTION_TEAM);
                    }

#if SXM_USE_GMD
                }
#endif
                break;


             /***********************************/
             /* SPORTS LEAGUE RECORD COUNT      */
             /***********************************/
            case SXI_GMI_SPORTS_LEAGUE_RECORD_COUNT:
                /* get the total number of records in the sports league table */
                sv = b2();

#if SXM_USE_GMD
                if(gmd_service_status != SXM_SERVICE_OK) {
#endif
                    DEBUG_PKT("SXI_GMI_SPORTS_LEAGUE_RECORD_COUNT: %u", sv);

                    /* Is the sports league table currently being collected ? */
                    if  ((sv <= MAX_LEAGUE) && root && (l_coll == EXT_METADATA_WAIT_COUNT)){
                        /* YES - then save the total number of records in the sports league table */
                        lcount = sv;

                        /* start collecting the sports league */
                        l_coll_s(EXT_METADATA_START_REQ);

                        /* Don't save any data until the whole update will be received  */
                        BITCLR(cfile_sections_update, SECTION_LEAGUE);
                    }

#if SXM_USE_GMD
                }
#endif
                break;


            /***********************************/
            /* FEATURED FAVORITES RECORD COUNT */
            /***********************************/
            case SXI_GMI_FEATURED_FAVORITES_RECORD_COUNT:
                /* get the total number of records in the feature favorites table */
                sv = b2();

#if SXM_USE_GMD
                if(gmd_service_status != SXM_SERVICE_OK) {
#endif

                    DEBUG_PKT("SXI_GMI_FEATURED_FAVORITES_RECORD_COUNT: %u", sv);

                    /* Is the feature favorites table currently being collected ? */
                    if  ((sv <= MAX_PRESET) && root && (p_coll == EXT_METADATA_WAIT_COUNT)) {
                        /* YES - then save the total number records in the feature favorites table */
                        pcount = sv;
                        
                        /* start collecting the featured favorites */
                        p_coll_s(EXT_METADATA_START_REQ);

                        /* Don't save any data until the whole update will be received  */
                        BITCLR(cfile_sections_update, SECTION_PRESET);
                    }

#if SXM_USE_GMD
                }
#endif
                break;


             /***********************************/
             /* CHANNEL METADATA RECORD COUNT   */
             /***********************************/
            case SXI_GMI_CHAN_METADATA_RECORD_COUNT:
                /* get the total number of records in the channel metadata */
                sv = b2();

                DEBUG_PKT("SXI_GMI_CHAN_METADATA_RECORD_COUNT: %u", sv);

                /* Is the channel metadata table currently being collected ? */
                if  ((sv <= MAX_CHAN) && root && (ch_coll == EXT_METADATA_WAIT_COUNT)) {
                    /* YES - then save the total number of records in channel metadata */
                    chcount = sv;

                    /* start collecting the channel extended metadata */
                    ch_coll_s(EXT_METADATA_START_REQ);

                    /* Don't save any data until the whole update will be received  */    
                    BITCLR(cfile_sections_update, SECTION_CHAN);
                }
                break;

            /***********************************/
            /* FEATURED FAVORITES RECORD       */
            /***********************************/
            /* the bank order number is the start of new record that includes 
            bank ID, bank sequence, bank title,...,etc */
            /* Featured Favorites Bank Order  - save to the SXMPreset structure */
            case SXI_GMI_FEATURED_FAVORITES_BANK_ORDER:
                memset(&pp, 0, sizeof(SXMPreset));
                pp.order = b1();
                break;

            /* featured favorites bank ID */
            case SXI_GMI_FEATURED_FAVORITES_BANK_ID:
                pp.id = b1();
                break;

            /* featured favorites bank sequence number */
            case SXI_GMI_FEATURED_FAVORITES_BANK_SEQUENCE:
                pp.seq = b1();
                break;

            /* featured favorites bank short title */
            case SXI_GMI_FEATURED_FAVORITES_BANK_TITLE_SHORT:
                bstring(pp.sn);
                break;

            /* featured favorites bank long title */
            case SXI_GMI_FEATURED_FAVORITES_BANK_TITLE_LONG:
                bstring(pp.mn);
                break;

            /* featured favorites bank verbose or longest title name */
            case SXI_GMI_FEATURED_FAVORITES_BANK_TITLE_VERBOSE:
                bstring(pp.ln);
                break;

            /* featured favorites bank description */
            case SXI_GMI_FEATURED_FAVORITES_BANK_DESCRIPTION:
                bstring(pp.en);
                break;

            /* featured favorites bank purpose (Convenience, scanning, or 
            reserved */
            case SXI_GMI_FEATURED_FAVORITES_BANK_PURPOSE:
                pp.purpose = b1();
                break;

            /* featured favorites bank arrangement */
            case SXI_GMI_FEATURED_FAVORITES_BANK_ARRANGEMENT1:
            case SXI_GMI_FEATURED_FAVORITES_BANK_ARRANGEMENT2:
            case SXI_GMI_FEATURED_FAVORITES_BANK_ARRANGEMENT3:
            case SXI_GMI_FEATURED_FAVORITES_BANK_ARRANGEMENT4:
                /* get the total number of SIDs in this featured 
                bank arrangement */
                k = b4();
                sv = 0U;

                /* featured favorites bank 1 */
                if  (gmi == SXI_GMI_FEATURED_FAVORITES_BANK_ARRANGEMENT1) {
                    /* copy over SIDs in the featured favorites for this bank */
                    while (k--) 
                        pp.bank1[sv++] = b2();
                   pp.bc1 = sv;

                /* featured favorites bank 2 */
                } else if (gmi == SXI_GMI_FEATURED_FAVORITES_BANK_ARRANGEMENT2) {
                    /* copy over SIDs in the featured favorites for this bank */
                    while (k--) 
                        pp.bank2[sv++] = b2();
                   pp.bc2 = sv;

                /* featured favorites bank 3 */
                } else if (gmi == SXI_GMI_FEATURED_FAVORITES_BANK_ARRANGEMENT3) {
                    /* copy over SIDs in the featured favorites for this bank */
                    while (k--) 
                        pp.bank3[sv++] = b2();
                    pp.bc3 = sv;

                /* featured favorites bank 4 */
                } else if (gmi == SXI_GMI_FEATURED_FAVORITES_BANK_ARRANGEMENT4) {
                    /* copy over SIDs in the featured favorites for this bank */
                    while (k--) 
                        pp.bank4[sv++] = b2();
                    pp.bc4 = sv;
                }

                /* ONE FEATURED FAVORITES RECORD ASSEMBLY COMPLETED -
                Are we collecting featured favorites records ? */
#if SXM_USE_GMD
                if(gmd_service_status != SXM_SERVICE_OK) {
#endif
                    if ((NULL != root) && (NULL != preset) &&
                        ((p_coll == EXT_METADATA_START_REQ) || (p_coll == EXT_METADATA_COLLECTING))) {
                        /* YES - then search for the featured favorites record using the ID in the Cfile database */
                        for  (j = 0; j < pc; j++)
                            if  (preset[j].id == pp.id && preset[j].seq == pp.seq)
                                break;

                        /* If the featured favorites record is not found, then add it to Cfile database */
                        if  ((j < MAX_PRESET) && (j == pc)) {
                            pc++;
                        }

                        /* Update the Cfile database */
                        if  (j < MAX_PRESET) {
                        
                            preset[j] = pp;

                            DEBUG_PKT("PRESET cnt: %3d tcnt: %3d id: %3d %s",
                                      pc, pcount, pp.id, pp.sn);
                       }

                        /* for robustness, lets set to  the collecting state */
                        p_coll_s(EXT_METADATA_COLLECTING);

                        /* Don't save any data until the whole update will be received  */    
                        BITCLR(cfile_sections_update, SECTION_PRESET);
                    }

#if SXM_USE_GMD
                }
#endif
                break;


            /***********************************/
            /* TRAFFIC WEATHER RECORD          */
            /***********************************/
            /* the ID is the start of new record that includes traffic/weather market 
            abbreviation (For example, MIA abbreviation is for Miami market) and traffic/weather
            market name (For example, Miami is traffic/weather market */
            /* Traffic/Weather ID - save to the SXMTraffic structure */
            case SXI_GMI_TRAFFIC_WEATHER_ID:
                memset(&uu, 0, sizeof(SXMTraffic));
                uu.id = b1();
                break;

            /* Traffic/Weather Market Abbreviation (MIA for Miami) */
            case SXI_GMI_TRAFFIC_WEATHER_ABBREVIATION:
                bstring(uu.abbr);
                break;

            /* Traffic/Weather Market name (Miami is a Market) */
            case SXI_GMI_TRAFFIC_WEATHER_NAME:
                bstring(uu.full);
                
                /* ONE TRAFFIC/WEATHER RECORD ASSEMBLY COMPLETED -
                Are we collecting traffic weather record ? */
#if SXM_USE_GMD
                if(gmd_service_status != SXM_SERVICE_OK) {
#endif
                    if ((NULL != root) && (NULL != traffic) &&
                        ((u_coll == EXT_METADATA_START_REQ) ||(u_coll == EXT_METADATA_COLLECTING))) {
                        /* YES - then search for the traffic/weather record using the ID in the Cfile database */
                        for  (j = 0; j < uc; j++)
                            if  (traffic[j].id == uu.id)
                                break;

                        /* If the traffic/weather record is not found, then add it to the Cfile database */
                        if  ((j < MAX_TRAFFIC) && (j == uc)) {
                            traffic[j] = uu;
                            uc++;

                           DEBUG_PKT("TRAFFIC cnt: %3d tcnt: %3d id: %3d %s", uc, ucount,
                            uu.id, uu.full);
                        }

                        /* for robustness, lets set to  the collecting state */
                        u_coll_s(EXT_METADATA_COLLECTING);

                        /* Don't save any data until the whole update will be received  */    
                        BITCLR(cfile_sections_update, SECTION_TRAFFIC);
                    }

                    DEBUG_PKT("SXI_GMI_TRAFFIC_WEATHER_NAME");
                    if (NULL != root) {
                        DEBUG_PKT("cnt: %d tcnt: %d", uc, ucount);
                    }

#if SXM_USE_GMD
              }
#endif
                break;


            /***********************************/
            /* SPORT TEAM RECORD               */
            /***********************************/
            /* the ID is the start of new record that includes the team ID,
                team abbreviation, team name, team Nickname,...,etc */
            /*  Sports Team ID - save to the SXMTeam structure */
            case SXI_GMI_SPORTS_TEAM_ID:
                memset(&tt, 0, sizeof(SXMTeam));
                tt.id = b2();
                break;

            /* Sport Team Abbreviation - save to the SXMTeam structure */
            case SXI_GMI_SPORTS_TEAM_ABBREVIATION:
                bstring(tt.sn);
                break;

            /* Sport Team Name - save to the SXMTeam structure */
            case SXI_GMI_SPORTS_TEAM_NAME:
                bstring(tt.ln);
                break;

            /* Sport Team Nickname - save to SXMTeam structure */
            case SXI_GMI_SPORTS_TEAM_NICKNAME:
                bstring(tt.mn);
                break;

            /* Sport Team League ID - save to SXMTeam structure */
            case SXI_GMI_SPORTS_TEAM_LEAGUE_ID:
                /* get the number or count of league IDs for this given sport team */
                k = b4();
                /* make sure in range */
                if (k > MAX_LEAGUE_PER_TEAM) {
                    k = MAX_LEAGUE_PER_TEAM;
                }

                /* store league IDs for this given team. 
                For example, the team Florida Gators can belong to the following
                leagues COLLEGE FOOTBALL, COLLEGE BASKETBALL,...,etc */
                while (k--) {
                    tt.sports[(unsigned char)(tt.cnt++)] = (char)b1();
                }
                break;

            /* Sport Team Tier List - save to SXMTeam structure */
            case SXI_GMI_SPORTS_TEAM_TIER_LIST:
                /* get the number or count of Team Tiers for this given league team */
                k = b4();
                /* make sure in range */
                if (k > MAX_TIER_PER_TEAM) {
                    k = MAX_TIER_PER_TEAM;
                }

                /* Store Team Tiers for a given team. 
                For example, the team Florida Gators can belong to the following
                leagues COLLEGE FOOTBALL, COLLEGE BASKETBALL,...,etc */
                j = 0;
                while (k--) {
                    tt.tiers[j++] = (char)b1(); 
                }
                
                /* ONE SPORT TEAM RECORD ASSEMBLY COMPLETED -
                Are we collecting sports team record ? */
#if SXM_USE_GMD
                if(gmd_service_status != SXM_SERVICE_OK) {
#endif
                    if ((NULL != root) && (NULL != team) &&
                        ((t_coll == EXT_METADATA_START_REQ) || (t_coll == EXT_METADATA_COLLECTING))) {
                        /* YES, then search for the sport team record using the team ID in the Cfile database */
                        for  (j = 0; j < tc; j++) {
                            if  (team[j].id == tt.id && sxm_is_league_list_same (&team[j], &tt)) {
                                break;
                            }
                        }

                        /* If the team record is not found, then add it to Cfile database */
                        if  ((j < MAX_TEAM) && (j == tc)) {

                            team[j] = tt;
                            tc++;

                            DEBUG_PKT("TEAM: cnt: %3d tcnt: %3d id: %3d lgue: %2d %2d %2d %2d %2d %2d %2d %2d %s",
                                tc, tcount, tt.id,
                                tt.sports[0], tt.sports[1], tt.sports[2], tt.sports[3], 
                                tt.sports[4], tt.sports[5], tt.sports[6], tt.sports[7], 
                                tt.mn);
                            
                        }

                        /* for robustness, lets set to  the collecting state */
                        t_coll_s(EXT_METADATA_COLLECTING);

                        /* Don't save any data until the whole update will be received  */    
                        BITCLR(cfile_sections_update, SECTION_TEAM);
                    }

                    DEBUG_PKT("SXI_GMI_SPORTS_TEAM_TIER_LIST");
                    if (NULL != root) {
                        DEBUG_PKT("tc: %d tcount: %d", tc, tcount);
                    }
                    
#if SXM_USE_GMD
                }
#endif
                break;

            /***********************************/
            /* SPORT LEAGUE RECORD             */
            /***********************************/
            /* League ID - save to the SXMLeague structure */
            case SXI_GMI_SPORTS_LEAGUE_ID:
                /* the ID is the start of new record that includes the league ID,
                League short name, and the league long name */
                /* starting the collection of the record, hence initialize the SXMLeague
                structure */
                memset(&ll, 0, sizeof(SXMLeague));

                /* save the league ID */
                ll.id = b1();
                break;

            /* League Short Name - save to the SXMLeague structure */
            case SXI_GMI_SPORTS_LEAGUE_SHORT_NAME:
                /* save the league short name */
                bstring(ll.sn);
                break;

            /* League Long Name - save to the SXMLeague structure */
            case SXI_GMI_SPORTS_LEAGUE_LONG_NAME:
                /* save the league long name */
                bstring(ll.ln);                             
                break;

            /* League Type - save to the SXMLeague structure */
            case SXI_GMI_SPORTS_LEAGUE_TYPE:
                /* save the league type */
                bstring(ll.lt);

                /* ONE SPORT LEAGUE RECORD ASSEMBLY COMPLETED ? -
                Are we collecting sports league record ? */
#if SXM_USE_GMD
                if(gmd_service_status != SXM_SERVICE_OK) {
#endif
                    if ((NULL != root) && (NULL !=league) &&
                        ((l_coll == EXT_METADATA_START_REQ) || (l_coll == EXT_METADATA_COLLECTING))) {

                        /* YES, then search for the league record for the given ID in the Cfile database */
                        for  (j = 0; j < lc; j++) {
                            if  (league[j].id == ll.id)
                                break;
                        }

                        /* If the sport league record is not found, then add it to Cfile database. */
                        if  ((j < MAX_LEAGUE) && (j == lc)) {
                             /* save the sport league record */
                            league[j] = ll;
                            lc++;

                            DEBUG_PKT("LEAGUE cnt: %3d tcnt: %3d id: %3d %s",
                                lc, lcount, ll.id, ll.sn);
                        }

                        /* For robustness, lets set to  the collecting state */
                        l_coll_s(EXT_METADATA_COLLECTING);

                        /* Don't save any data until the whole update will be received  */    
                        BITCLR(cfile_sections_update, SECTION_LEAGUE);
                    }
                    DEBUG_PKT("SXI_GMI_SPORTS_LEAGUE_TYPE");
                    if (NULL != root) {
                        DEBUG_PKT("lc: %d lcount: %d", lc, lcount);
                    }
                    
#if SXM_USE_GMD
            }
#endif
                break;

            /* League SprotsFlash Enabled - save to the SXMLeague structure */
            case SXI_GMI_SPORTS_LEAGUE_SF_ENABLED:
                /* save the league SportsFlash enabled */
                ll.sfe = (char)b1();

                /* For league SF enabled field, All values greater than 1 
                are invalid (and can be treated the same as value 0). */
                if(ll.sfe > '\x1')
                    ll.sfe = '\0';

                /* ONE SPORT LEAGUE RECORD ASSEMBLY COMPLETED ? -
                Are we collecting sports league record ? */
#if SXM_USE_GMD
                if(gmd_service_status != SXM_SERVICE_OK) {
#endif
                    if ((NULL !=root) && (NULL != league) &&
                        ((l_coll == EXT_METADATA_START_REQ) || (l_coll == EXT_METADATA_COLLECTING))) {

                        /* YES, then search for the league record for the given ID in the Cfile database */
                        for  (j = 0; j < lc; j++) {
                            if  (league[j].id == ll.id) {
                                /* save the sport league SF enabled  */
                                league[j].sfe = ll.sfe;
                                break;
                            }
                       }

                        /* For robustness, lets set to  the collecting state */
                        l_coll_s(EXT_METADATA_COLLECTING);

                        /* Don't save any data until the whole update will be received  */    
                        BITCLR(cfile_sections_update, SECTION_LEAGUE);
                    }
                    DEBUG_PKT("SXI_GMI_SPORTS_LEAGUE_SF_ENABLED");
                    if (NULL != root) {
                        DEBUG_PKT("lc: %d lcount: %d", lc, lcount);
                    }

#if SXM_USE_GMD
                }
#endif
                break;

            /* League SportsFlash Tiers - save to the SXMLeague structure */
            case SXI_GMI_SPORTS_LEAGUE_SF_TIERS:
                /* save the league SportsFlash tiers */
                ll.sft = (char)b1();

                /* For Sports league SF tier field, All values greater than 3 are 
                invalid (and can be treated the same as value 0). */
                if(ll.sft > '\x3')
                    ll.sft = '\0';

                /* ONE SPORT LEAGUE RECORD ASSEMBLY COMPLETED  ?-
                Are we collecting sports league record ? */
#if SXM_USE_GMD
                if(gmd_service_status != SXM_SERVICE_OK) {
#endif
                    if ((NULL != root) && (NULL != league) &&
                        ((l_coll == EXT_METADATA_START_REQ) || (l_coll == EXT_METADATA_COLLECTING))) {

                        /* YES, then search for the league record for the given ID in the Cfile database */
                         for  (j = 0; j < lc; j++) {
                             if  (league[j].id == ll.id) {
                                 /* save the sport league SF TIERS  */
                                 league[j].sft = ll.sft;
                                 break;
                             }
                        }

                        DEBUG_PKT("LEAGUE SF cnt: %3d tcnt: %3d id: %3d sfe: %3d sft %3d %s",
                                lc, lcount, ll.id, ll.sfe, ll.sft, ll.sn);

                        /* For robustness, lets set to  the collecting state */
                        l_coll_s(EXT_METADATA_COLLECTING);

                        /* Don't save any data until the whole update will be received  */    
                        BITCLR(cfile_sections_update, SECTION_LEAGUE);
                    }

                    DEBUG_PKT("SXI_GMI_SPORTS_LEAGUE_SF_TIERS");
                    if (NULL != root) {
                        DEBUG_PKT("lc: %d lcount: %d", lc, lcount);
                    }

#if SXM_USE_GMD
                }
#endif
                break;

            /***********************************/
            /* iTUNES URL                      */
            /***********************************/
            case SXI_GMI_ITUNES_SXM_URL:
                break;

            /* DEFAULT: unknown GMI */
            default:
                WARN_PKT("Unknown GMI: %u", gmi);
                /* force a break from the loop */
                i = 1000;
                break;
        }
    }

    /* done with updating. release the mutex so higher thread can access 
      the global metadata identifiers */
    UNLOCK(update);

/***********************************/
/* TABLE STORING                   */
/***********************************/
#if SXM_USE_GMD
    if(gmd_service_status != SXM_SERVICE_OK) {
#endif

        /***********************************/
        /* SPORTS LEAGUE TABLE STORING     */
        /***********************************/
        /* Were we collecting Sports League table ? */
        /* Was all the records collected ? */
        if  ((NULL != root) && ((l_coll == EXT_METADATA_START_REQ) || (l_coll == EXT_METADATA_COLLECTING)) && (lcount == lc)) {
            DEBUG_PKT("Collected %d leagues at version %d", lcount, leaguever);
            BITSET(cfile_sections_update, SECTION_LEAGUE);

           /* done with collection - request stop */
           l_coll_s(EXT_METADATA_STOP_REQ);

           /* notify gz service that sports tables have been updated over the air */
           smx_gz_notify_sports_league_tables_update_ota();

           /* notify sf service that sports tables have been updated over the air */
           smx_sf_notify_sports_league_tables_update_ota();
        }


        /************************************/
        /* FEATURED FAVORITES TABLE STORING */
        /************************************/
        /* Were we collecting Featured Favorites Table ? */
        /* Was all the records collected ? */
        if ((NULL != root) && ((p_coll == EXT_METADATA_START_REQ) || (p_coll == EXT_METADATA_COLLECTING)) && (pcount == pc)) {

            DEBUG_PKT("Collected %d presets at version %d", pcount, presetver);
            BITSET(cfile_sections_update, SECTION_PRESET);

            /* done with collection - request stop */
            p_coll_s(EXT_METADATA_STOP_REQ);
        }


        /***********************************/
        /* SPORTS TEAM TABLE STORING       */
        /***********************************/
        /* Were we collecting Sports Team table ? */
        /* Was all the records collected ? */
        if ((NULL != root) && ((t_coll == EXT_METADATA_START_REQ) || (t_coll == EXT_METADATA_COLLECTING)) && (tcount == tc)) {

            DEBUG_PKT("Collected %d sports teams version %d", tcount, teamver);
            BITSET(cfile_sections_update, SECTION_TEAM);

            /* done with collection - request stop */
            t_coll_s(EXT_METADATA_STOP_REQ);

            /* notify gz service that sports tables have been updated over the air */
            smx_gz_notify_sports_team_tables_update_ota();

            /* notify sf service that sports tables have been updated over the air */
            smx_sf_notify_sports_team_tables_update_ota();
        }


        /***********************************/
        /* TRAFFIC WEATHER TABLE STORING   */
        /***********************************/
        /* Were we collecting traffic/weather table ? */
        /* Was all the records collected ? */
        if ((NULL != root) && ((u_coll == EXT_METADATA_START_REQ) || (u_coll == EXT_METADATA_COLLECTING)) && (ucount == uc)) {

            /* YES - save the new traffic/weather table */
            DEBUG_PKT("Collected %d traffic cities at version %d", ucount, trafficver);
            BITSET(cfile_sections_update, SECTION_TRAFFIC);

            /* done with collection - request stop */
            u_coll_s(EXT_METADATA_STOP_REQ);

            /* notify twn service that traffic and weather tables have been updated over the air */
            sxm_twn_notify_traffic_and_weather_update_ota();
        }

#if SXM_USE_GMD
    }
#endif

}

/*******************************************************************************
*
* Function    : sxm_sxi_update_radio
*
* Description : This function process the SXI Module Configuration Indication
*               message.
*
*
* Parameters  : b -     Buffer holding the SXI indication message.
*               pl -    Size of the SXI indication message.  
*
*
*
* Returns     : None. 
*
*******************************************************************************/

void sxm_sxi_update_radio(byte *b, int pl) {            //SXI_MODULE_CFG_IND

    SXMByteBuff bparse, *bp;

    /* lets skip over the SXI message opcode (2 bytes), transaction ID (1 byte), and 
     status code (1 byte) and start parsing at the capability field */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI_MOD_CFG_IND_CAPABILITY_OFFSET);

    /* get the update mutex. This prevents conflicts when updating 
     the channel information and higher thread accessing the same channel 
     information */
    LOCK(update);

    /* The Module Type Identifiers indicate the type and hardware
    version information of the Module.*/
    memcpy(radio.type, b+SXI_MOD_CFG_IND_MODULE_TYPE_OFFSET, SXI_REVISION_SIZE);

    /* Module Product hardware revision information. */
    memcpy(radio.hw_rev, b+SXI_MOD_CFG_IND_MODULE_HW_REV_OFFSET, SXI_REVISION_SIZE);

    /* Module Product software revision information */
    memcpy(radio.sw_rev, b+SXI_MOD_CFG_IND_MODULE_SW_REV_OFFSET, SXI_REVISION_SIZE);

    /* Module SXI Protocol software revision information */
    memcpy(radio.sxi_rev, b+SXI_MOD_CFG_IND_SXI_REV_OFFSET, SXI_REVISION_SIZE);
    
    /* Base Band chip set revision information */
    memcpy(radio.bb_rev, b+SXI_MOD_CFG_IND_BB_REV_OFFSET, SXI_REVISION_SIZE);

    /* HDEC chip set revision information */
    memcpy(radio.hdec_rev, b+SXI_MOD_CFG_IND_HDEC_REV_OFFSET, SXI_REVISION_SIZE);

    /* RF chip set revision information */
    memcpy(radio.rf_rev, b+SXI_MOD_CFG_IND_RF_REV_OFFSET, SXI_REVISION_SIZE);

    /* 32-bit bitfield reporting the Module features and capabilities. */
    radio.cap = b4();

    /* Instant Replay buffer capacity in seconds. */
    radio.blen = b2();

    /* Module Serial Program Loader (SPL) software revision information */
    if  (pl > SXI_MOD_CFG_IND_SPL_REV_OFFSET)
        memcpy(radio.spl_rev, b+SXI_MOD_CFG_IND_SPL_REV_OFFSET, SXI_REVISION_SIZE);

    /* Maximum number of Smart Favorites supported by Module  */
    if  (pl > SXI_MOD_CFG_IND_MAX_SMART_FAV_OFFSET)
        radio.max_smf = b[SXI_MOD_CFG_IND_MAX_SMART_FAV_OFFSET];

    /* Maximum number of Tune Mix Channels supported by the Module */
    if  (pl > SXI_MOD_CFG_IND_MAX_TUNE_MIX_OFFSET)
        radio.max_tmix = b[SXI_MOD_CFG_IND_MAX_TUNE_MIX_OFFSET];

    /* Maximum number of Sports flash channels supported by the Module */
    if  (pl > SXI_MOD_CFG_IND_MAX_SPORT_FLASH_OFFSET)
        radio.max_sptfl = b[SXI_MOD_CFG_IND_MAX_SPORT_FLASH_OFFSET];

    /* Maximum number of Traffic/Weather Now Channels supported by the Module */
    if  (pl > SXI_MOD_CFG_IND_MAX_TW_NOW_OFFSET)
        radio.max_twnow = b[SXI_MOD_CFG_IND_MAX_TW_NOW_OFFSET];

#ifndef SXM_DEBUG_PRODUCTION
    DEBUG_PKT("ModType(%d.%d.%d), ModHWRev(%d.%d.%d), ModSWRev(%d.%d.%d)",
        radio.type[0], radio.type[1], radio.type[2],
        radio.hw_rev[0], radio.hw_rev[1], radio.hw_rev[2],
        radio.sw_rev[0], radio.sw_rev[1], radio.sw_rev[2]);
    DEBUG_PKT("SXI Rev(%d.%d.%d), BB Rev(%d.%d.%d), HDecRev(%d.%d.%d)",
        radio.sxi_rev[0], radio.sxi_rev[1], radio.sxi_rev[2],
        radio.bb_rev[0], radio.bb_rev[1], radio.bb_rev[2],
        radio.hdec_rev[0], radio.hdec_rev[1], radio.hdec_rev[2]);
    DEBUG_PKT("RF Rev(%d.%d.%d), SPL Rev(%d.%d.%d)",
        radio.rf_rev[0], radio.rf_rev[1], radio.rf_rev[2],
        radio.spl_rev[0], radio.spl_rev[1], radio.spl_rev[2]);
    DEBUG_PKT("Capability(%08x), Dur of buffer(%d)", radio.cap, radio.blen);
    DEBUG_PKT("MaxSmartFav(%d), MaxTuneMix(%d), MaxSportFlash:(%d), MaxT&WNow(%d)",
        radio.max_smf, radio.max_tmix, radio.max_sptfl, radio.max_twnow);
#endif

    /* SXMRadio is now valid */
    dvalid |= BIT(7);

    /* done with updating. release the mutex so higher thread can access 
     the data  */
    UNLOCK(update);
    
}


/*******************************************************************************
*
* Function    : sxm_sxi_update_power_mode
*
* Description : This function process the SXI Power Mode Indication
*               message.
*
*
* Parameters  : b -     Buffer holding the SXI indication message.
*               pl -    Size of the SXI indication message.  
*
*
*
* Returns     : None. 
*
*******************************************************************************/

void sxm_sxi_update_power_mode(byte *b, int pl) {            //SXI_POWER_MODE_IND

    /* size is not used, prevent compiler warning */ 
    (void)pl;

    /* Since the SXM module is powered down, there is no more global data collected */
    /* initialize the data structure valid mask which is used to determine if 
    the data is received from the SXM module */
    sxm_sxi_global_init(FALSE);

    /* close the sxi cfile and commit the data to NVM storage */
    sxi_cfile_stop();

    /* save the power down status */
    pwrmode.code = b[SXI_IND_STATUS_CODE_OFFSET];

   dvalid |= BIT(12);
}

/*******************************************************************************
*
* Function    : sxm_sxi_update_smon
*
* Description : This function process the SXI status Indication message. 
*
*
* Parameters  : b -     Buffer holding the SXI indication message.
*               pl -    Size of the SXI indication message.  
*
*
* Returns     : None. 
*
*******************************************************************************/

void sxm_sxi_update_smon(byte *b, int pl) {             //SXI_STATUS_IND

    SXMByteBuff bparse, *bp;
    byte code;

    /* Is the status code indication set to successful ? */
    if (b[SXI_IND_STATUS_CODE_OFFSET] != IC_NOMINAL) {
        /* FAILURE - cannot process the status monitor data */
        ERROR_PKT("Status code indication (%u) != IC_NOMINAL",
                  b[SXI_IND_STATUS_CODE_OFFSET]);
        return;
    }

    /* lets skip over the SXI message opcode (2 bytes), transaction ID (1 byte), and 
     status code (1 byte) and start parsing the indication payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI_IND_PAYLOAD_OFFSET);

    /* get the update mutex. This prevents conflicts when updating 
     the channel information and higher thread accessing the same channel 
     information */
    LOCK(update);

    /* process the monitor status data */
    switch ((code = b1())) {

        /***********************************/
        /* NORMAL MONITOR STATUS           */
        /***********************************/
        /* signal status */
        case SXI_MONITOR_SIGNAL_STATUS:
            /* report signal status (Very Weak, Weak,...,Good)*/
            sxm_signal.bars = b1();

            /* report antenna status (ANT OK, ANT DISCONNECTED,...) */
            sxm_signal.antenna = b1();
            sxm_signal.valid |= BIT(SIGNAL_STATUS_BARS_ANTENNA_VALID_BIT);
            dvalid |= BIT(9);
            break;

        /* antenna aiming signal levels */
        case SXI_MONITOR_ANTENNA_AIMING:
            /* calculated received signal level of the satellite signal */
            sxm_signal.aim1 = b1();

            /* calculated received signal level of the terrestrial signal */
            sxm_signal.aim2 = b1();
            sxm_signal.valid |= BIT(ANTENNA_AIMING_VALID_BIT);
            dvalid |= BIT(9);
            break;

        /* audio decoder bitrate */
        case SXI_MONITOR_DECODER_BITRATE:
            sxm_signal.bitrate = b1();
            sxm_signal.valid |= BIT(DECODER_BITRATE_VALID_BIT);
            dvalid |= BIT(9);
            break;

        /* Normal Signal Quality:Provides all the information needed for display on 
        the TA1 Diagnostic Signal Quality display  */
        case SXI_MONITOR_SIGNAL:
            sxm_signal.quality.signal_strength = b1();
            sxm_signal.quality.tuner_status = b1();
            sxm_signal.quality.ensa_lock_status = b1();
            sxm_signal.quality.ensb_lock_status = b1();
            sxm_signal.quality.ber_s1 = b2();
            sxm_signal.quality.ber_s2 = b2();
            sxm_signal.quality.ber_t = b2();
            sxm_signal.quality.cn_s1a = b1();
            sxm_signal.quality.cn_s1b = b1();
            sxm_signal.quality.cn_s2a = b1();
            sxm_signal.quality.cn_s2b = b1();
            sxm_signal.quality.rse_words = b2();
            sxm_signal.quality.rse_sat_symb = b2();
            sxm_signal.quality.rse_terr_symb = b2();
            sxm_signal.quality.tuner_freq_off = (short)b2();
            sxm_signal.quality.rssi = (short)b2();
            sxm_signal.valid |= BIT(SIGNAL_QUALITY_VALID_BIT);
            dvalid |= BIT(9);
            break;

        /* Overlay Signal Quality:Provides all the information needed for display on 
        the TA1 Diagnostic Signal Quality display  */
        case SXI_MONITOR_OVERLAY_SIGNAL:
            sxm_signal.overlay_quality.receiver_state = b1();
            sxm_signal.overlay_quality.ober_s1a = b2();
            sxm_signal.overlay_quality.ober_s2a = b2();
            sxm_signal.overlay_quality.ober_ta = b2();
            sxm_signal.overlay_quality.ober_s1b = b2();
            sxm_signal.overlay_quality.ober_s2b = b2();
            sxm_signal.overlay_quality.ober_tb = b2();
            sxm_signal.overlay_quality.pipe_0a = b2();
            sxm_signal.overlay_quality.pipe_1a = b2();
            sxm_signal.overlay_quality.pipe_2a = b2();
            sxm_signal.overlay_quality.pipe_0b = b2();
            sxm_signal.overlay_quality.pipe_1b = b2();
            sxm_signal.overlay_quality.pipe_2b = b2();
            sxm_signal.valid |= BIT(OVERLAY_SIGNAL_QUALITY_VALID_BIT);
            dvalid |= BIT(9);
            break;

        /* GPS DataThis status monitor provides position and time information to the
        Host. XM position information is reported in degrees. */
        case SXI_MONITOR_GPS_DATA: {
            int ilat, flat;

            /* XM Latitude Integer */
            ilat = b1();

            /* XM Latitude Fraction */
            flat = b2();

#if SXM_USE_FIX
            gps.xm_lat = (ilat << 15) | (flat >> 1);
#else
            gps.xm_lat = (SXMFLOAT)ilat + (SXMFLOAT)flat/65536;
#endif

            /* XM Longitude Integer */
            ilat = b1();

            /* XMLongitude Fraction  */
            flat = b2();

#if SXM_USE_FIX
            gps.xm_lon = -((ilat << 15) | (flat >> 1));
#else
            gps.xm_lon = -((SXMFLOAT)ilat + (SXMFLOAT)flat/65536);
#endif

            /* Ext UTC Time Hours */
            gps.hours = b1();

            /* Ext UTC Time Minutes  */
            gps.mins = b1();

            /* Ext UTC Time Seconds */
            gps.secs = b1();

            /* Ext Latitude Integer */
            ilat = b1();

            /* Ext Latitude Fraction */
            flat = b2();
            
#if SXM_USE_FIX
            gps.ext_lat = (ilat << 15) | (flat >> 1);
#else
            gps.ext_lat = (SXMFLOAT)ilat + (SXMFLOAT)flat / 65536;
#endif

            /* Ext Longitude Integer */
            ilat = b1();

            /* Ext Longitude Fraction */
            flat = b2();
            
#if SXM_USE_FIX
            gps.ext_lon = -((ilat << 15) | (flat >> 1));
#else
            gps.ext_lon = -((SXMFLOAT)ilat + (SXMFLOAT)flat / 65536);
#endif

            /* Ext Altitude */
            gps.ext_alt = b2();

            /* ExtSatsUsed */
            gps.ext_sats = b1();

            /* ExtQuality */
            gps.ext_quality = b1();
            dvalid |= BIT(4);
            break;
        }

        /* SXM Link Information */
        case SXI_MONITOR_LINK_INFO:
            /* Link Layer Number of confirmation timeouts */
            sxm_link.ctimeout = b4();

            /* Link Layer Number of data packets available but not sent to the Host */
            sxm_link.data_drop = b4();

            /* Link Layer Number of data packets transmitted */
            sxm_link.data_sent = b4();

            /* Number of audio packets available but not sent to the Host */
            sxm_link.audio_drop = b4();

            /* Number of audio packets transmitted */
            sxm_link.audio_sent = b4();
            dvalid |= BIT(5);
            break;

        /* Audio Presence status - reports the presence of audio at the I2S */
        case SXI_MONITOR_AUDIO_PRESENCE:
            sxm_signal.audio_presence = b1();
            sxm_signal.valid |= BIT(AUDIO_PRESENCE_VALID_BIT);
            dvalid |= BIT(9);
            break;

        /***********************************/
        /* ENGINEERING MONITOR STATUS      */
        /***********************************/
        /* Engineering decoder status */
        case SXI_MONITOR_DECODER_STATUS:
            memcpy(eng_dec.eng, bp->b, SXI_MONITOR_DECODER_STATUS_SIZE);
            evalid |= BIT(3);
            break;

            /* Engineering signal offsets */
        case SXI_MONITOR_SIGNAL_OFFSETS:
            memcpy(eng_offset.eng, bp->b, SXI_MONITOR_SIGNAL_OFFSETS_SIZE);
            evalid |= BIT(5);
            break;

        /* Engineering overlay pipe configuration */
        case SXI_MONITOR_OVERLAY_PIPE_CONFIGURATION:
            memcpy(eng_pipe.eng, bp->b, SXI_MONITOR_OVERLAY_PIPE_CONFIGURATION_SIZE);
            evalid |= BIT(6);
            break;

        /* Engineering data layer status */
        case SXI_MONITOR_DATA_LAYER_STATUS:
            memcpy(eng_data.eng, bp->b, SXI_MONITOR_DATA_LAYER_STATUS_SIZE);
            evalid |= BIT(1);
            break;

        /* Engineering module queue status */
        case SXI_MONITOR_MODULE_QUEUE_STATUS:
            memcpy(eng_queue.eng, bp->b, SXI_MONITOR_MODULE_QUEUE_STATUS_SIZE);
            evalid |= BIT(8);
            break;

        /* Engineering MFC one counter */
        case SXI_MONITOR_MFC_ONE_COUNTER:
            eng_mfc = b4();
            evalid |= BIT(4);
            break;

        /* Engineering Audio Decoder status */
        case SXI_MONITOR_AUDIO_DECODER_STATUS:
            memcpy(eng_audio_dec.eng, bp->b, SXI_MONITOR_AUDIO_DECODER_STATUS_SIZE);
            evalid |= BIT(0);
            break;

        /* Engineering UPC values */
        case SXI_MONITOR_UPC_VALUES:
            memcpy(eng_upc.eng, bp->b, SXI_MONITOR_UPC_VALUES_SIZE);
            evalid |= BIT(9);
            break;

        /* Engineering normal extended signal quality */
        case SXI_MONITOR_EXTENDED_SIGNAL_QUALITY:
            memcpy(eng_quality.eng, bp->b, SXI_MONITOR_EXTENDED_SIGNAL_QUALITY_SIZE);
            evalid |= BIT(7);
            break;

        /* Engineering overlay extended signal quality */
        case SXI_MONITOR_OVERLAY_SIGNAL_QUALITY:
            memcpy(eng_quality.oeng, bp->b, SXI_MONITOR_OVERLAY_SIGNAL_QUALITY_SIZE);
            evalid |= BIT(7);
            break;

        default:
            WARN_PKT("Unknown monitor update code: %02x", code);
            break;

    }

    /* done with updating. release the mutex so higher thread can access 
    the status monitor information  */
    UNLOCK(update);
    
}

void sxm_sxi_update_scan_available_items_from(const SXMScanItems * from)
{
    /* get the update mutex. This prevents conflicts when updating
    the channel information and higher thread accessing the same channel
    information */
    LOCK(update);

    scanitems = *from;
    dvalid |= BIT(14);

    /* done with updating. release the mutex so higher thread can access
    the status monitor information  */
    UNLOCK(update);
}

/*******************************************************************************
*
* Function    : sxm_sxi_update_event
*
* Description : This function process the SXI event indication message. 
*              MOST IMPORTANT: if event code is set to EV_SYS_RESET, then
*              host must reset the SXM module. 
*
*
* Parameters  : b -     Buffer holding the SXI indication message.
*               pl -    Size of the SXI indication message.  
*
*
* Returns     : None. 
*
*******************************************************************************/

void sxm_sxi_update_event(byte *b, int pl) {            //SXI_EVENT_IND

    SXMByteBuff bparse, *bp;
    int i; 
    
    /* lets skip over the SXI message opcode (2 bytes), transaction ID (1 byte), and 
     and start parsing the indication payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI_IND_STATUS_CODE_OFFSET);

    /* get the update mutex. This prevents conflicts when updating 
     the channel information and higher thread accessing the same channel 
     information */
    LOCK(update);

    /* event code could be EV_SYS_RESET which will require the host to 
    reset to the SXM module */
    event.code = b1();

    /* event data */
    for(i = 0; i < SXI_EVENT_DATA_SIZE; i++)
        event.data[i] = b2();
    
    dvalid |= BIT(2);

      /* done with updating. release the mutex so higher thread can access 
    the information  */
    UNLOCK(update);
      
}

/*******************************************************************************
*
* Function    : sxm_sxi_update_subscription
*
* Description : This function process the SXI Subscription Status Indication.
*
*
* Parameters  : b -     Buffer holding the SXI indication message.
*               pl -    Size of the SXI indication message.  
*
*
* Returns     : None. 
*
*******************************************************************************/

void sxm_sxi_update_subscription(byte *b, int pl) {     //SXI_SUB_STATUS_IND

    SXMByteBuff bparse, *bp;

    /* lets skip over the SXI message opcode (2 bytes), transaction ID (1 byte), and 
     and start parsing the indication payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI_IND_STATUS_CODE_OFFSET);

    /* get the update mutex. This prevents conflicts when updating 
     the channel information and higher thread accessing the same channel 
     information */
    LOCK(update);

    /* get the status code indication for subscription (IC_NOMINAL, 
    IC_FA_ERROR_CAP_IO_ERROR, IC_FA_ERROR_NVM_INVALID,...,etc) */
    subs.code = b1();

    /* radio identification - RadioId */
    sxm_bytebuff_blob(bp, &subs.id[0], sizeof(subs.id));
    subs.id[sizeof(subs.id) - 1U] = '\0';

    /* subscription status (Not subscribed, subscribed) */
    subs.status = b1();

    /* reason code  - These reason codes correspond to text messages
    the Host can display */
    subs.reason = b1();

    /* Day of the month when Module will enter the Suspended 
    subscription state */
    subs.day = b1();

    /* Month when Module will enter the Suspended subscription state */
    subs.month = b1();

    /* Year when Module will enter the Suspended subscription state */
    subs.year = b1();

    /* Null terminated descriptive string indicating the reason the radio 
    will be suspended on the suspend date. */
    bstring(subs.text);

    /* Null terminated string providing the phone number for the user 
    to contact SXM to resolve subscription issues. */
    bstring(subs.phone);

    /* Skip reserved field */
    b1();

    /* IVSM_ID */
    subs.ivsm_id = b4();

    /* ExtendedSubscriptionStatus  */
    subs.extended_status = b1();

    dvalid |= BIT(10);

    /* done with updating. release the mutex so higher thread can access 
    the information  */
    UNLOCK(update);

}

/*******************************************************************************
*
* Function    : sxm_sxi_update_time
*
* Description : This function process the SXI Time Indication. 
*
*
* Parameters  : b -     Buffer holding the SXI indication message.
*               pl -    Size of the SXI indication message.  
*
*
* Returns     : None. 
*
*******************************************************************************/

void sxm_sxi_update_time(byte *b, int pl) {             //SXI_TIME_IND
    SXMTime localSxmtime;

    /* size is not used, prevent compiler warning */ 
    (void)pl;

    /* get the update mutex. This prevents conflicts when updating 
     the channel information and higher thread accessing the same channel 
     information */
    LOCK(update);

    /* Current hour of the day for adjusted SiriusXM network time */
    sxmtime.hour = b[SXI_TIME_IND_HOUR_OFFSET];

    /* Current minute of the hour for adjusted SiriusXM network time */
    sxmtime.min = b[SXI_TIME_IND_MINUTE_OFFSET];

    /* Current second of the minute for adjusted SiriusXM network time
     * but the SXi doesn't provide seconds the 0 should be used
     */
    sxmtime.sec = 0;

    /* Current year for adjusted SiriusXM network date/time */
    sxmtime.year = (ushort)(2000U + b[SXI_TIME_IND_YEAR_OFFSET]);

    /* Current month of the year for adjusted SiriusXM network date/time. */
    sxmtime.mon = b[SXI_TIME_IND_MONTH_OFFSET];

    /* : Current day of the month for adjusted SiriusXM network date/time. */
    sxmtime.day = b[SXI_TIME_IND_DAY_OFFSET];
    
    dvalid |= BIT(11);

    /* Keep thread safe copy of the time */
    localSxmtime = sxmtime;

    /* Check whether Channel Metadata is collecting for too long */
    if (ch_meta_collect_timeout > 0 && root != NULL && ch_coll == EXT_METADATA_COLLECTING && ce_metadata != NULL) {
        if (ch_meta_collect_timeout > 1) {
            --ch_meta_collect_timeout;
        } else if (bIsLineupReceived) {
            DEBUG_PKT("Channel Metadata collecting timeout");
            sxm_sxi_ch_meta_table_complete();
        }
    }

    /* done with updating. release the mutex so higher thread can access 
    the information  */
    UNLOCK(update);

    sxm_lli_time_update(&localSxmtime);
}


/*******************************************************************************
*
* Function    : sxm_sxi_update_package
*
* Description : This function process the SXI factory activation package indication. 
*
*
* Parameters  : b -     Buffer holding the SXI indication message.
*               pl -    Size of the SXI indication message.  
*
*
* Returns     : None. 
*
*******************************************************************************/

void sxm_sxi_update_package(byte *b, int pl) {          //SXI_FA_PKG_IND

    SXMByteBuff bparse, *bp;
    uint bytes;

    /* Buffer contents (50 bytes) will be provided as is, since it is exactly what MPFA 
       Validate command requires */
    bp = sxm_bytebuff_init(&bparse, b, pl, 0);

    /* get the update mutex. This prevents conflicts when updating 
     the channel information and higher thread accessing the same channel 
     information */
    LOCK(update);

    /* Read whole indication data content */
    bytes = sxm_bytebuff_blob( bp, package.buffer, sizeof(package.buffer));

    if (bytes == sizeof(package.buffer)) {
        dvalid |= BIT(6);
    }

    /* done with updating. release the mutex so higher thread can access 
    the information  */
    UNLOCK(update);
    
}

/*******************************************************************************
*
* Function    : sxm_sxi_update_pad
*
* Description : This function processes the SXI metadata indication and SXI look ahead 
*               metadata indication.
*
*
* Parameters  : b -     Buffer holding the SXI indication message.
*               pl -    Size of the SXI indication message.  
*
*
* Returns     : None. 
*
*******************************************************************************/

void sxm_sxi_update_pad_from(const MetadataInd * from) {

    AudioChannel * chan = &channel[from->sid];

    /* get the update mutex. This prevents conflicts when updating
       the channel information and higher thread accessing the same channel
       information */
    LOCK(update);

    chan->p = from->p;  /* just keep the data */

    /* metadata is valid and available for processing */
    chan->valid |= BIT(1);

    /* Is it possible to update the pad with this given track metadata */
    if ((audtune.code == IC_NOMINAL) && (audtune.sid == from->sid)) {
        audtune.p = chan->p;
    }

    UNLOCK(update);
}

/*******************************************************************************
*
* Function    : sxm_sxi_update_la_pad_from
*
* Description : This function processes the SXI metadata indication and SXI look ahead
*               metadata indication.
*
*
* Parameters  : b -     Buffer holding the SXI indication message.
*               pl -    Size of the SXI indication message.
*
*
* Returns     : None.
*
*******************************************************************************/

void sxm_sxi_update_la_pad_from(const LAMetadataInd * from) {

    AudioChannel * chan = &channel[from->sid];

    /* get the update mutex. This prevents conflicts when updating
       the channel information and higher thread accessing the same channel
       information */
    LOCK(update);

    chan->l = from->l;  /* just keep the data */

    /* lookahead metadata is valid and available for processing */
    chan->valid |= BIT(2);

    UNLOCK(update);
}

/*******************************************************************************
*
* Function    : sxm_sxi_update_replay (FOR INSTANT REPLAY)
*
* Description : This function process the SXI IR Playback Information Indication 
*               Current Playing Songs/Tracks stored in SXM Module SDRAM or Instant 
*               Replay buffer in SDRAM.
*
*               SXM MODULE (SDAR) INSTANT REPLAY CURRENT PLAYING SONG/TRACK
*
* Parameters  : b -     Buffer holding the SXI indication message.
*               pl -    Size of the SXI indication message.  
*
*
* Returns     : None. 
*
*******************************************************************************/

void sxm_sxi_update_replay_from(const IRPlaybackInfoInd * from) {

    /* get the update mutex. This prevents conflicts when updating 
    the channel information and higher thread accessing the same channel 
    information */
    LOCK(update);

    replay.r = from->r;         /* just keep the data */

    /* SXMReplay (r) - replay information data is valid */
    replay.valid |= BIT(1);

    /* done with updating. release the mutex so higher thread can access 
    the information */
    UNLOCK(update);
}

/*******************************************************************************
*
* Function    : sxm_sxi_update_replay_meta (FOR INSTANT REPLAY)
*
* Description : This function process the SXI IR Playback Metadata indication. 
*               Current Playing Songs/Tracks stored in SXM Module SDRAM or Instant 
*               Replay buffer in SDRAM.
*
*               SXM MODULE (SDAR) INSTANT REPLAY CURRENT PLAYING SONG/TRACK
*
*               The following fields are reserved in replay.cb structure and do not get
*               populated: refcat, attr, rr. They should be treated as reserved fields and
*               data contained in them is not valid. This only applies to replay mode and not
*               live mode.
*
* Parameters  : b -     Buffer holding the SXI indication message.
*               pl -    Size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

void sxm_sxi_update_replay_meta_from(const IRPlaybackMetadataInd * from) {

    /* get the update mutex. This prevents conflicts when updating
    the channel information and higher thread accessing the same channel 
    information */
    LOCK(update);

    replay.is = from->is;
    replay.cb = from->cb;
    replay.ce = from->ce;
    replay.p = from->p;

    /* Replay Playback ID/status (is) is valid */
    /* Replay SXMChannelBas (cb) information (includes channel number, channel name,..) is valid  */
    /* Replay SXMChannelExt (ce) information is valid  */
    /* Replay SXMPad (p) information (includes artist name, song title,...) is valid */
    replay.valid |= BIT(0);

    /* done with updating. release the mutex so higher thread can access 
    the information */
    UNLOCK(update);
}

/*******************************************************************************
*
* Function    : sxm_sxi_update_record (FOR INSTANT REPLAY BUFFER)
*
* Description : This function process the SXI IR Record Information Indication 
*               Songs/Tracks stored in SXM Module SDRAM. (Instant Replay buffer in SDRAM.)
*
*               SXM MODULE (SDAR) INSTANT REPLAY BUFFER in SDRAM
*
*
* Parameters  : b -     Buffer holding the SXI indication message.
*               pl -    Size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

void sxm_sxi_update_record_from(const IRRecordInfoInd * from) {

    /* get the update mutex. This prevents conflicts when updating
    the channel information and higher thread accessing the same channel 
    information */
    LOCK(update);

    replay.ri = from->ri;

    /* additional fields which get calculated on the fly for IR buffer info */
    if (dvalid & BIT(7)) {
         replay.ri.toLivePointSec = (ushort)(((int)radio.blen * replay.ri.buffer) / 100);
         replay.ri.fromLivePoiontToEndOfBufSec = (ushort)(radio.blen - replay.ri.toLivePointSec);
    } else {
        replay.ri.toLivePointSec = replay.ri.fromLivePoiontToEndOfBufSec = 0;
    }

    /* IR Record SXMReplayInfo (ri) information (IR buffer newest ID, IR buffer oldest ID,...) is valid */
    replay.valid |= BIT(3);

    /* done with updating. release the mutex so higher thread can access 
    the information */
    UNLOCK(update);
}

/*******************************************************************************
*
* Function    : sxm_sxi_update_record_meta (FOR INSTANT REPLAY BUFFER)
*
* Description : This function process the SXI IR Record Metadata Indication message. 
*               Songs/Tracks stored in SXM Module SDRAM. (Instant Replay buffer in SDRAM.)
*
*               SXM MODULE (SDAR) INSTANT REPLAY BUFFER in SDRAM
*
* Parameters  : b -     Buffer holding the SXI indication message.
*               pl -    Size of the SXI indication message. 
*
* Returns     : None. 
*
*******************************************************************************/

void sxm_sxi_update_record_meta_from(const IRRecordMetadataInd * from) {

    /* get the update mutex. This prevents conflicts when updating
     the channel information and higher thread accessing the same channel 
     information */
    LOCK(update);

    replay.ris = from->is;
    replay.rd = from->d;
    replay.rcb = from->cb;
    replay.rce = from->ce;
    replay.rp = from->p;

    /* IR Record Playback ID/status (ris) is valid */
    /* IR Record SXMChannelBas(rce)  informaton (includes channel number, channel name,..) is valid  */
    /* IR Record SXMChannelExt(rce)  informaton is valid  */
    /* IR Record SXMPad (rp)  information (includes artist name, song title,...) is valid */
    /* IR Record Duration (rd) is valid */
    replay.valid |= BIT(2);

    /* done with updating. release the mutex so higher thread can access 
    the information */
    UNLOCK(update);
}

/*******************************************************************************
*
* Function    : sxm_sxi_update_bulletin_status
*
* Description : This function process the SXI Bulletin Status Indication message. 
 
*
* Parameters  : b -     Buffer holding the SXI indication message.
*               pl -    Size of the SXI indication message. 
*
* Returns     : None. 
*
*******************************************************************************/

void sxm_sxi_update_bulletin_status_from(const BulletinStatusInd * from) {

    /* get the update mutex. This prevents conflicts when updating 
     the channel information and higher thread accessing the same channel 
     information */
    LOCK(update);

    replay.bs = from->bs;

    /* SXMBulletinStatus (bs) Bulletin Status Information is available */
    replay.valid |= BIT(4);

    /* done with updating. release the mutex so higher thread can access 
    the information */
    UNLOCK(update);
}


/*******************************************************************************
*
* Function    : sxm_sxi_update_flash_status
*
* Description : This function process the SXI Flash Indication to report information 
*               about a SXM module detected flash event as a result of a flash monitor
*               preivously established. 
*
* Parameters  : b -     Buffer holding the SXI indication message.
*               pl -    Size of the SXI indication message. 
*
* Returns     : None. 
*
*******************************************************************************/

void sxm_sxi_update_flash_status_from(const FlashInd * from) {

    /* get the update mutex. This prevents conflicts when updating 
     the channel information and higher thread accessing the same channel 
     information */
    LOCK(update);

    replay.fs = from->fs;

    /* SXMFlashStatus (bs) Flash Status Information is available */
    replay.valid |= BIT(5);

    /* done with updating. release the mutex so higher thread can access 
    the information */
    UNLOCK(update);
}

/*******************************************************************************
*
* Function    : sxm_sxi_update_debug
*
* Description : This function process the SXI Debug Module Indication. 
*
*
* Parameters  : b -     Buffer holding the SXI indication message.
*               pl -    Size of the SXI indication message. 
*
* Returns     : None. 
*
*******************************************************************************/

void sxm_sxi_update_debug(byte *b, int pl) {                    //SXI_DEBUG_MODULE_IND
    SXMByteBuff bparse, *bp;

    /* lets skip over the SXI message opcode (2 bytes) and  transaction ID (1 byte)
    and start parsing the indication from the status code */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI_IND_STATUS_CODE_OFFSET);

    /* get the update mutex. This prevents conflicts when updating 
    the channel information and higher thread accessing the same channel 
    information */
    LOCK(update);

    /* Debug message identifier which can be used to reduce the amount of
    text needed for the debug message by specifying a pre-defined text string.*/
    eng_debug.id = b2();

    /* Debug message text string. */
    bstring(eng_debug.msg);
    
    evalid |= BIT(2);

    /* done with updating. release the mutex so higher thread can access 
    the information */
    UNLOCK(update);
}

/*******************************************************************************
*
* Function    : sxm_sxi_update_memory
*
* Description : This function process the SXI Memory Monitor Indication. 
*
*
* Parameters  : b -     Buffer holding the SXI indication message.
*               pl -    Size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

void sxm_sxi_update_memory(byte *b, int pl) {                   //SXI_MEM_MON_IND

    SXMByteBuff bparse, *bp;
    int i;


    /* lets skip over the SXI message opcode (2 bytes) and  transaction ID (1 byte)
    and start parsing the indication from the status code */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI_IND_STATUS_CODE_OFFSET);

    /* get the update mutex. This prevents conflicts when updating 
    the channel information and higher thread accessing the same channel 
    information */
    LOCK(update);

    /* MemoryMonitorID - ID assigned to this memory monitor in the corresponding Memory Monitor 
    Setup Message. A value of 0 indicates this was a one-time read of the data items */
    eng_memory.mid = b1();

    /* Number of data items read. */
    eng_memory.count = b2();

    /* Type of data items read. Is it 8 bits, 16 bits, or 32 bits ? */
    eng_memory.type = b1();

    /* Is it 8 bit data type ? */
    if  (eng_memory.type == SXI_MEM_MON_8_BIT) {
        /* range check */
        if  (eng_memory.count >= SXI_MEM_MON_IND_DATA_8BIT_MAX_SIZE)
            eng_memory.count = SXI_MEM_MON_IND_DATA_8BIT_MAX_SIZE;
        for(i = 0; i < eng_memory.count; i++)
            eng_memory.data.b[i] = b1();



    /* Is it 16 bit data type ? */
    } else if  (eng_memory.type == SXI_MEM_MON_16_BIT) {
        /* range check */
        if  (eng_memory.count >= SXI_MEM_MON_IND_DATA_16BIT_MAX_SIZE)
                eng_memory.count = SXI_MEM_MON_IND_DATA_16BIT_MAX_SIZE;
        for(i = 0; i < eng_memory.count; i++)
            eng_memory.data.s[i] = b2();


    /* Is it 32 bit data type ? */
    } else if  (eng_memory.type == SXI_MEM_MON_32_BIT) {
        /* range check  */
        if  (eng_memory.count >= SXI_MEM_MON_IND_DATA_32BIT_MAX_SIZE)
                eng_memory.count = SXI_MEM_MON_IND_DATA_32BIT_MAX_SIZE;
       for(i = 0; i < eng_memory.count; i++)
            eng_memory.data.i[i] = b4();
    }

    /* SXMEngMemory data is valid */
    evalid |= BIT(10);
    
    /* done with updating. release the mutex so higher thread can access 
    the information */
    UNLOCK(update);
    
}

/*******************************************************************************
*
* Function    : sxm_sxi_update_fa
*
* Description : This function process the SXI factory activation Indication. 
*
*
* Parameters  : b -     Buffer holding the SXI indication message.
*               pl -    Size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/


void sxm_sxi_update_fa(byte *b, int pl) {                       //SXI_FA_IND
    SXMByteBuff bparse, *bp;

    /* lets skip over the SXI message opcode (2 bytes) and  transaction ID (1 byte)
     and start parsing the indication from the status code */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI_IND_STATUS_CODE_OFFSET);

    /* get the update mutex. This prevents conflicts when updating 
    the channel information and higher thread accessing the same channel 
    information */
    LOCK(update);

    /* SXI Indication code (Nominal, Invalid Image, Suspended, 
    Invalid CRC */
    fa.code = b1();

    /* Radio ID */
    sxm_bytebuff_blob(bp, &fa.id[0], sizeof(fa.id));
    fa.id[sizeof(fa.id) - 1U] = '\0';

    /* SXMFactory data is valid */
    dvalid |= BIT(3);

    /* done with updating. release the mutex so higher thread can access 
    the information */
    UNLOCK(update);
}

/*******************************************************************************
*
* Function    : sxm_sxi_update_ip_device_auth
*
* Description : This function processes the IP Device Auth data 
*
*
* Parameters  : b -     Buffer holding the SXI indication message.
*               pl -    Size of the SXI indication message. 
*
*
* Returns     : TRUE - the data has been updated, FALSE - otherwise 
*
*******************************************************************************/

BOOL sxm_sxi_update_ip_device_auth(byte *b, int pl) { // SXI_IP_DEVICE_AUTH
    SXMByteBuff bparse, *bp;
    SXMIPDeviceAuth interStorage;
    BOOL bResult = FALSE;

    /* lets skip over the SXI message opcode (2 bytes),
     * transaction ID (1 byte) and status code, and start parsing
     * the indication from the status code */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI_IND_PAYLOAD_OFFSET);
    
    /* read the array using the bit-buff and make sure is has enough data in
    accordance with SXi spec */
    if (sxm_bytebuff_blob(bp, interStorage.ChallengeResponse,
            SXI_IP_DEVICE_AUTH_CHALLENGERESPONSE_LEN) ==
                SXI_IP_DEVICE_AUTH_CHALLENGERESPONSE_LEN) {
        /* get the update mutex. This prevents conflicts when updating 
        the channel information and higher thread accessing the same channel 
        information */
        LOCK(update);

        /* SXMIPDeviceAuth data is valid */
        ipauth = interStorage;
        dvalid |= BIT(15);
        bResult = TRUE;

        /* done with updating. release the mutex so higher thread can access 
        the information */
        UNLOCK(update);
    }
    return bResult;
}

/*******************************************************************************
*
* Function    : sxm_sxi_update_auth_state
*
* Description : This function processes the Auth State data 
*
*
* Parameters  : b -     Buffer holding the SXI indication message.
*               pl -    Size of the SXI indication message. 
*
*
* Returns     : TRUE - the data has been updated, FALSE - otherwise 
*
*******************************************************************************/

BOOL sxm_sxi_update_auth_state(byte *b, int pl) { // SXI_AUTH_STATE
    SXMByteBuff bparse, *bp;
    SXMAuthState interStorage;
    BOOL bResult = FALSE;

    /* lets skip over the SXI message opcode (2 bytes),
     * transaction ID (1 byte) and status code, and start parsing
     * the indication from the status code */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI_IND_PAYLOAD_OFFSET);
    
    /* read the array using the bit-buff and make sure is has enough data in
    accordance with SXi spec */
    if (sxm_bytebuff_blob(bp, interStorage.AuthStatePellet,
            SXI_AUTH_STATE_AUTHSTATEPELLET_LEN) ==
                SXI_AUTH_STATE_AUTHSTATEPELLET_LEN) {
        /* get the update mutex. This prevents conflicts when updating 
        the channel information and higher thread accessing the same channel 
        information */
        LOCK(update);

        /* SXMAuthState data is valid */
        authstate = interStorage;
        dvalid |= BIT(16);
        bResult = TRUE;

        /* done with updating. release the mutex so higher thread can access 
        the information */
        UNLOCK(update);
    }
    return bResult;
}

/***************************************************************************//**
* This function initializes the global data structures which are used
* to store data received from the SXM module (channel names, artist name,
* song title,...) and initializes the SXI cycle file which used to store
* SXI Sports League table, Sports Team table, Traffic/Weather City table, 
* and featured favorite table.
*
* \param[in] loadStorage indicates that the caller wishes to load data from
*                        the persistent storage
* \return SXM_E_NOENT for failure or SXM_E_OK for successful 
*         initialization which is reading and loading Cfile. 
*
*******************************************************************************/

int sxm_sxi_global_start(BOOL loadStorage) {
    int rc;

    /* Is the the service stopped ? */
    if (status.service != SXM_SERVICE_OK) {

        if (loadStorage == TRUE) {
            /* get the extended metadata cycle file from flash media (get SXI Cfiles) */
            rc = sxm_sxi_cfile_start();
            if (rc == SXM_E_OK) {
                /* Reg from auto-save */
                sxm_iomanager_reg(&gsRegInfo);
                /* service is now started */
                status.service = SXM_SERVICE_OK;
            }
        }
        else {
            /* initialize the data structure valid mask which is used to determine if
            the data is received from the SXM module */
            sxm_sxi_global_init(TRUE);

            /* Report ok for now */
            rc = SXM_E_OK;
        }
    }
    else {
        rc = SXM_E_STATE;
    }

    return rc; 
}

/*******************************************************************************
*
* Function    : sxm_sxi_global_stop
*
* Description : This function stops the collection of SXM module global data 
*
*
* Parameters  : None 
*
*
* Returns     : rc -            SXM_E_OK for successful, else failure 
*
*******************************************************************************/

int sxm_sxi_global_stop(void) {

    int rc;

    /* Is the the service stopped ? */
    if (status.service == SXM_SERVICE_OK) {
        /* Starting the stop process */
        status.service = SXM_SERVICE_STOPPING;

        /* Un-reg from auto-save */
        sxm_iomanager_unreg(&gsRegInfo);
        /* initialize the data structure valid mask which is used to determine if
        the data is received from the SXM module */
        sxm_sxi_global_init(FALSE);
        /* close the sxi cfile and commit the data to NVM storage */
        sxi_cfile_stop();

        /* service is now stopped */
        status.service = SXM_SERVICE_STOPPED;
        rc = SXM_E_OK;
    }
    else {
        rc = SXM_E_STATE;
    }

    return rc;
}


/*******************************************************************************
*
* Function    : sxm_sxi_tune_init
*
* Description : This initializes the tune channel information 
*
*
* Parameters  : None 
*
*
* Returns     : rc -            SXM_E_OK for successful, else failure 
*
*
*******************************************************************************/

int sxm_sxi_tune_init(void) {

    int rc = SXM_E_OK; 

    /* Is the the service stopped ? */
     if(status.service == SXM_SERVICE_OK) {
        
        /* initialize the tuned channel */
         audtune.code = IC_CHAN_UNAVAIL;
         audtune.sid = 0;
         audtune.valid = 0;
         audtune.ce.valid = 0;
         audtune.p.m.valid = 0;
         
      } else
        rc = SXM_E_STATE;
         
     return rc;     

}
     
/*******************************************************************************/
/*                         EXTERNAL INTERFACE API FUNCTIONS                    */
/*******************************************************************************/

/*************************/
/* HELPER MACROS         */
/*************************/

/* Macro to perform safe assignment using *update* lock eliminating unsafe
usage of plain memory manipulation functions like memcpy */
#define ASSIGN_SAFE(_dst, _src) { LOCK(update); (_dst) = (_src); UNLOCK(update); }

/* macro to determine if normal report objects like SXMAudioRecord, SXMDisplay. 
SXMEvent,..,etc are valid. If valid then memcpy/extract the object and return */
#define DEXTRACT(_b, _f, _s) { \
    int rc = SXM_E_OK; \
    if (dvalid & BIT(_b)) { \
        _s tmp; memset(&tmp, 0, sizeof(tmp)); ASSIGN_SAFE(tmp, *(_f)); \
        DEBUG_PRINT_##_s (&tmp); \
        if (ret) {*ret = tmp; rc = SXM_E_OK; } else rc = SXM_E_FAULT; \
    } else rc = SXM_E_NOENT; \
    return rc; }

/* macro to determine if engineering objects like SXMEngAudioDecoder, SXMEngDataLayer,...,etc are 
valid. If valid then memcpy/extract the object  */
#define EEXTRACT(_b, _f)  { \
    if (!ret) return SXM_E_FAULT; if (!(evalid & BIT(_b))) return SXM_E_NOENT; \
    ASSIGN_SAFE(*ret, *(_f)); return SXM_E_OK; }

/* macro to determine if the replay report object is valid. If valid, then memcpy or extract 
the replay report object */
#define IEXTRACT(_b, _f, _s, _d, _rc) { \
    if (!(_d)) (_rc)=SXM_E_FAULT; else \
    if (!(replay.valid & BIT(_b))) (_rc)=SXM_E_NOENT; else {\
    ASSIGN_SAFE(*(_d), *(_f)); (_rc) = SXM_E_OK; }}

/* macro to determine if the record report object is valid. If valid, then memcpy or extract 
the record object */
#define REXTRACT(_b, _f, _s) { \
    if (!ret) return SXM_E_FAULT; if (!(record.valid & BIT(_b))) return SXM_E_NOENT; \
    ASSIGN_SAFE(*ret, *(_f)); return SXM_E_OK;} 

/*******************************************************************************
*
* Function    : sxm_sxi_build_sxm_channel_no_lock
*
* Description : This a helper function to build the SXMChannel structure
*
*
* Parameters  :  c -    SXMChannel to build (channel basic plus extended metadata)
*                cb -   SXMChannelBas (channel basic metadata)
*                ce -   SXMChannelExt (channel extended metadata)
*
* Returns     : None. 
*
*******************************************************************************/

int sxm_sxi_build_sxm_channel_no_lock(SXMChannel *c, const SXMChannelBas *cb, const SXMChannelExt *ce) {

    uint i;
    
    STATIC_ASSERT(sizeof(c->names) >= sizeof(cb->names), insufficient_size_of_names);
    STATIC_ASSERT(sizeof(c->namem) >= sizeof(cb->namem), insufficient_size_of_namem);
    STATIC_ASSERT(sizeof(c->namel) >= sizeof(cb->namel), insufficient_size_of_namel);

    STATIC_ASSERT(sizeof(c->cats) >= sizeof(cb->cats), insufficient_size_of_cats);
    STATIC_ASSERT(sizeof(c->catm) >= sizeof(cb->catm), insufficient_size_of_catm);
    STATIC_ASSERT(sizeof(c->catl) >= sizeof(cb->catl), insufficient_size_of_catl);

    STATIC_ASSERT(sizeof(c->descs) >= sizeof(ce->descs), insufficient_size_of_descs);
    STATIC_ASSERT(sizeof(c->descl) >= sizeof(ce->descl), insufficient_size_of_descl);

    STATIC_ASSERT(ARRAY_SIZE(c->ymal) >= ARRAY_SIZE(ce->ymal), insufficient_size_of_ymal);

    /******************************************/
    /* copy over the basic channel metadata   */
    /******************************************/
    /*channel number, category identifier,...,etc */
    c->id = cb->id;
    c->catid = cb->catid;
    c->refcat = cb->refcat;
    c->attr = cb->attr;
    c->rr = cb->rr;

    /* channel names */
    memcpy(c->names,cb->names,sizeof(cb->names));
    memcpy(c->namem,cb->namem,sizeof(cb->namem));
    memcpy(c->namel,cb->namel,sizeof(cb->namel));

    /* category names */
    memcpy(c->cats,cb->cats,sizeof(cb->cats));
    memcpy(c->catm,cb->catm,sizeof(cb->catm));
    memcpy(c->catl,cb->catl,sizeof(cb->catl));


   /*******************************************/
   /* copy over the extended channel metadata */
   /*******************************************/
   /* valid bit */
   c->valid = ce->valid;
   
   /* channel descriptions */
   memcpy(c->descs,ce->descs,sizeof(ce->descs));
   memcpy(c->descl,ce->descl,sizeof(ce->descl));

   /* related channel list */
   for (i = 0; i < ARRAY_SIZE(ce->ymal); i++)
        c->ymal[i] = ce->ymal[i];

   for (; i < ARRAY_SIZE(c->ymal); i++)
       c->ymal[i] = 0;

   /* channel list order, Play on select, channel content type,...,etc */
   c->clo = ce->clo;
   c->pos = ce->pos;
   c->cct = ce->cct;
   c->irnc = ce->irnc;
   c->src = ce->src;
    
    return SXM_E_OK;
    
}



/*******************************************************************************
*
* Function    : sxm_sxi_build_sxm_channel_lock
*
* Description : This a helper function to build the SXMChannel structure
*
*
* Parameters  :  c -    SXMChannel to build (channel basic plus extended metadata)
*                cb -   SXMChannelBas (channel basic metadata)
*                ce -   SXMChannelExt (channel extended metadata)
*
* Returns     : None. 
*
*******************************************************************************/

static int sxm_sxi_build_sxm_channel_lock(SXMChannel *c, SXMChannelBas *cb, SXMChannelExt *ce) {

    
    /* get the update mutex. This prevents conflicts when coping over the data
     and higher thread accessing the same data */
    LOCK(update);

    /* build the SXMChannel */
    sxm_sxi_build_sxm_channel_no_lock(c,cb,ce);

    /* unlock the update mutex and allow higher thread access to data */
    UNLOCK(update);
    
    return SXM_E_OK;
    
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_category
*
* Description : This function extract the category names
*
*
* Parameters  : id -                    category identifier 
*               SXMCategory -           Category name reporting structure.
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_category(int id, SXMCategory *ret) {

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    /* Is the category ID out of range ? */
    if ((id != SXI_CATID_ALL_NUM) && !IS_IN_RANGE(id, 0, SXI_CATID_MAX_NUM))
        return SXM_E_INVAL;

    /* Was the category name received ? */
    if (BITP(cat_valid, id)) {
        /* YES - category name available */
        ASSIGN_SAFE(*ret, ((id == SXI_CATID_ALL_NUM) ? category_allchan : category[id]));
        return SXM_E_OK;
    }
    
    return SXM_E_NOENT;
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_category_map
*
* Description : This function extract the category map (bit map field) which indicates
*               which category identifiers are available 
*
*
* Parameters  : ret -                   category map to indicate which category
*                                       identifier are valid.
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_category_map(uint ret[SXM_CATEGORY_MAP_SIZE]) {

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    memcpy(ret, cat_valid, sizeof(cat_valid));
    return SXM_E_OK;
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_channel
*
* Description : This function extracts the channel information (like channel name,
*               channel number, category identifier...). 
*
*
* Parameters  : sid -                    Service identifier.
*               ret -                    Channel information reporting structure. 
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_channel(int sid, SXMChannel *ret) {

    int rc;

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;

    /* check for NULL pointer */
    else if(ret == NULL)
        rc = SXM_E_FAULT;
    
    /* Is the SID valid ? */
    /* Is the channel information available ? */
    else if  (sid < 0 || sid > SXI_SP_MAX_SID)
        /* channel information not available */
        rc = SXM_E_INVAL;

    /* Is the channel information available ? */
    else if  (root && (channel[sid].valid & BIT(0))) {
        /* YES - channel information is valid and available */
        sxm_sxi_build_sxm_channel_lock(ret, &channel[sid].cb, &ce_metadata[sid].ce);

        rc = SXM_E_OK;
    }
    
    else
        rc =  SXM_E_NOENT;

    return rc; 
    
}


/*******************************************************************************
*
* Function    : sxm_sxi_extract_channel_id
*
* Description : This function extracts the channel identifier (channel number, 
*               sid, category id, channel attributes
*
*
* Parameters  : sid -                    Service identifier.
*               ret -                    Channel ID (channel number, SID, Category number..)
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_channel_id(int sid, SXMChannelId *ret) {

    int rc; 

    /* for robustness, lets default the sid value */
    if(ret != NULL)
        ret->sid = 0;

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;

    /* check for NULL pointer */
    else if(ret == NULL)
        rc = SXM_E_FAULT;
    
    /* Is the SID valid ? */
    /* Is the channel information available ? */
    else if  (sid < 0 || sid > SXI_SP_MAX_SID)
        /* channel information not available */
        rc = SXM_E_NOENT;

    /* Is the channel information available ? */
    else if  (root && (channel[sid].valid & BIT(0))) {
        /* YES - channel information is valid and available */
        /* get the update mutex. This prevents conflicts when coping over the data
        and higher thread accessing the same data */
        LOCK(update);

        /* get channel number, category ID, attributes */
        ret->sid = (ushort)sid;
        ret->id = channel[sid].cb.id;
        ret->catid = channel[sid].cb.catid;
        ret->attr = channel[sid].cb.attr;

        /* unlock the update mutex and allow higher thread access to data */
        UNLOCK(update);

        rc = SXM_E_OK;
    }
    
    else
        rc =  SXM_E_NOENT;

    return rc; 
    
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_channel_id_name
*
* Description : This function extracts the channel identifier (channel number, 
*               sid, category id, channel attributes
*
*
* Parameters  : sid -                    Service identifier.
*               ret -                    Channel ID (channel number, SID,...,Channel Name)

*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_channel_id_name(int sid, SXMChannelIdName *ret) {

    int rc; 

    /* for robustness, lets default the sid value */
    if(ret != NULL)
        ret->sid = 0;

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;

    /* check for NULL pointer */
    else if(ret == NULL)
        rc = SXM_E_FAULT;
    
    /* Is the SID valid ? */
    /* Is the channel information available ? */
    else if  (sid < 0 || sid > SXI_SP_MAX_SID)
        /* channel information not available */
        rc = SXM_E_NOENT;

    /* Is the channel information available ? */
    else if  (root && (channel[sid].valid & BIT(0))) {
        /* YES - channel information is valid and available */
        /* get the update mutex. This prevents conflicts when coping over the data
        and higher thread accessing the same data */
        LOCK(update);

        /* get channel number, category ID, attributes */
        ret->sid = (ushort)sid;
        ret->id = channel[sid].cb.id;
        ret->catid = channel[sid].cb.catid;
        ret->attr = channel[sid].cb.attr;
        memcpy(ret->namel,channel[sid].cb.namel,SXI_CHAN_NAME_LONG_MAX);

        /* unlock the update mutex and allow higher thread access to data */
        UNLOCK(update);

        rc = SXM_E_OK;
    }
    
    else
        rc =  SXM_E_NOENT;

    return rc; 
    
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_channel_map
*
* Description : This function extract the channel map (bit map field) which indicates
*               which channels are available 
*
* Parameters  :  ret -                  channel bit mask
*               catid -                 category to use to filter channels that belong to 
*                                       a given category.
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_channel_map(uint ret[12], byte catid) {

    int sid;
    int rc = SXM_E_NOENT;

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    /* clear the channel map bit fields */
    memset(ret, 0, 4*12);

    /* create the channel map */
    for  (sid = 0; sid <= SXI_SP_MAX_SID; sid++) {
        
        /* Is this SID available/valid ? */
        if (channel[sid].valid & BIT(0))
            
            /* YES SID is available, then 
            Question 1: Is higher layer requesting to filter on a category ? 
            Question 2: If filtering on category, does the channel below to the category ? */
            if  (catid == SXI_SP_ALL_CHANNEL_CATEGORY || channel[sid].cb.catid == catid)
            {
                /* YES - channel is available or valid */
                BITS(ret, sid);
                rc = SXM_E_OK;
            }
        }
    
    return rc;            
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_channel_content_type
*
* Description : This function extract the channel content type
*
* Parameters  :  sid -                    Service identifier.
*                cct -                    channel content type 
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_channel_content_type(int sid, byte *cct) {

    /* check for NULL pointer */
    if (cct == NULL) {
        return SXM_E_FAULT;
    }

#if SXM_USE_WBMD
    {
        int rc;
        SXMStatus wbmd_status;
        /* for WBMD GEN7.5 */
        if (sxm_wbmd_status(&wbmd_status) == SXM_E_OK && wbmd_status.service == SXM_SERVICE_OK) {
            SXM_WBMD_CHANNEL_ENTRY ch;
            if ((rc = sxm_wbmd_ch_entry_extract_sid((UINT16)sid, &ch)) == SXM_E_OK) {
                if (ISBITSET(ch.valid, SXM_CH_CONTENT_TYPE_VALID)) {
                    *cct = ch.chnConType;
                } else {
                    rc = SXM_E_NOENT;
                }
            }
            return rc;
        }
    }
#endif

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }

    /* Is the SID valid ? */
    if  (sid < 0 || sid > SXI_SP_MAX_SID) {
        /* channel information not available */
        return SXM_E_NOENT;
    }

    /* get the channel content type  */
    if (root == NULL || !ISBITSET(channel[sid].valid, 0) ||
        !ISBITSET(ce_metadata[sid].ce.valid, CH_CONTENT_TYPE_VALID_BIT)) {
        return SXM_E_NOENT;
    }

    /* get the channel content type */
    *cct = ce_metadata[sid].ce.cct;
    return SXM_E_OK;
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_channel_attributes
*
* Description : This function extract the channel attributes
*
* Parameters  :  sid -                    Service identifer.
*                attr -                   Channel attributes 
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int  sxm_sxi_extract_channel_attributes(int sid, byte *attr) {

    int rc; 

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;

    /* check for NULL pointer */
    else if(attr == NULL)
        rc = SXM_E_FAULT;
    
    /* Is the SID valid ? */
    /* Is the channel information available ? */
    else if  (sid < 0 || sid > SXI_SP_MAX_SID)
        /* channel information not available */
        rc = SXM_E_NOENT;

    /* Is the channel information available ? */
    else if  (root && (channel[sid].valid & BIT(0))) {
        /* YES - channel information is valid and available */
        /* get the update mutex. This prevents conflicts when coping over the data
        and higher thread accessing the same data */
        LOCK(update);        
        *attr = channel[sid].cb.attr;
        /* unlock the update mutex and allow higher thread access to data */
        UNLOCK(update);

        rc = SXM_E_OK;
    }
    
    else
        rc =  SXM_E_NOENT;

    return rc; 
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_channel_category
*
* Description : This function extract the channel category
*
* Parameters  :  sid -                    Service identifier.
*                catId -                  Channel category id 
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int  sxm_sxi_extract_channel_category(int sid, byte *catId) {

    int rc; 

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;

    /* check for NULL pointer */
    else if(catId == NULL)
        rc = SXM_E_FAULT;
    
    /* Is the SID valid ? */
    /* Is the channel information available ? */
    else if  (sid < 0 || sid > SXI_SP_MAX_SID)
        /* channel information not available */
        rc = SXM_E_NOENT;

    /* Is the channel information available ? */
    else if  (root && (channel[sid].valid & BIT(0))) {
        /* YES - channel information is valid and available */
        /* get the update mutex. This prevents conflicts when coping over the data
        and higher thread accessing the same data */
        LOCK(update);        
        *catId = channel[sid].cb.catid;
        /* unlock the update mutex and allow higher thread access to data */
        UNLOCK(update);

        rc = SXM_E_OK;
    }
    
    else
        rc =  SXM_E_NOENT;

    return rc; 
}


/*******************************************************************************
*
* Function    : sxm_sxi_extract_display
*
* Description : This function extract the display advisory information (Is it NO SIGNAL, 
*               CHECK ANTENNA,...,etc
*
*
* Parameters  : ret -                   Display advisory information which also includes
*                                       channel information 
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_display(SXMDisplay *ret) {

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;
    #define DEBUG_PRINT_SXMDisplay(_v)
    DEXTRACT(1, &display, SXMDisplay);
    
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_dmis
*
* Description : This function extracts the DMI for a given DSI (data service 
*               identifier)
*
*
* Parameters  : dsi -                   data service identifier
*               ret -                   reports a list of DMI for a given DSI. It also
*                                       reports whether data service is subscribed or not
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_dmis(int dsi, SXMDMIList *ret) {

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    /* Is it valid DSI ? */
    /* Is the DSI available ? */
    if  (dsi < 0 || dsi >= SXI_SP_MAX_DSI_CNT || dmis[dsi] == NULL)
        /* FAILURE - invalid DSI or DSI not available */
        return SXM_E_NOENT;

    /* extract the DMI for the given DSI */
    ASSIGN_SAFE(*ret, *dmis[dsi]);
    return SXM_E_OK;
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_event
*
* Description : This function extracts SXI event which was reported by the SXM Module
*               (SDAR) to indicate an action is requested from the host like a RESET
*               the module due to unrecoverable error 
*
*
* Parameters  : ret -                   SXMEvent that includes a code that may require
*                                       the host to reset the SDAR.
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_event(SXMEvent *ret) {

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;
    #define DEBUG_PRINT_SXMEvent(_v)
    DEXTRACT(2, &event, SXMEvent);
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_gps
*
* Description : This function extracts the GPS coordinates. 
*
*
* Parameters  : ret -                   SXMGPS which is the GPS coordinates. 
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_gps(SXMGPS *ret) {

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    #define DEBUG_PRINT_SXMGPS(_v)
    DEXTRACT(4, &gps, SXMGPS);
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_link
*
* Description : This function extract SXM link status quality parameters (how many
*               SXM data link packet was dropped,...). 
*
*
* Parameters  : ret -                   SXMLink includes SXM link quality parameters.
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_link(SXMLink *ret) {
    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    #define DEBUG_PRINT_SXMLink(_v) \
        DEBUG_API("ctimeout=%u,data_drop=%u,data_sent=%u,audio_drop=%u,audio_sent=%u", \
              (_v)->ctimeout, (_v)->data_drop, (_v)->data_sent, (_v)->audio_drop, (_v)->audio_sent)
    DEXTRACT(5, &sxm_link, SXMLink);
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_radio
*
* Description : This function extracts the SXM module (SDAR) software and hardware
*               versions. Also replay buffer size and SXM module capability. 
*
*
* Parameters  : ret -                   SXMRadio includes software and hardware version
*                                       numbers. 
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_radio(SXMRadio *ret) {

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    #define DEBUG_PRINT_SXMRadio(_v)
    DEXTRACT(7, &radio, SXMRadio);
    
}


/*******************************************************************************
*
* Function    : sxm_sxi_power_mode
*
* Description : This function extracts the SXM module (SDAR) software and hardware
*               versions. Also replay buffer size and SXM module capability. 
*
*
* Parameters  : ret -                   SXMPwrMode includes power down status code 
*                                       from SXM module. 
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_power_mode(SXMPwrMode *ret) {

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    #define DEBUG_PRINT_SXMPwrMode(_v)
    DEXTRACT(12, &pwrmode, SXMPwrMode);
    
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_la_pad
*
* Description : This function extract look ahead PAD data (artist name, song title,...)
*               which is used for alerts like song alert.
*
*
* Parameters  : sid -                  service identifier 
*               ret -                  SXMPad includes PAD data (artist name...).
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_la_pad(int sid, SXMLAPad *ret) {

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    /* Is the the sid valid ? */
    if  (sid < 0 || sid > SXI_SP_MAX_SID)
        /* FAILURE - invalid SID */
        return SXM_E_NOENT;

    /* Is look ahead PAD information available ? */
    if  (channel[sid].valid & BIT(2)) {
        /* YES - PAD information available */
        ASSIGN_SAFE(*ret, channel[sid].l);
        return SXM_E_OK;
    }
    else 
        return SXM_E_NOENT;
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_pad
*
* Description : This function extract current PAD data (artist name, song title,....)
*               which is to display the current playing artist name....
*
*
* Parameters  : sid -                  service identifier 
*               ret -                  SXMPad includes PAD data (artist name...).
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_pad(int sid, SXMPad *ret) {

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    /* Is the the sid valid ? */
    if  (sid < 0 || sid > SXI_SP_MAX_SID)
        /* FAILURE - invalid SID */
        return SXM_E_NOENT;

    /* Is PAD information available ? */
    if  (channel[sid].valid & BIT(1)) {
        /* YES - PAD information available */
        ASSIGN_SAFE(*ret, channel[sid].p);
        return SXM_E_OK;
    }
    else
        return SXM_E_NOENT;
}


/*******************************************************************************
*
* Function    : sxm_sxi_extract_pad_chn_scan
*
* Description : This function extract current PAD data (artist name, song title,....)
*               for currently playing channel scan track which is to display 
*               the current playing artist name...
*
*
* Parameters  : pPad -                  SXMPad includes PAD data (artist name...).
*               pCh -                   SXMChannelBas basic channel info.
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_pad_chn_scan(SXMPad *pPad, SXMChannelBas *pCb) {

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    /* Is PAD information available ? */
    if  (chscanpad.valid) {
        /* do the copy */
        LOCK(update);
        *pPad = chscanpad.p;
        *pCb = chscanpad.cb;
        UNLOCK(update);
        return SXM_E_OK;
    }
    else
        return SXM_E_NOENT;
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_package
*
* Description : This function extracts the factory activation package. 
*
*
* Parameters  : ret -                   SXMPackage contains the factory activaton 
*                                       package information. 
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_package(SXMPackage *ret) {

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;
    #define DEBUG_PRINT_SXMPackage(_v)
    DEXTRACT(6, &package, SXMPackage);
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_signal
*
* Description : This function extracts signal quality information. Is the signal 
*               very weak, weak, marginal, or good ? Is the Antenna connected or 
*               disconnected ? 
*
*
* Parameters  : ret -                   SXMSignal includes signal quality information.
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_signal(SXMSignal *ret) {

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;
    #define DEBUG_PRINT_SXMSignal(_v)
    DEXTRACT(9, &sxm_signal, SXMSignal);
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_subscription
*
* Description :  This function extracts subscription information. Is the SXM Module
*               (SDAR) Subscribed or Not Subscribed ? What is the SXM Module Radio 
*                Identification ? 
*
*
* Parameters  : ret -                   SXMSubscription includes the subscription status 
*                                       of the SXM Module. 
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_subscription(SXMSubscription *ret) {

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    #define DEBUG_PRINT_SXMSubscription(_v)
    DEXTRACT(10, &subs, SXMSubscription);
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_sub_notification
*
* Description :  This function extracts subscription information. Is the SXM Module
*               (SDAR) Subscribed or Not Subscribed ? What is the SXM Module Radio 
*                Identification ? 
*
*
* Parameters  : ret -                   SXMSubscription includes the subscription status 
*                                       of the SXM Module. 
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_sub_notification(SXMSubscriptionNotification *ret, const SXMSubscription *p, SXMTime asxmtime, UINT8 *sn_state)
{
#if SXM_USE_SUBNOTIFICATION

    UINT8 subNotificationState;

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    /* Check for null pointers */
    if ((ret == NULL) || (p == NULL) || (sn_state == NULL))
        return SXM_E_FAULT;

    /* Check for invalid sn_state values sent */
    if (!((*sn_state == SN_OFF) || (*sn_state == SN_END_OF_NOTIFICATON_PERIOD) || 
        (*sn_state == SN_PRE_ALERT1) || (*sn_state == SN_PERIOD_A_NOACK) ||
        (*sn_state == SN_PERIOD_A_ACK) || (*sn_state == SN_PERIOD_B_NOACK) ||
        (*sn_state == SN_PERIOD_B_ACK) || (*sn_state == 0xff) ||
        (*sn_state == (SN_PERIOD_A_ACK | ACK_BIT)) || 
        (*sn_state == (SN_PERIOD_B_ACK | ACK_BIT)) ||
        (*sn_state == (SN_PERIOD_A_NOACK | USERMSGTOBEDISPLAYED)) ||
        (*sn_state == (SN_PERIOD_B_NOACK | USERMSGTOBEDISPLAYED))))
        return SXM_E_INVAL;


    /* Call API. It is up to the IVI to keep track of previous sn_state value. Initial value of 0xff is allowable. */
    subNotificationState = sxm_sub_notification_calc(p, asxmtime,sn_state,ret);


    /* Check for sn_state values returned return status accordingly */
    /* state returned is valid, however SN period has ended or is off */
    if ((subNotificationState == SN_OFF) || (subNotificationState == SN_END_OF_NOTIFICATON_PERIOD)) {
        return SXM_E_NO_SUBNOTIFICATION;
    }
    /* state returned is valid */
    else if ((subNotificationState == SN_PRE_ALERT1) || (subNotificationState == SN_PERIOD_A_NOACK) ||
        (subNotificationState == SN_PERIOD_A_ACK) || (subNotificationState == SN_PERIOD_B_NOACK) ||
        (subNotificationState == SN_PERIOD_B_ACK) ||
        (subNotificationState == (SN_PERIOD_A_ACK | ACK_BIT)) || 
        (subNotificationState == (SN_PERIOD_B_ACK | ACK_BIT)) ||
        (subNotificationState == (SN_PERIOD_B_NOACK | USERMSGTOBEDISPLAYED)) ||
        (subNotificationState == (SN_PERIOD_A_NOACK | USERMSGTOBEDISPLAYED)))
        return SXM_E_OK;	
    else
        /* state returned is invalid */
        return SXM_E_INVAL;
#else
    UNUSED_VAR(ret);
    UNUSED_VAR(p);
    UNUSED_VAR(asxmtime);
    UNUSED_VAR(sn_state);
    return SXM_E_UNSUPPORTED;
#endif
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_time
*
* Description : This function extracts the time (minute, hour, day, year, century). 
*
*
* Parameters  : ret -                   SXMTime includes the time of day. 
*
*
* Returns     : SXM_E_OK for success
*               SXM_E_FAULT null argument provided
*               SXM_E_STATE the SXi is no running, but data has been provided as-is
*               SXM_E_NOENT the SXi is running, but data has not been updated yet,
*                           however the data has been provided as-is
*
*******************************************************************************/

int sxm_sxi_extract_time(SXMTime *ret) {
    int rc = SXM_E_FAULT;
    if (ret) {
        /* Do protected data copy as-is */
        ASSIGN_SAFE(*ret, sxmtime);
        if (!(dvalid & BIT(11)))
            rc = SXM_E_NOENT;
        else if (status.service != SXM_SERVICE_OK)
            rc = SXM_E_STATE;
        else 
            rc = SXM_E_OK;
    }
    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_ip_device_auth
*
* Description : This function extracts the IP Device Auth data 
*
*
* Parameters  : ret -                   SXMIPDevAuth includes corresponding data. 
*
*
* Returns     : SXM_E_OK for success
*               SXM_E_FAULT null argument provided
*               SXM_E_STATE the SXi is no running, but data has been provided as-is
*               SXM_E_NOENT the SXi is running, but data has not been updated yet,
*                           however the data has been provided as-is
*
*******************************************************************************/

int sxm_sxi_extract_ip_device_auth(SXMIPDeviceAuth *ret) {
    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    #define DEBUG_PRINT_SXMIPDeviceAuth(_v)
    DEXTRACT(15, &ipauth, SXMIPDeviceAuth);
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_auth_state
*
* Description : This function extracts the Auth State data 
*
*
* Parameters  : ret -                   SXMIPDevAuth includes corresponding data. 
*
*
* Returns     : SXM_E_OK for success
*               SXM_E_FAULT null argument provided
*               SXM_E_STATE the SXi is no running, but data has been provided as-is
*               SXM_E_NOENT the SXi is running, but data has not been updated yet,
*                           however the data has been provided as-is
*
*******************************************************************************/

int sxm_sxi_extract_auth_state(SXMAuthState *ret) {
    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    #define DEBUG_PRINT_SXMAuthState(_v)
    DEXTRACT(16, &authstate, SXMAuthState);
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_ir_replay_channel
*
* Description : INSTANT REPLAY TRACK CURRENTLY PLAYING
*
                This function extracts the instant replay channel information (channel number,
*               (channel name, category identifier, category name,...). This information was 
*               obtained from SXI IR Playback Metadata Indication. 
*
*
* Parameters  : id -                    track/song playback ID
*               ret -                   SXMChannel replay channel information. 
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_ir_replay_channel(SXMTrackIdStatus *id, SXMChannel *ret) {

    int rc;

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;

    /* check for null pointer */
    else if((id == NULL) || (ret == NULL)) 
        rc = SXM_E_FAULT;

    /* Is the replay channel information available ? */
    else if  (replay.valid & BIT(0)) {

        /* get the update mutex. This prevents conflicts when coping over the data
         and higher thread accessing the same data */
        LOCK(update);

        /* YES - replay track information is valid and available */
        /* playback ID */
        *id =  replay.is;
        
        /* YES - replay channel information is valid and available */
        sxm_sxi_build_sxm_channel_no_lock(ret, &replay.cb, &replay.ce);

        /* unlock the update mutex and allow higher thread access to data */
        UNLOCK(update);

        rc = SXM_E_OK;
    }
    
    else
        rc = SXM_E_NOENT;
 
    return rc;
       
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_ir_replay_pad
*
* Description : INSTANT REPLAY TRACK CURRENTLY PLAYING
*
*               This function extracts the instant replay pad information (artist name, 
*               song title,...,etc) for current playing IR track. This information was 
*               obtained from SXI IR Playback Metadata Indication. 
*
*
* Parameters  : id -                    currently playing track/song playback ID
*               ret -                   SXMPad includes the replay pad information. 
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_ir_replay_pad(SXMTrackIdStatus *id, SXMPad *ret) {

    int rc;

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;
    else {
        /* playback ID */
        IEXTRACT(0, &replay.is, SXMTrackIdStatus, id, rc);

        if (rc == SXM_E_OK) {
            /* replay pad information */
            IEXTRACT(0, &replay.p, SXMPad, ret, rc);
        }
    }

    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_ir_cur_play_info
*
* Description : INSTANT REPLAY TRACK CURRENTLY PLAYING
*
                This function extracts the instant replay channel information (channel number,
*               (channel name, category identifier, category name,...). This information was
*               obtained from SXI IR Playback Metadata Indication.
*
*
* Parameters  : id -                    track/song playback ID
*               ret -                   SXMChannel replay channel information.
*               pad -                   SXMPad includes the replay pad information.
*
*
* Returns     : status -                SXM_E_OK for success, else requested data
*                                       not available.
*
*******************************************************************************/

int sxm_sxi_extract_ir_cur_play_info(SXMTrackIdStatus *id, SXMChannel *ch, SXMPad *padr) {

    int rc;
    
    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;

    /* check for NULL input pointers */
    else if((id == NULL) && (ch == NULL) && (padr == NULL))
        rc = SXM_E_FAULT;

    /* Is the replay channel information available ? */
    else if (replay.valid & BIT(0)) {

        /* get the update mutex. This prevents conflicts when coping over the data
         and higher thread accessing the same data */
        LOCK(update);

        /* YES - replay track information is valid and available */
        /* playback ID */
        if (id != NULL) {
            *id = replay.is;
        }
        
        /* YES - replay channel information is valid and available */
        if (ch != NULL) {
            int sid;

            sxm_sxi_build_sxm_channel_no_lock(ch, &replay.cb, &replay.ce);

            /* Is the channel information available ? */
            sid = sxm_sxi_chno_to_sid(ch->id);
            if (root && (channel[sid].valid & BIT(0))) {
                /* YES - channel information is valid and available.
                 * Extract channel attributes, since they are not presented in IRPlaybackMetadata indication */
                ch->attr = channel[sid].cb.attr;
            }
        }

        /* get the pad data */
        if (padr != NULL) {
            *padr = replay.p;
        }

        /* unlock the update mutex and allow higher thread access to data */
        UNLOCK(update);

        rc = SXM_E_OK;

    }
    else
        rc = SXM_E_NOENT;

    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_ir_cur_playback_id
*
* Description : INSTANT REPLAY TRACK CURRENTLY PLAYING
*
                This function extracts the instant replay playback id for currently playing track.
*
*
* Parameters  : id -                    song playback ID
*
*
* Returns     : status -                SXM_E_OK for success, else requested data
*                                       not available.
*
*******************************************************************************/

int sxm_sxi_extract_ir_cur_playback_id(ushort *id) {

    int rc;
    
    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;

    /* check for NULL input pointers */
    else if(id == NULL)
        rc = SXM_E_FAULT;

    /* Is the replay channel information available ? */
    else if  (replay.valid & BIT(0)) {

        /* get the update mutex. This prevents conflicts when coping over the data
         and higher thread accessing the same data */
        LOCK(update);

        /* YES - replay track information is valid and available */
        /* playback ID */
        *id = replay.is.id;
 
        /* unlock the update mutex and allow higher thread access to data */
        UNLOCK(update);

        rc = SXM_E_OK;

    }
    else
        rc = SXM_E_NOENT;

    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_ir_replay
*
* Description : INSTANT REPLAY TRACK CURRENTLY PLAYING
*
*               This function extracts the instant replay status information (stream inactive or 
*               (stream pause, playback ID, track duration, time elapsed from start of 
*               track,...,etc) for current playing IR track. This information was 
*               obtained from SXI IR Playback Information Indication. 
*
*
* Parameters  : ret -                   SXMReplay - replay status information. 
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_ir_replay(SXMReplay *ret) {
    int rc;
    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        rc =SXM_E_STATE;
    else {
        /* replay timing status information */
        IEXTRACT(1, &replay.r, SXMReplay, ret, rc);
    }
    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_ir_buffer_channel
*
* Description : INSTANT REPLAY TRACKS STORED IN IR BUFFER
*
*               This function extracts the instant replay channel information (channel number,
*               channel name, category identifier, category name,...,etc) for tracks stored 
*               in the Instant replay buffer. This information was obtained from 
*               SXI IR Record Metadata Indication. 
*
*
* Parameters  : id -                    IR buffer track/song playback ID.
*               ret -                   SXMChannel includes instant replay channel information
*                                       for track stored in the IR BUFFER. 
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_ir_buffer_channel(SXMTrackIdStatus *id, SXMChannel *ret) {

    int rc;
    
    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;

    else if((id == NULL) || (ret == NULL))
        rc = SXM_E_FAULT;

    /* Is the replay channel information available ? */
    else if  (replay.valid & BIT(2)) {

        /* get the update mutex. This prevents conflicts when coping over the data
         and higher thread accessing the same data */
        LOCK(update);

        /* YES - replay track information is valid and available */
        /* playback ID */
        *id = replay.ris;
        
        /* YES - replay channel information is valid and available */
        sxm_sxi_build_sxm_channel_no_lock(ret, &replay.rcb, &replay.rce);

        /* unlock the update mutex and allow higher thread access to data */
        UNLOCK(update);

        rc = SXM_E_OK;

    }
    else
        rc = SXM_E_NOENT;

    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_ir_buffer_pad
*
* Description : INSTANT REPLAY TRACKS STORED IN IR BUFFER
*
*               This function extracts the instant replay pad information (artist name, 
*               song title,...,etc) for tracks stored in the IR buffer. This information was 
*               obtained from SXI IR Record Metadata Indication. 
*
*   Parameters  : id -                  IR buffer track/song playback ID.
*                 rd -                  Duration of track/song in IR buffer.
*                 ret -                 SXMPad includes the replay pad information
*                                       for track stored in the IR buffer. 
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_ir_buffer_pad(SXMTrackIdStatus *id, SXMTrackDur *rd, SXMPad *ret) {

    int rc;

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;
    else {
        /* playback ID */
        IEXTRACT(2, &replay.ris, SXMTrackIdStatus, id, rc);

        if (rc == SXM_E_OK) {

            /* replay pad information */
            IEXTRACT(2, &replay.rp, SXMPad, ret, rc);

            if(rc == SXM_E_OK) {
                /* track/song duration */
                IEXTRACT(2, &replay.rd, SXMTrackDur, rd, rc);
            }
        }
    }
    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_ir_buffer_track_info
*
* Description : INSTANT REPLAY TRACKS STORED IN IR BUFFER
*
*               This function extracts the instant replay track information (channel, artist name,
*               song title,...,etc) for tracks stored in the IR buffer. This information was
*               obtained from SXI IR Record Metadata Indication.
*
*   Parameters  : id -                  IR buffer track/song playback ID.
*                 rc -                  channel information
*                 rd -                  Duration of track/song in IR buffer.
*                 ret -                 SXMPad includes the replay pad information
*                                       for track stored in the IR buffer.
*
*
* Returns     : status -                SXM_E_OK for success, else requested data
*                                       not available.
*
*******************************************************************************/

int sxm_sxi_extract_ir_buffer_track_info(SXMTrackIdStatus *id, SXMChannel *rcc, SXMTrackDur *rd, SXMPad *ret) {

    int rc;

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;

    /* check for NULL pointers */
    else if((id == NULL) || (rcc == NULL) || (rd == NULL) || (ret == NULL))
        rc = SXM_E_FAULT;

    /* Is the replay channel information available ? */
    else if  (replay.valid & BIT(2)) {

        /* get the update mutex. This prevents conflicts when coping over the data
         and higher thread accessing the same data */
        LOCK(update);

        /* YES - replay track information is valid and available */
        /* playback ID */
        *id = replay.ris;
        
        /* YES - replay channel information is valid and available */
        sxm_sxi_build_sxm_channel_no_lock(rcc, &replay.rcb, &replay.rce);

        /* YES - replay channel duration is valid and available */
       /* track/song duration */
        *rd = replay.rd;

        /* YES - replay pad information is valid and available */
        *ret = replay.rp;

        /* unlock the update mutex and allow higher thread access to data */
        UNLOCK(update);

        rc = SXM_E_OK;
    }
    else
        rc = SXM_E_NOENT;
 
    return rc;
       
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_ir_buffer_info
*
* Description : INSTANT REPLAY TRACKS STORED IN IR BUFFER
*
*               This function extracts the instant replay buffer information (newest playback 
*               identifer in the buffer, oldest playback identifier in the buffer,...,etc) for 
*               tracks in stored in IR buffer. This information was obtained from 
*               SXI IR Record Information Indication. 
*
*
* Parameters  : ret -                   SXMReplayInfo includes instant replay buffer information
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_ir_buffer_info(SXMReplayInfo *ret) {
    int rc;
    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;
    else {
        /* instant replay buffer information */
        IEXTRACT(3, &replay.ri, SXMReplayInfo, ret, rc);
    }
    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_tune_code
*
* Description : This function returns the tuned indication code 
*
*
* Parameters  :  ret -                  SID.
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_tune_code(ushort *ret) {

    int rc = SXM_E_OK;

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;
    /* Is the return pointer initialized */
    else if  (ret == NULL)
        /* pad information not available */
        rc = SXM_E_FAULT;
    /* Is tune indication code (from SXI channel selection indication
    message) available? */
    else 
        /* YES - SXI channel selection indication code available */
        *ret = audtune.code;

    return rc; 
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_tune_sid
*
* Description : This function returns the tuned sid of the current channel 
*
*
* Parameters  :  ret -                  SID.
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_tune_sid(ushort *ret) {

    int rc = SXM_E_OK;

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;
    /* Is the return pointer initialized */
    else if  (ret == NULL)
        /* pad information not available */
        rc = SXM_E_FAULT;
    /* Is tuned channel sid available  ? */
    else 
        /* YES - SID available */
        *ret = audtune.sid;

    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_tune_channel
*
* Description : This function extacts all information (like channel name,
*               channel number, category identifer...) for tuned channel. 
*
*
* Parameters  : ret -                    Channel information reporting structure. 
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_tune_channel(SXMChannel *ret) {

    int rc = SXM_E_OK;

        /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;
    
    /* Is the return pointer initialized */
    else if  (ret == NULL)
        /* cannot return channel information due to NULL pointer */
        rc = SXM_E_FAULT;
    
    /* Is the channel information available ? */
    else if  ((audtune.valid & BIT(0)) && ((audtune.code == IC_NOMINAL) || 
                                           (audtune.code == IC_TUNEMIX_NOMINAL) ||
                                           (audtune.code == IC_SCAN_NOMINAL) ||
                                           (audtune.code == IC_BULLETIN_NOMINAL) ||
                                           (audtune.code == IC_FLASH_EVENT_NOMINAL))) {
        /* YES - channel information is valid and available */
        sxm_sxi_build_sxm_channel_lock(ret, &audtune.cb, &audtune.ce);

        rc = SXM_E_OK;
    }
    
    else
        rc = SXM_E_NOENT;

    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_tune_channel_num
*
* Description : This function returns the tuned channel number of the current channel 
*
*
* Parameters  :  ret -                  Channel Number.
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_tune_channel_num(ushort *ret) {

    int rc = SXM_E_OK;

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;
    /* Is the return pointer initialized */
    else if  (ret == NULL)
        /* pad information not available */
        rc = SXM_E_FAULT;
    /* Is tuned channel sid available  ? */
    else 
        /* YES - Channel available */
        *ret = audtune.cb.id;

    return rc;
}


/*******************************************************************************
*
* Function    : sxm_sxi_extract_tune_pad
*
* Description : This function extract current PAD data (artist name, song title,....)
*               for the tuned audio channel
*
*
* Parameters  :  ret -                  SXMPad includes PAD data (artist name...).
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_tune_pad(SXMPad *ret) {

    int rc;

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;
    /* Is the return pointer initialized */
    else if  (ret == NULL)
        /* pad information not available */
        rc = SXM_E_FAULT;
    /* Is PAD information available ? */
    else if  (audtune.valid & BIT(0)) {
        /* YES - PAD information available */
        ASSIGN_SAFE(*ret, audtune.p);
        rc = SXM_E_OK;
    }
    else
        rc = SXM_E_NOENT;

    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_tune_secondary_id
*
* Description : This function extract secondary ID (Used in Tune Mix, Bulletin, and
*               Flash event)
*
*
* Parameters  :  ret -                  secondary ID.
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_tune_secondary_id(ushort *ret) {

    int rc = SXM_E_OK;

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;
    /* Is the return pointer initialized */
    else if  (ret == NULL)
        /* pad information not available */
        rc = SXM_E_FAULT;
    /* Is PAD information available ? */
    else if  (audtune.valid & BIT(0))
        /* YES - PAD information available */
        *ret = audtune.secid;
    else
        rc = SXM_E_NOENT;

    return rc; 
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_browse_code
*
* Description : This function returns the browse indication code 
*
*
* Parameters  :  ret -                  SID.
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_browse_code(ushort *ret) {

    int rc = SXM_E_OK;

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;
    /* Is the return pointer initialized */
    else if  (ret == NULL)
        /* pad information not available */
        rc = SXM_E_FAULT;
    /* Is tune indication code (from SXI channel browse indication
    message) available? */
    else 
        /* YES - SXI channel browse indication code available */
        *ret = audbrowse.code;

    return rc; 
    
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_browse_sid
*
* Description : This function returns the browse sid of the channel 
*
*
* Parameters  :  ret -                  SID.
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_browse_sid(ushort *ret) {

    int rc = SXM_E_OK;
    
    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;
    /* Is the return pointer initialized */
    else if  (ret == NULL)
        /* pad information not available */
        rc = SXM_E_FAULT;
    /* Is browse channel sid available  ? */
    else 
        *ret = audbrowse.sid;

    return rc; 
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_browse_channel
*
* Description : This function extacts all information (like channel name,
*               channel number, category identifer...) for browse channel. 
*
*
* Parameters  : ret -                    Channel information reporting structure. 
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_browse_channel(SXMChannel *ret) {

    int rc = SXM_E_OK;

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;
    
    /* Is the return pointer initialized */
    else if  (ret == NULL)
        /* cannot return channel information due to NULL pointer */
        rc = SXM_E_FAULT;
    
    /* Is the channel information available ? */
    else if  (audbrowse.valid & BIT(0)) { 
        /* YES - channel information is valid and available */
        sxm_sxi_build_sxm_channel_lock(ret, &audbrowse.cb, &audbrowse.ce);

        rc = SXM_E_OK;
    }
    
    else
        rc = SXM_E_NOENT;

    return rc; 
    
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_browse_pad
*
* Description : This function extract current PAD data (artist name, song title,....)
*               for the browsed audio channel
*
*
* Parameters  :  ret -                  SXMPad includes PAD data (artist name...).
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_browse_pad(SXMPad *ret) {

    int rc;

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;
    /* Is the return pointer initialized */
    else if  (ret == NULL)
        /* pad information not available */
        rc = SXM_E_FAULT;
    /* Is PAD information available ? */
    else if  (audbrowse.valid & BIT(0)) {
        /* YES - PAD information available */
        ASSIGN_SAFE(*ret, audbrowse.p);
        rc = SXM_E_OK;
    }
    else
        rc = SXM_E_NOENT;

    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_bulletin_status
*
* Description : This function extracts the  bulletin status information (type, eventid, 
*               paraml, status)for bulletin type like Traffic/Weather Now stored in the
*               Module. This information was obtained from  SXI Bulletin Status Indication. 
*
*
* Parameters  : ret -                   SXMBulletinStatus bulletin Status information.
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_bulletin_status(SXMBulletinStatus *ret) {
    int rc;
    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;
    else {
        /* instant replay buffer information */
        IEXTRACT(4, &replay.bs, SXMBulletinStatus, ret, rc);
    }
    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_flash_status
*
* Description : This function extracts the  flash information (channel number, SID,
*               program ID, channel attributes, flash type, flash status,...)for 
*              SXM Module detected Flash Events (Sports Flash). This information 
*              was obtained from  SXI Flash Indication. 
*
*
* Parameters  : ret -                   SXMFlashStatus - flash indication information.
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_flash_status(SXMFlashStatus *ret) {
    int rc;
    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        rc = SXM_E_STATE;
    else {
        /* instant replay buffer information */
        IEXTRACT(5, &replay.fs, SXMFlashStatus, ret, rc);
    }
    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_scan_track
*
* Description : This function extracts number of available scan tracks which 
*               which are not played and scan tracks not previously scanned.
*
*
* Parameters  : ret -                   SXMScanItems - scan track played and available
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_scan_track(SXMScanItems *ret) {

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    /* instant replay buffer information */
    #define DEBUG_PRINT_SXMScanItems(_v)
    DEXTRACT(14, &scanitems, SXMScanItems);
}


/*******************************************************************************
*
* Function    : sxm_sxi_extract_eng_audio_decoder
*
* Description : This function reports the Audio Decoder status and the Asynchronous
*               Rate Converter Lock Status. See Appendix I of SX-9845-0097 document.
*
*               FOR ENGINEERING USE ONLY 
*
*
* Parameters  : ret -                   SXMEngAudioDecoder (audio decoder status)
*                                       status monitor item number 0x3B.
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_eng_audio_decoder(SXMEngAudioDecoder *ret) {

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    EEXTRACT(0, &eng_audio_dec);
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_eng_data_layer
*
* Description : This function is an engineering SXI API that reports the data 
*               layer status. See Appendix I of SX-9845-0097 document.
*
*               FOR ENGINEERING USE ONLY 
*
*
* Parameters  : ret -                   SXMEngDataLayer - data layer information.
*                                       status monitor item number 0x37.
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_eng_data_layer(SXMEngDataLayer *ret) {

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    EEXTRACT(1, &eng_data);
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_eng_debug
*
* Description : This function reports the message which is sent by the Module across the 
*               SXi interface, providing software or system debug information to give 
*               insight into the product's operation at the engineering level. 
*
*               FOR ENGINEERING USE ONLY 
*
* Parameters  : ret -                   SXMEngDebug - debugging strings. 
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_eng_debug(SXMEngDebug *ret) {

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    EEXTRACT(2, &eng_debug);
    
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_eng_decoder
*
* Description : This function reports decode status. See Appendix I of 
*               SX-9845-0097 document.
*
*               FOR ENGINEERING USE ONLY 
*
* Parameters  : ret -                   SXMEngDecoder - decoder status 
*                                       status monitor item number 0x34.

*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_eng_decoder(SXMEngDecoder *ret) {

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    EEXTRACT(3, &eng_dec);
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_eng_fa
*
* Description : This function reports the Factory Activation Indication which 
*               indicates the completion or failure of the Factory Activation Command.
*
*               FOR ENGINEERING USE ONLY 
*
* Parameters  : ret -                   SXMFactory - status of the factory activation 
*                                       process. 
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_eng_fa(SXMFactory *ret) {

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    #define DEBUG_PRINT_SXMFactory(_v)
    DEXTRACT(3, &fa, SXMFactory);
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_eng_memory
*
* Description : This function reports Memory Monitor data. If the memory monitor 
*               is set up for repeated reads then thereafter this message is built 
*               and sent after the interval specified in the corresponding 
*               Memory Monitor Setup Message.
*
*               FOR ENGINEERING USE ONLY 
*
* Parameters  : ret -                   SXMEngMemory - Memory monitor data.
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_eng_memory(SXMEngMemory *ret) {

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    EEXTRACT(10, &eng_memory);
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_eng_mfc
*
* Description : This function reports MFC. SiriusXM Master Frame Count (MFC)
*               as a continuous counter of XM frames that starts at 0 at GPS 
*               midnight and counts up to 199999 before rolling over the following day.
*
*               FOR ENGINEERING USE ONLY 
*
* Parameters  : ret -                   MFC count. 
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_eng_mfc(uint *ret) {

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    EEXTRACT(4, &eng_mfc);
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_eng_offset
*
* Description : This function reports the RF signal offset. 
*               See Appendix I of SX-9845-0097 document
*
*               FOR ENGINEERING USE ONLY 
*
* Parameters  : ret -                   SXMEngOffset - RF signal parameters. 
*                                       status monitor item 0x35. 
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_eng_offset(SXMEngOffset *ret) {

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    EEXTRACT(5, &eng_offset);
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_eng_pipe
*
* Description : This function reports the Overlay pipe configuration. 
*               See Appendix I of SX-9845-0097 document. 
*
*               FOR ENGINEERING USE ONLY 
*
* Parameters  : ret -                   SXMEngPipe - Overlay pipe configuration. 
*                                       status monitor item 0x36. 
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_eng_pipe(SXMEngPipe *ret) {

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    EEXTRACT(6, &eng_pipe);
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_eng_quality
*
* Description : This function reports the signal quality for base and overlay. 
*               See Appendix I of SX-9845-0097 document. 
*
*               FOR ENGINEERING USE ONLY 
*
* Parameters  : ret -                   SXMEngQuality - signal quality. 
*                                       status monitor item 0x3D and 0x3E.
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_eng_quality(SXMEngQuality *ret) {

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    EEXTRACT(7, &eng_quality);
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_eng_queue
*
* Description : This function reports the status of the software queues 
*               within the Module.
*               See Appendix I of SX-9845-0097 document. 
*
*               FOR ENGINEERING USE ONLY 
*
* Parameters  : ret -                   SXMEngQueue - module software queue status.
*                                       status monitor item 0x39
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_eng_queue(SXMEngQueue *ret) {

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    EEXTRACT(8, &eng_queue);
}

/*******************************************************************************
*
* Function    : sxm_sxi_extract_eng_upc
*
* Description : This function reports the UPC values in use by the radio 
*               See Appendix I of SX-9845-0097 document. 
*
*               FOR ENGINEERING USE ONLY 
*
* Parameters  : ret -                   SXMEngUPC - UPC values. 
*                                       status monitor item 0x3C.
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_extract_eng_upc(SXMEngUPC *ret) {

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    EEXTRACT(9, &eng_upc);
}

/*******************************************************************************
*
* Function    : sxm_sxi_global_table_begin
*
* Description : This function is called when starting a table extraction. If 
* using the GMD service then this will prevent table updates while performing
* extractions.
*
*
* Parameters  :  none
*
*
* Returns     : rc -                SXM_E_OK for success, else requested data 
*                                   not available. 
*                                   SXM_E_STATE  Service not running.
*
*******************************************************************************/

int sxm_sxi_global_table_begin(void) {
    int rc = (int)SXM_E_OK;

#if SXM_USE_GMD
    if (sxm_gmd_service_status() == SXM_SERVICE_OK) {
        rc = sxm_gmd_table_begin();
    }
#endif

    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_global_table_end
*
* Description : This function is called when ending a table extraction. If 
* using the GMD service then this will reenable table updates.
*
*
* Parameters  :  none
*
*
* Returns     : rc -                SXM_E_OK for success, else requested data 
*                                   not available. 
*                                   SXM_E_STATE  Service not running.
*
*******************************************************************************/

int sxm_sxi_global_table_end(void) {
    int rc = (int)SXM_E_OK;

#if SXM_USE_GMD
    if (sxm_gmd_service_status() == SXM_SERVICE_OK) {
        rc = sxm_gmd_table_end();
    }
#endif

    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_global_league_count
*
* Description : This function reports the count or number of sports leagues. 
*
*
* Parameters  :  out -              number of sports league (NFL, MLB...).
*
*
* Returns     : rc -                SXM_E_OK for success, else requested data 
*                                   not available. 
*
*******************************************************************************/

int sxm_sxi_global_league_count(uint *out) {
    int rc;

#if SXM_USE_GMD
    /* for WBMD GEN7.5, use the global data services */
    if(sxm_gmd_service_status() == SXM_SERVICE_OK) { 
        rc =  sxm_gmd_league_count_extract(out);
    } else {
#endif
        if (out == NULL)
            rc = SXM_E_FAULT;
        else
        {
            /* Is the SXI service started ? */
            LOCK(update);
            if( status.service != SXM_SERVICE_OK)
                rc = SXM_E_STATE;
            /* Is the SXMCFileRootBlock open ? */
            /* Is feature favorite being collected ? */
            else if(l_coll != EXT_METADATA_IDLE && l_coll != EXT_METADATA_STOP_REQ)
                rc = SXM_E_BUSY;
            else {
                *out = lcount;
                rc = SXM_E_OK;
            }
            UNLOCK(update);
        }

#if SXM_USE_GMD
    }
#endif

    return rc;

}

/*******************************************************************************
*
* Function    : sxm_sxi_global_league
*
* Description : This function reports back the short and long name of a sports 
*               league for a given league identifier. 
*
*
* Parameters  : s -                     sport league identifier 
*               out -                   SXMLeague which contains the league name 
*                                       like NFL, MLB. NHL,....
*
*
* Returns     : rc -                    SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_global_league(int s, SXMLeague *out) {
    int rc;
    int i;
    SXMLeague *t = league;

#if SXM_USE_GMD
    /* for WBMD GEN7.5, use the global data services */
    if(sxm_gmd_service_status() == SXM_SERVICE_OK) { 
        rc = sxm_gmd_league_extract(s,out);
    } else {
#endif
        if(out == NULL)
            rc = SXM_E_FAULT;
        else {
            /* Is the SXI service started ? */
            LOCK(update);
            if (status.service != SXM_SERVICE_OK)
                rc = SXM_E_STATE;
            /* Is the collection of the sport league table completed ? */
            else if (l_coll != EXT_METADATA_IDLE && l_coll != EXT_METADATA_STOP_REQ)
                rc = SXM_E_BUSY;
            else {
                rc = SXM_E_NOENT;
                /* search the sport league database for given league ID */
                for  (i = 0; i < lcount; i++, t++)

                    /* Is this the sport league requested by higher layer ? */
                    if  (t->id == s) {

                        /* get a copy of the sport league */
                        *out = *t;

                        /* SUCCESS - sport league found */
                        rc = SXM_E_OK;
                        break;
                    }
            }
            UNLOCK(update);
        }

#if SXM_USE_GMD
    }
#endif

    return rc;

}

/*******************************************************************************
*
* Function    : sxm_sxi_global_league_id_valid
*
* Description : This function checks back if global league id is valid. 
*
*
* Parameters  : s -                     sport league identifier 
...
*
*
* Returns     : rc -                    SXM_E_OK for valid, else requested info 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_global_league_id_valid(int s) {
    int rc;
    int i;
    SXMLeague *t = league;

#if SXM_USE_GMD
    /* for WBMD GEN7.5, use the global data services */
    if(sxm_gmd_service_status() == SXM_SERVICE_OK) { 
        rc = sxm_gmd_league_id_valid(s);
    } else {
#endif

        /* Is the SXI service started ? */
        LOCK(update);
        if (status.service != SXM_SERVICE_OK)
            rc = SXM_E_STATE;

        /* Is the collection of the sport league table completed ? */
        else if (l_coll != EXT_METADATA_IDLE && l_coll != EXT_METADATA_STOP_REQ)
            rc = SXM_E_BUSY;
        else {
            rc = SXM_E_NOENT;
            /* search the sport league database for given league ID */
            for  (i = 0; i < lcount; i++, t++)

                /* Is this the sport league requested by higher layer ? */
                if  (t->id == s) {
                    /* SUCCESS - sport league found */
                    rc = SXM_E_OK;
                    break;
                }
        }
        UNLOCK(update);

#if SXM_USE_GMD
    }
#endif

    return rc;

}

/*******************************************************************************
*
* Function    : sxm_sxi_global_league_ix
*
* Description : This function reports back the short and long name of a sports 
*               league for a given array index 
*
*
* Parameters  : ix -                    array index into the sport league table. 
*               out -                   SXMLeague which contains the league name 
*                                       like NFL, MLB. NHL,....
*
*
* Returns     : rc -                   SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_global_league_ix(int ix, SXMLeague *out) {

    int rc;

#if SXM_USE_GMD
    /* for WBMD GEN7.5, use the global data services */
    if(sxm_gmd_service_status() == SXM_SERVICE_OK) { 
        rc = sxm_gmd_league_ix_extract(ix,out);
    } else {
#endif

        if (out == NULL)
            rc = SXM_E_FAULT;
        else {
            /* Is the SXI service started ? */
            LOCK(update);
            if (status.service != SXM_SERVICE_OK)
                rc = SXM_E_STATE;
            /* Is the collection of the sport league table completed ? */
            /* Is the array index within the correct range ? */
            else if (l_coll != EXT_METADATA_IDLE && l_coll != EXT_METADATA_STOP_REQ)
                rc = SXM_E_BUSY;
            else if (ix < 0 || ix >= lcount)
                rc = SXM_E_INVAL;
            else {
                /* sport league table is completed and index is valid */
                *out = league[ix];

                /* successful */
                rc = SXM_E_OK;
            }
            UNLOCK(update);
        }

#if SXM_USE_GMD
    }
#endif

    return rc;
    
}

/*******************************************************************************
*
* Function    : sxm_sxi_global_league_version
*
* Description :     This function reports the sports league table version number. 
*
*
* Parameters  : out -                      Sports league table version number.
*
*
* Returns     : rc -                       SXM_E_OK for success, else requested data 
*                                          not available. 
*
*******************************************************************************/

int sxm_sxi_global_league_version(int *out) {

int rc;

#if SXM_USE_GMD
    /* for WBMD GEN7.5, use the global data services */
    if(sxm_gmd_service_status() == SXM_SERVICE_OK) { 
        rc = sxm_gmd_league_version_extract(out);
    } else {
#endif

        if(out == NULL)
            rc = SXM_E_FAULT;
        else {
            /* Is the SXI service started ? */
            LOCK(update);
            if (status.service != SXM_SERVICE_OK)
                rc = SXM_E_STATE;
            /* Is the collection of the sport league table completed ? */
            /* Is there a sports league version number available ? */
            else if (l_coll != EXT_METADATA_IDLE && l_coll != EXT_METADATA_STOP_REQ)
                rc = SXM_E_BUSY;
            else if (leaguever == 0xffff)
                rc = SXM_E_NOENT;
            else {
                /* got valid sport league version number */
                *out = leaguever;
                rc = SXM_E_OK;
            }
            UNLOCK(update);
        }

#if SXM_USE_GMD
    }
#endif

    /* status code  */
    return rc;
    
}

/*******************************************************************************
*
* Function    : sxm_sxi_global_league_collect_status
*
* Description : This function is to inform the SXI layer that collection 
*               status of the sport league 
*
* Parameters  : out  -                sport league collection status 
*
*
* Returns     : rc - -                SXM_E_OK for success, else requested data 
*                                     not available. 
*
*
*******************************************************************************/

int sxm_sxi_global_league_collect_status(int *ret) {
    int rc;

    if (ret == NULL)
        rc = SXM_E_FAULT;
    else {
        /* for robustness, initialize league collection status */
        *ret = EXT_METADATA_IDLE;

#if SXM_USE_GMD
        /* for WBMD GEN7.5, use the global data services */
        if(sxm_gmd_service_status() == SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
        } else {
#endif

            /* Is the SXI service started ? */
            LOCK(update);
            if((root == NULL) || (status.service != SXM_SERVICE_OK))
                rc = SXM_E_STATE;
            else {
                /* collection status of the sport league */
                *ret = l_coll;
                rc = SXM_E_OK;
            }
            UNLOCK(update);

#if SXM_USE_GMD
        }
#endif

    }

    /* return code */
    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_global_league_collect_start
*
* Description : This function is to inform the SXI layer that collection 
*               of the sport league is started
*
*
* Parameters  : out  -                sport league collection status
*
*
* Returns     : rc - -                SXM_E_OK for success, else requested data 
*                                     not available. 
*
*
*******************************************************************************/

int sxm_sxi_global_league_collect_start(int *ret) {

    int rc;

    if (ret == NULL)
        rc = SXM_E_FAULT;
    else {
        /* for robustness, initialize league collection status */
        *ret = EXT_METADATA_IDLE;

#if SXM_USE_GMD
        /* for WBMD GEN7.5, use the global data services */
        if(sxm_gmd_service_status() == SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
        } else {
#endif
            /* Is the SXI service started ? */
            LOCK(update);
            if((root == NULL) || (status.service == !SXM_SERVICE_OK) || (l_coll != EXT_METADATA_START_REQ))
                rc = SXM_E_STATE;
            else {
                /* collecting the sport league table */
                l_coll_s(EXT_METADATA_COLLECTING);
                *ret = l_coll;
                rc = SXM_E_OK;
            }
            UNLOCK(update);

#if SXM_USE_GMD
        }
#endif

    }

    /* return code */
    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_global_league_collect_stop
*
* Description : This function is to inform the SXI layer that collection 
*               of the sport league table is stopped
*
*
* Parameters  : out  -                sport league collection status
*
*
* Returns     : rc - -                SXM_E_OK for success, else requested data 
*                                     not available. 
*
*
*******************************************************************************/

int sxm_sxi_global_league_collect_stop(int *ret) {

    int rc;

    if (ret == NULL)
        rc = SXM_E_FAULT;
    else {
        /* for robustness, initialize league collection status */
        *ret = EXT_METADATA_IDLE;

        LOCK(update);
        /* Is the SXI service started ? */
        if((root == NULL) || (status.service != SXM_SERVICE_OK) || (l_coll != EXT_METADATA_STOP_REQ))
            rc = SXM_E_STATE;
        else {
            /* stop collecting the sport league table */
            l_coll_s(EXT_METADATA_IDLE);
            *ret = l_coll;
            rc = SXM_E_OK;
        }
        UNLOCK(update);
    }

    /* return code */
    return rc;
}

/*****************************************************************************//**
 *
 * \brief This function begins a Preset extraction.
 *
 * \retval      SXM_E_OK - extractions done.
 * \retval      SXM_E_STATE - needed service not running.
 *
 ********************************************************************************/
int sxm_preset_begin(void) {
    int rc = SXM_E_OK;

    rc = sxm_sxi_global_table_begin();

    return rc;
}

/*****************************************************************************//**
 *
 * \brief This function ends a Preset extraction.
 *
 * \retval      SXM_E_OK - extractions done.
 * \retval      SXM_E_STATE - needed service not running.
 *
 ********************************************************************************/
int sxm_preset_end(void) {
    int rc = SXM_E_OK;

    rc = sxm_sxi_global_table_end();

    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_global_preset_count
*
* Description : This function reports the featured favorite count
*
*
* Parameters  : out -                   Featured favorite count
*
*
* Returns     : rc -                    SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_global_preset_count(int *out)
{
    int rc;

#if SXM_USE_GMD
    /* for WBMD GEN7.5, use the global data services */
    if(sxm_gmd_service_status() == SXM_SERVICE_OK) { 
        rc = sxm_gmd_preset_count_extract(out);
    } else {
#endif

        if(out == NULL)
            rc = SXM_E_FAULT;
        else {
            /* Is the SXI service started ? */
            LOCK(update);
            if (status.service != SXM_SERVICE_OK)
                rc = SXM_E_STATE;
            /* Is feature favorite being collected ? */
            else if(p_coll != EXT_METADATA_IDLE && p_coll != EXT_METADATA_STOP_REQ)
                rc = SXM_E_BUSY;
            else {
                *out = pcount;
                rc = SXM_E_OK;
            }
            UNLOCK(update);
        }

#if SXM_USE_GMD
    }
#endif

    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_global_preset
*
* Description : This function reports the featured favorite data for a given 
*               bank identifier. 
*
*
* Parameters  : s -                     requested bank identifier.
*               out -                   Featured favorite bank data 
*                                       (favorite bank name, favorite SID list,...)
*
*
* Returns     : rc -                    SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_global_preset(int s, SXMPreset *out) {
    int rc;
    int i;
    SXMPreset *t = preset;

#if SXM_USE_GMD
    /* for WBMD GEN7.5, use the global data services */
    if(sxm_gmd_service_status() == SXM_SERVICE_OK) { 
        rc = sxm_gmd_preset_extract(s,out);
    } else {
#endif

       if (out == NULL)
           rc = SXM_E_FAULT;
       else {
            /* Is the SXI service started ? */
            LOCK(update);
            if (status.service != SXM_SERVICE_OK)
                rc = SXM_E_STATE;
            /* Is the collection of featured favorite table completed ? */
            else if (p_coll != EXT_METADATA_IDLE && p_coll != EXT_METADATA_STOP_REQ)
                rc = SXM_E_BUSY;
            else {
                rc = SXM_E_NOENT;
                /* YES - collection of the featured favorite table is completed */
                /* search the featured favorite records for the given bank ID */
                for  (i = 0; i <= pcount; i++, t++)

                    /* Is the there a match in the record ID ? */
                    if  (t->id == s) {

                        /* found, the featured favorite */
                        *out = *t;

                        rc = SXM_E_OK;
                        break;
                    }
            }
            UNLOCK(update);
       }

#if SXM_USE_GMD
    }
#endif

    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_global_preset_ix
*
* Description : This function reports the featured favorite bank for a given index 
*
*
* Parameters  : ix -                    Requested featured favorite array index.
*               out -                   Featured favorite bank data 
*                                       (favorite bank name, favorite SID list,...)
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_global_preset_ix(int ix, SXMPreset *out) {
    int rc;

#if SXM_USE_GMD
    /* for WBMD GEN7.5, use the global data services */
    if(sxm_gmd_service_status() == SXM_SERVICE_OK) { 
        rc = sxm_gmd_preset_ix_extract(ix,out);
    } else {
#endif

        if (out == NULL)
            rc = SXM_E_FAULT;
        else {
            /* Is the SXI service started ? */
            LOCK(update);
            if (status.service != SXM_SERVICE_OK)
                rc = SXM_E_STATE;
            /* Is the collection of the featured favorite completed ? */
            /* Is the array index within the correct range ? */
            else if (p_coll != EXT_METADATA_IDLE && p_coll != EXT_METADATA_STOP_REQ)
                rc = SXM_E_BUSY;
            else if (ix < 0 || ix >= pcount)
                rc = SXM_E_INVAL;
            else {
                /* get the featured favorite list */
                *out = preset[ix];

                rc = SXM_E_OK;
            }
            UNLOCK(update);
        }

#if SXM_USE_GMD
    }
#endif

    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_global_preset_version
*
* Description : This table reports back the Featured Favorites table version number.
*
*
* Parameters  : out  -                Featured Favorites table version number.
*
*
* Returns     : rc - -                SXM_E_OK for success, else requested data 
*                                     not available. 
*
*
*******************************************************************************/

int sxm_sxi_global_preset_version(int *out) {
    int rc;

#if SXM_USE_GMD
    /* for WBMD GEN7.5, use the global data services */
    if(sxm_gmd_service_status() == SXM_SERVICE_OK) { 
        rc = sxm_gmd_preset_version_extract(out);
    } else {
#endif

        if (out == NULL)
            rc = SXM_E_FAULT;
        else {
            /* Is the SXI service started ? */
            LOCK(update);
            if (status.service != SXM_SERVICE_OK)
                rc = SXM_E_STATE;
            /* Is the collection of the Featured Favorites table completed ? */
            /* Is there a Featured Favorites table version number available ? */
            else if (p_coll != EXT_METADATA_IDLE && p_coll != EXT_METADATA_STOP_REQ)
                rc = SXM_E_BUSY;
            else if (presetver == 0xffff)
                rc = SXM_E_NOENT;
            else {
                /* YES - collection is done and version number is available */
                *out = presetver;
                rc = SXM_E_OK;
            }
            UNLOCK(update);
        }

#if SXM_USE_GMD
    }
#endif

    /* return code */
    return rc;

}

/*******************************************************************************
*
* Function    : sxm_sxi_global_preset_collect_status
*
* Description : This function is to inform the SXI layer that collection 
*               status of the preset (featured favorites) 
*
* Parameters  : out  -                preset collection status 
*
*
* Returns     : rc - -                SXM_E_OK for success, else requested data 
*                                     not available. 
*
*
*******************************************************************************/

int sxm_sxi_global_preset_collect_status(int *ret) {

    int rc;

    if (ret == NULL)
        rc = SXM_E_FAULT;
    else {
        /* for robustness, initialize preset collection status */
        *ret = EXT_METADATA_IDLE;

#if SXM_USE_GMD
        /* for WBMD GEN7.5, use the global data services */
        if(sxm_gmd_service_status() == SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
        } else {
#endif
            /* Is the SXI service started ? */
            LOCK(update);
            if ((root == NULL) || (status.service != SXM_SERVICE_OK))
                rc = SXM_E_STATE;
            else {
                /* collection status of the preset (featured favorites) */
                *ret = p_coll;
                rc = SXM_E_OK;
            }
            UNLOCK(update);

#if SXM_USE_GMD
        }
#endif

    }

    /* return code */
    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_global_preset_collect_start
*
* Description : This function is to inform the SXI layer that collection 
*               of the preset (featured favorited) is started
*
*
* Parameters  :  out  -                preset collection status 
*
*
* Returns     : rc - -                SXM_E_OK for success, else requested data 
*                                     not available. 
*
*
*******************************************************************************/

int sxm_sxi_global_preset_collect_start(int *ret) {

    int rc;

    if (ret == NULL)
        rc = SXM_E_FAULT;
    else {
        /* for robustness, initialize preset collection status */
        *ret = EXT_METADATA_IDLE;

#if SXM_USE_GMD
        /* for WBMD GEN7.5, use the global data services */
        if(sxm_gmd_service_status() == SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
        } else {
#endif
            /* Is the SXI service started ? */
            LOCK(update);
            if((root == NULL) || (status.service != SXM_SERVICE_OK) || (p_coll != EXT_METADATA_START_REQ))
                rc = SXM_E_STATE;
            else {
                /*collecting the preset (favorite featured) */
                p_coll_s(EXT_METADATA_COLLECTING);
                *ret = p_coll;
                rc = SXM_E_OK;
            }
            UNLOCK(update);

#if SXM_USE_GMD
        }
#endif

    }

    /* return code */
    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_global_preset_collect_stop
*
* Description : This function is to inform the SXI layer that collection 
*               of the preset (featured favorites) is stopped
*
*
* Parameters  :  out  -                preset collection status 
*
*
* Returns     : rc - -                SXM_E_OK for success, else requested data 
*                                     not available. 
*
*
*******************************************************************************/

int sxm_sxi_global_preset_collect_stop(int *ret) {

    int rc;

    if (ret == NULL)
        rc = SXM_E_FAULT;
    else {
        /* for robustness, initialize preset collection status */
        *ret = EXT_METADATA_IDLE;

        LOCK(update);
        /* Is the SXI service started ? */
        if ((root == NULL) || (status.service != SXM_SERVICE_OK) || (p_coll != EXT_METADATA_STOP_REQ))
            rc = SXM_E_STATE;
        else {
            /* stop collecting the preset  */
            p_coll_s(EXT_METADATA_IDLE);
            *ret = p_coll;
            rc = SXM_E_OK;
        }
        UNLOCK(update);
    }

    /* return code */
    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_global_team_count
*
* Description : This function reports the count or number of sports teams. 
*
*
* Parameters  :  out -              number of sports teams.
*
*
* Returns     : rc -                SXM_E_OK for success, else requested data 
*                                   not available. 
*
*******************************************************************************/

int sxm_sxi_global_team_count(int *out) {
    int rc;

#if SXM_USE_GMD
    /* for WBMD GEN7.5, use the global data services */
    if(sxm_gmd_service_status() == SXM_SERVICE_OK) { 
        rc = sxm_gmd_team_count_extract(out);
    } else {
#endif

        if (out == NULL)
            rc = SXM_E_FAULT;
        else {
            /* Is the SXI service started ? */
            LOCK(update);
            if( status.service != SXM_SERVICE_OK)
                rc = SXM_E_STATE;
            /* Is the SXMCFileRootBlock open ? */
            /* Is feature favorite being collected ? */
            else if(t_coll != EXT_METADATA_IDLE && t_coll != EXT_METADATA_STOP_REQ)
                rc = SXM_E_BUSY;
            else {
                *out = tcount;
                rc = SXM_E_OK;
            }
            UNLOCK(update);
        }

#if SXM_USE_GMD
    }
#endif

    return rc;
}

/*******************************************************************************
*
* Function    : sxm_is_team_in_league
*
* Description : This function checks if team belongs to league. 
*
*
* Parameters  : t-                      team info
*               lid -                   league id.
*
*
* Returns     : rc  -                   0 if not, and 1 otherwise
*
*******************************************************************************/

int sxm_is_team_in_league(SXMTeam *t, int lid) {
    int rc = 0;
    int i;

#if SXM_USE_GMD
    /* for WBMD GEN7.5, use the global data services */
    if(sxm_gmd_service_status() == SXM_SERVICE_OK) { 
        if(sxm_gmd_team_in_league(t,lid) == SXM_E_OK) {
            rc = 1; 
        }else {
            rc = 0;
        }
    }else {
#endif

        for (i = 0; i < t->cnt; i++) {
            if (t->sports[i] == lid) {
                rc = 1;
                break;
            }
        }

#if SXM_USE_GMD
    }
#endif

    return rc;
}

/*******************************************************************************
*
* Function    : sxm_is_team_in_league_and_tier_good_for_sf
*
* Description : This function checks if team belongs to league and team bias ok for sports flash feature 
*
*
* Parameters  : t-                      team info
*               lid -                   league id.
*
*
* Returns     : rc  -                   0 if not, and 1 otherwise
*
*******************************************************************************/

int sxm_is_team_in_league_and_tier_good_for_sf(SXMTeam *t, SXMLeague *l) {

int rc = FALSE;
 int i;

#if SXM_USE_GMD
    /* for WBMD GEN7.5, use the global data services */
    if(sxm_gmd_service_status() == SXM_SERVICE_OK) { 
        if(sxm_gmd_team_in_league_and_tier_good_for_sf(t,l) == SXM_E_OK) {
            rc = TRUE; 
        }
    } else {
#endif

    for (i = 0; i < t->cnt; i++) {
        if (t->sports[i] == l->id) {
            if (t->tiers[i] <= l->sft) {
                rc = TRUE;
            }
            break;
        }
    }

#if SXM_USE_GMD
    }
#endif

    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_global_team
*
* Description : This function reports back the sports team for a given sport 
*               team identifier and sport league identifier. 
*
*
* Parameters  : tn -                    sports team identifier
*               s -                     sports league identifier.
*               out -                   SXMTeam which includes sports team abbreviation, 
*                                       sports team name,...,etc
*
*
* Returns     : rc  -                   SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_global_team(int tn, int s, SXMTeam *out) {
    int rc;
    int i;
    SXMTeam *t = team;


#if SXM_USE_GMD
    /* for WBMD GEN7.5, use the global data services */
    if(sxm_gmd_service_status() == SXM_SERVICE_OK) { 
        rc = sxm_gmd_team_extract(tn,s,out);
    } else {
#endif

        if (out == NULL)
            rc = SXM_E_FAULT;
        else {
            /* Is the SXI service started ? */
            LOCK(update);
            if( status.service != SXM_SERVICE_OK)
                rc = SXM_E_STATE;
            /* Is the collection of the sports team table completed ? */
            else if  (t_coll != EXT_METADATA_IDLE && t_coll != EXT_METADATA_STOP_REQ)
                rc = SXM_E_BUSY;
            else {
                rc = SXM_E_NOENT;
                /* YES - collection of the sports team table is completed */
                /* lets search for a given team */
                for  (i = 0; i <= tcount; i++, t++)

                    /* Is there a match in the sports team identifier ? */
                    /* Is there a match in the sports league identifier ? */
                    if  (t->id == tn && sxm_is_team_in_league(t,s)) {

                        /* found the sports team in a given sports league */
                        *out = *t;

                        rc = SXM_E_OK;
                        break;
                }
            }
            UNLOCK(update);
        }

#if SXM_USE_GMD
    }
#endif

    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_global_team_ix
*
* Description : This function reports back the sports team for a given array index.
*
*
* Parameters  : ix -                    Requested Sports team array index.
*               out -                   SXMTeam which includes sports team abbreviation, 
*                                       sports team name,...,etc
*
*
* Returns     : rc -                    SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_global_team_ix(int ix, SXMTeam *out) {

    int rc;

#if SXM_USE_GMD
    /* for WBMD GEN7.5, use the global data services */
    if(sxm_gmd_service_status() == SXM_SERVICE_OK) { 
        rc = sxm_gmd_team_ix_extract(ix,out);
    } else {
#endif

        if (out == NULL)
            rc = SXM_E_FAULT;
        else {
            /* Is the SXI service started ? */
            LOCK(update);
            if( status.service != SXM_SERVICE_OK)
                rc = SXM_E_STATE;
            /* Is the collection of the sports team completed ? */
            /* Is the array index within the correct range ? */
            else if (t_coll != EXT_METADATA_IDLE && t_coll != EXT_METADATA_STOP_REQ)
                rc = SXM_E_BUSY;
            else if (ix < 0 || ix >= MAX_TEAM)
                rc = SXM_E_INVAL;
            else if (ix >= tcount)
                rc = SXM_E_NOENT;
            else {
                /* get the sports team */
                *out = team[ix];

                rc = SXM_E_OK;
            }
            UNLOCK(update);
        }

#if SXM_USE_GMD
    }
#endif

    /* return code */
    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_global_team_version
*
* Description : This function reports the sports team table version number 
*
*
* Parameters  : teamver -               Sports team table version number 
*
*
* Returns     : rc -                    SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_global_team_version(int *out) {

    int rc;

#if SXM_USE_GMD
    /* for WBMD GEN7.5, use the global data services */
    if(sxm_gmd_service_status() == SXM_SERVICE_OK) { 
        rc = sxm_gmd_team_version_extract(out);
    }else {
#endif

        if (out == NULL)
            rc = SXM_E_FAULT;
        else {
            /* Is the SXI service started ? */
            LOCK(update);
            if( status.service != SXM_SERVICE_OK)
                rc =  SXM_E_STATE;
            /* Is the collection of the Sports Team table completed ? */
            /* Is there a Sports team table version number available ? */
            else if (t_coll != EXT_METADATA_IDLE && t_coll != EXT_METADATA_STOP_REQ)
                rc = SXM_E_BUSY;
            else if (teamver == 0xffff)
                rc = SXM_E_NOENT;
            else {
                /* YES - collection is done and version number is available */
                *out = teamver;
                rc = SXM_E_OK;
            }
            UNLOCK(update);
        }

#if SXM_USE_GMD
    }
#endif

    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_global_team_collect_status
*
* Description : This function is to inform the SXI layer that collection 
*               status of the sport team 
*
* Parameters  : out  -                sport team collection status 
*
*
* Returns     : rc - -                SXM_E_OK for success, else requested data 
*                                     not available. 
*
*
*******************************************************************************/

int sxm_sxi_global_team_collect_status(int *ret) {

    int rc;

    if (ret == NULL)
        rc = SXM_E_FAULT;
    else {
        /* for robustness, initialize team collection status */
        *ret = EXT_METADATA_IDLE;

#if SXM_USE_GMD
        /* for WBMD GEN7.5, use the global data services */
        if(sxm_gmd_service_status() == SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
        } else {
#endif
            /* Is the SXI service started ? */
            LOCK(update);
            if((root == NULL) || (status.service != SXM_SERVICE_OK))
                rc = SXM_E_STATE;
            else {
                /* collection status of the sport team */
                *ret = t_coll;
                rc = SXM_E_OK;
            }
            UNLOCK(update);

#if SXM_USE_GMD
        }
#endif

    }

    /* return code */
    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_global_team_collect_start
*
* Description : This function is to inform the SXI layer that collection 
*               of the sport team is started
*
*
* Parameters  : out  -                sport team collection status
*
*
* Returns     : rc - -                SXM_E_OK for success, else requested data 
*                                     not available. 
*
*
*******************************************************************************/

int sxm_sxi_global_team_collect_start(int *ret) {

    int rc;

    if (ret == NULL)
        rc = SXM_E_FAULT;
    else {
        /* for robustness, initialize team collection status */
        *ret = EXT_METADATA_IDLE;

#if SXM_USE_GMD
        /* for WBMD GEN7.5, use the global data services */
        if(sxm_gmd_service_status() == SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
        } else {
#endif

            /* Is the SXI service started ? */
            LOCK(update);
            if((root == NULL) || (status.service != SXM_SERVICE_OK) || (t_coll != EXT_METADATA_START_REQ))
                rc = SXM_E_STATE;
            else {
                /* collecting the sport team table */
                t_coll_s(EXT_METADATA_COLLECTING);
                *ret = t_coll;
                rc = SXM_E_OK;
            }
            UNLOCK(update);

#if SXM_USE_GMD
        }
#endif
    }

    /* return code */
    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_global_team_collect_stop
*
* Description : This function is to inform the SXI layer that collection 
*               of the sport team table is stopped
*
*
* Parameters  : out  -                sport team collection status
*
*
* Returns     : rc - -                SXM_E_OK for success, else requested data 
*                                     not available. 
*
*
*******************************************************************************/

int sxm_sxi_global_team_collect_stop(int *ret) {

    int rc;

    if (ret == NULL)
        rc = SXM_E_FAULT;
    else {
        /* for robustness, initialize team collection status */
        *ret = EXT_METADATA_IDLE;

        /* Is the SXI service started ? */
        LOCK(update);
        if((root == NULL) || (status.service != SXM_SERVICE_OK) || (t_coll != EXT_METADATA_STOP_REQ))
            rc = SXM_E_STATE;
        else {
            /* stop collecting the sport team table */
            t_coll_s(EXT_METADATA_IDLE);
            *ret = t_coll;
            rc = SXM_E_OK;
        }
        UNLOCK(update);
    }

    /* return code */
    return rc;

}

/*******************************************************************************
*
* Function    : sxm_sxi_global_traffic_count
*
* Description : This function reports the count or number of traffic city. 
*
*
* Parameters  :  out -              number of traffic city
*
*
* Returns     : rc -                SXM_E_OK for success, else requested data 
*                                   not available. 
*
*******************************************************************************/

int sxm_sxi_global_traffic_count(int *out) {

    int rc;

#if SXM_USE_GMD
    /* for WBMD GEN7.5, use the global data services */
    if(sxm_gmd_service_status() == SXM_SERVICE_OK) { 
        rc = sxm_gmd_traffic_count_extract(out);
    } else {
#endif

        if(out == NULL)
            rc = SXM_E_FAULT;
        else {
            /* Is the SXI service started ? */
            LOCK(update);
            if( status.service != SXM_SERVICE_OK)
                rc = SXM_E_STATE;
            /* Is the SXMCFileRootBlock open ? */
            /* Is traffic/weather collected ? */
            else if(u_coll != EXT_METADATA_IDLE && u_coll != EXT_METADATA_STOP_REQ)
                rc = SXM_E_BUSY;
            else {
            *out = ucount;
            rc = SXM_E_OK;
            }
            UNLOCK(update);
        }

#if SXM_USE_GMD
    }
#endif

    return rc;
}


/*******************************************************************************
*
* Function    : sxm_sxi_global_traffic
*
* Description : This function reports the traffic/weather city record. 
*
*
* Parameters  : af -                    selecting either traffic/weather city 
*                                       abbreviation or full name to match a 
*                                       record in the traffic/weather city table. 
                s -                     traffic/weather city abbreviation or full name 
*                                       to match the record. 
*               out -                   traffic/weather city record. 
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_global_traffic(int af, const char *s, SXMTraffic *out) {
    int rc;
    int i;
    SXMTraffic *t = traffic;

#if SXM_USE_GMD
    /* for WBMD GEN7.5, use the global data services */
    if(sxm_gmd_service_status() == SXM_SERVICE_OK) { 
        rc = sxm_gmd_traffic_extract(af,s,out);
    } else {
#endif

        if (out == NULL)
            rc = SXM_E_FAULT;
        else {
            /* Is the SXI service started ? */
            LOCK(update);
            if (status.service != SXM_SERVICE_OK)
                rc = SXM_E_STATE;
            /* Is the traffic/weather city table collection completed ? */
            else if (u_coll != EXT_METADATA_IDLE && u_coll != EXT_METADATA_STOP_REQ)
                rc = SXM_E_BUSY;
            else {
                rc = SXM_E_NOENT;
                /* YES - traffic/weather city table completed */
                /* search for the traffic/weather city table for either
                the city's abbreviation or city's full name. */
                /* once there is match, then return traffic/weather city information */
                for  (i = 0; i <= ucount; i++, t++)

                    /* Is there a match in the city abbreviation or city name ? */
                    if  ((af == 0 && strequ(t->abbr, s)) || (af == 1 && strequ(t->full, s))) {

                        /* found a match on either the city abbreviation or city name */
                        *out = *t;

                        rc = SXM_E_OK;
                        break;
                }
            }
            UNLOCK(update);
        }

#if SXM_USE_GMD
     }
#endif

    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_global_traffic_ix
*
* Description : This function reports the traffic/weather city record for a given
*               index.
*
*
* Parameters  : ix -                    traffic/weather city record index
*               out -                   traffic/weather city record. 
*
*
* Returns     : rc -                    SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_global_traffic_ix(int ix, SXMTraffic *out) {

    int rc;

#if SXM_USE_GMD
    /* for WBMD GEN7.5, use the global data services */
    if(sxm_gmd_service_status() == SXM_SERVICE_OK) { 
        rc = sxm_gmd_traffic_ix_extract(ix,out);
    } else {
#endif

        /* Is out a valid pointer */
        if (out == NULL)
            rc = SXM_E_FAULT;
        else {
            /* Is the SXI service started ? */
            LOCK(update);
            if (status.service != SXM_SERVICE_OK)
                rc = SXM_E_STATE;
            /* Is the collection of the traffic/weather city table completed ? */
            /* Is the index within range ? */
            else if  (u_coll != EXT_METADATA_IDLE && u_coll != EXT_METADATA_STOP_REQ)
                rc = SXM_E_BUSY;
            else if (ix < 0 || ix >= ucount)
                rc = SXM_E_INVAL;
            else {
                /* YES - collection is done and index is within range */
                *out = traffic[ix];

                rc = SXM_E_OK;
            }
            UNLOCK(update);
        }

#if SXM_USE_GMD
     }
#endif

    return rc;

}

/*******************************************************************************
*
* Function    : sxm_sxi_global_traffic_id
*
* Description : This function reports the traffic/weather city record for a given
*               market id.
*
*
* Parameters  : id -                    traffic/weather city market
*               out -                   traffic/weather city record. 
*
*
* Returns     : rc -                    SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/

int sxm_sxi_global_traffic_id(int id, SXMTraffic *out) {

    int rc;
    int i;

#if SXM_USE_GMD
    /* for WBMD GEN7.5, use the global data services */
    if(sxm_gmd_service_status() == SXM_SERVICE_OK) { 
        rc = sxm_gmd_traffic_id_extract(id,out);
   } else {
#endif

        if(out == NULL)
            rc = SXM_E_FAULT;
        else {
            /* Is the SXI service started ? */
            LOCK(update);
            if (status.service != SXM_SERVICE_OK)
                rc = SXM_E_STATE;
            /* Is the collection of the traffic/weather city table completed ? */
            /* Is the index within range ? */
            else if (u_coll != EXT_METADATA_IDLE && u_coll != EXT_METADATA_STOP_REQ)
                rc = SXM_E_BUSY;
            else {
                rc = SXM_E_NOENT;

                for (i = 0; i < ucount; i++) {
                    if (traffic[i].id == id) {
                        *out = traffic[i];
                        rc = SXM_E_OK;
                        break;
                    }
                }
            }
            UNLOCK(update);
        }

#if SXM_USE_GMD
    }
#endif

    return rc;
    
}

/*******************************************************************************
*
* Function    : sxm_sxi_global_traffic_is_valid_market_id
*
* Description : This function reports validated broadcast market id for traffic/weather.
*
*
* Parameters  : id -                    broadcast market id
*
*
* Returns     : rc -                    SXM_E_OK if valid, else SXM_E_NOENT
*
*******************************************************************************/

int sxm_sxi_global_traffic_is_valid_market_id(int id) {

    int rc;
    int i;

#if SXM_USE_GMD
    /* for WBMD GEN7.5, use the global data services */
    if(sxm_gmd_service_status() == SXM_SERVICE_OK) { 
        rc = sxm_gmd_traffic_is_valid_market_id(id);
    } else {
#endif

        /* Is the SXI service started ? */
        LOCK(update);
        if (status.service != SXM_SERVICE_OK)
            rc = SXM_E_STATE;
        /* Is the collection of the traffic/weather city table completed ? */
        else if (u_coll != EXT_METADATA_IDLE && u_coll != EXT_METADATA_STOP_REQ)
            rc = SXM_E_BUSY;
        else {
            rc = SXM_E_NOENT;

            for (i = 0; i < ucount; i++) {
                if (traffic[i].id == id) {
                    rc = SXM_E_OK;
                    break;
                }
            }
        }
        UNLOCK(update);

#if SXM_USE_GMD
    }
#endif

    return rc;
    
}

/*******************************************************************************
*
* Function    : sxm_sxi_global_traffic_version
*
* Description : This function reports the Traffic/Weather City table version 
*               number. 
*
*
* Parameters  : trafficver -            Traffic/Weather City table version number.
*
*
* Returns     : rc -                    SXM_E_OK for success, else requested data 
*                                       not available. 
*
*******************************************************************************/


int sxm_sxi_global_traffic_version(int *out) {

int rc;

#if SXM_USE_GMD
    /* for WBMD GEN7.5, use the global data services */
    if(sxm_gmd_service_status() == SXM_SERVICE_OK) { 
        rc = sxm_gmd_traffic_version_extract(out);
    } else {
#endif

        if (out == NULL)
            rc = SXM_E_FAULT;
        else {
            /* Is the SXI service started ? */
            LOCK(update);
            if (status.service != SXM_SERVICE_OK)
                rc = SXM_E_STATE;
            /* Is the collection of the Traffic/Weather City table completed ? */
            /* Is there a Traffic/Weather City version number available ? */
            else if (u_coll != EXT_METADATA_IDLE && u_coll != EXT_METADATA_STOP_REQ)
                rc = SXM_E_BUSY;
            else if (trafficver == 0xffff)
                rc = SXM_E_NOENT;
            else {
                *out = trafficver;
                rc = SXM_E_OK;
            }
            UNLOCK(update);
        }

#if SXM_USE_GMD
    }
#endif

    return rc;

}

/*******************************************************************************
*
* Function    : sxm_sxi_global_traffic_collect_status
*
* Description : This function is to inform the SXI layer that collection 
*               status of the traffic 
*
* Parameters  : out  -                traffic collection status 
*
*
* Returns     : rc - -                SXM_E_OK for success, else requested data 
*                                     not available. 
*
*
*******************************************************************************/

int sxm_sxi_global_traffic_collect_status(int *ret) {

    int rc;

    if (ret == NULL)
        rc = SXM_E_FAULT;
    else {
        /* for robustness, initialize traffic collection status */
        *ret = EXT_METADATA_IDLE;

#if SXM_USE_GMD
        /* for WBMD GEN7.5, use the global data services */
        if(sxm_gmd_service_status() == SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
        } else {
#endif

            /* Is the SXI service started ? */
            LOCK(update);
            if((root == NULL) || (status.service != SXM_SERVICE_OK))
                rc = SXM_E_STATE;
            else {
                /* collection status of traffic/weather */
                *ret = u_coll;
                rc = SXM_E_OK;
            }
            UNLOCK(update);

#if SXM_USE_GMD
        }
#endif
    }

    /* return code */
    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_global_traffic_collect_start
*
* Description : This function is to inform the SXI layer that collection 
*               of the traffic is started
*
*
* Parameters  : out  -                traffic collection status 
*
*
* Returns     : rc - -                SXM_E_OK for success, else requested data 
*                                     not available. 
*
*
*******************************************************************************/

int sxm_sxi_global_traffic_collect_start(int *ret) {

    int rc;

    if (ret == NULL)
        rc = SXM_E_FAULT;
    else {
        /* for robustness, initialize traffic collection status */
        *ret = EXT_METADATA_IDLE;

#if SXM_USE_GMD
        /* for WBMD GEN7.5, use the global data services */
        if(sxm_gmd_service_status() == SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
        } else {
#endif

            /* Is the SXI service started ? */
            LOCK(update);
            if((root == NULL) || (status.service != SXM_SERVICE_OK) || (u_coll != EXT_METADATA_START_REQ))
                rc = SXM_E_STATE;
            else {
                /*start collecting the traffic/weather table */
                u_coll_s(EXT_METADATA_COLLECTING);
                *ret = u_coll;
                rc = SXM_E_OK;
            }
            UNLOCK(update);

#if SXM_USE_GMD
        }
#endif

    }

    /* return code */
    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_global_traffic_collect_stop
*
* Description : This function is to inform the SXI layer that collection 
*               of the traffic/weather table is stopped
*
*
* Parameters  : out  -                traffic collection status 
*
*
* Returns     : rc - -                SXM_E_OK for success, else requested data 
*                                     not available. 
*
*
*******************************************************************************/

int sxm_sxi_global_traffic_collect_stop(int *ret) {

    int rc;

    if (ret == NULL)
        rc = SXM_E_FAULT;
    else {
        /* for robustness, initialize traffic collection status */
        *ret = EXT_METADATA_IDLE;

        /* Is the SXI service started ? */
        LOCK(update);
        if((root == NULL) || (status.service != SXM_SERVICE_OK) || (u_coll != EXT_METADATA_STOP_REQ))
            rc = SXM_E_STATE;
        else {
            /* stop collecting the traffic/weather table  */
            u_coll_s(EXT_METADATA_IDLE);
            *ret = u_coll;
            rc = SXM_E_OK;
        }
        UNLOCK(update);
    }

    /* return code */
    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_global_chan_ext_metadata_version
*
* Description : This table reports back the channel extended metadata version 
*
*
* Parameters  : out  -                
*
*
* Returns     : rc - -                SXM_E_OK for success, else requested data 
*                                     not available. 
*
*
*******************************************************************************/

int sxm_sxi_global_chan_ext_metadata_version(int *out) {

    int rc;

    if (out == NULL)
        rc = SXM_E_FAULT;
    else {
        /* Is the SXI service started ? */
        LOCK(update);
        if (status.service != SXM_SERVICE_OK)
            rc = SXM_E_STATE;
        /* Is the collection of the channel metadata completed ? */
        else if (ch_coll != EXT_METADATA_IDLE && ch_coll != EXT_METADATA_STOP_REQ)
            rc = SXM_E_BUSY;
        else if (chanver == 0xffff)
            rc = SXM_E_NOENT;
        else {
            /* YES - collection is done and version number is available */
            *out = chanver;
            rc = SXM_E_OK;
        }
        UNLOCK(update);
    }

    /* return code */
    return rc;
    
}

/*******************************************************************************
*
* Function    : sxm_sxi_global_chan_ext_metadata_collect_status
*
* Description : This function is to inform the SXI layer that collection 
*               of the channel extended metadata is started
*
*
* Parameters  : out  -                channel collection status
*
*
* Returns     : rc - -                SXM_E_OK for success, else requested data 
*                                     not available. 
*
*
*******************************************************************************/

int sxm_sxi_global_chan_ext_metadata_collect_status(int *ret) {

    int rc;

    if (ret == NULL)
        rc = SXM_E_FAULT;
    else {
        /* for robustness, initialize channel extended metadata collection status */
        *ret = EXT_METADATA_IDLE;

        /* Is the SXI service started ? */
        LOCK(update);
        if((root == NULL) || (status.service != SXM_SERVICE_OK))
            rc = SXM_E_STATE;
        else {
            /* collecting the extended channel metadata */
            *ret = ch_coll;
            rc = SXM_E_OK;
        }
        UNLOCK(update);
    }

    /* return code */
    return rc;
}


/*******************************************************************************
*
* Function    : sxm_sxi_global_chan_ext_metadata_collect_start
*
* Description : This function is to inform the SXI layer that collection 
*               of the channel extended metadata is started
*
*
* Parameters  : out  -                channel collection status
*
*
* Returns     : rc - -                SXM_E_OK for success, else requested data 
*                                     not available. 
*
*
*******************************************************************************/

int sxm_sxi_global_chan_ext_metadata_collect_start(int *ret) {

    int rc;

    if (ret == NULL)
        rc = SXM_E_FAULT;
    else {
        /* for robustness, initialize channel extended metadata collection status */
        *ret = EXT_METADATA_IDLE;

        /* Is the SXI service started ? */
        LOCK(update);
        if((root == NULL) || (status.service != SXM_SERVICE_OK) || (ch_coll != EXT_METADATA_START_REQ))
            rc = SXM_E_STATE;
        else {
            /* collecting the extended channel metadata */
            ch_coll_s(EXT_METADATA_COLLECTING);
            ch_meta_collect_timeout = CH_META_COLLECT_TIMEOUT_INIT;
            *ret = ch_coll;
            rc = SXM_E_OK;
        }
        UNLOCK(update);
    }

    /* return code */
    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_global_chan_ext_metadata_collect_stop
*
* Description : This function is to inform the SXI layer that collection 
*               of the channel extended metadata is stopped
*
*
* Parameters  : out  -                channel collection status
*
*
* Returns     : rc - -                SXM_E_OK for success, else requested data 
*                                     not available. 
*
*
*******************************************************************************/

int sxm_sxi_global_chan_ext_metadata_collect_stop(int *ret) {

    int rc;

    if (ret == NULL)
        rc = SXM_E_FAULT;
    else {
        /* for robustness, initialize channel extended metadata collection status */
        *ret = EXT_METADATA_IDLE;

        /* Is the SXI service started ? */
        LOCK(update);
        if((root == NULL) || (status.service != SXM_SERVICE_OK) || (ch_coll != EXT_METADATA_STOP_REQ))
            rc = SXM_E_STATE;
        else {
            /* collecting the extended channel metadata */
            ch_coll_s(EXT_METADATA_IDLE);
            *ret = ch_coll;
            rc = SXM_E_OK;
        }
        UNLOCK(update);
    }

    /* return code */
    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_sid_to_chno
*
* Description : This function reports back a channel number for a given sid
*
*
* Parameters  : sid -                    service identifier. 
*
*
* Returns     : channel -                channel number for a given SID. 
*
*******************************************************************************/

ushort sxm_sxi_sid_to_chno(ushort sid) {

    /* Is the SID within range ? */
    if  (sid > SXI_SP_MAX_SID)
        /* SID not in valid range */
        return 0;

    /* Is the SID available ? */
    if  (channel[sid].valid & BIT(0))
        /* YES - return the channel number for the given SID */
        return channel[sid].cb.id;

    return 0;
    
}

/*******************************************************************************
*
* Function    : sxm_sxi_chno_to_sid
*
* Description : This function reports back a SID for a given channel number
*
*
* Parameters  : channel -                   channel number
*
*
* Returns     : sid -                       service identifier
*
*******************************************************************************/

ushort sxm_sxi_chno_to_sid(ushort chno) {

    ushort sid;

    /* Is the channel number within range ? */
    if  (chno == 0 || chno > SXI_SP_MAX_CHANID)
        /* channel number not within range */
        return 0;

    /* search for the SID for the given channel number */
    for  (sid = 1; sid <= SXI_SP_MAX_SID; sid++)
        
        /* Is the SID available ? */
        /* does it match the channel number ? */
        if  ((channel[sid].valid & BIT(0)) && channel[sid].cb.id == chno)
            /* return the SID */
            return sid;

    return 0;
    
}

/*******************************************************************************
*
* Function    : sxm_sxi_get_pid
*
* Description : This function reports the decdoder PID (program identifier) for a given SID. 
*
*
* Parameters  : sid -                   service identifier. 
*               out -                   PID or program identifier 
*
*
* Returns     : None. 
*
*******************************************************************************/

int sxm_sxi_get_pid(ushort sid, SXMPid *out) {

    /* safety check for NULL pointer */
    if  (out == NULL)
        return SXM_E_FAULT;

    /* Is the sid valid ? */
    if  (sid == 0 || sid > SXI_SP_MAX_SID)
        return SXM_E_INVAL;

    /* Is the SID (channel is valid) available ? */
    if  (!(channel[sid].valid & BIT(1)))
        return SXM_E_NOENT;

    /* get the encoded PID (program identifier) and decode it */
    return sxm_decode_pid(channel[sid].p.pid, out);
}

/*******************************************************************************
*
* Function    : sxm_sxi_make_pid
*
* Description : This function reencoders the PID from it subcomponent 
*
*
* Parameters  : out -                   Program identifier. 
*
*
* Returns     : status -                SXM_E_OK for success, else requested data 
*                                       not available.
*
*******************************************************************************/

int sxm_sxi_make_pid(SXMPid *out) {

    int rc = SXM_E_OK;

    /* safety check for NULL pointer */
    if  (out == NULL)
        return SXM_E_FAULT;

    /* initialize the pid */
    out->pid = 0U;

    /* bit 31: add the toggle bit */
    out->pid = (uint)(out->toggle << 31U);

    /*************************/
    /* MUSIC PID             */
    /*************************/
    if  (out->type == SXM_PID_MUSIC) {

        /* SPORT PID */
         /* PID bit 30 and bit 29 determines the PID type 
          bit30  bit 29
          0      X       Music 
          1      0       Sports 
          1      1       Other */
          /* already initialize to zero above */

        out->pid |= (out->data.music.subtype & 63U) << 24U;
        out->pid |= (out->data.music.songid & 0xffffffU);
    } 

    /*************************/
    /* SPORT PID             */
    /*************************/
    else if  (out->type == SXM_PID_SPORTS) {

        /* SPORT PID */
        /* PID bit 30 and bit 29 determines the PID type 
         bit30  bit 29
         0      X       Music 
         1      0       Sports 
         1      1       Other */
         out->pid |= 2U << 29U;

        /* SXI_TMI_SPORT_LEAGUE_BROADCAST_ID */
        /* bit 28 to bit 22 is the league ID */
        out->pid |= (out->data.sports.league & 127U) << 22U;

        /* SXI_TMI_SPORTS_BROADCAST_BIAS */
        /* bit 21 to 20 2-bit broadcast flag */
        out->pid |= (out->data.sports.bflag & 3U) << 20U;

        /* SXI_TMI_SPORT_TEAM_BROADCAST_ID */
        /* bit 19 to bit 10 is AWAY sports team ID */
        out->pid |= (out->data.sports.away & 1023U) << 10U;

       /* SXI_TMI_SPORT_TEAM_BROADCAST_ID */
       /* bit 9 to bit 0 is HOME sports team ID */
        out->pid |= out->data.sports.home & 1023U;
    } 

    /*************************/
    /* TRAFFIC PID           */
    /*************************/
    else if  (out->type == SXM_PID_TRAFFIC) {

        /* TRAFFIC PID (traffic is part of OTHER) */
        /* PID bit 30 and bit 29 determines the PID type 
         bit30  bit 29
         0      X       Music 
         1      0       Sports 
         1      1       Other */
        out->pid |= 3<<29;

        /* SXI_TMI_TRAFFIC_CITY_ID */
        /* bit 6 to bit 0 (lower 7 bits) */
        out->pid |= out->data.traffic.id & 127;
    }

    /*************************/
    /* OTHER PID             */
    /*************************/
    else if  (out->type == SXM_PID_OTHER) {

        /* OTHER PID */
        /* PID bit 30 and bit 29 determines the PID type 
         bit30  bit 29
         0      X       Music 
         1      0       Sports 
         1      1       Other */
        out->pid = 3U << 29U;

        /* add the type and subtype field for the other PID format */
        out->pid |= (out->data.other.type & 15U) << 25U;
        out->pid |= (out->data.other.subtype & 15U) << 21U;

        /* add the PID value */
        out->pid |= out->data.other.id & 0x1fffffU;
    }
    /*************************/
    /* INVALID TYPE          */
    /*************************/
    else {
        rc = SXM_E_INVAL;
    }
    
    return rc;
    
}

int sxm_sxi_parse_scan_available_items(byte * b, int pl, SXMScanItems * out)
{
    SXMByteBuff bparse, *bp;

    bp = sxm_bytebuff_init(&bparse, b, pl, SXI_IND_STATUS_CODE_OFFSET);

    if (b1() != IC_NOMINAL || b1() != SXI_MONITOR_SCAN_AVAILABLE_ITEMS)
        return SXM_E_NOENT;

    out->reserved = b1();       /* reserved byte */
    out->unplaytrack = b2();    /* number of available scan items that have not been marked as listened */
    out->unscantrack = b2();    /* number of available scan items not previously scanned */

    return sxm_bytebuff_state(bp) == SXM_BYTEBUFF_STATE_OK ? SXM_E_OK : SXM_E_CORRUPT;
}

int sxm_sxi_parse_disp_advisory_ind(byte * b, int pl, SXMDisplay * out)
{
    SXMByteBuff bparse, *bp;

    bp = sxm_bytebuff_init(&bparse, b, pl, SXI_IND_STATUS_CODE_OFFSET);

    memset(out, 0, sizeof(*out));

    out->code = b1();           /* indication code */
    out->valid = b1();          /* data validity */
    if  (out->valid)
    {
        out->id = b2();         /* channel number */
        bstring(out->names);    /* channel name short format */
        bstring(out->namem);    /* channel name medium format */
        bstring(out->namel);    /* channel name long format */
    }

    return sxm_bytebuff_state(bp) == SXM_BYTEBUFF_STATE_OK ? SXM_E_OK : SXM_E_CORRUPT;
}

int sxm_sxi_parse_chan_select_ind(byte * b, int pl, AudioTune * out)
{
    SXMByteBuff bparse, *bp;

    bp = sxm_bytebuff_init(&bparse, b, pl, SXI_IND_STATUS_CODE_OFFSET);

    out->code = b1();           /* indication code */
    out->cb.id = b2();          /* channel number */
    out->sid = b2();            /* service identifier */

    /* range check for SID, Is SID greater the max number of SID supported ? */
    if (out->sid > SXI_SP_MAX_SID)
        return SXM_E_CORRUPT;

    out->cb.catid = b1();       /* network category identifier */
    out->cb.refcat = b1();      /* reference category identifier */
    out->p.pid = b4();          /* program identifier */
    out->cb.attr = b1();        /* attributes of the channel and content */
    out->cb.rr = b1();          /* recording restriction flags */

    /* Save the channel metadata and pad metadata (channel name, artist name, song title,...,etc) */
    update_channel(&out->cb, &out->ce, &out->p, bp);

    out->secid = sxm_bytebuff_size(bp) >= 2 ? b2() : 0;         /* secondary id, if present */

    /* updating the the channel extended metadata (SXMChannelExt) */
    /* did the channel selection indication report any extended channel metadata ? */
    if ((out->code == IC_NOMINAL) && (out->ce.valid == NO_EXT_CHANNEL_METADATA)) {
        LOCK(update);
        if (ce_metadata != NULL) {
            out->ce = ce_metadata[out->sid].ce;
        }
        UNLOCK(update);
    }

    return sxm_bytebuff_state(bp) == SXM_BYTEBUFF_STATE_OK ? SXM_E_OK : SXM_E_CORRUPT;
}

int sxm_sxi_parse_chan_info_ind(byte * b, int pl, ChanInfoInd * out)
{
    SXMByteBuff bparse, *bp;

    bp = sxm_bytebuff_init(&bparse, b, pl, SXI_IND_STATUS_CODE_OFFSET);

    memset(out, 0, sizeof(*out));

    out->code = b1();           /* indication code */
    out->id = b2();             /* channel number */
    out->sid = b2();            /* service identifier */

    /* range check for SID, Is SID greater the max number of SID supported ? */
    if  (out->sid > SXI_SP_MAX_SID)
        return SXM_E_CORRUPT;

    if (out->code != IC_DELETE) {
        out->attr = b1();       /* attributes of the channel and content */
        out->rr = b1();         /* recording restriction flags */
        out->catid = b1();      /* network category identifier */
        bstring(out->names);    /* channel name short format */
        bstring(out->namem);    /* channel name medium format */
        bstring(out->namel);    /* channel name long format */
    }

    return sxm_bytebuff_state(bp) == SXM_BYTEBUFF_STATE_OK ? SXM_E_OK : SXM_E_CORRUPT;
}

int sxm_sxi_parse_metadata_ind(byte * b, int pl, MetadataInd * out)
{
    SXMByteBuff bparse, *bp;
    byte mc;

    bp = sxm_bytebuff_init(&bparse, b, pl, SXI_IND_PAYLOAD_OFFSET);

    out->id = b2();             /* channel number */
    out->sid = b2();            /* service identifier */

    /* range check for SID, Is SID greater the max number of SID supported ? */
    if  (out->sid > SXI_SP_MAX_SID)
        return SXM_E_CORRUPT;

    /* Clear extended track metadata */
    update_track_meta_init(&out->p.m);

    out->p.pid = b4();          /* program identifier */
    out->p.rr = b1();           /* recording restriction */
    bstring(out->p.artistb);    /* basic artist name */
    bstring(out->p.songb);      /* basic song title */
    bstring(out->p.artiste);    /* extended artist name */
    bstring(out->p.songe);      /* extended song title */

    bstring(out->p.m.content);  /* content information */
    if (0 != out->p.m.content[0]) {
        BITSET(out->p.m.valid, CONTENT_INFO_VALID_BIT);
    }

    /* Is there extended track metadata ? */
    if  ((mc = b1()) > 0)
        update_track_meta(&out->p.m, mc, bp);   /* track metadata */

    return sxm_bytebuff_state(bp) == SXM_BYTEBUFF_STATE_OK ? SXM_E_OK : SXM_E_CORRUPT;
}

int sxm_sxi_parse_la_metadata_ind(byte * b, int pl, LAMetadataInd * out)
{
    SXMByteBuff bparse, *bp;
    byte mc;

    bp = sxm_bytebuff_init(&bparse, b, pl, SXI_IND_PAYLOAD_OFFSET);

    out->id = b2();             /* channel number */
    out->sid = b2();            /* service identifier */

    /* range check for SID, Is SID greater the max number of SID supported ? */
    if  (out->sid > SXI_SP_MAX_SID)
        return SXM_E_CORRUPT;

    /* Clear extended track metadata */
    update_track_meta_init(&out->l.m);

    out->l.pid = b4();          /* program identifier */

    /* Is there extended track metadata ? */
    if  ((mc = b1()) > 0)
        update_track_meta(&out->l.m, mc, bp);   /* track metadata */

    return sxm_bytebuff_state(bp) == SXM_BYTEBUFF_STATE_OK ? SXM_E_OK : SXM_E_CORRUPT;
}

int sxm_sxi_parse_ir_playback_info_ind(byte * b, int pl, IRPlaybackInfoInd * out)
{
    SXMByteBuff bparse, *bp;

    bp = sxm_bytebuff_init(&bparse, b, pl, SXI_IND_STATUS_CODE_OFFSET);

    out->code = b1();           /* indication code */
    out->r.state = b1();        /* playback state */
    out->r.position = b1();     /* playback position */
    out->r.id = b2();           /* playback id */
    out->r.duration = b2();     /* duration of the currently playing track in seconds */
    out->r.times = b2();        /* time elapsed in seconds */
    out->r.tracks = b2();       /* number of tracks remaining in the audio buffer */
    out->r.timer = b2();        /* total number of seconds of stored content remaining in the audio buffer */
    out->r.timeb = b2();        /* total number of seconds of stored content prior to the current play point */

    return sxm_bytebuff_state(bp) == SXM_BYTEBUFF_STATE_OK ? SXM_E_OK : SXM_E_CORRUPT;
}

int sxm_sxi_parse_ir_playback_metadata_ind(byte * b, int pl, IRPlaybackMetadataInd * out)
{
    SXMByteBuff bparse, *bp;

    bp = sxm_bytebuff_init(&bparse, b, pl, SXI_IND_STATUS_CODE_OFFSET);

    memset(out, 0, sizeof(*out));

    out->code = b1();           /* indication code */
    out->is.status = b1();      /* content status */
    out->is.id = b2();          /* playback id */
    out->cb.id = b2();          /* channel number */
    out->p.pid = b4();          /* program identifier */
    out->cb.catid = b1();       /* category identifier */

    /* update the channel name, artist name, song title,... */
    update_channel(&out->cb, &out->ce, &out->p, bp);

    out->sid = b2();            /* sid */

    /* updated the extended channel metadata structure (SXMChannelExt) */
    if(out->ce.valid == NO_EXT_CHANNEL_METADATA && 0 != out->sid) {
        LOCK(update);
        if (ce_metadata != NULL) {
            out->ce = ce_metadata[out->sid].ce;
        }
        UNLOCK(update);
    }

    return sxm_bytebuff_state(bp) == SXM_BYTEBUFF_STATE_OK ? SXM_E_OK : SXM_E_CORRUPT;
}

int sxm_sxi_parse_ir_record_info_ind(byte * b, int pl, IRRecordInfoInd * out)
{
    SXMByteBuff bparse, *bp;

    bp = sxm_bytebuff_init(&bparse, b, pl, SXI_IND_STATUS_CODE_OFFSET);

    out->code = b1();           /* indication code */
    out->ri.state = b1();       /* the record state of the audio stream */
    out->ri.buffer = b1();      /* portion of the recording buffer for this audio stream currently in use */
    out->ri.newest_id = b2();   /* playback id of the newest track stored in the IR buffer */
    out->ri.oldest_id = b2();   /* playback id of the oldest track stored in the IR buffer */
    out->ri.newest_dur = b2();  /* duration in seconds of the newest track stored in the IR buffer */
    out->ri.oldest_dur = b2();  /* duration in seconds of the oldest track stored in the IR buffer */

    return sxm_bytebuff_state(bp) == SXM_BYTEBUFF_STATE_OK ? SXM_E_OK : SXM_E_CORRUPT;
}

int sxm_sxi_parse_ir_record_metadata_ind(byte * b, int pl, IRRecordMetadataInd * out)
{
    SXMByteBuff bparse, *bp;
    ushort sid;

    bp = sxm_bytebuff_init(&bparse, b, pl, SXI_IND_STATUS_CODE_OFFSET);

    out->code = b1();           /* indication code */
    out->is.status = b1();      /* content status */
    out->is.id = b2();          /* playback id */
    out->d.duration = b2();     /* duration of the track in seconds */
    out->cb.id = b2();          /* channel number */
    out->p.pid = b4();          /* program identifier */
    out->cb.catid = b1();       /* category identifier */

    /* update the channel name, artist name, song title,... */
    update_channel(&out->cb, &out->ce, &out->p, bp);

    /* updated the extended channel metadata structure (SXMChannelExt) */
    /* Is there extended channel metadata information in IR Record Metadata Indication ? */
    if(out->ce.valid == NO_EXT_CHANNEL_METADATA && 0 != (sid = sxm_sxi_chno_to_sid(out->cb.id))) {
        LOCK(update);
        if (ce_metadata != NULL) {
            out->ce = ce_metadata[sid].ce;
        }
        UNLOCK(update);
    }

    return sxm_bytebuff_state(bp) == SXM_BYTEBUFF_STATE_OK ? SXM_E_OK : SXM_E_CORRUPT;
}

int sxm_sxi_parse_bulletin_status_ind(byte * b, int pl, BulletinStatusInd * out)
{
    SXMByteBuff bparse, *bp;

    bp = sxm_bytebuff_init(&bparse, b, pl, SXI_IND_STATUS_CODE_OFFSET);

    out->code = b1();           /* indication code */
    out->bs.type= b1();         /* bulletin type (Traffic/Weather Now) */
    out->bs.eventid = b2();     /* bulletin event id */
    out->bs.paraml= b2();       /* bulletin paraml, for Traffic/Weather Now - Traffic/Weather Market ID */
    out->bs.status= b1();       /* status of the bulletin */

    return sxm_bytebuff_state(bp) == SXM_BYTEBUFF_STATE_OK ? SXM_E_OK : SXM_E_CORRUPT;
}

int sxm_sxi_parse_flash_ind(byte * b, int pl, FlashInd * out)
{
    SXMByteBuff bparse, *bp;

    bp = sxm_bytebuff_init(&bparse, b, pl, SXI_IND_STATUS_CODE_OFFSET);

    out->code = b1();           /* indication code */
    out->fs.channel = b2();     /* channel number */
    out->fs.sid = b2();         /* service identifier */
    out->fs.pid = b4();         /* program identifier */
    out->fs.chattr = b1();      /* channel attributes */
    out->fs.type = b1();        /* type of flash event */
    out->fs.status = b1();      /* flash event status */
    out->fs.eventid = b2();     /* flash event id */
    out->fs.eventdata = b4();   /* flash event data */
    bstring(out->fs.names);     /* channel name short format */
    bstring(out->fs.namem);     /* channel name medium format */
    bstring(out->fs.namel);     /* channel name long format */

    return sxm_bytebuff_state(bp) == SXM_BYTEBUFF_STATE_OK ? SXM_E_OK : SXM_E_CORRUPT;
}

int sxm_sxi_parse_audio_request_ind(byte * b, int pl, AudioRequestInd * out)
{
    SXMByteBuff bparse, *bp;

    bp = sxm_bytebuff_init(&bparse, b, pl, SXI_IND_STATUS_CODE_OFFSET);

    out->rbi = b4();            /* index to the next byte of audio that needs to be provided by the host */

    return sxm_bytebuff_state(bp) == SXM_BYTEBUFF_STATE_OK ? SXM_E_OK : SXM_E_CORRUPT;
}

/*******************************************************************************
*
* Function    : sxm_sxi_parse_seek_ind
*
* Description : This function parses the SeekInd message.
*
*
* Parameters  : b -     Buffer holding the SXI indication message.
*               pl -    Size of the SXI indication message.
*               out -   Where the parsed data is put to
*
* Returns     : SXM_E_OK or a erro code.
*
*******************************************************************************/

int sxm_sxi_parse_seek_ind(byte *b, int pl, SXMSeek * out) {

    SXMByteBuff bparse, *bp;
    uint mc;

    /* lets initialize the extended track metadata */
    update_track_meta_init(&out->m);

    bp = sxm_bytebuff_init(&bparse, b, pl, SXI_IND_STATUS_CODE_OFFSET);

    out->is_end = (b1() == IC_SEEK_END) ? TRUE : FALSE;         /* flags based on indication code */
    out->channel = b2();        /* channel number */
    out->sid = b2();            /* service identifier */
    out->chattr = b1();         /* channel attributes */
    out->pid = b4();            /* program identifier */
    out->id = b1();             /* seek monitor id */
    out->tmi = b2();            /* matched TMI */

    if  (out->tmi == SXI_TMI_SPORT_LEAGUE_BROADCAST_ID || out->tmi == SXI_TMI_TRAFFIC_CITY_ID)
        out->matched = b1();    /* matched value (8-bit) */
    else
        out->matched = b4();    /* matched value (32-bit) */

    /* Is there extended track metadata ? */
    if  ((mc = b1()) > 0)
        update_track_meta(&out->m, (ushort)mc, bp);

    return sxm_bytebuff_state(bp) == SXM_BYTEBUFF_STATE_OK ? SXM_E_OK : SXM_E_CORRUPT;
}

/*******************************************************************************
*
* Function    : sxm_sxi_parse_content_buffer
*
* Description : This function parses the Content Buffered Indication message.
*
*
* Parameters  : b -     Buffer holding the SXI indication message.
*               pl -    Size of the SXI indication message.
*               out -   Where the parsed data is put to
*
* Returns     : SXM_E_OK or a error code.
*
*******************************************************************************/

int sxm_sxi_parse_content_buffer(byte *b, int pl, SXMContentBuf *out) {

    SXMByteBuff bparse, *bp;
    int i;

    /* lets skip over the SXI message opcode (2 bytes), transaction ID (1 byte), and 
     status code (1 byte) and start parsing the indication payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI_IND_PAYLOAD_OFFSET);

    /* Skip channel Number */
    b2();

    /* SID */
    out->sid = b2();

    /* Save the PID or program identifier count */
    out->programIDCnt = b1();

    /* safety check on count */
    if(out->programIDCnt > SXI_BUFFERED_CONTENT_MAX_PIDS_PER_CHANNEL) {
        out->programIDCnt = SXI_BUFFERED_CONTENT_MAX_PIDS_PER_CHANNEL;
    }

    /* Save the PID or program identifier values */
    for (i = 0; i < out->programIDCnt; ++i) {
        out->pidList[i] = b4();
    }

    return sxm_bytebuff_state(bp) == SXM_BYTEBUFF_STATE_OK ? SXM_E_OK : SXM_E_CORRUPT;
}

/*******************************************************************************
*
* Function    : sxm_sxi_update_smon_invalidate
*
* Description : Invalidate status monitor mas in accordance with the provided mask
*
*
* Parameters  : StatusListCnt - number of items inside the StatusMonitorItem
*               StatusMonitorItem - status monitors
*
*
* Returns     : SXM_E_OK - Success
*******************************************************************************/
int sxm_sxi_update_smon_invalidate(int StatusListCnt, byte *StatusMonitorItem) {
    int idx = 0;
    for (idx = 0; idx < StatusListCnt; ++idx) {
        switch (StatusMonitorItem[idx]) {
            case SXI_MONITOR_SIGNAL_STATUS:
                sxm_signal.valid &= (byte)((~(BIT(SIGNAL_STATUS_BARS_ANTENNA_VALID_BIT))) & 0xFF);
                break;

            case SXI_MONITOR_ANTENNA_AIMING:
                sxm_signal.valid &= (byte)((~(BIT(ANTENNA_AIMING_VALID_BIT))) & 0xFF);
                break;

            case SXI_MONITOR_DECODER_BITRATE:
                sxm_signal.valid &= (byte)((~(BIT(DECODER_BITRATE_VALID_BIT))) & 0xFF);
                break;

            case SXI_MONITOR_SIGNAL:
                sxm_signal.valid &= (byte)((~(BIT(SIGNAL_QUALITY_VALID_BIT))) & 0xFF);
                break;

            case SXI_MONITOR_OVERLAY_SIGNAL:
                sxm_signal.valid &= (byte)((~(BIT(OVERLAY_SIGNAL_QUALITY_VALID_BIT))) & 0xFF);
                break;

            case SXI_MONITOR_AUDIO_PRESENCE:
                sxm_signal.valid &= (byte)((~(BIT(AUDIO_PRESENCE_VALID_BIT))) & 0xFF);
                break;

            case SXI_MONITOR_GPS_DATA:
                dvalid &= (uint)~BIT(4);
                break;

            case SXI_MONITOR_LINK_INFO:
                dvalid &= (uint)~BIT(5);
                break;

            case SXI_MONITOR_SCAN_AVAILABLE_ITEMS:
                dvalid &= (uint)~BIT(14);
                break;

            case SXI_MONITOR_DECODER_STATUS:
                evalid &= (uint)~BIT(3);
                break;

            case SXI_MONITOR_SIGNAL_OFFSETS:
                evalid &= (uint)~BIT(5);
                break;

            case SXI_MONITOR_OVERLAY_PIPE_CONFIGURATION:
                evalid &= (uint)~BIT(6);
                break;

            case SXI_MONITOR_DATA_LAYER_STATUS:
                evalid &= (uint)~BIT(1);
                break;

            case SXI_MONITOR_MODULE_QUEUE_STATUS:
                evalid &= (uint)~BIT(8);
                break;

            case SXI_MONITOR_MFC_ONE_COUNTER:
                evalid &= (uint)~BIT(4);
                break;

            case SXI_MONITOR_AUDIO_DECODER_STATUS:
                evalid &= (uint)~BIT(0);
                break;

            case SXI_MONITOR_UPC_VALUES:
                evalid &= (uint)~BIT(9);
                break;

            case SXI_MONITOR_EXTENDED_SIGNAL_QUALITY:
                evalid &= (uint)~BIT(7);
                break;

            case SXI_MONITOR_OVERLAY_SIGNAL_QUALITY:
                evalid &= (uint)~BIT(7);
                break;
        }
    }
    return SXM_E_OK;
}

BOOL sxm_sxi_verify_audio_packet_params(byte audioBitRate, byte audioEncoderType) {

    BOOL rc = TRUE;

    switch (audioBitRate) {
        case SXI_AUDIO_BITRATE_8:
        case SXI_AUDIO_BITRATE_10:
        case SXI_AUDIO_BITRATE_12:
        case SXI_AUDIO_BITRATE_20:
        case SXI_AUDIO_BITRATE_22:
        case SXI_AUDIO_BITRATE_24:
        case SXI_AUDIO_BITRATE_32:
            break;
        default:
            rc = FALSE;
            break;
    }

    switch (audioEncoderType) {
        case SXI_AUDIO_ENCODER_USAC:
            break;
        default:
            rc = FALSE;
            break;
    }

    return rc;
}

#endif /* !SXM_USE_GEN8 */
