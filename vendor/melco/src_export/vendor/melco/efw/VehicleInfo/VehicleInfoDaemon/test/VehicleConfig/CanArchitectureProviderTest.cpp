/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "mock/mock_VehicleConfigReader.h"
#include <Error.h>
#include <VehicleModelProvider.h>

using namespace testing;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class VehicleModelProviderTest : public Test {
public:
    VehicleModelProviderTest()
        : errorMsg{"Failed to read CAN architecture from Vehicle Config"}
        , mCanArchitectureProvider{vehicleConfigReaderMock}
    {
    }

    std::string errorMsg;
    vehicleconfig::mock_VehicleConfigReader vehicleConfigReaderMock;
    VehicleModelProvider mCanArchitectureProvider;
};

TEST_F(VehicleModelProviderTest, trigger_all_destructors_for_different_memory_types)
{
    auto canArchitectureProvider{std::make_unique<VehicleModelProvider>(vehicleConfigReaderMock)};
}

TEST_F(VehicleModelProviderTest, getCanArchitecture)
{
    ON_CALL(vehicleConfigReaderMock, getString(_, _)).WillByDefault(Return(common::ERR_SUCCESS));
    EXPECT_CALL(vehicleConfigReaderMock, getString(_, _)).Times(1);
    mCanArchitectureProvider.getVehicleModel();
}

TEST_F(VehicleModelProviderTest, getCanArchitectureFailure)
{
    ON_CALL(vehicleConfigReaderMock, getString(_, _)).WillByDefault(Return(common::ERR_FAILED));
    EXPECT_CALL(vehicleConfigReaderMock, getString(_, _)).Times(1);
    EXPECT_TRUE(mCanArchitectureProvider.getVehicleModel().empty());
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
