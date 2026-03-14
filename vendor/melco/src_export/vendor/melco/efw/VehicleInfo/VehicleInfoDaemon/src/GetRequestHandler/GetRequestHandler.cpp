/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <cstdint>

#include "GetRequestHandler.h"
#include "GetResponse.h"
#include "GetResponseStatus.h"
#include "IDataBrowse.h"
#include "IGetResponseSender.h"
#include "IVidDataConvertor.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace com::mitsubishielectric::ahu::vehicleinfo::common;

GetRequestHandler::GetRequestHandler(const IDataBrowse& inDataBrowse,
                                     IGetResponseSender& inGetResponseSender,
                                     IVidDataConvertor& inVidDataConvertor)
    : mDataBrowse(inDataBrowse)
    , mGetResponseSender(inGetResponseSender)
    , mVidDataConvertor(inVidDataConvertor)
{
}

void GetRequestHandler::handleGet(int clientId, const common::GetRequest& request)
{
    GetResponse response;
    response.mRequest = request.mRequestId;
    response.mStatus = GetResponseStatus::KEY_NOT_FOUND;
    bool isParamExist = mDataBrowse.isKeyExist(request.mKey);
    if (isParamExist) {
        auto data = mVidDataConvertor.convert(request.mKey, mDataBrowse.getValue(request.mKey),
                                              request.mType);
        if (data.size() == 0) {
            response.mStatus = GetResponseStatus::DATA_CONVERSION_ERROR;
        }
        else {
            response.mStatus = GetResponseStatus::OK;
            response.mData = data;
        }
    }
    mGetResponseSender.sendGetResponse(clientId, response);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
