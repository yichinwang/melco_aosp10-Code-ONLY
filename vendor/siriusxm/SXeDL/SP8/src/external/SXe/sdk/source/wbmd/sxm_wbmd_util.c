/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*****************************************************************************//**
 * \file sxm_wbmd_util.c
 * \author Victor Abreu, David Franklin, Eugene Lopatukhin
 * \date 10/24/2015
 *
 * Implementation of the common utility functionality for  Wide Band Metadata (SXM WideBandMetadata).
 ********************************************************************************/

#include <sxm_build.h>

#if SXM_USE_WBMD

static unsigned int debugLevel = 0;

#define DEBUG_VAR (debugLevel)
#define DEBUG_TAG "wbmd_utl"

#include "sxm_wbmd_internal.h"
#include "sxm_wbmd_util_internal.h"

static WBMD_AU_COL_TYPE wbmd_util_assemble_au(WbmdAuAssemble *pAuAssemble, UINT16 auct,
                                              UINT16 autot, UINT16 tabver);

/*****************************************************************************//**
 * Decode AU data for a Table Def message.
 * 
 * This function extracts the Table Definition for this service and populated internal
 * service structure with data extracted.
 *
 * \param[in] pkt       Pointer to the bit buffer containing the AU data.
 * \param[in] pTableDef Pointer to the service table definition structure.
 *
 * \retval SXM_E_OK the header has been extracted
 * \retval SXM_E_ERROR If the parsing failed
 *
 ********************************************************************************/
