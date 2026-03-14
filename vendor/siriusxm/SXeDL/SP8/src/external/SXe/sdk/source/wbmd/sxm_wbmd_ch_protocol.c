/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
 * \file sxm_wbmd_ch_protocol.c
 * \author Victor Abreu, David Franklin, Eugene Lopatukhin
 * \date 11/13/2015
 *
 * Implementation of a channel Table for the WideBandMetadata Service.
 ********************************************************************************/
#include <sxm_build.h>

#if SXM_USE_WBMD


#define DEBUG_TAG "wbmd_ch"
#include "sxm_wbmd_ch_internal.h"
#include "sxm_wbmd_util_internal.h"
#if (SXM_USE_GEN8)
#include "audio8/sxm_audio8_advisory_incl.h"
#endif

/* Special debug macros */
#define SXM_WBMD_CH_LOG_DEFINITON_DATA_COMPLETE(_tdver) \
    EVENT_PKT("PROCESSED Channel Table Definition (TDVER: %u)", (_tdver))

#define SXM_WBMD_EXT_CH_LOG_DEFINITON_DATA_COMPLETE(_tdver) \
    EVENT_PKT("PROCESSED Extended Channel Table Definition (TDVER: %u)", (_tdver))

#define SXM_WBMD_CH_LOG_ENTRY_ROW(_sid) \
    DEBUG_PKT("PROCESSED Channel Table Row (SID: %u)", (_sid))

#if SXM_USE_WBMD_EXT_IP
#define SXM_WBMD_EXT_CH_LOG_ENTRY_ROW(_esid) \
    DEBUG_PKT("PROCESSED Extended Channel Table Row (ESID: %u)", (_esid))
#endif

#define SXM_WBMD_CH_LOG_ENTRY_TABLE_DATA_COMPLETE(_tdver, _tabver) \
    EVENT_PKT("PROCESSED Channel Table Entry (TDVER: %u, TABVER: %u)", \
              (_tdver), (_tabver))

#define SXM_WBMD_EXT_CH_LOG_ENTRY_TABLE_DATA_COMPLETE(_tdver, _tabver) \
    EVENT_PKT("PROCESSED Extended Channel Table Entry (TDVER: %u, TABVER: %u)", \
              (_tdver), (_tabver))

/** WBMD channel service structure */
static WbmdChServiceType *service = NULL;

#undef  DEBUG_VAR
#define DEBUG_VAR ((pService != NULL) ? (pService->ds.debug_level) : (uint)(-1))

/*****************************************************************************//**
 * This function initializes the channel table parameters 
 * 
 * This internal function initializes channel table parameters
 ********************************************************************************/
static void sxm_wbmd_ch_tab_param_init(WbmdChServiceType *pService) {

    /* Initialize the ch table parameter */
    chTabCurrState(pService) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
    chTabCurrInstance(pService) = 0;
    chTabCurrVer(pService) = SXM_WBMD_INVALID_CURR_VER;
    
    chTabNextState(pService) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
    chTabNextVer(pService) = SXM_WBMD_INVALID_NEXT_VER;

    return;
}

/*****************************************************************************//**
 *
 * This function initializes the channel definition table parameters 
 * 
 * This internal function initializes channel definition table parameters
 *
 ********************************************************************************/
static void sxm_wbmd_ch_def_tab_param_init(WbmdChServiceType *pService) {
    /* Initialize the channel table definition table parameter */
    chDefTabState(pService) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
    chDefTabVer(pService) = SXM_WBMD_INVALID_CURR_VER;
    return;
}

/*****************************************************************************//**
 *
 * This function initializes the extended channel definition table parameters 
 * 
 * This internal function initializes extended channel definition table parameters
 *
 ********************************************************************************/
#if SXM_USE_WBMD_EXT_IP

/*****************************************************************************//**
 * This function initializes the extended channel table parameters 
 * 
 * This internal function initializes extended channel table parameters
 ********************************************************************************/
static void sxm_wbmd_ext_ch_tab_param_init(WbmdChServiceType *pService) {
#if  SXM_USE_NVM_EXT_CH_TABLE
    /* Initialize the ext ch table parameter */
    extChTabCurrState(pService) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
    extChTabCurrInstance(pService) = 0;
    extChTabCurrVer(pService) = SXM_WBMD_INVALID_CURR_VER;
    
    extChTabNextState(pService) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
    extChTabNextVer(pService) = SXM_WBMD_INVALID_NEXT_VER;
#else 
    /* Initialize the ext ch table parameter */
    extChTabCurrState(pService) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
    extChTabCurrVer(pService) = SXM_WBMD_INVALID_CURR_VER;
    pService->extChTabExtractedByApp = FALSE;
#endif
    return;
}

static void sxm_wbmd_ext_ch_def_tab_param_init(WbmdChServiceType *pService) {
    /* Initialize the extended channel table definition table parameter */
    extChDefTabState(pService) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
    extChDefTabVer(pService) = SXM_WBMD_INVALID_CURR_VER;
    return;
}
#endif

 /*****************************************************************************//**
  * This function initializes the channel tables instance 
  * 
  * This internal function initializes channel tables instance
  ********************************************************************************/
static void sxm_wbmd_ch_tab_instance_init(WbmdChServiceType *pService) {

    WbmdChTableDefinition *pWbmdTableDef;

    /* lets map the sections, assumption is instance 0 contains the current table */
    /* CAROUSEL 1 - data entry, data section pointers for top of structure */
    pService->pWbmdChTabTop =
        (WbmdChTableEntries *)sxm_cfile_base_section(&pService->pCycleData->sFileRoot,
                                                     WBMD_CH_SECTION_CH_TAB_OFFSET);

    /* CAROUSEL 0 - definition entry table (channel table) */
    pWbmdTableDef =
        (WbmdChTableDefinition *)sxm_cfile_base_section(&pService->pCycleData->sFileRoot,
                                                        WBMD_CH_SECTION_CH_DEF_TAB_OFFSET);
    pService->pWbmdChDefTab = &pWbmdTableDef->def;
    pService->pWbmdChTabHeader = &pWbmdTableDef->header;


    /* collection information */
    pService->pWbmdChTabCollectionInfo =
        (WbmdChTableCollectionInfo *)sxm_cfile_base_section(&pService->pCycleData->sFileRoot,
                                                            WBMD_CH_SECTION_COLLECTION_INFO_OFFSET);
    /****************************/
    /* CHANNEL TABLE            */
    /****************************/
    /* Which instance is the current channel table in ? */
    pService->pWbmdChTabCurr = &pService->pWbmdChTabTop[chTabCurrInstance(pService)];
    pService->pWbmdChTabNext = &pService->pWbmdChTabTop[chTabCurrInstance(pService) ^ 1U];

    return;
}

 /*****************************************************************************//**
  * This function initializes the extended channel tables instance 
  * 
  * This internal function initializes extended channel tables instance
  ********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
static void sxm_wbmd_ext_ch_tab_instance_init(WbmdChServiceType *pService) {

    WbmdExtChTableDefinition *pWbmdExtTableDef;
#if SXM_USE_NVM_EXT_CH_TABLE
    /* lets map the sections, assumption is instance 0 contains the current table */
    /* CAROUSEL 1 - data entry, data section pointers for top of structure */
    pService->pWbmdExtChTabTop =
        (WbmdExtChTableEntries *)sxm_cfile_base_section(&pService->pCycleData->sFileRoot,
                                                     WBMD_EXT_CH_SECTION_CH_TAB_OFFSET);
#endif 
    /* CAROUSEL 0 - definition entry table (extended channel table) */
    pWbmdExtTableDef =
        (WbmdExtChTableDefinition *)sxm_cfile_base_section(&pService->pCycleData->sFileRoot,
                                                        WBMD_EXT_CH_SECTION_CH_DEF_TAB_OFFSET);
    pService->pWbmdExtChDefTab = &pWbmdExtTableDef->def;

#if SXM_USE_NVM_EXT_CH_TABLE
    /*************************************/
    /* EXTENDED CHANNEL TABLE            */
    /*************************************/
    /* Which instance is the current extended channel table in ? */
    pService->pWbmdExtChTabCurr = &pService->pWbmdExtChTabTop[extChTabCurrInstance(pService)];
    pService->pWbmdExtChTabNext = &pService->pWbmdExtChTabTop[extChTabCurrInstance(pService) ^ 1U];
#endif

    return;
}
#endif

/*****************************************************************************//**
 * Internal channel cfile open.
 * 
 * This internal functions opens the wbmd channel file 
 *
 * \retval SXM_E_OK     Startup complete.
 * \retval SXM_E_PIPE   Failed to open file.
 * \retval SXM_E_NOMEM  Memory Allocation Failed.
 *
 ********************************************************************************/
static INT32 sxm_wbmd_ch_cfile_open(WbmdChServiceType *pService) {
    INT32 rc = SXM_E_OK;
    SXMCFileValidationResult validationResult = SXM_CFILE_INVALID;

    pService->pCycle = sxm_cfile_open_validated(SXM_WBMD_SERVICE_NAME,
                            WBMD_CH_CYCLE_FILE_NAME, sizeof(WbmdChCycleData),
                            (ptr*)&pService->pCycleData, WBMD_CH_CYCLE_FILE_NAME,
                            WBMD_CH_CFILE_SCHEMA_VERSION, &validationResult, &rc);
    if (NULL != pService->pCycle) {

        if (SXM_CFILE_PARTIALY_VALID == validationResult) {
            /* Check channel table section */
            if (sxm_cfile_check(&pService->pCycleData->sFileRoot,
                                WBMD_CH_SECTION_CH_TAB_OFFSET, FALSE) == 0) {
                /* Corruption channel table section */
                rc = sxm_cfile_clear_section(&pService->pCycleData->sFileRoot,
                                             WBMD_CH_SECTION_CH_TAB_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:CH_TAB",
                             WBMD_CH_SECTION_CH_TAB_OFFSET);

                    /* Initialize the channel table parameter */
                    sxm_wbmd_ch_tab_param_init(pService);
                } else {
                    ERROR_PKT("Failed to clear CFile section[%u]:CH_TAB",
                              WBMD_CH_SECTION_CH_TAB_OFFSET);
                }
            }

            /* Check channel table definition */
            if ((SXM_E_OK == rc) &&
                (sxm_cfile_check(&pService->pCycleData->sFileRoot,
                                 WBMD_CH_SECTION_CH_DEF_TAB_OFFSET, FALSE) == 0)) {
                /* Corruption detected channel table definition */
                rc = sxm_cfile_clear_section(&pService->pCycleData->sFileRoot,
                                             WBMD_CH_SECTION_CH_DEF_TAB_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:CH_DEF_TAB",
                             WBMD_CH_SECTION_CH_DEF_TAB_OFFSET);

                    /* Initialize the channel definition table parameter */
                    sxm_wbmd_ch_def_tab_param_init(pService);
                } else {
                    ERROR_PKT("Failed to clear CFile section[%u]:CH_DEF_TAB",
                              WBMD_CH_SECTION_CH_DEF_TAB_OFFSET);
                }
            }

            /* Check channel table partial collection section */
            if ((SXM_E_OK == rc) &&
                (sxm_cfile_check(&pService->pCycleData->sFileRoot,
                                 WBMD_CH_SECTION_COLLECTION_INFO_OFFSET, FALSE) == 0)) {
                /* Corruption detected channel table partial collection */
                rc = sxm_cfile_clear_section(&pService->pCycleData->sFileRoot,
                                             WBMD_CH_SECTION_COLLECTION_INFO_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:CH_PARTIAL_COLLECTION_TAB",
                             WBMD_CH_SECTION_COLLECTION_INFO_OFFSET);

                } else {
                    ERROR_PKT("Failed to clear CFile section[%u]:CH_PARTIAL_COLLECTION_INFO",
                              WBMD_CH_SECTION_COLLECTION_INFO_OFFSET);
                }
            }
#if SXM_USE_WBMD_EXT_IP         
#if SXM_USE_NVM_EXT_CH_TABLE
            /* Check extended channel table section */
            if (sxm_cfile_check(&pService->pCycleData->sFileRoot,
                                WBMD_EXT_CH_SECTION_CH_TAB_OFFSET, FALSE) == 0) {
                /* Corruption extended channel table section */
                rc = sxm_cfile_clear_section(&pService->pCycleData->sFileRoot,
                                             WBMD_EXT_CH_SECTION_CH_TAB_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:CH_TAB",
                             WBMD_EXT_CH_SECTION_CH_TAB_OFFSET);

                    /* Initialize the channel table parameter */
                    sxm_wbmd_ext_ch_tab_param_init(pService);
                } else {
                    ERROR_PKT("Failed to clear CFile section[%u]:EXT_CH_TAB",
                              WBMD_EXT_CH_SECTION_CH_TAB_OFFSET);
                }
            }
