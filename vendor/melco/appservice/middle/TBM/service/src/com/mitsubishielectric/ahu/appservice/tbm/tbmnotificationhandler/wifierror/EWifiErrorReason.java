/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifierror;

import java.util.Arrays;

enum EWifiErrorReason {

    TIMEOUT,
    NON_EXPECTED_FRAME,
    INVALID;

    public static EWifiErrorReason fromByte(byte reason) {
        return Arrays.stream(EWifiErrorReason.values())
                .filter(r -> r.ordinal() == Byte.toUnsignedInt(reason))
                .findFirst()
                .orElse(INVALID);
    }
}
