/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SubscriptionManager.h"

#include <BootDaemonLog.h>

#include <algorithm>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

SubscriptionManager::SubscriptionManager()
    : mEventToClientType{
          {common::InBootdEvent::earlyHmiSubscribed, ClientType::EarlyHmi},
          {common::InBootdEvent::cameraDaemonSubscribed, ClientType::CameraDaemon},
      }
{
}

void SubscriptionManager::onSubscribe(ClientId clientId, common::InBootdEvent event)
{
    std::lock_guard<std::mutex> lock(mMutex);
    if (mEventToClientType.count(event)) {
        ClientType clientType = mEventToClientType.at(event);

        MLOGI(
            LogFuncId::BOOTD, LogId::SubscriptionManager_onSubscribe,
            (clientId.toString() + std::string{" subscribed, type "} + clientTypeToStr(clientType))
                .c_str());

        mClientIds[clientType] = clientId;
    }
}

void SubscriptionManager::onDisconnect(ClientId clientId)

{
    std::lock_guard<std::mutex> lock(mMutex);
    for (const auto& kv : mClientIds) {
        if (kv.second == clientId) {
            MLOGI(LogFuncId::BOOTD, LogId::SubscriptionManager_onDisconnect,
                  (clientId.toString() + std::string{" disconnected, type "} +
                   clientTypeToStr(kv.first))
                      .c_str());
            mClientIds.erase(kv.first);
            break;
        }
    }
}

ClientId SubscriptionManager::getClientId(ClientType type) const
{
    ClientId clientId = ClientId::getNull();
    std::lock_guard<std::mutex> lock(mMutex);
    auto it = mClientIds.find(type);
    if (it != std::cend(mClientIds)) {
        clientId = it->second;
    }

    return clientId;
}  // LCOV_EXCL_LINE

ClientType SubscriptionManager::getClientType(ClientId clientId) const
{
    auto clientType = ClientType::UnknownType;

    std::lock_guard<std::mutex> lock(mMutex);
    for (const auto& kv : mClientIds) {
        if (kv.second == clientId) {
            clientType = kv.first;
        }
    }

    return clientType;
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
