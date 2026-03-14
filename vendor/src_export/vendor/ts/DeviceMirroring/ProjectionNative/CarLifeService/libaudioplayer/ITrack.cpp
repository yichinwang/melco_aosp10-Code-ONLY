/*******************************************************************
 *  Copyright(c) 2017-2020 Thundersoft Company
 *  All rights reserved.
 *
 *  File name: ITrack.cpp
 *  File Descriptoin:
 *      Super class of MediaTrack, TTSTrack, VRTrack.
 *      Offer the common methods.
 *
 *  Author: chucm0418
 *  Date: 2017.3.6
 *
 ******************************************************************/

#define LOG_NDEBUG 0
#define LOG_TAG "CarlifeAudioPlayer"
#include <utils/Log.h>

#include "CCarLifeLibWrapper.h"

#include "ITrack.h"
#include "MediaTrack.h"
#include "TTSTrack.h"
#include "VRTrack.h"

#include "AudioTrack.h"
#include "CarlifeLog.h"

#include <sys/time.h>
#include <time.h>

using namespace android;
using namespace CCarLifeLibH; //NOLINT
// FILE *VRDumpFile = NULL;
// FILE *VR1DumpFile = NULL;

sp<CarlifeListener> ITrack::mListener;

#define MAX_AUDIO_DATA_BUFFER_LENGTH (4 * 1024 * 1024)
#define MAX_WAIT_AUDIO_OUTPUT_TIMES 50

void gAudioTrackCallback(int event, void* user, void *info) {
    ITrack *mThis = reinterpret_cast<ITrack *>(user);
    // CarlifeLog::d("CarlifeAudioPlayer::ITrack gAudioTrackCallback:enter audio type %d event %d
    // mIsFirstCallback %d", mThis->mAudioType, event , mThis->mIsFirstCallback);
    if (mThis->mAudioType == AUDIO_TYPE_VR && mThis->mIsFirstCallback
        && mThis->mIsVrInit) {
        mThis->mIsFirstCallback = false;
        mThis->mVrTimeDelay = mThis->getCurrentTime() - mThis->mVrInitTime;
        CarlifeLog::d("CarlifeAudioPlayer::ITrack gAudioTrackCallback:time delay is %lld", mThis->mVrTimeDelay);
    }
    switch (event) {
    case AudioTrack::EVENT_MORE_DATA: {
        AudioTrack::Buffer *buffer = (AudioTrack::Buffer *)info;
        if (mThis->mDataBuffer != NULL) {
            while (mThis->mTrackState == TRACK_STATE_PLAY) {
                mThis->mDataMutex.lock();
                if (mThis->mDataWriteIndex == mThis->mDataReadIndex
                    || !mThis->isAudioDataEnough(mThis->mDataWriteIndex)) {
                    CarlifeLog::d("CarlifeAudioPlayer::ITrack gAudioTrackCallback: wait for data, audio type %d,"
                          " mTrackState %d",  mThis->mAudioType, mThis->mTrackState);
                    if (mThis->mTrackState == TRACK_STATE_UNPLAY) {
                        CarlifeLog::d("CarlifeAudioPlayer::ITrack gAudioTrackCallback:Unplay break!");
                        mThis->mDataMutex.unlock();
                        break;
                    }
                    mThis->mDataReadCondition.wait(mThis->mDataMutex);
                    CarlifeLog::d("CarlifeAudioPlayer::ITrack gAudioTrackCallback: get data, state %d, audio type %d",
                          mThis->mTrackState, mThis->mAudioType);
                    mThis->mDataMutex.unlock();
                } else {
                    mThis->mDataMutex.unlock();
                    break;
                }
            }
            mThis->mDataMutex.lock();
            if (mThis->mTrackState == TRACK_STATE_PLAY) {
                unsigned int dataLength = 0;
                int copyLength = 0;
                char *bufferPtr = reinterpret_cast<char *>(buffer->raw);
                int totalOutSize = 0;
                // CarlifeLog::d("CarlifeAudioPlayer::ITrack  gAudioTrackCallback: feed data index read %d, write %d",
                //                             mThis->mDataReadIndex, mThis->mDataWriteIndex);
                if (mThis->mDataWriteIndex >= mThis->mDataReadIndex) {
                    dataLength = mThis->mDataWriteIndex - mThis->mDataReadIndex;
                    copyLength = dataLength >= buffer->size ? buffer->size : dataLength;
                    memcpy(buffer->raw, &mThis->mDataBuffer[mThis->mDataReadIndex], copyLength);
#if 0
                    if (VR1DumpFile != NULL) {
                        CarlifeLog::d("CarlifeAudioPlayer::ITrack write111, write pcm stream to file len %d",
                              copyLength);
                        fwrite(&mThis->mDataBuffer[mThis->mDataReadIndex], 1,
                               copyLength, VR1DumpFile);
                    }
#endif
                    mThis->mDataReadIndex = mThis->mDataReadIndex + copyLength;
                    totalOutSize = copyLength;
                } else {
                    dataLength = MAX_AUDIO_DATA_BUFFER_LENGTH - mThis->mDataReadIndex;
                    copyLength = dataLength >= buffer->size ? buffer->size : dataLength;
                    memcpy(bufferPtr, &mThis->mDataBuffer[mThis->mDataReadIndex], copyLength);
#if 0
                    if (VR1DumpFile != NULL) {
                        CarlifeLog::d("CarlifeAudioPlayer::ITrack write111, write pcm stream to file len %d",
                              copyLength);
                        fwrite(&mThis->mDataBuffer[mThis->mDataReadIndex], 1,
                               copyLength, VR1DumpFile);
                    }
#endif
                    mThis->mDataReadIndex = mThis->mDataReadIndex + copyLength;
                    totalOutSize = copyLength;
                    if (mThis->mDataReadIndex >= MAX_AUDIO_DATA_BUFFER_LENGTH) {
                        mThis->mDataReadIndex = 0;
                        dataLength = mThis->mDataWriteIndex;
                        int extraCopyLength = dataLength >= (buffer->size - copyLength)
                                ? (buffer->size - copyLength) : dataLength;
                        if (extraCopyLength > 0) {
                            memcpy(&bufferPtr[copyLength],
                                   &mThis->mDataBuffer[mThis->mDataReadIndex], extraCopyLength);
#if 0
                            if (VR1DumpFile != NULL) {
                                CarlifeLog::d("CarlifeAudioPlayer::ITrack::write111,"
                                      "write pcm stream to file len %d", extraCopyLength);
                                fwrite(&mThis->mDataBuffer[mThis->mDataReadIndex], 1,
                                       extraCopyLength, VR1DumpFile);
                            }
#endif
                            mThis->mDataReadIndex = mThis->mDataReadIndex + extraCopyLength;
                            totalOutSize = totalOutSize + extraCopyLength;
                        }
                    }
                }
                buffer->size = totalOutSize;
                mThis->mDataWriteCondition.signal();
            } else {
                CarlifeLog::e("CarlifeAudioPlayer::ITrack gAudioTrackCallback:Invalid track state %d",
                      mThis->mTrackState);
                buffer->frameCount = 0;
                buffer->size = 0;
            }
            mThis->mDataMutex.unlock();
        } else {
            CarlifeLog::e("CarlifeAudioPlayer::ITrack gAudioTrackCallback:Invalid mDataBuffer");
            buffer->frameCount = 0;
            buffer->size = 0;
        }
        break;
    }
    default:
        break;
    }
    // CarlifeLog::d("CarlifeAudioPlayer::ITrack gAudioTrackCallback:exit %d", event);
}

