/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
* \file sxm_pal_thread.c
* \author Alexander Pylchagin
* \date 11/30/2018
*
* PAL Thread related implementation
* Part of this file is related to threads and sync operations.
* Various flags related to these operations are used below:
* HAVE_NO_PTHREAD_SETNAME - this flag should be defined for non-WIN32 builds
* with pthreads library without pthread_setname_np function. SXe CMake build
* has automatic detection of the function existence and sets this flag if needed.
*******************************************************************************/
#define _GNU_SOURCE
#include <pthread.h>

#include "sxm_pal_posix.h"
#if defined(WIN32)
#   include <Windows.h>
#endif

/** Defines thread's internal masks */
typedef enum pal_posix_thread_flags {
    PAL_THREAD_MASK_NONE     = 0x00, //!< Nothing is set
    PAL_THREAD_MASK_DETACHED = 0x01, //!< Thread marked as detached
    PAL_THREAD_MASK_FINISHED = 0x02  //!< Thread is finished
} PALPosixThreadFlags;

/** Defines the default thread attributes */
static const SXMThreadAttrs_t gDefAttrs = {
    /* name = */ "sxe-noname",
    /* stacksize = */ SXM_PAL_THREAD_STACK_SIZE_DEFAULT,
    /* flags = */ SXM_PAL_THREAD_FLAG_NONE
};

struct sxm_thread_t_ {
    pthread_t pid; //!< Thread native handler
    SXMThreadAttrs_t attr; //!< Thread creation attributes
    SXMThreadFunc func; //!< Thread function
    void *arg; //!< Thread function argument
    int flags; //!< Various flags
    struct sxm_thread_t_ *prev; //!< Previous element within the list
    struct sxm_thread_t_ *next; //!< Next element within the list
};

/** Defines the threads control instance */
typedef struct pal_posix_threads_ {
    SXMThread_t head; //!< List's head
    SXMThread_t tail; //!< List's tail
    size_t size; //!< List size
    pthread_mutex_t mtx; //!< List protection
#if SXM_PAL_THREAD_STATS
    pthread_once_t key_once; //!< Key once
    pthread_key_t key; //!< Unique key
#endif
} PalPosixThreads;

/** Thread control instance */
static PalPosixThreads gInstance = {
    /* head = */ NULL,
    /* tail = */ NULL,
    /* size = */ 0U,
    /* mtx =  */ PTHREAD_MUTEX_INITIALIZER
#if SXM_PAL_THREAD_STATS
    /* key_once = */, PTHREAD_ONCE_INIT
    /* key */ ,
#endif
};

static void pal_thread_link(SXMThread_t thread);
static void pal_thread_unlink(SXMThread_t thread);
static void pal_thread_destroy(SXMThread_t thread, SXM_PAL_BOOL bUnlink);
static void* pal_thread_func(void *arg);
static void pal_thread_setname(const char *name);
#if SXM_PAL_THREAD_STATS
static void pal_thread_key_once(void);
static void pal_thread_key_init(void);
static void pal_thread_key_destructor(void* key);
#endif

/***************************************************************************//**
 * Creates a new thread.
 *
 * \param[out] thread thread handle for newly created thread in case of success
 * \param[in] attrs the set of thread attributes, can be NULL to use default ones
 * \param[in] func the thread routine
 * \param[in] func_arg thread's routine argument
 * 
 * \retval SXM_EPAL_OK Success
 * \retval SXM_EPAL_FAULT NULL-like arguments
 * \retval SXM_EPAL_NOMEM No memory
 * \retval SXM_EPAL_RESOURCE Failed to create the thread or associated resources
 * \retval SXM_EPAL_ERROR Internal error detected
 *******************************************************************************/
