/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "QCarCamUnit.h"
#include <Log/LogConstants.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

using std::chrono_literals::operator""ms;

namespace {
const auto RECOVER_TIME{100ms};
}

QCarCamUnit::QCarCamUnit()
    : mQCarCamWrapper{}
    , mQCarCamSubscriber{mQCarCamWrapper}
    , mQCarCamState{0}
{
}

QCarCamUnit::~QCarCamUnit()
{
    if (isInitialized())
        deinitQCarCam();
}

bool QCarCamUnit::initQCarCam(const ECamType cameraType)
{
    bool result = false;

    do {
        if (isInitialized()) {
            EarlyLogW("QCarCamUnit::initQCarCam: already initialized");
            break;
        }

        EarlyLogI("QCarCamUnit::initQCarCam:");
        EQCarCamInput input = cameraTypeToInputType(cameraType);

        if (input == EQCarCamInput::EUndefinedInput) {
            EarlyLogE("QCarCamUnit::initQCarCam: undefined input");
            break;
        }

        if (!mQCarCamWrapper.initialize()) {
            break;
        }

        if (!mQCarCamWrapper.queryInputs()) {
            break;
        }

        EarlyLogI("QCarCamUnit::initQCarCam: queryInputs success");

        mInput = mQCarCamWrapper.open(input);

        if (!mInput) {
            break;
        }

        EarlyLogI("QCarCamUnit::initQCarCam: open success for input %u",
                  static_cast<uint8_t>(mInput->input));

        if (input == EQCarCamInput::EAnalogueInput) {
            EarlyLogI("QCarCamUnit::initQCarCam: set QCARCAM_KEEP_EVERY_2FRAMES");
            mQCarCamWrapper.setHalfFramerate();
        }

        mQCarCamSubscriber.subscribe();
        mQCarCamState.set(EQCarCamFlag::EStateInitialized);
        EarlyLogI("QCarCamUnit::init: initialized");
        result = true;
    } while (false);

    return result;
}

bool QCarCamUnit::deinitQCarCam()
{
    bool result = false;

    if (isStarted()) {
        EarlyLogI("QCarCamUnit::deinitQCarCam: Stop QCarCam");

        {
            std::unique_lock<std::mutex> lock(mFrameProcessedMutex);
            mCondVar.wait(lock,
                          [this] { return !mQCarCamState.test(EQCarCamFlag::EFrameProcessed); });
            result = mQCarCamWrapper.stop();
        }

        if (result) {
            mQCarCamState.reset(EQCarCamFlag::EStateStarted);
            EarlyLogI("QCarCamUnit::deinitQCarCam: stopped");
        }
    }

    EarlyLogI("QCarCamUnit::deinitQCarCam: Unsubscribe all subscibers");

    {
        std::unique_lock<std::mutex> lock(mFrameProcessedMutex);
        mCondVar.wait(lock, [this] { return !mQCarCamState.test(EQCarCamFlag::EFrameProcessed); });
        mQCarCamSubscriber.unsubscribe();
        result = mQCarCamWrapper.close();
    }

    if (result) {
        mQCarCamState.reset(EQCarCamFlag::EStateInitialized);
        EarlyLogI("QCarCamUnit::deinitQCarCam: closed");
    }

    EarlyLogI("QCarCamUnit::deinitQCarCam: Uninitialize QCarCam");
    mQCarCamWrapper.uninitialize();

    return result;
}

bool QCarCamUnit::getInitBuffersInfo(Resolution16_t& resolution, qcarcam_color_fmt_t& colorFormat)
{
    bool result = false;

    if (mInput) {
        resolution = mInput->resolution;
        colorFormat = mInput->colorformat;
        result = true;
    }

    return result;
}

bool QCarCamUnit::setBuffersInfo(const VideoBuffersInfo& buffers)
{
    return mQCarCamWrapper.setBuffersInfo(buffers);
}

bool QCarCamUnit::startQCarCam()
{
    bool result = false;
    do {
        if (!isInitialized()) {
            EarlyLogW("QCarCamUnit::startQCarCam: camera not initialized");
            break;
        }

        if (isStarted()) {
            EarlyLogW("QCarCamUnit::startQCarCam: already started");
            break;
        }

        if (mQCarCamState.test(EQCarCamFlag::EStatePendingRecovering)) {
            EarlyLogW("QCarCamUnit::startQCarCam: camera in pending recovering");
            break;
        }

        result = mQCarCamWrapper.start();

        if (result) {
            mQCarCamState.set(EQCarCamFlag::EStateStarted);
            EarlyLogI("QCarCamUnit::startQCarCam: started");

            mErrorDispatcher.start();
        }
        else {
            mQCarCamSubscriber.processEvent(EQCarCamEvent::EStartFailed);
        }
    } while (false);

    return result;
}

