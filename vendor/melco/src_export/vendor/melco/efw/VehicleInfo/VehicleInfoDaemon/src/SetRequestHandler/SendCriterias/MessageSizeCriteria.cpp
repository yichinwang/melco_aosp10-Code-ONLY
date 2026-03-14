/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MessageSizeCriteria.h"
#include "ChangeRequestData.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

MessageSizeCriteria::MessageSizeCriteria(uint16_t messageSize)
    : mMaxMessageSize{messageSize}
    , mMessageSize{0}
{
}

auto MessageSizeCriteria::updateState(const ChangeRequestData& changeRequestData) -> void
{
    mMessageSize += static_cast<uint16_t>(changeRequestData.mData.size());
}

auto MessageSizeCriteria::isSendingEligible() -> bool { return mMessageSize >= mMaxMessageSize; }

auto MessageSizeCriteria::clearState() -> void { mMessageSize = 0; }

auto MessageSizeCriteria::resetState(const ChangeRequestData& changeRequestData) -> void
{
    mMessageSize = static_cast<uint16_t>(changeRequestData.mData.size());
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
