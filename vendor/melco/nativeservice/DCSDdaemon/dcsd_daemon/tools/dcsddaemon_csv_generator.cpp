/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Log.h"
#include "debug_logger.h"
#include <iostream>

int main()
{
    using com::mitsubishielectric::ahu::dcsd_daemon::log::initializeCommonLogdog;
    initializeCommonLogdog();

    using ::com::mitsubishielectric::ahu::common::DumpToCsvConfig;
    using ::com::mitsubishielectric::ahu::dcsd_daemon::log::id;
    DumpToCsvConfig(id, std::cout);

    using com::mitsubishielectric::ahu::dcsd_daemon::log::terminateCommonLogdog;
    terminateCommonLogdog();

    return 0;
}
