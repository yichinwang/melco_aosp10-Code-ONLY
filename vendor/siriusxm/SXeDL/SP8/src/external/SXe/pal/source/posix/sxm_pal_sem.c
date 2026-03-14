/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
 * \file sxm_pal_sem.c
 * \author Alexander Pylchagin
 * \date 11/17/2018
 * \brief This section provides porting layer for semaphores.
 * 
 * The #SXM_PAL_SEM_MONOTONIC allows to use monotonic semaphore in all platform
 * where it's possible.
 * 
 *******************************************************************************/
#define _GNU_SOURCE
#include <pthread.h>
#include <string.h>
#include <errno.h>
#if defined(WIN32)
#   include <sys/timeb.h>
#endif
#include "sxm_pal_posix.h"

/** Platform specific definition for \ref SXMSem_t */
struct sxm_sem_t_ {
    pthread_mutex_t mutex; //!< Controlling mutex
    pthread_condattr_t cond_attr; //!< Condition variable attributes
    pthread_cond_t cond; //!< Condition variable
    unsigned int value; //!< Current value
    unsigned int waiters; //!< Number of waiters
};

/***************************************************************************//**
* This function returns timeout.
*
* \param[out] pTO pointer to timeout structure which will get populated.
* \param[in] timeoutMillisec desired timeout in milliseconds
* 
* \return 0 in case of success, -1 in case of error
*
*******************************************************************************/
static int get_timeout_ms(struct timespec *pTO, unsigned int timeoutMillisec)
{
    int result;
    struct timespec timeo;
#if defined(__APPLE__)
    timeo.tv_sec = timeoutMillisec / SXM_PAL_MILLISEC_PER_SEC;
    timeo.tv_nsec = (timeoutMillisec % SXM_PAL_MILLISEC_PER_SEC) * SXM_PAL_NANOSEC_PER_MILLISEC;
    result = 0;
#else /* defined(__APPLE__) */
#if defined(WIN32)
    // Windows PTHREAD implementation has no support of monotonic cond-wait
    // thus, the code should use real time clock
 
    struct _timeb currSysTime;
    //Uses _ftime_s() function because of pthread-win32 lib also used it
    //in realisation of sem_timedwait()/ptw32_relmillisecs() function
#if defined(__MINGW32__) || defined(__MINGW64__)
    _ftime( &currSysTime );
    result = (errno == 0) ? 0 : -1;
#else
    result = _ftime_s( &currSysTime );
#endif
    if (result == 0) {
        timeo.tv_sec = currSysTime.time + (timeoutMillisec / SXM_PAL_MILLISEC_PER_SEC);
        timeo.tv_nsec = (currSysTime.millitm + timeoutMillisec % SXM_PAL_MILLISEC_PER_SEC) * SXM_PAL_NANOSEC_PER_MILLISEC;
    }
    else {
        memset(&timeo, 0, sizeof(timeo));
    }

#else  /* ! WIN32 start */

#if SXM_PAL_SEM_MONOTONIC
    result = clock_gettime(CLOCK_MONOTONIC, &timeo);
#else
    result = clock_gettime(CLOCK_REALTIME, &timeo);
#endif
    if (result == 0) {
        timeo.tv_sec += (time_t)(timeoutMillisec / SXM_PAL_MILLISEC_PER_SEC);
        timeo.tv_nsec += (long)((timeoutMillisec % SXM_PAL_MILLISEC_PER_SEC) * SXM_PAL_NANOSEC_PER_MILLISEC);
    }
    else {
        memset(&timeo, 0, sizeof(timeo));
    }

#endif /* ! WIN32 end */

    if (timeo.tv_nsec >= SXM_PAL_NANOSEC_PER_SEC) {
        timeo.tv_sec += timeo.tv_nsec / SXM_PAL_NANOSEC_PER_SEC;
        timeo.tv_nsec = timeo.tv_nsec % (long)SXM_PAL_NANOSEC_PER_SEC;
    }
#endif /* defined(__APPLE__) */
    *pTO = timeo;
    return result;
}

