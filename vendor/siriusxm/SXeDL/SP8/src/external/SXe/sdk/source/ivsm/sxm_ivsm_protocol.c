/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_ivsm_protocol.c
 * \author Sergey Kotov
 * \date 8/18/2015
 *
 * Implementation of the bitstream decoder for In-Vehicle Subscription Messaging.
 * Reference document: SX-9845-0376 - IVSM Data Service Protocol Specification.
 *
 ******************************************************************************/
#include <sxm_build.h>

#define DEBUG_TAG "ivsm"

#include <ctype.h>
#include <limits.h>
#include "sxm_ivsm_internal.h"

/* Special debug macros */
#define SXM_IVSM_LOG_AU_PACKET(_carId, _size) \
    DEBUG_PKT("Incoming AU (CARID: %u, Size: %u)", (_carId), (_size))

#define SXM_IVSM_LOG_ASSIGNMENT_AU(_signature) \
    DEBUG_PKT("Assignment AU (Signature: %u)", (_signature))

#define SXM_IVSM_LOG_ASSIGNMENT_DATA_COMPLETE(_signature, _mainRecipeId, _ftaRecipeId, _audioRefDate, _dataRefDate, _updateMask) \
    DEBUG_PKT("PROCESSED RECIPE ASSIGNMENT: " \
        "signature: %05u, mainRecipeId: %03d, ftaRecipeId: %03d, " \
        "audioRefDate: %05d, dataRefDate: %05d (updateMask: 0x%X)", \
        (_signature), (_mainRecipeId), (_ftaRecipeId), (_audioRefDate), (_dataRefDate), (_updateMask))

#define SXM_IVSM_LOG_HIDE_FLAGS_DATA_COMPLETE(_signature, _hideFlagsMask) \
    DEBUG_PKT("PROCESSED HIDE FLAGS ASSIGNMENT: " \
        "signature: %u, hideFlagsMask: 0x%X", (_signature), (_hideFlagsMask))

#define SXM_IVSM_LOG_RECIPE_AU(_signature, _recipeId) \
    DEBUG_PKT("Recipe AU (Recipe ID: %u, Signature: %u)", (_recipeId), (_signature))

#define SXM_IVSM_LOG_RECIPE_DATA_COMPLETE(_recipeId, _recipeType, _signature) \
    EVENT_PKT("PROCESSED RECIPE %03u (%-4s, signature: %05u)", \
        (_recipeId), IVSM_RECIPE_TYPE_MAIN == (_recipeType) ? "MAIN" : "FTA", (_signature))

#define SXM_IVSM_LOG_CLIP_AU(_signature, _clipId) \
    DEBUG_PKT("Clip AU (Clip ID: %u, Signature: %u)", (_clipId), (_signature))

#define SXM_IVSM_LOG_CLIP_DATA_COMPLETE(_clipId, _signature) \
    DEBUG_PKT("PROCESSED CLIP %03u (signature: %05u)", (_clipId), (_signature))

#define SXM_IVSM_LOG_CONFIG_AU(_signature) \
    DEBUG_PKT("Config AU (Signature: %u)", (_signature))

#define SXM_IVSM_LOG_CONFIG_DATA_COMPLETE(_signature) \
    EVENT_PKT("PROCESSED CONFIG (signature: %05u)", (_signature))

static IvsmService *service = NULL;

#ifdef SXM_DEBUG_PKT_METRICS
SXESDK_API uint ivsm_packets = 0;
SXESDK_API uint ivsm_bytes = 0;
#endif /* #ifdef SXM_DEBUG_PKT_METRICS */

/* Default configuration parameters */
static IvsmConfig defaultConfig =
{
    /* signature = */       IVSM_SIGNATURE_INVALID,

    /* reminderDelay = */   2,
    /* defaultTuneSid = */  13,
    /* ipUrl = */           "",
    /* pagUrl = */          ""
};

/******************************************************************************
 *                                                                            *
 *            Internal Implementation                                         *
 *            =======================                                         *
 *                                                                            *
 ******************************************************************************/

/***************************************************************************//**
 *
 * The function reads the list of suffixes
 * and compares each read value with given value.
 *
 * \param[in] pkt pointer to structure SXMBitBuff
 * \param[in] numSuffixes number of suffixes to read
 * \param[in] suffix given IVSM ID SUFFIX value
 *
 * \retval SXM_E_OK         Match found
 * \retval SXM_E_NOENT      No match found
 * \retval SXM_E_ERROR      Encountered reading error
 * \retval SXM_E_CORRUPT    Encountered protocol violation
 *
 ******************************************************************************/
static SXMResultCode checkSuffixList(SXMBitBuff *pkt,
                                     ushort numSuffixes,
                                     ushort suffix)
{
    ushort suffixIdx = 0;
    ushort previousSuffix = 0;
    ushort currentSuffix = 0;
    SXMResultCode rc = SXM_E_NOENT;

    for (suffixIdx = 0; suffixIdx < numSuffixes; suffixIdx++)
    {
        /* (SX-9845-0376 - 5.4.7)
           SUFFIX values are stored in ascending order. */

        /* Read SUFFIX */
        NEXT_TO(ushort, currentSuffix, IVSM_SUFFIX_BITLEN);
        if (0 != pkt->err)
        {
            ERROR_PKT_EXT("SXM-1338075", "Failed to read SUFFIX[%u]", suffixIdx);
            rc = SXM_E_ERROR;
            break;
        }

        /* Check ascending order */
        if ((currentSuffix <= previousSuffix) && (suffixIdx > 0))
        {
            ERROR_PKT_EXT("SXM-1338075", "SUFFIX[%u](0x%04X) <= SUFFIX[%u](0x%04X)",
                      suffixIdx, currentSuffix, suffixIdx - 1, previousSuffix);
            rc = SXM_E_CORRUPT;
            break;
        }

        previousSuffix = currentSuffix;

        DEBUG_PKT("Comparing SUFFIX[%u](0x%04X)", suffixIdx, currentSuffix);

        if (currentSuffix > suffix)
        {
            break;
        }
        else if (currentSuffix == suffix)
        {
            DEBUG_PKT("IVSM ID SUFFIX[%u](0x%04X) match found",
                      suffixIdx, currentSuffix);

            rc = SXM_E_OK;
            break;
        }
    }

    return rc;
}

/***************************************************************************//**
 *
 * The function reads the LOWER values list
 * and compares each read value with given value.
 *
 * \param[in] pkt, pointer to structure SXMBitBuff
 * \param[in] numValues, number of values to read
 * \param[in] lowerVal, given IVSM ID LOWER value
 *
 * \retval SXM_E_OK     Match found
 * \retval SXM_E_NOENT  No match found
 * \retval SXM_E_ERROR  Encountered reading error
 *
 ******************************************************************************/
static SXMResultCode checkLowerList(SXMBitBuff *pkt,
                                    ushort numValues,
                                    ushort lowerVal)
{
    ushort valIdx = 0;
    ushort readVal = 0;
    SXMResultCode rc = SXM_E_NOENT;

    for (valIdx = 0; valIdx < numValues; valIdx++)
    {
        /* Read and check LOWER value */
        NEXT_TO(ushort, readVal, IVSM_LOWER_BITLEN);
        if (0 != pkt->err)
        {
            ERROR_PKT_EXT("SXM-1338106", "Failed to read LOWER[%u]", valIdx);
            rc = SXM_E_ERROR;
            break;
        }

        DEBUG_PKT("Comparing LOWER[%u](0x%03X)", valIdx, readVal);

        if (readVal == lowerVal)
        {
            DEBUG_PKT("IVSM ID SUFFIX LOWER[%u](0x%03X) match found",
                      valIdx, readVal);

            rc = SXM_E_OK;
            break;
        }
    }

    return rc;
}

/***************************************************************************//**
 *
 * The function reads the LEAF value and compares read value with given value.
 *
 * \param[in] pkt, pointer to structure SXMBitBuff
 * \param[in] leafVal, given IVSM ID LEAF value
 *
 * \retval SXM_E_OK     Match found
 * \retval SXM_E_NOENT  No match found
 * \retval SXM_E_ERROR  Encountered reading error
 *
 ******************************************************************************/
static SXMResultCode checkLeaf(SXMBitBuff *pkt, ushort leafVal)
{
    ushort readVal;

    /* Read FLAG */
    readVal = (ushort)FLAG();
    if (0 != pkt->err)
    {
        ERROR_PKT_EXT("SXM-1338111", "Failed to read FLAG");
        return SXM_E_ERROR;
    }

    if (0 == readVal)
    {
        /* Read LEAF */
        NEXT_TO(ushort, readVal, IVSM_LEAF_BITLEN);
        if (0 != pkt->err)
        {
            ERROR_PKT_EXT("SXM-1338113", "Failed to read LEAF");
            return SXM_E_ERROR;
        }

        DEBUG_PKT("Comparing LEAF: 0x%X", readVal);

        if (readVal == leafVal)
        {
            DEBUG_PKT("IVSM ID SUFFIX LOWER LEAF (0x%X) match found",
                      readVal);
            return SXM_E_OK;
        }
    }
    else
    {
        /* Read BITS */
        NEXT_TO(ushort, readVal, IVSM_BITS_BITLEN);
        if (0 != pkt->err)
        {
            ERROR_PKT_EXT("SXM-1338114", "Failed to read BITS");
            return SXM_E_ERROR;
        }

        DEBUG_PKT("Comparing BITS: 0x%X", readVal);

        if (0 != (readVal & (1 << leafVal)))
        {
            DEBUG_PKT("IVSM ID SUFFIX LOWER BITS (0x%X) match found",
                      readVal);
            return SXM_E_OK;
        }
    }

    return SXM_E_NOENT;
}

/***************************************************************************//**
 *
 * The function reads the list of MID & LEAF values (if LTREE is 1)
 * and compares each read value with given value.
 *
 * \param[in] pkt, pointer to structure SXMBitBuff
 * \param[in] numEntries, number of MID+LEAF entries to read
 * \param[in] lowerVal, given IVSM ID LOWER value
 *
 * \retval SXM_E_OK     Match found
 * \retval SXM_E_NOENT  No match found
 * \retval SXM_E_ERROR  Encountered reading error
 *
 ******************************************************************************/
static SXMResultCode checkMidLeafList(SXMBitBuff *pkt,
                                      ushort numEntries,
                                      ushort lowerVal)
{
    ushort entryIdx = 0;
    ushort readVal = 0;
    SXMResultCode leafCheckResult = SXM_E_NOENT;
    SXMResultCode rc = SXM_E_NOENT;

    for (entryIdx = 0; entryIdx < numEntries; entryIdx++)
    {
        /* Read and check MID value */
        NEXT_TO(ushort, readVal, IVSM_MID_BITLEN);
        if (0 != pkt->err)
        {
            ERROR_PKT_EXT("SXM-1338109", "Failed to read MID[%u]", entryIdx);
            rc = SXM_E_ERROR;
            break;
        }

        DEBUG_PKT("Comparing MID[%u](0x%02X)", entryIdx, readVal);

        if (readVal != IVSM_ID_SUFFIX_LOWER_MID(lowerVal))
        {
            /* Skip the rest of the data */
            leafCheckResult = checkLeaf(pkt, 0);
            if (SXM_E_ERROR == leafCheckResult)
            {
                rc = leafCheckResult;
                break;
            }
            else
            {
                continue;
            }
        }
        else
        {
            DEBUG_PKT("IVSM ID SUFFIX LOWER MID[%u](0x%02X) match found",
                      entryIdx, readVal);

            leafCheckResult = checkLeaf(pkt, IVSM_ID_SUFFIX_LOWER_LEAF(lowerVal));
            if (SXM_E_OK == leafCheckResult)
            {
                rc = SXM_E_OK;
                break;
            }
            else if (SXM_E_NOENT != leafCheckResult)
            {
                rc = leafCheckResult;
                break;
            }
        }
    }

    return rc;
}

/***************************************************************************//**
 *
 * The function reads the LOWER value (if LTREE is 0) and compares each read
 * value with given value.
 *
 * \param[in] pkt, pointer to structure SXMBitBuff
 * \param[in] lowerVal, given IVSM ID LOWER value
 *
 * \retval SXM_E_OK     Match found
 * \retval SXM_E_NOENT  No match found
 * \retval SXM_E_ERROR  Encountered reading error
 *
 ******************************************************************************/
static SXMResultCode checkLowerData(SXMBitBuff *pkt, ushort lowerVal)
{
    byte ltree;
    ushort lcount;

    /* Read LTREE and LCOUNT */
    NEXT_TO(byte, ltree, IVSM_LTREE_BITLEN);
    NEXT_TO_ADD(ushort, lcount, IVSM_LCOUNT_BITLEN, 1);

    if (0 != pkt->err)
    {
        ERROR_PKT_EXT("SXM-1338105", "Failed to read LTREE or LCOUNT");
        return SXM_E_ERROR;
    }

    if (0 == ltree)
    {
        DEBUG_PKT("Comparing list of LOWER values (lcount: %u)", lcount);

        return checkLowerList(pkt, lcount, lowerVal);
    }

    DEBUG_PKT("Comparing list of MID and LEAF values (lcount: %u)", lcount);

    return checkMidLeafList(pkt, lcount, lowerVal);
}

/***************************************************************************//**
 *
 * The function reads the List Contents data (if TREE is 1) and compares each
 * read value with given suffix value.
 *
 * \param[in] pkt, pointer to structure SXMBitBuff
 * \param[in] numEntries, number of entries to read
 * \param[in] suffix, given IVSM ID SUFFIX value
 *
 * \retval SXM_E_OK         Match found
 * \retval SXM_E_NOENT      No match found
 * \retval SXM_E_ERROR      Encountered reading error
 * \retval SXM_E_CORRUPT    Encountered protocol violation
 *
 ******************************************************************************/
static SXMResultCode checkListContents(SXMBitBuff *pkt,
                                       ushort numEntries,
                                       ushort suffix)
{
    ushort entryIdx = 0;
    byte previousUpperVal = 0;
    byte currentUpperVal = 0;
    BOOL upperMatchFound = FALSE;
    SXMResultCode lowerCheckResult = SXM_E_NOENT;
    SXMResultCode rc = SXM_E_NOENT;

    for (entryIdx = 0; entryIdx < numEntries; entryIdx++)
    {
        /* (SX-9845-0376 - 5.5.1)
           UPPER values are stored in numerical order.
           The same UPPER may occur multiple times. */

        /* Read UPPER */
        NEXT_TO(byte, currentUpperVal, IVSM_UPPER_BITLEN);
        if (0 != pkt->err)
        {
            ERROR_PKT_EXT("SXM-1338099", "Failed to read UPPER[%u]", entryIdx);
            rc = SXM_E_ERROR;
            break;
        }

        DEBUG_PKT("Comparing UPPER[%u](0x%X)", entryIdx, currentUpperVal);

        /* Check numerical order */
        if ((currentUpperVal < previousUpperVal) && (entryIdx > 0))
        {
            ERROR_PKT_EXT("SXM-1338099", "UPPER[%u](0x%X) < UPPER[%u](0x%X)",
                          entryIdx, currentUpperVal, entryIdx - 1,
                          previousUpperVal);
            rc = SXM_E_CORRUPT;
            break;
        }

        previousUpperVal = currentUpperVal;

        if (currentUpperVal > IVSM_ID_SUFFIX_UPPER(suffix))
        {
            break;
        }
        else if (currentUpperVal < IVSM_ID_SUFFIX_UPPER(suffix))
        {
            /* Skip the rest of the data */
            lowerCheckResult = checkLowerData(pkt, 0);
            if (SXM_E_ERROR == lowerCheckResult)
            {
                rc = lowerCheckResult;
                break;
            }
            else
            {
                continue;
            }
        }
        else
        {
            DEBUG_PKT("IVSM ID SUFFIX UPPER[%u](0x%X) match found",
                      entryIdx, currentUpperVal);

            upperMatchFound = TRUE;
        }

        lowerCheckResult =
            checkLowerData(pkt, IVSM_ID_SUFFIX_LOWER(suffix));
        if (SXM_E_OK == lowerCheckResult)
        {
            if (TRUE == upperMatchFound)
            {
                rc = SXM_E_OK;
                break;
            }
        }
        else if (SXM_E_NOENT != lowerCheckResult)
        {
            rc = lowerCheckResult;
            break;
        }
    }

    return rc;
}

/***************************************************************************//**
 *
 * The function reads the SUFFIX data and compares read value with given value.
 *
 * \param[in] pkt pointer to structure SXMBitBuff
 * \param[in] pBuff input buffer pointer
 * \param[in] bufSize input buffer size
 * \param[in] suffix given IVSM ID SUFFIX value
 *
 * \retval SXM_E_OK         Match found
 * \retval SXM_E_NOENT      No match found
 * \retval SXM_E_ERROR      Encountered reading error
 * \retval SXM_E_CORRUPT    Encountered protocol violation
 *
 ******************************************************************************/
static SXMResultCode checkIvsmSuffix(SXMBitBuff *pkt,
                                     const byte *pBuff,
                                     uint bufSize,
                                     ushort suffix)
{
    byte tree = 0;
    ushort count = 0;
    ushort offset = 0;
    SXMBitBuff offsetBitBuf;

    /* Read TREE, COUNT and OFFSET */
    NEXT_TO(byte, tree, IVSM_TREE_BITLEN);
    NEXT_TO_ADD(ushort, count, IVSM_COUNT_BITLEN, 1);
    NEXT_TO(ushort, offset, IVSM_OFFSET_BITLEN);

    if (0 != pkt->err)
    {
        ERROR_PKT_EXT("SXM-1338075", "Failed to read TREE, COUNT or OFFSET");
        return SXM_E_ERROR;
    }

    if (0 == tree)
    {
        /* If COUNT is only 1,
           then the OFFSET field contains the SUFFIX value */
        if (1 == count)
        {
            DEBUG_PKT("Comparing single SUFFIX: 0x%04X", offset);

            if (suffix == offset)
            {
                DEBUG_PKT("IVSM ID single SUFFIX (0x%04X) match found",
                          suffix);
                return SXM_E_OK;
            }
            else
            {
                return SXM_E_NOENT;
            }
        }
        else
        {
            DEBUG_PKT("Comparing list of SUFFIX values (count: %u)", count);

            /* Prepare bit buffer */
            sxm_bitbuff_setup(&offsetBitBuf,
                              (byte*)(pBuff + offset),
                              bufSize - offset);

            /* Read and check list of suffixes */
            return checkSuffixList(&offsetBitBuf, count, suffix);
        }
    }

    DEBUG_PKT("Comparing List Contents (count: %u)", count);

    /* Prepare bit buffer */
    sxm_bitbuff_setup(&offsetBitBuf,
                        (byte*)(pBuff + offset),
                        bufSize - offset);

    /* Read and check a sequence of Contents Items */
    return checkListContents(&offsetBitBuf, count, suffix);
}

/***************************************************************************//**
 *
 * The function reads the IVSM ID data and compares read value with given value.
 *
 * \param[in] pkt pointer to structure SXMBitBuff
 * \param[in] pBuff input buffer pointer
 * \param[in] bufSize input buffer size
 * \param[in] pRadioIvsmID pointer to the IvsmId structure
 *
 * \retval SXM_E_OK         Match found
 * \retval SXM_E_NOENT      No match found
 * \retval SXM_E_ERROR      Encountered reading error
 * \retval SXM_E_CORRUPT    Encountered protocol violation
 *
 ******************************************************************************/
static SXMResultCode checkIvsmId(SXMBitBuff *pkt,
                                 const byte *pBuff,
                                 uint bufSize,
                                 const IvsmId *pRadioIvsmId)
{
    ushort dirCount = 0;
    ushort prefixIdx = 0;
    uint currentPrefix = 0;
    uint previousPrefix = 0;
    BOOL prefixMatchFound = FALSE;
    SXMResultCode suffixCheckResult = SXM_E_NOENT;
    SXMResultCode rc = SXM_E_NOENT;

    /* Read DCOUNT */
    NEXT_TO_ADD(ushort, dirCount, IVSM_DCOUNT_BITLEN, 1);
    if (0 != pkt->err)
    {
        ERROR_PKT_EXT("SXM-1338065", "Failed to read DCOUNT");
        return SXM_E_ERROR;
    }

    DEBUG_PKT("DCOUNT: %u", dirCount);

    for (prefixIdx = 0; prefixIdx < dirCount; prefixIdx++)
    {
        /* (SX-9845-0376 - 5.4.2)
           PREFIX values are stored in numerical order.
           The same PREFIX may occur multiple times.
           The radio is not being addressed when
           it detects a PREFIX value greater than its own. */

        /* Read PREFIX */
        NEXT(currentPrefix, IVSM_PREFIX_BITLEN);
        if (0 != pkt->err)
        {
            ERROR_PKT_EXT("SXM-1338068", "Failed to read PREFIX[%u]", prefixIdx);
            rc = SXM_E_ERROR;
            break;
        }

        /* Check numerical order */
        if ((currentPrefix < previousPrefix) && (prefixIdx > 0))
        {
            ERROR_PKT_EXT("SXM-1338068", "PREFIX[%u](0x%05X) < PREFIX[%u](0x%05X)",
                          prefixIdx, currentPrefix, prefixIdx - 1, previousPrefix);
            rc = SXM_E_CORRUPT;
            break;
        }

        previousPrefix = currentPrefix;

        DEBUG_PKT("Comparing PREFIX[%u](0x%05X)",
                  prefixIdx, currentPrefix);

        if (currentPrefix > pRadioIvsmId->prefix)
        {
            DEBUG_PKT("Prefix[%u] (%u) > Radio IVSM ID Prefix (%u)."
                      " Stop processing.",
                      prefixIdx, currentPrefix, pRadioIvsmId->prefix);
            break;
        }
        else if (currentPrefix < pRadioIvsmId->prefix)
        {
            /* Skip TREE, COUNT and OFFSET */
            SKIP(IVSM_TREE_BITLEN + IVSM_COUNT_BITLEN + IVSM_OFFSET_BITLEN);
            if (0 != pkt->err)
            {
                ERROR_PKT_EXT("SXM-1338075", "Failed to read TREE, COUNT or OFFSET");
                rc = SXM_E_ERROR;
                break;
            }
            else
            {
                continue;
            }
        }
        else
        {
            DEBUG_PKT("IVSM ID PREFIX[%u](0x%05X) match found",
                      prefixIdx, currentPrefix);

            prefixMatchFound = TRUE;
        }

        /* Read and check the rest of ID data */
        suffixCheckResult = checkIvsmSuffix(pkt, pBuff, bufSize,
                                            pRadioIvsmId->suffix);
        if (SXM_E_OK == suffixCheckResult)
        {
            if (TRUE == prefixMatchFound)
            {
                /* The radio is being addressed */
                rc = SXM_E_OK;
                break;
            }
        }
        else if (SXM_E_NOENT != suffixCheckResult)
        {
            rc = suffixCheckResult;
            break;
        }
    }

    if (SXM_E_OK == rc)
    {
        DEBUG_PKT("IVSM ID (0x%05X-0x%04X) match found",
                  pRadioIvsmId->prefix, pRadioIvsmId->suffix);
    }
    else if (SXM_E_NOENT == rc)
    {
        DEBUG_PKT("IVSM ID (0x%05X-0x%04X) match not found",
                  pRadioIvsmId->prefix, pRadioIvsmId->suffix);
    }

    return rc;
}

/***************************************************************************//**
 *
 * The function retrieves Radio IVSM ID from the SXi level.
 *
 * \param[in] pRet pointer to IvsmId structure
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE SDK is not started
 * \retval SXM_E_NOENT IVSM ID info is unavailable
 *
 ******************************************************************************/
static SXMResultCode getRadioIvsmId(IvsmId *pRet)
{
    SXMResultCode rc;
#if (SXM_USE_GEN8)
    SXMModuleConfigResponse configInfo;

    rc = (SXMResultCode)sxm_sxi8_config_response_extract(&configInfo);
    if (SXM_E_OK == rc)
    {
        /* Fill IvsmId structure */
        pRet->prefix = SXM_IVSM_PREFIX_BITMASK &
                       ((configInfo.ivsmId[2]) |
                        (configInfo.ivsmId[1] << 8) |
                        (configInfo.ivsmId[0] << 16));
        pRet->suffix = (ushort)(SXM_IVSM_SUFFIX_BITMASK &
                               ((configInfo.ivsmId[4]) |
                                (configInfo.ivsmId[3]) << 8));
    }
#else
    SXMSubscription subsInfo;

    rc = (SXMResultCode)sxm_sxi_extract_subscription(&subsInfo);
    if (SXM_E_OK == rc)
    {
        /* Fill IvsmId structure */
        pRet->prefix =
            (subsInfo.ivsm_id >> IVSM_SUFFIX_BITLEN) & SXM_IVSM_PREFIX_BITMASK;
        pRet->suffix =
            subsInfo.ivsm_id & SXM_IVSM_SUFFIX_BITMASK;
    }
#endif
    return rc;
}

/***************************************************************************//**
 *
 * The function discards previously received recipe data
 * and sets ID of the new recipe to be received.
 *
 * \param[in] pRecipe pointer to IvsmRecipe structure
 * \param[in] recipeId newly assigned Recipe ID
 *
 ******************************************************************************/
static void resetRecipe(IvsmRecipe *pRecipe, ushort recipeId)
{
    pRecipe->numRows = 0;
    pRecipe->signature = IVSM_SIGNATURE_INVALID;
    pRecipe->nextSequenceNumber = 0;
    /* Set new recipe ID which shall be used
       in Recipe Carousel processing. */
    pRecipe->recipeId = recipeId;

    return;
}

/***************************************************************************//**
 *
 * The function discards previously received MAIN recipe data
 * and sets new ID of the MAIN recipe to be received.
 * The function also resets current IVSM message as well as
 * all campaign flags except FTA flag.
 *
 * \param[in,out] pointer to IvsmInfoIndex structure
 * \param[in] recipeId newly assigned Recipe ID
 *
 ******************************************************************************/
static void resetMainRecipe(IvsmInfoIndex *pIndex, ushort newRecipeId)
{
    DEBUG_PKT("Reset Main Recipe");
    resetRecipe(&pIndex->mainRecipe, newRecipeId);

    /* Reset currentMsgUid if required */
    if (IVSM_RECIPE_TYPE_MAIN ==
        IVSM_MSG_UID_TO_RECIPE_TYPE(pIndex->currentMsgUid))
    {
        if (0 != pIndex->currentMsgUid)
        {
            EVENT_PKT("Message became unavailable: UID %u "
                      "(Recipe Type: %u, Counter: %u, Row: %u, MsgId: %u, AckType: %d)",
                      pIndex->currentMsgUid,
                      IVSM_MSG_UID_TO_RECIPE_TYPE(pIndex->currentMsgUid),
                      IVSM_MSG_UID_TO_COUNTER(pIndex->currentMsgUid),
                      IVSM_MSG_UID_TO_ROW_IDX(pIndex->currentMsgUid),
                      SXM_IVSM_UID_TO_MSG_ID(pIndex->currentMsgUid),
                      IVSM_MSG_UID_TO_ACK_TYPE(pIndex->currentMsgUid));

            pIndex->currentMsgUid = 0;
            service->actualUpdateMask |= SXM_IVSM_UPDATE_TYPE_MESSAGE;
        }
    }

    DEBUG_PKT("Reset all campaign flags except FTA flag");
    pIndex->campaignFlags &= SXM_IVSM_FLAG_FTA;

    return;
}

