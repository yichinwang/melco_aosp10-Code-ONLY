/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.factoryreceiver;

import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.CpuNotificationReceiver;

/**
 * IFactoryReceiver interface is used to create CpuComm receivers depending on hardware factors,
 * such as the CAN bus architecture
 */
public interface IFactoryReceiver {
    CpuNotificationReceiver createParkingBrakeReceiver();

    CpuNotificationReceiver createShiftLeverPositionReceiver();

    CpuNotificationReceiver createSpeedChangeReceiver();
}
