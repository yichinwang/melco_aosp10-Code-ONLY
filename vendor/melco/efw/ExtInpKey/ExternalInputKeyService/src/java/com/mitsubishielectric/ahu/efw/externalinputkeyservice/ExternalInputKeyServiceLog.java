/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.externalinputkeyservice;

import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeDecInt;
import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.LogFormat;
import static java.util.Arrays.asList;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.List;

public final class ExternalInputKeyServiceLog {
    public static final int EIKS = MLog.EXTERNALINPUTKEY_SERVICE_FUNCTION_ID;

    public static final class LogID {
        public static final int debug_str = 0; // for quick debugging

        /** ExternalInputKeyService IDs */
        private static final String EIKS_MSG = "EIKS. ";

        public static final int ExternalInputKeyService_onCreate_Created = 1;
        public static final int ExternalInputKeyService_onDestroy_Destroyed = 2;
        public static final int ExternalInputKeyService_OnRegisterService_Exception = 3;
        public static final int ExternalInputKeyService_onStartCommand = 4;

        /** VehiclePowerServiceListener IDs */
        private static final String VPSListener = "EIKS. VehiclePowerServiceListener::";

        public static final int VehiclePowerServiceListener_OnAppStart = 10;
        public static final int VehiclePowerServiceListener_ExceptionOnStartCompleteNotification =
                11;
        public static final int VehiclePowerServiceListener_OnAppRestart = 12;
        public static final int VehiclePowerServiceListener_ExceptionOnRestartCompleteNotification =
                13;
        public static final int VehiclePowerServiceListener_OnAppStop = 14;
        public static final int VehiclePowerServiceListener_ExceptionOnStopCompleteNotification =
                15;
        public static final int VehiclePowerServiceListener_OnAppResume = 16;
        public static final int VehiclePowerServiceListener_ExceptionOnResumeCompleteNotification =
                17;

        /** ExternalInputKeyServiceImpl IDs */
        private static final String EIKSImpl = "EIKS. ExtInpKeyServImpl:: ";

        public static final int ExternalInputKeyServiceImpl_RemoveClient = 20;
        public static final int ExternalInputKeyServiceImpl_ClientAlreadyRemoved = 21;
        public static final Integer ExternalInputKeyServiceImpl_RemoveUnsubscribedClient = 25;
        public static final Integer ExternalInputKeyServiceImpl_UnsubscribedClientAlreadyRemoved =
                26;
        public static final Integer ExternalInputKeyServiceImpl_RemoveUnsubscribedClient_Exception =
                27;

        // suspendKeyEventsNotification
        private static final String SuspendKey =
                "EIKS. ExtInpKeyServImpl::suspendKeyEventsNotification: "; // 54 symbols
        public static final int ExternalInputKeyServiceImpl_SuspendKeyEventsNotification_Enter = 30;
        public static final int
                ExternalInputKeyServiceImpl_SuspendKeyEventsNotification_PermissionDenied = 31;
        public static final int
                ExternalInputKeyServiceImpl_SuspendKeyEventsNotification_No_Access_To_Key = 32;
        public static final int ExternalInputKeyServiceImpl_SuspendKeyEventsNotification_Exit = 33;
        public static final int
                ExternalInputKeyServiceImpl_SuspendedKeyEventsNotification_Suspended = 34;
        public static final int ExternalInputKeyServiceImpl_SuspendKeyEventsNotification_Failed =
                35;
        public static final int
                ExternalInputKeyServiceImpl_SuspendKeyEventsNotification_InvalidKey = 36;

        private static final String SuspendKeyList =
                "EIKS. ExtInpKeyServImpl::suspendKeyEventsNotificationList: "; // 58 symbols
        public static final int ExternalInputKeyServiceImpl_SuspendKeyEventsNotificationList_Enter =
                37;
        public static final int
                ExternalInputKeyServiceImpl_SuspendKeyEventsNotificationList_PermissionDenied = 38;
        public static final int ExternalInputKeyServiceImpl_SuspendKeyEventsNotificationList_Exit =
                39;
        public static final int
                ExternalInputKeyServiceImpl_SuspendKeyEventsNotificationList_InvalidKey = 40;
        public static final int
                ExternalInputKeyServiceImpl_SuspendKeyEventsNotificationList_Suspended = 41;
        public static final int
                ExternalInputKeyServiceImpl_SuspendKeyEventsNotificationList_Failed = 42;

        // keyPress
        private static final String SubscribeKeyPress =
                "EIKS. ExtInpKeyServImpl::subscribeKeyPress: "; // 43 symbols
        public static final int ExternalInputKeyServiceImpl_SubscribeKeyPress_Enter = 50;
        public static final int ExternalInputKeyServiceImpl_SubscribeKeyPress_Subscribed = 51;
        public static final int ExternalInputKeyServiceImpl_SubscribeKeyPress_Failure = 52;
        public static final int
                ExternalInputKeyServiceImpl_SubscribeKeyPress_CannotSubscribeListener = 53;
        public static final int
                ExternalInputKeyServiceImpl_SubscribeKeyPress_SubscriptionAlreadyExists = 54;
        public static final int
                ExternalInputKeyServiceImpl_SubscribeKeyPress_ListenerNotSubscribed = 55;
        public static final int
                ExternalInputKeyServiceImpl_SubscribeKeyPress_InvalidKeyPrioSubscribe = 56;
        public static final int ExternalInputKeyServiceImpl_SubscribeKeyPress_No_Access_To_Key = 57;
        public static final int ExternalInputKeyServiceImpl_SubscribeKeyPress_Exit = 58;

        private static final String UnsubscribeKeyPress =
                "EIKS. ExtInpKeyServImpl::unsubscribeKeyPress: "; // 45 symbols
        public static final int ExternalInputKeyServiceImpl_UnsubscribeKeyPress_Enter = 59;
        public static final int ExternalInputKeyServiceImpl_UnsubscribeKeyPress_Exit = 60;
        public static final int ExternalInputKeyServiceImpl_UnsubscribeKeyPress_Unsubscribed = 61;
        public static final int
                ExternalInputKeyServiceImpl_UnsubscribeKeyPress_NotSubscribedBefore = 62;

        // longPress
        private static final String SubscribeLongPress =
                "EIKS. ExtInpKeyServImpl::subscribeKeyLongPress: "; // 47 symbols
        public static final int ExternalInputKeyServiceImpl_SubscribeKeyLongPress_Enter = 70;
        public static final int ExternalInputKeyServiceImpl_SubscribeKeyLongPress_Subscribed = 71;
        public static final int ExternalInputKeyServiceImpl_SubscribeLongPress_Failure = 72;
        public static final int
                ExternalInputKeyServiceImpl_SubscribeKeyLongPress_CannotSubscribeListener = 73;
        public static final int
                ExternalInputKeyServiceImpl_SubscribeKeyLongPress_SubscriptionAlreadyExists = 74;
        public static final int
                ExternalInputKeyServiceImpl_SubscribeKeyLongPress_ListenerNotSubscribed = 75;
        public static final int
                ExternalInputKeyServiceImpl_SubscribeKeyLongPress_InvalidKeySubscribe = 76;
        public static final int ExternalInputKeyServiceImpl_SubscribeKeyLongPress_No_Access_To_Key =
                77;
        public static final int ExternalInputKeyServiceImpl_SubscribeKeyLongPress_Exit = 78;

