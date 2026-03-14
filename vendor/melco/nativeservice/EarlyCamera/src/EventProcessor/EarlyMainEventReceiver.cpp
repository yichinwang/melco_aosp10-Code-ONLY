/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EventProcessor/EarlyMainEventReceiver.h"
#include "Log/LogConstants.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

EarlyMainEventReceiver::EarlyMainEventReceiver() {}

EarlyMainEventReceiver::~EarlyMainEventReceiver() {}

void EarlyMainEventReceiver::rvcOff()
{
    EarlyLogI("EarlyMainEventReceiver::RvcOff event received");
    notifyListeners<&IEarlyMainEventListener::onEarlyMainEvent>(EEarlyMainEvent::RvcOff);
}

void EarlyMainEventReceiver::rvcOn()
{
    EarlyLogI("EarlyMainEventReceiver::RvcOn event received");
    notifyListeners<&IEarlyMainEventListener::onEarlyMainEvent>(EEarlyMainEvent::RvcOn);
}

void EarlyMainEventReceiver::terminateEarlyCamera()
{
    EarlyLogI("EarlyMainEventReceiver::Terminate event received");
    notifyListeners<&IEarlyMainEventListener::onEarlyMainEvent>(EEarlyMainEvent::Terminate);
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