void *gStopAudioTrackThread(void *arg) {
    ITrack *mThis = reinterpret_cast<ITrack *>(arg);
    CarlifeLog::d("CarlifeAudioPlayer::ITrack gStopAudioTrackThread enter type %d", mThis->mAudioType);
    Mutex::Autolock _l(mThis->mTrackReleaseLock);
    mThis->mIsStopping = true;
    if (mThis->mAudioTrack != NULL) {
        CarlifeLog::d("CarlifeAudioPlayer::ITrack gStopAudioTrackThread: buffer index read %d, write %d",
              mThis->mDataReadIndex, mThis->mDataWriteIndex);
        CarlifeLog::d("CarlifeAudioPlayer::ITrack gStopAudioTrackThread: mThis->mTrackState === %d",
              mThis->mTrackState);
        bool hasLeftData = false;
        if (mThis->mAudioType == AUDIO_TYPE_TTS && mThis->mTrackState == TRACK_STATE_PLAY) {
            CarlifeLog::d("CarlifeAudioPlayer::ITrack gStopAudioTrackThread : AudioType is TTS "
                  "&& mTrackState is play");
            do {
                if (mThis->mIsInterrupted) {
                    CarlifeLog::d("CarlifeAudioPlayer::ITrack gStopAudioTrackThread TTS mIsInterrupted is true");
                    break;
                }
                // if (!mThis->mIsNaviRunning) {
                //     CarlifeLog::d("CarlifeAudioPlayer::ITrack gStopAudioTrackThread NaviState is IDLE");
                //     mThis->mAudioTrack->pause();
                //     break;
                // }
                if (mThis->mIsPhoneCalling) {
                    mThis->mAudioTrack->pause();
                    break;
                }
                usleep(10 * 1000);
                mThis->mDataMutex.lock();
                hasLeftData = mThis->mDataReadIndex != mThis->mDataWriteIndex;
                mThis->mDataMutex.unlock();
            } while (hasLeftData);
            CarlifeLog::d("CarlifeAudioPlayer::ITrack gStopAudioTrackThread TTS mid: buffer index read %d, write %d"
            , mThis->mDataReadIndex, mThis->mDataWriteIndex);
            if (mThis->mIsInterrupted) {
                 mThis->mIsInterrupted = false;
            }
            // usleep(1000 * 1000);
        } else if (mThis->mAudioType == AUDIO_TYPE_VR && mThis->mTrackState == TRACK_STATE_PLAY) {
            int waitTimes = 0;
            CarlifeLog::d("CarlifeAudioPlayer::ITrack gStopAudioTrackThread : AudioType is VR && mTrackState is play");
            do {
                if (mThis->mIsInterrupted) {
                    CarlifeLog::d("CarlifeAudioPlayer::ITrack gStopAudioTrackThread VR mIsInterrupted is true");
                    break;
                }
                if (!mThis->mIsVrInit) {
                    CarlifeLog::d("CarlifeAudioPlayer::ITrack gStopAudioTrackThread VRState is IDLE");
                    break;
                }
                usleep(10 * 1000);
                mThis->mDataMutex.lock();
                hasLeftData = mThis->mDataReadIndex != mThis->mDataWriteIndex;
                mThis->mDataMutex.unlock();
                waitTimes++;
            } while (hasLeftData && waitTimes < MAX_WAIT_AUDIO_OUTPUT_TIMES);
            CarlifeLog::d("CarlifeAudioPlayer::ITrack gStopAudioTrackThread VR mid: buffer index read %d, write %d"
            ,      mThis->mDataReadIndex, mThis->mDataWriteIndex);
            if (mThis->mIsInterrupted) {
                 mThis->mIsInterrupted = false;
            }
            usleep(200* 1000);
        } else if (mThis->mAudioType == AUDIO_TYPE_TTS
                  && mThis->mTrackState == TRACK_STATE_UNPLAY) {
            int waitTimes = 0;
            CarlifeLog::d("CarlifeAudioPlayer::ITrack gStopAudioTrackThread : AudioType is TTS "
                  "&& mTrackState is unplay");
            do {
                if (mThis->mIsInterrupted) {
                    CarlifeLog::d("CarlifeAudioPlayer::ITrack gStopAudioTrackThread TTS mIsInterrupted is true");
                    break;
                }
                if (!mThis->mIsNaviRunning) {
                    CarlifeLog::d("CarlifeAudioPlayer::ITrack gStopAudioTrackThread NaviState is IDLE");
                    break;
                }
                usleep(10 * 1000);
                mThis->mDataMutex.lock();
                hasLeftData = mThis->mDataReadIndex != mThis->mDataWriteIndex;
                mThis->mDataMutex.unlock();
                waitTimes++;
            } while (hasLeftData);
            CarlifeLog::d("CarlifeAudioPlayer::ITrack gStopAudioTrackThread TTS mid: buffer index read %d, write %d"
                   , mThis->mDataReadIndex, mThis->mDataWriteIndex);
            if (mThis->mIsInterrupted) {
                mThis->mIsInterrupted = false;
            }
            usleep(1000 * 1000);
        } else if (mThis->mAudioType == AUDIO_TYPE_VR && mThis->mTrackState == TRACK_STATE_UNPLAY) {
            int waitTimes = 0;
            CarlifeLog::d("CarlifeAudioPlayer::ITrack gStopAudioTrackThread : AudioType is VR"
                  " && mTrackState is unplay");
            do {
                if (mThis->mIsInterrupted) {
                    CarlifeLog::d("CarlifeAudioPlayer::ITrack gStopAudioTrackThread VR mIsInterrupted is true");
                    break;
                }
                usleep(10 * 1000);
                mThis->mDataMutex.lock();
                hasLeftData = mThis->mDataReadIndex != mThis->mDataWriteIndex;
                mThis->mDataMutex.unlock();
                waitTimes++;
            } while (hasLeftData && waitTimes < MAX_WAIT_AUDIO_OUTPUT_TIMES);
            CarlifeLog::d("CarlifeAudioPlayer::ITrack gStopAudioTrackThread VR mid: buffer index read %d, write %d"
                   , mThis->mDataReadIndex, mThis->mDataWriteIndex);
            if (mThis->mIsInterrupted) {
                mThis->mIsInterrupted = false;
            }
            // usleep(100 * 1000);
        } else {
             CarlifeLog::d("CarlifeAudioPlayer::ITrack gStopAudioTrackThread : AudioType is %d && mTrackState is %d",
             mThis->mAudioType, mThis->mTrackState);
        }

        mThis->mDataMutex.lock();
        mThis->mTrackState = TRACK_STATE_UNPLAY;
        mThis->mDataMutex.unlock();
        mThis->mDataWriteCondition.signal();
        mThis->mDataReadCondition.signal();
        CarlifeLog::d("CarlifeAudioPlayer::ITrack gStopAudioTrackThread  final : buffer index read %d, write %d"
        , mThis->mDataReadIndex, mThis->mDataWriteIndex);
        CarlifeLog::d("CarlifeAudioPlayer::ITrack gStopAudioTrackThread: mAudioType:%d stop, flush data",
              mThis->mAudioType);
        {
            mThis->mAudioTrack->pause();
            mThis->mAudioTrack->flush();
            mThis->mAudioTrack->stop();
            mThis->mAudioTrack = NULL;
        }
    } else {
        CarlifeLog::d("CarlifeAudioPlayer::ITrack gStopAudioTrackThread: mAudioType:%d stop mAudioTrack is null",
              mThis->mAudioType);
    }
    // Abondom audio focus.
    CarlifeLog::d("CarlifeAudioPlayer::ITrack gStopAudioTrackThread: mAudioType: stop isAbondomFocus %d",
          mThis->mIsAbandonAudioFocus);
    if (mThis->mIsAbandonAudioFocus == true) {
        mThis->mIsAbandonAudioFocus = false;
        if (mThis->abondomAudioFocus() != AUDIOFOCUS_REQUEST_GRANTED) {
            CarlifeLog::d("CarlifeAudioPlayer::ITrack gStopAudioTrackThread: mAudioType:%d stop"
                  " abondomAudioFocus failed!", mThis->mAudioType);
        }
    }
    mThis->mIsStopping = false;
    CarlifeLog::d("CarlifeAudioPlayer::ITrack gStopAudioTrackThread exit");
    return 0;
}

