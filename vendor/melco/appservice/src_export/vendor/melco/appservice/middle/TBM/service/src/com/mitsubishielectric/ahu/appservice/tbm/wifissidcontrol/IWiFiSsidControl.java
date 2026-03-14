/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifissidcontrol;

/**
 * This interface is intended to be handling external requests for Wi-Fi SSID get/set
 */
public interface IWiFiSsidControl {
    /**
     * This method is called to retrieve current value of Wi-Fi SSID.
     */
    String getWifiSSID();

    /**
     * This method is called to set the value of Wi-Fi SSID.
     *
     * @param ssid type of a call
     * @return true if the value was successfully changed, false otherwise
     */
    boolean setWifiSSID(String ssid);
}
