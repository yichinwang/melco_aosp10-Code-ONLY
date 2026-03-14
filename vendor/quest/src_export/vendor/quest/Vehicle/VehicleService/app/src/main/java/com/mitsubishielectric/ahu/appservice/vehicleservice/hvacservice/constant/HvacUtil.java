/**
 * @file HvacUtil.java
 * @brief This class convert byte to int and vice versa as per property id.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Nagarjuna
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacCpuComServiceConstants.CpucomCelsiusValues;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacCpuComServiceConstants.CpucomFahrenheitValues;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacCpuComServiceConstants.CpucomManualValues;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants.TemperatureCelsiusRange;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants.TemperatureFahrenheitRange;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants.TemperatureManualRange;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class convert byte to int and vice versa as per property id.
 */
public class HvacUtil {

    /**
     * Constant for Message front blower select setting value is invalid
     */
    private static final String FRONT_BLOWER_SELECT_INVALID =
        "front blower select setting value is invalid";

    /**
     * Instance of Util.
     */
    private Util mUtil = new Util();

    /**
     * @brief Method to get the cpucom service property constant.
     * @param settingId : setting id.
     * @param settingValue : property value.
     * @return byte : byte value
     */
    public byte getCpuComServicePropertyConstant(int settingId, int settingValue) {
        entryLog();

        byte value = HvacServiceInterfaceConstants.FeatureKind.SETTINGS_SNA;
        switch (settingId) {
            case HvacServiceInterfaceConstants.FeatureKind.AIR_CONDITION:
            case HvacServiceInterfaceConstants.FeatureKind.MAX_AIR_CONDITION:
            case HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE:
            case HvacServiceInterfaceConstants.FeatureKind.RECIRCULATION:
            case HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_WINDSHIELD:
            case HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_PANEL:
            case HvacServiceInterfaceConstants.FeatureKind.TRI_MODE_FLOOR:
            case HvacServiceInterfaceConstants.FeatureKind.SYNC:
                if (settingValue == HvacServiceInterfaceConstants.PressStatus.PRESSED) {
                    value = HvacCpuComServiceConstants.PressStatus.PRESSED;
                } else if (settingValue == HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED) {
                    value = HvacCpuComServiceConstants.PressStatus.NOT_PRESSED;
                } else {
                    log(Log.INFO, HvacServiceConstants.TAG, "Common press value is invalid");
                }
                break;
            case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_PANEL:
                if (settingValue == HvacServiceInterfaceConstants.ModePressStatus.PANEL) {
                    value = HvacCpuComServiceConstants.AirFlowModeRequest.PANEL;
                } else if (settingValue == HvacServiceInterfaceConstants.ModePressStatus.NO_CHANGE) {
                    value = HvacCpuComServiceConstants.AirFlowModeRequest.NO_CHANGE;
                } else {
                    log(Log.INFO, HvacServiceConstants.TAG, "air flow mode panel setting value is invalid");
                }
                break;
            case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_FLOOR:
                if (settingValue == HvacServiceInterfaceConstants.ModePressStatus.FLOOR) {
                    value = HvacCpuComServiceConstants.AirFlowModeRequest.FLOOR;
                } else if (settingValue == HvacServiceInterfaceConstants.ModePressStatus.NO_CHANGE) {
                    value = HvacCpuComServiceConstants.AirFlowModeRequest.NO_CHANGE;
                } else {
                    log(Log.INFO, HvacServiceConstants.TAG, "air flow mode floor setting value is invalid");
                }
                break;
            case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_BILVI:
                if (settingValue == HvacServiceInterfaceConstants.ModePressStatus.BILVI) {
                    value = HvacCpuComServiceConstants.AirFlowModeRequest.BILVI;
                } else if (settingValue == HvacServiceInterfaceConstants.ModePressStatus.NO_CHANGE) {
                    value = HvacCpuComServiceConstants.AirFlowModeRequest.NO_CHANGE;
                } else {
                    log(Log.INFO, HvacServiceConstants.TAG, "air flow mode bilvi setting value is invalid");
                }
                break;
            case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_MIX:
                if (settingValue == HvacServiceInterfaceConstants.ModePressStatus.MIX) {
                    value = HvacCpuComServiceConstants.AirFlowModeRequest.MIX;
                } else if (settingValue == HvacServiceInterfaceConstants.ModePressStatus.NO_CHANGE) {
                    value = HvacCpuComServiceConstants.AirFlowModeRequest.NO_CHANGE;
                } else {
                    log(Log.INFO, HvacServiceConstants.TAG, "air flow mode mix setting value is invalid");
                }
                break;
            case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE_DEFROST:
                if (settingValue == HvacServiceInterfaceConstants.ModePressStatus.DEFROST) {
                    value = HvacCpuComServiceConstants.AirFlowModeRequest.DEFROST;
                } else if (settingValue == HvacServiceInterfaceConstants.ModePressStatus.NO_CHANGE) {
                    value = HvacCpuComServiceConstants.AirFlowModeRequest.NO_CHANGE;
                } else {
                    log(Log.INFO, HvacServiceConstants.TAG, "air flow mode defrost setting value is invalid");
                }
                break;
            case HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_INCREASE:
                if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.FT_BLW_INC) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.FT_BLW_INC;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.NO_FUNCTION) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.NO_FUNCTION;
                } else {
                    log(Log.INFO, HvacServiceConstants.TAG, "front blower increase setting value is invalid");
                }
                break;
            case HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_DECREASE:
                if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.FT_BLW_DEC) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.FT_BLW_DEC;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.NO_FUNCTION) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.NO_FUNCTION;
                } else {
                    log(Log.INFO, HvacServiceConstants.TAG, "front blower decrease setting value is invalid");
                }
                break;
            case HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_SELECT:
                if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.FT_BLW_JUMP) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.FT_BLW_JUMP;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.NO_FUNCTION) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.NO_FUNCTION;
                } else {
                    log(Log.INFO, HvacServiceConstants.TAG, FRONT_BLOWER_SELECT_INVALID);
                }
                break;

            case HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_INCREASE:
                if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.RR_BLW_INC) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.RR_BLW_INC;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.NO_FUNCTION) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.NO_FUNCTION;
                } else {
                    log(Log.INFO, HvacServiceConstants.TAG, "front blower increase setting value is invalid");
                }
                break;
            case HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_DECREASE:
                if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.RR_BLW_DEC) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.RR_BLW_DEC;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.NO_FUNCTION) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.NO_FUNCTION;
                } else {
                    log(Log.INFO, HvacServiceConstants.TAG, "front blower decrease setting value is invalid");
                }
                break;
            case HvacServiceInterfaceConstants.FeatureKind.REAR_BLOWER_SELECT:
                if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.RR_BLW_JUMP) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.RR_BLW_JUMP;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.NO_FUNCTION) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.NO_FUNCTION;
                } else {
                    log(Log.INFO, HvacServiceConstants.TAG, FRONT_BLOWER_SELECT_INVALID);
                }
                break;

            case HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL:
                if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.FT_DRV_TEMP_INC) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.FT_DRV_TEMP_INC;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.FT_DRV_TEMP_DEC) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.FT_DRV_TEMP_DEC;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.FT_DRV_TEMP_JUMP) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.FT_DRV_TEMP_JUMP;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.RR_TEMP_DRV_INC) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.RR_TEMP_DRV_INC;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.RR_TEMP_DRV_DEC) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.RR_TEMP_DRV_DEC;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.RR_TEMP_DRV_JUMP) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.RR_TEMP_DRV_JUMP;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.NO_FUNCTION) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.NO_FUNCTION;
                } else {
                    log(Log.INFO, HvacServiceConstants.TAG, FRONT_BLOWER_SELECT_INVALID);
                }
                break;
            case HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL:
                if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.FT_PSN_TEMP_INC) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.FT_PSN_TEMP_INC;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.FT_PSN_TEMP_DEC) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.FT_PSN_TEMP_DEC;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.FT_PSN_TEMP_JUMP) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.FT_PSN_TEMP_JUMP;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.RR_TEMP_PASS_INC) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.RR_TEMP_PASS_INC;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.RR_TEMP_PASS_DEC) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.RR_TEMP_PASS_DEC;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.RR_TEMP_PASS_JUMP) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.RR_TEMP_PASS_JUMP;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.NO_FUNCTION) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.NO_FUNCTION;
                } else {
                    log(Log.INFO, HvacServiceConstants.TAG, FRONT_BLOWER_SELECT_INVALID);
                }
                break;

            case HvacServiceInterfaceConstants.FeatureKind.REAR_LEFT_TEMP_CTRL:
                if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.FT_DRV_TEMP_INC) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.FT_DRV_TEMP_INC;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.FT_DRV_TEMP_DEC) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.FT_DRV_TEMP_DEC;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.FT_DRV_TEMP_JUMP) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.FT_DRV_TEMP_JUMP;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.RR_TEMP_DRV_INC) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.RR_TEMP_DRV_INC;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.RR_TEMP_DRV_DEC) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.RR_TEMP_DRV_DEC;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.RR_TEMP_DRV_JUMP) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.RR_TEMP_DRV_JUMP;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.NO_FUNCTION) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.NO_FUNCTION;
                } else {
                    log(Log.INFO, HvacServiceConstants.TAG, FRONT_BLOWER_SELECT_INVALID);
                }
                break;
            case HvacServiceInterfaceConstants.FeatureKind.REAR_RIGHT_TEMP_CTRL:
                if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.FT_PSN_TEMP_INC) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.FT_PSN_TEMP_INC;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.FT_PSN_TEMP_DEC) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.FT_PSN_TEMP_DEC;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.FT_PSN_TEMP_JUMP) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.FT_PSN_TEMP_JUMP;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.RR_TEMP_PASS_INC) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.RR_TEMP_PASS_INC;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.RR_TEMP_PASS_DEC) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.RR_TEMP_PASS_DEC;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.RR_TEMP_PASS_JUMP) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.RR_TEMP_PASS_JUMP;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatus.NO_FUNCTION) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequest.NO_FUNCTION;
                } else {
                    log(Log.INFO, HvacServiceConstants.TAG, FRONT_BLOWER_SELECT_INVALID);
                }
                break;

            case HvacServiceInterfaceConstants.FeatureKind.REAR_ZONE_TEMPERATURE:
                if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatusPnet.NO_FUNC_RQ) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequestPnet.NO_FUNC_RQ;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatusPnet.INC_RR_TEMP) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequestPnet.INC_RR_TEMP;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatusPnet.DEC_RR_TEMP) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequestPnet.DEC_RR_TEMP;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatusPnet.RR_TEMP_JUMP) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequestPnet.RR_TEMP_JUMP;
                } else if (settingValue == HvacServiceInterfaceConstants.TempBlowerPressStatusPnet.SNA) {
                    value = HvacCpuComServiceConstants.TempBlowerModeRequestPnet.SNA;
                } else {
                    log(Log.INFO, HvacServiceConstants.TAG, FRONT_BLOWER_SELECT_INVALID);
                }
                break;

            case HvacServiceInterfaceConstants.FeatureKind.TEMP_UNIT:
                //To do
                break;

            default:
                break;
        }
        exitLog();
        return value;
    }

    /**
     * @brief Method to get the temperature value.
     * @param climateType : climate type.
     * @param tempUnit : temperature unit.
     * @param tempValue : temperature value.
     */
    public byte getTemperatureValueToSendCpuComRequest(int climateType, int tempUnit, TemperatureValue tempValue) {
        entryLog();
        byte value;
        if (climateType == HvacServiceInterfaceConstants.TemperatureType.AUTOMATIC) {
            // Automatic
            if (tempUnit == HvacServiceInterfaceConstants.TemperatureUnit.CELSIUS) {
                if (tempValue.getCelsius() == TemperatureCelsiusRange.FULL_COLD) {
                    if (mUtil.isPNetArchitecture()) {
                        value = CpucomCelsiusValues.FULL_COLD_PNET;
                    } else {
                        value = CpucomCelsiusValues.FULL_COLD;
                    }
                } else if (tempValue.getCelsius() == TemperatureCelsiusRange.LEVEL_16) {
                    value = CpucomCelsiusValues.LEVEL_16;
                } else if (tempValue.getCelsius() == TemperatureCelsiusRange.LEVEL_16_5) {
                    value = CpucomCelsiusValues.LEVEL_16_5;
                } else if (tempValue.getCelsius() == TemperatureCelsiusRange.LEVEL_17) {
                    value = CpucomCelsiusValues.LEVEL_17;
                } else if (tempValue.getCelsius() == TemperatureCelsiusRange.LEVEL_17_5) {
                    value = CpucomCelsiusValues.LEVEL_17_5;
                } else if (tempValue.getCelsius() == TemperatureCelsiusRange.LEVEL_18) {
                    value = CpucomCelsiusValues.LEVEL_18;
                } else if (tempValue.getCelsius() == TemperatureCelsiusRange.LEVEL_18_5) {
                    value = CpucomCelsiusValues.LEVEL_18_5;
                } else if (tempValue.getCelsius() == TemperatureCelsiusRange.LEVEL_19) {
                    value = CpucomCelsiusValues.LEVEL_19;
                } else if (tempValue.getCelsius() == TemperatureCelsiusRange.LEVEL_19_5) {
                    value = CpucomCelsiusValues.LEVEL_19_5;
                } else if (tempValue.getCelsius() == TemperatureCelsiusRange.LEVEL_20) {
                    value = CpucomCelsiusValues.LEVEL_20;
                } else if (tempValue.getCelsius() == TemperatureCelsiusRange.LEVEL_20_5) {
                    value = CpucomCelsiusValues.LEVEL_20_5;
                } else if (tempValue.getCelsius() == TemperatureCelsiusRange.LEVEL_21) {
                    value = CpucomCelsiusValues.LEVEL_21;
                } else if (tempValue.getCelsius() == TemperatureCelsiusRange.LEVEL_21_5) {
                    value = CpucomCelsiusValues.LEVEL_21_5;
                } else if (tempValue.getCelsius() == TemperatureCelsiusRange.LEVEL_22) {
                    value = CpucomCelsiusValues.LEVEL_22;
                } else if (tempValue.getCelsius() == TemperatureCelsiusRange.LEVEL_22_5) {
                    value = CpucomCelsiusValues.LEVEL_22_5;
                } else if (tempValue.getCelsius() == TemperatureCelsiusRange.LEVEL_23) {
                    value = CpucomCelsiusValues.LEVEL_23;
                } else if (tempValue.getCelsius() == TemperatureCelsiusRange.LEVEL_23_5) {
                    value = CpucomCelsiusValues.LEVEL_23_5;
                } else if (tempValue.getCelsius() == TemperatureCelsiusRange.LEVEL_24) {
                    value = CpucomCelsiusValues.LEVEL_24;
                } else if (tempValue.getCelsius() == TemperatureCelsiusRange.LEVEL_24_5) {
                    value = CpucomCelsiusValues.LEVEL_24_5;
                } else if (tempValue.getCelsius() == TemperatureCelsiusRange.LEVEL_25) {
                    value = CpucomCelsiusValues.LEVEL_25;
                } else if (tempValue.getCelsius() == TemperatureCelsiusRange.LEVEL_25_5) {
                    value = CpucomCelsiusValues.LEVEL_25_5;
                } else if (tempValue.getCelsius() == TemperatureCelsiusRange.LEVEL_26) {
                    value = CpucomCelsiusValues.LEVEL_26;
                } else if (tempValue.getCelsius() == TemperatureCelsiusRange.LEVEL_26_5) {
                    value = CpucomCelsiusValues.LEVEL_26_5;
                } else if (tempValue.getCelsius() == TemperatureCelsiusRange.LEVEL_27) {
                    value = CpucomCelsiusValues.LEVEL_27;
                } else if (tempValue.getCelsius() == TemperatureCelsiusRange.LEVEL_27_5) {
                    value = CpucomCelsiusValues.LEVEL_27_5;
                } else if (tempValue.getCelsius() == TemperatureCelsiusRange.LEVEL_28) {
                    value = CpucomCelsiusValues.LEVEL_28;
                } else {
                    if (mUtil.isPNetArchitecture()) {
                        value = CpucomCelsiusValues.FULL_HOT_PNET;
                    } else {
                        value = CpucomCelsiusValues.FULL_HOT;
                    }
                }
            } else {
                if (tempValue.getFahrenheit() == TemperatureFahrenheitRange.FULL_COLD) {
                    if (mUtil.isPNetArchitecture()) {
                        value = CpucomFahrenheitValues.FULL_COLD_PNET;
                    } else {
                        value = CpucomFahrenheitValues.FULL_COLD;
                    }
                } else if (tempValue.getFahrenheit() == TemperatureFahrenheitRange.LEVEL_60) {
                    value = CpucomFahrenheitValues.LEVEL_60;
                } else if (tempValue.getFahrenheit() == TemperatureFahrenheitRange.LEVEL_61) {
                    value = CpucomFahrenheitValues.LEVEL_61;
                } else if (tempValue.getFahrenheit() == TemperatureFahrenheitRange.LEVEL_62) {
                    value = CpucomFahrenheitValues.LEVEL_62;
                } else if (tempValue.getFahrenheit() == TemperatureFahrenheitRange.LEVEL_63) {
                    value = CpucomFahrenheitValues.LEVEL_63;
                } else if (tempValue.getFahrenheit() == TemperatureFahrenheitRange.LEVEL_64) {
                    value = CpucomFahrenheitValues.LEVEL_64;
                } else if (tempValue.getFahrenheit() == TemperatureFahrenheitRange.LEVEL_65) {
                    value = CpucomFahrenheitValues.LEVEL_65;
                } else if (tempValue.getFahrenheit() == TemperatureFahrenheitRange.LEVEL_66) {
                    value = CpucomFahrenheitValues.LEVEL_66;
                } else if (tempValue.getFahrenheit() == TemperatureFahrenheitRange.LEVEL_67) {
                    value = CpucomFahrenheitValues.LEVEL_67;
                } else if (tempValue.getFahrenheit() == TemperatureFahrenheitRange.LEVEL_68) {
                    value = CpucomFahrenheitValues.LEVEL_68;
                } else if (tempValue.getFahrenheit() == TemperatureFahrenheitRange.LEVEL_69) {
                    value = CpucomFahrenheitValues.LEVEL_69;
                } else if (tempValue.getFahrenheit() == TemperatureFahrenheitRange.LEVEL_70) {
                    value = CpucomFahrenheitValues.LEVEL_70;
                } else if (tempValue.getFahrenheit() == TemperatureFahrenheitRange.LEVEL_71) {
                    value = CpucomFahrenheitValues.LEVEL_71;
                } else if (tempValue.getFahrenheit() == TemperatureFahrenheitRange.LEVEL_72) {
                    value = CpucomFahrenheitValues.LEVEL_72;
                } else if (tempValue.getFahrenheit() == TemperatureFahrenheitRange.LEVEL_73) {
                    value = CpucomFahrenheitValues.LEVEL_73;
                } else if (tempValue.getFahrenheit() == TemperatureFahrenheitRange.LEVEL_74) {
                    value = CpucomFahrenheitValues.LEVEL_74;
                } else if (tempValue.getFahrenheit() == TemperatureFahrenheitRange.LEVEL_75) {
                    value = CpucomFahrenheitValues.LEVEL_75;
                } else if (tempValue.getFahrenheit() == TemperatureFahrenheitRange.LEVEL_76) {
                    value = CpucomFahrenheitValues.LEVEL_76;
                } else if (tempValue.getFahrenheit() == TemperatureFahrenheitRange.LEVEL_77) {
                    value = CpucomFahrenheitValues.LEVEL_77;
                } else if (tempValue.getFahrenheit() == TemperatureFahrenheitRange.LEVEL_78) {
                    value = CpucomFahrenheitValues.LEVEL_78;
                } else if (tempValue.getFahrenheit() == TemperatureFahrenheitRange.LEVEL_79) {
                    value = CpucomFahrenheitValues.LEVEL_79;
                } else if (tempValue.getFahrenheit() == TemperatureFahrenheitRange.LEVEL_80) {
                    value = CpucomFahrenheitValues.LEVEL_80;
                } else if (tempValue.getFahrenheit() == TemperatureFahrenheitRange.LEVEL_81) {
                    value = CpucomFahrenheitValues.LEVEL_81;
                } else if (tempValue.getFahrenheit() == TemperatureFahrenheitRange.LEVEL_82) {
                    value = CpucomFahrenheitValues.LEVEL_82;
                } else if (tempValue.getFahrenheit() == TemperatureFahrenheitRange.LEVEL_83) {
                    value = CpucomFahrenheitValues.LEVEL_83;
                } else if (tempValue.getFahrenheit() == TemperatureFahrenheitRange.LEVEL_84) {
                    value = CpucomFahrenheitValues.LEVEL_84;
                } else {
                    if (mUtil.isPNetArchitecture()) {
                        value = CpucomFahrenheitValues.FULL_HOT_PNET;
                    } else {
                        value = CpucomFahrenheitValues.FULL_HOT;
                    }
                }
            }
        } else {
            // Manual
            if (tempValue.getRotationAngle() == TemperatureManualRange.FULL_COLD) {
                if (mUtil.isPNetArchitecture()) {
                    value = CpucomManualValues.FULL_COLD_PNET;
                } else {
                    value = CpucomManualValues.FULL_COLD;
                }
            } else if (tempValue.getRotationAngle() == TemperatureManualRange.LEVEL_4) {
                value = CpucomManualValues.LEVEL_4;
            } else if (tempValue.getRotationAngle() == TemperatureManualRange.LEVEL_8) {
                value = CpucomManualValues.LEVEL_8;
            } else if (tempValue.getRotationAngle() == TemperatureManualRange.LEVEL_12) {
                value = CpucomManualValues.LEVEL_12;
            } else if (tempValue.getRotationAngle() == TemperatureManualRange.LEVEL_15) {
                value = CpucomManualValues.LEVEL_15;
            } else if (tempValue.getRotationAngle() == TemperatureManualRange.LEVEL_19) {
                value = CpucomManualValues.LEVEL_19;
            } else if (tempValue.getRotationAngle() == TemperatureManualRange.LEVEL_23) {
                value = CpucomManualValues.LEVEL_23;
            } else if (tempValue.getRotationAngle() == TemperatureManualRange.LEVEL_27) {
                value = CpucomManualValues.LEVEL_27;
            } else if (tempValue.getRotationAngle() == TemperatureManualRange.LEVEL_31) {
                value = CpucomManualValues.LEVEL_31;
            } else if (tempValue.getRotationAngle() == TemperatureManualRange.LEVEL_35) {
                value = CpucomManualValues.LEVEL_35;
            } else if (tempValue.getRotationAngle() == TemperatureManualRange.LEVEL_38) {
                value = CpucomManualValues.LEVEL_38;
            } else if (tempValue.getRotationAngle() == TemperatureManualRange.LEVEL_42) {
                value = CpucomManualValues.LEVEL_42;
            } else if (tempValue.getRotationAngle() == TemperatureManualRange.LEVEL_46) {
                value = CpucomManualValues.LEVEL_46;
            } else if (tempValue.getRotationAngle() == TemperatureManualRange.LEVEL_50) {
                value = CpucomManualValues.LEVEL_50;
            } else if (tempValue.getRotationAngle() == TemperatureManualRange.LEVEL_54) {
                value = CpucomManualValues.LEVEL_54;
            } else if (tempValue.getRotationAngle() == TemperatureManualRange.LEVEL_58) {
                value = CpucomManualValues.LEVEL_58;
            } else if (tempValue.getRotationAngle() == TemperatureManualRange.LEVEL_62) {
                value = CpucomManualValues.LEVEL_62;
            } else if (tempValue.getRotationAngle() == TemperatureManualRange.LEVEL_65) {
                value = CpucomManualValues.LEVEL_65;
            } else if (tempValue.getRotationAngle() == TemperatureManualRange.LEVEL_69) {
                value = CpucomManualValues.LEVEL_69;
            } else if (tempValue.getRotationAngle() == TemperatureManualRange.LEVEL_73) {
                value = CpucomManualValues.LEVEL_73;
            } else if (tempValue.getRotationAngle() == TemperatureManualRange.LEVEL_77) {
                value = CpucomManualValues.LEVEL_77;
            } else if (tempValue.getRotationAngle() == TemperatureManualRange.LEVEL_81) {
                value = CpucomManualValues.LEVEL_81;
            } else if (tempValue.getRotationAngle() == TemperatureManualRange.LEVEL_85) {
                value = CpucomManualValues.LEVEL_85;
            } else if (tempValue.getRotationAngle() == TemperatureManualRange.LEVEL_88) {
                value = CpucomManualValues.LEVEL_88;
            } else if (tempValue.getRotationAngle() == TemperatureManualRange.LEVEL_92) {
                value = CpucomManualValues.LEVEL_92;
            } else if (tempValue.getRotationAngle() == TemperatureManualRange.LEVEL_96) {
                value = CpucomManualValues.LEVEL_96;
            } else {
                if (mUtil.isPNetArchitecture()) {
                    value = CpucomManualValues.FULL_HOT_PNET;
                } else {
                    value = CpucomManualValues.FULL_HOT;
                }
            }
        }
        exitLog();
        return value;
    }


    /**
     * @brief Method to get the temperature value.
     * @param cpuComValue : cpu com value.
     * @return TemperatureValue : temperature value object.
     */
    public TemperatureValue getIndicationValueOfCpuCom(byte cpuComValue) {
        entryLog();
        TemperatureValue temperatureValue = new TemperatureValue();
        switch (cpuComValue) {
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.INTIALIZATION:
                temperatureValue.setCelsius(TemperatureCelsiusRange.INITIALIZATION);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.INITIALIZATION);
                temperatureValue.setRotationAngle(TemperatureManualRange.INITIALIZATION);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_COLD_01:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_COLD_02:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_COLD_03:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_COLD_04:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_COLD_05:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_COLD_06:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_COLD_07:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_COLD_08:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_COLD_09:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LOW_LEVEL_1:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LOW_LEVEL_2:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LOW_LEVEL_3:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LOW_LEVEL_4:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LOW_LEVEL_5:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LOW_LEVEL_6:
                temperatureValue.setCelsius(TemperatureCelsiusRange.FULL_COLD);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.FULL_COLD);
                temperatureValue.setRotationAngle(TemperatureManualRange.FULL_COLD);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LEVEL_1:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_16);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_60);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_4);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LEVEL_2:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_16_5);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_61);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_8);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LEVEL_3:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_17);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_62);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_12);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LEVEL_4:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_17_5);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_63);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_15);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LEVEL_5:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_18);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_64);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_19);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LEVEL_6:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_18_5);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_65);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_23);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LEVEL_7:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_19);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_66);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_27);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LEVEL_8:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_19_5);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_67);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_31);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LEVEL_9:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_20);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_68);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_35);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LEVEL_10:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_20_5);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_69);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_38);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LEVEL_1A:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_21);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_70);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_42);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LEVEL_1B:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_21_5);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_71);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_46);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LEVEL_1C:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_22);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_72);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_50);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LEVEL_1D:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_22_5);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_73);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_54);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LEVEL_1E:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_23);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_74);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_58);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LEVEL_1F:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_23_5);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_75);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_62);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LEVEL_20:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_24);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_76);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_65);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LEVEL_21:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_24_5);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_77);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_69);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LEVEL_22:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_25);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_78);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_73);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LEVEL_23:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_25_5);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_79);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_77);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LEVEL_24:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_26);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_80);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_81);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LEVEL_25:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_26_5);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_81);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_85);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LEVEL_26:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_27);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_82);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_88);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LEVEL_27:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_27_5);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_83);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_92);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.LEVEL_28:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_28);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_84);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_96);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_HOT_29:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_HOT_2A:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_HOT_2B:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_HOT_2C:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_HOT_2D:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_HOT_2E:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_HOT_2F:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_HOT_30:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_HOT_31:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_HOT_32:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_HOT_33:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_HOT_34:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_HOT_35:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_HOT_36:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_HOT_37:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_HOT_38:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_HOT_39:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_HOT_3A:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_HOT_3B:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_HOT_3C:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_HOT_3D:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.FULL_HOT_3E:
                temperatureValue.setCelsius(TemperatureCelsiusRange.FULL_HOT);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.FULL_HOT);
                temperatureValue.setRotationAngle(TemperatureManualRange.FULL_HOT);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseData.SNA:
                temperatureValue.setCelsius(TemperatureCelsiusRange.SNA);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.SNA);
                temperatureValue.setRotationAngle(TemperatureManualRange.SNA);
                break;


            default:
                break;
        }
        exitLog();
        return temperatureValue;
    }

    /**
     * @brief Method to get the temperature value for Pnet.
     * @param cpuComValue : cpu com value.
     * @return TemperatureValue : temperature value object.
     */
    public TemperatureValue getIndicationValueOfCpuComPnet(byte cpuComValue) {
        entryLog();
        TemperatureValue temperatureValue = new TemperatureValue();
        TraceLog.log(Log.WARN, HvacServiceConstants.TAG, "getIndicationValueOfCpuComPnet" + cpuComValue);
        switch (cpuComValue) {
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_COLD_00:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_COLD_01:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_COLD_02:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_COLD_03:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_COLD_04:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_COLD_05:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_COLD_06:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_COLD_07:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_COLD_08:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_COLD_09:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_COLD_0A:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_COLD_0B:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_COLD_0C:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_COLD_0D:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_COLD_0E:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_COLD_0F:
                temperatureValue.setCelsius(TemperatureCelsiusRange.FULL_COLD);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.FULL_COLD);
                temperatureValue.setRotationAngle(TemperatureManualRange.FULL_COLD);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.LEVEL_1:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_16);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_60);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_4);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.LEVEL_2:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_16_5);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_61);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_8);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.LEVEL_3:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_17);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_62);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_12);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.LEVEL_4:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_17_5);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_63);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_15);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.LEVEL_5:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_18);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_64);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_19);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.LEVEL_6:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_18_5);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_65);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_23);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.LEVEL_7:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_19);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_66);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_27);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.LEVEL_8:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_19_5);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_67);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_31);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.LEVEL_9:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_20);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_68);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_35);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.LEVEL_10:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_20_5);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_69);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_38);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.LEVEL_1A:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_21);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_70);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_42);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.LEVEL_1B:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_21_5);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_71);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_46);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.LEVEL_1C:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_22);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_72);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_50);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.LEVEL_1D:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_22_5);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_73);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_54);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.LEVEL_1E:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_23);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_74);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_58);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.LEVEL_1F:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_23_5);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_75);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_62);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.LEVEL_20:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_24);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_76);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_65);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.LEVEL_21:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_24_5);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_77);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_69);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.LEVEL_22:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_25);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_78);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_73);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.LEVEL_23:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_25_5);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_79);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_77);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.LEVEL_24:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_26);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_80);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_81);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.LEVEL_25:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_26_5);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_81);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_85);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.LEVEL_26:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_27);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_82);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_88);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.LEVEL_27:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_27_5);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_83);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_92);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.LEVEL_28:
                temperatureValue.setCelsius(TemperatureCelsiusRange.LEVEL_28);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.LEVEL_84);
                temperatureValue.setRotationAngle(TemperatureManualRange.LEVEL_96);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_29:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_2A:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_2B:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_2C:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_2D:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_2E:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_2F:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_30:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_31:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_32:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_33:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_34:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_35:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_36:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_37:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_38:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_39:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_3A:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_3B:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_3C:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_3D:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_3E:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_3F:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_40:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_41:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_42:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_43:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_44:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_45:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_46:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_47:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_48:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_49:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_4A:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_4B:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_4C:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_4D:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_4E:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_4F:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_50:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_51:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_52:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_53:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_54:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_55:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_56:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_57:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_58:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_59:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_5A:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_5B:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_5C:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_5D:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_5E:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_5F:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_60:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_61:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_62:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_63:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_64:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_65:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_66:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_67:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_68:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_69:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_6A:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_6B:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_6C:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_6D:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_6E:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_6F:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_70:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_71:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_72:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_73:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_74:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_75:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_76:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_77:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_78:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_79:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_7A:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_7B:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_7C:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_7D:
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.FULL_HOT_7E:
                temperatureValue.setCelsius(TemperatureCelsiusRange.FULL_HOT);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.FULL_HOT);
                temperatureValue.setRotationAngle(TemperatureManualRange.FULL_HOT);
                break;
            case HvacCpuComServiceConstants.TemperatureCpuComResponseDataPnet.SNA:
                temperatureValue.setCelsius(TemperatureCelsiusRange.SNA);
                temperatureValue.setFahrenheit(TemperatureFahrenheitRange.SNA);
                temperatureValue.setRotationAngle(TemperatureManualRange.SNA);
                break;


            default:
                break;
        }
        exitLog();
        return temperatureValue;
    }

}
