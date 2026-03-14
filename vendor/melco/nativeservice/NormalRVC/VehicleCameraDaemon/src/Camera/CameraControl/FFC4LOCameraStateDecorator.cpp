/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "FFC4LOCameraStateDecorator.h"
#include "Camera/CameraControl/CameraState/CameraState.h"
#include "Camera/CameraControl/IAutoModeEventNotifier.h"
#include "Log/VehicleCameraDaemonLog.h"

#include <utility>

using namespace com::mitsubishielectric::ahu::normalrvc;

FFC4LOCameraStateDecorator::FFC4LOCameraStateDecorator(
    const ECameraTarget targetCamera,
    const CamType cameraType,
    std::unique_ptr<ICameraStateProvider> stateProvider,
    std::weak_ptr<ICameraControl> cameraControl,
    IStateSelector& stateSelector,
    std::weak_ptr<IEventQueuePusher<ECameraEvent>> cameraEventQueue,
    std::weak_ptr<IAutoModeEventNotifier> autoModeNotifier,
    std::weak_ptr<IChatteringEventNotifier> chatteringNotifier)
    : CameraStateDecorator(std::move(stateProvider))
    , mTargetCamera{targetCamera}
    , mCameraType{cameraType}
    , mCameraControl{cameraControl}
    , mStateSelector{stateSelector}
    , mCameraEventQueue{cameraEventQueue}
    , mAutoModeNotifier{autoModeNotifier}
    , mChatteringNotifier{chatteringNotifier}
{
}

void FFC4LOCameraStateDecorator::updateTransfers(ICameraStateBasePtr stateToUpdate,
                                                 CameraControllerState state)
{
    MLOGD(LogFuncId::NRVC,
          LogId::FFC4LOCameraStateDecorator_updateTransfers_add_transfers_for_state,
          static_cast<uint8_t>(state));

    std::map<CameraMode, Transfer> extraEnableTransfers{};
    std::map<CameraMode, Transfer> extraDisableTransfers{};

    bool readyForUpdate{true};

    auto notifyChatteringRejectedAndAutoModeRejected = [chatteringNotifier = mChatteringNotifier,
                                                        autoModeNotifier = mAutoModeNotifier] {
        if (auto notifier = chatteringNotifier.lock()) {
            notifier->onChatteringRejected();
        }
        if (auto notifier = autoModeNotifier.lock()) {
            notifier->onAutoModeRejected();
        }
    };

    switch (state) {
    case CameraControllerState::ACTIVATED:
        extraEnableTransfers = {
            {CameraMode::FFC_VIEW, Transfer{{}, CameraControllerState::ACTIVATED_FFC}}};
        break;

    case CameraControllerState::REVERSE:
        extraEnableTransfers = {
            {CameraMode::FFC_VIEW, Transfer{{}, CameraControllerState::REVERSE_FFC}}};
        break;

    case CameraControllerState::MANUAL:
        extraEnableTransfers = {
            {CameraMode::FFC_VIEW, Transfer{{}, CameraControllerState::MANUAL_FFC}}};
        break;

    case CameraControllerState::CHATTERING:
        extraEnableTransfers = {
            {CameraMode::FFC_VIEW, std::make_pair(notifyChatteringRejectedAndAutoModeRejected,
                                                  CameraControllerState::MANUAL_FFC)}};
        break;

    default:
        MLOGW(LogFuncId::NRVC, LogId::FFC4LOCameraStateDecorator_updateTransfers_no_update_required,
              static_cast<uint8_t>(state));
        readyForUpdate = false;
        break;
    }

    if (readyForUpdate) {
        stateToUpdate->addTransfers(extraEnableTransfers, extraDisableTransfers);
    }
}

