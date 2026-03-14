/**
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FirewallDaemonImpl.h"

#include <regex>
#include <utility>
#include <vector>

#include "libMelcoCommon.h"
#include "Log.h"
#include "FirewallDaemonLogDog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace firewall {
namespace impl {

namespace {
const char *execOk = "OK";
const char *execFail =  "FAIL";

#define OEM_IFACE "[^ ]*oem[0-9]+"
#define RMNET_IFACE "(r_)?rmnet_(data)?[0-9]+"
#define VENDOR_IFACE "(" OEM_IFACE "|" RMNET_IFACE ")"
#define VENDOR_CHAIN "(oem_.*|nm_.*|qcom_.*)"

// Regular expression of expected commands
const char *theRegexp =
    "("
    "(/system/bin/)?ip(6)?tables-wrapper-1.0 -w (-A|-D|-F|-I|-N|-X) " VENDOR_CHAIN "|"
    "(/system/bin/)?ip(6)?tables-wrapper-1.0 -w.* (-i|-o) " VENDOR_IFACE "|"
    "(/system/bin/)?ip(6)?tables-wrapper-1.0 -w .* -j " VENDOR_CHAIN "|"
    "(/system/bin/)?iptables-wrapper-1.0 -w -t mangle -[AD] PREROUTING -m socket --nowildcard --restore-skmark -j ACCEPT"
    ")";
}


FirewallDaemonImpl::FirewallDaemonImpl(common::IServerSocket *serverSocket,
                                       ExecCommandFunction execCommandFunction)
    : mServerSocket(serverSocket), mExecCommandFunction(execCommandFunction) {}

void FirewallDaemonImpl::start()
{
    mServerSocket->start(std::bind(&FirewallDaemonImpl::onNewConnection, this,
                                   std::placeholders::_1),
                          std::bind(&FirewallDaemonImpl::onCloseConnection, this,
                                    std::placeholders::_1),
                          std::bind(&FirewallDaemonImpl::onReadyRead, this,
                                    std::placeholders::_1));
}

void FirewallDaemonImpl::stop()
{
    mServerSocket->stop();
}

void FirewallDaemonImpl::onNewConnection(std::shared_ptr<common::Socket> socket)
{
    LOGD(GuardWrapper::getGuard().getLogger(),
        "FIREWALL_DAEMON. onNewConnection: client connected - %d", socket->getFileDescriptor());
}

void FirewallDaemonImpl::onCloseConnection(std::shared_ptr<common::Socket> socket)
{
    LOGD(GuardWrapper::getGuard().getLogger(),
        "FIREWALL_DAEMON. onCloseConnection: client disconnected - %d", socket->getFileDescriptor());
}

void FirewallDaemonImpl::onReadyRead(std::shared_ptr<common::Socket> socket)
{
    auto data = socket->readAll();
    std::string command(data.begin(), data.end());
    bool execResult = execCommand(command);
    std::string status = execResult ? execOk : execFail;
    std::vector<std::uint8_t> vec(status.begin(), status.end());
    socket->write(vec);
    LOGD(GuardWrapper::getGuard().getLogger(),
        "FIREWALL_DAEMON. Socket write: %s", status.c_str());
}

bool FirewallDaemonImpl::updateCmd(const std::string& cmd)
{
    bool result = true;
    char *next = mBuffer;
    char *tmp;

    mArgc = 0;
    std::strncpy(mBuffer, cmd.c_str(), sizeof(mBuffer) - 1);
    while ((tmp = strsep(&next, " ")))
    {
        mArgv[mArgc++] = tmp;
        if (mArgc == (firewallMaxCmdArgs - 1))
        {
            LOGW(GuardWrapper::getGuard().getLogger(),
                "FIREWALL_DAEMON. Too many arguments, command: %s", cmd.c_str());
            result = false;
            break;
        }
    }
    mArgv[mArgc] = nullptr;
    return result;
}

bool FirewallDaemonImpl::checkExpectedCommand(const std::string& cmd) const
{
    const std::regex expectedRegexp(theRegexp);
    auto result = std::regex_match(cmd, expectedRegexp);
    if (!result)
    {
        LOGW(GuardWrapper::getGuard().getLogger(),
            "FIREWALL_DAEMON. Unexpected command: %s", cmd.c_str());
    }
    return result;
}

bool FirewallDaemonImpl::execCommand(const std::string& cmd)
{
    bool result = false;
    LOGD(GuardWrapper::getGuard().getLogger(),
        "FIREWALL_DAEMON. Command to be executed: %s", cmd.c_str());
    if (0 == cmd.length())
    {
        LOGW(GuardWrapper::getGuard().getLogger(),
            "FIREWALL_DAEMON. Command to be executed is empty");
    }
    else
    {
        result = true;
    }

    if (result)
    {
        result = updateCmd(cmd);
    }

    if (result)
    {
        result = checkExpectedCommand(cmd);
    }

    if (result)
    {
        result = mExecCommandFunction(mArgc, mArgv);
    }

    if (result)
    {
        LOGD(GuardWrapper::getGuard().getLogger(),
            "FIREWALL_DAEMON. Command execution success: %s", cmd.c_str());
    }

    return result;
}


} // impl
} // firewall
} // ahu
} // mitsubishielectric
} // com
