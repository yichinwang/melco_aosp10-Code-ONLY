/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockEmulatedVehicleHalIface.h"

#include "VehicleSpeedStorage.h"

#include <vhal_v2_0/VehicleUtils.h>

#include <gtest/gtest.h>

#include <cstdint>
#include <vector>

namespace vendor {
namespace hardware {
namespace automotive {
namespace vehicle {
namespace V1_0 {

using namespace com::mitsubishielectric::ahu::common;
using namespace android::hardware::automotive::vehicle::V2_0;
using android::hardware::automotive::vehicle::V2_0::impl::MockEmulatedVehicleHalIface;

using ::testing::_;
using ::testing::NiceMock;
using ::testing::StrictMock;
using ::testing::Test;

class VehicleSpeedStorageTest : public Test {
public:
    VehicleSpeedStorageTest()
        : mVehicleSpeedStorage{mMockEmulatedVehicleHalIface}
    {
    }

protected:
    ~VehicleSpeedStorageTest();

    NiceMock<MockEmulatedVehicleHalIface> mMockEmulatedVehicleHalIface;
    VehicleSpeedStorage mVehicleSpeedStorage;

    VehiclePropValue valVehicleSpeed{
        .prop = toInt(VehicleProperty::PERF_VEHICLE_SPEED),
        .areaId = 0,
        .status = VehiclePropertyStatus::AVAILABLE,
    };
};

VehicleSpeedStorageTest::~VehicleSpeedStorageTest() {}

TEST_F(VehicleSpeedStorageTest, trigger_all_destructors)
{
    auto vehicleSpeedStorage{std::make_unique<VehicleSpeedStorage>(mMockEmulatedVehicleHalIface)};
}

TEST_F(VehicleSpeedStorageTest, getVehicleSpeed)
{
    const std::vector<uint8_t> data{0x00, 0x0a, 0x00, 0x00};
    const CpuCommand VEHICLE_SPEED_CMD{0xF9, 0x80};
    constexpr float expectedSpeed = 1.0f;

    mVehicleSpeedStorage.onReceive(VEHICLE_SPEED_CMD, data);
    EXPECT_EQ(mVehicleSpeedStorage.getVehicleSpeed(), expectedSpeed);
}

TEST_F(VehicleSpeedStorageTest, onReceive)
{
    const std::vector<uint8_t> data{0x00, 0x0a, 0x00, 0x00};
    const CpuCommand VEHICLE_SPEED_CMD{0xF9, 0x80};

    EXPECT_CALL(mMockEmulatedVehicleHalIface, setPropertyFromVehicle(_)).Times(1);

    mVehicleSpeedStorage.onReceive(VEHICLE_SPEED_CMD, data);
}

}  // namespace V1_0
}  // namespace vehicle
}  // namespace automotive
}  // namespace hardware
}  // namespace vendor
