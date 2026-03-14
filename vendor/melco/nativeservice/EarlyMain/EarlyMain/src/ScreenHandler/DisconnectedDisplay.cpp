/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DisconnectedDisplay.h"
#include <EarlyLog.h>
#include <LogConstants.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

DisconnectedDisplay::DisconnectedDisplay(IEventReceiver& eventReceiver)
    : mEventReceiver{eventReceiver}
{
}

void DisconnectedDisplay::showBlackScreen()
{
    common::EarlyLogI(
        EARLYMAIN_TAG,
        "DisconnectedDisplay::showBlackScreen() DRM not initialized. Cannot show black screen");
    mEventReceiver.onEventReceived(common::InEarlyMainEvent::blackScreenDisplayed);
}

void DisconnectedDisplay::showSplash()
{
    common::EarlyLogI(EARLYMAIN_TAG,
                      "DisconnectedDisplay::showSplash() DRM not initialized. Cannot show splash");
    mEventReceiver.onEventReceived(common::InEarlyMainEvent::splashTimeout);
}

void DisconnectedDisplay::showSplashLastFrame()
{
    common::EarlyLogI(EARLYMAIN_TAG, "DisconnectedDisplay::showSplashLastFrame() DRM not "
                                     "initialized. Cannot show splash last frame");
    mEventReceiver.onEventReceived(common::InEarlyMainEvent::splashTimeout);
}

void DisconnectedDisplay::showStartupAnimation()
{
    common::EarlyLogI(EARLYMAIN_TAG, "DisconnectedDisplay::showStartupAnimation() DRM not "
                                     "initialized. Cannot show start up animation");
    mEventReceiver.onEventReceived(common::InEarlyMainEvent::startupAnimationDisplayed);
}

void DisconnectedDisplay::freeDisplayResources()
{
    common::EarlyLogI(
        EARLYMAIN_TAG,
        "DisconnectedDisplay::freeDisplayResources() DRM not initialized. Nothing to free");
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
