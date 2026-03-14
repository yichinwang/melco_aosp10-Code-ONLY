/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "NeutralStatusHandler.h"
#include "CpuComInteraction/ENeutralStatus.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

const common::CpuCommand NEUTRAL_STATUS_REQUEST{0xF9, 0x12};
const common::CpuCommand NEUTRAL_STATUS_NOTIFICATION{0xF9, 0x92};
const size_t NEUTRAL_STATUS_DATA_SIZE = 1;
const size_t NEUTRAL_STATUS_DATA_INDEX = 0;

const common::CpuCommand& NeutralStatusHandler::getCommand() const
{
    return NEUTRAL_STATUS_NOTIFICATION;
}
const common::CpuCommand& NeutralStatusHandler::getRequestCommand() const
{
    return NEUTRAL_STATUS_REQUEST;
}

bool NeutralStatusHandler::process(const std::vector<uint8_t>& payload)
{
    bool status{true};

    ENeutralStatus result{ENeutralStatus::SNA};

    if (payload.size() < NEUTRAL_STATUS_DATA_SIZE) {
        MLOGW(LogFuncId::NRVC, LogId::NeutralStatusHandler_process_Data_size_is_wrong,
              payload.size());
        status = false;
    }
    else {
        MLOGI(LogFuncId::NRVC, LogId::NeutralStatusHandler_process,
              payload[NEUTRAL_STATUS_DATA_INDEX]);

        uint8_t readData = payload[NEUTRAL_STATUS_DATA_INDEX];

        ENeutralStatus neutralStatusValue = static_cast<ENeutralStatus>(readData);
        switch (neutralStatusValue) {
        case ENeutralStatus::NOT_NEUTRAL:
        case ENeutralStatus::NEUTRAL:
        case ENeutralStatus::NOT_USED:
        case ENeutralStatus::SNA:
            result = neutralStatusValue;
            break;
        default:
            MLOGW(LogFuncId::NRVC, LogId::NeutralStatusHandler_process_Invalid_gear_position,
                  static_cast<uint8_t>(neutralStatusValue));
            status = false;
            break;
        }
    }

    notifyListeners<&INeutralStatusListener::onNeutralStatusNotified>(result);

    return status;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
