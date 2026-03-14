package com.fca.uconnect.managers;

import com.fca.uconnect.PropertyNotSupported;

/**
 * IVehicleStatusManager
 *
 * Note: if invalid data values are sent to an ECU using a set API the ECU will ignore the set.
 * No error message will be returned.
 *
 * @author Fiat Chrysler Automobiles
 *
 * <b>Change Log</b>
 *
 *<table>
 *      <tr>
 *          <th class="colFirst" scope="col">Date</th>
 *          <th class="colFirst" scope="col">Version</th>
 *          <th class="colFirst" scope="col">CR</th>
 *          <th class="colLast" scope="col">Description</th>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2019-05-23
 *          </td>
 *          <td style="text - align: left; ">1.0
 *          </td>
 *          <td style="text - align: left; ">DCR 13822
 *          </td>
 *          <td style="text - align: left; ">MY21 - Initial Version.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2019-08-13
 *          </td>
 *          <td style="text - align: left; ">1.1
 *          </td>
 *          <td style="text - align: left; ">DCR 14223 & 14224
 *          </td>
 *          <td style="text - align: left; ">Generated code for MY21. See Release Notes for DCR 14223 and 14224 for a description of changes.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2019-11-05
 *          </td>
 *          <td style="text - align: left; ">1.2
 *          </td>
 *          <td style="text - align: left; ">DCR 14629
 *          </td>
 *          <td style="text - align: left; ">Generated code for MY21. See Release Notes for DCR 14629 for a description of changes.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-1-16
 *          </td>
 *          <td style="text - align: left; ">1.3
 *          </td>
 *          <td style="text - align: left; ">DCR 15077
 *          </td>
 *          <td style="text - align: left; ">Generated code for MY21 api version 1.3. See Release Notes for DCR 15077 for a description of changes.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-4-28
 *          </td>
 *          <td style="text - align: left; ">1.4
 *          </td>
 *          <td style="text - align: left; ">DCR 15836-15838
 *          </td>
 *          <td style="text - align: left; ">Generated code for MY21 api version 1.4. See Release Notes for DCR 15836-15838 for a description of changes.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-4-30
 *          </td>
 *          <td style="text - align: left; ">1.5
 *          </td>
 *          <td style="text - align: left; ">DCR 15834-15835
 *          </td>
 *          <td style="text - align: left; ">Generated code for MY21 api version 1.5. See Release Notes for DCR 15834-15835 for a description of changes.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-6-09
 *          </td>
 *          <td style="text - align: left; ">2.0
 *          </td>
 *          <td style="text - align: left; ">DCR 16054-16055
 *          </td>
 *          <td style="text - align: left; ">Generated code for MY22 api version 2.0. See Release Notes for DCR 16054-16055 for a description of changes.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-7-29
 *          </td>
 *          <td style="text - align: left; ">2.1
 *          </td>
 *          <td style="text - align: left; ">DCR 16346-16347
 *          </td>
 *          <td style="text - align: left; ">Generated code for MY22 api version 2.1. See Release Notes for DCR 16346-16347 for a description of changes.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-9-04
 *          </td>
 *          <td style="text - align: left; ">2.2
 *          </td>
 *          <td style="text - align: left; ">DCR 16562-16563
 *          </td>
 *          <td style="text - align: left; ">Generated code for MY22 api version 2.2. See Release Notes for DCR 16562-16563 for a description of changes.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-12-09
 *          </td>
 *          <td style="text - align: left; ">2.3
 *          </td>
 *          <td style="text - align: left; ">DCR 17648-17649
 *          </td>
 *          <td style="text - align: left; ">Generated code for MY22 api version 2.3. See Release Notes for DCR 17648-17649 for a description of changes.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-2-12
 *          </td>
 *          <td style="text - align: left; ">2.4
 *          </td>
 *          <td style="text - align: left; ">DCR 17816-17941
 *          </td>
 *          <td style="text - align: left; ">Generated code for MY22 api version 2.4. See Release Notes for DCR 17816-17941 for a description of changes.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-3-18
 *          </td>
 *          <td style="text - align: left; ">2.5
 *          </td>
 *          <td style="text - align: left; ">DCR 18410
 *          </td>
 *          <td style="text - align: left; ">Generated code for MY22 api version 2.5. See Release Notes for DCR 18410 for a description of changes.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-5-26
 *          </td>
 *          <td style="text - align: left; ">2.6
 *          </td>
 *          <td style="text - align: left; ">DCR 18819-18820
 *          </td>
 *          <td style="text - align: left; ">Generated code for MY22 api version 2.6. See Release Notes for DCR 18819-18820 for a description of changes.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-6-28
 *          </td>
 *          <td style="text - align: left; ">2.7
 *          </td>
 *          <td style="text - align: left; ">DCR 18872
 *          </td>
 *          <td style="text - align: left; ">Generated code for MY22 api version 2.7. See Release Notes for DCR 18872 for a description of changes.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-5-13
 *          </td>
 *          <td style="text - align: left; ">3.0
 *          </td>
 *          <td style="text - align: left; ">DCR 18784
 *          </td>
 *          <td style="text - align: left; ">Generated code for MY23 api version 3.0. See Release Notes for DCR 18784 for a description of changes.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-7-02
 *          </td>
 *          <td style="text - align: left; ">3.1
 *          </td>
 *          <td style="text - align: left; ">DCR 18820
 *          </td>
 *          <td style="text - align: left; ">Generated code for MY23 api version 3.1. See Release Notes for DCR 18820 for a description of changes.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-10-25
 *          </td>
 *          <td style="text - align: left; ">3.2
 *          </td>
 *          <td style="text - align: left; ">DCR 19975
 *          </td>
 *          <td style="text - align: left; ">Generated code for MY23 api version 3.2. See Release Notes for DCR 18820 for a description of changes.
 *          </td>
 *      </tr>
 *</table>
 *
 */
public interface IVehicleStatusManager extends IFcaBaseInterface {

    /**
     * This interface version.
     */
    public static final String version = "3.2";

    public static final int VALUE_ADS_MODE_REQ_DEFAULT = 0;
    public static final int VALUE_ADS_MODE_REQ_DM1     = 1;
    public static final int VALUE_ADS_MODE_REQ_DM2     = 2;
    public static final int VALUE_ADS_MODE_REQ_DM3     = 3;
    public static final int VALUE_ADS_MODE_REQ_MODE_1  = 4;
    public static final int VALUE_ADS_MODE_REQ_MODE_2  = 5;
    public static final int VALUE_ADS_MODE_REQ_MODE_3  = 6;
    public static final int VALUE_ADS_MODE_REQ_SNA     = 7;

    public static final int VALUE_ADS_SRVSYS_FALSE = 0;
    public static final int VALUE_ADS_SRVSYS_TRUE  = 1;

    public static final int VALUE_ALTERNATORFAIL_VDCM_ALTERNATOR_FAIL        = 0;
    public static final int VALUE_ALTERNATORFAIL_VDCM_ALTERNATOR_NOT_IN_FAIL = 1;

    public static final int VALUE_ASCM_DESIREDLEVEL_NOREQUEST = 0;
    public static final int VALUE_ASCM_DESIREDLEVEL_PARK      = 1;
    public static final int VALUE_ASCM_DESIREDLEVEL_AERO1     = 2;
    public static final int VALUE_ASCM_DESIREDLEVEL_AERO2     = 3;
    public static final int VALUE_ASCM_DESIREDLEVEL_NORMAL    = 4;
    public static final int VALUE_ASCM_DESIREDLEVEL_OR1       = 5;
    public static final int VALUE_ASCM_DESIREDLEVEL_ORL2      = 6;
    public static final int VALUE_ASCM_DESIREDLEVEL_LIFTER    = 7;
    public static final int VALUE_ASCM_DESIREDLEVEL_SNA       = 15;

    public static final int VALUE_A_S_R_ACTIVE_NOT_ACTIVE = 0;
    public static final int VALUE_A_S_R_ACTIVE_ACTIVE     = 1;

    public static final int VALUE_AVG_FUEL_LEVEL_SNA = 511;

    public static final int VALUE_BACKLITE_FAIL_STS_FAIL_NOT_PRESENT = 0;
    public static final int VALUE_BACKLITE_FAIL_STS_FAIL_PRESENT     = 1;

    public static final int VALUE_BACKLITE_STS_NONE   = 0;
    public static final int VALUE_BACKLITE_STS_OPEN   = 1;
    public static final int VALUE_BACKLITE_STS_CLOSED = 2;
    public static final int VALUE_BACKLITE_STS_MIDDLE = 3;

    public static final int VALUE_BRAKE_PEDAL_UPSTOP = 0;
    public static final int VALUE_BRAKE_PEDAL_PSD    = 1;
    public static final int VALUE_BRAKE_PEDAL_NDEF2  = 2;
    public static final int VALUE_BRAKE_PEDAL_SNA    = 3;

    public static final int VALUE_BRAKE_PEDAL_PRESSURE_SNA = 2047;

    public static final int VALUE_BRK_STAT_IDLE    = 0;
    public static final int VALUE_BRK_STAT_BRAKING = 1;
    public static final int VALUE_BRK_STAT_NDEF2   = 2;
    public static final int VALUE_BRK_STAT_SNA     = 3;

    public static final int VALUE_CAPOTE_FAIL_STS_FAIL_NOT_PRESENT = 0;
    public static final int VALUE_CAPOTE_FAIL_STS_FAIL_PRESENT     = 1;

    public static final int VALUE_CAPOTE_STS_CLOSED  = 0;
    public static final int VALUE_CAPOTE_STS_OPEN    = 1;
    public static final int VALUE_CAPOTE_STS_CLOSING = 2;
    public static final int VALUE_CAPOTE_STS_OPENING = 3;
    public static final int VALUE_CAPOTE_STS_MIDDLE  = 4;
    public static final int VALUE_CAPOTE_STS_SNA     = 7;

    public static final int VALUE_CC_SETSPDDSPL_MPH_VDCM_SNA = 255;

