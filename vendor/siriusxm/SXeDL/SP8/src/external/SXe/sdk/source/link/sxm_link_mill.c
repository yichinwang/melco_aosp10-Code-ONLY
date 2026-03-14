/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
*
*   $Workfile:      Sxm_link_mill.c $
*   $Author(s):     Leslie French (refactoring by Victor Abreu)$
*   $Creation Date: 9/26/2013 $
*
*   DESCRIPTION
*
*
*    The Sxm_link_mill.c implements the SXI link layer protocol
*
********************************************************************************/
#include <sxm_build.h>

#if (!SXM_USE_GEN8)

#define DEBUG_TAG "link_mil"

#include <stdio.h>
#include <string.h>

#include <sxm_sdk.h>
#include <sxm_typ.h>
#include <util/sxm_common_internal.h>
#include <util/sxm_noname_internal.h>
#include <util/sxm_msg_queue_incl.h>
#include <util/sxm_timers_incl.h>
#include "sxm_link_internal.h"

/*==========================> STATIC PARAMETERS <==============================*/
/* Link thread debugging level */
extern unsigned int sxm_link_debug_level;

/*************************/
/* LINK STATE            */
/*************************/
static int link_state = LNK_NULL_ST;

/*************************/
/* LINK TIMER            */
/*************************/
/* delay between link start to first send attempt of sxi command in ms */
#define TRANSMIT_SXI_COMMANDS_DELAY (40)

/* timeout of link start operation in ms */
#define LINK_START_TIMER_TIMEOUT (75)

/* timeout of link setup operation in seconds */
#define LINK_SETUP_TIMER_TIMEOUT (10)

/* timeout of link read attempt in ms */
#define LINK_READ_ATTEMPT_TIMEOUT (50)

/* delay between module shutdown and following power up */
#define LINK_RESET_TIMEOUT (1000)

static uint link_start_timer_handle = INVALID_TIMER_HANDLE;
static uint link_setup_timer_handle = INVALID_TIMER_HANDLE;
static uint link_activity_timer_handle = INVALID_TIMER_HANDLE;

/*************************/
/* LINK RETRY COUNT      */
/*************************/
static int link_setup_retry_count = 0;

/*************************/
/* LINK READ BUFFER      */
/*************************/
#define LINK_READ_BUFFER_SIZE       4800

static byte rx_buffer[LINK_READ_BUFFER_SIZE];

/* sequence received and transmitted */
static byte link_pkt_rx_seq_num = 0;
static byte link_pkt_tx_seq_num = 0;

/*************************/
/* LINK BAUD RATE        */
/*************************/
static int link_baud_rate_index = SXM_LNK_BAUD_INDEX;

/*************************/
/* LINK PACKET ACTIVITY */
/*************************/
/* Number of packets since the latest connection loss check */
static int link_pkt_activity_count = 0;
/* Number of connection loss checks based on check timeout where no messages detected */
static int link_pkt_no_activity_count = 0;

/* Defines requirement connection loss timeout (ms). */
#define LINK_ACTIVITY_LOSS_DETECTION_MILLISECONDS (10000)
/* Connection loss check timeout */
#define LINK_ACTIVITY_CHECK_TIMEOUT_MILLISECONDS (500)
/* Real timeout for connection loss detection */
#define LINK_ACTIVITY_TIMEOUT_MILLISECONDS \
    (LINK_ACTIVITY_LOSS_DETECTION_MILLISECONDS /*(ms) requirement number */ - \
     LINK_ACTIVITY_CHECK_TIMEOUT_MILLISECONDS /*measurement error*/)
/* Number of failed checks due to lack of messages */
#define LINK_ACTIVITY_MAX_ALLOWED_TIMEOUTS \
    (LINK_ACTIVITY_TIMEOUT_MILLISECONDS / LINK_ACTIVITY_CHECK_TIMEOUT_MILLISECONDS)

/******************************/
/*  LINK MESSAGE VAILD FLAGS  */
/******************************/
#define LNK_UART_START_RESP_VALID        0x00
#define LNK_UART_ERR_RESP_VALID          0x01
#define LNK_UART_KEEP_ALIVE_RESP_VALID   0x02
#define LNK_UART_STATS_RESP_VALID        0x03
#define LNK_UART_LINK_LOSS_RESP_VALID    0x04

/******************************/
/*  LINK MESSAGE PARAMETERS   */
/******************************/
/* bit mask that indicates which SXM link layer message was
received */
static byte link_msg_valid = 0;

/* the received SXM link start response status code */
static byte link_resp = (byte) ~LNK_STATUSCODE_SUCCESS;

/* the received SXM link error message payload */
static byte link_err[LNK_UART_ERR_RESP_PAYLOAD_NUM];

/* the received SXM link statistics message payload */
static byte link_stat[LNK_UART_STATS_RESP_PAYLOAD_NUM];

/*************************/
/* DIAGNOSTIC PARAMETERS */
/*************************/
SXMLinkExtendedStats ext_stat = {0};

/* Link mill thread */
static SXMThread_t tp;
static const SXMThreadAttrs_t tp_attrs = {
    LNK_MILL_THREAD_NAME, SXM_LINK_THREAD_STACK_SIZE, 0U
};
static int tp_started = 0;
/* Link mill queue */
static MSG_QUEUE_STRUCT mq;
static SXMMutex_t qmutex = SXM_PAL_MUTEX_INITIALIZER;

/* Link start semaphore */
static SXMSem_t* sem_start = NULL;
/* Link stats semaphore */
static SXMSem_t* sem_stats = NULL;
static SXMMutex_t smutex = SXM_PAL_MUTEX_INITIALIZER;

/* Link hardware reader thread */
static SXMThread_t tp_r;
static int tp_r_started = 0;
static int tp_r_active = 0;
static const SXMThreadAttrs_t tp_r_attrs = {
    LNK_MILL_READER_THREAD_NAME, SXM_LINK_THREAD_STACK_SIZE, 0U
};

void sxm_link_mill_start(SXMSem_t *init_var) 
{
    sxm_queue_put(&mq, (void *)&init_var, LNK_START_CODE, sizeof(init_var), MSG_PRIO_NORMAL);
}

void sxm_link_mill_stop(void) 
{
    sxm_queue_put(&mq, NULL, LNK_STOP_CODE, 0, MSG_PRIO_NORMAL);
}

int sxm_link_mill_set_baud_rate(int value) 
{
    return sxm_queue_put(&mq, &value, LNK_BAUD_RATE_CODE, sizeof(value), MSG_PRIO_NORMAL);
}

int sxm_link_mill_link_activity_timer_enable(int isActive) 
{
    return sxm_queue_put(&mq, &isActive, LNK_ACTIVITY_TMR_ENABLE_CODE, sizeof(isActive), MSG_PRIO_NORMAL);
}

static void sxm_link_mill_start_response(int value) 
{
    sxm_queue_put(&mq, &value, LNK_START_RESPONSE_CODE, sizeof(value), MSG_PRIO_NORMAL);
}

/*******************************************************************************
*
* Function    :  sxm_link_get_baud_rate_value
*
* Description :  This returns the value for a given baud rate index  
*                
*
* Parameters  :  None
*         
*
* Returns     :  baud rate value which ranges from 57600bps to 921600bps.
*
*******************************************************************************/
static uint sxm_link_get_baud_rate_value(int baud_rate_index) 
{
    uint baud_rate_value; 

    /* What is the current baud rate selection ? */
   switch(baud_rate_index) {
        case SXM_LNK_BAUD_INDEX_115200:
                baud_rate_value = 115200;
                break;
        case SXM_LNK_BAUD_INDEX_230400:
                baud_rate_value = 230400;
                break;
        case SXM_LNK_BAUD_INDEX_460800:
                baud_rate_value = 460800;
                break;
        case SXM_LNK_BAUD_INDEX_921600:
                baud_rate_value = 921600;
                break;
        default:
                baud_rate_value = 57600;
                break;
        }

   return baud_rate_value;
}

/*******************************************************************************
*
* Function    :  sxm_link_radio_check
*
* Description :  This function calculates the check value for the link layer packet 
*                
*
* Parameters  : pkt_buffer         - a buffer that contains the link layer packet
*               pkt_len_minus_sync - the link packet layer length minus sync bytes
*         
*
* Returns     : check_value - the check value as specified in link layer spec section 2.1.6.    
*                
*
*******************************************************************************/

