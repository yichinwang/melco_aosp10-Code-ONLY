/*******************************************************************
 *  Copyright(c) 2017-2020 Thundersoft Company
 *  All rights reserved.
 *
 *  File name: TTSTrack.cpp
 *  File Descriptoin: process navi tts data form CCarLifeLib.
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

#include "TTSTrack.h"
#include "CarlifeLog.h"

using namespace android;
using namespace CCarLifeLibH; //NOLINT

Mutex TTSTrack::sLock;
sp<TTSTrack> TTSTrack::mInstance = NULL;
bool TTSTrack::checkTTSData = false;

TTSTrack::TTSTrack() : ITrack() {
    mAudioType = AUDIO_TYPE_TTS;
    mStreamType = AUDIO_STREAM_NOTIFICATION;
    CarlifeLog::d("CarlifeAudioPlayer::TTSTrack TTSTrack construct");
}

TTSTrack::~TTSTrack() {
    CarlifeLog::d("CarlifeAudioPlayer::TTSTrack TTSTrack disconstruct");
}

sp<TTSTrack> TTSTrack::getSingleton() {
    Mutex::Autolock lock(sLock);

    if (mInstance == NULL) {
        mInstance = new TTSTrack();
    }

    return mInstance;
}

void TTSTrack::initReceiveThreadInternal() {
    CarlifeLog::d("CarlifeAudioPlayer::TTSTrack initReceiveThreadInternal mAudioType:%d", mAudioType);
    // CCarLifeLib::getInstance()->ttsRegisterInit(ttsInit);
    CCarLifeLib::getInstance()->ttsRegisterNormalData(ttsNormalData);
    // CCarLifeLib::getInstance()->ttsRegisterStop(ttsStop);

    while (1) {
        if (-1 == CCarLifeLib::getInstance()->ttsReceiveOperation()) {
            CarlifeLog::d("CarlifeAudioPlayer::TTSTrack tts channel thread exit!");
            checkTTSData = false;
            break;
        }
    }
}

void TTSTrack::onAudioFocusChange(int focusChange) {
    CarlifeLog::d("CarlifeAudioPlayer::TTSTrack TTSTrack onAudioFocusChange focusChange:%d", focusChange);
    if (focusChange == AUDIOFOCUS_GAIN) {
        // do nothing.
    } else if (focusChange == AUDIOFOCUS_LOSS_TRANSIENT || focusChange == AUDIOFOCUS_LOSS) {
        ttsStop();
    }
}

void TTSTrack::onRequestFocusFailed() {
    mInstance->stop(false);
    // TODO: maybe need control MD stop
}

void TTSTrack::ttsInit(S_AUDIO_INIT_PARAMETER *param) {
    CarlifeLog::d("CarlifeAudioPlayer::TTSTrack ttsInit : mInstance->mTrackState === %d", mInstance->getTrackState());
    /*if (mInstance->getTrackState() == TRACK_STATE_PLAY) {
      usleep(1000* 1000);
    }*/
    checkTTSData = true;
    mInstance->init(param);
}

void TTSTrack::ttsNormalData(u8 *data, u32 len) {
    if (checkTTSData) {
        for (int i = 0; i < len; i++) {
            if (0 != data[i]) {
                checkTTSData = false;
                break;
            }
            if (i == len - 1) {
                CarlifeLog::d("CarlifeAudioPlayer::ttsNormalData, tts data is zero");
            }
        }
    }
    /*if (mInstance->getTrackState() == TRACK_STATE_PLAY) {
        mInstance->write(data, len);
    } else {
        CarlifeLog::d("CarlifeAudioPlayer::TTSTrack ttsNormalData lost data");
    }*/
    mInstance->write(data, len);
}

void TTSTrack::ttsStop() {
    CarlifeLog::d("CarlifeAudioPlayer::TTSTrack enter ttsStop!");
    mInstance->mIsInterrupted = true;
    mInstance->stop();
    checkTTSData = false;
    CarlifeLog::d("CarlifeAudioPlayer::TTSTrack exit ttsStop!");
}
