/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Log.h"
#include "MelcoCertProviderLog.h"
#include <iostream>

using namespace com::mitsubishielectric::ahu::common;
using namespace com::mitsubishielectric::ahu::mcp;


int main()
{
    InitializeMcpLogMessages();
    DumpToCsvConfig(sec_pki_certprovider_lib, std::cout);
    TerminateMcpLogMessages();
    return 0;
}
