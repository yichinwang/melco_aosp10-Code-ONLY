/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyHmiNotificationSender.h"

#include <BootDaemonLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using common::OutBootdEvent;

EarlyHmiNotificationSender::EarlyHmiNotificationSender(IRawMessageSender& rawMessageSender,
                                                       IClientIdProvider& clientIdProvider)
    : mRawMessageSender{rawMessageSender}
    , mClientIdProvider{clientIdProvider}
{
}

void EarlyHmiNotificationSender::displayHmiViaEarlyDrm()
{
    sendEvent(OutBootdEvent::displayHmiViaEarlyDrm);
}
void EarlyHmiNotificationSender::displayHmiViaSurfaceflinger()
{
    sendEvent(OutBootdEvent::displayHmiViaSurfaceflinger);
}
void EarlyHmiNotificationSender::showStartupAnimationViaEarlyDrm()
{
    sendEvent(OutBootdEvent::showStartupAnimationViaEarlyDrm);
}
void EarlyHmiNotificationSender::showStartupAnimationViaSurfaceflinger()
{
    sendEvent(OutBootdEvent::showStartupAnimationViaSurfaceflinger);
}
void EarlyHmiNotificationSender::displaySplashScreenViaSurfaceflinger()
{
    sendEvent(OutBootdEvent::displaySplashScreenViaSurfaceflinger);
}
void EarlyHmiNotificationSender::displayDisclaimerViaEarlyDrm()
{
    sendEvent(OutBootdEvent::displayDisclaimerViaEarlyDrm);
}
void EarlyHmiNotificationSender::displayDisclaimerWithAcceptButtonViaEarlyDrm()
{
    sendEvent(OutBootdEvent::displayDisclaimerWithAcceptButtonViaEarlyDrm);
}
void EarlyHmiNotificationSender::displayDisclaimerViaSurfaceflinger()
{
    sendEvent(OutBootdEvent::displayDisclaimerViaSurfaceflinger);
}
void EarlyHmiNotificationSender::displayDisclaimerWithAcceptButtonViaSurfaceflinger()
{
    sendEvent(OutBootdEvent::displayDisclaimerWithAcceptButtonViaSurfaceflinger);
}
void EarlyHmiNotificationSender::displayTouchViaEarlyDrm()
{
    sendEvent(OutBootdEvent::displayTouchViaEarlyDrm);
}
void EarlyHmiNotificationSender::displayTouchViaSurfaceflinger()
{
    sendEvent(OutBootdEvent::displayTouchViaSurfaceflinger);
}

void EarlyHmiNotificationSender::hideTouchScreen() { sendEvent(OutBootdEvent::hideTouchScreen); }
void EarlyHmiNotificationSender::showBlackScreenViaEarlyDrm()
{
    sendEvent(OutBootdEvent::showBlackScreenViaEarlyDrm);
}
void EarlyHmiNotificationSender::showBlackScreenViaSurfaceflinger()
{
    sendEvent(OutBootdEvent::showBlackScreenViaSurfaceflinger);
}
void EarlyHmiNotificationSender::showShutdownAnimationViaEarlyDrm()
{
    sendEvent(OutBootdEvent::showShutdownAnimationViaEarlyDrm);
}
void EarlyHmiNotificationSender::showShutdownAnimationViaSurfaceflinger()
{
    sendEvent(OutBootdEvent::showShutdownAnimationViaSurfaceflinger);
}
void EarlyHmiNotificationSender::cancelShutdownAnimation()
{
    sendEvent(OutBootdEvent::cancelShutdownAnimation);
}
void EarlyHmiNotificationSender::showAcceptButton() { sendEvent(OutBootdEvent::showAcceptButton); }
void EarlyHmiNotificationSender::finishRole() { sendEvent(OutBootdEvent::finishRole); }
void EarlyHmiNotificationSender::endScreen() { sendEvent(OutBootdEvent::endScreen); }

void EarlyHmiNotificationSender::sendEvent(OutBootdEvent event)
{
    MLOGI(LogFuncId::BOOTD, LogId::EarlyHmiNotificationSender_sendEvent,
          common::outBootdEventToStr(event));

    mRawMessageSender.send(mClientIdProvider.getClientId(ClientType::EarlyHmi), event);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
