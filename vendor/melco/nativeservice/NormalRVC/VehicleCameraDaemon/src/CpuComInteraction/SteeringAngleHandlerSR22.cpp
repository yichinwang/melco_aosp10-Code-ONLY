/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SteeringAngleHandlerSR22.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

/**
 * Constants for tracking SteeringAngle.
 */
const common::CpuCommand STEERING_ANGLE{0xF9, 0x10};
const common::CpuCommand STEERING_ANGLE_NOTIFICATION{0xF9, 0x90};
const size_t STEERING_ANGLE_SIZE = 2;
const uint16_t SNA_STEERING_ANGLE = 0x3FFFu;  // = 16383
const uint8_t STEERING_ANGLE_HIGH_BYTE_POSITION = 0;
const uint8_t STEERING_ANGLE_LOW_BYTE_POSITION = 1;

const common::CpuCommand& SteeringAngleHandlerSR22::getCommand() const
{
    return STEERING_ANGLE_NOTIFICATION;
}

const common::CpuCommand& SteeringAngleHandlerSR22::getRequestCommand() const
{
    return STEERING_ANGLE;
}

bool SteeringAngleHandlerSR22::process(const std::vector<uint8_t>& payload)
{
    bool status{true};

    uint16_t result = SNA_STEERING_ANGLE;

    if (payload.size() < STEERING_ANGLE_SIZE) {
        status = false;
    }
    else {
        uint8_t highVal = payload[STEERING_ANGLE_HIGH_BYTE_POSITION];
        uint8_t lowVal = payload[STEERING_ANGLE_LOW_BYTE_POSITION];
        uint16_t resultAngle = (highVal << 8) + lowVal;

        if (resultAngle <= SNA_STEERING_ANGLE) {
            result = resultAngle;
        }
        else {
            status = false;
        }
    }

    notifyListeners<&ISteeringAngleListener::onSteeringAngleNotified>(result);

    return status;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
