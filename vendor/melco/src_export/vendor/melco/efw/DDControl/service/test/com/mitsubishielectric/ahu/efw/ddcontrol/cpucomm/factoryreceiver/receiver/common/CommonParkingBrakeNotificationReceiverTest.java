/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.factoryreceiver.receiver.common;

import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.factoryreceiver.receiver.canarch.common.CommonParkingBrakeNotificationReceiver;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.EParkingState;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.JudgmentManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
})
@PrepareForTest(JudgmentManager.class)
public class CommonParkingBrakeNotificationReceiverTest {
    @Mock private JudgmentManager listener;

    CommonParkingBrakeNotificationReceiver uut;

    @Before
    public void setUp() {
        uut = new CommonParkingBrakeNotificationReceiver(listener);
    }

    @Test(expected = NullPointerException.class)
    public void ParkingBrakeNotificationReceiver_nullArg() {
        new CommonParkingBrakeNotificationReceiver(null);
    }

    @Test
    public void gotParkingBrakeOnTest() {
        CpuCommand command = new CpuCommand();
        byte[] data = new byte[1];
        data[0] = 0x01;
        command.data = data;
        uut.notify(command);
        verify(listener).onParkingStateChanged(EParkingState.PARKING_STATE_ON);
    }

    @Test
    public void gotParkingBrakeOffTest() {
        CpuCommand command = new CpuCommand();
        byte[] data = new byte[1];
        data[0] = 0x00;
        command.data = data;
        uut.notify(command);
        verify(listener).onParkingStateChanged(EParkingState.PARKING_STATE_OFF);
    }

    @Test(expected = IllegalArgumentException.class)
    public void gotParkingBrakeInvalidMinTest() {
        CpuCommand command = new CpuCommand();
        byte[] data = new byte[1];
        data[0] = 0x02;
        command.data = data;
        uut.notify(command);
        verify(listener).onParkingStateChanged(EParkingState.PARKING_STATE_OFF);
    }

    @Test(expected = IllegalArgumentException.class)
    public void gotParkingBrakeInvalidMidTest() {
        CpuCommand command = new CpuCommand();
        byte[] data = new byte[1];
        data[0] = 0xFF >> 1;
        command.data = data;
        uut.notify(command);
        verify(listener).onParkingStateChanged(EParkingState.PARKING_STATE_OFF);
    }

    @Test(expected = IllegalArgumentException.class)
    public void gotParkingBrakeInvalidMaxTest() {
        CpuCommand command = new CpuCommand();
        byte[] data = new byte[1];
        data[0] = Byte.MAX_VALUE;
        command.data = data;
        uut.notify(command);
        verify(listener).onParkingStateChanged(EParkingState.PARKING_STATE_OFF);
    }

    @Test(expected = IllegalArgumentException.class)
    public void gotParkingBrakeInvalidNegativeTest() {
        CpuCommand command = new CpuCommand();
        byte[] data = new byte[1];
        data[0] = Byte.MIN_VALUE;
        command.data = data;
        uut.notify(command);
        verify(listener).onParkingStateChanged(EParkingState.PARKING_STATE_OFF);
    }
}
