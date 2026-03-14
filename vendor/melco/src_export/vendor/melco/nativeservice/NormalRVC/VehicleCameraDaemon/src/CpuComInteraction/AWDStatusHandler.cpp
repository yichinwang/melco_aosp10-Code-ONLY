/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AWDStatusHandler.h"
#include "Base/CameraDaemonConstants.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

const common::CpuCommand& AWDStatusHandler::getCommand() const { return AWD_STATUS_NOTIFICATION; }

const common::CpuCommand& AWDStatusHandler::getRequestCommand() const { return AWD_STATUS_REQUEST; }

bool AWDStatusHandler::process(const std::vector<uint8_t>& payload)
{
    bool status{true};

    if (payload.size() < AWD_STATUS_DATA_SIZE) {
        status = false;
    }
    else {
        uint8_t readData = payload[AWD_STATUS_DATA_INDEX];

        EAWDStatus awdStatusValue = static_cast<EAWDStatus>(readData);
        switch (awdStatusValue) {
        case EAWDStatus::SH_IPG:
        case EAWDStatus::LO_4:
        case EAWDStatus::HI_4:
        case EAWDStatus::WD_2:
        case EAWDStatus::NEUTRAL:
        case EAWDStatus::SYNC_IPG:
        case EAWDStatus::WD_LOCK_4:
        case EAWDStatus::SNA:
            if (awdStatusValue != mAWDStatus) {
                mAWDStatus = awdStatusValue;
                notifyListeners<&IAWDStatusListener::onAWDStatusChanged>(mAWDStatus);
                MLOGI(LogFuncId::NRVC, LogId::AWDStatusHandler_process_AWDStatus_changed,
                      static_cast<uint8_t>(mAWDStatus));
            }
            break;
        default:
            status = false;
            break;
        }
    }

    return status;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
