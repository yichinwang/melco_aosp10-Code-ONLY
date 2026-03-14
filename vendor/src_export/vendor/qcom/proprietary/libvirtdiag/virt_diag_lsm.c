/*====*====*====*====*====*====*====*====*====*====*====*====*====*====*====*
  Copyright (c) 2018 Qualcomm Technologies, Inc.
  All Rights Reserved.
  Confidential and Proprietary - Qualcomm Technologies, Inc.

  Virtual Diag Legacy Service Mapping Shared Library

  GENERAL DESCRIPTION

  Implementation of entry point and Initialization functions for libvirtdiag.so


  EXTERNALIZED FUNCTIONS
  Diag_LSM_Init
  Diag_LSM_DeInit

  INITIALIZATION AND SEQUENCING REQUIREMENTS

*====*====*====*====*====*====*====*====*====*====*====*====*====*====*====*/

/*===========================================================================

  EDIT HISTORY FOR MODULE

  $Header:

  when       who    what, where, why
  --------   ---    ----------------------------------------------------------
  04/10/18   ztu    Created

===========================================================================*/

#include <unistd.h>
#include <fcntl.h>
#include <pthread.h>
#include <stdint.h>
#include <stdlib.h>
#include <signal.h>
#include <dirent.h>
#include <ctype.h>
#include <limits.h>

#include <sys/ioctl.h>
#include <sys/types.h>
#include <sys/socket.h>
#include <sys/syscall.h>
#include <sys/select.h>
#include <sys/time.h>
#include <sys/socket.h>
#include <sys/types.h>
#include <sys/stat.h>

#include <netinet/in.h>
#include <arpa/inet.h>

#include "comdef.h"
#include "stdio.h"
#include "string.h"
#include "errno.h"

#include "diagpkt.h"
#include "diagcmd.h"
#include "diag_lsm.h"

#include "diag_common.h"
#include "virt_diag.h"

#define WAIT_SOCKET_INTERVAL 2 /* seconds */

int gdwClientID = 0;
int socket_fd = -1;
static int lsm_init_count = 0;
static pthread_mutex_t lsm_init_count_mutex = PTHREAD_MUTEX_INITIALIZER;
static void *recv_thread(void* param);
static void *init_thread(void* param);
static boolean recv_thread_exit = FALSE;
static boolean init_thread_exit = FALSE;
boolean waiting_socket = FALSE;
static pthread_t recv_thread_id;
static pthread_t init_thread_id;
pthread_mutex_t register_mutex;
pthread_cond_t register_cond;
static pthread_mutex_t deinit_mutex;
static pthread_cond_t deinit_cond;
static pthread_mutex_t socket_ready_mutex;
static pthread_cond_t socket_ready_cond;
static char read_buf[DIAG_MAX_RX_PKT_SIZE];

/*==========================================================================
 * FUNCTION  socket_init
 *
 * DESCRIPTION
 *  Make socket connection
 *
 * RETURN VALUE
 *  FALSE = failure, else TRUE
 *
 * SIDE EFFECTS
 *  None
 *
 *========================================================================*/
static int socket_init(void)
{
    struct sockaddr_in server_addr;
    struct timeval tv;
    int ret;

    socket_fd = socket(AF_INET, SOCK_STREAM, 0);
    if (socket_fd < 0) {
        VDIAG_LOGE("diag: set up socket failed (%d) %s\n", errno,
                strerror(errno));
        return -1;
    }

    memset(&server_addr, 0, sizeof(server_addr));
    server_addr.sin_family = AF_INET;
    server_addr.sin_addr.s_addr = inet_addr(config_get_server_ip());
    server_addr.sin_port = htons(config_get_port_number());

    ret = connect(socket_fd, (struct sockaddr *)&server_addr,
            sizeof(struct  sockaddr_in));
    if (ret < 0) {
        VDIAG_LOGE("diag: socket connect failed (%d) %s\n", errno,
                strerror(errno));

        if (errno == ENETUNREACH)
            return -ENETUNREACH;
        else
            return -1;
    }

    VDIAG_LOGD("diag: connect server sucessfully\n");

    tv.tv_sec = RECV_TIMEOUT;
    tv.tv_usec = 0;
    ret = setsockopt(socket_fd, SOL_SOCKET, SO_RCVTIMEO, (const char*)&tv,
            sizeof(tv));
    if (ret < 0) {
        VDIAG_LOGE("diag: set socket option failed (%d) %s.\n", errno,
                strerror(errno));
        return -1;
    }

    return 0;
}

