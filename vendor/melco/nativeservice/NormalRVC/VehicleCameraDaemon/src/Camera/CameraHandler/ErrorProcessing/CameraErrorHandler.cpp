/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraErrorHandler.h"
#include "Log/VehicleCameraDaemonLog.h"

#include <chrono>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using std::chrono_literals::operator""ms;

namespace {
const auto RECOVER_TIME{100ms};
}

CameraErrorHandler::CameraErrorHandler(const ECameraTarget targetCamera,
                                       std::weak_ptr<ICameraMaintenanceCtrl> maintenanceCtrl)
    : mTargetCamera{targetCamera}
    , mErrorRecovered{true}
    , mCameraMaintenanceCtrl{maintenanceCtrl}
{
}

CameraErrorHandler::~CameraErrorHandler() { mErrorDispatcher.stop(); }

void CameraErrorHandler::onQCarCamEvent(qcarcam_event_t eventId, unsigned int)
{
    std::lock_guard<std::mutex> lock{mMutex};

    if (eventId == QCARCAM_EVENT_ERROR) {
        if (mErrorDispatcher.isStarted()) {
            onErrorReceived();
        }
        else {
            MLOGW(LogFuncId::NRVC,
                  LogId::CameraErrorHandler_onQCarCamEvent_errorDispatcher_isnot_started,
                  static_cast<int8_t>(mTargetCamera));
        }
    }
}

void CameraErrorHandler::startMonitoring()
{
    MLOGD(LogFuncId::NRVC, LogId::CameraErrorHandler_start_startMonitoring,
          static_cast<int8_t>(mTargetCamera));

    mErrorDispatcher.start();
}

void CameraErrorHandler::stopMonitoring()
{
    MLOGD(LogFuncId::NRVC, LogId::CameraErrorHandler_stop_stopMonitoring,
          static_cast<int8_t>(mTargetCamera));

    mErrorDispatcher.stop();
}

void CameraErrorHandler::onCameraEvent(ECameraEvent event)
{
    if (ECameraEvent::ECameraStarted == event) {
        startMonitoring();
    }
    else if (ECameraEvent::ECameraStopped == event) {
        stopMonitoring();
    }
}

void CameraErrorHandler::onErrorReceived()
{
    do {
        if (!mErrorRecovered) {
            mErrorDispatcher.reset();
            break;
        }

        MLOGD(LogFuncId::NRVC, LogId::CameraErrorHandler_onErrorReceived_startCameraRecovering,
              static_cast<int8_t>(mTargetCamera));
        auto maintenanceCtrl = mCameraMaintenanceCtrl.lock();
        if (!maintenanceCtrl) {
            MLOGW(LogFuncId::NRVC, LogId::CameraErrorHandler_onErrorReceived_maintenanceCtrlNull,
                  static_cast<int8_t>(mTargetCamera));
            break;
        }

        maintenanceCtrl->stopMaintenance();

        if (!mErrorDispatcher.doTimedTask(RECOVER_TIME,
                                          std::bind(&CameraErrorHandler::recoverCamera, this))) {
            MLOGW(LogFuncId::NRVC,
                  LogId::CameraErrorHandler_onErrorReceived_errorDispatcher_already_has_task,
                  static_cast<int8_t>(mTargetCamera));
            break;
        }

        mErrorRecovered = false;

    } while (false);
}

void CameraErrorHandler::recoverCamera()
{
    auto maintenanceCtrl = mCameraMaintenanceCtrl.lock();
    if (maintenanceCtrl) {
        maintenanceCtrl->startMaintenance();
        mErrorRecovered = true;
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CameraErrorHandler_recoverCamera_maintenanceCtrlNull,
              static_cast<int8_t>(mTargetCamera));
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
