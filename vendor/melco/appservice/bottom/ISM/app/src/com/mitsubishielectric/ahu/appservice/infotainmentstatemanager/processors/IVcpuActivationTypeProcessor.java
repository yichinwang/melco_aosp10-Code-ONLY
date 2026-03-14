/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.EVcpuActivationType;

/** Process V-CPU activation type notified by V-CPU */
public interface IVcpuActivationTypeProcessor {
    /**
     * Method to be called when V-CPU activation type received
     *
     * @param type - EVcpuActivationType
     */
    void onVcpuActivationTypeNotification(EVcpuActivationType type);

    /**
     * Method to be called on LK Finish in order to allow processing V-CPU activation type
     * notifications
     */
    void allowVcpuActivationTypeNotification();
}
