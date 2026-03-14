/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DAuthDaemonLog.h"
#include "LibDAuthLog.h"
#include <iostream>

int main(int argc, char**)
{
    using com::mitsubishielectric::ahu::common::DumpToCsvConfig;

    if (argc > 1)
    {
        using namespace com::mitsubishielectric::ahu::dauthlib;
        InitializeLibDAuthLogMessages();
        DumpToCsvConfig(LogFuncId::DAUTH_LIB, std::cout);
        TerminateLibDAuthLogMessages();
    }
    else
    {
        using namespace com::mitsubishielectric::ahu::dauth;
        InitializeDAuthDaemonLogMessages();
        DumpToCsvConfig(LogFuncId::DAUTH, std::cout);
        TerminateDAuthDaemonLogMessages();
    }

    return 0;
}
