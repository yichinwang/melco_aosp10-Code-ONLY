/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning;

import com.mitsubishielectric.ahu.appservice.tbm.ECallType;

/**
 * This inteface is intended to be used when provisioning is changed
 */
public interface IProvisioningProcessorListener {

    /**
     * This method is called when provisioning is changed.
     * @param provisioningStatus - true if provisioning is enabled, false otherwise
     * @param callType {@link ECallType}
     */
    void onProvisioningChanged(boolean provisioningStatus, ECallType callType);
}