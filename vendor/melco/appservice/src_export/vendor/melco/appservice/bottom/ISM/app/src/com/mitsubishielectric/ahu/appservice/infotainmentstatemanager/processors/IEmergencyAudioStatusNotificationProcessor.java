/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;

public interface IEmergencyAudioStatusNotificationProcessor {
    /**
     * Method to be called on notification from VCPU for notifying subscriber about changing
     * EECallStatus
     *
     * @param status
     */
    void onECallStatusNotification(EECallStatus status);

    /**
     * Method to be called on notification from VCPU for notifying subscriber about changing
     * EACallStatus
     *
     * @param status
     */
    void onACallStatusNotification(EACallStatus status);
}
