/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype;

public interface IVcpuActivationTypeListener {
    /**
     * Method to be called when V-Cpu activation type changed
     *
     * @param vcpuActivationType
     */
    void onVcpuActivationTypeChanged(EVcpuActivationType vcpuActivationType);
}
