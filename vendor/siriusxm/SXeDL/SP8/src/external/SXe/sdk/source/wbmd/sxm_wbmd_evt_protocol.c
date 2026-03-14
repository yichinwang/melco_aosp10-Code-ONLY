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
 * Implementation of the SiriusXM SDK for Wide Band Metadata Event table.
 ********************************************************************************/
#include <sxm_build.h>

#if SXM_USE_WBMD
#define  DEBUG_TAG "wbmd_evt"
#include "sxm_wbmd_evt_internal.h"
#include "sxm_wbmd_util_internal.h"

/* Special debug macros */
#define SXM_WBMD_LOG_EVENT_DEFINITION_DATA_COMPLETE(_tdver) \
    EVENT_PKT("PROCESSED Event Table Definition (TDVER: %u)", (_tdver))

#define SXM_WBMD_LOG_EVENT_ENTRY_ROW(_eventId) \
    DEBUG_PKT("PROCESSED Event Table Row (EventID: %u)", (_eventId))

#define SXM_WBMD_LOG_EVENT_ENTRY_TABLE_DATA_COMPLETE(_tabver) \
    EVENT_PKT("PROCESSED Event Table Entry (TABVER: %u)", (_tabver))

 /* WBMD event service structure */
static WbmdEvtServiceType *service = NULL;

#undef  DEBUG_VAR
#define DEBUG_VAR ((pService != NULL) ? (pService->ds.debug_level) : (uint)(-1))

/*****************************************************************************//**
 *
 * \brief Internal event cfile open.
 *
 * This internal functions opens the wbmd event file
 *
 * \param[in] pService   Pointer to the service structure.
 *
 * \retval SXM_E_OK     Startup complete.
 * \retval SXM_E_PIPE   Failed to open file.
 * \retval SXM_E_NOMEM  Memory Allocation Failed.
 *
 ********************************************************************************/