        private static final String UnsubscribeLongPress =
                "EIKS. ExtInpKeyServImpl::unsubscribeKeyLongPress: "; // 49 symbols
        public static final int ExternalInputKeyServiceImpl_UnsubscribeKeyLongPress_Enter = 79;
        public static final int ExternalInputKeyServiceImpl_UnsubscribeKeyLongPress_Unsubscribed =
                80;
        public static final int
                ExternalInputKeyServiceImpl_UnsubscribeKeyLongPress_NotSubscribedBefore = 81;
        public static final int ExternalInputKeyServiceImpl_UnsubscribeKeyLongPress_Exit = 82;

        private static final String LongPressCB = "EIKS. ExtInpKeyServImpl::OnKeyLongPressCB";
        public static final int ExternalInputKeyServiceImpl_OnKeyLongPressCB_Enter = 83;
        public static final int ExternalInputKeyServiceImpl_OnKeyLongPressCB_NotifyListener = 84;
        public static final int ExternalInputKeyServiceImpl_OnKeyLongPressCB_Exception = 85;
        public static final int ExternalInputKeyServiceImpl_OnKeyLongPressCB_ListenerNotFound = 86;

        // shortPress
        private static final String SubscribeShortPress =
                "EIKS. ExtInpKeyServImpl::subscribeKeyShortPress: "; // 48 symbols
        public static final int ExternalInputKeyServiceImpl_SubscribeKeyShortPress_Enter = 90;
        public static final int ExternalInputKeyServiceImpl_SubscribeKeyShortPress_Subscribed = 91;
        public static final int ExternalInputKeyServiceImpl_SubscribeKeyShortPress_Failure = 92;
        public static final int
                ExternalInputKeyServiceImpl_SubscribeKeyShortPress_CannotSubscribeListener = 93;
        public static final int
                ExternalInputKeyServiceImpl_SubscribeKeyShortPress_SubscriptionAlreadyExists = 94;
        public static final int
                ExternalInputKeyServiceImpl_SubscribeKeyShortPress_ListenerNotSubscribed = 95;
        public static final int ExternalInputKeyServiceImpl_SubscribeKeyShortPress_InvalidKey = 96;
        public static final int
                ExternalInputKeyServiceImpl_SubscribeKeyShortPress_No_Access_To_Key = 97;
        public static final int ExternalInputKeyServiceImpl_SubscribeKeyShortPress_Exit = 98;

        private static final String UnsubscribeShortPress =
                "EIKS. ExtInpKeyServImpl::unsubscribeKeyShortPress: "; // 50 symbols
        public static final int ExternalInputKeyServiceImpl_UnsubscribeKeyShortPress_Enter = 99;
        public static final int ExternalInputKeyServiceImpl_UnsubscribeKeyShortPress_Unsubscribed =
                100;
        public static final int
                ExternalInputKeyServiceImpl_UnsubscribeKeyShortPress_NotSubscribedBefore = 101;
        public static final int ExternalInputKeyServiceImpl_UnsubscribeKeyShortPress_Exit = 102;

        private static final String ShortPressCB =
                "EIKS. ExtInpKeyServImpl::onKeyShortPressCB: "; // 46 symbols
        public static final int ExternalInputKeyServiceImpl_OnKeyShortPressCB_Enter = 103;
        public static final int ExternalInputKeyServiceImpl_OnKeyShortPressCB_Exception = 104;
        public static final int ExternalInputKeyServiceImpl_onKeyShortPressCB_ListenerNotFound =
                105;
        public static final int ExternalInputKeyServiceImpl_onKeyShortPressCB_NotifyListener = 106;

        // keyList subscription
        private static final String SubscribeKeyList =
                "EIKS. ExtInpKeyServImpl::subscribeKeyList: "; // 42 symb
        public static final int ExternalInputKeyServiceImpl_SubscribeKeyList_Enter = 110;
        public static final int ExternalInputKeyServiceImpl_SubscribeKeyList_ListenerNotSubscribed =
                111;
        public static final int ExternalInputKeyServiceImpl_SubscribeKeyList_InvalidKeySubscribe =
                112;
        public static final int ExternalInputKeyServiceImpl_SubscribeKeyList_Subscribed = 113;
        public static final int ExternalInputKeyServiceImpl_SubscribeKeyList_Failure = 114;
        public static final int ExternalInputKeyServiceImpl_SubscribeKeyList_Exit = 115;

        // resume event notifications
        private static final String ResumeKey =
                "EIKS. ExtInpKeyServImpl::ResumeKeyEventsNotification: "; // 53 symb
        public static final int ExternalInputKeyServiceImpl_ResumeKeyEventsNotification_Enter = 130;
        public static final int
                ExternalInputKeyServiceImpl_ResumeKeyEventsNotification_PermissionDenied = 131;
        public static final int
                ExternalInputKeyServiceImpl_ResumeKeyEventsNotification_No_Access_To_Key = 132;
        public static final int ExternalInputKeyServiceImpl_ResumeKeyEventsNotification_Exit = 133;
        public static final int ExternalInputKeyServiceImpl_ResumeKeyEventsNotification_Resumed =
                134;
        public static final int ExternalInputKeyServiceImpl_ResumeKeyEventsNotification_Failed =
                135;
        public static final int ExternalInputKeyServiceImpl_ResumeKeyEventsNotification_InvalidKey =
                136;

        private static final String ResumeKeyList =
                "EIKS. ExtInpKeyServImpl::ResumeKeyEventsNotificationList: "; // 57 symb
        public static final int ExternalInputKeyServiceImpl_ResumeKeyEventsNotificationList_Enter =
                137;
        public static final int
                ExternalInputKeyServiceImpl_ResumeKeyEventsNotificationList_PermissionDenied = 138;
        public static final int ExternalInputKeyServiceImpl_ResumeKeyEventsNotificationList_Exit =
                139;
        public static final int
                ExternalInputKeyServiceImpl_ResumeKeyEventsNotificationList_InvalidKey = 140;
        public static final int
                ExternalInputKeyServiceImpl_ResumeKeyEventsNotificationList_Resumed = 141;
        public static final int ExternalInputKeyServiceImpl_ResumeKeyEventsNotificationList_Failed =
                142;

        // all keys
        private static final String UnsubscribeAllKeys =
                "EIKS. ExtInpKeyServImpl::UnsubscribeAllKeys: "; // 44 symb
        public static final int ExternalInputKeyServiceImpl_UnsubscribeAllKeys_Enter = 160;
        public static final int ExternalInputKeyServiceImpl_UnsubscribeAllKeys_Unsubscribed = 161;
        public static final int ExternalInputKeyServiceImpl_UnsubscribeAllKeys_Exit = 162;

