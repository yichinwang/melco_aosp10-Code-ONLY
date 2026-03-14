/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <array>

#include "Base/CommandsConvertor.h"
#include "Diag.h"
#include "DiagCommon.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

::android::binder::Status Diag::sendDiagCommand(const std::vector<uint8_t>& command,
                                                std::vector<uint8_t>* _aidl_return)
{
    std::lock_guard<std::mutex> lock(mMutex);

    ::android::binder::Status status = ::android::binder::Status::ok();

    if (DIAG_COMMAND_SIZE <= command.size() && _aidl_return) {
        std::array<uint8_t, DIAG_COMMAND_SIZE> cmd;
        std::copy(command.cbegin(), command.cbegin() + DIAG_COMMAND_SIZE, cmd.begin());

        MLOGD(LogFuncId::NRVC, LogId::Diag_sendDiagCommand_entering,
              CommandsConvertor::getLogCommand(cmd).c_str());

        const auto result = mCmdProcessor.processCommand(
            cmd, {command.cbegin() + DIAG_COMMAND_SIZE, command.cend()});

        if (result.first) {
            *_aidl_return = result.second;
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::Diag_sendDiagCommand_unknown_command,
                  CommandsConvertor::getLogCommand(cmd).c_str());
        }
    }
    else {
        status = ::android::binder::Status::fromExceptionCode(
            ::android::binder::Status::EX_ILLEGAL_ARGUMENT);

        if (command.empty()) {
            MLOGW(LogFuncId::NRVC, LogId::Diag_sendDiagCommand_command_is_empty);
        }
        else {  // if (!_aidl_return)
            MLOGW(LogFuncId::NRVC, LogId::Diag_sendDiagCommand_aidl_return_is_null);
        }
    }

    return status;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
