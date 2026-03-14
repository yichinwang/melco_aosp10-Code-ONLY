/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Keys.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {

TEST(KeysTest, must_return_false_if_not_monitored_key_requested)
{
    EXPECT_FALSE(isKeyMonitoredOnly(EKey::BROWSE_ENTER));
}

TEST(KeysTest, must_return_false_if_monitored_key_requested)
{
    EXPECT_TRUE(isKeyMonitoredOnly(EKey::STEERING_WHEEL_MUTE));
}

TEST(KeysTest, must_return_correct_key_event_str)
{
    std::string expectedEvent{"RELEASE_EVENT"};
    EXPECT_EQ(eKeyEventToStr(RELEASE_EVENT), expectedEvent);
}

TEST(KeysTest, must_return_unknown_event_str)
{
    std::string expectedEvent{"UNKNOWN"};
    EXPECT_EQ(eKeyEventToStr(static_cast<EKeyEvent>(123)), expectedEvent);
}

}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
