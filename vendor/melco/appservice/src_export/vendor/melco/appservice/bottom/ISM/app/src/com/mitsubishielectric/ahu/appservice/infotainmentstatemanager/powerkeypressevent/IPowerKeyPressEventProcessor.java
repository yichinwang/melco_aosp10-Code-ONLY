/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.powerkeypressevent;

/** Interface which provides methods to handle notifications about Power Key press event */
public interface IPowerKeyPressEventProcessor {
    /**
     * method to be called on notification from V-CPU about press event of Power Key
     *
     * @param event - represents the event information for Power Key
     */
    void onPowerKeyPressEvent(EPowerKeyOnPressEvent event);
}
