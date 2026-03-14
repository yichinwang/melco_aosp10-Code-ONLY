/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.isminteraction;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IRearCameraDisplayStateListener;

/**
 * This interface purpose is to provide subscription to Rear Camera display state
 */
public interface IIsmRearCameraStatusSubscription {
    /**
     * Subscribe to Rear Camera display state change notifications
     * @param listener {@link IRearCameraDisplayStateListener}
     */
    void subscribeRearCameraStatus(IRearCameraDisplayStateListener listener);

    /**
     * Cancel subscription to Rear Camera display state change notifications
     * @param listener {@link IRearCameraDisplayStateListener}
     */
    void unsubscribeRearCameraStatus(IRearCameraDisplayStateListener listener);
}
