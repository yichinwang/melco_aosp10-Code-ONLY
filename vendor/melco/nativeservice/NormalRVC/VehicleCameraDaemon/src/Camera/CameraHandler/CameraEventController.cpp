/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraEventController.h"
#include "Log/VehicleCameraDaemonLog.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

CameraEventController::CameraEventController(
    const ECameraTarget targetCamera,
    std::shared_ptr<IEventQueuePusher<ECameraEvent>> cameraEventPusher,
    ICameraEventChangedListener& cameraEventChangedListener,
    std::weak_ptr<ICameraHandler> handler,
    ICameraErrorHandler& errorHandler)
    : mTargetCamera{targetCamera}
    , mCameraEventPusher{cameraEventPusher}
    , mCameraEventChangedListener{cameraEventChangedListener}
    , mCameraHandler{handler}
    , mErrorHandler{errorHandler}
    , mCameraState{0}
    , mCameraImageShown{false}
{
}

void CameraEventController::open()
{
    if (auto cameraHandler = mCameraHandler.lock()) {
        if (cameraHandler->open()) {
            generateEvent(ECameraEvent::ECameraOpened);
            mCameraState.set(ECameraStateFlag::EStateInitialBit);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CameraEventController_open_CameraHandlerIsNull,
              static_cast<int8_t>(mTargetCamera));
    }
}

void CameraEventController::close()
{
    if (auto cameraHandler = mCameraHandler.lock()) {
        if (mCameraState.test(ECameraStateFlag::EStateStartedBit) ||
            mCameraState.test(ECameraStateFlag::EStateUnavailableBit)) {
            stop();
        }

        if (cameraHandler->close()) {
            generateEvent(ECameraEvent::ECameraClosed);
            mCameraState.reset(ECameraStateFlag::EStateInitialBit);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CameraEventController_close_CameraHandlerIsNull,
              static_cast<int8_t>(mTargetCamera));
    }
}

void CameraEventController::suspend()
{
    if (auto cameraHandler = mCameraHandler.lock()) {
        if (cameraHandler->start()) {
            mCameraState.set(ECameraStateFlag::EStateStartedBit);
            mCameraState.reset(ECameraStateFlag::EStateUnavailableBit);
        }
        else {
            mCameraState.set(ECameraStateFlag::EStateUnavailableBit);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CameraEventController_suspend_CameraHandlerIsNull,
              static_cast<int8_t>(mTargetCamera));
    }
}

void CameraEventController::start()
{
    if (auto cameraHandler = mCameraHandler.lock()) {
        if (!mCameraState.test(ECameraStateFlag::EStateInitialBit)) {
            open();
        }

        if (cameraHandler->start()) {
            mErrorHandler.startMonitoring();
            generateEvent(ECameraEvent::ECameraStarted);
            mCameraState.set(ECameraStateFlag::EStateStartedBit);
            mCameraState.reset(ECameraStateFlag::EStateUnavailableBit);
        }
        else {
            generateEvent(ECameraEvent::ECameraUnavailable);
            mCameraState.set(ECameraStateFlag::EStateUnavailableBit);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CameraEventController_start_CameraHandlerIsNull,
              static_cast<int8_t>(mTargetCamera));
    }
}

