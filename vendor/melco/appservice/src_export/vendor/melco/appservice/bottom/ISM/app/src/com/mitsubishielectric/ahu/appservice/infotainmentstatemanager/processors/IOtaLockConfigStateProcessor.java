/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;

/** Processes OTA lock state, read from Config on AppStart */
public interface IOtaLockConfigStateProcessor {
    /**
     * Method to be called when OTA lock state is received from VPS listener
     *
     * @param state, new OTA lock state
     */
    void onOtaLockConfigProviderNotification(EOtaLockState state);
}
