/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "NoResponseTimeoutHandler.h"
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
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::ReturnRef;
using ::testing::Test;

class NoResponseTimeoutHandlerTest : public Test {
protected:
    NoResponseTimeoutHandlerTest()
        : mMsg1{std::make_unique<ChangeRequestMsg>(mSeqNum1, std::vector<ChangeRequestData>())}
        , mMsg2{std::make_unique<ChangeRequestMsg>(mSeqNum2, std::vector<ChangeRequestData>())}
    {
    }
    ~NoResponseTimeoutHandlerTest() override;

    const SequenceNumber mSeqNum1{1};
    const SequenceNumber mSeqNum2{2};
    std::unique_ptr<ChangeRequestMsg> mMsg1;
    std::unique_ptr<ChangeRequestMsg> mMsg2;

    NiceMock<MockISentMsgsAwaitingResponse> mMockISentMsgsAwaitingResponse;
    NiceMock<MockSequenceNumberGenerator> mMockSequenceNumberGenerator;

    NoResponseTimeoutHandler mNoResponseTimeoutHandler{mMockISentMsgsAwaitingResponse,
                                                       mMockSequenceNumberGenerator};
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
NoResponseTimeoutHandlerTest::~NoResponseTimeoutHandlerTest() {}

TEST_F(NoResponseTimeoutHandlerTest,
       must_NOT_release_sequence_numbers_if_there_are_no_expired_messages)
{
    std::vector<std::unique_ptr<ChangeRequestMsg>> expiredMsgs;

    ON_CALL(mMockISentMsgsAwaitingResponse, doExtractExpired())
        .WillByDefault(ReturnRef(expiredMsgs));

    EXPECT_CALL(mMockSequenceNumberGenerator, releaseNumber(_)).Times(0);

    mNoResponseTimeoutHandler();
}

TEST_F(NoResponseTimeoutHandlerTest,
       must_release_sequence_numbers_for_all_expired_messages_if_there_are_any)
{
    std::vector<std::unique_ptr<ChangeRequestMsg>> expiredMsgs;
    expiredMsgs.push_back(std::move(mMsg1));
    expiredMsgs.push_back(std::move(mMsg2));

    ON_CALL(mMockISentMsgsAwaitingResponse, doExtractExpired())
        .WillByDefault(ReturnRef(expiredMsgs));

    EXPECT_CALL(mMockSequenceNumberGenerator, releaseNumber(mSeqNum1))
        .Times(1)
        .RetiresOnSaturation();
    EXPECT_CALL(mMockSequenceNumberGenerator, releaseNumber(mSeqNum2))
        .Times(1)
        .RetiresOnSaturation();

    mNoResponseTimeoutHandler();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
