/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <Formater.h>  // LOG
#include <memory>
#include <sstream>  // LOG

#include "CpuComCommands.h"
#include "VehicleInfoCpuComRequest.h"
#include <CpuCommand.h>
#include <VehicleInfoDaemonLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

VehicleInfoCpuComRequest::VehicleInfoCpuComRequest(std::shared_ptr<cpucom::ICpuCom> cpuCom)
    : mICpuCom(cpuCom)
{
}

void VehicleInfoCpuComRequest::vehicleInfoStateDataRequest()
{
    MLOGD(LogFuncId::VID, LogId::VehicleInfoCpuComRequest_vehicleInfoStateDataRequest,
          STATE_DATA_RECEIVE_START_REQUEST.first, STATE_DATA_RECEIVE_START_REQUEST.second);

    mICpuCom->send(STATE_DATA_RECEIVE_START_REQUEST, {});
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
