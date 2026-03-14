/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyHMIDaemonLog.h"
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace impl {

TEST(Early_HMI_Daemon_Log, InitializeLogMessages)
{
    InitializeLogMessages();
    // TODO : add function validation
}

TEST(Early_HMI_Daemon_Log, TerminateLogMessages)
{
    InitializeLogMessages();
    TerminateLogMessages();
    // TODO : add function validation
}

}  // namespace impl
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
