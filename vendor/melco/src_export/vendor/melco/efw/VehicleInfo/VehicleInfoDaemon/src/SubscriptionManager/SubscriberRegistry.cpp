/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SubscriberRegistry.h"

#include <VehicleInfoDaemonLog.h>

using namespace std;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

SubscriberRegistry::SubscriberRegistry() {}

void SubscriberRegistry::cleanAllSubscription(int id)
{
    MLOGI(LogFuncId::VID, LogId::SubscriberRegistry_clean_All_Subscription, id);
    const std::lock_guard<std::mutex> lock(mMutexGuard);
    for (auto& p : mSubscriptions) {
        for (auto itr = p.second.begin(); itr < p.second.end(); ++itr) {
            if (itr->mClientId == id) {
                p.second.erase(itr);
                break;
            }
        }
    }
}

vector<SubscriptionInfo> SubscriberRegistry::getSubscribersList(const string& key) const
{
    const std::lock_guard<std::mutex> lock(mMutexGuard);
    auto result = mSubscriptions.find(key);
    return (result != std::end(mSubscriptions)) ? result->second : std::vector<SubscriptionInfo>();
}

void SubscriberRegistry::subscribe(int id, const string& key, common::ParamType paramType)
{
    MLOGI(LogFuncId::VID, LogId::SubscriberRegistry_subscribe, id, static_cast<int>(paramType),
          key);
    const std::lock_guard<std::mutex> lock(mMutexGuard);
    SubscriptionInfo subscriptionInfo{id, paramType};

    auto vInfoKey = mSubscriptions.find(key);
    if (vInfoKey != mSubscriptions.end()) {
        bool isContains = false;
        for (SubscriptionInfo si : vInfoKey->second) {
            if (si == subscriptionInfo) {
                isContains = true;
            }
        }
        if (!isContains) {
            vInfoKey->second.push_back(subscriptionInfo);
        }
    }
    else {
        vector<SubscriptionInfo> newVector;
        newVector.push_back(subscriptionInfo);
        mSubscriptions.emplace(key, newVector);
    }
}

void SubscriberRegistry::unsubscribe(int id, const std::string& key, common::ParamType paramType)
{
    MLOGI(LogFuncId::VID, LogId::SubscriberRegistry_unsubscribe, id, static_cast<int>(paramType),
          key.c_str());
    const std::lock_guard<std::mutex> lock(mMutexGuard);
    SubscriptionInfo subscriptionInfo{id, paramType};
    for (auto& p : mSubscriptions) {
        if (p.first.compare(key) == 0) {
            for (auto itr = p.second.begin(); itr < p.second.end(); ++itr) {
                if (*itr == subscriptionInfo) {
                    p.second.erase(itr);
                    break;
                }
            }
            break;
        }
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