static ushort sxm_link_radio_check(byte *pkt_buffer, int pkt_len_minus_sync) 
{
     /* The buffer does not contain the initial de.c6 so we start res 
    with the checksum value for those 2 bytes */ 
    uint check_value = 0x85a5;

    /* calculate the checksum value as specified SXM link layer (section 2.1.6) */
    while (pkt_len_minus_sync--) {
        check_value += *pkt_buffer++;
        check_value += ((check_value & 0xff) << 8) + 0x100;
        check_value = (check_value ^ (check_value >> 16)) & 0xffff;
    }

    /* return the check value */
    return (ushort)check_value;
}

/*******************************************************************************
*
* Function    :  sxm_link_radio_link_command
*
* Description : This function process the link layer response message which are 
*               received from the SDAR module. An example, of link layer response 
*               is link start response, link keep alive response, or link stats response.
*                
*
* Parameters  : pkt_buffer      - a buffer that contains the link layer packet payload
*               pkt_payload_len - the link packet layer length
*         
*
* Returns     : None 
*                
*
*******************************************************************************/

static void sxm_link_radio_link_command(byte *pkt_buffer, unsigned int pkt_payload_len) 
{
    /* build the link message opcode */
    uint pkt_link_msg_opcode = ((uint)pkt_buffer[LNK_OPCODE_MSB_OFFSET] << 8) | (uint)pkt_buffer[LNK_OPCODE_LSB_OFFSET];

    /* Diagnostics -- keep track in the number of link layer packets received */
    ext_stat.link_count++;

    /******************************************/
    /* PROCESSING KEEP ALIVE MESSAGE          */
    /******************************************/     
    /* Is it link keep alive message ? */
    if  (LNK_UART_KEEP_ALIVE_OPCODE == pkt_link_msg_opcode){
        /* YES -- it is a link keep alive message */
        /* keep track of the number of keep alive for diagnostic purposes */
        ext_stat.keep_alive_count++;
    /******************************************/
    /* PROCESSING LINK START RESPONSE MESSAGE */
    /******************************************/     
    /* Is it link start response ? */ 
    } else if (LNK_UART_START_RESP_OPCODE == pkt_link_msg_opcode) {
        /* notify the link layer that a response was received from the SDAR
         * to a link start command  */

        DEBUG_LLI("LNK_UART_START_RESP_OPCODE");
        sxm_link_mill_start_response(pkt_buffer[LNK_UART_START_RESP_STATUS_OFFSET]);
    }
    /******************************/
    /*  LINK START ERROR MESSAGE  */
    /******************************/
    /* Is it sxm link error opcode ? */
    else if (LNK_UART_ERR_OPCODE == pkt_link_msg_opcode) {
        memcpy(link_err, pkt_buffer+LNK_UART_ERR_RESP_ERROR_CODE_OFFSET, 
            (pkt_payload_len > LNK_UART_ERR_RESP_PAYLOAD_NUM ? LNK_UART_ERR_RESP_PAYLOAD_NUM : pkt_payload_len));

        BITSET(link_msg_valid, LNK_UART_ERR_RESP_VALID);
        DEBUG_LLI("LNK_UART_ERR_OPCODE");
    }
    else if (LNK_UART_STATS_RESP_OPCODE == pkt_link_msg_opcode) {
        /* It is sxm link stats opcode */
        memcpy(link_stat, pkt_buffer+LNK_UART_STATS_RESP_NUMBYTESRX_OFFSET, 
               (pkt_payload_len > LNK_UART_STATS_RESP_PAYLOAD_NUM ? LNK_UART_STATS_RESP_PAYLOAD_NUM : pkt_payload_len));

        BITSET(link_msg_valid,LNK_UART_STATS_RESP_VALID);

        sxm_mutex_lock(&smutex);
        if (NULL != sem_stats) {
            sxm_sem_post(sem_stats);
            sem_stats = NULL;
        }
        sxm_mutex_unlock(&smutex);
    }
    /******************************************/
    /* PROCESSING OTHER LINK MESSAGE          */
    /******************************************/         
    /* processing  link layer message is also done outside
      the radio driver and the link layer message is passed to the 
      client for processing */
    /* currently the only other link message is a UARTLinkStatsResp */
    sxm_link_io_pass_up(RAD_LINK_LAYER_DMI_MARKER, pkt_buffer, pkt_payload_len);
}

/*******************************************************************************
*
* Function    :  sxm_link_link_establish_status
*
* Description : This function returns whether SXI link is established 
*
*
* Parameters  : None 
*
*
* Returns       rc -        SXM_E_OK = function completed successfully.
*                           SXM_E_STATE = Service is not running.
*                           SXM_E_LINK_ESTABLISHED = SXM link was established.
*                           SXM_E_LINK_LOSS = SXM link was loss.
*                           SXM_E_LINK_PENDING = SXM link pending.
*
*******************************************************************************/

int sxm_link_link_establish_status(void)
{
    /* link is not established. Waiting for link establishment */
    int rc = SXM_E_LINK_PENDING;

    /* Was the link start response received and the link start status was set to SUCCESS ? */
    /* Was a keepalive received ? */
    if(((ISBITSET(link_msg_valid, LNK_UART_START_RESP_VALID)) && (link_resp == LNK_STATUSCODE_SUCCESS)) || (ext_stat.keep_alive_count > 1))
        /* link is established */
        rc = SXM_E_LINK_ESTABLISHED;
    else if (ISBITSET(link_msg_valid, LNK_UART_LINK_LOSS_RESP_VALID))
        rc = SXM_E_LINK_LOSS;

    return rc; 

}

