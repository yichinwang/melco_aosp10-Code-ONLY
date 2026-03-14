/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallstatus.processor;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;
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
public class ECallStatusCpuComSenderParamsTest {
    private final EECallStatus mValue;

    private final ICpuComSender mMockCpuComSender = mock(ICpuComSender.class);
    private final ICpuCommandFactory mMockCpuCommandFactory = mock(ICpuCommandFactory.class);

    private ECallStatusCpuComSender mECallStatusCpuComSender;

    public ECallStatusCpuComSenderParamsTest(EECallStatus status) {
        mockStatic(MLog.class);
        mValue = status;

        mECallStatusCpuComSender =
                new ECallStatusCpuComSender(mMockCpuComSender, mMockCpuCommandFactory);
    }

    @Parameterized.Parameters(name = "onECallStatusChanged{0}")
    public static Collection<Object[]> data() {
        final int length = EECallStatus.values().length;

        Object[][] data = new Object[length][];

        for (int i = 0; i < length; ++i) {
            data[i] = new Object[] {EECallStatus.values()[i]};
        }

        return Arrays.asList(data);
    }

    @Test
    public void onECallStatusChanged() {
        // Setup
        when(mMockCpuCommandFactory.createECallStatusCommand(mValue)).thenReturn(new CpuCommand());
        CpuCommand command = mMockCpuCommandFactory.createECallStatusCommand(mValue);

        // Actions
        mECallStatusCpuComSender.onECallStatusChanged(mValue);

        // Checks
        verify(mMockCpuComSender, times(1)).sendCommand(command);
    }
}
