/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonedisplay.processor;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneDisplayState;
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
public class PhoneDisplayStateProcessorParamsTest {
    private final EPhoneDisplayState mValue;

    private final IPhoneDisplayStateProcessorListener mMockListener =
            mock(IPhoneDisplayStateProcessorListener.class);
    private final ICpuComSender mMockCpuComSender = mock(ICpuComSender.class);
    private final ICpuCommandFactory mMockCpuCommandFactory = mock(ICpuCommandFactory.class);

    private PhoneDisplayStateProcessor mPhoneDisplayStateProcessor;

    public PhoneDisplayStateProcessorParamsTest(EPhoneDisplayState phoneDisplayState) {
        mockStatic(MLog.class);
        mValue = phoneDisplayState;

        mPhoneDisplayStateProcessor =
                new PhoneDisplayStateProcessor(mMockCpuComSender, mMockCpuCommandFactory);
        mPhoneDisplayStateProcessor.addListener(mMockListener);
    }

    @Parameterized.Parameters(name = "onPhoneDisplayStateNotificationNewState{0}")
    public static Collection<Object[]> data() {
        final int length = EPhoneDisplayState.values().length;

        Object[][] data = new Object[length - 1][]; // Skip unknown

        int j = 0;
        for (int i = 0; i < length; ++i) {
            EPhoneDisplayState status = EPhoneDisplayState.values()[i];
            if (status != EPhoneDisplayState.UNKNOWN) {
                data[j++] = new Object[] {status};
            }
        }

        return Arrays.asList(data);
    }

    @Test
    public void onPhoneDisplayStateNotificationNewState() {
        // Setup
        when(mMockCpuCommandFactory.createPhoneDisplayStateCommand(mValue))
                .thenReturn(new CpuCommand());
        CpuCommand cpuCommand = mMockCpuCommandFactory.createPhoneDisplayStateCommand(mValue);

        // Actions
        mPhoneDisplayStateProcessor.onPhoneDisplayStateNotification(mValue);

        // Checks
        verify(mMockCpuComSender, times(1)).sendCommand(cpuCommand);
        verify(mMockListener, times(1)).onPhoneDisplayStateChanged(mValue);
    }
}
