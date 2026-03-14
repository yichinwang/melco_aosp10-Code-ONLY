/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because this class has no logic inside and is
// used as a holder for other objects.

#include "SubscriptionManager.h"
#include <VehicleInfoDaemonLog.h>

using namespace std;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

SubscriptionManager::SubscriptionManager(ISubscriptionResponseSender& sender)
{
    mSubscriberRegistry = make_unique<SubscriberRegistry>();
    mSubscriptionHandler = make_unique<SubscriptionHandler>(sender, *mSubscriberRegistry);
}

IClientSubscription& SubscriptionManager::getClientSubscription() const
{
    return *mSubscriberRegistry;
}

IDisconnectListener& SubscriptionManager::getDisconnectListener() const
{
    return *mSubscriptionHandler;
}

ISubscriptionControl& SubscriptionManager::getSubscriptionControl() const
{
    return *mSubscriptionHandler;
}

void SubscriptionManager::registerSubscriptionListener(ISubscriptionListener& listener) const
{
    MLOGI(LogFuncId::VID, LogId::SubscriptionManager_register_Subscription_Listener);
    mSubscriptionHandler->registerSubscriptionListener(listener);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
