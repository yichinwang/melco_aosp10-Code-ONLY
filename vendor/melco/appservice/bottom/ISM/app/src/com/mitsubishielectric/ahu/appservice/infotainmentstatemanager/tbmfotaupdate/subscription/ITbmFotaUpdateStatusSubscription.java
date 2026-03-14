/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotaupdate.subscription;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ITbmFotaUpdateStatusListener;

/** This interface describe external subscriptions for tbm fota update status updates */
public interface ITbmFotaUpdateStatusSubscription {
    /**
     * Returns current TbmFotaUpdate Status
     *
     * @return EACallStatus
     */
    ETbmFotaUpdateStatus getTbmFotaUpdateStatus();

    /**
     * Subscribes listener for TbmFotaUpdate status changes and notifies current TBM FOTA update
     * status to the listener
     *
     * @param tbmFotaUpdateStatusListener
     */
    void subscribeTbmFotaUpdateStatus(ITbmFotaUpdateStatusListener tbmFotaUpdateStatusListener);

    /**
     * Subscribes listener for TbmFotaUpdate status changes without notifying current TBM FOTA
     * update display status
     *
     * @param tbmFotaUpdateStatusListener
     */
    void subscribeTbmFotaUpdateStatusWoNotification(
            ITbmFotaUpdateStatusListener tbmFotaUpdateStatusListener);

    /**
     * Unsubscribes listener for TbmFotaUpdate status changes
     *
     * @param tbmFotaUpdateStatusListener
     */
    void unsubscribeTbmFotaUpdateStatus(ITbmFotaUpdateStatusListener tbmFotaUpdateStatusListener);
}