/***************************************************************************//**
 *
 * The function discards previously received FTA recipe data
 * and sets new ID of the FTA recipe to be received.
 * The function also resets current IVSM message as well as FTA campaign flag.
 *
 * \param[in,out] pointer to IvsmInfoIndex structure
 * \param[in] recipeId newly assigned Recipe ID
 *
 ******************************************************************************/
static void resetFtaRecipe(IvsmInfoIndex *pIndex, ushort newRecipeId)
{
    DEBUG_PKT("Reset FTA Recipe");
    resetRecipe(&pIndex->ftaRecipe, newRecipeId);

    /* Reset currentMsgUid if required */
    if (IVSM_RECIPE_TYPE_FTA ==
        IVSM_MSG_UID_TO_RECIPE_TYPE(pIndex->currentMsgUid))
    {
        if (0 != pIndex->currentMsgUid)
        {
            EVENT_PKT("Message became unavailable: UID %u "
                      "(Recipe Type: %u, Counter: %u, Row: %u, MsgId: %u, AckType: %d)",
                      pIndex->currentMsgUid,
                      IVSM_MSG_UID_TO_RECIPE_TYPE(pIndex->currentMsgUid),
                      IVSM_MSG_UID_TO_COUNTER(pIndex->currentMsgUid),
                      IVSM_MSG_UID_TO_ROW_IDX(pIndex->currentMsgUid),
                      SXM_IVSM_UID_TO_MSG_ID(pIndex->currentMsgUid),
                      IVSM_MSG_UID_TO_ACK_TYPE(pIndex->currentMsgUid));

            pIndex->currentMsgUid = 0;
            service->actualUpdateMask |= SXM_IVSM_UPDATE_TYPE_MESSAGE;
        }
    }

    DEBUG_PKT("Reset FTA campaign flag");
    pIndex->campaignFlags =
        (ushort)(pIndex->campaignFlags & (~SXM_IVSM_FLAG_FTA));

    return;
}

/***************************************************************************//**
 *
 * The function reads Recipe Assignment Info.
 *
 * \param[in] signature Radio Assignment AU sugnature
 * \param[in] pkt pointer to SXMBitBuff structure
 * \param[in,out] pAssignment pointer to IvsmRadioAssignment structure
 * \param[out] pUpdateMask pointer to update mask filled by bitset combination
 *                         of SXM_IVSM_UPDATE_TYPE_... values
 *
 * \retval SXM_E_OK      Success
 * \retval SXM_E_ERROR   Encountered reading error
 * \retval SXM_E_CORRUPT Encountered protocol violation
 *
 *****************************************************************************/
static SXMResultCode readAssignmentInfo(uint signature,
                                        SXMTime_t currentTimeUtc,
                                        SXMBitBuff *pkt,
                                        IvsmRadioAssignment *pAssignment,
                                        byte *pUpdateMask)
{
    int readMainRecipeId = -1;
    int readFtaRecipeId = -1;
    int readDataRecipeId = -1;
    int readAudioRefDate = -1;
    int readDataRefDate = -1;
    byte readResetHideFlag = 0;

    /* Reset the update mask */
    *pUpdateMask = SXM_IVSM_UPDATE_TYPE_NONE;

    /* Read Main Recipe ID */
    if (0 != FLAG())
    {
        NEXT_TO(int, readMainRecipeId, IVSM_RECIPE_ID_BITLEN);
    }

    /* Read FTA Recipe ID */
    if (0 != FLAG())
    {
        NEXT_TO(int, readFtaRecipeId, IVSM_RECIPE_ID_BITLEN);
    }

    /* Read Data Recipe ID
       (reserved for future use per IVSM Protocol v1.2) */
    if (0 != FLAG())
    {
        NEXT_TO(int, readDataRecipeId, IVSM_RECIPE_ID_BITLEN);
    }

    /* Read Reference Dates */
    if (0 != FLAG())
    {
        NEXT_TO(int, readAudioRefDate, IVSM_REFERENCE_DATE_BITLEN);
    }

    if (0 != FLAG())
    {
        NEXT_TO(int, readDataRefDate, IVSM_REFERENCE_DATE_BITLEN);
    }

    /* Read Reset Hide Flag option */
    NEXT_TO(byte, readResetHideFlag, IVSM_RESET_HIDE_FLAG_BITLEN);

    if (0 != pkt->err)
    {
        ERROR_PKT_EXT("SXM-1350612", "Failed to read ASSIGNMENT Info");
        return SXM_E_ERROR;
    }

    if (0 == readMainRecipeId)
    {
        WARN_PKT_EXT("SXM-1356356", "MAIN Recipe ID = 0 (assignment signature: %u)", signature);
        if (0 == readFtaRecipeId)
        {
            ERROR_PKT_EXT("SXM-1356356", "Both MAIN and FTA Resipe IDs = 0");
            return SXM_E_CORRUPT;
        }
    }

    if (0 == readFtaRecipeId)
    {
        WARN_PKT_EXT("SXM-1356356", "FTA Recipe ID = 0 (assignment signature: %u)", signature);
    }

    if (0 == readDataRecipeId)
    {
        WARN_PKT_EXT("SXM-1356356", "DATA Recipe ID = 0 (assignment signature: %u)", signature);
    }

    /* Check if the Main Recipe ID is changed */
    if (readMainRecipeId != -1)
    {
        /* Save signature */
        pAssignment->mainAssignmentSignature = signature;

        if (readMainRecipeId != (int)pAssignment->mainRecipeId) {
            /* Update Main Recipe ID */
            pAssignment->mainRecipeId = (ushort)readMainRecipeId;
            /* Set update flag */
            *pUpdateMask |= SXM_IVSM_UPDATE_TYPE_ASSIGNMENT;
        }
    }

    if (readFtaRecipeId != -1)
    {
        /* Save signature */
        pAssignment->ftaAssignmentSignature = signature;

        if (readFtaRecipeId != (int)pAssignment->ftaRecipeId) {
            /* Update FTA Recipe ID  */
            pAssignment->ftaRecipeId = (ushort)readFtaRecipeId;
            /* Set update flag */
            *pUpdateMask |= SXM_IVSM_UPDATE_TYPE_ASSIGNMENT;
        }
    }

    /* Save reference dates as EPOCH */
    if (readAudioRefDate != -1)
    {
        pAssignment->audioRefDate =
            (ushort)(readAudioRefDate + IVSM_BASE_EPOCH);

        /* Set update flag */
        *pUpdateMask |= SXM_IVSM_UPDATE_TYPE_ASSIGNMENT;
    }

    if (readDataRefDate != -1)
    {
        pAssignment->dataRefDate =
            (ushort)(readDataRefDate + IVSM_BASE_EPOCH);

        /* Set update flag */
        *pUpdateMask |= SXM_IVSM_UPDATE_TYPE_ASSIGNMENT;
    }

    /* Reset Hide Flags if required */
    if (1 == readResetHideFlag)
    {
        pAssignment->receivedHideFlags = SXM_IVSM_MTYPE_UNDEFINED;

        /* Set update flag */
        *pUpdateMask |= SXM_IVSM_UPDATE_TYPE_HIDE_FLAGS;
    }

    if (SXM_IVSM_UPDATE_TYPE_NONE == *pUpdateMask)
    {
        ERROR_PKT_EXT("SXM-1350612", "No assignment info present");
        return SXM_E_CORRUPT;
    }

    /* Save receipt time */
    pAssignment->assignmentReceiptTime = currentTimeUtc;

    DEBUG_PKT("Read assignment: "
              "sig: %5u, mainRecipe: %3d, ftaRecipe: %3d, "
              "dataRecipe: %3d, "
              "audioRefDate: %5d, dataRefDate: %5d, resetHideFlag: %u",
              signature, readMainRecipeId, readFtaRecipeId,
              readDataRecipeId,
              readAudioRefDate, readDataRefDate, readResetHideFlag);

    return SXM_E_OK;
}

/***************************************************************************//**
 *
 * The function processes Recipe Assignment (RECIPE_OR_HIDE = 0).
 *
 * \param[in,out] pIndex pointer to IvsmInfoIndex structure
 * \param[in] signature Radio Assignment AU sugnature
 * \param[in] pkt pointer to SXMBitBuff structure
 * \param[in] pBuff input buffer pointer
 * \param[in] bufSize input data size
 *
 *****************************************************************************/
static void processRecipeAssignment(IvsmInfoIndex *pIndex,
                                    uint signature,
                                    SXMBitBuff *pkt,
                                    const byte *pBuff,
                                    uint bufSize)
{
    IvsmRadioAssignment readAssignment = pIndex->assignment;
    byte updateMask = SXM_IVSM_UPDATE_TYPE_NONE;
    IvsmId radioIvsmId;
    SXMResultCode rc = SXM_E_OK;
    SXMTime_t currentTimeUtc = 0;

    /* Check SIGNATURE */
    if ((signature == pIndex->assignment.mainAssignmentSignature) ||
        (signature == pIndex->assignment.ftaAssignmentSignature))
    {
        DEBUG_PKT("RECIPE ASSIGNMENT is already saved"
                  " (same signature: %u)", signature);
        return;
    }

    currentTimeUtc = sxm_time_now_utc();
    if (0 == currentTimeUtc) {
        DEBUG_PKT("SXe Time is not available yet. Skip assignment processing.");
        return;
    }

    /* Read and verify Assignment Info */
    rc = readAssignmentInfo(signature, currentTimeUtc, pkt, &readAssignment, &updateMask);
    if (SXM_E_OK != rc)
    {
        ERROR_PKT_EXT("SXM-1350612", "Recipe Assignment Info processing failed (%s)"
                      " (signature: %u)", sxm_sdk_format_result(rc), signature);
        return;
    }

    /* Get Radio IVSM ID (by means of SXI API) */
    rc = getRadioIvsmId(&radioIvsmId);
    if (SXM_E_OK != rc)
    {
        ERROR_PKT_EXT("SXM-1344230",
            "Failed to get Radio IVSM ID from SXi (%s)",
            sxm_sdk_format_result(rc));
        return;
    }

    DEBUG_PKT("RADIO IVSM ID: 0x%05X-0x%04X",
              radioIvsmId.prefix, radioIvsmId.suffix);

    /* Read and compare IVSM ID */
    rc = checkIvsmId(pkt, pBuff, bufSize, &radioIvsmId);
    if (SXM_E_OK == rc)
    {
        /* Check if the Main Recipe ID is changed */
        if (readAssignment.mainRecipeId != pIndex->assignment.mainRecipeId)
        {
            DEBUG_PKT("Main Recipe ID is changed (%u -> %u)",
                      pIndex->assignment.mainRecipeId,
                      readAssignment.mainRecipeId);

            resetMainRecipe(pIndex, readAssignment.mainRecipeId);
        }

        if (readAssignment.ftaRecipeId != pIndex->assignment.ftaRecipeId)
        {
            DEBUG_PKT("FTA Recipe ID is changed (%u -> %u)",
                      pIndex->assignment.ftaRecipeId,
                      readAssignment.ftaRecipeId);

            resetFtaRecipe(pIndex, (ushort)readAssignment.ftaRecipeId);
        }

        /* Reset Hide Flags if required */
        if (0 != (updateMask & SXM_IVSM_UPDATE_TYPE_HIDE_FLAGS))
        {
            DEBUG_PKT("Reset HIDE flags");
            pIndex->hideFlags = SXM_IVSM_MTYPE_UNDEFINED;
        }

        /* Save read assignment */
        pIndex->assignment = readAssignment;

        /* Set update mask */
        service->actualUpdateMask |= updateMask;

        EVENT_PKT("SAVED ASSIGNMENT: "
                  "signature: %05u, mainRecipeId: %03d, ftaRecipeId: %03d, "
                  "audioRefDate: %05d, dataRefDate: %05d (updateMask: 0x%X)",
                  signature, readAssignment.mainRecipeId,
                  readAssignment.ftaRecipeId, readAssignment.audioRefDate,
                  readAssignment.dataRefDate, updateMask);
    }

    if ((SXM_E_OK != rc) && (SXM_E_NOENT != rc))
    {
        ERROR_PKT_EXT("SXM-1350612",
                  "IVSM ID processing failed "
                  "for Recipe Assignment: "
                  "signature: %05u, mainRecipeId: %03d, ftaRecipeId: %03d, "
                  "audioRefDate: %05d, dataRefDate: %05d (updateMask: 0x%X)",
                  signature, readAssignment.mainRecipeId,
                  readAssignment.ftaRecipeId, readAssignment.audioRefDate,
                  readAssignment.dataRefDate, updateMask);
    }
    else
    {
        SXM_IVSM_LOG_ASSIGNMENT_DATA_COMPLETE(signature,
                                              readAssignment.mainRecipeId,
                                              readAssignment.ftaRecipeId,
                                              readAssignment.audioRefDate,
                                              readAssignment.dataRefDate,
                                              service->actualUpdateMask);
    }

    return;
}

/***************************************************************************//**
 *
 * The function processes Hide Flags Mask (RECIPE_OR_HIDE = 1).
 *
 * \param[in,out] pIndex pointer to IvsmInfoIndex structure
 * \param[in] signature Radio Assignment AU sugnature
 * \param[in] pkt pointer to SXMBitBuff structure
 * \param[in] pBuff input buffer pointer
 * \param[in] bufSize input data size
 *
 *****************************************************************************/
static void processHideFlagsMask(IvsmInfoIndex *pIndex,
                                 uint signature,
                                 SXMBitBuff *pkt,
                                 const byte *pBuff,
                                 uint bufSize)
{
    ushort hideFlagsMask = SXM_IVSM_MTYPE_UNDEFINED;
    IvsmId radioIvsmId;
    SXMResultCode rc = SXM_E_OK;
    SXMTime_t currentTimeUtc = 0;

    /* Check SIGNATURE */
    if (signature == pIndex->assignment.hideFlagsSignature)
    {
        DEBUG_PKT("HIDE FLAGS ASSIGNMENT is already saved"
                  " (same signature: %u)", signature);
        return;
    }

    currentTimeUtc = sxm_time_now_utc();
    if (0 == currentTimeUtc) {
        DEBUG_PKT("SXe Time is not available yet. Skip hide flags processing.");
        return;
    }

    /* Read HIDE_FLAG_BITMASK */
    NEXT_TO(ushort, hideFlagsMask, IVSM_HIDE_FLAG_BITMASK_BITLEN);

    /* Read EXT_HIDE_FLAG_BITMASK */
    if (0 != FLAG())
    {
        ushort extHideFlagsMask = SXM_IVSM_MTYPE_UNDEFINED;

        NEXT_TO(ushort, extHideFlagsMask, IVSM_HIDE_FLAG_BITMASK_BITLEN);

        hideFlagsMask |= (ushort)(extHideFlagsMask << IVSM_HIDE_FLAG_BITMASK_BITLEN);

        WARN_PKT_EXT("SXM-1333693", "EXT_HIDE_FLAG_BITMASK value %u is present,"
                     " but it is not required by Protocol v1.2", extHideFlagsMask);
    }

    if (0 != pkt->err)
    {
        ERROR_PKT_EXT("SXM-1333691", "Failed to read HIDE_FLAG_BITMASK");
        return;
    }

    DEBUG_PKT("HIDE_FLAG_BITMASK: 0x%X", hideFlagsMask);

    /* Get Radio IVSM ID (by means of SXI API) */
    rc = getRadioIvsmId(&radioIvsmId);
    if (SXM_E_OK != rc)
    {
        ERROR_PKT_EXT("SXM-1344230",
            "Failed to get Radio IVSM ID from SXi (%s)",
            sxm_sdk_format_result(rc));
        return;
    }

    DEBUG_PKT("RADIO IVSM ID: 0x%05X-0x%04X",
              radioIvsmId.prefix, radioIvsmId.suffix);

    /* Read and compare IVSM ID */
    rc = checkIvsmId(pkt, pBuff, bufSize, &radioIvsmId);
    if (SXM_E_OK == rc)
    {
        /* Update received flags */
        if (hideFlagsMask != pIndex->assignment.receivedHideFlags)
        {
            EVENT_PKT("ASSIGNED HIDE FLAGS UPDATE: 0x%X -> 0x%X",
                      pIndex->assignment.receivedHideFlags, hideFlagsMask);

            pIndex->assignment.receivedHideFlags = hideFlagsMask;

            /* Set update flag */
            service->actualUpdateMask |= SXM_IVSM_UPDATE_TYPE_HIDE_FLAGS;
        }

        if (hideFlagsMask != pIndex->hideFlags)
        {
            EVENT_PKT("SAVED HIDE FLAGS UPDATE: 0x%X -> 0x%X",
                      pIndex->hideFlags, hideFlagsMask);

            pIndex->hideFlags = hideFlagsMask;

            /* Set update flag */
            service->actualUpdateMask |= SXM_IVSM_UPDATE_TYPE_HIDE_FLAGS;
        }

        /* Save receipt time and signature */
        pIndex->assignment.hideFlagsReceiptTime = currentTimeUtc;
        pIndex->assignment.hideFlagsSignature = signature;
    }

    if ((SXM_E_OK != rc) && (SXM_E_NOENT != rc))
    {
        ERROR_PKT_EXT("SXM-1350612",
                  "IVSM ID processing failed "
                  "for Hide Flags Assignment: "
                  "signature: %u, hideFlagsMask: 0x%X",
                  signature, hideFlagsMask);
    }
    else
    {
        SXM_IVSM_LOG_HIDE_FLAGS_DATA_COMPLETE(signature, hideFlagsMask);
    }

    return;
}

/***************************************************************************//**
 *
 * The function processes Radio Assignment Carousel (CARID 0) data.
 *
 * \param[in] pkt pointer to SXMBitBuff structure
 * \param[in] pBuff input buffer pointer
 * \param[in] bufSize input data size
 *
 *****************************************************************************/
static void processRadioAssignmentCarousel(SXMBitBuff *pkt,
                                           const byte *pBuff,
                                           uint bufSize)
{
    IvsmInfoIndex *pIndex = &service->pCycleData->uIndex.index[0];
    uint signature;
    byte recipeOrHide;

    /* Read SIGNATURE and RECIPE_OR_HIDE flag */
    NEXT(signature, IVSM_SIGNATURE_BITLEN);
    NEXT_TO(byte, recipeOrHide, IVSM_RECIPE_OR_HIDE_BITLEN);

    if (0 != pkt->err)
    {
        ERROR_PKT_EXT("SXM-1333677", "Failed to read SIGNATURE or RECIPE_OR_HIDE");
        return;
    }

    if (0 == signature)
    {
        WARN_PKT("ASSIGNMENT SIGNATURE = 0 (RECIPE_OR_HIDE: %u)", recipeOrHide);
    }

    SXM_IVSM_LOG_ASSIGNMENT_AU(signature);

    if (IVSM_RECIPE_OR_HIDE_VAL_RECIPE == recipeOrHide)
    {
        DEBUG_PKT("RECIPE ASSIGNMENT");
        processRecipeAssignment(pIndex, signature, pkt, pBuff, bufSize);
    }
    else
    {
        DEBUG_PKT("HIDE FLAGS ASSIGNMENT");
        processHideFlagsMask(pIndex, signature, pkt, pBuff, bufSize);
    }

    return;
}

/***************************************************************************//**
 *
 * The function reads the last four bytes (little endian) in bit buffer to
 * determine the size of the uncompressed file in bytes.
 *
 * \param[in] pkt pointer to SXMBitBuff structure
 *
 * \retval The size of the uncompressed data in bytes
 *
 ******************************************************************************/
static uint getUncompressedSize(SXMBitBuff *pkt)
{
    byte idx;
    byte *pSizeData = pkt->e - IVSM_DEFLATE_DATA_SIZE_BYTELEN;
    uint ret = 0;

    /* Last 4 bytes (little endian) contain uncompressed size */
    for (idx = 0; idx < IVSM_DEFLATE_DATA_SIZE_BYTELEN; idx++)
    {
        ret |= (uint)(pSizeData[idx] << (idx * SXM_ARCH_BITS_IN_BYTE));
    }

    return ret;
}

/***************************************************************************//**
 *
 * The function releases CSV parser's resources.
 *
 * \param[in] pIvsmCsv pointer to IvsmCsvParser structure
 *
 ******************************************************************************/
static void deinitIvsmCsvParser(IvsmCsvParser *pIvsmCsv)
{
    if (pIvsmCsv->pGenericCsv)
    {
        sxm_csv_delete(pIvsmCsv->pGenericCsv);
        pIvsmCsv->pGenericCsv = NULL;
    }

    return;
}

/***************************************************************************//**
 *
 * The function requests and checks CSV index by column name.
 *
 * \param[in] pCsv pointer to SxmCsvParser structure
 * \param[in] colName column name
 * \param[out] pRet pointer byte which is filled by the call
 *
 * \retval SXM_E_OK    Success
 * \retval SXM_E_INVAL No corresponding column is found
 *
 ******************************************************************************/
static SXMResultCode getCsvIndex(SxmCsvParser *pCsv, const char *colName, byte *pRet)
{
    int index = sxm_csv_index(pCsv, colName);
    if (index < 0)
    {
        ERROR_PKT_EXT("SXM-1338548", "Column '%s' is not found", colName);
        return SXM_E_INVAL;
    }

    *pRet = (byte)index;
    return SXM_E_OK;
}

/***************************************************************************//**
 *
 * The function initializes CSV Parser's resources.
 *
 * \param[in] recipeId recipe ID
 * \param[in] pData input data buffer
 * \param[in] dataSize input data size
 * \param[in] recipeType either IVSM_RECIPE_TYPE_FTA or IVSM_RECIPE_TYPE_MAIN
 * \param[in] pIvsmCsv pointer to IvsmCsvParser structure
 *
 * \retval SXM_E_OK      Success
 * \retval SXM_E_FAULT   NULL parameter
 * \retval SXM_E_INVAL   Invalid parameter
 * \retval SXM_E_NOMEM   Out of memory
 *
 ******************************************************************************/
static SXMResultCode initIvsmCsvParser(ushort recipeId,
                                       char *pData,
                                       uint dataSize,
                                       byte recipeType,
                                       IvsmCsvParser *pIvsmCsv)
{
    /* Create generic CSV Parser */
    SXMResultCode rc =
        (SXMResultCode)sxm_csv_buffer_new(pData, dataSize,
                                          IVSM_RECIPE_ROW_LEN_MAX,
                                          SXM_CSV_OPTION_NONE,
                                          '|', &pIvsmCsv->pGenericCsv);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    /* Reset sequence number */
    pIvsmCsv->lastSeqNum = 0;
    pIvsmCsv->recipeId = recipeId;
    pIvsmCsv->recipeType = recipeType;
    pIvsmCsv->detectedTrigger = IVSM_TRIG_VAL_UNSUPPORTED;

    /* Init columns indexes */
    rc = getCsvIndex(pIvsmCsv->pGenericCsv,
            IVSM_SEQ_COL_NAME, &pIvsmCsv->seqIdx);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pIvsmCsv->pGenericCsv,
            IVSM_FLAGS_COL_NAME, &pIvsmCsv->flagsIdx);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pIvsmCsv->pGenericCsv,
            IVSM_FVAL_COL_NAME, &pIvsmCsv->fvalIdx);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pIvsmCsv->pGenericCsv,
            IVSM_STYPE_COL_NAME, &pIvsmCsv->stypeIdx);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pIvsmCsv->pGenericCsv,
            IVSM_TRIG_COL_NAME, &pIvsmCsv->trigIdx);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pIvsmCsv->pGenericCsv,
            IVSM_START_COL_NAME, &pIvsmCsv->startIdx);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pIvsmCsv->pGenericCsv,
            IVSM_END_COL_NAME, &pIvsmCsv->endIdx);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pIvsmCsv->pGenericCsv,
            IVSM_EVENT_COL_NAME, &pIvsmCsv->eventIdx);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pIvsmCsv->pGenericCsv,
            IVSM_EVENT_ARG_COL_NAME, &pIvsmCsv->eventArgIdx);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pIvsmCsv->pGenericCsv,
            IVSM_MTYPE_COL_NAME, &pIvsmCsv->mtypeIdx);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pIvsmCsv->pGenericCsv,
            IVSM_MSG_ID_COL_NAME, &pIvsmCsv->msgidIdx);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pIvsmCsv->pGenericCsv,
            IVSM_SN_SHORT_COL_NAME, &pIvsmCsv->snShortIdx);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pIvsmCsv->pGenericCsv,
            IVSM_SN_LONG_COL_NAME, &pIvsmCsv->snLongIdx);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pIvsmCsv->pGenericCsv,
            IVSM_SN_CLIP_COL_NAME, &pIvsmCsv->snClipIdx);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pIvsmCsv->pGenericCsv,
            IVSM_OT_SHORT_COL_NAME, &pIvsmCsv->otShortIdx);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pIvsmCsv->pGenericCsv,
            IVSM_OT_LONG_COL_NAME, &pIvsmCsv->otLongIdx);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pIvsmCsv->pGenericCsv,
            IVSM_OT_CLIP_ID_COL_NAME, &pIvsmCsv->otClipIdx);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pIvsmCsv->pGenericCsv,
            IVSM_PHONE_COL_NAME, &pIvsmCsv->phoneIdx);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pIvsmCsv->pGenericCsv,
            IVSM_TUNE_COL_NAME, &pIvsmCsv->tuneIdx);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    return SXM_E_OK;
}

/***************************************************************************//**
 *
 * The function reads a CSV text column value by column index.
 *
 * \param[in] pIvsmCsv pointer to IvsmCsvParser structure
 * \param[in] idx column index
 * \param[in] mandatory flag indicating if empty column value is allowed or not
 * \param[out] pDstBuf destination buffer pointer
 * \param[in] dstBufSize destination buffer size
 *
 * \retval SXM_E_OK    Success
 * \retval SXM_E_FAULT NULL parameter
 * \retval SXM_E_INVAL Invalid parameter
 * \retval SXM_E_NOENT If column is empty and mandatory parameter is TRUE
 *
 ******************************************************************************/
static SXMResultCode readTextField(IvsmCsvParser *pIvsmCsv,
                                   uint idx,
                                   BOOL mandatory,
                                   char *pDstBuf,
                                   uint dstBufSize)
{
    SXMResultCode rc =
        (SXMResultCode)sxm_csv_get_str_val(pIvsmCsv->pGenericCsv,
                                           idx, pDstBuf, dstBufSize);
    if (SXM_E_OK != rc)
    {
        if ((FALSE == mandatory) &&
            ((SXM_E_NOENT == rc) || (SXM_E_UNSUPPORTED == rc)))
        {
            pDstBuf[0] = '\0';
            rc = SXM_E_OK;
        }
        else
        {
            ERROR_PKT_EXT("SXM-1338548",
                "Failed to read text (recipe %u, line %u, column %u) (%s)",
                pIvsmCsv->recipeId, sxm_csv_current_line(pIvsmCsv->pGenericCsv),
                idx, sxm_sdk_format_result(rc));
        }
    }

    return rc;
}

