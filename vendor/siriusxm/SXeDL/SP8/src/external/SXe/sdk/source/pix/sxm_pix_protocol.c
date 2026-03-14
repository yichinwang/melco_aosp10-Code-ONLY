/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
 * \file sxm_pix_protocol.c
 * \author Leslie French, David Franklin
 * \date 8/20/2013
 *
 * Implementation of the bitstream decoder for the Pix Service.
 ********************************************************************************/

#include "sxm_pix_internal.h"

#if (SXM_USE_GEN8)
#include <sxi8/sxm_sxi8_internal.h>
#include <wbmd/sxm_wbmd_internal.h>
#else
#include <sxi/sxm_sxi_internal.h>
#endif

#ifdef SXM_DEBUG_PKT_METRICS
SXESDK_API uint pix_packets = 0;
SXESDK_API uint pix_bytes = 0;
#endif //#ifdef SXM_DEBUG_PKT_METRICS

static PixService *service = NULL;

/* Internal functions declarations */
static int sxm_pix_is_favorite(ushort);
static int sxm_pix_filter_request(byte, ushort);
static int sxm_pix_new_item(Action *);
static void sxm_pix_free_mem(void);
static void sxm_pix_delete_item(SXMList *, SXMListEntry *, PixSmartFavNode *);
static int sxm_pix_validate_smart_fav_list(ushort *, ushort);

#define DATA_LOCK() sxm_mutex_lock(&(service->service_mutex))
#define DATA_UNLOCK() sxm_mutex_unlock(&(service->service_mutex))

/*******************************************************************************
 *
 * Function    :  This closes T-file.
 *
 ********************************************************************************/
static void pix_db_close(void)
{
    ENTER_DBF("");

    // Close the DB file if it exists
    if (NULL != service->dbfile)
    {
        sxm_tfile_close(service->dbfile);
        service->dbfile = NULL;
    }

    LEAVE_DBF("");

    return;
}

/*******************************************************************************
 *
 * This function updates the T-file.
 *
 * \return  SXM Return Code
 *
 ********************************************************************************/