    public static final int VALUE_CFG_FEATURE_CFG_NONE                               = 0;
    public static final int VALUE_CFG_FEATURE_CFG_AUTO_LK                            = 1;
    public static final int VALUE_CFG_FEATURE_CFG_AUTO_UNLK                          = 2;
    public static final int VALUE_CFG_FEATURE_CFG_DLY_LK                             = 3;
    public static final int VALUE_CFG_FEATURE_CFG_DRV_FST                            = 4;
    public static final int VALUE_CFG_FEATURE_CFG_SOUND_LK                           = 5;
    public static final int VALUE_CFG_FEATURE_CFG_HORN_DUR                           = 6;
    public static final int VALUE_CFG_FEATURE_CFG_FLASH_LK                           = 7;
    public static final int VALUE_CFG_FEATURE_CFG_DRALRPRSNT                         = 8;
    public static final int VALUE_CFG_FEATURE_CFG_PARK_ASSIST                        = 9;
    public static final int VALUE_CFG_FEATURE_CFG_LANG                               = 10;
    public static final int VALUE_CFG_FEATURE_CFG_US_METRIC                          = 11;
    public static final int VALUE_CFG_FEATURE_CFG_SRV_INTV                           = 12;
    public static final int VALUE_CFG_FEATURE_CFG_AUTO_WPR                           = 13;
    public static final int VALUE_CFG_FEATURE_CFG_HL_DLY                             = 14;
    public static final int VALUE_CFG_FEATURE_CFG_HL_WPR                             = 15;
    public static final int VALUE_CFG_FEATURE_CFG_ACC_DLY                            = 16;
    public static final int VALUE_CFG_FEATURE_CFG_REM_MEM                            = 18;
    public static final int VALUE_CFG_FEATURE_CFG_EASY_EXIT                          = 19;
    public static final int VALUE_CFG_FEATURE_CFG_LO_VEH                             = 20;
    public static final int VALUE_CFG_FEATURE_CFG_TILT_IN_REV                        = 21;
    public static final int VALUE_CFG_FEATURE_CFG_ILL_APRCH                          = 22;
    public static final int VALUE_CFG_FEATURE_CFG_ILL_ENTRY                          = 23;
    public static final int VALUE_CFG_FEATURE_CFG_GLBL_UP_WIN                        = 24;
    public static final int VALUE_CFG_FEATURE_CFG_GLBL_DN_WIN                        = 25;
    public static final int VALUE_CFG_FEATURE_CFG_DRL_ON                             = 26;
    public static final int VALUE_CFG_FEATURE_CFG_AHB                                = 27;
    public static final int VALUE_CFG_FEATURE_REST_FACT_DEF                          = 28;
    public static final int VALUE_CFG_FEATURE_CFG_CMP_CAL                            = 29;
    public static final int VALUE_CFG_FEATURE_CFG_CMP_VAR                            = 30;
    public static final int VALUE_CFG_FEATURE_CFG_VOICE_COMF                         = 31;
    public static final int VALUE_CFG_FEATURE_CFG_NAV_TBYT                           = 32;
    public static final int VALUE_CFG_FEATURE_CFG_HILL_ST                            = 33;
    public static final int VALUE_CFG_FEATURE_CFG_AFS                                = 34;
    public static final int VALUE_CFG_FEATURE_CFG_BSD                                = 35;
    public static final int VALUE_CFG_FEATURE_CFG_PE                                 = 36;
    public static final int VALUE_CFG_FEATURE_CFG_WAL                                = 37;
    public static final int VALUE_CFG_FEATURE_CFG_DSS                                = 38;
    public static final int VALUE_CFG_FEATURE_CFG_SOUND_RS                           = 39;
    public static final int VALUE_CFG_FEATURE_CFG_DCS                                = 40;
    public static final int VALUE_CFG_FEATURE_CFG_AUTO_RELK                          = 41;
    public static final int VALUE_CFG_FEATURE_CFG_CMS                                = 42;
    public static final int VALUE_CFG_FEATURE_CFG_FCW                                = 43;
    public static final int VALUE_CFG_FEATURE_CFG_PRE_SAFE                           = 44;
    public static final int VALUE_CFG_FEATURE_CFG_BELT_SLAK                          = 45;
    public static final int VALUE_CFG_FEATURE_CFG_FUEL_SAV                           = 46;
    public static final int VALUE_CFG_FEATURE_CFG_FCW_SENS                           = 47;
    public static final int VALUE_CFG_FEATURE_CFG_HDLP_DROP                          = 48;
    public static final int VALUE_CFG_FEATURE_CFG_ECMM                               = 49;
    public static final int VALUE_CFG_FEATURE_PASS_WIN_LKOUT                         = 50;
    public static final int VALUE_CFG_FEATURE_AERO                                   = 51;
    public static final int VALUE_CFG_FEATURE_JACK                                   = 52;
    public static final int VALUE_CFG_FEATURE_CFG_TRLR                               = 53;
    public static final int VALUE_CFG_FEATURE_CFG_ALIGNMENT                          = 54;
    public static final int VALUE_CFG_FEATURE_CFG_ASCM_WMO                           = 55;
    public static final int VALUE_CFG_FEATURE_CFG_LDW                                = 57;
    public static final int VALUE_CFG_FEATURE_OIL                                    = 58;
    public static final int VALUE_CFG_FEATURE_CFG_NORMAL_DCS                         = 59;
    public static final int VALUE_CFG_FEATURE_CFG_TRANSPORT                          = 61;
    public static final int VALUE_CFG_FEATURE_CFG_PTO_MODE                           = 62;
    public static final int VALUE_CFG_FEATURE_CFG_PTO_SINGLE_RPM                     = 63;
    public static final int VALUE_CFG_FEATURE_CFG_PTO_RPM1                           = 64;
    public static final int VALUE_CFG_FEATURE_CFG_PTO_RPM2                           = 65;
    public static final int VALUE_CFG_FEATURE_CFG_PTO_RPM3                           = 66;
    public static final int VALUE_CFG_FEATURE_CFG_PTO_TYPE                           = 67;
    public static final int VALUE_CFG_FEATURE_CFG_PTO_AUTO_RESUME                    = 68;
    public static final int VALUE_CFG_FEATURE_CFG_MAX_PTO_VEH_SPEED                  = 69;
    public static final int VALUE_CFG_FEATURE_RVC_GRID                               = 70;
    public static final int VALUE_CFG_FEATURE_DIMMER                                 = 71;
    public static final int VALUE_CFG_FEATURE_RLE_LIGHT                              = 72;
    public static final int VALUE_CFG_FEATURE_RLE_HORN                               = 73;
    public static final int VALUE_CFG_FEATURE_CFG_TRLR_TYP                           = 76;
    public static final int VALUE_CFG_FEATURE_CFG_TRLR_NAME                          = 77;
    public static final int VALUE_CFG_FEATURE_CFG_PTS_FT                             = 81;
    public static final int VALUE_CFG_FEATURE_CFG_PTS_RR                             = 82;
    public static final int VALUE_CFG_FEATURE_CFG_PTS_FT_VOL                         = 83;
    public static final int VALUE_CFG_FEATURE_CFG_PTS_RR_VOL                         = 84;
    public static final int VALUE_CFG_FEATURE_CFG_PLG                                = 86;
    public static final int VALUE_CFG_FEATURE_CFG_AUX1                               = 87;
    public static final int VALUE_CFG_FEATURE_CFG_AUX2                               = 88;
    public static final int VALUE_CFG_FEATURE_CFG_AUX3                               = 89;
    public static final int VALUE_CFG_FEATURE_CFG_AUX4                               = 90;
    public static final int VALUE_CFG_FEATURE_CFG_AUX5                               = 91;
    public static final int VALUE_CFG_FEATURE_CFG_LDWTRQ                             = 93;
    public static final int VALUE_CFG_FEATURE_CFG_PTO_REM_THROTTLE                   = 94;
    public static final int VALUE_CFG_FEATURE_CFG_UNIT_DEFAULT                       = 95;
    public static final int VALUE_CFG_FEATURE_CFG_PRESSUREUNIT                       = 96;
    public static final int VALUE_CFG_FEATURE_CFG_SPEEDUNIT                          = 97;
    public static final int VALUE_CFG_FEATURE_CFG_DISTANCEUNIT                       = 98;
    public static final int VALUE_CFG_FEATURE_CFG_CONSUMPTIONUNIT                    = 99;
    public static final int VALUE_CFG_FEATURE_CFG_CAPACITYUNIT                       = 100;
    public static final int VALUE_CFG_FEATURE_CFG_TEMPERATUREUNIT                    = 101;
    public static final int VALUE_CFG_FEATURE_CFG_POWERUNIT                          = 102;
    public static final int VALUE_CFG_FEATURE_CFG_TORQUEUNIT                         = 103;
    public static final int VALUE_CFG_FEATURE_CFG_EPS                                = 104;
    public static final int VALUE_CFG_FEATURE_CFG_CHMSL_LINES                        = 105;
    public static final int VALUE_CFG_FEATURE_CFG_POLICE_PE                          = 106;
    public static final int VALUE_CFG_FEATURE_EPB_AUTO_PRK                           = 107;
    public static final int VALUE_CFG_FEATURE_EPB_SERVICE                            = 108;
    public static final int VALUE_CFG_FEATURE_HOLD_N_GO                              = 109;
    public static final int VALUE_CFG_FEATURE_PWR_FLD_MRR                            = 110;
    public static final int VALUE_CFG_FEATURE_HANDS_FREE_LFT                         = 111;
    public static final int VALUE_CFG_FEATURE_HANDS_FREE_SLDR                        = 112;
    public static final int VALUE_CFG_FEATURE_SVC_GRIDLINES                          = 113;
    public static final int VALUE_CFG_FEATURE_SVC_DELAY                              = 114;
    public static final int VALUE_CFG_FEATURE_SLD_DR_ALRT                            = 115;
    public static final int VALUE_CFG_FEATURE_TEEN_FCW_SENS                          = 116;
    public static final int VALUE_CFG_FEATURE_TEEN_FCW_BRK                           = 117;
    public static final int VALUE_CFG_FEATURE_TEEN_PRK_ASST                          = 118;
    public static final int VALUE_CFG_FEATURE_TEEN_PRK_ASST_BRK                      = 119;
    public static final int VALUE_CFG_FEATURE_TEEN_FT_PRK_VOL                        = 120;
    public static final int VALUE_CFG_FEATURE_TEEN_RR_PRK_VOL                        = 121;
    public static final int VALUE_CFG_FEATURE_TEEN_MAX_SPEED                         = 122;
    public static final int VALUE_CFG_FEATURE_TEEN_FUEL_WRN                          = 123;
    public static final int VALUE_CFG_FEATURE_TEEN_FUEL_POPUP                        = 124;
    public static final int VALUE_CFG_FEATURE_TEEN_BLIND_SPOT                        = 125;
    public static final int VALUE_CFG_FEATURE_TEEN_RAIN_WPR                          = 126;
    public static final int VALUE_CFG_FEATURE_TEEN_AUTO_HB                           = 127;
    public static final int VALUE_CFG_FEATURE_TEEN_LGHT_WPR                          = 128;
    public static final int VALUE_CFG_FEATURE_TEEN_SLD_DR_ALRT                       = 129;
    public static final int VALUE_CFG_FEATURE_TEEN_PLG_CHIME                         = 130;
    public static final int VALUE_CFG_FEATURE_SLD_DR_CHM                             = 131;
    public static final int VALUE_CFG_FEATURE_TEEN_SLD_DR_CHM                        = 132;
    public static final int VALUE_CFG_FEATURE_CFG_ABSM                               = 133;
    public static final int VALUE_CFG_FEATURE_CFG_PADDLE_SHIFT                       = 134;
    public static final int VALUE_CFG_FEATURE_CFG_PRK_ASST_BRK                       = 137;
    public static final int VALUE_CFG_FEATURE_CFG_LDW_ON                             = 138;
    public static final int VALUE_CFG_FEATURE_CFG_PRK_ASST_TYPE                      = 139;
    public static final int VALUE_CFG_FEATURE_CFG_DR_ALR                             = 140;
    public static final int VALUE_CFG_FEATURE_CFG_RDY_DRV                            = 141;
    public static final int VALUE_CFG_FEATURE_CFG_PANEL_INTS                         = 142;
    public static final int VALUE_CFG_FEATURE_CFG_MOOD_LGT_INTS                      = 143;
    public static final int VALUE_CFG_FEATURE_CFG_ML_HDLP_LVL                        = 144;
    public static final int VALUE_CFG_FEATURE_CFG_BSM_TRLR                           = 145;
    public static final int VALUE_CFG_FEATURE_CFG_AUTO_SS                            = 146;
    public static final int VALUE_CFG_FEATURE_CFG_PCS                                = 147;
    public static final int VALUE_CFG_FEATURE_CFG_UNIT_SET                           = 148;
    public static final int VALUE_CFG_FEATURE_CFG_DOORS_OFF_ACC_DLY                  = 149;
    public static final int VALUE_CFG_FEATURE_CFG_MOTORIZED_SEATBELT                 = 150;
    public static final int VALUE_CFG_FEATURE_CFG_MOTORIZED_SEATBELT_STRN            = 151;
    public static final int VALUE_CFG_FEATURE_CFG_TSI                                = 152;
    public static final int VALUE_CFG_FEATURE_CFG_LKA                                = 153;
    public static final int VALUE_CFG_FEATURE_CFG_LKA_SENS                           = 154;
    public static final int VALUE_CFG_FEATURE_CFG_LKA_STRN                           = 155;
    public static final int VALUE_CFG_FEATURE_CFG_ABSD                               = 156;
    public static final int VALUE_CFG_FEATURE_CFG_ABSD_SENS                          = 157;
    public static final int VALUE_CFG_FEATURE_CFG_ABSD_STRN                          = 158;
    public static final int VALUE_CFG_FEATURE_CFG_TIRE_FILL_ALERT                    = 162;
    public static final int VALUE_CFG_FEATURE_CFG_POWER_SIDE_STEP                    = 163;
    public static final int VALUE_CFG_FEATURE_CFG_AUTO_STOP_START                    = 164;
    public static final int VALUE_CFG_FEATURE_CFG_PEB                                = 165;
    public static final int VALUE_CFG_FEATURE_CFG_FFC_GRIDLINES                      = 166;
    public static final int VALUE_CFG_FEATURE_CFG_RVC_CVPM_DGRID                     = 167;
    public static final int VALUE_CFG_FEATURE_CFG_RVC_CVPM_SGRID                     = 168;
    public static final int VALUE_CFG_FEATURE_CFG_SPEED_THRESHOLD_VALUE              = 169;
    public static final int VALUE_CFG_FEATURE_CFG_SPEED_THRESHOLD_CHECK_BOX          = 170;
    public static final int VALUE_CFG_FEATURE_CFG_EXTERNAL_LIGHT_SENSOR              = 171;
    public static final int VALUE_CFG_FEATURE_CFG_BUZZER_VOLUME_LEVEL                = 172;
    public static final int VALUE_CFG_FEATURE_CFG_TRUNK_UNLOCK_ENABLE                = 173;
    public static final int VALUE_CFG_FEATURE_CFG_BACKUP_ALARM                       = 174;
    public static final int VALUE_CFG_FEATURE_CFG_RR_CARGO_GUIDE_LGT                 = 175;
    public static final int VALUE_CFG_FEATURE_CFG_PTO_HI_IDLE                        = 176;
    public static final int VALUE_CFG_FEATURE_CFG_PTO_HI_IDLE_RPM                    = 177;
    public static final int VALUE_CFG_FEATURE_CFG_PTO_RMT_RPM_CTRL                   = 178;
    public static final int VALUE_CFG_FEATURE_CFG_PTO_SS_GEAR_RATIO                  = 179;
    public static final int VALUE_CFG_FEATURE_CFG_PTO_ACC_INT                        = 180;
    public static final int VALUE_CFG_FEATURE_CFG_PTO_RAMP_RATE                      = 181;
    public static final int VALUE_CFG_FEATURE_CFG_PTO_PB                             = 182;
    public static final int VALUE_CFG_FEATURE_CFG_HWRSS                              = 183;
    public static final int VALUE_CFG_FEATURE_CFG_SEIU_INPUT_WIRE                    = 184;
    public static final int VALUE_CFG_FEATURE_CFG_SEIU_RPM                           = 185;
    public static final int VALUE_CFG_FEATURE_CFG_BED_LOWER                          = 186;
    public static final int VALUE_CFG_FEATURE_CFG_TSR_WARNING_MODE                   = 187;
    public static final int VALUE_CFG_FEATURE_CFG_TSR_WARNING_MODE_OFFSET            = 188;
    public static final int VALUE_CFG_FEATURE_CFG_FT_PK_LOOSE_SHIP                   = 189;
    public static final int VALUE_CFG_FEATURE_CFG_RR_PK_LOOSE_SHIP                   = 190;
    public static final int VALUE_CFG_FEATURE_CFG_AUX6                               = 191;
    public static final int VALUE_CFG_FEATURE_CFG_CHMSL_DYN_CNTR                     = 192;
    public static final int VALUE_CFG_FEATURE_CFG_3RD_ROW_LOCK                       = 193;
    public static final int VALUE_CFG_FEATURE_CFG_CHARGE_LOW_POPUP                   = 194;
    public static final int VALUE_CFG_FEATURE_CFG_ESAVE                              = 195;
    public static final int VALUE_CFG_FEATURE_CFG_ESAVE_BATT_LVL                     = 196;
    public static final int VALUE_CFG_FEATURE_CFG_FOBIK_SAFE                         = 197;
    public static final int VALUE_CFG_FEATURE_CFG_FOB_LEFT_VEHICLE_CHIME             = 198;
    public static final int VALUE_CFG_FEATURE_CFG_THEFT_ALARM                        = 199;
    public static final int VALUE_CFG_FEATURE_CFG_PANIC_ALARM                        = 200;
    public static final int VALUE_CFG_FEATURE_CFG_SECURE_PARK_ACTIVATION             = 201;
    public static final int VALUE_CFG_FEATURE_CFG_SECURE_PARK_DEACTIVATION           = 202;
    public static final int VALUE_CFG_FEATURE_CFG_LIFTGATE_RELEASE_INSIDEBUTTON      = 203;
    public static final int VALUE_CFG_FEATURE_CFG_LIFTGATE_RELEASE_UNLOCKWITHDOORS   = 204;
    public static final int VALUE_CFG_FEATURE_CFG_VISM_KEEP_AWAKE                    = 205;
    public static final int VALUE_CFG_FEATURE_FOA_ALERT_SETTINGS_FOAONOFF_REQ        = 206;
    public static final int VALUE_CFG_FEATURE_FOA_ALERT_SETTINGS_PHONEALERTONOFF_REQ = 207;

    public static final int VALUE_CFG_STAT_RQ_CFG_DEF  = 0;
    public static final int VALUE_CFG_STAT_RQ_CFG_DSBL = 1;
    public static final int VALUE_CFG_STAT_RQ_CFG_ENBL = 2;
    public static final int VALUE_CFG_STAT_RQ_CFG_SPEC = 3;

    public static final int VALUE_CLEAR_TRAILER_TPM_SETTINGS_TRAILER_NOT_SELECTED = 0;
    public static final int VALUE_CLEAR_TRAILER_TPM_SETTINGS_TRAILER_1            = 1;
    public static final int VALUE_CLEAR_TRAILER_TPM_SETTINGS_TRAILER_2            = 2;
    public static final int VALUE_CLEAR_TRAILER_TPM_SETTINGS_TRAILER_3            = 3;
    public static final int VALUE_CLEAR_TRAILER_TPM_SETTINGS_TRAILER_4            = 4;
    public static final int VALUE_CLEAR_TRAILER_TPM_SETTINGS_SNA                  = 7;

    public static final int VALUE_CLOSE_BACKLITE_BUTTONSTS_NOT_PRESSED = 0;
    public static final int VALUE_CLOSE_BACKLITE_BUTTONSTS_PRESSED     = 1;

    public static final int VALUE_CLOSE_CAPOTE_BUTTONSTS_NOT_PRESSED = 0;
    public static final int VALUE_CLOSE_CAPOTE_BUTTONSTS_PRESSED     = 1;

    public static final int VALUE_CLOSE_TONNEAU_BUTTONSTS_NOT_PRESSED = 0;
    public static final int VALUE_CLOSE_TONNEAU_BUTTONSTS_PRESSED     = 1;

    public static final int VALUE_COOLENT_LEVEL_STAT_OFF   = 0;
    public static final int VALUE_COOLENT_LEVEL_STAT_CONT  = 1;
    public static final int VALUE_COOLENT_LEVEL_STAT_BLINK = 2;
    public static final int VALUE_COOLENT_LEVEL_STAT_SNA   = 3;

    public static final int VALUE_CRUISE_CONTROL_LAMP_STS_NOT_INSERTED = 0;
    public static final int VALUE_CRUISE_CONTROL_LAMP_STS_INSERTED     = 1;

