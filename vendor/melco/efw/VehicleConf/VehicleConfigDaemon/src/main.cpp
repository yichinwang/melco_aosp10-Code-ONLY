/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Executors.h"
#include "IExecutor.h"
#include "Log.h"
#include "libMelcoCommon.h"

#include "FileSys.h"
#include "IDataManager.h"
#include "OSFileSystemAdapter/LinuxFileSystemAdapter.h"
#include "libVehicleConfigInternal.h"

#include "VehicleConfigReaderInternal.h"
#include "VehicleConfigWriterInternal.h"

#include "VehicleConfigDaemon.h"
#include "VehicleConfigMessageID.h"
#include "VehicleConfigMessageServer.h"

#include <cutils/properties.h>
#include <memory>
#include <string>
#include <unordered_set>

namespace common = com::mitsubishielectric::ahu::common;
namespace vehicleconfig = com::mitsubishielectric::ahu::vehicleconfig;

using com::mitsubishielectric::ahu::vehicleconfig::impl::LinuxFileSystemAdapter;

int main()
{
    common::InitializeCommonLogMessages();
    vehicleconfig::impl::InitializeLibVehicleConfigInternalLogMessages();

    std::unique_ptr<common::IExecutor> incomingExecutor =
        std::make_unique<common::SingleThreadExecutor>();
    std::unique_ptr<common::IExecutor> outcomingExecutor =
        std::make_unique<common::SingleThreadExecutor>();

    auto onStarted = []() {
        MLOGI(common::FunctionID::vc_daemon, vehicleconfig::impl::LogID::DaemonStarted);
        property_set("vendor.vcd", "running");
    };
    auto messageServer = std::make_unique<vehicleconfig::impl::VehicleConfigMessageServer>(
        "vehicleconfig", std::unordered_set<std::string>{"u:r:vehicleconfigservice_app:s0"},
        std::move(incomingExecutor), std::move(outcomingExecutor), onStarted);

    // TODO: FileSys should be reworked to be a stateless thread-safe wrapper around system
    // functions.
    //       ImplDataManager should be revised - it should be possible to use a single instance
    //       of ImplDataManager for reader and writer.
    auto fileSys1 =
        std::make_shared<vehicleconfig::impl::FileSys>(std::make_shared<LinuxFileSystemAdapter>());
    auto dataManager1 = vehicleconfig::impl::IDataManager::create(
        fileSys1, vehicleconfig::impl::VCP, vehicleconfig::impl::DVCP);
    auto reader =
        std::make_unique<vehicleconfig::impl::VehicleConfigReaderInternal>(std::move(dataManager1));

    auto fileSys2 =
        std::make_shared<vehicleconfig::impl::FileSys>(std::make_shared<LinuxFileSystemAdapter>());
    auto dataManager2 = vehicleconfig::impl::IDataManager::create(
        fileSys2, vehicleconfig::impl::VCP, vehicleconfig::impl::DVCP);
    auto writer =
        std::make_unique<vehicleconfig::impl::VehicleConfigWriterInternal>(std::move(dataManager2));

    vehicleconfig::impl::VehicleConfigDaemon daemon{std::move(messageServer), std::move(reader),
                                                    std::move(writer)};
    daemon.start();

    MLOGI(common::FunctionID::vc_daemon, vehicleconfig::impl::LogID::DaemonStopped);
    property_set("vendor.vcd", "");
    vehicleconfig::impl::TerminateLibVehicleConfigInternalLogMessages();
    common::TerminateCommonLogMessages();
    return 0;
}
