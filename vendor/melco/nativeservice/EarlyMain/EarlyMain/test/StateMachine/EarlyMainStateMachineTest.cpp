/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyMainStateMachine.h"

#include "IEarlyMainStateFactoryMock.h"
#include "IEarlyMainStateMock.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using ::testing::_;
using ::testing::ByMove;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::StrictMock;
using ::testing::Test;

class EarlyMainStateMachineTest : public Test {
protected:
    EarlyMainStateMachineTest()
        : mEarlyMainStateId1{EarlyMainStateId::InitialState}
        , mEarlyMainStateId2{EarlyMainStateId::ShowBlackScreen}
        , mMockEarlyMainState1{std::make_unique<NiceMock<IEarlyMainStateMock>>()}
        , mMockEarlyMainState1Raw{mMockEarlyMainState1.get()}
        , mMockEarlyMainState2{std::make_unique<StrictMock<IEarlyMainStateMock>>()}
        , mMockEarlyMainState2Raw{mMockEarlyMainState2.get()}
        , mEarlyMainStateMachine{mEarlyMainStateFactoryMock}
    {
        ON_CALL(mEarlyMainStateFactoryMock, getState(mEarlyMainStateId1, _))
            .WillByDefault(Return(ByMove(std::move(mMockEarlyMainState1))));
        ON_CALL(mEarlyMainStateFactoryMock, getState(mEarlyMainStateId2, _))
            .WillByDefault(Return(ByMove(std::move(mMockEarlyMainState2))));
    }

    const EarlyMainStateId mEarlyMainStateId1;
    const EarlyMainStateId mEarlyMainStateId2;

    std::unique_ptr<NiceMock<IEarlyMainStateMock>> mMockEarlyMainState1;
    NiceMock<IEarlyMainStateMock>* mMockEarlyMainState1Raw;
    std::unique_ptr<StrictMock<IEarlyMainStateMock>> mMockEarlyMainState2;
    StrictMock<IEarlyMainStateMock>* mMockEarlyMainState2Raw;

    NiceMock<IEarlyMainStateFactoryMock> mEarlyMainStateFactoryMock;

    EarlyMainStateMachine mEarlyMainStateMachine;
};

TEST_F(EarlyMainStateMachineTest, trigger_all_destructors)
{
    auto earlyMainStateMachine{std::make_unique<EarlyMainStateMachine>(mEarlyMainStateFactoryMock)};
}

TEST_F(EarlyMainStateMachineTest, onExit_method_for_the_old_state_must_be_called_in_setState)
{
    mEarlyMainStateMachine.setState(mEarlyMainStateId1);
    EXPECT_CALL(*mMockEarlyMainState1Raw, onExit()).Times(1);
    EXPECT_CALL(*mMockEarlyMainState2Raw, getName()).Times(1);
    EXPECT_CALL(*mMockEarlyMainState2Raw, onEnter()).Times(1);
    mEarlyMainStateMachine.setState(mEarlyMainStateId2);
}

TEST_F(EarlyMainStateMachineTest, onEnter_method_for_the_new_state_must_be_called_in_setState)
{
    EXPECT_CALL(*mMockEarlyMainState1Raw, onEnter()).Times(1);
    mEarlyMainStateMachine.setState(mEarlyMainStateId1);
}

TEST_F(EarlyMainStateMachineTest,
       exit_old_state_must_be_called_before_calling_enter_for_the_new_state_in_setState)
{
    ::testing::Sequence s1;
    mEarlyMainStateMachine.setState(mEarlyMainStateId1);

    EXPECT_CALL(*mMockEarlyMainState1Raw, onExit()).InSequence(s1);
    EXPECT_CALL(*mMockEarlyMainState2Raw, getName()).InSequence(s1);
    EXPECT_CALL(*mMockEarlyMainState2Raw, onEnter()).InSequence(s1);

    mEarlyMainStateMachine.setState(mEarlyMainStateId2);
}

TEST_F(EarlyMainStateMachineTest, must_return_correct_object_from_context_method)
{
    IEarlyMainFsmContext* resultContext = &mEarlyMainStateMachine.context();
    EXPECT_NE(resultContext, nullptr);
}

TEST_F(EarlyMainStateMachineTest, must_call_bootDaemonSubscribed_from_the_state)
{
    mEarlyMainStateMachine.setState(mEarlyMainStateId1);

    EXPECT_CALL(*mMockEarlyMainState1Raw, bootDaemonSubscribed());

    mEarlyMainStateMachine.bootDaemonSubscribed();
}

TEST_F(EarlyMainStateMachineTest, must_call_bootDaemonReady_from_the_state)
{
    mEarlyMainStateMachine.setState(mEarlyMainStateId1);

    EXPECT_CALL(*mMockEarlyMainState1Raw, bootDaemonReady());

    mEarlyMainStateMachine.bootDaemonReady();
}

TEST_F(EarlyMainStateMachineTest, must_set_bootDaemonReady_context_value_to_true)
{
    mEarlyMainStateMachine.setState(mEarlyMainStateId1);

    mEarlyMainStateMachine.bootDaemonReady();

    EXPECT_TRUE(mEarlyMainStateMachine.context().isBootDaemonReady());
}

TEST_F(EarlyMainStateMachineTest, must_call_terminationRequest_from_the_state)
{
    mEarlyMainStateMachine.setState(mEarlyMainStateId1);

    EXPECT_CALL(*mMockEarlyMainState1Raw, terminationRequest());

    mEarlyMainStateMachine.terminationRequest();
}

