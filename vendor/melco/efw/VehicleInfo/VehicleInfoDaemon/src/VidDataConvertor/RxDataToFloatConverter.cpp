/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RxDataToFloatConverter.h"
#include "DataPacker.h"
#include "FrameParamConfig.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

RxDataToFloatConverter::RxDataToFloatConverter(IDataPacker& dataPacker,
                                               ICyclicSignalConfigProvider& provider)
    : mDataPacker{dataPacker}
    , mCyclicSignalConfigProvider{provider}
{
}

bool RxDataToFloatConverter::convert(const std::string& name,
                                     const std::vector<uint8_t>& src,
                                     std::vector<uint8_t>& dst) const
{
    constexpr size_t kVectorSize{4};
    bool result{false};
    const auto config{mCyclicSignalConfigProvider.getCyclicSignalConfig()};
    const auto it{config.find(name)};
    if ((it != config.end()) && (src.size() <= kVectorSize)) {
        std::vector<uint8_t> tmpVec{src};
        if (src.size() < kVectorSize) {
            const uint8_t diff = static_cast<uint8_t>(kVectorSize - src.size());
            for (uint8_t i = 0; i < diff; i++) {
                tmpVec.emplace_back(0);
            }
        }

        const float offset{it->second.mOffset};
        const float factor{it->second.mFactor};
        int32_t canValue{};
        result = mDataPacker.unpack(tmpVec, canValue);
        if (result) {
            const float realValue{((canValue * factor) + offset)};
            dst = mDataPacker.pack(realValue);
        }
    }

    return result;
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