/*==========================================================================
 * FUNCTION  socket_deinit
 *
 * DESCRIPTION
 *  Close socket
 *
 * RETURN VALUE
 *  None
 *
 * SIDE EFFECTS
 *  None
 *
 *========================================================================*/
static void socket_deinit(void)
{
    close(socket_fd);
    socket_fd = -1;
    VDIAG_LOGD("diag: close socket\n");
}

/*==========================================================================
 * FUNCTION  lsm_init
 *
 * DESCRIPTION
 *  Send Diag LSM initialization request
 *
 * RETURN VALUE
 *  FALSE = failure, else TRUE
 *
 * SIDE EFFECTS
 *  None
 *
 *========================================================================*/
static boolean lsm_init(void)
{
    virt_diag_msg_init_t msg;
    int ret;

    msg.header.msg_type = VIRT_DIAG_INIT_REQ;
    msg.header.payload_len = sizeof(virt_diag_msg_init_t)
        - sizeof(virt_diag_msg_header_t);
    msg.header.response = VIRT_DIAG_RESPONSE_MASK;
    msg.vmid = (uint16)config_get_vmid();

    VDIAG_LOGD("diag: send init request, vmid(%d)\n", msg.vmid);
    ret = send(socket_fd, &msg, sizeof(msg), 0);
    if (ret != sizeof(msg)) {
        VDIAG_LOGE("diag: %s: send init message failed\n", __func__);
        return FALSE;
    }

    ret = recv(socket_fd, &msg, sizeof(msg), 0);
    if (ret != sizeof(msg)) {
        VDIAG_LOGE("diag: %s: receive message failed, ret(%d).\n",
                __func__, ret);
        return FALSE;
    }

    if (msg.header.msg_type == VIRT_DIAG_INIT_RSP &&
            msg.header.response == VIRT_DIAG_RESPONSE_SUCCESS) {
        VDIAG_LOGD("diag: received init response, vmid(%d)\n",
                msg.vmid);
    } else {
        VDIAG_LOGD("diag: init response is wrong\n");
        return FALSE;
    }

    return TRUE;
}

/*==========================================================================
 * FUNCTION  lsm_deinit
 *
 * DESCRIPTION
 *  Send Diag LSM Deinitialization request
 *
 * RETURN VALUE
 *  FALSE = failure, else TRUE
 *
 * SIDE EFFECTS
 *  None
 *
 *========================================================================*/
static boolean lsm_deinit(void)
{
    virt_diag_msg_init_t msg;
    struct timespec time;
    struct timeval now;
    int ret;

    if (socket_fd < 0) {
        VDIAG_LOGD("diag: lsm_deinit, socket is invalid\n");
        return TRUE;
    }

    msg.header.msg_type = VIRT_DIAG_DEINIT_REQ;
    msg.header.payload_len = sizeof(virt_diag_msg_init_t)
        - sizeof(virt_diag_msg_header_t);
    msg.header.response = VIRT_DIAG_RESPONSE_MASK;
    msg.vmid = (uint16)config_get_vmid();

    VDIAG_LOGD("diag: send deinit request, vmid(%d)\n", msg.vmid);
    ret = send(socket_fd, &msg, sizeof(msg), 0);
    if (ret != sizeof(msg)) {
        VDIAG_LOGE("diag: %s: send deinit message failed\n", __func__);
        return FALSE;
    }

    gettimeofday(&now, NULL);
    time.tv_sec = now.tv_sec + DEINIT_TIMEOUT;
    time.tv_nsec = now.tv_usec;

    pthread_mutex_lock(&deinit_mutex);
    ret = pthread_cond_timedwait(&deinit_cond, &deinit_mutex, &time);
    pthread_mutex_unlock(&deinit_mutex);

    if (ret) {
        VDIAG_LOGE("diag: %s: wait for response failed (%d)\n",
                __func__, ret);
        return FALSE;
    }

    return TRUE;
}

/*==========================================================================
 * FUNCTION   dummy_handler
 *
 * DESCRIPTION
 *  A dummy signal handler for receive thread only.
 *
 * RETURN VALUE
 *  None
 *
 * SIDE EFFECTS
 *  None
 *
 *========================================================================*/
