/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FFCFailedListener.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

FFCFailedListener::FFCFailedListener(std::weak_ptr<IEventQueuePusher<ECameraEvent>> eventAdapter)
    : mCameraEventAdapter{eventAdapter}
{
}

void FFCFailedListener::onFFCFailed()
{
    auto eventAdapter = mCameraEventAdapter.lock();
    if (eventAdapter)
        eventAdapter->putEvent(ECameraEvent::ECameraFailed);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
