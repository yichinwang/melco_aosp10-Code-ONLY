/************************************************************************
*                                                                      *
*            SXM_PARALLEL_MALLOC.C                                     *
*            ===================                                       *
*                                                                      *
*                                 Copyright 2013 Sirius XM Radio, Inc. *
*                                                 All Rights Reserved. *
*               Licensed Materials - Property of Sirius XM Radio, Inc. *
*                                                                      *
*    Implementation of parallel malloc                                 *
*                                                                      *
************************************************************************/
#include "sxm_parallel_malloc.h"
#include "util/sxm_wait_event.h"
#ifndef SDKFILES_STANDALONE_BUILD
#include <util/sxm_noname_internal.h>
#include "sxm_common_internal.h"
#else
#include "sdkfiles.h"
#endif

static SXMWaitEvent ev;
static uint malloc_count = 0;
static uint waiters_count = 0;
static SXMMutex_t locker = SXM_PAL_MUTEX_INITIALIZER;

/***************************************************************************//**
* This function allocate buffers in multithreading app 
* and waiting that memory from another thread will be free if this need.
* If need allocate more one buffer, functions allocation all buffers or not allocating any one
*
* \param[in] sizes          - array of buffers sizes
* \param[in] count          - count of buffers
* \param[in/out] out_bufs   - array of points to allocated buffers
*
* \return   SXM_E_OK        - allocation is done.
*           SXM_E_FAULT     - pointer to sizes or out_bufs is NULL
*           SXM_E_NOMEM     - no free memory for buffers
*
*******************************************************************************/
int sxm_parallel_malloc(uint* sizes, uint count, void** out_bufs) {
    uint i, q;
    int local_malloc_count = 0;
    if (sizes == NULL || out_bufs == NULL) {
        return SXM_E_FAULT;
    }
    LOCK(locker);
    if (malloc_count == 0 && waiters_count == 0 && count > 0) {
        sxm_wait_event_init(&ev);
    }
    for (i = 0; i < count; i++) {
        void** buf = &out_bufs[i];
        while (*buf == NULL) {
            *buf = sxe_malloc(sizes[i]);
            if (*buf != NULL) {
                sxm_wait_event_set(&ev);
                local_malloc_count++;
            }
            else if (malloc_count == 0) {
                for (q = 0; q < i; q++) {
                    sxe_free(out_bufs[q]);
                }
                if (waiters_count == 0) {
                    sxm_wait_event_destroy(&ev);
                }
                UNLOCK(locker);
                return SXM_E_NOMEM;
            }
            if (*buf == NULL) {
                waiters_count++;
                UNLOCK(locker);
                sxm_wait_event_wait(&ev);
                LOCK(locker);
                waiters_count--;
            }
        }
    }
    malloc_count += local_malloc_count;
    UNLOCK(locker);    
    return SXM_E_OK;
}

/***************************************************************************//**
* This function free memory and unblock waiting in sxm_parallel_malloc if need
*
* \param[out] buf           - buffer for free
*
* \return   SXM_E_OK        - free is done.
*           SXM_E_FAULT     - pointer to buf is NULL
*
*******************************************************************************/
int sxm_parallel_free(void *buf) {
    if (buf != NULL) {
        LOCK(locker);
        sxe_free(buf);
        malloc_count--;
        sxm_wait_event_release(&ev);
        if (waiters_count == 0 && malloc_count == 0) {
            sxm_wait_event_destroy(&ev);
        }
        UNLOCK(locker);
        return SXM_E_OK;
    }
    return SXM_E_FAULT;
}