/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
 * \file sxm_wbmd_cut_protocol.c
 * \author Victor Abreu, David Franklin, Eugene Lopatukhin
 * \date 11/13/2015
 *
 * Implementation of an Example Table for the WideBandMetadata Service.
 ********************************************************************************/

#include <sxm_build.h>

#if SXM_USE_WBMD
#define DEBUG_TAG "wbmd_cut"
#include "sxm_wbmd_cut_internal.h"
#include "sxm_wbmd_util_internal.h"
#if (SXM_USE_GEN8)
#include "sxm_audio8_mode_tracker_defs.h"
#else
#include "sxm_audio_mode_tracker_defs.h"
#endif
#include "util/sxm_audio_util_internal.h"

 /* Special debug macros */
#define SXM_WBMD_CUT_LOG_DEFINITION_DATA_COMPLETE(_tdver) \
    EVENT_PKT("PROCESSED Cut Table Definition (TDVER: %u)", (_tdver))

#define SXM_WBMD_CUT_LOG_ENTRY_ROW(_mref) \
    DEBUG_PKT("PROCESSED CUT Table Row (mRef: 0x%x)", (_mref))

#define SXM_WBMD_CUT_LOG_ENTRY_TABLE_DATA_COMPLETE(_tdver) \
    EVENT_PKT("PROCESSED Cut Table Entry (TDVER: %u)", (_tdver))

#if SXM_USE_WBMD_EXT_IP
#define SXM_WBMD_EXT_CUT_LOG_DEFINITION_DATA_COMPLETE(_tdver) \
    EVENT_PKT("PROCESSED Extended Cut Table Definition (TDVER: %u)", (_tdver))

#define SXM_WBMD_EXT_CUT_LOG_ENTRY_ROW(_playTime, _eSid) \
    DEBUG_PKT("PROCESSED Extended CUT Table Row (playTime: 0x%x eSid: 0x%x)", (_playTime), (_eSid))


#define SXM_WBMD_EXT_CUT_LOG_ENTRY_TABLE_DATA_COMPLETE(_tdver) \
    EVENT_PKT("PROCESSED Ext Cut Table Entry (TDVER: %u)", (_tdver))
#endif 

/* pointer to the service structure for the WBMD Cut sub-service */
static CUT_SERVICE_TYPE *service = NULL;

/* functions for CFile operation */
static void sxm_wbmd_cut_def_tab_param_init(CUT_SERVICE_TYPE *pService);
static void sxm_wbmd_cut_tab_instance_init(CUT_SERVICE_TYPE *pService);

#if SXM_USE_WBMD_EXT_IP
static void sxm_wbmd_ext_cut_def_tab_param_init(CUT_SERVICE_TYPE *pService);
static void sxm_wbmd_ext_cut_tab_instance_init(CUT_SERVICE_TYPE *pService);
#endif


/* callbacks */
static void sxm_wbmd_cut_push_stashed_callback(const SXM_WBMD_DATA_ENTRY *pEntry);

#define _TEST_CUT_TABLE     0
/* these are items used in debug/test only */
#if _TEST_CUT_TABLE
static void sxm_wbmd_cache_test(void);
//extern void sxm_wbmd_cut_test(void);
#endif
#if _DEBUG
void sxm_wbmd_print_cut_row(UINT16 row);
void sxm_cut_test_save_data(void);
#endif

#undef  DEBUG_VAR
#define DEBUG_VAR ((pService != NULL) ? (pService->ds.debug_level) : (uint)(-1))


/*****************************************************************************//**
 * This function initializes the cut table definition parameters
 ********************************************************************************/
static void sxm_wbmd_cut_def_tab_param_init(CUT_SERVICE_TYPE *pService) {

    /* Initialize the ch table parameter */
    cutTabState(pService) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
    cutTabVer(pService) = SXM_WBMD_INVALID_CURR_VER;
    return;
}

/*****************************************************************************//**
 * This function initializes the cut table definition parameters
 ********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
static void sxm_wbmd_ext_cut_def_tab_param_init(CUT_SERVICE_TYPE *pService) {

    /* Initialize the ch table parameter */
    extCutTabState(pService) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
    extCutTabVer(pService) = SXM_WBMD_INVALID_CURR_VER;
    return;
}
#endif

/*****************************************************************************//**
 * This function initializes the cut tables instance
 *********************************************************************************/
static void sxm_wbmd_cut_tab_instance_init(CUT_SERVICE_TYPE *pService) {
    /* CAROUSEL 0 - definition entry table */
    pService->cutDef =
        (WbmdDefTable *)sxm_cfile_base_section(&pService->pCycleData->sFileRoot,
                                               WBMD_CUT_SECTION_CUT_DEF_TAB_OFFSET);
    return;
}


/*****************************************************************************//**
 * This function initializes the extended cut tables instance
 *********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
static void sxm_wbmd_ext_cut_tab_instance_init(CUT_SERVICE_TYPE *pService) {
    /* CAROUSEL 0 - definition entry table */
    pService->extCutDef =
        (WbmdDefTable *)sxm_cfile_base_section(&pService->pCycleData->sFileRoot,
                                               WBMD_EXT_CUT_SECTION_CUT_DEF_TAB_OFFSET);
    return;
}
#endif 

/*****************************************************************************//**
 * Internal Cut cfile open.
 *
 * \retval SXM_E_OK     Startup complete.
 * \retval SXM_E_PIPE   Failed to open file.
 * \retval SXM_E_NOMEM  Memory Allocation Failed.
 *
 ********************************************************************************/
static INT32 sxm_wbmd_cut_cfile_open(CUT_SERVICE_TYPE *pService) {
    INT32 rc = SXM_E_OK;
    SXMCFileValidationResult validationResult = SXM_CFILE_INVALID;

    pService->pCycle = sxm_cfile_open_validated(SXM_WBMD_SERVICE_NAME,
                                                WBMD_CUT_CYCLE_FILE_NAME, sizeof(WbmdCutCycleData),
                                                (ptr*)&pService->pCycleData, WBMD_CUT_CYCLE_FILE_NAME,
                                                WBMD_CUT_CFILE_SCHEMA_VERSION, &validationResult, &rc);
    if (NULL != pService->pCycle) {

        if (SXM_CFILE_PARTIALY_VALID == validationResult) {
            /* Check cut table definition */
            if (sxm_cfile_check(&pService->pCycleData->sFileRoot,
                                WBMD_CUT_SECTION_CUT_DEF_TAB_OFFSET, FALSE) == 0) {
                /* Corruption detected  cut table definition */
                rc = sxm_cfile_clear_section(&pService->pCycleData->sFileRoot,
                                             WBMD_CUT_SECTION_CUT_DEF_TAB_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:CUT_DEF_TAB",
                             WBMD_CUT_SECTION_CUT_DEF_TAB_OFFSET);

                    /* Initialize the cut definition table parameter */
                    sxm_wbmd_cut_def_tab_param_init(pService);
                } else {
                    ERROR_PKT("Failed to clear CFile section[%u]:CUT_DEF_TAB",
                              WBMD_CUT_SECTION_CUT_DEF_TAB_OFFSET);
                }
            }

#if SXM_USE_WBMD_EXT_IP
            /* Check extended cut table definition */
            if (sxm_cfile_check(&pService->pCycleData->sFileRoot,
                                WBMD_EXT_CUT_SECTION_CUT_DEF_TAB_OFFSET, FALSE) == 0) {
                /* Corruption detected extended cut definition */
                rc = sxm_cfile_clear_section(&pService->pCycleData->sFileRoot,
                                             WBMD_EXT_CUT_SECTION_CUT_DEF_TAB_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:EXT CUT_DEF_TAB",
                             WBMD_EXT_CUT_SECTION_CUT_DEF_TAB_OFFSET);

                    /* Initialize the extended  cut definition table parameter */
                    sxm_wbmd_ext_cut_def_tab_param_init(pService);
                } else {
                    ERROR_PKT("Failed to clear CFile section[%u]:EXT CUT_DEF_TAB",
                              WBMD_EXT_CUT_SECTION_CUT_DEF_TAB_OFFSET);
                }
            }
#endif

        } else if (SXM_CFILE_FULLY_VALID != validationResult) {
            /* Set the error here to reset the whole file below */
            rc = SXM_E_CORRUPT;
        }

        while (SXM_E_OK != rc) {
            /* Need to restart from the beginning
               and collect all the sections again */

            memset(pService->pCycleData, 0, sizeof(WbmdCutCycleData));
            sxm_cfile_set_format(&pService->pCycleData->sFileRoot,
                                 WBMD_CUT_CYCLE_FILE_NAME,
                                 WBMD_CUT_CFILE_SCHEMA_VERSION);

            /* cut table definition section */
            rc = sxm_cfile_add_section(&pService->pCycleData->sFileRoot,
                                       WBMD_CUT_SECTION_CUT_DEF_TAB_OFFSET,
                                       CSIZE(WbmdDefTable, WBMD_CUT_TABLE_DEF_NUM));

            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:TAB (%s)",
                          WBMD_CUT_SECTION_CUT_DEF_TAB_OFFSET, sxm_sdk_format_result(rc));
                break;
            }

#if SXM_USE_WBMD_EXT_IP
            /* extended cut table definition section */
            rc = sxm_cfile_add_section(&pService->pCycleData->sFileRoot,
                                       WBMD_EXT_CUT_SECTION_CUT_DEF_TAB_OFFSET,
                                       CSIZE(WbmdDefTable, WBMD_EXT_CUT_TABLE_DEF_NUM));

            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:TAB (%s)",
                          WBMD_EXT_CUT_SECTION_CUT_DEF_TAB_OFFSET, sxm_sdk_format_result(rc));
                break;
            }
