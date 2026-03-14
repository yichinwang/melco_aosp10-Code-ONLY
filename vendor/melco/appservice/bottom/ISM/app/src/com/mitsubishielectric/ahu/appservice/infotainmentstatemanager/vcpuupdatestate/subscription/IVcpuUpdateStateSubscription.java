/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuupdatestate.subscription;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EVcpuUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IVcpuUpdateStateListener;

public interface IVcpuUpdateStateSubscription {

    /**
     * Returns current V-CPU update state
     *
     * @return EVcpuUpdateState
     */
    EVcpuUpdateState getVcpuUpdateState();

    /**
     * Subscribes listener for V-CPU update state changes and notifies current V-CPU update state to
     * the listener
     *
     * @param vcpuUpdateStateListener listener
     */
    void subscribeVcpuUpdateState(IVcpuUpdateStateListener vcpuUpdateStateListener);

    /**
     * Subscribes listener for V-CPU update state changes without notifying current V-CPU update
     * state
     *
     * @param vcpuUpdateStateListener listener
     */
    void subscribeVcpuUpdateStateWoNotification(IVcpuUpdateStateListener vcpuUpdateStateListener);

    /**
     * Unsubscribes listener for V-CPU update state changes
     *
     * @param vcpuUpdateStateListener listener
     */
    void unsubscribeVcpuUpdateState(IVcpuUpdateStateListener vcpuUpdateStateListener);
}
