/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TouchMonitorDaemonServer.h"

#include "IApiHandler.h"
#include "TmdLog.h"

#include "Const.h"

#include "Executors.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace touchmonitordaemon {

TouchMonitorDaemonServer::TouchMonitorDaemonServer(IApiHandler& apiHandler)
    : mMessageServer{TMD_SOCKET_NAME, std::make_unique<common::SingleThreadExecutor>(),
                     std::make_unique<common::SingleThreadExecutor>()}
    , mApiHandler{apiHandler}
{
    using namespace std::placeholders;

    mMessageServer.initialize(std::bind(&TouchMonitorDaemonServer::onNewConnection, this, _1),
                              std::bind(&TouchMonitorDaemonServer::onClosedConnection, this, _1));

    mMessageServer.setMessageHandler(ETmdEvent::Start, &TouchMonitorDaemonServer::start, this);
    mMessageServer.setMessageHandler(ETmdEvent::Stop, &TouchMonitorDaemonServer::stop, this);
}

TouchMonitorDaemonServer::~TouchMonitorDaemonServer() { mMessageServer.stop(); }

void TouchMonitorDaemonServer::run()
{
    if (!mMessageServer.start()) {
        MLOGW(FuncId::TMD_ID, LogId::TouchMonitorDaemonServer_cannotStart);
    }
}

void TouchMonitorDaemonServer::onInputEvent(const std::vector<input_event>& inputEvents)
{
    std::lock_guard<std::mutex> lock{mMutex};
    for (const auto& client : mClients) {
        mMessageServer.sendMessage(client, ETmdEvent::TouchEvent, inputEvents);
    }
}

void TouchMonitorDaemonServer::start(common::UUID uuid)
{
    MLOGW(FuncId::TMD_ID, LogId::TouchMonitorDaemonServer_start, uuid.toString().c_str());
    mApiHandler.start();
}

void TouchMonitorDaemonServer::stop(common::UUID uuid)
{
    MLOGW(FuncId::TMD_ID, LogId::TouchMonitorDaemonServer_stop, uuid.toString().c_str());
    mApiHandler.stop();
}

void TouchMonitorDaemonServer::onNewConnection(common::UUID uuid)
{
    MLOGW(FuncId::TMD_ID, LogId::TouchMonitorDaemonServer_newConnection, uuid.toString().c_str());
    std::lock_guard<std::mutex> lock{mMutex};
    mClients.emplace_back(uuid);
}

void TouchMonitorDaemonServer::onClosedConnection(common::UUID uuid)
{
    MLOGW(FuncId::TMD_ID, LogId::TouchMonitorDaemonServer_closedConnection,
          uuid.toString().c_str());
    std::lock_guard<std::mutex> lock{mMutex};
    mClients.erase(std::remove(std::begin(mClients), std::end(mClients), uuid), std::end(mClients));
}

}  // namespace touchmonitordaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
