/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor;

/** Interface for HMI display status control */
public interface IHmiMode {
    /**
     * method to be called to change HMI display mode
     *
     * @param displayMode
     */
    void changeHmiMode(long displayMode);
}
