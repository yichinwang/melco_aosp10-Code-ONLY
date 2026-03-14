/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RxDataToIntConvertor.h"
#include "ICyclicSignalConfigProvider.h"
#include "VehicleInfoDaemonLog.h"

#include <DataPacker.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

RxDataToIntConvertor::RxDataToIntConvertor(IDataPacker& dataPacker,
                                           ICyclicSignalConfigProvider& cyclicSignalConfigProvider)
    : mDataPacker{dataPacker}
    , mConfigStorage{cyclicSignalConfigProvider.getCyclicSignalConfig()}
{
}

bool RxDataToIntConvertor::isCanSignalNameInConfig(
    const std::unordered_map<std::string, FrameParamConfig>::const_iterator& it,
    const std::string& name) const
{
    bool isNamePresent{it != std::end(mConfigStorage)};

    if (!isNamePresent) {
        MLOGW(LogFuncId::VID,
              LogId::RxDataToIntConvertor_convert_canSignalConfigDoesNotContainSignalWithName,
              name);
    }

    return isNamePresent;
}

bool RxDataToIntConvertor::isSourceDataSizeValid(const std::vector<uint8_t>& data) const
{
    bool dataSizeValid{(data.size() > 0) && (data.size() < 5)};

    if (!dataSizeValid) {
        MLOGW(LogFuncId::VID,
              LogId::RxDataToIntConvertor_convert_invalidSourceDataSize_ShouldBeInRange1_4ActualIs,
              data.size());
    }

    return dataSizeValid;
}

int32_t RxDataToIntConvertor::byteArrayToInt(const std::vector<uint8_t>& data) const
{
    int32_t result{0};

    // from last to first
    for (auto it = std::rbegin(data); it != std::rend(data); ++it) {
        result = result << 8;
        result = result | (*it);
    }

    return result;
}

bool RxDataToIntConvertor::convert(const std::string& name,
                                   const std::vector<uint8_t>& src,
                                   std::vector<uint8_t>& dst) const
{
    bool convertResult{false};
    const auto signalConfig{mConfigStorage.find(name)};

    if (isCanSignalNameInConfig(signalConfig, name) && isSourceDataSizeValid(src)) {
        int32_t canValue{byteArrayToInt(src)};

        auto offset{signalConfig->second.mOffset};
        auto factor{signalConfig->second.mFactor};

        int32_t realValue = static_cast<int32_t>((canValue * factor) + offset);

        dst = mDataPacker.pack(realValue);
        convertResult = true;
    }

    return convertResult;
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
