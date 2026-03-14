/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*****************************************************************************//**
 * \file sxm_link8_protocol.c
 * \author Victor Abreu
 * \date 03/07/2017
 *
 * Implementation of the SiriusXM SDK for GEN8 link layer.
 ********************************************************************************/
#include <sxm_build.h>

#if (SXM_USE_GEN8)

#define DEBUG_TAG "link8"

#include <util/sxm_common_internal.h>
#include <util/sxm_noname_internal.h>
#include "sxm_link8.h"
#include "sxm_link8_internal.h"
#ifdef _WIN32
#include <windows.h>
#endif

 /*==========================> STATIC PARAMETERS <==============================*/


/* A pointer to the  link8 service structure.*/
static Link8ServiceType *service = NULL;

/** Thread attributes */
static const SXMThreadAttrs_t gThreadAttrs = { "Link8 Thread", 0U, 0U };

/* This is used to safety stop the link8 thread */
static INT32 going = 0;

/* buffer to transmit/receive the data from the hal */
static UINT16 rxBufferNum = 0;
/* use engineering size which is larger but in produciton code will limit access for this bugger to LNK8_PACKET_RX_MAX_SIZE_PROD */
static UINT8 rxBuffer[LNK8_PACKET_RX_MAX_SIZE_ENG];
static UINT16 txBufferNum = 0;
static UINT8 txBuffer[LNK8_PACKET_TX_MAX_SIZE];

/* pointers to search for sync byte */
static UINT8 *pSearchSync = &rxBuffer[0];
static UINT8 *pSearchEnd = &rxBuffer[0];

/* This the size of the expected SXe8 message is currently being received */
static UINT16 rxNumMsgBytes = 0;

static UINT32 packetExtractCount = 0;
static UINT32 packetExtractCount_i = 0;
static UINT32 packetSynchCount = 0;

static INT32 link8_packet_rx_max_size;

/* additional pointers to search for possible message while waiting for long message */
static UINT8 *pSearchSyncTemp = &rxBuffer[0];
static UINT16 rxNumMsgBytesTemp = 0;

/*
 * A mutex used to ensure serial execution of the serial port
 */
static SXMMutex_t portmutex = SXM_PAL_MUTEX_INITIALIZER;

/*
* A mutex used to ensure read/write data access from multiple threads
*/
static SXMMutex_t dataMutex = SXM_PAL_MUTEX_INITIALIZER;

static INT32 get_link8_going_flag(void);
static void set_link8_going_flag(INT32 goingFlag);


/* mutex protected api to access going flag */
static INT32 get_link8_going_flag(void) { INT32 retGoingFlag; LOCK(dataMutex); retGoingFlag = going; UNLOCK(dataMutex); return retGoingFlag; }
static void set_link8_going_flag(INT32 goingFlag) { LOCK(dataMutex); going = goingFlag; UNLOCK(dataMutex); }


/*******************************************************************************//**
 *
 * \brief a helper function to get debugging trace from HAL
 * *
 * \param[in] type          type of debugging trace
 * \param[in] msg           message to log
 *
 * \retval none
 *
 ********************************************************************************/
static void sxm_link8_hal_print_callback(int type, const char* msg) {
    switch (type) {
        case SXM_HAL_PRINT_TYPE_DEBUG: {
            DEBUG_LLI("%s", msg);
            break;
        }
        case SXM_HAL_PRINT_TYPE_ERROR: {
            ERROR_LLI("%s", msg);
            break;
        }
        case SXM_HAL_PRINT_TYPE_ENTER_API: {
            ENTER_LLI("%s", msg);
            break;
        }
        case SXM_HAL_PRINT_TYPE_LEAVE_API: {
            LEAVE_LLI("%s", msg);
            break;
        }
        default: {
            ERROR_LLI("Unknown SXM HAL PRINT TYPE: [%d] with message: %s", type, msg);
            break;
        }
    }
}

