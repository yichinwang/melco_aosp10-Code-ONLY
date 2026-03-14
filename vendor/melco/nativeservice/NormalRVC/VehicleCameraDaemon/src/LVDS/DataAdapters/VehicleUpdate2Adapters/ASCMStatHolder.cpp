/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ASCMStatHolder.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

ASCMStatHolder::ASCMStatHolder()
    : mAirSuspensionStatus(EAirSuspensionStatus::SNA)
{
}

EAirSuspensionStatus ASCMStatHolder::getASCMStat() const { return mAirSuspensionStatus; }

void ASCMStatHolder::onAirSuspensionStatusNotified(EAirSuspensionStatus airSuspensionStatus)
{
    mAirSuspensionStatus = airSuspensionStatus;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
