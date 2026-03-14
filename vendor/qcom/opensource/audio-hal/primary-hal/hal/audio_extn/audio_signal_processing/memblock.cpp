/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "audio_SignalProcessingMemblock"
//#define LOG_NDEBUG 0

//#define VERY_VERY_VERBOSE_LOGGING
#ifdef VERY_VERY_VERBOSE_LOGGING
#define ALOGVV ALOGV
#else
#define ALOGVV(a...) do { } while(0)
#endif

#include <errno.h>
#include <pthread.h>
#include <stdlib.h>
#include <unistd.h>
#include <sys/mman.h>
#include <sys/time.h>
#include <string.h>
#include <log/log.h>
#include <cutils/list.h>
#include <cutils/properties.h>

#include "memblock.h"

//#define MEMORY_CHECK // memory broken check
#ifdef MEMORY_CHECK
/* Avoid corrupted data in the queue */
#define MALLOC(a)                         \
    ({                                    \
        void *_p = NULL;                  \
        posix_memalign(&(_p), PAGE_SIZE, (a)); \
        _p;                               \
    })
#define MPROTECT_RO(a, b)   _mprotect_ro(a, b)
#define MPROTECT_RW(a, b)   _mprotect_rw(a, b)
#else
#define MALLOC(a)           malloc(a)
#define MPROTECT_RO(a, b)
#define MPROTECT_RW(a, b)
#endif // MEMORY_CHECK

#define TIMEOUT 300
#define MAX_QSIZE   (32 * 1024)

struct asp_memqueue {
    char name[32];
    pthread_mutex_t mutex;
    pthread_cond_t cond;
    pthread_condattr_t condAttr;
    bool alive;
    unsigned int pending;

    ssize_t block_size;
    ssize_t n_blocks;

    struct listnode list;
    struct listnode pool;
};

struct asp_memblock {
    void *data;
    ssize_t len;
    struct listnode node;
};

static timespec get_future_timespec(unsigned int ms)
{
    struct timespec now, due;
    clock_gettime(CLOCK_MONOTONIC, &now);
    due.tv_sec = now.tv_sec + ms / 1000;
    due.tv_nsec = now.tv_nsec + (ms % 1000) * 1000000;
    if (due.tv_nsec >= 1000000000) {
        due.tv_nsec -= 1000000000;
        due.tv_sec++;
    }
    return due;
}

#ifdef MEMORY_CHECK
static inline void _mprotect_ro(struct asp_memqueue *mq,
                                struct asp_memblock *mb) {
    if (mb && mb->data) {
        mprotect(mb->data, mq->block_size*2, PROT_READ);
    }
}

static inline void _mprotect_rw(struct asp_memqueue *mq,
                                struct asp_memblock *mb) {
    if (mb && mb->data) {
        mprotect(mb->data, mq->block_size*2, PROT_READ|PROT_WRITE);
    }
}
#endif  // MEMORY_CHECK


asp_memqueue *asp_queue_create(const char *name, int block_size, int n_blocks) {
    struct listnode *item;
    int i;

    asp_memqueue *mq = (asp_memqueue *) calloc(1, sizeof(asp_memqueue));
    if (!mq) {
        ALOGE("%s: could not allocate asp_memqueue %s", __func__, name);
        errno = ENOMEM;
        return NULL;
    }

    if (block_size * n_blocks > MAX_QSIZE) {
        ALOGE("%s: too large queue size (block_size:%d n_blocks:%d)",
              __func__, block_size, n_blocks);
        free(mq);
        errno = EINVAL;
        return NULL;
    }

    if (name) {
        strncpy(mq->name, name, sizeof(mq->name));
    } else {
        strncpy(mq->name, "unknown", sizeof(mq->name));
    }

    mq->block_size = block_size;
    mq->n_blocks = n_blocks;

    pthread_condattr_init(&mq->condAttr);
    pthread_condattr_setclock(&mq->condAttr, CLOCK_MONOTONIC);

    pthread_mutex_init(&mq->mutex, (const pthread_mutexattr_t *) NULL);
    pthread_cond_init(&mq->cond, &mq->condAttr);

    list_init(&mq->list);
    list_init(&mq->pool);

    // pool memblocks in advace
    for (i = 0; i < n_blocks; i++) {
        asp_memblock *mb = (asp_memblock *) calloc(1, sizeof(asp_memblock));
        if (!mb) {
            ALOGE("%s: could not allocate memblock %s", __func__, name);
            errno = ENOMEM;
            goto err;
        }

        mb->len = block_size;
        mb->data = MALLOC(mb->len);
        if (!mb->data) {
            ALOGE("%s: could not allocate memblock data %s", __func__, name);
            errno = ENOMEM;
            goto err;
        }
        ALOGV("[%s] allocate proc_buffer %p - %p", name, mb->data,
              (char *) mb->data + mb->len - 1);
        memset(mb->data, 0, mb->len);
        MPROTECT_RO(mq, mb);

        list_add_tail(&mq->pool, &mb->node);
    }
    mq->alive = true;
    mq->pending = 0;

    return mq;

    err:
    if (mq) {
        list_for_each(item, &mq->pool)
        {
            asp_memblock *mb = node_to_item(item, asp_memblock, node);
            if (mb->data) {
                MPROTECT_RW(mq, mb);
                free(mb->data);
                mb->data = NULL;
            }
            free(mb);
        }
        pthread_condattr_destroy(&mq->condAttr);
        pthread_cond_destroy(&mq->cond);
        pthread_mutex_destroy(&mq->mutex);

        free(mq);
    }

    return NULL;
}