/*******************************************************************************//**
 *
 * \brief a helper function to calculate the checksum
 * *
 * \param[in] pPacket       a pointer to the first byte (sync byte) in the packet (SXe8 message)
 * \param[in] nPacketSize   size of the packet (SXe8 message)
 *
 * \retval checksum         the calculated checksum
 *
 ********************************************************************************/
static UINT16 sxm_link8_cal_checksum(UINT8 *pPacket, UINT16 nPacketSize) {

    UINT32 checksum = 0;
    UINT32 index = 0;

    for (index = 0; index < nPacketSize; index++) {
        /* Basic XOR checksum */
        checksum += ((UINT8 *)pPacket)[index];

        /* Make it a Fletcher Checksum. Add a constant value to insure that the
        'all zero' case won't cause the result to stay static.
         The 0xFF mask insures that the following carry wrap will not
        XOR the same value back into the current state. */
        checksum += ((checksum & 0xFF) << 8) + 0x100;

        /* Wrap the carry bit(s) back to the bottom of the checksum. Mask off the
        carry bits so that this calculation can be interrupted and continued from the
        interruption point while only storing the 16 bit checksum. */
        checksum = (checksum ^ (checksum >> 16)) & 0xFFFF;
    }

    /* At this point, the Checksum is a valid returnable 16-bit value.
    It could be stored and then used as a seed for a following calculation
    over a second buffer. The result of this would return the same checksum
    as if the two buffers were concatenated and this function were run over
    over them once. */

    return((UINT16)checksum);
}

/*******************************************************************************//**
 *
 * \brief a helper function to determine if checksum is vaild
 * *
 * \param[in] none
 *
 * \retval SXM_E_OK         checksum is vaild
 * \retval SXM_E_INVAL      checksum is not vaild
 *
 ********************************************************************************/
static INT32 sxm_link8_is_checksum_valid(void) {

    INT32 rc = SXM_E_INVAL;
    UINT16 rxChecksum, calChecksum;
    UINT8 rxChecksumMsb, rxChecksumLsb;

    /* get the received checksum */
    rxChecksumMsb = *(pSearchSync + LNK8_HDR_CHECKSUM_MSB_OFFSET);
    rxChecksumLsb = *(pSearchSync + LNK8_HDR_CHECKSUM_LSB_OFFSET);
    rxChecksum = (UINT16)(((UINT16)rxChecksumMsb << 8) + ((UINT16)rxChecksumLsb));

    /* zero all the checksum */
    *(pSearchSync + LNK8_HDR_CHECKSUM_MSB_OFFSET) = 0;
    *(pSearchSync + LNK8_HDR_CHECKSUM_LSB_OFFSET) = 0;

    /* calculate the checksum */
    calChecksum = sxm_link8_cal_checksum(pSearchSync, rxNumMsgBytes);

    /* Does the checksum match ? */
    if (rxChecksum == calChecksum) {
        rc = SXM_E_OK;
    }

    /* cleanup put the checksum back */
    *(pSearchSync + LNK8_HDR_CHECKSUM_MSB_OFFSET) = rxChecksumMsb;
    *(pSearchSync + LNK8_HDR_CHECKSUM_LSB_OFFSET) = rxChecksumLsb;

    return rc;
}

/*******************************************************************************//**
 *
 * \brief a helper function to determine if checksum is vaild
 * *
 * \param[in]               none
 *
 * \retval                  none
 *
 ********************************************************************************/
