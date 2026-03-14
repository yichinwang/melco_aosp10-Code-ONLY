/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 * \file sxm_pal_memory.c
 * \author Alexander Pylchagin
 * \date 11/17/2018
 * 
 * PAL Memory Related Implementation
 * 
 ******************************************************************************/

#include <stdio.h>
#include <string.h>
#include "sxm_pal_posix.h"

#define UNUSED_VAR(_x) ((void)_x)

#if SXM_PAL_MEM_STATS
#   define _GNU_SOURCE
#   include <pthread.h>
#   include <errno.h>
#   ifdef WIN32
#       include <Windows.h>
#       if SXM_PAL_MEMEX_STATS
#           include <DbgHelp.h>
#       endif
#   else
#   if !defined(ANDROID) && (defined(__linux__) || defined(__APPLE__))
#       if SXM_PAL_MEMEX_STATS
#           include <execinfo.h>
#           include <sys/types.h>
#       endif
#   endif
#endif

/** Turn on MSVS embedded memory tracking mechanism */
#ifdef _MSC_VER
#   define _CRTDBG_MAP_ALLOC
#   include <stdlib.h>
#   include <crtdbg.h>
#endif

/** Defines number of simultaneously allocations under track */
#ifndef SXM_MEM_BLOCK_TRACK_MAX
#   define SXM_MEM_BLOCK_TRACK_MAX (8192)
#endif
/** Block signature */
#define SXM_MEM_BLOCK_SIG ((size_t)0xFEEDF00D)
/** End-of-block footprint (guardian) */
#define SXM_MEM_BLOCK_FOOTPRINT ((size_t)0xDEADD00D)
/** Defines number of skipped function inside the trace */
#define SXM_MEM_TRACE_SKIP  (1)
/** Defines max captured trace depth */
#define SXM_MEM_TRACE_DEPTH (8)
#ifdef WIN32
/** Defines max function name */
#   define SXM_MEM_TRACK_STACK_FUNC_NAME_MAX (256)
#endif

/** Calculates aligned size */
#define SXM_MEM_SIZE_ALIGN(_s) \
    ((((_s) + sizeof(size_t) - 1) / sizeof(size_t)) * sizeof(size_t))

/** Calculates and provides access to mem block footprint location
 * \param[in] _p mem block
 * \param[in] _s aligned user's block size
 */
#define SXM_MEM_FOOTPRINT_ADDR(_p, _s) \
    (*((size_t*)((unsigned char*)((SXE_MEM_BLOCK*)(_p) + 1) + (_s))))

#if SXM_PAL_THREAD_STATS
typedef SXMThread_t SxeMemBlockTid_t;
#else
typedef size_t SxeMemBlockTid_t;
#endif

/** Memory block descriptor */
typedef struct _sxe_mem_block {
    size_t sig; //!< Simple memory signature
    size_t seq; //!< Sequence number
    size_t size; //!< Block size
    size_t count; //!< Number if allocated blocks of same size
    size_t lives; //!< Number of reallocations (0 means no one)
    char tp; //!< c(alloc), m(alloc), r(ealloc)
    SxeMemBlockTid_t threadId; //!< The thread identifier
    volatile struct _sxe_mem_block **self; //!< Self location within the pool
    SXMTimeSpec ts; //!< Time spec
#if SXM_PAL_MEMEX_STATS
    int nTraceLen; //!< Trace len/depth
#   ifdef WIN32 
    PVOID aTrace[SXM_MEM_TRACE_DEPTH];
#   elif !defined(ANDROID) && (defined(__linux__) || defined(__APPLE__))
    void *aTrace[SXM_MEM_TRACE_DEPTH + SXM_MEM_TRACE_SKIP];
#   endif
#endif
} SXE_MEM_BLOCK;

static volatile size_t gMemMaxSize = 0;
static volatile size_t gMemMaxBlocks = 0;
static volatile size_t gMemTotalSize = 0;
static volatile size_t gMemTotalBlocks = 0;
static volatile size_t gMemNextSeq = 0;
static SXM_FILE *gMemFile = NULL;
#if SXM_PAL_MEMEX_STATS
static pthread_once_t gMemTrackerOnce;
#endif

static pthread_mutex_t gMemMutex = PTHREAD_MUTEX_INITIALIZER;
#define MEM_LOCK() pthread_mutex_lock(&gMemMutex)
#define MEM_UNLOCK() pthread_mutex_unlock(&gMemMutex)
static volatile SXE_MEM_BLOCK* gBlocks[SXM_MEM_BLOCK_TRACK_MAX];
static volatile size_t gBlocksLastEmptyFound = 0;

