/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ParkInfoHandler.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

ParkInfoHandler::ParkInfoHandler(IParkInfoListener& listener)
    : mListener{listener}
{
}

const common::CpuCommand& ParkInfoHandler::getCommand() const
{
    return PARK_INFO_STATUS_NOTIFICATION;
}

const common::CpuCommand& ParkInfoHandler::getRequestCommand() const
{
    return PARK_INFO_STATUS_REQUEST;
}

bool ParkInfoHandler::process(const std::vector<uint8_t>& payload)
{
    bool result{true};
    MLOGI(LogFuncId::NRVC, LogId::ParkInfoHandler_process_receive_data);

    if (payload.size() == PARK_INFO_DATA_SIZE) {
        mListener.onParkInfo(payload);
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::ParkInfoHandler_process_invalid_data_size, payload.size());
        result = false;
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
