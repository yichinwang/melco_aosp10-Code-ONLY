/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.epmd;

import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmdEventListener;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Runnable.class})
public class HealthCheckFailureTaskTest {
    @Mock private IEpmdEventListener mEpmdEventListenerMock;

    @InjectMocks private HealthCheckFailureTask mHealthCheckFailureTask;

    @Test
    public void run() {
        mHealthCheckFailureTask.run();

        verify(mEpmdEventListenerMock).onHealtCheckFailure();
    }
}
