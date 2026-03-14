/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because this class has no logic inside and is
// used as a holder for other objects.

#include "NotificationHandler.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

NotificationHandler::NotificationHandler(const IDataBrowse& dataBrowse,
                                         IChangeNotificationSender& changeNotificationSender,
                                         const IClientSubscription& clientSubscription,
                                         IVidDataConvertor& vidDataConvertor)
    : mInitialNotificationSender(dataBrowse, changeNotificationSender, vidDataConvertor)
    , mCyclicNotificatorSender(changeNotificationSender, clientSubscription, vidDataConvertor)
{
}

ISubscriptionListener& NotificationHandler::getSubscriptionListener()
{
    return mInitialNotificationSender;
}

ISubscriptionNotificationSender& NotificationHandler::getSubscriptionSender()
{
    return mCyclicNotificatorSender;
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
