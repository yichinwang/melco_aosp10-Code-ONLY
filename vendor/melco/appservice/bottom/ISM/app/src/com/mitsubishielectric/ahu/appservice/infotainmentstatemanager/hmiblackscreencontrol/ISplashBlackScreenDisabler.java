/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol;

/** Interface is used to receive notification about SplashScreen status */
public interface ISplashBlackScreenDisabler {

    /**
     * method to be called when SplashScreen status changes
     *
     * @param isSplashActive - - true if active, false if inactive
     */
    void splashScreenStatusChanged(boolean isSplashActive);
}
