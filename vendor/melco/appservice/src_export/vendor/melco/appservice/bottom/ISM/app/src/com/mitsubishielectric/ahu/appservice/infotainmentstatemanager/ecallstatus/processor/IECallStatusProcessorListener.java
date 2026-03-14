/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallstatus.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;

public interface IECallStatusProcessorListener {
    /**
     * Method to be called when E-Call status changes
     *
     * @param status, new E-Call status
     */
    void onECallStatusChanged(EECallStatus status);
}
