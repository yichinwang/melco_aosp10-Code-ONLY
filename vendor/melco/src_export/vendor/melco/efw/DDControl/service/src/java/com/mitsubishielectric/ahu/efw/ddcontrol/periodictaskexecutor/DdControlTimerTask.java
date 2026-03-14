/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.periodictaskexecutor;

import static android.os.SystemClock.uptimeMillis;

import java.util.TimerTask;

/**
 * This class provides callback for periodical timer calls. It's main purpose is to periodically
 * provide timestamps for listener.
 */
public final class DdControlTimerTask extends TimerTask {
    private final TimerTickProcessorInterface mListener;

    public DdControlTimerTask(TimerTickProcessorInterface tickProcessor) {
        mListener = tickProcessor;
    }

    @Override
    public void run() {
        mListener.onTimerTick(uptimeMillis());
    }
}
