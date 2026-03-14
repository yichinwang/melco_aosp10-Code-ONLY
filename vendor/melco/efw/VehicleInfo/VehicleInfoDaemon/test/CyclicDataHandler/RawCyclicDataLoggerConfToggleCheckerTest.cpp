/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RawCyclicDataLoggerConfToggleChecker.h"
#include "CyclicDataConfig.h"
#include "MockICyclicConfigProvider.h"
#include "MockICyclicDataLogger.h"

#include <gtest/gtest.h>

#include <list>
#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::_;
using ::testing::NiceMock;
using testing::Return;

class RawCyclicDataLoggerConfToggleCheckerTest : public ::testing::Test {
protected:
    RawCyclicDataLoggerConfToggleCheckerTest()
        : mCyclicDataConfig{1, std::list<CyclicDataFrame>{}, 1, true}
        , mRawCyclicDataLoggerConfToggleChecker{mMockICyclicDataLogger, mMockICyclicConfigProvider}

    {
        ON_CALL(mMockICyclicConfigProvider, getCyclicConfig())
            .WillByDefault(Return(mCyclicDataConfig));
    }
    ~RawCyclicDataLoggerConfToggleCheckerTest();

    std::vector<uint8_t> testData{0, 1};
    CyclicDataConfig mCyclicDataConfig;
    NiceMock<MockICyclicDataLogger> mMockICyclicDataLogger;
    NiceMock<MockICyclicConfigProvider> mMockICyclicConfigProvider;

    RawCyclicDataLoggerConfToggleChecker mRawCyclicDataLoggerConfToggleChecker;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
RawCyclicDataLoggerConfToggleCheckerTest::~RawCyclicDataLoggerConfToggleCheckerTest() {}

TEST_F(RawCyclicDataLoggerConfToggleCheckerTest, trigger_all_destructors_for_different_memory_types)
{
    auto rawCyclicDataLoggerConfToggleChecker{
        std::make_unique<RawCyclicDataLoggerConfToggleChecker>(mMockICyclicDataLogger,
                                                               mMockICyclicConfigProvider)};
}

TEST_F(RawCyclicDataLoggerConfToggleCheckerTest,
       must_call_logData_when_logEnabled_and_data_was_updated_on_first_call)
{
    mRawCyclicDataLoggerConfToggleChecker.onConfigUpdated();

    EXPECT_CALL(mMockICyclicDataLogger, logData(testData)).Times(1);

    mRawCyclicDataLoggerConfToggleChecker.logData(testData);
}

TEST_F(RawCyclicDataLoggerConfToggleCheckerTest,
       must_call_logData_when_logEnabled_and_data_was_updated_on_the_second_call)
{
    mRawCyclicDataLoggerConfToggleChecker.onConfigUpdated();

    std::vector<uint8_t> secondCallData{0, 2};

    EXPECT_CALL(mMockICyclicDataLogger, logData(testData)).Times(1);
    EXPECT_CALL(mMockICyclicDataLogger, logData(secondCallData)).Times(1);

    mRawCyclicDataLoggerConfToggleChecker.logData(testData);
    mRawCyclicDataLoggerConfToggleChecker.logData(secondCallData);
}

TEST_F(RawCyclicDataLoggerConfToggleCheckerTest, must_NOT_call_logData_if_log_disabled)
{
    RawCyclicDataLoggerConfToggleChecker rawCyclicDataLoggerConfToggleChecker{
        mMockICyclicDataLogger, mMockICyclicConfigProvider};

    EXPECT_CALL(mMockICyclicDataLogger, logData(_)).Times(0);
    rawCyclicDataLoggerConfToggleChecker.logData(testData);
}

TEST_F(RawCyclicDataLoggerConfToggleCheckerTest, must_NOT_call_logData_if_data_was_not_updated)
{
    mRawCyclicDataLoggerConfToggleChecker.onConfigUpdated();

    EXPECT_CALL(mMockICyclicDataLogger, logData(testData)).Times(1);

    mRawCyclicDataLoggerConfToggleChecker.logData(testData);
    mRawCyclicDataLoggerConfToggleChecker.logData(testData);
    mRawCyclicDataLoggerConfToggleChecker.logData(testData);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
