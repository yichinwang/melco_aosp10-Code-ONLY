/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.concierge;

import com.mitsubishielectric.ahu.appservice.tbm.EConciergeStatus;

/**
 * Interface to be used when Concierge status is changed.
 */
public interface IConciergeProcessorListener {

    /**
     * Method to be called to notify about current Concierge status change.
     * @param conciergeStatus new Concierge status
     */
    void onConciergeChanged(EConciergeStatus conciergeStatus);
}
