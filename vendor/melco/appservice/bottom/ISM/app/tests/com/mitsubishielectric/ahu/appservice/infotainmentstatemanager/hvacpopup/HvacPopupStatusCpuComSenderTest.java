/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hvacpopup;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EHvacPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.HvacPopupStatusCommand;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class HvacPopupStatusCpuComSenderTest {
    @Mock ICpuCommandFactory mCpuCommandFactoryMock;

    @Mock ICpuComSender mCpuCommandSenderMock;

    HvacPopupStatusCpuComSender mHvacPopupStatusCpuComSender;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        mHvacPopupStatusCpuComSender =
                new HvacPopupStatusCpuComSender(mCpuCommandFactoryMock, mCpuCommandSenderMock);
    }

    @Test(expected = NullPointerException.class)
    public void constructorWithNullFactory() {
        mHvacPopupStatusCpuComSender = new HvacPopupStatusCpuComSender(null, mCpuCommandSenderMock);
    }

    @Test(expected = NullPointerException.class)
    public void constructorWithNullSender() {
        mHvacPopupStatusCpuComSender =
                new HvacPopupStatusCpuComSender(mCpuCommandFactoryMock, null);
    }

    @Test
    public void onHvacPopupStatusNotificationWithShowStatus() {
        CpuCommand command = new HvacPopupStatusCommand(EHvacPopupStatus.SHOW);
        when(mCpuCommandFactoryMock.createHvacPopupStatusCommand(EHvacPopupStatus.SHOW))
                .thenReturn(command);

        mHvacPopupStatusCpuComSender.hvacPopupStatusNotification(EHvacPopupStatus.SHOW);

        verify(mCpuCommandFactoryMock, times(1))
                .createHvacPopupStatusCommand(EHvacPopupStatus.SHOW);
        verify(mCpuCommandSenderMock, times(1)).sendCommand(command);
    }

    @Test
    public void onHvacPopupStatusNotificationWithHideStatus() {
        CpuCommand command = new HvacPopupStatusCommand(EHvacPopupStatus.HIDE);
        when(mCpuCommandFactoryMock.createHvacPopupStatusCommand(EHvacPopupStatus.HIDE))
                .thenReturn(command);

        mHvacPopupStatusCpuComSender.hvacPopupStatusNotification(EHvacPopupStatus.HIDE);

        verify(mCpuCommandFactoryMock, times(1))
                .createHvacPopupStatusCommand(EHvacPopupStatus.HIDE);
        verify(mCpuCommandSenderMock, times(1)).sendCommand(command);
    }
}
