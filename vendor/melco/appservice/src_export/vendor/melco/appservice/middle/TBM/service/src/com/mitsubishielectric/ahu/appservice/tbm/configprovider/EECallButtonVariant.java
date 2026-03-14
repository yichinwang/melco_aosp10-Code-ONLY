/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.configprovider;

import java.util.Arrays;

public enum EECallButtonVariant {

    SOS,
    HELP,
    UNKNOWN;

    public static EECallButtonVariant fromByte(byte value) {
        return Arrays.stream(EECallButtonVariant.values())
                .filter(buttonVariant -> buttonVariant.ordinal() == Byte.toUnsignedInt(value))
                .findFirst()
                .orElse(UNKNOWN);
    }
}
