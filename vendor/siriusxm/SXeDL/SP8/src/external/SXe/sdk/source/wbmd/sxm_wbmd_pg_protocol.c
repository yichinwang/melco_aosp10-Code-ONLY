/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
 * \file sxm_wbmd_pg_protocol.c
 * \author Victor Abreu, David Franklin, Eugene Lopatukhin
 * \date 03/07/2016
 *
 * Implementation of Program Table for the WideBandMetadata Service.
 ********************************************************************************/

#include <sxm_build.h>

#if SXM_USE_WBMD

#define DEBUG_TAG "wbmd_pg"
#include "sxm_wbmd_pg_internal.h"
#include "sxm_wbmd_evt_internal.h"
#include "sxm_wbmd_util_internal.h"

/* Special debug macros */
#define SXM_WBMD_LOG_PG_DEFINITION_DATA_COMPLETE(_tdver) \
    EVENT_PKT("PROCESSED Program Table Definition (TDVER: %u)", (_tdver))

#define SXM_WBMD_LOG_PG_ENTRY_ROW(_mref) \
    DEBUG_PKT("PROCESSED Program Table Row (MRef: %u)", (_mref))

#if SXM_USE_WBMD_EXT_IP
#define SXM_WBMD_LOG_EXT_PG_DEFINITION_DATA_COMPLETE(_tdver) \
    EVENT_PKT("PROCESSED Extended Program Table Definition (TDVER: %u)", (_tdver))

#define SXM_WBMD_LOG_EXT_PG_ENTRY_ROW(_playTime, _eSid) \
    DEBUG_PKT("PROCESSED Extended CUT Table Row (playTime: 0x%x eSid: 0x%x)", (_playTime), (_eSid))
#endif

#define SXM_WBMD_LOG_PG_ENTRY_TABLE_DATA_COMPLETE(_tdver) \
    EVENT_PKT("PROCESSED Program Table Entry (TDVER: %u)", (_tdver))

#define SXM_WBMD_LOG_EXT_PG_ENTRY_TABLE_DATA_COMPLETE(_tdver) \
    EVENT_PKT("PROCESSED Ext Program Table Entry (TDVER: %u)", (_tdver))


/* pointer to the service structure for the WBMD Program sub-service */
static PG_SERVICE_TYPE *service = NULL;

/* functions for CFile operation */
static void sxm_wbmd_pg_def_tab_param_init(PG_SERVICE_TYPE *pService);
static void sxm_wbmd_pg_tab_instance_init(PG_SERVICE_TYPE *pService);

#if SXM_USE_WBMD_EXT_IP
static void sxm_wbmd_ext_pg_def_tab_param_init(PG_SERVICE_TYPE *pService);
static void sxm_wbmd_ext_pg_tab_instance_init(PG_SERVICE_TYPE *pService);
#endif


/* macros to control locking and unlocking the sub-service to protect atomic operations */
#define DATA_LOCK() sxm_mutex_lock(&(service->service_mutex))
#define DATA_UNLOCK() sxm_mutex_unlock(&(service->service_mutex))


#undef  DEBUG_VAR
#define DEBUG_VAR ((pService != NULL) ? (pService->ds.debug_level) : (uint)(-1))

/*****************************************************************************//**
 *
 * \brief This function initializes the pg table definition parameters 
 *
 * \param[in] none
 *
 * \retval none
 *
 ********************************************************************************/
static void sxm_wbmd_pg_def_tab_param_init(PG_SERVICE_TYPE *pService) {
    /* Initialize the program table parameter */
    pgTabState(pService) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
    pgTabVer(pService) = (ushort)-1;
}

/*****************************************************************************//**
 *
 * \brief This function initializes the pg table definition parameters 
 *
 * \param[in] none
 *
 * \retval none
 *
 ********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
static void sxm_wbmd_ext_pg_def_tab_param_init(PG_SERVICE_TYPE *pService) {
    /* Initialize the extended program table parameter */
    extPgTabState(pService) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
    extPgTabVer(pService) = (ushort)-1;
}
#endif

/*****************************************************************************//**
 *
 * \brief This function initializes the program tables instance 
 * 
 * \param[in] none
 *
 * \retval none
 *
 *********************************************************************************/
static void sxm_wbmd_pg_tab_instance_init(PG_SERVICE_TYPE *pService) {

    /* CAROUSEL 0 - definition entry table */
    pService->pgDef =
        (WbmdDefTable *)sxm_cfile_base_section(&pService->pCycleData->sFileRoot,
                                               WBMD_PG_SECTION_PG_DEF_TAB_OFFSET);
}

/*****************************************************************************//**
 *
 * \brief This function initializes the extended program tables instance 
 * 
 * \param[in] none
 *
 * \retval none
 *
 *********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
static void sxm_wbmd_ext_pg_tab_instance_init(PG_SERVICE_TYPE *pService) {

    /* CAROUSEL 0 - definition entry table */
    pService->extPgDef =
        (WbmdDefTable *)sxm_cfile_base_section(&pService->pCycleData->sFileRoot,
                                               WBMD_EXT_PG_SECTION_PG_DEF_TAB_OFFSET);
}
#endif 

/*****************************************************************************//**
 *
 * \brief Internal Program cfile open.
 * 
 * \retval SXM_E_OK     Startup complete.
 * \retval SXM_E_PIPE   Failed to open file.
 * \retval SXM_E_NOMEM  Memory Allocation Failed.
 *
 ********************************************************************************/
static INT32 sxm_wbmd_pg_cfile_open(PG_SERVICE_TYPE *pService) {
    INT32 rc = SXM_E_OK;
    SXMCFileValidationResult validationResult = SXM_CFILE_INVALID;

    pService->pCycle = sxm_cfile_open_validated(SXM_WBMD_SERVICE_NAME,
                        WBMD_PG_CYCLE_FILE_NAME, sizeof(WbmdPgCycleData),
                        (ptr*)&pService->pCycleData, WBMD_PG_CYCLE_FILE_NAME,
                        WBMD_PG_CFILE_SCHEMA_VERSION, &validationResult, &rc);
    if (NULL != pService->pCycle) {

        if (SXM_CFILE_PARTIALY_VALID == validationResult) {

            /* Check pg table definition */
            if (sxm_cfile_check(&pService->pCycleData->sFileRoot,
                                WBMD_PG_SECTION_PG_DEF_TAB_OFFSET, FALSE) == 0) {
                /* Corruption detected programl table definition */
                rc = sxm_cfile_clear_section(&pService->pCycleData->sFileRoot,
                                             WBMD_PG_SECTION_PG_DEF_TAB_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:PG_DEF_TAB",
                             WBMD_PG_SECTION_PG_DEF_TAB_OFFSET);

                    /* Initialize the program table definition table parameter */
                    sxm_wbmd_pg_def_tab_param_init(pService);
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:PG_DEF_TAB (%s)",
                        WBMD_PG_SECTION_PG_DEF_TAB_OFFSET, sxm_sdk_format_result(rc));
                }
            }

#if SXM_USE_WBMD_EXT_IP
            /* Check extended pg table definition */
            if (sxm_cfile_check(&pService->pCycleData->sFileRoot,
                                WBMD_EXT_PG_SECTION_PG_DEF_TAB_OFFSET, FALSE) == 0) {
                /* Corruption detected extended programl table definition */
                rc = sxm_cfile_clear_section(&pService->pCycleData->sFileRoot,
                                             WBMD_EXT_PG_SECTION_PG_DEF_TAB_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:EXT_PG_DEF_TAB",
                             WBMD_EXT_PG_SECTION_PG_DEF_TAB_OFFSET);

                    /* Initialize the program table definition table parameter */
                    sxm_wbmd_ext_pg_def_tab_param_init(pService);
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:EXT_PG_DEF_TAB (%s)",
                        WBMD_EXT_PG_SECTION_PG_DEF_TAB_OFFSET, sxm_sdk_format_result(rc));
                }
            }
