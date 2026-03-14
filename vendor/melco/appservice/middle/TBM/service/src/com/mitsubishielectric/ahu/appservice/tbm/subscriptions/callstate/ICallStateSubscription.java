/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.subscriptions.callstate;

import com.mitsubishielectric.ahu.appservice.tbm.IFcaCallStateChange;

/**
 * This interface is intended for use in TBMServiceAdapter to provide call state subscription
 * functionalities
 */
public interface ICallStateSubscription {
    /**
     * subscribe external listener for call state notifications
     * @param listener
     */
    void subscribe(IFcaCallStateChange listener);

    /**
     * cancel subscription of external listener for call state notifications
     * @param listener
     */
    void unsubscribe(IFcaCallStateChange listener);
}
