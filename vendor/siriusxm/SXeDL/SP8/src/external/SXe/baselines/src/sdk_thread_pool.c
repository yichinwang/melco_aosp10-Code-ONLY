/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
 * \file sdk_thread_pool.c
 * \author Alexander Pylchagin
 * \date 03/20/2020
 *
 * Trivial Thread Pool implementation
 *******************************************************************************/
#define DEBUG_TAG "tpool"
#include "sdkfiles.h"

#if SDKFILES_USE_THREAD_POOL
#include "sdk_thread_pool.h"
#include <string.h>
#include <sxm_pal.h>
#include <util/sxm_list.h>

#ifndef TPOOL_STATS
/** Enables the thread-pool statistics */
#   define TPOOL_STATS 0
#endif

enum {
    TPOOL_BIN_MAX = 4, //!< Defines amount of supported bins
    TPOOL_READY_TIMEOUT = 10000, //!< The threads initialization timeout in ms
#if TPOOL_STATS
    /** Default amount of slots for statistics */
    TPOOL_STATS_DEFAULT_CAPACITY = 8,
#endif
};

typedef enum _sxm_sdk_thread_pool_state {
    TP_STATE_NONE = 0, //!< Inactive state
    TP_STATE_ACTIVE,   //!< The pool is active and is ready/is processing jobs
    TP_STATE_STOPPING //!< The pool is stopping
} SXMThreadPoolState_t; //!< States

/** Declares the single threaded job */
typedef struct _sxm_sdk_thread_job {
    SXMThreadPoolFunc_t func; //!< Job function
    void *arg; //!< Working function argument
    SXMThreadPoolBin_t bin; //!< Associated bin or NULL if the general
    char name[SXM_PAL_THREAD_NAME_LEN_MAX]; //!< Name
#if TPOOL_STATS
    SXMTimeSpec start; //!< Start time of the execution
    SXMTimeSpec end; //!< End time of the execution
#endif
} SXMThreadPoolJob_t, *SXMThreadPoolJobPtr_t;

#if TPOOL_STATS
/** Single statistics data for jobs */
typedef struct _sxm_sdk_thread_job_stat {
    SXMThreadPoolJobPtr_t items; //!< Thread's jobs
    size_t size; //!< Current utilization of \p items
    size_t capacity; //!< Amount of items in \p items
} SXMThreadPoolJobStat_t, *SXMThreadPoolJobStatPtr_t;
#endif

/** Single working thread descriptor */
typedef struct _sxm_sdk_thread_worker {
    struct _sxm_sdk_thread_pool *pool; //!< Owner
    SXMThread_t pid; //!< Thread
    char name[SXM_PAL_THREAD_NAME_LEN_MAX]; //!< Name
#if TPOOL_STATS
    SXMThreadPoolJobStat_t stats; //!< Thread's jobs
#endif
} SXMThreadWorker_t, * SXMThreadWorkerPtr_t;

/** Defines the bin */
struct _sxm_sdk_thread_pool_bin_t {
    char name[SXM_PAL_THREAD_NAME_LEN_MAX]; //!< Bin's name
    volatile size_t queued; //!< Currently queued jobs for that bin
#if TPOOL_STATS
    volatile size_t total; //!< Amount of ever queued jobs via that bin
#endif
};

struct _sxm_sdk_thread_pool {
    SXMThreadPoolState_t state; //!< General thread pool state
    SXMMutex_t mtx; //!< Major protection mutex
    struct {
        SXMList items; //!< List of active queued jobs
        SXMSem_t aval; //!< Semaphore to control available
    } jobs; //!< Jobs
    struct {
        SXMThreadWorker_t* items; //!< List of active workers
        volatile size_t count; //!< Amount of record in \p workers
        volatile size_t alive; //!< Amount of alive workers
        volatile size_t active; //!< Amount of active workers
    } workers; //!< Workers descriptor
    SXMSem_t start_waiter; //!< A dedicated semaphore to avoid polling on start
    SXMSem_t stop_waiter; //!< A dedicated semaphore to avoid polling on stop
    struct _sxm_sdk_thread_pool_bin_t bins[TPOOL_BIN_MAX]; //!< Logical bins
    size_t bins_cnt; //!< \p bins utilization
    char name[SXM_PAL_THREAD_NAME_LEN_MAX]; //!< Name
#if TPOOL_STATS
    SXMThreadPoolJobStat_t stats; //!< Finished jobs statistics
#endif
};