ITrack::ITrack() {
    mVRState = VR_STATUS_RECORD_IDLE;
    mPauseByVR = false;
    mPauseByPhone = false;
    mTid = -1;
    mCurrentVolume = 1.0f;
    mHasAudioFocus = false;
    // mDataBuffer = new char[MAX_AUDIO_DATA_BUFFER_LENGTH];
    mDataBuffer = NULL;
    mDataReadIndex = 0;
    mDataWriteIndex = 0;
    mIsdataEnough = false;
    mIsInterrupted = false;
    mIsAbandonAudioFocus = true;
    mIsStopping = false;
    mVrTimeDelay = 0;
    mVrInitTime = 0;
    mIsFirstUseVr = true;
    mIsFirstCallback = true;
    mIsVrInit = false;
    mIsNaviRunning = false;
    mIsPhoneCalling = false;
    mSampleRate = 0;
    mChannelCount = 0;
    mSampleFormat = 0;
}

ITrack::~ITrack() {
    CarlifeLog::d("CarlifeAudioPlayer::~ITrack disconstruct");
    if (mDataBuffer != NULL) {
        mDataMutex.lock();
        delete [] mDataBuffer;
        mDataBuffer = NULL;
        mDataMutex.unlock();
    }
}

sp<ITrack> ITrack::getInstance(E_AUDIO_TYPE type) {
    switch (type) {
        case AUDIO_TYPE_MEDIA:
            return MediaTrack::getSingleton();
        case AUDIO_TYPE_TTS:
            return TTSTrack::getSingleton();
        case AUDIO_TYPE_VR:
            return VRTrack::getSingleton();
    }
    return NULL;
}