#endif
            
        }
        else if (SXM_CFILE_FULLY_VALID != validationResult) {
            /* Set the error here to reset the whole file below */
            rc = SXM_E_CORRUPT;
        }

        while (SXM_E_OK != rc) {
            /* Need to restart from the beginning
            and collect all the sections again */

            memset(pService->pCycleData, 0, sizeof(WbmdPgCycleData));
            sxm_cfile_set_format(&pService->pCycleData->sFileRoot,
                                 WBMD_PG_CYCLE_FILE_NAME,
                                 WBMD_PG_CFILE_SCHEMA_VERSION);

            /* program table definition section */
            rc = sxm_cfile_add_section(&pService->pCycleData->sFileRoot,
                WBMD_PG_SECTION_PG_DEF_TAB_OFFSET, 
                                  CSIZE(WbmdDefTable, WBMD_PG_TABLE_DEF_NUM));

            if(SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:TAB (%s)",
                    WBMD_PG_SECTION_PG_DEF_TAB_OFFSET, sxm_sdk_format_result(rc));
                break;
            }

#if SXM_USE_WBMD_EXT_IP
            /* extended program table definition section */
            rc = sxm_cfile_add_section(&pService->pCycleData->sFileRoot,
                WBMD_EXT_PG_SECTION_PG_DEF_TAB_OFFSET, 
                                  CSIZE(WbmdDefTable, WBMD_EXT_PG_TABLE_DEF_NUM));

            if(SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:TAB (%s)",
                    WBMD_EXT_PG_SECTION_PG_DEF_TAB_OFFSET, sxm_sdk_format_result(rc));
                break;
            }
#endif

            /* re-initialize the  program definition table parameters */
            sxm_wbmd_pg_def_tab_param_init(pService);

#if SXM_USE_WBMD_EXT_IP
            /* re-initialize the extended program defintion table parameters */
            sxm_wbmd_ext_pg_def_tab_param_init(pService);
