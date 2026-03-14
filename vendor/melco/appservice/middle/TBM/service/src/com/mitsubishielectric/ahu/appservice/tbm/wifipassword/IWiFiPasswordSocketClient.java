/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifipassword;

/**
 * Represents interface to object which processes data received or sent to TBM and converts this
 * data to corresponding format.
 */
public interface IWiFiPasswordSocketClient {
    /**
     * Send get WiFi password request to TBM.
     *
     * @return - current WiFi password.
     */
    String sendGetPasswordRequest();

    /**
     * Send set WiFi password request to TBM.
     *
     * @param password - new password.
     * @return - set result.
     */
    boolean sendSetPasswordRequest(String password);
}
