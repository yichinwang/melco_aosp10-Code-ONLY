/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ECUCertLog.h"
#include <iostream>

using com::mitsubishielectric::ahu::common::DumpToCsvConfig;
using namespace com::mitsubishielectric::ahu::ecucert;

int main()
{
    InitializeECUCertLogMessages();
    DumpToCsvConfig(ecucert_daemon, std::cout);
    TerminateECUCertLogMessages();

    return 0;
}
