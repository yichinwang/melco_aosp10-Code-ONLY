/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ChangeRequestMsg.h"
#include "SequenceNumber.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class ChangeRequestMsgTest : public ::testing::Test {
protected:
    ChangeRequestMsgTest()
        : mSequenceNumber{13}
        , mSignalId{1}
        , mChangeRequest{1, {0x07, 0x09, 0x11}, 1, mSignalId}
        , mValidChangeRequests{{0, {0x01, 0x03, 0x05}, 0, 0},
                               mChangeRequest,
                               {2, {0x13, 0x15, 0x17}, 2, 2},
                               {3, {0x19, 0x21, 0x23}, 3, 3}}
        , mChangeRequestMsg{mSequenceNumber, mValidChangeRequests}
    {
    }
    ~ChangeRequestMsgTest() override;

    const SequenceNumber mSequenceNumber;  // can be any valid sequenceNumber with valid value
    const int mSignalId;
    const ChangeRequestData mChangeRequest;
    const std::vector<ChangeRequestData> mValidChangeRequests;

    ChangeRequestMsg mChangeRequestMsg;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
ChangeRequestMsgTest::~ChangeRequestMsgTest() {}

TEST_F(ChangeRequestMsgTest, getSequenceNumber_method_must_return_a_SequenceNumber_of_the_msg)
{
    const auto sequenceNumber = mChangeRequestMsg.getSequenceNumber();

    EXPECT_EQ(sequenceNumber.getValue(), mSequenceNumber.getValue());
}

TEST_F(ChangeRequestMsgTest,
       isChangeRequestPresentBySignalId_method_must_return_true_if_there_is_SignalId)
{
    EXPECT_TRUE(mChangeRequestMsg.isChangeRequestPresentBySignalId(mSignalId));
}

TEST_F(ChangeRequestMsgTest,
       isChangeRequestPresentBySignalId_method_must_return_false_if_there_is_no_SignalId)
{
    const int missingSignalId = 99;

    EXPECT_FALSE(mChangeRequestMsg.isChangeRequestPresentBySignalId(missingSignalId));
}

TEST_F(ChangeRequestMsgTest,
       getChangeRequestBySignalId_method_must_return_ChangeRequest_by_SignalId)
{
    const auto changeRequest = mChangeRequestMsg.getChangeRequestBySignalId(mSignalId);

    EXPECT_EQ(changeRequest, mChangeRequest);
}

TEST_F(ChangeRequestMsgTest,
       getChangeRequestBySignalId_method_must_return_empty_ChangeRequest_if_SignalId_not_found)
{
    const int unknownSignalId{4};

    const auto changeRequestData = mChangeRequestMsg.getChangeRequestBySignalId(unknownSignalId);

    ASSERT_TRUE(changeRequestData.mData.empty());
}

TEST_F(ChangeRequestMsgTest, getSentRequestsCounter_method_must_return_value_of_SentRequestsCounter)
{
    const int sentRequestsCounterExpected = 5;
    ChangeRequestMsg changeRequestMsg{mSequenceNumber, mValidChangeRequests,
                                      sentRequestsCounterExpected};

    const auto sentRequestsCounter = changeRequestMsg.getSentRequestsCounter();

    EXPECT_EQ(sentRequestsCounter, sentRequestsCounterExpected);
}

TEST_F(ChangeRequestMsgTest, SentRequestsCounter_must_be_zero_by_default)
{
    const int sentRequestsCounterDefault = 0;

    const auto sentRequestsCounter = mChangeRequestMsg.getSentRequestsCounter();

    EXPECT_EQ(sentRequestsCounter, sentRequestsCounterDefault);
}

TEST_F(ChangeRequestMsgTest,
       incrementSentRequestsCounterByOne_method_must_increment_SentRequestsCounter_by_one)
{
    const int sentRequestsCounterExpected = 1;

    mChangeRequestMsg.incrementSentRequestsCounterByOne();
    const auto sentRequestsCounter = mChangeRequestMsg.getSentRequestsCounter();

    EXPECT_EQ(sentRequestsCounter, sentRequestsCounterExpected);
}

TEST_F(ChangeRequestMsgTest, default_RequestTimepoint_must_be_zero)
{
    const std::chrono::time_point<std::chrono::steady_clock> requestTimepointDefault;

    const auto requestTimepoint = mChangeRequestMsg.getRequestTimepoint();

    EXPECT_EQ(requestTimepoint, requestTimepointDefault);
}

TEST_F(ChangeRequestMsgTest, setRequestTimepoint_method_must_set_a_RequestTimepoint)
{
    const auto requestTimepointExpected = std::chrono::steady_clock::now();

    mChangeRequestMsg.setRequestTimepoint(requestTimepointExpected);
    const auto requestTimepoint = mChangeRequestMsg.getRequestTimepoint();

    EXPECT_EQ(requestTimepoint, requestTimepointExpected);
}

TEST_F(ChangeRequestMsgTest, default_ResponseTimepoint_must_be_zero)
{
    const std::chrono::time_point<std::chrono::steady_clock> responseTimepointDefault;

    const auto responseTimepoint = mChangeRequestMsg.getResponseTimepoint();

    EXPECT_EQ(responseTimepoint, responseTimepointDefault);
}

TEST_F(ChangeRequestMsgTest, setResponseTimepoint_method_must_set_a_ResponseTimepoint)
{
    const auto responseTimepointExpected = std::chrono::steady_clock::now();

    mChangeRequestMsg.setResponseTimepoint(responseTimepointExpected);
    const auto responseTimepoint = mChangeRequestMsg.getResponseTimepoint();

    EXPECT_EQ(responseTimepoint, responseTimepointExpected);
}

TEST_F(ChangeRequestMsgTest, getRawMsg_method_must_return_a_correct_raw_message)
{
    const auto expectedMessage = std::vector<uint8_t>{
        // clang-format off
        0x0D, 0x04,
        0x01, 0x03, 0x05,
        0x07, 0x09, 0x11,
        0x13, 0x15, 0x17,
        0x19, 0x21, 0x23,
        // clang-format on
    };

    const auto msg = mChangeRequestMsg.getRawMsg();

    EXPECT_EQ(msg, expectedMessage);
}

TEST_F(ChangeRequestMsgTest, must_return_empty_msg_if_there_is_no_ChangeRequestData)
{
    const auto emptyRawMsg = std::vector<uint8_t>{};
    const auto emptyChangeRequestData = std::vector<ChangeRequestData>{};
    ChangeRequestMsg mChangeRequestMsg{mSequenceNumber, emptyChangeRequestData};

    const auto msg = mChangeRequestMsg.getRawMsg();

    EXPECT_EQ(msg, emptyRawMsg);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
