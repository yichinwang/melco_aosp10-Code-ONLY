/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Utils.h"

#include <cstdint>
#include <sstream>
#include <string>

namespace vendor {
namespace hardware {
namespace automotive {
namespace vehicle {
namespace V1_0 {

std::string toString(const std::vector<uint8_t>& data)
{
    std::stringstream ss;
    for (const auto& item : data) {
        ss << std::hex << static_cast<int>(item) << " ";
    }

    return ss.str();
}

}  // namespace V1_0
}  // namespace vehicle
}  // namespace automotive
}  // namespace hardware
}  // namespace vendor
