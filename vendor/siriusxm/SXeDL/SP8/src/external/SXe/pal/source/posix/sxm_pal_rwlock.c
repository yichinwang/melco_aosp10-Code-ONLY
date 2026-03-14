/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 * \file sxm_pal_rwlock.c
 * \author Alexander Pylchagin
 * \date 1/14/2019
 * 
 * PAL Read-Write Lock Related Implementation
 * 
 ******************************************************************************/
#define _GNU_SOURCE
#include <pthread.h>
#include <errno.h>
#include "sxm_pal_posix.h"

/* rwlock structure implementation */
struct sxm_rwlock_t_ {
    struct sxm_rwlock_t_ *initVal; //!< The sign of the rwlock type if was statically
                                   /// initialized
    struct sxm_rwlock_t_ *next; //!< The next linked instance
    pthread_rwlock_t rwlock; //!< Platform rwlock
};

/** Raw (not-atomic) type declaration */
typedef struct sxm_rwlock_t_* SXMRWLockRaw_t;
/** Defines raw mutex invalid value */
#define SXM_PAL_RWLOCK_RAW_INVALID ((SXMRWLockRaw_t)NULL)

/** \name Read-Write RAW static initializers
 * @{ */
/** Regular read-write lock, mimics #SXM_PAL_RWLOCK_INITIALIZER */
#define SXM_PAL_RWLOCK_RAW_INITIALIZER sxm_pal_atomic_init((SXMRWLockRaw_t)(size_t)0x1)
/** @} */

/** Defines the special mask for the quick check that we do have
 * statically initialized rwlock. Please, refer to:
 * -# #SXM_PAL_RWLOCK_INITIALIZER
 */
#define PAL_RWLOCK_INITIALIZER_CHECK_MASK ((size_t)0x1)

/** Special macro to make a quick check of the statically declared, but not yet initialized
 * rwlock
 * \param[in] _rwl the rwlock instance to check
 */
#define PAL_RWLOCK_IS_STATIC(_rwl) \
    (PAL_RWLOCK_INITIALIZER_CHECK_MASK >= (size_t)(_rwl))

/** Static mutex for the lazy initializers */
static pthread_mutex_t gLazyInitMtx = PTHREAD_MUTEX_INITIALIZER;

/** The dummy instance of the static rwlocks list */
static struct sxm_rwlock_t_ gStaticDummy;

/** This list keeps all statically initialized rwlocks in order to be able
 * to release them thenever it may required.
 */
static SXMRWLockRaw_t gStaticHead = &gStaticDummy;

/** Keeps the tail of the list of statically initialized rwlocks. */
static SXMRWLockRaw_t gStaticTail = &gStaticDummy;

/* Forward declaration(s) */
static SXMPALResultCode pal_rwlock_lazy_init(SXMRWLock_t *rwl, SXMRWLockRaw_t *rwl_raw);
static SXMPALResultCode pal_rwlock_init(SXMRWLockRaw_t *rwl);

/***************************************************************************//**
 * Creates new Read-Write lock.
 *
 * \param[out] rwl rwlock handle
 * 
 * \retval SXM_EPAL_OK Success
 * \retval SXM_EPAL_FAULT NULL Parameter
 * \retval SXM_EPAL_NOMEM failed to allocate memory for internal needs
 * \retval SXM_EPAL_RESOURCE failed to initialize rwlock due to resources
 *******************************************************************************/
SXMPALResultCode sxm_rwlock_init(SXMRWLock_t *rwl) {
    SXMPALResultCode rc;

    if (rwl == NULL) {
        rc = SXM_EPAL_FAULT;
    }
    else {
        SXMRWLockRaw_t rwl_local = sxm_pal_posix_atomic_load_relaxed(rwl);

        rc = pal_rwlock_init(&rwl_local);
        if (rc == SXM_EPAL_OK) {
            sxm_pal_posix_atomic_store_release(rwl, rwl_local);
        }
    }
    return rc;
}

/***************************************************************************//**
 * Destroyers Read-Write lock instance.
 * 
 * \param[in] rwl rwlock instance
 * 
 * \retval SXM_EPAL_OK Success
 * \retval SXM_EPAL_INVAL Invalid handle provided
 * \retval SXM_EPAL_FAULT NULL argument
 * \retval SXM_EPAL_ERROR General error has occurred
 *******************************************************************************/
SXMPALResultCode sxm_rwlock_destroy(SXMRWLock_t *rwl) {
    SXMPALResultCode rc;

    if (rwl == NULL) {
        rc = SXM_EPAL_FAULT;
    }
    else {
        const SXMRWLockRaw_t rwl_local = sxm_pal_posix_atomic_load_consume(rwl);

        if (rwl_local == SXM_PAL_RWLOCK_RAW_INVALID) {
            rc = SXM_EPAL_FAULT;
        }
        else if (PAL_RWLOCK_IS_STATIC(rwl_local) ||
                 ((rwl_local->initVal != SXM_PAL_RWLOCK_RAW_INVALID) &&
                 PAL_RWLOCK_IS_STATIC(rwl_local->initVal)))
        {
            rc = SXM_EPAL_INVAL;
        }
        else if (pthread_rwlock_destroy(&rwl_local->rwlock) == 0) {
            sxm_free(rwl_local);
            rc = SXM_EPAL_OK;
        }
        else {
            rc = SXM_EPAL_ERROR;
        }
    }
    return rc;
}

