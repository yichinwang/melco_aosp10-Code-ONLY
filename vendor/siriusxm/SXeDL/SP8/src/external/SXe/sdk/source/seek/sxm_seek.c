/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************//**
 * \file sxm_seek.c
 * \author Sergey Morenkov
 * \date 10/14/2016
 *
 * Implementation file for Seek service
 ******************************************************************************/
#include <sxm_build.h>

#if (!SXM_USE_GEN8)


#include "sxm_seek_incl.h"
#include <sxm_common.h>
#include <audio/sxm_hla_audio_incl.h>
#include <audio/sxm_audio_internal.h>
#include <util/sxm_noname_internal.h>
#include <util/sxm_callback_incl.h>
#include <sxi/sxm_sxi_internal.h>
#include <wbmd/sxm_wbmd_ch_internal.h>
#include <sxm_audio.h>

/* Seek service message types */
typedef enum {
    SEEK_REMOVE_MON_MATHCES,
    SEEK_CLEAN_MATCHES,
#if (SXM_USE_WBMD_AUDIO)
    SEEK_ADD_MATCH,
#endif
} SEEK_MSG_TYPE;

/* Seek service structure */
typedef struct
{
    /* corresponding bit changes everytime a match is found on particular channel */
    uint ticker[12];

    /* list of reported seek matches */
    SXMList matches;

#if (SXM_USE_WBMD_AUDIO)
    /* list of seek defines */
    SXMList defines;
#endif

    /* notification callback registered by application */
    void(*appCallback)(int, int);

    /* controls if application callbacks are turned on */
    BOOL appCallbackEnabled;

    /* mutex controlling the access to service structure */
    SXMMutex_t dataMutex;

    /* mutex controlling the seek define/undefine process */
    SXMMutex_t seekMutex;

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
    SXI_TMI_TRAFFIC_CITY_ID,            /* SEEK_MON_TMI_MARKET_BCAST_ID */
};

/* SEEK_MONITORING_TMI -> SXi TMI value size conversion table */
static const size_t seekTmi2sxiValLen[SEEK_MON_TMIS_COUNT] =
{
    SXI_SEEK_MON_VALUE_UINT32,          /* SEEK_MON_TMI_SONG_ID */
    SXI_SEEK_MON_VALUE_UINT32,          /* SEEK_MON_TMI_ARTIST_ID */
    SXI_SEEK_MON_VALUE_UINT8,           /* SEEK_MON_TMI_LEAGUE_BCAST_ID */
    SXI_SEEK_MON_VALUE_UINT32,          /* SEEK_MON_TMI_TEAM_BCAST_ID */
    SXI_SEEK_MON_VALUE_UINT8,           /* SEEK_MON_TMI_MARKET_BCAST_ID */
};

typedef struct
{
    uint mask;
    ushort tmi;
} MaskAndTmi;


#if (SXM_USE_WBMD_AUDIO)
typedef struct
{
    uint mask;
    byte bit;
} MaskAndValidBit;

/* repTmiMask bits -> Pad Data valid bits conversion table */
static const MaskAndValidBit seekRepValidBits[] =
{
    { SEEK_REP_TMI_SONG_ID,             SONG_ID_VALID_BIT },
    { SEEK_REP_TMI_ARTIST_ID,           ARTIST_ID_VALID_BIT },
    { SEEK_REP_TMI_ALBUM_NAME,          ALBUM_NAME_VALID_BIT },
    { SEEK_REP_TMI_CONTENT_INFO,        CONTENT_INFO_VALID_BIT },
    { SEEK_REP_TMI_SHOW_ID,             SHOW_ID_VALID_BIT },
    { SEEK_REP_TMI_LEAGUE_BCAST_ID,     SPORTS_LEAGUE_VALID_BIT },
    { SEEK_REP_TMI_TEAM_BCAST_IDS,      SPORTS_TEAM_VALID_BIT },
    { SEEK_REP_TMI_SPORTS_BCAST_BIAS,   SPORTS_TEAM_BIAS_VALID_BIT },
    { SEEK_REP_TMI_MARKET_BCAST_ID,     TRAFFIC_WEATHER_VALID_BIT }
};
#else /* SXM_USE_WBMD_AUDIO */

