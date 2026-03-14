/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include <climits>

#include "ChangeSignalBuilder.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

inline uint8_t to_uint8_t(unsigned long cast) { return static_cast<uint8_t>(cast); }

std::vector<uint8_t> ChangeSignalBuilder::build(const std::vector<uint8_t>& data, uint16_t signalId)
{
    std::vector<uint8_t> signal;
    signal.reserve(3 + data.size());
    signal.insert(signal.end(),
                  {to_uint8_t(signalId >> 8), to_uint8_t(signalId), to_uint8_t(data.size())});
    signal.insert(signal.end(), data.rbegin(), data.rend());
    return signal;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
