/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.subscriptions.signalstatus;

import com.mitsubishielectric.ahu.appservice.tbm.IFcaSignalStatusChange;

/**
 * This interface is intended for use in TBMServiceAdapter to provide NetConnection, Wifi,
 * LTE, DataTX state subscription functionalities
 */
public interface ISignalStatusSubscription {

    /**
     * subscribe external listener for call state notifications
     * @param listener
     */
    void subscribe(IFcaSignalStatusChange listener);

    /**
     * cancel subscription of external listener for call state notifications
     * @param listener
     */
    void unsubscribe(IFcaSignalStatusChange listener);
}
