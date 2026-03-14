/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.concierge;

import com.mitsubishielectric.ahu.appservice.tbm.EConciergeStatus;

/**
 * This interface is intended to be used when Concierge status notification is received from VCPU.
 */
public interface IConciergeProcessor {

    /**
     * Method to be called to notify about current Concierge status.
     * @param conciergeStatus Concierge status
     */
    void onConcierge(EConciergeStatus conciergeStatus);
}
