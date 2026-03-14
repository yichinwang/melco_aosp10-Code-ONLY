/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetResponseReceiver.h"
#include <GetResponse.h>
#include <VimConst.h>
#include <libVehicleInfoLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {
using namespace common;

void GetResponseReceiver::onReceive(common::MessageType messageType,
                                    const std::vector<uint8_t>& data)
{
    if (messageType == MessageType::GET_RESPONSE) {
        GetResponse gr;
        deserialize(data, gr);
        handleResponse(gr);
    }
    else {
        MLOGW(LogFuncId::VIL, LogId::GetResponseReceiver_invalidMessageType,
              static_cast<int>(messageType));
    }
}

void GetResponseReceiver::initResult(int requestId)
{
    mFutures.emplace(requestId, makeResponseFuture(requestId));
}

common::GetResponseStatus GetResponseReceiver::getResult(int requestId, std::vector<uint8_t>& data)
{
    GetResponseStatus result = GetResponseStatus::GET_RESPONSE_TIMEOUT;
    auto future = getFuture(requestId);
    if (future != mFutures.end()) {
        std::future_status status = future->second.wait_for(DAEMON_RESPONSE_TIMEOUT);
        if (status == std::future_status::ready) {
            auto response = future->second.get();
            result = response.mStatus;
            data = response.mData;
        }
        else {
            removeResponseOnTimeout(requestId);
        }
        removeFuture(requestId);
    }
    else {
        MLOGW(LogFuncId::VIL, LogId::GetResponseReceiver_future_requestIdNotFound,
              static_cast<int>(requestId));
    }
    return result;
}

void GetResponseReceiver::handleResponse(const common::GetResponse& response)
{
    std::lock_guard<std::mutex> lock(mMutex);
    auto it = mResponses.find(response.mRequest);
    if (it != mResponses.end()) {
        it->second.set_value(response);
        mResponses.erase(it);
    }
    else {
        MLOGW(LogFuncId::VIL, LogId::GetResponseReceiver_requestIdNotFound, response.mRequest);
    }
}

std::future<common::GetResponse> GetResponseReceiver::makeResponseFuture(int requestId)
{
    std::lock_guard<std::mutex> lock(mMutex);
    return mResponses[requestId].get_future();
}

void GetResponseReceiver::removeResponseOnTimeout(int requestId)
{
    std::lock_guard<std::mutex> lock(mMutex);
    mResponses[requestId].set_value({});
    mResponses.erase(requestId);
    MLOGW(LogFuncId::VIL, LogId::GetResponseReceiver_daemonResponseTimeout);
}

void GetResponseReceiver::removeFuture(int requestId)
{
    std::lock_guard<std::mutex> lock(mMutex);
    mFutures.erase(requestId);
}

future_map_get_iterator GetResponseReceiver::getFuture(int requestId)
{
    std::lock_guard<std::mutex> lock(mMutex);
    return mFutures.find(requestId);
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
