/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include "CpuComClient.h"
#include "CpuComCommands.h"
#include <CpuCom.h>
#include <memory>
#include <mock/mock_CpuCom.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::_;
using ::testing::NiceMock;

/**
 * Verifies that CpuComClient creates its members correctly
 * and returns correct references to the ones.
 */
TEST(CpuComClientTest, GettersCall)
{
    // Arrangements
    CpuComClient mCpuComClient(cpucom::ICpuCom::create());
    IVehicleInfoRequest* mpVehicleInfoRequest = NULL;
    IVehicleInfoStateSubscription* mpVehicleInfoStateSubscription = NULL;
    ISettingChangeResponseSubscription* mpSettingChangeResponseSubscription = NULL;
    ICpuComChangeSender* mpCpuComChangeSender = NULL;

    // Action
    mpVehicleInfoRequest = &mCpuComClient.getVehicleInfoCpuComRequest();
    mpVehicleInfoStateSubscription = &mCpuComClient.getVehicleInfoResponseReceiver();
    mpSettingChangeResponseSubscription = &mCpuComClient.getSettingChangeResponseReceiver();
    mpCpuComChangeSender = &mCpuComClient.getCpuComChangeSender();

    // Verification
    EXPECT_TRUE(mpVehicleInfoRequest);
    EXPECT_TRUE(mpVehicleInfoStateSubscription);
    EXPECT_TRUE(mpSettingChangeResponseSubscription);
    EXPECT_TRUE(mpCpuComChangeSender);
}

/**
 * Verifies that CpuComClient subscribes to all needed commands from CpuCom.
 */
TEST(CpuComClientTest, SubscribeCpuComCall)
{
    // Arrangements
    std::shared_ptr<NiceMock<cpucom::mock_ICpuCom>> mpCpuComMock =
        std::make_shared<NiceMock<cpucom::mock_ICpuCom>>();

    // Verification
    EXPECT_CALL(*mpCpuComMock.get(), subscribe(STATE_DATA_RECEIVE_START_RESPONSE, _)).Times(1);
    EXPECT_CALL(*mpCpuComMock.get(), subscribe(SETTING_CHANGE_RESPONSE, _)).Times(1);

    // Action
    CpuComClient mCpuComClient(mpCpuComMock);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
