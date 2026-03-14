/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.wifimanager;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.WIRELESS_LOCAL_HOTSPOT_SWITCHER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WirelessLocalHotspotSwitcherEnum.ON_FAILED;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WirelessLocalHotspotSwitcherEnum.ON_STARTED;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WirelessLocalHotspotSwitcherEnum.ON_STOPPED;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WirelessLocalHotspotSwitcherEnum.RESET_WIFI_PASSWORD_FOR_PROJECTION_INTERNAL;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WirelessLocalHotspotSwitcherEnum.SETUP_WIFI_AP_INTERNAL;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WirelessLocalHotspotSwitcherEnum.START;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WirelessLocalHotspotSwitcherEnum.STOP;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.LocalHotspotSwitcherState.DISABLED;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.LocalHotspotSwitcherState.DISABLING;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.LocalHotspotSwitcherState.ENABLED;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.LocalHotspotSwitcherState.ENABLING;

import android.content.Intent;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.cms.CmsUtils;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.ICallbackManager;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.service.EventListener;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import java.util.ArrayList;
import java.util.List;

public class WirelessLocalHotspotSwitcher implements EventListener {

    private static final LogdogCMS mLogdog = new LogdogCMSImpl(WIRELESS_LOCAL_HOTSPOT_SWITCHER);
    private final ICmsContext mContext;
    private LocalHotspotSwitcherState mState = DISABLED;
    private final Object mStateLock = new Object();
    private final List<Runnable> mStartListeners = new ArrayList<>();
    private final List<Runnable> mStopListeners = new ArrayList<>();
    private WifiConfiguration mLastWifiConfiguration;

    public WirelessLocalHotspotSwitcher(@NonNull ICmsContext context) {
        mContext = context;
    }

    public boolean start(@NonNull WifiConfiguration config) {
        mLogdog.i(START, "(state: " + mState + ", conf: " + config + ")");
        boolean result = false;
        synchronized (mStateLock) {
            if (mState == DISABLED) {
                mState = ENABLING;
                WifiManager wifiManager = mContext.getAndroidService(WifiManager.class);
                if (wifiManager != null) {
                    IWifiManager cmsWifiManager = mContext.getLocalService(IWifiManager.class);
                    wifiManager.setWifiApConfiguration(config);
                    cmsWifiManager.setVendorElements();
                    cmsWifiManager.waitWlanDrvStateStarted();
                    result = wifiManager.startSoftAp(config);
                } else {
                    mLogdog.w(START, "WifiManager is null!");
                }
                if (result) {
                    mLastWifiConfiguration = config;
                } else {
                    mState = DISABLED;
                }
                mLogdog.i(START, "finished: " + mState);
            } else if (mState == DISABLING) {
                mLogdog.i(START, "nothing to do");
                mStopListeners.add(() -> start(config));
            } else {
                result = true;
            }
        }

        return result;
    }

    public boolean stop() {
        mLogdog.i(STOP, "(state: " + mState + ")");
        boolean result = false;
        synchronized (mStateLock) {
            if (mState == ENABLED) {
                mState = DISABLING;
                WifiManager wifiManager = mContext.getAndroidService(WifiManager.class);
                if (wifiManager != null) {

                    IWifiManager cmsWifiManager = mContext.getLocalService(IWifiManager.class);
                    result = wifiManager.stopSoftAp();
                    cmsWifiManager.clearVendorElements();
                } else {
                    mLogdog.w(START, "WifiManager is null!");
                }
                if (!result) {
                    mState = DISABLED;
                }
                mLogdog.i(STOP, "finished: " + mState);
            } else if (mState == ENABLING) {
                mLogdog.i(STOP, "postponed, s=" + mState);
                mStartListeners.add(this::stop);
            } else {
                mLogdog.i(STOP, "nothing to do");
                result = true;
            }
        }

        return result;
    }

    @NonNull
    public LocalHotspotSwitcherState getState() {
        return mState;
    }

