/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleConfigMessageServer.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {
namespace impl {

VehicleConfigMessageServer::VehicleConfigMessageServer(
    std::string socketName,
    const std::unordered_set<std::string>& securityContextExceptions,
    std::unique_ptr<common::IExecutor> incomingExecutor,
    std::unique_ptr<common::IExecutor> outcomingExecutor,
    std::function<void()> onStartedHandler)
    : mMsgServer{socketName, securityContextExceptions, std::move(incomingExecutor),
                 std::move(outcomingExecutor), onStartedHandler}
{
}

bool VehicleConfigMessageServer::initialize(
    std::function<void(common::UUID)> onNewConnectionHandler,
    std::function<void(common::UUID)> onConnectionClosedHanler)
{
    return mMsgServer.initialize(onNewConnectionHandler, onConnectionClosedHanler);
}

void VehicleConfigMessageServer::setMessageHandler(VehicleConfigMessageID messageID,
                                                   MSG_HANDLER_TYPE(, std::string, uint8_t),
                                                   VehicleConfigDaemon* daemon)
{
    mMsgServer.setMessageHandler(messageID, handler, daemon);
}

void VehicleConfigMessageServer::setMessageHandler(VehicleConfigMessageID messageID,
                                                   MSG_HANDLER_TYPE(, std::string, int32_t),
                                                   VehicleConfigDaemon* daemon)
{
    mMsgServer.setMessageHandler(messageID, handler, daemon);
}

void VehicleConfigMessageServer::setMessageHandler(VehicleConfigMessageID messageID,
                                                   MSG_HANDLER_TYPE(, std::string, std::string),
                                                   VehicleConfigDaemon* daemon)
{
    mMsgServer.setMessageHandler(messageID, handler, daemon);
}

void VehicleConfigMessageServer::setMessageHandler(VehicleConfigMessageID messageID,
                                                   MSG_HANDLER_TYPE(,
                                                                    std::string,
                                                                    std::vector<uint8_t>),
                                                   VehicleConfigDaemon* daemon)
{
    mMsgServer.setMessageHandler(messageID, handler, daemon);
}

void VehicleConfigMessageServer::setMessageHandler(VehicleConfigMessageID messageID,
                                                   MSG_HANDLER_TYPE(, std::string),
                                                   VehicleConfigDaemon* daemon)
{
    mMsgServer.setMessageHandler(messageID, handler, daemon);
}

void VehicleConfigMessageServer::setMessageHandler(VehicleConfigMessageID messageID,
                                                   MSG_HANDLER_TYPE(),
                                                   VehicleConfigDaemon* daemon)
{
    mMsgServer.setMessageHandler(messageID, handler, daemon);
}

void VehicleConfigMessageServer::sendMessage(SessionID sessionID,
                                             VehicleConfigMessageID messageID,
                                             common::UUID requestID,
                                             int result,
                                             uint8_t value)
{
    mMsgServer.sendMessage(sessionID, messageID, requestID, result, value);
}

void VehicleConfigMessageServer::sendMessage(SessionID sessionID,
                                             VehicleConfigMessageID messageID,
                                             common::UUID requestID,
                                             int result,
                                             int32_t value)
{
    mMsgServer.sendMessage(sessionID, messageID, requestID, result, value);
}

void VehicleConfigMessageServer::sendMessage(SessionID sessionID,
                                             VehicleConfigMessageID messageID,
                                             common::UUID requestID,
                                             int result,
                                             std::string value)
{
    mMsgServer.sendMessage(sessionID, messageID, requestID, result, value);
}

void VehicleConfigMessageServer::sendMessage(SessionID sessionID,
                                             VehicleConfigMessageID messageID,
                                             common::UUID requestID,
                                             int result,
                                             std::vector<uint8_t> value)
{
    mMsgServer.sendMessage(sessionID, messageID, requestID, result, value);
}

void VehicleConfigMessageServer::sendMessage(SessionID sessionID,
                                             VehicleConfigMessageID messageID,
                                             common::UUID requestID,
                                             int result,
                                             std::size_t value)
{
    mMsgServer.sendMessage(sessionID, messageID, requestID, result, value);
}

void VehicleConfigMessageServer::sendMessage(SessionID sessionID,
                                             VehicleConfigMessageID messageID,
                                             common::UUID requestID,
                                             int result,
                                             std::vector<KeyInfo> value)
{
    mMsgServer.sendMessage(sessionID, messageID, requestID, result, value);
}

void VehicleConfigMessageServer::sendMessage(SessionID sessionID,
                                             VehicleConfigMessageID messageID,
                                             common::UUID requestID,
                                             int result)
{
    mMsgServer.sendMessage(sessionID, messageID, requestID, result);
}

bool VehicleConfigMessageServer::start() { return mMsgServer.start(); }

}  // namespace impl
}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
