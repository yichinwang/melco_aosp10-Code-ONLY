/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "LVDS/DataAdapters/VehicleUpdate1Adapters/NetCfgASCMAdapter.h"

#include "ConfigProvider/Config.h"
#include "ConfigProvider/MockIConfigProvider.h"

#include <Error.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using common::ERR_FAILED;
using common::ERR_SUCCESS;
using ::testing::_;
using testing::Return;
using testing::SetArgReferee;

class NetCfgASCMAdapterTest : public ::testing::Test {
protected:
    MockIConfigProvider<AirSuspensionValidity> mAirSuspensionValidity;
};

TEST_F(NetCfgASCMAdapterTest, getNetCfgASCM_Present)
{
    EXPECT_CALL(mAirSuspensionValidity, receiveParameter())
        .WillOnce(Return(AirSuspensionValidity::PRESENT));

    NetCfgASCMAdapter mNetCfgASCMAdapter{mAirSuspensionValidity};

    ASSERT_EQ(mNetCfgASCMAdapter.getNetCfgASCM(), ENetCfgASCM::Present);
}

TEST_F(NetCfgASCMAdapterTest, getNetCfgASCM_NotPresent)
{
    EXPECT_CALL(mAirSuspensionValidity, receiveParameter())
        .WillOnce(Return(AirSuspensionValidity::ABSENT));

    NetCfgASCMAdapter mNetCfgASCMAdapter{mAirSuspensionValidity};

    ASSERT_EQ(mNetCfgASCMAdapter.getNetCfgASCM(), ENetCfgASCM::NotPresent);
}

TEST_F(NetCfgASCMAdapterTest, getNetCfgASCM_NotPresent_with_UndefinedAirSuspensionValidity)
{
    EXPECT_CALL(mAirSuspensionValidity, receiveParameter())
        .WillOnce(Return(AirSuspensionValidity::UNDEFINED));

    NetCfgASCMAdapter mNetCfgASCMAdapter{mAirSuspensionValidity};

    ASSERT_EQ(mNetCfgASCMAdapter.getNetCfgASCM(), ENetCfgASCM::NotPresent);
}

TEST_F(NetCfgASCMAdapterTest, getNetCfgASCM_NotPresent_with_unreachableEnum)
{
    EXPECT_CALL(mAirSuspensionValidity, receiveParameter())
        .WillOnce(Return(static_cast<AirSuspensionValidity>(100)));

    NetCfgASCMAdapter mNetCfgASCMAdapter{mAirSuspensionValidity};

    ASSERT_EQ(mNetCfgASCMAdapter.getNetCfgASCM(), ENetCfgASCM::NotPresent);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
