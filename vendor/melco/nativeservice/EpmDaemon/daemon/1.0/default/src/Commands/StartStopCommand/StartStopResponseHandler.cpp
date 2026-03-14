/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "StartStopResponseHandler.h"

#include "IResultNotifier.h"
#include "StartStopCommon.h"

#include "EpmdLog.h"

#include <string>

static constexpr uint16_t COMMAND_MASK = 0x7fff;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

uint16_t maskHigherBit(const uint16_t flagCommand) { return flagCommand & COMMAND_MASK; }

StartStopResponseHandler::StartStopResponseHandler(IResultNotifier& resultNotifier)
    : mResultNotifier{resultNotifier}
{
}

void StartStopResponseHandler::onReceive(uint8_t status,
                                         AecpHeader aecpHeader,
                                         const std::vector<uint8_t>&)
{
    std::string command;
    EStartStopStreamResult result;
    if (status == 0) {
        result = EStartStopStreamResult::NO_ERROR;
    }
    else {
        result = EStartStopStreamResult::LAN9360_RESPONSES_ERROR;
    }

    if (maskHigherBit(aecpHeader.flagCommand) == START_STREAM_FLAG_COMMAND) {
        command = "START_STREAM";
        mResultNotifier.onStartAudioStreamResult(result);
    }
    else if (maskHigherBit(aecpHeader.flagCommand) == STOP_STREAM_FLAG_COMMAND) {
        command = "STOP_STREAM";
        mResultNotifier.onStopAudioStreamResult(result);
    }
    else {
        command = "UNKNOWN";
    }

    MLOGI(LogId::StartStopResponseHandler_receivedResponse, status, command.c_str());
}

void StartStopResponseHandler::onTimeout(AecpHeader header)
{
    MLOGI(LogId::StartStopResponseHandler_onTimeout, header.sequenceId);
    if (header.flagCommand == START_STREAM_FLAG_COMMAND) {
        mResultNotifier.onStartAudioStreamResult(EStartStopStreamResult::LAN9360_RESPONSES_ERROR);
    }
    else if (header.flagCommand == STOP_STREAM_FLAG_COMMAND) {
        mResultNotifier.onStopAudioStreamResult(EStartStopStreamResult::LAN9360_RESPONSES_ERROR);
    }
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
