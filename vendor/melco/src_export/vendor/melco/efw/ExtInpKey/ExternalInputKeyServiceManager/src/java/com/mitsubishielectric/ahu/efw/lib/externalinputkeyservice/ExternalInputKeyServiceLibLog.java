/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice;

import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeDecInt;
import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.LogFormat;
import static java.util.Arrays.asList;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.List;

public final class ExternalInputKeyServiceLibLog {
    public static final Integer EIKM = MLog.EXTERNALINPUTKEY_MANAGER_FUNCTION_ID;

    public static final void initialize() {
        MLog.initialize(EIKM, logMessageFormats);
    }

    public static final void terminate() {
        MLog.terminate(EIKM);
    }

    public static final class LogID {
        private static final String EIKManager = "EIKM. ExternalInputKeyServiceManager::";

        public static final Integer ExternalInputKeyServiceManager_setBinder = 10;

        public static final Integer ExternalInputKeyServiceManager_SuspendKeyEventsNotification =
                11;
        public static final Integer
                ExternalInputKeyServiceManager_SuspendKeyEventsNotification_Exception = 12;
        public static final Integer
                ExternalInputKeyServiceManager_SuspendKeyEventsNotification_Result = 13;

        public static final Integer
                ExternalInputKeyServiceManager_SuspendKeyEventsNotificationList = 20;
        public static final Integer
                ExternalInputKeyServiceManager_SuspendKeyEventsNotificationList_Exception = 21;
        public static final Integer
                ExternalInputKeyServiceManager_suspendKeyEventsNotificationList_Result = 22;

        public static final Integer ExternalInputKeyServiceManager_SubscribeKeyPress = 30;
        public static final Integer ExternalInputKeyServiceManager_SubscribeKeyPress_Exception = 31;
        public static final Integer ExternalInputKeyServiceManager_SubscribeKeyPress_Result = 32;

        public static final Integer ExternalInputKeyServiceManager_SubscribeKeyLongPress = 40;
        public static final Integer ExternalInputKeyServiceManager_SubscribeKeyLongPress_Exception =
                41;
        public static final Integer ExternalInputKeyServiceManager_SubscribeKeyLongPress_Result =
                42;

        public static final Integer ExternalInputKeyServiceManager_SubscribeKeyShortPress = 50;
        public static final Integer
                ExternalInputKeyServiceManager_SubscribeKeyShortPress_Exception = 51;
        public static final Integer ExternalInputKeyServiceManager_SubscribeKeyShortPress_Result =
                52;

        public static final Integer ExternalInputKeyServiceManager_SubscribeKeyList = 60;
        public static final Integer ExternalInputKeyServiceManager_SubscribeKeyList_Exception = 61;
        public static final Integer ExternalInputKeyServiceManager_SubscribeKeyList_Result = 62;

        public static final Integer ExternalInputKeyServiceManager_ResumeKeyEventsNotification = 70;
        public static final Integer
                ExternalInputKeyServiceManager_ResumeKeyEventsNotification_Exception = 71;
        public static final Integer
                ExternalInputKeyServiceManager_ResumeKeyEventsNotification_Result = 72;

        public static final Integer ExternalInputKeyServiceManager_ResumeKeyEventsNotificationList =
                80;
        public static final Integer
                ExternalInputKeyServiceManager_ResumeKeyEventsNotificationList_Exception = 81;
        public static final Integer
                ExternalInputKeyServiceManager_ResumeKeyEventsNotificationList_Result = 82;

        public static final Integer ExternalInputKeyServiceManager_UnsubscribeKeyPress = 90;
        public static final Integer ExternalInputKeyServiceManager_UnsubscribeKeyPress_Exception =
                91;

        public static final Integer ExternalInputKeyServiceManager_UnsubscribeKeyLongPress = 100;
        public static final Integer
                ExternalInputKeyServiceManager_UnsubscribeKeyLongPress_Exception = 101;

        public static final Integer ExternalInputKeyServiceManager_UnsubscribeKeyShortPres = 110;
        public static final Integer
                ExternalInputKeyServiceManager_UnsubscribeKeyShortPres_Exception = 111;

        public static final Integer ExternalInputKeyServiceManager_UnsubscribeAllKeys = 120;
        public static final Integer ExternalInputKeyServiceManager_UnsubscribeAllKeys_Exception =
                121;

        public static final Integer ExternalInputKeyServiceManager_SubscribeMonitorKey = 130;
        public static final Integer ExternalInputKeyServiceManager_SubscribeMonitorKey_Exception =
                131;
        public static final Integer ExternalInputKeyServiceManager_SubscribeMonitorKey_Result = 132;
        public static final Integer ExternalInputKeyServiceManager_UnsubscribeMonitorKey = 133;
        public static final Integer ExternalInputKeyServiceManager_UnsubscribeMonitorKey_Exception =
                134;

