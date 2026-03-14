/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_fwu.c
 * \author Ozzy Romero, Sergey Kotov
 * \date 04/15/2015
 *
 * Implementation for processing of Firmware Update
 *
 ******************************************************************************/
#include "sxm_build.h"

#if (SXM_USE_FWU)

/** Debugging related definitions */
#define DEBUG_VAR ((fwu_service) ? fwu_service->debug_level : (uint)(-1))
#define DEBUG_TAG "fwu"

#include <stdio.h>
#include <sxm_stdtrace.h>
#include <util/sxm_common_internal.h>
#include <util/sxm_noname_internal.h>
#include <sxi/sxm_sxi_internal.h>
#include <hostplayback/sxm_hap_internal.h>
#include "sxm_fwu_internal.h"

/** Macros for endianness-independent FWU image data reading */
#define FWU_PACK_UINT32(b3, b2, b1, b0) \
    (UINT32)(((b3) << 24) | ((b2) << 16) | ((b1) << 8) | (b0))

#define FWU_READ_UINT32(buf, pos) \
    (FWU_PACK_UINT32(buf[pos + 3], buf[pos + 2], buf[pos + 1], buf[pos]))

#define FWU_READ_IMAGE_VER(buf, pos) \
    (FWU_PACK_UINT32(0, buf[pos + 2], buf[pos + 1], buf[pos]))

/** Status indicates whether the fwu service is running or not */
static SXMStatus status = {SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN};

/** A pointer to the service structure for Firmware Update service */
static FwuService *fwu_service = NULL;

/** FWU thread attributes */
static const SXMThreadAttrs_t gThreadAttrs = { FWU_THREAD_NAME, 0U, 0U };

/** A mutex used to ensure serial execution of the Service commands */
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;

/******************************************************************************
 *                                                                            *
 *            Internal functions                                              *
 *            ==================                                              *
 *                                                                            *
 ******************************************************************************/

/***************************************************************************//**
 *
 * Dummy SXi callback function, does nothing.
 *
 * \param[in] type unused paramater
 * \param[in] param unused paramater
 *
 ******************************************************************************/
static void fwu_callback_sxi_dummy(int type, int param) {

    UNUSED_VAR(type);
    UNUSED_VAR(param);

    return;
}

/***************************************************************************//**
 *
 * Host Audio Playback operation callback.
 *
 * \param[in] type \ref HAP_OPERATION_TYPE value
 * \param[in] result \ref HAP_OPERATION_RESULT value
 *
 ******************************************************************************/
static void fwu_hap_internal_callback(HAP_OPERATION_TYPE type,
                                      HAP_OPERATION_RESULT result)
{
    switch (type) {
        case HAP_OP_PLAYBACK_START:
        /* Fall through */
        case HAP_OP_PLAYBACK_RESUME: {
            if (HAP_RESULT_SUCCESS == result) {
                int rc = sxm_queue_put(&fwu_service->msgQueue,
                                       NULL, FWU_MSG_HAP_STARTED,
                                       0, MSG_PRIO_NORMAL_PLUS);
                if (SXM_E_OK != rc) {
                    ERROR_UTL("Failed to put FWU_MSG_HAP_STARTED");
                }
            }
        }
        break;

        case HAP_OP_PLAYBACK_PROGRESS: {
            if (HAP_RESULT_SUCCESS == result) {
                break;
            }
        }
        /* Fall through */
        case HAP_OP_PLAYBACK_ABORT:
        /* Fall through */
        case HAP_OP_PLAYBACK_PAUSE:
        /* Fall through */
        case HAP_OP_PLAYBACK_COMPLETE:
        /* Fall through */
        case HAP_OP_SERVICE_STOP: {
            int rc = sxm_queue_put(&fwu_service->msgQueue,
                                   NULL, FWU_MSG_HAP_STOPPED,
                                   0, MSG_PRIO_NORMAL_PLUS);
            if (SXM_E_OK != rc) {
                ERROR_UTL("Failed to put FWU_MSG_HAP_STOPPED");
            }
        }
        break;

        default: {
            ERROR_UTL("Unexpected type: %d", type);
        }
        break;
    }

    return;
}

/***************************************************************************//**
 *
 * Calculates CRC for the specified part of given image file.
 *
 * \param[in] firmware_image the image file to be programmed
 * \param[in] data_blk_size the size of data
 * \param[in] buffer external buffer to be used during the calculation
 * \param[in] buf_size external buffer size in bytes
 *
 * \return Calculated CRC value
 *
 ******************************************************************************/