/*******************************************************************************
*
* Function    :  sxm_link_mill_handle_data
*
* Description :  This function collects the data from SDAR module and re-assembly
*                the link layer packet. This function is called from the UART
*                receiver which is feeding it all recieved at a time.
*
*
* Parameters  : rx_data - received data bytes from SDAR module. This data is
*               collected by the UART receiver.
*               data_size - size recieved data
*
*
* Returns     : number of byte which need recieve bedore continue processing
*
*
*******************************************************************************/
int sxm_link_mill_handle_data(byte** rx_data, uint data_size) {
    while (1) {
        UINT32 pkt_payload_len = 0;
        UINT32 pkt_size = 0;
        UINT8 link_pkt_payload_type;
        UINT16 chk;
        byte* link_pkt_assembly_buffer;
        if (data_size == 0) {
            return 0;
        }

        //Is current byte first sync byte?
        if (**rx_data != LNK_SYNC_MSB) {            
            byte* find = memchr(*rx_data, LNK_SYNC_MSB, data_size); //Find in buffer first sync byte
            if (find == NULL) {
                //Buffer isn't contain sync byte - all data is corrupt
                ext_stat.drop_bytes += data_size;
                return 0;
            }
            else {
                //Skip some bytes to sync byte
                ext_stat.drop_bytes = ext_stat.drop_bytes + (uint)(find - *rx_data);
                data_size = data_size - (uint)(find - *rx_data);
                *rx_data = find;
            }
        }
        //Was all header bytes receive?
        if (data_size < LNK_PACKET_HDR_NUM) {
            return LNK_PACKET_HDR_NUM - (int)data_size;
        }
        //Find second sync byte
        if ((*rx_data)[LNK_SYNC_LSB_OFFSET] != LNK_SYNC_LSB) {
            *rx_data = *rx_data + 1;
            data_size--;
            ext_stat.drop_bytes++;
            continue;
        }
        link_pkt_payload_type = (*rx_data)[LNK_PAYLOAD_TYPE_OFFSET];
        //Is payload type correct?
        if (link_pkt_payload_type > SXI_AUDIO_MSG_PAYLOAD_TYPE) {
            ext_stat.type_error++;
            *rx_data = *rx_data + 1;
            data_size--;
            ext_stat.drop_bytes++;
            continue;
        }
        pkt_payload_len = ((uint)(*rx_data)[LNK_PAYLOAD_NUM_MSB_OFFSET] << 8) |
            (uint)(*rx_data)[LNK_PAYLOAD_NUM_LSB_OFFSET];
        //Is payload size correct?
        if (pkt_payload_len > LNK_PACKET_PAYLOAD_MAX_NUM) {
            ext_stat.len_error++;
            *rx_data = *rx_data + 1;
            data_size--;
            ext_stat.drop_bytes++;
            continue;
        }
        pkt_size = pkt_payload_len + LNK_PACKET_CHKSUM_NUM + LNK_PACKET_HDR_NUM - LNK_PACKET_SYNC_NUM;
        //Was all payload bytes receive?
        if (data_size - LNK_PACKET_SYNC_NUM < pkt_size) {
            return (int)pkt_size - (int)data_size + LNK_PACKET_SYNC_NUM;
        }
        link_pkt_assembly_buffer = *rx_data + LNK_PACKET_SYNC_NUM;
        chk = sxm_link_radio_check(link_pkt_assembly_buffer, (int)pkt_size - LNK_PACKET_CHKSUM_NUM);
        //Is checksumm correct?
        if (((byte)(chk >> 8) != link_pkt_assembly_buffer[pkt_size - LNK_PACKET_CHKSUM_NUM]) ||
            ((byte)(chk & 0x00FF) != link_pkt_assembly_buffer[pkt_size - LNK_PACKET_CHKSUM_NUM + 1])) {
            /* CHECKSUM ERROR -- No MATCH -- corruption detected in the received layer packet */
            LNK_CONSOLE("CHECKSUM ERROR -- No MATCH -- corruption detected in the received layer packet.");
            LNK_CONSOLE_DUMP(link_pkt_assembly_buffer, pkt_size);
            ext_stat.chksum_error++;
            (*rx_data)++;
            data_size--;
            ext_stat.drop_bytes++;
            continue;
        }
        if (link_pkt_assembly_buffer[LNK_SEQ_NUM_RX_INDEX] != link_pkt_rx_seq_num) {
            /* NO --  it is not the expected sequence number --
            lets record the correct sequence number -- NOT FATAL ERROR */
            LNK_CONSOLE("SEQ NUM ERROR -- unexpected sequence number detected: expected: %d, actual: %d", link_pkt_rx_seq_num, link_pkt_assembly_buffer[LNK_SEQ_NUM_RX_INDEX]);
            ext_stat.seq_error++;
            link_pkt_rx_seq_num = link_pkt_assembly_buffer[LNK_SEQ_NUM_RX_INDEX];
        }

        /**************************/
        /* LINK MSG PROCESSING    */
        /**************************/
        /* Is it a link layer message like start response ? */
        if (link_pkt_payload_type == LNK_MSG_PAYLOAD_TYPE)
            /* YES -- process the link layer messages */
            sxm_link_radio_link_command(link_pkt_assembly_buffer + LNK_PAYLOAD_DATA0_INDEX, (unsigned int)pkt_payload_len);

        /**************************/
        /* SXI MSG PROCESSING     */
        /**************************/
        /* Is it SXI layer message ? */
        else if (link_pkt_payload_type == SXI_CONTROL_PAYLOAD_TYPE) {

            /* DIAGNOSTIC -- keep track in how many SXI messages have been received */
            ext_stat.sxi_count++;

            /* transfer the SXI messages up to the SXI client for processing */
            /* skip over the link packet header
            (remember the synchronization bytes were not added to assembly buffer) */
            sxm_link_io_pass_up(RAD_SXI_LAYER_DMI_MARKER, link_pkt_assembly_buffer + LNK_PAYLOAD_DATA0_INDEX, (unsigned int)pkt_payload_len);
        }

        /**************************/
        /* DATA MSG PROCESSING    */
        /**************************/
        /* Is it data layer message ? */
        else if (link_pkt_payload_type == SXI_DATA_MSG_PAYLOAD_TYPE) {

            /* peek into the data message and get the DMI */
            int dmi = ((int)link_pkt_assembly_buffer[LNK_PAYLOAD_DATA4_INDEX] << 8) | (int)link_pkt_assembly_buffer[LNK_PAYLOAD_DATA5_INDEX];

            /* DIAGNOSTIC -- keep track in how many DATA packets have been received */
            ext_stat.data_count++;

            /* transfer the data layer message up to the data client for processing */
            sxm_link_io_pass_up(dmi, link_pkt_assembly_buffer + LNK_PAYLOAD_DATA0_INDEX, (unsigned int)pkt_payload_len);
        }

        /* next sequence number */
        link_pkt_rx_seq_num++;

        /********************************************/
        /* STEP 5: WAIT FOR NEXT LINK PACKET        */
        /********************************************/
        /* initialize the byte count to decode the next link package from
        the SDAR module */
        link_pkt_activity_count++;
        data_size -= pkt_size + LNK_PACKET_SYNC_NUM;
        *rx_data += pkt_size + LNK_PACKET_SYNC_NUM;
    }
}


/*******************************************************************************
*
* Function    :  sxm_link_mill_build_packet
*
* Description :  This function builds a link SXI control or audio packet message. The 
*                function will encapsulate the SXI message with the link packet 
*                header at the front end and add the checksum at the tail end.
*                This function expects the calling routine provided spaces at the
*                front end of the buffer to add the link header. In other words, 
*                the SXI payload was stored X bytes from the top of the buffer. 
*                where X is the size of the link layer header. 
*                
*
* Parameters  : link_pkt_payload_type - payload type
*               link_pkt_build_buffer - the buffer to build the link control packet.
*                  link control packet contains the SXI message to the SDAR module. 
*
*               link_pkt_payload_len - the size of the link packet payload which is really
*                  the size of the SXI message. 
*         
*
* Returns     : None 
*                
*
*******************************************************************************/

void sxm_link_mill_build_packet(byte payloadType, byte *pBuildBuffer, int payloadLen)
{
    /* temp place to hold the checksum value */
    ushort chk;

    /********************************************/
    /* STEP 1: BUILD LINK LAYER PACKET HEADER   */
    /********************************************/
    /* link layer packet synchronization header */
    pBuildBuffer[LNK_SYNC_MSB_OFFSET] = LNK_SYNC_MSB;
    pBuildBuffer[LNK_SYNC_LSB_OFFSET] = LNK_SYNC_LSB;

    /* link layer packet sequence number */
    pBuildBuffer[LNK_SEQ_NUM_OFFSET] = ++link_pkt_tx_seq_num;

    /* link layer packet payload type */
    /* the packet is SXM control payload (SXI layer) */
    pBuildBuffer[LNK_PAYLOAD_TYPE_OFFSET] = payloadType;

    /* link layer packet length or size */
    pBuildBuffer[LNK_PAYLOAD_NUM_MSB_OFFSET] = (byte)((payloadLen >> 8) & 0xFF);
    pBuildBuffer[LNK_PAYLOAD_NUM_LSB_OFFSET] = (byte)(payloadLen & 0xFF);

    /********************************************/
    /* STEP 2: BUILD LINK LAYER PACKET PAYLOAD  */
    /********************************************/   
    /* link packet payload has been already been placed in the correct location before 
    calling this function. No additional processing needed */

    /********************************************/
    /* STEP 3: BUILD LINK LAYER PACKET CHECKSUM */
    /********************************************/   
    /* calculate the checksum with the synchronization header */
    /* since the checksum function assumes the synchronization field 
    is always present, it already start with a pre-calculation of it. 
    so lets skip over the synchronization field */ 
    chk = sxm_link_radio_check(pBuildBuffer + LNK_PACKET_SYNC_NUM,
          (LNK_PACKET_HDR_NUM + payloadLen - LNK_PACKET_SYNC_NUM));

    pBuildBuffer[payloadLen + LNK_PACKET_HDR_NUM] = (byte)(chk >> 8);
    pBuildBuffer[payloadLen + LNK_PACKET_HDR_NUM + 1] = (byte)(chk & 0x00FF);

    /*******************************************/
    /* STEP 4: TRANSMIT LINK LAYER PACKET (?)  */
    /*******************************************/ 
    /* Transmission of the data packet is done by the calling function */
}

/*******************************************************************************
*
* Function    :  sxm_link_mill_link_init
*
* Description :  This function initilaizes the SXI link. 
*
* Parameters  :  init_var - pointer to semaphore to be fired when the link is 
*                           established
*
* Returns     :  None 
*                
*
*******************************************************************************/

static void sxm_link_mill_link_init(void) 
{
    /* initialize the sequence numbers */
    link_pkt_tx_seq_num = LNK_SEQ_NUM_INIT;
    link_pkt_rx_seq_num = LNK_SEQ_NUM_INIT;
}