void* ITrack::initReceiveThread(void* arg) {
    E_AUDIO_TYPE type = *(reinterpret_cast<E_AUDIO_TYPE *>(&arg));
    getInstance(type)->initReceiveThreadInternal();
    return NULL;
}

uint32_t ITrack::initThread() {
    uint32_t ret;

    ret = pthread_attr_init(&mAttr);
    if (ret != 0) {
        CarlifeLog::d("CarlifeAudioPlayer::ITrack Can't init mAudioType:%d thread attr %d", mAudioType, ret);
        return ret;
    }

    ret = pthread_attr_setdetachstate(&mAttr, PTHREAD_CREATE_JOINABLE);
    if (ret != 0) {
        CarlifeLog::d("CarlifeAudioPlayer::ITrack mAudioType:%d Can't set detach attr %d", mAudioType, ret);
        return ret;
    }

    ret = pthread_create(&mTid, &mAttr,
                         ITrack::initReceiveThread,  reinterpret_cast<void*>(mAudioType));
    if (ret != 0) {
        CarlifeLog::d("CarlifeAudioPlayer::ITrack Create mAudioType:%d thread failed!", mAudioType);
        return ret;
    }

    CarlifeLog::d("CarlifeAudioPlayer::ITrack mAudioType:%d created!", mAudioType);
    return ret;
}

void ITrack::joinThread() {
    status_t ret = -1;
    ret = pthread_join(mTid, NULL);
    CarlifeLog::d("CarlifeAudioPlayer::ITrack stopReceiveThread, pthread_join mAudioType:%d, ret:%d", mAudioType, ret);
    mTid = -1;
}

void ITrack::setAudioPlayerListener(sp<CarlifeListener> listener) {
    mListener = listener;
}

void ITrack::onModuleStateChanged(int moduleID, int statusID) {
    CarlifeLog::d("CarlifeAudioPlayer::ITrack onModuleStateChanged type %d moduleID%d statusID%d",
          mAudioType, moduleID, statusID);
    switch (moduleID)     {
        case CARLIFE_PHONE_MODULE_ID:
        {
            E_PHONE_STATE newState = (E_PHONE_STATE) statusID;
            if (statusID == PHONE_STATUS_INCOMING ||
            statusID == PHONE_STATUS_OUTING) {
                mIsPhoneCalling = true;
            } else if (statusID == PHONE_STATUS_IDLE) {
                mIsPhoneCalling = false;
            }
            if (mPhoneState != newState) {
                CarlifeLog::d("CarlifeAudioPlayer::ITrack last mPhoneState:%d", mPhoneState);
                mPhoneState = newState;
            }
            break;
        }
        case CARLIFE_VR_MODULE_ID:
        {
            E_VR_STATE newState = (E_VR_STATE) statusID;
            if (newState == VR_STATUS_RECORD_RUNNING)             {
                mIsFirstUseVr = true;
                mIsFirstCallback = true;
                CarlifeLog::d("CarlifeAudioPlayer::ITrack onModuleStateChanged mIsFirstUseVr:%d", mIsFirstUseVr);
            } else if (newState == VR_STATUS_RECORD_IDLE) {
                CarlifeLog::d("CarlifeAudioPlayer::ITrack onModuleStateChanged: mIsVrInit:%d mVrInitTime %lld",
                      mIsVrInit, mVrInitTime);
                mIsVrInit = false;
                mVrInitTime = 0;
            }
            if (mVRState != newState)             {
                CarlifeLog::d("CarlifeAudioPlayer::ITrack last mVRState:%d", mVRState);
                mVRState = newState;
            }
            break;
        }
        case CARLIFE_NAVI_MODULE_ID:
        {
            if (statusID == NAVI_STATUS_RUNNING) {
               mIsNaviRunning = true;
            } else if (statusID == NAVI_STATUS_IDLE) {
               mIsNaviRunning = false;
            }
        }
        default:
        {
            break;
        }
    }
}

