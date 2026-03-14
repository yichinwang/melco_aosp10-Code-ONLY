package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;

public interface IPhoneCallStateProcessor {

    /**
     * Method to be called when phone call state changes
     *
     * @param epState, new phone call state
     */
    void onPhoneCallStateNotification(EPhoneCallState epState);
}
