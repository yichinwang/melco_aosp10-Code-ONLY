/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Log.h"
#include "libLargeDataTrans.h"

#include <iostream>

int main()
{
    using com::mitsubishielectric::ahu::largedatatrans::InitializeLibLargeDataTransLogMessages;
    InitializeLibLargeDataTransLogMessages();

    using ::com::mitsubishielectric::ahu::common::DumpToCsvConfig;
    const auto LDTL = com::mitsubishielectric::ahu::common::FunctionID::largedatatrans_lib;
    DumpToCsvConfig(LDTL, std::cout);

    using com::mitsubishielectric::ahu::largedatatrans::TerminateLibLargeDataTransLogMessages;
    TerminateLibLargeDataTransLogMessages();

    return 0;
}
