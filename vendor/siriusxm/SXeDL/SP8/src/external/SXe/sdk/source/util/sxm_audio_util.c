/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_audio_util.c
 * \author Eugene Lopatukhin
 * \date 6/23/2017
 * \brief Helpful audio functions which can be used for both Gen7.5 and Gen8.
 *
 * \page audio_util_page
 *
 * \section audio_util_intro Introduction
 *
 * Audio utility functions which can be common to both Gen7.5 and Gen8.
 *
 *******************************************************************************/
#include <sxm_build.h>
#include "sxm_audio_util_internal.h"
#include "sxm_noname_internal.h"
#if (SXM_USE_GEN8)
#include <sxm_audio8.h>
#include <sxi8/sxm_sxi8_internal.h>
#include <wbmd/sxm_wbmd_internal.h>
#include <wbmd/sxm_wbmd_ch_internal.h>
#else
#include "sxm_audio.h"
#include <sxi/sxm_sxi_internal.h>
#if SXM_USE_WBMD
#include <wbmd/sxm_wbmd_internal.h>
#endif
#endif

 /* Private data */
static SXMAudioLockObject lockSkipInfo;
static SXMAudioLockObjectInternal lockSkipInfoInternal;

static SXMMutex_t dataMutex = SXM_PAL_MUTEX_INITIALIZER;

/* Helper functions */

static BOOL sxm_audio_util_is_skipped_content_allowed(UINT16 sid, UINT8 overRides);
static BOOL sxm_audio_util_is_locked_content_allowed(UINT16 sid, UINT8 overRides);
#if (SXM_USE_GEN8)
static BOOL sxm_audio_util_is_sid_in_map_subscribed(UINT16 sid, UINT8 *pSidMap);
#endif
static BOOL sxm_audio_util_is_sid_in_map_lock_skip(UINT16 sid, UINT8 *pSidMap);

/*******************************************************************************
*
* Function    :  sxm_audio_util_init
*
* Description :  This function initializes audio utilities module.
*
* Parameters  :  None
*
* Returns     :  None
********************************************************************************/
SXESDK_INTERNAL_API void sxm_audio_util_init(void) {
    LOCK(dataMutex);
    memset(&lockSkipInfo, 0, sizeof(SXMAudioLockObject));
    memset(&lockSkipInfoInternal, 0, sizeof(lockSkipInfoInternal));
    UNLOCK(dataMutex);
}

/*********************************************************************//**
 *
 * This function sets lock/skip object with data provided.
 *
 * \param[in] set        Pointer to Lock and skip information which gets set.
 *
 * \retval  SXM_E_OK     Operation completed successfully.
 * \retval  SXM_E_STATE  Operation failed NULL pointer containing lock/skip data.
 *
 ************************************************************************/
SXESDK_INTERNAL_API INT32 sxm_audio_util_set_channel_lock_attributes(const SXMAudioLockObject *set) {
    INT32 rc = SXM_E_OK;

    LOCK(dataMutex);

    /* validate pointer not NULL */
    if (set == NULL) {
        rc = SXM_E_FAULT;
    } else {

        lockSkipInfo = *set;

        /* channel 0 and 1 are reserved so always keep lock and skip bits cleared on those channels  */
        /* channel 0 and 1 can never be skipped or locked. In legacy 7.5 module ignored chan 0 and 1 */
        lockSkipInfo.locked[sizeof(lockSkipInfo.locked) / sizeof(lockSkipInfo.locked[0]) - 1] &= 0xfffffffc;
        lockSkipInfo.skipped[sizeof(lockSkipInfo.skipped) / sizeof(lockSkipInfo.skipped[0]) - 1] &= 0xfffffffc;

        /* build internal map (endianness removed)*/
        sxm_encode_int_array_into_byte_array(lockSkipInfoInternal.locked, lockSkipInfo.locked, sizeof(lockSkipInfoInternal.locked));
        sxm_encode_int_array_into_byte_array(lockSkipInfoInternal.skipped, lockSkipInfo.skipped, sizeof(lockSkipInfoInternal.skipped));
    }

    UNLOCK(dataMutex);

    return rc;
}

/*********************************************************************//**
 *
 * This function gets lock/skip object .
 *
 * \param[in] get        Pointer which gets populated with lock and skip information.
 *
 * \retval  SXM_E_OK     Operation completed successfully.
 * \retval  SXM_E_STATE  Operation failed service not started.
 * \retval  SXM_E_STATE  Operation failed NULL pointer containing lock/skip data.
 *
 ************************************************************************/
SXESDK_INTERNAL_API INT32 sxm_audio_util_get_channel_lock_attributes(SXMAudioLockObject *get) {
    INT32 rc;

    /* validate pointer not NULL */
    if (get == NULL) {
        rc = SXM_E_FAULT;
    } else {
        LOCK(dataMutex);
        *get = lockSkipInfo;
        rc = SXM_E_OK;
        UNLOCK(dataMutex);
    }

    return rc;
}

#if (SXM_USE_GEN8)
/*********************************************************************//**
 *
 * This function gets lock attributes change map.
 *
 * \param[in] newLockMap        new lock map.
 * \param[in] lockChangedMap    change map.
 *
 * \retval  NONE
 ************************************************************************/
SXESDK_INTERNAL_API void sxm_audio_util_get_lock_change_map(UINT32 *newLockMap, UINT8 *lockChangedMap) {
    size_t i;
    UINT8 newLockedNoEndianess[CHAN_MAP_BYTES];

    LOCK(dataMutex);

    /* remove endianness*/
    sxm_encode_int_array_into_byte_array(newLockedNoEndianess, newLockMap, sizeof(newLockedNoEndianess));

    /* mark changes for locked channels */
    for (i = 0; i < sizeof(newLockedNoEndianess); i++) {
        lockChangedMap[i] = lockSkipInfoInternal.locked[i] ^ newLockedNoEndianess[i];
    }

    UNLOCK(dataMutex);
}


/*********************************************************************//**
 *
 * This function gets the CAP FW Op state from the Sub Status Dispatch.
 *
 * \param[out] ret        pointer to user-provided memory to store the state.
 *                        TRUE = CAPFWOp bit is set (CAP inoperable)
 *                        FALSE = CAPFWOp bit is clear (CAP operable)
 *
 * \retval  SXM_E_OK      CAPFWOp read successfully
 * \retval SXM_E_STATE    SXI service not running
 * \retval SXM_E_NOENT    Could not read CAPFWOp
 *
 ************************************************************************/
