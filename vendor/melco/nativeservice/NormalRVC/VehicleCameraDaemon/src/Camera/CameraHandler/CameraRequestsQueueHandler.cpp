/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraRequestsQueueHandler.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

CameraRequestsQueueHandler::CameraRequestsQueueHandler(
    std::shared_ptr<IEventQueue<CameraRequest>> eventQueue)
    : EventQueueHandler{eventQueue}
    , mIsStarted{false}
{
}

void CameraRequestsQueueHandler::start()
{
    std::lock_guard<std::mutex> lock(mMutex);
    if (!mIsStarted) {
        mIsStarted = true;
        EventQueueHandler::start();
    }
}

void CameraRequestsQueueHandler::stop()
{
    bool flag = false;
    {
        std::lock_guard<std::mutex> lock(mMutex);
        flag = mIsStarted;
    }

    if (flag) {
        // Thread stop is not required to be locked by mutex
        EventQueueHandler::stop();

        std::lock_guard<std::mutex> lock(mMutex);
        mIsStarted = false;
    }
}

void CameraRequestsQueueHandler::clearRequrestHandlers()
{
    std::lock_guard<std::mutex> lock(mMutex);
    mRequestHandlersList.clear();
}

CameraRequestsQueueHandler::~CameraRequestsQueueHandler() { clearRequrestHandlers(); }

bool CameraRequestsQueueHandler::addRequestHandler(
    ECameraTarget key,
    std::shared_ptr<ICameraRequestsHandler<ECameraRequests>> unit)
{
    bool res = false;

    if (isValidCameraValue(key)) {
        std::lock_guard<std::mutex> lock(mMutex);
        mRequestHandlersList[key] = unit;
        res = true;
    }

    // start queue once if any handler is added
    if (res) {
        start();
    }

    return res;
}

void CameraRequestsQueueHandler::stopThread() { stop(); }

void CameraRequestsQueueHandler::process(CameraRequest request)
{
    if (isValidCameraValue(request.getCamera())) {
        std::lock_guard<std::mutex> lock(mMutex);

        if (mIsStarted) {
            auto cameraRequestHandlerIt = mRequestHandlersList.find(request.getCamera());
            if (cameraRequestHandlerIt != mRequestHandlersList.end())
                if (cameraRequestHandlerIt->second) {
                    cameraRequestHandlerIt->second->process(request.getRequest());
                }
        }
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