static INT32 sxm_wbmd_evt_cfile_open(WbmdEvtServiceType *pService) {

    INT32 rc = SXM_E_OK;
    SXMCFileValidationResult validationResult = SXM_CFILE_INVALID;

    pService->pCycle = sxm_cfile_open_validated(SXM_WBMD_SERVICE_NAME,
                        WBMD_EVT_CYCLE_FILE_NAME, sizeof(WbmdEvtCycleData),
                        (ptr*)&pService->pCycleData, WBMD_EVT_CYCLE_FILE_NAME,
                        WBMD_EVT_CFILE_SCHEMA_VERSION, &validationResult, &rc);
    if (NULL != pService->pCycle) {

        if (SXM_CFILE_PARTIALY_VALID == validationResult) {
            /* Check event table definition */
            if (sxm_cfile_check(&pService->pCycleData->sFileRoot,
                                WBMD_EVT_SECTION_DEF_OFFSET, FALSE) == 0) {
                /* Corruption detected category table definition */
                rc = sxm_cfile_clear_section(&pService->pCycleData->sFileRoot,
                                             WBMD_EVT_SECTION_DEF_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:DEF",
                             WBMD_EVT_SECTION_DEF_OFFSET);

                    /* re-initialize the table parameters */
                    evtDefTabVer(pService) = SXM_WBMD_INVALID_CURR_VER;
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:DEF",
                              WBMD_EVT_SECTION_DEF_OFFSET);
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

            memset(pService->pCycleData, 0, sizeof(WbmdEvtCycleData));
            sxm_cfile_set_format(&pService->pCycleData->sFileRoot,
                                 WBMD_EVT_CYCLE_FILE_NAME,
                                 WBMD_EVT_CFILE_SCHEMA_VERSION);

            /* event definition table section */
            rc = sxm_cfile_add_section(&pService->pCycleData->sFileRoot,
                        WBMD_EVT_SECTION_DEF_OFFSET,
                        CSIZE(WbmdDefTable,WBMD_EVT_TABLE_DEF_MAX_NUM));
            if (SXM_E_OK == rc) {

                /* re-initialize the table parameters */
                evtDefTabVer(pService) = SXM_WBMD_INVALID_CURR_VER;

                if (SXM_CFILE_NOT_INITIALIZED == validationResult) {
                    DEBUG_PKT("Created CFile");
                }
                else {
                    WARN_PKT("Reset CFile");
                }
            }
            else {
                ERROR_PKT("Failed to add CFile section[%u]:DEF (%s)",
                    WBMD_EVT_SECTION_DEF_OFFSET, sxm_sdk_format_result(rc));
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
            /* CAROUSEL 0 - definition entry table */
            pService->pWbmdEvtDefTab =
                (WbmdDefTable *)sxm_cfile_base_section(&pService->pCycleData->sFileRoot,
                                                       WBMD_EVT_SECTION_DEF_OFFSET);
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
 * This private function to commit WBMD event cycle file sections.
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
int sxm_wbmd_evt_cfile_commit(WbmdEvtServiceType *pService, SXMIOStat *pStat)
{
    INT32 rc = SXM_E_OK, num;
    const UINT8 sections_update = pService->wbmdEvtCycleSectionUpdate;

    /****************************/
    /* EVENT DEFINTION TABLE    */
    /****************************/
    /* does the event definition table need saving ? */
    if (ISBITSET(pService->wbmdEvtCycleSectionUpdate, WBMD_EVT_SECTION_DEF_OFFSET)) {
        /* event definition table need updating */
        num = sxm_cfile_secure(pService->pCycle, &pService->pCycleData->sFileRoot,
            WBMD_EVT_SECTION_DEF_OFFSET, pStat);
        if (num <= 0) {
            ERROR_PKT("unable to store event C-File section.");
            BITCLRT(byte, pService->wbmdEvtCycleSectionUpdate, WBMD_EVT_SECTION_DEF_OFFSET);
        }
    }

    /***********************************/
    /* SAVING ROOT                     */
    /***********************************/
    /* safety check on the section total counts before saving root */
    if (pService->wbmdEvtCycleSectionUpdate != 0) {
        num = sxm_cfile_commit(pService->pCycle, &pService->pCycleData->sFileRoot, pStat);
        if (num <= 0) {
            rc = SXM_E_PIPE;
        }
    }

    if (sections_update != pService->wbmdEvtCycleSectionUpdate) {
        rc = SXM_E_PIPE;
    }

    pService->wbmdEvtCycleSectionUpdate ^= sections_update;

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Internal wbmd evt service start.
 *
 * This function handles initializing wbmd event service.
 *
 * \param[in] service   Pointer to the service structure.
 *
 * \retval SXM_E_OK     Startup complete.
 * \retval SXM_E_INVAL  Invalid/undefined service pointer provided.
 *
 ********************************************************************************/
INT32 sxm_wbmd_evt_protocol_start(WbmdEvtServiceType *pService) {

    INT32 rc;

    /* validation of the service pointer */
    if (pService == NULL) {
        rc = SXM_E_INVAL;
    }
    else {
        /* Open C file */
        rc = sxm_wbmd_evt_cfile_open(pService);
        if (rc == SXM_E_OK) {
            /* default to no sections to save */
            pService->wbmdEvtCycleSectionUpdate = 0;

            /* just for safety, lets clear the event table */
            memset(&pService->wbmdEvtTab, 0, sizeof(pService->wbmdEvtTab));

            /* reset cached status */
            memset(&pService->evtCached[0], 0, sizeof(pService->evtCached));

            /* assign the default version which is greater than max possible
             * by the protocol
             */
            pService->tabver = 1U << SXM_WBMD_TABVER_SIZE;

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
 *
 * \brief Internal wbmd evt service stop.
 *
 * This function handles stopping wbmd event service.
 *
 * \param[in] none
 *
 * \retval none
 *
 *
 ********************************************************************************/
void sxm_wbmd_evt_protocol_stop(WbmdEvtServiceType *pService) {

    /* stop service access */
    service = NULL;

    /* cycle file */
    if (pService->pCycle) {
        /* commit this database table */
        if (sxm_wbmd_evt_cfile_commit(pService, NULL) != SXM_E_OK) {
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
 * \brief This function parses data from the event table from CARID 1
 *
 * This function parses data from the event table.
 *
 * \param  pkt              Pointer to a buffer containing raw received data.
 * \param  pwbmdEvtTab      Pointer to event table.
 * \param  pWbmdEvtDefTable Pointer to definition table.
 * \param  pwbmdEvtTemp     Pointer to internal temporary event buffer.
 *
 * \param[out] none
 *
 ********************************************************************************/
static INT32 sxm_wbmd_evt_table_parse(SXMBitBuff *pkt,
                                      SXM_WBMD_ALL_EVT *pwbmdEvtTab,
                                      WbmdDefTable *pWbmdEvtDefTable,
                                      SXM_WBMD_EVT *pwbmdEvtTemp) {
    size_t size;
    INT32 rc = SXM_E_OK;
    INT32 labelCount;
    UINT32 arrayCount;

    /* as long as there is sufficient data for at least one event, then read the data */
    size = (size_t)(pkt->e - pkt->b);

    /* initialize all items as invalid, set to valid when good data is read */
    DEBUG_PKT("Begin Event Table Decoding");

    if (size == 0) {
        ERROR_PKT("Event Table: no data in the Access Unit");
        rc = SXM_E_ERROR;
    }

    while ((size >= SXM_WBMD_EVT_AU_MIN_SIZE) && (rc == SXM_E_OK)) {

        if (pwbmdEvtTab->evtNum >= WBMD_EVT_TAB_MAX_NUM) {
            ERROR_PKT("Too many EVENT entries: %u >= %u", pwbmdEvtTab->evtNum, WBMD_EVT_TAB_MAX_NUM);
            break;
        }

        /* initialize the temporary storage for this event instance */
        memset(pwbmdEvtTemp, 0, sizeof(*pwbmdEvtTemp));

        /* decode the events, number of fields to decode is based on the Table Definition
          received on CARID0 */
        for (labelCount = 0; (labelCount < pWbmdEvtDefTable->lbno) && (rc == SXM_E_OK); labelCount++) {

            /* decode each field based on its Metadata ID (MI) in the Table Definition */
            switch (pWbmdEvtDefTable->label[labelCount].lbid) {

            /****************************/
            /* MI-0: Event ID           */
            /****************************/
            case WBMD_EVT_ID_MI:
                if (FLAG()) {
                    rc = NEXT_TDS(&pwbmdEvtTemp->evtId,
                                  sizeof(UINT16), 0,
                                  &pWbmdEvtDefTable->label[labelCount]);

                    if (rc != SXM_E_OK) {
                        ERROR_PKT("Failed to read EVENT ID Field (%s)",
                                  sxm_sdk_format_result(rc));
                        break;
                    }

                    if (pwbmdEvtTemp->evtId > WBMD_EVT_ID_MAX_SIZE) {
                        ERROR_PKT("EVENT ID is out of range: %u > MAX (%u)",
                                  pwbmdEvtTemp->evtId, WBMD_EVT_ID_MAX_SIZE);
                        rc = SXM_E_ERROR;
                        break;
                    }

                    BITSET(pwbmdEvtTemp->valid, SXM_WBMD_EVT_ID_VALID);
                }
                else {
                    /* mandatory field missing */
                    ERROR_PKT("Mandatory field EVENT ID is missing");
                    rc = SXM_E_INVAL;
                }
                break;

            /****************************/
            /* MI-1: LEAGUE ID          */
            /****************************/
            case WBMD_EVT_LEAGUE_ID_MI:
                if (FLAG()) {
                    rc = NEXT_TDS(&pwbmdEvtTemp->evtLeagueID,
                                  sizeof(UINT8), 0,
                                  &pWbmdEvtDefTable->label[labelCount]);

                    if (rc != SXM_E_OK) {
                        ERROR_PKT("Failed to read SportsLeagueID (%s)",
                                  sxm_sdk_format_result(rc));
                        break;
                    }
                    BITSET(pwbmdEvtTemp->valid, SXM_WBMD_EVT_LEAGUE_ID_VALID);
                }
                break;

            /****************************/
            /* MI-2: GROUP              */
            /****************************/
            case WBMD_EVT_GROUP_MI:
                if (FLAG()) {
                    rc = NEXT_TDS(pwbmdEvtTemp->evtGroup,
                                  sizeof(char), SXM_WBMD_EVT_GROUP_SIZE,
                                  &pWbmdEvtDefTable->label[labelCount]);

                    if (rc != SXM_E_OK) {
                        ERROR_PKT("Failed to read EventGroup (%s)",
                                  sxm_sdk_format_result(rc));
                        break;
                    }
                    BITSET(pwbmdEvtTemp->valid, SXM_WBMD_EVT_GROUP_VALID);
                }
                break;

            /****************************/
            /* MI-3: TITLE              */
            /****************************/
            case WBMD_EVT_TITLE_MI:
                if (FLAG()) {
                    rc = NEXT_TDS(pwbmdEvtTemp->evtTitle,
                                  sizeof(char), SXM_WBMD_EVT_TITLE_SIZE,
                                  &pWbmdEvtDefTable->label[labelCount]);

                    if (rc != SXM_E_OK) {
                        ERROR_PKT("Failed to read EventTitle (%s)",
                                  sxm_sdk_format_result(rc));
                        break;
                    }
                    BITSET(pwbmdEvtTemp->valid, SXM_WBMD_EVT_TITLE_VALID);
                }
                break;

            /****************************/
            /* MI-4: MREF               */
            /****************************/
            case WBMD_EVT_MREF_MI:
                if (FLAG()) {
                    UINT32 i;
                    byte bBadMRefFound = 0;

                    rc = NEXT_TDS_ARRAY(pwbmdEvtTemp->mRef,
                                        sizeof(UINT32),
                                        SXM_WBMD_EVT_MREF_MAX_NUM,
                                        &pWbmdEvtDefTable->label[labelCount],
                                        &arrayCount);

                    if (((rc != SXM_E_OK) && (rc != SXM_E_BUF_SIZE)) || (arrayCount == 0)) {
                        ERROR_PKT("Invalid or missing EVENT MREF Field (%s, arrayReadCount: %u)",
                                  sxm_sdk_format_result(rc), arrayCount);
                        /* setting error code to INVAL to notify missing mandatory field */
                        rc = SXM_E_INVAL;
                        break;
                    }

                    /* safety range check */
                    if (arrayCount > SXM_WBMD_EVT_MREF_MAX_NUM) {
                        ERROR_PKT("Array count exceeds the limit. Reducing from %u down to %u",
                            arrayCount, SXM_WBMD_EVT_MREF_MAX_NUM);
                        arrayCount = SXM_WBMD_EVT_MREF_MAX_NUM;
                    }

                    pwbmdEvtTemp->mRefNum = (UINT16)arrayCount;

                    for (i = 0; i < arrayCount; ++i) {
                        if (SXM_GET_MREF_TYPE(pwbmdEvtTemp->mRef[i]) != SXM_PGM_MREF_TYPE) {
                            /* Event table should have only Program MRefs */
                            ERROR_PKT("Non-Program MRef is detected in Event table (MRef[%u]: 0x%x)",
                                      i, pwbmdEvtTemp->mRef[i]);
                            bBadMRefFound = 1;
                            break;
                        }
                        else {
                            int tempTransId = SXM_GET_MREF_TRANSID(pwbmdEvtTemp->mRef[i]);
                            ushort tempWsid = SXM_GET_MREF_WSID(pwbmdEvtTemp->mRef[i]);

                            if (tempTransId == 0) {
                                ERROR_PKT("Detected TransactionID = %d in EventTableEntry (MRef[%u]: 0x%x)",
                                          tempTransId, i, pwbmdEvtTemp->mRef[i]);
                            }
                            if ((tempWsid & 0xFF) == 0) {
                                ERROR_PKT("Detected invalid WSID (%u) in EventTableEntry (MRef[%u]: 0x%x)",
                                          tempWsid, i, pwbmdEvtTemp->mRef[i]);
                            }
                        }
                    }

                    if (bBadMRefFound == 1) {
                        /* MRef of wrong type is assumed an error, so we treat this situation
                         * as missing mandatory field */
                        rc = SXM_E_INVAL;
                    }
                    else {
                        BITSET(pwbmdEvtTemp->valid, SXM_WBMD_EVT_MREF_VALID);
                    }
                }
                else {
                    /* mandatory field missing */
                    ERROR_PKT("Mandatory field MRef is missing");
                    rc = SXM_E_INVAL;
                }
                break;

            /************************************/
            /* MI-Unknown for this code version */
            /************************************/
            default:
                /* not known entry need to skip */
                rc = SKIP_TDS(&(pWbmdEvtDefTable->label[labelCount]));
                if (rc != SXM_E_OK) {
                    ERROR_PKT("Error while skipping unknown Label ID: %u (%s)",
                        pWbmdEvtDefTable->label[labelCount].lbid,
                        sxm_sdk_format_result(rc));
                    break;
                }
                DEBUG_PKT("Skipped unknown Label ID %u",
                    pWbmdEvtDefTable->label[labelCount].lbid);
                break;
            }
        }

        /*******************************************************************/
        /* ALL FIELDS FOUND FROM DEFINITION CHECK? RANGE CHECK AND SAVING  */
        /*******************************************************************/
        /* check for parsing error */
        if ((pkt->err != 0) || (SXM_E_OK != rc)) {
            ERROR_PKT("Event Table Entry parsing error (label[%u] mi: %d, err: %u, %s)",
                      labelCount - 1, pWbmdEvtDefTable->label[labelCount - 1].lbid,
                      pkt->err, sxm_sdk_format_result(rc));
            rc = SXM_E_ERROR;
            break;
        }

        /* Either the SportsLeagueID field or the EventGroup field will be populated
         * for each row, but not both
         * SX-9845-0381 Integrated Metadata Table Definitions, v.1.4, April 31, 2017 */
        if (ISBITSET(pwbmdEvtTemp->valid, SXM_WBMD_EVT_LEAGUE_ID_VALID) &&
            ISBITSET(pwbmdEvtTemp->valid, SXM_WBMD_EVT_GROUP_VALID)) {
            ERROR_PKT("Extra field is present (both LeagueID and EventGroup)");
            rc = SXM_E_INVAL;
        }

        if (!ISBITSET(pwbmdEvtTemp->valid, SXM_WBMD_EVT_LEAGUE_ID_VALID) &&
            !ISBITSET(pwbmdEvtTemp->valid, SXM_WBMD_EVT_GROUP_VALID)) {
            ERROR_PKT("Mandatory field is missing (both LeagueID and EventGroup)");
            rc = SXM_E_INVAL;
        }

        /* saving the event */
        if (rc == SXM_E_OK) {
            /* protect shared table with higher level API */
            LOCK(service->service_mutex);

            /* store the new event */
            pwbmdEvtTab->evt[pwbmdEvtTab->evtNum++] = *pwbmdEvtTemp;
            SXM_WBMD_LOG_EVENT_ENTRY_ROW(pwbmdEvtTemp->evtId);

            /* protect shared table with higher level API */
            UNLOCK(service->service_mutex);
        }
        else if (rc == SXM_E_INVAL) {
            /* Missing mandatory field detected. This is considered as unrecoverable
             * AU error according to section 4.4 of SX-9845-0381 Integrated Metadata
             * Table Definitions, v.1.4, April 31, 2017 */
            break;
        }

        /* check for extra padding bits */
        size = (size_t)(pkt->e - pkt->b);
    }

    if (size > 0) {
        ALIGN();
    }

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Internal wbmd evt service request.
 *
 * This function handles request callback indication pointer.
 *
 * \param[in] none
 *
 * \retval none
 *
 *
 ********************************************************************************/
void sxm_wbmd_evt_protocol_request(SXMWBMDRequestCallback request, UINT8 filter) {

    /* safety check that the service is still running */
    if (service != NULL) {
        /* save the request pointer */
        service->ds.filter = filter;
        service->ds.request = request;
    }

    return;
}

/*****************************************************************************//**
 *
 * \brief Process the WBMD event table definition
 *
 * This function process the WBMD event table definition.
 *
 * \param[out] none
 *
 ********************************************************************************/

void sxm_wbmd_evt_table_def_au(SXMBitBuff *pkt) {

    /****************************/
    /* EVENT DEFINTION TABLE    */
    /****************************/
    /* start processing the category table definition AU */
        /* Is the category table service active ? */
    if (service == NULL) {
        /* not active */
        ERROR_PKT("Service memory undefined");
    }

    /* Is the event definition table present ? */
    else if (service->pWbmdEvtDefTab == NULL) {
        ERROR_PKT("Service table definition missing");
    }
    else {
        /* process the event definition table */
        int rc = sxm_wbmd_util_table_def_au(pkt, service->pWbmdEvtDefTab);
        if (SXM_E_OK == rc) {

            /* Is it a new event definition table ? */
            if (evtDefTabVer(service) != service->pWbmdEvtDefTab->tdver) {
                /* update the new version number */
                evtDefTabVer(service) = service->pWbmdEvtDefTab->tdver;

                /* new category definition table, need to update C file */
                BITSET(service->wbmdEvtCycleSectionUpdate, WBMD_EVT_SECTION_DEF_OFFSET);

                SXM_WBMD_LOG_EVENT_DEFINITION_DATA_COMPLETE(service->pWbmdEvtDefTab->tdver);
            }
        }
        else {
            ERROR_PKT("Event Table Definition processing failed");
        }
    }

    return;
}

/*****************************************************************************//**
 *
 * \brief Process the WB event table data
 *
 * This function process the WB event table data.
 *
 * \param  pkt    Pointer to a buffer containing raw received data.
 *
 ********************************************************************************/
void sxm_wbmd_evt_table_entry_au(SXMBitBuff *pkt) {
    BOOL updated = FALSE;

    /****************************/
    /* EVENT TABLE              */
    /****************************/
    /* service not running, stop */
    if (service == NULL) {
        ERROR_PKT("Service memory undefined");
    }
    /* Is the event definition table present ? */
    else if (service->pWbmdEvtDefTab == NULL) {
        ERROR_PKT("Service table definition missing");
    }
    /* if no def labels, stop */
    else if (service->pWbmdEvtDefTab->lbno != 0) {
        UINT8 tdver;
        NEXT_TO(UINT8, tdver, SXM_WBMD_TDVER_SIZE);
        if (pkt->err != 0) {
            ERROR_PKT("Failed to read TDVER");
        }
        /* Is the event definition version the same ? */
        else if (tdver != service->pWbmdEvtDefTab->tdver) {
            WARN_PKT("Event Table Definition Version (%u) "
                "!= Table Entry Definition Version (%u)",
                service->pWbmdEvtDefTab->tdver, tdver);
        }
        /* check for atomic fields, these should be absent for Event Table */
        else if (FLAG()) {
            WbmdAuHeader auHdr;
            int rc;
            memset(&auHdr, 0, sizeof(auHdr));

            /* parse au parameters */
            rc = sxm_wbmd_util_parse_au_param(pkt, &auHdr);
            if (SXM_E_OK == rc) {

                DEBUG_PKT("Event Table Entry AU %u/%u (tabver: %u, entct: %u, ctsize: %u)",
                          auHdr.auct, auHdr.autot, auHdr.tabver, auHdr.entct, auHdr.ctsize);

                if (service->tabver == auHdr.tabver) {
                    DEBUG_PKT("Version %u already received, skip...", service->tabver);
                }
                else {

                    DEBUG_PKT("New version %u detected, current is %u",
                        auHdr.tabver, service->tabver);

                    /* Initialize parser memory */
                    memset(&service->wbmdTmpEvtTab, 0, sizeof(service->wbmdTmpEvtTab));

                    /* lets parse the events */
                    rc = sxm_wbmd_evt_table_parse(pkt, &service->wbmdTmpEvtTab,
                                                  service->pWbmdEvtDefTab,
                                                  &service->evttemp);

                    /* Error means that we have missing mandatory field and need to drop out the whole AU */
                    if (rc == SXM_E_OK) {

                        /* save parsed data */
                        service->wbmdEvtTab = service->wbmdTmpEvtTab;
                        memset(&service->evtCached[0], 0, sizeof(service->evtCached));

                        /* was there any new events processed ? */
                        if (service->wbmdEvtTab.evtNum > 0) {
                            updated = TRUE;
                            if (service->ds.request != NULL) {
                                /* new events received. Inform the application */
                                service->ds.request(SXM_WBMD_TYPE_EVT_UPDATED,
                                    SXM_WBMD_BUILD_PARAM(service->wbmdEvtTab.evtNum, 0));
                            }
                        }

                        /* Keep this version */
                        service->tabver = auHdr.tabver;

                        SXM_WBMD_LOG_EVENT_ENTRY_TABLE_DATA_COMPLETE(auHdr.tabver);
                    }
                    else {
                        ERROR_PKT("Failed to parse Event Table Entry (%s)"
                                  " (tdver: %u, tabver: %u)",
                                  sxm_sdk_format_result(rc), tdver, auHdr.tabver);
                    }
                }
            }
            else {
                ERROR_PKT("Unable to parse Event Table Entry AU header (%s) (tdver: %u)",
                          sxm_sdk_format_result(rc), tdver);
            }
        }
        else {
            /* Event Table Data is atomic operation. So the entct, ctsize, autot, and auct
            field must be present */
            ERROR_PKT("Event Table Entry AU extended fields are missing (tdver: %u)", tdver);
        }
    }

    /* update current state of evt mrefs availability in pg cache
       without sending evt follow up update notification */
    if (TRUE == updated) {
        sxm_wbmd_evt_check_mrefs(FALSE);
    }
    return;
}

/*****************************************************************************//**
 *
 * \brief Checks evt table mrefs for ability to be extracted from pg table
 *
 * Sends additional SXM_WBMD_TYPE_EVT_UPDATED event when all mrefs are
 * in PG cache.
 *
 * The analysis is quite expensive and is executed if only there is a request with
 * filter SXM_WBMD_FILTER_FOLLOWUP_EVT. Otherwise it does nothing.
 *
 * \param  notify  TRUE when followup notification is to be sent (if subscribed)
 *
 ********************************************************************************/
void sxm_wbmd_evt_check_mrefs(BOOL notify) {

    size_t i, j;
    BOOL updated = FALSE;

    do {
        if (service == NULL) {
            /* service not running, stop */
            break;
        }

        if ((service->ds.request == NULL) || ((service->ds.filter & SXM_WBMD_FILTER_FOLLOWUP_EVT) == 0)) {
            /* not subscribed */
            break;
        }

        CACHE_LOCK();
        for (i = 0; i < service->wbmdEvtTab.evtNum; i++) {

            if (ISBITSET(service->wbmdEvtTab.evt[i].valid, SXM_WBMD_EVT_MREF_VALID) && !BITP(service->evtCached, i)) {

                for (j = 0; j < service->wbmdEvtTab.evt[i].mRefNum; j++) {

                    UINT32 mRef = service->wbmdEvtTab.evt[i].mRef[j];
                    ushort sid = SXM_GET_MREF_WSID(mRef);
                    SXMListEntry *pCurr = sxm_list_first(&pgDataCache[sid].listNodes);

                    for (; pCurr != NULL; pCurr = sxm_list_next(pCurr)) {
                        SXM_WBMD_DATA_ENTRY *pEntry = (SXM_WBMD_DATA_ENTRY *)sxm_list_data(pCurr);
                        if (pEntry->mRef == mRef) {
                            /* mref found in pg cache -- proceed to the next mref in this evt entry */
                            break;
                        }
                    }
                    if (pCurr == NULL) {
                        /* mref is still not in pg cache -- proceed to the next evt entry */
                        break;
                    }
                }
                if (j >= service->wbmdEvtTab.evt[i].mRefNum) {
                    /* all mrefs from this entry are in pg cache -- will send additional notification */
                    BITS(service->evtCached, i);
                    updated = TRUE;
                }
            }
        }
        CACHE_UNLOCK();

        if (notify == TRUE && updated == TRUE) {

            /* evt follow-up event -- some new evt entries have all mrefs extractable */
            service->ds.request(SXM_WBMD_TYPE_EVT_UPDATED, 0);
        }

    } while (FALSE);

    return;
}

#endif

