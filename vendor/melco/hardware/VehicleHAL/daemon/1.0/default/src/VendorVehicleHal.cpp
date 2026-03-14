/**
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VendorVehicleHal.h"
#include "VehicleHalLog.h"

#include <vhal_v2_0/VehicleObjectPool.h>
#include <vhal_v2_0/VehicleUtils.h>

#include <utils/SystemClock.h>

namespace vendor {
namespace hardware {
namespace automotive {
namespace vehicle {
namespace V1_0 {

namespace {

constexpr int GEAR_SELECTION_DEFAULT = toInt(VehicleGear::GEAR_PARK);
constexpr int NIGHT_MODE_DEFAULT = 0;
constexpr int PARKING_BRAKE_ON_DEFAULT = 1;

}  // namespace

VendorVehicleHal::VendorVehicleHal(IVehicle& impl, IVehicleSpeedStorage& vehicleSpeedStorage)
    : mAospImpl{impl}
    , mVehicleSpeedStorage{vehicleSpeedStorage}
{
}

Return<void> VendorVehicleHal::getAllPropConfigs(getAllPropConfigs_cb _hidl_cb)
{
    return mAospImpl.getAllPropConfigs(_hidl_cb);
}

Return<void> VendorVehicleHal::getPropConfigs(const hidl_vec<int32_t>& properties,
                                              getPropConfigs_cb _hidl_cb)
{
    return mAospImpl.getPropConfigs(properties, _hidl_cb);
}

Return<void> VendorVehicleHal::get(const VehiclePropValue& requestedPropValue, get_cb _hidl_cb)
{
    StatusCode outStatus;
    VehiclePropValue outValue{.timestamp = android::elapsedRealtimeNano()};
    auto retValue = mAospImpl.get(
        requestedPropValue,
        [&outStatus, &outValue](StatusCode status, const VehiclePropValue& propValue) {
            outStatus = status;
            outValue = propValue;
        });

    switch (requestedPropValue.prop) {
    case toInt(VehicleProperty::PERF_VEHICLE_SPEED):
        outStatus = StatusCode::OK;
        outValue.value.floatValues[0] = mVehicleSpeedStorage.getVehicleSpeed();
        break;

    case toInt(VehicleProperty::GEAR_SELECTION):
        outStatus = StatusCode::OK;
        outValue.value.int32Values[0] = GEAR_SELECTION_DEFAULT;
        break;

    case toInt(VehicleProperty::NIGHT_MODE):
        outStatus = StatusCode::OK;
        outValue.value.int32Values[0] = NIGHT_MODE_DEFAULT;
        break;

    case toInt(VehicleProperty::PARKING_BRAKE_ON):
        outStatus = StatusCode::OK;
        outValue.value.int32Values[0] = PARKING_BRAKE_ON_DEFAULT;
        break;
    }

    _hidl_cb(outStatus, outValue);
    return retValue;
}  // LCOV_EXCL_LINE

Return<StatusCode> VendorVehicleHal::set(const VehiclePropValue& value)
{
    return mAospImpl.set(value);
}

Return<StatusCode> VendorVehicleHal::subscribe(const sp<IVehicleCallback>& callback,
                                               const hidl_vec<SubscribeOptions>& options)
{
    return mAospImpl.subscribe(callback, options);
}

Return<StatusCode> VendorVehicleHal::unsubscribe(const sp<IVehicleCallback>& callback,
                                                 int32_t propId)
{
    return mAospImpl.unsubscribe(callback, propId);
}

Return<void> VendorVehicleHal::debugDump(debugDump_cb _hidl_cb)
{
    return mAospImpl.debugDump(_hidl_cb);
}

}  // namespace V1_0
}  // namespace vehicle
}  // namespace automotive
}  // namespace hardware
}  // namespace vendor
