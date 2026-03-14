/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************//**
 * \file sxm_seek.c
 * \author Victor Abreu 
 * \date 04/23/2018
 *
 * Implementation file for Seek service
 ******************************************************************************/
#include <sxm_build.h>

#if (SXM_USE_GEN8)


#include "sxm_seek8_incl.h"
#include <sxm_common.h>
#include <sxm_sxi8.h>
#include <audio8/sxm_hla_audio8_incl.h>
#include <audio8/sxm_audio8_internal.h>
#include <util/sxm_noname_internal.h>
#include <util/sxm_callback_incl.h>
#include <sxm_audio8.h>


/* Seek service message types */
typedef enum {
    SEEK_START_MATCHES,
    SEEK_REMOVE_MATCHES,
    SEEK_CLEAN_MATCHES,
    SEEK_UPDATE_CHNLIST
} SEEK_MSG_TYPE;

/* Seek service structure */
typedef struct
{
 
    /* corresponding bit changes everytime a match is found on particular channel */
    UINT8 ticker[CH_AVAIL_MAP_SIZE_BYTES];

    /* list of reported seek matches */
    SXMList matches;

    /* list of seek defines */
    SXMList defines;

    /* notification callback registered by application */
    void(*appCallback)(int, int);

    /* controls if application callbacks are turned on */
    BOOL appCallbackEnabled;

    /* mutex controlling the access to service structure */
    SXMMutex_t dataMutex;

    /* mutex controlling the seek define/undefine process */
    SXMMutex_t seekMutex;

    /* scratch pad area to get list of subscribed channels */
    SXMModuleChannelStatusDispatch chStatus;

    /* scratch pad area to get the list of tunable channels */
    UINT16 chAttribCount;
    SXM_WBMD_CHANNEL_ATTR chAttrib;
    
} SEEK_SERVICE_STRUCT;

/* seek service */
static SEEK_SERVICE_STRUCT service;

#define DATA_LOCK() sxm_mutex_lock(&service.dataMutex)
#define DATA_UNLOCK() sxm_mutex_unlock(&service.dataMutex)

#define SEEK_LOCK() sxm_mutex_lock(&service.seekMutex)
#define SEEK_UNLOCK() sxm_mutex_unlock(&service.seekMutex)

/* SEEK_MONITORING_TMI -> SXi TMI tag conversion table */
static const int seekTmi2sxiTmi[SEEK_MON_TMIS_COUNT] =
{
    SXI_TMI_SONG_ID,                    /* SEEK_MON_TMI_SONG_ID */
    SXI_TMI_ARTIST_ID,                  /* SEEK_MON_TMI_ARTIST_ID */
    SXI_TMI_SPORT_LEAGUE_BROADCAST_ID,  /* SEEK_MON_TMI_LEAGUE_BCAST_ID */
    SXI_TMI_SPORT_TEAM_BROADCAST_ID,    /* SEEK_MON_TMI_TEAM_BCAST_ID */
};



/* private define extract structure */
typedef struct
{
    byte monId;
    SEEK_MONITORING_TMI monTmi;
    size_t monValuesCount;
    UINT32 *pMonValues;
} SEEK_DEFINE_STRUCT;

typedef struct
{
    uint monId;
    SXMListEntry *seekDefineEntry;
    int rc;
} SEEK_EXTRACT_SINGLE_DEFINE_ARG_TYPE;


/* private match extract structure */
typedef struct
{
    uint id;
    SEEK_MATCH_STRUCT * out;
    int rc;
} SEEK_EXTRACT_SINGLE_MATCH_ARG_TYPE;

typedef struct
{
    size_t size;
    SEEK_MATCH_STRUCT * out;
    size_t * count;
    int rc;
} SEEK_EXTRACT_ALL_MATCH_ARG_TYPE;


typedef struct
{
    uint monId;
    int rc;
} SEEK_REMOVE_MATCH_ARG_TYPE;


typedef struct
{
    const SXMSeek * seek;
    SEEK_MATCH_STRUCT * seekMatch;
} SEEK_SEARCH_MATCH_ARG_TYPE;


/* seek channel list found status */
#define SEEK_CHN_LIST_NOT_FOUND             0x00
#define SEEK_CHN_LIST_FOUND                 0x01

#define SEEK_CHN_LIST_SID_NOT_FOUND         0x00
#define SEEK_CHN_LIST_SID_FOUND             0x01



/* private utility function */
static void sxm_seek_undefine_monId(byte monId);
static void sxm_seek_req_app_callback(uint param);
static BOOL sxm_seek_send_message(SEEK_MSG_TYPE msgType, const void *msgData, uint msgSize);


/* private channel list function */
static UINT32 sxm_seek_get_channel_list(void);
static void sxm_seek_update_channel_list(void);
static UINT32 sxm_seek_search_channel_list(UINT16 sid);

/* private event process function */
static void sxm_seek_start_matches(byte monId);
static void sxm_seek_remove_matches(byte monId);
static void sxm_seek_clean_matches(void);
static void sxm_seek_process_match(SXMSeek * seek);


/* private retrofit function */
static void sxm_seek_build_seek_from_cut(UINT32 cutType, SXMSeek *seek, SXM_WBMD_CUT *cut);

/* private define iterator */
static int sxm_seek_search_define_iterator(SXMList *seekDefinelist, SXMListEntry *seekDefineEntry, ptr arg);
static int sxm_seek_remove_define_iterator(SXMList *seekDefinelist, SXMListEntry *seekDefineEntry, ptr monIdArg);
static int sxm_seek_remove_all_define_iterator(SXMList *seekDefinelist, SXMListEntry *seekDefineEntry, ptr arg);
static int sxm_seek_extract_define_iterator(SXMList *seekDefineList, SXMListEntry *seekDefineEntry, ptr arg);


/* private match iterator */
static int sxm_seek_search_match_iterator(SXMList *seekMatchList, SXMListEntry *seekMatchEntry, ptr arg);
static int sxm_seek_remove_monId_match_iterator(SXMList *seekMatchList, SXMListEntry *seekMatchEntry, ptr arg);
static int sxm_seek_remove_sid_match_iterator(SXMList *seekMatchList, SXMListEntry *seekMatchEntry, ptr arg);
static int sxm_seek_expired_match_iterator(SXMList *seekMatchList, SXMListEntry *seekMatchEntry, ptr mRefArg);
static int sxm_seek_extract_match_iterator(SXMList *seekMatchList, SXMListEntry *seekMatchEntry, ptr arg);
static int sxm_seek_extract_all_match_iterator(SXMList *seekMatchList, SXMListEntry *seekMatchEntry, ptr arg);

static void sxm_remove_seek_entry(SXMList *pList, SXMListEntry *pEntry);
static void sxm_clean_seek_list(SXMList *pList);
static void sxm_destroy_seek_list(SXMList *pList);

