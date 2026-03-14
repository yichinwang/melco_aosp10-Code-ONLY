/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because it is hard to test.

#include "SocketClient.h"

#include <Consts.h>
#include <LibBootdLog.h>

#include <Executors.h>

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace lib {

SocketClient::SocketClient()
    : mMessenger{common::SOCKET_NAME, std::make_unique<libmelcocommon::Socket>(),
                 std::make_unique<libmelcocommon::PausableSingleThreadExecutor>(),
                 std::make_unique<libmelcocommon::SingleThreadExecutor>(), true}
{
}

SocketClient::~SocketClient() { stop(); }

void SocketClient::start()
{
    mMessenger.initialize({}, mOnConnectionLost);
    mMessenger.setMessageHandler(common::BootdMessageType::OutBootdEvent,
                                 &IEventReceiver::onEventReceived, mEventReceiver);

    if (mMessenger.connect()) {
        MLOGI(LogFuncId::BOOTDL, LogId::SocketClient_listeningStarted);
    }
    else {
        MLOGW(LogFuncId::BOOTDL, LogId::SocketClient_invalidSocket);
    }
}

void SocketClient::stop() { mMessenger.disconnect(); }

void SocketClient::setReceiver(IEventReceiver& receiver) { mEventReceiver = &receiver; }

void SocketClient::setDisconnectListener(onConnectionLost_t disconnectListener)
{
    mOnConnectionLost = disconnectListener;
}

void SocketClient::send(common::InBootdEvent inEvent)
{
    mMessenger.sendMessage(common::BootdMessageType::InBootdEvent, inEvent);
}

}  // namespace lib
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
