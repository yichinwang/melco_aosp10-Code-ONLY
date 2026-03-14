/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetResponse.h"
#include <Pack.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace common {

std::vector<uint8_t> toByteArray(const GetResponse& gr)
{
    using com::mitsubishielectric::ahu::common::pack;
    const auto rawResponse = pack(gr.mRequest, gr.mStatus, gr.mData, gr.mType);

    return rawResponse;
}

std::size_t fromByteArray(const std::vector<u_int8_t>& rawData, GetResponse& gr)
{
    using com::mitsubishielectric::ahu::common::unpack;
    unpack(rawData, gr.mRequest, gr.mStatus, gr.mData, gr.mType);

    return sizeof(gr.mRequest) + sizeof(decltype(gr.mData)::value_type) * gr.mData.size() +
           sizeof(gr.mStatus) + sizeof(gr.mType);
}

std::vector<uint8_t> serialize(const GetResponse& gr) { return toByteArray(gr); }

std::size_t deserialize(const std::vector<uint8_t>& rawResponse, GetResponse& gr)
{
    return fromByteArray(rawResponse, gr);
}

}  // namespace common
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
