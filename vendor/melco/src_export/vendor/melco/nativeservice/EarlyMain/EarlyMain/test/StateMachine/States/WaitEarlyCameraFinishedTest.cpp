/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitEarlyCameraFinished.h"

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

class WaitEarlyCameraFinishedTest : public Test {
protected:
    WaitEarlyCameraFinishedTest()
        : mWaitEarlyCameraFinished{mEarlyMainStateMachineMock, mEarlyCameraNotificationSenderMock,
                                   mTimerMock}
    {
        ON_CALL(mEarlyMainStateMachineMock, context()).WillByDefault(ReturnRef(mContext));
    }

    EarlyMainFsmContext mContext;
    NiceMock<IEarlyMainStateMachineMock> mEarlyMainStateMachineMock;
    NiceMock<IEarlyCameraNotificationSenderMock> mEarlyCameraNotificationSenderMock;
    NiceMock<ITimerMock> mTimerMock;

    WaitEarlyCameraFinished mWaitEarlyCameraFinished;
};

TEST_F(WaitEarlyCameraFinishedTest, must_return_correct_state_name)
{
    const std::string expectedStateName{"WaitEarlyCameraFinished"};
    ASSERT_EQ(mWaitEarlyCameraFinished.getName(), expectedStateName);
}

TEST_F(WaitEarlyCameraFinishedTest, must_terminateEarlyCamera_in_onEnter_if_conditions_met)
{
    mContext.setEarlyCameraReady();

    EXPECT_CALL(mEarlyCameraNotificationSenderMock, terminateEarlyCamera());

    mWaitEarlyCameraFinished.onEnter();
}

TEST_F(WaitEarlyCameraFinishedTest, must_not_terminateEarlyCamera_in_onEnter_if_earlyCameraNotReady)
{
    EXPECT_CALL(mEarlyCameraNotificationSenderMock, terminateEarlyCamera()).Times(0);

    mWaitEarlyCameraFinished.onEnter();
}

TEST_F(WaitEarlyCameraFinishedTest,
       must_not_terminateEarlyCamera_in_onEnter_if_earlyCameraReady_and_finished)
{
    mContext.setEarlyCameraReady();
    mContext.setEarlyCameraFinished();

    EXPECT_CALL(mEarlyCameraNotificationSenderMock, terminateEarlyCamera()).Times(0);

    mWaitEarlyCameraFinished.onEnter();
}

TEST_F(WaitEarlyCameraFinishedTest, must_start_timer_in_onEnter_method_if_conditions_met)
{
    mContext.setEarlyCameraReady();

    EXPECT_CALL(mTimerMock, start());

    mWaitEarlyCameraFinished.onEnter();
}

TEST_F(WaitEarlyCameraFinishedTest, must_not_start_timer_in_onEnter_if_earlyCameraNotReady)
{
    EXPECT_CALL(mTimerMock, start()).Times(0);

    mWaitEarlyCameraFinished.onEnter();
}

TEST_F(WaitEarlyCameraFinishedTest,
       must_not_start_timer_in_onEnter_if_earlyCameraReady_and_finished)
{
    mContext.setEarlyCameraReady();
    mContext.setEarlyCameraFinished();

    EXPECT_CALL(mTimerMock, start()).Times(0);

    mWaitEarlyCameraFinished.onEnter();
}

TEST_F(WaitEarlyCameraFinishedTest,
       must_switch_to_EarlyMainFinished_in_onEnter_method_if_EarlyCamera_not_ready)
{
    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::EarlyMainFinished));

    mWaitEarlyCameraFinished.onEnter();
}

TEST_F(WaitEarlyCameraFinishedTest,
       must_switch_to_EarlyMainFinished_in_onEnter_method_if_EarlyCameraReady_and_finished)
{
    mContext.setEarlyCameraFinished();
    mContext.setEarlyCameraReady();

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::EarlyMainFinished));

    mWaitEarlyCameraFinished.onEnter();
}

TEST_F(WaitEarlyCameraFinishedTest, must_switch_to_EarlyMainFinished_in_earlyCameraFinished_method)
{
    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::EarlyMainFinished));

    mWaitEarlyCameraFinished.earlyCameraFinished();
}

TEST_F(WaitEarlyCameraFinishedTest, must_switch_to_ShowFinalBlackScreen_if_reverseGear_set)
{
    mContext.setReverserGearOn(true);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::ShowFinalBlackScreen));

    mWaitEarlyCameraFinished.reverseGearChanged();
}

TEST_F(WaitEarlyCameraFinishedTest, must_not_switch_state_if_reverseGear_off)
{
    mContext.setReverserGearOn(false);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(_)).Times(0);

    mWaitEarlyCameraFinished.reverseGearChanged();
}

TEST_F(WaitEarlyCameraFinishedTest, must_switch_to_ShowFinalBlackScreen_if_userStatus_Off)
{
    mContext.setUserStatusOn(false);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::ShowFinalBlackScreen));

    mWaitEarlyCameraFinished.userStatusChanged();
}

TEST_F(WaitEarlyCameraFinishedTest, must_not_switch_state_if_userStatus_change_to_on)
{
    mContext.setUserStatusOn(true);

    EXPECT_CALL(mEarlyMainStateMachineMock, setState(_)).Times(0);

    mWaitEarlyCameraFinished.userStatusChanged();
}

TEST_F(WaitEarlyCameraFinishedTest, must_switch_to_EarlyMainFinished_in_timeout_method)
{
    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::EarlyMainFinished));

    mWaitEarlyCameraFinished.timeout();
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
