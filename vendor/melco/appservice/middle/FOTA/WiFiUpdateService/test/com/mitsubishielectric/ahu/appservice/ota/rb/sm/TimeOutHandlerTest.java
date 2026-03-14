/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import android.os.Handler;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@RunWith(PowerMockRunner.class)
@PrepareForTest({Handler.class, FOTAStateMachine.class})
public class TimeOutHandlerTest {
    @Mock private FOTAStateMachine mockFotaStateMachine;
    @Mock private Handler mockHandler;
    @Captor private ArgumentCaptor<Runnable> captorCancelEvent;
    private TimeOutHandler mTimeOutHandler;

    @Before
    public void setUp() {
        mTimeOutHandler = new TimeOutHandler(mockFotaStateMachine, 1L, TimeUnit.SECONDS);
    }

    @Test
    public void start() throws Exception {
        when(mockFotaStateMachine.getHandler()).thenReturn(mockHandler);
        mTimeOutHandler.start();
        verify(mockFotaStateMachine).getHandler();
        verify(mockHandler).postDelayed(captorCancelEvent.capture(), eq(1_000L));
        assertNotNull(captorCancelEvent.getValue());
        // emulate timeout
        captorCancelEvent.getValue().run();
    }

    @Test
    public void stop() {
        when(mockFotaStateMachine.getHandler()).thenReturn(mockHandler);
        doNothing().when(mockHandler).removeCallbacks(captorCancelEvent.capture());
        mTimeOutHandler.stop();
        verify(mockHandler).removeCallbacks(captorCancelEvent.getValue());
    }

    @Test
    public void getStateMachine() {
        // it's getter, needed just for coverage
        assertNotNull(mTimeOutHandler.getStateMachine());
    }

    @Test
    public void onTimeOut() {
        // empty method, needed just for coverage
        mTimeOutHandler.onTimeOut();
    }
}
