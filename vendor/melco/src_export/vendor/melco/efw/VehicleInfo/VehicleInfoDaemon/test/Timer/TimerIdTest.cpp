/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TimerId.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

TEST(TimerIdTest, timer_id_to_string_return_value)
{
    EXPECT_EQ(timerIdToString(TimerId::InvalidId), "InvalidId");
    EXPECT_EQ(timerIdToString(TimerId::WaitBeforeRepeatInfoStateDataRequest),
              "WaitBeforeRepeatInfoStateDataRequest");
    EXPECT_EQ(timerIdToString(TimerId::WaitForLdtRecovery), "WaitForLdtRecovery");
    EXPECT_EQ(timerIdToString(TimerId::WaitBeforeRestoreLdtCommunication),
              "WaitBeforeRestoreLdtCommunication");
    EXPECT_EQ(timerIdToString(TimerId::WaitForCyclicDataRecv), "WaitForCyclicDataRecv");
    EXPECT_EQ(timerIdToString(TimerId::WaitForSetRequestResponse), "WaitForSetRequestResponse");
    EXPECT_EQ(timerIdToString(TimerId::WaitBeforeRepeatSetRequest), "WaitBeforeRepeatSetRequest");
    EXPECT_EQ(timerIdToString(TimerId::WaitBeforeResendReceiveStartRequest),
              "WaitBeforeResendReceiveStartRequest");
    EXPECT_EQ(timerIdToString(TimerId::WaitForValidDataFromLdt), "WaitForValidDataFromLdt");
}

TEST(TimerIdTest, timer_id_to_string_return_error)
{
    const char* result = timerIdToString(static_cast<TimerId>(-1));

    EXPECT_EQ(result, "UNKNOWN_TIMER_ID");
}

TEST(TimerIdTest, timer_id_is_valid_timer_id_map) { EXPECT_TRUE(isValidTimerIdMap()); }

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com