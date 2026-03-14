/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
 * \file sxm_wbmd_ch.c
 * \author Victor Abreu, David Franklin, Eugene Lopatukhin
 * \date 11/13/2015
 *
 * Implementation of Channel Table for the WideBandMetadata Service.
 ********************************************************************************/
#include <sxm_build.h>

#if SXM_USE_WBMD
#define  DEBUG_TAG "wbmd_ch"
#include "sxm_wbmd_cat_internal.h"
#include "sxm_wbmd_ch_internal.h"
#include <util/sxm_audio_util_internal.h>

/* If there is no any update already collected, try to get data
 *  from NEXT table. Perhaps, some data was already collected.
 */
static WbmdChTableEntries *pChTabCurrExtract = NULL;
#define GET_TABLE_TO_EXTACT(t) t = service ? (((chTabCurrVer(service) == SXM_WBMD_INVALID_CURR_VER) && (chTabCurrState(service) != SXM_WBMD_TABLE_STATE_AVAIL)) ? service->pWbmdChTabNext : service->pWbmdChTabCurr) : NULL;

/* If there is no any update already collected, try to get data
*  from NEXT table. Perhaps, some data was already collected.
*/
#if SXM_USE_WBMD_EXT_IP
static WbmdExtChTableEntries *pExtChTabCurrExtract = NULL;

#if SXM_USE_NVM_EXT_CH_TABLE
#define GET_EXT_TABLE_TO_EXTACT(t) t = service ? (((extChTabCurrVer(service) == SXM_WBMD_INVALID_CURR_VER) && (extChTabCurrState(service) != SXM_WBMD_TABLE_STATE_AVAIL)) ? service->pWbmdExtChTabNext : service->pWbmdExtChTabCurr) : NULL;
#else
#define GET_EXT_TABLE_TO_EXTACT(t) t = (service ? (service->pWbmdExtChTab) : NULL)
#endif
#endif

/*
 * A pointer to the service structure.
 */
static WbmdChServiceType *service;
/*
 * A mutex used to ensure serial execution of the Service commands.
 */
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;
/*
 * A shared mutex for Category and Channels tables extractions.
 */
SXMMutex_t ccmutex = SXM_PAL_RECURSIVE_MUTEX_INITIALIZER;

/** Forward declarations */
static INT32 wbmd_ch_save_data(SXMIOStat *pStat, void *pArg);

/*****************************************************************************//**
 *
 * \brief helper function to insert channel zero
 *
 * This function handles extraction all channels in a given category and channel map.
 *
 * \param[out] ret  channel entry in which to insert channel zero
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 *
 ********************************************************************************/

static INT32 wbmd_ch_insert_chn_zero(SXM_WBMD_CHANNEL_ENTRY *ret) {
    SXMResultCode rc;

    if (ret == NULL) {
        rc = SXM_E_FAULT;
    } else {
        /* insert channel zero information */
        memset(ret, 0, sizeof(SXM_WBMD_CHANNEL_ENTRY));
        strcpy(ret->chnName, "RADIO ID");
        ret->primaryCat = SXM_WBMD_CAT_ALL_NUM;
        ret->valid = ((1 << SXM_CH_WSID_VALID) | (1 << SXM_CH_NUMBER_VALID) | (1 << SXM_CH_NAME_VALID) | (1 << SXM_CH_PRIMARY_CAT_VALID));
        rc = SXM_E_OK;
    }

    return rc;
}

/*****************************************************************************//**
 *
 * \brief helper function to get filtered channel or/and channel attribute lists
 *        sorted by SID or CHANNEL NUMBER in increasing order.
 *
 * This function handles extraction all channels in a given category and channel map.
 *
 * \param[in]  pExtractData  WbmdChExtractStruct type struct, containing build info and
 *                           output data placeholders.
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_INVAL  category ID is invalid.
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_NOENT  no entries in the channel table
 *
 ********************************************************************************/
static SXMResultCode wbmd_ch_build_list(WbmdChExtractStruct *pExtractData) {
    SXMResultCode rc = SXM_E_OK;
    UINT8 byteToCheck, maskToCheck;
    UINT16 sid, i, j;
    SXM_WBMD_ID tempId;
    SXM_WBMD_ID *pTempId;
    SXM_WBMD_CHANNEL_ENTRY tempCh;

    if (service == NULL) {
        rc = SXM_E_STATE;
    } else if (((pExtractData->pChannelAttr == NULL) && (pExtractData->pChannel == NULL)) || (pExtractData->pChNumRet == NULL)) {
        rc = SXM_E_FAULT;
    } else if ((pExtractData->catId == 0) || ((pExtractData->catId != SXM_WBMD_CAT_ALL_NUM) && (pExtractData->catId > SXM_WBMD_CAT_MAX_NUM))) {
        rc = SXM_E_INVAL;
    } else {
        LOCK(service->service_mutex);
        if ((chTabCurrState(service) == SXM_WBMD_TABLE_STATE_NOT_AVAIL) && (chTabNextState(service) == SXM_WBMD_TABLE_STATE_NOT_AVAIL)) {
            rc = SXM_E_NOENT;
        }
        UNLOCK(service->service_mutex);
    }

    if (rc == SXM_E_OK) {

        /* Clean up target memory first */
        if (pExtractData->pChannel != NULL) {
            memset((void*)pExtractData->pChannel, 0, sizeof(SXM_WBMD_CHANNEL));
        }
        if (pExtractData->pChannelAttr != NULL) {
            memset((void*)pExtractData->pChannelAttr, 0, sizeof(SXM_WBMD_CHANNEL_ATTR));
        }

        if ((pExtractData->catId != SXM_WBMD_CAT_ALL_NUM) && (wbmd_cat_table_avail(pExtractData->catId) != SXM_E_OK)) {
            rc = SXM_E_NOENT;
        }

        *pExtractData->pChNumRet = 0;
        /* Is channel 0 requested ?  */
        if ((pExtractData->catId == SXM_WBMD_CAT_ALL_NUM) && ((pExtractData->pSidMap == NULL) || (pExtractData->pSidMap[NUM_ALIGNED_BLOCKS(SXI_SP_MAX_SID, 8) - 1] & 0x01))) {
            /* add channel zero */
            if (pExtractData->pChannel != NULL)
            {
                wbmd_ch_insert_chn_zero(&pExtractData->pChannel->chn[0]);
            }

            if (pExtractData->pChannelAttr != NULL)
            {
                pTempId = &pExtractData->pChannelAttr->id[0];

                pTempId->sid = 0;
                pTempId->chnNum = 0;
                pTempId->catId = SXM_WBMD_CAT_ALL_NUM;
                pTempId->wAttr = SXI_CHAN_ATTRIBUTE_FREE_TO_AIR;
            }
            *pExtractData->pChNumRet = (UINT16)(*pExtractData->pChNumRet + 1U);
        }

        LOCK(service->service_mutex);

        /* get the channel header or constant value */
        if (pExtractData->pChannel != NULL)
        {
            pExtractData->pChannel->header = *service->pWbmdChTabHeader;
        }

        if (pExtractData->pChannelAttr != NULL)
        {
            pExtractData->pChannelAttr->header = *service->pWbmdChTabHeader;
        }

        GET_TABLE_TO_EXTACT(pChTabCurrExtract);
        
        if(((chTabCurrState(service) != SXM_WBMD_TABLE_STATE_NOT_AVAIL) || (chTabNextState(service) != SXM_WBMD_TABLE_STATE_NOT_AVAIL)) &&
            (pChTabCurrExtract != NULL)) {

            /* search the channel table for valid sids in the given category */
            for (sid = 1; sid < SXI_SP_MAX_SID + 1; sid++) {

                /* Is there a sid entry ? */
                if ((ISBITSET(pChTabCurrExtract->chn[sid].valid, SXM_CH_WSID_VALID)) &&
                    (pChTabCurrExtract->chn[sid].sid != 0)) {

                    /*  Is  mature  content allowed ? */
                    if ((pExtractData->overRides & SXI_OVERRIDE_MATURE_ENABLED) ||
                        (!(ISBITSET(pChTabCurrExtract->chn[sid].valid, SXM_CH_XL_VALID))) ||
                        (!(pChTabCurrExtract->chn[sid].xL))) {

                        /* check if locked and skipped content allowed */
                        if (sxm_audio_util_is_locked_and_skipped_content_allowed(sid, pExtractData->overRides)) {

                            byteToCheck = (UINT8)((NUM_ALIGNED_BLOCKS(SXI_SP_MAX_SID, 8) - 1) - (sid >> 3));
                            maskToCheck = (UINT8)(0x01 << (sid & 0x07));

                            /* Is this a requested sid for extraction ? */
                            if ((pExtractData->pSidMap == NULL) || (pExtractData->pSidMap[byteToCheck] & maskToCheck)) {

                                /* Is the sid in the requested category ? */
                                if ((pExtractData->catId == SXM_WBMD_CAT_ALL_NUM) ||
                                    (pExtractData->catId == pChTabCurrExtract->chn[sid].primaryCat) ||
                                    (wbmd_cat_sid_in_cat(pExtractData->catId, sid, SXI_SP_MAX_SID) == SXM_E_OK)) {

                                    if (pExtractData->pChannel != NULL)
                                    {
                                        pExtractData->pChannel->chn[*pExtractData->pChNumRet] = pChTabCurrExtract->chn[sid];
                                    }

                                    if (pExtractData->pChannelAttr != NULL)
                                    {
                                        pTempId = &pExtractData->pChannelAttr->id[*pExtractData->pChNumRet];

                                        pTempId->sid = sid;
                                        pTempId->chnNum = pChTabCurrExtract->chn[sid].chnNum;
                                        pTempId->catId = pChTabCurrExtract->chn[sid].primaryCat;

                                        /* channel is available, lets default channel attributes */
                                        pTempId->wAttr = 0;

                                        /* check for mature attributes */
                                        if ((ISBITSET(pChTabCurrExtract->chn[sid].valid, SXM_CH_XL_VALID)) &&
                                            (pChTabCurrExtract->chn[sid].xL)) {
                                            pTempId->wAttr |= SXI_CHAN_ATTRIBUTE_MATURE;
                                        }

                                        /* check for subscribed attributes */
                                        if (!sxm_audio_util_is_sid_subscribed(sid)) {
                                            pTempId->wAttr |= SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED;
                                        }

                                        /* check for locked attributes */
                                        if (sxm_audio_util_is_sid_locked(sid)) {
                                            pTempId->wAttr |= SXI_CHAN_ATTRIBUTE_LOCKED;
                                        }

                                        /* check for skipped attributes */
                                        if (sxm_audio_util_is_sid_skipped(sid)) {
                                            pTempId->wAttr |= SXI_CHAN_ATTRIBUTE_SKIPPED;
                                        }

                                        /* check for FTA attribute */
                                        if (sxm_audio_util_is_sid_fta(sid)) {
                                            pTempId->wAttr |= SXI_CHAN_ATTRIBUTE_FREE_TO_AIR;
                                        }
                                    }
                                    *pExtractData->pChNumRet = (UINT16)(*pExtractData->pChNumRet + 1U);
                                }
                            }
                        }
                    }
                }
            }
        }
        /* If sort is required and there was at least two channels found ? */
        if ((pExtractData->sort == WBMD_CH_EXTRACT_CHAN_NUM_SORT) && (*pExtractData->pChNumRet > 1)) {
            /* lets sort the list by channel number in ascending order */
            for (i = 0; i < (*pExtractData->pChNumRet - 1); i++) {
                for (j = (ushort)(i + 1); j < *pExtractData->pChNumRet; j++) {

                    if (pExtractData->pChannel != NULL)
                    {
                        if (pExtractData->pChannel->chn[j].chnNum < pExtractData->pChannel->chn[i].chnNum) {
                            tempCh = pExtractData->pChannel->chn[i];
                            pExtractData->pChannel->chn[i] = pExtractData->pChannel->chn[j];
                            pExtractData->pChannel->chn[j] = tempCh;
                        }
                    }

                    if (pExtractData->pChannelAttr != NULL)
                    {
                        if (pExtractData->pChannelAttr->id[j].chnNum < pExtractData->pChannelAttr->id[i].chnNum) {
                            tempId = pExtractData->pChannelAttr->id[i];
                            pExtractData->pChannelAttr->id[i] = pExtractData->pChannelAttr->id[j];
                            pExtractData->pChannelAttr->id[j] = tempId;
                        }
                    }
                }
            }

            if (pExtractData->pChannel != NULL)
            {
                /* Is channel zero on the list ?*/
                if (ISBITSET(pExtractData->pChannel->chn[0].valid, SXM_CH_WSID_VALID) && (pExtractData->pChannel->chn[0].sid == 0)) {
                    /* no need to get remaining channel structure for channel 0 */
                    /* start with next channel on the list */
                    i = 1;
                } else {
                    i = 0;
                }
            }
        }

        UNLOCK(service->service_mutex);

        if (*pExtractData->pChNumRet == 0) {
            rc = SXM_E_NOENT;
        } else {
            rc = SXM_E_OK;
        }


    }
    return rc;
}