/*******************************************************************************
*
* Function    :  sxm_link_tx_link_start
*
* Description :  This function build a link start message and transmitted to the 
*                SDAR module. After reset, the SDAR module is waiting for the host
*                to send a link start message so a link can be established. 
*                
*
* Parameters  :  None
*         
*
* Returns     :  None  
*                
*
*******************************************************************************/

static void sxm_link_tx_link_start(void)
{
    /* temp buffer to store the link packet header, link packet payload which 
    in this case is a link start message, and link packet checksum */
    byte link_pkt_build_buffer[LNK_PACKET_NUM + LNK_UART_START_CMD_NUM];

    /* temp place to hold the checksum value */
    ushort chk;
    
    /********************************************/
    /* STEP 1: BUILD LINK LAYER PACKET HEADER   */
    /********************************************/    
    /* link layer packet synchronization header */
    link_pkt_build_buffer[LNK_SYNC_MSB_OFFSET] = LNK_SYNC_MSB;
    link_pkt_build_buffer[LNK_SYNC_LSB_OFFSET] = LNK_SYNC_LSB;

    /* link layer packet sequence number */
    /* since this is the first link packet to establish communication, 
    sequence number is initialized to zero */
    link_pkt_tx_seq_num = LNK_SEQ_NUM_INIT;   
    link_pkt_build_buffer[LNK_SEQ_NUM_OFFSET] = link_pkt_tx_seq_num;
  
    /* link layer packet payload type */
    /* the packet is SXM link payload */
    link_pkt_build_buffer[LNK_PAYLOAD_TYPE_OFFSET] = LNK_MSG_PAYLOAD_TYPE;

    /* link layer packet length or size */
    /* the link layer message is a link start message with a fixed size */
    link_pkt_build_buffer[LNK_PAYLOAD_NUM_MSB_OFFSET] = (LNK_UART_START_CMD_PAYLOAD_NUM>>8);
    link_pkt_build_buffer[LNK_PAYLOAD_NUM_LSB_OFFSET] = (LNK_UART_START_CMD_PAYLOAD_NUM & 0x00FF);

    /********************************************/
    /* STEP 2: BUILD LINK LAYER PACKET PAYLOAD  */
    /********************************************/   
    /* link layer packet payload */
    /* sending the link start message to the SDAR which gets the link established.
    The link is established at the default baud rate of 57.6K. But after receiving 
    a link start response from the module, a switch to new higher baud rate is done */    
    /* first data field in the link start message is the link start opcode */
    link_pkt_build_buffer[LNK_PAYLOAD_DATA_OFFSET0] = (LNK_UART_START_CMD_OPCODE>>8);
    link_pkt_build_buffer[LNK_PAYLOAD_DATA_OFFSET1] = (LNK_UART_START_CMD_OPCODE & 0x00FF);

    /* second data field in the link start message is the new requested baud rate */ 
    link_pkt_build_buffer[LNK_PAYLOAD_DATA_OFFSET2] = (byte)link_baud_rate_index;

    /* third data field in the link start message is reserved */
    link_pkt_build_buffer[LNK_PAYLOAD_DATA_OFFSET3] = 0;

    /********************************************/
    /* STEP 3: BUILD LINK LAYER PACKET CHECKSUM */
    /********************************************/   
    /* calculate the checksum with the synchronization header */
    /* since the checksum function assumes the synchronization field 
    is always present, it already start with a pre-calculation of it. 
    so lets skip over the synchronization field */
    chk = sxm_link_radio_check(link_pkt_build_buffer + LNK_PACKET_SYNC_NUM,
        (LNK_PACKET_HDR_NUM+LNK_UART_START_CMD_NUM-LNK_PACKET_SYNC_NUM));

    /* add the checksum at the tail end of the link packet */
    link_pkt_build_buffer[LNK_PAYLOAD_DATA_OFFSET4] = (byte)(chk >> 8);
    link_pkt_build_buffer[LNK_PAYLOAD_DATA_OFFSET5] = (byte)(chk & 0x00FF);

    /*******************************************/
    /* STEP 4: TRANSMIT LINK LAYER PACKET      */
    /*******************************************/
    /* transmit the link start message to the SDAR module */
    sxm_hal_hw_tx(link_pkt_build_buffer, (LNK_PACKET_NUM + LNK_UART_START_CMD_NUM));
}

/*******************************************************************************
*
* Function    :  sxm_link_mill_link_stats
*
* Description :  This function requests statistics from the SDAR module. The 
*                link stats message is used in debugging and not normal operation.  
*
* Parameters  :
*          1  :  stat_var = pointer to the semaphore that will be posted on the
*                           statistics arrival
*
* Returns     :  None
*
*
*******************************************************************************/

void sxm_link_mill_link_stats(SXMSem_t *stat_var) 
{
    /* temp buffer to store the link packet header, link packet payload which 
    in this case is a link stats message, and link packet checksum */
    byte link_pkt_build_buffer[LNK_PACKET_NUM + LNK_STATS_CMD_NUM];

    /* temp place to hold the checksum value */
    ushort chk;

    /* Hold the semaphore to signal when statistics become available */
    sxm_mutex_lock(&smutex);
    sem_stats = stat_var;
    sxm_mutex_unlock(&smutex);

    /********************************************/
    /* STEP 1: BUILD LINK LAYER PACKET HEADER   */
    /********************************************/    
    /* link layer packet synchronization header */
    link_pkt_build_buffer[LNK_SYNC_MSB_OFFSET] = LNK_SYNC_MSB;
    link_pkt_build_buffer[LNK_SYNC_LSB_OFFSET] = LNK_SYNC_LSB;

    /* link layer packet sequence number */
    link_pkt_build_buffer[LNK_SEQ_NUM_OFFSET] = ++link_pkt_tx_seq_num;

    /* link layer packet payload type */
    /* the packet is SXM link payload */
    link_pkt_build_buffer[LNK_PAYLOAD_TYPE_OFFSET] = LNK_MSG_PAYLOAD_TYPE;

   
      /* link layer packet length or size */
    /* the link layer message is a link stats message with a fixed size */
    link_pkt_build_buffer[LNK_PAYLOAD_NUM_MSB_OFFSET] = (LNK_STATS_CMD_NUM>>8);
    link_pkt_build_buffer[LNK_PAYLOAD_NUM_LSB_OFFSET] = (LNK_STATS_CMD_NUM & 0x00FF);
   
    /********************************************/
    /* STEP 2: BUILD LINK LAYER PACKET PAYLOAD  */
    /********************************************/   
    /* link layer packet payload */
    /* The Link Statistics Command message is sent by the Host to the Module to
    request the statistics that have been maintained by the Modules Link Layer. */ 
    link_pkt_build_buffer[LNK_PAYLOAD_DATA_OFFSET0] = (LNK_UART_STATS_CMD_OPCODE>>8);
    link_pkt_build_buffer[LNK_PAYLOAD_DATA_OFFSET1] = (LNK_UART_STATS_CMD_OPCODE & 0x00FF);

    /* ResetStats - When this field is set to 0x01, the Module will clear all the
    statistics that it has collected after having sent the data for the request.
    All other values will result in the statistics not being reset. */
    link_pkt_build_buffer[LNK_PAYLOAD_DATA_OFFSET2] = 0;

    /********************************************/
    /* STEP 3: BUILD LINK LAYER PACKET CHECKSUM */
    /********************************************/   
    /* calculate the checksum with the synchronization header */
    /* since the checksum function assumes the synchronization field 
    is always present, it already start with a pre-calculation of it. 
    so lets skip over the synchronization field */
    chk = sxm_link_radio_check(link_pkt_build_buffer + LNK_PACKET_SYNC_NUM,
        (LNK_PACKET_HDR_NUM+LNK_STATS_CMD_NUM-LNK_PACKET_SYNC_NUM));

    /* add the checksum at the tail end of the link packet */
    link_pkt_build_buffer[LNK_PAYLOAD_DATA_OFFSET3] = (byte)(chk >> 8);
    link_pkt_build_buffer[LNK_PAYLOAD_DATA_OFFSET4] = (byte)(chk & 0x00FF);

    /*******************************************/
    /* STEP 4: TRANSMIT LINK LAYER PACKET      */
    /*******************************************/   
    /* transmit the link stats message to the SDAR module */
     sxm_hal_hw_tx(link_pkt_build_buffer, (LNK_PACKET_NUM+LNK_STATS_CMD_NUM));
}

