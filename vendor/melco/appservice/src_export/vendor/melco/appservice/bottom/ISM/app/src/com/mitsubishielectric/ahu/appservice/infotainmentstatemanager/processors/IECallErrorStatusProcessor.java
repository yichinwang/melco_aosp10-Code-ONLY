/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallErrorStatus;

/** The interface for the processor of E-Call Error Status from TBM. */
public interface IECallErrorStatusProcessor {
    /**
     * This function gets called from TBM when E-Call Error Status gets changed
     *
     * @param status, new E-Call Error status
     */
    void onECallErrorStatusNotification(EECallErrorStatus status);
}
