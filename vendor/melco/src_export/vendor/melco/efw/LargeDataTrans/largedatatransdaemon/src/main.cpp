/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LargeDataTransDaemon.h"
#include "LargeDataTransDaemonLogs.h"
#include "Log.h"

#include "libCpuCom.h"
#include "libMelcoCommon.h"

#include "Executors.h"
#include "Internal.h"

using namespace com::mitsubishielectric::ahu;
using namespace com::mitsubishielectric::ahu::largedatatrans;

int main()
{
    common::InitializeCommonLogMessages();
    cpucom::InitializeLibCpuComLogMessages();
    daemon::InitializeLargeDataTransLogMessages();

    auto onStarted = [] {
        MLOGD(common::FunctionID::largedatatrans_daemon, daemon::LogID::DaemonStarted);
    };
    auto onStopped = [] {
        MLOGD(common::FunctionID::largedatatrans_daemon, daemon::LogID::DaemonStopped);
    };

    auto incomingExecutor = std::make_unique<common::SingleThreadExecutor>();
    auto outcomingExecutor = std::make_unique<common::SingleThreadExecutor>();
    auto messageServer = std::make_unique<LargeDataTransDaemon::MessageServer>(
        impl::kLargeDataTransferSocketName, std::move(incomingExecutor),
        std::move(outcomingExecutor), onStarted, onStopped);

    LargeDataTransDaemon daemon(std::move(messageServer));
    daemon.start();

    daemon::TerminateLargeDataTransLogMessages();
    cpucom::TerminateLibCpuComLogMessages();
    common::TerminateCommonLogMessages();
    return 0;
}
