/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ExternalInputKeyDaemon.h"
#include "ExternalInputKeyDaemonLog.h"

#include "Error.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {

using impl::EIKD;
using impl::EKeyCommand;
using impl::KeyMessage;
using impl::KeyState;
using impl::LogID;

using namespace std::placeholders;

ExternalInputKeyDaemon::ExternalInputKeyDaemon(
    std::unique_ptr<impl::IMessageServer> messageServer,
    std::unique_ptr<common::IExecutor> eventExecutor,
    std::unique_ptr<impl::IKeyStateManager> keyStateManager,
    std::unique_ptr<impl::IKeyTimerManager> keyTimerManager,
    std::unique_ptr<impl::IConfigProvider> configProvider)
    : mMessageServer(std::move(messageServer))
    , mEventExecutor(std::move(eventExecutor))
    , mKeyStateManager(std::move(keyStateManager))
    , mKeyTimerManager(std::move(keyTimerManager))
    , mConfigProvider{std::move(configProvider)}

    , mLongPressDetectionTime{mConfigProvider->getLongPressDetectionTime()}

    , mListenerManager{}

    , mMonitorManager{}

    , mKeyConverter{}
    , mSuspendKeyRequests{mKeyConverter}
    , mSuspendedKeyManager{mSuspendKeyRequests, *mMessageServer}

    , mKeyEventDispatcherHolder{*mMessageServer,      mListenerManager, mMonitorManager,
                                mMonitorKeyConverter, mKeyConverter,    mSuspendKeyRequests}
    , mKeyEventProvider{mKeyEventDispatcherHolder.getIKeyEventProcessor(), *mKeyTimerManager,
                        mLongPressDetectionTime, *mEventExecutor}

    , mEiksKeyEventDispatcherHolder{mKeyEventDispatcherHolder.getEiksKeyEventProcessor(),
                                    mKeyConverter}
    , mEiksKeyEventProvider{mEiksKeyEventDispatcherHolder.getEiksKeyEventProcessor(),
                            *mEventExecutor}
{
}

ExternalInputKeyDaemon::~ExternalInputKeyDaemon() {}

void ExternalInputKeyDaemon::start()
{
    mKeyStateManager->initialize(
        std::bind(&impl::KeyEventProvider::onKeyStateChanged, &mKeyEventProvider, _1, _2, _3));

    mMessageServer->initialize(std::bind(&ExternalInputKeyDaemon::onClientConnected, this, _1),
                               std::bind(&ExternalInputKeyDaemon::onClientDisconnected, this, _1));

    mMessageServer->setSubscribeMsgHandler(&ExternalInputKeyDaemon::onSubscribe, this);
    mMessageServer->setUnsubscribeMsgHandler(&ExternalInputKeyDaemon::onUnsubscribe, this);

    mMessageServer->setSubscribeListMsgHandler(&ExternalInputKeyDaemon::onSubscribeList, this);
    mMessageServer->setUnsubscribeAllMsgHandler(&ExternalInputKeyDaemon::onUnsubscribeAll, this);

    mMessageServer->setSubscribeLongPressMsgHandler(&ExternalInputKeyDaemon::onSubscribeLongPress,
                                                    this);
    mMessageServer->setUnsubscribeLongPressMsgHandler(
        &ExternalInputKeyDaemon::onUnsubscribeLongPress, this);

    mMessageServer->setSubscribeShortPressMsgHandler(&ExternalInputKeyDaemon::onSubscribeShortPress,
                                                     this);
    mMessageServer->setUnsubscribeShortPressMsgHandler(
        &ExternalInputKeyDaemon::onUnsubscribeShortPress, this);

    mMessageServer->setRequestKeyEventProcessingMsgHandler(
        &impl::EiksKeyEventProvider::onRequestKeyEventProcessing, &mEiksKeyEventProvider);

    mMessageServer->setSubscribeAndroidFwKeyEventsMsgHandler(
        &impl::IAndroidFwKeyEventSubscription::onSubscribeAndroidFwKeyEvents,
        &mKeyEventDispatcherHolder.getIAndroidFwKeyEventSubscription());

    mMessageServer->setSubscribeSecondPartyAppKeyEventsMsgHandler(
        &impl::ISecondPartyAppKeyEventSubscription::onSubscribeSecondPartyAppKeyEvents,
        &mKeyEventDispatcherHolder.getISecondPartyAppKeyEventSubscription());

    mMessageServer->setSuspendKeyEventsHandler(&impl::ISuspendKeySetter::suspendKeyEvents,
                                               &mSuspendedKeyManager);
    mMessageServer->setSuspendKeyEventsListHandler(&impl::ISuspendKeySetter::suspendKeyEvents,
                                                   &mSuspendedKeyManager);

    mMessageServer->setResumeKeyEventsHandler(&impl::ISuspendKeySetter::resumeKeyEvents,
                                              &mSuspendedKeyManager);
    mMessageServer->setResumeKeyEventsListHandler(&impl::ISuspendKeySetter::resumeKeyEvents,
                                                  &mSuspendedKeyManager);

    mMessageServer->setSubscribeMonitorKeyMsgHandler(&ExternalInputKeyDaemon::onSubscribeMonitorKey,
                                                     this);
    mMessageServer->setUnsubscribeMonitorKeyMsgHandler(
        &ExternalInputKeyDaemon::onUnsubscribeMonitorKey, this);
    mMessageServer->setSubscribeMonitorMsgHandler(&ExternalInputKeyDaemon::onSubscribeMonitor,
                                                  this);
    mMessageServer->setUnsubscribeMonitorMsgHandler(&ExternalInputKeyDaemon::onUnsubscribeMonitor,
                                                    this);
    mMessageServer->setSubscribeMonitorKeyListHandler(
        &ExternalInputKeyDaemon::onSubscribeMonitorKeyList, this);
    mMessageServer->setUnsubscribeMonitorKeyListHandler(
        &ExternalInputKeyDaemon::onUnsubscribeMonitorKeyList, this);

    MLOGD(EIKD, LogID::ExternalInputKeyDaemon_start_Started,
          static_cast<int32_t>(mLongPressDetectionTime.count()));

    mMessageServer->start();
}