bool QCarCamUnit::stopQCarCam()
{
    bool result = false;

    do {
        if (!isStarted()) {
            EarlyLogW("QCarCamUnit::stopQCarCam: camera not started");
            break;
        }
        if (mQCarCamState.test(EQCarCamFlag::EStatePendingRecovering)) {
            EarlyLogW("QCarCamUnit::stopQCarCam: camera is pending to recovering ");
            break;
        }

        {
            std::unique_lock<std::mutex> lock(mFrameProcessedMutex);
            mCondVar.wait(lock,
                          [this] { return !mQCarCamState.test(EQCarCamFlag::EFrameProcessed); });

            result = mQCarCamWrapper.stop();
        }

        if (result) {
            mQCarCamState.reset(EQCarCamFlag::EStateStarted);
            EarlyLogI("QCarCamUnit::stopQCarCam: stopped");

            mErrorDispatcher.stop();
        }
        else {
            EarlyLogI("QCarCamUnit::stopQCarCam: error QCarCam stop");
        }

    } while (false);

    return result;
}

bool QCarCamUnit::recoverQCarCam()
{
    bool result = false;
    do {
        if (!mErrorDispatcher.isStarted()) {
            EarlyLogW("QCarCamUnit::recoverQCarCam: error dispatcher isn't started ");
            break;
        }

        if (mQCarCamState.test(EQCarCamFlag::EStatePendingRecovering)) {
            mErrorDispatcher.reset();
            result = true;
            break;
        }

        {
            std::unique_lock<std::mutex> lock(mFrameProcessedMutex);
            mCondVar.wait(lock,
                          [this] { return !mQCarCamState.test(EQCarCamFlag::EFrameProcessed); });
            result = mQCarCamWrapper.stop();
        }

        if (!result) {
            EarlyLogW("QCarCamUnit::recoverQCarCam: camera stop failed");
            break;
        }

        mQCarCamState.reset(EQCarCamFlag::EStateStarted);
        mQCarCamState.set(EQCarCamFlag::EStatePendingRecovering);
        EarlyLogI("QCarCamUnit::recoverQCarCam: camera stopped");

        if (!mErrorDispatcher.doTimedTask(RECOVER_TIME,
                                          std::bind(&QCarCamUnit::recoverCamera, this))) {
            EarlyLogW("QCarCamUnit::recoverQCarCam: error dispatcher already has task");
            break;
        }
        result = true;

    } while (false);

    return result;
}

void QCarCamUnit::recoverCamera()
{
    if (mQCarCamWrapper.start()) {
        EarlyLogI("QCarCamUnit::recoverQCarCam: camera recovered");
        mQCarCamState.reset(EQCarCamFlag::EStatePendingRecovering);
        mQCarCamState.set(EQCarCamFlag::EStateStarted);
    }
    else {
        EarlyLogW("QCarCamUnit::recoverQCarCam: camera start failed");
        mQCarCamSubscriber.processEvent(EQCarCamEvent::EStartFailed);
    }
}

bool QCarCamUnit::getFrame(uint8_t& index)
{
    const auto get_frame_timeout{50ms};

    return mQCarCamWrapper.getFrame(
        index, std::chrono::duration_cast<std::chrono::nanoseconds>(get_frame_timeout));
}

bool QCarCamUnit::subscribeToQCarCamEvents(IQCarCamEventListener& listener)
{
    return mQCarCamSubscriber.addListener(listener);
}

bool QCarCamUnit::unsubscribeFromQCarCamEvents(IQCarCamEventListener& listener)
{
    return mQCarCamSubscriber.removeListener(listener);
}

bool QCarCamUnit::releaseFrame(const uint8_t index) { return mQCarCamWrapper.releaseFrame(index); }

EQCarCamInput QCarCamUnit::cameraTypeToInputType(const ECamType cameraType)
{
    EQCarCamInput input{EQCarCamInput::EUndefinedInput};
    switch (cameraType) {
    case ECamType::ARVC:
        input = EQCarCamInput::EAnalogueInput;
        break;
    case ECamType::DRVC:
    case ECamType::SVC:
    case ECamType::FFC:
        input = EQCarCamInput::EDigitalInput;
        break;
    default:
        break;
    }

    return input;
}

bool QCarCamUnit::isStarted() { return mQCarCamState.test(EQCarCamFlag::EStateStarted); }

bool QCarCamUnit::isInitialized() { return mQCarCamState.test(EQCarCamFlag::EStateInitialized); }

void QCarCamUnit::startFrameProcessing()
{
    std::lock_guard<std::mutex> lock(mFrameProcessedMutex);
    mQCarCamState.set(EQCarCamFlag::EFrameProcessed);
}

void QCarCamUnit::stopFrameProcessing()
{
    std::lock_guard<std::mutex> lock(mFrameProcessedMutex);
    mQCarCamState.reset(EQCarCamFlag::EFrameProcessed);
    mCondVar.notify_one();
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
