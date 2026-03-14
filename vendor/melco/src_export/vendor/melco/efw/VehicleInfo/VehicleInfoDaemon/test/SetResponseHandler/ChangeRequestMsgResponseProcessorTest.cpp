/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ChangeRequestMsgResponseProcessor.h"
#include "MockIReceivedMsgsAwaitingSending.h"
#include "MockISelfRebootRequester.h"
#include "MockISentMsgsAwaitingResponse.h"
#include "MockSequenceNumberGenerator.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::_;
using ::testing::ByMove;
using ::testing::NiceMock;
using ::testing::Return;

MATCHER_P(TimepointsNotEqual, changeRequestMsg, "")
{
    return ((changeRequestMsg->getResponseTimepoint() < arg->getResponseTimepoint()));
}

class ChangeRequestMsgResponseProcessorTest : public ::testing::Test {
protected:
    ChangeRequestMsgResponseProcessorTest()
        : mSignalIDs{1, 2, 3}
        , mChangeRequestMsgResponseProcessor{
              mMockISentMsgsAwaitingResponse, mMockIReceivedMsgsAwaitingSending,
              mMockSequenceNumberGenerator, mMockISelfRebootRequester}
    {
        ON_CALL(mMockISentMsgsAwaitingResponse, extractChangeRequestMsg(mSequenceNumber))
            .WillByDefault(
                Return(ByMove(std::make_unique<ChangeRequestMsg>(mSequenceNumber, mData))));
    }

    ~ChangeRequestMsgResponseProcessorTest() override;

    const uint8_t mSequenceNumberValue{1};
    const SequenceNumber mSequenceNumber{mSequenceNumberValue};
    const std::vector<ChangeRequestData> mData;
    const std::vector<int> mSignalIDs;

    NiceMock<MockISentMsgsAwaitingResponse> mMockISentMsgsAwaitingResponse;
    NiceMock<MockIReceivedMsgsAwaitingSending> mMockIReceivedMsgsAwaitingSending;
    NiceMock<MockSequenceNumberGenerator> mMockSequenceNumberGenerator;
    NiceMock<MockISelfRebootRequester> mMockISelfRebootRequester;

    ChangeRequestMsgResponseProcessor mChangeRequestMsgResponseProcessor;
};

TEST_F(ChangeRequestMsgResponseProcessorTest, trigger_all_destructors_for_different_memory_types)
{
    auto changeRequestMsgResponseProcessor{std::make_unique<ChangeRequestMsgResponseProcessor>(
        mMockISentMsgsAwaitingResponse, mMockIReceivedMsgsAwaitingSending,
        mMockSequenceNumberGenerator, mMockISelfRebootRequester)};
}

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
ChangeRequestMsgResponseProcessorTest::~ChangeRequestMsgResponseProcessorTest() {}

TEST_F(ChangeRequestMsgResponseProcessorTest, must_extract_change_request_msg_on_success)
{
    EXPECT_CALL(mMockISentMsgsAwaitingResponse, extractChangeRequestMsg(mSequenceNumber)).Times(1);

    mChangeRequestMsgResponseProcessor.onReceiveResponse(
        mSequenceNumberValue, SignalChangeResponseStatus::SUCCESS, mSignalIDs);
}

TEST_F(ChangeRequestMsgResponseProcessorTest, must_extract_change_request_msg_on_failure)
{
    EXPECT_CALL(mMockISentMsgsAwaitingResponse, extractChangeRequestMsg(mSequenceNumber)).Times(1);

    mChangeRequestMsgResponseProcessor.onReceiveResponse(
        mSequenceNumberValue, SignalChangeResponseStatus::FAILURE, mSignalIDs);
}

TEST_F(ChangeRequestMsgResponseProcessorTest, must_release_number_on_success)
{
    EXPECT_CALL(mMockSequenceNumberGenerator, releaseNumber(mSequenceNumber)).Times(1);

    mChangeRequestMsgResponseProcessor.onReceiveResponse(
        mSequenceNumberValue, SignalChangeResponseStatus::SUCCESS, mSignalIDs);
}

TEST_F(ChangeRequestMsgResponseProcessorTest, must_not_release_number_on_failure)
{
    EXPECT_CALL(mMockSequenceNumberGenerator, releaseNumber(mSequenceNumber)).Times(0);

    mChangeRequestMsgResponseProcessor.onReceiveResponse(
        mSequenceNumberValue, SignalChangeResponseStatus::FAILURE, mSignalIDs);
}

