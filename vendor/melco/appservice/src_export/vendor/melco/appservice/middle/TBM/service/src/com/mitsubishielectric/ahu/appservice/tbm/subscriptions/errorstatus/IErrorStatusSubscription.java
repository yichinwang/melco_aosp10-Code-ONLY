/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.subscriptions.errorstatus;

import com.mitsubishielectric.ahu.appservice.tbm.IErrorCallBack;

/**
 * This interface provides Error Status subscription functionality
 */
public interface IErrorStatusSubscription {
    /**
     * subscribe external listener for error status notifications
     * @param listener
     */
    void subscribe(IErrorCallBack listener);

    /**
     * cancel subscription of external listener for error status notifications
     * @param listener
     */
    void unsubscribe(IErrorCallBack listener);
}
