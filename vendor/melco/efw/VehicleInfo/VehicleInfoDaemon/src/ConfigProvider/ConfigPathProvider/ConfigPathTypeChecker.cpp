/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigPathTypeChecker.h"

#include <algorithm>
#include <regex>
#include <vector>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

const std::string ConfigPathTypeChecker::RX_CONFIG_FILE_NAME_PREFIX{"cyclic_"};
const std::string ConfigPathTypeChecker::TX_CONFIG_FILE_NAME_PREFIX{"can_signal_"};
const std::string ConfigPathTypeChecker::CONFIG_MODEL_SEPARATOR{"~"};
const std::string ConfigPathTypeChecker::CONFIG_EXTENSION{".json"};
const std::string ConfigPathTypeChecker::VEHICLE_LINE_CONFIG_FILE_KEYWORD{"LINE~"};
const std::string ConfigPathTypeChecker::PNET_VEHICLE_LINE_CONFIG_FILE_KEYWORD{"PLINE~"};
const std::string ConfigPathTypeChecker::FNUM_CONFIG_FILE_KEYWORD{"TABLE~"};

ConfigPathTypeChecker::ConfigPathTypeChecker() {}

auto ConfigPathTypeChecker::isRxConfigFile(const std::string& path) const -> bool
{
    const bool isRxConfig{path.find(RX_CONFIG_FILE_NAME_PREFIX) == 0};  // at the beginning
    return isRxConfig;
}

auto ConfigPathTypeChecker::isTxConfigFile(const std::string& path) const -> bool
{
    const bool isTxConfig{path.find(TX_CONFIG_FILE_NAME_PREFIX) == 0};  // at the beginning
    return isTxConfig;
}

auto ConfigPathTypeChecker::isVehicleLineConfigFile(const std::string& path) const -> bool
{
    const bool isVehicleLineConfigFile{path.find(VEHICLE_LINE_CONFIG_FILE_KEYWORD) !=
                                       std::string::npos};
    return isVehicleLineConfigFile;
}

auto ConfigPathTypeChecker::isPnetVehicleLineConfigFile(const std::string& path) const -> bool
{
    const bool isPnetVehicleLineConfigFile{path.find(PNET_VEHICLE_LINE_CONFIG_FILE_KEYWORD) !=
                                           std::string::npos};
    return isPnetVehicleLineConfigFile;
}

auto ConfigPathTypeChecker::isConfigFileForVehicleModel(const std::string& path,
                                                        const std::string& vehicleModel) const
    -> bool
{
    const std::vector<std::regex> validConfigFileNameRegexps{
        std::regex{RX_CONFIG_FILE_NAME_PREFIX + vehicleModel +
                   CONFIG_EXTENSION},  // RX config for single VehicleModel

        std::regex{TX_CONFIG_FILE_NAME_PREFIX + vehicleModel +
                   CONFIG_EXTENSION},  // TX config for single VehicleModel

        std::regex{RX_CONFIG_FILE_NAME_PREFIX + vehicleModel + CONFIG_MODEL_SEPARATOR +
                   ".*"},  // RX config for multiple VehicleModels, first

        std::regex{TX_CONFIG_FILE_NAME_PREFIX + vehicleModel + CONFIG_MODEL_SEPARATOR +
                   ".*"},  // TX config for multiple VehicleModels, first

        std::regex{".*" + CONFIG_MODEL_SEPARATOR + vehicleModel + CONFIG_MODEL_SEPARATOR +
                   ".*"},  // Config for multiple VehicleModels, middle

        std::regex{".*" + CONFIG_MODEL_SEPARATOR + vehicleModel +
                   CONFIG_EXTENSION},  // Config for multiple VehicleModels, last

    };

    const bool isConfigForVehicleModel =
        std::any_of(validConfigFileNameRegexps.cbegin(), validConfigFileNameRegexps.cend(),
                    [&path](const std::regex& rx) { return std::regex_match(path, rx); });
    return isConfigForVehicleModel;
}

auto ConfigPathTypeChecker::isConfigFileForFnum(const std::string& path,
                                                const std::string& fnum) const -> bool
{
    const std::string partialConfigName{FNUM_CONFIG_FILE_KEYWORD + fnum};
    return path.find(partialConfigName) != std::string::npos;
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
