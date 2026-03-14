/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
 * \file sxm_wbmd_protocol.c
 * \author Victor Abreu, David Franklin, Eugene Lopatukhin
 * \date 8/20/2013
 *
 * Implementation of the bitstream decoder for the WideBandMetadata Service.
 ********************************************************************************/

#include <sxm_build.h>

#if SXM_USE_WBMD

#define DEBUG_TAG "wbmd"
#define DEBUG_VAR ((gService != NULL) ? gService->ds.debug_level : (uint)-1)
#include "sxm_wbmd_internal.h"
#include "sxm_wbmd_act_internal.h"

#include <util/sxm_timers_incl.h>
#include "promopass/sxm_promo_internal.h"
#include "sxm_wbmd_cut_internal.h"

#if (SXM_USE_GEN8)
#include "sxm_sdk.h"
#include "sxm_audio8_mode_tracker_defs.h"
#include "sxm_audio8.h"
#include "sxm_sxi8.h"
#include "audio8/sxm_hla_audio8_incl.h"
#include "sxm_sf8_defs.h"
#else 
#include "sxi/sxm_sxi_internal.h"
#include "sxm_audio_mode_tracker_defs.h"
#include "audio/sxm_hla_audio_incl.h"
#endif

/* Special debug macros */
#define SXM_WBMD_LOG_AU_PACKET(_carId, _auSize) \
    DEBUG_PKT("Incoming AU (CARID: %u, Size: %u)", (_carId), (uint)(_auSize))

#ifdef SXM_DEBUG_PKT_METRICS
SXESDK_INTERNAL_API uint wbmd_packets = 0;
SXESDK_INTERNAL_API uint wbmd_bytes = 0;
#endif 

/** Service instance */
static wbmdService *gService = NULL;

/** Service activity flag */
static BOOL going = FALSE;
/** Mutex protection for service activity flag */
static SXMMutex_t smutex = SXM_PAL_MUTEX_INITIALIZER;
/** Sets the value of \p going w/ no locks */ 
#define SET_RUNNING_UNSAFE(_g) { going = (_g); }
/** Sets the value of \p going w/ locks */
#define SET_RUNNING(_g)   { LOCK(smutex); \
                            SET_RUNNING_UNSAFE(_g); \
                            UNLOCK(smutex); }
#define IS_RUNNING()      (going)

/** Utility structure for mRef searching */
typedef struct {
    union {
        UINT32 mRef; //!< mRef to be searched
        SXM_WBMD_DATA_ENTRY *entry; //!< Entry to be search
    } mCriteria; //!< Searching criteria
    BOOL bIsFound; //!< Result
} WBMD_LIST_SEARCH_ARG;

/** Utility structure for Action mRef searching */
typedef struct {
    union {
        UINT32 mRef; //!< mRef to be searched
        SXM_WBMD_ACT_DATA_ENTRY *entry; //!< Entry to be search
    } mCriteria; //!< Searching criteria
    BOOL bIsFound; //!< Result
} WBMD_ACT_LIST_SEARCH_ARG;

#if SXM_USE_WBMD_EXT_IP
typedef struct {
    union {
        /** unique identifier for this Entry, used to check for
            duplicate Entries */
        UINT32 sig;
    } mCriteria; //!< Searching criteria
    BOOL bIsFound; //!< Result
} WBMD_EXT_LIST_SEARCH_ARG;
#endif

/** structure for TuneMix mRef to add or remove */
typedef struct {
    /* if TRUE then mRef is added to the deep cache
       if FALSE then mRef is removed from the deep cache */
    BOOL bIsAdd;
    UINT32 mRef;
} WBMD_TM_LIST_SEARCH_ARG;

/** Mutex for protecting Data Cache operations **/
SXMMutex_t cacheMutex;

/** Cut Table Data Cache **/
SXM_WBMD_DATA_ENTRY_CACHE cutDataCache[WBMD_MAX_CACHE_ROWS];

/** Program Table Data Cache **/
SXM_WBMD_DATA_ENTRY_CACHE pgDataCache[WBMD_MAX_CACHE_ROWS];

/** Segment Table Data Cache **/
SXM_WBMD_DATA_ENTRY_CACHE segDataCache[WBMD_MAX_CACHE_ROWS];

/** Mutex for protecting Action Data Cache operations **/
SXMMutex_t actCacheMutex = SXM_PAL_MUTEX_INITIALIZER;

/** Action Table Data Cache **/
SXM_WBMD_ACT_DATA_ENTRY_CACHE actDataCache[WBMD_MAX_CACHE_ROWS];

#if SXM_USE_WBMD_EXT_IP
/** Mutex for protecting extended Data Cache operations **/
SXMMutex_t extCacheMutex;

/** Extended Cut Table Data Cache **/
SXM_WBMD_EXT_DATA_ENTRY_CACHE extCutDataCache[WBMD_EXT_MAX_CACHE_ROWS];

/** Extended Cut Table Data Cache **/
SXM_WBMD_EXT_DATA_ENTRY_CACHE extPgDataCache[WBMD_EXT_MAX_CACHE_ROWS];
#endif

/** Now Playing Cache **/
static SXM_NOW_PLAYING_TYPE cacheNowPlaying;
static SXMMutex_t data_mutex = SXM_PAL_MUTEX_INITIALIZER;



/** Used to track for which sids for deep cache storage (done only for startup condition) **/
UINT8 sidMapForDeepCacheStorage[(WBMD_MAX_CACHE_ROWS / 8)];

#if (!SXM_USE_GEN8)
/** \name mRef cache
 * @{
 */
/** Keeps the missed mRef indication while the services. */
static byte mref_ind_cache[SXI_MREF_IND_SIZE];
/** Keeps utilization if the \ref mref_ind_cache in bytes */
static UINT32 mref_ind_cache_size = 0U;
/** @} */
#endif

#if (SXM_USE_GEN8)
/** Keeps track if now playing dispatch was missed during service startup where service was not fully operational to process it. */
static BOOL nowPlayngNotQueuedOnServiceStart = FALSE;
#endif

static SXM_WBMD_ACT lastActionForSentTrigger;
static BOOL sxm_wbmd_is_action_trigger_needed(SXM_WBMD_ACT *pCurAction);


#if (SXM_USE_GEN8)
/* define list of SF SIDs, needed to save SF data to Deep Cache */
SXM_WBMD_SF_SID_LIST sidListSF;
/* When tuned to SID 0 this indicates whether or not the Cut data 
   containing the Radio ID has been sent or not . This prevents
   repeated callbacks. */
static BOOL bSendRadioID = FALSE;
#endif

/** Thread attributes */
static const SXMThreadAttrs_t gThreadAttrs = { WBMD_THREAD_NAME, 0U, 0U };

/* service thread */
static void sxm_wbmd_msg_thread(void *pData);
static void sxm_wbmd_do_deep_cache_cleanup(wbmdService *service);

#if SXM_USE_WBMD_EXT_IP
static void sxm_wbmd_do_ext_cache_cleanup(SXMTime_t extCacheEntryDurationTime);
#endif


static void sxm_deep_cache_cleanup_timer_expired(void*);

#if SXM_USE_WBMD_EXT_IP
static void sxm_ext_cache_cleanup_timer_expired(void*);
#endif
static void sxm_wbmd_deep_cache_remove(UINT32 mRef, WBMD_CACHE_SPECIFIER cacheType);

static INT32 sxm_cb_iterate_for_duplicate_buffered(SXMList *list, SXMListEntry *entry, ptr arg);

#if SXM_USE_WBMD_EXT_IP
static INT32 sxm_cb_ext_iterate_for_duplicate_buffered(SXMList *list, SXMListEntry *entry, ptr arg);
#endif

static INT32 sxm_cb_prune_shallow_list(SXMList *list, SXMListEntry *entry, ptr arg);
static INT32 sxm_cb_prune_deep_list(SXMList *list, SXMListEntry *entry, ptr arg);
static INT32 sxm_cb_prune_action_list(SXMList *list, SXMListEntry *entry, ptr arg);

#if SXM_USE_WBMD_EXT_IP
static INT32 sxm_cb_prune_ext_list(SXMList *list, SXMListEntry *entry, ptr arg);
#endif

static INT32 sxm_cb_releaser(SXMList *list, SXMListEntry *entry, ptr arg);
static INT32 sxe_cb_wbmd_mref_search(SXMList *list, SXMListEntry *entry, ptr arg);
static INT32 sxm_cb_remove_deep_list_mref(SXMList *list, SXMListEntry *entry, ptr arg);
static BOOL sxm_wbmd_update_mref_msg_cache(wbmdService *service, 
                                            UINT16 sid, 
                                            MREF_TYPE_SPECIFIER metaType, 
                                            UINT16 xMRef, 
                                            UINT32 mRefData, 
                                            SXM_WBMD_DATA_ENTRY_CACHE *cache, 
                                            CACHE_TYPE_SPECIFIER msgType);
static void sxm_wbmd_notify_audio_new_cache_entry(UINT32 mRef);

#if (SXM_USE_GEN8)
static BOOL sxm_wbmd_update_now_playing(wbmdService * service,
                                        SXM_NOW_PLAYING_TYPE *nowPlaying,
                                        UINT16 sid,
                                        MREF_TYPE_SPECIFIER metaType,
                                        UINT16 xMRef,
                                        SXM_WBMD_DATA_ENTRY_CACHE *pCache,
                                        BOOL *sendReq);
static void sxm_wbmd_process_now_playing_dispatch(wbmdService *service, SXMModuleNowPlayingDispatch * pMsg);
static void sxm_wbmd_process_mref_dispatch(wbmdService *service, SXMModuleMetadataReferenceDispatch * pMsg);
static void sxm_wbmd_process_la_mref_dispatch(wbmdService *service, SXMModuleLaMetadataReferenceDispatch * pMsg);
static void sxm_wbmd_parse_sequential_content(SXMModuleSequentialContentDispatch *seqContent);
static void sxm_wbmd_add_tm_content(TmCutInfo *item);
static void sxm_wbmd_remove_tm_content(TmCutInfo *item);
#else
static void sxm_wbmd_parse_lamref_ind(wbmdService *service, SXMByteBuff *bp);
static void sxm_wbmd_parse_mref_ind(wbmdService *service, SXMByteBuff *bp);
static INT32 sxe_cb_iterate_wbmd_buffered(SXMList *list, SXMListEntry *entry, ptr arg);
static void sxm_wbmd_parse_content_ind(SXMByteBuff *pByteData);
#endif

#define DATA_LOCK() sxm_mutex_lock(&(service->service_mutex))
#define DATA_UNLOCK() sxm_mutex_unlock(&(service->service_mutex))

/* read trigger cache data ephemeral bit */
#define GET_EPHEMERAL_BIT(_n) (cutDataCache[_n].mrefMsg[SXM_TRIGGER_CACHE].mRefData.mRefAssociation & SXM_MREF_EPHEMERAL_VALID)

/* determine if object found and not pending data */
#define IS_MREF_FOUND(_a, _b) (((_a) == TRUE) && ((_b) == FALSE))

/* determine if object is in the Deep Cache */
#define IS_ENTRY_IN_DEEP_CACHE(_a) (_a->cacheFlag == TRUE) || (_a->tmCacheCount > 0U)

#if _DEBUG
extern void sxm_cut_test_save_data(void);
#endif

extern UINT16 get_last_tune_sid(void);

/* read now playing cache data under mutex protection */
void now_playing_read(SXM_NOW_PLAYING_TYPE *pData) { 
    LOCK(data_mutex);
    *pData = cacheNowPlaying;
    UNLOCK(data_mutex);
}

/* write now playing cache data under mutex protection */
void now_playing_write(SXM_NOW_PLAYING_TYPE *pData) {
    LOCK(data_mutex);
    cacheNowPlaying = *pData;
    UNLOCK(data_mutex);
}

/*****************************************************************************//**
 *
 * \brief This function checks if sid is marked for deep cache storage.

 *
 * \param[in]  sid          Service identifier for which check is made.
 *
 * \retval TRUE sid marked for deep cache storage, FALSE otherwise.
 *
 ********************************************************************************/
static BOOL is_sid_marked_for_deep_cache_storage(UINT16 sid) {
    BOOL rc = FALSE;

    LOCK(data_mutex);
    /* check bit corresonding to sid */
    if (ISBITSET(sidMapForDeepCacheStorage[sid/8], sid%8)) {
        rc = TRUE;
    }
    UNLOCK(data_mutex);
    
    return rc;
}

/*****************************************************************************//**
 *
 * \brief This function marks/unmarks sid for deep cache storage.

 *
 * \param[in]  sid          Service identifier which to mark/unmark.
 *
 *
 *
 ********************************************************************************/
static void mark_sid_for_deep_cache_storage(UINT16 sid, BOOL setMark) {    
    LOCK(data_mutex);
    if (setMark) {
        /* set bit corresponding to sid */
        BITSET(sidMapForDeepCacheStorage[sid/8], sid%8);
    } else {
        /* clear bit corresponding to sid */
        BITCLR(sidMapForDeepCacheStorage[sid/8], sid%8);
    }
    UNLOCK(data_mutex);
}

/***********************************************************************************
 * This function initializes data for cut data cache 0 (for SID 0). The cut data 
 * field Artist is set to the Radio ID and the cut data is saved in the cache.
 * This allows SID 0 cut data to be read in the same way as any other SID.
 *
 * \retval SXM_E_OK        Radio ID saved to data cache.
 * \retval SXM_E_STATE     Service is not running
 * \retval SXM_E_FAULT     NULL pointer parameter
 * \retval SXM_E_NOMEM     No memory is available to save the entry.
 *
 ***********************************************************************************/
static INT32 sxm_wbmd_init_channel_0(void) {
    INT32 rc;
    SXM_WBMD_DATA_ENTRY radioIDData;
#if (SXM_USE_GEN8)
    SXMRadio radio;
#else
    SXMSubscription radio;
#endif

    memset(&radioIDData, 0, sizeof(radioIDData));
    /* Radio ID goes into Artist field */
#if (SXM_USE_GEN8)
    sxm_sxi_extract_radio(&radio);
    /* SXM_WBMD_CUT_ARTIST_SIZE is greater than RADIO_ID_SIZE_BYTES, so this is guaranteed to fit */
    strcpy(radioIDData.data.cutEntry.artist, (const char*)radio.radioIdString);
#else
    sxm_sxi_extract_subscription(&radio);
    memcpy(radioIDData.data.cutEntry.artist, radio.id, SXI_RADIOID_SIZE);
#endif
    /* assign an MRef value for the cut */
    radioIDData.mRef = SXM_WBMD_CHANNEL_0_CUT_MREF;
    /* set shallow cache age flag so the data will not be deleted */
    radioIDData.cacheAge = WBMD_DATA_SHALLOW_CACHE_DEPTH;
    /* MRef and Artist are the only valid fields for this cut */
    radioIDData.data.cutEntry.mRef = SXM_WBMD_CHANNEL_0_CUT_MREF;
    BITSET(radioIDData.data.cutEntry.valid, SXM_WBMD_CUT_MREF_VALID);
    BITSET(radioIDData.data.cutEntry.valid, SXM_WBMD_CUT_ARTIST_VALID);

    /* set the list entry */
    rc = sxm_wbmd_save_data_cache(cutDataCache, &radioIDData, FALSE, SHALLOW_CACHE);
    if (rc == SXM_E_OK) {
        /* set the MRef trigger cache */
        cutDataCache[0].mrefMsg[SXM_TRIGGER_CACHE].pending = FALSE;
        cutDataCache[0].mrefMsg[SXM_TRIGGER_CACHE].notifiedmRef = SXM_WBMD_CHANNEL_0_CUT_MREF;
        cutDataCache[0].mrefMsg[SXM_TRIGGER_CACHE].assocPGmRef = 0;
        cutDataCache[0].mrefMsg[SXM_TRIGGER_CACHE].assocSGmRef = 0;
        cutDataCache[0].mrefMsg[SXM_TRIGGER_CACHE].mRef = SXM_WBMD_CHANNEL_0_CUT_MREF;
        cutDataCache[0].mrefMsg[SXM_TRIGGER_CACHE].mRefData.mRefAssociation = SXM_MREF_ASSOC_LIVE_VALID_FLAG;
    }
    else if (rc == SXM_E_CACHE_DUP) {
        rc = SXM_E_OK;
    }

    return rc;
}

/************************************************************************
 *                                                                      *
 *            Collection Layer                                          *
 *            ================                                          *
 *                                                                      *
 ************************************************************************/

/***********************************************************************************
 * This function starts the decoding of a new wbmd packet of data.   
 * Start reading the Image Header, getting the Protocol Version Number 
 * (PVN) and Carousel ID (CARID). Based on the Carousel ID it then 
 * determines how to handle the image (Table Definition or Table Entry).
 *
 * \param  buff    Pointer to raw received data.
 * \param  pl      Indicates number of bytes in the packet.
 * \param  dsuser  Optional, not used here
 *
 ***********************************************************************************/
void sxm_wbmd_complete_au(void *buff, size_t pl, void *dsuser, ushort dsi, ushort dmi) {
    SXMBitBuff apkt;
    SXMBitBuff *pkt = &apkt;
    uint readValue;

    UNUSED_VAR(dsuser);
    UNUSED_VAR(dsi);
    UNUSED_VAR(dmi);

#ifdef SXM_DEBUG_PKT_METRICS
    wbmd_packets++;
    wbmd_bytes += (uint)pl;
#endif

        sxm_bitbuff_setup(pkt, (byte*)buff, (uint)(pl - CRC_BYTELEN));

        /* get the PVN and validate the version number, if it is invalid then exit */
        NEXT(readValue, SXM_WBMD_PVN_SIZE);
        if (readValue != SXM_WBMD_PVN) {
            ERROR_PKT("Unsupported PVN: %u != %u", readValue, SXM_WBMD_PVN);
        }
        /* validate the checksum for the AU, if invalid then this AU is bad, exit */
        else if (sxm_crc32_check(buff, (uint)pl, &readValue) == 0) {
            WARN_PKT("CRC Check failed. AU CRC: 0x%X", readValue);
    }
    else {
            const WbmdSourceBand band =
#if SXM_USE_WIDEBAND
#if SXM_USE_WBMD_EXT_IP
            (dsi == SXM_WBMD_DSI11) ? WBMD_BAND_LOW : ((dsi == SXM_WBMD_DSI540) ? WBMD_BAND_IP : WBMD_BAND_HIGH);
#else 
                (dsi == SXM_WBMD_DSI11) ? WBMD_BAND_LOW : WBMD_BAND_HIGH;
#endif 
#else
#if SXM_USE_WBMD_EXT_IP
            (dsi == SXM_WBMD_DSI540) ? WBMD_BAND_IP : WBMD_BAND_HIGH;
#else 
                WBMD_BAND_HIGH;
            UNUSED_VAR(dsi);
#endif 
#endif
            /* get the Carousel ID, validate then select the correct function to process the
               remainder of the AU based on the ID */
            NEXT(readValue, SXM_WBMD_CARID_SIZE);
        switch (readValue)
        {
                case SXM_WBMD_CAROUSEL_TABLE_DEF:
                    sxm_wbmd_handle_table_def(pkt, band);
                    break;
                case SXM_WBMD_CAROUSEL_TABLE_ENTRY:
                    sxm_wbmd_handle_table_entry(pkt, band);
                    break;
                case SXM_WBMD_CAROUSEL_ADDITIONAL_DATA_SERVICES:
                    sxm_wbmd_handle_additional_tables(pkt, band);
                    break;
                default:
#if SXM_USE_WBMD_EXT_IP
                    ERROR_PKT("Unsupported CARID %u, band %s",
                              readValue, ((band == WBMD_BAND_HIGH) ? "HIGH" : ((band == WBMD_BAND_IP) ? "IP" : "LOW")));
#else
                    ERROR_PKT("Unsupported CARID %u, band %s",
                              readValue, ((band == WBMD_BAND_HIGH) ? "HIGH" : "LOW"));
#endif
                    break;
            }
            SXM_WBMD_LOG_AU_PACKET(readValue, pl);
        }
    return;
}

/***********************************************************************************
 * This function decodes a new wbmd Table Definition packet of data.   
 * It examines the Table ID and determines which subservice to execute.
 *
 * \param  pkt    Pointer to a buffer containing raw received data.
 * \param  band   The data source stream
 *
 ***********************************************************************************/
void sxm_wbmd_handle_table_def(SXMBitBuff *pkt, WbmdSourceBand band) {
    WbmdTableIds tid;

    NEXT_TO(WbmdTableIds, tid, SXM_WBMD_TID_SIZE);

#if SXM_USE_WIDEBAND      
    /**************/
    /*  BAND LOW   */
    /**************/
    if (band == WBMD_BAND_LOW) {
        /* NOTE: The table def for phase 1 (1.5 LB) is taken only from the HIGH
         * band DSI while the protocol allows to have it
         * separately.
         */
        ERROR_PKT("Unexpected #%d from LOW band", (int)tid);
    } 
#endif  

    /**************/
    /*  BAND HIGH */
    /**************/
    if (band == WBMD_BAND_HIGH) {
        switch (tid) {
            case WBMD_VERSION_TABLE_ID:
                sxm_wbmd_ver_table_def_au(pkt);
                break;
            case WBMD_CAT_TABLE_ID:
                sxm_wbmd_cat_table_def_au(pkt);
                break;
            case WBMD_CAT_MEMBER_TABLE_ID:
#if SXM_USE_WBMD_EXT_IP
                /* When receiving the WBMD extended table, the normal category 
                            member table is replaced by the extended category member table and no processing 
                            of the normal category member table is needed. So skip over it */
               if(sxm_wbmd_get_ext_control() == SXM_SDK_DECODE_SAT_TABLES_ONLY) {
                    sxm_wbmd_cat_member_def_au(pkt);
               }
#else
                sxm_wbmd_cat_member_def_au(pkt);
#endif
                break;
            case WBMD_CH_TABLE_ID:
                sxm_wbmd_ch_table_def_au(pkt);
                break;
            case WBMD_CUT_METADATA_TABLE_ID:
                sxm_wbmd_cut_table_def_au(pkt, band);
                break;
            case WBMD_EVT_TABLE_ID:
                sxm_wbmd_evt_table_def_au(pkt);
                break;
            case WBMD_PROGRAM_TABLE_ID:
                sxm_wbmd_pg_table_def_au(pkt, band);
                break;
            case WBMD_SEG_TABLE_ID:
                sxm_wbmd_seg_table_def_au(pkt, band);
                break;
            case WBMD_ACTION_TABLE_ID:
                sxm_wbmd_act_table_def_au(pkt, band);
                break;
            case WBMD_FLASH_PAD_TABLE_ID:
                sxm_wbmd_flashpad_table_def_au(pkt, band);
                break;
            default:
                DEBUG_PKT("Unexpected WBMD Table BAND %d TABID %d", (int) band, (int)tid);
                break;
            }
        }


#if SXM_USE_WBMD_EXT_IP
    /**************/
    /*  BAND IP       */
    /**************/
    /****************************************************************/
    /* KIND OF IMPORTANT                                                                             */
    /* THiS BAND IS ONLY ENABLED WHEN CONFIGURATION IS SET TO              */
    /* SXM_SDK_DECODE_SAT_AND_IP_TABLES                                              */
    /****************************************************************/
    if((band == WBMD_BAND_IP) && (sxm_wbmd_get_ext_control() == SXM_SDK_DECODE_SAT_AND_IP_TABLES)) {
        switch (tid) {
            case WBMD_EXT_VERSION_TABLE_ID:
                sxm_wbmd_ext_ver_table_def_au(pkt);
                break;
            case WBMD_EXT_CAT_MEMBER_TABLE_ID:
               /*When receiving the WBMD extended table, the normal category 
                            table is replaced by the extended category member table , So there is only
                            need for a category member defintion  function */
                sxm_wbmd_cat_member_def_au(pkt);
                break;
            case WBMD_EXT_CH_TABLE_ID:
                sxm_wbmd_ext_ch_table_def_au(pkt); 
                break;
            case WBMD_EXT_CUT_METADATA_TABLE_ID:
                 sxm_wbmd_ext_cut_table_def_au(pkt, band);
                 break;
            case WBMD_EXT_PROGRAM_TABLE_ID:
                 sxm_wbmd_ext_pg_table_def_au(pkt, band);
                 break;
            default:
                DEBUG_PKT("Unexpected BAND %d TABID %d", (int) band, (int)tid);
                break;
            }
    }
#endif
    
    return;
}

/***********************************************************************************
 * This function decodes a new wbmd Table Entry packet of data.   
 * It examines the Table ID and determines which subservice to execute.
 *
 * \param  pkt    Pointer to a buffer containing raw received data.
 * \param  band   The data source stream 
 *
 ***********************************************************************************/