typedef void (*seek_msg_handler_func)(void *);

/* Helper macros for sending messages to the service
   1. SEEK_SEND(id, var) to send a service specific message with data from 'var'
   2. SEEK_SEND(id) to send a service specific message with no data
*/
#define SEEK_SEND(...) sxm_seek_send_message( \
    HLA_MSG_ARG_TYPE(__VA_ARGS__), \
    HLA_MSG_ARG_DATA_PTR(__VA_ARGS__), \
    HLA_MSG_ARG_DATA_SIZE(__VA_ARGS__))


#define ARG_TYPE(...) EXPAND(GET_ARG_1(__VA_ARGS__))
#define ARG_DETAIL(...) EXPAND(GET_ARG_2(__VA_ARGS__,SEEK_DETAIL_NONE))
#define ARG_MATCH(...) EXPAND(GET_ARG_3(__VA_ARGS__,0,0))

#define NOTIFY_APP(t,d,m) sxm_seek_req_app_callback(SET_SEEK_CALLBACK_STATUS_VALUE(t,d,m))
#define NOTIFY(...) EXPAND(NOTIFY_APP(ARG_TYPE(__VA_ARGS__),ARG_DETAIL(__VA_ARGS__),ARG_MATCH(__VA_ARGS__)))

#define SEEK_INVALID_MONIOR_ID    (SEEK_MAX_MONITOR_ID + 1)


/*******************************************************************************
 *
 * Function    :  sxm_seek_start
 *
 * Description :  This function starts Seek service.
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
int sxm_seek_start(void(*callback)(int, int))
{
    int rc = SXM_E_PIPE;

    /* initialize service memory */
    memset(&service, 0, sizeof(service));

    do {
        if (sxm_mutex_init(&service.dataMutex, SXM_MUTEX_TYPE_RECURSIVE) == SXM_EPAL_OK) {
            if (sxm_mutex_init(&service.seekMutex, SXM_MUTEX_TYPE_RECURSIVE) == SXM_EPAL_OK) {
                    
                sxm_list_create(&service.matches, SXM_LIST_PREALLOCATED);
                sxm_list_create(&service.defines, SXM_LIST_PREALLOCATED);
                        
                service.appCallback = callback;
                service.appCallbackEnabled = TRUE;
                rc = SXM_E_OK;
                break;
            }
            sxm_mutex_destroy(&service.dataMutex);
        }
    } while (FALSE);
    
    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_seek_stop
 *
 * Description :  This function stops Seek service and frees up its resources.
 *
 * Parameters  :
 *
 * Returns     :
 *             :
 *
 * Note        :  A part of HLA termination procedure
 *             :  Executed under exclusive lock. Must be free of other HLA locks.
 ********************************************************************************/
void sxm_seek_stop(void)
{
    sxm_mutex_destroy(&service.seekMutex);
    sxm_mutex_destroy(&service.dataMutex);
    sxm_destroy_seek_list(&service.matches);

    sxm_list_iterate(&service.defines, sxm_seek_remove_all_define_iterator, NULL);
    sxm_list_destroy(&service.defines);
    
    service.appCallbackEnabled = FALSE;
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
void sxm_seek_application_callback_enable(BOOL enable)
{
    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK())
    {
        DATA_LOCK();
        service.appCallbackEnabled = enable;
        DATA_UNLOCK();

    }
    SERVICE_UNLOCK();
}

/*******************************************************************************//**
 *
 * \brief Defines a seek monitor
 *
 * The routine (re)defines a seek monitor.
 *
 * \param[in]  monId            seek monitor ID, a value from SEEK_MIN_MONITOR_ID to SEEK_MAX_MONITOR_ID (inclusive)
 * \param[in]  monTmi           the monitoring TMI tag
 * \param[in]  monValuesCount   the number of monitoring values (number of items in the next argument)
 * \param[in]  monValuesList    the TMI values to monitor
 *
 * \return SXM_E_OK when the operation completes successfully, error code otherwise.
 ********************************************************************************/
int sxm_seek_define(byte monId, SEEK_MONITORING_TMI monTmi, size_t monValuesCount, const uint *monValuesList)
{
    SEEK_DEFINE_STRUCT *define;
    UINT32 *pMonValues;
    size_t i;
   int rc = SXM_E_OK;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK())
    {
        if (monId <= SEEK_MAX_MONITOR_ID &&
            0 <= monTmi && monTmi < SEEK_MON_TMIS_COUNT &&
            0 < monValuesCount && monValuesCount <= SEEK_MAX_MONITORING_VALUES_COUNT)
        {
            if (monValuesList != NULL)
            {
                SEEK_LOCK();    /* avoid interference between define/undefine from different threads */

                /* seek monitor should be disabled, otherwise the enabling command will be ignored */
                sxm_seek_undefine_monId(monId);

                if ((pMonValues = (UINT32*)sxe_malloc(sizeof(UINT32) * monValuesCount)) != NULL)
                {
                    for (i = 0; i < monValuesCount; i++)
                    {
                        pMonValues[i] = (UINT32)monValuesList[i];
                    }

                    if ((define = sxm_list_allocate(sizeof(SEEK_DEFINE_STRUCT))) != NULL) 
                   {
                    
                        define->monId = (byte)monId;
                        define->monTmi = monTmi;
                        define->monValuesCount = monValuesCount;
                        define->pMonValues = pMonValues;
                    
                        if ((rc = sxm_list_add(&service.defines, define, TRUE, NULL)) != SXM_E_OK)
                        {
                            sxe_free(pMonValues);
                            sxm_list_free(define);
                        }
                    }
                    else 
                    {
                        sxe_free(pMonValues);
                        rc = SXM_E_NOMEM;
                    }
                }
                else 
                {
                    rc = SXM_E_NOMEM;
                }

                SEEK_UNLOCK();

                /* Was the defintion added successfully to the list ? */
                if(rc == SXM_E_OK)
                {
                    SEEK_SEND(SEEK_START_MATCHES, monId);
                }

            }
            else
            {
                rc = SXM_E_FAULT;
            }
        }
        else
        {
            rc = SXM_E_INVAL;
        }
    }
    else
    {
        rc = SXM_E_STATE;
    }
    
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Undefines a seek monitor
 *
 * The routine undefines the specified seek monitor.
 *
 * \param[in]  monId            seek monitor ID, a value from SEEK_MIN_MONITOR_ID to SEEK_MAX_MONITOR_ID (inclusive)
 *
 * \return SXM_E_OK when the operation completes successfully, error code otherwise.
 ********************************************************************************/