        // onKeyCB
        private static final String KeyCB = "EIKS. ExtInpKeyServImpl::onKeyCB: "; // 33 symb
        public static final int ExternalInputKeyServiceImpl_OnKeyCB_Enter = 180;
        public static final int ExternalInputKeyServiceImpl_onKeyCB_NotifyListener = 181;
        public static final int ExternalInputKeyServiceImpl_OnKeyCallback_Exception = 182;
        public static final int ExternalInputKeyServiceImpl_onKeyCB_ListenerNotFound = 183;

        // secondAppCB
        public static final int ExternalInputKeyServiceImpl_onSecondPartyAppKeyPressCB = 200;

        // androidFwCB
        public static final int ExternalInputKeyServiceImpl_onAndroidFwKeyPressCB = 210;

        // unregisterListener
        public static final int ExternalInputKeyServiceImpl_UnregisterListener = 220;

        // addListenerToMap
        public static final int ExternalInputKeyServiceImpl_AddListenerToMap = 230;
        public static final int ExternalInputKeyServiceImpl_AddListenerToMap_Added = 231;

        // remove all listeners
        private static final String RemoveAll =
                "EIKS. ExtInpKeyServImpl::removeAllListeners"; // 43 symb
        public static final int ExternalInputKeyServiceImpl_RemoveAllListeners_Enter = 240;
        public static final int ExternalInputKeyServiceImpl_RemoveAllListeners_Removed = 241;
        public static final int ExternalInputKeyServiceImpl_RemoveAllListeners_RemovedListenerById =
                242;
        public static final int ExternalInputKeyServiceImpl_RemoveAllListeners_ListenersNotFound =
                243;
        public static final int
                ExternalInputKeyServiceImpl_scheduleUnregisteringOfListenerInPressReleaseCycle =
                        250;
        public static final Integer ExternalInputKeyServiceImpl_IsListenerSubscribed = 270;
        public static final Integer ExternalInputKeyServiceImpl_ListenerNotSubscribed = 271;

        /** AndroidFwKeySender log IDs */
        private static final String AndroidFwSender = "EIKS. AndroidFwKeySender:: ";

        public static final int InputManagerKeyInjectorIsNull = 300; // TODO: remove

        public static final int AndroidFwKeySender_SendKeyPress_SendPressEventToAndroid = 301;
        public static final int AndroidFwKeySender_SendKeyLongPress_SendLongPressEventToAndroid =
                302;
        public static final int AndroidFwKeySender_SendKeyRelease_SendKeyReleaseEventToAndroid =
                303;

        /** AndroidKeyEventNotificationListener IDs */
        private static final String AndroidListener =
                "EIKS. AndroidKeyEventNotificationListener: "; // 42 symb

        public static final int AndroidKeyListener_onEvent_Enter = 320;
        public static final int AndroidKeyListener_onEvent_requestEventProcessing = 321;
        public static final int AndroidKeyListener_onEvent_Exit = 322;

        /** AndroidKeyEvent receiver IDs */
        private static final String AndroidReceiver = "EIKS. AndroidKeyEventReceiver: ";

        public static final int AndroidKeyEventReceiver_onReceive_Enter = 330;
        public static final int
                AndroidKeyEventReceiver_onReceive_ReceivedUnhandledEventFromAndroid = 331;
        public static final int AndroidKeyEventReceiver_onReceive_NotifyAndroidEventListeners = 332;
        public static final int
                AndroidKeyEventReceiver_onReceive_ListOfAndroidEventListenersIsEmpty = 333;
        public static final int AndroidKeyEventReceiver_UnexpectedEventReceivedFromAndroid = 334;
        public static final int AndroidKeyEventReceiver_onReceive_Exit = 335;

        // SubscribeMonitorKey
        private static final String SubscribeMonitorKey =
                "EIKS. ExtInpKeyServImpl::subscribeMonitorKey: "; // 45 symbols
        public static final int ExternalInputKeyServiceImpl_SubscribeMonitorKey_Enter = 340;
        public static final int ExternalInputKeyServiceImpl_SubscribeMonitorKey_Subscribed = 341;
        public static final int ExternalInputKeyServiceImpl_SubscribeMonitorKey_Failure = 342;
        public static final int
                ExternalInputKeyServiceImpl_SubscribeMonitorKey_CannotSubscribeListener = 343;
        public static final int
                ExternalInputKeyServiceImpl_SubscribeMonitorKey_SubscriptionAlreadyExists = 344;
        public static final int
                ExternalInputKeyServiceImpl_SubscribeMonitorKey_ListenerNotSubscribed = 345;
        public static final int ExternalInputKeyServiceImpl_SubscribeMonitorKey_InvalidKey = 346;
        public static final int ExternalInputKeyServiceImpl_SubscribeMonitorKey_PermissionDenied =
                347;
        public static final int ExternalInputKeyServiceImpl_SubscribeMonitorKey_Exit = 348;

        private static final String UnsubscribeMonitorKey =
                "EIKS. ExtInpKeyServImpl::unsubscribeMonitorKey: "; // 47 symbols
        public static final int ExternalInputKeyServiceImpl_UnsubscribeMonitorKey_Enter = 350;
        public static final int ExternalInputKeyServiceImpl_UnsubscribeMonitorKey_Unsubscribed =
                351;
        public static final int
                ExternalInputKeyServiceImpl_UnsubscribeMonitorKey_NotSubscribedBefore = 352;
        public static final int ExternalInputKeyServiceImpl_UnsubscribeMonitorKey_Exit = 353;

        // subscribeMonitor
        private static final String SubscribeMonitorAllKeys =
                "EIKS. ExtInpKeyServImpl::subscribeMonitorAllKeys: "; // 49 symbols
        public static final int ExternalInputKeyServiceImpl_SubscribeMonitorAllKeys_Enter = 360;
        public static final int ExternalInputKeyServiceImpl_SubscribeMonitorAllKeys_Subscribed =
                361;
        public static final int ExternalInputKeyServiceImpl_SubscribeMonitorAllKeys_Failure = 362;
        public static final int
                ExternalInputKeyServiceImpl_SubscribeMonitorAllKeys_PermissionDenied = 363;
        public static final int ExternalInputKeyServiceImpl_SubscribeMonitorAllKeys_Exit = 364;

        // unsubscribeMonitor
        private static final String UnsubscribeMonitorAllKeys =
                "EIKS. ExtInpKeyServImpl::UnsubscribeMonitorAllKeys: "; // 51 symb
        public static final int ExternalInputKeyServiceImpl_UnsubscribeMonitorAllKeys_Enter = 370;
        public static final int ExternalInputKeyServiceImpl_UnsubscribeMonitorAllKeys_Unsubscribed =
                371;
        public static final int
                ExternalInputKeyServiceImpl_UnsubscribeMonitorAllKeys_NotSubscribedBefore = 372;
        public static final int ExternalInputKeyServiceImpl_UnsubscribeMonitorAllKeys_Exit = 373;

