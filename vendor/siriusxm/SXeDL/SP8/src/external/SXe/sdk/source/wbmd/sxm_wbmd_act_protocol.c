
/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
 * \file sxm_wbmd_act_protocol.c
 * \author Eugene Lopatukhin
 * \date 6/6/2019
 *
 * Implementation of an Action Table for the WideBandMetadata Service.
 ********************************************************************************/

#include <sxm_build.h>

#if SXM_USE_WBMD
#define DEBUG_TAG "wbmd_act"

#include "sxm_wbmd_act_internal.h"
#include "sxm_wbmd_util_internal.h"


/* Special debug macros */
#define SXM_WBMD_ACT_LOG_DEFINITION_DATA_COMPLETE(_tdver) \
    EVENT_PKT("PROCESSED Act Table Definition (TDVER: %u)", (_tdver))

#define SXM_WBMD_ACT_LOG_ENTRY_ROW(_mref) \
    DEBUG_PKT("PROCESSED Act Table Row (mRef: 0x%x)", (_mref))

#define SXM_WBMD_ACT_LOG_ENTRY_TABLE_DATA_COMPLETE(_tdver) \
    EVENT_PKT("PROCESSED Act Table Entry (TDVER: %u)", (_tdver))

/* pointer to the service structure for the WBMD Action sub-service */
static ACT_SERVICE_TYPE *service = NULL;

/* functions for CFile operation */
static void sxm_wbmd_act_def_tab_param_init(ACT_SERVICE_TYPE *pService);
static void sxm_wbmd_act_tab_instance_init(ACT_SERVICE_TYPE *pService);

/* quick lookup for which bit to set */
static UINT8 actParamValidBit[] = {
    SXM_WBMD_ACT_PARAM0_VALID,
    SXM_WBMD_ACT_PARAM1_VALID,
    SXM_WBMD_ACT_PARAM2_VALID,
    SXM_WBMD_ACT_PARAM3_VALID,
    SXM_WBMD_ACT_PARAM4_VALID,
    SXM_WBMD_ACT_PARAM5_VALID,
    SXM_WBMD_ACT_PARAM6_VALID,
    SXM_WBMD_ACT_PARAM7_VALID
};

#undef  DEBUG_VAR
#define DEBUG_VAR ((pService != NULL) ? (pService->ds.debug_level) : (uint)(-1))

/*****************************************************************************//**
 * This function initializes the action table definition parameters 
 ********************************************************************************/
static void sxm_wbmd_act_def_tab_param_init(ACT_SERVICE_TYPE *pService) {

    /* Initialize the ch table parameter */
    actTabState(pService) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
    actTabVer(pService) = SXM_WBMD_INVALID_CURR_VER; 
    return;
}

/*****************************************************************************//**
 * This function initializes the action tables instance 
 *********************************************************************************/
static void sxm_wbmd_act_tab_instance_init(ACT_SERVICE_TYPE *pService) {
    /* CAROUSEL 0 - definition entry table */
    pService->actDef =
        (WbmdDefTable *)sxm_cfile_base_section(&pService->pCycleData->sFileRoot,
                                               WBMD_ACT_SECTION_ACT_DEF_TAB_OFFSET);
    return;
}

/*****************************************************************************//**
 * Internal Action cfile open.
 * 
 * \retval SXM_E_OK     Startup complete.
 * \retval SXM_E_PIPE   Failed to open file.
 * \retval SXM_E_NOMEM  Memory Allocation Failed.
 *
 ********************************************************************************/
