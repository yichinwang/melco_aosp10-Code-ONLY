/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifistatushandler;

import com.mitsubishielectric.ahu.appservice.tbm.EWifiStatus;

/**
 * Interface for getting/setting WiFi status in TBM
 */
public interface IWiFiStatusHandler {
    /**
     * Get current WiFi status (On/Off/SNA)
     *
     * @return current WiFi status
     */
    EWifiStatus getWifiStatus();

    /**
     * Set WiFi status in TBM to On/Off respectively.
     * @param isOn true for on, false for off.
     */
    boolean setWiFiOnOff(boolean isOn);
}
