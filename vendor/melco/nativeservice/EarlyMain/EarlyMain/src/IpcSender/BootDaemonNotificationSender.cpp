/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootDaemonNotificationSender.h"

#include <EarlyLog.h>
#include <LogConstants.h>
#include <Message.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

BootDaemonNotificationSender::BootDaemonNotificationSender(IRawMessageSender& rawMessageSender,
                                                           IClientIdProvider& clientIdProvider)
    : mRawMessageSender{rawMessageSender}
    , mClientIdProvider{clientIdProvider}
{
}

void BootDaemonNotificationSender::earlyServicesFinished()
{
    sendEvent(common::OutEarlyMainEvent::earlyServicesFinished);
}

void BootDaemonNotificationSender::earlyServicesFinishedStartupAndSplash()
{
    sendEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash);
}

void BootDaemonNotificationSender::earlyServicesFinishedStartupAnimDisplayed()
{
    sendEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAnimDisplayed);
}

void BootDaemonNotificationSender::sendEvent(common::OutEarlyMainEvent event)
{
    using com::mitsubishielectric::ahu::common::Message;

    common::EarlyLogI(EARLYMAIN_TAG, "EARLYMAIN_EVENT[EMAIN->BOOTD]: sending %s",
                      common::outEarlyMainEventToStr(event));

    Message<common::OutEarlyMainEvent> msgToSend{event};
    mRawMessageSender.send(mClientIdProvider.getClientId(ClientType::BootDaemon),
                           msgToSend.serialize());
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