static void sxm_link8_extract_packet(void) {

    UINT8 type;
    INT32 handle;
    sxm_link8_message_callback cb;
    UINT8 tId, msgId;

    do {
        /* Is link8 service active ? */
        if ((get_link8_going_flag() == 0) || (service == NULL)) {
            /* not active */
            ERROR_LLI("service not running");
            break;
        }

        /* increment the number of packet extracted */
        packetExtractCount++;
        packetExtractCount_i++;

        /* Is it SXe8 data packet message type or SXe8 control message type ? */
        if ((*(pSearchSync + LNK8_HDR_MESSAGE_ID_OFFSET) == LNK8_SDTP_DATA_PACKET_DISPATCH_OPCODE) ||
            (*(pSearchSync + LNK8_HDR_MESSAGE_ID_OFFSET) == LNK8_XMAPP_DATA_PACKET_DISPATCH_OPCODE)) {
            /* it is a data type */
            type = SXE8_DATA_MSG_TYPE;
            tId = *(pSearchSync + LNK8_HDR_TRANSACTION_ID_OFFSET);
            msgId = *(pSearchSync + LNK8_HDR_MESSAGE_ID_OFFSET);

            DEBUG_LLI("Data Pkt Extracted. pkt count = %d, rxNumMsg = %d, tId = %d, msgId = %d",
                      packetExtractCount, rxNumMsgBytes, tId, msgId);
        } else {
            /* it is a control type */
            type = SXE8_CONTROL_MSG_TYPE;
            tId = *(pSearchSync + LNK8_HDR_TRANSACTION_ID_OFFSET);
            msgId = *(pSearchSync + LNK8_HDR_MESSAGE_ID_OFFSET);

            DEBUG_LLI("Control Pkt Extracted. pkt count = %d, rxNumMsg = %d, tId = %d, msgId = %d",
                      packetExtractCount, rxNumMsgBytes, tId, msgId);
        }

        /* protect shared device table from further access */
        LOCK(service->service_mutex);

        /* callback the device which is requesting the given data */
        for (handle = 0; handle < LNK8_DEV_MAX_NUM; handle++) {
            /* Is this handle active ? */
            if (service->sDevicesList[handle].handle != 0) {

                /* active handle, lets get the callback pointer */
                cb = service->sDevicesList[handle].cbs[type];

                /* Is the callback pointer present ? */
                if (cb != NULL) {

                    /* callback with SXe8 message minus the header (sync, NumMsgBytes, Checksum) */
                    cb(type, (pSearchSync + LNK8_HDR_TOTAL_SIZE), (unsigned int)(rxNumMsgBytes - LNK8_HDR_TOTAL_SIZE),
                       service->sDevicesList[handle].users[type]);
                }
            }
        }
        /* protect shared device table from further access */
        UNLOCK(service->service_mutex);

    } while (0);
}

/*******************************************************************************//**
 *
 * \brief a helper function to search for the SXe8 message packet
 * *
 * \param[in]                none
 *
 * \retval                   none
 *
 ********************************************************************************/