/***************************************************************************//**
 *
 * The function reads a CSV integer column value by column index.
 * If the column is empty, pRet is filled with defaultValue.
 *
 * \param[in] pIvsmCsv pointer to IvsmCsvParser structure
 * \param[in] columnIdx column index
 * \param[in] defaultValue default value which is used if column is empty
 * \param[out] pRet pointer to an integer which is filled in by the call
 *
 * \retval SXM_E_OK    Success
 * \retval SXM_E_FAULT NULL parameter
 * \retval SXM_E_INVAL Invalid parameter
 *
 ******************************************************************************/
static SXMResultCode readOptionalIntField(IvsmCsvParser *pIvsmCsv,
                                          uint columnIdx,
                                          int defaultValue,
                                          int *pRet)
{
    SXMResultCode rc =
        (SXMResultCode)sxm_csv_get_int_val(pIvsmCsv->pGenericCsv, columnIdx, pRet);

    if (SXM_E_OK != rc)
    {
        if ((SXM_E_NOENT == rc) || (SXM_E_UNSUPPORTED == rc))
        {
            *pRet = defaultValue;
            rc = SXM_E_OK;
        }
        else
        {
            ERROR_PKT_EXT("SXM-1338548",
                "Failed to read integer (recipe %u, line %u, column %u)",
                pIvsmCsv->recipeId, sxm_csv_current_line(pIvsmCsv->pGenericCsv), columnIdx);
        }
    }

    return rc;
}

/***************************************************************************//**
 *
 * The function read SEQ column value.
 *
 * \param[in] pIvsmCsv pointer to IvsmCsvParser structure
 * \param[out] pRow pointer to IvsmRecipeRow structure
 *
 * \retval SXM_E_OK      Success
 * \retval SXM_E_INVAL   Invalid parameter
 * \retval SXM_E_CORRUPT Sequence Number is not sequential
 *
 ******************************************************************************/
static SXMResultCode readSeq(IvsmCsvParser *pIvsmCsv, IvsmRecipeRow *pRow)
{
    int intVal;
    SXMResultCode rc =
        (SXMResultCode)sxm_csv_get_int_val(pIvsmCsv->pGenericCsv,
                                           pIvsmCsv->seqIdx, &intVal);
    if (SXM_E_OK != rc)
    {
        ERROR_PKT_EXT("SXM-1338549",
                  "Failed to read SEQ"
                  " (recipe %u, line %u, column %u)",
                  pIvsmCsv->recipeId,
                  sxm_csv_current_line(pIvsmCsv->pGenericCsv),
                  pIvsmCsv->seqIdx);
        return rc;
    }

    if ((intVal < 0) || (intVal > IVSM_MSG_SEQ_VAL_MAX))
    {
        ERROR_PKT_EXT("SXM-1338549",
            "Invalid SEQ value: %d"
            " (recipe %u, line %u, column %u)",
            intVal, pIvsmCsv->recipeId,
            sxm_csv_current_line(pIvsmCsv->pGenericCsv),
            pIvsmCsv->seqIdx);
        return SXM_E_CORRUPT;
    }

    pRow->seqNum = (ushort)intVal;

    /* Verify sequence number
       Sequence number must be the same as the previous row
       or one more than the previous row. */
    if ((pRow->seqNum != pIvsmCsv->lastSeqNum) &&
        (pRow->seqNum != (pIvsmCsv->lastSeqNum + 1)))
    {
        ERROR_PKT_EXT("SXM-1338549",
            "SEQ is not sequential: %u -> %u"
            " (recipe %u, line %u, column %u)",
            pIvsmCsv->lastSeqNum, pRow->seqNum, pIvsmCsv->recipeId,
            sxm_csv_current_line(pIvsmCsv->pGenericCsv), pIvsmCsv->seqIdx);
        return SXM_E_CORRUPT;
    }

    pIvsmCsv->lastSeqNum = pRow->seqNum;

    return SXM_E_OK;
}

/***************************************************************************//**
 *
 * The function reads FLAGS column value.
 *
 * \param[in] pIvsmCsv pointer to IvsmCsvParser structure
 * \param[out] pRow pointer to IvsmRecipeRow structure
 *
 * \retval SXM_E_OK    Success
 * \retval SXM_E_INVAL Invalid parameter
 *
 ******************************************************************************/
static SXMResultCode readFlags(IvsmCsvParser *pIvsmCsv, IvsmRecipeRow *pRow)
{
    char readVal;
    SXMResultCode rc=
        (SXMResultCode)sxm_csv_get_char_val(pIvsmCsv->pGenericCsv,
                                            pIvsmCsv->flagsIdx, &readVal);
    if ((SXM_E_NOENT == rc) || (SXM_E_UNSUPPORTED == rc))
    {
        pRow->flag = SXM_IVSM_FLAG_UNDEFINED;
        return SXM_E_OK;
    }

    if (SXM_E_OK != rc)
    {
        ERROR_PKT_EXT("SXM-1338550",
                  "Failed to read FLAGS"
                  " (recipe %u, line %u, column %u)",
                  pIvsmCsv->recipeId,
                  sxm_csv_current_line(pIvsmCsv->pGenericCsv),
                  pIvsmCsv->flagsIdx);
        return rc;
    }

    switch (readVal)
    {
        case IVSM_FLAGS_VAL_FTA_CAMPAIGN:
        {
            pRow->flag = SXM_IVSM_FLAG_FTA;
        }
        break;

        case IVSM_FLAGS_VAL_TRIAL:
        {
            pRow->flag = SXM_IVSM_FLAG_TRIAL;
        }
        break;

        case IVSM_FLAGS_VAL_SELF_PAY:
        {
            pRow->flag = SXM_IVSM_FLAG_SELF_PAY;
        }
        break;

        case IVSM_FLAGS_VAL_SELF_PAY_ENGAGEMENT:
        {
            pRow->flag = SXM_IVSM_FLAG_SELF_PAY_ENGAGEMENT;
        }
        break;

        case IVSM_FLAGS_VAL_SUSPEND:
        {
            pRow->flag = SXM_IVSM_FLAG_SUSPEND;
        }
        break;

        case IVSM_FLAGS_VAL_NON_PAY:
        {
            pRow->flag = SXM_IVSM_FLAG_NON_PAY;
        }
        break;

        default:
        {
            WARN_PKT_EXT("SXM-1338550",
                     "Unsupported FLAGS: '%c' "
                     "(recipe %u, line %u, column %u)",
                     readVal, pIvsmCsv->recipeId,
                     sxm_csv_current_line(pIvsmCsv->pGenericCsv),
                     pIvsmCsv->flagsIdx);

            pRow->flag = SXM_IVSM_FLAG_UNSUPPORTED;
        }
        break;
    };

    return rc;
}

/***************************************************************************//**
 *
 * The function reads FVAL column value.
 *
 * \note IMPORTANT NOTE: pRow->flag (FLAGS column) MUST be read before!
 *
 * \param[in] pIvsmCsv pointer to IvsmCsvParser structure.
 * \param[in,out] pRow pointer to IvsmRecipeRow structure.
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_INVAL Invalid parameter
 * \retval SXM_E_CORRUPT Inappropriate FVAL coulumn value
 *
 ******************************************************************************/
static SXMResultCode readFlagVal(IvsmCsvParser *pIvsmCsv, IvsmRecipeRow *pRow)
{
    char readVal;
    SXMResultCode rc =
        (SXMResultCode)sxm_csv_get_char_val(pIvsmCsv->pGenericCsv,
                                            pIvsmCsv->fvalIdx, &readVal);

    if (SXM_IVSM_FLAG_UNDEFINED == pRow->flag)
    {
        if ((SXM_E_NOENT == rc) || (SXM_E_UNSUPPORTED == rc))
        {
            return SXM_E_OK;
        }

        if (SXM_E_OK == rc)
        {
            ERROR_PKT_EXT("SXM-1338551",
                "FVAL is not empty for undefined FLAGS"
                " (recipe %u, line %u, column %u)",
                pIvsmCsv->recipeId,
                sxm_csv_current_line(pIvsmCsv->pGenericCsv),
                pIvsmCsv->fvalIdx);

            return SXM_E_CORRUPT;
        }
    }

    if (SXM_E_OK != rc)
    {
        ERROR_PKT_EXT("SXM-1338551",
            "Failed to read FVAL"
            " (recipe %u, line %u, column %u)",
            pIvsmCsv->recipeId,
            sxm_csv_current_line(pIvsmCsv->pGenericCsv),
            pIvsmCsv->fvalIdx);

        return rc;
    }

    switch (readVal)
    {
        case IVSM_FVAL_VAL_TRUE:
        {
            pRow->flagVal = TRUE;
        }
        break;

        case IVSM_FVAL_VAL_FALSE:
        {
            pRow->flagVal = FALSE;
        }
        break;

        default:
        {
            ERROR_PKT_EXT("SXM-1338551",
                "Invalid FVAL: '%c'"
                " (recipe %u, line %u, column %u)",
                readVal, pIvsmCsv->recipeId,
                sxm_csv_current_line(pIvsmCsv->pGenericCsv),
                pIvsmCsv->fvalIdx);

            rc = SXM_E_CORRUPT;
        }
        break;
    };

    return rc;
}

/***************************************************************************//**
 *
 * The function reads STYPE column value.
 *
 * \param[in] pIvsmCsv pointer to IvsmCsvParser structure
 * \param[out] pRow pointer to IvsmRecipeRow structure
 *
 * \retval SXM_E_OK      Success
 * \retval SXM_E_INVAL   Invalid parameter
 * \retval SXM_E_CORRUPT Inappropriate STYPE column value
 *
 ******************************************************************************/
static SXMResultCode readSubsType(IvsmCsvParser *pIvsmCsv, IvsmRecipeRow *pRow)
{
    char readVal;
    SXMResultCode rc =
        (SXMResultCode)sxm_csv_get_char_val(pIvsmCsv->pGenericCsv,
                                            pIvsmCsv->stypeIdx, &readVal);
    if (SXM_E_OK != rc)
    {
        ERROR_PKT_EXT("SXM-1338552",
            "Failed to read STYPE"
            " (recipe %u, line %u, column %u)",
            pIvsmCsv->recipeId,
            sxm_csv_current_line(pIvsmCsv->pGenericCsv),
            pIvsmCsv->stypeIdx);

        return rc;
    }

    switch (readVal)
    {
        case IVSM_STYPE_VAL_AUDIO:
        {
            pRow->subsType = SXM_IVSM_SUBS_TYPE_AUDIO;
        }
        break;

        case IVSM_STYPE_VAL_DATA:
        {
            pRow->subsType = SXM_IVSM_SUBS_TYPE_DATA;
        }
        break;

        default:
        {
            ERROR_PKT_EXT("SXM-1338552",
                "Invalid STYPE: '%c'"
                " (recipe %u, line %u, column %u)",
                readVal, pIvsmCsv->recipeId,
                sxm_csv_current_line(pIvsmCsv->pGenericCsv),
                pIvsmCsv->stypeIdx);

            rc = SXM_E_CORRUPT;
        }
        break;
    };

    return rc;
}

/***************************************************************************//**
 *
 * The function reads TGIR column value.
 *
 * \param[in] pIvsmCsv pointer to IvsmCsvParser structure.
 * \param[out] pRow pointer to IvsmRecipeRow structure.
 *
 * \retval SXM_E_OK    Success
 * \retval SXM_E_INVAL Invalid parameter
 *
 ******************************************************************************/
static SXMResultCode readTrigger(IvsmCsvParser *pIvsmCsv, IvsmRecipeRow *pRow)
{
    SXMResultCode rc =
        (SXMResultCode)sxm_csv_get_char_val(pIvsmCsv->pGenericCsv,
                                            pIvsmCsv->trigIdx, &pRow->trigger);
    if (SXM_E_OK != rc)
    {
        ERROR_PKT_EXT("SXM-1338553",
                      "Failed to read TRIG"
                      " (recipe %u, line %u, column %u)",
                      pIvsmCsv->recipeId,
                      sxm_csv_current_line(pIvsmCsv->pGenericCsv),
                      pIvsmCsv->trigIdx);

        return rc;
    }

    switch (pRow->trigger)
    {
        case IVSM_TRIG_VAL_AT:
        {
            if (IVSM_RECIPE_TYPE_FTA == pIvsmCsv->recipeType)
            {
                ERROR_PKT_EXT("SXM-1338553",
                              "AT trigger found in FTA recipe"
                              " (recipe %u, line %u, column %u)",
                              pIvsmCsv->recipeId,
                              sxm_csv_current_line(pIvsmCsv->pGenericCsv),
                              pIvsmCsv->trigIdx);
                rc = SXM_E_CORRUPT;
            }
            else if (IVSM_TRIG_VAL_ON == pIvsmCsv->detectedTrigger)
            {
                ERROR_PKT_EXT("SXM-1338553",
                              "Both AT and ON triggers found in a single recipe"
                              " (recipe %u, line %u, column %u)",
                              pIvsmCsv->recipeId,
                              sxm_csv_current_line(pIvsmCsv->pGenericCsv),
                              pIvsmCsv->trigIdx);
                rc = SXM_E_CORRUPT;
            }
            else
            {
                pIvsmCsv->detectedTrigger = IVSM_TRIG_VAL_AT;
            }
        }
        break;

        case IVSM_TRIG_VAL_ON:
        {
            if (IVSM_TRIG_VAL_AT == pIvsmCsv->detectedTrigger)
            {
                ERROR_PKT_EXT("SXM-1338553",
                              "Both ON and AT triggers found in a single recipe"
                              " (recipe %u, line %u, column %u)",
                              pIvsmCsv->recipeId,
                              sxm_csv_current_line(pIvsmCsv->pGenericCsv),
                              pIvsmCsv->trigIdx);
                rc = SXM_E_CORRUPT;
            }
            else
            {
                pIvsmCsv->detectedTrigger = IVSM_TRIG_VAL_ON;
            }
        }
        break;

        case IVSM_TRIG_VAL_DO:
        /* Supported value is read.
           Nothing to check. */
        break;

        default:
        {
            WARN_PKT_EXT("SXM-1338553",
                         "Unsupported TRIG: '%c' "
                         "(recipe %u, line %u, column %u)",
                         pRow->trigger, pIvsmCsv->recipeId,
                         sxm_csv_current_line(pIvsmCsv->pGenericCsv),
                         pIvsmCsv->trigIdx);

            pRow->trigger = IVSM_TRIG_VAL_UNSUPPORTED;
        }
        break;
    };

    return rc;
}

/***************************************************************************//**
 *
 * The function reads a column containing data offset (START or END column)
 * and calculates resulting epoch values based on baseEpoch parameter.
 *
 * \param[in] pIvsmCsv, pointer to IvsmCsvParser structure.
 * \param[in] columnIdx column index
 * \param[in] maxVal offset range (+-maxVal inclusively)
 * \param[in] baseEpoch base epoch value
 * \param[out] pRet pointer to unsigned short which is filled in by the call
 *
 * \retval SXM_E_OK      Success
 * \retval SXM_E_INVAL   Invalid parameter
 * \retval SXM_E_NOENT   Column is empty
 * \retval SXM_E_CORRUPT Read date offset is out of range
 *
 ******************************************************************************/
static SXMResultCode readDate(IvsmCsvParser *pIvsmCsv,
                              uint columnIdx,
                              short minVal,
                              short maxVal,
                              ushort baseEpoch,
                              ushort *pRet)
{
    int dateOffset;
    SXMResultCode rc =
        (SXMResultCode)sxm_csv_get_int_val(pIvsmCsv->pGenericCsv,
                                           columnIdx, &dateOffset);
    if (SXM_E_OK == rc)
    {
        if ((dateOffset > maxVal) || (dateOffset < minVal))
        {
            ERROR_PKT_EXT("SXM-1338554",
                      "Date offset (%d) is out of range (%d ... %d)"
                      " (recipe %u, line %u, column %u)",
                      dateOffset, minVal, maxVal, pIvsmCsv->recipeId,
                      sxm_csv_current_line(pIvsmCsv->pGenericCsv),
                      columnIdx);

            rc = SXM_E_CORRUPT;
        }
        else
        {
            *pRet = (ushort)(baseEpoch + dateOffset);
        }
    }
    else
    {
        ERROR_PKT_EXT("SXM-1338554",
            "Failed to read date offset"
            " (recipe %u, line %u, column %u)",
            pIvsmCsv->recipeId,
            sxm_csv_current_line(pIvsmCsv->pGenericCsv),
            columnIdx);
    }

    return rc;
}

/***************************************************************************//**
 *
 * The function returns reference date depending on subsType parameter.
 *
 * \param[in] subsType subscription type
 *
 * \return Reference Date epoch value
 *
 ******************************************************************************/
static ushort getRefDate(SXMIVSMSubsType subsType)
{
    if (SXM_IVSM_SUBS_TYPE_AUDIO == subsType)
    {
        return service->pCycleData->uIndex.index[0].assignment.audioRefDate;
    }
    else if (SXM_IVSM_SUBS_TYPE_DATA == subsType)
    {
        return service->pCycleData->uIndex.index[0].assignment.dataRefDate;
    }

    return 0;
}

/***************************************************************************//**
 *
 * The function reads START and END columns for 'AT' and 'ON' triggers
 * and calculates start date and end date based on STYPE column value.
 *
 * \note IMPORTANT NOTE: pRow->subsType (STYPE column)
 *       and pRow->trigger (TRIG column) MUST be read before!
 *
 * \param[in] pIvsmCsv pointer to IvsmCsvParser structure
 * \param[in,out] pRow pointer to IvsmRecipeRow structure
 * \param[in,out] pLastSavedEpoch pointer to the last read event's epoch
 *
 * \retval SXM_E_OK      Success
 * \retval SXM_E_INVAL   Invalid parameter
 * \retval SXM_E_NOENT   Column is empty
 * \retval SXM_E_CORRUPT Read date offset is out of range
 *
 ******************************************************************************/
static SXMResultCode readDates(IvsmCsvParser *pIvsmCsv,
                               IvsmRecipeRow *pRow,
                               ushort *pLastReadEpoch)
{
    SXMResultCode rc = SXM_E_OK;

    switch (pRow->trigger)
    {
        case IVSM_TRIG_VAL_AT:
        {
            ushort refDate = getRefDate(pRow->subsType);
            if (0 == refDate)
            {
                ERROR_PKT_EXT("SXM-1338554",
                    "Reference Date is not specified"
                    " for subsType = %d", pRow->subsType);
                rc = SXM_E_INVAL;
                break;
            }

            /* Read start date and save it as Epoch */
            rc = readDate(pIvsmCsv,
                          pIvsmCsv->startIdx,
                          -IVSM_REF_DATE_OFFSET_MAX,
                          IVSM_REF_DATE_OFFSET_MAX,
                          refDate,
                          &pRow->startDate);
            if (SXM_E_OK != rc)
            {
                ERROR_PKT_EXT("SXM-1338554",
                    "START decoding failed"
                    " (recipe %u, line %u, column %u)",
                    pIvsmCsv->recipeId,
                    sxm_csv_current_line(pIvsmCsv->pGenericCsv),
                    pIvsmCsv->startIdx);
                break;
            }

            /* Read end date and save it as Epoch */
            rc = readDate(pIvsmCsv,
                          pIvsmCsv->endIdx,
                          -IVSM_REF_DATE_OFFSET_MAX,
                          IVSM_REF_DATE_OFFSET_MAX,
                          refDate,
                          &pRow->endDate);
            if (SXM_E_OK != rc)
            {
                ERROR_PKT_EXT("SXM-1338555",
                    "END decoding failed"
                    " (recipe %u, line %u, column %u)",
                    pIvsmCsv->recipeId,
                    sxm_csv_current_line(pIvsmCsv->pGenericCsv),
                    pIvsmCsv->endIdx);
                break;
            }

            *pLastReadEpoch = pRow->startDate;
        }
        break;

        case IVSM_TRIG_VAL_ON:
        {
            /* Read start date and save it as Epoch */
            rc = readDate(pIvsmCsv,
                          pIvsmCsv->startIdx, 0,
                          IVSM_BASE_EPOCH_OFFSET_MAX,
                          IVSM_BASE_EPOCH,
                          &pRow->startDate);
            if (SXM_E_OK != rc)
            {
                ERROR_PKT_EXT("SXM-1338554",
                    "START decoding failed"
                    " (recipe %u, line %u, column %u)",
                    pIvsmCsv->recipeId,
                    sxm_csv_current_line(pIvsmCsv->pGenericCsv),
                    pIvsmCsv->startIdx);
                break;
            }

            /* Read end date and save it as Epoch */
            rc = readDate(pIvsmCsv,
                          pIvsmCsv->endIdx, 0,
                          IVSM_BASE_EPOCH_OFFSET_MAX,
                          IVSM_BASE_EPOCH,
                          &pRow->endDate);
            if (SXM_E_OK != rc)
            {
                ERROR_PKT_EXT("SXM-1338555",
                    "END decoding failed"
                    " (recipe %u, line %u, column %u)",
                    pIvsmCsv->recipeId,
                    sxm_csv_current_line(pIvsmCsv->pGenericCsv),
                    pIvsmCsv->endIdx);
                break;
            }

            *pLastReadEpoch = pRow->startDate;
        }
        break;

        default:
        {
            /* Dates are not required,
               but we have to save the date for proper Audio Clips handling. */
            pRow->startDate = pRow->endDate = *pLastReadEpoch;
        }
        break;
    };

    if (pRow->startDate > pRow->endDate)
    {
        ERROR_PKT_EXT("SXM-1441487",
                  "START (%u) > END (%u) (recipe %u, line %u, columns %u, %u)",
                  pRow->startDate, pRow->endDate, pIvsmCsv->recipeId,
                  sxm_csv_current_line(pIvsmCsv->pGenericCsv),
                  pIvsmCsv->startIdx, pIvsmCsv->endIdx);
    }

    return rc;
}

/***************************************************************************//**
 *
 * The function reads EVENT column value.
 *
 * \note IMPORTANT NOTE: pRow->seqNum (SEQ column) MUST be read before!
 *
 * \param[in] pIvsmCsv pointer to IvsmCsvParser structure
 * \param[in,out] pRow pointer to IvsmRecipeRow structure
 *
 * \retval SXM_E_OK    Success
 * \retval SXM_E_NOENT Column is empty
 * \retval SXM_E_INVAL Invalid parameter
 *
 ******************************************************************************/
static SXMResultCode readMsgEvent(IvsmCsvParser *pIvsmCsv, IvsmRecipeRow *pRow)
{
    SXMResultCode rc =
        (SXMResultCode)sxm_csv_get_char_val(pIvsmCsv->pGenericCsv,
                                            pIvsmCsv->eventIdx,
                                            &pRow->msgEvent);
    if (SXM_E_OK != rc)
    {
        ERROR_PKT_EXT("SXM-1338556",
            "Failed to read EVENT"
            " (recipe %u, line %u, column %u)",
            pIvsmCsv->recipeId,
            sxm_csv_current_line(pIvsmCsv->pGenericCsv),
            pIvsmCsv->eventIdx);

        return rc;
    }

    switch (pRow->msgEvent)
    {
        case IVSM_EVENT_VAL_GRAB:
        {
            /* Event is appropriate for Main recipe only */
            if (IVSM_RECIPE_TYPE_MAIN != pIvsmCsv->recipeType)
            {
                ERROR_PKT_EXT("SXM-1338556",
                    "EVENT '%c' is inappropriate for %s recipe", pRow->msgEvent,
                    IVSM_RECIPE_TYPE_MAIN == pIvsmCsv->recipeType ? "MAIN" : "FTA");
                rc = SXM_E_CORRUPT;
            }
        }
        break;

        case IVSM_EVENT_VAL_PLAY:
        /* Fall through */
        case IVSM_EVENT_VAL_SWITCH:
        /* Valid value is read.
           Nothing to check. */
        break;

        case IVSM_EVENT_VAL_NULL:
        {
            if (SXM_IVSM_FLAG_UNDEFINED == pRow->flag)
            {
                ERROR_PKT_EXT("SXM-1338556",
                    "NULL event without FLAGS specified"
                    " (recipe %u, line %u, column %u)",
                    pIvsmCsv->recipeId,
                    sxm_csv_current_line(pIvsmCsv->pGenericCsv),
                    pIvsmCsv->eventIdx);

                rc = SXM_E_CORRUPT;
            }
        }
        break;

        default:
        {
            WARN_PKT_EXT("SXM-1338556",
                     "Unsupported EVENT: '%c' "
                     "(recipe %u, line %u, column %u)",
                     pRow->msgEvent, pIvsmCsv->recipeId,
                     sxm_csv_current_line(pIvsmCsv->pGenericCsv),
                     pIvsmCsv->eventIdx);

            pRow->msgEvent = IVSM_EVENT_VAL_UNSUPPORTED;
        }
        break;
    };

    return rc;
}

/***************************************************************************//**
 *
 * The function reads EVENT_ARG column value.
 *
 * \note IMPORTANT NOTE: pRow->msgEvent (EVENT column) MUST be read before!
 *
 * \param[in] pIvsmCsv pointer to IvsmCsvParser structure.
 * \param[in,out] pRow pointer to IvsmRecipeRow structure.
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_FAULT NULL parameter
 * \retval SXM_E_INVAL Invalid parameter
 *
 ******************************************************************************/
static SXMResultCode readEventArg(IvsmCsvParser *pIvsmCsv, IvsmRecipeRow *pRow)
{
    SXMResultCode rc = SXM_E_OK;

    switch (pRow->msgEvent)
    {
        case IVSM_EVENT_VAL_SWITCH:
        {
            /* EVENT_ARG must contain RECIPE_ID */
            rc = (SXMResultCode)sxm_csv_get_int_val(pIvsmCsv->pGenericCsv,
                                                    pIvsmCsv->eventArgIdx,
                                                    &pRow->eventArg);
            if (SXM_E_OK == rc)
            {
                if ((pRow->eventArg < 0) || (pRow->eventArg > IVSM_RECIPE_ID_MAX))
                {
                    ERROR_PKT_EXT("SXM-1338557",
                        "Invalid EVENT_ARG (%d) for SWITCH event"
                        " (recipe %u, line %u, column %u)",
                        pRow->eventArg,
                        pIvsmCsv->recipeId,
                        sxm_csv_current_line(pIvsmCsv->pGenericCsv),
                        pIvsmCsv->eventArgIdx);

                    rc = SXM_E_CORRUPT;
                }
            }
            else
            {
                ERROR_PKT_EXT("SXM-1338557",
                    "Failed to read EVENT_ARG for SWITCH event"
                    " (recipe %u, line %u, column %u) (%s)",
                    pIvsmCsv->recipeId,
                    sxm_csv_current_line(pIvsmCsv->pGenericCsv),
                    pIvsmCsv->eventArgIdx,
                    sxm_sdk_format_result(rc));
            }
        }
        break;

        default:
        /* Ignored event argument */
        break;
    };

    return rc;
}

/***************************************************************************//**
 *
 * The function reads MTYPE column value.
 *
 * \note IMPORTANT NOTE: pRow->msgEvent (EVENT column) MUST be read before!
 *
 * \param[in] pIvsmCsv pointer to IvsmCsvParser structure
 * \param[in,out] pRow pointer to IvsmRecipeRow structure
 *
 * \retval SXM_E_OK      Success
 * \retval SXM_E_INVAL   Invalid parameter
 * \retval SXM_E_CORRUPT Inappropriate MTYPE column value
 *
 ******************************************************************************/
