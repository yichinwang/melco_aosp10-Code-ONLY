/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CyclicParamExtractor.h"
#include "VehicleInfoDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

namespace {
inline int toInt(ByteOrder byteOrder) { return static_cast<int>(byteOrder); }
}  // namespace

CyclicParamExtractor::CyclicParamExtractor(const std::vector<uint8_t>& dataFrames)
    : mDataFrames(dataFrames)
{
}

std::vector<uint8_t> CyclicParamExtractor::extract(const FrameParamConfig& config)
{
    std::vector<uint8_t> result;

    auto extractor = mExtractors.find(config.mByteOrder);
    if (extractor != std::end(mExtractors)) {
        result = extractor->second->extract(config, mDataFrames);
    }
    else {
        MLOGW(LogFuncId::VID,
              LogId::CyclicParamExtractor_extract_cant_find_extractor_for_param_with_byte_order,
              config.mName, toInt(config.mByteOrder));
    }

    return result;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

void CyclicParamExtractor::addExtractor(const ByteOrder byteOrder, IByteOrderExtractor* extractor)
{
    if (extractor != nullptr) {
        mExtractors.emplace(byteOrder, std::unique_ptr<IByteOrderExtractor>(extractor));
    }
    else {
        MLOGW(LogFuncId::VID,
              LogId::CyclicParamExtractor_addExtractor_cant_add_nullptr_extractor_for_byteorder,
              toInt(byteOrder));
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
