/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ReverseStatusAdapter.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

ReverseStatusAdapter::ReverseStatusAdapter()
    : mReverseStatus(EReverseStatus::NOT_ACTIVE)
{
}

EReverseStatus ReverseStatusAdapter::getReverseStatus() const { return mReverseStatus; }

void ReverseStatusAdapter::onReverseGearStatusNotified(EReverseGearStatus reverseGearStatus)
{
    auto result{EReverseStatus::NOT_ACTIVE};
    if (reverseGearStatus == EReverseGearStatus::INSERTED) {
        result = EReverseStatus::ACTIVE;
    }

    mReverseStatus = result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com