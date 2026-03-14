/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
/**
 * Copyright (C) 2015 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import android.annotation.IntDef;
import android.annotation.IntRange;

/**
 * Radioの共通定義を管理するクラス<BR>
 * Class to manage common definition for Radio
 * <p>
 * Radioの各規格書に定義されていないが、Radio機能共通で扱う値を管理するクラス<BR>
 * Not defined in the Radio broadcasting standard but class to manage value handled in common among Radio function.
 */
public final class RadioCommon {

    /**
     * Constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioCommon-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioCommon-RadioCommon-V01#
     */
    private RadioCommon() {
    }

    /**
     * メソッドの戻りステータス：正常操作<BR>
     * Method return status: successful operation
     */
    public static final int STATUS_OK = 0;
    /**
     * メソッドの戻りステータス：不特定エラー<BR>
     * Method return status: unspecified error
     */
    public static final int STATUS_ERROR = Integer.MIN_VALUE;
    /**
     * メソッドの戻りステータス：アクセス拒否<BR>
     * Method return status: permission denied
     */
    public static final int STATUS_PERMISSION_DENIED = -1;
    /**
     * メソッドの戻りステータス：初期化失敗<BR>
     * Method return status: initialization failure
     */
    public static final int STATUS_NO_INIT = -19;
    /**
     * メソッドの戻りステータス：引数が無効<BR>
     * Method return status: invalid argument provided
     */
    public static final int STATUS_BAD_VALUE = -22;
    /**
     * メソッドの戻りステータス：サービスが未到達<BR>
     * Method return status: cannot reach service
     */
    public static final int STATUS_DEAD_OBJECT = -32;
    /**
     * メソッドの戻りステータス：無効または順序外操作<BR>
     * Method return status: invalid or out of sequence operation
     */
    public static final int STATUS_INVALID_OPERATION = -38;
    /**
     * メソッドの戻りステータス：動作完了前のタイムアウト<BR>
     * Method return status: time out before operation completion
     */
    public static final int STATUS_TIMED_OUT = -110;
    /**
     * 非サポート<BR>Unsupported
     */
    public static final int STATUS_UNSUPPORTED = -1000;
    @IntDef(prefix = { "STATUS_" }, value = {
        STATUS_OK,
        STATUS_ERROR,
        STATUS_PERMISSION_DENIED,
        STATUS_NO_INIT,
        STATUS_BAD_VALUE,
        STATUS_DEAD_OBJECT,
        STATUS_INVALID_OPERATION,
        STATUS_TIMED_OUT,
        STATUS_UNSUPPORTED,
    })
    public @interface Status {}

    /**
     * 仕向け:Africa, Europe.<BR>
     * Africa, Europe.
     */
    public static final int REGION_ITU_1  = 0;
    /**
     * 仕向け:Americas.<BR>
     * Americas.
     */
    public static final int REGION_ITU_2  = 1;
    /** 仕向け:Russia.<BR>
     * Russia.
     */
    public static final int REGION_OIRT   = 2;
    /** 仕向け:Japan.<BR>
     * Japan.
     */
    public static final int REGION_JAPAN  = 3;
    /** 仕向け:Korea.<BR>
     * Korea.
     */
    public static final int REGION_KOREA  = 4;

    /** MainTuner  */
    public static final int TUNER_TYPE_MAIN         = 0;
    /** SubTuner  */
    public static final int TUNER_TYPE_SUB          = 1;
    /** PhaseDiverTuner  */
    public static final int TUNER_TYPE_PHASEDIVER   = 2;
    @IntDef(prefix = { "TUNER_TYPE_" }, value = {
        TUNER_TYPE_MAIN,
        TUNER_TYPE_SUB,
        TUNER_TYPE_PHASEDIVER,
    })
    public @interface TunerType {}
    private static final int TUNER_TYPE_MIN = TUNER_TYPE_MAIN;
    private static final int TUNER_TYPE_MAX = TUNER_TYPE_PHASEDIVER;

