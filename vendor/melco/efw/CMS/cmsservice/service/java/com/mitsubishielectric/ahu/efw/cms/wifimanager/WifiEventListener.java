/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.wifimanager;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.WIFI_EVENT_LISTENER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiEventListenerEnum.ON_APP_START;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiEventListenerEnum.ON_EVENT;

import android.content.Intent;
import android.net.wifi.WifiManager;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.SwitcherQueue;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.service.EventListener;
import java.util.Objects;

public class WifiEventListener implements EventListener {

    private static final LogdogCMS mLogdog = new LogdogCMSImpl(WIFI_EVENT_LISTENER);
    private final Object mStateLock = new Object();
    private final WifiManager mWifiManager;
    private final WifiStaAdapterConsumer mWifiStaAdapterConsumer;

    public WifiEventListener(@NonNull WifiManager manager, @NonNull SwitcherQueue wifiQueue) {
        Objects.requireNonNull(manager);
        mWifiManager = manager;
        mWifiStaAdapterConsumer = new WifiStaAdapterConsumer(wifiQueue);
    }

    public void onAppStart() {
        mLogdog.m(ON_APP_START);
        synchronized (mStateLock) {
            mWifiStaAdapterConsumer.accept(mWifiManager.getWifiState());
        }
    }

    @Override
    public void onEvent(@NonNull Intent i) {
        mLogdog.m(ON_EVENT, i);
        if (WifiManager.WIFI_STATE_CHANGED_ACTION.equals(i.getAction())) {
            int staState = i.getIntExtra(WifiManager.EXTRA_WIFI_STATE, -1);
            mWifiStaAdapterConsumer.accept(staState);
        }
    }
}
