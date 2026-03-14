/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootdBaseState.h"

#include "MockIBootdStateMachine.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::StrictMock;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

class BootdBaseStateChild : public BootdBaseState {
public:
    BootdBaseStateChild(IBootdStateMachine& stateMachine)
        : BootdBaseState{stateMachine}
    {
    }
    ~BootdBaseStateChild() override;

    auto getName() const -> std::string override { return std::string{}; }
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
BootdBaseStateChild::~BootdBaseStateChild() {}

class BootdBaseStateTest : public ::testing::Test {
public:
    BootdBaseStateTest()
        : mBootdBaseState{mMockIBootdStateMachine}
    {
    }
    ~BootdBaseStateTest() override;

    StrictMock<MockIBootdStateMachine> mMockIBootdStateMachine;

    BootdBaseStateChild mBootdBaseState;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
BootdBaseStateTest::~BootdBaseStateTest() {}

TEST_F(BootdBaseStateTest, the_state_must_not_call_anything_outside_itself_in_getName_method)
{
    mBootdBaseState.getName();
}

TEST_F(BootdBaseStateTest, the_state_must_not_call_anything_outside_itself_in_onEnter_method)
{
    mBootdBaseState.onEnter();
}

TEST_F(BootdBaseStateTest, the_state_must_not_call_anything_outside_itself_in_onExit_method)
{
    mBootdBaseState.onExit();
}

TEST_F(BootdBaseStateTest, the_state_must_not_call_anything_outside_itself_in_earlyHmiReady_method)
{
    mBootdBaseState.earlyHmiReady();
}

TEST_F(BootdBaseStateTest,
       the_state_must_not_call_anything_outside_itself_in_disclaimerIsReadyToEnd_method)
{
    mBootdBaseState.disclaimerIsReadyToEnd();
}

TEST_F(BootdBaseStateTest,
       the_state_must_not_call_anything_outside_itself_in_splashscreenDisplayEnd_method)
{
    mBootdBaseState.splashscreenDisplayEnd();
}

TEST_F(BootdBaseStateTest,
       the_state_must_not_call_anything_outside_itself_in_shutdownScreenDisplayEnd_method)
{
    mBootdBaseState.shutdownScreenDisplayEnd();
}

TEST_F(BootdBaseStateTest, the_state_must_not_call_anything_outside_itself_in_vpsReady_method)
{
    mBootdBaseState.vpsReady();
}

TEST_F(BootdBaseStateTest, the_state_must_not_call_anything_outside_itself_in_endEarlyHmi_method)
{
    mBootdBaseState.endEarlyHmi();
}

TEST_F(
    BootdBaseStateTest,
    the_state_must_switch_to_forcedCompletionEarlyServices_state_in_forcedCompletionEarlyServices_method)
{
    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::ForcedCompletionEarlyServices))
        .Times(1);
    mBootdBaseState.forcedCompletionEarlyServices();
}

TEST_F(
    BootdBaseStateTest,
    the_state_must_switch_state_to_ForcedCompletionEarlyServices_in_ForcedCompletionEarlyServices_method)
{
    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::ForcedCompletionEarlyServices))
        .Times(1);
    mBootdBaseState.forcedCompletionEarlyServices();
}

TEST_F(BootdBaseStateTest,
       the_state_must_not_call_anything_outside_itself_in_shutdownAnimationRequest_method)
{
    mBootdBaseState.shutdownAnimationRequest();
}

TEST_F(BootdBaseStateTest,
       the_state_must_not_call_anything_outside_itself_in_shutdownAnimationRequestCancel_method)
{
    mBootdBaseState.shutdownAnimationRequestCancel();
}

TEST_F(BootdBaseStateTest,
       the_state_must_not_call_anything_outside_itself_in_switchOnStatusChanged_method)
{
    mBootdBaseState.switchOnStatusChanged();
}

TEST_F(BootdBaseStateTest,
       the_state_must_not_call_anything_outside_itself_in_userStatusChanged_method)
{
    mBootdBaseState.userStatusChanged();
}

TEST_F(BootdBaseStateTest,
       the_state_must_not_call_anything_outside_itself_in_earlyServicesFinished_method)
{
    mBootdBaseState.earlyServicesFinished();
}

TEST_F(
    BootdBaseStateTest,
    the_state_must_not_call_anything_outside_itself_in_startupAnimationDisplayStatusChanged_method)
{
    mBootdBaseState.startupAnimationDisplayStatusChanged();
}

TEST_F(BootdBaseStateTest,
       the_state_must_not_call_anything_outside_itself_in_surfaceflingerAvailable_method)
{
    mBootdBaseState.surfaceflingerAvailable();
}

TEST_F(BootdBaseStateTest, the_state_must_not_call_anything_outside_itself_in_cameraReady_method)
{
    mBootdBaseState.cameraReady();
}

TEST_F(BootdBaseStateTest,
       the_state_must_not_call_anything_outside_itself_in_rvcDisplayCompleted_method)
{
    mBootdBaseState.rvcDisplayCompleted();
}

TEST_F(BootdBaseStateTest, the_state_must_not_call_anything_outside_itself_in_rvcCancelation_method)
{
    mBootdBaseState.rvcCancelation();
}

TEST_F(BootdBaseStateTest,
       the_state_must_not_call_anything_outside_itself_in_earlyCameraStatusChanged_method)
{
    mBootdBaseState.earlyCameraStatusChanged();
}

TEST_F(BootdBaseStateTest, the_state_must_switch_to_WaitSuspend_state_in_commonTermination_method)
{
    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::WaitSuspend)).Times(1);
    mBootdBaseState.commonTermination();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