/***************************************************************************//**
 * Applies the read lock on the Read-Write lock instance
 *
 * \param[in] rwl rwlock instance
 * 
 * \retval SXM_EPAL_OK Success
 * \retval SXM_EPAL_BUSY The resource is busy
 * \retval SXM_EPAL_FAULT NULL argument
 * \retval SXM_EPAL_RESOURCE Failed due to internal resources
 * \retval SXM_EPAL_ERROR General error
 ******************************************************************************/
SXMPALResultCode sxm_rwlock_rdlock(SXMRWLock_t *rwl) {
    SXMPALResultCode rc;

    if (rwl == NULL) {
        rc = SXM_EPAL_FAULT;
    }
    else {
        SXMRWLockRaw_t rwl_local = sxm_pal_posix_atomic_load_consume(rwl);

        if (rwl_local == SXM_PAL_RWLOCK_RAW_INVALID) {
            rc = SXM_EPAL_FAULT;
        }
        else {
            /* At the first step we need to see if the rwlock is the statically
             * initialized one and we need to make a lazy initialization
             */
            rc = PAL_RWLOCK_IS_STATIC(rwl_local) ? pal_rwlock_lazy_init(rwl, &rwl_local) : SXM_EPAL_OK;
            if (rc == SXM_EPAL_OK) {
                const int prc = pthread_rwlock_rdlock(&rwl_local->rwlock);
                switch (prc) {
                    case 0:
                        break;
                    case EINVAL:
                        rc = SXM_EPAL_INVAL;
                        break;
                    case EAGAIN:
                    default:
                        rc = SXM_EPAL_RESOURCE;
                        break;
                }
            }
        }
    }
    return rc;
}

/***************************************************************************//**
 * Applies the write lock on the Read-Write lock instance
 *
 * \param[in] rwl rwlock instance
 * 
 * \retval SXM_EPAL_OK Success
 * \retval SXM_EPAL_FAULT NULL argument
 * \retval SXM_EPAL_RESOURCE Failed due to internal resources
 * \retval SXM_EPAL_DEADLK The deadlock case detected
 * \retval SXM_EPAL_ERROR General error
 ******************************************************************************/
SXMPALResultCode sxm_rwlock_wrlock(SXMRWLock_t *rwl) {
    SXMPALResultCode rc;

    if (rwl == NULL) {
        rc = SXM_EPAL_FAULT;
    }
    else {
        SXMRWLockRaw_t rwl_local = sxm_pal_posix_atomic_load_consume(rwl);

        if (rwl_local == SXM_PAL_RWLOCK_RAW_INVALID) {
            rc = SXM_EPAL_FAULT;
        }
        else {
            /* At the first step we need to see if the rwlock is the statically
             * initialized one and we need to make a lazy initialization
             */
            rc = PAL_RWLOCK_IS_STATIC(rwl_local) ? pal_rwlock_lazy_init(rwl, &rwl_local) : SXM_EPAL_OK;
            if (rc == SXM_EPAL_OK) {
                const int prc = pthread_rwlock_wrlock(&(*rwl)->rwlock);
                switch (prc) {
                    case 0:
                        break;
                    case EDEADLK:
                        rc = SXM_EPAL_DEADLK;
                        break;
                    case EAGAIN:
                    default:
                        rc = SXM_EPAL_RESOURCE;
                        break;
                }
            }
        }
    }
    return rc;
}

/***************************************************************************//**
 * Unlocks the Read-Write instance.
 *
 * \param[in] rwl rwlock instance
 * 
 * \retval SXM_EPAL_OK Success
 * \retval SXM_EPAL_FAULT NULL argument
 * \retval SXM_EPAL_RESOURCE Failed due to internal resources
 * \retval SXM_EPAL_ERROR General error
 ******************************************************************************/
SXMPALResultCode sxm_rwlock_unlock(SXMRWLock_t *rwl) {
    SXMPALResultCode rc;

    if (rwl == NULL) {
        rc = SXM_EPAL_FAULT;
    }
    else {
        SXMRWLockRaw_t rwl_local = sxm_pal_posix_atomic_load_consume(rwl);

        if (rwl_local == SXM_PAL_RWLOCK_RAW_INVALID) {
            rc = SXM_EPAL_FAULT;
        }
        else {
            /* At the first step we need to see if the rwlock is the statically
             * initialized one and we need to make a lazy initialization
             * This section here in order to make the behavior of the regular and
             * statically initialized rwlocks the same even if it's undefined.
             */
            rc = PAL_RWLOCK_IS_STATIC(rwl_local) ? pal_rwlock_lazy_init(rwl, &rwl_local) : SXM_EPAL_OK;
            if (rc == SXM_EPAL_OK) {
                if (pthread_rwlock_unlock(&rwl_local->rwlock) != 0) {
                    rc = SXM_EPAL_RESOURCE;
                }
            }
        }
    }
    return rc;
}

