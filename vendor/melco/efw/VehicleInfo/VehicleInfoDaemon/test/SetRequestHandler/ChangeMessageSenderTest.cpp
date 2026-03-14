/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <ChangeMessageSender.h>

#include "MockChangeMessageProvider.h"
#include "MockCpuComChangeSender.h"
#include "MockIChangeMessageSenderListener.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <chrono>
#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::_;
using ::testing::ByMove;
using ::testing::Eq;
using ::testing::Gt;
using ::testing::Lt;
using ::testing::NiceMock;
using ::testing::Return;

class ChangeMessageSenderTest : public ::testing::Test {
public:
    ChangeMessageSenderTest()
        : mSequenceNumber{13}
        , mChangeRequests{{0, {0x01, 0x03, 0x05}, 0, 0}, {1, {0x07, 0x09, 0x11}, 1, 1}}
        , mChangeRequestMsg{std::make_unique<ChangeRequestMsg>(mSequenceNumber, mChangeRequests)}
        , mChangeRequestMsgRaw{mChangeRequestMsg.get()}
        , mChangeMessageSender{mMockCpuComChangeSender}
    {
        mChangeMessageSender.setChangeMessageProvider(mMockChangeMessageProvider);
        mChangeMessageSender.subscribe(mMockMessageListener);

        ON_CALL(mMockChangeMessageProvider, build())
            .WillByDefault(Return(ByMove(std::move(mChangeRequestMsg))));
    }
    ~ChangeMessageSenderTest() override;

    const SequenceNumber mSequenceNumber;
    const std::vector<ChangeRequestData> mChangeRequests;
    std::unique_ptr<ChangeRequestMsg> mChangeRequestMsg;
    const ChangeRequestMsg* mChangeRequestMsgRaw;

    NiceMock<MockCpuComChangeSender> mMockCpuComChangeSender;
    NiceMock<MockChangeMessageProvider> mMockChangeMessageProvider;
    NiceMock<MockIChangeMessageSenderListener> mMockMessageListener;

