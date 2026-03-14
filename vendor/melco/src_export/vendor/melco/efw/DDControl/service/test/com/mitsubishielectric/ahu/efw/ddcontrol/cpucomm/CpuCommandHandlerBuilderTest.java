/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.PARKING_BREAK_NOTIFICATION;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.SHIFT_LEVER_POSITION_NOTIFICATION;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.VEHICLE_SPEED_NOTIFICATION;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.factoryreceiver.IFactoryReceiver;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.JudgmentConfig;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.util.Arrays;
import java.util.List;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/** CpuCommandHandlerBuilderTest. */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
})
@PrepareForTest(JudgmentConfig.class)
public class CpuCommandHandlerBuilderTest {
    @Mock private JudgmentConfig mJudgmentConfig;

    @Mock private IFactoryReceiver mFactoryReceiver;

    private CpuCommandAbstractHandler getCpuCommandAbstractHandler() {
        return new CpuCommandHandlerBuilder().build(mFactoryReceiver, mJudgmentConfig);
    }

    @Test
    public void must_construct_handler_for_manual_gearbox_vehicle() {
        when(mJudgmentConfig.isGearboxAutomatic()).thenReturn(false);

        CpuCommandAbstractHandler handler = getCpuCommandAbstractHandler();

        List<CpuCommand> resultManualCarCmdArray =
                Arrays.asList(
                        new CpuCommand(
                                (PARKING_BREAK_NOTIFICATION & 0xFF00) >> 8,
                                PARKING_BREAK_NOTIFICATION & 0x00FF,
                                new byte[0]),
                        new CpuCommand(
                                (VEHICLE_SPEED_NOTIFICATION & 0xFF00) >> 8,
                                VEHICLE_SPEED_NOTIFICATION & 0x00FF,
                                new byte[0]));

        Assert.assertArrayEquals(
                resultManualCarCmdArray.toArray(), handler.getSubscriptionList().toArray());
    }

    @Test
    public void must_construct_handler_for_automatic_gearbox_vehicle() {
        when(mJudgmentConfig.isGearboxAutomatic()).thenReturn(true);

        CpuCommandAbstractHandler handler = getCpuCommandAbstractHandler();

        List<CpuCommand> resultAutomaticCarCmdArray =
                Arrays.asList(
                        new CpuCommand(
                                (SHIFT_LEVER_POSITION_NOTIFICATION & 0xFF00) >> 8,
                                SHIFT_LEVER_POSITION_NOTIFICATION & 0x00FF,
                                new byte[0]),
                        new CpuCommand(
                                (VEHICLE_SPEED_NOTIFICATION & 0xFF00) >> 8,
                                VEHICLE_SPEED_NOTIFICATION & 0x00FF,
                                new byte[0]));

        Assert.assertArrayEquals(
                resultAutomaticCarCmdArray.toArray(), handler.getSubscriptionList().toArray());
    }
}
