/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleLineProvider.h"
#include "MockIVehicleConfigReader.h"

#include <Error.h>

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::DoAll;
using ::testing::Eq;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::SetArgReferee;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class VehicleLineProviderTest : public ::testing::Test {
public:
    VehicleLineProviderTest()
        : mZero{"0"}
        , mProxiVehicleLineConfigPropKey{"PROXI_VEHICLE_LINE_CONFIGURATION"}
        , mPnetProxiVehicleLineConfigPropKey{"PNET_PROXI_VEHICLE_LINE"}
        , mVehicleLineProvider{mMockIVehicleConfigReader}
    {
    }

protected:
    const std::string mZero;
    const std::string mProxiVehicleLineConfigPropKey;
    const std::string mPnetProxiVehicleLineConfigPropKey;

    NiceMock<MockIVehicleConfigReader> mMockIVehicleConfigReader;

    VehicleLineProvider mVehicleLineProvider;
};

TEST_F(VehicleLineProviderTest, trigger_all_destructors_for_different_memory_types)
{
    auto vehicleModelProviderCache{
        std::make_unique<VehicleLineProvider>(mMockIVehicleConfigReader)};
}

TEST_F(
    VehicleLineProviderTest,
    getVehicleLine_returns_valid_String_representation_of_Proxi_Vehicle_Line_Configuration_property)
{
    ON_CALL(mMockIVehicleConfigReader, getByte(mProxiVehicleLineConfigPropKey, _))
        .WillByDefault(DoAll(SetArgReferee<1>(10), Return(common::ERR_SUCCESS)));

    ASSERT_THAT(mVehicleLineProvider.getVehicleLine(), Eq("A"));
}

TEST_F(VehicleLineProviderTest,
       getVehicleLine_returns_zero_if_failed_to_read_corresponding_Vehicle_Config_property)
{
    ON_CALL(mMockIVehicleConfigReader, getByte(mProxiVehicleLineConfigPropKey, _))
        .WillByDefault(DoAll(SetArgReferee<1>(10), Return(common::ERR_FAILED)));

    ASSERT_THAT(mVehicleLineProvider.getVehicleLine(), Eq(mZero));
}

TEST_F(
    VehicleLineProviderTest,
    getPnetVehicleLine_returns_valid_String_representation_of_Pnet_Proxi_Vehicle_Line_Configuration_property)
{
    ON_CALL(mMockIVehicleConfigReader, getByte(mPnetProxiVehicleLineConfigPropKey, _))
        .WillByDefault(DoAll(SetArgReferee<1>(10), Return(common::ERR_SUCCESS)));

    ASSERT_THAT(mVehicleLineProvider.getPnetVehicleLine(), Eq("A"));
}

TEST_F(VehicleLineProviderTest,
       getPnetVehicleLine_returns_zero_if_failed_to_read_corresponding_Vehicle_Config_property)
{
    ON_CALL(mMockIVehicleConfigReader, getByte(mPnetProxiVehicleLineConfigPropKey, _))
        .WillByDefault(DoAll(SetArgReferee<1>(10), Return(common::ERR_FAILED)));

    ASSERT_THAT(mVehicleLineProvider.getPnetVehicleLine(), Eq(mZero));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
