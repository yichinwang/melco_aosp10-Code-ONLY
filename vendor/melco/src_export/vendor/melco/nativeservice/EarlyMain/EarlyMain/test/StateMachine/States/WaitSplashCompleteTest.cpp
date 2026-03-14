/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitSplashComplete.h"

#include "EarlyMainFsmContext.h"
#include "IEarlyCameraNotificationSenderMock.h"
#include "IEarlyMainStateMachineMock.h"
#include "ITimerMock.h"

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

class WaitSplashCompleteTest : public Test {
protected:
    WaitSplashCompleteTest()
        : mWaitSplashComplete{mEarlyMainStateMachineMock, mEarlyCameraNotificationSenderMock,
                              mEarlyCameraFinishedTimerMock}
    {
        ON_CALL(mEarlyMainStateMachineMock, context()).WillByDefault(ReturnRef(mContext));
    }

    EarlyMainFsmContext mContext;
    NiceMock<IEarlyMainStateMachineMock> mEarlyMainStateMachineMock;
    NiceMock<IEarlyCameraNotificationSenderMock> mEarlyCameraNotificationSenderMock;
    NiceMock<ITimerMock> mEarlyCameraFinishedTimerMock;

    WaitSplashComplete mWaitSplashComplete;
};

TEST_F(WaitSplashCompleteTest, must_return_correct_state_name)
{
    const auto expectedName{"WaitSplashComplete"};

    EXPECT_EQ(mWaitSplashComplete.getName(), expectedName);
}

TEST_F(WaitSplashCompleteTest, must_call_terminateEarlyCamera_in_onEnter_method)
{
    EXPECT_CALL(mEarlyCameraNotificationSenderMock, terminateEarlyCamera());

    mWaitSplashComplete.onEnter();
}

TEST_F(WaitSplashCompleteTest, must_start_timer_in_onEnter_method)
{
    EXPECT_CALL(mEarlyCameraFinishedTimerMock, start());

    mWaitSplashComplete.onEnter();
}

TEST_F(WaitSplashCompleteTest,
       must_switch_to_showFinalBlackScreen_in_onEnter_method_if_splashDisplayed_and_reverseGear_on)
{
    mContext.setSplashScreenDisplayed(true);
    mContext.setReverserGearOn(true);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::ShowFinalBlackScreen));

    mWaitSplashComplete.onEnter();
}

TEST_F(
    WaitSplashCompleteTest,
    must_switch_to_WaitEarlyCameraFinished_in_onEnter_method_if_splashScreenDisplayed_and_reverseGear_off)
{
    mContext.setSplashScreenDisplayed(true);
    mContext.setReverserGearOn(false);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::WaitEarlyCameraFinished));

    mWaitSplashComplete.onEnter();
}

TEST_F(WaitSplashCompleteTest,
       must_not_switch_state_in_onEnter_method_if_splashScreen_is_not_displayed_yet)
{
    mContext.setSplashScreenDisplayed(false);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(_)).Times(0);

    mWaitSplashComplete.onEnter();
}

TEST_F(WaitSplashCompleteTest,
       must_switch_to_showFinalBlackScreen_in_splashTimeout_method_if_reverseGear_on)
{
    mContext.setReverserGearOn(true);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::ShowFinalBlackScreen));

    mWaitSplashComplete.splashTimeout();
}

TEST_F(WaitSplashCompleteTest,
       must_switch_to_WaitEarlyCameraFinished_in_splashTimeout_method_if_reverseGear_off)
{
    mContext.setReverserGearOn(false);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::WaitEarlyCameraFinished));

    mWaitSplashComplete.splashTimeout();
}

TEST_F(WaitSplashCompleteTest, must_switch_to_showFinalBlackScreen_if_userStatus_changed_to_off)
{
    mContext.setUserStatusOn(false);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::ShowFinalBlackScreen));

    mWaitSplashComplete.userStatusChanged();
}

TEST_F(WaitSplashCompleteTest, must_not_switch_state_if_userStatus_changed_to_On)
{
    mContext.setUserStatusOn(true);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(_)).Times(0);

    mWaitSplashComplete.userStatusChanged();
}

TEST_F(WaitSplashCompleteTest, must_switch_to_ShowFinalBlackScreen_if_reverserGear_changed_to_On)
{
    mContext.setReverserGearOn(true);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::ShowFinalBlackScreen));

    mWaitSplashComplete.reverseGearChanged();
}

TEST_F(WaitSplashCompleteTest, must_not_switch_state_if_reverse_gear_changed_to_off)
{
    mContext.setReverserGearOn(false);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(_)).Times(0);

    mWaitSplashComplete.reverseGearChanged();
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