static INT32 sxm_wbmd_act_cfile_open(ACT_SERVICE_TYPE *pService) {
    INT32 rc = SXM_E_OK;
    SXMCFileValidationResult validationResult = SXM_CFILE_INVALID;

    pService->pCycle = sxm_cfile_open_validated(SXM_WBMD_SERVICE_NAME,
                            WBMD_ACT_CYCLE_FILE_NAME, sizeof(WbmdActCycleData),
                            (ptr*)&pService->pCycleData, WBMD_ACT_CYCLE_FILE_NAME,
                            WBMD_ACT_CFILE_SCHEMA_VERSION, &validationResult, &rc);
    if (NULL != pService->pCycle) {

        if (SXM_CFILE_PARTIALY_VALID == validationResult) {
            /* Check action table definition */
            if (sxm_cfile_check(&pService->pCycleData->sFileRoot,
                                WBMD_ACT_SECTION_ACT_DEF_TAB_OFFSET, FALSE) == 0) {
                /* Corruption detected action table definition */
                rc = sxm_cfile_clear_section(&pService->pCycleData->sFileRoot,
                                             WBMD_ACT_SECTION_ACT_DEF_TAB_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:ACT_DEF_TAB",
                             WBMD_ACT_SECTION_ACT_DEF_TAB_OFFSET);

                    /* Initialize the action definition table parameter */
                    sxm_wbmd_act_def_tab_param_init(pService);
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:ACT_DEF_TAB",
                              WBMD_ACT_SECTION_ACT_DEF_TAB_OFFSET);
                }
            }            
        }
        else if (SXM_CFILE_FULLY_VALID != validationResult) {
            /* Set the error here to reset the whole file below */
            rc = SXM_E_CORRUPT;
        }

        while (SXM_E_OK != rc) {
            /* Need to restart from the beginning
               and collect all the sections again */

            memset(pService->pCycleData, 0, sizeof(WbmdActCycleData));
            sxm_cfile_set_format(&pService->pCycleData->sFileRoot,
                                 WBMD_ACT_CYCLE_FILE_NAME,
                                 WBMD_ACT_CFILE_SCHEMA_VERSION);

            /* action table definition section */
            rc = sxm_cfile_add_section(&pService->pCycleData->sFileRoot,
                                WBMD_ACT_SECTION_ACT_DEF_TAB_OFFSET,
                                CSIZE(WbmdDefTable,WBMD_ACT_TABLE_DEF_NUM));

            if(SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:TAB (%s)",
                    WBMD_ACT_SECTION_ACT_DEF_TAB_OFFSET, sxm_sdk_format_result(rc));
                break;
            }

            /* re-initialize the action table parameters */
            sxm_wbmd_act_def_tab_param_init(pService);

            if (SXM_CFILE_NOT_INITIALIZED == validationResult) {
                DEBUG_PKT("Created CFile");
            }
            else {
                WARN_PKT("Reset CFile");
            }

        }
         
        /* Check if the file was corrupted */
        if ((SXM_E_OK == rc) && (SXM_CFILE_FULLY_VALID != validationResult)) {
            rc = sxm_cfile_secure_all(pService->pCycle,&pService->pCycleData->sFileRoot, NULL);
            if (SXM_E_OK == rc) {
                DEBUG_PKT("Saved CFile to correct corruption");
            }
            else {
                ERROR_PKT("Failed to save CFile (%s)", sxm_sdk_format_result(rc));
            }
        }

        if (SXM_E_OK == rc) {
            /* initialize the instances */
            sxm_wbmd_act_tab_instance_init(pService);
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
 * This private function to commit WBMD action cycle file sections.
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
int sxm_wbmd_act_cfile_commit(ACT_SERVICE_TYPE *pService, SXMIOStat *pStat)
{
    INT32 rc = SXM_E_OK, num;
    UINT8 sections_update = pService->wbmdActCycleSectionUpdate;

    /********************************/
    /* ACTION DEFINTION TABLE       */
    /********************************/
    /* does the action definition table need saving ? */
    if (ISBITSET(pService->wbmdActCycleSectionUpdate, WBMD_ACT_SECTION_ACT_DEF_TAB_OFFSET)) {
        /* action definition member table need updating */
        num = sxm_cfile_secure(pService->pCycle, &pService->pCycleData->sFileRoot, WBMD_ACT_SECTION_ACT_DEF_TAB_OFFSET, pStat);
        if (num <= 0) {
            ERROR_DBF("Unable to store action definition C-File section");
            BITCLRT(byte, pService->wbmdActCycleSectionUpdate, WBMD_ACT_SECTION_ACT_DEF_TAB_OFFSET);
        }
    }

    /***********************************/
    /* SAVING ROOT                     */
    /***********************************/
    /* safety check on the section total counts before saving root */
    if (pService->wbmdActCycleSectionUpdate != 0) {
        num = sxm_cfile_commit(pService->pCycle, &pService->pCycleData->sFileRoot, pStat);
        if (num <= 0) {
            rc = SXM_E_PIPE;
        }
    }

    if (sections_update != pService->wbmdActCycleSectionUpdate) {
        rc = SXM_E_PIPE;
    }

    pService->wbmdActCycleSectionUpdate ^= sections_update;

    return rc;
}

/*****************************************************************************//**
 * Initialize data for the Action Subservice
 * 
 * This function initializes data for this service.
 *
 * \param[in] pService   Pointer to the Action service structure.
 *
 * \retval SXM_E_OK         Start completed successfully.
 * \retval SXM_E_FAULT      Service pointer is NULL.
 *
 ********************************************************************************/
INT32 sxm_wbmd_act_protocol_start(ACT_SERVICE_TYPE *pService) {
    INT32 rc = SXM_E_OK;

    /* Input parameter check */
    if (pService == NULL) {
        rc = SXM_E_FAULT;
    }
    else {
        rc = sxm_wbmd_act_cfile_open(pService);
        if (rc == SXM_E_OK) {
            /* default to no sections to save */
            pService->wbmdActCycleSectionUpdate = 0;

            /* initialize the service pointer */
            service = pService;
        }
        else {
            service = NULL;
        }
    }

    return rc;
}

/*****************************************************************************//**
 * Stops protocol part of Action subservice
 * 
 * This function deinitializes data for this service.
 *
 * \param[in] pService   Pointer to the Action service structure.
 *
 * \retval SXM_E_OK         Stop completed successfully.
 * \retval SXM_E_FAULT      Service pointer is NULL.
 *
 ********************************************************************************/
void sxm_wbmd_act_protocol_stop(ACT_SERVICE_TYPE *pService) {

    /* stop service access */
    service = NULL;

    /* cycle file */
    if (pService->pCycle != NULL) {
        /* commit this database table */
        if (sxm_wbmd_act_cfile_commit(pService, NULL) != SXM_E_OK) {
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
 * Extract an item from the Action cache.
 * 
 * This function extracts Metadata from the selected cache. The Metadata is stored
 * in user-provided memory.
 *
 * \param[in] mRef  mRef to extract
 * \param[in] ret   Pointer to the user-provided memory where Metadata is saved.
 *
 * \retval SXM_E_OK        Data extracted successfully.
 * \retval SXM_E_FAULT     Invalid input to the function.
 *
 ********************************************************************************/
INT32 sxm_wbmd_act_extract_data_cache(UINT32 mRef, SXM_WBMD_ACT *ret) {
    INT32 rc;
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
        SXM_WBMD_ACT_DATA_ENTRY *pEntry = NULL;
        SXMListEntry *pCurr;

        ACT_CACHE_LOCK();
        pCurr = sxm_list_first(&actDataCache[sid].listNodes);
        while (pCurr != NULL) {
            pEntry = (SXM_WBMD_ACT_DATA_ENTRY *)sxm_list_data(pCurr);
            if (pEntry->mRef == mRef) {
                break;
            }
            pCurr = sxm_list_next(pCurr);
        }
        if ((pCurr != NULL) && (pEntry != NULL)) {
            *ret = pEntry->actEntry;
            rc = SXM_E_OK;
        }
        else {
            rc = SXM_E_NOENT;
        }
        ACT_CACHE_UNLOCK();
    }
    return rc;
}


/*****************************************************************************//**
 * Check if there is action table entry for specified mfref.
 * 
 * This function checks if there is an action table entry for specified mref.
 *
 * \param[in] mRef  mRef to check
 * \param[in] pAction  pointer to corresponding action
 *
 * \retval TRUE if mref is in action table.
 * \retval FALSE if mref is not in action table.
 *
 ********************************************************************************/
BOOL sxm_wbmd_is_act_entry_for_mref_in_table(UINT32 mRef, SXM_WBMD_ACT *pAction) {
    SXM_WBMD_ACT action;
    BOOL rc = FALSE;

    if (sxm_wbmd_act_extract_data_cache(mRef, &action) == SXM_E_OK) {
        rc = TRUE;

        if (pAction != NULL) {
            *pAction = action;
        }
    }

    return rc;
}

/*****************************************************************************//**
 * Extract a list of actions for a given SID.
 * 
 * This function extracts the list of Actions available in the Action Cache for a 
 * given SID.
 *
 *
 * \param[in]  sid      Sid for which data extracted.
 * \param[in]  count    How many entries can be extracted (how much room in user memory). 
 * \param[out] actCount How many actually extracted. 
 * \param[out] ret      Where data is populated.
 *
 * \retval  SXM_E_OK        List extracted.
 * \retval  SXM_E_RESOURCE  The user count is too small to hold all entries.
 *
 ********************************************************************************/
INT32 sxm_wbmd_act_protocol_extract_list(UINT16 sid, UINT16 count, UINT16 *pActCount, SXM_WBMD_ACT *ret) {
    INT32 rc = SXM_E_OK;
    SXM_WBMD_ACT_DATA_ENTRY_CACHE *cachePtr = &actDataCache[sid];
    SXMListEntry *seekPtr;

    *pActCount = 0;
    seekPtr = sxm_list_first(&cachePtr->listNodes);
    while (seekPtr != NULL) {
        SXM_WBMD_ACT_DATA_ENTRY* currData = (SXM_WBMD_ACT_DATA_ENTRY*)sxm_list_data(seekPtr);
        /* do not exceed max. count provided by user */
        if (*pActCount == count) {
            rc = SXM_E_RESOURCE;
            break;
        }
        ret[*pActCount] = currData->actEntry;
        *pActCount = (UINT16)(*pActCount + 1);
        seekPtr = sxm_list_next(seekPtr);
    }

    return rc;
}

/*****************************************************************************//**
 * Extract count of items in data cache.
 * 
 * This function looks at the Deep Cache Action Table Row for the given SID. For
 * each item found in the Deep Cache, the counter is incremented by 1.
 *
 * \param[in] sid    sid for which count of programs extracted
 * \param[in] pCount count of programs available for sid.
 *
 * \retval SXM_E_OK        Data extracted successfully.
 * \retval SXM_E_FAULT     Invalid input to the function.
 *
 ********************************************************************************/
INT32 sxm_wbmd_extract_act_list_count(UINT16 sid, UINT16 *pCount) { 

    INT32 rc = SXM_E_OK;
    SXM_WBMD_ACT_DATA_ENTRY_CACHE *cachePtr = &actDataCache[sid];

    ACT_CACHE_LOCK();
    (*pCount) = (UINT16)sxm_list_size(&cachePtr->listNodes);
    ACT_CACHE_UNLOCK();

    if (*pCount == 0) {
        rc = SXM_E_NOENT;
    }

    return rc;
}

/*****************************************************************************//**
 * Decode AU data for a Table Def message.
 * 
 * This function extracts the Table Definition for this service.
 *
 * \param[in] pkt   Pointer to the bit buffer containing the AU data.
 * \param[in] band  The data source band
 *
 ********************************************************************************/
void sxm_wbmd_act_table_def_au(SXMBitBuff *pkt, WbmdSourceBand band) {

    UNUSED_VAR(band);

    if ((service != NULL) && (service->actDef != NULL)) {
        int rc = sxm_wbmd_util_table_def_au(pkt, service->actDef);
        if (SXM_E_OK == rc) {

            /* Is it a new action definition table ? */
            if (actTabVer(service) != service->actDef->tdver) {
                /* update the new version number */
                actTabVer(service) = service->actDef->tdver;
                /* new action definition table, need to update C file */
                BITSET(service->wbmdActCycleSectionUpdate, WBMD_ACT_SECTION_ACT_DEF_TAB_OFFSET);
                DEBUG_PKT("Action Table Update bit set");

                SXM_WBMD_ACT_LOG_DEFINITION_DATA_COMPLETE(service->actDef->tdver);
            }
        }
        else {
            ERROR_PKT("Action Table Definition processing failed");
        }
    }
    return;
}

/*****************************************************************************//**
 * Decode AU data for a Table Entry message.
 * 
 * This function extracts the Table Entry for this service.
 *
 * \param[in] pkt   Pointer to the bit buffer containing the AU data.
 * \param[in] band  The data source band
 *
 ********************************************************************************/
void sxm_wbmd_act_table_entry_au(SXMBitBuff *pkt, WbmdSourceBand band) {

    INT32 rc = SXM_E_OK;
    UNUSED_VAR(band);

    /* service not running, stop */
    if (service == NULL) {
        ERROR_PKT("Service memory undefined");
    }
    /* Is the action definition table missing ? */
    else if (service->actDef == NULL) {
        DEBUG_PKT("Action service table definition missing");
    }
    /* if no def labels, stop */
    else if (service->actDef->lbno == 0) {
        DEBUG_PKT("Service Table Def undefined");
    }
    else {
        UINT8 tdver;
        NEXT_TO(UINT8, tdver, SXM_WBMD_TDVER_SIZE);
        /* versions of def table must same as version  specified in data au to process otherwise bail */
        if (tdver != service->actDef->tdver) {
            WARN_PKT("Action Table Definition Version (%u) "
                     "!= Table Entry Definition Version (%u)",
                     service->actDef->tdver, tdver);
        }
        /* check for atomic fields, these should be absent for Action Table */
        else if (FLAG()) {
            ERROR_PKT("Invalid Atomic Fields present (tdver: %u)", tdver);
        }
        /* initialize the list */
        else if (sxm_list_create(&service->tmpEntryList, SXM_LIST_PREALLOCATED) != SXM_E_OK) {
            ERROR_PKT("Failed to initialize the list (tdver: %u)", tdver);
        }
        else {
            /* as long as there is sufficient data for at least one action, then read the data */
            DEBUG_PKT("Begin Action Decoding (tdver: %u)", tdver);
            do {
                INT32 labelCount;
                ushort wsid = 0;
                SXM_WBMD_ACT *pActEntry = &service->tempEntry.actEntry;
                /* required for robust signature calculation also sets actEntry.valid to 0 (nothing found) */
                memset(pActEntry, 0, sizeof(*pActEntry));

                /* decode a Action, number of fields to decode is based on the Table Definition
                   received on CARID0 */
                DEBUG_PKT("lbno: %d, tdver: %u", service->actDef->lbno, tdver);
                for (labelCount = 0; (labelCount < service->actDef->lbno) && (rc == SXM_E_OK); ++labelCount) {
                    TdsLabel *lbl = &service->actDef->label[labelCount];
                    /* decode each field based on its Metadata ID (MI) in the Table Definition */
                    DEBUG_PKT("tdver: %u, idx:%04d lbid:%04d lbtype:%d dtype:%d",
                              tdver, labelCount, lbl->lbid, lbl->lbtype, lbl->dtype);

                    switch ((WbmdActMetadataIndex)lbl->lbid) {
                        /****************************/
                        /* MI-0: MRef               */
                        /****************************/
                        case WBMD_ACT_MREF_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&service->tempEntry.mRef, sizeof(service->tempEntry.mRef), 0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid MREF Field (tdver: %u) (%s)", tdver, sxm_sdk_format_result(rc));
                                }
                                /* make sure this is a Action Mref before saving */
                                else if (SXM_GET_MREF_TYPE(service->tempEntry.mRef) != SXM_ACT_MREF_TYPE ) { 
                                    /* if the wrong Mref type is received then run callback for diagnostic purposes
                                       and then exit as this message is bad */
                                    ERROR_PKT("Invalid type of Table Entry (tdver: %u, type: %u, MREF: 0x%x)",
                                              tdver, SXM_GET_MREF_TYPE(service->tempEntry.mRef), service->tempEntry.mRef);
                                    sxm_wbmd_protocol_diagnostic(SXM_WBMD_ERROR_BAD_ACT_MREF);
                                    rc = SXM_E_ERROR;
                                } else {
                                    int transId = SXM_GET_MREF_TRANSID(service->tempEntry.mRef);
                                    wsid = SXM_GET_MREF_WSID(service->tempEntry.mRef);

                                    if (transId == 0) {
                                        ERROR_PKT("Detected TransactionID = %d in ActTableEntry (MRef: 0x%x, tdver: %u)",
                                                  transId, service->tempEntry.mRef, tdver);
                                    }
                                    if (IS_WBSID_RESERVED(wsid)) {
                                        ERROR_PKT("Detected invalid WSID (%u) in ActTableEntry (MRef: 0x%x, tdver: %u)",
                                                  wsid, service->tempEntry.mRef, tdver);
                                    }

                                    pActEntry->mRef = service->tempEntry.mRef;
                                    BITSET(pActEntry->valid, SXM_WBMD_ACT_MREF_VALID);
                                    DEBUG_PKT("Set ACT MREF field (MREF: 0x%x, tdver: %u)",
                                              pActEntry->mRef, tdver);
                                }
                            } else {
                                service->tempEntry.mRef = 0U;
                                /* mandatory field missing */
                                ERROR_PKT("Mandatory MREF field is missing (tdver: %u)", tdver);
                                rc = SXM_E_ERROR;
                            }
                            break;
                            /****************************/
                            /* MI-1: actionCode         */
                            /****************************/
                        case WBMD_ACT_CODE_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pActEntry->actionCode, sizeof(pActEntry->actionCode), 0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid ActionCode Field (MREF: 0x%x, tdver: %u) (%s)",
                                              pActEntry->mRef, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pActEntry->valid, SXM_WBMD_ACT_CODE_VALID);
                                    DEBUG_PKT("Set ActionCode field (MREF: 0x%x, tdver: %u, actionCode: %u)",
                                              pActEntry->mRef, tdver, pActEntry->actionCode);
                                }
                            } else {
                                /* mandatory field missing */
                                ERROR_PKT("Mandatory ActionCode field is missing (tdver: %u)", tdver);
                                rc = SXM_E_ERROR;
                            }
                            break;
                            /****************************/
                            /* MI-(2-7): ActionParam    */
                            /****************************/
                        case WBMD_ACT_PARAM0_MI:
                        case WBMD_ACT_PARAM1_MI:
                        case WBMD_ACT_PARAM2_MI:
                        case WBMD_ACT_PARAM3_MI:
                        case WBMD_ACT_PARAM4_MI:
                        case WBMD_ACT_PARAM5_MI:
                        case WBMD_ACT_PARAM6_MI:
                        case WBMD_ACT_PARAM7_MI:
                            if (FLAG()) {
                                UINT8 actParamNum = (UINT8)lbl->lbid - (UINT8)WBMD_ACT_PARAM0_MI;
                                rc = NEXT_TDS(&pActEntry->actionParam[actParamNum][0], sizeof(char),
                                              SXM_WBMD_ACT_PARAM_SIZE, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid ActionParam%d Field (MREF: 0x%x, tdver: %u) (%s)",
                                              actParamNum, pActEntry->mRef, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pActEntry->valid, actParamValidBit[actParamNum]);
                                    DEBUG_PKT("Set ActionParam%d field (MREF: 0x%x, tdver: %u, Song Name: %s)",
                                              actParamNum, pActEntry->mRef, tdver, pActEntry->actionParam[actParamNum]);
                                }
                            } else {
                                if ((lbl->lbid == WBMD_ACT_PARAM0_MI) && (pActEntry->actionCode == FLASHPAD_ACTION_CODE)) {
                                    /* WBMD_ACT_PARAM0_MI is missing for Flashpad (considered misformed AU) */
                                    ERROR_PKT("WBMD_ACT_PARAM0_MI Field is missing for Flashpad (MREF: 0x%x, tdver: %u) (%s)",pActEntry->mRef, tdver, sxm_sdk_format_result(rc));
                                    rc = SXM_E_ERROR;
                                }
                            }
                            break;
                            /************************************/
                            /* MI-Unknown for this code version */
                            /************************************/
                        default:
                            /* not known entry need to skip */
                            rc = SKIP_TDS(lbl);
                            if (rc != SXM_E_OK) {
                                ERROR_PKT("Error while skipping unknown Label ID: %u, tdver: %u, (%s)"
                                          " MREF: 0x%x (%s)", lbl->lbid, tdver, pActEntry->mRef,
                                          sxm_sdk_format_result(rc));
                                break;
                            }
                            DEBUG_PKT("Skipped unknown Label ID %u (tdver: %u, MREF: 0x%x)",
                                      lbl->lbid, tdver, pActEntry->mRef);
                            break;
                    }
                }

                if ((pkt->err == 0) && (rc == SXM_E_OK)) {
                    if (!IS_WBSID_RESERVED(wsid)) {

                        SXM_WBMD_ACT_LOG_ENTRY_ROW(pActEntry->mRef);

                        /* when done processing a action store in cache */
                        service->tempEntry.sig = sxm_crc32_calculate(pActEntry, sizeof(*pActEntry));
                        rc = sxm_wbmd_check_action_cache(&actDataCache[0], &service->tempEntry);

                        if (rc == SXM_E_OK) {

                            SXM_WBMD_ACT_DATA_ENTRY *pEntry =
                                (SXM_WBMD_ACT_DATA_ENTRY *)sxm_list_allocate(sizeof(SXM_WBMD_ACT_DATA_ENTRY));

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
                                ERROR_PKT("Failed to allocate memory for the entry, abort the"
                                    " process (%s)", sxm_sdk_format_result(rc));
                            }
                        } else if ((rc == SXM_E_CACHE_DUP) || (rc == SXM_E_NO_MREF)) {
                            DEBUG_PKT("Nothing to do, skip it (%s)",
                                sxm_sdk_format_result(rc));
                            rc = SXM_E_OK;
                        } else {
                            ERROR_PKT("Failed to check the entry existence,"
                                " abort the process (MREF: 0x%x, tdver: %u) (%s)",
                                service->tempEntry.mRef, tdver, sxm_sdk_format_result(rc));
                        }
                    }
                } else if (labelCount > 0) {
                    ERROR_PKT("Action Table parsing error, label[%u] mi: %d",
                              labelCount - 1, service->actDef->label[labelCount - 1].lbid);
                    rc = SXM_E_ERROR;
                }
            } while ((rc == SXM_E_OK) && (pkt->e > pkt->b));
            /* when done processing all data int the AU, check for pad bits */
            if (pkt->e > pkt->b) {
                ALIGN();
            }
            
            /* In case of success, aka valid table, push each of unique data items
             * to the cache. If size is not zero have unique items.
             */
            if (rc == SXM_E_OK && service->tmpEntryList.size) {
                SXM_WBMD_ACT_LOG_ENTRY_TABLE_DATA_COMPLETE(tdver);

                rc = sxm_wbmd_protocol_push_stashed_act_data(&service->tmpEntryList,
                                                             &actDataCache[0],                                                             
                                                             NULL);

                if (rc == SXM_E_OK) {
                    /* let the application know of the new entries added to the action table */
                    if (service->ds.request != NULL) {
                        service->ds.request(SXM_WBMD_TYPE_ACTION_UPDATED, 0);
                    }
                } else {
                    ERROR_PKT("Failed to push stashed action items (%s)",
                              sxm_sdk_format_result(rc));              
                }
            }
            else {
                SXMListEntry *pEntry;
                DEBUG_PKT("Clean up the intermediate storage (%s)",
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