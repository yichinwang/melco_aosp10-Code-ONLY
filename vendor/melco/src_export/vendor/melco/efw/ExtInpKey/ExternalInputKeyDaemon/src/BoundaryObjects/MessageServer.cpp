/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because this class
// only delegate all calls to MessageServer class

#include "MessageServer.h"

#include <Executors.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

MessageServer::MessageServer()
{
    using common::SingleThreadExecutor;
    auto incomingExecutor = std::make_unique<SingleThreadExecutor>();
    auto outcomingExecutor = std::make_unique<SingleThreadExecutor>();

    const std::unordered_set<std::string> securityContextExceptions{
        "u:r:externalinputkeyservice_app:s0"};

    mMsgServer = std::make_unique<IMessageServer::MessageServer>(
        impl::kExtInputKeyDaemonSocketName, securityContextExceptions, std::move(incomingExecutor),
        std::move(outcomingExecutor));
}

auto MessageServer::initialize(OnNewConnectionHandler onNewConnectionHandler,
                               OnConnectionClosedHandler onConnectionClosedHandler) -> bool
{
    return mMsgServer->initialize(onNewConnectionHandler, onConnectionClosedHandler);
}

auto MessageServer::setSubscribeMsgHandler(OnSubscribeHandler handlerMethod,
                                           ExternalInputKeyDaemon* obj) -> void
{
    mMsgServer->setMessageHandler(EKeyCommand::Subscribe, handlerMethod, obj);
}

auto MessageServer::sendSubscribeResultMsg(SessionID sessionId,
                                           EKey key,
                                           EKeyPriority priority,
                                           Error result) -> void
{
    mMsgServer->sendMessage(sessionId, EKeyCommand::SubscribeResult, key, priority, result);
}

auto MessageServer::sendKeyEventMsg(SessionID sessionId,
                                    EKey key,
                                    EKeyPriority priority,
                                    EKeyEvent event) -> void
{
    mMsgServer->sendMessage(sessionId, EKeyCommand::Notification, key, priority, event);
}

auto MessageServer::setUnsubscribeMsgHandler(OnUnsubscribeHandler handlerMethod,
                                             ExternalInputKeyDaemon* obj) -> void
{
    mMsgServer->setMessageHandler(EKeyCommand::Unsubscribe, handlerMethod, obj);
}

auto MessageServer::sendUnsubscribeResultMsg(SessionID sessionId, Error result) -> void
{
    mMsgServer->sendMessage(sessionId, EKeyCommand::UnsubscribeResult, result);
}

auto MessageServer::setSubscribeListMsgHandler(OnSubscribeListHandler handlerMethod,
                                               ExternalInputKeyDaemon* obj) -> void
{
    mMsgServer->setMessageHandler(EKeyCommand::SubscribeList, handlerMethod, obj);
}

auto MessageServer::sendSubscribeListResultMsg(IMessageServer::SessionID sessionId, Error result)
    -> void
{
    // TODO: why this result is sent with those parameters? This is legacy.
    mMsgServer->sendMessage(sessionId, EKeyCommand::SubscribeResult, KEYS_COUNT, PRIORITY_MIN,
                            result);
}

auto MessageServer::setUnsubscribeAllMsgHandler(OnUnsubscribeAllHandler handlerMethod,
                                                ExternalInputKeyDaemon* obj) -> void
{
    mMsgServer->setMessageHandler(EKeyCommand::UnsubscribeAll, handlerMethod, obj);
}

auto MessageServer::sendUnsubscribeAllResultMsg(SessionID sessionId, Error result) -> void
{
    mMsgServer->sendMessage(sessionId, EKeyCommand::UnsubscribeAllResult, result);
}

auto MessageServer::setSubscribeLongPressMsgHandler(OnSubscribeLongPressHandler handlerMethod,
                                                    ExternalInputKeyDaemon* obj) -> void
{
    mMsgServer->setMessageHandler(EKeyCommand::SubscribeLongPress, handlerMethod, obj);
}

auto MessageServer::sendSubscribeLongPressResultMsg(SessionID sessionId, EKey key, Error result)
    -> void
{
    mMsgServer->sendMessage(sessionId, EKeyCommand::SubscribeLongPressResult, key, result);
}

auto MessageServer::sendStandAloneKeyLongPressEventMsg(SessionID sessionId, EKey key) -> void
{
    mMsgServer->sendMessage(sessionId, EKeyCommand::LongPressEvent, key);
}

auto MessageServer::setUnsubscribeLongPressMsgHandler(OnUnsubscribeLongPressHandler handlerMethod,
                                                      ExternalInputKeyDaemon* obj) -> void
{
    mMsgServer->setMessageHandler(EKeyCommand::UnsubscribeLongPress, handlerMethod, obj);
}

