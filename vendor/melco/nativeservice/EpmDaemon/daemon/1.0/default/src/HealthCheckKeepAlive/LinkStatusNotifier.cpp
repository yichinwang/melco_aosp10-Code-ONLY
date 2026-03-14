/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LinkStatusNotifier.h"
#include "ResultNotifier.h"

#include "ELinkState.h"
#include "EpmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

LinkStatusNotifier::LinkStatusNotifier(IResultNotifier& notifier)
    : mResultNotifier{notifier}
    , mState{ELinkState::LINK_DOWN}
{
}

void LinkStatusNotifier::onLinkStateChange(ELinkState linkState)
{
    if (mState != linkState) {
        MLOGD(LogId::LinkStatusNotifier_onLinkStateChange, static_cast<uint8_t>(mState),
              static_cast<uint8_t>(linkState));
        mState = linkState;
        mResultNotifier.onLinkStatusChanged(mState != ELinkState::LINK_DOWN);
    }
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