static void sxm_link8_sync_search(void) {
    /* SEARCHING SYNC BYTE */
    while (pSearchSync < pSearchEnd) {

        /* Is this a sync byte ? */
        if (*pSearchSync == LNK8_HDR_SYNC_BYTE) {

            /* a possible sync found */
            packetSynchCount++;

            DEBUG_LLI("Sync found - %d. rxBuffer = %d, rxNumMsg = %d (pEnd - pSync) = %d",
                      packetSynchCount, rxBufferNum, rxNumMsgBytes, (pSearchEnd - pSearchSync));

            /* a possible sync found */
            packetSynchCount++;

            /********************************************************/
            /* --- START CHECK #1: HEADER RECEPTION VALIDATION ---  */
            /********************************************************/
            /* Is the SXe8 message header available (sync + number of bytes + checksum) ? */
            /* Is there enough data to verify SXe8 header ? */
            if ((pSearchEnd - pSearchSync) > LNK8_HDR_NUM_MSG_BYTES_LSB_OFFSET) {
                /* CHECK #1 RESULT 1: header is received */
                /* get "number of bytes" field (total SXe8 message size) ? */
                rxNumMsgBytes = (UINT16)((((UINT16) *(pSearchSync + LNK8_HDR_NUM_MSG_BYTES_MSB_OFFSET)) << 8) +
                    ((UINT16) *(pSearchSync + LNK8_HDR_NUM_MSG_BYTES_LSB_OFFSET)));

                DEBUG_LLI("Chk #1 r 1: header reception - OK. rxBuffer = %d, rxNumMsg = %d",
                          rxBufferNum, rxNumMsgBytes);

                /********************************************************/
                /* --- START CHECK #2: PACKET SIZE VALIDATION ---       */
                /********************************************************/
                if ((rxNumMsgBytes >= LNK8_PACKET_MIN_SIZE) && (rxNumMsgBytes <= link8_packet_rx_max_size)) {
                    /* CHECK #2 RESULT 1: packet size within the allowed range */
                    DEBUG_LLI("Chk #2 r 1: packet size validation - OK. rxBuffer = %d, rxNumMsg = %d",
                              rxBufferNum, rxNumMsgBytes);

                    /********************************************************/
                    /* --- START CHECK #3: PACKET RECEPTION VALIDATION ---  */
                    /********************************************************/
                    if ((pSearchEnd - pSearchSync) >= rxNumMsgBytes) {
                        /* CHECK #3 RESULT 1: complete packet received  */
                        DEBUG_LLI("Chk #3 r 1: packet reception - OK. rxBuffer = %d, rxNumMsg = %d",
                                  rxBufferNum, rxNumMsgBytes);

                        /********************************************************/
                        /* --- START CHECK #4: CHECKSUM VALIDATION ---          */
                        /********************************************************/
                        if (sxm_link8_is_checksum_valid() == SXM_E_OK) {

                            /* CHECK #4 RESULT 1: valid checksum - checksum is OK */
                            DEBUG_LLI("Chk #4 r 1: checksum validation - OK. rxBuffer = %d, rxNumMsg = %d",
                                      rxBufferNum, rxNumMsgBytes);

                            /* restart the sync search after the current packet is extracted
                            from the buffer Of course this assuming additional bytes got
                            transmitted for another packet to also be in the buffer. */
                            sxm_link8_extract_packet();

                            /* jump over extracted SXe packet */
                            pSearchSync += (rxNumMsgBytes - 1);

                        } else {
                            /* CHECK #4 RESULT 1: invalid checksum - checksum is NG */
                            DEBUG_LLI("Chk #4 r 2: checksum validation - NG. rxBuffer = %d, rxNumMsg = %d",
                                      rxBufferNum, rxNumMsgBytes);
                        }
                        /********************************************************/
                        /* --- END CHECK #4: CHECKSUM VALIDATION ---            */
                        /********************************************************/
                    } else {
                        /* CHECK #3: RESULT 2: incomplete packet received */
                          /* Incomplete packet received,
                             need more data to continue checking */
                        DEBUG_LLI("Chk #3 r 2: packet reception - NEED MORE DATA. rxBuffer = %d, rxNumMsg = %d",
                                  rxBufferNum, rxNumMsgBytes);
                        break;
                    }
                    /********************************************************/
                    /* --- END CHECK #3: PACKET RECEPTION VALIDATION ---    */
                    /********************************************************/
                } else {
                    DEBUG_LLI("Chk #2 r 2: packet size validation - NG. rxBuffer = %d, rxNumMsg = %d",
                              rxBufferNum, rxNumMsgBytes);
                }
                /********************************************************/
                /* --- END CHECK #2: PACKET SIZE VALIDATION ---         */
                /********************************************************/
            } else {
                /* CHECK 1: RESULT 2 - INCOMPLETE HEADER RECEIVED */
                /* Incomplete header received,
                need more data to continue checking */
                DEBUG_LLI("Chk #1 r 2: header reception - NEED MORE DATA. rxBuffer = %d, rxNumMsg = %d",
                          rxBufferNum, rxNumMsgBytes);
                break;
            }
            /********************************************************/
            /* --- END CHECK #1: HEADER RECEPTION VALIDATION ---    */
            /********************************************************/
        } else {
            DEBUG_LLI("Sync Missing - %d. rxBuffer = %d, rxNumMsg = %d (pEnd - pSync) = %d",
                      packetSynchCount, rxBufferNum, rxNumMsgBytes, (pSearchEnd - pSearchSync));
        }

        /* We reached this line code because either
            a. No sync byte found
            b. payload size out of range (CHECK #3: PACKET SIZE VALIDATION -- OUT OF RANGE)
            c. invalid checksum (CHECK #4: CHECKSUM VALIDATION -- CHECKSUM FAILURE)
            d. packet extracted, but maybe more data in buffer (CHECK #4: CHECKSUM VALIDATION -- CHECKSUM GOOD)
        */
        /* continue the search for a sync byte */
        pSearchSync += LNK8_HDR_SYNC_SIZE;
        rxNumMsgBytes = 0;
    }
}

