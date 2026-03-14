/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.popupcontrol.subscription;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EDisplayTempPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAbnormalDisplayTempPopupStatusListener;

/** Interface for Abnormal Display Temperature Popup status subscription */
public interface IAbnormalDisplayTempPopupSubscription {
    /**
     * Subscribes listener for Abnormal Display Temperature Popup status changes and notifies
     * current Abnormal Display Temperature Popup status to the listener
     *
     * @param popupStatusListener listener
     */
    void subscribeAbnormalDisplayTempPopupStatus(
            IAbnormalDisplayTempPopupStatusListener popupStatusListener);

    /**
     * Subscribes listener for Abnormal Display Temperature Popup status changes without notifying
     * current Abnormal Display Temperature Popup status
     *
     * @param popupStatusListener listener
     */
    void subscribeAbnormalDisplayTempPopupStatusWoNotification(
            IAbnormalDisplayTempPopupStatusListener popupStatusListener);

    /**
     * Unsubscribes listener from Abnormal Display Temperature Popup status changes
     *
     * @param popupStatusListener listener
     */
    void unsubscribeAbnormalDisplayTempPopupStatus(
            IAbnormalDisplayTempPopupStatusListener popupStatusListener);

    /**
     * Get current Abnormal Display Temperature Popup status
     *
     * @return Abnormal Display Temperature Popup status
     */
    EDisplayTempPopupStatus getAbnormalDisplayTempPopupStatus();
}
