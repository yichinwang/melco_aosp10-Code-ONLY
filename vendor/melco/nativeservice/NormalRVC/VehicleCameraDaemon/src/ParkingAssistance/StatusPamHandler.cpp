/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "StatusPamHandler.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

StatusPamHandler::StatusPamHandler(IStatusPamListener& listener)
    : mListener{listener}
{
}

const common::CpuCommand& StatusPamHandler::getCommand() const
{
    return STATUS_PAM_STATUS_NOTIFICATION;
}

const common::CpuCommand& StatusPamHandler::getRequestCommand() const
{
    return STATUS_PAM_STATUS_REQUEST;
}

bool StatusPamHandler::process(const std::vector<uint8_t>& payload)
{
    bool result{true};
    MLOGI(LogFuncId::NRVC, LogId::StatusPamHandler_process_receive_data);

    if (payload.size() == STATUS_PAM_DATA_SIZE) {
        mListener.onStatusPam(payload);
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::StatusPamHandler_process_invalid_data_size,
              static_cast<uint32_t>(payload.size()));
        result = false;
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
