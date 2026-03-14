/*====*====*====*====*====*====*====*====*====*====*====*====*====*====*====*
  Copyright (c) 2018 Qualcomm Technologies, Inc.
  All Rights Reserved.
  Confidential and Proprietary - Qualcomm Technologies, Inc.

  Virtual Legacy Service Mapping layer implementation for Packet request/response

  GENERAL DESCRIPTION
  Contains main implementation of Virtual Legacy Service Mapping layer for
  Diagnostic Packet Req/Res Services.

  EXTERNALIZED FUNCTIONS
  diagpkt_alloc
  diagpkt_subsys_alloc
  diagpkt_free
  diagpkt_commit
  diagpkt_subsys_get_id
  diagpkt_subsys_get_cmd_code
  diagpkt_err_rsp

  INITIALIZATION AND SEQUENCING REQUIREMENTS

*====*====*====*====*====*====*====*====*====*====*====*====*====*====*====*/

/*===========================================================================

  EDIT HISTORY FOR MODULE

  This section contains comments describing changes made to the module.
  Notice that changes are listed in reverse chronological order.

  $Header:

  when       who    what, where, why
  --------   ---    ----------------------------------------------------------
  04/10/18   ztu    Created

===========================================================================*/


/* ==========================================================================
   Include Files
========================================================================== */

#include "stdio.h"
#include "comdef.h"
#include "stringl.h"
#include <stdlib.h>
#include <pthread.h>
#include <unistd.h>
#include <assert.h>
#include "errno.h"

#include <sys/ioctl.h>
#include <sys/time.h>
#include <sys/socket.h>
#include <netinet/in.h>
#include <arpa/inet.h>

#include "diagpkt.h"
#include "diagcmd.h"
#include "diag_lsm.h"

#include "diag_common.h"
#include "virt_diag.h"

#define std_strlprintf			snprintf
#define DIAGPKT_HDR_PATTERN		(0xDEADD00DU)
#define DIAGPKT_OVERRUN_PATTERN		(0xDEADU)
#define DIAGPKT_USER_TBL_SIZE		128

static byte user_tbl_inited = FALSE;
static diagpkt_user_table_type *diagpkt_user_table[DIAGPKT_USER_TBL_SIZE];
static pthread_mutex_t user_tbl_mutex;
#define DIAGPKT_PKT2LSMITEM(p)	\
    ((diagpkt_lsm_rsp_type *)(((byte *)p) - FPOS(diagpkt_lsm_rsp_type, rsp.pkt)))

typedef struct {
    uint8 command_code;
} diagpkt_hdr_type;

typedef struct {
    uint8 command_code;
    uint8 subsys_id;
    uint16 subsys_cmd_code;
} diagpkt_subsys_hdr_type;

/*===========================================================================

  FUNCTION diagpkt_process_request

  DESCRIPTION
  This procedure formats a response packet in response to a request
  packet received from the backend.  Calls packet processing
  functions through a table, counts input and output types

  DEPENDENCIES
  None.

  RETURN VALUE
  None

  SIDE EFFECTS
  None
===========================================================================*/
void diagpkt_process_request(void *req_pkt, uint16 pkt_len)
{
    uint16 packet_id;
    uint8 subsys_id = DIAGPKT_NO_SUBSYS_ID;
    const diagpkt_user_table_type *user_tbl_entry = NULL;
    const diagpkt_user_table_entry_type *tbl_entry = NULL;
    int tbl_entry_count = 0;
    int i, j;
    boolean found = FALSE;
    uint16 cmd_code = 0xFF;
    void *request_ptr = NULL;
    request_ptr = req_pkt;
    if (!request_ptr) {
        VDIAG_LOGE("diag: Invalid request packet in %s\n", __func__);
        return;
    }

    subsys_id = diagpkt_subsys_get_id(request_ptr);
    packet_id = diagpkt_subsys_get_cmd_code(request_ptr);

    /*
     * Search the dispatch table for a matching subsystem ID.  If the
     * subsystem ID matches, search that table for an entry for the given
     * command code.
     */
    for (i = 0; !found && i < DIAGPKT_USER_TBL_SIZE; i++) {
        user_tbl_entry = diagpkt_user_table[i];
        if (user_tbl_entry != NULL && user_tbl_entry->subsysid == subsys_id && user_tbl_entry->cmd_code == cmd_code) {
            tbl_entry = user_tbl_entry->user_table;
            tbl_entry_count = (tbl_entry) ? user_tbl_entry->count : 0;
            for (j = 0; (tbl_entry!=NULL) && !found && j < tbl_entry_count; j++) {
                if (packet_id >= tbl_entry->cmd_code_lo && packet_id <= tbl_entry->cmd_code_hi) {
                    found = TRUE;
                    if (tbl_entry->func_ptr) {
                        (void *)(*tbl_entry->func_ptr)(request_ptr, pkt_len);
                    }
                }
                tbl_entry++;
            }
        }
    }

    /* Assume that rsp and rsp_pkt are NULL if !found */
    if (!found)
        VDIAG_LOGE("diag: In %s, Did not find match in user table.\n", __func__);
    return;
}

