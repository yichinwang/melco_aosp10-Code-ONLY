/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootdStateMachine.h"

#include "MockIBootdState.h"
#include "MockIBootdStateFactory.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::ByMove;
using ::testing::Eq;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::Sequence;
using ::testing::StrictMock;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

class BootdStateMachineTest : public ::testing::Test {
public:
    BootdStateMachineTest()
        : mBootdStateId1{BootdStateId::WaitEarlyHmiReady}
        , mBootdStateId2{BootdStateId::WaitSurfaceFlinger}
        , mBootdStateMachine{mMockIBootdStateFactory}
    {
        mMockIBootdState1 = std::make_unique<NiceMock<MockIBootdState>>();
        mMockIBootdState1Raw = mMockIBootdState1.get();
        mMockIBootdState2 = std::make_unique<StrictMock<MockIBootdState>>();
        mMockIBootdState2Raw = mMockIBootdState2.get();

        ON_CALL(mMockIBootdStateFactory, getState(mBootdStateId1, _))
            .WillByDefault(Return(ByMove(std::move(mMockIBootdState1))));
        ON_CALL(mMockIBootdStateFactory, getState(mBootdStateId2, _))
            .WillByDefault(Return(ByMove(std::move(mMockIBootdState2))));
    }
    ~BootdStateMachineTest() override;

    const BootdStateId mBootdStateId1;
    const BootdStateId mBootdStateId2;

    std::unique_ptr<NiceMock<MockIBootdState>> mMockIBootdState1;
    NiceMock<MockIBootdState>* mMockIBootdState1Raw;
    std::unique_ptr<StrictMock<MockIBootdState>> mMockIBootdState2;
    StrictMock<MockIBootdState>* mMockIBootdState2Raw;

    NiceMock<MockIBootdStateFactory> mMockIBootdStateFactory;

