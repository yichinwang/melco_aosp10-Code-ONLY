/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;

/** Processes OTA lock state changing received from OTA/SWDL service */
public interface IOtaLockStateProcessor {
    /**
     * Method to be called when OTA lock state changes
     *
     * @param state, new OTA lock state
     */
    void onOtaLockStateNotification(EOtaLockState state);
}
