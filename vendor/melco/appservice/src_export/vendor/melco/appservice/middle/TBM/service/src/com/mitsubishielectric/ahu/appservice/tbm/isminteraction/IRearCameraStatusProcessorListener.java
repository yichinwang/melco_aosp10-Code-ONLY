/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.isminteraction;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;

/**
 * This interface provides internal subscription to Rear Camera display state updates
 */
public interface IRearCameraStatusProcessorListener {
    /**
     * Method to be called when Rear Camera display state changes
     * @param state {@link ERearCameraDisplayState}
     */
    void onRearCameraStatusChanged(ERearCameraDisplayState state);
}
