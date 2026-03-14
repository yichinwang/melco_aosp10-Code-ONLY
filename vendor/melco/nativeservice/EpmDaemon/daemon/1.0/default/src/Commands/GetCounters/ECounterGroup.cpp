/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ECounterGroup.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

ECounterGroup getCounterGroup(uint16_t descriptorType)
{
    ECounterGroup group;
    if (descriptorType == static_cast<uint16_t>(ECounterGroup::STREAM_INPUT)) {
        group = ECounterGroup::STREAM_INPUT;
    }
    else if (descriptorType == static_cast<uint16_t>(ECounterGroup::CLOCK_DOMAIN)) {
        group = ECounterGroup::CLOCK_DOMAIN;
    }
    else if (descriptorType == static_cast<uint16_t>(ECounterGroup::AVB_INTERFACE)) {
        group = ECounterGroup::AVB_INTERFACE;
    }
    else {
        group = ECounterGroup::UNKNOWN;
    }
    return group;
}

std::string toString(ECounterGroup group)
{
    std::string result;
    switch (group) {
    case ECounterGroup::STREAM_INPUT:
        result = "STREAM_INPUT";
        break;
    case ECounterGroup::CLOCK_DOMAIN:
        result = "CLOCK_DOMAIN";
        break;
    case ECounterGroup::AVB_INTERFACE:
        result = "AVB_INTERFACE";
        break;
    default:
        result = "UNKNOWN";
        break;
    }
    return result;
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
