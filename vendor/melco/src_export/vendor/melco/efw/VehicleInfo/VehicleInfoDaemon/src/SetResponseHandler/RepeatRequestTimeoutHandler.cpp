/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RepeatRequestTimeoutHandler.h"
#include "IChangeMessageSender.h"
#include "IReceivedMsgsAwaitingSending.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

RepeatRequestTimeoutHandler::RepeatRequestTimeoutHandler(
    IReceivedMsgsAwaitingSending& receivedMsgsAwaitingSending,
    IChangeMessageSender& changeMessageSender)
    : mReceivedMsgsAwaitingSending{receivedMsgsAwaitingSending}
    , mChangeMessageSender{changeMessageSender}
{
}

auto RepeatRequestTimeoutHandler::operator()() -> void
{
    auto messages = mReceivedMsgsAwaitingSending.extractMsgsToSend();

    for (auto& msg : messages) {
        mChangeMessageSender.sendMsg(std::move(msg));
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
