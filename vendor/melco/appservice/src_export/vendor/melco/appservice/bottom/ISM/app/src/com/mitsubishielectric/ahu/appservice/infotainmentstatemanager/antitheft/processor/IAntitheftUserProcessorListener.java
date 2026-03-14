/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.antitheft.processor;

/** Interface for internal notifications about Antitheft and UserOnOff status */
public interface IAntitheftUserProcessorListener {
    /**
     * Method to be called to notify Antitheft and UserOnOff status
     *
     * @param antitheftState (false - OFF; true - ON)
     * @param userState (false - OFF; true - ON)
     */
    void onAntitheftUserOnStateChanged(boolean antitheftState, boolean userState);
}
