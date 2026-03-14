/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction;

/**
 * ICpuComSubscription interface serve to register callbacks (initially for CpuCommands) in
 * CpuCommService.
 */
public interface ICpuComSubscription {

    /**
     * Register callbacks in CpuComService.
     */
    void registerCallbacks();

    /**
     * Unregister callbacks in CpuComService.
     */
    void unregisterCallbacks();
}
