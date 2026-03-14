/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LittleEndianExtractor.h"
#include "CyclicParamExtractorCommon.h"
#include "VehicleInfoDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

LittleEndianExtractor::LittleEndianExtractor(CyclicParamExtractorCommon& extractorCommon)
    : mExtractorCommon{extractorCommon}
{
}

std::vector<uint8_t> LittleEndianExtractor::extract(const FrameParamConfig& config,
                                                    const std::vector<uint8_t>& data) const
{
    std::vector<uint8_t> paramValue;
    const int byteOffset = config.mStart / CyclicParamExtractorCommon::BITS_IN_BYTE;
    const int bitOffset = config.mStart % CyclicParamExtractorCommon::BITS_IN_BYTE;
    const int lastByteIdx = static_cast<int>(data.size() - 1);
    uint64_t bitsLeft = static_cast<uint64_t>(config.mSize);

    for (int i = byteOffset; bitsLeft > 0; ++i) {
        size_t index = static_cast<size_t>(i);
        if (index >= data.size()) {
            MLOGW(LogFuncId::VID, LogId::LittleEndianExtractor_extract_Index_is_out_of_range,
                  index);
            return paramValue;
        }
        // Lower part processing
        uint64_t size = mExtractorCommon.getSizeTillEndOfByte(bitOffset, bitsLeft);
        const uint8_t lowerPart = (data[index] >> bitOffset) & mExtractorCommon.getBitMask(size);
        bitsLeft -= size;
        // Upper part processing
        uint8_t upperPart = 0;
        if (i < lastByteIdx) {
            size = mExtractorCommon.getSizeFromBeginning(bitOffset, bitsLeft);
            upperPart = (data[static_cast<size_t>(i + 1)] & mExtractorCommon.getBitMask(size));
            upperPart = static_cast<uint8_t>(
                upperPart << (CyclicParamExtractorCommon::BITS_IN_BYTE - bitOffset));
            bitsLeft -= size;
        }

        if ((i == lastByteIdx) && (bitsLeft != 0)) {
            MLOGW(LogFuncId::VID, LogId::LittleEndianExtractor_cant_extract_param_config_error,
                  config.mName);
        }

        paramValue.emplace_back(std::move(lowerPart + upperPart));
    }

    return paramValue;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
