/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_bcatimage_protocol.c
 * \author Eugene Lopatukhin
 * \date 4/8/2016
 *
 * Implementation of the SXM SDK for Integrated Category Background Image Service
 *
 ********************************************************************************/

#include <sxm_build.h>

#if SXM_USE_BCATIMAGE

#define DEBUG_TAG "bcatimage"
#include "util/sxm_image_internal.h"
#include "sxm_bcatimage_internal.h"

#ifdef SXM_DEBUG_PKT_METRICS
SXESDK_API UINT32 bcatimage_packets;
SXESDK_API UINT32 bcatimage_bytes;
#endif

static BCatImageService *service = NULL;
static BCatImageUpdate *upd = NULL; 

/* internal helper functions */
static void sxm_bcatimage_handle_assignment(SXMBitBuff *pkt);
static int sxm_bcatimage_process_assignment_data(bCatImageAssignmentData *pAssignmentData);
static void sxm_bcatimage_make_bcatimage_fname(char *fname, UINT8 backid, UINT8 ver);
static void sxm_bcatimage_protocol_clean_slots(void);

/* image type to character mapping */    
static char iType[MAX_BCAT_IMAGE_TYPE] = {'P', 'L'};

#define DATA_LOCK() sxm_mutex_lock(&(service->service_mutex))
#define DATA_UNLOCK() sxm_mutex_unlock(&(service->service_mutex))


/*****************************************************************************//**
 *
 * \brief Process assignment data and update runtime configuration.
 *
 * This function processes assignment data and updates runtime configuration.
 *
 * \param[in] bCatImageAssignmentData       Pointer to the parsed assignment data.
 *
 ********************************************************************************/