/* ==========================================================================
   FUNCTION
   DIAGPKT_USER_TBL_INIT

   DESCRIPTION
   Registers the table given to the diagpkt user table

   DEPENDENCIES
   None.

   RETURN VALUE
   None

   SIDE EFFECTS
   None
============================================================================= */
static void diagpkt_user_tbl_init(void)
{
    int i = 0;
    if (user_tbl_inited)
        return;

    pthread_mutex_init(&user_tbl_mutex, NULL);
    for (i = 0; i < DIAGPKT_USER_TBL_SIZE; i++)
        diagpkt_user_table[i] = NULL;
    user_tbl_inited = TRUE;
}

/*===========================================================================
  FUNCTION   Diag_LSM_Pkt_Init

  DESCRIPTION
  Initializes the Packet Req/Res service.

  DEPENDENCIES
  None.

  RETURN VALUE
  FALSE = failure, else TRUE

  SIDE EFFECTS
  None

===========================================================================*/

boolean Diag_LSM_Pkt_Init(void)
{
    return TRUE;
} /* Diag_LSM_Pkt_Init */

/*===========================================================================

  FUNCTION    Diag_LSM_Pkt_DeInit

  DESCRIPTION
  De-Initialize the Diag Packet Req/Res service.

  DEPENDENCIES
  None.

  RETURN VALUE
boolean: returns TRUE; currently does nothing.

SIDE EFFECTS
None

===========================================================================*/
boolean Diag_LSM_Pkt_DeInit(void)
{
    int i = 0;
    boolean ret = TRUE;

    /* free the entries in user table */
    for (i = 0; i < DIAGPKT_USER_TBL_SIZE; i++) {
        if (diagpkt_user_table[i] != NULL) {
            free(diagpkt_user_table[i]);
            diagpkt_user_table[i] = NULL;
        }
        else
            break;
    }

    return ret;
} /* Diag_LSM_Pkt_DeInit */

/* ==========================================================================*/
/* Externalized functions */

