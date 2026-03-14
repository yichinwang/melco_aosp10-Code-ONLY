package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;

public interface IRearCameraDisplayStateProcessor {

    /* Processes rear camera call state change including notifications */
    void onRearCameraDisplayStateChanged(ERearCameraDisplayState state);
}
