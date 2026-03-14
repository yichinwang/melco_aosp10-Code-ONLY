/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <sys/types.h>
#include <sys/wait.h>
#include <thread>
#include <unistd.h>

#include "commands/kill.h"
#include "extnetdlog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extnetservice {

static void finalizeKill(int pid);

KillCommand::KillCommand(const std::string& args) noexcept
    : GenericShellCommand{constant::TOOL_PATHS[constant::ID_KILL], args}
{
}

int KillCommand::execute() const noexcept
{
    auto argv = tokenize(toolPath_ + getArgs(), " ");
    int result = -1;
    if (!argv.empty()) {
        std::string pid = argv.back();
        result = (execBackgroundCmd(argv) >= 0 ? 0 : -1);
        try {
            std::thread thread{finalizeKill, std::stoi(pid)};
            thread.detach();
        }
        catch (const std::bad_alloc& /*ex*/) {
            // Should never be here
        }
        catch (const std::exception& /*ex*/) {
            // Should never be here
        }
    }
    return result;
}

void finalizeKill(int pid)
{
    usleep(2500 * 1000);
    kill(pid, 0);
    pid_t pppdPid = waitpid(pid, NULL, WNOHANG);
    if (pppdPid == 0) {
        MLOGW(KillCmd_SendingSigkill, pid);
        kill(pid, SIGKILL);
    }
}

}  // namespace extnetservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
