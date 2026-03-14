/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.factoryreceiver.receiver.common;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.SIZE_OF_SHIFT_LEVER_CMD_DATA;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.factoryreceiver.receiver.canarch.common.CommonShiftLeverPositionNotificationReceiver;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.EParkingState;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.JudgmentManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest(JudgmentManager.class)
public class CommonShiftLeverPositionNotificationReceiverTest {
    @Mock private JudgmentManager mListener;

    private CommonShiftLeverPositionNotificationReceiver
            mCommonShiftLeverPositionNotificationReceiver;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        mCommonShiftLeverPositionNotificationReceiver =
                new CommonShiftLeverPositionNotificationReceiver(mListener);
    }

    @Test(expected = NullPointerException.class)
    public void must_throw_exception_in_case_null_arg_in_constructor() {
        new CommonShiftLeverPositionNotificationReceiver(null);
    }

    @Test
    public void must_notify_listener_with_parking_state_on_in_case_of_parking_shift_position() {
        CpuCommand parkingStateCmd = getShiftLeverPositionCmd(0x01);

        mCommonShiftLeverPositionNotificationReceiver.notify(parkingStateCmd);

        verify(mListener).onParkingStateChanged(EParkingState.PARKING_STATE_ON);
    }

    @Test
    public void must_notify_listener_with_parking_state_off_in_case_of_other_shift_position() {
        for (int shiftLeverVal = 0x02; shiftLeverVal <= 0x9; ++shiftLeverVal) {
            CpuCommand nonParkingStateCmd = getShiftLeverPositionCmd(shiftLeverVal);

            mCommonShiftLeverPositionNotificationReceiver.notify(nonParkingStateCmd);

            verify(mListener).onParkingStateChanged(EParkingState.PARKING_STATE_OFF);
            Mockito.clearInvocations(mListener);
        }

        // SNA shift lever
        CpuCommand nonParkingStateCmd = getShiftLeverPositionCmd(0xFF);

        mCommonShiftLeverPositionNotificationReceiver.notify(nonParkingStateCmd);

        verify(mListener).onParkingStateChanged(EParkingState.PARKING_STATE_OFF);
    }

    @Test
    public void must_notify_listener_with_parking_state_off_in_case_of_SNA_shift_position() {
        CpuCommand nonParkingStateCmd = getShiftLeverPositionCmd(0xFF);

        mCommonShiftLeverPositionNotificationReceiver.notify(nonParkingStateCmd);

        verify(mListener).onParkingStateChanged(EParkingState.PARKING_STATE_OFF);
    }

    @Test(expected = IllegalArgumentException.class)
    public void must_throw_exception_in_case_out_of_range_cmd_value() {
        CpuCommand outOfRangeValueCmd = getShiftLeverPositionCmd(0xA);

        mCommonShiftLeverPositionNotificationReceiver.notify(outOfRangeValueCmd);
    }

    @Test
    public void must_ignore_shift_level_cmd_with_invalid_length() {
        CpuCommand invalidLengthDataCmd =
                new CpuCommand(0, 0, new byte[SIZE_OF_SHIFT_LEVER_CMD_DATA + 1]);

        mCommonShiftLeverPositionNotificationReceiver.notify(invalidLengthDataCmd);

        Mockito.verifyZeroInteractions(mListener);
    }

    private CpuCommand getShiftLeverPositionCmd(int value) {
        // In this tests, cmd and subCmd is unnecessary
        return new CpuCommand(0, 0, new byte[] {(byte) value, 0});
    }
}
