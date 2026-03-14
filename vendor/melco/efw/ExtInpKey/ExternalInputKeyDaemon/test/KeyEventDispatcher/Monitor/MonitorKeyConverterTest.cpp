/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MonitorKeyConverter.h"

#include <gtest/gtest.h>
#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

class MonitorKeyConverterTest : public ::testing::Test {
protected:
    MonitorKeyConverterTest()
        : mMonitorKeyConverter(std::make_unique<MonitorKeyConverter>())
    {
    }

    std::unique_ptr<MonitorKeyConverter> mMonitorKeyConverter;
};

TEST_F(MonitorKeyConverterTest, KeyUniqueIdToMonitorEKeySuccess)
{
    const KeyUniqueId keyUniqueId = KeyUniqueId::BROWSE_ENTER;
    const EKey expectedKey = BROWSE_ENTER;
    EKey actualKey;

    EXPECT_TRUE(mMonitorKeyConverter->keyUniqueIdToMonitorEKey(keyUniqueId, actualKey));
    EXPECT_EQ(actualKey, expectedKey);
}

TEST_F(MonitorKeyConverterTest, KeyUniqueIdToMonitorEKeyFail)
{
    const KeyUniqueId keyUniqueId = static_cast<KeyUniqueId>(-1);
    EKey actualKey;

    EXPECT_FALSE(mMonitorKeyConverter->keyUniqueIdToMonitorEKey(keyUniqueId, actualKey));
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
