/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SubscriptionResponse.h"
#include <Pack.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace common {

std::vector<uint8_t> serialize(const SubscriptionResponse& sr)
{
    using com::mitsubishielectric::ahu::common::pack;
    return pack(sr);
}

std::size_t deserialize(const std::vector<uint8_t>& rawResponse, SubscriptionResponse& sr)
{
    using com::mitsubishielectric::ahu::common::unpack;
    unpack(rawResponse, sr);
    return sizeof(sr.mRequestId) + sizeof(sr.mStatus) + sizeof(sr.mType);
}

}  // namespace common
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