/***************************************************************************//**
 * Creates a new semaphore.
 *
 * \param[out] pSem semaphore handle as the result in the case of success
 * \param[in] initValue semaphore init value
 * 
 * \retval SXM_EPAL_OK Success
 * \retval SXM_EPAL_FAULT NULL Parameter
 * \retval SXM_EPAL_NOMEM failed to allocate memory for internal needs
 * \retval SXM_EPAL_RESOURCE failed to initialize semaphore due to resources
 *
 *******************************************************************************/
SXMPALResultCode sxm_sem_init(SXMSem_t *pSem, unsigned int initValue) {
    SXMPALResultCode rc = SXM_EPAL_RESOURCE;
    if (pSem == NULL) {
        rc = SXM_EPAL_FAULT;
    }
    else {
        struct sxm_sem_t_ *pRet = (struct sxm_sem_t_ *)sxm_calloc(1, sizeof(struct sxm_sem_t_));
        if (pRet == NULL) {
            rc = SXM_EPAL_NOMEM;
        }
        else {
            pthread_mutexattr_t tMutexAttr;
            int status;

            pRet->value = initValue;
            pRet->waiters = 0U;

            // Initialize the mutex attr
            pthread_mutexattr_init(&tMutexAttr);

            // Set the type explicitly to NORMAL since the DEFAULT behavior
            // is undefined.
            pthread_mutexattr_settype(&tMutexAttr, PTHREAD_MUTEX_NORMAL);
            // Initialize mutex used for condition variable.
            status = pthread_mutex_init(&pRet->mutex, &tMutexAttr);
            pthread_mutexattr_destroy(&tMutexAttr);

            if (status == 0) {
                pthread_condattr_init(&pRet->cond_attr);
#if !defined(WIN32) && !defined(__APPLE__) && !(defined(__ANDROID_API__) && __ANDROID_API__ < 21)
                // Set the clock attribute of a condition-variable attribute object.
                status = pthread_condattr_setclock(&pRet->cond_attr, CLOCK_MONOTONIC);
                if (status != 0) {
                    pthread_condattr_destroy(&pRet->cond_attr);
                    pthread_mutex_destroy(&pRet->mutex);
                }
                else
#endif
                {
                    // Initialize condition variable
                    status = pthread_cond_init(&pRet->cond, &pRet->cond_attr);
                    if (status == 0) {
                        rc = SXM_EPAL_OK;
                    }
                    else {
                        pthread_condattr_destroy(&pRet->cond_attr);
                        pthread_mutex_destroy(&pRet->mutex);
                    }
                }
            }
            if (rc != SXM_EPAL_OK) {
                sxm_free(pRet);
            }
            else {
                *pSem = pRet;
            }
        }
    }
    return rc;
}

/***************************************************************************//**
 * Destroyers semaphore.
 * 
 * \warning The caller must be sure that the function is called while no other
 *          thread is pending on that semaphore. In case of calling it for the
 *          used semaphore the behavior is undefined and highly depends on the
 *          how the system handles this situation. This restriction came from the
 *          POXIS where destruction of semaphore causes undefined behavior.
 *
 * \param[in] pSem semaphore instance
 * 
 * \retval SXM_EPAL_OK Success
 * \retval SXM_EPAL_FAULT NULL argument
 * \retval SXM_EPAL_ERROR General error has occurred during destruction
 *
 *******************************************************************************/
SXMPALResultCode sxm_sem_destroy(SXMSem_t *pSem) {
    SXMPALResultCode rc = SXM_EPAL_ERROR;
    if (pSem != NULL) {
        SXMSem_t sem = *pSem;
        if (pthread_cond_destroy(&sem->cond) == 0) {
            // Destroy a condition-variable attribute object
            if (pthread_condattr_destroy(&sem->cond_attr) == 0) {
                if (pthread_mutex_destroy(&sem->mutex) == 0) {
                    rc = SXM_EPAL_OK;
                }
            }
        }
        sxm_free(*pSem);
    }
    else {
        rc = SXM_EPAL_FAULT;
    }
    return rc;
}

