/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning;

import com.mitsubishielectric.ahu.appservice.tbm.ECallType;

/**
 * This interface is intended to be used to manage Provisioning status
 * notified to external subscribers
 */
public interface IProvisioningSubscriptionControlListener {

    /**
     * This method is called when provisioning is changed.
     * @param provisioningStatus - true if provisioning is enabled, false otherwise
     * @param callType {@link ECallType}
     */
    void onProvisioningChanged(boolean provisioningStatus, ECallType callType);
}