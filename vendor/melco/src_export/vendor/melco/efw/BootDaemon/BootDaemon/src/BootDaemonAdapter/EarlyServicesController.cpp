/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
// LCOV_EXCL_START
// This is excluded from a unit test coverage report because it is hard to test.

#include "EarlyServicesController.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

EarlyServicesController::EarlyServicesController(IEventReceiver& eventReceiver,
                                                 std::shared_ptr<ISysfsNode> userStatusNode)
    : mUserStatusHandler{std::make_shared<UserStatusHandler>(eventReceiver)}
    , mUserStatusNode{userStatusNode}
{
}

void EarlyServicesController::startObserveEarlyServicesStatuses() { start(); }

void EarlyServicesController::stopObservingEarlyServicesStatuses() { stop(); }

void EarlyServicesController::stopObservingUserStatus()
{
    mSysFsNodeValueChecker.unsubscribe(*mUserStatusHandler);
}

void EarlyServicesController::start()
{
    mSysFsNodeValueChecker.subscribe(mUserStatusNode, *mUserStatusHandler);
    mSysFsNodeValueChecker.start();
}

void EarlyServicesController::stop() { mSysFsNodeValueChecker.stop(); }

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