static SXMResultCode readMtype(IvsmCsvParser *pIvsmCsv, IvsmRecipeRow *pRow)
{
    char readVal;
    SXMResultCode rc =
        (SXMResultCode)sxm_csv_get_char_val(pIvsmCsv->pGenericCsv,
                                            pIvsmCsv->mtypeIdx, &readVal);

    if ((SXM_E_NOENT == rc) || (SXM_E_UNSUPPORTED == rc))
    {
        pRow->mType = SXM_IVSM_MTYPE_UNDEFINED;
        return SXM_E_OK;
    }

    if (SXM_E_OK != rc)
    {
        ERROR_PKT_EXT("SXM-1338558",
            "Failed to read MTYPE"
            " (recipe %u, line %u, column %u)",
            pIvsmCsv->recipeId,
            sxm_csv_current_line(pIvsmCsv->pGenericCsv),
            pIvsmCsv->mtypeIdx);

        return rc;
    }

    if (IVSM_EVENT_VAL_PLAY != pRow->msgEvent)
    {
        ERROR_PKT_EXT("SXM-1338558",
            "MTYPE must be empty for event '%c'"
            " (recipe %u, line %u, column %u)",
            pRow->msgEvent, pIvsmCsv->recipeId,
            sxm_csv_current_line(pIvsmCsv->pGenericCsv),
            pIvsmCsv->mtypeIdx);

        return SXM_E_CORRUPT;
    }

    switch (readVal)
    {
        case IVSM_MTYPE_VAL_TRIAL_WELCOME:
        {
            pRow->mType = SXM_IVSM_MTYPE_TRIAL_WELCOME;
        }
        break;

        case IVSM_MTYPE_VAL_END_OF_TRIAL:
        {
            pRow->mType = SXM_IVSM_MTYPE_END_OF_TRIAL;
        }
        break;

        case IVSM_MTYPE_VAL_WINBACK_GAWB:
        {
            pRow->mType = SXM_IVSM_MTYPE_WINBACK_GAWB;
        }
        break;

        case IVSM_MTYPE_VAL_FTA:
        {
            pRow->mType = SXM_IVSM_MTYPE_FTA;
        }
        break;

        case IVSM_MTYPE_VAL_SELF_ACTIVATE_TRIAL:
        {
            pRow->mType = SXM_IVSM_MTYPE_SELF_ACTIVATE_TRIAL;
        }
        break;

        case IVSM_MTYPE_VAL_SELF_PAY_ONBOARDING:
        {
            pRow->mType = SXM_IVSM_MTYPE_SELF_PAY_ONBOARDING;
        }
        break;

        case IVSM_MTYPE_VAL_SELF_PAY_ENGAGEMENT:
        {
            pRow->mType = SXM_IVSM_MTYPE_SELF_PAY_ENGAGEMENT;
        }
        break;

        case IVSM_MTYPE_VAL_SELF_PAY_NON_PAY:
        {
            pRow->mType = SXM_IVSM_MTYPE_SELF_PAY_NON_PAY;
        }
        break;

        case IVSM_MTYPE_VAL_SPECIAL_OFFER:
        {
            pRow->mType = SXM_IVSM_MTYPE_SPECIAL_OFFER;
        }
        break;

        case IVSM_MTYPE_VAL_SELF_PAY:
        {
            pRow->mType = SXM_IVSM_MTYPE_SELF_PAY;
        }
        break;

        default:
        {
            WARN_PKT_EXT("SXM-1338558",
                     "Unsupported MTYPE: %c "
                     "(recipe %u, line %u, column %u)",
                     readVal, pIvsmCsv->recipeId,
                     sxm_csv_current_line(pIvsmCsv->pGenericCsv),
                     pIvsmCsv->mtypeIdx);

            pRow->mType = SXM_IVSM_MTYPE_UNSUPPORTED;
        }
        break;
    };

    return rc;
}

/***************************************************************************//**
 *
 * The function reads MSG_ID column value.
 *
 * \note IMPORTANT NOTE: pRow->msgEvent (EVENT column) MUST be read before!
 *
 * \param[in] pIvsmCsv pointer to IvsmCsvParser structure
 * \param[in,out] pRow pointer to IvsmRecipeRow structure
 *
 * \retval SXM_E_OK      Success
 * \retval SXM_E_INVAL   Invalid parameter
 * \retval SXM_E_CORRUPT Inappropriate MSG_ID column value
 *
 ******************************************************************************/
static SXMResultCode readMsgId(IvsmCsvParser *pIvsmCsv, IvsmRecipeRow *pRow)
{
    int readVal = 0;
    SXMResultCode rc =
        (SXMResultCode)sxm_csv_get_int_val(pIvsmCsv->pGenericCsv,
                                           pIvsmCsv->msgidIdx, &readVal);

    if ((SXM_E_NOENT == rc) || (SXM_E_UNSUPPORTED == rc))
    {
        if (IVSM_EVENT_VAL_PLAY != pRow->msgEvent)
        {
            pRow->msgId = 0;
            return SXM_E_OK;
        }
        else
        {
            ERROR_PKT_EXT("SXM-1338559",
                "Empty MSG_ID for PLAY event"
                " (recipe %u, line %u, column %u)",
                pIvsmCsv->recipeId,
                sxm_csv_current_line(pIvsmCsv->pGenericCsv),
                pIvsmCsv->msgidIdx);
            return SXM_E_CORRUPT;
        }
    }

    if (SXM_E_OK != rc)
    {
        ERROR_PKT_EXT("SXM-1338559",
            "Failed to read MSG_ID"
            " (recipe %u, line %u, column %u)",
            pIvsmCsv->recipeId,
            sxm_csv_current_line(pIvsmCsv->pGenericCsv),
            pIvsmCsv->msgidIdx);
        return rc;
    }

    if (IVSM_EVENT_VAL_PLAY != pRow->msgEvent)
    {
        ERROR_PKT_EXT("SXM-1338559",
                  "MSG_ID (%d) is not empty for EVENT '%c'"
                  " (recipe %u, line %u, column %u)",
                  readVal, pRow->msgEvent, pIvsmCsv->recipeId,
                  sxm_csv_current_line(pIvsmCsv->pGenericCsv),
                  pIvsmCsv->msgidIdx);
        return SXM_E_CORRUPT;
    }

    if ((readVal < 0) || (readVal >IVSM_MSG_ID_MAX))
    {
        ERROR_PKT_EXT("SXM-1338559",
            "Invalid MSG_ID: %d"
            " (recipe %u, line %u, column %u)",
            readVal, pIvsmCsv->recipeId,
            sxm_csv_current_line(pIvsmCsv->pGenericCsv),
            pIvsmCsv->msgidIdx);
        return SXM_E_CORRUPT;
    }

    pRow->msgId = (ushort)readVal;
    return SXM_E_OK;
}

/***************************************************************************//**
 *
 * The function reads clip id (SN_CLIP or OT_CLIP column).
 * If column is empty, default logo id is returned.
 *
 * \param[in] pIvsmCsv pointer to IvsmCsvParser structure.
 * \param[in] columnIdx column index
 * \param[out] pClipId pointer to unsigned short which is filled in by the call
 *
 * \retval SXM_E_OK    Success
 * \retval SXM_E_FAULT NULL parameter
 * \retval SXM_E_INVAL Invalid parameter
 *
 ******************************************************************************/
static SXMResultCode readClipId(IvsmCsvParser *pIvsmCsv,
                                byte columnIdx,
                                ushort *pClipId)
{
    int readVal;
    SXMResultCode rc = readOptionalIntField(pIvsmCsv,
                                            columnIdx,
                                            IVSM_AUDIO_LOGO_DEFAULT_ID,
                                            &readVal);
    if (SXM_E_OK == rc)
    {
        if ((readVal < 0) || (readVal > IVSM_CLIP_ID_MAX))
        {
            ERROR_PKT_EXT("SXM-1338548",
                "Invalid Clip ID: %d"
                " (recipe %u, line %u, column %u)",
                readVal, pIvsmCsv->recipeId,
                sxm_csv_current_line(pIvsmCsv->pGenericCsv),
                columnIdx);

            rc = SXM_E_CORRUPT;
        }
        else
        {
            *pClipId = (ushort)readVal;
        }
    }

    return rc;
}

/***************************************************************************//**
 *
 * The function reads TUNE column value.
 *
 * \param[in] pIvsmCsv pointer to IvsmCsvParser structure
 * \param[out] pRow pointer to IvsmRecipeRow structure
 *
 * \retval SXM_E_OK      Success
 * \retval SXM_E_INVAL   Invalid parameter
 * \retval SXM_E_CORRUPT Invalid TUNE column value
 *
 ******************************************************************************/
static SXMResultCode readTune(IvsmCsvParser *pIvsmCsv, IvsmRecipeRow *pRow)
{
    int readVal;
    SXMResultCode rc =
        (SXMResultCode)sxm_csv_get_int_val(pIvsmCsv->pGenericCsv,
                                           pIvsmCsv->tuneIdx, &readVal);
    if ((SXM_E_NOENT == rc) || (SXM_E_UNSUPPORTED == rc))
    {
        DEBUG_PKT("TUNE is not specified");
        pRow->tuneSid = 0;
        return SXM_E_OK;
    }

    if (SXM_E_OK != rc)
    {
       ERROR_PKT_EXT("SXM-1338568",
                 "Failed to read TUNE "
                 "(recipe %u, line %u, column %u)",
                 pIvsmCsv->recipeId,
                 sxm_csv_current_line(pIvsmCsv->pGenericCsv),
                 pIvsmCsv->tuneIdx);

        return rc;
    }

    if ((readVal < IVSM_TUNE_SID_MIN) ||
        (readVal > IVSM_TUNE_SID_MAX))
    {
        ERROR_PKT_EXT("SXM-1338568",
            "Invalid TUNE: %d"
            " (recipe %u, line %u, column %u)",
            readVal, pIvsmCsv->recipeId,
            sxm_csv_current_line(pIvsmCsv->pGenericCsv),
            pIvsmCsv->tuneIdx);

        return SXM_E_CORRUPT;
    }

    pRow->tuneSid = (ushort)readVal;

    return SXM_E_OK;
}

/***************************************************************************//**
 *
 * The function reads recipe row columns
 * and saves read values into IvsmRecipeRow structure.
 *
 * \param[in] pIvsmCsv pointer to IvsmCsvParser structure
 * \param[out] pRow pointer to IvsmRecipeRow structure
 * \param[in,out] pLastSavedEpoch pointer to the last read event's epoch
 *
 * \retval SXM_E_OK      Success
 * \retval SXM_E_INVAL   Invalid parameter
 * \retval SXM_E_CORRUPT Inappropriate column value discovered
 *
 ******************************************************************************/
static SXMResultCode saveRecipeRow(IvsmCsvParser *pIvsmCsv,
                                   IvsmRecipeRow *pRow,
                                   ushort *pLastReadEpoch)
{
    SXMResultCode rc;

    /* IMPORTANT NOTE: All fields MUST be read sequentially
       as initially implemented in this function because
       meaning of some fields depends on previously read fields values.
       Also see description of each particular function
       (refer to SX-9845-0376 - 6.3). */

    rc = readSeq(pIvsmCsv, pRow);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = readFlags(pIvsmCsv, pRow);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = readFlagVal(pIvsmCsv, pRow);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = readSubsType(pIvsmCsv, pRow);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = readTrigger(pIvsmCsv, pRow);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = readDates(pIvsmCsv, pRow, pLastReadEpoch);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = readMsgEvent(pIvsmCsv, pRow);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = readEventArg(pIvsmCsv, pRow);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = readMtype(pIvsmCsv, pRow);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = readMsgId(pIvsmCsv, pRow);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    /* Following columns are for PLAY event only */
    if (IVSM_EVENT_VAL_PLAY == pRow->msgEvent)
    {
        rc = readTextField(pIvsmCsv,
                           pIvsmCsv->snShortIdx,
                           TRUE,
                           pRow->snTextShort,
                           IVSM_SN_SHORT_TEXT_SIZE_MAX);
        if (SXM_E_OK != rc)
        {
            return rc;
        }

        rc = readTextField(pIvsmCsv,
                           pIvsmCsv->snLongIdx,
                           FALSE,
                           pRow->snTextLong,
                           IVSM_SN_LONG_TEXT_SIZE_MAX);
        if (SXM_E_OK != rc)
        {
            return rc;
        }

        rc = readClipId(pIvsmCsv,
                        pIvsmCsv->snClipIdx,
                        &pRow->snClipId);
        if (SXM_E_OK != rc)
        {
            return rc;
        }

        rc = readTextField(pIvsmCsv,
                           pIvsmCsv->phoneIdx,
                           FALSE,
                           pRow->phone,
                           SXM_IVSM_PHONE_SIZE_MAX);
        if (SXM_E_OK != rc)
        {
            return rc;
        }

        /* If phone is empty, no OT related info is required at all */
        if ('\0' != pRow->phone[0])
        {
            rc = readTextField(pIvsmCsv,
                               pIvsmCsv->otShortIdx,
                               TRUE,
                               pRow->otTextShort,
                               IVSM_OT_SHORT_TEXT_SIZE_MAX);
            if (SXM_E_OK != rc)
            {
                return rc;
            }

            rc = readTextField(pIvsmCsv,
                               pIvsmCsv->otLongIdx,
                               FALSE,
                               pRow->otTextLong,
                               IVSM_OT_LONG_TEXT_SIZE_MAX);
            if (SXM_E_OK != rc)
            {
                return rc;
            }

            rc = readClipId(pIvsmCsv,
                            pIvsmCsv->otClipIdx,
                            &pRow->otClipId);
            if (SXM_E_OK != rc)
            {
                return rc;
            }
        }
        else
        {
            pRow->otTextShort[0] = '\0';
            pRow->otTextLong[0] = '\0';
            pRow->otClipId = 0;
        }

        rc = readTune(pIvsmCsv, pRow);
        if (SXM_E_OK != rc)
        {
            return rc;
        }
    }

    /* For GRAB event read audio clips only */
    if (IVSM_EVENT_VAL_GRAB == pRow->msgEvent)
    {
        rc = readClipId(pIvsmCsv,
                        pIvsmCsv->snClipIdx,
                        &pRow->snClipId);
        if (SXM_E_OK != rc)
        {
            return rc;
        }

        rc = readClipId(pIvsmCsv,
                        pIvsmCsv->otClipIdx,
                        &pRow->otClipId);
        if (SXM_E_OK != rc)
        {
            return rc;
        }
    }

    return rc;
}

/***************************************************************************//**
 *
 * The function parses and saves the next row.
 *
 * \param[in] pIvsmCsv pointer to IvsmCsvParser structure
 * \param[out] pRecipe pointer to IvsmRecipe structure
 * \param[in,out] pLastSavedEpoch pointer to the last read event's epoch
 *
 * \retval SXM_E_OK      Success
 * \retval SXM_E_NOENT   No more rows to read
 * \retval SXM_E_INVAL   Invalid parameter
 * \retval SXM_E_CORRUPT Protocol violation discovered
 * \retval SXM_E_ERROR   There is a general error that occurred
 *
 ******************************************************************************/
static SXMResultCode saveNextRecipeRow(IvsmCsvParser *pIvsmCsv,
                                       IvsmRecipe *pRecipe,
                                       ushort *pLastReadEpoch)
{
    SXMResultCode rc;

    /* Read and parse next CSV line */
    rc = (SXMResultCode)sxm_csv_next_line(pIvsmCsv->pGenericCsv);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    if (pRecipe->numRows >= IVSM_RECIPE_NUM_ROWS_MAX)
    {
        ERROR_PKT_EXT("SXM-1338549",
                  "Number of rows (%u) exceeds maximum value (%u)",
                  pRecipe->numRows, IVSM_RECIPE_NUM_ROWS_MAX);
        return SXM_E_CORRUPT;
    }

    /* Save recipe row */
    DEBUG_PKT("Saving row[%u]", pRecipe->numRows);

    rc = saveRecipeRow(pIvsmCsv,
                       &pRecipe->rows[pRecipe->numRows],
                       pLastReadEpoch);
    if (SXM_E_OK == rc)
    {
        pRecipe->numRows++;
    }
    else
    {
        ERROR_PKT_EXT("SXM-1338548",
                  "Recipe %u row %u processing failed (%s)",
                  pRecipe->recipeId, pRecipe->numRows,
                  sxm_sdk_format_result(rc));
        rc = SXM_E_ERROR;
    }

    return rc;
}

/***************************************************************************//**
 *
 * The function parses and saves uncompressed recipe data.
 *
 * \param[in] pData input data buffer pointer
 * \param[in] dataSize input data size
 * \param[in] recipeType either IVSM_RECIPE_TYPE_FTA or IVSM_RECIPE_TYPE_MAIN
 * \param[out] pRecipe pointer to IvsmRecipe structure
 *
 * \retval SXM_E_OK      Success
 * \retval SXM_E_INVAL   Invalid parameter
 * \retval SXM_E_NOMEM   Out of memory
 * \retval SXM_E_CORRUPT Protocol violation discovered
 * \retval SXM_E_ERROR   There is a general error that occurred
 *
 ******************************************************************************/
static SXMResultCode saveRecipeData(char *pData,
                                    uint dataSize,
                                    byte recipeType,
                                    IvsmRecipe *pRecipe)
{
    ushort lastReadEventEpoch = 0;
    SXMResultCode rc = initIvsmCsvParser(pRecipe->recipeId,
                                         pData, dataSize,
                                         recipeType,
                                         &service->ivsmCsv);
    /* Save recipe line by line */
    while (SXM_E_OK == rc)
    {
        rc = saveNextRecipeRow(&service->ivsmCsv,
                               pRecipe,
                               &lastReadEventEpoch);
    }

    if (SXM_E_NOENT == rc)
    {
        /* Normal case meaning no more data to read */
        rc = SXM_E_OK;
    }

    /* Free resources */
    deinitIvsmCsvParser(&service->ivsmCsv);

    return rc;
}

/***************************************************************************//**
 *
 * The function depending of FVAL value adds the row's FLAGS to
 * or removes it from the set of active campaign flags.
 *
 * \param[in] pRow pointer to IvsmRecipeRow structure
 *
 ******************************************************************************/
static void saveFlags(const IvsmRecipeRow *pRow)
{
    if ((SXM_IVSM_FLAG_UNDEFINED != pRow->flag) &&
        (SXM_IVSM_FLAG_UNSUPPORTED != pRow->flag))
    {
        IvsmInfoIndex *pIndex = &service->pCycleData->uIndex.index[0];

        if (TRUE == pRow->flagVal)
        {
            DEBUG_PKT("Added campaign flag: %u", pRow->flag);
            pIndex->campaignFlags |= pRow->flag;
        }
        else
        {
            DEBUG_PKT("Removed campaign flag: %u", pRow->flag);
            pIndex->campaignFlags =
                (ushort)(pIndex->campaignFlags & (~pRow->flag));
        }
    }

    return;
}

/***************************************************************************//**
 *
 * The function makes a decision about further processing
 * based on saved row's STYPE column value.
 *
 * \param[in] pRow pointer to IvsmRecipeRow structure
 *
 * \retval IVSM_EXEC_RESULT_INPROGRESS Row's STYPE is supported by the product
 *                                     so next row's columns to be processed
 * \retval IVSM_EXEC_RESULT_SKIPPED    Skipped row with unsupported STYPE
 *
 ******************************************************************************/
static IvsmRecipeExecResult processSubsType(const IvsmRecipeRow *pRow)
{
    if ((SXM_IVSM_SUBS_TYPE_ALL != service->supportedSubsType)
        && (service->supportedSubsType != pRow->subsType))
    {
        DEBUG_PKT("Skipped row with unsupported subsType (%d)",
                  pRow->subsType);
        return IVSM_EXEC_RESULT_SKIPPED;
    }

    return IVSM_EXEC_RESULT_INPROGRESS;
}

/***************************************************************************//**
 *
 * The function makes a decision about further processing based on
 * saved row's TRIG, START and END columns values. If the event time is
 * in the past, only FLAGS are processed and the row is considered as processed.
 *
 * \param[in] pRow pointer to IvsmRecipeRow structure.
 *
 * \retval IVSM_EXEC_RESULT_INPROGRESS The current time is within the event
 *                                     time frame so next row's columns
 *                                     to be processed
 * \retval IVSM_EXEC_RESULT_SKIPPED    If TRIG value is unsupported
 * \retval IVSM_EXEC_RESULT_SUSPENDED  If the event time is in the future
 * \retval IVSM_EXEC_RESULT_PROCESSED  If the event time is in the past
 *
 ******************************************************************************/
static IvsmRecipeExecResult processTrigger(const IvsmRecipeRow *pRow)
{
    IvsmRecipeExecResult result = IVSM_EXEC_RESULT_SUSPENDED;

    if (IVSM_TRIG_VAL_UNSUPPORTED == pRow->trigger)
    {
        DEBUG_PKT("Skipped row with unsupported trigger");
        result = IVSM_EXEC_RESULT_SKIPPED;
    }
    else if ((IVSM_TRIG_VAL_AT == pRow->trigger) ||
             (IVSM_TRIG_VAL_ON == pRow->trigger))
    {
        /* Get current epoch from local time */
        ushort epochNow =
            (ushort)sxm_sxe_time_epoch_from_time(sxm_sxe_time_now());

        /* Compare with the message's epoch */
        if (pRow->endDate < epochNow)
        {
            DEBUG_PKT("Row timeframe has passed:"
                      " endDate(%u) < epochNow(%u)",
                      pRow->endDate, epochNow);

            /* (SX-9845-0376 - 6.6 - 1)
               The EVENT is not executed if the timeframe for executing
               it has passed. However, any FLAG changes must be recorded. */
            saveFlags(pRow);

            result = IVSM_EXEC_RESULT_PROCESSED;
        }
        else if (pRow->startDate > epochNow)
        {
            DEBUG_PKT("Row timeframe has not arrived yet:"
                      " startDate(%u) > epochNow(%u)",
                      pRow->startDate, epochNow);
        }
        else
        {
            DEBUG_PKT("Row timeframe is current: "
                      "startDate(%u) <= epochNow(%u) <= endDate(%u)",
                      pRow->startDate, epochNow, pRow->endDate);
            result = IVSM_EXEC_RESULT_INPROGRESS;
        }
    }
    else if (IVSM_TRIG_VAL_DO == pRow->trigger)
    {
        DEBUG_PKT("Row timeframe is current: 'DO' trigger");
        result = IVSM_EXEC_RESULT_INPROGRESS;
    }
    else
    {
        ERROR_PKT_EXT("SXM-1338553",
                  "Unknown trigger value: %u."
                  " Suspend processing.", pRow->trigger);
    }

    return result;
}

/***************************************************************************//**
 *
 * The function performs preliminary processing before processing
 * the EVENT field and makes a decision about further processing.
 *
 * \param[in] pRow pointer to IvsmRecipeRow structure
 *
 * \retval IVSM_EXEC_RESULT_INPROGRESS Row's EVENT columns to be processed
 * \retval IVSM_EXEC_RESULT_SKIPPED    The row is skipped because of unsupported
 *                                     column value
 * \retval IVSM_EXEC_RESULT_SUSPENDED  If the event time is in the future
 * \retval IVSM_EXEC_RESULT_PROCESSED  If the event time is in the past
 *
 ******************************************************************************/
static IvsmRecipeExecResult preprocessRow(const IvsmRecipeRow *pRow)
{
    IvsmRecipeExecResult result;

    /* Check STYPE */
    result = processSubsType(pRow);
    if (IVSM_EXEC_RESULT_INPROGRESS != result)
    {
        return result;
    }

    /* Check TRIG */
    result = processTrigger(pRow);
    if (IVSM_EXEC_RESULT_INPROGRESS != result)
    {
        return result;
    }

    /* Check EVENT */
    if (IVSM_EVENT_VAL_UNSUPPORTED == pRow->msgEvent)
    {
        DEBUG_PKT("Skipped row with unsupported event");
        return IVSM_EXEC_RESULT_SKIPPED;
    }

    return IVSM_EXEC_RESULT_INPROGRESS;
}

/***************************************************************************//**
 *
 * The function processes PLAY event
 * and makes a decision about further processing.
 *
 * \param[in,out] pIndex pointer to IvsmInfoIndex structure
 * \param[in] recipeType either IVSM_RECIPE_TYPE_FTA or IVSM_RECIPE_TYPE_MAIN
 * \param[in] recipeCounter recipe counter
 * \param[in] rowIndex index of the row in IvsmRecipe::rows array
 * \param[in] pRow pointer to IvsmRecipeRow structure
 * \param[in] updateCurrentMessage TRUE if pIndex->currentMsgUid should be updated.
 *                                 Other functions in the SXe Library are responsible
 *                                 for notifying the application when the value changes.
 *
 * \retval IVSM_EXEC_RESULT_SUSPENDED   Suppressed
 *                                      (MTYPE & FLAGS combination)
 *                                      (Winback & FTA campaign)
 *                                      (Self Pay event & Self Pay Engagement flag)
 *                                      (Self Pay event & Non Pay flag)
 * \retval IVSM_EXEC_RESULT_PROCESSED   Row with unsupported MTYPE
 *                                      MTYPE is hidden
 * \retval IVSM_EXEC_RESULT_READY_TO_DISPLAY This is the next message to display
 *
 ******************************************************************************/
