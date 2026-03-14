/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifissid;

/**
 * This interface is intended to be used when Wi-Fi SSID is changed
 */
public interface IWiFiSsidChangeListener {
    /**
     * This method is called when Wi-Fi SSID is changed.
     * @param ssid type of a call
     */
    void onSsidChanged(String ssid);
}
