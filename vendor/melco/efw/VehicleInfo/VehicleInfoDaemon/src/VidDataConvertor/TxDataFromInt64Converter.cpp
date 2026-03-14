/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TxDataFromInt64Converter.h"

#include "DataPacker.h"
#include "FrameParamConfig.h"
#include "ICanSignalConfigProvider.h"
#include "VehicleInfoDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

TxDataFromInt64Converter::TxDataFromInt64Converter(IDataPacker& dataPacker,
                                                   ICanSignalConfigProvider& confProvider)
    : mDataPacker{dataPacker}
    , mMaxDataSizeBytes{sizeof(int64_t)}
    , mCanSignalConfigs{confProvider.getCanSignalConfig()}
{
}

auto TxDataFromInt64Converter::convert(const std::string& signalName,
                                       const std::vector<uint8_t>& src,
                                       std::vector<uint8_t>& dst) const -> bool
{
    bool result{true};

    do {
        result = isDataSizeValid(src.size());
        if (!result) {
            break;
        }

        const auto signalConfig{getSignalConfig(result, mCanSignalConfigs, signalName)};
        if (!result) {
            break;
        }

        result = verifySignalConfigData(signalConfig->second);
        if (!result) {
            break;
        }

        const int64_t realValue{unpackFromByteArr(result, src)};
        if (!result) {
            break;
        }

        const int64_t canValue{convertRealToCanValue(realValue, signalConfig->second)};

        dst = packIntoByteArr(canValue);

        dst = trimUnusedBytes(dst, signalConfig->second);
    } while (false);  // LCOV_EXCL_LINE - can't test this compiler generated branch.

    return result;
}

auto TxDataFromInt64Converter::isDataSizeValid(const uint32_t dataSize) const -> bool
{
    bool result{true};

    if (dataSize > mMaxDataSizeBytes) {
        MLOGW(LogFuncId::VID, LogId::TxDataFromInt64Converter_isDataSizeValid_Invalid_data_size,
              dataSize);
        result = false;
    }
    return result;
}

auto TxDataFromInt64Converter::getSignalConfig(
    bool& result,
    const std::unordered_map<std::string, CanSignalConfig>& configs,
    const std::string& signalName) const
    -> std::unordered_map<std::string, CanSignalConfig>::const_iterator
{
    auto signalConfig = configs.find(signalName);
    if (signalConfig == configs.end()) {
        MLOGW(LogFuncId::VID,
              LogId::TxDataFromInt64Converter_getSignalConfig_Signal_config_not_found);
        result = false;
    }
    return signalConfig;
}

auto TxDataFromInt64Converter::verifySignalConfigData(const CanSignalConfig& signalConfig) const
    -> bool
{
    const int32_t bitsInByte{8};
    return signalConfig.mFactor >= std::numeric_limits<float>::epsilon() &&
           static_cast<size_t>(signalConfig.mSize) <= (mMaxDataSizeBytes * bitsInByte) &&
           signalConfig.mSize > 0;
}

auto TxDataFromInt64Converter::unpackFromByteArr(bool& result,
                                                 const std::vector<uint8_t>& src) const -> int64_t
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
        MLOGW(LogFuncId::VID, LogId::TxDataFromInt64Converter_unpackFromByteArr_Cant_unpack);
        result = false;
    }
    return value;
}

auto TxDataFromInt64Converter::convertRealToCanValue(const uint64_t realValue,
                                                     const CanSignalConfig& signalConfig) const
    -> int64_t
{
    const auto offset{signalConfig.mOffset};
    const auto factor{signalConfig.mFactor};
    const int64_t canValue{static_cast<int64_t>((realValue - offset) / factor)};
    return canValue;
}

auto TxDataFromInt64Converter::packIntoByteArr(const int64_t value) const -> std::vector<uint8_t>
{
    return mDataPacker.pack(value);
}

// This is needed to form a correct size of command data, rounding to a byte.
auto TxDataFromInt64Converter::trimUnusedBytes(const std::vector<uint8_t>& data,
                                               const CanSignalConfig& signalConfig) const
    -> std::vector<uint8_t>
{
    const int32_t sizeInBits{signalConfig.mSize};
    const int32_t bitsInByte{8};
    const int32_t sizeInBytes{(sizeInBits % bitsInByte) ? (sizeInBits / bitsInByte + 1)
                                                        : (sizeInBits / bitsInByte)};

    std::vector<uint8_t> signalData;
    // data must be of the signal size from config
    std::fill_n(std::back_inserter(signalData), sizeInBytes, 0);

    int32_t sizeToCopy{};
    if (static_cast<int32_t>(data.size()) < sizeInBytes) {
        sizeToCopy = data.size();
    }
    else {
        sizeToCopy = sizeInBytes;
    }

    std::copy_n(data.begin(), sizeToCopy, signalData.begin());

    return signalData;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