int sxm_seek_undefine(byte monId)
{
    int rc = SXM_E_OK;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK())
    {
        if (monId <= SEEK_MAX_MONITOR_ID)
        {
            SEEK_LOCK();
            sxm_seek_undefine_monId(monId);
            SEEK_UNLOCK();
        }
        else
        {
            rc = SXM_E_INVAL;
        }
    }
    else
    {
        rc = SXM_E_STATE;
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Undefines all seek monitors
 *
 * \return SXM_E_OK when the operation completes successfully, error code otherwise.
 ********************************************************************************/
int sxm_seek_undefine_all(void)
{
    int rc = SXM_E_OK;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK())
    {
        SEEK_LOCK();            /* avoid interferrence between define/undefine from different threads */
        (void)sxm_list_iterate(&service.defines, sxm_seek_remove_all_define_iterator, NULL);
        SEEK_SEND(SEEK_CLEAN_MATCHES);
        SEEK_UNLOCK();
    }
    else
    {
        rc = SXM_E_STATE;
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts a match by its id
 *
 * \param[in]  id       match id to extract
 * \param[out] pMatch   place where the extracted match information is put to
 *
 * \return SXM_E_OK when the operation completes successfully, error code otherwise.
 ********************************************************************************/
int sxm_seek_extract_match(uint id, SEEK_MATCH_STRUCT *pMatch)
{
    int rc;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK())
    {
        if ( pMatch != NULL)
        {
            SEEK_EXTRACT_SINGLE_MATCH_ARG_TYPE arg;

            arg.id = id;
            arg.out = pMatch;
            arg.rc = SXM_E_NOENT;

            DATA_LOCK();
            (void) sxm_list_iterate(&service.matches, sxm_seek_extract_match_iterator, &arg);
            rc = arg.rc;
            DATA_UNLOCK();
        }
        else
        {
            rc = SXM_E_FAULT;
        }
    }
    else
    {
        rc = SXM_E_STATE;
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts the number of active (non-expired) matches
 *
 * \param[out] pEntryCount      placeholder for the number of matches
 *
 * \return SXM_E_OK when the operation completes successfully, error code otherwise.
 ********************************************************************************/
int sxm_seek_extract_match_count(size_t *pEntryCount)
{
    int rc;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK())
    {
        if (NULL != pEntryCount)
        {
            DATA_LOCK();
            *pEntryCount = sxm_list_size(&service.matches);
            DATA_UNLOCK();
            rc = SXM_E_OK;
        }
        else
        {
            rc = SXM_E_FAULT;
        }
    }
    else
    {
        rc = SXM_E_STATE;
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts the list of active (non-expired) matches
 *
 * \param[out] pMatches placeholder extracted matches
 * \param[in] maxCount  the maximum number of extracted matches
 * \param[out] actCount actual number of extracted matches
 *
 * \return SXM_E_OK when the operation completes successfully, error code otherwise.
 ********************************************************************************/
int sxm_seek_extract_match_list(SEEK_MATCH_STRUCT *pMatches, size_t maxCount, size_t *actCount)
{
    int rc;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK())
    {
        if ((pMatches != NULL) && (actCount != NULL))
        {
            SEEK_EXTRACT_ALL_MATCH_ARG_TYPE arg;

            *actCount = 0;

            arg.size = maxCount;
            arg.out = pMatches;
            arg.count = actCount;
            arg.rc = SXM_E_NOENT;

            DATA_LOCK();
            (void) sxm_list_iterate(&service.matches, sxm_seek_extract_all_match_iterator, &arg);
            rc = arg.rc;
            DATA_UNLOCK();
        }
        else
        {
            rc = SXM_E_FAULT;
        }
    }
    else
    {
        rc = SXM_E_STATE;
    }

    SERVICE_UNLOCK();

    return rc;

}

/*******************************************************************************
 *
 * Function    :  sxm_seek_undefine_monitor
 *
 * Description :  Undefines a seek monitor.
 *                Posts an event to remove all previously found matches for this monitor.
 * Parameters  :
 *          1  :  monId = seek monitor id
 *
 * Returns     :  error code
 *
 * Note        :  Assumes the service is running well
 ********************************************************************************/
 static void sxm_seek_undefine_monId(byte monId)
{
    (void) sxm_list_iterate(&service.defines, sxm_seek_remove_define_iterator, &monId);
    
    /* Seek monitor disabled, all active matches for this monitor kept in the list will
       no longer be monitored and need to be removed.
       However, there can be unprocessed recent sxi seek indications in HLA message queue.
       In order to avoid races, do the removal asynchronously */
    SEEK_SEND(SEEK_REMOVE_MATCHES, monId);
}

/*******************************************************************************
 *
 * Function    :  sxm_seek_process
 *
 * Description :  Seek service processing done here.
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
void sxm_seek_process(uint msgType, const void * msgData, uint msgSize)
{
    switch(msgType) {
        case SEEK_START_MATCHES:
            if ((msgData != NULL) && (sizeof(byte) == msgSize)) {
                sxm_seek_start_matches(*(byte *)msgData);
            }
            break;
        case SEEK_REMOVE_MATCHES:
            if ((msgData != NULL) && (sizeof(byte) == msgSize)) {
                sxm_seek_remove_matches(*(byte *)msgData);
            }
            break;
        case SEEK_CLEAN_MATCHES:
            sxm_seek_clean_matches();
            break;
        case SEEK_UPDATE_CHNLIST:
            sxm_seek_get_channel_list();
            break;
        default:
            break;
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_seek_start_matches
 *
 * Description : Since a new seek was defined, this function checks for any match at the start of the 
 *                    new defintion. 
 *
 * Parameters  :
 *          1  :  mon = monitor id
 *
 * Returns     : None
 *
 * Note        :
 ********************************************************************************/
static void sxm_seek_start_matches(byte monId)
{
    SEEK_EXTRACT_SINGLE_DEFINE_ARG_TYPE arg;
    SXMListEntry newEntry;
    SXMSeek seek;
    SXM_WBMD_CUT cut;
    SXM_WBMD_MREF_NOTIFICATION mrefNotif;
    UINT16 i;


    if (sxm_seek_get_channel_list() == SEEK_CHN_LIST_FOUND)
    {
        arg.monId = monId;            
        arg.seekDefineEntry = &newEntry;
        arg.rc = SXM_E_NOENT;

        SEEK_LOCK(); 
        (void) sxm_list_iterate(&service.defines, sxm_seek_extract_define_iterator, &arg);

        if(arg.rc == SXM_E_OK)
        {
            /* Check if expected content is currently being playing */
            for (i = 0; i < service.chAttribCount; i++)
            {
                if (service.chAttrib.id[i].sid)
                {
                    if(sxm_wbmd_cut_not_extract_by_sid(service.chAttrib.id[i].sid, SXM_TRIGGER_CACHE, &mrefNotif) == SXM_E_OK) 
                    {
                        if (sxm_wbmd_cut_extract(mrefNotif.mRef, &cut) == SXM_E_OK)
                        {
                            if (ISBITSET(cut.valid, SXM_WBMD_CUT_MREF_VALID))
                            {
                                sxm_seek_build_seek_from_cut(SXM_WBMD_TYPE_CUT_TRIGGER_SENT,&seek, &cut);

                                /* Check for matching by calling iterator for new entry */
                                (void)sxm_seek_search_define_iterator(&service.defines, arg.seekDefineEntry, &seek);
                            }
                        }
                    }
                }
            }
        }
        
        SEEK_UNLOCK();
    }

}

/*******************************************************************************
 *
 * Function    :  sxm_seek_remove_matches
 *
 * Description :  Sychronously removes all matches corresponding to the specified seek monitor.
 *
 * Parameters  :
 *          1  :  mon = monitor id
 *
 * Returns     : None
 *
 * Note        :
 ********************************************************************************/
static void sxm_seek_remove_matches(byte monId)
{
    SEEK_REMOVE_MATCH_ARG_TYPE msg;

    msg.monId = monId;
    msg.rc = SXM_E_NOENT;

    DATA_LOCK();
    sxm_list_iterate(&service.matches, sxm_seek_remove_monId_match_iterator, &msg);
    DATA_UNLOCK();

    if (msg.rc == SXM_E_OK)
    {
        NOTIFY(SEEK_MATCHES_GROUP_REMOVED, SEEK_DETAIL_GROUP_MONITOR_ID, monId);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_seek_clean_matches
 *
 * Description :  Sychronously cleans the seek matches list.
 *
 * Parameters  :
 *
 * Returns     : None
 *
 * Note        :
 ********************************************************************************/
static void sxm_seek_clean_matches(void)
{
    DATA_LOCK();
    if (sxm_list_size(&service.matches) > 0) {
        sxm_clean_seek_list(&service.matches);
        NOTIFY(SEEK_MATCHES_GROUP_REMOVED, SEEK_DETAIL_GROUP_ALL);
    }
    DATA_UNLOCK();
}

/*******************************************************************************
 *
 * Function    :  sxm_seek_process_match
 *
 * Description :  Processes SeekInd.
 *
 * Parameters  :
 *          1  :  pData = sxi indication data
 *
 * Returns     : None
 *
 * Note        :
 ********************************************************************************/
static void sxm_seek_process_match(SXMSeek * seek)
{
    SEEK_MATCH_STRUCT *seekMatch;
    SEEK_CALLBACK_TYPE seekCallbackType = SEEK_MATCH_FOUND;
    BOOL matchStatus = FALSE; 
    uint id = 0;
    SEEK_SEARCH_MATCH_ARG_TYPE seekSearchMatchArg;
    seekSearchMatchArg.seek = seek;
    seekSearchMatchArg.seekMatch = NULL;

     /* According to SXi_MoBe04_Extended_Metadata_v1.0_2010-03-29:
        3.3.4.2 Seek Monitor Processing & Reporting
        (INFORMATIVE) Per the policies above, a SeekInd will be generated multiple times if the MonTMI value
        remains constant (and matching a seek value) but other TMI fields listed in RptTMI[] change.
        This is useful for use cases such as providing ongoing score change alerts.
        
        It means that already reported seek matches can be updated. */

     DATA_LOCK();
     
    sxm_list_iterate(&service.matches, sxm_seek_search_match_iterator, &seekSearchMatchArg);
    if (seekSearchMatchArg.seekMatch != NULL)
    {
        /* repeated notification -- update the existing match */
        memcpy(&seekSearchMatchArg.seekMatch->seek, seek, sizeof(seekSearchMatchArg.seekMatch->seek));

        id = seekSearchMatchArg.seekMatch->id;
        seekCallbackType = SEEK_MATCH_UPDATED;
        matchStatus = TRUE; 
    }
    else
    {
        /* new match found */
        seekMatch = sxm_list_allocate(sizeof(SEEK_MATCH_STRUCT));
        
        if (seekMatch)
        {
            UINT8 ticker_index = (UINT8)((CH_AVAIL_MAP_SIZE_BYTES - 1) - (seek->sid  >> 3));
            UINT8 ticker_mask = (UINT8)(0x01 << (seek->sid  & 0x07));
            
            memcpy(&seekMatch->seek, seek, sizeof(seekMatch->seek));

            /* Match ID is encoded into 16 bits.
            There are 1023 SIDs (10 bits), 8 Seek Monitors (3 bits)
            and maximum of 2 active matches for every channel - from MetadataInd and from LAMetadataInd (ticker: 1 bit).
            Total: 14 bits used. */
            seekMatch->id = ((uint)seek->sid << 4) | ((uint)seek->id << 1) | ((service.ticker[ticker_index] & ticker_mask) != 0 ? 1u : 0u);
            service.ticker[ticker_index] ^= ticker_mask;    /* tick */

            /* Match ID duplicates should never appear in the list.
            Will not search for duplicates before adding new match.
            In case a duplicate somehow appears, the new match is inserted at the head of the list
            (before any other) and, thus, Match ID based extractions always process the newest data.
            Garbage collection of possible lost old matches is done in processing "seek end" event. */
            sxm_list_add(&service.matches, seekMatch, TRUE, NULL);

            id = seekMatch->id;
            seekCallbackType = SEEK_MATCH_FOUND;
            matchStatus = TRUE; 
            
        }
    }
    
    DATA_UNLOCK();

    if(matchStatus == TRUE) 
    {
        NOTIFY(seekCallbackType, SEEK_DETAIL_NONE, id);
    }
    
}

/*******************************************************************************//**
 *
 * \brief Seek service wbmd update processing done here.
 *
 * \param[in]  mRef    Pointer to updated metadata reference.
 *
 * \return None.
 ********************************************************************************/
void sxm_seek_process_wbmd_cut_notificaton(UINT32 cutType, UINT32 mRef)
{
    MREF_TYPE_SPECIFIER mrefType = SXM_GET_MREF_TYPE(mRef);
    UINT16 sid = SXM_GET_MREF_WSID(mRef);
    SXMSeek seek;
    SXM_WBMD_CUT cut;


    /* for roboustness check, lets make sure it is CUT MREF */
    if (mrefType == SXM_CUT_MREF_TYPE)
    {
            if (cutType == SXM_WBMD_TYPE_CUT_TRIGGER_SENT)
            {
                  /* There is a transition in song, lets remove any expired match */
                  DATA_LOCK();
                  sxm_list_iterate(&service.matches, sxm_seek_expired_match_iterator, &mRef);
                  DATA_UNLOCK();
            }

            /* Is the SID allowed for seeking ? */
            if(!SXM_IS_MREF_CLEAR(mRef) && (sxm_seek_search_channel_list(sid) == SEEK_CHN_LIST_SID_FOUND))
            {
                if (sxm_wbmd_cut_extract(mRef, &cut) == SXM_E_OK)
                {
                    /* for roboustness check, lets make sure the MREF is vaild */
                    if (ISBITSET(cut.valid, SXM_WBMD_CUT_MREF_VALID))
                    {

                        sxm_seek_build_seek_from_cut(cutType, &seek, &cut);
                        
                        SEEK_LOCK();
                        sxm_list_iterate(&service.defines, sxm_seek_search_define_iterator, &seek);
                        SEEK_UNLOCK();
                    }
                }
            }
        
    }
    
}

/*******************************************************************************
 *
 * \brief This function processes a channel status dispatch.
 *
 *
 *
 * \param[in] pDispatch     channel status dispatch data.
 *
 ********************************************************************************/
void sxm_seek_process_channel_status_dispatch(const SXMModuleChannelStatusDispatch *pDispatch) {
    
    /* update the channel list */
    service.chStatus = *pDispatch;
    sxm_seek_update_channel_list();
}

/*******************************************************************************
 *
 * \brief This function processes an override change
 *
 *
 *
 * \param[in] void
 *
 ********************************************************************************/
void sxm_seek_update_overide(void){

    /* update the seek channel list based on the new overrides setting */
    sxm_seek_update_channel_list();
}

/*******************************************************************************
 *
 * \brief This function process a WBMD channel table update 
 *
 *
 *
 * \param[in] void
 *
 ********************************************************************************/

void sxm_seek_update_ch_table(void) {
    
    /* update the channel list based on the new WBMD table */
     sxm_seek_update_channel_list();
}

/*******************************************************************************
 *
 * Function    :  sxm_seek_fill_from_cut
 *
 * Description : 
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_seek_build_seek_from_cut(UINT32 cutType, SXMSeek *seek, SXM_WBMD_CUT *cut)
{
    SXM_WBMD_MREF_NOTIFICATION mrefData;

    /* for roboustness initialize the seek */
    memset(seek, 0, sizeof(SXMSeek));
    
    /* default the seek ID to invalid */
    seek->id = SEEK_INVALID_MONIOR_ID;

    /* get the sid from the MREF */
    seek->sid = SXM_GET_MREF_WSID(cut->mRef);
    
    /* channel number is needed in informational purposes only, ignore return code */
     sxm_wbmd_ch_entry_extract_channel_value(seek->sid, &seek->channel);

    if (ISBITSET(cut->valid, SXM_WBMD_CUT_PID_VALID))
    {
        seek->pid = cut->dpid.pid;

        if (cut->dpid.type == SXM_PID_MUSIC)
        {
            seek->m.songid = cut->dpid.data.music.songid;
            BITSET(seek->m.valid, SONG_ID_VALID_BIT);
        }
        else if (cut->dpid.type == SXM_PID_SPORTS)
        {
            seek->m.teambroadcastid[0] = cut->dpid.data.sports.away;
            seek->m.teambroadcastid[1] = cut->dpid.data.sports.home;
            seek->m.leaguebroadcastid = cut->dpid.data.sports.league;
            seek->m.teambroadcastbias = cut->dpid.data.sports.bflag;

            /* Sports League ID should be encoded in Teams IDs. Bits [22:16] */
            seek->m.teambroadcastid[0] |= ((uint)seek->m.leaguebroadcastid << 16);
            seek->m.teambroadcastid[1] |= ((uint)seek->m.leaguebroadcastid << 16);

            BITSET(seek->m.valid, SPORTS_TEAM_VALID_BIT);
            BITSET(seek->m.valid, SPORTS_LEAGUE_VALID_BIT);
            BITSET(seek->m.valid, SPORTS_TEAM_BIAS_VALID_BIT);
        }
    }
    if (ISBITSET(cut->valid, SXM_WBMD_CUT_ALBUM_VALID))
    {
        memcpy(&seek->m.albumname[0], &cut->album[0], SXI_ALBUM_NAME_MAX);
        BITSET(seek->m.valid, ALBUM_NAME_VALID_BIT);
    }
    if (ISBITSET(cut->valid, SXM_WBMD_CUT_ARTISTID_VALID))
    {
        seek->m.artistid = cut->artistID;
        BITSET(seek->m.valid, ARTIST_ID_VALID_BIT);
    }
    if (ISBITSET(cut->valid, SXM_WBMD_CUT_INFO_VALID))
    {
        memcpy(&seek->m.content[0], &cut->info[0], SXI_CONTENT_INFO_CHAR_MAX);
        BITSET(seek->m.valid, CONTENT_INFO_VALID_BIT);
    }

    seek->mRef = cut->mRef;
    seek->cutType = cutType;

    /* Is it  arm or look ahead MREF ? */
    if((cutType == SXM_WBMD_TYPE_CUT_ARM_SENT) &&  
        (sxm_wbmd_cut_notification_extract(cut->mRef,SXM_ARM_CACHE,&mrefData) == SXM_E_OK))
    {
        seek->offset = mrefData.mRefData.offset; 
        seek->time = (UINT32)sxm_time_now() + seek->offset;
    }

    
}

/*******************************************************************************
 *
 * Function    :  sxm_seek_get_channel_list
 *
 * Description :  This function finds get the channel list
 *
 * Parameters  : None
 *
 * Returns     : None
 *
 * Note        :
 ********************************************************************************/
static UINT32 sxm_seek_get_channel_list(void) {

    UINT32 nextChnListStatus = SEEK_CHN_LIST_NOT_FOUND;
    UINT8 overrides = SXI_OVERRIDE_ALL_DISABLED;
    
    /* get all subscripted channels */
    /* Is there subscripted channels ? */
    if (sxm_sxi8_channel_status_dispatch_extract(&service.chStatus) == SXM_E_OK) {

        /* The SXe8 send SeekInd messages only for available and subscribed channels. The application can further filter
                out mature and locked channels by using the overrides method. */

        /* For example, If a channel is mature and the override is set to FALSE, then the channel is filtered out of the channel list. */
        /* Yet another example, If a channel is mature and the override is set to TRUE, then the channel is NOT filtered out of the channel list. */

        /* for seek, the application can filter out channels using the overrides method for mature and lock channel. 
                Since the mature channels can be filtered out of the seek message, therefore use the global override setting as inputted by the applicaton 
                Since the lock channels can be filtered out of the seek message, therefore use the global override setting as inputted by the application */
                
        /* Get the global override bits */
         sxm_audio_extract_overrides_internal(&overrides);

        /*Since skip and unrestricted filtering is NOT allowed in seek, then lets automatically overrides skip and unrestricted 
                 By automatically overriding then there is NO filtering for skip or unrestricted channels */
        overrides = (UINT8)(overrides | ((1<<SKP_BIT) | (1<<UNR_BIT)));
        overrides = (UINT8)(overrides & (~(1<< UNS_BIT)));
        
        if (sxm_wbmd_ch_wattr_sort_chnum_sidmap_extract(SXM_WBMD_CAT_ALL_NUM, overrides,
            (UINT8 *)service.chStatus.chAvailMap, &service.chAttribCount, &service.chAttrib) == SXM_E_OK) {
            nextChnListStatus = SEEK_CHN_LIST_FOUND;

        }
    }
    
    return nextChnListStatus;

}

/*******************************************************************************
 *
 * Function    :  sxm_seek_update_channel_list
 *
 * Description :  This function updates the channel list
 *
 * Parameters  : None
 *
 * Returns     : None
 *
 * Note        :
 ********************************************************************************/
static void sxm_seek_update_channel_list(void) {

    UINT8 overrides = SXI_OVERRIDE_ALL_DISABLED;

    /* The SXe8 send SeekInd messages only for available and subscribed channels. The application can further filter
            out mature and locked channels by using the overrides method. */
    
    /* For example, If a channel is mature and the override is set to FALSE, then the channel is filtered out of the channel list. */
    /* Yet another example, If a channel is mature and the override is set to TRUE, then the channel is NOT filtered out of the channel list. */
    
    /* for seek, the application can filter out channels using the overrides method for mature and lock channel. 
            Since the mature channels can be filtered out of the seek message, therefore use the global override setting as inputted by the applicaton 
            Since the lock channels can be filtered out of the seek message, therefore use the global override setting as inputted by the application */
            
    /* Get the global override bits */
     sxm_audio_extract_overrides_internal(&overrides);
    
    /*Since skip and unrestricted filtering is NOT allowed in seek, then lets automatically overrides skip and unrestricted 
             By automatically overriding then there is NO filtering for skip or unrestricted channels */
    overrides = (UINT8)(overrides | ((1<<SKP_BIT) | (1<<UNR_BIT)));
    overrides = (UINT8)(overrides & (~(1<< UNS_BIT)));


    sxm_wbmd_ch_wattr_sort_chnum_sidmap_extract(SXM_WBMD_CAT_ALL_NUM, overrides,
         (UINT8 *)service.chStatus.chAvailMap, &service.chAttribCount, &service.chAttrib);

    /*remove matches for unsubscribed sids */
    DATA_LOCK();
    sxm_list_iterate(&service.matches, sxm_seek_remove_sid_match_iterator, NULL);
    DATA_UNLOCK();
    
}

/*******************************************************************************
 *
 * Function    :  sxm_seek_search_channel_list
 *
 * Description :  This function finds the next channel to scan 
 *
 * Parameters  : None
 *
 * Returns     : None
 *
 * Note        :
 ********************************************************************************/
static UINT32 sxm_seek_search_channel_list(UINT16 sid) {

    UINT32 SidInChnListStatus = SEEK_CHN_LIST_SID_NOT_FOUND;
    UINT16 chAttribIndex; 

    for(chAttribIndex = 0; chAttribIndex < service.chAttribCount; chAttribIndex++)
    {
        /* Is the sid in the list ? */
        if(service.chAttrib.id[chAttribIndex].sid == sid)
        {
            SidInChnListStatus = SEEK_CHN_LIST_SID_FOUND;
            break;
        }
    }

    return SidInChnListStatus;
}

/*******************************************************************************
 *
 * Function    :  sxm_seek_search_define_iterator
 *
 * Description : 
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static int sxm_seek_search_define_iterator(SXMList *seekDefinelist, SXMListEntry *seekDefineEntry, ptr arg)
{
    SXMSeek *seekArg = (SXMSeek *)arg;
    SEEK_DEFINE_STRUCT *defineData = (SEEK_DEFINE_STRUCT *)seekDefineEntry->data;
    size_t i;
    BOOL found = FALSE;
    UNUSED_VAR(seekDefinelist);

    seekArg->is_end = FALSE;

    switch (defineData->monTmi)
    {
        case SEEK_MON_TMI_SONG_ID:
        {
            for (i = 0; i < defineData->monValuesCount; i++)
            {
                if (ISBITSET(seekArg->m.valid, SONG_ID_VALID_BIT) &&
                    (seekArg->m.songid == defineData->pMonValues[i]))
                {
                    seekArg->matched = seekArg->m.songid;
                    found = TRUE;
                    break;
                }
            }
        }
        break;
        case SEEK_MON_TMI_ARTIST_ID:
        {
            for (i = 0; i < defineData->monValuesCount; i++)
            {
                if (ISBITSET(seekArg->m.valid, ARTIST_ID_VALID_BIT) &&
                    (seekArg->m.artistid == defineData->pMonValues[i]))
                {
                    seekArg->matched = seekArg->m.artistid;
                    found = TRUE;
                    break;
                }
            }
        }
        break;
        case SEEK_MON_TMI_LEAGUE_BCAST_ID:
        {
            for (i = 0; i < defineData->monValuesCount; i++)
            {
                if (ISBITSET(seekArg->m.valid, SPORTS_LEAGUE_VALID_BIT) &&
                    (seekArg->m.leaguebroadcastid == defineData->pMonValues[i]))
                {
                    seekArg->matched = seekArg->m.leaguebroadcastid;
                    found = TRUE;
                    break;
                }
            }
        }
        break;
        case SEEK_MON_TMI_TEAM_BCAST_ID:
        {
            for (i = 0; i < defineData->monValuesCount; i++)
            {
                if (ISBITSET(seekArg->m.valid, SPORTS_TEAM_VALID_BIT))
                {
                    if (seekArg->m.teambroadcastid[0] == (defineData->pMonValues[i]))
                    {
                        seekArg->matched = seekArg->m.teambroadcastid[0];
                        found = TRUE;
                        break;
                    } else if (seekArg->m.teambroadcastid[1] == (defineData->pMonValues[i]))
                    {
                        seekArg->matched = seekArg->m.teambroadcastid[1];
                        found = TRUE;
                        break;
                    }
                }
            }
        }
        break;
        default:
            break;
    }

    if (found)
    {
        SXMSeek saved_seek;

        /* Copy already filled seek data */
        memcpy(&saved_seek, seekArg, sizeof(SXMSeek));

        /* Set rest data */
        seekArg->id = defineData->monId;
        saved_seek.id = defineData->monId;
        saved_seek.tmi = (ushort)seekTmi2sxiTmi[defineData->monTmi];

        if (sxm_wbmd_ch_extract_channel_attributes(saved_seek.sid, &saved_seek.chattr) == SXM_E_OK)
        {
            /* process the seek match. */
            sxm_seek_process_match(&saved_seek);
        }
        
    }
    return TRUE;
    
}

/*******************************************************************************
 *
 * Function    :  sxm_seek_remove_define_iterator
 *
 * Description : 
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static int sxm_seek_remove_define_iterator(SXMList *seekDefinelist, SXMListEntry *seekDefineEntry, ptr monIdArg)
{
    SEEK_DEFINE_STRUCT *defineData = (SEEK_DEFINE_STRUCT *)seekDefineEntry->data;

    if (defineData->monId == *(byte *)monIdArg)
    {
        if (defineData->pMonValues != NULL)
        {
            sxe_free(defineData->pMonValues);
        }
        sxm_remove_seek_entry(seekDefinelist, seekDefineEntry);      
        return FALSE;
    }

    return TRUE;
}

/*******************************************************************************
 *
 * Function    :  sxm_seek_remove_all_defines_iterator
 *
 * Description : 
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static int sxm_seek_remove_all_define_iterator(SXMList *seekDefinelist, SXMListEntry *seekDefineEntry, ptr arg)
{
    SEEK_DEFINE_STRUCT *defineData = (SEEK_DEFINE_STRUCT *)seekDefineEntry->data;
    UNUSED_VAR(arg);
    if (defineData->pMonValues != NULL)
    {
        sxe_free(defineData->pMonValues);
    }
    sxm_remove_seek_entry(seekDefinelist, seekDefineEntry);  

    return TRUE;
}

/*******************************************************************************
 *
 * Function    :  sxm_seek_extract_list_entry_define_iterator
 *
 * Description :  
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static int sxm_seek_extract_define_iterator(SXMList *seekDefineList, SXMListEntry *seekDefineEntry, ptr arg)
{
    SEEK_EXTRACT_SINGLE_DEFINE_ARG_TYPE * seekExtractSingleDefineArg = (SEEK_EXTRACT_SINGLE_DEFINE_ARG_TYPE *)arg;
    SEEK_DEFINE_STRUCT * seekDefineData = (SEEK_DEFINE_STRUCT *)seekDefineEntry->data;

    UNUSED_VAR(seekDefineList);

    if (seekDefineData->monId == seekExtractSingleDefineArg->monId)
    {
        memcpy(seekExtractSingleDefineArg->seekDefineEntry, seekDefineEntry, sizeof(*(seekExtractSingleDefineArg->seekDefineEntry)));
        seekExtractSingleDefineArg->rc = SXM_E_OK;
        return FALSE;
    }

    return TRUE;
}

/*******************************************************************************
 *
 * Function    :  sxm_seek_search_match_iterator
 *
 * Description : 
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static int sxm_seek_search_match_iterator(SXMList *seekMatchList, SXMListEntry *seekMatchEntry, ptr arg)
{
    SEEK_SEARCH_MATCH_ARG_TYPE * seekSearchMatchArg = (SEEK_SEARCH_MATCH_ARG_TYPE *)arg;
    SEEK_MATCH_STRUCT * seekMatchData = (SEEK_MATCH_STRUCT *)seekMatchEntry->data;

    UNUSED_VAR(seekMatchList);

    if ((seekSearchMatchArg->seek->sid == seekMatchData->seek.sid) &&
        (seekSearchMatchArg->seek->tmi == seekMatchData->seek.tmi) &&
        (seekSearchMatchArg->seek->matched == seekMatchData->seek.matched))
    {
        seekSearchMatchArg->seekMatch = seekMatchData;
        return FALSE;
    }

    return TRUE;
}

/*******************************************************************************
 *
 * Function    :  sxm_seek_remove_monId_match_iterator
 *
 * Description :  
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static int sxm_seek_remove_monId_match_iterator(SXMList *seekMatchList, SXMListEntry *seekMatchEntry, ptr arg)
{
    SEEK_REMOVE_MATCH_ARG_TYPE * seekRemoveMatchArg = (SEEK_REMOVE_MATCH_ARG_TYPE *)arg;
    SEEK_MATCH_STRUCT * seekMatchData = (SEEK_MATCH_STRUCT *)seekMatchEntry->data;

    if (seekRemoveMatchArg->monId == seekMatchData->seek.id)
    {
        sxm_remove_seek_entry(seekMatchList, seekMatchEntry);
        seekRemoveMatchArg->rc = SXM_E_OK;
    }
    return TRUE;
}


/*******************************************************************************
 *
 * Function    :  sxm_seek_remove_sid_match_iterator
 *
 * Description :  
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static int sxm_seek_remove_sid_match_iterator(SXMList *seekMatchList, SXMListEntry *seekMatchEntry, ptr arg)
{
    SEEK_MATCH_STRUCT * seekMatchData = (SEEK_MATCH_STRUCT *)seekMatchEntry->data;
    UNUSED_VAR(arg);

    if (sxm_seek_search_channel_list(seekMatchData->seek.sid) == SEEK_CHN_LIST_SID_NOT_FOUND)
    {
        uint id = seekMatchData->id;
        sxm_remove_seek_entry(seekMatchList, seekMatchEntry);
        NOTIFY(SEEK_MATCH_EXPIRED, SEEK_DETAIL_NONE, id);
    }
    
    return TRUE;
}

/*******************************************************************************
 *
 * Function    :  sxm_seek_expired_match_iterator
 *
 * Description : 
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static int sxm_seek_expired_match_iterator(SXMList *seekMatchList, SXMListEntry *seekMatchEntry, ptr mRefArg)
{
    SEEK_MATCH_STRUCT * seekMatchData = (SEEK_MATCH_STRUCT *)seekMatchEntry->data;
    UINT32 mRef = (*(UINT32 *)mRefArg);

 
    /* garbage collection mode
       remove everything related to the same channel (matches older than the just expired one) */
    if (SXM_GET_MREF_WSID(mRef) == seekMatchData->seek.sid)
    {
 
        /* Is it playing now  ?  (TRIGGER or expired ARM) */
        if(seekMatchData->seek.offset == 0)
        {
            if(seekMatchData->seek.mRef != mRef)
            {
                uint id = seekMatchData->id;
                sxm_remove_seek_entry(seekMatchList, seekMatchEntry);
                NOTIFY(SEEK_MATCH_EXPIRED, SEEK_DETAIL_NONE, id);
            }
        }
 
        else
        {
            /* It is arm, check if the timing has expired */
            UINT32 timeNow = (UINT32)sxm_time_now();
            
            /* Is it expired ? */
            if(timeNow > seekMatchData->seek.time)
            {
                if(seekMatchData->seek.mRef != mRef)
                {
                    uint id = seekMatchData->id;
                    sxm_remove_seek_entry(seekMatchList, seekMatchEntry);
                    NOTIFY(SEEK_MATCH_EXPIRED, SEEK_DETAIL_NONE, id);
                }
                else 
                {
                    seekMatchData->seek.offset = 0;
                }
            }
            else
            {
                /* adjust the offset */
                seekMatchData->seek.offset = seekMatchData->seek.offset - (UINT32) (seekMatchData->seek.time - timeNow);
            }
        }
        
    }

    return TRUE;
}

/*******************************************************************************
 *
 * Function    :  sxm_seek_extract_match_iterator
 *
 * Description :  
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static int sxm_seek_extract_match_iterator(SXMList *seekMatchList, SXMListEntry *seekMatchEntry, ptr arg)
{
    SEEK_EXTRACT_SINGLE_MATCH_ARG_TYPE * seekExtractSingleMatchArg = (SEEK_EXTRACT_SINGLE_MATCH_ARG_TYPE *)arg;
    SEEK_MATCH_STRUCT * seekMatchData = (SEEK_MATCH_STRUCT *)seekMatchEntry->data;

    UNUSED_VAR(seekMatchList);

    if (seekMatchData->id == seekExtractSingleMatchArg->id)
    {
        UINT32 timeNow = (UINT32)sxm_time_now();
        if(timeNow < seekMatchData->seek.time)
        {
            seekMatchData->seek.offset = seekMatchData->seek.offset - (UINT32) (seekMatchData->seek.time - timeNow);
        }
        else 
        {
            seekMatchData->seek.offset = 0; 
        }
        
        memcpy(seekExtractSingleMatchArg->out, seekMatchData, sizeof(*(seekExtractSingleMatchArg->out)));
        
        seekExtractSingleMatchArg->rc = SXM_E_OK;
        return FALSE;
    }

    return TRUE;
}

/*******************************************************************************
 *
 * Function    :  sxm_seek_extract_all_match_iterator
 *
 * Description :  
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static int sxm_seek_extract_all_match_iterator(SXMList *seekMatchList, SXMListEntry *seekMatchEntry, ptr arg)
{
    SEEK_EXTRACT_ALL_MATCH_ARG_TYPE * seekExtractAllMatchArg = (SEEK_EXTRACT_ALL_MATCH_ARG_TYPE *)arg;
    SEEK_MATCH_STRUCT * seekMatchData = (SEEK_MATCH_STRUCT *)seekMatchEntry->data;

    UNUSED_VAR(seekMatchList);

    if (*seekExtractAllMatchArg->count < seekExtractAllMatchArg->size)
    {
        UINT32 timeNow = (UINT32)sxm_time_now();

        if(timeNow < seekMatchData->seek.time)
        {
            seekMatchData->seek.offset = seekMatchData->seek.offset - (UINT32) (seekMatchData->seek.time - timeNow);
        }
        else 
        {
            seekMatchData->seek.offset = 0; 
        }

        memcpy(&(seekExtractAllMatchArg->out[(*seekExtractAllMatchArg->count)++]), seekMatchData, sizeof(*seekExtractAllMatchArg->out));
        seekExtractAllMatchArg->rc = SXM_E_OK;

        return TRUE;
    }

    return FALSE;
}


/***************************************************************************//**
 *
 * \brief Sets overrides for seek
 *
 * \param[in] lck boolean locked value
 * \param[in] mat boolean mature value
 *
 * \return SXM_E_OK  if operation successfull and error code otherwise
 *
 ********************************************************************************/
int sxm_seek_set_overrides(BOOL lck, BOOL mat) {

    int rc;
    BOOL skp, uns;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        if((rc = sxm_audio_get_overrides(&skp,NULL,NULL,&uns,NULL)) == SXM_E_OK) {
            rc = sxm_audio_set_overrides_no_unr(skp, lck, mat, uns);
        }
    } else {
        rc = SXM_E_STATE;
    }
    SERVICE_UNLOCK();

    return rc;

}

