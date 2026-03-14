/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SubscribeResponseReceiver.h"
#include "SubscriptionResponse.h"
#include "SubscriptionResponseStatus.h"
#include <libVehicleInfoLog.h>

namespace {
const auto DAEMON_RESPONSE_TIMEOUT = std::chrono::seconds(1);
}

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

using namespace common;

void SubscribeResponseReceiver::onReceive(common::MessageType, const std::vector<uint8_t>& data)
{
    SubscriptionResponse sr;
    deserialize(data, sr);
    applyResponse(sr);
}

void SubscribeResponseReceiver::applyResponse(const SubscriptionResponse& response)
{
    std::lock_guard<std::mutex> lock(mMutex);
    auto it = mRequests.find(response.mRequestId);
    if (it != mRequests.end()) {
        it->second.set_value(response.mStatus);
        mRequests.erase(it);
    }
}

void SubscribeResponseReceiver::initResult(int requestId)
{
    mFutures.emplace(requestId, makeResponseFuture(requestId));
}

SubscriptionResponseStatus SubscribeResponseReceiver::getResult(int requestId)
{
    SubscriptionResponseStatus result = SubscriptionResponseStatus::SUBSCRIBE_TIMEOUT;
    auto future = getFuture(requestId);
    if (future != mFutures.end()) {
        std::future_status status = future->second.wait_for(DAEMON_RESPONSE_TIMEOUT);
        if (status == std::future_status::ready) {
            result = future->second.get();
        }
        else {
            removeResponseOnTimeout(requestId);
        }
        removeFuture(requestId);
    }
    else {
        MLOGW(LogFuncId::VIL, LogId::SubscribeResponseReceiver_future_requestIdNotFound,
              static_cast<int>(requestId));
    }
    return result;
}

std::future<common::SubscriptionResponseStatus> SubscribeResponseReceiver::makeResponseFuture(
    int requestId)
{
    std::lock_guard<std::mutex> lock(mMutex);
    return mRequests[requestId].get_future();
}

void SubscribeResponseReceiver::removeResponseOnTimeout(int requestId)
{
    std::lock_guard<std::mutex> lock(mMutex);
    mRequests[requestId].set_value({});
    mRequests.erase(requestId);
    MLOGW(LogFuncId::VIL, LogId::SubscribeResponseReceiver_daemonResponseTimeout);
}

void SubscribeResponseReceiver::removeFuture(int requestId)
{
    std::lock_guard<std::mutex> lock(mMutex);
    mFutures.erase(requestId);
}

future_map_subscr_iterator SubscribeResponseReceiver::getFuture(int requestId)
{
    std::lock_guard<std::mutex> lock(mMutex);
    return mFutures.find(requestId);
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
