/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyCamera.h"
#include "ConfigProvider/ECamType.h"
#include "Log/LogConstants.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

EarlyCamera::EarlyCamera()
    : mConfigProvider{std::make_shared<ConfigProvider>()}
    , mQCarCamUnit{std::make_shared<QCarCamUnit>()}
    , mEventProcessorUnit{mQCarCamUnit}
    , mDRMUnit(std::make_shared<DRMUnit>(mEventProcessorUnit.getEventPusher()))
    , mVideoBufferHolder{std::make_shared<VideoBufferHolder>(mDRMUnit,
                                                             mQCarCamUnit,
                                                             mConfigProvider)}
    , mPreviewManager(mDRMUnit, mQCarCamUnit, mVideoBufferHolder)
    , mMessageServerUnit{mEventProcessorUnit.getEventPusher()}
    , mDispatcherStopper{mEventProcessorUnit.getEventDispatcher()}
    , mCameraType{ECamType::NOCAM}
    , isInitiaziled{false}
    , isStarted{false}
{
}

EarlyCamera::~EarlyCamera()
{
    deinit();
    stop();
    EarlyLogI("EarlyCamera::EarlyCamera: destructor");
}

bool EarlyCamera::init(std::string commandLine)
{
    EarlyLogI("EarlyCamera::init");
    isInitiaziled = true;
    bool result{false};

    mConfigProvider->readCmdLine(commandLine);

    mCameraType = mConfigProvider->getCameraType();
    EarlyLogI("EarlyCamera::init: cameraType = %d", static_cast<uint8_t>(mCameraType));

    do {
        if (mCameraType == ECamType::NOCAM) {
            break;
        }

        if (!mDRMUnit->init(mConfigProvider->getCameraResolution())) {
            EarlyLogE("EarlyCamera::init: DRM unit is not initialized");
            break;
        }

        if (!mQCarCamUnit->initQCarCam(mCameraType)) {
            EarlyLogE("EarlyCamera::init: QCarCam unit is not initialized");
            break;
        }

        if (!mVideoBufferHolder->initializeVideoBuffers()) {
            EarlyLogE("EarlyCamera::init: Video buffers are not initialized");
            break;
        }

        mPreviewManager.init();
        mEventProcessorUnit.subscribeInternalEventsListener(mPreviewManager);
        mEventProcessorUnit.subscribeInternalEventsListener(
            mMessageServerUnit.getCameraStatusNotifier());
        mEventProcessorUnit.subscribeInternalEventsListener(mDispatcherStopper);
        mEventProcessorUnit.init();
        result = true;
    } while (false);

    return result;
}

void EarlyCamera::start()
{
    EarlyLogI("EarlyCamera::start");
    isStarted = true;
    mDispatcherStopper.start();
    mMessageServerUnit.start();
    mEventProcessorUnit.start();
}

void EarlyCamera::stop()
{
    if (isStarted) {
        EarlyLogI("EarlyCamera::stop");
        isStarted = false;
        mMessageServerUnit.stop();
        mEventProcessorUnit.stop();
        mDispatcherStopper.stop();
    }
    else {
        EarlyLogI("EarlyCamera::stop: EarlyCamera is not started");
    }
}

void EarlyCamera::deinit()
{
    if (isInitiaziled) {
        isInitiaziled = false;

        EarlyLogI("EarlyCamera::deinit: unsubscribe CameraStatusNotifier");
        mEventProcessorUnit.unsubscribeInternalEventsListener(
            mMessageServerUnit.getCameraStatusNotifier());
        EarlyLogI("EarlyCamera::deinit: unsubscribe PreviewManager");
        mEventProcessorUnit.unsubscribeInternalEventsListener(mPreviewManager);
        EarlyLogI("EarlyCamera::deinit: unsubscribe DispatcherStopper");
        mEventProcessorUnit.unsubscribeInternalEventsListener(mDispatcherStopper);

        EarlyLogI("EarlyCamera::deinit: Deinit PreviewManager");
        mPreviewManager.deinit();

        EarlyLogI("EarlyCamera::deinit: Deinit QCarCam");
        if (mQCarCamUnit->deinitQCarCam()) {
            EarlyLogI("EarlyCamera::deinit: camera closed");
        }
        else {
            EarlyLogI("EarlyCamera::deinit: error QCarCam deinit");
        }

        EarlyLogI("EarlyCamera::deinit: Clear Video buffers");
        mVideoBufferHolder->clearVideoBuffers();

        EarlyLogI("EarlyCamera::deinit: Deinit DRM");
        mDRMUnit->deinit();

        EarlyLogI("EarlyCamera::deinit: Notify earlyCameraFinished");
        mEventProcessorUnit.notifyFinished();

        EarlyLogI("EarlyCamera::deinit: Deinit IEarlyCameraClient");
        mEventProcessorUnit.deinit();
    }
    else {
        EarlyLogI("EarlyCamera::deinit: EarlyCamera is not initialized");
    }
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
