/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RawCyclicDataLogdogSerialToggleChecker.h"
#include "MockIAndroidPropertySystem.h"
#include "MockICyclicDataLogger.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::_;
using ::testing::DoAll;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::SetArgReferee;

class RawCyclicDataLogdogSerialToggleCheckerTest : public ::testing::Test {
protected:
    RawCyclicDataLogdogSerialToggleCheckerTest()
    {
        ON_CALL(mMockIAndroidPropertySystem, propertyGet(mLogPropName, mPropValue))
            .WillByDefault(DoAll(SetArgReferee<1>(mLogEnabled), Return(mGetPropertySuccess)));
    }
    ~RawCyclicDataLogdogSerialToggleCheckerTest();

    const int mGetPropertySuccess = 1;
    const int mGetPropertyFailed = 0;
    const std::string mLogPropName{"vendor.vid.dump.info_data_raw"};
    const std::string mLogEnabled{"1"};
    const std::string mLogDisabled{"0"};
    const std::vector<uint8_t> testData{1, 0};
    std::string mPropValue;

    NiceMock<MockICyclicDataLogger> mMockICyclicDataLogger;
    NiceMock<MockIAndroidPropertySystem> mMockIAndroidPropertySystem;

    RawCyclicDataLogdogSerialToggleChecker mRawCyclicDataLogdogSerialToggleChecker{
        mMockICyclicDataLogger, mMockIAndroidPropertySystem};
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
RawCyclicDataLogdogSerialToggleCheckerTest::~RawCyclicDataLogdogSerialToggleCheckerTest() {}

TEST_F(RawCyclicDataLogdogSerialToggleCheckerTest,
       trigger_all_destructors_for_different_memory_types)
{
    auto rawCyclicDataLogdogSerialToggleChecker{
        std::make_unique<RawCyclicDataLogdogSerialToggleChecker>(mMockICyclicDataLogger,
                                                                 mMockIAndroidPropertySystem)};
}

TEST_F(RawCyclicDataLogdogSerialToggleCheckerTest,
       must_call_logData_when_all_conditions_are_reached)
{
    EXPECT_CALL(mMockIAndroidPropertySystem, propertyGet(mLogPropName, mPropValue)).Times(1);
    EXPECT_CALL(mMockICyclicDataLogger, logData(testData)).Times(1);

    mRawCyclicDataLogdogSerialToggleChecker.logData(testData);
}

TEST_F(RawCyclicDataLogdogSerialToggleCheckerTest, must_NOT_call_logData_when_property_is_not_set)
{
    ON_CALL(mMockIAndroidPropertySystem, propertyGet(mLogPropName, mPropValue))
        .WillByDefault(DoAll(SetArgReferee<1>(mLogDisabled), Return(mGetPropertySuccess)));
    EXPECT_CALL(mMockIAndroidPropertySystem, propertyGet(mLogPropName, mPropValue)).Times(1);
    EXPECT_CALL(mMockICyclicDataLogger, logData(testData)).Times(0);

    mRawCyclicDataLogdogSerialToggleChecker.logData(testData);
}

TEST_F(RawCyclicDataLogdogSerialToggleCheckerTest, must_NOT_call_logData_if_property_read_failed)
{
    ON_CALL(mMockIAndroidPropertySystem, propertyGet(mLogPropName, mPropValue))
        .WillByDefault(DoAll(SetArgReferee<1>(mLogEnabled), Return(mGetPropertyFailed)));

    EXPECT_CALL(mMockIAndroidPropertySystem, propertyGet(mLogPropName, mPropValue)).Times(1);
    EXPECT_CALL(mMockICyclicDataLogger, logData(testData)).Times(0);

    mRawCyclicDataLogdogSerialToggleChecker.logData(testData);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
