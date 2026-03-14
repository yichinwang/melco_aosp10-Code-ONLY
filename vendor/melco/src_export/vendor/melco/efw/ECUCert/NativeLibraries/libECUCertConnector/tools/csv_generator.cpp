/**
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ECUCertConnectorLog.h"
#include <iostream>

int main(void)
{
    using com::mitsubishielectric::ahu::common::DumpToCsvConfig;
    using namespace com::mitsubishielectric::ahu::libecucertconnector;

    InitializeECUCertLibLogMessages();
    DumpToCsvConfig(LogFuncId::ECUCERT_LIB, std::cout);
    TerminateECUCertLibLogMessages();

    return 0;
}