void ITrack::setVolume(float volume) {
    Mutex::Autolock _l(mTrackReleaseLock);
    if (mAudioTrack != NULL) {
        mAudioTrack->setVolume(volume, volume);
    }
    mCurrentVolume = volume;
}

void ITrack::init(S_AUDIO_INIT_PARAMETER *param) {
    if (mAudioType == AUDIO_TYPE_VR) {
        mVrInitTime = getCurrentTime();
        mIsVrInit = true;
    }
    // parameter from CCarLifeLib
    mSampleRate = param->sampleRate;
    mChannelCount = param->channelConfig;
    mSampleFormat = param->sampleFormat;

    // transform parameter for AudioTrack
    audio_format_t format = mSampleFormat == AUDIO_FORMATE_16 ?
            AUDIO_FORMAT_PCM_16_BIT : AUDIO_FORMAT_PCM_8_BIT;
    audio_channel_mask_t channelMask = mChannelCount == CHANNEL_COUNT_2 ?
            AUDIO_CHANNEL_OUT_STEREO : AUDIO_CHANNEL_OUT_MONO;
    size_t frameCount = 0;
    if (AudioTrack::getMinFrameCount(&frameCount, AUDIO_STREAM_DEFAULT,
            mSampleRate) != NO_ERROR) {
        frameCount  = DEFAULT_FRAME_COUNT;
    }

    CarlifeLog::d("CarlifeAudioPlayer::ITrack mAudioType:%d mSampleRate:%d format:%d channelConfig:%d frameCount:%d",
            mAudioType, mSampleRate, format, channelMask, frameCount);
    {
        mDataMutex.lock();
        mDataReadIndex = 0;
        mDataWriteIndex = 0;
        mIsdataEnough = false;
        mDataMutex.unlock();
        stop(false);
        while (true) {
            mTrackReleaseLock.lock();
            if (mIsStopping) {
                mTrackReleaseLock.unlock();
                usleep(10 * 1000);
            } else {
                mTrackReleaseLock.unlock();
                break;
            }
        }
        {
            Mutex::Autolock _l(mTrackReleaseLock);
            mAudioTrack = new AudioTrack();

            if (mDataBuffer == NULL) {
                mDataBuffer = new char[MAX_AUDIO_DATA_BUFFER_LENGTH];
            }

            // maybe fca need this code future
            audio_attributes_t mAudioAttributes;
            memset(&mAudioAttributes, 0, sizeof(audio_attributes_t));

            switch (mStreamType) {
                case AUDIO_STREAM_TTS:
                    CarlifeLog::d("CarlifeAudioPlayer::ITrack::init mStreamType is AUDIO_STREAM_TTS");
                    mAudioAttributes.source = AUDIO_SOURCE_DEFAULT;
                    mAudioAttributes.flags = AUDIO_FLAG_LOW_LATENCY;
                    mAudioAttributes.content_type = AUDIO_CONTENT_TYPE_MUSIC;
                    mAudioAttributes.usage = AUDIO_USAGE_VOICE_COMMUNICATION;
                    memset(mAudioAttributes.tags, 0, AUDIO_ATTRIBUTES_TAGS_MAX_SIZE);
                    memcpy(mAudioAttributes.tags, "addr=4", strlen("addr=4"));
                    break;
                case AUDIO_STREAM_NOTIFICATION:
                    CarlifeLog::d("CarlifeAudioPlayer::ITrack::init mStreamType is AUDIO_STREAM_NOTIFICATION");
                    mAudioAttributes.source = AUDIO_SOURCE_DEFAULT;
                    mAudioAttributes.flags = AUDIO_FLAG_LOW_LATENCY;
                    mAudioAttributes.content_type = AUDIO_CONTENT_TYPE_SPEECH;
                    mAudioAttributes.usage = AUDIO_USAGE_ASSISTANCE_NAVIGATION_GUIDANCE;
                    memset(mAudioAttributes.tags, 0, AUDIO_ATTRIBUTES_TAGS_MAX_SIZE);
                    memcpy(mAudioAttributes.tags, "addr=2", strlen("addr=2"));
                    break;
                case AUDIO_STREAM_MUSIC:
                    CarlifeLog::d("CarlifeAudioPlayer::ITrack::init mStreamType is AUDIO_STREAM_MUSIC");
                    mAudioAttributes.source = AUDIO_SOURCE_DEFAULT;
                    mAudioAttributes.flags = AUDIO_FLAG_LOW_LATENCY;
                    mAudioAttributes.content_type = AUDIO_CONTENT_TYPE_MUSIC;
                    mAudioAttributes.usage = AUDIO_USAGE_MEDIA;
                    memset(mAudioAttributes.tags, 0, AUDIO_ATTRIBUTES_TAGS_MAX_SIZE);
                    memcpy(mAudioAttributes.tags, "addr=1", strlen("addr=1"));
                    break;
                default:
                    CarlifeLog::d("CarlifeAudioPlayer::ITrack::init mStreamType is invalid:[%d]", mStreamType);
            }


            mAudioTrack->set(
                    mStreamType,
                    mSampleRate,
                    format,
                    channelMask,
                    frameCount,
                    AUDIO_OUTPUT_FLAG_FAST,
                    gAudioTrackCallback,
                    this,
                    0,
                    0,
                    false,
                    AUDIO_SESSION_ALLOCATE,
                    AudioTrack::TRANSFER_CALLBACK,
                    NULL,
                    AUDIO_UID_INVALID,
                    -1,
                    &mAudioAttributes);

            if (mAudioTrack != NULL) {
                int initRet = mAudioTrack->initCheck();
                if (initRet != NO_ERROR) {
                    CarlifeLog::e("CarlifeAudioPlayer::ITrack::init initCheck failed[%d]", initRet);
                    return;
                }
            }
            mIsInterrupted = false;
        }
    }
    play();
}

