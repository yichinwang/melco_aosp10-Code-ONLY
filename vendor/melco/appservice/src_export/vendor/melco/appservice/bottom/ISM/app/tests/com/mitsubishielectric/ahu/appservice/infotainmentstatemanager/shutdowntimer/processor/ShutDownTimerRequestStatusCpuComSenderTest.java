/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.shutdowntimer.processor;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EShutDownTimerRequest;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ShutDownTimerRequestStatusCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class ShutDownTimerRequestStatusCpuComSenderTest {
    private final ICpuComSender mMockCpuComSender = mock(ICpuComSender.class);
    private final ICpuCommandFactory mMockCpuCommandFactory = mock(ICpuCommandFactory.class);

    private ShutDownTimerRequestStatusCpuComSender mShutDownTimerRequestStatusCpuComSender;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mShutDownTimerRequestStatusCpuComSender =
                new ShutDownTimerRequestStatusCpuComSender(
                        mMockCpuComSender, mMockCpuCommandFactory);
    }

    @Test
    public void onEShutDownTimerRequestStatusChangedNoWaitSuccess() {
        ArgumentCaptor<CpuCommand> argument = ArgumentCaptor.forClass(CpuCommand.class);

        ShutDownTimerRequestStatusCommand command =
                new ShutDownTimerRequestStatusCommand(EShutDownTimerRequest.NO_WAIT);

        when(mMockCpuCommandFactory.createShutDownTimerRequestStatusCommand(
                        EShutDownTimerRequest.NO_WAIT))
                .thenReturn(command);

        mShutDownTimerRequestStatusCpuComSender.onShutDownTimerRequestStatusChanged(
                EShutDownTimerRequest.NO_WAIT);
        verify(mMockCpuComSender, times(1)).sendCommand(argument.capture());
        Assert.assertEquals(EShutDownTimerRequest.NO_WAIT.ordinal(), argument.getValue().data[2]);
    }

    @Test
    public void onEShutDownTimerRequestStatusChangedWaitRequiredSuccess() {
        ArgumentCaptor<CpuCommand> argument = ArgumentCaptor.forClass(CpuCommand.class);

        ShutDownTimerRequestStatusCommand command =
                new ShutDownTimerRequestStatusCommand(EShutDownTimerRequest.WAIT_REQUIRED);

        when(mMockCpuCommandFactory.createShutDownTimerRequestStatusCommand(
                        EShutDownTimerRequest.WAIT_REQUIRED))
                .thenReturn(command);

        mShutDownTimerRequestStatusCpuComSender.onShutDownTimerRequestStatusChanged(
                EShutDownTimerRequest.WAIT_REQUIRED);
        verify(mMockCpuComSender, times(1)).sendCommand(argument.capture());
        Assert.assertEquals(
                EShutDownTimerRequest.WAIT_REQUIRED.ordinal(), argument.getValue().data[2]);
    }
}
