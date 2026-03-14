/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShowFinalBlackScreen.h"

#include "EarlyMainFsmContext.h"
#include "IEarlyMainStateMachineMock.h"
#include "IScreenHandlerMock.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using ::testing::NiceMock;
using ::testing::ReturnRef;
using ::testing::Test;

class ShowFinalBlackScreenTest : public Test {
protected:
    ShowFinalBlackScreenTest()
        : mShowFinalBlackScreen{mEarlyMainStateMachineMock, mScreenHandlerMock}
    {
        ON_CALL(mEarlyMainStateMachineMock, context()).WillByDefault(ReturnRef(mContext));
    }

    EarlyMainFsmContext mContext;

    NiceMock<IEarlyMainStateMachineMock> mEarlyMainStateMachineMock;
    NiceMock<IScreenHandlerMock> mScreenHandlerMock;

    ShowFinalBlackScreen mShowFinalBlackScreen;
};

TEST_F(ShowFinalBlackScreenTest, must_return_correct_state_name)
{
    const auto expectName{"ShowFinalBlackScreen"};

    EXPECT_EQ(mShowFinalBlackScreen.getName(), expectName);
}

TEST_F(ShowFinalBlackScreenTest, must_call_showBlackScreen_in_onEnter_method)
{
    EXPECT_CALL(mScreenHandlerMock, showBlackScreen());

    mShowFinalBlackScreen.onEnter();
}

TEST_F(ShowFinalBlackScreenTest,
       must_switch_to_EarlyMainFinished_state_in_onEnter_method_if_reverse_gear_on)
{
    mContext.setReverserGearOn(true);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::EarlyMainFinished));

    mShowFinalBlackScreen.onEnter();
}

TEST_F(ShowFinalBlackScreenTest,
       must_switch_to_EarlyMainFinished_state_in_onEnter_method_if_earlyCameraFinished)
{
    mContext.setEarlyCameraFinished();

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::EarlyMainFinished));

    mShowFinalBlackScreen.onEnter();
}

TEST_F(
    ShowFinalBlackScreenTest,
    must_switch_to_WaitEarlyCameraFinished_state_in_onEnter_method_if_earlyCamera_not_Finished_and_shift_position_normal)
{
    mContext.setReverserGearOn(false);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::WaitEarlyCameraFinished));

    mShowFinalBlackScreen.onEnter();
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
