/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FirmwareResponseMsgHandler.h"

#include "CpuComInteraction/CpuComInteractionConstants.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

const common::CpuCommand FIRMWARE_RESPONSE_NOTIFICATION{0xd2, 0x8c};

const common::CpuCommand& FirmwareResponseMsgHandler::getCommand() const
{
    return FIRMWARE_RESPONSE_NOTIFICATION;
}

const common::CpuCommand& FirmwareResponseMsgHandler::getRequestCommand() const
{
    return NA_REQUEST;
}

bool FirmwareResponseMsgHandler::process(const std::vector<uint8_t>& payload)
{
    bool status{true};

    if (payload.empty()) {
        status = false;
    }
    else {
        notifyListeners<&IFirmwareUpdateStateHandler::onFirmwareUpdateCompleted>();
    }

    return status;
}
}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
