/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
 * \file sxm_wbmd_seg_protocol.c
 * \author Victor Abreu, David Franklin, Eugene Lopatukhin
 * \date 03/07/2016
 *
 * Implementation of Segment Table for the WideBandMetadata Service.
 ********************************************************************************/

#include <sxm_build.h>

#if SXM_USE_WBMD
#define DEBUG_TAG "wbmd_seg"
#include "sxm_wbmd_seg_internal.h"
#include "sxm_wbmd_util_internal.h"

/* Special debug macros */
#define SXM_WBMD_LOG_SEG_DEFINITION_DATA_COMPLETE(_tdver) \
    EVENT_PKT("PROCESSED Segment Table Definition (TDVER: %u)", (_tdver))

#define SXM_WBMD_LOG_SEG_ENTRY_ROW(_mref) \
    DEBUG_PKT("PROCESSED WBMD Segment Table Row (MRef: 0x%x)", (_mref))

#define SXM_WBMD_LOG_SEG_ENTRY_TABLE_DATA_COMPLETE(_tdver) \
    EVENT_PKT("PROCESSED Segment Table Entry (TDVER: %u)", (_tdver))

/* pointer to the service structure for the WBMD Segment sub-service */
static SEG_SERVICE_TYPE *service = NULL;

/* functions for CFile operation */
static void sxm_wbmd_seg_def_tab_param_init(SEG_SERVICE_TYPE *pService);
static void sxm_wbmd_seg_tab_instance_init(SEG_SERVICE_TYPE *pService);

/* macros to control locking and unlocking the sub-service to protect atomic operations */
#define DATA_LOCK() sxm_mutex_lock(&(service->service_mutex))
#define DATA_UNLOCK() sxm_mutex_unlock(&(service->service_mutex))


#undef  DEBUG_VAR
#define DEBUG_VAR ((pService != NULL) ? (pService->ds.debug_level) : (uint)(-1))

/*****************************************************************************//**
 *
 * \brief This function initializes the seg table definition parameters 
 * 
 * \param[in] none
 *
 * \retval none
 *
 *
 *
 ********************************************************************************/
static void sxm_wbmd_seg_def_tab_param_init(SEG_SERVICE_TYPE *pService) {
    /* Initialize the ch table parameter */
    segTabState(pService) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
    segTabVer(pService) = (ushort)-1;
}

/*****************************************************************************//**
 *
 * \brief This function initializes the segment tables instance 
 * 
 * \param[in] none
 *
 * \retval none
 *
 *********************************************************************************/
static void sxm_wbmd_seg_tab_instance_init(SEG_SERVICE_TYPE *pService) {

    /* CAROUSEL 0 - definition entry table */
    pService->segDef =
        (WbmdDefTable *)sxm_cfile_base_section(&pService->pCycleData->sFileRoot,
                                               WBMD_SEG_SECTION_SEG_DEF_TAB_OFFSET);
}

/*****************************************************************************//**
 *
 * \brief Internal Segment cfile open.
 * 
 * \retval SXM_E_OK     Startup complete.
 * \retval SXM_E_PIPE   Failed to open file.
 * \retval SXM_E_NOMEM  Memory Allocation Failed.
 *
 ********************************************************************************/
