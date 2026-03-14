/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetRequest.h"
#include <Pack.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace common {

std::vector<uint8_t> toByteArray(const GetRequest& gr)
{
    using com::mitsubishielectric::ahu::common::pack;

    const auto rawRequest = pack(
        gr.mRequestId, std::vector<uint8_t>{std::cbegin(gr.mKey), std::cend(gr.mKey)}, gr.mType);

    return rawRequest;
}

std::size_t fromByteArray(const std::vector<u_int8_t>& rawData, GetRequest& gr)
{
    using com::mitsubishielectric::ahu::common::unpack;

    std::vector<uint8_t> keyBytes;

    unpack(rawData, gr.mRequestId, keyBytes, gr.mType);
    gr.mKey = std::string{std::cbegin(keyBytes), std::cend(keyBytes)};

    return sizeof(gr.mRequestId) + gr.mKey.length() + sizeof(gr.mType);
}

std::vector<uint8_t> serialize(const GetRequest& gr) { return toByteArray(gr); }

std::size_t deserialize(const std::vector<uint8_t>& rawRequest, GetRequest& gr)
{
    return fromByteArray(rawRequest, gr);
}

}  // namespace common
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com