/**
 * @file HvacCpuComServiceConstants.java
 * @brief Contains constants related to cpucom signals.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED.
 * @author Nagarjuna
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief Contains constants for cpucom signal.
 */
public class HvacCpuComServiceConstants {

    /*
     * Id for Common Press.
     */
    @IntDef({
        PressStatus.PRESSED,
        PressStatus.NOT_PRESSED
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PressStatus {
        byte NOT_PRESSED = 0x00;
        byte PRESSED = 0x01;
    }


    /*
     * Id for Common Indication Status.
     */
    @IntDef({
        CommonIndicationStatus.OFF,
        CommonIndicationStatus.ON,
        CommonIndicationStatus.BLINK,
        CommonIndicationStatus.SNA
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface CommonIndicationStatus {
        byte OFF = 0x00;
        byte ON = 0x01;
        byte BLINK = 0x02;
        byte SNA = 0x03;
    }

    /*
     * Id for Mode Indication Status (Tri-Mode).
     */
    @IntDef({
        TriModeIndicationStatus.DEFROST,
        TriModeIndicationStatus.VENT_DEFROST,
        TriModeIndicationStatus.VENT,
        TriModeIndicationStatus.FLOOR_VENT,
        TriModeIndicationStatus.FLOOR,
        TriModeIndicationStatus.BILVI_FLOOR,
        TriModeIndicationStatus.BILVI,
        TriModeIndicationStatus.PANEL_BILVI,
        TriModeIndicationStatus.PANEL,
        TriModeIndicationStatus.SNA
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TriModeIndicationStatus {
        byte DEFROST = 0x00;
        byte VENT_DEFROST = 0x01;
        byte VENT = 0x02;
        byte FLOOR_VENT = 0x03;
        byte FLOOR = 0x04;
        byte BILVI_FLOOR = 0x05;
        byte BILVI = 0x06;
        byte PANEL_BILVI = 0x07;
        byte PANEL = 0x08;
        byte SNA = 0x09;
    }


    /*
     * Id for Defrost Indication Status.
     */
    @IntDef({
        DefrostIndicationStatus.OFF,
        DefrostIndicationStatus.ON,
        DefrostIndicationStatus.SNA
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface DefrostIndicationStatus {
        byte OFF = 0x00;
        byte ON = 0x01;
        byte SNA = 0x0F;
    }

    /*
     * Id for Mode Indication Status (Hvac Power).
     */
    @IntDef({
        PowerIndicationStatus.OFF,
        PowerIndicationStatus.AUTO_MODE_AUTO,
        PowerIndicationStatus.AUTO_MODE_MAIN,
        PowerIndicationStatus.MANUAL_MODE_AUTO,
        PowerIndicationStatus.MANUAL_MODE_MAIN,
        PowerIndicationStatus.SNA
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PowerIndicationStatus {
        int OFF = 0x00;
        int AUTO_MODE_AUTO = 0x01;
        int AUTO_MODE_MAIN = 0x02;
        int MANUAL_MODE_AUTO = 0x03;
        int MANUAL_MODE_MAIN = 0x004;
        int SNA = 0x00F;
    }

    /**
     * Constant for cpu com Press Status of Air flow Mode.
     */
    @IntDef({AirFlowModeRequest.NO_CHANGE,
        AirFlowModeRequest.DEFROST,
        AirFlowModeRequest.MIX_DEFROST,
        AirFlowModeRequest.MIX,
        AirFlowModeRequest.FLOOR_MIX,
        AirFlowModeRequest.FLOOR,
        AirFlowModeRequest.BILVI_FLOOR,
        AirFlowModeRequest.BILVI,
        AirFlowModeRequest.PANEL_BILVI,
        AirFlowModeRequest.PANEL,
        AirFlowModeRequest.PANEL_HILVI,
        AirFlowModeRequest.HILVI,
        AirFlowModeRequest.HILVI_DEFROST,
        AirFlowModeRequest.TRI_LEVEL

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface AirFlowModeRequest {
        int NO_CHANGE = 0x00;
        int DEFROST = 0x01;
        int MIX_DEFROST = 0x02;
        int MIX = 0x03;
        int FLOOR_MIX = 0x04;
        int FLOOR = 0x05;
        int BILVI_FLOOR = 0x06;
        int BILVI = 0x07;
        int PANEL_BILVI = 0x08;
        int PANEL = 0x09;
        int PANEL_HILVI = 0x0A;
        int HILVI = 0x0B;
        int HILVI_DEFROST = 0x0C;
        int TRI_LEVEL = 0x0D;
    }


    /**
     * Constant for Press Status of Temperature and Blower control in Pnet.
     */
    @IntDef({TempBlowerModeRequestPnet.NO_FUNC_RQ,
        TempBlowerModeRequestPnet.INC_RR_TEMP,
        TempBlowerModeRequestPnet.DEC_RR_TEMP,
        TempBlowerModeRequestPnet.RR_TEMP_JUMP,
        TempBlowerModeRequestPnet.SNA
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TempBlowerModeRequestPnet {
        int NO_FUNC_RQ = 0x00;
        int INC_RR_TEMP = 0x07;
        int DEC_RR_TEMP = 0x08;
        int RR_TEMP_JUMP = 0x09;
        int SNA = 0x3F;
    }

    /**
     * Constant for cpu com on user press.
     */
    @IntDef({TempBlowerModeRequest.NO_FUNCTION,
        TempBlowerModeRequest.FT_DRV_TEMP_INC,
        TempBlowerModeRequest.FT_DRV_TEMP_DEC,
        TempBlowerModeRequest.FT_DRV_TEMP_JUMP,
        TempBlowerModeRequest.FT_PSN_TEMP_INC,
        TempBlowerModeRequest.FT_PSN_TEMP_DEC,
        TempBlowerModeRequest.FT_PSN_TEMP_JUMP,
        TempBlowerModeRequest.RR_TEMP_DRV_INC,
        TempBlowerModeRequest.RR_TEMP_DRV_DEC,
        TempBlowerModeRequest.RR_TEMP_DRV_JUMP,
        TempBlowerModeRequest.FT_BLW_INC,
        TempBlowerModeRequest.FT_BLW_DEC,
        TempBlowerModeRequest.FT_BLW_JUMP,
        TempBlowerModeRequest.RR_BLW_INC,
        TempBlowerModeRequest.RR_BLW_DEC,
        TempBlowerModeRequest.RR_BLW_JUMP,
        TempBlowerModeRequest.RR_TEMP_PASS_INC,
        TempBlowerModeRequest.RR_TEMP_PASS_DEC,
        TempBlowerModeRequest.RR_TEMP_PASS_JUMP,
        TempBlowerModeRequest.SNA

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TempBlowerModeRequest {
        int NO_FUNCTION = 0x00;
        int FT_DRV_TEMP_INC = 0x01;
        int FT_DRV_TEMP_DEC = 0x02;
        int FT_DRV_TEMP_JUMP = 0x03;
        int FT_PSN_TEMP_INC = 0x04;
        int FT_PSN_TEMP_DEC = 0x05;
        int FT_PSN_TEMP_JUMP = 0x06;
        int RR_TEMP_DRV_INC = 0x07;
        int RR_TEMP_DRV_DEC = 0x08;
        int RR_TEMP_DRV_JUMP = 0x09;
        int FT_BLW_INC = 0x0A;
        int FT_BLW_DEC = 0x0B;
        int FT_BLW_JUMP = 0x0C;
        int RR_BLW_INC = 0x0D;
        int RR_BLW_DEC = 0x0E;
        int RR_BLW_JUMP = 0x0F;
        int RR_TEMP_PASS_INC = 0x11;
        int RR_TEMP_PASS_DEC = 0x12;
        int RR_TEMP_PASS_JUMP = 0x13;
        int SNA = 0x1F;

    }

    /**
     * Constant for cpu com value relevant to Fan speed.
     */
    @IntDef({BlowerFanSpeedRangeRequest.DEFAULT,
        BlowerFanSpeedRangeRequest.LEVEL_ONE,
        BlowerFanSpeedRangeRequest.LEVLE_TWO,
        BlowerFanSpeedRangeRequest.LEVEL_THREE,
        BlowerFanSpeedRangeRequest.LEVEL_FOUR,
        BlowerFanSpeedRangeRequest.LEVEL_FIVE,
        BlowerFanSpeedRangeRequest.LEVEL_SIX,
        BlowerFanSpeedRangeRequest.LEVEL_SEVEN
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface BlowerFanSpeedRangeRequest {
        int DEFAULT = 0x00;
        int LEVEL_ONE = 0x01;
        int LEVLE_TWO = 0x02;
        int LEVEL_THREE = 0x03;
        int LEVEL_FOUR = 0x04;
        int LEVEL_FIVE = 0x05;
        int LEVEL_SIX = 0x06;
        int LEVEL_SEVEN = 0x07;

    }

    /**
     * Constant for Press Status of Temperature Celsius range.
     */
    @IntDef({
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CpucomCelsiusValues {
        byte FULL_COLD_PNET = 0x00;
        byte FULL_COLD = 0x01;
        byte LEVEL_16 = 0x10;
        byte LEVEL_16_5 = 0x11;
        byte LEVEL_17 = 0x12;
        byte LEVEL_17_5 = 0x13;
        byte LEVEL_18 = 0x14;
        byte LEVEL_18_5 = 0x15;
        byte LEVEL_19 = 0x16;
        byte LEVEL_19_5 = 0x17;
        byte LEVEL_20 = 0x18;
        byte LEVEL_20_5 = 0x19;
        byte LEVEL_21 = 0x1A;
        byte LEVEL_21_5 = 0x1B;
        byte LEVEL_22 = 0x1C;
        byte LEVEL_22_5 = 0x1D;
        byte LEVEL_23 = 0x1E;
        byte LEVEL_23_5 = 0x1F;
        byte LEVEL_24 = 0x20;
        byte LEVEL_24_5 = 0x21;
        byte LEVEL_25 = 0x22;
        byte LEVEL_25_5 = 0x23;
        byte LEVEL_26 = 0x24;
        byte LEVEL_26_5 = 0x25;
        byte LEVEL_27 = 0x26;
        byte LEVEL_27_5 = 0x27;
        byte LEVEL_28 = 0x28;
        byte FULL_HOT = 0x3E;
        byte FULL_HOT_PNET = 0x7E;
    }

    /**
     * Constant for Press Status of Temperature Fahrenheit range.
     */
    @IntDef({
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CpucomFahrenheitValues {
        int FULL_COLD_PNET = 0x00;
        int FULL_COLD = 0x01;
        int LEVEL_60 = 0x10;
        int LEVEL_61 = 0x11;
        int LEVEL_62 = 0x12;
        int LEVEL_63 = 0x13;
        int LEVEL_64 = 0x14;
        int LEVEL_65 = 0x15;
        int LEVEL_66 = 0x16;
        int LEVEL_67 = 0x17;
        int LEVEL_68 = 0x18;
        int LEVEL_69 = 0x19;
        int LEVEL_70 = 0x1A;
        int LEVEL_71 = 0x1B;
        int LEVEL_72 = 0x1C;
        int LEVEL_73 = 0x1D;
        int LEVEL_74 = 0x1E;
        int LEVEL_75 = 0x1F;
        int LEVEL_76 = 0x20;
        int LEVEL_77 = 0x21;
        int LEVEL_78 = 0x22;
        int LEVEL_79 = 0x23;
        int LEVEL_80 = 0x24;
        int LEVEL_81 = 0x25;
        int LEVEL_82 = 0x26;
        int LEVEL_83 = 0x27;
        int LEVEL_84 = 0x28;
        int FULL_HOT = 0x3E;
        int FULL_HOT_PNET = 0x7E;
    }

    /**
     * Constant for Press Status of Temperature Manual range.
     */
    @IntDef({
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CpucomManualValues {
        int FULL_COLD_PNET = 0x00;
        int FULL_COLD = 0x01;
        int LEVEL_4 = 0x10;
        int LEVEL_8 = 0x11;
        int LEVEL_12 = 0x12;
        int LEVEL_15 = 0x13;
        int LEVEL_19 = 0x14;
        int LEVEL_23 = 0x15;
        int LEVEL_27 = 0x16;
        int LEVEL_31 = 0x17;
        int LEVEL_35 = 0x18;
        int LEVEL_38 = 0x19;
        int LEVEL_42 = 0x1A;
        int LEVEL_46 = 0x1B;
        int LEVEL_50 = 0x1C;
        int LEVEL_54 = 0x1D;
        int LEVEL_58 = 0x1E;
        int LEVEL_62 = 0x1F;
        int LEVEL_65 = 0x20;
        int LEVEL_69 = 0x21;
        int LEVEL_73 = 0x22;
        int LEVEL_77 = 0x23;
        int LEVEL_81 = 0x24;
        int LEVEL_85 = 0x25;
        int LEVEL_88 = 0x26;
        int LEVEL_92 = 0x27;
        int LEVEL_96 = 0x28;
        int FULL_HOT = 0x3E;
        int FULL_HOT_PNET = 0x7E;
    }

    /**
     * Constant for Temperature Cpu com response data.
     */
    @IntDef({
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TemperatureCpuComResponseData {
        byte INTIALIZATION = 0x00;
        byte FULL_COLD_01 = 0x01;
        byte FULL_COLD_02 = 0x02;
        byte FULL_COLD_03 = 0x03;
        byte FULL_COLD_04 = 0x04;
        byte FULL_COLD_05 = 0x05;
        byte FULL_COLD_06 = 0x06;
        byte FULL_COLD_07 = 0x07;
        byte FULL_COLD_08 = 0x08;
        byte FULL_COLD_09 = 0x09;
        byte LOW_LEVEL_1 = 0X0A;
        byte LOW_LEVEL_2 = 0X0B;
        byte LOW_LEVEL_3 = 0X0C;
        byte LOW_LEVEL_4 = 0X0D;
        byte LOW_LEVEL_5 = 0X0E;
        byte LOW_LEVEL_6 = 0X0F;
        byte LEVEL_1 = 0x10;
        byte LEVEL_2 = 0x11;
        byte LEVEL_3 = 0x12;
        byte LEVEL_4 = 0x13;
        byte LEVEL_5 = 0x14;
        byte LEVEL_6 = 0x15;
        byte LEVEL_7 = 0x16;
        byte LEVEL_8 = 0x17;
        byte LEVEL_9 = 0x18;
        byte LEVEL_10 = 0x19;
        byte LEVEL_1A = 0x1A;
        byte LEVEL_1B = 0x1B;
        byte LEVEL_1C = 0x1C;
        byte LEVEL_1D = 0x1D;
        byte LEVEL_1E = 0x1E;
        byte LEVEL_1F = 0x1F;
        byte LEVEL_20 = 0x20;
        byte LEVEL_21 = 0x21;
        byte LEVEL_22 = 0x22;
        byte LEVEL_23 = 0x23;
        byte LEVEL_24 = 0x24;
        byte LEVEL_25 = 0x25;
        byte LEVEL_26 = 0x26;
        byte LEVEL_27 = 0x27;
        byte LEVEL_28 = 0x28;
        byte FULL_HOT_29 = 0x29;
        byte FULL_HOT_2A = 0x2A;
        byte FULL_HOT_2B = 0x2B;
        byte FULL_HOT_2C = 0x2C;
        byte FULL_HOT_2D = 0x2D;
        byte FULL_HOT_2E = 0x2E;
        byte FULL_HOT_2F = 0x2F;
        byte FULL_HOT_30 = 0x30;
        byte FULL_HOT_31 = 0x31;
        byte FULL_HOT_32 = 0x32;
        byte FULL_HOT_33 = 0x33;
        byte FULL_HOT_34 = 0x34;
        byte FULL_HOT_35 = 0x35;
        byte FULL_HOT_36 = 0x36;
        byte FULL_HOT_37 = 0x37;
        byte FULL_HOT_38 = 0x38;
        byte FULL_HOT_39 = 0x39;
        byte FULL_HOT_3A = 0x3A;
        byte FULL_HOT_3B = 0x3B;
        byte FULL_HOT_3C = 0x3C;
        byte FULL_HOT_3D = 0x3D;
        byte FULL_HOT_3E = 0x3E;
        byte SNA = 0x3F;
    }

    /**
     * Constant for Temperature Cpu com response data for Pnet.
     */
    @IntDef({
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TemperatureCpuComResponseDataPnet {
        byte FULL_COLD_00 = 0x00;
        byte FULL_COLD_01 = 0x01;
        byte FULL_COLD_02 = 0x02;
        byte FULL_COLD_03 = 0x03;
        byte FULL_COLD_04 = 0x04;
        byte FULL_COLD_05 = 0x05;
        byte FULL_COLD_06 = 0x06;
        byte FULL_COLD_07 = 0x07;
        byte FULL_COLD_08 = 0x08;
        byte FULL_COLD_09 = 0x09;
        byte FULL_COLD_0A = 0x0A;
        byte FULL_COLD_0B = 0x0B;
        byte FULL_COLD_0C = 0x0C;
        byte FULL_COLD_0D = 0x0D;
        byte FULL_COLD_0E = 0x0E;
        byte FULL_COLD_0F = 0x0F;
        byte LEVEL_1 = 0x10;
        byte LEVEL_2 = 0x11;
        byte LEVEL_3 = 0x12;
        byte LEVEL_4 = 0x13;
        byte LEVEL_5 = 0x14;
        byte LEVEL_6 = 0x15;
        byte LEVEL_7 = 0x16;
        byte LEVEL_8 = 0x17;
        byte LEVEL_9 = 0x18;
        byte LEVEL_10 = 0x19;
        byte LEVEL_1A = 0x1A;
        byte LEVEL_1B = 0x1B;
        byte LEVEL_1C = 0x1C;
        byte LEVEL_1D = 0x1D;
        byte LEVEL_1E = 0x1E;
        byte LEVEL_1F = 0x1F;
        byte LEVEL_20 = 0x20;
        byte LEVEL_21 = 0x21;
        byte LEVEL_22 = 0x22;
        byte LEVEL_23 = 0x23;
        byte LEVEL_24 = 0x24;
        byte LEVEL_25 = 0x25;
        byte LEVEL_26 = 0x26;
        byte LEVEL_27 = 0x27;
        byte LEVEL_28 = 0x28;
        byte FULL_HOT_29 = 0x29;
        byte FULL_HOT_2A = 0x2A;
        byte FULL_HOT_2B = 0x2B;
        byte FULL_HOT_2C = 0x2C;
        byte FULL_HOT_2D = 0x2D;
        byte FULL_HOT_2E = 0x2E;
        byte FULL_HOT_2F = 0x2F;
        byte FULL_HOT_30 = 0x30;
        byte FULL_HOT_31 = 0x31;
        byte FULL_HOT_32 = 0x32;
        byte FULL_HOT_33 = 0x33;
        byte FULL_HOT_34 = 0x34;
        byte FULL_HOT_35 = 0x35;
        byte FULL_HOT_36 = 0x36;
        byte FULL_HOT_37 = 0x37;
        byte FULL_HOT_38 = 0x38;
        byte FULL_HOT_39 = 0x39;
        byte FULL_HOT_3A = 0x3A;
        byte FULL_HOT_3B = 0x3B;
        byte FULL_HOT_3C = 0x3C;
        byte FULL_HOT_3D = 0x3D;
        byte FULL_HOT_3E = 0x3E;
        byte FULL_HOT_3F = 0x3F;
        byte FULL_HOT_40 = 0x40;
        byte FULL_HOT_41 = 0x41;
        byte FULL_HOT_42 = 0x42;
        byte FULL_HOT_43 = 0x43;
        byte FULL_HOT_44 = 0x44;
        byte FULL_HOT_45 = 0x45;
        byte FULL_HOT_46 = 0x46;
        byte FULL_HOT_47 = 0x47;
        byte FULL_HOT_48 = 0x48;
        byte FULL_HOT_49 = 0x49;
        byte FULL_HOT_4A = 0x4A;
        byte FULL_HOT_4B = 0x4B;
        byte FULL_HOT_4C = 0x4C;
        byte FULL_HOT_4D = 0x4D;
        byte FULL_HOT_4E = 0x4E;
        byte FULL_HOT_4F = 0x4F;
        byte FULL_HOT_50 = 0x50;
        byte FULL_HOT_51 = 0x51;
        byte FULL_HOT_52 = 0x52;
        byte FULL_HOT_53 = 0x53;
        byte FULL_HOT_54 = 0x54;
        byte FULL_HOT_55 = 0x55;
        byte FULL_HOT_56 = 0x56;
        byte FULL_HOT_57 = 0x57;
        byte FULL_HOT_58 = 0x58;
        byte FULL_HOT_59 = 0x59;
        byte FULL_HOT_5A = 0x5A;
        byte FULL_HOT_5B = 0x5B;
        byte FULL_HOT_5C = 0x5C;
        byte FULL_HOT_5D = 0x5D;
        byte FULL_HOT_5E = 0x5E;
        byte FULL_HOT_5F = 0x5F;
        byte FULL_HOT_60 = 0x60;
        byte FULL_HOT_61 = 0x61;
        byte FULL_HOT_62 = 0x62;
        byte FULL_HOT_63 = 0x63;
        byte FULL_HOT_64 = 0x64;
        byte FULL_HOT_65 = 0x65;
        byte FULL_HOT_66 = 0x66;
        byte FULL_HOT_67 = 0x67;
        byte FULL_HOT_68 = 0x68;
        byte FULL_HOT_69 = 0x69;
        byte FULL_HOT_6A = 0x6A;
        byte FULL_HOT_6B = 0x6B;
        byte FULL_HOT_6C = 0x6C;
        byte FULL_HOT_6D = 0x6D;
        byte FULL_HOT_6E = 0x6E;
        byte FULL_HOT_6F = 0x6F;
        byte FULL_HOT_70 = 0x70;
        byte FULL_HOT_71 = 0x71;
        byte FULL_HOT_72 = 0x72;
        byte FULL_HOT_73 = 0x73;
        byte FULL_HOT_74 = 0x74;
        byte FULL_HOT_75 = 0x75;
        byte FULL_HOT_76 = 0x76;
        byte FULL_HOT_77 = 0x77;
        byte FULL_HOT_78 = 0x78;
        byte FULL_HOT_79 = 0x79;
        byte FULL_HOT_7A = 0x7A;
        byte FULL_HOT_7B = 0x7B;
        byte FULL_HOT_7C = 0x7C;
        byte FULL_HOT_7D = 0x7D;
        byte FULL_HOT_7E = 0x7E;
        byte SNA = 0x7F;
    }

}