/*******************************************************************************//**
 *
 * \brief link8 layer thread to get data from the HAL and process it
 * *
 * \param[in]                none
 *
 * \retval                   none
 *
 ********************************************************************************/
static void sxm_link8_thread(void *dummy) {
    INT32 rc = 0;
    INT16 rxBufferNum_i = 0;
    SXMSdkConfig config;
    UNUSED_VAR(dummy);

    /* initialize the receive buffer parameters */
    memset(rxBuffer, 0, sizeof(rxBuffer));
    rxBufferNum = 0;
    pSearchSync = &rxBuffer[0];
    pSearchEnd = &rxBuffer[0];
    
    if (sxm_sdk_get_config(&config) == SXM_E_OK) {
        if (config.ENGControl == SXM_SDK_ENG_ENABLED) {
            link8_packet_rx_max_size = LNK8_PACKET_RX_MAX_SIZE_ENG;
        } else {
            link8_packet_rx_max_size = LNK8_PACKET_RX_MAX_SIZE_PROD;
        }
    } else {
        /* defensive programming assume production mode */
        link8_packet_rx_max_size = LNK8_PACKET_RX_MAX_SIZE_PROD;
    }

    /* initialize the received SXe8 message parameters */
    rxNumMsgBytes = 0;

    /* initialize debugging parameters */
    packetExtractCount = 0;
    packetSynchCount = 0;

    /* tread can run */
    set_link8_going_flag(1);

    /* start reading the SXe8 message packets from the GEN8 Module */
    while (get_link8_going_flag()) {

        /* monitor SXe8 communication until SXe8 data is received or timeout */
        rc = sxm_hal_hw_select(SXM_MILLISEC_PER_SEC);

        /* rc = 1: data is available */
        /* rc = 0: timeout/no data is available */
        /* rc = neg: failure/hardware */
        /* Is there data available now ? */
        if (rc != 1) {
            /* no data available */
            /* Is it hardware failure (result = neg) ? */
            if (get_link8_going_flag() && (rc != 0)) {
                ERROR_LLI("Failed to select for reading from hardware layer");
                /* Set the 50ms timeout to wait before the another read attempt
                The timeout is reduced from 1s because it too long and does not give a chance
                to receive the response to a command in time (4 attempts with 200ms delay). */
                sxm_usleep(50 * MICROSEC_PER_MILLISEC);
            }
            DEBUG_LLI("sxm_hal_hw_select result = %d", rc);
            /* back to monitoring for SXe8 communication */
            continue;
        }

        /* data is available, lets read it */
        /* SXe message data was been received from GEN8 module, lets read it */
        rxBufferNum_i = (INT16)sxm_hal_hw_rx(&rxBuffer[rxBufferNum], (unsigned int)(link8_packet_rx_max_size - rxBufferNum));

        /* defensive programming (something wrong with driver) */
        if (rxBufferNum_i > link8_packet_rx_max_size - rxBufferNum) {
            /* failure in reading port read returning more data then requested */
            ERROR_LLI("Failed to read from port returning more data then requested");
            continue;
        }

        /* rxBufferNum < 0: read failure */
        /* rxBufferNum = 0: no bytes read */
        /* rxBufferNum > 0: got bytes */
        /* Was there bytes read ? */
        /* Was it possible the other side closed the port ? */
        if (rxBufferNum_i <= 0) {
            /* no bytes read or maybe port closed by other side */
            if (rxBufferNum_i == 0) {
#if !defined(WIN32)
                /* no bytes read */
                DEBUG_LLI("Zero bytes read, possibly other end has closed the pipe");
                sxm_usleep(50 * MICROSEC_PER_MILLISEC);
#endif
            } else {
                /* failure in reading from the port */
                ERROR_LLI("Failed to read from port");
            }

            continue;
        }

        /* adjust the buffer parameters to account for the new data */
        rxBufferNum = (UINT16)(rxBufferNum + rxBufferNum_i);
        pSearchEnd = &rxBuffer[rxBufferNum];

        DEBUG_LLI("Received data. rxBuffer_i = %d, rxBuffer = %d, rxNumMsg = %d",
                  rxBufferNum_i, rxBufferNum, rxNumMsgBytes);

        /* QUESTION 1: UNSYNCRONIZED DATA STREAM (rxNumMsgBytes == 0)
                        Is there sufficient data for at least min SXe8 packet size ? (rxBufferNum >= LNK8_PACKET_MIN_SIZE)*/
                        /* QUESTION 2: IN THE MIDDLE OF SXe8 MESSAGE COLLECTON (rxNumMsgBytes > 0)
                                        Was the complete message received ? (rxBufferNum >= rxNumMsgBytes) ? */
        if (((rxNumMsgBytes == 0) && (rxBufferNum >= LNK8_PACKET_MIN_SIZE)) ||
            ((rxNumMsgBytes > 0) && (rxBufferNum >= rxNumMsgBytes))) {

            /* initialize the number of packets extract per session count */
            packetExtractCount_i = 0;

            /* lets search for sync in the received buffer  */
            sxm_link8_sync_search();

            /* Three possible outcome from searching the rx buffer for sync
            CASE 1: all bytes in the received buffer was consumed either by extracting
                    SXe8 messages or not finding a sync byte or both.
            CASE 2: A sync byte was found in the middle of the received buffer. For this case, the
                    received data stream was previously not synchronized.
            CASE 3: Need more data to complete the assembling of the packet (SXe8 message). */
            if (pSearchSync >= pSearchEnd) {
                /* CASE 1: all bytes in the received buffer was consumed.
                either one or more packet (SXe8 message) was extracted or no sync byte was found */
                DEBUG_LLI("CASE 1: all bytes consumed");
                rxBufferNum = 0;
                pSearchSync = &rxBuffer[0];
                pSearchEnd = &rxBuffer[0];
                rxNumMsgBytes = 0;

            } else if (pSearchSync > &rxBuffer[0]) {
                /* CASE 2: a sync was found in the middle of the rx buffer. received data stream
                was previously not synchronized */
                /* calculate the portion of the SXe8 message that has already been collected */
                rxBufferNum = (UINT16)(pSearchEnd - pSearchSync);
                DEBUG_LLI("CASE 2: a sync in middle");
                /* lets put the sync back at top of the buffer */
                for (rxBufferNum_i = 0; rxBufferNum_i < rxBufferNum; rxBufferNum_i++) {
                    rxBuffer[rxBufferNum_i] = *pSearchSync;
                    pSearchSync++;
                }
                pSearchSync = &rxBuffer[0];
                pSearchEnd = &rxBuffer[rxBufferNum];

            } else {
                /* CASE 3: nothing to do, but wait to collect more data */
                DEBUG_LLI("CASE 3: wait for data");
            }
        } else if ((rxNumMsgBytes > 0) && (rxBufferNum < rxNumMsgBytes)) {

            /* for robustness, lets check if there is collision in SXi8 packets  */
            /* Is there an embedded SXi8 packets in the received data while attempting to collect
                         or parse the previously SXi8 packet ? */

                         /* save the current state of the buffer parsing and collection parameter */
            pSearchSyncTemp = pSearchSync;
            rxNumMsgBytesTemp = rxNumMsgBytes;

            /* continue the search for a sync byte in the embedded part of the current partial collected
                 SXi packets */
            pSearchSync += LNK8_HDR_SYNC_SIZE;
            rxNumMsgBytes = 0;

            /* initialize the number of packets extract per session count */
            packetExtractCount_i = 0;

            /* lets search for sync in the received buffer  */
            sxm_link8_sync_search();

            /* was at least one packet extracted during this check for collision ? */
            if (packetExtractCount_i > 0) {
                DEBUG_LLI("COLLISON DETECTED: Found an embedded packet in previous packet data section\n");
                /* Three possible outcome from searching the rx buffer for sync
                                CASE 1: all bytes in the received buffer was consumed either by extracting
                                    SXe8 messages or not finding a sync byte or both.
                                CASE 2: A sync byte was found in the middle of the received buffer. For this case, the
                                    received data stream was previously not synchronized.
                                CASE 3: Need more data to complete the assembling of the packet (SXe8 message). */
                if (pSearchSync >= pSearchEnd) {
                    /* CASE 1: all bytes in the received buffer was consumed.
                                either one or more packet (SXe8 message) was extracted or no sync byte was found */
                    DEBUG_LLI("CASE 1: all bytes consumed");
                    rxBufferNum = 0;
                    pSearchSync = &rxBuffer[0];
                    pSearchEnd = &rxBuffer[0];
                    rxNumMsgBytes = 0;

                } else if (pSearchSync > &rxBuffer[0]) {
                    /* CASE 2: a sync was found in the middle of the rx buffer. received data stream
                    was previously not synchronized */
                    /* calculate the portion of the SXe8 message that has already been collected */
                    rxBufferNum = (UINT16)(pSearchEnd - pSearchSync);
                    DEBUG_LLI("CASE 2: a sync in middle");
                    /* lets put the sync back at top of the buffer */
                    for (rxBufferNum_i = 0; rxBufferNum_i < rxBufferNum; rxBufferNum_i++) {
                        rxBuffer[rxBufferNum_i] = *pSearchSync;
                        pSearchSync++;
                    }
                    pSearchSync = &rxBuffer[0];
                    pSearchEnd = &rxBuffer[rxBufferNum];

                } else {
                    /* CASE 3: nothing to do, but wait to collect more data */
                    DEBUG_LLI("CASE 3: wait for data");
                }
            } else {
                /* since no collision detected, return back to original parsing parameters */
                pSearchSync = pSearchSyncTemp;
                rxNumMsgBytes = rxNumMsgBytesTemp;
            }
        }
    }

    return;
}