void sxm_wbmd_handle_table_entry(SXMBitBuff *pkt, WbmdSourceBand band) {
    WbmdTableIds tid;

    NEXT_TO(WbmdTableIds, tid, SXM_WBMD_TID_SIZE);

    
#if SXM_USE_WBMD_EXT_IP
    DEBUG_PKT("WBMD Entry Table ID: %d, Band: %s ",
        (int)tid, ((band == WBMD_BAND_HIGH) ? "HIGH" : ((band == WBMD_BAND_IP) ? "IP" : "LOW")));
#else
    DEBUG_PKT("WBMD Entry Table ID: %d, Band: %s ",
            (int)tid, ((band == WBMD_BAND_HIGH) ? "HIGH" : "LOW"));
#endif


#if SXM_USE_WIDEBAND  
    /**************/
    /*  LOW HIGH    */
    /**************/
    if (band == WBMD_BAND_LOW) {
        switch (tid) {
            case WBMD_CH_TABLE_ID:
                sxm_wbmd_ch_table_entry_au(pkt, band);
                break;
            case WBMD_CUT_METADATA_TABLE_ID:
                sxm_wbmd_cut_table_entry_au(pkt, band);
                break;

            case WBMD_PROGRAM_TABLE_ID:
                sxm_wbmd_pg_table_entry_au(pkt, band);
                break;
            case WBMD_SEG_TABLE_ID:
                sxm_wbmd_seg_table_entry_au(pkt, band);
                break;
            default:
                DEBUG_PKT("Unexpected WBMD Table BAND %d TABID %d", (int) band, (int)tid);
                break;
        }
    }
#endif

    /**************/
    /*  BAND HIGH */
    /**************/
    if (band == WBMD_BAND_HIGH) {
        switch (tid) {
            case WBMD_VERSION_TABLE_ID:
                sxm_wbmd_ver_table_entry_au(pkt);
                break;
            case WBMD_CAT_TABLE_ID:
                sxm_wbmd_cat_table_entry_au(pkt);
                break;
    
            case WBMD_CAT_MEMBER_TABLE_ID:
#if SXM_USE_WBMD_EXT_IP
                /* When receiving the WBMD extended table, the normal category 
                          member table is replaced by the extended category member table and no processing 
                         of the normal category member table is needed. So skip over it */
                if (sxm_wbmd_get_ext_control() == SXM_SDK_DECODE_SAT_TABLES_ONLY) {
                    sxm_wbmd_cat_member_table_entry_au(pkt);
               }
#else
                sxm_wbmd_cat_member_table_entry_au(pkt);
#endif
                break;
            case WBMD_CH_TABLE_ID:
                sxm_wbmd_ch_table_entry_au(pkt, band);
                break;
            case WBMD_CUT_METADATA_TABLE_ID:
                sxm_wbmd_cut_table_entry_au(pkt, band);
                break;
            case WBMD_EVT_TABLE_ID:
                sxm_wbmd_evt_table_entry_au(pkt);
                break;
            case WBMD_PROGRAM_TABLE_ID:
                sxm_wbmd_pg_table_entry_au(pkt, band);
                break;
            case WBMD_SEG_TABLE_ID:
                sxm_wbmd_seg_table_entry_au(pkt, band);
                break;
            case WBMD_ACTION_TABLE_ID:
                sxm_wbmd_act_table_entry_au(pkt, band);
                break;
            default:
                DEBUG_PKT("Unexpected WBMD Table BAND %d TABID %d", (int) band, (int)tid);
                break;
        }
    }

#if SXM_USE_WBMD_EXT_IP
    /**************/
    /*  BAND IP       */
    /**************/
    /****************************************************************/
    /* KIND OF IMPORTANT                                                                             */
    /* THiS BAND IS ONLY ENABLED WHEN CONFIGURATION IS SET TO              */
    /* SXM_SDK_DECODE_SAT_AND_IP_TABLES                                              */
    /****************************************************************/
    if((band == WBMD_BAND_IP) && (sxm_wbmd_get_ext_control() == SXM_SDK_DECODE_SAT_AND_IP_TABLES)) {
        switch (tid) {
            /* extended IP category tables  */
            case WBMD_EXT_CAT_MEMBER_TABLE_ID:
                sxm_wbmd_cat_member_table_entry_au(pkt);
                break;
            /* extended IP channel tables  */
            case WBMD_EXT_CH_TABLE_ID:
                sxm_wbmd_ext_ch_table_entry_au(pkt, band);
                break;
            /* extended IP cut  table  */
            case WBMD_EXT_CUT_METADATA_TABLE_ID:
                sxm_wbmd_ext_cut_table_entry_au(pkt, band);
                break;
            /* extended IP program  table  */
            case WBMD_EXT_PROGRAM_TABLE_ID:
                sxm_wbmd_ext_pg_table_entry_au(pkt, band);
                break;
            /* extended IP version  table  */
            case WBMD_EXT_VERSION_TABLE_ID:
                    sxm_wbmd_ext_ver_table_entry_au(pkt);
                break;
           default:
                ERROR_PKT("Unexpected WBMD table in IP band, TABID %d", (int) tid);
                break;
        }
    }
#endif

    return;
}

/***********************************************************************************
* This function decodes a new wbmd Tables packet of data.
* It examines the Table ID and determines which subservice to execute.
*
* \param  pkt    Pointer to a buffer containing raw received data.
* \param  band   The data source stream
*
***********************************************************************************/
void sxm_wbmd_handle_additional_tables(SXMBitBuff *pkt, WbmdSourceBand band) {
    WbmdTableIds tid;

    NEXT_TO(WbmdTableIds, tid, SXM_WBMD_TID_SIZE);

    DEBUG_PKT("WBMD (additional) Entry Table ID: %d, Band: %s ",
        (int)tid, ((band == WBMD_BAND_HIGH) ? "HIGH" : "LOW"));

    /* is satellite band? */
    if (band < WBMD_BAND_MAX) {
        switch (tid) {
            case WBMD_FLASH_PAD_TABLE_ID:
                sxm_wbmd_flashpad_table_entry_au(pkt, band);
                break;
            default:
                DEBUG_PKT("Unexpected WBMD (additional) Table BAND %d TABID %d", (int)band, (int)tid);
                break;
        }
    }
}

/************************************************************************
 *                                                                      *
 *            Protocol Level                                            *
 *            ==============                                            *
 *                                                                      *
 ************************************************************************/

/***********************************************************************************
 * This function starts the wbmd protocol.
 *
 * \param[in]   wbms            WbMdService pointer used to determine current service, layout, etc.
 *
 * \retval      SXM_E_OK        Service protocol start completed successfully.
 * \retval      SXM_E_ERROR     System error.
 * \retval      SXM_E_THREAD    Thread creation failed.
 *
 ***********************************************************************************/
INT32 sxm_wbmd_protocol_start(wbmdService *wbms) {
    INT32 rc;
    BOOL bMutex = FALSE, bQueue = FALSE, bThread = FALSE, bTimer = FALSE;

#if SXM_USE_WBMD_EXT_IP
    BOOL extBMutex = FALSE;
    BOOL extBtimer = FALSE;
#endif

    /* Whole initialization process is done over the passed pointer since
     * it prevent other entities from accessing the function from this scope
     */
    switch (0) { default: {

        /* initialize Now Playing cache */
        memset(&cacheNowPlaying, 0, sizeof(cacheNowPlaying));
        cacheNowPlaying.sid = (UINT32)SXM_SID_UNDEFINED;

        /* initialize mutexes */
        if (sxm_mutex_init(&cacheMutex, SXM_MUTEX_TYPE_REGULAR) != SXM_EPAL_OK) {
            ERROR_PKT("Failed to init cacheMutex");
            rc = SXM_E_ERROR;
            break;
        }

        /* intialize the cut, program, and segement cache */
        memset(&cutDataCache,0,sizeof(cutDataCache));
        memset(&pgDataCache,0,sizeof(pgDataCache));
        memset(&segDataCache,0,sizeof(segDataCache));

        /* intialize last action for trigger sent */
        memset(&lastActionForSentTrigger, 0, sizeof(lastActionForSentTrigger));

        /* intialize list of sids for deep cache storage */
        memset(sidMapForDeepCacheStorage, 0, sizeof(sidMapForDeepCacheStorage));

#if SXM_USE_WBMD_EXT_IP
        /* initialize mutexes */
        if (sxm_mutex_init(&extCacheMutex, SXM_MUTEX_TYPE_REGULAR) != SXM_EPAL_OK) {
            ERROR_PKT("Failed to init cacheMutex");
            sxm_mutex_destroy(&cacheMutex);
            rc = SXM_E_ERROR;
            break;
        }
        extBMutex = TRUE;
        
        /* initialize the extended cut cache */
        memset(&extCutDataCache,0,sizeof(extCutDataCache));

        /* initialize the extended program cache */
        memset(&extPgDataCache,0,sizeof(extPgDataCache));
#endif

        if (sxm_mutex_init(&wbms->msgQueueMutex, SXM_MUTEX_TYPE_REGULAR) != SXM_EPAL_OK) {
            ERROR_PKT("Failed to init msgQueueMutex");
            sxm_mutex_destroy(&cacheMutex);
            rc = SXM_E_ERROR;
            break;
        }
        bMutex = TRUE;

        /* initialize message queue */
        rc = sxm_queue_create(&wbms->msgQueue, WBMD_MSG_QUEUE_SIZE,
                              &wbms->msgQueueMutex,  SXM_QUEUE_RESERVE_ADAPTIVE,
                              WBMD_QUEUE_NAME, &wbms->ds.debug_level);
        if (rc != SXM_E_OK) {
            /* Print out the real return code provided my msg-queue API */
            ERROR_PKT("Failed to create %s queue : %s", WBMD_QUEUE_NAME, sxm_sdk_format_result(rc));
            rc = SXM_E_ERROR;
            break;
        }
        bQueue = TRUE;

        /* set gService pointer so it is available in WBMD messaging thread function.
         * Do not set "thread running" flag yet, until the thread is ready to accept messages*/
        gService = wbms;

        /* processing timer */
        if (sxm_timers_create_timer(WBMD_CACHE_CLEANUP_TIMER_SEC, 
                                    &(wbms->cacheCleanupTimerHandle), REARMING,
                                    &sxm_deep_cache_cleanup_timer_expired, NULL) == FALSE) {
            ERROR_PKT("Failed to create timer");
            rc = SXM_E_ERROR;
            break;
        }

        /* start timer */
        if (sxm_timers_start_timer(wbms->cacheCleanupTimerHandle) != TRUE) {
            ERROR_PKT("Failed to start timer");
            sxm_timers_stop_timer(wbms->cacheCleanupTimerHandle);
            sxm_timers_delete_timer(wbms->cacheCleanupTimerHandle);
            rc = SXM_E_ERROR;
            break;
        }
        bTimer = TRUE;

#if SXM_USE_WBMD_EXT_IP
        if (sxm_wbmd_get_ext_control() == SXM_SDK_DECODE_SAT_AND_IP_TABLES){
            /* extended cache cleanup  timer */
            if (sxm_timers_create_timer(WBMD_EXT_CACHE_CLEANUP_TIMER_SEC, 
                                        &(wbms->extCacheCleanupTimerHandle), REARMING,
                                        &sxm_ext_cache_cleanup_timer_expired, NULL) == FALSE) {
                ERROR_PKT("Failed to create extended cache cleanup timer");
                rc = SXM_E_ERROR;
                break;
            }

            /* start timer */
            if (sxm_timers_start_timer(wbms->extCacheCleanupTimerHandle) != TRUE) {
                ERROR_PKT("Failed to start extended cache cleanup timer");
                sxm_timers_stop_timer(wbms->extCacheCleanupTimerHandle);
                sxm_timers_delete_timer(wbms->extCacheCleanupTimerHandle);
                rc = SXM_E_ERROR;
                break;
            }

            /* setup extended cache duration (aging) time */
            wbms->extCacheEntryDurationTime = SXM_EXT_CACHE_DEFAULT_DURATION_TO_KEEP;
            extBtimer = TRUE;
        }
#endif

        LOCK(smutex);
#if (!SXM_USE_GEN8)
        /* put the cached indication here if it exists right before the service starts
         * to make sure it will be the first message processed by the thread.
         * Let's do this in this way w/o since it's happening in the start and
         * as a rule the only one desired indication is coming during the start
         * right after the tune.
         */
        if (mref_ind_cache_size != 0U) {
            DEBUG_PKT("Try to send cached mRef");
            rc = sxm_queue_put(&wbms->msgQueue, &mref_ind_cache[0], WBMD_TRIGGER_MSG,
                            mref_ind_cache_size, MSG_PRIO_NORMAL);
            if (rc != SXM_E_OK) {
                ERROR_PKT("Failed to put cached indication into the queue: %s)", sxm_sdk_format_result(rc));
            }
            else {
                mref_ind_cache_size = 0U;
                DEBUG_PKT("Clean up the mRef cache");
            }
        }
#endif

#if (SXM_USE_GEN8)
        if (nowPlayngNotQueuedOnServiceStart) {
            SXMModuleNowPlayingDispatch nowPlayingDispatch;
            if (sxm_sxi8_now_playing_dispatch_extract(&nowPlayingDispatch) == SXM_E_OK) {
                rc = sxm_queue_put(&wbms->msgQueue, &nowPlayingDispatch, WBMD_PLAYING_NOW_MSG,
                              sizeof(nowPlayingDispatch), MSG_PRIO_NORMAL);
                if (rc != SXM_E_OK) {
                    ERROR_PKT("Failed to put cached now playing dispatch into the queue: %s)", sxm_sdk_format_result(rc));
                } 
            }
            nowPlayngNotQueuedOnServiceStart = FALSE;
        }
#endif

        /* all is good, the service instance can be populated to let components
         * put events into the queue. Refer to sxm_wbmd_send_message function */
        SET_RUNNING_UNSAFE(TRUE);
        UNLOCK(smutex);

        /* processing thread creation */
        rc = sxm_thread_create(&wbms->thread, &gThreadAttrs, &sxm_wbmd_msg_thread, wbms);
        if (rc != 0) {
            ERROR_PKT("Failed to create thread : %s", sxm_sdk_format_result(rc));
            rc = SXM_E_THREAD;
            break;
        }
        bThread = TRUE;

        /* all is good, move forward */
        rc = SXM_E_OK;
    }}

    /* Stop/destroy everything in case of error in reverse order */
    if (rc != SXM_E_OK) {
        /* stop any further callers */
        SET_RUNNING(FALSE);
        gService = NULL;

        if (bThread == TRUE) {
            /* Send the stop message since the thread is active as well as
             * the associated queue
             */
            sxm_queue_put(&wbms->msgQueue, NULL, 0, WBMD_STOP_THREAD, MSG_PRIO_NORMAL);
            sxm_thread_join(wbms->thread);
        }
        if (bTimer == TRUE) {
            sxm_timers_stop_timer(wbms->cacheCleanupTimerHandle);
            sxm_timers_delete_timer(wbms->cacheCleanupTimerHandle);
        }
        
#if SXM_USE_WBMD_EXT_IP
        if ((sxm_wbmd_get_ext_control() == SXM_SDK_DECODE_SAT_AND_IP_TABLES) && (extBtimer == TRUE)) {
            sxm_timers_stop_timer(wbms->extCacheCleanupTimerHandle);
            sxm_timers_delete_timer(wbms->extCacheCleanupTimerHandle);
        }
#endif

        if (bQueue == TRUE) {
            sxm_queue_destroy(&wbms->msgQueue);
        }

#if SXM_USE_WBMD_EXT_IP
        if(extBMutex == TRUE) {
            sxm_mutex_destroy(&extCacheMutex);
        }
#endif

        if (bMutex == TRUE) {
            sxm_mutex_destroy(&wbms->msgQueueMutex);
            sxm_mutex_destroy(&cacheMutex);
        }
    }else {

        /* initialize Radio ID channel 0 */
        SXMStatus sxe_status;
        if ((sxm_sxi_status(&sxe_status) == SXM_E_OK) && (sxe_status.substate != SXM_SUBS_UNKNOWN)) {
            /* create cache entries for channel 0 (Radio ID) */
            rc = sxm_wbmd_init_channel_0();
            if (rc != SXM_E_OK) {
                ERROR_API("Failed to create Channel 0 Entry : %s", sxm_sdk_format_result(rc));
            }
        }
    }

    return rc;
}

/***********************************************************************************
 * This function stops the wbmd protocol.
 * Close the tfile if it is still open. Then clear the pointer
 * to the service related data. 
 *
 ***********************************************************************************/
void sxm_wbmd_protocol_stop(void) {
    INT32 count;
    wbmdService *wbms = gService;

    /* no one can access the protocol now */
    SET_RUNNING(FALSE);
    gService = NULL;

#if (!SXM_USE_GEN8)
    /* Clean up the cache for the next usage */
    mref_ind_cache_size = 0U;
    memset(mref_ind_cache, 0, sizeof(mref_ind_cache));
#endif

#if (SXM_USE_GEN8)
    nowPlayngNotQueuedOnServiceStart = FALSE;
#endif
    /* remove timer */
    sxm_timers_stop_timer(wbms->cacheCleanupTimerHandle);
    sxm_timers_delete_timer(wbms->cacheCleanupTimerHandle);

#if SXM_USE_WBMD_EXT_IP
    if(sxm_wbmd_get_ext_control() == SXM_SDK_DECODE_SAT_AND_IP_TABLES) {
        /* remove timer */
        sxm_timers_stop_timer(wbms->extCacheCleanupTimerHandle);
        sxm_timers_delete_timer(wbms->extCacheCleanupTimerHandle);
    }
#endif


    /* stop thread */
    sxm_queue_put(&wbms->msgQueue, NULL, 0, WBMD_STOP_THREAD, MSG_PRIO_HIGH);
    sxm_thread_join(wbms->thread);

    /* remove queue*/
    sxm_queue_destroy(&wbms->msgQueue);
    sxm_mutex_destroy(&wbms->msgQueueMutex);

    /* destroy cache mutex */
    sxm_mutex_destroy(&cacheMutex);

#if SXM_USE_WBMD_EXT_IP
    /* destroy cache mutex */
    sxm_mutex_destroy(&extCacheMutex);
#endif

    /* clear cache memory */
    for (count = 0; count < WBMD_MAX_CACHE_ROWS; count++) {
        /* clear Cut Table */
        memset(&cutDataCache[count].mrefMsg, 0, sizeof(cutDataCache[count].mrefMsg));
        /* since the list is pre-allocated the owner has to clean it up first */
        sxm_list_iterate(&cutDataCache[count].listNodes, &sxm_cb_releaser, NULL);
        sxm_list_destroy(&cutDataCache[count].listNodes);
        /* clear Program Table */
        memset(&pgDataCache[count].mrefMsg, 0, sizeof(pgDataCache[count].mrefMsg));
        /* since the list is pre-allocated the owner has to clean it up first */
        sxm_list_iterate(&pgDataCache[count].listNodes, &sxm_cb_releaser, NULL);
        sxm_list_destroy(&pgDataCache[count].listNodes);
        /* clear Segment Table */
        memset(&segDataCache[count].mrefMsg, 0, sizeof(segDataCache[count].mrefMsg));
        /* since the list is pre-allocated the owner has to clean it up first */
        sxm_list_iterate(&segDataCache[count].listNodes, &sxm_cb_releaser, NULL);
        sxm_list_destroy(&segDataCache[count].listNodes);
        /* clear Action Table */
        sxm_list_iterate(&actDataCache[count].listNodes, &sxm_cb_releaser, NULL);
        sxm_list_destroy(&actDataCache[count].listNodes);
    }

#if SXM_USE_WBMD_EXT_IP
    /* clear extended cut cache memory */
    for (count = 0; count < WBMD_EXT_MAX_CACHE_ROWS; count++) {
        /* since the list is pre-allocated the owner has to clean it up first */
        sxm_list_iterate(&extCutDataCache[count].listNodes, &sxm_cb_releaser, NULL);
        sxm_list_destroy(&extCutDataCache[count].listNodes);
    }

    /* clear extended program cache memory */
    for (count = 0; count < WBMD_EXT_MAX_CACHE_ROWS; count++) {
        /* since the list is pre-allocated the owner has to clean it up first */
        sxm_list_iterate(&extPgDataCache[count].listNodes, &sxm_cb_releaser, NULL);
        sxm_list_destroy(&extPgDataCache[count].listNodes);
    }
#endif

    return;
}

/*****************************************************************************//**
 *
 * \brief Extract an item from the selected Notification cache.
 * 
 * This function extracts Metadata from the selected cache. The Metadata is stored
 * in user-provided memory.
 *
 * \param[in] sid   Cache row (WSID) to check.
 * \param[in] cache Cache to check (SXM_CUT_MREF_TYPE, SXM_PGM_MREF_TYPE, SXM_SEG_MREF_TYPE).
 * \param[in] type  Notification type (SXM_TRIGGER_CACHE, SXM_ARM_CACHE).
 * \param[out] ret  Pointer to the user-provided memory where Metadata is saved.
 *
 * \retval SXM_E_OK        Data extracted successfully.
 * \retval SXM_E_FAULT     Invalid input to the function.
 * \retval SXM_E_NOENT     No data could be found for the given entry. 
 *
 ********************************************************************************/
INT32 sxm_wbmd_protocol_ext_not_cache(UINT16 sid, 
                                      MREF_TYPE_SPECIFIER cache, 
                                      CACHE_TYPE_SPECIFIER type, 
                                      SXM_WBMD_MREF_NOTIFICATION *ret) {
    INT32 rc = SXM_E_OK;
    SXM_WBMD_DATA_ENTRY_CACHE *dataCache;
    SXM_NOW_PLAYING_TYPE localCacheNowPlaying;
    
    if (ret != NULL) {
        if (type == SXM_NOW_PLAY_CACHE) {

            NOW_PLAYING_READ(localCacheNowPlaying);

            if ((localCacheNowPlaying.sid == sid) && (localCacheNowPlaying.mRef[cache] != 0)) {
                /* requested notification found, return the notification */
                ret->mRef = localCacheNowPlaying.mRef[cache];
                ret->mRefData.mRefAssociation = localCacheNowPlaying.mrefAssociation;
            } else {
                rc = SXM_E_NOENT;
            }
        } else {
            switch (cache) {
            case SXM_CUT_MREF_TYPE:
                dataCache = &cutDataCache[sid];
                break;
            case SXM_SEG_MREF_TYPE:
                dataCache = &segDataCache[sid];
                break;
            case SXM_PGM_MREF_TYPE:
                dataCache = &pgDataCache[sid];
                break;
            default:
                dataCache = NULL;
                break;
            }

            if ((dataCache != NULL) && (dataCache->mrefMsg[type].mRef != 0)) {
                /* desired Mref notification found in cache, return the notification */
                CACHE_LOCK();
                ret->mRef = dataCache->mrefMsg[type].mRef;
                ret->mRefData = dataCache->mrefMsg[type].mRefData;
                CACHE_UNLOCK();
            } else {
                rc = SXM_E_NOENT;
            }
        }
    } else {
        rc = SXM_E_FAULT;
    }

    return rc;
}

#if (SXM_USE_GEN8)
/*****************************************************************************//**
 * Search the Instant Replay (IR) entries of a given SID for a given Mref.
 * 
 * This function extracts the list of Cuts available in the Deep Cache for a 
 * given SID. It then looks at the given Mref to find. First it determines what
 * type of Mref (Cut, Segment, Program) then compares the Mref against the 
 * appropriate Mref type extracted from the list of Cuts. If a match is found then
 * the associated Cut Mref is returned in user-provided memory. This is because
 * Cut Mrefs are the only type stored in the module so they are the only type that
 * can be used to navigate by MRef. So for example if the given MRef is a Program
 * MRef then the first navigable Cut MRef associated with the Program Mref us used
 * as this will be as close to the start of the Program as possible.
 *
 * Items marked as saved in the Deep Cache and as Nav Points are extracted to the 
 * user provided memory. Non Nav Point items are ignored here as, by definition, 
 * they cannot be navigated to and are thus irrelevant for the purpose of this AP!.
 *
 * \param[in]  sid      Sid for which data extracted.
 * \param[in]  mref     The Mref to find in the cache.
 * \param[out] ret      User-provided memory for the matched Cut Mref, if any.
 *
 * \retval  TRUE        Mref found.
 * \retval  FALSE       MRef not found.
 *
 ********************************************************************************/
BOOL sxm_wbmd_protocol_extract_ir_mref(UINT16 sid, UINT32 mref, UINT32 *ret) {
    SXM_WBMD_DATA_ENTRY_CACHE *cachePtr;
    SXMListEntry *seekPtr;
    MREF_TYPE_SPECIFIER type = SXM_GET_MREF_TYPE(mref);
    BOOL bMrefFound = FALSE;

    CACHE_LOCK();
    /* set cache pointer to cut cache for SID contained in the desired Mref */
    cachePtr = &cutDataCache[sid];
    /* start from beginning of cache */
    seekPtr = sxm_list_first(&cachePtr->listNodes);
    /* initialize return value */
    *ret = 0;

    /* try to find the desired MRef */
    while (seekPtr != NULL) {
        SXM_WBMD_DATA_ENTRY* currData = (SXM_WBMD_DATA_ENTRY*)sxm_list_data(seekPtr);
        /* just Deep Cache Data that is a Nav Point should be returned, this represents available cut in the Replay buffer */
        if ((currData->cacheFlag == TRUE) && (currData->data.cutEntry.nav != 0)) {
            switch (type) {
            case SXM_CUT_MREF_TYPE:
                if (mref == currData->mRef) {
                    *ret = currData->mRef;
                    bMrefFound = TRUE;
                }
                break;
            case SXM_SEG_MREF_TYPE:
                if (mref == currData->assocSGmRef) {
                    *ret = currData->mRef;
                    bMrefFound = TRUE;
                }
                break;
            case SXM_PGM_MREF_TYPE:
                if (mref == currData->assocPGmRef) {
                    *ret = currData->mRef;
                    bMrefFound = TRUE;
                }
                break;
            default:
                break;
            }
        }
        if (bMrefFound == TRUE) {
            break;
        }
        seekPtr = sxm_list_next(seekPtr);
    }
    CACHE_UNLOCK();

    return bMrefFound;
}

/*****************************************************************************//**
 *
 * \brief Callback function used to put a given list entry into Deep Cache.
 * 
 * The given list entry is set to indicate it is in Deep Cache and should not
 * be deleted.
 *
 * \param[in] list    Pointer to list of data being searched.
 * \param[in] entry   Pointer to specific entry in the list being searched.
 * \param[in] arg     Not used here.
 *
 * \retval TRUE       Function done.
 *
********************************************************************************/
static INT32 sxe_cb_iterate_sf8_buffered(SXMList *list, SXMListEntry *entry, ptr arg) {
    SXM_WBMD_DATA_ENTRY *currEntry;

    UNUSED_VAR(list);
    UNUSED_VAR(arg);

    currEntry = (SXM_WBMD_DATA_ENTRY *)sxm_list_data(entry);

    /* we cannot do anything with a NULL entry */
    if (currEntry != NULL) {
        currEntry->cacheFlag = TRUE;
    }
    return TRUE;
}