#endif

            if (SXM_CFILE_NOT_INITIALIZED == validationResult) {
                DEBUG_PKT("Created CFile");
            }
            else {
                WARN_PKT("Reset CFile");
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
            sxm_wbmd_pg_tab_instance_init(pService);

#if SXM_USE_WBMD_EXT_IP
            /* initialize the instances */
            sxm_wbmd_ext_pg_tab_instance_init(pService);
#endif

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
 * This private function to commit WBMD program cycle file sections.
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
int sxm_wbmd_pg_cfile_commit(PG_SERVICE_TYPE *pService, SXMIOStat *pStat) {
    INT32 rc = SXM_E_OK, num;
    UINT8 sections_update = pService->wbmdPgCycleSectionUpdate;
     
    /************************************/
    /* PROGRAM DEFINTION TABLE          */ 
    /************************************/
    /* does the program definition table need saving ? */
    if (ISBITSET(pService->wbmdPgCycleSectionUpdate, WBMD_PG_SECTION_PG_DEF_TAB_OFFSET)) {
        /* program definition member table need updating */
        num = sxm_cfile_secure(pService->pCycle, &pService->pCycleData->sFileRoot, WBMD_PG_SECTION_PG_DEF_TAB_OFFSET, pStat);
        if (num <= 0) {
            ERROR_PKT("unable to store program definition C-File section.");
            BITCLRT(byte, pService->wbmdPgCycleSectionUpdate, WBMD_PG_SECTION_PG_DEF_TAB_OFFSET);
        }
    }


    /************************************/
    /* EXTENDED PROGRAM DEFINTION TABLE          */ 
    /************************************/
#if SXM_USE_WBMD_EXT_IP
    /* does the program definition table need saving ? */
    if (ISBITSET(pService->wbmdPgCycleSectionUpdate, WBMD_EXT_PG_SECTION_PG_DEF_TAB_OFFSET)) {
        /* program definition member table need updating */
        num = sxm_cfile_secure(pService->pCycle, &pService->pCycleData->sFileRoot, WBMD_EXT_PG_SECTION_PG_DEF_TAB_OFFSET, pStat);
        if (num <= 0) {
            ERROR_PKT("unable to store extended program definition C-File section.");
            BITCLRT(byte, pService->wbmdPgCycleSectionUpdate, WBMD_EXT_PG_SECTION_PG_DEF_TAB_OFFSET);
        }
    }
#endif

    /***********************************/
    /* SAVING ROOT                     */
    /***********************************/
    /* safety check on the section total counts before saving root */
    if (pService->wbmdPgCycleSectionUpdate != 0) {
             
        num = sxm_cfile_commit(pService->pCycle, &pService->pCycleData->sFileRoot, pStat);
           
        if (num <= 0) {
            ERROR_PKT("CFile commit failed");
            rc = SXM_E_PIPE;
        }
    }

    if (sections_update != pService->wbmdPgCycleSectionUpdate) {
        rc = SXM_E_PIPE;
    }
    
    pService->wbmdPgCycleSectionUpdate ^= sections_update;

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Initialize data for the Program Subservice
 * 
 * This function initializes data for this service.
 *
 * \param[in] pService   Pointer to the Program service structure.
 *
 * \retval SXM_E_OK         Start completed successfully.
 * \retval SXM_E_FAULT      Service pointer is NULL.
 *
 ********************************************************************************/
INT32 sxm_wbmd_pg_protocol_start(PG_SERVICE_TYPE *pService) {
    INT32 rc = SXM_E_OK;
    
    if (pService == NULL) {
        rc = SXM_E_FAULT;
    } else {
        rc = sxm_wbmd_pg_cfile_open(pService);
        if (rc == SXM_E_OK) {
            /* default to no sections to save */
            pService->wbmdPgCycleSectionUpdate = 0;
            /* Initialize service pointer */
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
 * \brief Stopping protocol part of Program Subservice
 * 
 * This function deinitializes data for this service.
 *
 * \param[in] pService   Pointer to the Program service structure.
 *
 * \retval SXM_E_OK         Stop completed successfully.
 * \retval SXM_E_FAULT      Service pointer is NULL.
 *
 ********************************************************************************/
void sxm_wbmd_pg_protocol_stop(PG_SERVICE_TYPE *pService) {

    /* Stop service access */
    service = NULL;

    /* cycle file */
    if (pService->pCycle != NULL) {
        /* commit this database table */
        if (sxm_wbmd_pg_cfile_commit(pService, NULL) != SXM_E_OK) {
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
 * Extract an item in the desired cache.
 * 
 * This function extracts Program Metadata in the selected cache.
 *
 * \param[in] mRef    Mref for entry to be extracted
 * \param[in] ret     Program data extracted.
 *
 * \retval SXM_E_OK        Data extracted successfully.
 * \retval SXM_E_NOENT     Data entry not found
 * \retval SXM_E_FAULT     Invalid input to the function.
 *
 ********************************************************************************/
INT32 sxm_wbmd_extract_pg_data_cache(UINT32 mRef, SXM_WBMD_PROGRAM *ret) { 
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
        SXMListEntry *pCurr;
        SXM_WBMD_DATA_ENTRY *pEntry = NULL;

        CACHE_LOCK();
        pCurr = sxm_list_first(&pgDataCache[sid].listNodes);
        while (pCurr != NULL) {
            pEntry = (SXM_WBMD_DATA_ENTRY *)sxm_list_data(pCurr);
            if (pEntry->mRef == mRef) {
                break;
            }
            pCurr = sxm_list_next(pCurr);
        }
        
        if ((pCurr != NULL) && (pEntry != NULL)) {
            *ret = pEntry->data.pgEntry;
            rc = SXM_E_OK;
        } else {
            rc = SXM_E_NOENT;
        }
        
        CACHE_UNLOCK();
    }

    return rc;
}

/*****************************************************************************//**
 * Extract an item in the desired cache.
 * 
 * This function extracts Program Metadata list in the selected cache.
 *
 * \param[in] mRefList    List of mMref for which program data extracted
 * \param[in] mRefCount   Cont of mRefs in the list
 * \param[out] retList    List of program entries for mRef list provided
 * \param[out] mrefFoundFlag Array of BOOL flags marking which list entry has been extracted
 *
 * \retval SXM_E_OK        Data extracted successfully for all mRef's supplied
 * \retval SXM_E_NOENT     Data entry not found for at least one mRef supplied
 * \retval SXM_E_FAULT     Invalid input to the function.
 *
 ********************************************************************************/
INT32 sxm_wbmd_extract_pg_data_cache_list_for_list_of_mrefs(UINT32 *mRefList, UINT32 mRefCount, SXM_WBMD_PROGRAM *retList, BOOL *mrefFoundFlag) {

    INT32 rc = SXM_E_NOENT;

    if ((retList == NULL) || (mRefList == NULL) || (mrefFoundFlag == NULL)) {
        rc = SXM_E_FAULT;
    } else if (mRefCount == 0) {
        rc = SXM_E_INVAL;
    } else {
        UINT32 i;

        CACHE_LOCK();

        for (i = 0; i < mRefCount; i++) {
            const UINT32 sid = SXM_GET_MREF_WSID(mRefList[i]);
            SXMListEntry *pCurr = sxm_list_first(&pgDataCache[sid].listNodes);
            SXM_WBMD_DATA_ENTRY *pEntry = NULL;
            while (pCurr != NULL) {
                pEntry = (SXM_WBMD_DATA_ENTRY *)sxm_list_data(pCurr);
                if (pEntry->mRef == mRefList[i]) {
                    break;
                }
                pCurr = sxm_list_next(pCurr);
            }

            if ((pCurr != NULL) && (pEntry != NULL)) {
                retList[i] = pEntry->data.pgEntry;
                mrefFoundFlag[i] = TRUE;
                rc = SXM_E_OK;
            } else {
                mrefFoundFlag[i] = FALSE;
            }
        }
  
        CACHE_UNLOCK();
    }

    return rc;
}

/*****************************************************************************//**
 * Extract count of items in data cache.
 * 
 * This function extracts Program Metadata count selected cache.
 *
 * \param[in] sid    sid for which count of programs extracted
 * \param[in] pCount count of programs available for sid.
 *
 * \retval SXM_E_OK        Data extracted successfully.
 * \retval SXM_E_FAULT     NULL pointer parameter
 * \retval SXM_E_INVAL     Invalid parameter
 *
 ********************************************************************************/
INT32 sxm_wbmd_extract_pg_data_cache_count(UINT16 sid, UINT16 *pCount) { 
    INT32 rc;

    if (pCount == NULL) {
        rc = SXM_E_FAULT;
    } else if ((sid == 0) || (sid > SXI_SP_MAX_SID)) {
        rc = SXM_E_INVAL;
    } else {
        CACHE_LOCK();
        *pCount = (UINT16)sxm_list_size(&pgDataCache[sid].listNodes);
        CACHE_UNLOCK();
        rc = (*pCount == 0) ? SXM_E_NOENT : SXM_E_OK;
    }

    return rc;
}

/*****************************************************************************//**
 *Extract programs for specific sid.
 * 
 * This function extracts Program Metadata for specific sid.
 *
 * \param[in] sid    sid for which count of programs extracted
 * \param[in] count  count of programs available for sid.
 * \param[out] pActCount  how many programs extracted.
 * \param[out] pProg  Where extracted programs stored.
 *
 * \retval SXM_E_OK        Data extracted successfully.
 * \retval SXM_E_FAULT     Invalid input to the function.
 *
 ********************************************************************************/
INT32 sxm_wbmd_extract_pg_data_cache_list(UINT16 sid, UINT16 count, UINT16 *pActCount, SXM_WBMD_PROGRAM *pProg) {

    INT32 rc;

    if ((pActCount == NULL) || (pProg == NULL)) {
        rc = SXM_E_FAULT;
    } else if (count == 0) {
        rc = SXM_E_INVAL;
    } else if (sid > SXI_SP_MAX_SID) {
        rc = SXM_E_INVAL;
    } else if (IS_WBSID_RESERVED(sid)) {
        rc = SXM_E_NOENT;
    } else {
        SXMListEntry *pCurr;
        /* reset count for entries retrieved */
        *pActCount = 0;
        
        CACHE_LOCK();
        pCurr = sxm_list_first(&pgDataCache[sid].listNodes);
        /* keep going as long as have entries and did not reach storage limit */
        while ((pCurr != NULL) && (*pActCount < count)) {
            SXM_WBMD_DATA_ENTRY *pEntry = (SXM_WBMD_DATA_ENTRY *)sxm_list_data(pCurr);
            if (pEntry != NULL) {
                pProg[*pActCount] = pEntry->data.pgEntry;
                (*pActCount)++;
            }

            pCurr = sxm_list_next(pCurr);
        }
        CACHE_UNLOCK();

        rc = (*pActCount == 0) ? SXM_E_NOENT : SXM_E_OK;
    }

    return rc;
}

/*****************************************************************************//**
 * Extract an item from the program cache by SID/PID.
 * 
 * This function extracts Metadata from the selected cache. The Metadata is stored
 * in user-provided memory.
 *
 * \param[in] sid   SID to perform the search
 * \param[in] mRef  mRef to perform the search
 * \param[out] ret  Pointer to the user-provided memory where Metadata is saved.
 *
 * \retval SXM_E_OK        Data extracted successfully.
 * \retval SXM_E_FAULT     Invalid input to the function.
 *
 * \note This is to support Legacy Replay Module, which tracks entries by PID.
 *
 ********************************************************************************/
void sxm_wbmd_get_prg_info(UINT16 sid, UINT32 mRef, SXM_WBMD_PROGRAM *ret) {
    SXMStatus wbmd_status;

    sxm_wbmd_status(&wbmd_status);
    
    if (wbmd_status.service == SXM_SERVICE_OK) {
        SXMListEntry *pCurr;
        SXM_WBMD_DATA_ENTRY *pEntry = NULL;
        CACHE_LOCK();
        pCurr = sxm_list_first(&pgDataCache[sid].listNodes);
        while (pCurr != NULL) {
            pEntry = (SXM_WBMD_DATA_ENTRY *)sxm_list_data(pCurr);
           if (pEntry->mRef == mRef) {
               break;
           }
           pCurr = sxm_list_next(pCurr);
       }
       if ((pCurr != NULL) && (pEntry != NULL)) {
           *ret = pEntry->data.pgEntry;
        } else {
           memset(ret, 0, sizeof(SXM_WBMD_PROGRAM));
       }
       CACHE_UNLOCK();
    } else {
         memset(ret, 0, sizeof(SXM_WBMD_PROGRAM));
    }
    return;
}

/*****************************************************************************//**
 * Decode AU data for a Table Def message.
 * 
 * This function extracts the Table Definition for this service. 
 *
 * \param[in] pkt   Pointer to the bit buffer containing the AU data.
 * \param[in] band  The data source band
 ********************************************************************************/
void sxm_wbmd_pg_table_def_au(SXMBitBuff *pkt, WbmdSourceBand band) {

    UNUSED_VAR(band);

    if ((service != NULL) && (service->pgDef != NULL)) {
        int rc = sxm_wbmd_util_table_def_au(pkt, service->pgDef);
        if (SXM_E_OK == rc) {

            /* Is it a new program definition table ? */
            if (pgTabVer(service) != service->pgDef->tdver) {
                /* update the new version number */
                pgTabVer(service) = service->pgDef->tdver;
                /* new program definition table, need to update C file */
                BITSET(service->wbmdPgCycleSectionUpdate, WBMD_PG_SECTION_PG_DEF_TAB_OFFSET);
                DEBUG_PKT("Program Table Update bit set");

                SXM_WBMD_LOG_PG_DEFINITION_DATA_COMPLETE(service->pgDef->tdver);
            }
        } else {
            ERROR_PKT("Program table definition processing failed (%s)",
                       sxm_sdk_format_result(rc));
        }
    }

    return;
}

/*****************************************************************************//**
 * Decode AU data for a Extended Table Def message.
 * 
 * This function extracts the Table Definition for this service. 
 *
 * \param[in] pkt   Pointer to the bit buffer containing the AU data.
 * \param[in] band  The data source band
 ********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
void sxm_wbmd_ext_pg_table_def_au(SXMBitBuff *pkt, WbmdSourceBand band) {

    UNUSED_VAR(band);

    if ((service != NULL) && (service->extPgDef != NULL)) {
        int rc = sxm_wbmd_util_table_def_au(pkt, service->extPgDef);
        if (SXM_E_OK == rc) {

            /* Is it a new extended program definition table ? */
            if (extPgTabVer(service) != service->extPgDef->tdver) {
                /* update the new version number */
                extPgTabVer(service) = service->extPgDef->tdver;
                /* new extended program definition table, need to update C file */
                BITSET(service->wbmdPgCycleSectionUpdate, WBMD_EXT_PG_SECTION_PG_DEF_TAB_OFFSET);
                DEBUG_PKT("Extended Program Table Update bit set");

                SXM_WBMD_LOG_EXT_PG_DEFINITION_DATA_COMPLETE(service->extPgDef->tdver);
            }
        } else {
            ERROR_PKT("Extended Program table definition processing failed (%s)",
                       sxm_sdk_format_result(rc));
        }
    }

    return;
}
#endif

/*****************************************************************************//**
 * Decode AU data for a Table Entry message.
 * 
 * This function extracts the Table Entry for this service.
 *
 * \param[in] pkt   Pointer to the bit buffer containing the AU data.
 * \param[in] band  The data source band
 ********************************************************************************/
void sxm_wbmd_pg_table_entry_au(SXMBitBuff *pkt, WbmdSourceBand band) {
    INT32 rc = SXM_E_OK;

    UNUSED_VAR(band);

    /* service not running, stop */
    if (service == NULL) {
        ERROR_PKT("Service memory undefined");
    }
    /* Is the program definition table present ? */
    else if (service->pgDef == NULL) {
        ERROR_PKT("Service table definition missing");
    }
    /* if no def labels, stop */
    else if (service->pgDef->lbno == 0) {
        DEBUG_PKT("No def table, stop");
    } else {
        UINT8 tdver;
        NEXT_TO(UINT8, tdver, SXM_WBMD_TDVER_SIZE);
        if (pkt->err != 0) {
            ERROR_PKT("Failed to read TDVER");
        }
        /* versions of def table must same as version specified in data au to process otherwise bail */
        else if (tdver != service->pgDef->tdver) {
            WARN_PKT("Program Table Definition Version (%u)"
                     " != Table Entry Definition Version (%u)",
                     service->pgDef->tdver, tdver);
        }
        /* check for atomic fields, these should be absent for Program Table */
        else if (FLAG()) {
            ERROR_PKT("Invalid Atomic Fields present (tdver: %u)", tdver);
        }
        /* initialize the list */
        else if (sxm_list_create(&service->tmpEntryList, SXM_LIST_PREALLOCATED) != SXM_E_OK) {
            ERROR_PKT("Failed to initialize the list");
        } else {
            while ((pkt->e > pkt->b) && (pkt->err == 0) && (rc == SXM_E_OK)) {
                INT32 labelCount = 0;
                ushort wsid = 0;
                SXM_WBMD_PROGRAM *pPgEntry = &service->tempEntry.data.pgEntry;
                /* required for robust signature calculation also sets tempEntry.valid to 0 (nothing found) */
                memset(pPgEntry, 0, sizeof(*pPgEntry));

                /* decode a Program, number of fields to decode is based on the Table Definition
                    received on CARID0 */
                for (labelCount = 0; (labelCount < service->pgDef->lbno) && (pkt->err == 0) && (rc == SXM_E_OK); ++labelCount) {
                    TdsLabel *lbl = &service->pgDef->label[labelCount];
                    /* decode each field based on its Metadata ID (MI) in the Table Definition */
                    switch ((WbmdPgMetadataIndex)lbl->lbid) {
                        /****************************/
                        /* MI-0: MRef               */
                        /****************************/
                        case WBMD_PG_MREF_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&service->tempEntry.mRef, sizeof(UINT32), 0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid PG_MREF Field (%s)", sxm_sdk_format_result(rc));
                                }
                                /* make sure this is a Program Mref before saving */
                                else if (SXM_GET_MREF_TYPE(service->tempEntry.mRef) != SXM_PGM_MREF_TYPE) {
                                    /* if the wrong Mref type is received then run callback for diagnostic purposes
                                        and then exit as this message is bad */
                                    ERROR_PKT("Invalid type of Table Entry (tdver: %u, type: %u, MREF: 0x%x)",
                                        tdver, SXM_GET_MREF_TYPE(service->tempEntry.mRef), service->tempEntry.mRef);
                                    sxm_wbmd_protocol_diagnostic(SXM_WBMD_ERROR_BAD_PG_MREF);
                                    rc = SXM_E_ERROR;
                                } else {
                                    int transId = SXM_GET_MREF_TRANSID(service->tempEntry.mRef);
                                    wsid = SXM_GET_MREF_WSID(service->tempEntry.mRef);

                                    if (transId == 0) {
                                        ERROR_PKT("Detected TransactionID = %d in ProgramTableEntry "
                                            "(MRef: 0x%x, tdver: %u)", transId, service->tempEntry.mRef, tdver);
                                    }
                                    if (IS_WBSID_RESERVED(wsid)) {
                                        ERROR_PKT("Detected invalid WSID (%u) in ProgramTableEntry "
                                            "(MRef: 0x%x, tdver: %u)", wsid, service->tempEntry.mRef, tdver);
                                    }
                                    pPgEntry->mRef = service->tempEntry.mRef;
                                    BITSET(pPgEntry->valid, SXM_PG_MREF_VALID);
                                    DEBUG_PKT("Set PROGRAM MREF field (MREF: 0x%x, tdver: %u)",
                                        pPgEntry->mRef, tdver);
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
                        case WBMD_PG_IPFLAG_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pPgEntry->ipFlag, sizeof(UINT8), 0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid PG_IPFLAG Field (MREF: 0x%x, tdver: %u) (%s)",
                                        pPgEntry->mRef, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(service->tempEntry.data.pgEntry.valid, SXM_PG_IPFLAG_VALID);
                                    DEBUG_PKT("Set PG_IPFLAG Field (MREF: 0x%x, tdver: %u, ipFlag: %u)",
                                        pPgEntry->mRef, tdver, pPgEntry->ipFlag);
                                }
                            } else {
                                service->tempEntry.data.pgEntry.ipFlag = 0;
                            }
                        break;
                        /****************************/
                        /* MI-2: NavHint            */
                        /****************************/
                        case WBMD_PG_NAV_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pPgEntry->nav, sizeof(UINT8), 0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid PG_NAV Field (MREF: 0x%x, tdver: %u) (%s)",
                                        pPgEntry->mRef, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pPgEntry->valid, SXM_PG_NAV_VALID);
                                    DEBUG_PKT("Set PG_NAV field (MREF: 0x%x, tdver: %u, nav: %u)",
                                        pPgEntry->mRef, tdver, pPgEntry->nav);
                                }
                            } else {
                                pPgEntry->nav = 0U;
                            }
                        break;
                        /****************************/
                        /* MI-3: ProgramTitle       */
                        /****************************/
                        case WBMD_PG_TITLE_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pPgEntry->progTitle[0], sizeof(char), sizeof(pPgEntry->progTitle), lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid PG_TITLE Field (MREF: 0x%x, tdver: %u) (%s)",
                                        pPgEntry->mRef, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pPgEntry->valid, SXM_PG_TITLE_VALID);
                                    DEBUG_PKT("Set PG_TITLE Field (MREF: 0x%x, tdver: %u, title: %s)",
                                        pPgEntry->mRef, tdver, pPgEntry->progTitle);
                                }
                            } else {
                                pPgEntry->progTitle[0] = '\0';
                            }
                        break;
                        /****************************/
                        /* MI-4: ProgramDesc        */
                        /****************************/
                        case WBMD_PG_DESC_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pPgEntry->progDesc[0], sizeof(char),
                                    sizeof(pPgEntry->progDesc), lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid PG_DESC Field (MREF: 0x%x, tdver: %u) (%s)",
                                        pPgEntry->mRef, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pPgEntry->valid, SXM_PG_DESC_VALID);
                                    DEBUG_PKT("Set PG_DESC Field (MREF: 0x%x, tdver: %u, desc: %s)",
                                        pPgEntry->mRef, tdver, pPgEntry->progDesc);
                                }
                            } else {
                                pPgEntry->progDesc[0] = '\0';
                            }
                        break;
                        /****************************/
                        /* MI-5: Start              */
                        /****************************/
                        case WBMD_PG_START_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pPgEntry->start, sizeof(UINT32), 0, lbl);
                                if ((rc != SXM_E_OK) || (pPgEntry->start >= SXM_WBMD_PROGRAM_DAILY_SPAN))  {
                                    ERROR_PKT("Invalid PG_START Field (MREF: 0x%x, tdver: %u, start: %u) (%s)",
                                        pPgEntry->mRef, tdver, pPgEntry->start, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pPgEntry->valid, SXM_PG_START_VALID);
                                    DEBUG_PKT("Set PG_START Field (MREF: 0x%x, tdver: %u, start: %u",
                                        pPgEntry->mRef, tdver, pPgEntry->start);
                                }
                            } else {
                                pPgEntry->start = 0U;
                            }
                        break;
                        /****************************/
                        /* MI-6: Duration           */
                        /****************************/
                        case WBMD_PG_DURATION_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pPgEntry->duration, sizeof(UINT32), 0, lbl);
                                if ((rc != SXM_E_OK) || (pPgEntry->duration > SXM_WBMD_PROGRAM_DAILY_SPAN)) {
                                    ERROR_PKT("Invalid PG_DURATION Field (MREF: 0x%x, tdver: %u, duration: %u) (%s)",
                                        pPgEntry->mRef, tdver, pPgEntry->duration, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pPgEntry->valid, SXM_PG_DURATION_VALID);
                                    DEBUG_PKT("Set PG_DURATION Field (MREF: 0x%x, tdver: %u, duration: %u)",
                                        pPgEntry->mRef, tdver, pPgEntry->duration);
                                }
                            } else {
                                pPgEntry->duration = 0U;
                            }
                        break;
                        /****************************/
                        /* MI-7: Language           */
                        /****************************/
                        case WBMD_PG_LANG_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pPgEntry->lang[0], sizeof(char),
                                    sizeof(pPgEntry->lang), lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid PG_LANG Field (MREF: 0x%x, tdver: %u) (%s)",
                                        pPgEntry->mRef, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pPgEntry->valid, SXM_PG_LANG_VALID);
                                    DEBUG_PKT("Set PG_LANG Field (MREF: 0x%x, tdver: %u, lang: %s)",
                                        pPgEntry->mRef, tdver, pPgEntry->lang);
                                }
                            } else {
                                pPgEntry->lang[0] = '\0';
                            }
                        break;
                        /****************************/
                        /* MI-8: SportsLeagueId     */
                        /****************************/
                        case WBMD_PG_LEAGUE_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pPgEntry->league, sizeof(UINT8), 0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid PG_LEAGUE Field (MREF: 0x%x, tdver: %u) (%s)",
                                        pPgEntry->mRef, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pPgEntry->valid, SXM_PG_LEAGUE_VALID);
                                    DEBUG_PKT("Set PG_LEAGUE Field (MREF: 0x%x, tdver: %u, league: %u)",
                                        pPgEntry->mRef, tdver, pPgEntry->league);
                                }
                            } else {
                                pPgEntry->league = 0U;
                            }
                        break;
                        /****************************/
                        /* MI-9: HTeamId            */
                        /****************************/
                        case WBMD_PG_HTEAM_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pPgEntry->hTeam, sizeof(UINT16), 0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid PG_HTEAM Field (MREF: 0x%x, tdver: %u) (%s)",
                                        pPgEntry->mRef, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pPgEntry->valid, SXM_PG_HTEAM_VALID);
                                    DEBUG_PKT("Set PG_HTEAM Field (MREF: 0x%x, tdver: %u, hTeam: %u)",
                                        pPgEntry->mRef, tdver, pPgEntry->hTeam);
                                }
                            } else {
                                pPgEntry->hTeam = 0U;
                            }
                        break;
                        /****************************/
                        /* MI-10: VTeamId           */
                        /****************************/
                        case WBMD_PG_VTEAM_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pPgEntry->vTeam, sizeof(UINT16), 0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid PG_VTEAM Field (MREF: 0x%x, tdver: %u) (%s)",
                                        pPgEntry->mRef, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pPgEntry->valid, SXM_PG_VTEAM_VALID);
                                    DEBUG_PKT("Set PG_VTEAM Field (MREF: 0x%x, tdver: %u, vTeam: %u)",
                                        pPgEntry->mRef, tdver, pPgEntry->vTeam);
                                }
                            } else {
                                pPgEntry->vTeam = 0U;
                            }
                        break;
                        /****************************/
                        /* MI-11: ProgramBias       */
                        /****************************/
                        case WBMD_PG_BIAS_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pPgEntry->bias, sizeof(UINT8), 0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid PG_BIAS Field (MREF: 0x%x, tdver: %u) (%s)",
                                        pPgEntry->mRef, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pPgEntry->valid, SXM_PG_BIAS_VALID);
                                    DEBUG_PKT("Set PG_BIAS Field (MREF: 0x%x, tdver: %u, bias: %u)",
                                        pPgEntry->mRef, tdver, pPgEntry->bias);
                                }
                            } else {
                                pPgEntry->bias = 0;
                            }
                        break;
                        /****************************/
                        /* MI-12: PromoCode         */
                        /****************************/
                        case WBMD_PG_PROMO_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pPgEntry->promo, sizeof(UINT16), 0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid PG_PROMO Field (MREF: 0x%x, tdver: %u) (%s)",
                                        pPgEntry->mRef, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pPgEntry->valid, SXM_PG_PROMO_VALID);
                                    DEBUG_PKT("Set PG_PROMO Field (MREF: 0x%x, tdver: %u, promo: %u)",
                                        pPgEntry->mRef, tdver, pPgEntry->promo);
                                }
                            } else {
                                pPgEntry->promo = 0U;
                            }
                        break;
                        /****************************/
                        /* MI-13: FirstRun          */
                        /****************************/
                        case WBMD_PG_FIRST_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pPgEntry->first, sizeof(UINT8), 0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid PG_FIRST Field (MREF: 0x%x, tdver: %u) (%s)",
                                        pPgEntry->mRef, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pPgEntry->valid, SXM_PG_FIRST_VALID);
                                    DEBUG_PKT("Set PG_FIRST Field (MREF: 0x%x, tdver: %u, first: %u)",
                                        pPgEntry->mRef, tdver, pPgEntry->first);
                                }
                            } else {
                                pPgEntry->first = 0;
                            }
                        break;
                        /****************************/
                        /* MI-14: Keyword0          */
                        /****************************/
                        case WBMD_PG_KEY0_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pPgEntry->keyword[0][0], sizeof(char),
                                    sizeof(pPgEntry->keyword[0]), lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid PG_KEY0 Field (MREF: 0x%x, tdver: %u) (%s)",
                                        pPgEntry->mRef, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pPgEntry->valid, SXM_PG_KEY0_VALID);
                                    DEBUG_PKT("Set PG_KEY0 Field (MREF: 0x%x, tdver: %u, keyword0: %s)",
                                        pPgEntry->mRef, tdver, pPgEntry->keyword);
                                }
                            } else {
                                pPgEntry->keyword[0][0] = '\0';
                            }
                        break;
                        /****************************/
                        /* MI-15: Keyword1          */
                        /****************************/
                        case WBMD_PG_KEY1_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pPgEntry->keyword[1][0], sizeof(char),
                                    sizeof(pPgEntry->keyword[1]), lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid PG_KEY1 Field (MREF: 0x%x, tdver: %u) (%s)",
                                        pPgEntry->mRef, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pPgEntry->valid, SXM_PG_KEY1_VALID);
                                    DEBUG_PKT("Set PG_KEY1 Field (MREF: 0x%x, tdver: %u, keyword1: %s)",
                                        pPgEntry->mRef, tdver, pPgEntry->keyword[1]);
                                }
                            } else {
                                pPgEntry->keyword[1][0] = '\0';
                            }
                        break;
                        /****************************/
                        /* MI-16: Keyword2          */
                        /****************************/
                        case WBMD_PG_KEY2_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pPgEntry->keyword[2][0], sizeof(char),
                                    sizeof(pPgEntry->keyword[2]), lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid PG_KEY2 Field (MREF: 0x%x, tdver: %u) (%s)",
                                        pPgEntry->mRef, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(service->tempEntry.data.pgEntry.valid, SXM_PG_KEY2_VALID);
                                    DEBUG_PKT("Set PG_KEY2 Field (MREF: 0x%x, tdver: %u, keyword2: %s)",
                                        pPgEntry->mRef, tdver, pPgEntry->keyword[2]);
                                }
                            } else {
                                pPgEntry->keyword[2][0] = '\0';
                            }
                        break;
                        /****************************/
                        /* MI-17: Keyword3          */
                        /****************************/
                        case WBMD_PG_KEY3_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pPgEntry->keyword[3][0], sizeof(char),
                                    sizeof(pPgEntry->keyword[3]), lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid PG_KEY3 Field (MREF: 0x%x, tdver: %u) (%s)",
                                        pPgEntry->mRef, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pPgEntry->valid, SXM_PG_KEY3_VALID);
                                    DEBUG_PKT("Set PG_KEY3 Field (MREF: 0x%x, tdver: %u, keyword3: %s)",
                                        pPgEntry->mRef, tdver, pPgEntry->keyword[3]);
                                }
                            } else {
                                pPgEntry->keyword[3][0] = '\0';
                            }
                        break;
                        case WBMD_PG_SCORE:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pPgEntry->score[0], sizeof(char),
                                    sizeof(pPgEntry->score), lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid Score Field (MREF: 0x%x, tdver: %u) (%s)",
                                        pPgEntry->mRef, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pPgEntry->valid, SXM_PG_SCORE_VALID);
                                    DEBUG_PKT("Set Score Field (MREF: 0x%x, tdver: %u, score: %s)",
                                        pPgEntry->mRef, tdver, pPgEntry->score);
                                }
                            } else {
                                pPgEntry->score[0] = '\0';
                            }
                        break;
                        /************************************/
                        /* MI-Unknown for this code version */
                        /************************************/
                        default:
                            /* not known entry need to skip */
                            rc = SKIP_TDS(lbl);
                            if (rc != SXM_E_OK) {
                                ERROR_PKT("Error while skipping unknown Label ID: %u, tdver: %u,"
                                    " MREF: 0x%x (%s)", lbl->lbid, tdver, pPgEntry->mRef,
                                    sxm_sdk_format_result(rc));
                                break;
                            }
                            DEBUG_PKT("Skipped unknown Label ID %u (tdver: %u, MREF: 0x%x)",
                                lbl->lbid, tdver, pPgEntry->mRef);
                            break;
                    }
                }

                /* make sure no errors in parse above */
                if ((pkt->err == 0) && (rc == SXM_E_OK)) {
                    if (!IS_WBSID_RESERVED(wsid)) {
                        SXM_WBMD_LOG_PG_ENTRY_ROW(service->tempEntry.mRef);

                        /* when done processing a program store in cache */
                        service->tempEntry.sig = sxm_crc32_calculate(pPgEntry, sizeof(*pPgEntry));
                        rc = sxm_wbmd_check_data_cache(&pgDataCache[0], &service->tempEntry);
                        if (rc == SXM_E_OK) {
                            /* if have the same mref just update data for existing entry */
                            if (!sxm_wbmd_update_data_cache_entry_if_same_mref(&pgDataCache[0], &service->tempEntry)) {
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
                        }
                        else if ((rc == SXM_E_CACHE_DUP) || (rc == SXM_E_NO_MREF)) {
                            DEBUG_PKT("Nothing to do, skip it, rc=%d", rc);
                            rc = SXM_E_OK;
                        }
                        else {
                            ERROR_PKT("Failed to check the entry existence, abort the process (%s)",
                                sxm_sdk_format_result(rc));
                        }
                    }
                }
                else if (labelCount > 0) {
                    ERROR_PKT("Program Table Entry parsing error, label[%u] mi: %d, tdver: %u (%s)",
                              labelCount - 1, service->pgDef->label[labelCount - 1].lbid, tdver,
                              sxm_sdk_format_result(rc));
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
                SXM_WBMD_LOG_PG_ENTRY_TABLE_DATA_COMPLETE(tdver);

                rc = sxm_wbmd_protocol_push_stashed_data(&service->tmpEntryList,
                                                         &pgDataCache[0],
                                                         DEEP_CACHE, NULL);
                if (rc != SXM_E_OK) {
                    ERROR_PKT("Failed to push stashed items (%s)",
                              sxm_sdk_format_result(rc));
                }

            } else {
                SXMListEntry *pEntry;
                DEBUG_PKT("Program Table Entry processing failed, tdver: %u (%s)."
                          " Clean up the intermediate storage.", tdver,
                          sxm_sdk_format_result(rc));
                while ((pEntry = sxm_list_first(&service->tmpEntryList)) != NULL) {
                    (void)sxm_list_remove(&service->tmpEntryList, pEntry);
                    sxm_list_free(sxm_list_data(pEntry));
                }
            }

            (void)sxm_list_destroy(&service->tmpEntryList);
        }
    }

    /* check evt table mrefs for extracting ability, send follow up event if needed */
    sxm_wbmd_evt_check_mrefs(TRUE);

    return;
}


