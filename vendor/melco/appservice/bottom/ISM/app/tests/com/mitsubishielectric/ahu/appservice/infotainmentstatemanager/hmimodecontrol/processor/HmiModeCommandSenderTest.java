/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESplashscreenState;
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
public class HmiModeCommandSenderTest {
    @Mock private ICpuComSender mMockCpuComSender;

    @Mock private ICpuCommandFactory mMockCpuCommandFactory;

    @Mock private CpuCommand mMockCommand;

    private HmiModeCommandSender mHmiModeCommandSender;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mHmiModeCommandSender = new HmiModeCommandSender(mMockCpuComSender, mMockCpuCommandFactory);
    }

    @Test(expected = NullPointerException.class)
    public void cpuComSenderIsNull() {
        new HmiModeCommandSender(null, mMockCpuCommandFactory);
    }

    @Test(expected = NullPointerException.class)
    public void cpuComFactoryIsNull() {
        new HmiModeCommandSender(mMockCpuComSender, null);
    }

    @Test
    public void sendBlackScreenOnCommand() {
        when(mMockCpuCommandFactory.createDisplayStateCommand(true)).thenReturn(mMockCommand);

        mHmiModeCommandSender.sendBlackScreenCommand(true);
        verify(mMockCpuComSender, times(1)).sendCommand(mMockCommand);
    }

    @Test
    public void sendBlackScreenOffCommand() {
        when(mMockCpuCommandFactory.createDisplayStateCommand(false)).thenReturn(mMockCommand);

        mHmiModeCommandSender.sendBlackScreenCommand(false);
        verify(mMockCpuComSender, times(1)).sendCommand(mMockCommand);
    }

    @Test
    public void sendShutdownAnimationOnCommand() {
        when(mMockCpuCommandFactory.createShutdownAnimationStateCommand(true))
                .thenReturn(mMockCommand);

        mHmiModeCommandSender.sendShutdownAnimationCommand(true);
        verify(mMockCpuComSender, times(1)).sendCommand(mMockCommand);
    }

    @Test
    public void sendShutdownAnimationOffCommand() {
        when(mMockCpuCommandFactory.createShutdownAnimationStateCommand(false))
                .thenReturn(mMockCommand);

        mHmiModeCommandSender.sendShutdownAnimationCommand(false);
        verify(mMockCpuComSender, times(1)).sendCommand(mMockCommand);
    }

    @Test
    public void sendSplashScreenCommand() {
        when(mMockCpuCommandFactory.createSplashscreenDisplayStateCommand(
                        ESplashscreenState.SPLASH_SCREEN_DISPLAYED))
                .thenReturn(mMockCommand);

        mHmiModeCommandSender.sendSplashScreenCommand();
        verify(mMockCpuComSender, times(1)).sendCommand(mMockCommand);
    }
}
