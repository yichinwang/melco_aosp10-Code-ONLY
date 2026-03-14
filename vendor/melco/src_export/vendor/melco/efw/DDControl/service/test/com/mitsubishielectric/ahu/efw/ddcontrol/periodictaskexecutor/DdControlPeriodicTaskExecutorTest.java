/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.periodictaskexecutor;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.reflect.Whitebox;

@RunWith(MockitoJUnitRunner.class)
public class DdControlPeriodicTaskExecutorTest {
    @Mock private Runnable mRunnableMock;

    @Mock private ScheduledFuture mScheduledFuture;

    private DdControlPeriodicTaskExecutor mDdControlPeriodicTaskExecutor =
            new DdControlPeriodicTaskExecutor(new ScheduledThreadPoolExecutor(1));

    @Test
    public void start() throws InterruptedException {
        // given
        final long givenPeriodMilliseconds = 1;

        // when
        mDdControlPeriodicTaskExecutor.start(mRunnableMock, givenPeriodMilliseconds);

        // then
        Thread.sleep(givenPeriodMilliseconds * 1000);
        verify(mRunnableMock, atLeastOnce()).run();
    }

    @Test
    public void startReturnValue() {
        // given
        final long givenPeriodMilliseconds = 1;

        // when
        mDdControlPeriodicTaskExecutor.start(mRunnableMock, givenPeriodMilliseconds);

        // then
        assertEquals(
                false,
                mDdControlPeriodicTaskExecutor.start(mRunnableMock, givenPeriodMilliseconds));
    }

    @Test
    public void stop() throws InterruptedException {
        // given
        final long givenPeriodMilliseconds = 1;

        mDdControlPeriodicTaskExecutor.start(mRunnableMock, givenPeriodMilliseconds);
        mDdControlPeriodicTaskExecutor.stop();

        int givenInvocationTimes = Mockito.mockingDetails(mRunnableMock).getInvocations().size();

        // when
        Thread.sleep(givenPeriodMilliseconds * 1000);

        // then
        verify(mRunnableMock, times(givenInvocationTimes)).run();
    }

    @Test
    public void stopReturnValue() {
        // given
        final long givenPeriodMilliseconds = 1;

        mDdControlPeriodicTaskExecutor.start(mRunnableMock, givenPeriodMilliseconds);

        // when
        mDdControlPeriodicTaskExecutor.stop();

        // then
        assertEquals(false, mDdControlPeriodicTaskExecutor.stop());
    }

    @Test
    public void stopCancelCalledTest() {
        final long givenPeriodMilliseconds = 1;
        mDdControlPeriodicTaskExecutor.start(mRunnableMock, givenPeriodMilliseconds);

        when(mScheduledFuture.cancel(false)).thenReturn(false);
        Whitebox.setInternalState(
                mDdControlPeriodicTaskExecutor, ScheduledFuture.class, mScheduledFuture);

        mDdControlPeriodicTaskExecutor.stop();
        verify(mScheduledFuture, times(1)).cancel(false);
    }
}