/*****************************************************************************//**
 * Decode AU data for a Table Entry message.
 * 
 * This function extracts the Table Entry for this service.
 *
 * \param[in] pkt   Pointer to the bit buffer containing the AU data.
 * \param[in] band  The data source band
 ********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
void sxm_wbmd_ext_pg_table_entry_au(SXMBitBuff *pkt, WbmdSourceBand band) {
    INT32 rc = SXM_E_OK;

    UNUSED_VAR(band);

    /* service not running, stop */
    if (service == NULL) {
        ERROR_PKT("Service memory undefined");
    }
    /* Is the extended program definition table present ? */
    else if (service->extPgDef == NULL) {
        ERROR_PKT("Extended Program service table definition missing");
    }
    /* if no def labels, stop */
    else if (service->extPgDef->lbno == 0) {
        DEBUG_PKT("Extended Program Table Def undefined");
    } else {
        UINT8 tdver;
        NEXT_TO(UINT8, tdver, SXM_WBMD_TDVER_SIZE);
        if (pkt->err != 0) {
            ERROR_PKT("Failed to read TDVER");
        }
        /* versions of def table must same as version specified in data au to process otherwise bail */
        else if (tdver != service->extPgDef->tdver) {
            WARN_PKT("Extended Program Table Definition Version (%u)"
                     " != Table Entry Definition Version (%u)",
                     service->extPgDef->tdver, tdver);
        }
        /* check for atomic fields, these should be absent for Program Table */
        else if (FLAG()) {
            ERROR_PKT("Invalid Atomic Fields present (tdver: %u)", tdver);
            
        }
        /* initialize the list */
        else if (sxm_list_create(&service->tmpEntryList, SXM_LIST_PREALLOCATED) != SXM_E_OK) {
            ERROR_PKT("Failed to initialize the list");
       } else {
             UINT32 playTime = 0;
             INT32 pgEntrySaveCount = 0; 
             BOOL firstEntryStatus = TRUE;
             SXMListEntry *pListEntry;

             while ((pkt->e > pkt->b) && (pkt->err == 0) && (rc == SXM_E_OK)) {
                INT32 labelCount = 0;
                SXM_WBMD_EXT_PROGRAM *pExtPgEntry = &service->tempExtEntry.extData.extPgEntry;
                /* required for robust signature calculation also sets tempEntry.valid to 0 (nothing found) */
                memset(pExtPgEntry, 0, sizeof(*pExtPgEntry));

                /* decode a Program, number of fields to decode is based on the Table Definition
                    received on CARID0 */
                for (labelCount = 0; (labelCount < service->extPgDef->lbno) && (pkt->err == 0) && (rc == SXM_E_OK); ++labelCount) {
                    TdsLabel *lbl = &service->extPgDef->label[labelCount];
                    /* decode each field based on its Metadata ID (MI) in the Table Definition */
                    switch ((WbmdExtPgMetadataIndex)lbl->lbid) {
                        /****************************/
                        /* MI-0: PLAYTIME               */
                        /****************************/
                        case WBMD_EXT_PG_PLAYTIME_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&playTime, sizeof(UINT32), 0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid PlayTime Field (tdver: %u) (%s)", tdver, sxm_sdk_format_result(rc));
                                }
                                else {
                                    service->tempExtEntry.playTime = playTime;
                                    pExtPgEntry->playTime = playTime;
                                    BITSET(pExtPgEntry->valid, SXM_EXT_PG_PLAYTIME_VALID);
                                    firstEntryStatus = FALSE;
                                    DEBUG_PKT("Set Extended Program PlayTime field (PlayTime: 0x%x, tdver: %u)",
                                               pExtPgEntry->playTime, tdver);
                                }
                            }
                            else {
                                /* Is the mandatory field missing for the first entry ? */
                                if(firstEntryStatus == TRUE) {
                                    ERROR_PKT("Mandatory PlayTime field is missing for first entry (tdver: %u) (%s)", tdver, sxm_sdk_format_result(rc));
                                    rc = SXM_E_ERROR;
                                } 
                                else {
                                    /* get the playTime from the previous entry */
                                    service->tempExtEntry.playTime = playTime;
                                    pExtPgEntry->playTime = playTime;
                                    BITSET(pExtPgEntry->valid, SXM_EXT_PG_PLAYTIME_VALID);
                                    DEBUG_PKT("Previous Extended Program PlayTime field (PlayTime: 0x%x, tdver: %u)",
                                               pExtPgEntry->playTime, tdver);
                                }
                            }
                        break;
                        /****************************/
                        /* MI-1: ESID               */
                        /****************************/
                        case WBMD_EXT_PG_ESID_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&service->tempExtEntry.eSid, sizeof(service->tempExtEntry.eSid), 0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid ESID Field (tdver: %u) (%s)", tdver, sxm_sdk_format_result(rc));
                                }
                                else {
                                    pExtPgEntry->eSid = service->tempExtEntry.eSid;
                                    BITSET(pExtPgEntry->valid, SXM_EXT_PG_ESID_VALID);
                                    DEBUG_PKT("Set EXT PROGRAM ESID field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u) ",
                                               pExtPgEntry->playTime, pExtPgEntry->eSid, tdver);
                                }
                            }
                            else {
                                service->tempExtEntry.eSid = 0U;
                                /* mandatory field missing */
                                ERROR_PKT("Mandatory ESID field is missing (tdver: %u) (%s)", tdver, sxm_sdk_format_result(rc));
                                rc = SXM_E_ERROR;
                            }
                        break;
                        /****************************/
                        /* MI-2: ProgramTitle       */
                        /****************************/
                        case WBMD_EXT_PG_TITLE_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pExtPgEntry->progTitle[0], sizeof(char), sizeof(pExtPgEntry->progTitle), lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid EXTENDED PG_TITLE Field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u) (%s)",
                                        pExtPgEntry->playTime, pExtPgEntry->eSid, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pExtPgEntry->valid, SXM_EXT_PG_TITLE_VALID);
                                    DEBUG_PKT("Set EXTENDED PG_TITLE Field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u, title: %s)",
                                        pExtPgEntry->playTime, pExtPgEntry->eSid, tdver, pExtPgEntry->progTitle);
                                }
                            } else {
                                pExtPgEntry->progTitle[0] = '\0';
                            }
                        break;
                        /****************************/
                        /* MI-3: ProgramDesc        */
                        /****************************/
                        case WBMD_EXT_PG_DESC_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pExtPgEntry->progDesc[0], sizeof(char),
                                    sizeof(pExtPgEntry->progDesc), lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid EXTENDED PG_DESC Field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u) (%s)",
                                        pExtPgEntry->playTime, pExtPgEntry->eSid, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pExtPgEntry->valid, SXM_EXT_PG_DESC_VALID);
                                    DEBUG_PKT("Set EXTENDED PG_DESC Field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u, desc: %s)",
                                        pExtPgEntry->playTime, pExtPgEntry->eSid, tdver, pExtPgEntry->progDesc);
                                }
                            } else {
                                pExtPgEntry->progDesc[0] = '\0';
                            }
                        break;
                        /****************************/
                        /* MI-4: Language           */
                        /****************************/
                        case WBMD_EXT_PG_LANG_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pExtPgEntry->lang[0], sizeof(char),
                                    sizeof(pExtPgEntry->lang), lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid EXTENDED PG_LANG Field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u) (%s)",
                                         pExtPgEntry->playTime, pExtPgEntry->eSid, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pExtPgEntry->valid, SXM_EXT_PG_LANG_VALID);
                                    DEBUG_PKT("Set EXTENDED PG_LANG Field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u, lang: %s)",
                                        pExtPgEntry->playTime, pExtPgEntry->eSid, tdver, pExtPgEntry->lang);
                                }
                            } else {
                                pExtPgEntry->lang[0] = '\0';
                            }
                        break;
                        /****************************/
                        /* MI-5: SportsLeagueId     */
                        /****************************/
                        case WBMD_EXT_PG_LEAGUE_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pExtPgEntry->league, sizeof(UINT8), 0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid EXTENDED PG_LEAGUE Field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u) (%s)",
                                       pExtPgEntry->playTime, pExtPgEntry->eSid, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pExtPgEntry->valid, SXM_EXT_PG_LEAGUE_VALID);
                                    DEBUG_PKT("Set EXTENDED PG_LEAGUE Field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u, league: %u)",
                                        pExtPgEntry->playTime, pExtPgEntry->eSid, tdver, pExtPgEntry->league);
                                }
                            } else {
                                pExtPgEntry->league = 0U;
                            }
                        break;
                        /****************************/
                        /* MI-6: HTeamId            */
                        /****************************/
                        case WBMD_EXT_PG_HTEAM_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pExtPgEntry->hTeam, sizeof(UINT16), 0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid EXTENDED PG_HTEAM Field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u) (%s)",
                                        pExtPgEntry->playTime, pExtPgEntry->eSid, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pExtPgEntry->valid, SXM_EXT_PG_HTEAM_VALID);
                                    DEBUG_PKT("Set EXTENDED PG_HTEAM Field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u, hTeam: %u)",
                                        pExtPgEntry->playTime, pExtPgEntry->eSid, tdver, pExtPgEntry->hTeam);
                                }
                            } else {
                                pExtPgEntry->hTeam = 0U;
                            }
                        break;
                        /****************************/
                        /* MI-7: VTeamId           */
                        /****************************/
                        case WBMD_EXT_PG_VTEAM_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pExtPgEntry->vTeam, sizeof(UINT16), 0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid EXTENDED PG_VTEAM Field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u) (%s)",
                                        pExtPgEntry->playTime, pExtPgEntry->eSid, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pExtPgEntry->valid, SXM_EXT_PG_VTEAM_VALID);
                                    DEBUG_PKT("Set EXTENDED PG_VTEAM Field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u, vTeam: %u)",
                                         pExtPgEntry->playTime, pExtPgEntry->eSid, tdver, pExtPgEntry->vTeam);
                                }
                            } else {
                                pExtPgEntry->vTeam = 0U;
                            }
                        break;
                        /****************************/
                        /* MI-8: ProgramBias       */
                        /****************************/
                        case WBMD_EXT_PG_BIAS_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pExtPgEntry->bias, sizeof(UINT8), 0, lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid EXTENDED PG_BIAS Field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u) (%s)",
                                        pExtPgEntry->playTime, pExtPgEntry->eSid, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pExtPgEntry->valid, SXM_EXT_PG_BIAS_VALID);
                                    DEBUG_PKT("Set EXTENDED PG_BIAS Field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u, bias: %u)",
                                        pExtPgEntry->playTime, pExtPgEntry->eSid, tdver, pExtPgEntry->bias);
                                }
                            } else {
                                pExtPgEntry->bias = 0;
                            }
                        break;
                        /****************************/
                        /* MI-9: Keyword0          */
                        /****************************/
                        case WBMD_EXT_PG_KEY0_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pExtPgEntry->keyword[0][0], sizeof(char),
                                    sizeof(pExtPgEntry->keyword[0]), lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid EXTENDED PG_KEY0 Field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u) (%s)",
                                        pExtPgEntry->playTime, pExtPgEntry->eSid, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pExtPgEntry->valid, SXM_EXT_PG_KEY0_VALID);
                                    DEBUG_PKT("Set PG_KEY0 Field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u, keyword0: %s)",
                                        pExtPgEntry->playTime, pExtPgEntry->eSid, tdver, pExtPgEntry->keyword[0]);
                                }
                            } else {
                                pExtPgEntry->keyword[0][0] = '\0';
                            }
                        break;
                        /****************************/
                        /* MI-10: Keyword1          */
                        /****************************/
                        case WBMD_EXT_PG_KEY1_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pExtPgEntry->keyword[1][0], sizeof(char),
                                    sizeof(pExtPgEntry->keyword[1]), lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid EXTENDED PG_KEY1 Field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u) (%s)",
                                        pExtPgEntry->playTime, pExtPgEntry->eSid, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pExtPgEntry->valid, SXM_EXT_PG_KEY1_VALID);
                                    DEBUG_PKT("Set PG_KEY1 Field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u, keyword1: %s)",
                                        pExtPgEntry->playTime, pExtPgEntry->eSid, tdver, pExtPgEntry->keyword[1]);
                                }
                            } else {
                                pExtPgEntry->keyword[1][0] = '\0';
                            }
                        break;
                        /****************************/
                        /* MI-11: Keyword2          */
                        /****************************/
                        case WBMD_EXT_PG_KEY2_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pExtPgEntry->keyword[2][0], sizeof(char),
                                    sizeof(pExtPgEntry->keyword[2]), lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid EXTENDED PG_KEY2 Field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u) (%s)",
                                        pExtPgEntry->playTime, pExtPgEntry->eSid, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pExtPgEntry->valid, SXM_EXT_PG_KEY2_VALID);
                                    DEBUG_PKT("Set PG_KEY2 Field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u, keyword2: %s)",
                                        pExtPgEntry->playTime, pExtPgEntry->eSid, tdver, pExtPgEntry->keyword[2]);
                                }
                            } else {
                                pExtPgEntry->keyword[2][0] = '\0';
                            }
                        break;
                        /****************************/
                        /* MI-12: Keyword3          */
                        /****************************/
                        case WBMD_EXT_PG_KEY3_MI:
                            if (FLAG()) {
                                rc = NEXT_TDS(&pExtPgEntry->keyword[3][0], sizeof(char),
                                    sizeof(pExtPgEntry->keyword[3]), lbl);
                                if (rc != SXM_E_OK) {
                                    ERROR_PKT("Invalid EXTENDED PG_KEY3 Field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u) (%s)",
                                        pExtPgEntry->playTime, pExtPgEntry->eSid, tdver, sxm_sdk_format_result(rc));
                                } else {
                                    BITSET(pExtPgEntry->valid, SXM_EXT_PG_KEY3_VALID);
                                    DEBUG_PKT("Set PG_KEY3 Field (PlayTime: 0x%x, ESID: 0x%x, tdver: %u, keyword3: %s)",
                                        pExtPgEntry->playTime, pExtPgEntry->eSid, tdver, pExtPgEntry->keyword[3]);
                                }
                            } else {
                                pExtPgEntry->keyword[3][0] = '\0';
                            }
                        break;
                        /************************************/
                        /* MI-Unknown for this code version */
                        /************************************/
                        default:
                            /* not known entry need to skip */
                            rc = SKIP_TDS(lbl);
                            if (rc != SXM_E_OK) {
                                ERROR_PKT("Error while skipping unknown Label ID: %u, tdver: %u,"
                                    " ESID: 0x%x (%s)", lbl->lbid, tdver, pExtPgEntry->eSid,
                                    sxm_sdk_format_result(rc));
                                break;
                            }
                            DEBUG_PKT("Skipped unknown Label ID %u (tdver: %u, PlayTime: 0x%x, ESID: 0x%x)",
                            lbl->lbid, tdver, pExtPgEntry->playTime, pExtPgEntry->eSid);
                            break;
                    }
                }

                /* make sure no errors in parse above */
                if ((pkt->err == 0) && (rc == SXM_E_OK)) {

                    /* YES --- got a successful parsed extended cut row */
                    SXM_WBMD_LOG_EXT_PG_ENTRY_ROW(pExtPgEntry->playTime, pExtPgEntry->eSid);

                    /* calculate a signature for this entry for easier comparsion with other entry in the cache  */
                    service->tempExtEntry.sig = sxm_crc32_calculate(pExtPgEntry, sizeof(*pExtPgEntry));
                    rc = sxm_wbmd_check_ext_data_cache(&extPgDataCache[0], service->tempExtEntry.eSid, service->tempExtEntry.sig);
                   
                    if (rc == SXM_E_OK) {
                        SXM_WBMD_EXT_DATA_ENTRY *pEntry = (SXM_WBMD_EXT_DATA_ENTRY*)sxm_list_allocate(sizeof(SXM_WBMD_EXT_DATA_ENTRY));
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
                            ERROR_PKT("Failed to allocate memory for the entry, abort the process (%s)",
                                      sxm_sdk_format_result(rc));
                        }
                    }
                    else if (rc == SXM_E_CACHE_DUP) {
                        DEBUG_PKT("Nothing to do, skip it (%s)",
                            sxm_sdk_format_result(rc));
                        rc = SXM_E_OK;
                    }
                    else {
                        ERROR_PKT("Failed to check the entry existence,"
                            " abort the process (PlayTime: 0x%x, eSid 0x%x, tdver: %u) (%s)",
                            pExtPgEntry->playTime, pExtPgEntry->eSid, tdver, sxm_sdk_format_result(rc));
                    }
                }
                else if (labelCount > 0) {
                    ERROR_PKT("Extended Program Table parsing error, label[%u] mi: %d",
                        labelCount - 1, service->extPgDef->label[labelCount - 1].lbid);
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
                SXM_WBMD_LOG_EXT_PG_ENTRY_TABLE_DATA_COMPLETE(tdver);
                    
                rc = sxm_wbmd_protocol_push_stashed_ext_data(&service->tmpEntryList,
                                                             &extPgDataCache[0],
                                                             &pgEntrySaveCount,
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


#endif

