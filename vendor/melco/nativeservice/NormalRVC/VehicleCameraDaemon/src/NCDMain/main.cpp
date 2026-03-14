/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#ifndef _TEST_

#include <binder/IPCThreadState.h>
#include <binder/ProcessState.h>

#include "INCD.h"
#include "Log/RvcmI2cLog.h"
#include "Log/VehicleCameraDaemonLog.h"

#include "Base/FileWrapper/FileWrapperFactory.h"
#include "LibVehiclePwrLog.h"
#include "ais_log.h"
#include "libCpuCom.h"
#include "libMelcoCommon.h"
#include "libVehicleConfig.h"
#include "qcarcam.h"

using android::IPCThreadState;
using android::ProcessState;
using android::sp;
using namespace com::mitsubishielectric::ahu::normalrvc;

int main()
{
    ProcessState::initWithDriver("/dev/binder");
    char p_name[] = "qcarcam_ncd";
    ais_log_init(NULL, p_name);
    qcarcam_switch_to_logcat();
    com::mitsubishielectric::ahu::common::InitializeCommonLogMessages();
    com::mitsubishielectric::ahu::cpucom::InitializeLibCpuComLogMessages();
    com::mitsubishielectric::ahu::vehicleconfig::InitializeLibVehicleConfigLogMessages();
    com::mitsubishielectric::ahu::vehiclepwrmgr::lib::InitializeLibVehiclePwrLogMessages();
    InitializeRvcmI2cLog();
    InitializeVehicleCameraLogMessages();
    MLOGD(LogFuncId::NRVC, LogId::main_main);
    LogHash();

    sp<ProcessState> proc(ProcessState::self());
    ProcessState::self()->startThreadPool();
    MLOGD(LogFuncId::NRVC, LogId::main_startThreadPool);
    FileWrapperFactory fileWrapperFactory;

    if (auto serviceFacade = INCD::createNCD(fileWrapperFactory)) {
        IPCThreadState::self()->joinThreadPool();
        MLOGD(LogFuncId::NRVC, LogId::main_CameraService);
        serviceFacade->cleanUp();
    }
    else {
        MLOGE(LogFuncId::NRVC, LogId::main_facade_creation_failed);
    }

    TerminateVehicleCameraLogMessages();
    TerminateRvcmI2cLog();
    com::mitsubishielectric::ahu::vehiclepwrmgr::lib::TerminateLibVehiclePwrLogMessages();
    com::mitsubishielectric::ahu::vehicleconfig::TerminateLibVehicleConfigLogMessages();
    com::mitsubishielectric::ahu::cpucom::TerminateLibCpuComLogMessages();
    com::mitsubishielectric::ahu::common::TerminateCommonLogMessages();

    return 0;
}

#endif