static IvsmRecipeExecResult processPlayEvent(IvsmInfoIndex *pIndex,
                                             byte recipeType,
                                             byte recipeCounter,
                                             ushort rowIndex,
                                             const IvsmRecipeRow *pRow,
                                             BOOL updateCurrentMessage)
{
    /* (SX-9845-0376 - 6.3.7)
       If the application encounters an MTYPE that it does not recognize,
       then the message is not presented.
       However, any FLAGs set in that row must be recorded. */
    if (SXM_IVSM_MTYPE_UNSUPPORTED == pRow->mType)
    {
        DEBUG_PKT("Row with unsupported MTYPE");
        saveFlags(pRow);
        return IVSM_EXEC_RESULT_SKIPPED;
    }

    /* (SX-9845-0376 - 6.6 - 4 - i)
       The message has an MTYPE type (6.3.7 on page 31) that the listener
       has chosen to hide. The message is not presented. */
    if (0 != (pIndex->hideFlags & pRow->mType))
    {
        DEBUG_PKT("MTYPE %u is hidden", pRow->mType);
        saveFlags(pRow);
        return IVSM_EXEC_RESULT_SKIPPED;
    }

    /* (SX-9845-0376 - 6.6 - 4 - ii)
       Check if the message has an MTYPE type
       that is suppressed because of the setting of certain FLAGS. */

    /* (SX-9845-0376 - 6.3.7 - 1)
       Messages having MTYPE type "Winback/GAWB" shall be suppressed
       while FLAGS code "F" = "T".
       This rule does not apply if the FTA Hide Flag is True.*/
    if ((SXM_IVSM_MTYPE_WINBACK_GAWB == pRow->mType) &&
        (0 == (SXM_IVSM_MTYPE_FTA & pIndex->hideFlags)) &&
        (0 != (SXM_IVSM_FLAG_FTA & pIndex->campaignFlags)))
    {
        DEBUG_PKT("Suppressed (Winback & FTA campaign) "
                  "(MTYPE: %u, HIDE FLAGS: 0x%X, CAMPAIGN FLAGS: 0x%X)",
                  pRow->mType, pIndex->hideFlags, pIndex->campaignFlags);

        /* Reset if this message was previously exposed */
        if (IVSM_MSG_UID_EXTERNAL(pIndex->currentMsgUid) ==
            IVSM_MSG_UID_ENCODE(recipeType, recipeCounter, rowIndex, pRow->msgId))
        {
            EVENT_PKT("Message became unavailable: UID %u "
                      "(Recipe Type: %u, Counter: %u, Row: %u, MsgId: %u, AckType: %d)."
                      " Suppressed (Winback & FTA campaign) "
                      "(MTYPE: %u, HIDE FLAGS: 0x%X, CAMPAIGN FLAGS: 0x%X)",
                      pIndex->currentMsgUid,
                      IVSM_MSG_UID_TO_RECIPE_TYPE(pIndex->currentMsgUid),
                      IVSM_MSG_UID_TO_COUNTER(pIndex->currentMsgUid),
                      IVSM_MSG_UID_TO_ROW_IDX(pIndex->currentMsgUid),
                      SXM_IVSM_UID_TO_MSG_ID(pIndex->currentMsgUid),
                      IVSM_MSG_UID_TO_ACK_TYPE(pIndex->currentMsgUid),
                      pRow->mType, pIndex->hideFlags, pIndex->campaignFlags);

            pIndex->currentMsgUid = 0;
            service->actualUpdateMask |= SXM_IVSM_UPDATE_TYPE_MESSAGE;
        }

        return IVSM_EXEC_RESULT_SUSPENDED;
    }

    /* (SX-9845-0376 - 6.3.7 - 3)
       Messages having MTYPE type "Self-Pay Event" shall be suppressed
       while FLAGS code "E" = "T".
       This rule does not apply if the Self-Pay Engagement Hide Flag is True. */
    if ((SXM_IVSM_MTYPE_SELF_PAY == pRow->mType) &&
        (0 == (SXM_IVSM_MTYPE_SELF_PAY_ENGAGEMENT & pIndex->hideFlags)) &&
        (0 != (SXM_IVSM_FLAG_SELF_PAY_ENGAGEMENT & pIndex->campaignFlags)))
    {
        DEBUG_PKT("Suppressed (Self Pay event & Self Pay Engagement flag)"
                  " (MTYPE: %u, HIDE FLAGS: 0x%X, CAMPAIGN FLAGS: 0x%X)",
                  pRow->mType, pIndex->hideFlags, pIndex->campaignFlags);

        /* Reset if this message was previously exposed */
        if (IVSM_MSG_UID_EXTERNAL(pIndex->currentMsgUid) ==
            IVSM_MSG_UID_ENCODE(recipeType, recipeCounter, rowIndex, pRow->msgId))
        {
            EVENT_PKT("Message became unavailable: UID %u "
                      "(Recipe Type: %u, Counter: %u, Row: %u, MsgId: %u, AckType: %d)."
                      " Suppressed (Self Pay event & Self Pay Engagement flag)"
                      " (MTYPE: %u, HIDE FLAGS: 0x%X, CAMPAIGN FLAGS: 0x%X)",
                      pIndex->currentMsgUid,
                      IVSM_MSG_UID_TO_RECIPE_TYPE(pIndex->currentMsgUid),
                      IVSM_MSG_UID_TO_COUNTER(pIndex->currentMsgUid),
                      IVSM_MSG_UID_TO_ROW_IDX(pIndex->currentMsgUid),
                      SXM_IVSM_UID_TO_MSG_ID(pIndex->currentMsgUid),
                      IVSM_MSG_UID_TO_ACK_TYPE(pIndex->currentMsgUid),
                      pRow->mType, pIndex->hideFlags, pIndex->campaignFlags);

            pIndex->currentMsgUid = 0;
            service->actualUpdateMask |= SXM_IVSM_UPDATE_TYPE_MESSAGE;
        }

        return IVSM_EXEC_RESULT_SUSPENDED;
    }

    /* (SX-9845-0376 - 6.3.7 - 4)
       Messages having MTYPE type "Self-Pay Event" or "Self-Pay Engagement"
       shall be suppressed while FLAGS code "U" = "T". */
    if (((SXM_IVSM_MTYPE_SELF_PAY == pRow->mType) ||
         (SXM_IVSM_MTYPE_SELF_PAY_ENGAGEMENT == pRow->mType))
        &&
        (0 != (SXM_IVSM_FLAG_NON_PAY & pIndex->campaignFlags)))
    {
        DEBUG_PKT("Suppressed (Self Pay event & Non Pay flag)"
                  " (MTYPE: %u, CAMPAIGN FLAGS: 0x%X)",
                  pRow->mType, pIndex->campaignFlags);

        /* Reset if this message was previously exposed */
        if (IVSM_MSG_UID_EXTERNAL(pIndex->currentMsgUid) ==
            IVSM_MSG_UID_ENCODE(recipeType, recipeCounter, rowIndex, pRow->msgId))
        {
            EVENT_PKT("Message became unavailable: UID %u "
                      "(Recipe Type: %u, Counter: %u, Row: %u, MsgId: %u, AckType: %d)."
                      " Suppressed (Self Pay event & Non Pay flag)"
                      " (MTYPE: %u, CAMPAIGN FLAGS: 0x%X)",
                      pIndex->currentMsgUid,
                      IVSM_MSG_UID_TO_RECIPE_TYPE(pIndex->currentMsgUid),
                      IVSM_MSG_UID_TO_COUNTER(pIndex->currentMsgUid),
                      IVSM_MSG_UID_TO_ROW_IDX(pIndex->currentMsgUid),
                      SXM_IVSM_UID_TO_MSG_ID(pIndex->currentMsgUid),
                      IVSM_MSG_UID_TO_ACK_TYPE(pIndex->currentMsgUid),
                      pRow->mType, pIndex->campaignFlags);

            pIndex->currentMsgUid = 0;
            service->actualUpdateMask |= SXM_IVSM_UPDATE_TYPE_MESSAGE;
        }

        return IVSM_EXEC_RESULT_SUSPENDED;
    }

    /* (SX-9845-0376 - 6.3.7 - 2)
       Messages having MTYPE type "FTA" or "Winback/GAWB" shall be suppressed
       while FLAGS code "T", "P", "E" or "U" = "T". */
    if ((SXM_IVSM_MTYPE_FTA == pRow->mType) ||
        (SXM_IVSM_MTYPE_WINBACK_GAWB == pRow->mType))
    {
        if (0 != (pIndex->campaignFlags &
                  (SXM_IVSM_FLAG_TRIAL |
                   SXM_IVSM_FLAG_SELF_PAY |
                   SXM_IVSM_FLAG_SELF_PAY_ENGAGEMENT |
                   SXM_IVSM_FLAG_NON_PAY)))
        {
            DEBUG_PKT("Suppressed (MTYPE & FLAGS combination)"
                      " (MTYPE: %u, CAMPAIGN FLAGS: 0x%X)",
                      pRow->mType, pIndex->campaignFlags);

            /* Reset if this message was previously exposed */
            if (IVSM_MSG_UID_EXTERNAL(pIndex->currentMsgUid) ==
                IVSM_MSG_UID_ENCODE(recipeType, recipeCounter, rowIndex, pRow->msgId))
            {
                EVENT_PKT("Message became unavailable: UID %u "
                          "(Recipe Type: %u, Counter: %u, Row: %u, MsgId: %u, AckType: %d)."
                          " Suppressed (MTYPE & FLAGS combination)"
                          " (MTYPE: %u, CAMPAIGN FLAGS: 0x%X)",
                          pIndex->currentMsgUid,
                          IVSM_MSG_UID_TO_RECIPE_TYPE(pIndex->currentMsgUid),
                          IVSM_MSG_UID_TO_COUNTER(pIndex->currentMsgUid),
                          IVSM_MSG_UID_TO_ROW_IDX(pIndex->currentMsgUid),
                          SXM_IVSM_UID_TO_MSG_ID(pIndex->currentMsgUid),
                          IVSM_MSG_UID_TO_ACK_TYPE(pIndex->currentMsgUid),
                          pRow->mType, pIndex->campaignFlags);

                pIndex->currentMsgUid = 0;
                service->actualUpdateMask |= SXM_IVSM_UPDATE_TYPE_MESSAGE;
            }

            return IVSM_EXEC_RESULT_SUSPENDED;
        }
    }

    DEBUG_PKT("This is the next message to display");

    if ((0 == pIndex->currentMsgUid) || (TRUE == updateCurrentMessage))
    {
        DEBUG_PKT("Previous available Message: UID %u "
                  "(Recipe Type: %u, Counter: %u, Row: %u, MsgId: %u, AckType: %d)",
                  pIndex->currentMsgUid,
                  IVSM_MSG_UID_TO_RECIPE_TYPE(pIndex->currentMsgUid),
                  IVSM_MSG_UID_TO_COUNTER(pIndex->currentMsgUid),
                  IVSM_MSG_UID_TO_ROW_IDX(pIndex->currentMsgUid),
                  SXM_IVSM_UID_TO_MSG_ID(pIndex->currentMsgUid),
                  IVSM_MSG_UID_TO_ACK_TYPE(pIndex->currentMsgUid));

        /* Check if message is changed */
        if (IVSM_MSG_UID_EXTERNAL(pIndex->currentMsgUid) !=
            IVSM_MSG_UID_ENCODE(recipeType, recipeCounter, rowIndex, pRow->msgId))
        {
            pIndex->currentMsgUid =
                IVSM_MSG_UID_ENCODE(recipeType, recipeCounter, rowIndex, pRow->msgId);

            IVSM_MSG_UID_SET_ACK_TYPE(pIndex->currentMsgUid, SXM_IVSM_ACK_NONE);

            service->actualUpdateMask |= SXM_IVSM_UPDATE_TYPE_MESSAGE;
        }

        EVENT_PKT(" Current available Message: UID %u "
                  "(Recipe Type: %u, Counter: %u, Row: %u, MsgId: %u, AckType: %d)",
                  pIndex->currentMsgUid,
                  IVSM_MSG_UID_TO_RECIPE_TYPE(pIndex->currentMsgUid),
                  IVSM_MSG_UID_TO_COUNTER(pIndex->currentMsgUid),
                  IVSM_MSG_UID_TO_ROW_IDX(pIndex->currentMsgUid),
                  SXM_IVSM_UID_TO_MSG_ID(pIndex->currentMsgUid),
                  IVSM_MSG_UID_TO_ACK_TYPE(pIndex->currentMsgUid));
    }

    return IVSM_EXEC_RESULT_READY_TO_DISPLAY;
}

/***************************************************************************//**
 *
 * The function sets the lowet clip's priority (startEpoch = IVSM_EPOCH_MAX).
 *
 * \param[in] clipId clip Id
 *
 ******************************************************************************/
static void resetClipPriority(ushort clipId)
{
    IvsmClipsCollection *pClipsCollection =
        &service->pCycleData->uIndex.index[0].clipsCollection;
    ushort clipSlotIdx;
    IvsmAudioClipEntry *pClip;

    /* Logo is always in place */
    if (IVSM_AUDIO_LOGO_DEFAULT_ID == clipId)
    {
        return;
    }

    /* Check if the clip is in the list */
    for (clipSlotIdx = 0;
         clipSlotIdx < pClipsCollection->numClips;
         clipSlotIdx++)
    {
        pClip = &pClipsCollection->clips[clipSlotIdx];

        if (clipId == pClip->clipId)
        {
            DEBUG_PKT("Reset slot %u clip %u %u-%c-%u",
                      clipSlotIdx, clipId, pClip->recipeType,
                      pClip->eventType, pClip->startEpoch);

            pClip->startEpoch = IVSM_EPOCH_MAX;
            return;
        }
    }

    ERROR_PKT("Clip %u is not in the list", clipId);

    return;
}

/***************************************************************************//**
 *
 * The function initializes a clip entry.
 *
 * \param[out] pClip pointer to the IvsmAudioClipEntry structure
 * \param[in] clipId assigned clip ID
 * \param[in] recipeType either IVSM_RECIPE_TYPE_FTA or IVSM_RECIPE_TYPE_MAIN
 * \param[in] eventType one of IVSM_EVENT_... values
 * \param[in] epoch clip epoch value
 *
 ******************************************************************************/
static void initNewClip(IvsmAudioClipEntry *pClip,
                        ushort clipId,
                        byte recipeType,
                        char eventType,
                        ushort epoch)
{
    pClip->clipId = clipId;
    pClip->signature = IVSM_SIGNATURE_INVALID;
    pClip->recipeType = recipeType;
    pClip->eventType = eventType;
    pClip->startEpoch = epoch;
    memset(&pClip->props, 0, sizeof(SXMIVSMAudioProps));
    pClip->props.status = SXM_IVSM_CLIP_STATUS_PENDING;

    return;
}

/***************************************************************************//**
 *
 * The function adds a clip to the list of clips to be received
 * or increments reference count of existing clip.
 * If updateExistingOnly is TRUE, the function returns negative value
 * if the clip is not in the collection list.
 *
 * \param[in] clipId clip ID
 * \param[in] recipeType either IVSM_RECIPE_TYPE_FTA or IVSM_RECIPE_TYPE_MAIN
 * \param[in] eventType one of IVSM_EVENT_... values
 * \param[in] epoch clip epoch value
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_INVAL Inapropriate eventType value
 * \retval SXM_E_BUSY Clip cannot be added (no vacant slot)
 *
 ******************************************************************************/
static SXMResultCode addClipToCollection(ushort clipId,
                                         byte recipeType,
                                         char eventType,
                                         ushort epoch)
{
    IvsmClipsCollection *pClipsCollection =
        &service->pCycleData->uIndex.index[0].clipsCollection;
    ushort clipSlotIdx;
    IvsmAudioClipEntry *pClip;
    IvsmAudioClipEntry *pClipToReplace = NULL;

    /* Logo is always in place */
    if (IVSM_AUDIO_LOGO_DEFAULT_ID == clipId)
    {
        DEBUG_PKT("Audio logo is already in place");
        return SXM_E_OK;
    }

    DEBUG_PKT("Adding clip %u %u-%c-%u",
              clipId, recipeType, eventType, epoch);

    /* (SX-9845-0376 - 7.3)
       A clip is eligible for deletion, if a clip:
       1) Was not loaded by a Grab event in the Main Recipe.
       2) Is not needed sooner than the clip that the radio
          is looking to store. */

    /* First 'DO' message has epoch 0.
       Subsequent 'DO' messages have epoch
       of a previous 'AT' or 'ON' message. */

    /* Existing clips from discarded recipe and
       not yet encountered in one of current recipes
       as well as clips which have been already played
       have the lowest priority (epoch = IVSM_EPOCH_MAX). */

    for (clipSlotIdx = 0;
         clipSlotIdx < pClipsCollection->numClips;
         clipSlotIdx++)
    {
        pClip = &pClipsCollection->clips[clipSlotIdx];

        /* Check if the clip is already in the list */
        if (clipId == pClip->clipId)
        {
            /* Overwrite if existing clip's epoch is greater
               than the epoch of the clip to store. */
            if (pClip->startEpoch > epoch)
            {
                DEBUG_PKT("Overwrite slot %u clip %u %u-%c-%u"
                          " with %u-%u-%u", clipSlotIdx, pClip->clipId,
                          pClip->recipeType, pClip->eventType, pClip->startEpoch,
                          recipeType, eventType, epoch);

                pClip->recipeType = recipeType;
                pClip->eventType = eventType;
                pClip->startEpoch = epoch;
            }
            else
            {
                DEBUG_PKT("Unchanged existing slot %u clip %u %u-%c-%u",
                          clipSlotIdx, pClip->clipId, pClip->recipeType,
                          pClip->eventType, pClip->startEpoch);
            }

            return SXM_E_OK;
        }

        /* GRAB event from MAIN recipe cannot be replaced */
        if ((IVSM_EVENT_VAL_GRAB == pClip->eventType) &&
            (IVSM_RECIPE_TYPE_MAIN == pClip->recipeType))
        {
            continue;
        }

        /* Try to find least-priority slot to reuse */
        if (NULL == pClipToReplace)
        {
            /* First check */
            if (pClip->startEpoch > epoch)
            {
                DEBUG_PKT("Eligible to replace slot %u clip %u %u-%c-%u",
                          clipSlotIdx, pClip->clipId, pClip->recipeType,
                          pClip->eventType, pClip->startEpoch);

                pClipToReplace = pClip;
            }
        }
        else
        {
            /* Next check. Compare with previously found slot. */
            if (pClip->startEpoch >= pClipToReplace->startEpoch)
            {
                DEBUG_PKT("Eligible to replace slot %u clip %u %u-%c-%u",
                          clipSlotIdx, pClip->clipId, pClip->recipeType,
                          pClip->eventType, pClip->startEpoch);

                pClipToReplace = pClip;
            }
        }
    }

    /* The clip is not in the list.
       Check if there is a free slot. */
    if (pClipsCollection->numClips < IVSM_NUM_SAVED_AUDIO_CLIPS_MAX)
    {
        /* Add new slot */
        pClip = &pClipsCollection->clips[pClipsCollection->numClips];
        initNewClip(pClip, clipId, recipeType, eventType, epoch);

        DEBUG_PKT("Added new slot %u clip %u %u-%c-%u",
                  pClipsCollection->numClips, clipId,
                  recipeType, eventType, epoch);

        pClipsCollection->numClips++;

        return SXM_E_OK;
    }

    /* There are no free slots.
       Check if there is a slot to reuse. */
    if (pClipToReplace)
    {
        DEBUG_PKT("Replaced clip %u %u-%c-%u with clip %u %u-%c-%u",
                  pClipToReplace->clipId, pClipToReplace->recipeType,
                  pClipToReplace->eventType, pClipToReplace->startEpoch,
                  clipId, recipeType, eventType, epoch);

        initNewClip(pClipToReplace, clipId, recipeType, eventType, epoch);

        return SXM_E_OK;
    }

    /* There are no vacant slots */
    DEBUG_PKT("All slots are in use. Clip %u cannot be added", clipId);

    return SXM_E_BUSY;
}

/***************************************************************************//**
 *
 * The function resets priorities for clips collected from the recipe
 * specified by recipeType parameter.
 *
 * \param[in] recipeType either IVSM_RECIPE_TYPE_FTA or IVSM_RECIPE_TYPE_MAIN
 *
 ******************************************************************************/
static void resetAudioClipsPriorities(byte recipeType)
{
    IvsmClipsCollection *pClipsCollection =
        &service->pCycleData->uIndex.index[0].clipsCollection;
    ushort clipSlotIdx;
    IvsmAudioClipEntry *pClip;

    /* Check if the clip is in the list */
    for (clipSlotIdx = 0;
         clipSlotIdx < pClipsCollection->numClips;
         clipSlotIdx++)
    {
        pClip = &pClipsCollection->clips[clipSlotIdx];

        if (recipeType == pClip->recipeType)
        {
            pClip->startEpoch = IVSM_EPOCH_MAX;
            pClip->recipeType = IVSM_RECIPE_TYPE_UNDEFINED;
        }
    }

    DEBUG_PKT("Clips priorities reset for %s recipe",
              recipeType == IVSM_RECIPE_TYPE_MAIN ? "MAIN" :
              recipeType == IVSM_RECIPE_TYPE_FTA  ? "FTA"  :
              "ERROR: INVALID RECIPE TYPE");

    return;
}

/***************************************************************************//**
 *
 * The function adds new audio clips or updates priorities of existing audio clips.
 * The function walks through the recipe rows and adds clips to the collection
 * (or updates priorities of existing clips).
 *
 * \param[in] recipeType either IVSM_RECIPE_TYPE_FTA or IVSM_RECIPE_TYPE_MAIN
 * \param[in] pRecipe pointer to the IvsmRecipe structure
 *
 ******************************************************************************/
static void updateClipsCollection(byte recipeType, IvsmRecipe *pRecipe)
{
    ushort nextAudioCheckRowNumber;
    IvsmRecipeRow *pRow;

    /* Check if the row has Clip ID reference */
    for (nextAudioCheckRowNumber = pRecipe->nextSequenceNumber;
         nextAudioCheckRowNumber < pRecipe->numRows;
         nextAudioCheckRowNumber++)
    {
        pRow = &pRecipe->rows[nextAudioCheckRowNumber];

        /* Audio clips present in GRAB and PLAY events only */
        if ((IVSM_EVENT_VAL_GRAB != pRow->msgEvent) &&
            (IVSM_EVENT_VAL_PLAY != pRow->msgEvent))
        {
            continue;
        }

        /* Check if the message should be skipped */
        if ((SXM_IVSM_SUBS_TYPE_ALL != service->supportedSubsType)
            && (service->supportedSubsType != pRow->subsType))
        {
            DEBUG_PKT("Skipped row with unsupported subsType (%d)",
                      pRow->subsType);
            continue;
        }

        if (IVSM_TRIG_VAL_UNSUPPORTED == pRow->trigger)
        {
            DEBUG_PKT("Skipped row with unsupported trigger");
            continue;
        }

        DEBUG_PKT("Adding clips for row %u", nextAudioCheckRowNumber);

        /* Add Subscriber Notification message clip */
        if (SXM_E_OK != addClipToCollection(pRow->snClipId,
                                            recipeType,
                                            pRow->msgEvent,
                                            pRow->startDate))
        {
            break;
        }

        /* Add One Touch message clip */
        if (SXM_E_OK != addClipToCollection(pRow->otClipId,
                                            recipeType,
                                            pRow->msgEvent,
                                            pRow->startDate))
        {
            break;
        }
    }

    return;
}

/***************************************************************************//**
 *
 * The function updates audio clips collection.
 *
 ******************************************************************************/
static void updateAudioClipsCollection(void)
{
    /* Update or add clips from the MAIN recipe */
    updateClipsCollection(IVSM_RECIPE_TYPE_MAIN,
                          &service->pCycleData->uIndex.index[0].mainRecipe);

    /* Update or add clips from the FTA recipe */
    updateClipsCollection(IVSM_RECIPE_TYPE_FTA,
                          &service->pCycleData->uIndex.index[0].ftaRecipe);

    return;
}

/***************************************************************************//**
 *
 * The function resets priorities for clips collected for the recipe
 * specified by updatedRecipeType parameter, then updates audio clips collection.
 *
 * \param[in] updatedRecipeType either IVSM_RECIPE_TYPE_FTA or IVSM_RECIPE_TYPE_MAIN
 *
 ******************************************************************************/
static void restartAudioClipsCollection(byte updatedRecipeType)
{
    /* Reset clips' priorities */
    resetAudioClipsPriorities(updatedRecipeType);

    /* Update collection */
    updateAudioClipsCollection();

    return;
}

/***************************************************************************//**
 *
 * The function performs preliminary processing and steps over rows
 * which can be skipped or processed without processing of EVENT column.
 *
 * \param[in] recipeType either IVSM_RECIPE_TYPE_FTA or IVSM_RECIPE_TYPE_MAIN
 * \param[in,out] pRecipe pointer to IvsmRecipe structure
 *
 * \retval IVSM_EXEC_RESULT_INPROGRESS Row's EVENT columns to be processed
 * \retval IVSM_EXEC_RESULT_SUSPENDED  Recipe ended or current event time
 *                                     is in the future
 *
 *****************************************************************************/
static IvsmRecipeExecResult preprocessRecipe(byte recipeType,
                                             IvsmRecipe *pRecipe)
{
    IvsmRecipeExecResult result = IVSM_EXEC_RESULT_SUSPENDED;
    IvsmRecipeRow *pRow;

    while (pRecipe->nextSequenceNumber < pRecipe->numRows)
    {
        DEBUG_PKT("Pre-process row[%u]", pRecipe->nextSequenceNumber);

        pRow = &pRecipe->rows[pRecipe->nextSequenceNumber];

        result = preprocessRow(pRow);

        if (IVSM_EXEC_RESULT_PROCESSED == result)
        {
            if (IVSM_EVENT_VAL_PLAY == pRow->msgEvent)
            {
                resetClipPriority(pRow->snClipId);
                resetClipPriority(pRow->otClipId);

                pRecipe->nextSequenceNumber++;

                updateClipsCollection(recipeType, pRecipe);

                continue;
            }
        }
        else if (IVSM_EXEC_RESULT_SKIPPED != result)
        {
            break;
        }

        pRecipe->nextSequenceNumber++;
    }

    return result;
}

/***************************************************************************//**
 *
 * The function skips over rows with identical sequence numbers.
 *
 * \param[in,out] pRecipe pointer to the IvsmRecipe structure
 * \param[in] seqNum sequence number
 *
 * \note The structure member IvsmRecipe::nextSequenceNumber points to the next
 *       non-identical sequence number upon return from this function.
 *
 ******************************************************************************/
static void skipSameSeqRows(IvsmRecipe *pRecipe, ushort seqNum)
{
    const IvsmRecipeRow *pRow;

    while (pRecipe->nextSequenceNumber < pRecipe->numRows)
    {
        pRow = &pRecipe->rows[pRecipe->nextSequenceNumber];

        if (seqNum != pRow->seqNum)
        {
            break;
        }

        DEBUG_EXT("Step over the row[%u] with SEQ = %u",
                  pRecipe->nextSequenceNumber, seqNum);

        if (IVSM_EVENT_VAL_PLAY == pRow->msgEvent)
        {
            resetClipPriority(pRow->snClipId);
            resetClipPriority(pRow->otClipId);
        }

        pRecipe->nextSequenceNumber++;
    }

    return;
}

/***************************************************************************//**
 *
 * The function processes NULL event
 * and makes a decision about further processing.
 *
 * \param[in] pRow pointer to IvsmRecipeRow structure
 *
 * \retval IVSM_EXEC_RESULT_PROCESSED   Row is processed (flags are saved)
 * \retval IVSM_EXEC_RESULT_SUSPENDED   FLAG is undefined (empty FLAG field)
 *
 ******************************************************************************/
static IvsmRecipeExecResult processNullEvent(IvsmRecipeRow *pRow)
{
    /* This is special event for flags processing only */

    if (SXM_IVSM_FLAG_UNDEFINED != pRow->flag)
    {
        saveFlags(pRow);
        return IVSM_EXEC_RESULT_PROCESSED;
    }

    ERROR_PKT_EXT("SXM-1338556", "NULL event without FLAGS specified");
    return IVSM_EXEC_RESULT_SUSPENDED;
}

/***************************************************************************//**
 *
 * The function processes main recipe's EVENT column and makes a decision
 * about further processing.
 *
 * \param[in,out] pIndex pointer to the IvsmInfoIndex structure
 * \param[in] updateCurrentMessage TRUE if pIndex->currentMsgUid should be updated.
 *                                 Other functions in the SXe Library are responsible
 *                                 for notifying the application when the value changes.
 *
 * \retval IVSM_EXEC_RESULT_SUSPENDED   Recipe ended,
 *                                      Message displaying is suppressed
 * \retval IVSM_EXEC_RESULT_PROCESSED   Row is processed
 * \retval IVSM_EXEC_RESULT_READY_TO_DISPLAY This is the next message to display
 *
 ******************************************************************************/
