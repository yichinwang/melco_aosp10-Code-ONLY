
/////////////////////////////////////////////////////////////////
/// Copyright (C) 2018-2018 ThunderSoft Co., Ltd.
/// All rights reserved.
/////////////////////////////////////////////////////////////////
/// @file     IpodAudioCache.cpp
/// @brief    ipod audio data cache
/// @details  ipod audio data cache
/// @version 1.0
/// @author  wangbaoli
/// @date    2018-08-10
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-08-10               wangbaoli         Create.
/////////////////////////////////////////////////////////////////
#include "IpodAudioCache.h"
#include "../util/Iap2Log.h"
#include<cstring>

#define MAX_THRESHOLD (0xFFFFF * BUFFER_SIZE)

IpodAduioCache::IpodAduioCache() {
    mInitFlag = false;
    mIsDebugFlag = false;
    mPcmBufferLength = 0;
    mExitFlag = false;
    pthread_mutex_init(&mLock, NULL);
    pthread_cond_init(&mCanRead, NULL);
    pthread_cond_init(&mCanWrite, NULL);
    initVariable();
}

IpodAduioCache::~IpodAduioCache() {
    deinit();
    pthread_mutex_lock(&mLock);
    pthread_cond_signal(&mCanRead);
    pthread_cond_signal(&mCanWrite);
    pthread_mutex_unlock(&mLock);
    pthread_mutex_destroy(&mLock);
    pthread_cond_destroy(&mCanRead);
    pthread_cond_destroy(&mCanWrite);
}

int IpodAduioCache::init(int size) {
    Iap2Log::i("IpodAduioCache::init");
    pthread_mutex_lock(&mLock);
    mPcmBufferLength = size + 1;
    mExitFlag = false;
    mPcmStru.ipod_rate = 0;
    mPcmStru.isPlaying = false;
    mPcmStru.play_pos = 0;
    mPcmStru.recv_pos = 0;

    for (int i = 0; i < BUFFER_SIZE; i++) {
        PCMDATA *data = reinterpret_cast<PCMDATA *>(malloc(sizeof(PCMDATA)));

        if (data == NULL) {
            for (int j = 0; j < i; j++) {
                if (mPcmStru.stream[j]->buffer != NULL) {
                    free(mPcmStru.stream[j]->buffer);
                    mPcmStru.stream[j]->buffer = NULL;
                }

                if (mPcmStru.stream[j] != NULL) {
                    free(mPcmStru.stream[j]);
                    mPcmStru.stream[j] = NULL;
                }
            }

            Iap2Log::e("IpodAduioCache::init malloc PCMDATA failed!");
            pthread_mutex_unlock(&mLock);
            return -1;
        }

        data->size = 0;
        data->buffer = reinterpret_cast<char *>(malloc(mPcmBufferLength));

        if (data->buffer == NULL) {
            for (int j = 0; j < i; j++) {
                if (mPcmStru.stream[j]->buffer != NULL) {
                    free(mPcmStru.stream[j]->buffer);
                    mPcmStru.stream[j]->buffer = NULL;
                }

                if (mPcmStru.stream[j] != NULL) {
                    free(mPcmStru.stream[j]);
                    mPcmStru.stream[j] = NULL;
                }
            }

            Iap2Log::e("IpodAduioCache::init malloc PCMDATA buffer failed!");
            pthread_mutex_unlock(&mLock);
            if (data != NULL) {
                free(data);
                data = NULL;
            }
            return -2;
        }

        mPcmStru.stream[i] = data;
    }

    mInitFlag = true;
    pthread_mutex_unlock(&mLock);
    Iap2Log::i("IpodAduioCache::init ok!");
    return 0;
}

void IpodAduioCache::initVariable() {
    mPcmStru.ipod_rate = 0;
    mPcmStru.isPlaying = false;
    mPcmStru.play_pos = 0;
    mPcmStru.recv_pos = 0;

    for (int i = 0; i < BUFFER_SIZE; i++) {
            mPcmStru.stream[i] = reinterpret_cast<PCMDATA *>(malloc(sizeof(PCMDATA)));
            mPcmStru.stream[i]->buffer = NULL;
            mPcmStru.stream[i]->size = 0;
    }
}

void IpodAduioCache::setDebugMode(bool isdebug) {
    Iap2Log::i("IpodAudioChache setDebugMode = %d\n", isdebug);
    mIsDebugFlag = isdebug;
}

