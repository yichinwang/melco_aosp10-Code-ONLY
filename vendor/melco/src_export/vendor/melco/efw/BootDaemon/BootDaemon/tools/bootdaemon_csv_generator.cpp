/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootDaemonLog.h"
#include "Log.h"

#include <iostream>

int main()
{
    using com::mitsubishielectric::ahu::bootdaemon::impl::InitializeLogMessages;
    InitializeLogMessages();

    using ::com::mitsubishielectric::ahu::bootdaemon::impl::LogFuncId::BOOTD;
    using ::com::mitsubishielectric::ahu::common::DumpToCsvConfig;
    DumpToCsvConfig(BOOTD, std::cout);

    using com::mitsubishielectric::ahu::bootdaemon::impl::TerminateLogMessages;
    TerminateLogMessages();

    return 0;
}
