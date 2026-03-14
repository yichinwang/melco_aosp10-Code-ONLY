package com.mitsubishielectric.ahu.efw.ddcontrol.ddctest;

public interface TimerTickProcessorInterface {
    /**
     * This is a callback to TimerTask implementation. It's main purpose is to periodically achieve
     * timestamp updates.
     *
     * @param ticks - timestamp, milliseconds.
     */
    void onTimerTick(long ticks);
}