/* repTmiMask bits -> SXi TMI tag conversion table */
static const MaskAndTmi seekRepTmis[] =
{
    { SEEK_REP_TMI_SONG_ID,             SXI_TMI_SONG_ID },
    { SEEK_REP_TMI_ARTIST_ID,           SXI_TMI_ARTIST_ID },
    { SEEK_REP_TMI_ALBUM_NAME,          SXI_TMI_ALBUM_NAME },
    { SEEK_REP_TMI_CONTENT_INFO,        SXI_TMI_CONTENT_INFO },
    { SEEK_REP_TMI_SHOW_ID,             SXI_TMI_SHOW_ID },
    { SEEK_REP_TMI_LEAGUE_BCAST_ID,     SXI_TMI_SPORT_LEAGUE_BROADCAST_ID },
    { SEEK_REP_TMI_TEAM_BCAST_IDS,      SXI_TMI_SPORT_TEAM_BROADCAST_ID },
    { SEEK_REP_TMI_SPORTS_BCAST_BIAS,   SXI_TMI_SPORTS_BROADCAST_BIAS },
    { SEEK_REP_TMI_MARKET_BCAST_ID,     SXI_TMI_TRAFFIC_CITY_ID }
};

#endif

typedef void (*seek_msg_handler_func)(void *);

/* Helper macros for sending messages to the service
   1. SEEK_SEND(id, var) to send a service specific message with data from 'var'
   2. SEEK_SEND(id) to send a service specific message with no data
*/
#define SEEK_SEND(...) sxm_seek_send_message( \
    HLA_MSG_ARG_TYPE(__VA_ARGS__), \
    HLA_MSG_ARG_DATA_PTR(__VA_ARGS__), \
    HLA_MSG_ARG_DATA_SIZE(__VA_ARGS__))

static BOOL sxm_seek_send_message(SEEK_MSG_TYPE msgType, const void *msgData, uint msgSize);


#define ARG_TYPE(...) EXPAND(GET_ARG_1(__VA_ARGS__))
#define ARG_DETAIL(...) EXPAND(GET_ARG_2(__VA_ARGS__,SEEK_DETAIL_NONE))
#define ARG_MATCH(...) EXPAND(GET_ARG_3(__VA_ARGS__,0,0))

#define NOTIFY_APP(t,d,m) sxm_seek_req_app_callback(SET_SEEK_CALLBACK_STATUS_VALUE(t,d,m))
#define NOTIFY(...) EXPAND(NOTIFY_APP(ARG_TYPE(__VA_ARGS__),ARG_DETAIL(__VA_ARGS__),ARG_MATCH(__VA_ARGS__)))

#define SEEK_INVALID_MONIOR_ID    (SEEK_MAX_MONITOR_ID + 1)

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
 ********************************************************************************/
static void sxm_seek_req_app_callback(uint param)
{
    if (service.appCallbackEnabled)
    {
        sxm_callback_req(service.appCallback, SXM_AUDIO_CALLBACK_SEEK, param);
    }
}

typedef struct
{
    uint id;
    SEEK_MATCH_STRUCT * out;
    int rc;
} SEEK_EXTRACT_ONE_MATCH_ARG_TYPE;

static int sxm_seek_extract_match_iterator(SXMList *list, SXMListEntry *entry, ptr arg)
{
    SEEK_EXTRACT_ONE_MATCH_ARG_TYPE * a = (SEEK_EXTRACT_ONE_MATCH_ARG_TYPE *)arg;
    SEEK_MATCH_STRUCT * d = (SEEK_MATCH_STRUCT *)entry->data;

    UNUSED_VAR(list);

    if (d->id == a->id)
    {
        memcpy(a->out, d, sizeof(*(a->out)));
        a->rc = SXM_E_OK;
        return FALSE;
    }

    return TRUE;
}

typedef struct
{
    size_t size;
    SEEK_MATCH_STRUCT * out;
    size_t * count;
    int rc;
} SEEK_EXTRACT_ALL_MATCH_ARG_TYPE;

static int sxm_seek_extract_all_iterator(SXMList *list, SXMListEntry *entry, ptr arg)
{
    SEEK_EXTRACT_ALL_MATCH_ARG_TYPE * a = (SEEK_EXTRACT_ALL_MATCH_ARG_TYPE *)arg;
    SEEK_MATCH_STRUCT * d = (SEEK_MATCH_STRUCT *)entry->data;

    UNUSED_VAR(list);

    if (*a->count < a->size)
    {
        memcpy(&(a->out[(*a->count)++]), d, sizeof(*a->out));
        a->rc = SXM_E_OK;
        return TRUE;
    }

    return FALSE;
}

typedef struct
{
    uint mon;
    int rc;
} SEEK_REMOVE_MON_MATCHES_ARG_TYPE;