    ChangeMessageSender mChangeMessageSender;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
ChangeMessageSenderTest::~ChangeMessageSenderTest() {}

TEST_F(ChangeMessageSenderTest, trigger_all_destructors_for_different_memory_types)
{
    auto changeMessageSender{std::make_unique<ChangeMessageSender>(mMockCpuComChangeSender)};
}

TEST_F(ChangeMessageSenderTest, must_obtain_a_ChangeRequest_message_when_called)
{
    EXPECT_CALL(mMockChangeMessageProvider, build()).Times(1);
    mChangeMessageSender();
}

TEST_F(ChangeMessageSenderTest, must_send_a_message_if_it_is_not_empty)
{
    EXPECT_CALL(mMockCpuComChangeSender, send(mChangeRequestMsgRaw->getRawMsg())).Times(1);
    mChangeMessageSender();
}

TEST_F(ChangeMessageSenderTest, must_NOT_send_a_message_if_it_is_empty)
{
    ON_CALL(mMockChangeMessageProvider, build()).WillByDefault(Return(ByMove(nullptr)));

    EXPECT_CALL(mMockCpuComChangeSender, send(_)).Times(0);
    mChangeMessageSender();
}

TEST_F(ChangeMessageSenderTest, unsetChangeMessageProvider)
{
    ChangeMessageSender changeMessageSender{mMockCpuComChangeSender};

    EXPECT_CALL(mMockCpuComChangeSender, send(_)).Times(0);
    changeMessageSender();
}

TEST_F(ChangeMessageSenderTest, must_send_notification_when_msg_was_sent_to_CpuComDaemon)
{
    EXPECT_CALL(mMockMessageListener, doOnMsgSend(Eq(mChangeRequestMsgRaw))).Times(1);
    mChangeMessageSender();
}

TEST_F(ChangeMessageSenderTest, must_NOT_send_notification_if_msg_was_not_sent)
{
    ON_CALL(mMockChangeMessageProvider, build()).WillByDefault(Return(ByMove(nullptr)));

    EXPECT_CALL(mMockMessageListener, doOnMsgSend(_)).Times(0);
    mChangeMessageSender();
}

TEST_F(ChangeMessageSenderTest, must_NOT_send_notification_if_listener_is_nullptr)
{
    ChangeMessageSender emptyChangeMessageSender{mMockCpuComChangeSender};

    EXPECT_CALL(mMockMessageListener, doOnMsgSend(_)).Times(0);
    emptyChangeMessageSender();
}

TEST_F(ChangeMessageSenderTest, must_NOT_send_notification_if_listener_is_unsubscribed)
{
    mChangeMessageSender.unsubscribe(mMockMessageListener);
    EXPECT_CALL(mMockMessageListener, doOnMsgSend(_)).Times(0);
    mChangeMessageSender();
}

TEST_F(ChangeMessageSenderTest, sendMsg_method_must_send_a_message_if_message_is_not_empty)
{
    auto changeRequestMsg{std::make_unique<ChangeRequestMsg>(mSequenceNumber, mChangeRequests)};
    EXPECT_CALL(mMockCpuComChangeSender, send(changeRequestMsg->getRawMsg())).Times(1);
    mChangeMessageSender.sendMsg(std::move(changeRequestMsg));
}

TEST_F(ChangeMessageSenderTest, sendMsg_method_must_NOT_send_a_message_if_message_is_empty)
{
    std::vector<ChangeRequestData> emptyData;
    auto changeRequestMsg{std::make_unique<ChangeRequestMsg>(mSequenceNumber, emptyData)};

    EXPECT_CALL(mMockCpuComChangeSender, send(_)).Times(0);
    mChangeMessageSender.sendMsg(std::move(changeRequestMsg));
}

TEST_F(ChangeMessageSenderTest, sendMsg_method_must_NOT_obtain_a_message_from_MessageProvider)
{
    auto changeRequestMsg{std::make_unique<ChangeRequestMsg>(mSequenceNumber, mChangeRequests)};

    EXPECT_CALL(mMockChangeMessageProvider, build()).Times(0);
    mChangeMessageSender.sendMsg(std::move(changeRequestMsg));
    mChangeMessageSender.sendMsg(nullptr);
}

TEST_F(ChangeMessageSenderTest, sendMsg_method_must_update_RequestTimepoint_if_message_was_sent)
{
    auto changeRequestMsg{std::make_unique<ChangeRequestMsg>(mSequenceNumber, mChangeRequests)};
    const auto changeRequestMsgRaw{changeRequestMsg.get()};

    const auto timeBeforeCall{std::chrono::steady_clock::now()};
    mChangeMessageSender.sendMsg(std::move(changeRequestMsg));
    const auto timeAfterCall{std::chrono::steady_clock::now()};

    EXPECT_THAT(timeBeforeCall, Lt(changeRequestMsgRaw->getRequestTimepoint()));
    EXPECT_THAT(timeAfterCall, Gt(changeRequestMsgRaw->getRequestTimepoint()));
}

TEST_F(ChangeMessageSenderTest,
       sendMsg_method_must_increase_SentRequestsCounter_if_message_was_sent)
{
    auto changeRequestMsg{std::make_unique<ChangeRequestMsg>(mSequenceNumber, mChangeRequests)};
    const auto changeRequestMsgRaw{changeRequestMsg.get()};
    const auto sentRequestsCounter{changeRequestMsg->getSentRequestsCounter()};

    mChangeMessageSender.sendMsg(std::move(changeRequestMsg));
    EXPECT_THAT(sentRequestsCounter, Lt(changeRequestMsgRaw->getSentRequestsCounter()));
}

TEST_F(ChangeMessageSenderTest,
       must_update_RequestTimepoint_if_message_was_sent_when_called_as_func)
{
    const auto timeBeforeCall{std::chrono::steady_clock::now()};
    mChangeMessageSender();
    const auto timeAfterCall{std::chrono::steady_clock::now()};

    EXPECT_THAT(timeBeforeCall, Lt(mChangeRequestMsgRaw->getRequestTimepoint()));
    EXPECT_THAT(timeAfterCall, Gt(mChangeRequestMsgRaw->getRequestTimepoint()));
}

TEST_F(ChangeMessageSenderTest,
       must_increase_SentRequestsCounter_if_message_was_sent_when_called_as_func)
{
    const auto sentRequestsCounter{mChangeRequestMsgRaw->getSentRequestsCounter()};
    mChangeMessageSender();
    EXPECT_THAT(sentRequestsCounter, Lt(mChangeRequestMsgRaw->getSentRequestsCounter()));
}

TEST_F(ChangeMessageSenderTest, unsubscribe_DifferentListener_has_no_effect_on_CurrentListener)
{
    NiceMock<MockIChangeMessageSenderListener> differentListener;
    mChangeMessageSender.unsubscribe(differentListener);
    EXPECT_CALL(mMockMessageListener, doOnMsgSend(_)).Times(1);
    mChangeMessageSender();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
