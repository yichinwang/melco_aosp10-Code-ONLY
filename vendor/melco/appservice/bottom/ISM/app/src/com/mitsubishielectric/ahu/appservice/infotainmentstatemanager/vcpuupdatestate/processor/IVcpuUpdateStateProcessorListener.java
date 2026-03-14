/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuupdatestate.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EVcpuUpdateState;

public interface IVcpuUpdateStateProcessorListener {
    /**
     * Method to be called when V-CPU update state changes
     *
     * @param state, new V-CPU update state
     */
    void onVcpuUpdateStateChanged(EVcpuUpdateState state);
}
