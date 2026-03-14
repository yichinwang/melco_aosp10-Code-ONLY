/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraMaintenanceCtrl.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

CameraMaintenanceCtrl::CameraMaintenanceCtrl(ECameraTarget cameraTarget,
                                             std::shared_ptr<IEventQueue<CameraRequest>> camQueue)
    : mCameraTarget(cameraTarget)
    , mCamQueue{camQueue}
{
}

void CameraMaintenanceCtrl::startStopMaintenance()
{
    MLOGD(LogFuncId::NRVC, LogId::CameraMaintenanceCtrl_startStopMaintenance,
          static_cast<int32_t>(mCameraTarget));

    mCamQueue->putEvent(CameraRequest(ECameraRequests::ECameraStartStopMaintenance, mCameraTarget));
}

void CameraMaintenanceCtrl::stopStartMaintenance()
{
    MLOGD(LogFuncId::NRVC, LogId::CameraMaintenanceCtrl_stopStartMaintenance,
          static_cast<int32_t>(mCameraTarget));

    mCamQueue->putEvent(CameraRequest(ECameraRequests::ECameraStopStartMaintenance, mCameraTarget));
}

void CameraMaintenanceCtrl::startMaintenance()
{
    MLOGD(LogFuncId::NRVC, LogId::CameraMaintenanceCtrl_startMaintenance,
          static_cast<int32_t>(mCameraTarget));

    mCamQueue->putEvent(CameraRequest(ECameraRequests::ECameraStartMaintenance, mCameraTarget));
}

void CameraMaintenanceCtrl::stopMaintenance()
{
    MLOGD(LogFuncId::NRVC, LogId::CameraMaintenanceCtrl_stopMaintenance,
          static_cast<int32_t>(mCameraTarget));

    mCamQueue->putEvent(CameraRequest(ECameraRequests::ECameraStopMaintenance, mCameraTarget));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
