/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyMainBaseState.h"

#include "IEarlyMainStateMachineMock.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using ::testing::StrictMock;
using ::testing::Test;

class EarlyMainBaseStateChild : public EarlyMainBaseState {
public:
    EarlyMainBaseStateChild(IEarlyMainStateMachine& sm)
        : EarlyMainBaseState(sm){};

    virtual std::string getName() const override { return "EarlyMainBaseStateChild"; };
};

class EarlyMainBaseStateTest : public Test {
protected:
    EarlyMainBaseStateTest()
        : mEarlyMainBaseState{mEarlyMainStateMachineMock}
    {
    }

    StrictMock<IEarlyMainStateMachineMock> mEarlyMainStateMachineMock;
    EarlyMainBaseStateChild mEarlyMainBaseState;
};

TEST_F(EarlyMainBaseStateTest, must_do_nothing_in_onEnter_method) { mEarlyMainBaseState.onEnter(); }

TEST_F(EarlyMainBaseStateTest, must_do_nothing_in_onExit_method) { mEarlyMainBaseState.onExit(); }

TEST_F(EarlyMainBaseStateTest, must_do_nothing_in_bootDaemonSubscribed_method)
{
    mEarlyMainBaseState.bootDaemonSubscribed();
}

TEST_F(EarlyMainBaseStateTest, must_do_nothing_in_bootDaemonReady_method)
{
    mEarlyMainBaseState.bootDaemonReady();
}

TEST_F(EarlyMainBaseStateTest, must_do_nothing_in_earlyCameraSubscribed_method)
{
    mEarlyMainBaseState.earlyCameraSubscribed();
}

TEST_F(EarlyMainBaseStateTest, must_do_nothing_in_earlyCameraReady_method)
{
    mEarlyMainBaseState.earlyCameraReady();
}

TEST_F(EarlyMainBaseStateTest, must_do_nothing_in_earlyCameraFinished_method)
{
    mEarlyMainBaseState.earlyCameraFinished();
}

TEST_F(EarlyMainBaseStateTest, must_do_nothing_in_userStatusChanged_method)
{
    mEarlyMainBaseState.userStatusChanged();
}

TEST_F(EarlyMainBaseStateTest, must_do_nothing_in_reverseGearChanged_method)
{
    mEarlyMainBaseState.reverseGearChanged();
}

TEST_F(EarlyMainBaseStateTest, must_do_nothing_in_splashTimeout_method)
{
    mEarlyMainBaseState.splashTimeout();
}

TEST_F(EarlyMainBaseStateTest, must_do_nothing_in_startupAnimationDisplayed_method)
{
    mEarlyMainBaseState.startupAnimationDisplayed();
}

TEST_F(EarlyMainBaseStateTest, must_switch_to_terminationRequest_state_in_terminationRequest_method)
{
    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::TerminationRequest));

    mEarlyMainBaseState.terminationRequest();
}

TEST_F(EarlyMainBaseStateTest, must_do_nothing_in_timeout_method) { mEarlyMainBaseState.timeout(); }

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
