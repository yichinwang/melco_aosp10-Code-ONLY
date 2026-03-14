/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShowBlackScreen.h"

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

using ::testing::_;
using ::testing::NiceMock;
using ::testing::ReturnRef;
using ::testing::Test;

class ShowBlackScreenTest : public Test {
protected:
    ShowBlackScreenTest()
        : mShowBlackScreen{mEarlyMainStateMachineMock, mScreenHandlerMock}
    {
        ON_CALL(mEarlyMainStateMachineMock, context()).WillByDefault(ReturnRef(mContext));
    }

    EarlyMainFsmContext mContext;

    NiceMock<IEarlyMainStateMachineMock> mEarlyMainStateMachineMock;
    NiceMock<IScreenHandlerMock> mScreenHandlerMock;

    ShowBlackScreen mShowBlackScreen;
};

TEST_F(ShowBlackScreenTest, must_return_correct_state_name)
{
    const auto expectedName{"ShowBlackScreen"};

    EXPECT_EQ(mShowBlackScreen.getName(), expectedName);
}

TEST_F(ShowBlackScreenTest, must_call_showBlackScreen_in_onEnter_method)
{
    EXPECT_CALL(mScreenHandlerMock, showBlackScreen());

    mShowBlackScreen.onEnter();
}

TEST_F(ShowBlackScreenTest,
       must_switch_state_to_WaitEarlyCameraFinished_if_bootDaemon_ready_in_onEnter_method)
{
    mContext.setBootDaemonReady();

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::WaitEarlyCameraFinished));

    mShowBlackScreen.onEnter();
}

TEST_F(ShowBlackScreenTest, must_not_switch_state_in_onEnter_method_if_bootDaemon_not_ready)
{
    EXPECT_CALL(mEarlyMainStateMachineMock, setState(_)).Times(0);

    mShowBlackScreen.onEnter();
}

TEST_F(ShowBlackScreenTest,
       must_switch_to_showSplash_state_if_userStatus_on_and_startupAnimation_displayed)
{
    mContext.setUserStatusOn(true);
    mContext.setStartupAnimationDisplayed(true);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::ShowSplash));

    mShowBlackScreen.userStatusChanged();
}

TEST_F(ShowBlackScreenTest,
       must_switch_to_showStartupAnimation_if_userStatus_on_and_startupAnimation_was_not_displayed)
{
    mContext.setUserStatusOn(true);
    mContext.setStartupAnimationDisplayed(false);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::ShowStartupAnimation));

    mShowBlackScreen.userStatusChanged();
}

TEST_F(ShowBlackScreenTest, must_not_switch_state_if_userStatus_changed_to_off)
{
    mContext.setUserStatusOn(false);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(_)).Times(0);

    mShowBlackScreen.userStatusChanged();
}

TEST_F(ShowBlackScreenTest, must_switch_to_WaitEarlyCameraFinished_in_bootDaemonReady_method)
{
    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::WaitEarlyCameraFinished));

    mShowBlackScreen.bootDaemonReady();
}

TEST_F(ShowBlackScreenTest, must_switch_to_DisplayRvc_state_if_reverseGear_On)
{
    mContext.setReverserGearOn(true);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::DisplayRvc));

    mShowBlackScreen.reverseGearChanged();
}

TEST_F(ShowBlackScreenTest, must_not_switch_state_if_reverseGear_changed_to_Off)
{
    mContext.setReverserGearOn(false);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(_)).Times(0);

    mShowBlackScreen.reverseGearChanged();
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
