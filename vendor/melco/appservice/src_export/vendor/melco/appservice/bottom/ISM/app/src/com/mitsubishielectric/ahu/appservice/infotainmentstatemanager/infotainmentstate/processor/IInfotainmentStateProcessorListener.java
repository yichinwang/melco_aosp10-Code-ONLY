/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;

public interface IInfotainmentStateProcessorListener {
    /**
     * processes infotainment state changes.
     *
     * @param state: Infotanment state that is notified from V-CPU
     */
    void onStateChanged(EISState state);
}