void asp_queue_unblock(asp_memqueue *mq) {/* wakeup threads */
    pthread_mutex_lock(&mq->mutex);
    mq->alive = false;
    if (mq->pending > 0) {
        pthread_cond_broadcast(&mq->cond);
    }
    pthread_mutex_unlock(&mq->mutex);
}

void asp_queue_destroy(asp_memqueue *mq) {
    struct listnode *item;

    if (!mq)
        return;

    /* wakeup threads */
    pthread_mutex_lock(&mq->mutex);
    mq->alive = false;
    if (mq->pending > 0) {
        pthread_cond_broadcast(&mq->cond);
    }
    pthread_mutex_unlock(&mq->mutex);

    /* wait for pending thread (max 16ms) */
    for (int i = 0; i < 16 && mq->pending > 0; i++) {
        usleep(1000);
    }

    pthread_mutex_lock(&mq->mutex);

    list_for_each(item, &mq->list)
    {
        asp_memblock *mb = node_to_item(item, asp_memblock, node);
        if (mb->data) {
            MPROTECT_RW(mq, mb);
            free(mb->data);
            mb->data = NULL;
        }
        free(mb);
    }

    list_for_each(item, &mq->pool)
    {
        asp_memblock *mb = node_to_item(item, asp_memblock, node);
        if (mb->data) {
            MPROTECT_RW(mq, mb);
            free(mb->data);
            mb->data = NULL;
        }
        free(mb);
    }
    list_init(&mq->list);
    list_init(&mq->pool);

    pthread_mutex_unlock(&mq->mutex);

    pthread_condattr_destroy(&mq->condAttr);
    pthread_cond_destroy(&mq->cond);
    pthread_mutex_destroy(&mq->mutex);
    free(mq);
}

int asp_memblock_enqueue(asp_memqueue *mq, char *data, ssize_t length, bool wait) {
    asp_memblock *mb;
    struct listnode *item;
    ssize_t rem = length;
    char *src = data;
    ssize_t write_bytes;
    int ret = 0;

    if (!mq || !data || !length)
        return -EINVAL;

    pthread_mutex_lock(&mq->mutex);

    while (rem > 0 && mq->alive) {
        if (list_empty(&mq->pool)) {
            if (wait) {
                mq->pending++;
                pthread_cond_wait(&mq->cond, &mq->mutex);
                mq->pending--;
                continue;
            } else {
                /* dequeue from using list */
                item = list_head(&mq->list);
                mb = node_to_item(item, asp_memblock, node);
                mb->len = mq->block_size;
                list_remove(item);
            }
        } else {
            item = list_head(&mq->pool);
            mb = node_to_item(item, asp_memblock, node);
            list_remove(item);
        }

        MPROTECT_RW(mq, mb);
        write_bytes = rem > (ssize_t) mq->block_size ? mq->block_size : rem;
        mb->len = write_bytes;
        memcpy(mb->data, src, write_bytes);
        rem -= write_bytes;
        src += write_bytes;
        MPROTECT_RO(mq, mb);

        ALOGVV("%s: [%s] write:%zd rem:%zd", __func__, mq->name, write_bytes, rem);

        list_add_tail(&mq->list, &mb->node);
        /* wake up the dequeue waiting thread */
        pthread_cond_signal(&mq->cond);
    }

    if (!mq->alive) {
        ret = -EINTR;
    }
    pthread_mutex_unlock(&mq->mutex);

    return ret;
}

