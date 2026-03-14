/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "LVDS/DataAdapters/GridZoomRequestAdapters/VirtualWallStatusAdapter.h"
#include "Settings/MockISettingsUnit.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class VirtualWallStatusAdapterTest : public ::testing::Test {
protected:
    VirtualWallStatusAdapterTest()
        : mVirtualWallStatusAdapter{mSettingsUnit}
    {
    }

    MockISettingsUnit mSettingsUnit;
    VirtualWallStatusAdapter mVirtualWallStatusAdapter;
};

TEST_F(VirtualWallStatusAdapterTest, checkOffValue)
{
    SettingsVariant varint;
    varint.set<EVehicleSettingStatus>(EVehicleSettingStatus::OFF);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::VIRTUAL_WALL))
        .WillOnce(testing::Return(varint));

    ASSERT_EQ(mVirtualWallStatusAdapter.getWallStatus(), EVirtualWallRQSts::OFF);
}

TEST_F(VirtualWallStatusAdapterTest, checkOnValue)
{
    SettingsVariant varint;
    varint.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::VIRTUAL_WALL))
        .WillOnce(testing::Return(varint));

    ASSERT_EQ(mVirtualWallStatusAdapter.getWallStatus(), EVirtualWallRQSts::ON);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