    /** MainAntenna  */
    public static final int ANTENNA_TYPE_MAIN       = 0;
    /** SubAntenna  */
    public static final int ANTENNA_TYPE_SUB        = 1;
    /** PhaseDiverTuner  */
    public static final int ANTENNA_TYPE_PHASEDIVER = 2;
    @IntDef(prefix = { "ANTENNA_TYPE_" }, value = {
        ANTENNA_TYPE_MAIN,
        ANTENNA_TYPE_SUB,
        ANTENNA_TYPE_PHASEDIVER,
    })
    public @interface AntennaType {}
    /** Antenna Min */
    private static final int ANTENNA_TYPE_MIN    = ANTENNA_TYPE_MAIN;
    /** Antenna Max */
    private static final int ANTENNA_TYPE_MAX    = ANTENNA_TYPE_PHASEDIVER;

    /** Antenna Status Normal  */
    public static final int ANTENNA_STATUS_NOMAL    = 0;
    /** Antenna Status Open  */
    public static final int ANTENNA_STATUS_OPEN     = 1;
    /** Antenna Status Short Ground  */
    public static final int ANTENNA_STATUS_SHORT_GROUND    = 2;
    /** Antenna Status Short Battery */
    public static final int ANTENNA_STATUS_SHORT_BATTERY    = 3;
    @IntDef(prefix = { "ANTENNA_STATUS_" }, value = {
        ANTENNA_STATUS_NOMAL,
        ANTENNA_STATUS_OPEN,
        ANTENNA_STATUS_SHORT_GROUND,
        ANTENNA_STATUS_SHORT_BATTERY,
    })
    public @interface AntennaStatus {}
    /** Antenna Status Min */
    private static final int ANTENNA_STATUS_MIN    = ANTENNA_STATUS_NOMAL;
    /** Antenna Status Max */
    private static final int ANTENNA_STATUS_MAX    = ANTENNA_STATUS_SHORT_BATTERY;

    /**
     * 方向：昇順 (Step選局、Seekで使用する)<BR>
     * Ascending order (used for Step tuning and Seek)<BR>
     * direction UP
     */
    public static final int DIRECTION_UP      = 0;
    /**
     * 降順 (Step選局、Seek選局で使用する)<BR>
     * descending order(used for Step tuning, Seek tuning)<BR>
     * direction UP
     */
    public static final int DIRECTION_DOWN    = 1;
    @IntDef(prefix = { "DIRECTION_" }, value = {
        DIRECTION_UP,
        DIRECTION_DOWN,
    })
    @IntRange(from = DIRECTION_UP, to = DIRECTION_DOWN)
    public @interface Direction {}
    /** direction MIN */
    private static final int DIRECTION_MIN    = DIRECTION_UP;
    /** direction MAX */
    private static final int DIRECTION_MAX    = DIRECTION_DOWN;

    /** Foreground Tuner */
    public static final int TUNER_SCAN_TYPE_FORETUNER    = 1;
    /** Background Tuner */
    public static final int TUNER_SCAN_TYPE_BCAKTUNER    = 2;
    @IntDef(prefix = { "TUNER_SCAN_TYPE_" }, value = {
        TUNER_SCAN_TYPE_FORETUNER,
        TUNER_SCAN_TYPE_BCAKTUNER,
    })
    @IntRange(from = TUNER_SCAN_TYPE_FORETUNER, to = TUNER_SCAN_TYPE_BCAKTUNER)
    public @interface TunerScanType {}
    /** Foreground Tuner Min*/
    private static final int TUNER_SCAN_TYPE_FORETUNER_MIN    = TUNER_SCAN_TYPE_FORETUNER;
    /** Background Tuner Max*/
    private static final int TUNER_SCAN_TYPE_FORETUNER_MAX    = TUNER_SCAN_TYPE_BCAKTUNER;

    /** Audio Mute Off */
    public static final int MUTE_TYPE_AUDIOMUTE_OFF    = 1;
    /** Audio Mute On */
    public static final int MUTE_TYPE_AUDIOMUTE_ON     = 2;
    @IntDef(prefix = { "MUTE_TYPE_" }, value = {
        MUTE_TYPE_AUDIOMUTE_OFF,
        MUTE_TYPE_AUDIOMUTE_ON,
    })
    @IntRange(from = MUTE_TYPE_AUDIOMUTE_OFF, to = MUTE_TYPE_AUDIOMUTE_ON)
    public @interface MuteType {}
    /** Audio Mute Min */
    private static final int MUTE_TYPE_AUDIOMUTE_MIN    = MUTE_TYPE_AUDIOMUTE_OFF;
    /** Audio Mute Max */
    private static final int MUTE_TYPE_AUDIOMUTE_MAX    = MUTE_TYPE_AUDIOMUTE_ON;

