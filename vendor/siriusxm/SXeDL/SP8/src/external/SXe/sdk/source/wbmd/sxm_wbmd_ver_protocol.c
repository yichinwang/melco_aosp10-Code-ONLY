/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*****************************************************************************//**
 * \file sxm_wbmd_evt_protocol.c
 * \author Victor Abreu
 * \date 03/23/2016
 *
 * Implementation of the SiriusXM SDK for Wide Band Metadata Version table. 
 ********************************************************************************/
#include <sxm_build.h>

#if SXM_USE_WBMD
#define DEBUG_TAG "wbmd_ver"
#include "sxm_wbmd_ver_internal.h"
#include "sxm_wbmd_util_internal.h"
#if SXM_USE_CCLOGO
#include "sxm_cclogo.h"
#endif
#if SXM_USE_PHONETICS
#include "sxm_phonetics.h"
#endif
#if SXM_USE_GEN8
#include <audio8/sxm_hla_audio8_incl.h>
#endif

/* Special debug macros */
#define SXM_WBMD_LOG_VERSION_DEFINITION_DATA_COMPLETE(_tdver) \
    EVENT_PKT("PROCESSED Version Table Definition (TDVER: %u)", (_tdver))

#if SXM_USE_WBMD_EXT_IP
#define SXM_WBMD_LOG_EXT_VERSION_DEFINITION_DATA_COMPLETE(_tdver) \
    EVENT_PKT("PROCESSED Extended Version Table Definition (TDVER: %u)", (_tdver))

#endif

#define SXM_WBMD_LOG_VERSION_ENTRY_TABLE_DATA_COMPLETE(_tdver, _tabver) \
    EVENT_PKT("PROCESSED Version Table Entry (TDVER: %u, TABVER: %u)", \
              (_tdver), (_tabver))

#if SXM_USE_WBMD_EXT_IP
#define SXM_WBMD_LOG_EXT_VERSION_ENTRY_TABLE_DATA_COMPLETE(_tdver, _tabver) \
    EVENT_PKT("PROCESSED Extended Version Table Entry (TDVER: %u, TABVER: %u)", \
              (_tdver), (_tabver))
#endif

/* WBMD version service structure */
static WbmdVerServiceType *service = NULL;

#if SXM_USE_CCLOGO
extern INT32 sxm_cclogo_notify_version(SXM_WBMD_VER *pVer);
#endif
#if SXM_USE_PHONETICS
extern INT32 sxm_phn_notify_version(SXM_WBMD_VER *pVer);
#endif
#if SXM_USE_GMD
extern INT32 sxm_gmd_notify_version(SXM_WBMD_VER *pVer);
#endif
#if SXM_USE_GEN8
extern void sxm_tm_notify_version(SXM_WBMD_VER *ver);
#endif

#undef  DEBUG_VAR
#define DEBUG_VAR ((pService != NULL) ? (pService->ds.debug_level) : (uint)(-1))

/*****************************************************************************//**
 *
 * \brief Internal version cfile open.
 * 
 * This internal functions opens the wbmd event file 
 *
 * \param[in] service   Pointer to the service structure.
 *
 * \retval SXM_E_OK     Startup complete.
 * \retval SXM_E_PIPE   Failed to open file.
 * \retval SXM_E_NOMEM  Memory Allocation Failed.
 *
 ********************************************************************************/
static INT32 sxm_wbmd_ver_cfile_open(WbmdVerServiceType *pService) {

    INT32 rc;
    SXMCFileValidationResult validationResult = SXM_CFILE_INVALID;

    pService->pCycle = sxm_cfile_open_validated(SXM_WBMD_SERVICE_NAME,
                        WBMD_VER_CYCLE_FILE_NAME, sizeof(WbmdVerCycleData),
                        (ptr*)&pService->pCycleData, WBMD_VER_CYCLE_FILE_NAME,
                        WBMD_VER_CFILE_SCHEMA_VERSION, &validationResult, &rc);
    if (NULL != pService->pCycle) {
        /* Check validation result */
        if (SXM_CFILE_PARTIALY_VALID == validationResult) {
            /* Check version table section */
            if (sxm_cfile_check(&pService->pCycleData->sFileRoot,
                                WBMD_VER_SECTION_TAB_OFFSET, FALSE) == 0) {
                /* corruption version table section */
                rc = sxm_cfile_clear_section(&pService->pCycleData->sFileRoot,
                                             WBMD_VER_SECTION_TAB_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:TAB",
                             WBMD_VER_SECTION_TAB_OFFSET);

                    /* re-initialize the table parameters */
                    verTabVer(pService) = SXM_WBMD_INVALID_CURR_VER;
                    verTabState(pService) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:TAB",
                              WBMD_VER_SECTION_TAB_OFFSET);
                }
            }

            /* Check version table definition */
            if ((SXM_E_OK == rc) &&
                (sxm_cfile_check(&pService->pCycleData->sFileRoot,
                                 WBMD_VER_SECTION_DEF_OFFSET, FALSE) == 0)) {
                /* corruption detected version table definition */
                rc = sxm_cfile_clear_section(&pService->pCycleData->sFileRoot,
                                             WBMD_VER_SECTION_DEF_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:DEF",
                             WBMD_VER_SECTION_DEF_OFFSET);

                    /* re-initialize the table parameters */
                    verDefTabVer(pService) = SXM_WBMD_INVALID_CURR_VER;
                    verDefTabState(pService) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:DEF",
                              WBMD_VER_SECTION_DEF_OFFSET);
                }
            }

