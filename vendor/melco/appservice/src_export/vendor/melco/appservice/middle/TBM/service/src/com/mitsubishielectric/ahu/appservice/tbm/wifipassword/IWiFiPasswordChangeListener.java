/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifipassword;

/**
 * Represents listener of password change event.
 */
public interface IWiFiPasswordChangeListener {
    /**
     * To be called when WiFi password changes.
     * @param password - new password.
     */
    void onPasswordChanged(String password);
}
