/////////////////////////////////////////////////////////////////
/// Copyright (C) 2018-2018 ThunderSoft Co., Ltd.
/// All rights reserved.
/////////////////////////////////////////////////////////////////
/// @file     IpodAudioControl.cpp
/// @brief    ipod audio play control
/// @details  ipod audio play control
/// @version 1.0
/// @author  wangbaoli
/// @date    2018-06-15
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-15               wangbaoli         Create.
/////////////////////////////////////////////////////////////////
#include "IpodAudioControl.h"
#include <media/AudioRecord.h>
#include <media/stagefright/foundation/ABuffer.h>
#include <sched.h>
#include <system/audio.h>

#define MAX_AUDIO_DATA_BUFFER_LENGTH (4 * 1024 * 1024)

#define AUDIO_DATA_CATCH_SIZE (4 * 1024)

namespace android {

Mutex IpodAudioControl::gLock;
IpodAudioControl *IpodAudioControl::gInstance = nullptr;

IpodAudioControl::IpodAudioControl() {
    mAudioDataCache = nullptr;
    mAudioTiny = nullptr;
    mAudioBufferSize = AUDIO_DATA_CATCH_SIZE;
    mAudioTrack = nullptr;
    mIsInitFlag = false;
    mAudioRecordThreadID = -1;
    mAudioTrackThreadID = -1;
    mIsDebugAudioDataFlag = false;
    mIsDumpAudioDataFlag = false;
    mIsAudioRecording = false;
    mIsAudioTracking = false;
    mIsStartDetectThreadFlag = false;
    mInputSource = (audio_source_t)1;
    mDetectThreadID = -1;
    init();
}

IpodAudioControl::~IpodAudioControl() { release(); }

/**
 * @brief  single instance
 * @note
 * @retval
 */
IpodAudioControl *IpodAudioControl::getInstance() {
    if (gInstance != nullptr) {
        return gInstance;
    }

    Mutex::Autolock lock(gLock);

    if (gInstance == NULL) {
        gInstance = new IpodAudioControl();
    }

    return gInstance;
}

/**
 * @brief  start audio data play
 * @note
 * @retval
 */
bool IpodAudioControl::startAudioPlay(int cardID) {
    Iap2Log::i("IpodAudioControl::startAudioPlay cardid = %d\n", cardID);
    Mutex::Autolock lock(gLock);

    // check is Recording
    if (mIsAudioRecording) {
        Iap2Log::d("IpodAudioControl::startAudioPlay is Recording!");
        return false;
    }
    // check is debug mode
    checkIsDebugAudio();
    // check is start detect thread
    checkIsStartDetectThread();

    mAudioBufferSize = mAudioTiny->ipodTinyOpen(cardID);

    if (mAudioBufferSize <= 0) {
        Iap2Log::e("IpodAudioControl::startAudioPlay ipod tiny open failed!");
        return false;
    }

    int result = mAudioDataCache->init(mAudioBufferSize);

    if (result < 0) {
        Iap2Log::e("IpodAudioControl::startAudioPlay IpodAduioCache init failed!");
        return false;
    }
    mAudioDataCache->setDebugMode(mIsDebugAudioDataFlag);

    // create audio Record thread
    pthread_attr_t attr;
    pthread_attr_init(&attr);
    pthread_attr_setdetachstate(&attr, PTHREAD_CREATE_JOINABLE);

    mIsAudioRecording = true;
    mAudioRecordThreadID = -1;
    status_t ret = pthread_create(&mAudioRecordThreadID, &attr, audioRecordThread, this);

    if (ret != 0) {
        Iap2Log::d("IpodAudioControl::startAudioPlay create audio Record thread failed:%d \n", ret);
        pthread_attr_destroy(&attr);
        mAudioRecordThreadID = -1;
        mIsAudioRecording = false;
        mIsAudioTracking = false;
        return false;
    }
    mAudioTrackThreadID = -1;
    mIsAudioTracking = true;
    changeThreadPriority(attr);
    ret = pthread_create(&mAudioTrackThreadID, &attr, audioTrackThread, this);
    if (ret != 0) {
        Iap2Log::d("IpodAudioControl::startAudioPlay create audio track thread failed:%d \n", ret);
        pthread_attr_destroy(&attr);
        mAudioTrackThreadID = -1;
        mIsAudioRecording = false;
        mIsAudioTracking = false;
        return false;
    }
    pthread_attr_destroy(&attr);
    // check and start detect thread
    if (mIsStartDetectThreadFlag) {
        mDetectThreadID = -1;
        ret = pthread_create(&mDetectThreadID, NULL, debugAudioDetectThread, this);
        if (ret != 0) {
            Iap2Log::e("IpodAudioControl::startAudioPlay create detect thread failed! ret = %d\n",
                       ret);
            mDetectThreadID = -1;
            return false;
        }
    }
    Iap2Log::i("IpodAudioControl::startAudioPlay create record and track thread ok!");
    return true;
}

void IpodAudioControl::changeThreadPriority(pthread_attr_t &attr) {
    Iap2Log::i("IpodAudioControl::changeThreadPriority");
    // int policy;
    // int status, rr_max_priority;
    // status = pthread_attr_setschedpolicy(&attr, SCHED_RR);
    int rr_max_priority = sched_get_priority_max(SCHED_RR);
    struct sched_param thread_param;
    pthread_attr_getschedparam(&attr, &thread_param);

    thread_param.sched_priority = rr_max_priority;
    Iap2Log::d("IpodAudioControl::changeThreadPriority getschedparam val = %d\n",
               thread_param.sched_priority);
    pthread_attr_setschedparam(&attr, &thread_param);
}

void IpodAudioControl::setCurrentThreadHighPriority(bool value) {
    // Start out with a standard, low-priority setup for the sched params.
    struct sched_param sp;
    bzero(reinterpret_cast<void *>(&sp), sizeof(sp));
    int policy = SCHED_OTHER;

    // If desired, set up high-priority sched params structure.
    if (value) {
        // FIFO scheduler, ranked above default SCHED_OTHER queue
        policy = SCHED_RR;
        // The priority only compares us to other SCHED_FIFO threads, so we
        // just pick a random priority halfway between min & max.
        const int priority = (sched_get_priority_max(policy) + sched_get_priority_min(policy)) / 2;

        sp.sched_priority = priority;
    }

    // Actually set the sched params for the current thread.
    if (0 == pthread_setschedparam(pthread_self(), policy, &sp)) {
        Iap2Log::d("IO Thread #%ld using high-priority scheduler!", pthread_self());
    }
}

/**
 * @brief  stop audio play
 * @note
 * @retval
 */
bool IpodAudioControl::stopAudioPlay() {
    Iap2Log::i("IpodAudioControl::stopAudioPlay");
    Mutex::Autolock lock(gLock);
    mIsAudioRecording = false;
    mIsAudioTracking = false;
    mAudioDataCache->exit();
    if (mIsStartDetectThreadFlag) {
        pthread_cond_signal(&mDetectCond);
    }
    if (mAudioTrackThreadID != -1) {
        Iap2Log::d("IpodAudioControl::Wait audio track thread exit");
        pthread_join(mAudioTrackThreadID, NULL);
        mAudioTrackThreadID = -1;
    }

    if (mAudioRecordThreadID != -1) {
        Iap2Log::d("IpodAudioControl::Wait audio Record thread exit");
        pthread_join(mAudioRecordThreadID, NULL);
        mAudioRecordThreadID = -1;
    }

    if (mAudioTrack != NULL) {
        mAudioTrack->pause();
        mAudioTrack->stop();
    }

    mAudioTiny->ipodTinyClose();
    mAudioDataCache->deinit();
    Iap2Log::d("IpodAudioControl::stopAudioPlay mAudioDataCache deinit ok!");
    Iap2Log::d("IpodAudioControl::stopAudioPlay exit!");
    return true;
}

/**
 * @brief  set audio parameter
 * @note
 * @retval
 */
void IpodAudioControl::setAudioParam(audio_source_t inputSource, uint32_t sampleRate,
                                     audio_format_t format, audio_channel_mask_t channelMask,
                                     audio_stream_type_t streamType) {
    mInputSource = inputSource;
    mSampleRate = sampleRate;
    mAudioFormat = format;
    mChannel = channelMask;
    mAudioStreamType = streamType;

    if (mAudioTrack == nullptr) {
        Iap2Log::d("IpodAudioControl::mAudioTrack is null!");
        return;
    }

    mAudioTrack->set(mAudioStreamType, mSampleRate, mAudioFormat, mChannel, DEF_PREIOD_COUNT,
                     AUDIO_OUTPUT_FLAG_FAST, NULL, NULL, 0, 0, false);
}

/**
 * @brief  audioRecordThread
 * @note
 * @param  *param:
 * @retval None
 */
void *IpodAudioControl::audioRecordThread(void *param) {
    IpodAudioControl *pThis = reinterpret_cast<IpodAudioControl *>(param);
    pThis->startAudioRecord();
    Iap2Log::i("IpodAudioControl::audioRecordThread exit!");
    return nullptr;
}

/**
 * @brief  startAudioRecord
 * @note
 * @retval None
 */
void IpodAudioControl::startAudioRecord() {
    Iap2Log::d("IpodAudioControl::startAudioRecord start! mAudioBufferSize = %d\n",
               mAudioBufferSize);
    char *tmpBuffer = new char[mAudioBufferSize + 1];

    if (tmpBuffer == NULL) {
        Iap2Log::e("IpodAudioControl::startAudioRecord new tmpBuffer failed!");
        return;
    }
    FILE *pfile = NULL;
    if (mIsDumpAudioDataFlag) {
        pfile = fopen(DUMP_AUDIO_IN_FILE, "w");
        if (pfile == NULL) {
            Iap2Log::e("IpodAudioControl::startAudioRecord() dump audio, open file failed!");
        }
    }
    int errCount = 0;

    while (mIsAudioRecording) {
        memset(tmpBuffer, 0, mAudioBufferSize + 1);
        int size = mAudioTiny->ipodTinyCapture(tmpBuffer, mAudioBufferSize);
        if (mIsDebugAudioDataFlag) {
            Iap2Log::d("IpodAudioControl::startAudioRecord() tiny capture data size = %d\n", size);
        }
        if (size <= 0) {
            Iap2Log::e("IpodAudioControl::startAudioRecord tiny capture failed!size = %d\n", size);
            errCount++;

            if (errCount > MAX_ERR_COUNT) {
                Iap2Log::d("IpodAudioControl::startAudioRecord ipodTinyCapture failed!!");
                break;
            }
        } else {
            errCount = 0;

            if (writeAudioToCatch(tmpBuffer, size) <= 0) {
                Iap2Log::d("IpodAudioControl::writeAudioToCatch failed!");
            }
            if (mIsDumpAudioDataFlag && pfile == NULL) {
                pfile = fopen(DUMP_AUDIO_IN_FILE, "w");
                if (pfile == NULL) {
                    Iap2Log::e(
                        "IpodAudioControl::startAudioRecord() dump audio, open file failed!");
                }
            }
            if (mIsDumpAudioDataFlag && pfile != NULL) {
                writeToFile(pfile, tmpBuffer, size);
            }
        }
    }
    if (pfile != NULL) {
        fclose(pfile);
    }
    delete[] tmpBuffer;
    tmpBuffer = nullptr;
    mIsAudioTracking = false;
    mIsAudioRecording = false;
    Iap2Log::d("IpodAudioControl::startAudioRecord exit!");
}

void IpodAudioControl::checkIsDebugAudio() {
    // check is debug audio data
    mIsDebugAudioDataFlag = access(DEBUG_AUDIO_SWITCH, F_OK) != -1 ? true : false;
    // check is dump audio data
    mIsDumpAudioDataFlag = access(DUMP_AUDIO_SWITCH, F_OK) != -1 ? true : false;
    Iap2Log::d("IpodAudioControl::checkIsDebugAudio debug = %d, dump = %d\n", mIsDebugAudioDataFlag,
               mIsDumpAudioDataFlag);
}

void IpodAudioControl::checkIsStartDetectThread() {
    // check is start detect thread
    mIsStartDetectThreadFlag = access(DETECT_DEBUG_TIMER_SWITCH, F_OK) != -1 ? true : false;
    Iap2Log::d("IpodAudioControl::checkIsStartDetectThread mIsStartDetectThreadFlag = %d\n",
               mIsStartDetectThreadFlag);
}

void IpodAudioControl::writeToFile(FILE *file, char *buffer, int size) {
    int n = fwrite(buffer, 1, size, file);

    if (n != size) {
        Iap2Log::e("IpodAudioControl::writeToFile failed!");
    }
}

/**
 * @brief  audioTrackThread
 * @note
 * @param  *param:
 * @retval None
 */
void *IpodAudioControl::audioTrackThread(void *param) {
    IpodAudioControl *pThis = reinterpret_cast<IpodAudioControl *>(param);
    pThis->startAudioTrack();
    Iap2Log::i("IpodAudioControl::audioTrackThread exit!");
    return nullptr;
}
/**
 * @brief  startAudioTrack
 * @note
 * @retval None
 */
void IpodAudioControl::startAudioTrack() {
    Iap2Log::d("IpodAudioControl::startAudioTrack start!");
    char *tmpBuffer = new char[mAudioBufferSize + 1];

    if (tmpBuffer == NULL) {
        Iap2Log::e("IpodAudioControl::startAudioTrack new tmpBuffer failed!");
        return;
    }

    memset(&mAudioAttributes, 0, sizeof(audio_attributes_t));
    mAudioAttributes.content_type = AUDIO_CONTENT_TYPE_MUSIC;
    mAudioAttributes.usage = AUDIO_USAGE_MEDIA;
    memset(mAudioAttributes.tags, 0, AUDIO_ATTRIBUTES_TAGS_MAX_SIZE);
    memcpy(mAudioAttributes.tags, "addr=1", strlen("addr=1"));
    mAudioTrack->set(AUDIO_STREAM_MUSIC, mSampleRate, mAudioFormat, AUDIO_CHANNEL_OUT_STEREO,
                     DEF_PREIOD_COUNT, AUDIO_OUTPUT_FLAG_FAST, NULL, NULL, 0, 0, false,
                     AUDIO_SESSION_ALLOCATE, AudioTrack::TRANSFER_SYNC, NULL, AUDIO_UID_INVALID,
                     -1, &mAudioAttributes);
    int err = mAudioTrack->initCheck();

    if (err != OK && err != INVALID_OPERATION) {
        Iap2Log::e("IpodAudioControl::startAudioTrack audiotrack initCheck failed!code= %d\n", err);
        delete[] tmpBuffer;
        return;
    }
    FILE *pfile = NULL;
    if (mIsDumpAudioDataFlag) {
        pfile = fopen(DUMP_AUDIO_OUT_FILE, "w");
        if (pfile == NULL) {
            Iap2Log::e("IpodAudioControl::startAudioTrack() dump audio, open file failed!");
        }
    }

    mAudioTrack->start();
    Iap2Log::d("IpodAudioControl::startAudioTrack start! begin!");

    while (mIsAudioTracking) {
        memset(tmpBuffer, 0, mAudioBufferSize + 1);
        if (mIsDumpAudioDataFlag && pfile == NULL) {
            pfile = fopen(DUMP_AUDIO_OUT_FILE, "w");
            if (pfile == NULL) {
                Iap2Log::e("IpodAudioControl::startAudioTrack() dump audio, open file failed!");
            }
        }
        int n = readAuidoFromCatch(tmpBuffer);

        if (n > 0) {
            mAudioTrack->write(tmpBuffer, n);
            if (mIsDumpAudioDataFlag && pfile != NULL) {
                writeToFile(pfile, tmpBuffer, n);
            }
        }
    }
    if (pfile != NULL) {
        fclose(pfile);
    }
    delete[] tmpBuffer;
    tmpBuffer = nullptr;
    mIsAudioTracking = false;
    mIsAudioRecording = false;
    Iap2Log::d("IpodAudioControl::startAudioTrack exit!");
}

void *IpodAudioControl::debugAudioDetectThread(void *param) {
    Iap2Log::d("IpodAudioControl::debugAudioDetectThread start!");
    pthread_detach(pthread_self());
    IpodAudioControl *pThis = reinterpret_cast<IpodAudioControl *>(param);
    pThis->startDebugDetection();
    Iap2Log::d("IpodAudioControl::debugAudioDetectThread exit!");
    return nullptr;
}

void IpodAudioControl::startDebugDetection() {
    Iap2Log::d("IpodAudioControl::startDebugDetection() start!\n");
    while (mIsAudioRecording && mIsAudioTracking) {
        pthread_mutex_lock(&mLock);
        struct timespec outtime;
        int ret = 0;
        getWaitTime(DETECT_THREAD_TIME, &outtime);
        ret = pthread_cond_timedwait(&mDetectCond, &mLock, &outtime);
        if (mIsAudioRecording && mIsAudioTracking) {
            checkIsDebugAudio();
            if (mIsDebugAudioDataFlag) {
                mAudioDataCache->setDebugMode(mIsDebugAudioDataFlag);
            }
        }
        pthread_mutex_unlock(&mLock);
    }
    Iap2Log::d("IpodAudioControl::startDebugDetection() end!\n");
}

void IpodAudioControl::getWaitTime(int millisecond, struct timespec *abstime) {
    struct timeval tv;
    u_int64_t absmsec;
    gettimeofday(&tv, NULL);
    absmsec = tv.tv_sec * 1000ll + tv.tv_usec / 1000ll;
    absmsec += millisecond;
    abstime->tv_sec = absmsec / 1000ll;
    abstime->tv_nsec = absmsec % 1000ll * 1000000ll;
}

/**
 * @brief  writeAudioToCatch
 * @note
 * @param  *data:
 * @param  size:
 * @retval
 */
int IpodAudioControl::writeAudioToCatch(char *data, int size) {
    int ret = 0;

    if (mAudioDataCache != nullptr) {
        ret = mAudioDataCache->writeStream(data, size);

        if (ret < 0) {
            Iap2Log::e("IpodAudioControl::writeAudioToCatch writeStream failed!code=%d\n", ret);
        }
        if (mIsDebugAudioDataFlag) {
            Iap2Log::d("IpodAudioControl::writeAudioToCatch size = %d\n", ret);
        }
    }

    return ret;
}
/**
 * @brief  readAuidoFromCatch
 * @note
 * @param  **buffer:
 * @retval
 */
int IpodAudioControl::readAuidoFromCatch(char *buffer) {
    int ret = 0;

    if (mAudioDataCache != nullptr) {
        ret = mAudioDataCache->readStream(buffer);

        if (ret < 0) {
            Iap2Log::e("IpodAudioControl::readAuidoFromCatch readStream failed!code=%d\n", ret);
        }
        if (mIsDebugAudioDataFlag) {
            Iap2Log::d("IpodAudioControl::readAuidoFromCatch size = %d\n", ret);
        }
    }

    return ret;
}
/**
 * @brief  init
 * @note
 * @retval
 */
bool IpodAudioControl::init() {
    mAudioTiny = new IpodTiny();
    mAudioDataCache = new IpodAduioCache();
    mAudioTrack = new AudioTrack();
    mAudioDataSize = 0;
    mSampleRate = DEF_RATE;
    mAudioFormat = AUDIO_FORMAT_PCM_16_BIT;
    mChannel = DEF_CHANNELS;
    mAudioStreamType = AUDIO_STREAM_MUSIC;
    pthread_mutex_init(&mLock, NULL);
    pthread_cond_init(&mDetectCond, NULL);
    memset(&mAudioAttributes, 0, sizeof(audio_attributes_t));
    return true;
}
/**
 * @brief  release
 * @note
 * @retval
 */
bool IpodAudioControl::release() {
    if (mAudioDataCache != nullptr) {
        mAudioDataCache->reset();
        mAudioDataCache->exit();
        delete[] mAudioDataCache;
        mAudioDataCache = nullptr;
    }

    if (mAudioTiny != nullptr) {
        mAudioTiny->ipodTinyClose();
        delete mAudioTiny;
        mAudioTiny = nullptr;
    }

    if (mAudioTrack != nullptr) {
        mAudioTrack->pause();
        mAudioTrack->stop();
        mAudioTrack = nullptr;
    }
    pthread_mutex_destroy(&mLock);
    pthread_cond_destroy(&mDetectCond);
    return true;
}
}  // namespace android