static IvsmRecipeExecResult processMainRecipeEvent(IvsmInfoIndex *pIndex,
                                                   BOOL updateCurrentMessage)
{
    IvsmRecipeExecResult result;
    IvsmRecipeRow *pRow;

    if (pIndex->mainRecipe.nextSequenceNumber >= pIndex->mainRecipe.numRows)
    {
        return IVSM_EXEC_RESULT_SUSPENDED;
    }

    /* Get current row */
    pRow = &pIndex->mainRecipe.rows[pIndex->mainRecipe.nextSequenceNumber];

    DEBUG_PKT("Process row[%u] event '%c'",
              pIndex->mainRecipe.nextSequenceNumber, pRow->msgEvent);

    /* Process events appropriate for the Main recipe */
    switch (pRow->msgEvent)
    {
        case IVSM_EVENT_VAL_GRAB:
        {
            /* The clips specified in this row
               should be already in the Clips Collection.
               Flags should be processed only. */
            saveFlags(pRow);
            result = IVSM_EXEC_RESULT_PROCESSED;
        }
        break;

        case IVSM_EVENT_VAL_NULL:
        {
            result = processNullEvent(pRow);
        }
        break;

        case IVSM_EVENT_VAL_PLAY:
        {
            result = processPlayEvent(pIndex,
                                      IVSM_RECIPE_TYPE_MAIN,
                                      pIndex->mainRecipe.recipeCounter,
                                      pIndex->mainRecipe.nextSequenceNumber,
                                      pRow,
                                      updateCurrentMessage);
        }
        break;

        case IVSM_EVENT_VAL_SWITCH:
        {
            DEBUG_PKT("Main Recipe SWITCH: %u -> %u",
                      pIndex->mainRecipe.recipeId, (ushort)pRow->eventArg);

            resetMainRecipe(pIndex, (ushort)pRow->eventArg);

            /* Nothing to do until recipe data update */
            result = IVSM_EXEC_RESULT_SUSPENDED;
        }
        break;

        default:
        {
            /* This must not happen. This means error in the protocol. */
            ERROR_PKT_EXT("SXM-1338556", "EVENT inappropriate "
                      "for MAIN recipe: '%c'", pRow->msgEvent);
            result = IVSM_EXEC_RESULT_SUSPENDED;
        }
        break;
    };

    if (IVSM_EXEC_RESULT_PROCESSED == result)
    {
        skipSameSeqRows(&pIndex->mainRecipe, pRow->seqNum);
    }
    else if (IVSM_EXEC_RESULT_SKIPPED == result)
    {
        DEBUG_PKT("Message is not presented");

        /* Done with this row. Proceed with the next row processing. */
        pIndex->mainRecipe.nextSequenceNumber++;
        result = IVSM_EXEC_RESULT_PROCESSED;
    }

    return result;
}

/***************************************************************************//**
 *
 * The function processes FTA recipe's EVENT column and makes a decision
 * about further processingfurther processing.
 *
 * \param[in,out] pIndex pointer to the IvsmInfoIndex structure
 * \param[in] updateCurrentMessage flag indicating update of the IVSM message
 *                                 which is exposed to the application
 *
 * \retval IVSM_EXEC_RESULT_SUSPENDED   Recipe ended,
 *                                      Message displaying is suppressed
 * \retval IVSM_EXEC_RESULT_PROCESSED   Row is processed
 * \retval IVSM_EXEC_RESULT_READY_TO_DISPLAY This is the next message to display
 *
 ******************************************************************************/
static IvsmRecipeExecResult processFtaRecipeEvent(IvsmInfoIndex *pIndex,
                                                  BOOL updateCurrentMessage)
{
    IvsmRecipeExecResult result;
    IvsmRecipeRow *pRow;

    if (pIndex->ftaRecipe.nextSequenceNumber >= pIndex->ftaRecipe.numRows)
    {
        return IVSM_EXEC_RESULT_SUSPENDED;
    }

    /* Get current row */
    pRow = &pIndex->ftaRecipe.rows[pIndex->ftaRecipe.nextSequenceNumber];

    /* Check events appropriate for the FTA recipe */
    switch (pRow->msgEvent)
    {
        case IVSM_EVENT_VAL_NULL:
        {
            result = processNullEvent(pRow);
        }
        break;

        case IVSM_EVENT_VAL_PLAY:
        {
            result = processPlayEvent(pIndex,
                                      IVSM_RECIPE_TYPE_FTA,
                                      pIndex->ftaRecipe.recipeCounter,
                                      pIndex->ftaRecipe.nextSequenceNumber,
                                      pRow,
                                      updateCurrentMessage);
        }
        break;

        case IVSM_EVENT_VAL_SWITCH:
        {
            DEBUG_PKT("FTA Recipe SWITCH: %u -> %u",
                      pIndex->ftaRecipe.recipeId, (ushort)pRow->eventArg);

            resetFtaRecipe(pIndex, (ushort)pRow->eventArg);

            /* Nothing to do until recipe data update */
            result = IVSM_EXEC_RESULT_SUSPENDED;
        }
        break;

        default:
        {
            /* This must not happen. This means error in the protocol. */
            ERROR_PKT_EXT("SXM-1338556", "EVENT inappropriate "
                      "for FTA recipe %u: '%c'",
                      pIndex->ftaRecipe.recipeId, pRow->msgEvent);

            result = IVSM_EXEC_RESULT_SUSPENDED;
        }
        break;
    };

    if (IVSM_EXEC_RESULT_PROCESSED == result)
    {
        skipSameSeqRows(&pIndex->ftaRecipe, pRow->seqNum);
    }
    else if (IVSM_EXEC_RESULT_SKIPPED == result)
    {
        DEBUG_PKT("Message is not presented");

        /* Done with this row. Proceed with the next row processing. */
        pIndex->ftaRecipe.nextSequenceNumber++;
        result = IVSM_EXEC_RESULT_PROCESSED;
    }

    return result;
}

/***************************************************************************//**
 *
 * The function processes the main recipe.
 *
 * \param[in,out] pIndex pointer to the IvsmInfoIndex structure.
 * \param[in] updateCurrentMessage TRUE if pIndex->currentMsgUid should be updated.
 *                                 Other functions in the SXe Library are responsible
 *                                 for notifying the application when the value changes.
 *
 * \retval IVSM_EXEC_RESULT_SUSPENDED  Recipe ended,
 *                                     current row's event time is in the future,
 *                                     message displaying is suppressed
 * \retval IVSM_EXEC_RESULT_PROCESSED  Current row is processed
 * \retval IVSM_EXEC_RESULT_READY_TO_DISPLAY Current row's message is the next
 *                                           message to display
 *
 ******************************************************************************/
static IvsmRecipeExecResult processMainRecipe(IvsmInfoIndex *pIndex,
                                              BOOL updateCurrentMessage)
{
    IvsmRecipeExecResult result;

    DEBUG_PKT("Process MAIN Recipe (%u/%u)",
              pIndex->mainRecipe.nextSequenceNumber,
              pIndex->mainRecipe.numRows);

    do
    {
        /* Preprocess the recipe
           (step over rows which can be skipped or processed
            without processing of EVENT field) */
        result = preprocessRecipe(IVSM_RECIPE_TYPE_MAIN,
                                  &pIndex->mainRecipe);

        /* Check if we should proceed with futher processing */
        if (IVSM_EXEC_RESULT_INPROGRESS != result)
        {
            break;
        }

        result = processMainRecipeEvent(pIndex, updateCurrentMessage);

    } while (IVSM_EXEC_RESULT_PROCESSED == result);

    return result;
}

/***************************************************************************//**
 *
 * The function processes the FTA recipe.
 *
 * \param[in,out] pIndex pointer to the IvsmInfoIndex structure. 
 * \param[in] updateCurrentMessage flag indicating update of the IVSM message
 *                                 which is exposed to the application
 *
 * \retval IVSM_EXEC_RESULT_SUSPENDED  Recipe ended,
 *                                     current row's event time is in the future,
 *                                     message displaying is suppressed
 * \retval IVSM_EXEC_RESULT_PROCESSED  Current row is processed
 * \retval IVSM_EXEC_RESULT_READY_TO_DISPLAY Current row's message is the next
 *                                           message to display
 *
 ******************************************************************************/
static IvsmRecipeExecResult processFtaRecipe(IvsmInfoIndex *pIndex,
                                             BOOL updateCurrentMessage)
{
    IvsmRecipeExecResult result;

    DEBUG_PKT("Process FTA Recipe (%u/%u)",
              pIndex->ftaRecipe.nextSequenceNumber,
              pIndex->ftaRecipe.numRows);

    do
    {
        /* Preprocess the recipe
           (step over rows which can be skipped or processed
            without processing of EVENT field) */
        result = preprocessRecipe(IVSM_RECIPE_TYPE_FTA,
                                  &pIndex->ftaRecipe);

        /* Check if we should proceed with futher processing */
        if (IVSM_EXEC_RESULT_INPROGRESS != result)
        {
            break;
        }

        result = processFtaRecipeEvent(pIndex, updateCurrentMessage);

    } while (IVSM_EXEC_RESULT_PROCESSED == result);

    return result;
}

/***************************************************************************//**
 *
 * The function continues saved recipes processing from the next row to process.
 *
 * \param[in] updateCurrentMessage TRUE if pIndex->currentMsgUid should be updated.
 *                                 Other functions in the SXe Library are responsible
 *                                 for notifying the application when the value changes.
 *
 ******************************************************************************/
static void continueSavedRecipeProcessing(BOOL updateCurrentMessage)
{
    IvsmInfoIndex *pIndex = &service->pCycleData->uIndex.index[0];
    IvsmRecipeExecResult result;

    DEBUG_PKT("updateCurrentMessage: %d", updateCurrentMessage);

    DEBUG_PKT("Pre-process FTA Recipe (%u/%u)",
              pIndex->ftaRecipe.nextSequenceNumber,
              pIndex->ftaRecipe.numRows);

    preprocessRecipe(IVSM_RECIPE_TYPE_FTA, &pIndex->ftaRecipe);

    result = processMainRecipe(pIndex, updateCurrentMessage);
    if (IVSM_EXEC_RESULT_READY_TO_DISPLAY != result)
    {
        processFtaRecipe(pIndex, updateCurrentMessage);
    }

    return;
}

/***************************************************************************//**
 *
 * The function returns audio logo entry.
 *
 * \return pointer to IvsmAudioLogoEntry structure
 *
 ******************************************************************************/
static const IvsmAudioLogoEntry * getLogoEntry(void)
{
    return &service->pCycleData->uIndex.index[0].clipsCollection.logo;
}

/***************************************************************************//**
 *
 * The function returns audio clip entry by clip ID.
 *
 * \param[in] clipId clip ID
 *
 * \return pointer to IvsmAudioClipEntry structure
 *
 ******************************************************************************/
static const IvsmAudioClipEntry * getClipEntry(ushort clipId)
{
    IvsmClipsCollection *pClipsCollection =
        &service->pCycleData->uIndex.index[0].clipsCollection;
    ushort clipSlotIdx;
    const IvsmAudioClipEntry *pClip;

    /* Check if the clip is in the list */
    for (clipSlotIdx = 0;
         clipSlotIdx < pClipsCollection->numClips;
         clipSlotIdx++)
    {
        pClip = &pClipsCollection->clips[clipSlotIdx];

        if (clipId == pClip->clipId)
        {
            return pClip;
        }
    }

    ERROR_PKT("Clip ID %u is not in the list", clipId);
    return NULL;
}

/***************************************************************************//**
 *
 * The function checks first two bytes as specified in the Protocol Spec.
 * SX-9845-0376, section 6.3:
 * The first two bytes of the transmitted data are the
 * 'Compression Method and Flags' byte and the 'Flag' byte of RFC 1950.
 * These are always 0x78 and 0xda respectively.
 *
 * \param[in] pkt pointer to the SXMBitBuff structure
 *
 * \retval SXM_E_OK      Success
 * \retval SXM_E_ERROR   Failed to read 'Compression Method and Flags'
 *                       Failed to read 'Flag'
 * \retval SXM_E_CORRUPT Invalid 'Compression Method and Flags'
 *                       Invalid 'Flag'
 *
 ******************************************************************************/
static SXMResultCode checkZlibFlags(SXMBitBuff *pkt)
{
    byte readByte = 0;

    /* Check 'Compression Method and Flags' byte of RFC 1950 */
    NEXT_TO(byte, readByte, IVSM_ZLIB_METHOD_AND_FLAGS_BITLEN);
    if (0 != pkt->err)
    {
        ERROR_PKT_EXT("SXM-1338546", "Failed to read 'Compression Method and Flags'");
        return SXM_E_ERROR;
    }

    if (IVSM_ZLIB_METHOD_AND_FLAGS_VAL != readByte)
    {
        ERROR_PKT_EXT("SXM-1338546", "Invalid 'Compression Method and Flags':"
                      "%u != %u", readByte, IVSM_ZLIB_METHOD_AND_FLAGS_VAL);
        return SXM_E_CORRUPT;
    }

    /* Check 'Flag' byte of RFC 1950 */
    NEXT_TO(byte, readByte, IVSM_ZLIB_FLAG_BITLEN);
    if (0 != pkt->err)
    {
        ERROR_PKT_EXT("SXM-1338547", "Failed to read 'Flag'");
        return SXM_E_ERROR;
    }

    if (IVSM_ZLIB_FLAG_VAL != readByte)
    {
        ERROR_PKT_EXT("SXM-1338547", "Invalid 'Flag': %u != %u",
                      readByte, IVSM_ZLIB_FLAG_VAL);
        return SXM_E_CORRUPT;
    }

    return SXM_E_OK;
}

/***************************************************************************//**
 *
 * The function reads, verifies and saves recipe data.
 *
 * \param[in] pkt pointer to the SXMBitBuff structure
 * \param[in] recipeType either IVSM_RECIPE_TYPE_FTA or IVSM_RECIPE_TYPE_MAIN
 * \param[out] pRecipe pointer to the IvsmRecipe structure
 *
 * \retval SXM_E_OK        Success
 * \retval SXM_E_ERROR     Failed to read content in recipe
 * \retval SXM_E_CORRUPT   Invalid value encountered
 * \retval SXM_E_NOMEM     Failed to allocate uncompressed data buffer
 *
 ******************************************************************************/
static SXMResultCode readRecipe(SXMBitBuff *pkt,
                                byte recipeType,
                                IvsmRecipe *pRecipe)
{
    SXMResultCode rc;
    uint readUncompressedSize = 0;
    int actualUncompressedSize = 0;
    char *pUncompressedData = NULL;

    /* Reset recipe data */
    pRecipe->numRows = 0;
    pRecipe->nextSequenceNumber = 0;

    readUncompressedSize = getUncompressedSize(pkt);

    if ((0 == readUncompressedSize) ||
        (readUncompressedSize > IVSM_RECIPE_DATA_SIZE_MAX))
    {
        ERROR_PKT_EXT("SXM-1338754",
                 "Invalid Recipe uncompressed size: %u",
                  readUncompressedSize);
        return SXM_E_CORRUPT;
    }

    DEBUG_PKT("Read uncompressed size: %u", readUncompressedSize);

    /* Check 'Compression Method and Flags' byte
       and 'Flag' byte of RFC 1950 */
    rc = checkZlibFlags(pkt);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    /* Allocate required memory */
    pUncompressedData = (char*)sxe_malloc(readUncompressedSize + 16);
    if (NULL == pUncompressedData)
    {
        PLOG_PKT("Failed to allocate "
                 "uncompressed recipe data buffer");
        return SXM_E_NOMEM;
    }

    /* Uncompress data */
    actualUncompressedSize = sxm_deflate(pkt,
                                         (byte*)pUncompressedData,
                                         readUncompressedSize);
    if (actualUncompressedSize <= 0)
    {
        ERROR_PKT_EXT("SXM-1350613", "Reccipe Data Deflate failed");
        rc = SXM_E_ERROR;
    }
    else if (readUncompressedSize != (uint)actualUncompressedSize)
    {
        ERROR_PKT_EXT("SXM-1350613",
                      "Recipe readUncompressedSize (%u) !="
                      " actualUncompressedSize (%d)",
                      readUncompressedSize,
                      actualUncompressedSize);
        rc = SXM_E_CORRUPT;
    }
    else
    {
        pUncompressedData[actualUncompressedSize] = '\0';

        DUMP_PKT("Uncompressed RECIPE %u:\n%s",
                 pRecipe->recipeId, pUncompressedData);

        /* Parse and save recipe rows */
        rc = saveRecipeData(pUncompressedData,
                            (uint)actualUncompressedSize,
                            recipeType, pRecipe);
    }

    /* Delete temporary data */
    sxe_free(pUncompressedData);

    return rc;
}

/***************************************************************************//**
 *
 * The function reads and saves recipe data.
 *
 * \param[in] pkt pointer to the SXMBitBuff structure
 * \param[in,out] pIndex pointer to the IvsmInfoIndex structure
 * \param[in] recipeType either IVSM_RECIPE_TYPE_FTA or IVSM_RECIPE_TYPE_MAIN
 * \param[out] pRecipe pointer to IvsmRecipe structure
 *
 * \retval SXM_E_OK        Success
 * \retval SXM_E_ERROR     Failed to read content in recipe
 * \retval SXM_E_CORRUPT   Invalid value encountered
 * \retval SXM_E_NOMEM     Memory allocation failed
 *
 ******************************************************************************/
static SXMResultCode extractRecipe(SXMBitBuff *pkt,
                                   IvsmInfoIndex *pIndex,
                                   byte recipeType,
                                   IvsmRecipe *pRecipe)
{
    SXMResultCode rc = readRecipe(pkt, recipeType, pRecipe);
    byte recipeUpdateMask = SXM_IVSM_UPDATE_TYPE_NONE;

    if (SXM_E_OK != rc)
    {
        ERROR_PKT_EXT("SXM-1350613",
                  "%s Recipe %u reading failed (%s). Reset recipe",
                  IVSM_RECIPE_TYPE_MAIN == recipeType ? "Main" : "FTA",
                  pRecipe->recipeId, sxm_sdk_format_result(rc));
        resetRecipe(pRecipe, pRecipe->recipeId);
    }

    if (IVSM_RECIPE_TYPE_MAIN == recipeType)
    {
        /* (SX-9845-0376 - 6.5 - 2)
           Main Recipe is changed, reset all flags except FTA flag */
        DEBUG_PKT("Reset all campaign flags except FTA flag");
        pIndex->campaignFlags &= SXM_IVSM_FLAG_FTA;

        /* Save update type */
        recipeUpdateMask |= SXM_IVSM_UPDATE_TYPE_MAIN_RECIPE;
    }
    else if (IVSM_RECIPE_TYPE_FTA == recipeType)
    {
        /* (SX-9845-0376 - 6.5 - 2)
           FTA Recipe ID is changed, reset FTA flag */
        DEBUG_PKT("Reset FTA campaign flag");
        pIndex->campaignFlags =
            (ushort)(pIndex->campaignFlags & (~SXM_IVSM_FLAG_FTA));

        /* Save update type */
        recipeUpdateMask |= SXM_IVSM_UPDATE_TYPE_FTA_RECIPE;
    }
    else
    {
        /* This must never happen (means upper level data corruption). */
        PLOG_UTL("LOGIC ERROR: Unexpected recipeType: %u", recipeType);
        return SXM_E_ERROR;
    }

    /* Reset currentMsgUid if required */
    if (recipeType ==
        IVSM_MSG_UID_TO_RECIPE_TYPE(pIndex->currentMsgUid))
    {
        if (0 != pIndex->currentMsgUid)
        {
            EVENT_PKT("Message became unavailable: UID %u "
                      "(Recipe Type: %u, Counter: %u, Row: %u, MsgId: %u, AckType: %d)",
                      pIndex->currentMsgUid,
                      IVSM_MSG_UID_TO_RECIPE_TYPE(pIndex->currentMsgUid),
                      IVSM_MSG_UID_TO_COUNTER(pIndex->currentMsgUid),
                      IVSM_MSG_UID_TO_ROW_IDX(pIndex->currentMsgUid),
                      SXM_IVSM_UID_TO_MSG_ID(pIndex->currentMsgUid),
                      IVSM_MSG_UID_TO_ACK_TYPE(pIndex->currentMsgUid));

            pIndex->currentMsgUid = 0;
            service->actualUpdateMask |= SXM_IVSM_UPDATE_TYPE_MESSAGE;
        }
    }

    if (SXM_E_OK == rc)
    {
        ++pRecipe->recipeCounter;

        /* (Re)start Audio Clips collection */
        restartAudioClipsCollection(recipeType);

        /* Start new recipe processing.
           NOTE: Current IVSM Message available for extraction
           shall be updated on the next service start
           with newStart flag set to TRUE. */
        continueSavedRecipeProcessing(FALSE);

        /* Set update flag */
        service->actualUpdateMask |= recipeUpdateMask;
    }

    return rc;
}

/***************************************************************************//**
 *
 * The function parses Recipes carousel (CARID 1) data.
 *
 * \param[in] pkt pointer to the SXMBitBuff structure
 *
 ******************************************************************************/
static void processRecipeCarousel(SXMBitBuff *pkt)
{
    ushort recipeId;
    uint signature;
    IvsmInfoIndex *pIndex = &service->pCycleData->uIndex.index[0];
    byte recipeType = IVSM_RECIPE_TYPE_UNDEFINED;
    IvsmRecipe *pRecipe = NULL;
    int rc = SXM_E_OK;

    /* Read RECIPE_ID */
    NEXT_TO(ushort, recipeId, IVSM_RECIPE_ID_BITLEN);
    if (0 != pkt->err)
    {
        ERROR_PKT_EXT("SXM-1330975", "Failed to read RECIPE_ID");
        return;
    }

    /* Read SIGNATURE */
    NEXT(signature, IVSM_SIGNATURE_BITLEN);
    if (0 != pkt->err)
    {
        ERROR_PKT_EXT("SXM-1330976",
                      "Failed to read RECIPE SIGNATURE"
                      " for recipe %u", recipeId);
        return;
    }

    if (0 == signature)
    {
        WARN_PKT("RECIPE SIGNATURE = 0 (Recipe ID: %u)", recipeId);
    }

    SXM_IVSM_LOG_RECIPE_AU(signature, recipeId);

    /* Check if this is Main recipe */
    if (recipeId == pIndex->mainRecipe.recipeId)
    {
        DEBUG_PKT("Main Recipe ID (%u) matches", recipeId);
        recipeType = IVSM_RECIPE_TYPE_MAIN;
        pRecipe = &pIndex->mainRecipe;
    }
    /* Check if this is FTA recipe */
    else if ((0 != recipeId) &&
             (recipeId == pIndex->ftaRecipe.recipeId))
    {
        DEBUG_PKT("FTA Recipe ID (%u) matches", recipeId);
        recipeType = IVSM_RECIPE_TYPE_FTA;
        pRecipe = &pIndex->ftaRecipe;
    }
    else
    {
        DEBUG_PKT("Recipe ID match not found");
    }

    if (NULL != pRecipe)
    {
        /* Recipe ID match found. Check signature. */
        if (signature == pRecipe->signature)
        {
            DEBUG_PKT("RECIPE %u is already saved (same signature: %u)", recipeId, signature);
        }
        else
        {
            pRecipe->signature = signature;

            rc = extractRecipe(pkt, pIndex, recipeType, pRecipe);
            if (SXM_E_OK != rc)
            {
                pRecipe->signature = IVSM_SIGNATURE_INVALID;

                ERROR_PKT_EXT("SXM-1350613",
                              "RECIPE PROCESSING FAILED: (recipeId: %u, signature: %u)",
                              recipeId, signature);
            }
            else
            {
                SXM_IVSM_LOG_RECIPE_DATA_COMPLETE(recipeId, recipeType, signature);
            }
        }
    }

    return;
}

/***************************************************************************//**
 *
 * The function reads and verifies audio clip format
 * (SX-9845-0376 - 7.2 Access Unit Payload).
 *
 * \param[in] pkt pointer to the SXMBitBuff structure
 * \param[in] maxDataSize maximum allowed clip data size
 * \param[out] pProps pointer to the SXMIVSMAudioProps structure
 *
 * \reval SXM_E_OK      Success
 * \retval SXM_E_ERROR  Encountered reading error
 * \reval SXM_E_CORRUPT Audio Clip File or Size is not correct
 *
 ******************************************************************************/
static SXMResultCode readAudioClipFormat(SXMBitBuff *pkt,
                                         uint maxDataSize,
                                         SXMIVSMAudioProps *pProps)
{
    ushort numHeaderBytes;
    byte encoderType;
    byte bitrate;
    ushort numDataBytes;

    /* Read Number of Header Bytes */
    NEXT_TO(ushort, numHeaderBytes,
            IVSM_AUDIO_HEADER_BYTES_BITLEN);
    /* Read Encoder */
    NEXT_TO(byte, encoderType,
            IVSM_AUDIO_ENCODER_TYPE_BITLEN);
    /* Read Bitrate */
    NEXT_TO(byte, bitrate,
            IVSM_AUDIO_BIT_RATE_BITLEN);
    /* Read Number of Audio Bytes */
    NEXT_TO(ushort, numDataBytes,
            IVSM_AUDIO_NUM_AUDIO_BYTES_BITLEN);
    /* Skip Additional Header */
    SKIP((uint)((numHeaderBytes - IVSM_AUDIO_HEADER_SIZE_BYTES) * SXM_ARCH_BITS_IN_BYTE));

    if (0 != pkt->err)
    {
        ERROR_PKT_EXT("SXM-1350614", "Failed to read Audio Clip Data Header");
        return SXM_E_ERROR;
    }

    if (0 == numDataBytes)
    {
        ERROR_PKT_EXT("SXM-1330946", "Number of Audio Bytes = 0");
        return SXM_E_ERROR;
    }

    DEBUG_PKT("Number of Audio Bytes: %u", numDataBytes);

    /* Check read size */
    if (numDataBytes > maxDataSize)
    {
        ERROR_PKT_EXT("SXM-1330946",
                  "Audio Clip size (%u)"
                  " is greater than max size (%u)",
                  numDataBytes, maxDataSize);
        return SXM_E_CORRUPT;
    }

    /* Check actual buffer size */
    if ((uint)(pkt->e - pkt->b) != numDataBytes)
    {
        ERROR_PKT_EXT("SXM-1330949",
                  "Insufficient actual data size: %u != %u",
                  (uint)(pkt->e - pkt->b), numDataBytes);
        return SXM_E_CORRUPT;
    }

    if (IVSM_AUDIO_SUPPORTED_ENCODER_TYPE != encoderType)
    {
        ERROR_PKT_EXT("SXM-1330942",
            "Unsupported encoder type: %u vs supported %u",
            encoderType, IVSM_AUDIO_SUPPORTED_ENCODER_TYPE);
        return SXM_E_CORRUPT;
    }

    /* Update clip properties */
#if (SXM_USE_GEN8)
    pProps->encoderType = SXI8_ALERT_ENCODER_HAWAII;
#else
    pProps->encoderType = encoderType;
#endif
    pProps->bitrate = bitrate;
    pProps->numDataBytes = numDataBytes;

    /* Update status */
    pProps->status = SXM_IVSM_CLIP_STATUS_COLLECTED;

    return SXM_E_OK;
}

/***************************************************************************//**
 *
 * The function parses Audio Clips carousel (CARID 2) data.
 *
 * \param[in] pkt pointer to the SXMBitBuff structure
 *
 ******************************************************************************/
