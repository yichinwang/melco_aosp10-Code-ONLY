/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include <VehicleModelProviderCache.h>

#include "MockIVehicleModelProvider.h"
#include <Error.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace testing;

class VehicleModelProviderCacheTest : public Test {
protected:
    std::string mSomeString{"SomeString"};
    NiceMock<MockIVehicleModelProvider> mMockIVehicleModelProvider;
};

TEST_F(VehicleModelProviderCacheTest, trigger_all_destructors_for_different_memory_types)
{
    auto vehicleModelProviderCache{
        std::make_unique<VehicleModelProviderCache>(mMockIVehicleModelProvider)};
}

TEST_F(VehicleModelProviderCacheTest, getVehicleModel)
{
    EXPECT_CALL(mMockIVehicleModelProvider, getVehicleModel()).WillOnce(Return(mSomeString));

    VehicleModelProviderCache mVehicleModelProviderCache{mMockIVehicleModelProvider};

    EXPECT_EQ(mVehicleModelProviderCache.getVehicleModel(), mSomeString);
}

/**
 * @brief getVehicleModelOneInteraction checks for only one interaction with IVehicleModelProvider
 * on multiply calls of VehicleModelProviderCache.getVehicleModel()
 */
TEST_F(VehicleModelProviderCacheTest, getVehicleModelOneInteraction)
{
    EXPECT_CALL(mMockIVehicleModelProvider, getVehicleModel()).Times(1);

    VehicleModelProviderCache mVehicleModelProviderCache{mMockIVehicleModelProvider};

    mVehicleModelProviderCache.getVehicleModel();
    mVehicleModelProviderCache.getVehicleModel();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
