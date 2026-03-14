/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "extnetdlog.h"
#include "memallocrestriction.h"
#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extnetservice {
namespace test {

TEST(ExtNetDLog, LogFunctions)
{
    InitializeExtNetDLogMessages();
    TerminateExtNetDLogMessages();
}

TEST(ExtNetD, MemoryShortageLogTest)
{
    EXPECT_NO_DEATH([]() {
        std::vector<char> long_msg(2_MB, '\0');
        long_msg[long_msg.size() - 1] = '\0';
        MemAllocRestriction shortage(1_MB);
        writeDebugLogcat(IoctlCmd_SetIoctl_ExceptionCaught, long_msg.data());
    });
}

}  // namespace test
}  // namespace extnetservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
