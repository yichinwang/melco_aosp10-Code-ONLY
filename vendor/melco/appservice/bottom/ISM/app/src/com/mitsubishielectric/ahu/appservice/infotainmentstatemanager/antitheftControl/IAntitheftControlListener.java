/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.antitheftControl;

public interface IAntitheftControlListener {
    /**
     * Method to be called on antitheft state changed
     *
     * @param state
     */
    void onAntitheftStateChanged(boolean state);
}
