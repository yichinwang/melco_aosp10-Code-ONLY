/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "UniqueSignalCriteria.h"
#include "ChangeRequestData.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

auto UniqueSignalCriteria::updateState(const ChangeRequestData& changeRequestData) -> void
{
    mSendingEligible = !mSignalIds.insert(changeRequestData.mSignalId).second;
}

auto UniqueSignalCriteria::isSendingEligible() -> bool { return mSendingEligible; }

auto UniqueSignalCriteria::clearState() -> void
{
    mSendingEligible = false;
    mSignalIds.clear();
}

auto UniqueSignalCriteria::resetState(const ChangeRequestData& changeRequestData) -> void
{
    mSendingEligible = false;
    mSignalIds.clear();
    mSignalIds.insert(changeRequestData.mSignalId);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
