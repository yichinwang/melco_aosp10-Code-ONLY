/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MessageServer.h"

#include "Executors.h"
#include "ExternalInputKeyDaemon.h"
#include "ExternalInputKeyDaemonLog.h"
#include "libCpuCom.h"
#include "libMelcoCommon.h"
#include "libVehicleConfig.h"
#include "messenger/MessageServer.h"

#include "ConfigProvider/ConfigProvider.h"
#include "CpuCom.h"
#include "ExternalInputKeyDaemon.h"
#include "IVehicleConfigReader.h"
#include "KeyConverter/KeyConverter.h"
#include "KeyStateManager.h"
#include "KeyStateParser.h"
#include "KeyTimerManager.h"

#include <string>
#include <unordered_set>

using namespace com::mitsubishielectric::ahu;
using namespace com::mitsubishielectric::ahu::extinpkey;
using namespace com::mitsubishielectric::ahu::extinpkey::impl;

int main(void)
{
    common::InitializeCommonLogMessages();
    cpucom::InitializeLibCpuComLogMessages();
    vehicleconfig::InitializeLibVehicleConfigLogMessages();
    extinpkey::impl::InitializeExternalInputKeyLogMessages();

    using common::SingleThreadExecutor;
    auto eventExecutor = std::make_unique<SingleThreadExecutor>();

    auto messageServer{std::make_unique<MessageServer>()};

    auto configReader = vehicleconfig::IVehicleConfigReader::create();

    auto keyStateManager = std::make_unique<KeyStateManager>(cpucom::v2::ICpuCom::create());

    auto keyTimerManager = std::make_unique<KeyTimerManager>();

    auto configProvider = std::make_unique<ConfigProvider>(*configReader);

    ExternalInputKeyDaemon daemon(std::move(messageServer), std::move(eventExecutor),
                                  std::move(keyStateManager), std::move(keyTimerManager),
                                  std::move(configProvider));
    daemon.start();

    extinpkey::impl::TerminateExternalInputKeyLogMessages();
    vehicleconfig::TerminateLibVehicleConfigLogMessages();
    cpucom::TerminateLibCpuComLogMessages();
    common::TerminateCommonLogMessages();
    exit(EXIT_SUCCESS);
}