#endif
            /* Check extended channel table definition */
            if ((SXM_E_OK == rc) &&
                (sxm_cfile_check(&pService->pCycleData->sFileRoot,
                                 WBMD_EXT_CH_SECTION_CH_DEF_TAB_OFFSET, FALSE) == 0)) {
                /* Corruption detected channel table definition */
                rc = sxm_cfile_clear_section(&pService->pCycleData->sFileRoot,
                                             WBMD_EXT_CH_SECTION_CH_DEF_TAB_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:EXT_CH_DEF_TAB",
                             WBMD_EXT_CH_SECTION_CH_DEF_TAB_OFFSET);

                    /* Initialize the extended channel definition table parameter */
                    sxm_wbmd_ext_ch_def_tab_param_init(pService);
                } else {
                    ERROR_PKT("Failed to clear CFile section[%u]:EXT_CH_DEF_TAB",
                              WBMD_EXT_CH_SECTION_CH_DEF_TAB_OFFSET);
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

            memset(pService->pCycleData, 0, sizeof(WbmdChCycleData));
            sxm_cfile_set_format(&pService->pCycleData->sFileRoot,
                                 WBMD_CH_CYCLE_FILE_NAME,
                                 WBMD_CH_CFILE_SCHEMA_VERSION);

            /* channel table section */
            rc = sxm_cfile_add_section(&pService->pCycleData->sFileRoot,
                            WBMD_CH_SECTION_CH_TAB_OFFSET,
                            CSIZE(WbmdChTableEntries, WBMD_CH_TABLE_NUM));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:CH_TAB (%s)",
                    WBMD_CH_SECTION_CH_TAB_OFFSET, sxm_sdk_format_result(rc));
                    break;
            }

            /* channel table definition section */
            rc = sxm_cfile_add_section(&pService->pCycleData->sFileRoot,
                        WBMD_CH_SECTION_CH_DEF_TAB_OFFSET,
                        CSIZE(WbmdChTableDefinition, WBMD_CH_TABLE_DEF_NUM));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:CH_DEF_TAB (%s)",
                    WBMD_CH_SECTION_CH_DEF_TAB_OFFSET, sxm_sdk_format_result(rc));
                break;
            }

            /* channel table patial collection info section section */
            rc = sxm_cfile_add_section(&pService->pCycleData->sFileRoot,
                                       WBMD_CH_SECTION_COLLECTION_INFO_OFFSET,
                                       CSIZE(WbmdChTableCollectionInfo, WBMD_CH_TABLE_COLLECTION_INFO_NUM));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:CH_PARTIAL_COLLECTION_INFO (%s)",
                          WBMD_CH_SECTION_COLLECTION_INFO_OFFSET, sxm_sdk_format_result(rc));
                break;
            }

#if SXM_USE_WBMD_EXT_IP
            /* extended channel table definition section */
            rc = sxm_cfile_add_section(&pService->pCycleData->sFileRoot,
                                       WBMD_EXT_CH_SECTION_CH_DEF_TAB_OFFSET,
                                       CSIZE(WbmdExtChTableDefinition, WBMD_EXT_CH_TABLE_DEF_NUM));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:CH_DEF_TAB (%s)",
                          WBMD_EXT_CH_SECTION_CH_DEF_TAB_OFFSET, sxm_sdk_format_result(rc));
                break;
            }


#if SXM_USE_NVM_EXT_CH_TABLE
            /* extended channel table section */
            rc = sxm_cfile_add_section(&pService->pCycleData->sFileRoot,
                                       WBMD_EXT_CH_SECTION_CH_TAB_OFFSET,
                                       CSIZE(WbmdExtChTableEntries, WBMD_EXT_CH_TABLE_NUM));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:EXT_CH_TAB (%s)",
                          WBMD_EXT_CH_SECTION_CH_TAB_OFFSET, sxm_sdk_format_result(rc));
                break;
            }
#endif

#endif

            /* re-initialize the table parameters */
            sxm_wbmd_ch_tab_param_init(pService);

#if SXM_USE_WBMD_EXT_IP
            /* re-initialize the extended table parameters */
            sxm_wbmd_ext_ch_tab_param_init(pService);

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
            /* initialize the instances (channel table) */
            sxm_wbmd_ch_tab_instance_init(pService);
#if SXM_USE_WBMD_EXT_IP
            /* initialize the instances (extended channel table)*/
            sxm_wbmd_ext_ch_tab_instance_init(pService);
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
 * This private function to commit WBMD channel cycle file sections.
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
int sxm_wbmd_ch_cfile_commit(WbmdChServiceType *pService, SXMIOStat *pStat)
{
    INT32 rc = SXM_E_OK, num;
    UINT8 sections_update = pService->wbmdChCycleSectionUpdate;

    /********************************/
    /* CHANNEL DEFINTION TABLE      */
    /********************************/
    /* does the channel definition table need saving ? */
    if (ISBITSET(pService->wbmdChCycleSectionUpdate, WBMD_CH_SECTION_CH_DEF_TAB_OFFSET)) {
        /* channel definition member table need updating */
        num = sxm_cfile_secure(pService->pCycle,
            &pService->pCycleData->sFileRoot,
            WBMD_CH_SECTION_CH_DEF_TAB_OFFSET, pStat);
        if (num <= 0) {
            ERROR_PKT("unable to store channel definition C-File section.");
            BITCLRT(byte, pService->wbmdChCycleSectionUpdate, WBMD_CH_SECTION_CH_DEF_TAB_OFFSET);
        }
    }

    /****************************/
    /* CHANNEL TABLE            */
    /****************************/
    /* does the channel table need saving ? */
    if (ISBITSET(pService->wbmdChCycleSectionUpdate, WBMD_CH_SECTION_CH_TAB_OFFSET)) {
        /* channel table need updating */
        num = sxm_cfile_secure(pService->pCycle,
            &pService->pCycleData->sFileRoot,
            WBMD_CH_SECTION_CH_TAB_OFFSET, pStat);
        if (num <= 0) {
            ERROR_PKT("unable to store channel table C-File section.");
            BITCLRT(byte, pService->wbmdChCycleSectionUpdate, WBMD_CH_SECTION_CH_TAB_OFFSET);
        }
    }

#if SXM_USE_WBMD_EXT_IP
    /*****************************************/
    /* EXTENDED CHANNEL DEFINTION TABLE      */
    /*****************************************/
    /* does the extended channel definition table need saving ? */
    if (ISBITSET(pService->wbmdChCycleSectionUpdate, WBMD_EXT_CH_SECTION_CH_DEF_TAB_OFFSET)) {
        /* extended channel definition member table need updating */
        num = sxm_cfile_secure(pService->pCycle,
                               &pService->pCycleData->sFileRoot,
                               WBMD_EXT_CH_SECTION_CH_DEF_TAB_OFFSET, pStat);
        if (num <= 0) {
            ERROR_PKT("unable to store extended channel definition C-File section.");
            BITCLRT(byte, pService->wbmdChCycleSectionUpdate, WBMD_EXT_CH_SECTION_CH_DEF_TAB_OFFSET);
        }
    }
#if (SXM_USE_NVM_EXT_CH_TABLE)
    /*************************************/
    /* EXTENDED CHANNEL TABLE            */
    /*************************************/
    /* does the extended channel table need saving ? */
    if (ISBITSET(pService->wbmdChCycleSectionUpdate, WBMD_EXT_CH_SECTION_CH_TAB_OFFSET)) {
        /* channel table need updating */
        num = sxm_cfile_secure(pService->pCycle,
                               &pService->pCycleData->sFileRoot,
                               WBMD_EXT_CH_SECTION_CH_TAB_OFFSET, pStat);
        if (num <= 0) {
            ERROR_PKT("unable to store extended channel table C-File section.");
            BITCLRT(byte, pService->wbmdChCycleSectionUpdate, WBMD_EXT_CH_SECTION_CH_TAB_OFFSET);
        }
    }
#endif
#endif


    /****************************/
    /* PARTIAL COLLECTION INFO  */
    /****************************/
    /* does the patial collection info need saving ? */
    if (ISBITSET(pService->wbmdChCycleSectionUpdate, WBMD_CH_SECTION_COLLECTION_INFO_OFFSET)) {
        /* patial collection info need updating */
        num = sxm_cfile_secure(pService->pCycle,
                               &pService->pCycleData->sFileRoot,
                               WBMD_CH_SECTION_COLLECTION_INFO_OFFSET, pStat);
        if (num <= 0) {
            ERROR_PKT("unable to store partial collection info C-File section.");
            BITCLRT(byte, pService->wbmdChCycleSectionUpdate, WBMD_CH_SECTION_COLLECTION_INFO_OFFSET);
        }
    }

    /***********************************/
    /* SAVING ROOT                     */
    /***********************************/
    /* safety check on the section total counts before saving root */
    if (pService->wbmdChCycleSectionUpdate != 0) {
        num = sxm_cfile_commit(pService->pCycle, &pService->pCycleData->sFileRoot, pStat);
        if (num <= 0) {
            rc = SXM_E_PIPE;
        }
    }

    if (sections_update != pService->wbmdChCycleSectionUpdate) {
        rc = SXM_E_PIPE;
    }

    pService->wbmdChCycleSectionUpdate ^= sections_update;

    return rc;
}

/*****************************************************************************//**
 * Internal extended channel table memory allocate.
 *
 * This internal functions opens the wbmd channel file
*
 * \retval SXM_E_OK     Memory allocated OK.
 * \retval SXM_E_NOMEM  Memory Allocation Failed.
 *
********************************************************************************/
#if (SXM_USE_WBMD_EXT_IP && !SXM_USE_NVM_EXT_CH_TABLE)
static INT32 sxm_wbmd_ext_ch_memory_alloc(WbmdChServiceType *pService) {
    INT32 rc = SXM_E_OK;
    pService->pWbmdExtChTab = (WbmdExtChTableEntries *)sxe_calloc(1, sizeof(WbmdExtChTableEntries));
    if (pService->pWbmdExtChTab == NULL) {
        ERROR_API("WbmdExtChTableEntries allocation failed");
        rc = SXM_E_NOMEM;
    }
    return rc;
}

/*****************************************************************************//**
 * Internal extended channel table memory free.
 *
 * This internal functions frees memory for ext ch table
 *
********************************************************************************/
static void sxm_wbmd_ext_ch_memory_free(WbmdChServiceType *pService) {
    if (pService != NULL && pService->pWbmdExtChTab != NULL) {
        sxe_free(pService->pWbmdExtChTab);
        pService->pWbmdExtChTab = NULL;
    }
}

#endif

/*****************************************************************************//**
 * Internal wbmd channel service start.
 *
 * This function handles initializing wbmd channel service.
 *
 * \param[in] service   Pointer to the service structure.
 *
 * \retval SXM_E_OK     Startup complete.
 * \retval SXM_E_INVAL  Invalid/undefined service pointer provided.
 ********************************************************************************/
#if ((!SXM_USE_WBMD_EXT_IP) || (SXM_USE_WBMD_EXT_IP && SXM_USE_NVM_EXT_CH_TABLE))
INT32 sxm_wbmd_ch_protocol_start(WbmdChServiceType *pService) {
    INT32 rc;

    /* validation of the service pointer */
    if (pService == NULL) {
        rc = SXM_E_INVAL;
    }
    else {
        /* Open C file */
        rc = sxm_wbmd_ch_cfile_open(pService);

        if (rc == SXM_E_OK) {
            /* default to no sections to save */
            pService->wbmdChCycleSectionUpdate = 0;

            /* initialize the service pointer */
            service = pService;
        }
        else {
            service = NULL;
        }
    }

    return rc;
}
#else 
/*****************************************************************************//**
 * Internal wbmd channel service start including extended channel table.
 *
 * This function handles initializing wbmd channel service.
 *
 * \param[in] service   Pointer to the service structure.
 *
 * \retval SXM_E_OK     Startup complete.
 * \retval SXM_E_INVAL  Invalid/undefined service pointer provided.
 ********************************************************************************/
INT32 sxm_wbmd_ch_protocol_start(WbmdChServiceType *pService) {
    INT32 rc;

    /* validation of the service pointer */
    if (pService == NULL) {
        rc = SXM_E_INVAL;
    } else {

        /* allocate memory for ext ch table */ 
        rc = sxm_wbmd_ext_ch_memory_alloc(pService);

        /* if got memory proceed with c-file */        
        if (rc == SXM_E_OK) {
            /* Open C file */
            rc = sxm_wbmd_ch_cfile_open(pService);

            if (rc == SXM_E_OK) {
                /* Initialize the ext channel table parameter */
                sxm_wbmd_ext_ch_tab_param_init(pService);

                /* default to no sections to save */
                pService->wbmdChCycleSectionUpdate = 0;

                /* initialize the service pointer */
                service = pService;
            } else {
                sxm_wbmd_ext_ch_memory_free(pService);
                service = NULL;
            }
        }
    }

    return rc;
}
#endif

