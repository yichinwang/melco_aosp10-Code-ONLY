/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "THAStatusHandler.h"
#include "Base/CameraDaemonConstants.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

const common::CpuCommand& THAStatusHandler::getCommand() const { return THA_STATUS_NOTIFICATION; }

const common::CpuCommand& THAStatusHandler::getRequestCommand() const { return THA_STATUS_REQUEST; }

bool THAStatusHandler::process(const std::vector<uint8_t>& payload)
{
    bool status{true};

    if (payload.size() < THA_STATUS_DATA_SIZE) {
        status = false;
    }
    else {
        uint8_t readData = payload[THA_STATUS_DATA_INDEX];

        ETHAStatus thaStatusValue = static_cast<ETHAStatus>(readData);
        switch (thaStatusValue) {
        case ETHAStatus::INITIAL:
        case ETHAStatus::IDLE:
        case ETHAStatus::ENABLED:
        case ETHAStatus::ENGAGED:
        case ETHAStatus::COMPLETE:
        case ETHAStatus::FAULTED:
        case ETHAStatus::SNA:
            if (thaStatusValue != mTHAStatus) {
                mTHAStatus = thaStatusValue;
                notifyListeners<&ITrailerReverseAssistStatusListener<ETHAStatus>::onStatusChanged>(
                    mTHAStatus);

                MLOGI(LogFuncId::NRVC, LogId::THAStatusHandler_process_THAStatus_changed,
                      static_cast<uint8_t>(mTHAStatus));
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