/*******************************************************************************
*
* Function    :  sxm_link_mill_link_stats_cancel
*
* Description :  This function cancels link statistics request.
*
* Parameters  :  None
*
*
* Returns     :  None
*
*
*******************************************************************************/
void sxm_link_mill_link_stats_cancel(void)
{
    sxm_mutex_lock(&smutex);

    sem_stats = NULL;

    sxm_mutex_unlock(&smutex);
}

/*******************************************************************************
*
* Function    : sxm_link_timer_signal_handler
*
* Description : The timer signal handler
*
* Parameters  :
*          1  :  pVal  = contains timer type to process
*
* Returns     :  none
*
*******************************************************************************/
static void sxm_link_timer_signal_handler(void *pVal)
{
    size_t type = (size_t)pVal;

    switch(type) {
        case LNK_SETUP_TMR_CODE:
        case LNK_START_TMR_CODE:
        case LNK_ACTIVITY_TMR_CODE:
            break;
        default:
            WARN_LLI("Unknown timer code: %u", (uint)type);
            return;
    }

    sxm_queue_put(&mq, NULL, (uint)type, 0, MSG_PRIO_NORMAL);
}

/*******************************************************************************
*
* Function    :  sxm_link_mill_create_timer
*
* Description :  This function creates the timer needed to implement the SXM link
*                layer as specified in SX-9845-0098
*
* Parameters  :  None
*
*
* Returns     :  None
*
*
*******************************************************************************/
static int sxm_link_mill_create_timer(void) 
{
    int res = SXM_E_RESOURCE;

    switch (0){ default: {
        BOOL rc;
        rc = sxm_timers_create_timer_ms(LINK_START_TIMER_TIMEOUT, 
            &link_start_timer_handle, ONESHOT, &sxm_link_timer_signal_handler,
            (void*)LNK_START_TMR_CODE);
        if ((rc != TRUE) || (link_start_timer_handle == INVALID_TIMER_HANDLE)) {
            ERROR_LLI("Failed to create link layer start timer");
            break;
        }

        rc = sxm_timers_create_timer(LINK_SETUP_TIMER_TIMEOUT, 
            &link_setup_timer_handle, ONESHOT, &sxm_link_timer_signal_handler,
            (void*)LNK_SETUP_TMR_CODE);
        if ((rc != TRUE)  || (link_setup_timer_handle == INVALID_TIMER_HANDLE)) {
            ERROR_LLI("Failed to create link layer setup timer");
            break;
        }

        rc = sxm_timers_create_timer_ms(LINK_ACTIVITY_CHECK_TIMEOUT_MILLISECONDS, 
            &link_activity_timer_handle, ONESHOT, &sxm_link_timer_signal_handler,
            (void*)LNK_ACTIVITY_TMR_CODE);
        if ((rc != TRUE)  || (link_activity_timer_handle == INVALID_TIMER_HANDLE)) {
            ERROR_LLI("Failed to create link layer activity timer");
            break;
        }

        res = SXM_E_OK;
    }}

    if (res != SXM_E_OK) {
        /* cleanup */
        if (link_start_timer_handle != INVALID_TIMER_HANDLE) {
            (void)sxm_timers_delete_timer(link_start_timer_handle);
            link_start_timer_handle = INVALID_TIMER_HANDLE;
        }

        if (link_setup_timer_handle != INVALID_TIMER_HANDLE) {
            (void)sxm_timers_delete_timer(link_setup_timer_handle);
            link_setup_timer_handle = INVALID_TIMER_HANDLE;
        }

        if (link_activity_timer_handle != INVALID_TIMER_HANDLE) {
            (void)sxm_timers_delete_timer(link_activity_timer_handle);
            link_activity_timer_handle = INVALID_TIMER_HANDLE;
        }
    }

    return res;
}

/*******************************************************************************
*
* Function    :  sxm_link_mill_process_baud_rate
*
* Description :  This function range check the baud rate index and saves it
*                for later link establishment.
*
* Parameters  :
*          1  :  baud_rate_index  = a baud rate index.
*
*
* Returns     :  None
*
*
*******************************************************************************/

static void sxm_link_mill_process_baud_rate(int baud_rate_index)
{
   /* SAFETY CHECK -  Is it the link in the NULL state ? */
    if (link_state == LNK_NULL_ST)
    {
        /* SAFETY CHECK -- Is the byte rate index within the legal rate ? */
        if (baud_rate_index < SXM_LNK_BAUD_MAX_INDEX)
            /* YES -- baud rate is within the legal rate */
            link_baud_rate_index = baud_rate_index;
        else
            /* illegal value, use the default */
            link_baud_rate_index = SXM_LNK_BAUD_INDEX_DEFAULT;
    }
    else {
        /* baud rate change can only happen in NULL state */
        ERROR_LLI("Received a Baud Rate Change, but not in NULL state");
    }
}

/*******************************************************************************
*
* Function    :  sxm_qdriver_mill_process_start_request
*
* Description :  This function starts the establishment of the SDAR link
*
*
* Parameters  :  None
*
*
* Returns     :  None
*
*
*******************************************************************************/

static void sxm_link_mill_process_start_request(SXMSem_t *init_var)
{
    /* SAFETY CHECK -  Is it the link in the NULL state ? */
    if(link_state == LNK_NULL_ST)
    {
        BOOL res;
        /* YES -- since it is NULL, can establish SDAR link */
        /********************************************/
        /* STEP 1: INITIALIZE SEMAPHORE             */
        /********************************************/
        if (NULL != init_var)
        {
            sem_start = init_var;
        }

        /********************************************/
        /* STEP 2: CONFIG GPIO PIN TO POWER UP      */
        /********************************************/
        sxm_hal_hw_powerup();

        /********************************************/
        /* STEP 4: INITIALIZE LINK LAYER TO DEFAULT */
        /********************************************/
        sxm_link_mill_link_init();

        /********************************************/
        /* STEP 5: INITIALIZE UART TO DEFAULT       */
        /********************************************/
        sxm_hal_hw_change_baud_rate(57600);

        /********************************************/
        /* STEP 6: TRANSMIT THE LINK START          */
        /********************************************/
        sxm_link_tx_link_start();

        /********************************************/
        /* STEP 7: START SETUP AND START TIMERS     */
        /********************************************/
        res = sxm_timers_start_timer(link_setup_timer_handle);
        if (res != TRUE) {
            ERROR_LLI("Failed to start setup timer.");
        }

        res = sxm_timers_start_timer(link_start_timer_handle);
        if (res != TRUE) {
            ERROR_LLI("Failed to start start timer.");
        }

        /* now in waiting for SXM SDAR to response */
        link_state = LNK_RESPONSE_WAIT_ST;
    }
    else {
        /* error not in NULL state */
        ERROR_LLI("Received a Link Start, but not in NULL state");
    }

    return;
}

/*******************************************************************************
*
* Function    :  sxm_link_mill_process_start_response
*
* Description :  This function process the link start response which was received
*                from the module.
*
* Parameters  :
*          1  :  StatusCode  = status code
*
*
* Returns     :  None
*
*
*******************************************************************************/