/*******************************************************************************//**
 *
 * \brief link8 start protocol function
 * *
 * \param[in] pSvc            service pointer
 * \param[in] device_path     device path to the communication port
 *
 * \retval SXM_E_OK         link8 protocol started successful
 * \retval SXM_E_INVAL      service pointer is invalid
 * \retval SXM_E_PIPE       failure to initialize HAL
 * \retval SXM_E_THREAD     failure to create link8 thread
 *
 ********************************************************************************/
INT32 sxm_link8_protocol_start(Link8ServiceType *pSvc, const char* device_path) {
    INT32 rc = SXM_E_OK;

    /* stop link8 data service */
    set_link8_going_flag(0);

    do {

        /********************************************/
        /* STEP 1: SAVE THE SERVICE POINTER         */
        /********************************************/
        /* validation of the service pointer */
        if (pSvc == NULL) {
            rc = SXM_E_INVAL;
            break;
        }
        service = pSvc;

        /********************************************/
        /* STEP 1: INITIALIZE HAL                   */
        /********************************************/
        rc = sxm_hal_hw_init(device_path, sxm_link8_hal_print_callback);
        if (rc != SXM_E_OK) {
            /* FAILURE -- hardware abstraction layer (HAL) not able to initialize*/
            ERROR_LLI("HAL initialization failed!, rc=%d", rc);
            rc = SXM_E_PIPE;
            break;
        }

        /********************************************/
        /* STEP 2: INITIALIZE UART TO DEFAULT       */
        /********************************************/
        sxm_hal_hw_change_baud_rate(460800);

        /********************************************/
        /* STEP 3: CONFIG GPIO PIN TO POWER UP      */
        /********************************************/
        sxm_hal_hw_powerup();

        /********************************************/
        /* STEP 4: CREATE LINK8 THREAD              */
        /********************************************/
        rc = sxm_thread_create(&service->link8Pid, &gThreadAttrs, &sxm_link8_thread, NULL);
        if (rc != SXM_EPAL_OK) {
            ERROR_LLI("Link8 thread creation failed!");
            rc = SXM_E_THREAD;
            break;
        }
        rc = SXM_E_OK;

    } while (0);

    /* Is the service now started OK ? */
    if (rc != SXM_E_OK) {
        /* error in service starting, lets cleanup */
        set_link8_going_flag(0);
        if (rc != SXM_E_PIPE) {
            sxm_hal_hw_powerdown();
            sxm_hal_hw_term();
        }
        service = NULL;
    }

    return rc;
}

