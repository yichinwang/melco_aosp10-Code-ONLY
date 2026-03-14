/***********************************************************************
*                                                                      *
*            SXM_CUDS8_PROTOCOL.C                                      *
*            =====================                                     *
*                                                                      *
*            Copyright 2013 Sirius XM Radio, Inc.                      *
*                    All Rights Reserved.                              *
*               Licensed Materials - Property of Sirius XM Radio, Inc. *
*                                                                      *
*    Implementation of the bitstream decoder for cuds                  *
*                                                                      *
************************************************************************//**
* \file sxm_cuds8_protocol.c
* \author SXM
* \date 04/17/2019
*
* Implementation of CUDS Protocol level procedures.
*
************************************************************************/
#include "sxm_build.h"

#define DEBUG_TAG "cuds"

#include "sxm_cuds8_internal.h"
#include <fcads8/sxm_fcads8_internal.h>
#include <util/sxm_timers_incl.h>

static CudsService *service = NULL;

#ifdef SXM_DEBUG_PKT_METRICS
SXESDK_API UINT32 cuds_packets = 0;
SXESDK_API size_t cuds_bytes = 0;
#endif //#ifdef SXM_DEBUG_PKT_METRICS

/* Special debug macros */
#define SXM_CUDS_LOG_TARGET_AU(_carId, _signature) \
    DEBUG_PKT("Target List AU (CARID: %d, SIGNATURE: %u)", (_carId), (_signature))

#define SXM_CUDS_LOG_TARGET_ENTRY(_carId, _fileName) \
    DEBUG_PKT("Target Entry (CARID: %d, FILE: %s)", (_carId), (_fileName))

#define SXM_CUDS_LOG_TARGET_DATA_COMPLETE(_carId, _signature) \
    EVENT_PKT("PROCESSED TARGET LIST (CARID: %d, SIGNATURE: %u)", (_carId), (_signature))

#define SXM_CUDS_LOG_METADATA_AU(_carId, _fileName, _dmi) \
    DEBUG_PKT("Processed Metadata (CARID: %u, FILE: %s, DMI: %d)", (_carId), (_fileName), (_dmi))

#define SXM_CUDS_LOG_RFD_DATA_AU(_carId, _fileName, _size) \
    DEBUG_PKT("Added RFD packet (CARID: %d, FILE: %s, SIZE: %u)", (_carId), (_fileName), (_size))

#define SXM_CUDS_LOG_AU_PACKET(_carId, _auSize, _dmi) \
    DEBUG_PKT("Incoming AU (CARID: %d, SIZE: %u, DMI: %u)", (_carId), (_auSize), (_dmi))

/************************************************************************
*                                                                      *
*            Local function prototypes                                 *
*            ============                                              *
*                                                                      *
************************************************************************/
static SXM_CUDS_TARGET sxm_cuds8_evaluate(SXMBitBuff *, CudsSelectors *,
                               byte, UINT32);
static void sxm_cuds8_target_list(SXMBitBuff *, CudsCarouselID);
static void sxm_cuds_start_collecting(CudsAction *, SXMRfdMetadata *);

/* structure used when iterating through Action List, used to indicate to
   calling function if a given file already exists */
typedef struct {
    BOOL fCOPFound;
    BOOL fCAPFound;
} SXM_CUDS_FILE_FOUND;

#define IS_UPDATE_NEEDED  ((service->currCAPAction.UpdType != CUDS_NO_UPDATE) || \
                            (service->currCOPAction.UpdType != CUDS_NO_UPDATE) || \
                            (service->currFcadsAction.UpdType != CUDS_NO_UPDATE))

#define DATA_LOCK()         sxm_mutex_lock(&service->service_mutex)
#define DATA_UNLOCK()       sxm_mutex_unlock(&service->service_mutex)

/************************************************************************
*                                                                      *
*          CFile Functions                                             *
*          =================                                           *
*                                                                      *
************************************************************************/

/*****************************************************************************//**
 *
 * \brief Internal cfile open.
 *
 * \retval SXM_E_OK     Startup complete.
 * \retval SXM_E_PIPE   Failed to open file.
 * \retval SXM_E_NOMEM  Memory Allocation Failed.
 *
 ********************************************************************************/
static INT32 sxm_cuds_cfile_open(CudsService *pService) {
    INT32 rc = SXM_E_OK;
    SXMCFileValidationResult validationResult;

    /* open/create the cycle file */
    pService->pCycle = sxm_cfile_open_validated(CUDS_SERVICE_NAME, CUDS_CFILE_NAME,
                                                sizeof(CudsCycleData), (ptr*)&pService->pCycleData,
                                                CUDS_SERVICE_NAME, CUDS_CFILE_SCHEMA_VERSION,
                                                &validationResult, &rc);

    /* process open cycle file */
    if (pService->pCycle != NULL) {
        /* Check validation result */
        if (SXM_CFILE_PARTIALY_VALID == validationResult) {
            /* Check TABLE section */
            if (sxm_cfile_check(&service->pCycleData->sFileRoot,
                                CUDS_SECTION_FILENAME_OFFSET, FALSE) == 0) {
                rc = sxm_cfile_clear_section(&service->pCycleData->sFileRoot,
                                             CUDS_SECTION_FILENAME_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_DBF("Cleared CFile section[%u]:TABLE",
                             CUDS_SECTION_FILENAME_OFFSET);
                } else {
                    ERROR_DBF("Failed to clear CFile section[%u]:TABLE (%s)",
                              CUDS_SECTION_FILENAME_OFFSET, sxm_sdk_format_result(rc));
                }
            }
        } else if (SXM_CFILE_FULLY_VALID != validationResult) {
            /* Set the error here to reset the whole file below */
            rc = SXM_E_CORRUPT;
        }
        while (SXM_E_OK != rc) {
            /* Need to reset the whole file */
            memset(pService->pCycleData, 0, sizeof(CudsCycleData));

            /* initialize format and schema */
            sxm_cfile_set_format(&pService->pCycleData->sFileRoot,
                                 CUDS_SERVICE_NAME, CUDS_CFILE_SCHEMA_VERSION);

            /* init user block */
            rc = sxm_cfile_add_section(&service->pCycleData->sFileRoot,
                                       CUDS_SECTION_FILENAME_OFFSET,
                                       CSIZE(CudsFileName, CUDS_FILENAME_DEF_NUM));
            if (SXM_E_OK != rc) {
                ERROR_DBF("Failed to add CFile section[%u]:TABLE (%s)",
                          CUDS_SECTION_FILENAME_OFFSET, sxm_sdk_format_result(rc));
                break;
            }
        }
        if (SXM_E_OK == rc) {
            /* Initialize the definition table parameter */
            cudsTabState = SXM_CUDS_TABLE_STATE_NOT_AVAIL;
            cudsTabVer = (UINT16)-1;

            /* Check if the file was corrupted */
            if (SXM_CFILE_FULLY_VALID != validationResult) {
                rc = sxm_cfile_secure_all(service->pCycle, &service->pCycleData->sFileRoot, NULL);
                if (SXM_E_OK == rc) {
                    DEBUG_DBF("Saved CFile to correct corruption");
                } else {
                    ERROR_DBF("Failed to save CFile (%s)", sxm_sdk_format_result(rc));
                }
            }

            /* initialize the instances */
            pService->pCycleTable =
                (CudsFileName *)sxm_cfile_base_section(&service->pCycleData->sFileRoot, CUDS_SECTION_FILENAME_OFFSET);

        } else {
            /* Cleanup */
            sxe_free(pService->pCycleData);
            pService->pCycleData = NULL;

            sxm_cfile_close(pService->pCycle, NULL);
            pService->pCycle = NULL;
        }
    } else {
        ERROR_DBF("Failed to load CFile (%s)", sxm_sdk_format_result(rc));
    }
    return rc;
}

