/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DTCNotificationSender.h"
#include "CpuComInteraction/CpuComInteractionConstants.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

DTCNotificationSender::DTCNotificationSender(ICpuComClient& cpuComClient)
    : mCpuComClient{cpuComClient}
{
}

bool DTCNotificationSender::sendDTCNotification(DtcCode dtcCode, EDTCStatus status)
{
    bool ret = true;

    if (dtcCode.isValid()) {
        MLOGD(LogFuncId::NRVC, LogId::DTCNotificationSender_sendDTCNotification_DTC,
              dtcCode.getHigh(), dtcCode.getMiddle(), dtcCode.getLow(),
              static_cast<uint8_t>(status));
        std::vector<uint8_t> payload{dtcCode.getHigh(), dtcCode.getMiddle(), dtcCode.getLow(),
                                     static_cast<uint8_t>(status)};
        if (!mCpuComClient.sendCommand(DTC_NOTIFICATION, payload)) {
            MLOGW(LogFuncId::NRVC,
                  LogId::DTCNotificationSender_sendDTCNotification_FailedToSendDTC);
            ret = false;
        }
    }
    else {
        ret = false;
    }

    return ret;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