/** Defines helper enum for the init process */
typedef enum tpool_init_mask {
    TPOOL_INIT_M_NONE     = 0x0000,
    TPOOL_INIT_M_MTX      = 0x0001,
    TPOOL_INIT_M_JOBS     = 0x0002,
    TPOOL_INIT_M_JOB_AVAL = 0x0004,
    TPOOL_INIT_M_START_SM = 0x0008,
    TPOOL_INIT_M_STOP_SM  = 0x0010,
    TPOOL_INIT_M_MANDATORY = TPOOL_INIT_M_MTX |
                             TPOOL_INIT_M_JOBS |
                             TPOOL_INIT_M_JOB_AVAL |
                             TPOOL_INIT_M_START_SM |
                             TPOOL_INIT_M_STOP_SM,
    TPOOL_INIT_M_ALL      = 0xFFFF,
} SXMTPoolInitMask;

/* Forward declaration */
static void tpool_destroy(SXMThreadPool_t pTp, unsigned int mask);
static SXMThreadPoolCode_t tpool_job_new(SXMThreadPool_t pTp,
                                         SXMThreadPoolBin_t pBin,
                                         const char *name,
                                         SXMThreadPoolFunc_t pFunc,
                                         void *arg);
static SXMThreadPoolCode_t tpool_job_fetch(SXMThreadPool_t pTp,
                                           SXMThreadPoolJobPtr_t* pJob);
static void tpool_job_destroy(SXMThreadPoolJobPtr_t job);
#if TPOOL_STATS
static void tpool_stats_init(SXMThreadPoolJobStatPtr_t stats);
static void tpool_stats_uninit(SXMThreadPoolJobStatPtr_t stats);
static void tpool_stats_add(SXMThreadPoolJobStatPtr_t stats,
                            SXMThreadPoolJobPtr_t job);
static void tpool_stats_job(SXMThreadPool_t pTp,
                            SXMThreadWorkerPtr_t worker,
                            SXMThreadPoolJobPtr_t job);
#   define tpool_stats_gettime(_out) (void)sxm_clock_gettime(SXM_PAL_CLOCK_MONO, (_out))
#else
#   define tpool_stats_init(...)
#   define tpool_stats_uninit(...)
#   define tpool_stats_add(...)
#   define tpool_stats_job(...)
#   define tpool_stats_gettime(...)
#endif
static SXMThreadPoolCode_t tpool_worker_new(SXMThreadPool_t pTp,
                                            SXMThreadWorkerPtr_t worker);
static SXMThreadPoolCode_t tpool_workers_ready(SXMThreadPool_t pTp, SXMTime_t timeout);
static void tpool_worker_thread(void *arg);

/** Initialize the thread pool.
 * The full set of threads are created on init, thus, required system
 * resources should be enough to fulfill the thread pool initialization
 * request.
 * \param[out] pTp the creation result in the case of success
 * \param[in] name the thread pool name
 * \param[in] size the amount of allocated threads
 * \return SXM_TP_OK in the case of success or any other error code
 */
