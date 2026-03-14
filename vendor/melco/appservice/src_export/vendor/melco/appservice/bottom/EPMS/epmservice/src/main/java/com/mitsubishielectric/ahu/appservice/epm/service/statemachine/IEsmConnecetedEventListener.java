/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine;

/** IEsmConnecetedEventListener an interface to notify service connected event */
public interface IEsmConnecetedEventListener {
    /** Notify service connected event */
    void onEsmConnected();
}
