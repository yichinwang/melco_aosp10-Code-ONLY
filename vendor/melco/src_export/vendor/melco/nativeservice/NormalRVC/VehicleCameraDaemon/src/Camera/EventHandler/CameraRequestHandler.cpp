/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraRequestHandler.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

CameraRequestHandler::CameraRequestHandler(
    const ECameraTarget targetCamera,
    ICameraEventController& cameraHandler,
    ICameraMaintenanceEventController& cameraMaintenanceHandler)
    : mTargetCamera{targetCamera}
    , mCameraHandler{cameraHandler}
    , mCameraMaintenanceHandler{cameraMaintenanceHandler}
{
}

void CameraRequestHandler::process(ECameraRequests cameraRequest)
{
    MLOGD(LogFuncId::NRVC, LogId::CameraRequestHandler_process, static_cast<int>(cameraRequest),
          static_cast<int8_t>(mTargetCamera));

    switch (cameraRequest) {
    case ECameraRequests::ECameraOpen:
        mCameraHandler.open();
        break;
    case ECameraRequests::ECameraClose:
        mCameraHandler.close();
        break;
    case ECameraRequests::ECameraStart:
        mCameraHandler.start();
        break;
    case ECameraRequests::ECameraUpdate:
        mCameraHandler.forceEvent(ECameraEvent::ECameraUpdatedTarget);
        break;
    case ECameraRequests::ECameraNoTarget:
        mCameraHandler.forceEvent(ECameraEvent::ECameraNoTarget);
        break;
    case ECameraRequests::ECameraStop:
        mCameraHandler.stop();
        break;
    case ECameraRequests::ECameraPauseFrame:
        mCameraHandler.pauseFrame(true);
        break;
    case ECameraRequests::ECameraResumeFrame:
        mCameraHandler.pauseFrame(false);
        break;
    case ECameraRequests::ECameraStartStopMaintenance:
        mCameraMaintenanceHandler.startStopMaintenance();
        break;
    case ECameraRequests::ECameraStopStartMaintenance:
        mCameraMaintenanceHandler.stopStartMaintenance();
        break;
    case ECameraRequests::ECameraStartMaintenance:
        mCameraMaintenanceHandler.startMaintenance();
        break;
    case ECameraRequests::ECameraStopMaintenance:
        mCameraMaintenanceHandler.stopMaintenance();
        break;
    case ECameraRequests::ECameraForceStartedEvent:
        mCameraHandler.forceEvent(ECameraEvent::ECameraStarted);
        break;
    case ECameraRequests::ECameraForceDeactivatedAndStoppedEvents:
        mCameraHandler.forceEvent(ECameraEvent::ECameraDeactivated);
        mCameraHandler.forceEvent(ECameraEvent::ECameraStopped);
        break;
    case ECameraRequests::ECameraActivated:
        mCameraHandler.forceEvent(ECameraEvent::ECameraActivated);
        break;
    case ECameraRequests::ECameraActivatedManually:
        mCameraHandler.forceEvent(ECameraEvent::ECameraActivatedManually);
        break;
    case ECameraRequests::ECameraSuspend:
        mCameraHandler.suspend();
        break;
    default:
        MLOGW(LogFuncId::NRVC, LogId::CameraRequestHandler_process_Wrong_ECameraRequests_index,
              static_cast<int>(cameraRequest), static_cast<int8_t>(mTargetCamera));
        break;
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
