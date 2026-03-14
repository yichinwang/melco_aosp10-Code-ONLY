/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DiagDaemonLog.h"
#include "DtcManager.h"
#include "libCpuCom.h"
#include "libMelcoCommon.h"
#include <cstdlib>

namespace diagdaemon = com::mitsubishielectric::ahu::diagdaemon;
namespace cpucom = com::mitsubishielectric::ahu::cpucom;
namespace common = com::mitsubishielectric::ahu::common;

int main(void)
{
    common::InitializeCommonLogMessages();
    cpucom::InitializeLibCpuComLogMessages();
    diagdaemon::InitializeDiagLogMessages();
    std::shared_ptr<diagdaemon::DtcManager> dtcDaemon = diagdaemon::DtcManager::create();
    dtcDaemon->initialize();

    dtcDaemon->terminate();
    diagdaemon::TerminateDiagLogMessages();
    cpucom::TerminateLibCpuComLogMessages();
    common::TerminateCommonLogMessages();
    exit(EXIT_SUCCESS);
}
