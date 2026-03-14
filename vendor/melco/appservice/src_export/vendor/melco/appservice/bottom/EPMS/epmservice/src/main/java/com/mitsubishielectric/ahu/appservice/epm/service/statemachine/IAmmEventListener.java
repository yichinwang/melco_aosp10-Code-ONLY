/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine;

/** IAnnEventListener an interface to notify AMM events */
public interface IAmmEventListener {
    /** Notifies start stream event */
    void onStartStream();

    /** Notifies stop stream event */
    void onStopStream();
}
