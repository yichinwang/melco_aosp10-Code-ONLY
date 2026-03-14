/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.timer;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class TimerTest {
    private final long mTimeoutMs = 50;
    private final long mHalfTimeoutMs = mTimeoutMs / 2;
    private final long mDoubleTimeoutMs = mTimeoutMs * 2;

    @Mock private ITimerEventListener mTimerEventListenerMock;

    private final ScheduledExecutorService mScheduledExecutorService =
            new ScheduledThreadPoolExecutor(1);

    private Timer mTimer;

    @Before
    public void setup() {
        mTimer =
                new Timer(
                        mTimeoutMs,
                        TimeUnit.MILLISECONDS,
                        mScheduledExecutorService,
                        mTimerEventListenerMock);
    }

    @Test
    public void start() throws InterruptedException {
        mTimer.start();
        Thread.sleep(mDoubleTimeoutMs);
        verify(mTimerEventListenerMock).onTimeout();
    }

    @Test
    public void startRunningTimer() throws InterruptedException {
        mTimer.start();
        mTimer.start();
        Thread.sleep(mDoubleTimeoutMs);
        verify(mTimerEventListenerMock, times(1)).onTimeout();
    }

    @Test
    public void startStoppedTimer() throws InterruptedException {
        mTimer.start();
        mTimer.stop();
        mTimer.start();
        Thread.sleep(mDoubleTimeoutMs);
        verify(mTimerEventListenerMock, times(1)).onTimeout();
    }

    @Test
    public void reset() throws InterruptedException {
        mTimer.start();
        Thread.sleep(mHalfTimeoutMs);
        mTimer.reset();
        Thread.sleep(mHalfTimeoutMs);
        verify(mTimerEventListenerMock, times(0)).onTimeout();
        Thread.sleep(mTimeoutMs);
        verify(mTimerEventListenerMock, times(1)).onTimeout();
    }

    @Test
    public void resetStoppedTimerTimer() throws InterruptedException {
        mTimer.start();
        mTimer.stop();
        mTimer.reset();
        Thread.sleep(mDoubleTimeoutMs);
        verify(mTimerEventListenerMock, times(1)).onTimeout();
    }

    @Test
    public void resetNotStartedTimer() throws InterruptedException {
        mTimer.reset();
        Thread.sleep(mDoubleTimeoutMs);
        verify(mTimerEventListenerMock, times(1)).onTimeout();
    }

    @Test
    public void stop() throws InterruptedException {
        mTimer.start();
        mTimer.stop();
        Thread.sleep(mDoubleTimeoutMs);
        verify(mTimerEventListenerMock, times(0)).onTimeout();
    }

    @Test
    public void stopNotStartedTimer() throws InterruptedException {
        mTimer.stop();
        mTimer.start();
        Thread.sleep(mDoubleTimeoutMs);
        verify(mTimerEventListenerMock, times(1)).onTimeout();
    }
}
