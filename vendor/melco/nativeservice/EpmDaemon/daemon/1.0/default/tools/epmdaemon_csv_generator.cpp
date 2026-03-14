/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EpmdLog.h"
#include "Log.h"

#include <iostream>

using namespace com::mitsubishielectric::ahu::appservice::epm::daemon::V1_0::implementation;

int main()
{
    initLogMessages();

    using ::com::mitsubishielectric::ahu::common::DumpToCsvConfig;
    DumpToCsvConfig(EPMD_FUNC_ID, std::cout);

    terminateLogMessages();

    return 0;
}
