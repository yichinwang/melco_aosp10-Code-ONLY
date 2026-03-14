/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LargeDataTransDaemonLogs.h"
#include "Log.h"

#include <iostream>

int main()
{
    using com::mitsubishielectric::ahu::largedatatrans::daemon::InitializeLargeDataTransLogMessages;
    InitializeLargeDataTransLogMessages();

    using ::com::mitsubishielectric::ahu::common::DumpToCsvConfig;
    const auto LDTD = com::mitsubishielectric::ahu::common::FunctionID::largedatatrans_daemon;
    DumpToCsvConfig(LDTD, std::cout);

    using com::mitsubishielectric::ahu::largedatatrans::daemon::TerminateLargeDataTransLogMessages;
    TerminateLargeDataTransLogMessages();

    return 0;
}
