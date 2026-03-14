/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleInfoClient.h"

#include <IVehicleInfoClient.h>
#include <libVehicleInfoLog.h>

#include <Socket.h>

using namespace com::mitsubishielectric::ahu::vehicleinfo;
using namespace com::mitsubishielectric::ahu::vehicleinfo::lib;

using Socket = com::mitsubishielectric::ahu::common::Socket;

std::unique_ptr<IVehicleInfoClient> IVehicleInfoClient::create()
{
    MLOGI(LogFuncId::VIL, LogId::IVehicleInfoClient_create);
    return std::unique_ptr<IVehicleInfoClient>(new (std::nothrow) VehicleInfoClient(std::make_unique<Socket>()));
}