TEST_F(ChangeRequestMsgResponseProcessorTest, must_put_failed_msg_into_ReceivedMsgsAwaitingSending)
{
    EXPECT_CALL(mMockIReceivedMsgsAwaitingSending, doAddChangeRequestMsg(_)).Times(1);

    mChangeRequestMsgResponseProcessor.onReceiveResponse(
        mSequenceNumberValue, SignalChangeResponseStatus::FAILURE, mSignalIDs);
}

TEST_F(ChangeRequestMsgResponseProcessorTest, must_request_reboot_on_three_or_more_sending_attepts)
{
    constexpr auto sendingAttemptsLimit{3};
    ON_CALL(mMockISentMsgsAwaitingResponse, extractChangeRequestMsg(mSequenceNumber))
        .WillByDefault(Return(ByMove(
            std::make_unique<ChangeRequestMsg>(mSequenceNumber, mData, sendingAttemptsLimit))));
    EXPECT_CALL(mMockISelfRebootRequester, requestSelfReboot()).Times(1);

    mChangeRequestMsgResponseProcessor.onReceiveResponse(
        mSequenceNumberValue, SignalChangeResponseStatus::FAILURE, mSignalIDs);
}

TEST_F(ChangeRequestMsgResponseProcessorTest,
       must_not_request_reboot_on_less_than_three_sending_attepts)
{
    constexpr auto sendingAttempts{2};
    ON_CALL(mMockISentMsgsAwaitingResponse, extractChangeRequestMsg(mSequenceNumber))
        .WillByDefault(Return(
            ByMove(std::make_unique<ChangeRequestMsg>(mSequenceNumber, mData, sendingAttempts))));
    EXPECT_CALL(mMockISelfRebootRequester, requestSelfReboot()).Times(0);

    mChangeRequestMsgResponseProcessor.onReceiveResponse(
        mSequenceNumberValue, SignalChangeResponseStatus::FAILURE, mSignalIDs);
}

TEST_F(ChangeRequestMsgResponseProcessorTest, must_update_response_timepoint)
{
    auto changeRequestMsg{std::make_unique<ChangeRequestMsg>(mSequenceNumber, mData)};
    changeRequestMsg->setRequestTimepoint(std::chrono::steady_clock::now());

    EXPECT_CALL(mMockIReceivedMsgsAwaitingSending,
                doAddChangeRequestMsg(TimepointsNotEqual(changeRequestMsg.get())))
        .Times(1);

    mChangeRequestMsgResponseProcessor.onReceiveResponse(
        mSequenceNumberValue, SignalChangeResponseStatus::FAILURE, mSignalIDs);
}

TEST_F(ChangeRequestMsgResponseProcessorTest, must_ignore_unknown_sequence_number)
{
    ON_CALL(mMockISentMsgsAwaitingResponse, extractChangeRequestMsg(mSequenceNumber))
        .WillByDefault(Return(ByMove(std::unique_ptr<ChangeRequestMsg>())));

    EXPECT_CALL(mMockIReceivedMsgsAwaitingSending, doAddChangeRequestMsg(_)).Times(0);
    EXPECT_CALL(mMockISelfRebootRequester, requestSelfReboot()).Times(0);
    EXPECT_CALL(mMockSequenceNumberGenerator, releaseNumber(_)).Times(0);

    mChangeRequestMsgResponseProcessor.onReceiveResponse(
        mSequenceNumberValue, SignalChangeResponseStatus::SUCCESS, mSignalIDs);
}

TEST_F(ChangeRequestMsgResponseProcessorTest,
       must_update_message_on_failure_if_max_sending_attempts_not_reached)
{
    const int signalId{3};
    std::vector<ChangeRequestData> changeRequestData{{1, {}, 2, signalId}};
    const std::vector<int> signalIDs{std::initializer_list<int>{signalId}};

    ON_CALL(mMockISentMsgsAwaitingResponse, extractChangeRequestMsg(mSequenceNumber))
        .WillByDefault(
            Return(ByMove(std::make_unique<ChangeRequestMsg>(mSequenceNumber, changeRequestData))));

    EXPECT_CALL(mMockIReceivedMsgsAwaitingSending, doAddChangeRequestMsg(_)).Times(1);

    mChangeRequestMsgResponseProcessor.onReceiveResponse(
        mSequenceNumberValue, SignalChangeResponseStatus::FAILURE, signalIDs);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
