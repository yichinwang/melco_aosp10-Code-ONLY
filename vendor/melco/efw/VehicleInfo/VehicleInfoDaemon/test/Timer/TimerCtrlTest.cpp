/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TimerCtrl.h"
#include "ITimeoutReceiverMock.h"
#include "TimerId.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::NiceMock;

class TimerCtrlTest : public ::testing::Test {
protected:
    TimerCtrlTest()
        : mTimerCtrl{mTimeoutReceiver, mTimerIdDurationMap}
    {
    }

    const std::chrono::nanoseconds mWaitTime{5};
    NiceMock<ITimeoutReceiverMock> mTimeoutReceiver;
    TimerIdDurationMap mTimerIdDurationMap;

    TimerCtrl mTimerCtrl;
};

TEST_F(TimerCtrlTest, trigger_all_destructors_for_different_memory_types)
{
    auto timerCtrl{std::make_unique<TimerCtrl>(mTimeoutReceiver, mTimerIdDurationMap)};
}

TEST_F(TimerCtrlTest, startTimer_if_timerMap_is_empty)
{
    EXPECT_CALL(mTimeoutReceiver, onTimeout(TimerId::WaitForLdtRecovery)).Times(0);

    mTimerCtrl.startTimer(TimerId::WaitForLdtRecovery);
}

TEST_F(TimerCtrlTest, must_start_timer_by_id)
{
    EXPECT_CALL(mTimeoutReceiver, onTimeout(TimerId::WaitForLdtRecovery)).Times(1);

    mTimerIdDurationMap.insert({TimerId::WaitForLdtRecovery, mWaitTime});

    mTimerCtrl.startTimer(TimerId::WaitForLdtRecovery);
    mTimeoutReceiver.wait();
}

TEST_F(TimerCtrlTest, must_start_timer_with_time_duration)
{
    EXPECT_CALL(mTimeoutReceiver, onTimeout(TimerId::WaitForLdtRecovery)).Times(1);

    mTimerIdDurationMap.insert({TimerId::WaitForLdtRecovery, mWaitTime});
    mTimerCtrl.startTimer(TimerId::WaitForLdtRecovery, mWaitTime);
    mTimeoutReceiver.wait();
}

TEST_F(TimerCtrlTest, must_not_start_timer_on_second_call)
{
    EXPECT_CALL(mTimeoutReceiver, onTimeout(TimerId::WaitForLdtRecovery)).Times(1);

    mTimerCtrl.startTimer(TimerId::WaitForLdtRecovery, mWaitTime);
    mTimerCtrl.startTimer(TimerId::WaitForLdtRecovery, mWaitTime);
    mTimeoutReceiver.wait();
}

TEST_F(TimerCtrlTest, must_not_reset_timer_by_id_if_timerMap_is_empty)
{
    ASSERT_FALSE(mTimerCtrl.resetTimer(TimerId::WaitForLdtRecovery));
}

TEST_F(TimerCtrlTest, must_reset_timer_by_id)
{
    mTimerIdDurationMap.insert({TimerId::WaitForLdtRecovery, mWaitTime});
    ASSERT_TRUE(mTimerCtrl.resetTimer(TimerId::WaitForLdtRecovery));
}

TEST_F(TimerCtrlTest, must_successfully_reset_timer_on_second_call)
{
    mTimerIdDurationMap.insert({TimerId::WaitForLdtRecovery, mWaitTime});
    ASSERT_TRUE(mTimerCtrl.resetTimer(TimerId::WaitForLdtRecovery));
    ASSERT_TRUE(mTimerCtrl.resetTimer(TimerId::WaitForLdtRecovery));
}

TEST_F(TimerCtrlTest, must_successfully_reset_timer_with_timeDuration_on_second_call)
{
    mTimerIdDurationMap.insert({TimerId::WaitForLdtRecovery, mWaitTime});
    ASSERT_TRUE(mTimerCtrl.resetTimer(TimerId::WaitForLdtRecovery, mWaitTime));
    ASSERT_TRUE(mTimerCtrl.resetTimer(TimerId::WaitForLdtRecovery, mWaitTime));
}

TEST_F(TimerCtrlTest, must_reset_timer_with_timeDuration)
{
    mTimerIdDurationMap.insert({TimerId::WaitForLdtRecovery, mWaitTime});
    ASSERT_TRUE(mTimerCtrl.resetTimer(TimerId::WaitForLdtRecovery, mWaitTime));
}

TEST_F(TimerCtrlTest, must_stop_timer_with_timeDuration)
{
    EXPECT_CALL(mTimeoutReceiver, onTimeout(TimerId::WaitForValidDataFromLdt)).Times(0);
    mTimerIdDurationMap.insert({TimerId::WaitForValidDataFromLdt, mWaitTime});
    mTimerCtrl.startTimer(TimerId::WaitForValidDataFromLdt, mWaitTime);
    mTimerCtrl.stopTimerRequest(TimerId::WaitForValidDataFromLdt);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