void CameraEventController::stop()
{
    if (auto cameraHandler = mCameraHandler.lock()) {
        if (mCameraState.test(ECameraStateFlag::EStateStartedBit)) {
            if (isValidSubCameraValue(mTargetCamera) &&
                !mCameraState.test(ECameraStateFlag::EStateActivatedBit)) {
                MLOGD(LogFuncId::NRVC, LogId::CameraEventController_stop_filteroutCameraEvents,
                      static_cast<int8_t>(mTargetCamera));
            }
            else {
                generateEvent(ECameraEvent::ECameraDeactivated);
            }

            if (cameraHandler->stop()) {
                mErrorHandler.stopMonitoring();
                if (isValidSubCameraValue(mTargetCamera) &&
                    !mCameraState.test(ECameraStateFlag::EStateActivatedBit)) {
                    MLOGD(LogFuncId::NRVC, LogId::CameraEventController_stop_filteroutCameraEvents,
                          static_cast<int8_t>(mTargetCamera));
                }
                else {
                    if (mCameraImageShown) {
                        generateEvent(ECameraEvent::ECameraImageHidden);
                    }

                    generateEvent(ECameraEvent::ECameraStopped);
                }
            }
            else if (mCameraState.test(ECameraStateFlag::EStateMaintenanceBit)) {
                if (isValidSubCameraValue(mTargetCamera) &&
                    !mCameraState.test(ECameraStateFlag::EStateActivatedBit)) {
                    MLOGD(LogFuncId::NRVC, LogId::CameraEventController_stop_filteroutCameraEvents,
                          static_cast<int8_t>(mTargetCamera));
                }
                else {
                    generateEvent(ECameraEvent::ECameraDeactivated);
                    generateEvent(ECameraEvent::ECameraImageHidden);
                    generateEvent(ECameraEvent::ECameraStopped);
                }
            }
        }
        else if (mCameraState.test(ECameraStateFlag::EStateUnavailableBit)) {
            generateEvent(ECameraEvent::ECameraDeactivated);
            // without stopped event camera is not hidden if Unavailable comes on start
            generateEvent(ECameraEvent::ECameraStopped);
        }

        mCameraState.reset();
        mCameraImageShown = false;
        mCameraState.set(ECameraStateFlag::EStateInitialBit);
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CameraEventController_stop_CameraHandlerIsNull,
              static_cast<int8_t>(mTargetCamera));
    }
}

// TODO: Once single queue is implemented, remove this part
void CameraEventController::forceEvent(ECameraEvent event)
{
    // track camera activated/deactivated
    if (event == ECameraEvent::ECameraActivated ||
        event == ECameraEvent::ECameraActivatedManually ||
        event == ECameraEvent::ECameraActivatedEngMode)
        mCameraState.set(ECameraStateFlag::EStateActivatedBit);

    if (event == ECameraEvent::ECameraDeactivated)
        mCameraState.reset(ECameraStateFlag::EStateActivatedBit);

    generateEvent(event);
}

void CameraEventController::forceEventInternal(ECameraEvent event)
{
    // track camera activated/deactivated
    if (event == ECameraEvent::ECameraActivated ||
        event == ECameraEvent::ECameraActivatedManually ||
        event == ECameraEvent::ECameraActivatedEngMode)
        mCameraState.set(ECameraStateFlag::EStateActivatedBit);

    if (event == ECameraEvent::ECameraDeactivated)
        mCameraState.reset(ECameraStateFlag::EStateActivatedBit);

    putEvent(event);
}

void CameraEventController::pauseFrame(bool status)
{
    if (auto cameraHandler = mCameraHandler.lock()) {
        cameraHandler->pauseFrame(status);
        if (status == true) {
            mCameraImageShown = false;
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CameraEventController_pauseFrame_CameraHandlerIsNull,
              static_cast<int8_t>(mTargetCamera));
    }
}

// performed in FrameRateManager thread
void CameraEventController::processFrame()
{
    if (auto cameraHandler = mCameraHandler.lock()) {
        // betwean processFrame and mCameraImageShown ckeck pauseFrame may come
        if (cameraHandler->processFrame() && !cameraHandler->isFramePaused()) {
            if (!mCameraImageShown) {
                generateEvent(ECameraEvent::ECameraImageShown);
                mCameraImageShown = true;
            }
        }
        else {
            mCameraImageShown = false;
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CameraEventController_processFrame_CameraHandlerIsNull,
              static_cast<int8_t>(mTargetCamera));
    }
}

void CameraEventController::startStopMaintenance()
{
    if (auto cameraHandler = mCameraHandler.lock()) {
        MLOGD(LogFuncId::NRVC, CameraEventController_startStopMaintenance,
              cameraHandler->isOpened(), cameraHandler->isStarted(),
              static_cast<int8_t>(mTargetCamera));
        do {
            if (!cameraHandler->isOpened()) {
                open();
                if (!cameraHandler->isOpened()) {
                    MLOGW(LogFuncId::NRVC,
                          LogId::CameraEventController_startStopMaintenance_CameraOpenFailed,
                          static_cast<int8_t>(mTargetCamera));
                    break;
                }
            }

            if (!cameraHandler->isStarted()) {
                cameraHandler->start();
                if (cameraHandler->isStarted()) {
                    cameraHandler->stop();
                }
                else {
                    MLOGW(LogFuncId::NRVC,
                          LogId::CameraEventController_startStopMaintenance_CameraStartFailed,
                          static_cast<int8_t>(mTargetCamera));
                    break;
                }
            }
        } while (false);
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::CameraEventController_startStopMaintenance_CameraHandlerIsNull,
              static_cast<int8_t>(mTargetCamera));
    }
}

