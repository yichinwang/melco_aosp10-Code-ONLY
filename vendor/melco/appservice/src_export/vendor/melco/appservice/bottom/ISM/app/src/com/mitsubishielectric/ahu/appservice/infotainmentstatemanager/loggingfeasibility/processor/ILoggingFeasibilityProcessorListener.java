/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.loggingfeasibility.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ELoggingFeasibilityState;

/** Interface for internal listener of logging key combination operation feasibility state */
public interface ILoggingFeasibilityProcessorListener {
    /**
     * Method to be called when logging key combination operation feasibility state changes
     *
     * @param state {@link ELoggingFeasibilityState}
     */
    void onLoggingFeasibilityStateChanged(ELoggingFeasibilityState state);
}
