/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionsecondapppopuprequest.processor;

/**
 * This interface is responsible for notification internal listeners about Power Button press or
 * Door opening in Timed during Second App Popup Request in state Pending/Displayed
 */
public interface ISystemStateTransitionSecondAppPopupRequestProcessorListener {
    /**
     * notifyPowerButtonPressedOrDoorOpenedInTimed() allows to notify that Power Button is pressed
     * or Door is opened in Timed during Second App Popup Request (Pending || Displayed)
     */
    void notifyPowerButtonPressedOrDoorOpenedInTimed();
}
