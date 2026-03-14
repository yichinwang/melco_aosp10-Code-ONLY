/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning;

import com.mitsubishielectric.ahu.appservice.tbm.ECallType;

/**
 * This interface is intended to be used for receiving notification on provisioning
 * and Call Type from V-Cpu
 */
public interface IProvisioningProcessor {
    /**
     * This method is called when provisioning is changed.
     * @param provisioningStatus - true if provisioning is enabled, false otherwise
     * @param callType {@link ECallType}
     */
    void onProvisioning(boolean provisioningStatus, ECallType callType);
}