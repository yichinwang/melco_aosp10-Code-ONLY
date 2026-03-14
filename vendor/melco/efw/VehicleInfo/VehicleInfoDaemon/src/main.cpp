/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleInfoDaemon.h"

#include <VehicleInfoDaemonLog.h>

#include <LibVehiclePwrLog.h>
#include <libCpuCom.h>
#include <libMelcoCommon.h>
#include <libVehicleConfig.h>

namespace vic = com::mitsubishielectric::ahu::common;
namespace vil = com::mitsubishielectric::ahu::vehiclepwrmgr::lib;
namespace vid = com::mitsubishielectric::ahu::vehicleinfo::impl;
namespace cpucom = com::mitsubishielectric::ahu::cpucom;
namespace vconf = com::mitsubishielectric::ahu::vehicleconfig;

void InitializeLogMessages()
{
    vic::InitializeCommonLogMessages();
    vil::InitializeLibVehiclePwrLogMessages();
    vid::InitializeVehicleInfoDaemonLogMessages();
    cpucom::InitializeLibCpuComLogMessages();
    vconf::InitializeLibVehicleConfigLogMessages();
}

void TerminateLogMessages()
{
    vconf::TerminateLibVehicleConfigLogMessages();
    cpucom::TerminateLibCpuComLogMessages();
    vid::TerminateVehicleInfoDaemonLogMessages();
    vil::TerminateLibVehiclePwrLogMessages();
    vic::TerminateCommonLogMessages();
}

int main()
{
    InitializeLogMessages();
    vid::VehicleInfoDaemon vehicleInfoDaemon;
    vehicleInfoDaemon.start();
    TerminateLogMessages();
    return 0;
}
