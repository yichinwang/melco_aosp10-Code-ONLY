/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SystemStateDetectionOnEarlyRvc.h"

#include "BootdFsmContext.h"
#include "MockIAnimationController.h"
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
using ::testing::Return;
using ::testing::ReturnRef;
using ::testing::StrEq;
using ::testing::Test;

class SystemStateDetectionOnEarlyRvcTest : public Test {
protected:
    SystemStateDetectionOnEarlyRvcTest()
        : mSystemStateDetectionOnEarlyRvc{mBootdStateMachineMock, mSwitchOnStatusRequestSenderMock,
                                          mAnimationControllerMock}
    {
        ON_CALL(mBootdStateMachineMock, context()).WillByDefault(ReturnRef(mContext));
    }

    BootdFsmContext mContext;
    NiceMock<MockIBootdStateMachine> mBootdStateMachineMock;
    NiceMock<MockISwitchOnStatusRequestSender> mSwitchOnStatusRequestSenderMock;
    NiceMock<MockIAnimationController> mAnimationControllerMock;

    SystemStateDetectionOnEarlyRvc mSystemStateDetectionOnEarlyRvc;
};

TEST_F(SystemStateDetectionOnEarlyRvcTest, the_state_must_return_its_name)
{
    const char expectedName[] = "SystemStateDetectionOnEarlyRvc";
    EXPECT_THAT(mSystemStateDetectionOnEarlyRvc.getName(), StrEq(expectedName));
}

TEST_F(SystemStateDetectionOnEarlyRvcTest,
       must_send_switchOnStatusRequest_in_onEnter_method_if_vps_not_Ready)
{
    EXPECT_CALL(mSwitchOnStatusRequestSenderMock, sendSwitchOnStatusRequest()).Times(1);
    mSystemStateDetectionOnEarlyRvc.onEnter();
}

TEST_F(SystemStateDetectionOnEarlyRvcTest,
       must_switch_to_correct_state_in_onEnter_method_if_vpsReady_and_switchOnStatus_true)
{
    auto expectedState{BootdStateId::RequestDisplayStartupAnimationViaSurfaceflinger};
    EXPECT_CALL(mAnimationControllerMock, getNextDisplayState(_)).WillOnce(Return(expectedState));
    mContext.setVpsReady();
    mContext.setSwitchOnStatus(true);

    EXPECT_CALL(mBootdStateMachineMock, setState(expectedState)).Times(1);

    mSystemStateDetectionOnEarlyRvc.onEnter();
}

TEST_F(
    SystemStateDetectionOnEarlyRvcTest,
    must_switch_to_RequestSplashScreen_in_onEnter_method_if_vpsReady_switchOnStatus_false_and_earlyMainTimeout_is_not_occured)
{
    mContext.setVpsReady();
    mContext.setSwitchOnStatus(false);

    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::RequestSplashScreen)).Times(1);

    mSystemStateDetectionOnEarlyRvc.onEnter();
}

TEST_F(
    SystemStateDetectionOnEarlyRvcTest,
    must_switch_to_FinishEarlyHmi_in_onEnter_method_if_vpsReady_true_and_switchOnStatus_false_and_earlyMainTimeout_occurred)
{
    mContext.setVpsReady();
    mContext.setSwitchOnStatus(false);
    mContext.setEarlyMainTimeout();

    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::FinishEarlyHmi)).Times(1);

    mSystemStateDetectionOnEarlyRvc.onEnter();
}

TEST_F(SystemStateDetectionOnEarlyRvcTest, must_not_switch_state_in_onEnter_method_if_vps_not_ready)
{
    EXPECT_CALL(mBootdStateMachineMock, setState(_)).Times(0);

    mSystemStateDetectionOnEarlyRvc.onEnter();
}

TEST_F(SystemStateDetectionOnEarlyRvcTest,
       must_switch_to_correct_state_in_vpsReady_method_if_switchOnStatus_true)
{
    auto expectedState{BootdStateId::RequestDisplayStartupAnimationViaSurfaceflinger};
    EXPECT_CALL(mAnimationControllerMock, getNextDisplayState(_)).WillOnce(Return(expectedState));
    mContext.setSwitchOnStatus(true);
    mContext.setVpsReady();

    EXPECT_CALL(mBootdStateMachineMock, setState(expectedState)).Times(1);

    mSystemStateDetectionOnEarlyRvc.vpsReady();
}

