
/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*****************************************************************************//**
 * \file sxm_audio8_modify.c
 * $Author(s):     Eugene Lopatukhin/Sergei Morenkov/Victor Abreu $
 * \date 04/7/2017
 *
 * Implementation of the SiriusXM SDK GEN8 audio object set/modify/update API's.
 ********************************************************************************/


#include "sxm_build.h"

#define DEBUG_TAG "audio8"

#if (SXM_USE_GEN8)
#include "sxm_audio8_internal.h"
#include "sxm_audio8.h"
#include "sxm_gmd.h"
#include "sxm_tm8_defs.h"
#include <gmd/sxm_gmd_internal.h>
#include "util/sxm_audio_util_internal.h"
#include "sxm_hla_audio8_incl.h"
#include "util/sxm_retrofit.h"
#include <smcu8/sxm_smcu8_internal.h>
#include <cuds8/sxm_cuds8_internal.h>

static void sxm_audio_do_ch_attrib_change_callbacks(UINT8 *attribChangeMap);

/*******************************************************************************//**
 *
 * \brief Sets audio category object
 *
 * A user category is created or modified by calling this routine.
 *
 * \param[in] id   category number
 * \param[in] set  category object
 *
 * \retval SXM_E_OK      success
 * \retval SXM_E_STATE   audio service is not started
 * \retval SXM_E_FAULT   null argument provided
 * \retval SXM_E_INVAL   invalid argument
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_set_category(byte id, SXMAudioSetCategoryObject *set) {
    int rc = SXM_E_OK;
    size_t i;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();
    SXMMutex_t *dataMutex = get_audio8_service_data_mutex();
    UINT8 catOffset;
    /* assume deleting user category */
    BOOL doingDeleteFlag = TRUE;
    LOCK(*apimutex);

    ENTER_API("(id: %u, set: %p)", id, set);

    do {
        if (IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) {
            ERROR_API("Not started");
            rc = SXM_E_STATE;
            break;
        }
        if (!set) {
            ERROR_API("NULL set parameter");
            rc = SXM_E_FAULT;
            break;
        }
        /* validate category id */
        if ((id < USER_CATID_MIN_NUM) || (id > USER_CATID_MAX_NUM)) {
            rc = SXM_E_INVAL;
            break;
        }

        /* set up user category information */
        catOffset = (UINT8)(id - USER_CATID_MIN_NUM);

        for (i = 0; i < ARRAY_SIZE(set->sids); i++) {
            if (set->sids[i] != 0) {
                doingDeleteFlag = FALSE;
                break;
            }
        }

        LOCK(*dataMutex);
        if (doingDeleteFlag) {
            /* remove user category */
            memset(&service->userCatInfoAll.userCatInfo[catOffset], 0, sizeof(userCategoryInfo));
        } else {
            /* update/add user category */
            service->userCatInfoAll.userCatInfo[catOffset].valid = TRUE;
            service->userCatInfoAll.userCatInfo[catOffset].userCatId = id;
            /* defensive programming just in case string passed in is not null terminated */
            memcpy(service->userCatInfoAll.userCatInfo[catOffset].catl, set->catl, sizeof(set->catl) - 1);
            service->userCatInfoAll.userCatInfo[catOffset].catl[sizeof(set->catl) - 1] = 0;
            /* set up sid map with endianess removed */
            sxm_encode_int_array_into_byte_array(service->userCatInfoAll.userCatInfo[catOffset].sids, set->sids, sizeof(service->userCatInfoAll.userCatInfo[catOffset].sids));
        }
        UNLOCK(*dataMutex);

        /* user category updated generate a callback */
        sxm_audio_basic_callback(BASIC_CATEGORY_UPDATE_CALLBACK, id);

    } while (FALSE);

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Sets lock object
 *
 * \param[in] set  lock object data to be set
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_set_lock(SXMAudioLockObject *set) {
    int rc;
    UINT8 lockedChangedMap[LOCKED_CHANNELS_SIZE_INT * sizeof(UINT32)];
    UINT8 skippedChangedMap[LOCKED_CHANNELS_SIZE_INT * sizeof(UINT32)];
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();

    LOCK(*apimutex);

    ENTER_API("(set: %p)", set);

    if (IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */
    else if (set == NULL) {
        ERROR_API("NULL set parameter");
        rc = SXM_E_FAULT;
    } else {
        /* get map of lock state changes */
        sxm_audio_util_get_lock_change_map(set->locked, lockedChangedMap);

        /* get map of skip state changes */
        sxm_audio_util_get_skip_change_map(set->skipped, skippedChangedMap);

        /* set new attributes*/
        rc = sxm_audio_util_set_channel_lock_attributes(set);
    }

    UNLOCK(*apimutex);

    if (rc == SXM_E_OK) {
        /* fire off callbacks */
        sxm_audio_do_ch_attrib_change_callbacks(lockedChangedMap);
        sxm_audio_do_ch_attrib_change_callbacks(skippedChangedMap);

        sxm_tm_update_ch_def();
        
        sxm_hla_audio_send_hla_message(HLA_ATTR_CHANGED, NULL, 0);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*******************************************************************************//**
*
* \brief Sets sound object
*
* \param[in] self  sound object data to be set
*
* \retval SXM_E_OK     success
* \retval SXM_E_STATE  audio service is not started
* \retval SXM_E_FAULT  null argument provided
* \retval SXM_E_INVAL  invalid parameter provided
*
*******************************************************************************/
SXESDK_API INT32 sxm_audio_set_sound(SXMAudioSoundObject *soundObj) {
    INT32 rc;
    INT32 vol_rc = SXM_E_OK;
    INT32 tone_rc = SXM_E_OK;
    INT32 equ_rc = SXM_E_OK;
    INT32 mute_rc = SXM_E_OK;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();

    LOCK(*apimutex);

    ENTER_API("(soundObj=%p)", soundObj);

    if (IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) {
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */
    else if (!soundObj) {
        rc = SXM_E_FAULT;
    }

    else {
        /* is new volume different from what is currently set */
        if (get_sound()->volume != soundObj->volume) {
            /* set new volume volume on the module */
            if ((vol_rc = sxm_sxi8_audio_volume_dispatch(soundObj->volume)) == SXM_E_OK) {
                /* volume set OK update internal service volume value with data which was set */
                get_sound()->volume = soundObj->volume;
            }
        }

        /* is new tone data different from what is currently set */
        if (memcmp(get_sound()->tone, soundObj->tone, TONE_SIZE) != 0) {
            /*  set new tone values on module */
            if ((tone_rc = sxm_sxi8_audio_tone_dispatch(soundObj->tone[BASS_OFFSET], soundObj->tone[TREBLE_OFFSET])) == SXM_E_OK) {
                /* tone set OK update internal service tone value with data which was set */
                memcpy(&get_sound()->tone, soundObj->tone, TONE_SIZE);
            }
        }

        /* is new equalizer data different from what is currently set */
        if (memcmp(&get_sound()->equ, soundObj->equ, EQUALIZER_SIZE) != 0) {
            /* set new equalizer values on module */
            if ((equ_rc = sxm_sxi8_equalizer_dispatch((INT8 *)soundObj->equ)) == SXM_E_OK) {
                /* equalizer set OK update internal service tone value with data which was set */
                memcpy(&get_sound()->equ, soundObj->equ, EQUALIZER_SIZE);
            }
        }

        /* is new mute data different from what is currently set */
        if (get_sound()->mute != soundObj->mute) {
            /* set new mute values on module */
            if ((mute_rc = sxm_sxi8_audio_mute_dispatch(soundObj->mute)) == SXM_E_OK) {
                /* mute set OK update internal service mute values with data which was set */
                get_sound()->mute = soundObj->mute;
            }
        }

        /* Is the sound initialized ? */
        if (vol_rc != SXM_E_OK)
            rc = vol_rc;
        else if (tone_rc != SXM_E_OK)
            rc = tone_rc;
        else if (equ_rc != SXM_E_OK)
            rc = equ_rc;
        else if (mute_rc != SXM_E_OK)
            rc = mute_rc;
        else
            rc = SXM_E_OK;
    }

    LEAVE_API("(rc=%d)", rc);

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
*
* \brief Sets the smart favorite channels
*
* \param[in] sidCount  a number of SIDs to be set
* \param[in] sids      an array of SIDs to be set
*
* \retval SXM_E_OK     success
* \retval SXM_E_STATE  audio service is not started
* \retval SXM_E_FAULT  null argument provided
* \retval SXM_E_INVAL  invalid parameter provided
*
*******************************************************************************/
SXESDK_API int sxm_audio_set_smart_favorite(int sidCount, ushort *sids) {
    int rc = SXM_E_OK;
    int i;
    UINT16 sidList[MAX_SMART_FAVORITE_COUNT];
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();
    SXMMutex_t *datamutex = get_audio8_service_data_mutex();

    UINT16 tmSidCount;
    UINT16 tmSidList[TM_MAX_SID_COUNT_PER_TUNEMIX_CH];

    LOCK(*apimutex);

    ENTER_API("(sidCount: %d, sids: %p)", sidCount, sids);

    if (IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    } else if ((sidCount < 0) || (sidCount > MAX_SMART_FAVORITE_COUNT)) {
        ERROR_API("sid count out of range");
        rc = SXM_E_INVAL;
    }
    /* validate pointer not NULL */
    else if ((sidCount != 0) && (sids == NULL)) {
        ERROR_API("NULL set parameter");
        rc = SXM_E_FAULT;

    } else {
        /* grab most likely partial sid list */
        for (i = 0; i < sidCount; i++) {
            sidList[i] = sids[i];
        }
        /* zero out unused sids */
        for (i = sidCount; i < MAX_SMART_FAVORITE_COUNT; i++) {
            sidList[i] = 0;
        }
        
        /* get tm sid list for new sf sid list */
        sxm_tm_get_sid_list_for_sf_list((UINT16)sidCount, sids, &tmSidCount, tmSidList);

        /* reprogram the smart favorites with the new tune start option */
        rc = sxm_audio_pgm_smart_fav((UINT16)sidCount, sidList, tmSidCount, tmSidList, service->smartFav.tuneStartEnableOption);
        
        /* if list updated successfully then save the new list */
        if (rc == SXM_E_OK) {
            LOCK(*datamutex);
            service->smartFav.count = (UINT16)sidCount;
            memcpy(service->smartFav.sidList, sidList, MAX_SMART_FAVORITE_COUNT * sizeof(UINT16));
            UNLOCK(*datamutex);
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(*apimutex);

    return rc;
}


/*******************************************************************************//**
*
* \brief enables the tune start feature 
*
* \param[in] None
* 
* \retval SXM_E_OK     success
* \retval SXM_E_STATE  audio service is not started
* \retval SXM_E_FAULT  internal null argument provided
* \retval SXM_E_INVAL  internal invalid parameter provided
*.\retval SXM_E_ERROR internal SXI error 
*
*******************************************************************************/
SXESDK_API int sxm_audio_enable_tune_start(void) 
{
    int rc = SXM_E_OK;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();
    SXMMutex_t *datamutex = get_audio8_service_data_mutex();

    UINT16 tmSidCount;
    UINT16 tmSidList[TM_MAX_SID_COUNT_PER_TUNEMIX_CH];

    LOCK(*apimutex);

    ENTER_API(" ");

    if (IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
        
    } else {

    
        /* Is there at least one smart favorite ? */
        if(service->smartFav.count > 0) {
            
        /* get tm sid list for new sf sid list */
            sxm_tm_get_sid_list_for_sf_list(service->smartFav.count, service->smartFav.sidList, &tmSidCount, tmSidList);

            rc = sxm_audio_pgm_smart_fav(service->smartFav.count, service->smartFav.sidList, tmSidCount, tmSidList, TRUE);
        }

        /* save the tune start option */
        if(rc == SXM_E_OK) {
            LOCK(*datamutex);
            service->smartFav.tuneStartEnableOption = TRUE;
            UNLOCK(*datamutex);
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
*
* \brief disables the tune start feature
*
* \param[in] None
*
* \param[in] None
* 
* \retval SXM_E_OK     success
* \retval SXM_E_STATE  audio service is not started
* \retval SXM_E_FAULT  internal null argument provided
* \retval SXM_E_INVAL  internal invalid parameter provided
*.\retval SXM_E_ERROR internal SXI error 
*
*******************************************************************************/
SXESDK_API int sxm_audio_disable_tune_start(void) 
{
    int rc = SXM_E_OK;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();
    SXMMutex_t *datamutex = get_audio8_service_data_mutex();

    UINT16 tmSidCount;
    UINT16 tmSidList[TM_MAX_SID_COUNT_PER_TUNEMIX_CH];

    LOCK(*apimutex);

    ENTER_API("");

    if (IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
        
    } else {
    
        /* Is there at least one smart favorite ? */
        if(service->smartFav.count > 0) {
            
        /* get tm sid list for new sf sid list */
            sxm_tm_get_sid_list_for_sf_list(service->smartFav.count, service->smartFav.sidList, &tmSidCount, tmSidList);
        
            rc = sxm_audio_pgm_smart_fav(service->smartFav.count, service->smartFav.sidList, tmSidCount, tmSidList, FALSE);
        }

        /* save the tune start option */
        if(rc == SXM_E_OK) {
            LOCK(*datamutex);
            service->smartFav.tuneStartEnableOption = FALSE;
            UNLOCK(*datamutex);
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(*apimutex);

    return rc;
}


/*******************************************************************************//**
*
* \brief Gets the current list of smart favorite channels.
*
* The list of Smart Favorites is read and the cound and actual SIDs are saved in 
* memory provided by the calling function.
*
* \param[out] count     number of SIDs in the list
* \param[out] sidList   pointer to array of SIDs to store the list
*
*******************************************************************************/
SXESDK_INTERNAL_API void sxm_audio_get_smart_fav_sid_list(SMART_FAV_LIST *pSmartFavList) {
    SXMMutex_t *datamutex = get_audio8_service_data_mutex();
    Audio8Service *service = get_audio8_service_object();

    LOCK(*datamutex);
    *pSmartFavList = service->smartFav;
    UNLOCK(*datamutex);

    return;
}

/*******************************************************************************//**
*
* \brief Program the Module with a list of Smart Favorites.
*
* This function takes a list of Smart Favorites and/or a list of TuneMix SIDs and
* programs them into the Module. If either list is empty then it is ignored. Smart
* Favorites and TuneMix SIDs are programmed together. TuneMix SIDs must be a subset
* of Smart Favorite SIDs or they will be ignored. The format for the list to program
* is a list of Smart Favorite SIDs where the MSBit is set when the SID is also a 
* TuneMix SID.
*
* \param[in] sfCount    a number of Smart Favorite SIDs to be set
* \param[in] sfSidList  an array of Smart Favorite SIDs to be set
* \param[in] tmCount    a number of TuneMix SIDs to be set
* \param[in] tmSidList  an array of TuneMix SIDs to be set
*.\param[in] tuneStartOption - the tune start enable/disable option
*
* \retval SXM_E_OK     success
* \retval SXM_E_STATE  audio service is not started
* \retval SXM_E_FAULT  null argument provided
*
*******************************************************************************/
SXESDK_INTERNAL_API INT32 sxm_audio_pgm_smart_fav(UINT16 sfCount, UINT16 *sfSidList, UINT16 tmCount, UINT16 *tmSidList, BOOL tuneStartEnableOption) {
    UINT16 sfIndex;
    UINT16 tmIndex;
    UINT16 sidList[MAX_SMART_FAVORITE_COUNT];
    UINT8 option = 0; 
    INT32 rc;

    memset(sidList, 0, sizeof(sidList));

    for (sfIndex = 0; sfIndex < sfCount; sfIndex++) {
        sidList[sfIndex] = sfSidList[sfIndex];
        for (tmIndex = 0; tmIndex < tmCount; tmIndex++) {
            if (sidList[sfIndex] == tmSidList[tmIndex]) {
                sidList[sfIndex] = sidList[sfIndex] | TUNE_MIX_IT_MASK;
                break;
            }
        }
    }

    /* Is the tune start opiton enabled  ? */
    if(tuneStartEnableOption) {
        /* enable the tune start option */
        ENABLE_TUNESTART(option);
    } else {
        /* disable the tune start option */
        DISABLE_TUNESTART(option);
    }
        
    rc = sxm_sxi8_smart_favorite_configure_dispatch(sidList, option);
    return rc;
}

typedef enum {
    INVALID = 0,          // data is not valid (no fields populated)
    PARTIALLY_VALID,      // some fields populated
    VALID                 // all fields populated
} SXM_PACKAGE_VALIDITY_STATUS;

typedef struct {
    SXM_PACKAGE_VALIDITY_STATUS valid;
    SXMPackage package;
} SXM_RETRO_PACKAGE_INFO;

static SXM_RETRO_PACKAGE_INFO retroPackageInfo;

/************************************************************************/
/* possible response codes field values in lagacy 50 byte package array */                        
#define RESPONSE_CODE_SHIP_VEHICLE                      (IC_NOMINAL)
#define RESPONSE_CODE_DONT_SHIP_VEHICLE                 (IC_FAIL)
#define RESPONSE_CODE_SELECTION_REQUIRED                (0x10)
#define RESPONSE_CODE_FA_OTA_INVALID                    (0x0E)

/************************************************************************/


/*******************************************************************************//**
*
* \brief Extract retrofit package information.
*
* This function gets retrofit package information if is is available.
*
* \param[in] pRetroPackage    pointer to where retrfit package info is populated to.
*
* \retval SXM_E_OK     success
* \retval SXM_E_NOENT  package information not available
*
* NOTE: This function is only called from sxm_audio_extract_package and is api mutex protected 
*******************************************************************************/
SXESDK_INTERNAL_API int sxm_audio_extract_retro_package(SXMPackage *pRetroPackage) {
    int rc = SXM_E_OK;

    if (retroPackageInfo.valid != INVALID) {
        *pRetroPackage = retroPackageInfo.package;
    } else {
        rc = SXM_E_NOENT;
    }

    return rc;
}

/*******************************************************************************//**
*
* \brief Get response code to ship or not to ship.
*
* This function figures out response code based on SXMModulePackageErrorResponse information.
*
* \param[in] pModulePackageErrorResponse    pointer to SXMModulePackageErrorResponse information.
*
* \retval respCode    Possible values are RESPONSE_CODE_SHIP_VEHICLE or RESPONSE_CODE_DONT_SHIP_VEHICLE
*******************************************************************************/
static UINT8 sxm_get_retrofit_resp_code(SXMModulePackageErrorResponse *pModulePackageErrorResponse) {
    
    UINT8 respCode;

    switch (pModulePackageErrorResponse->errorCode) {
        case PACKAGE_ERROR_INVALID_CMD:
        case PACKAGE_ERROR_INVALID_INDEX:
            respCode = RESPONSE_CODE_SHIP_VEHICLE;
            break;
        case PACKAGE_ERROR_CAP_RETURNED_AN_ERROR:
            switch (pModulePackageErrorResponse->capErrorCode) {
                case 44:
                case 82:
                case 85:
                case 86:
                case 91:
                case 108:
                case 110:
                case 145:
                    respCode = RESPONSE_CODE_DONT_SHIP_VEHICLE;
                    break;
                case 98:
                case 101:
                case 147:
                case 148:
                case 149:
                case 150:
                case 151:
                case 152:
                case 153:
                    respCode = RESPONSE_CODE_SHIP_VEHICLE;
                    break;
                default:
                    respCode = RESPONSE_CODE_SHIP_VEHICLE;
                    break;
            }
            break;
        case PACKAGE_ERROR_CAP_DID_NOT_RESPOND_TO_COMMAND:
        case PACKAGE_ERROR_CAP_FATALLY_UNRESPONSIVE:
        case PACKAGE_ERROR_CAP_FAILED_TO_BOOT_OR_INITIALIZE:
        default:
            respCode = RESPONSE_CODE_SHIP_VEHICLE;
            break;
    }

    return respCode;
}

/*******************************************************************************//**
*
* \brief Build retrofit package array based on successfull package selection.
*
* This function builds retrofit package information bases on sucessfull package selection.
*
* \retval rc    SXM_E_OK if build package array and some other value otherwise
*******************************************************************************/
static int sxm_build_retrofit_sxi8_package_select_good(void) {
    SXMModuleConfigResponse moduleConfigResponse;
    SXMModulePackageResponse modulePackageResponse;
    UINT8 curByte;
    int rc;

    /* start with all 0xff */
    memset(&retroPackageInfo, 0xff, sizeof(SXM_RETRO_PACKAGE_INFO));

    rc = sxm_sxi8_config_response_extract(&moduleConfigResponse);

    if (rc == SXM_E_OK) {

        /* WRID High */
        for (curByte = 0; curByte <= 2; curByte++) {
            retroPackageInfo.package.buffer[curByte] = moduleConfigResponse.radioId[curByte];
        }

        /* WRID Low	*/
        for (curByte = 4; curByte <= 12; curByte++) {
            retroPackageInfo.package.buffer[curByte] = moduleConfigResponse.radioId[curByte - 1];
        }

        retroPackageInfo.valid = PARTIALLY_VALID;

        rc = sxm_sxi8_package_response_extract(&modulePackageResponse);
        if (rc == SXM_E_OK) {

            /* RespCode	*/
            retroPackageInfo.package.buffer[3] = RESPONSE_CODE_SHIP_VEHICLE;

            /* SelectionPellet */
            for (curByte = 13; curByte <= 37; curByte++) {
                retroPackageInfo.package.buffer[curByte] = modulePackageResponse.selectionPellet[curByte - 13];
            }

            /* ASID1 */
            retroPackageInfo.package.buffer[38] = (byte)((modulePackageResponse.asid1 >> 8U) & 0xFF);
            retroPackageInfo.package.buffer[39] = (byte)(modulePackageResponse.asid1 & 0xFF);

            /* PR.ErrorCode */
            retroPackageInfo.package.buffer[42] = 0;
            /* PR.CAPErrorCode */
            retroPackageInfo.package.buffer[43] = 0;

            /* ASID2 */
            retroPackageInfo.package.buffer[44] = (byte)((modulePackageResponse.asid2 >> 8U) & 0xFF);
            retroPackageInfo.package.buffer[45] = (byte)(modulePackageResponse.asid2 & 0xFF);

            /* ErrorCode */
            /* CapErroCode */
            /* already set to 0xff */

            retroPackageInfo.valid = VALID;
        }
    }

    return rc;
}

/*******************************************************************************//**
*
* \brief Build retrofit package array based on not successfull package selection.
*
* This function builds retrofit package information bases on not sucessfull package selection.
*
* \param[in] SXMAudioPackageErrorObject    pointer to SXMAudioPackageErrorObject information.
*
* \retval rc    SXM_E_OK if build package array and some other value otherwise
*******************************************************************************/
static int sxm_build_retrofit_sxi8_package_select_bad(SXMAudioPackageErrorObject *pPackageError) {
    SXMModuleConfigResponse moduleConfigResponse;
    SXMModulePackageResponse modulePackageResponse;
    UINT8 curByte;
    int rc;

    /* start with all 0xff */
    memset(&retroPackageInfo, 0xff, sizeof(SXM_RETRO_PACKAGE_INFO));

    rc = sxm_sxi8_config_response_extract(&moduleConfigResponse);

    if (rc == SXM_E_OK) {

        /* WRID High */
        for (curByte = 0; curByte <= 2; curByte++) {
            retroPackageInfo.package.buffer[curByte] = moduleConfigResponse.radioId[curByte];
        }

        /* RespCode	*/
        retroPackageInfo.package.buffer[3] = sxm_get_retrofit_resp_code(pPackageError);

        /* WRID Low	*/
        for (curByte = 4; curByte <= 12; curByte++) {
            retroPackageInfo.package.buffer[curByte] = moduleConfigResponse.radioId[curByte - 1];
        }

        /* ErrorCode */
        retroPackageInfo.package.buffer[48] = pPackageError->errorCode;

        /* CapErroCode */
        retroPackageInfo.package.buffer[49] = pPackageError->capErrorCode;

        retroPackageInfo.valid = PARTIALLY_VALID;

        /* need to get pellet info since it does not come back in errored response. */
        /* If this is successfull it will fire SXM_SXI8_CALLBACK_PACKAGE and code will flow normally even for errored case  */
        rc = sxm_sxi8_package_dispatch(SXI8_PACKAGE_PELLET, 0);

        switch (rc) {
            case SXM_E_OK:
                rc = sxm_sxi8_package_response_extract(&modulePackageResponse);
                if (rc == SXM_E_OK) {

                    /* SelectionPellet */
                    for (curByte = 13; curByte <= 37; curByte++) {
                        retroPackageInfo.package.buffer[curByte] = modulePackageResponse.selectionPellet[curByte - 13];
                    }

                    /* ASID1 */
                    retroPackageInfo.package.buffer[38] = (byte)((modulePackageResponse.asid1 >> 8U) & 0xFF);
                    retroPackageInfo.package.buffer[39] = (byte)(modulePackageResponse.asid1 & 0xFF);

                    /* PR.ErrorCode */
                    retroPackageInfo.package.buffer[42] = 0;
                    /* PR.CAPErrorCode */
                    retroPackageInfo.package.buffer[43] = 0;

                    /* ASID2 */
                    retroPackageInfo.package.buffer[44] = (byte)((modulePackageResponse.asid2 >> 8U) & 0xFF);
                    retroPackageInfo.package.buffer[45] = (byte)(modulePackageResponse.asid2 & 0xFF);

                    retroPackageInfo.valid = VALID;
                }
                break;
            case SXM_E_ERROR:
                if ((rc = sxm_sxi8_package_error_response_extract(pPackageError)) == SXM_E_OK) {
                    /* PR.ErrorCode */
                    retroPackageInfo.package.buffer[42] = pPackageError->errorCode;
                    /* PR.CAPErrorCode */
                    retroPackageInfo.package.buffer[43] = pPackageError->capErrorCode;
                }
                break;
            case SXM_E_TIMEOUT:
            default:
                break;
        }
    }

    return rc;
}

/*******************************************************************************//**
*
* \brief Build retrofit package array based on successfull package pellet command.
*
* This function builds retrofit package information bases on sucessfull package pellet command.
*
* \retval rc    SXM_E_OK if build package array and some other value otherwise
*******************************************************************************/
static int sxm_build_retrofit_sxi8_package_pellet_good(void) {
    /* same exact processing as good package selection added different name for redability at calling function */
    return sxm_build_retrofit_sxi8_package_select_good();
}

/*******************************************************************************//**
*
* \brief Build retrofit package array based on not successfull package pellet command.
*
* This function builds retrofit package information bases on not sucessfull package pellet command.
*
*******************************************************************************/
static void sxm_build_retrofit_sxi8_package_pellet_bad(SXMAudioPackageErrorObject *pPackageError) {
    SXMModuleConfigResponse moduleConfigResponse;
    int curByte;

    /* start with all 0xff */
    memset(&retroPackageInfo, 0xff, sizeof(SXM_RETRO_PACKAGE_INFO));

    if (sxm_sxi8_config_response_extract(&moduleConfigResponse) == SXM_E_OK) {
        /* WRID High */
        for (curByte = 0; curByte <= 2; curByte++) {
            retroPackageInfo.package.buffer[curByte] = moduleConfigResponse.radioId[curByte];
        }

        /* WRID Low	*/
        for (curByte = 4; curByte <= 12; curByte++) {
            retroPackageInfo.package.buffer[curByte] = moduleConfigResponse.radioId[curByte - 1];
        }
    }

    /* RespCode	*/
    retroPackageInfo.package.buffer[3] = sxm_get_retrofit_resp_code(pPackageError);

    /* PR.ErrorCode */
    retroPackageInfo.package.buffer[42] = pPackageError->errorCode;

    /* PR.CAPErrorCode */
    retroPackageInfo.package.buffer[43] = pPackageError->capErrorCode;

    retroPackageInfo.valid = VALID;
}

/*******************************************************************************//**
*
* \brief Handle legacy Gen7.5 VALIDATE sequence.
*
* This function performs legacy Gen7.5 VALIDATE sequence.
*
*******************************************************************************/
static int sxm_audio_handle_legacy_validate_command_sequence(void) {
    SXMModuleConfigResponse moduleConfigResponse;
    SXMModulePackageResponse modulePackageResponse;
    SXMModulePackageErrorResponse modulePackarErrorResponse;
    UINT8 curByte;
    int rc;

    /* start with all 0xff */
    memset(&retroPackageInfo, 0xff, sizeof(SXM_RETRO_PACKAGE_INFO));

    rc = sxm_sxi8_config_response_extract(&moduleConfigResponse);

    if (rc == SXM_E_OK) {

        /* WRID High */
        for (curByte = 0; curByte <= 2; curByte++) {
            retroPackageInfo.package.buffer[curByte] = moduleConfigResponse.radioId[curByte];
        }

        /* WRID Low	*/
        for (curByte = 4; curByte <= 12; curByte++) {
            retroPackageInfo.package.buffer[curByte] = moduleConfigResponse.radioId[curByte - 1];
        }

        retroPackageInfo.valid = PARTIALLY_VALID;

        rc = sxm_sxi8_package_dispatch(SELECT_PACKAGE_PELLET_REQUEST, 0);

        switch (rc) {
            case SXM_E_OK:
                rc = sxm_sxi8_package_response_extract(&modulePackageResponse);
                if (rc == SXM_E_OK) {

                    /* RespCode	*/
                    if (modulePackageResponse.selectionPellet[14] == 0xff) {
                        retroPackageInfo.package.buffer[3] = RESPONSE_CODE_SELECTION_REQUIRED;
                    } else if (modulePackageResponse.selectionPellet[14] == 0xfe) {
                        retroPackageInfo.package.buffer[3] = RESPONSE_CODE_FA_OTA_INVALID;
                    } else {
                        retroPackageInfo.package.buffer[3] = RESPONSE_CODE_SHIP_VEHICLE;
                    }

                    /* SelectionPellet */
                    for (curByte = 13; curByte <= 37; curByte++) {
                        retroPackageInfo.package.buffer[curByte] = modulePackageResponse.selectionPellet[curByte - 13];
                    }

                    /* ASID1 */
                    retroPackageInfo.package.buffer[38] = (byte)((modulePackageResponse.asid1 >> 8U) & 0xFF);
                    retroPackageInfo.package.buffer[39] = (byte)(modulePackageResponse.asid1 & 0xFF);

                    /* PR.ErrorCode */
                    retroPackageInfo.package.buffer[42] = 0;              
                    /* PR.CAPErrorCode */
                    retroPackageInfo.package.buffer[43] = 0;

                    /* ASID2 */
                    retroPackageInfo.package.buffer[44] = (byte)((modulePackageResponse.asid2 >> 8U) & 0xFF);
                    retroPackageInfo.package.buffer[45] = (byte)(modulePackageResponse.asid2 & 0xFF);

                    /* ErrorCode */
                    /* CapErroCode */
                    /* already set to 0xff */

                    retroPackageInfo.valid = VALID;
                }
                break;
            case SXM_E_ERROR:
                rc = sxm_sxi8_package_error_response_extract(&modulePackarErrorResponse);
                if (rc == SXM_E_OK) {
                    /* RespCode	*/
                    retroPackageInfo.package.buffer[3] = sxm_get_retrofit_resp_code(&modulePackarErrorResponse);

                    /* PR.ErrorCode */
                    retroPackageInfo.package.buffer[42] = modulePackarErrorResponse.errorCode;

                    /* PR.CAPErrorCode */
                    retroPackageInfo.package.buffer[43] = modulePackarErrorResponse.capErrorCode;

                    retroPackageInfo.valid = VALID;
                } 
                break;
            case SXM_E_TIMEOUT:
            default:
                break;
        }
    }
                
    return rc;
}

/*******************************************************************************//**
 *
 * \brief select factory activation package
 *
 * \param[in] command  A action to perform .
 * \index [in] index -index of the selected package
 * \pPackageError[in]  pPackageError - pointer to package error information if package selection fails
 *
 * \retval SXM_E_OK         success
 * \retval SXM_E_STATE      audio service is not started
 * \retval SXM_E_INVAL      invalid input parameters
 * \retval SXM_E_TIMEOUT    communicaton timeout with module
 * \retval SXM_E_ERROR      package selection failed.
 * \retval SXM_E_CORRUPT    Internal error. 
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_select_package(AUDIO_SELECT_PACKAGE_COMMAND command, UINT8 index, SXMAudioPackageErrorObject *pPackageError) {
    INT32 rc1, rc = SXM_E_OK;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();

    LOCK(*apimutex);
    do {
        ENTER_API("");

        if (IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) {
            ERROR_API("Not started");
            rc = SXM_E_STATE;
            break;
        }

        if (pPackageError == NULL || (command >= AUDIO_SELECT_PACKAGE_COMMAND_MAX)) {
            rc = SXM_E_INVAL;
            break;
        }

        /* Only becomes valid after completed sequence */
        retroPackageInfo.valid = INVALID;

        if (command < LEGACY_VALIDATE_COMMAND_SEQUENCE) {
            rc = sxm_sxi8_package_dispatch((UINT8)command, index);
            switch (rc) {
                case SXM_E_OK:
                    switch (command) {
                        case SELECT_PACKAGE_FACTORY_ACTIVATION:
                            if (sxm_build_retrofit_sxi8_package_select_good() != SXM_E_OK) {
                                rc = SXM_E_CORRUPT;
                            }
                            break;
                        case SELECT_PACKAGE_PELLET_REQUEST:
                            if (sxm_build_retrofit_sxi8_package_pellet_good() != SXM_E_OK) {
                                rc = SXM_E_CORRUPT;
                            }
                            break;
                        default:
                            rc = SXM_E_CORRUPT;      
                            break;
                    }
                    break;
                case SXM_E_ERROR:
                    rc1 = sxm_sxi8_package_error_response_extract(pPackageError);
                    if (rc1 == SXM_E_OK) {
                        if (command == SELECT_PACKAGE_FACTORY_ACTIVATION) {
                            if (sxm_build_retrofit_sxi8_package_select_bad(pPackageError) != SXM_E_OK) {
                                rc = SXM_E_CORRUPT;
                            }
                        } else if (command == SELECT_PACKAGE_PELLET_REQUEST) {
                            sxm_build_retrofit_sxi8_package_pellet_bad(pPackageError);
                        }
                    } else {
                        rc = SXM_E_CORRUPT;
                    }
                    break;
                case SXM_E_TIMEOUT:
                default:   
                    rc = SXM_E_CORRUPT;
                    break;
            }
        } else {
            /* This is a special case doing LEGACY_VALIDATE_COMMAND_SEQUENCE where not a specific SXi8 command is executed.   */
            /* A simulated Gen7.5 sequence for legacy (Validate) operation is performed using combination of Gen8 dispatches */
            rc = sxm_audio_handle_legacy_validate_command_sequence();

            if (rc != SXM_E_OK) {
                rc = SXM_E_CORRUPT;
            }
        }
    } while (0);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(*apimutex);


    if ((rc == SXM_E_OK) || (rc == SXM_E_ERROR)) {
        /* always return SXM_E_OK for this case (nobody is using pPackageError but keepin it in for the same signature) */
        rc = SXM_E_OK;
        /* generate a callback can extract legacy array (50 bytes) for the case of SXM_E_ERROR return code */
        sxm_audio_sxi8_package(0, 0);
    }

    return rc;
}
/*******************************************************************************//**
*
* \brief Enables Diagnostic Signal Mode
*
* \retval SXM_E_OK     success
* \retval SXM_E_STATE  audio service is not started
*
*******************************************************************************/
SXESDK_API int sxm_audio_enable_diag_signal_status(void) {
    int rc, rc_aim, rc_decoder, rc_highband, rc_lowband, rc_auth_detail;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();

    LOCK(*apimutex);

    ENTER_API("");

    /* Is audio running ? */
    if (IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    } else {

        /********************************************/
        /* STEP 1: ENABLE ANTENNA AIMING DISPATCH   */
        /********************************************/
        /* disable default status monitor to signal strength */
        rc_aim = sxm_sxi8_status_monitor_dispatch(SXI8_STATUS_MONITOR_ENABLE, ANTENNA_AIMING_DISPATCH);

        /********************************************/
        /* STEP 2: ENABLE AUDIO DECODER DISPATCH    */
        /********************************************/
        /* disable default status monitor to signal strength */
        rc_decoder = sxm_sxi8_status_monitor_dispatch(SXI8_STATUS_MONITOR_ENABLE, AUDIO_DECODER_STATUS_DISPATCH);

        /********************************************/
        /* STEP 3: ENABLE HIGH BAND SIGNAL QUALITY  */
        /********************************************/
        /* disable default status monitor to signal strength */
        rc_highband = sxm_sxi8_status_monitor_dispatch(SXI8_STATUS_MONITOR_ENABLE, HIGH_BAND_SIGNAL_QUALITY_DISPATCH);

        /********************************************/
        /* STEP 4: ENABLE LOW BAND SIGNAL QUALITY   */
        /********************************************/
        /* disable default status monitor to signal strength */
        rc_lowband = sxm_sxi8_status_monitor_dispatch(SXI8_STATUS_MONITOR_ENABLE, LOW_BAND_SIGNAL_QUALITY_DISPATCH);


        /********************************************/
        /* STEP 5: AUTHORIZATION  DETAILED STATUS   */
        /********************************************/
        /* disable default status monitor to signal strength */
        rc_auth_detail = sxm_sxi8_status_monitor_dispatch(SXI8_STATUS_MONITOR_ENABLE, AUTHORIZATION_DETAILED_STATUS_DISPATCH);

        /* check the rc code */
        if (rc_aim != SXM_E_OK)
            rc = rc_aim;
        else if (rc_decoder != SXM_E_OK)
            rc = rc_decoder;
        else if (rc_highband != SXM_E_OK)
            rc = rc_highband;
        else if (rc_lowband != SXM_E_OK)
            rc = rc_lowband;
        else if (rc_auth_detail != SXM_E_OK)
            rc = rc_auth_detail;
        else
            rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
*
* \brief Disable Diagnostic Signal Mode
*
* \retval SXM_E_OK     success
* \retval SXM_E_STATE  audio service is not started
*
*******************************************************************************/
SXESDK_API int sxm_audio_disable_diag_signal_status(void) {
    int rc, rc_aim, rc_decoder, rc_highband, rc_lowband, rc_auth_detail;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();

    LOCK(*apimutex);

    ENTER_API("");

    /* Is audio running ? */
    if (IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    } else {

        /********************************************/
        /* STEP 1: DISABLE ANTENNA AIMING DISPATCH  */
        /********************************************/
        /* disable default status monitor to signal strength */
        rc_aim = sxm_sxi8_status_monitor_dispatch(SXI8_STATUS_MONITOR_DISABLE, ANTENNA_AIMING_DISPATCH);

        /********************************************/
        /* STEP 2: DISABLE AUDIO DECODER DISPATCH   */
        /********************************************/
        /* disable default status monitor to signal strength */
        rc_decoder = sxm_sxi8_status_monitor_dispatch(SXI8_STATUS_MONITOR_DISABLE, AUDIO_DECODER_STATUS_DISPATCH);

        /********************************************/
        /* STEP 3: DISABLE HIGH BAND SIGNAL QUALITY */
        /********************************************/
        /* disable default status monitor to signal strength */
        rc_highband = sxm_sxi8_status_monitor_dispatch(SXI8_STATUS_MONITOR_DISABLE, HIGH_BAND_SIGNAL_QUALITY_DISPATCH);

        /********************************************/
        /* STEP 4: DISABLE LOW BAND SIGNAL QUALITY  */
        /********************************************/
        /* disable default status monitor to signal strength */
        rc_lowband = sxm_sxi8_status_monitor_dispatch(SXI8_STATUS_MONITOR_DISABLE, LOW_BAND_SIGNAL_QUALITY_DISPATCH);

        /********************************************/
        /* STEP 5: AUTHORIZATION  DETAILED STATUS   */
        /********************************************/
        /* disable default status monitor to signal strength */
        rc_auth_detail = sxm_sxi8_status_monitor_dispatch(SXI8_STATUS_MONITOR_DISABLE, AUTHORIZATION_DETAILED_STATUS_DISPATCH);

        /* check the rc code */
        if (rc_aim != SXM_E_OK)
            rc = rc_aim;
        else if (rc_decoder != SXM_E_OK)
            rc = rc_decoder;
        else if (rc_highband != SXM_E_OK)
            rc = rc_highband;
        else if (rc_lowband != SXM_E_OK)
            rc = rc_lowband;
        else if (rc_auth_detail != SXM_E_OK)
            rc = rc_auth_detail;
        else
            rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
*
* \brief Updates audio content object with fields requested
*
* \param[in]  sid   sid to update
* \param[in]  mask  specifies which fields of audio object need updating
* \param[out] ret   audio object which will get populated with fields requested
*
* \retval SXM_E_OK     success
* \retval SXM_E_STATE  audio service is not started
* \retval SXM_E_FAULT  null argument provided
* \retval SXM_E_INVAL  invalid parameter provided
*
*******************************************************************************/
SXESDK_API int sxm_audio_update_content(ushort sid, int mask, SXMAudioContentObject *ret) {
    int rc = SXM_E_OK;
    SXMStatus local_status;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();

    LOCK(*apimutex);

    ENTER_API("(sid: %u, mask: %d, ret: %p)", sid, mask, ret);

    do {
        if (IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) {
            ERROR_API("Not started");
            rc = SXM_E_STATE;
        }

        if (ret == NULL) {
            ERROR_API("Return pointer is NULL");
            rc = SXM_E_FAULT;
            break;
        }

        if (sid >= SXM_ARCH_NUM_SIDS) {
            rc = SXM_E_INVAL;
            break;
        }
        /* update channel data if requested */
        UNLOCK(*apimutex);
        if ((mask & SXM_AUDIO_CONTENT_CHANNEL && sxm_audio_extract_channel(sid, &ret->channel) == SXM_E_OK)) {
            ret->valid |= SXM_AUDIO_CONTENT_CHANNEL;
        }
        //TODO: Service could be stopped in between apimutex unlock in sxm_audio_extract_channel() and this LOCK
        LOCK(*apimutex);

        /* update regular pad data if requested */
        if ((mask & SXM_AUDIO_CONTENT_PAD) && sxm_retrofit_extract_pad_for_sid(sid, &ret->pad) == SXM_E_OK) {
            /* pad data successfully updated and is valid */
            ret->valid |= SXM_AUDIO_CONTENT_PAD;
        }

        /* update extended pad data if requested */
        if ((mask & SXM_AUDIO_CONTENT_LAPAD) && sxm_retrofit_extract_lapad_for_sid(sid, &ret->lapad) == SXM_E_OK) {
            /* extended pad data successfully updated and is valid */
            ret->valid |= SXM_AUDIO_CONTENT_LAPAD;
        }

#if SXM_USE_PIX
        if ((sxm_pix_status(&local_status) == SXM_E_OK) && (local_status.service == SXM_SERVICE_OK)) {
            /* update pix information if requested */
            UNLOCK(*apimutex);
            if ((mask & SXM_AUDIO_CONTENT_PIX) && ret->pix && sxm_pix_extract_image(sid, ret->pad.pid, ret->pix) == SXM_E_OK) {
                /* pix information successfully updated and is valid */
                ret->valid |= SXM_AUDIO_CONTENT_PIX;
            }
            //TODO: Why this unlock/re-lock is needed?
            LOCK(*apimutex);
        }
#endif

    } while (FALSE);

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
*
* \brief Updates radio content object with fields requested
*
* \param[in]  mask  specifies which fields of radio object need updating
* \param[out] ret   radio object which will get populated with fields requested
*
* \retval SXM_E_OK     success
* \retval SXM_E_STATE  audio service is not started
* \retval SXM_E_FAULT  null argument provided
*
*******************************************************************************/
SXESDK_API int sxm_audio_update_radio_all(int mask, SXMAudioRadioAllObject *ret) {
    int rc = SXM_E_OK;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();
    SXMMutex_t *radiomutex = get_audio8_service_radio_mutex();

    LOCK(*apimutex);

    ENTER_API("(mask: %d, ret: %p)", mask, ret);

    if (IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */
    else if (!ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;
    } else {
        /* update the filed as it done for regular extraction */
        LOCK(*radiomutex);
        ret->updated = service->radio;
        UNLOCK(*radiomutex);

        /* update radio information if requested */
        if ((mask & SXM_AUDIO_RADIO_RADIO) && sxm_sxi_extract_radio(&ret->radio) == SXM_E_OK) {
            /* radio fields data successfully updated and is valid */
            ret->valid |= SXM_AUDIO_RADIO_RADIO;
        }
        /* update factory activation package  */
        if (mask & SXM_AUDIO_RADIO_PACKAGE) {
            /* update factory activation retro package */
            if (sxm_sxi_extract_package(&ret->package) == SXM_E_OK) {
               /* package fields data successfully updated and is valid */
               ret->valid |= SXM_AUDIO_RADIO_PACKAGE;
            }
            /* update factory activation retro package */
            if (sxm_audio_extract_retro_package(&ret->retroPackage) == SXM_E_OK) {
                /* package fields data successfully updated and is valid */
                ret->valid |= SXM_AUDIO_RADIO_PACKAGE;
            }
        }
        /* update subscription information if requested */
        if ((mask & SXM_AUDIO_RADIO_SUBS) && sxm_audio_build_subscription_object(&ret->subscription) == SXM_E_OK) {
            /* subscription fields data successfully updated and is valid */
            ret->valid |= SXM_AUDIO_RADIO_SUBS;
        }

         /* extract the CAP FW Op object from the subscription */
        if((mask & SXM_AUDIO_RADIO_CAP_INOP_UPDATE) && sxm_audio_get_capfwop(&ret->CAPStatus) == SXM_E_OK) {
                 ret->valid |= SXM_AUDIO_RADIO_CAP_INOP_UPDATE;
         }

        /* update time information if requested */
        if ((mask & SXM_AUDIO_RADIO_TIME) && sxm_audio_build_time_object(&ret->time) == SXM_E_OK) {
            /* time fields data successfully updated and is valid */
            ret->valid |= SXM_AUDIO_RADIO_TIME;
        }
        /* update display information if requested */
        if ((mask & SXM_AUDIO_RADIO_DISPLAY) && sxm_sxi_extract_display(&ret->display) == SXM_E_OK) {
            /* display fields data successfully updated and is valid */
            ret->valid |= SXM_AUDIO_RADIO_DISPLAY;
        }
        /* update signal information if requested */
        if ((mask & SXM_AUDIO_RADIO_SIGNAL) && sxm_sxi_extract_signal(&ret->signal) == SXM_E_OK) {
            /* signal fields data successfully updated and is valid */
            ret->valid |= SXM_AUDIO_RADIO_SIGNAL;
        }
        /* update events reported by the module */
        if ((mask & SXM_AUDIO_RADIO_EVENT) && sxm_sxi_extract_event(&ret->event) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_EVENT;
        }

        /* update the authorization status */
        if ((mask & SXM_AUDIO_RADIO_AUTH_STATUS) && sxm_sxi_extract_auth_status(&ret->auth_status) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_AUTH_STATUS;
        }

        /* update the authorization detail status */
        if ((mask & SXM_AUDIO_RADIO_AUTH_DETAILED_STATUS) && sxm_sxi_extract_auth_detailed_status(&ret->auth_detailed_status) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_AUTH_DETAILED_STATUS;
        }

        /* update the SMCU Update detail status */
        if ((mask & SXM_AUDIO_RADIO_SMCU_FW_UPDATE) && sxm_smcu_extract_apply_status(&ret->smcu_update) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_SMCU_FW_UPDATE;
        }

        /* update the CUDS Update detail status */
        if ((mask & SXM_AUDIO_RADIO_CUDS_FW_UPDATE) && sxm_cuds_extract_apply_status(&ret->cuds_update) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_CUDS_FW_UPDATE;
        }

        /* update modue temperature status */
        if ((mask & SXM_AUDIO_RADIO_MOD_TEMP_UPDATE) && sxm_sxi_extract_mod_temp_status(&ret->mod_temp_status) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_MOD_TEMP_UPDATE;
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Perform channel lock state change callbacks
 *
 * \param[in] set  lock object data to be set
 *
 * \retval NONE
 *
 *******************************************************************************/
static void sxm_audio_do_ch_attrib_change_callbacks(UINT8 *attribChangeMap) {
    int i, j, sid, size;

    size = (LOCKED_CHANNELS_SIZE_INT * sizeof(UINT32)) - 1;

    /* generate callback for each changed sid */
    for (i = size; i >= 0; i--) {
        for (j = 0; (j < 8) && attribChangeMap[i]; j++) {
            if (attribChangeMap[i] & (1 << j)) {
                attribChangeMap[i] &= (UINT8)(~((1 << j)));
                sid = j + ((size - i) * 8);
                sxm_audio_basic_callback(BASIC_CHANNEL_UPDATE_CALLBACK, SXM_SXI8_CHANNEL_PACK(SXM_SXI8_CHANNEL_UDPATED, sid));
            }
        }
    }
}

/***********************************************************************//**
 *
 * \brief Receive files from Application and start Update process.
 *
 * \param[in] pCPPFile  pointer to a COP file to update or NULL.
 * \param[in] pCAPFile  pointer to a CAP file to update or NULL.
 * \param[out] ret      pointer to user provided return code structure used
 *                      to indicate status for each file.
 * \param[in] callback  pointer to a user-defined callback or NULL.
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  SMCU service did not start or Update already done, cannot do another
 * \retval SXM_E_FAULT  An invalid pointer was passed in or callback needed but not provided
 * \retval SXM_E_INVAL  Update file validation failed
 * \retval SXM_E_PIPE   Update file operation failed
 *
 * \note The callback parameter will be set to NULL under normal operating 
 * conditions. If updating the module from a USB stick and SXe audio is not
 * running then a user-defined callback must be defined in order to be 
 * notified when the update is complete.
 * If an SXM_E_PIPE or SXM_E_INVAL error is returned then the user may read
 * the values in the parameter *ret to determine what failed. The structure
 * has the members COPResult and CAPResult which will have codes indicating
 * which files, if any, were successful. Codes for SXM_E_PIPE are:
 * \retval SXM_E_OK         file is valid
 * \retval SXM_E_NOENT      file could not be opened
 * \retval SXM_E_PIPE       file operation failed
 * Codes for SXM_E_INVAL are:
 * \retval SXM_E_NOMEM      failed, memory could not be allocated
 *
 ************************************************************************/
SXESDK_API INT32 sxm_audio_update_host_apply(const char *pCOPFile, 
                                             const char *pCAPFile, 
                                             SXM_AUDIO_UPDATE_VALID *ret, 
                                             void(*callback)(INT32, INT32)) {
    INT32 rc = SXM_E_OK;
    Audio8Service *service = get_audio8_service_object();
    void *audio_callback = get_audio8_smcu_callback();
    void *smcu_callback = get_smcu_callback();
    UINT32 debugLevel;
    SXMStatus smcuStatus;
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();

    LOCK(*apimutex);

    do {
        if (((pCOPFile == NULL) && (pCAPFile == NULL)) || (ret == NULL)) {
            rc = SXM_E_FAULT;
            break;
        }

        /* if smcu already running then do not allow another to start */
        sxm_smcu_status(&smcuStatus);
        if (smcuStatus.service == SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
            break;
        }

        /* if the audio service is not running then there must be a defined callback function
           and the debug level will be set to a default setting of OFF */
        if (IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) {
            if (callback == NULL) {
                rc = SXM_E_FAULT;
                break;
            }
            debugLevel = 0;
            /* audio not running, register the non-audio smcu callback */
            sxm_smcu_register_audio_callback((void(*)(INT32,INT32))smcu_callback);
        }
        /* if the audio service is running then inherit its debug level */
        else {
           debugLevel = service->debug_level;
           /* audio running, register the audio smcu callback */
           sxm_smcu_register_audio_callback((void(*)(INT32, INT32))audio_callback);
        }
        /* initialize to no entry as nothing has happened yet */
        ret->CAPResult = SXM_E_NOENT;
        ret->COPResult = SXM_E_NOENT;

        /* start the SMCU service and register the notification callback */
        rc = sxm_smcu_start(callback, debugLevel);
        if (rc != SXM_E_OK) {
            rc = SXM_E_STATE;
            break;
        }

        /* start the update process */
        rc = sxm_smcu_write_file(pCOPFile, pCAPFile, ret);
        if (rc != SXM_E_OK) {
            break;
        }
    } while (FALSE);

    UNLOCK(*apimutex);

    return rc;
}

#endif /* SXM_USE_GEN8 */