/*****************************************************************************//**
 * Internal wbmd channel service stop.
 *
 * This function handles stopping wbmd channel service.
 *
 ********************************************************************************/
void sxm_wbmd_ch_protocol_stop(WbmdChServiceType *pService) {

    /* stop service access */
    service = NULL;

    /* cycle file */
    if (pService->pCycle != NULL) {
        /* commit this database table */
        if (sxm_wbmd_ch_cfile_commit(pService, NULL) != SXM_E_OK) {
            ERROR_PKT("Unable to store C-File.");
        }

        /* done with the cycle file */
        sxm_cfile_close(pService->pCycle, NULL);
        sxe_free(pService->pCycleData);
    }
    
#if (SXM_USE_WBMD_EXT_IP && !SXM_USE_NVM_EXT_CH_TABLE)
    /* free memory for extended channel table */
    sxm_wbmd_ext_ch_memory_free(pService);
#endif

    return;
}

#undef  DEBUG_VAR
#define DEBUG_VAR ((service != NULL) ? (service->ds.debug_level) : (uint)(-1))

/*****************************************************************************//**
 * This function resets the channel tables collection
 ********************************************************************************/
 static void sxm_wbmd_ch_tab_instance_reset(void) {
    if (chTabNextVer(service) != SXM_WBMD_TABLE_STATE_NOT_AVAIL) {
         size_t idx;
         /* clear all previous AU assembling */
         for (idx = 0; idx < ARRAY_SIZE(service->pWbmdChTabCollectionInfo->auAssemble); ++idx) {
             sxm_wbmd_util_clear_au(&service->pWbmdChTabCollectionInfo->auAssemble[idx]);
         }
         service->pWbmdChTabCollectionInfo->auAssembleMask = 0U;
         memset(service->pWbmdChTabNext, 0, sizeof(*service->pWbmdChTabNext));

         chTabNextVer(service) = SXM_WBMD_INVALID_NEXT_VER;
         chTabNextState(service) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
    }
    return;
}

#if SXM_USE_WBMD_EXT_IP
#if SXM_USE_NVM_EXT_CH_TABLE
/*****************************************************************************//**
 * This function resets the extended channel tables collection
 ********************************************************************************/
 static void sxm_wbmd_ext_ch_tab_instance_reset(void) {  
    if (extChTabNextVer(service) != SXM_WBMD_TABLE_STATE_NOT_AVAIL) {

        /* clear all previous AU assembling */
        sxm_wbmd_util_clear_au(&service->auAssembleExt);
        service->auAssembleMaskExt = 0U;

        memset(service->pWbmdExtChTabNext, 0, sizeof(*service->pWbmdExtChTabNext));

        extChTabNextVer(service) = SXM_WBMD_INVALID_NEXT_VER;
        extChTabNextState(service) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;

    }
    return;
}
#else 
/*****************************************************************************//**
 * This function resets the extended channel tables collection
 ********************************************************************************/
 static void sxm_wbmd_ext_ch_tab_instance_reset(void) {  
     /* clear all previous AU assembling */
     sxm_wbmd_util_clear_au(&service->auAssembleExt);
     service->auAssembleMaskExt = 0U;

     memset(service->pWbmdExtChTab, 0, sizeof(*service->pWbmdExtChTab));

     extChTabCurrVer(service) = SXM_WBMD_INVALID_NEXT_VER;
     extChTabCurrState(service) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
     return;
}

#endif
#endif
/***************************************************************************//**
 *
 * This private function sets up channel updated information after channel table swithch takes place.
 *
 * \param[in] chTablePrevVer  previous version of channel table after switchover
 * \param[in] chTableCurVer   current  version of channel table after switchover
 * \param[in] pWbmdChTabPrev  pointer to previous channel table after switchover
 * \param[in] pWbmdChTabCurr  pointer to current channel table after switchover
 *
 ******************************************************************************/
 static void sxm_wbmd_setup_channels_upadated_info(UINT16 chTablePrevVer, UINT16 chTableCurVer, WbmdChTableEntries *pWbmdChTabPrev, WbmdChTableEntries *pWbmdChTabCurr) {
     UINT16 sid;
     SXM_WBMD_CHANNEL_ENTRY * pPrev;
     SXM_WBMD_CHANNEL_ENTRY * pCurr;

     /* set up versions after the switchover */
     service->wbmdChUpdatedInfo.chTabPrevVer = chTablePrevVer;
     service->wbmdChUpdatedInfo.chTabCurVer = chTableCurVer;

     /* start with no updates marked */
     memset(service->wbmdChUpdatedInfo.updatedMapBasic, 0, sizeof(service->wbmdChUpdatedInfo.updatedMapBasic));
     memset(service->wbmdChUpdatedInfo.updatedMapExtended, 0, sizeof(service->wbmdChUpdatedInfo.updatedMapExtended));

     /* go through channel table by each sid and mark changes */
     for (sid = 0; sid < SXI_SP_MAX_SID_CNT; sid++) {
         /* set up entry pointers */
         pPrev = &pWbmdChTabPrev->chn[sid];
         pCurr = &pWbmdChTabCurr->chn[sid];

         /* make sure both are valid sid's before proceeding with analysis */
         if ((pPrev->valid != 0) && (pCurr->valid != 0)) {
             
             /* mark which fields were added or removed (applies to optional fields) */
             UINT32 vdiff = pPrev->valid ^ pCurr->valid;
             /* mark which fields are present in both structures so makes sence to compare */
             UINT32 vboth = pPrev->valid & pCurr->valid;

             /* check basic fields */
             /* note: even thoch vdiff check is redundant for some of the fields since they are mandatory it does not */
             /* hurt the logic and makes it more robust if these fields are ever made not mandotory */
             if (ISBITSET(vdiff, SXM_CH_NUMBER_VALID) || (pWbmdChTabPrev->chn[sid].chnNum != pWbmdChTabCurr->chn[sid].chnNum) ||
                 ISBITSET(vdiff, SXM_CH_PRIMARY_CAT_VALID) || (pWbmdChTabPrev->chn[sid].primaryCat != pWbmdChTabCurr->chn[sid].primaryCat) ||
                 ISBITSET(vdiff, SXM_CH_NAME_VALID) || (ISBITSET(vboth, SXM_CH_NAME_VALID) && strcmp(pPrev->chnName, pCurr->chnName) != 0)) {

                 SET_BIT_IN_MAP(sid, service->wbmdChUpdatedInfo.updatedMapBasic, SID_MAP_BYTES);
             }
             
             /* check extended fields */
             if (ISBITSET(vdiff, SXM_CH_CONTENT_TYPE_VALID) || (ISBITSET(vboth, SXM_CH_CONTENT_TYPE_VALID) && pPrev->chnConType != pCurr->chnConType) ||
                     ISBITSET(vdiff, SXM_CH_IR_NAV_CLASS_VALID) || (ISBITSET(vboth, SXM_CH_IR_NAV_CLASS_VALID) && pPrev->iRNavClass != pCurr->iRNavClass) ||
                     ISBITSET(vdiff, SXM_CH_LANGUAGE_VALID) || (ISBITSET(vboth, SXM_CH_LANGUAGE_VALID) && pPrev->lang != pCurr->lang) ||
                     ISBITSET(vdiff, SXM_CH_PLAY_ON_SEL_VALID) || (ISBITSET(vboth, SXM_CH_PLAY_ON_SEL_VALID) && pPrev->playOnSelect != pCurr->playOnSelect) ||
                     ISBITSET(vdiff, SXM_CH_XL_VALID) || (ISBITSET(vboth, SXM_CH_XL_VALID) && pPrev->xL != pCurr->xL) ||
                     ISBITSET(vdiff, SXM_CH_LIST_ORDER_VALID) || (ISBITSET(vboth, SXM_CH_LIST_ORDER_VALID) && pPrev->chnListOrder != pCurr->chnListOrder) ||
                     ISBITSET(vdiff, SXM_CH_DESC_VALID) || (ISBITSET(vboth, SXM_CH_DESC_VALID) && pPrev->chnDesc != pCurr->chnDesc) ||
                     ISBITSET(vdiff, SXM_CH_AFFINITY2_VALID) || (ISBITSET(vboth, SXM_CH_AFFINITY2_VALID) && memcmp(pPrev->aff2, pCurr->aff2, sizeof(pCurr->aff2)) != 0) ||
                     ISBITSET(vdiff, SXM_CH_DESC_VALID) || (ISBITSET(vboth, SXM_CH_DESC_VALID) && strcmp(pPrev->chnDesc, pCurr->chnDesc) != 0) ||
                     ISBITSET(vdiff, SXM_CH_TXT1_VALID) || (ISBITSET(vboth, SXM_CH_TXT1_VALID) && strcmp(pPrev->chnTxt1, pCurr->chnTxt1) != 0) ||
                     ISBITSET(vdiff, SXM_CH_SHORT_DESC_VALID) || (ISBITSET(vboth, SXM_CH_SHORT_DESC_VALID) && strcmp(pPrev->chnShortDesc, pCurr->chnShortDesc) != 0)) {

                 SET_BIT_IN_MAP(sid, service->wbmdChUpdatedInfo.updatedMapExtended, SID_MAP_BYTES);
             }
         }
     }

     /* switchover update data is valid now */
     service->wbmdChUpdatedInfo.valid = TRUE;
 }

#if (SXM_USE_GEN8)
  /*****************************************************************************//**
 * This function exposes channel updated information after channel table switchover
 * to other internal subsystems within SXe
 * 
 ********************************************************************************/
 INT32 sxm_wbmd_ch_updated_info_extract(WbmdChUpdatedInfo *pChUpdatedInfo) {

     INT32 rc = SXM_E_OK;

     if (pChUpdatedInfo == NULL) {
         rc = SXM_E_FAULT;
     } else if (service == NULL) {
         rc = SXM_E_STATE;
     } else {
         LOCK(service->service_mutex);
         memcpy(pChUpdatedInfo, &service->wbmdChUpdatedInfo, sizeof(service->wbmdChUpdatedInfo));
         UNLOCK(service->service_mutex);
     }

     return rc;
 }
#endif

 /*****************************************************************************//**
 * This function flips the current channel tables instance 
 * 
 * This internal function flips the current channel tables instance 
 ********************************************************************************/
static void sxm_wbmd_ch_tab_instance_switch(void) {
    UINT16 chTabPrevVer;

    /* make current as next */
    service->pWbmdChTabNext = &service->pWbmdChTabTop[chTabCurrInstance(service)];

    /* make current */
    chTabCurrInstance(service) ^= 1U;
    service->pWbmdChTabCurr = &service->pWbmdChTabTop[chTabCurrInstance(service)];

    /* flip the version number */
    chTabPrevVer = chTabCurrVer(service);
    chTabCurrVer(service) = (ushort)chTabNextVer(service);

    /* service is available */
    chTabCurrState(service) = SXM_WBMD_TABLE_STATE_AVAIL;

    /* there is an update for the channel file system */
    BITSET(service->wbmdChCycleSectionUpdate, WBMD_CH_SECTION_CH_TAB_OFFSET);

    /* set up which channels were updated due to channel table switch */
    sxm_wbmd_setup_channels_upadated_info(chTabPrevVer, chTabCurrVer(service), service->pWbmdChTabNext, service->pWbmdChTabCurr);

    return;
}

 /*****************************************************************************//**
 * This function flips the current extemded channel tables instance 
 * 
 * This internal function flips the current extended channel tables instance 
 ********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
static void sxm_wbmd_ext_ch_tab_instance_switch(void) {
#if SXM_USE_NVM_EXT_CH_TABLE
    UINT16 extChTabPrevVer;

    /* make current as next */
    service->pWbmdExtChTabNext = &service->pWbmdExtChTabTop[extChTabCurrInstance(service)];

    /* make current */
    extChTabCurrInstance(service) ^= 1U;
    service->pWbmdExtChTabCurr = &service->pWbmdExtChTabTop[extChTabCurrInstance(service)];

    /* flip the version number */
    extChTabPrevVer = extChTabCurrVer(service);
    extChTabCurrVer(service) = (ushort)extChTabNextVer(service);

    /* service is available */
    extChTabCurrState(service) = SXM_WBMD_TABLE_STATE_AVAIL;

    /* there is an update for the channel file system */
    BITSET(service->wbmdChCycleSectionUpdate, WBMD_EXT_CH_SECTION_CH_TAB_OFFSET);
#endif

    return;
}
#endif

/*****************************************************************************//**
 *
 * This function parses constants data from the channel table.
 *
 ********************************************************************************/
