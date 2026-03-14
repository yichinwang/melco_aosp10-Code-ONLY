/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleLineConfStateChecker.h"
#include "MockIVehicleLineProvider.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::Eq;
using ::testing::NiceMock;
using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class VehicleLineConfStateCheckerTest : public ::testing::Test {
public:
    VehicleLineConfStateCheckerTest()
        : mVehicleLineDefaultValue{"0"}
        , mVehicleLineValue{"1A"}
        , mVehicleLineConfStateChecker{mMockIVehicleLineProvider}
    {
    }

protected:
    const std::string mVehicleLineDefaultValue;
    const std::string mVehicleLineValue;

    NiceMock<MockIVehicleLineProvider> mMockIVehicleLineProvider;

    VehicleLineConfStateChecker mVehicleLineConfStateChecker;
};

TEST_F(VehicleLineConfStateCheckerTest, trigger_all_destructors_for_different_memory_types)
{
    auto vehicleLineConfStateChecker{
        std::make_unique<VehicleLineConfStateChecker>(mMockIVehicleLineProvider)};
}

TEST_F(VehicleLineConfStateCheckerTest, can_detect_valid_Vehicle_Line_configuration)
{
    ON_CALL(mMockIVehicleLineProvider, getVehicleLine()).WillByDefault(Return(mVehicleLineValue));
    ON_CALL(mMockIVehicleLineProvider, getPnetVehicleLine())
        .WillByDefault(Return(mVehicleLineDefaultValue));

    ASSERT_THAT(mVehicleLineConfStateChecker.isValidVehicleLineConfig(), Eq(true));
}

TEST_F(VehicleLineConfStateCheckerTest, can_detect_valid_Pnet_Vehicle_Line_configuration)
{
    ON_CALL(mMockIVehicleLineProvider, getVehicleLine())
        .WillByDefault(Return(mVehicleLineDefaultValue));
    ON_CALL(mMockIVehicleLineProvider, getPnetVehicleLine())
        .WillByDefault(Return(mVehicleLineValue));

    ASSERT_THAT(mVehicleLineConfStateChecker.isValidPnetVehicleLineConfig(), Eq(true));
}

TEST_F(VehicleLineConfStateCheckerTest, can_detect_invalid_Vehicle_Line_configuration)
{
    ON_CALL(mMockIVehicleLineProvider, getVehicleLine())
        .WillByDefault(Return(mVehicleLineDefaultValue));
    ON_CALL(mMockIVehicleLineProvider, getPnetVehicleLine())
        .WillByDefault(Return(mVehicleLineDefaultValue));

    ASSERT_THAT(mVehicleLineConfStateChecker.isValidVehicleLineConfig(), Eq(false));
}

TEST_F(VehicleLineConfStateCheckerTest, can_detect_invalid_Pnet_Vehicle_Line_configuration)
{
    ON_CALL(mMockIVehicleLineProvider, getVehicleLine()).WillByDefault(Return(mVehicleLineValue));
    ON_CALL(mMockIVehicleLineProvider, getPnetVehicleLine())
        .WillByDefault(Return(mVehicleLineValue));

    ASSERT_THAT(mVehicleLineConfStateChecker.isValidPnetVehicleLineConfig(), Eq(false));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
