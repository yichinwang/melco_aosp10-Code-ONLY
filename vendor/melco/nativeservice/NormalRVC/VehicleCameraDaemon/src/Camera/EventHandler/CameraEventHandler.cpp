/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraEventHandler.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

CameraEventHandler::CameraEventHandler(std::weak_ptr<IEventQueue<InternalCameraEvent>> eventQueue,
                                       IInternalCameraEventListener& cameraEventListener)
    : EventQueueHandler{eventQueue}
    , mCameraEventListener{cameraEventListener}
{
    start();
}

void CameraEventHandler::process(InternalCameraEvent cameraEvent)
{
    MLOGD(LogFuncId::NRVC, LogId::CameraEventHandler_process,
          static_cast<int32_t>(cameraEvent.getEvent()));

    mCameraEventListener.onCameraEvent(cameraEvent);
}

CameraEventHandler::~CameraEventHandler() { stop(); };

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