int sxm_wbmd_util_table_def_au(SXMBitBuff *pkt, WbmdDefTable *pTableDef) {
    UINT8 tdver;
    int rc = SXM_E_OK;

    ENTER_PKT("pkt: %p, pTableDef: %p", pkt, pTableDef);

    if (pTableDef == NULL) {
        ERROR_PKT("NULL pTableDef");
        LEAVE_PKT("%s", sxm_sdk_format_result(SXM_E_FAULT));
        return SXM_E_FAULT;
    }

    NEXT_TO(UINT8, tdver, SXM_WBMD_TDVER_SIZE);
    if (0 != pkt->err) {
        ERROR_PKT("Failed to read TDVER");
        LEAVE_PKT("%s", sxm_sdk_format_result(SXM_E_ERROR));
        return SXM_E_ERROR;
    }

    DEBUG_PKT("tdver: %d", (int)tdver);

    /* if the version number has not changed or it is not the very first table
       definition received then there is nothing to do */
    if ((tdver != pTableDef->tdver) || (pTableDef->lbno == 0)) {
        INT8 count;
        pTableDef->tdver = tdver;
        NEXT_TO(UINT16, pTableDef->ttime, SXM_WBMD_TTIME_SIZE);
        SKIP(SXM_WBMD_DEFRFU_SIZE);
        NEXT_TO_ADD(UINT8, pTableDef->lbno, SXM_WBMD_LBNO_SIZE, 1);
        if (0 != pkt->err) {
            ERROR_PKT("Failed to read LBNO, tdver: %u", tdver);
            LEAVE_PKT("%s", sxm_sdk_format_result(SXM_E_ERROR));
            return SXM_E_ERROR;
        }

        DEBUG_PKT("lbno:%d", pTableDef->lbno);

        /* the following items repeat LBNO times */
        for (count = 0; (count < pTableDef->lbno) && (count < 64); count++) {
            pTableDef->label[count].valid = 1;
            NEXT_TO(UINT8, pTableDef->label[count].lbid, SXM_WBMD_LBID_SIZE);
            NEXT_TO(UINT8, pTableDef->label[count].lbtype, SXM_WBMD_LBTYPE_SIZE);
            NEXT_TO(UINT8, pTableDef->label[count].dtype, SXM_WBMD_DTYPE_SIZE);
            DEBUG_PKT("lbid:%04d lbtype:%s dtype:%d",
                pTableDef->label[count].lbid,
                (pTableDef->label[count].lbtype == WBMD_LABEL_CONSTANT) ? "CONSTANT" : "VARIABLE",
                pTableDef->label[count].dtype);
            NEXT_TO_ADD(UINT16, pTableDef->label[count].lbsize, SXM_WBMD_LBSIZE_SIZE, 1);
            /* the following items are present when DTYPE is array */
            if (pTableDef->label[count].dtype == WBMD_DATA_ARRAY) {
                NEXT_TO_ADD(UINT8, pTableDef->label[count].lensize, SXM_WBMD_LENSIZE_SIZE, 1);
                NEXT_TO_ADD(UINT16, pTableDef->label[count].arraymax, pTableDef->label[count].lensize, 1);
            }
            /* Constants are transmitted in this table rather than the Entry table, note different types use different size calculations.
               You only need the types that apply for the given table. */
            if (pTableDef->label[count].lbtype == WBMD_LABEL_CONSTANT) {
                switch (pTableDef->label[count].dtype) {
                    case WBMD_DATA_INT: {
                        NEXT_TO(ushort, pTableDef->label[count].dval.num[0], pTableDef->label[count].lbsize);
                    }
                    break;
                    case WBMD_DATA_STRING: {
                        //arraySize = pTableDef->label[count].lbsize + 1;
                        CSTRING(pTableDef->label[count].dval.text, pTableDef->label[count].lbsize);
                    }
                    break;
                    case WBMD_DATA_BAUDOT: {
                        UINT16 arraySize;
                        arraySize = pTableDef->label[count].lbsize;
                        BAUDOT(pTableDef->label[count].dval.text, 0, arraySize, WBMD_DVAL_MAX_TEXT_SIZE);
                    }
                    break;
                    case WBMD_DATA_ARRAY: {
                        ushort arrayLen;

                        NEXT_TO(ushort, arrayLen, pTableDef->label[count].lensize);
                        if (arrayLen != pTableDef->label[count].arraymax) {
                            /* For Constant type ARRAYLEN must be equal to ARRAYMAX+1
                                SX-9845-0022 TDS protocol, ver 1.6, section 4.2.10
                                Since it is not - skipping over incorrect field */
                            SKIP(arrayLen * pTableDef->label[count].lbsize);
                            ERROR_PKT("ArrayLen(%d) != ArrayMax+1(%d) for CONSTANT field."
                                " Skipped %d * %d bits and marked field \"invalid\"",
                                arrayLen, pTableDef->label[count].arraymax, arrayLen,
                                pTableDef->label[count].lbsize);
                            pTableDef->label[count].valid = 0;
                        }
                        else {
                            int i;

                            for (i = 0; (i < arrayLen) && (i < TDS_DVAL_ARRAY_MAX_NUM); ++i) {
                                NEXT_TO(ushort, pTableDef->label[count].dval.num[i], pTableDef->label[count].lbsize);
                            }

                            /* If we had more elements in array than we could fit into the structure,
                                skipping over remaining data */
                            SKIP(pTableDef->label[count].lbsize * ((int)arrayLen - i));
                            DEBUG_PKT("Skipped %d elements in the end of array definition",
                                      arrayLen - i);
                        }
                    }
                    break;
                    case WBMD_DATA_SCODED: {
                        /* Constant labels of this type are not supported by WBMD so we just skip over it */
                        SKIP(pTableDef->label[count].lbsize * 6);
                        pTableDef->label[count].valid = 0;
                    }
                    break;
                    default: {
                        /* Unsupported (RFU) data type */
                        SKIP(pTableDef->label[count].lbsize);
                        pTableDef->label[count].valid = 0;
                    }
                    break;
                }
            }
            /* The following is present only if the F bit is set */
            if (FLAG()) {
                UINT16 length;
                NEXT_TO_ADD(UINT16, pTableDef->label[count].extcnt, SXM_WBMD_EXTCNT_SIZE, 1);
                for (length = 0; length < pTableDef->label[count].extcnt; length++) {
                    NEXT_TO(char, pTableDef->label[count].extdata[length], SXM_WBMD_EXTDATA_SIZE);
                }
            }
        }
    }

    if (0 != pkt->err) {
        ERROR_PKT("Table Definition processing failed, tdver: %u", tdver);
        rc = SXM_E_ERROR;
    }

    LEAVE_PKT("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*****************************************************************************//**
 * This function extracts the AU assembling header parameters. This function
 * extracts data from the category table. 
 * 
 * \param[in] pkt associated data bit-stream
 * \param[out] pAuHdr AU header after processing
 *
 * \retval SXM_E_OK the header has been extracted
 * \retval SXM_E_ERROR If the parsing failed
 ********************************************************************************/
int sxm_wbmd_util_parse_au_param(SXMBitBuff *pkt, WbmdAuHeader *pAuHdr) {

    /* data table definition */
    NEXT_TO(UINT16, pAuHdr->tabver, SXM_WBMD_TABVER_SIZE);

    /* ENTCT is a sixteen bit field whose value indicates the total number of 
    entries in this atomic table entry carousel. */
    NEXT_TO_ADD(UINT16, pAuHdr->entct, SXM_WBMD_ENTCT_SIZE, 1);

    /* CTSIZE is a four bit field whose value determines the size 
    of the two subsequent fields. [CTSIZE] + 1 is the size, in bits of 
    the AUTOT and AUCT fields. */
    NEXT_TO_ADD(UINT8, pAuHdr->ctsize, SXM_WBMD_CTSIZE_SIZE, 1);

    /* AUTOT indicates the number of Access Units used to transmit the data for this 
    table entry carousel. The number of Access Units is [AUTOT]+1. */
    NEXT_TO_ADD(UINT8, pAuHdr->autot, pAuHdr->ctsize, 1);
    if (pAuHdr->autot > WBMD_MAX_AU_COUNT) {
        ERROR_PKT("AUTOT is %d while not more than %d is expected", pAuHdr->autot, WBMD_MAX_AU_COUNT);
        pkt->err = 1;
    }

    /* AUCT is the sequence number of this Access Unit in the Group of Access Units, with a
    range of 0 to AUTOT. */
    NEXT_TO(UINT8, pAuHdr->auct, pAuHdr->ctsize);
    if (pAuHdr->auct >= MIN(WBMD_MAX_AU_COUNT, pAuHdr->autot)) {
        ERROR_PKT("AUCT=%d is more than allowed (AUTOT=%d)", pAuHdr->auct, pAuHdr->autot);
        pkt->err = 1;
    }

    return (pkt->err != 0) ? SXM_E_ERROR : SXM_E_OK;
}

/*****************************************************************************//**
 * Assemble AU packet. This function assembles AU packet
 *
 * \param[in] pAuAssemble           Pointer to the AU assemble structure.
 * \param[in] aucnt                 AU current count
 * \param[in] autot                 AU total count in the packet
 * \param[in] tabver                AU Table version
 *
 * \retval  WBMD_AU_COL_DONE        AU collection done, AU packet is collected
 * \retval  WBMD_AU_COL_CONTINUE    More AU needed, continue with AU collection
 * \retval  WBMD_AU_COL_OUT_OF_SYNC AU collection out of sync
 * \retval  WBMD_AU_COL_DUPLICATE   AU already known by the collector
 * \retval  WBMD_AU_COL_ERR         AU collection error
 ********************************************************************************/
WBMD_AU_COL_TYPE sxm_wbmd_util_assemble_au_pkt(WbmdAuAssemble *pAuAssemble,
                                               UINT16 auct,  UINT16 autot, UINT16 tabver) {
    WBMD_AU_COL_TYPE rc;

    /* lets assemble AU into one complete AU packet */
    rc = wbmd_util_assemble_au(pAuAssemble, auct, autot, tabver);

    /* Is the collection out of the synchronization ? */
    if (rc == WBMD_AU_COL_OUT_OF_SYNC) {
        /* since this AU may be the start of a collection, lets try again */
        rc = wbmd_util_assemble_au(pAuAssemble, auct, autot, tabver);
    }

    return rc;
}

/*****************************************************************************//**
 * Assemble AU data. This function assembles the individual AU into packets
 *
 * \param[in] pAuAssemble           Pointer to the AU assemble structure.
 * \param[in] aucnt                 AU current count
 * \param[in] autot                 AU total count in the packet
 * \param[in] tabver                AU associated table version
 *
 * \retval  WBMD_AU_COL_DONE        AU collection done, AU packet is collected
 * \retval  WBMD_AU_COL_CONTINUE    More AU needed, continue with AU collection
 * \retval  WBMD_AU_COL_OUT_OF_SYNC AU collection out of sync
 * \retval  WBMD_AU_COL_DUPLICATE   AU already known by the collector
 * \retval  WBMD_AU_COL_ERR         AU collection error
 ********************************************************************************/
static WBMD_AU_COL_TYPE wbmd_util_assemble_au(WbmdAuAssemble *pAuAssemble, UINT16 auct,
                                              UINT16 autot, UINT16 tabver) {
    WBMD_AU_COL_TYPE rc = WBMD_AU_COL_CONTINUE;
    
    /* STEP 1: validation AU total count */
    if (autot == 0){
        rc = WBMD_AU_COL_ERR;
    }
    /* STEP 2: check if it is a single AU */
    /* Is this an single AU ? */
    else if (autot == 1U){
        BITS(pAuAssemble->auMask, 0);
        pAuAssemble->tabVer = tabver;
        pAuAssemble->auTot = autot;
        pAuAssemble->auColl = 1;
        rc = WBMD_AU_COL_DONE;
    }
    else {
        /* STEP 3: it is Multi AU */
        /* Is the start of the collection of the multi AU ?*/
        if (pAuAssemble->auTot == 0U) {
            /* YES -- it should be the start of the AU collection */
            /* range check on the total AU count */
            if (autot > WBMD_MAX_AU_COUNT){
                rc = WBMD_AU_COL_ERR;
            }
            else {
                /* Initialize the collection parameters for assembling the AUs */
                pAuAssemble->auTot = autot;
                pAuAssemble->tabVer = tabver;
                pAuAssemble->auColl = 1;
                rc = WBMD_AU_COL_CONTINUE;
            }
        }
        /* Not the start of a AU collection, In the process of collecting all AUs */
        /* lets check for out of synchronization condition */
        else {
            /* check if AU group is the same */
            if (auct >= pAuAssemble->auTot) {
                sxm_wbmd_util_clear_au(pAuAssemble);
                rc = WBMD_AU_COL_OUT_OF_SYNC;
            }
            else if(autot != pAuAssemble->auTot){
                sxm_wbmd_util_clear_au(pAuAssemble);
                rc = WBMD_AU_COL_OUT_OF_SYNC;
            }
            else if(tabver != pAuAssemble->tabVer){
                sxm_wbmd_util_clear_au(pAuAssemble);
                rc = WBMD_AU_COL_OUT_OF_SYNC;
            }
            /* check if this AU is already cached*/
            else if (BITP(pAuAssemble->auMask, auct) != 0) {
                rc = WBMD_AU_COL_DUPLICATE;
            }
            else {
                ++pAuAssemble->auColl;
                rc = WBMD_AU_COL_CONTINUE;
            }
        }

        if (rc == WBMD_AU_COL_CONTINUE) {
            /* STEP 4: Save the AU */
            BITS(pAuAssemble->auMask, auct);

            /* STEP 5: Did we collect all the AU ? */
            if (pAuAssemble->auColl == autot) {
                /* done collecting */
                rc = WBMD_AU_COL_DONE;
            }
        }
    }

    return rc;
}

/*****************************************************************************//**
 * Clear AU data. This function clears the AU assemble 
 * \param[in] pAuAssemble       Pointer to the AU assemble structure.
 ********************************************************************************/
void sxm_wbmd_util_clear_au(WbmdAuAssemble* pAuAssemble) {
    pAuAssemble->auTot = 0U;
    pAuAssemble->recordsCount = 0U;
    memset(pAuAssemble->auMask, 0, sizeof(pAuAssemble->auMask));
    return;
}

/*****************************************************************************//**
 * Extract a list of extended cache for a given paytime or eSid or all 
 * 
 * This function extracts the list of  extended cache entry available in the ache for a 
 * given playtime.
 *
 *\ param[in]  extCacheType   Is it the cut cache or program cache 
 *\ param[in]  extExtractType   Extract new entries or all the entries
 * \param[in]  playTime      the sample time of metadata as given by uplink 
 * \param[in]  eSid     the extended SID for the IP channels
 * \param[in]  count    How many entries can be extracted (how much room in user memory). 
 * \param[out] actCount How many actually extracted. 
 * \param[out] ret      Where data is populated. 
 *
 * \retval  SXM_E_OK        List extracted.
 * \retval  SXM_E_RESOURCE  The user count is too small to hold all entries.
 *
 ********************************************************************************/
 #if SXM_USE_WBMD_EXT_IP
INT32 sxm_wbmd_util_ext_list_extract(SXM_EXT_CACHE_TYPE extCacheType, SXM_EXT_EXTRACT_FILTER extExtractFilter, UINT32 playTime, UINT16 eSid, UINT16 count, UINT16 *pActCount, void *ret) {
    INT32 rc = SXM_E_OK;
    UINT16 eSid_i;
    SXM_WBMD_EXT_DATA_ENTRY_CACHE *cachePtr;
    SXMListEntry *seekPtr;

    *pActCount = 0;

    EXT_CACHE_LOCK();

    /* Are we filtering by SID ? */
    switch (extExtractFilter) {
        case SXM_WBMD_EXT_EXTRACT_FILTER_ESID:
        case SXM_WBMD_EXT_EXTRACT_FILTER_ESID_AND_PLAYTIME:
        case SXM_WBMD_EXT_EXTRACT_FILTER_NEW_ESID:
        case SXM_WBMD_EXT_EXTRACT_FILTER_NEW_ESID_AND_PLAYTIME:
            /* YES --- FILTERING BY ESID  */
           if(extCacheType == SXM_WBMD_EXT_CUT_CACHE) {
                cachePtr = &extCutDataCache[EXT_PG_CUT_ESID_TO_ESID_INDEX(eSid)];
            } else {
                cachePtr = &extPgDataCache[EXT_PG_CUT_ESID_TO_ESID_INDEX(eSid)];
            }
            seekPtr = sxm_list_first(&cachePtr->listNodes);

            /* search the cache for playtime with a given eSid */
            while (seekPtr != NULL) {

                /* get the data entry */
                SXM_WBMD_EXT_DATA_ENTRY* currExtData = (SXM_WBMD_EXT_DATA_ENTRY*)sxm_list_data(seekPtr);

                /* Is the extraction request only for new entries that were NEVER previously extracted ? */
                if((currExtData->newExtractStatus == FALSE) &&
                    ((extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_NEW_ESID) || 
                    (extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_NEW_ESID_AND_PLAYTIME))) {
                        /*YES it is extraction request for new entry, but this entry was previously extracted. It is not NEW */
                        seekPtr = sxm_list_next(seekPtr);
                        continue;
                }

                /* return entry if filtering by SID or If filtering by SID and playtime, then also check the playtime */
                if ((extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_ESID) || 
                    (extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_NEW_ESID) ||
                    (currExtData->playTime == playTime)) {

                    /* do not exceed max. count provided by user */
                    if (*pActCount == count) {
                        rc = SXM_E_RESOURCE;
                        break;
                    }

                    if(extCacheType == SXM_WBMD_EXT_CUT_CACHE) {
                       ((SXM_WBMD_EXT_CUT *)ret)[*pActCount] = currExtData->extData.extCutEntry;
                    } else { 
                       ((SXM_WBMD_EXT_PROGRAM *)ret)[*pActCount] = currExtData->extData.extPgEntry;
                    }
                    currExtData->newExtractStatus = FALSE;
                    *pActCount = (UINT16)(*pActCount + 1);
                }

                seekPtr = sxm_list_next(seekPtr);
                
            }
        break;

        case SXM_WBMD_EXT_EXTRACT_FILTER_NONE:
        case SXM_WBMD_EXT_EXTRACT_FILTER_PLAYTIME:
        case SXM_WBMD_EXT_EXTRACT_FILTER_NEW:
        case SXM_WBMD_EXT_EXTRACT_FILTER_NEW_PLAYTIME:
            /* NO ---  NOT FILTERING BY ESID */
            if(extCacheType == SXM_WBMD_EXT_CUT_CACHE) {
                 cachePtr = &extCutDataCache[0];
             } else {
                 cachePtr = &extPgDataCache[0];
             }

            /* lets check the extended data cache for for given all entries or a given playtime */
            for(eSid_i = 0; eSid_i < WBMD_EXT_MAX_CACHE_ROWS; eSid_i++) {
                
                 seekPtr = sxm_list_first(&cachePtr->listNodes);

                /* search the cache for playtime with a given eSid */
                while (seekPtr != NULL) {

                    /* get the data entry */
                    SXM_WBMD_EXT_DATA_ENTRY* currExtData = (SXM_WBMD_EXT_DATA_ENTRY*)sxm_list_data(seekPtr);

                    /* Is the extraction request only for new entries that were NEVER previously extracted ? */
                    if((currExtData->newExtractStatus == FALSE) &&
                        ((extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_NEW) || 
                        (extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_NEW_PLAYTIME))) {
                            /*YES it is extraction request for new entry, but this entry was previously extracted. It is not NEW */
                            seekPtr = sxm_list_next(seekPtr);
                            continue;
                    }

                    /* return entry if filtering by SID or If filtering by SID and playtime, then also check the playtime */
                    if ((extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_NONE) || 
                        (extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_NEW) || 
                        (currExtData->playTime == playTime)) {

                        /* do not exceed max. count provided by user */
                        if (*pActCount == count) {
                            rc = SXM_E_RESOURCE;
                            break;
                        }
                        if(extCacheType == SXM_WBMD_EXT_CUT_CACHE) {
                            ((SXM_WBMD_EXT_CUT *)ret)[*pActCount] = currExtData->extData.extCutEntry;
                         } else { 
                            ((SXM_WBMD_EXT_PROGRAM *)ret)[*pActCount] = currExtData->extData.extPgEntry;
                         }
                         currExtData->newExtractStatus = FALSE;
                        *pActCount = (UINT16)(*pActCount + 1);
                    }

                    seekPtr = sxm_list_next(seekPtr);
                    
                }
                
                /* next extended cache entry to check */
                cachePtr = cachePtr + 1;
                
            }
       break;

       default:
            break;

    }

    EXT_CACHE_UNLOCK();

    return rc;
    
}
#endif

/*****************************************************************************//**
 * Extract count of items in extended extended data cache.
 * 
  *\ param[in]  extCacheType   Is it the cut cache or program cache 
  *\ param[in]  extExtractType   Extract new entries or all the entries
 * \param[in]  playTime      the sample time of metadata as given by uplink 
 * \param[in]  eSid      extended sid 
 * \param[in] pCount count of programs available for sid.
 *
 ********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
void sxm_wbmd_util_ext_list_count(SXM_EXT_CACHE_TYPE extCacheType, SXM_EXT_EXTRACT_FILTER extExtractFilter, UINT32 playTime, UINT16 eSid, UINT16 *pCount) { 
    UINT16 eSid_i;
    SXM_WBMD_EXT_DATA_ENTRY_CACHE *cachePtr;
    SXMListEntry *seekPtr;

    *pCount = 0;
     EXT_CACHE_LOCK();

    /* Are we filtering by SID ? */
    switch (extExtractFilter) {
        case SXM_WBMD_EXT_EXTRACT_FILTER_ESID:
        case SXM_WBMD_EXT_EXTRACT_FILTER_ESID_AND_PLAYTIME:
        case SXM_WBMD_EXT_EXTRACT_FILTER_NEW_ESID:
        case SXM_WBMD_EXT_EXTRACT_FILTER_NEW_ESID_AND_PLAYTIME:
            /* YES --- FILTERING BY ESID  */
            if(extCacheType == SXM_WBMD_EXT_CUT_CACHE) {
                cachePtr = &extCutDataCache[EXT_PG_CUT_ESID_TO_ESID_INDEX(eSid)];
            } else {
                cachePtr = &extPgDataCache[EXT_PG_CUT_ESID_TO_ESID_INDEX(eSid)];
            }
            seekPtr = sxm_list_first(&cachePtr->listNodes);

            /* search the cache for playtime with a given eSid */
            while (seekPtr != NULL) {

                /* get the data entry */
                SXM_WBMD_EXT_DATA_ENTRY* currExtData = (SXM_WBMD_EXT_DATA_ENTRY*)sxm_list_data(seekPtr);

                /* Is the extraction request only for new entries that were NEVER previously extracted ? */
                if((currExtData->newExtractStatus == FALSE) &&
                    ((extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_NEW_ESID) || 
                    (extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_NEW_ESID_AND_PLAYTIME))) {
                        /*YES it is extraction request for new entry, but this entry was previously extracted. It is not NEW */
                        seekPtr = sxm_list_next(seekPtr);
                        continue;
                }

                /* return entry if filtering by SID or If filtering by SID and playtime, then also check the playtime */
                if ((extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_ESID) || 
                    (extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_NEW_ESID) ||
                    (currExtData->playTime == playTime)) {
                    *pCount = *pCount + 1;
               }

                seekPtr = sxm_list_next(seekPtr);
                
            }
        break;

        case SXM_WBMD_EXT_EXTRACT_FILTER_NONE:
        case SXM_WBMD_EXT_EXTRACT_FILTER_PLAYTIME:
        case SXM_WBMD_EXT_EXTRACT_FILTER_NEW:
        case SXM_WBMD_EXT_EXTRACT_FILTER_NEW_PLAYTIME:
            
            /* NO ---  NOT FILTERING BY ESID */
            if(extCacheType == SXM_WBMD_EXT_CUT_CACHE) {
                cachePtr = &extCutDataCache[0];
            } else {
                cachePtr = &extPgDataCache[0];
            }
            
            /* lets check the extended data cache for for given all entries or a given playtime */
            for(eSid_i = 0; eSid_i < WBMD_EXT_MAX_CACHE_ROWS; eSid_i++) {
                
                 seekPtr = sxm_list_first(&cachePtr->listNodes);

                /* search the cache for playtime with a given eSid */
                while (seekPtr != NULL) {

                    /* get the data entry */
                    SXM_WBMD_EXT_DATA_ENTRY* currExtData = (SXM_WBMD_EXT_DATA_ENTRY*)sxm_list_data(seekPtr);

                    /* Is the extraction request only for new entries that were NEVER previously extracted ? */
                    if((currExtData->newExtractStatus == FALSE) &&
                        ((extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_NEW) || 
                        (extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_NEW_PLAYTIME))) {
                            /*YES it is extraction request for new entry, but this entry was previously extracted. It is not NEW */
                            seekPtr = sxm_list_next(seekPtr);
                            continue;
                    }

                    /* return entry if filtering by SID or If filtering by SID and playtime, then also check the playtime */
                    if ((extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_NONE) || 
                        (extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_NEW) || 
                        (currExtData->playTime == playTime)) {
                        *pCount = *pCount + 1;
                    }

                    seekPtr = sxm_list_next(seekPtr);
                    
                }

                /* next extended cache entry to check */
                cachePtr = cachePtr + 1;
                
            }
       break;

       default:
            break;

    }

    EXT_CACHE_UNLOCK();
    return;
}
#endif

/***************************************************************************************************/
/*                                          debug functions                                        */
/***************************************************************************************************/

/*****************************************************************************//**
 * This function sets debug level for utility functions
 * \param[in] dLevel      required debugging level
 ********************************************************************************/
void wbmd_util_set_debug(uint dLevel) {
    debugLevel = dLevel;
    return;
}

#endif
