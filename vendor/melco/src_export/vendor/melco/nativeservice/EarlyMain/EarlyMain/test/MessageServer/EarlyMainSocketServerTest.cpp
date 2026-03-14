/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IDisconnectListenerMock.h"
#include "IMessageReceiverMock.h"
#include "IMessageServerMock.h"

#include "EarlyMainSocketServer.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::StrictMock;
using ::testing::Test;

class EarlyMainSocketServerTest : public Test {
protected:
    EarlyMainSocketServerTest()
        : mEarlyMainSocketServer{mMessageServerMock, mMessageReceiverMock, mDisconnectListenerMock}
    {
    }

    const int mClientId{1111};  // random
    const std::vector<uint8_t> mTestData{};

    NiceMock<IMessageServerMock> mMessageServerMock;
    NiceMock<IMessageReceiverMock> mMessageReceiverMock;
    NiceMock<IDisconnectListenerMock> mDisconnectListenerMock;

    EarlyMainSocketServer mEarlyMainSocketServer;
};

TEST_F(EarlyMainSocketServerTest, trigger_destructors_for_different_memory_type)
{
    auto earlyMainSocketServer{std::make_unique<EarlyMainSocketServer>(
        mMessageServerMock, mMessageReceiverMock, mDisconnectListenerMock)};
}

TEST_F(EarlyMainSocketServerTest, must_call_init_from_messageServer_on_start_method)
{
    EXPECT_CALL(mMessageServerMock, init(_, _, _));

    mEarlyMainSocketServer.start();
}

TEST_F(EarlyMainSocketServerTest, must_call_start_from_messageServer_on_start_method)
{
    EXPECT_CALL(mMessageServerMock, start());

    mEarlyMainSocketServer.start();
}

TEST_F(EarlyMainSocketServerTest, must_call_onDisconnect_from_disconnectListener)
{
    EXPECT_CALL(mDisconnectListenerMock, onDisconnect(mClientId));

    mEarlyMainSocketServer.onDisconnect(mClientId);
}

TEST_F(EarlyMainSocketServerTest, must_do_nothing_on_onConnect_method)
{
    StrictMock<IMessageServerMock> messageServerMock;
    StrictMock<IMessageReceiverMock> messageReceiverMock;
    StrictMock<IDisconnectListenerMock> disconnectListenerMock;

    EarlyMainSocketServer earlyMainSocketServer{messageServerMock, messageReceiverMock,
                                                disconnectListenerMock};
    earlyMainSocketServer.onConnect(mClientId);
}

TEST_F(EarlyMainSocketServerTest, must_call_onMessageReady_in_onReadyReady_method)
{
    const auto expectedEvent{common::InEarlyMainEvent::earlyCameraReady};  // random event

    EXPECT_CALL(mMessageReceiverMock, onMessageReady(mClientId, expectedEvent, mTestData));

    mEarlyMainSocketServer.onReadyRead(mClientId, expectedEvent, mTestData);
}

TEST_F(EarlyMainSocketServerTest, must_call_sendMessage_in_send_method)
{
    EXPECT_CALL(mMessageServerMock, sendMessage(mClientId, mTestData));

    mEarlyMainSocketServer.send(mClientId, mTestData);
}

TEST_F(EarlyMainSocketServerTest, must_call_stop_from_message_server)
{
    EXPECT_CALL(mMessageServerMock, stop());

    mEarlyMainSocketServer.stop();
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