static void sxm_link_mill_process_start_response(int StatusCode)
{
    /* SAFETY CHECK -  Is it the link in the wait response from SDAR state ? */
    if(link_state == LNK_RESPONSE_WAIT_ST)
    {
        link_resp = (byte)StatusCode;

        BITSET(link_msg_valid, LNK_UART_START_RESP_VALID);

        /* YES -- Is the link successfully established ? */
        if(StatusCode == LNK_UART_START_RESP_SUCCESSFUL) {

            BOOL res;

            /* YES -- link successfully established */
            /* stop the setup and start timers */
            (void)sxm_timers_stop_timer(link_start_timer_handle);
            (void)sxm_timers_stop_timer(link_setup_timer_handle);

            /* reconfiguration of the UART to use DMA and new baud rate */
            sxm_hal_hw_change_baud_rate(sxm_link_get_baud_rate_value(link_baud_rate_index));

            /* the SX-9845-0098 SXI UART specification requires a delay of 
            at least 20ms before using sxm link to transmit SXI commands 
            for safety lets wait add an extra 20ms for a total 40ms */
            sxm_usleep(TRANSMIT_SXI_COMMANDS_DELAY * SXM_MICROSEC_PER_MILLISEC);

            /* start link layer monitor activity timer,
             * checks the status of the link layer
            */
            link_pkt_activity_count = 0;
            link_pkt_no_activity_count = 0;
            res = sxm_timers_start_timer(link_activity_timer_handle);
            if (res != TRUE) {
                ERROR_LLI("Failed to start activity timer.");
            }

            /* inform the resource manager Radio driver
            that a link is established */
            sxm_link_io_link_established();

            /* initialize the setup counter and process the retry */
            link_setup_retry_count = 0;

            /* now in the link established state */
            link_state = LNK_ESTABLISH_ST;
        } else {
            /* response from the SDAR indicates failure,
               the start timer and setup timer will take care of the
               retries */
            WARN_LLI("Received a Link Response, but Status Code is set to FAILURE");
        }

        if (NULL != sem_start)
        {
            sxm_sem_post(sem_start);
            sem_start = NULL;
        }
    } else {
        /* error not in waiting for response state */
        ERROR_LLI("Received a Link Start, but not in Wait Response state");
    }

    return;
}

/*******************************************************************************
*
* Function    :  sxm_link_mill_process_stop
*
* Description :  This function stops or powers down the SDAR
*
*
* Parameters  :  None
*
*
* Returns     :  None
*
*
*******************************************************************************/

static void sxm_link_mill_process_stop(void)
{
    /********************************************/
    /* STEP 1: SAFETY PRECAUTION STOP ALL TIMERS*/
    /********************************************/
    (void)sxm_timers_stop_timer(link_start_timer_handle);
    (void)sxm_timers_stop_timer(link_setup_timer_handle);
    (void)sxm_timers_stop_timer(link_activity_timer_handle);

    /********************************************/
    /* STEP 2: CONFIG GPIO PIN TO POWER DOWN    */
    /********************************************/
    sxm_hal_hw_powerdown();

    /********************************************/
    /* STEP 3: INITIALIZE LINK LAYER TO DEFAULT */
    /********************************************/
    sxm_link_mill_link_init();

    /********************************************/
    /* STEP 4: BACK TO NULL STATE               */
    /********************************************/
    link_state = LNK_NULL_ST;
}

/*******************************************************************************
*
* Function    :  sxm_link_mill_process_reset
*
* Description :  This function resets the SDAR link
*
*
* Parameters  :  None
*
*
* Returns     :  None
*
*
*******************************************************************************/

static void sxm_link_mill_process_reset(void)
{
    /* reset the SDAR */
    /********************************************/
    /* STEP 1: STOP THE CURRENT LINK            */
    /********************************************/
    sxm_link_mill_process_stop();

    /* Based on SX-9840-0017 (version 01) section 7.6 note 6,
       there should be at least 1000 msec delay between module shutdown
       and following power up. */

    sxm_usleep(LINK_RESET_TIMEOUT * SXM_MICROSEC_PER_MILLISEC);

    /********************************************/
    /* STEP 2: TRY TO RE-ESTABLISH THE LINK     */
    /********************************************/
    sxm_link_mill_process_start_request(NULL);
}


/*******************************************************************************
*
* Function    :  sxm_link_mill_process_link_loss
*
* Description :  This function process a loss of the link to the SXM Module
*
*
* Parameters  :  None
*
*
* Returns     :  None
*
*
*******************************************************************************/

static void sxm_link_mill_process_link_loss(void)
{
    byte buffer[LNK_MSG_MAX_NUM];
    memset(buffer, 0, sizeof(buffer));


    /* clean up the link layer */
    sxm_link_mill_process_stop();

    /* inform the higher link monitor layer of a link loss event */
    /* add the link loss opcode */
    buffer[0] = LNK_UART_LINK_LOSS_OPCODE >> 8;
    buffer[1] = LNK_UART_LINK_LOSS_OPCODE & 0x00FF;

    /* send the indication to the higher layer that the SXM link is loss*/
    sxm_link_io_pass_up(RAD_LINK_LAYER_DMI_MARKER, buffer, sizeof(buffer));
}

/*******************************************************************************
*
* Function    :  sxm_link_mill_process_start_timer
*
* Description :  This function process start link layer timer
*
*
* Parameters  :  None
*
*
* Returns     :  None
*
*
*******************************************************************************/

static void sxm_link_mill_process_start_timer(void)
{
    /* SAFETY CHECK -  Is it the link in the wait response from SDAR state ? */
    if(link_state == LNK_RESPONSE_WAIT_ST) {
    /* Since the start timer expired, host micro (us) did not receive
     * a link start response from SDAR, lets try to send another one
     */
        BOOL res;
        sxm_link_tx_link_start();
        res = sxm_timers_start_timer(link_start_timer_handle);
        if (res != TRUE) {
            ERROR_API("Failed to start start timer");
        }
    } else {
        /* error not in waiting for response state */
        ERROR_API("Received a Start Timer Expired, but not in Wait Response state");
    }

    return;
}

/*******************************************************************************
*
* Function    :  sxm_link_mill_process_setup_timer
*
* Description :  This function process setup link layer timer
*
*
* Parameters  :  None
*
*
* Returns     :  None
*
*
*******************************************************************************/

static void sxm_link_mill_process_setup_timer(void)
{
    /* SAFETY CHECK -  Is it the link in the wait response from SDAR state ? */
    if(link_state == LNK_RESPONSE_WAIT_ST)
    {
    /* Since the setup timer expired, host micro (us) did not receive
     * a link start response from SDAR */
     /* completed one more retry of trying to establish a link */
     link_setup_retry_count++;

     /* Is it possible to retry again ? */
        if(link_setup_retry_count < LNK_SETUP_RETRY_MAX_NUM) {
            /* reset the SDAR, retry again */
            sxm_link_mill_process_reset();

     /* NO retries remaining, lets put the link in stable state */
        } else {
            /* stop trying to establish the link, serious HW issue */
            sxm_link_mill_process_stop();

            /* initialize the setup counter and process the retry */
            link_setup_retry_count = 0;

            /* inform the client, the link is loss */
            sxm_link_mill_process_link_loss();

            /* clean up the link layer */
            sxm_link_io_link_loss();

            /* Let the waiting thread khow we have stopped */
            if (NULL != sem_start)
            {
                sxm_sem_post(sem_start);
                sem_start = NULL;
            }

            /* error not able to establish the link with SDAR after n retries */
            ERROR_LLI("Received a Setup Timer Expired, "
                      "no more retries to establish the link");
        }
    } else {
         /* error not in waiting for response state */
        ERROR_LLI("Received a Setup Timer Expired, "
                  "but not in Link Wait Response state");
    }
}


/*******************************************************************************
*
* Function    :  sxm_link_mill_process_activity_timer
*
* Description :  This function process activity link layer timer
*
*
* Parameters  :  None
*
*
* Returns     :  None
*
*
*******************************************************************************/

static void sxm_link_mill_process_activity_timer(void)
{
    /* SAFETY CHECK -  Is it the link in the established state ? */
    if(link_state == LNK_ESTABLISH_ST)
    {
        /* YES -- link in established state, Is there been any link layer
         * Activity in the last x seconds ?
         */
        if (link_pkt_activity_count) {
            /* YES, there was been link layer packet received in the last
             * x seconds, reset the activity count for the next check
            and restart the activity monitoring timer */
            BOOL res;
            link_pkt_activity_count = 0;
            link_pkt_no_activity_count = 0;

            /* Restart the check timer */
            res = sxm_timers_start_timer(link_activity_timer_handle);
            if (res != TRUE) {
                ERROR_LLI("Failed to start activity timer.");
            }
        }
        /* No activity during last check period. That's fine. Let's try to see how
         * many checks in row the qdriver already detected the loss of connection? */
        else if ((++link_pkt_no_activity_count) < LINK_ACTIVITY_MAX_ALLOWED_TIMEOUTS) {
            /* Restart the check timer since there are attempts to detect the loss */
            BOOL res = sxm_timers_start_timer(link_activity_timer_handle);
            if (res != TRUE) {
                ERROR_LLI("Failed to start activity timer.");
            }
        }
        /* NO LINK LAYER ACTIVITY IN LAST X SECONDS, link is loss */
        else {
            /* inform the client, the link is loss */
            sxm_link_mill_process_link_loss();

            /* clean up the link layer */
            sxm_link_io_link_loss();

            /* report the link was loss */
            ERROR_LLI("Link Loss, No link Packets received in last x seconds");
        }
        /* error not in link established state */
    }
    else {
        ERROR_LLI("Received an Activity Timer Expired,"
                  " but not in Link Established State");
    }

    return;
}

