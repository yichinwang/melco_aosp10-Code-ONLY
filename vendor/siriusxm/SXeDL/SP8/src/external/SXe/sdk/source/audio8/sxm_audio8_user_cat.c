
/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*****************************************************************************//**
 * \file sxm_audio8_usercat.c
 * $Author(s):     Eugene Lopatukhin/Sergei Morenkov/Victor Abreu $
 * \date 04/7/2017
 *
 * Implementation of the SiriusXM SDK GEN8 user category extraction API's.
 ********************************************************************************/
#include "sxm_build.h"

#define DEBUG_TAG "audio8"

#if (SXM_USE_GEN8)
#include "sxm_audio8_internal.h"
#include "sxm_audio8.h"
#include "sxm_gmd.h"
#include <gmd/sxm_gmd_internal.h>
#include "util/sxm_audio_util_internal.h"

 /*******************************************************************************//**
  *
  * \brief Extracts user category object with optional filtration of subscribed channels only
  *
  * The returned object lists the SIDs that are part of that user category.
  * For SXM-defined categories, each SID is a member of zero or one category.
  * A SID may be a member of multiple user categories at the same time.
  *
  * \param[in]  category  category number corresponding to the one extracted
  * \param[out] ret       pointer to category object which will get populated
  * \param[in]  subscribedSidOnlyFilter   include only subscribed sid's in data
  *
  * \retval SXM_E_OK     success
  * \retval SXM_E_NOENT  No entries
  *
  *******************************************************************************/
