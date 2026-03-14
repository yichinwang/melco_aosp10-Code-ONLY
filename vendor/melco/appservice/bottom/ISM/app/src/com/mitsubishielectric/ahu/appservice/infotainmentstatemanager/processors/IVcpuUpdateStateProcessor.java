/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EVcpuUpdateState;

/** Processes V-CPU update state changing */
public interface IVcpuUpdateStateProcessor {
    /**
     * Method to be called when V-CPU update state changes
     *
     * @param state, new V-CPU update state
     */
    void onVcpuUpdateStateNotification(EVcpuUpdateState state);
}
