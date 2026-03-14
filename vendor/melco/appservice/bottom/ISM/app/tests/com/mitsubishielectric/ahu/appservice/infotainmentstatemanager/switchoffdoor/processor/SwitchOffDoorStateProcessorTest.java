package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.switchoffdoor.processor;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESwitchOffDoorMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class SwitchOffDoorStateProcessorTest {
    @Mock private ICpuComSender mCpuComSenderMock;

    @Mock private ICpuCommandFactory mCpuCommandFactoryMock;

    @Mock private CpuCommand mCpuCommandMock;

    @Mock private ISwitchOffDoorStateProcessorListener mStateProcessorListener1;

    @Mock private ISwitchOffDoorStateProcessorListener mStateProcessorListener2;

    private ArrayList<ESwitchOffDoorMode> mESwitchOffDoorStates;

    private SwitchOffDoorStateProcessor uut;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mESwitchOffDoorStates = new ArrayList<>();
        mESwitchOffDoorStates.add(ESwitchOffDoorMode.ON);
        mESwitchOffDoorStates.add(ESwitchOffDoorMode.OFF);
        uut = new SwitchOffDoorStateProcessor(mCpuComSenderMock, mCpuCommandFactoryMock);
        uut.addListener(mStateProcessorListener1);
        uut.addListener(mStateProcessorListener2);

        when(mCpuCommandFactoryMock.createSwitchDoorCommand(any())).thenReturn(mCpuCommandMock);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ConstructorNullArg1() {
        new SwitchOffDoorStateProcessor(null, mCpuCommandFactoryMock);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ConstructorNullArg2() {
        new SwitchOffDoorStateProcessor(mCpuComSenderMock, null);
    }

    @Test(expected = NullPointerException.class)
    public void addListener() {
        uut.addListener(null);
    }

    @Test
    public void onSwitchOffDoorStateChanged() {
        for (ESwitchOffDoorMode e : mESwitchOffDoorStates) {
            uut.onSwitchOffDoorStateNotification(e);
        }
        verify(mStateProcessorListener1, times(1))
                .onSwitchOffDoorStateChanged(ESwitchOffDoorMode.ON);
        verify(mStateProcessorListener1, times(1))
                .onSwitchOffDoorStateChanged(ESwitchOffDoorMode.OFF);
        verify(mStateProcessorListener2, times(1))
                .onSwitchOffDoorStateChanged(ESwitchOffDoorMode.ON);
        verify(mStateProcessorListener2, times(1))
                .onSwitchOffDoorStateChanged(ESwitchOffDoorMode.OFF);
        verify(mCpuCommandFactoryMock, times(1)).createSwitchDoorCommand(ESwitchOffDoorMode.ON);
        verify(mCpuCommandFactoryMock, times(1)).createSwitchDoorCommand(ESwitchOffDoorMode.OFF);
        verify(mCpuComSenderMock, times(mESwitchOffDoorStates.size())).sendCommand(mCpuCommandMock);
    }

    @Test(expected = IllegalArgumentException.class)
    public void onSwitchOffDoorStateChangedToUNKNOWN() {
        uut.onSwitchOffDoorStateNotification(ESwitchOffDoorMode.UNKNOWN);
    }
}