/*****************************************************************************//**
 *
 * \brief helper function to build sid map based on provided sids list.
 *
 * \param [in] sidListNum    The size of the input sid list (pSidList).
 *
 * \param[in]  pSidList      Array of SID numbers to include in the returned channel lineup.
 *
 * \param[out]  pSidMap      A bitfield array with one bit position assigned to each SID.
 *                           A '1' in a SID bit position will indicate the SID for that bit
 *                           position should be included in the returned channel attribute list
 *                           and a '0' will indicate the SID for that bit position should NOT
 *                           be included in the returned channel attribute list.
 *
 * \retval NONE
 ********************************************************************************/
static void wbmd_ch_build_sidmap(UINT16 sidListNum, UINT16 *pSidList, UINT8 *pSidMap)
{
    UINT8 byteToSet, maskToSet;
    UINT16 sid_index, sid;

    /* build the sid map for the list */
    if ((sidListNum == 0) || (pSidList == NULL)) {
        /* report back all channels */
        memset(pSidMap, 0xFF, NUM_ALIGNED_BLOCKS(SXI_SP_MAX_SID, 8));
    } else {
        memset(pSidMap, 0, NUM_ALIGNED_BLOCKS(SXI_SP_MAX_SID, 8));

        for (sid_index = 0; sid_index < sidListNum; sid_index++) {

            sid = pSidList[sid_index];

            if (sid <= SXI_SP_MAX_SID) {
                byteToSet = (UINT8)((NUM_ALIGNED_BLOCKS(SXI_SP_MAX_SID, 8) - 1) - (sid >> 3));
                maskToSet = (UINT8)(0x01 << (sid & 0x07));
                pSidMap[byteToSet] |= maskToSet;
            }
        }
    }
}
/*****************************************************************************//**
 *
 * \brief help function to filter out channels that are either unavailable or unsubscribed or mature
 *
 * This function handles filtering channels which are not tunable.
 *
 * \param[in]  pCat  the category structure with the sid list that belongs to this category
 * \param [in]  overRides  The overRides parameter is an input parameter and it is used to select mature/XL channels.
 * \param[in]  pSidMap  a channel bitmask of requested channels.
 *
 * \param[out]  pCat  the category structure with the filter sid list of all tunable channels for a given category
 *
 * \retval SXM_E_OK  Data found.
 * \retval SXM_E_NOMEM  could not allocate heap memory
 * \retval SXM_E_NOENT no entries in the channel table
 *
 ********************************************************************************/
static INT32 wbmd_ch_cat_filter_sidlist(SXM_WBMD_CAT *pCat, UINT8 overRides, UINT8 *pSidMap) {
    SXMResultCode rc;
    UINT8 byteToCheck, maskToCheck;
    UINT16 sid_index, sidNum_i, sid;
    UINT16 *pSidList;

    pSidList = (UINT16 *)sxe_malloc(sizeof(UINT16)*SXM_WBMD_CAT_SID_MAX_NUM);
    if (pSidList == NULL) {
        ERROR_API("Sid List allocation failed");
        rc = SXM_E_NOMEM;

    } else {

        /* initialize the number of valid sid */
        sidNum_i = 0;

        LOCK(service->service_mutex);
        GET_TABLE_TO_EXTACT(pChTabCurrExtract);

        if (((chTabCurrState(service) == SXM_WBMD_TABLE_STATE_NOT_AVAIL) && (chTabNextState(service) == SXM_WBMD_TABLE_STATE_NOT_AVAIL)) || 
                 (pChTabCurrExtract == NULL)) {
            UNLOCK(service->service_mutex);
            /* search the channel table for valid sids in the given category */
            for (sid_index = 0; sid_index < pCat->sidNum; sid_index++) {
            
                /* get the current sid under consideration */
                sid = pCat->sidList[sid_index].sid;
            
                if (sid == 0) {
                    /* channel zero is a valid sid, it is the radio ID channel */
                    pSidList[sidNum_i] = sid;
                    sidNum_i++;
                }
            }
            
        } else {
            UNLOCK(service->service_mutex);
            /* search the channel table for valid sids in the given category */
            for (sid_index = 0; sid_index < pCat->sidNum; sid_index++) {

                /* get the current sid under consideration */
                sid = pCat->sidList[sid_index].sid;

                if (sid == 0) {
                    /* channel zero is a valid sid, it is the radio ID channel */
                    pSidList[sidNum_i] = sid;
                    sidNum_i++;

                } else {
                    LOCK(service->service_mutex);
                    /* Is there a sid entry ? */
                    /*  Is the sid in the category ? */
                    if ((ISBITSET(pChTabCurrExtract->chn[sid].valid, SXM_CH_WSID_VALID)) &&
                        (pChTabCurrExtract->chn[sid].sid != 0)) {
                        
                        UNLOCK(service->service_mutex);
                        /*  Is mature/locked/skipped content allowed ? */
                        if (((overRides & SXI_OVERRIDE_MATURE_ENABLED) || (sxm_is_sid_mature(sid) == FALSE)) &&
                            sxm_audio_util_is_locked_and_skipped_content_allowed(sid, overRides)) {
                             
                            /* is sid subscribed or unsubscribed with overrides set */
                            if ((overRides & SXI_OVERRIDE_UNSUBSCRIBED_ENABLED) || 
                                sxm_audio_util_is_sid_subscribed(sid) || 
                                sxm_audio_util_is_sid_fta(sid)) {

                                if (pSidMap == NULL) {

                                    /* It is a valid SID, put it back in the list and  lets continue to the next sid to verify */
                                    pSidList[sidNum_i] = sid;
                                    sidNum_i++;

                                } else {

                                    byteToCheck = (UINT8)((NUM_ALIGNED_BLOCKS(SXI_SP_MAX_SID, 8) - 1) - (sid >> 3));
                                    maskToCheck = (UINT8)(0x01 << (sid & 0x07));

                                    /* Is this a requested sid for extraction ? */
                                    if (pSidMap[byteToCheck] & maskToCheck) {

                                        /* It is a valid SID, put it back in the list and  lets continue to the next sid to verify */
                                        pSidList[sidNum_i] = sid;
                                        sidNum_i++;

                                    }
                                }
                            }
                        }
                    }
                    else {
                        UNLOCK(service->service_mutex);
                    }
                }
            }
        }

        /* Was all complete SID list valid ? */
        if (sidNum_i != pCat->sidNum) {
            /* one more of the list was not a valid */
            for (sid_index = 0; sid_index < sidNum_i; sid_index++) {
                /* copy over the new list */
                pCat->sidList[sid_index].sid = pSidList[sid_index];
            }
            pCat->sidNum = sidNum_i;
        }

        /* free the scratch pad memory */
        sxe_free(pSidList);

        /* Is there at least one sid in the list ? */
        if (pCat->sidNum > 0) {
            rc = SXM_E_OK;
        } else {
            rc = SXM_E_NOENT;
        }
    }

    return rc;
}

/*****************************************************************************//**
 *
 * \brief helper function to get all the sids currently in the table
 *
 * This function all sids in the table
 *
 * \param[out] sidNumRet number of sids populated into returned list
 * \param[out] ret       all valid sids in the channel table
 * \param[in]  retSize   max amount of sids to be put into 'ret'
 *
 * \retval SXM_E_OK     Data found
 * \retval SXM_E_FAULT  User-provided memory is NULL
 * \retval SXM_E_FAULT  Invalid parameter (ret array size is 0)
 * \retval SXM_E_STATE  Service is not running
 * \retval SXM_E_NOENT  Channels table is not received yet
 * \retval SXM_E_NOMEM  Provided target memory size is insufficient for putting 
 *                      whole content of Channels Table
 ********************************************************************************/
