/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitShiftPositionNormal.h"

#include "MockIBootdStateMachine.h"
#include "MockIEarlyHmiNotificationSender.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::NiceMock;
using ::testing::ReturnRef;
using ::testing::StrEq;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

class WaitShiftPositionNormalTest : public ::testing::Test {
public:
    WaitShiftPositionNormalTest()
        : mWaitShiftPositionNormal{mMockIBootdStateMachine, mMockIEarlyHmiNotificationSender}
    {
        ON_CALL(mMockIBootdStateMachine, context()).WillByDefault(ReturnRef(mBootdFsmContext));
    }
    ~WaitShiftPositionNormalTest() override;

    BootdFsmContext mBootdFsmContext;

    NiceMock<MockIBootdStateMachine> mMockIBootdStateMachine;
    NiceMock<MockIEarlyHmiNotificationSender> mMockIEarlyHmiNotificationSender;

    WaitShiftPositionNormal mWaitShiftPositionNormal;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
WaitShiftPositionNormalTest::~WaitShiftPositionNormalTest() {}

TEST_F(WaitShiftPositionNormalTest, the_state_must_return_its_state_name)
{
    char expectedStateName[] = "WaitShiftPositionNormal";
    EXPECT_THAT(mWaitShiftPositionNormal.getName(), StrEq(expectedStateName));
}

TEST_F(
    WaitShiftPositionNormalTest,
    must_switch_to_WaitEarlyServicesTerminated_state_in_earlyCameraStatusChanged_method_if_earlyCameraStatus_false_camera_and_vps_ready_and_switchOnTrue)
{
    mBootdFsmContext.setEarlyCameraOn(false);
    mBootdFsmContext.setVpsReady();
    mBootdFsmContext.setCameraReady();
    mBootdFsmContext.setSwitchOnStatus(true);

    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::WaitEarlyServicesTerminated))
        .Times(1);
    mWaitShiftPositionNormal.earlyCameraStatusChanged();
}

TEST_F(
    WaitShiftPositionNormalTest,
    must_switch_to_WaitEarlyServicesTerminated_state_in_earlyCameraStatusChanged_method_if_earlyCameraStatus_false_camera_and_vps_ready_and_switchOnStatus_false)
{
    mBootdFsmContext.setEarlyCameraOn(false);
    mBootdFsmContext.setVpsReady();
    mBootdFsmContext.setCameraReady();
    mBootdFsmContext.setSwitchOnStatus(false);

    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::WaitEarlyServicesTerminated))
        .Times(1);
    mWaitShiftPositionNormal.earlyCameraStatusChanged();
}

TEST_F(
    WaitShiftPositionNormalTest,
    must_switch_to_WaitEarlyServicesTerminated_state_in_earlyCameraStatusChanged_method_if_earlyCameraStatus_false_camera_ready_vps_is_not_ready_and_switchOnStatus_true)
{
    mBootdFsmContext.setEarlyCameraOn(false);
    mBootdFsmContext.setCameraReady();
    mBootdFsmContext.setSwitchOnStatus(true);

    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::WaitEarlyServicesTerminated))
        .Times(1);
    mWaitShiftPositionNormal.earlyCameraStatusChanged();
}

TEST_F(
    WaitShiftPositionNormalTest,
    must_switch_to_WaitVpsReadyOnStart_if_cameraReady_and_vps_is_not_ready_and_switch_on_status_false)
{
    mBootdFsmContext.setEarlyCameraOn(false);
    mBootdFsmContext.setCameraReady();
    mBootdFsmContext.setSwitchOnStatus(false);

    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::WaitVpsReadyOnStart)).Times(1);

    mWaitShiftPositionNormal.earlyCameraStatusChanged();
}

TEST_F(
    WaitShiftPositionNormalTest,
    must_switch_to_WaitCameraReady_in_earlyCameraStatusChanged_if_earlyCameraOff_and_camera_is_not_ready)
{
    mBootdFsmContext.setEarlyCameraOn(false);

    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::WaitCameraReady)).Times(1);

    mWaitShiftPositionNormal.earlyCameraStatusChanged();
}

TEST_F(WaitShiftPositionNormalTest,
       must_not_switch_state_in_earlyCameraStatusChanged_method_if_EarlyCameraStatus_on)
{
    mBootdFsmContext.setEarlyCameraOn(true);
    EXPECT_CALL(mMockIBootdStateMachine, setState(_)).Times(0);
    mWaitShiftPositionNormal.earlyCameraStatusChanged();
}

TEST_F(WaitShiftPositionNormalTest, must_send_hideTouchScreen_in_onExit_method)
{
    EXPECT_CALL(mMockIEarlyHmiNotificationSender, hideTouchScreen()).Times(1);
    mWaitShiftPositionNormal.onExit();
}

TEST_F(
    WaitShiftPositionNormalTest,
    must_switch_to_WaitEarlyServicesTerminated_state_in_earlyServicesFinished_method_if_camera_and_vps_ready_and_switchOnTrue)
{
    mBootdFsmContext.setVpsReady();
    mBootdFsmContext.setCameraReady();
    mBootdFsmContext.setSwitchOnStatus(true);

    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::WaitEarlyServicesTerminated))
        .Times(1);
    mWaitShiftPositionNormal.earlyServicesFinished();
}

TEST_F(
    WaitShiftPositionNormalTest,
    must_switch_to_WaitEarlyServicesTerminated_state_in_earlyServicesFinished_method_if_camera_and_vps_ready_and_switchOnStatus_false)
{
    mBootdFsmContext.setVpsReady();
    mBootdFsmContext.setCameraReady();
    mBootdFsmContext.setSwitchOnStatus(false);

    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::WaitEarlyServicesTerminated))
        .Times(1);
    mWaitShiftPositionNormal.earlyServicesFinished();
}

TEST_F(
    WaitShiftPositionNormalTest,
    must_switch_to_WaitEarlyServicesTerminated_state_in_earlyServicesFinished_method_if_camera_ready_vps_is_not_ready_and_switchOnStatus_true)
{
    mBootdFsmContext.setCameraReady();
    mBootdFsmContext.setSwitchOnStatus(true);

    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::WaitEarlyServicesTerminated))
        .Times(1);
    mWaitShiftPositionNormal.earlyServicesFinished();
}

TEST_F(
    WaitShiftPositionNormalTest,
    must_switch_to_WaitVpsReadyOnStart_in_earlyServicesFinished_if_cameraReady_and_vps_is_not_ready_and_switch_on_status_false)
{
    mBootdFsmContext.setCameraReady();
    mBootdFsmContext.setSwitchOnStatus(false);

    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::WaitVpsReadyOnStart)).Times(1);

    mWaitShiftPositionNormal.earlyServicesFinished();
}

TEST_F(WaitShiftPositionNormalTest,
       must_switch_to_WaitCameraReady_in_earlyServicesFinished_if_camera_is_not_ready)
{
    mBootdFsmContext.setEarlyCameraOn(false);

    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::WaitCameraReady)).Times(1);

    mWaitShiftPositionNormal.earlyServicesFinished();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
