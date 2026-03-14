/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitStartupAnimationComplete.h"

#include "BootdFsmContext.h"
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

class WaitStartupAnimationCompleteTest : public Test {
protected:
    WaitStartupAnimationCompleteTest()
        : mWaitStartupAnimationComplete{mBootdStateMachineMock}
    {
        ON_CALL(mBootdStateMachineMock, context()).WillByDefault(ReturnRef(mContext));
    }

    BootdFsmContext mContext;
    NiceMock<MockIBootdStateMachine> mBootdStateMachineMock;

    WaitStartupAnimationComplete mWaitStartupAnimationComplete;
};

TEST_F(WaitStartupAnimationCompleteTest, the_state_must_retun_its_name)
{
    char expectedStateName[] = "WaitStartupAnimationComplete";
    EXPECT_THAT(mWaitStartupAnimationComplete.getName(), StrEq(expectedStateName));
}

TEST_F(WaitStartupAnimationCompleteTest,
       must_switch_to_ShowDiViaSurfaceflinger_in_onEnter_if_startupAnim_displayed_and_switchOnTrue)
{
    mContext.setStartupAnimationDisplayed(true);
    mContext.setSwitchOnStatus(true);
    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::ShowDiViaSurfaceflinger)).Times(1);
    mWaitStartupAnimationComplete.onEnter();
}

TEST_F(WaitStartupAnimationCompleteTest,
       must_switch_to_WaitVpsReadyOnIdle_if_startupAnim_displayed_and_switchOn_false)
{
    mContext.setStartupAnimationDisplayed(true);
    mContext.setSwitchOnStatus(false);
    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::WaitVpsReadyOnIdle));
    mWaitStartupAnimationComplete.onEnter();
}

TEST_F(WaitStartupAnimationCompleteTest,
       must_not_switch_state_in_onEnter_if_startupAnimation_not_displayed)
{
    mContext.setStartupAnimationDisplayed(false);
    EXPECT_CALL(mBootdStateMachineMock, setState(_)).Times(0);
    mWaitStartupAnimationComplete.onEnter();
}

TEST_F(WaitStartupAnimationCompleteTest,
       must_switch_to_ShowTransparentScreenOnStart_in_rvcDisplayCompleted_method)
{
    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::ShowTransparentScreenOnStart))
        .Times(1);
    mWaitStartupAnimationComplete.rvcDisplayCompleted();
}

TEST_F(WaitStartupAnimationCompleteTest,
       must_switch_to_ShowBlackScreenViaSurfaceflinger_if_userStatus_changed_to_off)
{
    mContext.setUserStatusOn(false);
    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::ShowBlackScreenViaSurfaceflinger))
        .Times(1);
    mWaitStartupAnimationComplete.userStatusChanged();
}

TEST_F(WaitStartupAnimationCompleteTest, must_not_switch_state_if_userStatus_changed_to_On)
{
    mContext.setUserStatusOn(true);
    EXPECT_CALL(mBootdStateMachineMock, setState(_)).Times(0);
    mWaitStartupAnimationComplete.userStatusChanged();
}

TEST_F(WaitStartupAnimationCompleteTest,
       must_switch_to_ShowDiViaSurfaceflinger_in_splashscreenDisplayEnd_method_if_switchOn_true)
{
    mContext.setSwitchOnStatus(true);
    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::ShowDiViaSurfaceflinger)).Times(1);
    mWaitStartupAnimationComplete.splashscreenDisplayEnd();
}

TEST_F(WaitStartupAnimationCompleteTest,
       must_switch_to_WaitVpsReadyOnIdle_in_splashScreenDisplayEnd_if_switchOn_status_false)
{
    mContext.setSwitchOnStatus(false);
    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::WaitVpsReadyOnIdle));
    mWaitStartupAnimationComplete.splashscreenDisplayEnd();
}

TEST_F(WaitStartupAnimationCompleteTest,
       must_switch_to_ShutdownAnimationRequested_in_shutdownAnimationRequest)
{
    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::ShutdownAnimationRequested))
        .Times(1);
    mWaitStartupAnimationComplete.shutdownAnimationRequest();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
