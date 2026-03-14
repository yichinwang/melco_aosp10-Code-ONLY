/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeString;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeDecInt;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.LogFormat;

import java.util.Arrays;
import java.util.List;

public final class EventNotificationLog {

    public static final int FUNC_ID = 2000036;

    private static final int TAG_SIZE_STRING_128 = 128;
    private static final int TAG_SIZE_STRING_512 = 512;

    public static final int LOG_ID_TOUCH_DATA_LOSS_PREV_NOT_FINISHED = 1;
    public static final int LOG_ID_TOUCH_DATA_LOSS_CODES_NEQ_VALUES = 2;
    public static final int LOG_ID_TOUCH_EVENT_SENT = 3;
    public static final int LOG_ID_SCREEN_EVENT_UNKNOWN_PACKAGENAME = 4;
    public static final int LOG_ID_SCREEN_EVENT_UNKNOWN_VOLATILE = 5;
    public static final int LOG_ID_SCREEN_EVENT_SENT = 6;
    public static final int LOG_ID_KEY_EVENT_SENT = 7;
    public static final int LOG_ID_KEY_EVENT_UNKNOWN_EKEY = 8;
    public static final int LOG_ID_KEY_EVENT_UNKNOWN_VEH_MODEL = 9;
    public static final int LOG_ID_KEY_EVENT_ERROR_VEH_MODEL = 10;
    public static final int LOG_ID_KEY_EVENTS_JNI_NOT_LOADED = 11;
    public static final int LOG_ID_KEY_EVENTS_HANDLER_INITIALIZE = 12;
    public static final int LOG_ID_KEY_EVENTS_HANDLER_NOT_INITIALIZE = 13;
    public static final int LOG_ID_UNSATISFIED_LINK_ERROR_OCCURRED = 14;
    public static final int LOG_ID_TOUCH_EVENTS_JNI_NOT_LOADED = 15;
    public static final int LOG_ID_TOUCH_EVENTS_HANDLER_INITIALIZE = 16;
    public static final int LOG_ID_TOUCH_EVENTS_HANDLER_NOT_INITIALIZE = 17;

    public final static List<LogFormat> logMessageFormats = Arrays.asList(
        new LogFormat(LOG_ID_TOUCH_DATA_LOSS_PREV_NOT_FINISHED,
                "TOUCH: event was not sent, not enough data"),
        new LogFormat(LOG_ID_TOUCH_DATA_LOSS_CODES_NEQ_VALUES,
                "TOUCH: number of received codes is not equal to number of values"),
        new LogFormat(LOG_ID_TOUCH_EVENT_SENT,
                "TOUCH: Event %d sent: %s",
                Arrays.asList(
                        new DisplayTypeDecInt("hashcode"),
                        new DisplayTypeString(TAG_SIZE_STRING_512, "extra"))),
        new LogFormat(LOG_ID_SCREEN_EVENT_UNKNOWN_PACKAGENAME,
                "SCREEN: Notified %s cannot be identified",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_STRING_128, "packageName"))),
        new LogFormat(LOG_ID_SCREEN_EVENT_UNKNOWN_VOLATILE,
                "SCREEN: Notified %s with volatile layer type cannot be identified",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_STRING_128, "packageName"))),
        new LogFormat(LOG_ID_SCREEN_EVENT_SENT,
                "SCREEN: Event %d sent: %s",
                Arrays.asList(
                        new DisplayTypeDecInt("hashcode"),
                        new DisplayTypeString(TAG_SIZE_STRING_512, "extra"))),
        new LogFormat(LOG_ID_KEY_EVENT_SENT,
                "KEY: Event %d sent: %s",
                Arrays.asList(
                        new DisplayTypeDecInt("hashcode"),
                        new DisplayTypeString(TAG_SIZE_STRING_512, "extra"))),
        new LogFormat(LOG_ID_KEY_EVENT_UNKNOWN_EKEY,
                "KEY: eKey is unknown %d",
                Arrays.asList(new DisplayTypeDecInt("eKey"))),
        new LogFormat(LOG_ID_KEY_EVENT_UNKNOWN_VEH_MODEL,
                "KEY: Vehicle Model is unknown %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_STRING_128, "eKey"))),
        new LogFormat(LOG_ID_KEY_EVENT_ERROR_VEH_MODEL,
                "KEY: Vehicle Model obtaining failed"),
        new LogFormat(LOG_ID_KEY_EVENTS_JNI_NOT_LOADED,
                "KEY: key_events_jni library not loaded"),
        new LogFormat(LOG_ID_KEY_EVENTS_HANDLER_INITIALIZE,
                "KEY: Key events handler is initialized"),
        new LogFormat(LOG_ID_KEY_EVENTS_HANDLER_NOT_INITIALIZE,
                "KEY: Key events handler isn`t initialized"),
        new LogFormat(LOG_ID_UNSATISFIED_LINK_ERROR_OCCURRED,
                "UnsatisfiedLinkError occurred when loading native library in %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_STRING_512, "method"))),
        new LogFormat(LOG_ID_TOUCH_EVENTS_JNI_NOT_LOADED,
                "TOUCH: touch_events_jni library not loaded"),
        new LogFormat(LOG_ID_TOUCH_EVENTS_HANDLER_INITIALIZE,
                "TOUCH: Touch events handler is initialized"),
        new LogFormat(LOG_ID_TOUCH_EVENTS_HANDLER_NOT_INITIALIZE,
                "TOUCH: Touch events handler isn`t initialized")
    );
}
