/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.configprovider;

import java.util.Arrays;

public enum EVehicleModel {

    INVALID("Unknown"),
    R1L_TORO226MCA("Toro MCA"),
    R1L_MX("Compass"),
    R1L_RENEGADE("Renegade", new Range((byte) 0x15, (byte) 0x15)),
    R1L_5211("Renegade", new Range((byte) 0x16, Byte.MAX_VALUE)),
    R1L_TIPO("Tipo"),
    R1L_WL("G.Cherokee"),
    R1L_500BEV("500BEV"),
    R1L_DUCATO("250"),
    R1L_BUV("363"),
    R1L_FASTBACK("376"),
    R1L_DUV("598"),
    R1L_DT22("DT", new Range((byte) 0x16, (byte) 0x16)),
    R1L_DT23("DT", new Range((byte) 0x17, (byte) 0x18)),
    R1L_HDCC22("DJ/D2", new Range((byte) 0x16, (byte) 0x16)),
    R1L_HDCC23("DJ/D2", new Range((byte) 0x17, Byte.MAX_VALUE)),
    R1L_RAM1500("DS"),
    R1L_PACIFICA("RU"),
    R1L_PROMASTER("637MCA"),
    R1L_DT25("DT", new Range((byte) 0x19, Byte.MAX_VALUE));

    private final String mModelName;
    private final Range mModelYearRange;

    EVehicleModel(String modelName, Range modelYearRange) {
        mModelName = modelName;
        mModelYearRange = modelYearRange;
    }

    EVehicleModel(String modelName) {
        this(modelName, new AnyRange());
    }

    public String getVehicleModelName() {
        return mModelName;
    }

    public static EVehicleModel fromVehicleConfigData(String modelValue, byte modelYear) {
        return Arrays.stream(EVehicleModel.values())
                .filter(vehicle -> vehicle.mModelName.equals(modelValue))
                .filter(vehicle -> vehicle.mModelYearRange.contains(modelYear))
                .findFirst()
                .orElse(INVALID);
    }

    private static class Range {

        private final byte mStart;
        private final byte mEnd;

        public Range(byte start, byte end) {
            mStart = start;
            mEnd = end;
        }

        public boolean contains(byte value) {
            return value >= mStart && value <= mEnd;
        }
    }

    private static class AnyRange extends Range {

        public AnyRange() {
            super(Byte.MIN_VALUE, Byte.MAX_VALUE);
        }

        @Override
        public boolean contains(byte value) {
            return true;
        }
    }
}