void ITrack::play() {
    bool isFailed = false; {
        Mutex::Autolock _l(mTrackReleaseLock);
        if (mAudioTrack != NULL) {
            mDataMutex.lock();
            mDataReadIndex = 0;
            mDataWriteIndex = 0;
            mIsdataEnough = false;
            mDataMutex.unlock();
            // Request audio focus from AudioRsManager
            if (requestAudioFocus() == AUDIOFOCUS_REQUEST_GRANTED) {
                mTrackState = TRACK_STATE_PLAY;
                // mAudioTrack->setVolume(mCurrentVolume, mCurrentVolume);
                mAudioTrack->start();
            } else {
                isFailed = true;
                CarlifeLog::d("CarlifeAudioPlayer::ITrack mAudioType:%d requestAudioFocus failed!", mAudioType);
            }
        }
    }
    if (isFailed) {
        onRequestFocusFailed();
    }
}

void ITrack::write(u8 *data, u32 len) {
#if 0
    if (VRDumpFile == NULL) {
         VRDumpFile = fopen("/sdcard/VR.pcm", "wb");
    }
    if (VR1DumpFile == NULL) {
         VR1DumpFile = fopen("/sdcard/VR1.pcm", "wb");
    }

    if (VRDumpFile != NULL) {
        CarlifeLog::d("CarlifeAudioPlayer::ITrack::write, write pcm stream to file, size %d", len);
        fwrite(data, 1, len, VRDumpFile);
    }
#endif
    mTrackReleaseLock.lock();
    if (mAudioTrack != NULL && mDataBuffer != NULL) {
        {
            unsigned int emptyLength = 0;
            while (mTrackState == TRACK_STATE_PLAY) {
                mDataMutex.lock();
                if (mDataReadIndex <= mDataWriteIndex) {
                    emptyLength = MAX_AUDIO_DATA_BUFFER_LENGTH - mDataWriteIndex + mDataReadIndex;
                } else {
                    emptyLength = mDataReadIndex - mDataWriteIndex;
                }
                if (emptyLength > len) {
                    mDataMutex.unlock();
                    break;
                } else {
                    mTrackReleaseLock.unlock();
                    CarlifeLog::d("CarlifeAudioPlayer::ITrack write: wait for buffer");
                    mDataWriteCondition.wait(mDataMutex);
                    CarlifeLog::d("CarlifeAudioPlayer::ITrack write: get buffer, state %d", mTrackState);
                    mDataMutex.unlock();
                    mTrackReleaseLock.lock();
                }
            }
            mDataMutex.lock();
            if (mTrackState == TRACK_STATE_PLAY) {
                // CarlifeLog::d("CarlifeAudioPlayer::ITrack write: feed data to buffer, len %d, read index %d,"
                //           " write index %d",len, mDataReadIndex, mDataWriteIndex);
                if (mDataReadIndex <= mDataWriteIndex) {
                    unsigned int tailEmptyLength = MAX_AUDIO_DATA_BUFFER_LENGTH - mDataWriteIndex;
                    int copyLength = tailEmptyLength >= len ? len : tailEmptyLength;
                    memcpy(&mDataBuffer[mDataWriteIndex], data, copyLength);
                    mDataWriteIndex = mDataWriteIndex + copyLength;
                    if (mDataWriteIndex >= MAX_AUDIO_DATA_BUFFER_LENGTH) {
                        mDataWriteIndex = 0;
                    }
                    len = len - copyLength;
                    if (len > 0) {
                        memcpy(&mDataBuffer[mDataWriteIndex], &data[copyLength], len);
                        mDataWriteIndex = mDataWriteIndex + len;
                    }
                } else {
                    memcpy(&mDataBuffer[mDataWriteIndex], data, len);
                    mDataWriteIndex = mDataWriteIndex + len;
                    if (mDataWriteIndex >= MAX_AUDIO_DATA_BUFFER_LENGTH) {
                        mDataWriteIndex = 0;
                    }
                }
                if (isAudioDataEnough(mDataWriteIndex)) {
                    mDataReadCondition.signal();
                }
            } else {
                CarlifeLog::d("CarlifeAudioPlayer::ITrack write: invalid state to write data, type %d, len %d",
                      mAudioType, len);
            }
            mDataMutex.unlock();
        }
    } else {
        CarlifeLog::d("CarlifeAudioPlayer::ITrack mAudioType:%d write mAudioTrack or mDataBuffer is null", mAudioType);
    }
    mTrackReleaseLock.unlock();
}

