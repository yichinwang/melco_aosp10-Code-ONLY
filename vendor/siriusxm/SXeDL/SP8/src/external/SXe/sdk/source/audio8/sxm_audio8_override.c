
/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*****************************************************************************//**
 * \file sxm_audio8_override.c
 * $Author(s):     Eugene Lopatukhin/Sergei Morenkov/Victor Abreu $
 * \date 04/7/2017
 *
 * Implementation of the SiriusXM SDK GEN8 audio overrides management API's.
 ********************************************************************************/


#include "sxm_build.h"

#define DEBUG_TAG "audio8"

#if (SXM_USE_GEN8)
#include "sxm_audio8_internal.h"
#include "sxm_audio8.h"
#include "sxm_gmd.h"
#include <gmd/sxm_gmd_internal.h>
#include "sxm_hla_audio8_incl.h"
#include "sxm_tm8_defs.h"

 /*******************************************************************************//**
 *
 * \brief Sets the channel attribute overrides.
 *
 * \param[in] skp       Skip Override
 * \param[in] lck       Lock Override
 * \param[in] mat       Mature Override
 * \param[in] uns       Unsubscribed Override
 * \param[in] unr       Unrestricted Override
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  audio service is not started
 *
 *******************************************************************************/
SXESDK_API INT32 sxm_audio_set_overrides(BOOL skp, BOOL lck, BOOL mat, BOOL uns, BOOL unr) {
    UINT8 overrides = 0;
    INT32 rc = SXM_E_OK;
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();

    LOCK(*apimutex);
    
    if (IS_AUDIO_SERVICE_RUNNING_OK()) {
        if (skp) BITSET(overrides, SKP_BIT);
        if (lck) BITSET(overrides, LCK_BIT);
        if (mat) BITSET(overrides, MAT_BIT);
        if (uns) BITSET(overrides, UNS_BIT);
        if (unr) BITSET(overrides, UNR_BIT);

        /* if nothing changed then nothing to do */
        if (sxm_audio8_get_overrides_1() != overrides) {
            /* temporary variable is used to guarantee atomic write to service->overrides and omit using DATA_LOCK for that */
            sxm_audio8_set_overrides(overrides);

            sxm_tm_update_ch_def();

            /* notify interested services that overrides have changed */
            sxm_hla_audio_send_hla_message(HLA_ATTR_CHANGED, NULL, 0);
        }
    } else {
        rc = SXM_E_STATE;
    }

    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
*
* \brief Sets the channel attribute overrides, excluding the UNR (Unrestricted) bit.
*
* \param[in] skp       Skip Override
* \param[in] lck       Lock Override
* \param[in] mat       Mature Override
* \param[in] uns       Unsubscribed Override
*
* \retval SXM_E_OK     success
* \retval SXM_E_STATE  audio service is not started
*
*******************************************************************************/
SXESDK_INTERNAL_API INT32 sxm_audio_set_overrides_no_unr(BOOL skp, BOOL lck, BOOL mat, BOOL uns) {
    UINT8 overrides = 0;
    INT32 rc = SXM_E_OK;
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();

    LOCK(*apimutex);
    if (IS_AUDIO_SERVICE_RUNNING_OK()) {
        /* set overrides */
        if (skp) BITSET(overrides, SKP_BIT);
        if (lck) BITSET(overrides, LCK_BIT);
        if (mat) BITSET(overrides, MAT_BIT);
        if (uns) BITSET(overrides, UNS_BIT);
        /* copy UNR setting */
        if (ISBITSET(sxm_audio8_get_overrides_1(), UNR_BIT)) {
            BITSET(overrides, UNR_BIT);
        }
        /* if nothing changed then nothing to do */
        if (sxm_audio8_get_overrides_1() != overrides) {
            /* temporary variable is used to guarantee atomic write to service->overrides and omit using DATA_LOCK for that */
            sxm_audio8_set_overrides(overrides);

            sxm_tm_update_ch_def();

            /* notify interested services that overrides have changed */
            sxm_hla_audio_send_hla_message(HLA_ATTR_CHANGED, NULL, 0);
        }
    } else {
        rc = SXM_E_STATE;
    }
    UNLOCK(*apimutex);
    return rc;
}

/*******************************************************************************//**
*
* \brief Reads the channel attribute overrides as a single UINT8.
*
* The calling application provides a pointer to memory to store the overrides.
* This location will be populated with the current value for the global overrides.
*
* \param[in] overrides       Pointer to application memory where the overrides value is stored.
*
* \retval SXM_E_OK     success
* \retval SXM_E_STATE  audio service is not started
* \retval SXM_E_FAULT   Application-provided pointer is NULL
*
*******************************************************************************/
SXESDK_INTERNAL_API INT32 sxm_audio_extract_overrides_internal(UINT8 *overrides) {
    INT32 rc = SXM_E_OK;

    do {
        if (!IS_AUDIO_SERVICE_RUNNING_OK()) {
            rc = SXM_E_STATE;
            break;
        }
        if (overrides == NULL) {
            rc = SXM_E_FAULT;
            break;
        }
        
        *overrides = sxm_audio8_get_overrides_1();
    } while (FALSE);

    return rc;
}

/*******************************************************************************//**
*
* \brief Reads the channel attribute overrides.
*
* The calling application provides a set of pointers for the override flags they are
* interested in. These locations will be populated with a BOOL value set to TRUE or
* FALSE according to the current state of the overrides.
*
* \param[in] pSkp       Skip Override
* \param[in] pLck       Lock Override
* \param[in] pMat       Mature Override
* \param[in] pUns       Unsubscribed Override
* \param[in] pUnr       Unrestricted Override
*
* \retval SXM_E_OK     success
* \retval SXM_E_STATE  audio service is not started
*
*******************************************************************************/
SXESDK_API INT32 sxm_audio_get_overrides(BOOL *pSkp, BOOL *pLck, BOOL *pMat, BOOL *pUns, BOOL *pUnr) {
    INT32 rc = SXM_E_OK;
    UINT8 curOverride;
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();

    LOCK(*apimutex);

    if (IS_AUDIO_SERVICE_RUNNING_OK()) {
        curOverride = sxm_audio8_get_overrides_1();

        if (pSkp != NULL) {
            ISBITSET(curOverride, SKP_BIT) ? (*pSkp = TRUE) : (*pSkp = FALSE);
        }
        if (pLck != NULL) {
            ISBITSET(curOverride, LCK_BIT) ? (*pLck = TRUE) : (*pLck = FALSE);
        }
        if (pMat != NULL) {
            ISBITSET(curOverride, MAT_BIT) ? (*pMat = TRUE) : (*pMat = FALSE);
        }
        if (pUns != NULL) {
            ISBITSET(curOverride, UNS_BIT) ? (*pUns = TRUE) : (*pUns = FALSE);
        }
        if (pUnr != NULL) {
            ISBITSET(curOverride, UNR_BIT) ? (*pUnr = TRUE) : (*pUnr = FALSE);
        }
    } else {
        rc = SXM_E_STATE;
    }
    
    UNLOCK(*apimutex);
    
    return rc;
}

/*******************************************************************************//**
*
* \brief Reads the channel attribute overrides.
*
* The calling application provides a set of pointers for the override flags they are
* interested in. These locations will be populated with a BOOL value set to TRUE or
* FALSE according to the current state of the overrides. This should be called from
* internal code only and it is not an external API since it does not provide api mutex 
* protection.
*
* \param[in] pSkp       Skip Override
* \param[in] pLck       Lock Override
* \param[in] pMat       Mature Override
* \param[in] pUns       Unsubscribed Override
* \param[in] pUnr       Unrestricted Override
*
* \retval SXM_E_OK     success
* \retval SXM_E_STATE  audio service is not started
*
*******************************************************************************/
SXESDK_INTERNAL_API INT32 sxm_audio_get_overrides_internal(BOOL *pSkp, BOOL *pLck, BOOL *pMat, BOOL *pUns, BOOL *pUnr) {
    INT32 rc = SXM_E_OK;
    UINT8 curOverride;

    if (IS_AUDIO_SERVICE_RUNNING_OK()) {
        curOverride = sxm_audio8_get_overrides_1();

        if (pSkp != NULL) {
            ISBITSET(curOverride, SKP_BIT) ? (*pSkp = TRUE) : (*pSkp = FALSE);
        }
        if (pLck != NULL) {
            ISBITSET(curOverride, LCK_BIT) ? (*pLck = TRUE) : (*pLck = FALSE);
        }
        if (pMat != NULL) {
            ISBITSET(curOverride, MAT_BIT) ? (*pMat = TRUE) : (*pMat = FALSE);
        }
        if (pUns != NULL) {
            ISBITSET(curOverride, UNS_BIT) ? (*pUns = TRUE) : (*pUns = FALSE);
        }
        if (pUnr != NULL) {
            ISBITSET(curOverride, UNR_BIT) ? (*pUnr = TRUE) : (*pUnr = FALSE);
        }
    } else {
        rc = SXM_E_STATE;
    }

    return rc;
}

/*******************************************************************************//**
*
* \brief Determines what channel attributes to set.
*
* This function takes a given set of attributes for some SID and checks for any
* set attributes. Any set attributes are checked against their given overrides.
* If attribute is set and the override is not set then the the return value will
* set the corresponding attribute to indicate this attribute is set.
*
* \param[in] attrib     List of attributes for a given SID.
*
* \retval result        If a bit is set then the given attribute is set.
*                       Ex: If SID is locked and the Lock override is not set then
*                       the bit SXI_CHAN_ATTRIBUTE_LOCKED is set to indicate the SID is locked.
*
*******************************************************************************/
SXESDK_API UINT8 sxm_audio_check_overrides(UINT8 attrib) {
    UINT8 overrides;
    UINT8 result = 0;
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();

    LOCK(*apimutex);
    if (IS_AUDIO_SERVICE_RUNNING_OK()) {
     
        overrides = sxm_audio8_get_overrides_1();

        if (attrib & SXI_CHAN_ATTRIBUTE_LOCKED) {
            if (!ISBITSET(overrides, LCK_BIT)) {
                result = result | SXI_CHAN_ATTRIBUTE_LOCKED;
            }
        }
        if (attrib &  SXI_CHAN_ATTRIBUTE_SKIPPED) {
            if (!ISBITSET(overrides, SKP_BIT)) {
                result = result | SXI_CHAN_ATTRIBUTE_SKIPPED;
            }
        }
        if (attrib & SXI_CHAN_ATTRIBUTE_MATURE) {
            if (!ISBITSET(overrides, MAT_BIT)) {
                result = result | SXI_CHAN_ATTRIBUTE_MATURE;
            }
        }
        if ((attrib & SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED) && ((attrib & SXI_CHAN_ATTRIBUTE_FREE_TO_AIR) == 0)) {
            if (!ISBITSET(overrides, UNS_BIT)) {
                result = result | SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED;
            }
        }
        if (attrib & SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE) {
            result = result | SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE;
        }

    }

    UNLOCK(*apimutex);
    return result;
}

/*******************************************************************************//**
*
* \brief Determines what channel attributes to set.
*
* This function takes a given set of attributes for some SID and checks for any
* set attributes. Any set attributes are checked against their given overrides.
* If attribute is set and the override is not set then the the return value will
* set the corresponding attribute to indicate this attribute is set.
* This should be called from internal code only and it is not an external API since 
* it does not provide api mutex protection.
*
* \param[in] attrib     List of attributes for a given SID.
*
* \retval result        If a bit is set then the given attribute is set.
*                       Ex: If SID is locked and the Lock override is not set then
*                       the bit SXI_CHAN_ATTRIBUTE_LOCKED is set to indicate the SID is locked.
*
*******************************************************************************/
SXESDK_INTERNAL_API UINT8 sxm_audio_check_overrides_internal(UINT8 attrib) {
    UINT8 overrides;
    UINT8 result = 0;

    if (IS_AUDIO_SERVICE_RUNNING_OK()) {
     
        overrides = sxm_audio8_get_overrides_1();

        if (attrib & SXI_CHAN_ATTRIBUTE_LOCKED) {
            if (!ISBITSET(overrides, LCK_BIT)) {
                result = result | SXI_CHAN_ATTRIBUTE_LOCKED;
            }
        }
        if (attrib &  SXI_CHAN_ATTRIBUTE_SKIPPED) {
            if (!ISBITSET(overrides, SKP_BIT)) {
                result = result | SXI_CHAN_ATTRIBUTE_SKIPPED;
            }
        }
        if (attrib & SXI_CHAN_ATTRIBUTE_MATURE) {
            if (!ISBITSET(overrides, MAT_BIT)) {
                result = result | SXI_CHAN_ATTRIBUTE_MATURE;
            }
        }
        if ((attrib & SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED) && ((attrib & SXI_CHAN_ATTRIBUTE_FREE_TO_AIR) == 0)) {
            if (!ISBITSET(overrides, UNS_BIT)) {
                result = result | SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED;
            }
        }
        if (attrib & SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE) {
            result = result | SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE;
        }

    }

    return result;
}

/*******************************************************************************//**
*
* \brief Check an input list of SIDs and return a list of valid items.
*
* This function takes in a list of SIDs. Each SID attribute is checked and if the
* SID has no set attributes, or those attributes are overridden then the SID is
* added to a return list of valid SIDs.
*
* \param[in]  source    pointer to a list of SIDs to check
* \param[in]  srcCount  number of SIDs in the source list
* \param[out] dest      pointer to user provided memory where a valid SID list is stored
* \param[out] dstCount  number of SIDs in the dest list
*
* \retval SXM_E_OK     success
* \retval SXM_E_STATE  audio service is not started
* \retval SXM_E_INVAL  invalid parameter provided
*
*******************************************************************************/
SXESDK_API INT32 sxm_audio_get_valid_sids_from_list(UINT16 *source, UINT32 srcCount, UINT16 *dest, UINT32 *dstCount) {
    INT32 rc = SXM_E_OK;
    UINT32 item;
    UINT8 attrib;
    UINT8 result;
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();

    LOCK(*apimutex);
    do {
        if (IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) {
            rc = SXM_E_STATE;
            break;
        }
        if (source == NULL || dest == NULL || dstCount == NULL) {
            rc = SXM_E_FAULT;
            break;
        }
        if (srcCount == 0) {
            rc = SXM_E_INVAL;
            break;
        }

        *dstCount = 0;

        /* if all input is OK then lets validate the SID list */
        for (item = 0; item < srcCount; item++) {
            if ((*source != 0) && sxm_wbmd_ch_extract_channel_attributes(*source, &attrib) == SXM_E_OK) {
                result = sxm_audio_check_overrides_internal(attrib);
                /* if no attributes are set or they are overridden then this is a valid SID */
                if (result == 0) {
                    *dest = *source;
                    *dstCount = *dstCount + 1;
                    dest = dest + 1;
                }
            }
            source = source + 1;
        }
    } while (FALSE);
    UNLOCK(*apimutex);
    return rc;
}

#endif /* SXM_USE_GEN8 */