void CameraEventController::stopStartMaintenance()
{
    bool result{false};

    if (auto cameraHandler = mCameraHandler.lock()) {
        MLOGD(LogFuncId::NRVC, CameraEventController_stopStartMaintenance,
              cameraHandler->isOpened(), cameraHandler->isStarted(),
              static_cast<int8_t>(mTargetCamera));
        do {
            if (!cameraHandler->isOpened()) {
                open();
                if (!cameraHandler->isOpened()) {
                    MLOGW(LogFuncId::NRVC,
                          CameraEventController_stopStartMaintenance_CameraIsNotOpened,
                          static_cast<int8_t>(mTargetCamera));
                    break;
                }

                cameraHandler->start();
                if (!cameraHandler->isStarted()) {
                    MLOGW(LogFuncId::NRVC,
                          CameraEventController_stopStartMaintenance_CameraIsNotStarted,
                          static_cast<int8_t>(mTargetCamera));
                    break;
                }
            }
            else if (!cameraHandler->isStarted()) {
                cameraHandler->start();
                if (!cameraHandler->isStarted()) {
                    MLOGW(LogFuncId::NRVC,
                          CameraEventController_stopStartMaintenance_CameraIsNotStarted,
                          static_cast<int8_t>(mTargetCamera));
                    break;
                }
            }
            else {
                cameraHandler->stop();
                if (cameraHandler->isStarted()) {
                    MLOGW(LogFuncId::NRVC,
                          CameraEventController_stopStartMaintenance_CameraIsNotStopped,
                          static_cast<int8_t>(mTargetCamera));
                    break;
                }

                cameraHandler->start();
                if (!cameraHandler->isStarted()) {
                    MLOGW(LogFuncId::NRVC,
                          CameraEventController_stopStartMaintenance_CameraIsNotStarted,
                          static_cast<int8_t>(mTargetCamera));
                    break;
                }
            }
            result = true;
        } while (false);
        if (result) {
            generateEvent(ECameraEvent::ECameraStopStartMaintenanceIsSuccessful);
        }
        else {
            generateEvent(ECameraEvent::ECameraStopStartMaintenanceIsUnsuccessful);
        }
    }
    else {
        MLOGD(LogFuncId::NRVC,
              LogId::CameraEventController_stopStartMaintenance_CameraHandlerIsNull,
              static_cast<int8_t>(mTargetCamera));
    }
}

void CameraEventController::startMaintenance()
{
    if (auto cameraHandler = mCameraHandler.lock()) {
        if (mCameraState.test(ECameraStateFlag::EStateStartedBit) && cameraHandler->start()) {
            mCameraState.reset(ECameraStateFlag::EStateMaintenanceBit);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CameraEventController_startMaintenance_CameraHandlerIsNull,
              static_cast<int8_t>(mTargetCamera));
    }
}

void CameraEventController::stopMaintenance()
{
    if (auto cameraHandler = mCameraHandler.lock()) {
        if (mCameraState.test(ECameraStateFlag::EStateStartedBit) && cameraHandler->stop()) {
            mCameraState.set(ECameraStateFlag::EStateMaintenanceBit);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CameraEventController_stopMaintenance_CameraHandlerIsNull,
              static_cast<int8_t>(mTargetCamera));
    }
}

void CameraEventController::generateEvent(ECameraEvent event)
{
    putEvent(event);

    mCameraEventChangedListener.onCameraEvent(event);
}

void CameraEventController::putEvent(ECameraEvent event)
{
    if (mCameraEventPusher != nullptr) {
        MLOGD(LogFuncId::NRVC, LogId::CameraEventController_putEvent_send_camera_event,
              static_cast<int32_t>(event), static_cast<int8_t>(mTargetCamera));
        mCameraEventPusher->putEvent(event);
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CameraEventController_putEvent_EventPusherIsNull,
              static_cast<int8_t>(mTargetCamera));
    }
}
