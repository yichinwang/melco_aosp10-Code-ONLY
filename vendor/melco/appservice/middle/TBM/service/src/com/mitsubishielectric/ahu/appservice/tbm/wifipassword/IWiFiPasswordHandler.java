/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifipassword;

/**
 * IWiFiPasswordHandler - interface to handle get/set requests for WiFi password from
 * external API.
 */
public interface IWiFiPasswordHandler {
    /**
     * Get current WiFi password.
     * @return - WiFi password in string representation.
     */
    String getPassword();

    /**
     * Update current WiFi password.
     * @param password - new password.
     * @return - whether password was successfully set or not.
     */
    boolean setPassword(String password);

    void resetPassword();
}