/*******************************************************************************
* Function    :  sxm_link_mill_reader_thread
*
* Description :  This function is the thread that implements reading data 
                 from hardware layer.
*
* Parameters  :  
*           1 : dummy
*
*
* Returns     :  None
*
*
*******************************************************************************/
static void sxm_link_mill_reader_thread(void * dummy) {
    int result = 0;
    byte *end_data_rx_buf = &rx_buffer[0];
    byte *start_data_rx_buf = &rx_buffer[0];
    int wait_size;
    UNUSED_VAR(dummy);

    memset(&rx_buffer[0], 0, LINK_READ_BUFFER_SIZE);

    wait_size = 0;
    while (tp_r_active) {

        result = sxm_hal_hw_select(SXM_MILLISEC_PER_SEC);

        if  (result != 1) {
            if ( 0 != result && tp_r_active ) {
                ERROR_LLI("Failed to select for reading from hardware layer");
                /* Set the 50ms timeout to wait before the another read attempt
                The timeout is reduced from 1s because it too long and does not give a chance 
                to receive the response to a command in time (4 attempts with 200ms delay). */
                sxm_usleep(LINK_READ_ATTEMPT_TIMEOUT * SXM_MICROSEC_PER_MILLISEC);
            }

            DEBUG_LLI("sxm_hal_hw_select result = %d", result);
            continue;
        }
        if (wait_size > 0) {
            result = sxm_hal_hw_rx(end_data_rx_buf, (uint)wait_size);
        }
        else {
            result = sxm_hal_hw_rx(end_data_rx_buf, LINK_READ_BUFFER_SIZE);
        }

        if (result <= 0) {
            if ( 0 == result ) {
#if !defined(WIN32)
                DEBUG_LLI("Zero bytes read, possibly other end has closed the pipe");
                sxm_usleep(LINK_READ_ATTEMPT_TIMEOUT * SXM_MICROSEC_PER_MILLISEC);
#endif
            } else {
                ERROR_LLI("Failed to read from port");
            }

            continue;
        }
        end_data_rx_buf += result;
        //Was all waiting bytes received
        if (result < wait_size) {
            wait_size -= result;
            continue;
        }
        wait_size = sxm_link_mill_handle_data(&start_data_rx_buf, (uint)(end_data_rx_buf - start_data_rx_buf)); // Parsing packet
        //Was all bytes processed or gotten error
        if (wait_size <= 0 || end_data_rx_buf == start_data_rx_buf) {
            end_data_rx_buf = start_data_rx_buf = &rx_buffer[0];
        }
        //Is empty tail less that expected number of bytes
        else if (end_data_rx_buf + wait_size > &rx_buffer[0] + ARRAY_SIZE(rx_buffer)) {
            //Move data to start of buffer
            uint size = (uint)(end_data_rx_buf - start_data_rx_buf);
            memcpy(&rx_buffer[0], start_data_rx_buf, size);
            start_data_rx_buf = &rx_buffer[0];
            end_data_rx_buf = &rx_buffer[0] + size;
        }        
    }

    return;
}

/*******************************************************************************
* Function    :  sxm_link_mill_thread
*
* Description :  This function is the thread that implements the SXM
*                link layer as specified in SX-9845-0098
*
* Parameters  :  
*           1 : dummy
*
*
* Returns     :  None
*
*
*******************************************************************************/

static void sxm_link_mill_thread(void *dummy) {
    int result = SXM_E_OK;
    SXMQueueMsg msg;

    UNUSED_VAR(dummy);

    /********************************************/
    /* INITIALIZE THE LINK LAYER STATE          */
    /********************************************/
    /* initialize the link state */
    link_state = LNK_NULL_ST;

    /* initialize the setup counter and process the retry */
    link_setup_retry_count = 0;

    /********************************************/
    /* CREATE HARDWARE READER THREAD            */
    /********************************************/
    tp_r_active = !0;

    result =
        sxm_result_from_pal_result(
            sxm_thread_create(&tp_r, &tp_r_attrs, &sxm_link_mill_reader_thread, NULL));
    if (SXM_E_OK != result) {
        ERROR_LLI("Failed to create the Link Layer Reader Thread");
        goto error;
    }
    tp_r_started = !0;

    /********************************************/
    /*  PROCESS EVENTS                          */
    /********************************************/
    while (TRUE) {
        result = sxm_queue_get(&mq, &msg, SXM_QUEUE_INFINITE_TIMEOUT);
        if (result == SXM_E_TIMEOUT) {
            continue;
        }
        else if (result != SXM_E_OK) {
            break;
        }
        else if (LNK_TERMINATE_CODE == msg.msgType) {
            sxm_queue_msg_release(&msg);
            break;
        }
        else {
            void *value = sxm_queue_msg_data(&msg);
            switch (msg.msgType) {
                /* Is it the baud rate command ? */
                case LNK_BAUD_RATE_CODE: {
                    if (value != NULL)
                        sxm_link_mill_process_baud_rate(*(int *)value);
                    break;
                }
                /* Is it the start command ? */
                case LNK_START_CODE: {
                    if (value != NULL)
                        sxm_link_mill_process_start_request(*(SXMSem_t **)value);
                    break;
                }
                /* Is it the link response command ? */
                case LNK_START_RESPONSE_CODE: {
                    if (value != NULL)
                        sxm_link_mill_process_start_response(*(int *)value);
                    break;
                }
                /* Is it the stop command ? */
                case LNK_STOP_CODE: {
                    /* initialize the setup counter and process the retry */
                    link_setup_retry_count = 0;
                    sxm_link_mill_process_stop();
                    break;
                }
                /* Is it the start timer ? */
                case LNK_START_TMR_CODE: {
                    sxm_link_mill_process_start_timer();
                    break;
                }
                /* Is it the setup timer ? */
                case LNK_SETUP_TMR_CODE: {
                    sxm_link_mill_process_setup_timer();
                    break;
                }
                /* Is it the activity timer ? */
                case LNK_ACTIVITY_TMR_CODE: {
                    sxm_link_mill_process_activity_timer();
                    break;
                }
                /* Is in the stop activity timer ? */
                case LNK_ACTIVITY_TMR_ENABLE_CODE: {
                    if (value != NULL) {
                        if (*(int *)value) {
                            BOOL res;
                            DEBUG_LLI("Start activity timer per request");
                            res = sxm_timers_start_timer(
                                link_activity_timer_handle);
                            if (res != TRUE) {
                                ERROR_LLI("Failed to start activity timer.");
                            }
                        }
                        else {
                            DEBUG_LLI("Stop activity timer per request");
                            (void)sxm_timers_stop_timer(
                                link_activity_timer_handle);
                        }
                    }
                    break;
                }
                default: {
                     /* error when receiving the pulse */
                    ERROR_LLI("Link Layer Received Unknown Event: %u",
                              msg.msgType);
                    break;
                }
            }
            sxm_queue_msg_release(&msg);
        }
    }

error:
    if (tp_r_started)
    {
        tp_r_active = 0;
        /* This is a special command to unblock the waiter
         * on select */
        sxm_hal_hw_tx(NULL, 0U);
        sxm_thread_join(tp_r);
        tp_r_started = 0;
    }

    sxm_hal_hw_term();

    return;
}

/*******************************************************************************
*
* Function    :  sxm_link_mill_hal_print_callback
*
* Description : This callback function prints debugging information from HAL.
*
*
* Parameters  : type -      debugging type
*               msg -       text message associated with debugging type
*
*
* Returns     : rc -        not used
*
*******************************************************************************/
void sxm_link_mill_hal_print_callback(int type, const char* msg)
{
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
            ERROR_LLI("Unknown SXM HAL PRINT TYPE: [%d]"
                      " with message text: %s", type, msg);
            break;
        }
    }
}

