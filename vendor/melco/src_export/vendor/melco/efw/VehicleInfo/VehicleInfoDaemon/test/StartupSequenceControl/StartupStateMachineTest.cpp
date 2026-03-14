/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockStartupState.h"

#include "StartupStateMachine.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <memory>

using ::testing::_;
using ::testing::NiceMock;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class StartupStateMachineTest : public ::testing::Test {
public:
    ~StartupStateMachineTest() override;

    void SetUp() override
    {
        mMockStartupState1 = std::make_unique<NiceMock<MockStartupState>>();
        mMockStartupState1Raw = mMockStartupState1.get();
        mMockStartupState2 = std::make_unique<NiceMock<MockStartupState>>();
    }

    std::unique_ptr<NiceMock<MockStartupState>> mMockStartupState1;
    NiceMock<MockStartupState>* mMockStartupState1Raw;
    std::unique_ptr<NiceMock<MockStartupState>> mMockStartupState2;

    StartupStateMachine mStartupStateMachine;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
StartupStateMachineTest::~StartupStateMachineTest() {}

TEST_F(StartupStateMachineTest, trigger_all_destructors_for_different_memory_types)
{
    auto startupStateMachine{std::make_unique<StartupStateMachine>()};
}

TEST_F(StartupStateMachineTest, exit_method_for_the_old_state_must_be_called_in_setState)
{
    mStartupStateMachine.setState(std::move(mMockStartupState1));

    EXPECT_CALL(*mMockStartupState1Raw, exit()).Times(1);

    mStartupStateMachine.setState(std::move(mMockStartupState2));
}

TEST_F(StartupStateMachineTest, enter_method_for_the_new_state_must_be_called_in_setState)
{
    EXPECT_CALL(*mMockStartupState1, enter()).Times(1);

    mStartupStateMachine.setState(std::move(mMockStartupState1));
}

TEST_F(StartupStateMachineTest,
       exit_old_state_must_be_called_before_calling_enter_for_the_new_state_in_setState)
{
    ::testing::Sequence s1;

    mStartupStateMachine.setState(std::move(mMockStartupState1));

    EXPECT_CALL(*mMockStartupState1Raw, exit()).InSequence(s1);
    EXPECT_CALL(*mMockStartupState2, enter()).InSequence(s1);

    mStartupStateMachine.setState(std::move(mMockStartupState2));
}

TEST_F(StartupStateMachineTest,
       setState_must_return_the_previous_state_if_the_new_state_is_not_nullptr)
{
    mStartupStateMachine.setState(std::move(mMockStartupState1));

    auto previousState = mStartupStateMachine.setState(std::move(mMockStartupState2));

    EXPECT_EQ(previousState.get(), mMockStartupState1Raw);
}

TEST_F(StartupStateMachineTest, setState_must_return_nullptr_if_the_new_state_is_nullptr)
{
    mStartupStateMachine.setState(std::move(mMockStartupState1));

    auto previousState = mStartupStateMachine.setState(nullptr);

    EXPECT_EQ(previousState, nullptr);
}

TEST_F(StartupStateMachineTest, StateMachine_must_delegate_onAppRestart_call_to_the_state)
{
    mStartupStateMachine.setState(std::move(mMockStartupState1));

    EXPECT_CALL(*mMockStartupState1Raw, onAppRestart()).Times(1);

    mStartupStateMachine.onAppRestart();
}

TEST_F(StartupStateMachineTest, StateMachine_must_delegate_onAppResume_call_to_the_state)
{
    mStartupStateMachine.setState(std::move(mMockStartupState1));

    EXPECT_CALL(*mMockStartupState1Raw, onAppResume()).Times(1);

    mStartupStateMachine.onAppResume();
}

TEST_F(StartupStateMachineTest, StateMachine_must_delegate_onAppStartColdboot_call_to_the_state)
{
    mStartupStateMachine.setState(std::move(mMockStartupState1));

    EXPECT_CALL(*mMockStartupState1Raw, onAppStartColdboot()).Times(1);

    mStartupStateMachine.onAppStartColdboot();
}

TEST_F(StartupStateMachineTest, StateMachine_must_delegate_onAppStartNa_call_to_the_state)
{
    mStartupStateMachine.setState(std::move(mMockStartupState1));

    EXPECT_CALL(*mMockStartupState1Raw, onAppStartNa()).Times(1);

    mStartupStateMachine.onAppStartNa();
}

TEST_F(StartupStateMachineTest, StateMachine_must_delegate_onAppStop_call_to_the_state)
{
    mStartupStateMachine.setState(std::move(mMockStartupState1));

    EXPECT_CALL(*mMockStartupState1Raw, onAppStop()).Times(1);

    mStartupStateMachine.onAppStop();
}

TEST_F(StartupStateMachineTest, StateMachine_must_delegate_onCancelEvent_call_to_the_state)
{
    mStartupStateMachine.setState(std::move(mMockStartupState1));

    EXPECT_CALL(*mMockStartupState1Raw, onCancelEvent()).Times(1);

    mStartupStateMachine.onCancelEvent();
}

TEST_F(StartupStateMachineTest, StateMachine_must_delegate_onFailEvent_call_to_the_state)
{
    mStartupStateMachine.setState(std::move(mMockStartupState1));

    EXPECT_CALL(*mMockStartupState1Raw, onFailEvent()).Times(1);

    mStartupStateMachine.onFailEvent();
}

TEST_F(StartupStateMachineTest,
       StateMachine_must_delegate_vehicleInfoStateDataResponse_call_to_the_state)
{
    mStartupStateMachine.setState(std::move(mMockStartupState1));

    EXPECT_CALL(*mMockStartupState1Raw, vehicleInfoStateDataResponse(_)).Times(1);

    const bool requestResult = true;
    mStartupStateMachine.vehicleInfoStateDataResponse(requestResult);
}

TEST_F(StartupStateMachineTest, StateMachine_must_delegate_onCyclicDataReceive_call_to_the_state)
{
    mStartupStateMachine.setState(std::move(mMockStartupState1));

    EXPECT_CALL(*mMockStartupState1Raw, onCyclicDataReceive()).Times(1);

    mStartupStateMachine.onCyclicDataReceive();
}

TEST_F(StartupStateMachineTest, StateMachine_must_delegate_onTimeout_call_to_the_state)
{
    mStartupStateMachine.setState(std::move(mMockStartupState1));

    EXPECT_CALL(*mMockStartupState1Raw, onTimeout(TimerId::WaitForCyclicDataRecv)).Times(1);

    mStartupStateMachine.onTimeout(TimerId::WaitForCyclicDataRecv);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