SXMThreadPoolCode_t sxm_tpool_init(SXMThreadPool_t *ppTp,
                                   const char *name,
                                   size_t size)
{
    SXMThreadPoolCode_t rc = SXM_TP_ERROR;
    unsigned int mask = TPOOL_INIT_M_NONE;
    SXMThreadPool_t newPool = NULL;
    DEBUG_SDK("Creating pool %s with %u worker(s)",
        ((name == NULL) ? "(null)" : name), (unsigned int)size);

    switch (0) { default: {
        size_t idx;
        if ((ppTp == NULL) || (name == NULL) || (size == 0U)) {
            rc = SXM_TP_FAULT;
            break;
        }
        /* Allocate room for the instance and workers' array */
        newPool = (SXMThreadPool_t)sxe_calloc(1U, sizeof(struct _sxm_sdk_thread_pool) + size * sizeof(SXMThreadWorker_t));
        if (newPool == NULL) {
            rc = SXM_TP_NOMEM;
            break;
        }
        newPool->state = TP_STATE_NONE;
        tpool_stats_init(&newPool->stats);
        strncpy(&newPool->name[0], name, sizeof(newPool->name) - 1U);
        newPool->workers.items = (SXMThreadWorkerPtr_t)(newPool + 1U);
        newPool->workers.count = size;
        for (idx = 0; idx < size; ++idx) {
            newPool->workers.items[idx].pid = SXM_PAL_THREAD_INVALID;
        }

        if (sxm_mutex_init(&newPool->mtx, SXM_MUTEX_TYPE_REGULAR) != SXM_EPAL_OK) {
            break;
        }
        mask |= TPOOL_INIT_M_MTX;

        if (sxm_list_create(&newPool->jobs.items, SXM_LIST_PREALLOCATED) != SXM_E_OK) {
            break;
        }
        mask |= TPOOL_INIT_M_JOBS;

        if (sxm_sem_init(&newPool->jobs.aval, 0U) != SXM_EPAL_OK) {
            break;
        }
        mask |= TPOOL_INIT_M_JOB_AVAL;

        if (sxm_sem_init(&newPool->start_waiter, 0U) != SXM_EPAL_OK) {
            break;
        }
        mask |= TPOOL_INIT_M_START_SM;

        if (sxm_sem_init(&newPool->stop_waiter, 0U) != SXM_EPAL_OK) {
            break;
        }
        mask |= TPOOL_INIT_M_STOP_SM;

        /* Create all workers */
        rc = SXM_TP_OK;
        for (idx = 0U; (rc == SXM_TP_OK) && (idx < size); ++idx) {
            SXMThreadWorkerPtr_t worker = &newPool->workers.items[idx];
            sxm_snprintf(&worker->name[0], sizeof(worker->name), "%sT%u", &newPool->name[0], (unsigned int)idx);
            rc = tpool_worker_new(newPool, worker);
            if (rc != SXM_TP_OK) {
                PLOG_SDK("Failed to create thread %s(%u)", &worker->name[0], (unsigned int)idx);
            }
        }
        if (rc != SXM_TP_OK) {
            break;
        }

        /* make sure that all threads we've started are ready */
        rc = tpool_workers_ready(newPool, TPOOL_READY_TIMEOUT);
        if (rc != SXM_TP_OK) {
            PLOG_SDK("The pool still not ready, aborting...");
            break;
        }
        (void)sxm_mutex_lock(&newPool->mtx);
        newPool->state = TP_STATE_ACTIVE;
        (void)sxm_mutex_unlock(&newPool->mtx);
        DEBUG_SDK("Thread pool %s activated", &newPool->name[0]);
        *ppTp = newPool;
        rc = SXM_TP_OK;
    }}

    if ((mask != TPOOL_INIT_M_NONE) && (rc != SXM_TP_OK)) {
        rc = sxm_tpool_destroy(newPool);
        newPool = NULL;
    }
    return rc;
}

/** Destroys the thread pool.
 * The function waits for all currently executing jobs are completed
 * and doesn't allows remaining queued jobs be expected. All remaining
 * jobs will be only cleaned-up using the action callback with the
 * #SXM_TP_ACTION_CLEANUP action.
 * \note after that call no one the active
 * \param[in] pTp the valid thread pool instance
 * \return SXM_TP_OK in the case of success or any other error code
 */
SXMThreadPoolCode_t sxm_tpool_destroy(SXMThreadPool_t pTp) {
    SXMThreadPoolCode_t rc;
    DEBUG_SDK("Destroying pool %s", ((pTp == NULL) ? "(null)" : &pTp->name[0]));
    if (pTp == NULL) {
        rc = SXM_TP_FAULT;
    }
    else {
        tpool_destroy(pTp, TPOOL_INIT_M_ALL);
        rc = SXM_TP_OK;
    }
    return rc;
}

/** Requests to reserve own thread pool bin to assign jobs with
 * better control over jobs. This is a logical elements which
 * can be used for organizing some jobs in one super-set which
 * should be managed together. Additionally, the owner of the bin
 * may want to wait for all jobs within that bin is over in order
 * make sure its jobs are done.
 * \param[out] ppBin the creation result in the case of success
 * \param[in] pTp the valid thread pool instance
 * \param[in] name the bin name
 * \return SXM_TP_OK in the case of success or any other error code
 */