/***************************************************************************//**
* Increases semaphore counter.
*
* \param[in] pSem semaphore instance
* 
* \retval SXM_EPAL_OK Semaphore counter increased
* \retval SXM_EPAL_FAULT NULL argument
* \retval SXM_EPAL_ERROR Failed to post
*
*******************************************************************************/
SXMPALResultCode sxm_sem_post(SXMSem_t *pSem) {
    SXMPALResultCode rc = SXM_EPAL_ERROR;
    if (pSem != NULL) {
        SXMSem_t sem = *pSem;
        int status;
        // The calling thread must lock the mutex before modifying the data
        // it protects (the predicate). So as you would expect we must
        // take the mutex before we can modify the resources available.
        status = pthread_mutex_lock(&sem->mutex);
        if (status == 0) {
            // Increment resources available
            ++sem->value;
            // We need to signal any waiting threads. Don't rely on 0 resources
            // available condition to do signaling, as the scheduler could allow
            // threads calling post() to run several times before the waiting
            // threads are scheduled to run.
            if (sem->waiters > 0U) {
                // The pthread_cond_signal() function unblocks the highest
                // priority thread that's waiting on the condition variable.
                // If more than one thread at the highest priority is
                // waiting, pthread_cond_signal() unblocks the one that
                // has been waiting the longest.
                status = pthread_cond_signal(&sem->cond);
                if (status == 0) {
                    rc = SXM_EPAL_OK;
                }
            }
            else {
                // No waiters, so, let's consider this as OK
                rc = SXM_EPAL_OK;
            }
            pthread_mutex_unlock(&sem->mutex);
        }
    }
    else {
        rc = SXM_EPAL_FAULT;
    }
    return rc;
}

/***************************************************************************//**
* Decreases semaphore counter if it is allowed or wait until it's available
* without any timeout.
* \note The function could exit only if the semaphore acquired or any unrecoverable
*       error. The caller should not take care of re-calling the function to resume
*       the wait request for the semaphore ready state – that functionality is covered
*       inside the function implementation.
*
* \param[in] pSem semaphore instance
* 
* \retval SXM_EPAL_OK Semaphore acquired
* \retval SXM_EPAL_FAULT NULL argument
* \retval SXM_EPAL_ERROR Failed to wait by some internal reason
*
*******************************************************************************/
SXMPALResultCode sxm_sem_wait(SXMSem_t *pSem) {
    SXMPALResultCode rc = SXM_EPAL_ERROR;
    if (pSem != NULL) {
        SXMSem_t sem = *pSem;
        int status;
        /* The calling thread must lock the mutex before modifying the data
         * it protects (the predicate). So as you would expect we must
         * take the mutex before we can modify the resources available.
         */
        status = pthread_mutex_lock(&sem->mutex);
        if (status == 0) {
            if (sem->value > 0U) {
                --sem->value;
                rc = SXM_EPAL_OK;
            }
            else {
                /* Resource is not available, and we want to wait for it. */
                ++sem->waiters;
                /* Wait for resource forever... In accordance with recommendations
                 * the pthread_cond_wait() may exit has not been signaled, thus,
                 * the caller should check that the expected action has happened.
                 * Thus, in our case the expectation is that the value should
                 * be greater than 0, othwerwise, the wait() routine should be
                 * re-called.
                 */
                do {
                    status = pthread_cond_wait(&sem->cond, &sem->mutex);
                } while ((status == 0) && (sem->value == 0U));
                --sem->waiters;
                if (status == 0) {
                    if (sem->value > 0U) {
                        --sem->value;
                    }
                    rc = SXM_EPAL_OK;
                }
            }
            pthread_mutex_unlock(&sem->mutex);
        }
    }
    else {
        rc = SXM_EPAL_FAULT;
    }
    return rc;
}

