/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.subscriptions.subscription;

import com.mitsubishielectric.ahu.appservice.tbm.ECallType;

/**
 * The interface to get current call provisioning status
 */
public interface ISubscriptionStatusInfo {
    /**
     * Get whether Call provisioning is enabled
     * @return true if provisioning is enabled, false otherwise
     */
    public boolean getCallProvisioningEnabled(ECallType callType);
}
