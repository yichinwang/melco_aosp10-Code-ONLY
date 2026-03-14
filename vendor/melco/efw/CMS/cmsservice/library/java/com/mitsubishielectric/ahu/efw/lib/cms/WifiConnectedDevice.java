/** COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED */
package com.mitsubishielectric.ahu.efw.lib.cms;

import android.support.annotation.NonNull;

public class WifiConnectedDevice {
    /** Conneced device mac address */
    private String mMacAddr;
    /** rssi */
    private int rssi;

    public WifiConnectedDevice(@NonNull String mac, int rssi) {
        mMacAddr = mac;
        this.rssi = rssi;
    }

    @NonNull
    public String getMacAddr() {
        return mMacAddr;
    }

    public int getRSSI() {
        return rssi;
    }

    @Override
    @NonNull
    public String toString() {
        return "mac=" + mMacAddr + ", lvl=" + rssi;
    }
}