TEST_F(EarlyMainStateMachineTest, must_call_earlyCameraSubscribed_from_the_state)
{
    mEarlyMainStateMachine.setState(mEarlyMainStateId1);

    EXPECT_CALL(*mMockEarlyMainState1Raw, earlyCameraSubscribed);

    mEarlyMainStateMachine.earlyCameraSubscribed();
}

TEST_F(EarlyMainStateMachineTest, must_call_earlyCameraReady_from_the_state)
{
    mEarlyMainStateMachine.setState(mEarlyMainStateId1);

    EXPECT_CALL(*mMockEarlyMainState1Raw, earlyCameraReady());

    mEarlyMainStateMachine.earlyCameraReady();
}

TEST_F(EarlyMainStateMachineTest, must_set_earlyCameraReady_context_value_to_true)
{
    mEarlyMainStateMachine.setState(mEarlyMainStateId1);

    mEarlyMainStateMachine.earlyCameraReady();

    EXPECT_TRUE(mEarlyMainStateMachine.context().isEarlyCameraReady());
}

TEST_F(EarlyMainStateMachineTest, must_call_userStatusChanged_method_from_the_state_on_userStatusOn)
{
    mEarlyMainStateMachine.setState(mEarlyMainStateId1);

    EXPECT_CALL(*mMockEarlyMainState1Raw, userStatusChanged());

    mEarlyMainStateMachine.userStatusOn();
}

TEST_F(EarlyMainStateMachineTest, must_set_userStatusOn_context_value_to_true_on_userStatusOn)
{
    mEarlyMainStateMachine.setState(mEarlyMainStateId1);

    mEarlyMainStateMachine.userStatusOn();

    EXPECT_TRUE(mEarlyMainStateMachine.context().isUserOn());
}

TEST_F(EarlyMainStateMachineTest,
       must_call_userStatusChanged_method_from_the_state_on_userStatusOff)
{
    mEarlyMainStateMachine.setState(mEarlyMainStateId1);

    EXPECT_CALL(*mMockEarlyMainState1Raw, userStatusChanged());

    mEarlyMainStateMachine.userStatusOff();
}

TEST_F(EarlyMainStateMachineTest, must_set_userStatusOn_context_value_to_false_on_userStatusOff)
{
    mEarlyMainStateMachine.setState(mEarlyMainStateId1);

    mEarlyMainStateMachine.userStatusOff();

    EXPECT_FALSE(mEarlyMainStateMachine.context().isUserOn());
}

TEST_F(EarlyMainStateMachineTest,
       must_call_reverseGearChanged_method_from_the_state_on_reverseGearOn)
{
    mEarlyMainStateMachine.setState(mEarlyMainStateId1);

    EXPECT_CALL(*mMockEarlyMainState1Raw, reverseGearChanged());

    mEarlyMainStateMachine.reverseGearOn();
}

TEST_F(EarlyMainStateMachineTest, must_set_reverseGearOn_context_value_to_true_on_reverseGearOn)
{
    mEarlyMainStateMachine.setState(mEarlyMainStateId1);

    mEarlyMainStateMachine.reverseGearOn();

    EXPECT_TRUE(mEarlyMainStateMachine.context().isReverseGearOn());
}

TEST_F(EarlyMainStateMachineTest,
       must_call_reverseGearChanged_method_from_the_state_on_reverseGearOff)
{
    mEarlyMainStateMachine.setState(mEarlyMainStateId1);

    EXPECT_CALL(*mMockEarlyMainState1Raw, reverseGearChanged());

    mEarlyMainStateMachine.reverseGearOff();
}

TEST_F(EarlyMainStateMachineTest, must_set_reverseGearOn_context_value_to_false_on_reveseGearOff)
{
    mEarlyMainStateMachine.setState(mEarlyMainStateId1);

    mEarlyMainStateMachine.reverseGearOff();

    EXPECT_FALSE(mEarlyMainStateMachine.context().isReverseGearOn());
}

TEST_F(EarlyMainStateMachineTest, must_do_nothing_on_blackScreenDisplayed_method)
{
    EXPECT_CALL(*mMockEarlyMainState2Raw, getName())
        .Times(2);  // for logging in getState() and blackScreenDisplayed()
    EXPECT_CALL(*mMockEarlyMainState2Raw, onEnter()).Times(1);

    mEarlyMainStateMachine.setState(mEarlyMainStateId2);

    mEarlyMainStateMachine.blackScreenDisplayed();
}

TEST_F(EarlyMainStateMachineTest, must_call_splashTimeout_from_the_state)
{
    mEarlyMainStateMachine.setState(mEarlyMainStateId1);

    EXPECT_CALL(*mMockEarlyMainState1Raw, splashTimeout());

    mEarlyMainStateMachine.splashTimeout();
}

TEST_F(EarlyMainStateMachineTest,
       must_set_splashScreenDisplayed_context_value_to_true_on_splashTimeout)
{
    mEarlyMainStateMachine.setState(mEarlyMainStateId1);

    mEarlyMainStateMachine.splashTimeout();

    EXPECT_TRUE(mEarlyMainStateMachine.context().isSplashDisplayed());
}

TEST_F(EarlyMainStateMachineTest, must_call_startupAnimationDisplayed_from_the_state)
{
    mEarlyMainStateMachine.setState(mEarlyMainStateId1);

    EXPECT_CALL(*mMockEarlyMainState1Raw, startupAnimationDisplayed());

    mEarlyMainStateMachine.startupAnimationDisplayed();
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