#endif

            /* re-initialize the cut table parameters */
            sxm_wbmd_cut_def_tab_param_init(pService);

#if SXM_USE_WBMD_EXT_IP
            /* re-initialize the cut table parameters */
            sxm_wbmd_ext_cut_def_tab_param_init(pService);
#endif

            if (SXM_CFILE_NOT_INITIALIZED == validationResult) {
                DEBUG_PKT("Created CFile");
            } else {
                WARN_PKT("Reset CFile");
            }

        }

        /* Check if the file was corrupted */
        if ((SXM_E_OK == rc) && (SXM_CFILE_FULLY_VALID != validationResult)) {
            rc = sxm_cfile_secure_all(pService->pCycle, &pService->pCycleData->sFileRoot, NULL);
            if (SXM_E_OK == rc) {
                DEBUG_PKT("Saved CFile to correct corruption");
            } else {
                ERROR_PKT("Failed to save CFile (%s)", sxm_sdk_format_result(rc));
            }
        }

        if (SXM_E_OK == rc) {
            /* initialize the instances */
            sxm_wbmd_cut_tab_instance_init(pService);

#if SXM_USE_WBMD_EXT_IP
            /* initialize the instances */
            sxm_wbmd_ext_cut_tab_instance_init(pService);
#endif
        } else {
            /* Cleanup */
            sxe_free(pService->pCycleData);
            pService->pCycleData = NULL;

            sxm_cfile_close(pService->pCycle, NULL);
            pService->pCycle = NULL;
        }
    } else {
        ERROR_PKT("Failed to load CFile (%s)", sxm_sdk_format_result(rc));
    }

    return rc;
}

/***************************************************************************//**
 * This private function to commit WBMD cut cycle file sections.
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
int sxm_wbmd_cut_cfile_commit(CUT_SERVICE_TYPE *pService, SXMIOStat *pStat) {
    INT32 rc = SXM_E_OK, num;
    UINT8 sections_update = pService->wbmdCutCycleSectionUpdate;

    /********************************/
    /* CUT DEFINTION TABLE          */
    /********************************/
    /* does the cut definition table need saving ? */
    if (ISBITSET(pService->wbmdCutCycleSectionUpdate, WBMD_CUT_SECTION_CUT_DEF_TAB_OFFSET)) {
        /* cut definition member table need updating */
        num = sxm_cfile_secure(pService->pCycle, &pService->pCycleData->sFileRoot, WBMD_CUT_SECTION_CUT_DEF_TAB_OFFSET, pStat);
        if (num <= 0) {
            ERROR_DBF("Unable to store cut definition C-File section");
            BITCLRT(byte, pService->wbmdCutCycleSectionUpdate, WBMD_CUT_SECTION_CUT_DEF_TAB_OFFSET);
        }
    }


    /********************************/
    /* EXTENDED CUT DEFINTION TABLE  */
    /********************************/
#if SXM_USE_WBMD_EXT_IP
    /* does the cut definition table need saving ? */
    if (ISBITSET(pService->wbmdCutCycleSectionUpdate, WBMD_EXT_CUT_SECTION_CUT_DEF_TAB_OFFSET)) {
        /* cut definition member table need updating */
        num = sxm_cfile_secure(pService->pCycle, &pService->pCycleData->sFileRoot, WBMD_EXT_CUT_SECTION_CUT_DEF_TAB_OFFSET, pStat);
        if (num <= 0) {
            ERROR_DBF("Unable to store extended cut definition C-File section");
            BITCLRT(byte, pService->wbmdCutCycleSectionUpdate, WBMD_EXT_CUT_SECTION_CUT_DEF_TAB_OFFSET);
        }
    }
#endif

    /***********************************/
    /* SAVING ROOT                     */
    /***********************************/
    /* safety check on the section total counts before saving root */
    if (pService->wbmdCutCycleSectionUpdate != 0) {
        num = sxm_cfile_commit(pService->pCycle, &pService->pCycleData->sFileRoot, pStat);
        if (num <= 0) {
            rc = SXM_E_PIPE;
        }
    }

    if (sections_update != pService->wbmdCutCycleSectionUpdate) {
        rc = SXM_E_PIPE;
    }

    pService->wbmdCutCycleSectionUpdate ^= sections_update;

    return rc;
}

/*****************************************************************************//**
 * Initialize data for the Cut Subservice
 *
 * This function initializes data for this service.
 *
 * \param[in] pService   Pointer to the Cut service structure.
 *
 * \retval SXM_E_OK         Start completed successfully.
 * \retval SXM_E_FAULT      Service pointer is NULL.
 *
 ********************************************************************************/
INT32 sxm_wbmd_cut_protocol_start(CUT_SERVICE_TYPE *pService) {
    INT32 rc = SXM_E_OK;

    /* Input parameter check */
    if (pService == NULL) {
        rc = SXM_E_FAULT;
    } else {
        rc = sxm_wbmd_cut_cfile_open(pService);
        if (rc == SXM_E_OK) {
            /* default to no sections to save */
            pService->wbmdCutCycleSectionUpdate = 0;

            /* initialize the service pointer */
            service = pService;
        } else {
            service = NULL;
        }
    }

#if _TEST_CUT_TABLE
    sxm_wbmd_cache_test();
#endif

    return rc;
}

/*****************************************************************************//**
 * Stops protocol part of Cut subservice
 *
 * This function deinitializes data for this service.
 *
 * \param[in] pService   Pointer to the Cut service structure.
 *
 * \retval SXM_E_OK         Stop completed successfully.
 * \retval SXM_E_FAULT      Service pointer is NULL.
 *
 ********************************************************************************/
void sxm_wbmd_cut_protocol_stop(CUT_SERVICE_TYPE *pService) {

    /* stop service access */
    service = NULL;

    /* cycle file */
    if (pService->pCycle != NULL) {
        /* commit this database table */
        if (sxm_wbmd_cut_cfile_commit(pService, NULL) != SXM_E_OK) {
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
 * Extract an item from the Cut cache.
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
INT32 sxm_wbmd_cut_extract_data_cache(UINT32 mRef, SXM_WBMD_CUT *ret) {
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
        SXM_WBMD_DATA_ENTRY *pEntry = NULL;
        SXMListEntry *pCurr;

        CACHE_LOCK();
        pCurr = sxm_list_first(&cutDataCache[sid].listNodes);
        while (pCurr != NULL) {
            pEntry = (SXM_WBMD_DATA_ENTRY *)sxm_list_data(pCurr);
            if (pEntry->mRef == mRef) {
                break;
            }
            pCurr = sxm_list_next(pCurr);
        }
        if ((pCurr != NULL) && (pEntry != NULL)) {
            *ret = pEntry->data.cutEntry;
            rc = SXM_E_OK;
        } else {
            rc = SXM_E_NOENT;
        }
        CACHE_UNLOCK();
    }
    return rc;
}

/*****************************************************************************//**
 * Extract a list of cuts for a given SID.
 *
 * This function extracts the list of Cuts available in the Deep Cache for a
 * given SID.
 *
 * Items marked as saved in the Deep Cache and as Nav Points are extracted to the
 * user provided memory. Non Nav Point items are ignored here as, by definition,
 * they cannot be navigated to and are thus irrelevant for the purpose of this AP!.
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
INT32 sxm_wbmd_cut_protocol_extract_list(UINT16 sid, UINT16 count, UINT16 *pActCount, SXM_WBMD_CUT *ret) {
    INT32 rc = SXM_E_OK;
    SXM_WBMD_DATA_ENTRY_CACHE *cachePtr = &cutDataCache[sid];
    SXMListEntry *seekPtr;

    *pActCount = 0;
    CACHE_LOCK();
    seekPtr = sxm_list_first(&cachePtr->listNodes);
    while (seekPtr != NULL) {
        SXM_WBMD_DATA_ENTRY* currData = (SXM_WBMD_DATA_ENTRY*)sxm_list_data(seekPtr);
        /* just Deep Cache Data that is a Nav Point should be returned, this represents available cut in the Replay buffer */
        if ((currData->cacheFlag == TRUE) && (currData->data.cutEntry.nav != 0)) {
            /* do not exceed max. count provided by user */
            if (*pActCount == count) {
                rc = SXM_E_RESOURCE;
                break;
            }
            ret[*pActCount] = currData->data.cutEntry;
            *pActCount = (UINT16)(*pActCount + 1);
        }
        seekPtr = sxm_list_next(seekPtr);
    }
    CACHE_UNLOCK();
    return rc;
}

/*****************************************************************************//**
 * Extract count of items in data cache.
 *
 * This function looks at the Deep Cache Cut Table Row for the given SID. For
 * each item found in the Deep Cache, the counter is incremented by 1.
 * The list is searched item by item. If an item is marked as saved in the Deep Cache
 * and it is a Nav Point then the item is counted as available. Non Nav Point items are
 * ignored here as, by definition, they cannot be navigated to and are thus irrelevant
 * for the purpose of this AP!.
 *
 * \param[in] sid    sid for which count of programs extracted
 * \param[in] pCount count of programs available for sid.
 *
 * \retval SXM_E_OK        Data extracted successfully.
 * \retval SXM_E_FAULT     Invalid input to the function.
 *
 ********************************************************************************/
INT32 sxm_wbmd_extract_cut_list_count(UINT16 sid, UINT16 *pCount) {
    INT32 rc = SXM_E_OK;
    SXM_WBMD_DATA_ENTRY_CACHE *cachePtr = &cutDataCache[sid];
    SXMListEntry *seekPtr;

    *pCount = 0;
    CACHE_LOCK();
    seekPtr = sxm_list_first(&cachePtr->listNodes);
    /* search for items in deep cache, these represent items in Replay memory */
    while (seekPtr != NULL) {
        if ((((SXM_WBMD_DATA_ENTRY*)sxm_list_data(seekPtr))->cacheFlag == TRUE) &&
            (((SXM_WBMD_DATA_ENTRY*)sxm_list_data(seekPtr))->data.cutEntry.nav != 0)) {
            *pCount = (UINT16)(*pCount + 1);
        }
        seekPtr = sxm_list_next(seekPtr);
    }
    CACHE_UNLOCK();

    if (*pCount == 0) {
        rc = SXM_E_NOENT;
    }

    return rc;
}

