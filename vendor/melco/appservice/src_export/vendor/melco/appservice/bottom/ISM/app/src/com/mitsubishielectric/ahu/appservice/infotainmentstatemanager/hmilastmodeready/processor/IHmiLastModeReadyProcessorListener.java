/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmilastmodeready.processor;

/** Notification interface to inform internal subscribers on HMI last mode readiness */
public interface IHmiLastModeReadyProcessorListener {

    /* Notify listener about last mode readiness */
    void onHmiLastModeReady();
}
