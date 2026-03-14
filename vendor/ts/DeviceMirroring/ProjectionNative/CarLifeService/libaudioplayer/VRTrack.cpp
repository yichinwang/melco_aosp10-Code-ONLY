/*******************************************************************
 *  Copyright(c) 2017-2020 Thundersoft Company
 *  All rights reserved.
 *
 *  File name: VRTrack.cpp
 *  File Descriptoin: process vr tts data form CCarLifeLib.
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

#include "VRTrack.h"
#include "CarlifeLog.h"

using namespace android;
using namespace CCarLifeLibH; //NOLINT

Mutex VRTrack::sLock;
sp<VRTrack> VRTrack::mInstance = NULL;
bool VRTrack::mHasVRInit = false;
bool VRTrack::checkVRData = false;

VRTrack::VRTrack() : ITrack() {
    mAudioType = AUDIO_TYPE_VR;
    mStreamType = AUDIO_STREAM_TTS;
    mIsVRFocusLoss = false;
    mHasVRInit = false;
    CarlifeLog::d("CarlifeAudioPlayer::VRTrack VRTrack construct");
}

VRTrack::~VRTrack() {
    CarlifeLog::d("CarlifeAudioPlayer::VRTrack VRTrack disconstruct");
}

sp<VRTrack> VRTrack::getSingleton() {
    Mutex::Autolock lock(sLock);

    if (mInstance == NULL) {
        mInstance = new VRTrack();
    }

    return mInstance;
}

void VRTrack::initReceiveThreadInternal() {
    CarlifeLog::d("CarlifeAudioPlayer::VRTrack initReceiveThreadInternal mAudioType:%d", mAudioType);
    CCarLifeLib::getInstance()->vrRegisterInit(vrInit);
    CCarLifeLib::getInstance()->vrRegisterNormalData(vrNormalData);
    CCarLifeLib::getInstance()->vrRegisterStop(vrStop);
    CCarLifeLib::getInstance()->vrRegisterVRAudioInterrupt(vrAudioInterrupt);

    while (1) {
        if (-1 == CCarLifeLib::getInstance()->vrReceiveOperation()) {
            CarlifeLog::d("CarlifeAudioPlayer::VRTrack vr channel thread exit!");
            checkVRData = false;
            break;
        }
    }
}

void VRTrack::onAudioFocusChange(int focusChange) {
    CarlifeLog::d("CarlifeAudioPlayer::VRTrack VRTrack onAudioFocusChange focusChange:%d", focusChange);
    if (focusChange == AUDIOFOCUS_GAIN) {
        mIsVRFocusLoss = false;
    } else if (focusChange == AUDIOFOCUS_LOSS || focusChange == AUDIOFOCUS_LOSS_TRANSIENT) {
        mIsVRFocusLoss = true;
        mHasAudioFocus = false;
        S_MODULE_STATUS_CONTROL control;
        control.moduleID = CARLIFE_VR_MODULE_ID;
        control.statusID = VR_STATUS_RECORD_IDLE;
        CCarLifeLib::getInstance()->cmdModuleControl(&control);
        CarlifeLog::d("CarlifeAudioPlayer::VRTrack send to phone stop carlife VR!");
        mInstance->pause();
    }
}

void VRTrack::onRequestFocusFailed() {
    mInstance->stop(false);
    S_MODULE_STATUS_CONTROL control;
    control.moduleID = CARLIFE_VR_MODULE_ID;
    control.statusID = VR_STATUS_RECORD_IDLE;
    CCarLifeLib::getInstance()->cmdModuleControl(&control);
}

void VRTrack::onModuleStateChanged(int moduleID, int statusID) {
    ITrack::onModuleStateChanged(moduleID, statusID);
    switch (moduleID) {
        case CARLIFE_VR_MODULE_ID:
        {
            if (mVRState == VR_STATUS_RECORD_IDLE) {
                /*if (getTrackState() == TRACK_STATE_PLAY) {
                    CarlifeLog::d("CarlifeAudioPlayer::VRTrack force stop vr while exit from vr screen.");
                    vrStop();
                }*/
                CarlifeLog::d("CarlifeAudioPlayer::VRTrack VRTrack onModuleStateChanged mIsVRFocusLoss:%d",
                      mIsVRFocusLoss);
                // interruptVrTts();
                if (mIsVRFocusLoss == true) {
                    CarlifeLog::d("CarlifeAudioPlayer::VRTrack vrStop is real Stop , mIsVRFocusLoss is true ");
                    mInstance->stop(false);
                } else {
                    CarlifeLog::d("CarlifeAudioPlayer::VRTrack vrStop is real Stop , mIsVRFocusLoss is false ");
                    Mutex::Autolock lock(sLock);
                    mInstance->stop();
                }
                mHasVRInit = false;
            } else if (mVRState == VR_STATUS_RECORD_RUNNING) {
                mIsVRFocusLoss = false;
            }
            break;
        }
        default:
        {
            break;
        }
    }
}

void VRTrack::vrInit(CommonUtilH::S_AUDIO_INIT_PARAMETER *param) {
    CarlifeLog::d("CarlifeAudioPlayer::[CCarLifeLibCB]VRTrack vrInit start!, VR state %d", mInstance->mVRState);
    if (mInstance->mVRState == VR_STATUS_RECORD_RUNNING) {
        Mutex::Autolock lock(sLock);
        mInstance->mVRState = VR_STATUS_RECORD_RUNNING;
        checkVRData = true;
        mInstance->init(param);
        mHasVRInit = true;
    }
    CarlifeLog::d("CarlifeAudioPlayer::[CCarLifeLibCB]VRTrack vrInit end!");
}

void VRTrack::vrNormalData(u8 *data, u32 len) {
    if (checkVRData) {
        for (int i = 0; i < len; i++) {
            if (0 != data[i]) {
                checkVRData = false;
                break;
            }
            if (i == len - 1) {
                CarlifeLog::d("CarlifeAudioPlayer::vrNormalData, vr data is zero");
            }
        }
    }
    if (!mHasVRInit && mInstance->mVRState == VR_STATUS_RECORD_RUNNING) {
        Mutex::Autolock lock(sLock);
        mHasVRInit = true;
        CommonUtilH::S_AUDIO_INIT_PARAMETER param;
        param.sampleRate = 16000;
        param.channelConfig = 1;
        param.sampleFormat = 16;
        mInstance->mVRState = VR_STATUS_RECORD_RUNNING;
        mInstance->init(&param);
    }
    mInstance->write(data, len);
    /*if (mInstance->getTrackState() == TRACK_STATE_PLAY) {
        mInstance->write(data, len);
    } else {
        CarlifeLog::d("CarlifeAudioPlayer::VRTrack vrNormalData lost data");
    }*/
}

void VRTrack::vrStop() {
    CarlifeLog::d("CarlifeAudioPlayer::[CCarLifeLibCB]VRTrack vrStop just skip it");
    // mInstance->stop(false);
    mHasVRInit = false;
    checkVRData = false;
}

void VRTrack::vrAudioInterrupt() {
    CarlifeLog::d("CarlifeAudioPlayer::[CCarLifeLibCB]VRTrack vrAudioInterrupt, skip it");
    // mInstance->interruptAudio();
}

void VRTrack::interruptVrTts() {
    CarlifeLog::d("CarlifeAudioPlayer::VRTrack interruptVrTts");
    mInstance->interruptAudio();
}

