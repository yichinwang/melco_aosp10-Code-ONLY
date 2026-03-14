/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "notification_socket_server.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

using namespace std::placeholders;

NotificationServer::NotificationServer(std::shared_ptr<DcsdMessageServer> server)
    : messageServer_{server}
    , startThread_{}
    , storedDisplayState_{0}
{
}

NotificationServer::~NotificationServer()
{
    messageServer_->stop();
    startThread_.join();
}

void NotificationServer::initializeAndStart()
{
    messageServer_->initialize(std::bind(&NotificationServer::onClientConnected, this, _1),
                               std::bind(&NotificationServer::onClientDisconnected, this, _1));
    startThread_ = std::thread([&] { messageServer_->start(); });
}

void NotificationServer::onClientConnected(Session sessionID)
{
    std::string client_id = sessionID.toString();
    {
        std::lock_guard<std::mutex> guard(mutexForListeners_);
        auto found = std::find_if(listeners_.begin(), listeners_.end(),
                                  [&sessionID](Session& s) { return s == sessionID; });
        if (found == listeners_.end()) {
            listeners_.push_back(sessionID);
            messageServer_->sendMessage(sessionID, Commands::DisplayStateChanged,
                                        storedDisplayState_);
            LOGI("DCSD Server :: client connected %s", client_id.c_str());
            MLOGI(id, DcsdNotificationServerClientConnected, client_id);
        }
    }
}

void NotificationServer::onClientDisconnected(Session sessionID)
{
    std::string client_id = sessionID.toString();
    {
        std::lock_guard<std::mutex> guard(mutexForListeners_);
        listeners_.remove(sessionID);
    }
    LOGI("DCSD Server :: client disconnected %s", client_id.c_str());
    MLOGI(id, DcsdNotificationServerClientConnected, client_id);
}

void NotificationServer::onLinkStateChanged(bool status)
{
    storedDisplayState_ = status;
    std::lock_guard<std::mutex> guard(mutexForListeners_);
    if (listeners_.empty()) {
        LOGI("DCSD Server :: onLinkStateChanged %d no clients", status);
    }

    for (Session& id : listeners_) {
        LOGI("DCSD Server :: onLinkStateChanged %s %d", id.toString().c_str(), status);
        messageServer_->sendMessage(id, Commands::DisplayStateChanged, status);
    }
}

void NotificationServer::onTouchRelease()
{
    std::lock_guard<std::mutex> guard(mutexForListeners_);
    if (listeners_.empty()) {
        LOGI("DCSD Server :: onTouchRelease no clients");
    }

    for (Session& id : listeners_) {
        LOGI("DCSD Server :: onTouchRelease");
        messageServer_->sendMessage(id, Commands::ScreenTouchReleased, false);
    }
}

void NotificationServer::onWatchDogBark()
{
    std::lock_guard<std::mutex> guard(mutexForListeners_);
    if (listeners_.empty()) {
        LOGI("DCSD Server :: onWatchDogBark no clients");
    }

    for (Session& id : listeners_) {
        LOGI("DCSD Server :: onWatchDogBark");
        messageServer_->sendMessage(id, Commands::ScreenTouchDelayReached, false);
    }
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
