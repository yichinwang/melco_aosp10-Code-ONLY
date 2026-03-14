/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "Log.h"
#include "Log/VehicleCameraDaemonLog.h"

#include <iostream>

int main()
{
    using ::com::mitsubishielectric::ahu::normalrvc::InitializeVehicleCameraLogMessages;
    InitializeVehicleCameraLogMessages();

    using ::com::mitsubishielectric::ahu::common::DumpToCsvConfig;
    using ::com::mitsubishielectric::ahu::normalrvc::LogFuncId::NRVC;
    DumpToCsvConfig(NRVC, std::cout);

    using ::com::mitsubishielectric::ahu::normalrvc::TerminateVehicleCameraLogMessages;
    TerminateVehicleCameraLogMessages();

    return 0;
}
