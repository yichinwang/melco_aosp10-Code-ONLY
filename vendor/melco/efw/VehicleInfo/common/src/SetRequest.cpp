/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SetRequest.h"
#include <Pack.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace common {

std::vector<uint8_t> toByteArray(const SetRequest& sr)
{
    using com::mitsubishielectric::ahu::common::pack;
    const auto rawRequest =
        pack(sr.mRequestId, std::vector<uint8_t>{std::cbegin(sr.mKey), std::cend(sr.mKey)},
             sr.mValue, sr.mType);

    return rawRequest;
}

std::size_t fromByteArray(const std::vector<u_int8_t>& rawData, SetRequest& sr)
{
    using com::mitsubishielectric::ahu::common::unpack;
    std::vector<uint8_t> keyBytes;
    unpack(rawData, sr.mRequestId, keyBytes, sr.mValue, sr.mType);
    sr.mKey = std::string{std::cbegin(keyBytes), std::cend(keyBytes)};

    return sizeof(sr.mRequestId) + sr.mKey.length() +
           sizeof(decltype(sr.mValue)::value_type) * sr.mValue.size() + sizeof(sr.mType);
}

std::vector<uint8_t> serialize(const SetRequest& sr) { return toByteArray(sr); }

std::size_t deserialize(const std::vector<uint8_t>& rawRequest, SetRequest& sr)
{
    return fromByteArray(rawRequest, sr);
}

}  // namespace common
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
