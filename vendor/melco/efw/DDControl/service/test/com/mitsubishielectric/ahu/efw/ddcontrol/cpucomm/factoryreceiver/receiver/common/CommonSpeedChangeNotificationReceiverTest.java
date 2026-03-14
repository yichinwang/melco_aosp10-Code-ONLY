/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.factoryreceiver.receiver.common;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.KILOMETERS_IN_MILE;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.SIZE_OF_SPEED_CMD_DATA;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.SPEED_UNKNOWN_VALUE;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.SPEED_VSO_SIG_SNA;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.UNIT_OF_VEHICLE_SPEED_KPH;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.UNIT_OF_VEHICLE_SPEED_MPH;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.factoryreceiver.receiver.canarch.common.CommonSpeedChangeNotificationReceiver;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.JudgmentNotificationReceiverInterface;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.nio.ByteBuffer;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class CommonSpeedChangeNotificationReceiverTest {
    @Mock private JudgmentNotificationReceiverInterface mListener;

    private CommonSpeedChangeNotificationReceiver mCommonSpeedChangeNotificationReceiver;

    private static final int MAX_CPUCOMM_VEHICLE_SPEED = 5119;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        mCommonSpeedChangeNotificationReceiver =
                new CommonSpeedChangeNotificationReceiver(mListener);
    }

    @Test(expected = NullPointerException.class)
    public void must_throw_exception_in_case_null_arg_in_constructor() {
        new CommonSpeedChangeNotificationReceiver(null);
    }

    @Test
    public void must_ignore_command_with_inlaid_data_length() {
        CpuCommand invalidDataLength = new CpuCommand(0, 0, new byte[SIZE_OF_SPEED_CMD_DATA + 1]);

        mCommonSpeedChangeNotificationReceiver.notify(invalidDataLength);

        verifyZeroInteractions(mListener);
    }

    @Test
    public void must_notify_the_listener_with_the_correct_speed_upon_speed_command() {
        for (int speedToNotify = 0; speedToNotify <= MAX_CPUCOMM_VEHICLE_SPEED; ++speedToNotify) {
            CpuCommand vehicleSpeedCmd = getVehicleSpeedCpuCommand(speedToNotify, true);

            mCommonSpeedChangeNotificationReceiver.notify(vehicleSpeedCmd);

            verify(mListener).onSpeedChanged(speedToNotify);
            clearInvocations(mListener);
        }
    }

    @Test
    public void must_notify_the_listener_with_SNA_speed_upon_speed_SNA_command() {
        CpuCommand vehicleSpeedCmd = getVehicleSpeedCpuCommand(SPEED_UNKNOWN_VALUE, true);

        mCommonSpeedChangeNotificationReceiver.notify(vehicleSpeedCmd);

        verify(mListener).onSpeedChanged(SPEED_UNKNOWN_VALUE);
        clearInvocations(mListener);
    }

    @Test
    public void must_notify_the_listener_with_zero_speed_upon_speed_VSO_SIG_SNA_command() {
        final int ZERO_VEHICLE_SPEED = 0;

        CpuCommand vehicleSpeedCmd = getVehicleSpeedCpuCommand(SPEED_VSO_SIG_SNA, true);

        mCommonSpeedChangeNotificationReceiver.notify(vehicleSpeedCmd);

        verify(mListener).onSpeedChanged(ZERO_VEHICLE_SPEED);
        clearInvocations(mListener);
    }

    @Test
    public void should_handle_speed_as_KPH_in_case_of_metric_byte_outside_the_range() {

        for (int speedToNotify = 0; speedToNotify <= MAX_CPUCOMM_VEHICLE_SPEED; ++speedToNotify) {
            CpuCommand vehicleSpeedCmd = getVehicleSpeedCpuCommand(speedToNotify, null);

            mCommonSpeedChangeNotificationReceiver.notify(vehicleSpeedCmd);

            verify(mListener).onSpeedChanged(speedToNotify);
            clearInvocations(mListener);
        }
    }

    @Test
    public void listener_should_be_notified_with_KPH_if_metric_byte_is_MPH() {
        for (int speedToNotify = 0; speedToNotify <= MAX_CPUCOMM_VEHICLE_SPEED; ++speedToNotify) {
            CpuCommand vehicleSpeedInMPHCmd = getVehicleSpeedCpuCommand(speedToNotify, false);

            mCommonSpeedChangeNotificationReceiver.notify(vehicleSpeedInMPHCmd);

            verify(mListener).onSpeedChanged(convertMilesToKm(speedToNotify));
            clearInvocations(mListener);
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void must_throw_an_exception_if_received_cmd_with_speed_out_of_range() {
        CpuCommand outOfRangeSpeedCmd = getVehicleSpeedCpuCommand(SPEED_UNKNOWN_VALUE + 1, true);

        mCommonSpeedChangeNotificationReceiver.notify(outOfRangeSpeedCmd);
    }

    private CpuCommand getVehicleSpeedCpuCommand(int speed, Boolean isMetric) {
        byte[] speedForCmd = ByteBuffer.allocate(4).putInt(speed).array();

        byte[] cmdData = new byte[SIZE_OF_SPEED_CMD_DATA];
        cmdData[0] = speedForCmd[2];
        cmdData[1] = speedForCmd[3];
        if (isMetric != null) {
            cmdData[2] = (byte) (isMetric ? UNIT_OF_VEHICLE_SPEED_KPH : UNIT_OF_VEHICLE_SPEED_MPH);
        } else {
            // set out of range value
            cmdData[2] = 3;
        }

        // In this tests, cmd and subCmd is unnecessary
        return new CpuCommand(0, 0, cmdData);
    }

    private int convertMilesToKm(int speedInMiles) {
        double acc = (double) speedInMiles * KILOMETERS_IN_MILE;
        return (int) Math.round(acc);
    }
}
