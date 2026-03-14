/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Formater.h"
#include "StringFormater.h"

#include "ProxyConfigId.h"
#include <algorithm>
#include <string>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

ProxyConfigId::ProxyConfigId(const std::vector<uint8_t>& cyclicData)
{
    if (!cyclicData.empty()) {
        const size_t proxyConfigLen =
            cyclicData.size() > PROXY_CONFIG_LEN_MAX ? PROXY_CONFIG_LEN_MAX : cyclicData.size();

        mData = std::vector<uint8_t>(cyclicData.begin(), cyclicData.begin() + proxyConfigLen);
    }
}

auto ProxyConfigId::isValid() const -> bool { return isType13() || isType4(); }

auto ProxyConfigId::isType13() const -> bool
{
    return !mData.empty() && (mData[0] == 0x00 || mData[0] == 0x01);
}

auto ProxyConfigId::isType4() const -> bool
{
    return (mData.size() == PROXY_CONFIG_LEN_MAX) && (mData[0] != 0x00) && (mData[0] != 0x01);
}

auto ProxyConfigId::getData() const -> const std::vector<uint8_t>& { return mData; }

auto ProxyConfigId::clear() -> void { mData.clear(); }

auto ProxyConfigId::operator!=(const ProxyConfigId& other) const -> bool
{
    return mData != other.getData();
}

ProxyConfigId::operator std::string()
{
    return common::convertToUpper(common::formatCollection(getData(), true, true));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
