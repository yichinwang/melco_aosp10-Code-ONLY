/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "RingBuffer"
#define LOG_NDEBUG 0

#include <log/log.h>

//#define VERY_VERY_VERBOSE_LOGGING
#ifdef VERY_VERY_VERBOSE_LOGGING
#define ALOGVV ALOGV
#else
#define ALOGVV(a...) ((void)0)
#endif

#include "RingBuffer.h"

RingBuffer::RingBuffer(unsigned int size)
    : mLength(0)
    , mReadIndex(0)
    , mWriteIndex(0)
    , mHead(nullptr) {

    ALOGVV("%s: size %u", __func__, size);

    mHead = (char *) calloc(size + 1, sizeof(char));

    if (mHead == nullptr) {
        ALOGE("%s: cannot calloc memory for ringBuffer->head", __func__);
        return; // ERROR;
    }

    mLength = size + 1;
}

RingBuffer::~RingBuffer() {
    ALOGVV("%s", __func__);

    free(mHead);
}

int RingBuffer::getFreeBytes() {
    ALOGVV("%s", __func__);

    int bytes = 0;

    if (mHead == nullptr) {
        ALOGE("%s: No memory allocation for ringBuffer->head", __func__);
        return ERROR;
    }
    if (mWriteIndex == mReadIndex) {
        bytes = mLength - 1;
    } else if (mWriteIndex > mReadIndex) {
        bytes = mReadIndex - mWriteIndex + mLength - 1;
    } else {
        bytes = mReadIndex - mWriteIndex - 1;
    }
    ALOGVV("%s: return %d", __func__, bytes);
    return bytes;
}

int RingBuffer::getAvailableBytes() {
    int returnValue = 0;
    ALOGVV("%s", __func__);

    if (mHead == nullptr) {
        ALOGE("%s: No memory allocation for ringBuffer->head", __func__);
        return ERROR;
    }

    returnValue = mLength - getFreeBytes();
    ALOGVV("%s return: %d", __func__, returnValue);
    return returnValue;
}

int RingBuffer::insert(const char *data, int size) {
    ALOGVV("%s: size %d bytes", __func__, size);

    int writtenBytes = 0;

    if (mHead == nullptr) {
        ALOGE("%s: No memory allocation for ringBuffer->head", __func__);
        return ERROR;
    }

    int bytes = getFreeBytes();

    writtenBytes = (bytes < size) ? bytes : size;

    for (int i = 0; i < writtenBytes; ++i) {
        mHead[mWriteIndex] = data[i];
        mWriteIndex++;

        if (mWriteIndex == mLength) {
            mWriteIndex = 0;
        }
    }
    ALOGVV("%s return: %d", __func__, writtenBytes);
    return writtenBytes;
}

int RingBuffer::insertLocked(const char *data, int size, std::mutex &mutex) {
    ALOGVV("%s: size %d bytes", __func__, size);

    if (mHead == nullptr) {
        ALOGE("%s: No memory allocation for ringBuffer->head", __func__);
        return ERROR;
    }

    std::unique_lock<std::mutex> lk(mutex);
    return insert(data, size);
}

int RingBuffer::extract(char *data, int size) {
    ALOGVV("%s: size %d bytes", __func__, size);

    int availableBytes = 0;
    int extractedBytes = 0;

    if (mHead == nullptr) {
        ALOGE("%s: No memory allocation for ringBuffer->head", __func__);
        return ERROR;
    }

    availableBytes = mLength - getFreeBytes() - 1;
    extractedBytes = (availableBytes < size) ? availableBytes : size;

    for (int i = 0; i < extractedBytes; ++i) {
        data[i] = mHead[mReadIndex];

        mReadIndex++;
        if (mReadIndex == mLength) {
            mReadIndex = 0;
        }
    }
    ALOGVV("%s return: %d", __func__, extractedBytes);
    return extractedBytes;
}

int RingBuffer::extractLocked(char *data, int size, std::mutex &mutex) {
    ALOGVV("%s: size %d bytes", __func__, size);

    if (mHead == nullptr) {
        ALOGE("%s: No memory allocation for ringBuffer->head", __func__);
        return ERROR;
    }

    std::unique_lock<std::mutex> lk(mutex);
    return extract(data, size);
}
