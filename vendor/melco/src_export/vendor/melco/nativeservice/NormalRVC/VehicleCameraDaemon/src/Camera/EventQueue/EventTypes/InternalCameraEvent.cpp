/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InternalCameraEvent.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

InternalCameraEvent::InternalCameraEvent(ECameraEvent event, ECameraTarget camera)
    : mEvent{event}
    , mCamera{camera}
{
}

InternalCameraEvent::InternalCameraEvent(const InternalCameraEvent& inputEvent)
{
    this->mEvent = inputEvent.mEvent;
    this->mCamera = inputEvent.mCamera;
}

bool InternalCameraEvent::operator==(const InternalCameraEvent& inputEvent) const
{
    return (inputEvent.mEvent == this->mEvent) && (inputEvent.mCamera == this->mCamera);
}

bool InternalCameraEvent::operator!=(const InternalCameraEvent& inputEvent) const
{
    return !(inputEvent == *this);
}

ECameraEvent InternalCameraEvent::getEvent() const { return mEvent; }

ECameraTarget InternalCameraEvent::getCamera() const { return mCamera; }

bool InternalCameraEvent::operator<(const InternalCameraEvent& inputEvent) const
{
    return (inputEvent.mEvent < this->mEvent) || (inputEvent.mCamera < this->mCamera);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
