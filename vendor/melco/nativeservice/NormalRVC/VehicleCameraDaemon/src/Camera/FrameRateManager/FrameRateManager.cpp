/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FrameRateManager.h"

using namespace com::mitsubishielectric::ahu::normalrvc;
using std::chrono::duration_cast;
using std::chrono::microseconds;
using std::chrono::seconds;

FrameRateManager::FrameRateManager(IDispatcher& dispatcher, unsigned int framerate)
    : mIDispatcher(dispatcher)
    , mOneFrameDuration(duration_cast<microseconds>(seconds{1}) / framerate)
{
}

void FrameRateManager::onFrame()
{
    mIDispatcher.RunAsync(mOneFrameDuration, [=]() {
        if (auto camera = mCamera.lock()) {
            camera->processFrame();
        }
    });
}

void FrameRateManager::connectToCamera(std::weak_ptr<ICameraEventController> camera)
{
    mCamera = camera;
}