    /** Sort Order Ascending */
    public static final int SORT_ORDER_ASCENDING   = 0;
    /** Sort Order Descending */
    public static final int SORT_ORDER_DESCENDING  = 1;
    @IntDef(prefix = { "SORT_ORDER_" }, value = {
        SORT_ORDER_ASCENDING,
        SORT_ORDER_DESCENDING,
    })
    @IntRange(from = SORT_ORDER_ASCENDING, to = SORT_ORDER_DESCENDING)
    public @interface SortOrder {}
    /**  Sort Order Min */
    private static final int SORT_ORDER_MIN    = SORT_ORDER_ASCENDING;
    /** Sort Order Max */
    private static final int SORT_ORDER_MAX    = SORT_ORDER_DESCENDING;

    /** Sort Mode Frequency */
    public static final int SORT_MODE_FREQUENCY                     = 0;
    /** Sort Mode ServiceName */
    public static final int SORT_MODE_SERVICENAME                   = 1;
    /** Sort Mode ServiceId */
    public static final int SORT_MODE_SERVICEID                     = 2;
    /** Sort Mode PTYCode */
    public static final int SORT_MODE_PTYCODE                       = 3;
    /** Sort Mode Signal Strength */
    public static final int SORT_MODE_SIGNALSTRENGTH                = 4;
    /** Sort Mode Frequency or Signal Strength */
    public static final int SORT_MODE_FREQUENCYORSIGNALSTRENGTH     = 5;
    @IntDef(prefix = { "SORT_MODE_" }, value = {
        SORT_MODE_FREQUENCY,
        SORT_MODE_SERVICENAME,
        SORT_MODE_SERVICEID,
        SORT_MODE_PTYCODE,
        SORT_MODE_SIGNALSTRENGTH,
        SORT_MODE_FREQUENCYORSIGNALSTRENGTH,
    })
    @IntRange(from = SORT_MODE_FREQUENCY, to = SORT_MODE_FREQUENCYORSIGNALSTRENGTH)
    public @interface SortMode {}
    /** Sort Mode Min */
    private static final int SORT_MODE_MIN    = SORT_MODE_FREQUENCY;
    /** Sort Mode Max */
    private static final int SORT_MODE_MAX    = SORT_MODE_FREQUENCYORSIGNALSTRENGTH;

    /** PhaseDiversity Off */
    public static final int PHASEDIVERSITY_TYPE_OFF            = 0;
    /** PhaseDiversity On */
    public static final int PHASEDIVERSITY_TYPE_ON             = 1;
    /** PhaseDiversity Auto */
    public static final int PHASEDIVERSITY_TYPE_AUTO           = 2;
    @IntDef(prefix = { "PHASEDIVERSITY_TYPE_" }, value = {
        PHASEDIVERSITY_TYPE_AUTO,
        PHASEDIVERSITY_TYPE_ON,
        PHASEDIVERSITY_TYPE_OFF,
    })
    @IntRange(from = PHASEDIVERSITY_TYPE_OFF, to = PHASEDIVERSITY_TYPE_AUTO)
    public @interface PhaseDiversityType {}
    /** PhaseDiversity Min */
    private static final int PHASEDIVERSITY_TYPE_MIN    = PHASEDIVERSITY_TYPE_OFF;
    /** PhaseDiversity Max */
    private static final int PHASEDIVERSITY_TYPE_MAX    = PHASEDIVERSITY_TYPE_AUTO;

