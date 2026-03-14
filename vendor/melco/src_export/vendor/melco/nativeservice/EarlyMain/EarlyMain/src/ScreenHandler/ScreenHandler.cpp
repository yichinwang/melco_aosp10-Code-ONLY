/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ScreenHandler.h"
#include "DisplayController.h"
#include "DrawManager.h"
#include "FrameBufferHandler.h"
#include "IEventReceiver.h"
#include "IEventSource.h"
#include "TaskManager.h"
#include <EarlyLog.h>
#include <LogConstants.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

ScreenHandler::ScreenHandler(ITaskManager& taskManager, IDisplayController& displayController)
    : mDisplayController{displayController}
    , mTaskManager{taskManager}
{
}

void ScreenHandler::showBlackScreen() { mTaskManager.showBlackScreen(); }

void ScreenHandler::showSplash() { mTaskManager.showSplash(); }

void ScreenHandler::showSplashLastFrame() { mTaskManager.showSplashLastFrame(); }

void ScreenHandler::showStartupAnimation() { mTaskManager.showStartupAnimation(); }

void ScreenHandler::freeDisplayResources()
{
    mTaskManager.stopDisplaying();

    common::EarlyLogI(EARLYMAIN_TAG,
                      "ScreenHandler::freeDisplayResources() Free display resources");

    mDisplayController.freeDrmResources();
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
