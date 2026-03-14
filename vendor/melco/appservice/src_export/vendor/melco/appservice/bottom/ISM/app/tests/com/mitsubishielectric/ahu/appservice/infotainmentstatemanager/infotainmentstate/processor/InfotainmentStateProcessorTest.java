/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.processor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.EVcpuActivationType;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.HashSet;
import java.util.Set;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class InfotainmentStateProcessorTest {
    @Mock private IInfotainmentStateProcessorListener receiverMockA;
    private InfotainmentStateProcessor uut;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        uut = new InfotainmentStateProcessor();
        uut.addListener(receiverMockA);
    }

    @Test(expected = NullPointerException.class)
    public void addListener() {
        uut.addListener(null);
    }

    @Test
    public void basicFlowTest() {
        uut.addState(EISState.ScreenOff);
        uut.addState(EISState.Emergency);
        uut.addState(EISState.Abnormal);

        uut.removeState(EISState.Abnormal);
        uut.removeState(EISState.Emergency);
        uut.removeState(EISState.ScreenOff);

        uut.addState(EISState.ScreenOff);
        uut.removeState(EISState.Default);
        uut.removeState(EISState.ScreenOff);

        verify(receiverMockA, times(3)).onStateChanged(EISState.ScreenOff);
        verify(receiverMockA, times(1)).onStateChanged(EISState.Abnormal);
        verify(receiverMockA, times(2)).onStateChanged(EISState.Emergency);
        verify(receiverMockA, times(2)).onStateChanged(EISState.Default);
    }

    @Test
    public void onVcpuActivationTypePBL() {
        uut.onVcpuActivationTypeChanged(EVcpuActivationType.PBL);
        uut.addState(EISState.Emergency);

        verify(receiverMockA, times(1)).onStateChanged(EISState.VcpuUpdate);
        verify(receiverMockA, times(0)).onStateChanged(EISState.Emergency);
    }

    @Test
    public void onVcpuActivationTypeOfficialSW() {
        uut.onVcpuActivationTypeChanged(EVcpuActivationType.OFFICIAL_SW);
        uut.addState(EISState.Emergency);

        verify(receiverMockA, times(1)).onStateChanged(EISState.Emergency);
    }

    @Test
    public void addStateActiveStatesContainState() {
        uut.addState(EISState.Default);
        uut.addState(EISState.Default);
        verify(receiverMockA, times(0)).onStateChanged(EISState.Default);
    }

    @Test
    public void removeStateEVcpuActivationTypeIsPBL() {
        uut.onVcpuActivationTypeChanged(EVcpuActivationType.PBL);
        Set<EISState> setBefore = new HashSet<>(Whitebox.getInternalState(uut, "mActiveStates"));
        uut.removeState(EISState.Default);
        Set<EISState> setAfter = new HashSet<>(Whitebox.getInternalState(uut, "mActiveStates"));
        assertEquals(setBefore, setAfter);
    }

    @Test
    public void isLessPriorityStateSuccess() {
        assertTrue(
                InfotainmentStateProcessor.isLessPriorityState(
                        EISState.Emergency, EISState.CameraRear));
    }

    @Test
    public void isLessPriorityStateFailed() {
        assertFalse(
                InfotainmentStateProcessor.isLessPriorityState(
                        EISState.CameraRear, EISState.Emergency));
    }
}