    public static final int VALUE_CRUISECONTROLLAMPSTS_VDCM_NOT_INSERTED = 0;
    public static final int VALUE_CRUISECONTROLLAMPSTS_VDCM_INSERTED     = 1;

    public static final int VALUE_CRUISECONTROLSTS_VDCM_NOT_INSERTED = 0;
    public static final int VALUE_CRUISECONTROLSTS_VDCM_INSERTED     = 1;

    public static final int VALUE_DAYS_TO_SERVICE_SNA = 2147483647;

    public static final int VALUE_ECO_INDEX_ON_I_P_C_SNA = 127;

    public static final int VALUE_E_L_D_ACTIVE_NOT_ACTIVE = 0;
    public static final int VALUE_E_L_D_ACTIVE_ACTIVE     = 1;

    public static final int VALUE_ELECTROCHROMIC_FAIL_STS_FAIL_NOT_PRESENT = 0;
    public static final int VALUE_ELECTROCHROMIC_FAIL_STS_FAIL_PRESENT     = 1;

    public static final int VALUE_ELECTROCHROMIC_STS_ON  = 0;
    public static final int VALUE_ELECTROCHROMIC_STS_OFF = 1;

    public static final int VALUE_ENG_DRVMDRQ_NORMAL     = 0;
    public static final int VALUE_ENG_DRVMDRQ_ECO        = 1;
    public static final int VALUE_ENG_DRVMDRQ_SPORT      = 2;
    public static final int VALUE_ENG_DRVMDRQ_TRACK      = 3;
    public static final int VALUE_ENG_DRVMDRQ_SPORT_PLUS = 4;
    public static final int VALUE_ENG_DRVMDRQ_NP         = 6;
    public static final int VALUE_ENG_DRVMDRQ_SNA        = 7;

    public static final int VALUE_ENG_COOL_TEMP_SNA = 255;

    public static final int VALUE_ENGINE_OIL_LEVEL_LEVEL1  = 0;
    public static final int VALUE_ENGINE_OIL_LEVEL_LEVEL2  = 1;
    public static final int VALUE_ENGINE_OIL_LEVEL_LEVEL3  = 2;
    public static final int VALUE_ENGINE_OIL_LEVEL_LEVEL4  = 3;
    public static final int VALUE_ENGINE_OIL_LEVEL_LEVEL5  = 4;
    public static final int VALUE_ENGINE_OIL_LEVEL_LEVEL6  = 5;
    public static final int VALUE_ENGINE_OIL_LEVEL_LEVEL7  = 6;
    public static final int VALUE_ENGINE_OIL_LEVEL_LEVEL8  = 7;
    public static final int VALUE_ENGINE_OIL_LEVEL_LEVEL9  = 8;
    public static final int VALUE_ENGINE_OIL_LEVEL_LEVEL10 = 9;
    public static final int VALUE_ENGINE_OIL_LEVEL_LEVEL11 = 10;
    public static final int VALUE_ENGINE_OIL_LEVEL_LEVEL12 = 11;
    public static final int VALUE_ENGINE_OIL_LEVEL_LEVEL13 = 12;
    public static final int VALUE_ENGINE_OIL_LEVEL_LEVEL14 = 13;
    public static final int VALUE_ENGINE_OIL_LEVEL_SNA     = 31;

    public static final int VALUE_ENGRUN_STAT_STOP        = 0;
    public static final int VALUE_ENGRUN_STAT_START       = 1;
    public static final int VALUE_ENGRUN_STAT_IDLE_UNSTBL = 2;
    public static final int VALUE_ENGRUN_STAT_IDLE_STBL   = 3;
    public static final int VALUE_ENGRUN_STAT_UNLIMITED   = 4;
    public static final int VALUE_ENGRUN_STAT_LIMITED     = 5;
    public static final int VALUE_ENGRUN_STAT_NDEF6       = 6;
    public static final int VALUE_ENGRUN_STAT_SNA         = 7;

    public static final int VALUE_EPS_MODE_REQ_DEFAULT = 0;
    public static final int VALUE_EPS_MODE_REQ_DM1     = 1;
    public static final int VALUE_EPS_MODE_REQ_DM2     = 2;
    public static final int VALUE_EPS_MODE_REQ_DM3     = 3;
    public static final int VALUE_EPS_MODE_REQ_MODE_1  = 4;
    public static final int VALUE_EPS_MODE_REQ_MODE_2  = 5;
    public static final int VALUE_EPS_MODE_REQ_MODE_3  = 6;
    public static final int VALUE_EPS_MODE_REQ_SNA     = 7;

    public static final int VALUE_ESC_SFT_BTN_STATUS_ON          = 0;
    public static final int VALUE_ESC_SFT_BTN_STATUS_PARTIAL_1   = 1;
    public static final int VALUE_ESC_SFT_BTN_STATUS_PARTIAL_2   = 2;
    public static final int VALUE_ESC_SFT_BTN_STATUS_OFF         = 3;
    public static final int VALUE_ESC_SFT_BTN_STATUS_NOT_PRESSED = 4;
    public static final int VALUE_ESC_SFT_BTN_STATUS_SNOW        = 5;
    public static final int VALUE_ESC_SFT_BTN_STATUS_SNA         = 7;

    public static final int VALUE_FRONT_WINDOWS_ENABLE_DISABLED = 0;
    public static final int VALUE_FRONT_WINDOWS_ENABLE_ENABLED  = 1;

    public static final int VALUE_FUEL_TYPE_UNLEADED = 0;
    public static final int VALUE_FUEL_TYPE_DIESEL   = 1;
    public static final int VALUE_FUEL_TYPE_FLEX     = 2;
    public static final int VALUE_FUEL_TYPE_CNG      = 3;
    public static final int VALUE_FUEL_TYPE_SNA      = 7;

    public static final int VALUE_GASPEDALPOSITION_VDCM_SNA = 255;

    public static final int VALUE_GEARENGAGED_VDCM_NEUTRAL       = 0;
    public static final int VALUE_GEARENGAGED_VDCM_FORWARDGEAR_1 = 1;
    public static final int VALUE_GEARENGAGED_VDCM_FORWARDGEAR_2 = 2;
    public static final int VALUE_GEARENGAGED_VDCM_FORWARDGEAR_3 = 3;
    public static final int VALUE_GEARENGAGED_VDCM_FORWARDGEAR_4 = 4;
    public static final int VALUE_GEARENGAGED_VDCM_FORWARDGEAR_5 = 5;
    public static final int VALUE_GEARENGAGED_VDCM_FORWARDGEAR_6 = 6;
    public static final int VALUE_GEARENGAGED_VDCM_FORWARDGEAR_7 = 7;
    public static final int VALUE_GEARENGAGED_VDCM_FORWARDGEAR_8 = 8;
    public static final int VALUE_GEARENGAGED_VDCM_FORWARDGEAR_9 = 9;
    public static final int VALUE_GEARENGAGED_VDCM_PARKING       = 13;
    public static final int VALUE_GEARENGAGED_VDCM_REVERSE_GEAR  = 14;
    public static final int VALUE_GEARENGAGED_VDCM_SNA           = 15;

    public static final int VALUE_GEAR_ENGAGED_FOR_DISPLAY_INITIALIZE = 0;
    public static final int VALUE_GEAR_ENGAGED_FOR_DISPLAY_1ST_GEAR   = 1;
    public static final int VALUE_GEAR_ENGAGED_FOR_DISPLAY_2ND_GEAR   = 2;
    public static final int VALUE_GEAR_ENGAGED_FOR_DISPLAY_3RD_GEAR   = 3;
    public static final int VALUE_GEAR_ENGAGED_FOR_DISPLAY_4TH_GEAR   = 4;
    public static final int VALUE_GEAR_ENGAGED_FOR_DISPLAY_5TH_GEAR   = 5;
    public static final int VALUE_GEAR_ENGAGED_FOR_DISPLAY_6TH_GEAR   = 6;
    public static final int VALUE_GEAR_ENGAGED_FOR_DISPLAY_7TH_GEAR   = 7;
    public static final int VALUE_GEAR_ENGAGED_FOR_DISPLAY_8TH_GEAR   = 8;
    public static final int VALUE_GEAR_ENGAGED_FOR_DISPLAY_9TH_GEAR   = 9;
    public static final int VALUE_GEAR_ENGAGED_FOR_DISPLAY_NOT_USED1  = 10;
    public static final int VALUE_GEAR_ENGAGED_FOR_DISPLAY_NOT_USED2  = 11;
    public static final int VALUE_GEAR_ENGAGED_FOR_DISPLAY_P          = 12;
    public static final int VALUE_GEAR_ENGAGED_FOR_DISPLAY_N          = 13;
    public static final int VALUE_GEAR_ENGAGED_FOR_DISPLAY_R          = 14;
    public static final int VALUE_GEAR_ENGAGED_FOR_DISPLAY_D          = 15;
    public static final int VALUE_GEAR_ENGAGED_FOR_DISPLAY_L          = 16;
    public static final int VALUE_GEAR_ENGAGED_FOR_DISPLAY_M          = 17;
    public static final int VALUE_GEAR_ENGAGED_FOR_DISPLAY_S          = 18;
    public static final int VALUE_GEAR_ENGAGED_FOR_DISPLAY_SNA        = 31;

    public static final int VALUE_GEARENGAGEDFORDISPLAY_VDCM_INITIALIZE = 0;
    public static final int VALUE_GEARENGAGEDFORDISPLAY_VDCM_1ST_GEAR   = 1;
    public static final int VALUE_GEARENGAGEDFORDISPLAY_VDCM_2ND_GEAR   = 2;
    public static final int VALUE_GEARENGAGEDFORDISPLAY_VDCM_3RD_GEAR   = 3;
    public static final int VALUE_GEARENGAGEDFORDISPLAY_VDCM_4TH_GEAR   = 4;
    public static final int VALUE_GEARENGAGEDFORDISPLAY_VDCM_5TH_GEAR   = 5;
    public static final int VALUE_GEARENGAGEDFORDISPLAY_VDCM_6TH_GEAR   = 6;
    public static final int VALUE_GEARENGAGEDFORDISPLAY_VDCM_7TH_GEAR   = 7;
    public static final int VALUE_GEARENGAGEDFORDISPLAY_VDCM_8TH_GEAR   = 8;
    public static final int VALUE_GEARENGAGEDFORDISPLAY_VDCM_9TH_GEAR   = 9;
    public static final int VALUE_GEARENGAGEDFORDISPLAY_VDCM_NOT_USED1  = 10;
    public static final int VALUE_GEARENGAGEDFORDISPLAY_VDCM_NOT_USED2  = 11;
    public static final int VALUE_GEARENGAGEDFORDISPLAY_VDCM_P          = 12;
    public static final int VALUE_GEARENGAGEDFORDISPLAY_VDCM_N          = 13;
    public static final int VALUE_GEARENGAGEDFORDISPLAY_VDCM_R          = 14;
    public static final int VALUE_GEARENGAGEDFORDISPLAY_VDCM_D          = 15;
    public static final int VALUE_GEARENGAGEDFORDISPLAY_VDCM_L          = 16;
    public static final int VALUE_GEARENGAGEDFORDISPLAY_VDCM_M          = 17;
    public static final int VALUE_GEARENGAGEDFORDISPLAY_VDCM_S          = 18;
    public static final int VALUE_GEARENGAGEDFORDISPLAY_VDCM_SNA        = 31;

    public static final int VALUE_H_D_C_AUTO_DISABLED_HDCAUTODISABLED_ON  = 0;
    public static final int VALUE_H_D_C_AUTO_DISABLED_HDCAUTODISABLED_OFF = 1;

    public static final int VALUE_H_D_C_AUTO_DISABLED_BRAKES_HDCAUTODISABLEDBRAKES_ON  = 0;
    public static final int VALUE_H_D_C_AUTO_DISABLED_BRAKES_HDCAUTODISABLEDBRAKES_OFF = 1;

    public static final int VALUE_H_D_C_DISABLED_HDCDISABLED_ON  = 0;
    public static final int VALUE_H_D_C_DISABLED_HDCDISABLED_OFF = 1;

    public static final int VALUE_H_D_C_ENABLED_HDCENABLED_ON  = 0;
    public static final int VALUE_H_D_C_ENABLED_HDCENABLED_OFF = 1;

    public static final int VALUE_H_D_C_INTERVENTION_HDCINTERVENTION_ON  = 0;
    public static final int VALUE_H_D_C_INTERVENTION_HDCINTERVENTION_OFF = 1;

    public static final int VALUE_H_D_C_UNAVAILABLE4_W_DLOW_HDCUNAVAILABLE4WDLOW_ON  = 0;
    public static final int VALUE_H_D_C_UNAVAILABLE4_W_DLOW_HDCUNAVAILABLE4WDLOW_OFF = 1;

    public static final int VALUE_HP_MODE_SEL_NONE  = 0;
    public static final int VALUE_HP_MODE_SEL_VALET = 1;
    public static final int VALUE_HP_MODE_SEL_BLACK = 2;
    public static final int VALUE_HP_MODE_SEL_RED   = 3;
    public static final int VALUE_HP_MODE_SEL_SNA   = 7;

    public static final int VALUE_HP_MODE_STS_NONE  = 0;
    public static final int VALUE_HP_MODE_STS_VALET = 1;
    public static final int VALUE_HP_MODE_STS_BLACK = 2;
    public static final int VALUE_HP_MODE_STS_RED   = 3;
    public static final int VALUE_HP_MODE_STS_SNA   = 7;

    public static final int VALUE_H_T_SHT_OFF_VLV_REQ_OPEN  = 0;
    public static final int VALUE_H_T_SHT_OFF_VLV_REQ_CLOSE = 1;

    public static final int VALUE_IGN_POS_STS_INITIALIZATION = 0;
    public static final int VALUE_IGN_POS_STS_IGN_LK         = 1;
    public static final int VALUE_IGN_POS_STS_ACC            = 3;
    public static final int VALUE_IGN_POS_STS_RUN            = 4;
    public static final int VALUE_IGN_POS_STS_START          = 5;
    public static final int VALUE_IGN_POS_STS_SNA            = 7;

    public static final int VALUE_MEMRQ_FOBNUM_FOB_DEFAULT = 0;
    public static final int VALUE_MEMRQ_FOBNUM_FOB_1       = 1;
    public static final int VALUE_MEMRQ_FOBNUM_FOB_2       = 2;
    public static final int VALUE_MEMRQ_FOBNUM_FOB_3       = 3;
    public static final int VALUE_MEMRQ_FOBNUM_FOB_4       = 4;
    public static final int VALUE_MEMRQ_FOBNUM_FOB_5       = 5;
    public static final int VALUE_MEMRQ_FOBNUM_FOB_6       = 6;
    public static final int VALUE_MEMRQ_FOBNUM_FOB_7       = 7;
    public static final int VALUE_MEMRQ_FOBNUM_FOB_8       = 8;
    public static final int VALUE_MEMRQ_FOBNUM_SNA         = 15;

    public static final int VALUE_MRM_STATUS_NOT_ACTIVE                  = 0;
    public static final int VALUE_MRM_STATUS_MRM_IN_PROCESS              = 1;
    public static final int VALUE_MRM_STATUS_VEHICLE_SECURE_REQUEST      = 2;
    public static final int VALUE_MRM_STATUS_VEHICLE_SECUREMENT_COMPLETE = 3;
    public static final int VALUE_MRM_STATUS_CANCELED                    = 4;
    public static final int VALUE_MRM_STATUS_SNA                         = 7;