#if !SXM_USE_GEN8

/*****************************************************************************//**
 * Extract an item from the Cut cache by SID/PID.
 *
 * This function extracts Metadata from the selected cache. The Metadata is stored
 * in user-provided memory.
 *
 * \param[in]  sid           sid for entry.
 * \param[in]  pid           pid for entry.
 * \param[out] ret           Pointer to the user-provided memory where Metadata is saved.
 * \param[out] pAssocPGmRef  Pointer to the user-provided memory where program mRef is saved.
 * \param[out] pAssocSGmRef  Pointer to the user-provided memory where segment mRef is saved.
 *
 * \note This is to support Legacy Replay Module, which tracks entries by PID.
 *
 ********************************************************************************/
void sxm_wbmd_get_cut_info(UINT16 sid, UINT32 pid, SXM_WBMD_CUT *ret, UINT32 *pAssocPGmRef, UINT32 *pAssocSGmRef) {
    SXMStatus wbmd_status;

    sxm_wbmd_status(&wbmd_status);

    if (wbmd_status.service == SXM_SERVICE_OK) {
        SXMListEntry *pCurr;
        SXM_WBMD_DATA_ENTRY *pEntry = NULL;
        CACHE_LOCK();
        pCurr = sxm_list_first(&cutDataCache[sid].listNodes);

        while (pCurr != NULL) {
            pEntry = (SXM_WBMD_DATA_ENTRY *)sxm_list_data(pCurr);

            if (pEntry->data.cutEntry.pid == pid) {
                break;
            }
            pCurr = sxm_list_next(pCurr);
        }

        if ((pCurr != NULL) && (pEntry != NULL)) {
            if (ret != NULL) {
                *ret = pEntry->data.cutEntry;
            }
            if (pAssocPGmRef != NULL) {
                *pAssocPGmRef = pEntry->assocPGmRef;
            }
            if (pAssocSGmRef) {
                *pAssocSGmRef = pEntry->assocSGmRef;
            }
        } else {
            if (ret != NULL) {
                memset(ret, 0, sizeof(SXM_WBMD_CUT));
            }
            if (pAssocPGmRef != NULL) {
                *pAssocPGmRef = 0;
            }
            if (pAssocSGmRef != NULL) {
                *pAssocSGmRef = 0;
            }
        }
        CACHE_UNLOCK();
    } else {
        if (ret != NULL) {
            memset(ret, 0, sizeof(SXM_WBMD_CUT));
        }
        if (pAssocPGmRef != NULL) {
            *pAssocPGmRef = 0;
        }
        if (pAssocSGmRef != NULL) {
            *pAssocSGmRef = 0;
        }
    }
    return;
}

#else /* Gen8 only */

/*****************************************************************************//**
 * Extract items associated with the Cut from the Cut cache by Mref.
 *
 * This function extracts Segment and Program Mrefs associated with the selected
 * Cut Mref, if available.
 *
 * \param[in]  mRef          Cut Mref to extract associated MRefs from.
 * \param[out] pAssocPGmRef  Pointer to the user-provided memory where program mRef is saved.
 * \param[out] pAssocSGmRef  Pointer to the user-provided memory where segment mRef is saved.
 *
 * \note    If an associated MRef is not found then the given parameter is set to 0.
 *
 ********************************************************************************/
void sxm_wbmd_get_assoc_info_by_mref(UINT32 mRef, UINT32 *pAssocPGmRef, UINT32 *pAssocSGmRef) {
    SXMStatus wbmd_status;

    sxm_wbmd_status(&wbmd_status);

    if (wbmd_status.service == SXM_SERVICE_OK) {
        UINT16 sid = SXM_GET_MREF_WSID(mRef);
        SXMListEntry *pCurr;
        SXM_WBMD_DATA_ENTRY *pEntry = NULL;
        CACHE_LOCK();
        pCurr = sxm_list_first(&cutDataCache[sid].listNodes);

        while (pCurr != NULL) {
            pEntry = (SXM_WBMD_DATA_ENTRY *)sxm_list_data(pCurr);

            if (pEntry->data.cutEntry.mRef == mRef) {
                break;
            }
            pCurr = sxm_list_next(pCurr);
        }

        if ((pCurr != NULL) && (pEntry != NULL)) {
            if (pAssocPGmRef != NULL) {
                *pAssocPGmRef = pEntry->assocPGmRef;
            }
            if (pAssocSGmRef != NULL) {
                *pAssocSGmRef = pEntry->assocSGmRef;
            }
        } else {
            if (pAssocPGmRef != NULL) {
                *pAssocPGmRef = 0;
            }
            if (pAssocSGmRef != NULL) {
                *pAssocSGmRef = 0;
            }
        }
        CACHE_UNLOCK();
    } else {
        if (pAssocPGmRef != NULL) {
            *pAssocPGmRef = 0;
        }
        if (pAssocSGmRef != NULL) {
            *pAssocSGmRef = 0;
        }
    }
    return;
}
#endif // SXM_USE_GEN8

/*****************************************************************************//**
 * Update the associated Program and Segment Mrefs in data cache.
 *
 * This function is called when a Trigger Indication is received. It looks at
 * the Deep Cache Cut Table Row for the given SID. If the Cut Mref received in the
 * Indication is found, then any valid Program or Segment Mref that may be included
 * in the Trigger Indication must be saved with the Cut data.
 *
 * \param[in] sid       sid received in the Trigger Indication.
 * \param[in] cutMref   Cut Mref received in the Trigger Indication.
 * \param[in] segMref   Segment Mref received in the Trigger Indication.
 * \param[in] progMref  Program Mref received in the Trigger Indication.
 *
 ********************************************************************************/
void sxm_wbmd_cut_update_cache_mref_data(UINT16 sid, UINT32 cutMref, UINT16 segMref, UINT16 progMref) {
    /* clear msgs are not stored so ignore these */
    if (!IS_MREF_CLEAR(cutMref)) {
        SXM_WBMD_DATA_ENTRY_CACHE *cachePtr;
        SXMListEntry *seekPtr;
        cachePtr = &cutDataCache[sid];
        seekPtr = sxm_list_first(&cachePtr->listNodes);
        /* search for items in deep cache, these represent items in Replay memory */
        while (seekPtr != NULL) {
            SXM_WBMD_DATA_ENTRY *pData = (SXM_WBMD_DATA_ENTRY *)sxm_list_data(seekPtr);
            if (pData->mRef == cutMref) {
                /* item found in cache, save any associated Program and Segment MRefs */
                if (!IS_MREF_CLEAR(progMref)) {
                    pData->assocPGmRef = BUILD_MREF(sid, SXM_PGM_MREF_TYPE, progMref);
                }
                if (!IS_MREF_CLEAR(segMref)) {
                    pData->assocSGmRef = BUILD_MREF(sid, SXM_SEG_MREF_TYPE, segMref);
                }
                break;
            }
            seekPtr = sxm_list_next(seekPtr);
        }
    }
    return;
}

/*****************************************************************************//**
 * Update the associated Program and Segment Mrefs in Mref cache.
 *
 * This function is called when a Trigger Indication is received and the Cut Mref data
 * is not found. Any valid Program or Segment Mref that may be included
 * in the Trigger Indication must be saved in the Cache holding Pending Triggers until
 * the corresponding data is received.
 *
 * \param[in] sid       sid received in the Trigger Indication.
 * \param[in] segMref   Segment Mref received in the Trigger Indication.
 * \param[in] progMref  Program Mref received in the Trigger Indication.
 *
 ********************************************************************************/
void sxm_wbmd_cut_update_pending_mref_trigger(UINT16 sid, UINT16 segMref, UINT16 progMref) {
    SXM_WBMD_DATA_ENTRY_CACHE *pHead;

    CACHE_LOCK();
    pHead = &cutDataCache[sid];

    /* clear msgs are not stored so ignore these */

    if (!IS_MREF_CLEAR(progMref)) {
        pHead->mrefMsg[SXM_TRIGGER_CACHE].assocPGmRef = progMref;
    }
    if (!IS_MREF_CLEAR(segMref)) {
        pHead->mrefMsg[SXM_TRIGGER_CACHE].assocSGmRef = segMref;
    }

    CACHE_UNLOCK();
    return;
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
void sxm_wbmd_cut_table_def_au(SXMBitBuff *pkt, WbmdSourceBand band) {

    UNUSED_VAR(band);

    if ((service != NULL) && (service->cutDef != NULL)) {
        int rc = sxm_wbmd_util_table_def_au(pkt, service->cutDef);
        if (SXM_E_OK == rc) {

            /* Is it a new cut definition table ? */
            if (cutTabVer(service) != service->cutDef->tdver) {
                /* update the new version number */
                cutTabVer(service) = service->cutDef->tdver;
                /* new cut definition table, need to update C file */
                BITSET(service->wbmdCutCycleSectionUpdate, WBMD_CUT_SECTION_CUT_DEF_TAB_OFFSET);
                DEBUG_PKT("Cut Table Update bit set");

                SXM_WBMD_CUT_LOG_DEFINITION_DATA_COMPLETE(service->cutDef->tdver);
            }
        } else {
            ERROR_PKT("Cut Table Definition processing failed");
        }
    }

    return;
}

/*****************************************************************************//**
 * Decode AU data for a Table Def message.
 *
 * This function extracts the Exteneded Cut Table Definition for this service.
 *
 * \param[in] pkt   Pointer to the bit buffer containing the AU data.
 * \param[in] band  The data source band
 *
 ********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
void sxm_wbmd_ext_cut_table_def_au(SXMBitBuff *pkt, WbmdSourceBand band) {

    UNUSED_VAR(band);

    if ((service != NULL) && (service->cutDef != NULL)) {
        int rc = sxm_wbmd_util_table_def_au(pkt, service->extCutDef);
        if (SXM_E_OK == rc) {

            /* Is it a new extended cut definition table ? */
            if (extCutTabVer(service) != service->extCutDef->tdver) {
                /* update the new version number */
                extCutTabVer(service) = service->extCutDef->tdver;
                /* new cut definition table, need to update C file */
                BITSET(service->wbmdCutCycleSectionUpdate, WBMD_EXT_CUT_SECTION_CUT_DEF_TAB_OFFSET);
                DEBUG_PKT("Extended Cut Table Update bit set");

                SXM_WBMD_EXT_CUT_LOG_DEFINITION_DATA_COMPLETE(service->extCutDef->tdver);
            }
        } else {
            ERROR_PKT("Extended Cut Table Definition processing failed");
        }
    }

    return;
}
#endif

