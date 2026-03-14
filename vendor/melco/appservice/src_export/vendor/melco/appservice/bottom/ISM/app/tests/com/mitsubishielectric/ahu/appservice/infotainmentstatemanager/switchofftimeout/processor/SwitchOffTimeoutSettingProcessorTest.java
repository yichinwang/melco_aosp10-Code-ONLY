/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.switchofftimeout.processor;

import static junit.framework.Assert.assertFalse;
import static junit.framework.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESwitchOffTimeout;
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
public class SwitchOffTimeoutSettingProcessorTest {

    private final ESwitchOffTimeout mValue;

    private final ICpuComSender cpuComSenderMock = mock(ICpuComSender.class);
    private final ICpuCommandFactory cpuCommandFactoryMock = mock(ICpuCommandFactory.class);

    private SwitchOffTimeoutSettingProcessor switchOffTimeoutSettingProcessorUnderTest;

    public SwitchOffTimeoutSettingProcessorTest(ESwitchOffTimeout timeout) {
        mockStatic(MLog.class);
        mValue = timeout;

        switchOffTimeoutSettingProcessorUnderTest =
                new SwitchOffTimeoutSettingProcessor(cpuComSenderMock, cpuCommandFactoryMock);
    }

    @Parameterized.Parameters(name = "onSwitchOffTimeoutSetting{0}")
    public static Collection<Object[]> data() {
        final int length = ESwitchOffTimeout.values().length;

        Object[][] data = new Object[length][];

        for (int i = 0; i < length; ++i) {
            data[i] = new Object[] {ESwitchOffTimeout.values()[i]};
        }

        return Arrays.asList(data);
    }

    @Test
    public void onSwitchOffTimeoutSetting() {
        // Setup
        when(cpuCommandFactoryMock.createSwitchOffTimeoutCommand(any()))
                .thenReturn(new CpuCommand());
        CpuCommand cmd = cpuCommandFactoryMock.createSwitchOffTimeoutCommand(mValue);

        // Actions
        switchOffTimeoutSettingProcessorUnderTest.onSwitchOffTimeoutSettingNotification(mValue);

        // Checks
        verify(cpuComSenderMock, times(1)).sendCommand(cmd);
    }

    @Test
    public void onSwitchOffTimeoutSettingReturns_with_int_zero_value() {
        int zeroValue = 0;
        when(cpuCommandFactoryMock.createSwitchOffTimeoutCommand(any()))
                .thenReturn(new CpuCommand());
        CpuCommand cmd = cpuCommandFactoryMock.createSwitchOffTimeoutCommand(zeroValue);

        switchOffTimeoutSettingProcessorUnderTest.onSwitchOffTimeoutSettingNotification(zeroValue);

        verify(cpuComSenderMock, times(1)).sendCommand(cmd);
    }

    @Test
    public void onSwitchOffTimeoutSetting_with_int_value_success() {
        int value = 33333;
        when(cpuCommandFactoryMock.createSwitchOffTimeoutCommand(any()))
                .thenReturn(new CpuCommand());
        CpuCommand cmd = cpuCommandFactoryMock.createSwitchOffTimeoutCommand(value);

        boolean result =
                switchOffTimeoutSettingProcessorUnderTest.onSwitchOffTimeoutSettingNotification(
                        value);

        assertTrue(result);
        verify(cpuComSenderMock, times(1)).sendCommand(cmd);
    }

    @Test
    public void onSwitchOffTimeoutSetting_with_int_failed() {
        int value = 33333;
        when(cpuCommandFactoryMock.createSwitchOffTimeoutCommand(value))
                .thenThrow(new IllegalArgumentException());

        boolean result =
                switchOffTimeoutSettingProcessorUnderTest.onSwitchOffTimeoutSettingNotification(
                        value);

        assertFalse(result);
    }
}
