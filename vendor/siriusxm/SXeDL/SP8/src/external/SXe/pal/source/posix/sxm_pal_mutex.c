/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 * \file sxm_pal_mutex.c
 * \author Alexander Pylchagin
 * \date 12/05/2018
 * 
 * PAL Mutex Related Implementation
 * 
 ******************************************************************************/
#define _GNU_SOURCE
#include <pthread.h>
#include <errno.h>
#include "sxm_pal_posix.h"

/* mutex structure implementation */
struct sxm_mutex_t_ {
    struct sxm_mutex_t_ *initVal; //!< The sign of the mutex type if was statically
                                  /// initialized
    struct sxm_mutex_t_ *next; //!< Pointer to the next linked item
                               /// for the statically initialized mutex
    pthread_mutex_t mutex; //!< Platform mutex
#if (SXM_PAL_THREAD_STATS != 0) && (SXM_PAL_MUTEX_STATS != 0)
    SXMThread_t tid; //!< The owner thread
#endif
};

/** Raw (not-atomic) type declaration */
typedef struct sxm_mutex_t_* SXMMutexRaw_t;
/** Defines raw mutex invalid value */
#define SXM_PAL_MUTEX_RAW_INVALID ((SXMMutexRaw_t)NULL)

/** \name Mutex RAW static initializers
 * \note This values is used for the raw pointers, but they have to be
 * ion sync with the public values.
 * @{ */
/** Regular mutex, mimics #SXM_PAL_MUTEX_INITIALIZER */
#define SXM_PAL_MUTEX_RAW_INITIALIZER ((SXMMutexRaw_t)(size_t)0x1)

/** Recursive mutex, mimics #SXM_PAL_RECURSIVE_MUTEX_INITIALIZER */
#define SXM_PAL_RECURSIVE_MUTEX_RAW_INITIALIZER ((SXMMutexRaw_t)(size_t)0x2)

/** Error-check mutex, mimics #SXM_PAL_ERROCHECK_MUTEX_INITIALIZER */
#define SXM_PAL_ERROCHECK_MUTEX_RAW_INITIALIZER ((SXMMutexRaw_t)(size_t)0x4)
/** @} */

/** Defines the special mask for the quick check that we do have
 * statically initialized mutex. Please, refer to:
 * -# #SXM_PAL_MUTEX_INITIALIZER
 * -# #SXM_PAL_RECURSIVE_MUTEX_INITIALIZER
 * -# #SXM_PAL_ERROCHECK_MUTEX_INITIALIZER
 */
#define PAL_MUTEX_INITIALIZER_CHECK_MASK (size_t)((size_t)0x1 | (size_t)0x2 | (size_t)0x4)

/** Special macro to make a quick check of the statically declared, but not yet initialized
 * mutex
 * \param[in] _mtx the mutex instance to check
 */
#define PAL_MUTEX_IS_STATIC(_mtx) \
    (PAL_MUTEX_INITIALIZER_CHECK_MASK >= (size_t)(_mtx))

/** Static mutex for the lazy initializers. Also it's used as first dummy
 * element of the list to do not make extra check during creation
 */
static struct sxm_mutex_t_ gLazyInitMtx = {SXM_PAL_MUTEX_RAW_INVALID,
                                           SXM_PAL_MUTEX_RAW_INVALID,
                                           PTHREAD_MUTEX_INITIALIZER
#if (SXM_PAL_THREAD_STATS != 0) && (SXM_PAL_MUTEX_STATS != 0)
                                         , SXM_PAL_THREAD_INVALID
#endif
                                           };

/** This list keeps all statically initialized mutexes in order to be able
 * to release them whenever it may required.
 */
static SXMMutexRaw_t gStaticHead = &gLazyInitMtx;

/** Keeps the tail of the list of statically initialized mutexes. */
static SXMMutexRaw_t gStaticTail = &gLazyInitMtx;

/* Forward declaration */
static SXMPALResultCode pal_mutex_lazy_init(SXMMutex_t *mtx, SXMMutexRaw_t *mtx_raw);
static SXMPALResultCode pal_mutex_init(SXMMutexRaw_t *mtx, SXMMutexType type);

/***************************************************************************//**
 * Creates new mutex.
 *
 * \param[out] mtx mutex handle
 * \param[in] type mutex type
 * 
 * \retval SXM_EPAL_OK Success
 * \retval SXM_EPAL_FAULT NULL Parameter
 * \retval SXM_EPAL_NOMEM Failed to allocate memory for internal needs
 * \retval SXM_EPAL_RESOURCE Failed to initialize mutex due to resources
 *
 *******************************************************************************/
