/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ReceivedMsgsAwaitingSending.h"
#include "MockISteadyTimeProvider.h"
#include "MockITimerCtrl.h"

#include <gtest/gtest.h>

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using std::chrono::duration_cast;
using std::chrono::milliseconds;
using std::chrono::nanoseconds;
using std::chrono::steady_clock;
using std::chrono::time_point;
using ::testing::_;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::Test;

using namespace ::std::chrono_literals;

class ReceivedMsgsAwaitingSendingTest : public Test {
protected:
    ReceivedMsgsAwaitingSendingTest()
        : mReceivedMsgsAwaitingSending{mMockITimerCtrl, mMockISteadyTimeProvider, mMaxWaitTime}
    {
    }
    ~ReceivedMsgsAwaitingSendingTest() override;

    void removeAllMessagesThatExpired(ChangeRequestMsg* const msg,
                                      const std::chrono::steady_clock::time_point& timepoint);

    const milliseconds mMaxWaitTime{30};
    const std::chrono::time_point<std::chrono::steady_clock> mTimepointNow =
        std::chrono::steady_clock::now();

    const SequenceNumber mSeqNum1{1};
    const SequenceNumber mSeqNum2{2};
    const SequenceNumber mSeqNum3{3};

    const std::vector<ChangeRequestData> mData1;
    const std::vector<ChangeRequestData> mData2;
    const std::vector<ChangeRequestData> mData3;

    std::unique_ptr<ChangeRequestMsg> mMsg1 = std::make_unique<ChangeRequestMsg>(mSeqNum1, mData1);
    std::unique_ptr<ChangeRequestMsg> mMsg2 = std::make_unique<ChangeRequestMsg>(mSeqNum2, mData2);
    std::unique_ptr<ChangeRequestMsg> mMsg3 = std::make_unique<ChangeRequestMsg>(mSeqNum3, mData3);

    NiceMock<MockITimerCtrl> mMockITimerCtrl;
    NiceMock<MockISteadyTimeProvider> mMockISteadyTimeProvider;