/*****************************************************************************//**
 * The callback for each stashed item
 * \param[in] pEntry  the entry to be pushed
 ********************************************************************************/
static void sxm_wbmd_cut_push_stashed_callback(const SXM_WBMD_DATA_ENTRY *pEntry) {
    const SXM_WBMD_CUT * const pCutEntry = &pEntry->data.cutEntry;
    /* if the ephemeral bit is set and this is not a repeat then report immediately,
    * do not wait for Trigger */
    if ((ISBITSET(pCutEntry->valid, SXM_WBMD_CUT_EPHEMERAL_VALID)) &&
        (pCutEntry->ephemeral == TRUE) && (service->ds.request != NULL)) {
        /* since this is the latest Cut received, save in the Notification cache as if a trigger
        was received. This makes it possible for an application to retrieve this information
        later if needed */
        sxm_wbmd_send_message((void *)&pCutEntry->mRef, sizeof(UINT32), WBMD_EPHEMERAL_MSG);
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
void sxm_wbmd_cut_table_entry_au(SXMBitBuff *pkt, WbmdSourceBand band) {
    INT32 rc = SXM_E_OK;
    UNUSED_VAR(band);

    /* service not running, stop */
    if (service == NULL) {
        ERROR_PKT("Service memory undefined");
    }
    /* Is the cut definition table missing ? */
    else if (service->cutDef == NULL) {
        DEBUG_PKT("Cut service table definition missing");
    }
    /* if no def labels, stop */
    else if (service->cutDef->lbno == 0) {
        DEBUG_PKT("Service Table Def undefined");
    } else {
        UINT8 tdver;
        NEXT_TO(UINT8, tdver, SXM_WBMD_TDVER_SIZE);
        /* versions of def table must same as version  specified in data au to process otherwise bail */
        if (tdver != service->cutDef->tdver) {
            WARN_PKT("Cut Table Definition Version (%u) "
                     "!= Table Entry Definition Version (%u)",
                     service->cutDef->tdver, tdver);
        }
        /* check for atomic fields, these should be absent for Cut Table */
        else if (FLAG()) {
            ERROR_PKT("Invalid Atomic Fields present (tdver: %u)", tdver);
        }
        /* initialize the list */
        else if (sxm_list_create(&service->tmpEntryList, SXM_LIST_PREALLOCATED) != SXM_E_OK) {
            ERROR_PKT("Failed to initialize the list (tdver: %u)", tdver);
        }

        else if (sxm_list_create(&service->tmpSFEntryList, SXM_LIST_PREALLOCATED) != SXM_E_OK) {
            ERROR_PKT("Failed to initialize the SF list (tdver: %u)", tdver);
        } else {
            /* as long as there is sufficient data for at least one cut, then read the data */
            DEBUG_PKT("Begin Cut Decoding (tdver: %u)", tdver);
            while (((pkt->e - pkt->b) >= SXM_WBMD_CUT_AU_MIN_SIZE) && (rc == SXM_E_OK)) {
                INT32 labelCount;
                SXM_WBMD_CUT *pCutEntry = &service->tempEntry.data.cutEntry;
                ushort wsid = 0;

                /* required for robust signature calculation also sets cutEntry.valid to 0 (nothing found) */
                memset(pCutEntry, 0, sizeof(*pCutEntry));

                /* decode a Cut, number of fields to decode is based on the Table Definition
                   received on CARID0 */
                DEBUG_PKT("lbno: %d, tdver: %u", service->cutDef->lbno, tdver);
                for (labelCount = 0; (labelCount < service->cutDef->lbno) && (rc == SXM_E_OK); ++labelCount) {
                    TdsLabel *lbl = &service->cutDef->label[labelCount];
                    /* decode each field based on its Metadata ID (MI) in the Table Definition */
                    DEBUG_PKT("tdver: %u, idx:%04d lbid:%04d lbtype:%d dtype:%d",
                              tdver, labelCount, lbl->lbid, lbl->lbtype, lbl->dtype);

                    switch ((WbmdCutMetadataIndex)lbl->lbid) {
                        /****************************/
                        /* MI-0: MRef               */
                        /****************************/
                        case WBMD_CUT_MREF_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&service->tempEntry.mRef, sizeof(UINT32), 0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid MREF Field (tdver: %u) (%s)", tdver, sxm_sdk_format_result(rc));
                                }
                                /* make sure this is a Cut Mref before saving */
                                else if (SXM_GET_MREF_TYPE(service->tempEntry.mRef) != SXM_CUT_MREF_TYPE) {
                                    /* if the wrong Mref type is received then run callback for diagnostic purposes
                                       and then exit as this message is bad */
                                    ERROR_PKT("Invalid type of Table Entry (tdver: %u, type: %u, MREF: 0x%x)",
                                              tdver, SXM_GET_MREF_TYPE(service->tempEntry.mRef), service->tempEntry.mRef);
                                    sxm_wbmd_protocol_diagnostic(SXM_WBMD_ERROR_BAD_CUT_MREF);
                                    rc = SXM_E_ERROR;
                                } else {
                                    int transId = SXM_GET_MREF_TRANSID(service->tempEntry.mRef);
                                    wsid = SXM_GET_MREF_WSID(service->tempEntry.mRef);

                                    if (transId == 0) {
                                        ERROR_PKT("Detected TransactionID = %d in CutTableEntry (MRef: 0x%x, tdver: %u)",
                                                  transId, service->tempEntry.mRef, tdver);
                                    }
                                    if (IS_WBSID_RESERVED(wsid)) {
                                        ERROR_PKT("Detected invalid WSID (%u) in CutTableEntry (MRef: 0x%x, tdver: %u)",
                                                  wsid, service->tempEntry.mRef, tdver);
                                    }
                                    pCutEntry->mRef = service->tempEntry.mRef;
                                    BITSET(pCutEntry->valid, SXM_WBMD_CUT_MREF_VALID);
                                    DEBUG_PKT("Set CUT MREF field (MREF: 0x%x, tdver: %u)",
                                              pCutEntry->mRef, tdver);
                                }
                            } else {
                                service->tempEntry.mRef = 0U;
                                /* mandatory field missing */
                                ERROR_PKT("Mandatory MREF field is missing (tdver: %u)", tdver);
                                rc = SXM_E_ERROR;
                            }
                            break;
                            /****************************/
                            /* MI-1: IPFlag             */
                            /****************************/
                        case WBMD_CUT_IPFLAG_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pCutEntry->ipFlag, sizeof(UINT8), 0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid IPFLAG Field (MREF: 0x%x, tdver: %u) (%s)",
                                              pCutEntry->mRef, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pCutEntry->valid, SXM_WBMD_CUT_IPFLAG_VALID);
                                    DEBUG_PKT("Set IPFLAG field (MREF: 0x%x, tdver: %u, ipFlag: %u)",
                                              pCutEntry->mRef, tdver, pCutEntry->ipFlag);
                                }
                            }
                            break;
                            /****************************/
                            /* MI-2: NavHint            */
                            /****************************/
                        case WBMD_CUT_NAV_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pCutEntry->nav, sizeof(UINT8), 0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid NAV HINT Field (MREF: 0x%x, tdver: %u) (%s)",
                                              pCutEntry->mRef, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pCutEntry->valid, SXM_WBMD_CUT_NAV_VALID);
                                    DEBUG_PKT("Set NAV HINT field (MREF: 0x%x, tdver: %u, nav: %u)",
                                              pCutEntry->mRef, tdver, pCutEntry->nav);
                                }
                            }
                            break;
                            /****************************/
                            /* MI-3: CutSongID          */
                            /****************************/
                        case WBMD_CUT_PID_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pCutEntry->pid, sizeof(UINT32), 0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid PID Field (MREF: 0x%x, tdver: %u) (%s)",
                                              pCutEntry->mRef, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    if (SXM_E_OK == sxm_decode_pid(pCutEntry->pid, &pCutEntry->dpid)) {
                                        BITSET(pCutEntry->valid, SXM_WBMD_CUT_PID_VALID);
                                        DEBUG_PKT("Set PID and DPID fields (MREF: 0x%x, tdver: %u, PID: %u)",
                                                  pCutEntry->mRef, tdver, pCutEntry->pid);
                                    }
                                }
                            }
                            break;
                            /****************************/
                            /* MI-4: CutSongName        */
                            /****************************/
                        case WBMD_CUT_SONG_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pCutEntry->song[0], sizeof(char),
                                              SXM_WBMD_CUT_SONG_SIZE, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid SONG NAME Field (MREF: 0x%x, tdver: %u) (%s)",
                                              pCutEntry->mRef, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pCutEntry->valid, SXM_WBMD_CUT_SONG_VALID);
                                    DEBUG_PKT("Set SONG NAME field (MREF: 0x%x, tdver: %u, Song Name: %s)",
                                              pCutEntry->mRef, tdver, pCutEntry->song);
                                }
                            }
                            break;
                            /****************************/
                            /* MI-5: CutArtistName      */
                            /****************************/
                        case WBMD_CUT_ARTIST_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pCutEntry->artist[0], sizeof(char),
                                              SXM_WBMD_CUT_ARTIST_SIZE, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid ARTIST NAME Field (MREF: 0x%x, tdver: %u) (%s)",
                                              pCutEntry->mRef, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pCutEntry->valid, SXM_WBMD_CUT_ARTIST_VALID);
                                    DEBUG_PKT("Set ARTIST NAME field (MREF: 0x%x, tdver: %u, ArtistName: %s)",
                                              pCutEntry->mRef, tdver, pCutEntry->artist);
                                }
                            }
                            break;
                            /****************************/
                            /* MI-6: CutArtistID        */
                            /****************************/
                        case WBMD_CUT_ARTISTID_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pCutEntry->artistID, sizeof(UINT32),
                                              0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid ARTIST ID Field (MREF: 0x%x, tdver: %u) (%s)",
                                              pCutEntry->mRef, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pCutEntry->valid, SXM_WBMD_CUT_ARTISTID_VALID);
                                    DEBUG_PKT("Set ARTIST ID field (MREF: 0x%x, tdver: %u, ArtistID: %u)",
                                              pCutEntry->mRef, tdver, pCutEntry->artistID);
                                }
                            }
                            break;
                            /****************************/
                            /* MI-7: CutAlbumName       */
                            /****************************/
                        case WBMD_CUT_ALBUM_MI:
                            if (FLAG()) {

                                rc = NEXT_TDS(&pCutEntry->album[0], sizeof(char),
                                              SXM_WBMD_CUT_ALBUM_SIZE, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid ALBUM NAME Field (MREF: 0x%x, tdver: %u) (%s)",
                                              pCutEntry->mRef, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pCutEntry->valid, SXM_WBMD_CUT_ALBUM_VALID);
                                    DEBUG_PKT("Set ALBUM NAME field (MREF: 0x%x, tdver: %u, AlbumName: %s)",
                                              pCutEntry->mRef, tdver, pCutEntry->album);
                                }
                            }
                            break;
                            /****************************/
                            /* MI-8: CutInfo            */
                            /****************************/
                        case WBMD_CUT_INFO_MI:
                            if (FLAG()) {

                                rc = NEXT_TDS(&pCutEntry->info[0], sizeof(char),
                                              SXM_WBMD_CUT_INFO_SIZE, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid INFO Field (MREF: 0x%x, tdver: %u) (%s)",
                                              pCutEntry->mRef, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pCutEntry->valid, SXM_WBMD_CUT_INFO_VALID);
                                    DEBUG_PKT("Set INFO field (MREF: 0x%x, tdver: %u, Info: %s)",
                                              pCutEntry->mRef, tdver, pCutEntry->info);
                                }
                            }
                            break;
                            /****************************/
                            /* MI-10: CutScore          */
                            /****************************/
                        case WBMD_CUT_SCORE_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pCutEntry->score[0], sizeof(char),
                                              SXM_WBMD_CUT_SCORE_SIZE, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid SCORE Field (MREF: 0x%x, tdver: %u) (%s)",
                                              pCutEntry->mRef, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pCutEntry->valid, SXM_WBMD_CUT_SCORE_VALID);
                                    DEBUG_PKT("Set SCORE field (MREF: 0x%x, tdver: %u, Score: %s)",
                                              pCutEntry->mRef, tdver, pCutEntry->score);
                                }
                            }
                            break;
                            /****************************/
                            /* MI-11: CutPromoKey       */
                            /****************************/
                        case WBMD_CUT_PROMOPASS_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pCutEntry->promoKey, sizeof(UINT16),
                                              0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid PROMO KEY Field (MREF: 0x%x, tdver: %u) (%s)",
                                              pCutEntry->mRef, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pCutEntry->valid, SXM_WBMD_CUT_PROMOKEY_VALID);
                                    DEBUG_PKT("Set PROMO KEY field (MREF: 0x%x, tdver: %u, PromoKey: %u)",
                                              pCutEntry->mRef, tdver, pCutEntry->promoKey);
                                }
                            }
                            break;
                            /****************************/
                            /* MI-12: Ephemeral         */
                            /****************************/
                        case WBMD_CUT_EPHEMERAL_MI:
                            if (FLAG()) {
                                NEXT_TO(UINT8, pCutEntry->ephemeral, lbl->lbsize);
                                pCutEntry->ephemeral = (pCutEntry->ephemeral == 1) ? TRUE : FALSE;
                                BITSET(pCutEntry->valid, SXM_WBMD_CUT_EPHEMERAL_VALID);
                                DEBUG_PKT("Set EPHEMERAL field (MREF: 0x%x, tdver: %u, "
                                          "Ephemeral: %u)", pCutEntry->mRef, tdver,
                                          pCutEntry->ephemeral);
                            }
                            break;
                            /****************************/
                            /* MI-13:  cflags           */
                            /****************************/
                        case WBMD_CUT_CFLAGS_MI:
                            if (FLAG()) {
                                NEXT_TO(UINT8, pCutEntry->cflags, lbl->lbsize);
                                BITSET(pCutEntry->valid, SXM_WBMD_CUT_CFLAGS_VALID);
                                DEBUG_PKT("Set CFLAGS field (MREF: 0x%x, tdver: %u, "
                                          "cflags: %u)", pCutEntry->mRef, tdver,
                                          pCutEntry->cflags);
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
                                          " MREF: 0x%x (%s)", lbl->lbid, tdver, pCutEntry->mRef,
                                          sxm_sdk_format_result(rc));
                                break;
                            }
                            DEBUG_PKT("Skipped unknown Label ID %u (tdver: %u, MREF: 0x%x)",
                                      lbl->lbid, tdver, pCutEntry->mRef);
                            break;
                    }
                }

                if ((pkt->err == 0) && (rc == SXM_E_OK)) {
                    if (!IS_WBSID_RESERVED(wsid)) {
                        SXM_WBMD_CUT_LOG_ENTRY_ROW(pCutEntry->mRef);

                        /* when done processing a segment store in cache */
                        service->tempEntry.sig = sxm_crc32_calculate(pCutEntry, sizeof(*pCutEntry));
                        rc = sxm_wbmd_check_data_cache(&cutDataCache[0], &service->tempEntry);
                        if (rc == SXM_E_OK) {

                            /* if have the same mref just update data for existing entry */
                            if (!sxm_wbmd_update_data_cache_entry_if_same_mref(&cutDataCache[0], &service->tempEntry)) {

#if (SXM_USE_GEN8)
                                BOOL bIsSidSF;
                                UINT16 sid;
#endif
                                SXM_WBMD_DATA_ENTRY *pEntry =
                                    (SXM_WBMD_DATA_ENTRY*)sxm_list_allocate(sizeof(SXM_WBMD_DATA_ENTRY));

                                if (pEntry != NULL) {
                                    *pEntry = service->tempEntry;


#if (SXM_USE_GEN8)
                                    sid = SXM_GET_MREF_WSID(pEntry->mRef);

                                    /* see if any entries are SF entries */
                                    bIsSidSF = sxm_is_sid_in_sf_list(sid);
                                    /* if this is an SF entry then save in SF entry list */
                                    if (bIsSidSF == TRUE) {
                                        rc = sxm_list_add(&service->tmpSFEntryList, pEntry, FALSE, NULL);
                                    }
                                    /* if not an SF entry then save in generic entry list */
                                    else {
                                        rc = sxm_list_add(&service->tmpEntryList, pEntry, FALSE, NULL);
                                    }
#else 
                                    rc = sxm_list_add(&service->tmpEntryList, pEntry, FALSE, NULL);
#endif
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
                            } else {
                                /* existing entry data updated */
                                sxm_wbmd_perform_entry_updated_callback(service->tempEntry.mRef);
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
                    ERROR_PKT("Cut Table parsing error, label[%u] mi: %d",
                              labelCount - 1, service->cutDef->label[labelCount - 1].lbid);
                    rc = SXM_E_ERROR;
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
                SXM_WBMD_CUT_LOG_ENTRY_TABLE_DATA_COMPLETE(tdver);

                rc = sxm_wbmd_protocol_push_stashed_data(&service->tmpEntryList,
                                                         &cutDataCache[0],
                                                         SHALLOW_CACHE,
                                                         &sxm_wbmd_cut_push_stashed_callback);

                if (rc != SXM_E_OK) {
                    ERROR_PKT("Failed to push stashed items (%s)",
                              sxm_sdk_format_result(rc));
                }

                /* push any unique SF items to the Deep Cache */
                rc = sxm_wbmd_protocol_push_stashed_data(&service->tmpSFEntryList,
                                                         &cutDataCache[0],
                                                         DEEP_CACHE,
                                                         &sxm_wbmd_cut_push_stashed_callback);

                if (rc != SXM_E_OK) {
                    ERROR_PKT("Failed to push stashed SF items (%s)",
                              sxm_sdk_format_result(rc));
                }
            } else {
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

/*****************************************************************************//**
 * Decode AU data for a Table Entry message.
 *
 * This function extracts the Table Entry for this service.
 *
 * \param[in] pkt   Pointer to the bit buffer containing the AU data.
 * \param[in] band  The data source band
 *
 ********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
void sxm_wbmd_ext_cut_table_entry_au(SXMBitBuff *pkt, WbmdSourceBand band) {

    INT32 rc = SXM_E_OK;
    UNUSED_VAR(band);

    /* service not running, stop */
    if (service == NULL) {
        ERROR_PKT("Service memory undefined");
    }
    /* Is the extended cut definition table missing ? */
    else if (service->extCutDef == NULL) {
        DEBUG_PKT("Extended Cut service table definition missing");
    }
    /* if no def labels, stop */
    else if (service->extCutDef->lbno == 0) {
        DEBUG_PKT("Extended Cut Table Def undefined");
    } else {
        UINT8 tdver;
        NEXT_TO(UINT8, tdver, SXM_WBMD_TDVER_SIZE);
        /* versions of def table must same as version  specified in data au to process otherwise bail */
        if (tdver != service->extCutDef->tdver) {
            WARN_PKT("Extended Cut Table Definition Version (%u) "
                     "!= Table Entry Definition Version (%u)",
                     service->extCutDef->tdver, tdver);
        }
        /* check for atomic fields, these should be absent for Cut Table */
        else if (FLAG()) {
            ERROR_PKT("Invalid Atomic Fields present (tdver: %u)", tdver);
        }
        /* initialize the list */
        else if (sxm_list_create(&service->tmpEntryList, SXM_LIST_PREALLOCATED) != SXM_E_OK) {
            ERROR_PKT("Failed to initialize the list (tdver: %u)", tdver);
        }
        /* initialize the list */
        else {
            UINT32 playTime = 0;
            INT32 cutEntrySaveCount = 0;
            BOOL firstEntryStatus = TRUE;
            SXMListEntry *pListEntry;

            while (((pkt->e - pkt->b) >= SXM_WBMD_EXT_CUT_AU_MIN_SIZE) && (rc == SXM_E_OK)) {
                INT32 labelCount;
                SXM_WBMD_EXT_CUT *pExtCutEntry = &service->tempExtEntry.extData.extCutEntry;
                /* required for robust signature calculation also sets cutEntry.valid to 0 (nothing found) */
                memset(pExtCutEntry, 0, sizeof(*pExtCutEntry));

                /* decode a Cut, number of fields to decode is based on the Table Definition
                               received on CARID0 */
                DEBUG_PKT("lbno: %d, tdver: %u", service->extCutDef->lbno, tdver);
                for (labelCount = 0; (labelCount < service->extCutDef->lbno) && (rc == SXM_E_OK); ++labelCount) {
                    TdsLabel *lbl = &service->extCutDef->label[labelCount];
                    /* decode each field based on its Metadata ID (MI) in the Table Definition */
                    DEBUG_PKT("tdver: %u, idx:%04d lbid:%04d lbtype:%d dtype:%d",
                              tdver, labelCount, lbl->lbid, lbl->lbtype, lbl->dtype);

                    switch ((WbmdExtCutMetadataIndex)lbl->lbid) {
                        /****************************/
                        /* MI-0: PLAYTIME               */
                        /****************************/
                        case WBMD_EXT_CUT_PLAYTIME_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&playTime, sizeof(UINT32), 0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid PlayTime Field (tdver: %u) (%s)", tdver, sxm_sdk_format_result(rc));
                                } else {
                                    service->tempExtEntry.playTime = playTime;
                                    pExtCutEntry->playTime = playTime;
                                    BITSET(pExtCutEntry->valid, SXM_WBMD_EXT_CUT_PLAYTIME_VALID);
                                    firstEntryStatus = FALSE;
                                    DEBUG_PKT("Set EXT CUT PlayTime field (PlayTime: 0x%x, tdver: %u)",
                                              pExtCutEntry->playTime, tdver);
                                }
                            } else {
                                /* Is the mandatory field missing for the first entry ? */
                                if (firstEntryStatus == TRUE) {
                                    ERROR_PKT("Mandatory PlayTime field is missing for first entry (tdver: %u) (%s)", tdver, sxm_sdk_format_result(rc));
                                    rc = SXM_E_ERROR;
                                } else {
                                    /* get the playTime from the previous entry */
                                    service->tempExtEntry.playTime = playTime;
                                    pExtCutEntry->playTime = playTime;
                                    BITSET(pExtCutEntry->valid, SXM_WBMD_EXT_CUT_PLAYTIME_VALID);
                                    DEBUG_PKT("Previous EXT CUT PlayTime field (PlayTime: 0x%x, tdver: %u)",
                                              pExtCutEntry->playTime, tdver);
                                }
                            }
                            break;
                            /****************************/
                            /* MI-1: ESID               */
                            /****************************/
                        case WBMD_EXT_CUT_ESID_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&service->tempExtEntry.eSid, sizeof(service->tempExtEntry.eSid), 0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid ESID Field (tdver: %u) (%s)", tdver, sxm_sdk_format_result(rc));
                                } else {
                                    pExtCutEntry->eSid = service->tempExtEntry.eSid;
                                    BITSET(pExtCutEntry->valid, SXM_WBMD_EXT_CUT_ESID_VALID);
                                    DEBUG_PKT("Set EXT CUT ESID field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u)",
                                              pExtCutEntry->playTime, pExtCutEntry->eSid, tdver);
                                }
                            } else {
                                service->tempExtEntry.eSid = 0U;
                                /* mandatory field missing */
                                ERROR_PKT("Mandatory ESID field is missing (tdver: %u) (%s)", tdver, sxm_sdk_format_result(rc));
                                rc = SXM_E_ERROR;
                            }
                            break;
                            /****************************/
                            /* MI-2: PlayPoint             */
                            /****************************/
                        case WBMD_EXT_CUT_PLAYPOINT_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pExtCutEntry->playPoint, sizeof(UINT8), 0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid PLAYPOINT field (PlayTime: 0x%x, ESID: 0x%x, PLAYPOINT: 0x%x, tdver: %u) (%s)",
                                              pExtCutEntry->playTime, pExtCutEntry->eSid,
                                              pExtCutEntry->playPoint, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pExtCutEntry->valid, SXM_WBMD_EXT_CUT_PLAYPOINT_VALID);
                                    DEBUG_PKT("Set PLAYPOINT field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u, PLAYPOINT: %u)",
                                              pExtCutEntry->playTime, pExtCutEntry->eSid, tdver, pExtCutEntry->playPoint);
                                }
                            }
                            break;
                            /****************************/
                            /* MI-3: CutSongID          */
                            /****************************/
                        case WBMD_EXT_CUT_PID_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pExtCutEntry->pid, sizeof(UINT32), 0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid PID Field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u) (%s)",
                                              pExtCutEntry->playTime, pExtCutEntry->eSid, tdver,
                                              sxm_sdk_format_result(rc));
                                } else {
                                    if (SXM_E_OK == sxm_decode_pid(pExtCutEntry->pid, &pExtCutEntry->dpid)) {
                                        BITSET(pExtCutEntry->valid, SXM_WBMD_EXT_CUT_PID_VALID);
                                        DEBUG_PKT("Set PID and DPID fields (PlayTime: 0x%x, ESID: 0x%x, tdver: %u, PID: %u)",
                                                  pExtCutEntry->playTime, pExtCutEntry->eSid, tdver, pExtCutEntry->pid);
                                    }
                                }
                            }
                            break;
                            /****************************/
                            /* MI-4: CutSongName        */
                            /****************************/
                        case WBMD_EXT_CUT_SONG_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pExtCutEntry->song[0], sizeof(char),
                                              SXM_WBMD_CUT_SONG_SIZE, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid SONG NAME Field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u) (%s)",
                                              pExtCutEntry->playTime, pExtCutEntry->eSid, tdver,
                                              sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pExtCutEntry->valid, SXM_WBMD_EXT_CUT_SONG_VALID);
                                    DEBUG_PKT("Set SONG NAME field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u, Song Name: %s)",
                                              pExtCutEntry->playTime, pExtCutEntry->eSid, tdver, pExtCutEntry->song);
                                }
                            }
                            break;
                            /****************************/
                            /* MI-5: CutArtistName      */
                            /****************************/
                        case WBMD_EXT_CUT_ARTIST_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pExtCutEntry->artist[0], sizeof(char),
                                              SXM_WBMD_CUT_ARTIST_SIZE, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid ARTIST NAME Field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u) (%s)",
                                              pExtCutEntry->playTime, pExtCutEntry->eSid, tdver,
                                              sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pExtCutEntry->valid, SXM_WBMD_EXT_CUT_ARTIST_VALID);
                                    DEBUG_PKT("Set ARTIST NAME field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u, ArtistName: %s)",
                                              pExtCutEntry->playTime, pExtCutEntry->eSid, tdver, pExtCutEntry->artist);
                                }
                            }
                            break;
                            /****************************/
                            /* MI-6: CutArtistID        */
                            /****************************/
                        case WBMD_EXT_CUT_ARTISTID_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pExtCutEntry->artistID, sizeof(UINT32),
                                              0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid ARTIST ID Field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u) (%s)",
                                              pExtCutEntry->playTime, pExtCutEntry->eSid, tdver,
                                              sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pExtCutEntry->valid, SXM_WBMD_EXT_CUT_ARTISTID_VALID);
                                    DEBUG_PKT("Set ARTIST ID field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u, ArtistID: %u)",
                                              pExtCutEntry->playTime, pExtCutEntry->eSid, tdver, pExtCutEntry->artistID);
                                }
                            }
                            break;
                            /****************************/
                            /* MI-7: CutAlbumName       */
                            /****************************/
                        case WBMD_EXT_CUT_ALBUM_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pExtCutEntry->album[0], sizeof(char),
                                              SXM_WBMD_CUT_ALBUM_SIZE, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid ALBUM NAME Field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u) (%s)",
                                              pExtCutEntry->playTime, pExtCutEntry->eSid, tdver,
                                              sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pExtCutEntry->valid, SXM_WBMD_EXT_CUT_ALBUM_VALID);
                                    DEBUG_PKT("Set ALBUM NAME field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u, AlbumName: %s)",
                                              pExtCutEntry->playTime, pExtCutEntry->eSid, tdver, pExtCutEntry->album);
                                }
                            }
                            break;
                            /****************************/
                            /* MI-8: CutInfo            */
                            /****************************/
                        case WBMD_EXT_CUT_INFO_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pExtCutEntry->info[0], sizeof(char),
                                              SXM_WBMD_CUT_INFO_SIZE, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid INFO Field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u) (%s)",
                                              pExtCutEntry->playTime, pExtCutEntry->eSid, tdver,
                                              sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pExtCutEntry->valid, SXM_WBMD_EXT_CUT_INFO_VALID);
                                    DEBUG_PKT("Set INFO field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u, Info: %s)",
                                              pExtCutEntry->playTime, pExtCutEntry->eSid, tdver, pExtCutEntry->info);
                                }
                            }
                            break;
                            /****************************/
                            /* MI-9: CutScore          */
                            /****************************/
                        case WBMD_EXT_CUT_SCORE_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pExtCutEntry->score[0], sizeof(char),
                                              SXM_WBMD_CUT_SCORE_SIZE, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid SCORE Field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u) (%s)",
                                              pExtCutEntry->playTime, pExtCutEntry->eSid, tdver,
                                              sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pExtCutEntry->valid, SXM_WBMD_EXT_CUT_SCORE_VALID);
                                    DEBUG_PKT("Set SCORE field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u, Score: %s)",
                                              pExtCutEntry->playTime, pExtCutEntry->eSid, tdver, pExtCutEntry->score);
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
                                          " ESID: 0x%x (%s)", lbl->lbid, tdver, pExtCutEntry->eSid,
                                          sxm_sdk_format_result(rc));
                                break;
                            }
                            DEBUG_PKT("Skipped unknown Label ID %u (tdver: %u, PlayTime: 0x%x, ESID: 0x%x)",
                                      lbl->lbid, tdver, pExtCutEntry->playTime, pExtCutEntry->eSid);
                            break;
                    }
                }

                /* Was an extended cut row successfully parsed ? */
                if ((pkt->err == 0) && (rc == SXM_E_OK)) {

                    /* YES --- got a successful parsed extended cut row */
                    SXM_WBMD_EXT_CUT_LOG_ENTRY_ROW(pExtCutEntry->playTime, pExtCutEntry->eSid);

                    /* calculate a signature for this entry for easier comparsion with other entry in the cache  */
                    service->tempExtEntry.sig = sxm_crc32_calculate(pExtCutEntry, sizeof(*pExtCutEntry));

                    /* Is the entry currently stored in the cache ? */
                    rc = sxm_wbmd_check_ext_data_cache(&extCutDataCache[0], service->tempExtEntry.eSid, service->tempExtEntry.sig);

                    if (rc == SXM_E_OK) {

                        SXM_WBMD_EXT_DATA_ENTRY *pEntry =
                            (SXM_WBMD_EXT_DATA_ENTRY*)sxm_list_allocate(sizeof(SXM_WBMD_EXT_DATA_ENTRY));

                        if (pEntry != NULL) {
                            *pEntry = service->tempExtEntry;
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
                    } else if (rc == SXM_E_CACHE_DUP) {
                        DEBUG_PKT("Nothing to do, skip it (%s)",
                                  sxm_sdk_format_result(rc));
                        rc = SXM_E_OK;
                    } else {
                        ERROR_PKT("Failed to check the entry existence,"
                                  " abort the process (PlayTime: 0x%x, eSid 0x%x, tdver: %u) (%s)",
                                  pExtCutEntry->playTime, pExtCutEntry->eSid, tdver, sxm_sdk_format_result(rc));
                    }
                } else if (labelCount > 0) {
                    ERROR_PKT("Extended Cut Table parsing error, label[%u] mi: %d",
                              labelCount - 1, service->cutDef->label[labelCount - 1].lbid);
                    rc = SXM_E_ERROR;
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
                SXM_WBMD_EXT_CUT_LOG_ENTRY_TABLE_DATA_COMPLETE(tdver);

                rc = sxm_wbmd_protocol_push_stashed_ext_data(&service->tmpEntryList,
                                                             &extCutDataCache[0],
                                                             &cutEntrySaveCount,
                                                             service->ds.request);
            } 

            DEBUG_PKT("Clean up the intermediate storage (%s)", sxm_sdk_format_result(rc));

            while ((pListEntry = sxm_list_first(&service->tmpEntryList)) != NULL) {
                (void)sxm_list_remove(&service->tmpEntryList, pListEntry);
                sxm_list_free(sxm_list_data(pListEntry));
            }

            sxm_list_destroy(&service->tmpEntryList);
        }
    }

    return;
}
#endif

