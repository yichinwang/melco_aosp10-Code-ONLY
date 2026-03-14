/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ExtendedVehicleConfigFactory.h"
#include "FileSys.h"
#include "ImplDataManager.h"
#include "OSFileSystemAdapter/LinuxFileSystemAdapter.h"
#include "VehicleConfigReaderInternal.h"
#include "VehicleConfigWriterInternal.h"
#include "libVehicleConfigInternal.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {
namespace impl {

std::unique_ptr<VehicleConfigReaderInternal> ExtendedVehicleConfigFactory::createReader(
    const std::string& confPath,
    const std::string& defConfPath)
{
    auto fileSys = std::make_shared<impl::FileSys>(std::make_shared<LinuxFileSystemAdapter>());
    auto dataManager = std::make_unique<impl::ImplDataManager>(fileSys, confPath, defConfPath);
    auto vehicleConfigReader =
        std::make_unique<impl::VehicleConfigReaderInternal>(std::move(dataManager));
    return vehicleConfigReader;
}

std::unique_ptr<VehicleConfigWriterInternal> ExtendedVehicleConfigFactory::createWriter(
    const std::string& confPath,
    const std::string& defConfPath)
{
    auto fileSys = std::make_shared<impl::FileSys>(std::make_shared<LinuxFileSystemAdapter>());
    auto dataManager = std::make_unique<impl::ImplDataManager>(fileSys, confPath, defConfPath);
    auto vehicleConfigWriter =
        std::make_unique<impl::VehicleConfigWriterInternal>(std::move(dataManager));
    return vehicleConfigWriter;
}

}  // namespace impl
}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
