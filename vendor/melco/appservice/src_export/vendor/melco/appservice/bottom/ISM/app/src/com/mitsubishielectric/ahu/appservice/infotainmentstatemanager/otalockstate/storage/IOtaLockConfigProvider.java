package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.otalockstate.storage;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;

/** Provides interface for storing OTA lock state to abstract storage. */
public interface IOtaLockConfigProvider {

    /**
     * Load OTA lock state from abstract storage. Can be undefined if value is absent in storage.
     *
     * @return state, saved in persistent storage.
     */
    EOtaLockState loadOtaLockState();

    /**
     * Save OTA lock to abstract persistent storage. Throws IllegalArgumentException if parameter
     * value is not allowed.
     *
     * @param state - location state. Allowed values are OFF and ON.
     */
    void saveOtaLockState(EOtaLockState state);
}
