/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.fotaupdatestate.processor;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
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
public class FotaUpdateStateProcessorParamsTest {
    private final EFotaUpdateState mValue;

    private final ICpuComSender mockCpuComSender = mock(ICpuComSender.class);
    private final ICpuCommandFactory mockCpuCommandFactory = mock(ICpuCommandFactory.class);
    private final IFotaUpdateStateProcessorListener mockFotaUpdateStateProcessorListener =
            mock(IFotaUpdateStateProcessorListener.class);

    private FotaUpdateStateProcessor uut;

    public FotaUpdateStateProcessorParamsTest(EFotaUpdateState state) {
        mockStatic(MLog.class);
        mValue = state;

        uut = new FotaUpdateStateProcessor(mockCpuComSender, mockCpuCommandFactory);
        uut.addListener(mockFotaUpdateStateProcessorListener);
    }

    @Parameterized.Parameters(name = "onFotaUpdateStateNotification{0}")
    public static Collection<Object[]> data() {
        final int length = EFotaUpdateState.values().length;
        Object[][] data = new Object[length - 1][]; // Skip unknown

        int j = 0;
        for (int i = 0; i < length; ++i) {
            EFotaUpdateState state = EFotaUpdateState.values()[i];
            if (state != EFotaUpdateState.UNKNOWN) {
                data[j++] = new Object[] {state};
            }
        }

        return Arrays.asList(data);
    }

    @Test
    public void onFotaUpdateStateNotification() {
        // Setup
        when(mockCpuCommandFactory.createFotaUpdateStateCommand(mValue))
                .thenReturn(new CpuCommand());
        CpuCommand cmd = mockCpuCommandFactory.createFotaUpdateStateCommand(mValue);

        // Actions
        uut.onFotaUpdateStateNotification(mValue);

        // Checks
        verify(mockCpuComSender, times(1)).sendCommand(cmd);
        verify(mockFotaUpdateStateProcessorListener, times(1)).onFotaUpdateStateChanged(mValue);
    }
}