SXMThreadPoolCode_t sxm_tpool_bin_reserve(SXMThreadPoolBin_t *ppBin,
                                          SXMThreadPool_t pTp,
                                          const char *name)
{
    SXMThreadPoolCode_t rc;
    DEBUG_SDK("Reserving bin %sm from pool %s", ((name == NULL) ? "(null)" : name),\
              ((pTp == NULL) ? "(null)" : &pTp->name[0]));
    if ((ppBin == NULL) || (pTp == NULL) || (name == NULL)) {
        rc = SXM_TP_FAULT;
    }
    else if (sxm_mutex_lock(&(pTp)->mtx) == SXM_EPAL_OK) {
        if (pTp->state == TP_STATE_ACTIVE) {
            if (pTp->bins_cnt < ARRAY_SIZE(pTp->bins)) {
                *ppBin = &pTp->bins[pTp->bins_cnt++];
                (*ppBin)->queued = 0U;
#if TPOOL_STATS
                (*ppBin)->total = 0U;
#endif
                strncpy(&(*ppBin)->name[0], name, sizeof((*ppBin)->name) - 1U);
                rc = SXM_TP_OK;
            }
            else {
                WARN_SDK("No more room for the new bin");
                rc = SXM_TP_NOMEM;
            }
        }
        else {
            rc = SXM_TP_STATE;
        }
        (void)sxm_mutex_unlock(&pTp->mtx);
    }
    else {
        WARN_SDK("Failed to lock mutex");
        rc = SXM_TP_ERROR;
    }
    return rc;
}

/** Enqueue new job with the parameter.
 * The thread pool supports has no limits of amount of queued jobs
 * at the same time -- the only system resources restricts that.
 *
 * Each task may go with the argument which is passed to the callback
 * function. The callback function is being called in two cases:
 * execute (#SXM_TP_ACTION_EXECUTE) and clean up (#SXM_TP_ACTION_CLEANUP).
 * The clean-up request issued is called always for each queued jobs
 * and the callback should be able to perform it gracefully.
 *
 * For the user convenience every task can be put into a bin, reserved
 * prior to that call.
 *
 * The function can be called from another job handler to enqueue new
 * job.
 *
 * \param[in] pTp the valid thread pool instance
 * \param[in] pBin the target bin for the job, can be NULL
 * \param[in] name the job name
 * \param[in] pFunc the function to be executed as job
 * \param[in] arg the \p pFunc argument
 * \return SXM_TP_OK in the case of success or any other error code
 */
SXMThreadPoolCode_t sxm_tpool_enqueue(SXMThreadPool_t pTp,
                                      SXMThreadPoolBin_t pBin,
                                      const char *name,
                                      SXMThreadPoolFunc_t pFunc,
                                      void *arg)
{
    SXMThreadPoolCode_t rc;
    DEBUG_SDK("Putting job %s into the pool %s[%s]",
        ((name == NULL) ? "(null)" : name),
        ((pTp == NULL) ? "(null)" : &pTp->name[0]),
        ((pBin == NULL) ? "default" : &pBin->name[0]));
    if ((pTp == NULL) || (name == NULL) || (pFunc == NULL)) {
        rc = SXM_TP_FAULT;
    }
    else if (sxm_mutex_lock(&pTp->mtx) == SXM_EPAL_OK) {
        rc = (pTp->state == TP_STATE_ACTIVE) ? tpool_job_new(pTp, pBin, name, pFunc, arg) : SXM_TP_STATE;
        (void)sxm_mutex_unlock(&pTp->mtx);
    }
    else {
        WARN_SDK("Failed to lock mutex");
        rc = SXM_TP_ERROR;
    }
    return rc;
}

/** Wait for all jobs to be executed.
 * In order to wait for all jobs are done the user may call that function.
 * It allows either wait for all queued tasks are done via passing \p NULL
 * as the \p pBin argument, or for the tasks which are put into the specific
 * bin which is owned by the same user.
 *
 * \param[in] pTp the valid thread pool instance
 * \param[in] pBin the bin for the jobs need to be waited for, can be NULL to wait
 *                 for all jobs are finished
 * \return SXM_TP_OK in the case of success or any other error code
 */
