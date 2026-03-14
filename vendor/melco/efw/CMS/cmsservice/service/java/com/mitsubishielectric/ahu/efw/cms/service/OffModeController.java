/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.service;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.OFF_MODE_CONTROLLER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.OffModeControllerEnum.CLEAN_UP_ON_COLD_BOOT;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.OffModeControllerEnum.FORCE_WIRELESS_DISABLE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.OffModeControllerEnum.FORCE_WIRELESS_ENABLE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.OffModeControllerEnum.GET_OFF_MODE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.OffModeControllerEnum.REQUEST_SWITCH_WIFI;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.OffModeControllerEnum.SETUP_WIFI_AP;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.OffModeControllerEnum.STOP_WIFI_AP;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.OffModeControllerEnum.SWITCH_WIFI_MODE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.OffModeControllerEnum.TURN_OFF_BLUETOOTH;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.OffModeControllerEnum.TURN_OFF_WIRELESS;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.OffModeControllerEnum.TURN_ON_WIRELESS;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.OffModeControllerEnum.UPDATE_PROP;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.OffModeControllerEnum.UPDATE_UNDEFINED_ADAPTER_STATES;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_STATE_ERROR;
import static com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode;
import static com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode.MODE_BT_ALL;
import static com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode.MODE_WIFI_AP;
import static com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode.MODE_WIFI_STA;