void dummy_handler(int signal)
{
    int sys_getpid, sys_gettid;
    (void)signal;

#ifdef FEATURE_LE_DIAG
    sys_getpid = SYS_getpid;
    sys_gettid = SYS_gettid;
#else
    sys_getpid = __NR_getpid;
    sys_gettid = __NR_gettid;
#endif
    VDIAG_LOGE("diag: %s: pid-tid %ld-%ld \n", __func__,
            (long int)syscall(sys_getpid),
            (long int)syscall(sys_gettid));
}

/*===========================================================================
  FUNCTION   Diag_LSM_Init

  DESCRIPTION
  Initializes the Diag Legacy Mapping Layer. This should be called
  only once per process.

  DEPENDENCIES
  Successful initialization requires Diag backend to be present.

  RETURN VALUE
  FALSE = failure, else TRUE

  SIDE EFFECTS
  None

===========================================================================*/

boolean Diag_LSM_Init(byte* pIEnv)
{
    sigset_t set;
    int ret;
    (void)pIEnv;

    VDIAG_LOGD("diag: Diag_LSM_Init Start (%d)\n", lsm_init_count);
    pthread_mutex_lock(&lsm_init_count_mutex);
    if (lsm_init_count == 0) {
        /* Block SIGUSR2 for the main application */
        if ((sigemptyset((sigset_t *) &set) == -1) ||
                (sigaddset(&set, SIGUSR2) == -1))
            VDIAG_LOGE("diag: Failed to initialize block set\n");

        ret = sigprocmask(SIG_BLOCK, &set, NULL);
        if (ret != 0)
            VDIAG_LOGE("diag: Failed to block signal for main thread\n");

        ret = socket_init();
        if (ret == -ENETUNREACH) {
            waiting_socket = TRUE;
            pthread_mutex_init(&socket_ready_mutex, NULL);
            pthread_cond_init(&socket_ready_cond, NULL);
            pthread_create(&init_thread_id, NULL, init_thread, NULL);
            if (init_thread_id == 0) {
                waiting_socket = FALSE;
                VDIAG_LOGE("diag: Failed to create init thread");
                goto err_out;
            } else {
                VDIAG_LOGE("diag: Created init thread (%d)", init_thread_id);
                goto init_out;
            }
        } else if(ret < 0)
            goto err_out;

        gdwClientID = getpid();

        if (lsm_init() == FALSE)
            goto err_out;

        pthread_mutex_init(&register_mutex, NULL);
        pthread_cond_init(&register_cond, NULL);

init_out:
        pthread_mutex_init(&deinit_mutex, NULL);
        pthread_cond_init(&deinit_cond, NULL);

        recv_thread_exit = FALSE;

        pthread_create(&recv_thread_id, NULL, recv_thread, NULL);
        if (recv_thread_id == 0) {
            VDIAG_LOGE("diag: Failed to create read thread");
            goto err_out;
        } else {
            VDIAG_LOGD("diag: Created recv thread (%d)", recv_thread_id);
        }
    }

    lsm_init_count++;
    pthread_mutex_unlock(&lsm_init_count_mutex);
    VDIAG_LOGD("diag: Diag_LSM_Init End (%d)\n", lsm_init_count);
    return TRUE;

err_out:
    socket_deinit();
    lsm_init_count = 0;
    pthread_mutex_unlock(&lsm_init_count_mutex);
    VDIAG_LOGD("diag: Diag_LSM_Init End (%d)\n", lsm_init_count);
    return FALSE;
}

