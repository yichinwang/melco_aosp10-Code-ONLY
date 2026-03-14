/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.wifimanager;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.WIFI_STA_ADAPTER_CONSUMER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiStaAdapterConsumerEnum.ACCEPT;

import android.net.wifi.WifiManager;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.AdapterState;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.SwitcherQueue;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import java.util.Objects;
import java.util.function.IntConsumer;

public class WifiStaAdapterConsumer implements IntConsumer {

    private static final LogdogCMS mLogdog = new LogdogCMSImpl(WIFI_STA_ADAPTER_CONSUMER);
    private final SwitcherQueue mQueue;

    public WifiStaAdapterConsumer(@NonNull SwitcherQueue queue) {
        mQueue = Objects.requireNonNull(queue);
    }

    @Override
    public void accept(int state) {
        mLogdog.m(ACCEPT, state);
        AdapterState adapterState;

        switch (state) {
            case WifiManager.WIFI_STATE_ENABLED:
                adapterState = AdapterState.ENABLED;
                break;
            case WifiManager.WIFI_STATE_ENABLING:
                adapterState = AdapterState.ENABLING;
                break;
            case WifiManager.WIFI_STATE_DISABLED:
                adapterState = AdapterState.DISABLED;
                break;
            case WifiManager.WIFI_STATE_DISABLING:
                adapterState = AdapterState.DISABLING;
                break;
            case WifiManager.WIFI_STATE_UNKNOWN:
            default:
                adapterState = AdapterState.ERROR;
                break;
        }

        mQueue.notifyStateChanged(adapterState);
    }
}
