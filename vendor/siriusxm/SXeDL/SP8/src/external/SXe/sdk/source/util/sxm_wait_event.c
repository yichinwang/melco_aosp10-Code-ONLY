/************************************************************************
*                                                                      *
*            SXM_WAIT_EVENT.C                                          *
*            ===================                                       *
*                                                                      *
*                                 Copyright 2013 Sirius XM Radio, Inc. *
*                                                 All Rights Reserved. *
*               Licensed Materials - Property of Sirius XM Radio, Inc. *
*                                                                      *
*    Implementation of wait event                                      *
*                                                                      *
************************************************************************/
#include "sxm_wait_event.h"
#ifndef SDKFILES_STANDALONE_BUILD
#include <util/sxm_noname_internal.h>
#include "sxm_common_internal.h"
#else
#include "sdkfiles.h"
#endif

/***************************************************************************//**
* Initialize of SXMWaitEvent struct
*
* \param[in] ev             - SXMWaitEvent structure for initialization
*
* \return   TRUE            - Initialization is done
*           FALSE           - ev is NULL
*
*******************************************************************************/
BOOL sxm_wait_event_init(SXMWaitEvent *ev) {
    if (ev == NULL)
        return FALSE;    
    sxm_sem_init(&ev->mut, 1);
    sxm_mutex_init(&ev->internalMut, SXM_MUTEX_TYPE_REGULAR);
    ev->state = FALSE;
    return TRUE;
}

/***************************************************************************//**
* Switch SXMWaitEvent to Set state. Now, all call of sxm_wait_event_wait will be locked.
*
* \param[in] ev             - SXMWaitEvent 
*
*
*******************************************************************************/
void sxm_wait_event_set(SXMWaitEvent *ev) {
    if (ev == NULL )
        return;
    LOCK(ev->internalMut);
    if (!ev->state) {
        sxm_sem_wait(&ev->mut);
        ev->state = TRUE;
    }
    UNLOCK(ev->internalMut);
    return;
}

/***************************************************************************//**
* Switch SXMWaitEvent to Release state. Now, all call of sxm_wait_event_wait will not be locked.
* All locked sxm_wait_event_wait call will unlocke
*
* \param[in] ev             - SXMWaitEvent 
*
*
*******************************************************************************/
void sxm_wait_event_release(SXMWaitEvent *ev) {
    if (ev == NULL )
        return;
    LOCK(ev->internalMut);
    if (ev->state) {
        sxm_sem_post(&ev->mut);
        ev->state = FALSE;
    }
    UNLOCK(ev->internalMut);
    return;
}

/***************************************************************************//**
* Wait while event is not be release. If event in Set state, function will be locked.
* If event in Release state, function will immediately finished.
*
* \param[in] ev             - SXMWaitEvent 
*
*******************************************************************************/
void sxm_wait_event_wait(SXMWaitEvent *ev) {
    if (ev == NULL)
        return;
    sxm_sem_wait(&ev->mut);
    sxm_sem_post(&ev->mut);
    return;
}


/***************************************************************************//**
* DeInitialize of SXMWaitEvent struct
*
* \param[in] ev             - SXMWaitEvent structure for initialization
*
*
*******************************************************************************/
void sxm_wait_event_destroy(SXMWaitEvent *ev) {
    if (ev == NULL)
        return;

    sxm_sem_destroy(&ev->mut);
    sxm_mutex_destroy(&ev->internalMut);
}