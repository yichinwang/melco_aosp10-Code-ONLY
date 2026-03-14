/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LibTouchMonitorLog.h"
#include "Log.h"

#include <iostream>

using namespace com::mitsubishielectric::ahu::touchmonitordaemon;

int main()
{
    initLogMessages();

    using ::com::mitsubishielectric::ahu::common::DumpToCsvConfig;

    DumpToCsvConfig(FuncId::LIBTM_ID, std::cout);

    terminateLogMessages();

    return 0;
}
