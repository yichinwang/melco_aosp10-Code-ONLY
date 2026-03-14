/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleConfigWriter.h"

#include "Error.h"
#include "Log.h"
#include "libVehicleConfig.h"

#include "Executors.h"
#include "IExecutor.h"
#include "Socket.h"
#include "VehicleConfigLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {

std::unique_ptr<IVehicleConfigWriter> IVehicleConfigWriter::create()
{
    auto socket = std::make_unique<common::Socket>();
    auto messenger = std::make_unique<common::Messenger<impl::VehicleConfigMessageID>>(
        "vehicleconfig", std::move(socket),
        std::make_unique<common::PausableSingleThreadExecutor>(),
        std::make_unique<common::SingleThreadExecutor>(), true);

    auto messengerWrapper = std::make_unique<impl::MessengerWrapper>(std::move(messenger));
    return std::make_unique<impl::VehicleConfigWriter<impl::MessengerWrapper>>(
        std::move(messengerWrapper));
}

}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
