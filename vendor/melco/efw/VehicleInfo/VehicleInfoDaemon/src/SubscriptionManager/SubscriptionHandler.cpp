/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SubscriptionHandler.h"

#include <VehicleInfoDaemonLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

SubscriptionHandler::SubscriptionHandler(ISubscriptionResponseSender& sender,
                                         ISubscriberRegistry& registry)
    : mSubscriptionResponseSender{sender}
    , mSubscriberRegistry{registry}
    , mSubscriptionListener{nullptr}
{
}

void SubscriptionHandler::onDisconnect(int id)
{
    MLOGI(LogFuncId::VID, LogId::SubscriptionHandler_on_Disconnect, id);
    mSubscriberRegistry.cleanAllSubscription(id);
}

void SubscriptionHandler::subscribe(int id, const common::SubscriptionRequest& request)
{
    if (mSubscriptionListener->isKeyExist(request.mKey)) {
        MLOGI(LogFuncId::VID, LogId::SubscriptionHandler_subscribe, id, request.mKey.c_str());
        common::SubscriptionResponse response;
        response.mRequestId = request.mRequestId;
        response.mStatus = common::SubscriptionResponseStatus::OK;
        mSubscriptionResponseSender.sendSubscribeResponse(id, response);
        mSubscriberRegistry.subscribe(id, request.mKey, request.mType);
        mSubscriptionListener->sendInitialNotification(id, request.mKey, request.mType);
    }
    else {
        MLOGW(LogFuncId::VID, LogId::SubscriptionHandler_subscribe_not_found, id,
              request.mKey.c_str());
        sendKeyNotFoundResponse(id, request.mRequestId);
    }
}

void SubscriptionHandler::unsubscribe(int id, const common::SubscriptionRequest& request)
{
    if (mSubscriptionListener->isKeyExist(request.mKey)) {
        MLOGI(LogFuncId::VID, LogId::SubscriptionHandler_unsubscribe, id, request.mKey.c_str());
        common::SubscriptionResponse response;
        response.mRequestId = request.mRequestId;
        response.mStatus = common::SubscriptionResponseStatus::OK;
        mSubscriptionResponseSender.sendUnsubscribeResponse(id, response);
        mSubscriberRegistry.unsubscribe(id, request.mKey, request.mType);
    }
    else {
        MLOGW(LogFuncId::VID, LogId::SubscriptionHandler_unsubscribe_not_found, id,
              request.mKey.c_str());
        sendKeyNotFoundResponse(id, request.mRequestId);
    }
}

void SubscriptionHandler::sendKeyNotFoundResponse(int clientId, int requestId)
{
    common::SubscriptionResponse response;
    response.mRequestId = requestId;
    response.mStatus = common::SubscriptionResponseStatus::KEY_NOT_FOUND;
    mSubscriptionResponseSender.sendSubscribeResponse(clientId, response);
}

void SubscriptionHandler::registerSubscriptionListener(ISubscriptionListener& listener)
{
    mSubscriptionListener = &listener;
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