SXMThreadPoolCode_t sxm_tpool_wait(SXMThreadPool_t pTp,
                                   SXMThreadPoolBin_t pBin)
{
    SXMThreadPoolCode_t rc;
    DEBUG_SDK("Started waiting on the pool %s for %s bin",
        ((pTp == NULL) ? "(null)" : &pTp->name[0]),
        ((pBin == NULL) ? "default" : &pBin->name[0]));

    if (pTp == NULL) {
        rc = SXM_TP_FAULT;
    }
    else {
        BOOL isDone = FALSE;
        do {
            if (sxm_mutex_lock(&pTp->mtx) == SXM_EPAL_OK) {
                if (pBin == NULL) {
                    /* In the case of NULL we need to wait for all jobs are finished */
                    isDone = ((sxm_list_size(&pTp->jobs.items) == 0U) &&
                              (pTp->workers.active == 0U)) ? TRUE : FALSE;
                }
                else {
                    /* In the case of non-NULL we need to wait for all jobs from the
                     * provided bin are processed
                     */
                    isDone = (pBin->queued == 0U) ? TRUE : FALSE;
                }
                (void)sxm_mutex_unlock(&pTp->mtx);
            }
            if (isDone == FALSE) {
                (void)sxm_sem_timedwait(&pTp->stop_waiter, SXM_MILLISEC_PER_SEC);
            }
        } while (isDone == FALSE);
        rc = SXM_TP_OK;
    }
    return rc;
}

/** Destroys the thread pool.
 * The function waits for all currently executing jobs are completed
 * and doesn't allows remaining queued jobs be expected. All remaining
 * jobs will be only cleaned-up using the action callback with the
 * #SXM_TP_ACTION_CLEANUP action.
 * \note after that call no one the active
 * \param[in] pTp the valid thread pool instance
 * \param[in] mask the mask of elements which are valid within the instance
 * \return SXM_TP_OK in the case of success or any other error code
 */
