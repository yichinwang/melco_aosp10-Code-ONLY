/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShowStartupAnimation.h"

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

class ShowStartupAnimationTest : public Test {
protected:
    ShowStartupAnimationTest()
        : mShowStartupAnimation{mEarlyMainStateMachineMock, mScreenHandlerMock}
    {
        ON_CALL(mEarlyMainStateMachineMock, context()).WillByDefault(ReturnRef(mContext));
    }

    EarlyMainFsmContext mContext;
    NiceMock<IEarlyMainStateMachineMock> mEarlyMainStateMachineMock;
    NiceMock<IScreenHandlerMock> mScreenHandlerMock;

    ShowStartupAnimation mShowStartupAnimation;
};

TEST_F(ShowStartupAnimationTest, must_return_correct_state_name)
{
    const auto expectedName{"ShowStartupAnimation"};

    EXPECT_EQ(mShowStartupAnimation.getName(), expectedName);
}

TEST_F(ShowStartupAnimationTest,
       must_set_startupAnimationDisplayed_context_value_to_true_in_onEnter_method)
{
    mContext.setStartupAnimationDisplayed(false);

    mShowStartupAnimation.onEnter();

    EXPECT_TRUE(mContext.isStartupAnimationDisplayed());
}

TEST_F(ShowStartupAnimationTest, must_request_showStartupAnimation_in_onEnter_method)
{
    EXPECT_CALL(mScreenHandlerMock, showStartupAnimation());

    mShowStartupAnimation.onEnter();
}

TEST_F(ShowStartupAnimationTest, must_switch_state_to_showBlackScreen_if_userStatus_changed_to_Off)
{
    mContext.setUserStatusOn(false);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::ShowBlackScreen));

    mShowStartupAnimation.userStatusChanged();
}

TEST_F(ShowStartupAnimationTest, must_not_switch_state_if_userStatus_changed_to_on)
{
    mContext.setUserStatusOn(true);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(_)).Times(0);

    mShowStartupAnimation.userStatusChanged();
}

TEST_F(ShowStartupAnimationTest, must_switch_to_displayRvc_if_reverseGear_changed_to_On)
{
    mContext.setReverserGearOn(true);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::DisplayRvc));

    mShowStartupAnimation.reverseGearChanged();
}

TEST_F(ShowStartupAnimationTest, must_not_switch_state_if_reverseGear_changed_to_Off)
{
    mContext.setReverserGearOn(false);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(_)).Times(0);

    mShowStartupAnimation.reverseGearChanged();
}

TEST_F(ShowStartupAnimationTest,
       must_switch_to_showSplash_state_in_startupAnimationDisplayed_method)
{
    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::ShowSplash));

    mShowStartupAnimation.startupAnimationDisplayed();
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
