/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RepeatRequestTimeoutHandler.h"
#include "MockIChangeMessageSender.h"
#include "MockIReceivedMsgsAwaitingSending.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::ReturnRef;
using ::testing::Test;

class RepeatRequestTimeoutHandlerTest : public Test {
protected:
    RepeatRequestTimeoutHandlerTest()
        : mMsg1{std::make_unique<ChangeRequestMsg>(mSeqNum1, std::vector<ChangeRequestData>{})}
        , mMsg2{std::make_unique<ChangeRequestMsg>(mSeqNum1, std::vector<ChangeRequestData>{})}
    {
    }
    ~RepeatRequestTimeoutHandlerTest() override;

    const SequenceNumber mSeqNum1{1};
    const SequenceNumber mSeqNum2{2};
    std::unique_ptr<ChangeRequestMsg> mMsg1;
    std::unique_ptr<ChangeRequestMsg> mMsg2;

    NiceMock<MockIReceivedMsgsAwaitingSending> mMockIReceivedMsgsAwaitingSending;
    NiceMock<MockIChangeMessageSender> mMockIChangeMessageSender;

    RepeatRequestTimeoutHandler mRepeatRequestTimeoutHandler{mMockIReceivedMsgsAwaitingSending,
                                                             mMockIChangeMessageSender};
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
RepeatRequestTimeoutHandlerTest::~RepeatRequestTimeoutHandlerTest() {}

TEST_F(RepeatRequestTimeoutHandlerTest, must_NOT_send_messages_if_there_are_no_awaiting_messages)
{
    std::vector<std::unique_ptr<ChangeRequestMsg>> awaitingMsgs;

    ON_CALL(mMockIReceivedMsgsAwaitingSending, doExtractMsgsToSend())
        .WillByDefault(ReturnRef(awaitingMsgs));

    EXPECT_CALL(mMockIChangeMessageSender, doSendMsg(_)).Times(0);

    mRepeatRequestTimeoutHandler();
}

TEST_F(RepeatRequestTimeoutHandlerTest, must_send_all_awaiting_messages_if_there_are_any)
{
    std::vector<std::unique_ptr<ChangeRequestMsg>> awaitingMsgs;

    auto rawMsg1 = mMsg1.get();
    auto rawMsg2 = mMsg2.get();

    awaitingMsgs.push_back(std::move(mMsg1));
    awaitingMsgs.push_back(std::move(mMsg2));

    ON_CALL(mMockIReceivedMsgsAwaitingSending, doExtractMsgsToSend())
        .WillByDefault(ReturnRef(awaitingMsgs));

    EXPECT_CALL(mMockIChangeMessageSender, doSendMsg(rawMsg1)).Times(1).RetiresOnSaturation();
    EXPECT_CALL(mMockIChangeMessageSender, doSendMsg(rawMsg2)).Times(1).RetiresOnSaturation();

    mRepeatRequestTimeoutHandler();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
