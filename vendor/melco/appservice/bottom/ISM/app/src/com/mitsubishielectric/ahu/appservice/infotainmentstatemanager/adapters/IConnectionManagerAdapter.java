/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters;

/** Internal interface to ConnectionManagerService. */
public interface IConnectionManagerAdapter {
    /** Enable Bluetooth/Wi-Fi communication. */
    void turnOnWireless();

    /** Disable Bluetooth/Wi-Fi communication. */
    void turnOffWireless();

    /** Disable Bluetooth. */
    void turnOffBluetooth();

    /** Enable 'OFF mode' */
    void forceWirelessDisable();

    /** Disable 'OFF mode' */
    void forceWirelessEnable();
}
