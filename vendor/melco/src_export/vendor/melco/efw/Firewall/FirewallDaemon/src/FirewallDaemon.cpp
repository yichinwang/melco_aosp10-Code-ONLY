/**
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FirewallDaemon.h"

#include <sys/types.h>
#include <sys/wait.h>
#include <unistd.h>
#include <cerrno>

#include "FirewallDaemonImpl.h"
#include "FirewallDaemonLogDog.h"
#include "ServerSocket.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace firewall {


namespace {
const char *firewallSocketName = "efw_firewall";
constexpr int waitTimeMicroSeconds = 20000;
constexpr int maxWaitTries = 100;

bool executeCommand(int argc [[maybe_unused]], char* argv[])
{
    bool result = true;

    pid_t currentPid = fork();
    if (currentPid == -1)
    {
        LOGW(GuardWrapper::getGuard().getLogger(),
            "FIREWALL_DAEMON. fork failed, errno: %d", errno);
        result = false;
    }
    else if (currentPid == 0)
    {
        if (execvp(argv[0], (char **)argv) == -1)
        {
            LOGW(GuardWrapper::getGuard().getLogger(),
                "FIREWALL_DAEMON. execve failed, errno: %d", errno);
            exit(errno);
        }
    }
    else
    {
        int status;
        for (int i = 0; (i < maxWaitTries) && (waitpid(currentPid , &status , WNOHANG) == 0); i++)
        {
            usleep(waitTimeMicroSeconds);
        }
        LOGD(GuardWrapper::getGuard().getLogger(),
            "FIREWALL_DAEMON. %s WEXITSTATUS %d WIFEXITED %d [status %d]",
                argv[0], WEXITSTATUS(status), WIFEXITED(status), status);
        if ((!WIFEXITED(status)) || (WEXITSTATUS(status)))
        {
            LOGW(GuardWrapper::getGuard().getLogger(), "FIREWALL_DAEMON. waitpid failed");
            result = false;
        }
    }

    return result;
}

}


FirewallDaemon::FirewallDaemon()
    : mFirewallDaemonImpl(std::make_unique<impl::FirewallDaemonImpl>(
                              new common::ServerSocket(firewallSocketName, nullptr, nullptr),
                              executeCommand)) {}

FirewallDaemon::~FirewallDaemon() = default;

void FirewallDaemon::start()
{
    LOGD(GuardWrapper::getGuard().getLogger(), "FIREWALL_DAEMON. Started");
    mFirewallDaemonImpl->start();
}

void FirewallDaemon::stop()
{
    mFirewallDaemonImpl->stop();
    LOGD(GuardWrapper::getGuard().getLogger(), "FIREWALL_DAEMON. Stopped");
}

} // firewall
} // ahu
} // mitsubishielectric
} // com