#if SXM_USE_WBMD_EXT_IP
            /* Check extended version table section */
            if (sxm_cfile_check(&pService->pCycleData->sFileRoot,
                                WBMD_EXT_VER_SECTION_TAB_OFFSET, FALSE) == 0) {
                /* corruption extended version table section */
                rc = sxm_cfile_clear_section(&pService->pCycleData->sFileRoot,
                                             WBMD_EXT_VER_SECTION_TAB_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]: EXT TAB",
                             WBMD_EXT_VER_SECTION_TAB_OFFSET);
            
                    /* re-initialize the table parameters */
                    extVerTabVer(pService) = SXM_WBMD_INVALID_CURR_VER;
                    extVerTabState(pService) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]: EXT TAB",
                              WBMD_EXT_VER_SECTION_TAB_OFFSET);
                }
            }
            
            /* Check extended version table definition */
            if ((SXM_E_OK == rc) &&
                (sxm_cfile_check(&pService->pCycleData->sFileRoot,
                                 WBMD_EXT_VER_SECTION_DEF_OFFSET, FALSE) == 0)) {
                /* corruption detected version table definition */
                rc = sxm_cfile_clear_section(&pService->pCycleData->sFileRoot,
                                             WBMD_EXT_VER_SECTION_DEF_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:EXT DEF",
                             WBMD_EXT_VER_SECTION_DEF_OFFSET);
            
                    /* re-initialize the table parameters */
                    extVerDefTabVer(pService) = SXM_WBMD_INVALID_CURR_VER;
                    extVerDefTabState(pService) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:EXT DEF",
                              WBMD_EXT_VER_SECTION_DEF_OFFSET);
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

            memset(pService->pCycleData, 0, sizeof(WbmdVerCycleData));
            sxm_cfile_set_format(&pService->pCycleData->sFileRoot,
                                 WBMD_VER_CYCLE_FILE_NAME,
                                 WBMD_VER_CFILE_SCHEMA_VERSION);

            /* version table section */
            rc = sxm_cfile_add_section(&pService->pCycleData->sFileRoot,
                                WBMD_VER_SECTION_TAB_OFFSET,
                                CSIZE(WbmdVerTab, WBMD_VER_TABLE_MAX_NUM));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:TAB (%s)",
                    WBMD_VER_SECTION_TAB_OFFSET, sxm_sdk_format_result(rc));
                break;
            }

            /* event definition table section */
            rc = sxm_cfile_add_section(&pService->pCycleData->sFileRoot,
                            WBMD_VER_SECTION_DEF_OFFSET,
                            CSIZE(WbmdDefTable, WBMD_VER_TABLE_DEF_MAX_NUM));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:DEF (%s)",
                    WBMD_VER_SECTION_DEF_OFFSET, sxm_sdk_format_result(rc));
                break;
            }

#if SXM_USE_WBMD_EXT_IP
            /* extended version table section */
            rc = sxm_cfile_add_section(&pService->pCycleData->sFileRoot,
                                WBMD_EXT_VER_SECTION_TAB_OFFSET,
                                CSIZE(WbmdVerTab, WBMD_VER_TABLE_MAX_NUM));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:EXT TAB (%s)",
                    WBMD_EXT_VER_SECTION_TAB_OFFSET, sxm_sdk_format_result(rc));
                break;
            }

            /* extended event definition table section */
            rc = sxm_cfile_add_section(&pService->pCycleData->sFileRoot,
                            WBMD_EXT_VER_SECTION_DEF_OFFSET,
                            CSIZE(WbmdDefTable, WBMD_VER_TABLE_DEF_MAX_NUM));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:EXT DEF (%s)",
                    WBMD_EXT_VER_SECTION_DEF_OFFSET, sxm_sdk_format_result(rc));
                break;
            }
#endif

            /* re-initialize the table parameters */
            verTabVer(pService) = SXM_WBMD_INVALID_CURR_VER;
            verTabState(pService) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
            verDefTabVer(pService) = SXM_WBMD_INVALID_CURR_VER;
            verDefTabState(pService) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;

#if SXM_USE_WBMD_EXT_IP
            /* re-initialize the table parameters */
            extVerTabVer(pService) = SXM_WBMD_INVALID_CURR_VER;
            extVerTabState(pService) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
            extVerDefTabVer(pService) = SXM_WBMD_INVALID_CURR_VER;
            extVerDefTabState(pService) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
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
            /* initialize the table parameters */
            /* CAROUSEL 1 - data entry, data section pointers for top of structure */
            pService->pWbmdVerTab =
                (WbmdVerTab *)sxm_cfile_base_section(&pService->pCycleData->sFileRoot,
                                                     WBMD_VER_SECTION_TAB_OFFSET);

            /* CAROUSEL 0 - definition entry table */
            pService->pWbmdVerDefTab =
                (WbmdDefTable *)sxm_cfile_base_section(&pService->pCycleData->sFileRoot,
                                                       WBMD_VER_SECTION_DEF_OFFSET);

#if SXM_USE_WBMD_EXT_IP
            /* initialize the extended table parameters */
            /* CAROUSEL 1 - extended data entry, data section pointers for top of structure */
            pService->pWbmdExtVerTab =
                (WbmdExtVerTab *)sxm_cfile_base_section(&pService->pCycleData->sFileRoot,
                                                     WBMD_EXT_VER_SECTION_TAB_OFFSET);
            
            /* CAROUSEL 0 - extende definition entry table */
            pService->pWbmdExtVerDefTab =
                (WbmdDefTable *)sxm_cfile_base_section(&pService->pCycleData->sFileRoot,
                                                       WBMD_EXT_VER_SECTION_DEF_OFFSET);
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
 * This private function to commit WBMD version cycle file sections.
 *
 * \param[out] pStat I/O statistics if requested
 *
 * \note  The requested section is written to disk, the section
 *        values are updated in the root block, and the root block is the
 *        written.
 *
 * \retval SXM_E_PIPE  Unable to commit C-File.
 * \retval SXM_E_OK    Data has been written to file system successfully.
 * \retval SXM_E_PIPE  Error writing SXi data to file system
 *
 ******************************************************************************/
int sxm_wbmd_ver_cfile_commit(WbmdVerServiceType *pService, SXMIOStat *pStat)
{
    INT32 rc = SXM_E_OK, num;
    const UINT8 sections_update = pService->wbmdVerCycleSectionUpdate;

    /****************************/
    /* VERSION TABLE            */
    /****************************/
    /* does the version table need saving ? */
    if (ISBITSET(pService->wbmdVerCycleSectionUpdate, WBMD_VER_SECTION_TAB_OFFSET)) {
        /* event table need updating */
        num = sxm_cfile_secure(pService->pCycle,&pService->pCycleData->sFileRoot,
                               WBMD_VER_SECTION_TAB_OFFSET, pStat);
        if (num <= 0) {
            ERROR_PKT("unable to store version C-File section.");
            BITCLRT(byte, pService->wbmdVerCycleSectionUpdate, WBMD_VER_SECTION_TAB_OFFSET);
        }
    }
 
    /****************************/
    /* VERSION DEFINTION TABLE  */
    /****************************/
    /* does the event definition table need saving ? */
    if (ISBITSET(pService->wbmdVerCycleSectionUpdate, WBMD_VER_SECTION_DEF_OFFSET)) {
        /* event definition table need updating */
        num = sxm_cfile_secure(pService->pCycle,&pService->pCycleData->sFileRoot,
                               WBMD_VER_SECTION_DEF_OFFSET, pStat);
        if (num <= 0) {
            ERROR_PKT("unable to store version C-File section.");
            BITCLRT(byte, pService->wbmdVerCycleSectionUpdate, WBMD_VER_SECTION_DEF_OFFSET);
        }
    }


#if SXM_USE_WBMD_EXT_IP
    /****************************/
    /*  EXTENDED VERSION TABLE  */
    /****************************/
    /* does the version table need saving ? */
    if (ISBITSET(pService->wbmdVerCycleSectionUpdate, WBMD_EXT_VER_SECTION_TAB_OFFSET)) {
        /* event table need updating */
        num = sxm_cfile_secure(pService->pCycle,&pService->pCycleData->sFileRoot,
                               WBMD_EXT_VER_SECTION_TAB_OFFSET, pStat);
        if (num <= 0) {
            ERROR_PKT("unable to store version C-File section.");
            BITCLRT(byte, pService->wbmdVerCycleSectionUpdate, WBMD_EXT_VER_SECTION_TAB_OFFSET);
        }
    }
 
    /*************************************/
    /* EXTENDED VERSION DEFINTION TABLE  */
    /*************************************/
    /* does the event definition table need saving ? */
    if (ISBITSET(pService->wbmdVerCycleSectionUpdate, WBMD_EXT_VER_SECTION_DEF_OFFSET)) {
        /* event definition table need updating */
        num = sxm_cfile_secure(pService->pCycle,&pService->pCycleData->sFileRoot,
                               WBMD_EXT_VER_SECTION_DEF_OFFSET, pStat);
        if (num <= 0) {
            ERROR_PKT("unable to store version C-File section.");
            BITCLRT(byte, pService->wbmdVerCycleSectionUpdate, WBMD_EXT_VER_SECTION_DEF_OFFSET);
        }
    }
#endif

    /***********************************/
    /* SAVING ROOT                     */
    /***********************************/
    /* safety check on the section total counts before saving root */
    if (pService->wbmdVerCycleSectionUpdate != 0) {
        num = sxm_cfile_commit(pService->pCycle, &pService->pCycleData->sFileRoot, pStat);

        if (num <= 0) {
            ERROR_PKT("unable to commit version C-File.");
            rc = SXM_E_PIPE;
        }
    }

    if (sections_update != pService->wbmdVerCycleSectionUpdate) {
        rc = SXM_E_PIPE;
    }
    
    pService->wbmdVerCycleSectionUpdate ^= sections_update;

    return rc;
}

