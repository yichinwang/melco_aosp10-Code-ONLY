/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ParameterValidator.h"
#include "GetResponse.h"
#include "IDataBrowse.h"
#include "IDataValidatorCheck.h"
#include "IGetRequestHandler.h"
#include "IGetResponseSender.h"

#include <string>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using common::GetResponse;
using common::GetResponseStatus;

ParameterValidator::ParameterValidator(const IDataBrowse& dataBrowse,
                                       IDataValidatorCheck& dataValidatorCheck,
                                       IGetRequestHandler& getRequestHandler,
                                       IGetResponseSender& getResponseSender)
    : mDataBrowse(dataBrowse)
    , mDataValidatorCheck(dataValidatorCheck)
    , mGetRequestHandler(getRequestHandler)
    , mGetResponseSender(getResponseSender)
{
}

void ParameterValidator::handleGet(int clientId, const common::GetRequest& request)
{
    GetResponse response;
    response.mRequest = request.mRequestId;

    response.mStatus = GetResponseStatus::KEY_NOT_FOUND;
    if (mDataBrowse.isKeyExist(request.mKey)) {
        response.mStatus = GetResponseStatus::NO_VALID_DATA;
        if (mDataValidatorCheck.isParamValid(request.mKey)) {
            mGetRequestHandler.handleGet(clientId, request);
        }
        else {
            mGetResponseSender.sendGetResponse(clientId, response);
        }
    }
    else {
        mGetResponseSender.sendGetResponse(clientId, response);
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