/* Do not call this function directly. Use the macros defined in diagpkt.h. */
/* ==========================================================================
   FUNCTION DIAGPKT_TBL_REG

   DESCRIPTION
   Registers the table given to the diagpkt user table

   DEPENDENCIES
   None.

   RETURN VALUE
   None

   SIDE EFFECTS
   None
=============================================================================*/
void diagpkt_tbl_reg(const diagpkt_user_table_type *tbl_ptr)
{
    int i;
    word num_entries = 0;
    diag_cmd_reg_entry_t *entries = NULL;
    diag_cmd_reg_tbl_t reg_tbl;
    virt_diag_msg_register_t msg;
    struct timespec time;
    struct timeval now;
    int ret;

    if (-1 == socket_fd) {
        VDIAG_LOGE("diag: In %s, socket not initialized.\n", __func__);
        return;
    }

    if (!tbl_ptr) {
        VDIAG_LOGE("diag: In %s, invalid input\n", __func__);
        return;
    }

    num_entries = tbl_ptr->count;
    entries = (diag_cmd_reg_entry_t *)malloc(sizeof(diag_cmd_reg_entry_t) * num_entries);
    if (!entries) {
        VDIAG_LOGE("diag: In %s, unable to create temporary memory for registration\n", __func__);
        return;
    }

    /* Make sure this is initialized */
    diagpkt_user_tbl_init();
    pthread_mutex_lock(&user_tbl_mutex);
    for (i = 0; i < DIAGPKT_USER_TBL_SIZE; i++) {
        if (diagpkt_user_table[i] != NULL)
            continue;
        diagpkt_user_table[i] = (diagpkt_user_table_type *)malloc(sizeof(diagpkt_user_table_type));
        if (!diagpkt_user_table[i]) {
            VDIAG_LOGE("diag: In %s, unable to allocate entry in the table\n", __func__);
            pthread_mutex_unlock(&user_tbl_mutex);
            free(entries);
            return;
        }
        memcpy(diagpkt_user_table[i], tbl_ptr, sizeof(diagpkt_user_table_type));
        break;
    }
    pthread_mutex_unlock(&user_tbl_mutex);

    reg_tbl.count = num_entries;
    (void)std_strlprintf(reg_tbl.sync_obj_name, MAX_SYNC_OBJ_NAME_SIZE,
            "%s%d", DIAG_LSM_PKT_EVENT_PREFIX, gdwClientID);
    for (i = 0; i < num_entries; i++) {
        entries[i].cmd_code = tbl_ptr->cmd_code;
        entries[i].subsys_id = tbl_ptr->subsysid;
        entries[i].cmd_code_lo = tbl_ptr->user_table[i].cmd_code_lo;
        entries[i].cmd_code_hi = tbl_ptr->user_table[i].cmd_code_hi;
    }
    reg_tbl.entries = entries;

    if (waiting_socket == TRUE)
        goto out;

    msg.header.msg_type = VIRT_DIAG_REGISTER_REQ;
    msg.header.payload_len = sizeof(virt_diag_msg_register_t)
        - sizeof(virt_diag_msg_header_t);
    msg.header.response = VIRT_DIAG_RESPONSE_MASK;
    msg.subsys_id = tbl_ptr->subsysid;
    msg.cmd_code_lo = tbl_ptr->user_table[0].cmd_code_lo;
    msg.cmd_code_hi = tbl_ptr->user_table[0].cmd_code_hi;

    VDIAG_LOGD("diag: send register request, "
            "subsys_id(%d), cmd_code_lo(%d), cmd_code_hi(%d)\n",
            msg.subsys_id, msg.cmd_code_lo, msg.cmd_code_hi);

    ret = send(socket_fd, &msg, sizeof(msg), 0);
    if (ret != sizeof(msg)) {
        VDIAG_LOGE("%s: send register request failed\n", __func__);
        return;
    }

    gettimeofday(&now, NULL);
    time.tv_sec = now.tv_sec + RECV_TIMEOUT;
    time.tv_nsec = now.tv_usec;

    pthread_mutex_lock(&register_mutex);
    ret = pthread_cond_timedwait(&register_cond, &register_mutex, &time);
    pthread_mutex_unlock(&register_mutex);

    if (ret) {
        VDIAG_LOGE("diag: %s: wait for response failed (%d)\n",
                __func__, ret);
    }

out:
    free(entries);
}

