/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitEarlyShiftPositionNormal.h"

#include "BootdFsmContext.h"
#include "MockIBootdStateMachine.h"
#include "MockIEarlyHmiNotificationSender.h"
#include "MockIEarlyServicesNotificationSender.h"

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

class WaitEarlyShiftPositionNormalTest : public Test {
protected:
    WaitEarlyShiftPositionNormalTest()
        : mWaitEarlyShiftPositionNormal{mBootdStateMachineMock, mEarlyHmiNotificationMock,
                                        mEarlyServicesNotificationSenderMock}
    {
        ON_CALL(mBootdStateMachineMock, context()).WillByDefault(ReturnRef(mContext));
    }

    BootdFsmContext mContext;
    NiceMock<MockIBootdStateMachine> mBootdStateMachineMock;
    NiceMock<MockIEarlyHmiNotificationSender> mEarlyHmiNotificationMock;
    NiceMock<MockIEarlyServicesNotificationSender> mEarlyServicesNotificationSenderMock;

    WaitEarlyShiftPositionNormal mWaitEarlyShiftPositionNormal;
};

TEST_F(WaitEarlyShiftPositionNormalTest, the_state_must_return_its_name)
{
    const char expectedName[] = "WaitEarlyShiftPositionNormal";
    EXPECT_THAT(mWaitEarlyShiftPositionNormal.getName(), StrEq(expectedName));
}

TEST_F(WaitEarlyShiftPositionNormalTest, must_send_bootDaemonReady_in_onEnter_method_if_cameraReady)
{
    mContext.setCameraReady();
    EXPECT_CALL(mEarlyServicesNotificationSenderMock, bootDaemonReady()).Times(1);
    mWaitEarlyShiftPositionNormal.onEnter();
}

TEST_F(WaitEarlyShiftPositionNormalTest,
       must_not_send_bootDaemonReady_in_onEnter_method_if_camera_is_not_ready)
{
    EXPECT_CALL(mEarlyServicesNotificationSenderMock, bootDaemonReady()).Times(0);
    mWaitEarlyShiftPositionNormal.onEnter();
}

TEST_F(WaitEarlyShiftPositionNormalTest, must_send_bootDaemonReady_in_cameraReady_method)
{
    EXPECT_CALL(mEarlyServicesNotificationSenderMock, bootDaemonReady()).Times(1);
    mWaitEarlyShiftPositionNormal.cameraReady();
}

TEST_F(WaitEarlyShiftPositionNormalTest,
       must_switch_to_WaitCameraReadyOnEarlyRvc_if_earlyCameraState_changed_to_Off)
{
    mContext.setEarlyCameraOn(false);

    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::WaitCameraReadyOnEarlyRvc)).Times(1);

    mWaitEarlyShiftPositionNormal.earlyCameraStatusChanged();
}

TEST_F(WaitEarlyShiftPositionNormalTest, must_not_switch_state_if_earlyCameraStatus_changed_to_On)
{
    mContext.setEarlyCameraOn(true);
    EXPECT_CALL(mBootdStateMachineMock, setState(_)).Times(0);
    mWaitEarlyShiftPositionNormal.earlyCameraStatusChanged();
}

TEST_F(WaitEarlyShiftPositionNormalTest, must_send_hideTouchScreen_in_onExit_method)
{
    EXPECT_CALL(mEarlyHmiNotificationMock, hideTouchScreen()).Times(1);
    mWaitEarlyShiftPositionNormal.onExit();
}

TEST_F(WaitEarlyShiftPositionNormalTest,
       must_switch_to_WaitEarlyServicesTerminationOnEarlyRvc_in_earlyServicesFinished_method)
{
    EXPECT_CALL(mBootdStateMachineMock,
                setState(BootdStateId::WaitEarlyServicesTerminationOnEarlyRvc))
        .Times(1);
    mWaitEarlyShiftPositionNormal.earlyServicesFinished();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
