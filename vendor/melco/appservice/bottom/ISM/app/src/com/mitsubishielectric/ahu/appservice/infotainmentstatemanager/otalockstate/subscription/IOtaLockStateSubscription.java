/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.otalockstate.subscription;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IOtaLockStateListener;

public interface IOtaLockStateSubscription {

    /**
     * Returns current OTA lock state
     *
     * @return EOtaLockState
     */
    EOtaLockState getOtaLockState();

    /**
     * Subscribes listener for OTA lock state changes and notifies current OTA lock status to the
     * listener
     *
     * @param otaLockStateListener listener
     */
    void subscribeOtaLockState(IOtaLockStateListener otaLockStateListener);

    /**
     * Subscribes listener for OTA lock state changes without notifying current OTA Lock status
     *
     * @param otaLockStateListener listener
     */
    void subscribeOtaLockStateWoNotification(IOtaLockStateListener otaLockStateListener);

    /**
     * Unsubscribes listener for OTA lock state changes
     *
     * @param otaLockStateListener listener
     */
    void unsubscribeOtaLockState(IOtaLockStateListener otaLockStateListener);
}