SXMPALResultCode sxm_thread_create(SXMThread_t *thread, const SXMThreadAttrs_t *attrs,
                                   SXMThreadFunc func, void *func_arg)
{
    SXMPALResultCode rc;
    if ((thread == NULL) || (func == (SXMThreadFunc)NULL)) {
        rc = SXM_EPAL_FAULT;
    }
    else {
        SXMThread_t localPid;
        SXMThreadAttrs_t localAttr = gDefAttrs;
        /** If the attributes are not provides - use default */
        if (attrs != NULL) {
            localAttr = *attrs;
            if (localAttr.stacksize == 0U) {
                localAttr.stacksize = SXM_PAL_THREAD_STACK_SIZE_DEFAULT;
            }
        }
        localPid = (SXMThread_t)sxm_calloc(1, sizeof(struct sxm_thread_t_));
        if (localPid == NULL) {
            rc = SXM_EPAL_NOMEM;
        }
        else {
            int localRc;
            pthread_attr_t posixAttr;
            localPid->func = func;
            localPid->arg = func_arg;
            localPid->attr = localAttr;
            localPid->flags = PAL_THREAD_MASK_NONE;
            localRc = pthread_attr_init(&posixAttr);
            if (localRc == 0) {
                /* Process the stack size */
                if (localPid->attr.stacksize != 0U) {
                    /* defined stack size - not 0 set default stack size for new thread */
                    localRc = pthread_attr_setstacksize(&posixAttr, localPid->attr.stacksize);
                }
                /* Process creation flags */
                if (localRc == 0) {
                    if (localPid->attr.flags & SXM_PAL_THREAD_FLAG_DETACHED) {
                        localRc = pthread_attr_setdetachstate(&posixAttr, PTHREAD_CREATE_DETACHED);
                        localPid->flags |= PAL_THREAD_MASK_DETACHED;
                    }
                    else {
                        localRc = pthread_attr_setdetachstate(&posixAttr, PTHREAD_CREATE_JOINABLE);
                    }
                }
                /* Thread creation */
                if (localRc == 0) {
                    localRc = pthread_create(&localPid->pid, &posixAttr, &pal_thread_func, localPid);
                }
                pthread_attr_destroy(&posixAttr);
            }
            if (localRc != 0) {
                pal_thread_destroy(localPid, SXM_PAL_FALSE);
                rc = SXM_EPAL_RESOURCE;
            }
            else if (pthread_mutex_lock(&gInstance.mtx) == 0) {
                pal_thread_link(localPid);
                *thread = localPid;
                pthread_mutex_unlock(&gInstance.mtx);
                rc = SXM_EPAL_OK;
            }
            else {
                pal_thread_destroy(localPid, SXM_PAL_FALSE);
                rc = SXM_EPAL_ERROR;
            }
        }
    }
    return rc;
}

/***************************************************************************//**
 * Join with a terminated thread.
 * \note if the function succeeds the thread instance becomes invalid
 *       and shall not be used further.
 *
 * \param[in] thread thread handle
 * 
 * \retval SXM_EPAL_OK Thread joined
 * \retval SXM_EPAL_UNSUPPORTED The operation is not supported for that thread
 * \retval SXM_EPAL_FAULT NULL-like arguments
 * \retval SXM_EPAL_ERROR Internal error detected
 *******************************************************************************/
SXMPALResultCode sxm_thread_join(SXMThread_t thread) {
    SXMPALResultCode rc;
    if (thread == SXM_PAL_THREAD_INVALID) {
        rc = SXM_EPAL_FAULT;
    }
    else if (pthread_join(thread->pid, NULL) == 0) {
        if (pthread_mutex_lock(&gInstance.mtx) == 0) {
            pal_thread_destroy(thread, SXM_PAL_TRUE);
            pthread_mutex_unlock(&gInstance.mtx);
            rc = SXM_EPAL_OK;
        }
        else {
            rc = SXM_EPAL_ERROR;
        }
    }
    else {
        rc = SXM_EPAL_UNSUPPORTED;
    }
    return rc;
}

/***************************************************************************//**
 * Detaches the thread
 *
 * \param[in] thread valid thread handle
 * \retval SXM_EPAL_OK Success
 * \retval SXM_EPAL_UNSUPPORTED The operation is not supported for that thread
 * \retval SXM_EPAL_FAULT NULL-like arguments
 * \retval SXM_EPAL_ERROR Internal error detected
 *******************************************************************************/