/***************************************************************************//**
 * Provides Thread ID
 * \param[in] pBlock the allocated memory block
 ******************************************************************************/
static SxeMemBlockTid_t mem_tid(const volatile SXE_MEM_BLOCK *pBlock) {
    if (pBlock != NULL) {
        return pBlock->threadId;
    }
#if SXM_PAL_THREAD_STATS
    return sxm_thread_self();
#elif defined(WIN32)
    return (SxeMemBlockTid_t)GetCurrentThreadId();
#else
    return (SxeMemBlockTid_t)pthread_self();
#endif
}

/***************************************************************************//**
 * Dump the info about the allocation in short form into the file
 * \note this function must be called under the lock (\ref gMemMutex)
 * \param[in] pBlock the allocated memory block
 ******************************************************************************/
static void mem_file_dump(const volatile SXE_MEM_BLOCK *pBlock, SXM_PAL_BOOL bIsFree) {
    if (gMemFile != NULL) {
        SXMTimeSpec ts = { 0, 0L };
        if (bIsFree == SXM_PAL_TRUE) {
            sxm_clock_gettime(SXM_PAL_CLOCK_MONO, &ts);
        }
        sxm_fprintf(gMemFile,
            "%u|%6u.%09u|%p|%6u.%09u|%p|%c|%u|%u|%u|%u\n",
            (unsigned int)pBlock->seq,
            (unsigned int)pBlock->ts.tv_sec, (unsigned int)pBlock->ts.tv_nsec, (void*)mem_tid(pBlock),
            (unsigned int)ts.tv_sec, (unsigned int)ts.tv_nsec, (void*)mem_tid(NULL),
            pBlock->tp,
            (unsigned int)pBlock->lives,
            (unsigned int)pBlock->size, (unsigned int)pBlock->count, (unsigned int)(pBlock->size * pBlock->count)
        );
    }
    return;
}

#if SXM_PAL_MEMEX_STATS
/***************************************************************************//**
 * The memory tracker initialization function for the once
 ******************************************************************************/
static void mem_track_init_once(void) {
#ifdef WIN32
    SymInitialize(GetCurrentProcess(), NULL, TRUE);
#endif
    return;
}

/***************************************************************************//**
 * Performers lazy initialization of the memory tracker via once
 ******************************************************************************/
static void mem_track_init(void) {
    (void)pthread_once(&gMemTrackerOnce, &mem_track_init_once);
    return;
}

/***************************************************************************//**
 * Captures the trace at the place of the function call skipping the function
 * itself.
 * \param[in] pBlock the allocated memory block
 ******************************************************************************/
static void mem_trace_capture(volatile SXE_MEM_BLOCK *pBlock) {
#ifdef WIN32
    pBlock->nTraceLen =
        (int)CaptureStackBackTrace(SXM_MEM_TRACE_SKIP, SXM_MEM_TRACE_DEPTH,
                                   (PVOID*)&pBlock->aTrace[0], NULL);
#elif !defined(ANDROID) && (defined(__linux__) || defined(__APPLE__))
    pBlock->nTraceLen = backtrace((void**)&pBlock->aTrace[0],
                                  SXM_MEM_TRACE_SKIP + SXM_MEM_TRACE_DEPTH);
#endif
    return;
}

/***************************************************************************//**
 * Captures the trace at the place of the function call skipping the function
 * itself.
 * \param[in] pBlock the allocated memory block
 ******************************************************************************/
static void mem_trace_dump(SXM_FILE *pFile, const volatile SXE_MEM_BLOCK *pBlock) {
#ifdef WIN32
    HANDLE process = GetCurrentProcess();
    SYMBOL_INFO *symbol;
    symbol = (SYMBOL_INFO *)calloc(1, sizeof(*symbol) + SXM_MEM_TRACK_STACK_FUNC_NAME_MAX * sizeof(char));
    if (symbol != NULL) {
        int idx;
        symbol->SizeOfStruct = sizeof(*symbol);
        symbol->MaxNameLen = SXM_MEM_TRACK_STACK_FUNC_NAME_MAX;
        for (idx = 0; idx < pBlock->nTraceLen; ++idx) {
            (void)SymFromAddr(process, (DWORD64)pBlock->aTrace[idx], NULL, symbol);
            sxm_fprintf(pFile, "%2d : [%llu] %s\n", idx, symbol->Address, symbol->Name);
        }
        free(symbol);
    }
#elif !defined(ANDROID) && (defined(__linux__) || defined(__APPLE__))
    char **strings = backtrace_symbols((void* const *)&pBlock->aTrace[0], pBlock->nTraceLen);
    if (strings != NULL) {
        int idx;
        for (idx = SXM_MEM_TRACE_SKIP; idx < pBlock->nTraceLen; ++idx) {
            sxm_fprintf(pFile, "%2d : [%p] %s\n", idx, pBlock->aTrace[idx], strings[idx]);
        }
        free(strings);
    }
#endif
    return;
}