static int pix_db_update(void) {
    int rc;

    ENTER_DBF("");

    rc = sxm_tfile_start(service->dbfile);
    if (SXM_E_OK != rc) {
        ERROR_DBF("Failed to start TFile update (%s)",
                  sxm_sdk_format_result(rc));
    }
    else {
        byte *root = (byte*)sxm_tfile_root(service->dbfile);
        if (NULL == root) {
            ERROR_DBF("Failed to get TFile root section");
            rc = SXM_E_PIPE;
        }
        else {
            rc = sxm_tfile_update_version(service->dbfile, service->l.h.h.version);
            if (SXM_E_OK == rc) {
                memcpy(root, &service->l, sizeof(SXMPixLayout));

                rc = sxm_tfile_commit(service->dbfile);
                if (SXM_E_OK != rc) {
                    ERROR_DBF("Failed TFile commit (%s)",
                              sxm_sdk_format_result(rc));
                }
            }
            else {
                ERROR_DBF("TFile version update failed (%s)",
                          sxm_sdk_format_result(rc));
            }
        }

        if (SXM_E_OK != rc) {
            sxm_tfile_cancel(service->dbfile);
        }
    }

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*******************************************************************************
 *
 * This function iterates the list of image messages and find out entry with needed pid.
 *
 ********************************************************************************/
static int cb_iterate_for_pid(SXMList *list, SXMListEntry *entry, ptr arg)
{
    IteratePidArg *pArg = (IteratePidArg *)arg;
    PixSmartFavNode *pCurrent = (PixSmartFavNode *)sxm_list_data(entry);
    UNUSED_VAR(list);
    if ((pCurrent != NULL) && (pArg->pid == pCurrent->pid))
    {
        pArg->pNode = pCurrent;
        return FALSE;
    }
    return TRUE;
}

#if !SXM_PIX_BUFF_CNT_ENABLED
/*******************************************************************************
 *
 * This function iterates the list of image messages and adjust Timestamp for new sid.
 *
 ********************************************************************************/
static int cb_iterate_for_adjust_new(SXMList *list, SXMListEntry *entry, ptr arg)
{
    PixSmartFavNode *pCurrent = (PixSmartFavNode *)sxm_list_data(entry);
    if (pCurrent != NULL)
    {
        pCurrent->timestamp = pCurrent->timestamp + SXM_PIX_TIME_SMART_FAV_OFFSET;
    }
    return TRUE;
}

/*******************************************************************************
 *
 * This function iterates the list of image messages and adjust Timestamp for old sid.
 *
 ********************************************************************************/
static int cb_iterate_for_adjust_old(SXMList *list, SXMListEntry *entry, ptr arg)
{
    PixSmartFavNode *pCurrent = (PixSmartFavNode *)sxm_list_data(entry);
    if (pCurrent != NULL)
    {
        int* pSidFound = (int *)arg;
        /* old SID not a Smart Favorite so delete related images from the list */
        if (*pSidFound != SXM_E_OK)
        {
            if (pCurrent->mTrackStatus == 0)
            {
                sxm_pix_delete_item(list, entry, pCurrent);
            }
            /* keep two most recent images but clear the content flag to indicate they may be deleted */
            else
            {
                pCurrent->flagBuffCnt = FALSE;
            }
        }
        /* if old SID is still a Smart Favorite then adjust Timestamp values for those images
        as Smart Favorite buffer is a different length than IR buffer */
        else
        {
            pCurrent->timestamp = pCurrent->timestamp - SXM_PIX_TIME_SMART_FAV_OFFSET;
        }
    }
    return TRUE;
}
#endif

#ifdef _DEBUG
/*******************************************************************************
 *
 * This function iterates the list of image messages and print items.
 *
 ********************************************************************************/
static int cb_iterate_for_print(SXMList *list, SXMListEntry *entry, ptr arg)
{
    PixSmartFavNode *pCurrent = (PixSmartFavNode *)sxm_list_data(entry);
    UNUSED_VAR(list);
    UNUSED_VAR(arg);
    if (pCurrent != NULL)
    {
        sxm_printf("Node found, PID = %d, Time = %u Track Status = %d Buffer Status = %d\n",
            pCurrent->pid, (uint)pCurrent->timestamp, pCurrent->mTrackStatus, pCurrent->flagBuffCnt);
    }
    return TRUE;
}
#endif

/*******************************************************************************
 *
 * This function iterates the list of image messages to check for given SID for matching PIDs,
     mark such images as buffered .
 *
 ********************************************************************************/
static int cb_iterate_for_mark_buffered(SXMList *list, SXMListEntry *entry, ptr arg)
{
    PixSmartFavNode *pCurrent = (PixSmartFavNode *)sxm_list_data(entry);
    if (pCurrent != NULL)
    {
        int x;
        SXMContentBuf *pArg = (SXMContentBuf *)arg;
        for (x = 0; x < pArg->programIDCnt; ++x)
        {
            /* if a PID in the image buffer matches a PID in the message then set flag to
            indicate this image is not to be deleted */
            if (pCurrent->pid == pArg->pidList[x])
            {
                pCurrent->flagBuffCnt = TRUE;
                break;
            }
        }
        /* if image is not in PID list then it is no longer buffered */
        if (x == pArg->programIDCnt)
        {
            /* if this is not one of the two most recent images (which must be kept) then delete it */
            if (pCurrent->mTrackStatus == 0)
            {
                sxm_pix_delete_item(list, entry, pCurrent);
            }
            /* if this is one of the two most recent images then mark it as not buffered content */
            else
            {
                pCurrent->flagBuffCnt = FALSE;
            }
        }
    }
    return TRUE;
}

/*******************************************************************************
 * This function reads and decodes the portion of the pix protocol message related
 * to the Default Image Assignment.
 * First it reads the number of SIDs in the received assignment array. It then
 * reads the Default Behavior bits for each SID in the array. These bits 
 * tell us how the default image is to be used. Currently the 2 LSBs of
 * the Default Behavior field are used so the other bits are masked off. 
 * If Default Behavior is 00 then use the System Default Image for that
 * SID. Otherwise read the DEFID field to get the Image ID to use. When
 * done set the tfile header as valid and update the Default Association 
 * table version number with the number received as part of this message.
 *
 * \param[in]       pkt     Pointer to the raw data received. This function will extract 
 *                          the SID count and Default Behavior data from here.
 * \param[in,out]   h       Pointer to the T-File header data where this information will be written.
 * \param[in]       diaver  Indicates the Default Image Assignment Version for this table.
 *
 * \retval SXM_E_OK     Assignment Payload is successfuly read
 * \retval SXM_E_ERROR  Reading error
 *
 ********************************************************************************/
static int read_default_assignment_payload(SXMBitBuff *pkt,
                                           SXMPixAssignmentHeader *h,
                                           uint diaver) {

    uint sidCount, sid;
    int rc = SXM_E_OK;

    /* read number of SIDS in array */
    NEXT_TO_ADD(uint, sidCount, SXM_PIX_SIDCNT_SIZE, 1);

    DEBUG_PKT("Read SID Count: %u", sidCount);

    /* Limit SID Count for the LOWBAND build configuration */
    if (sidCount > SXM_PIX_MAX_ASSIGNMENT_PAYLOAD_IMAGES) {
        sidCount = SXM_PIX_MAX_ASSIGNMENT_PAYLOAD_IMAGES;
        DEBUG_PKT("SID Count is limited to %u", sidCount);
    }

    /* get the Default Behavior Bits for all SIDs */
    for (sid = 1; sid <= sidCount; ++sid) {
#if SXM_USE_HQPIX
        /* if FLAG bit is set then the DIMAGEID and IMAGEVER fields follow */
        if (FLAG()) {
            NEXT_TO(UINT16, h->dimageid[sid], SXM_PIX_DIMAGEID_SIZE);
            NEXT_TO(UINT8, h->imagever[sid], SXM_PIX_IMAGEVER_SIZE);
        }
        /* if FLAG bit not set then set values to the default image for the SID */
        else {
            h->dimageid[sid] = SXM_PIX_SERVICE_DEFAULT_IMAGE_ID;
            h->imagever[sid] = 0;
        }
#else
        NEXT_TO(byte, h->action[sid], SXM_PIX_DBEHAVIOR_SIZE) & SXM_PIX_DBEHAVIOR_BITMASK;
        /* If Default behavior is not 0 then the DEFID field is present,
           so read and save the Image ID, otherwise no DEFID field is present,
           so set Service Default Image ID. */
        if (h->action[sid] != 0) {
            NEXT_TO(ushort, h->index[sid], SXM_PIX_DEFID_SIZE);
        }
        else {
            h->index[sid] = SXM_PIX_SERVICE_DEFAULT_IMAGE_ID;
        }
#endif
    }

    if (0 == pkt->err) {
        h->valid = 1;
        h->version = diaver;
    }
    else {
        rc = SXM_E_ERROR;
        ERROR_PKT("Default Image Assignment Payload reading failed");
    }

    return rc;
}

/*********************************************************************************
 * This function saves a received image as a new Default Image file. 
 * First point to the current inactive tfile data and check the current 
 * Image version number. If it does not match the version for the new image 
 * then try to save the new image. The image file name is formed with the 
 * Image ID and Version received in the message. Once the file is saved then 
 * the version number and file checksum are saved to the tfile and the new data 
 * becomes the active tfile slot. Once sure all files are saved then delete the 
 * previous version of the Default Image.
 *
 * \param[in]   up  Pointer to the received and decoded image data.
 *
 * \return  SXM Return Code
 *
 **********************************************************************************/
#if SXM_USE_HQPIX
static int handle_default_update(Action *up) {
    SXMPixAssignmentHeader *pHeader;
    SXMPixAssignmentData *pData;
    ushort oldVersion;
    uint index = service->update.arg >> SXM_PIX_DEFAULT_INDEX_SHIFT;
    ushort version = (ushort)(service->update.arg & SXM_PIX_DEFAULT_VERSION_MASK);
    int rc = SXM_E_OK;

    /* get the current version number for the image */
    pHeader = (SXMPixAssignmentHeader *)(&service->l.h);
    pData = (SXMPixAssignmentData *)(&service->l.d);
    oldVersion = pData->version[index];

    /* if the received version number is different than the current version number then try
       to save the received image */
    if (oldVersion != version) {
        size_t fileSize = (size_t)(up->bp - up->image);
        char fileName[SXM_PIX_FILENAME_SIZE + 1];
        char oldFileName[SXM_PIX_FILENAME_SIZE + 1];
        uint fileCount = pHeader->fileCount;
        int bIsFilePresent;
        size_t sz;

        /* form old file name out of saved image ID and version */
        sxm_snprintf(&oldFileName[0], sizeof(oldFileName),
                    SXM_PIX_FILENAME_TEMPLATE, index, oldVersion);
        /* is there an old file present? */
        bIsFilePresent = sxm_file_size(SXM_PIX_IMAGES_FILE_TYPE, SXM_PIX_SERVICE_NAME, oldFileName, &sz);
        /* if there is no old file present then this is a new entry, add to the count */
        if (bIsFilePresent != 0) {
            fileCount = fileCount + 1;
        }
        /* do not go over the maximum allowed number of default images */
        if (fileCount <= SXM_PIX_DEFAULT_MAX_NUMBER_OF_FILES) {
            /* form new file name out of received image ID and version */
            sxm_snprintf(&fileName[0], sizeof(fileName),
                SXM_PIX_FILENAME_TEMPLATE, index, version);
            /* save the new file */
            rc = sxm_file_save(SXM_PIX_SERVICE_NAME, fileName, up->image, fileSize);
            /* if saved successfully then update database and delete old version if necessary */
            if (0 == rc) {
                /* update inactive slot with the new version information */
                pData->version[index] = version;
                pData->csum[index] = sxm_crc16_calculate(up->image, (uint)fileSize);
                pHeader->valid = 1;
                pHeader->fileCount = fileCount;

                DEBUG_PKT("Saved file '%s', version: %u, CRC: 0x%x",
                    &fileName[0], version, pData->csum[index]);

                rc = pix_db_update();
                if (SXM_E_OK == rc) {
                    /* once we are sure the new version of the image file is up to date
                       we can delete the old image, if present */
                    if (bIsFilePresent == 0) {
                        sxm_file_remove(SXM_PIX_IMAGES_FILE_TYPE,
                            SXM_PIX_SERVICE_NAME, oldFileName);
                        DEBUG_DBF("Removed file: %s", &oldFileName[0]);
                    }
                }
            }
            else {
                rc = SXM_E_PIPE;
                ERROR_DBF("Failed to save file: %s", &fileName[0]);
            }
        }
        else {
            rc = SXM_E_ERROR;
            ERROR_DBF("Maximum number of Default images saved");
        }

    }
    else {
        DEBUG_PKT("Skipped already saved file: "
                  SXM_PIX_FILENAME_TEMPLATE,
                  index, version);
    }

    return rc;
}
#else
static int handle_default_update(Action *up) {
    SXMPixAssignmentHeader *pHeader;
    SXMPixAssignmentData *pData;
    ushort oldVersion;
    uint index = service->update.arg >> SXM_PIX_DEFAULT_INDEX_SHIFT;
    ushort version = (ushort)(service->update.arg & SXM_PIX_DEFAULT_VERSION_MASK);
    int rc = SXM_E_OK;

    /* get the current version number for the image */
    pHeader = (SXMPixAssignmentHeader *)(&service->l.h);
    pData = (SXMPixAssignmentData *)(&service->l.d);
    oldVersion = pData->version[index];

    /* if the received version number is different than the current version number then try
       to save the received image */
    if (oldVersion != version) {
        size_t fileSize = (size_t)(up->bp - up->image);
        char fileName[SXM_PIX_FILENAME_SIZE + 1];

        /* form file name out of received image ID and version */
        sxm_snprintf(&fileName[0], sizeof(fileName),
            SXM_PIX_FILENAME_TEMPLATE, index, version);

        rc = sxm_file_save(SXM_PIX_SERVICE_NAME, fileName, up->image, fileSize);
        if (0 == rc) {
            /* update inactive slot with the new version information */
            pData->version[index] = version;
            pData->csum[index] = sxm_crc16_calculate(up->image, (uint)fileSize);
            pHeader->valid = 1;

            DEBUG_PKT("Saved file '%s', version: %u, CRC: 0x%x",
                &fileName[0], version, pData->csum[index]);

            rc = pix_db_update();
            if (SXM_E_OK == rc) {
                /* once we are sure the new version of the image file is up to date
                   we can delete the old image */
                sxm_snprintf(&fileName[0], sizeof(fileName),
                    SXM_PIX_FILENAME_TEMPLATE, index, oldVersion);
                sxm_file_remove(SXM_PIX_IMAGES_FILE_TYPE,
                    SXM_PIX_SERVICE_NAME, fileName);
                DEBUG_DBF("Removed file: %s", &fileName[0]);
            }
        }
        else {
            rc = SXM_E_PIPE;
            ERROR_DBF("Failed to save file: %s", &fileName[0]);
        }
    }
    else {
        DEBUG_PKT("Skipped already saved file: "
                  SXM_PIX_FILENAME_TEMPLATE,
                  index, version);
    }

    return rc;
}
#endif

/*****************************************************************************//**
 * This function load the file and checks its content
 * \param[out]  ret  Pointer to the received and decoded image data.
 * \param[in] imageIdx Image index
 * \param[in] pData Pointer to Data structure
 *
 * \return SXM return code
 *
**********************************************************************************/
static int pix_load(SXMPixImage *ret, uint imageIdx, const SXMPixAssignmentData *pData) {

    int rc = SXM_E_OK;

    sxm_snprintf(&ret->img.desc.file[0], sizeof(ret->img.desc.file),
        SXM_PIX_FILENAME_TEMPLATE, imageIdx, pData->version[imageIdx]);

    /* if the Channel Default Image is found then validate it */
    rc = sxm_image_init(&ret->img, SXM_PIX_IMAGES_FILE_TYPE,
            SXM_PIX_SERVICE_NAME, NULL, SXM_IMAGE_UNKNOWN_SIZE);
    if (rc == SXM_E_OK) {
        if (ret->img.size <= sizeof(service->image)) {
            rc = sxm_image_content(&ret->img, &service->image[0], sizeof(service->image));
            if (rc == SXM_E_OK) {
                /* if the image is not corrupted then display it */
                if (pData->csum[imageIdx] ==
                    sxm_crc16_calculate(&service->image[0], (uint)ret->img.size)) {
                    rc = SXM_E_OK;
                }
                else {
                    ERROR_EXT("File '%s' CRC is incorrect", &ret->img.desc.file[0]);
                    rc = SXM_E_NOENT;
                }
            }
            else {
                ERROR_EXT("Unable to load file '%s' content (%s)",
                    &ret->img.desc.file[0], sxm_sdk_format_result(rc));
            }
        }
        else {
            ERROR_EXT("File '%s' too big (size: %u)",
                &ret->img.desc.file[0], ret->img.size);
            rc = SXM_E_NOENT;
        }
    }
    else {
        ERROR_EXT("Failed to init image '%s' (%s)",
            &ret->img.desc.file[0], sxm_sdk_format_result(rc));
    }
    return rc;
}

/************************************************************************
 *                                                                      *
 *            Collection Layer                                          *
 *            ================                                          *
 *                                                                      *
 ************************************************************************/
#if SXM_USE_HQPIX
/**********************************************************************************
 * This function decodes Image File Header from the data packet received on the Carousel.
 * First it reads the Action bits (0 = display image based on SID/PID,
 * 1 = display image for given duration or until replaced, 2 = display
 * default image for SID, 3 = display no image. Currently Actions 0 and 4
 * are the only Actions that are processed. All other Action types are read
 * but ignored. Next it reads the COMP bits, indicating the file compression
 * type. Based on Action bits it will read additional data (SID, PID, duration, etc.).
 * It will then continue decoding to the end of the Header, then it will get the 
 * following image data.
 *
 * \param[in]   pkt     Pointer to the received SXM data packet for pix.
 * \param[in]   carid   Carousel Image received on.
 *
 **********************************************************************************/
static void handle_image_data(SXMBitBuff *pkt, uint carid) {
    int imageBlockSize;
    ushort sid, autot = 0, aucnt = 0;
    uint arg, bytesToCopy;
    Action *up = NULL;
    int rc = SXM_E_OK;

    do {
        /* Image and Default image have some different parameters to decode */
        if (carid == SXM_PIX_CAROUSEL_ALBUM_IMAGE) {
            NEXT_TO(UINT16, sid, SXM_PIX_ESIDWORD_SIZE);
            /* MSB's of ESID are reserved */
            sid = sid & SXM_PIX_ESIDWORD_MASK;
            NEXT(arg, SXM_PIX_CUTID_SIZE);
            up = &service->sidList[sid];
        }
        else {
            NEXT_TO(UINT16, sid, SXM_PIX_DEFID_SIZE);
            /* check for valid DEFID, stop if invalid */
            if (sid > SXM_PIX_DEFID_MAX) {
                DEBUG_PKT("Default Image ID greater than maximum allowed: DEFID: %u", sid);
                break;
            }
            NEXT(arg, SXM_PIX_IMAGEVER_SIZE);
            arg |= (uint)sid << SXM_PIX_DEFAULT_INDEX_SHIFT;
            up = &service->update;
        }

        /* F+EXTCNT - Extra Byte Count, optional field currently not implemented, but the
           Presence Flag must still be read. If Extra Data is present then read Extra Byte Count + 1
           of 8-bit data */
        if (FLAG()) {
            uint extcnt;
            NEXT_TO_ADD(uint, extcnt, SXM_PIX_EXTCNT_SIZE, 1);
            SKIP(SXM_PIX_EXTDATA_SIZE * extcnt);
        }
        /* F+CTSIZE - Size of AUTOT and AUCT fields. If the Presence Flag is 0 then the AUTOT
           and AUCT fields are not present. Otherwise CSIZE will determine the size of
           AUTOT (number of Access Units needed to transmit image) and AUCT (Access Unit
           Sequence number). */
        if (FLAG()) {
            /* AUTOT and AUCT fields = CTSIZE + 1, so add 1 to the value received */
            byte ctsize;
            NEXT_TO_ADD(byte, ctsize, SXM_PIX_CTSIZE_SIZE, 1);
            NEXT_TO(ushort, autot, ctsize);
            NEXT_TO(ushort, aucnt, ctsize);
        }

        /* already got this one? then nothing to do */
        if ((up->valid == 1) && (up->arg == arg)) {
            DEBUG_PKT("Skipped already saved image: SID: %u, arg: 0x%x", sid, arg);

            break;
        }

        if (0 != pkt->err) {
            ERROR_PKT("Failed to read Image AU Header: SID: %u, arg: 0x%x", sid, arg);
            break;
        }

        /* check the count of AUs received, if it is 0 then this is the first AU so initialize for a new image */
        if (aucnt == 0) {
            /* if we are already pointing to an image and that image is invalid then we should free that memory
               otherwise this would lead to a memory leak as the invalid image would never be freed */
            if ((up->image != NULL) && (up->valid == 0)) {
                sxm_mempool_free(pixImageMemPool, &(up->pixImageMemLoc));
            }

            up->valid = 0;
            if (carid == SXM_PIX_CAROUSEL_ALBUM_IMAGE) {
                up->action = SXM_PIX_ACTION_SID_PID;
            }
            else {
                up->action = SXM_PIX_ACTION_UPDATE_DEFAULT;
            }
            up->sid = sid;
            up->arg = arg;
            up->autot = autot;
            up->aucnt = 0;
            up->imageSize = 0;

#if SXM_PIX_RT_C
            if (up->sid == pixIRCurrentSID) {
#elif SXM_PIX_RT_B
            if (sxm_pix_is_favorite(up->sid) == TRUE) {
#endif
                /* if an image already exists for this entry then check memory used, if the new image will fit in the
                   allocated space then do nothing, else free the old memory and allocate new memory */
                imageBlockSize = ((int)autot + 1) * SXM_PIX_AU_SIZE_MAX;
                /* since we must calculate the image size based on AUs x AU size, we might calculate a number higher than
                   the maximum image size, so adjust the size if needed */
                if (imageBlockSize > SXM_PIX_MAX_IMAGE_SIZE) {
                    imageBlockSize = SXM_PIX_MAX_IMAGE_SIZE;
                }

                up->image = (byte *)sxm_pix_get_image_memory(imageBlockSize, up);
                if (NULL == up->image) {
                    ERROR_PKT("Image memory allocation failed");
                    return;
                }
                up->bp = up->image;

                DEBUG_PKT("STARTED COLLECTING: AU: %u/%u, SID: %u, arg: 0x%x", aucnt, autot, sid, arg);

#if SXM_PIX_RT_C || SXM_PIX_RT_B
            }
#endif
        }
        else if ((up->arg != arg) || (up->image == NULL)) {
            DEBUG_PKT("Skipped AU %u (mismatch): SID: %u, arg: 0x%x", aucnt, sid, arg);
            break;
        }

        if (up->aucnt != aucnt) {
            DEBUG_PKT("Skipped non sequential AU %u: SID: %u, arg: 0x%x", aucnt, sid, arg);
            break;
        }

        up->aucnt++;
        /* protocol may require some bit stuffing to align the image file data. */
        ALIGN();

#if SXM_PIX_RT_C
        if (up->sid == pixIRCurrentSID) {
#elif SXM_PIX_RT_B
        if (sxm_pix_is_favorite(up->sid) == TRUE) {
#endif
            /* copy image data from the received packet, if this image is over the maximum size then crop off the extra bytes */
            if (up->imageSize + (uint)(pkt->e - pkt->b) > SXM_PIX_MAX_IMAGE_SIZE) {
                bytesToCopy = SXM_PIX_MAX_IMAGE_SIZE - up->imageSize;
            }
            else {
                bytesToCopy = (uint)(pkt->e - pkt->b);
            }
            memcpy(up->bp, pkt->b, bytesToCopy);
            up->bp += bytesToCopy;
            up->imageSize = up->imageSize + bytesToCopy;

            DEBUG_PKT("SAVED AU: AU: %u/%u, "
                "SID: %u,size: %u",
                aucnt, autot, sid, bytesToCopy);

#if SXM_PIX_RT_C || SXM_PIX_RT_B
        }
#endif

        /* if this is a large image using multiple Access Units and the Sequence Number of
         * this AU indicates it is the last one or the image is contained in one AU (thus
         * AUTOT = AUCNT = 0) then the image has been received
         */
        if (autot == aucnt) {

            /* if this is a default image then save it as a file in the appropriate location */
            if (carid == SXM_PIX_CAROUSEL_DEFAULT_IMAGE) {
#if SXM_PIX_SD_A && SXM_PIX_CD_B
                if (up->sid == 0) {
#endif
#if SXM_PIX_CD_A || SXM_PIX_SD_A
                    up->valid = 1;
                    rc = handle_default_update(up);
                    /* when done updating default image free up the image memory used */
                    sxm_mempool_free(pixImageMemPool, &(up->pixImageMemLoc));
#if SXM_PIX_SD_A && SXM_PIX_CD_B
                }
#endif
#endif /* #if SXM_PIX_CD_A || SXM_PIX_SD_A */
            }
            /* if this is not a default image message then check to see if image should be saved
               as a Smart Favorite and if the request callback function should be called */
            else {
#if SXM_PIX_RT_C
                if (up->sid == pixIRCurrentSID) {
#elif SXM_PIX_RT_B
                if (sxm_pix_is_favorite(up->sid) == TRUE) {
#endif
                    up->valid = 1;
                    rc = sxm_pix_new_item(up);
                    if (SXM_E_OK == rc) {
                        LOCK(service->request_mutex);
                        if (service->request) {
                            rc = sxm_pix_filter_request(service->requestFilter, sid);
                            if (rc == TRUE) {
                                service->request(sid, up->arg);
                            }
                        }
                        UNLOCK(service->request_mutex);
                    }
#if SXM_PIX_RT_C || SXM_PIX_RT_B
                }
#endif
            }
            if (SXM_E_OK == rc) {
                EVENT_PKT("PROCESSED IMAGE: " "SID: %u", sid);
            }
        }
    } while (FALSE);
    return;
}
#else
/**********************************************************************************
 * This function decodes Image File Header from the data packet received on the Carousel.
 * First it reads the Action bits (0 = display image based on SID/PID,
 * 1 = display image for given duration or until replaced, 2 = display
 * default image for SID, 3 = display no image. Currently Actions 0 and 4
 * are the only Actions that are processed. All other Action types are read
 * but ignored. Next it reads the COMP bits, indicating the file compression
 * type. Based on Action bits it will read additional data (SID, PID, duration, etc.).
 * It will then continue decoding to the end of the Header, then it will get the 
 * following image data.
 *
 * \param[in]   pkt Pointer to the received SXM data packet for pix.
 *
 **********************************************************************************/
static void handle_image_data(SXMBitBuff *pkt) {
    int imageBlockSize;
    ushort sid, autot = 0, aucnt = 0;
    byte comp, action;
    uint arg, bytesToCopy;
    Action *up = NULL;
    int rc = SXM_E_OK;

    /* read ACTION and Compression Type bits from the protocol packet */
    NEXT_TO(byte, action, SXM_PIX_ACTION_SIZE);
    NEXT_TO(byte, comp, SXM_PIX_COMP_SIZE);

    if (0 != pkt->err) {
        ERROR_PKT("Failed to read ACTION or COMP");
        return;
    }

    /* compression type should be JPEG, if not then exit */
    if (comp != SXM_PIX_COMP_TYPE_JPEG) {
        ERROR_PKT("Unsupported COMP (%u != JPEG (%u)",
                  comp, SXM_PIX_COMP_TYPE_JPEG);
        return;
    }

    /* for the action to display an image based on SID and PID
       the following fields will be SID and PID */
    if (action == SXM_PIX_ACTION_SID_PID) {
        NEXT_TO(ushort, sid, SXM_PIX_SID_SIZE);
        if (sid >= SXM_PIX_MAX_IMAGES) {
            ERROR_PKT("Received SID exceeds max value (%u >= %u)",
                      sid, SXM_PIX_MAX_IMAGES);
            return;
        }
        NEXT(arg, SXM_PIX_PID_SIZE);
        /* bit 31 of the PID is reserved so make sure
           it is masked off as it should not be used for comparisons */
        arg = arg & SXM_PIX_PID_MASK;

        up = &service->sidList[sid];
    }
    /* for the action to update a Default Image file
       the following fields are IMAGEID and IMAGEVER */
    else if (action == SXM_PIX_ACTION_UPDATE_DEFAULT) {
        NEXT_TO(ushort, sid, SXM_PIX_IMAGEID_SIZE);
        NEXT(arg, SXM_PIX_IMAGEVER_SIZE);

        up = &service->update;
        arg |= (uint)sid << SXM_PIX_DEFAULT_INDEX_SHIFT;
    }
    /* all other actions are to be ignored in this version of pix, as per the UIRR */
    else {
        DEBUG_PKT("Ignored unsupported ACTION: %u", action);
        return;
    }

    /* already got this one? then nothing to do */
    if ((up->valid == 1) && (up->action == action) && (up->arg == arg)) {
        DEBUG_PKT("Skipped already saved image: "
            "ACTION: %u, COMP: %u, SID: %u, arg: 0x%x",
            action, comp, sid, arg);
        return;
    }

    /* F+CAPTION - Image Caption, optional field for Action = 0,1. If the Presence Flag is
     * set in the first byte then a caption is present (up to 180 characters). Note that Captions are not
     * supported in this version so any data received here will be ignored */
    if (FLAG()) {
        BSKIP(BAUDOT_MODE_START_WITH_LETTERS);
    }

    /* F+EXTCNT - Extra Byte Count, optional field currently not implemented, but the
       Presence Flag must still be read. If Extra Data is present then read Extra Byte Count + 1
       of 8-bit data */
    if (FLAG()) {
        uint extcnt;
        NEXT_TO_ADD(uint, extcnt, SXM_PIX_EXTCNT_SIZE, 1);
        SKIP(SXM_PIX_EXTDATA_SIZE * extcnt);
    }

    /* F+CTSIZE - Size of AUTOT and AUCT fields. If the Presence Flag is 0 then the AUTOT
       and AUCT fields are not present. Otherwise CSIZE will determine the size of
       AUTOT (number of Access Units needed to transmit image) and AUCT (Access Unit
       Sequence number). */
    if (FLAG()) {
        /* AUTOT and AUCT fields = CTSIZE + 1, so add 1 to the value received */
        byte ctsize;
        NEXT_TO_ADD(byte, ctsize, SXM_PIX_CTSIZE_SIZE, 1);
        NEXT_TO(ushort, autot, ctsize);
        NEXT_TO(ushort, aucnt, ctsize);
    }

    if (0 != pkt->err) {
        ERROR_PKT("Failed to read Image AU Header: "
            "ACTION: %u, COMP: %u, SID: %u, arg: 0x%x",
            action, comp, sid, arg);
        return;
    }

    /* check the count of AUs received, if it is 0 then this is the first AU so initialize for a new image */
    if (aucnt == 0) {
        /* if we are already pointing to an image and that image is invalid then we should free that memory
           otherwise this would lead to a memory leak as the invalid image would never be freed */
        if ((up->image != NULL) && (up->valid == 0)) {
            sxm_mempool_free(pixImageMemPool, &(up->pixImageMemLoc));
        }

        up->valid = 0;
        up->action = action;
        up->sid = sid;
        up->arg = arg;
        up->autot = autot;
        up->aucnt = 0;
        up->imageSize = 0;

#if SXM_PIX_RT_C
        if (up->sid == pixIRCurrentSID) {
#elif SXM_PIX_RT_B
        if (sxm_pix_is_favorite(up->sid) == TRUE) {
#endif
        /* if an image already exists for this entry then check memory used, if the new image will fit in the
           allocated space then do nothing, else free the old memory and allocate new memory */
        imageBlockSize = ((int)autot + 1) * SXM_PIX_AU_SIZE_MAX;
        /* since we must calculate the image size based on AUs x AU size, we might calculate a number higher than
           the maximum image size, so adjust the size if needed */
        if (imageBlockSize > SXM_PIX_MAX_IMAGE_SIZE) {
            imageBlockSize = SXM_PIX_MAX_IMAGE_SIZE;
        }

        up->image = (byte *)sxm_pix_get_image_memory(imageBlockSize, up);
        if (NULL == up->image) {
            ERROR_PKT("Image memory allocation failed");
            return;
        }
        up->bp = up->image;

        DEBUG_PKT("STARTED COLLECTING: AU: %u/%u, "
            "ACTION: %u, COMP: %u, SID: %u, arg: 0x%x",
            aucnt, autot, action, comp, sid, arg);

#if SXM_PIX_RT_C || SXM_PIX_RT_B
        }
#endif
    }
    else if ((up->action != action) || (up->arg != arg) || (up->image == NULL)) {
        DEBUG_PKT("Skipped AU %u (mismatch): "
            "ACTION: %u, COMP: %u, SID: %u, arg: 0x%x",
            aucnt, action, comp, sid, arg);
        return;
    }

    if (up->aucnt != aucnt) {
        DEBUG_PKT("Skipped non sequential AU %u: "
            "ACTION: %u, COMP: %u, SID: %u, arg: 0x%x",
            aucnt, action, comp, sid, arg);
        return;
    }

    up->aucnt++;
    /* protocol may require some bit stuffing to align the image file data. */
    ALIGN();

#if SXM_PIX_RT_C
    if (up->sid == pixIRCurrentSID) {
#elif SXM_PIX_RT_B
        if (sxm_pix_is_favorite(up->sid) == TRUE) {
#endif
    /* copy image data from the received packet, if this image is over the maximum size then crop off the extra bytes */
    if (up->imageSize + (uint)(pkt->e - pkt->b) > SXM_PIX_MAX_IMAGE_SIZE) {
        bytesToCopy = SXM_PIX_MAX_IMAGE_SIZE - up->imageSize;
    }
    else {
        bytesToCopy = (uint)(pkt->e - pkt->b);
    }
    memcpy(up->bp, pkt->b, bytesToCopy);
    up->bp += bytesToCopy;
    up->imageSize = up->imageSize + bytesToCopy;

    DEBUG_PKT("SAVED AU: AU: %u/%u, "
        "ACTION: %u, COMP: %u, SID: %u, arg: 0x%x, size: %u",
        aucnt, autot, action, comp, sid, arg, bytesToCopy);

#if SXM_PIX_RT_C || SXM_PIX_RT_B
    }
#endif

    /* if this is a large image using multiple Access Units and the Sequence Number of
     * this AU indicates it is the last one or the image is contained in one AU (thus
     * AUTOT = AUCNT = 0) then the image has been received
     */
    if (autot == aucnt) {

        /* if this is a default image then save it as a file in the appropriate location */
        if (action == SXM_PIX_ACTION_UPDATE_DEFAULT) {
#if SXM_PIX_SD_A && SXM_PIX_CD_B
            if (up->sid == 0) {
#endif
#if SXM_PIX_CD_A || SXM_PIX_SD_A
                up->valid = 1;
                rc = handle_default_update(up);
                /* when done updating default image free up the image memory used */
                sxm_mempool_free(pixImageMemPool, &(up->pixImageMemLoc));
#if SXM_PIX_SD_A && SXM_PIX_CD_B
            }
#endif
#endif /* #if SXM_PIX_CD_A || SXM_PIX_SD_A */
        }
        /* if this is not a default image message then check to see if image should be saved 
           as a Smart Favorite and if the request callback function should be called */
        else {
#if SXM_PIX_RT_C
            if (up->sid == pixIRCurrentSID) {
#elif SXM_PIX_RT_B
            if (sxm_pix_is_favorite(up->sid) == TRUE) {
#endif
            up->valid = 1;
            rc = sxm_pix_new_item(up);
            if (SXM_E_OK == rc) {
                    if (service->request && sxm_pix_filter_request(service->requestFilter, sid))
                    {
                        service->request(sid, up->arg);
                    }
            }
#if SXM_PIX_RT_C || SXM_PIX_RT_B
            }
#endif
        }
        if (SXM_E_OK == rc) {
            EVENT_PKT("PROCESSED IMAGE: "
                "ACTION: %u, COMP: %u, SID: %u, arg: 0x%x",
                action, comp, sid, arg);
        }
    }

    return;
}
#endif

/**********************************************************************************
 * This function checks the SID against the Request Filter.  
 * First it checks the filter. Then it sees if the SID is valid
 * for the given filter setting. If so it returns a TRUE.
 *
 * \param[in]   requestFilter   Indicates the Request Filter to apply.
 * \param[in]   sid             SID to check against the filter type.
 *
 * \retval      TRUE            The SID should generate a Request Callback.
 * \retval      FALSE           The SID should NOT generate a Request Callback.
 *
 **********************************************************************************/
static int sxm_pix_filter_request(byte requestFilter, ushort sid) {
    int rc = FALSE;

    switch (requestFilter) {
        case SXM_PIX_REQUEST_FILTER_ALL:
            /* this filter allows callbacks for all SIDs so nothing to check */
            rc = TRUE;
        break;

        case SXM_PIX_REQUEST_FILTER_CURRENT:
            /* this filter allows callbacks for the currently tuned SID only */
            if (sid == pixIRCurrentSID) {
                rc = TRUE;
            }
        break;

        case SXM_PIX_REQUEST_FILTER_CURRENT_AND_SMART_FAV:
            /* this filter allows callbacks for the currently tuned SID and defined Smart Favorites */
            rc = sxm_pix_is_favorite(sid);
        break;

        default:
            /* should not get here, but if something is wrong then just allow callbacks */
            rc = TRUE;
    }

    return rc;
}

/***********************************************************************************
 * This function checks the SID against the Smart Favorites and current SID.
 *
 * \param[in] sid   SID to check against.
 *
 * \retval TRUE     The SID is the current or in the Smart Favorites list. 
 * \retval FALSE    The SID is NOT the current or in the Smart Favorites list.
 *
 ***********************************************************************************/
static int sxm_pix_is_favorite(ushort sid) {
    int sidFound = FALSE;
    int rc = FALSE;

    sidFound = sxm_pix_validate_smart_fav_list(pix_fav_sid, sid);
    if ((sidFound == SXM_E_OK) || (sid == pixIRCurrentSID)) {
        rc = TRUE;
    }

    return rc;
}

/***********************************************************************************
 * This function handles a Default Association Table update (Carousel 2 message).   
 * First it gets the current tfile slot data. If the data is not valid 
 * then force a tfile update with the current data. Otherwise check the 
 * received Table version against the stored version. If they match then 
 * there is nothing to do. If this is a new version then point to the 
 * inactive tfile slot and update all data and Table information 
 * received. Finally, update the tfile.
 *
 * \param[in]   pkt     Pointer to the received SXM data packet for pix.
 *
 ***********************************************************************************/
static void handle_default_association(SXMBitBuff *pkt) {

    SXMPixAssignmentHeader *h = &service->l.h.h;
    uint diaver;

    /* valid active tfile slot found, read the DIAVER field from the received message,
       this field contains the version number for the Association Table received */
    NEXT(diaver, 8);

    if (0 == pkt->err) {
        /* if we've never seen anything or version is changed, and this is a valid version then force an update */
        if ((0 == h->valid) || (h->version != diaver)) {
            if (IS_IN_RANGE(diaver, SXM_PIX_DIAVER_MIN, SXM_PIX_DIAVER_MAX)) {
                int rc = read_default_assignment_payload(pkt, h, diaver);
                if (SXM_E_OK == rc) {
                    rc = pix_db_update();
                    if (SXM_E_OK == rc) {
                        EVENT_PKT("PROCESSED Default Image Assignment version %u", diaver);
                    }
                }
            }
            else {
                DEBUG_PKT("Ignored invalid assignment version %u", diaver);
            }
        }
        else {
            DEBUG_PKT("Ignored already saved assignment version %u", diaver);
        }
    }
    else {
        ERROR_PKT("Failed to read DIAVER");
    }

    return;
}

#if SXM_USE_HQPIX
/***********************************************************************************
 * This function starts the decoding of a new pix packet of data.   
 * Start reading the Image Header, getting the Protocol Version Number 
 * (PVN) and Carousel ID (CARID). Based on the Carousel ID it then 
 * determines how to handle the image (high or low priority or Default 
 * Association File.
 *
 * \param  buff    Pointer to raw received data.
 * \param  pl      Indicates number of bytes in the packet.
 * \param  dsuser  Optional, not used here.
 *
 ***********************************************************************************/
void sxm_pix_complete_au(byte *buff, int pl, ptr dsuser) {
    SXMBitBuff apkt;
    SXMBitBuff *pkt = &apkt;
    uint crc, pvn, carid;

    UNUSED_VAR(dsuser);

#ifdef SXM_DEBUG_PKT_METRICS
    /* Update statistics */
    pix_packets++;
    pix_bytes += (uint)pl;
#endif //#ifdef SXM_DEBUG_PKT_METRICS

    DEBUG_PKT("======================="
              " SXM PIX AU PROCESSING "
              "=======================");

    sxm_bitbuff_setup(pkt, buff, (uint)(pl - CRC_BYTELEN));
    /* get the PVN and validate the version number, if it is invalid then exit */
    NEXT(pvn, SXM_PIX_PVN_SIZE);
    if (pvn != SXM_PIX_PVN) {
        WARN_PKT("Unsupported PVN: %u != %u", pvn, SXM_PIX_PVN);
        return;
    }

    if (sxm_crc32_check(buff, (uint)pl, &crc) == 0) {
        WARN_PKT("CRC check failed. AU CRC: 0x%X", crc);
        return;
    }

    /* get the carousel ID, 0 is Image, 1 is Default Image,
       2 is Default Image Association. */
    NEXT(carid, SXM_PIX_CARID_SIZE);
    if ((carid == SXM_PIX_CAROUSEL_ALBUM_IMAGE) ||
        (carid == SXM_PIX_CAROUSEL_DEFAULT_IMAGE)) {
        handle_image_data(pkt, carid);
    }
    else if (carid == SXM_PIX_CAROUSEL_DEFAULT_ASSIGN) {
        handle_default_association(pkt);
    }

    return;
}
#else
/***********************************************************************************
 * This function starts the decoding of a new pix packet of data.   
 * Start reading the Image Header, getting the Protocol Version Number 
 * (PVN) and Carousel ID (CARID). Based on the Carousel ID it then 
 * determines how to handle the image (high or low priority or Default 
 * Association File.
 *
 * \param  buff    Pointer to raw received data.
 * \param  pl      Indicates number of bytes in the packet.
 * \param  dsuser  Optional, not used here.
 *
 ***********************************************************************************/
void sxm_pix_complete_au(byte *buff, int pl, ptr dsuser) {
    SXMBitBuff apkt;
    SXMBitBuff *pkt = &apkt;
    uint crc, pvn, carid;

    UNUSED_VAR(dsuser);

#ifdef SXM_DEBUG_PKT_METRICS
    // Update statistics
    pix_packets++;
    pix_bytes += (uint)pl;
#endif //#ifdef SXM_DEBUG_PKT_METRICS

    DEBUG_PKT("======================="
              " SXM PIX AU PROCESSING "
              "=======================");

    sxm_bitbuff_setup(pkt, buff, (uint)(pl - CRC_BYTELEN));
    /* get the PVN and validate the version number, if it is invalid then exit */
    NEXT(pvn, SXM_PIX_PVN_SIZE);
    if (pvn != SXM_PIX_PVN) {
        WARN_PKT("Unsupported PVN: %u != %u", pvn, SXM_PIX_PVN);
        return;
    }

    if (sxm_crc32_check(buff, (uint)pl, &crc) == 0) {
        WARN_PKT("CRC check failed. AU CRC: 0x%X", crc);
        return;
    }

    /* get the carousel ID, 0, and 1 are high and low priority,
       2 is Default Image Association. */
    NEXT(carid, SXM_PIX_CARID_SIZE);
    if ((carid == SXM_PIX_CAROUSEL_HIGH_PRIORITY) ||
        (carid == SXM_PIX_CAROUSEL_LOW_PRIORITY)) {
        handle_image_data(pkt);
    }
    else if (carid == SXM_PIX_CAROUSEL_DEFAULT_ASSIGN) {
        handle_default_association(pkt);
    }

    return;
}
#endif
/************************************************************************
 *                                                                      *
 *            Protocol Level                                            *
 *            ==============                                            *
 *                                                                      *
 ************************************************************************/

/***********************************************************************************
 * This function starts the pix protocol.
 * Validate the tfile for pix exists and has been set up properly. It 
 * validates the checksums and determines which part of the tfile is currently active.
 *
 * \param[in]   ims            PixService pointer used to determine current service, layout, etc.
 *
 * \retval      SXM_E_OK        Service protocol start completed successfully.
 * \retval      SXM_E_BAD_DB    Failure, tfile is corrupt.
 * \retval      SXM_E_NO_DB     Failure, tfile could not open.
 * \retval      SXM_E_NOMEM      Memory could not be allocated for the service.
 * \retval      SXM_E_THREAD    Failure, failed to create service's working thread 
 *
 ***********************************************************************************/
int sxm_pix_protocol_start(PixService *ims) {
    uint schema;
    int rc = SXM_E_OK;
    int maxImages;
    int wsize;
    int bsize;
    void *proot;

    do
    {
        service = ims;
        pixImageMemPool = NULL;
        /* create mempool for storing images */
        bsize = (SXM_PIX_MAX_IMAGE_SIZE / SXM_PIX_MEMPOOL_BLOCK_SIZE);
        maxImages = (int)(SXM_PIX_NMBR_LIVE_IMAGES +
                          SXM_PIX_NMBR_IR_IMAGES +
                          SXM_PIX_NMBR_SMART_FAV_IMAGES +
                          SXM_PIX_NMBR_TUNEMIX_IMAGES);
        /* add to maximum number of images allowed to account for default image updates */
        wsize = maxImages + 1;

        pixImageMemPool = sxm_mempool_new((size_t)bsize, (size_t)wsize, &service->ds.debug_level);
        if (pixImageMemPool == NULL)
        {
            ERROR_PKT("pixImageMemPool allocation failed");
            rc = SXM_E_NOMEM;
            break;
        }

        service->dbfile = sxm_tfile_open(SXM_PIX_DB_FILE_TYPE,
                                         SXM_PIX_SERVICE_NAME,
                                         SXM_PIX_DB_FILE_NAME, "r+b",
                                         SXM_PIX_SERVICE_NAME, &schema, &rc);

        /* verify the T-file is good */
        if (service->dbfile == NULL)
        {
            ERROR_DBF("%s TFile open failed (%s)",
                SXM_PIX_SERVICE_NAME, sxm_sdk_format_result(rc));
            break;
        }

        if (schema != SXM_PIX_TFILE_SCHEMA_VERSION)
        {
            ERROR_DBF("Invalid %s TFile schema version (%u vs expected %u)",
                SXM_PIX_SERVICE_NAME, schema, SXM_PIX_TFILE_SCHEMA_VERSION);
            rc = SXM_E_BAD_DB;
            break;
        }

        proot = sxm_tfile_root(service->dbfile);
        if (proot == NULL)
        {
            ERROR_DBF("Failed to get %s TFile root section", SXM_PIX_SERVICE_NAME);
            rc = SXM_E_BAD_DB;
            break;
        }

        service->l = *(SXMPixLayout *)proot;

    } while (FALSE);

    if (rc != SXM_E_OK)
    {
        pix_db_close();
        service = NULL;
        if (pixImageMemPool != NULL)
        {
            sxm_mempool_delete(pixImageMemPool);
        }
    }

    return rc;
}

/***********************************************************************************
 * This function stops the pix protocol.
 * Close the tfile if it is still open. Then clear the pointer
 * to the service related data. 
 *
 ***********************************************************************************/
void sxm_pix_protocol_stop() {
    int x;
    SXMListEntry *pEntry;

    pix_db_close();

    for (x = 0; x <= SXM_PIX_MAX_SID; ++x)
    {
        SXMList *pList = &service->sidList[x].listNodes;
        while ((pEntry = sxm_list_first(pList)) != NULL) {
            sxm_pix_delete_item(pList, pEntry, (PixSmartFavNode*)sxm_list_data(pEntry));
        }
    }
    sxm_mempool_delete(pixImageMemPool);
    service = NULL;

    return;
}

/************************************************************************
 *                                                                      *
 *            User Collection and Extraction Requests                   *
 *            =======================================                   *
 *                                                                      *
 ************************************************************************/

/***********************************************************************************
 * This function looks for a given image based on the SID and PID provided.
 * First the Smart Favorite list is checked. If the image is found there then we are done. 
 * Otherwise the list of current SIDs is checked for a match. If one is found then the image 
 * is saved to the memory provided by the calling function. If no image is found then look 
 * for a valid Default channel image. If one is found then put the image in the memory provided 
 * by the calling function. If no valid Default is found then get the Service Default image.
 *
 * \param[in]   sid         Indicates which SID should be used for image lookup when the Action Field = 0.
 * \param[in]   pid         Indicates which PID should be used for image lookup when the Action Field = 0.
 * \param[out]  ret         Pointer to SXMPixImage memory used to copy the selected image.
 *
 * \retval      SXM_E_OK    A valid image was found.
 * \retval      SXM_E_NOENT An error occurred or no image was found.
 *
 * \note        This assumes only type 0 actions (SID/PID) are in use. Other action types 
 *              are currently ignored.
 * 
 ***********************************************************************************/
int sxm_pix_protocol_extract(ushort sid, uint pid, SXMPixImage *ret) {
    SXMPixAssignmentHeader *pHeader;
    SXMPixAssignmentData *pData;
    BOOL imageFound = FALSE;
    BOOL fileFound = FALSE;
    int rc = SXM_E_OK;
    IteratePidArg arg;

    /* album art should not include a caption */
    ret->caption[0] = '\0';

    DATA_LOCK();
    /* bit 31 of the PID is reserved, make sure it is not used here */
    pid = pid & SXM_PIX_PID_MASK;

    /* search the image list of the selected SID, if a matching PID is found then fill in the supplied SXMPixImage with
       the information and set the imageFound flag to indicate the image was found */
    arg.pid = pid;
    arg.pNode = NULL;
    sxm_list_iterate(&service->sidList[sid].listNodes, &cb_iterate_for_pid, &arg);
    if (arg.pNode != NULL)
    {
        /* File exists, but the service cannot provide it to the caller
         * due to insufficient buffer.
         */
        if (arg.pNode->length <= sizeof(service->image)) {
            ret->imageClass = SXM_IMAGE_CONTENT;
#if SXM_USE_HQPIX
            ret->img.format = SXM_IMAGE_WEBP;
#else
            ret->img.format = SXM_IMAGE_JPEG;
#endif
            ret->id = sid;
            ret->pid = arg.pNode->pid;
            ret->action = SXM_PIX_ACTION_SID_PID;
#if SXM_USE_HQPIX
            sxm_snprintf(&ret->img.desc.file[0], sizeof(ret->img.desc.file), "%p.webp", arg.pNode);
#else
            sxm_snprintf(&ret->img.desc.file[0], sizeof(ret->img.desc.file), "%p.jpg", arg.pNode);
#endif
            if (arg.pNode->flagInFile == TRUE) {
                rc = sxm_image_init(&ret->img, 'O', SXM_PIX_SERVICE_NAME, NULL, SXM_IMAGE_UNKNOWN_SIZE);
            }
            else {
                rc = SXM_E_NOENT;
            }
            if (rc != SXM_E_OK) {
                arg.pNode->flagInFile = FALSE;
                rc = sxm_image_init(&ret->img, 'O', SXM_PIX_SERVICE_NAME, NULL, arg.pNode->length);
                if (rc == SXM_E_OK) {
                    /* save image */
                    rc = sxm_image_save(&ret->img, arg.pNode->image);
                    if (rc == SXM_E_OK) {
                        arg.pNode->flagInFile = TRUE;
                    }
                    else {
                        ret->img.size = 0U;
                    }
                }
            }
            if (rc == SXM_E_OK) {
                imageFound = TRUE;
            }
        }
    }

    /* If no image was found then Display default image for a given SID */
    if (imageFound == FALSE) {
        ret->action = SXM_PIX_ACTION_SID_PID;

        pHeader = (SXMPixAssignmentHeader *)(&service->l.h);
        pData = (SXMPixAssignmentData *)(&service->l.d);

#if SXM_PIX_CD_A
        /* If the Default Association File entry for this SID indicates anything other than the Service Default (DBEHAVIOR = 0) then
        use the associated Channel Default Image (DBEHAVIOR = 1 use Channel Default, as per UIRR all other values for DBEHAVIOR
        will perform the same action as DBEHAVIOR = 1) */
#if SXM_USE_HQPIX
        if (pHeader->dimageid[sid] > 0) {
            /* if a Channel Default Image is found then validate it */
            if (pHeader->imagever[sid] == pData->version[pHeader->dimageid[sid]]) {
                rc = pix_load(ret, pHeader->dimageid[sid], pData);
            }
            else {
                rc = SXM_E_INVAL;
            }
#else
        if (pHeader->action[sid] > 0) {
            /* if the Channel Default Image is found then validate it */
            rc = pix_load(ret, pHeader->index[sid], pData);
#endif
            if (rc == SXM_E_OK) {
                /* if the image is not corrupted then display it */
                fileFound = TRUE;
            }
        }
#endif

        /* if Channel Default Image is not found or is corrupt then show Default Image, if available */
#if SXM_USE_HQPIX
        if ((pHeader->dimageid[sid] == 0) || (fileFound != TRUE)) {
#else
        if ((pHeader->action[sid] == 0) || (fileFound != TRUE)) {
#endif
            /* if the Default Image is found then validate it */
            rc = pix_load(ret, SXM_PIX_SERVICE_DEFAULT_IMAGE_ID, pData);
            if (rc == SXM_E_OK) {
                /* if the image is not corrupted then display it */
                fileFound = TRUE;
            }
        }

        /* if a valid file was found then return the image information, else return error */
        if (fileFound == TRUE) {
            ret->imageClass = SXM_IMAGE_PIX_DEFAULT;
#if SXM_USE_HQPIX
            ret->img.format = SXM_IMAGE_WEBP;
#else
            ret->img.format = SXM_IMAGE_JPEG;
#endif
            ret->id = sid;
            ret->pid = 0U;
        }
        else {
            memset(ret, 0, sizeof(*ret));
            rc = SXM_E_NOENT;
        }
    }
    DATA_UNLOCK();

    return rc;
}

/************************************************************************
 *                                                                      *
 *            Image Storage and Buffered Content Layer                  *
 *            ========================================                  *
 *                                                                      *
 ************************************************************************/

/*******************************************************************************
* This is the Pix Service Message handler.
* This function runs once the message has come to via the service's monitor
* queue. Possible messages include:
*
* #PIX_BUFF_CONTENT_IND - this indicates a Content Buffered Indication
* was received via SXi. This message indicates SXi has some recorded
* material for a given SID and a list of PIDs for the material on that
* SID are presented. The PID list is scanned and images for new PIDs
* will be saved, while images that are not in the list will be deleted.
* This function is used when Buffered Content Indications are enabled.
*
* \param[in] msgType message type
* \param[in] msgSize message size
* \param[in] pData   Pointer to message data.
*
********************************************************************************/
void sxm_pix_msg_handler(uint msgType, uint msgSize, void *pData) {
    /* process message */
    if (msgType == PIX_STORED_CONTENT_CHANGED)
    {
#if SXM_PIX_BF
        SXMContentBuf contBuff;
#if SXM_USE_GEN8
        SXMModuleSequentialContentDispatch *pSeqContent = (SXMModuleSequentialContentDispatch *)pData;
        SXM_WBMD_CUT cut;
        UINT32 mRef;
        UINT8 cnt, x;

        UNUSED_VAR(msgSize);

        contBuff.sid = pSeqContent->sid;
        contBuff.programIDCnt = 0;
        cnt = (pSeqContent->numCuts > NUMBER_OF_CUTS_MAX) ? NUMBER_OF_CUTS_MAX : pSeqContent->numCuts;

        for (x = 0; x < cnt; ++x)
        {
            if (ISBITSET(pSeqContent->cutInfo[x], MREF_VALID_BIT))
            {
                mRef = BUILD_MREF(pSeqContent->sid, SXM_CUT_MREF_TYPE, pSeqContent->cutInfo[x]);
                if (sxm_wbmd_cut_extract(mRef, &cut) != SXM_E_OK)
                {
                    ERROR_PKT("Failed to extract cut data for mref=%d", mRef);
                }
                else
                {
                    if (ISBITSET(cut.valid, SXM_WBMD_CUT_PID_VALID))
                    {
                        contBuff.pidList[contBuff.programIDCnt] = cut.pid;
                        contBuff.programIDCnt++;
                    }
                    else
                    {
                        ERROR_PKT("PID not valid for mref=%d", mRef);
                    }
                }
            }
        }
#else
        /* parse the Buffered Content Indication, reading the Channel Number, SID, and PID list */
        if(sxm_sxi_parse_content_buffer((byte *)pData, (int)msgSize, &contBuff) != SXM_E_OK)
        {
            ERROR_PKT("Failed to get the content data");
        }
        else
#endif
        {
            /* check image list for this SID for matching PIDs, mark such images as buffered */
            DATA_LOCK();
            sxm_list_iterate(&service->sidList[contBuff.sid].listNodes,
                             &cb_iterate_for_mark_buffered, &contBuff);
            DATA_UNLOCK();
        }
#else
        UNUSED_VAR(msgSize);
#endif
    }
    else if (msgType == PIX_REQUEST) {
        RequestMsg *reqdata = *((RequestMsg **)pData);
        service->requestFilter = reqdata->requestFilter;
        service->request = reqdata->callback;
        reqdata->rc = SXM_E_OK;
    }
    else {
        DEBUG_API("Unknown message %u", msgType);
    }
    return;
}

/*******************************************************************************
 * This function gets a block of memory from the Pix mempool.
 * This function will continue to search until enough free memory is
 * available. If there is not enough memory then the function
 * sxm_pix_free_mem will attempt to delete the oldest Pix message in
 * storage in order to free up space. This function should always
 * be able to return a pointer to the desired memory. If not then there
 * is a hardware issue with memory or the amount allocated to the 
 * mempool is inadequate.
 *
 * \param[in]       memSize:    The size of the needed memory in bytes.
 * \param[in]       up:         Pointer to structure with image data.
 *
 * \return          Pointer to the allocated memory block.
 *
 ********************************************************************************/
byte *sxm_pix_get_image_memory(int memSize, Action *up) {
    byte *mem = NULL;

    DATA_LOCK();
    while (mem == NULL) {
        mem = (byte *)sxm_mempool_alloc(pixImageMemPool,
                        (size_t)memSize, &(up->pixImageMemLoc));
        if (mem == NULL) {
            sxm_pix_free_mem();
        }
    }

    DATA_UNLOCK();
    return mem;
}

/*******************************************************************************
 * This function deletes the selected node from the list.
 * The selected item memory resource is freed.
 *
 * \param[in]      pDeleteNode    Pointer to the list item to delete.
 *
 ********************************************************************************/
static void sxm_pix_delete_item(SXMList *list, SXMListEntry *entry,
                                PixSmartFavNode *pDeleteNode)
{
    if (pDeleteNode->flagInFile == TRUE) {
        char fname[SXM_IMAGE_FILE_NAME_MAX];
        sxm_snprintf(&fname[0], sizeof(fname), "%p.jpg", pDeleteNode);
        sxm_file_remove('O', SXM_PIX_SERVICE_NAME, &fname[0]);
    }
    /* free memory of the item to delete, first free image memory, then free the node */
    sxm_mempool_free(pixImageMemPool, &(pDeleteNode->pixImageMemLoc));
    sxm_list_remove(list, entry);
    sxm_list_free(pDeleteNode);

    return;
}

/*******************************************************************************
 * This function adds a given image to the top of the Smart Favorite image list 
 * for a given SID.
 * First space is allocated for the list item (node) that will point to the image and
 * hold relevant data for the image. This item is placed at the top of the list and
 * related pointers are set to maintain the list. Then the item is populated with the
 * relevant information.
 *
 * \param[out]      up             Pointer to structure with image data.
 *
 * \retval          SXM_E_OK       Image saved successfully.
 * \retval          SXM_E_NOMEM    Could not allocate memory for the image.
 * \retval          SXM_E_CORRUPT  Internal data structures corruptions detected
 *
 ********************************************************************************/
static int sxm_pix_new_item(Action *up) {
    SXMListEntry *pEntry;
    PixSmartFavNode *pNode;
    int rc = SXM_E_OK;

    DATA_LOCK();

    /* get memory for storing the new item, if no memory is available then the oldest stored item is deleted */
    do {
        pNode = (PixSmartFavNode*)sxm_list_allocate(sizeof(PixSmartFavNode));
        if (NULL == pNode) {
            sxm_pix_free_mem();
        }
    } while (pNode == NULL);

    /* if there are no existing entries for this list then start a new list */
    if ((pEntry = sxm_list_first(&up->listNodes)) == NULL) {
        rc = sxm_list_create(&up->listNodes, SXM_LIST_PREALLOCATED);
    }
    /* at least one entry already exists */
    else {
        SXMListEntry *pTempEntry;
        PixSmartFavNode *pFirstNode;

        pFirstNode = (PixSmartFavNode *)sxm_list_data(pEntry);
        if (pFirstNode != NULL) {
            /* decrement the Track Status for the current entry as it will now be the previous entry */
            pFirstNode->mTrackStatus = (byte)(pFirstNode->mTrackStatus - 1);
        }

        /* decrement Track Status for previous track, if it exists */
        pTempEntry = sxm_list_next(pEntry);
        if (pTempEntry != NULL) {
            PixSmartFavNode *pTempNode;
            pTempNode = (PixSmartFavNode *)sxm_list_data(pTempEntry);
            pTempNode->mTrackStatus = (byte)(pTempNode->mTrackStatus - 1);
            /* if there is an image previous to this one and it is not saved as a Smart Favorite 
               then it should be deleted */
            if ((pTempNode->mTrackStatus == 0) && (pTempNode->flagBuffCnt == FALSE)) {
                sxm_pix_delete_item(&up->listNodes, pTempEntry, pTempNode);
            }
        }
    }

    if (SXM_E_OK == rc) {
        /* save mempool information */
        pNode->pixImageMemLoc = up->pixImageMemLoc;
        /* save as current image */
        pNode->pid = up->arg;
        pNode->image = up->image;
        /* up->bp is byte pointer to end of image, up->image points to start of image */
        pNode->length = (ushort)(up->bp - up->image);

        /* timestamp allows us to determine what is the oldest item
           should a deletion be necessary to save new images */
        pNode->timestamp = sxm_sxe_time_now();
        /* this is not buffered content until we are told otherwise */
        pNode->flagBuffCnt = FALSE;
        pNode->mTrackStatus = SXM_PIX_CURRENT_TRACK;
        up->image = NULL;

#if SXM_PIX_BF && !SXM_PIX_BUFF_CNT_ENABLED
        /* for systems that do not employ the SXi Content Buffered Indication message
           we must manually check to see if this image must be buffered as an IR image
           or a Smart Favorite */
        if (up->sid == pixIRCurrentSID) {
            pNode->flagBuffCnt = TRUE;
        }
        else if (sxm_pix_validate_smart_fav_list(pix_fav_sid, up->sid) == SXM_E_OK) {
            pNode->flagBuffCnt = TRUE;
            pNode->timestamp = pNode->timestamp - SXM_PIX_TIME_SMART_FAV_OFFSET;
        }
#endif

        rc = sxm_list_add(&up->listNodes, (ptr)pNode, TRUE, NULL);
    }

    DATA_UNLOCK();

    return rc;
}

/*******************************************************************************
 * This function checks all Image lists to find the oldest image stored
 * then deletes that image.
 *
 * \note            This function is called when a new image needs to be saved but no 
 *                  memory is available in the pix mempool.
 *
 ********************************************************************************/
static void sxm_pix_free_mem(void) {
    Action *up;
    PixSmartFavNode *pNode;
    SXMListEntry *pEntry;
    int oldestSID = 0, x;

    /* initialize pointer to oldest item in the list to be NULL to have a starting reference point */
    PixSmartFavNode *pOldestNode = NULL;
    SXMListEntry *pOldestEntry = NULL;

    /* search through entries for all SIDs, looking for the oldest item */
    for (x = 0; x <= SXM_PIX_MAX_SID; ++x)
    {
        up = &(service->sidList[x]);
        if ((pEntry = sxm_list_last(&up->listNodes)) != NULL)
        {
            if ((pNode = (PixSmartFavNode *)sxm_list_data(pEntry)) != NULL)
            {
                /* if an item has been found previously, then compare it to the current item to see which is older */
                if ((pOldestNode == NULL) || (pNode->timestamp < pOldestNode->timestamp))
                {
                    pOldestNode = pNode;
                    pOldestEntry = pEntry;
                    oldestSID = x;
                }
            }
        }
    }
    if ((pOldestEntry != NULL) && (pOldestNode != NULL))
    {
        /* after searching the whole list, the oldest item has been found so delete it */
        sxm_pix_delete_item(&service->sidList[oldestSID].listNodes, pOldestEntry, pOldestNode);
    }

    return;
}

/*******************************************************************************
 * This function updates the Instant Replay/Current SID.
 * This function is called when the current SID changes. If operating with Buffered Content Indications 
 * then it simply sets the value for the current SID to whatever value is passed. This is needed for the 
 * pix service request filter, if the filter is set to an option that involves requests for the current 
 * channel. If operating without Buffered Content Indications then this is needed for two additional reasons. 
 * 1) if the Instant Replay (IR) functionality is enabled. 2) Images should only be 
 * retrieved for the current channel. First it checks to see if the new SID is different
 * from the current SID. If they are the same then there is nothing to do. If the new SID 
 * is different then check to see if the old SID is also a Smart Favorite. If it is then 
 * just update the SID and exit. If the old SID is not a Smart Favorite then all images saved 
 * in the list for this SID are deleted and the SID is updated then exit. If the new SID is 
 * different than the old SID then save the old SID as the previous SID for configurations 
 * where images are stored for the current and previous SID only.
 *
 * \param[in]       sid        The SID currently tuned.
 *
 * \retval          SXM_E_OK   Update complete.
 *
 ********************************************************************************/
int sxm_pix_set_new_sid(ushort sid) {
#if !SXM_PIX_BUFF_CNT_ENABLED
    int sidFound;
    PixSmartFavNode *pNode;
    SXMListEntry *pEntry;
#endif
    int rc = SXM_E_OK;

#if SXM_PIX_BUFF_CNT_ENABLED
    pixIRCurrentSID = sid;
#else
        /* if the SID did not change then do nothing */
        if (sid != pixIRCurrentSID) {
            /* first time SID is set then current SID will be 0 so no need to update times */
            if (pixIRCurrentSID != 0) {
                /* SID changed, make sure old SID is not also a Smart Favorite, if not then delete data for 
                   old SID from the IR list */
                sidFound = sxm_pix_validate_smart_fav_list(pix_fav_sid, pixIRCurrentSID);
                sxm_list_iterate(&service->sidList[pixIRCurrentSID].listNodes,
                    cb_iterate_for_adjust_old, (ptr)&sidFound);
            }
            /* update current and previous SID, some pix modes require just saving images for current and 
               previous SIDs so we have to keep track of them here */
            DATA_LOCK();
            pixIRCurrentSID = sid;
            DATA_UNLOCK();

            /* if new SID is also a Smart Favorite then adjust Timestamp values for those images
               as Smart Favorite buffer is a different length than IR buffer */
            sidFound = sxm_pix_validate_smart_fav_list(pix_fav_sid, pixIRCurrentSID);
            if (sidFound == SXM_E_OK)
            {
                sxm_list_iterate(&service->sidList[pixIRCurrentSID].listNodes,
                    cb_iterate_for_adjust_new, NULL);
            }
#if SXM_PIX_BF
            /* if new SID was not a Smart Favorite, then make sure we add current image to the list 
               as it may be needed for IR playback */
            else if ((pEntry = sxm_list_first(&service->sidList[pixIRCurrentSID].listNodes)) != NULL)
                {
                    if ((pNode = (PixSmartFavNode *)sxm_list_data(pEntry)) != NULL)
                    {
                        pNode->flagBuffCnt = TRUE;
                    }
                }
#endif
        }
#endif
        return rc;
}

/*******************************************************************************
 * This function updates the Smart Favorites SID list.
 * This function is called when the Smart Favorite SID list changes. 
 * If operating with Buffered Content Indications then it simply sets 
 * the values for the Smart Favorites list to whatever values are passed. This 
 * is needed for the pix service request filter, if the filter is set to an option 
 * that involves requests for Smart Favorite channels. If operating without Buffered 
 * Content Indications then each SID is saved in a local array of Pix Smart Favorites. 
 * When all SIDs have been saved the Smart Favorite Image List is scanned. Any items 
 * with SIDs that are no longer Smart Favorites (or the current SID) will be deleted.
 *
 * \param[in]       list            Pointer to an array of Smart Favorite SIDs. 
 *                                  The array must be 20 items in size.
 *
 * \retval          SXM_E_OK        Update complete.
 * \retval          SXM_E_NOMEM     Failure deleting a SID from the Image list.
 *
 ********************************************************************************/
int sxm_pix_set_new_smart_fav_list(ushort *list) {
    uint x;
    int rc = SXM_E_OK;

#if !SXM_PIX_BUFF_CNT_ENABLED
    int y;
    int duplicateFound;
    PixSmartFavNode *pNode;
    SXMListEntry *pEntry;
    ushort oldSIDList[SXM_PIX_MAX_FAVORITES];
#endif

    /* first save the new list and copy the old list*/
    DATA_LOCK();
    for (x = 0; x < SXM_PIX_MAX_FAVORITES; ++x) {
#if !SXM_PIX_BUFF_CNT_ENABLED
        oldSIDList[x] = pix_fav_sid[x];
#endif
        pix_fav_sid[x] = *list;
        list = list + 1;
    }
    DATA_UNLOCK();

#if !SXM_PIX_BUFF_CNT_ENABLED
    /* check all SIDs in the old list against the new list, if a SID from the old list is not found
       in the new list then any saved images for that SID should be deleted */
    for (x = 0; x < SXM_PIX_MAX_FAVORITES; ++x) {
        rc = sxm_pix_validate_smart_fav_list(pix_fav_sid, oldSIDList[x]);
        if (rc == SXM_E_NOENT) {
            if (oldSIDList[x] != pixIRCurrentSID) {
                pEntry = sxm_list_first(&service->sidList[oldSIDList[x]].listNodes);
                while (pEntry != NULL) {
                    if ((pNode = (PixSmartFavNode *)sxm_list_data(pEntry)) != NULL)
                    {
                        if (pNode->mTrackStatus == 0) {
                            sxm_pix_delete_item(&service->sidList[oldSIDList[x]].listNodes, pEntry, pNode);
                        }
                        /* keep two most recent images but clear the content flag to indicate they may be deleted and
                           readjust timestamp (which was altered by 30 minutes when saved as a Smart Favorite */
                        else {
                            pNode->flagBuffCnt = FALSE;
                            pNode->timestamp = pNode->timestamp + SXM_PIX_TIME_SMART_FAV_OFFSET;
                        }
                    }
                    pEntry = sxm_list_next(pEntry);
                }
            }
        }
        rc = SXM_E_OK;
    }

    /* if no problems were encountered then continue with the next step */
    if (rc == SXM_E_OK) {
        /* check all SIDs in the new list against the old list, if a SID from the new list is not found
           in the old list, and there are no duplicate entries for the SID in the new list then any current 
           images for that SID should be saved */
        for (x = 0; x < SXM_PIX_MAX_FAVORITES; ++x) {
            rc = sxm_pix_validate_smart_fav_list(oldSIDList, pix_fav_sid[x]);
            if (rc == SXM_E_NOENT) {
                /* SID not in old list, if there are any duplicate entries in the new list then we do not
                   need to save an image yet, we can save it when we get to the duplicate entry, this will
                   prevent multiple saving of the same image each time the SID is encountered during this operation */
                duplicateFound = FALSE;
                for (y = x + 1; y < SXM_PIX_MAX_FAVORITES; ++y) {
                    if (pix_fav_sid[x] == pix_fav_sid[y]) {
                        duplicateFound = TRUE;
                        break;
                    }
                }
#if SXM_PIX_BF
                /* if this is the last or only entry for the SID and the SID is not the current SID (in which case
                   the image is already saved) then save the image and adjust the timestamp */
                if ((duplicateFound == FALSE) && (pix_fav_sid[x] != pixIRCurrentSID) &&
                    ((pEntry = sxm_list_first(&service->sidList[pix_fav_sid[x]].listNodes)) != NULL))
                {
                    if ((pNode = (PixSmartFavNode *)sxm_list_data(pEntry)) != NULL)
                    {
                        pNode->flagBuffCnt = TRUE;
                        pNode->timestamp = pNode->timestamp - SXM_PIX_TIME_SMART_FAV_OFFSET;
                    }
                }
#endif
            }
            /* if no failures occurred or the new SID is already stored in the old list then everything is OK */
            rc = SXM_E_OK;
        }
    }
#endif
    return rc;
}

/*******************************************************************************
 * This function checks the given SID against the given Smart Favorites list.
 *
 * \param[in]   list           Pointer to an array of Smart Favorite SIDs. 
 *                             The array must be 20 items in size.
 * \param[in]   sid            The SID to search for.
 *
 * \retval      SXM_E_OK       The SID was found in the list.
 * \retval      SXM_E_NOENT    The SID was NOT found in the list.
 *
 * \note        If the service is built with RT-C then simply return SXM_NOENT
 *              as there are no Pix Smart Favorites with this option.
 *
 ********************************************************************************/
static int sxm_pix_validate_smart_fav_list(ushort *list, ushort sid) {
#if SXM_PIX_RT_A || SXM_PIX_RT_B
    int x;
    int rc = SXM_E_NOENT;

    for (x = 0; x < SXM_PIX_MAX_FAVORITES; ++x) {
        if (sid == *list) {
            rc = SXM_E_OK;
            break;
        }
        else {
            list = list + 1;
        }
    }
    return rc;
#else
    UNUSED_VAR(list);
    UNUSED_VAR(sid);
    return SXM_E_NOENT;
#endif
}

#ifdef _DEBUG
/*******************************************************************************
 * This function traverses the Smart Favorite list and print each item.
 *
 * \param[in]   sid         SID for the list of entries to show.
 *
 * \retval      SXM_E_OK    Done.
 * \retval      SXM_E_ERROR Service not running.
 *
 * \note        This is used for test and debug use only.
 *
 ********************************************************************************/
int sxm_pix_traverse_buff_cnt_list(ushort sid) {
    int rc = SXM_E_OK;

    if (service != NULL) {
        if (sxm_list_size(&service->sidList[sid].listNodes) == 0) {
            sxm_printf("List empty\n");
        }
        else {
            sxm_printf("Traverse forward\n");
            /* iterate list, printing out data to show it is saved correctly, make sure last item prints */
            sxm_list_iterate(&service->sidList[sid].listNodes,
                cb_iterate_for_print, NULL);
        }
    }
    else {
        rc = SXM_E_ERROR;
    }
    return rc;
}
#endif