static void tpool_destroy(SXMThreadPool_t pTp, unsigned int mask) {
    if ((mask & TPOOL_INIT_M_MANDATORY) == TPOOL_INIT_M_MANDATORY) {
        size_t workers_alive = 0U;
        /* 1. Move to the stopping state */
        if (sxm_mutex_lock(&pTp->mtx) == SXM_EPAL_OK) {
            pTp->state = TP_STATE_STOPPING;
            (void)sxm_mutex_unlock(&pTp->mtx);
        }

        /* 2. Wait for all threads exit */
        do {
            if (sxm_mutex_lock(&pTp->mtx) != SXM_EPAL_OK) {
                WARN_SDK("Failed to lock the mutex");
                break;
            }
            workers_alive = pTp->workers.alive;
            (void)sxm_mutex_unlock(&pTp->mtx);
            if (workers_alive > 0U) {
                DEBUG_SDK("Pool %s is waiting for %u workers", &pTp->name[0], (unsigned int)workers_alive);
                /* Do as many posts as much workers are still alive */
                while (workers_alive-- > 0U) {
                    (void)sxm_sem_post(&pTp->jobs.aval);
                }
                (void)sxm_sem_timedwait(&pTp->stop_waiter, SXM_MILLISEC_PER_SEC);
            }
        } while (workers_alive > 0U);

        if (sxm_mutex_lock(&pTp->mtx) == SXM_EPAL_OK) {
            SXMListEntry* listEntry;
            SXMThreadWorkerPtr_t worker, workere = &pTp->workers.items[pTp->workers.count];
            /* 3. Destroy all workers */
            for (worker = &pTp->workers.items[0]; worker != workere; ++worker) {
                if (worker->pid != SXM_PAL_THREAD_INVALID) {
                    DEBUG_SDK("Destroying worker %s", &worker->name[0]);
                    if (sxm_thread_join(worker->pid) == SXM_EPAL_OK) {
#if TPOOL_STATS
                        SXMThreadPoolJobPtr_t job, jobe = &worker->stats.items[worker->stats.size];
                        for (job = &worker->stats.items[0]; job != jobe; ++job) {
                            DEBUG_SDK("  -> %8p: %*s", job, SXM_PAL_THREAD_NAME_LEN_MAX - 1, &job->name[0]);
                        }
                        tpool_stats_uninit(&worker->stats);
#endif
                    }
                    else {
                        WARN_SDK("Error while destroying worker %s", &worker->name[0]);
                    }
                }
            }
            /* 4. Destroy all jobs */
            while ((listEntry = sxm_list_first(&pTp->jobs.items)) != NULL) {
                SXMThreadPoolJobPtr_t job = (SXMThreadPoolJobPtr_t)sxm_list_data(listEntry);
                if (job != NULL) {
                    DEBUG_SDK("Destroying job %s", &job->name[0]);
                    (void)sxm_list_remove(&pTp->jobs.items, listEntry);
                    tpool_job_destroy(job);
                }
            }
            (void)sxm_mutex_unlock(&pTp->mtx);
        }
#if TPOOL_STATS
        /* 5. Dump statistics */
        {
            SXMThreadPoolJobPtr_t job, jobe = &pTp->stats.items[pTp->stats.size];
            SXMTime_t msec = 0U;
            DEBUG_SDK("Jobs statistics:");
            for (job = &pTp->stats.items[0]; job < jobe; ++job) {
                const SXMTime_t diff = sxm_time_get_absolute_time_diff(&job->end, &job->start);
                msec += diff;
                DEBUG_SDK("%8p: %*s, spent %2u.%03ds",
                    job, SXM_PAL_THREAD_NAME_LEN_MAX - 1, &job->name[0],
                    (unsigned int)(diff / SXM_MILLISEC_PER_SEC), (unsigned int)(diff % SXM_MILLISEC_PER_SEC));
            }
            DEBUG_SDK("Total: %2u.%03ds", (unsigned int)(msec / SXM_MILLISEC_PER_SEC), (unsigned int)(msec % SXM_MILLISEC_PER_SEC));
            tpool_stats_uninit(&pTp->stats);
        }
#endif
    }
    /* 5. Destroy sync-objects and instance */
    if ((mask & TPOOL_INIT_M_STOP_SM) == TPOOL_INIT_M_STOP_SM) {
        (void)sxm_sem_destroy(&pTp->stop_waiter);
    }
    if ((mask & TPOOL_INIT_M_START_SM) == TPOOL_INIT_M_START_SM) {
        (void)sxm_sem_destroy(&pTp->start_waiter);
    }
    if ((mask & TPOOL_INIT_M_JOB_AVAL) == TPOOL_INIT_M_JOB_AVAL) {
        (void)sxm_sem_destroy(&pTp->jobs.aval);
    }
    if ((mask & TPOOL_INIT_M_JOBS) == TPOOL_INIT_M_JOBS) {
        (void)sxm_list_destroy(&pTp->jobs.items);
    }
    if ((mask & TPOOL_INIT_M_MTX) == TPOOL_INIT_M_MTX) {
        (void)sxm_mutex_destroy(&pTp->mtx);
    }
    sxe_free(pTp);
    return;
}

/** Create the new threaded job
 * \param[in] pTp the thread pool instance
 * \param[in] pBin the thread pool bin for the new job
 * \param[in] name the job name
 * \param[in] pFunc the function to be executed as job
 * \param[in] arg the \p pFunc argument
 */
static SXMThreadPoolCode_t tpool_job_new(SXMThreadPool_t pTp,
                                         SXMThreadPoolBin_t pBin,
                                         const char *name,
                                         SXMThreadPoolFunc_t pFunc,
                                         void *arg)
{
    SXMThreadPoolCode_t rc;
    SXMThreadPoolJobPtr_t newJob;
    newJob = (SXMThreadPoolJob_t*)sxm_list_allocate(sizeof(SXMThreadPoolJob_t));
    if (newJob == NULL) {
        rc = SXM_TP_NOMEM;
    }
    else {
        /* Prepare the jobs */
        newJob->func = pFunc;
        newJob->arg = arg;
        strncpy(&newJob->name[0], name, sizeof(newJob->name) - 1);
        if (pBin != NULL) {
            pBin->queued++;
#if TPOOL_STATS
            pBin->total++;
#endif
        }
        newJob->bin = pBin;
        (void)sxm_list_add(&pTp->jobs.items, newJob, FALSE, NULL);
        (void)sxm_sem_post(&pTp->jobs.aval);
        rc = SXM_TP_OK;
    }
    return rc;
}

