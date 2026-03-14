/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

public interface ISystemStateTransitionFotaUpdateNotificationProcessor {
    /**
     * Method to be called on notification from VCPU for notifying FOTA service about pressing power
     * button during FOTA update
     */
    void notifyPowerButtonPressedFotaUpdate();
}
