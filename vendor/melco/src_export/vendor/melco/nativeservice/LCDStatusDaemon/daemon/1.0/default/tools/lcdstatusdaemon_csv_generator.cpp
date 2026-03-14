/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LcdStatusDaemonLog.h"
#include "Log.h"

#include <iostream>

using namespace com::mitsubishielectric::ahu::appservice::lcdstatus::daemon::V1_0::implementation;
using ::com::mitsubishielectric::ahu::common::DumpToCsvConfig;

int main()
{
    initLogMessages();

    DumpToCsvConfig(LCDSD_FUNC_ID, std::cout);

    terminateLogMessages();

    return 0;
}