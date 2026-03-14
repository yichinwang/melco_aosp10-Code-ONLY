/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Camera/CameraControl/GeneralCameraStateProvider.h"
#include "Camera/CameraControl/CameraState/CameraControllerState.h"
#include "Camera/CameraControl/CameraState/CameraState.h"
#include "Camera/CameraControl/IAutoModeEventNotifier.h"
#include "Log/VehicleCameraDaemonLog.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

GeneralCameraStateProvider::GeneralCameraStateProvider(
    const ECameraTarget cameraTarget,
    const CamType cameraType,
    std::weak_ptr<ICameraControl> cameraControl,
    IStateSelector& stateSelector,
    std::weak_ptr<IEventQueuePusher<ECameraEvent>> cameraEventQueue,
    std::weak_ptr<IAutoModeEventNotifier> autoModeNotifier,
    std::weak_ptr<IChatteringEventNotifier> chatteringNotifier)
    : mTargetCamera{cameraTarget}
    , mCameraType{cameraType}
    , mCameraControl{cameraControl}
    , mStateSelector{stateSelector}
    , mCameraEventQueue{cameraEventQueue}
    , mAutoModeNotifier{autoModeNotifier}
    , mChatteringNotifier{chatteringNotifier}
{
}

ICameraStateBasePtr GeneralCameraStateProvider::provideState(CameraControllerState state)
{
    auto activateCameraFunc = [cameraControl = mCameraControl]() {
        if (auto camera = cameraControl.lock()) {
            camera->activate();
        }
    };
    auto startCameraFunc = [cameraControl = mCameraControl]() {
        if (auto camera = cameraControl.lock()) {
            camera->start();
        }
    };

    auto suspendCamera = [cameraControl = mCameraControl]() {
        if (auto camera = cameraControl.lock()) {
            camera->suspend();
        }
    };
    auto forceEventFunc = [cameraControl = mCameraControl](ECameraRequests cameraRequest) {
        if (auto camera = cameraControl.lock()) {
            camera->forceEvent(cameraRequest);
        }
    };
    auto stopCameraFunc = [cameraControl = mCameraControl]() {
        if (auto camera = cameraControl.lock()) {
            camera->stop();
        }
    };

    auto notifyNoTargetAndStopCameraFunc = [cameraControl = mCameraControl]() {
        if (auto camera = cameraControl.lock()) {
            camera->forceEvent(ECameraRequests::ECameraNoTarget);
            camera->stop();
        }
    };

    auto closeCameraFunc = [cameraControl = mCameraControl]() {
        if (auto camera = cameraControl.lock()) {
            camera->close();
        }
    };

    auto notifyNoTargetAndCloseCameraFunc = [cameraControl = mCameraControl]() {
        if (auto camera = cameraControl.lock()) {
            camera->forceEvent(ECameraRequests::ECameraNoTarget);
            camera->close();
        }
    };

    auto closeCameraFuncAndNotifyCameraClosed = [eventQueue = mCameraEventQueue,
                                                 closeCameraFunc]() {
        closeCameraFunc();
        if (auto q = eventQueue.lock()) {
            q->putEvent(ECameraEvent::ECameraClosed);
        }
    };
    auto activateEventFunc = [forceEventFunc]() {
        forceEventFunc(ECameraRequests::ECameraActivated);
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

    auto stopCameraFuncIfNotAnalog = [cameraType = mCameraType, forceEventFunc, stopCameraFunc]() {
        if (cameraType == CamType::CT_ARVC) {
            forceEventFunc(ECameraRequests::ECameraForceDeactivatedAndStoppedEvents);
        }
        else {
            stopCameraFunc();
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

    auto suspendCameraFunc = [cameraType = mCameraType, pauseFrame, suspendCamera]() {
        bool result{false};
        if (cameraType != CamType::CT_ARVC) {
            suspendCamera();
            pauseFrame();
            result = true;
        }

        return result;
    };

    auto notifyUpdateCameraAndStartFunc = [activateCameraFunc, startCameraFunc, forceEventFunc]() {
        activateCameraFunc();
        forceEventFunc(ECameraRequests::ECameraUpdate);
        forceEventFunc(ECameraRequests::ECameraActivated);
        startCameraFunc();
    };

    auto notifyActivatedAndStartFunc = [activateEventFunc, startCameraFunc]() {
        activateEventFunc();
        startCameraFunc();
    };

    auto notifyActivatedAndStartFuncIfAnalogue = [activateEventFunc, startCameraFuncIfAnalogue]() {
        activateEventFunc();
        startCameraFuncIfAnalogue();
    };

    auto notifyBedExtender = [eventQueue = mCameraEventQueue]() {
        if (auto q = eventQueue.lock()) {
            q->putEvent(ECameraEvent::ECameraBedExtenderAvailable);
        }
    };
    auto stopAndNotifyBedExt = [eventQueue = mCameraEventQueue, stopCameraFunc]() {
        stopCameraFunc();
        if (auto q = eventQueue.lock()) {
            q->putEvent(ECameraEvent::ECameraBedExtenderAvailable);
        }
    };
    auto notifyCameraStopped = [eventQueue = mCameraEventQueue]() {
        if (auto q = eventQueue.lock()) {
            q->putEvent(ECameraEvent::ECameraStopped);
        }
    };
    auto closeAndNotifyCameraStopped = [eventQueue = mCameraEventQueue, closeCameraFunc]() {
        closeCameraFunc();
        if (auto q = eventQueue.lock()) {
            q->putEvent(ECameraEvent::ECameraStopped);
        }
    };
    auto notifyCameraStoppedAndStartCameraFunc = [notifyActivatedAndStartFunc,
                                                  eventQueue = mCameraEventQueue]() {
        if (auto q = eventQueue.lock()) {
            q->putEvent(ECameraEvent::ECameraStopped);
        }
        notifyActivatedAndStartFunc();
    };

    auto notifyActivatedManuallyAndStartCameraFunc = [forceEventFunc, startCameraFunc]() {
        forceEventFunc(ECameraRequests::ECameraActivatedManually);
        startCameraFunc();
    };

    auto notifyActivatedManuallyAndStartCameraFuncIfAnalogue = [forceEventFunc,
                                                                startCameraFuncIfAnalogue]() {
        forceEventFunc(ECameraRequests::ECameraActivatedManually);
        startCameraFuncIfAnalogue();
    };

    auto notifyChatteringActivated = [chatteringNotifier = mChatteringNotifier] {
        if (auto notifier = chatteringNotifier.lock())
            notifier->onChatteringActivated();
    };

    auto notifyChatteringRejected = [chatteringNotifier = mChatteringNotifier] {
        if (auto notifier = chatteringNotifier.lock())
            notifier->onChatteringRejected();
    };

    auto notifyChatteringCompleted = [chatteringNotifier = mChatteringNotifier] {
        if (auto notifier = chatteringNotifier.lock())
            notifier->onChatteringCompleted();
    };

    auto stopCameraIfAnalogue = [cameraType = mCameraType, stopCameraFunc, forceEventFunc,
                                 pauseFrame]() {
        if (cameraType == CamType::CT_ARVC)
            stopCameraFunc();
        else {
            pauseFrame();
            forceEventFunc(ECameraRequests::ECameraForceDeactivatedAndStoppedEvents);
        }
    };

    auto notifyAutoModeActivated = [autoModeNotifier = mAutoModeNotifier] {
        if (auto notifier = autoModeNotifier.lock()) {
            notifier->onAutoModeActivated();
        }
    };

    auto notifyAutoModeCompleted = [autoModeNotifier = mAutoModeNotifier] {
        if (auto notifier = autoModeNotifier.lock()) {
            notifier->onAutoModeCompleted();
        }
    };

    auto notifyAutoModeActivatedAndNotifyActivatedAndStartCamera = [notifyAutoModeActivated,
                                                                    notifyActivatedAndStartFunc] {
        notifyAutoModeActivated();
        notifyActivatedAndStartFunc();
    };

    auto notifyAutoModeActivatedAndNotifyUpdateCameraAndStartCamera =
        [notifyAutoModeActivated, notifyUpdateCameraAndStartFunc] {
            notifyAutoModeActivated();
            notifyUpdateCameraAndStartFunc();
        };

    auto notifyAutoModeCompletedAndStopCamera = [notifyAutoModeCompleted, stopCameraFunc] {
        notifyAutoModeCompleted();
        stopCameraFunc();
    };

    auto notifyAutoModeCompletedAndNotifyNoTargetAndStopCamera = [notifyAutoModeCompleted,
                                                                  notifyNoTargetAndStopCameraFunc] {
        notifyAutoModeCompleted();
        notifyNoTargetAndStopCameraFunc();
    };

    auto notifyAutoModeCompletedAndNotifyNoTargetAndCloseCamera =
        [notifyAutoModeCompleted, notifyNoTargetAndCloseCameraFunc] {
            notifyAutoModeCompleted();
            notifyNoTargetAndCloseCameraFunc();
        };

    auto notifyAutoModeCompletedAndStopCameraIfNotAnalog = [notifyAutoModeCompleted,
                                                            stopCameraFuncIfNotAnalog] {
        notifyAutoModeCompleted();
        stopCameraFuncIfNotAnalog();
    };

    auto notifyAutoModeCompletedAndCloseCamera = [notifyAutoModeCompleted, closeCameraFunc] {
        notifyAutoModeCompleted();
        closeCameraFunc();
    };

    auto notifyAutoModeActivatedAndActivateEvent = [notifyAutoModeActivated, activateEventFunc] {
        notifyAutoModeActivated();
        activateEventFunc();
    };

    auto notifyChatteringRejectedAndNotifyAutoModeActivatedAndActivateEvent =
        [notifyChatteringRejected, notifyAutoModeActivated, activateEventFunc] {
            notifyChatteringRejected();
            notifyAutoModeActivated();
            activateEventFunc();
        };

    auto notifyChatteringCompletedAndStopCamera = [notifyChatteringCompleted, stopCameraFunc] {
        notifyChatteringCompleted();
        stopCameraFunc();
    };

    auto notifyChatteringCompletedAndCloseCamera = [notifyChatteringCompleted, closeCameraFunc] {
        notifyChatteringCompleted();
        closeCameraFunc();
    };

    auto notifyChatteringCompletedAndStopCameraIfNotAnalog = [notifyChatteringCompleted,
                                                              stopCameraFuncIfNotAnalog] {
        notifyChatteringCompleted();
        stopCameraFuncIfNotAnalog();
    };

    auto StopAndTransferToActivated =
        std::make_pair(stopCameraFunc, CameraControllerState::ACTIVATED);
    auto StopAndTransferToPending_CI =
        std::make_pair(stopCameraFunc, CameraControllerState::PENDING_CI);
    auto CloseAndTransferToPending_CAMSYS =
        std::make_pair(closeCameraFunc, CameraControllerState::PENDING_CAMSYS);
    auto TransferToRevBedExt = std::make_pair(notifyBedExtender, CameraControllerState::REV_BEDEXT);

    std::map<CameraMode, Transfer> enableTransfers;
    std::map<CameraMode, Transfer> disableTransfers;
    bool stateValid{true};

    switch (state) {
    case CameraControllerState::INITIAL:
        enableTransfers = {
            {CameraMode::CAM_SYS,
             std::make_pair(activateCameraFunc, CameraControllerState::PENDING_CI)},
            {CameraMode::CAM_IGN, Transfer{{}, CameraControllerState::PENDING_CAMSYS}},
            {CameraMode::REVERSE, Transfer{{}, CameraControllerState::REV_PENDING_CI_CAMSYS}},
            {CameraMode::BED_EXT, Transfer{{}, CameraControllerState::BEDEXT_INITIAL}}};

        disableTransfers = {{CameraMode::CAM_SYS, Transfer{{}, state}},
                            {CameraMode::DIAG, Transfer{{}, state}},
                            {CameraMode::ENG, Transfer{{}, state}},
                            {CameraMode::REVERSE, Transfer{{}, state}},
                            {CameraMode::MANUAL, Transfer{{}, state}},
                            {CameraMode::SHIFT, Transfer{{}, state}},
                            {CameraMode::CHATTERING, Transfer{{}, state}},
                            {CameraMode::BED_EXT, Transfer{{}, state}},
                            {CameraMode::CAM_IGN, Transfer{{}, state}}};
        break;

    case CameraControllerState::REV_PENDING_CI_CAMSYS:
        enableTransfers = {
            {CameraMode::CAM_IGN, Transfer{{}, CameraControllerState::REV_PENDING_CAMSYS}},
            {CameraMode::CAM_SYS,
             std::make_pair(activateCameraFunc, CameraControllerState::REV_PENDING_CI)},
            {CameraMode::REVERSE, Transfer{{}, state}},
            {CameraMode::BED_EXT,
             Transfer{{}, CameraControllerState::REV_BEDEXT_PENDING_CI_CAMSYS}}};

        disableTransfers = {{CameraMode::REVERSE, Transfer{{}, CameraControllerState::INITIAL}}};
        break;

    case CameraControllerState::PENDING_CAMSYS:
        enableTransfers = {
            {CameraMode::CAM_IGN, Transfer{{}, state}},
            {CameraMode::CAM_SYS,
             std::make_pair(activateCameraFunc, CameraControllerState::ACTIVATED)},
            {CameraMode::REVERSE, Transfer{{}, CameraControllerState::REV_PENDING_CAMSYS}},
            {CameraMode::BED_EXT, Transfer{{}, CameraControllerState::BEDEXT_PENDING_CAMSYS}}};

        disableTransfers = {{CameraMode::CAM_IGN, Transfer{{}, CameraControllerState::INITIAL}}};
        break;

    case CameraControllerState::PENDING_CI:
        enableTransfers = {
            {CameraMode::CAM_SYS, Transfer{{}, state}},
            {CameraMode::REVERSE, Transfer{{}, CameraControllerState::REV_PENDING_CI}},
            {CameraMode::CAM_IGN, Transfer{{}, CameraControllerState::ACTIVATED}},
            {CameraMode::BED_EXT, Transfer{{}, CameraControllerState::BEDEXT_PENDING_CI}}};

        disableTransfers = {
            {CameraMode::CAM_SYS,
             std::make_pair(closeCameraFuncAndNotifyCameraClosed, CameraControllerState::INITIAL)}};
        break;

    case CameraControllerState::ACTIVATED:
        enableTransfers = {
            {CameraMode::MANUAL, std::make_pair(notifyActivatedManuallyAndStartCameraFunc,
                                                CameraControllerState::MANUAL)},
            {CameraMode::REVERSE,
             std::make_pair(notifyAutoModeActivatedAndNotifyActivatedAndStartCamera,
                            CameraControllerState::REVERSE)},
            {CameraMode::SUSPEND,
             std::make_pair(suspendCameraFunc, CameraControllerState::SUSPEND_PENDING_MODE)},
            {CameraMode::DIAG, std::make_pair(startCameraFunc, CameraControllerState::DIAG)},
            {CameraMode::ENG, std::make_pair(startCameraFunc, CameraControllerState::ENG)},
            {CameraMode::CAM_IGN, Transfer{{}, state}},
            {CameraMode::CAM_SYS, Transfer{{}, state}},
            {CameraMode::BED_EXT, Transfer{{}, CameraControllerState::BEDEXT}}};

        disableTransfers = {
            {CameraMode::CAM_IGN, Transfer{{}, CameraControllerState::PENDING_CI}},
            {CameraMode::BED_EXT, Transfer{{}, state}},
            {CameraMode::REVERSE, Transfer{{}, state}},
            {CameraMode::CAM_SYS,
             std::make_pair(closeCameraFunc, CameraControllerState::PENDING_CAMSYS)}};
        break;

    case CameraControllerState::SUSPEND_PENDING_MODE:
        enableTransfers = {
            {CameraMode::CAM_IGN, Transfer{{}, state}},
            {CameraMode::CAM_SYS, Transfer{{}, state}},
            {CameraMode::MANUAL, Transfer{{}, CameraControllerState::SUSPEND_MANUAL}},
            {CameraMode::REVERSE,
             Transfer{notifyAutoModeActivated, CameraControllerState::SUSPEND_REVERSE}},
            {CameraMode::SUSPEND, Transfer{{}, state}}};

        disableTransfers = {
            {CameraMode::MANUAL, std::make_pair(stopCameraFunc, CameraControllerState::ACTIVATED)},
            {CameraMode::SHIFT, std::make_pair(stopCameraFunc, CameraControllerState::ACTIVATED)},
            {CameraMode::SUSPEND, std::make_pair(stopCameraFunc, CameraControllerState::ACTIVATED)},
            {CameraMode::CAM_IGN,
             std::make_pair(stopCameraFunc, CameraControllerState::PENDING_CI)},
            {CameraMode::CAM_SYS,
             std::make_pair(closeCameraFunc, CameraControllerState::PENDING_CAMSYS)}};
        break;

    case CameraControllerState::REV_PENDING_CI:
        enableTransfers = {
            {CameraMode::CAM_IGN,
             std::make_pair(notifyAutoModeActivatedAndNotifyUpdateCameraAndStartCamera,
                            CameraControllerState::REVERSE)},
            {CameraMode::REVERSE, Transfer{{}, state}},
            {CameraMode::CAM_SYS, Transfer{{}, state}},
            {CameraMode::BED_EXT, Transfer{{}, CameraControllerState::REV_BEDEXT_PENDING_CI}}};

        disableTransfers = {
            {CameraMode::REVERSE, Transfer{{}, CameraControllerState::PENDING_CI}},
            {CameraMode::BED_EXT, Transfer{{}, state}},
            {CameraMode::CAM_SYS,
             std::make_pair(closeCameraFunc, CameraControllerState::REV_PENDING_CI_CAMSYS)},
            {CameraMode::CAM_IGN, Transfer{{}, state}}};
        break;

    case CameraControllerState::REV_PENDING_CAMSYS:
        enableTransfers = {
            {CameraMode::CAM_SYS,
             std::make_pair(notifyAutoModeActivatedAndNotifyUpdateCameraAndStartCamera,
                            CameraControllerState::REVERSE)},
            {CameraMode::REVERSE, Transfer{{}, state}},
            {CameraMode::CAM_IGN, Transfer{{}, state}},
            {CameraMode::BED_EXT, Transfer{{}, CameraControllerState::REV_BEDEXT_PENDING_CAMSYS}}};

        disableTransfers = {
            {CameraMode::REVERSE, Transfer{{}, CameraControllerState::PENDING_CAMSYS}},
            {CameraMode::CAM_IGN, Transfer{{}, CameraControllerState::REV_PENDING_CI_CAMSYS}},
            {CameraMode::BED_EXT, Transfer{{}, state}},
            {CameraMode::CAM_SYS, Transfer{{}, state}}};
        break;

    case CameraControllerState::REVERSE:
        enableTransfers = {
            {CameraMode::CHATTERING,
             Transfer{notifyChatteringActivated, CameraControllerState::CHATTERING}},
            {CameraMode::CAM_IGN, Transfer{{}, state}},
            {CameraMode::CAM_SYS, Transfer{{}, state}},
            {CameraMode::REVERSE, Transfer{{}, state}},
            {CameraMode::SUSPEND,
             std::make_pair(stopCameraIfAnalogue, CameraControllerState::SUSPEND_REVERSE)},
            {CameraMode::MANUAL, Transfer{{}, state}},
            {CameraMode::BED_EXT,
             std::make_pair(stopAndNotifyBedExt, CameraControllerState::REV_BEDEXT)}};

        disableTransfers = {
            {CameraMode::REVERSE, std::make_pair(notifyAutoModeCompletedAndStopCamera,
                                                 CameraControllerState::ACTIVATED)},
            {CameraMode::BED_EXT, Transfer{{}, state}},
            {CameraMode::CAM_IGN,
             std::make_pair(notifyAutoModeCompletedAndNotifyNoTargetAndStopCamera,
                            CameraControllerState::REV_PENDING_CI)},
            {CameraMode::SUSPEND, Transfer{{}, state}},
            {CameraMode::CAM_SYS,
             std::make_pair(notifyAutoModeCompletedAndNotifyNoTargetAndCloseCamera,
                            CameraControllerState::REV_PENDING_CAMSYS)}};
        break;

    case CameraControllerState::SUSPEND_REVERSE:
        enableTransfers = {
            {CameraMode::CHATTERING,
             Transfer{notifyChatteringActivated, CameraControllerState::CHATTERING_AND_OPTIONAL}},
            {CameraMode::CAM_IGN, Transfer{{}, state}},
            {CameraMode::CAM_SYS, Transfer{{}, state}},
            {CameraMode::MANUAL, Transfer{{}, state}},
            {CameraMode::REVERSE, Transfer{{}, state}},
            {CameraMode::SUSPEND, Transfer{{}, state}}};

        disableTransfers = {
            {CameraMode::REVERSE, std::make_pair(notifyAutoModeCompletedAndStopCameraIfNotAnalog,
                                                 CameraControllerState::ACTIVATED)},
            {CameraMode::SUSPEND,
             std::make_pair(notifyActivatedAndStartFuncIfAnalogue, CameraControllerState::REVERSE)},
            {CameraMode::CAM_IGN, std::make_pair(notifyAutoModeCompletedAndStopCameraIfNotAnalog,
                                                 CameraControllerState::REV_PENDING_CI)},
            {CameraMode::CAM_SYS, std::make_pair(notifyAutoModeCompletedAndCloseCamera,
                                                 CameraControllerState::REV_PENDING_CAMSYS)}};
        break;

    case CameraControllerState::MANUAL:
        enableTransfers = {
            {CameraMode::REVERSE, std::make_pair(notifyAutoModeActivatedAndActivateEvent,
                                                 CameraControllerState::REVERSE)},
            {CameraMode::MANUAL, Transfer{{}, state}},
            {CameraMode::SUSPEND,
             std::make_pair(stopCameraIfAnalogue, CameraControllerState::SUSPEND_MANUAL)},
            {CameraMode::CAM_IGN, Transfer{{}, state}},
            {CameraMode::CAM_SYS, Transfer{{}, state}},
            {CameraMode::BED_EXT, std::make_pair(stopCameraFunc, CameraControllerState::BEDEXT)}};

        disableTransfers = {{CameraMode::MANUAL, StopAndTransferToActivated},
                            {CameraMode::SHIFT, StopAndTransferToActivated},
                            {CameraMode::CAM_IGN, StopAndTransferToPending_CI},
                            {CameraMode::BED_EXT, Transfer{{}, state}},
                            {CameraMode::SUSPEND, Transfer{{}, state}},
                            {CameraMode::CAM_SYS, CloseAndTransferToPending_CAMSYS}};
        break;

    case CameraControllerState::SUSPEND_MANUAL:
        enableTransfers = {{CameraMode::REVERSE, Transfer{notifyAutoModeActivated,
                                                          CameraControllerState::SUSPEND_REVERSE}},
                           {CameraMode::SUSPEND, Transfer{{}, state}},
                           {CameraMode::CAM_IGN, Transfer{{}, state}},
                           {CameraMode::MANUAL, Transfer{{}, state}},
                           {CameraMode::CAM_SYS, Transfer{{}, state}}};

        disableTransfers = {
            {CameraMode::MANUAL,
             std::make_pair(stopCameraFuncIfNotAnalog,
                            CameraControllerState::ACTIVATED)},  // Press close button on CHMSL
                                                                 // camera screen
            {CameraMode::SHIFT,
             std::make_pair(stopCameraFuncIfNotAnalog, CameraControllerState::ACTIVATED)},
            {CameraMode::SUSPEND,
             std::make_pair(notifyActivatedManuallyAndStartCameraFuncIfAnalogue,
                            CameraControllerState::MANUAL)},
            {CameraMode::CAM_IGN,
             std::make_pair(stopCameraFuncIfNotAnalog, CameraControllerState::PENDING_CI)},
            {CameraMode::CAM_SYS,
             std::make_pair(closeCameraFunc, CameraControllerState::PENDING_CAMSYS)}};
        break;

    case CameraControllerState::DIAG:
        enableTransfers = {
            {CameraMode::REVERSE, Transfer{{}, CameraControllerState::DIAG_AND_REVERSE}},
            {CameraMode::CAM_IGN, Transfer{{}, state}},
            {CameraMode::CAM_SYS, Transfer{{}, state}},
            {CameraMode::DIAG, Transfer{{}, state}},
            {CameraMode::BED_EXT, Transfer{{}, CameraControllerState::DIAG_AND_BEDEXT}}};

        disableTransfers = {{CameraMode::DIAG, StopAndTransferToActivated},
                            {CameraMode::CAM_IGN, StopAndTransferToPending_CI},
                            {CameraMode::CAM_SYS, CloseAndTransferToPending_CAMSYS}};
        break;

    case CameraControllerState::ENG:
        enableTransfers = {
            {CameraMode::REVERSE, Transfer{{}, CameraControllerState::ENG_AND_REVERSE}},
            {CameraMode::CAM_IGN, Transfer{{}, state}},
            {CameraMode::CAM_SYS, Transfer{{}, state}},
            {CameraMode::ENG, Transfer{{}, state}},
            {CameraMode::BED_EXT, Transfer{{}, CameraControllerState::ENG_AND_BEDEXT}}};

        disableTransfers = {{CameraMode::ENG, StopAndTransferToActivated},
                            {CameraMode::CAM_IGN, StopAndTransferToPending_CI},
                            {CameraMode::CAM_SYS, CloseAndTransferToPending_CAMSYS}};
        break;

    case CameraControllerState::DIAG_AND_REVERSE:
        enableTransfers = {{CameraMode::REVERSE, Transfer{{}, state}},
                           {CameraMode::CAM_IGN, Transfer{{}, state}},
                           {CameraMode::CAM_SYS, Transfer{{}, state}},
                           {CameraMode::DIAG, Transfer{{}, state}},
                           {CameraMode::BED_EXT,
                            Transfer{{}, CameraControllerState::DIAG_AND_REVERSE_AND_BEDEXT}}};

        disableTransfers = {
            {CameraMode::DIAG, std::make_pair(notifyAutoModeActivatedAndActivateEvent,
                                              CameraControllerState::REVERSE)},
            {CameraMode::REVERSE, Transfer{{}, CameraControllerState::DIAG}},
            {CameraMode::CAM_IGN,
             std::make_pair(stopCameraFunc, CameraControllerState::REV_PENDING_CI)},
            {CameraMode::CAM_SYS,
             std::make_pair(closeCameraFunc, CameraControllerState::REV_PENDING_CAMSYS)}};
        break;

    case CameraControllerState::ENG_AND_REVERSE:
        enableTransfers = {
            {CameraMode::REVERSE, Transfer{{}, state}},
            {CameraMode::CAM_IGN, Transfer{{}, state}},
            {CameraMode::CAM_SYS, Transfer{{}, state}},
            {CameraMode::ENG, Transfer{{}, state}},
            {CameraMode::BED_EXT, Transfer{{}, CameraControllerState::ENG_AND_REVERSE_AND_BEDEXT}}};

        disableTransfers = {
            {CameraMode::ENG, std::make_pair(notifyAutoModeActivatedAndActivateEvent,
                                             CameraControllerState::REVERSE)},
            {CameraMode::REVERSE, Transfer{{}, CameraControllerState::ENG}},
            {CameraMode::CAM_IGN,
             std::make_pair(stopCameraFunc, CameraControllerState::REV_PENDING_CI)},
            {CameraMode::CAM_SYS,
             std::make_pair(closeCameraFunc, CameraControllerState::REV_PENDING_CAMSYS)}};
        break;

    case CameraControllerState::CHATTERING:
        enableTransfers = {
            {CameraMode::CHATTERING, Transfer{{}, state}},
            {CameraMode::REVERSE,
             std::make_pair(notifyChatteringRejectedAndNotifyAutoModeActivatedAndActivateEvent,
                            CameraControllerState::REVERSE)},
            {CameraMode::SUSPEND,
             std::make_pair(stopCameraIfAnalogue, CameraControllerState::CHATTERING_AND_OPTIONAL)},
            {CameraMode::CAM_IGN, Transfer{{}, state}},
            {CameraMode::CAM_SYS, Transfer{{}, state}},
            {CameraMode::MANUAL, Transfer{{}, state}},
            {CameraMode::BED_EXT, std::make_pair(notifyChatteringCompletedAndStopCamera,
                                                 CameraControllerState::BEDEXT)}};

        disableTransfers = {
            {CameraMode::MANUAL, std::make_pair(notifyChatteringCompletedAndStopCamera,
                                                CameraControllerState::ACTIVATED)},
            {CameraMode::CHATTERING, std::make_pair(notifyChatteringCompletedAndStopCamera,
                                                    CameraControllerState::ACTIVATED)},
            {CameraMode::REVERSE, std::make_pair(notifyChatteringCompletedAndStopCamera,
                                                 CameraControllerState::ACTIVATED)},
            {CameraMode::CAM_IGN, std::make_pair(notifyChatteringCompletedAndStopCamera,
                                                 CameraControllerState::PENDING_CI)},
            {CameraMode::SHIFT, std::make_pair(notifyChatteringCompletedAndStopCamera,
                                               CameraControllerState::ACTIVATED)},
            {CameraMode::CAM_SYS, std::make_pair(notifyChatteringCompletedAndCloseCamera,
                                                 CameraControllerState::PENDING_CAMSYS)}};
        break;

    case CameraControllerState::CHATTERING_AND_OPTIONAL:
        enableTransfers = {
            {CameraMode::CHATTERING, Transfer{{}, state}},
            {CameraMode::REVERSE,
             std::make_pair(notifyChatteringRejectedAndNotifyAutoModeActivatedAndActivateEvent,
                            CameraControllerState::SUSPEND_REVERSE)},
            {CameraMode::CAM_IGN, Transfer{{}, state}},
            {CameraMode::CAM_SYS, Transfer{{}, state}}};

        disableTransfers = {
            {CameraMode::MANUAL, std::make_pair(notifyChatteringCompletedAndStopCameraIfNotAnalog,
                                                CameraControllerState::ACTIVATED)},
            {CameraMode::SHIFT, std::make_pair(notifyChatteringCompletedAndStopCameraIfNotAnalog,
                                               CameraControllerState::ACTIVATED)},
            {CameraMode::CHATTERING,
             std::make_pair(notifyChatteringCompletedAndStopCameraIfNotAnalog,
                            CameraControllerState::ACTIVATED)},
            {CameraMode::SUSPEND, std::make_pair(notifyActivatedAndStartFuncIfAnalogue,
                                                 CameraControllerState::CHATTERING)},
            {CameraMode::REVERSE, std::make_pair(notifyChatteringCompletedAndStopCameraIfNotAnalog,
                                                 CameraControllerState::ACTIVATED)},
            {CameraMode::CAM_IGN, std::make_pair(notifyChatteringCompletedAndStopCameraIfNotAnalog,
                                                 CameraControllerState::PENDING_CI)},
            {CameraMode::CAM_SYS, std::make_pair(notifyChatteringCompletedAndCloseCamera,
                                                 CameraControllerState::PENDING_CAMSYS)}};
        break;

    case CameraControllerState::BEDEXT_INITIAL:
        enableTransfers = {
            {CameraMode::BED_EXT, Transfer{{}, state}},
            {CameraMode::CAM_SYS,
             std::make_pair(activateCameraFunc, CameraControllerState::BEDEXT_PENDING_CI)},
            {CameraMode::CAM_IGN, Transfer{{}, CameraControllerState::BEDEXT_PENDING_CAMSYS}},
            {CameraMode::REVERSE,
             Transfer{{}, CameraControllerState::REV_BEDEXT_PENDING_CI_CAMSYS}}};

        disableTransfers = {{CameraMode::CAM_SYS, Transfer{{}, state}},
                            {CameraMode::DIAG, Transfer{{}, state}},
                            {CameraMode::ENG, Transfer{{}, state}},
                            {CameraMode::REVERSE, Transfer{{}, state}},
                            {CameraMode::MANUAL, Transfer{{}, state}},
                            {CameraMode::SHIFT, Transfer{{}, state}},
                            {CameraMode::CHATTERING, Transfer{{}, state}},
                            {CameraMode::CAM_IGN, Transfer{{}, state}},
                            {CameraMode::BED_EXT, Transfer{{}, CameraControllerState::INITIAL}}};
        break;

    case CameraControllerState::REV_BEDEXT_PENDING_CI_CAMSYS:
        enableTransfers = {
            {CameraMode::BED_EXT, Transfer{{}, state}},
            {CameraMode::CAM_IGN, Transfer{{}, CameraControllerState::REV_BEDEXT_PENDING_CAMSYS}},
            {CameraMode::CAM_SYS,
             std::make_pair(activateCameraFunc, CameraControllerState::REV_BEDEXT_PENDING_CI)},
            {CameraMode::REVERSE, Transfer{{}, state}}};

        disableTransfers = {
            {CameraMode::REVERSE, Transfer{{}, CameraControllerState::BEDEXT_INITIAL}},
            {CameraMode::BED_EXT, Transfer{{}, CameraControllerState::REV_PENDING_CI_CAMSYS}}};
        break;

    case CameraControllerState::BEDEXT_PENDING_CAMSYS:
        enableTransfers = {
            {CameraMode::BED_EXT, Transfer{{}, state}},
            {CameraMode::CAM_IGN, Transfer{{}, state}},
            {CameraMode::CAM_SYS,
             std::make_pair(activateCameraFunc, CameraControllerState::BEDEXT)},
            {CameraMode::REVERSE, Transfer{{}, CameraControllerState::REV_BEDEXT_PENDING_CAMSYS}}};

        disableTransfers = {
            {CameraMode::CAM_IGN, Transfer{{}, CameraControllerState::BEDEXT_INITIAL}},
            {CameraMode::BED_EXT, Transfer{{}, CameraControllerState::PENDING_CAMSYS}}};
        break;

    case CameraControllerState::BEDEXT_PENDING_CI:
        enableTransfers = {
            {CameraMode::BED_EXT, Transfer{{}, state}},
            {CameraMode::CAM_SYS, Transfer{{}, state}},
            {CameraMode::REVERSE, Transfer{{}, CameraControllerState::REV_BEDEXT_PENDING_CI}},
            {CameraMode::CAM_IGN, Transfer{{}, CameraControllerState::BEDEXT}}};

        disableTransfers = {
            {CameraMode::CAM_SYS, std::make_pair(closeCameraFunc, CameraControllerState::INITIAL)},
            {CameraMode::BED_EXT, Transfer{{}, CameraControllerState::PENDING_CI}}};
        break;

    case CameraControllerState::BEDEXT:
        enableTransfers = {
            {CameraMode::BED_EXT, Transfer{{}, state}},
            {CameraMode::MANUAL, Transfer{{}, state}},
            {CameraMode::REVERSE, TransferToRevBedExt},
            {CameraMode::DIAG,
             std::make_pair(startCameraFunc, CameraControllerState::DIAG_AND_BEDEXT)},
            {CameraMode::ENG,
             std::make_pair(startCameraFunc, CameraControllerState::ENG_AND_BEDEXT)},
            {CameraMode::CAM_IGN, Transfer{{}, state}},
            {CameraMode::CAM_SYS, Transfer{{}, state}}};

        disableTransfers = {
            {CameraMode::CAM_IGN, Transfer{{}, CameraControllerState::BEDEXT_PENDING_CI}},
            {CameraMode::REVERSE, Transfer{{}, state}},
            {CameraMode::CAM_SYS,
             std::make_pair(closeCameraFunc, CameraControllerState::BEDEXT_PENDING_CAMSYS)},
            {CameraMode::BED_EXT, Transfer{{}, CameraControllerState::ACTIVATED}}};
        break;

    case CameraControllerState::REV_BEDEXT_PENDING_CI:
        enableTransfers = {{CameraMode::CAM_IGN, TransferToRevBedExt},
                           {CameraMode::BED_EXT, Transfer{{}, state}},
                           {CameraMode::REVERSE, Transfer{{}, state}},
                           {CameraMode::CAM_SYS, Transfer{{}, state}}};

        disableTransfers = {
            {CameraMode::REVERSE, Transfer{{}, CameraControllerState::BEDEXT_PENDING_CI}},
            {CameraMode::CAM_SYS,
             std::make_pair(closeCameraFunc, CameraControllerState::REV_BEDEXT_PENDING_CI_CAMSYS)},
            {CameraMode::CAM_IGN, Transfer{{}, state}},
            {CameraMode::BED_EXT, Transfer{{}, CameraControllerState::REV_PENDING_CI}}};
        break;

    case CameraControllerState::REV_BEDEXT_PENDING_CAMSYS:
        enableTransfers = {{CameraMode::CAM_SYS, TransferToRevBedExt},
                           {CameraMode::BED_EXT, Transfer{{}, state}},
                           {CameraMode::REVERSE, Transfer{{}, state}},
                           {CameraMode::CAM_IGN, Transfer{{}, state}}};

        disableTransfers = {
            {CameraMode::REVERSE, Transfer{{}, CameraControllerState::BEDEXT_PENDING_CAMSYS}},
            {CameraMode::CAM_IGN,
             Transfer{{}, CameraControllerState::REV_BEDEXT_PENDING_CI_CAMSYS}},
            {CameraMode::CAM_SYS, Transfer{{}, state}},
            {CameraMode::BED_EXT, Transfer{{}, CameraControllerState::REV_PENDING_CAMSYS}}};
        break;

    case CameraControllerState::REV_BEDEXT:
        enableTransfers = {{CameraMode::BED_EXT, Transfer{{}, state}},
                           {CameraMode::CAM_IGN, Transfer{{}, state}},
                           {CameraMode::CAM_SYS, Transfer{{}, state}},
                           {CameraMode::REVERSE, Transfer{{}, state}},
                           {CameraMode::CHATTERING,
                            std::make_pair(notifyCameraStopped, CameraControllerState::BEDEXT)}};

        disableTransfers = {
            {CameraMode::REVERSE,
             std::make_pair(notifyCameraStopped, CameraControllerState::BEDEXT)},
            {CameraMode::CAM_IGN,
             std::make_pair(notifyCameraStopped, CameraControllerState::REV_BEDEXT_PENDING_CI)},
            {CameraMode::CAM_SYS, std::make_pair(closeAndNotifyCameraStopped,
                                                 CameraControllerState::REV_BEDEXT_PENDING_CAMSYS)},
            {CameraMode::BED_EXT, std::make_pair(notifyCameraStoppedAndStartCameraFunc,
                                                 CameraControllerState::REVERSE)}};
        break;

    case CameraControllerState::DIAG_AND_BEDEXT:
        enableTransfers = {
            {CameraMode::BED_EXT, Transfer{{}, state}},
            {CameraMode::CAM_IGN, Transfer{{}, state}},
            {CameraMode::CAM_SYS, Transfer{{}, state}},
            {CameraMode::REVERSE, Transfer{{}, CameraControllerState::DIAG_AND_REVERSE_AND_BEDEXT}},
            {CameraMode::DIAG, Transfer{{}, state}}};

        disableTransfers = {
            {CameraMode::DIAG, std::make_pair(stopCameraFunc, CameraControllerState::BEDEXT)},
            {CameraMode::BED_EXT, Transfer{{}, CameraControllerState::DIAG}},
            {CameraMode::CAM_IGN,
             std::make_pair(stopCameraFunc, CameraControllerState::BEDEXT_PENDING_CI)},
            {CameraMode::CAM_SYS,
             std::make_pair(closeCameraFunc, CameraControllerState::BEDEXT_PENDING_CAMSYS)}};
        break;

    case CameraControllerState::DIAG_AND_REVERSE_AND_BEDEXT:
        enableTransfers = {{CameraMode::BED_EXT, Transfer{{}, state}},
                           {CameraMode::CAM_IGN, Transfer{{}, state}},
                           {CameraMode::CAM_SYS, Transfer{{}, state}},
                           {CameraMode::REVERSE, Transfer{{}, state}},
                           {CameraMode::DIAG, Transfer{{}, state}}};

        disableTransfers = {
            {CameraMode::DIAG,
             std::make_pair(stopAndNotifyBedExt, CameraControllerState::REV_BEDEXT)},
            {CameraMode::BED_EXT, Transfer{{}, CameraControllerState::DIAG_AND_REVERSE}},
            {CameraMode::REVERSE, Transfer{{}, CameraControllerState::DIAG_AND_BEDEXT}},
            {CameraMode::CAM_IGN,
             std::make_pair(stopCameraFunc, CameraControllerState::BEDEXT_PENDING_CI)},
            {CameraMode::CAM_SYS,
             std::make_pair(closeCameraFunc, CameraControllerState::BEDEXT_PENDING_CAMSYS)}};
        break;

    case CameraControllerState::ENG_AND_BEDEXT:
        enableTransfers = {
            {CameraMode::REVERSE, Transfer{{}, CameraControllerState::ENG_AND_REVERSE_AND_BEDEXT}},
            {CameraMode::CAM_IGN, Transfer{{}, state}},
            {CameraMode::CAM_SYS, Transfer{{}, state}},
            {CameraMode::ENG, Transfer{{}, state}},
            {CameraMode::BED_EXT, Transfer{{}, state}}};

        disableTransfers = {
            {CameraMode::ENG, std::make_pair(stopCameraFunc, CameraControllerState::BEDEXT)},
            {CameraMode::BED_EXT, Transfer{{}, CameraControllerState::ENG}},
            {CameraMode::CAM_IGN,
             std::make_pair(stopCameraFunc, CameraControllerState::BEDEXT_PENDING_CI)},
            {CameraMode::CAM_SYS,
             std::make_pair(closeCameraFunc, CameraControllerState::BEDEXT_PENDING_CAMSYS)}};
        break;

    case CameraControllerState::ENG_AND_REVERSE_AND_BEDEXT:
        enableTransfers = {{CameraMode::REVERSE, Transfer{{}, state}},
                           {CameraMode::CAM_IGN, Transfer{{}, state}},
                           {CameraMode::CAM_SYS, Transfer{{}, state}},
                           {CameraMode::ENG, Transfer{{}, state}},
                           {CameraMode::BED_EXT, Transfer{{}, state}}};

        disableTransfers = {
            {CameraMode::ENG,
             std::make_pair(stopAndNotifyBedExt, CameraControllerState::REV_BEDEXT)},
            {CameraMode::BED_EXT, Transfer{{}, CameraControllerState::ENG_AND_REVERSE}},
            {CameraMode::REVERSE, Transfer{{}, CameraControllerState::ENG_AND_BEDEXT}},
            {CameraMode::CAM_IGN,
             std::make_pair(stopCameraFunc, CameraControllerState::BEDEXT_PENDING_CI)},
            {CameraMode::CAM_SYS,
             std::make_pair(closeCameraFunc, CameraControllerState::BEDEXT_PENDING_CAMSYS)}};
        break;

    default:
        MLOGW(LogFuncId::NRVC, LogId::GeneralCameraStateProvider_createState_invalid_state,
              static_cast<uint8_t>(state), static_cast<int8_t>(mTargetCamera));
        stateValid = false;
        break;
    }

    ICameraStateBasePtr newState;

    if (stateValid) {
        newState = std::make_shared<CameraState>(mTargetCamera, state, mStateSelector,
                                                 enableTransfers, disableTransfers);
    }

    return newState;
}  // LCOV_EXCL_LINE
