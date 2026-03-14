/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

/** Interface for processing power button press notification during USB Map update */
public interface ISystemStateTransitionUsbMapUpdateNotificationProcessor {
    /**
     * Method to be called on notification from VCPU for notifying Arbiter service about pressing
     * power button during USB map update
     */
    void notifyPowerButtonPressedUsbMapUpdate();
}