/*******************************************************************************
*
* Function    : sxm_link_mill_init
*
* Description : This function creates the main SXM link layer thread.
*
* Parameters  :  
*           1 : device_path = device to initialize
*
*
* Returns     : None
*
*
*******************************************************************************/
int sxm_link_mill_init(const char* device_path) {
    int result = SXM_E_OK;

    /***************************************/
    /*  LINK CONTROL PARAMETERS            */
    /***************************************/
    link_msg_valid = 0;
    link_resp = (byte) ~LNK_STATUSCODE_SUCCESS;
    memset(link_err, 0, LNK_UART_ERR_RESP_PAYLOAD_NUM);
    memset(link_stat, 0, LNK_UART_STATS_RESP_PAYLOAD_NUM);
    memset(&ext_stat, 0, sizeof(ext_stat));
    sem_start = NULL;
    sem_stats = NULL;

    /********************************************/
    /* CREATE THE LINK LAYER TIMERS     */
    /********************************************/
    result = sxm_link_mill_create_timer();
    if ( SXM_E_OK != result) {
        goto error;
    }

    result = sxm_hal_hw_init(device_path, sxm_link_mill_hal_print_callback);
    if ( SXM_HAL_EXIT_OK != result ) {
        result = SXM_E_PIPE;
        ERROR_LLI("HAL initialization failed");
        goto error;
    }

    result = sxm_queue_create(&mq, LNK_MSG_QUEUE_SIZE, &qmutex, SXM_QUEUE_RESERVE_LEGACY, LNK_MILL_QUEUE_NAME, &sxm_link_debug_level);
    if (SXM_E_OK != result) {
        ERROR_LLI("Failed to create the Link Layer Queue");
        goto error;
    }

    /* create the thread to handle the SXM SDAR link layer */
    result =
        sxm_result_from_pal_result(
            sxm_thread_create(&tp, &tp_attrs, &sxm_link_mill_thread, NULL));
    if (SXM_E_OK != result) {
        result = SXM_E_THREAD;
        ERROR_LLI("Failed to create the Link Layer Thread");
        sxm_queue_destroy(&mq);
        goto error;
    }

    tp_started = !0;

error:
    if (SXM_E_OK != result && SXM_E_PIPE != result) {
        sxm_hal_hw_term();
    }
    return result;
}

/*******************************************************************************
*
* Function    :  sxm_link_mill_term
*
* Description :  Terminates the machine independent link layer.
*
* Parameters  :  None
*
* Returns     :  None
*
*******************************************************************************/
void sxm_link_mill_term(void) 
{
    BOOL result;

    if (tp_started != 0)
    {
        sxm_queue_put(&mq, NULL, LNK_TERMINATE_CODE, 0, MSG_PRIO_NORMAL);
        sxm_thread_join(tp);
        tp_started = 0;
    }

    sxm_queue_destroy(&mq);

    result = sxm_timers_delete_timer(link_setup_timer_handle);
    if (result == FALSE) {
        ERROR_LLI("Failed to delete setup timer");
    }
    link_setup_timer_handle = INVALID_TIMER_HANDLE;

    result = sxm_timers_delete_timer(link_start_timer_handle);
    if (result == FALSE) {
        ERROR_LLI("Failed to delete start timer");
    }
    link_start_timer_handle = INVALID_TIMER_HANDLE;

    result = sxm_timers_delete_timer(link_activity_timer_handle);
    if (result == FALSE) {
        ERROR_LLI("Failed to delete activity timer");
    }
    link_activity_timer_handle = INVALID_TIMER_HANDLE;

    return;
}

/*******************************************************************************
*
* Function    :  sxm_link_extract_resp
*
* Description : This function returns the SXM link start response status code. 
*               The SXM link status code informs the higher layer if the SXM 
*               link was successfully established. 
*
*
* Parameters  : resp -      a pointer to the SXM link start status code. If 
*                           status code is set to 0, then the link was successfully
*                           established. 
*
*
* Returns       rc -        SXM_E_OK = function completed successfully.
*                           SXM_E_STATE = Service is not running.
*                           SXM_E_PIPE = Failed due to Low Level Interface Pipe error
*                           SXM_E_NOENT = Entry not available 
*
*******************************************************************************/

SXESDK_API int sxm_link_extract_resp(byte *resp) {

    /* Is the sxm link started ? */
    if  (LNK_NULL_ST == link_state)
        /* sxm link layer not started */
        return SXM_E_STATE;

    /* resp parameter verification */
    if(resp == NULL)
        return SXM_E_FAULT;

    /* initialize the resp code */
    *resp = (byte) ~LNK_STATUSCODE_SUCCESS;

     /* Did an link extract error was received ? */
     if(!ISBITSET(link_msg_valid,LNK_UART_START_RESP_VALID))
        return SXM_E_NOENT;

    /* SXM link start response status code is forward to higher thread */
    *resp = link_resp;

    /* let the higher thread of the SXM link start response message was 
    received */
    return SXM_E_OK;
}

/*******************************************************************************
*
* Function    :  sxm_link_extract_err
*
* Description : This function request the  SXM link extract error payload. 
*               The Link Error message is sent by the Module to the Host or the
*               Host to the Module when detecting certain errors in link packets 
*              received during operation. 
*
*
* Parameters  : err -       a pointer to copy the SXM link error payload which
*                           provides detail on the error that occurred.
*
*
* Returns       rc -        SXM_E_OK = function completed successfully.
*                           SXM_E_STATE = Service is not running.
*                           SXM_E_PIPE = Failed due to Low Level Interface Pipe error
*                           SXM_E_NOENT = Entry not available 
*
*******************************************************************************/

SXESDK_API int sxm_link_extract_err(byte *err) {

    /* Is the sxm link service started ? */
    if  (LNK_NULL_ST == link_state) 
        /* sxm link layer not started */
        return SXM_E_STATE;

    /* resp parameter verification */
     if(err == NULL)
         return SXM_E_FAULT;

     /* Did an link extract error was received ? */
     if(!ISBITSET(link_msg_valid,LNK_UART_ERR_RESP_VALID))
        return SXM_E_NOENT;

    /* let the higher layer have a copy of the SXM link error payload */
    memcpy(err, link_err, LNK_UART_ERR_RESP_PAYLOAD_NUM);

   /* let the higher thread of the SXM link error message was 
    received */
    return SXM_E_OK;
}

/*******************************************************************************
*
* Function    :  sxm_link_extract_stat
*
* Description : This function gets SXM link statistics. The Link Statistics 
*               Command message is sent by the Host to the Module to request 
*               the statistics that have been maintained by the Modules Link Layer.  
*
*
* Parameters  : stat -      a pointer to store the SXM link layer statistics. 
*
*
* Returns       rc -        SXM_E_OK = function completed successfully.
*                           SXM_E_STATE = Service is not running.
*                           SXM_E_PIPE = Failed due to Low Level Interface Pipe error
*                           SXM_E_NOENT = Entry not available 
*
*******************************************************************************/

SXESDK_API int sxm_link_extract_stat(uint *stat) {

    /* Is the sxm link service started ? */
    if  (LNK_NULL_ST == link_state)
        /* sxm link layer not started */
        return SXM_E_STATE;

    /* resp parameter verification */
     if(stat == NULL)
         return SXM_E_FAULT;

    /* Did an link extract error was received ? */
    if(!ISBITSET(link_msg_valid,LNK_UART_STATS_RESP_VALID))
       return SXM_E_NOENT;

    /* let the higher layer have a copy of the SXM link statistics */
    memcpy(stat, link_stat, sizeof(link_stat));

      /* let the higher thread of the SXM link statistics message was 
    received */
    return SXM_E_OK;
}

/*******************************************************************************
*
* Function    :  sxm_link_extract_ext
*
* Description : This function gets extended SXM link statistics. I contains a number
*               of counters representing errors in data flow coming from module and also
*               the number of successfully received and parsed packets.
*
*
* Parameters  : ext -      a pointer to store the SXM link layer extended statistics. 
*
*
* Returns       rc -        SXM_E_OK = function completed successfully.
*                           SXM_E_FAULT = NULL pointer provided. 
*
*******************************************************************************/

SXESDK_API int sxm_link_extract_ext(SXMLinkExtendedStats *ext) {

    /* ext parameter verification */
    if (ext == NULL)
         return SXM_E_FAULT;

    /* let the higher layer have a copy of the SXM link extended statistics */
    *ext =  ext_stat;
    return SXM_E_OK;
}

#endif /* !SXM_USE_GEN8 */