        private static final String MonitorPressCB =
                "EIKS. ExtInpKeyServImpl::onMonitorKeyCB: "; // 48 symbols
        public static final int ExternalInputKeyServiceImpl_OnMonitorKeyCB_Enter = 380;
        public static final int ExternalInputKeyServiceImpl_OnMonitorKeyCB_Exception = 381;
        public static final int ExternalInputKeyServiceImpl_onMonitorKeyCB_ListenerNotFound = 382;
        public static final int ExternalInputKeyServiceImpl_onMonitorKeyCB_NotifyListener = 383;

        private static final String subscribeMonitorKeyList =
                "EIKS. ExtInpKeyServImpl::subscribeMonitorKeyList: "; // 57 symbols
        public static final int ExternalInputKeyServiceImpl_SubscribeMonitorKeyList_Enter = 390;
        public static final int
                ExternalInputKeyServiceImpl_SubscribeMonitorKeyList_PermissionDenied = 391;
        public static final int ExternalInputKeyServiceImpl_SubscribeMonitorKeyListExit = 392;
        public static final int ExternalInputKeyServiceImpl_SubscribeMonitorKeyList_InvalidKey =
                393;
        public static final int ExternalInputKeyServiceImpl_SubscribeMonitorKeyList_Subscribed =
                394;
        public static final int ExternalInputKeyServiceImpl_SubscribeMonitorKeyList_Failed = 395;
        private static final String UnsubscribeMonitorKeyList =
                "EIKS. ExtInpKeyServImpl::unsubscribeMonitorKeyList: "; // 59 symbols
        public static final int ExternalInputKeyServiceImpl_UnsubscribeMonitorKeyList_Enter = 400;
        public static final int ExternalInputKeyServiceImpl_UnsubscribeMonitorKeyList_Unsubscribed =
                401;
        public static final int
                ExternalInputKeyServiceImpl_UnsubscribeMonitorKeyList_NotSubscribedBefore = 402;
        public static final int ExternalInputKeyServiceImpl_UnsubscribeMonitorKeyList_Exit = 403;
    }