SXESDK_INTERNAL_API INT32 sxm_audio_get_capfwop(uint *ret) {
    SXMModCapFwOpStatus capFwOpStatus;
    INT32 rc = SXM_E_OK;

    *ret = SXM_CAPFW_OPERABLE;
    rc = sxm_sxi_extract_mod_capfwop_status(&capFwOpStatus);
    if (rc == SXM_E_OK) {
        if (capFwOpStatus.modCapFwOpStatus == MOD_CAPFW_INOPERABLE) {
            *ret = SXM_CAPFW_INOPERABLE;
        }
    }

    return rc;
}

/*********************************************************************//**
 *
 * This function indicates if the CAP FW Op state is Inoperable.
 *
 * \retval  TRUE          CAPFWOp state is Inoperable
 * \retval  FALSE         CAPFWOp state is operable or unable to read the state
 *
 * Note: If unable to read the CAPFWOp value then it is assumed the 
 *       value is SXM_CAPFW_OPERABLE and a value of FALSE is returned.
 *
 ************************************************************************/
SXESDK_INTERNAL_API BOOL sxm_audio_is_capfwop_bad(void) {
    UINT32 capStatus;
    BOOL rc = FALSE;

    /* get the CAPFWOp value, if unable to read this function will provide the value SXM_CAPFW_OPERABLE */
    sxm_audio_get_capfwop(&capStatus);
    if (capStatus == SXM_CAPFW_INOPERABLE) {
        rc = TRUE;
    }
    return rc;
}
 
/*********************************************************************//**
 *
 * This function gets skip attributes change map.
 *
 * \param[in] newSkipMap        new skip map.
 * \param[in] skipChangedMap    change map.
 *
 * \retval  NONE
 ************************************************************************/
SXESDK_INTERNAL_API void sxm_audio_util_get_skip_change_map(UINT32 *newSkipMap, UINT8 *skipChangedMap) {
    size_t i;
    UINT8 newSkippedNoEndianess[CHAN_MAP_BYTES];

    LOCK(dataMutex);

    /* remove endianness*/
    sxm_encode_int_array_into_byte_array(newSkippedNoEndianess, newSkipMap, sizeof(newSkippedNoEndianess));

    /* mark changes for locked channels */
    for (i = 0; i < sizeof(newSkippedNoEndianess); i++) {
        skipChangedMap[i] = lockSkipInfoInternal.skipped[i] ^ newSkippedNoEndianess[i];
    }

    UNLOCK(dataMutex);
}

/*******************************************************************************
*
* Function     : sxm_audio_is_channel_ok_to_browse_sid
*
* Description : This function determines if channel is ok to browse based on channel attributes and overrides.
*
* Parameters  :  sid - sid for channel
*             :  overrides - overrides for channel
*
* Returns     : TRUE if channel is OK to browse and FALSE otherwise
*******************************************************************************/
SXESDK_INTERNAL_API BOOL sxm_audio_is_channel_ok_to_browse_sid(UINT16 sid, UINT8 overrides) {
    BOOL rc = FALSE;
    SXMModuleChannelStatusDispatch chStatus;

    /* case of channel table not decoded allow sid 1 to go through */
    if (sid == 1) {
        rc = TRUE;
    } else {
        if ((sid != 0) &&
            (sxm_sxi8_channel_status_dispatch_extract(&chStatus) == SXM_E_OK) &&
            (sxm_audio_util_is_sid_operation_ok(sid, (UINT8 *)chStatus.chAvailMap, overrides, FALSE, NULL) == SXM_E_OK)) {

            rc = TRUE;
        }
    }

    return rc;
}

/*******************************************************************************
*
* Function     : sxm_audio_is_channel_ok_to_browse_ch
*
* Description : This function determines if channel is ok to browse based on channel attributes and overrides.
*
* Parameters  :  sid - sid for channel
*             :  overrides - overrides for channel
*
* Returns     : TRUE if channel is OK to browse and FALSE otherwise
*******************************************************************************/
SXESDK_INTERNAL_API BOOL sxm_audio_is_channel_ok_to_browse_ch(UINT16 ch, UINT8 overrides, UINT16 *pSid) {
    BOOL rc = FALSE;
    SXMModuleChannelStatusDispatch chStatus;

    /* case of channel table not decoded allow ch 1 to go through */
    if (ch == 1) {
        rc = TRUE;
        *pSid = 1;
    } else {
        if ((ch != 0) &&
            (sxm_sxi8_channel_status_dispatch_extract(&chStatus) == SXM_E_OK) &&
            (sxm_audio_util_is_ch_operation_ok(ch, (UINT8 *)chStatus.chAvailMap, overrides, pSid, FALSE, NULL) == SXM_E_OK)) {
            rc = TRUE;
        }
    }

    return rc;
}