int diagpkt_register(void)
{
    const diagpkt_user_table_type *user_tbl_entry = NULL;
    const diagpkt_user_table_entry_type *tbl_entry = NULL;
    int tbl_entry_count = 0;
    int i, j;
    boolean found = FALSE;
    uint16 cmd_code = 0xFF;
    virt_diag_msg_register_t msg;
    int ret;

    msg.header.msg_type = VIRT_DIAG_REGISTER_REQ;
    msg.header.payload_len = sizeof(virt_diag_msg_register_t)
        - sizeof(virt_diag_msg_header_t);
    msg.header.response = VIRT_DIAG_RESPONSE_MASK;

    for (i = 0; !found && i < DIAGPKT_USER_TBL_SIZE; i++) {
        user_tbl_entry = diagpkt_user_table[i];
        if (user_tbl_entry != NULL && user_tbl_entry->subsysid && user_tbl_entry->cmd_code) {
            tbl_entry = user_tbl_entry->user_table;
            tbl_entry_count = (tbl_entry) ? user_tbl_entry->count : 0;
            for (j = 0; (tbl_entry!=NULL) && !found && j < tbl_entry_count; j++) {
                found = TRUE;
                msg.subsys_id = user_tbl_entry->subsysid;
                msg.cmd_code_lo = tbl_entry->cmd_code_lo;
                msg.cmd_code_hi = tbl_entry->cmd_code_hi;
                tbl_entry++;
            }
        }
    }

    VDIAG_LOGD("diag: send register request, "
            "subsys_id(%d), cmd_code_lo(%d), cmd_code_hi(%d)\n",
            msg.subsys_id, msg.cmd_code_lo, msg.cmd_code_hi);

    ret = send(socket_fd, &msg, sizeof(msg), 0);
    if (ret != sizeof(msg)) {
        VDIAG_LOGE("%s: send register request failed\n", __func__);
        ret = -1;
        goto out;
    }

    ret = recv(socket_fd, &msg, sizeof(msg), 0);
    if (ret != sizeof(msg)) {
        VDIAG_LOGE("diag: %s: receive message failed, ret(%d).\n",
                __func__, ret);
        ret = -1;
        goto out;
    }

    if (msg.header.msg_type == VIRT_DIAG_REGISTER_RSP &&
            msg.header.response == VIRT_DIAG_RESPONSE_SUCCESS) {
        VDIAG_LOGD("diag: received register response, "
                "subsys_id(%d), cmd_code_lo(%d), cmd_code_hi(%d)\n",
                msg.subsys_id, msg.cmd_code_lo,
                msg.cmd_code_hi);
        ret = 0;
        goto out;
    } else {
        VDIAG_LOGD("diag: register response is wrong\n");
        ret = -1;
        goto out;
    }

out:
    return ret;
}

/*===========================================================================

  FUNCTION DIAGPKT_SUBSYS_GET_ID

  DESCRIPTION
  This function returns the subsystem ID in the specified diag packet.


  DEPENDENCIES
  None.

  RETURN VALUE
  subsys_id. If the packet is not a DIAG_SUBSYS_CMD_F or DIAG_SUBSYS_CMD_VER_2_F packet,
  0xFF is returned.

  SIDE EFFECTS
  None

===========================================================================*/
diagpkt_subsys_id_type diagpkt_subsys_get_id(void *ptr)
{
    diagpkt_subsys_id_type id = 0;
    if (ptr) {
        diagpkt_subsys_hdr_type *pkt_ptr = (void *) ptr;

        if ((pkt_ptr->command_code == DIAG_SUBSYS_CMD_F) ||
                (pkt_ptr->command_code == DIAG_SUBSYS_CMD_VER_2_F)) {
            id = (diagpkt_subsys_id_type) pkt_ptr->subsys_id;
        } else {
            id = 0xFF;
        }
    }
    return id;
} /* diagpkt_subsys_get_id */