/*******************************************************************************//**
 *
 * \brief link8 stop protocol function
 * *
 * \param[in]               none
 *
 * \retval                  none
 *
 ********************************************************************************/
void sxm_link8_protocol_stop(void) {

    /********************************************/
    /* STEP 1: STOP LINK8 THREAD                */
    /********************************************/
    /* stop link8 data service */
    set_link8_going_flag(0);
    if (service != NULL) {
        sxm_hal_hw_tx(NULL, 0U);
        sxm_thread_join(service->link8Pid);
    }

    /********************************************/
    /* STEP 2: POWER DOWN THE MODULE            */
    /********************************************/
    sxm_hal_hw_powerdown();

    /********************************************/
    /* STEP 3: STOP THE HAL                     */
    /********************************************/
    sxm_hal_hw_term();

    /********************************************/
    /* STEP 4: LINK8 DATA SERVICE NOT AVAILABLE */
    /********************************************/
    service = NULL;
}

/*******************************************************************************//**
 *
 * \brief a helper function to build and transmit SXe8 packet
 * *
 * \param[in] pPayload      a pointer to the payload (SXe8 message minus header)
 * \param[in] nPacketSize   size of payload
 *
 * \retval none
 *
 ********************************************************************************/
void sxm_link8_build_and_tx_packet(UINT8 *pPayload, UINT16 nPayloadSize) {

    UINT16 checkSum;

    /********************************************/
    /* STEP 1: BUILD THE HEADER                 */
    /********************************************/
    txBufferNum = (UINT16)(nPayloadSize + LNK8_HDR_TOTAL_SIZE);
    txBuffer[LNK8_HDR_SYNC_OFFSET] = LNK8_HDR_SYNC_BYTE;
    txBuffer[LNK8_HDR_NUM_MSG_BYTES_MSB_OFFSET] = (UINT8)(txBufferNum >> 8);
    txBuffer[LNK8_HDR_NUM_MSG_BYTES_LSB_OFFSET] = (UINT8)(txBufferNum & 0x00FF);
    txBuffer[LNK8_HDR_CHECKSUM_MSB_OFFSET] = 0;
    txBuffer[LNK8_HDR_CHECKSUM_LSB_OFFSET] = 0;

    /********************************************/
    /* STEP 2: GET THE PAYLOAD                  */
    /********************************************/
    memcpy(&txBuffer[LNK8_HDR_TRANSACTION_ID_OFFSET], pPayload, nPayloadSize);

    /********************************************/
    /* STEP 3: CALCULATE CHECKSUM               */
    /********************************************/
    checkSum = sxm_link8_cal_checksum(txBuffer, txBufferNum);

    /********************************************/
    /* STEP 4: APPLY CHECKSUM                   */
    /********************************************/
    txBuffer[LNK8_HDR_CHECKSUM_MSB_OFFSET] = (UINT8)(checkSum >> 8);
    txBuffer[LNK8_HDR_CHECKSUM_LSB_OFFSET] = (UINT8)(checkSum & 0x00FF);

    /********************************************/
    /* STEP 5 TRANSMIT PACKET                   */
    /********************************************/
    /* protect shared resources */
    LOCK(portmutex);
    sxm_hal_hw_tx(txBuffer, txBufferNum);
    UNLOCK(portmutex);
}

#endif /* SXM_USE_GEN8 */
