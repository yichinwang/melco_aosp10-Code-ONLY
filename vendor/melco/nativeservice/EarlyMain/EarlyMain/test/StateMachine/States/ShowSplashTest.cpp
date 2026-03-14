/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShowSplash.h"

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

class ShowSplashTest : public Test {
protected:
    ShowSplashTest()
        : mShowSplash{mEarlyMainStateMachineMock, mScreenHandlerMock}
    {
        ON_CALL(mEarlyMainStateMachineMock, context()).WillByDefault(ReturnRef(mContext));
    }

    EarlyMainFsmContext mContext;
    NiceMock<IEarlyMainStateMachineMock> mEarlyMainStateMachineMock;
    NiceMock<IScreenHandlerMock> mScreenHandlerMock;

    ShowSplash mShowSplash;
};

TEST_F(ShowSplashTest, must_return_currect_state_name)
{
    const auto expectedName{"ShowSplash"};

    EXPECT_EQ(mShowSplash.getName(), expectedName);
}

TEST_F(ShowSplashTest,
       must_request_showSplashScreenLastFrame_in_onEnter_method_if_splashScreen_was_displayed)
{
    mContext.setSplashScreenDisplayed(true);

    EXPECT_CALL(mScreenHandlerMock, showSplashLastFrame());

    mShowSplash.onEnter();
}

TEST_F(ShowSplashTest, must_request_showSplash_in_onEnter_method_if_splash_was_not_displayed)
{
    mContext.setSplashScreenDisplayed(false);

    EXPECT_CALL(mScreenHandlerMock, showSplash());

    mShowSplash.onEnter();
}

TEST_F(ShowSplashTest,
       must_switch_to_WaitSplashComplete_state_in_onEnter_method_if_bootDaemon_ready)
{
    mContext.setBootDaemonReady();

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::WaitSplashComplete));

    mShowSplash.onEnter();
}

TEST_F(ShowSplashTest, must_not_switch_state_in_onEnter_method_if_bootDaemon_is_not_ready)
{
    EXPECT_CALL(mEarlyMainStateMachineMock, setState(_)).Times(0);

    mShowSplash.onEnter();
}

TEST_F(ShowSplashTest, must_switch_to_WaitSplashComplete_in_bootDaemonReady_method)
{
    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::WaitSplashComplete));

    mShowSplash.bootDaemonReady();
}

TEST_F(ShowSplashTest, must_switch_to_DisplayRvc_if_reverseGear_changed_to_On)
{
    mContext.setReverserGearOn(true);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::DisplayRvc));

    mShowSplash.reverseGearChanged();
}

TEST_F(ShowSplashTest, must_not_switch_state_if_reverseGear_changed_to_Off)
{
    mContext.setReverserGearOn(false);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(_)).Times(0);

    mShowSplash.reverseGearChanged();
}

TEST_F(ShowSplashTest, must_switch_to_ShowBlackScreen_state_if_userStatus_changed_to_Off)
{
    mContext.setUserStatusOn(false);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::ShowBlackScreen));

    mShowSplash.userStatusChanged();
}

TEST_F(ShowSplashTest, must_not_switch_state_if_userStatus_changed_to_On)
{
    mContext.setUserStatusOn(true);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(_)).Times(0);

    mShowSplash.userStatusChanged();
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
