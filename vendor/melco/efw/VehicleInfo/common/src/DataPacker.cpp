/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DataPacker.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace common {

union Float {
    float mValue;
    uint8_t mBytes[sizeof(mValue)];
};

union Int {
    int32_t mValue;
    uint8_t mBytes[sizeof(mValue)];
};

union Int64 {
    int64_t mValue;
    uint8_t mBytes[sizeof(mValue)];
};

auto DataPacker::pack(int32_t value) -> std::vector<uint8_t>
{
    std::vector<uint8_t> result;
    const auto size{sizeof(value)};
    const Int tmpValue{value};

    for (size_t i = 0; i < size; i++) {
        result.push_back(tmpValue.mBytes[i]);
    }

    return result;
}

auto DataPacker::pack(int64_t value) -> std::vector<uint8_t>
{
    std::vector<uint8_t> result;
    const auto size{sizeof(value)};
    const Int64 tmpValue{value};

    for (size_t i = 0; i < size; i++) {
        result.push_back(tmpValue.mBytes[i]);
    }

    return result;
}

auto DataPacker::pack(float value) -> std::vector<uint8_t>
{
    std::vector<uint8_t> result;
    const Float tmpValue{value};
    const auto size{sizeof(float)};

    for (size_t i = 0; i < size; i++) {
        result.push_back(tmpValue.mBytes[i]);
    }

    return result;
}

auto DataPacker::unpack(const std::vector<uint8_t>& src, int32_t& dst) -> bool
{
    const bool valid{(!src.empty() && (src.size() == sizeof(dst)))};

    if (valid) {
        Int tmpValue;
        const auto size = src.size();
        for (size_t i = 0; i < size; i++) {
            tmpValue.mBytes[i] = src.at(i);
        }
        dst = tmpValue.mValue;
    }

    return valid;
}

auto DataPacker::unpack(const std::vector<uint8_t>& src, int64_t& dst) -> bool
{
    const bool valid{(!src.empty() && (src.size() == sizeof(dst)))};

    if (valid) {
        Int64 tmpValue;
        const auto size = src.size();
        for (size_t i = 0; i < size; i++) {
            tmpValue.mBytes[i] = src.at(i);
        }
        dst = tmpValue.mValue;
    }

    return valid;
}

auto DataPacker::unpack(const std::vector<uint8_t>& src, float& dst) -> bool
{
    const bool valid{(!src.empty() && (src.size() == sizeof(dst)))};

    if (valid) {
        Float tmpValue;
        const auto size = src.size();
        for (size_t i = 0; i < size; i++) {
            tmpValue.mBytes[i] = src.at(i);
        }
        dst = tmpValue.mValue;
    }

    return valid;
}

}  // namespace common
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