    public static final int VALUE_MRM_STATUS_C2_NOT_ACTIVE                  = 0;
    public static final int VALUE_MRM_STATUS_C2_MRM_IN_PROCESS              = 1;
    public static final int VALUE_MRM_STATUS_C2_VEHICLE_SECURE_REQUEST      = 2;
    public static final int VALUE_MRM_STATUS_C2_VEHICLE_SECUREMENT_COMPLETE = 3;
    public static final int VALUE_MRM_STATUS_C2_CANCELED                    = 4;
    public static final int VALUE_MRM_STATUS_C2_SNA                         = 7;

    public static final int VALUE_NUM_TRL_AXLES_TRL_AXLE_NOT_SELECTED = 0;
    public static final int VALUE_NUM_TRL_AXLES_ONE_AXLE              = 1;
    public static final int VALUE_NUM_TRL_AXLES_TWO_AXLES             = 2;
    public static final int VALUE_NUM_TRL_AXLES_THREE_AXLES           = 3;
    public static final int VALUE_NUM_TRL_AXLES_SNA                   = 7;

    public static final int VALUE_NUM_TRL_TIRES_TRL_TIRE_NOT_SELECTED = 0;
    public static final int VALUE_NUM_TRL_TIRES_TWO_TIRES             = 1;
    public static final int VALUE_NUM_TRL_TIRES_FOUR_TIRES            = 2;
    public static final int VALUE_NUM_TRL_TIRES_SIX_TIRES             = 3;
    public static final int VALUE_NUM_TRL_TIRES_EIGHT_TIRES           = 4;
    public static final int VALUE_NUM_TRL_TIRES_TWELVE_TIRES          = 5;
    public static final int VALUE_NUM_TRL_TIRES_SNA                   = 7;

    public static final int VALUE_OPEN_BACKLITE_BUTTONSTS_NOT_PRESSED = 0;
    public static final int VALUE_OPEN_BACKLITE_BUTTONSTS_PRESSED     = 1;

    public static final int VALUE_OPEN_CAPOTE_BUTTONSTS_NOT_PRESSED = 0;
    public static final int VALUE_OPEN_CAPOTE_BUTTONSTS_PRESSED     = 1;

    public static final int VALUE_OPEN_TONNEAU_BUTTONSTS_NOT_PRESSED = 0;
    public static final int VALUE_OPEN_TONNEAU_BUTTONSTS_PRESSED     = 1;

    public static final int VALUE_OPERATIONAL_MODE_STS_INITIALIZATION          = 0;
    public static final int VALUE_OPERATIONAL_MODE_STS_IGNITION_OFF_WITHOUTKEY = 1;
    public static final int VALUE_OPERATIONAL_MODE_STS_IGNITION_OFF            = 2;
    public static final int VALUE_OPERATIONAL_MODE_STS_IGNITION_ACC            = 3;
    public static final int VALUE_OPERATIONAL_MODE_STS_IGNITION_ON             = 4;
    public static final int VALUE_OPERATIONAL_MODE_STS_IGNITION_PRE_START      = 5;
    public static final int VALUE_OPERATIONAL_MODE_STS_IGNITION_START          = 6;
    public static final int VALUE_OPERATIONAL_MODE_STS_IGNITION_CRANKING       = 7;
    public static final int VALUE_OPERATIONAL_MODE_STS_IGNITION_ON_ENGON       = 8;
    public static final int VALUE_OPERATIONAL_MODE_STS_IGNITION_PRE_ACC        = 9;
    public static final int VALUE_OPERATIONAL_MODE_STS_IGNITION_PRE_OFF        = 10;
    public static final int VALUE_OPERATIONAL_MODE_STS_AUTOMATIC_CRANKING      = 11;
    public static final int VALUE_OPERATIONAL_MODE_STS_AUTOMATIC_STOP          = 12;
    public static final int VALUE_OPERATIONAL_MODE_STS_KEY_AUTHENTICATED       = 13;
    public static final int VALUE_OPERATIONAL_MODE_STS_NOT_USED                = 14;
    public static final int VALUE_OPERATIONAL_MODE_STS_SNA                     = 15;

    public static final int VALUE_PDLPOSACTUAL_VDCM_SNA = 255;

    public static final int VALUE_POWER_MODE_IGN_LK      = 0;
    public static final int VALUE_POWER_MODE_IGN_OFF_ACC = 3;
    public static final int VALUE_POWER_MODE_IGN_RUN     = 4;
    public static final int VALUE_POWER_MODE_IGN_START   = 5;
    public static final int VALUE_POWER_MODE_SNA         = 7;

    public static final int VALUE_POWERTRAIN_PRPLSN_ACTV_OFF    = 0;
    public static final int VALUE_POWERTRAIN_PRPLSN_ACTV_ACTIVE = 1;

    public static final int VALUE_POWERTRAINPRPLSNACTV_VDCM_OFF    = 0;
    public static final int VALUE_POWERTRAINPRPLSNACTV_VDCM_ACTIVE = 1;

    public static final int VALUE_PROGRAM_SINGLE_TPM_TIRE_NOT_SELECTED = 0;
    public static final int VALUE_PROGRAM_SINGLE_TPM_TIRE1             = 1;
    public static final int VALUE_PROGRAM_SINGLE_TPM_TIRE2             = 2;
    public static final int VALUE_PROGRAM_SINGLE_TPM_TIRE3             = 3;
    public static final int VALUE_PROGRAM_SINGLE_TPM_TIRE4             = 4;
    public static final int VALUE_PROGRAM_SINGLE_TPM_TIRE5             = 5;
    public static final int VALUE_PROGRAM_SINGLE_TPM_TIRE6             = 6;
    public static final int VALUE_PROGRAM_SINGLE_TPM_TIRE7             = 7;
    public static final int VALUE_PROGRAM_SINGLE_TPM_TIRE8             = 8;
    public static final int VALUE_PROGRAM_SINGLE_TPM_TIRE9             = 9;
    public static final int VALUE_PROGRAM_SINGLE_TPM_TIRE10            = 10;
    public static final int VALUE_PROGRAM_SINGLE_TPM_TIRE11            = 11;
    public static final int VALUE_PROGRAM_SINGLE_TPM_TIRE12            = 12;
    public static final int VALUE_PROGRAM_SINGLE_TPM_SNA               = 15;

    public static final int VALUE_REF_VEH_SPEED_SNA = 1023;

    public static final int VALUE_REMST_INHIBIT_INHIBIT_DEFAULT       = 0;
    public static final int VALUE_REMST_INHIBIT_TIME_OUT_RUN          = 1;
    public static final int VALUE_REMST_INHIBIT_TIME_OUT_CUST_MODE    = 2;
    public static final int VALUE_REMST_INHIBIT_KEY_IN_RUN            = 3;
    public static final int VALUE_REMST_INHIBIT_DRV_DOOR_AJAR         = 4;
    public static final int VALUE_REMST_INHIBIT_PASS_DOOR_AJAR        = 5;
    public static final int VALUE_REMST_INHIBIT_LR_DOOR_AJR           = 6;
    public static final int VALUE_REMST_INHIBIT_RR_DOOR_AJAR          = 7;
    public static final int VALUE_REMST_INHIBIT_FAIL_COUNTER          = 9;
    public static final int VALUE_REMST_INHIBIT_LOW_RPM_SHUTDOWN      = 10;
    public static final int VALUE_REMST_INHIBIT_KEY_IN_IGN            = 11;
    public static final int VALUE_REMST_INHIBIT_BRAKE_PRESSED         = 12;
    public static final int VALUE_REMST_INHIBIT_HAZARD_LAMP_ON        = 13;
    public static final int VALUE_REMST_INHIBIT_NOT_IN_PARK           = 14;
    public static final int VALUE_REMST_INHIBIT_VEH_SPEED_HIGH        = 15;
    public static final int VALUE_REMST_INHIBIT_HOOD_AJAR             = 16;
    public static final int VALUE_REMST_INHIBIT_TRUNK_LIFTGATE        = 17;
    public static final int VALUE_REMST_INHIBIT_VTA_ALARM             = 18;
    public static final int VALUE_REMST_INHIBIT_PANIC_MODE            = 19;
    public static final int VALUE_REMST_INHIBIT_BATT_VOLT_HIGH        = 20;
    public static final int VALUE_REMST_INHIBIT_BATT_VOLT_LOW         = 21;
    public static final int VALUE_REMST_INHIBIT_POWER_LOSS            = 22;
    public static final int VALUE_REMST_INHIBIT_MIL_ON                = 23;
    public static final int VALUE_REMST_INHIBIT_OIL_PRESSURE_LOW      = 24;
    public static final int VALUE_REMST_INHIBIT_COOLANT_TEMP_HIGH     = 25;
    public static final int VALUE_REMST_INHIBIT_RPM_HIGH              = 26;
    public static final int VALUE_REMST_INHIBIT_CRANK_NO_START        = 27;
    public static final int VALUE_REMST_INHIBIT_REMOTE_OFF_RQ         = 28;
    public static final int VALUE_REMST_INHIBIT_RS_DISABLED_PREV      = 29;
    public static final int VALUE_REMST_INHIBIT_NOT_CONFIGURED        = 30;
    public static final int VALUE_REMST_INHIBIT_NO_HOOD_SWITCH        = 31;
    public static final int VALUE_REMST_INHIBIT_NO_AUTO_TRANS         = 32;
    public static final int VALUE_REMST_INHIBIT_NOT_ENABLED           = 33;
    public static final int VALUE_REMST_INHIBIT_INVALID_SKIM_KEY      = 34;
    public static final int VALUE_REMST_INHIBIT_IGN_SNA               = 35;
    public static final int VALUE_REMST_INHIBIT_IGN_NOT_LOCK          = 36;
    public static final int VALUE_REMST_INHIBIT_GLOW_PLUG_TIMEOUT     = 37;
    public static final int VALUE_REMST_INHIBIT_LOW_FUEL              = 38;
    public static final int VALUE_REMST_INHIBIT_ETC_LAMP_ON           = 39;
    public static final int VALUE_REMST_INHIBIT_LOGISTIC_MODE         = 40;
    public static final int VALUE_REMST_INHIBIT_COLD_START_LAMP       = 41;
    public static final int VALUE_REMST_INHIBIT_ESL_NOT_UNLOCK        = 42;
    public static final int VALUE_REMST_INHIBIT_RFHUB_HS_FAIL         = 43;
    public static final int VALUE_REMST_INHIBIT_PSA_NOT_ACTIVE        = 44;
    public static final int VALUE_REMST_INHIBIT_ABORT_CRANKING_ENABLE = 45;
    public static final int VALUE_REMST_INHIBIT_SNA                   = 255;

    public static final int VALUE_ROOF_ELEC_BUTTONSTS_NOT_PRESSED = 0;
    public static final int VALUE_ROOF_ELEC_BUTTONSTS_PRESSED     = 1;

    public static final int VALUE_SELECTEDTPMTRAILER_NUMBER_TRAILER_NOT_SELECTED = 0;
    public static final int VALUE_SELECTEDTPMTRAILER_NUMBER_TRAILER_1            = 1;
    public static final int VALUE_SELECTEDTPMTRAILER_NUMBER_TRAILER_2            = 2;
    public static final int VALUE_SELECTEDTPMTRAILER_NUMBER_TRAILER_3            = 3;
    public static final int VALUE_SELECTEDTPMTRAILER_NUMBER_TRAILER_4            = 4;
    public static final int VALUE_SELECTEDTPMTRAILER_NUMBER_SNA                  = 7;

    public static final int VALUE_SHIFT_IN_PROGRESS_NO_SHIFTINPROGRESS = 0;
    public static final int VALUE_SHIFT_IN_PROGRESS_SHIFTINPROGRESS    = 1;

    public static final int VALUE_SHIFTLEVERPOSITION_VDCM_NO_SELECTION_ACTIVE_OR_AVAILABLE = 0;
    public static final int VALUE_SHIFTLEVERPOSITION_VDCM_P                                = 1;
    public static final int VALUE_SHIFTLEVERPOSITION_VDCM_R                                = 2;
    public static final int VALUE_SHIFTLEVERPOSITION_VDCM_N                                = 3;
    public static final int VALUE_SHIFTLEVERPOSITION_VDCM_D                                = 4;
    public static final int VALUE_SHIFTLEVERPOSITION_VDCM_L                                = 5;
    public static final int VALUE_SHIFTLEVERPOSITION_VDCM_TIP_AUTOSTICK                    = 6;
    public static final int VALUE_SHIFTLEVERPOSITION_VDCM_PLUS                             = 7;
    public static final int VALUE_SHIFTLEVERPOSITION_VDCM_MINUS                            = 8;
    public static final int VALUE_SHIFTLEVERPOSITION_VDCM_SPORT                            = 9;
    public static final int VALUE_SHIFTLEVERPOSITION_VDCM_NOT_USED                         = 10;
    public static final int VALUE_SHIFTLEVERPOSITION_VDCM_SNA                              = 15;

    public static final int VALUE_SPEEDLIMIT_VALUE_SNA = 63;

    public static final int VALUE_SPEEDOMETER_SNA = 2147483647;

    public static final int VALUE_SUM_TORQUE_STATIC_SNA = 2047;

    public static final int VALUE_SUMTORQUESTATIC_VDCM_SNA = 32767;

    public static final int VALUE_SWAYBAR_STS_UNLOCKED = 0;
    public static final int VALUE_SWAYBAR_STS_LOCKED   = 1;
    public static final int VALUE_SWAYBAR_STS_S_I_P    = 2;
    public static final int VALUE_SWAYBAR_STS_SNA      = 3;

    public static final int VALUE_SWAY_BAR_E_V_I_C_DISPLAY_TM0  = 0;
    public static final int VALUE_SWAY_BAR_E_V_I_C_DISPLAY_TM1  = 1;
    public static final int VALUE_SWAY_BAR_E_V_I_C_DISPLAY_TM2  = 2;
    public static final int VALUE_SWAY_BAR_E_V_I_C_DISPLAY_TM3  = 3;
    public static final int VALUE_SWAY_BAR_E_V_I_C_DISPLAY_TM4  = 4;
    public static final int VALUE_SWAY_BAR_E_V_I_C_DISPLAY_TM5  = 5;
    public static final int VALUE_SWAY_BAR_E_V_I_C_DISPLAY_TM6  = 6;
    public static final int VALUE_SWAY_BAR_E_V_I_C_DISPLAY_TM7  = 7;
    public static final int VALUE_SWAY_BAR_E_V_I_C_DISPLAY_TM8  = 8;
    public static final int VALUE_SWAY_BAR_E_V_I_C_DISPLAY_TM9  = 9;
    public static final int VALUE_SWAY_BAR_E_V_I_C_DISPLAY_TM10 = 10;
    public static final int VALUE_SWAY_BAR_E_V_I_C_DISPLAY_TM11 = 11;
    public static final int VALUE_SWAY_BAR_E_V_I_C_DISPLAY_TM12 = 12;
    public static final int VALUE_SWAY_BAR_E_V_I_C_DISPLAY_TM13 = 13;
    public static final int VALUE_SWAY_BAR_E_V_I_C_DISPLAY_TM14 = 14;
    public static final int VALUE_SWAY_BAR_E_V_I_C_DISPLAY_SNA  = 15;

