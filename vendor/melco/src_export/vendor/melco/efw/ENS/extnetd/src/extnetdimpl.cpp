/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "extnetdimpl.h"
#include "apiwrapper.h"
#include "commandbuilder.h"
#include "extnetdlog.h"
#include "libMelcoCommon.h"

#include <algorithm>
#include <functional>
#include <iostream>
#include <sys/types.h>
#include <sys/wait.h>
#include <thread>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extnetservice {
namespace impl {

ExtNetDImpl::ExtNetDImpl(ApiWrapperPtr apiWrapper)
    : serverSocket_(std::make_unique<common::ServerSocket>(
          SERVER_SOCKET_NAME,
          std::unordered_set<std::string>{"u:r:extnetservice_app:s0"},
          nullptr,
          nullptr))
    , apiWrapper_(apiWrapper)
{
    Command::setApiWrapper(apiWrapper);
}

ExtNetDImpl::~ExtNetDImpl() {}

void ExtNetDImpl::start() noexcept
{
    try {
        common::InitializeCommonLogMessages();
        InitializeExtNetDLogMessages();
        serverSocket_->start(nullptr, nullptr,
                             std::bind(&ExtNetDImpl::onReadyRead, this, std::placeholders::_1));
        MLOGI(ExtnetdImpl_Start);
    }
    catch (std::exception& /*ex*/) {
        // Should not be here
    }
}

void ExtNetDImpl::stop() noexcept
{
    MLOGI(ExtnetdImpl_Stop);
    TerminateExtNetDLogMessages();
    common::TerminateCommonLogMessages();
    serverSocket_->stop();
}

void ExtNetDImpl::onReadyRead(ExtNetDClientSocketPtr socket) noexcept
{
    MLOGI(ExtnetdImpl_OnReadyRead_Started);
    std::string status = EXEC_FAIL;
    Command::Ptr command;

    try {
        auto data = socket->readAll();
        CommandBuilder builder(std::string(data.cbegin(), data.cend()));
        command = builder.prepareCommand();
    }
    catch (const std::exception& /*ex*/) {
        // Should not be here
    }

    if (command) {
        int execResult = execCmd(*command);
        if (execResult == 0) {
            status = EXEC_OK;
        }
        else if (execResult < 0) {
            status = EXEC_FAIL;
        }
        else {
            status = std::to_string(execResult);
        }
        MLOGI(ExtnetdImpl_OnReadyRead_Finished, status.c_str());
    }
    else {
        MLOGW(ExtnetdImpl_OnReadyRead_ValidationFailed);
    }
    sendExecStatus(socket, status);
}

void ExtNetDImpl::sendExecStatus(ExtNetDClientSocketPtr socket, const std::string& status) noexcept
{
    try {
        std::vector<std::uint8_t> response(status.cbegin(), status.cend());
        socket->write(response);
    }
    catch (const std::exception& /*ex*/) {
        // Should not be here
    }
}

int ExtNetDImpl::execCmd(Command& command) noexcept
{
    int execResult{-1};
    MLOGI(ExtnetdImpl_ExecCmd, command.toString().c_str());
    execResult = command.execute();
    return execResult;
}

}  // namespace impl
}  // namespace extnetservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
