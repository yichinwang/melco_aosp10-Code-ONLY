/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype;

/**
 * This interface describes public API for internal listeners that will be receive notifications
 * with new V-Cpu activation type status
 */
public interface IVcpuActivationTypeUpdateListener {

    /** This method intended to notify listeners with new status */
    void vcpuActivationTypeChange(EVcpuActivationType type);
}
