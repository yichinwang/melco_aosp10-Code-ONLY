/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest;

import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.epm.service.epmd.IEpmDaemonAdapter;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class StartStopRequestHandlerNormalOperationTest {
    @Mock private IEpmDaemonAdapter mEpmDaemonAdapterMock;

    @InjectMocks
    private StartStopRequestHandlerNormalOperation mUutStartStopRequestHandlerNormalOperation;

    @Test(expected = NullPointerException.class)
    public void constructorWithNullEpmDaemon() {
        new StartStopRequestHandlerNormalOperation(null);
    }

    @Test
    public void startStream() {
        mUutStartStopRequestHandlerNormalOperation.startStream();

        verify(mEpmDaemonAdapterMock).startAudioStream();
    }

    @Test
    public void stopStream() {
        mUutStartStopRequestHandlerNormalOperation.stopStream();

        verify(mEpmDaemonAdapterMock).stopAudioStream();
    }
}
