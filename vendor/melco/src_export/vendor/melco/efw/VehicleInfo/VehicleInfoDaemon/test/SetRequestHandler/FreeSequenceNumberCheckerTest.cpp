/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FreeSequenceNumberChecker.h"
#include "MockICanChangeProcessor.h"
#include "MockSequenceNumberGenerator.h"

#include <gtest/gtest.h>

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::Test;

class FreeSequenceNumberCheckerTest : public Test {
protected:
    const int mClientId{1234};
    const common::SetRequest mSetRequest{123, "someString", {1, 2, 3}, common::ParamType::TYPE_RAW};

    NiceMock<MockSequenceNumberGenerator> mMockSequenceNumberGenerator;
    NiceMock<MockICanChangeProcessor> mMockICanChangeProcessor;

    FreeSequenceNumberChecker mFreeSequenceNumberChecker{mMockSequenceNumberGenerator,
                                                         mMockICanChangeProcessor};
};

TEST_F(FreeSequenceNumberCheckerTest, trigger_all_destructors_for_different_memory_types)
{
    auto freeSequenceNumberChecker{std::make_unique<FreeSequenceNumberChecker>(
        mMockSequenceNumberGenerator, mMockICanChangeProcessor)};
}

TEST_F(FreeSequenceNumberCheckerTest, must_process_a_set_request_if_there_is_a_free_sequence_number)
{
    const auto statusExpected = common::SetResponseStatus::OK;

    ON_CALL(mMockSequenceNumberGenerator, isThereFreeNumber()).WillByDefault(Return(true));
    EXPECT_CALL(mMockICanChangeProcessor, process(_, _)).WillOnce(Return(statusExpected));

    const auto status = mFreeSequenceNumberChecker.process(mClientId, mSetRequest);

    ASSERT_EQ(status, statusExpected);
}

TEST_F(FreeSequenceNumberCheckerTest,
       must_NOT_process_a_set_request_if_there_is_no_free_sequence_number)
{
    const auto statusExpected = common::SetResponseStatus::NO_FREE_SEQUENCE_NUMBER;

    ON_CALL(mMockSequenceNumberGenerator, isThereFreeNumber()).WillByDefault(Return(false));
    EXPECT_CALL(mMockICanChangeProcessor, process(_, _)).Times(0);

    const auto status = mFreeSequenceNumberChecker.process(mClientId, mSetRequest);

    ASSERT_EQ(status, statusExpected);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
