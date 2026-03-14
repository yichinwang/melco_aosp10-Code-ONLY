/**
 * @file HvacServiceInterfaceConstants.java
 * @brief HvacServiceInterfaceConstants class holds the constants.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Nagarjuna
 */

package com.mitsubishielectric.ahu.lib.hvacserviceinterface;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;



/**
 * @brief HvacServiceInterfaceConstants.java
 *        HvacServiceInterfaceConstants contains functionality to provide ids for Hvac settings.
 */
public class HvacServiceInterfaceConstants {

    /**
     * Constant to check default setting value.
     */
    public static final int DEFAULT_SETTING_VALUE = 0;

    /**
     * Constant to hold zero index value.
     */
    public static final int INDEX_ZERO = 0;

    /**
     * Constant to denote invalid int value.
     */
    public static final int INVALID_VALUE = -1;

    /**
     * Constant to denote valid int value.
     */
    public static final int VALID_VALUE = 1;


    /**
     * Constant for Hvac availability complete status.
     */
    public static final int HVAC_AVAILABILITY_COMPLETE = 1;

    /**
     * Constant for Hvac Features.
     */
    @IntDef({FeatureKind.SETTINGS_SNA,
        FeatureKind.INITIAL,
        FeatureKind.AIR_CONDITION,
        FeatureKind.MAX_AIR_CONDITION,
        FeatureKind.FRONT_AUTO_TEMPERATURE,
        FeatureKind.REAR_AUTO_TEMPERATURE,
        FeatureKind.RECIRCULATION,
        FeatureKind.TRI_MODE_WINDSHIELD,
        FeatureKind.TRI_MODE_PANEL,
        FeatureKind.TRI_MODE_FLOOR,
        FeatureKind.FT_HVAC_MD_STAT,
        FeatureKind.SYNC,
        FeatureKind.HVAC_POWER,
        FeatureKind.REAR_HVAC_POWER,
        FeatureKind.FRONT_DEFROST,
        FeatureKind.REAR_DEFROST,
        FeatureKind.MAX_DEFROST,
        FeatureKind.REAR_MODE_PRESS_FRONT,
        FeatureKind.REAR_MODE_PRESS_REAR,
        FeatureKind.AIR_FLOW_MODE_PANEL,
        FeatureKind.AIR_FLOW_MODE_FLOOR,
        FeatureKind.AIR_FLOW_MODE_BILVI,
        FeatureKind.AIR_FLOW_MODE_MIX,
        FeatureKind.AIR_FLOW_MODE_WINDSHIELD,
        FeatureKind.TRI_MODE,
        FeatureKind.AIR_FLOW_MODE,
        FeatureKind.FRONT_BLOWER_CONTROL,
        FeatureKind.FRONT_BLOWER_INCREASE,
        FeatureKind.FRONT_BLOWER_DECREASE,
        FeatureKind.FRONT_BLOWER_SELECT,
        FeatureKind.REAR_BLOWER_CONTROL,
        FeatureKind.REAR_BLOWER_INCREASE,
        FeatureKind.REAR_BLOWER_DECREASE,
        FeatureKind.REAR_BLOWER_SELECT,
        FeatureKind.REAR_MODE_PANEL,
        FeatureKind.REAR_MODE_FLOOR,
        FeatureKind.DRIVER_TEMP_CTRL,
        FeatureKind.PASS_TEMP_CTRL,
        FeatureKind.TEMP_UNIT,
        FeatureKind.FRONT_TEMPERATURE,
        FeatureKind.FRONT_TEMPERATURE_INCREASE,
        FeatureKind.FRONT_TEMPERATURE_DECREASE,
        FeatureKind.FRONT_TEMPERATURE_SELECT,
        FeatureKind.REAR_TEMPERATURE,
        FeatureKind.REAR_TEMPERATURE_INCREASE,
        FeatureKind.REAR_TEMPERATURE_DECREASE,
        FeatureKind.REAR_TEMPERATURE_SELECT,
        FeatureKind.REAR_MODE,
        FeatureKind.REAR_LEFT_TEMP_CTRL,
        FeatureKind.REAR_RIGHT_TEMP_CTRL,
        FeatureKind.TEMP_WORKING_CONDITION,
        FeatureKind.AIR_FLOW_MODE_AUTO,
        FeatureKind.MAINTENANCE_MODE_WORKING_CONDITION,
        FeatureKind.AIR_FLOW_MODE_DEFROST,
        FeatureKind.REAR_SYNC,
        FeatureKind.REAR_LOCK,
        FeatureKind.REAR_HVAC_AUTO_STAT,
        FeatureKind.WORKING_CONDITION,
        FeatureKind.FRONT_PROGRESS_STATUS_TEMP,
        FeatureKind.REAR_PROGRESS_STATUS_TEMP,
        FeatureKind.COMFORT,
        FeatureKind.REAR_MODE_BILVL,
        FeatureKind.REAR_ZONE_TEMPERATURE,
        FeatureKind.REAR_BLOWER_DECREMENT,
        FeatureKind.REAR_BLOWER_INCREMENT,
        FeatureKind.ALTERNATE_REAR_BLOWER_STATUS,
        FeatureKind.ALTERNATIVE_HVAC_POWER_STATUS,
        FeatureKind.VALID_DRV_TEMP,
        FeatureKind.VALID_PSG_TEMP,
        FeatureKind.VALID_REAR_LEFT_TEMP,
        FeatureKind.VALID_REAR_RIGHT_TEMP
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface FeatureKind {
        int SETTINGS_SNA = -1;
        int INITIAL = 0;
        int AIR_CONDITION = 1;
        int MAX_AIR_CONDITION = 2;
        int FRONT_AUTO_TEMPERATURE = 3;
        int REAR_AUTO_TEMPERATURE = 4;
        int RECIRCULATION = 5;
        int TRI_MODE_WINDSHIELD = 6;
        int TRI_MODE_PANEL = 7;
        int TRI_MODE_FLOOR = 8;
        int FT_HVAC_MD_STAT = 9;
        int SYNC = 10;
        int HVAC_POWER = 11;
        int REAR_HVAC_POWER = 12;
        int FRONT_DEFROST = 13;
        int REAR_DEFROST = 14;
        int MAX_DEFROST = 15;
        int REAR_MODE_PRESS_FRONT = 16;
        int REAR_MODE_PRESS_REAR = 17;
        int AIR_FLOW_MODE_PANEL = 18;
        int AIR_FLOW_MODE_FLOOR = 19;
        int AIR_FLOW_MODE_BILVI = 20;
        int AIR_FLOW_MODE_MIX = 21;
        int AIR_FLOW_MODE_WINDSHIELD = 22;
        int TRI_MODE = 23;
        int AIR_FLOW_MODE = 24;
        int FRONT_BLOWER_CONTROL = 25;
        int FRONT_BLOWER_INCREASE = 26;
        int FRONT_BLOWER_DECREASE = 27;
        int FRONT_BLOWER_SELECT = 28;
        int REAR_BLOWER_CONTROL = 29;
        int REAR_BLOWER_INCREASE = 30;
        int REAR_BLOWER_DECREASE = 31;
        int REAR_BLOWER_SELECT = 32;
        int REAR_MODE_PANEL = 33;
        int REAR_MODE_FLOOR = 34;
        int DRIVER_TEMP_CTRL = 35;
        int PASS_TEMP_CTRL = 36;
        int TEMP_UNIT = 37;
        int FRONT_TEMPERATURE = 38;
        int FRONT_TEMPERATURE_INCREASE = 39;
        int FRONT_TEMPERATURE_DECREASE = 40;
        int FRONT_TEMPERATURE_SELECT = 41;
        int REAR_TEMPERATURE = 42;
        int REAR_TEMPERATURE_INCREASE = 43;
        int REAR_TEMPERATURE_DECREASE = 44;
        int REAR_TEMPERATURE_SELECT = 45;
        int REAR_MODE = 46;
        int REAR_LEFT_TEMP_CTRL = 47;
        int REAR_RIGHT_TEMP_CTRL = 48;
        int TEMP_WORKING_CONDITION = 49;
        int AIR_FLOW_MODE_AUTO = 50;
        int MAINTENANCE_MODE_WORKING_CONDITION = 51;
        int AIR_FLOW_MODE_DEFROST = 52;
        int REAR_SYNC = 53;
        int REAR_LOCK = 54;
        int REAR_HVAC_AUTO_STAT = 55;
        int WORKING_CONDITION = 56;
        int HVAC_AVAILABILITY_COMPLETE = 57;
        int FEATURE_ALTERNATE_TRI_MODE = 58;
        int FRONT_PROGRESS_STATUS_TEMP = 59;
        int REAR_PROGRESS_STATUS_TEMP = 60;
        int COMFORT = 61;
        int REAR_MODE_BILVL = 62;
        int REAR_ZONE_TEMPERATURE = 63;
        int REAR_BLOWER_DECREMENT = 64;
        int REAR_BLOWER_INCREMENT = 65;
        int ALTERNATE_REAR_BLOWER_STATUS = 66;
        int ALTERNATIVE_HVAC_POWER_STATUS = 67;
        int VALID_DRV_TEMP = 68;
        int VALID_PSG_TEMP = 69;
        int VALID_REAR_LEFT_TEMP = 70;
        int VALID_REAR_RIGHT_TEMP = 71;
    }

    /**
     * Constant for Working condition.
     */
    @IntDef({WorkingConditionStatus.VALID,
        WorkingConditionStatus.INVALID})
    @Retention(RetentionPolicy.SOURCE)
    public @interface WorkingConditionStatus {
        int INVALID = 0;
        int VALID = 1;
    }

    /**
     * Constant for Press Status.
     */
    @IntDef({PressStatus.NOT_PRESSED,
        PressStatus.PRESSED})
    @Retention(RetentionPolicy.SOURCE)
    public @interface PressStatus {
        int NOT_PRESSED = 0x00;
        int PRESSED = 0x01;
    }

    /**
     * Constant for Temperature type.
     */
    @IntDef({TemperatureType.AUTOMATIC,
        TemperatureType.MANUAL})
    @Retention(RetentionPolicy.SOURCE)
    public @interface TemperatureType {
        int AUTOMATIC = 0;
        int MANUAL = 1;
    }

    /**
     * Constant for Temperature unit.
     */
    @IntDef({TemperatureUnit.CELSIUS,
        TemperatureUnit.FAHRENHEIT})
    @Retention(RetentionPolicy.SOURCE)
    public @interface TemperatureUnit {
        int CELSIUS = 0;
        int FAHRENHEIT = 1;
    }

    /**
     * Constant for Indication Status.
     */
    @IntDef({IndicationStatus.OFF,
        IndicationStatus.ON,
        IndicationStatus.BLINK,
        IndicationStatus.SNA})
    @Retention(RetentionPolicy.SOURCE)
    public @interface IndicationStatus {
        int OFF = 0x00;
        int ON = 0x01;
        int BLINK = 0x02;
        int SNA = 0x03;
    }

    /*
     * Id for Mode Indication Status (Airflow-Mode).
     */
    @IntDef({
        AirflowModeIndicationStatus.DEFROST,
        AirflowModeIndicationStatus.VENT_DEFROST,
        AirflowModeIndicationStatus.VENT,
        AirflowModeIndicationStatus.FLOOR_VENT,
        AirflowModeIndicationStatus.FLOOR,
        AirflowModeIndicationStatus.BILVI_FLOOR,
        AirflowModeIndicationStatus.BILVI,
        AirflowModeIndicationStatus.PANEL_BILVI,
        AirflowModeIndicationStatus.PANEL,
        AirflowModeIndicationStatus.SNA
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface AirflowModeIndicationStatus {
        int DEFROST = 0;
        int VENT_DEFROST = 1;
        int VENT = 2;
        int FLOOR_VENT = 3;
        int FLOOR = 4;
        int BILVI_FLOOR = 5;
        int BILVI = 6;
        int PANEL_BILVI = 7;
        int PANEL = 8;
        int SNA = 9;
    }

    /*
     * Id for Mode Indication Status Hvac Power.
     */
    @IntDef({
        PowerIndicationStatus.INVALID,
        PowerIndicationStatus.OFF,
        PowerIndicationStatus.AUTO_MODE_AUTO,
        PowerIndicationStatus.AUTO_MODE_MAN,
        PowerIndicationStatus.MANUAL_MODE_AUTO,
        PowerIndicationStatus.MANUAL_MODE_MAN,
        PowerIndicationStatus.SNA
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PowerIndicationStatus {
        int INVALID = -1;
        int OFF = 0;
        int AUTO_MODE_AUTO = 1;
        int AUTO_MODE_MAN = 2;
        int MANUAL_MODE_AUTO = 3;
        int MANUAL_MODE_MAN = 4;
        int SNA = 7;
    }

    /**
     * Constant for Press Status of Mode.
     */
    @IntDef({ModePressStatus.NO_CHANGE,
        ModePressStatus.DEFROST,
        ModePressStatus.MIX_DEFROST,
        ModePressStatus.MIX,
        ModePressStatus.FLOOR_MIX,
        ModePressStatus.FLOOR,
        ModePressStatus.BILVI_FLOOR,
        ModePressStatus.BILVI,
        ModePressStatus.PANEL_BILVI,
        ModePressStatus.PANEL,
        ModePressStatus.PANEL_HILVI,
        ModePressStatus.HILVI,
        ModePressStatus.HILVI_DEFROST,
        ModePressStatus.TRI_LEVEL,
        ModePressStatus.SNA

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ModePressStatus {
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
        int SNA = 0x0F;
    }

    /**
     * Constant for Press Status of Temperature and Blower control in Pnet.
     */
    @IntDef({TempBlowerPressStatusPnet.NO_FUNC_RQ,
        TempBlowerPressStatusPnet.INC_RR_TEMP,
        TempBlowerPressStatusPnet.DEC_RR_TEMP,
        TempBlowerPressStatusPnet.RR_TEMP_JUMP,
        TempBlowerPressStatusPnet.SNA
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TempBlowerPressStatusPnet {
        int NO_FUNC_RQ = 0x00;
        int INC_RR_TEMP = 0x07;
        int DEC_RR_TEMP = 0x08;
        int RR_TEMP_JUMP = 0x09;
        int SNA = 0x3F;

    }

    /**
     * Constant for Press Status of Temperature and Blower control.
     */
    @IntDef({TempBlowerPressStatus.NO_FUNCTION,
        TempBlowerPressStatus.FT_DRV_TEMP_INC,
        TempBlowerPressStatus.FT_DRV_TEMP_DEC,
        TempBlowerPressStatus.FT_DRV_TEMP_JUMP,
        TempBlowerPressStatus.FT_PSN_TEMP_INC,
        TempBlowerPressStatus.FT_PSN_TEMP_DEC,
        TempBlowerPressStatus.FT_PSN_TEMP_JUMP,
        TempBlowerPressStatus.RR_TEMP_DRV_INC,
        TempBlowerPressStatus.RR_TEMP_DRV_DEC,
        TempBlowerPressStatus.RR_TEMP_DRV_JUMP,
        TempBlowerPressStatus.FT_BLW_INC,
        TempBlowerPressStatus.FT_BLW_DEC,
        TempBlowerPressStatus.FT_BLW_JUMP,
        TempBlowerPressStatus.RR_BLW_INC,
        TempBlowerPressStatus.RR_BLW_DEC,
        TempBlowerPressStatus.RR_BLW_JUMP,
        TempBlowerPressStatus.RR_TEMP_PASS_INC,
        TempBlowerPressStatus.RR_TEMP_PASS_DEC,
        TempBlowerPressStatus.RR_TEMP_PASS_JUMP,
        TempBlowerPressStatus.SNA

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TempBlowerPressStatus {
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
        int RR_TEMP_PASS_INC = 0x10;
        int RR_TEMP_PASS_DEC = 0x11;
        int RR_TEMP_PASS_JUMP = 0x12;
        int SNA = 0x1F;

    }


    /**
     * Constant for Press Status of Temperature Celsius range.
     */
    @IntDef({
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TemperatureCelsiusRange {
        float INITIALIZATION = 102;
        float FULL_COLD = 15;
        float LEVEL_16 = 16;
        float LEVEL_16_5 = 16.5F;
        float LEVEL_17 = 17;
        float LEVEL_17_5 = 17.5F;
        float LEVEL_18 = 18;
        float LEVEL_18_5 = 18.5F;
        float LEVEL_19 = 19;
        float LEVEL_19_5 = 19.5F;
        float LEVEL_20 = 20;
        float LEVEL_20_5 = 20.5F;
        float LEVEL_21 = 21;
        float LEVEL_21_5 = 21.5F;
        float LEVEL_22 = 22;
        float LEVEL_22_5 = 22.5F;
        float LEVEL_23 = 23;
        float LEVEL_23_5 = 23.5F;
        float LEVEL_24 = 24;
        float LEVEL_24_5 = 24.5F;
        float LEVEL_25 = 25;
        float LEVEL_25_5 = 25.5F;
        float LEVEL_26 = 26;
        float LEVEL_26_5 = 26.5F;
        float LEVEL_27 = 27;
        float LEVEL_27_5 = 27.5F;
        float LEVEL_28 = 28;
        float FULL_HOT = 29;
        float SNA = 101;
    }

    /**
     * Constant for Press Status of Temperature Fahrenheit range.
     */
    @IntDef({TemperatureFahrenheitRange.INITIALIZATION,
        TemperatureFahrenheitRange.FULL_COLD,
        TemperatureFahrenheitRange.LEVEL_60,
        TemperatureFahrenheitRange.LEVEL_61,
        TemperatureFahrenheitRange.LEVEL_62,
        TemperatureFahrenheitRange.LEVEL_63,
        TemperatureFahrenheitRange.LEVEL_64,
        TemperatureFahrenheitRange.LEVEL_65,
        TemperatureFahrenheitRange.LEVEL_66,
        TemperatureFahrenheitRange.LEVEL_67,
        TemperatureFahrenheitRange.LEVEL_68,
        TemperatureFahrenheitRange.LEVEL_69,
        TemperatureFahrenheitRange.LEVEL_70,
        TemperatureFahrenheitRange.LEVEL_71,
        TemperatureFahrenheitRange.LEVEL_72,
        TemperatureFahrenheitRange.LEVEL_73,
        TemperatureFahrenheitRange.LEVEL_74,
        TemperatureFahrenheitRange.LEVEL_75,
        TemperatureFahrenheitRange.LEVEL_76,
        TemperatureFahrenheitRange.LEVEL_77,
        TemperatureFahrenheitRange.LEVEL_78,
        TemperatureFahrenheitRange.LEVEL_79,
        TemperatureFahrenheitRange.LEVEL_80,
        TemperatureFahrenheitRange.LEVEL_81,
        TemperatureFahrenheitRange.LEVEL_82,
        TemperatureFahrenheitRange.LEVEL_83,
        TemperatureFahrenheitRange.LEVEL_84,
        TemperatureFahrenheitRange.FULL_HOT,
        TemperatureFahrenheitRange.SNA

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TemperatureFahrenheitRange {
        int INITIALIZATION = 102;
        int FULL_COLD = 59;
        int LEVEL_60 = 60;
        int LEVEL_61 = 61;
        int LEVEL_62 = 62;
        int LEVEL_63 = 63;
        int LEVEL_64 = 64;
        int LEVEL_65 = 65;
        int LEVEL_66 = 66;
        int LEVEL_67 = 67;
        int LEVEL_68 = 68;
        int LEVEL_69 = 69;
        int LEVEL_70 = 70;
        int LEVEL_71 = 71;
        int LEVEL_72 = 72;
        int LEVEL_73 = 73;
        int LEVEL_74 = 74;
        int LEVEL_75 = 75;
        int LEVEL_76 = 76;
        int LEVEL_77 = 77;
        int LEVEL_78 = 78;
        int LEVEL_79 = 79;
        int LEVEL_80 = 80;
        int LEVEL_81 = 81;
        int LEVEL_82 = 82;
        int LEVEL_83 = 83;
        int LEVEL_84 = 84;
        int FULL_HOT = 85;
        int SNA = 101;
    }

    /**
     * Constant for Press Status of Temperature Manual range.
     */
    @IntDef({TemperatureManualRange.INITIALIZATION,
        TemperatureManualRange.FULL_COLD,
        TemperatureManualRange.LEVEL_4,
        TemperatureManualRange.LEVEL_8,
        TemperatureManualRange.LEVEL_12,
        TemperatureManualRange.LEVEL_15,
        TemperatureManualRange.LEVEL_19,
        TemperatureManualRange.LEVEL_23,
        TemperatureManualRange.LEVEL_27,
        TemperatureManualRange.LEVEL_31,
        TemperatureManualRange.LEVEL_35,
        TemperatureManualRange.LEVEL_38,
        TemperatureManualRange.LEVEL_42,
        TemperatureManualRange.LEVEL_46,
        TemperatureManualRange.LEVEL_50,
        TemperatureManualRange.LEVEL_54,
        TemperatureManualRange.LEVEL_58,
        TemperatureManualRange.LEVEL_62,
        TemperatureManualRange.LEVEL_65,
        TemperatureManualRange.LEVEL_69,
        TemperatureManualRange.LEVEL_73,
        TemperatureManualRange.LEVEL_77,
        TemperatureManualRange.LEVEL_81,
        TemperatureManualRange.LEVEL_85,
        TemperatureManualRange.LEVEL_88,
        TemperatureManualRange.LEVEL_92,
        TemperatureManualRange.LEVEL_96,
        TemperatureManualRange.FULL_HOT,
        TemperatureManualRange.SNA

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TemperatureManualRange {
        int INITIALIZATION = 102;
        int FULL_COLD = 0;
        int LEVEL_4 = 4;
        int LEVEL_8 = 8;
        int LEVEL_12 = 12;
        int LEVEL_15 = 15;
        int LEVEL_19 = 19;
        int LEVEL_23 = 23;
        int LEVEL_27 = 27;
        int LEVEL_31 = 31;
        int LEVEL_35 = 35;
        int LEVEL_38 = 38;
        int LEVEL_42 = 42;
        int LEVEL_46 = 46;
        int LEVEL_50 = 50;
        int LEVEL_54 = 54;
        int LEVEL_58 = 58;
        int LEVEL_62 = 62;
        int LEVEL_65 = 65;
        int LEVEL_69 = 69;
        int LEVEL_73 = 73;
        int LEVEL_77 = 77;
        int LEVEL_81 = 81;
        int LEVEL_85 = 85;
        int LEVEL_88 = 88;
        int LEVEL_92 = 92;
        int LEVEL_96 = 96;
        int FULL_HOT = 100;
        int SNA = 101;
    }

    /**
     * Constant for Air condition type.
     */
    @IntDef({AirCondType.AIR_CONDITION,
        AirCondType.MAX_AIR_CONDITION})
    @Retention(RetentionPolicy.SOURCE)
    public @interface AirCondType {
        int AIR_CONDITION = 0;
        int MAX_AIR_CONDITION = 1;
    }

    /**
     * Constant for Air condition status.
     */
    @IntDef({AirCondStatus.OFF,
        AirCondStatus.ON,
        AirCondStatus.BLINK,
        AirCondStatus.SNA
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface AirCondStatus {
        int OFF = 0;
        int ON = 1;
        int BLINK = 2;
        int SNA = 3;
    }

    /**
     * Constant for Auto Temp zone.
     */
    @IntDef({AUtoTempZone.FRONT,
        AUtoTempZone.REAR})
    @Retention(RetentionPolicy.SOURCE)
    public @interface AUtoTempZone {
        int FRONT = 0;
        int REAR = 1;
    }

    /**
     * Constant for Auto Temp status.
     */
    @IntDef({AutoTempStatus.OFF,
        AutoTempStatus.ON,
        AutoTempStatus.BLINK,
        AutoTempStatus.SNA
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoTempStatus {
        int OFF = 0;
        int ON = 1;
        int BLINK = 2;
        int SNA = 3;
    }

    /**
     * Constant for Defrost type.
     */
    @IntDef({DefrostType.FRONT,
        DefrostType.REAR,
        DefrostType.MAX})
    @Retention(RetentionPolicy.SOURCE)
    public @interface DefrostType {
        int FRONT = 0;
        int REAR = 1;
        int MAX = 2;
    }

    /**
     * Constant for Defrost status.
     */
    @IntDef({DefrostStatus.OFF,
        DefrostStatus.ON,
        DefrostStatus.BLINK,
        DefrostStatus.SNA})
    @Retention(RetentionPolicy.SOURCE)
    public @interface DefrostStatus {
        int OFF = 0;
        int ON = 1;
        int BLINK = 2;
        int SNA = 3;
    }

    /**
     * Constant for Recirculation status.
     */
    @IntDef({RecricStatus.OFF,
        RecricStatus.ON,
        RecricStatus.BLINK,
        RecricStatus.SNA})
    @Retention(RetentionPolicy.SOURCE)
    public @interface RecricStatus {
        int OFF = 0;
        int ON = 1;
        int BLINK = 2;
        int SNA = 3;
    }

    /**
     * Constant for Power zone.
     */
    @IntDef({PowerZone.FRONT,
        PowerZone.REAR})
    @Retention(RetentionPolicy.SOURCE)
    public @interface PowerZone {
        int FRONT = 0;
        int REAR = 1;
    }

    /**
     * Constant for Power status.
     */
    @IntDef({PowerStatus.OFF,
        PowerStatus.ON,
        PowerStatus.BLINK})
    @Retention(RetentionPolicy.SOURCE)
    public @interface PowerStatus {
        int OFF = 0;
        int ON = 1;
        int BLINK = 2;
    }

    /**
     * Constant for Air flow mode status.
     */
    @IntDef({AirFlowModeStatus.FACE,
        AirFlowModeStatus.FACE_FEET,
        AirFlowModeStatus.FEET,
        AirFlowModeStatus.WINDSHIELD_FEET,
        AirFlowModeStatus.AUTO})
    @Retention(RetentionPolicy.SOURCE)
    public @interface AirFlowModeStatus {
        int FACE = 0;
        int FACE_FEET = 1;
        int FEET = 2;
        int WINDSHIELD_FEET = 3;
        int AUTO = 4;
    }

    /**
     * Constant for Tri mode status.
     */
    @IntDef({ModeStatus.DEFROST,
        ModeStatus.MIX_DEFROST,
        ModeStatus.MIX,
        ModeStatus.FLOOR_MIX,
        ModeStatus.FLOOR,
        ModeStatus.BILVI_FLOOR,
        ModeStatus.BILVI,
        ModeStatus.PANEL_BILVI,
        ModeStatus.PANEL,
        ModeStatus.PANEL_HILVI,
        ModeStatus.HILVI,
        ModeStatus.HILVI_DEFROST,
        ModeStatus.TRI_LEVEL,
        ModeStatus.SNA})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ModeStatus {
        int DEFROST = 0x00;
        int MIX_DEFROST = 0x01;
        int MIX = 0x02;
        int FLOOR_MIX = 0x03;
        int FLOOR = 0x04;
        int BILVI_FLOOR = 0x05;
        int BILVI = 0x06;
        int PANEL_BILVI = 0x07;
        int PANEL = 0x08;
        int PANEL_HILVI = 0x09;
        int HILVI = 0x0A;
        int HILVI_DEFROST = 0x0B;
        int TRI_LEVEL = 0x0C;
        int SNA = 0x0F;
    }

    /**
     * Constant for Rear mode status.
     */
    @IntDef({RearModeStatus.FLR_MD,
        RearModeStatus.BI_LVL_FLR_MID_MD,
        RearModeStatus.BI_LVL_MD,
        RearModeStatus.PNL_BI_LVL_MID_MD,
        RearModeStatus.PNL_MD,
        RearModeStatus.SNA})
    @Retention(RetentionPolicy.SOURCE)
    public @interface RearModeStatus {
        int FLR_MD = 0x00;
        int BI_LVL_FLR_MID_MD = 0x01;
        int BI_LVL_MD = 0x02;
        int PNL_BI_LVL_MID_MD = 0x03;
        int PNL_MD = 0x04;
        int SNA = 0x07;
    }

    /**
     * Constant for Air flow button type.
     */
    @IntDef({AirFlowButtonTYpe.PANEL,
        AirFlowButtonTYpe.FLOOR,
        AirFlowButtonTYpe.BILVI,
        AirFlowButtonTYpe.MIX})
    @Retention(RetentionPolicy.SOURCE)
    public @interface AirFlowButtonTYpe {
        int PANEL = 0;
        int FLOOR = 1;
        int BILVI = 2;
        int MIX = 3;
    }

    /**
     * Constant for Rear mode button type.
     */
    @IntDef({RearModeButtonType.PANEL,
        RearModeButtonType.FLOOR})
    @Retention(RetentionPolicy.SOURCE)
    public @interface RearModeButtonType {
        int PANEL = 0;
        int FLOOR = 1;
    }

    /**
     * Constant for Tri mode button type.
     */
    @IntDef({TriModeButtonType.PANEL,
        TriModeButtonType.FLOOR,
        TriModeButtonType.DEFROST})
    @Retention(RetentionPolicy.SOURCE)
    public @interface TriModeButtonType {
        int PANEL = 0;
        int FLOOR = 1;
        int DEFROST = 2;
    }

    /**
     * Constant for Blower zone.
     */
    @IntDef({BlowerZone.FRONT,
        BlowerZone.REAR})
    @Retention(RetentionPolicy.SOURCE)
    public @interface BlowerZone {
        int FRONT = 0;
        int REAR = 1;
    }

    /**
     * Constant for Blower speed.
     */
    @IntDef({BlowerFanSpeed.OFF,
        BlowerFanSpeed.LEVEL_ONE,
        BlowerFanSpeed.LEVEL_TWO,
        BlowerFanSpeed.LEVEL_THREE,
        BlowerFanSpeed.LEVEL_FOUR,
        BlowerFanSpeed.LEVEL_FIVE,
        BlowerFanSpeed.LEVEL_SIX,
        BlowerFanSpeed.LEVEL_SEVEN,
        BlowerFanSpeed.AUTO,
        BlowerFanSpeed.DEFAULT,
        BlowerFanSpeed.SNA
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface BlowerFanSpeed {
        int OFF = 0;
        int LEVEL_ONE = 1;
        int LEVEL_TWO = 2;
        int LEVEL_THREE = 3;
        int LEVEL_FOUR = 4;
        int LEVEL_FIVE = 5;
        int LEVEL_SIX = 6;
        int LEVEL_SEVEN = 7;
        int AUTO = 21;
        int DEFAULT = 255;
        int SNA = 127;
    }

    /**
     * Constant for Blower button type.
     */
    @IntDef({BlowerButtonType.INCREASE,
        BlowerButtonType.DECREASE,
        BlowerButtonType.SELECT})
    @Retention(RetentionPolicy.SOURCE)
    public @interface BlowerButtonType {
        int INCREASE = 0;
        int DECREASE = 1;
        int SELECT = 2;
    }

    /**
     * Constant for Temperature zone.
     */
    @IntDef({TempZone.DRIVER,
        TempZone.PASSENGER,
        TempZone.REAR_LEFT,
        TempZone.REAR_RIGHT})
    @Retention(RetentionPolicy.SOURCE)
    public @interface TempZone {
        int DRIVER = 0;
        int PASSENGER = 1;
        int REAR_LEFT = 2;
        int REAR_RIGHT = 4;
    }

    /**
     * Constant for Temperature button type.
     */
    @IntDef({TempButtonType.INCREASE,
        TempButtonType.DECREASE,
        TempButtonType.SELECT})
    @Retention(RetentionPolicy.SOURCE)
    public @interface TempButtonType {
        int INCREASE = 0;
        int DECREASE = 1;
        int SELECT = 2;
    }

    /**
     * Constant for Sync status.
     */
    @IntDef({SyncStatus.OFF,
        SyncStatus.ON,
        SyncStatus.BLINK,
        SyncStatus.SNA})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SyncStatus {
        int OFF = 0;
        int ON = 1;
        int BLINK = 2;
        int SNA = 3;
    }

    /**
     * Constant for LockedStatus status.
     */
    @IntDef({LockedStatus.OFF,
        LockedStatus.ON,
        LockedStatus.BLINK,
        LockedStatus.SNA})
    @Retention(RetentionPolicy.SOURCE)
    public @interface LockedStatus {
        int OFF = 0;
        int ON = 1;
        int BLINK = 2;
        int SNA = 3;
    }

    /**
     * Constant for Driver Side status.
     */
    @IntDef({DriverSide.LEFT,
        DriverSide.RIGHT})
    @Retention(RetentionPolicy.SOURCE)
    public @interface DriverSide {
        int LEFT = 0;
        int RIGHT = 1;
    }

    /**
     * Constants for Vehicle Model.
     */
    @IntDef({
        VehicleModel.TORO,
        VehicleModel.STRADA,
        VehicleModel.BEV,
        VehicleModel.G_CHEROKEE,
        VehicleModel.COMPASS,
        VehicleModel.TORO_MCA,
        VehicleModel.RENEGADE,
        VehicleModel.DUCATO,
        VehicleModel.TIPO,
        VehicleModel.B_UV,
        VehicleModel.FASTBACK,
        VehicleModel.D_UV,
        VehicleModel.HDCC,
        VehicleModel.DT,
        VehicleModel.DS,
        VehicleModel.RU,
        VehicleModel.PROMASTER

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleModel {
        int TORO = 0;
        int STRADA = 1;
        int BEV = 2;
        int G_CHEROKEE = 3;
        int COMPASS = 4;
        int TORO_MCA = 5;
        int RENEGADE = 6;
        int DUCATO = 7;
        int TIPO = 8;
        int B_UV = 9;
        int FASTBACK = 10;
        int D_UV = 11;
        int HDCC = 12;
        int DT = 13;
        int DS = 14;
        int RU = 15;
        int PROMASTER = 16;
    }

    /**
     * Constants for rear mode
     */
    @IntDef({
        RearModePressStatus.NO_CHANGE,
        RearModePressStatus.FLOOR,
        RearModePressStatus.BILVL,
        RearModePressStatus.PANEL,
        RearModePressStatus.SNA,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface RearModePressStatus {
        int NO_CHANGE = 0x00;
        int FLOOR = 0x01;
        int BILVL = 0x03;
        int PANEL = 0x05;
        int SNA = 0x07;
    }
}