void ExternalInputKeyDaemon::onClientConnected(SessionID sessionID)
{
    MLOGD(EIKD, LogID::ExternalInputKeyDaemon_onClientConnected_Client_connected,
          sessionID.toString());
}

void ExternalInputKeyDaemon::onClientDisconnected(SessionID sessionID)
{
    mListenerManager.removeListener(sessionID);
    mSuspendedKeyManager.onClientDisconnected(sessionID);
    mMonitorManager.removeMonitorListener(sessionID);
    MLOGD(EIKD, LogID::ExternalInputKeyDaemon_onClientDisconnected_Client_disconnected,
          sessionID.toString());
}

void ExternalInputKeyDaemon::onSubscribe(SessionID sessionID, KeyPriority keyPriority)
{
    EKey key = keyPriority.first;
    EKeyPriority priority = keyPriority.second;

    common::Error result = mListenerManager.addPressListener(key, priority, sessionID);
    mMessageServer->sendSubscribeResultMsg(sessionID, key, priority, result);

    switch (result) {
    case common::Error::ERR_SUCCESS:
        MLOGD(EIKD, LogID::ExternalInputKeyDaemon_onSubscribe_Client_subscribed,
              sessionID.toString(), static_cast<uint8_t>(key), priority);
        break;
    case common::Error::ERR_ACCESS_DENIED:
        MLOGD(EIKD, LogID::ExternalInputKeyDaemon_onSubscribe_Client_cant_subscribe_monitored_key,
              sessionID.toString(), static_cast<uint8_t>(key), priority);
        break;
    default:
        MLOGD(EIKD, LogID::ExternalInputKeyDaemon_onSubscribe_Client_cant_subscribe,
              sessionID.toString(), static_cast<uint8_t>(key), priority);
    }
}

void ExternalInputKeyDaemon::onUnsubscribe(SessionID sessionID, KeyPriority keyPriority)
{
    bool success = mListenerManager.removePressListener(keyPriority.first, sessionID);
    if (success) {
        MLOGD(EIKD, LogID::ExternalInputKeyDaemon_onUnsubscribe_Client_unsubscribed,
              sessionID.toString(), static_cast<uint8_t>(keyPriority.first));
    }
    mMessageServer->sendUnsubscribeResultMsg(sessionID, success ? common::Error::ERR_SUCCESS
                                                                : common::Error::ERR_FAILED);
}

void ExternalInputKeyDaemon::onSubscribeList(SessionID sessionID, std::vector<KeyPriority> keys)
{
    common::Error result = common::Error::ERR_SUCCESS;

    for (auto i = keys.begin(); i != keys.end(); ++i) {
        result = mListenerManager.addPressListener(i->first, i->second, sessionID);
        if (result != common::Error::ERR_SUCCESS) {
            if (result == common::Error::ERR_ACCESS_DENIED) {
                MLOGD(
                    EIKD,
                    LogID::
                        ExternalInputKeyDaemon_onSubscribeList_Client_cant_subscribe_monitored_key,
                    sessionID.toString(), static_cast<uint8_t>(i->first), i->second);
            }
            else {
                MLOGD(EIKD, LogID::ExternalInputKeyDaemon_onSubscribeList_Client_cant_subscribe,
                      sessionID.toString(), static_cast<uint8_t>(i->first), i->second);
            }

            for (auto j = std::make_reverse_iterator(i); j != keys.rend(); ++j) {
                mListenerManager.removePressListener(j->first, sessionID);
            }
            break;
        }
    }

    mMessageServer->sendSubscribeListResultMsg(sessionID, result);
    if (result == common::Error::ERR_SUCCESS) {
        MLOGD(EIKD, LogID::ExternalInputKeyDaemon_onSubscribeList_Client_subscribed_number_of_keys,
              sessionID.toString(), keys.size());
    }
}

