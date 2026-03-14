/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.otalockstate.processor;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;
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
public class OtaLockStateCpuComSenderParamsTest {
    private final EOtaLockState mValue;

    private final ICpuComSender mMockCpuComSender = mock(ICpuComSender.class);
    private final ICpuCommandFactory mMockCpuCommandFactory = mock(ICpuCommandFactory.class);

    private OtaLockStateCpuComSender mOtaLockStateCpuComSender;

    public OtaLockStateCpuComSenderParamsTest(EOtaLockState otaLockState) {
        mockStatic(MLog.class);
        mValue = otaLockState;

        mOtaLockStateCpuComSender =
                new OtaLockStateCpuComSender(mMockCpuComSender, mMockCpuCommandFactory);
    }

    @Parameterized.Parameters(name = "onOtaLockStateChanged{0}")
    public static Collection<Object[]> data() {
        final int length = EOtaLockState.values().length;

        Object[][] data = new Object[length][];

        for (int i = 0; i < length; ++i) {
            data[i] = new Object[] {EOtaLockState.values()[i]};
        }

        return Arrays.asList(data);
    }

    @Test
    public void onOtaLockStateChanged() {
        // Setup
        when(mMockCpuCommandFactory.createOtaLockStateCommand(mValue)).thenReturn(new CpuCommand());
        CpuCommand command = mMockCpuCommandFactory.createOtaLockStateCommand(mValue);

        // Actions
        mOtaLockStateCpuComSender.onOtaLockStateChanged(mValue);

        // Checks
        verify(mMockCpuComSender, times(1)).sendCommand(command);
    }
}