ICameraStateBasePtr FFC4LOCameraStateDecorator::createState(CameraControllerState state)
{
    MLOGD(LogFuncId::NRVC, LogId::FFC4LOCameraStateDecorator_createState_state,
          static_cast<uint8_t>(state));

    bool stateValid{true};

    auto startCameraFunc = [cameraControl = mCameraControl]() {
        if (auto camera = cameraControl.lock()) {
            camera->start();
        }
    };

    auto notifyActivatedManuallyAndStartCameraFunc = [eventQueue = mCameraEventQueue,
                                                      startCameraFunc]() {
        if (auto q = eventQueue.lock()) {
            q->putEvent(ECameraEvent::ECameraActivatedManually);
        }
        startCameraFunc();
    };

    auto notifyActivatedAndStartFunc = [eventQueue = mCameraEventQueue, startCameraFunc]() {
        if (auto q = eventQueue.lock()) {
            q->putEvent(ECameraEvent::ECameraActivated);
        }
        startCameraFunc();
    };

    auto stopCameraFunc = [cameraControl = mCameraControl]() {
        if (auto camera = cameraControl.lock()) {
            camera->stop();
        }
    };
    auto closeCameraFunc = [cameraControl = mCameraControl]() {
        if (auto camera = cameraControl.lock()) {
            camera->close();
        }
    };

    auto pauseFrame = [cameraControl = mCameraControl]() {
        if (auto camera = cameraControl.lock()) {
            camera->pauseFrame();
        }
    };

    auto resumeFrame = [cameraControl = mCameraControl]() {
        if (auto camera = cameraControl.lock()) {
            camera->resumeFrame();
        }
    };

    auto forceEventFunc = [cameraControl = mCameraControl](ECameraRequests cameraRequest) {
        if (auto camera = cameraControl.lock()) {
            camera->forceEvent(cameraRequest);
        }
    };

    auto startCameraFuncIfAnalogue = [cameraType = mCameraType, startCameraFunc, forceEventFunc,
                                      resumeFrame]() {
        if (cameraType == CamType::CT_ARVC)
            startCameraFunc();
        else {
            forceEventFunc(ECameraRequests::ECameraForceStartedEvent);
            resumeFrame();
        }
    };

    auto notifyActivatedManuallyAndStartCameraFuncIfAnalogue = [eventQueue = mCameraEventQueue,
                                                                startCameraFuncIfAnalogue]() {
        if (auto q = eventQueue.lock()) {
            q->putEvent(ECameraEvent::ECameraActivatedManually);
        }
        startCameraFuncIfAnalogue();
    };

    auto notifyActivatedAndStartFuncIfAnalogue = [eventQueue = mCameraEventQueue,
                                                  startCameraFuncIfAnalogue]() {
        if (auto q = eventQueue.lock()) {
            q->putEvent(ECameraEvent::ECameraActivated);
        }
        startCameraFuncIfAnalogue();
    };

    auto forceDeactivatedAndStoppedEvents = [cameraControl = mCameraControl]() {
        if (auto camera = cameraControl.lock()) {
            camera->forceEvent(ECameraRequests::ECameraForceDeactivatedAndStoppedEvents);
        }
    };

    auto stopCameraIfAnalogue = [cameraType = mCameraType, stopCameraFunc,
                                 forceDeactivatedAndStoppedEvents, pauseFrame]() {
        if (cameraType == CamType::CT_ARVC)
            stopCameraFunc();
        else {
            forceDeactivatedAndStoppedEvents();
            pauseFrame();
        }
    };

    auto startCameraFuncAndPauseFrame = [cameraType = mCameraType, pauseFrame, startCameraFunc]() {
        bool result{false};
        if (cameraType != CamType::CT_ARVC) {
            startCameraFunc();
            pauseFrame();
            result = true;
        }

        return result;
    };

    auto notifyAutoModeActivated = [autoModeNotifier = mAutoModeNotifier] {
        if (auto notifier = autoModeNotifier.lock()) {
            notifier->onAutoModeActivated();
        }
    };

    auto notifyAutoModeRejected = [autoModeNotifier = mAutoModeNotifier] {
        if (auto notifier = autoModeNotifier.lock()) {
            notifier->onAutoModeRejected();
        }
    };

    auto notifyAutoModeCompleted = [autoModeNotifier = mAutoModeNotifier] {
        if (auto notifier = autoModeNotifier.lock()) {
            notifier->onAutoModeCompleted();
        }
    };

    auto notifyChatteringRejected = [chatteringNotifier = mChatteringNotifier]() {
        if (auto notifier = chatteringNotifier.lock()) {
            notifier->onChatteringRejected();
        }
    };

    auto notifyAutoModeActivatedAndNotifyActivatedAndStartCamera = [notifyAutoModeActivated,
                                                                    notifyActivatedAndStartFunc] {
        notifyAutoModeActivated();
        notifyActivatedAndStartFunc();
    };

    auto notifyChatteringRejectedAndNotifyAutoModeRejected = [notifyChatteringRejected,
                                                              notifyAutoModeRejected] {
        notifyChatteringRejected();
        notifyAutoModeRejected();
    };

    auto notifyAutoModeCompletedAndStopCamera = [notifyAutoModeCompleted, stopCameraFunc] {
        notifyAutoModeCompleted();
        stopCameraFunc();
    };

    auto notifyAutoModeCompletedAndCloseCamera = [notifyAutoModeCompleted, closeCameraFunc] {
        notifyAutoModeCompleted();
        closeCameraFunc();
    };

    std::map<CameraMode, Transfer> enableTransfers;
    std::map<CameraMode, Transfer> disableTransfers;

    switch (state) {
    case CameraControllerState::ACTIVATED_FFC:
        enableTransfers = {
            {CameraMode::MANUAL, std::make_pair(notifyActivatedManuallyAndStartCameraFunc,
                                                CameraControllerState::MANUAL_FFC)},
            {CameraMode::REVERSE,
             std::make_pair(notifyAutoModeActivatedAndNotifyActivatedAndStartCamera,
                            CameraControllerState::REVERSE_FFC)},
            {CameraMode::SUSPEND, std::make_pair(startCameraFuncAndPauseFrame,
                                                 CameraControllerState::SUSPEND_PENDING_MODE)},
            {CameraMode::DIAG, std::make_pair(startCameraFunc, CameraControllerState::DIAG)},
            {CameraMode::ENG, std::make_pair(startCameraFunc, CameraControllerState::ENG)},
            {CameraMode::BED_EXT, Transfer{{}, CameraControllerState::BEDEXT}},
        };

        disableTransfers = {
            {CameraMode::CAM_IGN, Transfer{{}, CameraControllerState::PENDING_CI}},
            {CameraMode::BED_EXT, Transfer{{}, state}},
            {CameraMode::REVERSE, Transfer{{}, state}},
            {CameraMode::CAM_SYS,
             std::make_pair(closeCameraFunc, CameraControllerState::PENDING_CAMSYS)},
            {CameraMode::FFC_VIEW, Transfer{{}, CameraControllerState::ACTIVATED}},
        };
        break;

    case CameraControllerState::REVERSE_FFC:
        enableTransfers = {
            {CameraMode::CHATTERING, Transfer{notifyChatteringRejectedAndNotifyAutoModeRejected,
                                              CameraControllerState::MANUAL_FFC}},
            {CameraMode::SUSPEND,
             Transfer{stopCameraIfAnalogue, CameraControllerState::SUSPEND_REVERSE_FFC}},
            {CameraMode::MANUAL, Transfer{{}, state}},
        };

        disableTransfers = {
            {CameraMode::REVERSE,
             Transfer{notifyAutoModeRejected, CameraControllerState::MANUAL_FFC}},
            {CameraMode::SHIFT,
             Transfer{notifyAutoModeRejected, CameraControllerState::MANUAL_FFC}},
            {CameraMode::CAM_IGN,
             Transfer{notifyAutoModeCompletedAndStopCamera, CameraControllerState::REV_PENDING_CI}},
            {CameraMode::CAM_SYS, Transfer{notifyAutoModeCompletedAndCloseCamera,
                                           CameraControllerState::REV_PENDING_CAMSYS}},
            {CameraMode::FFC_VIEW, Transfer{{}, CameraControllerState::REVERSE}},
        };
        break;

    case CameraControllerState::SUSPEND_REVERSE_FFC:
        enableTransfers = {
            {CameraMode::CHATTERING,
             Transfer{notifyAutoModeRejected, CameraControllerState::SUSPEND_MANUAL_FFC}},
            {CameraMode::CAM_IGN, Transfer{{}, state}},
            {CameraMode::CAM_SYS, Transfer{{}, state}},
            {CameraMode::MANUAL, Transfer{{}, state}},
            {CameraMode::REVERSE, Transfer{{}, state}},
            {CameraMode::SUSPEND, Transfer{{}, state}}};

        disableTransfers = {
            {CameraMode::REVERSE,
             Transfer{notifyAutoModeRejected, CameraControllerState::SUSPEND_MANUAL_FFC}},
            {CameraMode::SUSPEND, std::make_pair(notifyActivatedAndStartFuncIfAnalogue,
                                                 CameraControllerState::REVERSE_FFC)},
            {CameraMode::CAM_IGN, std::make_pair(notifyAutoModeCompletedAndStopCamera,
                                                 CameraControllerState::REV_PENDING_CI)},
            {CameraMode::CAM_SYS, std::make_pair(notifyAutoModeCompletedAndCloseCamera,
                                                 CameraControllerState::REV_PENDING_CAMSYS)},
            {CameraMode::FFC_VIEW, Transfer{{}, CameraControllerState::SUSPEND_REVERSE}},
        };
        break;

    case CameraControllerState::MANUAL_FFC:
        enableTransfers = {
            {CameraMode::REVERSE,
             Transfer{notifyAutoModeActivated, CameraControllerState::REVERSE_FFC}},
            {CameraMode::SUSPEND,
             Transfer{stopCameraIfAnalogue, CameraControllerState::SUSPEND_MANUAL_FFC}},
            {CameraMode::MANUAL, Transfer{{}, state}},

        };

        disableTransfers = {
            {CameraMode::MANUAL, Transfer{stopCameraFunc, CameraControllerState::ACTIVATED}},
            {CameraMode::CAM_IGN, Transfer{stopCameraFunc, CameraControllerState::PENDING_CI}},
            {CameraMode::CAM_SYS, Transfer{closeCameraFunc, CameraControllerState::PENDING_CAMSYS}},
            {CameraMode::FFC_VIEW, Transfer{{}, CameraControllerState::MANUAL}},
        };
        break;

    case CameraControllerState::SUSPEND_MANUAL_FFC:
        enableTransfers = {
            {CameraMode::REVERSE,
             Transfer{notifyAutoModeActivated, CameraControllerState::SUSPEND_REVERSE_FFC}},
            {CameraMode::SUSPEND, Transfer{{}, state}},
            {CameraMode::CAM_IGN, Transfer{{}, state}},
            {CameraMode::MANUAL, Transfer{{}, state}},
            {CameraMode::CAM_SYS, Transfer{{}, state}}};

        disableTransfers = {
            {CameraMode::MANUAL, std::make_pair(stopCameraFunc, CameraControllerState::ACTIVATED)},
            {CameraMode::SHIFT, std::make_pair(stopCameraFunc, CameraControllerState::ACTIVATED)},
            {CameraMode::SUSPEND,
             std::make_pair(notifyActivatedManuallyAndStartCameraFuncIfAnalogue,
                            CameraControllerState::MANUAL_FFC)},
            {CameraMode::CAM_IGN,
             std::make_pair(stopCameraFunc, CameraControllerState::PENDING_CI)},
            {CameraMode::CAM_SYS,
             std::make_pair(closeCameraFunc, CameraControllerState::PENDING_CAMSYS)},
            {CameraMode::FFC_VIEW, Transfer{{}, CameraControllerState::SUSPEND_MANUAL}},
        };

        break;

    default:
        MLOGW(LogFuncId::NRVC, LogId::FFC4LOCameraStateDecorator_createState_cant_create,
              static_cast<uint8_t>(state));
        stateValid = false;
        break;
    }

    ICameraStateBasePtr newState;

    if (stateValid) {
        newState = std::make_shared<CameraState>(mTargetCamera, state, mStateSelector,
                                                 enableTransfers, disableTransfers);
    }

    return newState;
}
