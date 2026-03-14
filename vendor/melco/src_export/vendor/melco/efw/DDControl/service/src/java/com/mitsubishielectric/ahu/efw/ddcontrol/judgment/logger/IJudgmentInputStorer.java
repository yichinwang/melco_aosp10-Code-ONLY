/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.judgment.logger;

import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.EParkingState;

/**
 * This interface is intended to be used for storing information upon which judgment is performed
 */
public interface IJudgmentInputStorer {
    /**
     * Upon getting updates from V-CPU on vehicle speed changes this method should be called
     *
     * @param speed int 0 - 5120, 5121 for unknown value
     */
    void onSpeedChanged(int speed);
    /**
     * Upon getting updates from V-CPU on vehicle speed changes this method should be called
     *
     * @param parkingState enum, ON or OFF
     */
    void onParkingStateChanged(EParkingState parkingState);
    /**
     * This method should be called when still not receiving any updates from V-CPU for more than
     * specified time.
     *
     * @param timeoutValue time ago last V-CPU update in millis
     */
    void onCpuComTimeoutStillExpired(long timeoutValue);
    /**
     * This method should be called when start not receiving any updates from V-CPU for more than
     * specified time. Should be called first
     *
     * @param time current time since boot in millis
     */
    void onCpuComTimeoutStartExpired(long timeoutValue, long time);
    /**
     * This method should be called after {@link #onCpuComTimeoutStartExpired(long, long)} when
     * start receiving any updates from V-CPU after timeout expired.
     *
     * @param time current time since boot in millis
     */
    void onCpuComTimeoutFinishExpired(long time);
}