static UINT32 sxm_fwu_calculate_crc(SXM_FILE *firmware_image,
                                    UINT32 data_blk_size,
                                    void * buffer,
                                    UINT32 buf_size) {
    UINT32 crc = SXM_CRC32_INIT_VAL;
    while (data_blk_size > 0) {
        UINT32 len = (data_blk_size < buf_size) ? data_blk_size : buf_size;
        if (sxm_fread(buffer, len, 1, firmware_image) != 1) {
            return 0;
        }
        crc = sxm_crc32_part(crc, buffer, len);
        data_blk_size -= len;
    }
    crc ^= SXM_CRC32_INIT_VAL;
    return crc;
}

/***************************************************************************//**
 *
 * The function validates FWU Image version and CRC.
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_PIPE Failed to open image file
 * \retval SXM_E_CORRUPT Image file CRC verification failed
 * \retval SXM_E_UNSUPPORTED Image is incompatible with module hardware
 *
 ******************************************************************************/
static int sxm_fwu_validate_binary(void) {

    int rc = SXM_E_OK;

    SXMRadio radioInfo;
    UINT32 radioModuleType;
    UINT32 radioSwVer;

    UINT32 fileModuleType;
    UINT32 fileSwRevision;
    UINT32 fileSwVerEarliest;
    UINT32 fileSwVerLatest;

    UINT32 bctSize;
    UINT32 bctCrc;

    UINT32 calculatedCrc;

    UINT32 applicationStartAddress;

    UINT32 appImageCrc;
    UINT32 appImageLen;

    size_t imageFileSize;

    switch(0) { default: {

        /* Read Image File Header */
        rc = (int)sxm_fread(fwu_service->packetData,
                            FWU_IMAGE_HEADER_SIZE, 1,
                            fwu_service->pImageFile);
        if (rc != 1) {
            ERROR_PAL("File read failed");
            rc = SXM_E_PIPE;
            break;
        }

        /* Get Radio Info */
        rc = sxm_sxi_extract_radio(&radioInfo);
        if (SXM_E_OK != rc) {
            ERROR_UTL("Failed to extract Radio Info");
            break;
        }

        /* Pack Radio versions */
        radioModuleType = FWU_PACK_UINT32(0,
                                          radioInfo.type[0],
                                          radioInfo.type[1],
                                          radioInfo.type[2]);
        radioSwVer = FWU_PACK_UINT32(0,
                                     radioInfo.sw_rev[0],
                                     radioInfo.sw_rev[1],
                                     radioInfo.sw_rev[2]);

        /* Get Image File Module Type and Versions */
        fileModuleType = FWU_READ_IMAGE_VER(fwu_service->packetData,
                                            FWU_IMAGE_MOD_TYPE_POS);
        fileSwRevision = FWU_READ_IMAGE_VER(fwu_service->packetData,
                                            FWU_IMAGE_SW_REV_POS);
        fileSwVerEarliest = FWU_READ_IMAGE_VER(fwu_service->packetData,
                                               FWU_IMAGE_EARLIEST_SW_REV_POS);
        fileSwVerLatest = FWU_READ_IMAGE_VER(fwu_service->packetData,
                                             FWU_IMAGE_LATEST_SW_REV_POS);

        /* Check if the Firmware Image is compatible with the Module */
        if (radioModuleType != fileModuleType ||
            radioSwVer < fileSwVerEarliest ||
            radioSwVer > fileSwVerLatest) {
            DEBUG_PKT("Image File "
                      "(type: %u.%u.%u; ver: %u.%u.%u; "
                      "min: %u.%u.%u; max: %u.%u.%u)"
                      " is incompatible with the Module "
                      "(type: %u.%u.%u; ver: %u.%u.%u)",
                      /* File Module Type */
                      (UINT8)(fileModuleType >> 16),
                      (UINT8)(fileModuleType >> 8),
                      (UINT8)fileModuleType,
                      /* File Version */
                      (UINT8)(fileSwRevision >> 16),
                      (UINT8)(fileSwRevision >> 8),
                      (UINT8)fileSwRevision,
                      /* Min Version */
                      (UINT8)(fileSwVerEarliest >> 16),
                      (UINT8)(fileSwVerEarliest >> 8),
                      (UINT8)fileSwVerEarliest,
                      /* Max Version */
                      (UINT8)(fileSwVerLatest >> 16),
                      (UINT8)(fileSwVerLatest >> 8),
                      (UINT8)fileSwVerLatest,
                      /* Radio Module Type */
                      (UINT8)(radioModuleType >> 16),
                      (UINT8)(radioModuleType >> 8),
                      (UINT8)radioModuleType,
                      /* Radio SW Version */
                      (UINT8)(radioSwVer >> 16),
                      (UINT8)(radioSwVer >> 8),
                      (UINT8)radioSwVer);

            rc = SXM_E_UNSUPPORTED;
            break;
        }

        /* Get and check Size of BCT */
        bctSize = FWU_READ_UINT32(fwu_service->packetData,
                                  FWU_IMAGE_BCTSIZE_POS);
        if (bctSize > FWU_IMAGE_BCT_SIZE_MAX) {
            ERROR_PKT("BCT Size is out of range (%u > %u)",
                      bctSize, FWU_IMAGE_BCT_SIZE_MAX);
            rc = SXM_E_CORRUPT;
            break;
        }

        /* Get and check Length of App Image */
        appImageLen = FWU_READ_UINT32(fwu_service->packetData,
                                      FWU_IMAGE_APPIMAGE_LEN_POS);
        if (appImageLen > FWU_IMAGE_APP_SIZE_MAX) {
            ERROR_PKT("App Image Length is out of range (%u > %u)",
                      appImageLen, FWU_IMAGE_APP_SIZE_MAX);
            rc = SXM_E_CORRUPT;
            break;
        }

        /* Get Checksum of BCT */
        bctCrc = FWU_READ_UINT32(fwu_service->packetData,
                                 FWU_IMAGE_BCTCKSUM_POS);
        /* Get Checksum of Application Image */
        appImageCrc = FWU_READ_UINT32(fwu_service->packetData,
                                      FWU_IMAGE_APPCRC_POS);

        /* Validate BCT Part of Image */
        rc = sxm_fseek(fwu_service->pImageFile, FWU_IMAGE_APPCRC_POS, SXM_FILE_SEEK_SET);
        if (0 != rc) {
            ERROR_PKT("Failed to seek to the APPCRC");
            rc = SXM_E_PIPE;
            break;
        }
        else {
            rc = SXM_E_OK;
        }

        calculatedCrc =
            sxm_fwu_calculate_crc(fwu_service->pImageFile,
                                  (bctSize + FWU_IMAGE_BCT_CMD_LIST_POS - FWU_IMAGE_APPCRC_POS),
                                  fwu_service->packetData, FWU_BYTES_IN_PACKET);
        if (calculatedCrc != bctCrc) {
            ERROR_PKT("BCT CRC verification failed");
            rc = SXM_E_CORRUPT;
            break;
        }

        /* Calculate the beginning address of Application.
           According to Bill M., the beginning app address
           is the next page boundary after the end of the BCT area.
           Check to see if end of BCT area already lands on page boundary. */
        if (((bctSize + FWU_IMAGE_BCT_CMD_LIST_POS) % 256) == 0) {
            applicationStartAddress = (bctSize + FWU_IMAGE_BCT_CMD_LIST_POS);
        }
        else {
            applicationStartAddress =
                (bctSize + FWU_IMAGE_BCT_CMD_LIST_POS + 256) & 0xFFFFFF00;
        }

        /* Validate Application Image */
        rc = sxm_fseek(fwu_service->pImageFile,
                       (long)applicationStartAddress,
                       SXM_FILE_SEEK_SET);
        if (0 != rc) {
            rc = SXM_E_PIPE;
            break;
        }
        else {
            rc = SXM_E_OK;
        }

        calculatedCrc = sxm_fwu_calculate_crc(fwu_service->pImageFile,
                                              appImageLen,
                                              fwu_service->packetData,
                                              FWU_BYTES_IN_PACKET);
        if (calculatedCrc != appImageCrc) {
            ERROR_PKT("App Image CRC verification failed");
            rc = SXM_E_CORRUPT;
            break;
        }

        /* IMAGE IS GOOD */

        /* Calculate the number of packets across the entire image */
        if (sxm_fdsize(fwu_service->pImageFile, &imageFileSize) != 0) {
            ERROR_PKT("Failed to get file size");
            rc = SXM_E_PIPE;
            break;
        }
        fwu_service->numPacketsTotal = (uint)imageFileSize / FWU_BYTES_IN_PACKET;

        /* Set the file pointer to the beginning */
        if (sxm_fseek(fwu_service->pImageFile, 0, SXM_FILE_SEEK_SET) != 0) {
            ERROR_PKT("Failed to seek to the beginning of the file");
            rc = SXM_E_PIPE;
            break;
        }
    }}

    return rc;
}

