/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.common.json;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public enum CanArch {
        UNKNOWN(-1, "Unknown"),
        CAN_ARCH_ALT_LO(0, "ALT_LO"),
        CAN_ARCH_ALT_MI(1, "ALT_MI"),
        CAN_ARCH_ALT_HI(2, "ALT_HI"),
        CAN_ARCH_PNET(3, "PNET"),
        CAN_ARCH_CUSW(4, "CUSW");

    private final int mId;
    private final String mName;

    CanArch(final int id, final String name) {
        mId = id;
        mName = name;
    }

    public int getId() {
        return mId;
    }

    public String getName() {
        return mName;
    }

    public static CanArch create(int id) {
        switch (id) {
            default:
            case -1: return UNKNOWN;
            case 0: return CAN_ARCH_ALT_LO;
            case 1: return CAN_ARCH_ALT_MI;
            case 2: return CAN_ARCH_ALT_HI;
            case 3: return CAN_ARCH_PNET;
            case 4: return CAN_ARCH_CUSW;
        }
    }

    public static CanArch create(String name) {
        switch (name) {
            default:
            case "UNKNOWN": return UNKNOWN;
            case "ALT_LO": return CAN_ARCH_ALT_LO;
            case "ALT_MI": return CAN_ARCH_ALT_MI;
            case "ALT_HI": return CAN_ARCH_ALT_HI;
            case "PNET": return CAN_ARCH_PNET;
            case "CUSW": return CAN_ARCH_CUSW;
        }
    }
}
