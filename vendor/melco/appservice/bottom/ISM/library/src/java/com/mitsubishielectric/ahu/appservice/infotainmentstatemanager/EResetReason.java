/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

public enum EResetReason {
    NoReset,
    VCPUReset,
    HighVoltage,
    LowVoltage,
    MainSanity,
    HUHighTemp,
    ManualReset,
    FactoryReset,
    ResetByResetReq,
    Other;

    private static final String SysVCPUReset = "SYS_VCPURESET";
    private static final String SysHighVoltage = "SYS_HIGHVOL";
    private static final String SysLowVoltage = "SYS_LOWVOL";
    private static final String SysHUHighTemp = "SYS_HIGHTEMP";
    private static final String SysMainSanity = "SYS_AFTER_SANITY";
    private static final String SysResetByResetReq = "SYS_RESETREQ";
    private static final String SysOther = "SYS_OTHERRESET";

    public static String getSysTag(EResetReason reason) throws IllegalArgumentException {
        String tag = new String();

        switch (reason) {
            case VCPUReset:
                tag = SysVCPUReset;
                break;
            case HighVoltage:
                tag = SysHighVoltage;
                break;
            case LowVoltage:
                tag = SysLowVoltage;
                break;
            case HUHighTemp:
                tag = SysHUHighTemp;
                break;
            case MainSanity:
                tag = SysMainSanity;
                break;
            case ResetByResetReq:
                tag = SysResetByResetReq;
                break;
            case Other:
                tag = SysOther;
                break;
            default:
                throw new IllegalArgumentException();
        }
        return tag;
    }

    private static final int CpuCom_NoReset = 0;
    private static final int CpuCom_VCPUReset = 1;
    private static final int CpuCom_HighVoltage = 2;
    private static final int CpuCom_LowVoltage = 3;
    private static final int CpuCom_MainSanity = 4;
    private static final int CpuCom_HUHighTemp = 5;
    private static final int CpuCom_ManualReset = 6;
    private static final int CpuCom_FactoryReset = 7;
    private static final int CpuCom_ResetByReset = 8;
    private static final int CpuCom_Other = 0xFF;

    public static EResetReason fromInt(int cpuComValue) throws IllegalArgumentException {
        EResetReason state = EResetReason.Other;

        switch (cpuComValue) {
            case CpuCom_NoReset:
                state = NoReset;
                break;
            case CpuCom_VCPUReset:
                state = VCPUReset;
                break;
            case CpuCom_HighVoltage:
                state = HighVoltage;
                break;
            case CpuCom_LowVoltage:
                state = LowVoltage;
                break;
            case CpuCom_MainSanity:
                state = MainSanity;
                break;
            case CpuCom_HUHighTemp:
                state = HUHighTemp;
                break;
            case CpuCom_ManualReset:
                state = ManualReset;
                break;
            case CpuCom_FactoryReset:
                state = FactoryReset;
                break;
            case CpuCom_ResetByReset:
                state = ResetByResetReq;
                break;
            case CpuCom_Other:
                state = Other;
                break;
            default:
                throw new IllegalArgumentException();
        }
        return state;
    }
}