#else
#define mem_track_init()
#define mem_trace_capture(pBlock)
#define mem_trace_dump(pFile, pBlock)
#endif

/***************************************************************************//**
 * Inserts the memory block into the pool.
 * \note This function must be called under lock
 *
 * \param[in] size number of bytes to allocate
 * \param[in] fl the source file where function is called
 * \param[in] ln the line where the function is called
 *******************************************************************************/
static void mem_pool_insert(volatile SXE_MEM_BLOCK *pBlock) {
    ++gMemTotalBlocks;
    gMemTotalSize += (pBlock->size * pBlock->count);
    if (gMemMaxBlocks < gMemTotalBlocks) {
        ++gMemMaxBlocks;
    }
    if (gMemMaxSize < gMemTotalSize) {
        gMemMaxSize = gMemTotalSize;
    }
    if (pBlock->self == NULL) {
        size_t idx, itr;
        for (itr = 0, idx = gBlocksLastEmptyFound;
            itr < sizeof(gBlocks) / sizeof(*gBlocks);
            ++itr, idx = ((idx + 1) % SXM_MEM_BLOCK_TRACK_MAX))
        {
            if (gBlocks[idx] == NULL) {
                gBlocks[idx] = pBlock;
                pBlock->self = &gBlocks[idx];
                gBlocksLastEmptyFound = idx;
                break;
            }
        }
    }
    else {
        *pBlock->self = pBlock;
    }
    return;
}

/***************************************************************************//**
 * SXe version of malloc with memory fingerprints
 *
 * \param[in] size number of bytes to allocate
 * \param[in] fl the source file where function is called
 * \param[in] ln the line where the function is called
 *******************************************************************************/
void* sxm_malloc(size_t size) {
    void *p;
    const size_t tAligned = SXM_MEM_SIZE_ALIGN(size);
    mem_track_init();
    p = malloc(sizeof(SXE_MEM_BLOCK) + tAligned + sizeof(size_t));
    if (p != NULL) {
        volatile SXE_MEM_BLOCK *pBlock = (SXE_MEM_BLOCK *)p;
        pBlock->sig = SXM_MEM_BLOCK_SIG;
        pBlock->seq = gMemNextSeq++;
        pBlock->size = size;
        pBlock->count = 1;
        pBlock->lives = 0;
        pBlock->tp = 'm';
        pBlock->threadId = mem_tid(NULL);
        pBlock->self = NULL;
        sxm_clock_gettime(SXM_PAL_CLOCK_MONO, (SXMTimeSpec *)&pBlock->ts);
        mem_trace_capture(pBlock);
        SXM_MEM_FOOTPRINT_ADDR(p, tAligned) = SXM_MEM_BLOCK_FOOTPRINT;
        MEM_LOCK();
        mem_pool_insert(pBlock);
        MEM_UNLOCK();
    }
    return (p != NULL) ? ((SXE_MEM_BLOCK*)p + 1) : NULL;
}

/***************************************************************************//**
 * SXe version of calloc with memory fingerprints
 *
 * \param[in] count number of elements to allocate
 * \param[in] size size of each element
 * \param[in] fl the source file where function is called
 * \param[in] ln the line where the function is called
 *
 *******************************************************************************/
void* sxm_calloc(size_t count, size_t size) {
    void *p;
    const size_t tAligned = SXM_MEM_SIZE_ALIGN(count * size);
    mem_track_init();
    p = calloc(1, sizeof(SXE_MEM_BLOCK) + tAligned + sizeof(size_t));
    if (p != NULL) {
        volatile SXE_MEM_BLOCK *pBlock = (SXE_MEM_BLOCK *)p;
        pBlock->sig = SXM_MEM_BLOCK_SIG;
        pBlock->seq = gMemNextSeq++;
        pBlock->size = size;
        pBlock->count = count;
        pBlock->tp = 'c';
        pBlock->threadId = mem_tid(NULL);
        pBlock->self = NULL;
        sxm_clock_gettime(SXM_PAL_CLOCK_MONO, (SXMTimeSpec *)&pBlock->ts);
        mem_trace_capture(pBlock);
        SXM_MEM_FOOTPRINT_ADDR(p, tAligned) = SXM_MEM_BLOCK_FOOTPRINT;
        MEM_LOCK();
        mem_pool_insert(pBlock);
        MEM_UNLOCK();
    }
    return (p != NULL) ? ((SXE_MEM_BLOCK*)p + 1) : NULL;
}

