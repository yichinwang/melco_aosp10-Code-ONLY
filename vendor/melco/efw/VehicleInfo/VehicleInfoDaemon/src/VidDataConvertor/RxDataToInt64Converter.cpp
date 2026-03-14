/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RxDataToInt64Converter.h"
#include "DataPacker.h"
#include "FrameParamConfig.h"
#include "ICyclicSignalConfigProvider.h"
#include "VehicleInfoDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

RxDataToInt64Converter::RxDataToInt64Converter(IDataPacker& dataPacker,
                                               ICyclicSignalConfigProvider& configProvider)
    : mDataPacker{dataPacker}
    , mMaxDataSizeBytes{sizeof(int64_t)}
    , mCyclicSignalConfigProvider{configProvider}
{
}

auto RxDataToInt64Converter::convert(const std::string& signalName,
                                     const std::vector<uint8_t>& src,
                                     std::vector<uint8_t>& dst) const -> bool
{
    bool result{true};

    do {
        result = isDataSizeValid(src.size());
        if (!result) {
            break;
        }

        const auto configs{getCyclicSignalConfigs(result)};
        if (!result) {
            break;
        }

        const auto signalConfig{getSignalConfig(result, configs, signalName)};
        if (!result) {
            break;
        }

        const int64_t canValue{unpackFromByteArr(result, src)};
        if (!result) {
            break;
        }

        const int64_t realValue{convertCanToRealValue(canValue, signalConfig->second)};

        dst = packIntoByteArr(realValue);
    } while (false);  // LCOV_EXCL_LINE - can't test this compiler generated branch.

    return result;
}

auto RxDataToInt64Converter::isDataSizeValid(const uint32_t dataSize) const -> bool
{
    bool result{true};

    if (dataSize > mMaxDataSizeBytes) {
        MLOGW(LogFuncId::VID, LogId::RxDataToInt64Converter_isDataSizeValid_Invalid_data_size,
              dataSize);
        result = false;
    }
    return result;
}

auto RxDataToInt64Converter::getCyclicSignalConfigs(bool& result) const
    -> const std::unordered_map<std::string, FrameParamConfig>&
{
    auto& configs = mCyclicSignalConfigProvider.getCyclicSignalConfig();
    if (configs.size() == 0) {
        MLOGW(LogFuncId::VID,
              LogId::RxDataToInt64Converter_getCyclicSignalConfigs_No_cyclic_signal_configs);
        result = false;
    }
    return configs;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

auto RxDataToInt64Converter::getSignalConfig(
    bool& result,
    const std::unordered_map<std::string, FrameParamConfig>& configs,
    const std::string& signalName) const
    -> std::unordered_map<std::string, FrameParamConfig>::const_iterator
{
    auto signalConfig = configs.find(signalName);
    if (signalConfig == configs.end()) {
        MLOGW(LogFuncId::VID,
              LogId::RxDataToInt64Converter_getSignalConfig_Signal_config_not_found);
        result = false;
    }
    return signalConfig;
}

auto RxDataToInt64Converter::unpackFromByteArr(bool& result, const std::vector<uint8_t>& src) const
    -> int64_t
{
    // DataConverter::unpack requires "size-of-vector" == "bytes-in-type"
    std::vector<uint8_t> newSrc{src};
    if (src.size() < mMaxDataSizeBytes) {
        const uint8_t diff = static_cast<uint8_t>(mMaxDataSizeBytes - src.size());
        for (uint8_t i = 0; i < diff; i++) {
            newSrc.emplace_back(0);
        }
    }

    int64_t value{};
    result = mDataPacker.unpack(newSrc, value);
    if (!result) {
        MLOGW(LogFuncId::VID, LogId::RxDataToInt64Converter_unpackFromByteArr_Cant_unpack);
        result = false;
    }
    return value;
}

auto RxDataToInt64Converter::convertCanToRealValue(const uint64_t canValue,
                                                   const FrameParamConfig& signalConfig) const
    -> int64_t
{
    const auto offset{signalConfig.mOffset};
    const auto factor{signalConfig.mFactor};
    const int64_t realValue{static_cast<int64_t>((canValue * factor) + offset)};
    return realValue;
}

auto RxDataToInt64Converter::packIntoByteArr(const int64_t value) const -> std::vector<uint8_t>
{
    return mDataPacker.pack(value);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
