/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EndpointPowerControl.h"

#include "IGpioControl.h"

#include <thread>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

EndpointPowerControl::EndpointPowerControl(IGpioControl& loopbackGpioControl,
                                           IGpioControl& hwResetGpioControl,
                                           IGpioControl& vbusGpioControl)
    : mLoopbackGpioControl{loopbackGpioControl}
    , mHwResetGpioControl{hwResetGpioControl}
    , mVbusGpioControl{vbusGpioControl}
{
}

void EndpointPowerControl::enableEndpoint()
{
    mLoopbackGpioControl.setHigh();
    mHwResetGpioControl.setHigh();
    mVbusGpioControl.setHigh();
}

void EndpointPowerControl::disableEndpoint()
{
    mHwResetGpioControl.setLow();
    // Do we need to set other GPIOs to LOW here?
}

void EndpointPowerControl::resetEndpoint()
{
    using namespace std::chrono_literals;

    // Do we need to do this in separate thread?

    constexpr auto WAIT_FOR_RESET = 1ms;

    mHwResetGpioControl.setLow();

    std::this_thread::sleep_for(WAIT_FOR_RESET);

    mHwResetGpioControl.setHigh();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
