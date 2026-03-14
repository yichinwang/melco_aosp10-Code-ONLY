/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because this needed solely for logging purposes
// and has no logic.

#include "ExternalInputKeyDaemonLog.h"

#include "Log.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

using common::DisplayTypeDecInt32;
using common::DisplayTypeDecInt8;
using common::DisplayTypeDecUInt64;
using common::DisplayTypeDecUInt8;
using common::DisplayTypeString;

void InitializeExternalInputKeyLogMessages()
{
    const common::LogMessageFormats externalInputKeyLogMessages = {
        //{debug_str, "EIKD. [DEBUG]: [%s]", {DisplayTypeString{1024, "debug string"}}},

        {ExternalInputKeyDaemon_start_Started, "EIKD. ExternalInputKeyDaemon::start: Started"},

        {ExternalInputKeyDaemon_onClientConnected_Client_connected,
         "EIKD. ExternalInputKeyDaemon::onClientConnected: Client connected, Session ID [%s]",
         {DisplayTypeString{36, "Session ID"}}},

        {ExternalInputKeyDaemon_onClientDisconnected_Client_disconnected,
         "EIKD. ExternalInputKeyDaemon::onClientDisconnected: Client disconnected, Session ID [%s]",
         {DisplayTypeString{36, "Session ID"}}},

        {ExternalInputKeyDaemon_onSubscribe_Client_subscribed,
         "EIKD. ExternalInputKeyDaemon::onSubscribe: Client subscribed, Session ID [%s], key [%d], "
         "priority [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"},
          DisplayTypeDecUInt8{"Priority"}}},

        {ExternalInputKeyDaemon_onSubscribe_Client_cant_subscribe,
         "EIKD. ExternalInputKeyDaemon::onSubscribe: Client can't subscribe, Session ID [%s], key "
         "[%d], priority [%d]. Key is occupied?",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"},
          DisplayTypeDecUInt8{"Priority"}}},

        {ExternalInputKeyDaemon_onSubscribe_Client_cant_subscribe_monitored_key,
         "EIKD. ExternalInputKeyDaemon::onSubscribe: Client can't subscribe, Session ID [%s], key "
         "[%d], priority [%d]. Key not allowed for subscription.",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"},
          DisplayTypeDecUInt8{"Priority"}}},

        {ExternalInputKeyDaemon_onUnsubscribe_Client_unsubscribed,
         "EIKD. ExternalInputKeyDaemon::onUnsubscribe: Client unsubscribed, Session ID [%s], key "
         "[%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"}}},

        {ExternalInputKeyDaemon_onSubscribeList_Client_subscribed_number_of_keys,
         "EIKD. ExternalInputKeyDaemon::onSubscribeList: Client subscribed, Session ID [%s], "
         "number of keys [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt64{"Number of keys"}}},

        {ExternalInputKeyDaemon_onSubscribeList_Client_cant_subscribe,
         "EIKD. ExternalInputKeyDaemon::onSubscribeList: Client can't subscribe, Session ID [%s], "
         "key [%d], priority [%d]. Key is occupied?",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"},
          DisplayTypeDecUInt8{"Priority"}}},

        {ExternalInputKeyDaemon_onSubscribeList_Client_cant_subscribe_monitored_key,
         "EIKD. ExternalInputKeyDaemon::onSubscribeList: Client can't subscribe, Session ID [%s], "
         "key [%d], priority [%d]. Key not allowed for subscription.",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"},
          DisplayTypeDecUInt8{"Priority"}}},

        {ExternalInputKeyDaemon_onUnsubscribeAll_Client_unsubscribed_from_all_keys,
         "EIKD. ExternalInputKeyDaemon::onUnsubscribeAll: Client unsubscribed from all keys, "
         "Session ID [%s]",
         {DisplayTypeString{36, "Session ID"}}},

        {ExternalInputKeyDaemon_onSubscribeLongPress_Client_subscribed,
         "EIKD. ExternalInputKeyDaemon::onSubscribeLongPress: Client subscribed, Session ID [%s], "
         "key [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"}}},

        {ExternalInputKeyDaemon_onSubscribeLongPress_Client_cant_subscribe,
         "EIKD. ExternalInputKeyDaemon::onSubscribeLongPress: Client can't subscribe, Session ID "
         "[%s], key [%d]. Key is occupied?",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"}}},

        {ExternalInputKeyDaemon_onSubscribeLongPress_Client_cant_subscribe_monitored_key,
         "EIKD. ExternalInputKeyDaemon::onSubscribeLongPress: Client can't subscribe, Session ID "
         "[%s], key [%d]. Key not allowed for subscription.",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"}}},

        {ExternalInputKeyDaemon_onUnsubscribeLongPress_Client_unsubscribed,
         "EIKD. ExternalInputKeyDaemon::onUnsubscribeLongPress: Client unsubscribed, Session ID "
         "[%s], key [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"}}},

        {ExternalInputKeyDaemon_onSubscribeShortPress_Client_subscribed,
         "EIKD. ExternalInputKeyDaemon::onSubscribeShortPress: Client subscribed, Session ID [%s], "
         "key [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"}}},

        {ExternalInputKeyDaemon_onSubscribeShortPress_Client_cant_subscribe,
         "EIKD. ExternalInputKeyDaemon::onSubscribeShortPress: Client can't subscribe, Session ID "
         "[%s], key [%d]. Key is occupied?",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"}}},

        {ExternalInputKeyDaemon_onSubscribeShortPress_Client_cant_subscribe_monitored_key,
         "EIKD. ExternalInputKeyDaemon::onSubscribeShortPress: Client can't subscribe, Session ID "
         "[%s], key [%d]. Key not allowed for subscription.",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"}}},

        {ExternalInputKeyDaemon_onUnsubscribeShortPress_Client_unsubscribed,
         "EIKD. ExternalInputKeyDaemon::onUnsubscribeShortPress: Client unsubscribed, Session ID "
         "[%s], key [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"}}},

        {ExternalInputKeyDaemon_onKeyPressed_keyUniqueId,
         "EIKD. ExternalInputKeyDaemon::onKeyPressed: keyUniqueId [%d]",
         {DisplayTypeDecUInt8{"keyUniqueId"}}},

        {ExternalInputKeyDaemon_keyReleaseHandler_Key,
         "EIKD. ExternalInputKeyDaemon::keyReleaseHandler: Key [%d]",
         {DisplayTypeDecUInt8{"Key"}}},

        {ExternalInputKeyDaemon_onLongPressDetected_Key,
         "EIKD. ExternalInputKeyDaemon::onLongPressDetected: Key [%d]",
         {DisplayTypeDecUInt8{"Key"}}},

        {ExternalInputKeyDaemon_onKeyPressed_Send_PRESS_event_to_client,
         "EIKD. ExternalInputKeyDaemon::onKeyPressed: Send PRESS event to client, Session ID "
         "[%s], key [%d], priority [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"},
          DisplayTypeDecUInt8{"Priority"}}},

        {ExternalInputKeyDaemon_keyReleaseHandler_Send_SHORT_PRESS_to_client,
         "EIKD. ExternalInputKeyDaemon::keyReleaseHandler: Send SHORT_PRESS event to client, "
         "Session ID [%s], key [%d], priority [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"},
          DisplayTypeDecUInt8{"Priority"}}},

        {ExternalInputKeyDaemon_keyReleaseHandler_Send_RELEASE_to_client,
         "EIKD. ExternalInputKeyDaemon::keyReleaseHandler: Send RELEASE event to client, "
         "Session ID [%s], key [%d], priority [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"},
          DisplayTypeDecUInt8{"Priority"}}},

        {ExternalInputKeyDaemon_onLongPressDetected_Send_LONG_PRESS_to_client,
         "EIKD. ExternalInputKeyDaemon::onLongPressDetected: Send LONG_PRESS event to client, "
         "Session ID [%s], key [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"}}},

        {ExternalInputKeyDaemon_onLongPressDetected_Send_stand_alone_LONG_PRESS,
         "EIKD. ExternalInputKeyDaemon::onLongPressDetected: Send stand-alone LONG_PRESS event "
         "to client, Session ID [%s], key [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"}}},

        {ExternalInputKeyDaemon_onSubscribeMonitorKey_Client_subscribed,
         "EIKD. ExternalInputKeyDaemon::onSubscrubeMonitorKey: Client subscribed: Session ID [%s], "
         "key [%d].",
         {DisplayTypeString(128, "id"), DisplayTypeDecInt32{"key"}}},

        {ExternalInputKeyDaemon_onSubscribeMonitorKey_Client_cant_subscribe,
         "EIKD. ExternalInputKeyDaemon::onSubscribeMonitorKey: Client can't subscribe: Session ID "
         "[%d], key [%d],",
         {DisplayTypeString(128, "id"), DisplayTypeDecInt32{"key"}}},

        {ExternalInputKeyDaemon_onUnsubscrubeMonitorKey_Client_unsubscribed,
         "EIKD. ExternalInputKeyDaemon::onUnsubscrubeMonitorKey: Client unsubscribed: Session ID "
         "[%s], key [%d].",
         {DisplayTypeString(128, "id"), DisplayTypeDecInt32("key")}},

        {ExternalInputKeyDaemon_onSubscribeMonitor_Client_cant_subscribe,
         "EIKD. ExternalInputKeyDaemon::onSubscribeMonitor: client can't subscribe. Session ID "
         "[%s], key [%d].",
         {DisplayTypeString(128, "id"), DisplayTypeDecInt32("key")}},

        {ExternalInputKeyDaemon_onSubscribeMonitor_Client_subscribed,
         "EIKD. ExternalInputDaemon::onSubscribeMonitor: Client subscribed: Session ID [%s].",
         {DisplayTypeString(128, "id")}},

        {ExternalInputKeyDaemon_onUnsubcsribeMonitor_Client_unsubscribed,
         "EIKD. ExternalInputKeyDaemon::onUnsubscribeMonitor: Client unsubscribed: Session ID "
         "[%s].",
         {DisplayTypeString(128, "id")}},

        {ExternalInputKeyDaemon_onSubscribeMonitorKeyList_Client_cant_subscribe,
         "EIKD. ExternalInputKeyDaemon::onSubscribeMonitorKeyList: Client can't subscribe. Session "
         "ID [%s], key [%d]",
         {DisplayTypeString(128, "id"), DisplayTypeDecInt32("key")}},

        {ExternalInputKeyDaemon_onSubscribeMonitorKeyList_Client_subscribed,
         "EIKD. ExternalInputKeyDaemon::onSubscribeMonitorKeyList: Client subscribed: Session ID "
         "[%s].",
         {DisplayTypeString(128, "id")}},

        {ExternalInputKeyDaemon_onUnsubscribeMonitorKeyList_Client_unsubscribed,
         "EIKD. ExternalInputKeyDaemon::onUnsubscribeMonitorKeyList: Client unsubscribed: Sessin "
         "ID [%s], key[%d].",
         {DisplayTypeString(128, "id"), DisplayTypeDecInt32("key")}},

        {KeyStateManager_onNotificationReceived_Key_pressed,
         "EIKD. KeyStateManager::onNotificationReceived: Key pressed, KeyUniqueId [%d]",
         {DisplayTypeDecUInt8{"KeyUniqueId"}}},

        {KeyStateManager_onNotificationReceived_Key_released,
         "EIKD. KeyStateManager::onNotificationReceived: Key released, KeyUniqueId [%d]",
         {DisplayTypeDecUInt8{"KeyUniqueId"}}},

        {KeyStateManager_onNotificationReceived_Knob_turned,
         "EIKD. KeyStateManager::onNotificationReceived: Knob turned, KeyUniqueId [%d], value [%d]",
         {DisplayTypeDecUInt8{"KeyUniqueId"}, {DisplayTypeDecInt8{"value"}}}},

        {KeyStateManager_onNotificationReceived_Key_index_is_out_of_range,
         "EIKD. KeyStateManager::onNotificationReceived: KeyIndex [%d] is out of range",
         {DisplayTypeDecUInt8{"KeyIndex"}}},

        {KeyStateManager_initialize_CpuCom_initialization_failed,
         "EIKD. KeyStateManager::initialize: CpuCom initialization failed"},

        {KeyStateManager_initialize_CpuCom_connection_attempt_failed,
         "EIKD. KeyStateManager::initialize: CpuCom connection attempt failed"},

        {AndroidFwKeyEventNotifier_onSubscribeAndroidFwKeyEvents_Listener_is_set,
         "EIKD. AndroidFwKeyEventNotifier::onSubscribeAndroidFwKeyEvents: Listener is set, "
         "Session ID [%s]",
         {DisplayTypeString{36, "Session ID"}}},

        {AndroidFwKeyEventNotifier_onSubscribeAndroidFwKeyEvents_Listener_is_reset,
         "EIKD. AndroidFwKeyEventNotifier::onSubscribeAndroidFwKeyEvents: Listener is reset, "
         "Session ID [%s]",
         {DisplayTypeString{36, "Session ID"}}},

        {AndroidFwKeyEventNotifier_notifyKeyPressEvent_No_listener_to_notify,
         "EIKD. AndroidFwKeyEventNotifier::notifyKeyPressEvent: No listener to notify"},

        {AndroidFwKeyEventNotifier_notifyKeyPressEvent_Send_PRESS_event_to_client,
         "EIKD. AndroidFwKeyEventNotifier::notifyKeyPressEvent: Send PRESS event to client, "
         "Session ID [%s], key [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"}}},

        {AndroidFwKeyEventNotifier_notifyKeyShortPressEvent_Send_SHORT_PRESS_to_client,
         "EIKD. AndroidFwKeyEventNotifier::notifyKeyShortPressEvent: Send SHORT_PRESS event to "
         "client, Session ID [%s], key [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"}}},

        {AndroidFwKeyEventNotifier_notifyKeyLongPressEvent_Send_LONG_PRESS_to_client,
         "EIKD. AndroidFwKeyEventNotifier::notifyKeyLongPressEvent: Send LONG_PRESS event to "
         "client, Session ID [%s], key [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"}}},

        {AndroidFwKeyEventNotifier_notifyKeyReleaseEvent_Send_RELEASE_to_client,
         "EIKD. AndroidFwKeyEventNotifier::notifyKeyReleaseEvent: Send RELEASE event to "
         "client, Session ID [%s], key [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"}}},

        {AndroidFwKeyEventNotifier_notifyKnobTurnEvent_Not_implemented,
         "EIKD. AndroidFwKeyEventNotifier::notifyKnobTurnEvent: Not implemented"},

        {KeyEventNotifier_notifyKeyPressEvent_Send_PRESS_event_to_client,
         "EIKD. KeyEventNotifier::notifyKeyPressEvent: Send PRESS event to client, "
         "Session ID [%s], key [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"}}},

        {KeyEventNotifier_notifyKeyLongPressEvent_Send_LONG_PRESS_to_client,
         "EIKD. KeyEventNotifier::notifyKeyLongPressEvent: Send LONG_PRESS event to "
         "client, Session ID [%s], key [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"}}},

        {KeyEventNotifier_notifyStandAloneKeyLongPressEvent_Send_LONG_PRESS_to_client,
         "EIKD. KeyEventNotifier::notifyStandAloneKeyLongPressEvent: Send LONG_PRESS event to "
         "client, Session ID [%s], key [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"}}},

        {KeyEventNotifier_notifyKeyShortPressEvent_Send_SHORT_PRESS_to_client,
         "EIKD. KeyEventNotifier::notifyKeyShortPressEvent: Send SHORT_PRESS event to "
         "client, Session ID [%s], key [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"}}},

        {KeyEventNotifier_notifyKeyReleaseEvent_Send_RELEASE_to_client,
         "EIKD. KeyEventNotifier::notifyKeyReleaseEvent: Send RELEASE event to "
         "client, Session ID [%s], key [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"}}},

        {KeyEventNotifier_notifyKnobTurnEvent_Send_KNOB_TURN_to_client,
         "EIKD. KeyEventNotifier::notifyKnobTurnEvent: Send KNOB_TURN event to client,"
         "Session ID [%s], key [%d], priority [%d], value [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"},
          DisplayTypeDecUInt8{"Priority"}, DisplayTypeDecInt8{"Value"}}},

        {KeyEventNotifier_notifyStandAloneKeyShortPressEvent_Send_SHORT_PRESS_to_client,
         "EIKD. KeyEventNotifier::notifyStandAloneKeyShortPressEvent: Send SHORT_PRESS event to "
         "client, Session ID [%s], key [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"}}},

        {SecondPartyAppKeyEventNotifier_onSubscribeSecondPartyAppKeyEvents_Listener_is_set,
         "EIKD. SecondPartyAppKeyEventNotifier::onSubscribeSecondPartyAppKeyEvents: Listener is "
         "set, Session ID [%s]",
         {DisplayTypeString{36, "Session ID"}}},

        {SecondPartyAppKeyEventNotifier_onSubscribeSecondPartyAppKeyEvents_Listener_is_reset,
         "EIKD. SecondPartyAppKeyEventNotifier::onSubscribeSecondPartyAppKeyEvents: Listener is "
         "reset, Session ID [%s]",
         {DisplayTypeString{36, "Session ID"}}},

        {SecondPartyAppKeyEventNotifier_notifyKeyPressEvent_No_listener_to_notify,
         "EIKD. SecondPartyAppKeyEventNotifier::notifyKeyPressEvent: No listener to notify"},

        {SecondPartyAppKeyEventNotifier_notifyKeyPressEvent_Send_PRESS_event_to_client,
         "EIKD. SecondPartyAppKeyEventNotifier::notifyKeyPressEvent: Send PRESS event to "
         "client, Session ID [%s], key [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"}}},

        {SecondPartyAppKeyEventNotifier_notifyKeyShortPressEvent_Send_SHORT_PRESS_to_client,
         "EIKD. SecondPartyAppKeyEventNotifier::notifyKeyShortPressEvent: Send SHORT_PRESS event "
         "to client, Session ID [%s], key [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"}}},

        {SecondPartyAppKeyEventNotifier_notifyKeyLongPressEvent_Send_LONG_PRESS_to_client,
         "EIKD. SecondPartyAppKeyEventNotifier::notifyKeyLongPressEvent: Send LONG_PRESS event to "
         "client, Session ID [%s], key [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"}}},

        {SecondPartyAppKeyEventNotifier_notifyKeyReleaseEvent_Send_RELEASE_to_client,
         "EIKD. SecondPartyAppKeyEventNotifier_notifyKeyReleaseEvent: Send RELEASE event to "
         "client, Session ID [%s], key [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"}}},

        {SecondPartyAppKeyEventNotifier_notifyKnobTurnEvent_Not_implemented,
         "EIKD. SecondPartyAppKeyEventNotifier::notifyKnobTurnEvent: Not implemented"},

        {ExternalInputKeyDaemon_onKeyPressed_Cant_convert_keyUniqueId_to_Ekey,
         "EIKD. ExternalInputKeyDaemon::onKeyPressed: Can't convert keyUniqueId [%d] to Ekey",
         {DisplayTypeDecUInt8{"KeyUniqueId"}}},

        {EiksKeyEventProvider_onRequestKeyEventProcessing_PRESS_event_received,
         "EIKD. EiksKeyEventProvider::onRequestKeyEventProcessing: PRESS event received, "
         "Session ID [%s], secondPartyAppKey [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"SecondPartyAppKey"}}},

        {EiksKeyEventProvider_onRequestKeyEventProcessing_SHORT_PRESS_event_received,
         "EIKD. EiksKeyEventProvider::onRequestKeyEventProcessing: SHORT_PRESS event received, "
         "Session ID [%s], secondPartyAppKey [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"SecondPartyAppKey"}}},

        {EiksKeyEventProvider_onRequestKeyEventProcessing_LONG_PRESS_event_received,
         "EIKD. EiksKeyEventProvider::onRequestKeyEventProcessing: LONG_PRESS event received, "
         "Session ID [%s], secondPartyAppKey [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"SecondPartyAppKey"}}},

        {EiksKeyEventProvider_onRequestKeyEventProcessing_RELEASE_event_received,
         "EIKD. EiksKeyEventProvider::onRequestKeyEventProcessing: RELEASE event received, "
         "Session ID [%s], secondPartyAppKey [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"SecondPartyAppKey"}}},

        {EiksKeyEventProvider_onRequestKeyEventProcessing_Unknown_event_received,
         "EIKD. EiksKeyEventProvider::onRequestKeyEventProcessing: Unknown event received, "
         "Session ID [%s], secondPartyAppKey [%d], event [%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"SecondPartyAppKey"},
          DisplayTypeDecInt32{"Event"}}},

        {Suspend_key_events_request_received,
         "EIKD. Suspend key events request received, "
         "key [%d], Session ID [%s]",
         {DisplayTypeDecUInt8{"key"}, DisplayTypeString{36, "Session ID"}}},

        {SuspendKeyManager_keySuspend_not_allowed,
         "EIKD. Suspend not allowed for key [%d]. Key can be only monitored.",
         {DisplayTypeDecInt32{"key"}}},

        {Key_events_suspended,
         "EIKD. Key events suspended, "
         "key [%d], Session ID [%s]",
         {DisplayTypeDecUInt8{"key"}, DisplayTypeString{36, "Session ID"}}},

        {Resume_key_events_request_received,
         "EIKD. Resume key events request received, "
         "key [%d], Session ID [%s]",
         {DisplayTypeDecUInt8{"key"}, DisplayTypeString{36, "Session ID"}}},

        {Key_events_resumed,
         "EIKD. Key events resumed, "
         "key [%d], Session ID [%s]",
         {DisplayTypeDecUInt8{"key"}, DisplayTypeString{36, "Session ID"}}},

        {MonitorNotifier_Client_notified,
         "EIKD. MonitorNotifier::Notify client: Send %s event to client, "
         "Session ID [%s], key [%d]",
         {DisplayTypeString{128, "event"}, DisplayTypeString{36, "Session ID"},
          DisplayTypeDecUInt8{"Key"}}},

        {MonitorNotifier_notifyKnobTurnEvent_Client_notified,
         "EIKD. MonitorNotifier::notifyKnobTurnEvent: Send KNOB_TURN event to client, "
         "Session ID [%s], key [%d], value[%d]",
         {DisplayTypeString{36, "Session ID"}, DisplayTypeDecUInt8{"Key"},
          DisplayTypeDecInt32{"value"}}},

        {MonitorManager_addMonitorListener_AlreadySubscribed,
         "EIKD. MonitorManager::addMonitorListener failed: received listener is already subscribed "
         "for key [%d].",
         {DisplayTypeDecInt32("key")}},

        {SuspendKeyRequests_add_type_overflow,
         "EIKD. SuspendKeyRequests::add: [%s]",
         {DisplayTypeString{36, "reason"}}},
    };

    common::InitializeFunctionID(EIKD, externalInputKeyLogMessages);
}

void TerminateExternalInputKeyLogMessages() { common::TerminateFunctionID(EIKD); }

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
