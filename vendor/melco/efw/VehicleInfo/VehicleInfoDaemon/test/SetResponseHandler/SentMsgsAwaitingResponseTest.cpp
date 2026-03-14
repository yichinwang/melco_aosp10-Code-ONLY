/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SentMsgsAwaitingResponse.h"
#include "MockISteadyTimeProvider.h"
#include "MockITimerCtrl.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::std::chrono::nanoseconds;
using ::std::chrono::seconds;
using ::std::chrono::steady_clock;
using ::std::chrono::time_point;
using ::testing::_;
using ::testing::Eq;
using ::testing::Gt;
using ::testing::NiceMock;
using ::testing::Return;

class SentMsgsAwaitingResponseTest : public ::testing::Test {
public:
    SentMsgsAwaitingResponseTest()
        : mSignalId{1}          // a random valid Signal Id.
        , mSequenceNumber1{13}  // a random valid sequence number.
        , mSequenceNumber2{14}  // a random valid sequence number.
        , mSequenceNumber3{17}  // a random valid sequence number.
        , mChangeRequests{{0, {0x01, 0x03, 0x05}, 0, 0},
                          {1, {0x07, 0x09, 0x11}, 1, mSignalId},
                          {2, {0x13, 0x15, 0x17}, 2, 2},
                          {3, {0x19, 0x21, 0x23}, 3, 3}}  // a random valid ChangeRequests data.
        , mChangeRequestMsg1{std::make_unique<ChangeRequestMsg>(mSequenceNumber1, mChangeRequests)}
        , mChangeRequestMsg1Raw{mChangeRequestMsg1.get()}
        , mChangeRequestMsg2{std::make_unique<ChangeRequestMsg>(mSequenceNumber2, mChangeRequests)}
        , mChangeRequestMsg2Raw{mChangeRequestMsg2.get()}
        , mChangeRequestMsg3{std::make_unique<ChangeRequestMsg>(mSequenceNumber3, mChangeRequests)}
        , mChangeRequestMsg3Raw{mChangeRequestMsg3.get()}
        , mSentMsgsAwaitingResponse{mMockITimerCtrl, MockTimeProvider, mNoResponseTimeout}
    {
        mChangeRequestMsg1->setRequestTimepoint(mPastTime - nanoseconds{2});
        mChangeRequestMsg2->setRequestTimepoint(mPastTime - nanoseconds{1});
        mChangeRequestMsg3->setRequestTimepoint(mPastTime);

        ON_CALL(MockTimeProvider, now()).WillByDefault(Return(mCurrentTime));
    }
    ~SentMsgsAwaitingResponseTest() override;

    const time_point<steady_clock> mCurrentTime{steady_clock::now()};
    const time_point<steady_clock> mPastTime{mCurrentTime - nanoseconds{1}};
    const time_point<steady_clock> mFutureTime{mCurrentTime + nanoseconds{1}};
    const nanoseconds mNoResponseTimeout{seconds{10}};

    const int mSignalId;
    const SequenceNumber mSequenceNumber1;
    const SequenceNumber mSequenceNumber2;
    const SequenceNumber mSequenceNumber3;
    const std::vector<ChangeRequestData> mChangeRequests;

    std::unique_ptr<ChangeRequestMsg> mChangeRequestMsg1;
    ChangeRequestMsg* const mChangeRequestMsg1Raw;
    std::unique_ptr<ChangeRequestMsg> mChangeRequestMsg2;
    ChangeRequestMsg* const mChangeRequestMsg2Raw;
    std::unique_ptr<ChangeRequestMsg> mChangeRequestMsg3;
    ChangeRequestMsg* const mChangeRequestMsg3Raw;

    NiceMock<MockITimerCtrl> mMockITimerCtrl;
    NiceMock<MockISteadyTimeProvider> MockTimeProvider;

