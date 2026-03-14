/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
* \file sxm_wbmd_flashpad_protocol.c
* \author Eugene Lopatukhin
* \date 6/18/2019
*
* Implementation of an Flahpad Table for the WideBandMetadata Service.
********************************************************************************/

#include <sxm_build.h>

#if SXM_USE_WBMD
#define DEBUG_TAG "wbmd_flashpad"

#include "sxm_wbmd_flashpad_internal.h"
#include "sxm_wbmd_util_internal.h"

/* Special debug macros */
#define SXM_WBMD_FLASHPAD_LOG_DEFINITION_DATA_COMPLETE(_tdver) \
    EVENT_PKT("PROCESSED Flashpad Table Definition (TDVER: %u)", (_tdver))

#define SXM_WBMD_FLASHPAD_LOG_ENTRY(_campaignId) \
    DEBUG_PKT("PROCESSED Flashpad Table Entry (id: %s)", (_campaignId))

#define SXM_WBMD_FLASHPAD_LOG_ENTRY_TABLE_DATA_COMPLETE(_tdver) \
    EVENT_PKT("PROCESSED Flashpad Table Entry (TDVER: %u)", (_tdver))

/* pointer to the service structure for the WBMD Flashpad sub-service */
static FLASHPAD_SERVICE_TYPE *service = NULL;

/* functions for CFile operation */
static void sxm_wbmd_flashpad_def_tab_param_init(FLASHPAD_SERVICE_TYPE *pService);
static void sxm_wbmd_flashpad_tab_instance_init(FLASHPAD_SERVICE_TYPE *pService);


/* reset next table collection */
static void sxm_wbmd_flashpad_table_instance_reset(void);

static INT32 sxm_wbmd_flashpad_table_parse(SXMBitBuff *pkt, UINT16 *entctExtracted, WbmdAuHeader *pAudHdr);

/* qick lookup for which bit to set */
static UINT8 flashpadTextValidBit[] = {
    SXM_WBMD_FLASHPAD_TEXT1_VALID,
    SXM_WBMD_FLASHPAD_TEXT2_VALID,
    SXM_WBMD_FLASHPAD_TEXT3_VALID
};

/*
* A mutex to lock flashpad table access.
*/
static SXMMutex_t datamutex = SXM_PAL_MUTEX_INITIALIZER;

#define FLASHPAD_TABLE_LOCK()    sxm_mutex_lock(&(datamutex))
#define FLASHPAD_TABLE_UNLOCK()  sxm_mutex_unlock(&(datamutex))

#undef  DEBUG_VAR
#define DEBUG_VAR ((pService != NULL) ? (pService->ds.debug_level) : (uint)(-1))


/*****************************************************************************//**
* This function initializes the flashpad table definition parameters
********************************************************************************/
static void sxm_wbmd_flashpad_def_tab_param_init(FLASHPAD_SERVICE_TYPE *pService) {
    /* Initialize the ch table parameter */
    flashpadTabState(pService) = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
    flashpadTabVer(pService) = SXM_WBMD_INVALID_CURR_VER;
    return;
}

/*****************************************************************************//**
* This function initializes the flashpad tables instance
*********************************************************************************/
static void sxm_wbmd_flashpad_tab_instance_init(FLASHPAD_SERVICE_TYPE *pService) {
    /* CAROUSEL 0 - definition entry table */
    pService->flashpadDef =
        (WbmdDefTable *)sxm_cfile_base_section(&pService->pCycleData->sFileRoot,
                                               WBMD_FLASHPAD_SECTION_FLASHPAD_DEF_TAB_OFFSET);
    return;
}