    public static final int VALUE_TARGETGEAR_VDCM_NEUTRAL       = 0;
    public static final int VALUE_TARGETGEAR_VDCM_FORWARDGEAR_1 = 1;
    public static final int VALUE_TARGETGEAR_VDCM_FORWARDGEAR_2 = 2;
    public static final int VALUE_TARGETGEAR_VDCM_FORWARDGEAR_3 = 3;
    public static final int VALUE_TARGETGEAR_VDCM_FORWARDGEAR_4 = 4;
    public static final int VALUE_TARGETGEAR_VDCM_FORWARDGEAR_5 = 5;
    public static final int VALUE_TARGETGEAR_VDCM_FORWARDGEAR_6 = 6;
    public static final int VALUE_TARGETGEAR_VDCM_FORWARDGEAR_7 = 7;
    public static final int VALUE_TARGETGEAR_VDCM_FORWARDGEAR_8 = 8;
    public static final int VALUE_TARGETGEAR_VDCM_FORWARDGEAR_9 = 9;
    public static final int VALUE_TARGETGEAR_VDCM_PARKING       = 13;
    public static final int VALUE_TARGETGEAR_VDCM_REVERSE_GEAR  = 14;
    public static final int VALUE_TARGETGEAR_VDCM_SNA           = 15;

    public static final int VALUE_TERRAINMODESTAT_VDCM_AUTO    = 0;
    public static final int VALUE_TERRAINMODESTAT_VDCM_OFFROAD = 5;
    public static final int VALUE_TERRAINMODESTAT_VDCM_ECO     = 6;
    public static final int VALUE_TERRAINMODESTAT_VDCM_CORSA   = 7;
    public static final int VALUE_TERRAINMODESTAT_VDCM_SPORT   = 8;

    public static final int VALUE_TONNEAU_FAIL_STS_FAIL_NOT_PRESENT = 0;
    public static final int VALUE_TONNEAU_FAIL_STS_FAIL_PRESENT     = 1;

    public static final int VALUE_TONNEAU_STS_NONE   = 0;
    public static final int VALUE_TONNEAU_STS_OPEN   = 1;
    public static final int VALUE_TONNEAU_STS_CLOSED = 2;
    public static final int VALUE_TONNEAU_STS_MIDDLE = 3;

    public static final int VALUE_T_P_M_ACTIVITY_STS_TPM_ENABLED  = 0;
    public static final int VALUE_T_P_M_ACTIVITY_STS_TPM_DISABLED = 1;

    public static final int VALUE_TRAILER_LIGHT_CHECK_NOT_REQUEST = 0;
    public static final int VALUE_TRAILER_LIGHT_CHECK_REQUEST     = 1;
    public static final int VALUE_TRAILER_LIGHT_CHECK_IN_PROGRESS = 2;
    public static final int VALUE_TRAILER_LIGHT_CHECK_CANCEL      = 3;

    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_NO_WARNING                                                                = 0;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_PRESS_BRAKE_PEDAL                                                         = 1;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_TIP_NOT_AVAILABLE                                                         = 2;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_LOWER_GEAR_SHIFTS                                                         = 3;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_MANUAL_MODE_NOT_AVAILABLE                                                 = 4;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_INSERT_N                                                                  = 5;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_AUTOMATIC_MODE_NOT_AVAILABLE                                              = 6;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_PRESS_BRAKE_DELAYED_STARTUP_WARNING                                       = 7;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_CLUTCH_OVERTEMPERATURE                                                    = 8;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_MANOEUVRE_NOT_ALLOWED                                                     = 9;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_PRESS_BRAKE_PEDAL_REPEAT                                                  = 10;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_GEAR_NOT_AVAILABLE                                                        = 11;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_SHIFT_NOT_ALLOWED                                                         = 12;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_SHIFT_TO_NEUTRAL_THEN_DR                                                  = 13;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_REDUCE_GEAR_CHANGES                                                       = 14;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_CLUTCH_OVERHEATER_MUST_COOL                                               = 15;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_SERVICE_TRANSMISSION                                                      = 16;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_SERVICE_SHIFTER                                                           = 17;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_ENGAGE_PARK_BRAKE                                                         = 18;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_TRANS_TOO_COLD_PLS_WAIT                                                   = 19;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_PUSH_BUTTON_TO_SHIFT                                                      = 20;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_RETURN_SHIFTER_TO_HOME                                                    = 21;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_PRESS_BRAKE_PUSH_BUTTON_SHIFT                                             = 22;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_SERVICE_TRANS_SHUT_OFF                                                    = 23;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_ALREADY_IN_DES_GEAR                                                       = 24;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_START_ENGINE_TO_SHIFT                                                     = 25;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_SERVICE_TRANS_USE_PK_BRK                                                  = 26;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_VEHICLE_SPEED_TOO_HIGH                                                    = 27;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_TOW_HAUL_NOT_AVAILABLE                                                    = 28;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_TOW_HAUL_DISENGAGED                                                       = 29;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_TRANS_COOL_READY_TO_DRIVE                                                 = 30;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_VEHICLE_SPEED_TOO_HIGH_TO_SHIFT_P                                         = 31;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_VEHICLE_SPEED_TOO_HIGH_TO_SHIFT_R                                         = 32;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_VEHICLE_SPEED_TOO_HIGH_TO_SHIFT_D                                         = 33;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_MANUAL_SHIFT_TEMP_NOT_AVAILABLE                                           = 34;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_VEHICLE_SPEED_TOO_HIGH_TO_SHIFT_L_S                                       = 35;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_SHIFT_TO_PARK_TO_OBTAIN_DRIVABILITY                                       = 36;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_SHIFT_TO_PARK_TO_START                                                    = 37;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_APCM_IN_PROGRESS                                                          = 38;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_STOP_VEHICLETO_SHIFT                                                      = 39;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_SERVICETRANSMISSION_STOPVEHICLETOSHIFT                                    = 40;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_SERVICETRANSMISSION__STOPVEHICLE_RESTARTVEHICLEINPTOCONTINUEDRIVING       = 41;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_SERVICETRANSMISSION_STOPVEHICLETOSHIFT_RESTARTVEHICLEINPTOCONTINUEDRIVING = 42;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_PRESS_BRAKE_TO_PREVENT_VEHICLE_FROM_ROLLING                               = 43;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_TRANS_RECOVER_MODE_WARNING                                                = 45;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_PRESS_BRAKE_TO_START                                                      = 46;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_UNINTENTIONALPARKDISENGAGEMENT                                            = 47;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_PADDLES_SHIFT_NOT_AVAILABLE                                               = 48;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_MANUAL_MODE_EXIT_HOLD_RIGHT_PADDLES                                       = 49;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_VEHICLE_SPEED_TOO_HIGH_TO_SHIFT_MANUAL_GATE                               = 50;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_MANUAL_MODE_ACTIVE_HOLD_PLUS_TO_EXIT                                      = 51;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_PADDLES_DISABLED_BY_USER_SELECTION                                        = 52;
    public static final int VALUE_TRANSMISSIONWARNINGS_VDCM_LAUNCH_CLUTCH_OVER_TEMP                                                   = 53;

    public static final int VALUE_TRLR_LGT_CHK_STS_NOT_REQUEST = 0;
    public static final int VALUE_TRLR_LGT_CHK_STS_REQUEST     = 1;
    public static final int VALUE_TRLR_LGT_CHK_STS_IN_PROGRESS = 2;
    public static final int VALUE_TRLR_LGT_CHK_STS_CANCEL      = 3;

    public static final int VALUE_TRL_T_P_M_SET_PRESS_SNA = 4095;

    public static final int VALUE_T_S_C_ACTIVE_NOT_ACTIVE = 0;
    public static final int VALUE_T_S_C_ACTIVE_ACTIVE     = 1;

    public static final int VALUE_TX_FAULT_OK  = 0;
    public static final int VALUE_TX_FAULT_TPF = 1;
    public static final int VALUE_TX_FAULT_SNA = 3;

    public static final int VALUE_WAKE_RSN_NETWORK         = 0;
    public static final int VALUE_WAKE_RSN_CAN_C           = 1;
    public static final int VALUE_WAKE_RSN_CAN_I           = 2;
    public static final int VALUE_WAKE_RSN_LIN_ONE         = 3;
    public static final int VALUE_WAKE_RSN_LIN_TWO         = 4;
    public static final int VALUE_WAKE_RSN_LIN_THREE       = 5;
    public static final int VALUE_WAKE_RSN_DRV_AJAR        = 6;
    public static final int VALUE_WAKE_RSN_PSG_AJAR        = 7;
    public static final int VALUE_WAKE_RSN_L_R_AJAR        = 8;
    public static final int VALUE_WAKE_RSN_R_R_AJAR        = 9;
    public static final int VALUE_WAKE_RSN_TLG_AJAR        = 10;
    public static final int VALUE_WAKE_RSN_FG_AJAR         = 11;
    public static final int VALUE_WAKE_RSN_HOOD_AJAR       = 12;
    public static final int VALUE_WAKE_RSN_HRD_TOP_STEALTH = 13;
    public static final int VALUE_WAKE_RSN_TK_FG_SW        = 14;
    public static final int VALUE_WAKE_RSN_DRV_LK_SW       = 15;
    public static final int VALUE_WAKE_RSN_PASS_LK_SW      = 16;
    public static final int VALUE_WAKE_RSN_HAZARD_SW       = 17;
    public static final int VALUE_WAKE_RSN_SS_SW           = 18;
    public static final int VALUE_WAKE_RSN_BRK_SW          = 19;
    public static final int VALUE_WAKE_RSN_HL_SW           = 20;
    public static final int VALUE_WAKE_RSN_PD_SW           = 21;
    public static final int VALUE_WAKE_RSN_CARGO_SW        = 22;
    public static final int VALUE_WAKE_RSN_CON_LAMP_LD     = 23;
    public static final int VALUE_WAKE_RSN_REFUEL          = 24;
    public static final int VALUE_WAKE_RSN_ELCM            = 25;
    public static final int VALUE_WAKE_RSN_SNA             = 255;

    public static final int VALUE_WINDSHIELD_FLUID_STAT_OFF   = 0;
    public static final int VALUE_WINDSHIELD_FLUID_STAT_CONST = 1;
    public static final int VALUE_WINDSHIELD_FLUID_STAT_BLINK = 2;
    public static final int VALUE_WINDSHIELD_FLUID_STAT_SNA   = 3;

    public static final int VALUE_WIRELESS_PAD_STS_NO_CHARGING     = 0;
    public static final int VALUE_WIRELESS_PAD_STS_CHARGING        = 1;
    public static final int VALUE_WIRELESS_PAD_STS_FAIL_PRESENT    = 2;
    public static final int VALUE_WIRELESS_PAD_STS_PHONE_CHARGED   = 3;
    public static final int VALUE_WIRELESS_PAD_STS_PHONE_DETECTION = 4;
    public static final int VALUE_WIRELESS_PAD_STS_SEARCHING       = 5;
    public static final int VALUE_WIRELESS_PAD_STS_FOREING_DETECT  = 6;

    public static final int VALUE_WTRFUELINDLMP_ON_RQ_WATER_NOT_PRESENT = 0;
    public static final int VALUE_WTRFUELINDLMP_ON_RQ_WATER_PRESENT     = 1;

