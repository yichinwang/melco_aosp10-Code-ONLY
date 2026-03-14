/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.motastatus.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EMotaUpdateStatus;

/** Processes MOTA status changing received from TomTomNavi */
public interface IMotaStatusProcessor {
    /**
     * Method to be called when MOTA status changes
     *
     * @param status, new MOTA status
     */
    void onMotaStatusNotification(EMotaUpdateStatus status);
}
