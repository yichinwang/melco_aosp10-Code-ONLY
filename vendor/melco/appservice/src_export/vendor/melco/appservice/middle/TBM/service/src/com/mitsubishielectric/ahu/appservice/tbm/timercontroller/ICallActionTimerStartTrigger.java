/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.timercontroller;

/**
 * List of methods to start timer on corresponding CallAction event.
 */
public interface ICallActionTimerStartTrigger {
    /**
     * To be called when TBM sends CallAction Make notification.
     */
    void onCallActionMake();

    /**
     * To be called when TBM sends CallAction Start notification.
     */
    void onCallActionStart();

    /**
     * To be called when TBM sends CallAction Cancel notification.
     */
    void onCallActionCancel();

    /**
     * To be called when TBM sends CallAction Terminate notification.
     */
    void onCallActionTerminate();
}