void IpodAduioCache::deinit() {
    Iap2Log::i("IpodAduioCache::deinit");
    pthread_mutex_lock(&mLock);

    if (!mInitFlag) {
        pthread_mutex_unlock(&mLock);
        Iap2Log::i("IpodAduioCache::deinit but current not init!");
        return;
    }

    for (int i = 0; i < BUFFER_SIZE; i++) {
        if (mPcmStru.stream[i] != NULL) {
            if (mPcmStru.stream[i]->buffer != NULL) {
                free(mPcmStru.stream[i]->buffer);
                mPcmStru.stream[i]->buffer = NULL;
            }

            if (mPcmStru.stream[i] != NULL) {
                free(mPcmStru.stream[i]);
                mPcmStru.stream[i] = NULL;
            }
        }
    }

    mInitFlag = false;
    pthread_mutex_unlock(&mLock);
    Iap2Log::i("IpodAduioCache::deinit ok!");
}

int IpodAduioCache::writeStream(const char *buffer, int len) {
    if (mIsDebugFlag) {
        Iap2Log::i("IpodAduioCache::writeStream start! recv_pos = %lu,play_pos=%lu\n",
                   mPcmStru.recv_pos, mPcmStru.play_pos);
    }
    // check param
    if (buffer == NULL) {
        Iap2Log::e("IpodAduioCache::writeStream param failed!");
        return -1;
    }

    if (mExitFlag) {
        Iap2Log::e("IpodAduioCache::writeStream exit flag is true,exit!");
         return -1;
    }

    pthread_mutex_lock(&mLock);
    int cacheCount = mPcmStru.recv_pos - mPcmStru.play_pos;
    struct timespec outtime;
    // struct timeval now;
    // gettimeofday(&now, NULL);
    // outtime.tv_sec = now.tv_sec + WAIT_AUDIODATA_TIMEOUT;
    getWaitTime(WAIT_AUDIODATA_TIMEOUT, &outtime);
    int ret = 0;

    if (cacheCount >= BUFFER_SIZE) {
        if (mIsDebugFlag) {
            Iap2Log::d("IpodAduioCache::writeStream() cache count more than max val! waiting...\n");
        }
        ret = pthread_cond_timedwait(&mCanWrite, &mLock, &outtime);
        if (mIsDebugFlag) {
            Iap2Log::d("IpodAduioCache::writeStream() wait ok!\n");
        }
        if (ret != 0) {
            Iap2Log::e("IpodAduioCache::writeStream pthread_cond_timedwait!");
            pthread_cond_signal(&mCanRead);
            pthread_mutex_unlock(&mLock);
            return -1;
        } else {
            cacheCount = mPcmStru.recv_pos - mPcmStru.play_pos;
        }
    }

    //  check is init
    if (!mInitFlag) {
        Iap2Log::e("IpodAduioCache::writeStream init flag is false,exit!");
        pthread_cond_signal(&mCanRead);
        pthread_mutex_unlock(&mLock);
        return -2;
    }

    // check is exit
    if (mExitFlag) {
        Iap2Log::e("IpodAduioCache::writeStream exit flag is true,exit!");
        pthread_cond_signal(&mCanRead);
        pthread_mutex_unlock(&mLock);
        return -3;
    }

    if (cacheCount >= BUFFER_SIZE) {
        Iap2Log::e("IpodAduioCache::writeStream cache count to more!");
        pthread_cond_signal(&mCanRead);
        pthread_mutex_unlock(&mLock);
        return -4;
    }

    int index = mPcmStru.recv_pos % BUFFER_SIZE;
    if (NULL == mPcmStru.stream[index] || NULL == mPcmStru.stream[index]->buffer) {
        Iap2Log::e("IpodAudioCache::writeStream the buffer is null! index is:%d, recv_pos:%lu",
            index, mPcmStru.recv_pos);
        // In CACDF-103832, mPcmStru.stream[index]->buffer may be null.
        // This will happen after init().
        mPcmStru.recv_pos++;
        pthread_cond_signal(&mCanRead);
        pthread_mutex_unlock(&mLock);
        return -5;
    }

    memset(mPcmStru.stream[index]->buffer, 0, mPcmBufferLength);
    int minLen = len > mPcmBufferLength ? mPcmBufferLength : len;
    memcpy(mPcmStru.stream[index]->buffer, buffer, minLen);
    mPcmStru.stream[index]->size = minLen;
    mPcmStru.recv_pos++;

    // check reset position
    if (mPcmStru.recv_pos > MAX_THRESHOLD && mPcmStru.play_pos > MAX_THRESHOLD) {
        mPcmStru.recv_pos = mPcmStru.recv_pos - MAX_THRESHOLD;
        mPcmStru.play_pos = mPcmStru.play_pos - MAX_THRESHOLD;
    }

    pthread_cond_signal(&mCanRead);
    pthread_mutex_unlock(&mLock);
    return minLen;
}

