/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.radiooffdelay.processor;

/** Processes Radio Off Delay value changing received from V-CPU */
public interface IRadioOffDelayProcessor {
    /**
     * Method to be called when new Radio Off Delay value is received
     *
     * @param value, new radio off delay value
     */
    void onRadioOffDelayNotification(int value);
}
