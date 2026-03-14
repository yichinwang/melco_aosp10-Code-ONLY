/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AudioHalStream.h"

#define LOG_TAG "audio_AudioHalStream"
#define LOG_NDEBUG 0

#include <log/log.h>

//#define VERY_VERY_VERBOSE_LOGGING
#ifdef VERY_VERY_VERBOSE_LOGGING
#define ALOGVV ALOGV
#else
#define ALOGVV(a...) ((void)0)
#endif

#define N_BLOCKS 2
#define BLOCK_SIZE FRAMES_TO_BYTES(FRAME_SIZE,4) //4 channel

AudioHalStream::AudioHalStream(int channels) {
    memqueue = asp_queue_create("one", BLOCK_SIZE, N_BLOCKS);
    mChannels = channels;
}

int AudioHalStream::start() {
    ALOGVV(__func__);
    mStarted = true;
    return 0;
}

int AudioHalStream::stop() {
    ALOGVV(__func__);
    mStarted = false;
    asp_queue_unblock(memqueue);
    return 0;
}

bool AudioHalStream::isStarted() {
    ALOGVV(__func__);
    return mStarted;
}

int AudioHalStream::write(void *buff, size_t size) {
    ALOGVV("%s *buff", __func__);
    if (mStarted) {
        asp_memblock_enqueue(memqueue, static_cast<char *>(buff), FRAMES_TO_BYTES(size, mChannels), false);
    } else {
        ALOGE("%s stream not started", __func__);
        return -1;
    }
    return 0;
}

int AudioHalStream::write(short **buff, size_t size) {
    short buffer[BLOCK_SIZE / 2] = {0};
    size_t size_in_bytes = FRAMES_TO_BYTES(size, mChannels);
    ALOGVV("%s **buff size %zu, size_in_bytes %zu", __func__, size, size_in_bytes);

    if (mStarted) {
        if (mChannels == 1) {
            asp_memblock_enqueue(memqueue, reinterpret_cast<char *>(buff[0]), size_in_bytes, false);
        } else {
            for (uint i = 0, j = 0; i < size; ++i) {//transform from two buffers to one with two channels
                buffer[j++] = buff[0][i];
                buffer[j++] = buff[0][i];//TODO there should be 1 rcv_proc!
            }
            asp_memblock_enqueue(memqueue, reinterpret_cast<char *>(buffer), size_in_bytes, false);
        }
    } else {
        ALOGE("%s stream not started", __func__);
        return -1;
    }
    return 0;
}

int AudioHalStream::read(void *buff, size_t size) {
    ALOGVV("%s *buff", __func__);
    if (mStarted) {
        // use read from queue with timeout to avoid AudioHal stuck
        if (!asp_memblock_dequeue_timed(memqueue, static_cast<char *>(buff),
            FRAMES_TO_BYTES(size, mChannels), true)) {
        } else {
            ALOGE("%s dequeue error", __func__);
            return -1;
        }
    } else {
        ALOGE("%s stream not started", __func__);
        return -1;
    }
    return 0;
}

int AudioHalStream::read(short **buff, size_t size) {
    short buffer[BLOCK_SIZE] = {0};
    size_t size_in_bytes = FRAMES_TO_BYTES(size, mChannels);

    ALOGVV("%s **buff size %zu, size_in_bytes %zu", __func__, size, size_in_bytes);
    if (mStarted) {
        if (mChannels == 1) {
            if (!asp_memblock_dequeue(memqueue, reinterpret_cast<char *>(buff[0]), size_in_bytes, true)) {
            } else {
                ALOGE("%s dequeue error", __func__);
                return -1;
            }

        } else {
            int ret = asp_memblock_dequeue(memqueue, reinterpret_cast<char *>(buffer), size_in_bytes, true);
            if (!ret) {
                for (uint i = 0, j = 0; i < size; ++i) {
                    // Copy REF sample from first channel
                    buff[0][i] = buffer[j++];
                    // Skip REF sample from second channel
                    j++;
                }
            } else {
                ALOGE("%s dequeue error", __func__);
                return -1;
            }
        }
    } else {
        ALOGE("%s stream not started", __func__);
        return -1;
    }

    return 0;
}

int AudioHalStream::read(short **micIn, short **refIn, size_t size) {
    short buffer[BLOCK_SIZE] = {0};
    size_t size_in_bytes = FRAMES_TO_BYTES(size, mChannels);
    ALOGVV("%s size %zu, size_in_bytes %zu", __func__, size, size_in_bytes);
    if (mStarted) {
        if (!asp_memblock_dequeue(memqueue, reinterpret_cast<char *>(buffer), size_in_bytes, true)) {
            for (uint i = 0, j = 0; i < size; ++i) {
                // Copy 2 samples for each channels (left and right)
                micIn[0][i] = buffer[j++];
                micIn[1][i] = buffer[j++];
                // Copy REF sample from first channel
                refIn[0][i] = buffer[j++];
                // Skip REF sample from second channel
                j++;
            }
        } else {
            ALOGD("%s dequeue error", __func__);
            return -1;
        }
    } else {
        ALOGE("%s stream not started", __func__);
        return -1;
    }

    return 0;
}

int AudioHalStream::readAllRefChannels(short **micIn, short **refIn, size_t size) {
    short buffer[BLOCK_SIZE] = {0};
    size_t size_in_bytes = FRAMES_TO_BYTES(size, mChannels);
    ALOGVV("%s size %zu, size_in_bytes %zu", __func__, size, size_in_bytes);
    if (mStarted) {
        if (!asp_memblock_dequeue(memqueue, reinterpret_cast<char *>(buffer), size_in_bytes, true)) {
            for (uint i = 0, j = 0; i < size; ++i) {
                // Copy 2 samples for each channels (left and right)
                micIn[0][i] = buffer[j++];
                micIn[1][i] = buffer[j++];
                // Copy REF sample from each channel
                refIn[0][i] = buffer[j++];
                refIn[1][i] = buffer[j++];
            }
        } else {
            ALOGD("%s dequeue error", __func__);
            return -1;
        }
    } else {
        ALOGE("%s stream not started", __func__);
        return -1;
    }

    return 0;
}

AudioHalStream::~AudioHalStream() {
    ALOGVV(__func__);
    asp_queue_destroy(memqueue);
}
