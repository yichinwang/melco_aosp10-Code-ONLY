package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.splashscreencontrol;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESplashscreenState;

public interface ISplashscreenControlListener {
    /**
     * Method to be called on splash screen state changed.
     *
     * @param state
     */
    void onSplashscreenStateChanged(ESplashscreenState state);
}
