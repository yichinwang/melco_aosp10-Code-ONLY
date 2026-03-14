/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <InBootdEvent.h>
#include <OutBootdEvent.h>

#include <unordered_map>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace common {

static const std::unordered_map<InBootdEvent, const char*> inBootdEventToStrMap = {
    {InBootdEvent::earlyHmiSubscribed, "earlyHmiSubscribed"},
    {InBootdEvent::notifyEarlyHmiReady, "notifyEarlyHmiReady"},
    {InBootdEvent::disclaimerReadyToEnd, "disclaimerReadyToEnd"},
    {InBootdEvent::splashscreenReadyToEnd, "splashscreenReadyToEnd"},
    {InBootdEvent::shutdownScreenDisplayEnd, "shutdownScreenDisplayEnd"},
    {InBootdEvent::vpsReady, "vpsReady"},
    {InBootdEvent::endEarlyHmi, "endEarlyHmi"},
    {InBootdEvent::forcedCompletionEarlyServices, "forcedCompletionEarlyServices"},
    {InBootdEvent::cameraDaemonSubscribed, "cameraDaemonSubscribed"},
    {InBootdEvent::cameraReady, "cameraReady"},
    {InBootdEvent::rvcDisplayCompleted, "rvcDisplayCompleted"},
    {InBootdEvent::rvcCancelation, "rvcCancelation"},
    {InBootdEvent::displayShutdownAnimationRequest, "displayShutdownAnimationRequest"},
    {InBootdEvent::cancelShutdownAnimationRequest, "cancelShutdownAnimationRequest"},
    {InBootdEvent::switchOnStatus_true, "switchOnStatus_true"},
    {InBootdEvent::switchOnStatus_false, "switchOnStatus_false"},
    {InBootdEvent::userStatus_on, "userStatus_on"},
    {InBootdEvent::userStatus_off, "userStatus_off"},
    {InBootdEvent::earlyServicesFinished, "earlyServicesFinished"},
    {InBootdEvent::earlyServicesFinishedStartupAnimDisplayed,
     "earlyServicesFinishedStartupAnimDisplayed"},
    {InBootdEvent::earlyServicesFinishedStartupAndSplash, "earlyServicesFinishedStartupAndSplash"},
    {InBootdEvent::earlyCamera_On, "earlyCamera_On"},
    {InBootdEvent::earlyCamera_Off, "earlyCamera_Off"},
    {InBootdEvent::surfaceflingerAvaliable, "surfaceflingerAvaliable"},
    {InBootdEvent::earlyMainWaitingTimeout, "earlyMainWaitingTimeout"},
    {InBootdEvent::commonTermination, "commonTermination"},
};

static const std::unordered_map<OutBootdEvent, const char*> outBootdEventToStrMap = {
    {OutBootdEvent::displayHmiViaEarlyDrm, "displayHmiViaEarlyDrm"},
    {OutBootdEvent::displayHmiViaSurfaceflinger, "displayHmiViaSurfaceflinger"},
    {OutBootdEvent::showStartupAnimationViaEarlyDrm, "showStartupAnimationViaEarlyDrm"},
    {OutBootdEvent::showStartupAnimationViaSurfaceflinger, "showStartupAnimationViaSurfaceflinger"},
    {OutBootdEvent::displaySplashScreenViaSurfaceflinger, "displaySplashScreenViaSurfaceflinger"},
    {OutBootdEvent::displayDisclaimerViaEarlyDrm, "displayDisclaimerViaEarlyDrm"},
    {OutBootdEvent::displayDisclaimerWithAcceptButtonViaEarlyDrm,
     "displayDisclaimerWithAcceptButtonViaEarlyDrm"},
    {OutBootdEvent::displayDisclaimerViaSurfaceflinger, "displayDisclaimerViaSurfaceflinger"},
    {OutBootdEvent::displayDisclaimerWithAcceptButtonViaSurfaceflinger,
     "displayDisclaimerWithAcceptButtonViaSurfaceflinger"},
    {OutBootdEvent::displayTouchViaEarlyDrm, "displayTouchViaEarlyDrm"},
    {OutBootdEvent::displayTouchViaSurfaceflinger, "displayTouchViaSurfaceflinger"},
    {OutBootdEvent::hideTouchScreen, "hideTouchScreen"},
    {OutBootdEvent::showBlackScreenViaEarlyDrm, "showBlackScreenViaEarlyDrm"},
    {OutBootdEvent::showBlackScreenViaSurfaceflinger, "showBlackScreenViaSurfaceflinger"},
    {OutBootdEvent::showShutdownAnimationViaEarlyDrm, "showShutdownAnimationViaEarlyDrm"},
    {OutBootdEvent::showShutdownAnimationViaSurfaceflinger,
     "showShutdownAnimationViaSurfaceflinger"},
    {OutBootdEvent::cancelShutdownAnimation, "cancelShutdownAnimation"},
    {OutBootdEvent::showAcceptButton, "showAcceptButton"},
    {OutBootdEvent::finishRole, "finishRole"},
    {OutBootdEvent::endScreen, "endScreen"},
    {OutBootdEvent::switchCameraRole, "switchCameraRole"},
    {OutBootdEvent::switchRoleOfTouchControl, "switchRoleOfTouchControl"},
};

const char* inBootdEventToStr(InBootdEvent event)
{
    const char* eventName = "UNKNOWN";

    if (inBootdEventToStrMap.count(event)) {
        eventName = inBootdEventToStrMap.at(event);
    }

    return eventName;
}

const char* outBootdEventToStr(OutBootdEvent event)
{
    const char* eventName = "UNKNOWN";

    if (outBootdEventToStrMap.count(event)) {
        eventName = outBootdEventToStrMap.at(event);
    }

    return eventName;
}

}  // namespace common
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
