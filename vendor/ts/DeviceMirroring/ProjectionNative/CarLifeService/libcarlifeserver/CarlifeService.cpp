/*******************************************************************
 *  Copyright(c) 2017-2020 Thundersoft Company
 *  All rights reserved.
 *
 *  File name:CarlifeService.cpp
 *
 *  Author:
 *      hanlang0802
 *  Date:
 *      2017/03/15
 *
 ******************************************************************/

#define LOG_NDEBUG 0
#define LOG_TAG "CarlifeService"

#include <utils/Log.h>
#include <utils/Errors.h>
#include <utils/String8.h>

#include "CarlifeVehicle.h"

#include "VideoPlayer.h"
#include "AudioPlayer.h"
#include "AudioRecorder.h"

#include "CarlifeService.h"
#include "CarlifeLog.h"

namespace android {

Mutex CarlifeService::sLock;
sp<CarlifeService> CarlifeService::sInstance = NULL;

CarlifeService::CarlifeService() {
    CarlifeLog::d("CarlifeService::CarlifeService");
    mCarlifeVehicle = NULL;
    mVideoPlayer = NULL;
    mAudioPlayer = NULL;
    mAudioRecorder = NULL;
    mCurrentState = CARLIFE_DISCONNECTED;
}

CarlifeService::~CarlifeService() {
    CarlifeLog::d("CarlifeService::~CarlifeService");
}

sp<CarlifeService> CarlifeService::getInstance() {
    Mutex::Autolock lock(sLock);

    if (sInstance == NULL) {
        sInstance = new CarlifeService();
    }

    return sInstance;
}

void CarlifeService::clearInstance() {
    sInstance = NULL;
}

void CarlifeService::reset() {
    CarlifeLog::d("CarlifeService::reset, mCurrentState:%d, mCarlifeVehicle:%p,"
          "mVideoPlayer:%p, mAudioPlayer:%p, mAudioRecorder:%p",
          mCurrentState, mCarlifeVehicle.get(), mVideoPlayer.get(),
          mAudioPlayer.get(), mAudioRecorder.get());
    if ((mCurrentState == CARLIFE_DISCONNECTED) &&
        (mCarlifeVehicle == NULL) &&
        (mVideoPlayer == NULL) &&
        (mAudioPlayer == NULL) &&
        (mAudioRecorder == NULL)) {
        return;
    }

    sp<CarlifeVehicle> cv = NULL;
    if (mCarlifeVehicle != NULL) {
        cv = mCarlifeVehicle;
        mCarlifeVehicle.clear();
        mCarlifeVehicle = NULL;
        cv->disconnect();
    }

    if (mVideoPlayer != NULL) {
        mVideoPlayer->disconnect();
        mVideoPlayer.clear();
        mVideoPlayer = NULL;
    }

    if (mAudioPlayer != NULL) {
        mAudioPlayer->disconnect();
        mAudioPlayer.clear();
        mAudioPlayer = NULL;
    }

    if (mAudioRecorder != NULL) {
        mAudioRecorder->disconnect();
        mAudioRecorder.clear();
        mAudioRecorder = NULL;
    }

    /*
    if (cv != NULL) {
        cv->disconnectCarlifeLib();
    }
    */

    // sleep for a while to wait the Mobile device ready
    // just sleep 500ms
    usleep(500000);

    mCurrentState = CARLIFE_DISCONNECTED;
}

status_t CarlifeService::connect(String8& mIp, String8& cuid) {
    if (mCurrentState == CARLIFE_CONNECTED) {
        reset();
    }
    CarlifeLog::d("CarlifeService::connect, mIp:%s cuid:%s", mIp.string(), cuid.string());
    status_t ret = -1;

    mCarlifeVehicle = CarlifeVehicle::getInstance();

    ret = mCarlifeVehicle->connect(mIp);
    if (ret != NO_ERROR) {
        CarlifeLog::e("CarlifeService::connect failed");
        return ret;
    }

    ret = mCarlifeVehicle->startCmdThread();
    if (ret) {
        CarlifeLog::e("CarlifeService::start cmd thread failed, ret:%d", ret);
        return ret;
    }

    mAudioRecorder = AudioRecorder::getInstance();
    ret = mAudioRecorder->initAudioRecorder();
    if (ret) {
        CarlifeLog::e("CarlifeService::initAudioRecorder failed, ret:%d", ret);
        return ret;
    }

    mVideoPlayer = VideoPlayer::getInstance();
    ret = mVideoPlayer->initVideoThreads();
    if (ret) {
        CarlifeLog::e("CarlifeService::create video thread failed, ret:%d", ret);
        return ret;
    }

    mAudioPlayer = AudioPlayer::getInstance();
    ret = mAudioPlayer->initAudioThreads();
    if (ret) {
        CarlifeLog::e("CarlifeService::init Audio Threads failed, ret:%d", ret);
        return ret;
    }

    ret = mCarlifeVehicle->startProtocolNegotiation(cuid);
    if (ret) {
        CarlifeLog::e("CarlifeService::carlife vehicle start failed, ret:%d", ret);
        return ret;
    }

    ret = mVideoPlayer->startVideoEncoderInit();
    if (ret) {
        CarlifeLog::e("CarlifeService::start video encoder init failed, ret:%d", ret);
        return ret;
    }

    mCarlifeVehicle->setCarlifeVehicleListener(new AudioPlayer::ModuleStateListener());
    mCurrentState = CARLIFE_CONNECTED;
    mCarlifeVehicle->startVideoHeartThread();
    CarlifeLog::d("CarlifeService::connect end");
    return ret;
}

status_t CarlifeService::disconnect() {
    CarlifeLog::d("CarlifeService::disconnect start");
    status_t ret = NO_ERROR;
    reset();
    sInstance.clear();
    sInstance = NULL;
    CarlifeLog::d("CarlifeService::disconnect end");
    return ret;
}

int CarlifeService::getCarLifeState() {
    CarlifeLog::d("CarlifeService::getCarLifeState state %d", mCurrentState);
    if (mCarlifeVehicle != NULL) {
        if (mCarlifeVehicle->getCarLifeState() == 1) {
            mCurrentState = CARLIFE_CONNECTED;
        } else {
            mCurrentState = CARLIFE_DISCONNECTED;
        }
        CarlifeLog::d("CarlifeService::getCarLifeState update current state to %d", mCurrentState);
    } else {
        mCurrentState = CARLIFE_DISCONNECTED;
    }
    return static_cast<int>(mCurrentState);
}

};  // namespace android