TEST_F(
    SystemStateDetectionOnEarlyRvcTest,
    must_switch_to_RequestSplashScreen_in_vpsReady_method_if_switchOnStatus_false_and_EarlyMainTimeout_is_not_occurred)
{
    mContext.setSwitchOnStatus(false);
    mContext.setVpsReady();

    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::RequestSplashScreen)).Times(1);

    mSystemStateDetectionOnEarlyRvc.vpsReady();
}

TEST_F(
    SystemStateDetectionOnEarlyRvcTest,
    must_switch_to_RequestSplashScreen_in_vpsReady_method_if_switchOnStatus_false_and_vps_is_not_ready)
{
    mContext.setSwitchOnStatus(false);
    mContext.setEarlyMainTimeout();

    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::RequestSplashScreen)).Times(1);

    mSystemStateDetectionOnEarlyRvc.vpsReady();
}

TEST_F(
    SystemStateDetectionOnEarlyRvcTest,
    must_switch_to_FinishEarlyHmi_in_vpsReady_method_if_switchOnStatus_false_and_EarlyMainTimeout_occurred)
{
    mContext.setSwitchOnStatus(false);
    mContext.setVpsReady();
    mContext.setEarlyMainTimeout();

    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::FinishEarlyHmi)).Times(1);

    mSystemStateDetectionOnEarlyRvc.vpsReady();
}

TEST_F(SystemStateDetectionOnEarlyRvcTest,
       must_switch_to_correct_state_in_switchOnStatusChanged_method_if_switchOnStatus_true)
{
    auto expectedState{BootdStateId::RequestDisplayStartupAnimationViaSurfaceflinger};
    EXPECT_CALL(mAnimationControllerMock, getNextDisplayState(_)).WillOnce(Return(expectedState));
    mContext.setSwitchOnStatus(true);

    EXPECT_CALL(mBootdStateMachineMock, setState(expectedState)).Times(1);

    mSystemStateDetectionOnEarlyRvc.switchOnStatusChanged();
}

TEST_F(
    SystemStateDetectionOnEarlyRvcTest,
    must_switch_to_RequestSplashScreen_in_switchOnStatusChanged_method_if_switchOnStatus_false_and_earlyMainTimeout_is_not_occured)
{
    mContext.setSwitchOnStatus(false);

    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::RequestSplashScreen)).Times(1);

    mSystemStateDetectionOnEarlyRvc.switchOnStatusChanged();
}

TEST_F(
    SystemStateDetectionOnEarlyRvcTest,
    must_switch_to_FinishEarlyHmi_in_switchOnStatusChanged_method_if_switchOnStatus_false_earlyMainTimeout_occured_and_vpsReady)
{
    mContext.setSwitchOnStatus(false);
    mContext.setEarlyMainTimeout();
    mContext.setVpsReady();

    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::FinishEarlyHmi)).Times(1);

    mSystemStateDetectionOnEarlyRvc.switchOnStatusChanged();
}

TEST_F(SystemStateDetectionOnEarlyRvcTest, must_switch_to_ShutdownAnimationRequested)
{
    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::ShutdownAnimationRequested));

    mSystemStateDetectionOnEarlyRvc.shutdownAnimationRequest();
}

TEST_F(SystemStateDetectionOnEarlyRvcTest,
       must_switch_state_to_ShowTransparentScreenOnEarlyPhase_in_rvcDisplayCompleted)
{
    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::ShowTransparentScreenOnEarlyPhase));

    mSystemStateDetectionOnEarlyRvc.rvcDisplayCompleted();
}

TEST_F(SystemStateDetectionOnEarlyRvcTest,
       must_switch_state_to_showBlackScreen_if_userStatus_changed_to_off)
{
    mContext.setUserStatusOn(false);

    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::ShowBlackScreenViaSurfaceflinger));

    mSystemStateDetectionOnEarlyRvc.userStatusChanged();
}

TEST_F(SystemStateDetectionOnEarlyRvcTest, must_not_switch_state_if_userStatus_changed_to_On)
{
    mContext.setUserStatusOn(true);

    EXPECT_CALL(mBootdStateMachineMock, setState(_)).Times(0);

    mSystemStateDetectionOnEarlyRvc.userStatusChanged();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