    BootdStateMachine mBootdStateMachine;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
BootdStateMachineTest::~BootdStateMachineTest() {}

TEST_F(BootdStateMachineTest, trigger_all_destructors)
{
    auto bootdStateMachine{std::make_unique<BootdStateMachine>(mMockIBootdStateFactory)};
}

TEST_F(BootdStateMachineTest, onExit_method_for_the_old_state_must_be_called_in_setState)
{
    mBootdStateMachine.setState(mBootdStateId1);
    EXPECT_CALL(*mMockIBootdState1Raw, onExit()).Times(1);
    EXPECT_CALL(*mMockIBootdState2Raw, getName()).Times(1);
    EXPECT_CALL(*mMockIBootdState2Raw, onEnter()).Times(1);
    mBootdStateMachine.setState(mBootdStateId2);
}

TEST_F(BootdStateMachineTest, onEnter_method_for_the_new_state_must_be_called_in_setState)
{
    EXPECT_CALL(*mMockIBootdState1Raw, onEnter()).Times(1);
    mBootdStateMachine.setState(mBootdStateId1);
}

TEST_F(BootdStateMachineTest,
       exit_old_state_must_be_called_before_calling_enter_for_the_new_state_in_setState)
{
    Sequence s1;
    mBootdStateMachine.setState(mBootdStateId1);
    EXPECT_CALL(*mMockIBootdState1Raw, onExit()).InSequence(s1);
    EXPECT_CALL(*mMockIBootdState2Raw, getName()).InSequence(s1);
    EXPECT_CALL(*mMockIBootdState2Raw, onEnter()).InSequence(s1);
    mBootdStateMachine.setState(mBootdStateId2);
}

TEST_F(BootdStateMachineTest, StateMachine_must_delegate_earlyHmiReady_call_to_the_state)
{
    mBootdStateMachine.setState(mBootdStateId1);
    EXPECT_CALL(*mMockIBootdState1Raw, earlyHmiReady()).Times(1);
    mBootdStateMachine.earlyHmiReady();
}

TEST_F(BootdStateMachineTest, StateMachine_must_delegate_disclaimerIsReadyToEnd_call_to_the_state)
{
    mBootdStateMachine.setState(mBootdStateId1);
    EXPECT_CALL(*mMockIBootdState1Raw, disclaimerIsReadyToEnd()).Times(1);
    mBootdStateMachine.disclaimerIsReadyToEnd();
}

TEST_F(BootdStateMachineTest, StateMachine_must_delegate_splashscreenDisplayEnd_call_to_the_state)
{
    mBootdStateMachine.setState(mBootdStateId1);
    EXPECT_CALL(*mMockIBootdState1Raw, splashscreenDisplayEnd()).Times(1);
    mBootdStateMachine.splashscreenDisplayEnd();
    ASSERT_TRUE(mBootdStateMachine.context().isStartupAnimationDisplayed());
}

TEST_F(BootdStateMachineTest, StateMachine_must_set_splashScreenDisplayed_value_to_true)
{
    mBootdStateMachine.setState(mBootdStateId1);
    mBootdStateMachine.splashscreenDisplayEnd();
    EXPECT_THAT(mBootdStateMachine.context().isSplashDisplayed(), Eq(true));
}

TEST_F(BootdStateMachineTest, StateMachine_must_set_startupAnimDisplayed_value_to_true)
{
    mBootdStateMachine.setState(mBootdStateId1);
    mBootdStateMachine.splashscreenDisplayEnd();
    EXPECT_THAT(mBootdStateMachine.context().isStartupAnimationDisplayed(), Eq(true));
}

TEST_F(BootdStateMachineTest, StateMachine_must_delegate_shutdownScreenDisplayEnd_call_to_the_state)
{
    mBootdStateMachine.setState(mBootdStateId1);
    EXPECT_CALL(*mMockIBootdState1Raw, shutdownScreenDisplayEnd()).Times(1);
    mBootdStateMachine.shutdownScreenDisplayEnd();
}

TEST_F(BootdStateMachineTest, StateMachine_must_delegate_vpsReady_call_to_the_state)
{
    mBootdStateMachine.setState(mBootdStateId1);
    EXPECT_CALL(*mMockIBootdState1Raw, vpsReady()).Times(1);
    mBootdStateMachine.vpsReady();
}

TEST_F(BootdStateMachineTest, StateMachine_must_delegate_endEarlyHmi_call_to_the_state)
{
    mBootdStateMachine.setState(mBootdStateId1);
    EXPECT_CALL(*mMockIBootdState1Raw, endEarlyHmi()).Times(1);
    mBootdStateMachine.endEarlyHmi();
}

TEST_F(BootdStateMachineTest, StateMachine_must_set_EarlyHmiEndRequested_value_to_true)
{
    mBootdStateMachine.setState(mBootdStateId1);
    mBootdStateMachine.endEarlyHmi();
    EXPECT_THAT(mBootdStateMachine.context().isEarlyHmiEndRequested(), Eq(true));
}

TEST_F(BootdStateMachineTest,
       StateMachine_must_delegate_forcedCompletionEarlyServices_call_to_the_state)
{
    mBootdStateMachine.setState(mBootdStateId1);
    EXPECT_CALL(*mMockIBootdState1Raw, forcedCompletionEarlyServices()).Times(1);
    mBootdStateMachine.forcedCompletionEarlyServices();
}

TEST_F(BootdStateMachineTest, StateMachine_must_set_forcedCompletionRequested_value_to_true)
{
    mBootdStateMachine.setState(mBootdStateId1);
    mBootdStateMachine.forcedCompletionEarlyServices();
    EXPECT_THAT(mBootdStateMachine.context().isForcedCompletionRequested(), Eq(true));
}

TEST_F(BootdStateMachineTest, StateMachine_must_delegate_shutdownAnimationRequest_call_to_the_state)
{
    mBootdStateMachine.setState(mBootdStateId1);
    EXPECT_CALL(*mMockIBootdState1Raw, shutdownAnimationRequest()).Times(1);
    mBootdStateMachine.shutdownAnimationRequest();
}

TEST_F(BootdStateMachineTest,
       StateMachine_must_delegate_shutdownAnimationRequestCancel_call_to_the_state)
{
    mBootdStateMachine.setState(mBootdStateId1);
    EXPECT_CALL(*mMockIBootdState1Raw, shutdownAnimationRequestCancel()).Times(1);
    mBootdStateMachine.shutdownAnimationRequestCancel();
}

TEST_F(BootdStateMachineTest, StateMachine_must_delegate_switchOnStatusTrue_call_to_the_state)
{
    mBootdStateMachine.setState(mBootdStateId1);
    EXPECT_CALL(*mMockIBootdState1Raw, switchOnStatusChanged()).Times(1);
    mBootdStateMachine.switchOnStatusTrue();
}

TEST_F(BootdStateMachineTest,
       StateMachine_must_set_correct_switchOnStatus_to_context_on_SwitchOnStatusTrue_method)
{
    const bool expectedResult{true};

    mBootdStateMachine.setState(mBootdStateId1);
    mBootdStateMachine.switchOnStatusTrue();

    EXPECT_THAT(mBootdStateMachine.context().isSwitchOnStatusTrue(), Eq(expectedResult));
}

TEST_F(BootdStateMachineTest, StateMachine_must_delegate_switchOnStatusFalse_call_to_the_state)
{
    mBootdStateMachine.setState(mBootdStateId1);
    EXPECT_CALL(*mMockIBootdState1Raw, switchOnStatusChanged()).Times(1);
    mBootdStateMachine.switchOnStatusFalse();
}

TEST_F(BootdStateMachineTest,
       StateMachine_must_set_correct_switchOnStatus_to_context_on_SwitchOnStatusFalse_method)
{
    const bool expectedResult{false};

    mBootdStateMachine.setState(mBootdStateId1);
    mBootdStateMachine.switchOnStatusFalse();

    EXPECT_THAT(mBootdStateMachine.context().isSwitchOnStatusTrue(), Eq(expectedResult));
}

TEST_F(BootdStateMachineTest, StateMachine_must_delegate_userStatusOn_call_to_the_state)
{
    mBootdStateMachine.setState(mBootdStateId1);
    EXPECT_CALL(*mMockIBootdState1Raw, userStatusChanged()).Times(1);
    mBootdStateMachine.userStatusOn();
}

TEST_F(BootdStateMachineTest, StateMachine_must_delegate_userStatusOff_call_to_the_state)
{
    mBootdStateMachine.setState(mBootdStateId1);
    EXPECT_CALL(*mMockIBootdState1Raw, userStatusChanged()).Times(1);
    mBootdStateMachine.userStatusOff();
}

TEST_F(BootdStateMachineTest, StateMachine_must_delegate_earlyServicesFinished_call_to_the_state)
{
    mBootdStateMachine.setState(mBootdStateId1);
    EXPECT_CALL(*mMockIBootdState1Raw, earlyServicesFinished()).Times(1);
    mBootdStateMachine.earlyServicesFinished();
}

TEST_F(BootdStateMachineTest,
       StateMachine_must_set_EarlyServicesFinished_value_to_true_on_earlyServicesFinished)
{
    mBootdStateMachine.setState(mBootdStateId1);
    mBootdStateMachine.earlyServicesFinished();
    EXPECT_THAT(mBootdStateMachine.context().isEarlyServicesFinished(), Eq(true));
}

TEST_F(BootdStateMachineTest,
       StateMachine_must_delegate_earlyServicesFinishedStartupAndSplash_call_to_the_state)
{
    mBootdStateMachine.setState(mBootdStateId1);
    EXPECT_CALL(*mMockIBootdState1Raw, earlyServicesFinished()).Times(1);
    mBootdStateMachine.earlyServicesFinishedStartupAndSplash();
}

TEST_F(
    BootdStateMachineTest,
    StateMachine_must_set_EarlyServicesFinished_value_to_true_on_earlyServicesFinishedStartupAndSplash)
{
    mBootdStateMachine.setState(mBootdStateId1);
    mBootdStateMachine.earlyServicesFinishedStartupAndSplash();
    EXPECT_THAT(mBootdStateMachine.context().isEarlyServicesFinished(), Eq(true));
}

TEST_F(
    BootdStateMachineTest,
    StateMachine_must_set_StartupAnimationDisplayed_value_to_true_on_earlyServicesFinishedStartupAndSplash)
{
    mBootdStateMachine.setState(mBootdStateId1);
    mBootdStateMachine.earlyServicesFinishedStartupAndSplash();
    EXPECT_THAT(mBootdStateMachine.context().isStartupAnimationDisplayed(), Eq(true));
}

TEST_F(
    BootdStateMachineTest,
    StateMachine_must_set_setSplashDisplayed_value_to_true_on_earlyServicesFinishedStartupAndSplash)
{
    mBootdStateMachine.setState(mBootdStateId1);
    mBootdStateMachine.earlyServicesFinishedStartupAndSplash();
    EXPECT_THAT(mBootdStateMachine.context().isSplashDisplayed(), Eq(true));
}

TEST_F(BootdStateMachineTest,
       StateMachine_must_delegate_earlyServicesFinishedStartupAnimDisplayed_call_to_the_state)
{
    mBootdStateMachine.setState(mBootdStateId1);
    EXPECT_CALL(*mMockIBootdState1Raw, earlyServicesFinished()).Times(1);
    mBootdStateMachine.earlyServicesFinishedStartupAnimDisplayed();
}

TEST_F(
    BootdStateMachineTest,
    StateMachine_must_set_EarlyServicesFinished_value_to_true_in_earlyServicesFinishedStartupAnimDisplayed)
{
    mBootdStateMachine.setState(mBootdStateId1);
    mBootdStateMachine.earlyServicesFinishedStartupAnimDisplayed();
    EXPECT_THAT(mBootdStateMachine.context().isEarlyServicesFinished(), Eq(true));
}

TEST_F(
    BootdStateMachineTest,
    StateMachine_must_set_setStartupAnimationDisplayed_value_to_true_in_earlyServicesFinishedStartupAnimDisplayed)
{
    mBootdStateMachine.setState(mBootdStateId1);
    mBootdStateMachine.earlyServicesFinishedStartupAnimDisplayed();
    EXPECT_THAT(mBootdStateMachine.context().isStartupAnimationDisplayed(), Eq(true));
}

TEST_F(BootdStateMachineTest, StateMachine_must_delegate_surfaceflingerAvailable_call_to_the_state)
{
    mBootdStateMachine.setState(mBootdStateId1);
    EXPECT_CALL(*mMockIBootdState1Raw, surfaceflingerAvailable()).Times(1);
    mBootdStateMachine.surfaceflingerAvailable();
}

TEST_F(BootdStateMachineTest, Nothing_must_happen_during_cameraDaemonSubscribed_call)
{
    Sequence s1;
    EXPECT_CALL(mMockIBootdStateFactory, getState(mBootdStateId2, _)).Times(1).InSequence(s1);
    EXPECT_CALL(*mMockIBootdState2Raw, getName()).Times(1).InSequence(s1);
    EXPECT_CALL(*mMockIBootdState2Raw, onEnter()).Times(1).InSequence(s1);
    mBootdStateMachine.setState(mBootdStateId2);

    mBootdStateMachine.cameraDaemonSubscribed();
}

TEST_F(BootdStateMachineTest, StateMachine_must_delegate_cameraReady_call_to_the_state)
{
    mBootdStateMachine.setState(mBootdStateId1);
    EXPECT_CALL(*mMockIBootdState1Raw, cameraReady()).Times(1);
    mBootdStateMachine.cameraReady();
}

TEST_F(BootdStateMachineTest, StateMachine_must_set_cameraReady_in_Context)
{
    const bool expectedResult{true};

    mBootdStateMachine.setState(mBootdStateId1);
    mBootdStateMachine.cameraReady();

    EXPECT_THAT(mBootdStateMachine.context().isCameraReady(), Eq(expectedResult));
}

TEST_F(BootdStateMachineTest, StateMachine_must_delegate_rvcDisplayCompleted_call_to_the_state)
{
    mBootdStateMachine.setState(mBootdStateId1);
    EXPECT_CALL(*mMockIBootdState1Raw, rvcDisplayCompleted()).Times(1);
    mBootdStateMachine.rvcDisplayCompleted();
}

TEST_F(BootdStateMachineTest, StateMachine_must_delegate_rvcCancelation_call_to_the_state)
{
    mBootdStateMachine.setState(mBootdStateId1);
    EXPECT_CALL(*mMockIBootdState1Raw, rvcCancelation()).Times(1);
    mBootdStateMachine.rvcCancelation();
}

TEST_F(BootdStateMachineTest, StateMachine_must_delegate_earlyCameraOn_call_to_the_state)
{
    mBootdStateMachine.setState(mBootdStateId1);
    EXPECT_CALL(*mMockIBootdState1Raw, earlyCameraStatusChanged()).Times(1);
    mBootdStateMachine.earlyCameraOn();
}

TEST_F(BootdStateMachineTest, StateMachine_must_set_isEarlyCameraOn_context_value_to_true)
{
    mBootdStateMachine.setState(mBootdStateId1);
    mBootdStateMachine.earlyCameraOn();
    EXPECT_THAT(mBootdStateMachine.context().isEarlyCameraOn(), Eq(true));
}

TEST_F(BootdStateMachineTest, StateMachine_must_set_isEarlyCameraOn_context_value_to_false)
{
    mBootdStateMachine.setState(mBootdStateId1);
    mBootdStateMachine.earlyCameraOn();
    mBootdStateMachine.earlyCameraOff();
    EXPECT_THAT(mBootdStateMachine.context().isEarlyCameraOn(), Eq(false));
}

TEST_F(BootdStateMachineTest,
       StateMachine_must_set_setEarlyMainTimeout_true_in_earlyMainWaitingTimeout_method)
{
    mBootdStateMachine.setState(mBootdStateId1);
    const auto expectedValue{true};

    mBootdStateMachine.earlyMainWaitingTimeout();

    EXPECT_EQ(mBootdStateMachine.context().isEarlyMainWaitingTimeoutOccured(), expectedValue);
}

TEST_F(
    BootdStateMachineTest,
    StateMachine_must_set_startupAnimationDisplayed_true_in_earlyMainWaitingTimeout_if_userStatus_on)
{
    mBootdStateMachine.setState(mBootdStateId1);
    const auto expectedStartupAnimValue{true};
    mBootdStateMachine.userStatusOn();

    mBootdStateMachine.earlyMainWaitingTimeout();
    EXPECT_EQ(mBootdStateMachine.context().isStartupAnimationDisplayed(), expectedStartupAnimValue);
}

TEST_F(
    BootdStateMachineTest,
    StateMachine_must_set_splashDisplayed_true_in_earlyMainWaitingTimeout_method_if_userStatus_on)
{
    mBootdStateMachine.setState(mBootdStateId1);
    const auto expectedSplashValue{true};
    mBootdStateMachine.userStatusOn();

    mBootdStateMachine.earlyMainWaitingTimeout();
    EXPECT_EQ(mBootdStateMachine.context().isSplashDisplayed(), expectedSplashValue);
}

TEST_F(BootdStateMachineTest,
       must_set_startupAnim_and_splash_false_in_earlyMainWaitingTimeout_method_if_userStatus_off)
{
    mBootdStateMachine.setState(mBootdStateId1);
    const auto expectedValue{false};
    mBootdStateMachine.userStatusOff();

    mBootdStateMachine.earlyMainWaitingTimeout();

    EXPECT_EQ(mBootdStateMachine.context().isStartupAnimationDisplayed(), expectedValue);
    EXPECT_EQ(mBootdStateMachine.context().isSplashDisplayed(), expectedValue);
}

TEST_F(BootdStateMachineTest,
       must_call_earlyServicesFinished_from_the_state_on_earlyMainWaitingTimeout)
{
    mBootdStateMachine.setState(mBootdStateId1);

    EXPECT_CALL(*mMockIBootdState1Raw, earlyServicesFinished());

    mBootdStateMachine.earlyMainWaitingTimeout();
}

TEST_F(BootdStateMachineTest, must_delegate_commonTermination_call_to_the_state)
{
    mBootdStateMachine.setState(mBootdStateId1);

    EXPECT_CALL(*mMockIBootdState1Raw, commonTermination());

    mBootdStateMachine.commonTermination();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
