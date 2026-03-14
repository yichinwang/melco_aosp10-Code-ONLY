/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.selfreboot;

import static junit.framework.Assert.assertNotNull;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.VehicleConfigAdapter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.CpuComAdapter;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
})
@PrepareForTest({SystemUptimeProvider.class, MLog.class})
public class SelfRebootProcessorTest {
    @Mock private CpuComAdapter mCpuComAdapter;

    @Mock private VehicleConfigAdapter mVehicleConfigAdapter;

    @Mock private SystemUptimeProvider mSystemUptimeProvider;

    @Captor ArgumentCaptor<CpuCommand> mCpuCommandCaptor;

    private CpuCommand mSelfRebootCommand;

    @Before
    public void setup() {
        mockStatic(MLog.class);
        mSelfRebootCommand = new CpuCommand();

        mSelfRebootCommand.cmd = 0x85;
        mSelfRebootCommand.subCmd = 0x8F;
        mSelfRebootCommand.data =
                new byte[] {
                    10, // DataType = Self reboot
                    0, // DataValue (HI)
                    1
                }; // DataValue (LO)
    }

    @Test
    public void readValueFromConfigTest() {
        SelfRebootProcessor processor =
                new SelfRebootProcessor(
                        mCpuComAdapter, mVehicleConfigAdapter, mSystemUptimeProvider);

        verify(mVehicleConfigAdapter, times(1)).readSelfRebootLimitValue();
    }

    @Test
    public void saveUptimeTest() {
        when(mVehicleConfigAdapter.readSelfRebootLimitValue()).thenReturn(200);
        SelfRebootProcessor processor =
                new SelfRebootProcessor(
                        mCpuComAdapter, mVehicleConfigAdapter, mSystemUptimeProvider);

        when(mSystemUptimeProvider.getSystemUptimeMillis()).thenReturn((long) 100);

        processor.saveUptime();
        processor.checkSelfReboot();

        verifyZeroInteractions(mCpuComAdapter);

        when(mSystemUptimeProvider.getSystemUptimeMillis()).thenReturn((long) 300);

        processor.saveUptime();
        processor.checkSelfReboot();

        verify(mCpuComAdapter, times(1)).sendCommand(mCpuCommandCaptor.capture());
    }

    @Test
    public void countingTest() {
        when(mSystemUptimeProvider.getSystemUptimeMillis()).thenReturn((long) 200);
        when(mVehicleConfigAdapter.readSelfRebootLimitValue()).thenReturn(100);
        SelfRebootProcessor processor =
                new SelfRebootProcessor(
                        mCpuComAdapter, mVehicleConfigAdapter, mSystemUptimeProvider);

        processor.saveUptime();

        processor.checkSelfReboot();

        processor.enableCounting(false);
        processor.checkSelfReboot();

        processor.enableCounting(true);
        processor.checkSelfReboot();

        verify(mCpuComAdapter, times(2)).sendCommand(mCpuCommandCaptor.capture());

        validateCpuCommand();
    }

    @Test
    public void selfRebootNotEligibleTest() {
        when(mSystemUptimeProvider.getSystemUptimeMillis()).thenReturn((long) 50);
        when(mVehicleConfigAdapter.readSelfRebootLimitValue()).thenReturn(100);
        SelfRebootProcessor processor =
                new SelfRebootProcessor(
                        mCpuComAdapter, mVehicleConfigAdapter, mSystemUptimeProvider);

        processor.saveUptime();

        processor.checkSelfReboot();

        verifyZeroInteractions(mCpuComAdapter);
    }

    @Test
    public void selfRebootEligibleTest() {
        when(mSystemUptimeProvider.getSystemUptimeMillis()).thenReturn((long) 200);
        when(mVehicleConfigAdapter.readSelfRebootLimitValue()).thenReturn(100);
        SelfRebootProcessor processor =
                new SelfRebootProcessor(
                        mCpuComAdapter, mVehicleConfigAdapter, mSystemUptimeProvider);

        processor.saveUptime();

        processor.checkSelfReboot();

        verify(mCpuComAdapter, times(1)).sendCommand(mCpuCommandCaptor.capture());

        validateCpuCommand();
    }

    private void validateCpuCommand() {
        assertEquals(0x85, mCpuCommandCaptor.getValue().cmd);
        assertEquals(0x8F, mCpuCommandCaptor.getValue().subCmd);
        assertNotNull(mCpuCommandCaptor.getValue().data);
        assertEquals(3, mCpuCommandCaptor.getValue().data.length);

        assertEquals(10, mCpuCommandCaptor.getValue().data[0]);
        assertEquals(0, mCpuCommandCaptor.getValue().data[1]);
        assertEquals(1, mCpuCommandCaptor.getValue().data[2]);
    }
}
