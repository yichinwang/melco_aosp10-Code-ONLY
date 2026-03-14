/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.wifimanager;

import static com.mitsubishielectric.ahu.efw.cms.ConnectionManagementServiceImpl.OFF_MODE_SAVED_BAND;
import static com.mitsubishielectric.ahu.efw.cms.ConnectionManagementServiceImpl.OFF_MODE_SAVED_CAP;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.SWITCH_ACTION;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.SwitchActionEnum.CREATE2;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.SwitchActionEnum.ENABLE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.SwitchActionEnum.SWITCH_ACTION2;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.FAILURE_STATUS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.SUCCESS_STATUS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WIFI_2HGZ_BAND;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WIFI_5HGZ_BAND;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.os.RemoteException;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.cms.CmsUtils;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.LocalCmsCallback;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode;

public abstract class SwitchAction {

    private final String mAction;
    private final boolean mEnable;
    private final LocalCmsCallback mDoneCb;
    private boolean mDone = false;

    private static final LogdogCMS mLogdog = new LogdogCMSImpl(SWITCH_ACTION);

    public static SwitchAction create(
            @NonNull ICmsContext ctx,
            @NonNull WirelessMode mode,
            boolean enable,
            @Nullable IConnectionManagementServiceCallback cb) {

        SwitchAction result = null;
        if (mode == WirelessMode.MODE_WIFI_AP) {
            result = new SwitchWifiApAction(ctx, cb, enable);
        } else if (mode == WirelessMode.MODE_WIFI_STA) {
            result = new SwitchWifiStaAction(cb, enable);
        } else {
            mLogdog.i(CREATE2, "Unknown mode: " + mode);
        }
        return result;
    }

    @SuppressWarnings("squid:S1166")
    private SwitchAction(
            @NonNull String act,
            boolean enable,
            @Nullable IConnectionManagementServiceCallback cb) {
        mAction = act;
        mEnable = enable;
        mDoneCb =
                status -> {
                    if (cb != null) {
                        try {
                            mDone = true;
                            cb.onFinish(status);
                        } catch (RemoteException e) {
                            mLogdog.w(SWITCH_ACTION2, "remote host has died: " + e);
                        }
                    }
                    mDone = true;
                };
    }

    public final boolean doSwitch(@NonNull WifiManager manager) {
        if (mEnable) {
            if (isEnabled(manager)) {
                mDoneCb.onFinish(getMode().getEnabled());
            } else {
                if (!enable(manager)) {
                    mDoneCb.onFinish(getMode().getFailed());
                }
            }
        } else {
            if (isDisabled(manager)) {
                mDoneCb.onFinish(getMode().getDisabled());
            } else {
                if (!disable(manager)) {
                    mDoneCb.onFinish(getMode().getFailed());
                }
            }
        }
        return mDone;
    }

    public final boolean onSwitchResponse(@NonNull Intent i) {
        if (mAction.equals(i.getAction())) {
            if (isFailed(i)) {
                mDoneCb.onFinish(getMode().getFailed());
            } else {
                if (mEnable) {
                    if (isEnabled(i)) {
                        mDoneCb.onFinish(getMode().getEnabled());
                    }
                } else {
                    if (isDisabled(i)) {
                        mDoneCb.onFinish(getMode().getDisabled());
                    }
                }
            }
        }
        return mDone;
    }

    @NonNull
    public abstract WirelessMode getMode();

    protected abstract boolean isEnabled(@NonNull WifiManager manager);

    protected abstract boolean isDisabled(@NonNull WifiManager manager);

    protected abstract boolean isEnabled(@NonNull Intent intent);

    protected abstract boolean isDisabled(@NonNull Intent i);

    protected abstract boolean isFailed(@NonNull Intent intent);

    protected abstract boolean enable(@NonNull WifiManager manager);

    protected abstract boolean disable(@NonNull WifiManager manager);

    @NonNull
    public String getSwitchAction() {
        return mAction;
    }

    private static class SwitchWifiApAction extends SwitchAction {

        private final ICmsContext mContext;

        private SwitchWifiApAction(
                @NonNull ICmsContext ctx,
                @Nullable IConnectionManagementServiceCallback cb,
                boolean enable) {
            super(WifiManager.WIFI_AP_STATE_CHANGED_ACTION, enable, cb);
            mContext = ctx;
        }

        @NonNull
        @Override
        public WirelessMode getMode() {
            return WirelessMode.MODE_WIFI_AP;
        }

        @Override
        protected boolean isEnabled(@NonNull WifiManager manager) {
            return mContext.getLocalService(IWifiManager.class).getState()
                    == LocalHotspotSwitcherState.ENABLED;
        }

        @Override
        protected boolean isDisabled(@NonNull WifiManager manager) {
            return mContext.getLocalService(IWifiManager.class).getState()
                    == LocalHotspotSwitcherState.DISABLED;
        }

        @Override
        protected boolean isEnabled(@NonNull Intent intent) {
            return getState(intent) == WifiManager.WIFI_AP_STATE_ENABLED;
        }