auto MessageServer::sendUnsubscribeLongPressResultMsg(SessionID sessionId, Error result) -> void
{
    mMsgServer->sendMessage(sessionId, EKeyCommand::UnsubscribeLongPressResult, result);
}

auto MessageServer::setSubscribeShortPressMsgHandler(OnSubscribeShortPressHandler handlerMethod,
                                                     ExternalInputKeyDaemon* obj) -> void
{
    mMsgServer->setMessageHandler(EKeyCommand::SubscribeShortPress, handlerMethod, obj);
}

auto MessageServer::sendSubscribeShortPressResultMsg(SessionID sessionId, EKey key, Error result)
    -> void
{
    mMsgServer->sendMessage(sessionId, EKeyCommand::SubscribeShortPressResult, key, result);
}

auto MessageServer::sendStandAloneKeyShortPressEventMsg(SessionID sessionId, EKey key) -> void
{
    mMsgServer->sendMessage(sessionId, EKeyCommand::ShortPressEvent, key);
}

auto MessageServer::setUnsubscribeShortPressMsgHandler(OnUnsubscribeShortPressHandler handlerMethod,
                                                       ExternalInputKeyDaemon* obj) -> void
{
    mMsgServer->setMessageHandler(EKeyCommand::UnsubscribeShortPress, handlerMethod, obj);
}

auto MessageServer::sendUnsubscribeShortPresResultMsg(SessionID sessionId, Error result) -> void
{
    mMsgServer->sendMessage(sessionId, EKeyCommand::UnsubscribeShortPressResult, result);
}

auto MessageServer::setRequestKeyEventProcessingMsgHandler(
    OnRequestKeyEventProcessingHandler handlerMethod,
    EiksKeyEventProvider* obj) -> void
{
    mMsgServer->setMessageHandler(EKeyCommand::RequestKeyEventProcessing, handlerMethod, obj);
}

auto MessageServer::setSubscribeAndroidFwKeyEventsMsgHandler(
    OnSubscribeAndroidFwKeyEventsHandler handlerMethod,
    IAndroidFwKeyEventSubscription* obj) -> void
{
    mMsgServer->setMessageHandler(EKeyCommand::SubscribeAndroidFwKeyEvents, handlerMethod, obj);
}

auto MessageServer::sendSubscribeAndroidFwKeyEventsResultMsg(SessionID sessionId, Error result)
    -> void
{
    mMsgServer->sendMessage(sessionId, EKeyCommand::SubscribeAndroidFwKeyEventsResult, result);
}

auto MessageServer::sendAndroidFwKeyEventMsg(SessionID sessionId, AndroidFwKey key, EKeyEvent event)
    -> void
{
    mMsgServer->sendMessage(sessionId, EKeyCommand::AndroidFwKeyEvent, key, event);
}

auto MessageServer::setSubscribeSecondPartyAppKeyEventsMsgHandler(
    OnSubscribeSecondPartyAppKeyEventsHandler handlerMethod,
    ISecondPartyAppKeyEventSubscription* obj) -> void
{
    mMsgServer->setMessageHandler(EKeyCommand::SubscribeSecondPartyAppKeyEvents, handlerMethod,
                                  obj);
}

auto MessageServer::sendSubscribeSecondPartyAppKeyEventsResultMsg(SessionID sessionId, Error result)
    -> void
{
    mMsgServer->sendMessage(sessionId, EKeyCommand::SubscribeSecondPartyAppKeyEventsResult, result);
}

auto MessageServer::sendSecondPartyAppKeyEventMsg(SessionID sessionId,
                                                  SecondPartyAppKey key,
                                                  EKeyEvent event) -> void
{
    mMsgServer->sendMessage(sessionId, EKeyCommand::SecondPartyAppKeyEvent, key, event);
}

auto MessageServer::setSuspendKeyEventsHandler(OnSetSuspendKeyEventsHandler handlerMethod,
                                               ISuspendKeySetter* obj) -> void
{
    mMsgServer->setMessageHandler(EKeyCommand::SuspendKeyEventsNotification, handlerMethod, obj);
}

auto MessageServer::sendSuspendKeyEventsResultMsg(SessionID sessionId, EKey key, Error result)
    -> void
{
    mMsgServer->sendMessage(sessionId, EKeyCommand::SuspendKeyEventsNotificationResult, key,
                            result);
}

auto MessageServer::setSuspendKeyEventsListHandler(onSetSuspendKeyEventsListHandler handlerMethod,
                                                   ISuspendKeySetter* obj) -> void
{
    mMsgServer->setMessageHandler(EKeyCommand::SuspendKeyEventsNotificationList, handlerMethod,
                                  obj);
}

auto MessageServer::sendSuspendKeyEventsListResultMsg(SessionID sessionId, Error result) -> void
{
    mMsgServer->sendMessage(sessionId, EKeyCommand::SuspendKeyEventsNotificationListResult, result);
}

