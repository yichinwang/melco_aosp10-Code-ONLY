
/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*****************************************************************************//**
 * \file sxm_audio8_extract.c
 * $Author(s):     Eugene Lopatukhin/Sergei Morenkov/Victor Abreu $
 * \date 04/7/2017
 *
 * Implementation of the SiriusXM SDK GEN8 audio extraction API's.
 ********************************************************************************/


#include "sxm_build.h"

#define DEBUG_TAG "audio8"

#if (SXM_USE_GEN8)
#include "sxm_audio8_internal.h"
#include "sxm_audio8.h"
#include "sxm_gmd.h"
#include <gmd/sxm_gmd_internal.h>
#include "util/sxm_audio_util_internal.h"
#include <util/sxm_retrofit.h>
#include <smcu8/sxm_smcu8_internal.h>
#include <cuds8/sxm_cuds8_internal.h>
#include <wbmd/sxm_wbmd_ch_internal.h>
#include <wbmd/sxm_wbmd_cat_internal.h>


static int sxm_audio_extract_channel_browse_generic(CHAN_BROWSE_TYPE browseType, 
                                                    UINT16 chidOrSid, 
                                                    UINT8 catId, 
                                                    UINT8 overrides, 
                                                    SXMAudioContentObject *ret);

static INT32 sxm_audio_extract_channel_wbmd_internal(ushort sid,
                                                     SXMAudioChannelObjectWbmd *ret,
                                                     BOOL subscribedSidOnlyFilter,
                                                     UINT8 bckgnd);

static INT32 sxm_audio_extract_content_wbmd_data(ushort sid,
                                                 SXMAudioContentObjectWbmd *ret,
                                                 BOOL subscribedSidOnlyFilter,
                                                 UINT8 bckgnd,
                                                 CACHE_TYPE_SPECIFIER cacheType);

/*******************************************************************************//**
*
* \brief Gets last tuned SID
*
* \param[out] sid  user-provided memory to store the last tuned SID
*
* \retval SXM_E_OK       success
* \retval SXM_E_STATE    audio service is not started
* \retval SXM_E_FAULT    NULL argument provided
*
*******************************************************************************/
SXESDK_API INT32 sxm_audio_extract_sid(UINT16 *sid) {
    SXMResultCode rc;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();

    LOCK(*apimutex);

    ENTER_API("(ret: %p, SID: %d)", sid, get_last_tune_sid());

    /* for robustness, initialize the count */
    if (sid == NULL) {
        rc = SXM_E_FAULT;
    } else if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
        /* service is not started */
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    } else {
        *sid = get_last_tune_sid();
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(*apimutex);
    return rc;
}

/*******************************************************************************//**
*
* \brief Extracts SXM Audio Channel Object according to specified browsing criteria
*
* \param[in]  browseType  type of channel browsing performed
* \param[in]  chidOrSid   depending on browsing type this can be either channel or sid
* \param[in]  catId       category identifier used for some of the browsing.
* \param[in]  overrides   for channel browsing filters. Applies to every type of browsing specified by browseType
* \param[out] ret         SXMAudioContentObject
*
* The following browse types are supported:
*
* browseType value              | Description
* ----------------------------- | -----------
* BROWSE_BY_SID                 | browse the SID specified in the \a ChanIDorSid parameter
* BROWSE_BY_CHANID              | browse the ChanID specified in the \a ChanIDorSid parameter
* BROWSE_NEXT_CHAN_IN_CAT       | browse next accessible channel in the specified category relative to specified channel number
* BROWSE_PREV_CHAN_IN_CAT       | browse previous accessible channel in the specified category relative to specified channel number
* BROWSE_FIRST_CHAN_IN_NEXT_CAT | browse first channel in the next category containing accessible channels
* BROWSE_FIRST_CHAN_IN_PREV_CAT | browse first channel in the prev category containing accessible channels
*
* The following \a chidOrSid meanings are specified based on \a browseType value:
*
* browseType value              | chidOrSid meaning
* ----------------------------- | -----------------
* BROWSE_BY_SID                 | specifies sid
* BROWSE_BY_CHANID              | specifies channel number
* BROWSE_NEXT_CHAN_IN_CAT       | specifies channel number
* BROWSE_PREV_CHAN_IN_CAT       | specifies channel number
* BROWSE_FIRST_CHAN_IN_NEXT_CAT | don't care
* BROWSE_FIRST_CHAN_IN_PREV_CAT | don't care
*
* The following \a catId meanings are specified based on \a browseType value:
*
* browseType value              | catId meaning
* ----------------------------- | -----------------
* BROWSE_BY_SID                 | don't care
* BROWSE_BY_CHANID              | don't care
* BROWSE_NEXT_CHAN_IN_CAT       | specifies category being browsed
* BROWSE_PREV_CHAN_IN_CAT       | specifies category being browsed
* BROWSE_FIRST_CHAN_IN_NEXT_CAT | specifies reference category for next category to be browsed
* BROWSE_FIRST_CHAN_IN_PREV_CAT | specifies reference category for previous category to be browsed
*
* \retval SXM_E_OK     success
* \retval SXM_E_STATE  audio service is not started
* \retval SXM_E_FAULT  null argument provided
* \retval SXM_E_INVAL  invalid parameter provided
* \retval SXM_E_NOENT  no entry found
*
* \note
* \a catId value of \b CAT_ID_TO_BROWSE_ALL_AVAIL_CHAN_CATEGORY is used to specify
* all channels category. It applies to \b BROWSE_NEXT_CHAN_IN_CAT and
* \b BROWSE_PREV_CHAN_IN_CAT only.
*
* \note This function requires application to pass overrides. This function is for
*       Legacy systems that do not wish to change code.
*
*******************************************************************************/
SXESDK_API int sxm_audio_extract_channel_browse(CHAN_BROWSE_TYPE browseType, UINT16 chidOrSid, UINT8 catId,
                                                UINT8 overrides, SXMAudioContentObject *ret) {

    int rc = SXM_E_OK;
    Audio8Service *service = get_audio8_service_object();

    if (service != NULL) {
        sxm_audio8_set_overrides(overrides);
    }
    rc = sxm_audio_extract_channel_browse_generic(browseType, chidOrSid, catId, overrides, ret);
    return rc;
}


/*******************************************************************************//**
*
* \brief Extracts SXM Audio Channel Object according to specified browsing criteria
*
* \param[in]  browseType  type of channel browsing performed
* \param[in]  chidOrSid   depending on browsing type this can be either channel or sid
* \param[in]  catId       category identifier used for some of the browsing.
* \param[in]  overrides   for channel browsing filters. Applies to every type of browsing specified by browseType
* \param[out] ret         SXMAudioContentObject
*
* The following browse types are supported:
*
* browseType value              | Description
* ----------------------------- | -----------
* BROWSE_BY_SID                 | browse the SID specified in the \a ChanIDorSid parameter
* BROWSE_BY_CHANID              | browse the ChanID specified in the \a ChanIDorSid parameter
* BROWSE_NEXT_CHAN_IN_CAT       | browse next accessible channel in the specified category relative to specified channel number
* BROWSE_PREV_CHAN_IN_CAT       | browse previous accessible channel in the specified category relative to specified channel number
* BROWSE_FIRST_CHAN_IN_NEXT_CAT | browse first channel in the next category containing accessible channels
* BROWSE_FIRST_CHAN_IN_PREV_CAT | browse first channel in the prev category containing accessible channels
*
* The following \a chidOrSid meanings are specified based on \a browseType value:
*
* browseType value              | chidOrSid meaning
* ----------------------------- | -----------------
* BROWSE_BY_SID                 | specifies sid
* BROWSE_BY_CHANID              | specifies channel number
* BROWSE_NEXT_CHAN_IN_CAT       | specifies channel number
* BROWSE_PREV_CHAN_IN_CAT       | specifies channel number
* BROWSE_FIRST_CHAN_IN_NEXT_CAT | don't care
* BROWSE_FIRST_CHAN_IN_PREV_CAT | don't care
*
* The following \a catId meanings are specified based on \a browseType value:
*
* browseType value              | catId meaning
* ----------------------------- | -----------------
* BROWSE_BY_SID                 | don't care
* BROWSE_BY_CHANID              | don't care
* BROWSE_NEXT_CHAN_IN_CAT       | specifies category being browsed
* BROWSE_PREV_CHAN_IN_CAT       | specifies category being browsed
* BROWSE_FIRST_CHAN_IN_NEXT_CAT | specifies reference category for next category to be browsed
* BROWSE_FIRST_CHAN_IN_PREV_CAT | specifies reference category for previous category to be browsed
*
* \retval SXM_E_OK     success
* \retval SXM_E_STATE  audio service is not started
* \retval SXM_E_FAULT  null argument provided
* \retval SXM_E_INVAL  invalid parameter provided
* \retval SXM_E_NOENT  no entry found
*
* \note
* \a catId value of \b CAT_ID_TO_BROWSE_ALL_AVAIL_CHAN_CATEGORY is used to specify
* all channels category. It applies to \b BROWSE_NEXT_CHAN_IN_CAT and
* \b BROWSE_PREV_CHAN_IN_CAT only.
*
* \note This function does not require application to pass overrides. This is the
*       prefered method for tuning a SID.
*
*******************************************************************************/
SXESDK_API int sxm_audio_extract_channel_browse_ex(CHAN_BROWSE_TYPE browseType, UINT16 chidOrSid, UINT8 catId, SXMAudioContentObject *ret) {

    int rc = SXM_E_OK;
    Audio8Service *service = get_audio8_service_object();

    if (service != NULL) {
        rc = sxm_audio_extract_channel_browse_generic(browseType, chidOrSid, catId, sxm_audio8_get_overrides(), ret);
    } else {
        rc = SXM_E_STATE;
    }
    return rc;
}

