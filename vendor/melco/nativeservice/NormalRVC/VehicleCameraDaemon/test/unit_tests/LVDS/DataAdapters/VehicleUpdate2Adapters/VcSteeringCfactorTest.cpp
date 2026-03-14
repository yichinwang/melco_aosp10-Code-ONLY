/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "ConfigProvider/MockIConfigProvider.h"
#include "LVDS/DataAdapters/VehicleUpdate2Adapters/VcSteeringCfactorAdapter.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using ::testing::Return;

class VcSteeringCfactorTest : public ::testing::Test {
protected:
    MockIConfigProvider<SteeringRatioRackPinionType> mSteeringRatioRackPinionTypeProvider;
};

TEST_F(VcSteeringCfactorTest, getVcSteeringCfactor_Type1)
{
    EXPECT_CALL(mSteeringRatioRackPinionTypeProvider, receiveParameter())
        .WillOnce(Return(SteeringRatioRackPinionType::TYPE_1));
    VcSteeringCfactorAdapter mVcSteeringCfactorAdapter{mSteeringRatioRackPinionTypeProvider};
    ASSERT_EQ(mVcSteeringCfactorAdapter.getVcSteeringCfactor(), EVCSteeringCfactor::Type1);
}

TEST_F(VcSteeringCfactorTest, getVcSteeringCfactor_Type2)
{
    EXPECT_CALL(mSteeringRatioRackPinionTypeProvider, receiveParameter())
        .WillOnce(Return(SteeringRatioRackPinionType::TYPE_2));
    VcSteeringCfactorAdapter mVcSteeringCfactorAdapter{mSteeringRatioRackPinionTypeProvider};
    ASSERT_EQ(mVcSteeringCfactorAdapter.getVcSteeringCfactor(), EVCSteeringCfactor::Type2);
}

TEST_F(VcSteeringCfactorTest, getVcSteeringCfactor_Type3)
{
    EXPECT_CALL(mSteeringRatioRackPinionTypeProvider, receiveParameter())
        .WillOnce(Return(SteeringRatioRackPinionType::TYPE_3));
    VcSteeringCfactorAdapter mVcSteeringCfactorAdapter{mSteeringRatioRackPinionTypeProvider};
    ASSERT_EQ(mVcSteeringCfactorAdapter.getVcSteeringCfactor(), EVCSteeringCfactor::Type3);
}

TEST_F(VcSteeringCfactorTest, getVcSteeringCfactor_Type1_with_UndefinedSteeringRatioRackPinionType)
{
    EXPECT_CALL(mSteeringRatioRackPinionTypeProvider, receiveParameter())
        .WillOnce(Return(SteeringRatioRackPinionType::UNDEFINED));
    VcSteeringCfactorAdapter mVcSteeringCfactorAdapter{mSteeringRatioRackPinionTypeProvider};
    ASSERT_EQ(mVcSteeringCfactorAdapter.getVcSteeringCfactor(), EVCSteeringCfactor::Type1);
}

TEST_F(VcSteeringCfactorTest, getVcSteeringCfactor_with_unreachableEnum)
{
    EXPECT_CALL(mSteeringRatioRackPinionTypeProvider, receiveParameter())
        .WillOnce(Return(static_cast<SteeringRatioRackPinionType>(100)));
    VcSteeringCfactorAdapter mVcSteeringCfactorAdapter{mSteeringRatioRackPinionTypeProvider};
    ASSERT_EQ(mVcSteeringCfactorAdapter.getVcSteeringCfactor(), EVCSteeringCfactor::Type1);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
