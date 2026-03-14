/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyServicesController.h"

#include <MockIEventReceiver.h>
#include <MockSysfsNode.h>

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

TEST(EarlyServicesControllerTest, triger_all_destructors)
{
    MockIEventReceiver eventReceiverMock;
    std::shared_ptr<MockSysfsNode> sysfsNodeMock{std::make_shared<MockSysfsNode>()};
    auto earlyServicesController{
        std::make_unique<EarlyServicesController>(eventReceiverMock, sysfsNodeMock)};
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
