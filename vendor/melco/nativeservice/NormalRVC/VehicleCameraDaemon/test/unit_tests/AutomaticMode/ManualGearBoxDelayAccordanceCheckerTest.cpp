/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AutomaticMode/ManualGearBoxDelayAccordanceChecker.h"
#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::normalrvc;

class ManualGearBoxDelayAccordanceCheckerTest : public ::testing::Test {
protected:
    ManualGearBoxDelayAccordanceCheckerTest()
        : mChecker{}
    {
    }

protected:
    ManualGearBoxDelayAccordanceChecker mChecker;
};

TEST_F(ManualGearBoxDelayAccordanceCheckerTest, comparision)
{
    EXPECT_TRUE(mChecker.check(EShiftLeverPosition::DRIVE));
    EXPECT_FALSE(mChecker.check(EShiftLeverPosition::REVERSE));
}
