/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;

/** Processes A-Call status changing received from TBM service */
public interface IACallStatusProcessor {
    /**
     * Method to be called when A-Call status changes
     *
     * @param status, new A-Call status
     */
    void onACallStatusNotification(EACallStatus status);
}