void ExternalInputKeyDaemon::onUnsubscribeAll(SessionID sessionID)
{
    bool success = mListenerManager.removePressListener(sessionID);
    if (success) {
        MLOGD(EIKD,
              LogID::ExternalInputKeyDaemon_onUnsubscribeAll_Client_unsubscribed_from_all_keys,
              sessionID.toString());
    }
    mMessageServer->sendUnsubscribeAllResultMsg(sessionID, success ? common::Error::ERR_SUCCESS
                                                                   : common::Error::ERR_FAILED);
}

void ExternalInputKeyDaemon::onSubscribeLongPress(SessionID sessionID, EKey key)
{
    common::Error result = mListenerManager.addLongPressListener(key, sessionID);
    mMessageServer->sendSubscribeLongPressResultMsg(sessionID, key, result);

    switch (result) {
    case common::Error::ERR_SUCCESS:
        MLOGD(EIKD, LogID::ExternalInputKeyDaemon_onSubscribeLongPress_Client_subscribed,
              sessionID.toString(), static_cast<uint8_t>(key));
        break;
    case common::Error::ERR_ACCESS_DENIED:
        MLOGD(
            EIKD,
            LogID::ExternalInputKeyDaemon_onSubscribeLongPress_Client_cant_subscribe_monitored_key,
            sessionID.toString(), static_cast<uint8_t>(key));
        break;
    default:
        MLOGD(EIKD, LogID::ExternalInputKeyDaemon_onSubscribeLongPress_Client_cant_subscribe,
              sessionID.toString(), static_cast<uint8_t>(key));
    }
}

void ExternalInputKeyDaemon::onUnsubscribeLongPress(SessionID sessionID, EKey key)
{
    bool success = mListenerManager.removeLongPressListener(key, sessionID);
    if (success) {
        MLOGD(EIKD, LogID::ExternalInputKeyDaemon_onUnsubscribeLongPress_Client_unsubscribed,
              sessionID.toString(), static_cast<uint8_t>(key));
    }
    mMessageServer->sendUnsubscribeLongPressResultMsg(
        sessionID, success ? common::Error::ERR_SUCCESS : common::Error::ERR_FAILED);
}

void ExternalInputKeyDaemon::onSubscribeShortPress(SessionID sessionID, EKey key)
{
    common::Error result = mListenerManager.addShortPressListener(key, sessionID);
    mMessageServer->sendSubscribeShortPressResultMsg(sessionID, key, result);

    switch (result) {
    case common::Error::ERR_SUCCESS:
        MLOGD(EIKD, LogID::ExternalInputKeyDaemon_onSubscribeShortPress_Client_subscribed,
              sessionID.toString(), static_cast<uint8_t>(key));
        break;
    case common::Error::ERR_ACCESS_DENIED:
        MLOGD(
            EIKD,
            LogID::ExternalInputKeyDaemon_onSubscribeShortPress_Client_cant_subscribe_monitored_key,
            sessionID.toString(), static_cast<uint8_t>(key));
        break;
    default:
        MLOGD(EIKD, LogID::ExternalInputKeyDaemon_onSubscribeShortPress_Client_cant_subscribe,
              sessionID.toString(), static_cast<uint8_t>(key));
    }
}

void ExternalInputKeyDaemon::onUnsubscribeShortPress(SessionID sessionID, EKey key)
{
    bool success = mListenerManager.removeShortPressListener(key, sessionID);
    if (success) {
        MLOGD(EIKD, LogID::ExternalInputKeyDaemon_onUnsubscribeShortPress_Client_unsubscribed,
              sessionID.toString(), static_cast<uint8_t>(key));
    }
    mMessageServer->sendUnsubscribeShortPresResultMsg(
        sessionID, success ? common::Error::ERR_SUCCESS : common::Error::ERR_FAILED);
}