    ReceivedMsgsAwaitingSending mReceivedMsgsAwaitingSending;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
ReceivedMsgsAwaitingSendingTest::~ReceivedMsgsAwaitingSendingTest(){};

void ReceivedMsgsAwaitingSendingTest::removeAllMessagesThatExpired(
    ChangeRequestMsg* const msg,
    const std::chrono::steady_clock::time_point& timepoint)
{
    msg->setResponseTimepoint(timepoint);
    auto expiredMsgs = mReceivedMsgsAwaitingSending.extractMsgsToSend();

    ASSERT_EQ(expiredMsgs.size(), static_cast<size_t>(1));

    if (expiredMsgs.size()) {
        ASSERT_EQ(expiredMsgs.at(0).get(), msg);
    }
}

TEST_F(ReceivedMsgsAwaitingSendingTest, trigger_all_destructors_for_different_memory_types)
{
    auto receivedMsgsAwaitingSending{std::make_unique<ReceivedMsgsAwaitingSending>(
        mMockITimerCtrl, mMockISteadyTimeProvider, mMaxWaitTime)};
}

TEST_F(ReceivedMsgsAwaitingSendingTest, should_not_start_timer_if_add_new_nullptr_msg)
{
    EXPECT_CALL(mMockITimerCtrl, startTimer(TimerId::WaitBeforeRepeatSetRequest)).Times(0);
    mReceivedMsgsAwaitingSending.addChangeRequestMsg(nullptr);
}

TEST_F(ReceivedMsgsAwaitingSendingTest, should_start_timer_if_add_new_msg_and_is_no_other_elements)
{
    auto timepointNow = std::chrono::steady_clock::now();
    mMsg1->setResponseTimepoint(timepointNow);
    ON_CALL(mMockISteadyTimeProvider, now()).WillByDefault(Return(timepointNow));

    EXPECT_CALL(mMockITimerCtrl, resetTimer(TimerId::WaitBeforeRepeatSetRequest,
                                            duration_cast<nanoseconds>(mMaxWaitTime)))
        .Times(1);
    mReceivedMsgsAwaitingSending.addChangeRequestMsg(std::move(mMsg1));
}

TEST_F(ReceivedMsgsAwaitingSendingTest,
       should_not_start_timer_if_add_new_msg_and_there_are_other_elements)
{
    auto timepointNow = std::chrono::steady_clock::now();
    mMsg1->setResponseTimepoint(timepointNow);
    ON_CALL(mMockISteadyTimeProvider, now()).WillByDefault(Return(timepointNow));

    EXPECT_CALL(mMockITimerCtrl, resetTimer(TimerId::WaitBeforeRepeatSetRequest,
                                            duration_cast<nanoseconds>(mMaxWaitTime)))
        .Times(1);
    mReceivedMsgsAwaitingSending.addChangeRequestMsg(std::move(mMsg1));
    mReceivedMsgsAwaitingSending.addChangeRequestMsg(std::move(mMsg2));
    mReceivedMsgsAwaitingSending.addChangeRequestMsg(std::move(mMsg3));
}

/**
 * In this test only first message should be removed when extractMsgsToSend()
 */
TEST_F(ReceivedMsgsAwaitingSendingTest, should_remove_message_that_expired)
{
    auto timepointNow = std::chrono::steady_clock::now();

    const auto rawMsg1 = mMsg1.get();

    mMsg1->setResponseTimepoint(timepointNow);  // should be removed
    mMsg2->setResponseTimepoint(timepointNow + 10ms);
    mMsg3->setResponseTimepoint(timepointNow + 12ms);

    mReceivedMsgsAwaitingSending.addChangeRequestMsg(std::move(mMsg1));
    mReceivedMsgsAwaitingSending.addChangeRequestMsg(std::move(mMsg2));
    mReceivedMsgsAwaitingSending.addChangeRequestMsg(std::move(mMsg3));

    ON_CALL(mMockISteadyTimeProvider, now())
        .WillByDefault(Return(timepointNow + mMaxWaitTime + 1ms));

    auto expiredMsgs = mReceivedMsgsAwaitingSending.extractMsgsToSend();

    ASSERT_EQ(expiredMsgs.size(), static_cast<size_t>(1));

    if (expiredMsgs.size()) {
        ASSERT_EQ(expiredMsgs.at(0).get(), rawMsg1);
    }
}

/**
 * In this test first and second messages should be removed when extractMsgsToSend()
 */
TEST_F(ReceivedMsgsAwaitingSendingTest, should_remove_messages_that_expired)
{
    const auto rawMsg1 = mMsg1.get();
    const auto rawMsg2 = mMsg2.get();

    mMsg1->setResponseTimepoint(mTimepointNow);  // should be removed
    mMsg2->setResponseTimepoint(mTimepointNow);  // should be removed
    mMsg3->setResponseTimepoint(mTimepointNow + 12ms);

    mReceivedMsgsAwaitingSending.addChangeRequestMsg(std::move(mMsg1));
    mReceivedMsgsAwaitingSending.addChangeRequestMsg(std::move(mMsg2));
    mReceivedMsgsAwaitingSending.addChangeRequestMsg(std::move(mMsg3));

    ON_CALL(mMockISteadyTimeProvider, now())
        .WillByDefault(Return(mTimepointNow + mMaxWaitTime + 1ms));

    auto expiredMsgs = mReceivedMsgsAwaitingSending.extractMsgsToSend();

    ASSERT_EQ(expiredMsgs.size(), static_cast<size_t>(2));

    if (expiredMsgs.size()) {
        auto condition1 =
            (expiredMsgs.at(0).get() == rawMsg1) && (expiredMsgs.at(1).get() == rawMsg2);
        auto condition2 =
            (expiredMsgs.at(0).get() == rawMsg2) && (expiredMsgs.at(1).get() == rawMsg1);
        ASSERT_TRUE(condition1 || condition2);
    }
}

/**
 * In this test only first message should be removed when extractMsgsToSend()
 */
TEST_F(ReceivedMsgsAwaitingSendingTest, should_not_remove_message_if_there_are_not_expired)
{
    mMsg1->setResponseTimepoint(mTimepointNow + 5ms);
    mMsg2->setResponseTimepoint(mTimepointNow + 10ms);
    mMsg3->setResponseTimepoint(mTimepointNow + 12ms);

    mReceivedMsgsAwaitingSending.addChangeRequestMsg(std::move(mMsg1));
    mReceivedMsgsAwaitingSending.addChangeRequestMsg(std::move(mMsg2));
    mReceivedMsgsAwaitingSending.addChangeRequestMsg(std::move(mMsg3));

    ON_CALL(mMockISteadyTimeProvider, now())
        .WillByDefault(Return(mTimepointNow + mMaxWaitTime + 1ms));

    auto expiredMsgs = mReceivedMsgsAwaitingSending.extractMsgsToSend();

    ASSERT_EQ(expiredMsgs.size(), static_cast<size_t>(0));
}

/**
 * In this test all messages should be removed
 */
TEST_F(ReceivedMsgsAwaitingSendingTest, should_remove_all_messages_that_expired)
{
    const auto rawMsg1 = mMsg1.get();
    const auto rawMsg2 = mMsg2.get();
    const auto rawMsg3 = mMsg3.get();

    rawMsg1->setResponseTimepoint(mTimepointNow);
    rawMsg2->setResponseTimepoint(mTimepointNow + 10ms);
    rawMsg3->setResponseTimepoint(mTimepointNow + 20ms);

    mReceivedMsgsAwaitingSending.addChangeRequestMsg(std::move(mMsg1));
    mReceivedMsgsAwaitingSending.addChangeRequestMsg(std::move(mMsg2));
    mReceivedMsgsAwaitingSending.addChangeRequestMsg(std::move(mMsg3));

    ON_CALL(mMockISteadyTimeProvider, now())
        .WillByDefault(Return(mTimepointNow + mMaxWaitTime + 1ms));

    // should be removed first message
    removeAllMessagesThatExpired(rawMsg1, mTimepointNow - 10ms);
    // should be removed second message
    removeAllMessagesThatExpired(rawMsg2, mTimepointNow - 10ms);
    // should be removed third message
    removeAllMessagesThatExpired(rawMsg3, mTimepointNow - 10ms);
}

TEST_F(ReceivedMsgsAwaitingSendingTest, shoul_not_start_timer_if_there_are_no_messages_after_remove)
{
    const auto rawMsg1 = mMsg1.get();

    rawMsg1->setResponseTimepoint(mTimepointNow);  // should be removed

    mReceivedMsgsAwaitingSending.addChangeRequestMsg(std::move(mMsg1));

    ON_CALL(mMockISteadyTimeProvider, now())
        .WillByDefault(Return(mTimepointNow + mMaxWaitTime + 1ms));
    EXPECT_CALL(mMockITimerCtrl, resetTimer(_, _)).Times(0);

    (void)mReceivedMsgsAwaitingSending.extractMsgsToSend();
}

TEST_F(ReceivedMsgsAwaitingSendingTest, shoul_restart_timer_if_there_are_messages_after_remove)
{
    auto timeDelay = 3ms;
    auto additionalMaxTimeWait = 1ms;

    const auto rawMsg1 = mMsg1.get();
    const auto rawMsg2 = mMsg2.get();
    const auto rawMsg3 = mMsg3.get();

    rawMsg1->setResponseTimepoint(mTimepointNow);              // will be deleted
    rawMsg2->setResponseTimepoint(mTimepointNow + timeDelay);  // oldest
    rawMsg3->setResponseTimepoint(mTimepointNow + timeDelay + 1ms);

    mReceivedMsgsAwaitingSending.addChangeRequestMsg(std::move(mMsg1));
    mReceivedMsgsAwaitingSending.addChangeRequestMsg(std::move(mMsg2));
    mReceivedMsgsAwaitingSending.addChangeRequestMsg(std::move(mMsg3));

    ON_CALL(mMockISteadyTimeProvider, now())
        .WillByDefault(Return(mTimepointNow + mMaxWaitTime + additionalMaxTimeWait));

    const auto timerId = TimerId::WaitBeforeRepeatSetRequest;
    const auto timerGap = duration_cast<nanoseconds>(timeDelay - additionalMaxTimeWait);
    EXPECT_CALL(mMockITimerCtrl, resetTimer(timerId, timerGap)).Times(1);

    (void)mReceivedMsgsAwaitingSending.extractMsgsToSend();
}

TEST_F(ReceivedMsgsAwaitingSendingTest,
       must_output_log_msg_if_attempting_to_add_ChangeRequestMsg_with_same_SequenceNumber)
{
    mReceivedMsgsAwaitingSending.addChangeRequestMsg(std::move(mMsg1));
    auto changeRequestMsgWithSameSequenceNumber =
        std::make_unique<ChangeRequestMsg>(mSeqNum1, mData1);
    mReceivedMsgsAwaitingSending.addChangeRequestMsg(
        std::move(changeRequestMsgWithSameSequenceNumber));
}

TEST_F(ReceivedMsgsAwaitingSendingTest, maximum_possible_response_timeout_is_equivalent_to_Now)
{
    const nanoseconds duration{0};

    EXPECT_CALL(mMockITimerCtrl, resetTimer(TimerId::WaitBeforeRepeatSetRequest, duration))
        .Times(1);

    mMsg1->setResponseTimepoint(time_point<steady_clock>::max());

    mReceivedMsgsAwaitingSending.addChangeRequestMsg(std::move(mMsg1));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