        @Override
        protected boolean isDisabled(@NonNull Intent intent) {
            return getState(intent) == WifiManager.WIFI_AP_STATE_DISABLED;
        }

        @Override
        protected boolean isFailed(@NonNull Intent intent) {
            return getState(intent) == WifiManager.WIFI_AP_STATE_FAILED;
        }

        @Override
        protected boolean enable(@NonNull WifiManager manager) {
            boolean result = false;

            ICmsContext.ICmsProperties prop = mContext.getProperties();
            String storedApConfig = prop.getProperty(WifiManagerImpl.USE_CUSTOM_AP_CONFIG_KEY);
            String storedApBand = prop.getProperty(OFF_MODE_SAVED_BAND);
            IConnectionManagementService cms =
                    mContext.getLocalService(IConnectionManagementService.class);
            if (storedApBand != null) {
                String cap = prop.getProperty(OFF_MODE_SAVED_CAP);
                prop.setProperty(OFF_MODE_SAVED_BAND, null);
                prop.setProperty(OFF_MODE_SAVED_CAP, null);

                mLogdog.i(
                        ENABLE,
                        "setupWifiAp by saved prop, band: " + storedApBand + " cap: " + cap);
                result = setupWifiAp(cms, cap, Integer.parseInt(storedApBand));
            } else if (storedApConfig != null) {
                mLogdog.i(ENABLE, "setupWifiAp by storedApConfig: " + storedApConfig);
                prop.setProperty(WifiManagerImpl.USE_CUSTOM_AP_CONFIG_KEY, null);
                WifiConfiguration wifiApBackup = CmsUtils.parseConfig(storedApConfig);
                mLogdog.i(ENABLE, "wifiApBackup: " + wifiApBackup);
                if (wifiApBackup != null) {
                    result =
                            mContext.getLocalService(IWifiManager.class)
                                    .startWirelessLocalHotspot(wifiApBackup);
                }
            } else {
                SharedPreferences prefs = mContext.getSharedPreferences();
                String lastPrjCap = prefs.getString(CmsUtils.LAST_AP_CAP_PREF, CAP_WIFI_CARPLAY);

                result = setupWifiAp(cms, lastPrjCap, WIFI_5HGZ_BAND);
                if (!result) {
                    result = setupWifiAp(cms, lastPrjCap, WIFI_2HGZ_BAND);
                }
            }
            return result;
        }

        @Override
        protected boolean disable(@NonNull WifiManager manager) {
            return mContext.getLocalService(IWifiManager.class).stopWirelessLocalHotspot();
        }

        private int getState(@NonNull Intent intent) {
            return intent.getIntExtra(
                    WifiManager.EXTRA_WIFI_AP_STATE, WifiManager.WIFI_AP_STATE_FAILED);
        }

        // Warnings cannot be logged from static private class
        @SuppressWarnings("squid:S1166")
        private boolean setupWifiAp(
                @NonNull IConnectionManagementService cms, @Nullable String cap, int band) {
            int setupApResult;

            try {
                setupApResult = cms.setupWifiApWithMode(band, cap);
            } catch (RemoteException e) {
                // impossible
                setupApResult = FAILURE_STATUS;
            }
            return SUCCESS_STATUS == setupApResult;
        }
    }

    private static class SwitchWifiStaAction extends SwitchAction {

        private SwitchWifiStaAction(
                @Nullable IConnectionManagementServiceCallback cb, boolean enable) {
            super(WifiManager.WIFI_STATE_CHANGED_ACTION, enable, cb);
        }

        @NonNull
        @Override
        public WirelessMode getMode() {
            return WirelessMode.MODE_WIFI_STA;
        }

        @Override
        protected boolean isEnabled(@NonNull WifiManager manager) {
            return manager.getWifiState() == WifiManager.WIFI_STATE_ENABLED;
        }

        @Override
        protected boolean isDisabled(@NonNull WifiManager manager) {
            return manager.getWifiState() == WifiManager.WIFI_STATE_DISABLED;
        }

        @Override
        protected boolean isEnabled(@NonNull Intent intent) {
            return getState(intent) == WifiManager.WIFI_STATE_ENABLED;
        }

        @Override
        protected boolean isDisabled(@NonNull Intent intent) {
            return getState(intent) == WifiManager.WIFI_STATE_DISABLED;
        }

        @Override
        protected boolean isFailed(@NonNull Intent intent) {
            return getState(intent) == WifiManager.WIFI_STATE_UNKNOWN;
        }

        @Override
        protected boolean enable(@NonNull WifiManager manager) {
            return manager.setWifiEnabled(true);
        }

        @Override
        protected boolean disable(@NonNull WifiManager manager) {
            return manager.setWifiEnabled(false);
        }

        private int getState(@NonNull Intent intent) {
            return intent.getIntExtra(WifiManager.EXTRA_WIFI_STATE, WifiManager.WIFI_STATE_UNKNOWN);
        }
    }
}
