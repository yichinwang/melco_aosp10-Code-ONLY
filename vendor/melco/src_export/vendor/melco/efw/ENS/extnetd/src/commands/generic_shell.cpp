/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "commands/generic_shell.h"
#include "extnetdlog.h"

#include <algorithm>
#include <functional>
#include <iostream>
#include <sys/types.h>
#include <sys/wait.h>
#include <thread>
#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extnetservice {

namespace {
constexpr int waitTimeMicroSeconds = 20000;
constexpr int maxWaitTries = 100;
}

int GenericShellCommand::execute() const noexcept
{
    auto argv = tokenize(toolPath_ + getArgs(), " ");
    int result = -1;
    if (!argv.empty()) {
        result = (execBackgroundCmd(argv) >= 0 ? 0 : -1);
    }
    return result;
}

GenericShellCommand::GenericShellCommand(const char* const toolPath, const std::string& args)
    : Command{args}
    , toolPath_{toolPath}
{
}

int GenericShellCommand::execBackgroundCmd(const std::vector<std::string>& argv) const noexcept
{
    int pid = -1;
    MLOGI(GenericShellCmd_ExecBackgroundCmd_Started);

    pid = getApiWrapper().forkWrap();
    if (pid == 0) {
        if (-1 == getApiWrapper().execWrap(argv)) {
            MLOGW(GenericShellCmd_ExecBackgroundCmd_ExecError);
            return -1;
        }
    }
    else if (pid > 0) {
        int status;
        for (int i = 0; (i < maxWaitTries) && (waitpid(pid , &status , WNOHANG) == 0); i++) {
            usleep(waitTimeMicroSeconds);
        }
        MLOGI(GenericShellCmd_ExecBackgroundCmd_WaitPidFinished,
              WEXITSTATUS(status), WIFEXITED(status), status);
        if ((!WIFEXITED(status)) || (WEXITSTATUS(status))) {
            MLOGW(GenericShellCmd_ExecBackgroundCmd_WaitPidFailed);
            return -1;
        }
    }
    else {
        MLOGW(GenericShellCmd_ExecBackgroundCmd_ForkError);
        return -1;
    }

    return pid;
}

std::string GenericShellCommand::toString() const noexcept { return toolPath_ + getArgs(); }

}  // namespace extnetservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
