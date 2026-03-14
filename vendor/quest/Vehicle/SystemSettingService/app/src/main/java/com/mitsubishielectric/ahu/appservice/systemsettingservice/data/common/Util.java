/**
 * @file Util.java
 * @brief This class convert byte to int and vice versa as per property id
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Sarita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceLogId;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.constant.CpuComServiceConstants;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.constant.VsmServiceConstants;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.Kind;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.VehicleModel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

/**
 * @brief This class convert byte to int and vice versa as per property id.
 */
public class Util implements IUtil {

    /**
     * Constant for default year.
     */
    private static int sDefaultYear = 2016;

    /**
     * Constant for indicate default year is set or not.
     */
    private static boolean sIsDefualtYearSet = false;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);

    /**
     * Member variable holds list of mapping data between property name and corresponding property
     * value
     */
    private HashMap<Integer, Integer> mPropertyValueMap = PropertyValueConstant.getInstance()
            .getProprtyValue();

    /**
     * Member Variable to hold the value of HEXA Decimal.
     */
    private final String mHexa = "0123456789ABCDEF";

    /**
     * @param propertyType  : property type.
     * @param settingId     : setting id.
     * @param propertyValue : property value.
     * @brief Method to get the vehicle service property constant.
     */
    @Override
    public void getVehicleServicePropertyConstant(int propertyType, int settingId,
                                                  byte propertyValue) {
        entryLog();

        switch (propertyType) {

            case SysInterfaceConstant.Kind.KEY_SENSE:

                getKeySenseConstantValue(settingId, propertyValue);
                break;

            case SysInterfaceConstant.Kind.LIGHTS:

                getVehicleLightConstantValue(settingId, propertyValue);
                break;

            case SysInterfaceConstant.Kind.UNITS:

                getVehicleUnitConstantValue(settingId, propertyValue);
                break;

            case SysInterfaceConstant.Kind.MIRRORS:

                getVehicleMirrorsConstantValue(settingId, propertyValue);
                break;

            case SysInterfaceConstant.Kind.DOORS_AND_LOCK:

                getVehicleDoorConstantValue(settingId, propertyValue);
                break;

            case SysInterfaceConstant.Kind.SAFETY_AND_ASSISTANCE:

                getVehicleSafetyConstantValue(settingId, propertyValue);
                break;

            case SysInterfaceConstant.Kind.LANGUAGE:

                getVehicleLanguageConstantValue(settingId, propertyValue);
                break;

            case SysInterfaceConstant.Kind.CLOCK_AND_DATE:

                getClockAndDateConstantValue(settingId, propertyValue);
                break;

            case SysInterfaceConstant.Kind.DISPLAY:

                getDisplayConstantValue(settingId, propertyValue);
                break;

            case SysInterfaceConstant.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER:

                getFuelSaverConstantValue(settingId, propertyValue);
                break;

            case SysInterfaceConstant.Kind.GEOLOCATION:

                getGeoLocationConstantValue(settingId, propertyValue);
                break;


            default:
                break;

        }
        exitLog();

    }


    /**
     * @return HashMap : set of property values
     * @brief Method to get the property value constant
     */
    public HashMap<Integer, Integer> getPropertyValueMap() {
        return mPropertyValueMap;
    }

    /**
     * @param settingId     : setting id.
     * @param propertyValue : property value.
     * @return int : language selected value
     * @brief Method to get the vehicle service property constant for language.
     */
    public int getVehicleServicePropertyConstantForLanguage(int settingId,
                                                            byte propertyValue) {
        return getVehicleLanguageConstantValue(settingId, propertyValue);
    }

    /**
     * @param settingId     : setting id.
     * @param propertyValue : property value.
     * @return int : language selected value
     * @brief Method to get the vehicle service property constant for language to Profile.
     */
    public int getVehicleServicePropertyConstantForLanguageFromProfile(int settingId,
                                                                       byte propertyValue) {
        return getVehicleLanguageConstantValueFromProfile(settingId, propertyValue);
    }

    /**
     * @param settingId    : setting id.
     * @param settingValue : property value.
     * @param propertyType : property type.
     * @return byte : byte value
     * @brief Method to get the cpucom service property constant.
     */
    @Override
    public byte getCpuComServicePropertyConstant(int settingId, int settingValue,
                                                 int propertyType) {
        entryLog();

        byte propertyValueConstant;

        switch (propertyType) {


            case SysInterfaceConstant.Kind.KEY_SENSE:

                propertyValueConstant = getCpuComKeySenseConstantValue(settingId, settingValue);
                break;

            case SysInterfaceConstant.Kind.LIGHTS:

                propertyValueConstant = getCpuComLightConstantValue(settingId, settingValue);
                break;

            case SysInterfaceConstant.Kind.UNITS:

                propertyValueConstant = getCpuComUnitConstantValue(settingId, settingValue);
                break;

            case SysInterfaceConstant.Kind.MIRRORS:

                propertyValueConstant = getCpuComMirrorConstantValue(settingId, settingValue);
                break;

            case SysInterfaceConstant.Kind.DOORS_AND_LOCK:

                propertyValueConstant = getCpuComDoorConstantValue(settingId, settingValue);
                break;

            case SysInterfaceConstant.Kind.SAFETY_AND_ASSISTANCE:

                propertyValueConstant = getCpuComSafetyConstantValue(settingId, settingValue);
                break;

            case SysInterfaceConstant.Kind.LANGUAGE:
                propertyValueConstant = getCpuComLanguageConstantValue(settingValue);

                break;

            case SysInterfaceConstant.Kind.CLOCK_AND_DATE:

                propertyValueConstant = getCpuComTimeAndDateValue(settingId, settingValue);
                break;

            case SysInterfaceConstant.Kind.DISPLAY:

                propertyValueConstant = getCpuComDisplayValue(settingId, settingValue);
                break;

            case SysInterfaceConstant.Kind.GEOLOCATION:

                propertyValueConstant = getCpuComGeolocationValue(settingId, settingValue);
                break;

            default:
                propertyValueConstant = SysInterfaceConstant.Kind.SETTINGS_SNA;
                break;
        }

        exitLog();
        return propertyValueConstant;
    }

    /**
     * @return HashMap : set of property values
     * @brief Method to get the property value constant
     */
    private void getGeoLocationConstantValue(int settingId, int settingValue) {
        entryLog();
        switch (settingId) {
            case VsmServiceInterfaceConstants.Kind.GEOLOCATION:

                if (settingValue == CpuComServiceConstants.GeoLocation.ACTIVE) {

                    mPropertyValueMap.put(Kind.GEOLOCATION, VsmServiceConstants
                            .GeoLocation.ACTIVE);
                } else if (settingValue == CpuComServiceConstants.GeoLocation.NOT_ACTIVE) {

                    mPropertyValueMap.put(Kind.GEOLOCATION, VsmServiceConstants.GeoLocation
                            .NOT_ACTIVE);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "GEO LOC :" + settingValue);
                }
                break;
            default:
                break;
        }
        exitLog();
    }

    /**
     * @param settingId    : Setting Id.
     * @param settingValue : Setting value.
     * @return int : actual value for setting value.
     * @brief Method to return actual data.
     */
    public int getActualValue(int settingId, int settingValue) {
        entryLog();
        int actualValue = settingValue;
        switch (settingId) {
            case SysInterfaceConstant.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER:
                actualValue = getCpuComFuelSaverValue(settingId, settingValue);
                break;
            case Kind.GEOLOCATION:
                actualValue = getCpuComServicePropertyConstant(settingId, settingValue,
                        VsmServiceInterfaceConstants.Kind.GEOLOCATION);
                break;
            case Kind.DISPLAY_PHONE_REPETITION:
                actualValue = getCpuComPhoneRepetitionValue(settingId, settingValue);
                break;
            case Kind.NAVIGATION_REPETITION:
                actualValue = getCpuComNavRepetitionValue(settingId, settingValue);
                break;
            case Kind.TIME_CONVERSION:
                TraceLog.log(Log.INFO, "AM/PM", "TC settingValue getActualValue()" + settingValue);
                if (settingValue == SysInterfaceConstant.INITIAL_VALUE) {
                    actualValue = SysInterfaceConstant.DEFAULT_SETTING_VALUE_INDEX_SECOND;
                } else {
                    actualValue = SysInterfaceConstant.DEFAULT_SETTING_VALUE_INDEX_FIRST;
                }
                break;
            case Kind.PAM_ALERT_MODE:
            case Kind.PAM_ALERT_SOUND_DISPLAY_MODE:
            case Kind.PAM_ALERT_REAR_VOLUME:
            case Kind.PAM_ALERT_FRONT_VOLUME:
                actualValue = getCpuComServicePropertyConstant(settingId, settingValue,
                        Kind.SAFETY_AND_ASSISTANCE);
                break;
            case Kind.KEY_SENSE_PAM_ALERT_MODE:
            case Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND:
            case Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME:
            case Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME:
                actualValue = getCpuComServicePropertyConstant(settingId, settingValue,
                        Kind.KEY_SENSE);
                break;
            default:
                break;
        }
        return actualValue;
    }

    /**
     * @param settingId     : setting id.
     * @param propertyValue : property value.
     * @brief Method to get the vehicle service property constant for keysense feature.
     */

    private void getKeySenseConstantValue(int settingId, byte propertyValue) {
        entryLog();

        int teenKeyPrsnt = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.KEY_SENSE_TEEN_KEY_PRESENCE);

        switch (settingId) {
            case SysInterfaceConstant.Kind.KEY_SENSE_PAM_ALERT_MODE:

                if (propertyValue == CpuComServiceConstants.PamAlertMode.SOUND) {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind.KEY_SENSE_PAM_ALERT_MODE,
                            SystemSettingServiceConstant.PamAlertModeWl.WARNING_BRAKE);
                    if (teenKeyPrsnt == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_INDEX_SECOND) {
                        mPropertyValueMap.put(SysInterfaceConstant.Kind.PAM_ALERT_MODE,
                                SystemSettingServiceConstant.PamAlertModeWl.WARNING_BRAKE);
                    }

                } else if (propertyValue == CpuComServiceConstants.PamAlertMode.OFF) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind.KEY_SENSE_PAM_ALERT_MODE,
                            SystemSettingServiceConstant.PamAlertModeWl.WARNING);
                    if (teenKeyPrsnt == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_INDEX_SECOND) {
                        mPropertyValueMap.put(SysInterfaceConstant.Kind.PAM_ALERT_MODE,
                                SystemSettingServiceConstant.PamAlertModeWl.WARNING);
                    }
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "setPamAlertVolume,  settingValue: " + propertyValue);
                }

                break;
            case SysInterfaceConstant.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND:
                if (propertyValue == CpuComServiceConstants.PamAlertMode.SOUND) {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND,
                            SystemSettingServiceConstant.PamAlertModeWl.WARNING);
                    if (teenKeyPrsnt == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_INDEX_SECOND) {
                        mPropertyValueMap.put(SysInterfaceConstant.Kind.PAM_ALERT_SOUND_DISPLAY_MODE,
                                SystemSettingServiceConstant.PamAlertModeWl.WARNING);
                    }

                } else if (propertyValue == CpuComServiceConstants.PamAlertMode.SOUND_DISPLAY) {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND,
                            SystemSettingServiceConstant.PamAlertModeWl.WARNING_BRAKE);

                    if (teenKeyPrsnt == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_INDEX_SECOND) {

                        mPropertyValueMap.put(SysInterfaceConstant.Kind.PAM_ALERT_SOUND_DISPLAY_MODE,
                                SystemSettingServiceConstant.PamAlertModeWl.WARNING_BRAKE);
                    }

                } else {
                    TraceLog.log(Log.INFO, "KEY_SENSE_PAM_ALERT_MODE_SOUND", "settingValue :" + propertyValue);
                }
                break;
            case SysInterfaceConstant.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME:

                if (propertyValue == CpuComServiceConstants.PamAlertVolumeFront.LOW) {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .KEY_SENSE_PAM_ALERT_FRONT_VOLUME, VsmServiceConstants.PamAlertVolumeFrontId.LOW);
                    if (teenKeyPrsnt == SystemSettingServiceConstant.INITIAL_VALUE_ONE) {
                        mPropertyValueMap.put(SysInterfaceConstant.Kind
                                .PAM_ALERT_FRONT_VOLUME, VsmServiceConstants.PamAlertVolumeFrontId.LOW);
                    }

                } else if (propertyValue == CpuComServiceConstants.PamAlertVolumeFront.MED) {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .KEY_SENSE_PAM_ALERT_FRONT_VOLUME, VsmServiceConstants.PamAlertVolumeFrontId.MED);
                    if (teenKeyPrsnt == SystemSettingServiceConstant.INITIAL_VALUE_ONE) {
                        mPropertyValueMap.put(SysInterfaceConstant.Kind
                                .PAM_ALERT_FRONT_VOLUME, VsmServiceConstants.PamAlertVolumeFrontId.MED);
                    }

                } else if (propertyValue == CpuComServiceConstants.PamAlertVolumeFront.HIGH) {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .KEY_SENSE_PAM_ALERT_FRONT_VOLUME, VsmServiceConstants.PamAlertVolumeFrontId.HIGH);
                    if (teenKeyPrsnt == SystemSettingServiceConstant.INITIAL_VALUE_ONE) {

                        mPropertyValueMap.put(SysInterfaceConstant.Kind
                                .PAM_ALERT_FRONT_VOLUME, VsmServiceConstants.PamAlertVolumeFrontId
                                .HIGH);
                    }

                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "KEY_SENSE_PAM_ALERT_FRONT_VOLUME :" + propertyValue);
                }
                break;

            case SysInterfaceConstant.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME:

                if (propertyValue == CpuComServiceConstants.PamAlertVolumeRear.LOW) {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .KEY_SENSE_PAM_ALERT_REAR_VOLUME, VsmServiceConstants.PamAlertVolumeRearId.LOW);
                    if (teenKeyPrsnt == SystemSettingServiceConstant.INITIAL_VALUE_ONE) {
                        mPropertyValueMap.put(SysInterfaceConstant.Kind
                                .PAM_ALERT_REAR_VOLUME, VsmServiceConstants.PamAlertVolumeRearId.LOW);
                    }


                } else if (propertyValue == CpuComServiceConstants.PamAlertVolumeRear.MED) {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .KEY_SENSE_PAM_ALERT_REAR_VOLUME, VsmServiceConstants.PamAlertVolumeRearId.MED);
                    if (teenKeyPrsnt == SystemSettingServiceConstant.INITIAL_VALUE_ONE) {
                        mPropertyValueMap.put(SysInterfaceConstant.Kind
                                .PAM_ALERT_REAR_VOLUME, VsmServiceConstants.PamAlertVolumeRearId.MED);
                    }

                } else if (propertyValue == CpuComServiceConstants.PamAlertVolumeRear.HIGH) {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .KEY_SENSE_PAM_ALERT_REAR_VOLUME, VsmServiceConstants.PamAlertVolumeRearId.HIGH);

                    if (teenKeyPrsnt == SystemSettingServiceConstant.INITIAL_VALUE_ONE) {

                        mPropertyValueMap.put(SysInterfaceConstant.Kind
                                .PAM_ALERT_REAR_VOLUME, VsmServiceConstants.PamAlertVolumeRearId.HIGH);
                    }


                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "KEY_SENSE_PAM_ALERT_REAR_VOLUME :" + propertyValue);
                }
                break;
            default:
                break;

        }
    }

    /**
     * @param settingId     : setting id.
     * @param propertyValue : property value.
     * @brief Method to get the vehicle service property constant for light feature.
     */
    private void getVehicleLightConstantValue(int settingId, byte propertyValue) {
        entryLog();

        switch (settingId) {

            case SysInterfaceConstant.Kind.LIGHT_CORNERING_LIGHTS:

                if (propertyValue == CpuComServiceConstants.CorneringEnable.TRUE) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_CORNERING_LIGHTS, VsmServiceConstants
                            .CorneringEnableId.TRUE);
                } else if (propertyValue == CpuComServiceConstants.CorneringEnable.FALSE) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_CORNERING_LIGHTS, VsmServiceConstants.CorneringEnableId
                            .FALSE);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "LIGHT_CORNERING_LIGHTS :" + propertyValue);
                }
                break;

            case SysInterfaceConstant.Kind.LIGHT_HEADLIGHT_SENSITIVITY:

                if (propertyValue == CpuComServiceConstants.ExternalLightSensorLevel.LEVEL_3) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_HEADLIGHT_SENSITIVITY, VsmServiceConstants
                            .ExternalLightSensorLevelId.LEVEL_3);
                } else if (propertyValue == CpuComServiceConstants
                        .ExternalLightSensorLevel.LEVEL_2) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_HEADLIGHT_SENSITIVITY, VsmServiceConstants
                            .ExternalLightSensorLevelId.LEVEL_2);
                } else if (propertyValue == CpuComServiceConstants.ExternalLightSensorLevel
                        .LEVEL_1) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_HEADLIGHT_SENSITIVITY, VsmServiceConstants
                            .ExternalLightSensorLevelId.LEVEL_1);
                } else if (propertyValue == CpuComServiceConstants.ExternalLightSensorLevel
                        .LEVEL_0) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_HEADLIGHT_SENSITIVITY, VsmServiceConstants
                            .ExternalLightSensorLevelId.LEVEL_0);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "LIGHT_HEADLIGHT_SENSITIVITY :" + propertyValue);
                }
                break;

            case SysInterfaceConstant.Kind.LIGHT_HEADLIGHT_OFF_DELAY:

                if (propertyValue == CpuComServiceConstants.HeadlightsOffDelay.ZERO_SEC) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_HEADLIGHT_OFF_DELAY, VsmServiceConstants.HeadlightsOffDelayId
                            .ZERO_SEC);
                } else if (propertyValue == CpuComServiceConstants.HeadlightsOffDelay.THIRTY_SEC) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_HEADLIGHT_OFF_DELAY, VsmServiceConstants.HeadlightsOffDelayId
                            .THIRTY_SEC);
                } else if (propertyValue == CpuComServiceConstants.HeadlightsOffDelay.SIXTY_SEC) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_HEADLIGHT_OFF_DELAY, VsmServiceConstants.HeadlightsOffDelayId
                            .SIXTY_SEC);
                } else if (propertyValue == CpuComServiceConstants.HeadlightsOffDelay.NINTY_SEC) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_HEADLIGHT_OFF_DELAY, VsmServiceConstants.HeadlightsOffDelayId
                            .NINTY_SEC);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "LIGHT_HEADLIGHT_OFF_DELAY :" + propertyValue);
                }
                break;

            case SysInterfaceConstant.Kind.LIGHT_GREETING_LIGHTS:

                if (propertyValue == CpuComServiceConstants.GreetingLightsEnable.FALSE) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_GREETING_LIGHTS, VsmServiceConstants.GreetingLightsEnableId
                            .FALSE);
                } else if (propertyValue == CpuComServiceConstants.GreetingLightsEnable.TRUE) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_GREETING_LIGHTS, VsmServiceConstants.GreetingLightsEnableId
                            .TRUE);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "LIGHT_GREETING_LIGHTS :" + propertyValue);
                }
                break;

            case SysInterfaceConstant.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS:

                if (propertyValue == CpuComServiceConstants.AutoHighBeamEnable.ENABLE) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_AUTO_DIM_HIGH_BEAMS, VsmServiceConstants.AutoHighBeamEnableId
                            .ENABLE);
                } else if (propertyValue == CpuComServiceConstants.AutoHighBeamEnable.NOT_ENABLE) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_AUTO_DIM_HIGH_BEAMS, VsmServiceConstants.AutoHighBeamEnableId
                            .NOT_ENABLE);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "LIGHT_AUTO_DIM_HIGH_BEAMS :" + propertyValue);
                }
                break;

            case SysInterfaceConstant.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS:

                if (propertyValue == CpuComServiceConstants.DrlEnable.FALSE) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_DAYTIME_RUNNING_LIGHTS, VsmServiceConstants.DrlEnableId
                            .FALSE);
                } else if (propertyValue == CpuComServiceConstants.DrlEnable.TRUE) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_DAYTIME_RUNNING_LIGHTS, VsmServiceConstants.DrlEnableId
                            .TRUE);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "LIGHT_DAYTIME_RUNNING_LIGHTS :" + propertyValue);
                }
                break;

            case SysInterfaceConstant.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING:

                if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_1) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_INTERIOR_AMBIENT_LIGHTING, VsmServiceConstants
                            .AmbientLightingLevelId.LEVEL_1);
                } else if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_2) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_INTERIOR_AMBIENT_LIGHTING, VsmServiceConstants
                            .AmbientLightingLevelId.LEVEL_2);
                } else if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_3) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_INTERIOR_AMBIENT_LIGHTING, VsmServiceConstants
                            .AmbientLightingLevelId.LEVEL_3);
                } else if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_4) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_INTERIOR_AMBIENT_LIGHTING, VsmServiceConstants
                            .AmbientLightingLevelId.LEVEL_4);
                } else if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_5) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_INTERIOR_AMBIENT_LIGHTING, VsmServiceConstants
                            .AmbientLightingLevelId.LEVEL_5);
                } else if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_6) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_INTERIOR_AMBIENT_LIGHTING, VsmServiceConstants
                            .AmbientLightingLevelId.LEVEL_6);
                } else if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_7) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_INTERIOR_AMBIENT_LIGHTING, VsmServiceConstants
                            .AmbientLightingLevelId.LEVEL_7);
                } else if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_8) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_INTERIOR_AMBIENT_LIGHTING, VsmServiceConstants
                            .AmbientLightingLevelId.LEVEL_8);
                } else if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_9) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_INTERIOR_AMBIENT_LIGHTING, VsmServiceConstants
                            .AmbientLightingLevelId.LEVEL_9);
                } else if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_10) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_INTERIOR_AMBIENT_LIGHTING, VsmServiceConstants
                            .AmbientLightingLevelId.LEVEL_10);
                } else if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_11) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_INTERIOR_AMBIENT_LIGHTING, VsmServiceConstants
                            .AmbientLightingLevelId.LEVEL_11);
                } else if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_12) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_INTERIOR_AMBIENT_LIGHTING, VsmServiceConstants
                            .AmbientLightingLevelId.LEVEL_12);
                } else if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_13) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_INTERIOR_AMBIENT_LIGHTING, VsmServiceConstants
                            .AmbientLightingLevelId.LEVEL_13);
                } else if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_14) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_INTERIOR_AMBIENT_LIGHTING, VsmServiceConstants
                            .AmbientLightingLevelId.LEVEL_14);
                } else if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_15) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_INTERIOR_AMBIENT_LIGHTING, VsmServiceConstants
                            .AmbientLightingLevelId.LEVEL_15);
                } else if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_16) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LIGHT_INTERIOR_AMBIENT_LIGHTING, VsmServiceConstants
                            .AmbientLightingLevelId.LEVEL_16);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "VEHICLE LIGHT :" + propertyValue);
                }
                break;

            default:
                break;

        }
        exitLog();
    }

    /**
     * @param settingId     : setting id.
     * @param propertyValue : property value.
     * @brief Method to get the vehicle service property constant for unit feature.
     */

    private void getVehicleUnitConstantValue(int settingId, byte propertyValue) {
        entryLog();
        switch (settingId) {
            case SysInterfaceConstant.Kind.UNITS_DISTANCE:

                if (propertyValue == CpuComServiceConstants.DistanceUnit.KM) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind.UNITS_DISTANCE,
                            VsmServiceConstants.DistanceUnitId.KM);
                } else if (propertyValue == CpuComServiceConstants.DistanceUnit.MILES) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind.UNITS_DISTANCE,
                            VsmServiceConstants.DistanceUnitId.MILES);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "UNITS_DISTANCE :" + propertyValue);
                }
                break;

            case SysInterfaceConstant.Kind.UNITS_TEMPERATURE:

                if (propertyValue == CpuComServiceConstants.TemperatureUnit.CELSIUS) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind.UNITS_TEMPERATURE,
                            VsmServiceConstants.TemperatureUnitId.CELSIUS);

                } else if (propertyValue == CpuComServiceConstants.TemperatureUnit.FAHRENHEIT) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind.UNITS_TEMPERATURE,
                            VsmServiceConstants.TemperatureUnitId.FAHRENHEIT);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "UNITS_TEMPERATURE :" + propertyValue);
                }
                break;

            case SysInterfaceConstant.Kind.UNITS_PRESSURE:

                if (propertyValue == CpuComServiceConstants.TyrePressureUnit.KPA) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind.UNITS_PRESSURE,
                            VsmServiceConstants.TyrePressureUnitId.KPA);
                } else if (propertyValue == CpuComServiceConstants.TyrePressureUnit.BAR) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind.UNITS_PRESSURE,
                            VsmServiceConstants.TyrePressureUnitId.BAR);
                } else if (propertyValue == CpuComServiceConstants.TyrePressureUnit.PSI) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind.UNITS_PRESSURE,
                            VsmServiceConstants.TyrePressureUnitId.PSI);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "UNITS_PRESSURE :" + propertyValue);
                }
                break;

            case SysInterfaceConstant.Kind.UNITS_FUEL_CONSUMPTION:

                if (propertyValue == CpuComServiceConstants.ConsumptionUnit.KM_PER_LITRE) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .UNITS_FUEL_CONSUMPTION, VsmServiceConstants.ConsumptionUnitId
                            .KM_PER_LITRE);
                } else if (propertyValue == CpuComServiceConstants.ConsumptionUnit
                        .LITRES_PER_100KM) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .UNITS_FUEL_CONSUMPTION, VsmServiceConstants.ConsumptionUnitId
                            .LITRES_PER_100KM);
                } else if (propertyValue == CpuComServiceConstants.ConsumptionUnit
                        .MILES_PER_GALLON_UK) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .UNITS_FUEL_CONSUMPTION, VsmServiceConstants.ConsumptionUnitId
                            .MILES_PER_GALLON_UK);
                } else if (propertyValue == CpuComServiceConstants.ConsumptionUnit
                        .MILES_PER_GALLON_US) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .UNITS_FUEL_CONSUMPTION, VsmServiceConstants.ConsumptionUnitId
                            .MILES_PER_GALLON_US);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "UNITS_FUEL_CONSUMPTION :" + propertyValue);
                }
                break;
            default:
                break;

        }
        exitLog();
    }

    /**
     * @param settingId     : setting id.
     * @param propertyValue : property value.
     * @brief Method to get the vehicle service property constant for mirror feature.
     */

    private void getVehicleMirrorsConstantValue(int settingId, byte propertyValue) {

        entryLog();
        switch (settingId) {

            case SysInterfaceConstant.Kind.MIRROR_RAIN_SENSOR:

                if (propertyValue == CpuComServiceConstants.RainSensorLevel.ENABLE) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .MIRROR_RAIN_SENSOR, VsmServiceConstants.RainSensorLevelId
                            .ENABLE);

                } else if (propertyValue == CpuComServiceConstants.RainSensorLevel.NOT_ENABLE) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .MIRROR_RAIN_SENSOR, VsmServiceConstants.RainSensorLevelId
                            .NOT_ENABLE);

                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "MIRROR_RAIN_SENSOR :" + propertyValue);
                }
                break;

            default:
                break;

        }
        exitLog();
    }

    /**
     * @param settingId     : setting id.
     * @param propertyValue : property value.
     * @brief Method to get the vehicle service property constant for door and lock feature.
     */
    private void getVehicleDoorConstantValue(int settingId, byte propertyValue) {

        entryLog();
        switch (settingId) {

            case SysInterfaceConstant.Kind.DOORS_SOUND_HORN_WITH_LOCK:

                if (propertyValue == CpuComServiceConstants.SoundHornLock.OFF) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .DOORS_SOUND_HORN_WITH_LOCK, VsmServiceConstants.SoundHornLockId
                            .OFF);
                } else if (propertyValue == CpuComServiceConstants.SoundHornLock.FIRST_PRESS) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .DOORS_SOUND_HORN_WITH_LOCK, VsmServiceConstants.SoundHornLockId
                            .FIRST_PRESS);
                } else if (propertyValue == CpuComServiceConstants.SoundHornLock.SECOND_PRESS) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .DOORS_SOUND_HORN_WITH_LOCK, VsmServiceConstants.SoundHornLockId
                            .SECOND_PRESS);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "DOORS_SOUND_HORN_WITH_LOCK :" + propertyValue);
                }
                break;

            case SysInterfaceConstant.Kind.DOORS_AUTO_UNLOCK_ON_EXIT:

                if (propertyValue == CpuComServiceConstants.AutoUnlockDoorExit.ENABLE) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .DOORS_AUTO_UNLOCK_ON_EXIT, VsmServiceConstants.AutoUnlockDoorExitId
                            .ENABLE);
                } else if (propertyValue == CpuComServiceConstants.AutoUnlockDoorExit.NOT_ENABLE) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .DOORS_AUTO_UNLOCK_ON_EXIT, VsmServiceConstants
                            .AutoUnlockDoorExitId.NOT_ENABLE);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "DOORS_AUTO_UNLOCK_ON_EXIT :" + propertyValue);
                }
                break;

            case SysInterfaceConstant.Kind.DOORS_AUTO_DOOR_LOCKS:

                if (propertyValue == CpuComServiceConstants.SpeedLockDoorEnable.ENABLE) {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .DOORS_AUTO_DOOR_LOCKS, VsmServiceConstants.SpeedLockDoorEnableId
                            .ENABLE);
                } else if (propertyValue == CpuComServiceConstants.AutoUnlockDoorExit.NOT_ENABLE) {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .DOORS_AUTO_DOOR_LOCKS, VsmServiceConstants.SpeedLockDoorEnableId
                            .NOT_ENABLE);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "DOORS_AUTO_DOOR_LOCKS :" + propertyValue);
                }
                break;

            case SysInterfaceConstant.Kind.DOORS_FLASH_LIGHTS_WITH_LOCK:

                if (propertyValue == CpuComServiceConstants.FlashLightWLock.OFF) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .DOORS_FLASH_LIGHTS_WITH_LOCK, VsmServiceConstants.FlashLightWLockId
                            .OFF);
                } else if (propertyValue == CpuComServiceConstants.FlashLightWLock.ON) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .DOORS_FLASH_LIGHTS_WITH_LOCK, VsmServiceConstants.FlashLightWLockId
                            .ON);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "DOORS_FLASH_LIGHTS_WITH_LOCK :" + propertyValue);
                }
                break;

            case SysInterfaceConstant.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START:
                if (propertyValue == CpuComServiceConstants.SoundHornRemoteStart.OFF) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .DOORS_SOUND_HORN_WITH_REMOTE_START, VsmServiceConstants
                            .SoundHornRemoteStartId.OFF);
                } else if (propertyValue == CpuComServiceConstants.SoundHornRemoteStart.ON) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .DOORS_SOUND_HORN_WITH_REMOTE_START, VsmServiceConstants
                            .SoundHornRemoteStartId.ON);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "DOORS_SOUND_HORN_WITH_REMOTE_START :" + propertyValue);
                }
                break;

            case SysInterfaceConstant.Kind.DOORS_PASSIVE_ENTRY:

                if (propertyValue == CpuComServiceConstants.PassiveEntry.OFF) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .DOORS_PASSIVE_ENTRY, VsmServiceConstants.PassiveEntryId.OFF);
                } else if (propertyValue == CpuComServiceConstants.PassiveEntry.ON) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .DOORS_PASSIVE_ENTRY, VsmServiceConstants.PassiveEntryId.ON);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "DOORS_PASSIVE_ENTRY :" + propertyValue);
                }
                break;

            case SysInterfaceConstant.Kind.DOORS_REMOTE_DOOR_UNLOCK:
                if (propertyValue == CpuComServiceConstants.RemoteDoorUnlock.ALL) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .DOORS_REMOTE_DOOR_UNLOCK, VsmServiceConstants.RemoteDoorUnlockId
                            .ALL);
                } else if (propertyValue == CpuComServiceConstants.RemoteDoorUnlock.DRIVER) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .DOORS_REMOTE_DOOR_UNLOCK, VsmServiceConstants.RemoteDoorUnlockId
                            .DRIVER);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "DOORS_REMOTE_DOOR_UNLOCK :" + propertyValue);
                }
                break;

            default:
                break;

        }
        exitLog();
    }

    /**
     * @param settingId     : setting id.
     * @param propertyValue : property value.
     * @brief Method to get the vehicle service property constant for safety feature.
     */

    private void getVehicleSafetyConstantValue(int settingId, byte propertyValue) {
        entryLog();

        switch (settingId) {
            case SysInterfaceConstant.Kind.SAFETY_SIDE_DISTANCE_WARNING:

                if (propertyValue == CpuComServiceConstants.Sdw.OFF) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .SAFETY_SIDE_DISTANCE_WARNING, VsmServiceConstants.SdwId.OFF);
                } else if (propertyValue == CpuComServiceConstants.Sdw.SOUND) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .SAFETY_SIDE_DISTANCE_WARNING, VsmServiceConstants.SdwId.SOUND);
                } else if (propertyValue == CpuComServiceConstants.Sdw.SOUND_DSPLAY) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .SAFETY_SIDE_DISTANCE_WARNING, VsmServiceConstants.SdwId
                            .SOUND_DSPLAY);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "SAFETY_SIDE_DISTANCE_WARNING :" + propertyValue);
                }
                break;

            case SysInterfaceConstant.Kind.SDW_SETTING:

                if (propertyValue == CpuComServiceConstants.Sdw.OFF) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .SDW_SETTING, VsmServiceConstants.SdwId.OFF);
                } else if (propertyValue == CpuComServiceConstants.Sdw.SOUND) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .SDW_SETTING, VsmServiceConstants.SdwId.SOUND);
                } else if (propertyValue == CpuComServiceConstants.Sdw.SOUND_DSPLAY) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .SDW_SETTING, VsmServiceConstants.SdwId
                            .SOUND_DSPLAY);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "SDW_SETTING :" + propertyValue);
                }
                break;

            case SysInterfaceConstant.Kind.SAFETY_BLIND_SPOT_ALERT:

                if (propertyValue == CpuComServiceConstants.BsdEnable.NOT_ENABLE) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .SAFETY_BLIND_SPOT_ALERT, VsmServiceConstants.BsdEnableId
                            .NOT_ENABLE);
                } else if (propertyValue == CpuComServiceConstants.BsdEnable.ENABLE_LED_CHIME) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .SAFETY_BLIND_SPOT_ALERT, VsmServiceConstants.BsdEnableId
                            .ENABLE_LED_CHIME);
                } else if (propertyValue == CpuComServiceConstants.BsdEnable.ENABLE_LED) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .SAFETY_BLIND_SPOT_ALERT, VsmServiceConstants.BsdEnableId
                            .ENABLE_LED);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "SAFETY_BLIND_SPOT_ALERT :" + propertyValue);
                }
                break;

            case SysInterfaceConstant.Kind.SAFETY_LANE_SENSE_WARNING:

                if (propertyValue == CpuComServiceConstants.LdwSensibility.EARLY) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .SAFETY_LANE_SENSE_WARNING, VsmServiceConstants.LdwSensibilityId
                            .EARLY);
                } else if (propertyValue == CpuComServiceConstants.LdwSensibility.MEDIUM) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .SAFETY_LANE_SENSE_WARNING, VsmServiceConstants.LdwSensibilityId
                            .MEDIUM);
                } else if (propertyValue == CpuComServiceConstants.LdwSensibility.LATE) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .SAFETY_LANE_SENSE_WARNING, VsmServiceConstants.LdwSensibilityId
                            .LATE);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "SAFETY_LANE_SENSE_WARNING :" + propertyValue);
                }
                break;


            case SysInterfaceConstant.Kind.PAM_ALERT_MODE:

                if (propertyValue == CpuComServiceConstants.PamAlertMode.SOUND) {
                    mPropertyValueMap.put(settingId, SystemSettingServiceConstant.PamAlertModeWl.WARNING_BRAKE);
                } else if (propertyValue == CpuComServiceConstants.PamAlertMode.OFF) {
                    mPropertyValueMap.put(settingId, SystemSettingServiceConstant.PamAlertModeWl.WARNING);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "setPamAlertVolume,  settingValue: " + propertyValue);
                }
                break;

            case SysInterfaceConstant.Kind.PAM_ALERT_SOUND_DISPLAY_MODE:

                if (propertyValue == CpuComServiceConstants.PamAlertMode.SOUND) {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind.PAM_ALERT_SOUND_DISPLAY_MODE,
                            SystemSettingServiceConstant.PamAlertModeWl.WARNING);
                } else if (propertyValue == CpuComServiceConstants.PamAlertMode.SOUND_DISPLAY) {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind.PAM_ALERT_SOUND_DISPLAY_MODE,
                            SystemSettingServiceConstant.PamAlertModeWl.WARNING_BRAKE);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "setPamAlertVolume,  PAM_ALERT_SOUND_DISPLAY_MODE: " + propertyValue);
                }
                break;

            case SysInterfaceConstant.Kind.PAM_ALERT_FRONT_VOLUME:
                if (propertyValue == CpuComServiceConstants.PamAlertVolumeFront.LOW) {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .PAM_ALERT_FRONT_VOLUME, VsmServiceConstants.PamAlertVolumeFrontId
                            .LOW);
                } else if (propertyValue == CpuComServiceConstants.PamAlertVolumeFront.MED) {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .PAM_ALERT_FRONT_VOLUME, VsmServiceConstants.PamAlertVolumeFrontId
                            .MED);
                } else if (propertyValue == CpuComServiceConstants.PamAlertVolumeFront.HIGH) {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .PAM_ALERT_FRONT_VOLUME, VsmServiceConstants.PamAlertVolumeFrontId
                            .HIGH);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "PAM_ALERT_FRONT_VOLUME :" + propertyValue);
                }
                break;

            case SysInterfaceConstant.Kind.PAM_ALERT_REAR_VOLUME:
                if (propertyValue == CpuComServiceConstants.PamAlertVolumeRear.LOW) {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .PAM_ALERT_REAR_VOLUME, VsmServiceConstants.PamAlertVolumeRearId.LOW);
                } else if (propertyValue == CpuComServiceConstants.PamAlertVolumeRear.MED) {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .PAM_ALERT_REAR_VOLUME, VsmServiceConstants.PamAlertVolumeRearId.MED);
                } else if (propertyValue == CpuComServiceConstants.PamAlertVolumeRear.HIGH) {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .PAM_ALERT_REAR_VOLUME, VsmServiceConstants.PamAlertVolumeRearId.HIGH);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "PAM_ALERT_REAR_VOLUME :" + propertyValue);
                }
                break;

            case SysInterfaceConstant.Kind.SAFETY_LANE_SENSE_STRENGTH:

                if (propertyValue == CpuComServiceConstants.LdwIntensity.MEDIUM) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .SAFETY_LANE_SENSE_STRENGTH, VsmServiceConstants.LdwIntensityId
                            .MEDIUM);
                } else if (propertyValue == CpuComServiceConstants.LdwIntensity.HIGH) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .SAFETY_LANE_SENSE_STRENGTH, VsmServiceConstants.LdwIntensityId
                            .HIGH);
                } else if (propertyValue == CpuComServiceConstants.LdwIntensity.LOW) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .SAFETY_LANE_SENSE_STRENGTH, VsmServiceConstants.LdwIntensityId
                            .LOW);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "SAFETY_LANE_SENSE_STRENGTH :" + propertyValue);
                }
                break;

            case SysInterfaceConstant.Kind.SAFETY_CHIME_VOLUME:

                if (propertyValue == CpuComServiceConstants.SdwChimeVolume.MEDIUM) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .SAFETY_CHIME_VOLUME, VsmServiceConstants.SdwChimeVolumeId.MEDIUM);
                } else if (propertyValue == CpuComServiceConstants.SdwChimeVolume.HIGH) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .SAFETY_CHIME_VOLUME, VsmServiceConstants.SdwChimeVolumeId.HIGH);
                } else if (propertyValue == CpuComServiceConstants.SdwChimeVolume.LOW) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .SAFETY_CHIME_VOLUME, VsmServiceConstants.SdwChimeVolumeId.LOW);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "SAFETY_CHIME_VOLUME :" + propertyValue);
                }
                break;

            case SysInterfaceConstant.Kind.SDW_CHIME_VOLUME:

                if (propertyValue == CpuComServiceConstants.SdwChimeVolume.MEDIUM) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .SDW_CHIME_VOLUME, VsmServiceConstants.SdwChimeVolumeId.MEDIUM);
                } else if (propertyValue == CpuComServiceConstants.SdwChimeVolume.HIGH) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .SDW_CHIME_VOLUME, VsmServiceConstants.SdwChimeVolumeId.HIGH);
                } else if (propertyValue == CpuComServiceConstants.SdwChimeVolume.LOW) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .SDW_CHIME_VOLUME, VsmServiceConstants.SdwChimeVolumeId.LOW);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "SDW_CHIME_VOLUME :" + propertyValue);
                }
                break;

            default:
                break;


        }
        exitLog();
    }

    /**
     * @param settingId     : setting id.
     * @param propertyValue : property value.
     * @brief Method to get the vehicle service property constant for language feature.
     */

    public int getVehicleLanguageConstantValue(int settingId, byte propertyValue) {

        entryLog();
        int selectedLanguageId = CpuComServiceConstants.Language.DEFAULT;
        int propertValInt = propertyValue;
        if (isPNetArchitecture()) {
            propertyValue = (byte) getPnetToWlLanguageMapping(propertValInt);
        }
        switch (propertyValue) {

            case CpuComServiceConstants.Language.ENGLISH:
                if (!isPNetArchitecture()) {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .LANGUAGE, SysInterfaceConstant.LanguageId.ENGLISH);
                    selectedLanguageId = SysInterfaceConstant.LanguageId.ENGLISH;
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "propertValInt " + propertValInt);
                }
                break;

            case CpuComServiceConstants.Language.ITALIAN:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.ITALIAN);
                selectedLanguageId = SysInterfaceConstant.LanguageId.ITALIAN;
                break;

            case CpuComServiceConstants.Language.DEUTSCH:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.DEUTSCH);
                selectedLanguageId = SysInterfaceConstant.LanguageId.DEUTSCH;
                break;

            case CpuComServiceConstants.Language.ESPANOL:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.ESPANOL);
                selectedLanguageId = SysInterfaceConstant.LanguageId.ESPANOL;
                break;

            case CpuComServiceConstants.Language.FRANCAIS:

                mPropertyValueMap.put(SysInterfaceConstant.Kind.LANGUAGE,
                        SysInterfaceConstant.LanguageId.FRANCAIS);
                selectedLanguageId = SysInterfaceConstant.LanguageId.FRANCAIS;

                break;

            case CpuComServiceConstants.Language.PORTUGUES:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.PORTUGUES);
                selectedLanguageId = SysInterfaceConstant.LanguageId.PORTUGUES;
                break;

            case CpuComServiceConstants.Language.POLISH:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.POLISH);
                selectedLanguageId = SysInterfaceConstant.LanguageId.POLISH;
                break;

            case CpuComServiceConstants.Language.DUTCH:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.DUTCH);
                selectedLanguageId = SysInterfaceConstant.LanguageId.DUTCH;
                break;

            case CpuComServiceConstants.Language.BRAZILIAN:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.BRAZILIAN);
                selectedLanguageId = SysInterfaceConstant.LanguageId.BRAZILIAN;
                break;

            case CpuComServiceConstants.Language.TURKISH:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.TURKISH);
                selectedLanguageId = SysInterfaceConstant.LanguageId.TURKISH;
                break;

            case CpuComServiceConstants.Language.MEXICAN:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.MEXICAN);
                selectedLanguageId = SysInterfaceConstant.LanguageId.MEXICAN;
                break;

            case CpuComServiceConstants.Language.ENGLISH_US:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.ENGLISH_US);
                selectedLanguageId = SysInterfaceConstant.LanguageId.ENGLISH_US;
                break;

            case CpuComServiceConstants.Language.CANADIAN:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.CANADIAN);
                selectedLanguageId = SysInterfaceConstant.LanguageId.CANADIAN;
                break;

            case CpuComServiceConstants.Language.RUSSIAN:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.RUSSIAN);
                selectedLanguageId = SysInterfaceConstant.LanguageId.RUSSIAN;
                break;

            case CpuComServiceConstants.Language.CHINESE:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.CHINESE);
                selectedLanguageId = SysInterfaceConstant.LanguageId.CHINESE;
                break;

            case CpuComServiceConstants.Language.JAPANESE:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.JAPANESE);
                selectedLanguageId = SysInterfaceConstant.LanguageId.JAPANESE;
                break;

            case CpuComServiceConstants.Language.KOREAN:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.KOREAN);
                selectedLanguageId = SysInterfaceConstant.LanguageId.KOREAN;
                break;

            case CpuComServiceConstants.Language.ARABIC:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.ARABIC);
                selectedLanguageId = SysInterfaceConstant.LanguageId.ARABIC;
                break;
            case CpuComServiceConstants.Language.CZECH:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.CZECH);
                selectedLanguageId = SysInterfaceConstant.LanguageId.CZECH;
                break;
            case CpuComServiceConstants.Language.SLOVAK:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.SLOVAK);
                selectedLanguageId = SysInterfaceConstant.LanguageId.SLOVAK;
                break;
            case CpuComServiceConstants.Language.HUNGARIAN:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.HUNGARIAN);
                selectedLanguageId = SysInterfaceConstant.LanguageId.HUNGARIAN;
                break;

            default:
                selectedLanguageId = -1;
                break;

        }
        exitLog();
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "getVehicleLanguageConstant_selectedLanguageId : " + selectedLanguageId);

        return selectedLanguageId;
    }

    /**
     * @param settingId     : setting id.
     * @param propertyValue : property value.
     * @brief Method to get the vehicle service property constant for language feature.
     */
    public int getVehicleLanguageConstantValueForConnectedProfile(int settingId, byte propertyValue) {

        entryLog();
        int selectedLanguageId = CpuComServiceConstants.Language.DEFAULT;
        int propertValInt = propertyValue;
        if (isPNetArchitecture()) {
            propertyValue = (byte) getPnetToWlLanguageMapping(propertValInt);
        }
        switch (propertyValue) {

            case CpuComServiceConstants.Language.ENGLISH:
                if (!isPNetArchitecture()) {
                    selectedLanguageId = SysInterfaceConstant.LanguageId.ENGLISH;
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "propertValInt " + propertValInt);
                }
                break;

            case CpuComServiceConstants.Language.ITALIAN:
                selectedLanguageId = SysInterfaceConstant.LanguageId.ITALIAN;
                break;

            case CpuComServiceConstants.Language.DEUTSCH:
                selectedLanguageId = SysInterfaceConstant.LanguageId.DEUTSCH;
                break;

            case CpuComServiceConstants.Language.ESPANOL:
                selectedLanguageId = SysInterfaceConstant.LanguageId.ESPANOL;
                break;

            case CpuComServiceConstants.Language.FRANCAIS:
                selectedLanguageId = SysInterfaceConstant.LanguageId.FRANCAIS;
                break;

            case CpuComServiceConstants.Language.PORTUGUES:
                selectedLanguageId = SysInterfaceConstant.LanguageId.PORTUGUES;
                break;

            case CpuComServiceConstants.Language.POLISH:
                selectedLanguageId = SysInterfaceConstant.LanguageId.POLISH;
                break;

            case CpuComServiceConstants.Language.DUTCH:
                selectedLanguageId = SysInterfaceConstant.LanguageId.DUTCH;
                break;

            case CpuComServiceConstants.Language.BRAZILIAN:
                selectedLanguageId = SysInterfaceConstant.LanguageId.BRAZILIAN;
                break;

            case CpuComServiceConstants.Language.TURKISH:
                selectedLanguageId = SysInterfaceConstant.LanguageId.TURKISH;
                break;

            case CpuComServiceConstants.Language.MEXICAN:
                selectedLanguageId = SysInterfaceConstant.LanguageId.MEXICAN;
                break;

            case CpuComServiceConstants.Language.ENGLISH_US:
                selectedLanguageId = SysInterfaceConstant.LanguageId.ENGLISH_US;
                break;

            case CpuComServiceConstants.Language.CANADIAN:
                selectedLanguageId = SysInterfaceConstant.LanguageId.CANADIAN;
                break;

            case CpuComServiceConstants.Language.RUSSIAN:
                selectedLanguageId = SysInterfaceConstant.LanguageId.RUSSIAN;
                break;

            case CpuComServiceConstants.Language.CHINESE:
                selectedLanguageId = SysInterfaceConstant.LanguageId.CHINESE;
                break;

            case CpuComServiceConstants.Language.JAPANESE:
                selectedLanguageId = SysInterfaceConstant.LanguageId.JAPANESE;
                break;

            case CpuComServiceConstants.Language.KOREAN:
                selectedLanguageId = SysInterfaceConstant.LanguageId.KOREAN;
                break;

            case CpuComServiceConstants.Language.ARABIC:
                selectedLanguageId = SysInterfaceConstant.LanguageId.ARABIC;
                break;
            case CpuComServiceConstants.Language.CZECH:
                selectedLanguageId = SysInterfaceConstant.LanguageId.CZECH;
                break;
            case CpuComServiceConstants.Language.SLOVAK:
                selectedLanguageId = SysInterfaceConstant.LanguageId.SLOVAK;
                break;
            case CpuComServiceConstants.Language.HUNGARIAN:
                selectedLanguageId = SysInterfaceConstant.LanguageId.HUNGARIAN;
                break;
            default:
                selectedLanguageId = -1;
                break;
        }
        exitLog();
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "getVehicleLanguageConstant_selectedLanguageId : " + selectedLanguageId);

        return selectedLanguageId;
    }

    /**
     * @param settingId : settingId
     * @param propertyValue : propertyValue
     * @return selectedLanguageId
     * @brief Method to get vehicle language value from profile.
     */
    public int getVehicleLanguageConstantValueFromProfile(int settingId, byte propertyValue) {

        entryLog();
        int selectedLanguageId;
        int propertValInt = propertyValue;

        if (isPNetArchitecture()) {
            propertyValue = (byte) getDefaultLanguageToPnet(propertValInt);
        }
        switch (propertyValue) {

            case CpuComServiceConstants.LanguageGwcI3.ENGLISH:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.ENGLISH_US);
                selectedLanguageId = SysInterfaceConstant.LanguageId.ENGLISH_US;
                break;

            case CpuComServiceConstants.LanguageGwcI3.ITALIAN:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.ITALIAN);
                selectedLanguageId = SysInterfaceConstant.LanguageId.ITALIAN;
                break;

            case CpuComServiceConstants.LanguageGwcI3.GERMAN:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.DEUTSCH);
                selectedLanguageId = SysInterfaceConstant.LanguageId.DEUTSCH;
                break;

            case CpuComServiceConstants.LanguageGwcI3.SPANISH:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.ESPANOL);
                selectedLanguageId = SysInterfaceConstant.LanguageId.ESPANOL;
                break;

            case CpuComServiceConstants.LanguageGwcI3.FRENCH:

                mPropertyValueMap.put(SysInterfaceConstant.Kind.LANGUAGE,
                        SysInterfaceConstant.LanguageId.FRANCAIS);
                selectedLanguageId = SysInterfaceConstant.LanguageId.FRANCAIS;

                break;

            case CpuComServiceConstants.LanguageGwcI3.PORTUGUESE:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.PORTUGUES);
                selectedLanguageId = SysInterfaceConstant.LanguageId.PORTUGUES;
                break;

            case CpuComServiceConstants.LanguageGwcI3.POLISH:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.POLISH);
                selectedLanguageId = SysInterfaceConstant.LanguageId.POLISH;
                break;

            case CpuComServiceConstants.LanguageGwcI3.DUTCH:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.DUTCH);
                selectedLanguageId = SysInterfaceConstant.LanguageId.DUTCH;
                break;

            case CpuComServiceConstants.LanguageGwcI3.BRAZILIAN:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.BRAZILIAN);
                selectedLanguageId = SysInterfaceConstant.LanguageId.BRAZILIAN;
                break;

            case CpuComServiceConstants.LanguageGwcI3.TURKISH:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.TURKISH);
                selectedLanguageId = SysInterfaceConstant.LanguageId.TURKISH;
                break;

            case CpuComServiceConstants.LanguageGwcI3.RUSSIAN:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.RUSSIAN);
                selectedLanguageId = SysInterfaceConstant.LanguageId.RUSSIAN;
                break;

            case CpuComServiceConstants.LanguageGwcI3.MANDARRIN_CHINESE:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.CHINESE);
                selectedLanguageId = SysInterfaceConstant.LanguageId.CHINESE;
                break;

            case CpuComServiceConstants.LanguageGwcI3.JAPANESE:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.JAPANESE);
                selectedLanguageId = SysInterfaceConstant.LanguageId.JAPANESE;
                break;

            case CpuComServiceConstants.LanguageGwcI3.KOREAN:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.KOREAN);
                selectedLanguageId = SysInterfaceConstant.LanguageId.KOREAN;
                break;

            case CpuComServiceConstants.LanguageGwcI3.ARABIC:

                mPropertyValueMap.put(SysInterfaceConstant.Kind
                        .LANGUAGE, SysInterfaceConstant.LanguageId.ARABIC);
                selectedLanguageId = SysInterfaceConstant.LanguageId.ARABIC;
                break;

            default:
                selectedLanguageId = -1;
                break;

        }
        exitLog();
        return selectedLanguageId;
    }


    /**
     * @param settingId     : setting id.
     * @param propertyValue : property value.
     * @brief Method to get the vehicle service property constant for mirror feature.
     */

    private void getClockAndDateConstantValue(int settingId, byte propertyValue) {

        entryLog();
        switch (settingId) {

            case SysInterfaceConstant.Kind.FORMAT_12_24:

                if (propertyValue == CpuComServiceConstants.HourMode.HOUR_12) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .FORMAT_12_24, VsmServiceConstants.HourModeId.HOUR_12);

                } else if (propertyValue == CpuComServiceConstants.HourMode.HOUR_24) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .FORMAT_12_24, VsmServiceConstants.HourModeId.HOUR_24);
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            default:
                break;

        }
        exitLog();
    }

    /**
     * @param settingId     : setting id.
     * @param propertyValue : property value.
     * @brief Method to get the vehicle service property constant for fuelsaver
     */

    private void getFuelSaverConstantValue(int settingId, byte propertyValue) {
        if (isPNetArchitecture()) {
            if (settingId == VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER) {
                if (propertyValue == CpuComServiceConstants.FuelSaver.DISABLE) {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .FUEL_SAVER_DISPLAY_IN_CLUSTER, VsmServiceConstants.FuelSaver.DISABLE);
                } else if (propertyValue == CpuComServiceConstants.FuelSaver.ENABLE) {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .FUEL_SAVER_DISPLAY_IN_CLUSTER, VsmServiceConstants.FuelSaver.ENABLE);

                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
            }
        } else {
            if (isDT25()) {
                if (propertyValue == CpuComServiceConstants.FuelSaver.DISABLE) {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .FUEL_SAVER_DISPLAY_IN_CLUSTER, VsmServiceConstants.FuelSaver.DISABLE);
                } else if (propertyValue == CpuComServiceConstants.FuelSaver.ENABLE) {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .FUEL_SAVER_DISPLAY_IN_CLUSTER, VsmServiceConstants.FuelSaver.ENABLE);

                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
            }
        }
    }


    /**
     * @param settingId     : setting id.
     * @param propertyValue : property value.
     * @brief Method to get the vehicle service property constant for autoshow off feature.
     */

    private void getDisplayConstantValue(int settingId, byte propertyValue) {

        entryLog();
        switch (settingId) {
            case SysInterfaceConstant.Kind.DISPLAY_AUTOSHOW_OFF:

                if (propertyValue == CpuComServiceConstants.AutoShowOff.OFF) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .DISPLAY_AUTOSHOW_OFF, VsmServiceConstants.DisplayAutoShowOff
                            .OFF);
                } else if (propertyValue == CpuComServiceConstants.AutoShowOff.FORWARD_FACING_CAM) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .DISPLAY_AUTOSHOW_OFF, VsmServiceConstants.DisplayAutoShowOff
                            .FORWARD_FACING_CAM);
                } else if (propertyValue == CpuComServiceConstants.AutoShowOff.NONE) {

                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .DISPLAY_AUTOSHOW_OFF, VsmServiceConstants.DisplayAutoShowOff
                            .NONE);
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }

                break;

            default:
                break;

        }
        exitLog();
    }


    /**
     * @param settingId    : setting id.
     * @param settingValue : property value.
     * @return byte:byte value as per setting id
     * @brief Method to get the cpucom service property constant for light feature.
     */

    private byte getCpuComKeySenseConstantValue(int settingId, int settingValue) {
        entryLog();
        byte value = SysInterfaceConstant.Kind.SETTINGS_SNA;

        switch (settingId) {
            case SysInterfaceConstant.Kind.KEY_SENSE_PAM_ALERT_MODE:

                if (settingValue == SystemSettingServiceConstant.PamAlertModeWl.WARNING) {
                    value = CpuComServiceConstants.PamAlertVolumeFront.LOW;

                } else if (settingValue == SystemSettingServiceConstant.PamAlertModeWl.WARNING_BRAKE) {
                    value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;

                } else {
                    TraceLog.log(Log.INFO, "KEY_SENSE_PAM_ALERT_MODE", "PAM_ALERT_MODE, VALUE :" + value);
                }

                break;
            case SysInterfaceConstant.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND:
                if (settingValue == SystemSettingServiceConstant.PamAlertMode.SOUND) {
                    value = CpuComServiceConstants.PamAlertMode.SOUND;
                } else if (settingValue == SystemSettingServiceConstant.PamAlertMode.SOUND_DISPLAY) {
                    value = CpuComServiceConstants.PamAlertMode.SOUND_DISPLAY;
                } else {
                    TraceLog.log(Log.INFO, "KEY_SENSE_PAM_ALERT_MODE_SOUND",
                            "KEY_SENSE_PAM_ALERT_MODE_SOUND, VALUE :" + value);
                }

                break;

            case SysInterfaceConstant.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME:

                if (settingValue == VsmServiceConstants.PamAlertVolumeFrontId.LOW) {
                    value = CpuComServiceConstants.PamAlertVolumeFront.LOW;
                } else if (settingValue == VsmServiceConstants.PamAlertVolumeFrontId.MED) {

                    value = CpuComServiceConstants.PamAlertVolumeFront.MED;
                } else if (settingValue == VsmServiceConstants.PamAlertVolumeFrontId.HIGH) {

                    value = CpuComServiceConstants.PamAlertVolumeFront.HIGH;
                } else {
                    TraceLog.log(Log.INFO, "KEY_SENSE_PAM_ALERT_FRONT_VOLUME",
                            "PAM_ALERT_FRONT_VOLUME, VALUE :" + value);
                }
                break;

            case SysInterfaceConstant.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME:
                if (settingValue == VsmServiceConstants.PamAlertVolumeRearId.LOW) {

                    value = CpuComServiceConstants.PamAlertVolumeRear.LOW;
                } else if (settingValue == VsmServiceConstants.PamAlertVolumeRearId.MED) {

                    value = CpuComServiceConstants.PamAlertVolumeRear.MED;
                } else if (settingValue == VsmServiceConstants.PamAlertVolumeRearId.HIGH) {
                    value = CpuComServiceConstants.PamAlertVolumeRear.HIGH;
                } else {
                    TraceLog.log(Log.INFO, "PAM", "PAM_ALERT_REAR_VOLUME, VALUE :" + value);
                }
                break;

            default:
                TraceLog.log(Log.INFO, "PAM", "PAM_ALERT_REAR_VOLUME, VALUE :" + settingId);
                break;
        }
        exitLog();
        return value;
    }


    /**
     * @param settingId    : setting id.
     * @param settingValue : property value.
     * @return byte:byte value as per setting id
     * @brief Method to get the cpucom service property constant for light feature.
     */

    private byte getCpuComLightConstantValue(int settingId, int settingValue) {

        entryLog();
        byte value = SysInterfaceConstant.Kind.SETTINGS_SNA;
        switch (settingId) {

            case SysInterfaceConstant.Kind.LIGHT_CORNERING_LIGHTS:

                if (settingValue == VsmServiceConstants.CorneringEnableId.TRUE) {

                    value = CpuComServiceConstants.CorneringEnable.TRUE;
                } else if (settingValue == VsmServiceConstants.CorneringEnableId.FALSE) {
                    value = CpuComServiceConstants.CorneringEnable.FALSE;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            case SysInterfaceConstant.Kind.LIGHT_HEADLIGHT_SENSITIVITY:

                if (settingValue == VsmServiceConstants.ExternalLightSensorLevelId.LEVEL_0) {

                    value = CpuComServiceConstants.ExternalLightSensorLevel.LEVEL_0;
                } else if (settingValue == VsmServiceConstants.ExternalLightSensorLevelId
                        .LEVEL_1) {

                    value = CpuComServiceConstants.ExternalLightSensorLevel.LEVEL_1;
                } else if (settingValue == VsmServiceConstants.ExternalLightSensorLevelId
                        .LEVEL_2) {

                    value = CpuComServiceConstants.ExternalLightSensorLevel.LEVEL_2;
                } else if (settingValue == VsmServiceConstants.ExternalLightSensorLevelId
                        .LEVEL_3) {

                    value = CpuComServiceConstants.ExternalLightSensorLevel.LEVEL_3;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            case SysInterfaceConstant.Kind.LIGHT_HEADLIGHT_OFF_DELAY:

                if (settingValue == VsmServiceConstants.HeadlightsOffDelayId.ZERO_SEC) {

                    value = CpuComServiceConstants.HeadlightsOffDelay.ZERO_SEC;
                } else if (settingValue == VsmServiceConstants.HeadlightsOffDelayId
                        .THIRTY_SEC) {

                    value = CpuComServiceConstants.HeadlightsOffDelay.THIRTY_SEC;
                } else if (settingValue == VsmServiceConstants.HeadlightsOffDelayId
                        .SIXTY_SEC) {

                    value = CpuComServiceConstants.HeadlightsOffDelay.SIXTY_SEC;
                } else if (settingValue == VsmServiceConstants.HeadlightsOffDelayId
                        .NINTY_SEC) {

                    value = CpuComServiceConstants.HeadlightsOffDelay.NINTY_SEC;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            case SysInterfaceConstant.Kind.LIGHT_GREETING_LIGHTS:

                if (settingValue == VsmServiceConstants.GreetingLightsEnableId.FALSE) {

                    value = CpuComServiceConstants.GreetingLightsEnable.FALSE;
                } else if (settingValue == VsmServiceConstants.GreetingLightsEnableId.TRUE) {

                    value = CpuComServiceConstants.GreetingLightsEnable.TRUE;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            case SysInterfaceConstant.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS:

                if (settingValue == VsmServiceConstants.AutoHighBeamEnableId.ENABLE) {

                    value = CpuComServiceConstants.AutoHighBeamEnable.ENABLE;
                } else if (settingValue == VsmServiceConstants.AutoHighBeamEnableId
                        .NOT_ENABLE) {

                    value = CpuComServiceConstants.AutoHighBeamEnable.NOT_ENABLE;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            case SysInterfaceConstant.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS:

                if (settingValue == VsmServiceConstants.DrlEnableId.FALSE) {

                    value = CpuComServiceConstants.DrlEnable.FALSE;
                } else if (settingValue == VsmServiceConstants.DrlEnableId.TRUE) {

                    value = CpuComServiceConstants.DrlEnable.TRUE;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            case SysInterfaceConstant.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING:

                if (settingValue == VsmServiceConstants.AmbientLightingLevelId.LEVEL_1) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_1;
                } else if (settingValue == VsmServiceConstants.AmbientLightingLevelId.LEVEL_2) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_2;
                } else if (settingValue == VsmServiceConstants.AmbientLightingLevelId.LEVEL_3) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_3;
                } else if (settingValue == VsmServiceConstants.AmbientLightingLevelId.LEVEL_4) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_4;
                } else if (settingValue == VsmServiceConstants.AmbientLightingLevelId.LEVEL_5) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_5;
                } else if (settingValue == VsmServiceConstants.AmbientLightingLevelId.LEVEL_6) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_6;
                } else if (settingValue == VsmServiceConstants.AmbientLightingLevelId.LEVEL_7) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_7;
                } else if (settingValue == VsmServiceConstants.AmbientLightingLevelId.LEVEL_8) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_8;
                } else if (settingValue == VsmServiceConstants.AmbientLightingLevelId.LEVEL_9) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_9;
                } else if (settingValue == VsmServiceConstants.AmbientLightingLevelId
                        .LEVEL_10) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_10;
                } else if (settingValue == VsmServiceConstants.AmbientLightingLevelId
                        .LEVEL_11) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_11;
                } else if (settingValue == VsmServiceConstants.AmbientLightingLevelId
                        .LEVEL_12) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_12;
                } else if (settingValue == VsmServiceConstants.AmbientLightingLevelId
                        .LEVEL_13) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_13;
                } else if (settingValue == VsmServiceConstants.AmbientLightingLevelId
                        .LEVEL_14) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_14;
                } else if (settingValue == VsmServiceConstants.AmbientLightingLevelId
                        .LEVEL_15) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_15;
                } else if (settingValue == VsmServiceConstants.AmbientLightingLevelId
                        .LEVEL_16) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_16;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            default:
                value = SysInterfaceConstant.Kind.SETTINGS_SNA;
                break;
        }
        exitLog();
        return value;
    }

    /**
     * @param settingId    : setting id.
     * @param settingValue : property value.
     * @return byte:byte value as per setting id
     * @brief Method to get the cpucom service property constant for unit feature.
     */

    private byte getCpuComUnitConstantValue(int settingId, int settingValue) {

        entryLog();
        byte value = SysInterfaceConstant.Kind.SETTINGS_SNA;
        switch (settingId) {

            case SysInterfaceConstant.Kind.UNITS_DISTANCE:

                if (settingValue == VsmServiceConstants.DistanceUnitId.KM) {

                    value = CpuComServiceConstants.DistanceUnit.KM;
                } else if (settingValue == VsmServiceConstants.DistanceUnitId.MILES) {

                    value = CpuComServiceConstants.DistanceUnit.MILES;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            case SysInterfaceConstant.Kind.UNITS_TEMPERATURE:

                if (settingValue == VsmServiceConstants.TemperatureUnitId.CELSIUS) {

                    value = CpuComServiceConstants.TemperatureUnit.CELSIUS;
                } else if (settingValue == VsmServiceConstants.TemperatureUnitId.FAHRENHEIT) {

                    value = CpuComServiceConstants.TemperatureUnit.FAHRENHEIT;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            case SysInterfaceConstant.Kind.UNITS_PRESSURE:

                if (settingValue == VsmServiceConstants.TyrePressureUnitId.KPA) {

                    value = CpuComServiceConstants.TyrePressureUnit.KPA;
                } else if (settingValue == VsmServiceConstants.TyrePressureUnitId.BAR) {

                    value = CpuComServiceConstants.TyrePressureUnit.BAR;
                } else if (settingValue == VsmServiceConstants.TyrePressureUnitId.PSI) {

                    value = CpuComServiceConstants.TyrePressureUnit.PSI;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            case SysInterfaceConstant.Kind.UNITS_FUEL_CONSUMPTION:

                if (settingValue == VsmServiceConstants.ConsumptionUnitId.KM_PER_LITRE) {

                    value = CpuComServiceConstants.ConsumptionUnit.KM_PER_LITRE;
                } else if (settingValue == VsmServiceConstants.ConsumptionUnitId
                        .LITRES_PER_100KM) {

                    value = CpuComServiceConstants.ConsumptionUnit.LITRES_PER_100KM;
                } else if (settingValue == VsmServiceConstants.ConsumptionUnitId
                        .MILES_PER_GALLON_UK) {

                    value = CpuComServiceConstants.ConsumptionUnit.MILES_PER_GALLON_UK;
                } else if (settingValue == VsmServiceConstants.ConsumptionUnitId
                        .MILES_PER_GALLON_US) {

                    value = CpuComServiceConstants.ConsumptionUnit.MILES_PER_GALLON_US;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            default:
                value = SysInterfaceConstant.Kind.SETTINGS_SNA;
                break;
        }
        exitLog();
        return value;
    }

    /**
     * @param settingId    : setting id.
     * @param settingValue : property value.
     * @return byte : byte value as per setting id
     * @brief Method to get the cpucom service property constant for mirror feature.
     */

    private byte getCpuComMirrorConstantValue(int settingId, int settingValue) {

        entryLog();
        byte value = SysInterfaceConstant.Kind.SETTINGS_SNA;
        switch (settingId) {

            case SysInterfaceConstant.Kind.MIRROR_RAIN_SENSOR:
                if (settingValue == VsmServiceConstants.RainSensorLevelId.ENABLE) {

                    value = CpuComServiceConstants.RainSensorLevel.ENABLE;
                } else if (settingValue == VsmServiceConstants.RainSensorLevelId.NOT_ENABLE) {

                    value = CpuComServiceConstants.RainSensorLevel.NOT_ENABLE;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            default:
                value = SysInterfaceConstant.Kind.SETTINGS_SNA;
                break;
        }
        exitLog();
        return value;
    }

    /**
     * @param settingId    : setting id.
     * @param settingValue : property value.
     * @return byte : byte value as per setting id
     * @brief Method to get the cpucom service property constant for door and lock feature.
     */

    private byte getCpuComDoorConstantValue(int settingId, int settingValue) {

        entryLog();
        byte value = SysInterfaceConstant.Kind.SETTINGS_SNA;
        switch (settingId) {

            case SysInterfaceConstant.Kind.DOORS_SOUND_HORN_WITH_LOCK:
                if (settingValue == VsmServiceConstants.SoundHornLockId.OFF) {

                    value = CpuComServiceConstants.SoundHornLock.OFF;
                } else if (settingValue == VsmServiceConstants.SoundHornLockId.FIRST_PRESS) {

                    value = CpuComServiceConstants.SoundHornLock.FIRST_PRESS;
                } else if (settingValue == VsmServiceConstants.SoundHornLockId.SECOND_PRESS) {

                    value = CpuComServiceConstants.SoundHornLock.SECOND_PRESS;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            case SysInterfaceConstant.Kind.DOORS_AUTO_UNLOCK_ON_EXIT:

                if (settingValue == VsmServiceConstants.AutoUnlockDoorExitId.ENABLE) {

                    value = CpuComServiceConstants.AutoUnlockDoorExit.ENABLE;
                } else if (settingValue == VsmServiceConstants.AutoUnlockDoorExitId
                        .NOT_ENABLE) {

                    value = CpuComServiceConstants.AutoUnlockDoorExit.NOT_ENABLE;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            case SysInterfaceConstant.Kind.DOORS_AUTO_DOOR_LOCKS:

                if (settingValue == VsmServiceConstants.SpeedLockDoorEnableId.ENABLE) {

                    value = CpuComServiceConstants.SpeedLockDoorEnable.ENABLE;
                } else if (settingValue == VsmServiceConstants.SpeedLockDoorEnableId
                        .NOT_ENABLE) {

                    value = CpuComServiceConstants.SpeedLockDoorEnable.NOT_ENABLE;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            case SysInterfaceConstant.Kind.DOORS_FLASH_LIGHTS_WITH_LOCK:

                if (settingValue == VsmServiceConstants.FlashLightWLockId.OFF) {

                    value = CpuComServiceConstants.FlashLightWLock.OFF;
                } else if (settingValue == VsmServiceConstants.FlashLightWLockId.ON) {

                    value = CpuComServiceConstants.FlashLightWLock.ON;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            case SysInterfaceConstant.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START:

                if (settingValue == VsmServiceConstants.SoundHornRemoteStartId.OFF) {

                    value = CpuComServiceConstants.SoundHornRemoteStart.OFF;
                } else if (settingValue == VsmServiceConstants.SoundHornRemoteStartId.ON) {

                    value = CpuComServiceConstants.SoundHornRemoteStart.ON;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            case SysInterfaceConstant.Kind.DOORS_PASSIVE_ENTRY:

                if (settingValue == VsmServiceConstants.PassiveEntryId.OFF) {

                    value = CpuComServiceConstants.PassiveEntry.OFF;
                } else if (settingValue == VsmServiceConstants.PassiveEntryId.ON) {

                    value = CpuComServiceConstants.PassiveEntry.ON;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            case SysInterfaceConstant.Kind.DOORS_REMOTE_DOOR_UNLOCK:

                if (settingValue == VsmServiceConstants.RemoteDoorUnlockId.ALL) {

                    value = CpuComServiceConstants.RemoteDoorUnlock.ALL;
                } else if (settingValue == VsmServiceConstants.RemoteDoorUnlockId.DRIVER) {

                    value = CpuComServiceConstants.RemoteDoorUnlock.DRIVER;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            default:
                value = SysInterfaceConstant.Kind.SETTINGS_SNA;
                break;
        }
        exitLog();
        return value;
    }

    /**
     * @param settingId    : setting id.
     * @param settingValue : property value.
     * @return byte : byte value as per setting id
     * @brief Method to get the cpucom service property constant for safety feature.
     */

    private byte getCpuComSafetyConstantValue(int settingId, int settingValue) {

        entryLog();
        byte value = SysInterfaceConstant.Kind.SETTINGS_SNA;

        switch (settingId) {

            case SysInterfaceConstant.Kind.SAFETY_SIDE_DISTANCE_WARNING:
                if (settingValue == VsmServiceConstants.SdwId.OFF) {

                    value = CpuComServiceConstants.Sdw.OFF;
                } else if (settingValue == VsmServiceConstants.SdwId.SOUND) {

                    value = CpuComServiceConstants.Sdw.SOUND;
                } else if (settingValue == VsmServiceConstants.SdwId.SOUND_DSPLAY) {

                    value = CpuComServiceConstants.Sdw.SOUND_DSPLAY;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            case SysInterfaceConstant.Kind.SDW_SETTING:
                if (settingValue == VsmServiceConstants.SdwId.OFF) {

                    value = CpuComServiceConstants.Sdw.OFF;
                } else if (settingValue == VsmServiceConstants.SdwId.SOUND) {

                    value = CpuComServiceConstants.Sdw.SOUND;
                } else if (settingValue == VsmServiceConstants.SdwId.SOUND_DSPLAY) {

                    value = CpuComServiceConstants.Sdw.SOUND_DSPLAY;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            case SysInterfaceConstant.Kind.SAFETY_BLIND_SPOT_ALERT:

                if (settingValue == VsmServiceConstants.BsdEnableId.NOT_ENABLE) {

                    value = CpuComServiceConstants.BsdEnable.NOT_ENABLE;
                } else if (settingValue == VsmServiceConstants.BsdEnableId.ENABLE_LED) {

                    value = CpuComServiceConstants.BsdEnable.ENABLE_LED;
                } else if (settingValue == VsmServiceConstants.BsdEnableId.ENABLE_LED_CHIME) {

                    value = CpuComServiceConstants.BsdEnable.ENABLE_LED_CHIME;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            case SysInterfaceConstant.Kind.SAFETY_LANE_SENSE_WARNING:

                if (settingValue == VsmServiceConstants.LdwSensibilityId.EARLY) {

                    value = CpuComServiceConstants.LdwSensibility.EARLY;
                } else if (settingValue == VsmServiceConstants.LdwSensibilityId.MEDIUM) {

                    value = CpuComServiceConstants.LdwSensibility.MEDIUM;
                } else if (settingValue == VsmServiceConstants.LdwSensibilityId.LATE) {

                    value = CpuComServiceConstants.LdwSensibility.LATE;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            case SysInterfaceConstant.Kind.SAFETY_LANE_SENSE_STRENGTH:

                if (settingValue == VsmServiceConstants.LdwIntensityId.LOW) {

                    value = CpuComServiceConstants.LdwIntensity.LOW;
                } else if (settingValue == VsmServiceConstants.LdwIntensityId.MEDIUM) {

                    value = CpuComServiceConstants.LdwIntensity.MEDIUM;
                } else if (settingValue == VsmServiceConstants.LdwIntensityId.HIGH) {

                    value = CpuComServiceConstants.LdwIntensity.HIGH;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            case SysInterfaceConstant.Kind.PAM_ALERT_MODE:

                if (settingValue == SystemSettingServiceConstant.PamAlertModeWl.WARNING) {
                    value = CpuComServiceConstants.PamAlertVolumeFront.LOW;
                } else if (settingValue == SystemSettingServiceConstant.PamAlertModeWl.WARNING_BRAKE) {
                    value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                } else {
                    TraceLog.log(Log.INFO, "PAM", "PAM_ALERT_MODE, VALUE :" + value);
                }
                break;

            case SysInterfaceConstant.Kind.PAM_ALERT_SOUND_DISPLAY_MODE:

                if (settingValue == SystemSettingServiceConstant.PamAlertMode.SOUND) {
                    value = CpuComServiceConstants.PamAlertMode.SOUND;
                } else if (settingValue == SystemSettingServiceConstant.PamAlertMode.SOUND_DISPLAY) {
                    value = CpuComServiceConstants.PamAlertMode.SOUND_DISPLAY;
                } else {
                    TraceLog.log(Log.INFO, "PAM", "PAM_ALERT_SOUND_DISPLAY_MODE, settingValue :" + settingValue);
                }

                break;

            case SysInterfaceConstant.Kind.PAM_ALERT_FRONT_VOLUME:

                if (settingValue == VsmServiceConstants.PamAlertVolumeFrontId.LOW) {

                    value = CpuComServiceConstants.PamAlertVolumeFront.LOW;
                } else if (settingValue == VsmServiceConstants.PamAlertVolumeFrontId.MED) {

                    value = CpuComServiceConstants.PamAlertVolumeFront.MED;
                } else if (settingValue == VsmServiceConstants.PamAlertVolumeFrontId.HIGH) {

                    value = CpuComServiceConstants.PamAlertVolumeFront.HIGH;
                } else {
                    TraceLog.log(Log.INFO, "PAM", "PAM_ALERT_FRONT_VOLUME, VALUE :" + value);
                }
                break;

            case SysInterfaceConstant.Kind.PAM_ALERT_REAR_VOLUME:

                if (settingValue == VsmServiceConstants.PamAlertVolumeRearId.LOW) {

                    value = CpuComServiceConstants.PamAlertVolumeRear.LOW;
                } else if (settingValue == VsmServiceConstants.PamAlertVolumeRearId.MED) {

                    value = CpuComServiceConstants.PamAlertVolumeRear.MED;
                } else if (settingValue == VsmServiceConstants.PamAlertVolumeRearId.HIGH) {

                    value = CpuComServiceConstants.PamAlertVolumeRear.HIGH;
                } else {
                    TraceLog.log(Log.INFO, "PAM", "PAM_ALERT_REAR_VOLUME, VALUE :" + value);
                }
                break;

            case SysInterfaceConstant.Kind.SAFETY_CHIME_VOLUME:

                if (settingValue == VsmServiceConstants.SdwChimeVolumeId.LOW) {

                    value = CpuComServiceConstants.SdwChimeVolume.LOW;
                } else if (settingValue == VsmServiceConstants.SdwChimeVolumeId.MEDIUM) {

                    value = CpuComServiceConstants.SdwChimeVolume.MEDIUM;
                } else if (settingValue == VsmServiceConstants.SdwChimeVolumeId.HIGH) {

                    value = CpuComServiceConstants.SdwChimeVolume.HIGH;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            case SysInterfaceConstant.Kind.SDW_CHIME_VOLUME:

                if (settingValue == VsmServiceConstants.SdwChimeVolumeId.LOW) {

                    value = CpuComServiceConstants.SdwChimeVolume.LOW;
                } else if (settingValue == VsmServiceConstants.SdwChimeVolumeId.MEDIUM) {

                    value = CpuComServiceConstants.SdwChimeVolume.MEDIUM;
                } else if (settingValue == VsmServiceConstants.SdwChimeVolumeId.HIGH) {

                    value = CpuComServiceConstants.SdwChimeVolume.HIGH;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            default:
                value = SysInterfaceConstant.Kind.SETTINGS_SNA;
                break;
        }
        exitLog();
        return value;
    }

    /**
     * @param settingValue : property value.
     * @return byte : byte value as per setting id
     * @brief Method to get the cpucom service property constant for language feature.
     */

    private byte getCpuComLanguageConstantValue(int settingValue) {

        entryLog();
        byte value = CpuComServiceConstants.Language.ENGLISH_US;

        switch (settingValue) {

            case SysInterfaceConstant.LanguageId.ENGLISH:
                if (!isPNetArchitecture()) {
                    value = CpuComServiceConstants.Language.ENGLISH;
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "getCpuComLanguageConstantValue_settingValue " + settingValue);
                }
                break;

            case SysInterfaceConstant.LanguageId.ITALIAN:

                value = CpuComServiceConstants.Language.ITALIAN;
                break;

            case SysInterfaceConstant.LanguageId.DEUTSCH:

                value = CpuComServiceConstants.Language.DEUTSCH;
                break;

            case SysInterfaceConstant.LanguageId.ESPANOL:

                value = CpuComServiceConstants.Language.ESPANOL;
                break;

            case SysInterfaceConstant.LanguageId.FRANCAIS:

                value = CpuComServiceConstants.Language.FRANCAIS;
                break;

            case SysInterfaceConstant.LanguageId.PORTUGUES:

                value = CpuComServiceConstants.Language.PORTUGUES;
                break;

            case SysInterfaceConstant.LanguageId.POLISH:

                value = CpuComServiceConstants.Language.POLISH;
                break;

            case SysInterfaceConstant.LanguageId.DUTCH:

                value = CpuComServiceConstants.Language.DUTCH;
                break;

            case SysInterfaceConstant.LanguageId.BRAZILIAN:

                value = CpuComServiceConstants.Language.BRAZILIAN;
                break;

            case SysInterfaceConstant.LanguageId.TURKISH:

                value = CpuComServiceConstants.Language.TURKISH;
                break;

            case SysInterfaceConstant.LanguageId.MEXICAN:

                value = CpuComServiceConstants.Language.MEXICAN;
                break;

            case SysInterfaceConstant.LanguageId.ENGLISH_US:

                value = CpuComServiceConstants.Language.ENGLISH_US;
                break;

            case SysInterfaceConstant.LanguageId.CANADIAN:

                value = CpuComServiceConstants.Language.CANADIAN;
                break;

            case SysInterfaceConstant.LanguageId.RUSSIAN:

                value = CpuComServiceConstants.Language.RUSSIAN;
                break;

            case SysInterfaceConstant.LanguageId.CHINESE:

                value = CpuComServiceConstants.Language.CHINESE;
                break;

            case SysInterfaceConstant.LanguageId.JAPANESE:

                value = CpuComServiceConstants.Language.JAPANESE;
                break;

            case SysInterfaceConstant.LanguageId.KOREAN:

                value = CpuComServiceConstants.Language.KOREAN;
                break;

            case SysInterfaceConstant.LanguageId.ARABIC:

                value = CpuComServiceConstants.Language.ARABIC;
                break;

            default:
                value = SysInterfaceConstant.Kind.SETTINGS_SNA;
                break;

        }
        exitLog();

        return value;
    }

    /**
     * @param settingId    : setting id.
     * @param settingValue : property value.
     * @return byte : byte value as per setting id
     * @brief Method to get the cpucom service property constant for date and time feature.
     */

    private byte getCpuComTimeAndDateValue(int settingId, int settingValue) {

        entryLog();
        byte value = SysInterfaceConstant.Kind.SETTINGS_SNA;
        switch (settingId) {

            case SysInterfaceConstant.Kind.FORMAT_12_24:
                if (settingValue == CpuComServiceConstants.HourMode.HOUR_12) {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .FORMAT_12_24, VsmServiceConstants.HourModeId.HOUR_12);

                } else if (settingValue == CpuComServiceConstants.HourMode.HOUR_24) {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .FORMAT_12_24, VsmServiceConstants.HourModeId.HOUR_24);

                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            default:
                value = SysInterfaceConstant.Kind.SETTINGS_SNA;
                break;
        }
        exitLog();
        return value;
    }

    /**
     * @param settingId    : setting id.
     * @param settingValue : property value.
     * @return byte : byte value as per setting id
     * @brief Method to get the cpucom service property constant for display Autoshow off  feature.
     */

    private byte getCpuComDisplayValue(int settingId, int settingValue) {

        entryLog();
        byte value = SysInterfaceConstant.Kind.SETTINGS_SNA;
        switch (settingId) {
            case SysInterfaceConstant.Kind.DISPLAY_AUTOSHOW_OFF:
                if (settingValue == CpuComServiceConstants.AutoShowOff.OFF) {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .DISPLAY_AUTOSHOW_OFF, VsmServiceConstants.DisplayAutoShowOff.OFF);

                } else if (settingValue == CpuComServiceConstants.AutoShowOff.FORWARD_FACING_CAM) {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .DISPLAY_AUTOSHOW_OFF, VsmServiceConstants.DisplayAutoShowOff.FORWARD_FACING_CAM);

                } else if (settingValue == CpuComServiceConstants.AutoShowOff.NONE) {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind
                            .DISPLAY_AUTOSHOW_OFF, VsmServiceConstants.DisplayAutoShowOff.NONE);
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;
            default:
                value = SysInterfaceConstant.Kind.SETTINGS_SNA;
                break;
        }


        exitLog();
        return value;
    }

    /**
     * @param settingId    : setting id.
     * @param settingValue : property value.
     * @return byte : byte value as per setting id
     * @brief Method to get the cpucom service property constant for Geolocation  feature.
     */

    private byte getCpuComGeolocationValue(int settingId, int settingValue) {

        entryLog();
        byte value = SysInterfaceConstant.Kind.SETTINGS_SNA;
        switch (settingId) {
            case VsmServiceInterfaceConstants.Kind.GEOLOCATION:
                if (settingValue == VsmServiceConstants.GeoLocation.ACTIVE) {
                    value = CpuComServiceConstants.GeoLocation.ACTIVE;
                } else if (settingValue == VsmServiceConstants.GeoLocation.NOT_ACTIVE) {
                    value = CpuComServiceConstants.GeoLocation.NOT_ACTIVE;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;
            default:
                value = SysInterfaceConstant.Kind.SETTINGS_SNA;
                break;
        }
        exitLog();
        return value;
    }

    /**
     * @param settingId    : setting id.
     * @param settingValue : property value.
     * @return byte : byte value as per setting id
     * @brief Method to get the cpucom service property constant for PhoneRepetition  feature.
     */
    private byte getCpuComPhoneRepetitionValue(int settingId, int settingValue) {

        entryLog();
        byte value = SysInterfaceConstant.Kind.SETTINGS_SNA;
        switch (settingId) {
            case VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION:
                if (settingValue == VsmServiceConstants.INITIAL_VALUE_ONE) {
                    value = CpuComServiceConstants.PhoneRepetition.ON;
                } else if (settingValue == VsmServiceConstants.INITIAL_VALUE) {
                    value = CpuComServiceConstants.PhoneRepetition.OFF;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;
            default:
                value = SysInterfaceConstant.Kind.SETTINGS_SNA;
                break;
        }
        exitLog();
        return value;
    }

    /**
     * @param settingId    : setting id.
     * @param settingValue : property value.
     * @return byte : byte value as per setting id
     * @brief Method to get the cpucom service property constant for PhoneRepetition  feature.
     */
    private byte getCpuComFuelSaverValue(int settingId, int settingValue) {

        entryLog();
        byte value = SysInterfaceConstant.Kind.SETTINGS_SNA;
        switch (settingId) {
            case VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER:
                if (isPNetArchitecture()) {
                    if (settingValue == VsmServiceConstants.INITIAL_VALUE_ONE) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                    } else if (settingValue == VsmServiceConstants.INITIAL_VALUE) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                    } else {
                        TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                    }
                } else {
                    if (isDT25()) {
                        if (settingValue == VsmServiceConstants.FuelSaver.DISABLE) {
                            value = CpuComServiceConstants.FuelSaver.DISABLE;
                        } else if (settingValue == VsmServiceConstants.FuelSaver.ENABLE) {
                            value = CpuComServiceConstants.FuelSaver.ENABLE;

                        } else {
                            TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                        }
                    }
                }
                break;
            default:
                value = SysInterfaceConstant.Kind.SETTINGS_SNA;
                break;
        }
        exitLog();
        return value;
    }


    /**
     * @param settingId    : setting id.
     * @param settingValue : property value.
     * @return byte : byte value as per setting id
     * @brief Method to get the cpucom service property constant for NavRepetition  feature.
     */
    private byte getCpuComNavRepetitionValue(int settingId, int settingValue) {

        entryLog();
        byte value = SysInterfaceConstant.Kind.SETTINGS_SNA;
        switch (settingId) {
            case Kind.NAVIGATION_REPETITION:
                if (settingValue == VsmServiceConstants.INITIAL_VALUE_ONE) {
                    value = CpuComServiceConstants.NavRepetition.ON;
                } else if (settingValue == VsmServiceConstants.INITIAL_VALUE) {
                    value = CpuComServiceConstants.NavRepetition.OFF;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;
            default:
                value = SysInterfaceConstant.Kind.SETTINGS_SNA;
                break;
        }
        exitLog();
        return value;
    }

    /**
     * @param countryCode : proxi selected country code.
     * @brief Method to set country code.
     */
    public void updateCountryCode(int countryCode) {
        entryLog();
        PropertyValueConstant.getInstance().setDefaultValue(Kind
                .PROXI_COUNTRY_CODE, countryCode);
        exitLog();
    }

    /**
     * @param countryCode : proxi selected country code.
     * @brief Method to set market area proxi based on country code.
     */
    public void setMarketAreaProxiBasedOnCountryCode(int countryCode) {
        entryLog();

        switch (countryCode) {
            case VsmServiceInterfaceConstants.CountryCode.ARGENTINA:
            case VsmServiceInterfaceConstants.CountryCode.BOLIVIA:
            case VsmServiceInterfaceConstants.CountryCode.BRAZIL:
            case VsmServiceInterfaceConstants.CountryCode.CHILE:
            case VsmServiceInterfaceConstants.CountryCode.COLOMBIA:
            case VsmServiceInterfaceConstants.CountryCode.COSTA_RICA:
            case VsmServiceInterfaceConstants.CountryCode.CUBA:
            case VsmServiceInterfaceConstants.CountryCode.ECUADOR:
            case VsmServiceInterfaceConstants.CountryCode.EL_SALVADOR:
            case VsmServiceInterfaceConstants.CountryCode.GUATEMALA:
            case VsmServiceInterfaceConstants.CountryCode.GUYANA:
            case VsmServiceInterfaceConstants.CountryCode.HONDURAS:
            case VsmServiceInterfaceConstants.CountryCode.NICARAGUA:
            case VsmServiceInterfaceConstants.CountryCode.PANAMA:
            case VsmServiceInterfaceConstants.CountryCode.PARAGUAY:
            case VsmServiceInterfaceConstants.CountryCode.PERU:
            case VsmServiceInterfaceConstants.CountryCode.SURINAME:
            case VsmServiceInterfaceConstants.CountryCode.URUGUAY:
            case VsmServiceInterfaceConstants.CountryCode.VENEZUELA:
                mPropertyValueMap.put(VsmServiceInterfaceConstants
                        .Kind.PROXI_MARKET_AREA, SysInterfaceConstant.MarketAreaProxy.LATAM);
                break;
            case VsmServiceInterfaceConstants.CountryCode.AMERICAN_SAMOA:
            case VsmServiceInterfaceConstants.CountryCode.BAHAMAS:
            case VsmServiceInterfaceConstants.CountryCode.BARBADOS_ISLANDS:
            case VsmServiceInterfaceConstants.CountryCode.BELIZE:
            case VsmServiceInterfaceConstants.CountryCode.CANADA:
            case VsmServiceInterfaceConstants.CountryCode.DOMINICA:
            case VsmServiceInterfaceConstants.CountryCode.DOMINICAN_REPUBLIC:
            case VsmServiceInterfaceConstants.CountryCode.GRENADA:
            case VsmServiceInterfaceConstants.CountryCode.GUAM:
            case VsmServiceInterfaceConstants.CountryCode.HAITI:
            case VsmServiceInterfaceConstants.CountryCode.JAMACIA:
            case VsmServiceInterfaceConstants.CountryCode.MEXICO:
            case VsmServiceInterfaceConstants.CountryCode.PUERTO_RICO:
            case VsmServiceInterfaceConstants.CountryCode.ST_KITTS_AND_NEVIS:
            case VsmServiceInterfaceConstants.CountryCode.ST_LUCIA:
            case VsmServiceInterfaceConstants.CountryCode.ST_THOMAS_US_VIRGIN_ISLANDS:
            case VsmServiceInterfaceConstants.CountryCode.ST_VINCENT:
            case VsmServiceInterfaceConstants.CountryCode.TRINIDAD_TOBAGO:
            case VsmServiceInterfaceConstants.CountryCode.UNITED_STATES_OF_AMERICA:
                mPropertyValueMap.put(VsmServiceInterfaceConstants
                        .Kind.PROXI_MARKET_AREA, SysInterfaceConstant.MarketAreaProxy.NAFTA);
                break;
            case VsmServiceInterfaceConstants.CountryCode.AUSTRALIA:
            case VsmServiceInterfaceConstants.CountryCode.BHUTAN:
            case VsmServiceInterfaceConstants.CountryCode.BRUNEI:
            case VsmServiceInterfaceConstants.CountryCode.BURMA:
            case VsmServiceInterfaceConstants.CountryCode.CAMBODIA_KAMPUCHEA:
            case VsmServiceInterfaceConstants.CountryCode.CHINA:
            case VsmServiceInterfaceConstants.CountryCode.FIJI:
            case VsmServiceInterfaceConstants.CountryCode.HONG_KONG:
            case VsmServiceInterfaceConstants.CountryCode.INDIA:
            case VsmServiceInterfaceConstants.CountryCode.INDONESIA:
            case VsmServiceInterfaceConstants.CountryCode.JAPAN:
            case VsmServiceInterfaceConstants.CountryCode.KIRIBATI_GILBERT:
            case VsmServiceInterfaceConstants.CountryCode.LAOS:
            case VsmServiceInterfaceConstants.CountryCode.MACAO:
            case VsmServiceInterfaceConstants.CountryCode.MALAYSIA:
            case VsmServiceInterfaceConstants.CountryCode.MALDIVES:
            case VsmServiceInterfaceConstants.CountryCode.MARSHALL_ISLANDS:
            case VsmServiceInterfaceConstants.CountryCode.MICRONESIA:
            case VsmServiceInterfaceConstants.CountryCode.MONGOLIA:
            case VsmServiceInterfaceConstants.CountryCode.NAURU:
            case VsmServiceInterfaceConstants.CountryCode.NEPAL:
            case VsmServiceInterfaceConstants.CountryCode.NEW_ZEALAND:
            case VsmServiceInterfaceConstants.CountryCode.NORTH_KOREA:
            case VsmServiceInterfaceConstants.CountryCode.PAPUA_NEW_GUINEA:
            case VsmServiceInterfaceConstants.CountryCode.PHILIPPINES:
            case VsmServiceInterfaceConstants.CountryCode.SINGAPORE:
            case VsmServiceInterfaceConstants.CountryCode.SOLOMAN_ISLANDS:
            case VsmServiceInterfaceConstants.CountryCode.SOUTH_KOREA:
            case VsmServiceInterfaceConstants.CountryCode.SRI_LANKA:
            case VsmServiceInterfaceConstants.CountryCode.TAIWAN:
            case VsmServiceInterfaceConstants.CountryCode.THAILAND:
            case VsmServiceInterfaceConstants.CountryCode.TONGA:
            case VsmServiceInterfaceConstants.CountryCode.TUVALU:
            case VsmServiceInterfaceConstants.CountryCode.VANUATU:
            case VsmServiceInterfaceConstants.CountryCode.VIETNAM:
            case VsmServiceInterfaceConstants.CountryCode.WESTERN_SAMOA:
                mPropertyValueMap.put(VsmServiceInterfaceConstants
                        .Kind.PROXI_MARKET_AREA, SysInterfaceConstant.MarketAreaProxy.APAC);
                break;
            default:
                mPropertyValueMap.put(VsmServiceInterfaceConstants
                        .Kind.PROXI_MARKET_AREA, SysInterfaceConstant.MarketAreaProxy.EMEA);
                break;

        }
        exitLog();
    }

    /**
     * @param countryCode : Country Code Value
     * @brief This method sets date format based on Country Code
     */
    public void setDateFormat(int countryCode) {
        entryLog();
        int dateFormat;
        switch (countryCode) {
            case VsmServiceInterfaceConstants.CountryCode.AMERICAN_SAMOA:
            case VsmServiceInterfaceConstants.CountryCode.BELIZE:
            case VsmServiceInterfaceConstants.CountryCode.DOMINICAN_REPUBLIC:
            case VsmServiceInterfaceConstants.CountryCode.GUAM:
            case VsmServiceInterfaceConstants.CountryCode.HONDURAS:
            case VsmServiceInterfaceConstants.CountryCode.MARSHALL_ISLANDS:
            case VsmServiceInterfaceConstants.CountryCode.NICARAGUA:
            case VsmServiceInterfaceConstants.CountryCode.PANAMA:
            case VsmServiceInterfaceConstants.CountryCode.PHILIPPINES:
            case VsmServiceInterfaceConstants.CountryCode.PUERTO_RICO:
            case VsmServiceInterfaceConstants.CountryCode.ST_THOMAS_US_VIRGIN_ISLANDS:
            case VsmServiceInterfaceConstants.CountryCode.UNITED_STATES_OF_AMERICA:
                dateFormat = SysInterfaceConstant.DateFormat.MM_DD_YY;
                break;
            case VsmServiceInterfaceConstants.CountryCode.ALBANIA:
            case VsmServiceInterfaceConstants.CountryCode.BHUTAN:
            case VsmServiceInterfaceConstants.CountryCode.BULGARIA:
            case VsmServiceInterfaceConstants.CountryCode.CHINA:
            case VsmServiceInterfaceConstants.CountryCode.HONG_KONG:
            case VsmServiceInterfaceConstants.CountryCode.HUNGARY:
            case VsmServiceInterfaceConstants.CountryCode.JAPAN:
            case VsmServiceInterfaceConstants.CountryCode.KENYA:
            case VsmServiceInterfaceConstants.CountryCode.LITHUANIA:
            case VsmServiceInterfaceConstants.CountryCode.MACAO:
            case VsmServiceInterfaceConstants.CountryCode.MALDIVES:
            case VsmServiceInterfaceConstants.CountryCode.MONGOLIA:
            case VsmServiceInterfaceConstants.CountryCode.NORTH_KOREA:
            case VsmServiceInterfaceConstants.CountryCode.SOUTH_AFRICA:
            case VsmServiceInterfaceConstants.CountryCode.SOUTH_KOREA:
            case VsmServiceInterfaceConstants.CountryCode.SWEDEN:
            case VsmServiceInterfaceConstants.CountryCode.TAIWAN:
                dateFormat = SysInterfaceConstant.DateFormat.YY_MM_DD;
                break;
            default:
                dateFormat = SysInterfaceConstant.DateFormat.DD_MM_YY;
                break;
        }
        mPropertyValueMap.put(VsmServiceInterfaceConstants
                .Kind.DATE_FORMAT, dateFormat);
        exitLog();
    }

    /**
     * @brief Method to set default time format based on country code
     */
    public void setDefaultTimeFormatValue() {
        entryLog();
        int value;
        int countryCode = mPropertyValueMap.get(
                VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE);
        TraceLog.log(Log.INFO, "TIMERESET", "countryCode " + countryCode);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_COUNTRY_CODE, countryCode);
        switch (countryCode) {
            case VsmServiceInterfaceConstants.CountryCode.AMERICAN_SAMOA:
            case VsmServiceInterfaceConstants.CountryCode.ANGUILLA:
            case VsmServiceInterfaceConstants.CountryCode.ANTIGUA:
            case VsmServiceInterfaceConstants.CountryCode.ARUBA:
            case VsmServiceInterfaceConstants.CountryCode.AUSTRALIA:
            case VsmServiceInterfaceConstants.CountryCode.BAHAMAS:
            case VsmServiceInterfaceConstants.CountryCode.BARBADOS_ISLANDS:
            case VsmServiceInterfaceConstants.CountryCode.BERMUDA:
            case VsmServiceInterfaceConstants.CountryCode.BOTSWANA:
            case VsmServiceInterfaceConstants.CountryCode.BRITISH_INDIA_OCEAN:
            case VsmServiceInterfaceConstants.CountryCode.BRITISH_VIRGIN_ISLANDS:
            case VsmServiceInterfaceConstants.CountryCode.CAYMAN_ISLANDS:
            case VsmServiceInterfaceConstants.CountryCode.DOMINICA:
            case VsmServiceInterfaceConstants.CountryCode.FAEROE_ISLANDS:
            case VsmServiceInterfaceConstants.CountryCode.GRENADA:
            case VsmServiceInterfaceConstants.CountryCode.GUAM:
            case VsmServiceInterfaceConstants.CountryCode.LESOTHO:
            case VsmServiceInterfaceConstants.CountryCode.MALAWI:
            case VsmServiceInterfaceConstants.CountryCode.MAURITIUS:
            case VsmServiceInterfaceConstants.CountryCode.MOZAMBIQUE:
            case VsmServiceInterfaceConstants.CountryCode.NAMBIA:
            case VsmServiceInterfaceConstants.CountryCode.NEW_ZEALAND:
            case VsmServiceInterfaceConstants.CountryCode.PUERTO_RICO:
            case VsmServiceInterfaceConstants.CountryCode.SOUTH_AFRICA:
            case VsmServiceInterfaceConstants.CountryCode.SOUTH_KOREA:
            case VsmServiceInterfaceConstants.CountryCode.ST_THOMAS_US_VIRGIN_ISLANDS:
            case VsmServiceInterfaceConstants.CountryCode.SWAZILAND:
            case VsmServiceInterfaceConstants.CountryCode.TANZANIA:
            case VsmServiceInterfaceConstants.CountryCode.TURKS_CAICAO_ISLAND:
            case VsmServiceInterfaceConstants.CountryCode.UGANDA:
            case VsmServiceInterfaceConstants.CountryCode.UNITED_KINGDOM:
            case VsmServiceInterfaceConstants.CountryCode.UNITED_STATES_OF_AMERICA:
            case VsmServiceInterfaceConstants.CountryCode.ZAMBIA:
            case VsmServiceInterfaceConstants.CountryCode.ZIMBABWE:
                value = VsmServiceInterfaceConstants.TimeFormat.HOUR_12;
                break;
            default:
                value = VsmServiceInterfaceConstants.TimeFormat.HOUR_24;
                break;
        }

        if (isPNetArchitecture()) {
            TraceLog.log(Log.INFO, "TIMERESET", "PVC value " + value);
            PropertyValueConstant.getInstance()
                    .setDefaultValue(Kind.TIME_FORMAT_12_24, value);
        }
        exitLog();
    }

    /**
     * @brief This method sets date format based on Country Code for PNet
     * @param countryCode : Country Code Value
     */
    public void setDateFormatForPNet(int countryCode) {
        entryLog();
        int dateFormat;
        switch (countryCode) {
            case VsmServiceInterfaceConstants.CountryCode.UNITED_STATES_OF_AMERICA:
            case VsmServiceInterfaceConstants.CountryCode.CANADA:
                dateFormat = SysInterfaceConstant.DateFormat.MM_DD_YY;
                break;
            default:
                dateFormat = SysInterfaceConstant.DateFormat.DD_MM_YY;
                break;
        }
        mPropertyValueMap.put(VsmServiceInterfaceConstants
                .Kind.DATE_FORMAT, dateFormat);
        exitLog();
    }

    /**
     * @brief Method to get map with all features associate with available vehicle models.
     * @return : featureMap.
     * @brief Method to get map with all features associate with available vehicle models.
     */
    public HashMap<Integer, ArrayList<Integer>> featuresMapWithVehicleModels() {
        HashMap<Integer, ArrayList<Integer>> featuresMap = new HashMap<>();
        featuresMap.put(Kind.KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR, new ArrayList<>(Arrays.asList(
                VehicleModel.G_CHEROKEE, VehicleModel.BEV, VehicleModel.COMPASS)));
        featuresMap.put(Kind.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS, new ArrayList<>(Arrays.asList(
                VehicleModel.G_CHEROKEE, VehicleModel.BEV, VehicleModel.COMPASS, VehicleModel.RENEGADE,
                VehicleModel.TORO_MCA, VehicleModel.TIPO, VehicleModel.PROMASTER, VehicleModel.DT)));
        featuresMap.put(Kind.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS, new ArrayList<>(Arrays.asList(
                VehicleModel.G_CHEROKEE, VehicleModel.BEV, VehicleModel.COMPASS, VehicleModel.RENEGADE,
                VehicleModel.TORO_MCA, VehicleModel.TIPO, VehicleModel.PROMASTER, VehicleModel.DT)));
        featuresMap.put(Kind.NOTIFICATION_NEW_TEXT_MSG_POPUP, new ArrayList<>());
        featuresMap.put(Kind.NOTIFICATION_MISSED_CALLS_MESSAGE, new ArrayList<>(Arrays.asList(
                VehicleModel.G_CHEROKEE, VehicleModel.BEV, VehicleModel.COMPASS, VehicleModel.RENEGADE,
                VehicleModel.TORO_MCA, VehicleModel.TIPO, VehicleModel.PROMASTER)));
        featuresMap.put(Kind.RESET_APP_DRAWER_TO_DEFAULT_ORDER, new ArrayList<>(Arrays.asList(
                VehicleModel.G_CHEROKEE, VehicleModel.BEV, VehicleModel.COMPASS, VehicleModel.RENEGADE,
                VehicleModel.TORO_MCA, VehicleModel.DUCATO, VehicleModel.TIPO, VehicleModel.PROMASTER,
                VehicleModel.D_UV, VehicleModel.B_UV, VehicleModel.FASTBACK)));
        featuresMap.put(Kind.RESET_RESTORE_APPS, new ArrayList<>(Arrays.asList(
                VehicleModel.BEV)));

        ////
        featuresMap.put(Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_USER_ACTION, new ArrayList<>(Arrays.asList(
                VehicleModel.G_CHEROKEE, VehicleModel.BEV, VehicleModel.COMPASS, VehicleModel.RENEGADE,
                VehicleModel.TORO_MCA)));
        featuresMap.put(Kind.RESET_CLEAR_PERSONAL_DATA_USER_ACTION, new ArrayList<>(Arrays.asList(
                VehicleModel.G_CHEROKEE, VehicleModel.BEV, VehicleModel.COMPASS, VehicleModel.RENEGADE,
                VehicleModel.TORO_MCA)));
        featuresMap.put(Kind.RESET_WIFI_PASSWORD_PROJECTION, new ArrayList<>(Arrays.asList(
                VehicleModel.G_CHEROKEE, VehicleModel.BEV, VehicleModel.COMPASS, VehicleModel.RENEGADE,
                VehicleModel.TORO_MCA, VehicleModel.TIPO, VehicleModel.DUCATO, VehicleModel.D_UV,
                VehicleModel.B_UV, VehicleModel.FASTBACK, VehicleModel.PROMASTER)));

        featuresMap.put(Kind.SOFTWARE_UPDATES, new ArrayList<>(Arrays.asList(
                VehicleModel.G_CHEROKEE, VehicleModel.BEV, VehicleModel.COMPASS)));
        featuresMap.put(Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER, new ArrayList<>(Arrays.asList(
                VehicleModel.D_UV, VehicleModel.COMPASS, VehicleModel.G_CHEROKEE)));
        featuresMap.put(Kind.CHECK_FOR_SOFTWARE_UPDATES, new ArrayList<>());
        featuresMap.put(Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER, new ArrayList<>());
        featuresMap.put(Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS, new ArrayList<>());
        featuresMap.put(Kind.DISPLAY_PHONE_REPETITION, new ArrayList<>(Arrays.asList(
                VehicleModel.G_CHEROKEE, VehicleModel.COMPASS)));
        featuresMap.put(Kind.PROXIMITY_WU, new ArrayList<>(Arrays.asList(
                VehicleModel.G_CHEROKEE, VehicleModel.DT)));
        featuresMap.put(Kind.DISPLAY_NAV_TURN_BY_TURN, new ArrayList<>(Arrays.asList(
                VehicleModel.D_UV, VehicleModel.COMPASS)));
        featuresMap.put(VsmServiceInterfaceConstants.Kind.KEY_SENSE,
                new ArrayList<>(Arrays.asList(VehicleModel.RU)));
        featuresMap.put(Kind.DISPLAY_NAV_TURN_BY_TURN, new ArrayList<>());
        featuresMap.put(Kind.NOTIFICATION_NAVIGATION_POPUP, new ArrayList<>());
        featuresMap.put(Kind.TRAILER_REVERSE_GUIDANCE, new ArrayList<>());
        featuresMap.put(Kind.SHOW_TIME_DURING_SCREEN_OFF, new ArrayList<>());
        featuresMap.put(Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY, new ArrayList<>());

        featuresMap.put(Kind.SYNC_TIME_WITH_GPS, new ArrayList<>());
        featuresMap.put(Kind.SHOW_TIME_IN_STATUS_BAR, new ArrayList<>(Arrays.asList(
                VehicleModel.PROMASTER)));
        featuresMap.put(Kind.REAR_SEAT_ALERT, new ArrayList<>(Arrays.asList(VehicleModel.DT,
                VehicleModel.HDCC)));
        return featuresMap;
    }

    /**
     * @return int : vehicle model
     * @brief Method to return vehicle model.
     */
    public int getVehicleModel() {
        int vehicleModel = VsmServiceInterfaceConstants.VehicleModel.TORO;
        if (getPropertyValueMap() != null && getPropertyValueMap()
                .containsKey(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)) {
            vehicleModel = getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
        }
        return vehicleModel;
    }

    /**
     * @return int : model year
     * @brief Method to return model year
     */
    public int getModelYear() {
        int modelYear = VsmServiceInterfaceConstants.ModelYear.TWENTYFOUR;
        if (getPropertyValueMap() != null && getPropertyValueMap()
                .containsKey(VsmServiceInterfaceConstants.Kind.PROXI_MODEL_YEAR)) {
            modelYear = getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.PROXI_MODEL_YEAR);
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "getModelYear " + modelYear);
        }
        return modelYear;
    }

    /**
     * @return boolean : isDT25
     * @brief Method to return true if model is DT25
     */
    public boolean isDT25() {
        boolean isDT25 = false;
        if (getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.DT
                && getModelYear() >= VsmServiceInterfaceConstants.ModelYear.TWENTYFIVE) {
            isDT25 = true;
        }
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "Util : isDT25 :: " + isDT25);
        return isDT25;
    }

    /**
     * @brief Method to set default based on market Area and vehicle Model
     */
    public void setDefaultValue() {
        int vehicleModel = getVehicleModel();
        switch (vehicleModel) {
            case VehicleModel.TORO_MCA:
                PropertyValueConstant.getInstance().setDefaultValue(Kind
                        .GEOLOCATION, SystemSettingServiceConstant.INITIAL_VALUE_ONE);
                PropertyValueConstant.getInstance().setDefaultValue(Kind
                        .WELCOME_ONBOARD_SOUND, SystemSettingServiceConstant.INITIAL_VALUE);
                break;
            case VehicleModel.COMPASS:
                PropertyValueConstant.getInstance().setDefaultValue(Kind
                        .DISPLAY_PHONE_REPETITION, SystemSettingServiceConstant.INITIAL_VALUE_ONE);
                PropertyValueConstant.getInstance().setDefaultValue(Kind
                        .NAVIGATION_REPETITION, SystemSettingServiceConstant.DEFAULT_INT_VALUE);
                break;
            case VehicleModel.D_UV:
                PropertyValueConstant.getInstance().setDefaultValue(Kind
                        .NAVIGATION_REPETITION, SystemSettingServiceConstant.INITIAL_VALUE_ONE);
                break;
            case VehicleModel.B_UV:
                PropertyValueConstant.getInstance().setDefaultValue(Kind
                        .WELCOME_ONBOARD_SOUND, SystemSettingServiceConstant.INITIAL_VALUE);
                break;
            case VehicleModel.G_CHEROKEE:
                PropertyValueConstant.getInstance().setDefaultValue(Kind
                        .GEOLOCATION, SystemSettingServiceConstant.INITIAL_VALUE_ONE);
                break;
            default:
                if (isDT25()) {
                    PropertyValueConstant.getInstance().setDefaultValue(Kind
                            .GEOLOCATION, SystemSettingServiceConstant.INITIAL_VALUE_ONE);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "setDefaultValue");
                }
                break;
        }
    }

    /**
     * @brief Method to set default based of DisplayBrightnessOnOff
     */
    public void setDefaultValueDisplayBrightnessOnOff() {
        if (isDT25()) {
            PropertyValueConstant.getInstance().setDefaultValue(Kind
                    .DISPLAY_BRIGHTNESS_HEADLIGHTS_ON, SystemSettingServiceConstant.INITIAL_VALUE_SIX);
            PropertyValueConstant.getInstance().setDefaultValue(Kind
                    .DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF, SystemSettingServiceConstant.INITIAL_VALUE_SIX);
        } else {
            PropertyValueConstant.getInstance().setDefaultValue(Kind
                    .DISPLAY_BRIGHTNESS_HEADLIGHTS_ON, SystemSettingServiceConstant.INITIAL_VALUE_FOUR);
            PropertyValueConstant.getInstance().setDefaultValue(Kind
                    .DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF, SystemSettingServiceConstant.INITIAL_VALUE_EIGHT);
        }
    }

    /**
     * @brief Method to set default based of FuelSaverDisplay
     */
    public void setDefaultValueFuelSaver() {
        if (isDT25()) {
            PropertyValueConstant.getInstance().setDefaultValue(Kind
                    .FUEL_SAVER_DISPLAY_IN_CLUSTER, SystemSettingServiceConstant.INITIAL_VALUE);
        } else {
            PropertyValueConstant.getInstance().setDefaultValue(Kind
                    .FUEL_SAVER_DISPLAY_IN_CLUSTER, SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        }
    }

    /**
     * @param raw : Data byte array.
     * @brief Method to print the cpu command.
     */
    public String byteArrayToHex(byte[] raw) {
        String result = "Data is Empty";
        if (raw != null) {
            final StringBuilder hex = new StringBuilder(2 * raw.length);
            for (final byte b : raw) {
                hex.append(mHexa.charAt((b & 0xF0) >> 4))
                        .append(mHexa.charAt((b & 0x0F)));
            }
            result = hex.toString();
        }
        return result;
    }


    /**
     * @param kind : Kind constant
     * @return boolean : True if kind is of Telematic type 1
     * @brief This method is to check that if the kind of response is of Telematic type 1
     */

    public boolean isTelematicResponse(int kind) {

        boolean isTelematicResponse = false;
        switch (kind) {
            case VsmServiceInterfaceConstants.Kind.PROXIMITY_WU:
            case VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION:
            case VsmServiceInterfaceConstants.Kind.LANGUAGE:
            case VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24:
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE:
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME:
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION:
            case VsmServiceInterfaceConstants.Kind.AUDIO_REPETITION:
            case VsmServiceInterfaceConstants.Kind.PHONE_REPETITION:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_MODE:
            case VsmServiceInterfaceConstants.Kind.SETTING_ERR_POPUP:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_PROX_CHIME:
                isTelematicResponse = true;
                break;
            case VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER:
                if (isDT25()) {
                    isTelematicResponse = true;
                }
                break;
            default:
                break;
        }
        return isTelematicResponse;
    }

    /**
     * @param settingId    : setting id
     * @param settingValue : setting value
     * @brief Method to set Pam alert volume
     */
    public void setPamAlertVolume(int settingId, int settingValue) {
        entryLog();
        if (isPNetArchitecture()) {
            TraceLog.log(Log.INFO, "PAM", "settings Kind: " + settingId
                    + " value: " + settingValue);
            if (settingValue == CpuComServiceConstants.PamAlertMode.SOUND) {
                mPropertyValueMap.put(settingId, SystemSettingServiceConstant.PamAlertModeWl.WARNING_BRAKE);
            } else if (settingValue == CpuComServiceConstants.PamAlertMode.OFF) {
                mPropertyValueMap.put(settingId, SystemSettingServiceConstant.PamAlertModeWl.WARNING);
            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "setPamAlertVolume, G_CHEROKEE  settingValue: " + settingValue);
            }
        } else {
            if ((getVehicleModel() == VehicleModel.G_CHEROKEE) || isDT25()) {
                if (settingValue == CpuComServiceConstants.PamAlertMode.SOUND) {
                    mPropertyValueMap.put(settingId, SystemSettingServiceConstant.PamAlertModeWl.WARNING_BRAKE);
                } else if (settingValue == CpuComServiceConstants.PamAlertMode.OFF) {
                    mPropertyValueMap.put(settingId, SystemSettingServiceConstant.PamAlertModeWl.WARNING);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "setPamAlertVolume, G_CHEROKEE  settingValue: " + settingValue);
                }
            } else {
                if (settingValue == CpuComServiceConstants.PamAlertMode.SOUND) {
                    mPropertyValueMap.put(settingId, SystemSettingServiceConstant.PamAlertMode.SOUND);
                } else if (settingValue == CpuComServiceConstants.PamAlertMode.SOUND_DISPLAY) {
                    mPropertyValueMap.put(settingId, SystemSettingServiceConstant.PamAlertMode.SOUND_DISPLAY);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "setPamAlertVolume, settingValue: " + settingValue);
                }
            }
        }
        exitLog();
    }

    /**
     * @brief Method to set Pam alert Front volume
     * @param  settingId : setting id
     * @param  settingValue : setting value
     */
    public int setPamAlertFrontVolume(int settingId, int settingValue) {
        int pamValue = -1;
        if (settingValue == CpuComServiceConstants.PamAlertVolumeFront.LOW) {
            mPropertyValueMap.put(settingId, SystemSettingServiceConstant.PamAlertVolumeFront.LOW);
            pamValue = SystemSettingServiceConstant.PamAlertVolumeFront.LOW;
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "setPamAlertFrontVolume" + pamValue);
        } else if (settingValue == CpuComServiceConstants.PamAlertVolumeFront.MED) {
            mPropertyValueMap.put(settingId, SystemSettingServiceConstant.PamAlertVolumeFront.MED);
            pamValue = SystemSettingServiceConstant.PamAlertVolumeFront.MED;
        } else if (settingValue == CpuComServiceConstants.PamAlertVolumeFront.HIGH) {
            mPropertyValueMap.put(settingId, SystemSettingServiceConstant.PamAlertVolumeFront.HIGH);
            pamValue = SystemSettingServiceConstant.PamAlertVolumeFront.HIGH;
        } else {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "setPamAlertFrontVolume,  settingValue: " + settingValue);
        }
        return pamValue;
    }

    /**
     * @brief Method to set Pam alert Rear volume
     * @param  settingId : setting id
     * @param  settingValue : setting value
     */
    public int setPamAlertRearVolume(int settingId, int settingValue) {
        int pamValue = -1;
        if (settingValue == CpuComServiceConstants.PamAlertVolumeRear.LOW) {
            mPropertyValueMap.put(settingId, SystemSettingServiceConstant.PamAlertVolumeRear.LOW);
            pamValue = SystemSettingServiceConstant.PamAlertVolumeRear.LOW;
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "setPamAlertRearVolume" + pamValue);
        } else if (settingValue == CpuComServiceConstants.PamAlertVolumeRear.MED) {
            mPropertyValueMap.put(settingId, SystemSettingServiceConstant.PamAlertVolumeRear.MED);
            pamValue = SystemSettingServiceConstant.PamAlertVolumeRear.MED;
        } else if (settingValue == CpuComServiceConstants.PamAlertVolumeRear.HIGH) {
            mPropertyValueMap.put(settingId, SystemSettingServiceConstant.PamAlertVolumeRear.HIGH);
            pamValue = SystemSettingServiceConstant.PamAlertVolumeRear.HIGH;
        } else {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "setPamAlertRearVolume,  settingValue: " + settingValue);
        }
        return pamValue;
    }

    /**
     * @return int : Can Architecture
     * @brief Method to return Can Architecture.
     */
    public int getCanArchitecture() {
        int canArchitecture = VsmServiceInterfaceConstants.CanArchitecture.P_NET;
        if (getPropertyValueMap() != null && getPropertyValueMap()
                .containsKey(Kind.PROXI_VEHICLE_CAN_ARCHITECTURE)) {
            canArchitecture = getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE);
        }
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "SSS getCanArchitecture " + canArchitecture);
        return canArchitecture;
    }

    /**
     * @return True -PNet , false otherwise
     * @brieg Method to check architecture is P_Net or not
     */
    public boolean isPNetArchitecture() {
        return ((getCanArchitecture() == VsmServiceInterfaceConstants.CanArchitecture.P_NET)
                ? true : false);
    }

    /**
     * @return True -if Cfg request , false otherwise
     * @brieg Method to check request signal is CFG or not
     */
    public boolean isCfgRequest(int kind) {
        entryLog();
        boolean isCfgRequest = false;
        switch (kind) {
            case VsmServiceInterfaceConstants.Kind.LANGUAGE:
            case VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER:
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE:
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_SOUND_DISPLAY_MODE:
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME:
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME:
            case VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE:
            case VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND:
            case VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME:
            case VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME:
            case VsmServiceInterfaceConstants.Kind.LANGUAGE_HMI:
                isCfgRequest = true;
                break;
            default:
                isCfgRequest = false;
                break;

            //ToDo Add all settings kind having settings request as CFG over here
            //case VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING:
            //case VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS:
            //break;
        }
        return isCfgRequest;
    }

    /**
     * @brief This method is to check that if the settings data is available in cloud.
     * @param kind : Setting kind
     * @return boolean : True if kind value is stored in cloud.
     */
    public boolean isProfileSettingsFromCloud(int kind) {
        entryLog();
        boolean isCloudSettings = false;
        switch (kind) {
            case VsmServiceInterfaceConstants.Kind.LANGUAGE:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_MODE:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF:
            case VsmServiceInterfaceConstants.Kind.TOUCH_SCREEN_BEEP:
            case VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24:
            case VsmServiceInterfaceConstants.Kind.AUTO_ON_RADIO:
            case VsmServiceInterfaceConstants.Kind.RADIO_OFF_WITH_DOOR:
            case VsmServiceInterfaceConstants.Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER:
            case VsmServiceInterfaceConstants.Kind.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS:
            case VsmServiceInterfaceConstants.Kind.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS:
            case VsmServiceInterfaceConstants.Kind.NOTIFICATION_MISSED_CALLS_MESSAGE:
            case VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER:
                isCloudSettings = true;
                break;
            default:
                break;
        }
        exitLog();
        return isCloudSettings;
    }

    /**
     * @return True -if Cfg request , false otherwise
     * @brieg Method to check request signal is CFG or not
     */
    public int getPnetToWlLanguageMapping(int language) {
        entryLog();
        int languageId;
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "getPnetToWLLanguageMapping = " + language);
        switch (language) {
            case CpuComServiceConstants.LanguageGwcI3.ENGLISH:
                languageId = CpuComServiceConstants.Language.ENGLISH_US;
                break;
            case CpuComServiceConstants.LanguageGwcI3.GERMAN:
                languageId = CpuComServiceConstants.Language.DEUTSCH;
                break;
            case CpuComServiceConstants.LanguageGwcI3.FRENCH:
                languageId = CpuComServiceConstants.Language.FRANCAIS;
                break;
            case CpuComServiceConstants.LanguageGwcI3.ITALIAN:
                languageId = CpuComServiceConstants.Language.ITALIAN;
                break;
            case CpuComServiceConstants.LanguageGwcI3.SPANISH:
                languageId = CpuComServiceConstants.Language.ESPANOL;
                break;
            case CpuComServiceConstants.LanguageGwcI3.JAPANESE:
                languageId = CpuComServiceConstants.Language.JAPANESE;
                break;
            case CpuComServiceConstants.LanguageGwcI3.PORTUGUESE:
                languageId = CpuComServiceConstants.Language.PORTUGUES;
                break;
            case CpuComServiceConstants.LanguageGwcI3.DUTCH:
                languageId = CpuComServiceConstants.Language.DUTCH;
                break;
            case CpuComServiceConstants.LanguageGwcI3.MANDARRIN_CHINESE:
                languageId = CpuComServiceConstants.Language.CHINESE;
                break;
            case CpuComServiceConstants.LanguageGwcI3.RUSSIAN:
                languageId = CpuComServiceConstants.Language.RUSSIAN;
                break;
            case CpuComServiceConstants.LanguageGwcI3.KOREAN:
                languageId = CpuComServiceConstants.Language.KOREAN;
                break;
            case CpuComServiceConstants.LanguageGwcI3.ARABIC:
                languageId = CpuComServiceConstants.Language.ARABIC;
                break;
            case CpuComServiceConstants.LanguageGwcI3.BRAZILIAN:
                languageId = CpuComServiceConstants.Language.BRAZILIAN;
                break;
            case CpuComServiceConstants.LanguageGwcI3.TURKISH:
                languageId = CpuComServiceConstants.Language.TURKISH;
                break;
            case CpuComServiceConstants.LanguageGwcI3.POLISH:
                languageId = CpuComServiceConstants.Language.POLISH;
                break;
            default:
                languageId = CpuComServiceConstants.Language.DEFAULT;
                break;
        }
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "getPnetToWLLanguageMapping_return: " + languageId);

        return languageId;
    }

    /**
     *
     */
    public int getDefaultLanguageToPnet(int defaultLangId) {
        int convertedDefaultLanguage;
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "getDefaultLanguageToPnet = " + defaultLangId);
        if (isPNetArchitecture() && defaultLangId == CpuComServiceConstants.Language.ENGLISH) {
            defaultLangId = CpuComServiceConstants.LanguageGwcI3.DEFAULT;
        }

        switch (defaultLangId) {
            case CpuComServiceConstants.Language.ENGLISH:
            case CpuComServiceConstants.Language.ENGLISH_US:
                convertedDefaultLanguage = CpuComServiceConstants.LanguageGwcI3.ENGLISH;
                break;
            case CpuComServiceConstants.Language.DEUTSCH:
                convertedDefaultLanguage = CpuComServiceConstants.LanguageGwcI3.GERMAN;
                break;
            case CpuComServiceConstants.Language.FRANCAIS:
                convertedDefaultLanguage = CpuComServiceConstants.LanguageGwcI3.FRENCH;
                break;
            case CpuComServiceConstants.Language.ITALIAN:
                convertedDefaultLanguage = CpuComServiceConstants.LanguageGwcI3.ITALIAN;
                break;
            case CpuComServiceConstants.Language.ESPANOL:
                convertedDefaultLanguage = CpuComServiceConstants.LanguageGwcI3.SPANISH;
                break;
            case CpuComServiceConstants.Language.JAPANESE:
                convertedDefaultLanguage = CpuComServiceConstants.LanguageGwcI3.JAPANESE;
                break;
            case CpuComServiceConstants.Language.PORTUGUES:
                convertedDefaultLanguage = CpuComServiceConstants.LanguageGwcI3.PORTUGUESE;
                break;
            case CpuComServiceConstants.Language.DUTCH:
                convertedDefaultLanguage = CpuComServiceConstants.LanguageGwcI3.DUTCH;
                break;
            case CpuComServiceConstants.Language.CHINESE:
                convertedDefaultLanguage = CpuComServiceConstants.LanguageGwcI3.MANDARRIN_CHINESE;
                break;
            case CpuComServiceConstants.Language.RUSSIAN:
                convertedDefaultLanguage = CpuComServiceConstants.LanguageGwcI3.RUSSIAN;
                break;
            case CpuComServiceConstants.Language.KOREAN:
                convertedDefaultLanguage = CpuComServiceConstants.LanguageGwcI3.KOREAN;
                break;
            case CpuComServiceConstants.Language.ARABIC:
                convertedDefaultLanguage = CpuComServiceConstants.LanguageGwcI3.ARABIC;
                break;
            case CpuComServiceConstants.Language.BRAZILIAN:
                convertedDefaultLanguage = CpuComServiceConstants.LanguageGwcI3.BRAZILIAN;
                break;
            case CpuComServiceConstants.Language.TURKISH:
                convertedDefaultLanguage = CpuComServiceConstants.LanguageGwcI3.TURKISH;
                break;
            case CpuComServiceConstants.Language.POLISH:
                convertedDefaultLanguage = CpuComServiceConstants.LanguageGwcI3.POLISH;
                break;
            default:
                convertedDefaultLanguage = CpuComServiceConstants.Language.DEFAULT;
                break;
        }
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "getDefaultLanguageToPnet_return : " + convertedDefaultLanguage);
        return convertedDefaultLanguage;

    }

    /**
     * @brieg Method to check if CFG_SET needs to be set
     * @return true -if CFG_SET needs to be set, false otherwise
     */
    public boolean isCfgSetRequired(int kind) {
        entryLog();
        boolean isCfgSet = false;
        switch (kind) {
            //ToDo Add all settings kind for which CFG_SET needs to be set here
            case Kind.PAM_ALERT_MODE:
            case Kind.PAM_ALERT_SOUND_DISPLAY_MODE:
            case Kind.PAM_ALERT_REAR_VOLUME:
            case Kind.PAM_ALERT_FRONT_VOLUME:
            case Kind.KEY_SENSE_PAM_ALERT_MODE:
            case Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND:
            case Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME:
            case Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME:
                isCfgSet = true;
                break;
            default:
                isCfgSet = false;
                break;
        }
        exitLog();
        return isCfgSet;
    }

    /**
     * @brief method to fetch the assgined default year
     * @return mDefaultYear returns the default year value in int
     */
    public static int getDefaultYear() {
        TraceLog.log(Log.INFO, "DEFAULT_TIME",
                "Actual Model Year : " + sDefaultYear);
        return sDefaultYear;
    }

    /**
     * @brief Method to set the default year
     * @param defaultYear : value to set default year
     */
    public static void setDefaultYear(int defaultYear) {
        sIsDefualtYearSet = true;
        sDefaultYear = defaultYear;
    }

    /**
     * @brief method to determine if default year is set or not
     * @return mDefaultYear returns default year is set or not
     */
    public static boolean isIsDefualtYearSet() {
        TraceLog.log(Log.INFO, "DEFAULT_TIME",
                "Actual Model Year : " + sDefaultYear);
        return sIsDefualtYearSet;
    }
}

