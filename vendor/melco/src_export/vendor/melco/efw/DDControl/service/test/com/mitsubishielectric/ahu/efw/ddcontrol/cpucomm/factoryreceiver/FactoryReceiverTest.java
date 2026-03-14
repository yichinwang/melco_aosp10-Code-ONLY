/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.factoryreceiver;

import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.CpuNotificationReceiver;
import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.factoryreceiver.receiver.canarch.common.CommonParkingBrakeNotificationReceiver;
import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.factoryreceiver.receiver.canarch.common.CommonShiftLeverPositionNotificationReceiver;
import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.factoryreceiver.receiver.canarch.common.CommonSpeedChangeNotificationReceiver;
import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.factoryreceiver.receiver.canarch.pnet.PnetShiftLeverPositionNotificationReceiver;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.JudgmentManager;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.ECanArchitecture;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({JudgmentManager.class, MLog.class})
public class FactoryReceiverTest {
    @Mock JudgmentManager mJudgmentManager;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
    }

    private IFactoryReceiver getFactoryReceiverCommonArch() {
        return new FactoryReceiver(mJudgmentManager, ECanArchitecture.COMMON);
    }

    private IFactoryReceiver getFactoryReceiverPNetArch() {
        return new FactoryReceiver(mJudgmentManager, ECanArchitecture.P_NET);
    }

    @Test
    public void expecting_ParkingBrakeReceiver_corresponding_to_can_architecture_Common() {
        CpuNotificationReceiver actual =
                getFactoryReceiverCommonArch().createParkingBrakeReceiver();

        Assert.assertTrue(actual instanceof CommonParkingBrakeNotificationReceiver);
    }

    @Test
    public void expecting_ShiftLeverPositionReceiver_corresponding_to_can_architecture_Common() {
        CpuNotificationReceiver actual =
                getFactoryReceiverCommonArch().createShiftLeverPositionReceiver();

        Assert.assertTrue(actual instanceof CommonShiftLeverPositionNotificationReceiver);
    }

    @Test
    public void expecting_SpeedChangeReceiver_corresponding_to_can_architecture_Common() {
        CpuNotificationReceiver actual = getFactoryReceiverCommonArch().createSpeedChangeReceiver();

        Assert.assertTrue(actual instanceof CommonSpeedChangeNotificationReceiver);
    }

    @Test
    public void expecting_ParkingBrakeReceiver_corresponding_to_can_architecture_PNet() {
        CpuNotificationReceiver actual = getFactoryReceiverPNetArch().createParkingBrakeReceiver();

        Assert.assertTrue(actual instanceof CommonParkingBrakeNotificationReceiver);
    }

    @Test
    public void expecting_ShiftLeverPositionReceiver_corresponding_to_can_architecture_PNet() {
        CpuNotificationReceiver actual =
                getFactoryReceiverPNetArch().createShiftLeverPositionReceiver();

        Assert.assertTrue(actual instanceof PnetShiftLeverPositionNotificationReceiver);
    }

    @Test
    public void expecting_SpeedChangeReceiver_corresponding_to_can_architecture_PNet() {
        CpuNotificationReceiver actual = getFactoryReceiverPNetArch().createSpeedChangeReceiver();

        Assert.assertTrue(actual instanceof CommonSpeedChangeNotificationReceiver);
    }
}
