/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyCameraListenerMock.h"

#include <EarlyCameraClient.h>

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace lib {

TEST(EarlyCameraClientTest, EarlyCameraClientCreation)
{
    std::shared_ptr<EarlyCameraListenerMock> listener = std::make_shared<EarlyCameraListenerMock>();
    std::shared_ptr<EarlyCameraClient> client = std::make_shared<EarlyCameraClient>(listener);

    EXPECT_NE(client.get(), nullptr);

    client->earlyCameraReady();
    client->earlyCameraFinished();
    client->onConnectionLost();
    client.reset();  // to stop reconnection
}

}  // namespace lib
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
