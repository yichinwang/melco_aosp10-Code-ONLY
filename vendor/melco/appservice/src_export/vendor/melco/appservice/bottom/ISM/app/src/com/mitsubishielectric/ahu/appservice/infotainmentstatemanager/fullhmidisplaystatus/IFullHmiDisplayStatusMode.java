/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.fullhmidisplaystatus;

/** This class provides interface for Full HMI screen displayed control */
public interface IFullHmiDisplayStatusMode {

    /**
     * Method to be called when full hmi display status changed
     *
     * @param status - new full HMI display status
     */
    void fullHmiDisplayStatusChanged(boolean status);
}
