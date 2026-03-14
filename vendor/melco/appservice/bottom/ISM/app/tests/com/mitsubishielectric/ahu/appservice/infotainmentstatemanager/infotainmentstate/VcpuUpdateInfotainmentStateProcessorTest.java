package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate;

import static org.junit.Assert.*;
import static org.mockito.Mockito.verify;
import static org.mockito.internal.verification.VerificationModeFactory.times;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EVcpuUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.processor.IInfotainmentStateControl;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class VcpuUpdateInfotainmentStateProcessorTest {
    @Mock IInfotainmentStateControl mInfotainmentStateControlMock;
    private VcpuUpdateInfotainmentStateProcessor uut;

    @Before
    public void init() {
        uut = new VcpuUpdateInfotainmentStateProcessor(mInfotainmentStateControlMock);
    }

    @Test
    public void onVcpuUpdateStateChanged() {
        uut.onVcpuUpdateStateChanged(EVcpuUpdateState.ON);
        uut.onVcpuUpdateStateChanged(EVcpuUpdateState.OFF);

        verify(mInfotainmentStateControlMock, times(1)).addState(EISState.VcpuUpdate);
        verify(mInfotainmentStateControlMock, times(1)).removeState(EISState.VcpuUpdate);
    }
}
