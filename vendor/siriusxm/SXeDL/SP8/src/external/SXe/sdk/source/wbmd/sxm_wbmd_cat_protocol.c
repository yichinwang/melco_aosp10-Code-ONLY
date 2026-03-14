/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*****************************************************************************//**
 * \file sxm_wbmd_cat_protocol.c
 * \author Victor Abreu
 * \date 11/09/2015
 *
 * Implementation of the SiriusXM SDK for Wide Band Metadata Category tables. 
 ********************************************************************************/
#include <sxm_build.h>

#if SXM_USE_WBMD
#define  DEBUG_TAG "wbmd_cat"
#include "sxm_wbmd_cat_internal.h"
#include "sxm_wbmd_util_internal.h"

/* Special debug macros */
#define SXM_WBMD_CAT_LOG_DEFINITION_DATA_COMPLETE(_tdver) \
    EVENT_PKT("PROCESSED Category Table Definition (TDVER: %u)", (_tdver))

#define SXM_WBMD_CAT_LOG_ENTRY_ROW(_catId) \
    DEBUG_PKT("PROCESSED Category Table Row (CategoryID: %u)", (_catId))

#define SXM_WBMD_CAT_LOG_ENTRY_TABLE_DATA_COMPLETE(_tdver, _tabver) \
    EVENT_PKT("PROCESSED Category Table Entry (TDVER: %u, TABVER: %u)", \
                        (_tdver), (_tabver))

#define SXM_WBMD_CAT_MEM_LOG_DEFINITION_DATA_COMPLETE(_tdver) \
    EVENT_PKT("PROCESSED Category Member Table Definition (TDVER: %u)", (_tdver))

#define SXM_WBMD_CAT_MEM_LOG_ENTRY_ROW(_catId) \
    DEBUG_PKT("PROCESSED Category Member Table Row (CategoryID: %u)", (_catId))

#define SXM_WBMD_CAT_MEM_LOG_ENTRY_TABLE_DATA_COMPLETE(_tdver, _tabver) \
    EVENT_PKT("PROCESSED Category Member Table Entry (TDVER: %u, TABVER: %u)", \
                    (_tdver), (_tabver))

/** WBMD category service structure */
static WbmdCatServiceType *service = NULL;

static void sxm_wbmd_setup_cat_upadated_info(UINT16 catTabPrevVer,
                                             UINT16 catTabCurVer,
                                             WbmdSuperCatTab *pWbmdScatTabPrev,
                                             WbmdSuperCatTab *pWbmdScatTabCur,
                                             WbmdCatTab *pWbmCatTabPrev,
                                             WbmdCatTab *pWbmCatTabCur);

static void sxm_wbmd_setup_cat_member_upadated_info(UINT16 catMemTabPrevVer,
                                                    UINT16 catMemTabCurVer,
                                                    WbmdSuperCatMemTab *pWbmdScatMemTabPrev,
                                                    WbmdSuperCatMemTab *pWbmdScatMemTabCur,
                                                    WbmdCatMemTab *pWbmCatMemTabPrev,
                                                    WbmdCatMemTab *pWbmCatMemTabCur);

#undef  DEBUG_VAR
#define DEBUG_VAR ((pService != NULL) ? (pService->ds.debug_level) : (uint)(-1))

/*****************************************************************************//**
 * This function initializes the category table parameters 
 * This internal function initializes category table parameters
 ********************************************************************************/
static void sxm_wbmd_cat_tab_param_init(WbmdCatServiceType *pService) {

    /****************************/
    /* CATEGORY TABLE           */
    /****************************/
    /* Initialize the category table parameter */
    catTabCurrState(pService) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
    catTabCurrInstance(pService) = 0;
    catTabCurrVer(pService) = SXM_WBMD_INVALID_CURR_VER;
    
    catTabNextState(pService) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
    catTabNextVer(pService) = SXM_WBMD_INVALID_NEXT_VER;

    return;
}

/*****************************************************************************//**
 * This function initializes the category member table parameters 
 * This internal function initializes category member table parameters
 ********************************************************************************/
static void sxm_wbmd_cat_mem_tab_param_init(WbmdCatServiceType *pService) {

    /****************************/
    /* CATEGORY MEMBER TABLE    */
    /****************************/
   /* Initialize the category member table parameter */
    catMemTabCurrState(pService) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
    catMemTabCurrInstance(pService) = 0;
    catMemTabCurrVer(pService) = SXM_WBMD_INVALID_CURR_VER;

    catMemTabNextState(pService) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
    catMemTabNextVer(pService) = SXM_WBMD_INVALID_NEXT_VER;

    return;
}

/*****************************************************************************//**
 * This function initializes the category definition table parameters 
 * This internal function initializes category  definition table parameters
 ********************************************************************************/
static void sxm_wbmd_cat_def_tab_param_init(WbmdCatServiceType *pService) {

    /****************************/
    /* CAT DEFINTION TABLE      */
    /****************************/
    /* Initialize the category definition table parameter */
    catDefTabState(pService) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
    catDefTabVer(pService) = SXM_WBMD_INVALID_CURR_VER;

    return;
}

/*****************************************************************************//**
 * This function initializes the category definition table parameters 
 * This internal function initializes category definition table parameters
 ********************************************************************************/
static void sxm_wbmd_cat_mem_def_tab_param_init(WbmdCatServiceType *pService) {

    /*****************************/
    /* CAT MEM DEFINTION TABLE   */
    /*****************************/
    /* Initialize the category definition table parameter */
    catMemDefTabState(pService) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
    catMemDefTabVer(pService) = SXM_WBMD_INVALID_CURR_VER;

    return;
}

 /*****************************************************************************//**
  * This function initializes the category tables instance 
  * This internal function initializes category tables instance
  ********************************************************************************/
static void sxm_wbmd_cat_tab_instance_init(WbmdCatServiceType *pService) {

    /* lets map the sections, assumption is instance 0 contains the current table */
     /* CAROUSEL 1 - data entry, data section pointers for top of structure */
    pService->pWbmdSuperCatTabTop = (WbmdSuperCatTab *)sxm_cfile_base_section(&pService->pCycleData->sFileRoot,WBMD_CAT_SECTION_SUPER_CAT_TAB_OFFSET);
    pService->pWbmdCatTabTop = (WbmdCatTab *)sxm_cfile_base_section(&pService->pCycleData->sFileRoot,WBMD_CAT_SECTION_CAT_TAB_OFFSET);
    pService->pWbmdSuperCatMemTabTop = (WbmdSuperCatMemTab *)sxm_cfile_base_section(&pService->pCycleData->sFileRoot,WBMD_CAT_SECTION_SUPER_CAT_MEM_TAB_OFFSET);
    pService->pWbmdCatMemTabTop = (WbmdCatMemTab *)sxm_cfile_base_section(&pService->pCycleData->sFileRoot,WBMD_CAT_SECTION_CAT_MEM_TAB_OFFSET);

    /* CAROUSEL 0 - definition entry table */
    pService->pWbmdCatDefTab = (WbmdDefTable *)sxm_cfile_base_section(&pService->pCycleData->sFileRoot,WBMD_CAT_SECTION_CAT_DEF_TAB_OFFSET);
    pService->pWbmdCatMemDefTab = (WbmdDefTable *)sxm_cfile_base_section(&pService->pCycleData->sFileRoot,WBMD_CAT_SECTION_CAT_MEM_DEF_TAB_OFFSET);

    /****************************/
    /* CATEGORY TABLE           */
    /****************************/
    pService->pWbmdSuperCatTabCurr = &pService->pWbmdSuperCatTabTop[catTabCurrInstance(pService) * SXM_WBMD_SUPER_CAT_MAX_NUM];
    pService->pWbmdCatTabCurr = &pService->pWbmdCatTabTop[catTabCurrInstance(pService) * SXM_WBMD_CAT_MAX_NUM];
    pService->pWbmdSuperCatTabNext = &pService->pWbmdSuperCatTabTop[(catTabCurrInstance(pService) ^ 1U) * SXM_WBMD_SUPER_CAT_MAX_NUM];
    pService->pWbmdCatTabNext = &pService->pWbmdCatTabTop[(catTabCurrInstance(pService) ^ 1U) * SXM_WBMD_CAT_MAX_NUM];

    /****************************/
    /* CATEGORY MEMBER TABLE    */
    /****************************/
    pService->pWbmdSuperCatMemTabCurr = &pService->pWbmdSuperCatMemTabTop[catMemTabCurrInstance(pService) * SXM_WBMD_SUPER_CAT_MAX_NUM];
    pService->pWbmdCatMemTabCurr = &pService->pWbmdCatMemTabTop[catMemTabCurrInstance(pService) * SXM_WBMD_CAT_MAX_NUM];
    pService->pWbmdSuperCatMemTabNext = &pService->pWbmdSuperCatMemTabTop[(catMemTabCurrInstance(pService) ^ 1) * SXM_WBMD_SUPER_CAT_MAX_NUM];
    pService->pWbmdCatMemTabNext = &pService->pWbmdCatMemTabTop[(catMemTabCurrInstance(pService) ^ 1) * SXM_WBMD_CAT_MAX_NUM];

    return;
}

/*****************************************************************************//**
 * Internal cat cfile open.
 * This internal functions opens the wbmd cat file
 *
 * \param[in] pService   Pointer to the service structure.
 *
 * \retval SXM_E_OK     Startup complete.
 * \retval SXM_E_PIPE   Failed to open file.
 * \retval SXM_E_NOMEM  Memory Allocation Failed.
 *
 ********************************************************************************/
