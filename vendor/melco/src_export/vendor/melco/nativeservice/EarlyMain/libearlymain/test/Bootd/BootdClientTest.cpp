/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootdListenerMock.h"

#include <BootdClient.h>

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace lib {

TEST(BootdClientTest, BootdClientCreation)
{
    std::shared_ptr<BootdListenerMock> listener = std::make_shared<BootdListenerMock>();
    std::shared_ptr<BootdClient> client = std::make_shared<BootdClient>(listener);

    EXPECT_NE(client.get(), nullptr);

    client->bootDaemonReady();
    client->terminationRequest();
    client->onConnectionLost();
    client->disconnect();
}

TEST(BootdClientTest, trigger_all_destructors_for_different_memory_types)
{
    std::shared_ptr<BootdListenerMock> listener = std::make_shared<BootdListenerMock>();
    auto bootdClient{std::make_unique<BootdClient>(listener)};
}

}  // namespace lib
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