static void sxm_wbmd_ch_table_header_parse(void) {
    int j;

    memset(service->pWbmdChTabHeader, 0, sizeof(*service->pWbmdChTabHeader));

    for (j = 0; j < service->pWbmdChDefTab->lbno; ++j) {
        TdsLabel * const lbl = &service->pWbmdChDefTab->label[j];
        switch ((WbmdChMetadataIndex)lbl->lbid) {
            case WBMD_CH_MAX_BACK_SKIP_MI: {
                service->pWbmdChTabHeader->maxBackSkip = (UINT8)lbl->dval.num[0];
                BITSET(service->pWbmdChTabHeader->valid, SXM_CH_HDR_MAX_BACK_SKIP_VALID);
            }
            break;
            case WBMD_CH_MAX_FWD_SKIP_MI: {
                service->pWbmdChTabHeader->maxFwdSkip = (UINT8)lbl->dval.num[0];
                BITSET(service->pWbmdChTabHeader->valid, SXM_CH_HDR_MAX_FWD_SKIP_VALID);
            }
            break;
            case WBMD_CH_BACK_SKIP_DUR_MI: {
                service->pWbmdChTabHeader->backSkipDur = (UINT8)lbl->dval.num[0];
                BITSET(service->pWbmdChTabHeader->valid, SXM_CH_HDR_BACK_SKIP_DUR_VALID);
            }
            break;
            case WBMD_CH_FWD_SKIP_DUR_MI: {
                service->pWbmdChTabHeader->fwdSkipDur = (UINT8)lbl->dval.num[0];
                BITSET(service->pWbmdChTabHeader->valid, SXM_CH_HDR_FWD_SKIP_DUR_VALID);
            }
            break;
            case WBMD_CH_MAX_LOVED_SONG_DUR_MI: {
                service->pWbmdChTabHeader->maxLovedSongsDur = (UINT8)lbl->dval.num[0];
                BITSET(service->pWbmdChTabHeader->valid, SXM_CH_HDR_MAX_LOVED_SONG_DUR_VALID);
            }
            break;
            case WBMD_CH_MAX_LOVED_SONG_CNT_MI: {
                service->pWbmdChTabHeader->maxLovedSongCount = (UINT8)lbl->dval.num[0];
                BITSET(service->pWbmdChTabHeader->valid, SXM_CH_HDR_MAX_LOVED_SONG_CNT_VALID);
            }
            break;
            case WBMD_CH_RECOMMENDATION_VALUES_MI: {
                if (lbl->valid == 0) {
                    ERROR_PKT("Array size definition is invalid for Recommendation Values");
                }
                else if (lbl->arraymax > ARRAY_SIZE(service->pWbmdChTabHeader->recommendationValues)) {
                    ERROR_PKT("The Recommendation Values array is too big, size is %u", (uint)lbl->arraymax);
                }
                else {
                    UINT8 idx;
                    for (idx = 0U; idx < lbl->arraymax; ++idx) {
                        service->pWbmdChTabHeader->recommendationValues[idx] = (UINT8)lbl->dval.num[idx];
                    }
                    service->pWbmdChTabHeader->recommendationValuesCount = (UINT8)lbl->arraymax;
                    BITSET(service->pWbmdChTabHeader->valid, SXM_CH_HDR_RECOMMENDATION_VALUES_VALID);
                }
            }
            break;
            case WBMD_CH_FREE_TO_AIR_MI: {
                service->pWbmdChTabHeader->freeToAir = (BOOL)lbl->dval.num[0];
            }
            break;
            default: {
                DEBUG_PKT("Unsupported MI %d", (int)lbl->lbid);
            }
            break;
        }
    }

    return;
}

/*****************************************************************************//**
 * This function parses data from the channel table from CARID 1
 *
 * This function parses data from the channel table.
 *
 * \param  pkt              Pointer to a buffer containing raw received data
 * \param  entctExtracted   Pointer to count of how many entries actually extracted.
 * \param  pWbmdChTab       Pointer to channel table.
 ********************************************************************************/
static INT32 sxm_wbmd_ch_table_parse(SXMBitBuff *pkt, UINT16 *entctExtracted, WbmdChTableEntries *pWbmdChTab) {
    INT32 rc = SXM_E_OK;
    WbmdDefTable *pWbmdDefTable = service->pWbmdChDefTab;
    SXM_WBMD_CHANNEL_ENTRY *pChEntry = &service->tempChTableEntry;

    *entctExtracted = 0;

    /* lets extract the data from the AU */
    do {
        UINT32 j = 0;

        /* if no def labels get out. defensive prog &  cw warning */
        DEBUG_PKT("lbno:%d", pWbmdDefTable->lbno);
        if (pWbmdDefTable->lbno == 0) {
            rc = SXM_E_ERROR;
            break;
        }

        /* defensive programming if no data in packet */
        if (pkt->e <= pkt->b) {
            ERROR_PKT("Channel Table: no data in the Access Unit");
            rc = SXM_E_ERROR;
            break;
        }

        /* init before parsing au */
        memset(pChEntry, 0, sizeof(*pChEntry));

        /* go through all the MI definitions */
        for (j = 0; (j < pWbmdDefTable->lbno) && (rc == SXM_E_OK); ++j) {
            TdsLabel * const lbl = &pWbmdDefTable->label[j];
            DEBUG_PKT("Idx:%d, Label:%d, lbtype:%d, dtype:%d",
                      j, lbl->lbid, lbl->lbtype, lbl->dtype);
            /* for each MI */
            switch ((WbmdChMetadataIndex)lbl->lbid) {
                case WBMD_CH_WSID_MI:
                    if (FLAG()) {
                        /* get the wsid  */
                        rc = NEXT_TDS(&pChEntry->sid, sizeof(UINT16), 0, lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid WSID Field (%s)", sxm_sdk_format_result(rc));
                            break;
                        }
                        BITSET(pChEntry->valid, SXM_CH_WSID_VALID);
                        DEBUG_PKT("Set WSID field");
                    } else {
                        ERROR_PKT("Mandatory WSID field is missing");
                        rc = SXM_E_ERROR;
                    }
                    break;
                case WBMD_CH_NUMBER_MI:
                    if (FLAG()) {
                        /* get the channel number  */
                        rc = NEXT_TDS(&pChEntry->chnNum, sizeof(UINT16), 0, lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid CH_NUMBER Field (%s)", sxm_sdk_format_result(rc));
                        }
                        else {
                            BITSET(pChEntry->valid, SXM_CH_NUMBER_VALID);
                            DEBUG_PKT("Set CH NUMBER field");
                        }
                    }
                    else {
                        ERROR_PKT("Mandatory CH NUMBER field is missing");
                        rc = SXM_E_ERROR;
                    }
                    break;
                case WBMD_CH_NAME_MI:
                    if (FLAG()) {
                        /* get the channel name */
                        rc = NEXT_TDS(&pChEntry->chnName[0], sizeof(char), sizeof(pChEntry->chnName), lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid CH_NAME Field (%s)", sxm_sdk_format_result(rc));
                        }
                        else {
                            BITSET(pChEntry->valid, SXM_CH_NAME_VALID);
                            DEBUG_PKT("Set CH NAME field");
                        }
                    }
                    break;
                case WBMD_CH_DESC_MI:
                    if (FLAG()) {
                        /* get the channel description */
                        rc = NEXT_TDS(&pChEntry->chnDesc[0], sizeof(char), sizeof(pChEntry->chnDesc), lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid CH_DESC Field (%s)", sxm_sdk_format_result(rc));
                        }
                        else {
                            BITSET(pChEntry->valid, SXM_CH_DESC_VALID);
                            DEBUG_PKT("Set CH DESC field");
                        }
                    }
                    break;
                case WBMD_CH_XL_MI:
                    if (FLAG()) {
                        /* get the channel xl */
                        rc = NEXT_TDS(&pChEntry->xL, sizeof(UINT8), 0, lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid CH_XL Field (%s)", sxm_sdk_format_result(rc));
                        }
                        else {
                            BITSET(pChEntry->valid, SXM_CH_XL_VALID);
                            DEBUG_PKT("Set CH XL field");
                        }
                    }
                    break;
                case WBMD_CH_LIST_ORDER_MI:
                    if (FLAG()) {
                        /* get the channel list order */
                        rc = NEXT_TDS(&pChEntry->chnListOrder, sizeof(UINT16), 0, lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid CH_LIST_ORDER Field (%s)", sxm_sdk_format_result(rc));
                        }
                        else {
                            BITSET(pChEntry->valid, SXM_CH_LIST_ORDER_VALID);
                            DEBUG_PKT("Set CH LIST ORDER field");
                        }
                    }
                    break;
                case WBMD_CH_PLAY_ON_SEL_MI:
                    if (FLAG()) {
                        /* get the channel play on select */
                        rc = NEXT_TDS(&pChEntry->playOnSelect, sizeof(UINT8), 0, lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid CH_PLAY_ON_SEL Field (%s)", sxm_sdk_format_result(rc));
                        }
                        else {
                            BITSET(pChEntry->valid, SXM_CH_PLAY_ON_SEL_VALID);
                            DEBUG_PKT("Set CH PLAY ON SELECT field");
                        }
                    }
                    break;
                case WBMD_CH_CONTENT_TYPE_MI:
                    if (FLAG()) {
                        /* get the channel play on select */
                        rc = NEXT_TDS(&pChEntry->chnConType, sizeof(UINT8), 0, lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid CH_CONTENT_TYPE Field (%s)", sxm_sdk_format_result(rc));
                        }
                        else {
                            BITSET(pChEntry->valid, SXM_CH_CONTENT_TYPE_VALID);
                            DEBUG_PKT("Set CH CONTENT TYPE field");
                        }
                    }
                    break;
                case WBMD_CH_IR_NAV_CLASS_MI:
                    if (FLAG()) {
                        /* get the channel ir nav class */
                        rc = NEXT_TDS(&pChEntry->iRNavClass, sizeof(UINT8), 0, lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid CH_IR_NAV_CLASS Field (%s)", sxm_sdk_format_result(rc));
                        }
                        else {
                            BITSET(pChEntry->valid, SXM_CH_IR_NAV_CLASS_VALID);
                            DEBUG_PKT("Set CH IR NAV CLASS field");
                        }
                    }
                    break;
                case WBMD_CH_LANGUAGE_MI:
                    if (FLAG()) {
                        /* get the channel language */
                        rc = NEXT_TDS(&pChEntry->lang, sizeof(UINT8), 0, lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid CH_LANGUAGE Field (%s)", sxm_sdk_format_result(rc));
                        }
                        else {
                            BITSET(pChEntry->valid, SXM_CH_LANGUAGE_VALID);
                            DEBUG_PKT("Set CH LANGUAGE field");
                        }
                    }
                    break;
                case WBMD_CH_PRIMARY_CAT_MI:
                    if (FLAG()) {
                        /* get the channel category id */
                        rc = NEXT_TDS(&pChEntry->primaryCat, sizeof(UINT8), 0, lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid CH_PRIMARY_CAT Field (%s)", sxm_sdk_format_result(rc));
                        }
                        else {
                            if ((pChEntry->primaryCat != 0) && (pChEntry->primaryCat <= SXM_WBMD_CAT_MAX_NUM)) {
                                BITSET(pChEntry->valid, SXM_CH_PRIMARY_CAT_VALID);
                                DEBUG_PKT("Set CH PRIMARY CAT field");
                            }
                            else {
                                ERROR_PKT("Out of range CH PRIMARY CAT Field (%d)", pChEntry->primaryCat);
                                rc = SXM_E_ERROR;
                            }
                        }
                    }
                    else {
                        ERROR_PKT("wbmd ch table - protocol error: primary category missing");
                        rc = SXM_E_ERROR;
                    }
                    break;
                case WBMD_CH_TXT1_MI:
                   if (FLAG()) {
                        /* get the short channel name */
                        rc = NEXT_TDS(&pChEntry->chnTxt1[0], sizeof(char), sizeof(pChEntry->chnTxt1), lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid CH_TXT1 Field (%s)", sxm_sdk_format_result(rc));
                        }
                        else {
                            BITSET(pChEntry->valid, SXM_CH_TXT1_VALID);
                            DEBUG_PKT("Set CH TXT1 field");
                        }
                    }
                    break;
                case WBMD_CH_SDESC_MI:
                   if (FLAG()) {
                       /* get the short channel description */
                       rc = NEXT_TDS(&pChEntry->chnShortDesc[0], sizeof(char), sizeof(pChEntry->chnShortDesc), lbl);
                       if (rc != SXM_E_OK) {
                           ERROR_PKT("Invalid CH SDESC Field (%s)", sxm_sdk_format_result(rc));
                       }
                       else {
                           BITSET(pChEntry->valid, SXM_CH_SHORT_DESC_VALID);
                           DEBUG_PKT("Set CH SDESC field");
                       }
                   }
                   break;
                case WBMD_CH_AFFINITY2_MI:
                    if (FLAG()) {
                        UINT32 affCount;
                        rc = NEXT_TDS_ARRAY(&pChEntry->aff2[0],
                                            sizeof(UINT16),
                                            SXM_WBMD_CHN_AFFIN2_MAX_SIZE,
                                            lbl,
                                            &affCount);

                        if (((rc != SXM_E_OK) && (rc != SXM_E_BUF_SIZE)) || (affCount == 0)) {
                            ERROR_PKT("Invalid channel affinity2 List Field (%s)", sxm_sdk_format_result(rc));
                        }
                        else {
                            BITSET(pChEntry->valid, SXM_CH_AFFINITY2_VALID);
                            DEBUG_PKT("Set CH AFFINITY2 field");
                        }
                    }
                    break;
                case WBMD_CH_POPULARITY_MI:
                    if (FLAG()) {
                        /* get the channel popularity */
                        rc = NEXT_TDS(&pChEntry->chnPopularity, sizeof(UINT16), 0, lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid CH_POPULARITY Field (%s)", sxm_sdk_format_result(rc));
                        }
                        else {
                            BITSET(pChEntry->valid, SXM_CH_POPULARITY_VALID);
                            DEBUG_PKT("Set CH POPULARITY field");
                        }
                    }
                    break;
                case WBMD_CH_NAME8_MI:
                    if (FLAG()) {
                        /* get the short channel name */
                        rc = NEXT_TDS(&pChEntry->chnShortName[0], sizeof(char), sizeof(pChEntry->chnShortName), lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid WBMD_CH_NAME8_MI Field (%s)", sxm_sdk_format_result(rc));
                        }
                        else {
                            BITSET(pChEntry->valid, SXM_CH_SHORT_NAME_VALID);
                            DEBUG_PKT("Set WBMD_CH_NAME8_MI field");
                        }
                    }
                    else {
                        DEBUG_PKT("Expected field CH_SHORT_NAME is missing");
                    }
                    break;
                case WBMD_CH_AFLAGS_MI:
                    if (FLAG()) {
                        /* get the channel aflag that contains a set of bits that give attributes for a channel  */
                        rc = NEXT_TDS(&pChEntry->aflags, sizeof(UINT8), 0, lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid CH_AFLAGS Field (%s)", sxm_sdk_format_result(rc));
                        }
                        else {
                            BITSET(pChEntry->valid, SXM_CH_AFLAGS_VALID);
                            DEBUG_PKT("Set CH AFLAGS field");
                        }
                    }
                    break;
                default:
                    /* not known entry need to skip */
                    rc = SKIP_TDS(lbl);
                    if (rc != SXM_E_OK) {
                        ERROR_PKT("Error while skipping unknown Label ID: %u (%s)",
                                  lbl->lbid, sxm_sdk_format_result(rc));
                        break;
                    }
                    DEBUG_PKT("Skipped unknown Label ID %u", lbl->lbid);
                    break;
            }

            /* make sure no error in parsing */
            if ((pkt->err != 0) || (rc != SXM_E_OK)) {
                rc = SXM_E_ERROR;
                ERROR_PKT("Channel Table entry[%u] parsing error, label[%u] mi: %u",
                          *entctExtracted, j, lbl->lbid);
            }
        }

        /*******************************************************************/
        /* ALL FIELDS FOUND FROM DEFINITION CHECK? RANGE CHECK AND SAVING  */
        /*******************************************************************/
        if (rc == SXM_E_OK) {
            /* check that sid/channel in range and if ok store */
            if ((pChEntry->sid <= WBMD_CH_SID_VAL_MAX) &&
                (pChEntry->chnNum <= WBMD_CH_NUM_VAL_MAX) &&
                (pChEntry->primaryCat != 0) &&
                (pChEntry->primaryCat <= SXM_WBMD_CAT_MAX_NUM))
            {
                /* table update row data */
                pWbmdChTab->chn[pChEntry->sid] = service->tempChTableEntry;
                SXM_WBMD_CH_LOG_ENTRY_ROW(pChEntry->sid);
            }

            /* advance extracted entry count */
            ++(*entctExtracted);
        }

    } while ((rc == SXM_E_OK) && (pkt->e > pkt->b));

    return rc;
}

