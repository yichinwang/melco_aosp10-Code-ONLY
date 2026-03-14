/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.radiooffdelay.processor;

/** Interface for internal listener of 'Radio Off Delay' value change */
public interface IRadioOffDelayProcessorListener {
    /**
     * Method to be called when Radio Off Delay value changes
     *
     * @param value, new radio off delay value
     */
    void onRadioOffDelayChanged(int value);
}
