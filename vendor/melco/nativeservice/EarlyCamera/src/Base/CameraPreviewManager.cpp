/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraPreviewManager.h"
#include "DRM/DRMConstants.h"
#include "Log/LogConstants.h"
#include <qcarcam_types.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

CameraPreviewManager::CameraPreviewManager(std::weak_ptr<IDRMUnit> displayUnit,
                                           std::weak_ptr<IQCarCamUnit> cameraUnit,
                                           std::weak_ptr<IVideoBufferHolder> videoBufferProvider)
    : mDRMDisplay{displayUnit}
    , mCameraUnit{cameraUnit}
    , mVideoBufferHolder{videoBufferProvider}
    , mPreviewScheduler{mCameraUnit, mDRMDisplay}
    , mIsSignalValid{true}
{
}

void CameraPreviewManager::onInternalEvent(EInternalEvent event)
{
    switch (event) {
    case EInternalEvent::CameraOn:
        startPlayback();
        break;
    case EInternalEvent::CameraOff:
    case EInternalEvent::Terminate:
        stopPlayback();
        break;
    case EInternalEvent::QCarCamSignalLost:
        if (mIsSignalValid) {
            stopCamera();
            showBlueScreen();
            mIsSignalValid = false;
        }
        break;
    case EInternalEvent::QCarCamSignalValid:
        if (!mIsSignalValid) {
            stopCamera();
            provideBuffers();
            startCamera();
            mIsSignalValid = true;
        }
        break;
    case EInternalEvent::QCarCamError:
        recoverPlayback();
        break;
    case EInternalEvent::QCarCamStartFailed:
        showBlueScreen();
        break;
    default:
        break;
    }
}

void CameraPreviewManager::init()
{
    if (auto cameraUnit = mCameraUnit.lock()) {
        cameraUnit->subscribeToQCarCamEvents(mPreviewScheduler);
    }
}

void CameraPreviewManager::deinit()
{
    if (auto cameraUnit = mCameraUnit.lock()) {
        cameraUnit->unsubscribeFromQCarCamEvents(mPreviewScheduler);
    }
}

void CameraPreviewManager::startPlayback()
{
    EarlyLogI("CameraPreviewManager::startPlayback");

    if (auto drmUnit = mDRMDisplay.lock()) {
        drmUnit->startPlayback();

        if (auto cameraUnit = mCameraUnit.lock()) {
            if (cameraUnit->startQCarCam()) {
                EarlyLogI("CameraPreviewManager::startPlayback: Camera start DONE");
            }
        }
    }
}
void CameraPreviewManager::showBlueScreen()
{
    if (auto drmDisplay = mDRMDisplay.lock()) {
        drmDisplay->showBlueScreen();
    }
}

void CameraPreviewManager::provideBuffers()
{
    if (auto videoBuffer = mVideoBufferHolder.lock())
        videoBuffer->provideVideoBuffers();
}

void CameraPreviewManager::recoverPlayback()
{
    if (auto cameraUnit = mCameraUnit.lock())
        cameraUnit->recoverQCarCam();
}

void CameraPreviewManager::stopPlayback()
{
    EarlyLogI("CameraPreviewManager::stopPlayback");

    if (auto cameraUnit = mCameraUnit.lock())
        cameraUnit->stopQCarCam();

    if (auto drmDisplay = mDRMDisplay.lock())
        drmDisplay->stopPlayback();
}

void CameraPreviewManager::startCamera()
{
    if (auto cameraUnit = mCameraUnit.lock()) {
        cameraUnit->startQCarCam();
    }
}

void CameraPreviewManager::stopCamera()
{
    if (auto cameraUnit = mCameraUnit.lock())
        cameraUnit->stopQCarCam();
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
