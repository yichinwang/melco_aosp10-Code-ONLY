/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 * \file sxm_hal_sniffer.c
 * \author Alexander Pylchagin
 * \date 6/29/2018
 * 
 * Sniffer Controller
 * 
 * This file is used for managing sniffer controller as a separate I/O devices
 * in order to provide independent
 *
 ******************************************************************************/
#include "sxm_hal_sniffer.h"

#if defined(SXM_HAL_DYNO_SNIFFER) && (defined(__linux__) || defined(__APPLE__))

#include <stdlib.h>
#include <string.h>
#include <fcntl.h>
#include <errno.h>
#include <sys/types.h>
#include <sys/stat.h>
#include <unistd.h>

/** Single pipe descriptor */
typedef struct {
    /** Device path */
    char fifo_path[SNIFFER_MAX_PATH_LEN];
    /** rx-fifo handle */
    int fifo_fd;
} SnifferPipe;

/** Declares Sniffer instance */
typedef struct {
    /** tx-fifo pip */
    SnifferPipe tx_pipe;
    /** rx-fifo pip */
    SnifferPipe rx_pipe;
    /** Activation state */
    int is_active;
} SnifferInstance;

/** Sniffer instance */
static SnifferInstance gInstance;

/* forward declarations */
static int sn_pipe_open(const char *path, SnifferPipe *pip);
static void sn_pipe_close(SnifferPipe *pip);
static int sn_pipe_write(SnifferPipe *pip, const unsigned char *buffer, size_t pl);

/** Create the pipe-fifo based on the provided path
 * \param[in] path the fifi file name
 * \param[out] pip the pipe descriptor in write-only mode
 * \retval 0 - success, error code otherwise
 */
static int sn_pipe_open(const char *path, SnifferPipe *pip) {
    struct stat st; 
    int rc = 0;
    memset(pip, 0, sizeof(*pip));
    strncpy(&pip->fifo_path[0], path, sizeof(pip->fifo_path) - 1);

    /* check if the file exists */
    if (stat(&pip->fifo_path[0], &st) == 0) {
        if (unlink(&pip->fifo_path[0]) != 0) {
            rc = errno;
        }
    }
    if (rc == 0) {
        /* if doesn't exist, create */
        mode_t uold = umask(0);
        rc = mknod(&pip->fifo_path[0], S_IFIFO | S_IRUSR | S_IWUSR | S_IRGRP | S_IROTH , 0);
        umask(uold);
        if (rc == 0) {
            /* open it for writing */
            pip->fifo_fd = open(&pip->fifo_path[0], O_RDWR | O_NONBLOCK);
            if (pip->fifo_fd == -1) {
                rc = errno;
                /* remove if we failed to open it */
                unlink(path);
            }
        }
        else {
            rc = errno;
        }
    }
    return rc;
}

/** Closes the pipe-fifo
 * \param[in] pip the pipe-fifo instance
 */
static void sn_pipe_close(SnifferPipe *pip) {
    if (pip->fifo_fd != -1) {
        close(pip->fifo_fd);
        pip->fifo_fd = -1;
    }
    if (pip->fifo_path[0] != '\0') {
        unlink(&pip->fifo_path[0]);
    }
    return;
}

/** Puts data into the pipe
 * \param[in] pip the pipe instance
 * \param[in] buffer the data to be put
 * \param[in] pl the size of the data to be put
 * \retval 0 Success
 * \retval -1 - error
 */
static int sn_pipe_write(SnifferPipe *pip, const unsigned char *buffer, size_t pl) {    
    int rc = 0;
    if (gInstance.is_active) {
        const unsigned char *pitr = buffer;
        while (pl > 0) {
            ssize_t wl = write(pip->fifo_fd, pitr, pl);
            if (wl == -1) {
                rc = -1;
                break;
            }
            pl -= wl;
            pitr += wl;
        }
    }
    return rc;
}

/** Initializes the sniffer
 * \param[in] rx_path the Rx pipe path
 * \param[in] tx_path the Tx pipe path\
 * \return error code
 */
int sxm_sniffer_init(const char *rx_path, const char *tx_path) {
    int rc = EFAULT;
    if ((rx_path != NULL) && (tx_path != NULL)) {
        /* init instance */
        memset(&gInstance, 0, sizeof(gInstance));
        /* activate pipe-fifo devices */
        rc = sn_pipe_open(rx_path, &gInstance.rx_pipe);
        if (rc != 0) {
        }
        else {
            rc = sn_pipe_open(tx_path, &gInstance.tx_pipe);
            if (rc == 0) {
                gInstance.is_active = 1;
            }
            else {
                sn_pipe_close(&gInstance.rx_pipe);
                memset(&gInstance, 0, sizeof(gInstance));
            }
        }
    }
    return rc;
}

/** Puts data from the buffer into the Tx pipe
 * \param[in] buffer data to put
 * \param[in] pl size of the data
 * \retval 0 success
 * \retval -1 error
 */
int sxm_sniffer_tx(const void *buffer, size_t pl) {
    return sn_pipe_write(&gInstance.tx_pipe, (const unsigned char*)buffer, pl);
}

/** Puts data from the buffer into the Rx pipe
 * \param[in] buffer data to put
 * \param[in] pl size of the data
 * \retval 0 success
 * \retval -1 error
 */
int sxm_sniffer_rx(const void *buffer, size_t pl) {
    return sn_pipe_write(&gInstance.rx_pipe, (const unsigned char*)buffer, pl);
}

/** Terminates the sniffer */
void sxm_sniffer_term(void) {
    if (gInstance.is_active) {
        sn_pipe_close(&gInstance.rx_pipe);
        sn_pipe_close(&gInstance.tx_pipe);
        memset(&gInstance, 0, sizeof(gInstance));
    }
    return;
}

#endif /* defined(SXM_HAL_DYNO_SNIFFER) && (defined(__linux__) || defined(__APPLE__)) */