/***************************************************************************//**
 *
 * \brief Gets overrides for seek.
 *
 * \param[out] pSkp pointer to boolean skipped value
 * \param[out] pLck pointer to boolean locked value
 * \param[out] pMat pointer to boolean mature value
 * \param[out] pUns pointer to boolean unsubscribed value
 *
 * \return SXM_E_OK  if operation successfull and error code otherwise
 *
 ********************************************************************************/
int sxm_seek_get_overrides(BOOL *pLck, BOOL *pMat) {

    int rc;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        rc = sxm_audio_get_overrides(NULL, pLck, pMat, NULL, NULL);
    } else {
        rc = SXM_E_STATE;
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_seek_req_app_callback
 *
 * Description :  This function informs application that SEEK service has something to report.
 *
 * Parameters  :
 *          1  :  param = callback parameter value
 *
 * Returns     :
 *
 * Note        :
 ************************************************8********************************/
static void sxm_seek_req_app_callback(uint param)
{
    BOOL localCallbackEnabled;

    DATA_LOCK();
    localCallbackEnabled = service.appCallbackEnabled;
    DATA_UNLOCK();

    if (localCallbackEnabled)
    {
        sxm_callback_req(service.appCallback, SXM_AUDIO_CALLBACK_SEEK, param);
    }
}

/*******************************************************************************
*
* Function    :  sxm_seek_send_message
*
* Description :  Sends a service-specific message
*
* Parameters  :  msgType       - message type
*                msgData       - pointer to message data
*                msgSize       - message data size in bytes
*
* Returns     :  Returns TRUE if successful and FALSE otherwise
********************************************************************************/
static BOOL sxm_seek_send_message(SEEK_MSG_TYPE msgType, const void *msgData, uint msgSize)
{
    return sxm_hla_audio_send_any_message(HLA_SEEK_SPECIFIC, msgType, msgData, msgSize, FALSE);
}

/*******************************************************************************
*
* Function    :  sxm_remove_seek_entry
*
* Description :  Removes seek entry from the list as frees memory associeated with entry data.
*
* Parameters  :  pList       - list pointer
*                pEntry      - pointer to entry being removed.
*
* Returns     :
********************************************************************************/
static void sxm_remove_seek_entry(SXMList *pList, SXMListEntry *pEntry) {
    sxm_list_remove(pList, pEntry);
    sxm_list_free(sxm_list_data(pEntry));
}

/*******************************************************************************
*
* Function    :  sxm_clean_seek_list
*
* Description :  Removes all entries from the list as frees memory associeated with each entry data.
*
* Parameters  :  pList       - list pointer
*
* Returns     :
********************************************************************************/
static void sxm_clean_seek_list(SXMList *pList) {
    SXMListEntry *pEntry;
    while ((pEntry = sxm_list_first(pList)) != NULL) { sxm_remove_seek_entry(pList, pEntry); }
}

/*******************************************************************************
*
* Function    :  sxm_destroy_seek_list
*
* Description :  Removes all entries from the list as frees memory associeated with each entry data.
*                It will also destroy list and memory associated with it after all entries removed.
*
* Parameters  :  pList       - list pointer
*
* Returns     :
********************************************************************************/
static void sxm_destroy_seek_list(SXMList *pList) {
    sxm_clean_seek_list(pList);
    sxm_list_destroy(pList);
}

#endif /* SXM_USE_GEN8 */




