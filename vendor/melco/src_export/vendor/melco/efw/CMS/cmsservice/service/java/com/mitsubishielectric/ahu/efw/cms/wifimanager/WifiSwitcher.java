/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.wifimanager;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.WIFI_SWITCHER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiSwitcherEnum.ON_EVENT;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiSwitcherEnum.ON_FINISH;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiSwitcherEnum.SWITCH_AP_MODE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiSwitcherEnum.SWITCH_STA_MODE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiSwitcherEnum.WAIT_WLAN_DRV_STATE_STARTED;
import static com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode.MODE_WIFI_AP;
import static com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode.MODE_WIFI_STA;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.wifi.WifiManager;
import android.os.RemoteException;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.ArrayMap;
import com.mitsubishielectric.ahu.efw.cms.CmsUtils;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.service.EventListener;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class WifiSwitcher implements EventListener {

    public static final String WLAN_DRIVER_TIMEOUT_KEY = "WLAN_DRIVER_TIMEOUT_KEY";
    public static final String RETRIEVE_WLAN_TIME_KEY = "RETRIEVE_WLAN_TIME_KEY";
    public static final String WLAN_DRIVER_PATH_KEY = "WLAN_DRIVER_PATH_KEY";
    public static final int WLAN_DRIVER_TIMEOUT_MS = 10000;
    public static final int RETRIEVE_WLAN_DRV_STATE_WAIT_MS = 200;
    public static final String WLAN_DRIVER_PATH = "/dev/wlan";
    private static final LogdogCMS mLog = new LogdogCMSImpl(WIFI_SWITCHER);

    private final ArrayMap<String, List<SwitchAction>> mExpectant = new ArrayMap<>();
    private final ICmsContext mContext;

    public WifiSwitcher(@NonNull ICmsContext context) {
        mContext = context;
    }

    public void switchApMode(boolean enable, @Nullable IConnectionManagementServiceCallback cb) {
        mLog.m(SWITCH_AP_MODE, "switch Wi-Fi AP state: " + enable);
        switchMode(enable, MODE_WIFI_AP, cb);
    }

    public void switchStaMode(boolean enable, @Nullable IConnectionManagementServiceCallback cb) {
        mLog.m(SWITCH_STA_MODE, "switch Wi-Fi STA state: " + enable);
        switchMode(enable, MODE_WIFI_STA, cb);
    }

    private void switchMode(
            boolean enable,
            @NonNull WirelessMode mode,
            @Nullable IConnectionManagementServiceCallback cb) {
        WifiManager manager = mContext.getAndroidService(WifiManager.class);
        SwitchAction act = SwitchAction.create(mContext, mode, enable, cb);

        if (manager == null) {
            onFinish(cb, mode.getFailed());
        } else {
            synchronized (mExpectant) {
                if (!act.doSwitch(manager)) {
                    mExpectant
                            .computeIfAbsent(act.getSwitchAction(), k -> new ArrayList<>())
                            .add(act);
                }
            }
        }
    }

    @Override
    public void onEvent(@NonNull Intent intent) {
        String action = intent.getAction();

        String msg = action;
        if (WifiManager.WIFI_AP_STATE_CHANGED_ACTION.equals(action)) {
            msg +=
                    "["
                            + CmsUtils.getApState(
                                    intent.getIntExtra(WifiManager.EXTRA_WIFI_AP_STATE, -1))
                            + "]";
        } else if (WifiManager.WIFI_STATE_CHANGED_ACTION.equals(action)) {
            msg +=
                    "["
                            + CmsUtils.getStaState(
                                    intent.getIntExtra(WifiManager.EXTRA_WIFI_STATE, -1))
                            + "]";
        } else {
            mLog.i(ON_EVENT, "Unknown action: " + action);
        }

        mLog.m(ON_EVENT, msg);

        synchronized (mExpectant) {
            List<SwitchAction> reTriggerAction = new ArrayList<>();
            List<SwitchAction> actions = mExpectant.put(action, null);
            if (actions == null) {
                actions = Collections.emptyList();
            }
            actions.stream().filter(a -> !a.onSwitchResponse(intent)).forEach(reTriggerAction::add);
            if (!reTriggerAction.isEmpty()) {
                mExpectant.put(action, reTriggerAction);
            }
        }
    }

    public void waitWlanDrvStateStarted() {
        SharedPreferences prefs = mContext.getSharedPreferences();
        int timeout = prefs.getInt(WLAN_DRIVER_TIMEOUT_KEY, WLAN_DRIVER_TIMEOUT_MS);
        int waitTime = prefs.getInt(RETRIEVE_WLAN_TIME_KEY, RETRIEVE_WLAN_DRV_STATE_WAIT_MS);
        String path = prefs.getString(WLAN_DRIVER_PATH_KEY, WLAN_DRIVER_PATH);
        boolean retrieveState = false;
        mLog.i(
                WAIT_WLAN_DRV_STATE_STARTED,
                "retrieve period: " + waitTime + ", duration time: " + timeout);

        if (timeout > 0 && waitTime > 0) {
            int loopsCount = timeout / waitTime;
            for (int i = 0; i < loopsCount; i++) {
                if (checkDrvWlanExists(path)) {
                    retrieveState = true;
                    break;
                }

                try {
                    Thread.sleep(waitTime);
                } catch (InterruptedException e) {
                    mLog.w(WAIT_WLAN_DRV_STATE_STARTED, "Thread was interrupted");
                    Thread.currentThread().interrupt();
                }
            }
        }

        String result = retrieveState ? "ok" : "timeout received";
        mLog.i(WAIT_WLAN_DRV_STATE_STARTED, "state retrieve result: " + result);
    }

    protected boolean checkDrvWlanExists(@NonNull String path) {
        return Files.exists(Paths.get(path));
    }

    private void onFinish(@Nullable IConnectionManagementServiceCallback cb, int result) {
        if (cb != null) {
            try {
                cb.onFinish(result);
            } catch (RemoteException e) {
                mLog.w(ON_FINISH, "remote host died " + e);
            }
        }
    }
}
