/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless;

/** Represents interface of WirelessStateMachine's state. */
public interface IWirelessState {
    /** To be called on enter to state. */
    void onEnter();

    /** To be called on exit from state. */
    void onExit();

    /**
     * Get state name.
     *
     * @return string representation of state name.
     */
    String stateName();

    /** To be called when state of BT/Wi-Fi Availability type is changed to true. */
    void onInteractionStatusWirelessOn();

    /** To be called when state of BT/Wi-Fi Availability type is changed to false. */
    void onInteractionStatusWirelessOff();

    /** To be called when current FotaUpdate state changed */
    void onFotaUpdateStateChanged();
}
