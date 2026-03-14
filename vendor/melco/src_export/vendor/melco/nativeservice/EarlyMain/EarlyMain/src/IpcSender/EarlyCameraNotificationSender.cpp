/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyCameraNotificationSender.h"

#include <EarlyLog.h>
#include <LogConstants.h>
#include <Message.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

EarlyCameraNotificationSender::EarlyCameraNotificationSender(IRawMessageSender& rawMessageSender,
                                                             IClientIdProvider& clientProvider)
    : mRawMessageSender{rawMessageSender}
    , mClientIdProvider{clientProvider}
{
}

void EarlyCameraNotificationSender::rvcOn() { sendEvent(common::OutEarlyMainEvent::rvcOn); }

void EarlyCameraNotificationSender::rvcOff() { sendEvent(common::OutEarlyMainEvent::rvcOff); }

void EarlyCameraNotificationSender::terminateEarlyCamera()
{
    sendEvent(common::OutEarlyMainEvent::terminateEarlyCamera);
}

void EarlyCameraNotificationSender::sendEvent(common::OutEarlyMainEvent event)
{
    using com::mitsubishielectric::ahu::common::Message;

    common::EarlyLogI(EARLYMAIN_TAG, "EARLYMAIN_EVENT[EMAIN->EARLYCAMERA]: sending %s",
                      common::outEarlyMainEventToStr(event));

    Message<common::OutEarlyMainEvent> msgToSend{event};
    mRawMessageSender.send(mClientIdProvider.getClientId(ClientType::EarlyCamera),
                           msgToSend.serialize());
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
