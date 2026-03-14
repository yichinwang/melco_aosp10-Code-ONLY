/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "StartupSplashCopyEvent.h"
#include "../DiagDaemonLog.h"
#include "../DtcManager.h"
#include "Log.h"
#include "StartupSplashUtility.h"
#include <array>
#include <condition_variable>
#include <fstream>
#include <mutex>
#include <sstream>
#include <stdint.h>
#include <string.h>
#include <string>
#include <unordered_set>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace diagdaemon {

const std::unordered_set<std::string> securityContextExceptions( {"u:r:diagservice_app:s0"} );

void dump_start() {
    MLOGI(common::FunctionID::diag_daemon, StartupSplashCopy_Server_Started);
}

void dump_stop() {
    MLOGI(common::FunctionID::diag_daemon, StartupSplashCopy_Server_Stopped);
}

StartupSplashCopyEvent::StartupSplashCopyEvent(const std::string& name)
    : m_ServerSocket(new common::ServerSocket("diagdomainsocket", securityContextExceptions,
                     dump_start, dump_stop))
    , mName(name)
{
}

StartupSplashCopyEvent::~StartupSplashCopyEvent() { stop(); }

bool StartupSplashCopyEvent::start()
{
    MLOGD(common::FunctionID::diag_daemon, StartupSplashCopy_Started);
    return m_ServerSocket->start(
        std::bind(&SocketWorker::onClientConnected, &worker, std::placeholders::_1),
        std::bind(&SocketWorker::onClientDisconnected, &worker, std::placeholders::_1),
        std::bind(&SocketWorker::onReadyReadFromClient, &worker, std::placeholders::_1));
}

void StartupSplashCopyEvent::stop()
{
    MLOGI(common::FunctionID::diag_daemon, StartupSplashCopy_Stopped);
    m_ServerSocket->stop();
}

void StartupSplashCopyEvent::eventSetup()
{
    MLOGD(common::FunctionID::diag_daemon, TouchscreenLockedEvent_SetupEvent);
    mManager = DtcManager::create();
    start();
}

void StartupSplashCopyEvent::notifyOK()
{
    MLOGD(common::FunctionID::diag_daemon, StartupSplashCopy_notifyOK);
    MLOGI(common::FunctionID::diag_daemon, StartupSplashCopy_NotifyOK);
}

void StartupSplashCopyEvent::notifyFAIL()
{
    MLOGD(common::FunctionID::diag_daemon, StartupSplashCopy_notifyFAIL);
    MLOGE(common::FunctionID::diag_daemon, StartupSplashCopy_NotifyFAIL);
}

}  // namespace diagdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
