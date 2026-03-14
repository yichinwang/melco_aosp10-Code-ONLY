/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.condition;

public enum UpdateType {
    UNKNOWN(0),
    SILENT(1),
    REGULAR(2),
    CRITICAL(3);

    private final int value;

    private UpdateType(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static UpdateType fromInteger(int value) {
        return UpdateType.values()[value];
    }
}