/*===========================================================================

  FUNCTION    Diag_LSM_DeInit

  DESCRIPTION
  De-Initialize the Diag service.

  DEPENDENCIES
  None.

  RETURN VALUE
  FALSE = failure, else TRUE.
  Currently all the internal boolean return functions called by
  this function just returns TRUE w/o doing anything.

  SIDE EFFECTS
  None

===========================================================================*/
boolean Diag_LSM_DeInit(void)
{
    boolean rc = TRUE;
    int ret;

    VDIAG_LOGD("diag: Diag_LSM_DeInit Start (%d)\n", lsm_init_count);

    pthread_mutex_lock(&lsm_init_count_mutex);
    if (lsm_init_count > 1) {
        lsm_init_count--;
        pthread_mutex_unlock(&lsm_init_count_mutex);
        VDIAG_LOGD("diag: Diag_LSM_DeInit End (%d)\n", lsm_init_count);
        return TRUE;
    }

    if (waiting_socket == TRUE) {
        if (init_thread_id != 0) {
            init_thread_exit = TRUE;
            ret = pthread_join(init_thread_id, NULL);
            if (ret != 0) {
                VDIAG_LOGE("diag: %s: Error trying to join with init thread: %d\n",
                        __func__, ret);
                rc = FALSE;
            }
            init_thread_id = 0;
        }
        goto out;
    }

    lsm_deinit();

out:
    if (!Diag_LSM_Pkt_DeInit())
        rc = FALSE;

    recv_thread_exit = TRUE;

    if (recv_thread_id != 0) {
        ret = pthread_join(recv_thread_id, NULL);
        if (ret != 0) {
            VDIAG_LOGE("diag: %s: Error trying to join with thread: %d\n",
                    __func__, ret);
            rc = FALSE;
        }
        recv_thread_id = 0;
    }

    socket_deinit();

    pthread_mutex_destroy(&register_mutex);
    pthread_cond_destroy(&register_cond);
    pthread_mutex_destroy(&deinit_mutex);
    pthread_cond_destroy(&deinit_cond);
    pthread_mutex_destroy(&socket_ready_mutex);
    pthread_cond_destroy(&socket_ready_cond);

    lsm_init_count = 0;
    pthread_mutex_unlock(&lsm_init_count_mutex);

    VDIAG_LOGD("diag: Diag_LSM_DeInit End (%d)\n", lsm_init_count);

    return rc;
} /* Diag_LSM_DeInit */

/* Internal functions */
static void *init_thread(void* param)
{
    sigset_t set;
    struct sigaction sact;
    (void)param;
    virt_diag_msg_header_t header;
    uint32 header_len = sizeof(header);
    virt_diag_msg_init_t init_msg;
    virt_diag_msg_register_t reg_msg;
    struct sockaddr_in server_addr;
    int ret;

    sigemptyset(&sact.sa_mask);
    sact.sa_flags = 0;
    sact.sa_handler = dummy_handler;
    sigaction(SIGUSR2, &sact, NULL );

    if ((sigemptyset((sigset_t *) &set) == -1) ||
            (sigaddset(&set, SIGUSR2) == -1))
        VDIAG_LOGE("diag: Failed to initialize block set\n");

    ret = pthread_sigmask(SIG_UNBLOCK, &set, NULL);
    if (ret != 0)
        VDIAG_LOGE("diag: Failed to unblock signal for init thread\n");

    memset(&server_addr, 0, sizeof(server_addr));
    server_addr.sin_family = AF_INET;
    server_addr.sin_addr.s_addr = inet_addr(config_get_server_ip());
    server_addr.sin_port = htons(config_get_port_number());

    init_thread_exit = FALSE;

    while (!init_thread_exit) {
        ret = connect(socket_fd, (struct sockaddr *)&server_addr,
                sizeof(struct  sockaddr_in));
        if (ret < 0) {
            VDIAG_LOGE("diag: socket connect failed (%d) %s\n", errno,
                    strerror(errno));

            if (errno == ENETUNREACH) {
                sleep(WAIT_SOCKET_INTERVAL);
                continue;
            } else {
                VDIAG_LOGE("diag: %s: fatal connect error\n", __func__);
                break;
            }
        }

        VDIAG_LOGD("diag: %s: connect server sucessfully\n", __func__);
        break;
    }

    if (init_thread_exit) {
        VDIAG_LOGD("diag: %s: forced to exit while loop\n", __func__);
        goto out;
    }

    if (lsm_init() == FALSE) {
        VDIAG_LOGE("diag: Failed to initialize lsm");
        goto out;
    }

    if (diagpkt_register()) {
        VDIAG_LOGE("diag: Failed to register packet command");
        goto out;
    }

    pthread_mutex_lock(&socket_ready_mutex);
    pthread_cond_signal(&socket_ready_cond);
    pthread_mutex_unlock(&socket_ready_mutex);

out:
    waiting_socket = FALSE;

    VDIAG_LOGD("diag: exit init thread\n");

    return 0;
}

