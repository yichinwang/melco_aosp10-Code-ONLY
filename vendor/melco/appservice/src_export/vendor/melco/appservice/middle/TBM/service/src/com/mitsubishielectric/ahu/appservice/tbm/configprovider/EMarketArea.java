/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.configprovider;

import java.util.Arrays;

public enum EMarketArea {

    NAFTA,
    EMEA,
    LATAM,
    APAC,
    UNKNOWN;

    public static EMarketArea fromByte(byte value) {
        return Arrays.stream(EMarketArea.values())
                .filter(area -> area.ordinal() == Byte.toUnsignedInt(value))
                .findFirst()
                .orElse(UNKNOWN);
    }
}
