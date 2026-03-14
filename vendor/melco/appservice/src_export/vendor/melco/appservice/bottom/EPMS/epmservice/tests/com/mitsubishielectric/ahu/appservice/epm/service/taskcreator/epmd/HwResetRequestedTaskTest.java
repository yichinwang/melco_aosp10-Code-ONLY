/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.epmd;

import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmdEventListener;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LinkStatusNotificationTask.class})
public class HwResetRequestedTaskTest {
    @Mock private IEpmdEventListener mEpmdEventListenerMock;

    private HwResetRequestedTask hwResetRequestedTask;

    @Before
    public void init() {
        hwResetRequestedTask = new HwResetRequestedTask(mEpmdEventListenerMock);
    }

    @Test
    public void run() throws Exception {
        hwResetRequestedTask.run();
        verify(mEpmdEventListenerMock).onHwResetRequested();
    }
}