/*****************************************************************************//**
 *
 * \brief Update list of SIDs used by SportsFlash (SF) service.
 * 
 * This function is called when SF is configured. The new list of SF SIDs
 * is saved. This list is used to save all SF data in Deep Cache to prevent
 * losing data before it can be read by the SF service. Once the new SID list
 * is saved then scan all given SIDs in the data cache. Any existing entries need
 * to be marked as being in the Deep Cache.
 *
 * \param[in] sidList    Pointer to the list of SF SIDs.
 *
 ********************************************************************************/
static void sxm_wbmd_update_sf_sid_list(UINT16 *sidList) {
    INT32 count1;
    INT32 count2;
    SXM_WBMD_DATA_ENTRY_CACHE *pHead;

    CACHE_LOCK();
    /* initialize list of SF SIDs */
    memset(&sidListSF, 0, sizeof(SXM_WBMD_SF_SID_LIST));
    /* save new list */
    for (count1 = 0; count1 < MAX_SPORTS_FLASH_CH_MONITOR_CNT; count1++) {
        if ((sidList != NULL) && (*sidList != 0)) {
            sidListSF.sidList[count1] = *sidList;
        }
        else {
            break;
        }
        sidList++;
    }

    /* check caches for new SF SIDs and make sure all items in the given cache
       are updated to be in the Deep Cache */
    for (count2 = 0; count2 < count1; count2++) {
        pHead = &cutDataCache[sidListSF.sidList[count2]];
        sxm_list_iterate(&pHead->listNodes, &sxe_cb_iterate_sf8_buffered, NULL);
    }
    CACHE_UNLOCK();
}

/*****************************************************************************//**
 *
 * \brief Determine if a given SID is defined as a SportsFlash (SF) SID.
 * 
 * \param[in] sid    Pointer to check against the list of SF SIDs.
 *
 * \retval TRUE            SID is a SF SID.
 * \retval FALSE           SID is a not a SF SID.
 *
********************************************************************************/
BOOL sxm_is_sid_in_sf_list(UINT16 sid) {
    INT32 count;
    BOOL rc = FALSE;

    CACHE_LOCK();
    /* check list */
    for (count = 0; count < MAX_SPORTS_FLASH_CH_MONITOR_CNT; count++) {
        if (sidListSF.sidList[count] == sid) {
            rc = TRUE;
            break;
        }
    }
    CACHE_UNLOCK();
    return rc;
}
#endif

/*****************************************************************************//**
 *
 * \brief Check the desired cache for a duplicate entry.
 * 
 * This function is called when a new item is received. It scans the selected 
 * cache and compares mRef and sig values for a match to the new item. If there
 * is a match then the duplicateFound flag is set to indicate a duplicate.
 * Otherwise the flag is cleared.
 *
 * \param[in] list    Pointer to the Metadata cache to check.
 * \param[in] entry   Pointer to the current cache item to check.
 * \param[in] arg     Pointer to the new item to check against the entry.
 *
 * \retval TRUE            List scanned, no duplicate found.
 * \retval FALSE           Duplicate found, stop the search.
 *
 ********************************************************************************/
static INT32 sxm_cb_iterate_for_duplicate_buffered(SXMList *list, SXMListEntry *entry, ptr arg) {
    SXM_WBMD_DATA_ENTRY *currEntry = (SXM_WBMD_DATA_ENTRY *)sxm_list_data(entry);
    WBMD_LIST_SEARCH_ARG *pArg = (WBMD_LIST_SEARCH_ARG *)arg;

    UNUSED_VAR(list);

    if ((currEntry->mRef == pArg->mCriteria.entry->mRef) &&
        (currEntry->sig == pArg->mCriteria.entry->sig)) {
        DEBUG_EXT("Duplicate Entry found in cache");
        pArg->bIsFound = TRUE;
    }
    return (pArg->bIsFound == TRUE) ? FALSE : TRUE;
}

/*****************************************************************************//**
 *
 * \brief Check the desired cache for a same mref entry if found update entry data.
 * 
 * This function is called when a new item is received. It scans the selected 
 * cache and compares mRef a for a match to the new item. If there is a match then 
 * entry gets updated with new data and the duplicateFound flag is set to indicate a same mfref.
 * Otherwise the flag is cleared.                
 *
 * \param[in] list    Pointer to the Metadata cache to check.
 * \param[in] entry   Pointer to the current cache item to check.
 * \param[in] arg     Pointer to the new item to check against the entry.
 *
 * \retval TRUE            List scanned, no duplicate mref found.
 * \retval FALSE           Duplicate mref found and entry updated, stop the search.
 *
 ********************************************************************************/
static INT32 sxm_cb_iterate_for_duplicate_mref_buffered(SXMList *list, SXMListEntry *entry, ptr arg) {
    SXM_WBMD_DATA_ENTRY *currEntry = (SXM_WBMD_DATA_ENTRY *)sxm_list_data(entry);
    WBMD_LIST_SEARCH_ARG *pArg = (WBMD_LIST_SEARCH_ARG *)arg;

    UNUSED_VAR(list);

    if (currEntry->mRef == pArg->mCriteria.entry->mRef) {
        DEBUG_EXT("Entry with same mref found in cache");
        pArg->bIsFound = TRUE;
        /* update with new data */
        currEntry->data = pArg->mCriteria.entry->data;
    }
    return (pArg->bIsFound == TRUE) ? FALSE : TRUE;
}

/*****************************************************************************//**
 *
 * \brief Check the action  cache for a duplicate entry.
 * 
 * This function is called when a new item is received. It scans the selected 
 * cache and compares mRef and sig values for a match to the new item. If there
 * is a match then the duplicateFound flag is set to indicate a duplicate.
 * Otherwise the flag is cleared.
 *
 * \param[in] list    Pointer to the Action cache to check.
 * \param[in] entry   Pointer to the current cache item to check.
 * \param[in] arg     Pointer to the new item to check against the entry.
 *
 * \retval TRUE            List scanned, no duplicate found.
 * \retval FALSE           Duplicate found, stop the search.
 *
 ********************************************************************************/
static INT32 sxm_cb_iterate_act_for_duplicate_buffered(SXMList *list, SXMListEntry *entry, ptr arg) {
    SXM_WBMD_ACT_DATA_ENTRY *currEntry = (SXM_WBMD_ACT_DATA_ENTRY *)sxm_list_data(entry);
    WBMD_ACT_LIST_SEARCH_ARG *pArg = (WBMD_ACT_LIST_SEARCH_ARG *)arg;

    UNUSED_VAR(list);

    if ((currEntry->mRef == pArg->mCriteria.entry->mRef) &&
        (currEntry->sig == pArg->mCriteria.entry->sig)) {
        DEBUG_EXT("Duplicate Entry found in cache");
        pArg->bIsFound = TRUE;
    }
    return (pArg->bIsFound == TRUE) ? FALSE : TRUE;
}
/*****************************************************************************//**
 *
 * \brief Check the desired cache for a duplicate entry.
 * 
 * This function is called when a new item is received. It scans the selected 
 * cache and compares PlayTime and sig values for a match to the new item. If there
 * is a match then the duplicateFound flag is set to indicate a duplicate.
 * Otherwise the flag is cleared.
 *
 * \param[in] list    Pointer to the Metadata cache to check.
 * \param[in] entry   Pointer to the current cache item to check.
 * \param[in] arg     Pointer to the new item to check against the entry.
 *
 * \retval TRUE            List scanned, no duplicate found.
 * \retval FALSE           Duplicate found, stop the search.
 *
 ********************************************************************************/
 #if SXM_USE_WBMD_EXT_IP
static INT32 sxm_cb_ext_iterate_for_duplicate_buffered(SXMList *list, SXMListEntry *entry, ptr arg) {
    SXM_WBMD_EXT_DATA_ENTRY *extCurrEntry = (SXM_WBMD_EXT_DATA_ENTRY *)sxm_list_data(entry);
    WBMD_EXT_LIST_SEARCH_ARG *pArg = (WBMD_EXT_LIST_SEARCH_ARG *)arg;

    UNUSED_VAR(list);

    if (extCurrEntry->sig == pArg->mCriteria.sig) {
         DEBUG_EXT("Duplicate Extended Entry found in cache");
         pArg->bIsFound = TRUE;
    }

    return (pArg->bIsFound == TRUE) ? FALSE : TRUE;
}
#endif

/*****************************************************************************//**
 *
 * \brief Age and delete items from a selected cache as needed.
 * 
 * This function is called when a new item is received. It scans the selected 
 * cache and ages previous entries. If an item has aged out and no longer needs
 * to be saved, it is deleted.
 *
 * \param[in] list    Pointer to the Metadata cache to check.
 * \param[in] entry   Pointer to the current cache item to check.
 * \param[in] arg     Unused.
 *
 * \retval TRUE            List scanned, no duplicate found.
 * \retval FALSE           Duplicate found, stop the search.
 *
 ********************************************************************************/
static INT32 sxm_cb_prune_shallow_list(SXMList *list, SXMListEntry *entry, ptr arg) {
    SXM_WBMD_DATA_ENTRY *currEntry = (SXM_WBMD_DATA_ENTRY *)sxm_list_data(entry);

    UNUSED_VAR(arg);

    if (currEntry->cacheAge > 0U) {
        currEntry->cacheAge = (UINT8)(currEntry->cacheAge - 1);
        /* prune item from cache if needed */
        if ((currEntry->cacheAge == 0) && (!IS_ENTRY_IN_DEEP_CACHE(currEntry))) {
            sxm_list_remove(list, entry);
            sxm_list_free(currEntry);
        }
    }

    return TRUE;
}

/*****************************************************************************//**
 *
 * \brief Delete items from a selected cache as needed.
 * 
 * This function is called periodically to prune deep cache list. If an item has aged 
 * past maximum allowed time it is deleted.
 *
 * \param[in] list    Pointer to the Metadata cache to check.
 * \param[in] entry   Pointer to the current cache item to check.
 * \param[in] arg     Unused.
 *
 * \retval TRUE            List scanned, no duplicate found.
 * \retval FALSE           Duplicate found, stop the search.
 *
 ********************************************************************************/
static INT32 sxm_cb_prune_deep_list(SXMList *list, SXMListEntry *entry, ptr arg) {
    INT32 rc = TRUE;
    SXM_WBMD_DATA_ENTRY *currEntry;
    wbmdService *service = (wbmdService *)arg;

    currEntry = (SXM_WBMD_DATA_ENTRY *)sxm_list_data(entry);
    if ((currEntry->cacheAge == 0) && (IS_ENTRY_IN_DEEP_CACHE(currEntry))) {
        if ((service->curTimerValue - currEntry->timestamp)  > SXM_MAX_CACHE_ENTRY_AGE_TO_KEEP) {
            sxm_list_remove(list, entry);
            sxm_list_free(currEntry);
        }
    }

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Delete items from a action cache as needed.
 * 
 * This function is called periodically to prune action list. If an item has aged 
 * past maximum allowed time it is deleted.
 *
 * \param[in] list    Pointer to the Action cache to check.
 * \param[in] entry   Pointer to the current cache item to check.
 * \param[in] arg     Unused.
 *
 * \retval TRUE            List scanned, no duplicate found.
 * \retval FALSE           Duplicate found, stop the search.
 *
 ********************************************************************************/
static INT32 sxm_cb_prune_action_list(SXMList *list, SXMListEntry *entry, ptr arg) {
    INT32 rc = TRUE;
    SXM_WBMD_ACT_DATA_ENTRY *pCurrEntry;
    UNUSED_VAR(arg);

    pCurrEntry = (SXM_WBMD_ACT_DATA_ENTRY *)sxm_list_data(entry);
    if ((sxm_time_now_utc()- pCurrEntry->timestamp)  > SXM_MAX_CACHE_ENTRY_AGE_TO_KEEP) {
        sxm_list_remove(list, entry);
        sxm_list_free(pCurrEntry);
    }

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Delete items from a selected cache as needed.
 * 
 * This function is called periodically to prune extended cache list. If an item has aged 
 * past maximum allowed time it is deleted.
 *
 * \param[in] list    Pointer to the Metadata cache to check.
 * \param[in] entry   Pointer to the current cache item to check.
 * \param[in] arg     Unused.
 *
 * \retval TRUE            List scanned, no duplicate found.
 * \retval FALSE           Duplicate found, stop the search.
 *
 ********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
static INT32 sxm_cb_prune_ext_list(SXMList *list, SXMListEntry *entry, ptr arg) {
    INT32 rc = TRUE;
    SXM_WBMD_EXT_DATA_ENTRY *pCurrExtEntry;
    SXMTime_t *pExpiredTime = (SXMTime_t *)arg;

    pCurrExtEntry = (SXM_WBMD_EXT_DATA_ENTRY *)sxm_list_data(entry);

    /* safety check  -- check if the reception time is availiable  */
    if(pCurrExtEntry->receptionTime == 0) {
        /* reception time is not avaiable */
        pCurrExtEntry->receptionTime = sxm_time_now_utc();
    }
    /* Is there a least more than one entry in the list */
    else if(sxm_list_size(list) <= 1) {
        /* keep  at least the latest entry for the sid in the list */
        rc = FALSE;
    }
    /* Is extended entry aged out of the cache ? */
   else if (pCurrExtEntry->receptionTime < *pExpiredTime) {
        sxm_list_remove(list, entry);
        sxm_list_free(pCurrExtEntry);
    }

    return rc;
}
#endif

/*****************************************************************************//**
 * Deletes each provided entry within the list.
 * 
 * \param[in] list    Pointer to the Metadata cache to check.
 * \param[in] entry   Pointer to the current cache item to check.
 * \param[in] arg     Unused.
 *
 * \retval TRUE  Continue
 *
 ********************************************************************************/
static INT32 sxm_cb_releaser(SXMList *list, SXMListEntry *entry, ptr arg) {
    UNUSED_VAR(arg);
    sxm_list_remove(list, entry);
    sxm_list_free(sxm_list_data(entry));
    return TRUE;
}

/*****************************************************************************//**
 *
 * \brief Delete items from a selected cache matching specific mRef.
 * 
 * This function is called to remove specified mRef entry
 *
 * \param[in] list    Pointer to the Metadata cache to check.
 * \param[in] entry   Pointer to the current cache item to check.
 * \param[in] arg     mRef to be deleted.
 *
 * \retval TRUE       Continue.
 *
 ********************************************************************************/
static INT32 sxm_cb_remove_deep_list_mref(SXMList *list, SXMListEntry *entry, ptr arg) {
    SXM_WBMD_DATA_ENTRY *currEntry = (SXM_WBMD_DATA_ENTRY *)sxm_list_data(entry);
    const UINT32 mRef = *((UINT32 *)arg);

    UNUSED_VAR(list);

    if ((IS_ENTRY_IN_DEEP_CACHE(currEntry)) && (currEntry->mRef == mRef)) {
        currEntry->cacheFlag = FALSE;
    }

    return TRUE;
}

/*****************************************************************************//**
 *
 * \brief Cache cleanup timer expired notify WBMD tread to perform deep cache cleanup.
 * 
 * This function is called when cache cleanup timer expired
 *
 ********************************************************************************/
static void sxm_deep_cache_cleanup_timer_expired(void *pArg) {
    UNUSED_VAR(pArg);
    sxm_wbmd_send_message(NULL, 0, WBMD_CACHE_CLEANUP_TIMER);
    return;
}

/*****************************************************************************//**
 *
 * \brief extended Cache cleanup timer expired notify WBMD tread to perform deep cache cleanup.
 * 
 * This function is called when cache cleanup timer expired
 *
 ********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
static void sxm_ext_cache_cleanup_timer_expired(void *pArg) {
    UNUSED_VAR(pArg);
    sxm_wbmd_send_message(NULL, 0, WBMD_EXT_CACHE_CLEANUP_TIMER);
    return;
}
#endif

/*****************************************************************************//**
 * This function perform deep cache cleanup.
 *
 * \param[in] service service instance
 * 
 ********************************************************************************/
static void sxm_wbmd_do_deep_cache_cleanup(wbmdService *service) {
    size_t count;
    
    /* advance running timer */
    service->curTimerValue++;

    CACHE_LOCK();
        
    for (count = 0; count < ARRAY_SIZE(pgDataCache); ++count) {
        (void) sxm_list_iterate(&(pgDataCache[count].listNodes), &sxm_cb_prune_deep_list, service);
    }
    for (count = 0; count < ARRAY_SIZE(segDataCache); ++count) {
        (void) sxm_list_iterate(&(segDataCache[count].listNodes), &sxm_cb_prune_deep_list, service);
    }

    CACHE_UNLOCK();
    return;
}

/*****************************************************************************//**
 * This function perform action cache cleanup.
 *
 * \param[in] service service instance
 * 
 ********************************************************************************/
static void sxm_wbmd_do_action_cache_cleanup(wbmdService *service) {
    size_t count;

    ACT_CACHE_LOCK();
        
    for (count = 0; count < ARRAY_SIZE(actDataCache); ++count) {
        (void) sxm_list_iterate(&(actDataCache[count].listNodes), &sxm_cb_prune_action_list, service);
    }

    ACT_CACHE_UNLOCK();
    return;
}

/*****************************************************************************//**
 * This function perform extended cache cleanup.
 *
 * \param[in] service service instance
 * 
 ********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
static void sxm_wbmd_do_ext_cache_cleanup(SXMTime_t extCacheEntryDurationTime) {

    size_t eSid_index;
    SXMTime_t expiredTime;

    /* lets calculate expiration time  */
    expiredTime = sxm_time_now_utc();

    /* for safety check the duration time is within the allowed range */
    if ((extCacheEntryDurationTime < SXM_EXT_CACHE_MIN_DURATION_TO_KEEP) ||
             (extCacheEntryDurationTime > SXM_EXT_CACHE_MAX_DURATION_TO_KEEP)) {
        extCacheEntryDurationTime = SXM_EXT_CACHE_DEFAULT_DURATION_TO_KEEP;
    }

    /* Is there a valid time ? */
    if((expiredTime != 0) && (expiredTime > extCacheEntryDurationTime)) {
        
        EXT_CACHE_LOCK();

        /* calculate the latest time that extended data entry is allowed to up kept in the cache */
        expiredTime = expiredTime - extCacheEntryDurationTime;

        /* cleaning the extended cut cache */
        for (eSid_index = 0; eSid_index < ARRAY_SIZE(extCutDataCache); ++eSid_index) {

            /* Is there more than one entry for eSid ? */
            if(sxm_list_size(&extCutDataCache[eSid_index].listNodes) > 1) {
                (void) sxm_list_rev_iterate(&(extCutDataCache[eSid_index].listNodes), &sxm_cb_prune_ext_list, &expiredTime);
            }
        }

        /* cleaning the etended program cache */
        for (eSid_index = 0; eSid_index < ARRAY_SIZE(extPgDataCache); ++eSid_index) {

            /* Is there more than one entry for eSid ? */
            if(sxm_list_size(&extPgDataCache[eSid_index].listNodes) > 1) {
                (void) sxm_list_rev_iterate(&(extPgDataCache[eSid_index].listNodes), &sxm_cb_prune_ext_list, &expiredTime);
            }
        }

        EXT_CACHE_UNLOCK();
        
    }
    
    return;
}
#endif


/*****************************************************************************//**
 * This function removes specified mref entry from deep cache.
 *
 ********************************************************************************/
static void sxm_wbmd_deep_cache_remove(UINT32 mRef, WBMD_CACHE_SPECIFIER cacheType) {
    UINT32 sid;

    /* make sure valid row */
    sid = SXM_GET_MREF_WSID(mRef);
    if (sid < WBMD_MAX_CACHE_ROWS) {
        SXM_WBMD_DATA_ENTRY_CACHE *pHead;
        /* point to appropriate list */
        switch (cacheType) {
            case PG_CACHE:
                pHead = &pgDataCache[sid];
                break;
            case SEG_CACHE:
                pHead = &segDataCache[sid];
                break;
            default:
                pHead = NULL;
                break;
        }

        if (pHead != NULL) {
            sxm_list_iterate(&pHead->listNodes, &sxm_cb_remove_deep_list_mref, (ptr)&mRef);
        }
    }
    return;
}

/*****************************************************************************//**
 * Checks an item existence in the desired cache (internal)
 * 
 * This function checks new Metadata in the selected cache.
 *
 * \param[in] pCache      Pointer to the Metadata cache to check the data in.
 * \param[in] entry       Pointer to the Metadata to check.
 * \param[in] bKeepLocked Keep the cache locked in case of ok
 * \param[out] pRow       Calculated row in case of ok
 *
 * \retval SXM_E_OK        Item is unique for the cache.
 * \retval SXM_E_STATE     Service is not running
 * \retval SXM_E_FAULT     NULL pointer parameter
 * \retval SXM_E_NO_MREF   The new data has an mRef = 0, nothing needed.
 * \retval SXM_E_CACHE_DUP A duplicate entry is already saved.
 ********************************************************************************/
static INT32 sxm_wbmd_check_data_cache_internal(SXM_WBMD_DATA_ENTRY_CACHE *pCache,
                                                SXM_WBMD_DATA_ENTRY *entry,
                                                BOOL bKeepLocked, INT32 *pRow)
{
    INT32 rc;
    /* validate service is running */
    if ((!IS_RUNNING()) || (gService == NULL)) {
        rc = SXM_E_STATE;
    }
    /* validate inputs */
    else if ((pCache == NULL) || (entry == NULL)) {
        rc = SXM_E_FAULT;
    }
    /* if new mRef sequence number is 0 then nothing to do */
    else if (SXM_GET_MREF_TRANSID(entry->mRef) == 0) {
        rc = SXM_E_NO_MREF;
    }
    else {
        INT32 row;
        WBMD_LIST_SEARCH_ARG sSearchArg;

        /* get cache row number for this entry */
        row = SXM_GET_MREF_WSID(entry->mRef);

        CACHE_LOCK();

        /* initialize duplicate indicator to FALSE before performing search */
        sSearchArg.bIsFound = FALSE;
        sSearchArg.mCriteria.entry = entry;
        /* check for duplicate, if the mRef and sig match an existing entry then this is a duplicate */
        rc = sxm_list_iterate(&pCache[row].listNodes, &sxm_cb_iterate_for_duplicate_buffered, &sSearchArg);
        if (rc != SXM_E_OK) {
            ERROR_PKT("Failed to iterate list (rc=%s)", sxm_sdk_format_result(rc));
        }
        else if (sSearchArg.bIsFound == TRUE) {
                rc = SXM_E_CACHE_DUP;
        }
        /* post processing depending on the caller data */
        if (rc == SXM_E_OK) {
            if (pRow != NULL) {
                *pRow = row;
            }
            /* unlock the cache if it was told so */
            if (bKeepLocked == FALSE) {
                CACHE_UNLOCK();
            }
        }
        else {
            CACHE_UNLOCK();
        }
    }
    return rc;
}

/*****************************************************************************//**
 * Checks an item existence in the desired cache for same mref and updates it with new data (internal)
 *
 * This function checks for same mfref in the selected cache and if it is found updates with new data.
 *
 * \param[in] pCache      Pointer to the Metadata cache to check the data in.
 * \param[in] entry       Pointer to the Metadata to check.
 *
 * \retval TRUE if item found and update took place, and FALSE otherwise.
 *
 ********************************************************************************/
static BOOL sxm_wbmd_update_data_cache_entry_if_same_mref_internal(SXM_WBMD_DATA_ENTRY_CACHE *pCache,
                                                SXM_WBMD_DATA_ENTRY *entry) {
    INT32 rc = FALSE;

    do {
        /* validate service is running */
        if ((!IS_RUNNING()) || (gService == NULL)) {
            break;
        }
        /* validate inputs */
        else if ((pCache == NULL) || (entry == NULL)) {
            break;
        }
        /* if new mRef sequence number is 0 then nothing to do */
        else if (SXM_GET_MREF_TRANSID(entry->mRef) == 0) {
            break;
        } else {
            INT32 row;
            WBMD_LIST_SEARCH_ARG sSearchArg;

            /* get cache row number for this entry */
            row = SXM_GET_MREF_WSID(entry->mRef);

            CACHE_LOCK();

            /* initialize duplicate indicator to FALSE before performing search */
            sSearchArg.bIsFound = FALSE;
            sSearchArg.mCriteria.entry = entry;
            /* check for mref match, if the mRef match an existing entry then update data  */
            rc = sxm_list_iterate(&pCache[row].listNodes, &sxm_cb_iterate_for_duplicate_mref_buffered, &sSearchArg);

            if (rc != SXM_E_OK) {
                ERROR_PKT("Failed to iterate list (rc=%s)", sxm_sdk_format_result(rc));
            } 
                
            if (sSearchArg.bIsFound) {
                rc = TRUE;
            }

            CACHE_UNLOCK();
        }
    } while(0);

    return rc;
}


/*****************************************************************************//**
 * Checks an item existence in the action cache (internal)
 * 
 * This function checks new Action in the Action cache.
 *
 * \param[in] pCache      Pointer to the Action cache to check the data in.
 * \param[in] entry       Pointer to the Action to check.
 * \param[in] bKeepLocked Keep the cache locked in case of ok
 * \param[out] pRow       Calculated row in case of ok
 *
 * \retval SXM_E_OK        Item is unique for the cache.
 * \retval SXM_E_STATE     Service is not running
 * \retval SXM_E_FAULT     NULL pointer parameter
 * \retval SXM_E_NO_MREF   The new data has an mRef = 0, nothing needed.
 * \retval SXM_E_CACHE_DUP A duplicate entry is already saved.
 ********************************************************************************/
static INT32 sxm_wbmd_check_action_cache_internal(SXM_WBMD_ACT_DATA_ENTRY_CACHE *pCache,
                                                SXM_WBMD_ACT_DATA_ENTRY *entry,
                                                BOOL bKeepLocked, INT32 *pRow)
{
    INT32 rc;
    /* validate service is running */
    if (gService == NULL) {
        rc = SXM_E_STATE;
    }
    /* validate inputs */
    else if ((pCache == NULL) || (entry == NULL)) {
        rc = SXM_E_FAULT;
    }
    /* if new mRef sequence number is 0 then nothing to do */
    else if (SXM_GET_MREF_TRANSID(entry->mRef) == 0) {
        rc = SXM_E_NO_MREF;
    }
    else {
        INT32 row;
        WBMD_ACT_LIST_SEARCH_ARG sSearchArg;

        /* get cache row number for this entry */
        row = SXM_GET_MREF_WSID(entry->mRef);

        ACT_CACHE_LOCK();

        /* initialize duplicate indicator to FALSE before performing search */
        sSearchArg.bIsFound = FALSE;
        sSearchArg.mCriteria.entry = entry;
        /* check for duplicate, if the mRef and sig match an existing entry then this is a duplicate */
        rc = sxm_list_iterate(&pCache[row].listNodes, &sxm_cb_iterate_act_for_duplicate_buffered, &sSearchArg);
        if (rc != SXM_E_OK) {
            ERROR_PKT("Failed to iterate list (rc=%s)", sxm_sdk_format_result(rc));
        }
        else if (sSearchArg.bIsFound == TRUE) {
                rc = SXM_E_CACHE_DUP;
        }
        /* post processing depending on the caller data */
        if (rc == SXM_E_OK) {
            if (pRow != NULL) {
                *pRow = row;
            }
            /* unlock the cache if it was told so */
            if (bKeepLocked == FALSE) {
                ACT_CACHE_UNLOCK();
            }
        }
        else {
            ACT_CACHE_UNLOCK();
        }
    }
    return rc;
}

/*****************************************************************************//**
 * Checks an item existence in the desired cache.
 * 
 * This function checks new Metadata in the selected cache.
 *
 * \param[in] pCache      Pointer to the Metadata cache to check the data in.
 * \param[in] entry       Pointer to the Metadata to check.
 *
 * \retval SXM_E_OK        Item is unique for the cache.
 * \retval SXM_E_FAULT     Invalid input to the function.
 * \retval SXM_E_NO_MREF   The new data has an mRef = 0, nothing needed.
 * \retval SXM_E_CACHE_DUP A duplicate entry is already saved.
 ********************************************************************************/
INT32 sxm_wbmd_check_data_cache(SXM_WBMD_DATA_ENTRY_CACHE *pCache, SXM_WBMD_DATA_ENTRY *entry) {
    return sxm_wbmd_check_data_cache_internal(pCache, entry, FALSE, NULL);
}

/*****************************************************************************//**
 * Checks an item with the same mref existence in the desired cache. If it does update with new data
 * 
 * This function checks same mref in the selected cache and if finds it updates it with new data.
 *
 * \param[in] pCache      Pointer to the Metadata cache to check the data in.
 * \param[in] entry       Pointer to the Metadata to check/update.
 *
 * \retval TRUE if item found and update took place, and FALSE otherwise.
 ********************************************************************************/
BOOL sxm_wbmd_update_data_cache_entry_if_same_mref(SXM_WBMD_DATA_ENTRY_CACHE *pCache, SXM_WBMD_DATA_ENTRY *entry) {
    return sxm_wbmd_update_data_cache_entry_if_same_mref_internal(pCache, entry);
}

/*****************************************************************************//**
 * Checks an item existence in the action cache.
 * 
 * This function checks new Action in the Action cache.
 *
 * \param[in] pCache      Pointer to the Action cache to check the data in.
 * \param[in] entry       Pointer to the Action to check.
 *
 * \retval SXM_E_OK        Item is unique for the cache.
 * \retval SXM_E_FAULT     Invalid input to the function.
 * \retval SXM_E_NO_MREF   The new data has an mRef = 0, nothing needed.
 * \retval SXM_E_CACHE_DUP A duplicate entry is already saved.
 ********************************************************************************/
INT32 sxm_wbmd_check_action_cache(SXM_WBMD_ACT_DATA_ENTRY_CACHE *pCache, SXM_WBMD_ACT_DATA_ENTRY *entry) {
    return sxm_wbmd_check_action_cache_internal(pCache, entry, FALSE, NULL);
}


/*****************************************************************************//**
 * Checks an item existence in the desired extended cache.
 * 
 * This function checks new Metadata in the selected extended cache.
 *
 * \param[in] pCache      Pointer to the Metadata cache to check the data in.
 * \param[in] sig        signature of the extended data 
 *
 * \retval SXM_E_OK        Item is unique for the cache.
 * \retval SXM_E_FAULT     Invalid input to the function.
  *\retval SXM_E_INVAL     Invalid eSid 
 * \retval SXM_E_NO_MREF   The new data has an mRef = 0, nothing needed.
 * \retval SXM_E_CACHE_DUP A duplicate entry is already saved.
 ********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
INT32 sxm_wbmd_check_ext_data_cache(SXM_WBMD_EXT_DATA_ENTRY_CACHE *pExtCache, UINT16 eSid, UINT32 sig) {
    INT32 rc;
    
    /* validate service is running */
    if ((!IS_RUNNING()) || (gService == NULL)) {
        rc = SXM_E_STATE;
    }
    /* validate inputs */
    else if (pExtCache == NULL) {
        rc = SXM_E_FAULT;
    }
    else if ((eSid < SXM_ARCH_NUM_EXT_SAT_SIDS) || (eSid >= SXM_ARCH_NUM_EXT_IP_SIDS)) {
        rc = SXM_E_INVAL; 
    }
    else {

        WBMD_EXT_LIST_SEARCH_ARG sSearchArg;

        EXT_CACHE_LOCK();

        /* initialize duplicate indicator to FALSE before performing search */
        sSearchArg.bIsFound = FALSE;
        sSearchArg.mCriteria.sig = sig;
        /* check for duplicate, if the mRef and sig match an existing entry then this is a duplicate */
        rc = sxm_list_iterate(&pExtCache[EXT_PG_CUT_ESID_TO_ESID_INDEX(eSid)].listNodes, 
                    &sxm_cb_ext_iterate_for_duplicate_buffered, &sSearchArg);
        if (rc != SXM_E_OK) {
            ERROR_PKT("Failed to iterate list (rc=%s)", sxm_sdk_format_result(rc));
        }
        else if (sSearchArg.bIsFound == TRUE) {
            rc = SXM_E_CACHE_DUP;
        }

        EXT_CACHE_UNLOCK();
        
    }

    return rc;

}
#endif

