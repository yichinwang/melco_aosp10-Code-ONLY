/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SubscriptionHandler.h"

#include "libVehicleInfoLog.h"

namespace {
constexpr size_t MIN_KEY_SIZE = 0x00;
constexpr size_t MAX_KEY_SIZE = 0xFF;
}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

using namespace common;

SubscriptionHandler::SubscriptionHandler(IRequestIdGenerator& requestIdGenerator,
                                         ISubscriptionResponse& subscriptionResponce,
                                         ISubscriptionRequestSender& subscriptionRequestSender)
    : mRequestIdGenerator{requestIdGenerator}
    , mSubscriptionResponce{subscriptionResponce}
    , mSubscriptionRequestSender{subscriptionRequestSender}
{
}

SubscriptionResponseStatus SubscriptionHandler::subscribe(const std::string& name)
{
    MLOGI(LogFuncId::VIL, LogId::SubscriptionHandler_subscribe, name.c_str());
    return makeSubscription(name, ParamType::TYPE_RAW);
}

SubscriptionResponseStatus SubscriptionHandler::subscribeInt(const std::string& name)
{
    MLOGI(LogFuncId::VIL, LogId::SubscriptionHandler_subscribeInt, name.c_str());
    return makeSubscription(name, ParamType::TYPE_INT);
}

SubscriptionResponseStatus SubscriptionHandler::subscribeInt64(const std::string& name)
{
    MLOGI(LogFuncId::VIL, LogId::SubscriptionHandler_subscribeInt64, name.c_str());
    return makeSubscription(name, ParamType::TYPE_INT64);
}

SubscriptionResponseStatus SubscriptionHandler::subscribeFloat(const std::string& name)
{
    MLOGI(LogFuncId::VIL, LogId::SubscriptionHandler_subscribeFloat, name.c_str());
    return makeSubscription(name, ParamType::TYPE_FLOAT);
}

SubscriptionResponseStatus SubscriptionHandler::unsubscribe(const std::string& name)
{
    MLOGI(LogFuncId::VIL, LogId::SubscriptionHandler_unsubscribe, name.c_str());
    return makeUnsubscription(name, ParamType::TYPE_RAW);
}

SubscriptionResponseStatus SubscriptionHandler::unsubscribeInt(const std::string& name)
{
    MLOGI(LogFuncId::VIL, LogId::SubscriptionHandler_unsubscribeInt, name.c_str());
    return makeUnsubscription(name, ParamType::TYPE_INT);
}

SubscriptionResponseStatus SubscriptionHandler::unsubscribeInt64(const std::string& name)
{
    MLOGI(LogFuncId::VIL, LogId::SubscriptionHandler_unsubscribeInt64, name.c_str());
    return makeUnsubscription(name, ParamType::TYPE_INT64);
}

SubscriptionResponseStatus SubscriptionHandler::unsubscribeFloat(const std::string& name)
{
    MLOGI(LogFuncId::VIL, LogId::SubscriptionHandler_unsubscribeFloat, name.c_str());
    return makeUnsubscription(name, ParamType::TYPE_FLOAT);
}

bool SubscriptionHandler::validateKey(const std::string& key)
{
    bool result{true};

    if ((key.size() == MIN_KEY_SIZE) || (key.size() > MAX_KEY_SIZE)) {
        MLOGW(LogFuncId::VIL, LogId::SubscriptionHandler_validateKey_invalidKey, key.size());
        result = false;
    }

    return result;
}

SubscriptionResponseStatus SubscriptionHandler::makeSubscription(const std::string& name,
                                                                 common::ParamType paramType)
{
    auto result{SubscriptionResponseStatus::INVALID_KEY_SIZE};

    if (validateKey(name)) {
        const int requestId{mRequestIdGenerator.allocateRequestId()};

        mSubscriptionResponce.initResult(requestId);
        mSubscriptionRequestSender.sendSubscribe(requestId, name, paramType);
        result = mSubscriptionResponce.getResult(requestId);
    }

    return result;
}

SubscriptionResponseStatus SubscriptionHandler::makeUnsubscription(const std::string& name,
                                                                   common::ParamType paramType)
{
    auto result{SubscriptionResponseStatus::INVALID_KEY_SIZE};

    if (validateKey(name)) {
        const int requestId{mRequestIdGenerator.allocateRequestId()};

        mSubscriptionResponce.initResult(requestId);
        mSubscriptionRequestSender.sendUnsubscribe(requestId, name, paramType);
        result = mSubscriptionResponce.getResult(requestId);
    }

    return result;
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