import android.content.SharedPreferences;
import android.support.annotation.NonNull;
import android.text.TextUtils;
import android.util.SparseArray;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.LocalCmsCallback;
import com.mitsubishielectric.ahu.efw.cms.btmanager.IBtManager;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.IWifiManager;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo;
import com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public class OffModeController {

    private static final Object sOffModeLock = new Object();

    public static final String OFF_MODE_STATE_PREF = ".cms.off_mode";
    public static final String OFF_MODE_STATE_VALUE_DISABLED = "disabled";
    public static final String OFF_MODE_STATE_VALUE_ENABLED = "enabled";

    static final String OFF_MODE_ADAPTER_WIFI_AP = ".cms.off_mode.ap.state";
    static final String OFF_MODE_ADAPTER_WIFI_STA = ".cms.off_mode.sta.state";
    static final String OFF_MODE_ADAPTER_BT = ".cms.off_mode.bt.state";

    static final String OFF_MODE_ADAPTER_STATE_ENABLED = "enabled";
    static final String OFF_MODE_ADAPTER_STATE_DISABLED = "disabled";

    static final String WIRELESS_TIMEOUT_PREFERENCE_KEY = "cms.load_shed.timeout_ms";
    static final int WIRELESS_TIMEOUT_DEFAULT_VALUE = 10000;

    private static final LogdogCMS mLogdog = new LogdogCMSImpl(OFF_MODE_CONTROLLER);

    private final ICmsContext mCtx;

    public OffModeController(@NonNull ICmsContext ctx) {
        mCtx = ctx;
    }

    @NonNull
    public OffModeResult turnOnWireless() {
        mLogdog.m(TURN_ON_WIRELESS);
        synchronized (sOffModeLock) {
            mCtx.getSharedPreferences()
                    .edit()
                    .putString(OFF_MODE_ADAPTER_WIFI_AP, OFF_MODE_ADAPTER_STATE_ENABLED)
                    .putString(OFF_MODE_ADAPTER_BT, OFF_MODE_ADAPTER_STATE_ENABLED)
                    .apply();
            mLogdog.i(
                    TURN_ON_WIRELESS,
                    OFF_MODE_ADAPTER_WIFI_AP
                            + "="
                            + OFF_MODE_ADAPTER_STATE_ENABLED
                            + ";"
                            + OFF_MODE_ADAPTER_BT
                            + "="
                            + OFF_MODE_ADAPTER_STATE_ENABLED);
        }
        OffModeResult result = getOffMode();
        mLogdog.i(TURN_ON_WIRELESS, result);
        return result;
    }

    @NonNull
    public OffModeResult turnOffWireless() {
        mLogdog.m(TURN_OFF_WIRELESS);
        synchronized (sOffModeLock) {
            mCtx.getSharedPreferences()
                    .edit()
                    .putString(OFF_MODE_ADAPTER_WIFI_STA, OFF_MODE_ADAPTER_STATE_DISABLED)
                    .putString(OFF_MODE_ADAPTER_BT, OFF_MODE_ADAPTER_STATE_DISABLED)
                    .apply();
            mLogdog.i(
                    TURN_OFF_WIRELESS,
                    OFF_MODE_ADAPTER_WIFI_STA
                            + "="
                            + OFF_MODE_ADAPTER_STATE_DISABLED
                            + ";"
                            + OFF_MODE_ADAPTER_BT
                            + "="
                            + OFF_MODE_ADAPTER_STATE_DISABLED);
        }
        OffModeResult result = getOffMode();
        mLogdog.i(TURN_OFF_WIRELESS, result);
        return result;
    }

    @NonNull
    public OffModeResult turnOffBluetooth() {
        mLogdog.m(TURN_OFF_BLUETOOTH);
        synchronized (sOffModeLock) {
            mCtx.getSharedPreferences()
                    .edit()
                    .putString(OFF_MODE_ADAPTER_BT, OFF_MODE_ADAPTER_STATE_DISABLED)
                    .apply();
        }
        OffModeResult result = getOffMode();
        mLogdog.i(TURN_OFF_BLUETOOTH, result);
        return result;
    }

    @NonNull
    public OffModeResult stopWifiAp() {
        mLogdog.m(STOP_WIFI_AP);
        synchronized (sOffModeLock) {
            mCtx.getSharedPreferences()
                    .edit()
                    .putString(OFF_MODE_ADAPTER_WIFI_AP, OFF_MODE_ADAPTER_STATE_DISABLED)
                    .apply();
            mLogdog.i(
                    STOP_WIFI_AP, OFF_MODE_ADAPTER_WIFI_AP + "=" + OFF_MODE_ADAPTER_STATE_DISABLED);
        }
        OffModeResult result = getOffMode();
        mLogdog.i(STOP_WIFI_AP, result);
        return result;
    }

    @NonNull
    public OffModeResult switchWifiMode(@NonNull WirelessModeInfo info) {
        mLogdog.m(SWITCH_WIFI_MODE, info);
        Objects.requireNonNull(info);
        synchronized (sOffModeLock) {
            int perm = info.getPermissions();
            int enable = info.getEnabled();
            int wifiEnable = enable & WirelessMode.MODE_WIFI_ALL.getMask() & perm;
            List<WirelessModeInfo.WirelessMode> modes = WirelessMode.getModes(wifiEnable);

            updateProp(OFF_MODE_ADAPTER_WIFI_STA, modes.contains(MODE_WIFI_STA));
            updateProp(OFF_MODE_ADAPTER_WIFI_AP, modes.contains(MODE_WIFI_AP));
        }

        OffModeResult result = getOffMode();
        mLogdog.i(SWITCH_WIFI_MODE, result);
        return result;
    }

    @NonNull
    public OffModeResult requestSwitchWifi(@NonNull WifiModeInfo wifiMode) {
        mLogdog.m(REQUEST_SWITCH_WIFI, wifiMode);
        Objects.requireNonNull(wifiMode);
        synchronized (sOffModeLock) {
            boolean staAction = (wifiMode.getAdaptersMask() & WifiModeInfo.FLAG_WIFI_STA) != 0;
            if (staAction) {
                boolean state = (wifiMode.getAdaptersStates() & WifiModeInfo.FLAG_WIFI_STA) != 0;
                updateProp(OFF_MODE_ADAPTER_WIFI_STA, state);
            }

            boolean apAction = (wifiMode.getAdaptersMask() & WifiModeInfo.FLAG_WIFI_AP) != 0;
            if (apAction) {
                boolean state = (wifiMode.getAdaptersStates() & WifiModeInfo.FLAG_WIFI_AP) != 0;
                updateProp(OFF_MODE_ADAPTER_WIFI_AP, state);
            }
        }
        OffModeResult result = getOffMode();
        mLogdog.i(REQUEST_SWITCH_WIFI, result);
        return result;
    }

    private void updateProp(@NonNull String prop, boolean state) {
        mLogdog.m(UPDATE_PROP, prop, state);
        mCtx.getSharedPreferences()
                .edit()
                .putString(
                        Objects.requireNonNull(prop),
                        state ? OFF_MODE_ADAPTER_STATE_ENABLED : OFF_MODE_ADAPTER_STATE_DISABLED)
                .apply();
    }

    @NonNull
    public OffModeResult setupWifiAp() {
        mLogdog.m(SETUP_WIFI_AP);
        synchronized (sOffModeLock) {
            mCtx.getSharedPreferences()
                    .edit()
                    .putString(OFF_MODE_ADAPTER_WIFI_AP, OFF_MODE_ADAPTER_STATE_ENABLED)
                    .apply();
            mLogdog.i(
                    SETUP_WIFI_AP, OFF_MODE_ADAPTER_WIFI_AP + "=" + OFF_MODE_ADAPTER_STATE_ENABLED);
        }
        OffModeResult result = getOffMode();
        mLogdog.i(SETUP_WIFI_AP, result);
        return result;
    }

    public OffModeResult cleanUpOnColdBoot() {
        mLogdog.m(CLEAN_UP_ON_COLD_BOOT);
        OffModeResult result;

        synchronized (sOffModeLock) {
            result = getOffMode();

            mCtx.getSharedPreferences()
                    .edit()
                    .putString(OFF_MODE_STATE_PREF, OFF_MODE_STATE_VALUE_DISABLED)
                    .remove(OFF_MODE_ADAPTER_WIFI_AP)
                    .remove(OFF_MODE_ADAPTER_WIFI_STA)
                    .remove(OFF_MODE_ADAPTER_BT)
                    .apply();
        }
        mLogdog.i(CLEAN_UP_ON_COLD_BOOT, result);
        return result;
    }

    public OffModeResult forceWirelessEnable() {
        mLogdog.m(FORCE_WIRELESS_ENABLE);
        boolean enabled = false;
        final LocalOffModeCallback wirelessCallback = new LocalOffModeCallback();

        synchronized (sOffModeLock) {
            SharedPreferences prefs = mCtx.getSharedPreferences();
            String offModeState =
                    prefs.getString(OFF_MODE_STATE_PREF, OFF_MODE_STATE_VALUE_DISABLED);
            if (!OFF_MODE_ADAPTER_STATE_DISABLED.equals(offModeState)) {
                prefs.edit().putString(OFF_MODE_STATE_PREF, OFF_MODE_STATE_VALUE_DISABLED).apply();

                wirelessCallback.setOffModeState(OffModeResult.OFF_MODE_DISABLED);
                enabled = true;

                List<String> staProp =
                        adapterStateToPropList(prefs.getString(OFF_MODE_ADAPTER_WIFI_STA, ""));
                List<String> apProp =
                        adapterStateToPropList(prefs.getString(OFF_MODE_ADAPTER_WIFI_AP, ""));
                List<String> btProp =
                        adapterStateToPropList(prefs.getString(OFF_MODE_ADAPTER_BT, ""));

                LocalCmsCallback cb =
                        i -> {
                            mLogdog.i(
                                    FORCE_WIRELESS_ENABLE,
                                    "forceWirelessEnable callback onFinish: " + i);
                            wirelessCallback.onFinish(i);
                        };

                mCtx.getLocalService(IWifiManager.class).updateWifiApSta(staProp, apProp, cb);
                mCtx.getLocalService(IBtManager.class).updateBtState(btProp, cb);
            } else {
                mLogdog.i(FORCE_WIRELESS_ENABLE, "offModeState is already DISABLED ");
            }
        }

        if (enabled) {
            int timeout =
                    mCtx.getSharedPreferences()
                            .getInt(
                                    WIRELESS_TIMEOUT_PREFERENCE_KEY,
                                    WIRELESS_TIMEOUT_DEFAULT_VALUE);
            wirelessCallback.waitResult(timeout);
        }
        OffModeResult result = wirelessCallback.getOffModeResult();
        mLogdog.i(FORCE_WIRELESS_ENABLE, result);
        return result;
    }

    public OffModeResult forceWirelessDisable() {
        mLogdog.m(FORCE_WIRELESS_DISABLE);
        updateUndefinedAdapterStates();
        final LocalOffModeCallback wirelessCallback = new LocalOffModeCallback();
        boolean disabled = false;

        synchronized (sOffModeLock) {
            SharedPreferences prefs = mCtx.getSharedPreferences();
            String offModeState =
                    prefs.getString(OFF_MODE_STATE_PREF, OFF_MODE_STATE_VALUE_DISABLED);
            if (!OFF_MODE_ADAPTER_STATE_ENABLED.equals(offModeState)) {
                mCtx.getSharedPreferences()
                        .edit()
                        .putString(OFF_MODE_STATE_PREF, OFF_MODE_STATE_VALUE_ENABLED)
                        .apply();
                wirelessCallback.setOffModeState(OffModeResult.OFF_MODE_ENABLED);
                disabled = true;

                List<String> propList =
                        Arrays.asList(
                                WirelessModeConfig.DENIED_VALUE, WirelessModeConfig.DISABLED_VALUE);

                LocalCmsCallback cb =
                        i -> {
                            mLogdog.i(
                                    FORCE_WIRELESS_DISABLE,
                                    "forceWirelessEnable callback onFinish: " + i);
                            wirelessCallback.onFinish(i);
                        };

                mCtx.getLocalService(IWifiManager.class).updateWifiApSta(propList, propList, cb);
                mCtx.getLocalService(IBtManager.class).updateBtState(propList, cb);
            } else {
                mLogdog.i(FORCE_WIRELESS_DISABLE, "offModeState is already ENABLED ");
            }
        }

        if (disabled) {
            int timeout =
                    mCtx.getSharedPreferences()
                            .getInt(
                                    WIRELESS_TIMEOUT_PREFERENCE_KEY,
                                    WIRELESS_TIMEOUT_DEFAULT_VALUE);
            int callbackResult = wirelessCallback.waitResult(timeout);
            boolean error =
                    callbackResult == Constants.FAILURE_STATUS
                            || !containsError(wirelessCallback.getOffModeResult());
            if (error) {
                mLogdog.i(FORCE_WIRELESS_DISABLE, "wireless disable error, enabling wireless");
                forceWirelessEnable();
            }
        }

        OffModeResult result = wirelessCallback.getOffModeResult();
        mLogdog.i(FORCE_WIRELESS_DISABLE, result);
        return result;
    }

    public OffModeResult getOffMode() {
        mLogdog.m(GET_OFF_MODE);
        OffModeResult result = new OffModeResult(OffModeResult.OFF_MODE_REJECTED);
        AdapterStateSupplier adapterStates = new AdapterStateSupplier(mCtx);

        synchronized (sOffModeLock) {
            SharedPreferences prefs = mCtx.getSharedPreferences();
            int offModeState = toOffModeState(prefs.getString(OFF_MODE_STATE_PREF, ""));

            int apState = toAdapterState(prefs.getString(OFF_MODE_ADAPTER_WIFI_AP, ""));
            if (apState == OffModeResult.ADAPTER_STATE_ERROR) {
                apState = getRealAdapterState(adapterStates, OffModeResult.ADAPTER_ID_WIFI_AP);
            }

            int staState = toAdapterState(prefs.getString(OFF_MODE_ADAPTER_WIFI_STA, ""));
            if (staState == OffModeResult.ADAPTER_STATE_ERROR) {
                staState = getRealAdapterState(adapterStates, OffModeResult.ADAPTER_ID_WIFI_STA);
            }

            int btState = toAdapterState(prefs.getString(OFF_MODE_ADAPTER_BT, ""));
            if (btState == OffModeResult.ADAPTER_STATE_ERROR) {
                btState = getRealAdapterState(adapterStates, OffModeResult.ADAPTER_ID_BT);
            }

            result.setOffModeState(offModeState);
            result.setAdapterState(OffModeResult.ADAPTER_ID_WIFI_AP, apState);
            result.setAdapterState(OffModeResult.ADAPTER_ID_WIFI_STA, staState);
            result.setAdapterState(OffModeResult.ADAPTER_ID_BT, btState);
        }
        mLogdog.i(GET_OFF_MODE, result);
        return result;
    }

    private static int getRealAdapterState(AdapterStateSupplier adapterStates, int adapterId) {
        int apState;
        String state = adapterStates.get().get(adapterId);
        apState =
                OFF_MODE_ADAPTER_STATE_ENABLED.equals(state)
                        ? OffModeResult.ADAPTER_STATE_ENABLED
                        : OffModeResult.ADAPTER_STATE_DISABLED;
        return apState;
    }

    public void updateUndefinedAdapterStates() {
        AdapterStateSupplier states = new AdapterStateSupplier(mCtx);
        SharedPreferences prefs = mCtx.getSharedPreferences();
        SharedPreferences.Editor prefsEditor = prefs.edit();
        synchronized (sOffModeLock) {
            if (TextUtils.isEmpty(prefs.getString(OFF_MODE_ADAPTER_WIFI_AP, ""))) {
                String apState =
                        states.get()
                                .get(
                                        OffModeResult.ADAPTER_ID_WIFI_AP,
                                        OFF_MODE_STATE_VALUE_DISABLED);
                prefsEditor.putString(OFF_MODE_ADAPTER_WIFI_AP, apState);
                mLogdog.i(UPDATE_UNDEFINED_ADAPTER_STATES, "apState: " + apState);
            }
            if (TextUtils.isEmpty(prefs.getString(OFF_MODE_ADAPTER_WIFI_STA, ""))) {
                String staState =
                        states.get()
                                .get(
                                        OffModeResult.ADAPTER_ID_WIFI_STA,
                                        OFF_MODE_STATE_VALUE_DISABLED);
                prefsEditor.putString(OFF_MODE_ADAPTER_WIFI_STA, staState);
                mLogdog.i(UPDATE_UNDEFINED_ADAPTER_STATES, "staState: " + staState);
            }
            if (TextUtils.isEmpty(prefs.getString(OFF_MODE_ADAPTER_BT, ""))) {
                String btState =
                        states.get()
                                .get(OffModeResult.ADAPTER_ID_BT, OFF_MODE_STATE_VALUE_DISABLED);
                prefsEditor.putString(OFF_MODE_ADAPTER_BT, btState);
                mLogdog.i(UPDATE_UNDEFINED_ADAPTER_STATES, "btState: " + btState);
            }
            prefsEditor.apply();
        }
    }

    private static boolean containsError(@NonNull OffModeResult result) {
        Objects.requireNonNull(result);
        return result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_STA) != ADAPTER_STATE_ERROR
                && result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_AP) != ADAPTER_STATE_ERROR
                && result.getAdapterState(OffModeResult.ADAPTER_ID_BT) != ADAPTER_STATE_ERROR;
    }

    @NonNull
    private static SparseArray<String> getAdapterStates(@NonNull ICmsContext ctx) {
        SparseArray<String> result = new SparseArray<>();
        WirelessModeInfo wifiModeInfo = ctx.getLocalService(IWifiManager.class).getWirelessMode();
        if ((wifiModeInfo.getEnabled() & MODE_WIFI_AP.getMask()) != 0) {
            result.put(OffModeResult.ADAPTER_ID_WIFI_AP, OFF_MODE_ADAPTER_STATE_ENABLED);
        } else {
            result.put(OffModeResult.ADAPTER_ID_WIFI_AP, OFF_MODE_ADAPTER_STATE_DISABLED);
        }
        if ((wifiModeInfo.getEnabled() & MODE_WIFI_STA.getMask()) != 0) {
            result.put(OffModeResult.ADAPTER_ID_WIFI_STA, OFF_MODE_ADAPTER_STATE_ENABLED);
        } else {
            result.put(OffModeResult.ADAPTER_ID_WIFI_STA, OFF_MODE_ADAPTER_STATE_DISABLED);
        }

        WirelessModeInfo btModeInfo = ctx.getLocalService(IBtManager.class).getWirelessMode();
        if ((btModeInfo.getEnabled() & MODE_BT_ALL.getMask()) != 0) {
            result.put(OffModeResult.ADAPTER_ID_BT, OFF_MODE_ADAPTER_STATE_ENABLED);
        } else {
            result.put(OffModeResult.ADAPTER_ID_BT, OFF_MODE_ADAPTER_STATE_DISABLED);
        }
        return result;
    }

    private static int toOffModeState(String mode) {
        return OFF_MODE_STATE_VALUE_ENABLED.equals(mode)
                ? OffModeResult.OFF_MODE_ENABLED
                : OffModeResult.OFF_MODE_DISABLED;
    }

    private static int toAdapterState(String state) {
        int result;
        if (OFF_MODE_ADAPTER_STATE_ENABLED.equals(state)) {
            result = OffModeResult.ADAPTER_STATE_ENABLED;
        } else if (OFF_MODE_ADAPTER_STATE_DISABLED.equals(state)) {
            result = OffModeResult.ADAPTER_STATE_DISABLED;
        } else {
            result = OffModeResult.ADAPTER_STATE_ERROR;
        }
        return result;
    }

    private static List<String> adapterStateToPropList(@NonNull String state) {
        String adapterState;
        String sysPropState;

        if (OFF_MODE_ADAPTER_STATE_ENABLED.equals(state)) {
            adapterState = WirelessModeConfig.ENABLED_VALUE;
            sysPropState = WirelessModeConfig.ALLOWED_VALUE;
        } else {
            adapterState = WirelessModeConfig.DISABLED_VALUE;
            sysPropState = WirelessModeConfig.DENIED_VALUE;
        }

        return Arrays.asList(sysPropState, adapterState);
    }

    private static class AdapterStateSupplier implements Supplier<SparseArray<String>> {
        private SparseArray<String> mResult = null;
        private final ICmsContext mCtx;

        private AdapterStateSupplier(@NonNull ICmsContext ctx) {
            mCtx = ctx;
        }

        @Override
        public SparseArray<String> get() {
            if (mResult == null) {
                mResult = getAdapterStates(mCtx);
            }
            return mResult;
        }
    }
}
