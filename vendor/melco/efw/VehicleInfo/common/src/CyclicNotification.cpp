/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CyclicNotification.h"
#include <Pack.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace common {

std::vector<uint8_t> toByteArray(const CyclicNotification& cn)
{
    using com::mitsubishielectric::ahu::common::pack;

    const auto rawNotification =
        pack(std::vector<uint8_t>{std::cbegin(cn.mName), std::cend(cn.mName)}, cn.mData, cn.mType);

    return rawNotification;
}

std::size_t fromByteArray(const std::vector<u_int8_t>& rawData, CyclicNotification& cn)
{
    using com::mitsubishielectric::ahu::common::unpack;

    std::vector<uint8_t> nameBytes;

    unpack(rawData, nameBytes, cn.mData, cn.mType);
    cn.mName = std::string{std::cbegin(nameBytes), std::cend(nameBytes)};

    return sizeof(decltype(cn.mData)::value_type) * cn.mData.size() + cn.mName.length() +
           sizeof(cn.mType);
}

std::vector<uint8_t> serialize(const CyclicNotification& cn) { return toByteArray(cn); }

std::size_t deserialize(const std::vector<uint8_t>& rawNotification, CyclicNotification& cn)
{
    return fromByteArray(rawNotification, cn);
}

}  // namespace common
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
