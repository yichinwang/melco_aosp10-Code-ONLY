/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.signalstrength;

import com.mitsubishielectric.ahu.appservice.tbm.ESignalStrength;

/**
 * This interface is intended to be used for receiving notification on signal strength from V-Cpu
 */
public interface ISignalStrengthProcessor {
    /**
     * This method is called when signal strength is changed.
     * @param signalStrength signal strength
     */
    void onSignalStrength(ESignalStrength signalStrength);
}