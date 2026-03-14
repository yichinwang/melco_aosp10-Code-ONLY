/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.condition;

import android.os.SystemClock;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ SystemClock.class})
public class StopWatchTest {
    StopWatch spyStopWatch;

    @Before
    public void setUp() {
        PowerMockito.mockStatic(SystemClock.class);
        when(SystemClock.uptimeMillis()).thenReturn(0L);
        StopWatch mStopWatch = new StopWatch();
        spyStopWatch = Mockito.spy(mStopWatch);
    }

    @Test
    public void start() {
      spyStopWatch.start();
        Mockito.verify(spyStopWatch).start();
    }

    @Test
    public void stop() {
        spyStopWatch.start();
        spyStopWatch.stop();
        Mockito.verify(spyStopWatch).stop();
    }

    @Test
    public void getElapsedTime() {
        spyStopWatch.start();
        spyStopWatch.getElapsedTime();
        Mockito.verify(spyStopWatch).getElapsedTime();
    }
}
