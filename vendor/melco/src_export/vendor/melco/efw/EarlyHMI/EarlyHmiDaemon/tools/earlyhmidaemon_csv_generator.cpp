/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "EarlyHMIDaemonLog.h"
#include "Log.h"

#include <iostream>

int main()
{
    using ::com::mitsubishielectric::ahu::earlyhmi::impl::InitializeLogMessages;
    InitializeLogMessages();

    using ::com::mitsubishielectric::ahu::common::DumpToCsvConfig;
    using ::com::mitsubishielectric::ahu::earlyhmi::impl::LogFuncId::EARLYHMI;
    DumpToCsvConfig(EARLYHMI, std::cout);

    using ::com::mitsubishielectric::ahu::earlyhmi::impl::TerminateLogMessages;
    TerminateLogMessages();

    return 0;
}
