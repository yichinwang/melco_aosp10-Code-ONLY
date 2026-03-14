/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockICanChangeProcessor.h"
#include "MockIExternalNotification.h"

#include <DosMeasurementDecorator.h>

#include <gtest/gtest.h>

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace testing;

using SetRequest = common::SetRequest;
using SetResponseStatus = common::SetResponseStatus;

class DosMeasurementDecoratorTest : public Test {
protected:
    void TearDown() override {}

    const int mDefaultClientId{0};

    SetRequest setRequest{0, "Key1", {0, 1, 2, 3}, common::ParamType::TYPE_RAW};
    SetRequest invalidSetRequest{1, "InvalidKey", {0, 1, 2, 3}, common::ParamType::TYPE_RAW};

    MockICanChangeProcessor mMockICanChangeProcessor;
};

/**
 * @brief Using for compare common::SetRequest
 */
MATCHER_P(SetRequestEqual, value, "")
{
    return arg.mRequestId == value.mRequestId && arg.mKey == value.mKey &&
           arg.mValue == value.mValue;
}

TEST_F(DosMeasurementDecoratorTest, trigger_all_destructors_for_different_memory_types)
{
    auto dosMeasurementDecorator{
        std::make_unique<DosMeasurementDecorator>(mMockICanChangeProcessor)};
}

/**
 * Check that set request processed if dosMeasurement counter is not overflow
 */
TEST_F(DosMeasurementDecoratorTest, processMaxCountNotReached)
{
    DosMeasurementDecorator mLocalMeasurementDecorator{mMockICanChangeProcessor};

    EXPECT_CALL(mMockICanChangeProcessor, process(mDefaultClientId, SetRequestEqual(setRequest)))
        .Times(1);

    mLocalMeasurementDecorator.process(mDefaultClientId, setRequest);
}

/**
 * Check that set request not processed if dosMeasurement counter is overflow
 */
TEST_F(DosMeasurementDecoratorTest, processMaxCountReached)
{
    DosMeasurementDecorator mLocalMeasurementDecorator{mMockICanChangeProcessor};

    EXPECT_CALL(mMockICanChangeProcessor, process(mDefaultClientId, SetRequestEqual(setRequest)))
        .Times(300);

    for (int i = 0; i < 300; ++i) {
        mLocalMeasurementDecorator.process(mDefaultClientId, setRequest);
    }
    auto ret_val = mLocalMeasurementDecorator.process(mDefaultClientId,
                                                      setRequest);  // Max counter reached

    ASSERT_EQ(ret_val, SetResponseStatus::HIGH_FREQ_ERROR);
}

/**
 * Check that dosCounter reset after timeout for requests which not reached maximum
 */
TEST_F(DosMeasurementDecoratorTest, processMaxCountNotReachedWithNotify)
{
    DosMeasurementDecorator mLocalMeasurementDecorator{mMockICanChangeProcessor};

    EXPECT_CALL(mMockICanChangeProcessor, process(mDefaultClientId, SetRequestEqual(setRequest)))
        .Times(2);

    mLocalMeasurementDecorator.process(mDefaultClientId, setRequest);

    mLocalMeasurementDecorator.notify();  // Reset counters
    mLocalMeasurementDecorator.process(mDefaultClientId, setRequest);
}

/**
 * Check that dosCounter not reset after timeout for requests which reached maximum
 */
TEST_F(DosMeasurementDecoratorTest, processMaxCountReachedWithNotify)
{
    DosMeasurementDecorator mLocalMeasurementDecorator{mMockICanChangeProcessor};

    EXPECT_CALL(mMockICanChangeProcessor, process(mDefaultClientId, SetRequestEqual(setRequest)))
        .Times(300);

    for (int i = 0; i < 300; ++i) {
        mLocalMeasurementDecorator.process(mDefaultClientId, setRequest);
    }
    mLocalMeasurementDecorator.process(mDefaultClientId, setRequest);  // Max counter reached
    mLocalMeasurementDecorator.notify();  // For @param: setRequest counter still overflow
    mLocalMeasurementDecorator.process(mDefaultClientId, setRequest);
}

/**
 * Check that dosCounter reset after onAppRestart for requests which reached maximum
 */
TEST_F(DosMeasurementDecoratorTest, processMaxCountReachedWithOnAppRestart)
{
    DosMeasurementDecorator mLocalMeasurementDecorator{mMockICanChangeProcessor};

    EXPECT_CALL(mMockICanChangeProcessor, process(mDefaultClientId, SetRequestEqual(setRequest)))
        .Times(301);

    for (int i = 0; i < 300; ++i) {
        mLocalMeasurementDecorator.process(mDefaultClientId, setRequest);
    }
    mLocalMeasurementDecorator.process(mDefaultClientId, setRequest);  // Max counter reached
    mLocalMeasurementDecorator.onAppRestart();                         // Reset counters
    mLocalMeasurementDecorator.process(mDefaultClientId, setRequest);
}

/**
 * Check that dosCounter reset after onAppResume for requests which reached maximum
 */
TEST_F(DosMeasurementDecoratorTest, processMaxCountReachedWithOnAppResume)
{
    DosMeasurementDecorator mLocalMeasurementDecorator{mMockICanChangeProcessor};

    EXPECT_CALL(mMockICanChangeProcessor, process(mDefaultClientId, SetRequestEqual(setRequest)))
        .Times(301);

    for (int i = 0; i < 300; ++i) {
        mLocalMeasurementDecorator.process(mDefaultClientId, setRequest);
    }
    mLocalMeasurementDecorator.process(mDefaultClientId, setRequest);  // Max counter reached
    mLocalMeasurementDecorator.onAppResume();                          // Reset counters
    mLocalMeasurementDecorator.process(mDefaultClientId, setRequest);
}

TEST_F(DosMeasurementDecoratorTest,
       onAppStartColdboot_is_not_implemented_so_it_does_not_trigger_calls_to_CanChangeProcessor)
{
    StrictMock<MockICanChangeProcessor> mockICanChangeProcessor;

    DosMeasurementDecorator dosMeasurementDecorator{mockICanChangeProcessor};
    dosMeasurementDecorator.onAppStartColdboot();
}

TEST_F(DosMeasurementDecoratorTest,
       onAppStartNa_is_not_implemented_so_it_does_not_trigger_calls_to_CanChangeProcessor)
{
    StrictMock<MockICanChangeProcessor> mockICanChangeProcessor;

    DosMeasurementDecorator dosMeasurementDecorator{mockICanChangeProcessor};
    dosMeasurementDecorator.onAppStartNa();
}

TEST_F(DosMeasurementDecoratorTest,
       onAppStop_is_not_implemented_so_it_does_not_trigger_calls_to_CanChangeProcessor)
{
    StrictMock<MockICanChangeProcessor> mockICanChangeProcessor;

    DosMeasurementDecorator dosMeasurementDecorator{mockICanChangeProcessor};
    dosMeasurementDecorator.onAppStop();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
