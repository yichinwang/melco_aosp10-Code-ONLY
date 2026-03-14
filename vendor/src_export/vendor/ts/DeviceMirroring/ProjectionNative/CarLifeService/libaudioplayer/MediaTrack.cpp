/*******************************************************************
 *  Copyright(c) 2017-2020 Thundersoft Company
 *  All rights reserved.
 *
 *  File name: MediaTrack.cpp
 *  File Descriptoin: process media data form CCarLifeLib.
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
#include "CarlifeLog.h"

#include <stdio.h>

using namespace android;
using namespace CCarLifeLibH; //NOLINT

Mutex MediaTrack::sLock;
sp<MediaTrack> MediaTrack::mInstance = NULL;
bool MediaTrack::checkMediaData = false;

#ifdef DUMP_MEDIA_DATA
static FILE *dumpFile = NULL;
#endif

#define MSG_MEDIA_INIT 0x00030001
#define MSG_MEDIA_STOP 0x00030002
#define MSG_MEDIA_PAUSE 0x00030003
#define MSG_MEDIA_RESUME_PLAY 0x00030004

void *gRequestMediaChangeThread(void *arg) {
    MediaTrack *mThis = reinterpret_cast<MediaTrack *>(arg);
    CarlifeLog::d("CarlifeAudioPlayer::MediaTrack gRequestMediaChangeThread: mRequestMediaChangeNo %d",
          mThis->mRequestMediaChangeNo);
    mThis->mMediaChangeMutex.lock();
    int originalRequestNo = mThis->mRequestMediaChangeNo;
    mThis->mMediaChangeMutex.unlock();
    usleep(200 * 1000);
    {
        Mutex::Autolock lock(mThis->mMediaChangeMutex);
        if (originalRequestNo == mThis->mRequestMediaChangeNo) {
            if (mThis->mHasAudioFocus) {
                if (mThis->mMusicState != MUSIC_STATUS_RUNNING) {
                    CarlifeLog::d("CarlifeAudioPlayer::MediaTrack gRequestMediaChangeThread: Play music on the phone");
                    mThis->ctrlMDPlay();
                }
            } else {
                if (mThis->mMusicState == MUSIC_STATUS_RUNNING) {
                    CarlifeLog::d("CarlifeAudioPlayer::MediaTrack gRequestMediaChangeThread: Pause music on the phone");
                    mThis->ctrlMDPause();
                }
            }
        }
    }
    CarlifeLog::d("CarlifeAudioPlayer::MediaTrack gRequestMediaChangeThread: exit");
    return NULL;
}

MediaTrack::MediaTrack() : ITrack() {
    mAudioType = AUDIO_TYPE_MEDIA;
    mMusicState = MUSIC_STATUS_IDLE;
    mTransientPause = false;
    mStreamType = AUDIO_STREAM_MUSIC;
    mRequestMediaChangeNo = 0;
    CarlifeLog::d("CarlifeAudioPlayer::MediaTrack MediaTrack construct");
}

MediaTrack::~MediaTrack() {
    CarlifeLog::d("CarlifeAudioPlayer::MediaTrack ~MediaTrack disconstruct");
}

void MediaTrack::mediaInitCb(S_AUDIO_INIT_PARAMETER *param) {
    CarlifeLog::d("CarlifeAudioPlayer::[CCarLifeLibCB]MediaTrack mediaStatus_mediaInitCb start!");
    if (mListener == NULL) {
        CarlifeLog::d("CarlifeAudioPlayer::MediaTrack MediaTrack::mediaInitCb mListener is NULL");
    } else {
        mListener->onMediaPlayStatusChanged(MSG_MEDIA_INIT);
    }
    checkMediaData = true;
    mInstance->init(param);
    CarlifeLog::d("CarlifeAudioPlayer::[CCarLifeLibCB]MediaTrack mediaStatus_mediaInitCb end!");
}

void MediaTrack::mediaNormalDataCb(u8 *data, u32 len) {
    if (checkMediaData) {
        for (int i = 0; i < len; i++) {
            if (0 != data[i]) {
                checkMediaData = false;
                break;
            }
            if (i == len - 1) {
                CarlifeLog::d("CarlifeAudioPlayer::mediaNormalDataCb, media data is zero");
            }
        }
    }
    mInstance->write(data, len);
#ifdef DUMP_MEDIA_DATA
    if (dumpFile == NULL) {
        dumpFile = fopen("/data/media_dump.pcm", "wb");
    }
    if (dumpFile != NULL) {
        fwrite(data, 1, len, dumpFile);
    }
#endif
}

void MediaTrack::mediaStopCb(void) {
    CarlifeLog::d("CarlifeAudioPlayer::[CCarLifeLibCB]MediaTrack mediaStatus_mediaStopCb start!");
    if (mListener == NULL) {
        CarlifeLog::d("CarlifeAudioPlayer::MediaTrack MediaTrack::mediaStopCb mListener is NULL");
    } else {
        mListener->onMediaPlayStatusChanged(MSG_MEDIA_STOP);
    }
    mInstance->pause();
#ifdef DUMP_MEDIA_DATA
    if (dumpFile != NULL) {
        fclose(dumpFile);
        dumpFile = NULL;
    }
#endif
    CarlifeLog::d("CarlifeAudioPlayer::[CCarLifeLibCB]MediaTrack mediaStatus_mediaStopCb end!");
}

void MediaTrack::mediaPauseCb(void) {
    CarlifeLog::d("CarlifeAudioPlayer::[CCarLifeLibCB]MediaTrack mediaStatus_mediaPauseCb start!");
    if (mListener == NULL) {
        CarlifeLog::d("CarlifeAudioPlayer::MediaTrack MediaTrack::mediaPauseCb mListener is NULL");
    } else {
        mListener->onMediaPlayStatusChanged(MSG_MEDIA_PAUSE);
    }
    mInstance->pause();
    CarlifeLog::d("CarlifeAudioPlayer::[CCarLifeLibCB]MediaTrack mediaStatus_mediaPauseCb end!");
}

void MediaTrack::mediaResumeCb(void) {
    CarlifeLog::d("CarlifeAudioPlayer::[CCarLifeLibCB]MediaTrack mediaStatus_mediaResumeCb start!");
    if (mListener == NULL) {
        CarlifeLog::d("CarlifeAudioPlayer::MediaTrack MediaTrack::mediaResumeCb mListener is NULL");
    } else {
        mListener->onMediaPlayStatusChanged(MSG_MEDIA_RESUME_PLAY);
    }
    checkMediaData = true;
    mInstance->play();
    CarlifeLog::d("CarlifeAudioPlayer::[CCarLifeLibCB]MediaTrack mediaStatus_mediaResumeCb end!");
}

void MediaTrack::mediaSeekCb(void) {
    CarlifeLog::d("CarlifeAudioPlayer::MediaTrack mediaStatus_mediaSeekCb");
}

sp<MediaTrack> MediaTrack::getSingleton() {
    Mutex::Autolock lock(sLock);

    if (mInstance == NULL) {
        mInstance = new MediaTrack();
    }

    return mInstance;
}

void MediaTrack::initReceiveThreadInternal() {
    CarlifeLog::d("CarlifeAudioPlayer::MediaTrack initReceiveThreadInternal mAudioType:%d", mAudioType);
    CCarLifeLib::getInstance()->mediaRegisterInit(mediaInitCb);
    CCarLifeLib::getInstance()->mediaRegisterNormalData(mediaNormalDataCb);
    CCarLifeLib::getInstance()->mediaRegisterStop(mediaStopCb);
    CCarLifeLib::getInstance()->mediaRegisterPause(mediaPauseCb);
    CCarLifeLib::getInstance()->mediaRegisterResume(mediaResumeCb);
    CCarLifeLib::getInstance()->mediaRegisterSeek(mediaSeekCb);

    while (1) {
        if (-1 == CCarLifeLib::getInstance()->mediaReceiveOperation()) {
            CarlifeLog::d("CarlifeAudioPlayer::MediaTrack media channel thread exit!");
            checkMediaData = false;
            break;
        }
    }
}

void MediaTrack::onAudioFocusChange(int focusChange) {
    CarlifeLog::d("CarlifeAudioPlayer::MediaTrack MediaTrack onAudioFocusChange focusChange:%d", focusChange);
    if (focusChange == AUDIOFOCUS_GAIN) {
        mHasAudioFocus = true;
        if (mInstance->mTrackState != TRACK_STATE_PLAY) {
            mInstance->play();
        } else {
            CarlifeLog::d("CarlifeAudioPlayer::MediaTrack onAudioFocusChange mTrackState is already play");
        }
        // mInstance->setVolume(1.0f);
        if (mVRState == VR_STATUS_RECORD_IDLE && mPhoneState == PHONE_STATUS_IDLE) {
            if (!startRequestMediaChangeThread()) {
                if (mMusicState != MUSIC_STATUS_RUNNING) {
                    ctrlMDPlay();
                }
            }
        } else if (mVRState == VR_STATUS_RECORD_RUNNING) {
            CarlifeLog::d("CarlifeAudioPlayer::MediaTrack media not play cause by VR is running!");
            mPauseByVR = true;
        } else if (mPhoneState != PHONE_STATUS_IDLE) {
            CarlifeLog::d("CarlifeAudioPlayer::MediaTrack media not play cause by Phone is running!");
            mPauseByPhone = true;
        }
    } else if (focusChange == AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK) {
        mHasAudioFocus = true;
        // mInstance->setVolume(0.3f);
    } else if (focusChange == AUDIOFOCUS_LOSS_TRANSIENT || focusChange == AUDIOFOCUS_LOSS) {
        mHasAudioFocus = false;
        CarlifeLog::d("CarlifeAudioPlayer::MediaTrack MediaTrack loss focus mTrackState:%d mPhoneState:%d mVRState:%d",
              mTrackState, mPhoneState, mVRState);
        if (mTrackState == TRACK_STATE_PLAY) {
            mInstance->pause();
            // mInstance->setMuteState(true);
            if (!startRequestMediaChangeThread()) {
                if (mMusicState == MUSIC_STATUS_RUNNING) {
                    ctrlMDPause();
                }
            }
        }
    }
    CarlifeLog::d("CarlifeAudioPlayer::MediaTrack onAudioFocusChange mHasAudioFocus is %d", mHasAudioFocus);
}

void MediaTrack::onRequestFocusFailed() {
    ctrlMDPause();
}

void MediaTrack::onModuleStateChanged(int moduleID, int statusID) {
    ITrack::onModuleStateChanged(moduleID, statusID);
    switch (moduleID) {
        case CARLIFE_PHONE_MODULE_ID:
        {
            if (mPhoneState== PHONE_STATUS_IDLE) {
                CarlifeLog::d("CarlifeAudioPlayer::MediaTrack onModuleStateChanged mPauseByPhone is %d", mPauseByPhone);
                if (mPauseByPhone) {
                    mPauseByPhone = false;
                    // if (mMusicState != MUSIC_STATUS_RUNNING) {
                    //     ctrlMDPlay();
                    //     int ret = -1;
                    //     pthread_t judgeMusicThread;
                    //     pthread_attr_t attr;
                    //     pthread_attr_init(&attr);
                    //     pthread_attr_setdetachstate(&attr, PTHREAD_CREATE_DETACHED);

                    //     ret = pthread_create(&judgeMusicThread, &attr, judgeMusicPlayThread, this);
                    //     if (ret != 0) {
                    //         CarlifeLog::e("CarlifeAudioPlayer::MediaTrack judgeMusicThread create failed!, ret:%d",
                    //               ret);
                    //     } else {
                    //         CarlifeLog::d("CarlifeAudioPlayer::MediaTrack judgeMusicThread created!");
                    //     }
                    // }
                }
            } else if (mPhoneState == PHONE_STATUS_INCOMING) {
                if (mMusicState == MUSIC_STATUS_RUNNING) {
                    mPauseByPhone = true;
                    // ctrlMDPause();
                }
            } else {
                if (mMusicState == MUSIC_STATUS_RUNNING) {
                    mPauseByPhone = true;
                }
            }
            break;
        }
        case CARLIFE_VR_MODULE_ID:
        {
            if (mVRState == VR_STATUS_RECORD_IDLE && mPauseByVR) {
                mPauseByVR = false;
                ctrlMDPlay();
            }
            break;
        }
        case CARLIFE_MUSIC_MODULE_ID:
        {
            E_MUSIC_STATE newState = (E_MUSIC_STATE) statusID;
            if (mMusicState != newState) {
                CarlifeLog::d("CarlifeAudioPlayer::MediaTrack last mMusicState:%d", mMusicState);
                mMusicState = newState;
                if (mMusicState == MUSIC_STATUS_RUNNING) {
                    // mInstance->setMuteState(false);
                } else {
                    // mInstance->setMuteState(true);
                }
            }
            break;
        }
        default:
        {
            break;
        }
    }
}

void MediaTrack::disconnect() {
    mHasAudioFocus = false;
    checkMediaData = false;
    joinThread();
    CarlifeLog::d("CarlifeAudioPlayer::MediaTrack Do not abondomAudioFocus while media disconnect.");
    mInstance->stop(false);
}

void MediaTrack::ctrlMDPlay() {
    CarlifeLog::d("CarlifeAudioPlayer::MediaTrack play in MediaTrack mTransientPause %d", mTransientPause);
    if (mTransientPause) {
        mTransientPause = false;
        S_MODULE_STATUS_CONTROL control;
        control.moduleID = CARLIFE_MUSIC_MODULE_ID;
        control.statusID = MUSIC_STATUS_RUNNING;
        CCarLifeLib::getInstance()->cmdModuleControl(&control);
    }
}

void MediaTrack::ctrlMDPause() {
    mTransientPause = true;
    CarlifeLog::d("CarlifeAudioPlayer::MediaTrack pause in MediaTrack");
    S_MODULE_STATUS_CONTROL control;
    control.moduleID = CARLIFE_MUSIC_MODULE_ID;
    control.statusID = MUSIC_STATUS_IDLE;
    CCarLifeLib::getInstance()->cmdModuleControl(&control);
}

void* MediaTrack::judgeMusicPlayThread(void *arg) {
    CarlifeLog::d("CarlifeAudioPlayer::MediaTrack judgeMusicPlayThread, arg:%p", arg);
    MediaTrack *mediaTrack = static_cast<MediaTrack *>(arg);
    /*for (int i = 0; i < 50; i++) {
        if (mediaTrack->mMusicState == MUSIC_STATUS_RUNNING) {
            CarlifeLog::d("CarlifeAudioPlayer::MediaTrack judgeMusicPlayThread: Carlife music is already play!");
            break;
        } else {
            usleep(100*1000);
        }
    }*/
    if (mediaTrack->mMusicState != MUSIC_STATUS_RUNNING && mediaTrack->mHasAudioFocus) {
        CarlifeLog::d("CarlifeAudioPlayer::MediaTrack judgeMusicPlayThread: Try to play media, mTransientPause %d",
            mediaTrack->mTransientPause);
        // mediaTrack->mTransientPause = true;
        mediaTrack->ctrlMDPlay();
    }
    CarlifeLog::d("CarlifeAudioPlayer::MediaTrack judgeMusicPlayThread exit");
    return NULL;
}

bool MediaTrack::startRequestMediaChangeThread() {
    pthread_attr_t detachAttr;
    pthread_t pid;
    pthread_attr_init(&detachAttr);
    int retAttr = pthread_attr_setdetachstate(&detachAttr, PTHREAD_CREATE_DETACHED);
    mMediaChangeMutex.lock();
    mRequestMediaChangeNo++;
    if (mRequestMediaChangeNo >= 65535) {
        mRequestMediaChangeNo = 0;
    }
    mMediaChangeMutex.unlock();
    int retThread = pthread_create(&pid, &detachAttr, gRequestMediaChangeThread, this);
    pthread_attr_destroy(&detachAttr);
    if (retAttr != 0 || retThread != 0) {
        CarlifeLog::e("CarlifeAudioPlayer::MediaTrack startRequestMediaChangeThread: Failed to create thread %d %d",
                retAttr, retThread);
        return false;
    }
    return true;
}