/** Fetches the next job to execute
 * \param[in] pTp the thread pool instance
 * \param[out] pJob the job instance
 */
static SXMThreadPoolCode_t tpool_job_fetch(SXMThreadPool_t pTp, SXMThreadPoolJobPtr_t *pJob)
{
    SXMThreadPoolCode_t rc;
    SXMListEntry *jobEntry = sxm_list_first(&pTp->jobs.items);
    if (jobEntry != NULL) {
        SXMThreadPoolJobPtr_t job = (SXMThreadPoolJobPtr_t)sxm_list_data(jobEntry);
        (void)sxm_list_remove(&pTp->jobs.items, jobEntry);
        *pJob = job;
        rc = SXM_TP_OK;
    }
    else {
        rc = SXM_TP_NOENT;
    }
    return rc;
}

/** Destroys the job instance
 * \param[in] job instance to be destroyed
 */
static void tpool_job_destroy(SXMThreadPoolJobPtr_t job) {
    (void)job->func(SXM_TP_ACTION_CLEANUP, job->arg);
    sxm_list_free(job);
    return;
}

#if TPOOL_STATS
/** Initializes the stats instance
 * \param[in, out] stats instance to initialize
 */
static void tpool_stats_init(SXMThreadPoolJobStatPtr_t stats) {
    stats->capacity = TPOOL_STATS_DEFAULT_CAPACITY;
    stats->size = 0U;
    stats->items = (SXMThreadPoolJobPtr_t)sxe_malloc(sizeof(*stats->items) * stats->capacity);
    return;
}

/** De-initializes the stats instance
 * \param[in, out] stats instance to initialize
 */
static void tpool_stats_uninit(SXMThreadPoolJobStatPtr_t stats) {
    if (stats->items != NULL) {
        sxe_free(stats->items);
        stats->capacity = stats->size = 0U;
        stats->items = NULL;
    }
    return;
}

/** Add statistics by the job
 * \param[in, out] stats valid instance
 * \param[in] job the valid job instance
 */
static void tpool_stats_add(SXMThreadPoolJobStatPtr_t stats, SXMThreadPoolJobPtr_t job) {
    if (stats->size >= stats->capacity) {
        stats->capacity <<= 1U /* Double size */;
        stats->items = (SXMThreadPoolJobPtr_t)sxe_realloc(stats->items, sizeof(*stats->items) * stats->capacity);
    }
    stats->items[stats->size++] = *job;
    return;
}

/** Collects jobs statistics
 * \param[in] pTp the thread pool instance
 * \param[in] worker the worker instance where job resides
 * \param[in] job the job to be queried
 */
static void tpool_stats_job(SXMThreadPool_t pTp, SXMThreadWorkerPtr_t worker, SXMThreadPoolJobPtr_t job) {
    if (sxm_mutex_lock(&pTp->mtx) == SXM_EPAL_OK) {
        /* Register the job in general */
        tpool_stats_add(&pTp->stats, job);
        /* Attach the job to the worker */
        tpool_stats_add(&worker->stats, job);
        (void)sxm_mutex_unlock(&pTp->mtx);
    }
    return;
}
#endif

/** Append a new worker
 * \param[in] pTp the thread pool instance
 * \param[in,out] worker the memory placeholder
 */
static SXMThreadPoolCode_t tpool_worker_new(SXMThreadPool_t pTp, SXMThreadWorkerPtr_t worker) {
    SXMThreadPoolCode_t rc;
    SXMThreadAttrs_t attr;
    DEBUG_SDK("Adding worker %s into pool %s", &worker->name[0], &pTp->name[0]);
    memset(&attr, 0, sizeof(attr));
    strncpy(&attr.name[0], &worker->name[0], sizeof(attr.name));
    attr.flags = SXM_PAL_THREAD_FLAG_NONE;
    worker->pool = pTp;
    tpool_stats_init(&worker->stats);
    if (sxm_thread_create(&worker->pid, &attr, &tpool_worker_thread, worker) != SXM_EPAL_OK) {
        memset(worker, 0, sizeof(*worker));
        worker->pid = SXM_PAL_THREAD_INVALID;
        rc = SXM_TP_ERROR;
    }
    else {
        rc = SXM_TP_OK;
    }
    return rc;
}