static int sxm_seek_remove_mon_matches_iterator(SXMList *list, SXMListEntry *entry, ptr arg)
{
    SEEK_REMOVE_MON_MATCHES_ARG_TYPE * a = (SEEK_REMOVE_MON_MATCHES_ARG_TYPE *)arg;
    SEEK_MATCH_STRUCT * d = (SEEK_MATCH_STRUCT *)entry->data;

    if (a->mon == d->seek.id)
    {
        sxm_list_remove(list, entry);
        a->rc = SXM_E_OK;
    }
    return TRUE;
}

typedef struct
{
    const SXMSeek * seek;
    SEEK_MATCH_STRUCT * match;
} SEEK_DUP_SEARCH_ARG_TYPE;

static int sxm_seek_dup_search_iterator(SXMList *list, SXMListEntry *entry, ptr arg)
{
    SEEK_DUP_SEARCH_ARG_TYPE * a = (SEEK_DUP_SEARCH_ARG_TYPE *)arg;
    SEEK_MATCH_STRUCT * d = (SEEK_MATCH_STRUCT *)entry->data;

    UNUSED_VAR(list);

    if (a->seek->sid == d->seek.sid &&
        a->seek->tmi == d->seek.tmi &&
        a->seek->matched == d->seek.matched)
    {
        a->match = d;
        return FALSE;
    }

    return TRUE;
}

typedef struct
{
    const SXMSeek * seek;
    BOOL gc;
} SEEK_REMOVE_EXPIRED_ARG_TYPE;

static int sxm_seek_remove_expired_iterator(SXMList *list, SXMListEntry *entry, ptr arg)
{
    SEEK_REMOVE_EXPIRED_ARG_TYPE * a = (SEEK_REMOVE_EXPIRED_ARG_TYPE *)arg;
    SEEK_MATCH_STRUCT * d = (SEEK_MATCH_STRUCT *)entry->data;

    if (!a->gc)
    {
        /* normal mode
           looking for the expired match */
        if (a->seek->sid == d->seek.sid &&
            a->seek->tmi == d->seek.tmi &&
            a->seek->matched == d->seek.matched)
        {
            uint id = d->id;
            sxm_list_remove(list, entry);

            NOTIFY(SEEK_MATCH_EXPIRED, SEEK_DETAIL_NONE, id);

            a->gc = TRUE;  /* garbage collection mode on */
        }
    }
    else
    {
        /* garbage collection mode
           remove everything related to the same channel (matches older than the just expired one) */
        if (a->seek->sid == d->seek.sid)
        {
            uint id = d->id;
            sxm_list_remove(list, entry);
#if (SXM_USE_WBMD_AUDIO)
            NOTIFY(SEEK_MATCH_EXPIRED, SEEK_DETAIL_NONE, id);
#else
            NOTIFY(SEEK_MATCH_EXPIRED, SEEK_DETAIL_GC, id);
#endif
        }
    }

    return TRUE;
}