static INT32 sxm_wbmd_cat_cfile_open(WbmdCatServiceType *pService) {
    INT32 rc = SXM_E_OK;
    SXMCFileValidationResult validationResult = SXM_CFILE_INVALID;

    pService->pCycle = sxm_cfile_open_validated(SXM_WBMD_SERVICE_NAME,
                        WBMD_CAT_CYCLE_FILE_NAME, sizeof(WbmdCatCycleData),
                        (ptr*)&pService->pCycleData, WBMD_CAT_CYCLE_FILE_NAME,
                        WBMD_CAT_CFILE_SCHEMA_VERSION, &validationResult, &rc);
    if (NULL != pService->pCycle) {

        if (SXM_CFILE_PARTIALY_VALID == validationResult) {
            /* check super category table section */
            if (sxm_cfile_check(&pService->pCycleData->sFileRoot,
                                WBMD_CAT_SECTION_SUPER_CAT_TAB_OFFSET, FALSE) == 0) {
                /* corruption super category table section */
                rc = sxm_cfile_clear_section(&pService->pCycleData->sFileRoot,
                                             WBMD_CAT_SECTION_SUPER_CAT_TAB_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:SUPER_CAT_TAB",
                             WBMD_CAT_SECTION_SUPER_CAT_TAB_OFFSET);

                    /* Initialize the category table parameter */
                    sxm_wbmd_cat_tab_param_init(pService);
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:SUPER_CAT_TAB",
                              WBMD_CAT_SECTION_SUPER_CAT_TAB_OFFSET);
                }
            }

            /* check category table section */
            if ((SXM_E_OK == rc) &&
                (sxm_cfile_check(&pService->pCycleData->sFileRoot,
                                 WBMD_CAT_SECTION_CAT_TAB_OFFSET, FALSE) == 0)) {
                /* corruption category table section */
                rc = sxm_cfile_clear_section(&pService->pCycleData->sFileRoot,
                                             WBMD_CAT_SECTION_CAT_TAB_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:CAT_TAB",
                             WBMD_CAT_SECTION_CAT_TAB_OFFSET);

                    /* Initialize the category table parameter */
                    sxm_wbmd_cat_tab_param_init(pService);
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:CAT_TAB",
                              WBMD_CAT_SECTION_CAT_TAB_OFFSET);
                }
            }

            /* check super category members table section */
            if ((SXM_E_OK == rc) &&
                (sxm_cfile_check(&pService->pCycleData->sFileRoot,
                                 WBMD_CAT_SECTION_SUPER_CAT_MEM_TAB_OFFSET, FALSE) == 0)) {
                /* corruption super category members table section */
                rc = sxm_cfile_clear_section(&pService->pCycleData->sFileRoot,
                                             WBMD_CAT_SECTION_SUPER_CAT_MEM_TAB_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:SUPER_CAT_MEM_TAB",
                             WBMD_CAT_SECTION_SUPER_CAT_MEM_TAB_OFFSET);

                    /* Initialize the category member table parameter */
                    sxm_wbmd_cat_mem_tab_param_init(pService);
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:SUPER_CAT_MEM_TAB",
                              WBMD_CAT_SECTION_SUPER_CAT_MEM_TAB_OFFSET);
                }
            }

            /* check category members table section */
            if ((SXM_E_OK == rc) &&
                (sxm_cfile_check(&pService->pCycleData->sFileRoot,
                                 WBMD_CAT_SECTION_CAT_MEM_TAB_OFFSET, FALSE) == 0)) {
                /* corruption category members table section */
                rc = sxm_cfile_clear_section(&pService->pCycleData->sFileRoot,
                                             WBMD_CAT_SECTION_CAT_MEM_TAB_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:CAT_MEM_TAB",
                             WBMD_CAT_SECTION_CAT_MEM_TAB_OFFSET);

                    /* Initialize the category member table parameter */
                    sxm_wbmd_cat_mem_tab_param_init(pService);
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:CAT_MEM_TAB",
                              WBMD_CAT_SECTION_CAT_MEM_TAB_OFFSET);
                }
            }

            /* check category table definition */
            if ((SXM_E_OK == rc) &&
                (sxm_cfile_check(&pService->pCycleData->sFileRoot,
                                 WBMD_CAT_SECTION_CAT_DEF_TAB_OFFSET, FALSE) == 0)) {
                /* corruption detected category table definition */
                rc = sxm_cfile_clear_section(&pService->pCycleData->sFileRoot,
                                             WBMD_CAT_SECTION_CAT_DEF_TAB_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:CAT_DEF_TAB",
                             WBMD_CAT_SECTION_CAT_DEF_TAB_OFFSET);

                    /* Initialize the category definition table parameter */
                    sxm_wbmd_cat_def_tab_param_init(pService);
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:CAT_DEF_TAB",
                              WBMD_CAT_SECTION_CAT_DEF_TAB_OFFSET);
                }
            }

            /* check category member table definition */
            if ((SXM_E_OK == rc) &&
                (sxm_cfile_check(&pService->pCycleData->sFileRoot,
                                 WBMD_CAT_SECTION_CAT_MEM_DEF_TAB_OFFSET, FALSE) == 0)) {
                /* corruption detected category table definition */
                rc = sxm_cfile_clear_section(&pService->pCycleData->sFileRoot,
                                             WBMD_CAT_SECTION_CAT_MEM_DEF_TAB_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:CAT_MEM_DEF_TAB",
                             WBMD_CAT_SECTION_CAT_MEM_DEF_TAB_OFFSET);

                    /* Initialize the category member table definition parameter */
                    sxm_wbmd_cat_mem_def_tab_param_init(pService);
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:CAT_MEM_DEF_TAB",
                              WBMD_CAT_SECTION_CAT_MEM_DEF_TAB_OFFSET);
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

            memset(pService->pCycleData, 0, sizeof(WbmdCatCycleData));
            sxm_cfile_set_format(&pService->pCycleData->sFileRoot,
                                 WBMD_CAT_CYCLE_FILE_NAME,
                                 WBMD_CAT_CFILE_SCHEMA_VERSION);

            /* super category table section */
            rc = sxm_cfile_add_section(&pService->pCycleData->sFileRoot,
                                    WBMD_CAT_SECTION_SUPER_CAT_TAB_OFFSET,
                                    CSIZE(WbmdSuperCatTab, SXM_WBMD_SUPER_CAT_TABLE_NUM));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:SUPER_CAT_TAB (%s)",
                    WBMD_CAT_SECTION_SUPER_CAT_TAB_OFFSET, sxm_sdk_format_result(rc));
                break;
            }

            /* category table section */
            rc = sxm_cfile_add_section(&pService->pCycleData->sFileRoot,
                                       WBMD_CAT_SECTION_CAT_TAB_OFFSET,
                                       CSIZE(WbmdCatTab, SXM_WBMD_CAT_TABLE_NUM));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:CAT_TAB (%s)",
                    WBMD_CAT_SECTION_CAT_TAB_OFFSET, sxm_sdk_format_result(rc));
                break;
            }

            /* super category member table section */
            rc = sxm_cfile_add_section(&pService->pCycleData->sFileRoot,
                                WBMD_CAT_SECTION_SUPER_CAT_MEM_TAB_OFFSET,
                                CSIZE(WbmdSuperCatMemTab, SXM_WBMD_SUPER_CAT_TABLE_NUM));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:SUPER_CAT_MEM_TAB (%s)",
                    WBMD_CAT_SECTION_SUPER_CAT_MEM_TAB_OFFSET, sxm_sdk_format_result(rc));
                break;
            }

            /* category member table section */
            rc = sxm_cfile_add_section(&pService->pCycleData->sFileRoot,
                                    WBMD_CAT_SECTION_CAT_MEM_TAB_OFFSET,
                                    CSIZE(WbmdCatMemTab, SXM_WBMD_CAT_TABLE_NUM));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:CAT_MEM_TAB (%s)",
                    WBMD_CAT_SECTION_CAT_MEM_TAB_OFFSET, sxm_sdk_format_result(rc));
                break;
            }

            /* category definition table section */
            rc = sxm_cfile_add_section(&pService->pCycleData->sFileRoot,
                                    WBMD_CAT_SECTION_CAT_DEF_TAB_OFFSET,
                                    CSIZE(WbmdDefTable,SXM_WBMD_CAT_TABLE_DEF_NUM));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:CAT_DEF_TAB (%s)",
                    WBMD_CAT_SECTION_CAT_DEF_TAB_OFFSET, sxm_sdk_format_result(rc));
                break;
            }

            /* category member definition table section */
            rc = sxm_cfile_add_section(&pService->pCycleData->sFileRoot,
                                WBMD_CAT_SECTION_CAT_MEM_DEF_TAB_OFFSET,
                                CSIZE(WbmdDefTable,SXM_WBMD_CAT_TABLE_DEF_NUM));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:CAT_MEM_DEF_TAB (%s)",
                    WBMD_CAT_SECTION_CAT_MEM_DEF_TAB_OFFSET, sxm_sdk_format_result(rc));
                break;
            }

            /* re-initialize the table parameters */
            sxm_wbmd_cat_tab_param_init(pService);
            sxm_wbmd_cat_mem_tab_param_init(pService);
            sxm_wbmd_cat_def_tab_param_init(pService);
            sxm_wbmd_cat_mem_def_tab_param_init(pService);

            if (SXM_CFILE_NOT_INITIALIZED == validationResult) {
                DEBUG_PKT("Created CFile");
            }
            else {
                WARN_PKT("Reset CFile");
            }
        }

        /* Check if the file was corrupted */
        if ((SXM_E_OK == rc) && (SXM_CFILE_FULLY_VALID != validationResult)) {
            rc = sxm_cfile_secure_all(pService->pCycle,
                                      &pService->pCycleData->sFileRoot, NULL);
            if (SXM_E_OK == rc) {
                DEBUG_PKT("Saved CFile to correct corruption");
            }
            else {
                ERROR_PKT("Failed to save CFile (%s)", sxm_sdk_format_result(rc));
            }
        }

        if (SXM_E_OK == rc) {
            /* initialize the instances */
            sxm_wbmd_cat_tab_instance_init(pService);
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
 * This private function to commit WBMD category cycle file sections.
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
int sxm_wbmd_cat_cfile_commit(WbmdCatServiceType *pService, SXMIOStat *pStat)
{
    INT32 rc = SXM_E_OK, num;
    UINT32 sec;
    const UINT8 sections_update = pService->wbmdCatCycleSectionUpdate;

    /****************************/
    /* CATEGORY TABLE           */
    /****************************/
    for (sec = WBMD_CAT_SECTION_FIRST; sec < WBMD_CAT_SECTION_LAST; ++sec) {
        if (ISBITSET(pService->wbmdCatCycleSectionUpdate, sec)) {
            /* category table need updating - super category section first */
            num = sxm_cfile_secure(pService->pCycle, &pService->pCycleData->sFileRoot,
                                   sec, pStat);
            if (num <= 0) {
                ERROR_PKT("Unable to store #%d C-File section.", sec);
                BITCLRT(byte, pService->wbmdCatCycleSectionUpdate, sec);
            }
        }
    }

    /* safety check on the section total counts before saving root */
    if (pService->wbmdCatCycleSectionUpdate != 0) {
        num = sxm_cfile_commit(pService->pCycle, &pService->pCycleData->sFileRoot, pStat);
        if (num <= 0) {
            rc = SXM_E_PIPE;
        }
    }

    if (sections_update != pService->wbmdCatCycleSectionUpdate) {
        rc = SXM_E_PIPE;
    }

    pService->wbmdCatCycleSectionUpdate ^= sections_update;

    return rc;
}


/*****************************************************************************//**
 * Internal wbmd cat service start. This function handles initializing wbmd
 * category service.
 *
 * \param[in] service   Pointer to the service structure.
 *
 * \retval SXM_E_OK     Startup complete.
 * \retval SXM_E_INVAL  Invalid/undefined service pointer provided.
 *
 ********************************************************************************/
INT32 sxm_wbmd_cat_protocol_start(WbmdCatServiceType *pService) {

    INT32 rc = SXM_E_OK;

    /* just in case */
    service = NULL;

    /* validation of the service pointer */
    if (pService == NULL) {
        rc = SXM_E_INVAL;
    }
    else {
        /* Open C file */
        rc = sxm_wbmd_cat_cfile_open(pService);
        if (rc == SXM_E_OK) {
            /* default to saving the C file at stop and no sections to save */
            pService->wbmdCatCycleSectionUpdate = 0;

            /* Initialize the service pointer */
            service = pService;
        }
        else {
            service = NULL;
        }
    }

    return rc;
}

/*****************************************************************************//**
 * Internal wbmd cat service stop.
 * This function handles stopping wbmd category service.
 ********************************************************************************/
void sxm_wbmd_cat_protocol_stop(WbmdCatServiceType *pService) {

    /* stop service access */
    service = NULL;

    /* cycle file */
    if (pService->pCycle != NULL) {
        /* commit this database table */
        if (sxm_wbmd_cat_cfile_commit(pService, NULL) != SXM_E_OK) {
            ERROR_PKT("unable to store C-File");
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
 * This function clears the category tables instance 
 * This internal function clears category tables instance
 ********************************************************************************/
static void sxm_wbmd_cat_table_instance_clear(void) {
    INT32 catId;

    /****************************/
    /* CATEGORY TABLE           */
    /****************************/
    /* lets clear the super category table */
    for (catId = 0; catId < SXM_WBMD_SUPER_CAT_MAX_NUM; ++catId) {
        service->pWbmdSuperCatTabNext[catId].entryValid = SXM_WBMD_CAT_NOT_VALID;
    }

    /* lets clear the category table */
    for (catId = 0; catId < SXM_WBMD_CAT_MAX_NUM; ++catId) {
        service->pWbmdCatTabNext[catId].entryValid = SXM_WBMD_CAT_NOT_VALID;
    }

    return;

}

/*****************************************************************************//**
 * This function resets the category tables instance 
 * This internal function clears category tables instance
 ********************************************************************************/
static void sxm_wbmd_cat_table_instance_reset(void) {

    if (catTabNextState(service) != SXM_WBMD_TABLE_STATE_NOT_AVAIL) {
        sxm_wbmd_cat_table_instance_clear();
        sxm_wbmd_util_clear_au(&service->auCatAssemble);
        catTabNextVer(service) = SXM_WBMD_INVALID_NEXT_VER;
        catTabNextState(service) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
    }

    return;
}

/*****************************************************************************//**
 * This function clears the category member tables instance
 * This internal function clears category member tables instance
 ********************************************************************************/
static void sxm_wbmd_cat_mem_table_instance_clear(void) {

     INT32 catId;

     /****************************/
     /* CATEGORY MEMBER TABLE    */
     /****************************/
      /* lets clear the super member category table */
     for (catId = 0; catId < SXM_WBMD_SUPER_CAT_MAX_NUM; ++catId) {
         service->pWbmdSuperCatMemTabNext[catId].entryValid = SXM_WBMD_CAT_NOT_VALID;
         service->pWbmdSuperCatMemTabNext[catId].catNum = 0U;
     }

     /* lets clear the category table */
     for (catId = 0; catId < SXM_WBMD_CAT_MAX_NUM; ++catId) {
         service->pWbmdCatMemTabNext[catId].entryValid = SXM_WBMD_CAT_NOT_VALID;
         service->pWbmdCatMemTabNext[catId].sidNum = 0U;
     }

     return;
 } 

/*****************************************************************************//**
 * This function resets the category member tables instance 
 * This internal function clears category tables instance
 ********************************************************************************/
static void sxm_wbmd_cat_mem_table_instance_reset(void) {

    if (catMemTabNextState(service) != SXM_WBMD_TABLE_STATE_NOT_AVAIL) {
        sxm_wbmd_cat_mem_table_instance_clear();
        sxm_wbmd_util_clear_au(&service->auCatMemAssemble);
        catMemTabNextVer(service) = SXM_WBMD_INVALID_NEXT_VER;
        catMemTabNextState(service) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
    }

    return;
}

/*****************************************************************************//**
 * This function flips the current  the category tables instance 
 * This internal function flips the current  the category tables instance 
 ********************************************************************************/
static void sxm_wbmd_cat_table_instance_switch(void) {
    UINT16 catTabPrevVer;

    /****************************/
    /* CATEGORY TABLE           */
    /****************************/
    /* protect shared table with higher level API */
    LOCK(service->service_mutex);

    /* make next tables from current */
    service->pWbmdSuperCatTabNext = &service->pWbmdSuperCatTabTop[catTabCurrInstance(service) * SXM_WBMD_SUPER_CAT_MAX_NUM];
    service->pWbmdCatTabNext = &service->pWbmdCatTabTop[catTabCurrInstance(service) * SXM_WBMD_CAT_MAX_NUM];

    /* make current tables */
    catTabCurrInstance(service) ^= 1U;
    service->pWbmdSuperCatTabCurr = &service->pWbmdSuperCatTabTop[catTabCurrInstance(service) * SXM_WBMD_SUPER_CAT_MAX_NUM];
    service->pWbmdCatTabCurr = &service->pWbmdCatTabTop[catTabCurrInstance(service) * SXM_WBMD_CAT_MAX_NUM];

     
    /* flip the version number */
    catTabPrevVer = catTabCurrVer(service);
    catTabCurrVer(service) = (ushort)catTabNextVer(service);

    /* service is available */
    catTabCurrState(service) = SXM_WBMD_TABLE_STATE_AVAIL;

    /* there is an update for the category cycle file */
    BITSET(service->wbmdCatCycleSectionUpdate, WBMD_CAT_SECTION_SUPER_CAT_TAB_OFFSET);
    BITSET(service->wbmdCatCycleSectionUpdate, WBMD_CAT_SECTION_CAT_TAB_OFFSET);

    /* set up updated info after switch */
    sxm_wbmd_setup_cat_upadated_info(catTabPrevVer,
                                     catTabCurrVer(service),
                                     service->pWbmdSuperCatTabNext,
                                     service->pWbmdSuperCatTabCurr,
                                     service->pWbmdCatTabNext,
                                     service->pWbmdCatTabCurr);

    /* protect shared table with higher level API */
    UNLOCK(service->service_mutex);

    return;
}

/*****************************************************************************//**
 * This function flips the current the category member tables instance 
 * This internal function flips the current  the category member tables instance 
 ********************************************************************************/
static void sxm_wbmd_cat_mem_table_instance_switch(void) {
    UINT16 catMemTabPrevVer;
    /****************************/
    /* CATEGORY MEMBER TABLE    */
    /****************************/
    /* protect shared table with higher level API */
    LOCK(service->service_mutex);

    /* make next tables from current */
    service->pWbmdSuperCatMemTabNext = &service->pWbmdSuperCatMemTabTop[catMemTabCurrInstance(service) * SXM_WBMD_SUPER_CAT_MAX_NUM];
    service->pWbmdCatMemTabNext = &service->pWbmdCatMemTabTop[catMemTabCurrInstance(service) * SXM_WBMD_CAT_MAX_NUM];

    /* make current tables */
    catMemTabCurrInstance(service) ^= 1U;
    service->pWbmdSuperCatMemTabCurr = &service->pWbmdSuperCatMemTabTop[catMemTabCurrInstance(service) * SXM_WBMD_SUPER_CAT_MAX_NUM];
    service->pWbmdCatMemTabCurr = &service->pWbmdCatMemTabTop[catMemTabCurrInstance(service) * SXM_WBMD_CAT_MAX_NUM];

    /* flip the version number */
    catMemTabPrevVer = catMemTabCurrVer(service);
    catMemTabCurrVer(service) = (ushort)catMemTabNextVer(service);

    /* service is available */
    catMemTabCurrState(service) = SXM_WBMD_TABLE_STATE_AVAIL;

    /* there is an update for the category cycle file */
    BITSET(service->wbmdCatCycleSectionUpdate, WBMD_CAT_SECTION_SUPER_CAT_MEM_TAB_OFFSET);
    BITSET(service->wbmdCatCycleSectionUpdate, WBMD_CAT_SECTION_CAT_MEM_TAB_OFFSET);

    /* set up updated info after switch */
    sxm_wbmd_setup_cat_member_upadated_info(catMemTabPrevVer,
                                            catMemTabCurrVer(service),
                                            service->pWbmdSuperCatMemTabNext,
                                            service->pWbmdSuperCatMemTabCurr,
                                            service->pWbmdCatMemTabNext,
                                            service->pWbmdCatMemTabCurr);

    /* protect shared table with higher level API */
    UNLOCK(service->service_mutex);

    return;
}

/*****************************************************************************//**
 * This function parses data from the category table from CARID 1 
 * 
 * This function parses data from the category table. 
 *
 * \param  pkt              Pointer to a buffer containing raw received data.
 * \param  entctExtracted   Pointer to count of how many entries actually extracted.
 * \param  pSuperCatTab     Pointer to super category table.
 * \param  pWbmdCatTab      Pointer to category table.
 * \param  pWbmdDefTable    Pointer to definition table
 * 
 * \param[out] none
 *
 ********************************************************************************/

static INT32 sxm_wbmd_cat_table_parse(SXMBitBuff *pkt, UINT16 *entctExtracted,
                                      WbmdSuperCatTab *pSuperCatTab, WbmdCatTab *pWbmdCatTab,
                                      WbmdDefTable *pWbmdDefTable)
{
    INT32 rc = SXM_E_OK;
    UINT8 catType = 0;
    UINT16 j = 0;

    /****************************/
    /* CATEGORY TABLE           */
    /****************************/
    *entctExtracted = 0;

    /* lets extract the data from the AU */
    do {
        WbmdCatTab * const pEntry = &service->tempEntry;
        /* if no def labels get out. defensive prog & cw warning */
        if (pWbmdDefTable->lbno == 0) {
            rc = SXM_E_ERROR;
            break;     
        }

        /* defensive programming if no data in packet */
        if (pkt->e <= pkt->b) {
            ERROR_PKT("Category Table: no data in the Access Unit");
            rc = SXM_E_ERROR;
            break;
        }

        /* init before parsing au */
        memset(pEntry, 0, sizeof(*pEntry));

        /* go through all the MI definitions */
        for (j = 0; (j < pWbmdDefTable->lbno) && (rc == SXM_E_OK); ++j) {
            TdsLabel * const lbl = &pWbmdDefTable->label[j];
            /* for each MI */
            switch ((WbmdCatMetadataIndex)lbl->lbid) {
                case WBMD_CAT_TYPE_MI:
                    if (FLAG()) {
                        /* get the category type (category or super category) */
                        rc = NEXT_TDS(&catType, sizeof(UINT8), 0, lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid CATEGORY TYPE Field");
                        }
                    }
                    else {
                        ERROR_PKT("CATEGORY TYPE missing");
                        rc = SXM_E_ERROR;
                    }
                    break;
                case WBMD_CAT_ID_MI:
                    if (FLAG()) {
                        /* get the category ID */
                        rc = NEXT_TDS(&pEntry->catId, sizeof(UINT8), 0, lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid CATEGORY ID Field");
                        }
                        else {
                            BITSET(pEntry->valid, SXM_CAT_SCAT_ID_VALID);
                        }
                    }
                    else {
                        ERROR_PKT("CATEGORY ID missing");
                        rc = SXM_E_ERROR;
                    }
                    break;
                case WBMD_CAT_NAME_MI:
                    if (FLAG()) {
                        /* get the category name */
                        rc = NEXT_TDS(&pEntry->catName[0], sizeof(char),
                                      sizeof(pEntry->catName), lbl);

                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid CATEGORY NAME field");
                        }
                        else {
                            BITSET(pEntry->valid, SXM_CAT_SCAT_NAME_VALID);
                        }
                    } 
                    break;
                case WBMD_CAT_DESC_MI:
                    if (FLAG()) {
                        /* get the category description */
                        rc = NEXT_TDS(&pEntry->catDesc[0],  sizeof(char),
                                      sizeof(pEntry->catDesc), lbl);

                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid CATEGORY DESCRIPTION field");
                        }
                        else {
                            BITSET(pEntry->valid, SXM_CAT_SCAT_DESC_VALID);
                        }
                    } 
                    break;
                case WBMD_CAT_TXT1_MI:
                    if (FLAG()) {
                        /* get the category txt1 */
                        rc = NEXT_TDS(&pEntry->catTxt1[0], sizeof(char),
                                        sizeof(pEntry->catTxt1), lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid CATEGORY TXT1 field");
                        }
                        else {
                            BITSET(pEntry->valid, SXM_CAT_SCAT_TXT1_VALID);
                        }
                    } 
                    break;
                case WBMD_CAT_SNAME_MI:
                    if (FLAG()) {
                        /* get the category short name */
                        rc = NEXT_TDS(&pEntry->catShortName[0], sizeof(char),
                                        sizeof(pEntry->catShortName), lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid CATEGORY SHORT NAME field");
                        }
                        else {
                            BITSET(pEntry->valid, SXM_CAT_SCAT_SHORT_NAME_VALID);
                        }
                    } 
                    break;
                case WBMD_CAT_LIST_ORDER_MI:
                    if (FLAG()) {
                        /* get the category list order */
                        rc = NEXT_TDS(&pEntry->listOrder, sizeof(UINT8), 0, lbl);

                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid CATEGORY LIST ORDER field");
                        }
                        else {
                            BITSET(pEntry->valid, SXM_CAT_SCAT_LIST_ORDER_VALID);
                        }
                    }
                    else {
                        ERROR_PKT("CATEGORY LIST ORDER missing");
                        rc = SXM_E_ERROR;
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
                ERROR_PKT("Category Table parsing error, label[%u] mi: %d",
                    j, lbl->lbid);
            }
        }

        /*******************************************************************/
        /* ALL FIELDS FOUND FROM DEFINITION CHECK? RANGE CHECK AND SAVING  */
        /*******************************************************************/
        if (rc == SXM_E_OK) {
            /* Is it a normal category or a super category */
            if (catType == WBMD_CAT_TYPE_CAT) {
                /* NORMAL CATEGORY, range check */
                if ((pEntry->catId != 0) && (pEntry->catId <= SXM_WBMD_CAT_MAX_NUM)) {
                    /* category entry valid */
                    pEntry->entryValid = SXM_WBMD_CAT_VALID;
                    /* store the category parameters */
                    pWbmdCatTab[pEntry->catId - 1] = *pEntry;
                    SXM_WBMD_CAT_LOG_ENTRY_ROW(pEntry->catId);
                }
                else {
                    rc = SXM_E_ERROR;
                }
            }
            else {
                /* SUPER CATEGORY, range check */
                if ((pEntry->catId != 0) && (pEntry->catId <= SXM_WBMD_SUPER_CAT_MAX_NUM)) {
                    /* super category entry valid */
                    pEntry->entryValid = SXM_WBMD_CAT_VALID;
                    /* store the category parameters */
                    pSuperCatTab[pEntry->catId - 1] = *pEntry;
                    SXM_WBMD_CAT_LOG_ENTRY_ROW(pEntry->catId);
                }
                else {
                    rc = SXM_E_ERROR;
                }
            }
            /* advance extracted entry count */
            ++(*entctExtracted);
        }
    } while ((rc == SXM_E_OK) && (pkt->e > pkt->b));

    return rc;
}

/*****************************************************************************//**
 * This function parses data from the category member table from CARID 1 
 * This function parses data from the category member table. 
 *
 * \param  pkt              Pointer to a buffer containing raw received data.
 * \param  entct            Table entry count.
 * \param  pSuperCatMemTab  Pointer to super category member table.
 * \param  pWbmdCatMemTab   Pointer to category member table.
 * \param  pWbmdDefMemTable Pointer to definition table
 ********************************************************************************/
static INT32 sxm_wbmd_cat_mem_table_parse(SXMBitBuff *pkt, UINT16 *entctExtracted,
                                          WbmdSuperCatMemTab *pWbmdSuperCatMemTab,
                                          WbmdCatMemTab *pWbmdCatMemTab,
                                          WbmdDefTable *pWbmdCatMemDefTab)
{
    INT32 rc = SXM_E_OK; 
    UINT8 catType = 0;
    UINT16 j = 0;

    /****************************/
    /* CATEGORY MEMBER TABLE    */
    /****************************/
    *entctExtracted = 0;
     
    /* lets extract the data from the AU */
    do {

        WbmdCatMemTab * const pEntry = &service->tempMemCat.cat;

        /* if no def labels get out. defensive prog & cw warning */
        if (pWbmdCatMemDefTab->lbno == 0) {
            rc = SXM_E_ERROR;
            break;     
        }
        
        /* defensive programming if no data in packet */
        if (pkt->e <= pkt->b) {
            ERROR_PKT("Category Member Table: no data in the Access Unit");
            rc = SXM_E_ERROR;
            break;
        }

        memset(&service->tempMemCat, 0, sizeof(service->tempMemCat));

        /* go through all the MI definitions */
        for (j = 0; (j < pWbmdCatMemDefTab->lbno) && (rc == SXM_E_OK); j++) {
            TdsLabel * const lbl = &pWbmdCatMemDefTab->label[j];
            /* for each MI */ 
            switch ((WbmdCatMemMetadataIndex)lbl->lbid) {
                case WBMD_CAT_MEM_TYPE_MI: 
                    if (FLAG()) {
                        /* get the category type (category or super category) */
                        rc = NEXT_TDS(&catType, sizeof(UINT8), 0, lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid category type field");
                        } 
                    }
                    else {
                        ERROR_PKT("Category type missing");
                        rc = SXM_E_ERROR; 
                    }        
                    break;
                case WBMD_CAT_MEM_CAT_ID_MI:
                    if (FLAG()) {
                        /* get the category ID */
                        rc = NEXT_TDS(&pEntry->catId, sizeof(UINT8), 0, lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid category identifier field");
                        }
                    }
                    else {
                        ERROR_PKT("Category ID missing");
                        rc = SXM_E_ERROR; 
                    }
                    break;
                case WBMD_CAT_MEM_CAT_LIST_MI:
                    if (FLAG()) {
                        UINT32 catListNum = 0U;
                        UINT16 sidList[WBMD_CAT_MEMBER_TABLE_LIST_MAX];

                        rc = NEXT_TDS_ARRAY(&sidList[0], sizeof(UINT16),
                                            WBMD_CAT_MEMBER_TABLE_LIST_MAX, lbl,
                                            &catListNum);

                        if (((rc != SXM_E_OK) && (rc != SXM_E_BUF_SIZE)) || (catListNum == 0U)) {
                            ERROR_PKT("Invalid category ID List Field");
                            pEntry->sidNum = 0U;
                        }
                        else {
                            UINT16 i;

                            for (i = 0; 
                                (i < MIN(ARRAY_SIZE(pEntry->sidList), ARRAY_SIZE(sidList))) && (i < catListNum);
                                i++)
                            {
                                pEntry->sidList[i]= sidList[i];
                            }

                            pEntry->sidNum = i;
                        }
                    }
                    else {
                        pEntry->sidNum = 0U;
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
                ERROR_PKT("Category Member Table parsing error,"
                          " label[%u] mi: %d", j, lbl->lbid);
            }
        }

        /*******************************************************************/
        /* ALL FIELDS FOUND FROM DEFINITION CHECK? RANGE CHECK AND SAVING  */
        /*******************************************************************/
        /* Is it a normal category or a super category */
        if (rc == SXM_E_OK) {
            if (catType == WBMD_CAT_TYPE_CAT) {
                /* NORMAL CATEGORY, range check */
                if ((pEntry->catId != 0) && (pEntry->catId <= SXM_WBMD_CAT_MAX_NUM)) {
                    /* number of sids per category range check */
                    if (pEntry->sidNum > SXM_WBMD_CAT_SID_MAX_NUM) {
                        ERROR_PKT("Sid list number is out of range (%d > %d)",
                            (int)pEntry->sidNum, (int)SXM_WBMD_CAT_SID_MAX_NUM);
                        rc = SXM_E_ERROR;
                        break;
                    }
                    /* category entry valid */
                    BITSET(pEntry->valid, SXM_CAT_SCAT_ID_VALID);
                    pEntry->entryValid = SXM_WBMD_CAT_VALID;

                    /* it looks good, SAVING THE DATA */
                    pWbmdCatMemTab[pEntry->catId - 1] = *pEntry;
                    SXM_WBMD_CAT_MEM_LOG_ENTRY_ROW(pEntry->catId);
                }
                else {
                    rc = SXM_E_ERROR;
                    ERROR_PKT("Out of range Category ID (%u)", pEntry->catId);
                }
            }
            else {
                /* SUPER CATEGORY, Id range and sidNum checks */
                if (pEntry->sidNum == 0) {
                    ERROR_PKT("Empty SuperCategory (%u) is not allowed", pEntry->catId);
                }
                else if ((pEntry->catId != 0) && (pEntry->catId <= SXM_WBMD_SUPER_CAT_MAX_NUM)) {
                    UINT16 listIndex;
                    WbmdSuperCatMemTab * const pSEntry = &pWbmdSuperCatMemTab[pEntry->catId - 1];

                    memset(pSEntry, 0, sizeof(*pSEntry));

                    /* number of category per category range check */
                    if (pEntry->sidNum > SXM_WBMD_CAT_MAX_NUM) {
                        ERROR_PKT("Cat list number is out of range (%d > %d)",
                            (int)pEntry->sidNum, (int)SXM_WBMD_CAT_MAX_NUM);
                        rc = SXM_E_ERROR;
                        break;
                    }

                    /* it looks good, SAVING THE DATA */
                    /* Copy over the super-category data from the category fields
                     * one-by-one since the array will be copied later
                     */
                    pSEntry->superCatId = pEntry->catId;
                    pSEntry->catNum = (UINT8)pEntry->sidNum;

                     /* copy over the categories checking the range */
                    for (listIndex = 0; listIndex < pSEntry->catNum; ++listIndex) {
                        /* save category ID which belongs to this super category */
                        if ((pEntry->sidList[listIndex] != 0) && (pEntry->sidList[listIndex] <= SXM_WBMD_CAT_MAX_NUM)) {
                            pSEntry->catIdList[listIndex] = (UINT8)pEntry->sidList[listIndex];
                            DEBUG_PKT("Item:%02u\tid:%u", listIndex, pSEntry->catIdList[listIndex]);
                        }
                        else {
                            rc = SXM_E_ERROR;
                            ERROR_PKT("Out of Range category ID value (%d) as member of SuperCategory %d",
                                pEntry->sidList[listIndex], pEntry->catId);
                            break;
                        }
                    }

                    /* check if category entry is valid after all */
                    if (rc == SXM_E_OK) {
                        BITSET(pSEntry->valid, SXM_CAT_SCAT_ID_VALID);
                        pSEntry->entryValid = SXM_WBMD_CAT_VALID;
                        SXM_WBMD_CAT_MEM_LOG_ENTRY_ROW(pEntry->catId);
                    }
                }
                else {
                    rc = SXM_E_ERROR;
                    ERROR_PKT("Out of range SuperCategory ID (%u)", pEntry->catId);
                }
            }
            /* advance extracted entry count */
            ++(*entctExtracted);

        }
    } while ((rc == SXM_E_OK) && (pkt->e > pkt->b));

    return rc;
}

/*****************************************************************************//**
 * Internal wbmd cat service request.
 * This function handles request callback indication pointer.
 ********************************************************************************/
void sxm_wbmd_cat_protocol_request(SXMWBMDRequestCallback request, UINT8 filter) {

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
void sxm_wbmd_cat_protocol_notify_current(void) {
    /* Do the notification */
    if ((service->ds.request != NULL) &&
        (((catTabCurrVer(service) != SXM_WBMD_INVALID_CURR_VER) && (catTabCurrState(service) == SXM_WBMD_TABLE_STATE_AVAIL)) ||
         ((catMemTabCurrVer(service) != SXM_WBMD_INVALID_CURR_VER) && (catMemTabCurrState(service) == SXM_WBMD_TABLE_STATE_AVAIL)))
       )
    {
        service->ds.request(SXM_WBMD_TYPE_CAT_UPDATED,
                            SXM_WBMD_BUILD_PARAM(catTabCurrVer(service), catMemTabCurrVer(service)));
    }
    return;
}

/*****************************************************************************//**
 * Process the WB category table definition
 * This function process the WB category table definition. 
 ********************************************************************************/
void sxm_wbmd_cat_table_def_au(SXMBitBuff *pkt){

    /****************************/
    /* CAT DEFINTION TABLE      */
    /****************************/
    
    /* start processing the category table definition AU */
    /* Is the category table service active ? */
    if (service == NULL) {
        /* not active */
        ERROR_PKT("Service memory undefined");
    }
    /* Is the category table definition missing ? */
    else if (service->pWbmdCatDefTab == NULL) {
        ERROR_PKT("Service table defintion missing");
    }
    else {
        /* process the category definition table */
        int rc = sxm_wbmd_util_table_def_au(pkt, service->pWbmdCatDefTab);
        if (SXM_E_OK == rc) {
            /* Is it a new category definition table ? */
            if (catDefTabVer(service) != service->pWbmdCatDefTab->tdver) {
                LOCK(service->service_mutex);
                /* update the new version number */
                catDefTabVer(service) = service->pWbmdCatDefTab->tdver;

                sxm_wbmd_cat_table_instance_reset();

                /* new category definition table, need to update C file */
                BITSET(service->wbmdCatCycleSectionUpdate, WBMD_CAT_SECTION_CAT_DEF_TAB_OFFSET);

                UNLOCK(service->service_mutex);
                SXM_WBMD_CAT_LOG_DEFINITION_DATA_COMPLETE(service->pWbmdCatDefTab->tdver);
            }
        }
        else {
            ERROR_PKT("Category Table Definition processing failed");
        }
    }

    return;
}

/*****************************************************************************//**
 * Process the WB category table data
 * This function process the WB category table data. 
 *
 * \param  pkt    Pointer to a buffer containing raw received data.
 ********************************************************************************/
void sxm_wbmd_cat_table_entry_au(SXMBitBuff *pkt) {

    /****************************/
    /* CATEGORY TABLE           */
    /****************************/
    switch (0) { default: {
        WbmdAuHeader auHdr;
        WBMD_AU_COL_TYPE collRc;

        /* Is the category table service active ? */
        if (service == NULL) {
            /* not active */
            ERROR_PKT("Service memory undefined");
            break;
        }

        /* Is the category table definition missing ? */
        if (service->pWbmdCatDefTab == NULL) {
            ERROR_PKT("Service table definition missing");
            break;
        }

        /* Get the table definition version number,
           table definition structure is transmitted in
           carousel 0 (TDS definition carousel) */
        NEXT_TO(UINT8, auHdr.tdver, SXM_WBMD_TDVER_SIZE);
        if (pkt->err != 0) {
            ERROR_PKT("Failed to read TDVER");
            break;
        }
        DEBUG_PKT("tdver: %d", (int)auHdr.tdver);

        /* Check if table definition version transmitted in carousel 0
           (TDS definition carousel) matches the version number
           transmitted in carousel 1 (TDS data carousel) */
        if (auHdr.tdver != service->pWbmdCatDefTab->tdver) {
            WARN_PKT("Category Table Definition Version (%u)"
                     " != Table Entry Definition Version (%u)",
                     service->pWbmdCatDefTab->tdver, auHdr.tdver);
            break;
        }

        /* table definition number matches, lets continue process the data carousel. */
        /* check for atomic fields */
        if (!FLAG()) {
            /* Category Table Data is atomic operation. So the entct, ctsize, autot, and auct
             * field must be present clear all previous AU assembling */
            sxm_wbmd_cat_table_instance_reset();
            ERROR_PKT("Category Table Entry extended AU fields are missing,"
                      " tdver: %u", auHdr.tdver);
            break;
        }

        /* parse au parameters */
        if (sxm_wbmd_util_parse_au_param(pkt, &auHdr) != SXM_E_OK) {
            ERROR_PKT("Unable to parse Category Table Entry AU header,"
                      " tdver: %u", auHdr.tdver);
            break;
        }

        DEBUG_PKT("Category Table Definition: "
            "tabver: %u entct: %u ctsize: %u autot: %u auct: %u",
            auHdr.tabver, auHdr.entct, auHdr.ctsize, auHdr.autot, auHdr.auct);

        /* Is data table version number different than what is currently active */
        if (auHdr.tabver == catTabNextVer(service)) {
            /* table version same as what is in memory */
            DEBUG_PKT("AU Header table version same as in memory,"
                " tdver: %u, tabver: %u", auHdr.tdver, auHdr.tabver);
            break;
        }

        /* more than one AU, need to assemble the AUs before parsing */
        /* Was all the AU received ? */
        collRc = sxm_wbmd_util_assemble_au_pkt(&service->auCatAssemble,
                                               auHdr.auct, auHdr.autot, auHdr.tabver);
        if ((collRc == WBMD_AU_COL_CONTINUE) || (collRc == WBMD_AU_COL_DONE)) {
            INT32 rc;
            UINT16 curEntryCount;

            /* Step 3. Check the state we've got at this point */
            if (catTabNextState(service) != SXM_WBMD_TABLE_STATE_COLLECTING) {
                /* this is a AU to stimulate collection start */
                catTabNextVer(service) = SXM_WBMD_INVALID_NEXT_VER;
                catTabNextState(service) = SXM_WBMD_TABLE_STATE_COLLECTING;
                /* prepare the storage */
                sxm_wbmd_cat_table_instance_clear();
            }

            /* Step 3.1 Process the AU */
            rc = sxm_wbmd_cat_table_parse(pkt, &curEntryCount,
                                          service->pWbmdSuperCatTabNext,
                                          service->pWbmdCatTabNext,
                                          service->pWbmdCatDefTab);
            if (rc != SXM_E_OK) {
                ERROR_PKT("Failed to process Category Table Entry AU,"
                          " tdver: %u, tabver: %u (rc=%d)",
                          auHdr.tdver, auHdr.tabver, rc);
            }
            else {
                service->auCatAssemble.recordsCount += curEntryCount;
                if (collRc == WBMD_AU_COL_DONE) {
                    /* check that we've got all entries in accordance to
                       the header's information */
                    if (service->auCatAssemble.recordsCount != auHdr.entct) {
                        ERROR_PKT("All AUs recieved, but not all entries parsed (%u vs %u)",
                            service->auCatAssemble.recordsCount, auHdr.entct);
                        rc = SXM_E_ERROR;
                    }
                }
            }

            /* Step 3.14: if DONE received the whole Assemble is processed */
            if (rc != SXM_E_OK) {
                /* clear all previous AU assembling and currently processed data */
                sxm_wbmd_cat_table_instance_reset();
            }
            else if (collRc == WBMD_AU_COL_DONE) {
                UINT16 activeCatVer;
                /* got new table, hence got new version */
                catTabNextVer(service) = auHdr.tabver;
                catTabNextState(service) = SXM_WBMD_TABLE_STATE_AVAIL;

                /* Is there a version table ? */
                /* Is the current received table the active table ? */
                if ((catTabCurrState(service) == SXM_WBMD_TABLE_STATE_NOT_AVAIL) ||
                    ((sxm_wbmd_ver_cat_ver_extract(&activeCatVer) == SXM_E_OK) &&
                    (activeCatVer == catTabNextVer(service)))) {

                    /* lets switch to the new table instance at this time  */
                    sxm_wbmd_cat_table_instance_switch();

                    /* let the application know of the new category tables */
                    if (service->ds.request != NULL) {
                        service->ds.request(SXM_WBMD_TYPE_CAT_UPDATED,
                            SXM_WBMD_BUILD_PARAM(catTabCurrVer(service), catMemTabCurrVer(service)));
                    }
                }

                /* clear all previous AU assembling */
                sxm_wbmd_util_clear_au(&service->auCatAssemble);

                SXM_WBMD_CAT_LOG_ENTRY_TABLE_DATA_COMPLETE(auHdr.tdver, auHdr.tabver);
            }
            else {
                DEBUG_PKT("Continue processing");
            }
        }
        else {
            DEBUG_PKT("Nothing to do for state %d", collRc);
        }
    }}
    
    return;
}

/*****************************************************************************//**
 * Process the WB category member table definition
 * 
 * This function process the WB category member table definition. 
 * 
 * \param[out] pkt bit-stream
 ********************************************************************************/
void sxm_wbmd_cat_member_def_au(SXMBitBuff *pkt){

    /*****************************/
    /* CAT MEM DEFINTION TABLE   */
    /*****************************/
    /* Is the category table service active ? */
    if (service == NULL) {
        /* not active */
        ERROR_PKT("Service memory undefined");
    }
    /* Is the category member table definition missing ? */
    else if (service->pWbmdCatMemDefTab == NULL) {
        ERROR_PKT("Service table definition missing");
    }
    else {
        /* parse the table definition */
        int rc = sxm_wbmd_util_table_def_au(pkt, service->pWbmdCatMemDefTab);
        if (SXM_E_OK == rc) {
            /* Is it a new category member definition table ? */
            if (catMemDefTabVer(service) != service->pWbmdCatMemDefTab->tdver) {
                LOCK(service->service_mutex);
                /* update the new version number */
                catMemDefTabVer(service) = service->pWbmdCatMemDefTab->tdver;

                /* Reset the on-going collection since we need to start
                 * collecting from scratch
                 */
                sxm_wbmd_cat_mem_table_instance_reset();

                /* new category definition table, need to update C file */
                BITSET(service->wbmdCatCycleSectionUpdate, WBMD_CAT_SECTION_CAT_MEM_DEF_TAB_OFFSET);

                UNLOCK(service->service_mutex);
                SXM_WBMD_CAT_MEM_LOG_DEFINITION_DATA_COMPLETE(service->pWbmdCatMemDefTab->tdver);
            }
        }
        else {
            ERROR_PKT("Category member table definition processing failed");
        }
    }

    return;
}

/*****************************************************************************//**
 * Process the WB category member table data
 * This function process the WB category table data definition. 
 ********************************************************************************/
void sxm_wbmd_cat_member_table_entry_au(SXMBitBuff *pkt) {

    INT32 catMemVerRc;

    /****************************/
    /* CATEGORY MEMBER TABLE    */
    /****************************/
    switch (0) { default: {
        WbmdAuHeader auHdr;
        WBMD_AU_COL_TYPE collRc;

        /* Is the category table service active ? */
        /* Last checks are for possible race condition where service may be in process of starting up */
        if (service == NULL) {
            /* not active */
            ERROR_PKT("Service memory undefined");
            break;
        }

        /* Is the category member table definition missing ? */
        if (service->pWbmdCatMemDefTab == NULL) {
            ERROR_PKT("Service table definition missing");
            break;
        }
        
        /* Get the table member definition version number, table definition structure is transmitted in 
        carousel 0 (TDS definition carousel) */
        NEXT_TO(UINT8, auHdr.tdver, SXM_WBMD_TDVER_SIZE);
        if (pkt->err != 0) {
            ERROR_PKT("Failed to read TDVER");
            break;
        }
        DEBUG_PKT("tdver: %d", (int)auHdr.tdver);

        /* does the table definition version transmitted in carousel 0 (TDS definition carousel) matches 
        the version number transmitted in carousel 1 (TDS data carousel)*/
        if (auHdr.tdver != service->pWbmdCatMemDefTab->tdver) {
            WARN_PKT("Category Member Table Definition Version (%u)"
                     " != Table Entry Definition Version (%u)",
                     service->pWbmdCatMemDefTab->tdver, auHdr.tdver);
            break;
        }

        /* table definition number matches, lets continue process the data carousel. */
        /* check for atomic fields */
        if (!FLAG()) {
            /* Category Member Table Data is atomic operation. So the entct, ctsize, autot, and auct
            field must be present */
            /* clear all previous AU assembling */
            sxm_wbmd_cat_mem_table_instance_reset();
            ERROR_PKT("Category Member Table Entry extended AU fields are missing,"
                      " tdver: %u", auHdr.tdver);
            break;
        }

        /* parse au parameters */
        if (sxm_wbmd_util_parse_au_param(pkt, &auHdr) != SXM_E_OK) {
            ERROR_PKT("Unable to parse Category Member Table Entry AU header,"
                      " tdver: %u", auHdr.tdver);
            break;
        }

        DEBUG_PKT("Category Member Table Entry: "
            "tabver: %d entct: %d ctsize: %d autot: %d auct: %d",
            auHdr.tabver, auHdr.entct, auHdr.ctsize, auHdr.autot, auHdr.auct);

        /* Is data table version number different than what is currently active */
        if (auHdr.tabver == catMemTabNextVer(service)) {
            DEBUG_PKT("AU Header table version same as in memory,"
                " tdver: %u, tabver: %u", auHdr.tdver, auHdr.tabver);
            break;
        }

        /* more than one AU, need to assemble the AUs before parsing */
        /* Was all the AU received ? */
        collRc = sxm_wbmd_util_assemble_au_pkt(&service->auCatMemAssemble,
                                               auHdr.auct, auHdr.autot, auHdr.tabver);
        if ((collRc == WBMD_AU_COL_CONTINUE) || (collRc == WBMD_AU_COL_DONE)) {
            INT32 rc;
            UINT16 curEntryCount;

            /* Step 3. Check the state we've got at this point */
            if (catMemTabNextState(service) != SXM_WBMD_TABLE_STATE_COLLECTING) {
                /* this is a AU to stimulate collection start */
                catMemTabNextVer(service) = SXM_WBMD_INVALID_NEXT_VER;
                catMemTabNextState(service) = SXM_WBMD_TABLE_STATE_COLLECTING;
                /* prepare the storage */
                sxm_wbmd_cat_mem_table_instance_clear();
            }

            /* Step 3.1 Process the AU */
            rc = sxm_wbmd_cat_mem_table_parse(pkt, &curEntryCount,
                                              service->pWbmdSuperCatMemTabNext,
                                              service->pWbmdCatMemTabNext,
                                              service->pWbmdCatMemDefTab);
            if (rc != SXM_E_OK) {
                ERROR_PKT("Failed to process Category Member Table Entry AU,"
                          " tdver: %u, tabver: %u (rc=%d)",
                          auHdr.tdver, auHdr.tabver, rc);
            }
            else {
                service->auCatMemAssemble.recordsCount += curEntryCount;
                if (collRc == WBMD_AU_COL_DONE) {
                    /* check that we've got all entries in accordance to
                    * the header's information
                    */
                    if (service->auCatMemAssemble.recordsCount != auHdr.entct) {
                        ERROR_PKT("All AUs recieved, but not all entries parsed. %u vs %u",
                            service->auCatMemAssemble.recordsCount,
                            (uint)auHdr.entct);
                        rc = SXM_E_ERROR;
                    }
                }
            }

            /* Step 3.14: if DONE received the whole Assemble is processed */
            if (rc != SXM_E_OK) {
                /* clear all previous AU assembling and currently processed data */
                sxm_wbmd_cat_mem_table_instance_reset();
            }
            else if (collRc == WBMD_AU_COL_DONE) {
                UINT16 activeCatMemVer;

                /* got new table, hence got new version */
                catMemTabNextVer(service) = auHdr.tabver;
                catMemTabNextState(service) = SXM_WBMD_TABLE_STATE_AVAIL;

                /* Is there a version table ? */
                /* Is the current received table the active table ? */
#if SXM_USE_WBMD_EXT_IP
                if(sxm_wbmd_get_ext_control() ==  SXM_SDK_DECODE_SAT_AND_IP_TABLES) {
                    catMemVerRc = sxm_wbmd_ext_ver_cat_mem_ver_extract(&activeCatMemVer);
                } else {
                    catMemVerRc = sxm_wbmd_ver_cat_mem_ver_extract(&activeCatMemVer);
                }
#else 
                catMemVerRc = sxm_wbmd_ver_cat_mem_ver_extract(&activeCatMemVer);
#endif
                if ((catMemTabCurrState(service) == SXM_WBMD_TABLE_STATE_NOT_AVAIL) ||
                    ((catMemVerRc == SXM_E_OK) && (activeCatMemVer == catMemTabNextVer(service)))) {

                    /* lets switch to the new table instance at this time  */
                    sxm_wbmd_cat_mem_table_instance_switch();

                    /* let the application know of the new category tables */
                    if (service->ds.request != NULL) {
                        service->ds.request(SXM_WBMD_TYPE_CAT_UPDATED,
                            SXM_WBMD_BUILD_PARAM(catTabCurrVer(service), catMemTabCurrVer(service)));
                    }
                }

                /* clear all previous AU assembling */
                sxm_wbmd_util_clear_au(&service->auCatMemAssemble);

                SXM_WBMD_CAT_MEM_LOG_ENTRY_TABLE_DATA_COMPLETE(auHdr.tdver, auHdr.tabver);
            }
            else {
                DEBUG_PKT("Continue processing");
            }
        }
        else {
            DEBUG_PKT("Nothing to do for state %d", collRc);
        }
    }}

    return;
}

/*****************************************************************************//**
 * Process the WBMD category version change notification 
 * This function process the WBMD category version change notification. 
 ********************************************************************************/
void sxm_wbmd_ver_cat_notify_version(const SXM_WBMD_VER *pVer) {

    /* Is the category table service active ? */
    if (service != NULL) {
        BOOL update_status = FALSE;

#if SXM_USE_WBMD_EXT_IP
        UINT16 extCatMemVer;
#endif

        /****************************/
        /* CATEGORY TABLE           */
        /****************************/
        if ((pVer->catVer != catTabCurrVer(service)) &&
            (catTabNextState(service) == SXM_WBMD_TABLE_STATE_AVAIL) &&
            (pVer->catVer == catTabNextVer(service))) {

            /* lets switch to the new table instance at this time  */
            sxm_wbmd_cat_table_instance_switch();
            update_status = TRUE;
        }

        /****************************/
        /* CATEGORY MEMBER TABLE    */
        /****************************/
#if SXM_USE_WBMD_EXT_IP
        /* normal category table */
        if(sxm_wbmd_get_ext_control() == SXM_SDK_DECODE_SAT_TABLES_ONLY) {
            if ((pVer->catMemVer != catMemTabCurrVer(service)) &&
                (catMemTabNextState(service) == SXM_WBMD_TABLE_STATE_AVAIL) &&
                (pVer->catMemVer == catMemTabNextVer(service))) {

                /* lets switch to the new table instance at this time  */
                sxm_wbmd_cat_mem_table_instance_switch();
                update_status = TRUE;
            }
        /* extended category member table */
        } else if(sxm_wbmd_get_ext_control() == SXM_SDK_DECODE_SAT_AND_IP_TABLES) {
            if(sxm_wbmd_ext_ver_cat_mem_ver_extract(&extCatMemVer) == SXM_E_OK) {
            
                 if ((extCatMemVer != catMemTabCurrVer(service)) &&
                     (catMemTabNextState(service) == SXM_WBMD_TABLE_STATE_AVAIL) &&
                     (extCatMemVer == catMemTabNextVer(service))) {
            
                     /* lets switch to the new table instance at this time  */
                     sxm_wbmd_cat_mem_table_instance_switch();
                     update_status = TRUE;
                 }
            }
        }
#else 
        if ((pVer->catMemVer != catMemTabCurrVer(service)) &&
             (catMemTabNextState(service) == SXM_WBMD_TABLE_STATE_AVAIL) &&
             (pVer->catMemVer == catMemTabNextVer(service))) {

             /* lets switch to the new table instance at this time  */
             sxm_wbmd_cat_mem_table_instance_switch();
             update_status = TRUE;
         }
#endif

        /* let the application know of the new category tables */
        if ((update_status == TRUE) && (service->ds.request != NULL)) {
            service->ds.request(SXM_WBMD_TYPE_CAT_UPDATED,
                SXM_WBMD_BUILD_PARAM(catTabCurrVer(service), catMemTabCurrVer(service)));
        }
    }


    return;
}

/*****************************************************************************//**
 * Process the WBMD category version change notification 
 * This function process the WBMD category version change notification. 
 ********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
void sxm_wbmd_ext_ver_cat_notify_version(const SXM_WBMD_EXT_VER *pVer) {

    UNUSED_VAR(pVer);

    /* Is the category table service active ? */
    if ((service != NULL) && (sxm_wbmd_get_ext_control() == SXM_SDK_DECODE_SAT_AND_IP_TABLES)) {
        BOOL update_status = FALSE;
        UINT16 extCatMemVer;

        /****************************/
        /* CATEGORY MEMBER TABLE    */
        /****************************/
        /* the ver cat mem function does checking to validate the extended category version number */
        if(sxm_wbmd_ext_ver_cat_mem_ver_extract(&extCatMemVer) == SXM_E_OK) {
        
             if ((extCatMemVer != catMemTabCurrVer(service)) &&
                 (catMemTabNextState(service) == SXM_WBMD_TABLE_STATE_AVAIL) &&
                 (extCatMemVer == catMemTabNextVer(service))) {
        
                 /* lets switch to the new table instance at this time  */
                 sxm_wbmd_cat_mem_table_instance_switch();
                 update_status = TRUE;
             }
        }

        /* let the application know of the new category tables */
        if ((update_status == TRUE) && (service->ds.request != NULL)) {
            service->ds.request(SXM_WBMD_TYPE_CAT_UPDATED,
                SXM_WBMD_BUILD_PARAM(catTabCurrVer(service), catMemTabCurrVer(service)));
        }
    }
    
    return;
}
#endif

/*****************************************************************************//**
 * Set up appropriate masks for category/supercategory changes after 
 * category/supercategory table switch 
 ********************************************************************************/
static void sxm_wbmd_setup_cat_upadated_info(UINT16 catTabPrevVer,
                                             UINT16 catTabCurVer,
                                             WbmdSuperCatTab *pWbmdScatTabPrev,
                                             WbmdSuperCatTab *pWbmdScatTabCur,
                                             WbmdCatTab *pWbmCatTabPrev,
                                             WbmdCatTab *pWbmCatTabCur) {
    int i;
    UINT8 *pUpdatedCatMap, *pUpdatedSCatMap;

    /* setup up for quick access */
    pUpdatedCatMap = service->wbmdCatUpdatedInfo.wbmdCatUpdatedInfo.updatedMapCat;
    pUpdatedSCatMap = service->wbmdCatUpdatedInfo.wbmdCatUpdatedInfo.updatedMapSuperCat;

    /* set up versions after the switchover */
    service->wbmdCatUpdatedInfo.wbmdCatUpdatedInfo.catTabPrevVer = catTabPrevVer;
    service->wbmdCatUpdatedInfo.wbmdCatUpdatedInfo.catTabCurVer = catTabCurVer;

    /* start with no updates marked */
    memset(service->wbmdCatUpdatedInfo.wbmdCatUpdatedInfo.updatedMapCat, 0, sizeof(service->wbmdCatUpdatedInfo.wbmdCatUpdatedInfo.updatedMapCat));
    memset(service->wbmdCatUpdatedInfo.wbmdCatUpdatedInfo.updatedMapSuperCat, 0, sizeof(service->wbmdCatUpdatedInfo.wbmdCatUpdatedInfo.updatedMapSuperCat));

    /******************************/
    /* analyzing super-categories */
    /******************************/
    {
        WbmdSuperCatTab *pPrev, *pCur;
        for (i = 0; i < SXM_WBMD_SUPER_CAT_MAX_NUM; i++) {
            pPrev = &pWbmdScatTabPrev[i];
            pCur = &pWbmdScatTabCur[i];
            if ((pPrev->entryValid == SXM_WBMD_CAT_VALID) && (pCur->entryValid == SXM_WBMD_CAT_VALID)) {
                /* both entries valid need to check internals */
                UINT16 vdiff = pWbmdScatTabPrev[i].valid ^ pWbmdScatTabCur[i].valid;
                UINT16 vboth = pWbmdScatTabPrev[i].valid & pWbmdScatTabCur[i].valid;
                if (ISBITSET(vdiff, SXM_CAT_SCAT_NAME_VALID) || (ISBITSET(vboth, SXM_CAT_SCAT_NAME_VALID) && strcmp(pPrev->catName, pCur->catName) != 0) ||
                    ISBITSET(vdiff, SXM_CAT_SCAT_DESC_VALID) || (ISBITSET(vboth, SXM_CAT_SCAT_DESC_VALID) && strcmp(pPrev->catDesc, pCur->catDesc) != 0) ||
                    ISBITSET(vdiff, SXM_CAT_SCAT_TXT1_VALID) || (ISBITSET(vboth, SXM_CAT_SCAT_TXT1_VALID) && strcmp(pPrev->catTxt1, pCur->catTxt1) != 0) ||
                    ISBITSET(vdiff, SXM_CAT_SCAT_SHORT_NAME_VALID) || (ISBITSET(vboth, SXM_CAT_SCAT_SHORT_NAME_VALID) && strcmp(pPrev->catShortName, pCur->catShortName) != 0) ||
                    ISBITSET(vdiff, SXM_CAT_SCAT_LIST_ORDER_VALID) || (ISBITSET(vboth, SXM_CAT_SCAT_LIST_ORDER_VALID) && pPrev->listOrder != pCur->listOrder)) {
                    SET_BIT_IN_MAP(i, pUpdatedSCatMap, SUPER_CAT_MAP_BYTES);
                }
            } else if ((pPrev->entryValid != SXM_WBMD_CAT_VALID) && (pCur->entryValid != SXM_WBMD_CAT_VALID)) {
                /* both entries invalid */
                continue;
            } else {
                /* one valid and one invalid */
                SET_BIT_IN_MAP(i, pUpdatedSCatMap, SUPER_CAT_MAP_BYTES);
            }
        }
    }

    /************************/
    /* analyzing categories */
    /************************/
    {
        WbmdCatTab *pPrev, *pCur;
        for (i = 0; i < SXM_WBMD_CAT_MAX_NUM; i++) {
            pPrev = &pWbmCatTabPrev[i];
            pCur = &pWbmCatTabCur[i];
            if ((pPrev->entryValid == SXM_WBMD_CAT_VALID) && (pCur->entryValid == SXM_WBMD_CAT_VALID)) {
                /* both entries valid need to check internals */
                UINT16 vdiff = pPrev->valid ^ pCur->valid;
                UINT16 vboth = pPrev->valid & pCur->valid;
                if (ISBITSET(vdiff, SXM_CAT_SCAT_NAME_VALID) || (ISBITSET(vboth, SXM_CAT_SCAT_NAME_VALID) && strcmp(pPrev->catName, pCur->catName) != 0) ||
                    ISBITSET(vdiff, SXM_CAT_SCAT_DESC_VALID) || (ISBITSET(vboth, SXM_CAT_SCAT_DESC_VALID) && strcmp(pPrev->catDesc, pCur->catDesc) != 0) ||
                    ISBITSET(vdiff, SXM_CAT_SCAT_TXT1_VALID) || (ISBITSET(vboth, SXM_CAT_SCAT_TXT1_VALID) && strcmp(pPrev->catTxt1, pCur->catTxt1) != 0) ||
                    ISBITSET(vdiff, SXM_CAT_SCAT_SHORT_NAME_VALID) || (ISBITSET(vboth, SXM_CAT_SCAT_SHORT_NAME_VALID) && strcmp(pPrev->catShortName, pCur->catShortName) != 0) ||
                    ISBITSET(vdiff, SXM_CAT_SCAT_LIST_ORDER_VALID) || (ISBITSET(vboth, SXM_CAT_SCAT_LIST_ORDER_VALID) && pPrev->listOrder != pCur->listOrder)) {

                    SET_BIT_IN_MAP(i, pUpdatedCatMap, CAT_MAP_BYTES);
                }
            } else if ((pPrev->entryValid != SXM_WBMD_CAT_VALID) && (pCur->entryValid != SXM_WBMD_CAT_VALID)) {
                /* both entries invalid */
                continue;
            } else {
                /* one valid and one invalid */
                SET_BIT_IN_MAP(i, pUpdatedCatMap, CAT_MAP_BYTES);
            }
        }
    }

    /* switchover update data is valid now */
    service->wbmdCatUpdatedInfo.wbmdCatUpdatedInfo.valid = TRUE;
}

/*****************************************************************************//**
 * Set up appropriate masks for category/supercategory member changes after 
 * category/supercategory member table switch 
 ********************************************************************************/
static void sxm_wbmd_setup_cat_member_upadated_info(UINT16 catMemTabPrevVer,
                                                    UINT16 catMemTabCurVer,
                                                    WbmdSuperCatMemTab *pWbmdScatMemTabPrev,
                                                    WbmdSuperCatMemTab *pWbmdScatMemTabCur,
                                                    WbmdCatMemTab *pWbmdCatMemTabPrev,
                                                    WbmdCatMemTab *pWbmdCatMemTabCur) {
    int i;
    UINT8 *pUpdatedCatMap, *pUpdatedSCatMap;

    /* setup up for quick access */
    pUpdatedCatMap = service->wbmdCatUpdatedInfo.wbmdCatUpdatedInfo.updatedMapCat;
    pUpdatedSCatMap = service->wbmdCatUpdatedInfo.wbmdCatUpdatedInfo.updatedMapSuperCat;

    /* set up versions after the switchover */
    service->wbmdCatUpdatedInfo.wbmdCatMemberUpdatedInfo.catMemTabPrevVer = catMemTabPrevVer;
    service->wbmdCatUpdatedInfo.wbmdCatMemberUpdatedInfo.catMemTabCurVer = catMemTabCurVer;

    /* start with no updates marked */
    memset(service->wbmdCatUpdatedInfo.wbmdCatMemberUpdatedInfo.updatedMapCat, 0, sizeof(service->wbmdCatUpdatedInfo.wbmdCatMemberUpdatedInfo.updatedMapCat));
    memset(service->wbmdCatUpdatedInfo.wbmdCatMemberUpdatedInfo.updatedMapSuperCat, 0, sizeof(service->wbmdCatUpdatedInfo.wbmdCatMemberUpdatedInfo.updatedMapSuperCat));

    /******************************/
    /* analyzing super-categories */
    /******************************/
    {
        WbmdSuperCatMemTab *pPrev, *pCur;
        for (i = 0; i < SXM_WBMD_SUPER_CAT_MAX_NUM; i++) {
            pPrev = &pWbmdScatMemTabPrev[i];
            pCur = &pWbmdScatMemTabCur[i];
            if ((pPrev->entryValid == SXM_WBMD_CAT_VALID) && (pCur->entryValid == SXM_WBMD_CAT_VALID)) {
                /* both entries valid need to check internals */
                UINT16 vdiff = pPrev->valid ^ pCur->valid;
                UINT16 vboth = pPrev->valid & pCur->valid;
                if (ISBITSET(vdiff, SXM_CAT_SCAT_ID_VALID) || (ISBITSET(vboth, SXM_CAT_SCAT_ID_VALID) && pPrev->superCatId != pCur->superCatId) ||
                    (pPrev->catNum != pCur->catNum || memcmp(pPrev->catIdList, pCur->catIdList, pPrev->catNum * sizeof(pPrev->catIdList[0])))) {
                    SET_BIT_IN_MAP(i, pUpdatedSCatMap, SUPER_CAT_MAP_BYTES);
                }
            } else if ((pPrev->entryValid != SXM_WBMD_CAT_VALID) && (pCur->entryValid != SXM_WBMD_CAT_VALID)) {
                /* both entries invalid */
                continue;
            } else {
                /* one valid and one invalid*/
                SET_BIT_IN_MAP(i, pUpdatedSCatMap, SUPER_CAT_MAP_BYTES);
            }
        }
    }

    /************************/
    /* analyzing categories */
    /************************/
    {
        WbmdCatMemTab *pPrev, *pCur;
        for (i = 0; i < SXM_WBMD_CAT_MAX_NUM; i++) {
            pPrev = &pWbmdCatMemTabPrev[i];
            pCur = &pWbmdCatMemTabCur[i];
            if ((pPrev->entryValid == SXM_WBMD_CAT_VALID) && (pCur->entryValid == SXM_WBMD_CAT_VALID)) {
                /* both entries valid need to check internals */
                UINT16 vdiff = pPrev->valid ^ pCur->valid;
                UINT16 vboth = pPrev->valid & pCur->valid;
                if (ISBITSET(vdiff, SXM_CAT_SCAT_ID_VALID) || (ISBITSET(vboth, SXM_CAT_SCAT_ID_VALID) && pPrev->catId != pCur->catId) ||
                    (pPrev->sidNum != pCur->sidNum || memcmp(pPrev->sidList, pCur->sidList, pPrev->sidNum * sizeof(pPrev->sidList[0])))) {    
                    SET_BIT_IN_MAP(i, pUpdatedCatMap, CAT_MAP_BYTES);
                }
            } else if ((pPrev->entryValid != SXM_WBMD_CAT_VALID) && (pCur->entryValid != SXM_WBMD_CAT_VALID)) {
                /* both entries invalid */
                continue;
            } else {
                /* one valid and one invalid */
                SET_BIT_IN_MAP(i, pUpdatedCatMap, CAT_MAP_BYTES);
            }
        }
    }
    /* switchover update data is valid now */
    service->wbmdCatUpdatedInfo.wbmdCatMemberUpdatedInfo.valid = TRUE;
}

#if (SXM_USE_GEN8)
 /*****************************************************************************//**
 * This function exposes cat/supercat updated information after category/supercategory table switchover
 * to other internal subsystems within SXe
 * 
 ********************************************************************************/
INT32 sxm_wbmd_cat_updated_info_extract(WbmdCatUpdatedInfoAfterTableSwitch *pCatUpdatedInfo) {

     INT32 rc = SXM_E_OK;

     if (pCatUpdatedInfo == NULL) {
         rc = SXM_E_FAULT;
     } else if (service == NULL) {
         rc = SXM_E_STATE;
     } else {
         LOCK(service->service_mutex);
         memcpy(pCatUpdatedInfo, &service->wbmdCatUpdatedInfo, sizeof(service->wbmdCatUpdatedInfo));
         UNLOCK(service->service_mutex);
     }

     return rc;
 }
#endif

#endif /* SXM_USE_WBMD */
