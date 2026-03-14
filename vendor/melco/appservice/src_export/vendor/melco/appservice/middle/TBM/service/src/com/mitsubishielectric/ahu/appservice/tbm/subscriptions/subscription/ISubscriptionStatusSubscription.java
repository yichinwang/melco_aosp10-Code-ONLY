/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.subscriptions.subscription;

import com.mitsubishielectric.ahu.appservice.tbm.IFcaSubscriptionChange;

/**
 * This interface is being implemented by SubscriptionStatusSubscription module
 * and is being used by TbmServiceAdapter to subscribe listeners.
 */
public interface ISubscriptionStatusSubscription {
    /**
     * The function subscribes the listener
     * @param inListener - pointer to the listener
     */
    void subscribe(IFcaSubscriptionChange inListener);

    /**
     * The function unsubscribes the listener
     * @param inListener - pointer to the listener
     */
    void unsubscribe(IFcaSubscriptionChange inListener);
}
