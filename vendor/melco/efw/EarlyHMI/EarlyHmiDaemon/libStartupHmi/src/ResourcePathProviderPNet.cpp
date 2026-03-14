/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ResourcePathProviderPNet.h"
#include "SystemVarsProvider.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

const std::string ResourcePathProviderPNet::getStartupAnimationFileName()
{
    auto provider = &SystemVarsProvider::getInstance();
    std::string ret = "st" + getVehicleBrand() + std::to_string(provider->getAudioBrandId()) +
                      "00" + provider->getDisplayResolutionId() + ".img";
    return ret;
}  // LCOV_EXCL_LINE

const std::string ResourcePathProviderPNet::getVehicleBrand()
{
    const uint8_t DEFAULT_BRAND = 99;
    uint8_t brand = SystemVarsProvider::getInstance().getVehicleBrandId();

    // default brand "Default Uconnect"
    if (brand == 0) {
        brand = DEFAULT_BRAND;
    }
    std::string ret = std::to_string(brand);
    if (ret.length() == 1) {
        ret = "0" + ret;
    }
    return ret;
}  // LCOV_EXCL_LINE

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