int asp_memblock_dequeue(asp_memqueue *mq, char *data, ssize_t length, bool wait) {
    asp_memblock *mb;
    struct listnode *item;
    ssize_t rem = length;
    char *dst = data;
    ssize_t read_bytes;
    int ret = 0;
    if (!mq || !data || !length)
        return -EINVAL;

    pthread_mutex_lock(&mq->mutex);

    while (rem > 0 && mq->alive) {
        if (list_empty(&mq->list)) {
            if (wait) {
                mq->pending++;
                pthread_cond_wait(&mq->cond, &mq->mutex);
                mq->pending--;
                continue;
            } else {
                ret = -ENODATA;
                break;
            }
        }

        item = list_head(&mq->list);
        mb = node_to_item(item, asp_memblock, node);

        read_bytes = rem > (ssize_t) mb->len ? mb->len : rem;
        memcpy(dst, mb->data, read_bytes);
        mb->len -= read_bytes;
        rem -= read_bytes;
        dst += read_bytes;

        ALOGVV("%s: [%s] read:%zd rem:%zd mb->len:%zd",
               __func__, mq->name, read_bytes, rem, mb->len);

        if (mb->len <= 0) {

            list_remove(item);
            MPROTECT_RW(mq, mb);
            mb->len = mq->block_size;
            memset(mb->data, 0, mb->len);
            MPROTECT_RO(mq, mb);
            list_add_tail(&mq->pool, &mb->node);

            /* wake up the enqueue waiting thread */
            pthread_cond_signal(&mq->cond);
        }
    }

    if (!mq->alive) {
        ret = -EINTR;
    }
    pthread_mutex_unlock(&mq->mutex);

    return ret;
}

int asp_memblock_dequeue_timed(asp_memqueue *mq, char *data, ssize_t length, bool wait) {
    asp_memblock *mb;
    struct listnode *item;
    ssize_t rem = length;
    char *dst = data;
    ssize_t read_bytes;
    int ret = 0;
    if (!mq || !data || !length)
        return -EINVAL;

    pthread_mutex_lock(&mq->mutex);

    while (rem > 0 && mq->alive) {
        if (list_empty(&mq->list)) {
            if (wait) {
                auto ts = get_future_timespec(TIMEOUT);
                mq->pending++;
                ret = pthread_cond_timedwait(&mq->cond, &mq->mutex, &ts);
                mq->pending--;
                if (ret == ETIMEDOUT) {
                    ALOGE("%s: Timeout during read", __func__);
                    if (list_empty(&mq->list)) {
                        ret = -ETIMEDOUT;
                        break;
                    }
                }
                continue;
            } else {
                ret = -ENODATA;
                break;
            }
        }

        item = list_head(&mq->list);
        mb = node_to_item(item, asp_memblock, node);

        read_bytes = rem > (ssize_t) mb->len ? mb->len : rem;
        memcpy(dst, mb->data, read_bytes);
        mb->len -= read_bytes;
        rem -= read_bytes;
        dst += read_bytes;

        ALOGVV("%s: [%s] read:%zd rem:%zd mb->len:%zd",
               __func__, mq->name, read_bytes, rem, mb->len);

        if (mb->len <= 0) {

            list_remove(item);
            MPROTECT_RW(mq, mb);
            mb->len = mq->block_size;
            memset(mb->data, 0, mb->len);
            MPROTECT_RO(mq, mb);
            list_add_tail(&mq->pool, &mb->node);

            /* wake up the enqueue waiting thread */
            pthread_cond_signal(&mq->cond);
        }
    }

    if (!mq->alive) {
        ret = -EINTR;
    }
    pthread_mutex_unlock(&mq->mutex);

    return ret;
}

int asp_queue_block_size(asp_memqueue *mq) {
    return mq->block_size;
}