SXESDK_INTERNAL_API int sxm_audio_extract_category_filtered_user(byte category, SXMAudioCategoryObject *ret, BOOL subscribedSidOnlyFilter) {
    UINT8 catOffset = (UINT8)(category - USER_CATID_MIN_NUM);
    UINT16 i, sid, ch;
    UINT8 *pSidMap;
    UINT8 sidMapWithSubVectorApplied[CH_AVAIL_MAP_SIZE_BYTES];
    int  rc = SXM_E_OK;
    SXMMutex_t *dataMutex = get_audio8_service_data_mutex();
    Audio8Service *service = get_audio8_service_object();

    LOCK(*dataMutex);

    /* assume invalid */
    ret->valid = FALSE;
    ret->count = 0;

    do {
        /* make sure user category was set up and have subscription vector */
        if (service->userCatInfoAll.userCatInfo[catOffset].valid && service->chMapValid) {
            if (subscribedSidOnlyFilter == TRUE) {
                /* apply subscription verctor */
                for (i = 0; i < sizeof(service->chMapInfo.chAvailMap); i++) {
                    sidMapWithSubVectorApplied[i] = service->chMapInfo.chAvailMap[i] & service->userCatInfoAll.userCatInfo[catOffset].sids[i];
                }
                pSidMap = sidMapWithSubVectorApplied;
            } else {
                /* do not apply subcritpion vector and use sid map as is */
                pSidMap = service->userCatInfoAll.userCatInfo[catOffset].sids;
            }

            /* populate user category id and name */
            ret->cat.id = service->userCatInfoAll.userCatInfo[catOffset].userCatId;
            strcpy(ret->cat.cats, service->userCatInfoAll.userCatInfo[catOffset].catl);
            strcpy(ret->cat.catm, service->userCatInfoAll.userCatInfo[catOffset].catl);
            strcpy(ret->cat.catl, service->userCatInfoAll.userCatInfo[catOffset].catl);

            /* populate user category sid/channel list */
            for (sid = 1; sid < SXM_ARCH_NUM_SIDS; sid++) {
                if (IS_BIT_SET_IN_MAP(sid, pSidMap, sizeof(service->chMapInfo.chAvailMap))) {
                    if (sxm_wbmd_ch_entry_extract_channel_value(sid, &ch) == SXM_E_OK) {
                        ret->idsid[ret->count].sid = sid;
                        ret->idsid[ret->count].id = ch;
                        ret->count++;
                    }
                }
            }

            /* retrieve category image if the app provides memory for it */
            if (ret->background != NULL) {
                if ((rc = sxm_bcatimage_extract_default_image(ret->background)) != SXM_E_OK) {
                    break;
                }
            }

            /* got this far category is valid */
            ret->valid = TRUE;
        } else {
            rc = SXM_E_NOENT;
        }
    } while (0);

    UNLOCK(*dataMutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts channel Id List for user category
 *
 * This function extracts channel Id List for user cat which includes channel number (id),
 * SID, CatID, channel attriubutes.
 *
 * \param[in]  category  category for which channel list is extracted
 * \param[out] ret       pointer to channel list object which will get populated
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_NOENT  channel list is empty
 *
 *******************************************************************************/
SXESDK_INTERNAL_API int sxm_audio_extract_channel_id_list_user(byte category, SXMAudioChannelIdList *ret) {
    UINT8 catOffset = (UINT8)(category - USER_CATID_MIN_NUM);
    UINT16 sid, ch;
    UINT8 attrib;
    int  rc = SXM_E_OK;
    SXMMutex_t *dataMutex = get_audio8_service_data_mutex();
    Audio8Service *service = get_audio8_service_object();

    LOCK(*dataMutex);

    do {
        /* make sure user category was set up  */
        if (service->userCatInfoAll.userCatInfo[catOffset].valid) {
            ret->count = 0;
            /* populate user category sid/channel list */
            for (sid = 1; sid < SXM_ARCH_NUM_SIDS; sid++) {
                if (IS_BIT_SET_IN_MAP(sid, service->userCatInfoAll.userCatInfo[catOffset].sids, USER_CAT_SID_MAP_BYTES)) {

                    if ((sxm_wbmd_ch_entry_extract_channel_value(sid, &ch) == SXM_E_OK) &&
                        (sxm_wbmd_ch_extract_channel_attributes(sid, &attrib) == SXM_E_OK)) {

                        ret->chn[ret->count].id = ch;
                        ret->chn[ret->count].sid = sid;
                        ret->chn[ret->count].catid = category;
                        ret->chn[ret->count].attr = attrib;
                        ret->count++;
                    }
                }
            }
        } else {
            rc = SXM_E_NOENT;
        }
    } while (0);

    UNLOCK(*dataMutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts Channel Id Name list for user category
 *
 * This function extracts channel Id Name List which includes channel number (id),
 * SID, CatID, channel attriubutes, and channel name.
 *
 * \param[in]  category  user ategory for which channel list is extracted
 * \param[out] ret       pointer to channel list object which will get populated
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_NOENT  channel list is empty
 *
 *******************************************************************************/
SXESDK_INTERNAL_API int sxm_audio_extract_channel_id_name_list_user(byte category, SXMAudioChannelIdNameList *ret) {
    UINT8 catOffset = (UINT8)(category - USER_CATID_MIN_NUM);
    UINT16 sid;
    UINT8 attrib;
    SXM_WBMD_CHANNEL_ENTRY ch;
    int  rc = SXM_E_OK;
    SXMMutex_t *dataMutex = get_audio8_service_data_mutex();
    Audio8Service *service = get_audio8_service_object();

    LOCK(*dataMutex);

    do {
        /* make sure user category was set up  */
        if (service->userCatInfoAll.userCatInfo[catOffset].valid) {
            ret->count = 0;
            /* populate user category sid/channel list */
            for (sid = 1; sid < SXM_ARCH_NUM_SIDS; sid++) {
                if (IS_BIT_SET_IN_MAP(sid, service->userCatInfoAll.userCatInfo[catOffset].sids, USER_CAT_SID_MAP_BYTES)) {

                    if ((sxm_wbmd_ch_entry_extract_ch(sid, &ch) == SXM_E_OK) &&
                        (sxm_wbmd_ch_extract_channel_attributes(sid, &attrib) == SXM_E_OK)) {

                        ret->chn[ret->count].id = ch.chnNum;
                        ret->chn[ret->count].sid = sid;
                        ret->chn[ret->count].catid = category;
                        ret->chn[ret->count].attr = attrib;
                        strcpy(ret->chn[ret->count].namel, ch.chnName);
                        ret->count++;
                    }
                }
            }
        } else {
            rc = SXM_E_NOENT;
        }
    } while (0);

    UNLOCK(*dataMutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Adds user categories to category list provided with optional filtration of subscribed channels only
 *
 * The routine returns a bitmap of valid (in-use) categories.
 * This can be used to select one of sixty four categories for display.
 *
 * \param[out] map  category map
 * \param[in]  subscribedSidOnlyFilter   include only subscribed sid's in data
 *
 *******************************************************************************/
SXESDK_INTERNAL_API void sxm_audio_extract_category_list_filtered_user_add(SXMAudioCategoryList *ret, BOOL subscribedSidOnlyFilter) {
    int i, sid;
    UINT8 attr;
    BOOL addUserCat = FALSE;
    SXMMutex_t *dataMutex = get_audio8_service_data_mutex();
    Audio8Service *service = get_audio8_service_object();

    LOCK(*dataMutex);
    for (i = 0; i < NUM_OF_USER_CATS; i++) {
        /* make sure user category was set up  */
        if (service->userCatInfoAll.userCatInfo[i].valid) {
            /* assume dont't add */
            addUserCat = FALSE;
            /* make sure at least one sid in cat is subscribed */
            for (sid = 1; sid < SXM_ARCH_NUM_SIDS; sid++) {
                /* check if sid in user cat */
                if (IS_BIT_SET_IN_MAP(sid, service->userCatInfoAll.userCatInfo[i].sids, USER_CAT_SID_MAP_BYTES)) {

                    if (subscribedSidOnlyFilter) {
                        /* get attributes for sid */
                        if (sxm_wbmd_ch_extract_channel_attributes((UINT16)sid, &attr) == SXM_E_OK) {

                            /* if at least 1 SID is defined as valid then include this category in the list */
                            if (((attr & SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE) == 0) &&
                                ((attr & SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED) == 0) || (attr & SXI_CHAN_ATTRIBUTE_FREE_TO_AIR)) {
                                addUserCat = TRUE;
                                break;
                            }
                        }
                    } else {
                        addUserCat = TRUE;
                        break;
                    }
                }
            }
            /* add user cat if met criteria to be added to the category list */
            if (addUserCat) {
                ret->cat[ret->count].id = service->userCatInfoAll.userCatInfo[i].userCatId;
                strcpy(ret->cat[ret->count].cats, service->userCatInfoAll.userCatInfo[i].catl);
                strcpy(ret->cat[ret->count].catm, service->userCatInfoAll.userCatInfo[i].catl);
                strcpy(ret->cat[ret->count].catl, service->userCatInfoAll.userCatInfo[i].catl);
                ret->count++;
            }
        }
    }
    UNLOCK(*dataMutex);
}

/* sort compare routine by channel #'s */
static int id_entry_compare(const void * v1, const void * v2) {
    return (int)((SXM_WBMD_ID*)v1)->chnNum - (int)((SXM_WBMD_ID*)v2)->chnNum;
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
 * This function handles extraction all channel attributes in a user given category, override and pSidMap.
 *
 * \param[in]  catId                  The user category identifier is an input parameter and it is to select only channels that
 *                                    belongs to the given category.
 *
 * \param [in]  overRides             The overRides parameter is an input parameter and it is used to select mature/XL channels.
 *                                    Same filtering also applies to LOCKED/SKIPPED channels as described above.
 *
 * \param[in]  pSidMap                The pSidMap is input parameter and it is a bitfield array with one bit position assigned to
 *                                    each SID. A '1' in a SID bit position will indicate the SID for that bit position should be
 *                                    included in the returned channel attribute list and a '0' will indicate the SID for that bit position
 *                                    should NOT be included in the returned channel attribute list.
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
 * \retval SXM_E_NOENT  no entries in the channel table
 *
 ********************************************************************************/
SXESDK_INTERNAL_API INT32 sxm_audio_ch_wattr_sort_chnum_sidmap_extract_user(UINT8 catId, UINT8 overRides, UINT8 *pSidMap, UINT16 *pChNumRet, SXM_WBMD_CHANNEL_ATTR *ret) {
    INT32 rc = SXM_E_OK;
    UINT8 catOffset = (UINT8)(catId - USER_CATID_MIN_NUM);
    UINT16 sid;
    UINT8 attrib;
    SXM_WBMD_CHANNEL_ENTRY ch;
    SXMMutex_t *dataMutex = get_audio8_service_data_mutex();
    Audio8Service *service = get_audio8_service_object();

    LOCK(*dataMutex);

    if ((ret == NULL) || (pChNumRet == NULL) || (pSidMap == NULL)) {
        rc = SXM_E_FAULT;
    }
    /* make sure user category was set up  */
    else if (service->userCatInfoAll.userCatInfo[catOffset].valid) {
        *pChNumRet = 0;
        /* populate user category sid/channel list */
        for (sid = 1; sid < SXM_ARCH_NUM_SIDS; sid++) {
            if (IS_BIT_SET_IN_MAP(sid, service->userCatInfoAll.userCatInfo[catOffset].sids, USER_CAT_SID_MAP_BYTES)) {

                /* get channel information */
                if ((sxm_wbmd_ch_entry_extract_ch(sid, &ch) == SXM_E_OK) &&
                    (sxm_wbmd_ch_extract_channel_attributes(sid, &attrib) == SXM_E_OK)) {

                    /*  Is  mature  content allowed ? */
                    if ((overRides & SXI_OVERRIDE_MATURE_ENABLED) ||
                        (!(ISBITSET(ch.valid, SXM_CH_XL_VALID))) ||
                        (!(ch.xL))) {

                        /* check if locked and skipped content allowed */
                        if (sxm_audio_util_is_locked_and_skipped_content_allowed(sid, overRides)) {

                            /* is subscribed  ?*/
                            if (IS_BIT_SET_IN_MAP(sid, pSidMap, CH_AVAIL_MAP_SIZE_BYTES)) {

                                /* get info for each sid */
                                ret->id[*pChNumRet].sid = sid;
                                ret->id[*pChNumRet].chnNum = ch.chnNum;
                                ret->id[*pChNumRet].catId = catId;
                                ret->id[*pChNumRet].wAttr = attrib;

                                (*pChNumRet)++;
                            }
                        }
                    }
                }
            }
        }
    }
    else {
        rc = SXM_E_NOENT;
    }

    UNLOCK(*dataMutex);

    /* do we need to sort by channel #'s */
    if ((rc == SXM_E_OK) && ((*pChNumRet) > 1)) {
        qsort(ret->id, *pChNumRet, sizeof(ret->id[0]), &id_entry_compare);
    }

    return rc;
}

#endif /* SXM_USE_GEN8 */

