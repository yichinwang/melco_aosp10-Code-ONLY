/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleSpeedStorage.h"
#include "VehicleHalLog.h"

#include <vhal_v2_0/VehicleObjectPool.h>
#include <vhal_v2_0/VehicleUtils.h>

#include <utils/SystemClock.h>

namespace vendor {
namespace hardware {
namespace automotive {
namespace vehicle {
namespace V1_0 {

using namespace com::mitsubishielectric::ahu::common;
using namespace android::hardware::automotive::vehicle::V2_0;
using android::hardware::automotive::vehicle::V2_0::impl::EmulatedVehicleHalIface;

namespace {
constexpr int VEHICLE_SPEED_HIGH = 0;
constexpr int VEHICLE_SPEED_LOW = 1;

constexpr int BITS_IN_BYTE = 8;

VehiclePropValue valVehicleSpeed{
    .prop = toInt(VehicleProperty::PERF_VEHICLE_SPEED),
    .areaId = 0,
    .status = VehiclePropertyStatus::AVAILABLE,
};

}  // namespace

VehicleSpeedStorage::VehicleSpeedStorage(EmulatedVehicleHalIface& listener)
    : mListener{listener}
    , mVehicleSpeed{0.0f}
{
}

float VehicleSpeedStorage::getVehicleSpeed() const
{
    std::lock_guard<std::mutex> lock(mSpeedMtx);

    MLOGI(LogId::VehicleSpeedStorage_get, mVehicleSpeed);
    return mVehicleSpeed;
}

void VehicleSpeedStorage::onReceive(const CpuCommand&, const std::vector<uint8_t>& data)
{
    std::lock_guard<std::mutex> lock(mSpeedMtx);

    mVehicleSpeed = getSpeedBigEndian(data);
    MLOGI(LogId::VehicleSpeedStorage_receive, mVehicleSpeed);

    valVehicleSpeed.timestamp = android::elapsedRealtimeNano();
    valVehicleSpeed.value.floatValues = std::vector<float>{mVehicleSpeed};

    mListener.setPropertyFromVehicle(valVehicleSpeed);
}

float VehicleSpeedStorage::getSpeedBigEndian(const std::vector<uint8_t>& data) const
{
    // Convert raw speed to float value
    return ((data[VEHICLE_SPEED_HIGH] << BITS_IN_BYTE) | data[VEHICLE_SPEED_LOW]) / 10.0f;
}

}  // namespace V1_0
}  // namespace vehicle
}  // namespace automotive
}  // namespace hardware
}  // namespace vendor
