/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/DisplayResolutionHolder.h"

#include "mock/mock_VehicleConfigReader.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

class DisplayResolutionHolderTest : public ::testing::Test {
};

TEST_F(DisplayResolutionHolderTest, findValidResolutions)
{
    Resolution resolution;
    ASSERT_TRUE(DisplayResolutionHolder::findResolution(ERadioDisplayType::TYPE_1, resolution));
    ASSERT_TRUE(DisplayResolutionHolder::findResolution(ERadioDisplayType::TYPE_2, resolution));
    ASSERT_TRUE(DisplayResolutionHolder::findResolution(ERadioDisplayType::TYPE_3, resolution));
    ASSERT_TRUE(DisplayResolutionHolder::findResolution(ERadioDisplayType::TYPE_4, resolution));
    ASSERT_TRUE(DisplayResolutionHolder::findResolution(ERadioDisplayType::TYPE_5, resolution));
    ASSERT_TRUE(DisplayResolutionHolder::findResolution(ERadioDisplayType::TYPE_6, resolution));
    ASSERT_TRUE(DisplayResolutionHolder::findResolution(ERadioDisplayType::TYPE_7, resolution));
    ASSERT_TRUE(DisplayResolutionHolder::findResolution(ERadioDisplayType::TYPE_8, resolution));
}

TEST_F(DisplayResolutionHolderTest, findInvalidResolutions)
{
    Resolution resolution;
    ASSERT_FALSE(DisplayResolutionHolder::findResolution(ERadioDisplayType::UNDEFINED, resolution));
    ASSERT_FALSE(DisplayResolutionHolder::findResolution(ERadioDisplayType::ABSENT, resolution));
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
