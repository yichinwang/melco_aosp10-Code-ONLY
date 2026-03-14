package com.fca.uconnect.managers;

import com.fca.uconnect.PropertyNotSupported;

/**
 * IVehicleComfortManager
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
public interface IVehicleComfortManager extends IFcaBaseInterface {

    /**
     * This interface version.
     */
    public static final String version = "3.2";

    public static final int VALUE_ALLOW_CLIMATE_SCHD1_ANY_TIME                      = 0;
    public static final int VALUE_ALLOW_CLIMATE_SCHD1_PLUGGED_IN_ONLY               = 1;
    public static final int VALUE_ALLOW_CLIMATE_SCHD1_PLUGGED_IN_AND_IN_CHARGE_SCHD = 2;
    public static final int VALUE_ALLOW_CLIMATE_SCHD1_SNA                           = 3;

    public static final int VALUE_ALLOWCLIMATESCHD1_STS_ANY_TIME                      = 0;
    public static final int VALUE_ALLOWCLIMATESCHD1_STS_PLUGGED_IN_ONLY               = 1;
    public static final int VALUE_ALLOWCLIMATESCHD1_STS_PLUGGED_IN_AND_IN_CHARGE_SCHD = 2;
    public static final int VALUE_ALLOWCLIMATESCHD1_STS_SNA                           = 3;

    public static final int VALUE_ALLOW_CLIMATE_SCHD2_ANY_TIME                      = 0;
    public static final int VALUE_ALLOW_CLIMATE_SCHD2_PLUGGED_IN_ONLY               = 1;
    public static final int VALUE_ALLOW_CLIMATE_SCHD2_PLUGGED_IN_AND_IN_CHARGE_SCHD = 2;
    public static final int VALUE_ALLOW_CLIMATE_SCHD2_SNA                           = 3;

    public static final int VALUE_ALLOWCLIMATESCHD2_STS_ANY_TIME                      = 0;
    public static final int VALUE_ALLOWCLIMATESCHD2_STS_PLUGGED_IN_ONLY               = 1;
    public static final int VALUE_ALLOWCLIMATESCHD2_STS_PLUGGED_IN_AND_IN_CHARGE_SCHD = 2;
    public static final int VALUE_ALLOWCLIMATESCHD2_STS_SNA                           = 3;

    public static final int VALUE_AVERAGE_TEMP_C_SNA = 511;

    public static final int VALUE_AVERAGE_TEMP_F_SNA = 511;

    public static final int VALUE_CLIMATE_CABIN_TEMP1_SNA = 31;

    public static final int VALUE_CLIMATE_CABIN_TEMP1_STS_SNA = 31;

    public static final int VALUE_CLIMATE_CABIN_TEMP2_SNA = 31;

    public static final int VALUE_CLIMATE_CABIN_TEMP2_STS_SNA = 31;

    public static final int VALUE_CLIMATESCHD1_DAY_NO_SELECTION    = 0;
    public static final int VALUE_CLIMATESCHD1_DAY_M               = 1;
    public static final int VALUE_CLIMATESCHD1_DAY_T               = 2;
    public static final int VALUE_CLIMATESCHD1_DAY_TM              = 3;
    public static final int VALUE_CLIMATESCHD1_DAY_W               = 4;
    public static final int VALUE_CLIMATESCHD1_DAY_WM              = 5;
    public static final int VALUE_CLIMATESCHD1_DAY_WT              = 6;
    public static final int VALUE_CLIMATESCHD1_DAY_WTM             = 7;
    public static final int VALUE_CLIMATESCHD1_DAY_TH              = 8;
    public static final int VALUE_CLIMATESCHD1_DAY_TH_M            = 9;
    public static final int VALUE_CLIMATESCHD1_DAY_TH_T            = 10;
    public static final int VALUE_CLIMATESCHD1_DAY_TH_T_M          = 11;
    public static final int VALUE_CLIMATESCHD1_DAY_TH_W            = 12;
    public static final int VALUE_CLIMATESCHD1_DAY_TH_W_M          = 13;
    public static final int VALUE_CLIMATESCHD1_DAY_TH_W_T          = 14;
    public static final int VALUE_CLIMATESCHD1_DAY_TH_W_T_M        = 15;
    public static final int VALUE_CLIMATESCHD1_DAY_F               = 16;
    public static final int VALUE_CLIMATESCHD1_DAY_FM              = 17;
    public static final int VALUE_CLIMATESCHD1_DAY_FT              = 18;
    public static final int VALUE_CLIMATESCHD1_DAY_FTM             = 19;
    public static final int VALUE_CLIMATESCHD1_DAY_FW              = 20;
    public static final int VALUE_CLIMATESCHD1_DAY_FWM             = 21;
    public static final int VALUE_CLIMATESCHD1_DAY_FWT             = 22;
    public static final int VALUE_CLIMATESCHD1_DAY_FWTM            = 23;
    public static final int VALUE_CLIMATESCHD1_DAY_F_TH            = 24;
    public static final int VALUE_CLIMATESCHD1_DAY_F_TH_M          = 25;
    public static final int VALUE_CLIMATESCHD1_DAY_F_TH_T          = 26;
    public static final int VALUE_CLIMATESCHD1_DAY_F_TH_T_M        = 27;
    public static final int VALUE_CLIMATESCHD1_DAY_F_TH_W          = 28;
    public static final int VALUE_CLIMATESCHD1_DAY_F_TH_W_M        = 29;
    public static final int VALUE_CLIMATESCHD1_DAY_F_TH_W_T        = 30;
    public static final int VALUE_CLIMATESCHD1_DAY_F_TH_W_T_M      = 31;
    public static final int VALUE_CLIMATESCHD1_DAY_S               = 32;
    public static final int VALUE_CLIMATESCHD1_DAY_SM              = 33;
    public static final int VALUE_CLIMATESCHD1_DAY_ST              = 34;
    public static final int VALUE_CLIMATESCHD1_DAY_STM             = 35;
    public static final int VALUE_CLIMATESCHD1_DAY_SW              = 36;
    public static final int VALUE_CLIMATESCHD1_DAY_SWM             = 37;
    public static final int VALUE_CLIMATESCHD1_DAY_SWT             = 38;
    public static final int VALUE_CLIMATESCHD1_DAY_SWTM            = 39;
    public static final int VALUE_CLIMATESCHD1_DAY_S_TH            = 40;
    public static final int VALUE_CLIMATESCHD1_DAY_S_TH_M          = 41;
    public static final int VALUE_CLIMATESCHD1_DAY_S_TH_T          = 42;
    public static final int VALUE_CLIMATESCHD1_DAY_S_TH_T_M        = 43;
    public static final int VALUE_CLIMATESCHD1_DAY_S_TH_W          = 44;
    public static final int VALUE_CLIMATESCHD1_DAY_S_TH_W_M        = 45;
    public static final int VALUE_CLIMATESCHD1_DAY_S_TH_W_T        = 46;
    public static final int VALUE_CLIMATESCHD1_DAY_S_TH_W_T_M      = 47;
    public static final int VALUE_CLIMATESCHD1_DAY_SF              = 48;
    public static final int VALUE_CLIMATESCHD1_DAY_SFM             = 49;
    public static final int VALUE_CLIMATESCHD1_DAY_SFT             = 50;
    public static final int VALUE_CLIMATESCHD1_DAY_SFTM            = 51;
    public static final int VALUE_CLIMATESCHD1_DAY_SFW             = 52;
    public static final int VALUE_CLIMATESCHD1_DAY_SFWM            = 53;
    public static final int VALUE_CLIMATESCHD1_DAY_SFWT            = 54;
    public static final int VALUE_CLIMATESCHD1_DAY_SFWTM           = 55;
    public static final int VALUE_CLIMATESCHD1_DAY_S_F_TH          = 56;
    public static final int VALUE_CLIMATESCHD1_DAY_S_F_TH_M        = 57;
    public static final int VALUE_CLIMATESCHD1_DAY_S_F_TH_T        = 58;
    public static final int VALUE_CLIMATESCHD1_DAY_S_F_TH_T_M      = 59;
    public static final int VALUE_CLIMATESCHD1_DAY_S_F_TH_W        = 60;
    public static final int VALUE_CLIMATESCHD1_DAY_S_F_TH_W_M      = 61;
    public static final int VALUE_CLIMATESCHD1_DAY_S_F_TH_W_T      = 62;
    public static final int VALUE_CLIMATESCHD1_DAY_S_F_TH_W_T_M    = 63;
    public static final int VALUE_CLIMATESCHD1_DAY_SU              = 64;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_M            = 65;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_T            = 66;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_T_M          = 67;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_W            = 68;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_W_M          = 69;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_W_T          = 70;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_W_T_M        = 71;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_TH           = 72;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_TH_M         = 73;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_TH_T         = 74;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_TH_T_M       = 75;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_TH_W         = 76;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_TH_W_M       = 77;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_TH_W_T       = 78;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_TH_W_T_M     = 79;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_F            = 80;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_F_M          = 81;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_F_T          = 82;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_F_T_M        = 83;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_F_W          = 84;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_F_W_M        = 85;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_F_W_T        = 86;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_F_W_T_M      = 87;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_F_TH         = 88;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_F_TH_M       = 89;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_F_TH_T       = 90;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_F_TH_T_M     = 91;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_F_TH_W       = 92;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_F_TH_W_M     = 93;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_F_TH_W_T     = 94;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_F_TH_W_T_M   = 95;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S            = 96;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_M          = 97;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_T          = 98;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_T_M        = 99;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_W          = 100;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_W_M        = 101;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_W_T        = 102;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_W_T_M      = 103;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_TH         = 104;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_TH_M       = 105;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_TH_T       = 106;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_TH_T_M     = 107;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_TH_W       = 108;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_TH_W_M     = 109;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_TH_W_T     = 110;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_TH_W_T_M   = 111;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_F          = 112;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_F_M        = 113;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_F_T        = 114;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_F_T_M      = 115;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_F_W        = 116;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_F_W_M      = 117;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_F_W_T      = 118;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_F_W_T_M    = 119;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_F_TH       = 120;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_F_TH_M     = 121;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_F_TH_T     = 122;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_F_TH_T_M   = 123;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_F_TH_W     = 124;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_F_TH_W_M   = 125;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_F_TH_W_T   = 126;
    public static final int VALUE_CLIMATESCHD1_DAY_SU_S_F_TH_W_T_M = 127;
    public static final int VALUE_CLIMATESCHD1_DAY_SNA             = 255;

    public static final int VALUE_CLIMATESCHD1_DAY_STS_NO_SELECTION    = 0;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_M               = 1;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_T               = 2;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_TM              = 3;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_W               = 4;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_WM              = 5;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_WT              = 6;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_WTM             = 7;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_TH              = 8;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_TH_M            = 9;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_TH_T            = 10;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_TH_T_M          = 11;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_TH_W            = 12;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_TH_W_M          = 13;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_TH_W_T          = 14;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_TH_W_T_M        = 15;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_F               = 16;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_FM              = 17;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_FT              = 18;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_FTM             = 19;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_FW              = 20;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_FWM             = 21;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_FWT             = 22;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_FWTM            = 23;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_F_TH            = 24;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_F_TH_M          = 25;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_F_TH_T          = 26;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_F_TH_T_M        = 27;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_F_TH_W          = 28;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_F_TH_W_M        = 29;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_F_TH_W_T        = 30;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_F_TH_W_T_M      = 31;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_S               = 32;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SM              = 33;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_ST              = 34;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_STM             = 35;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SW              = 36;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SWM             = 37;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SWT             = 38;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SWTM            = 39;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_S_TH            = 40;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_S_TH_M          = 41;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_S_TH_T          = 42;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_S_TH_T_M        = 43;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_S_TH_W          = 44;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_S_TH_W_M        = 45;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_S_TH_W_T        = 46;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_S_TH_W_T_M      = 47;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SF              = 48;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SFM             = 49;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SFT             = 50;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SFTM            = 51;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SFW             = 52;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SFWM            = 53;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SFWT            = 54;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SFWTM           = 55;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_S_F_TH          = 56;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_S_F_TH_M        = 57;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_S_F_TH_T        = 58;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_S_F_TH_T_M      = 59;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_S_F_TH_W        = 60;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_S_F_TH_W_M      = 61;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_S_F_TH_W_T      = 62;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_S_F_TH_W_T_M    = 63;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU              = 64;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_M            = 65;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_T            = 66;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_T_M          = 67;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_W            = 68;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_W_M          = 69;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_W_T          = 70;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_W_T_M        = 71;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_TH           = 72;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_TH_M         = 73;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_TH_T         = 74;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_TH_T_M       = 75;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_TH_W         = 76;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_TH_W_M       = 77;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_TH_W_T       = 78;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_TH_W_T_M     = 79;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_F            = 80;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_F_M          = 81;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_F_T          = 82;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_F_T_M        = 83;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_F_W          = 84;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_F_W_M        = 85;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_F_W_T        = 86;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_F_W_T_M      = 87;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_F_TH         = 88;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_F_TH_M       = 89;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_F_TH_T       = 90;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_F_TH_T_M     = 91;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_F_TH_W       = 92;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_F_TH_W_M     = 93;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_F_TH_W_T     = 94;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_F_TH_W_T_M   = 95;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S            = 96;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_M          = 97;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_T          = 98;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_T_M        = 99;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_W          = 100;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_W_M        = 101;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_W_T        = 102;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_W_T_M      = 103;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_TH         = 104;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_TH_M       = 105;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_TH_T       = 106;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_TH_T_M     = 107;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_TH_W       = 108;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_TH_W_M     = 109;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_TH_W_T     = 110;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_TH_W_T_M   = 111;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_F          = 112;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_F_M        = 113;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_F_T        = 114;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_F_T_M      = 115;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_F_W        = 116;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_F_W_M      = 117;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_F_W_T      = 118;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_F_W_T_M    = 119;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_F_TH       = 120;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_F_TH_M     = 121;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_F_TH_T     = 122;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_F_TH_T_M   = 123;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_F_TH_W     = 124;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_F_TH_W_M   = 125;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_F_TH_W_T   = 126;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SU_S_F_TH_W_T_M = 127;
    public static final int VALUE_CLIMATESCHD1_DAY_STS_SNA             = 255;

    public static final int VALUE_CLIMATESCHD1_DEPARTURE_HR_SNA = 31;

    public static final int VALUE_CLIMATESCHD1_DEPARTURE_HR_STS_SNA = 31;

    public static final int VALUE_CLIMATESCHD1_DEPARTURE_MIN_SNA = 15;

    public static final int VALUE_CLIMATESCHD1_DEPARTURE_MIN_STS_SNA = 15;

    public static final int VALUE_CLIMATESCHD2_DAY_NO_SELECTION    = 0;
    public static final int VALUE_CLIMATESCHD2_DAY_M               = 1;
    public static final int VALUE_CLIMATESCHD2_DAY_T               = 2;
    public static final int VALUE_CLIMATESCHD2_DAY_TM              = 3;
    public static final int VALUE_CLIMATESCHD2_DAY_W               = 4;
    public static final int VALUE_CLIMATESCHD2_DAY_WM              = 5;
    public static final int VALUE_CLIMATESCHD2_DAY_WT              = 6;
    public static final int VALUE_CLIMATESCHD2_DAY_WTM             = 7;
    public static final int VALUE_CLIMATESCHD2_DAY_TH              = 8;
    public static final int VALUE_CLIMATESCHD2_DAY_TH_M            = 9;
    public static final int VALUE_CLIMATESCHD2_DAY_TH_T            = 10;
    public static final int VALUE_CLIMATESCHD2_DAY_TH_T_M          = 11;
    public static final int VALUE_CLIMATESCHD2_DAY_TH_W            = 12;
    public static final int VALUE_CLIMATESCHD2_DAY_TH_W_M          = 13;
    public static final int VALUE_CLIMATESCHD2_DAY_TH_W_T          = 14;
    public static final int VALUE_CLIMATESCHD2_DAY_TH_W_T_M        = 15;
    public static final int VALUE_CLIMATESCHD2_DAY_F               = 16;
    public static final int VALUE_CLIMATESCHD2_DAY_FM              = 17;
    public static final int VALUE_CLIMATESCHD2_DAY_FT              = 18;
    public static final int VALUE_CLIMATESCHD2_DAY_FTM             = 19;
    public static final int VALUE_CLIMATESCHD2_DAY_FW              = 20;
    public static final int VALUE_CLIMATESCHD2_DAY_FWM             = 21;
    public static final int VALUE_CLIMATESCHD2_DAY_FWT             = 22;
    public static final int VALUE_CLIMATESCHD2_DAY_FWTM            = 23;
    public static final int VALUE_CLIMATESCHD2_DAY_F_TH            = 24;
    public static final int VALUE_CLIMATESCHD2_DAY_F_TH_M          = 25;
    public static final int VALUE_CLIMATESCHD2_DAY_F_TH_T          = 26;
    public static final int VALUE_CLIMATESCHD2_DAY_F_TH_T_M        = 27;
    public static final int VALUE_CLIMATESCHD2_DAY_F_TH_W          = 28;
    public static final int VALUE_CLIMATESCHD2_DAY_F_TH_W_M        = 29;
    public static final int VALUE_CLIMATESCHD2_DAY_F_TH_W_T        = 30;
    public static final int VALUE_CLIMATESCHD2_DAY_F_TH_W_T_M      = 31;
    public static final int VALUE_CLIMATESCHD2_DAY_S               = 32;
    public static final int VALUE_CLIMATESCHD2_DAY_SM              = 33;
    public static final int VALUE_CLIMATESCHD2_DAY_ST              = 34;
    public static final int VALUE_CLIMATESCHD2_DAY_STM             = 35;
    public static final int VALUE_CLIMATESCHD2_DAY_SW              = 36;
    public static final int VALUE_CLIMATESCHD2_DAY_SWM             = 37;
    public static final int VALUE_CLIMATESCHD2_DAY_SWT             = 38;
    public static final int VALUE_CLIMATESCHD2_DAY_SWTM            = 39;
    public static final int VALUE_CLIMATESCHD2_DAY_S_TH            = 40;
    public static final int VALUE_CLIMATESCHD2_DAY_S_TH_M          = 41;
    public static final int VALUE_CLIMATESCHD2_DAY_S_TH_T          = 42;
    public static final int VALUE_CLIMATESCHD2_DAY_S_TH_T_M        = 43;
    public static final int VALUE_CLIMATESCHD2_DAY_S_TH_W          = 44;
    public static final int VALUE_CLIMATESCHD2_DAY_S_TH_W_M        = 45;
    public static final int VALUE_CLIMATESCHD2_DAY_S_TH_W_T        = 46;
    public static final int VALUE_CLIMATESCHD2_DAY_S_TH_W_T_M      = 47;
    public static final int VALUE_CLIMATESCHD2_DAY_SF              = 48;
    public static final int VALUE_CLIMATESCHD2_DAY_SFM             = 49;
    public static final int VALUE_CLIMATESCHD2_DAY_SFT             = 50;
    public static final int VALUE_CLIMATESCHD2_DAY_SFTM            = 51;
    public static final int VALUE_CLIMATESCHD2_DAY_SFW             = 52;
    public static final int VALUE_CLIMATESCHD2_DAY_SFWM            = 53;
    public static final int VALUE_CLIMATESCHD2_DAY_SFWT            = 54;
    public static final int VALUE_CLIMATESCHD2_DAY_SFWTM           = 55;
    public static final int VALUE_CLIMATESCHD2_DAY_S_F_TH          = 56;
    public static final int VALUE_CLIMATESCHD2_DAY_S_F_TH_M        = 57;
    public static final int VALUE_CLIMATESCHD2_DAY_S_F_TH_T        = 58;
    public static final int VALUE_CLIMATESCHD2_DAY_S_F_TH_T_M      = 59;
    public static final int VALUE_CLIMATESCHD2_DAY_S_F_TH_W        = 60;
    public static final int VALUE_CLIMATESCHD2_DAY_S_F_TH_W_M      = 61;
    public static final int VALUE_CLIMATESCHD2_DAY_S_F_TH_W_T      = 62;
    public static final int VALUE_CLIMATESCHD2_DAY_S_F_TH_W_T_M    = 63;
    public static final int VALUE_CLIMATESCHD2_DAY_SU              = 64;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_M            = 65;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_T            = 66;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_T_M          = 67;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_W            = 68;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_W_M          = 69;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_W_T          = 70;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_W_T_M        = 71;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_TH           = 72;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_TH_M         = 73;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_TH_T         = 74;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_TH_T_M       = 75;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_TH_W         = 76;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_TH_W_M       = 77;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_TH_W_T       = 78;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_TH_W_T_M     = 79;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_F            = 80;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_F_M          = 81;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_F_T          = 82;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_F_T_M        = 83;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_F_W          = 84;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_F_W_M        = 85;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_F_W_T        = 86;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_F_W_T_M      = 87;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_F_TH         = 88;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_F_TH_M       = 89;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_F_TH_T       = 90;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_F_TH_T_M     = 91;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_F_TH_W       = 92;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_F_TH_W_M     = 93;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_F_TH_W_T     = 94;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_F_TH_W_T_M   = 95;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S            = 96;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_M          = 97;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_T          = 98;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_T_M        = 99;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_W          = 100;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_W_M        = 101;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_W_T        = 102;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_W_T_M      = 103;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_TH         = 104;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_TH_M       = 105;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_TH_T       = 106;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_TH_T_M     = 107;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_TH_W       = 108;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_TH_W_M     = 109;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_TH_W_T     = 110;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_TH_W_T_M   = 111;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_F          = 112;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_F_M        = 113;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_F_T        = 114;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_F_T_M      = 115;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_F_W        = 116;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_F_W_M      = 117;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_F_W_T      = 118;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_F_W_T_M    = 119;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_F_TH       = 120;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_F_TH_M     = 121;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_F_TH_T     = 122;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_F_TH_T_M   = 123;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_F_TH_W     = 124;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_F_TH_W_M   = 125;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_F_TH_W_T   = 126;
    public static final int VALUE_CLIMATESCHD2_DAY_SU_S_F_TH_W_T_M = 127;
    public static final int VALUE_CLIMATESCHD2_DAY_SNA             = 255;

    public static final int VALUE_CLIMATESCHD2_DAY_STS_NO_SELECTION    = 0;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_M               = 1;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_T               = 2;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_TM              = 3;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_W               = 4;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_WM              = 5;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_WT              = 6;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_WTM             = 7;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_TH              = 8;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_TH_M            = 9;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_TH_T            = 10;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_TH_T_M          = 11;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_TH_W            = 12;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_TH_W_M          = 13;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_TH_W_T          = 14;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_TH_W_T_M        = 15;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_F               = 16;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_FM              = 17;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_FT              = 18;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_FTM             = 19;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_FW              = 20;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_FWM             = 21;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_FWT             = 22;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_FWTM            = 23;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_F_TH            = 24;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_F_TH_M          = 25;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_F_TH_T          = 26;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_F_TH_T_M        = 27;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_F_TH_W          = 28;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_F_TH_W_M        = 29;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_F_TH_W_T        = 30;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_F_TH_W_T_M      = 31;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_S               = 32;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SM              = 33;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_ST              = 34;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_STM             = 35;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SW              = 36;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SWM             = 37;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SWT             = 38;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SWTM            = 39;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_S_TH            = 40;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_S_TH_M          = 41;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_S_TH_T          = 42;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_S_TH_T_M        = 43;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_S_TH_W          = 44;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_S_TH_W_M        = 45;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_S_TH_W_T        = 46;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_S_TH_W_T_M      = 47;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SF              = 48;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SFM             = 49;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SFT             = 50;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SFTM            = 51;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SFW             = 52;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SFWM            = 53;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SFWT            = 54;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SFWTM           = 55;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_S_F_TH          = 56;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_S_F_TH_M        = 57;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_S_F_TH_T        = 58;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_S_F_TH_T_M      = 59;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_S_F_TH_W        = 60;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_S_F_TH_W_M      = 61;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_S_F_TH_W_T      = 62;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_S_F_TH_W_T_M    = 63;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU              = 64;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_M            = 65;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_T            = 66;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_T_M          = 67;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_W            = 68;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_W_M          = 69;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_W_T          = 70;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_W_T_M        = 71;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_TH           = 72;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_TH_M         = 73;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_TH_T         = 74;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_TH_T_M       = 75;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_TH_W         = 76;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_TH_W_M       = 77;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_TH_W_T       = 78;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_TH_W_T_M     = 79;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_F            = 80;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_F_M          = 81;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_F_T          = 82;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_F_T_M        = 83;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_F_W          = 84;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_F_W_M        = 85;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_F_W_T        = 86;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_F_W_T_M      = 87;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_F_TH         = 88;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_F_TH_M       = 89;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_F_TH_T       = 90;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_F_TH_T_M     = 91;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_F_TH_W       = 92;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_F_TH_W_M     = 93;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_F_TH_W_T     = 94;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_F_TH_W_T_M   = 95;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S            = 96;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_M          = 97;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_T          = 98;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_T_M        = 99;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_W          = 100;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_W_M        = 101;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_W_T        = 102;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_W_T_M      = 103;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_TH         = 104;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_TH_M       = 105;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_TH_T       = 106;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_TH_T_M     = 107;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_TH_W       = 108;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_TH_W_M     = 109;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_TH_W_T     = 110;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_TH_W_T_M   = 111;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_F          = 112;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_F_M        = 113;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_F_T        = 114;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_F_T_M      = 115;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_F_W        = 116;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_F_W_M      = 117;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_F_W_T      = 118;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_F_W_T_M    = 119;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_F_TH       = 120;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_F_TH_M     = 121;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_F_TH_T     = 122;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_F_TH_T_M   = 123;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_F_TH_W     = 124;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_F_TH_W_M   = 125;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_F_TH_W_T   = 126;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SU_S_F_TH_W_T_M = 127;
    public static final int VALUE_CLIMATESCHD2_DAY_STS_SNA             = 255;

    public static final int VALUE_CLIMATESCHD2_DEPARTURE_HR_SNA = 31;

    public static final int VALUE_CLIMATESCHD2_DEPARTURE_HR_STS_SNA = 31;

    public static final int VALUE_CLIMATESCHD2_DEPARTURE_MIN_SNA = 15;

    public static final int VALUE_CLIMATESCHD2_DEPARTURE_MIN_STS_SNA = 15;

    public static final int VALUE_ENABLE_CLIMATESCHD1_DISABLE_SCHEDULE1 = 0;
    public static final int VALUE_ENABLE_CLIMATESCHD1_ENABLE_SCHEDULE1  = 1;

    public static final int VALUE_ENABLE_CLIMATESCHD1_STS_DISABLE = 0;
    public static final int VALUE_ENABLE_CLIMATESCHD1_STS_ENABLE  = 1;

    public static final int VALUE_ENABLE_CLIMATESCHD2_DISABLE_SCHEDULE2 = 0;
    public static final int VALUE_ENABLE_CLIMATESCHD2_ENABLE_SCHEDULE2  = 1;

    public static final int VALUE_ENABLE_CLIMATESCHD2_STS_DISABLE = 0;
    public static final int VALUE_ENABLE_CLIMATESCHD2_STS_ENABLE  = 1;

    public static final int VALUE_FT_DRV_ATC_TEMP_MAS_SNA = 2147483647;

    public static final int VALUE_FT_PSG_ATC_TEMP_MAS_SNA = 2147483647;

    public static final int VALUE_HVAC_ECO_MODE_SEL_OFF       = 0;
    public static final int VALUE_HVAC_ECO_MODE_SEL_ON        = 1;
    public static final int VALUE_HVAC_ECO_MODE_SEL_RESERVED1 = 2;
    public static final int VALUE_HVAC_ECO_MODE_SEL_RESERVED2 = 3;

    public static final int VALUE_HVAC_ECO_MODE_SEL_REQ_OFF       = 0;
    public static final int VALUE_HVAC_ECO_MODE_SEL_REQ_ON        = 1;
    public static final int VALUE_HVAC_ECO_MODE_SEL_REQ_RESERVED1 = 2;
    public static final int VALUE_HVAC_ECO_MODE_SEL_REQ_RESERVED2 = 3;

    public static final int VALUE_KEEP_HOT_COLD_NOT_PRESSED = 0;
    public static final int VALUE_KEEP_HOT_COLD_PRESSED     = 1;

    public static final int VALUE_KEEPHOTCOLD_REQ_OFF = 0;
    public static final int VALUE_KEEPHOTCOLD_REQ_ON  = 1;

    public static final int VALUE_KEEPHOTCOLD_STS_NOT_ACTIVE = 0;
    public static final int VALUE_KEEPHOTCOLD_STS_ACTIVE     = 1;
    public static final int VALUE_KEEPHOTCOLD_STS_RESPONSE1  = 2;
    public static final int VALUE_KEEPHOTCOLD_STS_RESPONSE2  = 3;

    public static final int VALUE_KEEPHOTCOLD_VDCM_NOT_ACTIVE = 0;
    public static final int VALUE_KEEPHOTCOLD_VDCM_ACTIVE     = 1;
    public static final int VALUE_KEEPHOTCOLD_VDCM_RESPONSE1  = 2;
    public static final int VALUE_KEEPHOTCOLD_VDCM_RESPONSE2  = 3;

    public static final int VALUE_SUBMIT_CLIMATESCHD1_NO_CHANGE           = 0;
    public static final int VALUE_SUBMIT_CLIMATESCHD1_CHANGE_IN_SCHEDULE1 = 1;

    public static final int VALUE_SUBMIT_CLIMATESCHD2_NO_CHANGE           = 0;
    public static final int VALUE_SUBMIT_CLIMATESCHD2_CHANGE_IN_SCHEDULE2 = 1;

    /**
     * Request the AllowClimateSchd1 of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetAllowClimateSchd1Failed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_WRITE_HIGH
     */
    void setAllowClimateSchd1(int value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported;

    /**
     * Gets the AllowClimateSchd1_Sts from the vehicle.
     * @base ATLH
     * @return VALUE_ALLOWCLIMATESCHD1_STS
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    int getAllowClimateSchd1_Sts() throws PropertyNotSupported;

    /**
     * Registers listening to changes to AllowClimateSchd1_Sts.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean registerAllowClimateSchd1_StsChange(FcaIVehicleComfortManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to AllowClimateSchd1_Sts.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean unregisterAllowClimateSchd1_StsChange(FcaIVehicleComfortManagerCallback callback);

    /**
     * Request the AllowClimateSchd2 of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetAllowClimateSchd2Failed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_WRITE_HIGH
     */
    void setAllowClimateSchd2(int value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported;

    /**
     * Gets the AllowClimateSchd2_Sts from the vehicle.
     * @base ATLH
     * @return VALUE_ALLOWCLIMATESCHD2_STS
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    int getAllowClimateSchd2_Sts() throws PropertyNotSupported;

    /**
     * Registers listening to changes to AllowClimateSchd2_Sts.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean registerAllowClimateSchd2_StsChange(FcaIVehicleComfortManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to AllowClimateSchd2_Sts.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean unregisterAllowClimateSchd2_StsChange(FcaIVehicleComfortManagerCallback callback);

    /**
     * Gets the AMB_TEMP_AVG from the vehicle.
     * @base PN
     * @return C
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    float getAMB_TEMP_AVG() throws PropertyNotSupported;

    /**
     * Registers listening to changes to AMB_TEMP_AVG.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean registerAMB_TEMP_AVGChange(FcaIVehicleComfortManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to AMB_TEMP_AVG.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean unregisterAMB_TEMP_AVGChange(FcaIVehicleComfortManagerCallback callback);

    /**
     * Gets the AMB_TEMP_AVG_F from the vehicle.
     * @base PN
     * @return ?øF
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    int getAMB_TEMP_AVG_F() throws PropertyNotSupported;

    /**
     * Registers listening to changes to AMB_TEMP_AVG_F.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean registerAMB_TEMP_AVG_FChange(FcaIVehicleComfortManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to AMB_TEMP_AVG_F.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean unregisterAMB_TEMP_AVG_FChange(FcaIVehicleComfortManagerCallback callback);

    /**
     * Gets the AverageTempC from the vehicle.
     * @base PN
     * @return ?øC
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    float getAverageTempC() throws PropertyNotSupported;

    /**
     * Registers listening to changes to AverageTempC.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean registerAverageTempCChange(FcaIVehicleComfortManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to AverageTempC.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean unregisterAverageTempCChange(FcaIVehicleComfortManagerCallback callback);

    /**
     * Gets the AverageTempF from the vehicle.
     * @base ATL
     * @return F
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    int getAverageTempF() throws PropertyNotSupported;

    /**
     * Registers listening to changes to AverageTempF.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean registerAverageTempFChange(FcaIVehicleComfortManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to AverageTempF.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean unregisterAverageTempFChange(FcaIVehicleComfortManagerCallback callback);

    /**
     * Request the Climate_Cabin_Temp1 of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetClimate_Cabin_Temp1Failed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_WRITE_HIGH
     */
    void setClimate_Cabin_Temp1(float value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported;

    /**
     * Gets the Climate_Cabin_Temp1_Sts from the vehicle.
     * @base ATLH
     * @return øC
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    float getClimate_Cabin_Temp1_Sts() throws PropertyNotSupported;

    /**
     * Registers listening to changes to Climate_Cabin_Temp1_Sts.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean registerClimate_Cabin_Temp1_StsChange(FcaIVehicleComfortManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to Climate_Cabin_Temp1_Sts.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean unregisterClimate_Cabin_Temp1_StsChange(FcaIVehicleComfortManagerCallback callback);

    /**
     * Request the Climate_Cabin_Temp2 of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetClimate_Cabin_Temp2Failed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_WRITE_HIGH
     */
    void setClimate_Cabin_Temp2(float value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported;

    /**
     * Gets the Climate_Cabin_Temp2_Sts from the vehicle.
     * @base ATLH
     * @return øC
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    float getClimate_Cabin_Temp2_Sts() throws PropertyNotSupported;

    /**
     * Registers listening to changes to Climate_Cabin_Temp2_Sts.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean registerClimate_Cabin_Temp2_StsChange(FcaIVehicleComfortManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to Climate_Cabin_Temp2_Sts.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean unregisterClimate_Cabin_Temp2_StsChange(FcaIVehicleComfortManagerCallback callback);

    /**
     * Request the ClimateSchd1_Day of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetClimateSchd1_DayFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_WRITE_HIGH
     */
    void setClimateSchd1_Day(int value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported;

    /**
     * Gets the ClimateSchd1_Day_Sts from the vehicle.
     * @base ATLH
     * @return VALUE_CLIMATESCHD1_DAY_STS
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    int getClimateSchd1_Day_Sts() throws PropertyNotSupported;

    /**
     * Registers listening to changes to ClimateSchd1_Day_Sts.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean registerClimateSchd1_Day_StsChange(FcaIVehicleComfortManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to ClimateSchd1_Day_Sts.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean unregisterClimateSchd1_Day_StsChange(FcaIVehicleComfortManagerCallback callback);

    /**
     * Request the ClimateSchd1_Departure_Hr of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetClimateSchd1_Departure_HrFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_WRITE_HIGH
     */
    void setClimateSchd1_Departure_Hr(int value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported;

    /**
     * Gets the ClimateSchd1_Departure_Hr_Sts from the vehicle.
     * @base ATLH
     * @return Hours
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    int getClimateSchd1_Departure_Hr_Sts() throws PropertyNotSupported;

    /**
     * Registers listening to changes to ClimateSchd1_Departure_Hr_Sts.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean registerClimateSchd1_Departure_Hr_StsChange(FcaIVehicleComfortManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to ClimateSchd1_Departure_Hr_Sts.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean unregisterClimateSchd1_Departure_Hr_StsChange(FcaIVehicleComfortManagerCallback callback);

    /**
     * Request the ClimateSchd1_Departure_Min of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetClimateSchd1_Departure_MinFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_WRITE_HIGH
     */
    void setClimateSchd1_Departure_Min(int value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported;

    /**
     * Gets the ClimateSchd1_Departure_Min_Sts from the vehicle.
     * @base ATLH
     * @return min
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    int getClimateSchd1_Departure_Min_Sts() throws PropertyNotSupported;

    /**
     * Registers listening to changes to ClimateSchd1_Departure_Min_Sts.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean registerClimateSchd1_Departure_Min_StsChange(FcaIVehicleComfortManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to ClimateSchd1_Departure_Min_Sts.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean unregisterClimateSchd1_Departure_Min_StsChange(FcaIVehicleComfortManagerCallback callback);

    /**
     * Request the ClimateSchd2_Day of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetClimateSchd2_DayFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_WRITE_HIGH
     */
    void setClimateSchd2_Day(int value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported;

    /**
     * Gets the ClimateSchd2_Day_Sts from the vehicle.
     * @base ATLH
     * @return VALUE_CLIMATESCHD2_DAY_STS
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    int getClimateSchd2_Day_Sts() throws PropertyNotSupported;

    /**
     * Registers listening to changes to ClimateSchd2_Day_Sts.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean registerClimateSchd2_Day_StsChange(FcaIVehicleComfortManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to ClimateSchd2_Day_Sts.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean unregisterClimateSchd2_Day_StsChange(FcaIVehicleComfortManagerCallback callback);

    /**
     * Request the ClimateSchd2_Departure_Hr of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetClimateSchd2_Departure_HrFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_WRITE_HIGH
     */
    void setClimateSchd2_Departure_Hr(int value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported;

    /**
     * Gets the ClimateSchd2_Departure_Hr_Sts from the vehicle.
     * @base ATLH
     * @return Hours
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    int getClimateSchd2_Departure_Hr_Sts() throws PropertyNotSupported;

    /**
     * Registers listening to changes to ClimateSchd2_Departure_Hr_Sts.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean registerClimateSchd2_Departure_Hr_StsChange(FcaIVehicleComfortManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to ClimateSchd2_Departure_Hr_Sts.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean unregisterClimateSchd2_Departure_Hr_StsChange(FcaIVehicleComfortManagerCallback callback);

    /**
     * Request the ClimateSchd2_Departure_Min of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetClimateSchd2_Departure_MinFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_WRITE_HIGH
     */
    void setClimateSchd2_Departure_Min(int value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported;

    /**
     * Gets the ClimateSchd2_Departure_Min_Sts from the vehicle.
     * @base ATLH
     * @return min
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    int getClimateSchd2_Departure_Min_Sts() throws PropertyNotSupported;

    /**
     * Registers listening to changes to ClimateSchd2_Departure_Min_Sts.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean registerClimateSchd2_Departure_Min_StsChange(FcaIVehicleComfortManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to ClimateSchd2_Departure_Min_Sts.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean unregisterClimateSchd2_Departure_Min_StsChange(FcaIVehicleComfortManagerCallback callback);

    /**
     * Request the Enable_ClimateSchd1 of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetEnable_ClimateSchd1Failed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_WRITE_HIGH
     */
    void setEnable_ClimateSchd1(int value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported;

    /**
     * Gets the Enable_ClimateSchd1_Sts from the vehicle.
     * @base ATLH
     * @return VALUE_ENABLE_CLIMATESCHD1_STS
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    int getEnable_ClimateSchd1_Sts() throws PropertyNotSupported;

    /**
     * Registers listening to changes to Enable_ClimateSchd1_Sts.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean registerEnable_ClimateSchd1_StsChange(FcaIVehicleComfortManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to Enable_ClimateSchd1_Sts.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean unregisterEnable_ClimateSchd1_StsChange(FcaIVehicleComfortManagerCallback callback);

    /**
     * Request the Enable_ClimateSchd2 of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetEnable_ClimateSchd2Failed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_WRITE_HIGH
     */
    void setEnable_ClimateSchd2(int value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported;

    /**
     * Gets the Enable_ClimateSchd2_Sts from the vehicle.
     * @base ATLH
     * @return VALUE_ENABLE_CLIMATESCHD2_STS
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    int getEnable_ClimateSchd2_Sts() throws PropertyNotSupported;

    /**
     * Registers listening to changes to Enable_ClimateSchd2_Sts.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean registerEnable_ClimateSchd2_StsChange(FcaIVehicleComfortManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to Enable_ClimateSchd2_Sts.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean unregisterEnable_ClimateSchd2_StsChange(FcaIVehicleComfortManagerCallback callback);

    /**
     * Gets the FT_DRV_ATC_TEMP_MAS from the vehicle.
     * @base PN2
     * @return degrees
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    int getFT_DRV_ATC_TEMP_MAS() throws PropertyNotSupported;

    /**
     * Registers listening to changes to FT_DRV_ATC_TEMP_MAS.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean registerFT_DRV_ATC_TEMP_MASChange(FcaIVehicleComfortManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to FT_DRV_ATC_TEMP_MAS.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean unregisterFT_DRV_ATC_TEMP_MASChange(FcaIVehicleComfortManagerCallback callback);

    /**
     * Gets the FT_PSG_ATC_TEMP_MAS from the vehicle.
     * @base PN2
     * @return degrees
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    int getFT_PSG_ATC_TEMP_MAS() throws PropertyNotSupported;

    /**
     * Registers listening to changes to FT_PSG_ATC_TEMP_MAS.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean registerFT_PSG_ATC_TEMP_MASChange(FcaIVehicleComfortManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to FT_PSG_ATC_TEMP_MAS.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean unregisterFT_PSG_ATC_TEMP_MASChange(FcaIVehicleComfortManagerCallback callback);

    /**
     * Gets the HVAC_ECO_Mode_Sel from the vehicle.
     * @base ATLH
     * @return VALUE_HVAC_ECO_MODE_SEL
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    int getHVAC_ECO_Mode_Sel() throws PropertyNotSupported;

    /**
     * Registers listening to changes to HVAC_ECO_Mode_Sel.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean registerHVAC_ECO_Mode_SelChange(FcaIVehicleComfortManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to HVAC_ECO_Mode_Sel.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean unregisterHVAC_ECO_Mode_SelChange(FcaIVehicleComfortManagerCallback callback);

    /**
     * Request the HVAC_ECO_Mode_Sel_Req of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetHVAC_ECO_Mode_Sel_ReqFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_WRITE_HIGH
     */
    void setHVAC_ECO_Mode_Sel_Req(int value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported;

    /**
     * Request the KeepHotCold of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetKeepHotColdFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_WRITE_HIGH
     */
    void setKeepHotCold(int value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported;

    /**
     * Request the KeepHotCold_Req of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetKeepHotCold_ReqFailed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_WRITE_HIGH
     */
    void setKeepHotCold_Req(int value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported;

    /**
     * Gets the KeepHotCold_Sts from the vehicle.
     * @base ATLH
     * @return VALUE_KEEPHOTCOLD_STS
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    int getKeepHotCold_Sts() throws PropertyNotSupported;

    /**
     * Registers listening to changes to KeepHotCold_Sts.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean registerKeepHotCold_StsChange(FcaIVehicleComfortManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to KeepHotCold_Sts.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean unregisterKeepHotCold_StsChange(FcaIVehicleComfortManagerCallback callback);

    /**
     * Gets the KeepHotCold_VDCM from the vehicle.
     * @base ATLH
     * @return VALUE_KEEPHOTCOLD_VDCM
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    int getKeepHotCold_VDCM() throws PropertyNotSupported;

    /**
     * Registers listening to changes to KeepHotCold_VDCM.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean registerKeepHotCold_VDCMChange(FcaIVehicleComfortManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to KeepHotCold_VDCM.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean unregisterKeepHotCold_VDCMChange(FcaIVehicleComfortManagerCallback callback);

    /**
     * Gets the Next_SchCabin_Temp from the vehicle.
     * @base ATLH
     * @return C
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    float getNext_SchCabin_Temp() throws PropertyNotSupported;

    /**
     * Registers listening to changes to Next_SchCabin_Temp.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean registerNext_SchCabin_TempChange(FcaIVehicleComfortManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to Next_SchCabin_Temp.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean unregisterNext_SchCabin_TempChange(FcaIVehicleComfortManagerCallback callback);

    /**
     * Request the Submit_ClimateSchd1 of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetSubmit_ClimateSchd1Failed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_WRITE_HIGH
     */
    void setSubmit_ClimateSchd1(int value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported;

    /**
     * Request the Submit_ClimateSchd2 of the vehicle can be changed.
     * @param value
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @triggers onSetSubmit_ClimateSchd2Failed() on error
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_WRITE_HIGH
     */
    void setSubmit_ClimateSchd2(int value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported;

    /**
     * Gets the VEH_INT_TEMP from the vehicle.
     * @base ATLH
     * @return C
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    int getVEH_INT_TEMP() throws PropertyNotSupported;

    /**
     * Registers listening to changes to VEH_INT_TEMP.
     * @param callback
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean registerVEH_INT_TEMPChange(FcaIVehicleComfortManagerCallback callback) throws
            PropertyNotSupported;

    /**
     * Unregisters listening to changes to VEH_INT_TEMP.
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VEHCOMFORT_READ_HIGH
     */
    boolean unregisterVEH_INT_TEMPChange(FcaIVehicleComfortManagerCallback callback);

    /**
     * Callback interface to register IVehicleComfortManager against.
     */
    public interface FcaIVehicleComfortManagerCallback {
        default void onSetAllowClimateSchd1Failed() { }
        default void onAllowClimateSchd1_StsChange(int value) { }
        default void onSetAllowClimateSchd2Failed() { }
        default void onAllowClimateSchd2_StsChange(int value) { }
        default void onAMB_TEMP_AVGChange(float value) { }
        default void onAMB_TEMP_AVG_FChange(int value) { }
        default void onAverageTempCChange(float value) { }
        default void onAverageTempFChange(int value) { }
        default void onSetClimate_Cabin_Temp1Failed() { }
        default void onClimate_Cabin_Temp1_StsChange(float value) { }
        default void onSetClimate_Cabin_Temp2Failed() { }
        default void onClimate_Cabin_Temp2_StsChange(float value) { }
        default void onSetClimateSchd1_DayFailed() { }
        default void onClimateSchd1_Day_StsChange(int value) { }
        default void onSetClimateSchd1_Departure_HrFailed() { }
        default void onClimateSchd1_Departure_Hr_StsChange(int value) { }
        default void onSetClimateSchd1_Departure_MinFailed() { }
        default void onClimateSchd1_Departure_Min_StsChange(int value) { }
        default void onSetClimateSchd2_DayFailed() { }
        default void onClimateSchd2_Day_StsChange(int value) { }
        default void onSetClimateSchd2_Departure_HrFailed() { }
        default void onClimateSchd2_Departure_Hr_StsChange(int value) { }
        default void onSetClimateSchd2_Departure_MinFailed() { }
        default void onClimateSchd2_Departure_Min_StsChange(int value) { }
        default void onSetEnable_ClimateSchd1Failed() { }
        default void onEnable_ClimateSchd1_StsChange(int value) { }
        default void onSetEnable_ClimateSchd2Failed() { }
        default void onEnable_ClimateSchd2_StsChange(int value) { }
        default void onFT_DRV_ATC_TEMP_MASChange(int value) { }
        default void onFT_PSG_ATC_TEMP_MASChange(int value) { }
        default void onHVAC_ECO_Mode_SelChange(int value) { }
        default void onSetHVAC_ECO_Mode_Sel_ReqFailed() { }
        default void onSetKeepHotColdFailed() { }
        default void onSetKeepHotCold_ReqFailed() { }
        default void onKeepHotCold_StsChange(int value) { }
        default void onKeepHotCold_VDCMChange(int value) { }
        default void onNext_SchCabin_TempChange(float value) { }
        default void onSetSubmit_ClimateSchd1Failed() { }
        default void onSetSubmit_ClimateSchd2Failed() { }
        default void onVEH_INT_TEMPChange(int value) { }
    }
}
