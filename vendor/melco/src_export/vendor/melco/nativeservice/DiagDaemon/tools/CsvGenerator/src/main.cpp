/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "logs/DiagDaemonLog.h"

#include <iostream>

using namespace com::mitsubishielectric::ahu::diagdaemon;
using com::mitsubishielectric::ahu::common::FunctionID;

int main()
{
    InitializeDiagLogMessages();
    DumpToCsvConfig(FunctionID::diag_daemon, std::cout);
    TerminateDiagLogMessages();
    return 0;
}
