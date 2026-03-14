package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;

public interface IPhoneCallStateNotificationProcessor {

    /**
     * Method to be called when 'phone call state changed' notification received from V-CPU
     *
     * @param epState, new phone call state
     */
    void onPhoneCallStateNotification(EPhoneCallState epState);
}