#if (SXM_USE_WBMD_AUDIO)
static int sxm_seek_define_seek_search_iterator(SXMList *list, SXMListEntry *entry, ptr arg)
{
    SXMSeek *seek = (SXMSeek *)arg;
    SEEK_DEFINE_STRUCT *define = (SEEK_DEFINE_STRUCT *)entry->data;
    size_t i;
    BOOL found = FALSE;

    UNUSED_VAR(list);

    seek->is_end = FALSE;

    switch (define->monTmi)
    {
        case SEEK_MON_TMI_SONG_ID:
        {
            for (i = 0; i < define->monValuesCount; i++)
            {
                if (ISBITSET(seek->m.valid, SONG_ID_VALID_BIT) &&
                    (seek->m.songid == ((UINT32 *)define->monValues)[i]))
                {
                    seek->matched = seek->m.songid;
                    found = TRUE;
                    break;
                }
            }
        }
        break;
        case SEEK_MON_TMI_ARTIST_ID:
        {
            for (i = 0; i < define->monValuesCount; i++)
            {
                if (ISBITSET(seek->m.valid, ARTIST_ID_VALID_BIT) &&
                    (seek->m.artistid == ((UINT32 *)define->monValues)[i]))
                {
                    seek->matched = seek->m.artistid;
                    found = TRUE;
                    break;
                }
            }
        }
        break;
        case SEEK_MON_TMI_LEAGUE_BCAST_ID:
        {
            for (i = 0; i < define->monValuesCount; i++)
            {
                if (ISBITSET(seek->m.valid, SPORTS_LEAGUE_VALID_BIT) &&
                    (seek->m.leaguebroadcastid == ((UINT8 *)define->monValues)[i]))
                {
                    seek->matched = seek->m.leaguebroadcastid;
                    found = TRUE;
                    break;
                }
            }
        }
        break;
        case SEEK_MON_TMI_TEAM_BCAST_ID:
        {
            for (i = 0; i < define->monValuesCount; i++)
            {
                if (ISBITSET(seek->m.valid, SPORTS_TEAM_VALID_BIT))
                {
                    if (seek->m.teambroadcastid[0] == ((UINT32 *)define->monValues)[i])
                    {
                        seek->matched = seek->m.teambroadcastid[0];
                        found = TRUE;
                        break;
                    } else if (seek->m.teambroadcastid[1] == ((UINT32 *)define->monValues)[i])
                    {
                        seek->matched = seek->m.teambroadcastid[1];
                        found = TRUE;
                        break;
                    }
                }
            }
        }
        break;
        case SEEK_MON_TMI_MARKET_BCAST_ID:
        {
            for (i = 0; i < define->monValuesCount; i++)
            {
                if (ISBITSET(seek->m.valid, TRAFFIC_WEATHER_VALID_BIT) &&
                    (seek->m.traffic == ((UINT8 *)define->monValues)[i]))
                {
                    seek->matched = seek->m.traffic;
                    found = TRUE;
                    break;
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
        memcpy(&saved_seek, seek, sizeof(SXMSeek));

        /* Set rest data */
        seek->id = saved_seek.id = define->monId;
        saved_seek.id = define->monId;
        saved_seek.tmi = (ushort)seekTmi2sxiTmi[define->monTmi];

        /* channel number is needed in informational purposes only, ignore return code */
        HLA_AUDIO_IMPL(sid_to_chno, seek->sid, &saved_seek.channel);
        if (SXM_E_OK == HLA_AUDIO_IMPL(extract_channel_attributes, saved_seek.sid, &saved_seek.chattr))
        {
            for (i = 0; i < ARRAY_SIZE(seekRepValidBits); i++)
            {
                if (0 == (define->repTmiMask & seekRepValidBits[i].mask))
                {
                    BITCLR(saved_seek.m.valid, seekRepValidBits[i].bit);
                }
            }

            /* Add match asynchronously to avoid data lost, since
             * sxm_seek_undefine_monitor() could done asynchronous remove. */
            SEEK_SEND(SEEK_ADD_MATCH, saved_seek);
        }
    }
    return TRUE;
}

static int sxm_seek_remove_expired_iterator_wbmd(SXMList *list, SXMListEntry *entry, ptr arg)
{
    SXMSeek * seek = (SXMSeek *)arg;
    SEEK_MATCH_STRUCT * d = (SEEK_MATCH_STRUCT *)entry->data;

    if (seek->sid == d->seek.sid &&
        seek->tmi == d->seek.tmi)
    {
        uint id = d->id;
        sxm_list_remove(list, entry);

        NOTIFY(SEEK_MATCH_EXPIRED, SEEK_DETAIL_NONE, id);
        return FALSE;
    }

    return TRUE;
}

static int sxm_seek_remove_define_iterator(SXMList *list, SXMListEntry *entry, ptr arg)
{
    SEEK_DEFINE_STRUCT *define = (SEEK_DEFINE_STRUCT *)entry->data;

    if (define->monId == *(byte *)arg)
    {
        if (define->monValues != NULL)
        {
            sxe_free(define->monValues);
        }
        sxm_list_remove(list, entry);
        return FALSE;
    }

    return TRUE;
}

static int sxm_seek_remove_all_defines_iterator(SXMList *list, SXMListEntry *entry, ptr arg)
{
    SEEK_DEFINE_STRUCT *define = (SEEK_DEFINE_STRUCT *)entry->data;

    UNUSED_VAR(arg);

    if (define->monValues != NULL)
    {
        sxe_free(define->monValues);
    }
    sxm_list_remove(list, entry);

    return TRUE;
}

static void sxm_seek_fill_from_cut(SXMSeek *seek, SXM_WBMD_CUT *cut)
{
    if (ISBITSET(cut->valid, SXM_WBMD_CUT_PID_VALID))
    {
        seek->pid = cut->dpid.pid;

        if (cut->dpid.type == SXM_PID_MUSIC)
        {
            seek->m.songid = cut->dpid.data.music.songid;
            BITSET(seek->m.valid, SONG_ID_VALID_BIT);
        }
        else if (cut->dpid.type == SXM_PID_TRAFFIC)
        {
            seek->m.traffic = cut->dpid.data.traffic.id;
            BITSET(seek->m.valid, TRAFFIC_WEATHER_VALID_BIT);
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
}
#endif

/*******************************************************************************
 *
 * Function    :  sxm_seek_remove_mon_matches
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
static void sxm_seek_remove_mon_matches(byte mon)
{
    SEEK_REMOVE_MON_MATCHES_ARG_TYPE msg;

    msg.mon = mon;
    msg.rc = SXM_E_NOENT;

    DATA_LOCK();
    sxm_list_iterate(&service.matches, sxm_seek_remove_mon_matches_iterator, &msg);
    DATA_UNLOCK();

    if (msg.rc == SXM_E_OK)
    {
        NOTIFY(SEEK_MATCHES_GROUP_REMOVED, SEEK_DETAIL_GROUP_MONITOR_ID, mon);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_seek_clean_matches_async
 *
 * Description :  Asychronously cleans the seek matches list.
 *
 * Parameters  :
 *
 * Returns     : None
 *
 * Note        :
 ********************************************************************************/
static void sxm_seek_clean_matches_async(void)
{
    SEEK_SEND(SEEK_CLEAN_MATCHES);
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
        sxm_list_remove_all(&service.matches);
        NOTIFY(SEEK_MATCHES_GROUP_REMOVED, SEEK_DETAIL_GROUP_ALL);
    }
    DATA_UNLOCK();
}

/*******************************************************************************
 *
 * Function    :  sxm_seek_remove_mon_matches_async
 *
 * Description :  Asychronously removes all matches corresponding to the specified seek monitor.
 *
 * Parameters  :
 *          1  :  monId = seek monitor id
 *
 * Returns     : None
 *
 * Note        :
 ********************************************************************************/
static void sxm_seek_remove_mon_matches_async(byte monId)
{
    SEEK_SEND(SEEK_REMOVE_MON_MATHCES, monId);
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
static int sxm_seek_undefine_monitor(byte monId)
{
    int rc;

    SEEK_LOCK();        /* avoid interferrence between define/undefine from different threads */
#if (SXM_USE_WBMD_AUDIO)
    if (SXM_E_OK == (rc = sxm_list_iterate(&service.defines, sxm_seek_remove_define_iterator, &monId)))
#else
    if (SXM_E_OK == (rc = sxm_sxi_seekmon(monId, SXI_MONITOR_DISABLED, 0, 0, 0, NULL, 0, NULL, 0)))
#endif
    {
        /* Seek monitor disabled, all active matches for this monitor kept in the list will
           no longer be monitored and need to be removed.
           However, there can be unprocessed recent sxi seek indications in HLA message queue.
           In order to avoid races, do the removal asynchronously */
        sxm_seek_remove_mon_matches_async(monId);
    }
    SEEK_UNLOCK();

    return rc;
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
        service.appCallbackEnabled = enable;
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
 * \param[in]  repTmiMask       the set of TMIs to be included in the match report (bitmask of SEEK_REP_TMI_... values)
 *
 * \return SXM_E_OK when the operation completes successfully, error code otherwise.
 ********************************************************************************/
int sxm_seek_define(uint monId, SEEK_MONITORING_TMI monTmi, size_t monValuesCount, const uint *monValuesList, uint repTmiMask)
{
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
                /* seek monitor should be disabled, otherwise the enabling command will be ignored */
                if (SXM_E_OK == (rc = sxm_seek_undefine_monitor((byte)monId)))
                {
#if (!SXM_USE_WBMD_AUDIO)
                    int sxiMonTmi = seekTmi2sxiTmi[monTmi];
                    BOOL repacked = FALSE;
#endif
                    size_t monValueLen = seekTmi2sxiValLen[monTmi];
                    ptr monValues = NULL;

                    /* repack monitoring values */
                    switch (monValueLen)
                    {
                        case SXI_SEEK_MON_VALUE_UINT8:
                            {
                                UINT8 * values = (UINT8*)sxe_malloc(monValueLen * monValuesCount);
                                if (NULL != values)
                                {
                                    size_t i;
                                    for (i = 0; i < monValuesCount; i++)
                                    {
                                        values[i] = (UINT8)monValuesList[i];
                                    }
                                    monValues = (ptr)values;
#if (!SXM_USE_WBMD_AUDIO)
                                    repacked = TRUE;
#endif
                                }
                                else
                                {
                                    rc = SXM_E_NOMEM;
                                }
                            }
                            break;
                        case SXI_SEEK_MON_VALUE_UINT16:
                            {
                                UINT16 * values = (UINT16*)sxe_malloc(monValueLen * monValuesCount);
                                if (NULL != values)
                                {
                                    size_t i;
                                    for (i = 0; i < monValuesCount; i++)
                                    {
                                        values[i] = (UINT16)monValuesList[i];
                                    }
                                    monValues = (ptr)values;
#if (!SXM_USE_WBMD_AUDIO)
                                repacked = TRUE;
#endif
                                }
                                else
                                {
                                    rc = SXM_E_NOMEM;
                                }
                            }
                            break;
                        case SXI_SEEK_MON_VALUE_UINT32:
                            {
                                UINT32 * values = (UINT32*)sxe_malloc(monValueLen * monValuesCount);
                                if (NULL != values)
                                {
                                    size_t i;
                                    for (i = 0; i < monValuesCount; i++)
                                    {
                                        values[i] = (UINT32)monValuesList[i];
                                    }
                                    monValues = (ptr)values;
#if (!SXM_USE_WBMD_AUDIO)
                                    repacked = TRUE;
#endif
                                }
                                else
                                {
                                    rc = SXM_E_NOMEM;
                                }
                            }
                            break;
                        default:
                            rc = SXM_E_ERROR;
                            break;
                    }

                    if (SXM_E_OK == rc)
                    {
#if (!SXM_USE_WBMD_AUDIO)
                        /* prepare the list of reported TMIs */
                        ushort repTmis[sizeof(repTmiMask) * 8];
                        int repTmisCnt = 0;
                        size_t i;

                        for (i = 0; i < ARRAY_SIZE(seekRepTmis); i++)
                        {
                            if (0 != (repTmiMask & seekRepTmis[i].mask))
                            {
                                repTmis[repTmisCnt++] = seekRepTmis[i].tmi;
                            }
                        }
#endif
                        SEEK_LOCK();    /* avoid interference between define/undefine from different threads */

#if (SXM_USE_WBMD_AUDIO)
                        {
                            SEEK_DEFINE_STRUCT *define = sxm_list_allocate(sizeof(SEEK_DEFINE_STRUCT));
                            SXMListEntry *newEntry = NULL;

                            if (define == NULL) {
                                if (monValues != NULL) {
                                    sxe_free(monValues);
                                    monValues = NULL;
                                }
                                rc = SXM_E_NOMEM;
                            }
                            else {
                                define->monId = (byte)monId;
                                define->monTmi = monTmi;
                                define->monValuesCount = monValuesCount;
                                define->monValues = monValues;
                                define->repTmiMask = repTmiMask;

                                rc = sxm_list_add(&service.defines, define, TRUE, &newEntry);
                            }

                            if ((rc == SXM_E_OK) && (newEntry != NULL))
                            {
                                SXM_WBMD_SIDLIST sids[SXI_SP_MAX_SID];
                                UINT16 sidsCount;

                                rc = wbmd_ch_get_all_sid(&sidsCount, &sids[0], SXI_SP_MAX_SID);

                                if (rc == SXM_E_OK)
                                {
                                    size_t i;

                                    /* Check if expected content is currently being playing */
                                    for (i = 0; i < sidsCount; i++)
                                    {
                                        SXMSeek seek;
                                        SXM_WBMD_CUT cut;

                                        SXM_WBMD_MREF_NOTIFICATION mrefNotif;
                                        memset(&cut, 0, sizeof(SXM_WBMD_CUT));
                                        memset(&seek, 0, sizeof(SXMSeek));

                                        seek.id = SEEK_INVALID_MONIOR_ID;
                                        seek.sid = sids[i].sid;

                                        /* channel number is needed in informational purposes only, ignore return code */
                                        HLA_AUDIO_IMPL(sid_to_chno, seek.sid, &seek.channel);

                                        if (sxm_wbmd_cut_not_extract_by_sid(sids[i].sid, SXM_TRIGGER_CACHE, &mrefNotif) == SXM_E_OK)
                                        {
                                            if (sxm_wbmd_cut_extract(mrefNotif.mRef, &cut) == SXM_E_OK)
                                            {
                                                sxm_seek_fill_from_cut(&seek, &cut);

                                                if (ISBITSET(cut.valid, SXM_WBMD_CUT_MREF_VALID))
                                                {
                                                    /* Check for matching by calling iterator for new entry */
                                                    (void)sxm_seek_define_seek_search_iterator(&service.defines, newEntry, &seek);
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
#else
                        /* enable seek monitor */
                        rc = sxm_sxi_seekmon((byte)monId, SXI_MONITOR_ENABLED, sxiMonTmi, (int)monValuesCount, (int)monValueLen, monValues,
                            repTmisCnt, repTmis, SXI_SEEK_END_ENABLED | SXI_SEEK_IMMEDIATE_ENABLED);
#endif
                        SEEK_UNLOCK();
                    }

#if !(SXM_USE_WBMD_AUDIO)
                    if ((repacked != FALSE) && (monValues != NULL))
                    {
                        sxe_free(monValues);
                    }
#endif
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
int sxm_seek_undefine(uint monId)
{
    int rc = SXM_E_OK;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK())
    {
        if (monId <= SEEK_MAX_MONITOR_ID)
        {
            rc = sxm_seek_undefine_monitor((byte)monId);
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
#if (SXM_USE_WBMD_AUDIO)
        (void)sxm_list_iterate(&service.defines, sxm_seek_remove_all_defines_iterator, NULL);
        sxm_seek_clean_matches_async();
#else
        if (SXM_E_OK == (rc = sxm_sxi_seekmon(0, SXI_MONITOR_ALL_DISABLED, 0, 0, 0, NULL, 0, NULL, 0)))
        {
            /* Seek monitors disabled, all active matches kept in the list will
               no longer be monitored and need to be removed.
               However, there can be unprocessed recent sxi seek indications in HLA message queue.
               In order to avoid races, do the removal asynchronously */
            sxm_seek_clean_matches_async();
        }
#endif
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
        if (NULL != pMatch)
        {
            SEEK_EXTRACT_ONE_MATCH_ARG_TYPE arg;

            arg.id = id;
            arg.out = pMatch;
            arg.rc = SXM_E_NOENT;

            DATA_LOCK();
            if (SXM_E_OK == (rc = sxm_list_iterate(&service.matches, sxm_seek_extract_match_iterator, &arg)))
            {
                rc = arg.rc;
            }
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
        if (NULL != pMatches && NULL != actCount)
        {
            SEEK_EXTRACT_ALL_MATCH_ARG_TYPE arg;

            *actCount = 0;

            arg.size = maxCount;
            arg.out = pMatches;
            arg.count = actCount;
            arg.rc = SXM_E_NOENT;

            DATA_LOCK();
            if (SXM_E_OK == (rc = sxm_list_iterate(&service.matches, sxm_seek_extract_all_iterator, &arg)))
            {
                rc = arg.rc;
            }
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
                if (SXM_E_OK == sxm_list_create(&service.matches, SXM_LIST_PREALLOCATED))
#if (SXM_USE_WBMD_AUDIO)
                    if (SXM_E_OK == sxm_list_create(&service.defines, SXM_LIST_PREALLOCATED))
#endif
                    {
                        service.appCallback = callback;
                        service.appCallbackEnabled = TRUE;
                        rc = SXM_E_OK;
                        break;
                    }
                sxm_mutex_destroy(&service.seekMutex);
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
    sxm_list_destroy(&service.matches);
#if (SXM_USE_WBMD_AUDIO)
    sxm_list_destroy(&service.defines);
#endif
    NOTIFY(SEEK_SERVICE_STOPPED);
    service.appCallbackEnabled = FALSE;
}

/*******************************************************************************
 *
 * Function    :  sxm_seek_process_seek_ind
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
void sxm_seek_process_seek_ind(const SXMSeek * seek)
{
    DATA_LOCK();
    if (seek->is_end)
    {
        SEEK_REMOVE_EXPIRED_ARG_TYPE arg;
        arg.seek = seek;
        arg.gc = FALSE;

        sxm_list_iterate(&service.matches, sxm_seek_remove_expired_iterator, &arg);
    }
    else
    {
        /*
        According to SXi_MoBe04_Extended_Metadata_v1.0_2010-03-29:
        3.3.4.2 Seek Monitor Processing & Reporting
        (INFORMATIVE) Per the policies above, a SeekInd will be generated multiple times if the MonTMI value
        remains constant (and matching a seek value) but other TMI fields listed in RptTMI[] change.
        This is useful for use cases such as providing ongoing score change alerts.

        It means that already reported seek matches can be updated.
        */

        SEEK_DUP_SEARCH_ARG_TYPE arg;
        arg.seek = seek;
        arg.match = NULL;

        sxm_list_iterate(&service.matches, sxm_seek_dup_search_iterator, &arg);
        if (arg.match != NULL)
        {
            /* repeated notification -- update the existing match */
            memcpy(&arg.match->seek, seek, sizeof(arg.match->seek));

            NOTIFY(SEEK_MATCH_UPDATED, SEEK_DETAIL_NONE, arg.match->id);
        }
        else
        {
            /* new match found */
            SEEK_MATCH_STRUCT * match = sxm_list_allocate(sizeof(SEEK_MATCH_STRUCT));
#if (SXM_USE_WBMD_AUDIO)
            /* Since there is no SEEK_END indication, check if there are matches to remove */
            sxm_list_iterate(&service.matches, sxm_seek_remove_expired_iterator_wbmd, (ptr)seek);
#endif
            if (match)
            {
                uint ticker_index = seek->sid / (sizeof(service.ticker[0]) * 8);
                uint ticker_mask = 1u << (seek->sid % (sizeof(service.ticker[0]) * 8));

                memcpy(&match->seek, seek, sizeof(match->seek));

                /*
                Match ID is encoded into 16 bits.
                There are 383 SIDs (9 bits), 8 Seek Monitors (3 bits)
                and maximum of 2 active matches for every channel - from MetadataInd and from LAMetadataInd (ticker: 1 bit).
                Total: 13 bits used.
                */
                match->id = ((uint)seek->sid << 4) | ((uint)seek->id << 1) | ((service.ticker[ticker_index] & ticker_mask) != 0 ? 1u : 0u);
                service.ticker[ticker_index] ^= ticker_mask;    /* tick */

                /*
                Match ID duplicates should never appear in the list.
                Will not search for duplicates before adding new match.
                In case a duplicate somehow appears, the new match is inserted at the head of the list
                (before any other) and, thus, Match ID based extractions always process the newest data.
                Garbage collection of possible lost old matches is done in processing "seek end" event.
                */
                sxm_list_add(&service.matches, match, TRUE, NULL);

                NOTIFY(SEEK_MATCH_FOUND, SEEK_DETAIL_NONE, match->id);
            }
        }
    }
    DATA_UNLOCK();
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
        case SEEK_REMOVE_MON_MATHCES:
            if (NULL != msgData && sizeof(byte) == msgSize) {
                sxm_seek_remove_mon_matches(*(byte *)msgData);
            }
            break;
        case SEEK_CLEAN_MATCHES:
            sxm_seek_clean_matches();
            break;
#if (SXM_USE_WBMD_AUDIO)
        case SEEK_ADD_MATCH: {
            if (NULL != msgData && sizeof(SXMSeek) == msgSize) {
                /* Emulate seek indication to save */
                sxm_seek_process_seek_ind((SXMSeek *)msgData);
            }
        }
        break;
#endif
        default:
            break;
    }
}

#if (SXM_USE_WBMD_AUDIO)
/*******************************************************************************//**
 *
 * \brief Seek service wbmd update processing done here.
 *
 * \param[in]  cutType    Received Cut type.
 * \param[in]  mRef       Received Cut metadata reference.
 *
 * \return None.
 ********************************************************************************/
void sxm_seek_process_wbmd_cut_notification(UINT32 cutType, UINT32 mRef)
{
    MREF_TYPE_SPECIFIER type = SXM_GET_MREF_TYPE(mRef);
    SXMSeek seek;
    SXM_WBMD_CUT cut;

    memset(&seek, 0, sizeof(SXMSeek));
    memset(&cut, 0, sizeof(SXM_WBMD_CUT));
    seek.id = SEEK_INVALID_MONIOR_ID;
    seek.sid = SXM_GET_MREF_WSID(mRef);

    if (type == SXM_CUT_MREF_TYPE)
    {
        if (SXM_E_OK == sxm_wbmd_cut_extract(mRef, &cut))
        {
            sxm_seek_fill_from_cut(&seek, &cut);

            if (ISBITSET(cut.valid, SXM_WBMD_CUT_MREF_VALID))
            {
                SEEK_LOCK();
                sxm_list_iterate(&service.defines, sxm_seek_define_seek_search_iterator, &seek);
                SEEK_UNLOCK();

                if ((cutType == SXM_WBMD_TYPE_CUT_TRIGGER_SENT) && (seek.id == SEEK_INVALID_MONIOR_ID))
                {
                    /* No dup or new matches for this MREF. Remove all saved data for this SID */
                    SEEK_REMOVE_EXPIRED_ARG_TYPE arg;

                    arg.seek = &seek;
                    arg.gc = TRUE;

                    DATA_LOCK();
                    sxm_list_iterate(&service.matches, sxm_seek_remove_expired_iterator, &arg);
                    DATA_UNLOCK();
                }
            }
        }
    }
    return;
}
#endif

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

#endif /* !SXM_USE_GEN8 */