    /**
     * Request the ADS_MODE_REQ of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetADS_MODE_REQFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_WRITE_HIGH
     */
    void setADS_MODE_REQ(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported;

    /**
     * Gets the ADS_SrvSys from the vehicle.
     * @base ATLH
     * @return VALUE_ADS_SRVSYS
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getADS_SrvSys() throws PropertyNotSupported;

    /**
     * Registers listening to changes to ADS_SrvSys.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerADS_SrvSysChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to ADS_SrvSys.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterADS_SrvSysChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the AlternatorFail_VDCM from the vehicle.
     * @base ATLH
     * @return VALUE_ALTERNATORFAIL_VDCM
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getAlternatorFail_VDCM() throws PropertyNotSupported;

    /**
     * Registers listening to changes to AlternatorFail_VDCM.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerAlternatorFail_VDCMChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to AlternatorFail_VDCM.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterAlternatorFail_VDCMChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the ASCM_DesiredLevel from the vehicle.
     * @base ATLH
     * @return VALUE_ASCM_DESIREDLEVEL
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getASCM_DesiredLevel() throws PropertyNotSupported;

    /**
     * Registers listening to changes to ASCM_DesiredLevel.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerASCM_DesiredLevelChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to ASCM_DesiredLevel.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterASCM_DesiredLevelChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the ASRActive from the vehicle.
     * @base ATL
     * @return VALUE_A_S_R_ACTIVE
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getASRActive() throws PropertyNotSupported;

    /**
     * Registers listening to changes to ASRActive.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerASRActiveChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to ASRActive.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterASRActiveChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the AvgFuelLevel from the vehicle.
     * @base PN
     * @return %
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    int getAvgFuelLevel() throws PropertyNotSupported;

    /**
     * Registers listening to changes to AvgFuelLevel.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerAvgFuelLevelChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to AvgFuelLevel.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterAvgFuelLevelChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the BackliteFailSts from the vehicle.
     * @base ATLH
     * @return VALUE_BACKLITE_FAIL_STS
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    int getBackliteFailSts() throws PropertyNotSupported;

    /**
     * Registers listening to changes to BackliteFailSts.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean registerBackliteFailStsChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to BackliteFailSts.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean unregisterBackliteFailStsChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the BackliteSts from the vehicle.
     * @base ATLH
     * @return VALUE_BACKLITE_STS
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    int getBackliteSts() throws PropertyNotSupported;

    /**
     * Registers listening to changes to BackliteSts.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean registerBackliteStsChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to BackliteSts.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean unregisterBackliteStsChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the Battery from the vehicle.
     * @base PN
     * @return Volts
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    float getBattery() throws PropertyNotSupported;

    /**
     * Registers listening to changes to Battery.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerBatteryChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to Battery.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterBatteryChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the BrakePedal from the vehicle.
     * @base PN
     * @return VALUE_BRAKE_PEDAL
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getBrakePedal() throws PropertyNotSupported;

    /**
     * Registers listening to changes to BrakePedal.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerBrakePedalChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to BrakePedal.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterBrakePedalChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the BrakePedalPressure from the vehicle.
     * @base ATLH
     * @return bar
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    float getBrakePedalPressure() throws PropertyNotSupported;

    /**
     * Registers listening to changes to BrakePedalPressure.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerBrakePedalPressureChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to BrakePedalPressure.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterBrakePedalPressureChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the Brk_Stat from the vehicle.
     * @base ATLH
     * @return VALUE_BRK_STAT
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getBrk_Stat() throws PropertyNotSupported;

    /**
     * Registers listening to changes to Brk_Stat.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerBrk_StatChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to Brk_Stat.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterBrk_StatChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the BrkTrq from the vehicle.
     * @base PN
     * @return Nm
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getBrkTrq() throws PropertyNotSupported;

    /**
     * Registers listening to changes to BrkTrq.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerBrkTrqChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to BrkTrq.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterBrkTrqChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the CapoteFailSts from the vehicle.
     * @base ATLH
     * @return VALUE_CAPOTE_FAIL_STS
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    int getCapoteFailSts() throws PropertyNotSupported;

    /**
     * Registers listening to changes to CapoteFailSts.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean registerCapoteFailStsChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to CapoteFailSts.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean unregisterCapoteFailStsChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the CapoteSts from the vehicle.
     * @base ATLH
     * @return VALUE_CAPOTE_STS
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    int getCapoteSts() throws PropertyNotSupported;

    /**
     * Registers listening to changes to CapoteSts.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean registerCapoteStsChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to CapoteSts.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean unregisterCapoteStsChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the CC_SetSpdDspl_MPH_VDCM from the vehicle.
     * @base ATLH
     * @return mph
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    int getCC_SetSpdDspl_MPH_VDCM() throws PropertyNotSupported;

    /**
     * Registers listening to changes to CC_SetSpdDspl_MPH_VDCM.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean registerCC_SetSpdDspl_MPH_VDCMChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to CC_SetSpdDspl_MPH_VDCM.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean unregisterCC_SetSpdDspl_MPH_VDCMChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Request the CFG_Feature of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetCFG_FeatureFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_WRITE_HIGH
     */
    void setCFG_Feature(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported;

    /**
     * Request the CFG_SET of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetCFG_SETFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_WRITE_HIGH
     */
    void setCFG_SET(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported;

    /**
     * Request the CFG_STAT_RQ of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetCFG_STAT_RQFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_WRITE_HIGH
     */
    void setCFG_STAT_RQ(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported;

    /**
     * Request the Clear_Trailer_TPM_Settings of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetClear_Trailer_TPM_SettingsFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_WRITE_HIGH
     */
    void setClear_Trailer_TPM_Settings(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported;

    /**
     * Request the Close_Backlite_ButtonSts of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetClose_Backlite_ButtonStsFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_WRITE_HIGH
     */
    void setClose_Backlite_ButtonSts(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported;

    /**
     * Request the Close_Capote_ButtonSts of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetClose_Capote_ButtonStsFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_WRITE_HIGH
     */
    void setClose_Capote_ButtonSts(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported;

    /**
     * Request the Close_Tonneau_ButtonSts of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetClose_Tonneau_ButtonStsFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_WRITE_HIGH
     */
    void setClose_Tonneau_ButtonSts(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported;

    /**
     * Gets the COOLENT_LEVEL_STAT from the vehicle.
     * @base PN
     * @return VALUE_COOLENT_LEVEL_STAT
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getCOOLENT_LEVEL_STAT() throws PropertyNotSupported;

    /**
     * Registers listening to changes to COOLENT_LEVEL_STAT.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerCOOLENT_LEVEL_STATChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to COOLENT_LEVEL_STAT.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean unregisterCOOLENT_LEVEL_STATChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the CruiseControlLampSts from the vehicle.
     * @base ATLH
     * @return VALUE_CRUISE_CONTROL_LAMP_STS
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getCruiseControlLampSts() throws PropertyNotSupported;

    /**
     * Registers listening to changes to CruiseControlLampSts.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerCruiseControlLampStsChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to CruiseControlLampSts.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterCruiseControlLampStsChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the CruiseControlLampSts_VDCM from the vehicle.
     * @base ATLH
     * @return VALUE_CRUISECONTROLLAMPSTS_VDCM
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    int getCruiseControlLampSts_VDCM() throws PropertyNotSupported;

    /**
     * Registers listening to changes to CruiseControlLampSts_VDCM.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean registerCruiseControlLampSts_VDCMChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to CruiseControlLampSts_VDCM.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean unregisterCruiseControlLampSts_VDCMChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the CruiseControlSts_VDCM from the vehicle.
     * @base ATLH
     * @return VALUE_CRUISECONTROLSTS_VDCM
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getCruiseControlSts_VDCM() throws PropertyNotSupported;

    /**
     * Registers listening to changes to CruiseControlSts_VDCM.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerCruiseControlSts_VDCMChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to CruiseControlSts_VDCM.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterCruiseControlSts_VDCMChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the DaysToService from the vehicle.
     * @base PN2
     * @return Day
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getDaysToService() throws PropertyNotSupported;

    /**
     * Registers listening to changes to DaysToService.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerDaysToServiceChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to DaysToService.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterDaysToServiceChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the DistanceToService from the vehicle.
     * @base ATL
     * @return km or mi
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getDistanceToService() throws PropertyNotSupported;

    /**
     * Registers listening to changes to DistanceToService.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerDistanceToServiceChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to DistanceToService.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterDistanceToServiceChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the DriverPowerReq from the vehicle.
     * @base ATL
     * @return KW
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    float getDriverPowerReq() throws PropertyNotSupported;

    /**
     * Registers listening to changes to DriverPowerReq.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerDriverPowerReqChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to DriverPowerReq.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterDriverPowerReqChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Request the EcoIndexOnIPC of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetEcoIndexOnIPCFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_WRITE_HIGH
     */
    void setEcoIndexOnIPC(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported;

    /**
     * Gets the ELDActive from the vehicle.
     * @base ATL
     * @return VALUE_E_L_D_ACTIVE
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getELDActive() throws PropertyNotSupported;

    /**
     * Registers listening to changes to ELDActive.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerELDActiveChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to ELDActive.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterELDActiveChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the ElecClntHtrInletTemp from the vehicle.
     * @base PN
     * @return C
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    int getElecClntHtrInletTemp() throws PropertyNotSupported;

    /**
     * Registers listening to changes to ElecClntHtrInletTemp.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerElecClntHtrInletTempChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to ElecClntHtrInletTemp.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean unregisterElecClntHtrInletTempChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the ElecCoolantHtrPwr from the vehicle.
     * @base PN
     * @return kW
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    float getElecCoolantHtrPwr() throws PropertyNotSupported;

    /**
     * Registers listening to changes to ElecCoolantHtrPwr.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean registerElecCoolantHtrPwrChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to ElecCoolantHtrPwr.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean unregisterElecCoolantHtrPwrChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the ElectrochromicFailSts from the vehicle.
     * @base ATLH
     * @return VALUE_ELECTROCHROMIC_FAIL_STS
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    int getElectrochromicFailSts() throws PropertyNotSupported;

    /**
     * Registers listening to changes to ElectrochromicFailSts.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean registerElectrochromicFailStsChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to ElectrochromicFailSts.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean unregisterElectrochromicFailStsChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the ElectrochromicSts from the vehicle.
     * @base ATLH
     * @return VALUE_ELECTROCHROMIC_STS
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    int getElectrochromicSts() throws PropertyNotSupported;

    /**
     * Registers listening to changes to ElectrochromicSts.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean registerElectrochromicStsChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to ElectrochromicSts.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean unregisterElectrochromicStsChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Request the Eng_DrvMdRq of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetEng_DrvMdRqFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_WRITE_HIGH
     */
    void setEng_DrvMdRq(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported;

    /**
     * Gets the EngCoolTemp from the vehicle.
     * @base PN
     * @return ?øC
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    int getEngCoolTemp() throws PropertyNotSupported;

    /**
     * Registers listening to changes to EngCoolTemp.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerEngCoolTempChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to EngCoolTemp.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterEngCoolTempChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the EngineOilLevel from the vehicle.
     * @base ATL
     * @return VALUE_ENGINE_OIL_LEVEL
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    int getEngineOilLevel() throws PropertyNotSupported;

    /**
     * Registers listening to changes to EngineOilLevel.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean registerEngineOilLevelChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to EngineOilLevel.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean unregisterEngineOilLevelChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the EngineOilMin from the vehicle.
     * @base ATL
     * @return 1 if true, 0 if false
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    int getEngineOilMin() throws PropertyNotSupported;

    /**
     * Registers listening to changes to EngineOilMin.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean registerEngineOilMinChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to EngineOilMin.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean unregisterEngineOilMinChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the EngineOilOverfill from the vehicle.
     * @base ATL
     * @return 1 if true, 0 if false
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    int getEngineOilOverfill() throws PropertyNotSupported;

    /**
     * Registers listening to changes to EngineOilOverfill.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean registerEngineOilOverfillChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to EngineOilOverfill.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean unregisterEngineOilOverfillChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the EngineOilTemp from the vehicle.
     * @base PN
     * @return ?øC
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    int getEngineOilTemp() throws PropertyNotSupported;

    /**
     * Registers listening to changes to EngineOilTemp.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean registerEngineOilTempChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to EngineOilTemp.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean unregisterEngineOilTempChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the EngRun_Stat from the vehicle.
     * @base PN
     * @return VALUE_ENGRUN_STAT
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getEngRun_Stat() throws PropertyNotSupported;

    /**
     * Registers listening to changes to EngRun_Stat.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerEngRun_StatChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to EngRun_Stat.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterEngRun_StatChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Request the EPS_MODE_REQ of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetEPS_MODE_REQFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_WRITE_HIGH
     */
    void setEPS_MODE_REQ(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported;

    /**
     * Gets the ErrSys_7 from the vehicle.
     * @base PN
     * @return 1 if true, 0 if false
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getErrSys_7() throws PropertyNotSupported;

    /**
     * Registers listening to changes to ErrSys_7.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerErrSys_7Change(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to ErrSys_7.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterErrSys_7Change(FcaIVehicleStatusManagerCallback callback);

    /**
     * Request the ESC_Sft_btn_status of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetESC_Sft_btn_statusFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_WRITE_HIGH
     */
    void setESC_Sft_btn_status(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported;

    /**
     * Gets the ExhaustTemperature from the vehicle.
     * @base ATL
     * @return C
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getExhaustTemperature() throws PropertyNotSupported;

    /**
     * Registers listening to changes to ExhaustTemperature.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean registerExhaustTemperatureChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to ExhaustTemperature.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean unregisterExhaustTemperatureChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the ExternalLightSensorLevel from the vehicle.
     * @base PN2
     * @return 1 if true, 0 if false
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    int getExternalLightSensorLevel() throws PropertyNotSupported;

    /**
     * Registers listening to changes to ExternalLightSensorLevel.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean registerExternalLightSensorLevelChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to ExternalLightSensorLevel.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterExternalLightSensorLevelChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the F_DiscTemp from the vehicle.
     * @base ATLH
     * @return oC
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    int getF_DiscTemp() throws PropertyNotSupported;

    /**
     * Registers listening to changes to F_DiscTemp.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean registerF_DiscTempChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to F_DiscTemp.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean unregisterF_DiscTempChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the FRfShVlvSts from the vehicle.
     * @base PN
     * @return 1 if true, 0 if false
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getFRfShVlvSts() throws PropertyNotSupported;

    /**
     * Registers listening to changes to FRfShVlvSts.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerFRfShVlvStsChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to FRfShVlvSts.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterFRfShVlvStsChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the FrontWindowsEnable from the vehicle.
     * @base ATLH
     * @return VALUE_FRONT_WINDOWS_ENABLE
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    int getFrontWindowsEnable() throws PropertyNotSupported;

    /**
     * Registers listening to changes to FrontWindowsEnable.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean registerFrontWindowsEnableChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to FrontWindowsEnable.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean unregisterFrontWindowsEnableChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the FuelCons from the vehicle.
     * @base PN
     * @return ?æl/100ms
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    float getFuelCons() throws PropertyNotSupported;

    /**
     * Registers listening to changes to FuelCons.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean registerFuelConsChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to FuelCons.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean unregisterFuelConsChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the FuelType from the vehicle.
     * @base PN
     * @return VALUE_FUEL_TYPE
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    int getFuelType() throws PropertyNotSupported;

    /**
     * Registers listening to changes to FuelType.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerFuelTypeChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to FuelType.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterFuelTypeChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the GasPedalPosition_VDCM from the vehicle.
     * @base ATLH
     * @return %
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    float getGasPedalPosition_VDCM() throws PropertyNotSupported;

    /**
     * Registers listening to changes to GasPedalPosition_VDCM.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerGasPedalPosition_VDCMChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to GasPedalPosition_VDCM.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterGasPedalPosition_VDCMChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the GbxOilTempFront from the vehicle.
     * @base ATLH
     * @return øC
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    int getGbxOilTempFront() throws PropertyNotSupported;

    /**
     * Registers listening to changes to GbxOilTempFront.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean registerGbxOilTempFrontChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to GbxOilTempFront.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean unregisterGbxOilTempFrontChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the GbxOilTempRear from the vehicle.
     * @base ATLH
     * @return øC
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    int getGbxOilTempRear() throws PropertyNotSupported;

    /**
     * Registers listening to changes to GbxOilTempRear.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean registerGbxOilTempRearChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to GbxOilTempRear.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean unregisterGbxOilTempRearChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the GearEngaged_VDCM from the vehicle.
     * @base ATLH
     * @return VALUE_GEARENGAGED_VDCM
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getGearEngaged_VDCM() throws PropertyNotSupported;

    /**
     * Registers listening to changes to GearEngaged_VDCM.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerGearEngaged_VDCMChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to GearEngaged_VDCM.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterGearEngaged_VDCMChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the GearEngagedForDisplay from the vehicle.
     * @base ATLH
     * @return VALUE_GEAR_ENGAGED_FOR_DISPLAY
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getGearEngagedForDisplay() throws PropertyNotSupported;

    /**
     * Registers listening to changes to GearEngagedForDisplay.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerGearEngagedForDisplayChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to GearEngagedForDisplay.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterGearEngagedForDisplayChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the GearEngagedForDisplay_VDCM from the vehicle.
     * @base ATLH
     * @return VALUE_GEARENGAGEDFORDISPLAY_VDCM
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getGearEngagedForDisplay_VDCM() throws PropertyNotSupported;

    /**
     * Registers listening to changes to GearEngagedForDisplay_VDCM.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerGearEngagedForDisplay_VDCMChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to GearEngagedForDisplay_VDCM.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterGearEngagedForDisplay_VDCMChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the GF_Charge from the vehicle.
     * @base PN
     * @return mg/cycle/cyl
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    float getGF_Charge() throws PropertyNotSupported;

    /**
     * Registers listening to changes to GF_Charge.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerGF_ChargeChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to GF_Charge.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterGF_ChargeChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the HDCAutoDisabled from the vehicle.
     * @base ATL
     * @return VALUE_H_D_C_AUTO_DISABLED
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getHDCAutoDisabled() throws PropertyNotSupported;

    /**
     * Registers listening to changes to HDCAutoDisabled.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerHDCAutoDisabledChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to HDCAutoDisabled.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterHDCAutoDisabledChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the HDCAutoDisabledBrakes from the vehicle.
     * @base ATL
     * @return VALUE_H_D_C_AUTO_DISABLED_BRAKES
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getHDCAutoDisabledBrakes() throws PropertyNotSupported;

    /**
     * Registers listening to changes to HDCAutoDisabledBrakes.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerHDCAutoDisabledBrakesChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to HDCAutoDisabledBrakes.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterHDCAutoDisabledBrakesChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the HDCDisabled from the vehicle.
     * @base ATL
     * @return VALUE_H_D_C_DISABLED
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getHDCDisabled() throws PropertyNotSupported;

    /**
     * Registers listening to changes to HDCDisabled.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerHDCDisabledChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to HDCDisabled.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterHDCDisabledChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the HDCEnabled from the vehicle.
     * @base ATL
     * @return VALUE_H_D_C_ENABLED
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getHDCEnabled() throws PropertyNotSupported;

    /**
     * Registers listening to changes to HDCEnabled.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerHDCEnabledChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to HDCEnabled.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterHDCEnabledChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the HDCIntervention from the vehicle.
     * @base ATL
     * @return VALUE_H_D_C_INTERVENTION
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getHDCIntervention() throws PropertyNotSupported;

    /**
     * Registers listening to changes to HDCIntervention.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerHDCInterventionChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to HDCIntervention.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterHDCInterventionChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the HDCUnavailable4WDlow from the vehicle.
     * @base ATL
     * @return VALUE_H_D_C_UNAVAILABLE4_W_DLOW
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getHDCUnavailable4WDlow() throws PropertyNotSupported;

    /**
     * Registers listening to changes to HDCUnavailable4WDlow.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerHDCUnavailable4WDlowChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to HDCUnavailable4WDlow.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterHDCUnavailable4WDlowChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Request the HP_MODE_SEL of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetHP_MODE_SELFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_WRITE_HIGH
     */
    void setHP_MODE_SEL(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported;

    /**
     * Gets the HP_MODE_STS from the vehicle.
     * @base PN
     * @return VALUE_HP_MODE_STS
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getHP_MODE_STS() throws PropertyNotSupported;

    /**
     * Registers listening to changes to HP_MODE_STS.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerHP_MODE_STSChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to HP_MODE_STS.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterHP_MODE_STSChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the HTAuxPmpMontrngRPM from the vehicle.
     * @base PN
     * @return 1 if true, 0 if false
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getHTAuxPmpMontrngRPM() throws PropertyNotSupported;

    /**
     * Registers listening to changes to HTAuxPmpMontrngRPM.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerHTAuxPmpMontrngRPMChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to HTAuxPmpMontrngRPM.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterHTAuxPmpMontrngRPMChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the HTAuxPmpRPMAct from the vehicle.
     * @base PN
     * @return rpm
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getHTAuxPmpRPMAct() throws PropertyNotSupported;

    /**
     * Registers listening to changes to HTAuxPmpRPMAct.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerHTAuxPmpRPMActChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to HTAuxPmpRPMAct.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterHTAuxPmpRPMActChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the HTCabVlvPosn from the vehicle.
     * @base PN
     * @return %
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getHTCabVlvPosn() throws PropertyNotSupported;

    /**
     * Registers listening to changes to HTCabVlvPosn.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerHTCabVlvPosnChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to HTCabVlvPosn.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterHTCabVlvPosnChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the HTShtOffVlvReq from the vehicle.
     * @base PN
     * @return VALUE_H_T_SHT_OFF_VLV_REQ
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getHTShtOffVlvReq() throws PropertyNotSupported;

    /**
     * Registers listening to changes to HTShtOffVlvReq.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerHTShtOffVlvReqChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to HTShtOffVlvReq.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterHTShtOffVlvReqChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the IBS_I_BATT from the vehicle.
     * @base PN
     * @return I_RANGE res.
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getIBS_I_BATT() throws PropertyNotSupported;

    /**
     * Registers listening to changes to IBS_I_BATT.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerIBS_I_BATTChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to IBS_I_BATT.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterIBS_I_BATTChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the IBS_SOC from the vehicle.
     * @base PN
     * @return %
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getIBS_SOC() throws PropertyNotSupported;

    /**
     * Registers listening to changes to IBS_SOC.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerIBS_SOCChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to IBS_SOC.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterIBS_SOCChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the IBS_T_BATT from the vehicle.
     * @base PN
     * @return ?øC
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getIBS_T_BATT() throws PropertyNotSupported;

    /**
     * Registers listening to changes to IBS_T_BATT.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerIBS_T_BATTChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to IBS_T_BATT.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterIBS_T_BATTChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the IBS_V_BATT from the vehicle.
     * @base PN
     * @return Volts
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    float getIBS_V_BATT() throws PropertyNotSupported;

    /**
     * Registers listening to changes to IBS_V_BATT.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerIBS_V_BATTChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to IBS_V_BATT.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterIBS_V_BATTChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the IGN_OFF_TIME_LNG from the vehicle.
     * @base PN
     * @return min
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getIGN_OFF_TIME_LNG() throws PropertyNotSupported;

    /**
     * Registers listening to changes to IGN_OFF_TIME_LNG.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerIGN_OFF_TIME_LNGChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to IGN_OFF_TIME_LNG.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterIGN_OFF_TIME_LNGChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the IgnPosSts from the vehicle.
     * @base ATLH
     * @return VALUE_IGN_POS_STS
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getIgnPosSts() throws PropertyNotSupported;

    /**
     * Registers listening to changes to IgnPosSts.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerIgnPosStsChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to IgnPosSts.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterIgnPosStsChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the IntkAirTemp from the vehicle.
     * @base PN
     * @return ?øC
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    int getIntkAirTemp() throws PropertyNotSupported;

    /**
     * Registers listening to changes to IntkAirTemp.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean registerIntkAirTempChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to IntkAirTemp.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterIntkAirTempChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the IsolationResistance from the vehicle.
     * @base PN
     * @return kOhm
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getIsolationResistance() throws PropertyNotSupported;

    /**
     * Registers listening to changes to IsolationResistance.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerIsolationResistanceChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to IsolationResistance.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean unregisterIsolationResistanceChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Request the Launch_Sft_Btn_status of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetLaunch_Sft_Btn_statusFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_WRITE_HIGH
     */
    void setLaunch_Sft_Btn_status(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported;

    /**
     * Gets the LOBEAM_ON from the vehicle.
     * @base PN
     * @return 1 if true, 0 if false
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getLOBEAM_ON() throws PropertyNotSupported;

    /**
     * Registers listening to changes to LOBEAM_ON.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerLOBEAM_ONChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to LOBEAM_ON.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterLOBEAM_ONChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the LT_EXH_STAT from the vehicle.
     * @base ATL
     * @return 1 if true, 0 if false
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getLT_EXH_STAT() throws PropertyNotSupported;

    /**
     * Registers listening to changes to LT_EXH_STAT.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerLT_EXH_STATChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to LT_EXH_STAT.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterLT_EXH_STATChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the LTR_CoolantTemp from the vehicle.
     * @base PN
     * @return C
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getLTR_CoolantTemp() throws PropertyNotSupported;

    /**
     * Registers listening to changes to LTR_CoolantTemp.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerLTR_CoolantTempChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to LTR_CoolantTemp.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterLTR_CoolantTempChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the MAP_ENG from the vehicle.
     * @base PN
     * @return kPa
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    float getMAP_ENG() throws PropertyNotSupported;

    /**
     * Registers listening to changes to MAP_ENG.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerMAP_ENGChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to MAP_ENG.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterMAP_ENGChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the MdsAct from the vehicle.
     * @base PN
     * @return 1 if true, 0 if false
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getMdsAct() throws PropertyNotSupported;

    /**
     * Registers listening to changes to MdsAct.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerMdsActChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to MdsAct.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterMdsActChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the MemRq_FobNum from the vehicle.
     * @base ATL
     * @return VALUE_MEMRQ_FOBNUM
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getMemRq_FobNum() throws PropertyNotSupported;

    /**
     * Registers listening to changes to MemRq_FobNum.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerMemRq_FobNumChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to MemRq_FobNum.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterMemRq_FobNumChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the MRM_Status from the vehicle.
     * @base ATLH
     * @return VALUE_MRM_STATUS
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getMRM_Status() throws PropertyNotSupported;

    /**
     * Registers listening to changes to MRM_Status.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerMRM_StatusChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to MRM_Status.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterMRM_StatusChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the MRM_Status_C2 from the vehicle.
     * @base ATLH
     * @return VALUE_MRM_STATUS_C2
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getMRM_Status_C2() throws PropertyNotSupported;

    /**
     * Registers listening to changes to MRM_Status_C2.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerMRM_Status_C2Change(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to MRM_Status_C2.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterMRM_Status_C2Change(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the MtrPwrUsageDisp from the vehicle.
     * @base ATL
     * @return %
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    float getMtrPwrUsageDisp() throws PropertyNotSupported;

    /**
     * Registers listening to changes to MtrPwrUsageDisp.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerMtrPwrUsageDispChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to MtrPwrUsageDisp.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterMtrPwrUsageDispChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the NAT_GAS_STAT from the vehicle.
     * @base ATL
     * @return 1 if true, 0 if false
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    float getNAT_GAS_STAT() throws PropertyNotSupported;

    /**
     * Registers listening to changes to NAT_GAS_STAT.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerNAT_GAS_STATChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to NAT_GAS_STAT.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterNAT_GAS_STATChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Request the NumTrlAxles of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetNumTrlAxlesFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_WRITE_HIGH
     */
    void setNumTrlAxles(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported;

    /**
     * Request the NumTrlTires of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetNumTrlTiresFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_WRITE_HIGH
     */
    void setNumTrlTires(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported;

    /**
     * Gets the Odometer from the vehicle.
     * @base PN
     * @return km
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    float getOdometer() throws PropertyNotSupported;

    /**
     * Registers listening to changes to Odometer.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerOdometerChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to Odometer.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterOdometerChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the OIL_PRESS from the vehicle.
     * @base PN
     * @return kPaG
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    int getOIL_PRESS() throws PropertyNotSupported;

    /**
     * Registers listening to changes to OIL_PRESS.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerOIL_PRESSChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to OIL_PRESS.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterOIL_PRESSChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the OilLifeLeft from the vehicle.
     * @base PN
     * @return %
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    int getOilLifeLeft() throws PropertyNotSupported;

    /**
     * Registers listening to changes to OilLifeLeft.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerOilLifeLeftChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to OilLifeLeft.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterOilLifeLeftChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Request the Open_Backlite_ButtonSts of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetOpen_Backlite_ButtonStsFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_WRITE_HIGH
     */
    void setOpen_Backlite_ButtonSts(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported;

    /**
     * Request the Open_Capote_ButtonSts of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetOpen_Capote_ButtonStsFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_WRITE_HIGH
     */
    void setOpen_Capote_ButtonSts(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported;

    /**
     * Request the Open_Tonneau_ButtonSts of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetOpen_Tonneau_ButtonStsFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_WRITE_HIGH
     */
    void setOpen_Tonneau_ButtonSts(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported;

    /**
     * Gets the OperationalModeSts from the vehicle.
     * @base ATL
     * @return VALUE_OPERATIONAL_MODE_STS
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getOperationalModeSts() throws PropertyNotSupported;

    /**
     * Registers listening to changes to OperationalModeSts.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerOperationalModeStsChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to OperationalModeSts.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterOperationalModeStsChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the PdlPosActual_VDCM from the vehicle.
     * @base ATLH
     * @return %
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    float getPdlPosActual_VDCM() throws PropertyNotSupported;

    /**
     * Registers listening to changes to PdlPosActual_VDCM.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerPdlPosActual_VDCMChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to PdlPosActual_VDCM.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterPdlPosActual_VDCMChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the PowerMode from the vehicle.
     * @base PN
     * @return VALUE_POWER_MODE
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getPowerMode() throws PropertyNotSupported;

    /**
     * Registers listening to changes to PowerMode.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerPowerModeChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to PowerMode.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterPowerModeChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the PowertrainPrplsnActv from the vehicle.
     * @base ATL
     * @return VALUE_POWERTRAIN_PRPLSN_ACTV
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHPOWERTRAIN_READ_HIGH
     */
    int getPowertrainPrplsnActv() throws PropertyNotSupported;

    /**
     * Registers listening to changes to PowertrainPrplsnActv.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHPOWERTRAIN_READ_HIGH
     */
    boolean registerPowertrainPrplsnActvChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to PowertrainPrplsnActv.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHPOWERTRAIN_READ_HIGH
     */
    boolean unregisterPowertrainPrplsnActvChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the PowertrainPrplsnActv_VDCM from the vehicle.
     * @base ATLH
     * @return VALUE_POWERTRAINPRPLSNACTV_VDCM
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getPowertrainPrplsnActv_VDCM() throws PropertyNotSupported;

    /**
     * Registers listening to changes to PowertrainPrplsnActv_VDCM.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerPowertrainPrplsnActv_VDCMChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to PowertrainPrplsnActv_VDCM.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterPowertrainPrplsnActv_VDCMChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Request the Program_Single_TPM of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetProgram_Single_TPMFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_WRITE_HIGH
     */
    void setProgram_Single_TPM(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported;

    /**
     * Gets the R_DiscTemp from the vehicle.
     * @base ATLH
     * @return oC
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getR_DiscTemp() throws PropertyNotSupported;

    /**
     * Registers listening to changes to R_DiscTemp.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerR_DiscTempChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to R_DiscTemp.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterR_DiscTempChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the RAD_FAN1_STAT from the vehicle.
     * @base PN
     * @return %
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getRAD_FAN1_STAT() throws PropertyNotSupported;

    /**
     * Registers listening to changes to RAD_FAN1_STAT.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerRAD_FAN1_STATChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to RAD_FAN1_STAT.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterRAD_FAN1_STATChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the REF_VEH_SPEED from the vehicle.
     * @base ATLH
     * @return kph
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    float getREF_VEH_SPEED() throws PropertyNotSupported;

    /**
     * Registers listening to changes to REF_VEH_SPEED.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerREF_VEH_SPEEDChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to REF_VEH_SPEED.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterREF_VEH_SPEEDChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the RemoteStart from the vehicle.
     * @base PN
     * @return 1 if true, 0 if false
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getRemoteStart() throws PropertyNotSupported;

    /**
     * Registers listening to changes to RemoteStart.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerRemoteStartChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to RemoteStart.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterRemoteStartChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the RemSt_Inhibit from the vehicle.
     * @base PN
     * @return VALUE_REMST_INHIBIT
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getRemSt_Inhibit() throws PropertyNotSupported;

    /**
     * Registers listening to changes to RemSt_Inhibit.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerRemSt_InhibitChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to RemSt_Inhibit.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterRemSt_InhibitChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Request the Roof_Elec_ButtonSts of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetRoof_Elec_ButtonStsFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_WRITE_HIGH
     */
    void setRoof_Elec_ButtonSts(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported;

    /**
     * Request the SelectedTPMTrailer_Number of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetSelectedTPMTrailer_NumberFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_WRITE_HIGH
     */
    void setSelectedTPMTrailer_Number(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported;

    /**
     * Gets the ShiftInProgress from the vehicle.
     * @base ATLH
     * @return VALUE_SHIFT_IN_PROGRESS
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getShiftInProgress() throws PropertyNotSupported;

    /**
     * Registers listening to changes to ShiftInProgress.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerShiftInProgressChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to ShiftInProgress.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterShiftInProgressChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the ShiftLeverPosition_VDCM from the vehicle.
     * @base ATLH
     * @return VALUE_SHIFTLEVERPOSITION_VDCM
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getShiftLeverPosition_VDCM() throws PropertyNotSupported;

    /**
     * Registers listening to changes to ShiftLeverPosition_VDCM.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerShiftLeverPosition_VDCMChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to ShiftLeverPosition_VDCM.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterShiftLeverPosition_VDCMChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the SpeedLimit_Value from the vehicle.
     * @base PN2
     * @return VALUE_SPEEDLIMIT_VALUE
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getSpeedLimit_Value() throws PropertyNotSupported;

    /**
     * Registers listening to changes to SpeedLimit_Value.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerSpeedLimit_ValueChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to SpeedLimit_Value.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterSpeedLimit_ValueChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the Speedometer from the vehicle.
     * @base PN
     * @return km/h
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    float getSpeedometer() throws PropertyNotSupported;

    /**
     * Registers listening to changes to Speedometer.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerSpeedometerChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to Speedometer.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterSpeedometerChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Request the Start_TPM_Programming of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetStart_TPM_ProgrammingFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_WRITE_HIGH
     */
    void setStart_TPM_Programming(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported;

    /**
     * Request the Stop_TPM_Programming of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetStop_TPM_ProgrammingFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_WRITE_HIGH
     */
    void setStop_TPM_Programming(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported;

    /**
     * Gets the SumTorqueStatic from the vehicle.
     * @base ATLH
     * @return Nm
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getSumTorqueStatic() throws PropertyNotSupported;

    /**
     * Registers listening to changes to SumTorqueStatic.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerSumTorqueStaticChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to SumTorqueStatic.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterSumTorqueStaticChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the SumTorqueStatic_VDCM from the vehicle.
     * @base ATLH
     * @return Nm
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getSumTorqueStatic_VDCM() throws PropertyNotSupported;

    /**
     * Registers listening to changes to SumTorqueStatic_VDCM.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerSumTorqueStatic_VDCMChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to SumTorqueStatic_VDCM.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterSumTorqueStatic_VDCMChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the SwayBar_Sts from the vehicle.
     * @base ATLH
     * @return VALUE_SWAYBAR_STS
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getSwayBar_Sts() throws PropertyNotSupported;

    /**
     * Registers listening to changes to SwayBar_Sts.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerSwayBar_StsChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to SwayBar_Sts.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterSwayBar_StsChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the SwayBarEVICDisplay from the vehicle.
     * @base ATLH
     * @return VALUE_SWAY_BAR_E_V_I_C_DISPLAY
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getSwayBarEVICDisplay() throws PropertyNotSupported;

    /**
     * Registers listening to changes to SwayBarEVICDisplay.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerSwayBarEVICDisplayChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to SwayBarEVICDisplay.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterSwayBarEVICDisplayChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the TargetGear_VDCM from the vehicle.
     * @base ATLH
     * @return VALUE_TARGETGEAR_VDCM
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getTargetGear_VDCM() throws PropertyNotSupported;

    /**
     * Registers listening to changes to TargetGear_VDCM.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerTargetGear_VDCMChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to TargetGear_VDCM.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterTargetGear_VDCMChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the TerrainModeStat_VDCM from the vehicle.
     * @base ATLH
     * @return VALUE_TERRAINMODESTAT_VDCM
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getTerrainModeStat_VDCM() throws PropertyNotSupported;

    /**
     * Registers listening to changes to TerrainModeStat_VDCM.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerTerrainModeStat_VDCMChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to TerrainModeStat_VDCM.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterTerrainModeStat_VDCMChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the TonneauFailSts from the vehicle.
     * @base ATLH
     * @return VALUE_TONNEAU_FAIL_STS
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    int getTonneauFailSts() throws PropertyNotSupported;

    /**
     * Registers listening to changes to TonneauFailSts.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean registerTonneauFailStsChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to TonneauFailSts.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean unregisterTonneauFailStsChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the TonneauSts from the vehicle.
     * @base ATLH
     * @return VALUE_TONNEAU_STS
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    int getTonneauSts() throws PropertyNotSupported;

    /**
     * Registers listening to changes to TonneauSts.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean registerTonneauStsChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to TonneauSts.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean unregisterTonneauStsChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the TPMActivitySts from the vehicle.
     * @base ATL
     * @return VALUE_T_P_M_ACTIVITY_STS
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getTPMActivitySts() throws PropertyNotSupported;

    /**
     * Registers listening to changes to TPMActivitySts.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerTPMActivityStsChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to TPMActivitySts.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterTPMActivityStsChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the TrailerLightCheck from the vehicle.
     * @base PN
     * @return VALUE_TRAILER_LIGHT_CHECK
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    int getTrailerLightCheck() throws PropertyNotSupported;

    /**
     * Registers listening to changes to TrailerLightCheck.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean registerTrailerLightCheckChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to TrailerLightCheck.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean unregisterTrailerLightCheckChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the TransmissionWarnings_VDCM from the vehicle.
     * @base ATLH
     * @return VALUE_TRANSMISSIONWARNINGS_VDCM
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    int getTransmissionWarnings_VDCM() throws PropertyNotSupported;

    /**
     * Registers listening to changes to TransmissionWarnings_VDCM.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean registerTransmissionWarnings_VDCMChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to TransmissionWarnings_VDCM.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean unregisterTransmissionWarnings_VDCMChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the TrlrLgtChkSts from the vehicle.
     * @base PN
     * @return VALUE_TRLR_LGT_CHK_STS
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getTrlrLgtChkSts() throws PropertyNotSupported;

    /**
     * Registers listening to changes to TrlrLgtChkSts.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerTrlrLgtChkStsChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to TrlrLgtChkSts.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterTrlrLgtChkStsChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Request the TrlTPMSetPress of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetTrlTPMSetPressFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_WRITE_HIGH
     */
    void setTrlTPMSetPress(float value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported;

    /**
     * Gets the TSCActive from the vehicle.
     * @base ATL
     * @return VALUE_T_S_C_ACTIVE
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getTSCActive() throws PropertyNotSupported;

    /**
     * Registers listening to changes to TSCActive.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerTSCActiveChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to TSCActive.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterTSCActiveChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the TX_FAULT from the vehicle.
     * @base PN
     * @return VALUE_TX_FAULT
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getTX_FAULT() throws PropertyNotSupported;

    /**
     * Registers listening to changes to TX_FAULT.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerTX_FAULTChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to TX_FAULT.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterTX_FAULTChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the TX_TEMP from the vehicle.
     * @base PN
     * @return ?øC
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    int getTX_TEMP() throws PropertyNotSupported;

    /**
     * Registers listening to changes to TX_TEMP.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean registerTX_TEMPChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to TX_TEMP.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean unregisterTX_TEMPChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the VehSpd_MPH from the vehicle.
     * @base PN
     * @return 1 if true, 0 if false
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getVehSpd_MPH() throws PropertyNotSupported;

    /**
     * Registers listening to changes to VehSpd_MPH.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerVehSpd_MPHChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to VehSpd_MPH.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterVehSpd_MPHChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the WakeRsn from the vehicle.
     * @base PN
     * @return VALUE_WAKE_RSN
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getWakeRsn() throws PropertyNotSupported;

    /**
     * Registers listening to changes to WakeRsn.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerWakeRsnChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to WakeRsn.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean unregisterWakeRsnChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the Windshield_Fluid_Stat from the vehicle.
     * @base PN
     * @return VALUE_WINDSHIELD_FLUID_STAT
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getWindshield_Fluid_Stat() throws PropertyNotSupported;

    /**
     * Registers listening to changes to Windshield_Fluid_Stat.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean registerWindshield_Fluid_StatChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to Windshield_Fluid_Stat.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean unregisterWindshield_Fluid_StatChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the WirelessPadSts from the vehicle.
     * @base ATL
     * @return VALUE_WIRELESS_PAD_STS
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    int getWirelessPadSts() throws PropertyNotSupported;

    /**
     * Registers listening to changes to WirelessPadSts.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean registerWirelessPadStsChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to WirelessPadSts.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean unregisterWirelessPadStsChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Gets the WtrFuelIndLmp_On_Rq from the vehicle.
     * @base ATL
     * @return VALUE_WTRFUELINDLMP_ON_RQ
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    int getWtrFuelIndLmp_On_Rq() throws PropertyNotSupported;

    /**
     * Registers listening to changes to WtrFuelIndLmp_On_Rq.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_HIGH
     */
    boolean registerWtrFuelIndLmp_On_RqChange(FcaIVehicleStatusManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to WtrFuelIndLmp_On_Rq.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHSTATUS_READ_LOW
     */
    boolean unregisterWtrFuelIndLmp_On_RqChange(FcaIVehicleStatusManagerCallback callback);

    /**
     * Callback interface to register IVehicleStatusManager against.
     */
    public interface FcaIVehicleStatusManagerCallback {
        default void onSetADS_MODE_REQFailed() { }
        default void onADS_SrvSysChange(int value) { }
        default void onAlternatorFail_VDCMChange(int value) { }
        default void onASCM_DesiredLevelChange(int value) { }
        default void onASRActiveChange(int value) { }
        default void onAvgFuelLevelChange(int value) { }
        default void onBackliteFailStsChange(int value) { }
        default void onBackliteStsChange(int value) { }
        default void onBatteryChange(float value) { }
        default void onBrakePedalChange(int value) { }
        default void onBrakePedalPressureChange(float value) { }
        default void onBrk_StatChange(int value) { }
        default void onBrkTrqChange(int value) { }
        default void onCapoteFailStsChange(int value) { }
        default void onCapoteStsChange(int value) { }
        default void onCC_SetSpdDspl_MPH_VDCMChange(int value) { }
        default void onSetCFG_FeatureFailed() { }
        default void onSetCFG_SETFailed() { }
        default void onSetCFG_STAT_RQFailed() { }
        default void onSetClear_Trailer_TPM_SettingsFailed() { }
        default void onSetClose_Backlite_ButtonStsFailed() { }
        default void onSetClose_Capote_ButtonStsFailed() { }
        default void onSetClose_Tonneau_ButtonStsFailed() { }
        default void onCOOLENT_LEVEL_STATChange(int value) { }
        default void onCruiseControlLampStsChange(int value) { }
        default void onCruiseControlLampSts_VDCMChange(int value) { }
        default void onCruiseControlSts_VDCMChange(int value) { }
        default void onDaysToServiceChange(int value) { }
        default void onDistanceToServiceChange(int value) { }
        default void onDriverPowerReqChange(float value) { }
        default void onSetEcoIndexOnIPCFailed() { }
        default void onELDActiveChange(int value) { }
        default void onElecClntHtrInletTempChange(int value) { }
        default void onElecCoolantHtrPwrChange(float value) { }
        default void onElectrochromicFailStsChange(int value) { }
        default void onElectrochromicStsChange(int value) { }
        default void onSetEng_DrvMdRqFailed() { }
        default void onEngCoolTempChange(int value) { }
        default void onEngineOilLevelChange(int value) { }
        default void onEngineOilMinChange(int value) { }
        default void onEngineOilOverfillChange(int value) { }
        default void onEngineOilTempChange(int value) { }
        default void onEngRun_StatChange(int value) { }
        default void onSetEPS_MODE_REQFailed() { }
        default void onErrSys_7Change(int value) { }
        default void onSetESC_Sft_btn_statusFailed() { }
        default void onExhaustTemperatureChange(int value) { }
        default void onExternalLightSensorLevelChange(int value) { }
        default void onF_DiscTempChange(int value) { }
        default void onFRfShVlvStsChange(int value) { }
        default void onFrontWindowsEnableChange(int value) { }
        default void onFuelConsChange(float value) { }
        default void onFuelTypeChange(int value) { }
        default void onGasPedalPosition_VDCMChange(float value) { }
        default void onGbxOilTempFrontChange(int value) { }
        default void onGbxOilTempRearChange(int value) { }
        default void onGearEngaged_VDCMChange(int value) { }
        default void onGearEngagedForDisplayChange(int value) { }
        default void onGearEngagedForDisplay_VDCMChange(int value) { }
        default void onGF_ChargeChange(float value) { }
        default void onHDCAutoDisabledChange(int value) { }
        default void onHDCAutoDisabledBrakesChange(int value) { }
        default void onHDCDisabledChange(int value) { }
        default void onHDCEnabledChange(int value) { }
        default void onHDCInterventionChange(int value) { }
        default void onHDCUnavailable4WDlowChange(int value) { }
        default void onSetHP_MODE_SELFailed() { }
        default void onHP_MODE_STSChange(int value) { }
        default void onHTAuxPmpMontrngRPMChange(int value) { }
        default void onHTAuxPmpRPMActChange(int value) { }
        default void onHTCabVlvPosnChange(int value) { }
        default void onHTShtOffVlvReqChange(int value) { }
        default void onIBS_I_BATTChange(int value) { }
        default void onIBS_SOCChange(int value) { }
        default void onIBS_T_BATTChange(int value) { }
        default void onIBS_V_BATTChange(float value) { }
        default void onIGN_OFF_TIME_LNGChange(int value) { }
        default void onIgnPosStsChange(int value) { }
        default void onIntkAirTempChange(int value) { }
        default void onIsolationResistanceChange(int value) { }
        default void onSetLaunch_Sft_Btn_statusFailed() { }
        default void onLOBEAM_ONChange(int value) { }
        default void onLT_EXH_STATChange(int value) { }
        default void onLTR_CoolantTempChange(int value) { }
        default void onMAP_ENGChange(float value) { }
        default void onMdsActChange(int value) { }
        default void onMemRq_FobNumChange(int value) { }
        default void onMRM_StatusChange(int value) { }
        default void onMRM_Status_C2Change(int value) { }
        default void onMtrPwrUsageDispChange(float value) { }
        default void onNAT_GAS_STATChange(float value) { }
        default void onSetNumTrlAxlesFailed() { }
        default void onSetNumTrlTiresFailed() { }
        default void onOdometerChange(float value) { }
        default void onOIL_PRESSChange(int value) { }
        default void onOilLifeLeftChange(int value) { }
        default void onSetOpen_Backlite_ButtonStsFailed() { }
        default void onSetOpen_Capote_ButtonStsFailed() { }
        default void onSetOpen_Tonneau_ButtonStsFailed() { }
        default void onOperationalModeStsChange(int value) { }
        default void onPdlPosActual_VDCMChange(float value) { }
        default void onPowerModeChange(int value) { }
        default void onPowertrainPrplsnActvChange(int value) { }
        default void onPowertrainPrplsnActv_VDCMChange(int value) { }
        default void onSetProgram_Single_TPMFailed() { }
        default void onR_DiscTempChange(int value) { }
        default void onRAD_FAN1_STATChange(int value) { }
        default void onREF_VEH_SPEEDChange(float value) { }
        default void onRemoteStartChange(int value) { }
        default void onRemSt_InhibitChange(int value) { }
        default void onSetRoof_Elec_ButtonStsFailed() { }
        default void onSetSelectedTPMTrailer_NumberFailed() { }
        default void onShiftInProgressChange(int value) { }
        default void onShiftLeverPosition_VDCMChange(int value) { }
        default void onSpeedLimit_ValueChange(int value) { }
        default void onSpeedometerChange(float value) { }
        default void onSetStart_TPM_ProgrammingFailed() { }
        default void onSetStop_TPM_ProgrammingFailed() { }
        default void onSumTorqueStaticChange(int value) { }
        default void onSumTorqueStatic_VDCMChange(int value) { }
        default void onSwayBar_StsChange(int value) { }
        default void onSwayBarEVICDisplayChange(int value) { }
        default void onTargetGear_VDCMChange(int value) { }
        default void onTerrainModeStat_VDCMChange(int value) { }
        default void onTonneauFailStsChange(int value) { }
        default void onTonneauStsChange(int value) { }
        default void onTPMActivityStsChange(int value) { }
        default void onTrailerLightCheckChange(int value) { }
        default void onTransmissionWarnings_VDCMChange(int value) { }
        default void onTrlrLgtChkStsChange(int value) { }
        default void onSetTrlTPMSetPressFailed() { }
        default void onTSCActiveChange(int value) { }
        default void onTX_FAULTChange(int value) { }
        default void onTX_TEMPChange(int value) { }
        default void onVehSpd_MPHChange(int value) { }
        default void onWakeRsnChange(int value) { }
        default void onWindshield_Fluid_StatChange(int value) { }
        default void onWirelessPadStsChange(int value) { }
        default void onWtrFuelIndLmp_On_RqChange(int value) { }
    }
}