/*****************************************************************************//**
* Internal Flashpad cfile open.
*
* \retval SXM_E_OK     Startup complete.
* \retval SXM_E_PIPE   Failed to open file.
* \retval SXM_E_NOMEM  Memory Allocation Failed.
*
********************************************************************************/
static INT32 sxm_wbmd_flashpad_cfile_open(FLASHPAD_SERVICE_TYPE *pService) {
    INT32 rc = SXM_E_OK;
    SXMCFileValidationResult validationResult = SXM_CFILE_INVALID;

    pService->pCycle = sxm_cfile_open_validated(SXM_WBMD_SERVICE_NAME,
                                                WBMD_FLASHPAD_CYCLE_FILE_NAME, sizeof(WbmdFlashpadCycleData),
                                                (ptr*)&pService->pCycleData, WBMD_FLASHPAD_CYCLE_FILE_NAME,
                                                WBMD_FLASHPAD_CFILE_SCHEMA_VERSION, &validationResult, &rc);
    if (NULL != pService->pCycle) {

        if (SXM_CFILE_PARTIALY_VALID == validationResult) {
            /* Check flashpad table definition */
            if (sxm_cfile_check(&pService->pCycleData->sFileRoot,
                                WBMD_FLASHPAD_SECTION_FLASHPAD_DEF_TAB_OFFSET, FALSE) == 0) {
                /* Corruption detected flashpad table definition */
                rc = sxm_cfile_clear_section(&pService->pCycleData->sFileRoot,
                                             WBMD_FLASHPAD_SECTION_FLASHPAD_DEF_TAB_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:FLASHPAD_DEF_TAB",
                             WBMD_FLASHPAD_SECTION_FLASHPAD_DEF_TAB_OFFSET);

                    /* Initialize the flashpad definition table parameter */
                    sxm_wbmd_flashpad_def_tab_param_init(pService);
                } else {
                    ERROR_PKT("Failed to clear CFile section[%u]:FLASHPAD_DEF_TAB",
                              WBMD_FLASHPAD_SECTION_FLASHPAD_DEF_TAB_OFFSET);
                }
            }
        } else if (SXM_CFILE_FULLY_VALID != validationResult) {
            /* Set the error here to reset the whole file below */
            rc = SXM_E_CORRUPT;
        }

        while (SXM_E_OK != rc) {
            /* Need to restart from the beginning
            and collect all the sections again */

            memset(pService->pCycleData, 0, sizeof(WbmdFlashpadCycleData));
            sxm_cfile_set_format(&pService->pCycleData->sFileRoot,
                                 WBMD_FLASHPAD_CYCLE_FILE_NAME,
                                 WBMD_FLASHPAD_CFILE_SCHEMA_VERSION);

            /* flashpad table definition section */
            rc = sxm_cfile_add_section(&pService->pCycleData->sFileRoot,
                                       WBMD_FLASHPAD_SECTION_FLASHPAD_DEF_TAB_OFFSET,
                                       CSIZE(WbmdDefTable, WBMD_FLASHPAD_TABLE_DEF_NUM));

            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:TAB (%s)",
                          WBMD_FLASHPAD_SECTION_FLASHPAD_DEF_TAB_OFFSET, sxm_sdk_format_result(rc));
                break;
            }

            /* re-initialize the flashpad table parameters */
            sxm_wbmd_flashpad_def_tab_param_init(pService);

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
            sxm_wbmd_flashpad_tab_instance_init(pService);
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
* This private function to commit WBMD flashpad cycle file sections.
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
int sxm_wbmd_flashpad_cfile_commit(FLASHPAD_SERVICE_TYPE *pService, SXMIOStat *pStat) {
    INT32 rc = SXM_E_OK, num;
    UINT8 sections_update = pService->wbmdFlashpadCycleSectionUpdate;

    /********************************/
    /* FLASHPAD DEFINTION TABLE     */
    /********************************/
    /* does the flashpad definition table need saving ? */
    if (ISBITSET(pService->wbmdFlashpadCycleSectionUpdate, WBMD_FLASHPAD_SECTION_FLASHPAD_DEF_TAB_OFFSET)) {
        /* flashpad definition member table need updating */
        num = sxm_cfile_secure(pService->pCycle, &pService->pCycleData->sFileRoot, WBMD_FLASHPAD_SECTION_FLASHPAD_DEF_TAB_OFFSET, pStat);
        if (num <= 0) {
            ERROR_DBF("Unable to store flashpad definition C-File section");
            BITCLRT(byte, pService->wbmdFlashpadCycleSectionUpdate, WBMD_FLASHPAD_SECTION_FLASHPAD_DEF_TAB_OFFSET);
        }
    }

    /***********************************/
    /* SAVING ROOT                     */
    /***********************************/
    /* safety check on the section total counts before saving root */
    if (pService->wbmdFlashpadCycleSectionUpdate != 0) {
        num = sxm_cfile_commit(pService->pCycle, &pService->pCycleData->sFileRoot, pStat);
        if (num <= 0) {
            rc = SXM_E_PIPE;
        }
    }

    if (sections_update != pService->wbmdFlashpadCycleSectionUpdate) {
        rc = SXM_E_PIPE;
    }

    pService->wbmdFlashpadCycleSectionUpdate ^= sections_update;

    return rc;
}

