/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype;

/** Interface for notifying all internal subscribers about V-Cpu activation type */
public interface IVcpuActivationTypeNotifier {
    /**
     * Notify all internal subscribers about V-Cpu activation type
     *
     * @param vcpuActivationType - EVcpuActivationType
     */
    void notifyVcpuActivationType(EVcpuActivationType vcpuActivationType);
}