/*****************************************************************************//**
 * Save an item in the desired cache
 * 
 * This function saves new Metadata in the selected cache.
 *
 * \param[in] pCache    Pointer to the Metadata cache to save the data in.
 * \param[in] entry     Pointer to the Metadata to save.
 * \param[in] bReuseEntry  Allows function to reuse the memory addressed by \p entry
 * \param[in] cacheType Cache type to be used for entry storage
 *
 * \retval SXM_E_OK        Data saved successfully.
 * \retval SXM_E_STATE     Service is not running
 * \retval SXM_E_FAULT     NULL pointer parameter
 * \retval SXM_E_NO_MREF   The new data has an mRef = 0, nothing saved.
 * \retval SXM_E_CACHE_DUP A duplicate entry is already saved.
 * \retval SXM_E_NOMEM     No memory is available to save the entry.
 *
 ********************************************************************************/
INT32 sxm_wbmd_save_data_cache(SXM_WBMD_DATA_ENTRY_CACHE *pCache,
                              SXM_WBMD_DATA_ENTRY *entry,
                              BOOL bReuseEntry,
                              SXM_WBMD_CACHE_TYPE_SPECIFIER cacheType)
{
    INT32 rc, row;
    SXM_NOW_PLAYING_TYPE nowPlay;
    wbmdService *service = gService;
    
    
    if (IS_RUNNING()) {
    rc = sxm_wbmd_check_data_cache_internal(pCache, entry, TRUE, &row);
    if (rc == SXM_E_OK) {
        /* at this point the cache is locked */
        switch (0) { default: {
            SXM_WBMD_DATA_ENTRY *newEntry;
            const UINT32 mRef = entry->mRef;
            BOOL triggerSent = FALSE;
            /* point to start of cache */
            SXM_WBMD_DATA_ENTRY_CACHE *pHead = &pCache[row];

            if (bReuseEntry == FALSE) {
                /* create a new entry and add at the beginning of the cache row, then age older entries */
                newEntry = (SXM_WBMD_DATA_ENTRY *)sxm_list_allocate(sizeof(*newEntry));
            if (newEntry == NULL) {
                    ERROR_PKT("SXM_WBMD_DATA_ENTRY allocation failed");
                rc = SXM_E_NOMEM;
                break;
            }
                *newEntry = *entry;
            }
            else {
                newEntry = entry;
            }
                
            /* initialize data entry */
            newEntry->tmCacheCount = 0U;
            /* set up for shallow or deep cache storage of new entry */
            if (cacheType == SHALLOW_CACHE) {
                newEntry->cacheAge = WBMD_DATA_SHALLOW_CACHE_DEPTH + 1;
                newEntry->cacheFlag = FALSE;
            } else {
                newEntry->cacheAge = 0U;
                newEntry->cacheFlag = TRUE;
                /* timestamp new entry (only relevant to deep cache) */
                    newEntry->timestamp = service->curTimerValue;
            }

            if (sxm_list_first(&pHead->listNodes) == NULL) {
                rc = sxm_list_create(&pHead->listNodes, SXM_LIST_PREALLOCATED);
                if (rc != SXM_E_OK) {
                    ERROR_PKT("List creation failed (rc=%d)", rc);
                    if (bReuseEntry == FALSE) {
                        sxm_list_free(newEntry);
                    }
                    break;
                }
            }

            rc = sxm_list_add(&pHead->listNodes, newEntry, TRUE, NULL);
            if (rc != SXM_E_OK) {
                ERROR_PKT("Failed to add entry to the list (rc=%d)", rc);
                if (bReuseEntry == FALSE) {
                sxm_list_free(newEntry);
                }
                break;
            }

            /* if the application needs to know about the data decoupled from MREF trigger,
               then use this callback */
                if (((service->filter & SXM_WBMD_FILTER_DATA) != 0) && (service->request != NULL)) {
                CACHE_UNLOCK();
                    service->request(SXM_WBMD_DATA_NOTIFICATION + SXM_GET_MREF_TYPE(mRef), mRef);
                CACHE_LOCK();
            }

            NOW_PLAYING_READ(nowPlay);
            /* new item added, is there a pending Trigger to send for this mRef ? */
            if ((mRef == pHead->mrefMsg[SXM_TRIGGER_CACHE].mRef) && 
                (pHead->mrefMsg[SXM_TRIGGER_CACHE].pending == TRUE))
            {
                /* if there is a pending Trigger then get any associated Program and Segment
                   Mrefs saved with the Trigger and save them with the Cut data */
                sxm_wbmd_cut_update_cache_mref_data((UINT16)row, 
                                                    mRef, 
                                                    pHead->mrefMsg[SXM_TRIGGER_CACHE].assocSGmRef, 
                                                    pHead->mrefMsg[SXM_TRIGGER_CACHE].assocPGmRef);
                pHead->mrefMsg[SXM_TRIGGER_CACHE].pending = FALSE;
                pHead->mrefMsg[SXM_TRIGGER_CACHE].pendmRef = 0;
                triggerSent = TRUE;

                /* inform audio cache update */
                CACHE_UNLOCK();
                sxm_wbmd_notify_audio_new_cache_entry(mRef);

                if (SXM_GET_MREF_TYPE(mRef) == SXM_CUT_MREF_TYPE) {
                    sxm_wbmd_cut_invoke_hla_audio_callback(SXM_WBMD_TYPE_NOTIFICATION + 
                                        (SXM_CUT_MREF_TYPE * (SXM_NON_ACTION_CACHE_TYPE_MAX)) +
                                        SXM_TRIGGER_CACHE, 
                                        (int)mRef);
                }
                
                /* notify app if a notification callback is available */
                    if (service->request != NULL) {
                        service->request(SXM_WBMD_TYPE_NOTIFICATION + 
                                        (SXM_GET_MREF_TYPE(mRef) * (SXM_NON_ACTION_CACHE_TYPE_MAX)) +
                                        SXM_TRIGGER_CACHE, 
                                        mRef);
                        service->request(SXM_WBMD_TYPE_ALL_TRIGGER_SENT, mRef);
                    pHead->mrefMsg[SXM_TRIGGER_CACHE].notifiedmRef = mRef;
                }
                CACHE_LOCK();
            }
            /* if data is for Now Playing cache then we may want to inform app, this will override the 
               trigger update in the above code, no need to inform the app twice */
            if ((nowPlay.mRef[SXM_GET_MREF_TYPE(mRef)] == mRef) && 
                (nowPlay.pending[SXM_GET_MREF_TYPE(mRef)] == TRUE) && 
                    (service->request != NULL)) {
                nowPlay.pending[SXM_GET_MREF_TYPE(mRef)] = FALSE;
                NOW_PLAYING_WRITE(nowPlay);
                /* if calbacks are enabled for individual objects (Cut, Segment, Program) then
                   perform the appropriate callback */
                    if ((service->filter & SXM_WBMD_FILTER_INDIVIDUAL_MREF_CB) == 0) {
                    CACHE_UNLOCK();
                        service->request(SXM_WBMD_TYPE_NOTIFICATION + 
                                        (SXM_GET_MREF_TYPE(mRef) * SXM_NON_ACTION_CACHE_TYPE_MAX) +
                                        SXM_NOW_PLAY_CACHE, 
                                        mRef);
                    CACHE_LOCK();
                }
                /* always perform the All Play Now callback when an object is found */
                CACHE_UNLOCK();
                    service->request(SXM_WBMD_TYPE_ALL_PLAY_NOW_SENT, mRef);
                CACHE_LOCK();
                pHead->mrefMsg[SXM_TRIGGER_CACHE].notifiedmRef = mRef;
            }
            /* new item added, is there a pending Arm to send for this mRef ? */
            if ((mRef == pHead->mrefMsg[SXM_ARM_CACHE].mRef) && 
                (pHead->mrefMsg[SXM_ARM_CACHE].pending == TRUE)) {
                /* check to see if pending Trigger just sent as that will make Arm unnecessary */
                if (triggerSent == FALSE) {
                    /*  first calculate correct offset, make sure time is not negative! */
                    const UINT32 timeNow = (UINT32)sxm_time_now();
                    if (timeNow > pHead->mrefMsg[SXM_ARM_CACHE].mRefData.offset) {
                        pHead->mrefMsg[SXM_ARM_CACHE].mRefData.offset = 0;
                        pHead->mrefMsg[SXM_ARM_CACHE].pending = FALSE;
                        pHead->mrefMsg[SXM_ARM_CACHE].pendmRef = 0;
                        break;
                    }
                    pHead->mrefMsg[SXM_ARM_CACHE].mRefData.offset =
                        pHead->mrefMsg[SXM_ARM_CACHE].mRefData.offset - timeNow;
                    pHead->mrefMsg[SXM_ARM_CACHE].pending = FALSE;
                    pHead->mrefMsg[SXM_ARM_CACHE].pendmRef = 0;

                        if (service->request != NULL) {
                        CACHE_UNLOCK();
                            service->request(SXM_WBMD_TYPE_NOTIFICATION + 
                                            (SXM_GET_MREF_TYPE(mRef) * SXM_NON_ACTION_CACHE_TYPE_MAX) +
                                            SXM_ARM_CACHE, 
                                            mRef);
                        CACHE_LOCK();
                        pHead->mrefMsg[SXM_ARM_CACHE].notifiedmRef = mRef;
                    }
                    
                    if (SXM_GET_MREF_TYPE(mRef) == SXM_CUT_MREF_TYPE) {
                        sxm_wbmd_cut_invoke_hla_audio_callback(SXM_WBMD_TYPE_NOTIFICATION + 
                                            (SXM_CUT_MREF_TYPE * SXM_NON_ACTION_CACHE_TYPE_MAX) +
                                            SXM_ARM_CACHE, 
                                            (int)mRef);
                    }
                }
                /* if pending Trigger is sent for given MRef then no need for pending Arm message */
                else {
                    pHead->mrefMsg[SXM_ARM_CACHE].pending = FALSE;
                    pHead->mrefMsg[SXM_ARM_CACHE].pendmRef = 0U;
                }
            }
            /* new item added, prune short term entries */
            rc = sxm_list_iterate(&pHead->listNodes, &sxm_cb_prune_shallow_list, NULL);
            if (rc != SXM_E_OK) {
                ERROR_PKT("List iteration failed (rc=%d)", rc);
            }
        }}
        CACHE_UNLOCK();
    }
    }else {
        rc = SXM_E_STATE;
    }
    return rc;
}


/*****************************************************************************//**
 * Save an item in the desired cache
 * 
 * This function saves new Metadata in the selected cache.
 *
 * \param[in] pCache    Pointer to the Metadata cache to save the data in.
 * \param[in] entry     Pointer to the Metadata to save.
 * \param[in] bReuseEntry  Allows function to reuse the memory addressed by \p entry
 * \param[in] cacheType Cache type to be used for entry storage
 *
 * \retval SXM_E_OK        Data saved successfully.
 * \retval SXM_E_STATE     Service is not running
 * \retval SXM_E_FAULT     NULL pointer parameter
 * \retval SXM_E_CACHE_DUP A duplicate entry is already saved.
 * \retval SXM_E_NOMEM     No memory is available to save the entry.
 *
 ********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
INT32 sxm_wbmd_save_ext_data_cache(SXM_WBMD_EXT_DATA_ENTRY_CACHE *pExtCache, SXM_WBMD_EXT_DATA_ENTRY *pExtEntry, SXMTime_t receptionTime)
{
    INT32 rc;

    /* at this point the cache is locked */
     EXT_CACHE_LOCK();
    
    switch (0) { default: {
        SXM_WBMD_EXT_DATA_ENTRY *pNewExtEntry;
        
        /* point to start of cache */
        SXM_WBMD_EXT_DATA_ENTRY_CACHE *pHead = &pExtCache[EXT_PG_CUT_ESID_TO_ESID_INDEX(pExtEntry->eSid)];

       /* create a new entry and add at the beginning of the cache row */
       pNewExtEntry = (SXM_WBMD_EXT_DATA_ENTRY *)sxm_list_allocate(sizeof(*pNewExtEntry));
        if (pNewExtEntry == NULL) {
                ERROR_PKT("SXM_WBMD_EXT_DATA_ENTRY allocation failed");
            rc = SXM_E_NOMEM;
            break;
        }
        *pNewExtEntry = *pExtEntry;

        /* Is there current a list ? */
        if (sxm_list_first(&pHead->listNodes) == NULL) {
            /* Need to create a list */
            rc = sxm_list_create(&pHead->listNodes, SXM_LIST_PREALLOCATED);
            if (rc != SXM_E_OK) {
                ERROR_PKT("Ext List creation failed (rc=%d)", rc);
                sxm_list_free(pNewExtEntry);
                break;
            }
        }

        /* add entry to the list at the top */
        pNewExtEntry->newExtractStatus = TRUE;

        /* lets time stamp the entry */
        pNewExtEntry->receptionTime = receptionTime;
        
        rc = sxm_list_add(&pHead->listNodes, pNewExtEntry, TRUE, NULL);
        if (rc != SXM_E_OK) {
            ERROR_PKT("Failed to add ext entry to the list (rc=%d)", rc);
            sxm_list_free(pNewExtEntry);
            break;
        }
   
    }}
    
    EXT_CACHE_UNLOCK();

    return rc;
        
}
#endif

/*****************************************************************************//**
 * Save an item in the action cache
 * 
 * This function saves new Action in the Action cache. If action mref is already in cache it just 
 * updates with new data.
 *
 * \param[in] pActCache    Pointer to the Action cache to save the data in.
 * \param[in] pActEntry    Pointer to the Action to save.
 *
 * \retval SXM_E_OK        Data saved successfully.
 * \retval SXM_E_STATE     Service is not running
 * \retval SXM_E_FAULT     NULL pointer parameter
 * \retval SXM_E_CACHE_DUP A duplicate entry is already saved.
 * \retval SXM_E_NOMEM     No memory is available to save the entry.
 *
 ********************************************************************************/
INT32 sxm_wbmd_save_act_data_cache(SXM_WBMD_ACT_DATA_ENTRY_CACHE *pActCache, SXM_WBMD_ACT_DATA_ENTRY *pActEntry) {
    INT32 rc = SXM_E_OK;
    SXM_WBMD_ACT_DATA_ENTRY *pNewActEntry;
    BOOL needToAddNewEntry = TRUE;
    
    SXMListEntry *pEntry;
    
    /* at this point the cache is locked */
    ACT_CACHE_LOCK();
    
    switch (0) { default: {
                                                          
        /* point to start of cache */
        SXM_WBMD_ACT_DATA_ENTRY_CACHE *pHead = &pActCache[SXM_GET_MREF_WSID(pActEntry->mRef)];
        
        /* go through cache and look if have entry with the same mref. If do just update data without creating new entry */
        pEntry = sxm_list_first(&pHead->listNodes);
        while(pEntry != NULL) {
            SXM_WBMD_ACT_DATA_ENTRY *pListActDataEntry = ((SXM_WBMD_ACT_DATA_ENTRY *)sxm_list_data(pEntry));
            if (pListActDataEntry->mRef == pActEntry->mRef) {
                /* copy udated entry data */
                *pListActDataEntry = *pActEntry;
                /* update timestamp */
                pListActDataEntry->timestamp = sxm_time_now_utc();
                needToAddNewEntry = FALSE;
                break;
            }
            pEntry = sxm_list_next(pEntry);
        }
                              
        /* add new only if don't have one on the list with matching mref */
        if (needToAddNewEntry) {
            /* create a new entry and add at the beginning of the cache row */
            pNewActEntry = (SXM_WBMD_ACT_DATA_ENTRY *)sxm_list_allocate(sizeof(*pNewActEntry));
            if (pNewActEntry == NULL) {
                ERROR_PKT("SXM_WBMD_ACT_DATA_ENTRY allocation failed");
                rc = SXM_E_NOMEM;
                break;
            }
            *pNewActEntry = *pActEntry;

            /* Is there current a list ? */
            if (sxm_list_first(&pHead->listNodes) == NULL) {
                /* Need to create a list */
                rc = sxm_list_create(&pHead->listNodes, SXM_LIST_PREALLOCATED);
                if (rc != SXM_E_OK) {
                    ERROR_PKT("Ext List creation failed (rc=%d)", rc);
                    sxm_list_free(pNewActEntry);
                    break;
                }
            }

            /* lets time stamp the entry */
            pNewActEntry->timestamp = sxm_time_now_utc();

            rc = sxm_list_add(&pHead->listNodes, pNewActEntry, TRUE, NULL);

            if (rc != SXM_E_OK) {
                ERROR_PKT("Failed to add action entry to the list (rc=%d)", rc);
                sxm_list_free(pNewActEntry);
                break;
            }

        }
    }}
    
    ACT_CACHE_UNLOCK();

    return rc;  
}


/*****************************************************************************//**
 * Pushed stashed data kept by the provided list to the corresponding cache
 * 
 * \param[in] pList     The list of stashed items to push
 * \param[in] pCache    Pointer to the Metadata cache to save the data in.
 * \param[in] cacheType Cache type to be used for entry storage
 * \param[in] pCallback The optional callback which is called for each moved
 *                      entry if provided.
 *
 ********************************************************************************/
INT32 sxm_wbmd_protocol_push_stashed_data(SXMList *pList,
                                          SXM_WBMD_DATA_ENTRY_CACHE *pCache,
                                          SXM_WBMD_CACHE_TYPE_SPECIFIER cacheType,
                                          WbmdStashedItemSaveCallback pCallback)
{
    INT32 rc = SXM_E_OK;
    SXMListEntry *pEntry;
    SXM_WBMD_CACHE_TYPE_SPECIFIER cacheTypeToUse; 

    DEBUG_PKT("Pushing stashed items");
    while ((pEntry = sxm_list_first(pList)) != NULL) {
        SXM_WBMD_DATA_ENTRY * const entry = (SXM_WBMD_DATA_ENTRY*)sxm_list_data(pEntry);
        /* detach the entry */
        (void) sxm_list_remove(pList, pEntry);
        
        if (is_sid_marked_for_deep_cache_storage(SXM_GET_MREF_WSID(entry->mRef))) {
            cacheTypeToUse = DEEP_CACHE;
        } else {
            cacheTypeToUse = cacheType;
        }
        
        /* save it to the cache */
        rc = sxm_wbmd_save_data_cache(pCache, entry, TRUE, cacheTypeToUse);

        if (rc != SXM_E_OK) {
            if ((rc == SXM_E_CACHE_DUP) || (rc == SXM_E_NO_MREF)) {
                DEBUG_PKT("Nothing to do, skip MREF entry %u (%s)",
                    entry->mRef, sxm_sdk_format_result(rc));
                rc = SXM_E_OK;
            }
            else {
                ERROR_PKT("Failed to push mref entry %u to the cache (%s)",
                    entry->mRef, sxm_sdk_format_result(rc));
            }
            sxm_list_free(entry);
        }
        else {
            if (pCallback != NULL) {
                pCallback(entry);
            }
        }
    }
    return rc;
}

#if SXM_USE_WBMD_EXT_IP
/*****************************************************************************//**
 * Pushed stashed ext data kept by the provided list to the corresponding cache
 * 
 * \param[in] pList     The list of stashed items to push
 * \param[in] pCache    Pointer to the Metadata cache to save the data in.
 * \param[in] pCnt      Count of entries pushed.
 * \param[in] request   Callback pointer
 *
 ********************************************************************************/
