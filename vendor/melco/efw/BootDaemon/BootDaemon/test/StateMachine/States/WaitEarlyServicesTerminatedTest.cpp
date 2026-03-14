/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitEarlyServicesTerminated.h"

#include "MockIAnimationController.h"
#include "MockIBootdStateMachine.h"
#include "MockICameraDaemonNotificationSender.h"
#include "MockIEarlyServicesNotificationSender.h"
#include "MockIEarlyStartCompleteSender.h"
#include "MockIHwComposerSwitcher.h"
#include "MockITimer.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::ReturnRef;
using ::testing::StrEq;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

class WaitEarlyServicesTerminatedTest : public ::testing::Test {
public:
    WaitEarlyServicesTerminatedTest()
        : mWaitEarlyServicesTerminated{mMockIBootdStateMachine,
                                       mMockICameraDaemonNotificationSender,
                                       mMockIEarlyServicesNotificationSender,
                                       mMockIEarlyStartCompleteSender,
                                       mMockEarlyMainWaitingTimer,
                                       mMockAnimationController,
                                       mMockIHwComposerSwitcher}
    {
        ON_CALL(mMockIBootdStateMachine, context()).WillByDefault(ReturnRef(mBootdFsmContext));
    }
    ~WaitEarlyServicesTerminatedTest() override;

    BootdFsmContext mBootdFsmContext;

    NiceMock<MockIBootdStateMachine> mMockIBootdStateMachine;
    NiceMock<MockICameraDaemonNotificationSender> mMockICameraDaemonNotificationSender;
    NiceMock<MockIEarlyServicesNotificationSender> mMockIEarlyServicesNotificationSender;
    NiceMock<MockIEarlyStartCompleteSender> mMockIEarlyStartCompleteSender;
    NiceMock<MockITimer> mMockEarlyMainWaitingTimer;
    NiceMock<MockIAnimationController> mMockAnimationController;
    NiceMock<MockIHwComposerSwitcher> mMockIHwComposerSwitcher;

    WaitEarlyServicesTerminated mWaitEarlyServicesTerminated;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
WaitEarlyServicesTerminatedTest::~WaitEarlyServicesTerminatedTest() {}

TEST_F(WaitEarlyServicesTerminatedTest, the_state_must_return_its_state_name)
{
    char expectedStateName[] = "WaitEarlyServicesTerminated";
    EXPECT_THAT(mWaitEarlyServicesTerminated.getName(), StrEq(expectedStateName));
}

TEST_F(WaitEarlyServicesTerminatedTest,
       must_send_bootDaemonReady_in_onEnter_method_if_EarlyServices_not_finished)
{
    EXPECT_CALL(mMockIEarlyServicesNotificationSender, bootDaemonReady()).Times(1);
    mWaitEarlyServicesTerminated.onEnter();
}

TEST_F(WaitEarlyServicesTerminatedTest,
       must_start_earlyMainWaitingTimer_in_onEnter_method_if_EarlyServices_not_finished)
{
    EXPECT_CALL(mMockEarlyMainWaitingTimer, start()).Times(1);
    mWaitEarlyServicesTerminated.onEnter();
}

TEST_F(WaitEarlyServicesTerminatedTest,
       must_do_not_send_bootDaemonReady_in_onEnter_method_if_EarlyServices_finished)
{
    mBootdFsmContext.setEarlyServicesFinished();
    EXPECT_CALL(mMockIEarlyServicesNotificationSender, bootDaemonReady()).Times(0);
    mWaitEarlyServicesTerminated.onEnter();
}

TEST_F(WaitEarlyServicesTerminatedTest,
       must_call_switchCameraRole_if_earlyServices_are_finished_in_onEnter_method)
{
    mBootdFsmContext.setEarlyServicesFinished();
    EXPECT_CALL(mMockICameraDaemonNotificationSender, switchCameraRole()).Times(1);
    mWaitEarlyServicesTerminated.onEnter();
}

TEST_F(WaitEarlyServicesTerminatedTest,
       must_send_earlyStartComplete_in_onEnter_method_if_earlyServices_finished)
{
    mBootdFsmContext.setEarlyServicesFinished();
    EXPECT_CALL(mMockIEarlyStartCompleteSender, sendEarlyStartComplete()).Times(1);
    mWaitEarlyServicesTerminated.onEnter();
}

TEST_F(
    WaitEarlyServicesTerminatedTest,
    must_switch_state_to_ShowBlackScreenViaSurfaceflinger_in_onEnter_method_if_earlyServicesFinished_and_userOff)
{
    mBootdFsmContext.setEarlyServicesFinished();
    mBootdFsmContext.setUserStatusOn(false);
    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::ShowBlackScreenViaSurfaceflinger))
        .Times(1);
    mWaitEarlyServicesTerminated.onEnter();
}