/***************************************************************************//**
 * SXe version of realloc with memory fingerprints
 *
 * \param[in] p Pointer to a memory block previously allocated with sxe_malloc, sxe_calloc or sxe_realloc.
 * \param[in] size New size for the memory block, in bytes.
 * \param[in] fl the source file where function is called
 * \param[in] ln the line where the function is called
 *
 *******************************************************************************/
void* sxm_realloc(void *p, size_t size)
{
    volatile SXE_MEM_BLOCK *pb = (p != NULL) ? ((SXE_MEM_BLOCK*)p - 1) : NULL;
    const size_t tAligned = SXM_MEM_SIZE_ALIGN(size);
    void *pOut = realloc((void*)pb, sizeof(SXE_MEM_BLOCK) + tAligned + sizeof(size_t));
    if (pOut != NULL) {
        volatile SXE_MEM_BLOCK *pBlock = (SXE_MEM_BLOCK *)pOut;
        /* put info about re-allocated block first */
        if (p != NULL) {
            MEM_LOCK();
            --gMemTotalBlocks;
            gMemTotalSize -= pBlock->count * pBlock->size;
            mem_file_dump(pBlock, SXM_PAL_TRUE);
            MEM_UNLOCK();
            ++pBlock->lives;
        }
        else {
            pBlock->lives = 0;
        }
        pBlock->sig = SXM_MEM_BLOCK_SIG;
        pBlock->seq = gMemNextSeq++;
        pBlock->size = size;
        pBlock->count = 1U;
        pBlock->tp = 'r';
        pBlock->threadId = mem_tid(NULL);
        sxm_clock_gettime(SXM_PAL_CLOCK_MONO, (SXMTimeSpec *)&pBlock->ts);
        mem_trace_capture(pBlock);
        SXM_MEM_FOOTPRINT_ADDR(pOut, tAligned) = SXM_MEM_BLOCK_FOOTPRINT;
        MEM_LOCK();
        mem_pool_insert(pBlock);
        MEM_UNLOCK();
    }
    return (pOut != NULL) ? ((SXE_MEM_BLOCK*)pOut + 1) : NULL;
}

/***************************************************************************//**
 * SXe version of free with memory fingerprints
 *
 * \param[in] p address of the memory to be released
 * \param[in] fl the source file where function is called
 * \param[in] ln the line where the function is called
 *
 *******************************************************************************/
void sxm_free(void *p)
{
    if (p != NULL) {
        volatile SXE_MEM_BLOCK *pBlock = (SXE_MEM_BLOCK*)p - 1;
        if (pBlock->sig == SXM_MEM_BLOCK_SIG) {
            const size_t totalSize = pBlock->size * pBlock->count;
            p = (SXE_MEM_BLOCK*)p - 1; /* re-arrange the pointer */
            /* Check buffer overrun */
            if (SXM_MEM_FOOTPRINT_ADDR(pBlock, SXM_MEM_SIZE_ALIGN(totalSize)) != SXM_MEM_BLOCK_FOOTPRINT) {
                sxm_fprintf(sxm_stderr(), "[MEM FAILURE] Memory overflow detected for %p", p);
            }
            /* Clean up signatures */
            pBlock->sig = ~SXM_MEM_BLOCK_SIG;
            SXM_MEM_FOOTPRINT_ADDR(pBlock, SXM_MEM_SIZE_ALIGN(totalSize)) = ~SXM_MEM_BLOCK_FOOTPRINT;
            MEM_LOCK();
            mem_file_dump(pBlock, SXM_PAL_TRUE);

            --gMemTotalBlocks;
            gMemTotalSize -= totalSize;
            if (pBlock->self != NULL) {
                /* Looks like the block is inside the pool, check it */
                if ((*pBlock->self) == pBlock) {
                    /* The pool item is fine, clean the reference */
                    *pBlock->self = NULL;
                    /* Keep just released block as the next free one */
                    gBlocksLastEmptyFound = (size_t)(pBlock->self - &gBlocks[0]);
                }
                else {
                    sxm_fprintf(sxm_stderr(), "[MEM FAILURE] Incorrect pool link for %p", p);
                }
            }
            MEM_UNLOCK();
        }
        else {
            sxm_fprintf(sxm_stderr(), "[MEM FAILURE] Incorrect deallocation for %p", p);
        }
    }
    free(p);
    return;
}

#else /* SXM_PAL_MEM_STATS */

void* sxm_malloc(size_t size) {
    return malloc(size);
}

