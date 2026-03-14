/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockVehicle.h"
#include "MockVehicleSpeedStorage.h"

#include "VendorVehicleHal.h"

#include <hidl/Status.h>
#include <vhal_v2_0/VehicleUtils.h>

#include <cstdint>
#include <vector>

namespace vendor {
namespace hardware {
namespace automotive {
namespace vehicle {
namespace V1_0 {

using ::testing::_;
using ::testing::InvokeArgument;
using ::testing::NiceMock;
using ::testing::StrictMock;
using ::testing::Test;

using ::android::sp;
using ::android::hardware::hidl_vec;
using ::android::hardware::Return;

using namespace android::hardware::automotive::vehicle::V2_0;

class VendorVehicleHalTest : public Test {
public:
    VendorVehicleHalTest()
        : mVendorVehicleHal{mMockVehicle, mMockVehicleSpeedStorage}
    {
    }

protected:
    ~VendorVehicleHalTest();

    NiceMock<MockVehicle> mMockVehicle;
    NiceMock<MockVehicleSpeedStorage> mMockVehicleSpeedStorage;
    VendorVehicleHal mVendorVehicleHal;
};

VendorVehicleHalTest::~VendorVehicleHalTest() {}

TEST_F(VendorVehicleHalTest, trigger_all_destructors)
{
    auto vendorVehicleHal{
        std::make_unique<VendorVehicleHal>(mMockVehicle, mMockVehicleSpeedStorage)};
}

TEST_F(VendorVehicleHalTest, getAllPropConfigs)
{
    VendorVehicleHal::getAllPropConfigs_cb callback;

    EXPECT_CALL(mMockVehicle, getAllPropConfigs(_)).Times(1);
    mVendorVehicleHal.getAllPropConfigs(callback);
}

TEST_F(VendorVehicleHalTest, getPropConfigs)
{
    std::vector<int32_t> v;
    hidl_vec<int32_t> properties(v);
    VendorVehicleHal::getPropConfigs_cb callback;

    EXPECT_CALL(mMockVehicle, getPropConfigs(_, _)).Times(1);
    mVendorVehicleHal.getPropConfigs(properties, callback);
}

using get_cb = std::function<void(StatusCode status, const VehiclePropValue& propValue)>;

TEST_F(VendorVehicleHalTest, get_default)
{
    VehiclePropValue value;
    VendorVehicleHal::get_cb callback = [](StatusCode, const VehiclePropValue&) {};

    EXPECT_CALL(mMockVehicle, get(_, _)).Times(1);
    mVendorVehicleHal.get(value, callback);
}

TEST_F(VendorVehicleHalTest, get_parkingBreakOn)
{
    VehiclePropValue value = {
        .prop = toInt(VehicleProperty::PARKING_BRAKE_ON),
        .value.int32Values = std::vector<int32_t>{123},
    };
    constexpr int32_t expectedValue = 1;

    VendorVehicleHal::get_cb callback = [expectedValue](StatusCode,
                                                        const VehiclePropValue& outValue) {
        EXPECT_EQ(outValue.value.int32Values[0], expectedValue);
    };
    EXPECT_CALL(mMockVehicle, get(_, _))
        .WillOnce(testing::DoAll(InvokeArgument<1>(StatusCode::OK, value),
                                 testing::Return(Return<void>())));

    mVendorVehicleHal.get(value, callback);
}

TEST_F(VendorVehicleHalTest, get_nightMode)
{
    VehiclePropValue value = {
        .prop = toInt(VehicleProperty::NIGHT_MODE),
        .value.int32Values = std::vector<int32_t>{123},
    };
    constexpr int32_t expectedValue = 0;

    VendorVehicleHal::get_cb callback = [expectedValue](StatusCode,
                                                        const VehiclePropValue& outValue) {
        EXPECT_EQ(outValue.value.int32Values[0], expectedValue);
    };
    EXPECT_CALL(mMockVehicle, get(_, _))
        .WillOnce(testing::DoAll(InvokeArgument<1>(StatusCode::OK, value),
                                 testing::Return(Return<void>())));

    mVendorVehicleHal.get(value, callback);
}

TEST_F(VendorVehicleHalTest, get_gearSelection)
{
    VehiclePropValue value = {
        .prop = toInt(VehicleProperty::GEAR_SELECTION),
        .value.int32Values = std::vector<int32_t>{123},
    };
    constexpr int32_t expectedValue = toInt(VehicleGear::GEAR_PARK);

    VendorVehicleHal::get_cb callback = [expectedValue](StatusCode,
                                                        const VehiclePropValue& outValue) {
        EXPECT_EQ(outValue.value.int32Values[0], expectedValue);
    };
    EXPECT_CALL(mMockVehicle, get(_, _))
        .WillOnce(testing::DoAll(InvokeArgument<1>(StatusCode::OK, value),
                                 testing::Return(Return<void>())));

    mVendorVehicleHal.get(value, callback);
}

TEST_F(VendorVehicleHalTest, get_perfVehicleSpeed)
{
    VehiclePropValue value = {
        .prop = toInt(VehicleProperty::PERF_VEHICLE_SPEED),
        .value.floatValues = std::vector<float>{0},
    };
    constexpr float expectedValue = 123.45f;

    VendorVehicleHal::get_cb callback = [expectedValue](StatusCode,
                                                        const VehiclePropValue& outValue) {
        EXPECT_EQ(outValue.value.floatValues[0], expectedValue);
    };

    EXPECT_CALL(mMockVehicleSpeedStorage, getVehicleSpeed())
        .WillOnce(testing::Return(expectedValue));
    EXPECT_CALL(mMockVehicle, get(_, _))
        .WillOnce(testing::DoAll(InvokeArgument<1>(StatusCode::OK, value),
                                 testing::Return(Return<void>())));

    mVendorVehicleHal.get(value, callback);
}

TEST_F(VendorVehicleHalTest, set)
{
    VehiclePropValue value;

    EXPECT_CALL(mMockVehicle, set(_)).WillOnce(testing::Return(StatusCode::OK));
    EXPECT_EQ(mVendorVehicleHal.set(value), StatusCode::OK);
}

TEST_F(VendorVehicleHalTest, subscribe)
{
    sp<IVehicleCallback> callback;
    std::vector<SubscribeOptions> v;
    hidl_vec<SubscribeOptions> subscribeOptions(v);

    EXPECT_CALL(mMockVehicle, subscribe(_, _)).WillOnce(testing::Return(StatusCode::OK));
    EXPECT_EQ(mVendorVehicleHal.subscribe(callback, subscribeOptions), StatusCode::OK);
}

TEST_F(VendorVehicleHalTest, unsubscribe)
{
    sp<IVehicleCallback> callback;
    int32_t propId = 0;

    EXPECT_CALL(mMockVehicle, unsubscribe(_, _)).WillOnce(testing::Return(StatusCode::OK));
    EXPECT_EQ(mVendorVehicleHal.unsubscribe(callback, propId), StatusCode::OK);
}

TEST_F(VendorVehicleHalTest, debugDump)
{
    VendorVehicleHal::debugDump_cb callback;

    EXPECT_CALL(mMockVehicle, debugDump(_)).Times(1);
    mVendorVehicleHal.debugDump(callback);
}

}  // namespace V1_0
}  // namespace vehicle
}  // namespace automotive
}  // namespace hardware
}  // namespace vendor