void ExternalInputKeyDaemon::onSubscribeMonitorKey(ExternalInputKeyDaemon::SessionID sessionID,
                                                   EKey key)
{
    bool success = mMonitorManager.addMonitorListener(key, sessionID);
    mMessageServer->sendSubscribeMonitorKeyResultMsg(
        sessionID, key, success ? common::Error::ERR_SUCCESS : common::Error::ERR_FAILED);
    if (success) {
        MLOGD(EIKD, LogID::ExternalInputKeyDaemon_onSubscribeMonitorKey_Client_subscribed,
              sessionID.toString(), static_cast<uint8_t>(key));
    }
    else {
        MLOGD(EIKD, LogID::ExternalInputKeyDaemon_onSubscribeMonitorKey_Client_cant_subscribe,
              sessionID.toString(), static_cast<uint8_t>(key));
    }
}

void ExternalInputKeyDaemon::onUnsubscribeMonitorKey(ExternalInputKeyDaemon::SessionID sessionID,
                                                     EKey key)
{
    bool success = mMonitorManager.removeMonitorKeyListener(key, sessionID);
    if (success) {
        MLOGD(EIKD, LogID::ExternalInputKeyDaemon_onUnsubscrubeMonitorKey_Client_unsubscribed,
              sessionID.toString(), static_cast<u_int>(key));
    }
    mMessageServer->sendUnsubscribeMonitorKeyResultMsg(
        sessionID, success ? common::Error::ERR_SUCCESS : common::Error::ERR_FAILED);
}

void ExternalInputKeyDaemon::onSubscribeMonitor(ExternalInputKeyDaemon::SessionID sessionID)
{
    common::Error result = common::Error::ERR_SUCCESS;

    for (int key = EKey::BROWSE_ENTER; key != EKey::KEYS_COUNT; ++key) {
        if (!mMonitorManager.addMonitorListener(static_cast<EKey>(key), sessionID)) {
            MLOGD(EIKD, LogID::ExternalInputKeyDaemon_onSubscribeMonitor_Client_cant_subscribe,
                  sessionID.toString(), key);
            for (int i = key; i >= EKey::BROWSE_ENTER; --i) {
                mMonitorManager.removeMonitorKeyListener(static_cast<EKey>(i), sessionID);
            }
            result = common::Error::ERR_FAILED;
            break;
        }
    }

    mMessageServer->sendSubscribeMonitorResultMsg(sessionID, result);
    if (result == common::Error::ERR_SUCCESS) {
        MLOGD(EIKD, LogID::ExternalInputKeyDaemon_onSubscribeMonitor_Client_subscribed,
              sessionID.toString());
    }
}

void ExternalInputKeyDaemon::onUnsubscribeMonitor(ExternalInputKeyDaemon::SessionID sessionID)
{
    bool success = mMonitorManager.removeMonitorListener(sessionID);
    if (success) {
        MLOGD(EIKD, LogID::ExternalInputKeyDaemon_onUnsubcsribeMonitor_Client_unsubscribed);
    }

    mMessageServer->sendUnsubscribeMonitorResultMsg(sessionID, success ? common::Error::ERR_SUCCESS
                                                                       : common::Error::ERR_FAILED);
}

void ExternalInputKeyDaemon::onSubscribeMonitorKeyList(ExternalInputKeyDaemon::SessionID sessionID,
                                                       std::vector<EKey> keys)
{
    common::Error result = common::Error::ERR_SUCCESS;

    for (auto key = keys.begin(); key != keys.end(); key++) {
        if (!mMonitorManager.addMonitorListener(*key, sessionID)) {
            MLOGD(EIKD,
                  LogID::ExternalInputKeyDaemon_onSubscribeMonitorKeyList_Client_cant_subscribe,
                  sessionID.toString(), static_cast<uint8_t>(*key));
            for (auto i = std::make_reverse_iterator(key); i != keys.rend(); ++i) {
                mMonitorManager.removeMonitorKeyListener(keys[*i], sessionID);
            }
            result = common::Error::ERR_FAILED;
            break;
        }
    }

    mMessageServer->sendSubscribeMonitorKeyListResultMsg(sessionID, result);
    if (result == common::Error::ERR_SUCCESS) {
        MLOGD(EIKD, LogID::ExternalInputKeyDaemon_onSubscribeMonitorKeyList_Client_subscribed,
              sessionID.toString());
    }
}

void ExternalInputKeyDaemon::onUnsubscribeMonitorKeyList(
    ExternalInputKeyDaemon::SessionID sessionId,
    std::vector<EKey> keys)
{
    for (auto key : keys) {
        bool success = mMonitorManager.removeMonitorKeyListener(key, sessionId);
        if (success) {
            MLOGD(EIKD,
                  LogID::ExternalInputKeyDaemon_onUnsubscribeMonitorKeyList_Client_unsubscribed,
                  sessionId.toString(), static_cast<uint8_t>(key));
        }
        mMessageServer->sendUnsubscribeMonitorKeyResultMsg(
            sessionId, success ? common::Error::ERR_SUCCESS : common::Error::ERR_FAILED);
    }
}

}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
