package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonecall.processor;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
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
public class PhoneCallStateProcessorTest {

    @Mock ICpuComSender cpuComSenderMock;

    @Mock ICpuCommandFactory cpuCommandFactoryMock;

    @Mock CpuCommand cpuCommandMock;

    ArrayList<EPhoneCallState> ePhoneCallStates;

    PhoneCallStateProcessor phoneCallStateProcessorUnderTest;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);
        ePhoneCallStates = new ArrayList<>();
        ePhoneCallStates.add(EPhoneCallState.ACTIVE);
        ePhoneCallStates.add(EPhoneCallState.NOT_ACTIVE);
        ePhoneCallStates.add(EPhoneCallState.UNKNOWN);
        phoneCallStateProcessorUnderTest =
                new PhoneCallStateProcessor(cpuComSenderMock, cpuCommandFactoryMock);
        when(cpuCommandFactoryMock.createPhoneCallStateCommand(any())).thenReturn(cpuCommandMock);
    }

    @Test
    public void onPhoneCallStateNotification() {
        for (EPhoneCallState e : ePhoneCallStates) {
            phoneCallStateProcessorUnderTest.onPhoneCallStateNotification(e);
        }
        verify(cpuComSenderMock, times(ePhoneCallStates.size())).sendCommand(cpuCommandMock);
    }
}
