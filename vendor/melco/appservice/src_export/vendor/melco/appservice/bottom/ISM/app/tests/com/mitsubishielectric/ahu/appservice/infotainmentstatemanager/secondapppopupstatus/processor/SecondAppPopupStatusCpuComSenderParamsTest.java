/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.secondapppopupstatus.processor;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESecondAppPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.SecondAppPopupStatusCommand;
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
public class SecondAppPopupStatusCpuComSenderParamsTest {
    private final ICpuComSender mMockCpuComSender = mock(ICpuComSender.class);
    private final ICpuCommandFactory mMockCpuCommandFactory = mock(ICpuCommandFactory.class);

    private SecondAppPopupStatusCpuComSender mSecondAppPopupStatusCpuComSender;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        mSecondAppPopupStatusCpuComSender =
                new SecondAppPopupStatusCpuComSender(mMockCpuComSender, mMockCpuCommandFactory);
    }

    @Test
    public void onSecondAppPopupStatusChangedInactive() {
        ArgumentCaptor<CpuCommand> argument = ArgumentCaptor.forClass(CpuCommand.class);
        SecondAppPopupStatusCommand command =
                new SecondAppPopupStatusCommand(ESecondAppPopupStatus.INACTIVE);
        when(mMockCpuCommandFactory.createSecondAppPopupStatusCommand(
                        ESecondAppPopupStatus.INACTIVE))
                .thenReturn(command);
        mSecondAppPopupStatusCpuComSender.onSecondAppPopupStatusChanged(
                ESecondAppPopupStatus.INACTIVE);
        verify(mMockCpuComSender, times(1)).sendCommand(argument.capture());

        Assert.assertEquals(ESecondAppPopupStatus.INACTIVE.ordinal(), argument.getValue().data[2]);
    }

    @Test
    public void onSecondAppPopupStatusChangedPending() {
        ArgumentCaptor<CpuCommand> argument = ArgumentCaptor.forClass(CpuCommand.class);
        SecondAppPopupStatusCommand command =
                new SecondAppPopupStatusCommand(ESecondAppPopupStatus.PENDING);
        when(mMockCpuCommandFactory.createSecondAppPopupStatusCommand(
                        ESecondAppPopupStatus.PENDING))
                .thenReturn(command);
        mSecondAppPopupStatusCpuComSender.onSecondAppPopupStatusChanged(
                ESecondAppPopupStatus.PENDING);
        verify(mMockCpuComSender, times(1)).sendCommand(argument.capture());

        Assert.assertEquals(ESecondAppPopupStatus.PENDING.ordinal(), argument.getValue().data[2]);
    }

    @Test
    public void onSecondAppPopupStatusChangedDisplay() {
        ArgumentCaptor<CpuCommand> argument = ArgumentCaptor.forClass(CpuCommand.class);
        SecondAppPopupStatusCommand command =
                new SecondAppPopupStatusCommand(ESecondAppPopupStatus.DISPLAY);
        when(mMockCpuCommandFactory.createSecondAppPopupStatusCommand(
                        ESecondAppPopupStatus.DISPLAY))
                .thenReturn(command);
        mSecondAppPopupStatusCpuComSender.onSecondAppPopupStatusChanged(
                ESecondAppPopupStatus.DISPLAY);
        verify(mMockCpuComSender, times(1)).sendCommand(argument.capture());

        Assert.assertEquals(ESecondAppPopupStatus.DISPLAY.ordinal(), argument.getValue().data[2]);
    }
}
