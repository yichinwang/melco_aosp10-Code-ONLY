/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.fotaupdatestate.processor;

import static org.mockito.ArgumentMatchers.notNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.EVcpuActivationType;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class FotaUpdateStateProcessorTest {
    private final ICpuComSender mockCpuComSender = mock(ICpuComSender.class);
    private final ICpuCommandFactory mockCpuCommandFactory = mock(ICpuCommandFactory.class);
    private final IFotaUpdateStateProcessorListener mockFotaUpdateStateProcessorListener =
            mock(IFotaUpdateStateProcessorListener.class);

    private FotaUpdateStateProcessor uut;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        uut = new FotaUpdateStateProcessor(mockCpuComSender, mockCpuCommandFactory);
        uut.addListener(mockFotaUpdateStateProcessorListener);
    }

    @Test(expected = NullPointerException.class)
    public void addListener() {
        uut.addListener(null);
    }

    @Test
    public void onFotaUpdateStateNotificationUnknown() {
        when(mockCpuCommandFactory.createFotaUpdateStateCommand(EFotaUpdateState.UNKNOWN))
                .thenReturn(notNull());
        CpuCommand someCommand =
                mockCpuCommandFactory.createFotaUpdateStateCommand(EFotaUpdateState.UNKNOWN);

        uut.onFotaUpdateStateNotification(EFotaUpdateState.UNKNOWN);

        verify(mockCpuComSender, times(0)).sendCommand(someCommand);
        verify(mockFotaUpdateStateProcessorListener, times(0))
                .onFotaUpdateStateChanged(EFotaUpdateState.UNKNOWN);
    }

    @Test
    public void onVcpuActivationTypePBL() {
        uut.onVcpuActivationTypeChanged(EVcpuActivationType.PBL);
        uut.onFotaUpdateStateNotification(EFotaUpdateState.AVAILABLE);

        verify(mockFotaUpdateStateProcessorListener, times(1))
                .onFotaUpdateStateChanged(EFotaUpdateState.NOT_AVAILABLE);
        verify(mockFotaUpdateStateProcessorListener, times(0))
                .onFotaUpdateStateChanged(EFotaUpdateState.AVAILABLE);
    }

    @Test
    public void onVcpuActivationTypeOfficialSW() {
        uut.onVcpuActivationTypeChanged(EVcpuActivationType.OFFICIAL_SW);
        uut.onFotaUpdateStateNotification(EFotaUpdateState.AVAILABLE);

        verify(mockFotaUpdateStateProcessorListener, times(1))
                .onFotaUpdateStateChanged(EFotaUpdateState.AVAILABLE);
    }

    @Test
    public void onAppStopListenerIsNotified() {
        uut.onAppStop();

        verify(mockFotaUpdateStateProcessorListener)
                .onFotaUpdateStateChanged(EFotaUpdateState.NOT_AVAILABLE);
    }

    @Test
    public void onAppStopListenerIsNotNotified() {
        uut.onVcpuActivationTypeChanged(EVcpuActivationType.PBL);
        uut.onAppStop();

        verify(mockFotaUpdateStateProcessorListener)
                .onFotaUpdateStateChanged(EFotaUpdateState.NOT_AVAILABLE);
    }

    @Test
    public void onAppStart() {
        uut.onAppStart();

        verifyZeroInteractions(mockCpuCommandFactory);
        verifyZeroInteractions(mockCpuComSender);
        verifyZeroInteractions(mockFotaUpdateStateProcessorListener);
    }

    @Test
    public void onAppRestart() {
        uut.onAppRestart();

        verifyZeroInteractions(mockCpuCommandFactory);
        verifyZeroInteractions(mockCpuComSender);
        verifyZeroInteractions(mockFotaUpdateStateProcessorListener);
    }

    @Test
    public void onAppResume() {
        uut.onAppResume();

        verifyZeroInteractions(mockCpuCommandFactory);
        verifyZeroInteractions(mockCpuComSender);
        verifyZeroInteractions(mockFotaUpdateStateProcessorListener);
    }
}
