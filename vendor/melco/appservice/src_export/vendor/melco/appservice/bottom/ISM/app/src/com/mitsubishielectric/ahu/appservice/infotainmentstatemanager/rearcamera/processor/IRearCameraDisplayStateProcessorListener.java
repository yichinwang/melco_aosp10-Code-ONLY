/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.rearcamera.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;

public interface IRearCameraDisplayStateProcessorListener {

    /* Notifies listeners about rear camera call state change */
    void onRearCameraDisplayStateChanged(ERearCameraDisplayState callState);
}
