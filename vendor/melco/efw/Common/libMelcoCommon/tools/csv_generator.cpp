/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Log.h"
#include "libMelcoCommon.h"

#include <iostream>

int main()
{
    using com::mitsubishielectric::ahu::common::InitializeCommonLogMessages;
    InitializeCommonLogMessages();

    using com::mitsubishielectric::ahu::common::DumpToCsvConfig;
    using com::mitsubishielectric::ahu::common::FunctionID::common_lib;
    DumpToCsvConfig(common_lib, std::cout);

    using com::mitsubishielectric::ahu::common::TerminateCommonLogMessages;
    TerminateCommonLogMessages();

    return 0;
}
