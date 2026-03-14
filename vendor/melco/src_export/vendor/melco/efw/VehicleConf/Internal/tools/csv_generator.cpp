/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Log.h"
#include "libVehicleConfigInternal.h"

#include <iostream>

int main()
{
    using com::mitsubishielectric::ahu::vehicleconfig::impl::
        InitializeLibVehicleConfigInternalLogMessages;
    InitializeLibVehicleConfigInternalLogMessages();

    using com::mitsubishielectric::ahu::common::DumpToCsvConfig;
    using com::mitsubishielectric::ahu::common::vc_daemon;
    DumpToCsvConfig(vc_daemon, std::cout);

    using com::mitsubishielectric::ahu::vehicleconfig::impl::
        TerminateLibVehicleConfigInternalLogMessages;
    TerminateLibVehicleConfigInternalLogMessages();

    return 0;
}
