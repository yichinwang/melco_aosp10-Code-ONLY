/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitVpsReadyOnIdle.h"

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

class WaitVpsReadyOnIdleTest : public Test {
protected:
    WaitVpsReadyOnIdleTest()
        : mWaitVpsReadyOnIdle{mBootdStateMachineMock, mSwitchOnStatusRequestSenderMock}
    {
        ON_CALL(mBootdStateMachineMock, context()).WillByDefault(ReturnRef(mContext));
    }

    BootdFsmContext mContext;
    NiceMock<MockIBootdStateMachine> mBootdStateMachineMock;
    NiceMock<MockISwitchOnStatusRequestSender> mSwitchOnStatusRequestSenderMock;

    WaitVpsReadyOnIdle mWaitVpsReadyOnIdle;
};

TEST_F(WaitVpsReadyOnIdleTest, the_state_must_return_its_name)
{
    char expectedStateName[] = "WaitVpsReadyOnIdle";
    EXPECT_THAT(mWaitVpsReadyOnIdle.getName(), StrEq(expectedStateName));
}

TEST_F(WaitVpsReadyOnIdleTest,
       must_call_sendSwitchOnStatusRequest_if_vps_is_not_ready_for_context_in_onEnter_method)
{
    EXPECT_FALSE(mContext.isVpsReady());
    EXPECT_CALL(mSwitchOnStatusRequestSenderMock, sendSwitchOnStatusRequest()).Times(1);
    mWaitVpsReadyOnIdle.onEnter();
}

TEST_F(WaitVpsReadyOnIdleTest,
       must_switch_to_FinishEarlyHmi_in_onEnter_method_if_vpsReady_and_switchOn_false)
{
    mContext.setVpsReady();
    mContext.setSwitchOnStatus(false);
    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::FinishEarlyHmi)).Times(1);
    mWaitVpsReadyOnIdle.onEnter();
}

TEST_F(WaitVpsReadyOnIdleTest,
       must_switch_to_ShowDiViaSurfaceflinger_in_onEnter_method_if_vpsReady_and_switchOn_true)
{
    mContext.setVpsReady();
    mContext.setSwitchOnStatus(true);
    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::ShowDiViaSurfaceflinger)).Times(1);
    mWaitVpsReadyOnIdle.onEnter();
}

TEST_F(WaitVpsReadyOnIdleTest,
       must_switch_to_ShowDiViaSurfaceflinger_in_vpsReady_method_if_switchOn_true)
{
    mContext.setSwitchOnStatus(true);
    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::ShowDiViaSurfaceflinger)).Times(1);
    mWaitVpsReadyOnIdle.vpsReady();
}

TEST_F(WaitVpsReadyOnIdleTest,
       must_switch_to_FinishEarlyHmi_in_vpsReady_method_if_switchOnStatus_false)
{
    mContext.setSwitchOnStatus(false);
    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::FinishEarlyHmi)).Times(1);
    mWaitVpsReadyOnIdle.vpsReady();
}

TEST_F(WaitVpsReadyOnIdleTest,
       must_switch_to_ShutdownAnimationRequested_in_shutdownAnimationRequest_method)
{
    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::ShutdownAnimationRequested))
        .Times(1);
    mWaitVpsReadyOnIdle.shutdownAnimationRequest();
}

TEST_F(WaitVpsReadyOnIdleTest,
       must_switch_to_ShowTransparentScreenOnIdle_in_rvcDisplayCompleted_method)
{
    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::ShowTransparentScreenOnIdle))
        .Times(1);
    mWaitVpsReadyOnIdle.rvcDisplayCompleted();
}

TEST_F(WaitVpsReadyOnIdleTest,
       must_switch_to_ShowBlackScreenViaSurfaceflinger_if_userStatus_changed_to_Off)
{
    mContext.setUserStatusOn(false);
    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::ShowBlackScreenViaSurfaceflinger))
        .Times(1);
    mWaitVpsReadyOnIdle.userStatusChanged();
}

TEST_F(WaitVpsReadyOnIdleTest, must_not_switch_state_if_userStatus_changed_to_On)
{
    mContext.setUserStatusOn(true);
    EXPECT_CALL(mBootdStateMachineMock, setState(_)).Times(0);
    mWaitVpsReadyOnIdle.userStatusChanged();
}

TEST_F(
    WaitVpsReadyOnIdleTest,
    must_switch_to_FinishEarlyHmi_if_swithOnStatus_false_and_vpsReady_in_switchOnStatusChanged_method)
{
    mContext.setSwitchOnStatus(false);
    mContext.setVpsReady();
    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::FinishEarlyHmi)).Times(1);
    mWaitVpsReadyOnIdle.switchOnStatusChanged();
}

TEST_F(WaitVpsReadyOnIdleTest,
       must_switch_to_ShowDiViaSurfaceflinger_if_swithOnStatus_true_in_switchOnStatusChanged_method)
{
    mContext.setSwitchOnStatus(true);
    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::ShowDiViaSurfaceflinger)).Times(1);
    mWaitVpsReadyOnIdle.switchOnStatusChanged();
}

TEST_F(
    WaitVpsReadyOnIdleTest,
    must_not_switch_state_if_swithOnStatus_false_in_switchOnStatusChanged_method_and_vps_is_not_ready)
{
    mContext.setSwitchOnStatus(false);
    EXPECT_CALL(mBootdStateMachineMock, setState(_)).Times(0);
    mWaitVpsReadyOnIdle.switchOnStatusChanged();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
