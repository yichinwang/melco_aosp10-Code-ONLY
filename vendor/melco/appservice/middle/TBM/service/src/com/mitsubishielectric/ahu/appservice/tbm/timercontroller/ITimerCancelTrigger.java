/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.timercontroller;

/**
 * List of methods to trigger canceling of corresponding timer.
 */
public interface ITimerCancelTrigger {
    /**
     * Cancel timer corresponding to changing CallStatus to Loading.
     */
    void onCallStatusLoading();

    /**
     * Cancel timer corresponding to changing CallStatus to Dialing.
     */
    void onCallStatusDialing();

    /**
     * Cancel timer corresponding to changing CallStatus to Ended.
     */
    void onCallStatusEnded();

    /**
     * Cancel timer corresponding to changing CallStatus to Established.
     */
    void onCallStatusEstablished();

    /**
     * Cancel timer corresponding to changing CallStatus to Idle.
     */
    void onCallStatusIdle();
}
