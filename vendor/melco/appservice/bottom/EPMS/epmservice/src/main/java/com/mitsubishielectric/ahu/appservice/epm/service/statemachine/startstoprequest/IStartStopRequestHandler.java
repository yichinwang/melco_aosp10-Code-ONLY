/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest;

/** IStartStopRequestHandler interface must be used for start stream event */
public interface IStartStopRequestHandler {
    /** Call on start stream */
    void startStream();

    /** Call on stop stream */
    void stopStream();
}
