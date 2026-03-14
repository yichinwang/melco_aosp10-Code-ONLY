/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AutomaticMode/AutoGearBoxDelayAccordanceChecker.h"
#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::normalrvc;

class AutoGearBoxDelayAccordanceCheckerTest : public ::testing::Test {
protected:
    AutoGearBoxDelayAccordanceCheckerTest()
        : mChecker{}
    {
    }

protected:
    AutoGearBoxDelayAccordanceChecker mChecker;
};

TEST_F(AutoGearBoxDelayAccordanceCheckerTest, comparision)
{
    EXPECT_TRUE(mChecker.check(EShiftLeverPosition::DRIVE));
    EXPECT_FALSE(mChecker.check(EShiftLeverPosition::REVERSE));
    EXPECT_FALSE(mChecker.check(EShiftLeverPosition::PARK));
    EXPECT_TRUE(mChecker.check(EShiftLeverPosition::NO_SELECTION_ACTIVE_OR_AVAILABLE));
}