void ITrack::pause() {
    Mutex::Autolock _l(mTrackReleaseLock);
    CarlifeLog::d("CarlifeAudioPlayer::ITrack mAudioType:%d pause", mAudioType);
    if (mAudioTrack != NULL) {
        mTrackState = TRACK_STATE_UNPLAY;
        mDataWriteCondition.signal();
        mDataReadCondition.signal();
        CarlifeLog::d("CarlifeAudioPlayer::ITrack mAudioType:%d pause, flush data", mAudioType); {
            mAudioTrack->pause();
            mAudioTrack->flush();
        }
    } else {
        CarlifeLog::d("CarlifeAudioPlayer::ITrack mAudioType:%d pause mAudioTrack is null", mAudioType);
    }
}

void ITrack::stop(bool isAbondomFocus) {
    CarlifeLog::d("CarlifeAudioPlayer::ITrack stop: mAudioType:%d isAbondomFocus %d", mAudioType, isAbondomFocus);
    bool locked = false;
    Mutex::Autolock _l(mTrackReleaseLock);
    if (mTrackReleaseLock.tryLock()) {
        locked = true;
        CarlifeLog::d("CarlifeAudioPlayer::ITrack stop: mTrackReleaseLock is true");
    } else {
        CarlifeLog::d("CarlifeAudioPlayer::ITrack stop: mTrackReleaseLock is false");
    }
    if (isAbondomFocus) {
        mIsAbandonAudioFocus = isAbondomFocus;
    }
    CarlifeLog::d("CarlifeAudioPlayer::ITrack stop: mIsStopping:%d ", mIsStopping);
    if (!mIsStopping) {
        mIsStopping = true;
        pthread_attr_t detachAttr;
        pthread_t pid;
        pthread_attr_init(&detachAttr);
        int retAttr = pthread_attr_setdetachstate(&detachAttr, PTHREAD_CREATE_DETACHED);
        int retThread = pthread_create(&pid, &detachAttr, gStopAudioTrackThread, this);
        pthread_attr_destroy(&detachAttr);
        if (retAttr != 0 || retThread != 0) {
            if (retAttr != 0) {
             CarlifeLog::e("CarlifeAudioPlayer::ITrack stop retAttr != 0");
            }
            if (retThread != 0) {
             CarlifeLog::e("CarlifeAudioPlayer::ITrack stop retThread != 0");
            }
            CarlifeLog::e("CarlifeAudioPlayer::ITrack Can't start thread to stop, just stop it here");
            mIsStopping = false;
            mTrackState = TRACK_STATE_UNPLAY;
            mDataWriteCondition.signal();
            mDataReadCondition.signal();
            CarlifeLog::d("CarlifeAudioPlayer::ITrack mAudioType:%d stop, flush data", mAudioType);
            {
                mAudioTrack->pause();
                mAudioTrack->flush();
                mAudioTrack->stop();
                mAudioTrack = NULL;
            }
            if (isAbondomFocus == true) {
                if (abondomAudioFocus() != AUDIOFOCUS_REQUEST_GRANTED) {
                    CarlifeLog::d("CarlifeAudioPlayer::ITrack mAudioType:%d stop abondomAudioFocus failed!",
                          mAudioType);
                }
            }
            CarlifeLog::d("CarlifeAudioPlayer::ITrack mAudioType: stop isAbondomFocus %d", isAbondomFocus);
        } else {
           CarlifeLog::e("CarlifeAudioPlayer::ITrack stop retAttr & retThread == 0");
           usleep(1 * 1000);
        }
    }
    if (locked) {
        mTrackReleaseLock.unlock();
    }
    CarlifeLog::e("CarlifeAudioPlayer::ITrack stop end");
#if 0
    if (mAudioTrack != NULL) {
        if (mAudioType != AUDIO_TYPE_VR) {
            bool hasLeftData = false;
            do {
                if (mIsInterrupted) {
                    break;
                }
                usleep(10 * 1000);
                mDataMutex.lock();
                hasLeftData = mDataReadIndex != mDataWriteIndex;
                mDataMutex.unlock();
            } while (hasLeftData);
        }
        if (mIsInterrupted) {
            mIsInterrupted = false;
        } else {
            CarlifeLog::d("CarlifeAudioPlayer::ITrack Wait 100 ms to play last data");
            usleep(100 * 1000);
        }
        mTrackState = TRACK_STATE_UNPLAY;
        mDataWriteCondition.signal();
        mDataReadCondition.signal();
        CarlifeLog::d("CarlifeAudioPlayer::ITrack mAudioType:%d stop, flush data", mAudioType);
        {
            mAudioTrack->pause();
            mAudioTrack->flush();
            mAudioTrack->stop();
            mAudioTrack = NULL;
        }
    } else {
        CarlifeLog::d("CarlifeAudioPlayer::ITrack mAudioType:%d stop mAudioTrack is null", mAudioType);
    }
    // Abondom audio focus.
    if (isAbondomFocus == true) {
        if (abondomAudioFocus() != AUDIOFOCUS_REQUEST_GRANTED) {
            CarlifeLog::d("CarlifeAudioPlayer::ITrack mAudioType:%d stop abondomAudioFocus failed!", mAudioType);
        }
    }
    CarlifeLog::d("CarlifeAudioPlayer::ITrack mAudioType:%d stop isAbondomFocus %d", isAbondomFocus);
#endif
}

