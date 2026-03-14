/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.configprovider;

public enum EArchitectureType {
    ATL_LO,
    ATL_MI,
    ATL_HI,
    PNET,
    CUSW,
    UNKNOWN;

    private static final byte ATLANTIS_LOW = 0;
    private static final byte ATLANTIS_MID = 1;
    private static final byte ATLANTIS_HIGH = 2;
    private static final byte ARCH_PNET = 3;
    private static final byte ARCH_CUSW = 4;

    public static EArchitectureType fromByte(byte value) {
        EArchitectureType architectureType = EArchitectureType.UNKNOWN;
        switch(value) {
            case ATLANTIS_LOW:
                architectureType = EArchitectureType.ATL_LO;
                break;
            case ATLANTIS_MID:
                architectureType = EArchitectureType.ATL_MI;
                break;
            case ATLANTIS_HIGH:
                architectureType = EArchitectureType.ATL_HI;
                break;
            case ARCH_PNET:
                architectureType = EArchitectureType.PNET;
                break;
            case ARCH_CUSW:
                architectureType = EArchitectureType.CUSW;
                break;
            default:
                break;
        }
        return architectureType;
    }
}