static void *recv_thread(void* param)
{
    sigset_t set;
    int ret;
    struct sigaction sact;
    (void)param;
    virt_diag_msg_header_t header;
    uint32 header_len = sizeof(header);
    virt_diag_msg_register_t reg_msg;
    virt_diag_msg_init_t deinit_msg;
    int read_bytes = 0;

    sigemptyset(&sact.sa_mask);
    sact.sa_flags = 0;
    sact.sa_handler = dummy_handler;
    sigaction(SIGUSR2, &sact, NULL );

    if ((sigemptyset((sigset_t *) &set) == -1) ||
            (sigaddset(&set, SIGUSR2) == -1))
        VDIAG_LOGE("diag: Failed to initialize block set\n");

    ret = pthread_sigmask(SIG_UNBLOCK, &set, NULL);
    if (ret != 0)
        VDIAG_LOGE("diag: Failed to unbock signal for read thread\n");

    if (waiting_socket) {
        pthread_mutex_lock(&socket_ready_mutex);
        ret = pthread_cond_wait(&socket_ready_cond, &socket_ready_mutex);
        if (ret != 0) {
            VDIAG_LOGE("diag: failed to wait for condition (%d) %s\n",
                    errno, strerror(errno));
            pthread_mutex_unlock(&socket_ready_mutex);
            goto out;
        }
        pthread_mutex_unlock(&socket_ready_mutex);
    }

    while (!recv_thread_exit) {
        ret = recv(socket_fd, &header, header_len, 0);
        if (ret == 0) {
            VDIAG_LOGE("diag: the peer has performed an orderly shutdown\n");
            break;
        } else if (ret != header_len) {
            continue;
        }

        VDIAG_LOGD("diag: received header, msg_type(%d), payload_len(%d)\n",
                header.msg_type, header.payload_len);

        switch (header.msg_type) {
            case VIRT_DIAG_REGISTER_RSP:
                ret = recv(socket_fd, (void*)&reg_msg + header_len,
                        header.payload_len, 0);
                if (ret != header.payload_len) {
                    VDIAG_LOGE("diag: receive register response failed\n");
                }
                VDIAG_LOGD("diag: received register response, "
                        "subsys_id(%d), cmd_code_lo(%d), cmd_code_hi(%d)\n",
                        reg_msg.subsys_id, reg_msg.cmd_code_lo,
                        reg_msg.cmd_code_hi);
                if (header.response == VIRT_DIAG_RESPONSE_SUCCESS) {
                    pthread_mutex_lock(&register_mutex);
                    pthread_cond_signal(&register_cond);
                    pthread_mutex_unlock(&register_mutex);
                }
                break;
            case VIRT_DIAG_DEINIT_RSP:
                ret = recv(socket_fd, (void*)&deinit_msg + header_len,
                        header.payload_len, 0);
                if (ret != header.payload_len) {
                    VDIAG_LOGE("diag: receive deinit response failed\n");
                }
                VDIAG_LOGD("diag: received deinit response\n");
                if (header.response != VIRT_DIAG_RESPONSE_SUCCESS) {
                    VDIAG_LOGE("diag: deinit response is failure\n");
                }
                pthread_mutex_lock(&deinit_mutex);
                pthread_cond_signal(&deinit_cond);
                pthread_mutex_unlock(&deinit_mutex);
                goto out;
            case VIRT_DIAG_DISPATCHER_RSP:
                /* read might return 0 across suspend */
                if (!header.payload_len) {
                    VDIAG_LOGD("diag: payload length is 0\n");
                    break;
                }

                if (header.payload_len > DIAG_MAX_RX_PKT_SIZE) {
                    VDIAG_LOGE("diag: payload length is invalid (%d)\n",
                            header.payload_len);
                    break;
                }

                read_bytes = 0;
                while (read_bytes != header.payload_len) {
                    ret = recv(socket_fd, read_buf + read_bytes,
                            header.payload_len - read_bytes, 0);
                    if (ret >= 0)
                        read_bytes += ret;
                    else {
                        VDIAG_LOGE("diag: failed to receive dispatch payload\n");
                        break;
                    }
                }
                VDIAG_LOGD("diag: received dispatch packet, length(%d)\n",
                        read_bytes);

                diagpkt_process_request(read_buf, header.payload_len);
                break;
            default:
                VDIAG_LOGE("diag: invalid message type (%d)\n",
                        header.msg_type);
                break;
        }
    }

out:
    VDIAG_LOGD("diag: exit receive thread\n");

    return 0;
}