/***************************************************************************//**
 *
 * If update is in progress, the function releases current FWU process related
 * resources and report SXM_CALLBACK_FWU_RESULT with rc parameter.
 *
 * \param[in] rc SXe Result Code
 *
 ******************************************************************************/
static void sxm_fwu_complete(int rc) {

    FWU_EVENT_CALLBACK callback = NULL;

    LOCK(apimutex);
    /* Check if update is in progress
       and reset current update if required. */
    if (NULL != fwu_service->pImageFile) {

        sxm_fclose(fwu_service->pImageFile);
        fwu_service->pImageFile = NULL;

        fwu_service->numPacketsSent = 0;
        fwu_service->percentageCompleted = 0;

        sxm_hap_set_internal_callback(NULL);

        if (TRUE == fwu_service->sxiStartedByFwu) {
            sxm_sxi_stop();
            fwu_service->sxiStartedByFwu = FALSE;
        }

        callback = fwu_service->callback;
    }
    UNLOCK(apimutex);

    if (NULL != callback) {
        callback(SXM_CALLBACK_FWU_RESULT, rc);
    }

    return;
}

/***************************************************************************//**
 *
 * FWU Service thread function
 *
 * \param[in] pData unused partameter
 *
 * \retval NULL
 *
 ******************************************************************************/