void IpodAduioCache::getWaitTime(int millisecond, struct timespec *abstime) {
    struct timeval tv;
    u_int64_t absmsec;
    gettimeofday(&tv, NULL);
    absmsec = tv.tv_sec * 1000ll + tv.tv_usec / 1000ll;
    absmsec += millisecond;
    abstime->tv_sec = absmsec / 1000ll;
    abstime->tv_nsec = absmsec % 1000ll * 1000000ll;
}

int IpodAduioCache::readStream(char *buffer) {
    if (mIsDebugFlag) {
        Iap2Log::i("IpodAduioCache::readStream() start! play_pos = %lu,recv_pos=%lu\n",
                   mPcmStru.play_pos, mPcmStru.recv_pos);
    }

    if (mExitFlag) {
        Iap2Log::d("IpodAduioCache::readStream exit flag is true,exit!");
        return -1;
    }

    pthread_mutex_lock(&mLock);
    struct timespec outtime;
    // struct timeval now;
    // gettimeofday(&now, NULL);
    // outtime.tv_sec = now.tv_sec + WAIT_AUDIODATA_TIMEOUT;
    getWaitTime(WAIT_AUDIODATA_TIMEOUT, &outtime);
    int ret = 0;

    if (mPcmStru.play_pos >= mPcmStru.recv_pos) {
        if (mIsDebugFlag) {
            Iap2Log::d("IpodAduioCache::readStream() No data in the cache! waiting...\n");
        }
        ret = pthread_cond_timedwait(&mCanRead, &mLock, &outtime);
        if (mIsDebugFlag) {
            Iap2Log::d("IpodAduioCache::readStream() wait ok!\n");
        }
        if (ret != 0) {
            Iap2Log::e("IpodAduioCache::readStream pthread_cond_timedwait timeout!!");
            pthread_cond_signal(&mCanWrite);
            pthread_mutex_unlock(&mLock);
            return -1;
        }
    }

    //  check is init
    if (!mInitFlag) {
        Iap2Log::e("IpodAduioCache::readStream init flag is false,exit!");
        pthread_cond_signal(&mCanWrite);
        pthread_mutex_unlock(&mLock);
        return -2;
    }

    // check is exit
    if (mExitFlag) {
        Iap2Log::d("IpodAduioCache::readStream exit flag is true,exit!");
        pthread_cond_signal(&mCanWrite);
        pthread_mutex_unlock(&mLock);
        return -3;
    }

    if (mPcmStru.play_pos >= mPcmStru.recv_pos) {
        Iap2Log::e("IpodAduioCache::readStream cache count to more!");
        pthread_cond_signal(&mCanWrite);
        pthread_mutex_unlock(&mLock);
        return -4;
    }

    int index = mPcmStru.play_pos % BUFFER_SIZE;
    if (NULL == mPcmStru.stream[index] || NULL == mPcmStru.stream[index]->buffer) {
        Iap2Log::e("IpodAudioCache::readStream the buffer is null! index is:%d, readStream:%lu",
            index, mPcmStru.play_pos);
        // In CACDF-105655, mPcmStru.stream[index]->buffer may be null.
        // This will happen after init().
        mPcmStru.play_pos++;
        pthread_cond_signal(&mCanWrite);
        pthread_mutex_unlock(&mLock);
        return -5;
    }

    int len = mPcmStru.stream[index]->size;
    memcpy(buffer, mPcmStru.stream[index]->buffer, len);
    mPcmStru.play_pos++;

    // check reset position
    if (mPcmStru.recv_pos > MAX_THRESHOLD && mPcmStru.play_pos > MAX_THRESHOLD) {
        mPcmStru.recv_pos = mPcmStru.recv_pos - MAX_THRESHOLD;
        mPcmStru.play_pos = mPcmStru.play_pos - MAX_THRESHOLD;
    }

    pthread_cond_signal(&mCanWrite);
    pthread_mutex_unlock(&mLock);
    return len;
}

void IpodAduioCache::reset() {
    pthread_mutex_lock(&mLock);
    mPcmStru.recv_pos = 0;
    mPcmStru.play_pos = 0;
    pthread_mutex_unlock(&mLock);
}

void IpodAduioCache::exit() {
    Iap2Log::i("IpodAduioCache::exit");
    pthread_mutex_lock(&mLock);
    mExitFlag = true;
    pthread_cond_signal(&mCanWrite);
    pthread_cond_signal(&mCanRead);
    pthread_mutex_unlock(&mLock);
}
