#include "InternalCameraEventAdapter.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

InternalCameraEventAdapter::InternalCameraEventAdapter(
    std::weak_ptr<IEventQueue<InternalCameraEvent>> generalCameraEventQueue,
    ECameraTarget camera)
    : mGeneralCameraEventQueue{generalCameraEventQueue}
    , mCamera{camera}
{
}

void InternalCameraEventAdapter::putEvent(ECameraEvent event)
{
    if(auto q = mGeneralCameraEventQueue.lock())
        q->putEvent(InternalCameraEvent{event, mCamera});
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
