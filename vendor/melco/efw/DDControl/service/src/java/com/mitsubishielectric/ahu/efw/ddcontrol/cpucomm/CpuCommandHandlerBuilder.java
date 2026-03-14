/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.PARKING_BREAK_NOTIFICATION;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.PARKING_BREAK_REQUEST;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.SHIFT_LEVER_POSITION_NOTIFICATION;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.SHIFT_LEVER_POSITION_REQUEST;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.VEHICLE_SPEED_NOTIFICATION;

import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.factoryreceiver.IFactoryReceiver;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.JudgmentConfig;

public class CpuCommandHandlerBuilder {
    public CpuCommandAbstractHandler build(
            IFactoryReceiver factoryReceiver, JudgmentConfig config) {
        CpuCommandHandler handler = new CpuCommandHandler();
        handler.registerReceiver(
                VEHICLE_SPEED_NOTIFICATION, 0, factoryReceiver.createSpeedChangeReceiver());

        if (config.isGearboxAutomatic()) {
            handler.registerReceiver(
                    SHIFT_LEVER_POSITION_NOTIFICATION,
                    SHIFT_LEVER_POSITION_REQUEST,
                    factoryReceiver.createShiftLeverPositionReceiver());
        } else {
            handler.registerReceiver(
                    PARKING_BREAK_NOTIFICATION,
                    PARKING_BREAK_REQUEST,
                    factoryReceiver.createParkingBrakeReceiver());
        }

        return handler;
    }
}
