/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.epmd;

import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EStartupResult;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmdEventListener;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Runnable.class})
public class HealthCheckStartupResultTaskTest {
    @Mock private IEpmdEventListener mEpmdEventListenerMock;

    private HealthCheckStartupResultTask mHealthCheckStartupResultTask;

    @Test
    public void run() {
        mHealthCheckStartupResultTask =
                new HealthCheckStartupResultTask(
                        mEpmdEventListenerMock, EStartupResult.NO_ERROR_NORMAL_OPERATION, true);

        mHealthCheckStartupResultTask.run();

        verify(mEpmdEventListenerMock)
                .onCheckStartupResult(EStartupResult.NO_ERROR_NORMAL_OPERATION, true);
    }
}
