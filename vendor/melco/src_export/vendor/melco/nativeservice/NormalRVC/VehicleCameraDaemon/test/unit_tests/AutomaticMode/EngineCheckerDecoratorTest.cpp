/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AutomaticMode/EngineCheckerDecorator.h"
#include "Base/MockIChecker.h"

#include <gtest/gtest.h>
#include <memory>

using namespace com::mitsubishielectric::ahu::normalrvc;

using ::testing::Mock;
using ::testing::Return;

class EngineCheckerDecoratorTest : public ::testing::Test {
protected:
    EngineCheckerDecoratorTest()
        : mUnsignedChecker{}
        , mChecker{new EngineCheckerDecorator(mUnsignedChecker)}
    {
    }

protected:
    MockIChecker<unsigned> mUnsignedChecker;
    std::unique_ptr<EngineCheckerDecorator> mChecker;
};

TEST_F(EngineCheckerDecoratorTest, comparisionEngineOn)
{
    mChecker->onEngineStatusChanged(true);
    EXPECT_CALL(mUnsignedChecker, compare(50)).WillOnce(Return(true));
    EXPECT_TRUE(mChecker->check(50));

    Mock::VerifyAndClearExpectations(&mUnsignedChecker);

    EXPECT_CALL(mUnsignedChecker, compare(30)).WillOnce(Return(false));
    EXPECT_FALSE(mChecker->check(30));
}

TEST_F(EngineCheckerDecoratorTest, comparisionEngineOff)
{
    mChecker->onEngineStatusChanged(false);
    EXPECT_CALL(mUnsignedChecker, compare(50)).WillOnce(Return(true));
    EXPECT_FALSE(mChecker->check(50));

    Mock::VerifyAndClearExpectations(&mUnsignedChecker);

    EXPECT_CALL(mUnsignedChecker, compare(30)).WillOnce(Return(false));

    EXPECT_FALSE(mChecker->check(30));
}