#if _DEBUG
/*****************************************************************************//**
 * Display row of Cut Table.
 *
 * \param[in] row: Table row to display (= SID).
 *
 ********************************************************************************/
void sxm_wbmd_print_cut_row(UINT16 row) {
    SXM_WBMD_DATA_ENTRY_CACHE *cachePtr = &cutDataCache[row];
    SXMListEntry *seekPtr = sxm_list_first(&cachePtr->listNodes);
    INT32 count = 0;
    SXM_WBMD_DATA_ENTRY displayData;

    sxm_printf("**************Data Cache Row %d *************\n", row);
    while (seekPtr != NULL) {
        count++;
        displayData = *(SXM_WBMD_DATA_ENTRY*)sxm_list_data(seekPtr);
        sxm_printf("\nEntry #%d\n", count);
        sxm_printf("mRef: %d\n"
                   "Artist: %s\n"
                   "Song: %s\n"
                   "CacheFlag = %d\n"
                   "CacheAge = %d\n"
                   "PID = %d\n",
                   displayData.mRef,
                   displayData.data.cutEntry.artist,
                   displayData.data.cutEntry.song,
                   displayData.cacheFlag,
                   displayData.cacheAge,
                   displayData.data.cutEntry.pid);
        seekPtr = sxm_list_next(seekPtr);
    }
    return;
}

