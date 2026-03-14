/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.configprovider;

public enum EACallButtonConfig {
    ABSENT,
    HARD_WIRED_TBM_DIRECT,
    HARD_WIRED_HU_SELECTION,
    REMOTE_TBM_DIRECT,
    REMOTE_HU_SELECTION,
    NOT_USED;

    private static final byte ACALL_BUT_ABSENT = 0;
    private static final byte ACALL_BUT_HARD_WIRED_TBM_DIRECT = 1;
    private static final byte ACALL_BUT_HARD_WIRED_HU_SELECTION = 2;
    private static final byte ACALL_BUT_REMOTE_TBM_DIRECT = 3;
    private static final byte ACALL_BUT_REMOTE_HU_SELECTION = 4;

    public static EACallButtonConfig fromByte(byte value) {
        EACallButtonConfig buttonConfig = EACallButtonConfig.NOT_USED;
        switch(value) {
            case ACALL_BUT_ABSENT:
                buttonConfig = EACallButtonConfig.ABSENT;
                break;
            case ACALL_BUT_HARD_WIRED_TBM_DIRECT:
                buttonConfig = EACallButtonConfig.HARD_WIRED_TBM_DIRECT;
                break;
            case ACALL_BUT_HARD_WIRED_HU_SELECTION:
                buttonConfig = EACallButtonConfig.HARD_WIRED_HU_SELECTION;
                break;
            case ACALL_BUT_REMOTE_TBM_DIRECT:
                buttonConfig = EACallButtonConfig.REMOTE_TBM_DIRECT;
                break;
            case ACALL_BUT_REMOTE_HU_SELECTION:
                buttonConfig = EACallButtonConfig.REMOTE_HU_SELECTION;
                break;
            default:
                break;
        }
        return buttonConfig;
    }
}