    SentMsgsAwaitingResponse mSentMsgsAwaitingResponse;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
SentMsgsAwaitingResponseTest::~SentMsgsAwaitingResponseTest(){};

TEST_F(SentMsgsAwaitingResponseTest, trigger_all_destructors_for_different_memory_types)
{
    auto sentMsgsAwaitingResponse{std::make_unique<SentMsgsAwaitingResponse>(
        mMockITimerCtrl, MockTimeProvider, mNoResponseTimeout)};
}

TEST_F(SentMsgsAwaitingResponseTest, nullptr_message_must_NOT_break_addChangeRequestMsg_method)
{
    mSentMsgsAwaitingResponse.addChangeRequestMsg(nullptr);
}

TEST_F(SentMsgsAwaitingResponseTest,
       must_set_NoResponse_timer_when_adding_a_message_if_there_are_no_messages_present)
{
    EXPECT_CALL(mMockITimerCtrl, resetTimer(TimerId::WaitForSetRequestResponse, _)).Times(1);
    mSentMsgsAwaitingResponse.addChangeRequestMsg(std::move(mChangeRequestMsg1));
}

TEST_F(SentMsgsAwaitingResponseTest,
       must_set_NoResponse_timer_when_adding_a_message_based_on_request_time_of_the_message)
{
    const auto requestTimepoint{mChangeRequestMsg1->getRequestTimepoint()};
    const auto expectedTimePoint{requestTimepoint + mNoResponseTimeout};
    const auto expectedTimerDuration{
        expectedTimePoint > mCurrentTime ? expectedTimePoint - mCurrentTime : nanoseconds{0}};

    EXPECT_CALL(mMockITimerCtrl,
                resetTimer(TimerId::WaitForSetRequestResponse, Eq(expectedTimerDuration)))
        .Times(1);
    mSentMsgsAwaitingResponse.addChangeRequestMsg(std::move(mChangeRequestMsg1));
}

TEST_F(SentMsgsAwaitingResponseTest,
       must_NOT_set_NoResponse_timer_when_adding_a_message_if_there_are_messages_present)
{
    mSentMsgsAwaitingResponse.addChangeRequestMsg(std::move(mChangeRequestMsg1));

    EXPECT_CALL(mMockITimerCtrl, resetTimer(TimerId::WaitForSetRequestResponse, _)).Times(0);
    mSentMsgsAwaitingResponse.addChangeRequestMsg(std::move(mChangeRequestMsg2));
}

TEST_F(SentMsgsAwaitingResponseTest,
       must_NOT_set_NoResponse_timer_when_extracting_a_message_by_sequence_number)
{
    mSentMsgsAwaitingResponse.addChangeRequestMsg(std::move(mChangeRequestMsg1));

    EXPECT_CALL(mMockITimerCtrl, resetTimer(TimerId::WaitForSetRequestResponse, _)).Times(0);
    mSentMsgsAwaitingResponse.extractChangeRequestMsg(mChangeRequestMsg1Raw->getSequenceNumber());
}

TEST_F(SentMsgsAwaitingResponseTest,
       must_set_NoResponse_timer_when_extracting_expired_messages_if_there_are_messages_left)
{
    mSentMsgsAwaitingResponse.addChangeRequestMsg(std::move(mChangeRequestMsg1));

    EXPECT_CALL(mMockITimerCtrl, resetTimer(TimerId::WaitForSetRequestResponse, _)).Times(1);
    mSentMsgsAwaitingResponse.extractExpired();
}

TEST_F(SentMsgsAwaitingResponseTest,
       must_NOT_set_NoResponse_timer_when_extracting_expired_messages_if_there_are_no_messages_left)
{
    const auto expiredTime{mPastTime - mNoResponseTimeout};
    mChangeRequestMsg1->setRequestTimepoint(expiredTime);

    mSentMsgsAwaitingResponse.addChangeRequestMsg(std::move(mChangeRequestMsg1));

    EXPECT_CALL(mMockITimerCtrl, resetTimer(TimerId::WaitForSetRequestResponse, _)).Times(0);
    mSentMsgsAwaitingResponse.extractExpired();
}

TEST_F(
    SentMsgsAwaitingResponseTest,
    must_set_NoResponse_timer_for_the_oldest_message_request_time_when_extracting_expired_messages)
{
    const auto oldestTimePoint{mChangeRequestMsg1->getRequestTimepoint()};
    const auto expectedTimePoint{oldestTimePoint + mNoResponseTimeout};
    const auto expectedTimerDuration{
        expectedTimePoint > mCurrentTime ? expectedTimePoint - mCurrentTime : nanoseconds{0}};

    mSentMsgsAwaitingResponse.addChangeRequestMsg(std::move(mChangeRequestMsg2));
    mSentMsgsAwaitingResponse.addChangeRequestMsg(std::move(mChangeRequestMsg1));

    EXPECT_CALL(mMockITimerCtrl,
                resetTimer(TimerId::WaitForSetRequestResponse, Eq(expectedTimerDuration)))
        .Times(1);
    mSentMsgsAwaitingResponse.extractExpired();
}

TEST_F(SentMsgsAwaitingResponseTest, must_extract_all_expired_messages_when_requested_for_expired)
{
    const auto expiredTimeMsg1{mPastTime - mNoResponseTimeout - nanoseconds{1}};
    const auto expiredTimeMsg2{mPastTime - mNoResponseTimeout};
    mChangeRequestMsg1->setRequestTimepoint(expiredTimeMsg1);
    mChangeRequestMsg2->setRequestTimepoint(expiredTimeMsg2);

    mSentMsgsAwaitingResponse.addChangeRequestMsg(std::move(mChangeRequestMsg2));
    mSentMsgsAwaitingResponse.addChangeRequestMsg(std::move(mChangeRequestMsg1));

    auto messages{mSentMsgsAwaitingResponse.extractExpired()};
    int expectedNumberOfMsgs{2};
    ASSERT_THAT(static_cast<int>(messages.size()), Eq(expectedNumberOfMsgs));
    int found{0};
    for (const auto& msg : messages) {
        if (msg.get() == mChangeRequestMsg1Raw || msg.get() == mChangeRequestMsg2Raw) {
            ++found;
        }
    }
    EXPECT_THAT(found, Eq(expectedNumberOfMsgs));
}

TEST_F(SentMsgsAwaitingResponseTest, must_extract_only_expired_messages_when_requested_for_expired)
{
    const auto expiredTimeMsg1{mPastTime - mNoResponseTimeout};
    mChangeRequestMsg1->setRequestTimepoint(expiredTimeMsg1);

    mSentMsgsAwaitingResponse.addChangeRequestMsg(std::move(mChangeRequestMsg2));
    mSentMsgsAwaitingResponse.addChangeRequestMsg(std::move(mChangeRequestMsg3));
    mSentMsgsAwaitingResponse.addChangeRequestMsg(std::move(mChangeRequestMsg1));

    auto messages{mSentMsgsAwaitingResponse.extractExpired()};
    for (auto& msg : messages) {
        EXPECT_THAT(mCurrentTime, Gt(msg->getRequestTimepoint() + mNoResponseTimeout));
    }
}

TEST_F(SentMsgsAwaitingResponseTest, must_not_keep_expired_messages_after_extraction)
{
    const auto expiredTimeMsg1{mPastTime - mNoResponseTimeout};
    mChangeRequestMsg1->setRequestTimepoint(expiredTimeMsg1);

    mSentMsgsAwaitingResponse.addChangeRequestMsg(std::move(mChangeRequestMsg1));

    mSentMsgsAwaitingResponse.extractExpired();
    auto messages{mSentMsgsAwaitingResponse.extractExpired()};
    EXPECT_THAT(static_cast<int>(messages.size()), Eq(0));
}

TEST_F(SentMsgsAwaitingResponseTest, must_extract_correct_message_by_sequence_number)
{
    mSentMsgsAwaitingResponse.addChangeRequestMsg(std::move(mChangeRequestMsg2));
    mSentMsgsAwaitingResponse.addChangeRequestMsg(std::move(mChangeRequestMsg1));
    auto msg{mSentMsgsAwaitingResponse.extractChangeRequestMsg(
        mChangeRequestMsg1Raw->getSequenceNumber())};
    EXPECT_THAT(msg->getSequenceNumber(), Eq(mChangeRequestMsg1Raw->getSequenceNumber()));
}

TEST_F(SentMsgsAwaitingResponseTest, must_not_keep_a_message_after_extraction_by_sequence_number)
{
    mSentMsgsAwaitingResponse.addChangeRequestMsg(std::move(mChangeRequestMsg1));

    mSentMsgsAwaitingResponse.extractChangeRequestMsg(mChangeRequestMsg1Raw->getSequenceNumber());
    auto msg{mSentMsgsAwaitingResponse.extractChangeRequestMsg(
        mChangeRequestMsg1Raw->getSequenceNumber())};
    EXPECT_THAT(msg, Eq(nullptr));
}

TEST_F(SentMsgsAwaitingResponseTest,
       a_message_that_waits_for_a_response_for_more_than_10s_is_declared_as_expired)
{
    const auto notExpiredTime{mCurrentTime - mNoResponseTimeout};
    const auto expiredTime{notExpiredTime - nanoseconds{1}};
    mChangeRequestMsg1->setRequestTimepoint(expiredTime);
    mChangeRequestMsg2->setRequestTimepoint(notExpiredTime);

    mSentMsgsAwaitingResponse.addChangeRequestMsg(std::move(mChangeRequestMsg2));
    mSentMsgsAwaitingResponse.addChangeRequestMsg(std::move(mChangeRequestMsg1));

    auto messages{mSentMsgsAwaitingResponse.extractExpired()};
    int expectedNumberOfMsgs{1};
    ASSERT_THAT(static_cast<int>(messages.size()), Eq(expectedNumberOfMsgs));
    for (auto& msg : messages) {
        EXPECT_THAT(mCurrentTime, Gt(msg->getRequestTimepoint() + mNoResponseTimeout));
    }
}

TEST_F(SentMsgsAwaitingResponseTest,
       must_output_log_msg_if_attempting_to_add_ChangeRequestMsg_with_same_SequenceNumber)
{
    mSentMsgsAwaitingResponse.addChangeRequestMsg(std::move(mChangeRequestMsg1));

    auto changeRequestMsgWithSameSequenceNumber =
        std::make_unique<ChangeRequestMsg>(mSequenceNumber1, mChangeRequests);

    mSentMsgsAwaitingResponse.addChangeRequestMsg(
        std::move(changeRequestMsgWithSameSequenceNumber));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
