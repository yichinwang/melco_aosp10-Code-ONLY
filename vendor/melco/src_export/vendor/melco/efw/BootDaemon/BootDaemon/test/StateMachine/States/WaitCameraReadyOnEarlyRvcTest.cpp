/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitCameraReadyOnEarlyRvc.h"

#include "BootdFsmContext.h"
#include "MockIBootdStateMachine.h"
#include "MockIEarlyServicesNotificationSender.h"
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

class WaitCameraReadyOnEarlyRvcTest : public Test {
protected:
    WaitCameraReadyOnEarlyRvcTest()
        : mWaitCameraReadyOnEarlyRvc{mBootdStateMachineMock, mEarlyServicesNotificationSenderMock,
                                     mEarlyMainWaitingTimerMock}
    {
        ON_CALL(mBootdStateMachineMock, context()).WillByDefault(ReturnRef(mContext));
    }

    BootdFsmContext mContext;
    NiceMock<MockIBootdStateMachine> mBootdStateMachineMock;
    NiceMock<MockIEarlyServicesNotificationSender> mEarlyServicesNotificationSenderMock;
    NiceMock<MockITimer> mEarlyMainWaitingTimerMock;

    WaitCameraReadyOnEarlyRvc mWaitCameraReadyOnEarlyRvc;
};

TEST_F(WaitCameraReadyOnEarlyRvcTest, the_state_must_return_its_name)
{
    const char expectedStateName[] = "WaitCameraReadyOnEarlyRvc";
    EXPECT_THAT(mWaitCameraReadyOnEarlyRvc.getName(), StrEq(expectedStateName));
}

TEST_F(WaitCameraReadyOnEarlyRvcTest, must_send_bootDaemonReady_in_onEnter_method_if_cameraReady)
{
    mContext.setCameraReady();

    EXPECT_CALL(mEarlyServicesNotificationSenderMock, bootDaemonReady()).Times(1);

    mWaitCameraReadyOnEarlyRvc.onEnter();
}

TEST_F(WaitCameraReadyOnEarlyRvcTest,
       must_switch_to_WaitEarlyServicesTerminationOnEarlyRvc_in_onEnter_method_if_cameraReady)
{
    mContext.setCameraReady();

    EXPECT_CALL(mBootdStateMachineMock,
                setState(BootdStateId::WaitEarlyServicesTerminationOnEarlyRvc))
        .Times(1);

    mWaitCameraReadyOnEarlyRvc.onEnter();
}

TEST_F(WaitCameraReadyOnEarlyRvcTest,
       must_start_earlyMainWaitingTimer_in_onEnter_method_if_cameraReady)
{
    mContext.setCameraReady();

    EXPECT_CALL(mEarlyMainWaitingTimerMock, start()).Times(1);

    mWaitCameraReadyOnEarlyRvc.onEnter();
}

TEST_F(WaitCameraReadyOnEarlyRvcTest,
       must_not_send_bootDaemonReady_in_onEnter_method_if_camera_is_not_ready)
{
    EXPECT_CALL(mEarlyServicesNotificationSenderMock, bootDaemonReady()).Times(0);

    mWaitCameraReadyOnEarlyRvc.onEnter();
}

TEST_F(WaitCameraReadyOnEarlyRvcTest,
       must_not_switch_state_in_onEnter_method_if_Camera_is_not_ready)
{
    EXPECT_CALL(mBootdStateMachineMock, setState(_)).Times(0);

    mWaitCameraReadyOnEarlyRvc.onEnter();
}

TEST_F(WaitCameraReadyOnEarlyRvcTest, must_not_start_timer_in_onEnter_method_if_camera_not_ready)
{
    EXPECT_CALL(mEarlyMainWaitingTimerMock, start()).Times(0);

    mWaitCameraReadyOnEarlyRvc.onEnter();
}

TEST_F(WaitCameraReadyOnEarlyRvcTest, must_call_bootDaemonReady_in_cameraReady_method)
{
    EXPECT_CALL(mEarlyServicesNotificationSenderMock, bootDaemonReady()).Times(1);

    mWaitCameraReadyOnEarlyRvc.cameraReady();
}

TEST_F(WaitCameraReadyOnEarlyRvcTest,
       must_switch_to_WaitEarlyServicesTerminationOnEarlyRvc_in_cameraReady_method)
{
    EXPECT_CALL(mBootdStateMachineMock,
                setState(BootdStateId::WaitEarlyServicesTerminationOnEarlyRvc))
        .Times(1);

    mWaitCameraReadyOnEarlyRvc.cameraReady();
}

TEST_F(WaitCameraReadyOnEarlyRvcTest, must_start_earlyMainWaitingTimer_in_cameraReady_method)
{
    EXPECT_CALL(mEarlyMainWaitingTimerMock, start()).Times(1);

    mWaitCameraReadyOnEarlyRvc.cameraReady();
}

TEST_F(
    WaitCameraReadyOnEarlyRvcTest,
    must_switch_to_WaitEarlyShiftPositionNormal_in_earlyCameraStatusChanged_method_if_EarlyCamera_On)
{
    mContext.setEarlyCameraOn(true);

    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::WaitEarlyShiftPositionNormal))
        .Times(1);

    mWaitCameraReadyOnEarlyRvc.earlyCameraStatusChanged();
}

TEST_F(WaitCameraReadyOnEarlyRvcTest,
       must_stop_earlyMainWaiting_timer_if_earlyCameraStatus_changed_to_On)
{
    mContext.setEarlyCameraOn(true);

    EXPECT_CALL(mEarlyMainWaitingTimerMock, stop()).Times(1);

    mWaitCameraReadyOnEarlyRvc.earlyCameraStatusChanged();
}

TEST_F(WaitCameraReadyOnEarlyRvcTest,
       must_not_switch_state_in_earlyCameraStatusChanged_method_if_Camera_is_not_ready)
{
    mContext.setEarlyCameraOn(false);

    EXPECT_CALL(mBootdStateMachineMock, setState(_)).Times(0);

    mWaitCameraReadyOnEarlyRvc.earlyCameraStatusChanged();
}

TEST_F(WaitCameraReadyOnEarlyRvcTest, must_not_stop_timer_if_earlyCameraStatus_changed_to_Off)
{
    mContext.setEarlyCameraOn(false);

    EXPECT_CALL(mEarlyMainWaitingTimerMock, stop()).Times(0);

    mWaitCameraReadyOnEarlyRvc.earlyCameraStatusChanged();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
