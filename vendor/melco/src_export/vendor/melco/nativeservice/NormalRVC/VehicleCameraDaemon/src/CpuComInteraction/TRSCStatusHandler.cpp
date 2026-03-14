/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TRSCStatusHandler.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

bool TRSCStatusHandler::process(const std::vector<uint8_t>& payload)
{
    bool result{true};

    if (TRSC_STATUS_SIZE == payload.size()) {
        MLOGI(LogFuncId::NRVC, LogId::TRSCStatusHandler_process_received_trsc_status,
              static_cast<uint8_t>(payload[TRSC_STATUS_INDEX]));
        ETRSCStatus status = static_cast<ETRSCStatus>(payload[TRSC_STATUS_INDEX]);

        switch (status) {
        case ETRSCStatus::STANDBY:
        case ETRSCStatus::CALIBRATING:
        case ETRSCStatus::PREACTIVE:
        case ETRSCStatus::ACTIVE:
        case ETRSCStatus::SNA:
            notifyListeners<&ITrailerReverseAssistStatusListener<ETRSCStatus>::onStatusChanged>(
                status);
            break;
        default:
            MLOGW(LogFuncId::NRVC, LogId::TRSCStatusHandler_process_Invalid_TRSC_status,
                  static_cast<uint8_t>(status));
            break;
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::TRSCStatusHandler_process_Data_size_is_wrong,
              static_cast<uint32_t>(payload.size()));
        result = false;
    }

    return result;
}

const common::CpuCommand& TRSCStatusHandler::getCommand() const { return TRSC_STATUS_NOTIFICATION; }

const common::CpuCommand& TRSCStatusHandler::getRequestCommand() const
{
    return TRSC_STATUS_REQUEST;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
