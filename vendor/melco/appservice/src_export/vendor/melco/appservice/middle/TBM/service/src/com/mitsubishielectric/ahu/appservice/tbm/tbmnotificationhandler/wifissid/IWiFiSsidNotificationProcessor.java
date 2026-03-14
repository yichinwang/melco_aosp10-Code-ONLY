/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifissid;

/**
 * This interface is intended to be used for receiving notification on Wi-Fi SSID from V-Cpu
 */
public interface IWiFiSsidNotificationProcessor {
    /**
     * This method is called when Wi-Fi SSID is changed.
     * @param ssid type of a call
     */
    void onSsidReceive(String ssid);
}