/*******************************************************************************//**
*
* \brief Routine which provides sid number to tune based on tuning parameters.
*
* \param[in] refChOrSid        Reference channel or sid for which tuning operation is requested.
* \param[in] pSidToTune        Pointed to sid requested and will be populated if one is available. If sid is available TRUE is returned.
* \param[in] sidFlag           If TRUE refChOrSid  contains sid value, if FALSE refChOrSid contains channel value.
* \param[in] dirUpFlag         If TRUE tuning direction is up from reference channel or sid, if FALSE direction is down.
* \param[in] chAttribCount     Count of channel attributes in array pointed to by pChAttrib
* \param[in] pChAttrib         Array of channel attributes.
*
* \return TRUE sid to tune is available, FALSE sid was not found.
*
*******************************************************************************/
SXESDK_INTERNAL_API BOOL sxm_get_sid_to_tune(UINT16 refChOrSid, UINT16 *pSidToTune, BOOL sidFlag, BOOL dirUpFlag, UINT16 chAttribCount, SXM_WBMD_CHANNEL_ATTR *pChAttrib) {
    uint i;
    BOOL rc = FALSE;

    if (chAttribCount != 0) {
        if (sidFlag) {
            /* going by sid */
            for (i = 0; i < chAttribCount; i++) {
                if (pChAttrib->id[i].sid == refChOrSid) {
                    break;
                }
            }
            if (i != chAttribCount) {
                if (dirUpFlag) {
                    if (++i == chAttribCount) {
                        i = 0;
                    }
                } else {
                    (i == 0) ? (i = chAttribCount - 1U) : (i--);
                }
                /* set up sid */
                *pSidToTune = pChAttrib->id[i].sid;
                rc = TRUE;
            }
        } else {
            /* going by channel # */
            for (i = 0; i < chAttribCount; i++) {
                if (pChAttrib->id[i].chnNum == refChOrSid) {
                    break;
                }
            }
            if (i != chAttribCount) {
                if (dirUpFlag) {
                    if (++i == chAttribCount) {
                        i = 0;
                    }
                } else {
                    (i == 0) ? (i = chAttribCount - 1U) : (i--);
                }
                /* set up sid */
                *pSidToTune = pChAttrib->id[i].sid;
                rc = TRUE;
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
SXESDK_INTERNAL_API int sxm_audio_build_time_object(SXMTime *pTime) {

    INT32 rc;
    SXMModuleTimeDispatch moduleTimeDispatch;

    /* initialize the time object */
    memset(pTime, 0, sizeof(SXMTime));

    /* extract SXMTime - data from the time dispatch message */
    if ((rc = sxm_sxi8_time_dispatch_extract(&moduleTimeDispatch)) == SXM_E_OK) {
        pTime->year = (ushort)(2000 + moduleTimeDispatch.year);
        pTime->mon = moduleTimeDispatch.month;
        pTime->day = moduleTimeDispatch.day;
        pTime->hour = moduleTimeDispatch.hour;
        pTime->min = moduleTimeDispatch.minute;
        pTime->sec = 0;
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
SXESDK_INTERNAL_API int sxm_audio_build_subscription_object(SXMSubscription *pSubscription) {

    INT32 rc = SXM_E_OK;
    SXMModuleSubscriptionStatusDispatch subStatusDispatch;
    SXMModuleConfigResponse modConfigResponse;

    /* initialize the subscription object */
    memset(pSubscription, 0, sizeof(SXMSubscription));

    /* extract - data from module configuration  */
    if (sxm_sxi8_config_response_extract(&modConfigResponse) == SXM_E_OK) {

        /* radio ID  */
        memcpy(pSubscription->idString, modConfigResponse.radioId, SXM_AUDIO_RADIOID_SIZE);
        pSubscription->idString[SXM_AUDIO_RADIOID_SIZE] = 0;

        /* A 36-bit Module identifier reported to the Host for management of (IVSM).
           The LSB is contained in IVSMID[4]. The upper 4 bits of IVSMID[0] are always set to 0. */
        memcpy(pSubscription->ivsm_id, modConfigResponse.ivsmId, SXM_AUDIO_IVSM_ID_SIZE);
    }

    /* extract  data from subscription status */
    if ((rc = sxm_sxi8_subscription_status_dispatch_extract(&subStatusDispatch)) == SXM_E_OK) {

        // VAILD, CAP I/O error, CAP NVM invalid, CAP unbound
        pSubscription->code = subStatusDispatch.status;

        /* NOT SUBSCRIBED, SUBSCRIBED */
        pSubscription->status = subStatusDispatch.subscriptionStatus & SUB_STATUS_MASK;

        /* Subscribed to at least one audio channel  ?*/
        pSubscription->extended_status =
            ((subStatusDispatch.subscriptionStatus & AUDIO_SUB_MASK) >> AUDIO_SUB_SHIFT);
    }

    return rc;
}
#endif

/*********************************************************************//**
 *
 * This function checks if skipped and locked content is allowed for a particular sid
 * with a specified set of overrides applied.
 *
 * \param[in] sid           Service identifier for which check is being made.
 * \param[in] overRides     Overrides to be applied to sid being checked.
 *
 * \retval  TRUE     Content for specific sid are allowed.
 * \retval  FALSE    Content for specific sid are NOT allowed.
 *
************************************************************************/
SXESDK_INTERNAL_API BOOL sxm_audio_util_is_locked_and_skipped_content_allowed(UINT16 sid, UINT8 overRides) {
    BOOL rc;

    rc = (sxm_audio_util_is_locked_content_allowed(sid, overRides) && sxm_audio_util_is_skipped_content_allowed(sid, overRides));

    return rc;
}

/*********************************************************************//**
 *
 * This function checks if locked content is allowed for a particular sid
 * with a specified set of overrides applied.
 *
 * \param[in] sid           Service identifier for which check is being made.
 * \param[in] overRides     Overrides to be applied to sid being checked.
 *
 * \retval  TRUE     Content for specific sid are allowed.
 * \retval  FALSE    Content for specific sid are NOT allowed.
 *
************************************************************************/
static BOOL sxm_audio_util_is_locked_content_allowed(UINT16 sid, UINT8 overRides) {
    BOOL rc = FALSE;

    LOCK(dataMutex);
    if ((overRides & SXI_OVERRIDE_LOCKED_ENABLED) ||
        !(sxm_audio_util_is_sid_in_map_lock_skip(sid, lockSkipInfoInternal.locked))) {
        rc = TRUE;
    }
    UNLOCK(dataMutex);

    return rc;
}

/*********************************************************************//**
 *
 * This function checks if skipped content is allowed for a particular sid
 * with a specified set of overrides applied.
 *
 * \param[in] sid           Service identifier for which check is being made.
 * \param[in] overRides     Overrides to be applied to sid being checked.
 *
 * \retval  TRUE     Content for specific sid are allowed.
 * \retval  FALSE    Content for specific sid are NOT allowed.
 *
 ************************************************************************/
static BOOL sxm_audio_util_is_skipped_content_allowed(UINT16 sid, UINT8 overRides) {
    BOOL rc = FALSE;

    LOCK(dataMutex);
    if ((overRides & SXI_OVERRIDE_SKIPPED_ENABLED) ||
        !(sxm_audio_util_is_sid_in_map_lock_skip(sid, lockSkipInfoInternal.skipped))) {
        rc = TRUE;
    }
    UNLOCK(dataMutex);

    return rc;
}

#if (SXM_USE_GEN8)

/*******************************************************************************
*
* Function    :  sxm_audio_util_did_playback_progress_info_change
*
* Description :  Checks if ir playback progress information has changed
*
* Parameters  :  pPrevDispatch - pointer to previous now playing dispatch
*             :  pNewDispatch  - pointer to new now playing dispatch
*
* Returns     :  TRUE if progress info changed and FALSE otherwise
********************************************************************************/
SXESDK_INTERNAL_API BOOL sxm_audio_util_did_playback_progress_info_change(const SXMModuleNowPlayingDispatch *pPrevDispatch, const SXMModuleNowPlayingDispatch *pNewDispatch) {
    BOOL rc = FALSE;
    if ((pPrevDispatch->durationOfTrack != pNewDispatch->durationOfTrack) ||
        (pPrevDispatch->serviceState != pNewDispatch->serviceState) ||
        (pPrevDispatch->timeBefore != pNewDispatch->timeBefore) ||
        (pPrevDispatch->timeRemaining != pNewDispatch->timeRemaining) ||
        (pPrevDispatch->tracksRemaining != pNewDispatch->tracksRemaining)) {

        rc = TRUE;
    }
    return rc;
}

/*******************************************************************************
*
* Function    :  sxm_audio_util_did_playback_metadata_change
*
* Description :  Checks if ir playback metadata information has changed
*
* Parameters  :  pPrevDispatch - pointer to previous now playing dispatch
*             :  pNewDispatch  - pointer to new now playing dispatch
*
* Returns     :  TRUE if metadata info changed and FALSE otherwise
********************************************************************************/
SXESDK_INTERNAL_API BOOL sxm_audio_util_did_playback_metadata_change(const SXMModuleNowPlayingDispatch *pPrevDispatch, const SXMModuleNowPlayingDispatch *pNewDispatch) {
    BOOL rc = FALSE;

    if ((pPrevDispatch->cutMref != pNewDispatch->cutMref) ||
        (pPrevDispatch->prgMref != pNewDispatch->prgMref) ||
        (pPrevDispatch->segMref != pNewDispatch->segMref)) {

        rc = TRUE;
    }

    return rc;
}

/*****************************************************************************//**
 *
 * \brief This function checks if sid is subscribed. Channels which are
 *        not subscribed but tunable are also considered as subscribed by 
 *        this internal API.
 *
 * 
 *
 * \param[in]  sid          Service identifier for which subscribed is being checked.
 *
 *
 * \retval TRUE if sid is subscribed, FALSE if it is not subscribed or unable to retrieve subscription data
 *         for sid requested.
 *
 ********************************************************************************/
SXESDK_INTERNAL_API BOOL sxm_audio_util_is_sid_subscribed(UINT16 sid) {
    BOOL rc = FALSE;
    SXMModuleChannelStatusDispatch chStatus;

    if (sxm_sxi8_channel_status_dispatch_extract(&chStatus) == SXM_E_OK) {
        if (sxm_audio_util_is_sid_in_map_subscribed(sid, chStatus.chAvailMap) &&
            !sxm_audio_util_is_sid_fta(sid)) {
            rc = TRUE;
        }
    }              

    return rc;
}

/*****************************************************************************//**
 *
 * \brief This function checks if sid is available
 *
 * \param[in] sid   Service identifier for which availability is being checked.
 *
 *
 * \retval TRUE if sid is available, FALSE if it is not.
 *
 ********************************************************************************/
SXESDK_INTERNAL_API BOOL sxm_audio_util_is_sid_available(UINT16 sid) {
    BOOL rc = FALSE;
    SXM_WBMD_CHANNEL_ENTRY ch;

    if (sxm_wbmd_ch_entry_extract_sid(sid, &ch) == SXM_E_OK) {
        rc = TRUE;
    }
    return rc;
}

/*****************************************************************************//**
 *
 * \brief This function checks if sid is Free-to-Air.
 *
 * \param[in] sid Service identifier for which subscribed is being checked.
 *
 *
 * \retval TRUE if sid is Free-To-Air, FALSE if it is not FTA or unable to retrieve
 * subscription data for sid requested.
 *
 ********************************************************************************/
SXESDK_INTERNAL_API BOOL sxm_audio_util_is_sid_fta(UINT16 sid) {
    BOOL rc = FALSE;
    SXMModuleChannelStatusDispatch chStatus;

    if (sxm_sxi8_channel_status_dispatch_extract(&chStatus) == SXM_E_OK) {
        /* Is the channel Free To Air ? */
        if (IS_BIT_SET_IN_MAP(sid, chStatus.chNotSubscribedMap, sizeof(chStatus.chNotSubscribedMap))) {
            rc = TRUE;
        }
    }
    return rc;
}

#else
/*****************************************************************************//**
 *
 * \brief This function checks if sid is subscribed.
 *
 * \param[in]  sid          Service identifier for which subscribed is being checked.
 *
 *
 * \retval TRUE if sid is subscribed, FALSE if it is not subscribed or unable to retrieve subscription data
 *         for sid requested.
 *
 ********************************************************************************/
SXESDK_INTERNAL_API BOOL sxm_audio_util_is_sid_subscribed(UINT16 sid) {
    BOOL rc = FALSE;
    byte attr;
    if (sxm_sxi_extract_channel_attributes(sid, &attr) == SXM_E_OK) {
        /* Is the channel subscribed ? */
        if ((attr & SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED) != SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED) {
            rc = TRUE;
        }
    }
    return rc;
}

/*****************************************************************************//**
 *
 * \brief This function checks if sid is available
 *
 * \param[in] sid   Service identifier for which availability is being checked.
 *
 *
 * \retval TRUE if sid is available, FALSE if it is not.
 *
 ********************************************************************************/
SXESDK_INTERNAL_API BOOL sxm_audio_util_is_sid_available(UINT16 sid) {
    BOOL rc = TRUE;
    byte attr;
    if (sxm_sxi_extract_channel_attributes(sid, &attr) == SXM_E_NOENT) {
        rc = FALSE;
    }
    return rc;
}

/*****************************************************************************//**
 *
 * \brief This function checks if sid is Free-to-Air.
 *
 * \param[in] sid Service identifier for which subscribed is being checked.
 *
 *
 * \retval TRUE if sid is Free-To-Air, FALSE if it is not FTA or unable to retrieve
 * subscription data for sid requested.
 *
 ********************************************************************************/
SXESDK_INTERNAL_API BOOL sxm_audio_util_is_sid_fta(UINT16 sid) {
    BOOL rc = FALSE;
    byte attr;
    if (sxm_sxi_extract_channel_attributes(sid, &attr) == SXM_E_OK) {
        /* Is the channel Free To Air ? */
        if ((attr & SXI_CHAN_ATTRIBUTE_FREE_TO_AIR) == SXI_CHAN_ATTRIBUTE_FREE_TO_AIR) {
            rc = TRUE;
        }
    }
    return rc;
}

#endif

/*****************************************************************************//**
 *
 * \brief This function checks if sid is locked.

 *
 * \param[in]  sid          Service identifier for which locked attribute is being checked.
 *
 *
 * \retval TRUE if sid is locked, FALSE if it is not locked.
 *
 ********************************************************************************/
SXESDK_INTERNAL_API BOOL sxm_audio_util_is_sid_locked(UINT16 sid) {
    BOOL rc;
    LOCK(dataMutex);
    rc = sxm_audio_util_is_sid_in_map_lock_skip(sid, lockSkipInfoInternal.locked);
    UNLOCK(dataMutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief This function checks if sid is skipped.

 *
 * \param[in]  sid          Service identifier for which skipped attribute is being checked.
 *
 *
 * \retval TRUE if sid is skipped, FALSE if it is not skipped.
 *
 ********************************************************************************/
SXESDK_INTERNAL_API BOOL sxm_audio_util_is_sid_skipped(UINT16 sid) {
    BOOL rc;
    LOCK(dataMutex);
    rc = sxm_audio_util_is_sid_in_map_lock_skip(sid, lockSkipInfoInternal.skipped);
    UNLOCK(dataMutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief This function is used to check if sid is in provided lock/skip sid map.
 *
 * \param[in]  sid                      Service identifier for which sid map is checked.
 * \param[in]  pSidMap                  Pointed to sid map against which sid is being checked.
 *
 *
 * \retval TRUE if sid is in the map, FALSE otherwise.
 *
 ********************************************************************************/
static BOOL sxm_audio_util_is_sid_in_map_lock_skip(UINT16 sid, UINT8 *pSidMap) {

    UINT32 byteToCheck;
    INT32 bitShiftCount;
    BOOL rc = TRUE;

    byteToCheck = (UINT32)((CHAN_MAP_BYTES - 1) - ((sid / 32) * 4) - ((sid % 32) / 8));
    bitShiftCount = sid % 8;

    if (!ISBITSET(pSidMap[byteToCheck], bitShiftCount)) {
        rc = FALSE;
    }

    return rc;
}

#if (SXM_USE_GEN8)
/*****************************************************************************//**
*
* \brief This function is used to check if sid is in provided subscribed sid map.
*
* \param[in]  sid                      Service identifier for which sid map is checked.
* \param[in]  pSidMap                  Pointed to sid map against which sid is being checked.
*
*
* \retval TRUE if sid is in the map, FALSE otherwise.
*
********************************************************************************/
static BOOL sxm_audio_util_is_sid_in_map_subscribed(UINT16 sid, UINT8 *pSidMap) {

    UINT32 byteToCheck;
    INT32 bitShiftCount;
    BOOL rc = TRUE;

    byteToCheck = sid / 8;
    byteToCheck = (CHAN_MAP_BYTES - 1) - byteToCheck;
    bitShiftCount = sid % 8;

    if (!ISBITSET(pSidMap[byteToCheck], bitShiftCount)) {
        rc = FALSE;
    }

    return rc;
}
#endif

/* used to remove endianess as well as make data usable for functions which use byte array maps */
SXESDK_INTERNAL_API void sxm_encode_int_array_into_byte_array(UINT8 *pByteMap, UINT32 *pIntMap, UINT8 mapBytes) {
    uint i;
    for (i = 0; i < mapBytes / sizeof(UINT32); i++) {
        pByteMap[i * sizeof(UINT32) + 0] = (UINT8)((pIntMap[i] >> 24) & 0xFF);
        pByteMap[i * sizeof(UINT32) + 1] = (UINT8)((pIntMap[i] >> 16) & 0xFF);
        pByteMap[i * sizeof(UINT32) + 2] = (UINT8)((pIntMap[i] >> 8) & 0xFF);
        pByteMap[i * sizeof(UINT32) + 3] = (UINT8)((pIntMap[i] >> 0) & 0xFF);
    }
}

/* used to encode byte array map into int array map */
SXESDK_INTERNAL_API void sxm_encode_byte_array_into_int_array(UINT8 *pByteMap, UINT32 *pIntMap, UINT8 mapBytes) {
    uint i;
    for (i = 0; i < mapBytes / sizeof(UINT32); i++) {
        pIntMap[i] = ((uint)(pByteMap[i * sizeof(UINT32) + 0] << 24) & 0xff000000) |
            ((uint)(pByteMap[i * sizeof(UINT32) + 1] << 16) & 0x00ff0000) |
            ((uint)(pByteMap[i * sizeof(UINT32) + 2] << 8) & 0x0000ff00) |
            ((uint)(pByteMap[i * sizeof(UINT32) + 3] << 0) & 0x000000ff);
    }
}

#if (SXM_USE_WBMD && SXM_USE_GEN8)
/*****************************************************************************//**
 *
 * \brief This function checks is sid can be tuned to or sid can be browsed based on input parameters.
 *
 * \param[in]  sid                    Sid being checked
 *
 *
 * \param[in]  pSidMap                The pSidMap is input parameter and it is a bitfield array with one bit position assigned to
 *                                    each SID. A '1' in a SID bit position will indicate the SID for that bit position should be
 *                                    included in the returned channel lineup and a '0' will indicate the SID for that bit position
 *                                    should NOT be included in the returned channel lineup. For example, if bit 2 is set to 1 and
 *                                    if SID 2 is available, then SID2 is included in the returned channel lineup.
 *                                    The bitfield array size in byte is [(N + 1)/8] where is N is the maximum SID number.
 *                                    For GEN7 Sirius XM module the maximum SID number is 383. The bitfield array size for
 *                                    GEN7 Sirius XM module is (383 + 1)/8 which equals 49. If the pSidMap pointer is set to NULL,
 *                                    then it is the same as inputting a bitfield array will all bits to 1.
 *
 * \param [in]  overRides             The overRides parameter is an input parameter and it is used to select mature/XL channels.
 *                                    If the overRide is set to SXI_OVERRIDE_MATURE_ENABLED, then the mature/XL channels
 *                                    are added to the returned channel lineup.  If the override is NOT set to
 *                                    SXI_OVERRIDE_MATURE_ENABLED, then the mature/XL channels are NOT added to
 *                                    the outputted channel lineup.  Same filtering also applies to LOCKED/SKIPPED channels as described above.
 * \param [in]  doingTuneFlag         If true checking for tuning if false checking for browsing.
 *
 * \param [in]  pFailReason           Pointer if not NULL gets populated with reason when return is SXM_E_NOENT
 *
 * \retval SXM_E_OK     Sid tunable.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_NOENT  Sid not tunable
 ********************************************************************************/
SXESDK_INTERNAL_API INT32 sxm_audio_util_is_sid_operation_ok(UINT16 sid,
                                                             UINT8 *pSidMap,
                                                             UINT8 overRides,
                                                             BOOL doingTuneFlag,
                                                             CHANNEL_OP_NOT_OK_REASON *pOpNotOkReason) {
    SXMResultCode rc = SXM_E_OK;
    SXM_WBMD_CHANNEL_ENTRY ch;

    if (pSidMap == NULL) {
        rc = SXM_E_FAULT;
    } else if ((sid > SXI_SP_MAX_SID || IS_WBSID_RESERVED(sid))) {
        rc = SXM_E_INVAL;
    } else {

        /* if doing tune and no channel table decoded yet and channel subscribed */
        /* allow tune (corner fresh out of the box case can tune audio channel with no ch table) */
        if (doingTuneFlag &&
            !sxm_wbmd_ch_is_complete_channel_table_available() &&
            sxm_audio_util_is_sid_in_map_subscribed(sid, pSidMap)) {
            // ok to tune! 
        } else {
            /* get channel info */
            if (sxm_wbmd_ch_entry_extract_sid(sid, &ch) == SXM_E_OK) {
                if (ch.sid != 0) {
                    if (sxm_audio_util_is_sid_in_map_subscribed(sid, pSidMap)) {
                        if ((overRides & SXI_OVERRIDE_MATURE_ENABLED) || (!(ISBITSET(ch.valid, SXM_CH_XL_VALID))) || (!(ch.xL))) {

                            if (doingTuneFlag) {
                                /* checking for tune */
                                if (!sxm_audio_util_is_locked_content_allowed(sid, overRides)) {
                                    rc = SXM_E_NOENT;
                                    if (pOpNotOkReason) {
                                        *pOpNotOkReason = CHAN_LOCKED;
                                    }
                                }
                            } else {
                                if (!sxm_audio_util_is_locked_content_allowed(sid, overRides)) {
                                    rc = SXM_E_NOENT;
                                    if (pOpNotOkReason) {
                                        *pOpNotOkReason = CHAN_LOCKED;
                                    }
                                } else if (!sxm_audio_util_is_skipped_content_allowed(sid, overRides)) {
                                    rc = SXM_E_NOENT;
                                    if (pOpNotOkReason) {
                                        *pOpNotOkReason = CHAN_SKIPPED;
                                    }
                                }
                            }
                        } else {
                            rc = SXM_E_NOENT;
                            if (pOpNotOkReason) {
                                *pOpNotOkReason = CHAN_MATURE;
                            }
                        }
                    } else {
                        rc = SXM_E_NOENT;
                        if (pOpNotOkReason) {
                            *pOpNotOkReason = CHAN_UNSUB;
                        }
                    }
                } else {
                    rc = SXM_E_NOENT;
                    if (pOpNotOkReason) {
                        *pOpNotOkReason = CHAN_UNAVAIL;
                    }
                }
            } else {
                rc = SXM_E_NOENT;
                if (pOpNotOkReason) {
                    *pOpNotOkReason = CHAN_UNAVAIL;
                }
            }
        }
    }
    return rc;
}

/*****************************************************************************//**
 *
 * \brief This function checks is channel can be tuned to or browsed based on input parameters.
 *
 * \param[in]  ch                     channel being checked
 *
 *
 * \param[in]  pSidMap                The pSidMap is input parameter and it is a bitfield array with one bit position assigned to
 *                                    each SID. A '1' in a SID bit position will indicate the SID for that bit position should be
 *                                    included in the returned channel lineup and a '0' will indicate the SID for that bit position
 *                                    should NOT be included in the returned channel lineup. For example, if bit 2 is set to 1 and
 *                                    if SID 2 is available, then SID2 is included in the returned channel lineup.
 *                                    The bitfield array size in byte is [(N + 1)/8] where is N is the maximum SID number.
 *                                    For GEN7 Sirius XM module the maximum SID number is 383. The bitfield array size for
 *                                    GEN7 Sirius XM module is (383 + 1)/8 which equals 49. If the pSidMap pointer is set to NULL,
 *                                    then it is the same as inputting a bitfield array will all bits to 1.
 *
 * \param [in]  overRides             The overRides parameter is an input parameter and it is used to select mature/XL channels.
 *                                    If the overRide is set to SXI_OVERRIDE_MATURE_ENABLED, then the mature/XL channels
 *                                    are added to the returned channel lineup.  If the override is NOT set to
 *                                    SXI_OVERRIDE_MATURE_ENABLED, then the mature/XL channels are NOT added to
 *                                    the outputted channel lineup. Same filtering also applies to LOCKED/SKIPPED channels as described above.
 *
 * \param [in]  doingTuneFlag         If true checking for tuning if false checking for browsing.
 *
 * \param [in]  pFailReason           Pointer if not NULL gets populated with reason when return is SXM_E_NOENT
 *
 * \retval SXM_E_OK     Channel tunable.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_NOENT  Channel not tunable
 ********************************************************************************/
SXESDK_INTERNAL_API INT32 sxm_audio_util_is_ch_operation_ok(UINT16 ch,
                                                            UINT8 *pSidMap,
                                                            UINT8 overRides,
                                                            UINT16 *pSid,
                                                            BOOL doingTuneFlag,
                                                            CHANNEL_OP_NOT_OK_REASON *pOpNotOkReason) {
    SXMResultCode rc;
    SXM_WBMD_CHANNEL_ENTRY chEntry;


    if ((pSidMap == NULL) || (pSid == NULL)) {
        rc = SXM_E_FAULT;
    } else if ((ch > WB_CH_MAX)) {
        rc = SXM_E_INVAL;
    } else {
        if (ch == 0) {
            *pSid = 0;
            rc = SXM_E_OK;
        } else {
            if (sxm_wbmd_ch_entry_extract_ch(ch, &chEntry) == SXM_E_OK) {
                if (sxm_audio_util_is_sid_in_map_subscribed(chEntry.sid, pSidMap)) {
                    if ((overRides & SXI_OVERRIDE_MATURE_ENABLED) ||
                        (!(ISBITSET(chEntry.valid, SXM_CH_XL_VALID))) ||
                        (!(chEntry.xL))) {

                        if (doingTuneFlag) {
                            /* checking for tune */
                            if (!sxm_audio_util_is_locked_content_allowed(chEntry.sid, overRides)) {
                                rc = SXM_E_NOENT;
                                if (pOpNotOkReason) {
                                    *pOpNotOkReason = CHAN_LOCKED;
                                }
                            } else {
                                rc = SXM_E_OK;
                                *pSid = chEntry.sid;
                            }
                        } else {
                            if (!sxm_audio_util_is_locked_content_allowed(chEntry.sid, overRides)) {
                                rc = SXM_E_NOENT;
                                if (pOpNotOkReason) {
                                    *pOpNotOkReason = CHAN_LOCKED;
                                }
                            } else if (!sxm_audio_util_is_skipped_content_allowed(chEntry.sid, overRides)) {
                                rc = SXM_E_NOENT;
                                if (pOpNotOkReason) {
                                    *pOpNotOkReason = CHAN_SKIPPED;
                                }
                            } else {
                                rc = SXM_E_OK;
                                *pSid = chEntry.sid;
                            }
                        }
                    } else {
                        rc = SXM_E_NOENT;
                        if (pOpNotOkReason) {
                            *pOpNotOkReason = CHAN_MATURE;
                        }
                    }
                } else {
                    rc = SXM_E_NOENT;
                    if (pOpNotOkReason) {
                        *pOpNotOkReason = CHAN_UNSUB;
                    }
                }

            } else {
                rc = SXM_E_NOENT;
                if (pOpNotOkReason) {
                    *pOpNotOkReason = CHAN_UNAVAIL;
                }

            }
        }
    }

    return rc;
}
#endif

#if (SXM_USE_GEN8)
/*******************************************************************************
*
* Function    :  sxm_audio_util_extract_image_and_program_data
*
* Description :  This function get image and epg data.
*
* Parameters  :
*          1  :  chNum = channel number
*          2  :  pid = program id for track
*          3  :  pPix = pix image pointer
*          4  :  pBackroung = background image pointer
*          5  :  pLogo = channel logo image pointer
*          6  :  pProgram = epg program data pointer
*
* Returns     :
********************************************************************************/
SXESDK_INTERNAL_API void sxm_audio_util_extract_image_and_program_data(ushort chNum,
                                                                       uint pid,
#if SXM_USE_PIX
                                                                       SXMPixImage *pPix,
#else
                                                                       void *pPix,
#endif
                                                                       SXMBcatImage *pBackground,
                                                                       ccLogoImage *pLogo,
                                                                       uint *pValid,
                                                                       VALID_BIT_POSITION_STRUCT *pValidBitInfo) {
    SXM_WBMD_CHANNEL_ENTRY chEntry;

    /* assume nothing extracted */
    *(pValid) = 0;


    if (sxm_wbmd_ch_entry_extract_ch(chNum, &chEntry) == SXM_E_OK) {

#if SXM_USE_PIX
        if (pPix) {
            if (sxm_pix_extract_image(chEntry.sid, pid, pPix) == SXM_E_OK) {
                *pValid |= pValidBitInfo->pixBit;
            }
        }
#endif   
        if (pBackground) {
            if (sxm_bcatimage_extract_image(chEntry.primaryCat, pBackground) == SXM_E_OK) {
                *pValid |= pValidBitInfo->backgroundBit;
            }
        }

        if (pLogo) {
            if (sxm_cclogo_extract_image(SXM_CCLOGO_CHANNEL_TABLE, chEntry.sid, SXM_CCLOGO_BCKGND_LIGHT, pLogo) == SXM_E_OK) {
                *pValid |= pValidBitInfo->logoBit;
            }
        }
    }
}
#else

/*******************************************************************************
*
* Function    :  sxm_audio_util_extract_image_and_program_data
*
* Description :  This function get image and epg data.
*
* Parameters  :
*          1  :  chNum = channel number
*          2  :  pid = program id for track
*          3  :  pPix = pix image pointer
*          4  :  pBackroung = background image pointer
*          5  :  pLogo = channel logo image pointer
*          6  :  pProgram = epg program data pointer
*
* Returns     :
********************************************************************************/
SXESDK_INTERNAL_API void sxm_audio_util_extract_image_and_program_data(ushort chNum,
                                                                       uint pid,
#if SXM_USE_PIX
                                                                       SXMPixImage *pPix,
#else
                                                                       void *pPix,
#endif
#if SXM_USE_IGS
                                                                       SXMIgsImage *pBackground,
                                                                       SXMIgsImage *pLogo,
#else
                                                                       void *pBackground,
                                                                       void *pLogo,
#endif
#if SXM_USE_EPG
                                                                       SXMEPGProgram *pProgram,
#else
                                                                       void *pProgram,
#endif
                                                                       uint *pValid,
                                                                       VALID_BIT_POSITION_STRUCT *pValidBitInfo) {
#if SXM_USE_PIX || SXM_USE_IGS || SXM_USE_EPG
    SXMStatus st;
#endif
    ushort sid;

    /* assume nothing extracted */
    *(pValid) = 0;


    /* get sid from channel*/
    if ((sid = sxm_sxi_chno_to_sid(chNum)) != 0) {

#if SXM_USE_PIX
        if ((sxm_pix_status(&st) == SXM_E_OK) && (st.service == SXM_SERVICE_OK)) {
            /* is pix requested */
            if (pPix) {
                /* get pix image */
                if (sxm_pix_extract_image(sid, pid, pPix) == SXM_E_OK) {
                    /* pix info was successfully retrieved mark valid bit */
                    *pValid |= pValidBitInfo->pixBit;
                }
            }
        }
#endif
#if SXM_USE_IGS
        /* get background/logo for sid if available */
        if ((sxm_igs_status(&st) == SXM_E_OK) && (st.service == SXM_SERVICE_OK)) {
            /* is background info requested */
            if (pBackground) {
                /* get background image */
                if (sxm_igs_get_graphic(SXM_IMAGE_CHANNEL, SXM_IGS_BACKGROUND, sid, pBackground) == SXM_E_OK) {
                    *pValid |= pValidBitInfo->backgroundBit;
                }
            }

            /* is channel logo info requested */
            if (pLogo) {
                /* get logo image */
                if (sxm_igs_get_graphic(SXM_IMAGE_CHANNEL, SXM_IGS_PRIMARY, sid, pLogo) == SXM_E_OK) {
                    *pValid |= pValidBitInfo->logoBit;
                }
            }
        }
#else
        UNUSED_VAR(pBackground);
        UNUSED_VAR(pLogo);
#endif
#if SXM_USE_EPG
        if ((sxm_epg_status(&st) == SXM_E_OK) && (st.service == SXM_SERVICE_OK)) {
            /* is epg program requested */
            if (pProgram) {

                /* get current time */
                SXMSXeTime_t timeSeconds = sxm_sxe_time_now_utc();

                /* Calculate number of seconds from the beginning of the day */
                timeSeconds -=
                    (SXMSXeTime_t)sxm_time_epoch_to_time(sxm_time_epoch_from_time(timeSeconds));

                /* update program information */
                if (sxm_epg_get_program(0, sid, (uint)timeSeconds, pProgram) == SXM_E_OK) {
                    /* epg information successfully updated and is valid */
                    *pValid |= pValidBitInfo->programBit;
                }
            }
        }
#endif
    }
}
#endif

/***************************************************************************//**
* This function reports the decoded PID (program identifier) for for given PID.
*
* \param[in] pid numeric program identifier.
* \param[in] out PID or program identifier
*
* \retval SXM_E_OK Success
* \retval SXM_E_FAULT NULL parameter
*
*******************************************************************************/
SXESDK_INTERNAL_API int sxm_decode_pid(uint pid, SXMPid *out) {
    /* safety check for NULL pointer */
    if (out == NULL) {
        return SXM_E_FAULT;
    }

    /* get the encoded PID (program identifier) */
    out->pid = pid;

    /* The MSB of the PID (bit 31 or PID[31]) is defined for use as a toggle bit.
    This is critical to meet legacy receiver expectations to create instant
    replay buffer / record segments based on PID changes.  This is most important
    for sports programming (game broadcasts), but might be beneficial
    for other types of programming as well, where the PID is otherwise not
    expected to change very often. */
    out->toggle = (byte)(out->pid >> 31) & 1;

    /* PID bit 30 and bit 29 determines the PID type
    bit30  bit 29
    0      X       Music
    1      0       Sports
    1      1       Other */

    /*************************/
    /* MUSIC PID             */
    /*************************/
    /* Is it a Music PID type (bit30 = 0 bit 29 = Don't care) ? */
    if ((out->pid & BIT(30)) == 0) {

        /* MUSIC PID type */
        out->type = SXM_PID_MUSIC;

        /* bit 29 to bit 24 is music subtype or genre
        Allows for ranges of numbers to be assigned in broadcast/uplink
        based on source and/or type.  Depending on use, can make assignments
        known to receiver hosts for advanced features
        (such as categorization of music content, etc.). */
        out->data.music.subtype = (out->pid >> 24) & 63;

        /* bit 23 to bit 0 is the song ID */
        out->data.music.songid = out->pid & 0xffffff;
    }

    /*************************/
    /* SPORT PID             */
    /*************************/
    /* Is it a Sport PID type (bit30 = 1 bit 29 = 0) ? */
    else if ((out->pid & BIT(29)) == 0) {

        /* Sports PID type */
        out->type = SXM_PID_SPORTS;

        /* SXI_TMI_SPORT_LEAGUE_BROADCAST_ID */
        /* bit 28 to bit 22 is the league ID */
        /*SXi "Sports League Broadcast ID" EMI 10 with
        EMI value = PID[28:22]*/
        out->data.sports.league = (out->pid >> 22) & 127;

        /* SXI_TMI_SPORTS_BROADCAST_BIAS */
        /* bit 21 to 20 2-bit broadcast flag */
        /* SXi "Sports Broadcast Type ID" EMI 280 with
        EMI value = PID[21:20] */
        out->data.sports.bflag = (out->pid >> 20) & 3;

        /* SXI_TMI_SPORT_TEAM_BROADCAST_ID */
        /* bit 19 to bit 10 is AWAY sports team ID */
        /* first entry of SXi "Sports Team Broadcast IDs" array EMI 11
        with EMI value = {'0 0000 0000', PID[28:22], '00 0000', PID[19:10] */
        out->data.sports.away = (out->pid >> 10) & 1023;

        /* SXI_TMI_SPORT_TEAM_BROADCAST_ID */
        /* bit 9 to bit 0 is HOME sports team ID */
        /* second entry of SXi "Sports Team Broadcast IDs" array EMI 11 with
        EMI value = {'0 0000 0000', PID[28:22], '00 0000', PID[9:0] */
        out->data.sports.home = out->pid & 1023;

    }

    /*************************/
    /* TRAFFIC PID           */
    /*************************/
    /* traffic pid is encoded using the "other" format */
    /* Is the type (bit 28 to bit 25) and subtype (bit 24 to bit 21)
    set to traffic pid ? */
    else if (((out->pid >> 21) & 255) == 0) {

        /* traffic/weather city PID */
        out->type = SXM_PID_TRAFFIC;

        /* SXI_TMI_TRAFFIC_CITY_ID */
        /* SXi "Traffic/Weather Market Broadcast ID" EMI 15 with
        EMI value = PID[6:0] (lower 7 bits) */
        out->data.traffic.id = out->pid & 127;
    }

    /*************************/
    /* OTHER PID             */
    /*************************/
    /* Is it an other PID type (bit30 = 1 bit 29 = 1) ? */
    else {

        /* not currently defined, OTHER PID */
        out->type = SXM_PID_OTHER;

        /* other type (bit 28 to bit 25) */
        out->data.other.type = (out->pid >> 25) & 15;

        /* other sub type (bit 24 to bit 21) */
        out->data.other.subtype = (out->pid >> 21) & 15;

        /* pid  (bit 20 to bit 0) */
        out->data.other.id = out->pid & 0x1fffff;

    }

    return SXM_E_OK;
}