INT32 sxm_wbmd_protocol_push_stashed_ext_data(SXMList *pList,           
                                              SXM_WBMD_EXT_DATA_ENTRY_CACHE *pCache,
                                              INT32 *pCnt,
                                              SXMWBMDRequestCallback request) {
    INT32 rc = SXM_E_OK;
    SXMListEntry *pEntry;
    SXMTime_t receptionTime = sxm_time_now_utc();
    SXM_WBMD_CALLBACK_TYPE cbType;
    UINT32 *pListOfPlayTimes = NULL;
    UINT32 numOfPlayTimesOnList = 0;
    BOOL playTimeOnListFlag;
    UINT32 i;
    BOOL doingCutList = FALSE;
    UINT32 sig;

    DEBUG_PKT("Pushing ext stashed items");

    (*pCnt) = 0;

    /* determine if doing cut or program list */
    if (pCache == &extCutDataCache[0]) {
        doingCutList = TRUE;
    }

    pListOfPlayTimes = sxe_calloc((size_t)sxm_list_size(pList), sizeof(UINT32));

    pEntry = sxm_list_first(pList);

    while (pEntry != NULL) {
        SXM_WBMD_EXT_DATA_ENTRY * const entry = (SXM_WBMD_EXT_DATA_ENTRY *)sxm_list_data(pEntry);
        
        /* calculate a signature for this entry for easier comparsion with other entry in the cache  */
        if (doingCutList) {
            sig = sxm_crc32_calculate(&entry->extData.extCutEntry, sizeof(entry->extData.extCutEntry));
            /* Is the entry currently stored in the cache ? */
            rc = sxm_wbmd_check_ext_data_cache(&extCutDataCache[0], entry->extData.extCutEntry.eSid, sig);
        } else {
            sig = sxm_crc32_calculate(&entry->extData.extPgEntry, sizeof(entry->extData.extPgEntry));
            /* Is the entry currently stored in the cache ? */
            rc = sxm_wbmd_check_ext_data_cache(&extPgDataCache[0], entry->extData.extPgEntry.eSid, sig);
        }
 
        /* if entry unique go ahead and add */
        if (rc == SXM_E_OK) {

            /* save it to the cache */
            rc = sxm_wbmd_save_ext_data_cache(pCache, entry, receptionTime);

            if (rc == SXM_E_OK) {

                /* update count of entries added to cache */
                (*pCnt)++;

                /* is list allocated and entry play time not 0 and unique compared to already reported times */
                if (pListOfPlayTimes) {
                    playTimeOnListFlag = FALSE;
                    /* check if have this playTime already on the list */
                    for (i = 0; (i < numOfPlayTimesOnList) && (!playTimeOnListFlag); i++) {
                        if (pListOfPlayTimes[i] == entry->playTime) {
                            playTimeOnListFlag = TRUE;
                        }
                    }
                    /* if unque playTime handle callback */
                    if (!playTimeOnListFlag) {
                        /* add new play time to the list */
                        pListOfPlayTimes[numOfPlayTimesOnList++] = entry->playTime;

                        /* let the application know of the new entry added to ext table */
                        if (request != NULL) {
                            if (pCache == extCutDataCache) {
                                cbType = SXM_WBMD_TYPE_EXT_CUT_UPDATED;
                            } else {
                                cbType = SXM_WBMD_TYPE_EXT_PROGRAM_UPDATED;
                            }
                            request(cbType, entry->playTime);
                        }
                    }                   
                } else {
                    ERROR_PKT("Failed to allocate memory for  pListOfPlayTimes(rc=%s)",
                              sxm_sdk_format_result(rc));
                }
            } else {
                ERROR_PKT("Failed to push esid entry %u to the cache (rc=%s)",
                          entry->eSid, sxm_sdk_format_result(rc));
            }
        }

        /* transition through the list */
        pEntry = sxm_list_next(pEntry);
    }

    /* free temp list of playTimes */
    if (pListOfPlayTimes) {
        sxe_free(pListOfPlayTimes);
    }
    
    return rc;
}
#endif
/*****************************************************************************//**
 * Pushed stashed action data kept by the provided list to the action cache
 * 
 * \param[in] pList     The list of stashed items to push
 * \param[in] pCache    Pointer to the Action cache to save the data in.
 * \param[in] pCallback The optional callback which is called for each moved
 *                      entry if provided.
 *
 ********************************************************************************/
INT32 sxm_wbmd_protocol_push_stashed_act_data(SXMList *pList,
                                              SXM_WBMD_ACT_DATA_ENTRY_CACHE *pCache,
                                              WbmdStashedActItemSaveCallback pCallback) {
    INT32 rc = SXM_E_OK;
    SXMListEntry *pEntry;
    DEBUG_PKT("Pushing stashed action items");
    while ((pEntry = sxm_list_first(pList)) != NULL) {
        SXM_WBMD_ACT_DATA_ENTRY * const entry = (SXM_WBMD_ACT_DATA_ENTRY *)sxm_list_data(pEntry);
        
        /* detach the entry from list passed in */
        (void)sxm_list_remove(pList, pEntry);

        /* save it to the cache */
        rc = sxm_wbmd_save_act_data_cache(pCache, entry);
        if (rc != SXM_E_OK) {
            ERROR_PKT("Failed to push mref entry %u to the cache (rc=%s)",
                      entry->mRef, sxm_sdk_format_result(rc));
        } else {
            if (pCallback != NULL) {
                pCallback(entry);
            }
        }

        /* free memory associated with list entry that was detached above from list passed in */
        sxm_list_free(entry);
    }
    return rc;
}
/*******************************************************************************//**
 * This function sends diagnostic error messages to the request callback function.   
 *
 * If the diagnostic filter is enabled and the service request callback is defined
 * the call the callback with the given error code in the "param" field.
 *
 * \param  errorCode    Error code to pass to the callback.
 *
 ***********************************************************************************/
void sxm_wbmd_protocol_diagnostic(UINT16 errorCode) {

    wbmdService *service = gService;

    if (IS_RUNNING()) {
        if (service->filter & SXM_WBMD_FILTER_BAD_MREF) {
            if (service->request != NULL) {
                service->request(SXM_WBMD_TYPE_ERROR_NOTIFICATION, errorCode);
            }
        }
    }
    return;
}

/*******************************************************************************//**
 * This function checks for the existence of the given argument in the list.
 *
 * This is a list callback function. It is used when looking for Program and Segment
 * items that may be deleted from the Deep Cache. The selected list of Data Entry items is 
 * scanned and the MRef passed in as arg is searched for in the list.
 *
 * \param[in]    list       Pointer to message data.
 * \param[in]    entry      Pointer to the current entry in the list to examine.
 * \param[in]    arg        Pointer to the data to look for, in this case an \ref MREF_FOUND_STRUCT.
 *
 * \retval       TRUE       Item to look for was found.
 * \retval       FALSE      Item to look for was not found.
 *
***********************************************************************************/
static INT32 sxe_cb_check_for_item(SXMList *list, SXMListEntry *entry, ptr arg) {
    SXM_WBMD_DATA_ENTRY *currEntry = (SXM_WBMD_DATA_ENTRY *)sxm_list_data(entry);
    WBMD_LIST_SEARCH_ARG *pArg = (WBMD_LIST_SEARCH_ARG *)arg;

    UNUSED_VAR(list);

    if ((currEntry != NULL) && (currEntry->cacheFlag == TRUE)) {
        if ((currEntry->assocPGmRef == pArg->mCriteria.mRef) ||
            (currEntry->assocSGmRef == pArg->mCriteria.mRef))
        {
                pArg->bIsFound = TRUE;
            }
        }

    return (pArg->bIsFound == TRUE) ? FALSE : TRUE;
}

/*******************************************************************************//**
 * This function finds and deletes unneeded Program and Segment data from the Deep Cache.
 *
 * This function is used when looking for Program and Segment items that may be 
 * deleted from the Deep Cache. It iterates through the list of Cuts, looking for Cuts
 * with associated Program or Segment Mrefs matching the input Mref. If a match was found
 * then return a TRUE to indicate the item associated with the input Mref is still in
 * the Deep Cache and should not be deleted.
 *
 * \param[in]    list       Pointer to list of Cut data.
 * \param[in]    mRef       The Mref to search for.
 *
 * \retval       TRUE       Item to look for was found.
 * \retval       FALSE      Item to look for was not found.
 *
***********************************************************************************/
static BOOL sxe_check_associated_item_for_deletion(SXMList *list, UINT32 mRef) {
    BOOL rc = TRUE;

    /* if there is no valid associated Program Mref then do not do this check */
    if (mRef != 0U) {
        WBMD_LIST_SEARCH_ARG sArg;
        sArg.mCriteria.mRef = mRef;
        sArg.bIsFound = FALSE;
        (void)sxm_list_iterate(list, &sxe_cb_check_for_item, &sArg);
        rc = sArg.bIsFound;
    }
    return rc;
}

/*******************************************************************************//**
 * This function processes Ephemeral Cut messages.
 *
 * An ephemeral cut mref is always saved as the current Live trigger mref for the 
 * given SID. If it is for the SID now playing then the mref is also saved as the
 * now playing mref. When this function is called, make it act like a trigger
 * was received.
 *
 * \param[in]    mRef       The Mref to search for.
 *
***********************************************************************************/
static void sxm_wbmd_process_ephemeral(wbmdService *service, UINT32 mRef) {
    UINT16 sid;
    CURRENT_AUDIO_MODE curMode = AUDIO_MODE_LIVE_AUDIO_ACTIVE;
    SXM_NOW_PLAYING_TYPE nowPlay;
    UINT32 mrefAssociation;
    UINT32 cbOffset, cbOffsetAll;
    cbOffset = cbOffsetAll = 0;

    /* get values needed to pass to function to handle trigger msg */
    sid = SXM_GET_MREF_WSID(mRef);

    /* if this is a repeat or this MRef also happens to be associated with
       a previous Trigger MRef then nothing to do */
    if (cutDataCache[sid].mrefMsg[SXM_TRIGGER_CACHE].mRef != mRef) {
        mrefAssociation = (SXM_MREF_EPHEMERAL_VALID | SXM_MREF_ASSOC_LIVE_VALID_FLAG);

        NOW_PLAYING_READ(nowPlay);
        if (nowPlay.sid != sid) {
            cbOffset = SXM_WBMD_TYPE_NOTIFICATION + (SXM_CUT_MREF_TYPE * SXM_NON_ACTION_CACHE_TYPE_MAX);
            cbOffsetAll = SXM_WBMD_TYPE_ALL_TRIGGER_SENT;
        }

        /* if ephemeral cut is for the current channel and we are in Live mode
           then update the Now Playing cache with ephemeral data */
        sxm_audio_mode_tracker_get_active_mode(&curMode);
        if ((curMode == AUDIO_MODE_LIVE_AUDIO_ACTIVE) && (sid == nowPlay.sid) && (nowPlay.mRef[SXM_CUT_MREF_TYPE] != mRef)) {
            mrefAssociation |= SXM_MREF_ASSOC_PLAYPOINT_VALID;
            nowPlay.mRef[SXM_CUT_MREF_TYPE] = mRef;
            nowPlay.mrefAssociation = mrefAssociation;
            NOW_PLAYING_WRITE(nowPlay);
            if ((service->filter & SXM_WBMD_FILTER_INDIVIDUAL_MREF_CB) == 0) {
                cbOffset = SXM_WBMD_TYPE_NOTIFICATION + ((SXM_CUT_MREF_TYPE * SXM_NON_ACTION_CACHE_TYPE_MAX) + SXM_NOW_PLAY_CACHE);
            } else {
                cbOffset = 0;
            }
            cbOffsetAll = SXM_WBMD_TYPE_ALL_PLAY_NOW_SENT;
        }

        /* save Ephemeral Cut as last Live Trigger */
        CACHE_LOCK();
        cutDataCache[sid].mrefMsg[SXM_TRIGGER_CACHE].mRef = mRef;
        cutDataCache[sid].mrefMsg[SXM_TRIGGER_CACHE].mRefData.mRefAssociation = mrefAssociation;
        CACHE_UNLOCK();

        /* notify app if necessary */
        if (service->request != NULL) {
            if (cbOffset != 0) {
                service->request(cbOffset, mRef);
            }
            if (cbOffsetAll != 0) {
                service->request(cbOffsetAll, mRef);
            }
        }
    }

    return;
}

#if !SXM_USE_GEN8
/*******************************************************************************//**
 * This function checks for the first occurrence of given argument in the list.
 *
 * This is a list callback function. It is used when looking for Program or Segment
 * start in MREFs cache.
 *
 * \param[in]    list       Pointer to message data.
 * \param[in]    entry      Pointer to the current entry in the list to examine.
 * \param[in]    arg        Pointer to the data to look for as \ref WBMD_LIST_SEARCH_ARG.
 *
 * \retval       TRUE       Item to look for was found.
 * \retval       FALSE      Item to look for was not found.
 *
 ***********************************************************************************/
static INT32 sxe_cb_search_mref_start(SXMList *list, SXMListEntry *entry, ptr arg) {
    SXM_WBMD_DATA_ENTRY *currEntry = (SXM_WBMD_DATA_ENTRY *)sxm_list_data(entry);
    WBMD_LIST_SEARCH_ARG *pArg = (WBMD_LIST_SEARCH_ARG *)arg;

    UNUSED_VAR(list);

    if ((currEntry != NULL)) {
        if (pArg->mCriteria.entry->assocPGmRef == 0U) {
            /* Program MREF is not provided. Searching for Segment start*/
            if (currEntry->assocSGmRef == pArg->mCriteria.entry->assocSGmRef) {
                /* Items in list are stored in such order that the top of the list
                   points to the newest record. Going from the top, the first found
                   item corresponds to the last occurrence of MREF. So we need to 
                   look for the very last ocurrence of MREF in the list */
                pArg->mCriteria.entry->mRef = currEntry->mRef;
            }
            else if (pArg->mCriteria.entry->mRef != 0) {
                pArg->bIsFound = TRUE;
            }
        }
        else {
            /* Program MREF is provided. Searching for Program start*/
            if (currEntry->assocPGmRef == pArg->mCriteria.entry->assocPGmRef) {
                pArg->mCriteria.entry->mRef = currEntry->mRef;
            }
            else if (pArg->mCriteria.entry->mRef != 0) {
                pArg->bIsFound = TRUE;
            }
        }
    }

    return (pArg->bIsFound == TRUE) ? FALSE : TRUE;
}

/*******************************************************************************//**
 * This function searches MREF cache for Cut MREF which corresponds to provided 
 * beginning of Program or Segment by given MREF
 *
 * This function is used when looking for Program or Segment start to do IR navigation
 * in GEN7.x implementation.
 *
 * \param[in]    type       Input MREF type. Could be either SXM_PGM_MREF_TYPE or
 *                          SXM_SEG_MREF_TYPE
 * \param[in]    mRef       MREF to search for. Shall have type corresponding to 'type'
 *                          parameter
 * \param[out]   cutRef     Pointer to memory location where found Cut MREF will be stored.
 *                          If corresponding MREF is not found, 0 value will be returned
 *
 * \retval       none
 ***********************************************************************************/
void sxm_wbmd_find_compound_start(MREF_TYPE_SPECIFIER type, UINT32 metaMref, UINT32 *cutMref) {

    if ((cutMref != NULL) && (metaMref != 0)) {
        SXM_WBMD_DATA_ENTRY_CACHE *pHead = &cutDataCache[SXM_GET_MREF_WSID(metaMref)];
        WBMD_LIST_SEARCH_ARG sArg;
        SXM_WBMD_DATA_ENTRY sEntry;

        /* metaMref is either Program or Segment MREF */
        sEntry.assocPGmRef = (type == SXM_PGM_MREF_TYPE) ? metaMref : 0;
        sEntry.assocSGmRef = (type == SXM_SEG_MREF_TYPE) ? metaMref : 0;
        /* Initialize returned CUT mref to 0 (invalid), so we can 
           check whenever something is returned */
        sEntry.mRef = 0U;
        sArg.mCriteria.entry = &sEntry;
        sArg.bIsFound = FALSE;

        CACHE_LOCK();
        (void)sxm_list_iterate(&(pHead->listNodes), &sxe_cb_search_mref_start, &sArg);
        CACHE_UNLOCK();

        /* We do not check bIsFound, because it could remain FALSE in case there is no 
           starting Program or Segment switch in cache. In this case we simply return 
           the oldest found CUT mref */
        *cutMref = sEntry.mRef;
    }
    else if (cutMref != NULL) {
        *cutMref = 0U;
    }

    return;
}
#endif

/************************************************************************
 *                                                                      *
 *            Message Level                                             *
 *            ========================================                  *
 *                                                                      *
 ************************************************************************/

/*******************************************************************************//**
 * This function is used to forward messages to the WbMd Service for processing.
 *
 * \param[in]    pData      Pointer to message data.
 * \param[in]    msgSize    Size of message in bytes.
 * \param[in]    msgType    Type of message.
 *
 * \retval       SXM_E_OK     Message was sent to the Service.
 * \retval       SXM_E_STATE  Message failed to be sent to the Service since 
 *                            the service is not running.
 * \retval       SXM_E_RESOURCE The queue is full
 *
 * \note         This function is used when MREF are enabled.
 *
***********************************************************************************/
INT32 sxm_wbmd_send_message(void *pData, UINT32 msgSize, WBMD_MSG_TYPE msgType) {

    INT32 rc;
    wbmdService *service = gService;
    
    LOCK(smutex);
    if (IS_RUNNING()) {
        /* Send the original message */
        rc = sxm_queue_put(&service->msgQueue, pData, msgType, msgSize, MSG_PRIO_NORMAL);
        if (rc != SXM_E_OK) {
            ERROR_PKT("Failed to put the message %d, %u byte(s) len (rc=%d)",
                msgType, msgSize, rc);
        }
    }
#if (!SXM_USE_GEN8)
    /* Is this message desires to be cached? */
    else if ((msgType == WBMD_TRIGGER_MSG) &&
             (((byte*)pData)[SXI_MREF_IND_MREF_ASSOC_OFFSET] & SXI_MREF_IND_ASSOC_PLAYPOINT)) {
        const UINT32 size2copy = MIN(msgSize, (UINT32)sizeof(mref_ind_cache));
        /* Try to send this message since it definitely deserves caching
         * in case of error
         */
        DEBUG_API("Caching the mRef, size %u", msgSize);
        memcpy(&mref_ind_cache[0], pData, size2copy);
        mref_ind_cache_size = size2copy;
        rc = SXM_E_OK;
    }
#endif
#if (SXM_USE_GEN8)
    else if (msgType == WBMD_PLAYING_NOW_MSG) {
        nowPlayngNotQueuedOnServiceStart = TRUE;
        rc = SXM_E_OK;
    }
#endif
    else {
        rc = SXM_E_STATE;
    }
    UNLOCK(smutex);
    return rc;
}

#if (!SXM_USE_GEN8)
/***************************************************************************//**
 * This function provides a service callback when tuning Channel 0.
 *
 * If Channel 0 is tuned then this function is called to force an MRef callback.
 * This will make the Radio ID information be reported to the application in 
 * the same fashion as any normal audio Cut data would be reported.
 * 
 * \paran[in] service instance of the service
 *
********************************************************************************/
static void sxm_wbmd_callback_ch0(wbmdService *service) {
    SXM_NOW_PLAYING_TYPE nowPlay;

    memset(&nowPlay, 0, sizeof(nowPlay));
    nowPlay.sid = 0;
    nowPlay.pending[SXM_CUT_MREF_TYPE] = FALSE;
    nowPlay.mRef[0] = SXM_WBMD_CHANNEL_0_CUT_MREF;
    nowPlay.mrefAssociation = SXM_MREF_ASSOC_LIVE_VALID_FLAG | SXM_MREF_ASSOC_PLAYPOINT_VALID;
    NOW_PLAYING_WRITE(nowPlay);

    /* Update TRIGGER cache too */
    (void)sxm_wbmd_update_mref_msg_cache(service, 0, SXM_CUT_MREF_TYPE, SXM_WBMD_CHANNEL_0_CUT_MREF,
        nowPlay.mrefAssociation, cutDataCache, SXM_TRIGGER_CACHE);

    if (service->request != NULL) {
        if ((service->filter & SXM_WBMD_FILTER_INDIVIDUAL_MREF_CB) == 0) {
            service->request(SXM_WBMD_TYPE_CUT_PLAY_NOW_SENT, SXM_WBMD_CHANNEL_0_CUT_MREF);
        }
        service->request(SXM_WBMD_TYPE_ALL_PLAY_NOW_SENT, SXM_WBMD_CHANNEL_0_CUT_MREF);
    }
    return;
}
#endif

/***************************************************************************//**
 * This is the WbMd Service Message thread.
 *
 * This function runs in an infinite loop, waiting for a message from
 * the WbMd message queue. Possible messages include:
 *
 * #WBMD_STOP_THREAD - This indicates the WbMd Service is stopping. This
 * message is sent to make sure this thread does not get stuck waiting for
 * a message.
 *
 * \param[in] pData  Pointer to the service instance.
 *
********************************************************************************/
static void sxm_wbmd_msg_thread(void *pData) {
    SXMQueueMsg msg = { 0U, 0U, NULL };
    wbmdService * const service = (wbmdService *)pData;

    do {
        /* pend on message */
       if (sxm_queue_get(&service->msgQueue, &msg, SXM_QUEUE_INFINITE_TIMEOUT) == SXM_E_OK) {
            if (IS_RUNNING()) {
            /* process message */
            switch (msg.msgType) {
                case WBMD_ARM_MSG:
                {
#if  (!SXM_USE_GEN8)
                    SXMByteBuff bparse;
                    if (sxm_bytebuff_init(&bparse, (byte *)sxm_queue_msg_data(&msg), (int)msg.msgSize, 0U) == NULL)
                    {
                        ERROR_PKT("Failed to init buffer");
                    }
                    else
                    {
                        sxm_wbmd_parse_lamref_ind(service, &bparse);
                    }
#else
                    sxm_wbmd_process_la_mref_dispatch(service, (SXMModuleLaMetadataReferenceDispatch *)sxm_queue_msg_data(&msg));
#endif
                }
                break;
                case WBMD_TRIGGER_MSG:
                {
#if  (!SXM_USE_GEN8)
                    SXMByteBuff bparse;
                    if (sxm_bytebuff_init(&bparse, (byte*)sxm_queue_msg_data(&msg), (int)msg.msgSize, 0U) == NULL)
                    {
                        ERROR_PKT("Failed to init buffer");
                    }
                    else
                    {
                        sxm_wbmd_parse_mref_ind(service, &bparse);
                    }
#else
                   sxm_wbmd_process_mref_dispatch(service, (SXMModuleMetadataReferenceDispatch *)sxm_queue_msg_data(&msg));
#endif
                }
                break;
                case WBMD_CONTENT_MSG:
#if (!SXM_USE_GEN8)
                {
                    SXMByteBuff bparse;
                    if (sxm_bytebuff_init(&bparse, (byte*)sxm_queue_msg_data(&msg), (int)msg.msgSize, 0U) == NULL)
                    {
                        ERROR_PKT("Failed to init buffer");
                    }
                    else
                    {
                        sxm_wbmd_parse_content_ind(&bparse);
                    }
                }
#else 
                {
                    sxm_wbmd_parse_sequential_content((SXMModuleSequentialContentDispatch *)sxm_queue_msg_data(&msg));
                }
#endif
                break;

                case WBMD_CACHE_CLEANUP_TIMER:
                    sxm_wbmd_do_deep_cache_cleanup(service);
                    sxm_wbmd_do_action_cache_cleanup(service);
                    break;

#if SXM_USE_WBMD_EXT_IP
                case WBMD_EXT_CACHE_CLEANUP_TIMER:
                    sxm_wbmd_do_ext_cache_cleanup(service->extCacheEntryDurationTime);
                     break;
#endif 

                case WBMD_NOTIFY_CURRENT_DATA:
                    sxm_wbmd_notify_current();
                    break;
#if  (SXM_USE_GEN8)
                case WBMD_PLAYING_NOW_MSG:
                    sxm_wbmd_process_now_playing_dispatch(service, (SXMModuleNowPlayingDispatch *)sxm_queue_msg_data(&msg));
                    break;
#endif
                case WBMD_EPHEMERAL_MSG:
                {
                    UINT32 *pMref;
                    pMref = (UINT32 *)sxm_queue_msg_data(&msg);
                    if (pMref != NULL) {
                            sxm_wbmd_process_ephemeral(service,*pMref);
                    }
                }
                    break;
#if (!SXM_USE_GEN8)
                case WBMD_CH0_TRIGGER_MSG:
                    sxm_wbmd_callback_ch0(service);
                    break;
#endif
#if  (SXM_USE_GEN8)
                case WBMD_TM_ADD_CONTENT_MSG:
                {
                    TmCutInfo *tmCut;

                    tmCut = (TmCutInfo *)sxm_queue_msg_data(&msg);
                    if (tmCut != NULL) {
                        sxm_wbmd_add_tm_content(tmCut);
                    }
                }
                    break;
                case WBMD_TM_REMOVE_CONTENT_MSG:
                {
                    TmCutInfo *tmCut;

                    tmCut = (TmCutInfo *)sxm_queue_msg_data(&msg);
                    if (tmCut != NULL) {
                        sxm_wbmd_remove_tm_content(tmCut);
                    }
                }
                    break;
                case WBMD_SF_UPDATED:
                {
                    UINT16 *sidList;
                    
                    sidList = (UINT16 *)sxm_queue_msg_data(&msg);
                    if (sidList != NULL) {
                        sxm_wbmd_update_sf_sid_list(sidList);
                    }
                }
                    break;
#endif
                case WBMD_SUBS_UPDATED:
                {
                    /* create cache entries for channel 0 (Radio ID) */
                    int rc = sxm_wbmd_init_channel_0();
                    if (rc != SXM_E_OK) {
                        ERROR_API("Failed to create Channel 0 Entry : %s", sxm_sdk_format_result(rc));
                    }
                }
                break;
                case WBMD_STOP_THREAD:
                default:
                    break;
            }
            }
            /* free message memory */
            sxm_queue_msg_release(&msg);
        }
    } while (msg.msgType != WBMD_STOP_THREAD);
    
    return;
}

