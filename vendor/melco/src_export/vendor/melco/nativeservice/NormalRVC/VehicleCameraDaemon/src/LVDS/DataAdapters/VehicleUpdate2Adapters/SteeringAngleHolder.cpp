/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SteeringAngleHolder.h"
#include "Base/CameraDaemonConstants.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

SteeringAngleHolder::SteeringAngleHolder()
    : mSteeringAngle(SNA_STEERING_ANGLE)
{
}

uint16_t SteeringAngleHolder::getSteeringAngle() const { return mSteeringAngle; }

void SteeringAngleHolder::onSteeringAngleNotified(uint16_t steeringAngleValue)
{
    mSteeringAngle = steeringAngleValue;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
