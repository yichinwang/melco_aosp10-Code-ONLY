/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GpioUnit.h"

#include "IGpio.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

GpioUnit::GpioUnit(IGpio& loopbackGpio, IGpio& hwResetGpio, IGpio& vbusGpio)
    : mLoopbackGpio{loopbackGpio}
    , mHwResetGpio{hwResetGpio}
    , mVbusGpio{vbusGpio}
    , mLoopbackGpioControl{mLoopbackGpio}
    , mHwResetGpioControl{mHwResetGpio}
    , mVbusGpioControl{mVbusGpio}
    , mEndpointPowerControl{mLoopbackGpioControl, mHwResetGpioControl, mVbusGpioControl}
{
}

IEndpointPowerControl& GpioUnit::getEndpointPowerControl() { return mEndpointPowerControl; }

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
