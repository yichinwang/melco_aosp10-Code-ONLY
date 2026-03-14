/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.factoryreceiver.receiver.canarch.pnet;

import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.EParkingState;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.JudgmentManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({
    "com.mitsubishielectric.ahu.fw.common.MLog",
})
@PrepareForTest(JudgmentManager.class)
public class PnetShiftLeverPositionNotificationReceiverTest {
    @Mock private JudgmentManager mListener;

    private PnetShiftLeverPositionNotificationReceiver mUutCommonShiftLeverReceiver;

    private final Set<Byte> mShiftLeverValidValues;

    private final byte PARKING_OFF = 0x01;
    private final byte PARKING_ON = 0x00;

    public PnetShiftLeverPositionNotificationReceiverTest() {
        final Byte[] shiftLeverValidValues = {PARKING_ON, PARKING_OFF, 2, 4, 5, 7};
        mShiftLeverValidValues = new HashSet<>(Arrays.asList(shiftLeverValidValues));
    }

    @Before
    public void setUp() {
        mUutCommonShiftLeverReceiver = new PnetShiftLeverPositionNotificationReceiver(mListener);
    }

    @Test
    public void expecting_parking_state_off() {
        CpuCommand givenCmd = getCpuCommand(PARKING_OFF);
        mUutCommonShiftLeverReceiver.notify(givenCmd);
        verify(mListener).onParkingStateChanged(EParkingState.PARKING_STATE_OFF);
    }

    @Test
    public void expecting_parking_state_on() {
        CpuCommand givenCmd = getCpuCommand(PARKING_ON);
        mUutCommonShiftLeverReceiver.notify(givenCmd);
        verify(mListener).onParkingStateChanged(EParkingState.PARKING_STATE_ON);
    }

    @Test
    public void expecting_exception_on_invalid_value() {
        for (byte i = Byte.MIN_VALUE; i < Byte.MAX_VALUE; ++i) {
            if (!mShiftLeverValidValues.contains(i)) {
                CpuCommand givenCmd = getCpuCommand(i);
                try {
                    mUutCommonShiftLeverReceiver.notify(givenCmd);
                } catch (IllegalArgumentException e) {
                    continue;
                }
                Assert.fail();
            }
        }
    }

    private CpuCommand getCpuCommand(byte data0) {
        return new CpuCommand(0, 0, new byte[] {data0});
    }
}
