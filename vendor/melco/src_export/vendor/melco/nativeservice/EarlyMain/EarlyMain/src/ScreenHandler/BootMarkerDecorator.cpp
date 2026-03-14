/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootMarkerDecorator.h"

#include <LogKpi.h>

namespace libcommon = com::mitsubishielectric::ahu::common;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

BootMarkerDecorator::BootMarkerDecorator(IScreenHandler& screenHandler)
    : mScreenHandler{screenHandler}
{
}

void BootMarkerDecorator::showBlackScreen() { mScreenHandler.showBlackScreen(); }

void BootMarkerDecorator::showSplash()
{
    libcommon::printMarker("EarlyMain - showSplash");
    mScreenHandler.showSplash();
}

void BootMarkerDecorator::showSplashLastFrame()
{
    libcommon::printMarker("EarlyMain - showSplashLastFrame");
    mScreenHandler.showSplashLastFrame();
}

void BootMarkerDecorator::showStartupAnimation()
{
    libcommon::printMarker("EarlyMain - showStartupAnimation");
    mScreenHandler.showStartupAnimation();
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
