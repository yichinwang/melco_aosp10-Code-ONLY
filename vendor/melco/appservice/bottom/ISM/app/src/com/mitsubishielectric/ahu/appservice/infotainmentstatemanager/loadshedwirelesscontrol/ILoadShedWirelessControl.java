/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.loadshedwirelesscontrol;

/** The listener of Load Shed state */
public interface ILoadShedWirelessControl {
    /**
     * method to be called when Load Shed mode is changed
     *
     * @param state - true if Load Shed is active and enabled, false otherwise
     */
    void onLoadShedStateChanged(boolean state);
}
