/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
 * \file sxm_pal.c
 * \author Alexander Pylchagin
 * \date 11/17/2018
 * 
 * PAL Generic API
 * 
 *******************************************************************************/

#include <stdlib.h>
#include <pthread.h>
#include "sxm_pal_posix.h"

/** The exit handler once-like initialization */
static pthread_once_t gAtExitOnce = PTHREAD_ONCE_INIT;

/* forward declarations */
static void pal_atexit_handler(void);
static void pal_atexit_handler_set_once(void);

/***************************************************************************//**
* This function allows to control or inquiry the PAL instance for the various
* needs. Each PAL implementation may support different configuration options.
*
* Each command can come with own parameter. Depending on its functionality
* the parameter can be either input or output, or both.
*
* \param[in] cmd the control command
* \param[in,out] param corresponding parameter for the command.
*******************************************************************************/
SXMPALResultCode sxm_pal_control(SXMPALCtlCommand cmd, SXMPALCtlParam *param) {
    SXMPALResultCode rc = SXM_EPAL_UNSUPPORTED;
    switch (cmd) {
        case SXM_PAL_CMD_ACUIRE: {
            /* nothing to do for now */
            rc = SXM_EPAL_OK;
        }
        break;
        case SXM_PAL_CMD_RELEASE: {
            /* nothing to do for now */
            rc = SXM_EPAL_OK;
        }
        break;
        case SXM_PAL_CMD_MEM_STAT: {
            if (param != NULL) {
                rc = sxm_pal_posix_mem_stat(&param->memStat.totalBlocks,
                                            &param->memStat.totalSize,
                                            &param->memStat.maxBlocks,
                                            &param->memStat.maxSize);
            }
            else {
                rc = SXM_EPAL_FAULT;
            }
        }
        break;
        case SXM_PAL_CMD_MEM_FILE_LOG: {
            if (param != NULL) {
                rc = sxm_pal_posix_mem_dump(param->pMemFileLog);
            }
            else {
                rc = SXM_EPAL_FAULT;
            }
        }
        break;
        default: {
            rc = SXM_EPAL_UNSUPPORTED;
        }
        break;
    }
    return rc;
}

/***************************************************************************//**
 * The function to be called to hanle the PAL resources related to the statically
 * initialized data like miutex's or rwlocks
 *******************************************************************************/
static void pal_atexit_handler(void) {
    sxm_pal_posix_mutex_release();
    sxm_pal_posix_rwlock_release();
    return;
}

/***************************************************************************//**
 * The function to be called under the control of the once-like initialization
 * to set the at-exit handler
 *******************************************************************************/
static void pal_atexit_handler_set_once(void) {
    atexit(&pal_atexit_handler);
    return;
}

/***************************************************************************//**
* The function activates the at-exit handler for that particular implementation
* in order to release acquired resources. This function should be called as the
* lazy method to set-up the at-exit hook whenever the PAL implementation decides
* that it acuires some resources which should be released at exit.
*******************************************************************************/
void sxm_pal_posix_exit_hook_activate(void) {
    pthread_once(&gAtExitOnce, &pal_atexit_handler_set_once);
    return;
}
