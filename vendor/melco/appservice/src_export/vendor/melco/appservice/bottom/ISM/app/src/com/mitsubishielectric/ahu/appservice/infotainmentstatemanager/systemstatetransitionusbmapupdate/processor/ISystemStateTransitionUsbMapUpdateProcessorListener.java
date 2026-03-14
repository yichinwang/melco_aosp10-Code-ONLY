/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionusbmapupdate.processor;

/**
 * This interface is responsible for notification internal listeners about system state transition
 * USB map update changes
 */
public interface ISystemStateTransitionUsbMapUpdateProcessorListener {
    /**
     * notifyPowerButtonPressedUsbMapUpdate() allows to notify about pressing power button during
     * USB map update
     */
    void notifyPowerButtonPressedUsbMapUpdate();
}
