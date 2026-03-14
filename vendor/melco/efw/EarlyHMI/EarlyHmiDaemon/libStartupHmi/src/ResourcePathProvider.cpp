/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ResourcePathProvider.h"
#include "SystemVarsProvider.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

const std::string ResourcePathProvider::getStartupAnimationFileName()
{
    auto provider = &SystemVarsProvider::getInstance();
    std::string specialAnimationNum =
        provider->getVehicleLineConfigId() == VEHICLE_LINE_376 ? "00" : "";

    std::string ret = "st" + getVehicleBrand() + "000" + provider->getDisplayResolutionId() +
                      specialAnimationNum + ".img";
    return ret;
}  // LCOV_EXCL_LINE

const std::string ResourcePathProvider::getSplashFileName()
{
    auto provider = &SystemVarsProvider::getInstance();
    std::string specialAnimationNum =
        provider->getVehicleLineConfigId() == VEHICLE_LINE_376 ? "00" : "";

    std::string ret = "sp" + getVehicleBrand() + std::to_string(provider->getAudioBrandId()) + "0" +
                      std::to_string(provider->getSdarsPresence()) +
                      provider->getDisplayResolutionId() + specialAnimationNum + ".img";
    return ret;
}  // LCOV_EXCL_LINE

const std::string ResourcePathProvider::getVehicleBrand()
{
    const uint8_t BRAND_FIAT = 1;
    uint8_t brand = SystemVarsProvider::getInstance().getVehicleBrandId();

    // if unbranded then use FIAT
    if (brand == 0) {
        brand = BRAND_FIAT;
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
