/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DisplayRvc.h"

#include "EarlyMainFsmContext.h"

#include "IEarlyCameraNotificationSenderMock.h"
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
using ::testing::StrictMock;
using ::testing::Test;

class DisplayRvcTest : public Test {
protected:
    DisplayRvcTest()
        : mDisplayRvc{mEarlyMainStateMachineMock, mEarlyCameraNotificationSenderMock,
                      mScreenHandlerMock}
    {
        ON_CALL(mEarlyMainStateMachineMock, context()).WillByDefault(ReturnRef(mContext));
    }

    EarlyMainFsmContext mContext;

    NiceMock<IEarlyMainStateMachineMock> mEarlyMainStateMachineMock;
    NiceMock<IEarlyCameraNotificationSenderMock> mEarlyCameraNotificationSenderMock;
    NiceMock<IScreenHandlerMock> mScreenHandlerMock;

    DisplayRvc mDisplayRvc;
};

TEST_F(DisplayRvcTest, must_return_correct_state_name)
{
    const auto expectedName{"DisplayRvc"};

    EXPECT_EQ(mDisplayRvc.getName(), expectedName);
}

TEST_F(DisplayRvcTest, must_call_rvcOn_in_onEnter_method)
{
    EXPECT_CALL(mEarlyCameraNotificationSenderMock, rvcOn());

    mDisplayRvc.onEnter();
}

TEST_F(DisplayRvcTest, must_call_showBlackScreen_on_onEnter_method)
{
    EXPECT_CALL(mScreenHandlerMock, showBlackScreen());

    mDisplayRvc.onEnter();
}

TEST_F(
    DisplayRvcTest,
    must_switch_to_EarlyMainFinished_in_onEnter_method_if_BootDaemonReady_and_EarlyCamera_not_ready)
{
    mContext.setBootDaemonReady();

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::EarlyMainFinished));

    mDisplayRvc.onEnter();
}

TEST_F(DisplayRvcTest, must_not_switch_state_in_onEnter_method_if_BootDaemon_and_EarlyCamera_ready)
{
    mContext.setBootDaemonReady();
    mContext.setEarlyCameraReady();

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(_)).Times(0);

    mDisplayRvc.onEnter();
}

TEST_F(DisplayRvcTest, must_not_switch_state_in_onEnter_method_if_BootDaemon_not_ready)
{
    EXPECT_CALL(mEarlyMainStateMachineMock, setState(_)).Times(0);

    mDisplayRvc.onEnter();
}

TEST_F(DisplayRvcTest, must_call_rvcOff_in_onExit_method)
{
    EXPECT_CALL(mEarlyCameraNotificationSenderMock, rvcOff());

    mDisplayRvc.onExit();
}

TEST_F(
    DisplayRvcTest,
    must_switch_to_WaitEarlyCameraFinished_state_on_reverseGearChanged_method_if_reverseOff_and_BootDaemonReady)
{
    mContext.setReverserGearOn(false);
    mContext.setBootDaemonReady();

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::WaitEarlyCameraFinished));

    mDisplayRvc.reverseGearChanged();
}

TEST_F(DisplayRvcTest,
       must_switch_to_showBlackScreen_state_if_reverseOff_userOff_and_BootDaemon_not_Ready)
{
    mContext.setReverserGearOn(false);
    mContext.setUserStatusOn(false);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::ShowBlackScreen));

    mDisplayRvc.reverseGearChanged();
}

TEST_F(DisplayRvcTest,
       must_switch_to_ShowSplash_if_reverserOff_userOn_BootDaemon_not_ready_and_animation_displayed)
{
    mContext.setReverserGearOn(false);
    mContext.setUserStatusOn(true);
    mContext.setStartupAnimationDisplayed(true);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::ShowSplash));

    mDisplayRvc.reverseGearChanged();
}

TEST_F(
    DisplayRvcTest,
    must_switch_to_ShowStartupAnimation_state_if_reverseOff_userOn_bootDaemon_not_ready_and_animation_was_not_displayed)
{
    mContext.setReverserGearOn(false);
    mContext.setUserStatusOn(true);
    mContext.setStartupAnimationDisplayed(false);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::ShowStartupAnimation));

    mDisplayRvc.reverseGearChanged();
}

TEST_F(DisplayRvcTest, must_do_nothing_if_reverseGear_changed_to_On)
{
    mContext.setReverserGearOn(true);

    StrictMock<IEarlyMainStateMachineMock> earlyMainStateMachineMock;
    StrictMock<IEarlyCameraNotificationSenderMock> earlyCameraNotificationSenderMock;
    StrictMock<IScreenHandlerMock> screenHandlerMock;

    DisplayRvc displayRvc{earlyMainStateMachineMock, earlyCameraNotificationSenderMock,
                          screenHandlerMock};

    EXPECT_CALL(earlyMainStateMachineMock, context()).WillOnce(ReturnRef(mContext));

    displayRvc.reverseGearChanged();
}

TEST_F(DisplayRvcTest,
       must_switch_to_EarlyMainFinished_in_bootDaemonReady_method_if_earlyCamera_not_ready)
{
    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::EarlyMainFinished));

    mDisplayRvc.bootDaemonReady();
}

TEST_F(DisplayRvcTest, must_not_switch_state_in_bootDaemonReady_method_if_EarlyCamera_ready)
{
    mContext.setEarlyCameraReady();

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(_)).Times(0);

    mDisplayRvc.bootDaemonReady();
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
