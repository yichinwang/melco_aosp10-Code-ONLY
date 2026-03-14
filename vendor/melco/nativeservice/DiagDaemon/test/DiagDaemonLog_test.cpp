/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DiagDaemonLog.h"
#include "gtest/gtest.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace diagdaemon {

TEST(DiagDaemonLog, MRL_3066_UT_006)
{
    InitializeDiagLogMessages();
    // EXPECT_TRUE(common::test_flag);
}
TEST(DiagDaemonLog, MRL_3066_UT_007)
{
    TerminateDiagLogMessages();
    // EXPECT_TRUE(common::test_flag);
}

}  // namespace diagdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