int ITrack::requestAudioFocus() {
    if (mListener != 0) {
        if (mHasAudioFocus) {
            CarlifeLog::d("CarlifeAudioPlayer::ITrack mAudioType:%d has already has audio focus.", mAudioType);
            return AUDIOFOCUS_REQUEST_GRANTED;
        } else {
            int result = mListener->onRequestAudioFocus(mAudioType);
            CarlifeLog::d("CarlifeAudioPlayer::ITrack mAudioType:%d onRequestAudioFocusif (mListener != 0) result:%d",
            mAudioType, result);
            if (result == AUDIOFOCUS_REQUEST_GRANTED) {
                mHasAudioFocus = true;
            } else {
                mHasAudioFocus = false;
            }
            return result;
        }
    } else {
        CarlifeLog::d("CarlifeAudioPlayer::ITrack mAudioType:%d requestAudioFocus mListener is null", mAudioType);
        return AUDIOFOCUS_REQUEST_FAILED;
    }
}

int ITrack::abondomAudioFocus() {
    mHasAudioFocus = false;
    if (mListener != 0) {
        int result = mListener->onAbondomAudioFocus(mAudioType);
        CarlifeLog::d("CarlifeAudioPlayer::ITrack mAudioType:%d onAbondomAudioFocus result:%d", mAudioType, result);
        return result;
    } else {
        CarlifeLog::d("CarlifeAudioPlayer::ITrack mAudioType:%d onAbondomAudioFocus mListener is null", mAudioType);
        return AUDIOFOCUS_REQUEST_FAILED;
    }
}

void ITrack::disconnect() {
#if 0
    if (VRDumpFile != NULL) {
         fclose(VRDumpFile);
    }
    if (VR1DumpFile != NULL) {
         fclose(VR1DumpFile);
    }
#endif
    joinThread();
    interruptAudio();
    stop();
    mSampleRate = 0;
    mChannelCount = 0;
    mSampleFormat = 0;
}

void ITrack::setTrackState(E_TRACK_STATE state) {
    mTrackState = state;
}

E_TRACK_STATE ITrack::getTrackState() {
    return mTrackState;
}

E_PHONE_STATE ITrack::getPhoneState() {
    return mPhoneState;
}
void ITrack::setPauseByPhone(bool pauseByPhone) {
    mPauseByPhone = pauseByPhone;
}

void ITrack::interruptAudio() {
    CarlifeLog::d("CarlifeAudioPlayer::ITrack interruptAudio mVrTimeDelay %lld is start", mVrTimeDelay);
    CarlifeLog::d("CarlifeAudioPlayer::ITrack interruptAudio mIsFirstUseVr: %d", mIsFirstUseVr);
    int timeCount = 0;
    int delayTime = 0;
    if (mIsVrInit && mIsFirstUseVr) {
        while (delayTime <= (200 + mVrTimeDelay)) {
            if (mVRState == VR_STATUS_RECORD_IDLE) {
                CarlifeLog::d("CarlifeAudioPlayer::ITrack interruptAudio break it.");
                break;
            }
            timeCount++;
            usleep(1000*10);
            delayTime = timeCount * 10;
        }
        mIsFirstUseVr = false;
        mVrTimeDelay = 0;
    }
    CarlifeLog::d("CarlifeAudioPlayer::ITrack interruptAudio mVrTimeDelay %lld is end", mVrTimeDelay);
    mIsInterrupted = true;
    mDataMutex.lock();
    mDataReadIndex = 0;
    mDataWriteIndex = 0;
    mIsdataEnough = false;
    mDataMutex.unlock();
    pause();
}

void ITrack::setMuteState(bool isMute) {
    Mutex::Autolock _l(mTrackReleaseLock);
    if (mAudioTrack != NULL) {
        if (isMute) {
            mAudioTrack->setVolume(0, 0);
        } else {
            mAudioTrack->setVolume(mCurrentVolume, mCurrentVolume);
        }
    }
}

int64 ITrack::getCurrentTime() {
    struct timeval tv;
    gettimeofday(&tv, NULL);
    return (static_cast<int64>(tv.tv_sec)) * 1000 +
            static_cast<int64>(tv.tv_usec) / 1000;
}

bool ITrack::isAudioDataEnough(int64 idataPut) {
    if (mAudioType == AUDIO_TYPE_TTS
        || mAudioType == AUDIO_TYPE_VR
        || mIsdataEnough) {
        if (mIsdataEnough == false) {
            mIsdataEnough = true;
        }
    } else {
        double iTimeSec = 0.5;
        int64 iEnoughDataLen = iTimeSec*((mSampleRate*mChannelCount*mSampleFormat)/8);
        if (idataPut > iEnoughDataLen) {
            if (mIsdataEnough == false) {
                mIsdataEnough = true;
                CarlifeLog::d("isAudioDataEnough mIsdataEnough %d  iEnoughDataLen%lld idataPut%lld",
                    mIsdataEnough, iEnoughDataLen, idataPut);
            }
        }
    }
    return mIsdataEnough;
}
