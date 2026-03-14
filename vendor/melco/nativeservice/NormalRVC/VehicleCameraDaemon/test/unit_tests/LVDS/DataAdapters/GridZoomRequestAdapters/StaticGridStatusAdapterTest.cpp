/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "LVDS/DataAdapters/GridZoomRequestAdapters/StaticGridStatusAdapter.h"
#include "Settings/MockISettingsUnit.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class StaticGridStatusAdapterTest : public ::testing::Test {
protected:
    StaticGridStatusAdapterTest()
        : mStaticGridStatusAdapter{mSettingsUnit}
    {
    }

    MockISettingsUnit mSettingsUnit;
    StaticGridStatusAdapter mStaticGridStatusAdapter;
};

TEST_F(StaticGridStatusAdapterTest, checkOffValue)
{
    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::OFF);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::STATIC_GUIDELINE))
        .WillOnce(testing::Return(variant));

    ASSERT_EQ(mStaticGridStatusAdapter.getGridStatus(), EStaticGridRQSts::OFF);
}

TEST_F(StaticGridStatusAdapterTest, checkOnValue)
{
    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::STATIC_GUIDELINE))
        .WillOnce(testing::Return(variant));

    ASSERT_EQ(mStaticGridStatusAdapter.getGridStatus(), EStaticGridRQSts::ON);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com