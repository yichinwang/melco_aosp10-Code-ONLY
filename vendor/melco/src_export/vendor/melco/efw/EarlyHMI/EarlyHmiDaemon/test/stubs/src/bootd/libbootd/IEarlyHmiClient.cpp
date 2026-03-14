/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IEarlyHmiClient.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace lib {

int IEarlyHmiClient::notifyEarlyHmiReadyCounter = 0;
int IEarlyHmiClient::disclaimerIsReadyToEndCounter = 0;
int IEarlyHmiClient::splashScreenDisplayEndCounter = 0;
int IEarlyHmiClient::shutdownScreenDisplayEndCounter = 0;

void IEarlyHmiClient::notifyEarlyHmiReady() { notifyEarlyHmiReadyCounter++; }
void IEarlyHmiClient::disclaimerIsReadyToEnd() { disclaimerIsReadyToEndCounter++; }
void IEarlyHmiClient::splashScreenDisplayEnd() { splashScreenDisplayEndCounter++; }
void IEarlyHmiClient::shutdownScreenDisplayEnd() { shutdownScreenDisplayEndCounter++; }

int IEarlyHmiClient::getNotifyEarlyHmiReadyCounter() { return notifyEarlyHmiReadyCounter; }
int IEarlyHmiClient::getDisclaimerIsReadyToEndCounter() { return disclaimerIsReadyToEndCounter; }
int IEarlyHmiClient::getSplashScreenDisplayEndCounter() { return splashScreenDisplayEndCounter; }
int IEarlyHmiClient::getShutdownScreenDisplayEndCounter()
{
    return shutdownScreenDisplayEndCounter;
}

void IEarlyHmiClient::resetCounters()
{
    notifyEarlyHmiReadyCounter = 0;
    disclaimerIsReadyToEndCounter = 0;
    splashScreenDisplayEndCounter = 0;
    shutdownScreenDisplayEndCounter = 0;
}

}  // namespace lib
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
