/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LVDS/DataAdapters/VehicleUpdate2Adapters/ReverseGearStatusHolder.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

ReverseGearStatusHolder::ReverseGearStatusHolder()
    : mReverseGearStatus(EReverseGearStatus::SNA)
{
}

EReverseGearStatus ReverseGearStatusHolder::getReverseGearStatus() const
{
    return mReverseGearStatus;
}

void ReverseGearStatusHolder::onReverseGearStatusNotified(EReverseGearStatus reverseGearStatus)
{
    mReverseGearStatus = reverseGearStatus;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
