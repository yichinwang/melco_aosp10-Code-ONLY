/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.rearcamera.subsciption;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IRearCameraDisplayStateListener;

public interface IRearCameraDisplayStateSubscription {

    /* Returns current RearCameraDisplay state */
    ERearCameraDisplayState getRearCameraDisplayState();

    /* Adds a subscriber and notifies it about current state */
    void subscribeRearCameraDisplayState(IRearCameraDisplayStateListener listener);

    /* Adds a subscriber without notifying it about current state */
    void subscribeRearCameraDisplayStateWoNotification(IRearCameraDisplayStateListener listener);

    /* Removes subscriber */
    void unsubscribeRearCameraDisplayState(IRearCameraDisplayStateListener listener);
}
