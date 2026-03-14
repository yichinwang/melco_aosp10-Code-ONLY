/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifistatus;

import com.mitsubishielectric.ahu.appservice.tbm.EWifiStatus;

/**
 * This interface is intended to be used for receiving notification on Wi-Fi status from V-Cpu
 */
public interface IWiFiStatusProcessor {
    /**
     * This method is called when Wi-Fi status is changed.
     * @param status type of a call
     */
    void onWiFiStatus(EWifiStatus status);
}