SXMPALResultCode sxm_mutex_init(SXMMutex_t *mtx, SXMMutexType type) {
    SXMPALResultCode rc;

    if (mtx == NULL) {
        rc = SXM_EPAL_FAULT;
    }
    else {
        SXMMutexRaw_t mtx_local = sxm_pal_posix_atomic_load_relaxed(mtx);

        rc = pal_mutex_init(&mtx_local, type);
        if (rc == SXM_EPAL_OK) {
            sxm_pal_posix_atomic_store_release(mtx, mtx_local);
        }
    }
    return rc;
}

/***************************************************************************//**
 * Destroyers mutex.
 * 
 * \param[in] mtx mutex instance
 * 
 * \retval SXM_EPAL_OK Success
 * \retval SXM_EPAL_INVAL Invalid handle provided
 * \retval SXM_EPAL_FAULT NULL argument
 * \retval SXM_EPAL_ERROR General error has occurred
 *******************************************************************************/
SXMPALResultCode sxm_mutex_destroy(SXMMutex_t *mtx) {
    SXMPALResultCode rc;

    if (mtx == NULL) {
        rc = SXM_EPAL_FAULT;
    }
    else {
        const SXMMutexRaw_t mtx_local = sxm_pal_posix_atomic_load_consume(mtx);

        if (mtx_local == SXM_PAL_MUTEX_RAW_INVALID) {
            rc = SXM_EPAL_FAULT;
        }
        else if (PAL_MUTEX_IS_STATIC(mtx_local) ||
            (PAL_MUTEX_IS_STATIC(mtx_local->initVal) &&
            (mtx_local->initVal != SXM_PAL_MUTEX_RAW_INVALID)))
        {
            rc = SXM_EPAL_INVAL;
        }
        else if (pthread_mutex_destroy(&mtx_local->mutex) == 0) {
            sxm_free(mtx_local);
            rc = SXM_EPAL_OK;
        }
        else {
            rc = SXM_EPAL_ERROR;
        }
    }
    return rc;
}

/***************************************************************************//**
 * Locks the mutex.
 * \note The function shall guarantees that if it exists either the mutex
 *       locked or some error has occurred.
 * \note If the mutex is statically initialized and not created yet – the function
 *       creates it prior to perform the lock.
 *
 * \param[in] mtx mutex instance
 * 
 * \retval SXM_EPAL_OK Success
 * \retval SXM_EPAL_FAULT NULL argument
 * \retval SXM_EPAL_RESOURCE Failed due to internal resources
 * \retval SXM_EPAL_DEADLK The mutex already owned by this thread (for non-recursive)
 * \retval SXM_EPAL_ERROR General error
 *******************************************************************************/
