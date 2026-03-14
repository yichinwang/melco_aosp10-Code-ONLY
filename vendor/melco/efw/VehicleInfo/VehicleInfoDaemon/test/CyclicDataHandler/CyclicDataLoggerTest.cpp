/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CyclicDataLogger.h"
#include "MockICyclicDataLogger.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::StrictMock;

class CyclicDataLoggerTest : public ::testing::Test {
protected:
    CyclicDataLoggerTest()
        : mFirstLoggerPtr{std::make_shared<StrictMock<MockICyclicDataLogger>>()}
        , mSecondLoggerPtr{std::make_shared<StrictMock<MockICyclicDataLogger>>()}
        , mLoggers{mFirstLoggerPtr, mSecondLoggerPtr}
        , mCyclicDataLogger{mLoggers}
    {
    }

    ~CyclicDataLoggerTest() override;
    std::shared_ptr<StrictMock<MockICyclicDataLogger>> mFirstLoggerPtr;
    std::shared_ptr<StrictMock<MockICyclicDataLogger>> mSecondLoggerPtr;

    std::vector<std::shared_ptr<ICyclicDataLogger>> mLoggers;

    CyclicDataLogger mCyclicDataLogger;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
CyclicDataLoggerTest::~CyclicDataLoggerTest() {}

TEST_F(CyclicDataLoggerTest, trigger_all_destructors_for_different_memory_types)
{
    auto cyclicDataLogger{std::make_unique<CyclicDataLogger>(mLoggers)};
}

/**
 * This test verifies that all loggers from received vector will be called
 */
TEST_F(CyclicDataLoggerTest, all_loggers_must_be_called)
{
    const std::vector<uint8_t> testData{1, 0};
    EXPECT_CALL(*mFirstLoggerPtr, logData(testData)).Times(1);
    EXPECT_CALL(*mSecondLoggerPtr, logData(testData)).Times(1);

    mCyclicDataLogger.logData(testData);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
