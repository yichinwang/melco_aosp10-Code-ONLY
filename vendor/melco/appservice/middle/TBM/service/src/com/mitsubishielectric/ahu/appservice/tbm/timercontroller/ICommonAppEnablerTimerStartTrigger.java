/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.timercontroller;

/**
 * List of methods to start timer on corresponding event from
 * CommonAppEnabler.
 */
public interface ICommonAppEnablerTimerStartTrigger {
    /**
     * To be called when provisioning status changes to true.
     */
    void onProvisioningTrue();

    /**
     * To be called when TBM sends CallAction Dialing notification.
     */
    void onCallActionDialing();
}
