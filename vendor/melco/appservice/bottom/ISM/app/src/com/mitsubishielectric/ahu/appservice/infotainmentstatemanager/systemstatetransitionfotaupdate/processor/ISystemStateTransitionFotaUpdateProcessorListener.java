/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionfotaupdate.processor;

/**
 * This interface is responsible for notification internal listeners about system state transition
 * FOTA update changes
 */
public interface ISystemStateTransitionFotaUpdateProcessorListener {
    /**
     * notifyPowerButtonPressedFotaUpdate() allows to notify about pressing power button during FOTA
     * update
     */
    void notifyPowerButtonPressedFotaUpdate();
}