static void sxm_fwu_thread(void *pData) {
    int rc = SXM_E_OK;
    SXMQueueMsg msg;
    BOOL sendNextPacket = FALSE;

    UNUSED_VAR(pData);

    ENTER_PKT("");

    for (;;) {

        rc = sxm_queue_get(&fwu_service->msgQueue, &msg,
                           SXM_QUEUE_INFINITE_TIMEOUT);
        if (SXM_E_OK != rc) {
            PLOG_UTL("Failed to get message from the queue (%s)",
                     sxm_sdk_format_result(rc));
            sxm_fwu_complete(SXM_E_ERROR);
            /* Exit the thread loop */
            break;
        }

        /* Process message */
        switch (msg.msgType) {
            case FWU_MSG_UPDATE_START: {
                DEBUG_PKT("Received FWU_MSG_UPDATE_START");

                /* Send FWU Config Command and wait for erase indication
                   (worst case 20 seconds according to SXI Specification) */
                rc = sxm_sxi_fwup_configure(FWU_BYTES_IN_PACKET,
                                            (int)fwu_service->numPacketsTotal);
                if (SXM_E_OK != rc) {
                    ERROR_PKT("FWU config failed (%s)",
                              sxm_sdk_format_result(rc));
                    rc = SXM_E_ERROR;
                    break;
                }

                /* Subscribe for HAP notifications */
                sxm_hap_set_internal_callback(fwu_hap_internal_callback);

                /* Check current HAP status and suspend FWU if HAP is in progress */
                if (FALSE == sxm_hap_is_playback_in_progress()) {
                    sendNextPacket = TRUE;
                }
            }
            break;

            case FWU_MSG_THREAD_STOP: {
                /* Service is no longer running. Service status
                   must be SXM_SERVICE_STOPPING at this point. */
                DEBUG_PKT("Received FWU_MSG_THREAD_STOP");
                /* Signal exiting the thread loop */
                rc = SXM_E_STATE;
            }
            break;

            case FWU_MSG_NEXT_PACKET: {
                /* Do nothing here.
                   Next packet will be sent or not
                   depending on sendNextPacket flag. */
                DEBUG_PKT("Received FWU_MSG_NEXT_PACKET");
            }
            break;

            case FWU_MSG_HAP_STARTED: {
                /* Suspend packets sending */
                DEBUG_PKT("Received FWU_MSG_HAP_STARTED");
                sendNextPacket = FALSE;
            }
            break;

            case FWU_MSG_HAP_STOPPED: {
                /* Resume packets sending */
                DEBUG_PKT("Received FWU_MSG_HAP_STOPPED");
                sendNextPacket = TRUE;
            }
            break;

            default: {
                ERROR_UTL("Unexpected message type: %d", msg.msgType);
                rc = SXM_E_ERROR;
            }
            break;
        }

        /* Free message memory */
        sxm_queue_msg_release(&msg);

        /* Check for error */
        if (SXM_E_OK != rc) {
            sxm_fwu_complete(rc);
            sendNextPacket = FALSE;

            /* SXM_E_STATE means thread exit
               caused by FWU_MSG_THREAD_STOP message */
            if (SXM_E_STATE == rc) {
                break;
            }

            continue;
        }

        /* Check for update to proceed */
        if (FALSE == sendNextPacket) {
            continue;
        }

        /* Read in next packet from file */
        rc = (int)sxm_fread(fwu_service->packetData,
                            1, FWU_BYTES_IN_PACKET,
                            fwu_service->pImageFile);
        if (FWU_BYTES_IN_PACKET != rc) {
            ERROR_UTL("Data packet reading failed");
            sxm_fwu_complete(SXM_E_ERROR);
            sendNextPacket = FALSE;
            continue;
        }

        /* Transmit packet (packets count is used as packet ID)*/
        rc = sxm_sxi_fwup_packet((ushort)fwu_service->numPacketsSent,
                                 &fwu_service->packetData[0]);
        if (SXM_E_OK != rc) {
            ERROR_PKT("Data packet sending failed");
            sxm_fwu_complete(SXM_E_ERROR);
            sendNextPacket = FALSE;
            continue;
        }

        fwu_service->numPacketsSent++;

        DEBUG_PKT("Sent data packet %u/%u",
                  fwu_service->numPacketsSent,
                  fwu_service->numPacketsTotal);

        /* Check if all the packets have been sent out */
        if (fwu_service->numPacketsSent == fwu_service->numPacketsTotal) {

            /* Image has been downloaded to the module,
               send Program command */
            rc = sxm_sxi_fwup_prog();

            if (SXM_E_OK == rc) {
                /* Send final progress information */
                fwu_service->percentageCompleted = 1000;
                fwu_service->callback(SXM_CALLBACK_FWU_PROGRESS, 1000);
            }
            else {
                ERROR_PKT("FWU Programming failed (%s)",
                          sxm_sdk_format_result(rc));
                rc = SXM_E_ERROR;
            }

            sxm_fwu_complete(rc);
            sendNextPacket = FALSE;

            continue;
        }
        else {
            /* Calculate current progress in tenths of a percent */
            uint currentProgress =
                (fwu_service->numPacketsSent * 1000U) / fwu_service->numPacketsTotal;

            /* Call callback function every 1% of the progress */
            if ((currentProgress - fwu_service->percentageCompleted) >= 10) {

                fwu_service->percentageCompleted = currentProgress;

                fwu_service->callback(SXM_CALLBACK_FWU_PROGRESS, (int)currentProgress);
            }
        }

        /* Resubmit message for next packet sending */
        rc = sxm_queue_put(&fwu_service->msgQueue,
                           NULL, FWU_MSG_NEXT_PACKET, 0,
                           MSG_PRIO_NORMAL);
        if (SXM_E_OK != rc) {
            PLOG_UTL("Failed to put FWU_MSG_NEXT_PACKET");
            sxm_fwu_complete(SXM_E_ERROR);
            break;
        }
    }

    LEAVE_PKT("%s", sxm_sdk_format_result(rc));

    return;
}