SXMPALResultCode sxm_thread_detach(SXMThread_t thread) {
    SXMPALResultCode rc;
    if (thread == SXM_PAL_THREAD_INVALID) {
        rc = SXM_EPAL_FAULT;
    }
    else if (pthread_detach(thread->pid) == 0) {
        if (pthread_mutex_lock(&gInstance.mtx) == 0) {
            if (thread->flags & PAL_THREAD_MASK_DETACHED) {
                pal_thread_destroy(thread, SXM_PAL_TRUE);
            }
            else {
                thread->flags |= PAL_THREAD_MASK_DETACHED;
            }
            pthread_mutex_unlock(&gInstance.mtx);
            rc = SXM_EPAL_OK;
        }
        else {
            rc = SXM_EPAL_ERROR;
        }
    }
    else {
        rc = SXM_EPAL_UNSUPPORTED;
    }
    return rc;
}

/***************************************************************************//**
 * Detects if the function called from the thread passed via argument
 *
 * \param[in] thread valid thread handle
 * \retval SXM_EPAL_OK The passed thread is the caller thread
 * \retval SXM_EPAL_FAULT NULL-like arguments
 * \retval SXM_EPAL_ERROR The passed thread is not the caller thread
 *
 *******************************************************************************/
SXMPALResultCode sxm_thread_isme(SXMThread_t thread) {
    SXMPALResultCode rc;
    if (thread == SXM_PAL_THREAD_INVALID) {
        rc = SXM_EPAL_FAULT;
    }
    else if (pthread_equal(thread->pid, pthread_self()) != 0) {
        rc = SXM_EPAL_OK;
    }
    else {
        rc = SXM_EPAL_ERROR;
    }
    return rc;
}

/***************************************************************************//**
 * Detects if the passed argument presents existing valid thread
 *
 * \param[in] thread valid thread handle
 * \retval SXM_EPAL_OK The passed thread is valid
 * \retval SXM_EPAL_FAULT NULL-like arguments
 * \retval SXM_EPAL_INVAL The passed thread is invalid
 * \retval SXM_EPAL_ERROR Internal error detected
 *******************************************************************************/
SXMPALResultCode sxm_thread_valid(SXMThread_t tid) {
    SXMPALResultCode rc;
    if (tid == SXM_PAL_THREAD_INVALID) {
        rc = SXM_EPAL_FAULT;
    }
    else if (pthread_mutex_lock(&gInstance.mtx) == 0) {
        SXMThread_t itr = gInstance.head;
        rc = SXM_EPAL_INVAL;
        while (itr != NULL) {
            if (itr == tid) {
                rc = SXM_EPAL_OK;
                break;
            }
            itr = itr->next;
        }
        pthread_mutex_unlock(&gInstance.mtx);
    }
    else {
        rc = SXM_EPAL_ERROR;
    }
    return rc;
}

#if SXM_PAL_THREAD_STATS
/***************************************************************************//**
 * Mimics the pthread_self() function to return the PAL thread instance
 * for the thread the function is being called.
 * \return valid instance of the SXMThread_t or
 *         #SXM_PAL_THREAD_INVALID in the case error or
 *                                 if the thread doesn't belong to the SXe PAL
 *******************************************************************************/
SXMThread_t sxm_thread_self(void) {
    pal_thread_key_init();
    return (SXMThread_t)pthread_getspecific(gInstance.key);
}
#endif

/***************************************************************************//**
 * Links the thread
 * \param[in] thread valid thread handle
 *******************************************************************************/
static void pal_thread_link(SXMThread_t thread) {
    thread->next = gInstance.head;
    thread->prev = NULL;

    if (gInstance.head != NULL) {
        gInstance.head->prev = thread;
        gInstance.head = thread;
    }
    if (gInstance.size == 0U) {
        gInstance.head = gInstance.tail = thread;
    }
    ++gInstance.size;
    return;
}

/***************************************************************************//**
 * Unlinks the thread
 * \param[in] thread valid thread handle
 *******************************************************************************/