static INT32 sxm_wbmd_seg_cfile_open(SEG_SERVICE_TYPE *pService) {
    INT32 rc = SXM_E_OK;
    SXMCFileValidationResult validationResult = SXM_CFILE_INVALID;

    pService->pCycle = sxm_cfile_open_validated(SXM_WBMD_SERVICE_NAME,
                        WBMD_SEG_CYCLE_FILE_NAME, sizeof(WbmdSegCycleData),
                        (ptr*)&pService->pCycleData, WBMD_SEG_CYCLE_FILE_NAME,
                        WBMD_SEG_CFILE_SCHEMA_VERSION, &validationResult, &rc);
    if (NULL != pService->pCycle) {

        if (SXM_CFILE_PARTIALY_VALID == validationResult) {

            /* Check seg table definition */
            if (sxm_cfile_check(&pService->pCycleData->sFileRoot,
                                WBMD_SEG_SECTION_SEG_DEF_TAB_OFFSET, FALSE) == 0) {
                /* Corruption detected channel table definition */
                rc = sxm_cfile_clear_section(&pService->pCycleData->sFileRoot,
                                             WBMD_SEG_SECTION_SEG_DEF_TAB_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:SEG_DEF_TAB",
                             WBMD_SEG_SECTION_SEG_DEF_TAB_OFFSET);

                    /* Initialize the segment table definition table parameter */
                    sxm_wbmd_seg_def_tab_param_init(pService);
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:SEG_DEF_TAB (%s)",
                        WBMD_SEG_SECTION_SEG_DEF_TAB_OFFSET, sxm_sdk_format_result(rc));
                }
            }
        }
        else if (SXM_CFILE_FULLY_VALID != validationResult) {
            /* Set the error here to reset the whole file below */
            rc = SXM_E_CORRUPT;
        }

        if (SXM_E_OK != rc) {
            /* Need to restart from the beginning
                and collect all the sections again */

            memset(pService->pCycleData, 0, sizeof(WbmdSegCycleData));
            sxm_cfile_set_format(&pService->pCycleData->sFileRoot,
                                 WBMD_SEG_CYCLE_FILE_NAME,
                                 WBMD_SEG_CFILE_SCHEMA_VERSION);

            /* segment table definition section */
            rc = sxm_cfile_add_section(&pService->pCycleData->sFileRoot,
                                    WBMD_SEG_SECTION_SEG_DEF_TAB_OFFSET, 
                                    CSIZE(WbmdDefTable,WBMD_SEG_TABLE_DEF_NUM));
            if (SXM_E_OK == rc) {

                /* re-initialize the table parameters */
                sxm_wbmd_seg_def_tab_param_init(pService);

                if (SXM_CFILE_NOT_INITIALIZED == validationResult) {
                    DEBUG_PKT("Created CFile");
                }
                else {
                    WARN_PKT("Reset CFile");
                }
            }
            else {
                ERROR_PKT("Failed to add CFile section[%u]:SEG_DEF_TAB (%s)",
                    WBMD_SEG_SECTION_SEG_DEF_TAB_OFFSET, sxm_sdk_format_result(rc));
            }
        }

        /* Check if the file was corrupted */
        if ((SXM_E_OK == rc) && (SXM_CFILE_FULLY_VALID != validationResult)) {
            rc = sxm_cfile_secure_all(pService->pCycle, &pService->pCycleData->sFileRoot, NULL);
            if (SXM_E_OK == rc) {
                DEBUG_PKT("Saved CFile to correct corruption");
            }
            else {
                ERROR_PKT("Failed to save CFile (%s)", sxm_sdk_format_result(rc));
            }
        }

        if (SXM_E_OK == rc) {
            /* initialize the instances */
            sxm_wbmd_seg_tab_instance_init(pService);
        }
        else {
            /* Cleanup */
            sxe_free(pService->pCycleData);
            pService->pCycleData = NULL;

            sxm_cfile_close(pService->pCycle, NULL);
            pService->pCycle = NULL;
        }
    }
    else {
        ERROR_PKT("Failed to load CFile (%s)", sxm_sdk_format_result(rc));
    }

    return rc;
}

/***************************************************************************//**
 *
 * This private function to commit WBMD segment cycle file sections.
 *
 * \param[out] pStat I/O statistics if requested
 *
 * \retval SXM_E_PIPE  Unable to commit C-File.
 * \retval SXM_E_OK    Data has been written to file system successfully.
 * \retval SXM_E_PIPE  Error writing SXi data to file system
 *
 * \note  The requested section is written to disk, the section
 *        values are updated in the root block, and the root block is the
 *        written.
 *
 ******************************************************************************/