/*===========================================================================
  FUNCTION DIAGPKT_SUBSYS_GET_CMD_CODE

  DESCRIPTION
  This function returns the subsystem command code in the specified
  diag packet.

  DEPENDENCIES
  None.

  RETURN VALUE
  subsys_cmd_code. If the packet is not a DIAG_SUBSYS_CMD_F or DIAG_SUBSYS_CMD_VER_2_F packet,
  0xFFFF is returned.

  SIDE EFFECTS
  None
===========================================================================*/
diagpkt_subsys_cmd_code_type diagpkt_subsys_get_cmd_code(void *ptr)
{
    diagpkt_subsys_cmd_code_type code = 0;
    if (ptr) {
        diagpkt_subsys_hdr_type *pkt_ptr = (void *) ptr;

        if ((pkt_ptr->command_code == DIAG_SUBSYS_CMD_F) ||
                (pkt_ptr->command_code == DIAG_SUBSYS_CMD_VER_2_F)) {
            code = pkt_ptr->subsys_cmd_code;
        } else {
            code = 0xFFFF;
        }
    }
    return code;
} /* diagpkt_subsys_get_cmd_code */

/*============================================================================
  FUNCTION diagpkt_alloc

  DESCRIPTION
  This function allocates a buffer for diagpkt_commit.

  DEPENDENCIES
  diagpkt_commit() must be called to commit the response packet to be sent.
  Not calling diagpkt_commit() will result in a memory leak.

  RETURN VALUE
  pointer to the allocated memory

  SIDE EFFECTS
  None

============================================================================*/
void *diagpkt_alloc(diagpkt_cmd_code_type code, unsigned int length)
{
    diagpkt_lsm_rsp_type *item = NULL;
    diagpkt_hdr_type *pkt = NULL;
    uint16 *pattern = NULL;
    unsigned char *p;
    diag_data* pdiag_data = NULL;
    unsigned int size = 0;

    size = DIAG_REST_OF_DATA_POS + FPOS(diagpkt_lsm_rsp_type, rsp.pkt) +
        length + sizeof(uint16);
    if (size > DIAGSVC_MALLOC_PKT_ITEM_SIZE) {
        VDIAG_LOGE("diag: In %s, invalid len: %d, max length: %d\n",
                __func__, size, DIAGSVC_MALLOC_PKT_ITEM_SIZE);
        return NULL;
    }

    pdiag_data = (diag_data*)malloc(size);
    if (NULL == pdiag_data) {
        return NULL;
    }

    pdiag_data->diag_data_type = DIAG_DATA_TYPE_RESPONSE;
    item = (diagpkt_lsm_rsp_type*)((byte*)(pdiag_data) +
            DIAG_REST_OF_DATA_POS);
    item->rsp.pattern = DIAGPKT_HDR_PATTERN;

    item->rsp.size = length;
    item->rsp.length = length;

    pattern = (uint16 *)&item->rsp.pkt[length];

    p = (unsigned char *)pattern;
    p[0] = (DIAGPKT_OVERRUN_PATTERN >> 8) & 0xff;
    p[1] = (DIAGPKT_OVERRUN_PATTERN >> 0) & 0xff;

    pkt = (diagpkt_hdr_type *) & item->rsp.pkt;

    if (pkt) {
        pkt->command_code = code;
    }

    return (void *)pkt;
} /* diagpkt_alloc */

/*===========================================================================

  FUNCTION DIAGPKT_SUBSYS_ALLOC

  DESCRIPTION
  This function returns the command code in the specified diag packet.

  DEPENDENCIES
  None

  RETURN VALUE
  Pointer to allocated memory

  SIDE EFFECTS
  None

===========================================================================*/
void *diagpkt_subsys_alloc(diagpkt_subsys_id_type id,
        diagpkt_subsys_cmd_code_type code, unsigned int length)
{
    diagpkt_subsys_hdr_type *hdr = NULL;

    hdr = (diagpkt_subsys_hdr_type *)diagpkt_alloc(DIAG_SUBSYS_CMD_F,
            length);

    if (hdr != NULL) {
        hdr->subsys_id = id;
        hdr->subsys_cmd_code = code;
    }

    return (void *)hdr;
} /* diagpkt_subsys_alloc */

/*=========================================================================
  FUNCTION diagpkt_free

  DESCRIPTION

  This function free the packet allocated by diagpkt_alloc().

===========================================================================*/
void diagpkt_free(void *pkt)
{
    if (pkt) {
        byte *item = (byte*)DIAGPKT_PKT2LSMITEM(pkt);
        item -= DIAG_REST_OF_DATA_POS;
        free((void *)item);
    }
    return;
}

