/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.shutdowntimer.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EShutDownTimerRequest;

/** Notification interface to inform internal subscribers on ShutDownTimerRequest changes */
public interface IShutDownTimerRequestStatusProcessorListener {
    /* Notifies listeners about shut down timer request status change */
    void onShutDownTimerRequestStatusChanged(EShutDownTimerRequest shutDownTimerRequestStatus);
}