int sxm_wbmd_seg_cfile_commit(SEG_SERVICE_TYPE *pService, SXMIOStat *pStat)
{
    INT32 rc = SXM_E_OK, num;
    UINT8 sections_update = pService->wbmdSegCycleSectionUpdate;
     
    /************************************/
    /* SEGMENT DEFINTION TABLE          */ 
    /************************************/
    /* does the segment definition table need saving ? */
    if (ISBITSET(pService->wbmdSegCycleSectionUpdate, WBMD_SEG_SECTION_SEG_DEF_TAB_OFFSET)) {
        /* segment definition member table need updating */
        num = sxm_cfile_secure(pService->pCycle, &pService->pCycleData->sFileRoot,
                               WBMD_SEG_SECTION_SEG_DEF_TAB_OFFSET, pStat);
        if (num <= 0) {
            ERROR_PKT("unable to store segment definition C-File section.");
            BITCLRT(byte, pService->wbmdSegCycleSectionUpdate, WBMD_SEG_SECTION_SEG_DEF_TAB_OFFSET);
        }
    }

    /***********************************/
    /* SAVING ROOT                     */
    /***********************************/
    /* safety check on the section total counts before saving root */
    if (pService->wbmdSegCycleSectionUpdate != 0) {
             
        num = sxm_cfile_commit(pService->pCycle, &pService->pCycleData->sFileRoot, pStat);
           
        if (num <= 0)
        {
            rc = SXM_E_PIPE;
        }
    }

    if (sections_update != pService->wbmdSegCycleSectionUpdate) {
        rc = SXM_E_PIPE;
    }
    
    pService->wbmdSegCycleSectionUpdate ^= sections_update;

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Initialize data for the Segment Subservice
 * 
 * This function initializes data for this service.
 *
 * \param[in] pService   Pointer to the Segment service structure.
 *
 * \retval SXM_E_OK         Start completed successfully.
 * \retval SXM_E_FAULT      Service pointer is NULL.
 *
 ********************************************************************************/
INT32 sxm_wbmd_seg_protocol_start(SEG_SERVICE_TYPE *pService) {
    INT32 rc = SXM_E_OK;

    if (pService == NULL) {
        rc = SXM_E_FAULT;
    }
    else {
        rc = sxm_wbmd_seg_cfile_open(pService);
        if (rc == SXM_E_OK) {
            /* default to no sections to save */
            pService->wbmdSegCycleSectionUpdate = 0;
            
            /* initialize service pointer */
            service = pService;
        }
        else {
            service = NULL;
        }
    }

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Stops protocol part of the Segment Subservice
 * 
 * This function deinitializes data for this service.
 *
 * \param[in] pService   Pointer to the Segment service structure.
 *
 ********************************************************************************/
void sxm_wbmd_seg_protocol_stop(SEG_SERVICE_TYPE *pService) {

    /* Stop service access */
    service = NULL;

    /* cycle file */
    if (pService->pCycle) {
        /* commit this database table */
        if (sxm_wbmd_seg_cfile_commit(pService, NULL) != SXM_E_OK) {
            ERROR_PKT("unable to store C-File.");
        }

        /* done with the cycle file */
        sxm_cfile_close(pService->pCycle, NULL);
        sxe_free(pService->pCycleData);
    }

    return;
}

#undef  DEBUG_VAR
#define DEBUG_VAR ((service != NULL) ? (service->ds.debug_level) : (uint)(-1))

/*****************************************************************************//**
 *
 * \brief Extract an item in the desired cache.
 * 
 * This function extracts Segment Metadata in the selected cache.
 *
 * \param[in] mRef    Mref for entry to be extracted
 * \param[in] ret     Segment data extracted.
 *
 * \retval SXM_E_OK        Data extracted successfully.
 * \retval SXM_E_NOENT     Data entry not found
 * \retval SXM_E_FAULT     Invalid input to the function.
 *
 ********************************************************************************/
INT32 sxm_wbmd_extract_seg_data_cache(UINT32 mRef, SXM_WBMD_SEGMENT *ret) { 
    INT32 rc = SXM_E_OK;
    UINT32 sid = SXM_GET_MREF_WSID(mRef);

    if (ret == NULL) {
        rc = SXM_E_FAULT;
    }
    else if (sid > SXI_SP_MAX_SID) {
        /* Need to make sure we do not try to get low band data
           on high-band only system */
        rc = SXM_E_NOENT;
    }
    else {
        SXMListEntry *pCurr;
        SXM_WBMD_DATA_ENTRY *pEntry = NULL;

        CACHE_LOCK();
        pCurr = sxm_list_first(&segDataCache[sid].listNodes);
        while (pCurr != NULL) {
            pEntry = (SXM_WBMD_DATA_ENTRY *)sxm_list_data(pCurr);
            if (pEntry->mRef == mRef) {
                break;
            }
            pCurr = sxm_list_next(pCurr);
        }

        if ((pCurr != NULL) && (pEntry != NULL)) {
            *ret = pEntry->data.segEntry;
        }
        else {
            rc = SXM_E_NOENT;
        }

        CACHE_UNLOCK();
    }

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extract an item in the desired cache.
 * 
 * This function extracts Segment Metadata list in the selected cache.
 *
 * \param[in] mRefList    List of mMref for which segment data extracted
 * \param[in] mRefCount   Cont of mRefs in the list
 * \param[out] retList    List of segment entries for mRef list provided
 * \param[out] mrefFoundFlag Array of BOOL flags marking which list entry has been extracted
 *
 * \retval SXM_E_OK        Data extracted successfully for all mRef's supplied
 * \retval SXM_E_NOENT     Data entry not found for at leat one mRef supplied
 * \retval SXM_E_FAULT     Invalid input to the function.
 *
 ********************************************************************************/
INT32 sxm_wbmd_extract_seg_data_cache_list_for_list_of_mrefs(UINT32 *mRefList,
                                                             UINT32 mRefCount,
                                                             SXM_WBMD_SEGMENT *retList,
                                                             BOOL *mrefFoundFlag) {

    INT32 rc = SXM_E_NOENT;
    UINT32 sid, i;
    SXMListEntry *pCurr;
    SXM_WBMD_DATA_ENTRY *pEntry = NULL;

    if ((retList == NULL) || (mRefList == NULL) || (mrefFoundFlag == NULL)) {
        rc = SXM_E_FAULT;
    }
    else if (mRefCount == 0) {
        rc = SXM_E_INVAL;
    }
    else {
        CACHE_LOCK();

        for (i = 0; i < mRefCount; i++) {

            sid = SXM_GET_MREF_WSID(mRefList[i]);

            pCurr = sxm_list_first(&segDataCache[sid].listNodes);
            while (pCurr != NULL) {
                pEntry = (SXM_WBMD_DATA_ENTRY *)sxm_list_data(pCurr);
                if (pEntry->mRef == mRefList[i]) {
                    break;
                }
                pCurr = sxm_list_next(pCurr);
            }

            if ((pCurr != NULL) && (pEntry != NULL)) {
                retList[i] = pEntry->data.segEntry;
                mrefFoundFlag[i] = TRUE;
                rc = SXM_E_OK;
            }
            else {
                mrefFoundFlag[i] = FALSE;
            }
        }

        CACHE_UNLOCK();
    }

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extract count of items in data cache.
 * 
 * This function extracts Segment Metadata count selected cache.
 *
 * \param[in] sid    sid for which count of segments extracted
 * \param[in] pCount count of segments available for sid.
 *
 * \retval SXM_E_OK        Data extracted successfully.
 * \retval SXM_E_FAULT     NULL pointer parameter
 * \retval SXM_E_INVAL     Invalid parameter
 *
 ********************************************************************************/
INT32 sxm_wbmd_extract_seg_data_cache_count(UINT16 sid, UINT16 *pCount) { 
    INT32 rc = SXM_E_OK;

    if (pCount == NULL) {
        rc = SXM_E_FAULT;
    }
    else if ((sid == 0) || (sid > SXI_SP_MAX_SID)) {
        rc = SXM_E_INVAL;
    }
    else {
        CACHE_LOCK();
        *pCount = (UINT16)sxm_list_size(&segDataCache[sid].listNodes);
        CACHE_UNLOCK();

        if (*pCount == 0) {
            rc = SXM_E_NOENT;
        }
    }

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extract segments for specific sid.
 * 
 * This function extracts Segment Metadata for specific sid.
 *
 * \param[in] sid    sid for which count of segments extracted
 * \param[in] count  count of segments available for sid.
 * \param[out] pActCount  how many segments extracted.
 * \param[out] pProg  Where extracted segments stored.
 *
 * \retval SXM_E_OK        Data extracted successfully.
 * \retval SXM_E_FAULT     Invalid input to the function.
 *
 ********************************************************************************/
INT32 sxm_wbmd_extract_seg_data_cache_list(UINT16 sid, UINT16 count,
                                           UINT16 *pActCount, SXM_WBMD_SEGMENT *pSeg) {

    INT32 rc = SXM_E_OK;
    SXMListEntry *pCurr;
    SXM_WBMD_DATA_ENTRY *pEntry = NULL;

    if ((pActCount == NULL) || (pSeg == NULL)) {
        rc = SXM_E_FAULT;
    }
    else if (count == 0) {
        rc = SXM_E_INVAL;
    }
    else if (sid > SXI_SP_MAX_SID) {
        rc = SXM_E_INVAL;
    }
    else if (IS_WBSID_RESERVED(sid)) {
        rc = SXM_E_NOENT;
    }
    else {
        /* reset count for entries retrieved */
        *pActCount = 0;

        CACHE_LOCK();
        pCurr = sxm_list_first(&segDataCache[sid].listNodes);
        /* keep going as long as have entries and did not reach storage limit */
        while ((pCurr != NULL) && (*pActCount < count)) {
            pEntry = (SXM_WBMD_DATA_ENTRY *)sxm_list_data(pCurr);
            if (pEntry != NULL) {
                pSeg[*pActCount] = pEntry->data.segEntry;
                (*pActCount)++;
            }

            pCurr = sxm_list_next(pCurr);
        }
        CACHE_UNLOCK();

        if (*pActCount == 0) {
            rc = SXM_E_NOENT;
        }
    }

    return rc;
}

/*****************************************************************************//**
 * Extract an item from the segment cache by SID/PID.
 * 
 * This function extracts Metadata from the selected cache. The Metadata is stored
 * in user-provided memory.
 *
 * \note This is to support Legacy Replay Module, which tracks entries by PID.
 *
 * \param[in]  sid   The sid which the caller is interested in
 * \param[in]  mRef  The mRef on associated with the \p sid which the caller is
 *                   interested in.
 * \param[out] ret   Pointer to the user-provided memory where Metadata is saved.
 *
 * \retval SXM_E_OK        Data extracted successfully.
 * \retval SXM_E_FAULT     Invalid input to the function.
 *
 ********************************************************************************/
void sxm_wbmd_get_seg_info(UINT16 sid, UINT32 mRef, SXM_WBMD_SEGMENT *ret) {
    SXMListEntry *pCurr;
    SXM_WBMD_DATA_ENTRY *pEntry = NULL;
    SXMStatus wbmd_status;

    sxm_wbmd_status(&wbmd_status);
    
    if (wbmd_status.service == SXM_SERVICE_OK) {
        CACHE_LOCK();
        pCurr = sxm_list_first(&segDataCache[sid].listNodes);       
        while (pCurr != NULL) {
           pEntry = (SXM_WBMD_DATA_ENTRY *)sxm_list_data(pCurr);        

           if (pEntry->mRef == mRef) {
               break;
           }
           pCurr = sxm_list_next(pCurr);
       }
       if ((pCurr != NULL) && (pEntry != NULL)) {
           *ret = pEntry->data.segEntry;
       } else {
           memset(ret, 0, sizeof(SXM_WBMD_SEGMENT));
       }
       CACHE_UNLOCK();
    } else {
         memset(ret, 0, sizeof(SXM_WBMD_SEGMENT));
    }

    return;
}

/*****************************************************************************//**
 *
 * \brief Decode AU data for a Table Def message.
 * 
 * This function extracts the Table Definition for this service. 
 *
 * \param[in] pkt   Pointer to the bit buffer containing the AU data.
 * \param[in] band  The data source band
 *
 ********************************************************************************/
void sxm_wbmd_seg_table_def_au(SXMBitBuff *pkt, WbmdSourceBand band) {

    UNUSED_VAR(band);

    if ((service != NULL) && (service->segDef != NULL)) {
        int rc = sxm_wbmd_util_table_def_au(pkt, service->segDef);
        if (SXM_E_OK == rc) {

            /* Is it a new segment definition table ? */
            if (segTabVer(service) != service->segDef->tdver) {
                /* update the new version number */
                segTabVer(service) = service->segDef->tdver;
                /* new segment definition table, need to update C file */
                BITSET(service->wbmdSegCycleSectionUpdate, WBMD_SEG_SECTION_SEG_DEF_TAB_OFFSET);
                DEBUG_PKT("Segment Table Update bit set");

                SXM_WBMD_LOG_SEG_DEFINITION_DATA_COMPLETE(service->segDef->tdver);
            }
        }
        else {
            ERROR_PKT("Segment table definition processing failed (%s)",
                sxm_sdk_format_result(rc));
        }
    }

    return;
}

/*****************************************************************************//**
 *
 * \brief Decode AU data for a Table Entry message.
 * 
 * This function extracts the Table Entry for this service.
 *
 * \param[in] pkt   Pointer to the bit buffer containing the AU data.
 * \param[in] band  The data source band
 *
 *
 ********************************************************************************/
void sxm_wbmd_seg_table_entry_au(SXMBitBuff *pkt, WbmdSourceBand band) {

    UNUSED_VAR(band);

    /* service not running, stop */
    if (service == NULL) {
        ERROR_PKT("Service memory undefined");
    }
    /* Is the segment definition table present ?*/
    else if (service->segDef == NULL) {
        ERROR_PKT("Service table definition missing");
    }
    /* if no def labels, stop */
    else if (service->segDef->lbno == 0) {
        DEBUG_PKT("No def table, stop");
    }
    else {
        UINT8 tdver;
        NEXT_TO(UINT8, tdver, SXM_WBMD_TDVER_SIZE);
        if (0 != pkt->err) {
            ERROR_PKT("Failed to read TDVER");
        }
        /* versions of def table must same as version specified in data au to process otherwise bail */
        else if (tdver != service->segDef->tdver) {
            WARN_PKT("Channel Table Definition Version (%u) "
                     "!= Table Entry Definition Version (%u), band: %d",
                     service->segDef->tdver, tdver);
        }
        /* check for atomic fields, these should be absent for Segment Table */
        else if (FLAG()) {
            ERROR_PKT("Invalid Atomic Fields present, tdver: %u", tdver);
        }
        /* initialize the list */
        else if (sxm_list_create(&service->tmpEntryList, SXM_LIST_PREALLOCATED) != SXM_E_OK) {
            ERROR_PKT("Failed to initialize the list");
        }
        else {
            INT32 rc = SXM_E_OK;

            while ((pkt->e > pkt->b) && (pkt->err == 0) && (rc == SXM_E_OK)) {
                INT32 labelCount;
                ushort wsid = 0;
                SXM_WBMD_SEGMENT *pSegEntry = &service->tempEntry.data.segEntry;
                /* required for robust signature calculation also sets segEntry.valid to 0 (nothing found) */
                memset(pSegEntry, 0, sizeof(*pSegEntry));

                /* decode a Segment, number of fields to decode is based on the Table Definition
                   received on CARID0 */
                for (labelCount = 0; (labelCount < service->segDef->lbno) && (pkt->err == 0) && (rc == SXM_E_OK); labelCount++) {
                    TdsLabel *lbl = &service->segDef->label[labelCount];
                    /* decode each field based on its Metadata ID (MI) in the Table Definition */
                    switch ((WbmdSegMetadataIndex)lbl->lbid) {
                        /****************************/
                        /* MI-0: MRef               */
                        /****************************/
                        case WBMD_SEG_MREF_MI:
                            if(FLAG()) {
                                rc = NEXT_TDS(&service->tempEntry.mRef, sizeof(UINT32), 0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid SEG_MREF Field (tdver: %u) (%s)",
                                        tdver, sxm_sdk_format_result(rc));
                                }
                                /* make sure this is a Segment Mref before saving */
                                else if (SXM_GET_MREF_TYPE(service->tempEntry.mRef) != SXM_SEG_MREF_TYPE) {
                                    /* if the wrong Mref type is received then run callback for diagnostic purposes
                                       and then exit as this message is bad */
                                    ERROR_PKT("Invalid type of Table Entry (tdver: %u, type: %u, MREF: 0x%x)",
                                        tdver, SXM_GET_MREF_TYPE(service->tempEntry.mRef), service->tempEntry.mRef);
                                    sxm_wbmd_protocol_diagnostic(SXM_WBMD_ERROR_BAD_SEG_MREF);
                                    rc = SXM_E_ERROR;
                                }
                                else {
                                    int transId = SXM_GET_MREF_TRANSID(service->tempEntry.mRef);
                                    wsid = SXM_GET_MREF_WSID(service->tempEntry.mRef);

                                    if (transId == 0) {
                                        ERROR_PKT("Detected TransactionID = %d in SegmentTableEntry "
                                            "(MRef: 0x%x, tdver: %u)", transId, service->tempEntry.mRef, tdver);
                                    }
                                    if (IS_WBSID_RESERVED(wsid)) {
                                        ERROR_PKT("Detected invalid WSID (%u) in SegmentTableEntry "
                                            "(MRef: 0x%x, tdver: %u)", wsid, service->tempEntry.mRef, tdver);
                                    }
                                    pSegEntry->mRef = service->tempEntry.mRef;
                                    BITSET(pSegEntry->valid, SXM_SEG_MREF_VALID);
                                    DEBUG_PKT("Set SEG_MREF field (MREF: 0x%x, tdver: %u)",
                                        pSegEntry->mRef, tdver);
                                }
                            }
                            else {
                                service->tempEntry.mRef = 0U;
                                /* mandatory field missing */
                                rc = SXM_E_ERROR;
                            }
                            break;
                        /****************************/
                        /* MI-1: IPFlag             */
                        /****************************/
                        case WBMD_SEG_IPFLAG_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pSegEntry->ipFlag, sizeof(UINT8), 0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid SEG_IPFLAG Field (tdver: %u, MREF: 0x%x)",
                                        tdver, pSegEntry->mRef);
                                }
                                else {
                                    BITSET(pSegEntry->valid, SXM_SEG_IPFLAG_VALID);
                                    DEBUG_PKT("Set SEG_IPFLAG field (MREF: 0x%x, tdver: %u, ipFlag: %u)",
                                        pSegEntry->mRef, tdver, pSegEntry->ipFlag);
                                }
                            }
                            else {
                                pSegEntry->ipFlag = 0;
                            }
                            break;
                        /****************************/
                        /* MI-2: NavHint            */
                        /****************************/
                        case WBMD_SEG_NAV_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pSegEntry->nav, sizeof(UINT8), 0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid SEG_NAV Field (tdver: %u, MREF: 0x%x)",
                                        tdver, pSegEntry->mRef);
                                }
                                else {
                                    BITSET(pSegEntry->valid, SXM_SEG_NAV_VALID);
                                    DEBUG_PKT("Set SEG_NAV field (MREF: 0x%x, tdver: %u, nav: %u)",
                                        pSegEntry->mRef, tdver, pSegEntry->nav);
                                }
                            }
                            else {
                                pSegEntry->nav = 0;
                            }            
                            break;
                        /****************************/
                        /* MI-3: SegmentTitle       */
                        /****************************/
                        case WBMD_SEG_TITLE_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(pSegEntry->segTitle, sizeof(char),
                                              sizeof(pSegEntry->segTitle), lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid SEG_TITLE Field (tdver: %u, MREF: 0x%x)",
                                        tdver, pSegEntry->mRef);
                                }
                                else {
                                    BITSET(pSegEntry->valid, SXM_SEG_TITLE_VALID);
                                    DEBUG_PKT("Set SEG_TITLE field (MREF: 0x%x, tdver: %u, title: %s)",
                                        pSegEntry->mRef, tdver, pSegEntry->segTitle);
                                }
                            }
                            else {
                                pSegEntry->segTitle[0] = '\0';
                            }            
                            break;
                        /****************************/
                        /* MI-4: SegmentDesc        */
                        /****************************/
                        case WBMD_SEG_DESC_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(pSegEntry->segDesc, sizeof(char),
                                              sizeof(pSegEntry->segDesc), lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid SEG_DESC Field (tdver: %u, MREF: 0x%x)",
                                        tdver, pSegEntry->mRef);
                                }
                                else {
                                    BITSET(pSegEntry->valid, SXM_SEG_DESC_VALID);
                                    DEBUG_PKT("Set SEG_DESC Field (MREF: 0x%x, tdver: %u, segDesc: %s)",
                                        pSegEntry->mRef, tdver, pSegEntry->segDesc);
                                }
                            }
                            else {
                                pSegEntry->segDesc[0] = '\0';
                            }            
                            break;
                        /****************************/
                        /* MI-5: Artist ID          */
                        /****************************/
                        case WBMD_SEG_ARTISTID_MI:
                             if (FLAG()) {
                                rc = NEXT_TDS(&pSegEntry->segArtistId, sizeof(UINT32), 0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid SEG_ARTISTID Field (tdver: %u, MREF: 0x%x)",
                                        tdver, pSegEntry->mRef);
                                }
                                else {
                                    BITSET(pSegEntry->valid, SXM_SEG_ARTISTID_VALID);
                                    DEBUG_PKT("Set SEG_ARTISTID Field (MREF: 0x%x, tdver: %u, segArtistId: %u)",
                                        pSegEntry->mRef, tdver, pSegEntry->segArtistId);
                                }
                            }
                            else {
                                pSegEntry->segArtistId = 0;
                            }
                            break;
                        /****************************/
                        /* MI-6: Keyword0          */
                        /****************************/
                        case WBMD_SEG_KEY0_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pSegEntry->keyword[0][0], sizeof(char),
                                              sizeof(pSegEntry->keyword[0]), lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid SEG_KEY0 Field (tdver: %u, MREF: 0x%x)",
                                        tdver, pSegEntry->mRef);
                                }
                                else {
                                    BITSET(pSegEntry->valid, SXM_SEG_KEY0_VALID);
                                    DEBUG_PKT("Set SEG_KEY0 field (MREF: 0x%x, tdver: %u, keyword0: %s)",
                                        pSegEntry->mRef, tdver, pSegEntry->keyword);
                                }
                            }
                            else {
                                pSegEntry->keyword[0][0] = '\0';
                            }            
                            break;
                        /****************************/
                        /* MI-7: Keyword1          */
                        /****************************/
                        case WBMD_SEG_KEY1_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pSegEntry->keyword[1][0], sizeof(char),
                                              sizeof(pSegEntry->keyword[1]), lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid SEG_KEY1 Field (tdver: %u, MREF: 0x%x)",
                                        tdver, pSegEntry->mRef);
                                }
                                else {
                                    BITSET(pSegEntry->valid, SXM_SEG_KEY1_VALID);
                                    DEBUG_PKT("Set SEG_KEY1 field (MREF: 0x%x, tdver: %u, keyword1: %s)",
                                        pSegEntry->mRef, tdver, pSegEntry->keyword[1]);
                                }
                            }
                            else {
                                pSegEntry->keyword[1][0] = '\0';
                            }            
                            break;
                        /****************************/
                        /* MI-8: Keyword2          */
                        /****************************/
                        case WBMD_SEG_KEY2_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pSegEntry->keyword[2][0], sizeof(char),
                                              sizeof(pSegEntry->keyword[2]), lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid SEG_KEY2 Field (tdver: %u, MREF: 0x%x)",
                                        tdver, pSegEntry->mRef);
                                }
                                else {
                                    BITSET(pSegEntry->valid, SXM_SEG_KEY2_VALID);
                                    DEBUG_PKT("Set SEG_KEY2 field (MREF: 0x%x, tdver: %u, keyword2: %s)",
                                        pSegEntry->mRef, tdver, pSegEntry->keyword[2]);
                                }
                            }
                            else {
                                pSegEntry->keyword[2][0] = '\0';
                            }            
                            break;
                        /****************************/
                        /* MI-9: Keyword3          */
                        /****************************/
                        case WBMD_SEG_KEY3_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pSegEntry->keyword[3][0], sizeof(char),
                                              sizeof(pSegEntry->keyword[3]), lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid SEG_KEY3 Field (tdver: %u, MREF: 0x%x)",
                                        tdver, pSegEntry->mRef);
                                }
                                else {
                                    BITSET(pSegEntry->valid, SXM_SEG_KEY3_VALID);
                                    DEBUG_PKT("Set SEG_KEY3 field (MREF: 0x%x, tdver: %u, keyword3: %s)",
                                        pSegEntry->mRef, tdver, pSegEntry->keyword[3]);
                                }
                            }
                            else {
                                pSegEntry->keyword[3][0] = '\0';
                            }  
                            break;
                        /************************************/
                        /* MI-Unknown for this code version */
                        /************************************/
                        default:
                            /* not known entry need to skip */
                            rc = SKIP_TDS(lbl);
                            if (rc != SXM_E_OK) {
                                ERROR_PKT("Error while skipping unknown Label ID: %u, "
                                    "tdver: %u, MREF: 0x%x (%s)", lbl->lbid, tdver, pSegEntry->mRef,
                                    sxm_sdk_format_result(rc));
                                break;
                            }
                            DEBUG_PKT("Skipped unknown Label ID %u (tdver: %u, MREF: 0x%x)",
                                lbl->lbid, tdver, pSegEntry->mRef);
                            break;
                    }
                }

                /* make sure no errors in parse above */
                if ((pkt->err == 0) && (rc == SXM_E_OK)) {
                    if (!IS_WBSID_RESERVED(wsid)) {
                        SXM_WBMD_LOG_SEG_ENTRY_ROW(service->tempEntry.mRef);

                        /* when done processing a segment store in cache */
                        service->tempEntry.sig = sxm_crc32_calculate(pSegEntry, sizeof(*pSegEntry));
                        rc = sxm_wbmd_check_data_cache(&segDataCache[0], &service->tempEntry);
                        if (rc == SXM_E_OK) {
                            /* if have the same mref just update data for existing entry */
                            if (!sxm_wbmd_update_data_cache_entry_if_same_mref(&segDataCache[0], &service->tempEntry)) {
                                SXM_WBMD_DATA_ENTRY *pEntry = (SXM_WBMD_DATA_ENTRY*)sxm_list_allocate(sizeof(SXM_WBMD_DATA_ENTRY));
                                if (pEntry != NULL) {
                                    *pEntry = service->tempEntry;
                                    rc = sxm_list_add(&service->tmpEntryList, pEntry, FALSE, NULL);
                                    if (rc != SXM_E_OK) {
                                        sxm_list_free(pEntry);
                                        ERROR_PKT("Failed to stash the entry, abort the process (%s)",
                                            sxm_sdk_format_result(rc));
                                    }
                                } else {
                                    rc = SXM_E_NOMEM;
                                    ERROR_PKT("Failed to allocate memory for the entry, abort the process (%s)",
                                        sxm_sdk_format_result(rc));
                                }
                            } else {
                                /* existing entry data updated */
                                sxm_wbmd_perform_entry_updated_callback(service->tempEntry.mRef);
                            }
                        } else if ((rc == SXM_E_CACHE_DUP) || (rc == SXM_E_NO_MREF)) {
                            DEBUG_PKT("Nothing to do, skip it (%s)", sxm_sdk_format_result(rc));
                            rc = SXM_E_OK;
                        }
                        else {
                            ERROR_PKT("Failed to check the entry existence, abort the process (%s)",
                                sxm_sdk_format_result(rc));
                        }
                    }
                }
                else if (labelCount > 0) {
                    ERROR_PKT("Segment Table Entry parsing error, label[%u] mi: %d",
                              labelCount - 1, service->segDef->label[labelCount - 1].lbid);
                }
            }

            /* when done processing all data int the AU, check for pad bits */
            if (pkt->e > pkt->b) {
                ALIGN();
            }

            /* In case of success, aka valid table, push each of unique data items
             * to the cache.
             */
            if (rc == SXM_E_OK) {
                SXM_WBMD_LOG_SEG_ENTRY_TABLE_DATA_COMPLETE(tdver);

                rc = sxm_wbmd_protocol_push_stashed_data(&service->tmpEntryList,
                                                         &segDataCache[0],
                                                         DEEP_CACHE, NULL);
                if (rc != SXM_E_OK) {
                    ERROR_PKT("Failed to push stashed items (%s)", sxm_sdk_format_result(rc));
                }
            }
            else {
                SXMListEntry *pEntry;
                DEBUG_PKT("Program Table Entry processing failed, tdver: %u (%s)."
                          "Clean up the intermediate storage.", tdver,
                          sxm_sdk_format_result(rc));
                while ((pEntry = sxm_list_first(&service->tmpEntryList)) != NULL) {
                    (void)sxm_list_remove(&service->tmpEntryList, pEntry);
                    sxm_list_free(sxm_list_data(pEntry));
                }
            }
            
            (void)sxm_list_destroy(&service->tmpEntryList);
        }
    }

    return;
}

#endif
