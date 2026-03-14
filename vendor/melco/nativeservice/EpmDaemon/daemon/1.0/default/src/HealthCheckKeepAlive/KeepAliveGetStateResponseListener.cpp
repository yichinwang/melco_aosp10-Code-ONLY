/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "KeepAliveGetStateResponseListener.h"
#include "LinkStatusNotifier.h"

#include "Defs.h"
#include "EGetStateError.h"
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

KeepAliveGetStateResponseListener::KeepAliveGetStateResponseListener(
    ILinkStateChangeListener& notifier)
    : mLinkStatusNotifier{notifier}
{
}

void KeepAliveGetStateResponseListener::onGetStateResponse(uint16_t, ELinkState response)
{
    mLinkStatusNotifier.onLinkStateChange(response);
}

void KeepAliveGetStateResponseListener::onGetStateTimeout(uint16_t sequenceId)
{
    MLOGW(LogId::KeepAliveGetStateResponseListener_onGetStateTimeout, sequenceId);
    mLinkStatusNotifier.onLinkStateChange(ELinkState::LINK_DOWN);
}

void KeepAliveGetStateResponseListener::onGetStateError(uint16_t sequenceId, EGetStateError error)
{
    MLOGW(LogId::KeepAliveGetStateResponseListener_onGetStateError, sequenceId,
          toString(error).c_str());
    mLinkStatusNotifier.onLinkStateChange(ELinkState::LINK_DOWN);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