INT32 wbmd_ch_get_all_sid(UINT16 *sidNumRet, SXM_WBMD_SIDLIST *ret, size_t retSize) {

    SXMResultCode rc = SXM_E_OK;

    LOCK(ccmutex);

    if ((sidNumRet == NULL) || (ret == NULL)) {
        rc = SXM_E_FAULT;
    } else if (retSize == 0) {
        rc = SXM_E_INVAL;
    } else if (service == NULL) {
        rc = SXM_E_STATE;
    } else {
        UINT16 sid, sidNum;
        SXM_WBMD_SIDLIST *sidList = ret;

        /* add channel zero */
        sidList->sid = 0;
        sidNum = 1;
        sidList++;

        LOCK(service->service_mutex);
        GET_TABLE_TO_EXTACT(pChTabCurrExtract);
        if (((chTabCurrState(service) != SXM_WBMD_TABLE_STATE_NOT_AVAIL) || (chTabNextState(service) != SXM_WBMD_TABLE_STATE_NOT_AVAIL)) &&
            (pChTabCurrExtract != NULL)) {
            /* search the channel table for valid sids  */
            for (sid = 1; sid <= SXI_SP_MAX_SID; sid++) {

                /* Is there a sid entry ? */
                /*  Is the sid in the category ? */
                if ((ISBITSET(pChTabCurrExtract->chn[sid].valid, SXM_CH_WSID_VALID)) &&
                    (pChTabCurrExtract->chn[sid].sid != 0)) {
                    if (sidNum < retSize) {
                        sidList->sid = sid;
                        sidNum++;
                        sidList++;
                    }
                    else {
                        /* There is no place to put all SIDs contained in the table */
                        rc = SXM_E_NOMEM;
                        break;
                    }
                }
            }
        }
        *sidNumRet = sidNum;

        UNLOCK(service->service_mutex);
    }

    UNLOCK(ccmutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Starts the SXM WBMD subservice
 *
 * First it checks to see if the service has already started. If not then it
 * initializes information about the service, then starts the  SXM protocol
 * decoder and low level functions. When successful data collection will start.
 *
 * \param[in] callback      A callback function defined by the OEM developer to be called
 *                          when the service needs to report some information after a successful start.
 * \param[in] debugLevel    Set the service debug level. This should be set to 0 for release code.
 *
 * \retval SXM_E_OK         Start completed successfully.
 * \retval SXM_E_STATE      Service is already running
 * \retval SXM_E_FAULT      Service pointer is NULL.
 * \retval SXM_E_NOMEM      Memory could not be allocated for the service.
 * \retval SXM_E_RESOURCE   Resource unavailable.
 *
 ********************************************************************************/
INT32 sxm_wbmd_ch_start(SXMWBMDServiceCallback callback, int debugLevel) {

    INT32 mutexInitialized = 0;
    INT32 rc = SXM_E_OK;
    WbmdChServiceType *pTempService;


    LOCK(apimutex);
    ENTER_START_API(debugLevel, "callback: %p, debugLevel: %d", callback, debugLevel);

    do {

        /* service needs to be in stopped state to start it */
        if (service != NULL) {
            ERROR_API("Service already started");
            rc = SXM_E_STATE;
            break;
        }

        pTempService = (WbmdChServiceType *)sxe_calloc(1, sizeof(WbmdChServiceType));

        if (pTempService == NULL) {
            ERROR_API("WbmdChServiceType allocation failed");
            rc = SXM_E_NOMEM;
            break;
        }

        /* service mutex is used when accessing shared critical area
        between processing AU and high level APIs */
        if (sxm_mutex_init(&pTempService->service_mutex, SXM_MUTEX_TYPE_REGULAR) != SXM_EPAL_OK) {
            ERROR_API("Failed to init service mutex");
            service = pTempService;
            rc = SXM_E_RESOURCE;
            break;
        }

        /* safe now to set up service ptr (service mutex has been initialized) */
        service = pTempService;

        mutexInitialized++;

        /* set the debug level */
        service->ds.debug_level = (uint)debugLevel;

        /* save the callback */
        service->ds.callback = callback;

        /* I/O Manager reg info */
        service->ds.iom.pFunc = &wbmd_ch_save_data;
        service->ds.iom.pArg = service;
        service->ds.iom.tQuota = sizeof(WbmdChCycleData);
        service->ds.iom.psTag = DEBUG_TAG;

        /* register the auto-save callback */
        rc = sxm_iomanager_reg(&service->ds.iom);
        if (rc != SXM_E_OK) {
            ERROR_API("IO manager registration failed");
            break;
        }

        /* internal startup items are handled here */
        rc = sxm_wbmd_ch_protocol_start(service);
        if (rc != SXM_E_OK) {
            ERROR_API("sxm_wbmd_ch_protocol_start failed (rc=%d)", rc);
            sxm_iomanager_unreg(&service->ds.iom);
        }

    } while (0);

    /* Is there a failure ? */
    /* Is the service partially started ? */
    if (rc != SXM_E_OK) {

        /* was the service memory allocated ? */
        if (service != NULL) {
            /* was the service mutex  initialized ? */
            if (mutexInitialized) {
                sxm_mutex_destroy(&service->service_mutex);
            }

            sxe_free(service);
            service = NULL;
        }
        ERROR_API("WBMD channel fail to start (rc=%d)", rc);
    }

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Stops the service
 *
 * This function stops the service and cleans up memory.
 *
 ********************************************************************************/

void sxm_wbmd_ch_stop(void) {
    WbmdChServiceType *pSvc;
    uint debugLevel;

    LOCK(apimutex);
    ENTER_API("");

    pSvc = service;
    debugLevel = DEBUG_VAR;

    /* service is no longer running */
    service = NULL;

    if (pSvc != NULL)
    {
        /* unreg auto save callback */
        sxm_iomanager_unreg(&pSvc->ds.iom);

        /* stop the category from processing AU */
        sxm_wbmd_ch_protocol_stop(pSvc);

        /* done with the mutex */
        sxm_mutex_destroy(&pSvc->service_mutex);

        /* free service memory */
        sxe_free(pSvc);
    }

    LEAVE_START_API(debugLevel, "");
    UNLOCK(apimutex);

    return;
}

/*****************************************************************************//**
 *
 * \brief Sets up a service request
 *
 * This function sets up a callback function for the service.
 * No user interaction is required once the service has started. The callback is
 * defined by the developer.
 *
 * \param[in] callback      The OEM Developer provided callback function for this service.
 * \param[in] filter        filter to control the number of WBMD callbacks
 *
 * \retval SXM_E_OK     Callback set up correctly.
 * \retval SXM_E_STATE  Service is not running.
 *
 ********************************************************************************/
INT32 sxm_wbmd_ch_request(SXMWBMDRequestCallback request, byte filter) {
    SXMResultCode rc;

    LOCK(apimutex);
    ENTER_API("request: %p, filter: %d", request, (int)filter);

    if (service == NULL) {
        rc = SXM_E_STATE;
    } else {
        sxm_wbmd_ch_protocol_request(request, filter);
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 * Notifies the listener via the request callback if it has been set
 ********************************************************************************/
void sxm_wbmd_ch_notify_current(void) {
    ENTER_API("");
    if (service != NULL) {
        sxm_wbmd_ch_protocol_notify_current();
    }
    LEAVE_API("");
    return;
}

/*****************************************************************************//**
 *
 * \brief Extracts channel lineup of all channels
 *
 * This function handles extraction all channels.
 *
 * \param[out] ret  Provided by the OEM developer as free space to copy complete channel lineup into.
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_STATE  Service not running.
 *
 ********************************************************************************/
INT32 sxm_wbmd_ch_all_extract(SXM_WBMD_CHANNEL *ret) {
    SXMResultCode rc;

    LOCK(apimutex);

    ENTER_API("ret: %p", ret);

    if (ret == NULL) {
        rc = SXM_E_FAULT;
    } else if (service == NULL) {
        rc = SXM_E_STATE;
    } else {
        LOCK(service->service_mutex);
        GET_TABLE_TO_EXTACT(pChTabCurrExtract);
        if(((chTabCurrState(service) == SXM_WBMD_TABLE_STATE_NOT_AVAIL) && (chTabNextState(service) == SXM_WBMD_TABLE_STATE_NOT_AVAIL)) || 
            (pChTabCurrExtract == NULL)) {
            memset(ret, 0, sizeof(SXM_WBMD_CHANNEL));
        } else {
            ret->header = *service->pWbmdChTabHeader;
            memcpy(&ret->chn[0], pChTabCurrExtract, sizeof(ret->chn));
        }
        rc = SXM_E_OK;
        UNLOCK(service->service_mutex);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

 /*****************************************************************************//**
 *
 * \brief Extracts extended channel lineup of all channels
 *
 * This function handles extraction all extended channels.
 *
 * \param[out] ret  Provided by the OEM developer as free space to copy complete extended channel lineup into.
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_STATE  Service not running.
 *
 ********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
INT32 sxm_wbmd_ext_ch_all_extract(SXM_WBMD_EXT_CHANNEL *ret) {
    SXMResultCode rc;

    LOCK(apimutex);

    ENTER_API("ret: %p", ret);

    if (ret == NULL) {
        rc = SXM_E_FAULT;
    } else if ((service == NULL) || (sxm_wbmd_get_ext_control() == SXM_SDK_DECODE_SAT_TABLES_ONLY)) {
        rc = SXM_E_STATE;
    } else {
        LOCK(service->service_mutex);

        GET_EXT_TABLE_TO_EXTACT(pExtChTabCurrExtract);
        
        if ((extChTabCurrState(service) == SXM_WBMD_TABLE_STATE_NOT_AVAIL) || (pExtChTabCurrExtract == NULL)) {
            memset(ret, 0, sizeof(SXM_WBMD_EXT_CHANNEL));
        } else {
            memcpy(&ret->chn[0], pExtChTabCurrExtract, sizeof(ret->chn));
#if (!SXM_USE_NVM_EXT_CH_TABLE)
            /* free ext ch table memory after the ext ch table was extracted. */
            service->extChTabExtractedByApp = TRUE; 
#endif
        }
        rc = SXM_E_OK;

        UNLOCK(service->service_mutex);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

#endif


/*****************************************************************************//**
 *
 * \brief The WBMD Extract Channel Attribute sorted by SID NUMBER is called to extract a filtered channel attribute list which
 * is sorted by sid number in increasing order. The API automatically removes unavailable channels. Unavailable
 * channels are channels in which the SID are set to zero.  Except for channel 0 (radio ID display channel),
 * all channels with a zero SID are automatically removed from the returned channel attribute list. Furthermore,
 * the input parameters catId, overRides, and pSidMap are used to filter out unwanted channels from returned
 * channel attribute list.
 *
 * This function handles extraction all channel attributes in a given category, override and pSidMap.
 *
 * \param[in]  catId                  The category identifier is an input parameter and it is to select only channels that
 *                                    belongs to the given category. If a channel belongs to the given category (catId), then it
 *                                    is added to the outputted channel attribute list (SXM_WBMD_CHANNEL_ATTR). If a channel does not
 *                                    belong to the given category (catId), then it is filtered out and not added to the returned
 *                                    channel attribute list. If the catId is set to SXM_WBMD_CAT_ALL_NUM which is the all channel
 *                                    category identifier, then category identifier parameter (catId) is NOT USED. The outputted
 *                                    channel attribute list will contain channels from all categories.  In other words, if catId is set to
 *                                    SXM_WBMD_CAT_ALL_NUM, then filtering the returned channel attribute list for a given category
 *                                    identifier is DISABLED.
 *
 * \param [in]  overRides             The overRides parameter is an input parameter and it is used to select mature/XL channels.
 *                                    If the overRide is set to SXI_OVERRIDE_MATURE_ENABLED, then the mature/XL channels
 *                                    are added to the returned channel attribute list.  If the override is NOT set to
 *                                    SXI_OVERRIDE_MATURE_ENABLED, then the mature/XL channels are NOT added to
 *                                    the outputted channel attribute list. Same filtering also applies to LOCKED/SKIPPED channels as described above.
 *
 * \param[in]  pSidMap                The pSidMap is input parameter and it is a bitfield array with one bit position assigned to
 *                                    each SID. A '1' in a SID bit position will indicate the SID for that bit position should be
 *                                    included in the returned channel attribute list and a '0' will indicate the SID for that bit position
 *                                    should NOT be included in the returned channel attribute list. For example, if bit 2 in the last byte ([(N+1)/8] - 1) 
 *                                    of the bitfield arrayis set to 1 and if SID 2 is available, then SID2 is included in the returned channel attribute list.
 *                                    The bitfield array size in byte is [(N + 1)/8] where is N is the maximum SID number.
 *                                    For GEN7 Sirius XM module the maximum SID number is 383. The bitfield array size for
 *                                    GEN7 Sirius XM module is (383 + 1)/8 which equals 49. If the pSidMap pointer is set to NULL,
 *                                    then it is the same as inputting a bitfield array will all bits to 1.
 *
 * \param[out] pChNumRet             The channel number return parameter is an output parameter and it is the size of the
 *                                   returned channel entry in the channel attribute list (SXM_WBMD_CHANNEL_ATTR).
 *
 * \param[out] ret                   The returned channel attribute list is an output parameter. It is the channel attribute list after  the
 *                                   catId, overRides, and pSidMap filters were applied to the available channels
 *                                   (channels with SID greater than zero). The channel attribute list is sorted by SID NUMBER in increasing order.
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_INVAL  category ID is invalid.
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_NOENT  no entries in the channel table
 *
 ********************************************************************************/
INT32 sxm_wbmd_ch_wattr_sort_sidnum_sidmap_extract(UINT8 catId, UINT8 overRides, UINT8 *pSidMap, UINT16 *pChNumRet, SXM_WBMD_CHANNEL_ATTR *ret) {

    SXMResultCode rc;
    WbmdChExtractStruct data;

    ENTER_API("catId: %d, overRides: %d, pSidMap: %p, pChNumRet: %p, ret: %p",
              (int)catId, (int)overRides, pSidMap, pChNumRet, ret);

    LOCK(ccmutex);
    wbmd_cat_table_begin();

    /* initialize the extraction struct */
    data.catId = catId;
    data.overRides = overRides;
    data.pSidMap = pSidMap;
    data.pChNumRet = pChNumRet;

    /* build the channel lineup for only the given category and sid map sorted by sid */
    data.pChannelAttr = ret;
    data.pChannel = NULL;
    data.sort = WBMD_CH_EXTRACT_SID_NUM_SORT;

    rc = wbmd_ch_build_list(&data);

    wbmd_cat_table_end();
    UNLOCK(ccmutex);

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*****************************************************************************//**
 *
 * \brief The WBMD Extract Channel Attribute sorted by SID NUMBER is called to extract a filtered channel attribute list which
 * is sorted by sid number in increasing order. The API automatically removes unavailable channels. Unavailable
 * channels are channels in which the SID are set to zero.  Except for channel 0 (radio ID display channel),
 * all channels with a zero SID are automatically removed from the returned channel attribute list. Furthermore,
 * the input parameters catId, overRides, and pSidMap are used to filter out unwanted channels from returned
 * channel attribute list.
 *
 * This function handles extraction all channel attributes in a given category, override and sidListNum/pSidList.
 *
 * \param[in]  catId                  The category identifier is an input parameter and it is to select only channels that
 *                                    belongs to the given category. If a channel belongs to the given category (catId), then it
 *                                    is added to the outputted channel attribute list (SXM_WBMD_CHANNEL_ATTR). If a channel does not
 *                                    belong to the given category (catId), then it is filtered out and not added to the returned
 *                                    channel attribute list. If the catId is set to SXM_WBMD_CAT_ALL_NUM which is the all channel
 *                                    category identifier, then category identifier parameter (catId) is NOT USED. The outputted
 *                                    channel attribute list will contain channels from all categories.  In other words, if catId is set to
 *                                    SXM_WBMD_CAT_ALL_NUM, then filtering the returned channel attribute list for a given category
 *                                    identifier is DISABLED.
 *
 * \param [in]  overRides             The overRides parameter is an input parameter and it is used to select mature/XL channels.
 *                                    If the overRide is set to SXI_OVERRIDE_MATURE_ENABLED, then the mature/XL channels
 *                                    are added to the returned channel attribute list.  If the override is NOT set to
 *                                    SXI_OVERRIDE_MATURE_ENABLED, then the mature/XL channels are NOT added to
 *                                    the outputted channel attribute list. Same filtering also applies to LOCKED/SKIPPED channels as described above.
 *
 * \param [in] sidListNum             The sidListNum is an input parameter and it is used to indicate the size of the input sid list (pSidList).
  *                                   If sidListNum is set to zero, then pSidlList is a DON'T CARE parameter and NO filtering of available channel
 *                                    is applied.
 *
 * \param[in]  pSidList              The pSidList is an input parameter and it is array of SID numbers to include in the returned channel attribute list.
 *                                   Only nonzero SIDs (available channels) and SIDs which are included in the pSidList array can be in the returned
 *                                   channel attribute list. If a SID is not included in the pSidList array, then it is excluded from the returned channel attribute list.
 *                                   If the pSidList is NULL, then all nonzero SIDs can be in the returned channel attribute list depending on the filtering
 *                                   accomplish by the catId and OverRides input parameters.

 *
 * \param[out] pChNumRet             The channel number return parameter is an output parameter and it is the size of the
 *                                   returned channel entry in the channel attribute list (SXM_WBMD_CHANNEL_ATTR).
 *
 * \param[out] ret                   The returned channel attribute list is an output parameter. It is the channel attribute list after  the
 *                                   catId, overRides, and pSidMap filters were applied to the available channels
 *                                   (channels with SID greater than zero). The channel attribute list is sorted by SID NUMBER in increasing order.
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_INVAL  category ID is invalid.
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_NOENT  no entries in the channel table
 *
 ********************************************************************************/

INT32 sxm_wbmd_ch_wattr_sort_sidnum_sidlist_extract(UINT8 catId, UINT8 overRides, UINT16 sidListNum, UINT16 *pSidList, UINT16 *pChNumRet, SXM_WBMD_CHANNEL_ATTR *ret) {
    SXMResultCode rc;
    UINT8 sidMap[NUM_ALIGNED_BLOCKS(SXI_SP_MAX_SID, 8)];
    WbmdChExtractStruct data;

    ENTER_API("catId: %d, overRides: %d, sidListNum: %d, pSidList: %p, pChNumRet: %p, ret: %p",
              (int)catId, (int)overRides, (int)sidListNum, pSidList, pChNumRet, ret);

    LOCK(ccmutex);
    wbmd_cat_table_begin();

    /* initialize the extraction struct */
    data.catId = catId;
    data.overRides = overRides;
    data.pSidMap = &sidMap[0];
    data.pChNumRet = pChNumRet;

    if (sidListNum > (SXI_SP_MAX_SID + 1)) {
        rc = SXM_E_INVAL;
    } else {

        wbmd_ch_build_sidmap(sidListNum, pSidList, data.pSidMap);

        /* build the channel lineup for only the given category and sid map sorted by sid */
        data.pChannelAttr = ret;
        data.pChannel = NULL;
        data.sort = WBMD_CH_EXTRACT_SID_NUM_SORT;
        rc = wbmd_ch_build_list(&data);
    }

    wbmd_cat_table_end();
    UNLOCK(ccmutex);

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*****************************************************************************//**
 *
 * \brief The WBMD Extract Channel Attribute sorted by CHANNEL NUMBER is called to extract a filtered channel attribute list which
 * is sorted by channel number in increasing order. The API automatically removes unavailable channels. Unavailable
 * channels are channels in which the SID are set to zero.  Except for channel 0 (radio ID display channel),
 * all channels with a zero SID are automatically removed from the returned channel attribute list. Furthermore,
 * the input parameters catId, overRides, and pSidMap are used to filter out unwanted channels from returned
 * channel attribute list.
 *
 * This function handles extraction all channel attributes in a given category, override and pSidMap.
 *
 * \param[in]  catId                  The category identifier is an input parameter and it is to select only channels that
 *                                    belongs to the given category. If a channel belongs to the given category (catId), then it
 *                                    is added to the outputted channel attribute list (SXM_WBMD_CHANNEL_ATTR). If a channel does not
 *                                    belong to the given category (catId), then it is filtered out and not added to the returned
 *                                    channel attribute list. If the catId is set to SXM_WBMD_CAT_ALL_NUM which is the all channel
 *                                    category identifier, then category identifier parameter (catId) is NOT USED. The outputted
 *                                    channel attribute list will contain channels from all categories.  In other words, if catId is set to
 *                                    SXM_WBMD_CAT_ALL_NUM, then filtering the returned channel attribute list for a given category
 *                                    identifier is DISABLED.
 *
 * \param [in]  overRides             The overRides parameter is an input parameter and it is used to select mature/XL channels.
 *                                    If the overRide is set to SXI_OVERRIDE_MATURE_ENABLED, then the mature/XL channels
 *                                    are added to the returned channel attribute list.  If the override is NOT set to
 *                                    SXI_OVERRIDE_MATURE_ENABLED, then the mature/XL channels are NOT added to
 *                                    the outputted channel attribute list. Same filtering also applies to LOCKED/SKIPPED channels as described above.
 *
 * \param[in]  pSidMap                The pSidMap is input parameter and it is a bitfield array with one bit position assigned to
 *                                    each SID. A '1' in a SID bit position will indicate the SID for that bit position should be
 *                                    included in the returned channel attribute list and a '0' will indicate the SID for that bit position
 *                                    should NOT be included in the returned channel attribute list. For example, if bit 2 in the last byte ([(N+1)/8] - 1) 
 *                                    of the bitfield arrayis set to 1 and if SID 2 is available, then SID2 is included in the returned channel attribute list.
 *                                    The bitfield array size in byte is [(N + 1)/8] where is N is the maximum SID number.
 *                                    For GEN7 Sirius XM module the maximum SID number is 383. The bitfield array size for
 *                                    GEN7 Sirius XM module is (383 + 1)/8 which equals 49. If the pSidMap pointer is set to NULL,
 *                                    then it is the same as inputting a bitfield array will all bits to 1.
 *
 * \param[out] pChNumRet             The channel number return parameter is an output parameter and it is the size of the
 *                                   returned channel entry in the channel attribute list (SXM_WBMD_CHANNEL_ATTR).
 *
 * \param[out] ret                   The returned channel attribute list is an output parameter. It is the channel attribute list after  the
 *                                   catId, overRides, and pSidMap filters were applied to the available channels
 *                                   (channels with SID greater than zero). The channel attribute list is sorted by CHANNEL NUMBER in increasing order.
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_INVAL  category ID is invalid.
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_NOENT  no entries in the channel table
 *
 ********************************************************************************/
INT32 sxm_wbmd_ch_wattr_sort_chnum_sidmap_extract(UINT8 catId, UINT8 overRides, UINT8 *pSidMap, UINT16 *pChNumRet, SXM_WBMD_CHANNEL_ATTR *ret) {

    SXMResultCode rc;
    WbmdChExtractStruct data;

    ENTER_API("catId: %d, overRides: %d, pSidMap: %p, pChNumRet: %p, ret: %p",
              (int)catId, (int)overRides, pSidMap, pChNumRet, ret);

    LOCK(ccmutex);
    wbmd_cat_table_begin();

    /* initialize the extraction struct */
    data.catId = catId;
    data.overRides = overRides;
    data.pSidMap = pSidMap;
    data.pChNumRet = pChNumRet;

    /* build the channel lineup for only the given category and sid map sorted by sid */
    data.pChannelAttr = ret;
    data.pChannel = NULL;
    data.sort = WBMD_CH_EXTRACT_CHAN_NUM_SORT;
    rc = wbmd_ch_build_list(&data);

    wbmd_cat_table_end();
    UNLOCK(ccmutex);

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*****************************************************************************//**
 *
 * \brief The WBMD Extract Channel Attribute sorted by CHANNEL NUMBER is called to extract a filtered channel attribute list which
 * is sorted by channel number in increasing order. The API automatically removes unavailable channels. Unavailable
 * channels are channels in which the SID are set to zero.  Except for channel 0 (radio ID display channel),
 * all channels with a zero SID are automatically removed from the returned channel attribute list. Furthermore,
 * the input parameters catId, overRides, and pSidMap are used to filter out unwanted channels from returned
 * channel attribute list.
 *
 * This function handles extraction all channel attributes in a given category, override and sidListNum/pSidList.
 *
 * \param[in]  catId                  The category identifier is an input parameter and it is to select only channels that
 *                                    belongs to the given category. If a channel belongs to the given category (catId), then it
 *                                    is added to the outputted channel attribute list (SXM_WBMD_CHANNEL_ATTR). If a channel does not
 *                                    belong to the given category (catId), then it is filtered out and not added to the returned
 *                                    channel attribute list. If the catId is set to SXM_WBMD_CAT_ALL_NUM which is the all channel
 *                                    category identifier, then category identifier parameter (catId) is NOT USED. The outputted
 *                                    channel attribute list will contain channels from all categories.  In other words, if catId is set to
 *                                    SXM_WBMD_CAT_ALL_NUM, then filtering the returned channel attribute list for a given category
 *                                    identifier is DISABLED.
 *
 * \param [in]  overRides             The overRides parameter is an input parameter and it is used to select mature/XL channels.
 *                                    If the overRide is set to SXI_OVERRIDE_MATURE_ENABLED, then the mature/XL channels
 *                                    are added to the returned channel attribute list.  If the override is NOT set to
 *                                    SXI_OVERRIDE_MATURE_ENABLED, then the mature/XL channels are NOT added to
 *                                    the outputted channel attribute list. Same filtering also applies to LOCKED/SKIPPED channels as described above.
 *
 * \param [in] sidListNum             The sidListNum is an input parameter and it is used to indicate the size of the input sid list (pSidList).
  *                                   If sidListNum is set to zero, then pSidlList is a DON'T CARE parameter and NO filtering of available channel
 *                                    is applied.
 *
 * \param[in]  pSidList              The pSidList is an input parameter and it is array of SID numbers to include in the returned channel attribute list.
 *                                   Only nonzero SIDs (available channels) and SIDs which are included in the pSidList array can be in the returned
 *                                   channel attribute list. If a SID is not included in the pSidList array, then it is excluded from the returned channel attribute list.
 *                                   If the pSidList is NULL, then all nonzero SIDs can be in the returned channel attribute list depending on the filtering
 *                                   accomplish by the catId and OverRides input parameters.

 *
 * \param[out] pChNumRet             The channel number return parameter is an output parameter and it is the size of the
 *                                   returned channel entry in the channel attribute list (SXM_WBMD_CHANNEL_ATTR).
 *
 * \param[out] ret                   The returned channel attribute list is an output parameter. It is the channel attribute list after  the
 *                                   catId, overRides, and pSidMap filters were applied to the available channels
 *                                   (channels with SID greater than zero). The channel attribute list is sorted by CHANNEL NUMBER in increasing order.
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_INVAL  category ID is invalid.
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_NOENT  no entries in the channel table
 *
 ********************************************************************************/
INT32 sxm_wbmd_ch_wattr_sort_chnum_sidlist_extract(UINT8 catId, UINT8 overRides, UINT16 sidListNum, UINT16 *pSidList, UINT16 *pChNumRet, SXM_WBMD_CHANNEL_ATTR *ret) {
    SXMResultCode rc;
    UINT8 sidMap[NUM_ALIGNED_BLOCKS(SXI_SP_MAX_SID, 8)];
    WbmdChExtractStruct data;
    
    LOCK(ccmutex);
    wbmd_cat_table_begin();

    ENTER_API("catId: %d, overRides: %d, sidListNum: %d, pSidList: %p, pChNumRet: %p, ret: %p",
              (int)catId, (int)overRides, (int)sidListNum, pSidList, pChNumRet, ret);

    /* initialize the extraction struct */
    data.catId = catId;
    data.overRides = overRides;
    data.pSidMap = &sidMap[0];
    data.pChNumRet = pChNumRet;

    if (sidListNum > (SXI_SP_MAX_SID + 1)) {
        rc = SXM_E_INVAL;
    } else {

        wbmd_ch_build_sidmap(sidListNum, pSidList, data.pSidMap);

        /* build the channel lineup for only the given category and sid map sorted by sid */
        data.pChannelAttr = ret;
        data.pChannel = NULL;
        data.sort = WBMD_CH_EXTRACT_CHAN_NUM_SORT;
        rc = wbmd_ch_build_list(&data);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    wbmd_cat_table_end();
    UNLOCK(ccmutex);

    return rc;
}

/*****************************************************************************//**
 *
 * \brief The WBMD Extract Channel Lineup sorted by SID NUMBER is called to extract a filtered channel lineup which
 * is sorted by sid number in increasing order. The API automatically removes unavailable channels. Unavailable
 * channels are channels in which the SID are set to zero.  Except for channel 0 (radio ID display channel),
 * all channels with a zero SID are automatically removed from the returned channel lineup. Furthermore,
 * the input parameters catId, overRides, and pSidMap are used to filter out unwanted channels from returned
 * channel lineup.
 *
 * This function handles extraction all channels in a given category, override and pSidMap.
 *
 * \param[in]  catId                  The category identifier is an input parameter and it is to select only channels that
 *                                    belongs to the given category. If a channel belongs to the given category (catId), then it
 *                                    is added to the outputted channel lineup (SXM_WBMD_CHANNEL). If a channel does not
 *                                    belong to the given category (catId), then it is filtered out and not added to the returned
 *                                    channel lineup. If the catId is set to SXM_WBMD_CAT_ALL_NUM which is the all channel
 *                                    category identifier, then category identifier parameter (catId) is NOT USED. The outputted
 *                                    channel lineup will contain channels from all categories.  In other words, if catId is set to
 *                                    SXM_WBMD_CAT_ALL_NUM, then filtering the returned channel lineup for a given category
 *                                    identifier is DISABLED.
 *
 * \param [in]  overRides             The overRides parameter is an input parameter and it is used to select mature/XL channels.
 *                                    If the overRide is set to SXI_OVERRIDE_MATURE_ENABLED, then the mature/XL channels
 *                                    are added to the returned channel lineup.  If the override is NOT set to
 *                                    SXI_OVERRIDE_MATURE_ENABLED, then the mature/XL channels are NOT added to
 *                                    the outputted channel lineup.  Same filtering also applies to LOCKED/SKIPPED channels as described above.
 *
 * \param[in]  pSidMap                The pSidMap is input parameter and it is a bitfield array with one bit position assigned to
 *                                    each SID. A '1' in a SID bit position will indicate the SID for that bit position should be
 *                                    included in the returned channel attribute list and a '0' will indicate the SID for that bit position
 *                                    should NOT be included in the returned channel attribute list. For example, if bit 2 in the last byte ([(N+1)/8] - 1) 
 *                                    of the bitfield arrayis set to 1 and if SID 2 is available, then SID2 is included in the returned channel attribute list.
 *                                    The bitfield array size in byte is [(N + 1)/8] where is N is the maximum SID number.
 *                                    For GEN7 Sirius XM module the maximum SID number is 383. The bitfield array size for
 *                                    GEN7 Sirius XM module is (383 + 1)/8 which equals 49. If the pSidMap pointer is set to NULL,
 *                                    then it is the same as inputting a bitfield array will all bits to 1.
 *
 * \param[out] pChNumRet             The channel number return parameter is an output parameter and it is the size of the
 *                                   returned channel entry in the channel lineup (SXM_WBMD_CHANNEL_ENTRY).
 *
 * \param[out] ret                   The returned channel lineup is an output parameter. It is the channel lineup after  the
 *                                   catId, overRides, and pSidMap filters were applied to the available channels
 *                                   (channels with SID greater than zero). The channel lineup is sorted by SID NUMBER in icreasing order.
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_INVAL  category ID is invalid.
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_NOENT  no entries in the channel table
 *
 ********************************************************************************/
INT32 sxm_wbmd_ch_entry_sort_sidnum_sidmap_extract(UINT8 catId, UINT8 overRides, UINT8 *pSidMap, UINT16 *pChNumRet, SXM_WBMD_CHANNEL *ret) {
    SXMResultCode rc;
    WbmdChExtractStruct data;

    ENTER_API("catId: %d, overRides: %d, pSidMap: %p, pChNumRet: %p, ret: %p",
              (int)catId, (int)overRides, pSidMap, pChNumRet, ret);

    LOCK(ccmutex);
    wbmd_cat_table_begin();

    /* initialize the extraction struct */
    data.catId = catId;
    data.overRides = overRides;
    data.pSidMap = pSidMap;
    data.pChNumRet = pChNumRet;

    /* build the channel lineup for only the given category and sid map sorted by sid */
    data.pChannelAttr = NULL;
    data.pChannel = ret;
    data.sort = WBMD_CH_EXTRACT_SID_NUM_SORT;
    rc = wbmd_ch_build_list(&data);

    wbmd_cat_table_end();
    UNLOCK(ccmutex);

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*****************************************************************************//**
 *
 * \brief The WBMD Extract Channel Lineup sorted by SID NUMBER is called to extract a filtered channel lineup which
 * is sorted by sid number in increasing order. The input SID filter parameter is SID list (sidListNum, pSidList).
 * The API automatically removes unavailable channels. Unavailable  channels are channels in which the SID are set to zero.
 * Except for channel 0 (radio ID display channel),  all channels with a zero SID are automatically removed from the returned
 * channel lineup. Furthermore,  the input parameters catId, overRides, and pSidMap are used to filter out unwanted channels
 * from returned  channel lineup.
 *
 * This function handles extraction all channels in a given category, override and sid map.
 *
 * \param[in]  catId                  The category identifier is an input parameter and it is to select only channels that
 *                                    belongs to the given category. If a channel belongs to the given category (catId), then it
 *                                    is added to the outputted channel lineup (SXM_WBMD_CHANNEL). If a channel does not
 *                                    belong to the given category (catId), then it is filtered out and not added to the returned
 *                                    channel lineup. If the catId is set to SXM_WBMD_CAT_ALL_NUM which is the all channel
 *                                    category identifier, then category identifier parameter (catId) is NOT USED. The outputted
 *                                    channel lineup will contain channels from all categories.  In other words, if catId is set to
 *                                    SXM_WBMD_CAT_ALL_NUM, then filtering the returned channel lineup for a given category
 *                                    identifier is DISABLED.
 *
 * \param [in]  overRides             The overRides parameter is an input parameter and it is used to select mature/XL channels.
 *                                    If the overRide is set to SXI_OVERRIDE_MATURE_ENABLED, then the mature/XL channels
 *                                    are added to the returned channel lineup.  If the override is NOT set to
 *                                    SXI_OVERRIDE_MATURE_ENABLED, then the mature/XL channels are NOT added to
 *                                    the outputted channel lineup.  Same filtering also applies to LOCKED/SKIPPED channels as described above.
 *
 * \param [in] sidListNum             The sidListNum is an input parameter and it is used to indicate the size of the input sid list (pSidList).
  *                                   If sidListNum is set to zero, then pSidlList is a DON'T CARE parameter and NO filtering of available channel
 *                                    is applied.
 *
 * \param[in]  pSidList              The pSidList is an input parameter and it is array of SID numbers to include in the returned channel lineup.
 *                                   Only nonzero SIDs (available channels) and SIDs which are included in the pSidList array can be in the returned
 *                                   channel lineup. If a SID is not included in the pSidList array, then it is excluded from the returned channel lineup.
 *                                   If the pSidList is NULL, then all nonzero SIDs can be in the returned channel lineup depending on the filtering
 *                                   accomplish by the catId and OverRides input parameters.
 *
 * \param[out] pChNumRet             The channel number return parameter is an output parameter and it is the size of the
 *                                   returned channel entry in the channel lineup (SXM_WBMD_CHANNEL_ENTRY).
 *
 * \param[out] ret                   The returned channel lineup is an output parameter. It is the channel lineup after  the
 *                                   catId, overRides, and pSidMap filters were applied to the available channels
 *                                   (channels with SID greater than zero). The channel lineup is sorted by SID NUMBER in increasing order.
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_INVAL  category ID is invalid.
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_NOENT  no entries in the channel table
 *
 ********************************************************************************/
INT32 sxm_wbmd_ch_entry_sort_sidnum_sidlist_extract(UINT8 catId, UINT8 overRides, UINT16 sidListNum, UINT16 *pSidList, UINT16 *pChNumRet, SXM_WBMD_CHANNEL *ret) {
    SXMResultCode rc;
    UINT8 sidMap[NUM_ALIGNED_BLOCKS(SXI_SP_MAX_SID, 8)];
    WbmdChExtractStruct data;

    ENTER_API("catId: %d, overRides: %d, sidListNum: %d, pSidList: %p, pChNumRet: %p, ret: %p",
              (int)catId, (int)overRides, (int)sidListNum, pSidList, pChNumRet, ret);

    LOCK(ccmutex);
    wbmd_cat_table_begin();

    /* initialize the extraction struct */
    data.catId = catId;
    data.overRides = overRides;
    data.pSidMap = &sidMap[0];
    data.pChNumRet = pChNumRet;

    if (sidListNum > (SXI_SP_MAX_SID + 1)) {
        rc = SXM_E_INVAL;
    } else {

        wbmd_ch_build_sidmap(sidListNum, pSidList, data.pSidMap);

        /* build the channel lineup for only the given category and sid map sorted by sid */
        data.pChannelAttr = NULL;
        data.pChannel = ret;
        data.sort = WBMD_CH_EXTRACT_SID_NUM_SORT;
        rc = wbmd_ch_build_list(&data);
    }

    wbmd_cat_table_end();
    UNLOCK(ccmutex);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*****************************************************************************//**
 *
 * \brief The WBMD Extract Channel Lineup sort by CHANNEL NUMBER is called to extract a filtered channel lineup
 * which is sorted by channel number in increasing order. The API automatically removes unavailable channels. Unavailable
 * channels are channels in which the SID are set to zero.  Except for channel 0 (radio ID display channel),
 * all channels with a zero SID are automatically removed from the returned channel lineup. Furthermore,
 * the input parameters catId, overRides, and pSidMap are used to filter out unwanted channels from returned
 * channel lineup.
 *
 * This function handles extraction all channels in a given category, override and pSidMap.
 *
 * \param[in]  catId                  The category identifier is an input parameter and it is to select only channels that
 *                                    belongs to the given category. If a channel belongs to the given category (catId), then it
 *                                    is added to the outputted channel lineup (SXM_WBMD_CHANNEL). If a channel does not
 *                                    belong to the given category (catId), then it is filtered out and not added to the returned
 *                                    channel lineup. If the catId is set to SXM_WBMD_CAT_ALL_NUM which is the all channel
 *                                    category identifier, then category identifier parameter (catId) is NOT USED. The outputted
 *                                    channel lineup will contain channels from all categories.  In other words, if catId is set to
 *                                    SXM_WBMD_CAT_ALL_NUM, then filtering the returned channel lineup for a given category
 *                                    identifier is DISABLED.
 *
 * \param [in]  overRides             The overRides parameter is an input parameter and it is used to select mature/XL channels.
 *                                    If the overRide is set to SXI_OVERRIDE_MATURE_ENABLED, then the mature/XL channels
 *                                    are added to the returned channel lineup.  If the override is NOT set to
 *                                    SXI_OVERRIDE_MATURE_ENABLED, then the mature/XL channels are NOT added to
 *                                    the outputted channel lineup. Same filtering also applies to LOCKED/SKIPPED channels as described above.
 *
 * \param[in]  pSidMap                The pSidMap is input parameter and it is a bitfield array with one bit position assigned to
 *                                    each SID. A '1' in a SID bit position will indicate the SID for that bit position should be
 *                                    included in the returned channel attribute list and a '0' will indicate the SID for that bit position
 *                                    should NOT be included in the returned channel attribute list. For example, if bit 2 in the last byte ([(N+1)/8] - 1) 
 *                                    of the bitfield arrayis set to 1 and if SID 2 is available, then SID2 is included in the returned channel attribute list.
 *                                    The bitfield array size in byte is [(N + 1)/8] where is N is the maximum SID number.
 *                                    For GEN7 Sirius XM module the maximum SID number is 383. The bitfield array size for
 *                                    GEN7 Sirius XM module is (383 + 1)/8 which equals 49. If the pSidMap pointer is set to NULL,
 *                                    then it is the same as inputting a bitfield array will all bits to 1.
 *
 * \param[out] pChNumRet             The channel number return parameter is an output parameter and it is the size of the
 *                                   returned channel entry in the channel lineup (SXM_WBMD_CHANNEL_ENTRY).
 *
 * \param[out] ret                   The returned channel lineup is an output parameter. It is the channel lineup after the
 *                                   catId, overRides, and pSidMap filters were applied to the available channels
 *                                   (channels with SID greater than zero). The channel lineup is sorted by CHANNEL NUMBER in
 *                                   increasing order.
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_INVAL  category ID is invalid.
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_NOENT  no entries in the channel table
 *
 ********************************************************************************/
INT32 sxm_wbmd_ch_entry_sort_chnum_sidmap_extract(UINT8 catId, UINT8 overRides, UINT8 *pSidMap, UINT16 *pChNumRet, SXM_WBMD_CHANNEL *ret) {
    SXMResultCode rc;
    WbmdChExtractStruct data;
    ENTER_API("catId: %d, overRides: %d, pSidMap: %p, pChNumRet: %p, ret: %p",
              (int)catId, (int)overRides, pSidMap, pChNumRet, ret);

    LOCK(ccmutex);
    wbmd_cat_table_begin();

    /* initialize the extraction struct */
    data.catId = catId;
    data.overRides = overRides;
    data.pSidMap = pSidMap;
    data.pChNumRet = pChNumRet;

    /* build the channel lineup for only the given category and sid map sorted by sid */
    data.pChannelAttr = NULL;
    data.pChannel = ret;
    data.sort = WBMD_CH_EXTRACT_CHAN_NUM_SORT;
    rc = wbmd_ch_build_list(&data);

    wbmd_cat_table_end();
    UNLOCK(ccmutex);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*****************************************************************************//**
 *
 * \brief The WBMD Extract Channel Lineup sorted by CHANNEL NUMBER is called to extract a filtered channel lineup which
 * is sorted by channel number in increasing order. The input SID filter parameter is SID list (sidListNum, pSidList).
 * The API automatically removes unavailable channels. Unavailable  channels are channels in which the SID are set to zero.
 * Except for channel 0 (radio ID display channel),  all channels with a zero SID are automatically removed from the returned
 * channel lineup. Furthermore,  the input parameters catId, overRides, and pSidMap are used to filter out unwanted channels
 * from returned  channel lineup.
 *
 * This function handles extraction all channels in a given category, override and sid map.
 *
 * \param[in]  catId                  The category identifier is an input parameter and it is to select only channels that
 *                                    belongs to the given category. If a channel belongs to the given category (catId), then it
 *                                    is added to the outputted channel lineup (SXM_WBMD_CHANNEL). If a channel does not
 *                                    belong to the given category (catId), then it is filtered out and not added to the returned
 *                                    channel lineup. If the catId is set to SXM_WBMD_CAT_ALL_NUM which is the all channel
 *                                    category identifier, then category identifier parameter (catId) is NOT USED. The outputted
 *                                    channel lineup will contain channels from all categories.  In other words, if catId is set to
 *                                    SXM_WBMD_CAT_ALL_NUM, then filtering the returned channel lineup for a given category
 *                                    identifier is DISABLED.
 *
 * \param [in]  overRides             The overRides parameter is an input parameter and it is used to select mature/XL channels.
 *                                    If the overRide is set to SXI_OVERRIDE_MATURE_ENABLED, then the mature/XL channels
 *                                    are added to the returned channel lineup.  If the override is NOT set to
 *                                    SXI_OVERRIDE_MATURE_ENABLED, then the mature/XL channels are NOT added to
 *                                    the outputted channel lineup. Same filtering also applies to LOCKED/SKIPPED channels as described above.
 *
 * \param [in] sidListNum             The sidListNum is an input parameter and it is used to indicate the size of the input sid list (pSidList).
 *                                    If sidListNum is set to zero, then pSidlList is a DON'T CARE parameter and NO filtering of available channel
 *                                    is applied.
 *
 * \param[in]  pSidList              The pSidList is an input parameter and it is array of SID numbers to include in the returned channel lineup.
 *                                   Only nonzero SIDs (available channels) and SIDs which are included in the pSidList array can be in the returned
 *                                   channel lineup. If a SID is not included in the pSidList array, then it is excluded from the returned channel lineup.
 *                                   If the pSidList is NULL, then all nonzero SIDs can be in the returned channel lineup depending on the filtering
 *                                   accomplish by the catId and OverRides input parameters.
 *
 * \param[out] pChNumRet             The channel number return parameter is an output parameter and it is the size of the
 *                                   returned channel entry in the channel lineup (SXM_WBMD_CHANNEL_ENTRY).
 *
 * \param[out] ret                   The returned channel lineup is an output parameter. It is the channel lineup after  the
 *                                   catId, overRides, and pSidMap filters were applied to the available channels
 *                                   (channels with SID greater than zero). The channel lineup is sorted by CHANNEL NUMBER in increasing order.
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_INVAL  category ID is invalid.
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_NOENT  no entries in the channel table
 *
 ********************************************************************************/
INT32 sxm_wbmd_ch_entry_sort_chnum_sidlist_extract(UINT8 catId, UINT8 overRides, UINT16 sidListNum, UINT16 *pSidList, UINT16 *pChNumRet, SXM_WBMD_CHANNEL *ret) {
    SXMResultCode rc;
    UINT8 sidMap[NUM_ALIGNED_BLOCKS(SXI_SP_MAX_SID, 8)];
    WbmdChExtractStruct data;
    
    ENTER_API("catId: %d, overRides: %d, sidListNum: %d, pSidList: %p, pChNumRet: %p, ret: %p",
        (int)catId, (int)overRides, (int)sidListNum, pSidList, pChNumRet, ret);

    LOCK(ccmutex);
    wbmd_cat_table_begin();

    /* initialize the extraction struct */
    data.catId = catId;
    data.overRides = overRides;
    data.pSidMap = &sidMap[0];
    data.pChNumRet = pChNumRet;

    if (sidListNum > (SXI_SP_MAX_SID + 1)) {
        rc = SXM_E_INVAL;
    } else {

        wbmd_ch_build_sidmap(sidListNum, pSidList, data.pSidMap);

        /* build the channel lineup for only the given category and sid map sorted by sid */
        data.pChannelAttr = NULL;
        data.pChannel = ret;
        data.sort = WBMD_CH_EXTRACT_CHAN_NUM_SORT;

        rc = wbmd_ch_build_list(&data);
    }
    
    wbmd_cat_table_end();
    UNLOCK(ccmutex);

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    return rc;
}


/*****************************************************************************//**
 *
 * \brief The channel category filter list will remove all sid from the sid list which cannot be tune.
 *
 * This function filters all sids which are not tunable.
 *
 * \param[in]  pCat                     The category structure that includes a sid list of sids that belongs to the category.
 *
 * \param [in]  overRides             The overRides parameter is an input parameter and it is used to select mature/XL channels.
 *                                    If the overRide is set to SXI_OVERRIDE_MATURE_ENABLED, then the mature/XL channels
 *                                    are added to the returned channel attribute list.  If the override is NOT set to
 *                                    SXI_OVERRIDE_MATURE_ENABLED, then the mature/XL channels are NOT added to
 *                                    the outputted channel attribute list. Same filtering also applies to LOCKED/SKIPPED channels as described above.
 *
 * \param[in]  pSidMap                The pSidMap is input parameter and it is a bitfield array with one bit position assigned to
 *                                    each SID. A '1' in a SID bit position will indicate the SID for that bit position should be
 *                                    included in the returned channel attribute list and a '0' will indicate the SID for that bit position
 *                                    should NOT be included in the returned channel attribute list. For example, if bit 2 in the last byte 
 *                                    of the bitfield ([(N + 1)/8] - 1)is set to 1 and if SID 2 is available, then SID2 is included in the returned 
 *                                    channel attribute list. The bitfield array size in byte is [(N + 1)/8] where is N is the maximum SID number.
 *                                    For GEN7 Sirius XM module the maximum SID number is 383. The bitfield array size for
 *                                    GEN7 Sirius XM module is (383 + 1)/8 which equals 49. If the pSidMap pointer is set to NULL,
 *                                    then it is the same as inputting a bitfield array will all bits to 1.
 *
 *
 * \param[out] pCat                     The category structure that includes a sid list that has been filtered to list tunable channels.
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_NOENT  no entries in the channel table
 * \retval SXM_E_NOMEM  could not allocate heap memory
 *
 ********************************************************************************/
INT32 sxm_wbmd_ch_cat_filter_sidlist_extract(SXM_WBMD_CAT *pCat, UINT8 overRides, UINT8 *pSidMap) {

    SXMResultCode rc;

    LOCK(ccmutex);

    ENTER_API("pCat: %p, overRides: %d, pSidMap: %p", pCat, (int)overRides, pSidMap);

    if (pCat == NULL) {
        rc = SXM_E_FAULT;
    } else if (service == NULL) {
        rc = SXM_E_STATE;
    } else {

        /* build the channel lineup for only the given category and sid map sorted by sid */
        rc = wbmd_ch_cat_filter_sidlist(pCat, overRides, pSidMap);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(ccmutex);

    return rc;
}


/*****************************************************************************//**
 *
 * \brief This function provides attributes for specific sid in legacy attribute format. Attribute
 *        data is valid only when SXM_E_OK is returned.
 *
 * \param[in]  sid                    Service identifier for which attributes are being requested.  The format
 *                                    of attribute data is in legacy format.
 *
 * \param [in]  attrib                Pointer which is populated with attribute data for a specific sid.
 *
 *
 * \retval SXM_E_OK     Valid attribute data is populated.
 * \retval SXM_E_NOENT  No attribute data found.
 *
 ********************************************************************************/
INT32 sxm_wbmd_ch_extract_channel_attributes(UINT16 sid, byte *attrib) {
    SXMResultCode rc;
    SXM_WBMD_CHANNEL_ENTRY ch;

    ENTER_API("sid: %u, attrib: %p", sid, attrib);

    if (attrib == NULL) {
        rc = SXM_E_FAULT;
    }
    else {
        rc = sxm_wbmd_ch_entry_extract_sid(sid, &ch);
        if (rc == SXM_E_OK) {
            /* set to none initially */
            *attrib = 0;
            if (sid == 0) {
                /* SID 0 is FTA always */
                *attrib |= SXI_CHAN_ATTRIBUTE_FREE_TO_AIR;
            }
            else {
                if (ch.sid != 0) {
                    if (!sxm_audio_util_is_sid_available(sid)) {
                        *attrib = SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE;
                    }
                    else {
                        if (sxm_is_sid_mature(sid)) {
                            *attrib |= SXI_CHAN_ATTRIBUTE_MATURE;
                        }
                        if (!sxm_audio_util_is_sid_subscribed(sid)) {
                            *attrib |= SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED;
                        }
                        if (sxm_audio_util_is_sid_locked(sid)) {
                            *attrib |= SXI_CHAN_ATTRIBUTE_LOCKED;
                        }
                        if (sxm_audio_util_is_sid_skipped(sid)) {
                            *attrib |= SXI_CHAN_ATTRIBUTE_SKIPPED;
                        }
                        if (sxm_audio_util_is_sid_fta(sid)) {
                            *attrib |= SXI_CHAN_ATTRIBUTE_FREE_TO_AIR;
                        }
                    }
                }
                else {
                    *attrib |= SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE;
                }
            }
        }
    }
    LEAVE_API("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*****************************************************************************//**
 *
 * \brief This function checks if sid has a mature attribute associated with it.

 *
 * \param[in]  sid                    Service identifier for which mature attributes are being checked.
 *
 *
 * \retval TRUE if sid has mature attribute, FALSE if it does not or unable to retrieve attribute data
 *         for sid requested.
 *
 ********************************************************************************/
BOOL sxm_is_sid_mature(UINT16 sid) {
    BOOL rc = FALSE;

    LOCK(service->service_mutex);

    GET_TABLE_TO_EXTACT(pChTabCurrExtract);
    
    if (((chTabCurrState(service) != SXM_WBMD_TABLE_STATE_NOT_AVAIL) || (chTabNextState(service) != SXM_WBMD_TABLE_STATE_NOT_AVAIL)) &&
        (pChTabCurrExtract != NULL)) {

        /* check for mature attributes */
        if ((sid != 0) && ((ISBITSET(pChTabCurrExtract->chn[sid].valid, SXM_CH_XL_VALID)) &&
            (pChTabCurrExtract->chn[sid].xL))) {
            rc = TRUE;
        }
    }

    UNLOCK(service->service_mutex);
    
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extracts channel table header
 *
 * This function handles extraction of header information for all channels.
 *
 * \param[out] ret  Provided by the OEM developer as free space to copy complete channel header into.
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_STATE  Service not running.
 *
 ********************************************************************************/
INT32 sxm_wbmd_ch_header_extract(SXM_WBMD_CHANNEL_HEADER *ret) {
    SXMResultCode rc;

    LOCK(apimutex);

    ENTER_API("ret: %p", ret);

    if (ret == NULL) {
        rc = SXM_E_FAULT;
    } else if (service == NULL) {
        rc = SXM_E_STATE;
    } else {
        LOCK(service->service_mutex);
        *ret = *service->pWbmdChTabHeader;
        UNLOCK(service->service_mutex);
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extracts channel entry for sid
 *
 * This function handles extraction of specific channel information.
 *
 * \param[in]  sid  Provided by the OEM developer for which sid information is requested.
 * \param[out] ret  Provided by the OEM developer as free space to copy complete channel header into.
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_INVAL  User-provided parameter out of range.
 * \retval SXM_E_NOENT  No entry for specified sid.
 *
 ********************************************************************************/
INT32 sxm_wbmd_ch_entry_extract_sid(UINT16 sid, SXM_WBMD_CHANNEL_ENTRY *ret) {
    int rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("sid: %d, ret: %p", (int)sid, ret);



    if (ret == NULL) {
        rc = SXM_E_FAULT;
    } else if (service == NULL) {
        rc = SXM_E_STATE;
    } else if (sid > SXI_SP_MAX_SID) {
        rc = SXM_E_INVAL;
    } else if (IS_WBSID_EXCLUDED_SID0_RESERVED(sid)) {
        rc = SXM_E_NOENT;
    } else {

        /* Is the radioID SID0 requested ? */
        if (sid == 0) {
            wbmd_ch_insert_chn_zero(ret);
        } else {

            LOCK(service->service_mutex);
            GET_TABLE_TO_EXTACT(pChTabCurrExtract);
            if (((chTabCurrState(service) == SXM_WBMD_TABLE_STATE_NOT_AVAIL) && (chTabNextState(service) == SXM_WBMD_TABLE_STATE_NOT_AVAIL)) || 
                (pChTabCurrExtract == NULL) || (pChTabCurrExtract->chn[sid].sid == 0)) {
                rc = SXM_E_NOENT;
            } else {
                memcpy(ret, (void *)&pChTabCurrExtract->chn[sid], sizeof(SXM_WBMD_CHANNEL_ENTRY));
            }
            UNLOCK(service->service_mutex);
        }
    }
    
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

#if (SXM_USE_GEN8)
/*****************************************************************************//**
 *
 * \brief Return TRUE if have a channel table and FALSE otherwise
 *
 * This function checks if have a complete channel table. Out of the box scenario will return false.
 *
 *
 ********************************************************************************/
BOOL sxm_wbmd_ch_is_complete_channel_table_available(void) {
    BOOL rc = TRUE;

    LOCK(apimutex);
    if (service == NULL) {
        rc = FALSE;
    }
    else {
        LOCK(service->service_mutex);
        GET_TABLE_TO_EXTACT(pChTabCurrExtract);
        if (((chTabCurrState(service) == SXM_WBMD_TABLE_STATE_NOT_AVAIL) && (chTabNextState(service) == SXM_WBMD_TABLE_STATE_NOT_AVAIL)) ||
            (pChTabCurrExtract == NULL)) {
            rc = FALSE;
        }
        UNLOCK(service->service_mutex);
    }
    UNLOCK(apimutex);
    return rc;
}
#endif

/*****************************************************************************//**
 *
 * \brief Extracts channel for sid
 *
 * This function handles extraction of channel # for specific sid
 *
 * \param[in]  sid  Provided by the OEM developer for which sid information is requested.
 * \param[out] ret  Provided by the OEM developer as free space to copy complete channel header into.
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_INVAL  User-provided parameter out of range.
 * \retval SXM_E_NOENT  No entry for specified sid.
 *
 ********************************************************************************/
INT32 sxm_wbmd_ch_entry_extract_channel_value(UINT16 sid, UINT16 *ret) {
    int rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("sid: %d, ret: %p", (int)sid, ret);


    if (ret == NULL) {
        rc = SXM_E_FAULT;
    } else if (service == NULL) {
        rc = SXM_E_STATE;
    } else if (sid > SXI_SP_MAX_SID) {
        rc = SXM_E_INVAL;
    } else if (IS_WBSID_EXCLUDED_SID0_RESERVED(sid)) {
        rc = SXM_E_NOENT;
    } else {

        /* Is the radioID SID0 requested ? */
        if (sid == 0) {

            *ret = 0;
        } else {

            LOCK(service->service_mutex);
            GET_TABLE_TO_EXTACT(pChTabCurrExtract);
            if (((chTabCurrState(service) == SXM_WBMD_TABLE_STATE_NOT_AVAIL) && (chTabNextState(service) == SXM_WBMD_TABLE_STATE_NOT_AVAIL)) || 
                (pChTabCurrExtract == NULL) || (pChTabCurrExtract->chn[sid].sid == 0)) {
                rc = SXM_E_NOENT;
            } else {
                *ret = pChTabCurrExtract->chn[sid].chnNum;
            }
            UNLOCK(service->service_mutex);
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}


/*****************************************************************************//**
 *
 * \brief Extracts channel lineup for only sid list
 *
 * This function handles extraction all channels in a given sid list.
 *
 * \param[in]  sidListNum  number of sid in the list
 * \param[in] pSidList  a list of sids
 *
 * \param[out] ret  Provided by the OEM developer as free space to copy complete channel lineup into.
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_INVAL  invalid input parameter.
 *
 ********************************************************************************/
INT32 sxm_wbmd_ch_entry_sidlist_extract(UINT16 sidListNum, UINT16 *pSidList, SXM_WBMD_CHANNEL_ENTRY *ret) {

    int rc = SXM_E_OK;
    UINT16 sid, sid_index;

    LOCK(apimutex);

    ENTER_API("sidListNum: %d, pSidList: %p, ret: %p", (int)sidListNum, pSidList, ret);


    if (ret == NULL) {
        rc = SXM_E_FAULT;
    } else if (pSidList == NULL) {
        rc = SXM_E_FAULT;
    } else if (sidListNum > (SXI_SP_MAX_SID + 1)) {
        rc = SXM_E_INVAL;
    } else if (service == NULL) {
        rc = SXM_E_STATE;
    } else {
        LOCK(service->service_mutex);
        
        GET_TABLE_TO_EXTACT(pChTabCurrExtract);

        if (((chTabCurrState(service) == SXM_WBMD_TABLE_STATE_NOT_AVAIL) && (chTabNextState(service) == SXM_WBMD_TABLE_STATE_NOT_AVAIL)) || 
                (pChTabCurrExtract == NULL)) {
                
                for (sid_index = 0; sid_index < sidListNum; sid_index++) {

                    sid = *(pSidList + sid_index);

                    if (sid == 0) {
                        wbmd_ch_insert_chn_zero(ret);
                    } else {
                        memset(ret, 0, sizeof(SXM_WBMD_CHANNEL_ENTRY));
                    }

                    ret = ret + 1;
                }
                
            } else {
        
            for (sid_index = 0; sid_index < sidListNum; sid_index++) {

                sid = *(pSidList + sid_index);

                if (sid == 0) {

                    wbmd_ch_insert_chn_zero(ret);
                } else if ((sid <= SXI_SP_MAX_SID) && pChTabCurrExtract->chn[sid].valid) {

                    *ret = pChTabCurrExtract->chn[sid];

                } else {

                    memset(ret, 0, sizeof(SXM_WBMD_CHANNEL_ENTRY));

                }

                ret = ret + 1;
            }
        }
        UNLOCK(service->service_mutex);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extracts channel entry for ch
 *
 * This function handles extraction of specific channel information.
 *
 * \param[in]  ch   Provided by the OEM developer for which sid information is requested.
 * \param[out] ret  Provided by the OEM developer as free space to copy complete channel header into.
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_INVAL  User-provided parameter out of range.
 * \retval SXM_E_NOENT  No entry for specified sid.
 *
 ********************************************************************************/
INT32 sxm_wbmd_ch_entry_extract_ch(UINT16 chnNum, SXM_WBMD_CHANNEL_ENTRY *ret) {
    SXMResultCode rc = SXM_E_OK;
    UINT16 i;

    LOCK(apimutex);

    ENTER_API("chnNum: %d, ret: %p", (int)chnNum, ret);



    if (ret == NULL) {
        rc = SXM_E_FAULT;
    } else if (service == NULL) {
        rc = SXM_E_STATE;
    } else if (chnNum > WB_CH_MAX) {
        rc = SXM_E_INVAL;
    } else {

        /* Is the radioID SID0 requested ? */
        if (chnNum == 0) {
            wbmd_ch_insert_chn_zero(ret);
            
        } else {

            LOCK(service->service_mutex);
            GET_TABLE_TO_EXTACT(pChTabCurrExtract);

            if (((chTabCurrState(service) == SXM_WBMD_TABLE_STATE_NOT_AVAIL) && (chTabNextState(service) == SXM_WBMD_TABLE_STATE_NOT_AVAIL)) || 
                (pChTabCurrExtract == NULL)) {
                
                rc = SXM_E_NOENT;
                
            } else {

                /* get sid value for specified channel */
                for (i = 0; i <= SXI_SP_MAX_SID; i++) {
                    if (pChTabCurrExtract->chn[i].chnNum == chnNum) {
                        break;
                    }
                }
                /* was sid found and it is not reserved */
                if ((i <= SXI_SP_MAX_SID) && !IS_WBSID_RESERVED(i)) {
                    *ret = pChTabCurrExtract->chn[i];
                } else {
                    rc = SXM_E_NOENT;
                }
            }
            UNLOCK(service->service_mutex);
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extracts sid value for channel number.
 *
 * This function handles extraction of sid value for specified channel.
 *
 * \param[in]  ch   Provided by the OEM developer for which sid value is requested.
 * \param[out] ret  Provided by the OEM developer as free space to copy sid value.
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_INVAL  User-provided parameter out of range.
 * \retval SXM_E_NOENT  No entry for specified sid.
 *
 ********************************************************************************/
INT32 sxm_wbmd_ch_entry_extract_sid_value(UINT16 chnNum, UINT16 *ret) {
    SXMResultCode rc = SXM_E_OK;
    UINT16 i;

    LOCK(apimutex);

    ENTER_API("chnNum: %d, ret: %p", (int)chnNum, ret);


    if (ret == NULL) {
        rc = SXM_E_FAULT;
    } else if (service == NULL) {
        rc = SXM_E_STATE;
    } else if (chnNum > WB_CH_MAX) {
        rc = SXM_E_INVAL;
    } else {

        if(chnNum == 0) {
            *ret = 0;
        
        } else {

            LOCK(service->service_mutex);
            GET_TABLE_TO_EXTACT(pChTabCurrExtract);

            if (((chTabCurrState(service) == SXM_WBMD_TABLE_STATE_NOT_AVAIL) && (chTabNextState(service) == SXM_WBMD_TABLE_STATE_NOT_AVAIL)) || 
                (pChTabCurrExtract == NULL)) {
                     
                rc = SXM_E_NOENT;

            } else {
            
                /* get sid value for specified channel */
                for (i = 0; i <= SXI_SP_MAX_SID; i++) {
                    if (pChTabCurrExtract->chn[i].chnNum == chnNum) {
                        break;
                    }
                }
                /* was sid found and it is not reserved */
                if ((i <= SXI_SP_MAX_SID) && !IS_WBSID_EXCLUDED_SID0_RESERVED(i)) {
                    *ret = pChTabCurrExtract->chn[i].sid;
                } else {
                    rc = SXM_E_NOENT;
                }
            }
            UNLOCK(service->service_mutex);
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extracts channel lineup for only channel list
 *
 * This function handles extraction all channels in a given channel list.
 *
 * \param[in]  chListNum  number of channel in the list
 * \param[in] pChList  a list of chanel number
 *
 * \param[out] ret  Provided by the OEM developer as free space to copy complete channel lineup into.
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_INVAL  invalid input parameter.
 *
 ********************************************************************************/
INT32 sxm_wbmd_ch_entry_chlist_extract(UINT16 chListNum, UINT16 *pChList, SXM_WBMD_CHANNEL_ENTRY *ret) {

    int rc = SXM_E_OK;
    UINT16 sid, chnNum, chn_index;

    LOCK(apimutex);

    ENTER_API("chListNum: %d, pChList: %p, ret: %p", (int)chListNum, pChList, ret);


    if (ret == NULL) {
        rc = SXM_E_FAULT;
    } else if (pChList == NULL) {
        rc = SXM_E_FAULT;
    } else if (chListNum > (SXI_SP_MAX_SID + 1)) {
        rc = SXM_E_INVAL;
    } else if (service == NULL) {
        rc = SXM_E_STATE;
    } else {
        LOCK(service->service_mutex);

        GET_TABLE_TO_EXTACT(pChTabCurrExtract);

       if (((chTabCurrState(service) == SXM_WBMD_TABLE_STATE_NOT_AVAIL) && (chTabNextState(service) == SXM_WBMD_TABLE_STATE_NOT_AVAIL)) || 
                (pChTabCurrExtract == NULL)) {

            for (chn_index = 0; chn_index < chListNum; chn_index++) {

                chnNum = *(pChList + chn_index);

                if (chnNum == 0) {
                    wbmd_ch_insert_chn_zero(ret);
                } else {
                    memset(ret, 0, sizeof(SXM_WBMD_CHANNEL_ENTRY));
                }

               ret = ret + 1;
            }
            
        } else {
        
            for (chn_index = 0; chn_index < chListNum; chn_index++) {

                chnNum = *(pChList + chn_index);

                if (chnNum == 0) {

                    wbmd_ch_insert_chn_zero(ret);
                } else if (chnNum <= WB_CH_MAX) {

                    /* search for the sid */
                    for (sid = 1; sid <= SXI_SP_MAX_SID; sid++) {
                        if ((pChTabCurrExtract->chn[sid].valid) && (pChTabCurrExtract->chn[sid].chnNum == chnNum)) {
                            *ret = pChTabCurrExtract->chn[sid];
                            break;
                        }
                    }

                    /* channel number not found */
                    if (sid >= SXI_SP_MAX_SID) {
                        memset(ret, 0, sizeof(SXM_WBMD_CHANNEL_ENTRY));
                    }

                } else {
                    memset(ret, 0, sizeof(SXM_WBMD_CHANNEL_ENTRY));

                }

                ret = ret + 1;

            }
        }

        UNLOCK(service->service_mutex);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Gets the WBMD channel version object
 *
 * This function returns the channel table version
 *
 *
 * \param[out] ret      channel version object
 *
 * \retval SXM_E_OK     Operation completed successfully.
 * \retval SXM_E_FAULT  NULL parameter passed to the function.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_wbmd_ch_ver_extract(SXM_WBMD_VER_CH *ret) {

    SXMResultCode rc;

    LOCK(apimutex);

    ENTER_API("ret: %p", ret);

    /* Is the service running ? */
    if (service == NULL) {
        /* service not running */
        rc = SXM_E_STATE;

        /* Is the output or return pointer non-NULL */
    } else if (ret == NULL) {
        /* no where to put the requested information */
        rc = SXM_E_FAULT;

    } else {

        /* protect shared memory */
        LOCK(service->service_mutex);

        if ((chTabCurrVer(service) == SXM_WBMD_INVALID_CURR_VER) &&
            (chTabCurrState(service) != SXM_WBMD_TABLE_STATE_AVAIL)) {
            /* No channel tables was received before.
             * Get the currently collecting channel table state and version numbers */
            ret->chTabState = (UINT8)chTabNextState(service);
            ret->chTabVer = (UINT16)chTabNextVer(service);
        } else {
            /* get the already collected channel table state and version numbers */
            ret->chTabState = (UINT8)chTabCurrState(service);
            ret->chTabVer = (UINT16)chTabCurrVer(service);
        }

        /* protect shared memory */
        UNLOCK(service->service_mutex);
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Gets the WBMD extended channel version object
 *
 * This function returns the extended channel table version
 *
 *
 * \param[out] ret      channel version object
 *
 * \retval SXM_E_OK     Operation completed successfully.
 * \retval SXM_E_FAULT  NULL parameter passed to the function.
 *
 ********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
#if SXM_USE_NVM_EXT_CH_TABLE
SXESDK_API INT32 sxm_wbmd_ext_ch_ver_extract(SXM_WBMD_VER_EXT_CH *ret) {
    SXMResultCode rc;

    LOCK(apimutex);

    ENTER_API("ret: %p", ret);

    /* Is the service running ? */
    if ((service == NULL) || (sxm_wbmd_get_ext_control() == SXM_SDK_DECODE_SAT_TABLES_ONLY)) {
        /* service not running */
        rc = SXM_E_STATE;

        /* Is the output or return pointer non-NULL */
    } else if (ret == NULL) {
        /* no where to put the requested information */
        rc = SXM_E_FAULT;

    } else {

        /* protect shared memory */
        LOCK(service->service_mutex);

        if ((extChTabCurrVer(service) == SXM_WBMD_INVALID_CURR_VER) &&
            (extChTabCurrState(service) != SXM_WBMD_TABLE_STATE_AVAIL)) {
            /* No extended channel tables was received before.
            * Get the currently collecting channel table state and version numbers */
            ret->extChTabState = (UINT8)extChTabNextState(service);
            ret->extChTabVer = (UINT16)extChTabNextVer(service);
        } else {
            /* get the already collected channel table state and version numbers */
            ret->extChTabState = (UINT8)extChTabCurrState(service);
            ret->extChTabVer = (UINT16)extChTabCurrVer(service);
        }

        /* protect shared memory */
        UNLOCK(service->service_mutex);
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

#else
SXESDK_API INT32 sxm_wbmd_ext_ch_ver_extract(SXM_WBMD_VER_EXT_CH *ret) {
    SXMResultCode rc;

    LOCK(apimutex);

    ENTER_API("ret: %p", ret);

    /* Is the service running ? */
    if ((service == NULL) || (sxm_wbmd_get_ext_control() == SXM_SDK_DECODE_SAT_TABLES_ONLY)) {
        /* service not running */
        rc = SXM_E_STATE;

        /* Is the output or return pointer non-NULL */
    } else if (ret == NULL) {
        /* no where to put the requested information */
        rc = SXM_E_FAULT;

    } else {

        /* protect shared memory */
        LOCK(service->service_mutex);

        /* get current ext ch table info */
        ret->extChTabState = (UINT8)extChTabCurrState(service);
        ret->extChTabVer = (UINT16)extChTabCurrVer(service);

        /* protect shared memory */
        UNLOCK(service->service_mutex);
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}
#endif
#endif

/*****************************************************************************//**
 *
 * \brief Sets debugging level
 *
 * This function can be used to aid in debugging by setting the desired debug level
 * for the service. This will enable Trace information.
 *
 * \param[in] debugLevel    Level of debugging desired.
 *
 * \retval SXM_E_OK     The debug level has been changed.
 * \retval SXM_E_STATE  Service is not running.
 *
 ********************************************************************************/
INT32 sxm_wbmd_ch_set_debug(INT32 debugLevel) {
    SXMResultCode rc;

    LOCK(apimutex);

    if (service == NULL) {
        rc = SXM_E_STATE;
    } else {
        service->ds.debug_level = (uint)debugLevel;
        DEBUG_API("debugLevel=%d", debugLevel);
        rc = SXM_E_OK;
    }

    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Gets debugging level
 *
 * This function reports the debug level for the service, if it has been set.
 *
 * \param[out] pDebugLevel  Caller-provided pointer for the returned debug level.
 *
 * \retval SXM_E_OK     Debug Level found.
 * \retval SXM_E_STATE  Service is not running.
 * \retval SXM_E_FAULT  Caller-provided pointer is NULL.
 *
 ********************************************************************************/
INT32 sxm_wbmd_ch_get_debug(INT32 *pDebugLevel) {
    SXMResultCode rc;

    LOCK(apimutex);
    ENTER_API("pDebugLevel: %p", pDebugLevel);

    if (service == NULL) {
        rc = SXM_E_STATE;
    } else if (pDebugLevel == NULL) {
        rc = SXM_E_FAULT;
    } else {
        *pDebugLevel = (INT32)service->ds.debug_level;
        DEBUG_API("debugLevel: %d", *pDebugLevel);
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 * The routine flushes any cached cat service data required to be persisted over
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
static INT32 wbmd_ch_save_data(SXMIOStat *pStat, void *pArg) {
    INT32 rc = SXM_E_STATE;
    WbmdChServiceType *pService = (WbmdChServiceType*)pArg;

    ENTER_API("pStat: %p, pArg: %p", pStat, pArg);

    /* service state check */
    if (pService != NULL) {
        LOCK(pService->service_mutex);
        rc = sxm_wbmd_ch_cfile_commit(pService, pStat);
        UNLOCK(pService->service_mutex);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

#endif
