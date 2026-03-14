/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.motastatus.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EMotaUpdateStatus;

/** Notification interface to inform internal subscribers on MOTA status changes */
public interface IMotaStatusProcessorListener {
    /**
     * Notifies listeners about second MOTA status change
     *
     * @param motaUpdateStatus MOTA status enum
     */
    void onMotaStatusChanged(EMotaUpdateStatus motaUpdateStatus);
}
