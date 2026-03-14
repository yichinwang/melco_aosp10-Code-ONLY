/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IShutdownAnimationProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.io.InvalidObjectException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class ShutdownAnimationReceiverTest {
    private IShutdownAnimationProcessor mMockShutdownAnimationProcessor =
            mock(IShutdownAnimationProcessor.class);

    private ShutdownAnimationReceiver mShutdownAnimationReceiver =
            new ShutdownAnimationReceiver(mMockShutdownAnimationProcessor);

    private CpuCommand displayRequest = new CpuCommand(0x71, 0x0B, new byte[] {});
    private CpuCommand cancelDisplayRequest = new CpuCommand(0x71, 0x0C, new byte[] {});

    @Before
    public void setUp() {
        mockStatic(MLog.class);
    }

    @Test(expected = NullPointerException.class)
    public void createWithIShutdownAnimationProcessorNull() {
        new ShutdownAnimationReceiver(null);
    }

    @Test
    public void notifyDisplayRequest() throws InvalidObjectException {
        mShutdownAnimationReceiver.notify(displayRequest);

        verify(mMockShutdownAnimationProcessor, times(1)).onShutdownAnimationRequest();
    }

    @Test
    public void notifyCancelDisplayRequest() throws InvalidObjectException {
        mShutdownAnimationReceiver.notify(cancelDisplayRequest);

        verify(mMockShutdownAnimationProcessor, times(1)).onShutdownAnimationCancel();
    }

    @Test
    public void notifyWithInvalidCmd() throws InvalidObjectException {
        CpuCommand invalidCommand = new CpuCommand(0x00, 0x0B, new byte[] {});
        mShutdownAnimationReceiver.notify(invalidCommand);

        verifyZeroInteractions(mMockShutdownAnimationProcessor);
    }

    @Test
    public void notifyWithInvalidSubCmd() throws InvalidObjectException {
        CpuCommand invalidCommand = new CpuCommand(0x71, 0x00, new byte[] {});
        mShutdownAnimationReceiver.notify(invalidCommand);

        verifyZeroInteractions(mMockShutdownAnimationProcessor);
    }
}