TEST_F(
    WaitEarlyServicesTerminatedTest,
    must_switch_state_to_correct_state_in_onEnter_method_if_userStatusOn_and_earlyServicesFinished_and_vps_not_ready)
{
    auto expectedState{BootdStateId::RequestDisplayStartupAnimationViaSurfaceflinger};
    EXPECT_CALL(mMockAnimationController, getNextDisplayState(_)).WillOnce(Return(expectedState));
    mBootdFsmContext.setUserStatusOn(true);
    mBootdFsmContext.setEarlyServicesFinished();
    EXPECT_CALL(mMockIBootdStateMachine, setState(expectedState)).Times(1);
    mWaitEarlyServicesTerminated.onEnter();
}

TEST_F(
    WaitEarlyServicesTerminatedTest,
    must_switch_state_to_FinishEarlyHmi_in_onEnter_method_if_vpsReady_and_userStatusOn_and_earlyServicesFinished_on_Idle)
{
    mBootdFsmContext.setVpsReady();
    mBootdFsmContext.setUserStatusOn(true);
    mBootdFsmContext.setSwitchOnStatus(false);
    mBootdFsmContext.setEarlyServicesFinished();
    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::FinishEarlyHmi)).Times(1);
    mWaitEarlyServicesTerminated.onEnter();
}

TEST_F(
    WaitEarlyServicesTerminatedTest,
    must_switch_correct_state_in_onEnter_method_if_vpsReady_and_userStatusOn_and_earlyServicesFinished_on_Full)
{
    auto expectedState{BootdStateId::RequestDisplayStartupAnimationViaSurfaceflinger};
    mBootdFsmContext.setVpsReady();
    mBootdFsmContext.setUserStatusOn(true);
    mBootdFsmContext.setSwitchOnStatus(true);
    mBootdFsmContext.setEarlyServicesFinished();
    EXPECT_CALL(mMockAnimationController, getNextDisplayState(_)).WillOnce(Return(expectedState));
    EXPECT_CALL(mMockIBootdStateMachine, setState(expectedState)).Times(1);
    mWaitEarlyServicesTerminated.onEnter();
}

TEST_F(
    WaitEarlyServicesTerminatedTest,
    must_switch_state_to_FinishEarlyHmi_in_onEnter_method_if_vpsReady_and_userStatusOn_and_earlyServicesFinished_on_Full_with_ealryMainTimeout)
{
    mBootdFsmContext.setVpsReady();
    mBootdFsmContext.setUserStatusOn(true);
    mBootdFsmContext.setSwitchOnStatus(true);
    mBootdFsmContext.setEarlyServicesFinished();
    mBootdFsmContext.setEarlyMainTimeout();
    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::FinishEarlyHmi)).Times(1);
    mWaitEarlyServicesTerminated.onEnter();
}

TEST_F(WaitEarlyServicesTerminatedTest,
       must_not_call_switchCameraRole_if_earlyServices_are_not_finished_in_onEnter_method)
{
    EXPECT_FALSE(mBootdFsmContext.isEarlyServicesFinished());
    EXPECT_CALL(mMockICameraDaemonNotificationSender, switchCameraRole()).Times(0);
    mWaitEarlyServicesTerminated.onEnter();
}

TEST_F(WaitEarlyServicesTerminatedTest,
       must_not_send_earlyStartComplete_in_onEnter_method_if_EarlyServices_are_not_finished)
{
    EXPECT_CALL(mMockIEarlyStartCompleteSender, sendEarlyStartComplete()).Times(0);
    mWaitEarlyServicesTerminated.onEnter();
}

TEST_F(
    WaitEarlyServicesTerminatedTest,
    must_not_call_stopObservingEarlyCamera_if_earlyServicesFinished_not_changed_to_finished_in_onEnter_method)
{
    EXPECT_FALSE(mBootdFsmContext.isEarlyServicesFinished());
    mWaitEarlyServicesTerminated.onEnter();
}

TEST_F(WaitEarlyServicesTerminatedTest,
       must_not_switch_state_if_earlyServicesFinished_not_changed_to_finished_in_onEnter_method)
{
    EXPECT_FALSE(mBootdFsmContext.isEarlyServicesFinished());
    EXPECT_CALL(mMockIBootdStateMachine, setState(_)).Times(0);
    mWaitEarlyServicesTerminated.onEnter();
}

TEST_F(
    WaitEarlyServicesTerminatedTest,
    must_switch_to_FinishEarlyHmi_state_in_earlyServicesFinished_method_if_userOn_and_vpsReady_on_Idle)
{
    mBootdFsmContext.setUserStatusOn(true);
    mBootdFsmContext.setVpsReady();
    mBootdFsmContext.setSwitchOnStatus(false);
    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::FinishEarlyHmi)).Times(1);
    mWaitEarlyServicesTerminated.earlyServicesFinished();
}

