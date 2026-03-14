/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.shutdowntimer.subscription;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EShutDownTimerRequest;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IShutDownTimerRequestListener;

/** Subscription interface for external subscribers to get ShutDownTimerRequest */
public interface IShutDownTimerRequestStatusSubscription {
    /**
     * Returns current second app popup status
     *
     * @return EShutDownTimerRequest
     */
    EShutDownTimerRequest getShutDownTimerRequestStatus();

    /**
     * Subscribes listener for shutdown timer request status changes and notifies current Shutdown
     * Timer request status to the listener
     *
     * @param shutDownTimerRequestListener listener
     */
    void subscribeShutDownTimerRequestStatus(
            IShutDownTimerRequestListener shutDownTimerRequestListener);

    /**
     * Subscribes listener for shutdown timer request status changes without notifying current
     * Shutdown Timer request status
     *
     * @param shutDownTimerRequestListener listener
     */
    void subscribeShutDownTimerRequestStatusWoNotification(
            IShutDownTimerRequestListener shutDownTimerRequestListener);

    /**
     * Unsubscribes listener for sshutdown timer request status changes
     *
     * @param shutDownTimerRequestListener listener
     */
    void unsubscribeShutDownTimerRequestStatus(
            IShutDownTimerRequestListener shutDownTimerRequestListener);
}