static void pal_thread_unlink(SXMThread_t thread) {
    if (gInstance.size == 1U) {
        if ((gInstance.head == thread) && (gInstance.head == gInstance.tail)) {
            gInstance.head = gInstance.tail = NULL;
        }
    }
    else if (thread == gInstance.head) {
        gInstance.head = thread->next;
        gInstance.head->prev = NULL;
    }
    else if (thread == gInstance.tail) {
        gInstance.tail = thread->prev;
        gInstance.tail->next = NULL;
    }
    else {
        SXMThread_t after = thread->next;
        SXMThread_t before = thread->prev;
        after->prev = before;
        before->next = after;
    }
    thread->next = thread->prev = NULL;
    --gInstance.size;
    return;
}
/***************************************************************************//**
 * destroys the thread instance and all allocated resources
 * \param[in] thread valid thread handle
 * \param[in] bUnlink \p true if the unlink should be done or \p false - just destroy
 *******************************************************************************/
static void pal_thread_destroy(SXMThread_t thread, SXM_PAL_BOOL bUnlink) {
    if (bUnlink == SXM_PAL_TRUE) {
        pal_thread_unlink(thread);
    }
    sxm_free(thread);
    return;
}

/***************************************************************************//**
 * The pthread thread's function
 * \param[in] arg the thread instance
 *******************************************************************************/
static void* pal_thread_func(void *arg) {
    SXMThread_t thread = (SXMThread_t)arg;
#if SXM_PAL_THREAD_STATS
    /* Set key specific */
    pal_thread_key_init();
    pthread_setspecific(gInstance.key, thread);
#endif
    if (thread->attr.name[0] != '\0') {
        pal_thread_setname(&thread->attr.name[0]);
    }
    thread->func(thread->arg);
    if (pthread_mutex_lock(&gInstance.mtx) == 0) {
        if (thread->flags & PAL_THREAD_MASK_DETACHED) {
            pal_thread_destroy(thread, SXM_PAL_TRUE);
        }
        pthread_mutex_unlock(&gInstance.mtx);
    }
    return arg;
}

/***************************************************************************//**
 * Sets name for the pthread which is calling this function
 * \param[in] name null-terminated string to be used as a thread's name
 *******************************************************************************/
static void pal_thread_setname(const char *name) {
#if defined(WIN32)
#if defined(_MSC_VER) && (_MSC_VER != 1200)
    #define WIN32_THREAD_NAME_LEN_MAX (16)
    #define WIN32_MS_VC_EXCEPTION (0x406D1388)

    #pragma pack(push, 8)
    typedef struct tagTHREADNAME_INFO {
        DWORD dwType; // must be 0x1000
        LPCSTR szName; // pointer to name (in user addr space)
        DWORD dwThreadID; // thread ID (-1=caller thread)
        DWORD dwFlags; // reserved for future use, must be zero
    } THREADNAME_INFO;
    #pragma pack(pop)

    char thrName[WIN32_THREAD_NAME_LEN_MAX + 1]; 
    THREADNAME_INFO info;

    memset(&thrName[0], 0, sizeof(thrName));
    strncpy(&thrName[0], name, WIN32_THREAD_NAME_LEN_MAX);

    info.dwType = 0x1000;
    info.szName = thrName;
    info.dwThreadID = pthread_getw32threadid_np(pthread_self());
    info.dwFlags = 0;

    __try {
        RaiseException(WIN32_MS_VC_EXCEPTION, 0,
            sizeof(info)/sizeof(ULONG_PTR), (ULONG_PTR*)&info );
    }
    __except(EXCEPTION_EXECUTE_HANDLER)
    { }
#endif
#elif !(defined(HAVE_NO_PTHREAD_SETNAME))
#if defined(__APPLE__)
    pthread_setname_np(name);
#else
    pthread_setname_np(pthread_self(), name);
#endif
#endif
    return;
}

#if SXM_PAL_THREAD_STATS
/***************************************************************************//**
 * Once-handler to create the thread key
 *******************************************************************************/
static void pal_thread_key_once(void) {
    (void) pthread_key_create(&gInstance.key, &pal_thread_key_destructor);
    return;
}

/***************************************************************************//**
 * The thread key initializer
 *******************************************************************************/
static void pal_thread_key_init(void) {
    (void) pthread_once(&gInstance.key_once, &pal_thread_key_once);
    return;
}

/***************************************************************************//**
 * Thread-specific key destructor
 *******************************************************************************/
static void pal_thread_key_destructor(void *key) {
    SXMThread_t thread = (SXMThread_t)key;
    (void)thread;
    return;
}

#endif
