/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "StartupBaseState.h"
#include "MockStartupStateMachine.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <memory>

using ::testing::StrictMock;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class StartupBaseStateChild : public StartupBaseState {
public:
    StartupBaseStateChild(IStartupStateMachine& stateMachine)
        : StartupBaseState{stateMachine}
    {
    }
    ~StartupBaseStateChild() override;

    auto getName() const -> std::string override { return ""; }
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
StartupBaseStateChild::~StartupBaseStateChild() {}

class StartupBaseStateTest : public ::testing::Test {
public:
    StartupBaseStateTest()
        : mStartupBaseState{mMockStartupStateMachine}
    {
    }
    ~StartupBaseStateTest() override;

    StrictMock<MockStartupStateMachine> mMockStartupStateMachine;

    StartupBaseStateChild mStartupBaseState;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
StartupBaseStateTest::~StartupBaseStateTest() {}

TEST_F(StartupBaseStateTest, the_state_must_not_call_anything_outside_itself_in_getName_method)
{
    mStartupBaseState.getName();
}

TEST_F(StartupBaseStateTest, the_state_must_not_call_anything_outside_itself_in_enter_method)
{
    mStartupBaseState.enter();
}

TEST_F(StartupBaseStateTest, the_state_must_not_call_anything_outside_itself_in_exit_method)
{
    mStartupBaseState.exit();
}

TEST_F(StartupBaseStateTest, the_state_must_not_call_anything_outside_itself_in_onAppRestart_method)
{
    mStartupBaseState.onAppRestart();
}

TEST_F(StartupBaseStateTest, the_state_must_not_call_anything_outside_itself_in_onAppResume_method)
{
    mStartupBaseState.onAppResume();
}

TEST_F(StartupBaseStateTest,
       the_state_must_not_call_anything_outside_itself_in_onAppStartColdboot_method)
{
    mStartupBaseState.onAppStartColdboot();
}

TEST_F(StartupBaseStateTest, the_state_must_not_call_anything_outside_itself_in_onAppStartNa_method)
{
    mStartupBaseState.onAppStartNa();
}

TEST_F(StartupBaseStateTest, the_state_must_not_call_anything_outside_itself_in_onAppStop_method)
{
    mStartupBaseState.onAppStop();
}

TEST_F(StartupBaseStateTest,
       the_state_must_not_call_anything_outside_itself_in_onCancelEvent_method)
{
    mStartupBaseState.onCancelEvent();
}

TEST_F(StartupBaseStateTest, the_state_must_not_call_anything_outside_itself_in_onFailEvent_method)
{
    mStartupBaseState.onFailEvent();
}

TEST_F(StartupBaseStateTest,
       the_state_must_not_call_anything_outside_itself_in_onCyclicDataReceive_method)
{
    mStartupBaseState.onCyclicDataReceive();
}

TEST_F(StartupBaseStateTest,
       the_state_must_not_call_anything_outside_itself_in_onTimeout_method_with_any_TimerId)
{
    mStartupBaseState.onTimeout(TimerId::WaitForLdtRecovery);
}

TEST_F(StartupBaseStateTest,
       the_state_must_not_call_anything_outside_itself_in_vehicleInfoStateDataResponse_method)
{
    const bool anyRequestResult = true;
    mStartupBaseState.vehicleInfoStateDataResponse(anyRequestResult);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
