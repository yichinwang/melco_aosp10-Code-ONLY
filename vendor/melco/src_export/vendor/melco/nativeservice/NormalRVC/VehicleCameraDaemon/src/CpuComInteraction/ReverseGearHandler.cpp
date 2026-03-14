/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ReverseGearHandler.h"
#include "Base/EReverseGearStatus.h"
#include "Log/VehicleCameraDaemonLog.h"

using std::array;
using std::vector;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

const common::CpuCommand& ReverseGearHandler::getCommand() const
{
    return REVERSE_GEAR_NOTIFICATION;
}

const common::CpuCommand& ReverseGearHandler::getRequestCommand() const
{
    return REVERSE_GEAR_REQUEST;
}

bool ReverseGearHandler::process(const vector<uint8_t>& payload)
{
    bool status{true};
    EReverseGearStatus result{EReverseGearStatus::SNA};

    if (REVERSE_GEAR_DATA_SIZE != payload.size()) {
        MLOGW(LogFuncId::NRVC, LogId::ReverseGearHandler_process_Data_size_is_wrong,
              payload.size());

        status = false;
    }
    else {
        MLOGI(LogFuncId::NRVC, LogId::ReverseGearHandler_process,
              payload[REVERSE_GEAR_STATUS_INDEX]);

        uint8_t readData = payload[REVERSE_GEAR_STATUS_INDEX];
        EReverseGearStatus reverseGearStatus = static_cast<EReverseGearStatus>(readData);
        switch (reverseGearStatus) {
        case EReverseGearStatus::NOT_INSERTED:
        case EReverseGearStatus::INSERTED:
        case EReverseGearStatus::NOT_USED:
        case EReverseGearStatus::SNA:
            result = reverseGearStatus;
            break;
        default: {
            MLOGW(LogFuncId::NRVC, LogId::ReverseGearHandler_process_Reverse_gear_status_is_unknown,
                  static_cast<uint8_t>(readData));

            status = false;
            break;
        }
        }
    }

    notifyListeners<&IReverseGearStatusListener::onReverseGearStatusNotified>(result);

    return status;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
