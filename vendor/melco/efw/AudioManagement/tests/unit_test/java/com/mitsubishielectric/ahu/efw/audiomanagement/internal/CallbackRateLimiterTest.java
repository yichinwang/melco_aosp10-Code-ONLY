package com.mitsubishielectric.ahu.efw.audiomanagement.internal;

import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.audiomanagement.internal.CallbackRateLimiter;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.concurrent.TimeUnit;

@RunWith(PowerMockRunner.class)
@PrepareForTest({DLog.class})
public class CallbackRateLimiterTest {
    private int mCallCount;

    CallbackRateLimiter mCallbackRateLimiter =
            new CallbackRateLimiter(500, () -> { mCallCount++; });

    @Mock
    DLog mDLog;

    @Before
    public void setUp() {
        mockStatic(DLog.class);
        when(DLog.getInstanceForAudModeSrv()).thenReturn(mDLog);
        mCallCount = 0;

    }

    @Test
    public void noCallTest() throws InterruptedException {
        mCallCount = 0;

        assertEquals(0, mCallCount);
        verifyNoMoreInteractions(mDLog);
    }

    @Test
    public void callOnceTest() throws InterruptedException {
        mCallCount = 0;

        mCallbackRateLimiter.call();

        Thread.sleep(300);
        assertEquals(0, mCallCount);
        Thread.sleep(500);
        assertEquals(1, mCallCount);

        verify(mDLog, times(1)).d(eq(DLog.LOG_ID_AUDIOMODESERVICE_2202));
        verify(mDLog, times(1)).d(eq(DLog.LOG_ID_AUDIOMODESERVICE_2203));
        verifyNoMoreInteractions(mDLog);
    }

    @Test
    public void callTwiceTest() throws InterruptedException {
        mCallCount = 0;

        mCallbackRateLimiter.call();
        Thread.sleep(300);
        mCallbackRateLimiter.call();

        Thread.sleep(300);
        assertEquals(0, mCallCount);
        Thread.sleep(500);
        assertEquals(1, mCallCount);

        verify(mDLog, times(2)).d(eq(DLog.LOG_ID_AUDIOMODESERVICE_2202));
        verify(mDLog, times(1)).d(eq(DLog.LOG_ID_AUDIOMODESERVICE_2203));
        verifyNoMoreInteractions(mDLog);
    }
}