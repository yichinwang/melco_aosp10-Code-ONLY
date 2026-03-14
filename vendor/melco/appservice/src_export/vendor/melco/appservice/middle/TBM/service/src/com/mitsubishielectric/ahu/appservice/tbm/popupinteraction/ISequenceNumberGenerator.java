/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

/**
 * This interface is intend to provide unique sequence number for popup close intent
 */
public interface ISequenceNumberGenerator {

    /**
     * return next number
     */
    int getNextValue();
}
