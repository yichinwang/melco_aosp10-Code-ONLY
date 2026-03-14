/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MessageServer/SubscriptionManager.h"
#include <LogConstants.h>

#include <algorithm>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

SubscriptionManager::SubscriptionManager()
    : mEventToClientType{
          {EInternalEvent::BootDaemonSubscribed, ClientType::BootDaemon},
      }
{
}

void SubscriptionManager::onSubscribe(int clientId, EInternalEvent event)
{
    std::lock_guard<std::mutex> lock(mMutex);
    if (mEventToClientType.count(event)) {
        ClientType clientType = mEventToClientType.at(event);

        EarlyLogI("SubscriptionManager::onSubscribe: Client [%d] subscribed, type [%s]", clientId,
                  clientTypeToStr(clientType));

        mClientIds[clientType] = clientId;
        mClientTypes[clientId] = clientType;
    }
}

void SubscriptionManager::onDisconnect(int clientId)
{
    std::lock_guard<std::mutex> lock(mMutex);
    const auto typeIt = mClientTypes.find(clientId);

    if (typeIt != std::cend(mClientTypes)) {
        EarlyLogI("SubscriptionManager::onDisconnect: Client [%d] unsubscribed, type [%s]",
                  clientId, clientTypeToStr(mClientTypes[clientId]));

        mClientIds.erase(typeIt->second);
        mClientTypes.erase(typeIt);
    }
}

int SubscriptionManager::getClientId(ClientType type) const
{
    int clientId = -1;

    std::lock_guard<std::mutex> lock(mMutex);
    auto it = mClientIds.find(type);
    if (it != std::cend(mClientIds)) {
        clientId = it->second;
    }

    return clientId;
}

ClientType SubscriptionManager::getClientType(int clientId) const
{
    auto clientType = ClientType::UnknownType;

    std::lock_guard<std::mutex> lock(mMutex);
    auto it = mClientTypes.find(clientId);
    if (it != std::cend(mClientTypes)) {
        clientType = it->second;
    }

    return clientType;
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
