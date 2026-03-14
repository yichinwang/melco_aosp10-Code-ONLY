/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TxConvertionDecorator.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

TxConvertionDecorator::TxConvertionDecorator(ICanChangeProcessor& processor,
                                             IVidDataConvertor& convertor)
    : mCanChangeProcessor{processor}
    , mVidDataConvertor{convertor}
{
}

common::SetResponseStatus TxConvertionDecorator::process(int clientId,
                                                         const common::SetRequest& setRequest)
{
    common::SetResponseStatus result{common::SetResponseStatus::OK};
    const auto data{
        mVidDataConvertor.convert(setRequest.mKey, setRequest.mValue, setRequest.mType)};

    if (data.empty()) {
        result = common::SetResponseStatus::CONVERSION_ERROR;
    }
    else {
        common::SetRequest convertedRequest{};
        convertedRequest.mRequestId = setRequest.mRequestId;
        convertedRequest.mKey = setRequest.mKey;
        convertedRequest.mValue = data;
        convertedRequest.mType = setRequest.mType;

        result = mCanChangeProcessor.process(clientId, convertedRequest);
    }

    return result;
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