TEST_F(WaitEarlyServicesTerminatedTest,
       must_switch_to_correct_state_in_earlyServicesFinished_method_if_userOn_and_vpsReady_on_Full)
{
    auto expectedState{BootdStateId::RequestDisplayStartupAnimationViaSurfaceflinger};
    mBootdFsmContext.setUserStatusOn(true);
    mBootdFsmContext.setVpsReady();
    mBootdFsmContext.setSwitchOnStatus(true);
    EXPECT_CALL(mMockAnimationController, getNextDisplayState(_)).WillOnce(Return(expectedState));
    EXPECT_CALL(mMockIBootdStateMachine, setState(expectedState)).Times(1);
    mWaitEarlyServicesTerminated.earlyServicesFinished();
}

TEST_F(
    WaitEarlyServicesTerminatedTest,
    must_switch_to_FinishEarlyHmi_state_in_earlyServicesFinished_method_if_userOn_and_vpsReady_on_Full_with_EarlyMainTimeout)
{
    mBootdFsmContext.setUserStatusOn(true);
    mBootdFsmContext.setVpsReady();
    mBootdFsmContext.setSwitchOnStatus(true);
    mBootdFsmContext.setEarlyMainTimeout();
    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::FinishEarlyHmi)).Times(1);
    mWaitEarlyServicesTerminated.earlyServicesFinished();
}

TEST_F(WaitEarlyServicesTerminatedTest,
       must_switch_to_correct_state_in_earlyServicesFinished_method_if_userOn_and_vps_not_ready)
{
    auto expectedState{BootdStateId::RequestDisplayStartupAnimationViaSurfaceflinger};
    EXPECT_CALL(mMockAnimationController, getNextDisplayState(_)).WillOnce(Return(expectedState));
    mBootdFsmContext.setUserStatusOn(true);
    EXPECT_CALL(mMockIBootdStateMachine, setState(expectedState)).Times(1);
    mWaitEarlyServicesTerminated.earlyServicesFinished();
}

TEST_F(
    WaitEarlyServicesTerminatedTest,
    must_switch_to_ShowBlackScreenViaSurfaceflinger_state_in_earlyServicesFinished_method_if_userOff)
{
    mBootdFsmContext.setUserStatusOn(false);
    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::ShowBlackScreenViaSurfaceflinger))
        .Times(1);
    mWaitEarlyServicesTerminated.earlyServicesFinished();
}

TEST_F(WaitEarlyServicesTerminatedTest,
       must_send_earlyStartComplete_in_earlyServicesFinished_method)
{
    EXPECT_CALL(mMockIEarlyStartCompleteSender, sendEarlyStartComplete()).Times(1);
    mWaitEarlyServicesTerminated.earlyServicesFinished();
}

TEST_F(WaitEarlyServicesTerminatedTest,
       must_switch_to_WaitShiftPositionNormal_if_earlyCameraStatus_changed_to_On)
{
    mBootdFsmContext.setEarlyCameraOn(true);
    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::WaitShiftPositionNormal)).Times(1);
    mWaitEarlyServicesTerminated.earlyCameraStatusChanged();
}

TEST_F(WaitEarlyServicesTerminatedTest,
       must_stop_earlyMainEaitingTimer_if_earlyCameraStatus_changed_to_On)
{
    mBootdFsmContext.setEarlyCameraOn(true);
    EXPECT_CALL(mMockEarlyMainWaitingTimer, stop()).Times(1);
    mWaitEarlyServicesTerminated.earlyCameraStatusChanged();
}

TEST_F(WaitEarlyServicesTerminatedTest, must_not_switch_state_if_earlyCameraStatus_changed_to_Off)
{
    mBootdFsmContext.setEarlyCameraOn(false);
    EXPECT_CALL(mMockIBootdStateMachine, setState(_)).Times(0);
    mWaitEarlyServicesTerminated.earlyCameraStatusChanged();
}

TEST_F(WaitEarlyServicesTerminatedTest, must_not_stop_timer_if_earlyCameraStatus_changed_to_Off)
{
    mBootdFsmContext.setEarlyCameraOn(false);
    EXPECT_CALL(mMockEarlyMainWaitingTimer, stop()).Times(0);
    mWaitEarlyServicesTerminated.earlyCameraStatusChanged();
}

TEST_F(WaitEarlyServicesTerminatedTest, must_call_enableDisplaying_in_onExit_method)
{
    EXPECT_CALL(mMockIHwComposerSwitcher, enableDisplaying()).Times(1);
    mWaitEarlyServicesTerminated.onExit();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
