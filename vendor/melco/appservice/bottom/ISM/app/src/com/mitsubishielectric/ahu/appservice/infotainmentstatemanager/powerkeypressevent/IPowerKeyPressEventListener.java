/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.powerkeypressevent;

/** Interface which provides methods to handle press information of Power Key */
public interface IPowerKeyPressEventListener {
    /**
     * method allows to handle press information of Power Key
     *
     * @param event - represents the event information for Power Key
     */
    void onPowerOnKeyPressEvent(EPowerKeyOnPressEvent event);
}
