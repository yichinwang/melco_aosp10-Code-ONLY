/**
 * @file       SystemSettingServiceConstant.java
 * @brief      Contains constants values for System Setting service.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author     ASWATHI
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

public class CfgFeatureConstants {
    /**
     * Id for Cfg Feature.
     */
    @IntDef({
            CfgFeatureId.CFG_NONE,
            CfgFeatureId.CFG_AUTO_LK,
            CfgFeatureId.CFG_AUTO_UNLK,
            CfgFeatureId.CFG_DLY_LK,
            CfgFeatureId.CFG_DRV_FST,
            CfgFeatureId.CFG_SOUND_LK,
            CfgFeatureId.CFG_HORN_DUR,
            CfgFeatureId.CFG_FLASH_LK,
            CfgFeatureId.CFG_DR_ALR_PRSNT,
            CfgFeatureId.CFG_PARK_ASSIST,
            CfgFeatureId.CFG_LANG,
            CfgFeatureId.CFG_US_METRIC,
            CfgFeatureId.CFG_SRV_INTV,
            CfgFeatureId.CFG_AUTO_WPR,
            CfgFeatureId.CFG_HL_DLY,
            CfgFeatureId.CFG_HL_WPR,
            CfgFeatureId.CFG_ACC_DLY,
            CfgFeatureId.CFG_REM_MEM,
            CfgFeatureId.CFG_EASY_EXIT,
            CfgFeatureId.CFG_LO_VEH,
            CfgFeatureId.CFG_TILT_IN_REV,
            CfgFeatureId.CFG_ILL_APRCH,
            CfgFeatureId.CFG_ILL_ENTRY,
            CfgFeatureId.CFG_GLBL_UP_WIN,
            CfgFeatureId.CFG_GLBL_DN_WIN,
            CfgFeatureId.CFG_DRL_ON,
            CfgFeatureId.CFG_AHB,
            CfgFeatureId.REST_FACT_DEF,
            CfgFeatureId.CFG_CMP_CAL,
            CfgFeatureId.CFG_CMP_VAR,
            CfgFeatureId.CFG_VOICE_COMF,
            CfgFeatureId.CFG_NAV_TBYT,
            CfgFeatureId.CFG_HILL_ST,
            CfgFeatureId.CFG_AFS,
            CfgFeatureId.CFG_BSD,
            CfgFeatureId.CFG_PE,
            CfgFeatureId.CFG_WAL,
            CfgFeatureId.CFG_DSS,
            CfgFeatureId.CFG_SOUND_RS,
            CfgFeatureId.CFG_DCS,
            CfgFeatureId.CFG_AUTO_RELK,
            CfgFeatureId.CFG_CMS,
            CfgFeatureId.CFG_FCW,
            CfgFeatureId.CFG_PRE_SAFE,
            CfgFeatureId.CFG_BELT_SLAK,
            CfgFeatureId.CFG_FUEL_SAV,
            CfgFeatureId.CFG_FCW_SENS,
            CfgFeatureId.CFG_HDLP_DROP,
            CfgFeatureId.CFG_ECMM,
            CfgFeatureId.PASS_WIN_LKOUT,
            CfgFeatureId.AERO,
            CfgFeatureId.JACK,
            CfgFeatureId.CFG_TRLR,
            CfgFeatureId.CFG_ALIGNMENT,
            CfgFeatureId.CFG_ASCM_WMO,
            CfgFeatureId.CFG_LDW,
            CfgFeatureId.OIL,
            CfgFeatureId.CFG_NORMAL_DCS,
            CfgFeatureId.CFG_TRANSPORT,
            CfgFeatureId.CFG_PTO_MODE,
            CfgFeatureId.CFG_PTO_SINGLE_RPM,
            CfgFeatureId.CFG_PTO_RPM1,
            CfgFeatureId.CFG_PTO_RPM2,
            CfgFeatureId.CFG_PTO_RPM3,
            CfgFeatureId.CFG_PTO_TYPE,
            CfgFeatureId.CFG_PTO_AUTO_RESUME,
            CfgFeatureId.CFG_MAX_PTO_VEH_SPEED,
            CfgFeatureId.RVC_GRID,
            CfgFeatureId.DIMMER,
            CfgFeatureId.RLE_LIGHT,
            CfgFeatureId.RLE_HORN,
            CfgFeatureId.CFG_TRLR_TYP,
            CfgFeatureId.CFG_TRLR_NAME,
            CfgFeatureId.CFG_PTS_FT,
            CfgFeatureId.CFG_PTS_RR,
            CfgFeatureId.CFG_PTS_FT_VOL,
            CfgFeatureId.CFG_PTS_RR_VOL,
            CfgFeatureId.CFG_PLG,
            CfgFeatureId.CFG_AUX1,
            CfgFeatureId.CFG_AUX2,
            CfgFeatureId.CFG_AUX3,
            CfgFeatureId.CFG_AUX4,
            CfgFeatureId.CFG_AUX5,
            CfgFeatureId.CFG_LDWTRQ,
            CfgFeatureId.CFG_PTO_REM_THROTTLE,
            CfgFeatureId.CFG_UNIT_DEFAULT,
            CfgFeatureId.CFG_PRESSURE_UNIT,
            CfgFeatureId.CFG_SPEED_UNIT,
            CfgFeatureId.CFG_DISTANCE_UNIT,
            CfgFeatureId.CFG_CONSUMPTION_UNIT,
            CfgFeatureId.CFG_CAPACITY_UNIT,
            CfgFeatureId.CFG_TEMPERATURE_UNIT,
            CfgFeatureId.CFG_POWER_UNIT,
            CfgFeatureId.CFG_TORQUE_UNIT,
            CfgFeatureId.CFG_EPS,
            CfgFeatureId.CFG_CHMSL_LINES,
            CfgFeatureId.CFG_POLICE_PE,
            CfgFeatureId.EPB_AUTO_PRK,
            CfgFeatureId.EPB_SERVICE,
            CfgFeatureId.HOLD_N_GO,
            CfgFeatureId.PWR_FLD_MRR,
            CfgFeatureId.HANDS_FREE_LFT,
            CfgFeatureId.HANDS_FREE_SLDR,
            CfgFeatureId.SVC_GRIDLINES,
            CfgFeatureId.SVC_DELAY,
            CfgFeatureId.SLD_DR_ALRT,
            CfgFeatureId.TEEN_FCW_SENS,
            CfgFeatureId.TEEN_FCW_BRK,
            CfgFeatureId.TEEN_PRK_ASST,
            CfgFeatureId.TEEN_PRK_ASST_BRK,
            CfgFeatureId.TEEN_FT_PRK_VOL,
            CfgFeatureId.TEEN_RR_PRK_VOL,
            CfgFeatureId.TEEN_MAX_SPEED,
            CfgFeatureId.TEEN_FUEL_WRN,
            CfgFeatureId.TEEN_FUEL_POPUP,
            CfgFeatureId.TEEN_BLIND_SPOT,
            CfgFeatureId.TEEN_RAIN_WPR,
            CfgFeatureId.TEEN_AUTO_HB,
            CfgFeatureId.TEEN_LGHT_WPR,
            CfgFeatureId.TEEN_SLD_DR_ALRT,
            CfgFeatureId.TEEN_PLG_CHIME,
            CfgFeatureId.SLD_DR_CHM,
            CfgFeatureId.TEEN_SLD_DR_CHM,
            CfgFeatureId.CFG_ABSM,
            CfgFeatureId.CFG_PADDLE_SHIFT,
            CfgFeatureId.CFG_PRK_ASST_BRK,
            CfgFeatureId.CFG_LDW_ON,
            CfgFeatureId.CFG_PRK_ASST_TYPE,
            CfgFeatureId.CFG_DR_ALR,
            CfgFeatureId.CFG_RDY_DRV,
            CfgFeatureId.CFG_PANEL_INTS,
            CfgFeatureId.CFG_MOOD_LGT_INTS,
            CfgFeatureId.CFG_ML_HDLP_LVL,
            CfgFeatureId.CFG_BSM_TRLR,
            CfgFeatureId.CFG_AUTO_SS,
            CfgFeatureId.CFG_PCS,
            CfgFeatureId.CFG_UNIT_SET,
            CfgFeatureId.CFG_DOORS_OFF_ACC_DLY,
            CfgFeatureId.CFG_MOTORIZED_SEATBELT,
            CfgFeatureId.CFG_MOTORIZED_SEATBELT_STRN,
            CfgFeatureId.CFG_TSI,
            CfgFeatureId.CFG_LKA,
            CfgFeatureId.CFG_LKA_SENS,
            CfgFeatureId.CFG_LKA_STRN,
            CfgFeatureId.CFG_ABSD,
            CfgFeatureId.CFG_ABSD_SENS,
            CfgFeatureId.CFG_ABSD_STRN,
            CfgFeatureId.CFG_TIRE_FILL_ALERT,
            CfgFeatureId.CFG_POWER_SIDE_STEP,
            CfgFeatureId.CFG_AUTO_STOP_START,
            CfgFeatureId.CFG_PEB,
            CfgFeatureId.CFG_FFC_GRIDLINES,
            CfgFeatureId.CFG_RVC_CVPM_DGRID,
            CfgFeatureId.CFG_RVC_CVPM_SGRID,
            CfgFeatureId.CFG_SPEED_THRESHOLD_VALUE,
            CfgFeatureId.CFG_SPEED_THRESHOLD_CHECK_BOX,
            CfgFeatureId.CFG_EXTERNAL_LIGHT_SENSOR,
            CfgFeatureId.CFG_BUZZER_VOLUME_LEVEL,
            CfgFeatureId.CFG_TRUNK_UNLOCK_ENABLE,
            CfgFeatureId.CFG_BACKUP_ALARM,
            CfgFeatureId.CFG_RR_CARGO_GUIDE_LGT,
            CfgFeatureId.CFG_PTO_HI_IDLE,
            CfgFeatureId.CFG_PTO_HI_IDLE_RPM,
            CfgFeatureId.CFG_PTO_RMT_RPM_CTRL,
            CfgFeatureId.CFG_PTO_SS_GEAR_RATIO,
            CfgFeatureId.CFG_PTO_ACC_INT,
            CfgFeatureId.CFG_PTO_RAMP_RATE,
            CfgFeatureId.CFG_PTO_PB,
            CfgFeatureId.CFG_HWRSS,
            CfgFeatureId.CFG_SEIU_INPUT_WIRE,
            CfgFeatureId.CFG_SEIU_RPM,
            CfgFeatureId.CFG_BED_LOWER,
            CfgFeatureId.CFG_TSR_WARNING_MODE,
            CfgFeatureId.CFG_TSR_WARNING_MODE_OFFSET,
            CfgFeatureId.CFG_FT_PK_LOOSE_SHIP,
            CfgFeatureId.CFG_RR_PK_LOOSE_SHIP,
            CfgFeatureId.CFG_AUX6,
            CfgFeatureId.CFG_CHMSL_DYN_CNTR,
            CfgFeatureId.CFG_3RD_ROW_LOCK,
            CfgFeatureId.CFG_CHARGE_LOW_POPUP,
            CfgFeatureId.CFG_ESAVE,
            CfgFeatureId.CFG_ESAVE_BATT_LVL,
            CfgFeatureId.CFG_FOBIK_SAFE,
            CfgFeatureId.CFG_FOB_LEFT_VEHICLE_CHIME,
            CfgFeatureId.CFG_THEFT_ALARM,
            CfgFeatureId.CFG_PANIC_ALARM,
            CfgFeatureId.CFG_SECURE_PARK_ACTIVATION,
            CfgFeatureId.CFG_SECURE_PARK_DEACTIVATION,
            CfgFeatureId.CFG_LIFTGATE_RELEASE_INSIDEBUTTON,
            CfgFeatureId.CFG_LIFTGATE_RELEASE_UNLOCKWITHDOORS,
            CfgFeatureId.CFG_VISM_KEEP_AWAKE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface CfgFeatureId {
        int CFG_NONE = 0;
        int CFG_AUTO_LK = 1;
        int CFG_AUTO_UNLK = 2;
        int CFG_DLY_LK = 3;
        int CFG_DRV_FST = 4;
        int CFG_SOUND_LK = 5;
        int CFG_HORN_DUR = 6;
        int CFG_FLASH_LK = 7;
        int CFG_DR_ALR_PRSNT = 8;
        int CFG_PARK_ASSIST = 9;
        int CFG_LANG = 10;
        int CFG_US_METRIC = 11;
        int CFG_SRV_INTV = 12;
        int CFG_AUTO_WPR = 13;
        int CFG_HL_DLY = 14;
        int CFG_HL_WPR = 15;
        int CFG_ACC_DLY = 16;
        int CFG_REM_MEM = 18;
        int CFG_EASY_EXIT = 19;
        int CFG_LO_VEH = 20;
        int CFG_TILT_IN_REV = 21;
        int CFG_ILL_APRCH = 22;
        int CFG_ILL_ENTRY = 23;
        int CFG_GLBL_UP_WIN = 24;
        int CFG_GLBL_DN_WIN = 25;
        int CFG_DRL_ON = 26;
        int CFG_AHB = 27;
        int REST_FACT_DEF = 28;
        int CFG_CMP_CAL = 29;
        int CFG_CMP_VAR = 30;
        int CFG_VOICE_COMF = 31;
        int CFG_NAV_TBYT = 32;
        int CFG_HILL_ST = 33;
        int CFG_AFS = 34;
        int CFG_BSD = 35;
        int CFG_PE = 36;
        int CFG_WAL = 37;
        int CFG_DSS = 38;
        int CFG_SOUND_RS = 39;
        int CFG_DCS = 40;
        int CFG_AUTO_RELK = 41;
        int CFG_CMS = 42;
        int CFG_FCW = 43;
        int CFG_PRE_SAFE = 44;
        int CFG_BELT_SLAK = 45;
        int CFG_FUEL_SAV = 46;
        int CFG_FCW_SENS = 47;
        int CFG_HDLP_DROP = 48;
        int CFG_ECMM = 49;
        int PASS_WIN_LKOUT = 50;
        int AERO = 51;
        int JACK = 52;
        int CFG_TRLR = 53;
        int CFG_ALIGNMENT = 54;
        int CFG_ASCM_WMO = 55;
        int CFG_LDW = 57;
        int OIL = 58;
        int CFG_NORMAL_DCS = 59;
        int CFG_TRANSPORT = 61;
        int CFG_PTO_MODE = 62;
        int CFG_PTO_SINGLE_RPM = 63;
        int CFG_PTO_RPM1 = 64;
        int CFG_PTO_RPM2 = 65;
        int CFG_PTO_RPM3 = 66;
        int CFG_PTO_TYPE = 67;
        int CFG_PTO_AUTO_RESUME = 68;
        int CFG_MAX_PTO_VEH_SPEED = 69;
        int RVC_GRID = 70;
        int DIMMER = 71;
        int RLE_LIGHT = 72;
        int RLE_HORN = 73;
        int CFG_TRLR_TYP = 76;
        int CFG_TRLR_NAME = 77;
        int CFG_PTS_FT = 81;
        int CFG_PTS_RR = 82;
        int CFG_PTS_FT_VOL = 83;
        int CFG_PTS_RR_VOL = 84;
        int CFG_PLG = 86;
        int CFG_AUX1 = 87;
        int CFG_AUX2 = 88;
        int CFG_AUX3 = 89;
        int CFG_AUX4 = 90;
        int CFG_AUX5 = 91;
        int CFG_LDWTRQ = 93;
        int CFG_PTO_REM_THROTTLE = 94;
        int CFG_UNIT_DEFAULT = 95;
        int CFG_PRESSURE_UNIT = 96;
        int CFG_SPEED_UNIT = 97;
        int CFG_DISTANCE_UNIT = 98;
        int CFG_CONSUMPTION_UNIT = 99;
        int CFG_CAPACITY_UNIT = 100;
        int CFG_TEMPERATURE_UNIT = 101;
        int CFG_POWER_UNIT = 102;
        int CFG_TORQUE_UNIT = 103;
        int CFG_EPS = 104;
        int CFG_CHMSL_LINES = 105;
        int CFG_POLICE_PE = 106;
        int EPB_AUTO_PRK = 107;
        int EPB_SERVICE = 108;
        int HOLD_N_GO = 109;
        int PWR_FLD_MRR = 110;
        int HANDS_FREE_LFT = 111;
        int HANDS_FREE_SLDR = 112;
        int SVC_GRIDLINES = 113;
        int SVC_DELAY = 114;
        int SLD_DR_ALRT = 115;
        int TEEN_FCW_SENS = 116;
        int TEEN_FCW_BRK = 117;
        int TEEN_PRK_ASST = 118;
        int TEEN_PRK_ASST_BRK = 119;
        int TEEN_FT_PRK_VOL = 120;
        int TEEN_RR_PRK_VOL = 121;
        int TEEN_MAX_SPEED = 122;
        int TEEN_FUEL_WRN = 123;
        int TEEN_FUEL_POPUP = 124;
        int TEEN_BLIND_SPOT = 125;
        int TEEN_RAIN_WPR = 126;
        int TEEN_AUTO_HB = 127;
        int TEEN_LGHT_WPR = 128;
        int TEEN_SLD_DR_ALRT = 129;
        int TEEN_PLG_CHIME = 130;
        int SLD_DR_CHM = 131;
        int TEEN_SLD_DR_CHM = 132;
        int CFG_ABSM = 133;
        int CFG_PADDLE_SHIFT = 136;
        int CFG_PRK_ASST_BRK = 137;
        int CFG_LDW_ON = 138;
        int CFG_PRK_ASST_TYPE = 139;
        int CFG_DR_ALR = 140;
        int CFG_RDY_DRV = 141;
        int CFG_PANEL_INTS = 142;
        int CFG_MOOD_LGT_INTS = 143;
        int CFG_ML_HDLP_LVL = 144;
        int CFG_BSM_TRLR = 145;
        int CFG_AUTO_SS = 146;
        int CFG_PCS = 147;
        int CFG_UNIT_SET = 148;
        int CFG_DOORS_OFF_ACC_DLY = 149;
        int CFG_MOTORIZED_SEATBELT = 150;
        int CFG_MOTORIZED_SEATBELT_STRN = 151;
        int CFG_TSI = 152;
        int CFG_LKA = 153;
        int CFG_LKA_SENS = 154;
        int CFG_LKA_STRN = 155;
        int CFG_ABSD = 156;
        int CFG_ABSD_SENS = 157;
        int CFG_ABSD_STRN = 158;
        int CFG_TIRE_FILL_ALERT = 162;
        int CFG_POWER_SIDE_STEP = 163;
        int CFG_AUTO_STOP_START = 164;
        int CFG_PEB = 165;
        int CFG_FFC_GRIDLINES = 166;
        int CFG_RVC_CVPM_DGRID = 167;
        int CFG_RVC_CVPM_SGRID = 168;
        int CFG_SPEED_THRESHOLD_VALUE = 169;
        int CFG_SPEED_THRESHOLD_CHECK_BOX = 170;
        int CFG_EXTERNAL_LIGHT_SENSOR = 171;
        int CFG_BUZZER_VOLUME_LEVEL = 172;
        int CFG_TRUNK_UNLOCK_ENABLE = 173;
        int CFG_BACKUP_ALARM = 174;
        int CFG_RR_CARGO_GUIDE_LGT = 175;
        int CFG_PTO_HI_IDLE = 176;
        int CFG_PTO_HI_IDLE_RPM = 177;
        int CFG_PTO_RMT_RPM_CTRL = 178;
        int CFG_PTO_SS_GEAR_RATIO = 179;
        int CFG_PTO_ACC_INT = 180;
        int CFG_PTO_RAMP_RATE = 181;
        int CFG_PTO_PB = 182;
        int CFG_HWRSS = 183;
        int CFG_SEIU_INPUT_WIRE = 184;
        int CFG_SEIU_RPM = 185;
        int CFG_BED_LOWER = 186;
        int CFG_TSR_WARNING_MODE = 187;
        int CFG_TSR_WARNING_MODE_OFFSET = 188;
        int CFG_FT_PK_LOOSE_SHIP = 189;
        int CFG_RR_PK_LOOSE_SHIP = 190;
        int CFG_AUX6 = 191;
        int CFG_CHMSL_DYN_CNTR = 192;
        int CFG_3RD_ROW_LOCK = 193;
        int CFG_CHARGE_LOW_POPUP = 194;
        int CFG_ESAVE = 195;
        int CFG_ESAVE_BATT_LVL = 196;
        int CFG_FOBIK_SAFE = 197;
        int CFG_FOB_LEFT_VEHICLE_CHIME = 198;
        int CFG_THEFT_ALARM = 199;
        int CFG_PANIC_ALARM = 200;
        int CFG_SECURE_PARK_ACTIVATION = 201;
        int CFG_SECURE_PARK_DEACTIVATION = 202;
        int CFG_LIFTGATE_RELEASE_INSIDEBUTTON = 203;
        int CFG_LIFTGATE_RELEASE_UNLOCKWITHDOORS = 204;
        int CFG_VISM_KEEP_AWAKE = 205;

    }
}