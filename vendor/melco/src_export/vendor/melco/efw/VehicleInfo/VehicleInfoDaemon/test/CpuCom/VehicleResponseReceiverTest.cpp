/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <cstdint>
#include <memory>

#include <gtest/gtest.h>

#include <CpuCommand.h>
#include <MockIVehicleInfoResponseListener.h>
#include <VehicleInfoResponseReceiver.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace testing;

class VehicleInfoResponseReceiverTest : public Test {
protected:
    NiceMock<MockIVehicleInfoResponseListener> mMockIVehicleInfoResponseListener;
};

TEST_F(VehicleInfoResponseReceiverTest, trigger_all_destructors_for_different_memory_types)
{
    auto vehicleInfoResponseReceiver{std::make_unique<VehicleInfoResponseReceiver>()};
}

TEST_F(VehicleInfoResponseReceiverTest, onReceiveCmd)
{
    VehicleInfoResponseReceiver vehicleInfoResponseReceiver;
    vehicleInfoResponseReceiver.subscribe(mMockIVehicleInfoResponseListener);

    std::vector<uint8_t> givenData{1, 0, 0, 0, 0, 0};

    EXPECT_CALL(mMockIVehicleInfoResponseListener, vehicleInfoStateDataResponse(false)).Times(1);

    vehicleInfoResponseReceiver.onReceiveCmd(CpuCommand(), givenData);
}

TEST_F(VehicleInfoResponseReceiverTest, unsubscribe)
{
    VehicleInfoResponseReceiver vehicleInfoResponseReceiver;
    vehicleInfoResponseReceiver.subscribe(mMockIVehicleInfoResponseListener);
    vehicleInfoResponseReceiver.unsubscribe(mMockIVehicleInfoResponseListener);

    std::vector<uint8_t> givenData{1, 0, 0, 0, 0, 0};

    EXPECT_CALL(mMockIVehicleInfoResponseListener, vehicleInfoStateDataResponse(false)).Times(0);

    vehicleInfoResponseReceiver.onReceiveCmd(CpuCommand(), givenData);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