/** Waits for all workers are requires is ready
 * \param[in] pTp the thread pool instance
 * \param[in] timeout the max time to let all thread be ready
 */
static SXMThreadPoolCode_t tpool_workers_ready(SXMThreadPool_t pTp, SXMTime_t timeout) {
    /* wait for all workers started */
    SXMTimeSpec start, curr;
    size_t count = 0U, alive = 1U;
    (void)sxm_clock_gettime(SXM_PAL_CLOCK_MONO, &start);
    do {
        if (sxm_mutex_lock(&pTp->mtx) != SXM_EPAL_OK) {
            WARN_SDK("Failed to lock the mutex");
            break;
        }
        count = pTp->workers.count;
        alive = pTp->workers.alive;
        (void)sxm_mutex_unlock(&pTp->mtx);
        if (count == alive) {
            DEBUG_SDK("Pending %u vs %u", (unsigned int)count, (unsigned int)alive);
            (void)sxm_clock_gettime(SXM_PAL_CLOCK_MONO, &curr);
            if (sxm_time_get_absolute_time_diff(&curr, &start) > timeout) {
                WARN_SDK("Failed to initialize the thread within %u ms", TPOOL_READY_TIMEOUT);
                break;
            }
            (void)sxm_sem_timedwait(&pTp->start_waiter, SXM_MILLISEC_PER_SEC);
        }
    } while (count != alive);
    return (count == alive) ? SXM_TP_OK : SXM_TP_ERROR;
}

/** Worker thread's function
 * \param[in] arg the instance of \ref SXMThreadWorker_t
 */
static void tpool_worker_thread(void *arg) {
    SXMThreadWorkerPtr_t self = (SXMThreadWorkerPtr_t)arg;
    SXMThreadPool_t pool = self->pool;
    SXMThreadPoolState_t state = TP_STATE_NONE;

    DEBUG_SDK("Worker %s is alive", &self->name[0]);
    if (sxm_mutex_lock(&pool->mtx) == SXM_EPAL_OK) {
        pool->workers.alive++;
        if (pool->workers.alive == pool->workers.count) {
            (void)sxm_sem_post(&pool->start_waiter);
        }
        sxm_mutex_unlock(&pool->mtx);
    }

    /* This is a main working loop where the thread
     * is fetching jobs from the single list and process
     * them. The process is happening while the T-Pool is active.
     */
    do {
        SXMThreadPoolJobPtr_t job;
        const SXMPALResultCode palRc = sxm_sem_wait(&pool->jobs.aval);
        if (palRc != SXM_EPAL_OK) {
            break;
        }
        /* Make sure the thread-pool is still active */
        if (sxm_mutex_lock(&pool->mtx) == SXM_EPAL_OK) {
            state = pool->state;
        }
        if (state == TP_STATE_ACTIVE) {
            /* Fetch the next job */
            if (tpool_job_fetch(pool, &job) == SXM_TP_OK) {
                SXMThreadPoolBin_t bin = job->bin;
                pool->workers.active++;
                (void)sxm_mutex_unlock(&pool->mtx);
                /* Process the job */
                tpool_stats_gettime(&job->start);
                (void)job->func(SXM_TP_ACTION_EXECUTE, job->arg);
                tpool_stats_gettime(&job->end);
                /* Release the job instance */
                tpool_stats_job(pool, self, job);
                tpool_job_destroy(job);
                /* Decrease and wakeup the waiter */
                if (sxm_mutex_lock(&pool->mtx) == SXM_EPAL_OK) {
                    if (bin != NULL) {
                        bin->queued--;
                    }
                    if ((--(pool->workers.active)) == 0U) {
                        (void)sxm_sem_post(&pool->stop_waiter);
                    }
                }
            }
        };
        sxm_mutex_unlock(&pool->mtx);
    } while (state == TP_STATE_ACTIVE);

    if (sxm_mutex_lock(&pool->mtx) == SXM_EPAL_OK) {
        if ((--(pool->workers.alive)) == 0U) {
            (void)sxm_sem_post(&pool->stop_waiter);
        }
        (void)sxm_mutex_unlock(&pool->mtx);
    }

    return;
}

#endif /* SDKFILES_USE_THREAD_POOL */
