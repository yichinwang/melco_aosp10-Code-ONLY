package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;

public interface IRearCameraNotificationProcessor {

    /**
     * Method to be called when 'rear camera state changed' notification received from V-CPU
     *
     * @param state, new rear camera state
     */
    void onRearCameraStateChanged(ERearCameraDisplayState state);
}