#if SXM_USE_WBMD_EXT_IP
/*****************************************************************************//**
 * This function parses data from the extended channel table from CARID 1
 *
 * This function parses data from the extended channel table.
 *
 * \param  pkt              Pointer to a buffer containing raw received data
 * \param  entctExtracted   Pointer to count of how many entries actually extracted.
 * \param  pWbmdExtChTab    Pointer to extended channel table.
 ********************************************************************************/
static INT32 sxm_wbmd_ext_ch_table_parse(SXMBitBuff *pkt, UINT16 *entctExtracted, WbmdExtChTableEntries *pWbmdExtChTab) {
    INT32 rc = SXM_E_OK;
    WbmdDefTable *pWbmdDefTable = service->pWbmdExtChDefTab;
    SXM_WBMD_EXT_CHANNEL_ENTRY *pExtChEntry = &service->tempExtChTableEntry;

    *entctExtracted = 0;

    /* lets extract the data from the AU */
    do {
        UINT32 j = 0;

        /* if no def labels get out. defensive prog & cw warning */
        DEBUG_PKT("lbno:%d", pWbmdDefTable->lbno);
        if (pWbmdDefTable->lbno == 0) {
            rc = SXM_E_ERROR;
            break;
        }

        /* defensive programming if no data in packet */
        if (pkt->e <= pkt->b) {
            ERROR_PKT("Extended Channel Table: no data in the Access Unit");
            rc = SXM_E_ERROR;
            break;
        }

        /* init before parsing au */
        memset(pExtChEntry, 0, sizeof(*pExtChEntry));

        /* go through all the MI definitions */
        for (j = 0; (j < pWbmdDefTable->lbno) && (rc == SXM_E_OK); ++j) {
            TdsLabel * const lbl = &pWbmdDefTable->label[j];
            DEBUG_PKT("Idx:%d, Label:%d, lbtype:%d, dtype:%d",
                      j, lbl->lbid, lbl->lbtype, lbl->dtype);
            /* for each MI */
            switch ((WbmdChMetadataIndex)lbl->lbid) {
                case WBMD_EXT_CH_ESID_MI:
                    if (FLAG()) {
                        /* get the esid  */
                        rc = NEXT_TDS(&pExtChEntry->eSid, sizeof(pExtChEntry->eSid), 0, lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid ESID Field (%s)", sxm_sdk_format_result(rc));
                            break;
                        }
                        BITSET(pExtChEntry->valid, SXM_EXT_CH_ESID_VALID);
                        DEBUG_PKT("Set ESID field");
                    } else {
                        ERROR_PKT("Mandatory ESID field is missing");
                        rc = SXM_E_ERROR;
                    }
                    break;
                case WBMD_EXT_CH_NUMBER_MI:
                    if (FLAG()) {
                        /* get the extended channel number  */
                        rc = NEXT_TDS(&pExtChEntry->chnNum, sizeof(UINT16), 0, lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid CH_NUMBER Field (%s)", sxm_sdk_format_result(rc));
                        } else {
                            BITSET(pExtChEntry->valid, SXM_EXT_CH_NUMBER_VALID);
                            DEBUG_PKT("Set EXT CH NUMBER field");
                        }
                    } else {
                        ERROR_PKT("Mandatory EXT CH NUMBER field is missing");
                        rc = SXM_E_ERROR;
                    }
                    break;
                case WBMD_EXT_CH_NAME_MI:
                    if (FLAG()) {
                        /* get the extemded channel name */
                        rc = NEXT_TDS(&pExtChEntry->chnName[0], sizeof(char), sizeof(pExtChEntry->chnName), lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid EXT_CH_NAME Field (%s)", sxm_sdk_format_result(rc));
                        } else {
                            BITSET(pExtChEntry->valid, SXM_EXT_CH_NAME_VALID);
                            DEBUG_PKT("Set EXT CH NAME field");
                        }
                    }
                    break;
                case WBMD_EXT_CH_DESC_MI:
                    if (FLAG()) {
                        /* get the extended channel description */
                        rc = NEXT_TDS(&pExtChEntry->chnDesc[0], sizeof(char), sizeof(pExtChEntry->chnDesc), lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid EXT_CH_DESC Field (%s)", sxm_sdk_format_result(rc));
                        } else {
                            BITSET(pExtChEntry->valid, SXM_EXT_CH_DESC_VALID);
                            DEBUG_PKT("Set CH DESC field");
                        }
                    }
                    break;
                case WBMD_EXT_CH_LIST_ORDER_MI:
                    if (FLAG()) {
                        /* get the extended channel list order */
                        rc = NEXT_TDS(&pExtChEntry->chnListOrder, sizeof(UINT16), 0, lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid EXT_CH_LIST_ORDER Field (%s)", sxm_sdk_format_result(rc));
                        } else {
                            BITSET(pExtChEntry->valid, SXM_EXT_CH_LIST_ORDER_VALID);
                            DEBUG_PKT("Set EXT CH LIST ORDER field");
                        }
                    }
                    break;
                case WBMD_EXT_CH_LANGUAGE_MI:
                    if (FLAG()) {
                        /* get the extended channel language */
                        rc = NEXT_TDS(&pExtChEntry->lang, sizeof(UINT8), 0, lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid EXT_CH_LANGUAGE Field (%s)", sxm_sdk_format_result(rc));
                        } else {
                            BITSET(pExtChEntry->valid, SXM_EXT_CH_LANGUAGE_VALID);
                            DEBUG_PKT("Set EXT CH LANGUAGE field");
                        }
                    }
                    break;
                case WBMD_EXT_CH_CATID_MI:
                    if (FLAG()) {
                        /* get the extended channel category id */
                        rc = NEXT_TDS(&pExtChEntry->categoryId, sizeof(UINT8), 0, lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid EXT_CATEGORY_ID Field (%s)", sxm_sdk_format_result(rc));
                        } else {
                            if ((pExtChEntry->categoryId != 0) && (pExtChEntry->categoryId <= SXM_WBMD_CAT_MAX_NUM)) {
                                BITSET(pExtChEntry->valid, SXM_EXT_CH_CAT_ID_VALID);
                                DEBUG_PKT("Set CH EXT CATEGORY ID field");
                            } else {
                                ERROR_PKT("Out of range EXT_CATEGORY_ID Field (%d)", pExtChEntry->categoryId);
                                rc = SXM_E_ERROR;
                            }
                        }
                    } else {
                        ERROR_PKT("wbmd ext ch table - protocol error: category id missing");
                        rc = SXM_E_ERROR;
                    }
                    break;
                case WBMD_EXT_CH_TXT1_MI:
                    if (FLAG()) {
                        /* get the extended channel name */
                        rc = NEXT_TDS(&pExtChEntry->chnTxt1[0], sizeof(char), sizeof(pExtChEntry->chnTxt1), lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid EXT_CH_TXT1 Field (%s)", sxm_sdk_format_result(rc));
                        } else {
                            BITSET(pExtChEntry->valid, SXM_EXT_CH_TXT1_VALID);
                            DEBUG_PKT("Set EXT CH TXT1 field");
                        }
                    }
                    break;
                case WBMD_EXT_CH_SDESC_MI:
                    if (FLAG()) {
                        /* get the short channel description  */
                        rc = NEXT_TDS(&pExtChEntry->chnSDesc[0], sizeof(char), sizeof(pExtChEntry->chnSDesc), lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid EXT_CH_SDESC Field (%s)", sxm_sdk_format_result(rc));
                        } else {
                            BITSET(pExtChEntry->valid, SXM_EXT_CH_SDESC_VALID);
                            DEBUG_PKT("Set CH SHORT DESC field");
                        }
                    }
                    break;
               case WBMD_EXT_CH_NAME8_MI:
                   if (FLAG()) {
                       /* get the short extended channel name */
                       rc = NEXT_TDS(&pExtChEntry->chnShortName[0], sizeof(char), sizeof(pExtChEntry->chnShortName), lbl);
                       if (rc != SXM_E_OK) {
                           ERROR_PKT("Invalid WBMD_EXT_CH_NAME8_MI Field (%s)", sxm_sdk_format_result(rc));
                       } else {
                           BITSET(pExtChEntry->valid, SXM_EXT_CH_SHORT_NAME_VALID);
                           DEBUG_PKT("Set WBMD_EXT_CH_NAME8_MI field");
                       }
                   } else {
                       DEBUG_PKT("Expected field CH_SHORT_NAME is missing");
                   }
                   break;
               default:
                    /* not known entry need to skip */
                    rc = SKIP_TDS(lbl);
                    if (rc != SXM_E_OK) {
                        ERROR_PKT("Error while skipping unknown Label ID: %u (%s)",
                                  lbl->lbid, sxm_sdk_format_result(rc));
                        break;
                    }
                    DEBUG_PKT("Skipped unknown Label ID %u", lbl->lbid);
                    break;
            }

            /* make sure no error in parsing */
            if ((pkt->err != 0) || (rc != SXM_E_OK)) {
                rc = SXM_E_ERROR;
                ERROR_PKT("Extended Channel Table entry[%u] parsing error, label[%u] mi: %u",
                          *entctExtracted, j, lbl->lbid);
            }
        }

        /*******************************************************************/
        /* ALL FIELDS FOUND FROM DEFINITION CHECK? RANGE CHECK AND SAVING  */
        /*******************************************************************/
        if (rc == SXM_E_OK) {
            /* check that esid/channel in range and if ok store */
            if ((pExtChEntry->eSid >= SXM_ARCH_NUM_EXT_SAT_ON_IP_SIDS) &&
                (pExtChEntry->eSid < SXM_ARCH_NUM_EXT_IP_SIDS) &&
                (pExtChEntry->chnNum <= WBMD_EXT_CH_NUM_VAL_MAX) &&
                (pExtChEntry->categoryId != 0) &&
                (pExtChEntry->categoryId <= SXM_WBMD_CAT_MAX_NUM))
            {
                /* table update row data */
                pWbmdExtChTab->chn[EXT_CHN_ESID_TO_ESID_INDEX(pExtChEntry->eSid)] = service->tempExtChTableEntry;
                SXM_WBMD_EXT_CH_LOG_ENTRY_ROW(pExtChEntry->eSid);
            }

            /* advance extracted entry count */
            ++(*entctExtracted);
        }

    } while ((rc == SXM_E_OK) && (pkt->e > pkt->b));


    return rc;
}
#endif

