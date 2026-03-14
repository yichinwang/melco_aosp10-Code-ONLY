/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "SystemStateDetectionOnCameraReady.h"

#include "BootdFsmContext.h"
#include "MockIBootdStateMachine.h"
#include "MockISwitchOnStatusRequestSender.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::ReturnRef;
using ::testing::StrEq;
using ::testing::Test;

class SystemStateDetectionOnCameraReadyTest : public Test {
protected:
    SystemStateDetectionOnCameraReadyTest()
        : mSystemStateDetectionOnCameraReady{mBootdStateMachineMock, mSwitchOnStatusRequestSender}
    {
        ON_CALL(mBootdStateMachineMock, context()).WillByDefault(ReturnRef(mContext));
    }

    BootdFsmContext mContext;
    NiceMock<MockIBootdStateMachine> mBootdStateMachineMock;
    NiceMock<MockISwitchOnStatusRequestSender> mSwitchOnStatusRequestSender;

    SystemStateDetectionOnCameraReady mSystemStateDetectionOnCameraReady;
};

TEST_F(SystemStateDetectionOnCameraReadyTest, the_state_must_return_its_name)
{
    const char expectedStateName[] = "SystemStateDetectionOnCameraReady";
    EXPECT_THAT(mSystemStateDetectionOnCameraReady.getName(), StrEq(expectedStateName));
}

TEST_F(SystemStateDetectionOnCameraReadyTest,
       must_send_switchOnStatusRequest_in_onEnter_method_if_vps_is_not_ready)
{
    EXPECT_CALL(mSwitchOnStatusRequestSender, sendSwitchOnStatusRequest()).Times(1);
    mSystemStateDetectionOnCameraReady.onEnter();
}

TEST_F(SystemStateDetectionOnCameraReadyTest,
       must_not_send_switchOnStatusRequest_in_onEnter_method_if_vps_is_ready)
{
    mContext.setVpsReady();
    EXPECT_CALL(mSwitchOnStatusRequestSender, sendSwitchOnStatusRequest()).Times(0);
    mSystemStateDetectionOnCameraReady.onEnter();
}

TEST_F(SystemStateDetectionOnCameraReadyTest,
       must_switch_to_WaitEarlyServicesTerminated_in_onEnter_if_vpcReady_and_switchOnStatus_true)
{
    mContext.setVpsReady();
    mContext.setSwitchOnStatus(true);

    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::WaitEarlyServicesTerminated))
        .Times(1);

    mSystemStateDetectionOnCameraReady.onEnter();
}

TEST_F(SystemStateDetectionOnCameraReadyTest,
       must_switch_to_WaitEarlyServicesTerminated_in_switchOnStatusChanged_method_if_switchOn_true)
{
    mContext.setSwitchOnStatus(true);

    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::WaitEarlyServicesTerminated))
        .Times(1);

    mSystemStateDetectionOnCameraReady.switchOnStatusChanged();
}

TEST_F(SystemStateDetectionOnCameraReadyTest, must_switch_to_WaitVpsReadyOnStart_if_switchOn_false)
{
    mContext.setSwitchOnStatus(false);

    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::WaitVpsReadyOnStart)).Times(1);

    mSystemStateDetectionOnCameraReady.switchOnStatusChanged();
}

TEST_F(SystemStateDetectionOnCameraReadyTest,
       must_switch_to_WaitEarlyServicesTerminated_in_vpsReady_method)
{
    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::WaitEarlyServicesTerminated))
        .Times(1);

    mSystemStateDetectionOnCameraReady.vpsReady();
}

TEST_F(SystemStateDetectionOnCameraReadyTest,
       must_switch_to_WaitShiftPositionNormalOnCameraReady_if_earlyCameraStatus_changed_to_on)
{
    mContext.setEarlyCameraOn(true);

    EXPECT_CALL(mBootdStateMachineMock,
                setState(BootdStateId::WaitShiftPositionNormalOnCameraReady));

    mSystemStateDetectionOnCameraReady.earlyCameraStatusChanged();
}

TEST_F(SystemStateDetectionOnCameraReadyTest,
       must_not_switch_state_if_earlyCameraStatus_changed_to_off)
{
    mContext.setEarlyCameraOn(false);

    EXPECT_CALL(mBootdStateMachineMock, setState(_)).Times(0);

    mSystemStateDetectionOnCameraReady.earlyCameraStatusChanged();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