SXMPALResultCode sxm_mutex_lock(SXMMutex_t *mtx) {
    SXMPALResultCode rc;

    if (mtx == NULL) {
        rc = SXM_EPAL_FAULT;
    }
    else {
        SXMMutexRaw_t mtx_local = sxm_pal_posix_atomic_load_consume(mtx);

        if (mtx_local == SXM_PAL_MUTEX_RAW_INVALID) {
            rc = SXM_EPAL_FAULT;
        }
        else {
            /* At the first step we need to see if the mutex is the statically
             * initialized one and we need to make a lazy initialization
             */
            rc = PAL_MUTEX_IS_STATIC(mtx_local) ? pal_mutex_lazy_init(mtx, &mtx_local) : SXM_EPAL_OK;
            if (rc == SXM_EPAL_OK) {
                const int prc = pthread_mutex_lock(&mtx_local->mutex);
                switch (prc) {
                    case 0:
#if (SXM_PAL_THREAD_STATS != 0) && (SXM_PAL_MUTEX_STATS != 0)
                        mtx_local->tid = sxm_thread_self();
#endif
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
 * Unlocks the mutex.
 * \note If the mutex is statically initialized and not created yet – the function
*        creates it prior to perform the unlock.
 * \param[in] mtx mutex instance
 * 
 * \retval SXM_EPAL_OK Success
 * \retval SXM_EPAL_FAULT NULL argument
 * \retval SXM_EPAL_RESOURCE Failed due to internal resources
 * \retval SXM_EPAL_ERROR General error
 *******************************************************************************/
SXMPALResultCode sxm_mutex_unlock(SXMMutex_t *mtx) {
    SXMPALResultCode rc;

    if (mtx == NULL) {
        rc = SXM_EPAL_FAULT;
    }
    else {
        SXMMutexRaw_t mtx_local = sxm_pal_posix_atomic_load_consume(mtx);

        if (mtx_local == SXM_PAL_MUTEX_RAW_INVALID) {
            rc = SXM_EPAL_FAULT;
        }
        else {
            /* At the first step we need to see if the mutex is the statically
             * initialized one and we need to make a lazy initialization.
             * This section here in order to make the behavior of the regular and
             * statically initialized mutexes the same even if it's undefined.
             */
            rc = PAL_MUTEX_IS_STATIC(mtx_local) ? pal_mutex_lazy_init(mtx, &mtx_local) : SXM_EPAL_OK;
            if (rc == SXM_EPAL_OK) {
                int prc;
#if (SXM_PAL_THREAD_STATS != 0) && (SXM_PAL_MUTEX_STATS != 0)
                mtx_local->tid = SXM_PAL_THREAD_INVALID; /* Invalidate */
#endif
                prc = pthread_mutex_unlock(&mtx_local->mutex);
                if (prc != 0) {
                    rc = SXM_EPAL_RESOURCE;
                }
            }
        }
    }
    return rc;
}

/***************************************************************************//**
 * Tries to lock the mutex.
 * \note If the mutex is statically initialized and not created yet – the function
 *       creates it prior to perform the try-lock.
 *
 * \param[in] mtx mutex instance
 * 
 * \retval SXM_EPAL_OK Success
 * \retval SXM_EPAL_BUSY The resource is busy
 * \retval SXM_EPAL_FAULT NULL argument
 * \retval SXM_EPAL_RESOURCE Failed due to internal resources
 * \retval SXM_EPAL_ERROR General error
 *******************************************************************************/
SXMPALResultCode sxm_mutex_trylock(SXMMutex_t *mtx) {
    SXMPALResultCode rc;

    if (mtx == NULL) {
        rc = SXM_EPAL_FAULT;
    }
    else {
        SXMMutexRaw_t mtx_local = sxm_pal_posix_atomic_load_consume(mtx);

        if (mtx_local == SXM_PAL_MUTEX_RAW_INVALID) {
            rc = SXM_EPAL_FAULT;
        }
        else {
            /* At the first step we need to see if the mutex is the statically
             * initialized one and we need to make a lazy initialization
             */
            rc = PAL_MUTEX_IS_STATIC(mtx_local) ? pal_mutex_lazy_init(mtx, &mtx_local) : SXM_EPAL_OK;
            if (rc == SXM_EPAL_OK) {
                const int prc = pthread_mutex_trylock(&mtx_local->mutex);
                switch (prc) {
                    case 0:
#if (SXM_PAL_THREAD_STATS != 0) && (SXM_PAL_MUTEX_STATS != 0)
                        mtx_local->tid = sxm_thread_self();
#endif
                        break;
                    case EBUSY:
                        rc = SXM_EPAL_BUSY;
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
 * Creates new mutex.
 *
 * \param[out] mtx mutex handle
 * \param[in] type mutex type
 *
 * \retval SXM_EPAL_OK Success
 * \retval SXM_EPAL_FAULT NULL Parameter
 * \retval SXM_EPAL_NOMEM failed to allocate memory for internal needs
 * \retval SXM_EPAL_RESOURCE failed to initialize mutex due to resources
 *******************************************************************************/
static SXMPALResultCode pal_mutex_init(SXMMutexRaw_t *mtx, SXMMutexType type) {
    SXMPALResultCode rc = SXM_EPAL_RESOURCE;
    int mtx_type;
    pthread_mutexattr_t attrs;
    switch (type) {
        case SXM_MUTEX_TYPE_REGULAR:
            mtx_type = PTHREAD_MUTEX_NORMAL;
            break;
        case SXM_MUTEX_TYPE_RECURSIVE:
            mtx_type = PTHREAD_MUTEX_RECURSIVE;
            break;
        case SXM_MUTEX_TYPE_ERRORCHECK:
            mtx_type = PTHREAD_MUTEX_ERRORCHECK;
            break;
        default:
            mtx_type = PTHREAD_MUTEX_DEFAULT;
            break;
    }
    if (pthread_mutexattr_init(&attrs) == 0) {
        if (pthread_mutexattr_settype(&attrs, mtx_type) == 0) {
            SXMMutexRaw_t pmtx = (SXMMutexRaw_t)sxm_calloc(1, sizeof(struct sxm_mutex_t_));
            if (pmtx == (SXMMutexRaw_t)NULL) {
                rc = SXM_EPAL_NOMEM;
            }
            else if (pthread_mutex_init(&pmtx->mutex, &attrs) != 0) {
                /* Release the memory */
                sxm_free(pmtx);
                rc = SXM_EPAL_RESOURCE;
            }
            else {
                *mtx = pmtx;
                rc = SXM_EPAL_OK;
            }
        }
        pthread_mutexattr_destroy(&attrs);
    }
    return rc;
}

/***************************************************************************//**
 * Performs the lazy and protected initialization of the mutex
 *
 * \param[in] mtx mutex instance
 * \param[in] mtx_raw the mutex raw pointer
 * 
 * \retval SXM_EPAL_OK Success
 * \retval SXM_EPAL_RESOURCE Failed due to internal resources
 * \retval SXM_EPAL_ERROR General error
 *******************************************************************************/
static SXMPALResultCode pal_mutex_lazy_init(SXMMutex_t *mtx, SXMMutexRaw_t *mtx_raw) {
    SXMPALResultCode rc;
    if (pthread_mutex_lock(&gLazyInitMtx.mutex) == 0) {
        SXMMutexType mtxType = SXM_MUTEX_TYPE_REGULAR;
        /* reload the content to make sure we know the latest value
         * of the mutex and corresponding memory
         */
        *mtx_raw = sxm_pal_posix_atomic_load_consume(mtx);
        /* Check the type of the mutex the caller wishes to create using
         * the special pre-defined values
         */
        if (SXM_PAL_MUTEX_RAW_INITIALIZER == *mtx_raw) {
            mtxType = SXM_MUTEX_TYPE_REGULAR;
            rc = SXM_EPAL_OK;
        } 
        else if (SXM_PAL_RECURSIVE_MUTEX_RAW_INITIALIZER == *mtx_raw) {
            mtxType = SXM_MUTEX_TYPE_RECURSIVE;
            rc = SXM_EPAL_OK;
        }
        else if (SXM_PAL_ERROCHECK_MUTEX_RAW_INITIALIZER == *mtx_raw) {
            mtxType = SXM_MUTEX_TYPE_ERRORCHECK;
            rc = SXM_EPAL_OK;
        }
        else if (SXM_PAL_MUTEX_RAW_INVALID == *mtx_raw) {
            /* Seems like something happened and the mutex was removed,
             * thus, we just need to give up and let it be so
             */
            rc = SXM_EPAL_ERROR;
        }
        else {
            /* Seems like the mutex was initialized and we can say
             * that it's ready to be used.
             */
            rc = SXM_EPAL_INVAL;
        }

        if (rc == SXM_EPAL_OK) {
            SXMMutexRaw_t newMtx;
            rc = pal_mutex_init(&newMtx, mtxType);
            if (rc == SXM_EPAL_OK) {
                /* store the initial value to be used as the sign of
                 * the statically initialized mutex
                 */
                newMtx->initVal = *mtx_raw;
                /* Put the mutex into the list */
                gStaticTail->next = newMtx;
                gStaticTail = newMtx;
                /* populate the mutex instance */
                sxm_pal_posix_atomic_store_release(mtx, newMtx);
                /* activate the hook */
                sxm_pal_posix_exit_hook_activate();
                /* populate the local copy */
                *mtx_raw = newMtx;
            }
        }
        else if (rc == SXM_EPAL_INVAL) {
            /* Already initialized */
            rc = SXM_EPAL_OK;
        }
        pthread_mutex_unlock(&gLazyInitMtx.mutex);
    }
    else {
        rc = SXM_EPAL_RESOURCE;
    }
    return rc;
}

/***************************************************************************//**
 * This function is used by the PAL in order to release some resource allocated
 * by the PAL Mutex implementation.
 * \warning the function does not restore the state of already initialized mutex's
 * and as result the mutex's which have been uninitialized after that cannot be
 * safely used.
 *
 * \retval SXM_EPAL_OK Success
 * \retval SXM_EPAL_RESOURCE Failed due to internal resources
 *******************************************************************************/
SXMPALResultCode sxm_pal_posix_mutex_release(void) {
    SXMPALResultCode rc;
    if (pthread_mutex_lock(&gLazyInitMtx.mutex) == 0) {
        if (gStaticHead != gStaticTail) {
            SXMMutexRaw_t pItr = gStaticHead->next; /* skip the dummy */
            /* Remove all statically initialized mutex's */
            while (pItr != (SXMMutexRaw_t)NULL) {
                SXMMutexRaw_t toRemove = pItr;
                pItr = pItr->next; /* Move to the next item */
                pthread_mutex_destroy(&toRemove->mutex); /* Destroy the mutex */
                sxm_free(toRemove);
            }
            gStaticHead = gStaticTail = &gLazyInitMtx;
        }
        pthread_mutex_unlock(&gLazyInitMtx.mutex);
        rc = SXM_EPAL_OK;
    }
    else {
        rc = SXM_EPAL_RESOURCE;
    }
    return rc;
}
