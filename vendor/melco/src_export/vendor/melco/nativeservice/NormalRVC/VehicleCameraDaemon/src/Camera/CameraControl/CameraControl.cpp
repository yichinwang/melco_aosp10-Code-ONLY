/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Camera/CameraControl/CameraControl.h"
#include "ConfigProvider/Config.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

CameraControl::CameraControl(const ECameraTarget targetCamera,
                             std::shared_ptr<IEventQueue<CameraRequest>> camQueue)
    : mTargetCamera{targetCamera}
    , mCamQueue{camQueue}
    , mIsTargetCameraStopped{true}
{
}

void CameraControl::activate()
{
    MLOGD(LogFuncId::NRVC, LogId::CameraControl_activate, static_cast<int8_t>(mTargetCamera));

    mCamQueue->putEvent(CameraRequest(ECameraRequests::ECameraStartStopMaintenance, mTargetCamera));
}

void CameraControl::pauseFrame()
{
    MLOGD(LogFuncId::NRVC, LogId::CameraControl_pauseFrame, static_cast<int8_t>(mTargetCamera));

    mCamQueue->putEvent(CameraRequest(ECameraRequests::ECameraPauseFrame, mTargetCamera));
}

void CameraControl::resumeFrame()
{
    MLOGD(LogFuncId::NRVC, LogId::CameraControl_resumeFrame, static_cast<int8_t>(mTargetCamera));

    mCamQueue->putEvent(CameraRequest(ECameraRequests::ECameraResumeFrame, mTargetCamera));
}

void CameraControl::start()
{
    mIsTargetCameraStopped = false;

    MLOGD(LogFuncId::NRVC, LogId::CameraControl_start, static_cast<int8_t>(mTargetCamera));

    mCamQueue->putEvent(CameraRequest(ECameraRequests::ECameraStart, mTargetCamera));
}

void CameraControl::stop()
{
    mIsTargetCameraStopped = true;
    MLOGD(LogFuncId::NRVC, LogId::CameraControl_stop, static_cast<int8_t>(mTargetCamera));

    mCamQueue->putEvent(CameraRequest(ECameraRequests::ECameraStop, mTargetCamera));
}

void CameraControl::close()
{
    mIsTargetCameraStopped = true;
    MLOGD(LogFuncId::NRVC, LogId::CameraControl_close, static_cast<int8_t>(mTargetCamera));

    mCamQueue->putEvent(CameraRequest(ECameraRequests::ECameraClose, mTargetCamera));
}

void CameraControl::open()
{
    MLOGD(LogFuncId::NRVC, LogId::CameraControl_open, static_cast<int8_t>(mTargetCamera));

    mCamQueue->putEvent(CameraRequest(ECameraRequests::ECameraOpen, mTargetCamera));
}

void CameraControl::suspend()
{
    MLOGD(LogFuncId::NRVC, LogId::CameraControl_suspend, static_cast<int8_t>(mTargetCamera));

    mCamQueue->putEvent(CameraRequest(ECameraRequests::ECameraSuspend, mTargetCamera));
}

void CameraControl::forceEvent(ECameraRequests cameraRequest)
{
    MLOGD(LogFuncId::NRVC, LogId::CameraControl_forceEvent, static_cast<int8_t>(mTargetCamera),
          static_cast<int32_t>(cameraRequest));

    mCamQueue->putEvent(CameraRequest{cameraRequest, mTargetCamera});
}

bool CameraControl::isTargetCameraStopped() { return mIsTargetCameraStopped; }

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
