/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonedisplay.processor;

import static org.mockito.ArgumentMatchers.notNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.EVcpuActivationType;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class PhoneDisplayStateProcessorTest {
    private final IPhoneDisplayStateProcessorListener mMockListener =
            mock(IPhoneDisplayStateProcessorListener.class);
    private final ICpuComSender mMockCpuComSender = mock(ICpuComSender.class);
    private final ICpuCommandFactory mMockCpuCommandFactory = mock(ICpuCommandFactory.class);

    private PhoneDisplayStateProcessor uut;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);
        uut = new PhoneDisplayStateProcessor(mMockCpuComSender, mMockCpuCommandFactory);
        uut.addListener(mMockListener);
    }

    @Test(expected = NullPointerException.class)
    public void addListener() {
        uut.addListener(null);
    }

    @Test
    public void onPhoneDisplayStateNotificationSameState() {
        when(mMockCpuCommandFactory.createPhoneDisplayStateCommand(EPhoneDisplayState.UNKNOWN))
                .thenReturn(notNull());
        CpuCommand cpuCommand =
                mMockCpuCommandFactory.createPhoneDisplayStateCommand(EPhoneDisplayState.UNKNOWN);
        uut.onPhoneDisplayStateNotification(EPhoneDisplayState.UNKNOWN);
        verify(mMockCpuComSender, times(0)).sendCommand(cpuCommand);
        verify(mMockListener, times(0)).onPhoneDisplayStateChanged(EPhoneDisplayState.UNKNOWN);
    }

    @Test
    public void onVcpuActivationTypePBL() {
        uut.onVcpuActivationTypeChanged(EVcpuActivationType.PBL);
        uut.onPhoneDisplayStateNotification(EPhoneDisplayState.SHOW);

        verify(mMockListener, times(1)).onPhoneDisplayStateChanged(EPhoneDisplayState.HIDE);
        verify(mMockListener, times(0)).onPhoneDisplayStateChanged(EPhoneDisplayState.SHOW);
    }

    @Test
    public void onVcpuActivationTypeOfficialSW() {
        uut.onVcpuActivationTypeChanged(EVcpuActivationType.OFFICIAL_SW);
        uut.onPhoneDisplayStateNotification(EPhoneDisplayState.SHOW);

        verify(mMockListener, times(1)).onPhoneDisplayStateChanged(EPhoneDisplayState.SHOW);
    }

    @Test
    public void onPhoneDisplayStateNotificationListenersListIsNull() {
        Whitebox.setInternalState(
                uut, "mListenersList", (List<IPhoneDisplayStateProcessorListener>) null);
        uut.onPhoneDisplayStateNotification(EPhoneDisplayState.HIDE);
        verifyZeroInteractions(mMockListener);
    }
}
