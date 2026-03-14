/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SocketServer.h"

#include "IDisconnectListenerMock.h"
#include "IMessageReceiverMock.h"
#include "IMessageServerMock.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using ::testing::_;
using ::testing::DoAll;
using ::testing::Invoke;
using ::testing::NiceMock;
using ::testing::StrictMock;
using ::testing::Test;

class SocketServerTest : public ::testing::Test {
protected:
    SocketServerTest()
        : mSocketServer{mMessageReceiverMock, mDisconnectListenerMock, mMessageServerMock}
    {
    }

    NiceMock<IMessageReceiverMock> mMessageReceiverMock;
    NiceMock<IDisconnectListenerMock> mDisconnectListenerMock;
    NiceMock<IMessageServerMock> mMessageServerMock;

    SocketServer mSocketServer;
};

TEST_F(SocketServerTest, trigger_destructors_for_all_memory_types)
{
    auto socketServer{std::make_unique<SocketServer>(mMessageReceiverMock, mDisconnectListenerMock,
                                                     mMessageServerMock)};
}

TEST_F(SocketServerTest, must_call_initialize_on_start_method)
{
    EXPECT_CALL(mMessageServerMock, initialize(_, _)).Times(1);

    mSocketServer.start();
}

TEST_F(SocketServerTest, must_call_setMessageHandler_on_start_method)
{
    EXPECT_CALL(mMessageServerMock, setMessageHandler(_)).Times(1);

    mSocketServer.start();
}

TEST_F(SocketServerTest, must_call_start_from_messageServer_on_start_method)
{
    EXPECT_CALL(mMessageServerMock, start()).Times(1);

    mSocketServer.start();
}

TEST_F(SocketServerTest, must_stop_messageServer_on_destructor)
{
    StrictMock<IMessageServerMock> messageServerMock;
    EXPECT_CALL(messageServerMock, stop()).Times(1);
    {
        SocketServer socketServer{mMessageReceiverMock, mDisconnectListenerMock, messageServerMock};
    }
}

TEST_F(SocketServerTest, must_stop_messageServer_on_stop_method)
{
    EXPECT_CALL(mMessageServerMock, stop()).Times(2);  // one more for destructor

    mSocketServer.stop();
}

TEST_F(SocketServerTest, must_sendMessage_on_send_method)
{
    ClientId expectedClientId{"expectedId"};
    common::OutBootdEvent expectedEvent{common::OutBootdEvent::cancelShutdownAnimation};
    EXPECT_CALL(mMessageServerMock, sendMessage(expectedClientId, expectedEvent)).Times(1);

    mSocketServer.send(expectedClientId, expectedEvent);
}

TEST_F(SocketServerTest, must_call_onMessageReady_on_onReadyRead_method)
{
    std::function<void(SessionID, common::InBootdEvent, int)> onReadyReadMethod;
    ClientId expectedClientId{"expectedId"};
    common::InBootdEvent expectedEvent{common::InBootdEvent::cameraReady};

    EXPECT_CALL(mMessageServerMock, setMessageHandler(_))
        .WillOnce(Invoke([&onReadyReadMethod](auto handler) { onReadyReadMethod = handler; }));
    EXPECT_CALL(mMessageReceiverMock, onMessageReady(expectedClientId, expectedEvent)).Times(1);

    mSocketServer.start();
    onReadyReadMethod(std::move(expectedClientId), expectedEvent, 1);
}

TEST_F(SocketServerTest, must_notify_disconnectListener_on_onConnectionClosed_method)
{
    std::function<void(SessionID)> onConnectionClosedMethod;
    ClientId expectedClientId{"expectedId"};

    EXPECT_CALL(mMessageServerMock, initialize(_, _))
        .WillOnce(Invoke([&onConnectionClosedMethod](auto, auto disconnectionHandler) {
            onConnectionClosedMethod = disconnectionHandler;
        }));
    EXPECT_CALL(mDisconnectListenerMock, onDisconnect(expectedClientId));

    mSocketServer.start();
    onConnectionClosedMethod(expectedClientId);
}

TEST_F(SocketServerTest, must_do_nothing_on_onNewConnection_method)
{
    StrictMock<IMessageReceiverMock> messageReceiverMock;
    StrictMock<IMessageServerMock> messageServerMock;
    StrictMock<IDisconnectListenerMock> disconnectListenerMock;
    std::function<void(SessionID)> onNewConnectionMethod;
    ClientId expectedClientId{"expectedId"};

    EXPECT_CALL(messageServerMock, initialize(_, _))
        .WillOnce(Invoke([&onNewConnectionMethod](auto connectionHandler, auto) {
            onNewConnectionMethod = connectionHandler;
        }));
    EXPECT_CALL(messageServerMock, setMessageHandler(_)).Times(1);
    EXPECT_CALL(messageServerMock, start).Times(1);
    EXPECT_CALL(messageServerMock, stop).Times(1);

    SocketServer socketServer{messageReceiverMock, disconnectListenerMock, messageServerMock};

    socketServer.start();
    onNewConnectionMethod(expectedClientId);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