static int sxm_bcatimage_process_assignment_data(bCatImageAssignmentData *pAssignmentData) {
    int i, j;
    char fname[SXM_BCATIMAGE_IMAGE_FNAME_CHARS];
    int rc;

    DATA_LOCK();

    /* start update transaction */
    rc = sxm_tfile_start(service->dbfile);
    if (SXM_E_OK == rc) {
        /* go through the list and if id provided for category update runtime configuration mapping */
        for (i = 0; i < pAssignmentData->catAssignCount; i++) {
            /* if have valid image id update assigment information */
            if (pAssignmentData->catAssignImageId[i] != SXM_BCATIMAGE_INVALID_IMAGE_ID) {
                bcatImageAssignmentInfo.catAssignImageId[i].valid = 1;
                bcatImageAssignmentInfo.catAssignImageId[i].catAssignImageId = pAssignmentData->catAssignImageId[i];
            } else {
                bcatImageAssignmentInfo.catAssignImageId[i].valid = 0;
                bcatImageAssignmentInfo.catAssignImageId[i].catAssignImageId = 0;
            }
        }

        /* go through the list and if id provided for deletion delte all image files for this id */
        for (i = 0; i < pAssignmentData->catDeleteCount; i++) {
            /* if have valid image id update assigment information and image id not 0 (default image) */
            if ((pAssignmentData->catDeleteImageId[i] != SXM_BCATIMAGE_INVALID_IMAGE_ID) &&
                (pAssignmentData->catDeleteImageId[i] != 0)) {

                /* go through all version for specific image id */
                for (j = 0; j <= SXM_BCATIMAGE_FILE_VER_MAX_VAL; j++) {
                    sxm_bcatimage_make_bcatimage_fname(fname, pAssignmentData->catDeleteImageId[i], (UINT8)j);
                    sxm_file_remove('F', SXM_BCATIMAGE_SERVICE_NAME, fname);
                }

                /* remove this image id from all instances of catId to imageID table */
                for (j = 0; j < SXM_BCATIMAGE_CATID_MAX_NUM_CNT; j++) {
                    if (bcatImageAssignmentInfo.catAssignImageId[j].valid && 
                        bcatImageAssignmentInfo.catAssignImageId[j].catAssignImageId == pAssignmentData->catDeleteImageId[i]) {

                        bcatImageAssignmentInfo.catAssignImageId[j].valid = 0;
                        bcatImageAssignmentInfo.catAssignImageId[j].catAssignImageId = 0;
                    }
                }

                /* remove this image id from imageId to version table */
                if (bcatImageVersionInfo.fileVerForImageId[pAssignmentData->catDeleteImageId[i]].valid) {
                    bcatImageVersionInfo.fileVerForImageId[pAssignmentData->catDeleteImageId[i]].valid = 0;
                    bcatImageVersionInfo.fileVerForImageId[pAssignmentData->catDeleteImageId[i]].fileVerForImageId = 0;
                }
            }
        }

        EVENT_PKT("ASSIGNMENT VERSION UPDATE: %u -> %u",
                  bCatImageCurAssignmentTabVer,
                  pAssignmentData->backver);

        /* update assgnment version to new assignment version just processed */
        bCatImageCurAssignmentTabVer = pAssignmentData->backver;

        /* commit current transactions */
        rc = sxm_tfile_commit(service->dbfile);
        if (SXM_E_OK != rc) {
            ERROR_DBF("DB commit failed");
        }
    }
    else {
        ERROR_DBF("DB transaction start failed");
    }

    DATA_UNLOCK();

    /* inform application assignment table change took place */
    if ((SXM_E_OK == rc) && (service->request != NULL)) {
        service->request(SXM_BCATIMAGE_UPDATE,
                         SXM_BCATIMAGE_ASSIGNMENT_TABLE,
                         SXM_BCATIMAGE_INVALID_IMAGE_ID,
                         service->usercx);
    }

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Handle incoming data packets for the Assignment Table Carousel.
 * 
 * This function decodes data packets for Background Image Assignment carousel.
 *
 * \param[in] pkt       Pointer to the data stream to decode.
 *
 ********************************************************************************/
static void sxm_bcatimage_handle_assignment(SXMBitBuff *pkt) {
    UINT16 backver;
    UINT16 count;
    bCatImageAssignmentData *pAssignmentDataTemp = &service->assignmentDataTemp;
    int rc = SXM_E_OK;

    /* read background image assignment version */
    NEXT_TO(UINT16, backver, SXM_BCATIMAGE_BACKVER_SIZE);

    DEBUG_PKT("Incoming Assignment version %u", backver);

    /* if received version is different than what we have need to process payload */
    if (backver == bCatImageCurAssignmentTabVer)
    {
        DEBUG_PKT("Skipped already saved version %u", backver);
    }
    else
    {
        /* store image assignment version */
        pAssignmentDataTemp->backver = backver;

        /* parse assignment category data */
        NEXT_TO(UINT8, pAssignmentDataTemp->catAssignCount, SXM_BCATIMAGE_COUNT_ASSIGN_SIZE);

        if (pAssignmentDataTemp->catAssignCount > 0) {
            if (pAssignmentDataTemp->catAssignCount <= SXM_BCATIMAGE_MAX_ENTRIES) {

                /* extract all image id's in the list */
                for (count = 0; count < pAssignmentDataTemp->catAssignCount; count++) {
                    /* extract image id if present */
                    if (FLAG()) {
                        NEXT_TO(UINT8, pAssignmentDataTemp->catAssignImageId[count], SXM_BCATIMAGE_IMAGEID_SIZE);

                        if (pAssignmentDataTemp->catAssignImageId[count] > SXM_BCATIMAGE_IMAGE_ID_MAX_VAL) {
                            rc = SXM_E_ERROR;
                            ERROR_PKT("Invalid ABACKID: %u > %u",
                                pAssignmentDataTemp->catAssignImageId[count],
                                SXM_BCATIMAGE_IMAGE_ID_MAX_VAL);
                        }
                    } else {
                        pAssignmentDataTemp->catAssignImageId[count] = SXM_BCATIMAGE_INVALID_IMAGE_ID;
                    }
                }
            } else {
                rc = SXM_E_ERROR;
                ERROR_PKT("Invalid ACNT: %u <= %u",
                    pAssignmentDataTemp->catAssignCount,
                    SXM_BCATIMAGE_MAX_ENTRIES);
            }
        }

        /* parse deletion category data */
        NEXT_TO(UINT8, pAssignmentDataTemp->catDeleteCount, SXM_BCATIMAGE_COUNT_DELETE_SIZE);

        if (pAssignmentDataTemp->catDeleteCount > 0) {
            if (pAssignmentDataTemp->catDeleteCount <= SXM_BCATIMAGE_CATID_DELETE_MAX_NUM_CNT) {
                /* extract all image id's in the list */
                for (count = 0; count < pAssignmentDataTemp->catDeleteCount; count++) {
                    NEXT_TO(UINT8, pAssignmentDataTemp->catDeleteImageId[count], SXM_BCATIMAGE_IMAGEID_SIZE);

                    if (pAssignmentDataTemp->catDeleteImageId[count] > SXM_BCATIMAGE_IMAGE_ID_MAX_VAL) {
                        rc = SXM_E_ERROR;
                        ERROR_PKT("Invalid DBACKID: %u > %u",
                            pAssignmentDataTemp->catDeleteImageId[count],
                            SXM_BCATIMAGE_IMAGE_ID_MAX_VAL);
                    }
                }
            } else {
                rc = SXM_E_ERROR;
                ERROR_PKT("Invalid DCNT: %u <= %u",
                    pAssignmentDataTemp->catDeleteCount,
                    SXM_BCATIMAGE_CATID_DELETE_MAX_NUM_CNT);
            }
        }

        /* check for extra data and consume it if present */
        if (FLAG()) {
            UINT8 extcnt;
            NEXT_TO(UINT8, extcnt, SXM_BCATIMAGE_EXTCNT_SIZE);
            SKIP((extcnt + 1) * SXM_ARCH_BITS_IN_BYTE);
        }

        /* allign for stuffing bits */
        ALIGN();

        /* if no errors in parsing assignment data go ahead and process it */
        if ((SXM_E_OK == rc) && (pkt->err == 0)) {
            rc = sxm_bcatimage_process_assignment_data(pAssignmentDataTemp);

            if (SXM_E_OK == rc) {
                EVENT_PKT("PROCESSED ASSIGNMENT VERSION %u", backver);
            }
        }
        else {
            ERROR_PKT("Failed to read Background Image Assignment");
        }
    }

    return;
}

/*****************************************************************************//**
 *
 * \brief Stores metadata CRC and status
 * 
 * This function stores metadata CRC and sets flag based on metadata type.
 *
 * \param[in] pMetadata       Received metadata.
 *
 ********************************************************************************/
static void bcatimage_set_meta_crc(const SXMRfdMetadata *pMetadata) {
   if (pMetadata->carid == SXM_BCATIMAGE_DOWNLD_P_CARID) {
       service->rfdStatus.received[BCATIMAGE_METADATA_TYPE_P] = TRUE;
       service->rfdStatus.metadataCRC[BCATIMAGE_METADATA_TYPE_P] = 
           pMetadata->crc;
   }
   else if (pMetadata->carid == SXM_BCATIMAGE_DOWNLD_L_CARID) {
       service->rfdStatus.received[BCATIMAGE_METADATA_TYPE_L] = TRUE;
       service->rfdStatus.metadataCRC[BCATIMAGE_METADATA_TYPE_L] =
           pMetadata->crc;
   }
   
   return;
}

/*****************************************************************************//**
 *
 * \brief Returns update status appropriate for specified Carousel ID.
 * 
 * \param[in] carId       Carousel ID.
 *
 * \return  Pointer to valid BCatImageRFDStatus data
 *          or NULL if update is not supported.
 *
 ********************************************************************************/
static BCatImageRFDStatus *sxm_bcatimage_get_update_status(byte carId) {

    BCAT_IMAGE_TYPE imageType = MAX_BCAT_IMAGE_TYPE;
    BCatImageRFDStatus *pStatus = NULL;

    switch (carId) {
        case SXM_BCATIMAGE_DOWNLD_P_CARID:
            imageType = PORTRAIT;
            break;

        case SXM_BCATIMAGE_DOWNLD_L_CARID:
            imageType = LANDSCAPE;
            break;

        default:
            ERROR_PKT("Invalid metadata CAR ID: %u", carId);
            return NULL;
    }

    if (service->imageType == imageType) {
        pStatus = &service->rfdStatus;
    }
    else {
        DEBUG_PKT("Ignoring CARID %u RFD. "
                  "Service configured for image type %d.",
                  carId, service->imageType);
    }

    return pStatus;
}

/*****************************************************************************//**
 *
 * \brief Verifies metadata format and checks if update is required
 *        over the current version.
 * 
 * \param[in] pMetadata  Pointer to SXMRfdMetadata structure
 *
 * \retval  TRUE  metadata verification success and update is required
 * \retval  FALSE metadata verification failed or update is not required
 *
 ********************************************************************************/
static BOOL sxm_bcatimage_check_metadata(const SXMRfdMetadata *pMetadata) {

    BOOL updateRequired = TRUE;

    if (strlen(&pMetadata->name[0]) == BCATIMAGE_UPDATE_FNAME_CHARS) {
        if (BCATIMAGE_UPDATE_FNAME_PREFIX_P == pMetadata->name[0]) {
            if (SXM_BCATIMAGE_DOWNLD_P_CARID != pMetadata->carid) {
                ERROR_PKT("Portrait file in CarId %u detected", pMetadata->carid);
                updateRequired = FALSE;
            }
        }
        else if (BCATIMAGE_UPDATE_FNAME_PREFIX_L == pMetadata->name[0]) {
            if (SXM_BCATIMAGE_DOWNLD_L_CARID != pMetadata->carid) {
                ERROR_PKT("Landscape file in CarId %u detected", pMetadata->carid);
                updateRequired = FALSE;
            }
        }
        else {
            ERROR_PKT("Invalid update filename %s.", &pMetadata->name[0]);
            updateRequired = FALSE;
        }

        if (TRUE == updateRequired) {
            int updateVersion = atoi(&pMetadata->name[1]);

            if (updateVersion < 0) {
                ERROR_PKT("Invalid metadata version %d in file %s",
                          updateVersion, &pMetadata->name[0]);
                updateRequired = FALSE;
            }
            else if (updateVersion <= (int)bcatImageVersionInfo.updateFileVersion) {
                DEBUG_PKT("RFD update '%s' not needed for version %u",
                    &pMetadata->name[0], bcatImageVersionInfo.updateFileVersion);
                updateRequired = FALSE;
            }
        }
    }
    else {
        ERROR_PKT("Invalid update filename %s.", &pMetadata->name[0]);
        updateRequired = FALSE;
    }

    return updateRequired;
}

/*****************************************************************************//**
 *
 * \brief Handle incoming data packets for the Update File Metadata.
 * 
 * This function decodes data packets for Update File Metadata carousel.
 *
 * \param[in] pkt       Pointer to the data stream to decode
 * \param[in] buff      Pointer to the buffer
 * \param[in] pl        Buffer length
 *
 ********************************************************************************/
static void sxm_bcatimage_handle_update_fmetadata(SXMBitBuff *pkt,
    const byte *buff, uint pl) {

    do
    {
        int rc = 0;
        uint ret, crc;
        BCatImageRFDStatus *pRfdStatus;
        SXMRfdMetadata incomingMetadata;

        if ((service->rfdStatus.received[BCATIMAGE_METADATA_TYPE_L] == TRUE) ||
            (service->rfdStatus.received[BCATIMAGE_METADATA_TYPE_P] == TRUE)) {
            crc = sxm_crc32_get(buff, (uint)pl);
            if ((crc == service->rfdStatus.metadataCRC[BCATIMAGE_METADATA_TYPE_L]) ||
                (crc == service->rfdStatus.metadataCRC[BCATIMAGE_METADATA_TYPE_P])) {
                DEBUG_PKT("Metadata is already processed. AU CRC: 0x%X", crc);
                break;
            }
        }

        ret = sxm_crc32_check(buff, (uint)pl, &crc);
        if (ret == 0) {
            WARN_PKT("Metadata CRC check failed. AU CRC: 0x%X", crc);
            break;
        }

        if (0 != sxm_rfd_parse(pkt, &incomingMetadata))
        {
            ERROR_PKT("Failed to parse RFD Metadata");
            break;
        }

        incomingMetadata.crc = crc;

        DEBUG_PKT("Incoming metadata CARID: %u, FILE: %s, ID of frag 0: %u, CRC: 0x%X",
                  incomingMetadata.carid, &incomingMetadata.name[0],
                  incomingMetadata.fragment[0].id, incomingMetadata.crc);

        pRfdStatus = sxm_bcatimage_get_update_status(incomingMetadata.carid);
        if (NULL == pRfdStatus)
        {
            bcatimage_set_meta_crc(&incomingMetadata);
            break;
        }

        /* Verify metadata and check if this update is required */
        if (FALSE == sxm_bcatimage_check_metadata(&incomingMetadata))
        {
            bcatimage_set_meta_crc(&incomingMetadata);
            break;
        }

        rc = sxm_lli_rfd_start(service->lli, &incomingMetadata);
        if (rc == SXM_E_NOENT)
        {
            DEBUG_PKT("Not enough free slots to start update, cleaning");
            sxm_bcatimage_protocol_clean_slots();
            rc = sxm_lli_rfd_start(service->lli, &incomingMetadata);
        }

        if (rc != SXM_E_OK)
        {
            ERROR_PKT("Failed to start update %s (%s)",
                      &incomingMetadata.name[0], sxm_sdk_format_result(rc));
            break;
        }

        /* Start collection of RFD file */
        pRfdStatus->state = BCATIMAGE_RFD_STATE_COLLECTING;
        bcatimage_set_meta_crc(&incomingMetadata);
        EVENT_PKT("STARTED COLLECTING: CARID: %u, FILE: %s",
            incomingMetadata.carid, &incomingMetadata.name[0]);

    } while (FALSE);

    return;
}

/*****************************************************************************//**
 *
 * \brief Make bacground category image name.
 * 
 * This function makes bacground category image name.
 *
 * \param[in] fname       Pointer to the file name which gets populated.
 * \param[in] id          Image id.
 * \param[in] ver         Image version 
 *
 ********************************************************************************/
static void sxm_bcatimage_make_bcatimage_fname(char *fname, UINT8 id, UINT8 ver) {
    sxm_sprintf(fname,"B%c_%02d_V%03d.jpg", iType[service->imageType], id, ver);
}

/*****************************************************************************//**
 *
 * \brief Process update file header.
 * 
 * This function processed update file header.
 *
 ********************************************************************************/
static int sxm_bcatimage_process_update_header(SXMBitBuff *pkt) {
    int rc = SXM_E_OK;
    int i;

    NEXT_TO(UINT8, upd->ucnt, SXM_BCATIMAGE_UCNT_SIZE);

    if (IS_IN_RANGE(upd->ucnt, SXM_BCATIMAGE_UCNT_VAL_MIN, SXM_BCATIMAGE_UCNT_VAL_MAX)) {
        /* parse header info */
        for (i = 0; i < upd->ucnt; i++) {
            NEXT_TO(UINT8, upd->fInfo[i].backid, SXM_BCATIMAGE_BACKID_SIZE);
            NEXT_TO(UINT8, upd->fInfo[i].ver, SXM_BCATIMAGE_VER_SIZE);
            NEXT(upd->fInfo[i].offset, SXM_BCATIMAGE_OFFSET_SIZE) + 1;
        }
    } else {
        ERROR_PKT("File header UCNT %d out of range.", upd->ucnt);
        rc = SXM_E_ERROR;
    }

    if (0 != pkt->err) {
        rc = SXM_E_ERROR;
        ERROR_UPD("File header reading failed");
    }

    return rc;
}

/*****************************************************************************//**
 *
 *
 * Function    :  sxm_bcatimage_update_process
 *
 * Description :  Process update file single image.
 *
 * Parameters  : 
 *          1  :  rfd - Pointer to RFD file meta data.
 *          2  :  pkt - Pointer to RFD file buffer
 *          3  :  pArg - User data pointer
 *
 * Returns     :  SXM_E_OK = Image processed successfully.
 *             :  SXM_E_STATE = Need to stop processing due to service stop
 *             :  SXM_E_NOENT = All images progessed
 *             :  SXM_E_PIPE = Unable to store file.
 *             :  SXM_E_CORRUPT = Bad RFD file
 *
 * Note        :  Non SXM_E_OK result stops processing
 *
 ********************************************************************************/
int sxm_bcatimage_update_process(const SXMRfdMetadata *rfd, SXMBitBuff *pkt,
    ptr pArg) {

    SXM_FILE *out = NULL;
    char fname[SXM_BCATIMAGE_IMAGE_FNAME_CHARS];
    size_t bCount;
    byte catId;
    SXMStatus status;

    UNUSED_VAR(pArg);

    ENTER_UPD("rfd: %p, pkt: %p", rfd, pkt);

    (void)sxm_bcatimage_status(&status);
    if (status.service == SXM_SERVICE_STOPPING) {
        upd->rc = SXM_E_STATE;
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_STATE));
        return SXM_E_STATE;
    }

    /* go through each update file */
    if (upd->idx >= upd->ucnt) {
        upd->rc = SXM_E_NOENT;
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_NOENT));
        return SXM_E_NOENT;
    }

    upd->rc = SXM_E_OK;

    switch (0) { default: {

        /* defensive programming for getting image id out of range in this case just ignore */
        if (upd->fInfo[upd->idx].backid >= SXM_BCATIMAGE_IMAGE_ID_MAX_NUM_CNT) {
            ERROR_UPD("Image ID out of range: %u >= %u",
                upd->fInfo[upd->idx].backid,
                SXM_BCATIMAGE_IMAGE_ID_MAX_NUM_CNT);
            break;
        }

        /* Check if already have it on the file system by using info from T-file */
        if ((bcatImageVersionInfo.fileVerForImageId[upd->fInfo[upd->idx].backid].valid != 0) &&
            (bcatImageVersionInfo.fileVerForImageId[upd->fInfo[upd->idx].backid].fileVerForImageId ==
            upd->fInfo[upd->idx].ver)) {
            DEBUG_UPD("File already stored backid: %d ver: %d. Skipped ver %d",
                upd->fInfo[upd->idx].backid, upd->fInfo[upd->idx].ver);
            break;
        }

        /* position start of current image */
        if (sxm_bitbuff_seek(pkt, upd->fInfo[upd->idx].offset) != 0) {
            ERROR_UPD("Failed to fseek to file[%d] offset", upd->idx);
            upd->rc = SXM_E_CORRUPT;
            break;
        }

        /* read new file data */
        if (upd->idx == (upd->ucnt - 1)) {
            bCount = sxm_bitbuff_read_bytes(pkt,
                SXM_BCATIMAGE_IMAGE_SIZE_BYTES_MAX,
                upd->pFileData);
            if (bCount == 0) {
                ERROR_UPD("No file[%u] data read", upd->idx);
                upd->rc = SXM_E_CORRUPT;
                break;
            }
        }
        else {
            bCount = upd->fInfo[upd->idx + 1].offset - upd->fInfo[upd->idx].offset;
            if (bCount != sxm_bitbuff_read_bytes(pkt, bCount, upd->pFileData)) {
                ERROR_UPD("Invalid file[%u] size: %u", bCount);
                upd->rc = SXM_E_CORRUPT;
                break;
            }
        }

        /* create output file name for newly received file */
        sxm_bcatimage_make_bcatimage_fname(fname, upd->fInfo[upd->idx].backid,
            upd->fInfo[upd->idx].ver);

        /* write updata data to output file */
        out = sxm_file_open('F', SXM_BCATIMAGE_SERVICE_NAME, fname, "wb");
        if (out == NULL) {
            ERROR_UPD("Failed to open bcatimage output file '%s'", fname);
            upd->rc = SXM_E_PIPE;
            break;
        }

        /* write image data */
        if (bCount != sxm_fwrite(upd->pFileData, 1, bCount, out)) {
            ERROR_UPD("Failed to write to output file '%s'", fname);
            upd->rc = SXM_E_PIPE;
            sxm_fclose(out);
            break;
        }

        /* done with this image */
        sxm_fclose(out);

        /* check if have previous file which needs to be deleted */
        if (bcatImageVersionInfo.fileVerForImageId[
            upd->fInfo[upd->idx].backid].valid != 0) {

            /* create file name for file to be deleted */
            sxm_bcatimage_make_bcatimage_fname(fname,
                upd->fInfo[upd->idx].backid,
                bcatImageVersionInfo.fileVerForImageId[
                    upd->fInfo[upd->idx].backid].fileVerForImageId);

            /* delete previous file */
            sxm_file_remove('F', SXM_BCATIMAGE_SERVICE_NAME, fname);
        }

        /* update t-file information for newly added file */
        bcatImageVersionInfo.fileVerForImageId[
            upd->fInfo[upd->idx].backid].valid = 1;
        bcatImageVersionInfo.fileVerForImageId[
            upd->fInfo[upd->idx].backid].fileVerForImageId = 
            upd->fInfo[upd->idx].ver;

        /* inform application image update took place for specific category id only if it is currenly assigned */
        if (service->request != NULL) {
            /* is this file curently assigned generate callback */
            for (catId = 0; catId < SXM_BCATIMAGE_CATID_MAX_NUM_CNT; catId++) {
                if (bcatImageAssignmentInfo.catAssignImageId[catId].valid &&
                    (bcatImageAssignmentInfo.catAssignImageId[catId].catAssignImageId ==
                    upd->fInfo[upd->idx].backid)) {

                    service->request(SXM_BCATIMAGE_UPDATE, SXM_BCATIMAGE_IMAGE_FILE_UPDATE, catId, service->usercx);
                }
            }
        }
    }}

    upd->idx++;

    LEAVE_UPD("%s", sxm_sdk_format_result(upd->rc));
    return upd->rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_bcatimage_update_start
 *
 * Description :  Processes an update file delivered thru RFD.
 *
 * Parameters  : 
 *          1  :  rfd - Pointer to RFD file meta data.
 *          2  :  pkt - Pointer to RFD file buffer
 *          3  :  pArg - User data pointer
 *
 * Returns     :  SXM_E_OK = Update file processing started.
 *             :  SXM_E_NOMEM = No memory is available for the update.
 *             :  SXM_E_BUSY = TFile transaction in progress
 *             :  SXM_E_CORRUPT = Bad update file
 *
 ********************************************************************************/
