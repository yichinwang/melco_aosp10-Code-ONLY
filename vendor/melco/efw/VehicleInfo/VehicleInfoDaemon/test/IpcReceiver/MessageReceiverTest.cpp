/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MessageReceiver.h"
#include "MockIRawMessageReceiver.h"

#include <gtest/gtest.h>

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::_;
using ::testing::NiceMock;

class MessageReceiverTest : public ::testing::Test {
protected:
    MessageReceiverTest()
        : mMockIRawMessageReceiver{std::make_shared<NiceMock<MockIRawMessageReceiver>>()}
    {
    }
    ~MessageReceiverTest() override;

    std::shared_ptr<NiceMock<MockIRawMessageReceiver>> mMockIRawMessageReceiver;

    MessageReceiver mMessageReceiver;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
MessageReceiverTest::~MessageReceiverTest() {}

TEST_F(MessageReceiverTest, trigger_all_destructors_for_different_memory_types)
{
    auto messageReceiver{std::make_unique<MessageReceiver>()};
}

TEST_F(MessageReceiverTest, onMessageReady_method_must_call_onReceive_method_based_on_MessageType)
{
    const int clientId = 0;
    const auto messageType = common::MessageType::GET_REQUEST;

    mMessageReceiver.registerReceiver(messageType, mMockIRawMessageReceiver);

    EXPECT_CALL(*mMockIRawMessageReceiver, onReceive(_, _, _));

    mMessageReceiver.onMessageReady(clientId, messageType, {});
}

TEST_F(MessageReceiverTest, registerReceiver_method_must_handle_nullptr_receiver)
{
    const auto messageType = common::MessageType::GET_REQUEST;

    EXPECT_CALL(*mMockIRawMessageReceiver, onReceive(_, _, _)).Times(0);

    mMessageReceiver.registerReceiver(messageType, nullptr);
}

TEST_F(
    MessageReceiverTest,
    registerReceiver_method_must_handle_case_when_receiver_for_this_msg_type_is_already_registered)
{
    const int clientId = 0;
    const auto messageType = common::MessageType::GET_REQUEST;

    EXPECT_CALL(*mMockIRawMessageReceiver, onReceive(_, _, _)).Times(1);

    mMessageReceiver.registerReceiver(messageType, mMockIRawMessageReceiver);
    mMessageReceiver.registerReceiver(messageType, mMockIRawMessageReceiver);

    mMessageReceiver.onMessageReady(clientId, messageType, {});
}

TEST_F(MessageReceiverTest,
       onMessageReady_method_must_handle_case_when_MessageType_received_is_not_registered)
{
    const int clientId = 0;
    const auto messageType = common::MessageType::GET_REQUEST;

    EXPECT_CALL(*mMockIRawMessageReceiver, onReceive(_, _, _)).Times(0);

    mMessageReceiver.onMessageReady(clientId, messageType, {});
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
