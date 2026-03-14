/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "CameraImageShownEvent.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

CameraImageShownEvent::CameraImageShownEvent()
    : mCameraImageShownEventQueue{std::make_shared<EventQueue<ImageShownEvent>>()}
    , mCameraImageShownHandler{mCameraImageShownEventQueue, mCameraImageShownSubscription}
{
}

std::shared_ptr<IEventQueuePusher<ImageShownEvent>>
CameraImageShownEvent::getImageShownEventPusher()
{
    return mCameraImageShownEventQueue;
}

void CameraImageShownEvent::addCameraEventListener(ICameraImageShownEventListener& listener)
{
    mCameraImageShownSubscription.addCameraEventListener(listener);
}

void CameraImageShownEvent::removeCameraEventListener(ICameraImageShownEventListener& listener)
{
    mCameraImageShownSubscription.removeCameraEventListener(listener);
}

void CameraImageShownEvent::stopThread() { mCameraImageShownHandler.stopThread(); }

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
