/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol;

/** Interface is used to receive notification when Emergency state changes */
public interface IEmergencyStateListener {

    /**
     * method to be called when Emergency state changes
     *
     * @param emergencyState - true if active, false if inactive
     */
    void onEmergencyStateChanged(boolean emergencyState);
}
