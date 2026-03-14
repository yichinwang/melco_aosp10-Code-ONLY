/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Log.h"
#include "LogEncLog.h"

#include <iostream>

using namespace com::mitsubishielectric::ahu::common;
using namespace com::mitsubishielectric::ahu::logenc;

int main()
{
    InitializeLogEncLogMessages();
    DumpToCsvConfig(sec_log_enc, std::cout);
    TerminateLogEncLogMessages();

    return 0;
}
