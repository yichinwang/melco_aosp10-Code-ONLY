/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SocketClient.h"

#include "SocketMock.h"

#include <VimConstants.h>

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::Return;

class SocketClientTest : public testing::Test {
protected:
    SocketClientTest()
        : mSocketClient{mSocketMock, mMessageReceiver}
    {
    }

    MessageReceiver mMessageReceiver;
    NiceMock<SocketMock> mSocketMock;

    SocketClient mSocketClient;
};

/**
 * Verifies that SocketClient tries to connect to server.
 */
TEST_F(SocketClientTest, must_call_connect_on_start_method_with_false_result)
{
    ON_CALL(mSocketMock, connect(common::VIM_SOCKET_FILE)).WillByDefault(Return(false));
    EXPECT_CALL(mSocketMock, connect(_)).Times(1);

    // Action
    mSocketClient.start();
}

TEST_F(SocketClientTest, must_call_connect_on_start_method_with_true_result)
{
    ON_CALL(mSocketMock, connect(common::VIM_SOCKET_FILE)).WillByDefault(Return(true));
    EXPECT_CALL(mSocketMock, connect(common::VIM_SOCKET_FILE)).Times(1);

    mSocketClient.start();
}

TEST_F(SocketClientTest, must_call_disconnect_on_stop_method_after_start)
{
    ON_CALL(mSocketMock, connect(common::VIM_SOCKET_FILE)).WillByDefault(Return(true));

    EXPECT_CALL(mSocketMock, connect(common::VIM_SOCKET_FILE)).Times(1);
    EXPECT_CALL(mSocketMock, disconnect()).Times(2);

    mSocketClient.start();
    mSocketClient.stop();
}

/**
 * Verifies that SocketClient tries to disconnect from server.
 */
TEST_F(SocketClientTest, must_call_disconnect_on_stop_method_without_start)
{
    // Verification
    EXPECT_CALL(mSocketMock, disconnect()).Times(2);

    // Action
    mSocketClient.stop();
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