    @Override
    public void onEvent(@NonNull Intent intent) {
        String action = intent.getAction();
        if (WifiManager.WIFI_AP_STATE_CHANGED_ACTION.equals(action)) {
            int apState = intent.getIntExtra(WifiManager.EXTRA_WIFI_AP_STATE, -1);
            if (apState == WifiManager.WIFI_AP_STATE_DISABLED) {
                onStopped();
            }
            if (apState == WifiManager.WIFI_AP_STATE_ENABLED) {
                onStarted();
            }
            if (apState == WifiManager.WIFI_AP_STATE_FAILED) {
                onFailed();
            }
        }
    }

    public void setupWifiApInternal(int band, @NonNull String cap) {
        mLogdog.m(SETUP_WIFI_AP_INTERNAL, band, cap);

        synchronized (mStateLock) {
            WifiConfiguration base = mContext.getLocalService(IWifiManager.class).getWifiApConfig();
            WifiConfiguration config = CmsUtils.getWifiConfiguration(mContext, base, band, cap);
            boolean apEnabled = mState == ENABLED;
            if (CmsUtils.wrongWifiApConfig(config, base)) {
                mLogdog.i(SETUP_WIFI_AP_INTERNAL, "softAp has wrong config. SSID: " + base.SSID);
                if (apEnabled) {
                    mLogdog.i(SETUP_WIFI_AP_INTERNAL, "softAp will be cycled. SSID: " + base.SSID);
                    stop();
                    mStopListeners.add(() -> start(config));
                } else {
                    mLogdog.i(
                            SETUP_WIFI_AP_INTERNAL,
                            "softAp is set new config. SSID: " + config.SSID);
                    start(config);
                }
            } else {
                if (apEnabled) {
                    mLogdog.i(
                            SETUP_WIFI_AP_INTERNAL,
                            "softAp is already started. SSID: " + base.SSID);
                    mContext.getLocalService(ICallbackManager.class)
                            .notifyWifiApInfo(base, WifiManager.WIFI_AP_STATE_ENABLED);
                } else {
                    mLogdog.i(SETUP_WIFI_AP_INTERNAL, "softAp is starting. SSID: " + base.SSID);
                    start(config);
                }
            }
        }
    }

    public void resetWifiPasswordForProjectionInternal(
            @Nullable IConnectionManagementServiceCallback cb) {
        mLogdog.m(RESET_WIFI_PASSWORD_FOR_PROJECTION_INTERNAL, cb);

        synchronized (mStateLock) {
            String key = CmsUtils.generateWifiApPassword();
            mContext.getSharedPreferences()
                    .edit()
                    .putString(CmsUtils.WIFI_PRESHARED_KEY, key)
                    .apply();

            if (mState == ENABLED) {
                mStopListeners.add(
                        () -> {
                            if (mLastWifiConfiguration != null) {
                                mLastWifiConfiguration.preSharedKey = key;
                                start(mLastWifiConfiguration);
                            }
                            CmsUtils.safeOnFinish(cb, Constants.SUCCESS_STATUS);
                        });
                stop();
            } else {
                CmsUtils.safeOnFinish(cb, Constants.SUCCESS_STATUS);
            }
        }
    }

    private void onStarted() {
        synchronized (mStateLock) {
            mState = ENABLED;

            mStartListeners.forEach(Runnable::run);
            mStartListeners.clear();
        }

        mLogdog.i(ON_STARTED, "start[st: " + mState + "]");
    }

    private void onStopped() {
        synchronized (mStateLock) {
            mState = DISABLED;

            mStopListeners.forEach(Runnable::run);
            mStopListeners.clear();
        }

        mLogdog.i(ON_STOPPED, "stop[st: " + mState + "]");
    }

    private void onFailed() {
        synchronized (mStateLock) {
            mState = DISABLED;

            mStartListeners.clear();
            mStopListeners.clear();
        }

        mLogdog.i(ON_FAILED, "failed[st: " + mState + "]");
    }

    public void onAppStart() {
        // on APP start Wi-Fi AP shall be stopped.
        onStopped();
    }
}
