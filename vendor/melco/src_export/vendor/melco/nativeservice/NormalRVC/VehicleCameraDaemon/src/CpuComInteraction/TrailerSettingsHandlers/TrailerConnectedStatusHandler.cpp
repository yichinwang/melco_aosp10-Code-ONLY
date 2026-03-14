/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TrailerConnectedStatusHandler.h"
#include "CpuComInteraction/CpuComInteractionConstants.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

bool TrailerConnectedStatusHandler::process(const std::vector<uint8_t>& payload)
{
    bool result{false};
    if (payload.size() < TRAILER_CONNECTED_SIZE) {
        MLOGW(LogFuncId::NRVC, LogId::TrailerConnectedStatusHandler_process_data_size_is_wrong);
    }
    else {
        uint8_t readData = payload[TRAILER_CONNECTED_STATUS_INDEX];

        ETrailerConnectedStatus connection = static_cast<ETrailerConnectedStatus>(readData);
        switch (connection) {
        case ETrailerConnectedStatus::NOT_CONNECTED:
        case ETrailerConnectedStatus::CONNECTED:
            MLOGI(LogFuncId::NRVC,
                  LogId::TrailerConnectedStatusHandler_process_trailer_connection_status_recieved,
                  static_cast<uint32_t>(connection));

            notifyListeners<&ITrailerConnectedStatusListener::onTrailerConnectedStatus>(connection);

            break;
        default:
            MLOGW(LogFuncId::NRVC,
                  LogId::TrailerConnectedStatusHandler_process_Invalid_connection_status,
                  static_cast<uint8_t>(connection));
        }
    }

    return result;
}

const common::CpuCommand& TrailerConnectedStatusHandler::getCommand() const
{
    return TRAILER_SETTINGS_STATUS_NOTIFICATION;
}

const common::CpuCommand& TrailerConnectedStatusHandler::getRequestCommand() const
{
    return TRAILER_SETTINGS_STATUS_REQUEST;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
