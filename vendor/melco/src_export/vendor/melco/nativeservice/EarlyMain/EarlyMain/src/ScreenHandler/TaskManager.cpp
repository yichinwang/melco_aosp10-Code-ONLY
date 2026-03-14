/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TaskManager.h"
#include "Executors.h"
#include "ITask.h"
#include <EarlyLog.h>
#include <LogConstants.h>

#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

TaskManager::TaskManager(std::unordered_map<ScreenHandlerState, std::unique_ptr<ITask>> taskMap)
    : mTaskMap{std::move(taskMap)}
{
    mScreenHandlerState = DISPLAY_BLACK_SCREEN;
}

TaskManager::~TaskManager() { mTaskMap.at(mScreenHandlerState)->stop(); }

void TaskManager::showBlackScreen()
{
    common::EarlyLogI(EARLYMAIN_TAG, "TaskManager::showBlackScreen() requested");
    mTaskMap.at(mScreenHandlerState)->stop();
    mScreenHandlerState = DISPLAY_BLACK_SCREEN;
    mTaskMap.at(DISPLAY_BLACK_SCREEN)->start();
}

void TaskManager::showSplash()
{
    common::EarlyLogI(EARLYMAIN_TAG, "TaskManager::showSplash() requested");
    mTaskMap.at(mScreenHandlerState)->stop();
    mScreenHandlerState = DISPLAY_SPLASH;
    mTaskMap.at(DISPLAY_SPLASH)->start();
}

void TaskManager::showSplashLastFrame()
{
    common::EarlyLogI(EARLYMAIN_TAG, "TaskManager::showSplashLastFrame() requested");
    mTaskMap.at(mScreenHandlerState)->stop();
    mScreenHandlerState = DISPLAY_SPLASH_LAST_FRAME;
    mTaskMap.at(DISPLAY_SPLASH_LAST_FRAME)->start();
}

void TaskManager::showStartupAnimation()
{
    common::EarlyLogI(EARLYMAIN_TAG, "TaskManager::showStartupAnimation() requested");
    mTaskMap.at(mScreenHandlerState)->stop();
    mScreenHandlerState = DISPLAY_ANIMATION;
    mTaskMap.at(DISPLAY_ANIMATION)->start();
}

void TaskManager::stopDisplaying()
{
    common::EarlyLogI(EARLYMAIN_TAG, "TaskManager::stopDisplaying() requested");
    mTaskMap.at(mScreenHandlerState)->stop();
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
