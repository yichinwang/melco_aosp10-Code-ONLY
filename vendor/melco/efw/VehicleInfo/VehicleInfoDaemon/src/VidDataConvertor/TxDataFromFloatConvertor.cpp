/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TxDataFromFloatConvertor.h"
#include <DataPacker.h>
#include <algorithm>
#include <limits>
namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

namespace {
const int BYTE_SIZE = 8;
const int FLOAT_SIZE = static_cast<int>(sizeof(float)) * BYTE_SIZE;
}  // namespace

TxDataFromFloatConvertor::TxDataFromFloatConvertor(IDataPacker& dataPacker,
                                                   ICanSignalConfigProvider& canSignalConfProvider)
    : mDataPacker{dataPacker}
    , mCanSignalConfigProvider{canSignalConfProvider}
{
}

bool TxDataFromFloatConvertor::convert(const std::string& name,
                                       const std::vector<uint8_t>& src,
                                       std::vector<uint8_t>& dst) const
{
    bool conversionResult = false;

    auto& canSignalConfig = mCanSignalConfigProvider.getCanSignalConfig();
    auto canConfig = canSignalConfig.find(name);

    if (canConfig != canSignalConfig.end()) {
        conversionResult = doConvert(canConfig->second, src, dst);
    }

    return conversionResult;
}

inline bool TxDataFromFloatConvertor::doConvert(const CanSignalConfig& cs,
                                                const std::vector<uint8_t>& src,
                                                std::vector<uint8_t>& dst) const
{
    bool isConvSuccess = false;
    if (checkValues(cs)) {
        int size = calculateDataSize(cs.mSize);
        float real = 0.0f;
        isConvSuccess = mDataPacker.unpack(src, real);
        if (isConvSuccess) {
            int32_t canValue = static_cast<int32_t>((real - cs.mOffset) / cs.mFactor);
            std::vector<uint8_t> converted = mDataPacker.pack(canValue);
            dst = extractResult(converted, size);
        }
    }
    return isConvSuccess;
}

inline bool TxDataFromFloatConvertor::checkValues(const CanSignalConfig& cs) const
{
    return cs.mFactor >= std::numeric_limits<float>::epsilon() && cs.mSize <= FLOAT_SIZE &&
           cs.mSize > 0;
}

inline int TxDataFromFloatConvertor::calculateDataSize(int cSize) const
{
    return cSize % BYTE_SIZE == 0 ? cSize / BYTE_SIZE : (cSize / BYTE_SIZE) + 1;
}

inline std::vector<uint8_t> TxDataFromFloatConvertor::extractResult(
    const std::vector<uint8_t>& converted,
    int size) const
{
    std::vector<uint8_t> result;
    std::copy_n(converted.begin(), size, std::back_inserter(result));
    return result;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
