/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.otalockstate.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;

public interface IOtaLockStateProcessorListener {
    /**
     * Method to be called when OTA lock state changes
     *
     * @param state, new OTA lock state
     */
    void onOtaLockStateChanged(EOtaLockState state);
}
