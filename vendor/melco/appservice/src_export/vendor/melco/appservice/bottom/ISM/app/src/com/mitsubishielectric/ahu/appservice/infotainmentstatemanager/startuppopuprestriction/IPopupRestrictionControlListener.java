/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.startuppopuprestriction;

/** Internal listener for popup restriction during startup */
public interface IPopupRestrictionControlListener {
    /**
     * Method to be called when popup restriction status changes
     *
     * @param status
     */
    void onPopupRestrictionStatusChanged(boolean status);
}
