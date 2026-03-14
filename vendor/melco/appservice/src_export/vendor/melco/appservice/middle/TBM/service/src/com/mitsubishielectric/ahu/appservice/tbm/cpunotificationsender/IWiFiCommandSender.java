/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender;

/**
 * Interface for sending WiFi related commands to VCPU
 */
public interface IWiFiCommandSender {
    /**
     * Set WiFi in TBM on or off
     * @param on true for On, false for Off
     */
    boolean setWifiOnOff(boolean on);
}
