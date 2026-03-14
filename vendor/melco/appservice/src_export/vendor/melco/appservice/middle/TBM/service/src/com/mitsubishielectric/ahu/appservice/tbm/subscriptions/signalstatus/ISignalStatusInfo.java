/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.subscriptions.signalstatus;

import com.mitsubishielectric.ahu.appservice.tbm.ELTEStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ESignalStrength;

/**
 * This interface is intended for use in TBMServiceAdapter to provide LTE and signal status
 */
public interface ISignalStatusInfo {

    /**
     * Get LTE current status
     * @return LTE network status
     */
    ELTEStatus getLteStatus();
    /**
     * Get current cell network status
     * @return cell network signal strength
     */
    ESignalStrength getSignalStrengthStatus();
}
