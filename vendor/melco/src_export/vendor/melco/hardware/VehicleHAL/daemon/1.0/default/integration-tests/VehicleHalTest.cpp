/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockICpuCom.h"

#include <CpuComClient.h>
#include <CpuComSubscription.h>
#include <MockCpuCmdReceiver.h>

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <memory>

namespace vendor {
namespace hardware {
namespace automotive {
namespace vehicle {
namespace V1_0 {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::Test;

class VehicleHalTest : public testing::Test {
public:
    VehicleHalTest()
        : mCpuCom{std::make_shared<NiceMock<FakeICpuCom>>()}
        , mCpuComSubscription{mCpuCom}
        , mCpuComClient{mCpuCom, mCpuCmdReceiver, mCpuComSubscription}
    {
    }

    virtual ~VehicleHalTest() override {}

protected:
    std::shared_ptr<NiceMock<FakeICpuCom>> mCpuCom;
    NiceMock<MockCpuCmdReceiver> mCpuCmdReceiver;
    CpuComSubscription mCpuComSubscription;

    CpuComClient mCpuComClient;
};

TEST_F(VehicleHalTest, notifyClientWithVehicleSpeed)
{
    EXPECT_CALL(mCpuCmdReceiver, onReceive(VEHICLE_SPEED_CMD, _)).Times(1);

    mCpuCom->fakeReceiveCommand(VEHICLE_SPEED_CMD, toBytes(0x0102));
}

TEST_F(VehicleHalTest, doNotNotifyClientWithVehicleSpeed)
{
    EXPECT_CALL(mCpuCmdReceiver, onReceive(VEHICLE_SPEED_CMD, _)).Times(0);

    mCpuCom->fakeReceiveCommand(SHUTDOWN_REQUEST, toBytes(0x0102));
}

}  // namespace V1_0
}  // namespace vehicle
}  // namespace automotive
}  // namespace hardware
}  // namespace vendor