package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.processor.IInfotainmentStateControl;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class InfotainmentStateVcpuInputProcessorTest {
    @Mock IInfotainmentStateControl mInfotainmentStateControlMock;
    private InfotainmentStateVcpuInputProcessor uut;

    @Before
    public void init() {
        uut = new InfotainmentStateVcpuInputProcessor(mInfotainmentStateControlMock);
    }

    @Test
    public void onInfotainmentState() {
        List<EISState> inputA = new ArrayList<>();
        inputA.add(EISState.VcpuUpdate);
        inputA.add(EISState.AntiTheft);
        List<EISState> inputB = new ArrayList<>();
        inputB.add(EISState.VcpuUpdate);
        inputB.add(EISState.AntiTheft);
        inputB.add(EISState.MMI_OFF);
        List<EISState> inputC = new ArrayList<>();
        inputC.add(EISState.VcpuUpdate);
        inputC.add(EISState.AntiTheft);
        inputC.add(EISState.Splash);

        uut.onInfotainmentState(inputA);
        uut.onInfotainmentState(inputB);
        uut.onInfotainmentState(inputC);

        verify(mInfotainmentStateControlMock, times(1)).addState(EISState.VcpuUpdate);
        verify(mInfotainmentStateControlMock, times(1)).addState(EISState.AntiTheft);
        verify(mInfotainmentStateControlMock, times(1)).addState(EISState.MMI_OFF);
        verify(mInfotainmentStateControlMock, times(1)).addState(EISState.Splash);
        verify(mInfotainmentStateControlMock, times(1)).removeState(EISState.MMI_OFF);
    }

    @Test
    public void removeStateFromList() {
        List<EISState> input = new ArrayList<>();
        input.add(EISState.AntiTheft);
        uut.onInfotainmentState(input);
        uut.deactivateState(EISState.AntiTheft);
        verify(mInfotainmentStateControlMock, times(1)).addState(EISState.AntiTheft);
        verify(mInfotainmentStateControlMock, times(1)).removeState(EISState.AntiTheft);
    }

    @Test
    public void removeStateNotInList() {
        List<EISState> input = new ArrayList<>();
        input.add(EISState.Splash);
        uut.onInfotainmentState(input);
        uut.deactivateState(EISState.AntiTheft);
        verify(mInfotainmentStateControlMock, times(1)).addState(EISState.Splash);
        verifyNoMoreInteractions(mInfotainmentStateControlMock);
    }
}
