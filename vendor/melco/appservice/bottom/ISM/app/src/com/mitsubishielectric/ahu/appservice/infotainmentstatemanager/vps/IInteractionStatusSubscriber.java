/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps;

public interface IInteractionStatusSubscriber {
    /**
     * Subscribe to Interaction status notifications(8580h) from V-CPU Send interaction request
     * (8580h) to V-CPU
     */
    void subscribeInteractionStatusNotification();
}
