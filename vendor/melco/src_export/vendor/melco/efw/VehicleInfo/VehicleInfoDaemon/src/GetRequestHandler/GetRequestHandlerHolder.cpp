/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetRequestHandlerHolder.h"
#include "IDataBrowse.h"
#include "IDataValidatorCheck.h"
#include "IGetRequestHandler.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

GetRequestHandlerHolder::GetRequestHandlerHolder(const IDataBrowse& dataBrowse,
                                                 IGetResponseSender& getResponseSender,
                                                 IVidDataConvertor& vidDataConvertor,
                                                 IDataValidatorCheck& dataValidatorCheck)
    : mDataBrowse(dataBrowse)
    , mGetResponseSender(getResponseSender)
    , mVidDataConvertor(vidDataConvertor)
    , mDataValidatorCheck(dataValidatorCheck)
    , mGetRequestHandler(mDataBrowse, mGetResponseSender, mVidDataConvertor)
    , mParameterValidator(mDataBrowse, mDataValidatorCheck, mGetRequestHandler, mGetResponseSender)
{
}

IGetRequestHandler& GetRequestHandlerHolder::getGetRequestHandler() { return mParameterValidator; }

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
