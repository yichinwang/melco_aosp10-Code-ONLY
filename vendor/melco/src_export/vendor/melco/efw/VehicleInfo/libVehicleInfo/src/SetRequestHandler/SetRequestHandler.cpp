/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SetRequestHandler.h"
#include "DataPacker.h"
#include "ISetRequestSender.h"
#include "ISetResponse.h"
#include <IRequestIdGenerator.h>
#include <SetResponseStatus.h>
#include <VimConst.h>
#include <libVehicleInfoLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

using namespace common;

SetRequestHandler::SetRequestHandler(ISetRequestSender& setRequestSender,
                                     ISetResponse& setResponse,
                                     IRequestIdGenerator& requestIdGenerator,
                                     IDataPacker& dataPacker)
    : mSetRequestSender{setRequestSender}
    , mSetResponse{setResponse}
    , mRequestIdGenerator{requestIdGenerator}
    , mDataPacker{dataPacker}
{
}

common::SetResponseStatus SetRequestHandler::set(const std::string& name,
                                                 const std::vector<uint8_t>& data)
{
    SetResponseStatus result;
    if (!validateKeySize(name)) {
        result = SetResponseStatus::INVALID_KEY_SIZE;
    }
    else if (!validateDataSize(data)) {
        result = SetResponseStatus::INVALID_DATA_SIZE;
    }
    else {
        int requestId = mRequestIdGenerator.allocateRequestId();
        mSetResponse.initResult(requestId);
        mSetRequestSender.send(requestId, name, data, common::ParamType::TYPE_RAW);
        result = mSetResponse.getResult(requestId);
    }
    return result;
}

SetResponseStatus SetRequestHandler::set(const std::string& name, const int32_t value)
{
    const int requestId = mRequestIdGenerator.allocateRequestId();
    mSetResponse.initResult(requestId);
    const auto data = mDataPacker.pack(value);
    mSetRequestSender.send(requestId, name, data, common::ParamType::TYPE_INT);

    return mSetResponse.getResult(requestId);
}

SetResponseStatus SetRequestHandler::set(const std::string& name, const int64_t value)
{
    const int requestId = mRequestIdGenerator.allocateRequestId();
    mSetResponse.initResult(requestId);
    const auto data = mDataPacker.pack(value);
    mSetRequestSender.send(requestId, name, data, common::ParamType::TYPE_INT64);

    return mSetResponse.getResult(requestId);
}

SetResponseStatus SetRequestHandler::set(const std::string& name, const float value)
{
    const int requestId = mRequestIdGenerator.allocateRequestId();
    mSetResponse.initResult(requestId);
    const auto data = mDataPacker.pack(value);
    mSetRequestSender.send(requestId, name, data, common::ParamType::TYPE_FLOAT);

    return mSetResponse.getResult(requestId);
}

bool SetRequestHandler::validateKeySize(const std::string& key)
{
    bool result{true};

    if ((key.size() == MIN_KEY_SIZE) || (key.size() > MAX_KEY_SIZE)) {
        MLOGW(LogFuncId::VIL, LogId::SetRequestHandler_validateKeySize_invalidKey, key.size());
        result = false;
    }

    return result;
}

bool SetRequestHandler::validateDataSize(const std::vector<uint8_t>& data)
{
    bool result{true};

    if ((data.size() == MIN_DATA_SIZE) || (data.size() > MAX_DATA_SIZE)) {
        MLOGW(LogFuncId::VIL, LogId::SetRequestHandler_validateDataSize_invalidKey, data.size());
        result = false;
    }

    return result;
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
