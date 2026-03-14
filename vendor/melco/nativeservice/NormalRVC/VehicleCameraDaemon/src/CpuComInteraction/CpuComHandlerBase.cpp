/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComHandlerBase.h"
#include "CpuComInteraction/CpuComInteractionConstants.h"
#include "CpuCommands.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

CpuComHandlerBase::CpuComHandlerBase(const common::CpuCommand& request,
                                     const common::CpuCommand& notification,
                                     size_t payloadMinSize)
    : mRequest{request}
    , mNotification{notification}
    , mPayloadMinSize{payloadMinSize}
{
}

const common::CpuCommand& CpuComHandlerBase::getCommand() const { return mNotification; }

const common::CpuCommand& CpuComHandlerBase::getRequestCommand() const { return mRequest; }

bool CpuComHandlerBase::process(const std::vector<uint8_t>& payload)
{
    bool result{true};

    if (mPayloadMinSize > payload.size()) {
        MLOGW(LogFuncId::NRVC, LogId::CpuComHandlerBase_process_payload_size_is_wrong,
              convertCpuCommand(mNotification), mPayloadMinSize, payload.size());
        result = false;
    }
    else {
        processPayload(payload);
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
