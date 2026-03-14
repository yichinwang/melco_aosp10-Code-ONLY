/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <InEarlyMainEvent.h>
#include <OutEarlyMainEvent.h>

#include <unordered_map>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace common {

static const std::unordered_map<InEarlyMainEvent, const char*> inEarlyMainEventToSrtMap = {
    {InEarlyMainEvent::bootDaemonSubscribed, "bootDaemonSubscribed"},
    {InEarlyMainEvent::bootDaemonReady, "bootDaemonReady"},
    {InEarlyMainEvent::terminationRequest, "terminationRequest"},
    {InEarlyMainEvent::earlyCameraSubscribed, "earlyCameraSubscribed"},
    {InEarlyMainEvent::earlyCameraReady, "earlyCameraReady"},
    {InEarlyMainEvent::earlyCameraFinished, "earlyCameraFinished"},
    {InEarlyMainEvent::userStatus_On, "userStatus_On"},
    {InEarlyMainEvent::userStatus_Off, "userStatus_Off"},
    {InEarlyMainEvent::reverseGear_On, "reverseGear_On"},
    {InEarlyMainEvent::reverseGear_Off, "reverseGear_Off"},
    {InEarlyMainEvent::splashTimeout, "splashTimeout"},
    {InEarlyMainEvent::startupAnimationDisplayed, "startupAnimationDisplayed"},
};

static const std::unordered_map<OutEarlyMainEvent, const char*> OutEarlyMainEventToSrtMap = {
    {OutEarlyMainEvent::earlyServicesFinished, "earlyServicesFinished"},
    {OutEarlyMainEvent::earlyServicesFinishedStartupAnimDisplayed,
     "earlyServicesFinishedStartupAnimDisplayed"},
    {OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash,
     "earlyServicesFinishedStartupAndSplash"},
    {OutEarlyMainEvent::rvcOn, "rvcOn"},
    {OutEarlyMainEvent::rvcOff, "rvcOff"},
    {OutEarlyMainEvent::terminateEarlyCamera, "terminateEarlyCamera"},
};

const char* inEarlyMainEventToStr(InEarlyMainEvent event)
{
    const char* eventName = "UNKNOWN";

    if (inEarlyMainEventToSrtMap.count(event)) {
        eventName = inEarlyMainEventToSrtMap.at(event);
    }

    return eventName;
}

const char* outEarlyMainEventToStr(OutEarlyMainEvent event)
{
    const char* eventName = "UNKNOWN";

    if (OutEarlyMainEventToSrtMap.count(event)) {
        eventName = OutEarlyMainEventToSrtMap.at(event);
    }

    return eventName;
}

}  // namespace common
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