auto MessageServer::setResumeKeyEventsHandler(OnSetResumeKeyEventsHandler handlerMethod,
                                              ISuspendKeySetter* obj) -> void
{
    mMsgServer->setMessageHandler(EKeyCommand::ResumeKeyEventsNotification, handlerMethod, obj);
}

auto MessageServer::sendResumeKeyEventsResultMsg(SessionID sessionId, EKey key, Error result)
    -> void
{
    mMsgServer->sendMessage(sessionId, EKeyCommand::ResumeKeyEventsNotificationResult, key, result);
}

auto MessageServer::setResumeKeyEventsListHandler(onSetResumeKeyEventsListHandler handlerMethod,
                                                  ISuspendKeySetter* obj) -> void
{
    mMsgServer->setMessageHandler(EKeyCommand::ResumeKeyEventsNotificationList, handlerMethod, obj);
}

auto MessageServer::sendResumeKeyEventsListResultMsg(SessionID sessionId, Error result) -> void
{
    mMsgServer->sendMessage(sessionId, EKeyCommand::ResumeKeyEventsNotificationListResult, result);
}

auto MessageServer::setSubscribeMonitorKeyMsgHandler(OnSubscribeMonitorKeyHandler handlerMethod,
                                                     ExternalInputKeyDaemon* obj) -> void
{
    mMsgServer->setMessageHandler(EKeyCommand::SubscribeMonitorKey, handlerMethod, obj);
}

auto MessageServer::sendSubscribeMonitorKeyResultMsg(SessionID sessionId, EKey key, Error result)
    -> void
{
    mMsgServer->sendMessage(sessionId, EKeyCommand::SubscribeMonitorResult, key, result);
}

auto MessageServer::sendMonitorKeyEventMsg(SessionID sessionId, EKey key, EKeyEvent event) -> void
{
    mMsgServer->sendMessage(sessionId, EKeyCommand::MonitorKeyEvent, key, event);
}

auto MessageServer::setUnsubscribeMonitorKeyMsgHandler(OnUnsubscribeMonitorKeyHandler handlerMethod,
                                                       ExternalInputKeyDaemon* obj) -> void
{
    mMsgServer->setMessageHandler(EKeyCommand::UnsubscribeMonitorKey, handlerMethod, obj);
}

auto MessageServer::sendUnsubscribeMonitorKeyResultMsg(SessionID sessionId, Error result) -> void
{
    mMsgServer->sendMessage(sessionId, EKeyCommand::UnsubscribeMonitorResult, result);
}

auto MessageServer::setSubscribeMonitorMsgHandler(OnSubscribeMonitorHandler handlerMethod,
                                                  ExternalInputKeyDaemon* obj) -> void
{
    mMsgServer->setMessageHandler(EKeyCommand::SubscribeMonitor, handlerMethod, obj);
}

auto MessageServer::sendSubscribeMonitorResultMsg(SessionID sessionId, Error result) -> void
{
    mMsgServer->sendMessage(sessionId, EKeyCommand::SubscribeMonitorResult, KEYS_COUNT, result);
}

auto MessageServer::setUnsubscribeMonitorMsgHandler(OnUnsubscribeMonitorHandler handlerMethod,
                                                    ExternalInputKeyDaemon* obj) -> void
{
    mMsgServer->setMessageHandler(EKeyCommand::UnsubscrubeMonitor, handlerMethod, obj);
}

auto MessageServer::sendUnsubscribeMonitorResultMsg(SessionID sessionId, Error result) -> void
{
    mMsgServer->sendMessage(sessionId, EKeyCommand::UnsubscribeMonitorResult, result);
}

auto MessageServer::setSubscribeMonitorKeyListHandler(
    OnSubscribeMonitorKeyListHandler handlerMethod,
    ExternalInputKeyDaemon* obj) -> void
{
    mMsgServer->setMessageHandler(EKeyCommand::SubscribeMonitorKeyList, handlerMethod, obj);
}

auto MessageServer::sendSubscribeMonitorKeyListResultMsg(SessionID sessionId, Error result) -> void
{
    // as "SubscribeMonitorResult" command is used for SubscribeMonitor and SubscribeMonitorKey
    // results, the default key id must be used it message
    mMsgServer->sendMessage(sessionId, EKeyCommand::SubscribeMonitorResult, KEYS_COUNT, result);
}

void MessageServer::setUnsubscribeMonitorKeyListHandler(
    MessageServer::onUnsubscribeMonitorKeyListHandler handlerMethod,
    ExternalInputKeyDaemon* obj)
{
    mMsgServer->setMessageHandler(EKeyCommand::UnsubscribeMonitorKeyList, handlerMethod, obj);
}

auto MessageServer::start() -> bool { return mMsgServer->start(); }

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
