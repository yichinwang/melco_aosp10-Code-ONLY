/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.judgmentconfigproviderfactory.judgmentconfigproviders;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.DECIMAL_ORDER_OF_MATH_MAGNITUDE;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.KILOMETERS_IN_MILE;

import com.mitsubishielectric.ahu.efw.ddcontrol.vehicleconfig.VehicleConfigManagerException;
import com.mitsubishielectric.ahu.efw.ddcontrol.vehicleconfig.VehicleConfigManagerInterface;
import java.util.Objects;

abstract class JudgmentConfigAbstractProvider implements IJudgmentConfigProvider {
    private final VehicleConfigManagerInterface mVehicleConfig;

    private static final String TYPE2_MAX_SPEED = "TYPE2_MAX_SPEED_THRESHOLD";
    private static final String TYPE2_MIN_TIME_THRESHOLD = "TYPE2_MIN_TIME_THRESHOLD";
    private static final String TYPE3_MIN_TIME_THRESHOLD = "DDCONTROL_TYPE3_THRESHOLD_C";
    private static final String TYPE4_MAX_SPEED = "DDCONTROL_TYPE4_THRESHOLD_X";
    private static final String TYPE4_CANCELLATION_SPEED = "DDCONTROL_TYPE4_THRESHOLD_Y";
    private static final String TYPE5_MAX_SPEED = "DDCONTROL_TYPE5_THRESHOLD_X";
    private static final String TYPE5_CANCELLATION_SPEED = "DDCONTROL_TYPE5_THRESHOLD_Y";
    private static final String TYPE6_MAX_SPEED = "DDCONTROL_TYPE6_THRESHOLD_X";
    private static final String TYPE6_CANCELLATION_SPEED = "DDCONTROL_TYPE6_THRESHOLD_Y";
    private static final String TYPE7_MAX_SPEED = "DDCONTROL_TYPE7_THRESHOLD_F";
    private static final String TYPE7_CANCELLATION_SPEED = "DDCONTROL_TYPE7_THRESHOLD_G";

    protected JudgmentConfigAbstractProvider(VehicleConfigManagerInterface vehicleConfigManager) {
        mVehicleConfig =
                Objects.requireNonNull(
                        vehicleConfigManager,
                        "DDC. "
                                + "JudgmentConfigAbstractProvider(): "
                                + "VehicleConfigManagerInterface is NULL.");
    }

    @Override
    public int getType2MaxSpeed() throws VehicleConfigManagerException {
        return convertMphToKphMultipliedByTen(mVehicleConfig.getByte(TYPE2_MAX_SPEED));
    }

    @Override
    public int getType2MinTimeThreshold() throws VehicleConfigManagerException {
        return mVehicleConfig.getByte(TYPE2_MIN_TIME_THRESHOLD);
    }

    @Override
    public int getType3MinTimeThreshold() throws VehicleConfigManagerException {
        return mVehicleConfig.getByte(TYPE3_MIN_TIME_THRESHOLD);
    }

    @Override
    public int getType4MaxSpeed() throws VehicleConfigManagerException {
        return convertMphToKphMultipliedByTen(mVehicleConfig.getByte(TYPE4_MAX_SPEED));
    }

    @Override
    public int getType4CancelSpeed() throws VehicleConfigManagerException {
        return convertMphToKphMultipliedByTen(mVehicleConfig.getByte(TYPE4_CANCELLATION_SPEED));
    }

    @Override
    public int getType5MaxSpeed() throws VehicleConfigManagerException {
        return convertMphToKphMultipliedByTen(mVehicleConfig.getByte(TYPE5_MAX_SPEED));
    }

    @Override
    public int getType5CancelSpeed() throws VehicleConfigManagerException {
        return convertMphToKphMultipliedByTen(mVehicleConfig.getByte(TYPE5_CANCELLATION_SPEED));
    }

    @Override
    public int getType6MaxSpeed() throws VehicleConfigManagerException {
        return convertMphToKphMultipliedByTen(mVehicleConfig.getByte(TYPE6_MAX_SPEED));
    }

    @Override
    public int getType6CancelSpeed() throws VehicleConfigManagerException {
        return convertMphToKphMultipliedByTen(mVehicleConfig.getByte(TYPE6_CANCELLATION_SPEED));
    }

    @Override
    public int getType7MaxSpeed() throws VehicleConfigManagerException {
        return convertMphToKphMultipliedByTen(mVehicleConfig.getByte(TYPE7_MAX_SPEED));
    }

    @Override
    public int getType7CancelSpeed() throws VehicleConfigManagerException {
        return convertMphToKphMultipliedByTen(mVehicleConfig.getByte(TYPE7_CANCELLATION_SPEED));
    }

    /**
     * Helper method to convert speed DDC gets from VehicleConfig to format used internally.
     *
     * @param speedInMphBytes should be treated as uint8 value of speed in miles per hour.
     * @return speed in KPH * 10, type: int
     */
    private int convertMphToKphMultipliedByTen(byte speedInMphBytes) {
        int speedInMph = (int) speedInMphBytes & 0xFF;
        double acc = (double) speedInMph * KILOMETERS_IN_MILE;
        return (int) Math.round(acc * DECIMAL_ORDER_OF_MATH_MAGNITUDE);
    }
}
