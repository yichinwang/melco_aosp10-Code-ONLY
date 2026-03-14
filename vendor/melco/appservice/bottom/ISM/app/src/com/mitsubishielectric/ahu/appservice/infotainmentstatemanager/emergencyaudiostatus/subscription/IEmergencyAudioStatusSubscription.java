/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.emergencyaudiostatus.subscription;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EmergencyAudioStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IEmergencyAudioStatusListener;

/** This is an interface contains methods to subscribe and unsubscribe external listeners. */
public interface IEmergencyAudioStatusSubscription {
    /**
     * subscribe given listener for Emergency Audio Status updates and notify current Emergency
     * Audio Status
     *
     * @param listener listener containing callback
     */
    void subscribeEmergencyAudioStatus(IEmergencyAudioStatusListener listener);

    /**
     * subscribe given listener for Emergency Audio Status updates without notifying current
     * Emergency Audio Status
     *
     * @param listener listener containing callback
     */
    void subscribeEmergencyAudioStatusWoNotification(IEmergencyAudioStatusListener listener);

    /**
     * unsubscribe given listener for Emergency Audio Status updates
     *
     * @param listener listener containing callback
     */
    void unsubscribeEmergencyAudioStatus(IEmergencyAudioStatusListener listener);

    /**
     * Returns current Emergency Audio Status
     *
     * @return EmergencyAudioStatus
     */
    EmergencyAudioStatus getEmergencyAudioStatus();
}
