/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GpioControl.h"

#include "IGpio.h"

#include "EpmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

GpioControl::GpioControl(IGpio& gpio)
    : mGpio{gpio}
{
}

void GpioControl::setHigh()
{
    MLOGI(LogId::GpioControl_setHigh_attemptToSet, mGpio.getPath().c_str());
    if (mGpio.get() == GPIO_LOW) {
        MLOGI(LogId::GpioControl_setHigh_setting, mGpio.getPath().c_str());
        mGpio.set(GPIO_HIGH);
    }
    else {
        MLOGI(LogId::GpioControl_setHigh_alreadySet, mGpio.getPath().c_str());
    }
}

void GpioControl::setLow()
{
    MLOGI(LogId::GpioControl_setLow_attemptToSet, mGpio.getPath().c_str());
    if (mGpio.get() == GPIO_HIGH) {
        MLOGI(LogId::GpioControl_setLow_setting, mGpio.getPath().c_str());
        mGpio.set(GPIO_LOW);
    }
    else {
        MLOGI(LogId::GpioControl_setLow_alreadySet, mGpio.getPath().c_str());
    }
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
