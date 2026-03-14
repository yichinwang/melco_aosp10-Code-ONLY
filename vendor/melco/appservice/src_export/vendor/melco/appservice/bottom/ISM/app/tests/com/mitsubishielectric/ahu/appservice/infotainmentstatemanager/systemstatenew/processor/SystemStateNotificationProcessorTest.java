/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatenew.processor;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.EVcpuActivationType;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class SystemStateNotificationProcessorTest {
    @Mock private ISystemStateProcessorListener mListenerMock;
    private SystemStateNotificationProcessor uut;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        uut = new SystemStateNotificationProcessor();
        uut.addListener(mListenerMock);
    }

    @Test(expected = NullPointerException.class)
    public void addListener() {
        uut.addListener(null);
    }

    @Test
    public void changeStatusTest() {
        uut.onSystemStateNewNotification(null);
        uut.onSystemStateNewNotification(ESystemState.FULL);
        uut.onSystemStateNewNotification(ESystemState.FULL);
        uut.onSystemStateNewNotification(ESystemState.IDLE);
        uut.onSystemStateNewNotification(ESystemState.BENCH);
        uut.onSystemStateNewNotification(ESystemState.IDLE);

        verify(mListenerMock, times(1)).onStateChanged(ESystemState.FULL);
        verify(mListenerMock, times(2)).onStateChanged(ESystemState.IDLE);
        verify(mListenerMock, times(1)).onStateChanged(ESystemState.BENCH);
    }

    @Test
    public void onVcpuActivationTypePBL() {
        uut.onVcpuActivationTypeChanged(EVcpuActivationType.PBL);
        uut.onSystemStateNewNotification(ESystemState.FULL);

        verify(mListenerMock, times(1)).onStateChanged(ESystemState.TIMED);
        verify(mListenerMock, times(0)).onStateChanged(ESystemState.FULL);
    }

    @Test
    public void onVcpuActivationTypeOfficialSW() {
        uut.onVcpuActivationTypeChanged(EVcpuActivationType.OFFICIAL_SW);
        uut.onSystemStateNewNotification(ESystemState.FULL);

        verify(mListenerMock, times(1)).onStateChanged(ESystemState.FULL);
    }
}