    public static final List<LogFormat> logMessageFormats =
            asList(
                    //            new LogFormat(LogID.debug_str, "EIKS. [DEBUG]: [%s]",
                    //                    asList(new MLog.DisplayTypeString(1024,"debug string"))),

                    /** ExternalInputKeyService log-message */
                    new LogFormat(
                            LogID.ExternalInputKeyService_onCreate_Created,
                            LogID.EIKS_MSG + "ExternalInputKeyService::onCreate: Created\n"),
                    new LogFormat(
                            LogID.ExternalInputKeyService_onDestroy_Destroyed,
                            "ExternalInputKeyService::onDestroy: Destroyed\n"),
                    new LogFormat(
                            LogID.ExternalInputKeyService_OnRegisterService_Exception,
                            LogID.EIKS_MSG + "registerService:: Remote exception.\n"),
                    new LogFormat(
                            LogID.ExternalInputKeyService_onStartCommand,
                            LogID.EIKS_MSG + "ExternalInputKeyService:: onStartCommand\n"),

                    /** VehiclePowerService log-messages */
                    new LogFormat(
                            LogID.VehiclePowerServiceListener_OnAppStart,
                            LogID.VPSListener + "onAppStart\n"),
                    new LogFormat(
                            LogID.VehiclePowerServiceListener_ExceptionOnStartCompleteNotification,
                            LogID.VPSListener
                                    + "onAppStart: Remote exception on StartCompleteNotification.\n"),
                    new LogFormat(
                            LogID.VehiclePowerServiceListener_OnAppRestart,
                            LogID.VehiclePowerServiceListener_ExceptionOnStartCompleteNotification
                                    + "onAppRestart"),
                    new LogFormat(
                            LogID
                                    .VehiclePowerServiceListener_ExceptionOnRestartCompleteNotification,
                            LogID.VPSListener
                                    + "onAppRestart: Remote exception on RestartCompleteNotification.\n"),
                    new LogFormat(
                            LogID.VehiclePowerServiceListener_OnAppStop,
                            LogID.VPSListener + "onAppStop"),
                    new LogFormat(
                            LogID.VehiclePowerServiceListener_ExceptionOnStopCompleteNotification,
                            LogID.VPSListener
                                    + "onStopComplete: Remote exception on StopCompleteNotification.\n"),
                    new LogFormat(
                            LogID.VehiclePowerServiceListener_OnAppResume,
                            LogID.VPSListener + "onAppResume"),
                    new LogFormat(
                            LogID.VehiclePowerServiceListener_ExceptionOnResumeCompleteNotification,
                            LogID.VPSListener
                                    + "onAppResume: Remote exception on ResumeCompleteNotification.\n"),

                    /** ExternalInputKeyServiceImpl log-messages */
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_RemoveClient,
                            LogID.EIKSImpl + "Caller pid: %d, lid: %d was removed from provider.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_ClientAlreadyRemoved,
                            LogID.EIKSImpl
                                    + "Caller pid: %d, lid: %d already removed from provider.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_RemoveUnsubscribedClient,
                            LogID.EIKSImpl + "Remove unsubscribed pid from provider: %d.",
                            asList(new DisplayTypeDecInt("Caller pid"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_UnsubscribedClientAlreadyRemoved,
                            LogID.EIKSImpl + "Unsubscribed pid: %d already removed from provider.",
                            asList(new DisplayTypeDecInt("Caller pid"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_RemoveUnsubscribedClient_Exception,
                            LogID.EIKSImpl
                                    + "Remove unsubscribed pid from provider: %d. Exception: %s",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new MLog.DisplayTypeString(1024, "Exception"))),

                    // suspend key events
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SuspendKeyEventsNotification_Enter,
                            LogID.SuspendKey + "enter (pid: %d, key: %d).",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SuspendKeyEventsNotification_Enter,
                            LogID.SuspendKey + "enter (pid: %d, key: %d).",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_SuspendKeyEventsNotification_PermissionDenied,
                            LogID.SuspendKey + "(pid: %d, key %d). Permission denied.",
                            asList(new DisplayTypeDecInt("pid"), new DisplayTypeDecInt("key"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_SuspendKeyEventsNotification_No_Access_To_Key,
                            LogID.SuspendKey
                                    + "No access to the key: %d, this key is for the Monitor.",
                            asList(new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SuspendKeyEventsNotification_Exit,
                            LogID.SuspendKey + "exit. Result: %d.",
                            asList(new DisplayTypeDecInt("Result"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_SuspendedKeyEventsNotification_Suspended,
                            LogID.SuspendKey + "pid: %d, key %d suspended.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SuspendKeyEventsNotification_Failed,
                            LogID.SuspendKey + "Failed suspend notifications for key %d by pid %d.",
                            asList(new DisplayTypeDecInt("Key"), new DisplayTypeDecInt("Pid"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_SuspendKeyEventsNotification_InvalidKey,
                            LogID.SuspendKey + "Caller pid: %d, key: %d is out of range.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_SuspendKeyEventsNotificationList_Enter,
                            LogID.SuspendKeyList + "enter (pid: %d, len: %d).",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Length"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_SuspendKeyEventsNotificationList_PermissionDenied,
                            LogID.SuspendKeyList + "(%d, list by length %d). Permission denied.",
                            asList(new DisplayTypeDecInt("pid"), new DisplayTypeDecInt("length"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SuspendKeyEventsNotificationList_Exit,
                            LogID.SuspendKeyList + "exit. Result: %d.",
                            asList(new DisplayTypeDecInt("Result"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_SuspendKeyEventsNotificationList_InvalidKey,
                            LogID.SuspendKeyList
                                    + "Invalid key: %d, in %d item of the list. Caller pid: %d.",
                            asList(
                                    new DisplayTypeDecInt("Key"),
                                    new DisplayTypeDecInt("Item"),
                                    new DisplayTypeDecInt("Caller pid"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_SuspendKeyEventsNotificationList_Suspended,
                            LogID.SuspendKeyList
                                    + "Suspended notifications. Called pid: %d, %d keys on list.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Key count"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_SuspendKeyEventsNotificationList_Failed,
                            LogID.SuspendKeyList + "Failed suspend notifications for pid: %d.",
                            asList(new DisplayTypeDecInt("Caller pid"))),

                    // keyPress
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeKeyPress_Enter,
                            LogID.SubscribeKeyPress + "enter (pid: %d, key: %d, prio: %d).",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Key"),
                                    new DisplayTypeDecInt("Priority"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeKeyPress_Subscribed,
                            LogID.SubscribeKeyPress
                                    + "Subscribed pid:%d, lid:%d to key:%d with priority:%d.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Key"),
                                    new DisplayTypeDecInt("Priority"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeKeyPress_Failure,
                            LogID.SubscribeKeyPress
                                    + "Subscribe failed. Pid: %d, lid: %d to key:%d with priority:%d.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Key"),
                                    new DisplayTypeDecInt("Priority"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_SubscribeKeyPress_CannotSubscribeListener,
                            LogID.SubscribeKeyPress + "Cannot subscribe listener %d.",
                            asList(new DisplayTypeDecInt("Listener id"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_SubscribeKeyPress_SubscriptionAlreadyExists,
                            LogID.SubscribeKeyPress
                                    + "Subscription already exists for pid: %d, key: %d, priority: %d.",
                            asList(
                                    new DisplayTypeDecInt("Process id"),
                                    new DisplayTypeDecInt("Key"),
                                    new DisplayTypeDecInt("Priority"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_SubscribeKeyPress_ListenerNotSubscribed,
                            LogID.SubscribeKeyPress
                                    + "Called pid: %d, listener id: %d was not subscribed.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_SubscribeKeyPress_InvalidKeyPrioSubscribe,
                            LogID.SubscribeKeyPress
                                    + "Invalid key: %d and/or priority: %d out of range.",
                            asList(
                                    new DisplayTypeDecInt("Key"),
                                    new DisplayTypeDecInt("Priority"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeKeyPress_No_Access_To_Key,
                            LogID.SubscribeKeyPress
                                    + "No access to the key: %d, this key is for the Monitor.",
                            asList(new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeKeyPress_Exit,
                            LogID.SubscribeKeyPress + "exit. Result: %d.",
                            asList(new DisplayTypeDecInt("Result"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_UnsubscribeKeyPress_Enter,
                            LogID.UnsubscribeKeyPress + "enter (pid: %d, listener: %d, key %d.).",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_UnsubscribeKeyPress_Exit,
                            LogID.UnsubscribeKeyPress + "exit."),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_UnsubscribeKeyPress_Unsubscribed,
                            LogID.UnsubscribeKeyPress
                                    + "Caller pid: %d, lid: %d unsubscribed from key %d.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_UnsubscribeKeyPress_NotSubscribedBefore,
                            LogID.UnsubscribeKeyPress
                                    + "Pid:%d, lid:%d was not subscribed on %d before.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Key"))),

                    // LongPress
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeKeyLongPress_Enter,
                            LogID.SubscribeLongPress + " enter (pid: %d, key: %d).",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeKeyLongPress_Subscribed,
                            LogID.SubscribeLongPress
                                    + "Subscribed pid: %d, lid: %d to key %d on long press.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeLongPress_Failure,
                            LogID.SubscribeLongPress
                                    + "Subscribe failed. Pid: %d, lid: %d to key: %d on long press.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_SubscribeKeyLongPress_CannotSubscribeListener,
                            LogID.SubscribeLongPress
                                    + "Can't subscribe listener %d to key long press events.",
                            asList(new DisplayTypeDecInt("Listener id"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_SubscribeKeyLongPress_SubscriptionAlreadyExists,
                            LogID.SubscribeLongPress
                                    + "Subscription already exists for pid: %d, key: %d",
                            asList(
                                    new DisplayTypeDecInt("Process id"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_SubscribeKeyLongPress_ListenerNotSubscribed,
                            LogID.SubscribeLongPress
                                    + "Called pid: %d, listener id: %d was not subscribed.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_SubscribeKeyLongPress_InvalidKeySubscribe,
                            LogID.SubscribeLongPress + "Invalid key: %d is out of range.",
                            asList(new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_SubscribeKeyLongPress_No_Access_To_Key,
                            LogID.SubscribeLongPress
                                    + "No access to the key: %d, this key is for the Monitor.",
                            asList(new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeKeyLongPress_Exit,
                            LogID.SubscribeLongPress + "exit. Result: %d.",
                            asList(new DisplayTypeDecInt("Result"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_UnsubscribeKeyLongPress_Enter,
                            LogID.UnsubscribeLongPress + "enter (pid: %d, listener: %d key: %d).",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_UnsubscribeKeyLongPress_Unsubscribed,
                            LogID.UnsubscribeLongPress
                                    + "Pid: %d, lid: %d unsubscribed from key: %d long press.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_UnsubscribeKeyLongPress_NotSubscribedBefore,
                            LogID.UnsubscribeLongPress
                                    + "Pid:%d, lid:%d wasn't subscribed to key:%d before.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_UnsubscribeKeyLongPress_Exit,
                            LogID.UnsubscribeLongPress + "exit."),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_OnKeyLongPressCB_Enter,
                            LogID.LongPressCB + "enter (pid %d, key %d)",
                            asList(
                                    new DisplayTypeDecInt("Called pid"),
                                    new DisplayTypeDecInt("Called pid"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_OnKeyLongPressCB_NotifyListener,
                            LogID.LongPressCB + "Notify pid: %d, lid: %d about long press key: %d.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_OnKeyLongPressCB_Exception,
                            LogID.LongPressCB + "Remote exception."),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_OnKeyLongPressCB_ListenerNotFound,
                            LogID.LongPressCB
                                    + "Listener pid: %d for long press key: %d not found.",
                            asList(
                                    new DisplayTypeDecInt("Process id"),
                                    new DisplayTypeDecInt("Key"))),

                    // short press
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeKeyShortPress_Enter,
                            LogID.SubscribeShortPress + "enter (pid: %d, key: %d).",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeKeyShortPress_Subscribed,
                            LogID.SubscribeShortPress
                                    + "Subscribed pid: %d, lid: %d to %d on short press.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeKeyShortPress_Failure,
                            LogID.SubscribeShortPress
                                    + "Subscribe failed. Pid: %d, lid: %d to key: %d on short press.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_SubscribeKeyShortPress_CannotSubscribeListener,
                            LogID.SubscribeShortPress
                                    + "Can't subscribe listener %d to Key short Press events.",
                            asList(new DisplayTypeDecInt("Listener id"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_SubscribeKeyShortPress_SubscriptionAlreadyExists,
                            LogID.SubscribeShortPress
                                    + "Subscription already exists for pid: %d, key: %d",
                            asList(
                                    new DisplayTypeDecInt("Process id"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_SubscribeKeyShortPress_ListenerNotSubscribed,
                            LogID.SubscribeShortPress
                                    + "Called pid: %d, listener id: %d was not subscribed.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeKeyShortPress_InvalidKey,
                            LogID.SubscribeShortPress + "Invalid key: %d is out of range.",
                            asList(new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_SubscribeKeyShortPress_No_Access_To_Key,
                            LogID.SubscribeShortPress
                                    + "No access to the key: %d, this key is for the Monitor.",
                            asList(new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeKeyShortPress_Exit,
                            LogID.SubscribeShortPress + "exit. Result: %d.",
                            asList(new DisplayTypeDecInt("Result"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_UnsubscribeKeyShortPress_Enter,
                            LogID.UnsubscribeShortPress + "enter (pid: %d, listener: %d, key: %d).",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_UnsubscribeKeyShortPress_Unsubscribed,
                            LogID.UnsubscribeShortPress
                                    + "Pid: %d, lid: %d unsubscribed from key: %d.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_UnsubscribeKeyShortPress_NotSubscribedBefore,
                            LogID.UnsubscribeShortPress
                                    + "Pid: %d, lid: %d was not subscribed to key: %d before.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_UnsubscribeKeyShortPress_Exit,
                            LogID.UnsubscribeShortPress + "exit."),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_OnKeyShortPressCB_Enter,
                            LogID.ShortPressCB + "enter (pid %d, key %d)",
                            asList(
                                    new DisplayTypeDecInt("Called pid"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_OnKeyShortPressCB_Exception,
                            LogID.ShortPressCB + "Remote exception."),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_onKeyShortPressCB_NotifyListener,
                            LogID.ShortPressCB
                                    + "Notify pid: %d, lid: %d about short press key: %d.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_onKeyShortPressCB_ListenerNotFound,
                            LogID.ShortPressCB
                                    + "Listener pid: %d for short press key: %d not found.",
                            asList(
                                    new DisplayTypeDecInt("Process id"),
                                    new DisplayTypeDecInt("Key"))),

                    // key list
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeKeyList_Enter,
                            LogID.SubscribeKeyList + "enter (pid: %d, len: %d).",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Length"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_SubscribeKeyList_ListenerNotSubscribed,
                            LogID.SubscribeKeyList
                                    + "Called pid: %d, listener id: %d was not subscribed.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeKeyList_InvalidKeySubscribe,
                            LogID.SubscribeKeyList
                                    + "Invalid key: %d and/or priority: %d in %d item of the list.",
                            asList(
                                    new DisplayTypeDecInt("Key"),
                                    new DisplayTypeDecInt("Priority"),
                                    new DisplayTypeDecInt("Item"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeKeyList_Subscribed,
                            LogID.SubscribeKeyList
                                    + "Subscribed pid: %d, lid: %d to list of %d keys.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Key count"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeKeyList_Failure,
                            LogID.SubscribeKeyList
                                    + "Subscribe failed. Pid: %d, lid: %d to key list.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeKeyList_Exit,
                            LogID.SubscribeKeyList + "exit. Result: %d.",
                            asList(new DisplayTypeDecInt("Result"))),

                    // resumeKeyNotification
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_ResumeKeyEventsNotification_Enter,
                            LogID.ResumeKey + "enter (pid: %d, key: %d).",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_ResumeKeyEventsNotification_PermissionDenied,
                            LogID.ResumeKey + "Pid: %d, key %d. Permission denied.",
                            asList(new DisplayTypeDecInt("pid"), new DisplayTypeDecInt("key"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_ResumeKeyEventsNotification_No_Access_To_Key,
                            LogID.ResumeKey
                                    + "No access to the key: %d, this key is for the Monitor.",
                            asList(new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_ResumeKeyEventsNotification_Exit,
                            LogID.ResumeKey + "exit. Result: %d.",
                            asList(new DisplayTypeDecInt("Result"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_ResumeKeyEventsNotification_Resumed,
                            LogID.ResumeKey + "Caller pid: %d. Key %d was resumed.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_ResumeKeyEventsNotification_Failed,
                            LogID.ResumeKey + "Resuming key %d caller pid: %d failed.",
                            asList(
                                    new DisplayTypeDecInt("Key"),
                                    new DisplayTypeDecInt("Called pid"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_ResumeKeyEventsNotification_InvalidKey,
                            LogID.ResumeKey + "Invalid key: %d - out of range. Called pid: %d.",
                            asList(
                                    new DisplayTypeDecInt("Key"),
                                    new DisplayTypeDecInt("Called pid"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_ResumeKeyEventsNotificationList_Enter,
                            LogID.ResumeKeyList + "enter (pid: %d, len: %d).",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Length"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_ResumeKeyEventsNotificationList_PermissionDenied,
                            LogID.ResumeKeyList
                                    + "Pid: %d, key list by length %d. Permission denied.",
                            asList(new DisplayTypeDecInt("pid"), new DisplayTypeDecInt("length"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_ResumeKeyEventsNotificationList_Exit,
                            LogID.ResumeKeyList + "exit. Result: %d.",
                            asList(new DisplayTypeDecInt("Result"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_ResumeKeyEventsNotificationList_InvalidKey,
                            LogID.ResumeKeyList
                                    + "Invalid key: %d - out of range. List item %d, pid: %d.",
                            asList(
                                    new DisplayTypeDecInt("key"),
                                    new DisplayTypeDecInt("item"),
                                    new DisplayTypeDecInt("Called pid"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_ResumeKeyEventsNotificationList_Resumed,
                            LogID.ResumeKeyList
                                    + "Resumed notifications for list with %d keys. Called pid %d",
                            asList(
                                    new DisplayTypeDecInt("Key count"),
                                    new DisplayTypeDecInt("Called pid"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_ResumeKeyEventsNotificationList_Failed,
                            LogID.ResumeKeyList
                                    + "Resuming keys events notification failed. Called pid: %d",
                            asList(new DisplayTypeDecInt("Called pid"))),

                    // all keys
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_UnsubscribeAllKeys_Enter,
                            LogID.UnsubscribeAllKeys + "enter (pid: %d).",
                            asList(new DisplayTypeDecInt("Caller pid"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_UnsubscribeAllKeys_Unsubscribed,
                            LogID.UnsubscribeAllKeys + "Pid: %d unsubscribed.",
                            asList(new DisplayTypeDecInt("Caller pid"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_UnsubscribeAllKeys_Exit,
                            LogID.UnsubscribeAllKeys + "exit."),

                    // on KeyCB
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_OnKeyCB_Enter,
                            LogID.KeyCB + "enter (pid %d, key %d, prio %d, value %d).",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Key"),
                                    new DisplayTypeDecInt("Priority"),
                                    new DisplayTypeDecInt("Value"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_onKeyCB_NotifyListener,
                            LogID.KeyCB
                                    + "Notify pid: %d, lid: %d. Key: %d, priority: %d, state: %d.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Key"),
                                    new DisplayTypeDecInt("Priority"),
                                    new DisplayTypeDecInt("State"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_OnKeyCallback_Exception,
                            LogID.KeyCB + "Remote exception."),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_onKeyCB_ListenerNotFound,
                            LogID.KeyCB + "Listener pid: %d for key: %d not found.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Key"))),

                    // secondPartyCB
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_onSecondPartyAppKeyPressCB,
                            LogID.EIKSImpl + "onSecondPartyAppKeyPressCB: key %d, value %d",
                            asList(new DisplayTypeDecInt("Key"), new DisplayTypeDecInt("Value"))),

                    // androidFwCB
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_onAndroidFwKeyPressCB,
                            LogID.EIKSImpl + "onAndroidFwKeyPressCB: key %d, value %d",
                            asList(new DisplayTypeDecInt("Key"), new DisplayTypeDecInt("Value"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_UnregisterListener,
                            LogID.EIKSImpl + "unregisterListener: key %d",
                            asList(new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_AddListenerToMap,
                            LogID.EIKSImpl + "addListenerToMap: pid %d, key %d, prio %d",
                            asList(
                                    new DisplayTypeDecInt("Called pid"),
                                    new DisplayTypeDecInt("Key"),
                                    new DisplayTypeDecInt("Prio"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_AddListenerToMap_Added,
                            LogID.EIKSImpl
                                    + "addListenerToMap: Added lid: %d to map of key: %d, priority: %d.",
                            asList(
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Key"),
                                    new DisplayTypeDecInt("Priority"))),

                    // remove all listeners
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_RemoveAllListeners_Enter,
                            LogID.RemoveAll + "enter (pid %d)",
                            asList(new DisplayTypeDecInt("Called pid"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_RemoveAllListeners_Removed,
                            LogID.RemoveAll + "removed %d listeners by pid: %d.",
                            asList(
                                    new DisplayTypeDecInt("Listener count"),
                                    new DisplayTypeDecInt("Process id"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_RemoveAllListeners_RemovedListenerById,
                            LogID.RemoveAll + "removed listener with id: %d.",
                            asList(new DisplayTypeDecInt("Listener id"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_RemoveAllListeners_ListenersNotFound,
                            LogID.RemoveAll + "Listeners by pid: %d not found.",
                            asList(new DisplayTypeDecInt("Process id"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_scheduleUnregisteringOfListenerInPressReleaseCycle,
                            LogID.EIKSImpl
                                    + "scheduleUnregisteringOfListenerInPressReleaseCycle: key %d, prop %d.",
                            asList(
                                    new DisplayTypeDecInt("Key"),
                                    new DisplayTypeDecInt("Priority"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_IsListenerSubscribed,
                            LogID.EIKSImpl + "Is listener subscribed: %d.",
                            asList(new DisplayTypeDecInt("Process id"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_ListenerNotSubscribed,
                            LogID.EIKSImpl + "Listener is not subscribed: %d.",
                            asList(new DisplayTypeDecInt("Process id"))),

                    /** AndroidFwKeySender log-messages */
                    new LogFormat(
                            LogID.AndroidFwKeySender_SendKeyPress_SendPressEventToAndroid,
                            LogID.AndroidFwSender
                                    + "Send PRESS event to Android. Android key code [%d]"),
                    new LogFormat(
                            LogID.AndroidFwKeySender_SendKeyLongPress_SendLongPressEventToAndroid,
                            LogID.AndroidFwSender
                                    + "Send LONG_PRESS event to Android. Android key code  [%d]"),
                    new LogFormat(
                            LogID.AndroidFwKeySender_SendKeyRelease_SendKeyReleaseEventToAndroid,
                            LogID.AndroidFwSender
                                    + "Send RELEASE event to Android. Android key code  [%d]"),

                    /** AndroidKey listener */
                    new LogFormat(
                            LogID.AndroidKeyListener_onEvent_Enter,
                            LogID.AndroidListener + "onEvent exit (key code %d, action %d).",
                            asList(new DisplayTypeDecInt("Key"), new DisplayTypeDecInt("Action"))),
                    new LogFormat(
                            LogID.AndroidKeyListener_onEvent_requestEventProcessing,
                            LogID.AndroidListener
                                    + "onEvent. Request event processing, key code %d, value %d.",
                            asList(new DisplayTypeDecInt("Key"), new DisplayTypeDecInt("Value"))),
                    new LogFormat(
                            LogID.AndroidKeyListener_onEvent_Exit,
                            LogID.AndroidListener + "onEvent exit."),

                    /** Android receiver */
                    new LogFormat(
                            LogID.AndroidKeyEventReceiver_onReceive_Enter,
                            LogID.AndroidReceiver + "onReceive enter."),
                    new LogFormat(
                            LogID
                                    .AndroidKeyEventReceiver_onReceive_ReceivedUnhandledEventFromAndroid,
                            LogID.AndroidReceiver
                                    + "onReceive. Received unhandled event from AndroidFW. Android key code [%d]",
                            asList(new DisplayTypeDecInt("Android key code"))),
                    new LogFormat(
                            LogID.AndroidKeyEventReceiver_onReceive_NotifyAndroidEventListeners,
                            LogID.AndroidReceiver
                                    + "onReceive. Notify AndroidEventNotification listeners."),
                    new LogFormat(
                            LogID
                                    .AndroidKeyEventReceiver_onReceive_ListOfAndroidEventListenersIsEmpty,
                            LogID.AndroidReceiver
                                    + "onReceive. List of AndroidEventNotification listeners is empty."),
                    new LogFormat(
                            LogID.AndroidKeyEventReceiver_UnexpectedEventReceivedFromAndroid,
                            LogID.AndroidReceiver
                                    + "onReceive. Can't handle intent. Missing extras"),
                    new LogFormat(
                            LogID.AndroidKeyEventReceiver_onReceive_Exit,
                            LogID.AndroidReceiver + "onReceive exit."),

                    // subscribe monitor key
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeMonitorKey_Enter,
                            LogID.SubscribeMonitorKey + "enter (pid: %d, key: %d).",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeMonitorKey_Subscribed,
                            LogID.SubscribeMonitorKey
                                    + "Subscribed pid: %d, lid: %d to %d on monitor key.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeMonitorKey_Failure,
                            LogID.SubscribeMonitorKey
                                    + "Subscribe failed. Pid: %d, lid: %d to key: %d on monitor key.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_SubscribeMonitorKey_CannotSubscribeListener,
                            LogID.SubscribeMonitorKey
                                    + "Can't subscribe listener %d to Key monitor key events.",
                            asList(new DisplayTypeDecInt("Listener id"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_SubscribeMonitorKey_SubscriptionAlreadyExists,
                            LogID.SubscribeMonitorKey
                                    + "Subscription already exists for pid: %d, key: %d",
                            asList(
                                    new DisplayTypeDecInt("Process id"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_SubscribeMonitorKey_ListenerNotSubscribed,
                            LogID.SubscribeMonitorKey
                                    + "Called pid: %d, listener id: %d was not subscribed.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeMonitorKey_InvalidKey,
                            LogID.SubscribeMonitorKey + "Invalid key: %d is out of range.",
                            asList(new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeMonitorKey_PermissionDenied,
                            LogID.SubscribeMonitorKey
                                    + "(pid: %d, key: %d, lid %d). Permission denied.",
                            asList(
                                    new DisplayTypeDecInt("pid"),
                                    new DisplayTypeDecInt("key"),
                                    new DisplayTypeDecInt("listenerId"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeMonitorKey_Exit,
                            LogID.SubscribeMonitorKey + "exit. Result: %d.",
                            asList(new DisplayTypeDecInt("Result"))),

                    // unsubscribe monitor key
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_UnsubscribeMonitorKey_Enter,
                            LogID.UnsubscribeMonitorKey + "enter (pid: %d, listener: %d, key: %d).",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_UnsubscribeMonitorKey_Unsubscribed,
                            LogID.UnsubscribeMonitorKey
                                    + "Pid: %d, lid: %d unsubscribed from key: %d.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_UnsubscribeMonitorKey_NotSubscribedBefore,
                            LogID.UnsubscribeMonitorKey
                                    + "Pid: %d, lid: %d was not subscribed to key: %d before.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_UnsubscribeMonitorKey_Exit,
                            LogID.UnsubscribeMonitorKey + "exit."),

                    // subscribe monitor
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeMonitorAllKeys_Enter,
                            LogID.SubscribeMonitorAllKeys + "enter (pid: %d, listenerId: %d).",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("listenerId"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeMonitorAllKeys_Subscribed,
                            LogID.SubscribeMonitorAllKeys
                                    + "Subscribed pid:%d, listenerId:%d, key[%d].",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeMonitorAllKeys_Failure,
                            LogID.SubscribeMonitorAllKeys
                                    + "Subscribe failed. Pid: %d, listenerId :%d.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_SubscribeMonitorAllKeys_PermissionDenied,
                            LogID.SubscribeMonitorAllKeys + "(pid: %d, lid %d). Permission denied.",
                            asList(
                                    new DisplayTypeDecInt("pid"),
                                    new DisplayTypeDecInt("listenerId"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeMonitorAllKeys_Exit,
                            LogID.SubscribeMonitorAllKeys + "exit. Result: %d.",
                            asList(new DisplayTypeDecInt("Result"))),

                    // unsubscribe monitor all keys
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_UnsubscribeMonitorAllKeys_Enter,
                            LogID.UnsubscribeMonitorAllKeys + "enter (pid: %d, listenerId: %d).",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("listenerId"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_UnsubscribeMonitorAllKeys_Unsubscribed,
                            LogID.UnsubscribeMonitorAllKeys + "Pid: %d unsubscribed.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("listenerId"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_UnsubscribeMonitorAllKeys_NotSubscribedBefore,
                            LogID.UnsubscribeMonitorKey
                                    + "Pid: %d, lid: %d was not subscribed to key: %d before.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_UnsubscribeMonitorAllKeys_Exit,
                            LogID.UnsubscribeMonitorAllKeys + "exit."),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_OnMonitorKeyCB_Enter,
                            LogID.MonitorPressCB + "enter (pid %d, lid %d, key %d)",
                            asList(
                                    new DisplayTypeDecInt("Called pid"),
                                    new DisplayTypeDecInt("listenerId"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_OnMonitorKeyCB_Exception,
                            LogID.MonitorPressCB + "Remote exception."),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_onMonitorKeyCB_ListenerNotFound,
                            LogID.MonitorPressCB + "Listener pid: %d for key: %d not found",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_onMonitorKeyCB_NotifyListener,
                            LogID.MonitorPressCB + "Notify pid: %d, lid: %d. Key: %d, state: %d.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Key"),
                                    new DisplayTypeDecInt("State"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeMonitorKeyList_Enter,
                            LogID.subscribeMonitorKeyList + "enter (pid: %d, len: %d, lid: %d).",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Length"),
                                    new DisplayTypeDecInt("ListenerId"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_SubscribeMonitorKeyList_PermissionDenied,
                            LogID.subscribeMonitorKeyList
                                    + "(pid: %d, list by length %d, lid: %d). Permission denied.",
                            asList(
                                    new DisplayTypeDecInt("pid"),
                                    new DisplayTypeDecInt("length"),
                                    new DisplayTypeDecInt("listenerId"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeMonitorKeyListExit,
                            LogID.subscribeMonitorKeyList + "exit. Result: %d.",
                            asList(new DisplayTypeDecInt("Result"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeMonitorKeyList_InvalidKey,
                            LogID.subscribeMonitorKeyList
                                    + "Invalid key: %d, in %d item of the list. Caller pid: %d.",
                            asList(
                                    new DisplayTypeDecInt("Key"),
                                    new DisplayTypeDecInt("Item"),
                                    new DisplayTypeDecInt("Caller pid"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeMonitorKeyList_Subscribed,
                            LogID.subscribeMonitorKeyList
                                    + "Subscribed. Called pid: %d, %d keys on list.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Key count"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_SubscribeMonitorKeyList_Failed,
                            LogID.subscribeMonitorKeyList + "Subscribe failed. Pid: %d",
                            asList(new DisplayTypeDecInt("Caller pid"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_UnsubscribeMonitorKeyList_Enter,
                            LogID.UnsubscribeMonitorKeyList
                                    + "enter (pid: %d, listener: %d, len: %d).",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Len"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_UnsubscribeMonitorKeyList_Unsubscribed,
                            LogID.UnsubscribeMonitorKeyList
                                    + "Pid: %d, lid: %d unsubscribed from key: %d.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceImpl_UnsubscribeMonitorKeyList_NotSubscribedBefore,
                            LogID.UnsubscribeMonitorKeyList
                                    + "Pid: %d, lid: %d was not subscribed to key: %d before.",
                            asList(
                                    new DisplayTypeDecInt("Caller pid"),
                                    new DisplayTypeDecInt("Listener id"),
                                    new DisplayTypeDecInt("Key"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceImpl_UnsubscribeMonitorKeyList_Exit,
                            LogID.UnsubscribeMonitorKeyList + "exit."));
}
