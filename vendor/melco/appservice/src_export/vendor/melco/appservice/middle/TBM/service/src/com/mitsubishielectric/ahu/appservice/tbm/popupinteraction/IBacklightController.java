/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

/**
 * This interface intended to control back light status
 */
public interface IBacklightController {

    /**
     * Turn on back light
     */
    void turnOn();

    /**
     * Turn off back light
     */
    void turnOff();

    boolean isBacklightRequested();
}
