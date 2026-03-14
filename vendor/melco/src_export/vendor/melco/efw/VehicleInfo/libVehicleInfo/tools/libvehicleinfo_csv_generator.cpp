/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Log.h"
#include "libVehicleInfoLog.h"

#include <iostream>

int main()
{
    using com::mitsubishielectric::ahu::vehicleinfo::InitializeLibVehicleInfoLogMessages;
    InitializeLibVehicleInfoLogMessages();

    using ::com::mitsubishielectric::ahu::common::DumpToCsvConfig;
    using ::com::mitsubishielectric::ahu::vehicleinfo::LogFuncId::VIL;
    DumpToCsvConfig(VIL, std::cout);

    using com::mitsubishielectric::ahu::vehicleinfo::TerminateLibVehicleInfoLogMessages;
    TerminateLibVehicleInfoLogMessages();

    return 0;
}
