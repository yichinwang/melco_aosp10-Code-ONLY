/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.handlers;

import static com.fca.uconnect.managers.IEventNotificationManager.EXTRA_APP_NAME;
import static com.fca.uconnect.managers.IEventNotificationManager.EXTRA_KEY;
import static com.fca.uconnect.managers.IEventNotificationManager.EXTRA_SOURCE;
import static com.fca.uconnect.managers.IEventNotificationManager.EXTRA_STATE;
import static com.fca.uconnect.managers.IEventNotificationManager.EXTRA_TIMESTAMP;

import static java.util.AbstractMap.SimpleImmutableEntry;

import android.os.Bundle;

import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.EventsDispatcher;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FcaEventNotificationServiceLog;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FirmwareEventsManager;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.EventNotificationLog;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters.AospAdapter;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters.FeatureSetAdapter;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.utillib.Utils;

import java.lang.UnsatisfiedLinkError;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class KeyEventsHandler {

    private static boolean mIsNativeLibraryLoad = false;

    static {
        try {
            System.loadLibrary("key_events_jni");
            mIsNativeLibraryLoad = true;
        } catch (UnsatisfiedLinkError e) {
            MLog.w(EventNotificationLog.FUNC_ID,
                    EventNotificationLog.LOG_ID_UNSATISFIED_LINK_ERROR_OCCURRED,
                    Utils.getLastMethodFromThrowable(e));
        }
    }

    private static final String EMPTY_STRING = "";
    private static final String CAN_DATA_NOT_SUPPORTED = EMPTY_STRING;

    private static final String VC_KEY_VEHICLE_MODEL =                  "VEHICLE_MODEL";
    private static final String VC_VALUE_VEHICLE_MODEL_GRAND_CHEROKEE = "G.Cherokee";
    private static final String VC_VALUE_VEHICLE_MODEL_DJ_D2 =          "DJ/D2";
    private static final String VC_VALUE_VEHICLE_MODEL_DT =             "DT";
    private static final String VC_VALUE_VEHICLE_MODEL_RU =             "RU";

    private static final String EXTRA_KEY_STATE_RELEASE = "STATE_RELEASED";
    private static final String EXTRA_KEY_STATE_PRESS =   "STATE_PRESSED";
    private static final String EXTRA_KEY_SOURCE_ICS =    "ics";
    private static final String EXTRA_KEY_SOURCE_SWC =    "swc";

    private VehicleConfigManager mVcManager = null;
    private String mCachedVehicleModelStr = EMPTY_STRING;

    private ExecutorService mKeyEventsHandlerThreadPool = null;

    // Early Loading Singleton
    private static final KeyEventsHandler INSTANCE = new KeyEventsHandler();

    private KeyEventsHandler() {}

    public static KeyEventsHandler getInstance() {
        return INSTANCE;
    }

    public native void startMonitoring();

    public native void stopMonitoring();

    public void initialize(VehicleConfigManager vcManager) {
        if (mIsNativeLibraryLoad) {
            mVcManager = vcManager;
            mKeyEventsHandlerThreadPool = Executors.newSingleThreadExecutor();
            startMonitoring();
            MLog.i(EventNotificationLog.FUNC_ID,
                    EventNotificationLog.LOG_ID_KEY_EVENTS_HANDLER_INITIALIZE);
        } else {
            MLog.w(EventNotificationLog.FUNC_ID,
                    EventNotificationLog.LOG_ID_KEY_EVENTS_JNI_NOT_LOADED);
        }
    }

    public void terminate() {
        if (mIsNativeLibraryLoad && mKeyEventsHandlerThreadPool != null) {
            stopMonitoring();
            mKeyEventsHandlerThreadPool.shutdownNow();
        } else {
            MLog.w(EventNotificationLog.FUNC_ID,
                    EventNotificationLog.LOG_ID_KEY_EVENTS_HANDLER_NOT_INITIALIZE);
        }

        mVcManager = null;
    }

    public void onKeyEvent(int eKey, int eKeyPriority, int eKeyAction) {
        if (mKeyEventsHandlerThreadPool != null) {
            mKeyEventsHandlerThreadPool.execute(() ->
                    onKeyEventAsync(eKey, eKeyAction,
                    // get the current acitvity as soon as possible not to get it changed
                    AospAdapter.getInstance().getTopActivityPackageName()));
        }
    }

    private void onKeyEventAsync(int eKey, int eKeyAction, String currentActivity) {
        String keyState = determineKeyState(eKeyAction);
        if (keyState != EMPTY_STRING) {
            String keyCanMessageSignal = determineCanMessageSignal(eKey);
            String keySource = determineKeySource(eKey);

            sendEvent(keyCanMessageSignal, keySource, keyState, currentActivity);
        }
    }

    private void sendEvent(String keyCanMessageSignal, String keySource,
            String keyState, String currentActivity) {
        Bundle data = new Bundle();

        data.putLong(EXTRA_TIMESTAMP,
                AospAdapter.getInstance().getTimestamp());
        data.putString(EXTRA_APP_NAME,
                currentActivity);
        data.putString(EXTRA_KEY,
                keyCanMessageSignal);
        data.putString(EXTRA_SOURCE,
                keySource);
        data.putString(EXTRA_STATE,
                keyState);

        MLog.i(EventNotificationLog.FUNC_ID,
                EventNotificationLog.LOG_ID_KEY_EVENT_SENT,
                data.hashCode(), data.toString());

        EventsDispatcher.getInstance().sendBroadcast(
                FirmwareEventsManager.KEY_EVENT, data);
    }

    private String determineKeySource(int eKey) {
        String keySource = EMPTY_STRING;

        if (sKeyNameToKeySourceMap.containsKey(eKey)) {
            keySource = sKeyNameToKeySourceMap.get(eKey);
        }

        return keySource;
    }

    private String determineKeyState(int eKeyAction) {
        String keyState = EMPTY_STRING;

        switch (eKeyAction) {
            case EKeyAction.RELEASE:
                keyState = EXTRA_KEY_STATE_RELEASE;
                break;
            case EKeyAction.PRESS:
                keyState = EXTRA_KEY_STATE_PRESS;
                break;
        }

        return keyState;
    }

    private String determineCanMessageSignal(int eKey) {
        String canMsgSignalStr = EMPTY_STRING;

        if (!sKeyNameToKeyCanData.containsKey(eKey)) {
            MLog.i(EventNotificationLog.FUNC_ID,
                    EventNotificationLog.LOG_ID_KEY_EVENT_UNKNOWN_EKEY, eKey);
        } else {
            String currentVehModel = getCurrentVehicleModel();
            Map<String,KeyCanData> canDataVehModelMap = sKeyNameToKeyCanData.get(eKey);

            if (!canDataVehModelMap.containsKey(currentVehModel)) {
                MLog.i(EventNotificationLog.FUNC_ID,
                        EventNotificationLog.LOG_ID_KEY_EVENT_UNKNOWN_VEH_MODEL,
                        currentVehModel);
            } else {
                KeyCanData canData = canDataVehModelMap.get(currentVehModel);
                canMsgSignalStr = canData.getCanData(
                        FeatureSetAdapter.getInstance().isEceFeatureEnabled());
            }
        }

        return canMsgSignalStr;
    }

    private String getCurrentVehicleModel() {
        if (mVcManager == null) {
            // it is assigned to an EMPTY_STRING in this case
            return mCachedVehicleModelStr;
        }

        // if this values has already been obtained, return the cached one
        if (!mCachedVehicleModelStr.isEmpty()) {
            return mCachedVehicleModelStr;
        }

        VCString vcOutput = new VCString();

        if (mVcManager.getString(VC_KEY_VEHICLE_MODEL, vcOutput) !=
                Error.ERR_SUCCESS) {
            MLog.i(EventNotificationLog.FUNC_ID,
                    EventNotificationLog.LOG_ID_KEY_EVENT_ERROR_VEH_MODEL);
        } else {
            mCachedVehicleModelStr = vcOutput.value;
        }

        return mCachedVehicleModelStr;
    }

    public static enum KeyCanDataType {
        REGULAR,                // no need to additionally process CAN data
        NOT_SUPPORTED,          // key is not supported
        ECE_RESOLUTION_NEEDED,  // CAN data depends on the current ECE
    }

    public static class KeyCanData {
        private KeyCanDataType mKeyCanDataType = KeyCanDataType.REGULAR;
        private String mEceCanData = EMPTY_STRING;
        private String mNonEceCanData = EMPTY_STRING;
        private String mCanData = EMPTY_STRING;

        // constructor for REGULAR or NOT_SUPPORTED CAN data type
        public KeyCanData(KeyCanDataType type, String val) {
            mKeyCanDataType = type;
            mCanData = val;
        }

        // constructor for ECE_RESOLUTION_NEEDED CAN data type
        public KeyCanData(KeyCanDataType type, String eceVal, String nonEceVal) {
            mKeyCanDataType = type;
            mEceCanData = eceVal;
            mNonEceCanData = nonEceVal;
        }

        public String getCanData(boolean isEceFeatureEnabled) {
            // KeyCanData.NOT_SUPPORTED is considered by default
            String res = EMPTY_STRING;

            switch (mKeyCanDataType) {
                case REGULAR:
                    res = mCanData;
                    break;
                case ECE_RESOLUTION_NEEDED:
                    res = resolveEceAndGetCanData(isEceFeatureEnabled);
                    break;
                case NOT_SUPPORTED:
                    // EMPTY_STRING is used for this case
                    break;
            }

            return res;
        }

        private String resolveEceAndGetCanData(boolean isEceFeatureEnabled) {
            if (isEceFeatureEnabled) {
                return mEceCanData;
            } else {
                return mNonEceCanData;
            }
        }
    }

    private static final Map<Integer,String> sKeyNameToKeySourceMap = new TreeMap<>();

    /**
     * Scheme of this map is shown below.
     * {EKey : {VehicleModel : KeyCanData}}
     * {key : value} - map entry
     */
    private static final Map<Integer,Map<String,KeyCanData>> sKeyNameToKeyCanData =
            new TreeMap<>();

    static {
        /**
         * sKeyNameToKeySourceMap initialization
         */
        sKeyNameToKeySourceMap.put(EKey.BROWSE_ENTER, EXTRA_KEY_SOURCE_ICS);
        sKeyNameToKeySourceMap.put(EKey.POWER, EXTRA_KEY_SOURCE_ICS);
        sKeyNameToKeySourceMap.put(EKey.MUTE, EXTRA_KEY_SOURCE_ICS);
        sKeyNameToKeySourceMap.put(EKey.SCREEN_OFF, EXTRA_KEY_SOURCE_ICS);
        sKeyNameToKeySourceMap.put(EKey.BACK, EXTRA_KEY_SOURCE_ICS);
        sKeyNameToKeySourceMap.put(EKey.STEERING_WHEEL_VOLUME_UP, EXTRA_KEY_SOURCE_SWC);
        sKeyNameToKeySourceMap.put(EKey.STEERING_WHEEL_VOLUME_DOWN, EXTRA_KEY_SOURCE_SWC);
        sKeyNameToKeySourceMap.put(EKey.STEERING_WHEEL_MUTE, EXTRA_KEY_SOURCE_SWC);
        sKeyNameToKeySourceMap.put(EKey.SEEK_UP, EXTRA_KEY_SOURCE_SWC);
        sKeyNameToKeySourceMap.put(EKey.SEEK_DOWN, EXTRA_KEY_SOURCE_SWC);
        sKeyNameToKeySourceMap.put(EKey.PHONE_ANSWER, EXTRA_KEY_SOURCE_SWC);
        sKeyNameToKeySourceMap.put(EKey.PHONE_HANGUP, EXTRA_KEY_SOURCE_SWC);
        sKeyNameToKeySourceMap.put(EKey.MODE_ADVANCE, EXTRA_KEY_SOURCE_SWC);
        sKeyNameToKeySourceMap.put(EKey.VOICE_RECOGNITION, EXTRA_KEY_SOURCE_SWC);
        sKeyNameToKeySourceMap.put(EKey.PRESET, EXTRA_KEY_SOURCE_SWC);
        sKeyNameToKeySourceMap.put(EKey.UP, EXTRA_KEY_SOURCE_SWC);
        sKeyNameToKeySourceMap.put(EKey.RIGHT, EXTRA_KEY_SOURCE_SWC);
        sKeyNameToKeySourceMap.put(EKey.DOWN, EXTRA_KEY_SOURCE_SWC);
        sKeyNameToKeySourceMap.put(EKey.LEFT, EXTRA_KEY_SOURCE_SWC);
        sKeyNameToKeySourceMap.put(EKey.OK, EXTRA_KEY_SOURCE_SWC);
        sKeyNameToKeySourceMap.put(EKey.PHONE, EXTRA_KEY_SOURCE_SWC);

        /**
         * sKeyNameToKeyCanData initialization
         */
        Map<String,KeyCanData> tmpMap = new TreeMap<>();

        tmpMap.clear();
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_GRAND_CHEROKEE, new KeyCanData(KeyCanDataType.REGULAR, "CLIMATIC_PANEL.Radio_btn1"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DJ_D2, new KeyCanData(KeyCanDataType.REGULAR, "ICS_MSG.ICS_btn_1"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DT, new KeyCanData(KeyCanDataType.REGULAR, "ICS_MSG.ICS_btn_1"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_RU, new KeyCanData(KeyCanDataType.REGULAR, "ICS_MSG.ICS_btn_1"));
        sKeyNameToKeyCanData.put(EKey.BROWSE_ENTER, new TreeMap<>(tmpMap));

        tmpMap.clear();
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_GRAND_CHEROKEE, new KeyCanData(KeyCanDataType.REGULAR, "CLIMATIC_PANEL.Radio_btn0"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DJ_D2, new KeyCanData(KeyCanDataType.REGULAR, "ICS_MSG.ICS_btn_46"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DT, new KeyCanData(KeyCanDataType.REGULAR, "ICS_MSG.ICS_btn_46"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_RU, new KeyCanData(KeyCanDataType.REGULAR, "ICS_MSG.ICS_btn_46"));
        sKeyNameToKeyCanData.put(EKey.POWER, new TreeMap<>(tmpMap));

        tmpMap.clear();
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_GRAND_CHEROKEE, new KeyCanData(KeyCanDataType.REGULAR, "CLIMATIC_PANEL.Radio_btn4"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DJ_D2, new KeyCanData(KeyCanDataType.REGULAR, "ICS_MSG.ICS_btn_0"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DJ_D2, new KeyCanData(KeyCanDataType.REGULAR, "ICS_MSG.ICS_btn_0"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DT, new KeyCanData(KeyCanDataType.REGULAR, "ICS_MSG.ICS_btn_0"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_RU, new KeyCanData(KeyCanDataType.REGULAR, "ICS_MSG.ICS_btn_0"));
        sKeyNameToKeyCanData.put(EKey.MUTE, new TreeMap<>(tmpMap));

        tmpMap.clear();
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_GRAND_CHEROKEE, new KeyCanData(KeyCanDataType.REGULAR, "CLIMATIC_PANEL.Radio_btn2"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DJ_D2, new KeyCanData(KeyCanDataType.REGULAR, "ICS_MSG.ICS_btn_5"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DT, new KeyCanData(KeyCanDataType.REGULAR, "ICS_MSG.ICS_btn_5"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_RU, new KeyCanData(KeyCanDataType.REGULAR, "ICS_MSG.ICS_btn_5"));
        sKeyNameToKeyCanData.put(EKey.SCREEN_OFF, new TreeMap<>(tmpMap));

        tmpMap.clear();
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_GRAND_CHEROKEE, new KeyCanData(KeyCanDataType.NOT_SUPPORTED, CAN_DATA_NOT_SUPPORTED));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DJ_D2, new KeyCanData(KeyCanDataType.NOT_SUPPORTED, CAN_DATA_NOT_SUPPORTED));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DT, new KeyCanData(KeyCanDataType.NOT_SUPPORTED, CAN_DATA_NOT_SUPPORTED));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_RU, new KeyCanData(KeyCanDataType.NOT_SUPPORTED, CAN_DATA_NOT_SUPPORTED));
        sKeyNameToKeyCanData.put(EKey.BACK, new TreeMap<>(tmpMap));

        tmpMap.clear();
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_GRAND_CHEROKEE, new KeyCanData(KeyCanDataType.REGULAR, "BCM_FD_14.Command_01Sts"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DJ_D2, new KeyCanData(KeyCanDataType.REGULAR, "SWS_8.Command_01"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DT, new KeyCanData(KeyCanDataType.REGULAR, "SWS_8.Command_01"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_RU, new KeyCanData(KeyCanDataType.REGULAR, "SWS_8.Command_01"));
        sKeyNameToKeyCanData.put(EKey.STEERING_WHEEL_VOLUME_UP, new TreeMap<>(tmpMap));

        tmpMap.clear();
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_GRAND_CHEROKEE, new KeyCanData(KeyCanDataType.REGULAR, "BCM_FD_14.Command_02Sts"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DJ_D2, new KeyCanData(KeyCanDataType.REGULAR, "SWS_8.Command_02"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DT, new KeyCanData(KeyCanDataType.REGULAR, "SWS_8.Command_02"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_RU, new KeyCanData(KeyCanDataType.REGULAR, "SWS_8.Command_02"));
        sKeyNameToKeyCanData.put(EKey.STEERING_WHEEL_VOLUME_DOWN, new TreeMap<>(tmpMap));

        tmpMap.clear();
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_GRAND_CHEROKEE, new KeyCanData(KeyCanDataType.REGULAR, "BCM_FD_14.Command_03Sts"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DJ_D2, new KeyCanData(KeyCanDataType.ECE_RESOLUTION_NEEDED, "SWS_8.Command_03", CAN_DATA_NOT_SUPPORTED));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DT, new KeyCanData(KeyCanDataType.ECE_RESOLUTION_NEEDED, "SWS_8.Command_03", CAN_DATA_NOT_SUPPORTED));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_RU, new KeyCanData(KeyCanDataType.ECE_RESOLUTION_NEEDED, "SWS_8.Command_03", CAN_DATA_NOT_SUPPORTED));
        sKeyNameToKeyCanData.put(EKey.STEERING_WHEEL_MUTE, new TreeMap<>(tmpMap));

        tmpMap.clear();
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_GRAND_CHEROKEE, new KeyCanData(KeyCanDataType.REGULAR, "BCM_FD_14.Command_04Sts"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DJ_D2, new KeyCanData(KeyCanDataType.REGULAR, "SWS_8.Command_04"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DT, new KeyCanData(KeyCanDataType.REGULAR, "SWS_8.Command_04"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_RU, new KeyCanData(KeyCanDataType.REGULAR, "SWS_8.Command_04"));
        sKeyNameToKeyCanData.put(EKey.SEEK_UP, new TreeMap<>(tmpMap));

        tmpMap.clear();
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_GRAND_CHEROKEE, new KeyCanData(KeyCanDataType.REGULAR, "BCM_FD_14.Command_05Sts"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DJ_D2, new KeyCanData(KeyCanDataType.REGULAR, "SWS_8.Command_05"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DT, new KeyCanData(KeyCanDataType.REGULAR, "SWS_8.Command_05"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_RU, new KeyCanData(KeyCanDataType.REGULAR, "SWS_8.Command_05"));
        sKeyNameToKeyCanData.put(EKey.SEEK_DOWN, new TreeMap<>(tmpMap));

        tmpMap.clear();
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_GRAND_CHEROKEE, new KeyCanData(KeyCanDataType.REGULAR, "BCM_FD_14.Command_07Sts"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DJ_D2, new KeyCanData(KeyCanDataType.REGULAR, "SWS_8.Command_07"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DT, new KeyCanData(KeyCanDataType.REGULAR, "SWS_8.Command_07"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_RU, new KeyCanData(KeyCanDataType.REGULAR, "SWS_8.Command_07"));
        sKeyNameToKeyCanData.put(EKey.PHONE_ANSWER, new TreeMap<>(tmpMap));

        tmpMap.clear();
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_GRAND_CHEROKEE, new KeyCanData(KeyCanDataType.REGULAR, "BCM_FD_14.Command_08Sts"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DJ_D2, new KeyCanData(KeyCanDataType.REGULAR, "SWS_8.Command_08"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DT, new KeyCanData(KeyCanDataType.REGULAR, "SWS_8.Command_08"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_RU, new KeyCanData(KeyCanDataType.REGULAR, "SWS_8.Command_08"));
        sKeyNameToKeyCanData.put(EKey.PHONE_HANGUP, new TreeMap<>(tmpMap));

        tmpMap.clear();
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_GRAND_CHEROKEE, new KeyCanData(KeyCanDataType.REGULAR, "BCM_FD_14.Command_09Sts"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DJ_D2, new KeyCanData(KeyCanDataType.ECE_RESOLUTION_NEEDED, "SWS_8.Command_09", "SWS_8.Command_03"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DT, new KeyCanData(KeyCanDataType.ECE_RESOLUTION_NEEDED, "SWS_8.Command_09", "SWS_8.Command_03"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_RU, new KeyCanData(KeyCanDataType.ECE_RESOLUTION_NEEDED, "SWS_8.Command_09", "SWS_8.Command_03"));
        sKeyNameToKeyCanData.put(EKey.MODE_ADVANCE, new TreeMap<>(tmpMap));

        tmpMap.clear();
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_GRAND_CHEROKEE, new KeyCanData(KeyCanDataType.NOT_SUPPORTED, CAN_DATA_NOT_SUPPORTED));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DJ_D2, new KeyCanData(KeyCanDataType.REGULAR, "SWS_8.Command_10"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DT, new KeyCanData(KeyCanDataType.REGULAR, "SWS_8.Command_10"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_RU, new KeyCanData(KeyCanDataType.REGULAR, "SWS_8.Command_10"));
        sKeyNameToKeyCanData.put(EKey.VOICE_RECOGNITION, new TreeMap<>(tmpMap));

        tmpMap.clear();
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_GRAND_CHEROKEE, new KeyCanData(KeyCanDataType.REGULAR, "BCM_FD_14.Command_06Sts"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DJ_D2, new KeyCanData(KeyCanDataType.ECE_RESOLUTION_NEEDED, CAN_DATA_NOT_SUPPORTED, "SWS_8.Command_09"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DT, new KeyCanData(KeyCanDataType.ECE_RESOLUTION_NEEDED, CAN_DATA_NOT_SUPPORTED, "SWS_8.Command_09"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_RU, new KeyCanData(KeyCanDataType.ECE_RESOLUTION_NEEDED, CAN_DATA_NOT_SUPPORTED, "SWS_8.Command_09"));
        sKeyNameToKeyCanData.put(EKey.PRESET, new TreeMap<>(tmpMap));

        tmpMap.clear();
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_GRAND_CHEROKEE, new KeyCanData(KeyCanDataType.REGULAR, "BCM_FD_14.Command_14Sts"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DJ_D2, new KeyCanData(KeyCanDataType.NOT_SUPPORTED, CAN_DATA_NOT_SUPPORTED));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DT, new KeyCanData(KeyCanDataType.NOT_SUPPORTED, CAN_DATA_NOT_SUPPORTED));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_RU, new KeyCanData(KeyCanDataType.NOT_SUPPORTED, CAN_DATA_NOT_SUPPORTED));
        sKeyNameToKeyCanData.put(EKey.UP, new TreeMap<>(tmpMap));

        tmpMap.clear();
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_GRAND_CHEROKEE, new KeyCanData(KeyCanDataType.REGULAR, "BCM_FD_14.Command_13Sts"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DJ_D2, new KeyCanData(KeyCanDataType.NOT_SUPPORTED, CAN_DATA_NOT_SUPPORTED));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DT, new KeyCanData(KeyCanDataType.NOT_SUPPORTED, CAN_DATA_NOT_SUPPORTED));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_RU, new KeyCanData(KeyCanDataType.NOT_SUPPORTED, CAN_DATA_NOT_SUPPORTED));
        sKeyNameToKeyCanData.put(EKey.RIGHT, new TreeMap<>(tmpMap));

        tmpMap.clear();
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_GRAND_CHEROKEE, new KeyCanData(KeyCanDataType.REGULAR, "BCM_FD_14.Command_12Sts"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DJ_D2, new KeyCanData(KeyCanDataType.NOT_SUPPORTED, CAN_DATA_NOT_SUPPORTED));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DT, new KeyCanData(KeyCanDataType.NOT_SUPPORTED, CAN_DATA_NOT_SUPPORTED));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_RU, new KeyCanData(KeyCanDataType.NOT_SUPPORTED, CAN_DATA_NOT_SUPPORTED));
        sKeyNameToKeyCanData.put(EKey.DOWN, new TreeMap<>(tmpMap));

        tmpMap.clear();
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_GRAND_CHEROKEE, new KeyCanData(KeyCanDataType.REGULAR, "BCM_FD_14.Command_11Sts"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DJ_D2, new KeyCanData(KeyCanDataType.NOT_SUPPORTED, CAN_DATA_NOT_SUPPORTED));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DT, new KeyCanData(KeyCanDataType.NOT_SUPPORTED, CAN_DATA_NOT_SUPPORTED));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_RU, new KeyCanData(KeyCanDataType.NOT_SUPPORTED, CAN_DATA_NOT_SUPPORTED));
        sKeyNameToKeyCanData.put(EKey.LEFT, new TreeMap<>(tmpMap));

        tmpMap.clear();
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_GRAND_CHEROKEE, new KeyCanData(KeyCanDataType.REGULAR, "BCM_FD_14.Command_15Sts"));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DJ_D2, new KeyCanData(KeyCanDataType.NOT_SUPPORTED, CAN_DATA_NOT_SUPPORTED));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DT, new KeyCanData(KeyCanDataType.NOT_SUPPORTED, CAN_DATA_NOT_SUPPORTED));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_RU, new KeyCanData(KeyCanDataType.NOT_SUPPORTED, CAN_DATA_NOT_SUPPORTED));
        sKeyNameToKeyCanData.put(EKey.OK, new TreeMap<>(tmpMap));

        tmpMap.clear();
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_GRAND_CHEROKEE, new KeyCanData(KeyCanDataType.NOT_SUPPORTED, CAN_DATA_NOT_SUPPORTED));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DJ_D2, new KeyCanData(KeyCanDataType.NOT_SUPPORTED, CAN_DATA_NOT_SUPPORTED));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_DT, new KeyCanData(KeyCanDataType.NOT_SUPPORTED, CAN_DATA_NOT_SUPPORTED));
        tmpMap.put(VC_VALUE_VEHICLE_MODEL_RU, new KeyCanData(KeyCanDataType.NOT_SUPPORTED, CAN_DATA_NOT_SUPPORTED));
        sKeyNameToKeyCanData.put(EKey.PHONE, new TreeMap<>(tmpMap));
    }
}