void* sxm_calloc(size_t count, size_t size) {
    return calloc(count, size);
}

void* sxm_realloc(void *p, size_t size) {
    return realloc(p, size);
}

void sxm_free(void* p) {
    free(p);
    return;
}

#endif /* SXM_PAL_MEM_STATS */

/***************************************************************************//**
 * Own \p strdup replica to make sure the memory allocations are going
 * thru the PAL memory manager
 *******************************************************************************/
char * sxm_strdup(const char * s) {
    char * result;
    if (s != NULL) {
        const size_t len = strlen(s) + 1U;
        result = sxm_malloc(len);
        if (result != NULL) {
            memcpy(result, s, len);
        }
    }
    else {
        result = NULL;
    }
    return result;
}

/***************************************************************************//**
 * Provides memory statistics
 *
 * \param[out] totalBlocks total number of allocated blocks for now
 * \param[out] totalSize total number of allocated bytes for now
 * \param[out] maxBlocks max number of allocated blocks for now
 * \param[out] maxSize max number of allocated bytes for now
 * 
 * \retval SXM_EPAL_OK in the case of success
 * \retval SXM_EPAL_UNSUPPORTED The operation is unsupported
 *******************************************************************************/
SXMPALResultCode sxm_pal_posix_mem_stat(size_t *totalBlocks, size_t *totalSize,
                                        size_t *maxBlocks, size_t *maxSize)
{
#if SXM_PAL_MEM_STATS
    size_t idx;
    MEM_LOCK();
    *totalBlocks = gMemTotalBlocks;
    *totalSize = gMemTotalSize;
    *maxBlocks = gMemMaxBlocks;
    *maxSize = gMemMaxSize;

    for (idx = 0; idx < (sizeof(gBlocks) / sizeof(*gBlocks)); ++idx) {
        if (gBlocks[idx] != NULL) {
            const volatile SXE_MEM_BLOCK *pBlk = gBlocks[idx];
            sxm_fprintf(sxm_stdout(), "[%p] %6u: %c, %u x %u = %u\n",
                (void*)mem_tid(pBlk), (unsigned int)pBlk->seq, pBlk->tp,
                (unsigned int)pBlk->size, (unsigned int)pBlk->count,
                (unsigned int)(pBlk->size * pBlk->count));
            mem_trace_dump(sxm_stdout(), pBlk);
        }
    } 
    MEM_UNLOCK();
    return SXM_EPAL_OK;
#else
    UNUSED_VAR(totalBlocks);
    UNUSED_VAR(totalSize);
    UNUSED_VAR(maxBlocks);
    UNUSED_VAR(maxSize);

    return SXM_EPAL_UNSUPPORTED;
#endif
}

/***************************************************************************//**
 * Triggers file logging for memory allocation statistics
 *
 * \param[in] pFilePath file path. Provide NULL to stop logging
 * 
 * \retval SXM_EPAL_OK in the case of success
 * \retval SXM_EPAL_UNSUPPORTED The operation is unsupported
 *******************************************************************************/
SXM_PAL_API_LOCAL SXMPALResultCode sxm_pal_posix_mem_dump(const char *pFilePath) {
#if SXM_PAL_MEM_STATS
    MEM_LOCK();
    if ((gMemFile == NULL) && (pFilePath != NULL)) {
        /* start file logging */
        gMemFile = sxm_fopen(pFilePath, "wt");
        if (gMemFile == NULL) {
            sxm_fprintf(sxm_stderr(), "failed to open file %s, errno=%d", pFilePath, errno);
        }
        else {
            /* Put the file header for further log processing */
            sxm_fputs("ID|START|STID|END|ETID|FILE|LINE|TYPE|LIVES|SIZE|COUNT|TOTAL\n", gMemFile);
        }
    }
    else if ((gMemFile != NULL) && (pFilePath == NULL)) {
        size_t idx;
        /* lets print out currently existing blocks, which are not released yet */
        for (idx = 0; idx < (sizeof(gBlocks) / sizeof(*gBlocks)); ++idx) {
            if (gBlocks[idx] != NULL) {
                const volatile SXE_MEM_BLOCK *pBlk = gBlocks[idx];
                mem_file_dump(pBlk, SXM_PAL_FALSE);
            }
        }

        /* stop file logging */
        sxm_fclose(gMemFile);
        gMemFile = NULL;
    }
    else {
        /* nothing to do here */
    }
    MEM_UNLOCK();
    return SXM_EPAL_OK;
#else
    UNUSED_VAR(pFilePath);

    return SXM_EPAL_UNSUPPORTED;
#endif
}
