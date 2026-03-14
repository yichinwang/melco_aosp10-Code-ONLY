/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol;

/**
 * Interface is used to receive notification when Screen Off status changes and black screen is
 * required to be displayed/removed
 */
public interface IScreenOffStateListener {

    /**
     * method to be called when Screen Off status changes
     *
     * @param screenOffStatus - turn black screen ON if true, remove black screen if false
     */
    void onScreenOffStateChanged(boolean screenOffStatus);
}
