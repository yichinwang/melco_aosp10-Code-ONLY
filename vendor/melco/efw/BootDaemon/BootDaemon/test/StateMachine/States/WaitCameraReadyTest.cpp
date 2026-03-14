/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitCameraReady.h"

#include "MockIBootdStateMachine.h"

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

class WaitCameraReadyTest : public Test {
protected:
    WaitCameraReadyTest()
        : mWaitCameraReady{mBootdStateMachineMock}
    {
        ON_CALL(mBootdStateMachineMock, context()).WillByDefault(ReturnRef(mContext));
    }

    BootdFsmContext mContext;
    NiceMock<MockIBootdStateMachine> mBootdStateMachineMock;

    WaitCameraReady mWaitCameraReady;
};

TEST_F(WaitCameraReadyTest, the_state_must_return_its_name)
{
    const char expectedStateName[] = "WaitCameraReady";
    EXPECT_THAT(mWaitCameraReady.getName(), StrEq(expectedStateName));
}

TEST_F(WaitCameraReadyTest,
       must_switch_to_SystemStateDetectionOnCameraReady_in_onEnter_method_if_cameraReady_and_userOn)
{
    mContext.setCameraReady();
    mContext.setUserStatusOn(true);

    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::SystemStateDetectionOnCameraReady))
        .Times(1);

    mWaitCameraReady.onEnter();
}

TEST_F(WaitCameraReadyTest,
       must_switch_to_WaitEarlyServicesTerminated_in_onEnter_if_CameraReady_and_userOff)
{
    mContext.setCameraReady();
    mContext.setUserStatusOn(false);

    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::WaitEarlyServicesTerminated))
        .Times(1);

    mWaitCameraReady.onEnter();
}

TEST_F(WaitCameraReadyTest, must_not_switch_state_in_onEnter_method_if_Camera_is_not_ready)
{
    EXPECT_CALL(mBootdStateMachineMock, setState(_)).Times(0);

    mWaitCameraReady.onEnter();
}

TEST_F(
    WaitCameraReadyTest,
    must_switch_to_SystemStateDetectionOnCameraReady_in_cameraReady_method_if_cameraReady_and_userOn)
{
    mContext.setCameraReady();
    mContext.setUserStatusOn(true);

    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::SystemStateDetectionOnCameraReady))
        .Times(1);

    mWaitCameraReady.onEnter();
}

TEST_F(WaitCameraReadyTest,
       must_switch_to_WaitEarlyServicesTerminated_in_cameraReady_if_CameraReady_and_userOff)
{
    mContext.setCameraReady();
    mContext.setUserStatusOn(false);

    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::WaitEarlyServicesTerminated))
        .Times(1);

    mWaitCameraReady.onEnter();
}

TEST_F(WaitCameraReadyTest,
       must_switch_to_WaitShiftPositionNormal_in_earlyCameraStatusChanged_if_earlyCameraOn)
{
    mContext.setEarlyCameraOn(true);

    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::WaitShiftPositionNormal)).Times(1);

    mWaitCameraReady.earlyCameraStatusChanged();
}

TEST_F(WaitCameraReadyTest, must_not_switch_state_in_earlyCameraStatusChanged_if_earlyCameraOff)
{
    mContext.setEarlyCameraOn(false);

    EXPECT_CALL(mBootdStateMachineMock, setState(_)).Times(0);

    mWaitCameraReady.earlyCameraStatusChanged();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
