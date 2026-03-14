/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.loggingfeasibility.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ELoggingFeasibilityState;

/**
 * Processes logging key combination operation feasibility state changing received from Logger
 * service
 */
public interface ILoggingFeasibilityProcessor {
    /**
     * Method to be called when logging key combination operation feasibility state changes
     *
     * @param state {@link ELoggingFeasibilityState}
     */
    void onLoggingFeasibilityStateChanged(ELoggingFeasibilityState state);
}
