/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.signalstrength;

import com.mitsubishielectric.ahu.appservice.tbm.ESignalStrength;

/**
 * This inteface is intended to be used when signal strength is changed
 */
public interface ISignalStrengthProcessorListener {

    /**
     * This method is called when signal strength is changed.
     * @param signalStrength signal strength
     */
    void onSignalStrengthChanged(ESignalStrength signalStrength);
}