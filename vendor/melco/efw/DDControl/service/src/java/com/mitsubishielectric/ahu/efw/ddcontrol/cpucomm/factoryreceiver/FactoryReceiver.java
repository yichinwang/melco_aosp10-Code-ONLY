/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.factoryreceiver;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.CAN_ARCHITECTURE_JC_PROVIDER_FACTORY_INITIALIZE;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_SRV_FUNCTION_ID;

import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.CpuNotificationReceiver;
import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.factoryreceiver.receiver.canarch.common.CommonParkingBrakeNotificationReceiver;
import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.factoryreceiver.receiver.canarch.common.CommonShiftLeverPositionNotificationReceiver;
import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.factoryreceiver.receiver.canarch.common.CommonSpeedChangeNotificationReceiver;
import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.factoryreceiver.receiver.canarch.pnet.PnetShiftLeverPositionNotificationReceiver;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.JudgmentNotificationReceiverInterface;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.ECanArchitecture;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * FactoryReceiver class is used to create CpuComm receivers depending on the CAN bus architecture
 */
public final class FactoryReceiver implements IFactoryReceiver {
    private final JudgmentNotificationReceiverInterface mReceiver;
    private final Supplier<CpuNotificationReceiver> mParkingBrakeReceiverCreator;
    private final Supplier<CpuNotificationReceiver> mShiftLeverPositionReceiverCreator;
    private final Supplier<CpuNotificationReceiver> mSpeedChangeReceiverCreator;

    public FactoryReceiver(
            JudgmentNotificationReceiverInterface judgmentReceiver,
            ECanArchitecture canArchitecture) {
        mReceiver =
                Objects.requireNonNull(
                        judgmentReceiver,
                        "DDC. FactoryReceiver(): "
                                + "JudgmentNotificationReceiverInterface is NULL.");
        Objects.requireNonNull(
                canArchitecture, "DDC. FactoryReceiver(): ECanArchitecture is NULL.");

        MLog.i(
                DDC_SRV_FUNCTION_ID,
                CAN_ARCHITECTURE_JC_PROVIDER_FACTORY_INITIALIZE,
                canArchitecture.toString());

        mParkingBrakeReceiverCreator = () -> new CommonParkingBrakeNotificationReceiver(mReceiver);
        mSpeedChangeReceiverCreator = () -> new CommonSpeedChangeNotificationReceiver(mReceiver);
        mShiftLeverPositionReceiverCreator = configureShiftLeverCreator(canArchitecture);
    }

    private Supplier<CpuNotificationReceiver> configureShiftLeverCreator(
            ECanArchitecture canArchitecture) {
        Supplier<CpuNotificationReceiver> result;

        if (canArchitecture == ECanArchitecture.P_NET) {
            result = () -> new PnetShiftLeverPositionNotificationReceiver(mReceiver);
        } else {
            result = () -> new CommonShiftLeverPositionNotificationReceiver(mReceiver);
        }

        return result;
    }

    @Override
    public CpuNotificationReceiver createParkingBrakeReceiver() {
        return mParkingBrakeReceiverCreator.get();
    }

    @Override
    public CpuNotificationReceiver createShiftLeverPositionReceiver() {
        return mShiftLeverPositionReceiverCreator.get();
    }

    @Override
    public CpuNotificationReceiver createSpeedChangeReceiver() {
        return mSpeedChangeReceiverCreator.get();
    }
}
