/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "LVDS/DataAdapters/GridZoomRequestAdapters/StaticGridStatusProvider.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class StaticGridStatusProviderTest : public ::testing::Test {
protected:
    StaticGridStatusProvider mStaticGridStatusProvider;
};

TEST_F(StaticGridStatusProviderTest, checkDefaultValue)
{
    ASSERT_EQ(mStaticGridStatusProvider.getGridStatus(), EStaticGridRQSts::Default);
}

TEST_F(StaticGridStatusProviderTest, checkOff)
{
    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::OFF);
    mStaticGridStatusProvider.onSettingChanged(ESettingType::STATIC_GUIDELINE, variant);

    ASSERT_EQ(mStaticGridStatusProvider.getGridStatus(), EStaticGridRQSts::OFF);
}

TEST_F(StaticGridStatusProviderTest, checkOn)
{
    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);
    mStaticGridStatusProvider.onSettingChanged(ESettingType::STATIC_GUIDELINE, variant);

    ASSERT_EQ(mStaticGridStatusProvider.getGridStatus(), EStaticGridRQSts::ON);
}

TEST_F(StaticGridStatusProviderTest, checkDefault)
{
    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::OFF);
    mStaticGridStatusProvider.onSettingChanged(ESettingType::STATIC_GUIDELINE, variant);

    ASSERT_EQ(mStaticGridStatusProvider.getGridStatus(), EStaticGridRQSts::OFF);
    ASSERT_EQ(mStaticGridStatusProvider.getGridStatus(), EStaticGridRQSts::OFF);
    ASSERT_EQ(mStaticGridStatusProvider.getGridStatus(), EStaticGridRQSts::Default);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com