/*****************************************************************************//**
 * Internal wbmd channel service request.
 * 
 * This function handles request callback indication pointer.
 *
 * \param[in] request the request callback function
 * \param[in] filter required request filtration
 *
 ********************************************************************************/
void sxm_wbmd_ch_protocol_request(SXMWBMDRequestCallback request,  byte filter) {

    /* safety check that the service is still running */
    if (service != NULL) {
        /* save the request pointer */
        service->ds.filter = filter;
        service->ds.request = request;
    }

    return;
}

/*****************************************************************************//**
 * Notifies the listener via the request callback if it has been set and the
 * current version of the data is valid
 ********************************************************************************/
void sxm_wbmd_ch_protocol_notify_current(void) {
    /* Do the notification */
    LOCK(service->service_mutex);
    if ((chTabCurrVer(service) != SXM_WBMD_INVALID_CURR_VER) &&
        (chTabCurrState(service) == SXM_WBMD_TABLE_STATE_AVAIL))
    {
        UNLOCK(service->service_mutex);
        if (service->ds.request != NULL) {
            /* let the application know of the new channel tables */
            service->ds.request(SXM_WBMD_TYPE_CHN_UPDATED,
                SXM_WBMD_BUILD_PARAM(chTabCurrVer(service), SXM_WBMD_PARAM_CHN_UPDATED_FULL));
        }
        sxm_audio_do_callback_wbmd_ch_table_update();
    }
    else {
        UNLOCK(service->service_mutex);
    }

#if SXM_USE_WBMD_EXT_IP
   if(sxm_wbmd_get_ext_control() == SXM_SDK_DECODE_SAT_AND_IP_TABLES) {
        /* Do the notification */
        LOCK(service->service_mutex);
        if ((extChTabCurrVer(service) != SXM_WBMD_INVALID_CURR_VER) &&
            (extChTabCurrState(service) == SXM_WBMD_TABLE_STATE_AVAIL))
        {
            UNLOCK(service->service_mutex);
            if (service->ds.request != NULL) {
                /* let the application know of the new extended channel tables */
                service->ds.request(SXM_WBMD_TYPE_EXT_CHN_UPDATED,
                    SXM_WBMD_BUILD_PARAM(extChTabCurrVer(service), SXM_WBMD_PARAM_EXT_CHN_UPDATED_FULL));
            }
        }
        else {
            UNLOCK(service->service_mutex);
        }
    }
#endif

    return;
}

/*****************************************************************************//**
 * Decode AU data for a Table Def message.
 * 
 * This function extracts the Table Definition for this service.
 *
 * \param[in] pkt   Pointer to the bit buffer containing the AU data.
 *
 ********************************************************************************/
void sxm_wbmd_ch_table_def_au(SXMBitBuff *pkt) {

    /****************************/
    /* CH DEFINTION TABLE       */
    /****************************/
    /* start processing the channel table definition AU */

    /* Is the category table service active ? */
    if (service == NULL) {
        /* not active */
        ERROR_PKT("Service is not running");
    }
    /* Is the channel table definition missing ? */
    else if (service->pWbmdChDefTab == NULL) {
        ERROR_PKT("Channels Table memory is not allocated");
    }
    else {
        /* process the channel definition table */
        int rc = sxm_wbmd_util_table_def_au(pkt, service->pWbmdChDefTab);
        if (SXM_E_OK == rc) {
            LOCK(service->service_mutex);
            /* Is it a new channel definition table ? */
            if (chDefTabVer(service) != service->pWbmdChDefTab->tdver) {
                /* update the new version number */
                chDefTabVer(service) = service->pWbmdChDefTab->tdver;

                /* Reset the on-going collection since we need to start
                 * collecting from scratch
                 */
                sxm_wbmd_ch_tab_instance_reset();

                /* new channel definition table, need to update C file */
                BITSET(service->wbmdChCycleSectionUpdate, WBMD_CH_SECTION_CH_DEF_TAB_OFFSET);
                DEBUG_PKT("New table version %u", service->pWbmdChDefTab->tdver);

                SXM_WBMD_CH_LOG_DEFINITON_DATA_COMPLETE(service->pWbmdChDefTab->tdver);
            }
            else {
                DEBUG_PKT("Already saved tabver: %u", chDefTabVer(service));
            }

            sxm_wbmd_ch_table_header_parse();
            UNLOCK(service->service_mutex);
        }
        else {
            ERROR_PKT("Channel table definition processing failed");
        }
    }

    return;
}


/*****************************************************************************//**
 * Decode AU data for a Table Def message.
 * 
 * This function extracts the Table Definition for this service.
 *
 * \param[in] pkt   Pointer to the bit buffer containing the AU data.
 *
 ********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
void sxm_wbmd_ext_ch_table_def_au(SXMBitBuff *pkt) {
    /****************************/
    /* EXT CH DEFINTION TABLE       */
    /****************************/
    /* start processing the extended channel table definition AU */

    /* Is the category table service active ? */
    if (service == NULL) {
        /* not active */
        ERROR_PKT("Service is not running");
    }
    /* Is the channel table definition missing ? */
    else if (service->pWbmdExtChDefTab == NULL) {
        ERROR_PKT("Extended channels Table memory is not allocated");   
    } else {
        /* process the channel definition table */
        int rc = sxm_wbmd_util_table_def_au(pkt, service->pWbmdExtChDefTab);
        if (SXM_E_OK == rc) {
            LOCK(service->service_mutex);
            /* Is it a new ext channel definition table ? */
            if (extChDefTabVer(service) != service->pWbmdExtChDefTab->tdver) {
                /* update the new version number */
                extChDefTabVer(service) = service->pWbmdExtChDefTab->tdver;

                /* Reset the on-going collection since we need to start
                * collecting from scratch
                */
                sxm_wbmd_ext_ch_tab_instance_reset();          

                /* new extended channel definition table, need to update C file */
                BITSET(service->wbmdChCycleSectionUpdate, WBMD_EXT_CH_SECTION_CH_DEF_TAB_OFFSET);
                DEBUG_PKT("New table version %u", service->pWbmdExtChDefTab->tdver);

                SXM_WBMD_EXT_CH_LOG_DEFINITON_DATA_COMPLETE(service->pWbmdExtChDefTab->tdver);
            } else {
                DEBUG_PKT("Already saved tabver: %u", extChDefTabVer(service));
            }

            UNLOCK(service->service_mutex);
        } else {
            ERROR_PKT("Extended Channel table definition processing failed");
        }
    }

    return;
}
#endif

/*****************************************************************************//**
 * Process the WB channel table data
 * 
 * This function process the WB channel table data. 
 *
 * \param  pkt    Pointer to a buffer containing raw received data.
 * \param  band   The data source band
 * 
 ********************************************************************************/
