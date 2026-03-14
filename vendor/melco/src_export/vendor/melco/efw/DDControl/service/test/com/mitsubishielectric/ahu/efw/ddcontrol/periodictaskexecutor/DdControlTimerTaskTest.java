/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.periodictaskexecutor;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class DdControlTimerTaskTest {
    @Mock private TimerTickProcessorInterface mTimerTickProcessorInterface;

    private DdControlTimerTask mDdControlTimerTask;

    @Before
    public void setup() {
        mDdControlTimerTask = new DdControlTimerTask(mTimerTickProcessorInterface);
    }

    @Test
    public void runTest() {
        Mockito.doNothing().when(mTimerTickProcessorInterface).onTimerTick(Mockito.anyLong());
        mDdControlTimerTask.run();
        Mockito.verify(mTimerTickProcessorInterface, Mockito.times(1))
                .onTimerTick(Mockito.anyLong());
    }
}