/***************************************************************************//**
 *
 * The function initializes thread related resources and creates FWU thread.
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_THREAD Thread creation failed
 * \retval SXM_E_NOMEM Memory allocation failed
 * \retval SXM_E_ERROR Mutex init failed
 *
 ******************************************************************************/
static int sxm_fwu_thread_create(void) {

    int rc = SXM_E_OK;

    /* Create thread's queue mutex */
    if (SXM_EPAL_OK != sxm_mutex_init(&fwu_service->queueMutex,
                                      SXM_MUTEX_TYPE_REGULAR)) {
        ERROR_PAL("Failed to init the queue mutex");
        rc = SXM_E_ERROR;
    }
    else {
        /* Create thread's message queue */
        rc = sxm_queue_create(&fwu_service->msgQueue,
                              FWU_MSG_QUEUE_SIZE,
                              &fwu_service->queueMutex,
                              SXM_QUEUE_RESERVE_LEGACY,
                              FWU_QUEUE_NAME,
                              NULL);
        if (SXM_E_OK != rc) {
            ERROR_UTL("Failed to create the queue");
            sxm_mutex_destroy(&fwu_service->queueMutex);
        }
        else {
            /* Create FWU thread */
            rc = sxm_thread_create(&fwu_service->threadId,
                                   &gThreadAttrs,
                                   &sxm_fwu_thread,
                                   NULL);
            if (SXM_EPAL_OK != rc) {
                ERROR_PAL("Failed to create the thread");
                sxm_queue_destroy(&fwu_service->msgQueue);
                sxm_mutex_destroy(&fwu_service->queueMutex);
                rc = SXM_E_THREAD;
            }
        }
    }

    return rc;
}

