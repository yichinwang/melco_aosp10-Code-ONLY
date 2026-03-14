package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.locationcontrol.storage;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.locationcontrol.ELocationState;

/** Provides interface for storing location state to abstract storage. */
public interface ILocationConfigProvider {

    /**
     * Load location state from abstract storage. Can be undefined if value is absent in storage.
     *
     * @return state, saved in persistent storage.
     */
    ELocationState loadLocationState();

    /**
     * Save location to abstract persistent storage. Throws IllegalArgumentException if parameter
     * value is not allowed.
     *
     * @param state - location state. Allowed values are ENABLED and DISABLED.
     */
    void saveLocationState(ELocationState state);
}