/***************************************************************************//**
 * Creates new the read-write lock.
 *
 * \param[out] rwl rwlock handle
 *
 * \retval SXM_EPAL_OK Success
 * \retval SXM_EPAL_FAULT NULL Parameter
 * \retval SXM_EPAL_NOMEM failed to allocate memory for internal needs
 * \retval SXM_EPAL_RESOURCE failed to initialize rwlock due to resources
 ******************************************************************************/
static SXMPALResultCode pal_rwlock_init(SXMRWLockRaw_t *rwl) {
    SXMPALResultCode rc;
    SXMRWLockRaw_t prwl = (SXMRWLockRaw_t)sxm_calloc(1, sizeof(struct sxm_rwlock_t_));
    if (prwl == (SXMRWLockRaw_t)NULL) {
        rc = SXM_EPAL_NOMEM;
    }
    else if (pthread_rwlock_init(&prwl->rwlock, NULL) != 0) {
        /* Release the memory */
        sxm_free(prwl);
        rc = SXM_EPAL_RESOURCE;
    }
    else {
        *rwl = prwl;
        rc = SXM_EPAL_OK;
    }
    return rc;
}

/***************************************************************************//**
 * Performs the lazy and protected initialization of the read-write lock
 *
 * \param[in] rwl rwlock instance
 * \param[in,out] rwl_raw the raw pointer to the rwlock instance
 * 
 * \retval SXM_EPAL_OK Success
 * \retval SXM_EPAL_RESOURCE Failed due to internal resources
 * \retval SXM_EPAL_ERROR General error
 *******************************************************************************/
static SXMPALResultCode pal_rwlock_lazy_init(SXMRWLock_t *rwl, SXMRWLockRaw_t *rwl_raw) {
    SXMPALResultCode rc;
    if (pthread_mutex_lock(&gLazyInitMtx) == 0) {
        /* Due to any race condition the value kept by the mtx can be changed
         * since the place where it was checked. Thus, let's try to do check
         * again and initialize based of the type is requested
         */
        if (SXM_PAL_RWLOCK_RAW_INITIALIZER == *rwl_raw) {
            rc = SXM_EPAL_OK;
        } 
        else if (SXM_PAL_RWLOCK_RAW_INVALID == *rwl_raw) {
            /* Seems like something happened and the rwlock was removed,
             * thus, we just need to give up and let it be so
             */
            rc = SXM_EPAL_ERROR;
        }
        else {
            /* Seems like the rwlock was initialized and we can say
             * that it's ready to be used.
             */
            rc = SXM_EPAL_INVAL;
        }

        if (rc == SXM_EPAL_OK) {
            SXMRWLockRaw_t newRwlock;
            rc = pal_rwlock_init(&newRwlock);
            if (rc == SXM_EPAL_OK) {
                /* store the initial value to be used as
                 * the sign of the statically initalized 
                 * mutex
                 */
                newRwlock->initVal = *rwl_raw;
                /* Put the mutex into the list */
                gStaticTail->next = newRwlock;
                gStaticTail = newRwlock;
                /* populate the rwlock instance */
                sxm_pal_posix_atomic_store_release(rwl, newRwlock);
                /* activate the hook */
                sxm_pal_posix_exit_hook_activate();
                /* populate the local copy */

                *rwl_raw =newRwlock;
            }
        }
        else if (rc == SXM_EPAL_INVAL) {
            /* Already initialized */
            rc = SXM_EPAL_OK;
        }
        pthread_mutex_unlock(&gLazyInitMtx);
    }
    else {
        rc = SXM_EPAL_RESOURCE;
    }
    return rc;
}

/***************************************************************************//**
 * This function is used by the PAL in order to release some resource allocated
 * by the PAL Read-Write Lock implementation.
 * \warning the function does not restore the state of already initialized rwlocks
 * and as result the rwlocks which have been uninitialized after that cannot be
 * safely used.
 *
 * \retval SXM_EPAL_OK Success
 * \retval SXM_EPAL_RESOURCE Failed due to internal resources
 *******************************************************************************/
SXMPALResultCode sxm_pal_posix_rwlock_release(void) {
    SXMPALResultCode rc;
    /* Remove all statically initiallized rwlocks */
    if (pthread_mutex_lock(&gLazyInitMtx) == 0) {
        if (gStaticHead != gStaticTail) {
            SXMRWLockRaw_t pItr = gStaticHead->next; /* skip the dummy */
            /* Remove all statically initiallized mutex's */
            while (pItr != SXM_PAL_RWLOCK_RAW_INVALID) {
                SXMRWLockRaw_t toRemove = pItr;
                pItr = pItr->next; /* Move to the next item */
                pthread_rwlock_destroy(&toRemove->rwlock); /* Destroy the mutex */
                sxm_free(toRemove);
            }
            gStaticHead = gStaticTail = &gStaticDummy;
        }
        rc = SXM_EPAL_OK;
    }
    else {
        rc = SXM_EPAL_RESOURCE;
    }
    return rc;
}
