/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitEarlyServicesTerminationOnEarlyRvc.h"

#include "BootdFsmContext.h"
#include "MockIBootdStateMachine.h"
#include "MockICameraDaemonNotificationSender.h"
#include "MockIEarlyStartCompleteSender.h"
#include "MockIHwComposerSwitcher.h"
#include "MockITimer.h"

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

class WaitEarlyServicesTerminationOnEarlyRvcTest : public Test {
protected:
    WaitEarlyServicesTerminationOnEarlyRvcTest()
        : mWaitEarlyServicesTerminationOnEarlyRvc{
              mBootdStateMachineMock, mCameraDaemonNotificaitonSenderMock,
              mEarlyStartCompleteSenderMock, mEarlyMainWaitingTimerMock, mMockIHwComposerSwitcher}
    {
        ON_CALL(mBootdStateMachineMock, context()).WillByDefault(ReturnRef(mContext));
    }

    BootdFsmContext mContext;
    NiceMock<MockIBootdStateMachine> mBootdStateMachineMock;
    NiceMock<MockICameraDaemonNotificationSender> mCameraDaemonNotificaitonSenderMock;
    NiceMock<MockIEarlyStartCompleteSender> mEarlyStartCompleteSenderMock;
    NiceMock<MockITimer> mEarlyMainWaitingTimerMock;
    NiceMock<MockIHwComposerSwitcher> mMockIHwComposerSwitcher;

    WaitEarlyServicesTerminationOnEarlyRvc mWaitEarlyServicesTerminationOnEarlyRvc;
};

TEST_F(WaitEarlyServicesTerminationOnEarlyRvcTest, the_state_must_return_its_name)
{
    const char expectedName[] = "WaitEarlyServicesTerminationOnEarlyRvc";
    EXPECT_THAT(mWaitEarlyServicesTerminationOnEarlyRvc.getName(), StrEq(expectedName));
}

TEST_F(WaitEarlyServicesTerminationOnEarlyRvcTest,
       must_switch_to_SystemStateDetectionOnEarlyRvc_in_onEnter_method_if_EarlyServicesFinished)
{
    mContext.setEarlyServicesFinished();
    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::SystemStateDetectionOnEarlyRvc))
        .Times(1);
    mWaitEarlyServicesTerminationOnEarlyRvc.onEnter();
}

TEST_F(WaitEarlyServicesTerminationOnEarlyRvcTest,
       must_call_switchCameraRole_in_onEnter_method_if_EarlyServicesFinished)
{
    mContext.setEarlyServicesFinished();
    EXPECT_CALL(mCameraDaemonNotificaitonSenderMock, switchCameraRole()).Times(1);
    mWaitEarlyServicesTerminationOnEarlyRvc.onEnter();
}

TEST_F(WaitEarlyServicesTerminationOnEarlyRvcTest, must_send_EarlyStartComplete_in_onEnter_method)
{
    mContext.setEarlyServicesFinished();
    EXPECT_CALL(mEarlyStartCompleteSenderMock, sendEarlyStartComplete()).Times(1);
    mWaitEarlyServicesTerminationOnEarlyRvc.onEnter();
}

TEST_F(WaitEarlyServicesTerminationOnEarlyRvcTest,
       must_do_nothing_in_onEnter_method_if_earlyServices_not_finished)
{
    EXPECT_CALL(mBootdStateMachineMock, setState(_)).Times(0);
    EXPECT_CALL(mCameraDaemonNotificaitonSenderMock, switchCameraRole()).Times(0);
    EXPECT_CALL(mEarlyStartCompleteSenderMock, sendEarlyStartComplete()).Times(0);

    mWaitEarlyServicesTerminationOnEarlyRvc.onEnter();
}

TEST_F(WaitEarlyServicesTerminationOnEarlyRvcTest,
       must_switch_to_SystemStateDetectionOnEarlyRvc_in_earlyServicesFinished_method)
{
    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::SystemStateDetectionOnEarlyRvc))
        .Times(1);
    mWaitEarlyServicesTerminationOnEarlyRvc.earlyServicesFinished();
}

TEST_F(WaitEarlyServicesTerminationOnEarlyRvcTest,
       must_call_switchCameraRole_in_earlyServicesFinished_method)
{
    EXPECT_CALL(mCameraDaemonNotificaitonSenderMock, switchCameraRole()).Times(1);
    mWaitEarlyServicesTerminationOnEarlyRvc.earlyServicesFinished();
}

TEST_F(WaitEarlyServicesTerminationOnEarlyRvcTest,
       must_send_earlyStartComplete_in_earlyServicesFinished_method)
{
    EXPECT_CALL(mEarlyStartCompleteSenderMock, sendEarlyStartComplete()).Times(1);
    mWaitEarlyServicesTerminationOnEarlyRvc.earlyServicesFinished();
}

TEST_F(WaitEarlyServicesTerminationOnEarlyRvcTest,
       must_switch_to_WaitEarlyShiftPositionNormal_if_earlyCamera_status_changed_to_On)
{
    mContext.setEarlyCameraOn(true);
    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::WaitEarlyShiftPositionNormal))
        .Times(1);
    mWaitEarlyServicesTerminationOnEarlyRvc.earlyCameraStatusChanged();
}

TEST_F(WaitEarlyServicesTerminationOnEarlyRvcTest,
       must_start_earlyMainWaitingTimer_if_earlyCamera_status_changed_to_On)
{
    mContext.setEarlyCameraOn(true);
    EXPECT_CALL(mEarlyMainWaitingTimerMock, stop()).Times(1);
    mWaitEarlyServicesTerminationOnEarlyRvc.earlyCameraStatusChanged();
}

TEST_F(WaitEarlyServicesTerminationOnEarlyRvcTest,
       must_not_switch_state_if_earlyCamera_status_changed_to_Off)
{
    mContext.setEarlyCameraOn(false);
    EXPECT_CALL(mBootdStateMachineMock, setState(_)).Times(0);
    mWaitEarlyServicesTerminationOnEarlyRvc.earlyCameraStatusChanged();
}

TEST_F(WaitEarlyServicesTerminationOnEarlyRvcTest,
       must_not_stop_timer_if_earlyCamera_status_changed_to_Off)
{
    mContext.setEarlyCameraOn(false);
    EXPECT_CALL(mEarlyMainWaitingTimerMock, stop()).Times(0);
    mWaitEarlyServicesTerminationOnEarlyRvc.earlyCameraStatusChanged();
}

TEST_F(WaitEarlyServicesTerminationOnEarlyRvcTest, must_call_enableDisplaying_in_onExit_method)
{
    EXPECT_CALL(mMockIHwComposerSwitcher, enableDisplaying()).Times(1);
    mWaitEarlyServicesTerminationOnEarlyRvc.onExit();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
