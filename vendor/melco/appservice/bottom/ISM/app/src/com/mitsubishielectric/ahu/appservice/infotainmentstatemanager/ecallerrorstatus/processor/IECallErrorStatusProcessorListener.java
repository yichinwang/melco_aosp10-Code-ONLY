/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallerrorstatus.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallErrorStatus;

/** The interface for E_Call Error Status listener. */
public interface IECallErrorStatusProcessorListener {
    /**
     * This function gets called when E-Call Error status gets changed
     *
     * @param status, new E-Call Error status
     */
    void onECallErrorStatusChanged(EECallErrorStatus status);
}