/*******************************************************************************
* Secures all cycle file sections and commits root.
*
* \param[out] pStat I/O statistics if requested
*
* \retval SXM_E_OK Data has been written to file system successfully.
* \retval SXM_E_PIPE Unable to commit C-File.
*
********************************************************************************/
static int sxm_cuds8_commit(SXMIOStat *pStat) {
    INT32 rc = SXM_E_OK, num;
    UINT32 sections_update = service->cudsCycleSectionUpdate;
    SXMIOStat ioStat = { 0U };
    if (pStat == NULL) {
        pStat = &ioStat;
    }

    /********************************/
    /* SAVING File Names            */
    /********************************/
    /* does the table need saving ? */
    if (ISBITSET(service->cudsCycleSectionUpdate, CUDS_SECTION_FILENAME_OFFSET)) {
        /* table need updating */
        num = sxm_cfile_secure(service->pCycle, &service->pCycleData->sFileRoot, CUDS_SECTION_FILENAME_OFFSET, pStat);
        if (num <= 0) {
            ERROR_DBF("Unable to store C-File section.");
            BITCLR(service->cudsCycleSectionUpdate, CUDS_SECTION_FILENAME_OFFSET);
        }
    }

    /***********************************/
    /* SAVING ROOT                     */
    /***********************************/
    /* safety check on the section total counts before saving root */
    if (service->cudsCycleSectionUpdate != 0) {
        cudsTabVer = (UINT16)(cudsTabVer + 1);
        num = sxm_cfile_commit(service->pCycle, &service->pCycleData->sFileRoot, pStat);

        if (num <= 0) {
            rc = SXM_E_PIPE;

        }
    }

    if (sections_update != service->cudsCycleSectionUpdate) {
        rc = SXM_E_PIPE;
    }

    service->cudsCycleSectionUpdate ^= sections_update;
    DEBUG_DBF("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 *
 * CUDS File management
 *
 *
 ********************************************************************************/

 /*******************************************************************************
 * Deletes any saved CUDS files and cleans up the C-File.
 *
 ********************************************************************************/
static void sxm_cuds_file_cleanup(void) {
    sxm_file_remove(CUDS_FILE_TYPE, CUDS_SERVICE_NAME, SXM_CUDS_COP_FNAME);
    sxm_file_remove(CUDS_FILE_TYPE, CUDS_SERVICE_NAME, SXM_CUDS_CAP_FNAME);
    memset(service->pCycleTable->copFileName, 0, SXM_CUDS_FILE_NAME_MAX_SIZE);
    memset(service->pCycleTable->capFileName, 0, SXM_CUDS_FILE_NAME_MAX_SIZE);
    SXM_CUDS_SAVE_FILES;
    return;
}

/*******************************************************************************
* Check the status of a Protocol Timer when the Signal Quality changes.
*
* If the Signal Quality is Weak or worse then stop the timer. If it is Good or
* better then start the timer if it is not already running.
*
* \param[in]    timerHandle Handle for the selected Protocol TImer.
* \param[in]    sigStrength Receiver signal quality.
*
********************************************************************************/
static void sxm_cuds_update_timer(UINT32 *timerHandle, byte sigStrength) {

    /* signal good and timer not active then start it */
    if (sigStrength > SXI_SIGNAL_STATUS_1_BAR) {
        if (sxm_timers_is_active_timer(*timerHandle) == FALSE) {
            sxm_timers_start_timer(*timerHandle);
        }
    } else {
        /* signal not strong enough, stop the timer */
        sxm_timers_stop_timer(*timerHandle);
    }

}

/***************************************************************************//**
 *
 * Check the Protocol timers.
 *
 * The timers are used to check activity on the Targeting carousels. If receiver
 * Signal Quality is not good enough then stop the timers to prevent any accidental
 * deletions of files.
 *
 ********************************************************************************/
void sxm_cuds_update_protocol_timers(void) {
    INT32 rc;
    SXMSignal radioSignal;

    do {
        /* we need to know the signal level, if we cannot get it then exit */
        rc = sxm_sxi_extract_signal(&radioSignal);
        if (rc != SXM_E_OK) {
            break;
        }
        /* make sure timer is defined */
        if (service->protocol_timer_handle[CUDS_TARGET_LIST] != 0) {
            sxm_cuds_update_timer(&service->protocol_timer_handle[CUDS_TARGET_LIST], radioSignal.bars);
        }
        /* make sure timer is defined */
        if (service->protocol_timer_handle[FCADS_TARGET_LIST] != 0) {
            sxm_cuds_update_timer(&service->protocol_timer_handle[FCADS_TARGET_LIST], radioSignal.bars);
        }
    } while (FALSE);
    return;
}

/***************************************************************************//**
 *
 * CUDS/FCADS Event Message Handler
 *
 *
 * \note Runs in service thread context
 *
 ********************************************************************************/
void sxm_cuds8_msg_handler(uint msgType, uint msgSize, ptr pArg) {
    UNUSED_VAR(msgSize);
    UNUSED_VAR(pArg);

    ENTER_PKT("msgType: %u", msgType);

    /* process message */
    switch (msgType) {
        case CUDS_REMOVE_UPDATE:
            sxm_cuds_file_cleanup();
        case FCADS_REMOVE_UPDATE:
        {
            INT32 slot_id;
            INT32 rc;

            /* looking for busy slots */
            for (slot_id = 0; slot_id < (INT32)service->rfd.nslots; slot_id++) {
                SXMRfdMetadata meta;

                rc = sxm_cuds8_lli_rfd_status(slot_id, &meta);
                if (rc == SXM_E_OK) {
                    /* remove the collection by message type */
                    if (
                        ((msgType == CUDS_REMOVE_UPDATE) &&
                        ((strncmp(meta.name, CUDS_COP_PREFIX, sizeof(CUDS_COP_PREFIX) - 1) == 0) ||
                         (strncmp(meta.name, CUDS_CAP_PREFIX, sizeof(CUDS_CAP_PREFIX) - 1) == 0)))
                        ||
                        ((msgType == FCADS_REMOVE_UPDATE) &&
                        (strncmp(meta.name, CUDS_FCADS_PREFIX, sizeof(CUDS_FCADS_PREFIX) - 1) == 0))) {
                        sxm_cuds8_lli_rfd_remove(slot_id);
                    }
                }
            }
        }
        break;

        default:
        {
            ERROR_UTL("Unknown message %u", msgType);
        }
    }

    return;
}

/***************************************************************************//**
 * Remove any CUDS or FCADS files being processed by RFD..
 *
 * Loop through all related RFD file slots looking for a file name match. If 
 * a match is found then remove the file from RFD.
 *
 * \param[in] pAction          Pointer to the structure containing the file name to delete.
 *
 ********************************************************************************/
static void sxm_cuds8_protocol_remove_rfd(CudsAction *pAction) {
    INT8 slot_id;
    INT32 rc;
    SXMRfdMetadata meta;

    /* looking for busy slots */
    for (slot_id = 0; slot_id < (INT32)service->rfd.nslots; slot_id++) {
        /* status */
        rc = sxm_cuds8_lli_rfd_status(slot_id, &meta);
        if (rc == SXM_E_OK) {

            /* name match */
            if (strequ(meta.name, pAction->name)) {
                /* remove the collection */
                sxm_cuds8_lli_rfd_remove(slot_id);
                break;
            }
        }
    }
    return;
}
/***************************************************************************//**
 * Stop any active collection for the given type, CUDS or FCADS.
 *
 * \param[in] cudsType          The message type to stop (CUDS_TARGET_LIST or FCADS_TARGET_LIST)
 *
 ********************************************************************************/
static void sxm_cuds8_protocol_stop_collection(CudsCarouselID cudsType) {

    DATA_LOCK();
    /* first stop any RFD collection in progress */
    do {
        /* if action is a different type then do not stop collecting the other type, for example if 
           collecting FCADS file do not stop because new COP or CAP is to be collected */
        if (cudsType == FCADS_TARGET_LIST) {
            sxm_cuds8_protocol_remove_rfd(&service->currFcadsAction);
            /* remove the Action */
            memset(&service->currFcadsAction, 0, sizeof(CudsAction));
        }
        else if (cudsType == CUDS_TARGET_LIST) {
            if (service->currCAPAction.name[0] != '\0') {
                sxm_cuds8_protocol_remove_rfd(&service->currCAPAction);
                /* remove the Action */
                memset(&service->currCAPAction, 0, sizeof(CudsAction));
            }
            if (service->currCOPAction.name[0] != '\0') {
                sxm_cuds8_protocol_remove_rfd(&service->currCOPAction);
                /* remove the Action */
                memset(&service->currCOPAction, 0, sizeof(CudsAction));
            }
        }
        else {
            /* invalid CARID passed in, ignore */
            break;
        }
    } while (FALSE);

    DATA_UNLOCK();
}

/***************************************************************************//**
 * Populate a CUDS or FCADS entry with data received.
 *
 * \param[in] pAction          Pointer to the entry to populate.
 * \param[in] pName            Pointer to the file name.
 * \param[in] imgType          Pointer to the type of image (CAP, COP, FCADS).
 * \param[in] uType            Pointer to the update type (Coupled or uncoupled).
 *
 ********************************************************************************/
static void sxm_cuds_init_entry(CudsAction *pAction, char *pName, Fwu8ImageType imgType, CUDS_UPDATE_TYPE uType) {
    memset(pAction, 0, sizeof(CudsAction));
    strncpy(pAction->name, pName, SXM_RFD_METADATA_FILE_NAME_LEN_MAX - 1);
    pAction->ImgType = imgType;
    pAction->UpdType = uType;
    return;
}


/***************************************************************************//**
 * CUDS Action List evaluator.
 *
 * There are three possibilities:
 *
 * (1) the module is being actively targeted for an update
 * (2) the module in being actively detargeted for an update
 * (3) the module is not being targeted
 *
 *
 * \param[in] pkt bitstream binary data pointer
 * \param[in] pSelect pointers to Action List selectors
 * \param[in] psize bit size of the PAS values in micro selector
 * \param[in] action Action List byte offset or zero for no action
 * \param[in] cid carousel ID of Action List
 *
 * \retval SXM_MOD_TARGETED        Valid target and Action List found
 * \retval SXM_MOD_NOT_TARGETED    Either target does not match or Action List erroneous
 * \retval SXM_MOD_DO_NOT_TARGET   Empty target list, stop checking list and do not target
 *
 * \note Runs in service thread context
 *
 ********************************************************************************/
static SXM_CUDS_TARGET sxm_cuds8_evaluate(SXMBitBuff *pkt, CudsSelectors *pSelect, byte psize, UINT32 action) {
    byte field;
    UINT32 vtest;
    UINT32 pcount = 0;
    byte fsize[CUDS_FIELD_NUM] = { 4, 24, 24, 24, 16, 24, 32 };
    SXM_CUDS_TARGET targeted = SXM_MOD_TARGETED;
    BOOL pcount_parsed = FALSE;

    /* field code */
    NEXT_TO(byte, field, SXM_CUDS_FIELD_SIZE);

    /* if no macro or micro selector, module is not targeted by this selector */
    if (field == CUDS_FIELD_END) {
        /* number of PAS values (zero if no micro selectors) */
        NEXT_TO(UINT32, pcount, SXM_CUDS_PCOUNT_SIZE);
        /* if there are no selectors then radio considered not targeted, stop checking target list 
           and stop collecting */
        if (pcount == 0) {
            targeted = SXM_MOD_DO_NOT_TARGET;
        }
        pcount_parsed = TRUE;
    }

    /* process this macro-selector */
    while ((field != CUDS_FIELD_END) && (targeted == SXM_MOD_TARGETED)) {
        CudsSelectorType optest;
        SXMModuleSubscriptionStatusDispatch radioStatus;
        INT32 rc;

        /* check field code */
        switch (service->carid) {
            case CUDS_TARGET_LIST:
                if (!(IS_IN_RANGE(field, CUDS_FIELD_MTYPE, CUDS_FIELD_CMDOM))) {
                    ERROR_PKT_EXT("SXM-1367691",
                                  "FIELD value (%u) is out of range [%u - %u]",
                                  field, CUDS_FIELD_END, CUDS_FIELD_CMDOM);
                    targeted = SXM_MOD_NOT_TARGETED;
                }
                break;
            case FCADS_TARGET_LIST:
                if (field != CUDS_FIELD_CADFV) {
                    ERROR_PKT_EXT("SXM-1367857",
                                  "FIELD value (%u) is out of range [%u, %u]",
                                  field, CUDS_FIELD_END, CUDS_FIELD_CADFV);
                    targeted = SXM_MOD_NOT_TARGETED;
                }
                break;
            default:
                targeted = SXM_MOD_NOT_TARGETED;
        }

        /* abandon this selector if field code is invalid */
        if (targeted == SXM_MOD_NOT_TARGETED)
            break;

        /* extract the latest FCADS Version if needed */
        if ((service->carid == FCADS_TARGET_LIST) && (field == CUDS_FIELD_CADFV)) {
            rc = sxm_sxi8_subscription_status_dispatch_extract(&radioStatus);
            if (rc != SXM_E_OK) {
                ERROR_API("Failed to get radio subscription status (%s)",
                          sxm_sdk_format_result(rc));
                targeted = SXM_MOD_NOT_TARGETED;
                break;

            } else {
                service->selectors.vars[field] = radioStatus.FCADSVersion;
            }
        }

        /* next boolean test in the macro selector */
        NEXT_TO(CudsSelectorType, optest, SXM_CUDS_OPTEST_SIZE);

        /* BIT tests */
        if ((optest == CUDS_SELECTOR_BZ) || (optest == CUDS_SELECTOR_BO)) {
            NEXT_TO(UINT32, vtest, SXM_CUDS_VTEST_SIZE);
            if ((optest == CUDS_SELECTOR_BZ) && (ISBITSET(pSelect->vars[field], vtest)))
                targeted = SXM_MOD_NOT_TARGETED;
            if ((optest == CUDS_SELECTOR_BO) && (!(ISBITSET(pSelect->vars[field], vtest))))
                targeted = SXM_MOD_NOT_TARGETED;
        }
        /* relational tests */
        else {
            NEXT_TO(UINT32, vtest, fsize[field]);

            switch (optest) {
                case CUDS_SELECTOR_EQ:
                    if (pSelect->vars[field] != vtest) {
                        targeted = SXM_MOD_NOT_TARGETED;
                    }
                    break;
                case CUDS_SELECTOR_NE:
                    if (pSelect->vars[field] == vtest) {
                        targeted = SXM_MOD_NOT_TARGETED;
                    }
                    break;
                case CUDS_SELECTOR_GT:
                    if (pSelect->vars[field] <= vtest) {
                        targeted = SXM_MOD_NOT_TARGETED;
                    }
                    break;
                case CUDS_SELECTOR_GE:
                    if (pSelect->vars[field] < vtest) {
                        targeted = SXM_MOD_NOT_TARGETED;
                    }
                    break;
                case CUDS_SELECTOR_LT:
                    if (pSelect->vars[field] >= vtest) {
                        targeted = SXM_MOD_NOT_TARGETED;
                    }
                    break;
                case CUDS_SELECTOR_LE:
                    if (pSelect->vars[field] > vtest) {
                        targeted = SXM_MOD_NOT_TARGETED;
                    }
                    break;
                default:
                    targeted = SXM_MOD_NOT_TARGETED;
                    break;
            }
        }

        /* continue with next selector if macro selector test fails */
        if (targeted == SXM_MOD_NOT_TARGETED) {
            break;
        }
        /* next macro selector test */
        else {
            NEXT_TO(byte, field, SXM_CUDS_FIELD_SIZE);
        }
    }

    /* process the micro selector if the macro selector passed (or was not present) */
    if (targeted == SXM_MOD_TARGETED) {
        /* number of PAS values (zero if no micro selectors) */
        if (pcount_parsed == FALSE) {
            NEXT_TO(UINT32, pcount, SXM_CUDS_PCOUNT_SIZE);
        }

        /* process micro selectors */
        if (pcount > 0) {
            UINT32 pcode, i;
            targeted = SXM_MOD_NOT_TARGETED;
            for (i = 0; i < pcount; i++) {
                NEXT_TO(UINT32, pcode, psize);
                if (pcode == pSelect->vars[CUDS_FIELD_PAS]) {
                    targeted = SXM_MOD_TARGETED;
                    break;
                }
            }
        }

        /* if selected, move on to the action */
        if (targeted == SXM_MOD_TARGETED) {
            /* targeted, remove any active collections */
            sxm_cuds8_protocol_stop_collection(service->carid);

            /* selection with action */
            if (action != 0) {
                UINT32 idx = 0;
                BOOL malformed = TRUE;
                BOOL coupled = FALSE;
                char name[ACTION_LIST_DEPTH][SXM_RFD_METADATA_FILE_NAME_LEN_MAX];

                /* move to action offset in the AU */
                sxm_bitbuff_seek(pkt, action);

                /* parse the action list */
                while (FLAG()) {
                    malformed = FALSE;

                    /* stay in bounds of action list depth */

                    if (idx < ACTION_LIST_DEPTH) {
                        int result = BAUDOT(name[idx++],
                                            BAUDOT_MODE_START_WITH_LETTERS,
                                            SXM_RFD_METADATA_FILE_NAME_LEN_MAX,
                                            SXM_RFD_METADATA_FILE_NAME_LEN_MAX);
                        /* if action name exceeds maximum allowed length
                           or cannot be read correctly then mark as malformed */
                        if (0 != result) {
                            ERROR_PKT_EXT(SXM_GLOBAL_ID(service->carid,
                                                        CUDS_TARGET_LIST, "SXM-1367704",
                                                        FCADS_TARGET_LIST, "SXM-1367866"),
                                "Failed to decode FILENAME[%u] (read: '%s', bufSize: %u, err: %u)",
                                name[idx - 1], idx - 1, SXM_RFD_METADATA_FILE_NAME_LEN_MAX, pkt->err);
                            malformed = TRUE;
                            break;
                        }

                        SXM_CUDS_LOG_TARGET_ENTRY(service->carid, name[idx - 1]);
                    } else {
                        ERROR_PKT_EXT("SXM-1367704",
                                      "ACTION_LIST_DEPTH of %d exceeded: %d, ignoring",
                                      ACTION_LIST_DEPTH, idx + 1);
                        malformed = TRUE;
                        break;
                    }
                }

                /* validate the ACTION list */
                if (malformed == FALSE) {
                    /* only one file in FCADS Action list */
                    if ((service->carid == FCADS_TARGET_LIST) && (idx > 1)) {
                        ERROR_PKT_EXT("SXM-1367866", 
                            "More than one file within FCADS action list: noOfFiles=%u.", idx);
                        malformed = TRUE;
                    }

                    /* single file in FCADS Action list only, and must be CAU */
                    else if ((service->carid == FCADS_TARGET_LIST) &&
                        (strncmp(name[0], CUDS_FCADS_PREFIX,
                                 strlen(CUDS_FCADS_PREFIX)) != 0)) {
                        ERROR_PKT_EXT("SXM-1367866",
                            "Only CAU files are allowed within FCADS action list: file=%s", name[0]);
                        malformed = TRUE;
                    }

                    /* single file in CUDS Action list, must be either COP or CAP */
                    else if ((service->carid == CUDS_TARGET_LIST) && (idx == 1) &&
                        ((strncmp(name[0], CUDS_COP_PREFIX, strlen(CUDS_COP_PREFIX)) != 0) &&
                             (strncmp(name[0], CUDS_CAP_PREFIX, strlen(CUDS_CAP_PREFIX)) != 0))) {
                        ERROR_PKT_EXT("SXM-1367704",
                            "Only COP or CAP files are allowed within CUDS action list: file=%s", name[0]);
                        malformed = TRUE;
                    }

                    /* two files in CUDS Action List, neither one is COP or CAP */
                    else if (((service->carid == CUDS_TARGET_LIST) && (idx == 2)) &&
                        ((strncmp(name[0], CUDS_CAP_PREFIX, strlen(CUDS_CAP_PREFIX)) != 0) &&
                             (strncmp(name[0], CUDS_COP_PREFIX, strlen(CUDS_COP_PREFIX)) != 0) &&
                         (strncmp(name[1], CUDS_CAP_PREFIX, strlen(CUDS_CAP_PREFIX)) != 0) &&
                         (strncmp(name[1], CUDS_COP_PREFIX, strlen(CUDS_COP_PREFIX)) != 0))) {
                        ERROR_PKT_EXT("SXM-1367704",
                            "Only COP or CAP files are allowed within CUDS action list: file=%s, partner=%s",
                            name[0], name[1]);
                        malformed = TRUE;
                    }

                    /* two files in CUDS Action List, if first one is CAP, other must be COP */
                    else if (((service->carid == CUDS_TARGET_LIST) && (idx == 2)) &&
                        ((strncmp(name[0], CUDS_CAP_PREFIX, strlen(CUDS_CAP_PREFIX)) == 0) &&
                             (strncmp(name[1], CUDS_COP_PREFIX, strlen(CUDS_COP_PREFIX)) != 0))) {
                        ERROR_PKT_EXT("SXM-1367704",
                            "Only COP/CAP files pair is allowed within CUDS action list: file=%s, partner=%s",
                            name[0], name[1]);
                        malformed = TRUE;
                    }

                    /* two files in CUDS Action List, if first one is COP, other must be CAP */
                    else if (((service->carid == CUDS_TARGET_LIST) && (idx == 2)) &&
                        ((strncmp(name[0], CUDS_COP_PREFIX, strlen(CUDS_COP_PREFIX)) == 0) &&
                             (strncmp(name[1], CUDS_CAP_PREFIX, strlen(CUDS_CAP_PREFIX)) != 0))) {
                        ERROR_PKT_EXT("SXM-1367704",
                            "Only COP/CAP files pair is allowed within CUDS action list: file=%s, partner=%s",
                            name[0], name[1]);
                        malformed = TRUE;
                    }
                    /* two files in the CUDS Action List, must be CUDS coupled update*/
                    else if ((service->carid == CUDS_TARGET_LIST) && (idx == 2)) {
                        coupled = TRUE;
                    }
                }

                /* link in new action list entry */
                if ((0 < idx) && (malformed == FALSE)) {

                    DATA_LOCK();
                    /* one action list entry of each filename in the action list */
                    if (service->carid == CUDS_TARGET_LIST) {
                        CUDS_UPDATE_TYPE updateType;

                        if (coupled == TRUE) {
                            updateType = CUDS_COUPLED_UPDATE;
                        }
                        else {
                            updateType = CUDS_UNCOUPLED_UPDATE;
                        }
                        if (strncmp(name[0], CUDS_CAP_PREFIX,
                            strlen(CUDS_CAP_PREFIX)) == 0) {
                            sxm_cuds_init_entry(&service->currCAPAction, name[0], FWU8_CAP_IMAGE, updateType);
                        }
                        else {
                            sxm_cuds_init_entry(&service->currCOPAction, name[0], FWU8_COP_IMAGE, updateType);
                        }
                        if (coupled == TRUE) {
                            if (strncmp(name[1], CUDS_CAP_PREFIX,
                                strlen(CUDS_CAP_PREFIX)) == 0) {
                                sxm_cuds_init_entry(&service->currCAPAction, name[1], FWU8_CAP_IMAGE, updateType);
                            }
                            else {
                                sxm_cuds_init_entry(&service->currCOPAction, name[1], FWU8_COP_IMAGE, updateType);
                            }
                        }
                    }
                    else {
                        sxm_cuds_init_entry(&service->currFcadsAction, name[0], FWU8_UNDEFINED_IMAGE, CUDS_FCADS_UPDATE);
                    }
                    DATA_UNLOCK();
                }
            }
        }
    }

    return targeted;
}

/***************************************************************************//**
 * Determine if the given file is present.
 *
 * Due to requirements, a given CUDS file will be saved with different names in
 * different places. This function makes the check for the file being present a
 * little easier to handle.
 *
 * \param[in] pFileName     pointer to the name of the file to check
 * \param[in] pIsFileFound  pointer to flags to indicate if file was found, or 
 *                          NULL if this information is not needed
 *
 * \retval TRUE     File exists
 * \retval FALSE    File does not exist
 *
 ********************************************************************************/
static BOOL sxm_cuds_is_file_present(char *pFileName, SXM_CUDS_FILE_FOUND *pIsFileFound) {
    BOOL rc = FALSE;
    INT32 lrc;
    size_t sz;

    if (strncmp(pFileName, service->pCycleTable->capFileName, SXM_CUDS_FILE_NAME_MAX_SIZE) == 0) {
        lrc = sxm_file_size(CUDS_FILE_TYPE, CUDS_SERVICE_NAME, SXM_CUDS_CAP_FNAME, &sz);
        if (lrc == SXM_E_OK) {
            if (pIsFileFound != NULL) {
                pIsFileFound->fCAPFound = TRUE;
            }
            rc = TRUE;
        }
    } else if (strncmp(pFileName, service->pCycleTable->copFileName, SXM_CUDS_FILE_NAME_MAX_SIZE) == 0) {
        lrc = sxm_file_size(CUDS_FILE_TYPE, CUDS_SERVICE_NAME, SXM_CUDS_COP_FNAME, &sz);
        if (lrc == SXM_E_OK) {
            if (pIsFileFound != NULL) {
                pIsFileFound->fCOPFound = TRUE;
            }
            rc = TRUE;
        }
    }
    return rc;
}

/***************************************************************************//**
 * When targeted, check to see if file(s) in action list have already been collected.
 *
 * Go through the Action List and check to see if any files in the list have already
 * been collected. If an existing file is found then mark it as found. When done with
 * the list check to see what was found in the list. If a given file type (COP or 
 * CAP) was not part of the Action List then delete it (assume file exists and force
 * delete to avoid any "orphan" files).
 *
 ********************************************************************************/
static void sxm_cuds8_check_for_files(void) {
    INT32 rc = SXM_E_OK;
    SXM_CUDS_FILE_FOUND fileFound;
    BOOL bIsFile;
    BOOL bIsCoupled = FALSE;
    CudsAction *pAction;

    fileFound.fCAPFound = FALSE;
    fileFound.fCOPFound = FALSE;

    /* iterate through Action List looking for targeted files */
    DATA_LOCK();
    /* check for files based on what was targeted */
    if (service->carid != FCADS_TARGET_LIST) {
        if (service->currCAPAction.name[0] != '\0') {
            pAction = &service->currCAPAction;
            bIsFile = sxm_cuds_is_file_present(pAction->name, &fileFound);
            if (bIsFile == TRUE) {
                if (pAction->UpdType == CUDS_COUPLED_UPDATE) {
                    bIsCoupled = TRUE;
                }
                else {
                    /* if not a coupled update and the file to collect has been found then
                       start the update now */
                    rc = sxm_queue_put(&service->cuds_msgQueue,
                        &pAction, CUDS_MSG_UPDATE, sizeof(CudsAction),
                        MSG_PRIO_NORMAL);
                }
            }
        }
        if (service->currCOPAction.name[0] != '\0') {
            pAction = &service->currCOPAction;
            bIsFile = sxm_cuds_is_file_present(pAction->name, &fileFound);
            if (bIsFile == TRUE) {
                if (pAction->UpdType == CUDS_COUPLED_UPDATE) {
                    bIsCoupled = TRUE;
                }
                else {
                    /* if not a coupled update and the file to collect has been found then
                       start the update now */
                    rc = sxm_queue_put(&service->cuds_msgQueue,
                        &pAction, CUDS_MSG_UPDATE, sizeof(CudsAction),
                        MSG_PRIO_NORMAL);
                }
            }
        }
        if (bIsCoupled == TRUE) {
            if ((fileFound.fCAPFound == TRUE) && (fileFound.fCOPFound == TRUE)) {
                /* both files of coupled update already collected, start update */
                rc = sxm_queue_put(&service->cuds_msgQueue,
                    &pAction, CUDS_MSG_UPDATE, sizeof(CudsAction),
                    MSG_PRIO_NORMAL);
            }
        }
        /* next see if any existing files are targeted, if not then forcibly remove them */
        if (fileFound.fCAPFound == FALSE) {
            sxm_cuds_remove_file(SXM_CUDS_CAP_FNAME, service->pCycleTable->capFileName);
        }
        if (fileFound.fCOPFound == FALSE) {
            sxm_cuds_remove_file(SXM_CUDS_COP_FNAME, service->pCycleTable->copFileName);
        }
    }
    else {
        size_t sz;

        pAction = &service->currFcadsAction;
        rc = sxm_file_size(FCADS_FILE_TYPE, FCADS_SERVICE_NAME, pAction->name, &sz);
        if (rc == 0) {
            rc = sxm_queue_put(&service->cuds_msgQueue,
                               &pAction,
                               CUDS_MSG_FCADS_UPDATE,
                               sizeof(CudsAction),
                               MSG_PRIO_NORMAL);
            if (SXM_E_OK != rc) {
                ERROR_UTL("Failed to put FCADS_MSG_UPDATE (%s)",
                          sxm_sdk_format_result(rc));
            }
        }
    }
    DATA_UNLOCK();
    return;
}

/***************************************************************************//**
 * CUDS Action List function for target selection.
 *
 * \param[in] pkt bitstream binary data pointer
 * \param[in] cid target list carousel ID (CUDS or FCADS)
 *
 * \note Runs in service thread context
 *
 ********************************************************************************/
static void sxm_cuds8_target_list(SXMBitBuff *pkt, CudsCarouselID cid) {
    byte psize;
    UINT32 i;
    UINT32 offset;
    UINT16 scount;
    SXM_CUDS_TARGET targeted = SXM_MOD_NOT_TARGETED;

    /* product code size */
    NEXT_TO_ADD(byte, psize, SXM_CUDS_PSIZE_SIZE, 1);

    /* selector count */
    NEXT_TO_ADD(UINT16, scount, SXM_CUDS_SCOUNT_SIZE, 1);

    /* process the selectors in order */
    for (i = 0; (i < scount) && (targeted == SXM_MOD_NOT_TARGETED); i++) {
        ushort soffset, action;

        /* rewind bitbuff */
        sxm_bitbuff_seek(pkt, 0);

        /* skip PVN + CARID + SIGNATURE + PSIZE + SCOUNT, calculate offset in bytes */
        offset = SXM_CUDS_BUFF_SKIP_SIZE + (i * (SXM_CUDS_SOFFSET_SIZE + SXM_CUDS_ACTION_SIZE));
        sxm_bitbuff_skip(pkt, offset);

        /* next selector offset */
        NEXT_TO(ushort, soffset, SXM_CUDS_SOFFSET_SIZE);

        /* validate size of soffset */
        if ((soffset > SXM_CUDS_SOFFSET_MAX) || (soffset < SXM_CUDS_SOFFSET_MIN)) {
            ERROR_PKT_EXT(SXM_GLOBAL_ID(service->carid,
                                        CUDS_TARGET_LIST, "SXM-1367613",
                                        FCADS_TARGET_LIST, "SXM-1367854"),
                          "SOFFSET value (%u) is out of range [%u - %u]",
                          soffset, SXM_CUDS_SOFFSET_MIN, SXM_CUDS_SOFFSET_MAX);
            break;
        }
        /* next action offset */
        NEXT_TO(ushort, action, SXM_CUDS_ACTION_SIZE);
        /* validate size of action, action = 0 is valid but does nothing */
        if ((action > SXM_CUDS_ACTION_MAX) || ((action < SXM_CUDS_ACTION_MIN) && (action != 0))) {
            ERROR_PKT_EXT(SXM_GLOBAL_ID(service->carid,
                                        CUDS_TARGET_LIST, "SXM-1367614",
                                        FCADS_TARGET_LIST, "SXM-1367855"),
                          "ACTION value (%u) is out of range [%u - %u]",
                          action, SXM_CUDS_ACTION_MIN, SXM_CUDS_ACTION_MAX);
            break;
        }

        /* jump to next selector */
        sxm_bitbuff_seek(pkt, soffset);

        /* evaluate the selector */
        targeted = sxm_cuds8_evaluate(pkt, &service->selectors, psize, action);
    }
    /* if targeted check to see if file(s) already collected */
    if (targeted == SXM_MOD_TARGETED) {
        sxm_cuds8_check_for_files();
    }
    /* if this radio is NOT targeted then stop any collections that may have started */
    else {
        sxm_cuds8_protocol_stop_collection(cid);
    }
    return;
}

/***************************************************************************//**
 * Start collecting an update file via RFD.
 *
 * Called when an RFD Catalog message is received. If the selected Action is not
 * already collecting and this file is for that Action (file names match) then check
 * the DMI of the message against DMI's for the service. If a match is found then 
 * start the RFD service to collect this file.
 *
 * \param[in] pAction    Pointer to the Action being checked (COP, CAP, FCADS).
 * \param[in] pRfd       Pointer to the RFD packet to check.
 *
 ********************************************************************************/
static void sxm_cuds_start_collecting(CudsAction *pAction, SXMRfdMetadata *pRfd) {

    /* start collection if name in Action List matches the RFD metadata name */
    if ((strequ(pRfd->name, pAction->name)) && (pAction->collecting == FALSE)) 
    {
        INT32 lrc, idx;
        SXMDMIList dmis;
        size_t sz;
        BOOL bFileFound = FALSE;

        /* if the update file is not available, start collecting it */
        if (pAction->UpdType != CUDS_FCADS_UPDATE) {
            bFileFound = sxm_cuds_is_file_present(pRfd->name, NULL);
        } else {
            lrc = sxm_file_size(FCADS_FILE_TYPE, FCADS_SERVICE_NAME, pRfd->name, &sz);
            if (lrc == 0) {
                bFileFound = TRUE;
            }
        }
        if (bFileFound == FALSE) {
            /* extract current DMI list */
            sxm_sxi8_extract_dmis(CUDS_DSI, &dmis);

            /* start (continue) collection */
            for (idx = 0; idx < dmis.dmic; idx++) {
                if (dmis.dmis[idx] == pRfd->dmi) {
                    lrc = sxm_cuds8_lli_rfd_start(pRfd);
                    if (lrc != SXM_E_OK) {
                        WARN_LLI("Failed to start update %s (%s)",
                            pRfd->name, sxm_sdk_format_result(lrc));
                    }
                    else {
                        pAction->collecting = TRUE;
                    }

                    break;
                }
            }
        }
    }

    return;
}

/***************************************************************************//**
 * Validate RFD file Block Size
 *
 * This function will check all values of BLKSIZE in the RFD header received
 * to make sure all are equal to the specified size.
 *
 * \param[in] rfd pointer to RFD message header data
 *
 * \retval TRUE     All values for BLKSIZE valid
 * \retval FALSE    value for BLKSIZE not equal to size specified
 *
 ********************************************************************************/
static BOOL sxm_cuds8_is_blksize_valid(SXMRfdMetadata *rfd) {
    BOOL bIsValid = TRUE;
    INT8 i;

    for (i = 0; i < rfd->nfrags; i++) {
        if (rfd->fragment[i].blksize != SXM_CUDS_MAX_BLKSIZE) {
            bIsValid = FALSE;
            break;
        }
    }
    return bIsValid;
}

/***************************************************************************//**
 * CUDS Carousel Dispatch
 *
 * Called by the service thread when an CUDS Access Unit is assembled and
 * ready to process.
 *
 * \param[in] pkt bitstream binary data pointer
 * \param[in] packet packet pointer
 * \param[in] pl packet length
 * \param[in] dmi DMI used to deliver this AU
 *
 * \retval NONE
 *
 * \note Runs in service thread context
 *
 ********************************************************************************/
static void sxm_cuds8_complete(SXMBitBuff *pkt, byte *packet, uint pl, ushort dmi) {
    SXMPacket fp;
    uint pvn;

    ENTER_PKT("(pkt: %p, packet: %p, pl: %d, dmi: %u)", pkt, packet, pl, dmi);

    fp.packet = packet;
    fp.pl = pl;

    /* CRC Check */
    if (sxm_crc32_check(packet, pl, &fp.crc) == 0) {
        WARN_PKT_EXT("SXM-1367712", "CRC check failed. AU CRC: 0x%X", fp.crc);
        LEAVE_PKT("");
        return;
    }

    /* Protocol Version */
    NEXT(pvn, SXM_CUDS_PVN_SIZE);
    if (pvn != CUDS_PVN) {
        ERROR_PKT_EXT("SXM-1367608", "Unsupported PVN (%u != %u)", pvn, CUDS_PVN);
        LEAVE_PKT("Wrong PVN %u)", pvn);
        return;
    }

    /* Carousel ID */

    NEXT_TO(CudsCarouselID, service->carid, SXM_CUDS_CARID_SIZE);

    /* Dispatch Carousel */
    switch (service->carid) {
        /*
        * The Target List carousels deliver Target List selectors
        * which can be evaluated to determine if the hosted module is
        * targeted (or detargeted) for an update. The hosted module may
        * be targeted for either a CUDS update (CUDS_TARGET_LIST) or an
        * FCADS update (FCADS_TARGET_LIST) depending on which Target List
        * carousel is being processed.
        *
        * If the module is targeted, an action list entry is added to the
        * action list which contains the filename(s) of the update file(s)
        * to be collected and applied, or in the case of detargeting, the
        * associated action list entries are removed.
        *
        * Each Target List has a unique 16-bit signature
        * which is used to prevent reevalating an identical target list.
        *
        * If the hosted module is detargeted, any ongoing CUDS or FCADS
        * RFD update file collections are removed from the RFD engine and
        * the action list.
        *
        */
        case CUDS_TARGET_LIST:
        case FCADS_TARGET_LIST:
        {
            UINT16 signature;

            NEXT_TO(UINT16, signature, SXM_CUDS_SIG_SIZE);

            SXM_CUDS_LOG_TARGET_AU(service->carid, signature);

            /* cancel the associated protocol timer */
            if ((service->protocol_timer_handle[service->carid] != 0) &&
                (sxm_timers_is_active_timer(service->protocol_timer_handle[service->carid]))
                == TRUE) {
                sxm_timers_stop_timer(service->protocol_timer_handle[service->carid]);
                sxm_timers_delete_timer(service->protocol_timer_handle[service->carid]);
                service->protocol_timer_handle[service->carid] = 0;
            }

            /* process if target list has been updated */
            if (signature != service->signature[service->carid]) {
                /* process the Target List */
                (void)sxm_cuds8_target_list(pkt, service->carid);
                /* save most recent Target List signature */
                service->signature[service->carid] = signature;

                SXM_CUDS_LOG_TARGET_DATA_COMPLETE(service->carid, signature);
            }
        }
        break;

        /*
        * The RFD Catalog Carousel delivers Metadata describing the update
        * files across the universe of modules targeted for an update.
        * These metadata are only of interest if the hosted module is
        * currently a member of a targeted set.  The hosted module may be
        * targeted for either a CUDS update, an FCADS update, or both.
        *
        * The RFD Catalog entry contains the filename of the update file to
        * be collected.  If the RFD catalog entry qualifies as metadata of
        * interest, it is forwarded to the RFD engine which will attempt to
        * start collection for the update file.  An RFD Catalog Entry becomes
        * metadata of interest and is forwarded to the RFD engine if and
        * only if _ALL_ of the following conditions are true:
        *
        * (1) The hosted module is currently being targeted for an update.
        * (2) The update file name associated with the RFD catalog entry matches
        *     a filename in the Action List.
        * (3) The DMI value in the metadata matches to one of the DMI in the
        *     current DMI list for the service.
        *
        * If these condition are not met, the incoming RFD Catalog entry is
        * discarded.
        *
        */
        case CUDS_RFD_CATALOG:
        {
            SXMRfdMetadata rfd;

            DATA_LOCK();

            /* process RFD metadata if module is targeted */
            if (IS_UPDATE_NEEDED) {
                /* parse RFD */
                if (sxm_rfd_parse(pkt, &rfd)) {
                    ERROR_PKT_EXT("SXM-1490540", "Error during metadata parsing, skipping packet.");
                }
                else if (rfd.carid != CUDS_RFD_BLOCK) {
                    ERROR_PKT_EXT("SXM-1490505", "Error RFD Metadata CARID field: (%d) out of spec.", rfd.carid);
                }
                else if (rfd.nfrags > SXM_RFD_NUM_FRAGMENTS_MAX) {
                    ERROR_PKT_EXT("SXM-1490519", "Error RFD Metadata Number of Fragments (%u) out of spec.", rfd.nfrags);
                }
                else if (sxm_cuds8_is_blksize_valid(&rfd) == FALSE) {
                    ERROR_PKT_EXT("SXM-1490523", "Error RFD Metadata BLKSIZE out of spec.");
                }
                else {
                    sxm_cuds_start_collecting(&service->currCAPAction, &rfd);
                    sxm_cuds_start_collecting(&service->currCOPAction, &rfd);
                    sxm_cuds_start_collecting(&service->currFcadsAction, &rfd);

                    SXM_CUDS_LOG_METADATA_AU(service->carid, rfd.name, rfd.dmi);
                }
            }

            DATA_UNLOCK();

        }
        break;

        /*
        * The RFD Block Carousel delivers data blocks associated with update
        * files across the universe of modules targeted for an update.  These
        * blocks are only of interest if the hosted module is currently a
        * member of a targeted set.  The hosted module may be targeted
        * for either a CUDS update, an FCADS update, or both.
        *
        * If the incoming block qualifies as a block of interest, it is added
        * to the RFD engine which will attempt to collect it to build the
        * update file.  A block becomes of interest and is added to collection
        * if and only if _ALL_ of the following conditions are true:
        *
        * (1) The hosted module is currently being targeted for an update.
        * (2) The update file associated with the incoming block is currently
        *     being collected by the RFD engine.
        * (3) The DMI of the access unit associated with the data block
        *     matches the the DMI specified for this file collection.
        * (4) The Carousel ID of the access unit containing the data block
        *     matches the carousel ID specified for this file collection.
        *
        * If these conditions are not met, the incoming block is discarded.
        * In the case of DMI or CARID mismatch, the collection is removed.
        *
        */
        case CUDS_RFD_BLOCK:
        {
            UINT8 slot_id;
            INT32 rc;
            SXMRfdMetadata meta;
            UINT16 fid;

            LOCK(service->service_mutex);

            /* process RFD blocks if module is being targeted */
            if (IS_UPDATE_NEEDED) {
                /* fragment ID this data block */
                NEXT_TO(ushort, fid, SXM_CUDS_FID_SIZE);

                /* adding RFD data to collections */
                for (slot_id = 0; slot_id < service->rfd.nslots; slot_id++) {
                    /* look for busy slots */
                    rc = sxm_cuds8_lli_rfd_status(slot_id, &meta);
                    if (rc == SXM_E_OK) {
                        UINT8 frag;

                        /* for each fragment */
                        for (frag = 0; frag < meta.nfrags; frag++) {
                            if (fid == meta.fragment[frag].id) {
                                if ((dmi == meta.dmi) && (service->carid == meta.carid)) {
                                    SXM_CUDS_LOG_RFD_DATA_AU(service->carid, meta.name, pl);
                                    rc = sxm_cuds8_lli_rfd_add(packet, (INT32)pl);
                                } else
                                    (void)sxm_cuds8_lli_rfd_remove(slot_id);
                                break;
                            }
                        }

                        /* busy slot for this file was found, ...done. */
                        if (frag != meta.nfrags)
                            break;
                    }
                }
            }
            /* no valid target, remove anything being collected */
            else {
                for (slot_id = 0; slot_id < service->rfd.nslots; slot_id++) {
                    rc = sxm_cuds8_lli_rfd_status(slot_id, &meta);
                    if (rc == SXM_E_OK) {
                        /* remove the collection */
                        sxm_cuds8_lli_rfd_remove(slot_id);
                    }
                }
            }

            UNLOCK(service->service_mutex);

        }
        break;

        default:
        {
            ERROR_PKT_EXT("SXM-1367768", "Unsupported Carousel ID: %d", service->carid);
        }

    }

    SXM_CUDS_LOG_AU_PACKET(service->carid, pl, dmi);

    LEAVE_PKT("(Cid = %d)", service->carid);
    return;
}

/***************************************************************************//**
 * CUDS service thread Callback entry point
 *
 * \param[in] buff Access Unit buffer pointer
 * \param[in] pl packet length
 * \param[in] dsuser user context pointer
 * \param[in] dsi
 * \param[in] dmi
 *
 * \retval NONE
 *
 * \note Runs in service thread context
 *
 ********************************************************************************/
void sxm_cuds8_complete_au(ptr buff, size_t pl, ptr dsuser, UINT16 dsi, UINT16 dmi) {
    SXMBitBuff pkt;

    UNUSED_VAR(dsi);

#ifdef SXM_DEBUG_PKT_METRICS
    // Update statistics
    cuds_packets++;
    cuds_bytes += pl;
#endif //#ifdef SXM_DEBUG_PKT_METRICS

    ENTER_PKT("(buff: %p, pl: %d, dsuser: %p, dsi: %d, dmi: %d)",
              buff, pl, dsuser, dsi, dmi);

    /* initialize the bit buffer */
    sxm_bitbuff_setup(&pkt, (byte*)buff, (uint)(pl - CRC_BYTELEN));

    /* dispatch carousel processing */
    sxm_cuds8_complete(&pkt, buff, (uint)pl, dmi);

    LEAVE_PKT("");
    return;
}

/************************************************************************
*                                                                      *
*            Protocol Level                                            *
*            ==============                                            *
*                                                                      *
************************************************************************/
/*******************************************************************************
*
* Start the CUDS service at the protocol level.
*
* /param[in]    pService    Pointer to the service memory structure
*
* /retval   SXM_E_OK        service protocol start completed successfully.
* /retval   SXM_E_STATE     service already started.
* /retval   SXM_E_FAULT     Pointer pService passed with NULL value.
*
********************************************************************************/
INT32 sxm_cuds8_protocol_start(CudsService *pService) {
    INT32 rc;

    do {
        INT32 lrc;
        size_t fsize;

        if (NULL != service) {
            // Already started
            rc = SXM_E_STATE;
            break;
        }
        if (pService == NULL) {
            rc = SXM_E_FAULT;
            break;
        }

        service = pService;

        rc = sxm_cuds_cfile_open(pService);

        if (rc != SXM_E_OK) {
            service = NULL;
            break;
        }

        /* create the CUDS protocol timer */
        if (sxm_timers_create_timer(CUDS_PROTOCOL_TIMEOUT,
                                    &(service->protocol_timer_handle[CUDS_TARGET_LIST]), ONESHOT,
                                    &sxm_cuds8_protocol_cuds_timeout, NULL) == FALSE) {
            ERROR_UTL("Failed to create CUDS protocol timer");
            service = NULL;
            rc = SXM_E_ERROR;
            break;
        }

        /* create the FCADS protocol timer */
        if (sxm_timers_create_timer(FCADS_PROTOCOL_TIMEOUT,
                                    &(service->protocol_timer_handle[FCADS_TARGET_LIST]), ONESHOT,
                                    &sxm_cuds8_protocol_fcads_timeout, NULL) == FALSE) {
            ERROR_UTL("Failed to create FCADS protocol timer");

            sxm_timers_delete_timer(service->protocol_timer_handle[CUDS_TARGET_LIST]);
            service = NULL;
            rc = SXM_E_ERROR;
            break;
        }

        /* if the C-File has file name(s) then verify file(s) exist, otherwise delete name(s) from C-File */
        if (service->pCycleTable->capFileName[0] != '\0') {
            lrc = sxm_file_size(CUDS_FILE_TYPE,
                                CUDS_SERVICE_NAME,
                                SXM_CUDS_CAP_FNAME,
                                &fsize);
            if (lrc != SXM_E_OK) {
                memset(service->pCycleTable->capFileName, 0, SXM_CUDS_FILE_NAME_MAX_SIZE);
                SXM_CUDS_SAVE_FILES;
            }
        }
        if (service->pCycleTable->copFileName[0] != '\0') {
            lrc = sxm_file_size(CUDS_FILE_TYPE,
                                CUDS_SERVICE_NAME,
                                SXM_CUDS_COP_FNAME,
                                &fsize);
            if (lrc != SXM_E_OK) {
                memset(service->pCycleTable->copFileName, 0, SXM_CUDS_FILE_NAME_MAX_SIZE);
                SXM_CUDS_SAVE_FILES;
            }
        }

    } while (FALSE);

    return rc;
}

/*******************************************************************************
*
* Stop the CUDS protocol.
*
********************************************************************************/
void sxm_cuds8_protocol_stop(void) {
    INT32 rc;

    /* cycle file */
    if (service->pCycle != NULL) {
        /* commit this database table */
        rc = sxm_cuds8_commit(NULL);
        if (rc != SXM_E_OK) {
            ERROR_DBF("Unable to store C-File (%s)",
                      sxm_sdk_format_result(rc));
        }
        /* done with the cycle file */
        sxm_cfile_close(service->pCycle, NULL);
    }

    sxe_free(service->pCycleData);
    service->pCycleData = NULL;

    /* reset service pointer */
    service = NULL;

    return;
}