/*****************************************************************************//**
* Initialize data for the Flashpad Subservice
*
* This function initializes data for this service.
*
* \param[in] pService   Pointer to the Flashpad service structure.
*
* \retval SXM_E_OK         Start completed successfully.
* \retval SXM_E_FAULT      Service pointer is NULL.
*
********************************************************************************/
INT32 sxm_wbmd_flashpad_protocol_start(FLASHPAD_SERVICE_TYPE *pService) {
    INT32 rc = SXM_E_OK;

    /* Input parameter check */
    if (pService == NULL) {
        rc = SXM_E_FAULT;
    } else {
        rc = sxm_wbmd_flashpad_cfile_open(pService);
        if (rc == SXM_E_OK) {
            /* default to no sections to save */
            pService->wbmdFlashpadCycleSectionUpdate = 0;

            /* not active flashpad data table on startup (current) */
            pService->flashPadTabEntryListVer = SXM_WBMD_INVALID_CURR_VER;

            /* no table being collected (next) */
            pService->nextFlashPadTabEntryListState = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
            
            /* reset multiple AU collection parameters */
            sxm_wbmd_util_clear_au(&pService->auFlashpadAssemble);

            /* initialize the service pointer */
            service = pService;
        } else {
            service = NULL;
        }
    }

    return rc;
}

/*****************************************************************************//**
* This function used to release flashpad entry from the entry list
********************************************************************************/
static INT32 sxm_cb_releaser(SXMList *list, SXMListEntry *entry, ptr arg) {
    UNUSED_VAR(arg);
    sxm_list_remove(list, entry);
    sxm_list_free(sxm_list_data(entry));
    return TRUE;
}

/*****************************************************************************//**
* Stops protocol part of Flashpad subservice
*
* This function deinitializes data for this service.
*
* \param[in] pService   Pointer to the Flashpad service structure.
*
* \retval SXM_E_OK         Stop completed successfully.
* \retval SXM_E_FAULT      Service pointer is NULL.
*
********************************************************************************/
void sxm_wbmd_flashpad_protocol_stop(FLASHPAD_SERVICE_TYPE *pService) {

    /* stop service access */
    service = NULL;

    /* cycle file */
    if (pService->pCycle != NULL) {
        /* commit this database table */
        if (sxm_wbmd_flashpad_cfile_commit(pService, NULL) != SXM_E_OK) {
            ERROR_PKT("unable to store C-File.");
        }

        /* done with the cycle file */
        sxm_cfile_close(pService->pCycle, NULL);
        sxe_free(pService->pCycleData);
    }                                       

    FLASHPAD_TABLE_LOCK();
    
    /* is there current flashpad table */
    if (pService->flashPadTabEntryListVer != SXM_WBMD_INVALID_CURR_VER) {
        /* free memory for current flash pad table */
        sxm_list_iterate(&(pService->flashPadEntryList), &sxm_cb_releaser, NULL);
        sxm_list_destroy(&(pService->flashPadEntryList));
    }

    /* is there new flashpad table collection in process. */
    if (pService->nextFlashPadTabEntryListState != SXM_WBMD_TABLE_STATE_NOT_AVAIL) {
       /* free memory for new flash pad table currently being collected */
        sxm_list_iterate(&(pService->nextFlashPadEntryList), &sxm_cb_releaser, NULL);
        sxm_list_destroy(&(pService->nextFlashPadEntryList));
    }
    
    FLASHPAD_TABLE_UNLOCK();
    
    return;
}

#undef  DEBUG_VAR
#define DEBUG_VAR ((service != NULL) ? (service->ds.debug_level) : (uint)(-1))

/*****************************************************************************//**
* Extract an item from the flashpad table.
*
* This function extracts flashpad entry data from the flashpad table. The flashpad entry
* is stored in user-provided memory.
*
* \param[in] campaignId  Campaign id for flashpad entry to extract
* \param[in] ret   Pointer to the user-provided memory where Flashpad entry is saved.
*
* \retval SXM_E_OK        Data extracted successfully.
* \retval SXM_E_FAULT     Invalid input to the function.
*
********************************************************************************/

