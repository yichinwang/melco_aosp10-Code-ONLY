/**
 * @file ais_log_server.c
 *
 * @brief implementation of ais log_server which handle logging for ais server
 *
 * Copyright (c) 2021 MITSUBISHI ELECTRIC CORPORATION
 * All Rights Reserved.
 *
 */

#include <stdio.h>
#include <string.h>
#include <stdbool.h>
#include <errno.h>
#include <fcntl.h>
#include <unistd.h>
#include "ais_log.h"
#include "ais_log_server.h"
#include <sys/socket.h>
#include <sys/un.h>
#include <sys/stat.h>
#include <sys/types.h>
#include <fcntl.h>
#include <sys/uio.h>
#include "CameraResult.h"

#define LOG_MESSAGE_BUFFER_SIZE 1024

#define LOG_STATUS_DEFAULT 0
#define LOG_STATUS_INIT 1
#define LOG_STATUS_READY 2

#define LOG_OPERATION_OK 0
#define LOG_OPERATION_FAIL 1

typedef struct
{
    volatile int       status; /**< connection status */
    int                fd;     /**< socket handle */

} s_ais_log_conn;

static s_ais_log_conn sgs_ais_log_server_conn;

static volatile int sg_abort = 0;

int ais_log_wait_connection(s_ais_log_conn *p, s_ais_log_conn *p_new)
{
    struct sockaddr_un addr;
    int fd = 0;
    int rc = LOG_OPERATION_OK;
    socklen_t len = sizeof(addr);

    memset(&addr, 0, sizeof(addr));
    addr.sun_family = AF_UNIX;
    snprintf(addr.sun_path, sizeof(addr.sun_path), "%s", AIS_LOG_SOCKET_PATH);
    if (p->fd < 0) {
        unlink(addr.sun_path);
        fd = socket(AF_UNIX, SOCK_STREAM, 0);
        if (fd < 0) {
            rc = LOG_OPERATION_FAIL;
            goto EXIT_FLAG;
        }

        rc = bind(fd, (struct sockaddr*)&addr, sizeof(addr));
        if (fd < 0) {
            rc = LOG_OPERATION_FAIL;
            goto EXIT_FLAG;
        }
        chmod(addr.sun_path, 0422);

        listen(fd, 100);

        p->fd = fd;
    }

    fd = accept(p->fd, (struct sockaddr*)&addr, &len);
    if (fd == -1)
    {
        rc = LOG_OPERATION_FAIL;
        goto EXIT_FLAG;
    }
    p_new->status = p->status;
    p_new->fd = fd;
    p_new->status = LOG_STATUS_READY;

EXIT_FLAG:

    return rc;
}

int ais_log_rcv_connection(s_ais_log_conn *p)
{
    int rc = -1;

    struct msghdr msg;
    struct iovec iov;
    unsigned int p_size = LOG_MESSAGE_BUFFER_SIZE;
    char p_data[LOG_MESSAGE_BUFFER_SIZE];
    memset(p_data, 0, LOG_MESSAGE_BUFFER_SIZE);

    if (p == NULL )
    {
        goto EXIT_FLAG;
    }

    if (p->status != LOG_STATUS_READY)
    {
        goto EXIT_FLAG;
    }

    memset(&msg, 0, sizeof(msg));

    iov.iov_base = (unsigned int *)p_data;
    iov.iov_len = p_size;
    msg.msg_iov = &iov;
    msg.msg_iovlen = 1;

    msg.msg_control = 0;
    msg.msg_controllen = 0;

    rc = recvmsg(p->fd, &msg, 0);
    if (rc <= 0)
    {
        rc = LOG_OPERATION_FAIL;
        goto EXIT_FLAG;
    }

    if (p_data[0] == AIS_LOG_NOTIFY_STOP)
    {
        sg_abort = 1;
    } else {
        p_data[rc-1] = 0;
        ais_log(AIS_MOD_ID_SERVER, p_data[0] - 0x30, "ais:%s", &p_data[1]);
    }

    rc = LOG_OPERATION_OK;

EXIT_FLAG:

    return rc;
}

void ais_log_connection_close(s_ais_log_conn *p)
{
    if (p) {
        if (p->fd >= 0) {
            shutdown(p->fd, SHUT_RDWR);
            close(p->fd);
            p->fd = -1;
        }
    }
};

void ais_log_struct_init(s_ais_log_conn *p)
{
    memset(p, 0, sizeof(s_ais_log_conn));
    p->fd = -1;
    p->status = LOG_STATUS_INIT;
};

#ifdef CAMERA_UNITTEST
int ais_log_server_main(int argc, char **argv)
#else
int main(int argc, char **argv)
#endif
{
    int rc = 0;
    s_ais_log_conn conn;

    rc = ais_log_init(NULL, "ais_log_server");
    if (rc != LOG_OPERATION_OK) {
        goto EXIT_FLAG_INIT;
    }
    unlink(AIS_LOG_SOCKET_PATH);
    ais_log_struct_init(&sgs_ais_log_server_conn);
    ais_log_struct_init(&conn);

    while (!sg_abort)
    {
        rc = ais_log_wait_connection(&sgs_ais_log_server_conn, &conn);
        if (rc != LOG_OPERATION_OK)
        {
            break;
        }
        rc = ais_log_rcv_connection(&conn);
        if (rc != LOG_OPERATION_OK)
        {
            break;
        }
        ais_log_connection_close(&conn);
    }

    ais_log_connection_close(&sgs_ais_log_server_conn);
    ais_log(AIS_MOD_ID_SERVER, AIS_LOG_LVL_ALWAYS, "finish ais_log_uninitialize");

EXIT_FLAG_INIT:
    ais_log(AIS_MOD_ID_SERVER, AIS_LOG_LVL_ALWAYS,"AIS LOG SERVER EXIT %d", rc);

    return rc;
}