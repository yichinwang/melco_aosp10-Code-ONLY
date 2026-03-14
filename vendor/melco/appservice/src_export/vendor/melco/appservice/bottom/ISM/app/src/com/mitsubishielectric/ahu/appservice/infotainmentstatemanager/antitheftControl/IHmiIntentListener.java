package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.antitheftControl;

/**
 * interface for notifying AntitheftControlProcessor about sending start screen request to SystemUI
 */
public interface IHmiIntentListener {

    /** method to be called when SystemUI is requested to show full HMI */
    void onFullHmiRequest();
}
