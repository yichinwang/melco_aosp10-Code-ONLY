/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TxDataFromIntConvertor.h"
#include "DataPacker.h"
#include "VehicleInfoDaemonLog.h"

#include <limits>
#include <math.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

TxDataFromIntConvertor::TxDataFromIntConvertor(IDataPacker& dataPacker,
                                               ICanSignalConfigProvider& inConfigProvider)
    : mDataPacker{dataPacker}
    , mConfigProvider(inConfigProvider)
{
}

bool TxDataFromIntConvertor::convert(const std::string& name,
                                     const std::vector<uint8_t>& src,
                                     std::vector<uint8_t>& dst) const
{
    bool success = false;

    auto& frameConfigData = mConfigProvider.getCanSignalConfig();
    auto signalConfigData = frameConfigData.find(name);

    if (signalConfigData != frameConfigData.end()) {
        if (verifySignalConfigData(signalConfigData->second)) {
            int offset = signalConfigData->second.mOffset;
            float factor = signalConfigData->second.mFactor;
            int size = signalConfigData->second.mSize;
            int32_t integerVar = 0;
            if (mDataPacker.unpack(src, integerVar)) {
                float floatCanValue = static_cast<float>(integerVar - offset) / factor;
                int32_t canValue = static_cast<int32_t>(floor(floatCanValue));
                std::vector<uint8_t> splitCanData = splitToBytes(canValue);
                dst = fitCanData(splitCanData, size);
                success = true;
            }
            else {
                MLOGW(LogFuncId::VID, LogId::TxDataFromIntConvertor_convert_invalid_data_size);
            }
        }
        else {
            MLOGW(LogFuncId::VID, LogId::TxDataFromIntConvertor_convert_Incorrect_config_data);
        }
    }
    else {
        MLOGW(LogFuncId::VID, LogId::TxDataFromIntConvertor_convert_Signal_not_found);
    }

    return success;
}

bool TxDataFromIntConvertor::verifySignalConfigData(const CanSignalConfig inSignalConfigData) const
{
    return inSignalConfigData.mFactor >= std::numeric_limits<float>::epsilon() &&
           static_cast<size_t>(inSignalConfigData.mSize) <= sizeof(int32_t) * mBitsInByte &&
           inSignalConfigData.mSize > 0;
}

std::vector<uint8_t> TxDataFromIntConvertor::splitToBytes(int32_t inValue) const
{
    std::vector<uint8_t> outData(sizeof(int32_t), 0);

    for (size_t i = 0; i < sizeof(int32_t); i++) {
        uint8_t tempVal = static_cast<uint8_t>(inValue & static_cast<int32_t>(0xFF));
        outData[i] = tempVal;
        inValue >>= mBitsInByte;
    }

    return outData;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

std::vector<uint8_t> TxDataFromIntConvertor::fitCanData(std::vector<uint8_t>& inData,
                                                        int sizeInBits) const
{
    size_t inDataSize = inData.size();
    size_t outDataSize = static_cast<size_t>(
        (sizeInBits % mBitsInByte) ? (sizeInBits / mBitsInByte + 1) : (sizeInBits / mBitsInByte));

    std::vector<uint8_t> outData(outDataSize, 0);
    for (size_t i = 0; i < outDataSize && i < inDataSize; i++) {
        outData[i] = inData[i];
    }

    return outData;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
