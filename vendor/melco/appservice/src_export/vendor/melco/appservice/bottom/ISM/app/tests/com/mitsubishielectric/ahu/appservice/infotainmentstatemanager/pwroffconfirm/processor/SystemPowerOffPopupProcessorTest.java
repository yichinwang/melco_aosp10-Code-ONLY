/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.pwroffconfirm.processor;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPowerOffState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Arrays;
import java.util.Collection;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;

@RunWith(PowerMockRunner.class)
@PowerMockRunnerDelegate(Parameterized.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({MLog.class})
public class SystemPowerOffPopupProcessorTest {

    private final EPowerOffState mValue;

    private final ICpuComSender cpuComSenderMock = mock(ICpuComSender.class);
    private final ICpuCommandFactory cpuCommandFactoryMock = mock(ICpuCommandFactory.class);
    private final ISystemPowerOffPopupProcessorListener[] listenerMocks = {
        mock(ISystemPowerOffPopupProcessorListener.class),
        mock(ISystemPowerOffPopupProcessorListener.class)
    };
    private SystemPowerOffPopupProcessor uut;

    public SystemPowerOffPopupProcessorTest(EPowerOffState state) {
        mockStatic(MLog.class);
        mValue = state;

        uut = new SystemPowerOffPopupProcessor(cpuComSenderMock, cpuCommandFactoryMock);
        for (ISystemPowerOffPopupProcessorListener listenerMock : listenerMocks) {
            uut.addListener(listenerMock);
        }
    }

    @Test(expected = NullPointerException.class)
    public void addListener() {
        uut.addListener(null);
    }

    @Parameterized.Parameters(name = "onSystemPowerOffPopupResult{0}")
    public static Collection<Object[]> data() {
        final int length = EPowerOffState.values().length;

        Object[][] data = new Object[length][];

        for (int i = 0; i < length; ++i) {
            data[i] = new Object[] {EPowerOffState.values()[i]};
        }

        return Arrays.asList(data);
    }

    @Test
    public void onSystemPowerOffPopupResult() {
        // Setup
        when(cpuCommandFactoryMock.createPowerOffStateCommand(any())).thenReturn(new CpuCommand());
        CpuCommand command = cpuCommandFactoryMock.createPowerOffStateCommand(mValue);

        // Actions
        uut.onSystemPowerOffPopupResult(mValue);

        // Checks
        verify(cpuComSenderMock, times(1)).sendCommand(command);
        for (ISystemPowerOffPopupProcessorListener listener : listenerMocks) {
            verify(listener, times(1)).onSystemPowerOffPopupResultChanged(mValue);
        }
    }
}
