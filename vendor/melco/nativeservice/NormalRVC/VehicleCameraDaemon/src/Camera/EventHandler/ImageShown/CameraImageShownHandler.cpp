/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraImageShownHandler.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

CameraImageShownHandler::CameraImageShownHandler(
    std::weak_ptr<IEventQueue<ImageShownEvent>> eventQueue,
    ICameraImageShownEventListener& cameraEventListener)
    : EventQueueHandler{eventQueue}
    , mCameraEventListener{cameraEventListener}
{
    start();
}

CameraImageShownHandler::~CameraImageShownHandler() {}

void CameraImageShownHandler::stopThread() { stop(); }

void CameraImageShownHandler::process(ImageShownEvent event)
{
    mCameraEventListener.onCameraImageShown(event);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
