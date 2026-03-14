// -*- C++ -*-
/*
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "LocSvcMe_Batch"

#include "Batch.h"
#include "log/Macros.h"

namespace libgnssins {

Batch::Batch(BufferAllocators&& bufferAllocators) :
    mGnss(std::move(bufferAllocators.newAllocatorGnssCb)),
    mImAccel(std::move(bufferAllocators.newAllocatorImAccelCb)),
    mImGyro(std::move(bufferAllocators.newAllocatorImGyroCb)),
    mVcl(std::move(bufferAllocators.newAllocatorVclCb))
{
    initMutex(&mMutexXact);
    initMutex(&mMutex);
    initCond(&mCond);
}

Batch::~Batch()
{
    pthread_mutex_lock(&mMutex);
    pthread_mutex_lock(&mMutexXact);
    {
        mGnss.clear();
        mImAccel.clear();
        mImGyro.clear();
        mVcl.clear();
    }
    pthread_mutex_unlock(&mMutexXact);
    pthread_mutex_unlock(&mMutex);

    pthread_cond_destroy(&mCond);
    pthread_mutex_destroy(&mMutex);
    pthread_mutex_destroy(&mMutexXact);
}

int
Batch::transact(const Xact& xact)
{
    int ret = 0;

    uint32_t flags = BATCH_NONE_BITS;

    void* bufferGnss = nullptr;
    void* bufferImAccel = nullptr;
    void* bufferImGyro = nullptr;
    void* bufferVcl = nullptr;
    Msg msg{};

    pthread_mutex_lock(&mMutex);
    {
        flags = pendingBatch();
        while (!((flags & BATCH_GNSS_BIT) ||
                 ((flags & BATCH_INS_DATA_BITS) == BATCH_INS_DATA_BITS) ||
                 (flags & BATCH_MSG_BIT))) {
            pthread_cond_wait(&mCond, &mMutex);
            flags = pendingBatch();
        }

        if (flags & BATCH_GNSS_BIT) {
            if ((mGnss.validateBuffer(&bufferGnss) < 0) ||
                (bufferGnss == nullptr)) {
                LOC_LOGE("%s]: validateBuffer: bufferGnss=%p\n",
                         __func__, bufferGnss);
                bufferGnss = nullptr;
                ret = -EINVAL;
            }
        }

        if ((flags & BATCH_INS_DATA_BITS) == BATCH_INS_DATA_BITS) {
            bool validate = true;
            validate &= !((mImAccel.validateBuffer(&bufferImAccel) < 0) ||
                          (bufferImAccel == nullptr));
            validate &= !((mImGyro.validateBuffer(&bufferImGyro) < 0) ||
                          (bufferImGyro == nullptr));
            validate &= !((mVcl.validateBuffer(&bufferVcl) < 0) ||
                          (bufferVcl == nullptr));
            if (!validate) {
                LOC_LOGE("%s]: validateBuffer:"
                         " bufferImAccel=%p bufferImGyro=%p bufferVcl=%p\n",
                         __func__, bufferImAccel, bufferImGyro, bufferVcl);
                bufferImAccel = nullptr;
                bufferImGyro = nullptr;
                bufferVcl = nullptr;
                ret = -EINVAL;
            }
        }

        if (flags & BATCH_MSG_BIT) {
            msg = std::move(mMsgs.front());
            mMsgs.pop();
        }
    }
    pthread_mutex_unlock(&mMutex);

    pthread_mutex_lock(&mMutexXact);
    {
        if ((xact.gnssCb != nullptr) && (bufferGnss != nullptr)) {
            xact.gnssCb(bufferGnss);
        }

        if ((xact.imAccelCb != nullptr) && (bufferImAccel != nullptr)) {
            xact.imAccelCb(bufferImAccel);
        }

        if ((xact.imGyroCb != nullptr) && (bufferImGyro != nullptr)) {
            xact.imGyroCb(bufferImGyro);
        }

        if ((xact.vclCb != nullptr) && (bufferVcl != nullptr)) {
            xact.vclCb(bufferVcl);
        }

        if ((xact.msgCb != nullptr) && (flags & BATCH_MSG_BIT)) {
            xact.msgCb(std::move(msg));
        }
    }
    pthread_mutex_unlock(&mMutexXact);

    pthread_mutex_lock(&mMutex);
    {
        if (flags & BATCH_GNSS_BIT) {
            mGnss.invalidateBuffer();
        }

        if ((flags & BATCH_INS_DATA_BITS) == BATCH_INS_DATA_BITS) {
            mImAccel.invalidateBuffer();
            mImGyro.invalidateBuffer();
            mVcl.invalidateBuffer();
        }

        pthread_cond_broadcast(&mCond);
    }
    pthread_mutex_unlock(&mMutex);

    // *NOTE*
    // buffers are returned to pool.

    return ret;
}

uint32_t
Batch::pendingBatch()
{
    uint32_t flags = BATCH_NONE_BITS;

    if (mGnss.hasPendingBuffer()) {
        flags |= BATCH_GNSS_BIT;
    }

    if (mImAccel.hasPendingBuffer()) {
        flags |= BATCH_IM_ACCEL_BIT;
    }

    if (mImGyro.hasPendingBuffer()) {
        flags |= BATCH_IM_GYRO_BIT;
    }

    if (mVcl.hasPendingBuffer()) {
        flags |= BATCH_VCL_BIT;
    }

    if (!mMsgs.empty()) {
        flags |= BATCH_MSG_BIT;
    }

    return flags;
}

int
Batch::initMutex(pthread_mutex_t* mutex)
{
    pthread_mutexattr_t mutexattr;
    pthread_mutexattr_init(&mutexattr);
    int ret = pthread_mutex_init(mutex, &mutexattr);
    pthread_mutexattr_destroy(&mutexattr);
    return ret;
}

int
Batch::initCond(pthread_cond_t* cond)
{
    pthread_condattr_t condattr;
    pthread_condattr_init(&condattr);
#if defined(__linux__)
    pthread_condattr_setclock(&condattr, CLOCK_MONOTONIC);
#endif
    int ret = pthread_cond_init(cond, &condattr);
    pthread_condattr_destroy(&condattr);
    return ret;
}

}  // namespace libgnssins
