/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifistatus;

import com.mitsubishielectric.ahu.appservice.tbm.EWifiStatus;

/**
 * This inteface is intended to be used when Wi-Fi status is changed
 */
public interface IWiFiStatusProcessorListener {
    /**
     * This method is called when Wi-Fi status is changed.
     * @param status Wi-Fi status
     */
    void onWiFiStatusChanged(EWifiStatus status);
}
