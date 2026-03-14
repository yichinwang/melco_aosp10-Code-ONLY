/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;

/** Processes E-Call status changing received from TBM service */
public interface IECallStatusProcessor {
    /**
     * Method to be called when E-Call status changes
     *
     * @param status, new E-Call status
     */
    void onECallStatusNotification(EECallStatus status);
}