    /** 未使用<BR>Not Used */
    public static final int TUNER_USESTATUS_TYPE_NONE        = 0;
    /** AM選局中<BR>AM Tuned */
    public static final int TUNER_USESTATUS_TYPE_AM          = 1;
    /** FM選局中(No PhaseDiversity)<BR>FM Tuned(No PhaseDiversity) */
    public static final int TUNER_USESTATUS_TYPE_FM_NOPD     = 2;
    /** FM選局中(PhaseDiversity)<BR>FM Tuned(PhaseDiversity) */
    public static final int TUNER_USESTATUS_TYPE_FM_PD       = 3;
    /** FM選局中(Back Search)<BR>FM Tuned(Back Search) */
    public static final int TUNER_USESTATUS_TYPE_FM_BGS      = 4;
    /** FM選局中(AFチェック中)<BR>FM Tuned(AF Check) */
    public static final int TUNER_USESTATUS_TYPE_FM_AF       = 5;
    /** FM選局中(Link候補局選局中)<BR>FM Tuned(Link Tuned) */
    public static final int TUNER_USESTATUS_TYPE_FM_LINK     = 6;
    /** DAB選局中<BR>DAB Tuned */
    public static final int TUNER_USESTATUS_TYPE_DAB         = 7;
    /** DAB選局中(Back Search)<BR>DAB Tuned(Back Search) */
    public static final int TUNER_USESTATUS_TYPE_DAB_BGS     = 8;
    /** DAB選局中(Link候補局選局中)<BR>DAB Tuned(Link Tuned) */
    public static final int TUNER_USESTATUS_TYPE_DAB_LINK    = 9;
    /** TunerUserStatus Min */
    private static final int TUNER_USESTATUS_TYPE_MIN    = TUNER_USESTATUS_TYPE_NONE;
    /** TunerUserStatus Max */
    private static final int TUNER_USESTATUS_TYPE_MAX    = TUNER_USESTATUS_TYPE_DAB_LINK;
    @IntDef(prefix = { "TUNER_USESTATUS_TYPE_" }, value = {
        TUNER_USESTATUS_TYPE_NONE,
        TUNER_USESTATUS_TYPE_AM,
        TUNER_USESTATUS_TYPE_FM_NOPD,
        TUNER_USESTATUS_TYPE_FM_PD,
        TUNER_USESTATUS_TYPE_FM_BGS,
        TUNER_USESTATUS_TYPE_FM_AF,
        TUNER_USESTATUS_TYPE_FM_LINK,
        TUNER_USESTATUS_TYPE_DAB,
        TUNER_USESTATUS_TYPE_DAB_BGS,
        TUNER_USESTATUS_TYPE_DAB_LINK,
    })
    @IntRange(from = TUNER_USESTATUS_TYPE_MIN, to = TUNER_USESTATUS_TYPE_MAX)
    public @interface TunerUseStatusType {}

    /**
     * Plus direction
     */
    public static final int OFFSET_DIRECTION_PLUS      = 0;
    /**
     * Minus direction
     */
    public static final int OFFSET_DIRECTION_MINUS     = 1;
    @IntDef(prefix = { "OFFSET_DIRECTION_" }, value = {
        OFFSET_DIRECTION_PLUS,
        OFFSET_DIRECTION_MINUS,
    })
    public @interface OffsetDirection {}

    /**
     * Statusパラメータチェック<BR>
     * parameter check
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioCommon-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioCommon-checkStatus-V01#
     * @param value [in] 値<BR> [in] value
     * @return {@code true}
     * {@code false}
     * @throws none
     */
    public static boolean checkStatus(@Status int value){
        switch (value) {
            case STATUS_OK:
            case STATUS_ERROR:
            case STATUS_PERMISSION_DENIED:
            case STATUS_NO_INIT:
            case STATUS_BAD_VALUE:
            case STATUS_DEAD_OBJECT:
            case STATUS_INVALID_OPERATION:
            case STATUS_TIMED_OUT:
            case STATUS_UNSUPPORTED:
                return true;
            default:
                return false;
        }
    }

    /**
     * TunerTypeパラメータチェック<BR>
     * parameter check
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioCommon-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioCommon-checkTunerType-V01#
     * @param value [in] 値<BR> [in] value
     * @return {@code true}
     * {@code false}
     * @throws none
     */
    public static boolean checkTunerType(@TunerType int value){
        if((TUNER_TYPE_MIN <=value) && (value <= TUNER_TYPE_MAX)) {
            return true;
        }
        return false;
    }

    /**
     * AntennaTypeパラメータチェック<BR>
     * parameter check
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioCommon-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioCommon-checkAntennaType-V01#
     * @param value [in] 値<BR> [in] value
     * @return {@code true}
     * {@code false}
     * @throws none
     */
    public static boolean checkAntennaType(@AntennaType int value){
        if((ANTENNA_TYPE_MIN <= value) && (value <= ANTENNA_TYPE_MAX)) {
            return true;
        }
        return false;
    }

