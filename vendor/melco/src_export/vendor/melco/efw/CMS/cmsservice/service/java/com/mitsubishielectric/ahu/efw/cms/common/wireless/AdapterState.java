/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.common.wireless;

import android.net.wifi.WifiManager;
import android.support.annotation.NonNull;

/** Possible states of adapter. These states used at {@link SwitcherQueue}. */
public enum AdapterState {
    ENABLING(false),
    ENABLED(true),
    DISABLING(false),
    DISABLED(true),
    ERROR(true);

    private final boolean mStable;

    AdapterState(boolean stable) {
        mStable = stable;
    }

    public boolean isStable() {
        return mStable;
    }

    @NonNull
    public static AdapterState convertAospConstantToAdapterState(int state) {
        AdapterState adapterState;
        if (WifiManager.WIFI_STATE_ENABLED == state) {
            adapterState = AdapterState.ENABLED;
        } else if (WifiManager.WIFI_STATE_ENABLING == state) {
            adapterState = AdapterState.ENABLING;
        } else if (WifiManager.WIFI_STATE_DISABLED == state) {
            adapterState = AdapterState.DISABLED;
        } else if (WifiManager.WIFI_STATE_DISABLING == state) {
            adapterState = AdapterState.DISABLING;
        } else {
            adapterState = AdapterState.DISABLED;
        }
        return adapterState;
    }

    @NonNull
    public static AdapterState convertAospConstantToBtAdapterState(int state) {
        return AdapterState.ERROR;
    }
}