#if (!SXM_USE_GEN8)
/*******************************************************************************
 *
 * \brief This is the WbMd Content Buffered Indication callback.
 *
 * This function is called when iterating through a WBMD cache searching for
 * items that are saved in the module Replay Buffer. A Key for the selected
 * item in the list is compared to the list of Keys passed to the function. If
 * a match is found and this is the first or last entry in the list of Keys it
 * is marked. All items in the cache found between the first and last entry of
 * the list of Keys is marked as being saved in the Deep Cache, other entries
 * are cleared from the Deep Cache as needed. If the list of Keys has no entries 
 * then all items in the cache are removed from the Deep Cache.
 *
 * \param[in]        list:   Pointer to the cache row to search.
 * \param[in]        entry:  Pointer to an item in the list.
 * \param[in]        arg:    Pointer to the data Key to check.
 *
 * \retval TRUE   Duplicate found.
 * \retval FALSE  Duplicate not found.
 *
 * Note: Since the Program and Segment Mrefs are not included in Content Buffered
 * Indications, if an item is to be pruned then any associated Program or Segment
 * data related to the item must be checked to see if they also need to be pruned
 * from the respected lists. For instance, if a Cut is to be deleted and the Program
 * associated with the Cut is not found in any other Cuts in the Replay list then
 * the Program must also be pruned.
 *
********************************************************************************/
static INT32 sxe_cb_iterate_wbmd_buffered(SXMList *list, SXMListEntry *entry, ptr arg) {
    SXM_WBMD_DATA_ENTRY *currEntry;
    SXM_WBMD_SEARCH_KEY *pArg;
    BOOL rc = FALSE;

    currEntry = (SXM_WBMD_DATA_ENTRY *)sxm_list_data(entry);
    if (currEntry != NULL) {
        pArg = (SXM_WBMD_SEARCH_KEY *)arg;
        if (pArg->count > 0) {
           if (currEntry->data.cutEntry.pid == pArg->startPID) {
                pArg->bStartFound = TRUE;
            }
            /* if start of list of Buffered PIDs has been found and the end
               of the list has not been reached then save the entry in Deep Cache */
            if ((pArg->bStartFound == TRUE) && (pArg->bEndFound == FALSE)) {
                if (currEntry->cacheFlag != TRUE) {
                    currEntry->cacheFlag = TRUE;
#if SXM_USE_PROMO
                     /* if running PromoPass service and this Cut is in the Replay buffer and
                       it has a valid PromoKey, then notify the PromoPass service that a PromoPack
                       with the given PromoKey must be saved for Replay */
                    if ((sxm_promo_service_status() == SXM_SERVICE_OK) &&
                        (ISBITSET(currEntry->data.cutEntry.valid, SXM_WBMD_CUT_PROMOKEY_VALID))) {
                        sxm_promo_send_message(&currEntry->data.cutEntry.promoKey,
                            sizeof(UINT16),
                            PROMO_KEEP_PACK);
                    }
#endif
                }
            }
            /* if this entry is before start or after end of Buffered content list then it is not 
               part of the Deep Cache */
            else {
                if (currEntry->cacheFlag == TRUE) {
                    currEntry->cacheFlag = FALSE;
#if SXM_USE_PROMO
                    /* if running PromoPass service and this Cut was in the Replay buffer and
                       it has a valid PromoKey, then notify the PromoPass service that a PromoPack
                       with the given PromoKey no longer has to be saved for Replay */
                    if ((sxm_promo_service_status() == SXM_SERVICE_OK) &&
                        (ISBITSET(currEntry->data.cutEntry.valid, SXM_WBMD_CUT_PROMOKEY_VALID))) {
                        sxm_promo_send_message(&currEntry->data.cutEntry.promoKey,
                            sizeof(UINT16),
                            PROMO_EXPIRE_PACK);
                    }
#endif
                }
            }

            /* if this was the end of the Buffered Content list then mark the search key so no more
               entries will be saved to the Deep Cache */
            if (currEntry->data.cutEntry.pid == pArg->endPID) {
                pArg->bEndFound = TRUE;
            }
        }
        /* if there are no entries in the Buffered Content Indication then remove all entries from
           the Deep Cache */
        else {
            if (currEntry->cacheFlag == TRUE) {
                currEntry->cacheFlag = FALSE;
#if SXM_USE_PROMO
                /* if running PromoPass service and this Cut was in the Replay buffer and
                   it has a valid PromoKey, then notify the PromoPass service that a PromoPack
                   with the given PromoKey no longer has to be saved for Replay */
                if ((sxm_promo_service_status() == SXM_SERVICE_OK) &&
                    (ISBITSET(currEntry->data.cutEntry.valid, SXM_WBMD_CUT_PROMOKEY_VALID))) {
                    sxm_promo_send_message(&currEntry->data.cutEntry.promoKey,
                        sizeof(UINT16),
                        PROMO_EXPIRE_PACK);
                }
#endif

                /* since Program and Segment are not included in Content Buffered Indications currently, they
                   must be checked here to see if they can be deleted from the Deep Cache */
                rc = sxe_check_associated_item_for_deletion(list, currEntry->assocPGmRef);
                if (rc == FALSE) {
                    sxm_wbmd_deep_cache_remove(currEntry->assocPGmRef, PG_CACHE);
                }
                rc = sxe_check_associated_item_for_deletion(list, currEntry->assocSGmRef);
                if (rc == FALSE) {
                    sxm_wbmd_deep_cache_remove(currEntry->assocSGmRef, SEG_CACHE);
                }
            }
        }
    }
    return TRUE;
}
#else
static BOOL lastEntryFound = FALSE;

static void sxm_init_cache_processing_algorithm(void) {
    lastEntryFound = FALSE;
}

/*******************************************************************************
*
* \brief This is the WbMd Sequential Content Dispatch Indication callback.
*
* This function is called when iterating through a WBMD cache searching for
* items that are saved in the module Replay Buffer. A Key for the selected
* item in the list is compared to the list of Keys passed to the function. If a
* match is found then the item is marked as something that must be saved in
* the cache. If there is no match then make sure the item is not marked to
* be saved. It will then be deleted as necessary when the cache is pruned.
* If the Promo Pass service is running this will also notify that service
* when a Cut containing a valid Promo Key is saved or removed from the Buffer.
*
* \param[in]        list:   Pointer to the cache row to search.
* \param[in]        entry:  Pointer to an item in the list.
* \param[in]        arg:    Pointer to the data Key to check.
*
* \retval TRUE   Duplicate found.
* \retval FALSE  Duplicate not found.
*
* Note: Since the Program and Segment Mrefs are not included in Content Buffered
* Indications, if an item is to be pruned then any associated Program or Segment
* data related to the item must be checked to see if they also need to be pruned
* from the respected lists. For instance, if a Cut is to be deleted and the Program
* associated with the Cut is not found in any other Cuts in the Replay list then
* the Program must also be pruned.
*
* Note: Gen8 SXi provides MRefs for Nav Points only. The module interprets a
* Nav Point as the start of a song. Additional Cuts following this cut that are
* not Nav Points must also be marked as Save. This is done by including any
* non-Nav Point cuts in between the current Nav Point cut and the next Nav Point
* cut.
*
********************************************************************************/
static INT32 sxe_cb_iterate_wbmd8_buffered(SXMList *list, SXMListEntry *entry, ptr arg) {
    SXM_WBMD_DATA_ENTRY *currEntry;
    SXM_WBMD_SEARCH_KEY *pArg;
    UINT8 x;
    BOOL rc = FALSE;

    currEntry = (SXM_WBMD_DATA_ENTRY *)sxm_list_data(entry);
    pArg = (SXM_WBMD_SEARCH_KEY *)arg;

    /* we cannot do anything with a NULL entry */
    if (currEntry != NULL) {
        if (lastEntryFound == FALSE) {
            for (x = 0; x < pArg->cnt; x++) {
                if (currEntry->data.cutEntry.mRef == pArg->cutInfo[x]) {
                    currEntry->cacheFlag = TRUE;
                    pArg->bItemFound = TRUE;

                    /* mark this is the last mref stored on module */
                    if ((pArg->cnt - 1) == x) {
                        lastEntryFound = TRUE;
                    }

#if SXM_USE_PROMO
                    /* if running PromoPass service and this Cut is in the Replay buffer and
                    it has a valid PromoKey, then notify the PromoPass service that a PromoPack
                    with the given PromoKey must be saved for Replay */
                    if ((sxm_promo_service_status() == SXM_SERVICE_OK) &&
                        (ISBITSET(currEntry->data.cutEntry.valid, SXM_WBMD_CUT_PROMOKEY_VALID))) {
                        sxm_promo_send_message(&currEntry->data.cutEntry.promoKey,
                                               sizeof(UINT16),
                                               PROMO_KEEP_PACK);
                    }
#endif
                    break;
                }
            }

            /* if a match was not found then clear item found flag to indicate any following
            non Nav Point entries do not need to be saved */
            if (x == pArg->cnt) {
                
                /* if have found item then save ones following it */
                if (pArg->bItemFound) {
                    currEntry->cacheFlag = TRUE;
                } else {
                    currEntry->cacheFlag = FALSE;

#if SXM_USE_PROMO
                    /* if running PromoPass service and this Cut was in the Replay buffer and
                    it has a valid PromoKey, then notify the PromoPass service that a PromoPack
                    with the given PromoKey no longer has to be saved for Replay */
                    if ((sxm_promo_service_status() == SXM_SERVICE_OK) &&
                        (ISBITSET(currEntry->data.cutEntry.valid, SXM_WBMD_CUT_PROMOKEY_VALID))) {
                        sxm_promo_send_message(&currEntry->data.cutEntry.promoKey,
                                               sizeof(UINT16),
                                               PROMO_EXPIRE_PACK);
                    }
#endif
                    /* since Program and Segment are not included in Content Buffered Indications currently, they
                    must be checked here to see if they can be deleted from the Deep Cache */
                    rc = sxe_check_associated_item_for_deletion(list, currEntry->assocPGmRef);
                    if (rc == FALSE) {
                        sxm_wbmd_deep_cache_remove(currEntry->assocPGmRef, PG_CACHE);
                    }
                    rc = sxe_check_associated_item_for_deletion(list, currEntry->assocSGmRef);
                    if (rc == FALSE) {
                        sxm_wbmd_deep_cache_remove(currEntry->assocSGmRef, SEG_CACHE);
                    }

                }
            }
        }
    }
    return TRUE;
}

/*******************************************************************************
 *
 * \brief Add or remove Tune Mix items from the Deep Cache.
 *
 * This function is called when iterating through a WBMD cache searching for
 * items that are saved in the module Tune Mix (TM) Buffer. A Key for the selected
 * item in the list is compared to the list of Keys passed to the function. If a 
 * match is found then tmCacheCount for the item is incremented. If this counter 
 * is greater than 0 then the item will be saved as Deep Cache data. If no match 
 * is found and tmCacheCount is greater than 0 then it is decremented. 
 * If tmCacheCount is 0 then the item may be removed from the Deep Cache.
 *
 * \param[in]        list:   Pointer to the cache row to search.
 * \param[in]        entry:  Pointer to an item in the list.
 * \param[in]        arg:    Pointer to the data Key to check.
 *
 * \retval TRUE   Duplicate found.
 * \retval FALSE  Duplicate not found.
 *
 * Note: Since the Program and Segment Mrefs are not included in Content Buffered
 * Indications, if an item is to be pruned then any associated Program or Segment
 * data related to the item must be checked to see if they also need to be pruned
 * from the respected lists. For instance, if a Cut is to be deleted and the Program
 * associated with the Cut is not found in any other Cuts in the Replay list then
 * the Program must also be pruned.
 *
 * Note: Gen8 SXi provides MRefs for Nav Points only. The module interprets a 
 * Nav Point as the start of a song. 
 *
********************************************************************************/
static INT32 sxe_cb_iterate_wbmd_tm_content(SXMList *list, SXMListEntry *entry, ptr arg) {
    SXM_WBMD_DATA_ENTRY *currEntry;
    WBMD_TM_LIST_SEARCH_ARG *pArg;
    INT32 rc = TRUE;

    UNUSED_VAR(list);

    currEntry = (SXM_WBMD_DATA_ENTRY *)sxm_list_data(entry);
    pArg = (WBMD_TM_LIST_SEARCH_ARG *)arg;

    /* we cannot do anything with a NULL entry */
    if (currEntry != NULL) {
        /* ephemeral data is not saved in the deep cache */
        if (currEntry->data.cutEntry.ephemeral == FALSE) {
            if (currEntry->data.cutEntry.mRef == pArg->mRef) {
                if (pArg->bIsAdd == TRUE) {
                    ++currEntry->tmCacheCount;
                }
                else {
                    if (currEntry->tmCacheCount > 0) {
                        --currEntry->tmCacheCount;
                    }
                }
                /* item found and marked to save in deep cache, stop iteration */
                rc = FALSE;
            }
        }
    }
    return rc;
}
#endif

/*******************************************************************************
 *
 * \brief This is the WbMd MRef Trigger callback.
 *
 * This function is called when iterating through a WBMD cache searching for
 * a match to a given mRef.
 *
 * \param[in] list   Pointer to the cache row to search.
 * \param[in] entry  Pointer to an item in the list.
 * \param[in] arg    Pointer to the data Key to check.
 *
 * \retval TRUE   Duplicate found.
 * \retval FALSE  Duplicate not found.
 *
********************************************************************************/
static INT32 sxe_cb_wbmd_mref_search(SXMList *list, SXMListEntry *entry, ptr arg) {
    SXM_WBMD_DATA_ENTRY *currEntry;
    WBMD_LIST_SEARCH_ARG *pArg = (WBMD_LIST_SEARCH_ARG*)arg;
    UNUSED_VAR(list);

    currEntry = (SXM_WBMD_DATA_ENTRY *)sxm_list_data(entry);
    if (currEntry != NULL) {
         if (currEntry->mRef == pArg->mCriteria.mRef) {
             pArg->bIsFound = TRUE;
        }
    }
    return TRUE;
}

#if (!SXM_USE_GEN8)
/*******************************************************************************//**
 *
 * \brief Parse Content Buffered Indication messages for the WbMd Service.
 *
 * This function is used to parse raw SXi Content Buffered Indications. Since the 
 * module may not report all PIDs, such as Interstitials, this function will check
 * the Buffered Content Indication first. If there is at least 1 PID in the Indication
 * then the first and last PIDs are saved and used as search keys to mark appropriate
 * Cut Table data as being saved in Deep Cache. 
 *
 * \param[in] pByteData Indication associated buffer.
 *
***********************************************************************************/
static void sxm_wbmd_parse_content_ind(SXMByteBuff *pByteData) {
    SXM_WBMD_DATA_ENTRY_CACHE *pHead;
    /* channel number not used so commented out to prevent warning, leaving here in case it is needed later */
    UINT16 sid;
    SXM_WBMD_SEARCH_KEY searchKey;

    /* parse the Buffered Content Indication, reading the Channel Number, SID, and PID list */
    sxm_bytebuff_skip(pByteData, SXI_IND_PAYLOAD_OFFSET);

    /* channel number not used so commented out to prevent warning, leaving here in case it is needed later */
    /* ch = sxm_bytebuff_b2(pByteData);*/
    /* skip channel data as it is not being used for anything */
    sxm_bytebuff_skip(pByteData, 2);
    /* read the SID and number of entries */
    sid = sxm_bytebuff_b2(pByteData);
    searchKey.count = sxm_bytebuff_b1(pByteData);
    searchKey.bStartFound = FALSE;
    searchKey.bEndFound = FALSE;
    /* if there is at least one item then save first and last PIDs in the list to use as search keys */
    if (searchKey.count > 0) {
        searchKey.startPID = sxm_bytebuff_b4(pByteData);
        /* if there is only 1 entry then last = first */
        if (searchKey.count == 1) {
            searchKey.endPID = searchKey.startPID;
        }
        /* if there are at least 2 entries then skip to end of list to get last entry */
        else {
            SKIP_CONTENT_TO_END(pByteData, searchKey.count);
            searchKey.endPID = sxm_bytebuff_b4(pByteData);
        }
    }

    /* check list for this SID for matching PIDs, mark such items as buffered */
    /* since we do not have mRefs for Content Buffered Indications yet, we must check PIDs against all caches */
    CACHE_LOCK();
    pHead = &cutDataCache[sid];
    /* if PromoPass is enabled then we need to check list of items in the Replay buffer for Promo Packs, if so
       then initialize a list of Promo Items to be sent to the PromoPass service */

    /* search the cache row for items to be marked to save */
    sxm_list_iterate(&pHead->listNodes, &sxe_cb_iterate_wbmd_buffered, (ptr)&searchKey);

    CACHE_UNLOCK();
    return;
}
#else
/*******************************************************************************//**
 *
 * \brief Sequential Content Dispatch messages for the WbMd Service.
 *
 * This function is called when a Sequential Content Dispatch is received. It determines
 * what MRefs are buffered for a given SID. The WBMD Cut cache is then scanned for 
 * matching saved items. If the items are present they are marked as items that must
 * be retained in the cache. Any cache items not included in the message should not
 * be marked.
 *
 * \param[in] seqContent    Dispatch data containing the SID and related MRefs stored.
 *
***********************************************************************************/
static void sxm_wbmd_parse_sequential_content(SXMModuleSequentialContentDispatch *seqContent) {
    SXM_WBMD_SEARCH_KEY searchKey;
    INT32 x;
    SXM_WBMD_DATA_ENTRY_CACHE *pHead;

    searchKey.cnt = 0;
    /* internal cut list runs newest to oldest, dispatch lists oldest to newest, so
       as each item is validated save search keys in reverse order to speed search */
    for (x = 0; x < seqContent->numCuts; x++) {
        /* if CutInfo is valid then add to the search key list */
        if (ISBITSET(seqContent->cutInfo[x], MREF_VALID_BIT)) {
            searchKey.cutInfo[searchKey.cnt] =
                BUILD_MREF(seqContent->sid, SXM_CUT_MREF_TYPE, (seqContent->cutInfo[x] & (MREF_HOUR_MASK | MREF_TRANSITION_ID_MASK)));
            searchKey.cnt = searchKey.cnt + 1;
        }
    }
    /* check list for this SID for matching PIDs, mark such items as buffered */
    /* since we do not have mRefs for Content Buffered Indications yet, we must check PIDs against all caches */
    CACHE_LOCK();
    pHead = &cutDataCache[seqContent->sid];

    /* if cut row is empty must be startup case and need to move cut entries for this raw into deep cache skipping shalow cache */
    if ((sxm_list_size(&pHead->listNodes) == 0) && seqContent->numCuts) {
        mark_sid_for_deep_cache_storage(seqContent->sid, TRUE);
    } else {
        mark_sid_for_deep_cache_storage(seqContent->sid, FALSE);
    }

    searchKey.bItemFound = FALSE;
    /* if PromoPass is enabled then we need to check list of items in the Replay buffer for Promo Packs, if so
       then initialize a list of Promo Items to be sent to the PromoPass service */
    sxm_init_cache_processing_algorithm();
    /* search the cache row for items to be marked to save */
    sxm_list_rev_iterate(&pHead->listNodes, &sxe_cb_iterate_wbmd8_buffered, (ptr)&searchKey);
    CACHE_UNLOCK();
}

/*******************************************************************************//**
 *
 * \brief Tune Mix Add Content for the WbMd Service.
 *
 * This function is called when a TuneMix Content Dispatch is received by the 
 * Tune Mix (TM) service. It searches for the given Cut Info in the Cut Data cache.
 * If a match is found then the Cut Data is marked to save in the Deep Cache.
 *
 * \param[in] item    Pointer to the TM Cut Info.
 *
***********************************************************************************/
static void sxm_wbmd_add_tm_content(TmCutInfo *item) {
    WBMD_TM_LIST_SEARCH_ARG searchKey;
    SXM_WBMD_DATA_ENTRY_CACHE *pHead;

    searchKey.mRef = BUILD_MREF(item->sid, SXM_CUT_MREF_TYPE, item->cutData & (MREF_HOUR_MASK | MREF_TRANSITION_ID_MASK));
    searchKey.bIsAdd = TRUE;
    CACHE_LOCK();
    pHead = &cutDataCache[item->sid];
    /* if PromoPass is enabled then we need to check list of items in the Replay buffer for Promo Packs, if so
       then initialize a list of Promo Items to be sent to the PromoPass service */

    /* search the cache row for items to be marked to save */
    sxm_list_rev_iterate(&pHead->listNodes, &sxe_cb_iterate_wbmd_tm_content, (ptr)&searchKey);
    CACHE_UNLOCK();
}

/*******************************************************************************//**
 *
 * \brief Tune Mix Remove Content for the WbMd Service.
 *
 * This function is called when a TuneMix Content Dispatch is received by the 
 * Tune Mix (TM) service. It searches for the given Cut Info in the Cut Data cache.
 * If a match is found then the Cut Data is marked to remove from the Deep Cache.
 *
 * \param[in] item    Pointer to the TM Cut Info.
 *
***********************************************************************************/
static void sxm_wbmd_remove_tm_content(TmCutInfo *item) {
    WBMD_TM_LIST_SEARCH_ARG searchKey;
    SXM_WBMD_DATA_ENTRY_CACHE *pHead;

    searchKey.mRef = BUILD_MREF(item->sid, SXM_CUT_MREF_TYPE, item->cutData & (MREF_HOUR_MASK | MREF_TRANSITION_ID_MASK));
    searchKey.bIsAdd = FALSE;
    CACHE_LOCK();
    pHead = &cutDataCache[item->sid];
    /* if PromoPass is enabled then we need to check list of items in the Replay buffer for Promo Packs, if so
       then initialize a list of Promo Items to be sent to the PromoPass service */

    /* search the cache row for items to be marked to save */
    sxm_list_rev_iterate(&pHead->listNodes, &sxe_cb_iterate_wbmd_tm_content, (ptr)&searchKey);
    CACHE_UNLOCK();
}
#endif