        public static final Integer ExternalInputKeyServiceManager_SubscribeMonitorAllKeys = 140;
        public static final Integer
                ExternalInputKeyServiceManager_SubscribeMonitorAllKeys_Exception = 141;
        public static final Integer ExternalInputKeyServiceManager_SubscribeMonitorAllKeys_Result =
                142;
        public static final Integer ExternalInputKeyServiceManager_UnsubscribeMonitorAllKeys = 150;
        public static final Integer
                ExternalInputKeyServiceManager_UnsubscribeMonitorAllKeys_Exception = 151;

        public static final Integer ExternalInputKeyServiceManager_SubscribeMonitorKeyList = 60;
        public static final Integer
                ExternalInputKeyServiceManager_SubscribeMonitorKeyList_Exception = 61;
        public static final Integer ExternalInputKeyServiceManager_SubscribeMonitorKeyList_Result =
                62;
        public static final Integer ExternalInputKeyServiceManager_UnsubscribeMonitorKeyList = 150;
        public static final Integer
                ExternalInputKeyServiceManager_UnsubscribeMonitorKeyList_Exception = 151;
    }

    public static final List<LogFormat> logMessageFormats =
            asList(
                    // ExternalInputKeyManager.java
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_setBinder,
                            LogID.EIKManager + "setBinder"),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_SuspendKeyEventsNotification,
                            LogID.EIKManager + "suspendKeyEventsNotification."),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceManager_SuspendKeyEventsNotification_Exception,
                            LogID.EIKManager + "suspendKeyEventsNotification: Remote exception: %s",
                            asList(new MLog.DisplayTypeString(1024, "Exception"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceManager_SuspendKeyEventsNotification_Result,
                            LogID.EIKManager + "suspendKeyEventsNotification: Result %d.",
                            asList(new DisplayTypeDecInt("Result"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_SuspendKeyEventsNotificationList,
                            LogID.EIKManager + "suspendKeyEventsNotificationList."),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceManager_SuspendKeyEventsNotificationList_Exception,
                            LogID.EIKManager
                                    + "suspendKeyEventsNotificationList: Remote exception: %s",
                            asList(new MLog.DisplayTypeString(1024, "Exception"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceManager_suspendKeyEventsNotificationList_Result,
                            LogID.EIKManager + "suspendKeyEventsNotificationList: Result %d",
                            asList(new DisplayTypeDecInt("Result"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_SubscribeKeyPress,
                            LogID.EIKManager + "subscribeKeyPress."),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_SubscribeKeyPress_Exception,
                            LogID.EIKManager + "subscribeKeyPress: Remote exception: %s",
                            asList(new MLog.DisplayTypeString(1024, "Exception"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_SubscribeKeyPress_Result,
                            LogID.EIKManager + "subscribeKeyPress: Result %d.",
                            asList(new DisplayTypeDecInt("Result"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_SubscribeKeyLongPress,
                            LogID.EIKManager + "subscribeKeyLongPress."),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_SubscribeKeyLongPress_Exception,
                            LogID.EIKManager + "subscribeKeyLongPress: Remote exception: %s",
                            asList(new MLog.DisplayTypeString(1024, "Exception"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_SubscribeKeyLongPress_Result,
                            LogID.EIKManager + "subscribeKeyLongPress: Result %d",
                            asList(new DisplayTypeDecInt("Result"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_SubscribeKeyShortPress,
                            LogID.EIKManager + "subscribeKeyShortPress."),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_SubscribeKeyShortPress_Exception,
                            LogID.EIKManager + "subscribeKeyShortPress: Remote exception: %s",
                            asList(new MLog.DisplayTypeString(1024, "Exception"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_SubscribeKeyShortPress_Result,
                            LogID.EIKManager + "subscribeKeyShortPress: Result %d.",
                            asList(new DisplayTypeDecInt("Result"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_SubscribeKeyList,
                            LogID.EIKManager + "subscribeKeyList."),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_SubscribeKeyList_Exception,
                            LogID.EIKManager + "subscribeKeyList: Remote exception: %s",
                            asList(new MLog.DisplayTypeString(1024, "Exception"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_SubscribeKeyList_Result,
                            LogID.EIKManager + "subscribeKeyList: Result %d.",
                            asList(new DisplayTypeDecInt("Result"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_ResumeKeyEventsNotification,
                            LogID.EIKManager + "resumeKeyEventsNotification."),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceManager_ResumeKeyEventsNotification_Exception,
                            LogID.EIKManager + "resumeKeyEventsNotification: Remote exception: %s",
                            asList(new MLog.DisplayTypeString(1024, "Exception"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_ResumeKeyEventsNotification_Result,
                            LogID.EIKManager + "resumeKeyEventsNotification: Result %d.",
                            asList(new DisplayTypeDecInt("Result"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_ResumeKeyEventsNotificationList,
                            LogID.EIKManager + "resumeKeyEventsNotificationList."),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceManager_ResumeKeyEventsNotificationList_Exception,
                            LogID.EIKManager
                                    + "resumeKeyEventsNotificationList: Remote exception: %s",
                            asList(new MLog.DisplayTypeString(1024, "Exception"))),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceManager_ResumeKeyEventsNotificationList_Result,
                            LogID.EIKManager + "resumeKeyEventsNotificationList: Result %d",
                            asList(new DisplayTypeDecInt("Result"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_UnsubscribeKeyPress,
                            LogID.EIKManager + "unsubscribeKeyPress."),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_UnsubscribeKeyPress_Exception,
                            LogID.EIKManager + "unsubscribeKeyPress: Remote exception: %s",
                            asList(new MLog.DisplayTypeString(1024, "Exception"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_UnsubscribeKeyLongPress,
                            LogID.EIKManager + "unsubscribeKeyLongPress."),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_UnsubscribeKeyLongPress_Exception,
                            LogID.EIKManager + "unsubscribeKeyLongPress: Remote exception: %s",
                            asList(new MLog.DisplayTypeString(1024, "Exception"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_UnsubscribeKeyShortPres,
                            LogID.EIKManager + "unsubscribeKeyShortPress."),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_UnsubscribeKeyShortPres_Exception,
                            LogID.EIKManager + "unsubscribeKeyShortPress: Remote exception: %s",
                            asList(new MLog.DisplayTypeString(1024, "Exception"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_UnsubscribeAllKeys,
                            LogID.EIKManager + "unsubscribeAllKeys."),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_UnsubscribeAllKeys_Exception,
                            LogID.EIKManager + "unsubscribeAllKeys: Remote exception: %s",
                            asList(new MLog.DisplayTypeString(1024, "Exception"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_SubscribeMonitorKey,
                            LogID.EIKManager + "subscribeMonitorKey."),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_SubscribeMonitorKey_Exception,
                            LogID.EIKManager + "subscribeMonitorKey: Remote exceptionx: %s",
                            asList(new MLog.DisplayTypeString(1024, "Exception"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_SubscribeMonitorKey_Result,
                            LogID.EIKManager + "subscribeMonitorKey: Result %d.",
                            asList(new DisplayTypeDecInt("Result"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_UnsubscribeMonitorKey,
                            LogID.EIKManager + "unsubscribeMonitorKey."),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_UnsubscribeMonitorKey_Exception,
                            LogID.EIKManager + "unsubscribeMonitorKey: Remote exception: %s",
                            asList(new MLog.DisplayTypeString(1024, "Exception"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_SubscribeMonitorAllKeys,
                            LogID.EIKManager + "subscribeMonitorAllKeys."),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_SubscribeMonitorAllKeys_Exception,
                            LogID.EIKManager + "subscribeMonitorAllKeys: Remote exception: %s",
                            asList(new MLog.DisplayTypeString(1024, "Exception"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_SubscribeMonitorAllKeys_Result,
                            LogID.EIKManager + "subscribeMonitorAllKeys: Result %d.",
                            asList(new DisplayTypeDecInt("Result"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_UnsubscribeAllKeys,
                            LogID.EIKManager + "unsubscribeMonitorAllKeys."),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_UnsubscribeAllKeys_Exception,
                            LogID.EIKManager + "unsubscribeMonitorAllKeys: Remote exception: %s",
                            asList(new MLog.DisplayTypeString(1024, "Exception"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_SubscribeMonitorKeyList,
                            LogID.EIKManager + "subscribeMonitorKeyList."),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_SubscribeMonitorKeyList_Exception,
                            LogID.EIKManager + "subscribeMonitorKeyList: Remote exception: %s",
                            asList(new MLog.DisplayTypeString(1024, "Exception"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_SubscribeMonitorKeyList_Result,
                            LogID.EIKManager + "subscribeMonitorKeyList: Result %d.",
                            asList(new DisplayTypeDecInt("Result"))),
                    new LogFormat(
                            LogID.ExternalInputKeyServiceManager_UnsubscribeMonitorKeyList,
                            LogID.EIKManager + "unsubscribeMonitorKeyList."),
                    new LogFormat(
                            LogID
                                    .ExternalInputKeyServiceManager_UnsubscribeMonitorKeyList_Exception,
                            LogID.EIKManager + "unsubscribeMonitorKeyList: Remote exception: %s",
                            asList(new MLog.DisplayTypeString(1024, "Exception"))));
}
