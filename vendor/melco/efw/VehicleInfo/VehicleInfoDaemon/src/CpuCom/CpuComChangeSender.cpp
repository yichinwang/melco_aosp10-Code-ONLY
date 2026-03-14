/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComChangeSender.h"

#include "CpuComCommands.h"

#include <VehicleInfoDaemonLog.h>

#include <Formater.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

CpuComChangeSender::CpuComChangeSender(std::shared_ptr<cpucom::ICpuCom> cpuCom)
    : mCpuCom{cpuCom}
{
}

void CpuComChangeSender::send(const std::vector<uint8_t>& data)
{
    if (mCpuCom) {
        mCpuCom->send(CHANGE_REQUEST, data);

        MLOGI(LogFuncId::VID, LogId::CpuComChangeSender_sendDataToCpuCom, CHANGE_REQUEST.first,
              CHANGE_REQUEST.second, common::formatCollection(data).c_str());
    }
    else {
        MLOGW(LogFuncId::VID, LogId::CpuComChangeSender_nullptrCpuCom);
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