/***********************************************************************************
 *
 * \brief Check for Data related to a mRef Notification.
 *
 * This function checks the Data Cache for Data associated with the given mRef
 * Notification message. If the Data exists then the Notification will be sent
 * immediately. Otherwise the Notification will be saved and marked as "Pending"
 * until the Data is received. If the Notification is a CLEAR (xMref = 0) then
 * send the Notification without saving it in the cache.
 *
 * \param[in]    service    Service instance
 * \param[in]    sid        Data Cache row to search for Data.
 * \param[in]    metaType   Type of mRef message.
 * \param[in]    xMref      Sequence Number portion of the mRef, including Hour and TransID fields.
 * \param[in]    mRefData   If this is an MRefInd msg then bits indicating if Notification is for Live/Playpoint.
 *                          Live (Bit 0):
 *                          0 = Reported Mrefs are NOT associated with the current Live content for the indicated SID.
 *                          1 = Reported Mrefs are associated with the current Live content for the indicated SID.
 *                          PlayPoint (Bit 1):
 *                          0 = Reported Mrefs are NOT associated with the current Play Point.
 *                          1 = Reported Mrefs are associated with the current Play Point.
 *
 *                          If this is an LAMRefInd msg then this is the offset in seconds until the MRef content 
 *                          will begin.
 * \param[in]    cache      Pointer to the Data Cache to search for Data.
 * \param[in]    msgType    SXM_TRIGGER_CACHE = Trigger Notification,
 *                          SXM_ARM_CACHE = Arm Notification.
 *
 * \retval      TRUE        Trigger valid but data not available so Trigger is pending.
 * \retval      FALSE       Data found, Trigger not pending.
 *
***********************************************************************************/
BOOL sxm_wbmd_update_mref_msg_cache(wbmdService * service, 
                                    UINT16 sid, 
                                    MREF_TYPE_SPECIFIER metaType, 
                                    UINT16 xMRef, 
                                    UINT32 mRefData, 
                                    SXM_WBMD_DATA_ENTRY_CACHE * cache, 
                                    CACHE_TYPE_SPECIFIER msgType)
{
    UINT32 mRef;
    UINT32 prevMref;
    UINT32 prevMrefData;
    SXM_WBMD_DATA_ENTRY_CACHE *pHead;
    BOOL rc = FALSE;
    BOOL sendReq = FALSE;

    /* if we got here then we know the message is valid, so clear the RFU bit, which is used to
       indicate the MRef is valid, as well as other unused/reserved bits */
    CLEAR_MREF_IND_RFU(xMRef);
    mRef = BUILD_MREF(sid, metaType, xMRef);
    /* if this is a CLEAR notification (TransID = 0) then send immediately and finished */
    if (IS_MREF_CLEAR(mRef)) {
        CACHE_LOCK();
        pHead = &cache[sid];

        /* save the MREF data */
        prevMrefData = pHead->mrefMsg[msgType].mRefData.mRefAssociation;
        pHead->mrefMsg[msgType].mRefData.mRefAssociation = mRefData;

        /* save the MREF */
        prevMref = pHead->mrefMsg[msgType].mRef;
        pHead->mrefMsg[msgType].mRef = mRef;

        /* clear MREF has no data, clear MREF is never pending */
        pHead->mrefMsg[msgType].pending = FALSE;

        CACHE_UNLOCK();
        if (service->request != NULL) {
            /* Is the filtering of MREF notification enabled ? */
            /* Is the previous MREF notificaton the same as the current MREF notificaton ? */
            if (((service->filter & SXM_WBMD_FILTER_REPEAT_MREF) == 0) ||
                ((prevMref != mRef) || (prevMrefData != mRefData))) {
                service->request(SXM_WBMD_TYPE_NOTIFICATION + ((metaType * SXM_NON_ACTION_CACHE_TYPE_MAX) + msgType), mRef);
            }

            if ((metaType == SXM_CUT_MREF_TYPE) && ((prevMref != mRef) || (prevMrefData != mRefData))) {
                 sxm_wbmd_cut_invoke_hla_audio_callback((int)(SXM_WBMD_TYPE_NOTIFICATION + 
                                     (SXM_CUT_MREF_TYPE * SXM_NON_ACTION_CACHE_TYPE_MAX) + msgType),
                                      (int)mRef);
            }

        }
    }
    /* if not a CLEAR notification, then check the selected data cache to see if the data
       for the given MRef exists, if not then set Pending flag and save MRef in the cache */
    else {
        WBMD_LIST_SEARCH_ARG sArg;
        CACHE_LOCK();
        pHead = &cache[sid];

        /* save the MREF data */
        if (msgType == SXM_TRIGGER_CACHE) {
            prevMrefData = pHead->mrefMsg[msgType].mRefData.mRefAssociation;
            pHead->mrefMsg[msgType].mRefData.mRefAssociation = mRefData;
        }
        else {
            prevMrefData = pHead->mrefMsg[msgType].mRefData.offset;
            pHead->mrefMsg[msgType].mRefData.offset = mRefData;
        }

        /* save the MREF */
        prevMref = pHead->mrefMsg[msgType].mRef;
        pHead->mrefMsg[msgType].mRef = mRef;

        /* search the cache row for items to be marked to save */
        sArg.mCriteria.mRef = mRef;
        sArg.bIsFound = FALSE;
        sxm_list_iterate(&pHead->listNodes, sxe_cb_wbmd_mref_search, &sArg);
        /* if the data has not been saved yet then mark as PENDING and save it */
        if (sArg.bIsFound == FALSE) {
            pHead->mrefMsg[msgType].pending = TRUE;
            rc = TRUE;
            /* if pending an Arm message then save offset as current time + offset, this allows
               the final offset to be calculated correctly when message can be sent */
            if (msgType == SXM_ARM_CACHE) {
                pHead->mrefMsg[msgType].mRefData.offset = (UINT32)sxm_time_now() + pHead->mrefMsg[msgType].mRefData.offset;
            }
        }
        /* data is present, send trigger to application */
        else {
            pHead->mrefMsg[msgType].pending = FALSE;
        }

        /* If have complete entry notify audio processing if particular mRef is of interest to audio processing. */
        if ((msgType == SXM_TRIGGER_CACHE) &&
            (pHead->mrefMsg[msgType].pending == FALSE)) {
            CACHE_UNLOCK();
            sxm_wbmd_notify_audio_new_cache_entry(mRef);
            CACHE_LOCK();
        }

        if ((pHead->mrefMsg[msgType].pending == FALSE) && (metaType == SXM_CUT_MREF_TYPE)) {
            CACHE_UNLOCK();
            sxm_wbmd_cut_invoke_hla_audio_callback((int)(SXM_WBMD_TYPE_NOTIFICATION +
                                 (SXM_CUT_MREF_TYPE * SXM_NON_ACTION_CACHE_TYPE_MAX) + msgType),
                                  (int)mRef);
            CACHE_LOCK();
        }

        CACHE_UNLOCK();
        /* robustness check on to make sure the service pointer is still valid */
        if (service->request != NULL) {
            /* determine if a request should be sent. If this is a repeat of a previous callback
               and repeats are disabled then do not send. */
            if ((service->filter & SXM_WBMD_FILTER_REPEAT_MREF) == 0) {
                sendReq = TRUE;
            }
            else if (prevMref != mRef) {
                sendReq = TRUE;
            }

            /* is a request callback necessary? */
            if (sendReq == TRUE) {
                /* determine what type of callback to send, there is one set of message types
                   for pending messages and one set for non-pending messages */
                CACHE_LOCK();
                if (pHead->mrefMsg[msgType].pending == FALSE) {
                    CACHE_UNLOCK();
                    service->request(SXM_WBMD_TYPE_NOTIFICATION + ((metaType * SXM_NON_ACTION_CACHE_TYPE_MAX) + msgType), mRef);
                }
                else if ((pHead->mrefMsg[msgType].pending == TRUE) &&
                         (service->filter & SXM_WBMD_FILTER_PEND) != 0) {
                    CACHE_UNLOCK();
                    service->request(SXM_WBMD_PEND_NOTIFICATION + ((metaType * SXM_NON_ACTION_CACHE_TYPE_MAX) + msgType), mRef);
                }
                else {
                    CACHE_UNLOCK();
                }
            }
        }
    }
    return rc;
}

#if (!SXM_USE_GEN8)
/***********************************************************************************
 *
 * \brief Parse a Now Playing MRef.
 *
 * This function will create a full MRef for the given WBMD data type. It will determine
 * if the indication must pend or if a callback request is needed.
 *
 * \param[in] service   Service instance
 * \param[in] sid       The SID this MRef is associated with.
 * \param[in] metaType  Type of mRef message.
 * \param[in] mRef      Partial MRef to process.
 * \param[in] curMode   Indicates if SXe is operating in Live mode or some other mode.
 * \param[in] pHead     Pointer to the data cache for the given metaType.
 * \param[in] nowPlay   Pointer to the Now Playing cache.
 *
 * \retval TRUE         Request Callback should be issued.
 * \retval FALSE        Request Callback not needed.
 *
 ***********************************************************************************/
static BOOL sxm_wbmd_build_now_play(wbmdService *service, 
                                    UINT32 sid, 
                                    MREF_TYPE_SPECIFIER metaType, 
                                    UINT32 mRef, 
                                    CURRENT_AUDIO_MODE curMode, 
                                    SXM_WBMD_DATA_ENTRY_CACHE *pHead,
                                    SXM_NOW_PLAYING_TYPE *nowPlay) {
    BOOL sendReq = FALSE;
    WBMD_LIST_SEARCH_ARG sArg;

    /* if in Live mode then use the Trigger MRef. If an Ephemeral cut has been received
       then its MRef will be here, otherwise Trigger and Now Playing should match anyway */
    if ((curMode == AUDIO_MODE_LIVE_AUDIO_ACTIVE) && 
        (metaType == SXM_CUT_MREF_TYPE) &&
        (GET_EPHEMERAL_BIT(sid) != 0)) {
        if (pHead->mrefMsg[SXM_TRIGGER_CACHE].mRef != 0) {
            mRef = pHead->mrefMsg[SXM_TRIGGER_CACHE].mRef;
        }
    }
 
    if (mRef != 0) {
        /* if this is a new mRef then save it */
        if (nowPlay->mRef[metaType] != mRef) {
            /* if this is a Clear message then no need to search for data, just save and send request */
            if (IS_MREF_CLEAR(mRef)) {
                nowPlay->pending[metaType] = FALSE;
            }
            else {
                /* search the cache row for items to be marked to save */
                sArg.mCriteria.mRef = mRef;
                sArg.bIsFound = FALSE;
                CACHE_LOCK();
                sxm_list_iterate(&pHead->listNodes, sxe_cb_wbmd_mref_search, &sArg);
                CACHE_UNLOCK();
                /* if the data has not been saved yet then mark as PENDING and save it */
                if (sArg.bIsFound == FALSE) {
                    nowPlay->pending[metaType] = TRUE;
                }
                else {
                    nowPlay->pending[metaType] = FALSE;
                }
            }
            nowPlay->mRef[metaType] = mRef;
            nowPlay->sid = sid;
            sendReq = TRUE;
            /* if Live Association previously received then update the Association value for both caches */
            if (pHead->mrefMsg[SXM_TRIGGER_CACHE].mRef == nowPlay->mRef[metaType]) {
                nowPlay->mrefAssociation = nowPlay->mrefAssociation | SXM_MREF_ASSOC_LIVE_VALID_FLAG;
                CACHE_LOCK();
                pHead->mrefMsg[SXM_TRIGGER_CACHE].mRefData.mRefAssociation = nowPlay->mrefAssociation;
                CACHE_UNLOCK();
            }
        }
        /* if app wants repeats then go ahead and give it to them */
        else if ((service->filter & SXM_WBMD_FILTER_REPEAT_MREF) == 0) {
            if (nowPlay->pending[metaType] == FALSE) {
                sendReq = TRUE;
            }
        }
        /* notify audio service when a new Now Playing Cut is found */
        if (metaType == SXM_CUT_MREF_TYPE) {
            sxm_wbmd_notify_audio_new_cache_entry(mRef);
        }
    }
    return sendReq;
}

/***********************************************************************************
 *
 * \brief Parse mRef Now Playing messages from SXi.
 *
 * This function is called when a MRef Indication has been received from SXi indicating
 * this indication is Now Playing. This function is used to parse raw mRef Indication 
 * messages from SXi. The data is parsed and if the MRef is valid then it is saved in 
 * the MRef Now Playing cache. If necessary, a request callback is made to the application 
 * to process the data.
 *
 * \param[in] service   Service instance
 * \param[in] sid       The SID this MRef is associated with.
 * \param[in] xCutMRef  Partial MRef received for Cut Data.
 * \param[in] xSegMRef  Partial MRef received for Segment Data.
 * \param[in] xPgMRef   Partial MRef received for Program Data.
 *
***********************************************************************************/
static void sxm_wbmd_update_mref_now_play_msg_cache(wbmdService *service,
                                                    UINT16 sid,
                                                    UINT16 xCutMRef,
                                                    UINT16 xSegMRef,
                                                    UINT16 xPgMRef,
                                                    UINT8 mRefAssoc) {

    SXM_NOW_PLAYING_TYPE nowPlay;
    CURRENT_AUDIO_MODE curMode = AUDIO_MODE_LIVE_AUDIO_ACTIVE;
    SXM_WBMD_DATA_ENTRY_CACHE cache;
    BOOL bSend[SXM_MREF_NON_ACTION_TYPE_MAX] = { FALSE, FALSE, FALSE};
    UINT32 mRef[SXM_MREF_NON_ACTION_TYPE_MAX] = { 0, 0, 0};
    UINT32 count;
    BOOL sendAll = FALSE;
    BOOL sendAllPend = TRUE;
    UINT32 sendMref = 0;
    UINT32 invalidMrefCount = 0;
    BOOL changedSid = FALSE;

    NOW_PLAYING_READ(nowPlay);
    sxm_audio_mode_tracker_get_active_mode(&curMode);

    if (nowPlay.sid != sid) {
        changedSid = TRUE;
        nowPlay.sid = sid;
    }

    /* save MRef Association bits for later use */
    nowPlay.mrefAssociation = mRefAssoc;
    if (!IS_WBSID_RESERVED(sid)) {
        /* handle Now Playing Cut Mref */
        if (ISVALID_MREF_NOTIFICATION(xCutMRef)) {
            CLEAR_MREF_IND_RFU(xCutMRef);
            mRef[SXM_CUT_MREF_TYPE] = BUILD_MREF(sid, SXM_CUT_MREF_TYPE, xCutMRef);
            cache = cutDataCache[sid];
            bSend[SXM_CUT_MREF_TYPE] = sxm_wbmd_build_now_play(service, 
                                                                sid, 
                                                                SXM_CUT_MREF_TYPE, mRef[SXM_CUT_MREF_TYPE], 
                                                                curMode, 
                                                                &cache, 
                                                                &nowPlay);
        }
        /* if MRef not valid then clear data */
        else {
            nowPlay.mRef[SXM_CUT_MREF_TYPE] = 0;
            nowPlay.pending[SXM_CUT_MREF_TYPE] = FALSE;
            ++invalidMrefCount;
        }

        /* handle Now Playing Segment Mref */
        if (ISVALID_MREF_NOTIFICATION(xSegMRef)) {
            CLEAR_MREF_IND_RFU(xSegMRef);
            mRef[SXM_SEG_MREF_TYPE] = BUILD_MREF(sid, SXM_SEG_MREF_TYPE, xSegMRef);
            cache = segDataCache[sid];
            bSend[SXM_SEG_MREF_TYPE] = sxm_wbmd_build_now_play(service, 
                                                                sid, 
                                                                SXM_SEG_MREF_TYPE, 
                                                                mRef[SXM_SEG_MREF_TYPE], 
                                                                curMode, 
                                                                &cache, 
                                                                &nowPlay);
        }
        /* if MRef not valid then clear data */
        else {
            nowPlay.mRef[SXM_SEG_MREF_TYPE] = 0;
            nowPlay.pending[SXM_SEG_MREF_TYPE] = FALSE;
            ++invalidMrefCount;
        }

        /* handle Now Playing Program Mref */
        if (ISVALID_MREF_NOTIFICATION(xPgMRef)) {
            CLEAR_MREF_IND_RFU(xPgMRef);
            mRef[SXM_PGM_MREF_TYPE] = BUILD_MREF(sid, SXM_PGM_MREF_TYPE, xPgMRef);
            cache = pgDataCache[sid];
            bSend[SXM_PGM_MREF_TYPE] = sxm_wbmd_build_now_play(service, 
                                                                sid, 
                                                                SXM_PGM_MREF_TYPE, 
                                                                mRef[SXM_PGM_MREF_TYPE], 
                                                                curMode, 
                                                                &cache, 
                                                                &nowPlay);
        }
        /* if MRef not valid then clear data */
        else {
            nowPlay.mRef[SXM_PGM_MREF_TYPE] = 0;
            nowPlay.pending[SXM_PGM_MREF_TYPE] = FALSE;
            ++invalidMrefCount;
        }

        NOW_PLAYING_WRITE(nowPlay);

        if (service->request != NULL) {
            if ((changedSid == TRUE) && (invalidMrefCount == SXM_MREF_NON_ACTION_TYPE_MAX)) {
                sendAll = TRUE;
            }
            for (count = 0; count < SXM_MREF_NON_ACTION_TYPE_MAX; count++) {
                if (bSend[count] == TRUE) {
                    sendAll = TRUE;
                    sendMref = nowPlay.mRef[count];
                    if (nowPlay.pending[count] == FALSE) {
                        sendAllPend = FALSE;
                        /* if filter clear (enable individual data callbacks) then handle all MRef types individually */
                        if ((service->filter & SXM_WBMD_FILTER_INDIVIDUAL_MREF_CB) == 0) {
                            service->request(SXM_WBMD_TYPE_NOTIFICATION + ((count * SXM_NON_ACTION_CACHE_TYPE_MAX) + SXM_NOW_PLAY_CACHE), sendMref);
                        }
                    } else if ((service->filter & SXM_WBMD_FILTER_PEND) != 0) {
                        service->request(SXM_WBMD_PEND_NOTIFICATION + ((count * SXM_NON_ACTION_CACHE_TYPE_MAX) + SXM_NOW_PLAY_CACHE), sendMref);
                    }
                }
            }

            if (sendAll == TRUE) {
                /* if any MRefs changed then handle all MRef types together, always send this message */
                if (sendAllPend == FALSE) {
                    service->request(SXM_WBMD_TYPE_ALL_PLAY_NOW_SENT, sendMref);
                } else if ((service->filter & SXM_WBMD_FILTER_PEND) != 0) {
                    service->request(SXM_WBMD_TYPE_ALL_PLAY_NOW_PEND, sendMref);
                }
            }
        }
    }
    return;
}

/***********************************************************************************
 *
 * \brief Parse mRef Trigger messages from SXi.
 *
 * This function is used to parse raw mRef Indication messages from SXi. The data
 * is parsed and if the MRef is valid then it is saved in the appropriate MRef
 * Trigger cache.
 *
 * \param[in] service Service instance
 * \param[in] bp      Indication associated buffer.
 *
***********************************************************************************/
static void sxm_wbmd_parse_mref_ind(wbmdService *service, SXMByteBuff *bp) {
    UINT8 indCode;
    UINT8 mRefAssoc;
    UINT16 sid;
    UINT16 cutMref;
    UINT16 segMref;
    UINT16 progMref;
    UINT16 actMref, actMrefWBMD;
    UINT32 fullmRef;
    UINT32 sendMref = 0;
    BOOL cutFound = FALSE;
    BOOL pgFound = FALSE;
    BOOL segFound = FALSE;
    BOOL isCutPending = TRUE;
    BOOL isSegPending = TRUE;
    BOOL isPgmPending = TRUE;
    SXM_WBMD_ACT curAction;

    /* make sure WBMD service is up and running before handling indications */
    if (IS_RUNNING()) {
        do {
            /* lets skip over the SXI message opcode (2 bytes) and transaction ID (1 byte)
            start parsing the indication status code followed by payload */

            bskip(SXI_IND_STATUS_CODE_OFFSET);

            indCode = b1();
            if (indCode != IC_NOMINAL) {
                ERROR_PKT("Invalid Mref Indication received, Indication Code = %d", indCode);
                break;
            }
            mRefAssoc = b1();
            if (((mRefAssoc & SXM_MREF_ASSOC_VALID_MASK) == 0) ||
                ((mRefAssoc & (UINT8)(~SXM_MREF_ASSOC_VALID_MASK)) != 0))
            {
                /* SXI Messages protocol version 4.1 states valid values are 0x01, 0x02 and 0x03 */
                ERROR_PKT("Invalid Mref Association received, value is %d", mRefAssoc);
                break;
            }
            sid = b2();
            if (sid > SXI_SP_MAX_SID) {
                ERROR_PKT("Invalid Mref sid received, value is %d", sid);
                break;
            }
            cutMref = b2();
            segMref = b2();
            progMref = b2();
            actMref = b2();

            /*****************************************************************************************/
            /* for action mref pass through and inform application logic */
            if (ISVALID_MREF_NOTIFICATION(actMref)) {
                actMrefWBMD = BUILD_MREF(sid, SXM_ACT_MREF_TYPE, actMref);

                if (sxm_wbmd_is_act_entry_for_mref_in_table(actMrefWBMD, &curAction)) {
                    if (sxm_wbmd_is_action_trigger_needed(&curAction)) {
                        lastActionForSentTrigger = curAction;
                        service->request(SXM_WBMD_TYPE_ACTION_TRIGGER_SENT, actMrefWBMD);
                    }
                }
            }
            /*****************************************************************************************/

            /* check for Now Playing update */
            if (IS_MREF_ASSOCIATION_PLAY_POINT(mRefAssoc)) {
                sxm_wbmd_update_mref_now_play_msg_cache(service, sid, cutMref, segMref, progMref, mRefAssoc);
            }

            /* check for Live update */
            if (IS_MREF_ASSOCIATION_LIVE(mRefAssoc)) {
                /* check each Mref, if it is marked as valid then process it */
                if (ISVALID_MREF_NOTIFICATION(cutMref)) {
                    isCutPending = sxm_wbmd_update_mref_msg_cache(service, sid,
                        SXM_CUT_MREF_TYPE,
                        cutMref,
                        mRefAssoc,
                        cutDataCache,
                        SXM_TRIGGER_CACHE);
                    sendMref = cutDataCache[sid].mrefMsg[SXM_TRIGGER_CACHE].mRef;
                    cutFound = TRUE;
                }
                if (ISVALID_MREF_NOTIFICATION(segMref)) {
                    isSegPending = sxm_wbmd_update_mref_msg_cache(service, sid,
                        SXM_SEG_MREF_TYPE,
                        segMref,
                        mRefAssoc,
                        segDataCache,
                        SXM_TRIGGER_CACHE);
                    sendMref = segDataCache[sid].mrefMsg[SXM_TRIGGER_CACHE].mRef;
                    segFound = TRUE;
                }
                if (ISVALID_MREF_NOTIFICATION(progMref)) {
                    isPgmPending = sxm_wbmd_update_mref_msg_cache(service, sid,
                        SXM_PGM_MREF_TYPE,
                        progMref,
                        mRefAssoc,
                        pgDataCache,
                        SXM_TRIGGER_CACHE);
                    sendMref = pgDataCache[sid].mrefMsg[SXM_TRIGGER_CACHE].mRef;
                    pgFound = TRUE;
                }

                if ((cutFound == TRUE) || (segFound == TRUE) || (pgFound == TRUE)) {
                    /* if any MRefs changed then handle all MRef types together, always send this message */
                    if (service->request != NULL) {
                        if ((isCutPending == TRUE) && (isSegPending == TRUE) && (isPgmPending == TRUE)) {
                            /* if there are no known Mrefs and filter is enabled then send Pend notification*/
                            if ((service->filter & SXM_WBMD_FILTER_PEND) != 0) {
                                service->request(SXM_WBMD_TYPE_ALL_TRIGGER_PEND, sendMref);
                            }
                        }
                        else {
                            service->request(SXM_WBMD_TYPE_ALL_TRIGGER_SENT, sendMref);
                        }
                    }

                    /* if there is a valid cut then check to see if program or segment also valid */
                    if (cutFound == TRUE) {
                        if ((segFound == TRUE) || (pgFound == TRUE)) {
                            /* save segment and program mrefs with cut mref, when cuts removed from deep cache after being notified by
                            Content Buffered Indication from module, then program and segment deep caches can also be checked for
                            items to delete */
                            if (isCutPending == FALSE) {
                                CLEAR_MREF_IND_RFU(cutMref);
                                fullmRef = BUILD_MREF(sid, SXM_CUT_MREF_TYPE, cutMref);
                                CACHE_LOCK();
                                sxm_wbmd_cut_update_cache_mref_data(sid, fullmRef, segMref, progMref);
                                CACHE_UNLOCK();
                            }
                            /* if there is no entry to save mrefs to, then save segment and program mrefs with pending cut trigger */
                            else {
                                sxm_wbmd_cut_update_pending_mref_trigger(sid, segMref, progMref);
                            }
                        }
                    }
                }
            }

        } while (FALSE);
    }
    return;
}
#endif

#if (SXM_USE_GEN8)
/*******************************************************************************//**
 *
 * \brief Process mRef Trigger messages from SXi8.
 *
 * This function is used to process  mRef dispatch messages from SXi8. The data
 * is processed and if the MRef is valid then it is saved in the appropriate MRef
 * Trigger cache.
 *
 * \param[in] service Service instance
 * \param[in] pMsg    Pointer to message data.
 *
***********************************************************************************/
static void sxm_wbmd_process_mref_dispatch(wbmdService *service, SXMModuleMetadataReferenceDispatch * pMsg) {
    UINT32 fullmRef;
    UINT32 sendMref = 0;
    BOOL cutFound = FALSE;
    BOOL pgFound = FALSE;
    BOOL segFound = FALSE;
    BOOL isCutPending = TRUE;
    BOOL isSegPending = TRUE;
    BOOL isPgmPending = TRUE;
    UINT32 actMrefWBMD;
        
    /* make sure WBMD service is up and running before handling indications */
    if (IS_RUNNING()) {
        if (pMsg->sid == 0) {
            ERROR_PKT("Invalid Mref sid received, value is %d", pMsg->sid);
        }
        else {
            UINT16 tunedSid = get_last_tune_sid();
            UINT32 mRefData = SXM_MREF_ASSOC_LIVE_VALID_FLAG;

            if (tunedSid == pMsg->sid) {
                mRefData |= SXM_MREF_ASSOC_PLAYPOINT_VALID;
            }

            /* check each Mref, if it is marked as valid then process it */
            if (ISVALID_MREF_NOTIFICATION(pMsg->cutMref)) {
                isCutPending = sxm_wbmd_update_mref_msg_cache(service, pMsg->sid,
                    SXM_CUT_MREF_TYPE,
                    pMsg->cutMref,
                    mRefData,
                    cutDataCache,
                    SXM_TRIGGER_CACHE);
                sendMref = cutDataCache[pMsg->sid].mrefMsg[SXM_TRIGGER_CACHE].mRef;
                cutFound = TRUE;
            }
            if (ISVALID_MREF_NOTIFICATION(pMsg->segMref)) {
                isSegPending = sxm_wbmd_update_mref_msg_cache(service, pMsg->sid,
                    SXM_SEG_MREF_TYPE,
                    pMsg->segMref,
                    mRefData,
                    segDataCache,
                    SXM_TRIGGER_CACHE);
                sendMref = segDataCache[pMsg->sid].mrefMsg[SXM_TRIGGER_CACHE].mRef;
                segFound = TRUE;
            }
            if (ISVALID_MREF_NOTIFICATION(pMsg->prgMref)) {
                isPgmPending = sxm_wbmd_update_mref_msg_cache(service, pMsg->sid,
                    SXM_PGM_MREF_TYPE,
                    pMsg->prgMref,
                    mRefData,
                    pgDataCache,
                    SXM_TRIGGER_CACHE);
                sendMref = pgDataCache[pMsg->sid].mrefMsg[SXM_TRIGGER_CACHE].mRef;
                pgFound = TRUE;
            }

            /*****************************************************************************************/
            /* for action mref pass through and inform application logic */
            if (ISVALID_MREF_NOTIFICATION(pMsg->actMref)) {
                actMrefWBMD = BUILD_MREF(pMsg->sid, SXM_ACT_MREF_TYPE, pMsg->actMref);
                if (sxm_wbmd_is_act_entry_for_mref_in_table(actMrefWBMD, NULL)) {
                    /* this is done for currently NOT tuned channel. For currently tuned channel */
                    /* nowPlayingDispatch is used to trigger actions */

                    if ((tunedSid != 0) && (pMsg->sid != tunedSid)) {
                        service->request(SXM_WBMD_TYPE_ACTION_TRIGGER_SENT, actMrefWBMD);
                    }
                }
            }
            /*****************************************************************************************/

            if ((cutFound == TRUE) || (segFound == TRUE) || (pgFound == TRUE)) {
                /* if any MRefs changed then handle all MRef types together in one callback, always send this message */
                if (service->request != NULL) {
                    if ((isCutPending == TRUE) && (isSegPending == TRUE) && (isPgmPending == TRUE)) {
                        /* if there are no known Mrefs and filter is enabled then send Pend notification*/
                        if ((service->filter & SXM_WBMD_FILTER_PEND) != 0) {
                            service->request(SXM_WBMD_TYPE_ALL_TRIGGER_PEND, sendMref);
                        }
                    }
                    else {
                        service->request(SXM_WBMD_TYPE_ALL_TRIGGER_SENT, sendMref);
                    }
                }

                /* if there is a valid cut then check to see if program or segment also valid */
                if (cutFound == TRUE) {
                    if ((segFound == TRUE) || (pgFound == TRUE)) {
                        /* save segment and program mrefs with cut mref, when cuts removed from deep cache after being notified by
                           Content Buffered Indication from module, then program and segment deep caches can also be checked for
                           items to delete */
                        if (isCutPending == FALSE) {
                            CLEAR_MREF_IND_RFU(pMsg->cutMref);
                            fullmRef = BUILD_MREF(pMsg->sid, SXM_CUT_MREF_TYPE, pMsg->cutMref);
                            CACHE_LOCK();
                            sxm_wbmd_cut_update_cache_mref_data(pMsg->sid, fullmRef, pMsg->segMref, pMsg->prgMref);
                            CACHE_UNLOCK();
                        }
                        /* if there is no entry to save mrefs to, then save segment and program mrefs with pending cut trigger */
                        else {
                            sxm_wbmd_cut_update_pending_mref_trigger(pMsg->sid, pMsg->segMref, pMsg->prgMref);
                        }
                    }
                }
            }
        }
    }
    return;
}
#endif