/***************************************************************************//**
 *
 * The function stops FWU thread and releases thread related resources.
 *
 ******************************************************************************/
static void sxm_fwu_thread_shutdown(void) {

    /* Command the thread to stop */
    int rc = sxm_queue_put(&fwu_service->msgQueue,
                           NULL, FWU_MSG_THREAD_STOP, 0,
                           MSG_PRIO_HIGH);
    if (SXM_E_OK == rc) {
        /* Wait for the thread completion */
        sxm_thread_join(fwu_service->threadId);
        /* Release thread related reqources */
        sxm_queue_destroy(&fwu_service->msgQueue);
        sxm_mutex_destroy(&fwu_service->queueMutex);
    }
    else {
        ERROR_UTL("Failed to put FWU_MSG_THREAD_STOP");
    }

    return;
}

/***************************************************************************//**
 *
 * The function verifies input file and starts the update.
 *
 * \param[in] imageFilePathpath to the image file to be programmed
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_PIPE Failed to open image file
 * \retval SXM_E_CORRUPT Image file CRC verification failed
 * \retval SXM_E_UNSUPPORTED Image is incompatible with module hardware
 * \retval SXM_E_ERROR General error
 *
 ******************************************************************************/
static int sxm_fwu_start_update(const char *imageFilePath) {

    int rc = SXM_E_OK;

    switch (0) { default: {

        /* Open firmware image file */
        fwu_service->pImageFile = sxm_fopen(imageFilePath, "rb");
        if (NULL == fwu_service->pImageFile) {
            ERROR_PAL("Cannot open image file: %s", imageFilePath);
            rc = SXM_E_PIPE;
            break;
        }

        /* Validate Binary */
        rc = sxm_fwu_validate_binary();
        if (SXM_E_OK != rc) {
            sxm_fclose(fwu_service->pImageFile);
            fwu_service->pImageFile = NULL;
            break;
        }

        /* Command the thread to start FWU process */
        rc = sxm_queue_put(&fwu_service->msgQueue,
                           NULL, FWU_MSG_UPDATE_START, 0,
                           MSG_PRIO_NORMAL);
        if (SXM_E_OK != rc) {
            ERROR_UTL("Failed to put FWU_MSG_UPDATE_START");
            sxm_fclose(fwu_service->pImageFile);
            fwu_service->pImageFile = NULL;
            break;
        }
    }}

    return rc;
}

/***************************************************************************//**
 *
 * The function stops the thread and releases FWU Service resources.
 *
 ******************************************************************************/
static void sxm_fwu_cleanup(void) {

    if (NULL != fwu_service) {

        sxm_fwu_thread_shutdown();

        sxe_free(fwu_service);
        fwu_service = NULL;
    }

    return;
}

/******************************************************************************
 *                                                                            *
 *            Application Interface                                           *
 *            =====================                                           *
 *                                                                            *
 ******************************************************************************/

/***************************************************************************//**
 *
 * The function starts Firmware update service.
 *
 * \param[in] callback pointer callback function to be called
 * \param[in] debugLevel the debug level for the Firmware Update module
 * \param[in] imageFilePathpath to the image file to be programmed
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Inappropriate status of FWU or SXi
 * \retval SXM_E_NOMEM Memory allocation failed
 * \retval SXM_E_PIPE Failed to open image file
 * \retval SXM_E_CORRUPT Image file CRC verification failed
 * \retval SXM_E_FAULT NULL parameter
 * \retval SXM_E_THREAD Thread creation Failed
 * \retval SXM_E_UNSUPPORTED Image is incompatible with module hardware
 * \retval SXM_E_ERROR General error
 *
 ******************************************************************************/