static void processAudioClipCarousel(SXMBitBuff *pkt)
{
    uint signature;
    ushort clipId;
    SXMResultCode rc = SXM_E_NOENT;

    IvsmClipsCollection *pClipsCollection =
        &service->pCycleData->uIndex.index[0].clipsCollection;

    /* Read SIGNATURE, AUDIO_CLIP_ID and PAD */
    NEXT(signature, IVSM_SIGNATURE_BITLEN);
    NEXT_TO(ushort, clipId, IVSM_AUDIO_CLIP_ID_BITLEN);
    SKIP(IVSM_AUDIO_PAD_BITLEN);

    if (0 != pkt->err)
    {
        ERROR_PKT_EXT("SXM-1330937", "Failed to read SIGNATURE or AUDIO_CLIP_ID");
        return;
    }

    if (0 == signature)
    {
        WARN_PKT("AUDIO CLIP SIGNATURE = 0 (AUDIO_CLIP_ID: %u)", clipId);
    }

    SXM_IVSM_LOG_CLIP_AU(signature, clipId);

    /* Check if this is Audio Logo */
    if (IVSM_AUDIO_LOGO_DEFAULT_ID == clipId)
    {
        if ((SXM_IVSM_CLIP_STATUS_COLLECTED ==
             pClipsCollection->logo.props.status) &&
            (signature == pClipsCollection->logo.signature))
        {
            DEBUG_PKT("Audio Logo is already saved "
                      "(same signature: %u)", signature);
            rc = SXM_E_OK;
        }
        else
        {
            rc = readAudioClipFormat(pkt,
                                     SXM_IVSM_AUDIO_LOGO_SIZE_MAX,
                                     &pClipsCollection->logo.props);
            if (SXM_E_OK == rc)
            {
                /* Read Audio Logo data */
                memcpy(pClipsCollection->logo.data, pkt->b,
                       pClipsCollection->logo.props.numDataBytes);

                /* Save signature */
                pClipsCollection->logo.signature = signature;

                EVENT_PKT("SAVED AUDIO LOGO (CLIP ID: 0, SIGNATURE: %u)", signature);

                /* Set update flag */
                service->actualUpdateMask |=
                    SXM_IVSM_UPDATE_TYPE_AUDIO_CLIP;
            }
        }
    }
    else
    {
        ushort clipSlotIdx;
        IvsmAudioClipEntry *pClip;

        /* Check the list of Audio Clips */
        for (clipSlotIdx = 0;
             clipSlotIdx < pClipsCollection->numClips;
             clipSlotIdx++)
        {
            pClip = &pClipsCollection->clips[clipSlotIdx];

            if ((clipId == pClip->clipId) &&
                (SXM_IVSM_CLIP_STATUS_EMPTY != pClip->props.status))
            {
                /* Clip ID match found. Check status and signature. */
                if ((signature == pClip->signature) &&
                    (SXM_IVSM_CLIP_STATUS_COLLECTED == pClip->props.status))
                {
                    DEBUG_PKT("Clip %u is already saved "
                              "(same signature: %u)", clipId, signature);
                    rc = SXM_E_OK;
                }
                else
                {
                    rc = readAudioClipFormat(pkt,
                                             SXM_IVSM_AUDIO_CLIP_SIZE_MAX,
                                             &pClip->props);
                    if (SXM_E_OK == rc)
                    {
                        /* Read Audio Clip data */
                        memcpy(pClip->data, pkt->b,
                               pClip->props.numDataBytes);

                        /* Save signature */
                        pClip->signature = signature;

                        EVENT_PKT("SAVED CLIP (ID: %u, SIGNATURE: %u, "
                                  "Recipe Type: %u, Event: %c, Epoch: %u)",
                                  clipId, signature, pClip->recipeType,
                                  pClip->eventType, pClip->startEpoch);

                        /* Set update flag */
                        service->actualUpdateMask |=
                            SXM_IVSM_UPDATE_TYPE_AUDIO_CLIP;
                    }
                }

                break;
            }
        }
    }

    if (SXM_E_OK != rc)
    {
        if (SXM_E_NOENT == rc)
        {
            DEBUG_PKT("Clip %u is not in the list", clipId);
        }
        else
        {
            ERROR_PKT_EXT("SXM-1350614",
                "CLIP PROCESSING FAILED: "
                "signature: %u, clipId: %u", signature, clipId);
        }
    }
    else
    {
        SXM_IVSM_LOG_CLIP_DATA_COMPLETE(clipId, signature);
    }

    return;
}

/***************************************************************************//**
 *
 * The function skips spaces (' ' only) and inserts '\0' for spaces encountered.
 *
 * \param[in,out] ppData pointer to pointer to data buffer
 * \param[in,out] pDataSize data buffer size
 *
 * \retval SXM_E_OK     Config line is processed successfully
 * \retval SXM_E_NOENT  End of input buffer encountered
 *
 ******************************************************************************/
static SXMResultCode skipSpaces(char **ppData, uint *pDataSize)
{
    while ((*pDataSize > 0) && (**ppData == ' '))
    {
        **ppData = '\0';
        *ppData += 1;
        *pDataSize -= 1;
    }

    if (0 == *pDataSize)
    {
        return SXM_E_NOENT;
    }

    return SXM_E_OK;
}

/***************************************************************************//**
 *
 * The function skips all characters until '\n' is encautered and replaces all
 * skipped characters (including '\n') with'\0'.
 *
 * \param[in,out] ppData ointer to pointer to data buffer
 * \param[in,out] pDataSize data buffer size
 *
 * \retval SXM_E_OK     Config line is processed successfully
 * \retval SXM_E_NOENT  End of input buffer encountered
 *
 ******************************************************************************/
static SXMResultCode skipConfigLine(char **ppData, uint *pDataSize)
{
    while (0 != *pDataSize)
    {
        if ('\n' == **ppData)
        {
            **ppData = '\0';
            *ppData += 1;
            *pDataSize -= 1;

            break;
        }

        **ppData = '\0';
        *ppData += 1;
        *pDataSize -= 1;
    }

    if (0 == *pDataSize)
    {
        return SXM_E_NOENT;
    }

    return SXM_E_OK;
}

/***************************************************************************//**
 *
 * The function compares two strings and will return TRUE if they
 * are the same.
 *
 * \param[in] readName param name read from configuration data payload
 * \param[in] lowerCaseName predefined lower case param name to compare
 *
 * \return Returns TRUE if the strings match, otherwise FALSE
 *
 ******************************************************************************/
static BOOL compareParamName(char *readName, char *lowerCaseName)
{
    while (*lowerCaseName == tolower(*readName))
    {
        if ('\0' == *readName)
        {
            return TRUE;
        }

        readName++;
        lowerCaseName++;
    }

    return FALSE;
}

/***************************************************************************//**
 *
 * The function converts a string to Integer
 *
 * \param[in] pValue string to convert
 * \param[out] pRet pointer to an interger which is filled in by the call
 * \param[in] min minimum allowed value
 * \param[in] max maximum allowed value
 *
 * \retval SXM_E_OK          String converted successfully
 * \retval SXM_E_CORRUPT     Not able to convert integer
 * \retval SXM_E_UNSUPPORTED Value is outside the limit bounds
 *
 ******************************************************************************/
static SXMResultCode strToInt(const char *pValue, int *pRet, int min, int max)
{
    if (isspace(pValue[0]))
    {
        return SXM_E_CORRUPT;
    }
    else
    {
        char *pEndPtr;
        long int lVal;

        errno = 0;
        lVal = strtol(pValue, &pEndPtr, 0);

        if ((pEndPtr == pValue) || (pEndPtr[0] != '\0') ||
            (((lVal == LONG_MIN) || (lVal == LONG_MAX)) && (errno == ERANGE)))
        {
            ERROR_PKT_EXT("SXM-1333601", "Cannot convert to int: %s", pValue);
            return SXM_E_CORRUPT;
        }
        else if ((lVal > max) || (lVal < min))
        {
            ERROR_PKT_EXT("SXM-1333601",
                 "Value (%s) is out of range (%d ... %d)",
                 pValue, min, max);
            return SXM_E_UNSUPPORTED;
        }
        else
        {
            *pRet = (int)lVal;
        }
    }

    return SXM_E_OK;
}

/***************************************************************************//**
 *
 * The function converts a string to short integer.
 *
 * \param[in] pValue string to convert
 * \param[out] pRet pointer to a short interger which is filled in by the call
 * \param[in] min minimum allowed value
 * \param[in] max maximum allowed value
 *
 * \retval SXM_E_OK       String converted successfully
 * \retval SXM_E_CORRUPT  Not able to convert integer or integer is outside the
 *                        limit bounds
 *
 ******************************************************************************/
static SXMResultCode strToShort(const char *pValue,
                                short *pRet,
                                short min,
                                short max)
{
    int intVal;
    SXMResultCode rc = strToInt(pValue, &intVal, min, max);

    if (SXM_E_OK == rc)
    {
        *pRet = (short)intVal;
    }

    return rc;
}

/***************************************************************************//**
 *
 * The function copyString copies string from source to destination
 * with the check of destination buffer size.
 *
 * \param[in] pSrc source string to copy FROM
 * \param[in] pDst destination string to copy to
 * \param[in] dstSize destination bubber size
 *
 * \retval SXM_E_OK    String copied successfully
 * \retval SXM_E_INVAL Insufficient destination buffer size
 *
 ******************************************************************************/
static SXMResultCode copyString(const char *pSrc, char *pDst, uint dstSize)
{
    size_t srcSize = strlen(pSrc) + 1;

    if (srcSize > dstSize)
    {
        ERROR_PKT_EXT("SXM-1333601",
            "String: '%s'. Max size exceeded (%u > %u)",
            pSrc, srcSize, dstSize);
        return SXM_E_INVAL;
    }

    memcpy(pDst, pSrc, srcSize);

    return SXM_E_OK;
}

/***************************************************************************//**
 *
 * The function copies string from source to destination
 * with the check of destination buffer size.
 *
 * \param[in] pSrc source string to copy FROM
 * \param[in] pDst destination string to copy to
 * \param[in] dstSize destination bubber size
 *
 * \retval SXM_E_OK      String copied successfully
 * \retval SXM_E_CORRUPT Insufficient destination buffer size
 *
 ******************************************************************************/
static SXMResultCode saveConfigString(const char *pSrc,
                                      char *pDst, uint dstSize)
{
    SXMResultCode rc = copyString(pSrc, pDst, dstSize);

    if (SXM_E_INVAL == rc)
    {
        rc = SXM_E_CORRUPT;
    }

    return rc;
}

/***************************************************************************//**
 *
 * The function saves read configuration parameter.
 * Parameter type (integer or text) is determined by parameter name.
 *
 * \param[in] pName configuration parameter name
 * \param[in] pTextValue string representation of parameter's value
 * \param[out] pConfig pointer to the IvsmConfig structure
 *
 * \retval SXM_E_OK          Config Prameter saved successfully
 * \retval SXM_E_CORRUPT     Parameter value is outside the limit bounds
 * \retval SXM_E_UNSUPPORTED Ignored configuration parameter which is not
 *                           supported by the protocol
 *
 ******************************************************************************/
static SXMResultCode saveConfigParam(char *pName,
                                     char *pTextValue,
                                     IvsmConfig *pConfig)
{
    DEBUG_PKT("Saving parameter: %s = %s", pName, pTextValue);

    if (TRUE == compareParamName(pName, IVSM_CFG_PARAM_NAME_REMINDER_DELAY))
    {
        return strToShort(pTextValue,
                          (short*)&pConfig->reminderDelay,
                          0, IVSM_REMINDER_DELAY_DAYS_MAX);
    }

    if (TRUE == compareParamName(pName, IVSM_CFG_PARAM_NAME_DEFAULT_SID))
    {
        return strToShort(pTextValue,
                          (short*)&pConfig->defaultTuneSid,
                          IVSM_TUNE_SID_MIN, IVSM_TUNE_SID_MAX);
    }

    if (TRUE == compareParamName(pName, IVSM_CFG_PARAM_NAME_IP_URL))
    {
        return saveConfigString(pTextValue,
                                pConfig->ipUrl,
                                SXM_IVSM_URL_SIZE_MAX);
    }

    if (TRUE == compareParamName(pName, IVSM_CFG_PARAM_NAME_PAG_URL))
    {
        return saveConfigString(pTextValue,
                                pConfig->pagUrl,
                                SXM_IVSM_URL_SIZE_MAX);
    }

    WARN_PKT_EXT("SXM-1333601", "Ignored unsupported parameter: %s = %s", pName, pTextValue);

    return SXM_E_UNSUPPORTED;
}

/***************************************************************************//**
 *
 * The function parses next line of configuration payload.
 *
 * \param[in] ppData input data buffer pointer
 * \param[in] pDataSize input buffer size
 * \param[out] pConfig pointer to the IvsmConfig structure
 *
 * \return negative value - if error in processing next line
 *         positive value - if the line is processed successfully
 *         0 - if end of input buffer encountered
 *
 * \retval SXM_E_OK          Config line is processed successfully
 * \retval SXM_E_NOENT       There are no more entries to read
 * \retval SXM_E_CORRUPT     Unexpected end of data
 *                           or parameter value is outside the limit bounds
 * \retval SXM_E_UNSUPPORTED Ignored configuration parameter which is not
 *                           supported by the protocol
 *
 ******************************************************************************/
static SXMResultCode processNextConfigLine(char **ppData,
                                           uint *pDataSize,
                                           IvsmConfig *pConfig)
{
    char *pName;
    char *pValue;

    if (0 == *pDataSize)
    {
        return SXM_E_NOENT;
    }

    /* Skip empty or commented line */
    if (('\n' == **ppData) ||
        (IVSM_CFG_COMMENT_QUALIFIER == **ppData))
    {
        /* Skip the rest of the line */
        DEBUG_PKT("Skipped commented or empty line");
        return skipConfigLine(ppData, pDataSize);
    }

    /* Read param name */
    pName = *ppData;
    while (IVSM_CFG_SEPARATOR != **ppData)
    {
        if (0 != isspace(**ppData))
        {
            ERROR_PKT_EXT("SXM-1366687",
                "Invalid param name format: %s", pName);
            return SXM_E_CORRUPT;
        }

        *ppData += 1;
        *pDataSize -= 1;

        if (0 == *pDataSize)
        {
            ERROR_PKT_EXT("SXM-1366685", "No separator found: %s", pName);
            return SXM_E_CORRUPT;
        }
    }

    /* Replace SEPARATOR with '\0' */
    **ppData = '\0';
    *ppData += 1;
    *pDataSize -= 1;

    if ('\0' == *pName)
    {
        ERROR_PKT_EXT("SXM-1366687", "Param name is empty");
        return SXM_E_CORRUPT;
    }

    /* Skip spaces between separator and param value */
    if (SXM_E_OK != skipSpaces(ppData, pDataSize))
    {
        ERROR_PKT_EXT("SXM-1366685", "No parameter value found");
        return SXM_E_CORRUPT;
    }

    /* Read param value */
    pValue = *ppData;
    while (('\n' != **ppData) && (*pDataSize > 0))
    {
        *ppData += 1;
        *pDataSize -= 1;
    }

    /* Skip the rest of the line */
    skipConfigLine(ppData, pDataSize);

    return saveConfigParam(pName, pValue, pConfig);
}

/***************************************************************************//**
 *
 * The function processes uncompressed configuration payload.
 *
 * \param[in] ppData input data buffer pointer
 * \param[in] pDataSize input buffer size
 * \param[out] pConfig pointer to the IvsmConfig structure
 * \param[out] pNumSavedParams pointer to an unsigned integer which is filled in
 *                             with the number of saved parameters
 *
 * \retval SXM_E_OK          Config line is processed successfully
 * \retval SXM_E_NOENT       No config parameters are saved
 * \retval SXM_E_CORRUPT     Unexpected end of data
 *                           or parameter value is outside the limit bounds
 *
 ******************************************************************************/
static SXMResultCode saveConfigData(char *pData,
                                    uint dataSize,
                                    IvsmConfig *pConfig,
                                    uint *pNumSavedParams)
{
    SXMResultCode rc = SXM_E_OK;

    *pNumSavedParams = 0U;

    do
    {
        rc = processNextConfigLine(&pData, &dataSize, pConfig);
        if (SXM_E_OK == rc)
        {
            (*pNumSavedParams)++;
        }

    } while ((SXM_E_OK == rc) || (SXM_E_UNSUPPORTED == rc));

    if (SXM_E_NOENT == rc)
    {
        /* Normal case meaning no more data to read */
        rc = SXM_E_OK;
    }

    return rc;
}

/***************************************************************************//**
 *
 * The function parses Configuration carousel (CARID 3) data.
 *
 * \param[in] pkt pointer to the SXMBitBuff structure
 *
 ******************************************************************************/
static void processConfigurationCarousel(SXMBitBuff *pkt)
{
    uint signature;
    IvsmConfig *pConfig = &service->pCycleData->uIndex.index[0].config;

    /* Read and check SIGNATURE */
    NEXT(signature, IVSM_SIGNATURE_BITLEN);
    /* Skip padding bits */
    SKIP(IVSM_CFG_PAD_BITLEN);
    if (0 != pkt->err)
    {
        ERROR_PKT_EXT("SXM-1330965", "Failed to read CONFIG SIGNATURE");
        return;
    }

    if (0 == signature)
    {
        WARN_PKT("CONFIG SIGNATURE = 0");
    }

    SXM_IVSM_LOG_CONFIG_AU(signature);

    if (signature == pConfig->signature)
    {
        DEBUG_PKT("Ignored CONIFG AU (same signature)");
    }
    else
    {
        uint readUncompressedSize = 0;
        int actualUncompressedSize = 0;
        char *pUncompressedData = NULL;

        readUncompressedSize = getUncompressedSize(pkt);

        if ((0 == readUncompressedSize) ||
            (readUncompressedSize > IVSM_CONFIG_FILE_SIZE_MAX))
        {
            ERROR_PKT_EXT("SXM-1333615",
                    "Invalid Config uncompressed size: %u"
                    " (signature: %u)",
                    readUncompressedSize, signature);
            return;
        }

        DEBUG_PKT("Read uncompressed size: %u", readUncompressedSize);

        /* Check 'Compression Method and Flags' byte
           and 'Flag' byte of RFC 1950 */
        if (SXM_E_OK != checkZlibFlags(pkt))
        {
            return;
        }

        /* Allocate required memory */
        pUncompressedData = (char*)sxe_malloc(readUncompressedSize + 16);
        if (NULL == pUncompressedData)
        {
            PLOG_PKT("Failed to allocate "
                     "uncompressed config data buffer");
            return;
        }

        /* Uncompress data */
        actualUncompressedSize = sxm_deflate(pkt,
                                             (byte*)pUncompressedData,
                                             readUncompressedSize);
        if (actualUncompressedSize > 0)
        {
            if ((int)readUncompressedSize == actualUncompressedSize)
            {
                int rc;
                uint numSavedParams = 0;

                pUncompressedData[actualUncompressedSize] = '\0';

                DUMP_PKT("Uncompressed CONFIG:\n%s", pUncompressedData);

                /* Parse and save data */
                rc = saveConfigData(pUncompressedData,
                                    (uint)actualUncompressedSize,
                                    pConfig,
                                    &numSavedParams);
                if (SXM_E_OK == rc)
                {
                    /* Save signature */
                    pConfig->signature = signature;

                    SXM_IVSM_LOG_CONFIG_DATA_COMPLETE(signature);
                }
                else
                {
                    ERROR_PKT_EXT("SXM-1333601",
                              "FAILED TO PROCESS CONFIG "
                              "(signature: %u)", signature);
                }

                if (0 != numSavedParams)
                {
                    /* Set update flag */
                    service->actualUpdateMask |= SXM_IVSM_UPDATE_TYPE_CONFIG;
                }
            }
            else
            {
                ERROR_PKT_EXT("SXM-1333598", "Config readUncompressedSize (%u)"
                          " != actualUncompressedSize (%d) (signature: %u)",
                          readUncompressedSize, actualUncompressedSize,
                          signature);
            }
        }
        else
        {
            ERROR_PKT_EXT("SXM-1333598", "Config Deflate failed (signature: %u)", signature);
        }

        /* Delete temporary data */
        sxe_free(pUncompressedData);
    }

    return;
}

/***************************************************************************//**
 *
 * The function returns either the main or fta recipe
 * based on the type requested.
 *
 * \param[in] recipeType either IVSM_RECIPE_TYPE_FTA or IVSM_RECIPE_TYPE_MAIN
 *
 * \return pointer to IvsmRecipe structure
 *
 ******************************************************************************/
static IvsmRecipe * getRecipeByType(byte recipeType)
{
    IvsmInfoIndex *pIndex = &service->pCycleData->uIndex.index[0];

    if (IVSM_RECIPE_TYPE_MAIN == recipeType)
    {
        return &pIndex->mainRecipe;
    }
    else if (IVSM_RECIPE_TYPE_FTA == recipeType)
    {
        return  &pIndex->ftaRecipe;
    }
    else
    {
        ERROR_EXT("Unspecified Recipe Type: %u", recipeType);
    }

    return NULL;
}

/***************************************************************************//**
 *
 * The function returns a row of a recipe IvsmRecipe
 * based  on the row index specified by rowIdx.
 *
 * \param[in] pRecipe pointer to IvsmRecipe structure
 * \param[in] rowIdx row index for the given recipe
 *
 * \return Valid pointer to IvsmRecipeRow structure indexed by the rowIdx value,
 *         otherwise NULL if the rowIdx is larger than the numRows in the recipe
 *
 ******************************************************************************/
static const IvsmRecipeRow * getRecipeRowByIdx(const IvsmRecipe *pRecipe,
                                               byte rowIdx)
{
    if (rowIdx < pRecipe->numRows)
    {
        return &pRecipe->rows[rowIdx];
    }
    else
    {
        ERROR_EXT("Row index (%u) is out of range (0 - %u)",
                  rowIdx, pRecipe->numRows - 1);
    }

    return NULL;
}

/***************************************************************************//**
 *
 * The function extracts IVSM message information from the recipe row
 * based on specified display type.
 *
 * \param[in] pRow pointer to IvsmRecipeRow structure
 * \param[in] type IVSM message display type
 * \param[in] recipeId recipe ID
 * \param[in] msgUid message UID
 * \param[out] pRetMsg pointer to SXMIVSMMessage structure which is filled in
 *                     by the call
 *
 * \retval SXM_E_OK    Message extracted successfully
 * \retval SXM_E_NOENT No entry found
 * \retval SXM_E_INVAL Invalid message type
 *
 ******************************************************************************/
static SXMResultCode extractMessage(const IvsmRecipeRow *pRow,
                                    SXMIVSMMessageDisplayType type,
                                    ushort recipeId,
                                    uint msgUid,
                                    SXMIVSMMessage *pRetMsg)
{
    /* Copy texts and audio clip id depending on display type */
    if (SXM_IVSM_DISP_TYPE_ONE_TOUCH == type)
    {
        /* If the phone is empty, SN message can be extracted only */
        if ('\0' == pRow->phone[0])
        {
            return SXM_E_NOENT;
        }

        if (NULL == pRetMsg)
        {
            /* This is just a message availability check
               and the message is available. */
            return SXM_E_OK;
        }

        strncpy(pRetMsg->phone, pRow->phone, SXM_IVSM_PHONE_SIZE_MAX - 1);
        pRetMsg->phone[SXM_IVSM_PHONE_SIZE_MAX - 1] = '\0';

        strncpy(pRetMsg->textShort, pRow->otTextShort,
                SXM_IVSM_SHORT_TEXT_SIZE_MAX - 1);
        pRetMsg->textShort[SXM_IVSM_SHORT_TEXT_SIZE_MAX - 1] = '\0';

        strncpy(pRetMsg->textLong, pRow->otTextLong,
                SXM_IVSM_LONG_TEXT_SIZE_MAX - 1);
        pRetMsg->textLong[SXM_IVSM_LONG_TEXT_SIZE_MAX - 1] = '\0';
    }
    else if (SXM_IVSM_DISP_TYPE_SUBS_NOTIFICATION == type)
    {
        if (NULL == pRetMsg)
        {
            /* This is just a message availability check
               and the message is available. */
            return SXM_E_OK;
        }

        pRetMsg->phone[0] = '\0'; /* Not applicable for SN message */
        strncpy(pRetMsg->textShort, pRow->snTextShort,
                SXM_IVSM_SHORT_TEXT_SIZE_MAX - 1);
        pRetMsg->textShort[SXM_IVSM_SHORT_TEXT_SIZE_MAX - 1] = '\0';

        strncpy(pRetMsg->textLong, pRow->snTextLong,
                SXM_IVSM_LONG_TEXT_SIZE_MAX - 1);
        pRetMsg->textLong[SXM_IVSM_LONG_TEXT_SIZE_MAX - 1] = '\0';
    }
    else
    {
        ERROR_EXT("Invalid MessageDisplayType: %d", type);
        return SXM_E_INVAL;
    }

    /* 'DO' message has no dates specified */
    if (IVSM_TRIG_VAL_DO == pRow->trigger)
    {
        pRetMsg->endTime = 0;
    }
    else
    {
        pRetMsg->endTime = sxm_time_epoch_to_time(pRow->endDate);
    }

    /* Copy general fields */
    pRetMsg->seqNum = pRow->seqNum;
    pRetMsg->msgType = pRow->mType;
    pRetMsg->tuneSid = pRow->tuneSid;
    pRetMsg->recipeId = recipeId;
    pRetMsg->msgUid = IVSM_MSG_UID_EXTERNAL(msgUid);

    return SXM_E_OK;
}

/***************************************************************************//**
 *
 * The function extracts audio logo data.
 *
 * \param[out] pRetLogo pointer to SXMIVSMAudioLogo structure which is filled in
 *                      by the call
 *
 * \retval SXM_E_OK    Logo extracted successfully
 * \retval SXM_E_NOENT No entry found
 *
 ******************************************************************************/
static SXMResultCode extractLogo(SXMIVSMAudioLogo *pRetLogo)
{
    const IvsmAudioLogoEntry *pLogoEntry = getLogoEntry();

    if (NULL != pLogoEntry)
    {
        if (NULL != pRetLogo)
        {
            /* Copy props first */
            pRetLogo->props = pLogoEntry->props;

            /* Copy data if collected */
            if (pLogoEntry->props.status ==
                SXM_IVSM_CLIP_STATUS_COLLECTED)
            {
                /* Copy data */
                memcpy(pRetLogo->data,
                       pLogoEntry->data,
                       pLogoEntry->props.numDataBytes);
            }
            else if (pLogoEntry->props.status ==
                     SXM_IVSM_CLIP_STATUS_EMPTY)
            {
                /* Logo is always assigned,
                   so return PENDING when it is not yet received. */
                pRetLogo->props.status = SXM_IVSM_CLIP_STATUS_PENDING;
            }
        }

        return SXM_E_OK;
    }

    if (NULL != pRetLogo)
    {
        pRetLogo->props.status = SXM_IVSM_CLIP_STATUS_EMPTY;
    }

    return SXM_E_NOENT;
}