static int sxm_audio_extract_channel_browse_generic(CHAN_BROWSE_TYPE browseType, UINT16 chidOrSid, UINT8 catId,
                                                    UINT8 overrides, SXMAudioContentObject *ret) {

    int rc = SXM_E_OK;
    UINT16 sid;
    int i;
    BOOL found = FALSE;
    SXMModuleChannelStatusDispatch chStatus;
    SXM_WBMD_CHANNEL_ATTR chAttrib;
    UINT16 chAttribCount;
    Audio8Service *service = get_audio8_service_object();

    ENTER_API("(browseType: %d, chidOrSid: %u, catId: %u, overrides: %u, ret: %p)",
              browseType, chidOrSid, catId, overrides, ret);

    /* validate service running ok */
    if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */
    else if (!ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;
    } else if (browseType >= BROWSE_TYPE_MAX) {
        ERROR_API("Invalid browseType: %d", browseType);
        rc = SXM_E_INVAL;
    }
    /* validate chidOrSid is valid for type of browsing requested */
    else if (((browseType == BROWSE_BY_SID) && ((chidOrSid == 0) || (chidOrSid > SXI_SP_MAX_SID))) ||
        ((browseType == BROWSE_BY_CHANID) && (chidOrSid > SXI_SP_MAX_CHANID))) {
        ERROR_API("Invalid browseType (%d) and chidOrSid (%u)", browseType, chidOrSid);
        rc = SXM_E_INVAL;
    }
    /* validate chidOrSid and catID is valid for type of browsing requested */
    else if (((browseType == BROWSE_NEXT_CHAN_IN_CAT) || (browseType == BROWSE_PREV_CHAN_IN_CAT)) &&
        ((chidOrSid > SXI_SP_MAX_CHANID) || (((catId == 0) || (catId > SXM_WBMD_CAT_MAX_NUM + NUM_OF_USER_CATS)) && (catId != SXM_WBMD_CAT_ALL_NUM)))) {
        ERROR_API("Invalid browseType (%d), chidOrSid (%u) and catId (%u)",
                  browseType, chidOrSid, catId);
        rc = SXM_E_INVAL;
    }
    /* validate cat id is valid for type of browsing requested */
    else if (((browseType == BROWSE_FIRST_CHAN_IN_NEXT_CAT) || (browseType == BROWSE_FIRST_CHAN_IN_PREV_CAT)) &&
        (!IS_IN_RANGE(catId, SXI_CATID_MIN_NUM, SXI_CATID_MAX_NUM))) {
        ERROR_API("Invalid browseType (%d) and catId (%u)",
                  browseType, catId);
        rc = SXM_E_INVAL;
    }
    /* all parameter validation passed */
    else {
        switch (browseType) {
            case BROWSE_BY_SID:
                /* make sure ok to browse when checked against overrides */
                if (sxm_audio_is_channel_ok_to_browse_sid(chidOrSid, overrides)) {
                    /* get content for sid */
                    if (sxm_audio_extract_content(chidOrSid, ret) == SXM_E_OK) {
                        found = TRUE;
                    }
                }
                break;
            case BROWSE_BY_CHANID:
                /* make sure ok to browse when checked against overrides */
                if (sxm_audio_is_channel_ok_to_browse_ch(chidOrSid, overrides, &sid)) {
                    /* get content for sid */
                    if (sxm_audio_extract_content(sid, ret) == SXM_E_OK) {
                        found = TRUE;
                    }
                }
                break;
            case BROWSE_NEXT_CHAN_IN_CAT:
                if (sxm_sxi8_channel_status_dispatch_extract(&chStatus) == SXM_E_OK) {
                    
                    rc = sxm_audio_extract_ch_wattr_sort_chnum(catId, overrides, (UINT8 *)chStatus.chAvailMap, &chAttribCount, &chAttrib);

                    if (rc == SXM_E_OK) {
                        if (sxm_get_sid_to_tune(chidOrSid, &sid, FALSE, TRUE, chAttribCount, &chAttrib)) {
                            /* get content for sid */
                            if (sxm_audio_extract_content(sid, ret) == SXM_E_OK) {
                                found = TRUE;
                            }
                        }
                    }
                }

                break;
            case BROWSE_PREV_CHAN_IN_CAT:
                if (sxm_sxi8_channel_status_dispatch_extract(&chStatus) == SXM_E_OK) {

                    rc = sxm_audio_extract_ch_wattr_sort_chnum(catId, overrides, (UINT8 *)chStatus.chAvailMap, &chAttribCount, &chAttrib);

                    if (rc == SXM_E_OK) {
                        if (sxm_get_sid_to_tune(chidOrSid, &sid, FALSE, FALSE, chAttribCount, &chAttrib)) {
                            /* get content for sid */
                            if (sxm_audio_extract_content(sid, ret) == SXM_E_OK) {
                                found = TRUE;
                            }
                        }
                    }
                }
                break;
            case BROWSE_FIRST_CHAN_IN_NEXT_CAT:
                /* search till find channel going up in cats */
                for (i = 1; i <= SXM_WBMD_CAT_MAX_NUM + NUM_OF_USER_CATS; i++) {

                    if (++catId == (SXM_WBMD_CAT_MAX_NUM + NUM_OF_USER_CATS + 1)) {
                        catId = 1;
                    }
                    if (sxm_sxi8_channel_status_dispatch_extract(&chStatus) == SXM_E_OK) {

                        rc = sxm_audio_extract_ch_wattr_sort_chnum(catId, overrides, (UINT8 *)chStatus.chAvailMap, &chAttribCount, &chAttrib);

                        if (rc == SXM_E_OK && chAttribCount) {
                            /* get content for sid */
                            if (sxm_audio_extract_content(chAttrib.id[0].sid, ret) == SXM_E_OK) {
                                found = TRUE;
                                break;
                            }
                        }
                    }
                }
                break;
            case BROWSE_FIRST_CHAN_IN_PREV_CAT:

                /* search till find channel going down in cats */
                for (i = 1; i <= SXM_WBMD_CAT_MAX_NUM + NUM_OF_USER_CATS; i++) {
                    if (--catId == 0) {
                        catId = SXM_WBMD_CAT_MAX_NUM + NUM_OF_USER_CATS;
                    }
                    if (sxm_sxi8_channel_status_dispatch_extract(&chStatus) == SXM_E_OK) {

                        rc = sxm_audio_extract_ch_wattr_sort_chnum(catId, overrides, (UINT8 *)chStatus.chAvailMap, &chAttribCount, &chAttrib);

                        if (rc == SXM_E_OK && chAttribCount) {
                            /* get content for sid */
                            if (sxm_audio_extract_content(chAttrib.id[0].sid, ret) == SXM_E_OK) {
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
    }

    /* did all go well but did not find anything */
    if ((rc == SXM_E_OK) && (!found)) {
        DEBUG_API("Nothing found");
        rc = SXM_E_NOENT;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts category object with optional filtration of subscribed channels only
 *
 * The returned object lists the SIDs that are part of that category.
 * For SXM-defined categories, each SID is a member of zero or one category.
 * A SID may be a member of multiple user categories at the same time.
 *
 * \param[in]  category  category number corresponding to the one extracted
 * \param[out] ret       pointer to category object which will get populated
 * \param[in]  subscribedSidOnlyFilter   include only subscribed sid's in data
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 * \retval SXM_E_INVAL  invalid category id provided
 * \retval SXM_E_NOENT  No entries
 * \retval SXM_E_NOMEM  cannot get memory to perform extraction
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_category_filtered(byte category, SXMAudioCategoryObject *ret, BOOL subscribedSidOnlyFilter) {
    int  rc = SXM_E_OK;
    UINT16 count;
    RETRO_CAT_DATA *catData = NULL;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();

    LOCK(*apimutex);

    ENTER_API("(category: %d, ret: %p, subscribedSidOnlyFilter: %d)",
              category, ret, subscribedSidOnlyFilter);

    do {
        /* for robustness, initialize the count */
        if (ret == NULL) {
            ERROR_API("NULL ret parameter");
            rc = SXM_E_FAULT;
            break;
        }
        if ((category != SXI_CATID_ALL_NUM) && ((category < SXI_CATID_MIN_NUM) || (category > SXI_CATID_MAX_NUM))) {
            ERROR_API("Invalid Category Id: %u", category);
            rc = SXM_E_INVAL;
        }

        if (IS_USER_CATEGORY(category)) {
            rc = sxm_audio_extract_category_filtered_user(category, ret, subscribedSidOnlyFilter);
        } else {
            /* this is a large var, don't want to put on stack and don't want to waste global
               memory, so we will use heap */
            catData = sxe_malloc(sizeof(RETRO_CAT_DATA));
            if (catData == NULL) {
                ERROR_API("RETRO_CAT_DATA allocation failed");
                rc = SXM_E_NOMEM;
                break;
            }
            ret->valid = 0;
            ret->cat.id = 0;
            ret->count = 0;

            if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
                /* service is not started */
                ERROR_API("Not started");
                rc = SXM_E_STATE;
                break;
            }

            /* get category information and channel list */
            rc = sxm_retrofit_get_channel_list(category, catData, subscribedSidOnlyFilter);
            if (rc != SXM_E_OK) {
                ERROR_API("No filtered SIDs available for Category or extraction failed");
                break;
            }

            /* valid category data found, format for desired Legacy data */
            for (count = 0; count < catData->catWBMD.sidNum; count++) {
                ret->idsid[count].id = catData->chList.id[count].chnNum;
                ret->idsid[count].sid = catData->chList.id[count].sid;
            }
            ret->cat.id = catData->catWBMD.catId;

            {
                STATIC_ASSERT(sizeof(ret->cat.cats) >= sizeof(catData->catWBMD.catName), insufficient_size_of_cats);
                STATIC_ASSERT(sizeof(ret->cat.catm) >= sizeof(catData->catWBMD.catName), insufficient_size_of_catm);
                STATIC_ASSERT(sizeof(ret->cat.catl) >= sizeof(catData->catWBMD.catName), insufficient_size_of_catl);
            }

            memcpy(ret->cat.catl, catData->catWBMD.catName, sizeof(catData->catWBMD.catName));
            memcpy(ret->cat.catm, catData->catWBMD.catName, sizeof(catData->catWBMD.catName));
            memcpy(ret->cat.cats, catData->catWBMD.catName, sizeof(catData->catWBMD.catName));
            ret->count = catData->catWBMD.sidNum;
            /* retrieve category image if the app provides memory for it */
            if (ret->background != NULL) {
                rc = sxm_bcatimage_extract_image(ret->cat.id, ret->background);
                if (rc != SXM_E_OK) {
                    break;
                }
            }
            ret->valid = TRUE;
        }
    } while (FALSE);

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    if (catData != NULL)
        sxe_free(catData);

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts category list with optional filtration of subscribed channels only
 *
 * The routine returns a bitmap of valid (in-use) categories.
 * This can be used to select one of sixty four categories for display.
 *
 * \param[out] map  category map
 * \param[in]  subscribedSidOnlyFilter   include only subscribed sid's in data
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 * \retval SXM_E_NOENT  No entries
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_category_list_filtered(SXMAudioCategoryList *ret, BOOL subscribedSidOnlyFilter) {
    SXM_WBMD_ALL_CAT *catList = NULL;
    int rc = SXM_E_OK;
    UINT8 count;
    UINT16 sidCount;
    UINT8 next = 0;
    UINT16 sid;
    SXM_WBMD_VER_CH chVer;
    BOOL showCat;
    byte attr = 0;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();

    LOCK(*apimutex);

    ENTER_API("(ret: %p, subscribedSidOnlyFilter: %d)", ret, subscribedSidOnlyFilter);

    do {
        if (ret == NULL) {
            rc = SXM_E_FAULT;
            break;
        }

        /* Is audio running? */
        if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
            ERROR_API("Service is not started");
            rc = SXM_E_STATE;
            break;
        }

        catList = (SXM_WBMD_ALL_CAT *)sxe_calloc(1, sizeof(SXM_WBMD_ALL_CAT));
        if (catList == NULL) {
            rc = SXM_E_FAULT;
            break;
        }

        ret->count = 0;
        /* get all category names */
        rc = sxm_wbmd_cat_all_extract_sat(catList);
        if (rc != SXM_E_OK) {
            break;
        }

        for (count = 0; count < catList->catNum; count++) {
            showCat = TRUE;
            if (subscribedSidOnlyFilter == TRUE) {
                /* if filter is TRUE then there must be at least 1 valid SID for
                each category or it should not be included */
                showCat = FALSE;
                for (sidCount = 0; sidCount < catList->cat[count].sidNum; sidCount++) {

                    sid = catList->cat[count].sidList[sidCount].sid;
                    rc = sxm_retrofit_get_ch_available_attr(sid, &attr);

                    /* channel may not be available due to full lineup not received yet */
                    if (rc == SXM_E_NOENT) {
                        continue;
                    }

                    if (rc != SXM_E_OK) {
                        break;
                    }

                    /* if at least 1 SID is defined as valid then include this category in the list */
                    if (((attr & SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE) == 0) &&
                        ((attr & SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED) == 0) || (attr & SXI_CHAN_ATTRIBUTE_FREE_TO_AIR)) {
                        showCat = TRUE;
                        break;
                    }
                }


                /* if something went wrong while filtering then exit */
                if ((rc != SXM_E_OK) && (rc != SXM_E_NOENT)) {
                    break;
                }
            }

            if (showCat == TRUE) {
                STATIC_ASSERT(sizeof(ret->cat[next].cats) >= sizeof(catList->cat[count].catName), insufficient_size_of_cats);
                STATIC_ASSERT(sizeof(ret->cat[next].catm) >= sizeof(catList->cat[count].catName), insufficient_size_of_catm);
                STATIC_ASSERT(sizeof(ret->cat[next].catl) >= sizeof(catList->cat[count].catName), insufficient_size_of_catl);
                memcpy(ret->cat[next].catl, catList->cat[count].catName, sizeof(catList->cat[0].catName));
                memcpy(ret->cat[next].catm, catList->cat[count].catName, sizeof(catList->cat[0].catName));
                memcpy(ret->cat[next].cats, catList->cat[count].catName, sizeof(catList->cat[0].catName));
                ret->cat[next].id = catList->cat[count].catId;
                ret->count = ret->count + 1;
                next++;
            }
        }

        /* something went wrong while reading list, exit (SXM_E_NOENT is possible since allow partial list reading while channel table still decoded ) */
        if ((rc != SXM_E_OK) && (rc != SXM_E_NOENT)) {
            break;
        }

        /* if there is a valid channel list then add all channels category */
        chVer.chTabState = 0;
        sxm_wbmd_ch_ver_extract(&chVer);
        if (chVer.chTabState != SXM_WBMD_TABLE_STATE_NOT_AVAIL) {
            /* must generate All Channels category, it is not sent over the air */
            memcpy(ret->cat[next].catl, SXM_AUDIO_CAT_ALL_CHANNEL_NAME, SXM_AUDIO_CAT_ALL_CHANNEL_SIZE);
            memcpy(ret->cat[next].catm, SXM_AUDIO_CAT_ALL_CHANNEL_NAME, SXM_AUDIO_CAT_ALL_CHANNEL_SIZE);
            memcpy(ret->cat[next].cats, SXM_AUDIO_CAT_ALL_CHANNEL_NAME, SXM_AUDIO_CAT_ALL_CHANNEL_SIZE);
            ret->cat[next].id = SXI_CATID_ALL_NUM;
            ret->count = ret->count + 1;
            next++;
        }
    } while (FALSE);

    /* if found some cats add user for complete list */
    if (next != 0) {
        /* add user categories to the list which was build above to make a complete list */
        sxm_audio_extract_category_list_filtered_user_add(ret, subscribedSidOnlyFilter);
        rc = SXM_E_OK;

    } else {
        rc = SXM_E_NOENT;

    }

    if (catList != NULL) {
        sxe_free(catList);
    }
    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(*apimutex);
    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts channel list with optional filtration of subscribed channels only
 *
 * The application can extract lists of user channel numbers for categories using
 * this function. All of the SDK operations use the SID value for storage and
 * selection. However, users see the Channel Number (or ChannelID) which is not
 * the SID.
 *
 * The returned structure contains a list of user channel numbers for that category
 * (or for all channels). The current overrides are applied to the list, so
 * inappropriate channels will not appear, even in the 'full' listing.
 *
 * \param[in]  category  category for which channel list is extracted
 * \param[out] ret       pointer to channel list object which will get populated
 * \param[in]  subscribedSidOnlyFilter   include only subscribed sid's in data
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null pointer is provided
 * \retval SXM_E_INVAL  invalid category id is provided
 * \retval SXM_E_NOENT  channel list is empty
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_channel_list_filtered(byte category, SXMAudioChannelList *ret, BOOL subscribedSidOnlyFilter) {
    int rc = SXM_E_OK;
    RETRO_CAT_DATA *chData = NULL;
    UINT16 count;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();

    LOCK(*apimutex);

    ENTER_API("(category: %d, ret: %p, subscribedSidOnlyFilter: %d)",
              category, ret, subscribedSidOnlyFilter);

    do {
        if (ret == NULL) {
            rc = SXM_E_FAULT;
            break;
        }
        /* Is audio running? */
        if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
            ERROR_API("Service is not started");
            rc = SXM_E_STATE;
            break;
        }

        if ((category != SXI_CATID_ALL_NUM) && ((category < SXI_CATID_MIN_NUM) || (category > SXI_CATID_MAX_NUM))) {
            ERROR_API("Invalid Category Id: %u", category);
            rc = SXM_E_INVAL;
        }
        /* this is a large var, don't want to put on stack and don't want to waste global
           memory, so we will use heap */
        chData = sxe_malloc(sizeof(RETRO_CAT_DATA));
        if (chData == NULL) {
            rc = SXM_E_NOMEM;
            break;
        }
        /* get channel list for the category */
        rc = sxm_retrofit_get_channel_list(category, chData, subscribedSidOnlyFilter);
        if (rc != SXM_E_OK) {
            break;
        }

        /* format category data for Legacy */
        for (count = 0; count < chData->catWBMD.sidNum; count++) {
            ret->idsid[count].id = chData->chList.id[count].chnNum;
            ret->idsid[count].sid = chData->chList.id[count].sid;
        }
        ret->count = chData->catWBMD.sidNum;
    } while (FALSE);

    sxe_free(chData);

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts channel Id List
 *
 * This function extracts channel Id List which includes channel number (id),
 * SID, CatID, channel attriubutes.
 *
 * \param[in]  category  category for which channel list is extracted
 * \param[out] ret       pointer to channel list object which will get populated
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null pointer is provided
 * \retval SXM_E_INVAL  invalid category id is provided
 * \retval SXM_E_NOENT  channel list is empty
 * \retval SXM_E_NOMEM  cannot get memory to perform extraction
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_channel_id_list(byte category, SXMAudioChannelIdList *ret) {
    int rc = SXM_E_OK;
    RETRO_CAT_DATA *chData = NULL;
    UINT16 count;
    byte chAvailable;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();

    LOCK(*apimutex);

    ENTER_API("(category: %d, ret: %p)", category, ret);

    do {
        if (ret == NULL) {
            rc = SXM_E_FAULT;
            break;
        }
        /* Is audio running? */
        if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
            ERROR_API("Service is not started");
            rc = SXM_E_STATE;
            break;
        }

        if ((category != SXI_CATID_ALL_NUM) && ((category < SXI_CATID_MIN_NUM) || (category > SXI_CATID_MAX_NUM))) {
            ERROR_API("Invalid Category Id: %u", category);
            rc = SXM_E_INVAL;
            break;
        }

        /* determine if it is network or user category */
        if (IS_USER_CATEGORY(category)) {
            rc = sxm_audio_extract_channel_id_list_user(category, ret);
        } else {
            /* this is a large var, don't want to put on stack and don't want to waste global
               memory, so we will use heap */
            chData = sxe_malloc(sizeof(RETRO_CAT_DATA));
            if (chData == NULL) {
                rc = SXM_E_NOMEM;
                break;
            }

            /* get list of channels for the category */
            rc = sxm_retrofit_get_channel_list(category, chData, TRUE);
            if (rc != SXM_E_OK) {
                ERROR_API("Failed to extract channel list for category %u", category);
                break;
            }

            /* format the data for Legacy */
            for (count = 0; count < chData->catWBMD.sidNum; count++) {

                rc = sxm_retrofit_get_ch_available_attr(chData->chList.id[count].sid, &chAvailable);

                if (rc != SXM_E_OK) {
                    break;
                }

                ret->chn[count].attr = chData->chList.id[count].wAttr | chAvailable;
                ret->chn[count].id = chData->chList.id[count].chnNum;
                ret->chn[count].sid = chData->chList.id[count].sid;
                ret->chn[count].catid = chData->chList.id[count].catId;
            }
            if (rc != SXM_E_OK) {
                break;
            }
            ret->count = chData->catWBMD.sidNum;
        }
    } while (FALSE);
    sxe_free(chData);

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts Channel Id Name list
 *
 * This function extracts channel Id Name List which includes channel number (id),
 * SID, CatID, channel attriubutes, and channel name.
 *
 * \param[in]  category  category for which channel list is extracted
 * \param[out] ret       pointer to channel list object which will get populated
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null pointer is provided
 * \retval SXM_E_INVAL  invalid category id is provided
 * \retval SXM_E_NOENT  channel list is empty
 * \retval SXM_E_NOMEM  cannot get memory to perform extraction
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_channel_id_name_list(byte category, SXMAudioChannelIdNameList *ret) {
    int rc;
    SXMAudioChannelIdList *chList = NULL;
    UINT16 count;
    SXM_WBMD_CHANNEL_ENTRY chEntry;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();

    LOCK(*apimutex);

    ENTER_API("(category: %d, ret: %p)", category, ret);

    do {
        if (ret == NULL) {
            rc = SXM_E_FAULT;
            break;
        }
        /* Is audio running? */
        if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
            ERROR_API("Service is not started");
            rc = SXM_E_STATE;
            break;
        }

        /* determine if it is network or user category */
        if (IS_USER_CATEGORY(category)) {
            rc = sxm_audio_extract_channel_id_name_list_user(category, ret);
        } else {

            /* this is a large var, don't want to put on stack and don't want to waste global
               memory, so we will use heap */
            chList = sxe_malloc(sizeof(SXMAudioChannelIdList));
            if (chList == NULL) {
                ERROR_API("SXMAudioChannelIdList allocation failed");
                rc = SXM_E_NOMEM;
                break;
            }
            UNLOCK(*apimutex);
            /* this extraction includes the data extracted by sxm_audio_extract_channel_id_list */
            rc = sxm_audio_extract_channel_id_list(category, chList);
            //TODO: Service could be stopped in between apimutex unlock in sxm_audio_extract_channel_id_list()
            //      and this LOCK
            LOCK(*apimutex);
            if (rc == SXM_E_OK) {
                /* format data for Legacy, add channel name */
                for (count = 0; count < chList->count; count++) {
                    ret->chn[count].attr = chList->chn[count].attr;
                    ret->chn[count].id = chList->chn[count].id;
                    ret->chn[count].catid = chList->chn[count].catid;
                    ret->chn[count].sid = chList->chn[count].sid;
                    memset(&chEntry, 0, sizeof(chEntry));
                    sxm_wbmd_ch_entry_extract_sid(chList->chn[count].sid, &chEntry);
                    memcpy(&ret->chn[count].namel, &chEntry.chnName, SXM_WBMD_CHN_NAME_MAX_SIZE);
                }
                ret->count = chList->count;
            }
        }
    } while (FALSE);
    sxe_free(chList);

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts SXM Audio Channel Object
 *
 * \param[in]  sid  service identifier
 * \param[out] ret  SXMAudioChannelObject
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 * \retval SXM_E_INVAL  invalid parameter provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_channel(ushort sid, SXMAudioChannelObject *ret) {
    INT32 rc = SXM_E_OK;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();

    LOCK(*apimutex);

    ENTER_API("(sid: %d, ret: %p)", sid, ret);

    do {
        /* Is audio running? */
        if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
            ERROR_API("Service is not started");
            rc = SXM_E_STATE;
            break;
        }

        if (ret == NULL) {
            rc = SXM_E_FAULT;
            break;
        }
        if (sid >= SXM_ARCH_NUM_SIDS) {
            rc = SXM_E_INVAL;
            break;
        }
        rc = sxm_retrofit_extract_ch_for_sid(sid, &ret->channel);
        if (rc != SXM_E_OK) {
            break;
        }
        if (ret->logo != NULL) {
            /* we either get an image or not, no need to return error if channel data was found */
            sxm_cclogo_extract_image(SXM_CCLOGO_CHANNEL_TABLE, sid, SXM_CCLOGO_BCKGND_LIGHT, ret->logo);
        }
    } while (FALSE);

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts content object
 *
 * The routine returns the 'now-playing' information for a single channel, by SID.
 *
 * \param[in]  sid  sid for which content is extracted
 * \param[out] ret  pointer to content object which will get populated
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 * \retval SXM_E_INVAL  invalid parameter provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_content(ushort sid, SXMAudioContentObject *ret) {
    INT32 rc = SXM_E_OK;
    INT32 result;
    SXMStatus local_status;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();

    LOCK(*apimutex);

    ENTER_API("(sid=%d, ret=%p)", sid, ret);

    do {
        if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
            rc = SXM_E_STATE;
            break;
        }

        /* validate pointer not NULL */
        if (!ret) {
            rc = SXM_E_FAULT;
            break;
        }

        if (sid >= SXM_ARCH_NUM_SIDS) {
            rc = SXM_E_INVAL;
            break;
        }
        /* can't clear the structure because of the image and epg pointers */
        ret->updated = service->sid[sid];
        ret->valid = 0;
        service->sid[sid] = 0;
        ret->channel.valid = 0;

        /* get channel for sid */
        if (sxm_retrofit_extract_ch_for_sid(sid, &ret->channel.channel) == SXM_E_OK) {
            /* channel info was successfully retrieved mark valid bit */
            ret->valid |= SXM_AUDIO_CONTENT_CHANNEL;
        }

        /* get pad for sid */
        result = sxm_retrofit_extract_pad_for_sid(sid, &ret->pad);
        if (result == SXM_E_OK) {
            /* pad info was successfully retrieved mark valid bit */
            ret->valid |= SXM_AUDIO_CONTENT_PAD;
        }

        /* get extended pad for sid */
        if (sxm_retrofit_extract_lapad_for_sid(sid, &ret->lapad) == SXM_E_OK) {
            /* extended pad info was successfully retrieved mark valid bit */
            ret->valid |= SXM_AUDIO_CONTENT_LAPAD;
        }

        /* get background/logo for sid if available */
        if ((sxm_bcatimage_status(&local_status) == SXM_E_OK) && (local_status.service == SXM_SERVICE_OK)) {
            /* is background info requested */
            if (ret->channel.background &&
                (sxm_bcatimage_extract_image(ret->channel.channel.catid, ret->channel.background) == SXM_E_OK)) {
                ret->channel.valid |= SXM_AUDIO_CHANNEL_BG_VALID_MASK;
            }
            /* is channel logo info requested */
            if (ret->channel.logo &&
                (sxm_cclogo_extract_image(SXM_CCLOGO_CHANNEL_TABLE,
                                          sid,
                                          SXM_CCLOGO_BCKGND_LIGHT,
                                          ret->channel.logo) == SXM_E_OK)) {
                ret->channel.valid |= SXM_AUDIO_CHANNEL_LOGO_VALID_MASK;
            }
        }
#if SXM_USE_PIX 
        if ((sxm_pix_status(&local_status) == SXM_E_OK) && (local_status.service == SXM_SERVICE_OK)) {
            /* get image for sid */
            if (ret->pix && (sxm_pix_extract_image(sid, ret->pad.pid, ret->pix) == SXM_E_OK)) {
                /* pix info was successfully retrieved mark valid bit */
                ret->valid |= SXM_AUDIO_CONTENT_PIX;
            }
        }
#endif

    } while (FALSE);

    LEAVE_API("(rc=%d)", sxm_sdk_format_result(rc));

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts all radio object
 *
 * \param[out] ret  pointer to radio object which will get populated
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_radio_all(SXMAudioRadioAllObject *ret) {
    int rc = SXM_E_OK;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();
    SXMMutex_t *radiomutex = get_audio8_service_radio_mutex();
    
    LOCK(*apimutex);

    ENTER_API("(ret: %p)", ret);

    if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */
    else if (!ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;
    } else {
        /* initialize the valid bits  (display advisory, signal, time, subscription, ...) */
        ret->valid = 0;
        LOCK(*radiomutex);
        ret->updated = service->radio;
        service->radio = 0;
        UNLOCK(*radiomutex);

        /* extract the radio object */
        if (sxm_sxi_extract_radio(&ret->radio) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_RADIO;
        }

        /* update factory activation Gen8 package  */
        if (sxm_sxi_extract_package(&ret->package) == SXM_E_OK) {
            /* package fields data successfully updated and is valid */
            ret->valid |= SXM_AUDIO_RADIO_PACKAGE;
        }

        /* update factory activation retro package  */
        if (sxm_audio_extract_retro_package(&ret->retroPackage) == SXM_E_OK) {
            /* package fields data successfully updated and is valid */
            ret->valid |= SXM_AUDIO_RADIO_PACKAGE;
        }

        /* build the subscription object */
        if (sxm_audio_build_subscription_object(&ret->subscription) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_SUBS;
        }

        /* extract the CAP FW Op object from the subscription */
       if(sxm_audio_get_capfwop(&ret->CAPStatus) == SXM_E_OK) {
                ret->valid |= SXM_AUDIO_RADIO_CAP_INOP_UPDATE;
        }

        /* build the time object */
        if (sxm_audio_build_time_object(&ret->time) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_TIME;
        }

        /* build display advisory object (it is synthesized from SXi8 data) */
        if (sxm_sxi_extract_display(&ret->display) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_DISPLAY;
        }

        /* extract SXMSignal - from
                1. System Status Dispatch
                2. Antenna Aiming Dispatch
                3. Audio Decoder Status Dispatch
                4. High Band Signal Quality Dispatch
                5. Low Band Signal Quality Dispatch */
        if (sxm_sxi_extract_signal(&ret->signal) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_SIGNAL;
        }

        if (sxm_sxi_extract_event(&ret->event) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_EVENT;
        }

        if (sxm_sxi_extract_auth_status(&ret->auth_status) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_AUTH_STATUS;
        }

        if (sxm_sxi_extract_auth_detailed_status(&ret->auth_detailed_status) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_AUTH_DETAILED_STATUS;
        }
        
        if (sxm_smcu_extract_apply_status(&ret->smcu_update) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_SMCU_FW_UPDATE;
        }

        if (sxm_cuds_extract_apply_status(&ret->cuds_update) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_CUDS_FW_UPDATE;
        }

        if (sxm_sxi_extract_mod_temp_status(&ret->mod_temp_status) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_MOD_TEMP_UPDATE;
        }

    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts radio object
 *
 * \param[out] ret  pointer to package object which will get populated
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_radio(SXMAudioRadioObject *ret) {
    int rc = SXM_E_OK;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();
    SXMMutex_t *radiomutex = get_audio8_service_radio_mutex();

    LOCK(*apimutex);

    ENTER_API("(ret: %p)", ret);

    if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */
    else if (!ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;
    } else {
        /* initialize the radio object  */
        ret->valid = 0;
        LOCK(*radiomutex);
        ret->updated = service->radio;
        service->radio &= (ushort)~SXM_AUDIO_RADIO_RADIO;

        if (sxm_sxi_extract_radio(&ret->radio) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_RADIO;
        }
        ret->valid |= SXM_AUDIO_RADIO_RADIO;
        UNLOCK(*radiomutex);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts radio package object
 *
 * \param[out] ret  pointer to package object which will get populated
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_package(SXMAudioPackageObject *ret) {
    int rc = SXM_E_OK;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();
    SXMMutex_t *radiomutex = get_audio8_service_radio_mutex();

    LOCK(*apimutex);

    ENTER_API("(ret: %p)", ret);

    if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */
    else if (!ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;
    } else {
        /* initialize the radio object (display advisory, signal, time, subscription, ...) */
        memset(ret, 0, sizeof(SXMAudioPackageObject));
        LOCK(*radiomutex);
        ret->updated = service->radio;
        service->radio &= (ushort)~SXM_AUDIO_RADIO_PACKAGE;
        UNLOCK(*radiomutex);

        /* extract SXM8Package - data from the SXI Factory Activation Package Indication message -
        SXI_FA_PKG_IND */
        if (sxm_sxi_extract_package(&ret->packageGen8) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_PACKAGE;
        }

        /* update factory activation retro package */
        if (sxm_audio_extract_retro_package(&ret->package) == SXM_E_OK) {
            /* package fields data successfully updated and is valid */
            ret->valid |= SXM_AUDIO_RADIO_PACKAGE;
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts subscription object
 *
 * \param[out] ret  pointer to package object which will get populated
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 *
 *******************************************************************************/
SXESDK_API INT32 sxm_audio_extract_subscription(SXMAudioSubscriptionObject *ret) {
    INT32 rc = SXM_E_OK;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();
    SXMMutex_t *radiomutex = get_audio8_service_radio_mutex();

    LOCK(*apimutex);

    ENTER_API("(ret: %p)", ret);

    if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */
    else if (!ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;
    } else {
        /* initialize the radio object (display advisory, signal, time, subscription, ...) */
        ret->valid = 0;
        LOCK(*radiomutex);
        ret->updated = service->radio;
        service->radio &= (ushort)~SXM_AUDIO_RADIO_SUBS;
        UNLOCK(*radiomutex);

        if (sxm_audio_build_subscription_object(&ret->subscription) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_SUBS;
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts time object
 *
 * \param[out] ret  pointer to display object which will get populated
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_time(SXMAudioTimeObject *ret) {
    int rc = SXM_E_OK;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();
    SXMMutex_t *radiomutex = get_audio8_service_radio_mutex();

    LOCK(*apimutex);

    ENTER_API("(ret: %p)", ret);

    if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */
    else if (!ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;
    } else {
        /* initialize the time object (year, month, day, hour, minute, second ...) */
        ret->valid = 0;
        LOCK(*radiomutex);
        ret->updated = service->radio;
        service->radio &= (ushort)~SXM_AUDIO_RADIO_TIME;
        UNLOCK(*radiomutex);

        if (sxm_sxi_extract_time(&ret->time) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_TIME;
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts display object
 *
 * \param[out] ret  pointer to display object which will get populated
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_display(SXMAudioDisplayObject *ret) {
    int rc = SXM_E_OK;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();
    SXMMutex_t *radiomutex = get_audio8_service_radio_mutex();

    LOCK(*apimutex);

    ENTER_API("(ret: %p)", ret);

    if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */
    else if (!ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;
    } else {
        /* initialize the radio object (display advisory, signal, time, subscription, ...) */
        memset(ret, 0, sizeof(SXMAudioDisplayObject));
        LOCK(*radiomutex);
        ret->updated = service->radio;
        service->radio &= (ushort)~SXM_AUDIO_RADIO_DISPLAY;
        UNLOCK(*radiomutex);

        /* extract SXMDisplay - data from the SXI Display Advisory Indication message -
        SXI_DISP_ADVISORY_IND */
        if (sxm_sxi_extract_display(&ret->display) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_DISPLAY;
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts signal object
 *
 * \param[out] ret  pointer to signal object which will get populated
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_signal(SXMAudioSignalObject *ret) {
    INT32 rc = SXM_E_OK;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();
    SXMMutex_t *radiomutex = get_audio8_service_radio_mutex();

    LOCK(*apimutex);

    ENTER_API("(ret: %p)", ret);

    if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */
    else if (!ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;
    } else {
        /* initialize the signal object (audioPresent, antenna status, NumBars, low band signal quality, high band signal quality,...) */
        memset(ret, 0, sizeof(SXMAudioSignalObject));
        LOCK(*radiomutex);
        ret->updated = service->radio;
        service->radio &= (ushort)~SXM_AUDIO_RADIO_SIGNAL;
        UNLOCK(*radiomutex);

        /* get the signal status  (audioPresent, antenna status, NumBars, low band signal quality, high band signal quality,...)*/
        if (sxm_sxi_extract_signal(&ret->signal) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_SIGNAL;
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts event object
 *
 * \param[out] ret  pointer to event object which will get populated
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_event(SXMAudioEventObject *ret) {
    int rc = SXM_E_OK;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();
    SXMMutex_t *radiomutex = get_audio8_service_radio_mutex();

    LOCK(*apimutex);

    ENTER_API("(ret: %p)", ret);

    if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */
    else if (!ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;
    } else {
        /* initialize the radio object (display advisory, signal, time, subscription, ...) */
        memset(ret, 0, sizeof(SXMAudioEventObject));
        LOCK(*radiomutex);
        ret->updated = service->radio;
        service->radio &= (ushort)~SXM_AUDIO_RADIO_EVENT;
        UNLOCK(*radiomutex);

        /* extract SXMEvent - data from SXI Event Indication message -
        SXI_EVENT_IND */
        if (sxm_sxi_extract_event(&ret->event) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_EVENT;
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts authorization status object
 *
 * \param[out] ret  pointer to signal object which will get populated
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_authorization_status(SXMAudioAuthorizationStatusObject *ret) {
    INT32 rc = SXM_E_OK;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();
    SXMMutex_t *radiomutex = get_audio8_service_radio_mutex();

    LOCK(*apimutex);

    ENTER_API("(ret: %p)", ret);

    if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */
    else if (!ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;
    } else {
        /* initialize the authorization status object */
        memset(ret, 0, sizeof(SXMAudioAuthorizationStatusObject));

        LOCK(*radiomutex);
        ret->updated = service->radio;
        service->radio &= (ushort)~SXM_AUDIO_RADIO_AUTH_STATUS;
        UNLOCK(*radiomutex);

        /* get the authorization status */
        if (sxm_sxi_extract_auth_status(&ret->auth_status) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_AUTH_STATUS;
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts the CAPFWOp object
 *
 * \param[out] ret  pointer to signal object which will get populated
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  NULL argument provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_CAP_status(SXMAudioCAPFWOpObject *ret) {
    INT32 rc = SXM_E_OK;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();
    SXMMutex_t *radiomutex = get_audio8_service_radio_mutex();

    LOCK(*apimutex);

    ENTER_API("(ret: %p)", ret);

    if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */
    else if (!ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;
    } else {
        /* initialize the authorization status object */
        memset(ret, 0, sizeof(SXMAudioCAPFWOpObject));

        LOCK(*radiomutex);
        ret->updated = service->radio;
        service->radio &= (ushort)~SXM_AUDIO_RADIO_CAP_INOP_UPDATE;
        UNLOCK(*radiomutex);

        /* get the authorization status */
        if (sxm_audio_get_capfwop(&ret->CAPStatus) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_CAP_INOP_UPDATE;
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts authorization detailed status object
 *
 * \param[out] ret  pointer to signal object which will get populated
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_authorization_detailed_status(SXMAudioAuthorizationDetailedStatusObject *ret) {
    INT32 rc = SXM_E_OK;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();
    SXMMutex_t *radiomutex = get_audio8_service_radio_mutex();

    LOCK(*apimutex);

    ENTER_API("(ret: %p)", ret);

    if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */
    else if (!ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;
    } else {
        /* initialize the authorization status detailed object */
        memset(ret, 0, sizeof(SXMAudioAuthorizationDetailedStatusObject));

        LOCK(*radiomutex);
        ret->updated = service->radio;
        service->radio &= (ushort)~SXM_AUDIO_RADIO_AUTH_DETAILED_STATUS;
        UNLOCK(*radiomutex);

        /* get the authorization status detailed*/
        if (sxm_sxi_extract_auth_detailed_status(&ret->auth_status_dtl) == SXM_E_OK) {
            ret->valid |= SXM_AUDIO_RADIO_AUTH_DETAILED_STATUS;
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts debug  object
 *
 * \param[out] ret  pointer to debug object which will get populated
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_debug(SXMAudioDebugObject *ret) {
    INT32 rc = SXM_E_OK;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();
    SXMModulePrintfDispatch modPrintfDispatch;

    LOCK(*apimutex);

    ENTER_API("(ret: %p)", ret);

    if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */
    else if (!ret) {
        ERROR_API("NULL ret parameter");
        rc = SXM_E_FAULT;
    } else {
        /* initialize the authorization status detailed object */
        memset(ret, 0, sizeof(SXMAudioDebugObject));

        /* get the authorization status detailed*/
        if (sxm_sxi8_printf_dispatch_extract(&modPrintfDispatch) == SXM_E_OK) {
            memcpy(ret->sxi8DebugText, modPrintfDispatch.debugText,SXM_AUDIO_DEBUG_TEXT_SIZE_BYTES);
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts audio errno object
 *
 * \param[out] ret  pointer to event object which will get populated
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_FAULT  null argument provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_errno(SXMAudioErrno *ret) {
    int rc = SXM_E_OK;
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();
    Audio8Service *service = get_audio8_service_object();

    LOCK(*apimutex);
    ENTER_API("ret: %p", ret);
    if (ret == NULL) {
        rc = SXM_E_FAULT;
    } else {
        *ret = get_audio_error_no();
        rc = SXM_E_OK;
    }
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(*apimutex);
    return rc;
}

/*******************************************************************************//**
 *
 * \brief Maps SXMAudioStartComponent name to SDKFiles' SXMSdkfilesServicesFilter type
 *
 * \param[in] component                component name from SXMAudioStartComponent enum
 *
 * \retval SXMSdkfilesServicesFilter   mask corresponding to SDKFile's list of
 *                                     dataservices
 *
 *******************************************************************************/
SXESDK_API SXMSdkfilesServicesFilter sxm_audio_map_resources_type(SXMAudioStartComponent component)
{
    SXMSdkfilesServicesFilter ret = SXM_SDKFILES_SERVICES_FILTER_NONE;

    switch (component)
    {
        case SXM_AUDIO_STC_GMD:
            SXM_SDKFILES_SERVICES_FILTER_ADD(ret, SXM_GMD);
            break;
        case SXM_AUDIO_STC_WBMD:
            SXM_SDKFILES_SERVICES_FILTER_ADD(ret, SXM_WBMDCAT);
            SXM_SDKFILES_SERVICES_FILTER_ADD(ret, SXM_WBMDCH);
            SXM_SDKFILES_SERVICES_FILTER_ADD(ret, SXM_WBMDCUT);
            SXM_SDKFILES_SERVICES_FILTER_ADD(ret, SXM_WBMDPG);
            SXM_SDKFILES_SERVICES_FILTER_ADD(ret, SXM_WBMDSEG);
            SXM_SDKFILES_SERVICES_FILTER_ADD(ret, SXM_WBMDEVT);
            SXM_SDKFILES_SERVICES_FILTER_ADD(ret, SXM_WBMDVER);
            break;
        case SXM_AUDIO_STC_CCLOGO:
            SXM_SDKFILES_SERVICES_FILTER_ADD(ret, SXM_CCLOGO);
            break;
        case SXM_AUDIO_STC_BCATIMAGE:
            SXM_SDKFILES_SERVICES_FILTER_ADD(ret, SXM_BCATIMAGE);
            break;
        case SXM_AUDIO_STC_SPORTSLOGOS:
            SXM_SDKFILES_SERVICES_FILTER_ADD(ret, SXM_SPORTSLOGO);
            break;
        case SXM_AUDIO_STC_PIX:
            SXM_SDKFILES_SERVICES_FILTER_ADD(ret, SXM_PIX);
            break;
        default:
            break;
    }

    return ret;
}

/*******************************************************************************//**
 *
 * \brief Extracts sound object
 *
 * \param[out] ret  pointer to sound object which will get populated
 *
 * \retval SXM_E_OK on success
 * \retval SXM_E_STATE - audio service is not started
 * \retval SXM_E_FAULT - null argument provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_get_sound(SXMAudioSoundObject *ret) {
    int rc = SXM_E_OK;
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();
    Audio8Service *service = get_audio8_service_object();

    LOCK(*apimutex);

    ENTER_API("(ret=%p)", ret);

    if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
        rc = SXM_E_STATE;
    }
    /* validate pointer not NULL */
    else if (!ret) {
        rc = SXM_E_FAULT;
    }

    /* populate pointer with object data */
    else {
        memcpy(ret, get_sound(), sizeof(SXMAudioSoundObject));
    }

    LEAVE_API("(rc=%d)", rc);

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Gets internal audio user category object
 *
 * An internal user category object is accessed by calling this routine.
 *
 * \param[in] id     category number
 * \param[in] pCatInfo      internal user category object
 *
 * \retval SXM_E_OK             success
 * \retval SXM_E_STATE          audio service is not started
 * \retval SXM_E_FAULT          null argument provided
 * \retval SXM_E_INVAL          invalid argument
 * \retval SXM_E_NOENT          no entry
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_get_category(byte id, SXMAudioGetCategoryObject *get) {
    int rc = SXM_E_OK;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();
    SXMMutex_t *dataMutex = get_audio8_service_data_mutex();
    UINT8 catOffset;

    LOCK(*apimutex);

    ENTER_API("(id: %u, set: %p)", id, get);

    do {
        if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
            ERROR_API("Not started");
            rc = SXM_E_STATE;
            break;
        }
        if (get == NULL) {
            rc = SXM_E_FAULT;
            break;
        }
        if ((id < USER_CATID_MIN_NUM) || (id > USER_CATID_MAX_NUM)) {
            rc = SXM_E_INVAL;
            break;
        }

        catOffset = (UINT8)(id - USER_CATID_MIN_NUM);

        LOCK(*dataMutex);
        if (service->userCatInfoAll.userCatInfo[catOffset].valid) {
            get->catId = service->userCatInfoAll.userCatInfo[catOffset].userCatId;
            strcpy(get->catl, service->userCatInfoAll.userCatInfo[catOffset].catl);
            sxm_encode_byte_array_into_int_array(service->userCatInfoAll.userCatInfo[catOffset].sids,
                                                 get->sids, sizeof(service->userCatInfoAll.userCatInfo[catOffset].sids));
        } else {
            rc = SXM_E_NOENT;
        }
        UNLOCK(*dataMutex);

        LEAVE_API("%s", sxm_sdk_format_result(rc));
    } while (FALSE);

    UNLOCK(*apimutex);
    return rc;
}

/*******************************************************************************//**
 *
 * \brief Gets lock object
 *
 * \param[in] get  lock object data to be get
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_get_lock(SXMAudioLockObject *get) {
    int rc = SXM_E_OK;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();

    LOCK(*apimutex);

    ENTER_API("(get: %p)", get);

    if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    } else {
        rc = sxm_audio_util_get_channel_lock_attributes(get);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts WBMD category object
 *
 * The returned category object for specified category.
 *
 * \param[in]  category                 category number corresponding to the one extracted
 * \param[out] ret                      pointer to category object which will get populated
 * \param[in]  subscribedSidOnlyFilter   include only subscribed sid's in data
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 * \retval SXM_E_INVAL  invalid category id provided
 * \retval SXM_E_NOENT  No entries
 * \retval SXM_E_NOMEM  could not allocate heap memory
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_category_wbmd(byte category, SXMAudioCategoryObjectWbmd *ret, BOOL subscribedSidOnlyFilter) {
    INT32 rc = SXM_E_OK;
    SXMModuleChannelStatusDispatch chStatus;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();

    LOCK(*apimutex);

    ENTER_API("(ret: %p, subscribedSidOnlyFilter: %d)", ret, subscribedSidOnlyFilter);

    if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    } else if (ret == NULL) {
        ERROR_API("NULL ret");
        rc = SXM_E_FAULT;
    } else {

        /* initialize the number of sids in the category  */
        memset(&ret->catInfo, 0, sizeof(SXM_WBMD_CAT));

        /* get category info */
        if ((rc = sxm_wbmd_cat_extract_sat(category, &ret->catInfo)) == SXM_E_OK) {

            /* Is the category valid ? */
            if (ret->catInfo.entryValid == SXM_WBMD_CAT_VALID) {

                /* YES, category is valid.
                             Is filter needed ? */
                if (subscribedSidOnlyFilter == TRUE) {

                    /* need to filter out unsubscribed channel , lets get the  bitmap of
                                    available and subscribed channels */
                    if ((rc = sxm_sxi8_channel_status_dispatch_extract(&chStatus)) == SXM_E_OK) {

                        /* lets filter all sids which are not subscribed and not available */
                        rc = sxm_wbmd_ch_cat_filter_sidlist_extract(&ret->catInfo,
                            (SXI_OVERRIDE_MATURE_ENABLED | SXI_OVERRIDE_LOCKED_ENABLED | SXI_OVERRIDE_SKIPPED_ENABLED),
                                                                    chStatus.chAvailMap);
                    }

                } else {

                    /* no filtering is necessary, but lets remove which are not available in the channel table */
                    rc = sxm_wbmd_ch_cat_filter_sidlist_extract(&ret->catInfo,
                        (SXI_OVERRIDE_MATURE_ENABLED | SXI_OVERRIDE_LOCKED_ENABLED | SXI_OVERRIDE_SKIPPED_ENABLED | SXI_OVERRIDE_UNSUBSCRIBED_ENABLED),
                                                                NULL);
                }

#if SXM_USE_BCATIMAGE
                ret->bCatImageValid = FALSE;
                /* check if need background image as well */
                if (ret->pBcatImage != NULL) {
                    if (sxm_bcatimage_extract_image(category, ret->pBcatImage) == SXM_E_OK) {
                        ret->bCatImageValid = TRUE;
                    }
                }
#endif
            } else {
                rc = SXM_E_NOENT;
            }
        }

    }
    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts WBMD category list
 *
 * The routine returns a list of  categories.
 *
 * \param[out] ret  category list
 * \param[in]  subscribedSidOnlyFilter   include only subscribed sid's in data
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 * \retval SXM_E_NOENT  No entries
 * \retval SXM_E_NOMEM  could not allocate heap memory
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_category_list_wbmd(SXMAudioCategoryListWbmd *ret, BOOL subscribedSidOnlyFilter) {
    INT32 rc = SXM_E_OK;
    UINT8 category;
    SXMModuleChannelStatusDispatch chStatus;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();
    
    LOCK(*apimutex);

    ENTER_API("(ret: %p, subscribedSidOnlyFilter: %d)", ret, subscribedSidOnlyFilter);

    if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    } else if (ret == NULL) {
        ERROR_API("NULL ret");
        rc = SXM_E_FAULT;
    } else {

        /* intialize the number of categories found  */
        ret->catList.catNum = 0;

        /* if the list of subscribed channel is needed, then lets get once only */
        if ((subscribedSidOnlyFilter == FALSE) || ((rc = sxm_sxi8_channel_status_dispatch_extract(&chStatus)) == SXM_E_OK)) {

            /* lets collect all categories */
            for (category = 1; category <= SXM_WBMD_CAT_MAX_NUM; category++) {

                /* get category info */
                if (sxm_wbmd_cat_extract_sat(category, &ret->catList.cat[ret->catList.catNum]) == SXM_E_OK) {

                    /* Is the category valid ? */
                    if (ret->catList.cat[ret->catList.catNum].entryValid == SXM_WBMD_CAT_VALID) {

                        /* YES, category is valid.
                                               Is filter needed ? */
                        if (subscribedSidOnlyFilter == TRUE) {

                            rc = sxm_wbmd_ch_cat_filter_sidlist_extract(&ret->catList.cat[ret->catList.catNum],
                                (SXI_OVERRIDE_MATURE_ENABLED | SXI_OVERRIDE_LOCKED_ENABLED | SXI_OVERRIDE_SKIPPED_ENABLED),
                                                                        chStatus.chAvailMap);
                        } else {

                            /* no filtering is necessary, but lets remove which are not available in the channel table */
                            rc = sxm_wbmd_ch_cat_filter_sidlist_extract(&ret->catList.cat[ret->catList.catNum],
                                (SXI_OVERRIDE_MATURE_ENABLED | SXI_OVERRIDE_LOCKED_ENABLED | SXI_OVERRIDE_SKIPPED_ENABLED | SXI_OVERRIDE_UNSUBSCRIBED_ENABLED),
                                                                        NULL);
                        }

                        /* Is there at least one valid sid per this category ? */
                        if (ret->catList.cat[ret->catList.catNum].sidNum > 0) {
                            ret->catList.catNum++;
                        }
                    }
                }
            }

            /* Is there at least one entry ? */
            if (ret->catList.catNum > 0) {
                rc = SXM_E_OK;
            } else {
                rc = SXM_E_NOENT;
            }
        }
    }
    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts WBMD super category object
 *
 * The returned super category object for specifed super category.
 *
 * \param[in]  scategory super category number corresponding to the one extracted
 * \param[out] ret       pointer to super category object which will get populated
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 * \retval SXM_E_INVAL  invalid category id provided
 * \retval SXM_E_NOENT  No entries
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_super_category_wbmd(byte scategory, SXMAudioSuperCategoryObjectWbmd *ret) {
    int rc = SXM_E_OK;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();

    LOCK(*apimutex);

    ENTER_API("(supercategory: %u, ret: %p)", scategory, ret);

    if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    } else if (NULL == ret) {
        ERROR_API("NULL ret");
        rc = SXM_E_FAULT;
    } else {
        rc = sxm_wbmd_super_cat_extract(scategory, &ret->superCatInfo);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts WBMD super category list
 *
 * The routine returns a list of super categories.
 *
 * \param[out] ret  super category list
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 * \retval SXM_E_NOENT  No entries
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_super_category_list_wbmd(SXMAudioSuperCategoryListWbmd *ret) {
    int rc = SXM_E_OK;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();

    LOCK(*apimutex);

    ENTER_API("(ret: %p)", ret);

    if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    } else if (ret == NULL) {
        ERROR_API("NULL ret");
        rc = SXM_E_FAULT;
    } else {
        rc = sxm_wbmd_super_cat_all_extract(&ret->superCatList);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts WBMD channel list for specific category
 *
 * The routine returns a list of channels.
 *
 * \param[in]  category  category for which channel list is compiled (0xff all categories)
 * \param[out] ret  channel  list
 * \param[in]  subscribedSidOnlyFilter   include only subscribed sid's in data
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 * \retval SXM_E_NOENT  No entries
 * \retval SXM_E_INVAL  invalid argument value provided
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_channel_list_wbmd(byte category, SXMAudioChannelListWbmd *ret, BOOL subscribedSidOnlyFilter) {
    int rc = SXM_E_OK;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();

    LOCK(*apimutex);

    ENTER_API("(category: %u, ret: %p, subscribedSidOnlyFilter: %d)",
              category, ret, subscribedSidOnlyFilter);

    do {
        SXM_WBMD_VER_CH ver;

        if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
            ERROR_API("Not started");
            rc = SXM_E_STATE;
            break;
        }
        if (!ret) {
            ERROR_API("NULL ret");
            rc = SXM_E_FAULT;
            break;
        }

        if ((category == 0) || ((category > SXM_WBMD_CAT_MAX_NUM) && (category != SXM_WBMD_CAT_ALL_NUM))) {
            ERROR_API("Invalid category: %u", category);
            rc = SXM_E_INVAL;
            break;
        }

        if (((rc = sxm_wbmd_ch_ver_extract(&ver)) != SXM_E_OK) && (category != SXM_WBMD_CAT_ALL_NUM)) {
            break;
        }

        if ((ver.chTabState == SXM_WBMD_TABLE_STATE_NOT_AVAIL) && (category != SXM_WBMD_CAT_ALL_NUM)) {
            rc = SXM_E_NOENT;
            break;
        }

        /* Virtual channel 0 is NOT returned by sxm_wbmd_ch_all_extract()
         * Hence, adding it manually. */
        if ((SXM_E_OK == (rc = sxm_wbmd_ch_all_extract(&ret->channelInfo))) &&
            ((SXM_E_OK == (rc = sxm_wbmd_ch_entry_extract_sid(0, &ret->channelInfo.chn[0]))))) {
            uint i;

            /* go through channel list */
            for (i = 0; i < (sizeof(ret->channelInfo.chn) / sizeof(ret->channelInfo.chn[0])); i++) {
                /* check if channel is in category */
                if ((category == SXM_WBMD_CAT_ALL_NUM) ||
                    ((category == ret->channelInfo.chn[i].primaryCat) || (wbmd_cat_sid_in_cat(category, ret->channelInfo.chn[i].sid,SXI_SP_MAX_SID) == SXM_E_OK))) {
                    if (ret->channelInfo.chn[i].valid != 0) {

                        if ((sxm_wbmd_ch_extract_channel_attributes(ret->channelInfo.chn[i].sid, &ret->attribInfo[i].attrib) == SXM_E_OK)) {
                            ret->attribInfo[i].bAttribValid = TRUE;
                        } else {
                            ret->attribInfo[i].bAttribValid = FALSE;

                        }

                        /* check if filtering for subscribed only channels */
                        if (subscribedSidOnlyFilter) {
                            if (ret->attribInfo[i].bAttribValid &&
                                ((ret->attribInfo[i].attrib & SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE) == 0) &&
                                (((ret->attribInfo[i].attrib & SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED) == 0) || (ret->attribInfo[i].attrib & SXI_CHAN_ATTRIBUTE_FREE_TO_AIR))) {
                                // channel is good leave in list
                            } else {
                                memset(&ret->channelInfo.chn[i], 0, sizeof(ret->channelInfo.chn[0]));
                                memset(&ret->attribInfo[i], 0, sizeof(ret->attribInfo[0]));
                            }
                        }
                    } else {
                        ret->attribInfo[i].bAttribValid = FALSE;
                    }
                } else {
                    memset(&ret->channelInfo.chn[i], 0, sizeof(ret->channelInfo.chn[0]));
                    memset(&ret->attribInfo[i], 0, sizeof(ret->attribInfo[0]));
                }
            }
        } else {
            break;
        }
    } while (FALSE);

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts WBMD channel for specific sid
 *
 * The routine returns a channel object using WBMD data.
 *
 * \param[in]  sid                      SID to find.
 * \param[out] ret                      Pointer to user-supplied memory to hold the result.
 * \param[in]  subscribedSidOnlyFilter   include only subscribed sid's in data
 * \param[in] bckgnd                    Indicates whether the image being requested is dark background
 *                                      (SXM_CCLOGO_BCKGND_DARK) or light (SXM_CCLOGO_BCKGND_LIGHT).
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 * \retval SXM_E_NOENT  No entries
 * \retval SXM_E_INVAL  Invalid SID value passed in param[in] sid
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_channel_wbmd(ushort sid, SXMAudioChannelObjectWbmd *ret, BOOL subscribedSidOnlyFilter, UINT8 bckgnd) {
    INT32 rc = SXM_E_OK;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();

    LOCK(*apimutex);

    ENTER_API("(SID: %u, ret: %p, subscribedSidOnlyFilter: %d, bckgnd: %d)",
              sid, ret, subscribedSidOnlyFilter, bckgnd);

    do {
        if (ret == NULL) {
            rc = SXM_E_FAULT;
            break;
        }

        if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
            ERROR_API("Not started");
            rc = SXM_E_STATE;
            break;
        }

        if (sid > SXI8_SID_MAX) {
            rc = SXM_E_INVAL;
            break;
        }

        rc = sxm_audio_extract_channel_wbmd_internal(sid, ret, subscribedSidOnlyFilter, bckgnd);

    } while (FALSE);
    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts WBMD content for specific sid
 *
 * The routine returns a content object.
 *
 * \param[in]  sid                      SID to find content for.
 * \param[out] ret                      Pointer to user memory to save results in.
 * \param[in]  subscribedSidOnlyFilter   include only subscribed sid's in data
 * \param[in] bckgnd                    Indicates whether the image being requested is dark background
 *                                      (SXM_CCLOGO_BCKGND_DARK) or light (SXM_CCLOGO_BCKGND_LIGHT).
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 * \retval SXM_E_NOENT  No entries
 * \retval SXM_E_INVAL  Invalid SID value passed in param[in] sid
 *
 *******************************************************************************/
SXESDK_API int sxm_audio_extract_content_wbmd(ushort sid,
                                              SXMAudioContentObjectWbmd *ret,
                                              BOOL subscribedSidOnlyFilter,
                                              UINT8 bckgnd) {
    INT32 rc = SXM_E_OK;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();

    LOCK(*apimutex);

    ENTER_API("(SID: %u, ret: %p, subscribedSidOnlyFilter: %d, bckgnd: %d)",
              sid, ret, subscribedSidOnlyFilter, bckgnd);

    do {
        if (ret == NULL) {
            rc = SXM_E_FAULT;
            break;
        }

        if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
            ERROR_API("Not started");
            rc = SXM_E_STATE;
            break;
        }

        if (sid > SXI_SP_MAX_SID) {
            rc = SXM_E_INVAL;
            break;
        }

        rc = sxm_audio_extract_content_wbmd_data(sid, ret, subscribedSidOnlyFilter, bckgnd, SXM_TRIGGER_CACHE);
    } while (FALSE);

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(*apimutex);
    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts WBMD content for specific sid
 *
 * The routine returns a content object.
 *
 * \param[in]  sid                      SID to find content for.
 * \param[out] ret                      Pointer to user memory to save results in.
 * \param[in] bckgnd                    Indicates whether the image being requested is dark background
 *                                      (SXM_CCLOGO_BCKGND_DARK) or light (SXM_CCLOGO_BCKGND_LIGHT).
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 * \retval SXM_E_NOENT  No entries
 * \retval SXM_E_INVAL  Invalid SID value passed in param[in] sid
 *
*******************************************************************************/
SXESDK_API INT32 sxm_audio_extract_now_playing_content_wbmd(SXMAudioContentObjectWbmd *ret, UINT8 bckgnd) {
    INT32 rc;
    SXM_NOW_PLAYING_TYPE nowPlaying;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();

    LOCK(*apimutex);

    do {

        if (ret == NULL) {
            rc = SXM_E_FAULT;
            break;
        }

        if ((IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) || (service == NULL)) {
            ERROR_API("Not started");
            rc = SXM_E_STATE;
            break;
        }

        /* is there complete channel table */
        if (!sxm_wbmd_ch_is_complete_channel_table_available()) {
            rc = SXM_E_NOENT;
            break;
        }

        /* since we are getting what is playing we can assume the channel is valid so no
        need to check attributes */
        NOW_PLAYING_READ(nowPlaying);
        if (nowPlaying.sid > SXI_SP_MAX_SID) {
            rc = SXM_E_INVAL;
            break;
        }

        /* if current audio state is Live and last tuned SID was 0 then use SID 0, not Now Playing SID */
        if ((nowPlaying.state == PLAYING_FROM_LIVE_POINT) && (get_last_tune_sid() == 0)) {
            nowPlaying.sid = 0;
        }

        rc = sxm_audio_extract_content_wbmd_data((ushort)nowPlaying.sid, ret, FALSE, bckgnd, SXM_NOW_PLAY_CACHE);

    } while (FALSE);

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************
*
* \brief Internal function to extract WBMD channel for specific sid
*
* The routine returns a channel object using WBMD data.
*
* \param[in]  sid                      SID to find.
* \param[out] ret                      Pointer to user-supplied memory to hold the result.
* \param[in]  subscribedSidOnlyFilter   include only subscribed sid's in data
* \param[in] bckgnd                    Indicates whether the image being requested is dark background
*                                      (SXM_CCLOGO_BCKGND_DARK) or light (SXM_CCLOGO_BCKGND_LIGHT).
*
* \retval SXM_E_OK     success
* \retval SXM_E_STATE  audio service is not started
* \retval SXM_E_FAULT  null argument provided
* \retval SXM_E_NOENT  No entries
* \retval SXM_E_INVAL  Invalid SID value passed in param[in] sid
*
*******************************************************************************/
static INT32 sxm_audio_extract_channel_wbmd_internal(ushort sid,
                                                     SXMAudioChannelObjectWbmd *ret,
                                                     BOOL subscribedSidOnlyFilter,
                                                     UINT8 bckgnd) {
    INT32 rc;
    INT32 result;
    UINT8 attr;
    SXM_WBMD_SUPERCATID_LIST scatID;
    BOOL bExtractCat = TRUE;

    do {

        if ((rc = sxm_retrofit_get_ch_available_attr(sid, &attr)) == SXM_E_NOENT) {
            break;
        }

        if (subscribedSidOnlyFilter == TRUE) {
            if ((attr & SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE) ||
                ((attr & SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED) && (attr & SXI_CHAN_ATTRIBUTE_FREE_TO_AIR) == 0)) {
                rc = SXM_E_NOENT;
                break;
            }
        }

        rc = sxm_wbmd_ch_entry_extract_sid(sid, &ret->chEntry);
        if (rc != SXM_E_OK) {
            break;
        }

        /* populate attributes */
        ret->attribInfo.bAttribValid = TRUE;
        ret->attribInfo.attrib = attr;

        rc = sxm_wbmd_ch_header_extract(&ret->chHeader);
        if (rc != SXM_E_OK) {
            break;
        }

        /* if a valid category ID was not found then do not try to extract any related images */
        if ((ret->chEntry.valid & SXM_CH_PRIMARY_CAT_VALID) == 0) {
            bExtractCat = FALSE;
        }


#if (SXM_USE_CCLOGO)
        if (ret->pChanLogo != NULL) {
            result = sxm_cclogo_extract_image(SXM_CCLOGO_CHANNEL_TABLE, sid, bckgnd, ret->pChanLogo);
            if (result == SXM_E_OK) {
                ret->bChanLogoValid = TRUE;
            }
        }


        if (ret->pCatLogo != NULL) {
            if (bExtractCat == TRUE) {
                result = sxm_cclogo_extract_image(SXM_CCLOGO_CATEGORY_TABLE, ret->chEntry.primaryCat, bckgnd, ret->pCatLogo);
                if (result == SXM_E_OK) {
                    ret->bCatLogoValid = TRUE;
                }
            }
        }

        if (ret->pScatLogo != NULL) {
            if (bExtractCat == TRUE) {
                result = sxm_wbmd_cat_get_supercat_id_extract(ret->chEntry.primaryCat, &scatID);
                if (result == SXM_E_OK) {
                    result = sxm_cclogo_extract_image(SXM_CCLOGO_SUPER_CATEGORY_TABLE, (UINT16)scatID.superCatId[0], bckgnd, ret->pScatLogo);
                    if (result == SXM_E_OK) {
                        ret->bScatLogoValid = TRUE;
                    }
                }
            }
        }
#endif

#if SXM_USE_BCATIMAGE
        if (ret->background != NULL) {
            if (bExtractCat == TRUE) {
                result = sxm_bcatimage_extract_image(ret->chEntry.primaryCat, ret->background);
                if (result == SXM_E_OK) {
                    ret->bBckgndValid = TRUE;
                }
            }
        }

#endif

    } while (FALSE);
    return rc;
}

/*******************************************************************************//**
 *
 * \brief Performs actual data extraction for various extract content API's.
 *
 * The routine returns a WBMD content object.
 *
 * \param[in]  sid                      SID to find content for.
 * \param[out] ret                      Pointer to user memory to save results in.
 * \param[in]  subscribedSidOnlyFilter   include only subscribed sid's in data
 * \param[in] bckgnd                    Indicates whether the image being requested is dark background
 *                                      (SXM_CCLOGO_BCKGND_DARK) or light (SXM_CCLOGO_BCKGND_LIGHT).
 * \param[in] cacheType                 Use SXM_TRIGGER_TYPE when extracting for any given SID and
 *                                      use SXM_NOW_PLAY_CACHE when extracting current playing data.
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 * \retval SXM_E_FAULT  null argument provided
 * \retval SXM_E_NOENT  No entries
 * \retval SXM_E_INVAL  Invalid SID value passed in param[in] sid
 *
 *******************************************************************************/
static INT32 sxm_audio_extract_content_wbmd_data(ushort sid,
                                                 SXMAudioContentObjectWbmd *ret,
                                                 BOOL subscribedSidOnlyFilter,
                                                 UINT8 bckgnd,
                                                 CACHE_TYPE_SPECIFIER cacheType) {
    SXM_WBMD_MREF_NOTIFICATION mRef;
    INT32 rc = SXM_E_OK;
    INT32 result;
    BOOL entryFound = FALSE;
    SXM_WBMD_CUT localCut;
    UINT32 pgmMref = 0;
    UINT32 segMref = 0;
    Audio8Service *service = get_audio8_service_object();

    do {

        /* just for roboutness, duplicate safety check on ret pointer and service pointer and sid range */
        if (ret == NULL) {
            rc = SXM_E_FAULT;
            break;
        }
        if (service == NULL) {
            rc = SXM_E_STATE;
            break;
        }

        if (sid > SXI_SP_MAX_SID) {
            rc = SXM_E_INVAL;
            break;
        }

        ret->updated = service->sid[sid];
        service->sid[sid] = 0;

        result = sxm_audio_extract_channel_wbmd_internal(sid, &ret->ch, subscribedSidOnlyFilter, bckgnd);
        if (result == SXM_E_OK) {
            entryFound = TRUE;
        }
        /* if the subscribed filter is set and failed to get channel info then do not show anything */
        else if (subscribedSidOnlyFilter == TRUE) {
            rc = result;
            break;
        }

#if SXM_USE_PIX
        if ((ret->pPix != NULL) && (ret->pCut == NULL)) {
            /* If CUT is not requested but PIX is, we need to extract CUT data anyway */
            memset(&localCut, 0, sizeof(localCut));
            ret->pCut = &localCut;
        }
#endif

        if (ret->pCut != NULL) {
            result = sxm_wbmd_cut_not_extract_by_sid(sid, cacheType, &mRef);
            if (result == SXM_E_OK) {
                /* if this not a Clear MRef then search for MRef data */
                if (mRef.mRef != 0) {
                    result = sxm_wbmd_cut_extract(mRef.mRef, ret->pCut);
                    if (result == SXM_E_OK) {
                        ret->bCutValid = TRUE;
                        entryFound = TRUE;
                        /* if there are associated MRefs with the Cut then use them if available */
                        sxm_wbmd_get_assoc_info_by_mref(ret->pCut->mRef, &pgmMref, &segMref);

#if SXM_USE_PIX
                        if (ret->pPix != NULL) {
                            result = sxm_pix_extract_image(sid, ret->pCut->pid, ret->pPix);
                            if (result == SXM_E_OK) {
                                ret->bPixValid = TRUE;
                            }
                        }
#endif
                    }
                }
            }
        }
        /* special case SID = 0, cut field shows Radio ID */

        if (ret->pCut == &localCut) {
            /* We faked CUT storage, so need to reclaim it */
            ret->pCut = NULL;
            ret->bCutValid = FALSE;
        }

        if (ret->pProg != NULL) {
            /* if an MRef associated with the desired Cut MRef was found then use it to get Program Metadata */
            if (pgmMref != 0) {
                result = sxm_wbmd_pg_for_mref_extract(pgmMref, ret->pProg);
                if (result == SXM_E_OK) {
                    ret->bProgValid = TRUE;
                    entryFound = TRUE;
                }
            }
            /* no associated MRef was found, check for MRef in the notification cache */
            else {
                result = sxm_wbmd_pg_not_extract_by_sid(sid, cacheType, &mRef);
                if (result == SXM_E_OK) {
                    /* if this not a Clear MRef then search for MRef data */
                    if (mRef.mRef != 0) {
                        result = sxm_wbmd_pg_for_mref_extract(mRef.mRef, ret->pProg);
                        if (result == SXM_E_OK) {
                            ret->bProgValid = TRUE;
                            entryFound = TRUE;
                        }
                    }
                }
            }
        }

        if (ret->pSeg != NULL) {
            /* if an MRef associated with the desired Cut MRef was found then use it to get Program Metadata */
            if (segMref != 0) {
                result = sxm_wbmd_seg_for_mref_extract(segMref, ret->pSeg);
                if (result == SXM_E_OK) {
                    ret->bSegValid = TRUE;
                    entryFound = TRUE;
                }
            }
            /* no associated MRef was found, check for MRef in the notification cache */
            else {
                result = sxm_wbmd_seg_not_extract_by_sid(sid, cacheType, &mRef);
                if (result == SXM_E_OK) {
                    /* if this not a Clear MRef then search for MRef data */
                    if (mRef.mRef != 0) {
                        result = sxm_wbmd_seg_for_mref_extract(mRef.mRef, ret->pSeg);
                        if (result == SXM_E_OK) {
                            ret->bSegValid = TRUE;
                            entryFound = TRUE;
                        }
                    }
                }
            }
        }

        if (ret->pCutLA != NULL) {
            result = sxm_wbmd_cut_not_extract_by_sid(sid, SXM_ARM_CACHE, &mRef);
            if (result == SXM_E_OK) {
                /* if this not a Clear MRef then search for MRef data */
                if (mRef.mRef != 0) {
                    result = sxm_wbmd_cut_extract(mRef.mRef, ret->pCutLA);
                    if (result == SXM_E_OK) {
                        ret->bCutLAValid = TRUE;
                        entryFound = TRUE;
                    }
                }
            }
        }

        if (ret->pProgLA != NULL) {
            result = sxm_wbmd_pg_not_extract_by_sid(sid, SXM_ARM_CACHE, &mRef);
            if (result == SXM_E_OK) {
                /* if this not a Clear MRef then search for MRef data */
                if (mRef.mRef != 0) {
                    result = sxm_wbmd_pg_for_mref_extract(mRef.mRef, ret->pProgLA);
                    if (result == SXM_E_OK) {
                        ret->bProgLAValid = TRUE;
                        entryFound = TRUE;
                    }
                }
            }
        }

        if (ret->pSegLA != NULL) {
            result = sxm_wbmd_seg_not_extract_by_sid(sid, SXM_ARM_CACHE, &mRef);
            if (result == SXM_E_OK) {
                /* if this not a Clear MRef then search for MRef data */
                if (mRef.mRef != 0) {
                    result = sxm_wbmd_seg_for_mref_extract(mRef.mRef, ret->pSegLA);
                    if (result == SXM_E_OK) {
                        ret->bSegLAValid = TRUE;
                        entryFound = TRUE;
                    }
                }
            }
        }

        if (entryFound == FALSE) {
            rc = SXM_E_NOENT;
        }
    } while (FALSE);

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
 * This function handles extraction all channel attributes in a user given category (user or network), override and pSidMap.
 *
 * \param[in]  catId                  The network or user category identifier is an input parameter and it is to select only channels that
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
SXESDK_API INT32 sxm_audio_extract_ch_wattr_sort_chnum(UINT8 catId, UINT8 overRides, UINT8 *pSidMap, UINT16 *pChNumRet, SXM_WBMD_CHANNEL_ATTR *ret) {
    INT32 rc = SXM_E_OK;

    if (IS_USER_CATEGORY(catId)) {
        rc = sxm_audio_ch_wattr_sort_chnum_sidmap_extract_user(catId, overRides, pSidMap, pChNumRet, ret);
    } else {
        rc = sxm_wbmd_ch_wattr_sort_chnum_sidmap_extract(catId, overRides, pSidMap, pChNumRet, ret);
    }

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extract the SMCU Update Apply Status.
 *
 *
 * \param[out] ret      Pointer to a user-provided structure indicating the status.
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_audio_extract_smcu_update_apply_status(SXMUpdateApplyStatusObject *ret) {
    INT32 rc;

    do {
        if (ret == NULL) {
            rc = SXM_E_FAULT;
            break;
        }

        /*initialize return value */
        memset(ret, 0, sizeof(SXMUpdateApplyStatusObject));

        if (IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) {
            rc = sxm_smcu_extract_apply_status(&ret->apply_status);
        }
        else {
            SXMMutex_t *apimutex = get_audio8_service_api_mutex();
            SXMMutex_t *radiomutex = get_audio8_service_radio_mutex();
            Audio8Service *service = get_audio8_service_object();

            LOCK(*apimutex);
            /* clear the radio bit for this operation */
            LOCK(*radiomutex);
            ret->updated = service->radio;
            service->radio &= (ushort)~SXM_AUDIO_RADIO_SMCU_FW_UPDATE;
            rc = sxm_smcu_extract_apply_status(&ret->apply_status);
            if (rc == SXM_E_OK) {
                ret->valid |= SXM_AUDIO_RADIO_SMCU_FW_UPDATE;
            }
            UNLOCK(*radiomutex);
            UNLOCK(*apimutex);
        }
    } while (FALSE);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Dummy callback for case where SXI must be started but no callbacks are needed.
 *
 ********************************************************************************/
static void sxm_audio_smcu_dummy_callback(INT32 t, INT32 v) {

    UNUSED_VAR(t);
    UNUSED_VAR(v);
}

/*****************************************************************************//**
 *
 * \brief Extract the Radio information.
 *
 * If audio has not started then this function provides a means of checking the 
 * COP/CAP version numbers. A host program could then check the numbers and determine
 * if it needs to perform an SMCU Update or not.
 *
 * \param[out] ret      Pointer to a user-provided structure for the radio information.
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL or information cannot be read.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_audio_extract_smcu_update_radio(SXMRadio *ret) {
    INT32 rc;
    SXMMutex_t audioMutex = *get_audio8_service_data_mutex();
    SXMStatus sxiStatus;

    do {
        if (ret == NULL) {
            rc = SXM_E_FAULT;
            break;
        }
        rc = sxm_sxi_status(&sxiStatus);
        if (rc != SXM_E_OK) {
            break;
        }
        if (sxiStatus.service != SXM_SERVICE_STOPPED) {
            rc = SXM_E_BUSY;
            break;
        }

        /* if in a condition where SXI is not running then start it,
           provide a dummy callback function to avoid bothering the
           calling service */
        rc = sxm_sxi8_start(sxm_audio_smcu_dummy_callback, NULL, 0);
        if (rc != SXM_E_OK) {
            break;
        }

        LOCK(audioMutex);
        rc = sxm_sxi_extract_radio(ret);
        UNLOCK(audioMutex);
        /* must stop update service as it cannot stop itself */
        sxm_smcu_stop();
        /* stop SXI if it was started here only */
        sxm_sxi8_stop();
        /* since module has been reset we can reinit SMCU and FWU to allow another update */
        sxm_smcu_init();
        sxm_fwu8_init();
    } while (FALSE);
    return rc;
}
/*****************************************************************************//**
 *
 * \brief Extract the CUDS Update Apply Status.
 *
 *
 * \param[out] ret      Pointer to a user-provided structure indicating the status.
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_STATE  Audio service not running, cannot complete the extraction.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_audio_extract_cuds_update_apply_status(SXMUpdateApplyStatusObject *ret) {
    INT32 rc;

    do {
        if (ret == NULL) {
            rc = SXM_E_FAULT;
            break;
        }

        /*initialize return value */
        memset(ret, 0, sizeof(SXMUpdateApplyStatusObject));

        if (IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) {
            rc = sxm_cuds_extract_apply_status(&ret->apply_status);
        }
        else {
            SXMMutex_t *apimutex = get_audio8_service_api_mutex();
            SXMMutex_t *radiomutex = get_audio8_service_radio_mutex();
            Audio8Service *service = get_audio8_service_object();

            LOCK(*apimutex);
            /* clear the radio bit for this operation */
            LOCK(*radiomutex);
            ret->updated = service->radio;
            service->radio &= (ushort)~SXM_AUDIO_RADIO_CUDS_FW_UPDATE;
            rc = sxm_cuds_extract_apply_status(&ret->apply_status);
            if (rc == SXM_E_OK) {
                ret->valid |= SXM_AUDIO_RADIO_CUDS_FW_UPDATE;
            }
            UNLOCK(*radiomutex);
            UNLOCK(*apimutex);
        }
    } while (FALSE);
    return rc;
}


#endif /* SXM_USE_GEN8 */