/*****************************************************************************//**
 * Internal wbmd version service start.
 *
 * This function handles initializing wbmd version service.
 *
 * \param[in] pService   Pointer to the service structure.
 *
 * \retval SXM_E_OK     Startup complete.
 * \retval SXM_E_INVAL  Invalid/undefined service pointer provided.
 *
 ********************************************************************************/
INT32 sxm_wbmd_ver_protocol_start(WbmdVerServiceType *pService) {

    INT32 rc;

    /* validation of the service pointer */
    if (pService == NULL) {
        rc = SXM_E_INVAL;
    }
    else {
        /* Open C file */
        rc = sxm_wbmd_ver_cfile_open(pService);
        if (rc == SXM_E_OK) {
            /* default to no sections to save */
            pService->wbmdVerCycleSectionUpdate = 0;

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
 * Internal wbmd version service stop.
 *
 * This function handles stopping wbmd version service.
 *
 ********************************************************************************/
void sxm_wbmd_ver_protocol_stop(WbmdVerServiceType *pService) {

    /* Stop service access */
    service = NULL;

    /* cycle file */
    if (pService->pCycle != NULL) {
        /* commit this database table */
        if (sxm_wbmd_ver_cfile_commit(pService, NULL) != SXM_E_OK) {
            ERROR_PKT("Unable to store C-File.");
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
 * This function parses data from the version table from CARID 1 
 * 
 * This function parses data from the event table. 
 *
 * \param[in]  pkt           Pointer to a buffer containing raw received data.
 * \param[out] pwbmdVerTemp   Version data.
 * \param[out] pWbmdVerDefTab Version table definition
 *
 ********************************************************************************/
static INT32 sxm_wbmd_ver_table_parse(SXMBitBuff *pkt, SXM_WBMD_VER *pwbmdVerTemp, WbmdDefTable *pWbmdVerDefTab) {

    INT32 rc = SXM_E_OK;
    INT32 labelCount = 0;

    ENTER_PKT("");

    /* clear out the temp storage */
    memset(pwbmdVerTemp,0,sizeof(WbmdVerTab));

    /* defensive programming if no data in packet */
    if (pkt->e <= pkt->b) {
        ERROR_PKT("Version Table: no data in the Access Unit");
        rc = SXM_E_ERROR;
    }

    /* decode version numbers, number of fields to decode is based on the Table Definition
      received on CARID0 */
    for (labelCount = 0; (labelCount < pWbmdVerDefTab->lbno) &&  (pkt->err == 0) && (rc == SXM_E_OK); labelCount++) {
        /* decode each field based on its Metadata ID (MI) in the Table Definition */
        switch (pWbmdVerDefTab->label[labelCount].lbid) {
           
           /****************************/
           /* MI-0: Category           */
           /****************************/
           case WBMD_VER_CAT_MI:
               if (FLAG()) {
                   rc = NEXT_TDS(&pwbmdVerTemp->catVer,
                                 sizeof(UINT16), 0,
                                 &pWbmdVerDefTab->label[labelCount]);
                   if (rc != SXM_E_OK) {
                       ERROR_PKT("Invalid CAT VER Field");
                       break;
                   } 
                   BITSET(pwbmdVerTemp->valid,WBMD_VER_CAT_VALID);
               }
               else {
                   /* mandatory field missing */
                   ERROR_PKT("Missing mandatory CAT VER Field");
                   rc = SXM_E_ERROR;
               }
               break;
           
            /****************************/
            /* MI-1: Category Member    */
            /****************************/
            case WBMD_VER_CAT_MEM_MI:
                if (FLAG()) {
                    rc = NEXT_TDS(&pwbmdVerTemp->catMemVer,
                                  sizeof(UINT16), 0,
                                  &pWbmdVerDefTab->label[labelCount]);
                    if (rc != SXM_E_OK) {
                        ERROR_PKT("Invalid CAT MEM VER Field");
                        break;
                    }
                    BITSET(pwbmdVerTemp->valid,WBMD_VER_CAT_MEM_VALID);
                }
                else {
                    /* mandatory field missing */
                    ERROR_PKT("Missing mandatory CAT MEM VER Field");
                    rc = SXM_E_ERROR;
                }
                break;
            
            /****************************/
            /* MI-2: Category Phonetics */
            /****************************/
            case WBMD_VER_CAT_PHON_MI:
                if (FLAG()) {
                    rc = NEXT_TDS(&pwbmdVerTemp->catPhonVer,
                                  sizeof(UINT16), 0,
                                  &pWbmdVerDefTab->label[labelCount]);
                    if (rc != SXM_E_OK) {
                        ERROR_PKT("Invalid CAT PHON VER Field");
                        break;
                    }
                    BITSET(pwbmdVerTemp->valid,WBMD_VER_CAT_PHON_VALID);
                }
                else {
                    /* mandatory field missing */
                    ERROR_PKT("Missing mandatory CAT PHON VER Field");
                    rc = SXM_E_ERROR;
                }
                break;
            
            /****************************/
            /* MI-3: Channel            */
            /****************************/
             case WBMD_VER_CHN_MI:
                 if (FLAG()) {
                     rc = NEXT_TDS(&pwbmdVerTemp->chVer,
                                   sizeof(UINT16), 0,
                                   &pWbmdVerDefTab->label[labelCount]);
                     if (rc != SXM_E_OK) {
                         ERROR_PKT("Invalid CH VER Field");
                         break;
                     }
                     BITSET(pwbmdVerTemp->valid,WBMD_VER_CHN_VALID);
                 }
                 else {
                     /* mandatory field missing */
                     ERROR_PKT("Missing mandatory CH VER Field");
                     rc = SXM_E_ERROR;
                 }
                 break;

           /****************************/
           /* MI-4: Channel Phonetics  */
           /****************************/
            case WBMD_VER_CHN_PHON_MI:
                if (FLAG()) {
                    rc = NEXT_TDS(&pwbmdVerTemp->chPhonVer,
                                  sizeof(UINT16), 0,
                                  &pWbmdVerDefTab->label[labelCount]);
                    if (rc != SXM_E_OK) {
                        ERROR_PKT("Invalid CH PHON VER Field");
                        break;
                    }
                    BITSET(pwbmdVerTemp->valid,WBMD_VER_CHN_PHON_VALID);
                }
                else {
                    /* mandatory field missing */
                    ERROR_PKT("Missing mandatory CH PHON VER Field");
                    rc = SXM_E_ERROR;
                }
                break;

           /****************************/
           /* MI-5: City               */
           /****************************/
            case WBMD_VER_CITY_MI:
                if (FLAG()) {
                    rc = NEXT_TDS(&pwbmdVerTemp->cityVer,
                                  sizeof(UINT16), 0,
                                  &pWbmdVerDefTab->label[labelCount]);
                    if (rc != SXM_E_OK) {
                        ERROR_PKT("Invalid CITY VER Field");
                        break;
                    }
                    BITSET(pwbmdVerTemp->valid,WBMD_VER_CITY_VALID);
                }
                else {
                    /* mandatory field missing */
                    ERROR_PKT("Missing mandatory CITY VER Field");
                    rc = SXM_E_ERROR;
                }
                break;

           /****************************/
           /* MI-6: City Phonetics     */
           /****************************/
            case WBMD_VER_CITY_PHON_MI:
                if (FLAG()) {
                    rc = NEXT_TDS(&pwbmdVerTemp->cityPhonVer,
                                  sizeof(UINT16), 0,
                                  &pWbmdVerDefTab->label[labelCount]);
                    if (rc != SXM_E_OK) {
                        ERROR_PKT("Invalid CITY PHON VER Field");
                        break;
                    }
                    BITSET(pwbmdVerTemp->valid,WBMD_VER_CITY_PHON_VALID);
                }
                else {
                    /* mandatory field missing */
                    ERROR_PKT("Missing mandatory CITY PHON VER Field");
                    rc = SXM_E_ERROR;
                }
                break;

            /****************************/
            /* MI-7: League             */
            /****************************/
             case WBMD_VER_LEAGUE_MI:
                 if (FLAG()) {
                     rc = NEXT_TDS(&pwbmdVerTemp->leagueVer,
                                   sizeof(UINT16), 0,
                                   &pWbmdVerDefTab->label[labelCount]);
                     if (rc != SXM_E_OK) {
                         ERROR_PKT("Invalid LEAGUE VER Field");
                         break;
                     }
                     BITSET(pwbmdVerTemp->valid,WBMD_VER_LEAGUE_VALID);
                 }
                 else {
                     /* mandatory field missing */
                     ERROR_PKT("Missing mandatory LEAGUE VER Field");
                     rc = SXM_E_ERROR;
                 }
                 break;

           /****************************/
           /* MI-8: League Phonetics   */
           /****************************/
            case WBMD_VER_LEAGUE_PHON_MI:
                if (FLAG()) {
                    rc = NEXT_TDS(&pwbmdVerTemp->leaguePhonVer,
                                  sizeof(UINT16), 0,
                                  &pWbmdVerDefTab->label[labelCount]);
                    if (rc != SXM_E_OK) {
                        ERROR_PKT("Invalid LEAGUE PHON VER Field");
                        break;
                    }
                    BITSET(pwbmdVerTemp->valid,WBMD_VER_LEAGUE_PHON_VALID);
                }
                else {
                    /* mandatory field missing */
                    ERROR_PKT("Missing mandatory LEAGUE PHON VER Field");
                    rc = SXM_E_ERROR;
                }
                break;

            /****************************/
            /* MI-9: Team               */
            /****************************/
             case WBMD_VER_TEAM_MI:
                 if (FLAG()) {
                     rc = NEXT_TDS(&pwbmdVerTemp->teamVer,
                                   sizeof(UINT16), 0,
                                   &pWbmdVerDefTab->label[labelCount]);
                     if (rc != SXM_E_OK) {
                         ERROR_PKT("Invalid TEAM VER Field");
                         break;
                     }
                     BITSET(pwbmdVerTemp->valid,WBMD_VER_TEAM_VALID);
                 }
                 else {
                     /* mandatory field missing */
                     ERROR_PKT("Missing mandatory TEAM VER Field");
                     rc = SXM_E_ERROR;
                 }
                 break;

           /****************************/
           /* MI-10: Team Phonetics    */
           /****************************/
           case WBMD_VER_TEAM_PHON_MI:
               if (FLAG()) {
                   rc = NEXT_TDS(&pwbmdVerTemp->teamPhonVer,
                                 sizeof(UINT16), 0,
                                 &pWbmdVerDefTab->label[labelCount]);
                   if (rc != SXM_E_OK) {
                       ERROR_PKT("Invalid TEAM PHON VER Field");
                       break;
                   }
                   BITSET(pwbmdVerTemp->valid,WBMD_VER_TEAM_PHON_VALID);
               }
               else {
                   /* mandatory field missing */
                   ERROR_PKT("Missing mandatory TEAM PHON VER Field");
                   rc = SXM_E_ERROR;
               }
               break;

            /****************************/
            /* MI-11: Logo Category     */
            /****************************/
             case WBMD_VER_LOGO_CAT_MI:
                 if (FLAG()) {
                     rc = NEXT_TDS(&pwbmdVerTemp->logoCatVer,
                                   sizeof(UINT16), 0,
                                   &pWbmdVerDefTab->label[labelCount]);
                     if (rc != SXM_E_OK) {
                         ERROR_PKT("Invalid CAT LOGO VER Field");
                         break;
                     }
                     BITSET(pwbmdVerTemp->valid,WBMD_VER_LOGO_CAT_VALID);
                 }
                 else {
                     /* mandatory field missing */
                     ERROR_PKT("Missing mandatory CAT LOGO VER Field");
                     rc = SXM_E_ERROR;
                 }
                 break;

           /****************************/
           /* MI-12: Logo Channel      */
           /****************************/
            case WBMD_VER_LOGO_CH_MI:
                if (FLAG()) {
                    rc = NEXT_TDS(&pwbmdVerTemp->logoChVer,
                                  sizeof(UINT16), 0,
                                  &pWbmdVerDefTab->label[labelCount]);
                    if (rc != SXM_E_OK) {
                        ERROR_PKT("Invalid CHN LOGO VER Field");
                        break;
                    }
                    BITSET(pwbmdVerTemp->valid,WBMD_VER_LOGO_CH_VALID);
                }
                else {
                    /* mandatory field missing */
                    ERROR_PKT("Missing mandatory CHN LOGO VER Field");
                    rc = SXM_E_ERROR;
                }
                break;

           /******************************/
           /* MI-13: Logo Super Category */
           /******************************/
            case WBMD_VER_LOGO_SUPER_CAT_MI:
                if (FLAG()) {
                    rc = NEXT_TDS(&pwbmdVerTemp->logoSuperCatVer,
                                  sizeof(UINT16), 0,
                                  &pWbmdVerDefTab->label[labelCount]);
                    if (rc != SXM_E_OK) {
                        ERROR_PKT("Invalid SUPER CAT LOGO VER  Field");
                        break;
                    }
                    BITSET(pwbmdVerTemp->valid,WBMD_VER_LOGO_SUPER_CAT_VALID);
                }
                else {
                    /* mandatory field missing */
                    ERROR_PKT("Missing mandatory SUPER CAT LOGO VER Field");
                    rc = SXM_E_ERROR;
                }
                break;

                /*******************************/
                /* MI-14: HQ Logo Category     */
                /*******************************/
            case WBMD_VER_HQ_LOGO_CAT_MI:
                if (FLAG()) {
                    rc = NEXT_TDS(&pwbmdVerTemp->logoHqCatVer,
                                  sizeof(UINT16), 0,
                                  &pWbmdVerDefTab->label[labelCount]);
                    if (rc != SXM_E_OK) {
                        ERROR_PKT("Invalid CAT HQ LOGO VER Field");
                        break;
                    }
                    BITSET(pwbmdVerTemp->valid, WBMD_VER_HQ_LOGO_CAT_VALID);
                } else {
                    /* mandatory field missing */
                    ERROR_PKT("Missing mandatory  CAT HQ LOGO VER Field");
                    rc = SXM_E_ERROR;
                }
                break;

                /*******************************/
                /* MI-15: HQ Logo Channel      */
                /*******************************/
            case WBMD_VER_HQ_LOGO_CH_MI:
                if (FLAG()) {
                    rc = NEXT_TDS(&pwbmdVerTemp->logoHqChVer,
                                  sizeof(UINT16), 0,
                                  &pWbmdVerDefTab->label[labelCount]);
                    if (rc != SXM_E_OK) {
                        ERROR_PKT("Invalid CHN HQ LOGO VER Field");
                        break;
                    }
                    BITSET(pwbmdVerTemp->valid, WBMD_VER_HQ_LOGO_CH_VALID);
                } else {
                    /* mandatory field missing */
                    ERROR_PKT("Missing mandatory CHN HQ LOGO VER Field");
                    rc = SXM_E_ERROR;
                }
                break;

                /*********************************/
                /* MI-16: HQ Logo Super Category */
                /*********************************/                       
            case WBMD_VER_HQ_LOGO_SUPER_CAT_MI:
                if (FLAG()) {
                    rc = NEXT_TDS(&pwbmdVerTemp->logoHqSuperCatVer,
                                  sizeof(UINT16), 0,
                                  &pWbmdVerDefTab->label[labelCount]);
                    if (rc != SXM_E_OK) {
                        ERROR_PKT("Invalid SUPER CAT HQ LOGO VER  Field");
                        break;
                    }
                    BITSET(pwbmdVerTemp->valid, WBMD_VER_HQ_LOGO_SUPER_CAT_VALID);
                } else {
                    /* mandatory field missing */
                    ERROR_PKT("Missing mandatory SUPER CAT HQ LOGO VER Field");
                    rc = SXM_E_ERROR;
                }
                break;

           /************************************/
           /* MI-Unknown for this code version */
           /************************************/
           default:
                /* not known entry need to skip */
                rc = SKIP_TDS(&(pWbmdVerDefTab->label[labelCount]));
                if (rc != SXM_E_OK) {
                    ERROR_PKT("Error while skipping Unknown Label ID: %u (%s)",
                              pWbmdVerDefTab->label[labelCount].lbid,
                              sxm_sdk_format_result(rc));
                    break;
                }
                DEBUG_PKT("Skipped unknown Label ID %u",
                          pWbmdVerDefTab->label[labelCount].lbid);
                break;
       }
    }

    if (((pkt->err != 0) || (rc != SXM_E_OK)) && (labelCount > 0)) {
        ERROR_PKT("Version Table Entry parsing error, label[%u] mi: %d",
            labelCount - 1, pWbmdVerDefTab->label[labelCount - 1].lbid);
    }

    LEAVE_PKT("%s", sxm_sdk_format_result(rc));

    return rc;
}


/*****************************************************************************//**
 * This function parses data from the extended version table from CARID 1 
 * 
 * This function parses data from the event table. 
 *
 * \param[in]  pkt           Pointer to a buffer containing raw received data.
 * \param[out] pwbmdExtVerTemp   Version data.
 * \param[out] pWbmdExtVerDefTab Version table definition
 *
 ********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
static INT32 sxm_wbmd_ext_ver_table_parse(SXMBitBuff *pkt, SXM_WBMD_EXT_VER *pwbmdExtVerTemp, WbmdDefTable *pWbmdExtVerDefTab) {

    INT32 rc = SXM_E_OK;
    INT32 labelCount = 0;

    ENTER_PKT("");

    /* clear out the temp storage */
    memset(pwbmdExtVerTemp,0,sizeof(WbmdExtVerTab));

    /* defensive programming if no data in packet */
    if (pkt->e <= pkt->b) {
        ERROR_PKT("Extended Version Table: no data in the Access Unit");
        rc = SXM_E_ERROR;
    }

    /* decode version numbers, number of fields to decode is based on the Table Definition
      received on CARID0 */
    for (labelCount = 0; (labelCount < pWbmdExtVerDefTab->lbno) &&  (pkt->err == 0) && (rc == SXM_E_OK); labelCount++) {
        /* decode each field based on its Metadata ID (MI) in the Table Definition */
        switch (pWbmdExtVerDefTab->label[labelCount].lbid) {
           
           /****************************/
           /* MI-0: INTEGRATED VERSION  */
           /****************************/
           case WBMD_EXT_VER_INTEGRATED_MI:
               if (FLAG()) {
                   rc = NEXT_TDS(&pwbmdExtVerTemp->IntegratedVer,
                                 sizeof(UINT16), 0,
                                 &pWbmdExtVerDefTab->label[labelCount]);
                   if (rc != SXM_E_OK) {
                       ERROR_PKT("Invalid Integrated Version Field");
                       break;
                   } 
                   BITSET(pwbmdExtVerTemp->valid,WBMD_EXT_VER_INTEGRATED_VALID);
               }
               else {
                   /* mandatory field missing */
                   ERROR_PKT("Missing mandatory Integrated Version Field");
                   rc = SXM_E_ERROR;
               }
               break;
           
            /****************************/
            /* MI-1: Ext Category Member    */
            /****************************/
            case WBMD_EXT_VER_CAT_MEM_MI:
                if (FLAG()) {
                    rc = NEXT_TDS(&pwbmdExtVerTemp->extCatMemVer,
                                  sizeof(UINT16), 0,
                                  &pWbmdExtVerDefTab->label[labelCount]);
                    if (rc != SXM_E_OK) {
                        ERROR_PKT("Invalid EXT CAT MEM VER Field");
                        break;
                    }
                    BITSET(pwbmdExtVerTemp->valid,WBMD_EXT_VER_CAT_MEM_VALID);
                }
                else {
                    /* mandatory field missing */
                    ERROR_PKT("Missing mandatory EXT CAT MEM VER Field");
                    rc = SXM_E_ERROR;
                }
                break;
            
            /****************************/
            /* MI-2: Ext Channel Version      */
            /****************************/
            case WBMD_EXT_VER_CHN_MI:
                if (FLAG()) {
                    rc = NEXT_TDS(&pwbmdExtVerTemp->extChVer,
                                  sizeof(UINT16), 0,
                                  &pWbmdExtVerDefTab->label[labelCount]);
                    if (rc != SXM_E_OK) {
                        ERROR_PKT("Invalid EXT CHN VER Field");
                        break;
                    }
                    BITSET(pwbmdExtVerTemp->valid,WBMD_EXT_VER_CHN_VALID);
                }
                else {
                    /* mandatory field missing */
                    ERROR_PKT("Missing mandatory EXT CHN VER Field");
                    rc = SXM_E_ERROR;
                }
                break;
            

           /************************************/
           /* MI-Unknown for this code version */
           /************************************/
           default:
                /* not known entry need to skip */
                rc = SKIP_TDS(&(pWbmdExtVerDefTab->label[labelCount]));
                if (rc != SXM_E_OK) {
                    ERROR_PKT("Error while skipping Unknown Label ID: %u (%s)",
                              pWbmdExtVerDefTab->label[labelCount].lbid,
                              sxm_sdk_format_result(rc));
                    break;
                }
                DEBUG_PKT("Skipped unknown Label ID %u",
                          pWbmdExtVerDefTab->label[labelCount].lbid);
                break;
       }
    }

    if (((pkt->err != 0) || (rc != SXM_E_OK)) && (labelCount > 0)) {
        ERROR_PKT("Extended Version Table Entry parsing error, label[%u] mi: %d",
            labelCount - 1, pWbmdExtVerDefTab->label[labelCount - 1].lbid);
    }

    LEAVE_PKT("%s", sxm_sdk_format_result(rc));

    return rc;
}
#endif

/*****************************************************************************//**
 * Notifies the listener via the request callback if it has been set
 *
 ********************************************************************************/
static void sxm_wbmd_ver_notify(void) {
    if (service->ds.request != NULL) {
        service->ds.request(SXM_WBMD_TYPE_VER_UPDATED,
                            SXM_WBMD_BUILD_PARAM(verTabVer(service), 0));
    }
    return;
}

/*****************************************************************************//**
 * Notifies the listener via the request callback if it has been set
 *
 ********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
static void sxm_wbmd_ext_ver_notify(void) {
    if ((service->ds.request != NULL) && (sxm_wbmd_get_ext_control() == SXM_SDK_DECODE_SAT_AND_IP_TABLES)) {
        service->ds.request(SXM_WBMD_TYPE_EXT_VER_UPDATED,
                            SXM_WBMD_BUILD_PARAM(extVerTabVer(service), 0));
    }
    return;
}
#endif

/*****************************************************************************//**
 * Internal wbmd version service request.
 * 
 * This function handles request callback indication pointer.
 *
 * \param[in] request request callback
 * \param[in] filter the filter
 *
 ********************************************************************************/
void sxm_wbmd_ver_protocol_request(SXMWBMDRequestCallback request,  UINT8 filter) {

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
void sxm_wbmd_ver_protocol_notify_current(void) {
    if (verTabVer(service) != SXM_WBMD_INVALID_CURR_VER) {
        sxm_wbmd_ver_notify();

#if SXM_USE_WBMD_EXT_IP
        sxm_wbmd_ext_ver_notify();
#endif

    }
    return;
}

/*****************************************************************************//**
 * Internal wbmd version service request.
 * 
 * This function handles request callback indication pointer.
 *
 * \param[out] ret current version information
 *
 ********************************************************************************/
void sxm_wbmd_ver_protocol_extract(SXM_WBMD_VER *ret) {

    /* protect shared memory */
    LOCK(service->service_mutex); 

    /* get the version data */
    *ret = service->pWbmdVerTab->ver;

    /* protect shared memory */
    UNLOCK(service->service_mutex);
    return;
}


/*****************************************************************************//**
 * Internal wbmd extended version service request.
 * 
 * This function handles request callback indication pointer.
 *
 * \param[out] ret current version information
 *
 ********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
void sxm_wbmd_ext_ver_protocol_extract(SXM_WBMD_EXT_VER *ret) {

    /* protect shared memory */
    LOCK(service->service_mutex); 

    /* get the version data */
    *ret = service->pWbmdExtVerTab->extVer;

    /* protect shared memory */
    UNLOCK(service->service_mutex);
    return;
}
#endif

/*****************************************************************************//**
 * Process the WBMD version table definition
 * 
 * This function process the WBMD version table definition. 
 * 
 * \param[int] pkt associated with the AU instance of the BitBuff
 *
 ********************************************************************************/
void sxm_wbmd_ver_table_def_au(SXMBitBuff *pkt){

    /****************************/
    /* VERSION DEFINTION TABLE  */
    /****************************/
    /* Is the event table service active ? */
    if (service == NULL) {
        /* not active */
        ERROR_PKT("Service table definition missing");
    }
    /* Is the version definition table missing ?*/
    else if (service->pWbmdVerDefTab == NULL) {
        ERROR_PKT("Service table definition missing");
    }
    else {
        /* process the category definition table */
        int rc = sxm_wbmd_util_table_def_au(pkt, service->pWbmdVerDefTab);
        if (SXM_E_OK == rc) {

            /* Is it a new version definition table ? */
            if (verDefTabVer(service) != service->pWbmdVerDefTab->tdver) {
                /* update the new version number */
                verDefTabVer(service) = service->pWbmdVerDefTab->tdver;
                verDefTabState(service) = SXM_WBMD_TABLE_STATE_AVAIL;

                /* new version definition table, need to update C file */
                BITSET(service->wbmdVerCycleSectionUpdate, WBMD_VER_SECTION_DEF_OFFSET);

                SXM_WBMD_LOG_VERSION_DEFINITION_DATA_COMPLETE(service->pWbmdVerDefTab->tdver);
            }
        }
        else {
            ERROR_PKT("Version table definition processing failed");
        }
    }

    return;
}


/*****************************************************************************//**
 * Process the WBMD extended version table definition
 * 
 * This function process the WBMD version table definition. 
 * 
 * \param[int] pkt associated with the AU instance of the BitBuff
 *
 ********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
void sxm_wbmd_ext_ver_table_def_au(SXMBitBuff *pkt){

    /************************************/
    /* EXTENDED VERSION DEFINTION TABLE  */
    /************************************/
    /* Is the version table service active ? */
    if (service == NULL) {
        /* not active */
        ERROR_PKT("Service table definition missing");
    }
    /* Is the version definition table missing ?*/
    else if (service->pWbmdExtVerDefTab == NULL) {
        ERROR_PKT("Service table definition missing");
    }
    else {
        /* process the category definition table */
        int rc = sxm_wbmd_util_table_def_au(pkt, service->pWbmdExtVerDefTab);
        if (SXM_E_OK == rc) {

            /* Is it a new version definition table ? */
            if (extVerDefTabVer(service) != service->pWbmdExtVerDefTab->tdver) {
                /* update the new version number */
                extVerDefTabVer(service) = service->pWbmdExtVerDefTab->tdver;
                extVerDefTabState(service) = SXM_WBMD_TABLE_STATE_AVAIL;

                /* new version definition table, need to update C file */
                BITSET(service->wbmdVerCycleSectionUpdate, WBMD_EXT_VER_SECTION_DEF_OFFSET);

                SXM_WBMD_LOG_EXT_VERSION_DEFINITION_DATA_COMPLETE(service->pWbmdExtVerDefTab->tdver);
            }
        }
        else {
            ERROR_PKT("Extended Version table definition processing failed");
        }
    }

    return;
}
#endif

/*****************************************************************************//**
 * Process the WBMD version table data
 * 
 * This function process the WBMD version table data. 
 *
 * \param  pkt    Pointer to a buffer containing raw received data.
 * 
 ********************************************************************************/
void sxm_wbmd_ver_table_entry_au(SXMBitBuff *pkt) {

    WbmdAuHeader auHdr;
    SXMStatus status;
    int rc = SXM_E_OK;
    /****************************/
    /* VERSION TABLE            */
    /****************************/
    do {

        /* Is the version table service active ? */
        if (service == NULL) {
            /* not active */
            ERROR_PKT("Service is not started");
            break;
        }

        /* Is the version definition table missing ?*/
        if (service->pWbmdVerDefTab == NULL) {
            ERROR_PKT("Service table definition is missing");
            break;
        }

        /* Get the table definition version number, table definition structure is transmitted in 
        carousel 0 (TDS definition carousel) */
        NEXT_TO(UINT8, auHdr.tdver, SXM_WBMD_TDVER_SIZE);
        if (pkt->err != 0) {
            ERROR_PKT("Failed to read TDVER");
            break;
        }
        DEBUG_PKT("tdver: %u", auHdr.tdver);

        /* does the table definition version transmitted in carousel 0 (TDS definition carousel) matches 
        the version number transmitted in carousel 1 (TDS data carousel)*/
        if (auHdr.tdver != verDefTabVer(service)) {
            WARN_PKT("Version Table Definition Version (%u)"
                     " != Table Entry Definition Version (%u)",
                     service->pWbmdVerDefTab->tdver, auHdr.tdver);
            break;
        }

        /* table definition number matches, lets continue process the data carousel. */
        /* check for atomic fields */
        if (!FLAG()) {
            ERROR_PKT("Version Table Entry extended AU fields are missing, tdver: %u",
                      auHdr.tdver);
            break;
        }

        /* parse au parameters */
        rc = sxm_wbmd_util_parse_au_param(pkt, &auHdr);
        if (SXM_E_OK != rc) {
            ERROR_PKT("Unable to parse Version Table Entry AU header, tdver: %u", auHdr.tdver);
            break;
        }

        DEBUG_PKT("Version Table Entry: "
            "tdver: %u, tabver: %u, entct: %u, ctsize: %u, autot: %u, auct: %u",
            auHdr.tdver, auHdr.tabver, auHdr.entct, auHdr.ctsize, auHdr.autot, auHdr.auct);

        /* Is data table version number different than what is currently active */
        if ((verTabState(service) == SXM_WBMD_TABLE_STATE_AVAIL) && (auHdr.tabver == verTabVer(service))) {
            /* table version same as what is in memory */
            DEBUG_PKT("AU Header table version same as in memory,"
                      " tdver: %d, tabver: %u", auHdr.tdver, auHdr.tabver);
            break;
        }

        /* ASSUMPTION: all version table transmitted in one AU */
        if (auHdr.autot == 1) {

            /* clear all the category table and super category table */
            verTabVer(service) = SXM_WBMD_INVALID_CURR_VER;
            verTabState(service) = SXM_WBMD_TABLE_STATE_COLLECTING;
            memset(&service->wbmdVerTabTemp.ver,0,sizeof(SXM_WBMD_VER));

            /* all data in one AU, no need collect more AUs to complete the category table */
            rc = sxm_wbmd_ver_table_parse(pkt, &service->wbmdVerTabTemp.ver, service->pWbmdVerDefTab);
            if (rc == SXM_E_OK) {

                /* protect shared table with higher level API */
                LOCK(service->service_mutex);

                /* got new table, save it -- hence got new version */
                service->pWbmdVerTab->ver = service->wbmdVerTabTemp.ver;
                verTabVer(service) = auHdr.tabver;
                verTabState(service) = SXM_WBMD_TABLE_STATE_AVAIL;

                /* new version definition table, need to update C file */
                BITSET(service->wbmdVerCycleSectionUpdate, WBMD_VER_SECTION_TAB_OFFSET);

                /* protect shared table with higher level API */
                UNLOCK(service->service_mutex);

                /* inform the category subservice of the version numbers */
                sxm_wbmd_ver_cat_notify_version(&service->wbmdVerTabTemp.ver);
                sxm_wbmd_ver_ch_notify_version(&service->wbmdVerTabTemp.ver);
#if SXM_USE_CCLOGO
                if ((sxm_cclogo_status(&status) == SXM_E_OK) && status.service == SXM_SERVICE_OK) {
                    sxm_cclogo_notify_version(&service->wbmdVerTabTemp.ver);
                }
#endif
#if SXM_USE_PHONETICS
                if ((sxm_phn_status(&status) == SXM_E_OK) && status.service == SXM_SERVICE_OK) {
                    sxm_phn_notify_version(&service->wbmdVerTabTemp.ver);
                }
#endif
#if (SXM_USE_GMD)
                sxm_gmd_notify_version(&service->wbmdVerTabTemp.ver);
#endif
#if (SXM_USE_GEN8)
                /* notify HLA service, in case channel attributes changed */
                if ((sxm_hla_audio_status(&status) == SXM_E_OK) && status.service == SXM_SERVICE_OK) {
                    sxm_tm_notify_version(&service->wbmdVerTabTemp.ver);
                }
#endif
                /* let the application know of the version table */
                sxm_wbmd_ver_notify();

                SXM_WBMD_LOG_VERSION_ENTRY_TABLE_DATA_COMPLETE(auHdr.tdver, auHdr.tabver);
            }
            else {
                ERROR_PKT("Version Table Entry processing failed,"
                          " tdver: %u, tabver : %u",
                          auHdr.tdver, auHdr.tabver);
            }
        } else {
             ERROR_PKT("More than one AU for Version Table Entry"
                       " tdver: %u, tabver : %u",
                       auHdr.tdver, auHdr.tabver);
        }

    } while (0);

    return;
}


/*****************************************************************************//**
 * Process the WBMD extended version table data
 * 
 * This function process the WBMD version table data. 
 *
 * \param  pkt    Pointer to a buffer containing raw received data.
 * 
 ********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
void sxm_wbmd_ext_ver_table_entry_au(SXMBitBuff *pkt) {

    WbmdAuHeader auHdr;
    int rc = SXM_E_OK;

    /****************************/
    /* VERSION TABLE            */
    /****************************/
    do {

        /* Is the extended version table service active ? */
        if (service == NULL) {
            /* not active */
            ERROR_PKT("Service is not started");
            break;
        }

        /* Is the extended version definition table missing ?*/
        if (service->pWbmdExtVerDefTab == NULL) {
            ERROR_PKT("Extended version defintion table definition is missing");
            break;
        }

        /* Get the table definition version number, table definition structure is transmitted in 
        carousel 0 (TDS definition carousel) */
        NEXT_TO(UINT8, auHdr.tdver, SXM_WBMD_TDVER_SIZE);
        if (pkt->err != 0) {
            ERROR_PKT("Failed to read TDVER");
            break;
        }
        DEBUG_PKT("tdver: %u", auHdr.tdver);

        /* does the table definition version transmitted in carousel 0 (TDS definition carousel) matches 
        the version number transmitted in carousel 1 (TDS data carousel)*/
        if (auHdr.tdver != extVerDefTabVer(service)) {
            WARN_PKT("Extended Version Table Definition Version (%u)"
                     " != Table Entry Definition Version (%u)",
                     service->pWbmdExtVerDefTab->tdver, auHdr.tdver);
            break;
        }

        /* table definition number matches, lets continue process the data carousel. */
        /* check for atomic fields */
        if (!FLAG()) {
            ERROR_PKT("Extended Version Table Entry extended AU fields are missing, tdver: %u",
                      auHdr.tdver);
            break;
        }

        /* parse au parameters */
        rc = sxm_wbmd_util_parse_au_param(pkt, &auHdr);
        if (SXM_E_OK != rc) {
            ERROR_PKT("Unable to parse Extended Version Table Entry AU header, tdver: %u", auHdr.tdver);
            break;
        }

        DEBUG_PKT("Extended Version Table Entry: "
            "tdver: %u, tabver: %u, entct: %u, ctsize: %u, autot: %u, auct: %u",
            auHdr.tdver, auHdr.tabver, auHdr.entct, auHdr.ctsize, auHdr.autot, auHdr.auct);

        /* Is data table version number different than what is currently active */
        if ((extVerTabState(service) == SXM_WBMD_TABLE_STATE_AVAIL) && (auHdr.tabver == extVerTabVer(service))) {
            /* table version same as what is in memory */
            DEBUG_PKT("AU Header table extended version same as in memory,"
                      " tdver: %d, tabver: %u", auHdr.tdver, auHdr.tabver);
            break;
        }

        /* ASSUMPTION: all version table transmitted in one AU */
        if (auHdr.autot == 1) {

            /* clear all  */
            extVerTabVer(service) = SXM_WBMD_INVALID_CURR_VER;
            extVerTabState(service) = SXM_WBMD_TABLE_STATE_COLLECTING;
            memset(&service->wbmdExtVerTabTemp.extVer,0,sizeof(SXM_WBMD_EXT_VER));

            /* all data in one AU, no need collect more AUs to complete the extended version table */
            rc = sxm_wbmd_ext_ver_table_parse(pkt, &service->wbmdExtVerTabTemp.extVer, service->pWbmdExtVerDefTab);
            if (rc == SXM_E_OK) {

                /* protect shared table with higher level API */
                LOCK(service->service_mutex);

                /* got new table, save it -- hence got new version */
                service->pWbmdExtVerTab->extVer = service->wbmdExtVerTabTemp.extVer;
                extVerTabVer(service) = auHdr.tabver;
                extVerTabState(service) = SXM_WBMD_TABLE_STATE_AVAIL;

                /* new version definition table, need to update C file */
                BITSET(service->wbmdVerCycleSectionUpdate, WBMD_EXT_VER_SECTION_TAB_OFFSET);

                /* protect shared table with higher level API */
                UNLOCK(service->service_mutex);

                /* inform the category subservice of the version numbers */
                sxm_wbmd_ext_ver_cat_notify_version(&service->wbmdExtVerTabTemp.extVer);
#if SXM_USE_NVM_EXT_CH_TABLE    
                /* inform the channel subservice of the version numbers */
                sxm_wbmd_ext_ver_ch_notify_version(&service->wbmdExtVerTabTemp.extVer);
#endif
                /* let the application know of the version table */
                sxm_wbmd_ext_ver_notify();

                SXM_WBMD_LOG_EXT_VERSION_ENTRY_TABLE_DATA_COMPLETE(auHdr.tdver, auHdr.tabver);
            }
            else {
                ERROR_PKT("Extended Version Table Entry processing failed,"
                          " tdver: %u, tabver : %u",
                          auHdr.tdver, auHdr.tabver);
            }
        } else {
             ERROR_PKT("More than one AU for Extended Version Table Entry"
                       " tdver: %u, tabver : %u",
                       auHdr.tdver, auHdr.tabver);
        }

    } while (0);

    return;
}
#endif

#endif
