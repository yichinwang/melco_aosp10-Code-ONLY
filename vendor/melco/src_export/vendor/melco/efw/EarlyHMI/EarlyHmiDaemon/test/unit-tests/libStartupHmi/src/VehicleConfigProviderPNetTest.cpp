/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleConfigProviderPNet.h"
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

TEST(hmi_asset_provider, VehicleConfigProviderPNetDestructor)
{
    VehicleConfigProviderPNet* vehicleConfigProvider = new VehicleConfigProviderPNet(nullptr);
    ASSERT_TRUE(vehicleConfigProvider);
    delete vehicleConfigProvider;
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com