/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VidDataConvertorHolder.h"

#include "RawConverter.h"
#include "RxDataToFloatConverter.h"
#include "RxDataToInt64Converter.h"
#include "RxDataToIntConvertor.h"
#include "TxDataFromFloatConvertor.h"
#include "TxDataFromInt64Converter.h"
#include "TxDataFromIntConvertor.h"
#include "VidDataConvertor.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

VidDataConvertorHolder::VidDataConvertorHolder(
    ICyclicSignalConfigProvider& cyclicSignalConfigProvider,
    ICanSignalConfigProvider& canSignalConfigProvider)
{
    mRXDataConvertor.addConverter(
        ParamType::TYPE_INT,
        std::make_unique<RxDataToIntConvertor>(mDataPacker, cyclicSignalConfigProvider));
    mRXDataConvertor.addConverter(
        ParamType::TYPE_INT64,
        std::make_unique<RxDataToInt64Converter>(mDataPacker, cyclicSignalConfigProvider));
    mRXDataConvertor.addConverter(
        ParamType::TYPE_FLOAT,
        std::make_unique<RxDataToFloatConverter>(mDataPacker, cyclicSignalConfigProvider));
    mRXDataConvertor.addConverter(ParamType::TYPE_RAW, std::make_unique<RawConverter>());

    mTXDataConvertor.addConverter(ParamType::TYPE_INT, std::make_unique<TxDataFromIntConvertor>(
                                                           mDataPacker, canSignalConfigProvider));
    mTXDataConvertor.addConverter(ParamType::TYPE_INT64, std::make_unique<TxDataFromInt64Converter>(
                                                             mDataPacker, canSignalConfigProvider));
    mTXDataConvertor.addConverter(ParamType::TYPE_FLOAT, std::make_unique<TxDataFromFloatConvertor>(
                                                             mDataPacker, canSignalConfigProvider));
    mTXDataConvertor.addConverter(ParamType::TYPE_RAW, std::make_unique<RawConverter>());
}

IVidDataConvertor& VidDataConvertorHolder::getRXDataConverter() { return mRXDataConvertor; }

IVidDataConvertor& VidDataConvertorHolder::getTXDataConverter() { return mTXDataConvertor; }

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
