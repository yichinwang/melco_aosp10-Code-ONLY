/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because this needed solely for logging purposes
// and has no logic.

#include "libExternalInputKey.h"
#include "Log.h"
#include "libExternalInputKeyInternal.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {

using common::DisplayTypeDecInt32;
using common::DisplayTypeDecInt64;
using common::DisplayTypeDecUInt8;

void InitializeLibExternalInputKeyLogMessages()
{
    const common::LogMessageFormats logMessages = {
        {LogID::RetryConnectionToExtInpDaemon,
         "EIKL. Retrying connection to ExternalInputKeyDaemon socket...\n"},

        {LogID::ConnectedToExtInpDaemon,
         "EIKL. Connected to ExternalInputKeyDaemon with fd = %d.\n",
         {DisplayTypeDecInt32("Socket")}},

        {LogID::Subscribe,
         "EIKL. Subscribe key: %d, priority: %d. Result: %d.\n",
         {DisplayTypeDecUInt8("Key"), DisplayTypeDecUInt8("Priority"),
          DisplayTypeDecInt32("Result")}},

        {LogID::SubscribeLongPress,
         "EIKL. Subscribe key: %d long press. Result: %d.\n",
         {DisplayTypeDecUInt8("Key"), DisplayTypeDecUInt8("Result")}},

        {LogID::SubscribeList,
         "EIKL. Subscribe list: Result: %d.\n",
         {DisplayTypeDecInt32("Result")}},

        {LogID::Unsubscribe, "EIKL. Unsubscribe key: %d.\n", {DisplayTypeDecUInt8("Key")}},

        {LogID::UnsubscribeLongPres,
         "EIKL. Unsubscribe key: %d long press.\n",
         {DisplayTypeDecUInt8("Key")}},

        {LogID::UnsubscribeShortPress,
         "EIKL. Unsubscribe key: %d short press.\n",
         {DisplayTypeDecUInt8("Key")}},

        {LogID::UnsubscribeAll, "EIKL. Unsubscribe all.\n"},

        {LogID::NotRespondedDaemonSubscribe, "EIKL. Daemon did not respond to subscribe request in "
                                             "time. Send unsubscribe in case it will "
                                             "process our request later.\n"},

        {LogID::NotRespondedDaemonSubscribeList, "EIKL. Daemon did not respond to subscribe list "
                                                 "request in time. Send unsubscribe in case it "
                                                 "will process our request later.\n"},

        {LogID::NotRespondedDaemonSubscribeLongPress,
         "EIKL. Daemon did not respond to subscribe long press request in time. Send unsubscribe "
         "in case "
         "it will process our request later.\n"},

        {LogID::NotRespondedDaemonSubscribeShortPress,
         "EIKL. Daemon did not respond to subscribe short press request in time. Send unsubscribe "
         "in "
         "case it will process our request later.\n"},

        {LogID::NotRespondedDaemonUnsubscribe,
         "EIKL. Daemon did not respond to unsubscribe request in time.\n"},

        {LogID::NotRespondedDaemonUnsubscribeAll,
         "EIKL. Daemon did not respond to unsubscribe all request in time.\n"},

        {LogID::NotRespondedDaemonUnsubscribeLongPress,
         "EIKL. Daemon did not respond to unsubscribe long press request in time.\n"},

        {LogID::NotRespondedDaemonUnsubscribeShortPress,
         "EIKL. Daemon did not respond to unsubscribe short press request in time.\n"},

        {LogID::EnterSubscribeKey,
         "EIKL. Enter subscribeKey(key: %d, priority: %d).\n",
         {DisplayTypeDecUInt8("Key"), DisplayTypeDecUInt8("Priority")}},

        {LogID::ExitSubscribeKey,
         "EIKL. Exit subscribeKey(), result: %d.\n",
         {DisplayTypeDecInt32("Result")}},

        {LogID::EnterSubscribeKeyLongPress,
         "EIKL. Enter subscribeKeyLongPress(key: %d).\n",
         {DisplayTypeDecUInt8("Key")}},

        {LogID::ExitSubscribeKeyLongPress,
         "EIKL. Exit subscribeKeyLongPress(), result: %d.\n",
         {DisplayTypeDecInt32("Result")}},

        {LogID::EnterSubscribeKeyList,
         "EIKL. Enter subscribeKeyList(len: %d).\n",
         {DisplayTypeDecInt64("Lengh")}},

        {LogID::ExitSubscribeKeyList,
         "EIKL. Exit subscribeKeyList(), result: %d.\n",
         {DisplayTypeDecInt32("Result")}},

        {LogID::EnterUnsubscribeKey,
         "EIKL. Enter unsubscribeKey(key: %d).\n",
         {DisplayTypeDecUInt8("Key")}},

        {LogID::ExitUnsubscribeKey,
         "EIKL. Exit unsubscribeKey(), result: %d.\n",
         {DisplayTypeDecInt32("Result")}},

        {LogID::EnterUnsubscribeKeyLongPress,
         "EIKL. Enter unsubscribeKeyLongPress(key: %d).\n",
         {DisplayTypeDecUInt8("Key")}},

        {LogID::ExitUnsubscribeKeyLongPress,
         "EIKL. Exit unsubscribeKeyLongPress(), result: %d.\n",
         {DisplayTypeDecInt32("Result")}},

        {LogID::EnterUnsubscribeKeyShortPress,
         "EIKL. Enter unsubscribeKeyShortPress(key: %d).\n",
         {DisplayTypeDecUInt8("Key")}},

        {LogID::ExitUnsubscribeKeyShortPress,
         "EIKL. Exit unsubscribeKeyShortPress(), result: %d.\n",
         {DisplayTypeDecInt32("Result")}},

        {LogID::EnterUnsubscribeAllKeys, "EIKL. Enter unsubscribeAllKeys().\n"},

        {LogID::ExitUnsubscribeAllKeys, "EIKL. Exit unsubscribeAllKeys().\n"},

        {LogID::ResumeKeyEventsNotification,
         "EIKL. Resuming events notification for key: %d\n",
         {DisplayTypeDecUInt8("Key")}},

        {LogID::ResumeKeyEventsNotificationResult,
         "EIKL. Resume events notification for key: %d. Result: %d\n",
         {DisplayTypeDecUInt8("Key"), DisplayTypeDecInt32("Result")}},

        {LogID::ResumeKeyEventsNotificationList,
         "EIKL. Resuming events notification for key list. Key (%d of %d): %d\n",
         {DisplayTypeDecInt64("KeyNo"), DisplayTypeDecInt64("Lengh"), DisplayTypeDecUInt8("Key")}},

        {LogID::ResumeKeyEventsNotificationListResult,
         "EIKL. Resume events notification for key list (%d). Result: %d\n",
         {DisplayTypeDecInt64("Lengh"), DisplayTypeDecInt32("Result")}},

        {LogID::SuspendKeyEventsNotification,
         "EIKL. Suspending events notification for key: %d\n",
         {DisplayTypeDecUInt8("Key")}},

        {LogID::SuspendKeyEventsNotificationResult,
         "EIKL. Suspend events notification for key: %d. Result: %d\n",
         {DisplayTypeDecUInt8("Key"), DisplayTypeDecInt32("Result")}},

        {LogID::SuspendKeyEventsNotificationList,
         "EIKL. Suspending events notification for key list. Key (%d of %d): %d\n",
         {DisplayTypeDecInt64("KeyNo"), DisplayTypeDecInt64("Lengh"), DisplayTypeDecUInt8("Key")}},

        {LogID::SuspendKeyEventsNotificationListResult,
         "EIKL. Suspend events notification for key list (%d). Result: %d\n",
         {DisplayTypeDecInt64("Lengh"), DisplayTypeDecInt32("Result")}},

        {LogID::NotRespondedResumeKeyEventsNotification,
         "EIKL. Daemon did not respond to request for key event notification resuming in time.\n"},

        {LogID::NotRespondedResumeKeyEventsNotificationList,
         "EIKL. Daemon did not respond to request for key list event notification resuming in "
         "time.\n"},

        {LogID::NotRespondedSuspendKeyEventsNotification,
         "EIKL. Daemon did not respond to request for key event notification suspending in "
         "time.\n"},

        {LogID::NotRespondedSuspendKeyEventsNotificationList,
         "EIKL. Daemon did not respond to request for key list event notification suspending in "
         "time.\n"},

        {LogID::NotRespondedRequestKeyEventProcessing,
         "EIKL. Daemon did not respond to request key event processing in time.\n"},

        {LogID::NotRespondedSubscribeAndroidFwKeyEvents,
         "EIKL. Daemon did not respond to subscribe android framework key events.\n"},

        {LogID::NotRespondedSubscribeSecondPartyAppKeyEvents,
         "EIKL. Daemon did not respond to subscribe second party app key events.\n"},

        {LogID::IAndroidFwKeyEventListenerIsNull, "EIKL. IAndroidFwKeyEventListener is NULL.\n"},

        {LogID::ISecondPartyAppKeyEventListenerIsNull,
         "EIKL. ISecondPartyAppKeyEventListener is NULL.\n"},

        {LogID::SubscribeKeyDoubleSubscription,
         "EIKL. Attempt to subscribe again (key: %d, priority: %d).\n",
         {DisplayTypeDecUInt8("Key"), DisplayTypeDecUInt8("Priority")}},

        {LogID::EnterSubscribeMonitor, "EIKL. Enter subscribeMonitor()."},
        {LogID::SubscribeMonitorNewMonitorAdded,
         "EIKL. SubscribeMonitorAllKeys: new monitor listener for all keys added."},
        {LogID::SubscribeMonitorNewKeyAdded,
         "EIKL. SubscribeMonitorAllKeys: added monitor subscription for new key [%d].",
         {DisplayTypeDecInt32("key")}},
        {LogID::SubscribeMonitorNewKeyListenerAdded,
         "EIKL. SubscribeMonitorAllKeys: added new monitor listener for key: [%d]",
         {DisplayTypeDecInt32("key")}},
        {LogID::SubscribeMonitorSubscriptionExists,
         "EIKL. SubscribeMonitorAllKeys: monitor is already subscribed for key [%d].",
         {DisplayTypeDecInt32("key")}},
        {LogID::NotRespondedDaemonSubscribeMonitor,
         "EIKL. Daemon did not respond to subscribe monitor."},
        {LogID::ExitSubscribeMonitor,
         "EIKL. Exit subscribeMonitor(). Result: %d",
         {DisplayTypeDecInt32("result")}},

        {LogID::EnterSubscribeMonitorKey,
         "EIKL. Enter subscribeMonitorKey(key: %d).",
         {DisplayTypeDecInt32("key")}},
        {LogID::SubscribeMonitorKeyDoubleSubscription,
         "EIKL. Monitor is already subscribed for ke (key: %d).",
         {DisplayTypeDecInt32("key")}},
        {LogID::NotRespondedDaemonSubscribeMonitorKey,
         "EIKL. Daemon did not respond to subscribe monitor to key in time. Send unsubscribe "
         "in case it will process our request later."},
        {LogID::ExitSubscribeMonitorKey,
         "EIKL. Exit subscribeMonitorKey(key: %d). Result: %d.",
         {DisplayTypeDecInt32("key"), DisplayTypeDecInt32("result")}},
        {LogID::EnterSubscribeMonitorKeyList,
         "EIKL. Enter SubscribeMonitorKeyList (len: %d).",
         {DisplayTypeDecInt32{"len"}}},
        {LogID::SubscribeMonitorListNewKeyListenerAdded,
         "EIKL. SubscribeMonitorKeyList: added new monitor listener for key [%d].",
         {DisplayTypeDecInt32("key")}},
        {LogID::SubscribeMonitorListSubscriptionExists,
         "EIKL. SubscribeMonitorKeyList: monitor is already subscribed for key [%d].",
         {DisplayTypeDecInt32("key")}},
        {LogID::ExitSubscribeMonitorKeyList,
         "EIKL. Exit SubscribeMonitorKeyList (len: %d). Result: %d.",
         {DisplayTypeDecInt32("len"), DisplayTypeDecInt32("result")}},
        {LogID::NotRespondedDaemonSubscribeMonitorList,
         "EIKL. Daemon did not respond to subscribe monitor to key list in time. Send unsubscribe "
         "in case it will process our request later."},
        {LogID::EnterUnsubscribeMonitorKey,
         "EIKL. Enter unsubscribeMonitorKey(key: %d).",
         {DisplayTypeDecInt32("key")}},
        {LogID::UnsubscribeMonitorKey,
         "EIKL. Unsubscribed monitor key %d.",
         {DisplayTypeDecInt32("key")}},
        {LogID::ExitUnsubscribeMonitorKey,
         "EIKL. Exit unsubscribeMonitorKey(key: %d). Result: %d.",
         {DisplayTypeDecInt32("key"), DisplayTypeDecInt32("result")}},
        {LogID::EnterUnsubscribeMonitor, "EIKL. Enter unsubscribeMonitor()."},
        {LogID::UnsubscribeMonitor, "EIKL. Unsubscribe all monitor keys."},
        {LogID::ExitUnsubscribeMonitor,
         "EIKL. Exit unsubscribeMonitor(). Result: %d.",
         {DisplayTypeDecInt32("result")}},
        {LogID::EnterUnsubscribeMonitorKeyList,
         "EIKL. Enter unsubscribeMonitorKeyList (len: %d).",
         {DisplayTypeDecInt32{"len"}}},
        {LogID::UnsubscribeMonitorKeyList, "EIKL. UnsubscribeMonitorKeyList."},
        {LogID::ExitUnsubscribeMonitorKeyList,
         "EIKL. Exit UnsubscribeMonitorKeyList. Result: %d.",
         {DisplayTypeDecInt32("key")}},
        {LogID::NotRespondedDaemonUnsubscribeMonitorKey,
         "EIKL. Daemon did not respond to unsubscribe monitor to key in time."},

        {LogID::onMonitorKeyPressed,
         "EIKL. OnMonitorKeyPressed:: key [%d], notified %d listeners.",
         {DisplayTypeDecInt32("key"), DisplayTypeDecInt32("count")}},

    };

    common::InitializeFunctionID(common::FunctionID::eik_lib, logMessages);
}

void TerminateLibExternalInputKeyLogMessages()
{
    common::TerminateFunctionID(common::FunctionID::eik_lib);
}

}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
