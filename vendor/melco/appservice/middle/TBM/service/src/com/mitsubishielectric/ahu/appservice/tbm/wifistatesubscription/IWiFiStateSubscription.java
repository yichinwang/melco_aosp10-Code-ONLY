/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifistatesubscription;

import com.mitsubishielectric.ahu.appservice.tbm.IFcaWiFiStateChange;

/**
 * This interface is used to provide subscription on when Wi-Fi state change
 */
public interface IWiFiStateSubscription {

    /**
     * This method is to subscribe to Wi-Fi status changes.
     * @param fcaWiFiStateChange external interface
     */
    boolean subscribe(IFcaWiFiStateChange fcaWiFiStateChange);

    /**
     * This method is to unsubscribe from Wi-Fi status changes.
     * @param fcaWiFiStateChange external interface
     */
    boolean unsubscribe(IFcaWiFiStateChange fcaWiFiStateChange);
}