void sxm_wbmd_ch_table_entry_au(SXMBitBuff *pkt, WbmdSourceBand band) {

    WbmdAuHeader auHdr;
    UINT16 activeChVer;

    ENTER_PKT("pkt: %p, band: %d", pkt, band);

    /****************************/
    /* CHANNEL TABLE            */
    /****************************/
    switch (0) { default: {
        WBMD_AU_COL_TYPE collRc;

        /* Is the channel table service active ? */
        if (service == NULL) {
            ERROR_PKT("Service is not running");
            break;
        }

        /* Is the channel table definition missing ? */
        if (service->pWbmdChDefTab == NULL) {
             ERROR_PKT("Chanel table definition is missing");
             break;
         }

        /* Get the table definition version number, table definition structure is transmitted in 
        carousel 0 (TDS definition carousel) */
        NEXT_TO(UINT8, auHdr.tdver, SXM_WBMD_TDVER_SIZE);
        if (pkt->err != 0) {
            ERROR_PKT("Failed to read TDVER");
            break;
        }
        DEBUG_PKT("Channel Table Definition: tdver: %u, band: %d", auHdr.tdver, band);

        /* does the table definition version transmitted in carousel 0 (TDS definition carousel) matches */
        /* the version number transmitted in carousel 1 (TDS data carousel) */
        if (auHdr.tdver != service->pWbmdChDefTab->tdver) {
            WARN_PKT("Channel Table Definition Version (%u) "
                     "!= Table Entry Definition Version (%u), band: %d",
                     service->pWbmdChDefTab->tdver, auHdr.tdver, band);
            break;
        }

        /* table definition number matches, lets continue process the data carousel. */
        /* check for atomic fields */
        if (!FLAG()) {
            LOCK(service->service_mutex);
            /* clear all previous AU assembling and currently processed data */
            sxm_wbmd_ch_tab_instance_reset();
            UNLOCK(service->service_mutex);

            /* Channel Table Data is atomic operation. So the entct, ctsize, autot, and auct
            field must be present */
            ERROR_PKT("Channel Table Entry extended AU fields are missing,"
                      " tdver: %u", auHdr.tdver);
            break;
        }
        /* parse au parameters */
        if (sxm_wbmd_util_parse_au_param(pkt, &auHdr) != SXM_E_OK) {
            ERROR_PKT("Unable to parse Channel Table Entry AU header,"
                      " tdver: %u", auHdr.tdver);
            break;
        }

        DEBUG_PKT("Channel Table Definition: "
            "band: %d, tabver: %u, entct: %u, ctsize: %u, autot: %u, auct: %u",
            band, auHdr.tabver, auHdr.entct, auHdr.ctsize, auHdr.autot, auHdr.auct);

        /* Is data table version number the same as what is currently active */
        if (auHdr.tabver == chTabNextVer(service)) {

            /* Is the full table is already collected */
            if (chTabNextState(service) == SXM_WBMD_TABLE_STATE_AVAIL) {
                DEBUG_PKT("AU Header table version same as in memory,"
                    " tdver: %u, tabver: %u", auHdr.tdver, auHdr.tabver);
                break;
            }

            /* Make sure that the same version of the table is comming in as collected otherwise restart collection
               This is done to address a corner case where one band collected and others still being collected and table
               verstion changed for the band which was already collected. Code in else will clear out previously collected
               table for that band */
            if (ISBITSET(service->pWbmdChTabCollectionInfo->auAssembleMask, band)) {
                DEBUG_PKT("Full set of AU collected for band %d", (int)band);
                break;
            }
        }
        else {
            /* New version arrives. Need to cleanup the storage */
            LOCK(service->service_mutex);
            chTabNextState(service) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
            memset(service->pWbmdChTabNext, 0, sizeof(*service->pWbmdChTabNext));
            memset(service->pWbmdChTabCollectionInfo, 0, sizeof(*service->pWbmdChTabCollectionInfo));
            UNLOCK(service->service_mutex);
        }

        /* more than one AU, need to assemble the AUs before parsing */
        /* Was all the AU received ? */
        collRc =
            sxm_wbmd_util_assemble_au_pkt(&service->pWbmdChTabCollectionInfo->auAssemble[band], auHdr.auct, auHdr.autot, auHdr.tabver);
        if ((collRc == WBMD_AU_COL_CONTINUE) || (collRc == WBMD_AU_COL_DONE)) {
            int rc;
            UINT16 curEntryCount;

            /* Step 3. Check the state we've got at this point */
            LOCK(service->service_mutex);
            if (chTabNextState(service) != SXM_WBMD_TABLE_STATE_COLLECTING) {
                /* this is a AU to stimulate collection start */
                chTabNextVer(service) = auHdr.tabver;
                chTabNextState(service) = SXM_WBMD_TABLE_STATE_COLLECTING;
            }

            /* Step 3.1 Process the AU */
            rc = sxm_wbmd_ch_table_parse(pkt, &curEntryCount, service->pWbmdChTabNext);
            UNLOCK(service->service_mutex);

            if (rc != SXM_E_OK) {
                ERROR_PKT("Failed to process Channel Table Entry AU,"
                    " tdver: %u, tabver: %u (rc=%d)",
                    auHdr.tdver, auHdr.tabver, rc);
            }
            else {
                /* successfully parsed channned table AU need to update c-file on powerdown to store latest entries */
                /* as well as new collection info so that collection can resume from where left off */
                BITSET(service->wbmdChCycleSectionUpdate, WBMD_CH_SECTION_CH_TAB_OFFSET);
                BITSET(service->wbmdChCycleSectionUpdate, WBMD_CH_SECTION_COLLECTION_INFO_OFFSET);

                service->pWbmdChTabCollectionInfo->auAssemble[band].recordsCount += curEntryCount;
                if (collRc == WBMD_AU_COL_DONE) {
                    /* check that we've got all entries in accordance to
                     * the header's information
                     */
                    if (service->pWbmdChTabCollectionInfo->auAssemble[band].recordsCount != auHdr.entct) {
                        ERROR_PKT("All AUs recieved, but not all entries parsed. %u vs %u",
                            service->pWbmdChTabCollectionInfo->auAssemble[band].recordsCount, auHdr.entct);
                        rc = SXM_E_ERROR;
                    }
                } else if ((collRc == WBMD_AU_COL_CONTINUE) && (chTabCurrVer(service) == SXM_WBMD_INVALID_CURR_VER)) {
                    /* Received partial channels update and no table was saved before.
                     * Let the application know about this.
                     */
                    if (service->ds.request != NULL) {
                        service->ds.request(SXM_WBMD_TYPE_CHN_UPDATED,
                            SXM_WBMD_BUILD_PARAM(auHdr.tabver, SXM_WBMD_PARAM_CHN_UPDATED_PARTIAL));
                    }
                    sxm_audio_do_callback_wbmd_ch_table_update_partial();
                }
            }

            /* Step 3.14: if DONE received the whole Assemble is processed */
            if (rc != SXM_E_OK) {
                LOCK(service->service_mutex);
                /* clear all previous AU assembling and currently processed data */
                sxm_wbmd_ch_tab_instance_reset();
                UNLOCK(service->service_mutex);
            }
            else if (collRc == WBMD_AU_COL_DONE) {
                BITSET(service->pWbmdChTabCollectionInfo->auAssembleMask, band);
                /* check that all bands are ready */
                if (service->pWbmdChTabCollectionInfo->auAssembleMask == (BIT(WBMD_BAND_MAX) - 1)) {
                    size_t idx;

                    LOCK(service->service_mutex);
                    /* got new table, hence got new version */
                    chTabNextVer(service) = auHdr.tabver;
                    chTabNextState(service) = SXM_WBMD_TABLE_STATE_AVAIL;

                    /* Is there a version table ? */
                    /* Is the current received table the active table ? */
                    if ((chTabCurrState(service) == SXM_WBMD_TABLE_STATE_NOT_AVAIL) ||
                        ((sxm_wbmd_ver_ch_ver_extract(&activeChVer) == SXM_E_OK) &&
                        (activeChVer == chTabNextVer(service)))) {

                        /* lets switch to the new table instance at this time  */
                        sxm_wbmd_ch_tab_instance_switch();
                        UNLOCK(service->service_mutex);

                        /* let the application know of the new channel tables */
                        if (service->ds.request != NULL) {
                            service->ds.request(SXM_WBMD_TYPE_CHN_UPDATED,
                                SXM_WBMD_BUILD_PARAM(chTabCurrVer(service), SXM_WBMD_PARAM_CHN_UPDATED_FULL));
                        }

                        sxm_audio_do_callback_wbmd_ch_table_update();
                    }
                    else {
                        UNLOCK(service->service_mutex);
                    }

                    /* clear all previous AU assembling */
                    for (idx = 0; idx < ARRAY_SIZE(service->pWbmdChTabCollectionInfo->auAssemble); ++idx) {
                        sxm_wbmd_util_clear_au(&service->pWbmdChTabCollectionInfo->auAssemble[idx]);
                    }
                    service->pWbmdChTabCollectionInfo->auAssembleMask = 0U;
                }
                else {
                    DEBUG_PKT("Not all bands are recieved");
#if (SXM_USE_WIDEBAND)
                    if ((collRc == WBMD_AU_COL_DONE) && (chTabCurrVer(service) == SXM_WBMD_INVALID_CURR_VER)) {

                        /* Received partial channels update and no table was saved before. Let the application know about this. */
                        if (service->ds.request != NULL) {
                            service->ds.request(SXM_WBMD_TYPE_CHN_UPDATED,
                                SXM_WBMD_BUILD_PARAM(auHdr.tabver, SXM_WBMD_PARAM_CHN_UPDATED_PARTIAL));
                        }
                        sxm_audio_do_callback_wbmd_ch_table_update_partial();
                    }
#endif
                }

                SXM_WBMD_CH_LOG_ENTRY_TABLE_DATA_COMPLETE(auHdr.tdver, auHdr.tabver);
            }
            else {
                DEBUG_PKT("Continue processing");
            }
        }
        else {
            DEBUG_PKT("Nothing to do for state %d", collRc);
        }
    }}

    LEAVE_PKT("");
    return;
}

