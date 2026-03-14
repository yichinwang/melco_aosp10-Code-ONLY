/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmilastmodeready.subscription;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IHmiLastModeReadyListener;

/** This interface is intended to manage external subscriptions */
public interface IHmiLastModeReadySubscription {

    /** Subscribe to receive notification and get current Last mode readiness */
    void subscribeHmiLastModeReadyStatus(IHmiLastModeReadyListener listener);

    /** Subscribe to receive notification without notifying current Last mode ready status */
    void subscribeHmiLastModeReadyStatusWoNotification(IHmiLastModeReadyListener listener);

    /** Unsubscribe from notifications */
    void unsubscribeHmiLastModeReadyStatus(IHmiLastModeReadyListener listener);
}
