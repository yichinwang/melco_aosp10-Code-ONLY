/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because it's hard to test.

#include "MessageServerWrapper.h"
#include "BootDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

MessageServerWrapper::MessageServerWrapper(MessageServer<common::BootdMessageType>& messageServer,
                                           IExecutor& executor)
    : mMessageServer{messageServer}
    , mExecutor(executor)
{
}

void MessageServerWrapper::initialize(std::function<void(SessionID)> connectionHandler,
                                      std::function<void(SessionID)> disconnectionHandler)
{
    if (!mMessageServer.initialize(connectionHandler, disconnectionHandler)) {
        MLOGW(LogFuncId::BOOTD, LogId::MessageServerWrapper_initialize_failed);
    }
}

void MessageServerWrapper::start()
{
    mExecutor.execute([this]() {
        if (!mMessageServer.start()) {
            MLOGW(LogFuncId::BOOTD, LogId::MessageServerWrapper_start_failed);
        }
    });
}

void MessageServerWrapper::stop() { mMessageServer.stop(); }

void MessageServerWrapper::sendMessage(const SessionID sessionId, const common::OutBootdEvent event)
{
    mMessageServer.sendMessage(sessionId, common::BootdMessageType::OutBootdEvent, event);
}

void MessageServerWrapper::setMessageHandler(
    std::function<void(SessionID, common::InBootdEvent, int)> handler)
{
    mMessageServer.setMessageHandler(common::BootdMessageType::InBootdEvent, handler);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
