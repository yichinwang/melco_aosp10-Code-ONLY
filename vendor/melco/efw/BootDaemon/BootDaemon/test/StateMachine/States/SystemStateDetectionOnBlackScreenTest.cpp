/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SystemStateDetectionOnBlackScreen.h"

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

class SystemStateDetectionOnBlackScreenTest : public Test {
protected:
    SystemStateDetectionOnBlackScreenTest()
        : mSystemStateDetectionOnBlackScreen{
              mBootdStateMachineMock, mSwitchOnStatusRequestSenderMock, mAnimationControlerMock}
    {
        ON_CALL(mBootdStateMachineMock, context()).WillByDefault(ReturnRef(mContext));
    }

    BootdFsmContext mContext;
    NiceMock<MockIBootdStateMachine> mBootdStateMachineMock;
    NiceMock<MockISwitchOnStatusRequestSender> mSwitchOnStatusRequestSenderMock;
    NiceMock<MockIAnimationController> mAnimationControlerMock;

    SystemStateDetectionOnBlackScreen mSystemStateDetectionOnBlackScreen;
};

TEST_F(SystemStateDetectionOnBlackScreenTest, the_state_must_return_its_name)
{
    const char expectedName[] = "SystemStateDetectionOnBlackScreen";
    EXPECT_THAT(mSystemStateDetectionOnBlackScreen.getName(), StrEq(expectedName));
}

TEST_F(SystemStateDetectionOnBlackScreenTest,
       must_send_SwitchOnStatusRequest_in_onEnter_method_if_vps_is_not_ready)
{
    EXPECT_CALL(mSwitchOnStatusRequestSenderMock, sendSwitchOnStatusRequest()).Times(1);
    mSystemStateDetectionOnBlackScreen.onEnter();
}

TEST_F(SystemStateDetectionOnBlackScreenTest,
       must_switch_to_correct_state_in_onEnter_method_if_vpsReady)
{
    mContext.setVpsReady();
    auto randomExpectedState{BootdStateId::RequestDisplayStartupAnimationViaSurfaceflinger};
    EXPECT_CALL(mAnimationControlerMock, getNextDisplayState(_))
        .WillOnce(Return(randomExpectedState));
    EXPECT_CALL(mBootdStateMachineMock, setState(randomExpectedState)).Times(1);
    mSystemStateDetectionOnBlackScreen.onEnter();
}

TEST_F(SystemStateDetectionOnBlackScreenTest,
       must_not_switch_state_in_onEnter_method_if_vps_is_not_ready)
{
    EXPECT_CALL(mBootdStateMachineMock, setState(_)).Times(0);
    mSystemStateDetectionOnBlackScreen.onEnter();
}

TEST_F(SystemStateDetectionOnBlackScreenTest, must_switch_to_correct_state_in_vpsReady_method)
{
    auto randomExpectedState{BootdStateId::RequestDisplayStartupAnimationViaSurfaceflinger};
    EXPECT_CALL(mAnimationControlerMock, getNextDisplayState(_))
        .WillOnce(Return(randomExpectedState));
    EXPECT_CALL(mBootdStateMachineMock, setState(randomExpectedState)).Times(1);
    mSystemStateDetectionOnBlackScreen.vpsReady();
}

TEST_F(SystemStateDetectionOnBlackScreenTest,
       must_switch_to_correct_state_in_switchOnStatusChanged_method)
{
    auto randomExpectedState{BootdStateId::RequestDisplayStartupAnimationViaSurfaceflinger};
    EXPECT_CALL(mAnimationControlerMock, getNextDisplayState(_))
        .WillOnce(Return(randomExpectedState));
    EXPECT_CALL(mBootdStateMachineMock, setState(randomExpectedState)).Times(1);
    mSystemStateDetectionOnBlackScreen.switchOnStatusChanged();
}

TEST_F(SystemStateDetectionOnBlackScreenTest, must_switch_to_ShutdownAnimationRequested)
{
    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::ShutdownAnimationRequested));

    mSystemStateDetectionOnBlackScreen.shutdownAnimationRequest();
}

TEST_F(SystemStateDetectionOnBlackScreenTest,
       must_set_blackScreenBranch_value_to_false_in_onEnter_method_if_vpsReady)
{
    mContext.setVpsReady();

    mSystemStateDetectionOnBlackScreen.onEnter();

    ASSERT_FALSE(mContext.isBlackScreenOrShutdownAnim());
}

TEST_F(SystemStateDetectionOnBlackScreenTest,
       must_set_blackScreenBranch_value_to_false_in_switchOnStatus_method)
{
    mSystemStateDetectionOnBlackScreen.switchOnStatusChanged();

    ASSERT_FALSE(mContext.isBlackScreenOrShutdownAnim());
}

TEST_F(SystemStateDetectionOnBlackScreenTest,
       must_set_blackScreenBranch_value_to_false_in_vpsReady_method)
{
    mSystemStateDetectionOnBlackScreen.vpsReady();

    ASSERT_FALSE(mContext.isBlackScreenOrShutdownAnim());
}

TEST_F(SystemStateDetectionOnBlackScreenTest,
       must_switch_to_ShowTransparentScreenOnSystemStateDetectionBs_in_rvcDisplayCompleted)
{
    EXPECT_CALL(mBootdStateMachineMock,
                setState(BootdStateId::ShowTransparentScreenOnSystemStateDetectionBs));

    mSystemStateDetectionOnBlackScreen.rvcDisplayCompleted();
}

TEST_F(SystemStateDetectionOnBlackScreenTest,
       must_switch_state_to_showBlackScreen_if_userStartus_changed_to_off)
{
    mContext.setUserStatusOn(false);

    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::ShowBlackScreenViaSurfaceflinger));

    mSystemStateDetectionOnBlackScreen.userStatusChanged();
}

TEST_F(SystemStateDetectionOnBlackScreenTest, must_not_switch_state_if_userStatus_changed_to_on)
{
    mContext.setUserStatusOn(true);

    EXPECT_CALL(mBootdStateMachineMock, setState(_)).Times(0);

    mSystemStateDetectionOnBlackScreen.userStatusChanged();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
