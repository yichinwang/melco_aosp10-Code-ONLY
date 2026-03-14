/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VidDataConvertor.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

auto VidDataConvertor::convert(const std::string& name,
                               const std::vector<uint8_t>& data,
                               common::ParamType type) const -> std::vector<uint8_t>
{
    std::vector<uint8_t> result;
    const auto it{mConverters.find(type)};
    if (it != mConverters.end()) {
        const bool converted{it->second->convert(name, data, result)};
        if (!converted) {
            result.clear();
        }
    }
    return result;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

auto VidDataConvertor::addConverter(common::ParamType type,
                                    std::unique_ptr<IDataConverter> converter) -> void
{
    mConverters.emplace(type, std::move(converter));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