int sxm_bcatimage_update_start(const SXMRfdMetadata *rfd, SXMBitBuff *pkt,
    ptr pArg) {

    int rc = SXM_E_OK;
    BCatImageRFDStatus *pStatus =  NULL;

    UNUSED_VAR(pArg);

    ENTER_UPD("rfd: %p, pkt: %p", rfd, pkt);

    DEBUG_UPD("File %s: size %d. Compression mode %u",
              &rfd->name[0], rfd->size, rfd->comp);

    pStatus = sxm_bcatimage_get_update_status(rfd->carid);
    if (NULL == pStatus) {
        ERROR_PKT("Unable to get update status by CARID %d", (int)rfd->carid);
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_STATE));
        return SXM_E_STATE;
    }

    DATA_LOCK();

    switch(0) {default:{

        if (upd == NULL) {
            upd = (BCatImageUpdate*)sxe_calloc(1, sizeof(BCatImageUpdate));
            if (upd == NULL) {
                PLOG_UPD("Failed to allocate BCatImageUpdate");
                rc = SXM_E_NOMEM;
                break;
            }
        }

        rc = sxm_tfile_start(service->dbfile);
        if (SXM_E_OK != rc) {
            ERROR_DBF("DB transaction start failed (%s)", sxm_sdk_format_result(rc));
            break;
        }

        /* Process update file header information */
        rc = sxm_bcatimage_process_update_header(pkt);
        if (SXM_E_OK != rc) {
            ERROR_DBF("Update header processing failed (%s)", sxm_sdk_format_result(rc));
            rc = SXM_E_CORRUPT;
            break;
        }
    }}

    if (rc != SXM_E_OK) {
        sxm_tfile_cancel(service->dbfile);

        DATA_UNLOCK();

        // cleanup
        if (NULL != upd) {
            sxe_free(upd);
            upd = NULL;
        }
    }

    LEAVE_UPD("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_bcatimage_update_complete
 *
 * Description :  Completes RFD update and deallocates resources
 *
 * Parameters  : 
 *          1  :  rfd - Pointer to RFD file meta data.
 *          2  :  pArg - User data pointer
 *
 * Returns     :  SXM_E_OK = Update file processing completed.
 *             :  SXM_E_PIPE = Unable to store file.
 *             :  SXM_E_CORRUPT = Bad update file
 *
 ********************************************************************************/
int sxm_bcatimage_update_apply(const SXMRfdMetadata *rfd, ptr pArg) {
    int rc = upd->rc;

    UNUSED_VAR(pArg);

    ENTER_UPD("rfd: %p", rfd);

    if (rc == SXM_E_NOENT) {
        uint newver = (uint)atoi(&rfd->name[1]);

        DEBUG_UPD("Update File Version change: %u -> %d",
            bcatImageVersionInfo.updateFileVersion, newver);

        /* Update to file image version and commit */
        bcatImageVersionInfo.updateFileVersion = (UINT32)newver;

        rc = sxm_tfile_commit(service->dbfile);
        if (SXM_E_OK != rc) {
            ERROR_DBF("DB commit failed (%s)", sxm_sdk_format_result(rc));
        }
        else {
            sxm_lli_rfd_set_db_updated(service->lli);
        }
    }

    if (SXM_E_OK == rc) {
        EVENT_UPD("PROCESSED UPDATE: %s", &rfd->name[0]);
    }
    else {
        sxm_tfile_cancel(service->dbfile);
    }

    DATA_UNLOCK();

    sxe_free(upd);
    upd = NULL;

    if (rc == SXM_E_CORRUPT) {
        /* removing corrupted update */
        rc = SXM_E_OK;
    }

    LEAVE_UPD("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_bcatimage_update_completed
 *
 * Description :  This function is called to complete update after
 *                RFD resources been released
 *
 * Parameters  :
 *          1  :  rfd - Pointer to RFD file meta data.
 *          2  :  pArg - User data pointer
 *
 * Returns     :  None
 *
 ********************************************************************************/
void sxm_bcatimage_rfd_done(const SXMRfdMetadata *rfd, ptr pArg) {
    UNUSED_VAR(pArg);

    /* make sure the LLI is ready to accept the messages */
    if ((service != NULL))
    {
        int rc;
        rc = sxm_lli_send_event(service->lli, &rfd->carid, BCATIMAGE_RFD_DONE, sizeof(byte));
        if (rc != SXM_E_OK)
        {
            ERROR_LLI("Failed to send BCATIMAGE_RFD_DONE message, rc=%d", rc);
        }
    }
}

/*****************************************************************************//**
 *
 * \brief Handle completed AU for the Background Category Image service.
 * 
 * This function is called when the low-level interface determines a complete
 * Category Background Image AU has been received. First it validates the message and checks
 * the PVN to make sure the message can be decoded. Then it checks the Carousel
 * ID. If the Carousel ID is known then the appropriate function will be called 
 * to complete decoding the AU.
 *
 * \param[in] buff       Pointer to the data stream to decode.
 * \param[in] pl         Size of the data in buff.
 * \param[in] dsuser     Pointer to user data.
 ********************************************************************************/
void sxm_bcatimage_complete_au(byte *buff, int pl, ptr dsuser) {

    uint crc;
    SXMBitBuff apkt;
    SXMBitBuff *pkt = &apkt;
    uint readValue = 0;
    BCatImageRFDStatus *pRfdStatus = NULL;

    UNUSED_VAR(dsuser);

#ifdef SXM_DEBUG_PKT_METRICS
    // Update statistics
    bcatimage_packets++;
    bcatimage_bytes += pl;
#endif //#ifdef SXM_DEBUG_PKT_METRICS

    DEBUG_PKT("===================== BCATIMAGE AU PROCESSING ======================");

    sxm_bitbuff_setup(pkt, buff, (uint)(pl - CRC_BYTELEN));

    /* get the PVN and validate the version number, if it is invalid then exit */
    NEXT(readValue, SXM_BCATIMAGE_PVN_SIZE);
    if (readValue != SXM_BCATIMAGE_PVN) {
        ERROR_PKT("Unsupported PVN (%u != %u)", readValue, SXM_BCATIMAGE_PVN);
        return;
    }

    /* get the carousel ID, 0, and 1 are high and low priority, 2 is Default Image
     * Association.
     */
    NEXT(readValue, SXM_BCATIMAGE_CARID_SIZE);
    
    switch (readValue) {
        case SXM_BCATIMAGE_ASSIGNMENT_CARID: {
            DEBUG_PKT("BACKGROUND IMAGE ASSIGNMENT (CARID: %u)", readValue);

            if (sxm_crc32_check(buff, (uint)pl, &crc) != 0) {
                sxm_bcatimage_handle_assignment(pkt);
            }
            else {
                WARN_PKT("Assignment CRC check failed. AU CRC: 0x%X", crc);
            }
            break;
        }

        case SXM_BCATIMAGE_DOWNLD_P_CARID:
        /* Fall through */
        case SXM_BCATIMAGE_DOWNLD_L_CARID: {
            DEBUG_PKT("BACKGROUND IMAGE UPDATE (CARID: %u)", readValue);

            pRfdStatus = sxm_bcatimage_get_update_status((byte)readValue);
            if (NULL == pRfdStatus) {
                break;
            }

            if (BCATIMAGE_RFD_STATE_COLLECTING != pRfdStatus->state) {
                DEBUG_PKT("RFD collecting is not started. "
                    "Ignoring RFD packet (CAR ID = %u)", readValue);
                break;
            }

            if (SXM_E_OK == sxm_lli_rfd_add(service->lli, buff, pl)) {
                EVENT_PKT("Added RFD packet (CAR ID: %u, size: %d)",
                          readValue, pl);
            }
            else {
                ERROR_PKT("Failed to add RFD packet (CAR ID: %u)", readValue);
            }
            break;
        }

        case SXM_BCATIMAGE_RFD_META_CARID: {
            DEBUG_PKT("UPDATE FILE METADATA (CARID: %u)", readValue);
            if (service->rfdStatus.state == BCATIMAGE_RFD_STATE_IDLE) {
                sxm_bcatimage_handle_update_fmetadata(pkt, buff, (uint)pl);
            }
            break;
        }

        default:
            ERROR_PKT("Unknown Bcatimage Carousel ID: %u", readValue);
            break;
    }

    return;
}

/***************************************************************************//**
 * This function cleans RFD slots
 *
 ******************************************************************************/
static void sxm_bcatimage_protocol_clean_slots(void)
{
    int slot_idx;

    ENTER_UPD("");

    // Load current RFD collection state
    for (slot_idx = 0; slot_idx < (int)service->rfdStatus.rfd_options.nslots; ++slot_idx)
    {
        if (sxm_lli_rfd_status(service->lli, slot_idx, NULL) == SXM_E_OK) {
            (void)sxm_lli_rfd_remove(service->lli, slot_idx);
        }
    }

    LEAVE_UPD("");
}

/*****************************************************************************//**
 *
 * \brief Starts internal protocol for the Background Category Image service.
 * 
 * This function starts the Background Category Image service. 
 *
 * \param[in] ims       Pointer to the service structure.
 *
 * \retval SXM_E_OK     Service started successfully.
 *
 ********************************************************************************/
INT32 sxm_bcatimage_protocol_start(BCatImageService *ims) {

    uint schema;
    int rc = SXM_E_OK;

    do
    {
        service = ims;

        service->dbfile = sxm_tfile_open('W', SXM_BCATIMAGE_SERVICE_NAME,
            SXM_BCATIMAGE_DB_NAME, "r+b", SXM_BCATIMAGE_SERVICE_NAME, &schema, &rc);

        /* verify the T-file is good */
        if (service->dbfile == NULL)
        {
            ERROR_DBF("Failed to open %s file (%s)",
                      SXM_BCATIMAGE_DB_NAME,
                      sxm_sdk_format_result(rc));
            break;
        }

        if (schema != SXM_BCATIMAGE_TFILE_SCHEMA_VERSION)
        {
            ERROR_DBF("Failed to open transaction file %d vs expected %d",
                (int)schema, SXM_BCATIMAGE_TFILE_SCHEMA_VERSION);
            rc = SXM_E_BAD_DB;
            break;
        }

        service->root = (BCatImageRootBlock *)sxm_tfile_root(service->dbfile);
        if (service->root == NULL)
        {
            ERROR_DBF("Failed to get root of tfile");
            rc = SXM_E_BAD_DB;
            break;
        }
        service->imageType = service->root->versionInfo.imageType;

    } while (FALSE);

    /* clean up if something went wrong */
    if (rc != SXM_E_OK)
    {
        // Close the DB file if it exists
        if (service->dbfile) {
            sxm_tfile_close(service->dbfile);
            service->dbfile = NULL;
        }
    }

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Stops internal protocol for the Channel/Category Image service.
 * 
 * This function stops the Channel/Category Image service. 
 *
 * \retval SXM_E_OK     Service stopped successfully.
 *
 ********************************************************************************/
INT32 sxm_bcatimage_protocol_stop(BCatImageService *ims) {
    UNUSED_VAR(ims);

    /* Close the DB file if it exists */
    if (service->dbfile) {
        sxm_tfile_close(service->dbfile);
        service->dbfile = NULL;
    }
    service = NULL;

    return SXM_E_OK;
}

/************************************************************************
 *                                                                      *
 *            User Collection and Extraction Requests                   *
 *            =======================================                   *
 *                                                                      *
 ************************************************************************/


/*****************************************************************************//**
 *
 * \brief Extract the desired image.
 * 
 *
 * \param[in] catId     Category for which image extracted
 * \param[out] ret      Pointer to memory provided by the application where the 
 *                      image is stored.
 *
 * \retval  SXM_E_OK        Image retrieved successfully.
 * \retval  SXM_E_NOENT     No image found.
 *
 ********************************************************************************/
INT32 sxm_bcatimage_protocol_extract_image(UINT8 catId, SXMBcatImage *ret) {
    INT32 rc = SXM_E_OK;
    UINT8 imageId = 0, imageVer = 0;
    BOOL setUpDfltImageFlag = FALSE;

    DATA_LOCK();

    /* has assignment table been processed and have image id for cat specified*/
    if ((bCatImageCurAssignmentTabVer != SXM_BCATIMAGE_ASSIGN_TABLE_VER_INVAL) &&
        (bcatImageAssignmentInfo.catAssignImageId[catId].valid)) {

        imageId = bcatImageAssignmentInfo.catAssignImageId[catId].catAssignImageId;
        if (bcatImageVersionInfo.fileVerForImageId[imageId].valid) {
            imageVer = bcatImageVersionInfo.fileVerForImageId[imageId].fileVerForImageId;
        } else {
            setUpDfltImageFlag = TRUE;
        }
    } else {
        setUpDfltImageFlag = TRUE;
    }

    /* could not find necessary info do default */
    if (setUpDfltImageFlag) {
        imageId = SXM_BCATIMAGE_DFLT_IMAGE_ID;
        if (bcatImageVersionInfo.fileVerForImageId[imageId].valid) {
            imageVer = bcatImageVersionInfo.fileVerForImageId[imageId].fileVerForImageId;
        } else {
            rc = SXM_E_NOENT;
        }
    }

    /* if everything is get the image data */
    if (rc == SXM_E_OK) {
        ret->iId = imageId;
        ret->iVer = imageVer;
        ret->img.format = SXM_IMAGE_JPEG;
        ret->iType = service->imageType;
        sxm_bcatimage_make_bcatimage_fname(&ret->img.desc.file[0], imageId, imageVer);
        rc = sxm_image_init(&ret->img, 'F', SXM_BCATIMAGE_SERVICE_NAME,
                            NULL, SXM_IMAGE_UNKNOWN_SIZE);
        /* remap to no entry */
        if (rc != SXM_E_OK) {
            rc = SXM_E_NOENT;
        }
    }

    DATA_UNLOCK();

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extract the default image.
 * 
 *
 * \param[out] ret      Pointer to memory provided by the application where the 
 *                      image is stored.
 *
 * \retval  SXM_E_OK        Image retrieved successfully.
 * \retval  SXM_E_NOENT     No image found.
 *
 ********************************************************************************/
INT32 sxm_bcatimage_protocol_extract_default_image(SXMBcatImage *ret) {
    INT32 rc = SXM_E_OK;
    UINT8 imageVer = 0;

    DATA_LOCK();

    do {
        
        if (bcatImageVersionInfo.fileVerForImageId[SXM_BCATIMAGE_DFLT_IMAGE_ID].valid) {
            imageVer = bcatImageVersionInfo.fileVerForImageId[SXM_BCATIMAGE_DFLT_IMAGE_ID].fileVerForImageId;
        } else {
            rc = SXM_E_NOENT;
            break;
        }

        ret->iId = SXM_BCATIMAGE_DFLT_IMAGE_ID;
        ret->iVer = imageVer;
        ret->img.format = SXM_IMAGE_JPEG;
        ret->iType = service->imageType;
        sxm_bcatimage_make_bcatimage_fname(&ret->img.desc.file[0], SXM_BCATIMAGE_DFLT_IMAGE_ID, imageVer);
        rc = sxm_image_init(&ret->img, 'F', SXM_BCATIMAGE_SERVICE_NAME,
                            NULL, SXM_IMAGE_UNKNOWN_SIZE);
        /* remap to no entry */
        if (rc != SXM_E_OK) {
            rc = SXM_E_NOENT;
        }
    } while (0);

    DATA_UNLOCK();

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extract the image by id and version.
 * 
 * \param[in] id        Category Id for which background category image requested.
 * \param[in] version   Image version for which background category image requested.
 * \param[out] ret      Provided by the OEM developer as free space to copy the selected image into.
 *
 * \retval  SXM_E_OK        Image retrieved successfully.
 * \retval  SXM_E_NOENT     No image found.
 *
 ********************************************************************************/
INT32 sxm_bcatimage_protocol_extract_image_by_id(UINT8 id, UINT8 version, SXMBcatImage *ret) {
    INT32 rc = SXM_E_OK;

    DATA_LOCK();
    /* Has assignment table been processed? */
    if (((bCatImageCurAssignmentTabVer == SXM_BCATIMAGE_ASSIGN_TABLE_VER_INVAL) &&
        (id != SXM_BCATIMAGE_DFLT_IMAGE_ID)) || !(bcatImageVersionInfo.fileVerForImageId[id].valid))
    {
        rc = SXM_E_NOENT;
    }
    else
    /* Is this image ver is valid? */
    {
        ret->iId = id;
        ret->iVer = version;
        ret->img.format = SXM_IMAGE_JPEG;
        ret->iType = service->imageType;
        sxm_bcatimage_make_bcatimage_fname(&ret->img.desc.file[0], id, version);
        rc = sxm_image_init(&ret->img, 'F', SXM_BCATIMAGE_SERVICE_NAME,
                            NULL, SXM_IMAGE_UNKNOWN_SIZE);
        /* remap to no entry */
        if (rc != SXM_E_OK) {
            rc = SXM_E_NOENT;
        }
    }

    DATA_UNLOCK();
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extracts assignment table
 * 
 *
 * \param[out] ret      Provided by the OEM developer as free space to copy assignment table into.
 *
 * \retval  NONE
 *
 ********************************************************************************/
void sxm_bcatimage_protocol_extract_assignment_table(SXMBcatImageAssignmentTable *ret) {
    int imageId, catId;

    DATA_LOCK();

    /* process image id assignment info */
    ret->assignmentInfo.backver = (UINT16)bCatImageCurAssignmentTabVer;
    if (bCatImageCurAssignmentTabVer != SXM_BCATIMAGE_ASSIGN_TABLE_VER_INVAL) {
        for (catId = 0; catId < SXM_BCATIMAGE_CATID_MAX_NUM_COUNT; catId++) {
            ret->assignmentInfo.catAssignImageId[catId].valid = bcatImageAssignmentInfo.catAssignImageId[catId].valid;
            ret->assignmentInfo.catAssignImageId[catId].catAssignImageId = bcatImageAssignmentInfo.catAssignImageId[catId].catAssignImageId;
        }
    }

    /* process version info */
    ret->versionInfo.updateFileVersion = bcatImageVersionInfo.updateFileVersion;
    for (imageId = 0; imageId < SXM_BCATIMAGE_IMAGE_ID_MAX_NUM_COUNT; imageId++) {
        ret->versionInfo.fileVerForImageId[imageId].valid = bcatImageVersionInfo.fileVerForImageId[imageId].valid;
        ret->versionInfo.fileVerForImageId[imageId].fileVerForImageId = bcatImageVersionInfo.fileVerForImageId[imageId].fileVerForImageId;
    }

    DATA_UNLOCK();
    return;
}

/*******************************************************************************
* This is the Service Message handler.
* This function runs once the message has come to via the service's monitor
* queue. Possible messages include:
*
* #BCATIMAGE_RFD_DONE - this indicates an RFD collection has taken place and all
* related data have been released.
*
* \param[in] msgType message type
* \param[in] msgSize message size
* \param[in] pData   Pointer to message data.
*
********************************************************************************/
void sxm_bcatimage_msg_hander(uint msgType, uint msgSize, void *pData) {
    byte carId = *((byte *)pData);

    UNUSED_VAR(msgSize);

    if (msgType == BCATIMAGE_RFD_DONE) {
        /* Move back to idle state */
        BCatImageRFDStatus *pStatus =  sxm_bcatimage_get_update_status(carId);;
        if (NULL == pStatus) {
            ERROR_UPD("Unable to get update status by CARID %d", (int)carId);
        }
        else {
            // set RFD back to idle state
            pStatus->state = BCATIMAGE_RFD_STATE_IDLE;
        }
    }
    else {
        DEBUG_API("Unknown message %u", msgType);
    }
}

#endif