/*===========================================================================

  FUNCTION DIAGPKT_COMMIT

  DESCRIPTION
  This function commits previously allocated space in the diagnostics output
  buffer.

  DEPENDENCIES
  None

  RETURN VALUE
  None

  SIDE EFFECTS
  None

===========================================================================*/
void diagpkt_commit(void *pkt)
{
    virt_diag_msg_header_t header;
    virt_diag_msg_pkt_t msg;
    uint32 header_len = sizeof(header);
    diagpkt_lsm_rsp_type *item = DIAGPKT_PKT2LSMITEM(pkt);
    uint16 pkt_len = (uint16)(item->rsp.length);
    int ret;

    if (!pkt) {
        VDIAG_LOGE("diag: %s: the packet is NULL\n", __func__);
        return;
    }

    msg.header.msg_type = VIRT_DIAG_PKT_COMMIT_REQ;
    msg.header.response = VIRT_DIAG_RESPONSE_MASK;
    msg.header.payload_len = pkt_len;
    memcpy(&msg.buffer, pkt, pkt_len);

    ret = send(socket_fd, &msg, header_len + pkt_len, 0);
    if (ret != (header_len + pkt_len)) {
        VDIAG_LOGE("diag: %s: send commit msg failed\n", __func__);
        goto err;
    }

    VDIAG_LOGD("diag: %s: send commit packet (%d)\n", __func__, pkt_len);

    ret = recv(socket_fd, &header, header_len, 0);
    if (ret != header_len) {
        VDIAG_LOGE("diag: %s: receive message failed.\n", __func__);
        goto err;
    }

    if (header.msg_type != VIRT_DIAG_PKT_COMMIT_RSP ||
            header.response != VIRT_DIAG_RESPONSE_SUCCESS) {
        VDIAG_LOGE("diag: commit response is wrong\n");
        goto err;
    }

    VDIAG_LOGD("diag: %s: received commit response\n", __func__);

err:
    /* Free the original response */
    diagpkt_free(pkt);
}

/*===========================================================================

  FUNCTION DIAGPKT_ERR_RSP

  DESCRIPTION
  This function sends an error response with the error command code to backend

  DEPENDENCIES
  None

  RETURN VALUE
  NULL

  SIDE EFFECTS
  None

===========================================================================*/
void *diagpkt_err_rsp(diagpkt_cmd_code_type code,
        void *req_pkt, uint16 req_len)
{
    virt_diag_err_rsp_t msg;
    uint32 msg_len = sizeof(msg);
    int ret;

    if (!req_pkt || !req_len) {
        VDIAG_LOGE("diag: %s: input parameter is invalid\n", __func__);
        return NULL;
    }

    msg.header.msg_type = VIRT_DIAG_PKT_ERR_REQ;
    msg.header.response = VIRT_DIAG_RESPONSE_MASK;
    msg.header.payload_len = msg_len - sizeof(msg.header);
    msg.cmd_code = (uint16)code;

    VDIAG_LOGD("diag: send error request, cmd_code(%d)\n",
            msg.cmd_code);
    ret = send(socket_fd, &msg, msg_len, 0);
    if (ret != msg_len) {
        VDIAG_LOGE("diag: %s: send message failed\n", __func__);
        goto err;
    }

    ret = recv(socket_fd, &msg, msg_len, 0);
    if (ret != msg_len) {
        VDIAG_LOGE("diag: %s: receive message failed.\n", __func__);
        goto err;
    }

    if (msg.header.msg_type == VIRT_DIAG_PKT_ERR_RSP &&
            msg.header.response == VIRT_DIAG_RESPONSE_SUCCESS) {
        VDIAG_LOGD("diag: received error response\n");
    } else {
        VDIAG_LOGE("diag: error response is wrong\n");
        goto err;
    };

err:
    return NULL;
} /* diagkt_err_rsp */