/***************************************************************************//**
* Tries to decrease semaphore counter
*
* \param[in] pSem semaphore instance
* 
* \retval SXM_EPAL_OK Semaphore acquired
* \retval SXM_EPAL_FAULT NULL argument
* \retval SXM_EPAL_TIMEOUT Indicates that the caller hasn't acquired the semaphore, try again
* \retval SXM_EPAL_ERROR Failed to wait by some internal reason
*
*******************************************************************************/
SXMPALResultCode sxm_sem_trywait(SXMSem_t *pSem) {
    SXMPALResultCode rc = SXM_EPAL_ERROR;
    if (pSem != NULL) {
        int status;
        SXMSem_t sem = *pSem;
        // The calling thread must lock the mutex before modifying the data
        // it protects (the predicate). So as you would expect we must
        // take the mutex before we can modify the resources available.
        status = pthread_mutex_lock(&sem->mutex);
        if (status == 0) {
            if (sem->value > 0U) {
                --sem->value;
                rc = SXM_EPAL_OK;
            }
            else {
                rc = SXM_EPAL_TIMEOUT;
            }
            pthread_mutex_unlock(&sem->mutex);
        }
    }
    else {
        rc = SXM_EPAL_FAULT;
    }
    return rc;
}

/***************************************************************************//**
* Decreases semaphore counter if it's allowed or wait until it's available
* during \p msec milliseconds
*
* \param[in] pSem semaphore instance
* \param[in] msec timeout in milliseconds
* 
* \retval SXM_EPAL_OK Semaphore acquired
* \retval SXM_EPAL_FAULT NULL argument
* \retval SXM_EPAL_TIMEOUT Indicates that the caller hasn't acquired in time
* \retval SXM_EPAL_ERROR Failed to wait by some internal reason
*
*******************************************************************************/
SXMPALResultCode sxm_sem_timedwait(SXMSem_t *pSem, unsigned int msec) {
    SXMPALResultCode rc = SXM_EPAL_ERROR;
    if (pSem == NULL) {
        rc = SXM_EPAL_FAULT;
    }
    else {
        SXMSem_t sem = *pSem;
        int status;
        /* The calling thread must lock the mutex before modifying the data
         * it protects (the predicate). So as you would expect we must
         * take the mutex before we can modify the resources available.
         */
        status = pthread_mutex_lock(&sem->mutex);
        if (status == 0) {
            if (sem->value > 0U) {
                --sem->value;
                rc = SXM_EPAL_OK;
            }
            else {
                struct timespec timeout;
                status = get_timeout_ms(&timeout, msec);

                /* Resource is not available, and we want to wait for it. */
                ++sem->waiters;
                if (status == 0) {
                    do {
                        /* Wait for a specific timeout. Unlock mutex first...
                         * In accordance with recommendations the pthread_cond_timedwait()
                         * may exit has not been signaled, thus, the caller should
                         * check that the expected action has happened. Thus, in
                         * our case the expectation is that the value should be
                         * greater than 0, othwerwise, the wait() routine shold
                         * be re-called. No need to recalculate timeout since
                         * the timed wait works with absolute expiration moment.
                         */
#if (defined(__APPLE__))
                        status = pthread_cond_timedwait_relative_np(&sem->cond, &sem->mutex, &timeout);
#elif (defined(__ANDROID_API__) && (__ANDROID_API__ < 21))
                        status = pthread_cond_timedwait_monotonic_np(&sem->cond, &sem->mutex, &timeout);
#else
                        status = pthread_cond_timedwait(&sem->cond, &sem->mutex, &timeout);
#endif
                    } while ((status == 0) && (sem->value == 0U));
                }
                --sem->waiters;
                if ((status == 0) || (status == ETIMEDOUT)) {
                    if (sem->value > 0U) {
                        --sem->value;
                        rc = SXM_EPAL_OK;
                    }
                    else {
                        rc = SXM_EPAL_TIMEOUT;
                    }
                }
            }
            pthread_mutex_unlock(&sem->mutex);
        }
    }

    return rc;
}