#if (!SXM_USE_GEN8)
/***********************************************************************************
 * Parse mRef Arm messages from SXi.
 *
 * This function is used to parse raw mRef Look Ahead Indication messages from SXi. 
 *
 * \param[in] service  Service instance
 * \param[in] bp       Indication associated buffer
 *
***********************************************************************************/
static void sxm_wbmd_parse_lamref_ind(wbmdService *service, SXMByteBuff *bp) {
    UINT8 indCode;
    UINT16 sid;
    UINT16 mref;
    UINT8 offset;
    MREF_TYPE_SPECIFIER type;
    UINT32 actMref;

    /* make sure WBMD service is up and running before handling indications */
    if (IS_RUNNING()) {
        do {
            /* lets skip over the SXI message opcode (2 bytes) and transaction ID (1 byte)
            start parsing the indication status code followed by payload */
            bskip(SXI_IND_STATUS_CODE_OFFSET);

            indCode = b1();
            if (indCode != IC_NOMINAL) {
                ERROR_PKT("Invalid Mref Indication received, Indication Code = %d", indCode);
                break;
            }
            sid = b2();
            if (sid == 0 || sid > SXI_SP_MAX_SID) {
                ERROR_PKT("Invalid Mref sid received, value is %d", sid);
                break;
            }
            mref = b2();
            offset = b1();
            if (!IS_IN_RANGE(offset, SXM_WBMD_LAMREFIND_OFFSET_MIN, SXM_WBMD_LAMREFIND_OFFSET_MAX)) {
                ERROR_PKT("Invalid offset received, value is %d", (int)offset);
                break;
            }

            type = (MREF_TYPE_SPECIFIER)SXM_GET_LAMREF_TYPE(mref);
            switch (type) {
            case SXM_CUT_MREF_TYPE:
                sxm_wbmd_update_mref_msg_cache(service, sid, type, mref, offset, cutDataCache, SXM_ARM_CACHE);
                break;
            case SXM_PGM_MREF_TYPE:
                sxm_wbmd_update_mref_msg_cache(service, sid, type, mref, offset, pgDataCache, SXM_ARM_CACHE);
                break;
            case SXM_SEG_MREF_TYPE:
                sxm_wbmd_update_mref_msg_cache(service, sid, type, mref, offset, segDataCache, SXM_ARM_CACHE);
                break;
            case SXM_ACT_MREF_TYPE:
                /* for action mref pass through and inform application logic */
                actMref = BUILD_MREF(sid, SXM_ACT_MREF_TYPE, mref);
                if (sxm_wbmd_is_act_entry_for_mref_in_table(actMref, NULL)) {
                    if (service->request != NULL) {
                        service->request(SXM_WBMD_TYPE_ACTION_ARM_SENT, actMref);
                    }
                }
                break;
            default:
                ERROR_PKT("Unexpected type received, value is %d", (int)type);
                break;
            }
        } while (FALSE);
    }
    return;
}
#endif

#if (SXM_USE_GEN8)

/***********************************************************************************
 *
 * \brief Process Look Ahead Mref messages from SXi8.
 *
 * The Mref is processed and saved in the ARM cache. 
 *
 * \param[in] service Service instance
 * \param[in] pMsg    Pointer to message data.
 *
***********************************************************************************/
static void sxm_wbmd_process_la_mref_dispatch(wbmdService *service, SXMModuleLaMetadataReferenceDispatch * pMsg) {
    MREF_TYPE_SPECIFIER type;
    UINT32 actMref;

    /* make sure WBMD service is up and running before handling indications */
    if (IS_RUNNING()) {
        type = (MREF_TYPE_SPECIFIER)SXM_GET_LAMREF_TYPE(pMsg->laMref);
        switch (type) {
        case SXM_CUT_MREF_TYPE:
            sxm_wbmd_update_mref_msg_cache(service, pMsg->sid, type, pMsg->laMref, pMsg->offset, cutDataCache, SXM_ARM_CACHE);
            break;
        case SXM_PGM_MREF_TYPE:
            sxm_wbmd_update_mref_msg_cache(service, pMsg->sid, type, pMsg->laMref, pMsg->offset, pgDataCache, SXM_ARM_CACHE);
            break;
        case SXM_SEG_MREF_TYPE:
            sxm_wbmd_update_mref_msg_cache(service, pMsg->sid, type, pMsg->laMref, pMsg->offset, segDataCache, SXM_ARM_CACHE);
            break;
        case SXM_ACT_MREF_TYPE:
            actMref = BUILD_MREF(pMsg->sid, SXM_ACT_MREF_TYPE, pMsg->laMref);
            if (sxm_wbmd_is_act_entry_for_mref_in_table(actMref, NULL)) {
                if (service->request != NULL) {
                    service->request(SXM_WBMD_TYPE_ACTION_ARM_SENT, actMref);
                }
            }
            break;
        default:
            DEBUG_API("Invalid type received for Look Ahead Dispatch, value is %d", type);
            break;
        }
    }
    return;
}

/***********************************************************************************
 *
 * \brief Process Now Playing Mref messages from SXi8. 
 * Determine if the MRef has changed and if the application needs to be alerted
 * to the change.
 *
 * \param[in] service   Service instance
 * \param[in] sid       SID received from Now Playing dispatch.
 * \param[in] metaType  Type of metadata. Possible choices are SXM_CUT_MREF_TYPE,
 *                                                             SXM_SEG_MREF_TYPE,
 *                                                             SXM_PGM_MREF_TYPE
 * \param[in] xMRef     MRef received from Now Playing dispatch.
 * \param[in] pCache    Pointer to the data cache for the given metaType.
 * \param[out] sendReq  User-provided memory for reporting whether or not the 
 *                      application should be sent a request callback.
 *
 * \retval TRUE         Data for the given MRef has been found.
 * \retval FALSE        Data for the given MRef has NOT been found.
 *
***********************************************************************************/
static BOOL sxm_wbmd_update_now_playing(wbmdService * service, 
                                        SXM_NOW_PLAYING_TYPE *nowPlaying,
                                        UINT16 sid, 
                                        MREF_TYPE_SPECIFIER metaType, 
                                        UINT16 xMRef, 
                                        SXM_WBMD_DATA_ENTRY_CACHE *pCache, 
                                        BOOL *sendReq) {
    BOOL rc = TRUE;
    UINT32 mRef;
    SXM_NOW_PLAYING_TYPE localCacheNowPlaying;

    /* intialize pending flag to NOT pending */
    nowPlaying->pending[metaType] = FALSE;
    /* if we got here then we know the message is valid, so clear the RFU bit, which is used to
       indicate the MRef is valid, as well as other unused/reserved bits */
    CLEAR_MREF_IND_RFU(xMRef);
    mRef = BUILD_MREF(sid, metaType, xMRef);
    nowPlaying->mRef[metaType] = mRef;

    if (IS_MREF_CLEAR(mRef)) {
        /* apparently clear mrefs can occur back to back, no need to clear the same thing twice unless repeat filter
           is not set */
        if (mRef != cacheNowPlaying.mRef[metaType] || (service->filter & SXM_WBMD_FILTER_REPEAT_MREF) == 0) {
            *sendReq = TRUE;
        }
    } else {
        WBMD_LIST_SEARCH_ARG sArg;
        SXM_WBMD_DATA_ENTRY_CACHE *pHead;

        CACHE_LOCK();
        /* search the cache row for items to be marked to save */
        pHead = &pCache[sid];
        sArg.mCriteria.mRef = mRef;
        sArg.bIsFound = FALSE;
        sxm_list_iterate(&pHead->listNodes, sxe_cb_wbmd_mref_search, &sArg);
        CACHE_UNLOCK();

        if (sArg.bIsFound == FALSE) {
            /* if the data has not been saved yet then mark as PENDING and save it */
            nowPlaying->pending[metaType] = TRUE;
            rc = FALSE;
        }

        /* if the MRef has changed then we need to send a request callback */
        NOW_PLAYING_READ(localCacheNowPlaying); 
        if (mRef != localCacheNowPlaying.mRef[metaType]) {
            *sendReq = TRUE;
        } else if ((service->filter & SXM_WBMD_FILTER_REPEAT_MREF) == 0 && (sArg.bIsFound == TRUE)) {
            /* if the Repeat Filter is not set then we need to send a request callback */
            *sendReq = TRUE;
        }
    }
    return rc;
}


/***********************************************************************************
 *
 * \brief Process Now Playing messages from SXi8.
 *
 * This function is used to process Now Playing dispatches from SXi8. The data
 * includes mRef Trigger data and is processed and if the MRef is valid then it is saved 
 * in the appropriate MRef Trigger cache.
 *
 * \param[in] service Service instance
 * \param[in] pMsg    Pointer to message data.
 *
***********************************************************************************/
static void sxm_wbmd_process_now_playing_dispatch(wbmdService *service, SXMModuleNowPlayingDispatch *pMsg) {
    BOOL mRefFound[SXM_MREF_NON_ACTION_TYPE_MAX];
    BOOL isCutPending = FALSE;
    BOOL sendReq = FALSE;
    BOOL sendAll = FALSE;
    BOOL sendAllPend = TRUE;
    BOOL bSidChanged = FALSE;
    UINT32 fullmRef;
    UINT32 sendMref = 0;
    UINT32 count;
    UINT16 lastSID;
    SXM_NOW_PLAYING_TYPE nowPlaying;
    CURRENT_AUDIO_MODE curMode = AUDIO_MODE_LIVE_AUDIO_ACTIVE;
    BOOL bEphemeralFound = FALSE;
    SXM_NOW_PLAYING_TYPE localCacheNowPlaying;
    UINT32 actMrefWBMD;
    SXM_WBMD_ACT curAction;

    /* make sure WBMD service is up and running before handling indications */
    if (IS_RUNNING()) {
        do {
            if (pMsg->sid == 0) {
                DEBUG_API("Invalid Mref sid received, value is %d", pMsg->sid);
                break;
            }

            /*****************************************************************************************/
            /* handle action mref callback by passing through to application in the form of callback */
            if (ISVALID_MREF_NOTIFICATION(pMsg->actMref)) {
                actMrefWBMD = BUILD_MREF(pMsg->sid, SXM_ACT_MREF_TYPE, pMsg->actMref);

                /* make sure have audio playing */
                if ((GET_NOW_PLAYING_SERVICE(pMsg->serviceState) == SEQUENTIAL_PLAYING) &&
                    (GET_NOW_PLAYING_STATE(pMsg->serviceState) != NO_AUDIO_SELECTED)) {

                    if (sxm_wbmd_is_act_entry_for_mref_in_table(actMrefWBMD, &curAction)) {
                        if (sxm_wbmd_is_action_trigger_needed(&curAction)) {
                            lastActionForSentTrigger = curAction;
                            service->request(SXM_WBMD_TYPE_ACTION_TRIGGER_SENT, actMrefWBMD);
                        }
                    }
                }
            }
            /****************************************************************************************/

            memset(&nowPlaying, 0, sizeof(SXM_NOW_PLAYING_TYPE));

            /* if in Live mode and tuned to SID 0 then this is a special case.
               The module will continue sending MRefs for the last SID, ignore these
               and set MRefs to 0. Then if the last SID is tuned again there will
               appear to be a MRef change and the appropriate callback will be made. */
            sxm_audio_extract_sid(&lastSID);
            if (lastSID == 0) {
                NOW_PLAYING_READ(nowPlaying);
                if ((nowPlaying.state == PLAYING_FROM_LIVE_POINT) || (nowPlaying.state == NO_AUDIO_SELECTED)) {
                    if (bSendRadioID == FALSE) {
                        nowPlaying.sid = 0;
                        /* set cut mref to dummy mref for Channel 0 */
                        nowPlaying.mRef[SXM_CUT_MREF_TYPE] = SXM_WBMD_CHANNEL_0_CUT_MREF;
                        nowPlaying.mrefAssociation |= SXM_MREF_ASSOC_PLAYPOINT_VALID;
                        /* no program or segment data for Channel 0 so send clears */
                        NOW_PLAYING_WRITE(nowPlaying);

                        /* Update TRIGGER cache too */
                        (void)sxm_wbmd_update_mref_msg_cache(service, 0, SXM_CUT_MREF_TYPE, SXM_WBMD_CHANNEL_0_CUT_MREF,
                            nowPlaying.mrefAssociation, cutDataCache, SXM_TRIGGER_CACHE);

                        if (service->request != NULL) {
                            if ((service->filter & SXM_WBMD_FILTER_INDIVIDUAL_MREF_CB) == 0) {
                                service->request(SXM_WBMD_TYPE_CUT_PLAY_NOW_SENT, SXM_WBMD_CHANNEL_0_CUT_MREF);
                            }
                            service->request(SXM_WBMD_TYPE_ALL_PLAY_NOW_SENT, SXM_WBMD_CHANNEL_0_CUT_MREF);
                        }
                        /* we only need to do this once when changing to SID 0 */
                        bSendRadioID = TRUE;
                    }
                    break;
                }
            }
            /* if not tuned to SID 0 then clear flag for next time SID 0 is tuned */
            else if (bSendRadioID == TRUE) {
                /* Tuned back from SID 0, hence restoring association */
                (void)sxm_wbmd_update_mref_msg_cache(service, 0, SXM_CUT_MREF_TYPE, SXM_WBMD_CHANNEL_0_CUT_MREF,
                    SXM_MREF_ASSOC_LIVE_VALID_FLAG, cutDataCache, SXM_TRIGGER_CACHE);
                bSendRadioID = FALSE;
            }
            NOW_PLAYING_READ(localCacheNowPlaying);
            nowPlaying.sid = pMsg->sid;
            if (nowPlaying.sid != localCacheNowPlaying.sid) {
                /* SID changed then set flag so new data will be saved as Now Playing */
                bSidChanged = TRUE;
                /* SID changed so send new Request Callback to user */
                sendReq = TRUE;
                sendAll = TRUE;
            }

            /* get state and service conditions */
            nowPlaying.service = GET_NOW_PLAYING_SERVICE(pMsg->serviceState);
            nowPlaying.state = GET_NOW_PLAYING_STATE(pMsg->serviceState);
            /* gather remaining data */
            nowPlaying.trackData.trackDuration = pMsg->durationOfTrack;
            nowPlaying.trackData.trackTimeFromStart = pMsg->timeFromStartOfTrack;
            nowPlaying.trackData.trackRemaining = pMsg->tracksRemaining;
            nowPlaying.trackData.trackTimeRemaining = pMsg->timeRemaining;
            nowPlaying.trackData.trackTimeBefore = pMsg->timeBefore;
            DEBUG_API("Now Playing: Duration = %d, "
                "time from start = %d, "
                "track remaining = %d, "
                "time remaining = %d, "
                "time before = %d",
                nowPlaying.trackData.trackDuration,
                nowPlaying.trackData.trackTimeFromStart,
                nowPlaying.trackData.trackRemaining,
                nowPlaying.trackData.trackTimeRemaining,
                nowPlaying.trackData.trackTimeBefore);

            mRefFound[SXM_CUT_MREF_TYPE] = FALSE;
            /* check each Mref, if it is marked as valid then process it */
            if (ISVALID_MREF_NOTIFICATION(pMsg->cutMref)) {
                /* if in Live mode and the trigger mref is ephemeral and this mref is
                   the same as the current trigger mref then
                   update the now playing cut, if the trigger mref is different then
                   use the trigger mref for the now playing cut */
                sxm_audio_mode_tracker_get_active_mode(&curMode);
                if (curMode == AUDIO_MODE_LIVE_AUDIO_ACTIVE) {
                    CACHE_LOCK();
                    if (GET_EPHEMERAL_BIT(pMsg->sid) != 0) {
                        nowPlaying.mRef[SXM_CUT_MREF_TYPE] = cutDataCache[pMsg->sid].mrefMsg[SXM_TRIGGER_CACHE].mRef;
                        /* ephemeral msg cannot be pending by definition */
                        nowPlaying.pending[SXM_CUT_MREF_TYPE] = FALSE;
                        /* ephemeral message processed, do not need to process cut again */
                        bEphemeralFound = TRUE;

                        if ((localCacheNowPlaying.mRef[SXM_CUT_MREF_TYPE] != cutDataCache[pMsg->sid].mrefMsg[SXM_TRIGGER_CACHE].mRef) ||
                            ((service->filter & SXM_WBMD_FILTER_REPEAT_MREF) == 0))
                        {
                            sendReq = TRUE;
                        }
                    }
                    CACHE_UNLOCK();
                }

                if (bEphemeralFound == FALSE) {
                    isCutPending = !sxm_wbmd_update_now_playing(service,
                        &nowPlaying,
                        pMsg->sid,
                        SXM_CUT_MREF_TYPE,
                        pMsg->cutMref,
                        cutDataCache,
                        &sendReq);
                }
                mRefFound[SXM_CUT_MREF_TYPE] = TRUE;
            }

            mRefFound[SXM_SEG_MREF_TYPE] = FALSE;
            if (ISVALID_MREF_NOTIFICATION(pMsg->segMref)) {
                sxm_wbmd_update_now_playing(service,
                    &nowPlaying,
                    pMsg->sid,
                    SXM_SEG_MREF_TYPE,
                    pMsg->segMref,
                    segDataCache,
                    &sendReq);
                mRefFound[SXM_SEG_MREF_TYPE] = TRUE;
            }

            mRefFound[SXM_PGM_MREF_TYPE] = FALSE;
            if (ISVALID_MREF_NOTIFICATION(pMsg->prgMref)) {
                sxm_wbmd_update_now_playing(service,
                    &nowPlaying,
                    pMsg->sid,
                    SXM_PGM_MREF_TYPE,
                    pMsg->prgMref,
                    pgDataCache,
                    &sendReq);
                mRefFound[SXM_PGM_MREF_TYPE] = TRUE;
            }

            /* finished updating, save cache data if anything new was received */
            if (mRefFound[SXM_CUT_MREF_TYPE] == TRUE ||
                mRefFound[SXM_SEG_MREF_TYPE] == TRUE ||
                mRefFound[SXM_PGM_MREF_TYPE] == TRUE ||
                bSidChanged == TRUE) {
                /* some apps may use MRefAssociation field from Gen7, simulate it here now that
                   we know we have something valid. Since this is Now Playing then this is
                   the Play Point */
                nowPlaying.mrefAssociation = SXM_MREF_ASSOC_PLAYPOINT_VALID;
                /* if we are in Live mode then this is also the Live point */
                if (nowPlaying.state == PLAYING_FROM_LIVE_POINT) {
                    nowPlaying.mrefAssociation |= SXM_MREF_ASSOC_LIVE_VALID_FLAG;
                }
                if (bEphemeralFound == TRUE) {
                    nowPlaying.mrefAssociation |= SXM_MREF_EPHEMERAL_VALID;
                }
                NOW_PLAYING_WRITE(nowPlaying);

                /* if needed, send request callback to application indicating a new Now Playing dispatch needs attention */
                if (sendReq == TRUE && (service->request != NULL)) {
                    for (count = 0; count < SXM_MREF_NON_ACTION_TYPE_MAX; count++) {
                        if (mRefFound[count] == TRUE) {
                            /* if something changed then set flag so we know to send All Now Playing Sent request */
                            sendAll = TRUE;
                            sendMref = nowPlaying.mRef[count];
                            if (nowPlaying.pending[count] == FALSE) {
                                sendAllPend = FALSE;
                                if ((service->filter & SXM_WBMD_FILTER_INDIVIDUAL_MREF_CB) == 0) {
                                    if (((service->filter & SXM_WBMD_FILTER_REPEAT_MREF) == 0) || (sendMref != localCacheNowPlaying.mRef[count])) {
                                        service->request(SXM_WBMD_TYPE_NOTIFICATION + ((count * SXM_NON_ACTION_CACHE_TYPE_MAX) + SXM_NOW_PLAY_CACHE), sendMref);
                                    }
                                }
                            }
                            else if ((service->filter & SXM_WBMD_FILTER_PEND) != 0) {
                                service->request(SXM_WBMD_PEND_NOTIFICATION + ((count * SXM_NON_ACTION_CACHE_TYPE_MAX) + SXM_NOW_PLAY_CACHE), sendMref);
                            }
                        }
                    }
                    /* if something changed then send callback request type All Now Playing Sent, this indicates
                       one or more of Cut, Segment, and Program MRefs have changed. Since all mrefs are included
                       with each Now Playing dispatch there is only need to make one request callback, any valid
                       MRef may be passed */
                    if (sendAll == TRUE) {
                        if (sendAllPend == FALSE) {
                            service->request(SXM_WBMD_TYPE_ALL_PLAY_NOW_SENT, sendMref);
                        }
                        else if ((service->filter & SXM_WBMD_FILTER_PEND) != 0) {
                            service->request(SXM_WBMD_TYPE_ALL_PLAY_NOW_PEND, sendMref);
                        }
                    }
                }

                /* if there is a valid cut then check to see if program or segment also valid */
                if (mRefFound[SXM_CUT_MREF_TYPE] == TRUE) {
                    if ((mRefFound[SXM_SEG_MREF_TYPE] == TRUE) || (mRefFound[SXM_PGM_MREF_TYPE] == TRUE)) {
                        /* save segment and program mrefs with cut mref, when cuts removed from deep cache after being notified by
                           Content Buffered Indication from module, then program and segment deep caches can also be checked for
                           items to delete */
                        if (isCutPending == FALSE) {
                            CLEAR_MREF_IND_RFU(pMsg->cutMref);
                            fullmRef = BUILD_MREF(pMsg->sid, SXM_CUT_MREF_TYPE, pMsg->cutMref);
                            CACHE_LOCK();
                            sxm_wbmd_cut_update_cache_mref_data(pMsg->sid, fullmRef, pMsg->segMref, pMsg->prgMref);
                            CACHE_UNLOCK();
                        }
                        /* if there is no entry to save mrefs to, then save segment and program mrefs with pending cut trigger */
                        else {
                            sxm_wbmd_cut_update_pending_mref_trigger(pMsg->sid, pMsg->segMref, pMsg->prgMref);
                        }
                    }
                }
            }
        } while (FALSE);
    }
    return;
}

#endif

static BOOL sxm_wbmd_is_action_trigger_needed(SXM_WBMD_ACT *pCurAction) {
    BOOL needed = TRUE;

    if (gService->request != NULL) {
        if (gService->filter & SXM_WBMD_FILTER_REPEAT_MREF) {
            if ((pCurAction->mRef == lastActionForSentTrigger.mRef) ||
                (pCurAction->actionCode == lastActionForSentTrigger.actionCode) ||
                (memcmp(pCurAction->actionParam, lastActionForSentTrigger.actionParam, sizeof(lastActionForSentTrigger.actionParam)) == 0)) {
                needed = FALSE;
            }
        }
    }

    return needed;
}

/***********************************************************************************
 * (GEN7 only) notifies high level audio of a new cache entry 
 *
 * \param[in] mref      MREF
 *
 * \retval   none
 *
 *
 *
***********************************************************************************/
static void sxm_wbmd_notify_audio_new_cache_entry(UINT32 mRef) {

#if (!SXM_USE_GEN8) && (SXM_USE_WBMD && SXM_USE_WBMD_AUDIO)
    sxm_hla_audio_notify_wbmd_update_took_place(mRef);
#else 
    UNUSED_VAR(mRef);
#endif
    return;
}

/***********************************************************************************
 * Extract the SID obtained from the Now Playing Dispatch.
 * This might be useful if the app needs to recall the latest content.
 *
 * \param[out] ret      Pointer to user memory that where the SID is stored.
 *
 * \retval SXM_E_OK     Valid SID found.
 * \retval SXM_E_FAULT  NULL pointer provided.
 * \retval SXM_E_INVAL  Invalid SID found.
 *
***********************************************************************************/
INT32 sxm_wbmd_extract_now_playing_sid_internal(UINT16 *ret) {
    INT32 rc = SXM_E_NOENT;
    SXM_NOW_PLAYING_TYPE localCacheNowPlaying;

    NOW_PLAYING_READ(localCacheNowPlaying);

    if (ret == NULL) {
        rc = SXM_E_FAULT;
    }
    else if (localCacheNowPlaying.sid < SXI_SP_MAX_SID_CNT) {
        *ret = (UINT16)localCacheNowPlaying.sid;
        rc = SXM_E_OK;
    }
    return rc;
}


void sxm_wbmd_perform_entry_updated_callback(uint mRef) {
    if ((gService != NULL) && ((gService->filter & SXM_WBMD_FILTER_DATA) != 0) && (gService->request != NULL)) {
        gService->request(SXM_WBMD_DATA_NOTIFICATION + SXM_GET_MREF_TYPE(mRef), mRef);
    }
}
#endif
