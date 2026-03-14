/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetRequestHandler.h"
#include "IGetRequestSender.h"
#include "IGetResponse.h"
#include <DataPacker.h>
#include <GetResponseStatus.h>
#include <IRequestIdGenerator.h>
#include <VimConst.h>
#include <libVehicleInfoLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

using namespace common;

static const int INVALID_ID = -1;

GetRequestHandler::GetRequestHandler(IGetRequestSender& getRequestSender,
                                     IGetResponse& getResponse,
                                     IRequestIdGenerator& requestIdGenerator,
                                     IDataPacker& dataPacker)
    : mGetRequestSender{getRequestSender}
    , mGetResponse{getResponse}
    , mRequestIdGenerator{requestIdGenerator}
    , mDataPacker{dataPacker}
{
}

GetResponseStatus GetRequestHandler::get(const std::string& name, std::vector<uint8_t>& data)
{
    GetResponseStatus status{GetResponseStatus::INVALID_KEY_SIZE};
    const int generatedId = getAndInitRequestId(name);
    if (generatedId != INVALID_ID) {
        mGetRequestSender.send(generatedId, name, ParamType::TYPE_RAW);
        status = mGetResponse.getResult(generatedId, data);
    }
    return status;
}

GetResponseStatus GetRequestHandler::get(const std::string& name, int32_t& data)
{
    GetResponseStatus status{GetResponseStatus::INVALID_KEY_SIZE};
    const int generatedId = getAndInitRequestId(name);
    if (generatedId != INVALID_ID) {
        mGetRequestSender.send(generatedId, name, ParamType::TYPE_INT);
        std::vector<uint8_t> result(sizeof(int32_t));
        status = mGetResponse.getResult(generatedId, result);
        if (status == GetResponseStatus::OK) {
            mDataPacker.unpack(result, data);
        }
    }
    return status;
}

GetResponseStatus GetRequestHandler::get(const std::string& name, int64_t& data)
{
    GetResponseStatus status{GetResponseStatus::INVALID_KEY_SIZE};
    const int generatedId = getAndInitRequestId(name);
    if (generatedId != INVALID_ID) {
        mGetRequestSender.send(generatedId, name, ParamType::TYPE_INT64);
        std::vector<uint8_t> result(sizeof(int64_t));
        status = mGetResponse.getResult(generatedId, result);
        if (status == GetResponseStatus::OK) {
            mDataPacker.unpack(result, data);
        }
    }
    return status;
}

GetResponseStatus GetRequestHandler::get(const std::string& name, float& data)
{
    GetResponseStatus status{GetResponseStatus::INVALID_KEY_SIZE};
    const int generatedId = getAndInitRequestId(name);
    if (generatedId != INVALID_ID) {
        mGetRequestSender.send(generatedId, name, ParamType::TYPE_FLOAT);
        std::vector<uint8_t> result(sizeof(float));
        status = mGetResponse.getResult(generatedId, result);
        if (status == GetResponseStatus::OK) {
            mDataPacker.unpack(result, data);
        }
    }
    return status;
}

int GetRequestHandler::getAndInitRequestId(const std::string& name)
{
    int response = INVALID_ID;
    if (validateKeySize(name)) {
        response = mRequestIdGenerator.allocateRequestId();
        mGetResponse.initResult(response);
    }
    return response;
}

bool GetRequestHandler::validateKeySize(const std::string& key)
{
    bool result{true};

    if ((key.size() == MIN_KEY_SIZE) || (key.size() > MAX_KEY_SIZE)) {
        MLOGW(LogFuncId::VIL, LogId::GetRequestHandler_validateKeySize_invalidKey, key.size());
        result = false;
    }

    return result;
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
