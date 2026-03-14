/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "LVDS/DataAdapters/GridZoomRequestAdapters/DynamicGridStatusAdapter.h"
#include "Settings/MockISettingsUnit.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class DynamicGridStatusAdapterTest : public ::testing::Test {
protected:
    DynamicGridStatusAdapterTest()
        : mDynamicGridStatusAdapter{mSettingsUnit}
    {
    }

    MockISettingsUnit mSettingsUnit;
    DynamicGridStatusAdapter mDynamicGridStatusAdapter;
};

TEST_F(DynamicGridStatusAdapterTest, checkOnValue)
{
    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DYNAMIC_GUIDELINE))
        .WillOnce(testing::Return(variant));

    ASSERT_EQ(mDynamicGridStatusAdapter.getGridStatus(), EDynamicGridRQSts::ON);
}

TEST_F(DynamicGridStatusAdapterTest, checkOffValue)
{
    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::OFF);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DYNAMIC_GUIDELINE))
        .WillOnce(testing::Return(variant));

    ASSERT_EQ(mDynamicGridStatusAdapter.getGridStatus(), EDynamicGridRQSts::OFF);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com