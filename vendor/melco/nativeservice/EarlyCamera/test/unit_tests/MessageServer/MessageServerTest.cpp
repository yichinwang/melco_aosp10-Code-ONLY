/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MessageServer/MessageServer.h"
#include "MessageServer/MockIMessageReceiver.h"
#include "libearlycamera/MockEarlyCamSocket.h"
#include "libearlycamera/MockIEarlyCamServerSocket.h"

#include <gtest/gtest.h>
#include <memory>

using std::placeholders::_1;
using ::testing::_;
using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

class MessageServerTest : public ::testing::Test {
public:
    MessageServerTest()
        : mMessageReceiver{}
        , mServerSocket{std::make_shared<lib::MockIEarlyCamServerSocket>()}
        , mClientSocket{std::make_shared<lib::MockEarlyCamSocket>()}
    {
    }

    void SetUp() override
    {
        EXPECT_NE(mClientSocket, nullptr);
        EXPECT_NE(mServerSocket, nullptr);

        EXPECT_CALL(*mServerSocket, setStartCallback(_));
        EXPECT_CALL(*mServerSocket, setStopCallback(_));

        mMessageServer = std::make_shared<MessageServer>(*mServerSocket, mMessageReceiver);
        EXPECT_NE(mMessageServer, nullptr);
    }

    void TearDown() override { EXPECT_CALL(*mServerSocket, stop()); }

protected:
    MockIMessageReceiver mMessageReceiver;
    std::shared_ptr<lib::MockIEarlyCamServerSocket> mServerSocket;
    std::shared_ptr<lib::MockEarlyCamSocket> mClientSocket;
    std::shared_ptr<MessageServer> mMessageServer;
};

TEST_F(MessageServerTest, start_when_server_socket_started)
{
    EXPECT_CALL(*mServerSocket, start(_, _, _)).WillOnce(Return(true));
    mMessageServer->start();
}

TEST_F(MessageServerTest, call_start_twice)
{
    EXPECT_CALL(*mServerSocket, start(_, _, _)).WillOnce(Return(true));

    mMessageServer->start();
    mMessageServer->start();
}

TEST_F(MessageServerTest, start_when_server_socket_not_started)
{
    EXPECT_CALL(*mServerSocket, start(_, _, _)).WillOnce(Return(false));
    mMessageServer->start();
}

TEST_F(MessageServerTest, send_data_to_not_connected_client)
{
    int socketFd{42};
    const std::vector<u_int8_t> data{};

    EXPECT_CALL(*mClientSocket, write(data)).Times(0);
    mMessageServer->send(socketFd, data);
}

TEST_F(MessageServerTest, start_send_stop_sequence)
{
    int socketFd{42};
    const std::vector<u_int8_t> data{};

    EXPECT_CALL(*mServerSocket, start(_, _, _)).WillOnce(Return(true));
    mMessageServer->start();

    EXPECT_CALL(*mClientSocket, write(data)).Times(0);
    mMessageServer->send(socketFd, data);

    EXPECT_CALL(*mServerSocket, stop()).Times(1);
    mMessageServer->stop();
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
