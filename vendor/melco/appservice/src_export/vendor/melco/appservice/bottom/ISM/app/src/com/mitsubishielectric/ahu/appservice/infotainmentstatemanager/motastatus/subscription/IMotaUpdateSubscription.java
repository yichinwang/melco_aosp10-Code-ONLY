/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.motastatus.subscription;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EMotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IMotaUpdateStatusListener;

/** IMotaUpdateSubscription interface for subscribe/unsubscribe callback on MOTA status changing */
public interface IMotaUpdateSubscription {
    /**
     * Subscribes listener for MOTA update status changes and notifies current MOTA update status to
     * the listener
     *
     * @param motaUpdateStatusListener listener
     */
    void subscribeMotaStatus(IMotaUpdateStatusListener motaUpdateStatusListener);

    /**
     * Subscribes listener for MOTA update status changes without notifying current MOTA update
     * status
     *
     * @param motaUpdateStatusListener listener
     */
    void subscribeMotaStatusWoNotification(IMotaUpdateStatusListener motaUpdateStatusListener);

    /**
     * Unsubscribes listener for second app popup status changes
     *
     * @param motaUpdateStatusListener listener
     */
    void unsubscribeMotaStatus(IMotaUpdateStatusListener motaUpdateStatusListener);

    /**
     * Returns last Mota status
     *
     * @return EMotaUpdateStatus MOTA status enum
     */
    EMotaUpdateStatus getMotaLastStatus();
}
