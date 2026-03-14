/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "LVDS/DataAdapters/GridZoomRequestAdapters/DynamicGridStatusProvider.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class DynamicGridStatusProviderTest : public ::testing::Test {
protected:
    DynamicGridStatusProvider mDynamicGridStatusProvider;
};

TEST_F(DynamicGridStatusProviderTest, checkDefaultValue)
{
    ASSERT_EQ(mDynamicGridStatusProvider.getGridStatus(), EDynamicGridRQSts::Default);
}

TEST_F(DynamicGridStatusProviderTest, checkOff)
{
    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::OFF);
    mDynamicGridStatusProvider.onSettingChanged(ESettingType::DYNAMIC_GUIDELINE, variant);

    ASSERT_EQ(mDynamicGridStatusProvider.getGridStatus(), EDynamicGridRQSts::OFF);
}

TEST_F(DynamicGridStatusProviderTest, checkOn)
{
    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);
    mDynamicGridStatusProvider.onSettingChanged(ESettingType::DYNAMIC_GUIDELINE, variant);

    ASSERT_EQ(mDynamicGridStatusProvider.getGridStatus(), EDynamicGridRQSts::ON);
}

TEST_F(DynamicGridStatusProviderTest, checkDefault)
{
    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::OFF);
    mDynamicGridStatusProvider.onSettingChanged(ESettingType::DYNAMIC_GUIDELINE, variant);

    ASSERT_EQ(mDynamicGridStatusProvider.getGridStatus(), EDynamicGridRQSts::OFF);
    ASSERT_EQ(mDynamicGridStatusProvider.getGridStatus(), EDynamicGridRQSts::OFF);
    ASSERT_EQ(mDynamicGridStatusProvider.getGridStatus(), EDynamicGridRQSts::Default);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com