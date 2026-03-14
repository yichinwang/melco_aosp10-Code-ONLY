/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InitialState.h"

#include "EarlyMainFsmContext.h"
#include "IEarlyMainStateMachineMock.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::ReturnRef;
using ::testing::Test;

class InitialStateTest : public Test {
protected:
    InitialStateTest()
        : mInitialState{mEarlyMainStateMachineMock}
    {
        ON_CALL(mEarlyMainStateMachineMock, context()).WillByDefault(ReturnRef(mContext));
    }

    EarlyMainFsmContext mContext;
    NiceMock<IEarlyMainStateMachineMock> mEarlyMainStateMachineMock;

    InitialState mInitialState;
};

TEST_F(InitialStateTest, must_return_correct_state_name)
{
    const auto expectedName{"InitialState"};

    EXPECT_EQ(mInitialState.getName(), expectedName);
}

TEST_F(InitialStateTest,
       must_switch_to_ShowBlack_screen_in_onEnter_method_if_and_reverseGearOff_and_userOff)
{
    mContext.setUserStatusOn(false);
    mContext.setReverserGearOn(false);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::ShowBlackScreen));

    mInitialState.onEnter();
}

TEST_F(InitialStateTest, must_switch_to_DisplayRvc_in_onEnter_method_if_reverseGear_on)
{
    mContext.setReverserGearOn(true);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::DisplayRvc));

    mInitialState.onEnter();
}

TEST_F(InitialStateTest,
       must_switch_to_ShowStartupAnimation_in_onEnter_method_if_reverseGear_Off_and_userOn)
{
    mContext.setReverserGearOn(false);
    mContext.setUserStatusOn(true);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::ShowStartupAnimation));

    mInitialState.onEnter();
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
