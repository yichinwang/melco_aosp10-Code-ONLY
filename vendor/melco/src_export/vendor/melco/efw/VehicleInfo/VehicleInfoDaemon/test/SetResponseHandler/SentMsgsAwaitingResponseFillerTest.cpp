/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SentMsgsAwaitingResponseFiller.h"

#include "ChangeRequestMsg.h"
#include "MockISentMsgsAwaitingResponse.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::_;
using ::testing::Eq;
using ::testing::NiceMock;
using ::testing::Return;

class SentMsgsAwaitingResponseFillerTest : public ::testing::Test {
protected:
    SentMsgsAwaitingResponseFillerTest()
        : mSequenceNumber{13}
        , mChangeRequests{{0, {0x01, 0x03, 0x05}, 0, 0}, {1, {0x07, 0x09, 0x11}, 1, 1}}
        , mChangeRequestMsg{std::make_unique<ChangeRequestMsg>(mSequenceNumber, mChangeRequests)}
        , mSentMsgsAwaitingResponseFiller{mMockSentMsgsAwaitingResponse}
    {
    }

    ~SentMsgsAwaitingResponseFillerTest() override;

    const SequenceNumber mSequenceNumber;
    const std::vector<ChangeRequestData> mChangeRequests;
    std::unique_ptr<ChangeRequestMsg> mChangeRequestMsg;

    NiceMock<MockISentMsgsAwaitingResponse> mMockSentMsgsAwaitingResponse;

    SentMsgsAwaitingResponseFiller mSentMsgsAwaitingResponseFiller;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
SentMsgsAwaitingResponseFillerTest::~SentMsgsAwaitingResponseFillerTest() {}

TEST_F(SentMsgsAwaitingResponseFillerTest, trigger_all_destructors_for_different_memory_types)
{
    auto sentMsgsAwaitingResponseFiller{
        std::make_unique<SentMsgsAwaitingResponseFiller>(mMockSentMsgsAwaitingResponse)};
}

TEST_F(SentMsgsAwaitingResponseFillerTest,
       must_add_message_to_SentMsgsAwaitingResponse_when_onMsgSend_is_called)
{
    const auto testMsg = mChangeRequestMsg.get();

    EXPECT_CALL(mMockSentMsgsAwaitingResponse, doAddChangeRequestMsg(Eq(testMsg))).Times(1);

    mSentMsgsAwaitingResponseFiller.onMsgSend(std::move(mChangeRequestMsg));
}

TEST_F(SentMsgsAwaitingResponseFillerTest,
       must_NOT_add_message_to_SentMsgsAwaitingResponse_if_ChangeRequestMsg_is_nullptr)
{
    EXPECT_CALL(mMockSentMsgsAwaitingResponse, doAddChangeRequestMsg(_)).Times(0);

    mSentMsgsAwaitingResponseFiller.onMsgSend(nullptr);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
