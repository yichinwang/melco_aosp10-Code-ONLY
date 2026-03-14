/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest;

import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.epm.service.amm.EStartStopStreamResult;
import com.mitsubishielectric.ahu.appservice.epm.service.amm.IStartStopStreamResultNotifier;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class StartStopRequestHandlerUsbDisconnectedTest {
    @Mock private IStartStopStreamResultNotifier mStartStopStreamResultNotifierMock;

    @InjectMocks
    private StartStopRequestHandlerUsbDisconnected mUutStartStopRequestHandlerUsbDisconnected;

    @Test(expected = NullPointerException.class)
    public void constructorWithNullEpmDaemon() {
        new StartStopRequestHandlerUsbDisconnected(null);
    }

    @Test
    public void startStream() {
        mUutStartStopRequestHandlerUsbDisconnected.startStream();

        verify(mStartStopStreamResultNotifierMock)
                .notifyStartResult(EStartStopStreamResult.USB_DISCONNECTED);
    }

    @Test
    public void stopStream() {
        mUutStartStopRequestHandlerUsbDisconnected.stopStream();

        verify(mStartStopStreamResultNotifierMock)
                .notifyStopResult(EStartStopStreamResult.USB_DISCONNECTED);
    }
}