INT32 sxm_wbmd_flashpad_extract_data_entry(const char *campaignId, SXM_WBMD_FLASHPAD_ENTRY *ret) {
    INT32 rc;

    if ((campaignId == NULL) || (ret == NULL)) {
        rc = SXM_E_FAULT;
    } else {

        FLASHPAD_TABLE_LOCK();

        if (service->flashPadTabEntryListVer != SXM_WBMD_INVALID_CURR_VER) {
            SXM_WBMD_FLASHPAD_ENTRY *pEntry = NULL;
            SXMListEntry *pCurr;

            pCurr = sxm_list_first(&(service->flashPadEntryList));
            while (pCurr != NULL) {
                pEntry = (SXM_WBMD_FLASHPAD_ENTRY *)sxm_list_data(pCurr);
                /* check for campaign id match */
                if (!strcmp(campaignId, pEntry->id)) {
                    break;
                }
                pCurr = sxm_list_next(pCurr);
            }
            if ((pCurr != NULL) && (pEntry != NULL)) {
                *ret = *pEntry;
                rc = SXM_E_OK;
            } else {
                rc = SXM_E_NOENT;
            }
        } else {
            /* don't have flashpad table yet */
            rc = SXM_E_NOENT;
        }

        FLASHPAD_TABLE_UNLOCK();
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
void sxm_wbmd_flashpad_table_def_au(SXMBitBuff *pkt, WbmdSourceBand band) {

    UNUSED_VAR(band);

    if ((service != NULL) && (service->flashpadDef != NULL)) {
        int rc = sxm_wbmd_util_table_def_au(pkt, service->flashpadDef);
        if (SXM_E_OK == rc) {

            /* Is it a new flashpad definition table ? */
            if (flashpadTabVer(service) != service->flashpadDef->tdver) {
                /* update the new version number */
                flashpadTabVer(service) = service->flashpadDef->tdver;
                /* new flashpad definition table, need to update C file */
                BITSET(service->wbmdFlashpadCycleSectionUpdate, WBMD_FLASHPAD_SECTION_FLASHPAD_DEF_TAB_OFFSET);
                DEBUG_PKT("Flashpad Table Update bit set");
                
                /* restart collection of next flashpad table */
                sxm_wbmd_flashpad_table_instance_reset();

                SXM_WBMD_FLASHPAD_LOG_DEFINITION_DATA_COMPLETE(service->flashpadDef->tdver);
            }
        } else {
            ERROR_PKT("Flashpad Table Definition processing failed");
        }
    }
    return;
}

/*****************************************************************************//**
* This function replaces service flashpad list with the new list provided
********************************************************************************/
static void sxm_wbmd_flashpad_process_new_list(SXMList *pList, UINT16 tableVer) {

    FLASHPAD_TABLE_LOCK();

    /* free up currently active flashpad table */
    sxm_list_iterate(&(service->flashPadEntryList), &sxm_cb_releaser, NULL);
    sxm_list_destroy(&(service->flashPadEntryList));

    /* update service flashpad table with new one (new table switch) */
    service->flashPadEntryList = *pList;

    /* effectively re-initialize the list just copied above */
    sxm_list_create(pList, SXM_LIST_PREALLOCATED);

    /* update to new flashpad table version */
    service->flashPadTabEntryListVer = tableVer;

    FLASHPAD_TABLE_UNLOCK();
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
void sxm_wbmd_flashpad_table_entry_au(SXMBitBuff *pkt, WbmdSourceBand band) {
    WbmdAuHeader auHdr;
    WBMD_AU_COL_TYPE collRc;
    UNUSED_VAR(band);

    /****************************/
    /* FLAHPAD TABLE            */
    /****************************/
    switch (0) {
        default: {
            /* Is the flashpad table service active ? */
            if (service == NULL) {
                /* not active */
                ERROR_PKT("Service memory undefined");
                break;
            }
            if (service->flashpadDef == NULL) {
                DEBUG_PKT("Flashpad service table definition missing");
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
            if (auHdr.tdver != service->flashpadDef->tdver) {
                WARN_PKT("Flashpad Table Definition Version (%u)"
                         " != Table Entry Definition Version (%u)",
                         service->flashpadDef->tdver, auHdr.tdver);
                break;
            }

            /* table definition number matches, lets continue process the data carousel. */
            /* check for atomic fields */
            if (!FLAG()) {
                /* restart collection */
                sxm_wbmd_flashpad_table_instance_reset();

                /* Flashpad Table Data is atomic operation. So the entct, ctsize, autot, and auct
                * field must be present clear all previous AU assembling */
                ERROR_PKT("Flashpad Table Entry extended AU fields are missing,"
                          " tdver: %u", auHdr.tdver);
                break;
            }
            /* parse au parameters */
            if (sxm_wbmd_util_parse_au_param(pkt, &auHdr) != SXM_E_OK) {
                ERROR_PKT("Unable to parse Flashpad Table Entry AU header,"
                          " tdver: %u", auHdr.tdver);
                break;
            }

            DEBUG_PKT("Flashpad Table Definition: "
                      "tabver: %u entct: %u ctsize: %u autot: %u auct: %u",
                      auHdr.tabver, auHdr.entct, auHdr.ctsize, auHdr.autot, auHdr.auct);

            /* Is data table version number different than what is currently active */
            if (auHdr.tabver == service->flashPadTabEntryListVer) {
                /* table version same as what is in memory */
                DEBUG_PKT("AU Header table version same as in memory,"
                          " tdver: %u, tabver: %u", auHdr.tdver, auHdr.tabver);
                break;
            }

            /* more than one AU, need to assemble the AUs before parsing */
            /* Was all the AU received ? */
            collRc = sxm_wbmd_util_assemble_au_pkt(&service->auFlashpadAssemble,
                                                   auHdr.auct, auHdr.autot, auHdr.tabver);

            if ((collRc == WBMD_AU_COL_CONTINUE) || (collRc == WBMD_AU_COL_DONE)) {
                INT32 rc;
                UINT16 curEntryCount;

                /* Check the state we've got at this point. If not collecting start collection */
                if (service->nextFlashPadTabEntryListState != SXM_WBMD_TABLE_STATE_COLLECTING) {
                    /* this is a AU to stimulate collection start */
                    service->nextFlashPadTabEntryListState = SXM_WBMD_TABLE_STATE_COLLECTING;
                    
                    /* create list for new table to be stored */
                    if (sxm_list_create(&service->nextFlashPadEntryList, SXM_LIST_PREALLOCATED) != SXM_E_OK) {
                        ERROR_PKT("Failed to initialize the list (tabver: %u)", auHdr.tabver);
                        break;
                    }
                }

                /* parse AU entry */
                rc = sxm_wbmd_flashpad_table_parse(pkt, &curEntryCount, &auHdr);

                if (rc != SXM_E_OK) {
                    ERROR_PKT("Failed to process Flashtable Table Entry AU,"
                              " tdver: %u, tabver: %u (rc=%d)",
                              auHdr.tdver, auHdr.tabver, rc);
                } else {
                    /* adjuct count by records sucessfully parsed */
                    service->auFlashpadAssemble.recordsCount += curEntryCount;
                    /* were all AU's received and parsed */
                    if (collRc == WBMD_AU_COL_DONE) {
                        /* check that we've got all entries in accordance to
                        the header's information */
                        if (service->auFlashpadAssemble.recordsCount != auHdr.entct) {
                            ERROR_PKT("All AUs recieved, but not all entries parsed (%u vs %u)",
                                      service->auFlashpadAssemble.recordsCount, auHdr.entct);
                            rc = SXM_E_ERROR;
                        }
                    }
                }

                /* if DONE received the whole Assemble is processed */
                if (rc != SXM_E_OK) {
                    /* clear all previous AU assembling and free currently processed data */
                    sxm_wbmd_flashpad_table_instance_reset();
                } else if (collRc == WBMD_AU_COL_DONE) {
                    /* replace current list with new flashpad list just collected */
                    sxm_wbmd_flashpad_process_new_list(&service->nextFlashPadEntryList, auHdr.tabver);

                    /* let the application know new flashpad table processed table */
                    if (service->ds.request != NULL) {
                        service->ds.request(SXM_WBMD_TYPE_FLASHPAD_UPDATED, 0);
                    }

                    sxm_wbmd_flashpad_table_instance_reset();

                    SXM_WBMD_FLASHPAD_LOG_ENTRY_TABLE_DATA_COMPLETE(auHdr.tdver);
                } else {
                    DEBUG_PKT("Continue processing");
                }
            } else {
                DEBUG_PKT("Nothing to do for state %d", collRc);
            }
        }
    }

    return;
}

/*****************************************************************************//**
 * This function resets the flashpad table collection 
 ********************************************************************************/
static void sxm_wbmd_flashpad_table_instance_reset(void) {
    
    FLASHPAD_TABLE_LOCK();

    if (service->nextFlashPadTabEntryListState != SXM_WBMD_TABLE_STATE_NOT_AVAIL) {
        /* reset assembly info */       
        sxm_wbmd_util_clear_au(&service->auFlashpadAssemble);

        /* free flashpad collection list memory */
        sxm_list_iterate(&(service->nextFlashPadEntryList), &sxm_cb_releaser, NULL);
        sxm_list_destroy(&(service->nextFlashPadEntryList));
        
        /* reset collection states*/
        service->nextFlashPadTabEntryListState = SXM_WBMD_TABLE_STATE_NOT_AVAIL;
    }
    
    FLASHPAD_TABLE_UNLOCK();
    
    return;
}

/*****************************************************************************//**
 * This function parses 1 AU data from the flashpad table  
 * 
 * This function parses data from the flashpad table. 
 *
 * \param  pkt              Pointer to a buffer containing raw received data.
 * \param  entctExtracted   Pointer to count of how many entries actually extracted.
 * \param  pAudHdr          Pointer to audio header for AU parsed.
 * 
 * \param[out] none
 *
 ********************************************************************************/
static INT32 sxm_wbmd_flashpad_table_parse(SXMBitBuff *pkt, UINT16 *entctExtracted, WbmdAuHeader *pAudHdr) {
    INT32 labelCount;
    INT32 rc = SXM_E_OK;
    SXM_WBMD_FLASHPAD_ENTRY *pEntry;

    /* reset entry count extracted */
    *entctExtracted = 0;

    do {
        /* init temp flash pad entry before parsing au */
        memset(&service->tempFlashPadEntry, 0, sizeof(service->tempFlashPadEntry));

        /* decode a Flashpad, number of fields to decode is based on the Table Definition
        received on CARID0 */
        DEBUG_PKT("lbno: %d, tdver: %u", service->flashpadDef->lbno, pAudHdr->tdver);

        for (labelCount = 0; (labelCount < service->flashpadDef->lbno) && (rc == SXM_E_OK); ++labelCount) {
            TdsLabel *lbl = &service->flashpadDef->label[labelCount];
            /* decode each field based on its Metadata ID (MI) in the Table Definition */
            DEBUG_PKT("tdver: %u, idx:%04d lbid:%04d lbtype:%d dtype:%d",
                      pAudHdr->tdver, labelCount, lbl->lbid, lbl->lbtype, lbl->dtype);

            switch ((WbmdFlashpadMetadataIndex)lbl->lbid) {
                /****************************/
                /* MI-0: ID                 */
                /****************************/
                case WBMD_FLASHPAD_ID_MI:
                    if (FLAG()) {
                        rc = NEXT_TDS(&service->tempFlashPadEntry.id, sizeof(char), sizeof(service->tempFlashPadEntry.id), lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid Campaign Id Field");
                        } else {
                            BITSET(service->tempFlashPadEntry.valid, SXM_WBMD_FLASHPAD_ID_VALID);
                            DEBUG_PKT("Set Campaign Id field (tdver: %u, id: %s)",
                                      pAudHdr->tdver, service->tempFlashPadEntry.id);
                        }
                    } else {
                        /* mandatory field missing */
                        ERROR_PKT("Mandatory ID field is missing.");
                        rc = SXM_E_ERROR;
                    }
                    break;
                    /****************************/
                    /* MI-(1-3): Text1-3        */
                    /****************************/
                case WBMD_FLASHPAD_TEXT1_MI:
                case WBMD_FLASHPAD_TEXT2_MI:
                case WBMD_FLASHPAD_TEXT3_MI:
                {
                    UINT8 textNum = (UINT8)lbl->lbid - (UINT8)WBMD_FLASHPAD_TEXT1_MI;

                    if (FLAG()) {
                        rc = NEXT_TDS(&service->tempFlashPadEntry.text[textNum], sizeof(char), sizeof(service->tempFlashPadEntry.text[0]), lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid text%u Field", textNum);
                        } else {
                            BITSET(service->tempFlashPadEntry.valid, flashpadTextValidBit[textNum]);
                            DEBUG_PKT("Set text%u field (tdver: %u, id: %s)",
                                      textNum, pAudHdr->tdver, service->tempFlashPadEntry.text[textNum]);
                        }
                    } else {
                        /* mandatory field missing */
                        ERROR_PKT("Mandatory text%u field is missing.", textNum);
                        rc = SXM_E_ERROR;
                    }
                    break;
                }
                /****************************/
                /* MI-4: Alpha              */
                /****************************/
                case WBMD_FLASHPAD_ALPHA_MI:
                    if (FLAG()) {
                        rc = NEXT_TDS(&service->tempFlashPadEntry.alpha, sizeof(service->tempFlashPadEntry.alpha), 0, lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid Alpha Field");
                        } else {
                            BITSET(service->tempFlashPadEntry.valid, SXM_WBMD_FLASHPAD_ALPHA_VALID);
                            DEBUG_PKT("Set Alpha field (tdver: %u, alpha: %d)",
                                      pAudHdr->tdver, service->tempFlashPadEntry.alpha);
                        }
                    } else {
                        /* mandatory field missing */
                        ERROR_PKT("Mandatory Alpha is missing.");
                        rc = SXM_E_ERROR;
                    }
                    break;
                    /****************************/
                    /* MI-5: Beta               */
                    /****************************/
                case WBMD_FLASHPAD_BETA_MI:
                    if (FLAG()) {
                        rc = NEXT_TDS(&service->tempFlashPadEntry.beta, sizeof(service->tempFlashPadEntry.beta), 0, lbl);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid Beta Field");
                        } else {
                            BITSET(service->tempFlashPadEntry.valid, SXM_WBMD_FLASHPAD_BETA_VALID);
                            DEBUG_PKT("Set Beta field (tdver: %u, beta: %d)",
                                      pAudHdr->tdver, service->tempFlashPadEntry.beta);
                        }
                    } else {
                        /* mandatory field missing */
                        ERROR_PKT("Mandatory Beta is missing.");
                        rc = SXM_E_ERROR;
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
                                  " ID: 0x%x (%s)", lbl->lbid, pAudHdr->tdver, &service->tempFlashPadEntry.id,
                                  sxm_sdk_format_result(rc));
                        break;
                    }
                    DEBUG_PKT("Skipped unknown Label ID %u (tdver: %u, ID: %s)",
                              lbl->lbid, pAudHdr->tdver, &service->tempFlashPadEntry.id);
                    break;
            }
        }

        /* was au parsing ok? */
        if ((pkt->err == 0) && (rc == SXM_E_OK)) {

            SXM_WBMD_FLASHPAD_LOG_ENTRY(service->tempFlashPadEntry.id);
                
            /* flashpad entry with no issues */
            (*entctExtracted)++;

            pEntry = (SXM_WBMD_FLASHPAD_ENTRY *)sxm_list_allocate(sizeof(SXM_WBMD_FLASHPAD_ENTRY));

            if (pEntry != NULL) {
                *pEntry = service->tempFlashPadEntry;
                rc = sxm_list_add(&service->nextFlashPadEntryList, pEntry, FALSE, NULL);

                if (rc != SXM_E_OK) {
                    sxm_list_free(pEntry);
                    ERROR_PKT("Failed to add entry to list, abort the process (%s)",
                              sxm_sdk_format_result(rc));
                } 
            } else {
                rc = SXM_E_NOMEM;
                ERROR_PKT("Failed to allocate memory for the entry, abort the"
                          " process (%s)", sxm_sdk_format_result(rc));
            }

        } else if (labelCount > 0) {
            ERROR_PKT("Flashpad Table parsing error, label[%u] mi: %d",
                      labelCount - 1, service->flashpadDef->label[labelCount - 1].lbid);
            rc = SXM_E_ERROR;
        }
    } while ((rc == SXM_E_OK) && (pkt->e > pkt->b));

    /* when done processing all data int the AU, check for pad bits */
    if (pkt->e > pkt->b) {
        ALIGN();
    }

    return rc;
}
#endif