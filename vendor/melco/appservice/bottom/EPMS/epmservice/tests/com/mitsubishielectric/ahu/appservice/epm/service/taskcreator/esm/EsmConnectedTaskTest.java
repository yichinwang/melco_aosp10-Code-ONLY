/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.esm;

import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEsmConnecetedEventListener;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Runnable.class})
public class EsmConnectedTaskTest {
    @Mock private IEsmConnecetedEventListener mEsmConnecetedEventListenerMock;

    @InjectMocks private EsmConnectedTask mEsmConnectedTask;

    @Test
    public void run() {
        mEsmConnectedTask.run();

        verify(mEsmConnecetedEventListenerMock).onEsmConnected();
    }
}
