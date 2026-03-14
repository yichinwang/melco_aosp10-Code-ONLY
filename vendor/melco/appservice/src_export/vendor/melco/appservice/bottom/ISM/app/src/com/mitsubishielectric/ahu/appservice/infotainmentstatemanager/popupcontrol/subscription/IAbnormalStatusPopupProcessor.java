/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.popupcontrol.subscription;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EDisplayTempPopupStatus;

/** Interface for Abnormal Display Temperature Popup notifications control */
public interface IAbnormalStatusPopupProcessor {
    /**
     * method to be called when display abnormal temperature popup status changes
     *
     * @param status - Abnormal Display Temperature Popup status
     */
    void displayAbnormalTempPopupStatusChanged(EDisplayTempPopupStatus status);
}
