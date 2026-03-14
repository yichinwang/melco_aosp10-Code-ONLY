/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.timercontroller;

import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;

public class OneTimeTimerTest {

    private ScheduledThreadPoolExecutor mScheduledThreadPoolExecutorMock = mock(
            ScheduledThreadPoolExecutor.class);
    private Runnable mRunnableMock = mock(Runnable.class);
    private ScheduledFuture mScheduledFutureMock = mock(ScheduledFuture.class);

    private final long mPeriod = 100;
    private final TimeUnit mTimeUnit = TimeUnit.DAYS;

    private OneTimeTimer mOneTimeTimer;

    public OneTimeTimerTest() {
        mOneTimeTimer = new OneTimeTimer(mScheduledThreadPoolExecutorMock)
                .execute(mRunnableMock).after(mPeriod, mTimeUnit);
        when(mScheduledThreadPoolExecutorMock.schedule(
                (Runnable) any(), eq(mPeriod), eq(mTimeUnit))).thenReturn(mScheduledFutureMock);
    }

    @Test (expected = NullPointerException.class)
    public void createInstanceWithNullArg0() {
        new OneTimeTimer(null);
    }

    @Test (expected = NullPointerException.class)
    public void setExecuteWithNullPointer() {
        mOneTimeTimer.execute(null);
    }

    @Test
    public void startOnce() {
        mOneTimeTimer.start();

        verify(mScheduledThreadPoolExecutorMock, times(1)).schedule(
                (Runnable) any(), eq(mPeriod), eq(mTimeUnit));
    }

    @Test
    public void startTwice() {
        mOneTimeTimer.start();
        mOneTimeTimer.start();

        verify(mScheduledThreadPoolExecutorMock, times(1)).schedule(
                (Runnable) any(), eq(mPeriod), eq(mTimeUnit));
    }

    @Test
    public void cancelBeforeStart() {
        mOneTimeTimer.cancel();
        verifyZeroInteractions(mScheduledThreadPoolExecutorMock, mRunnableMock, mScheduledFutureMock);
    }

    @Test
    public void cancelAfterStart() {
        mOneTimeTimer.start();
        mOneTimeTimer.cancel();

        verify(mScheduledFutureMock, times(1)).cancel(false);
    }

    @Test
    public void cancelTwiceAfterStart() {
        mOneTimeTimer.start();
        mOneTimeTimer.cancel();
        mOneTimeTimer.cancel();

        verify(mScheduledFutureMock, times(1)).cancel(false);
    }

    @Test
    public void finishHandlerWrapper() {
        ArgumentCaptor<Runnable> runnableArg = ArgumentCaptor.forClass(Runnable.class);

        mOneTimeTimer.start();
        verify(mScheduledThreadPoolExecutorMock, times(1)).schedule(
                runnableArg.capture(), eq(mPeriod), eq(mTimeUnit));

        runnableArg.getValue().run();
        verify(mRunnableMock, times(1)).run();
    }

}
