/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Log.h"
#include "libVehicleConfig.h"

#include <iostream>

int main()
{
    using com::mitsubishielectric::ahu::vehicleconfig::InitializeLibVehicleConfigLogMessages;
    InitializeLibVehicleConfigLogMessages();

    using com::mitsubishielectric::ahu::common::DumpToCsvConfig;
    using com::mitsubishielectric::ahu::common::vc_lib;
    DumpToCsvConfig(vc_lib, std::cout);

    using com::mitsubishielectric::ahu::vehicleconfig::TerminateLibVehicleConfigLogMessages;
    TerminateLibVehicleConfigLogMessages();

    return 0;
}