    /**
     * AntennaStatusパラメータチェック<BR>
     * parameter check
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioCommon-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioCommon-checkAntennaStatus-V01#
     * @param value [in] 値<BR> [in] value
     * @return {@code true}
     * {@code false}
     * @throws none
     */
    public static boolean checkAntennaStatus(@AntennaStatus int value){
        if((ANTENNA_STATUS_MIN <= value) && (value <= ANTENNA_STATUS_MAX)) {
            return true;
        }
        return false;
    }

    /**
     * Directionパラメータチェック<BR>
     * parameter check
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioCommon-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioCommon-checkDirection-V01#
     * @param value [in] 値<BR> [in] value
     * @return {@code true}
     * {@code false}
     * @throws none
     */
    public static boolean checkDirection(@Direction int value){
        if((DIRECTION_MIN <= value) && (value <= DIRECTION_MAX)) {
            return true;
        }
        return false;
    }

    /**
     * TunerScanTypeパラメータチェック<BR>
     * parameter check
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioCommon-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioCommon-checkTunerScanType-V01#
     * @param value [in] 値<BR> [in] value
     * @return {@code true}
     * {@code false}
     * @throws none
     */
    public static boolean checkTunerScanType(@TunerScanType int value){
        if((TUNER_SCAN_TYPE_FORETUNER_MIN <= value) && (value <= TUNER_SCAN_TYPE_FORETUNER_MAX)) {
            return true;
        }
        return false;
    }

    /**
     * MuteTypeパラメータチェック<BR>
     * parameter check
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioCommon-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioCommon-checkMuteType-V01#
     * @param value [in] 値<BR> [in] value
     * @return {@code true}
     * {@code false}
     * @throws none
     */
    public static boolean checkMuteType(@MuteType int value){
        if((MUTE_TYPE_AUDIOMUTE_MIN <= value) && (value <= MUTE_TYPE_AUDIOMUTE_MAX)) {
            return true;
        }
        return false;
    }

    /**
     * SortOrderパラメータチェック<BR>
     * parameter check
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioCommon-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioCommon-checkSortOrder-V01#
     * @param value [in] 値<BR> [in] value
     * @return {@code true}
     * {@code false}
     * @throws none
     */
    public static boolean checkSortOrder(@SortOrder int value){
        if((SORT_ORDER_MIN <= value) && (value <= SORT_ORDER_MAX)) {
            return true;
        }
        return false;
    }

    /**
     * SortModeパラメータチェック<BR>
     * parameter check
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioCommon-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioCommon-checkSortMode-V01#
     * @param value [in] 値<BR> [in] value
     * @return {@code true}
     * {@code false}
     * @throws none
     */
    public static boolean checkSortMode(@SortMode int value){
        if((SORT_MODE_MIN <= value) && (value <= SORT_MODE_MAX)) {
            return true;
        }
        return false;
    }

    /**
     * PhaseDiversityTypeパラメータチェック<BR>
     * PhaseDiversityType parameter check
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioCommon-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioCommon-checkPhaseDiversityType-V01#
     * @param value [in] 値<BR> [in] value
     * @return {@code true}
     * {@code false}
     * @throws none
     */
    public static boolean checkPhaseDiversityType(@PhaseDiversityType int value){
        if((PHASEDIVERSITY_TYPE_MIN <= value) && (value <= PHASEDIVERSITY_TYPE_MAX)) {
        return true;
        }
        return false;
    }

    /**
     * TunerUseStatusTypeパラメータチェック<BR>
     * parameter check
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioCommon-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioCommon-checkTunerUseStatusType-V01#
     * @param value [in] 値<BR> [in] value
     * @return {@code true}
     * {@code false}
     * @throws none
     */
    public static boolean checkTunerUseStatusType(@TunerUseStatusType int value){
        if((TUNER_SCAN_TYPE_FORETUNER_MIN <= value) && (value <= TUNER_SCAN_TYPE_FORETUNER_MAX)) {
            return true;
        }
        return false;
    }
}
