/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

/** Interface for processing power button press notification during TBM FOTA update */
public interface ISystemStateTransitionTbmFotaUpdateNotificationProcessor {
    /**
     * Method to be called on notification from VCPU for notifying TBM FOTA service about pressing
     * power button during TBM FOTA update
     */
    void notifyPowerButtonPressedTbmFotaUpdate();
}
