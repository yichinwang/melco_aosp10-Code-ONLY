/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.cpucom;

/**
 * VCPU mode listener
 */
public interface IVCPUModeListener {
    /**
     * Callback to be called if got VCPU response
     * about current VCPU mode
     *
     * @param mode ID
     */
    void onVCPUModeResolved(int mode);
}
