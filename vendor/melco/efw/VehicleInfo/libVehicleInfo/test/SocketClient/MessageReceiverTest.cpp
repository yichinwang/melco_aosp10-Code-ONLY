/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MessageReceiver.h"
#include "IRawMessageReceiverMock.h"

#include <gtest/gtest.h>

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

using namespace testing;

class MessageReceiverTest : public Test {
protected:
    void SetUp() override {}
    void TearDown() override {}

    MessageReceiver mMessageReceiver;
};

TEST_F(MessageReceiverTest, trigger_all_destructors_for_different_memory_types)
{
    auto messageReceiver{std::make_unique<MessageReceiver>()};
}

/**
 * Verifies that onReceive() function from the interface IRawMessageReceiver
 * can be called when a message comes.
 */
TEST_F(MessageReceiverTest, baseTest)
{
    common::MessageType mt1 = common::MessageType::GET_REQUEST;
    common::MessageType mt2 = common::MessageType::SET_REQUEST;

    auto* rawReceiver1 = new IRawMessageReceiverMock();
    auto* rawReceiver2 = new IRawMessageReceiverMock();

    std::shared_ptr<IRawMessageReceiver> res1(rawReceiver1);
    std::shared_ptr<IRawMessageReceiver> res2(rawReceiver2);

    EXPECT_CALL(*rawReceiver1, onReceive(mt1, _)).Times(1);
    EXPECT_CALL(*rawReceiver2, onReceive(mt2, _)).Times(1);

    mMessageReceiver.registerReceiver(mt1, res1);
    mMessageReceiver.registerReceiver(mt2, res2);

    mMessageReceiver.onReadyRead(mt1, {});
    mMessageReceiver.onReadyRead(mt2, {});
}

/**
 * Verifies that nothing calls if wrong receiver is registered.
 */
TEST_F(MessageReceiverTest, WrongReceiver)
{
    common::MessageType mt1 = common::MessageType::GET_REQUEST;
    common::MessageType mt2 = common::MessageType::SET_REQUEST;

    auto* rawReceiver = new IRawMessageReceiverMock();

    std::shared_ptr<IRawMessageReceiver> res(rawReceiver);

    EXPECT_CALL(*rawReceiver, onReceive(mt1, _)).Times(0);

    mMessageReceiver.registerReceiver(mt1, res);

    mMessageReceiver.onReadyRead(mt2, {});
}

/**
 * Verifies that nothing calls if a receiver is empty.
 */
TEST_F(MessageReceiverTest, EmptyReceiver)
{
    common::MessageType mt1 = common::MessageType::GET_REQUEST;
    common::MessageType mt2 = common::MessageType::SET_REQUEST;

    auto* rawReceiver1 = new IRawMessageReceiverMock();
    auto* rawReceiver2 = new IRawMessageReceiverMock();

    std::shared_ptr<IRawMessageReceiver> res1;
    std::shared_ptr<IRawMessageReceiver> res2;

    EXPECT_CALL(*rawReceiver1, onReceive(mt1, _)).Times(0);
    EXPECT_CALL(*rawReceiver2, onReceive(mt2, _)).Times(0);

    mMessageReceiver.registerReceiver(mt1, res1);
    mMessageReceiver.registerReceiver(mt2, res2);

    mMessageReceiver.onReadyRead(mt1, {});
    mMessageReceiver.onReadyRead(mt2, {});

    delete rawReceiver1;
    delete rawReceiver2;
}

/**
 * Verifies that only one receiver may be registered for
 * one message type.
 */
TEST_F(MessageReceiverTest, TwoReceiversForOneMessageType)
{
    common::MessageType mt1 = common::MessageType::GET_REQUEST;

    auto* rawReceiver1 = new IRawMessageReceiverMock();
    auto* rawReceiver2 = new IRawMessageReceiverMock();

    std::shared_ptr<IRawMessageReceiver> res1(rawReceiver1);
    std::shared_ptr<IRawMessageReceiver> res2(rawReceiver2);

    EXPECT_CALL(*rawReceiver1, onReceive(mt1, _)).Times(1);
    EXPECT_CALL(*rawReceiver2, onReceive(mt1, _)).Times(0);

    mMessageReceiver.registerReceiver(mt1, res1);
    mMessageReceiver.registerReceiver(mt1, res2);

    mMessageReceiver.onReadyRead(mt1, {});
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
