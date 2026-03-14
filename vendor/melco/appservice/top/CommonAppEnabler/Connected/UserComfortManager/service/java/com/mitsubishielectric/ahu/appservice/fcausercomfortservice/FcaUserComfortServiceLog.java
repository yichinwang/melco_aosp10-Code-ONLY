/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcausercomfortservice;

import java.util.Map;
import java.util.HashMap;

public final class FcaUserComfortServiceLog {

    public static final int FUNC_ID = 2000031;

    public static final int LOG_ID_ON_CREATE = 1;
    public static final int LOG_ID_ON_DESTROY = 2;
    public static final int LOG_ID_ON_START_COMMAND = 3;
    public static final int LOG_ID_ON_BIND = 4;
    public static final int LOG_ID_GET_LUMBAR_IN_OUT_REQUEST_STATUS = 6;
    public static final int LOG_ID_GET_LUMBAR_UP_DOWN_REQUEST_STATUS = 7;
    public static final int LOG_ID_GET_BOLSTER_BACK_REQUEST_STATUS = 8;
    public static final int LOG_ID_GET_BOLSTER_THIGH_REQUEST_STATUS = 9;
    public static final int LOG_ID_GET_MASSAGE_STATUS = 10;
    public static final int LOG_ID_CURRENT_MASSAGE_STATUS_INVALID = 11;
    public static final int LOG_ID_REGISTER_USER_COMFORT_CALLBACK = 12;
    public static final int LOG_ID_UNREGISTER_USER_COMFORT_CALLBACK = 13;

    public final static Map<Integer, String> logMessageFormats;
    static {
        logMessageFormats = new HashMap<Integer, String>();
        logMessageFormats.put(LOG_ID_ON_CREATE, "onCreate()\n");
        logMessageFormats.put(LOG_ID_ON_DESTROY, "onDestroy()\n");
        logMessageFormats.put(LOG_ID_ON_START_COMMAND, "onStartCommand(): flags: %x\n");
        logMessageFormats.put(LOG_ID_ON_BIND, "onBind()\n");
        logMessageFormats.put(LOG_ID_GET_LUMBAR_IN_OUT_REQUEST_STATUS, "getLumbarInOutRequestStatus(): isDriver = %d\n");
        logMessageFormats.put(LOG_ID_GET_LUMBAR_UP_DOWN_REQUEST_STATUS, "getLumbarUpDownRequestStatus(): isDriver = %d\n");
        logMessageFormats.put(LOG_ID_GET_BOLSTER_BACK_REQUEST_STATUS, "getBolsterBackRequestStatus(): isDriver = %d\n");
        logMessageFormats.put(LOG_ID_GET_BOLSTER_THIGH_REQUEST_STATUS, "getBolsterThighRequestStatus(): isDriver = %d\n");
        logMessageFormats.put(LOG_ID_GET_MASSAGE_STATUS, "getMassageStatus(): isDriver = %d; messageControl = %d\n");
        logMessageFormats.put(LOG_ID_CURRENT_MASSAGE_STATUS_INVALID, "getMassageStatus(): passed currentMessageStatus is out of acceptable values (%d)\n");
        logMessageFormats.put(LOG_ID_REGISTER_USER_COMFORT_CALLBACK, "registerUserComfortCallback()\n");
        logMessageFormats.put(LOG_ID_UNREGISTER_USER_COMFORT_CALLBACK, "unregisterUserComfortCallback()\n");
    }

    public static class MLog {

        public static final void initialize(int functionID,
                                            Map<Integer, String> logMessageFormats) {
            com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.initialize(functionID, logMessageFormats);
        }

        public static final void i(int functionID, int logID) {
            com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.i(functionID, logID);
        }
        public static final void i(int functionID, int logID, Object... args) {
            com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.i(functionID, logID, args);
        }

        public static final void w(int functionID, int logID) {
            com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.w(functionID, logID);
        }
        public static final void w(int functionID, int logID, Object... args) {
            com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.w(functionID, logID, args);
        }

        public static final void e(int functionID, int logID) {
            com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.e(functionID, logID);
        }
        public static final void e(int functionID, int logID, Object... args) {
            com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.e(functionID, logID, args);
        }

        public static void terminate(int funcId) {
            com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.terminate(funcId);
        }

    }
}
