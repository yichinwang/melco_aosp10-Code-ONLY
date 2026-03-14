/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <LibBootdLog.h>
#include <Log.h>

#include <iostream>

int main()
{
    using com::mitsubishielectric::ahu::bootdaemon::lib::InitializeLogMessages;
    InitializeLogMessages();

    using ::com::mitsubishielectric::ahu::bootdaemon::lib::LogFuncId::BOOTDL;
    using ::com::mitsubishielectric::ahu::common::DumpToCsvConfig;
    DumpToCsvConfig(BOOTDL, std::cout);

    using com::mitsubishielectric::ahu::bootdaemon::lib::TerminateLogMessages;
    TerminateLogMessages();

    return 0;
}