/*****************************************************************************//**
 * Process the WB ext channel table data
 * 
 * This function process the WB ext channel table data. 
 *
 * \param  pkt    Pointer to a buffer containing raw received data.
 * \param  band   The data source band
 * 
 ********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
#if SXM_USE_NVM_EXT_CH_TABLE
void sxm_wbmd_ext_ch_table_entry_au(SXMBitBuff *pkt, WbmdSourceBand band) {

    WbmdAuHeader auHdr;
    UINT16 activeExtChVer;

    ENTER_PKT("pkt: %p, band: %d", pkt, band);

    /*************************************/
    /* EXTENDED CHANNEL TABLE            */
    /*************************************/
    switch (0) {
        default: {

            /* Is the channel table service active ? */
            if (service == NULL) {
                ERROR_PKT("Service is not running");
                break;
            }

            /* Is the channel table definition missing ? */
            if (service->pWbmdExtChDefTab == NULL) {
                ERROR_PKT("Extended chanel table definition is missing");
                break;
            }

            /* Get the table definition version number, table definition structure is transmitted in
            carousel 0 (TDS definition carousel) */
            NEXT_TO(UINT8, auHdr.tdver, SXM_WBMD_TDVER_SIZE);
            if (pkt->err != 0) {
                ERROR_PKT("Failed to read TDVER");
                break;
            }
            DEBUG_PKT("Extended Channel Table Definition: tdver: %u, band: %d", auHdr.tdver, band);

            /* does the table definition version transmitted in carousel 0 (TDS definition carousel) matches */
            /* the version number transmitted in carousel 1 (TDS data carousel) */
            if (auHdr.tdver != service->pWbmdExtChDefTab->tdver) {
                WARN_PKT("Extended Channel Table Definition Version (%u) "
                         "!= Table Entry Definition Version (%u), band: %d",
                         service->pWbmdExtChDefTab->tdver, auHdr.tdver, band);
                break;
            }

            /* table definition number matches, lets continue process the data carousel. */
            /* check for atomic fields */
            if (!FLAG()) {
                LOCK(service->service_mutex);
                /* clear all previous AU assembling and currently processed data */
                sxm_wbmd_ext_ch_tab_instance_reset();
                UNLOCK(service->service_mutex);

                /* Extended Channel Table Data is atomic operation. So the entct, ctsize, autot, and auct
                field must be present */
                ERROR_PKT("Extended Channel Table Entry extended AU fields are missing,"
                          " tdver: %u", auHdr.tdver);
                break;
            }
            /* parse au parameters */
            if (sxm_wbmd_util_parse_au_param(pkt, &auHdr) != SXM_E_OK) {
                ERROR_PKT("Unable to parse Extended Channel Table Entry AU header,"
                          " tdver: %u", auHdr.tdver);
                break;
            }

            DEBUG_PKT("Extended Channel Table Definition: "
                      "band: %d, tabver: %u, entct: %u, ctsize: %u, autot: %u, auct: %u",
                      band, auHdr.tabver, auHdr.entct, auHdr.ctsize, auHdr.autot, auHdr.auct);

            /* Is data table version number different than what is currently active */
            if ((auHdr.tabver == extChTabNextVer(service)) && (extChTabNextState(service) == SXM_WBMD_TABLE_STATE_AVAIL)) {
                /* table version same as what is in memory */
                DEBUG_PKT("AU Header table version same as in memory,"
                          " tdver: %u, tabver: %u", auHdr.tdver, auHdr.tabver);
                break;
            }

            if (service->auAssembleMaskExt) {               
                DEBUG_PKT("Full set of AU collected for band %d", (int)band);
            } else {
                /* more than one AU, need to assemble the AUs before parsing */
                /* Was all the AU received ? */
                const WBMD_AU_COL_TYPE collRc =
                    sxm_wbmd_util_assemble_au_pkt(&service->auAssembleExt, auHdr.auct, auHdr.autot, auHdr.tabver);
                if ((collRc == WBMD_AU_COL_CONTINUE) || (collRc == WBMD_AU_COL_DONE)) {
                    int rc;
                    UINT16 curEntryCount;

                    /* Step 3. Check the state we've got at this point */
                    LOCK(service->service_mutex);
                    if (extChTabNextState(service) != SXM_WBMD_TABLE_STATE_COLLECTING) {
                        /* this is a AU to stimulate collection start */
                        extChTabNextVer(service) = auHdr.tabver;
                        extChTabNextState(service) = SXM_WBMD_TABLE_STATE_COLLECTING;
                        /* prepare the storage */
                        memset(service->pWbmdExtChTabNext, 0, sizeof(*service->pWbmdExtChTabNext));
                    }

                    /* Step 3.1 Process the AU */
                    rc = sxm_wbmd_ext_ch_table_parse(pkt, &curEntryCount, service->pWbmdExtChTabNext);
                    UNLOCK(service->service_mutex);
                                        
                    if (rc != SXM_E_OK) {
                        ERROR_PKT("Failed to process Extended Channel Table Entry AU,"
                                  " tdver: %u, tabver: %u (rc=%d)",
                                  auHdr.tdver, auHdr.tabver, rc);
                    } else {
                        service->auAssembleExt.recordsCount += curEntryCount;
                        if (collRc == WBMD_AU_COL_DONE) {
                            /* check that we've got all entries in accordance to the header's information
                                                */
                            if (service->auAssembleExt.recordsCount != auHdr.entct) {
                                ERROR_PKT("All AUs recieved, but not all entries parsed. %u vs %u",
                                          service->auAssembleExt.recordsCount, auHdr.entct);
                                rc = SXM_E_ERROR;
                            }
                        } 
                    }

                    /* Step 3.14: if DONE received the whole Assemble is processed */
                    if (rc != SXM_E_OK) {
                        LOCK(service->service_mutex);
                        /* clear all previous AU assembling and currently processed data */
                        sxm_wbmd_ext_ch_tab_instance_reset();   
                        UNLOCK(service->service_mutex);
                    } else if (collRc == WBMD_AU_COL_DONE) {
                        
                        service->auAssembleMaskExt = 1;

                        LOCK(service->service_mutex);
                        /* got new table, hence got new version */
                        extChTabNextVer(service) = auHdr.tabver;
                        extChTabNextState(service) = SXM_WBMD_TABLE_STATE_AVAIL;

                        /* Is there a version table ? */
                        /* Is the current received table the active table ? */
                        if ((extChTabCurrState(service) == SXM_WBMD_TABLE_STATE_NOT_AVAIL) ||
                            ((sxm_wbmd_ver_ext_ch_ver_extract(&activeExtChVer) == SXM_E_OK) &&     
                            (activeExtChVer == extChTabNextVer(service)))) {

                            /* lets switch to the new table instance at this time  */
                            sxm_wbmd_ext_ch_tab_instance_switch();
                            UNLOCK(service->service_mutex);

                            /* let the application know of the new extended channel tables */
                            if (service->ds.request != NULL) {
                                service->ds.request(SXM_WBMD_TYPE_EXT_CHN_UPDATED,
                                                    SXM_WBMD_BUILD_PARAM(extChTabCurrVer(service), SXM_WBMD_PARAM_EXT_CHN_UPDATED_FULL));
                            }

                        } else {
                            UNLOCK(service->service_mutex);
                        }

                        /* clear all previous AU assembling */
                        sxm_wbmd_util_clear_au(&service->auAssembleExt);
                        service->auAssembleMaskExt = 0U;
 

                        SXM_WBMD_EXT_CH_LOG_ENTRY_TABLE_DATA_COMPLETE(auHdr.tdver, auHdr.tabver);
                    } else {
                        DEBUG_PKT("Continue processing");
                    }
                } else {
                    DEBUG_PKT("Nothing to do for state %d", collRc);
                }
            }
        }
    }

    LEAVE_PKT("");
    return;
}
#else 
// This function is for RAM based channel table where NVM is not used
void sxm_wbmd_ext_ch_table_entry_au(SXMBitBuff *pkt, WbmdSourceBand band) {

    WbmdAuHeader auHdr;

    ENTER_PKT("pkt: %p, band: %d", pkt, band);

    /*************************************/
    /* EXTENDED CHANNEL TABLE            */
    /*************************************/
    switch (0) {
        default: {

            /* Is the channel table service active ? */
            if (service == NULL) {
                ERROR_PKT("Service is not running");
                break;
            }

            /* Is the channel table definition missing ? */
            if (service->pWbmdExtChDefTab == NULL) {
                ERROR_PKT("Extended chanel table definition is missing");
                break;
            }

            /* Get the table definition version number, table definition structure is transmitted in
            carousel 0 (TDS definition carousel) */
            NEXT_TO(UINT8, auHdr.tdver, SXM_WBMD_TDVER_SIZE);
            if (pkt->err != 0) {
                ERROR_PKT("Failed to read TDVER");
                break;
            }
            DEBUG_PKT("Extended Channel Table Definition: tdver: %u, band: %d", auHdr.tdver, band);

            /* does the table definition version transmitted in carousel 0 (TDS definition carousel) matches */
            /* the version number transmitted in carousel 1 (TDS data carousel) */
            if (auHdr.tdver != service->pWbmdExtChDefTab->tdver) {
                WARN_PKT("Extended Channel Table Definition Version (%u) "
                         "!= Table Entry Definition Version (%u), band: %d",
                         service->pWbmdExtChDefTab->tdver, auHdr.tdver, band);
                break;
            }
                 
            /* table definition number matches, lets continue process the data carousel. */
            /* check for atomic fields */
            if (!FLAG()) {
                LOCK(service->service_mutex);
                /* clear all previous AU assembling and currently processed data */
                sxm_wbmd_ext_ch_tab_instance_reset();
                UNLOCK(service->service_mutex);

                /* Extended Channel Table Data is atomic operation. So the entct, ctsize, autot, and auct
                field must be present */
                ERROR_PKT("Extended Channel Table Entry extended AU fields are missing,"
                          " tdver: %u", auHdr.tdver);
                break;
            }

            /* parse au parameters */
            if (sxm_wbmd_util_parse_au_param(pkt, &auHdr) != SXM_E_OK) {
                ERROR_PKT("Unable to parse Extended Channel Table Entry AU header,"
                          " tdver: %u", auHdr.tdver);
                break;
            }

            DEBUG_PKT("Extended Channel Table Definition: "
                      "band: %d, tabver: %u, entct: %u, ctsize: %u, autot: %u, auct: %u",
                      band, auHdr.tabver, auHdr.entct, auHdr.ctsize, auHdr.autot, auHdr.auct);

#if (!SXM_USE_NVM_EXT_CH_TABLE)
            /* Did app extract ext ch table need to free up RAM will reallocate if new version table comming in */
            if (service->extChTabExtractedByApp) {
                LOCK(service->service_mutex);
                service->extChTabExtractedByApp = FALSE;
                sxm_wbmd_ext_ch_memory_free(service);
                UNLOCK(service->service_mutex);
                break;
            }
#endif
            /* Is data table version number different than what is currently active */
            if ((auHdr.tabver == extChTabCurrVer(service)) && (extChTabCurrState(service) == SXM_WBMD_TABLE_STATE_AVAIL)) {
                /* table version same as what is in memory */
                DEBUG_PKT("AU Header table version same as in memory,"
                          " tdver: %u, tabver: %u", auHdr.tdver, auHdr.tabver);
                break;
            }

            /* Is table memory available in RAM. It is freed after table is extracted by app. */
            if (service->pWbmdExtChTab == NULL) {
                LOCK(service->service_mutex);
                /* table was collected before and extarcted but now have new definition must re-allocate memory for collection */
                if (sxm_wbmd_ext_ch_memory_alloc(service) != SXM_E_OK) {
                    break;
                }

                /* clear all previous AU assembling and currently processed data and restart collection */
                sxm_wbmd_ext_ch_tab_instance_reset();
                UNLOCK(service->service_mutex);

            }

            if (service->auAssembleMaskExt) {
                DEBUG_PKT("Full set of AU collected for band %d", (int)band);
            } else {
                /* more than one AU, need to assemble the AUs before parsing */
                /* Was all the AU received ? */
                const WBMD_AU_COL_TYPE collRc =
                    sxm_wbmd_util_assemble_au_pkt(&service->auAssembleExt, auHdr.auct, auHdr.autot, auHdr.tabver);
                if ((collRc == WBMD_AU_COL_CONTINUE) || (collRc == WBMD_AU_COL_DONE)) {
                    int rc;
                    UINT16 curEntryCount;

                    /* Step 3. Check the state we've got at this point */
                    LOCK(service->service_mutex);

                    if (extChTabCurrState(service) != SXM_WBMD_TABLE_STATE_COLLECTING) {
                        /* this is a AU to stimulate collection start */
                        extChTabCurrVer(service) = auHdr.tabver;
                        extChTabCurrState(service) = SXM_WBMD_TABLE_STATE_COLLECTING;
                        /* prepare the storage */
                        memset(service->pWbmdExtChTab, 0, sizeof(*service->pWbmdExtChTab));
                    }

                    /* Step 3.1 Process the AU */
                    rc = sxm_wbmd_ext_ch_table_parse(pkt, &curEntryCount, service->pWbmdExtChTab);

                    UNLOCK(service->service_mutex);

                    if (rc != SXM_E_OK) {
                        ERROR_PKT("Failed to process Extended Channel Table Entry AU,"
                                  " tdver: %u, tabver: %u (rc=%d)",
                                  auHdr.tdver, auHdr.tabver, rc);
                    } else {
                        service->auAssembleExt.recordsCount += curEntryCount;
                        if (collRc == WBMD_AU_COL_DONE) {
                            /* check that we've got all entries in accordance to the header's information*/
                            if (service->auAssembleExt.recordsCount != auHdr.entct) {
                                ERROR_PKT("All AUs recieved, but not all entries parsed. %u vs %u",
                                          service->auAssembleExt.recordsCount, auHdr.entct);
                                rc = SXM_E_ERROR;
                            }
                        } 
                    }

                    /* Step 3.14: if DONE received the whole Assemble is processed */
                    if (rc != SXM_E_OK) {
                        LOCK(service->service_mutex);
                        /* clear all previous AU assembling and currently processed data */
                        sxm_wbmd_ext_ch_tab_instance_reset();
                        UNLOCK(service->service_mutex);
                    } else if (collRc == WBMD_AU_COL_DONE) {

                        LOCK(service->service_mutex);
                        /* got new table, hence got new version */
                        extChTabCurrVer(service) = auHdr.tabver;
                        extChTabCurrState(service) = SXM_WBMD_TABLE_STATE_AVAIL;
                        UNLOCK(service->service_mutex);

                        /* let the application know of the new extended channel tables */
                        if (service->ds.request != NULL) {
                            service->ds.request(SXM_WBMD_TYPE_EXT_CHN_UPDATED,
                                                SXM_WBMD_BUILD_PARAM(extChTabCurrVer(service), SXM_WBMD_PARAM_EXT_CHN_UPDATED_FULL));
                        }

                        /* clear all previous AU assembling */
                        sxm_wbmd_util_clear_au(&service->auAssembleExt);
                        service->auAssembleMaskExt = 0U;

                        SXM_WBMD_EXT_CH_LOG_ENTRY_TABLE_DATA_COMPLETE(auHdr.tdver, auHdr.tabver);
                    } else {
                        DEBUG_PKT("Continue processing");
                    }
                } else {
                    DEBUG_PKT("Nothing to do for state %d", collRc);
                }
            }
        }
    }

    LEAVE_PKT("");
    return;
}


#endif
#endif

/*****************************************************************************//**
 * Process the WBMD channel version change notification 
 * This function process the WBMD channel version change notification. 
 * 
 * \param[in] pVer  version descriptor
 ********************************************************************************/
void sxm_wbmd_ver_ch_notify_version(const SXM_WBMD_VER *pVer) {

#if (SXM_USE_WBMD_EXT_IP & SXM_USE_NVM_EXT_CH_TABLE)
    UINT16 extChVer;
#endif
    if(service != NULL) {
        LOCK(service->service_mutex);
        /* Is the category table service active ? */
        if ((pVer->chVer != chTabCurrVer(service)) &&
            (chTabNextState(service) ==  SXM_WBMD_TABLE_STATE_AVAIL) && 
            (pVer->chVer == chTabNextVer(service)))
        {
            /* lets switch to the new table instance at this time  */
            sxm_wbmd_ch_tab_instance_switch();
            UNLOCK(service->service_mutex);

            if (service->ds.request != NULL) {
                service->ds.request(SXM_WBMD_TYPE_CHN_UPDATED,
                    SXM_WBMD_BUILD_PARAM(chTabCurrVer(service), SXM_WBMD_PARAM_CHN_UPDATED_FULL));
            }
            /* inform audio service */
            sxm_audio_do_callback_wbmd_ch_table_update();

#if (SXM_USE_GEN8)
            /* inform audio advisory service */
            sxm_audio_advisory_notify(CHANNEL_TABLE_UPDATE_MSG, 0);
#endif
        }
        else {
            UNLOCK(service->service_mutex);
        }
        
#if (SXM_USE_WBMD_EXT_IP & SXM_USE_NVM_EXT_CH_TABLE)
        if(sxm_wbmd_get_ext_control() == SXM_SDK_DECODE_SAT_AND_IP_TABLES) {

               /* the ver ext channel function does checking to validate the extended channel version number */
                if(sxm_wbmd_ver_ext_ch_ver_extract(&extChVer) == SXM_E_OK) {

                LOCK(service->service_mutex);
                if ((extChVer != extChTabCurrVer(service)) &&
                    (extChTabNextState(service) == SXM_WBMD_TABLE_STATE_AVAIL) &&
                    (extChVer == extChTabNextVer(service))) {

                    /* lets switch to the new table instance at this time  */
                    sxm_wbmd_ext_ch_tab_instance_switch();
                    UNLOCK(service->service_mutex);
                    
                     /* let the application know of the new ext channel tables */
                    if (service->ds.request != NULL) {
                        service->ds.request(SXM_WBMD_TYPE_EXT_CHN_UPDATED,
                                            SXM_WBMD_BUILD_PARAM(extChTabCurrVer(service), SXM_WBMD_PARAM_EXT_CHN_UPDATED_FULL));
                    }
                }
                else {
                    UNLOCK(service->service_mutex);
                }
            }
        }
#endif
    }

    return;
}

/*****************************************************************************//**
 * Process the WBMD extended channel version change notification 
 * This function process the WBMD channel version change notification. 
 * 
 * \param[in] pVer  version descriptor
 ********************************************************************************/
#if (SXM_USE_WBMD_EXT_IP & SXM_USE_NVM_EXT_CH_TABLE)
void sxm_wbmd_ext_ver_ch_notify_version(const SXM_WBMD_EXT_VER *pVer) {

    UNUSED_VAR(pVer);

    /* Is the channel table service active ? */
    if ((service != NULL) && (sxm_wbmd_get_ext_control() == SXM_SDK_DECODE_SAT_AND_IP_TABLES)) {
        
        UINT16 extChVer;

        /********************/
        /* CHANNEL TABLE      */
        /********************/
        /* the ver ext channel function does checking to validate the extended channel version number */
        if(sxm_wbmd_ver_ext_ch_ver_extract(&extChVer) == SXM_E_OK) {

            LOCK(service->service_mutex);
            if ((extChVer != extChTabCurrVer(service)) &&
                (extChTabNextState(service) == SXM_WBMD_TABLE_STATE_AVAIL) &&
                (extChVer == extChTabNextVer(service))) {

                /* lets switch to the new table instance at this time  */
                sxm_wbmd_ext_ch_tab_instance_switch();
                UNLOCK(service->service_mutex);
                
                /* let the application know of the new ext channel tables */
                if (service->ds.request != NULL) {
                    service->ds.request(SXM_WBMD_TYPE_EXT_CHN_UPDATED,
                                        SXM_WBMD_BUILD_PARAM(extChTabCurrVer(service), SXM_WBMD_PARAM_EXT_CHN_UPDATED_FULL));
                }
            }
            else {
                UNLOCK(service->service_mutex);
            }

        }
    }

    return;
}
#endif

#endif
