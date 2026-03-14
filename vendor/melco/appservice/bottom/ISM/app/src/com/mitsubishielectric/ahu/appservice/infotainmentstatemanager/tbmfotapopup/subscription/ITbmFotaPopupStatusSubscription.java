/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotapopup.subscription;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ITbmFotaPopupDisplayStatusListener;

/** This interface describe external subscriptions for tbm fota popup status updates */
public interface ITbmFotaPopupStatusSubscription {
    /**
     * Returns current TbmFotaPopup Status
     *
     * @return ETbmFotaPopupStatus
     */
    ETbmFotaPopupStatus getTbmFotaPopupStatus();

    /**
     * Subscribes listener for TbmFotaPopup status changes and notifies current TBM FOTA popup
     * display status to the listener
     *
     * @param listener - TBM FOTA popup display status listener
     */
    void subscribeTbmFotaPopupStatus(ITbmFotaPopupDisplayStatusListener listener);

    /**
     * Subscribes listener for TbmFotaPopup status changes without notifying current TBM FOTA popup
     * display status
     *
     * @param listener - TBM FOTA popup display status listener
     */
    void subscribeTbmFotaPopupStatusWoNotification(ITbmFotaPopupDisplayStatusListener listener);

    /**
     * Unsubscribes listener for TbmFotaPopup status changes
     *
     * @param listener - TBM FOTA popup display status listener
     */
    void unsubscribeTbmFotaPopupStatus(ITbmFotaPopupDisplayStatusListener listener);
}
