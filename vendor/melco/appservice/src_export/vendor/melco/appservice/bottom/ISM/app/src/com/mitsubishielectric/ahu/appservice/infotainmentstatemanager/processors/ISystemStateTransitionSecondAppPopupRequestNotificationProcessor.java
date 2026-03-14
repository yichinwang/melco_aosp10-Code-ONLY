/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

/** Interface for processing power button press notification during Second App Popup Request */
public interface ISystemStateTransitionSecondAppPopupRequestNotificationProcessor {
    /**
     * Method to be called on notification from V-CPU about pressing power button or opening door
     * during Second App Popup Request (Pending || Displayed)
     */
    void notifyPowerButtonPressedOrDoorOpenedInTimed();
}
