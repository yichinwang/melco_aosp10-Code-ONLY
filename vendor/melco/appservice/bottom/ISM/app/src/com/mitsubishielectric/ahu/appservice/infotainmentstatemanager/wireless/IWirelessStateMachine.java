/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless;

/** Represents interface of WirelessStateMachine. */
public interface IWirelessStateMachine {
    /**
     * Performs transition to new wireless state.
     *
     * @param state - new wireless state.
     */
    void transitionTo(IWirelessState state);

    /**
     * get WirelessContext
     *
     * @return context
     */
    IWirelessContext getContext();
}
