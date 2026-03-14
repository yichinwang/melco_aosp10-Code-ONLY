/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "LVDS/DataAdapters/VehicleUpdate1Adapters/VirtualWallStateAdapter.h"

#include "ConfigProvider/Config.h"
#include "ConfigProvider/MockIConfigProvider.h"
#include <vector>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using testing::Return;

class VirtualWallStateAdapterTest : public ::testing::Test {
protected:
    MockIConfigProvider<EMarketArea> mMarketAreaProvider;
};

TEST_F(VirtualWallStateAdapterTest, getVirtualWallState_NotPresent)
{
    EXPECT_CALL(mMarketAreaProvider, receiveParameter()).WillOnce(Return(EMarketArea::NAFTA));
    VirtualWallStateAdapter mVirtualWallStateAdapter{mMarketAreaProvider};
    ASSERT_EQ(mVirtualWallStateAdapter.getVirtualWallState(), EVirtualWallPrsnt::NotPresent);
}

TEST_F(VirtualWallStateAdapterTest, getVirtualWallState_Present)
{
    std::vector<EMarketArea> marketAreaThatRepresentNotPresentVirtualWallState{
        EMarketArea::EMEA, EMarketArea::LATAM, EMarketArea::APAC, EMarketArea::UNDEFINED};

    for (const auto& state : marketAreaThatRepresentNotPresentVirtualWallState) {
        EXPECT_CALL(mMarketAreaProvider, receiveParameter()).WillOnce(Return(state));
        VirtualWallStateAdapter mVirtualWallStateAdapter{mMarketAreaProvider};
        ASSERT_EQ(mVirtualWallStateAdapter.getVirtualWallState(), EVirtualWallPrsnt::Present);
    }
}

TEST_F(VirtualWallStateAdapterTest, getVirtualWallState_withUnreachableEnum)
{
    EXPECT_CALL(mMarketAreaProvider, receiveParameter())
        .WillOnce(Return(static_cast<EMarketArea>(100)));
    VirtualWallStateAdapter mVirtualWallStateAdapter{mMarketAreaProvider};
    ASSERT_EQ(mVirtualWallStateAdapter.getVirtualWallState(), EVirtualWallPrsnt::Present);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