#endif 

#if _TEST_CUT_TABLE
/*****************************************************************************//**
 * Test function
 ********************************************************************************/
static void sxm_wbmd_cache_test(void) {
    SXM_WBMD_DATA_ENTRY_CACHE *cachePtr;
    SXM_WBMD_DATA_ENTRY *newPtr;
    SXM_WBMD_DATA_ENTRY *currPtr;
    SXMListEntry *seekPtr;
    INT32 rc;
    INT32 row1;
    INT32 row2;
    ushort favList1[20] = { 20, 5, 0x10d, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 };

    /* create a list of Smart Favorites */
//    rc = sxm_sxi_chan_attrib_list(1, 3, favList1);

    row1 = 40;

    /* create entry 1 */
    newPtr = (SXM_WBMD_DATA_ENTRY *)calloc(1, sizeof(SXM_WBMD_DATA_ENTRY));
    if (newPtr != NULL) {
        strcpy(newPtr->data.cutEntry.artist, "Smart Fav Artist 1");
        strcpy(newPtr->data.cutEntry.song, "Smart Fav Song 1");
        newPtr->mRef = BUILD_MREF(row1, 0, 0x0001);
        newPtr->data.cutEntry.mRef = newPtr->mRef;
        newPtr->assocPGmRef = BUILD_MREF(row1, 2, 0xd678);
        newPtr->cacheFlag = TRUE;
        newPtr->data.cutEntry.pid = 1;
        newPtr->data.cutEntry.valid = 0xFF;
        newPtr->sig = sxm_crc32_calculate((byte *)&newPtr->data.cutEntry, sizeof(SXM_WBMD_DATASTORE_TYPE));
        sxm_wbmd_save_data_cache(cutDataCache, newPtr, FALSE, SHALLOW_CACHE);
        cachePtr = &cutDataCache[row1];
        seekPtr = sxm_list_first(&cachePtr->listNodes);
        currPtr = (SXM_WBMD_DATA_ENTRY *)seekPtr->data;
        currPtr->cacheFlag = TRUE;
        currPtr->assocPGmRef = 1;
        currPtr->assocSGmRef = 1;
    }
    /* create entry 2 */
    newPtr = (SXM_WBMD_DATA_ENTRY *)calloc(1, sizeof(SXM_WBMD_DATA_ENTRY));
    if (newPtr != NULL) {
        strcpy(newPtr->data.cutEntry.artist, "Smart Fav Artist 2");
        strcpy(newPtr->data.cutEntry.song, "Smart Fav Song 2");
        newPtr->mRef = BUILD_MREF(row1, 0, 0x0002);
        newPtr->data.cutEntry.mRef = newPtr->mRef;
        newPtr->data.cutEntry.pid = 2;
        newPtr->data.cutEntry.nav = TRUE;
        newPtr->data.cutEntry.valid = 0xFF;
        newPtr->sig = sxm_crc32_calculate((byte *)&newPtr->data, sizeof(SXM_WBMD_DATASTORE_TYPE));
        sxm_wbmd_save_data_cache(cutDataCache, newPtr, FALSE, SHALLOW_CACHE);
        cachePtr = &cutDataCache[row1];
        seekPtr = sxm_list_first(&cachePtr->listNodes);
        currPtr = (SXM_WBMD_DATA_ENTRY *)seekPtr->data;
        currPtr->cacheFlag = TRUE;
        currPtr->assocPGmRef = 2;
        currPtr->assocSGmRef = 2;
    }
    /* create entry 3 */
    newPtr = (SXM_WBMD_DATA_ENTRY *)calloc(1, sizeof(SXM_WBMD_DATA_ENTRY));
    if (newPtr != NULL) {
        strcpy(newPtr->data.cutEntry.artist, "Smart Fav Artist 3");
        strcpy(newPtr->data.cutEntry.song, "Smart Fav Song 3");
        newPtr->mRef = BUILD_MREF(row1, 0, 0x0003);
        newPtr->data.cutEntry.valid = 0xFF;
        newPtr->data.cutEntry.mRef = newPtr->mRef;
        newPtr->data.cutEntry.pid = 3;
        newPtr->sig = sxm_crc32_calculate(&newPtr->data, sizeof(SXM_WBMD_DATASTORE_TYPE));
        sxm_wbmd_save_data_cache(cutDataCache, newPtr, FALSE, SHALLOW_CACHE);
        cachePtr = &cutDataCache[row1];
        seekPtr = sxm_list_first(&cachePtr->listNodes);
        currPtr = (SXM_WBMD_DATA_ENTRY *)seekPtr->data;
        currPtr->cacheFlag = TRUE;
        currPtr->assocPGmRef = 1;
        currPtr->assocSGmRef = 1;
    }
    newPtr = (SXM_WBMD_DATA_ENTRY *)calloc(1, sizeof(SXM_WBMD_DATA_ENTRY));
    if (newPtr != NULL) {
        strcpy(newPtr->data.cutEntry.artist, "Smart Fav Artist 5");
        strcpy(newPtr->data.cutEntry.song, "Smart Fav Song 5");
        newPtr->mRef = BUILD_MREF(row1, 0, 0x0004);
        newPtr->data.cutEntry.mRef = newPtr->mRef;
        newPtr->data.cutEntry.nav = TRUE;
        newPtr->data.cutEntry.pid = 5;
        newPtr->data.cutEntry.valid = 0xFF;
        newPtr->sig = sxm_crc32_calculate(&newPtr->data, sizeof(SXM_WBMD_DATASTORE_TYPE));
        sxm_wbmd_save_data_cache(cutDataCache, newPtr, FALSE, SHALLOW_CACHE);
        cachePtr = &cutDataCache[row1];
        seekPtr = sxm_list_first(&cachePtr->listNodes);
        currPtr = (SXM_WBMD_DATA_ENTRY *)seekPtr->data;
        currPtr->cacheFlag = TRUE;
        currPtr->assocPGmRef = 2;
        currPtr->assocSGmRef = 2;
    }

    newPtr = (SXM_WBMD_DATA_ENTRY *)calloc(1, sizeof(SXM_WBMD_DATA_ENTRY));
    if (newPtr != NULL) {
        strcpy(newPtr->data.cutEntry.artist, "Smart Fav Artist 6");
        strcpy(newPtr->data.cutEntry.song, "Smart Fav Song 6");
        newPtr->mRef = BUILD_MREF(row1, 0, 0x0005);
        newPtr->data.cutEntry.mRef = newPtr->mRef;
        newPtr->data.cutEntry.nav = TRUE;
        newPtr->data.cutEntry.pid = 5;
        newPtr->data.cutEntry.valid = 0xFF;
        newPtr->sig = sxm_crc32_calculate(&newPtr->data, sizeof(SXM_WBMD_DATASTORE_TYPE));
        sxm_wbmd_save_data_cache(cutDataCache, newPtr, FALSE, SHALLOW_CACHE);
        cachePtr = &cutDataCache[row1];
        seekPtr = sxm_list_first(&cachePtr->listNodes);
        currPtr = (SXM_WBMD_DATA_ENTRY *)seekPtr->data;
        currPtr->cacheFlag = TRUE;
        currPtr->assocPGmRef = 1;
        currPtr->assocSGmRef = 1;
    }

    newPtr = (SXM_WBMD_DATA_ENTRY *)calloc(1, sizeof(SXM_WBMD_DATA_ENTRY));
    if (newPtr != NULL) {
        strcpy(newPtr->data.cutEntry.artist, "Smart Fav Artist 7");
        strcpy(newPtr->data.cutEntry.song, "Smart Fav Song 7");
        newPtr->mRef = BUILD_MREF(row1, 0, 0x0006);
        newPtr->data.cutEntry.mRef = newPtr->mRef;
        newPtr->data.cutEntry.pid = 5;
        newPtr->data.cutEntry.valid = 0xFF;
        newPtr->sig = sxm_crc32_calculate(&newPtr->data, sizeof(SXM_WBMD_DATASTORE_TYPE));
        sxm_wbmd_save_data_cache(cutDataCache, newPtr, FALSE, SHALLOW_CACHE);
        cachePtr = &cutDataCache[row1];
        seekPtr = sxm_list_first(&cachePtr->listNodes);
        currPtr = (SXM_WBMD_DATA_ENTRY *)seekPtr->data;
        currPtr->cacheFlag = TRUE;
        currPtr->assocPGmRef = 1;
        currPtr->assocSGmRef = 1;
    }

    newPtr = (SXM_WBMD_DATA_ENTRY *)calloc(1, sizeof(SXM_WBMD_DATA_ENTRY));
    if (newPtr != NULL) {
        strcpy(newPtr->data.cutEntry.artist, "Smart Fav Artist 8");
        strcpy(newPtr->data.cutEntry.song, "Smart Fav Song 8");
        newPtr->mRef = BUILD_MREF(row1, 0, 0x0007);
        newPtr->data.cutEntry.mRef = newPtr->mRef;
        newPtr->data.cutEntry.nav = TRUE;
        newPtr->data.cutEntry.pid = 5;
        newPtr->data.cutEntry.valid = 0xFF;
        newPtr->sig = sxm_crc32_calculate(&newPtr->data, sizeof(SXM_WBMD_DATASTORE_TYPE));
        sxm_wbmd_save_data_cache(cutDataCache, newPtr, FALSE, SHALLOW_CACHE);
        cachePtr = &cutDataCache[row1];
        seekPtr = sxm_list_first(&cachePtr->listNodes);
        currPtr = (SXM_WBMD_DATA_ENTRY *)seekPtr->data;
        currPtr->cacheFlag = TRUE;
        currPtr->assocPGmRef = 1;
        currPtr->assocSGmRef = 1;
    }

    newPtr = (SXM_WBMD_DATA_ENTRY *)calloc(1, sizeof(SXM_WBMD_DATA_ENTRY));
    if (newPtr != NULL) {
        strcpy(newPtr->data.cutEntry.artist, "Smart Fav Artist 9");
        strcpy(newPtr->data.cutEntry.song, "Smart Fav Song 9");
        newPtr->mRef = BUILD_MREF(row1, 0, 0x0008);
        newPtr->data.cutEntry.mRef = newPtr->mRef;
        newPtr->data.cutEntry.pid = 5;
        newPtr->data.cutEntry.valid = 0xFF;
        newPtr->sig = sxm_crc32_calculate(&newPtr->data, sizeof(SXM_WBMD_DATASTORE_TYPE));
        sxm_wbmd_save_data_cache(cutDataCache, newPtr, FALSE, SHALLOW_CACHE);
        cachePtr = &cutDataCache[row1];
        seekPtr = sxm_list_first(&cachePtr->listNodes);
        currPtr = (SXM_WBMD_DATA_ENTRY *)seekPtr->data;
        currPtr->cacheFlag = TRUE;
        currPtr->assocPGmRef = 1;
        currPtr->assocSGmRef = 1;
    }

    sxm_wbmd_print_cut_row(row1);

    //    sxm_wbmd_cut_test();
}