SXESDK_API int sxm_fwu_start(FWU_EVENT_CALLBACK callback,
                             int debugLevel,
                             const char *imageFilePath) {
    int rc = SXM_E_OK;
    SXMStatus extStatus = {SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN};
    BOOL sxiStartedByFwu = FALSE;

    LOCK(apimutex);

    ENTER_START_API(debugLevel,
                    "(callback: %p, debugLevel: %d, imageFilePath: %p)",
                    callback, debugLevel, imageFilePath);

    switch (0) { default: {

        /* Common initialization */

        if (status.service == SXM_SERVICE_STOPPING) {
            WARN_API("FWU is stopping");
            rc = SXM_E_STATE;
            break;
        }

        if (NULL == callback) {
            ERROR_API("Callback is not specified");
            rc = SXM_E_FAULT;
            break;
        }

        /* Get SDK status */
        rc = sxm_sdk_status(&extStatus);
        if (SXM_E_OK != rc) {
            ERROR_API("Failed to get SDK status");
            break;
        }

        /* The SDK must be OK */
        if (extStatus.service != SXM_SERVICE_OK) {
            ERROR_API("SDK is not started");
            rc = SXM_E_STATE;
            break;
        }

        /* Get SXi status */
        rc = sxm_sxi_status(&extStatus);
        if (SXM_E_OK != rc) {
            ERROR_API("Failed to get SXI status");
            break;
        }

        if (SXM_SERVICE_STOPPED == extStatus.service) {
            rc = sxm_sxi_start(&fwu_callback_sxi_dummy, NULL, debugLevel);
            if (SXM_E_OK != rc) {
                ERROR_API("Failed to start SXI (%s)", sxm_sdk_format_result(rc));
                break;
            }
            sxiStartedByFwu = TRUE;
        }
        else if (SXM_SERVICE_OK == extStatus.service) {
            sxiStartedByFwu = FALSE;
        }
        else {
            ERROR_API("Inappropriate SXI status: %d", extStatus.service);
            rc = SXM_E_STATE;
            break;
        }

        if (NULL == imageFilePath) {
            /* This is special case when
               the application requests radio information.
               Just invoke the callback with type SXM_CALLBACK_FWU_RADIO_INFO,
               to inform the application about radio info availability.
               The application shall then use sxm_sxi_extract_radio() API
               called from within the callback to retrieve radio module information. */
            callback(SXM_CALLBACK_FWU_RADIO_INFO, SXM_E_OK);

            if (TRUE == sxiStartedByFwu) {
                sxm_sxi_stop();
            }
            break;
        }

        /* Check if called first time */
        if (SXM_SERVICE_STOPPED == status.service) {

            /* Allocate service structure */
            fwu_service = (FwuService*)sxe_calloc(1, sizeof(FwuService));
            if (NULL == fwu_service) {
                ERROR_PAL("FwuService allocation failed");
                rc = SXM_E_NOMEM;
                break;
            }

            /* Initialize debugging levels */
            fwu_service->debug_level = (uint)debugLevel;
            /* Save the FWU callback function which will notify the caller
               of status changes in the FWU service. */
            fwu_service->callback = callback;
            /* Save the flag */
            fwu_service->sxiStartedByFwu = sxiStartedByFwu;

            rc = sxm_fwu_thread_create();
            if (SXM_E_OK != rc) {
                sxe_free(fwu_service);
                fwu_service = NULL;
                break;
            }

            /* Update status */
            status.service = SXM_SERVICE_OK;
        }
        /* Check if update is in progress */
        else if (NULL != fwu_service->pImageFile) {
            WARN_API("Update is in progress");
            rc = SXM_E_STATE;
            break;
        }
        else {
            /* Update debug level, callback and SXi start flag */
            fwu_service->debug_level = (uint)debugLevel;
            fwu_service->callback = callback;
            fwu_service->sxiStartedByFwu = sxiStartedByFwu;
        }

        rc = sxm_fwu_start_update(imageFilePath);
    }}

    if (SXM_E_OK != rc) {

        if (TRUE == sxiStartedByFwu) {
            sxm_sxi_stop();
        }

        status.service = SXM_SERVICE_STOPPING;

        UNLOCK(apimutex);
        sxm_fwu_cleanup();

        LOCK(apimutex);
        status.service = SXM_SERVICE_STOPPED;
    }

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * The sxm_fwu_status function checks the status of the FWU service
 *
 * \param[out] pStatus pointer to the status structure
 *
 * \retval SXM_E_OK the status structure SXMStatus
 *                  has been successfully updated
 * \retval SXM_E_FAULT NULL pStatus parameter
 *
 ******************************************************************************/
SXESDK_API int sxm_fwu_status(SXMStatus *pStatus) {

    if (NULL == pStatus) {
        return SXM_E_FAULT;
    }

    *pStatus = status;

    return SXM_E_OK;
}

/***************************************************************************//**
 *
 * The sxm_fwu_progress function shows the progress of the fwu service.
 *
 * \param[out] pTenthPercent The percentage completed of packets programmed.
 *                           Resolution is in 0.1% (0-1000).
 *
 * \retval SXM_E_OK       on success
 * \retval SXM_E_STATE    if service is not running
 * \retval SXM_E_FAULT    if pPercentCompleted is NULL
 *
 ******************************************************************************/
SXESDK_API int sxm_fwu_progress(int *pTenthPercent) {

    int rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("(pTenthPercent: %p)", pTenthPercent);

    if (NULL == pTenthPercent) {
       rc = SXM_E_FAULT;
    }
    /* Check if service is started */
    else if (SXM_SERVICE_OK != status.service) {
        rc = SXM_E_STATE;
    }
    /* Check if update is in progress */
    else if (NULL == fwu_service->pImageFile) {
        rc = SXM_E_STATE;
    }
    else {
        *pTenthPercent = (int)fwu_service->percentageCompleted;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * The sxm_fwu_stop function stops Firmware Update service.
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_STATE  The service is not running
 * \retval SXM_E_BUSY   Attempt to stop the service from its own callback
 *
 ******************************************************************************/
SXESDK_API int sxm_fwu_stop(void) {

    int rc = SXM_E_OK;
    uint debugLevel = DEBUG_VAR;

    UNUSED_VAR(debugLevel);

    LOCK(apimutex);

    if (SXM_SERVICE_OK != status.service) {
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    ENTER_API("");

    /* Prevent the thread from stopping and killing itself */
    if (SXM_EPAL_OK == sxm_thread_isme(fwu_service->threadId)) {
        ERROR_API("API call from the service thread");
        LEAVE_API("%s", sxm_sdk_format_result(rc));
        UNLOCK(apimutex);
        return SXM_E_BUSY;
    }

    status.service = SXM_SERVICE_STOPPING;

    UNLOCK(apimutex);
    sxm_fwu_cleanup();

    LOCK(apimutex);
    status.service = SXM_SERVICE_STOPPED;

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * The function sxm_fwu_set_debug allows the application to change the
 * logging level on the fwu module once it has been initialized.
 *
 * \param[in] debugLevel Level of debugging desired
 *
 * \retval SXM_E_OK     set debug successful
 * \retval SXM_E_STATE  if service is not running
 *
 ******************************************************************************/
SXESDK_API int sxm_fwu_set_debug(int debugLevel) {

    int rc = SXM_E_OK;

    LOCK(apimutex);

    if (status.service != SXM_SERVICE_OK) {
        rc = SXM_E_STATE;
    }
    else {
        fwu_service->debug_level = (uint)debugLevel;
        DEBUG_API("(debugLevel: %d)", debugLevel);
    }

    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * The sxm_fwu_get_debug function is used to get the debug level for the service.
 *
 * \param[out] pDebugLevel returned debug level
 *
 * \retval SXM_E_OK     on success
 * \retval SXM_E_STATE  if service is not running
 * \retval SXM_E_FAULT  if pDebugLevel is NULL
 *
 ******************************************************************************/
int sxm_fwu_get_debug(int *pDebugLevel)
{
    int rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("(debugLevel: %p)", pDebugLevel);

    if (status.service != SXM_SERVICE_OK) {
        rc = SXM_E_STATE;
    }
    else if (NULL == pDebugLevel) {
        rc = SXM_E_FAULT;
    }
    else {
        *pDebugLevel = (int)fwu_service->debug_level;
        DEBUG_API("debugLevel = %d", *pDebugLevel);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

#endif /* SXM_USE_FWU */
