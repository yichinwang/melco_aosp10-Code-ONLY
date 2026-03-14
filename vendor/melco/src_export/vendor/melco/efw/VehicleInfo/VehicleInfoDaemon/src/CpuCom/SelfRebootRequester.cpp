/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SelfRebootRequester.h"

#include "CpuComCommands.h"
#include "VehicleInfoDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

SelfRebootRequester::SelfRebootRequester(std::shared_ptr<cpucom::ICpuCom> cpuCom)
    : mCpuCom{cpuCom}
{
}

void SelfRebootRequester::requestSelfReboot()
{
    MLOGI(LogFuncId::VID, LogId::SelfRebootRequester_requestSelfReboot);

    if (mCpuCom) {
        const uint8_t dataTypeSelfReboot = 10;
        const uint8_t dataValueHigh = 0;
        const uint8_t dataValueLow = 1;

        mCpuCom->send(MAIN_STATUS_CHANGE_NOTIFICATION,
                      {dataTypeSelfReboot, dataValueHigh, dataValueLow});
    }
    else {
        MLOGW(LogFuncId::VID,
              LogId::SelfRebootRequester_requestSelfReboot_CpuCom_is_not_initialized);
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
