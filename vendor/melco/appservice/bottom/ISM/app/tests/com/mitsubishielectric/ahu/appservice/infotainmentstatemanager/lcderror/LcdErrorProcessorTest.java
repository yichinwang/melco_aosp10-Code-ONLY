package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.lcderror;

import static org.junit.Assert.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.internal.verification.VerificationModeFactory.times;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.LcdErrorBacklightRequestCommand;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ShutdownRequestCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class LcdErrorProcessorTest {
    @Mock ICpuComSender mCpuComSenderMock;
    @Mock ICpuCommandFactory mCpuComFactoryMock;
    @Mock LcdErrorLogger mLcdErrorLoggerMock;
    LcdErrorProcessor mUut;

    @Before
    public void init() {
        mUut = new LcdErrorProcessor(mCpuComSenderMock, mCpuComFactoryMock, mLcdErrorLoggerMock);
    }

    @Test(expected = NullPointerException.class)
    public void testCpuComSenderNull() {
        LcdErrorProcessor uut =
                new LcdErrorProcessor(null, mCpuComFactoryMock, mLcdErrorLoggerMock);
    }

    @Test(expected = NullPointerException.class)
    public void testCpuComFactoryNull() {
        LcdErrorProcessor uut = new LcdErrorProcessor(mCpuComSenderMock, null, mLcdErrorLoggerMock);
    }

    @Test
    public void testNormalFlowLcdErrorFlagIsOff() {
        CpuCommand lcdErrorCommand = new LcdErrorBacklightRequestCommand();
        CpuCommand shutdownCommand = new ShutdownRequestCommand(true);
        when(mCpuComFactoryMock.createLcdErrorBacklightRequestCommand())
                .thenReturn(lcdErrorCommand);
        when(mCpuComFactoryMock.createShutdownRequestCommand(true)).thenReturn(shutdownCommand);

        mUut.onLcdError();

        verify(mCpuComFactoryMock, times(1)).createLcdErrorBacklightRequestCommand();
        verify(mCpuComFactoryMock, times(1)).createShutdownRequestCommand(true);
        verify(mCpuComSenderMock, times(1)).sendCommand(lcdErrorCommand);
        verify(mCpuComSenderMock, times(1)).sendCommand(shutdownCommand);
    }

    @Test
    public void testNormalFlowLcdErrorFlagIsOn() {
        CpuCommand lcdErrorCommand = new LcdErrorBacklightRequestCommand();
        CpuCommand shutdownCommand = new ShutdownRequestCommand(true);
        when(mCpuComFactoryMock.createLcdErrorBacklightRequestCommand())
                .thenReturn(lcdErrorCommand);
        when(mCpuComFactoryMock.createShutdownRequestCommand(true)).thenReturn(shutdownCommand);

        mUut.onLcdError();
        mUut.onLcdError();

        verify(mCpuComSenderMock, times(2)).sendCommand(lcdErrorCommand);
        verify(mCpuComSenderMock, times(1)).sendCommand(shutdownCommand);
    }

    @Test
    public void testLcdErrorFlagAfterSuspend() {
        CpuCommand lcdErrorCommand = new LcdErrorBacklightRequestCommand();
        CpuCommand shutdownCommand = new ShutdownRequestCommand(true);
        when(mCpuComFactoryMock.createLcdErrorBacklightRequestCommand())
                .thenReturn(lcdErrorCommand);
        when(mCpuComFactoryMock.createShutdownRequestCommand(true)).thenReturn(shutdownCommand);
        mUut.onAppStart();
        mUut.onLcdError();
        mUut.onAppStop();
        mUut.onAppRestart();
        mUut.onAppResume();
        mUut.onLcdError();

        verify(mCpuComSenderMock, times(2)).sendCommand(lcdErrorCommand);
        verify(mCpuComSenderMock, times(1)).sendCommand(shutdownCommand);
    }

    @Test
    public void testLcdErrorFlagReset() {
        CpuCommand lcdErrorCommand = new LcdErrorBacklightRequestCommand();
        CpuCommand shutdownCommand = new ShutdownRequestCommand(true);
        when(mCpuComFactoryMock.createLcdErrorBacklightRequestCommand())
                .thenReturn(lcdErrorCommand);
        when(mCpuComFactoryMock.createShutdownRequestCommand(true)).thenReturn(shutdownCommand);
        mUut.onAppStart();
        mUut.onLcdError();
        mUut.onAppStop();
        mUut.onAppRestart();
        mUut.onAppResume();
        mUut.onAppStop();
        mUut.onAppRestart();
        mUut.onAppResume();
        mUut.onLcdError();

        verify(mCpuComSenderMock, times(2)).sendCommand(lcdErrorCommand);
        verify(mCpuComSenderMock, times(2)).sendCommand(shutdownCommand);
    }

    @Test
    public void testLcdErrorFlagResetNotHappened() {
        CpuCommand lcdErrorCommand = new LcdErrorBacklightRequestCommand();
        CpuCommand shutdownCommand = new ShutdownRequestCommand(true);
        when(mCpuComFactoryMock.createLcdErrorBacklightRequestCommand())
                .thenReturn(lcdErrorCommand);
        when(mCpuComFactoryMock.createShutdownRequestCommand(true)).thenReturn(shutdownCommand);
        mUut.onAppStart();
        mUut.onLcdError();
        mUut.onAppStop();
        mUut.onAppRestart();
        mUut.onAppResume();
        mUut.onLcdError();
        mUut.onAppStop();
        mUut.onAppRestart();
        mUut.onAppResume();
        mUut.onLcdError();

        verify(mCpuComSenderMock, times(3)).sendCommand(lcdErrorCommand);
        verify(mCpuComSenderMock, times(1)).sendCommand(shutdownCommand);
    }
}