/***************************************************************************//**
 *
 * The function extracts audio clip data from the recipe row
 * based on specified display type.
 *
 * \param[in] pRow pointer to IvsmRecipeRow structure
 * \param[in] type IVSM message display type
 * \param[out] pRetClip pointer to SXMIVSMAudioClip structure which is filled
 *                      by the call
 *
 * \retval SXM_E_OK    Clip extracted successfully
 * \retval SXM_E_NOENT No entry found
 *
 ******************************************************************************/
static SXMResultCode extractClip(const IvsmRecipeRow *pRow,
                                 SXMIVSMMessageDisplayType type,
                                 SXMIVSMAudioClip *pRetClip)
{
    ushort clipId;
    const IvsmAudioClipEntry *pClipEntry;

    if (SXM_IVSM_DISP_TYPE_ONE_TOUCH == type)
    {
        clipId = pRow->otClipId;
    }
    else
    {
        clipId = pRow->snClipId;
    }

    if ((IVSM_AUDIO_LOGO_DEFAULT_ID != clipId) &&
        (NULL != (pClipEntry = getClipEntry(clipId))))
    {
        if (NULL != pRetClip)
        {
            /* Copy props first */
            pRetClip->props = pClipEntry->props;

            /* Copy data if collected */
            if (pClipEntry->props.status ==
                SXM_IVSM_CLIP_STATUS_COLLECTED)
            {
                memcpy(pRetClip->data,
                       pClipEntry->data,
                       pClipEntry->props.numDataBytes);
            }
        }

        return SXM_E_OK;
    }

    if (NULL != pRetClip)
    {
        pRetClip->props.status = SXM_IVSM_CLIP_STATUS_EMPTY;
    }

    return SXM_E_NOENT;
}

/******************************************************************************
 *                                                                            *
 *            Protocol Level                                                  *
 *            ==============                                                  *
 *                                                                            *
 ******************************************************************************/

/***************************************************************************//**
 *
 * The function initializes protocol related resources
 * and reads information from existing cycle file or creates a new cycle file.
 *
 * \param[in] pService pointer to IvsmService structure
 *
 * \retval SXM_E_OK     IVSM service successfully started
 * \retval SXM_E_STATE  IVSM service already started
 * \retval SXM_E_PIPE   Failed to open C-File
 * \retval SXM_E_NOMEM  No memory
 *
 ******************************************************************************/
SXMResultCode sxm_ivsm_protocol_start(IvsmService *pService)
{
    SXMResultCode rc = SXM_E_OK;

    if (NULL != service)
    {
        ERROR_PKT("Protocol already started");
        rc = SXM_E_STATE;
    }
    else
    {
        SXMCFileValidationResult validationResult = SXM_CFILE_INVALID;

        service = pService;

        DEBUG_PKT("pService: %p", pService);

        pService->pCycleFile = sxm_cfile_open_validated(IVSM_SERVICE_NAME,
                                    IVSM_CYCLE_FILE_NAME, sizeof(IvsmCycleData),
                                    (ptr*)&pService->pCycleData, IVSM_SERVICE_NAME,
                                    IVSM_CFILE_SCHEMA_VERSION, &validationResult, (int*)&rc);
        if (NULL != pService->pCycleFile)
        {
            if (SXM_CFILE_FULLY_VALID != validationResult)
            {
                byte clipIdx = 0;
                IvsmInfoIndex *pIndex = &pService->pCycleData->uIndex.index[0];

                memset(pService->pCycleData, 0, sizeof(IvsmCycleData));

                pIndex->config = defaultConfig;
                pIndex->assignment.audioRefDate = IVSM_BASE_EPOCH;
                pIndex->assignment.dataRefDate = IVSM_BASE_EPOCH;

                /* Init internally saved signatures with default values */
                pIndex->config.signature = IVSM_SIGNATURE_INVALID;
                pIndex->ftaRecipe.signature = IVSM_SIGNATURE_INVALID;
                pIndex->mainRecipe.signature = IVSM_SIGNATURE_INVALID;
                pIndex->assignment.hideFlagsSignature = IVSM_SIGNATURE_INVALID;
                pIndex->assignment.ftaAssignmentSignature = IVSM_SIGNATURE_INVALID;
                pIndex->assignment.mainAssignmentSignature = IVSM_SIGNATURE_INVALID;
                pIndex->clipsCollection.logo.signature = IVSM_SIGNATURE_INVALID;
                for (clipIdx = 0; clipIdx < IVSM_NUM_SAVED_AUDIO_CLIPS_MAX; ++clipIdx)
                {
                    pIndex->clipsCollection.clips[clipIdx].signature = IVSM_SIGNATURE_INVALID;
                }

                sxm_cfile_set_format(&pService->pCycleData->sFileRoot,
                        IVSM_SERVICE_NAME, IVSM_CFILE_SCHEMA_VERSION);

                rc = sxm_cfile_add_section(&pService->pCycleData->sFileRoot,
                        IVSM_INDEX_SECTION_OFFSET, CSIZE(IvsmInfoIndex, 1));
                if (SXM_E_OK == rc)
                {
                    /* Cycle file is (re)created and therefore updated */
                    pService->cfile_updated = TRUE;

                    if (SXM_CFILE_NOT_INITIALIZED == validationResult)
                    {
                        DEBUG_PKT("Created CFile");
                    }
                    else
                    {
                        WARN_PKT("Reset CFile");
                    }
                }
                else
                {
                    ERROR_PKT("Failed to add CFile section[%u]:INDEX (%s)",
                        IVSM_INDEX_SECTION_OFFSET, sxm_sdk_format_result(rc));

                    sxe_free(service->pCycleData);
                    service->pCycleData = NULL;

                    sxm_cfile_close(pService->pCycleFile, NULL);
                    pService->pCycleFile = NULL;

                    service = NULL;
                }
            }
        }
        else
        {
            ERROR_PKT("Failed to load CFile (%s)", sxm_sdk_format_result(rc));
            service = NULL;
        }
    }

    return rc;
}

/***************************************************************************//**
 *
 * The function sxm_ivsm_protocol_stop frees protocol related resources.
 *
 ******************************************************************************/
void sxm_ivsm_protocol_stop(void)
{
    if (NULL == service)
    {
        ERROR_PKT("Protocol not started");
        return;
    }

    DEBUG_PKT("");

    if (NULL != service->pCycleData)
    {
        sxm_ivsm_commit(service, NULL);
        sxm_cfile_close(service->pCycleFile, NULL);
        service->pCycleFile = NULL;

        sxe_free(service->pCycleData);
        service->pCycleData = NULL;
    }

    service = NULL;

    return;
}

/***************************************************************************//**
 *
 * The function continues saved recipes processing from the next row to process
 * and notifies the application if currently available IVSM message is updated.
 *
 ******************************************************************************/
void sxm_ivsm_protocol_process_saved_recipe(void)
{
    byte updateMask = 0;
    IVSM_UPDATE_CALLBACK updateCallback = NULL;
    ptr pUpdateArg = 0;

    DEBUG_PKT("");

    LOCK(service->serviceMutex);

    continueSavedRecipeProcessing(service->newStart);

    /* Save callback parameters */
    updateMask = service->actualUpdateMask & service->requestedUpdateMask;
    updateCallback = service->updateCallback;
    pUpdateArg = service->pUpdateArg;
    /* Reset update mask */
    service->actualUpdateMask = SXM_IVSM_UPDATE_TYPE_NONE;

    UNLOCK(service->serviceMutex);

    /* Notify the application if required */
    if ((0 != updateMask) && (NULL != updateCallback))
    {
        DEBUG_PKT("Notify update 0x%X", updateMask);
        updateCallback(pUpdateArg, updateMask);
    }

    return;
}

/***************************************************************************//**
 *
 * Extracts IVSM assignment information
 *
 * \param[out] pRetInfo a pointer to a SXMIVSMAssignmentInfo structure
 *                      which is filled in by the call.
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_NOENT No IVSM assignment has been received yet
 *                     or IVSM ID info is unavailable
 *
 ******************************************************************************/
SXMResultCode sxm_ivsm_protocol_get_assignment(SXMIVSMAssignmentInfo *pRetInfo)
{
    IvsmRadioAssignment *pAssignment =
        &(service->pCycleData->uIndex.index[0].assignment);
    IvsmRecipe *pMainRecipe =
        &(service->pCycleData->uIndex.index[0].mainRecipe);
    IvsmRecipe *pFtaRecipe =
        &(service->pCycleData->uIndex.index[0].ftaRecipe);

    DEBUG_PKT("pRetInfo: %p", pRetInfo);

    if ((0 == pAssignment->assignmentReceiptTime) &&
        (0 == pAssignment->hideFlagsReceiptTime))
    {
        return SXM_E_NOENT;
    }

    LOCK(service->serviceMutex);

    pRetInfo->assignmentReceiptTime = pAssignment->assignmentReceiptTime;

    pRetInfo->mainAssignmentSignature =
        IVSM_SIGNATURE_INVALID == pAssignment->mainAssignmentSignature ?
                        0 : (ushort)pAssignment->mainAssignmentSignature;
    pRetInfo->mainRecipeId = pAssignment->mainRecipeId;
    pRetInfo->mainRecipeSignature =
        IVSM_SIGNATURE_INVALID == pMainRecipe->signature ?
                        0 : (ushort)pMainRecipe->signature;

    pRetInfo->ftaAssignmentSignature =
        IVSM_SIGNATURE_INVALID == pAssignment->ftaAssignmentSignature ?
                        0 : (ushort)pAssignment->ftaAssignmentSignature;
    pRetInfo->ftaRecipeId = pAssignment->ftaRecipeId;
    pRetInfo->ftaRecipeSignature =
        IVSM_SIGNATURE_INVALID == pFtaRecipe->signature ?
                        0 : (ushort)pFtaRecipe->signature;

    pRetInfo->audioRefDate = sxm_time_epoch_to_time(pAssignment->audioRefDate);
    pRetInfo->dataRefDate = sxm_time_epoch_to_time(pAssignment->dataRefDate);

    pRetInfo->hideFlagsReceiptTime = pAssignment->hideFlagsReceiptTime;
    pRetInfo->hideFlagsSignature =
        IVSM_SIGNATURE_INVALID == pAssignment->hideFlagsSignature ?
                        0 : (ushort)pAssignment->hideFlagsSignature;
    pRetInfo->receivedHideFlags = pAssignment->receivedHideFlags;
    pRetInfo->savedHideFlags = service->pCycleData->uIndex.index[0].hideFlags;

    UNLOCK(service->serviceMutex);

    return SXM_E_OK;
}

/***************************************************************************//**
 *
 * The function processes IVSM AU payload.
 *
 * \param[in] pBuff AU data buffer pointer
 * \param[in] bufSize data buffer size
 * \param[in] dsuser optional, not used here
 *
 ******************************************************************************/
void sxm_ivsm_complete_au(byte *pBuff, int bufSize, ptr dsuser)
{
    SXMBitBuff bitBuf;
    /* This variable name is used in pre-defined macros */
    SXMBitBuff *pkt = &bitBuf;
    uint readValue = 0;
    byte updateMask = 0;
    IVSM_UPDATE_CALLBACK updateCallback = NULL;
    ptr pUpdateArg = NULL;

    UNUSED_VAR(dsuser);

#ifdef SXM_DEBUG_PKT_METRICS
    /* Update statistics */
    ivsm_packets++;
    ivsm_bytes += bufSize;
#endif /* #ifdef SXM_DEBUG_PKT_METRICS */

    DEBUG_PKT("\n"
              "IVSM AU PROCESSING:\n"
              "===================");

    /* Prepare bit buffer (excluding CRC) */
    sxm_bitbuff_setup(pkt, pBuff, (uint)(bufSize - CRC_BYTELEN));

    /* Read and verify Protocol Version */
    NEXT(readValue, IVSM_PROTOCOL_VERSION_BITLEN);
    if ((0 != pkt->err) || (IVSM_PROTOCOL_VERSION != readValue))
    {
        ERROR_PKT_EXT("SXM-1330967", "Unsupported PVN (%u != %u)",
                      readValue, IVSM_PROTOCOL_VERSION);
        return;
    }

    /* Verify CRC */
    if (sxm_crc32_check(pBuff, (uint)bufSize, &readValue) == 0)
    {
        WARN_PKT_EXT("SXM-1413730", "CRC check failed. AU CRC: 0x%X", readValue);
        return;
    }

    /* Read and check Carousel ID */
    NEXT(readValue, IVSM_CAROUSEL_ID_BITLEN);
    if (0 != pkt->err)
    {
        ERROR_PKT_EXT("SXM-1330968", "Failed to read CARID");
        return;
    }

    LOCK(service->serviceMutex);

    switch (readValue)
    {
        case IVSM_CAROUSEL_ID_RADIO_ASSIGNMENT:
        {
            DEBUG_PKT("RADIO ASSIGNMENT CAROUSEL");
            processRadioAssignmentCarousel(pkt, pBuff,
                                           (uint)(bufSize - CRC_BYTELEN));
        }
        break;

        case IVSM_CAROUSEL_ID_RECIPES:
        {
            DEBUG_PKT("RECIPE CAROUSEL");
            processRecipeCarousel(pkt);
        }
        break;

        case IVSM_CAROUSEL_ID_AUDIO_CLIPS:
        {
            DEBUG_PKT("AUDIO CLIP CAROUSEL");
            processAudioClipCarousel(pkt);
        }
        break;

        case IVSM_CAROUSEL_ID_CONFIG_SETTINGS:
        {
            DEBUG_PKT("CONFIGURATION CAROUSEL");
            processConfigurationCarousel(pkt);
        }
        break;

        default:
        {
            ERROR_PKT_EXT("SXM-1330968", "Unsupported Carousel ID: %u", readValue);
        }
        break;
    };

    SXM_IVSM_LOG_AU_PACKET(readValue, bufSize);

    if (0 != service->actualUpdateMask)
    {
        service->cfile_updated = TRUE;
    }

    /* Save callback parameters */
    updateMask = service->actualUpdateMask & service->requestedUpdateMask;
    updateCallback = service->updateCallback;
    pUpdateArg = service->pUpdateArg;
    /* Reset update mask */
    service->actualUpdateMask = SXM_IVSM_UPDATE_TYPE_NONE;

    UNLOCK(service->serviceMutex);

    /* Notify the application if required */
    if ((0 != updateMask) && (NULL != updateCallback))
    {
        DEBUG_PKT("Notify update 0x%X", updateMask);
        updateCallback(pUpdateArg, updateMask);
    }

    return;
}

/***************************************************************************//**
 *
 * The function retrieves appropriate integer configuration value
 * specified by param argument.
 *
 * \param[in] param parameter id
 * \param[out] pRet pointer to an integer which is filled in by the call
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_INVAL  Invalid Config Int Param
 *
 ******************************************************************************/
SXMResultCode sxm_ivsm_protocol_get_config_int_param(SXMIVSMCfgIntParam param,
                                                     int *pRet)
{
    SXMResultCode rc = SXM_E_OK;
    IvsmConfig *pConfig = &(service->pCycleData->uIndex.index[0].config);

    DEBUG_PKT("param: %d, pRet: %p", param, pRet);

    LOCK(service->serviceMutex);

    switch (param)
    {
        case SXM_IVSM_CFG_PARAM_REMIND_ME_LATER_DELAY:
        {
            *pRet = pConfig->reminderDelay;
        }
        break;

        case SXM_IVSM_CFG_PARAM_DEFAULT_TUNE_SID:
        {
            *pRet = pConfig->defaultTuneSid;
        }
        break;

        default:
        {
            ERROR_EXT("Invalid Config Int Param (%d)", param);
            rc = SXM_E_INVAL;
        }
        break;
    };

    UNLOCK(service->serviceMutex);

    return rc;
}

/***************************************************************************//**
 *
 * This function retrieves appropriate text configuration value
 * specified by param argument.
 *
 * \param[in] param parameter id
 * \param[out] pDstBuf destination string buffer pointer
 * \param[in] dstBufSize destination buffer size
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_INVAL  Invalid Config Text Param
 * \retval SXM_E_NOENT  No entry found
 *
 ******************************************************************************/
SXMResultCode sxm_ivsm_protocol_get_config_text_param(SXMIVSMCfgTextParam param,
                                                      char *pDstBuf,
                                                      uint dstBufSize)
{
    SXMResultCode rc = SXM_E_OK;
    IvsmConfig *pConfig = &(service->pCycleData->uIndex.index[0].config);
    const char *paramText = NULL;

    DEBUG_PKT("param: %d, pDstBuf: %p, dstBufSize: %u",
              param, pDstBuf, dstBufSize);

    LOCK(service->serviceMutex);

    switch (param)
    {
        case SXM_IVSM_CFG_PARAM_IP_URL:
        {
            paramText = pConfig->ipUrl;
        }
        break;

        case SXM_IVSM_CFG_PARAM_PAG_URL:
        {
            paramText = pConfig->pagUrl;
        }
        break;

        default:
        {
            ERROR_EXT("Invalid Config Text Param (%d)", param);
            rc = SXM_E_INVAL;
        }
        break;
    };

    if (NULL != paramText)
    {
        if ('\0' == paramText[0])
        {
            rc = SXM_E_NOENT;
        }
        else
        {
            rc = copyString(paramText, pDstBuf, dstBufSize);
        }
    }

    UNLOCK(service->serviceMutex);

    return rc;
}

/******************************************************************************
 *                                                                            *
 *            Collection and Extraction                                       *
 *            =========================                                       *
 *                                                                            *
 ******************************************************************************/

/***************************************************************************//**
 *
 * The function extracts an IVSM Message.
 *
 * \param[in] type IVSM message display type
 * \param[out] pRetMsg a pointer to a SXMIVSMMessage structure
 *                     which is filled in by the call. Can be NULL for checking
 *                     of the message availability without actual extraction.
 * \param[out] pRetLogo a pointer to a SXMIVSMAudioClipData structure
 *                      which is filled in by the call.
 *                      Can be NULL if Audio Logo is not required.
 * \param[out] pRetClip a pointer to a SXMIVSMAudioClipData structure
 *                      which is filled in by the call.
 *                      Can be NULL if Audio Clip is not required.
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_INVAL  Invalid MessageDisplayType
 * \retval SXM_E_NOENT  No entry found
 *
 ******************************************************************************/
SXMResultCode sxm_ivsm_protocol_extract(SXMIVSMMessageDisplayType type,
                                        SXMIVSMMessage *pRetMsg,
                                        SXMIVSMAudioLogo *pRetLogo,
                                        SXMIVSMAudioClip *pRetClip)
{
    SXMResultCode rc;
    uint currentUid =
        service->pCycleData->uIndex.index[0].currentMsgUid;
    IvsmRecipe *pRecipe;
    const IvsmRecipeRow *pRow;

    DEBUG_EXT("type: %d, pRetMsg: %p, pRetLogo: %p, pRetClip: %p",
              type, pRetMsg, pRetLogo, pRetClip);

    LOCK(service->serviceMutex);

    if (0 == currentUid)
    {
        rc = SXM_E_NOENT;
    }
    else if (NULL ==
             (pRecipe = getRecipeByType(IVSM_MSG_UID_TO_RECIPE_TYPE(currentUid))))
    {
        ERROR_EXT("Unable to get recipe by UID: %u", currentUid);
        rc = SXM_E_INVAL;
    }
    else if (NULL ==
             (pRow = getRecipeRowByIdx(pRecipe, IVSM_MSG_UID_TO_ROW_IDX(currentUid))))
    {
        ERROR_EXT("Unable to get recipe row by UID: %u", currentUid);
        rc = SXM_E_INVAL;
    }
    else if (IVSM_EXEC_RESULT_INPROGRESS != processTrigger(pRow))
    {
        DEBUG_EXT("Current message (UID %u) is expired",
                  currentUid);
        rc = SXM_E_NOENT;
    }
    else
    {
        rc = extractMessage(pRow, type, pRecipe->recipeId, currentUid, pRetMsg);
        if (SXM_E_OK == rc)
        {
            extractLogo(pRetLogo);
            extractClip(pRow, type, pRetClip);
        }
    }

    UNLOCK(service->serviceMutex);

    return rc;
}

/***************************************************************************//**
 *
 * The function acknowlefges the current IVSM message.
 * If this is the first acknowledgement of the specified message,
 * the current row processing is completed.
 * Note: Message having mType=SXM_IVSM_MTYPE_TRIAL_WELCOME is always acknowledged
         with SXM_IVSM_ACK_HIDE (ackType argument is ignored).
 *       SXM_IVSM_ACK_NONE is not accepted, so the function returns SXM_E_INVAL.
 *
 * \param[in] msgUid unique ID used to identify the message within the service
 * \param[in] ackType IVSM Message acknowledgment type
 *
 * \retval SXM_E_OK    Success
 * \retval SXM_E_INVAL Invalid parameter
 * \retval SXM_E_NOENT Currently available IVSM Message has been already acknowledged
 *                     or no IVSM Message is currently available
 *
 ******************************************************************************/
SXMResultCode sxm_ivsm_protocol_acknowledge(uint msgUid,
                                            SXMIVSMAckType ackType)
{
    SXMResultCode rc;
    IvsmInfoIndex *pIndex = service->pCycleData->uIndex.index;
    IvsmRecipe *pRecipe;
    const IvsmRecipeRow *pRow;

    DEBUG_PKT("msgUid: %u, ackType: %d", msgUid, ackType);

    LOCK(service->serviceMutex);

    if (0 == msgUid)
    {
        ERROR_EXT("Invalid msgUid: 0");
        rc = SXM_E_INVAL;
    }
    else if (ackType >= SXM_IVSM_ACK_NONE)
    {
        ERROR_EXT("Invalid ackType: %d", ackType);
        rc = SXM_E_INVAL;
    }
    else if (0 == pIndex->currentMsgUid)
    {
        DEBUG_EXT("No IVSM Message is currently available");
        rc = SXM_E_NOENT;
    }
    else if (msgUid != IVSM_MSG_UID_EXTERNAL(pIndex->currentMsgUid))
    {
        ERROR_EXT("Invalid msgUid: %u != %u", msgUid,
                  IVSM_MSG_UID_EXTERNAL(pIndex->currentMsgUid));
        rc = SXM_E_INVAL;
    }
    else if (SXM_IVSM_ACK_NONE !=
             IVSM_MSG_UID_TO_ACK_TYPE(pIndex->currentMsgUid))
    {
        WARN_EXT("Current IVSM Message has been already acknowledged"
                 " (msgUid: %u, ackType: %d)", pIndex->currentMsgUid,
                 IVSM_MSG_UID_TO_ACK_TYPE(pIndex->currentMsgUid));
        rc = SXM_E_NOENT;
    }
    else if (NULL ==
             (pRecipe = getRecipeByType(IVSM_MSG_UID_TO_RECIPE_TYPE(msgUid))))
    {
        ERROR_EXT("Unable to get recipe by UID: %u", msgUid);
        rc = SXM_E_INVAL;
    }
    else if (NULL ==
             (pRow = getRecipeRowByIdx(pRecipe, IVSM_MSG_UID_TO_ROW_IDX(msgUid))))
    {
        ERROR_EXT("Unable to get recipe row by UID: %u", msgUid);
        rc = SXM_E_INVAL;
    }
    else if (IVSM_EVENT_VAL_PLAY != pRow->msgEvent)
    {
        ERROR_EXT("Not a PLAY event: '%u'", pRow->msgEvent);
        rc = SXM_E_INVAL;
    }
    else
    {
        EVENT_PKT("Acknowledged message: UID %u "
                  "(Recipe Type: %u, Counter: %u, Row: %u, MsgId: %u, AckType: %d)",
                  msgUid,
                  IVSM_MSG_UID_TO_RECIPE_TYPE(msgUid),
                  IVSM_MSG_UID_TO_COUNTER(msgUid),
                  IVSM_MSG_UID_TO_ROW_IDX(msgUid),
                  SXM_IVSM_UID_TO_MSG_ID(msgUid),
                  ackType);

        saveFlags(pRow);

        /* The row is processed, so move to
           the next row and skip all rows
           with the same SEQ field value. */
        skipSameSeqRows(pRecipe, pRow->seqNum);

        /* Update Clips Collection */
        updateAudioClipsCollection();

        /* SXM_IVSM_MTYPE_TRIAL_WELCOME is always
           acknowledged with SXM_IVSM_ACK_HIDE. */
        if (SXM_IVSM_MTYPE_TRIAL_WELCOME == pRow->mType)
        {
            ackType = SXM_IVSM_ACK_HIDE;
        }

        if (SXM_IVSM_ACK_HIDE == ackType)
        {
            EVENT_EXT("Added hidden MTYPE %u. "
                      "Saved HIDE flags: 0x%X -> 0x%X",
                      pRow->mType, pIndex->hideFlags,
                      pIndex->hideFlags | pRow->mType);

            pIndex->hideFlags |= pRow->mType;
        }

        IVSM_MSG_UID_SET_ACK_TYPE(pIndex->currentMsgUid, ackType);

        service->cfile_updated = TRUE;

        rc = SXM_E_OK;
    }

    UNLOCK(service->serviceMutex);

    return rc;
}

/***************************************************************************//**
 *
 * The function returns the type of acknowledgment for the currently
 * available IVSM message.
 * If there is no available IVSM message, the function returns SXM_IVSM_ACK_NONE.
 *
 * \retval SXM_IVSM_ACK_NONE Currently available IVSM message is not acknowledged
 *                           or there is no available IVSM message.
 * \retval SXM_IVSM_ACK_NORMAL Currently available IVSM Message
 *                             has been acknowledged with SXM_IVSM_ACK_NORMAL.
 * \retval SXM_IVSM_ACK_HIDE Currently available IVSM Message
 *                           has been acknowledged with SXM_IVSM_ACK_HIDE.
 *
 ******************************************************************************/
SXMIVSMAckType sxm_ivsm_protocol_get_saved_acknowledgment_type(void)
{
    SXMIVSMAckType ret = SXM_IVSM_ACK_NONE;
    IvsmInfoIndex *pIndex = service->pCycleData->uIndex.index;

    LOCK(service->serviceMutex);

    if (0 == pIndex->currentMsgUid)
    {
        DEBUG_EXT("No IVSM Message is currently available");
    }
    else
    {
        ret = IVSM_MSG_UID_TO_ACK_TYPE(pIndex->currentMsgUid);
    }

    UNLOCK(service->serviceMutex);

    DEBUG_PKT("ackType: %d", ret);

    return ret;
}

/***************************************************************************//**
 *
 * The function writes updated C-File to file system depending on
 * IvsmService::cfile_updated flag.
 *
 * \param[in] pService service instance
 * \param[out] pStat I/O statistics if requested
 *
 * \retval  SXM_E_OK     Data has been written to file system successfully.
 * \retval  SXM_E_PIPE   Error writing to file system
 *
 ********************************************************************************/
SXMResultCode sxm_ivsm_commit(IvsmService *pService, SXMIOStat *pStat)
{
    SXMResultCode rc = SXM_E_OK;

    LOCK(service->serviceMutex);

    if (pService->cfile_updated)
    {
        rc = (SXMResultCode)sxm_cfile_secure_all(pService->pCycleFile,
                                &pService->pCycleData->sFileRoot, pStat);
        if (SXM_E_OK == rc)
        {
            pService->cfile_updated = FALSE;
        }
        else
        {
            ERROR_PKT("CFile commit failed (%s)", sxm_sdk_format_result(rc));
        }
    }

    UNLOCK(service->serviceMutex);

    return rc;
}
