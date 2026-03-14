/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcavoicerecognitionservice;

import java.util.Map;
import java.util.HashMap;

public final class FcaVoiceRecognitionServiceLog {

    public static final int FUNC_ID = 2000033;

    public static final int LOG_ID_ON_CREATE = 1;
    public static final int LOG_ID_ON_DESTROY = 2;
    public static final int LOG_ID_ON_START_COMMAND = 3;
    public static final int LOG_ID_ON_BIND = 4;
    public static final int LOG_ID_GET_NUM_TTS_MESSAGE_RECEIVED = 5;
    public static final int LOG_ID_GET_TTS_MESSAGE_INITIATED = 6;
    public static final int LOG_ID_GET_VR_STATUS = 7;
    public static final int LOG_ID_GET_EXT_DEVICE_VR_STATUS = 8;
    public static final int LOG_ID_GET_ON_BOARD_VR_STATUS = 9;
    public static final int LOG_ID_REGISTER_VOICE_RECOGNITION_CALLBACK = 10;
    public static final int LOG_ID_UNREGISTER_VOICE_RECOGNITION_CALLBACK = 11;

    public final static Map<Integer, String> logMessageFormats;
    static {
        logMessageFormats = new HashMap<Integer, String>();
        logMessageFormats.put(LOG_ID_ON_CREATE, "onCreate()\n");
        logMessageFormats.put(LOG_ID_ON_DESTROY, "onDestroy()\n");
        logMessageFormats.put(LOG_ID_ON_START_COMMAND, "onStartCommand(): flags: %x\n");
        logMessageFormats.put(LOG_ID_ON_BIND, "onBind()\n");
        logMessageFormats.put(LOG_ID_GET_NUM_TTS_MESSAGE_RECEIVED, "getNumTTSMessageReceived()\n");
        logMessageFormats.put(LOG_ID_GET_TTS_MESSAGE_INITIATED, "getTTSMessageInitiated()\n");
        logMessageFormats.put(LOG_ID_GET_VR_STATUS, "getVRStatus()\n");
        logMessageFormats.put(LOG_ID_GET_EXT_DEVICE_VR_STATUS, "getExtDeviceVRStatus()\n");
        logMessageFormats.put(LOG_ID_GET_ON_BOARD_VR_STATUS, "getOnBoardVRStatus()\n");
        logMessageFormats.put(LOG_ID_REGISTER_VOICE_RECOGNITION_CALLBACK, "registerVoiceRecognitionCallback()\n");
        logMessageFormats.put(LOG_ID_UNREGISTER_VOICE_RECOGNITION_CALLBACK, "unregisterVoiceRecognitionCallback()\n");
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
