/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.periodictaskexecutor;

public interface TimerTickProcessorInterface {
    /**
     * This is a callback to TimerTask implementation. It's main purpose is to periodically achieve
     * timestamp updates.
     *
     * @param ticks - timestamp, milliseconds.
     */
    void onTimerTick(long ticks);
}
