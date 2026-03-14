/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.acallstatus.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;

public interface IACallStatusProcessorListener {
    /**
     * Method to be called when A-Call status changes
     *
     * @param status, new A-Call status
     */
    void onACallStatusChanged(EACallStatus status);
}
