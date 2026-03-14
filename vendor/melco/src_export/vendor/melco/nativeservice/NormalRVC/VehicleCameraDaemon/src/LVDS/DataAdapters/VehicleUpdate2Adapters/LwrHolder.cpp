/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LwrHolder.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
uint16_t SNA_VALUE{0x3FFF};
}

LwrHolder::LwrHolder()
    : mLws{SNA_VALUE}
{
}

uint16_t LwrHolder::getLwr() const { return mLws; }

void LwrHolder::onSteeringAngleNotified(uint16_t steeringAngleValue) { mLws = steeringAngleValue; }

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
