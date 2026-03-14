/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.secondapppopupstatus.subscription;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESecondAppPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISecondAppPopupStatusListener;

/** Subscription interface for external subscribers to get SecondAppPopupStatus */
public interface ISecondAppPopupStatusSubscription {

    /**
     * Returns current second app popup status and notifies current Second App Popup status to the
     * listener
     *
     * @return ESecondAppPopupStatus
     */
    ESecondAppPopupStatus getSecondAppPopupStatus();

    /**
     * Subscribes listener for second app popup status changes
     *
     * @param secondAppPopupStatusListener listener
     */
    void subscribeSecondAppPopupStatus(ISecondAppPopupStatusListener secondAppPopupStatusListener);

    /**
     * Subscribes listener for second app popup status changes without notifying current Second App
     * Popup status
     *
     * @param secondAppPopupStatusListener listener
     */
    void subscribeSecondAppPopupStatusWoNotification(
            ISecondAppPopupStatusListener secondAppPopupStatusListener);

    /**
     * Unsubscribes listener for second app popup status changes
     *
     * @param secondAppPopupStatusListener listener
     */
    void unsubscribeSecondAppPopupStatus(
            ISecondAppPopupStatusListener secondAppPopupStatusListener);
}