void sxm_cut_test_save_data(void) {

    SXM_WBMD_DATA_ENTRY *newPtr;

    newPtr = (SXM_WBMD_DATA_ENTRY *)calloc(1, sizeof(SXM_WBMD_DATA_ENTRY));
    if (newPtr != NULL) {
        strcpy(newPtr->data.cutEntry.artist, "Smart Fav Artist 9");
        strcpy(newPtr->data.cutEntry.song, "Smart Fav Song 9");
        newPtr->mRef = BUILD_MREF(8, 0, 2345);
        newPtr->data.cutEntry.mRef = newPtr->mRef;
        newPtr->data.cutEntry.pid = 2;
        newPtr->sig = sxm_crc32_calculate((byte *)&newPtr->data, sizeof(SXM_WBMD_DATASTORE_TYPE));
        sxm_wbmd_save_data_cache(cutDataCache, newPtr, FALSE, SHALLOW_CACHE);
    }
    return;
}

/*****************************************************************************//**
 * Test code for TDS Entry.
 ********************************************************************************/
void sxm_test_array(void) {
    /* char testBuff[32]; */
    UINT16 resultBuf[32];
    UINT32 retInt = 0;
    SXMBitBuff pkt;
    byte buff[18] = { 0, 5, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 0, 0, 0, 0 };
    TdsLabel label;

    label.arraymax = 64;
    label.dtype = WBMD_DATA_ARRAY;
    label.lbsize = 16;
    label.lensize = 16;
    sxm_bitbuff_setup(&pkt, buff, 18);
    sxm_tds_read_label(&pkt, resultBuf, sizeof(UINT16), 4, &label);

    /*
    label.dtype = WBMD_DATA_INT;
    label.lbsize = 10;
    testBuff[0] = 0xAA;
    testBuff[1] = 0xA0;
    testBuff[2] = 0xF0;
    testBuff[3] = 0x00;
    sxm_bitbuff_setup(&pkt, (byte *)testBuff, 3);
    sxm_tds_read_label(&pkt, &retInt, sizeof(UINT32), 0, &label);*/
    return;
}

#endif

#endif
