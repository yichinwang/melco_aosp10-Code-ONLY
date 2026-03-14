/**
 * @file Util.java
 * @brief This class convert byte to int and vice versa as per property id
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Sarita
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.common;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.constants.UiResourceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.CpuComServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.constant.VehicleControlServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.constant.VehicleControlsValue;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.VsmServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;
import com.mitsubishielectric.ahu.hmi.support.apps.ApplicationSupport;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.Kind;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.VehicleModel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief This class convert byte to int and vice versa as per property id.
 */
public class Util implements IUtil {

    /**
     * Constant for default year.
     */
    private static int sDefaultYear = 0;

    /**
     * Member variable holds list of mapping data between property name and corresponding property
     * value
     */
    private HashMap<Integer, Integer> mPropertyValueMap = PropertyValueConstant.getInstance()
        .getProprtyValue();

    /**
     * Member variable holds list of mapping data between controls property name and corresponding property
     * value
     */
    private ConcurrentHashMap<Integer, Integer> mVehicleControlsPropertyValueMap = VehicleControlsValue.getInstance()
        .getControlValue();

    /**
     * Member variable holds the market value
     * value
     */
    private int mMarketValue;

    /**
     * Member variable to hold the instance of application context
     */
    private Context mContext;

    /**
     * Variable to hold the status of ignition popup.
     */
    private int mIsIgnitionPopupShowing = VsmServiceInterfaceConstants
            .IgnOffPopUp.HIDE_IGN_ON_POPUP;

    /**
     * Variable to hold the status of Dd popup.
     */
    private boolean mDdPopupDisplaying;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance = LogUtility
            .getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);

    /**
     * @param propertyType  : property type.
     * @param settingId     : setting id.
     * @param propertyValue : property value.
     * @brief Method to get the vehicle service property constant.
     * @brief Method to get the vehicle service property constant.
     */
    @Override
    public void getVehicleServicePropertyConstant(int propertyType, int settingId,
                                                  byte propertyValue) {
        entryLog();
        switch (propertyType) {

            case VsmServiceInterfaceConstants.Kind.LIGHTS:

                getVehicleLightConstantValue(settingId, propertyValue);
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS:

                getVehicleUnitConstantValue(settingId, propertyValue);
                break;

            case VsmServiceInterfaceConstants.Kind.MIRRORS:

                getVehicleMirrorsConstantValue(settingId, propertyValue);
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK:

                getVehicleDoorConstantValue(settingId, propertyValue);
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE:

                getVehicleSafetyConstantValue(settingId, propertyValue);
                break;

            case VsmServiceInterfaceConstants.Kind.AUDIO:

                getAudioConstantValue(settingId, propertyValue);
                break;

            case VsmServiceInterfaceConstants.Kind.SEATS_COMFORT:

                getSeatsComfortConstantValue(settingId, propertyValue);
                break;

            case VsmServiceInterfaceConstants.Kind.BRAKES:

                getVehicleBrakesConstantValue(settingId, propertyValue);
                break;

            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS:

                getVehicleKeyOffOptionsConstantValue(settingId, propertyValue);
                break;

            case VsmServiceInterfaceConstants.Kind.SUSPENSION:

                getVehicleSuspensionConstantValue(settingId, propertyValue);
                break;

            case VsmServiceInterfaceConstants.Kind.DISPLAY:

                getDisplayConstantValue(settingId, propertyValue);

                break;
            case VsmServiceInterfaceConstants.Kind.TRAILER_MAIN_SETTING:

                getTrailerConstantValues(settingId, propertyValue);
                break;

            case Kind.KEY_SENSE:
                getVehicleKeySenseConstantValue(settingId, propertyValue);
                break;

            case VsmServiceInterfaceConstants.Kind.AUX_SWITCHES:

                getAuxSwitchesConstantValue(settingId, propertyValue);
                break;

            default:
                break;

        }
        exitLog();

    }

    /**
     * @param settingId     : setting id.
     * @param propertyValue : property value.
     * @brief Method to get the vehicle service property constant.
     */
    public void getVehicleServicePropertyConstant(int settingId, byte propertyValue) {
        switch (settingId) {
            case VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING:
            case VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS:
            case VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS:
            case VsmServiceInterfaceConstants.Kind.LIGHT_ADAPTIVE_FRONT_LIGHTS:
            case VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS:
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY:
            case VsmServiceInterfaceConstants.Kind.PROXIMITY_WU:
            case VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS:
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY:
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH:
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS:
            case VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL:
            case VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR:
            case Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS:
            case VsmServiceInterfaceConstants.Kind.LIGHT_SIGNATURE_LIGHTING:
                getVehicleLightConstantValue(settingId, propertyValue);
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_SIDE_DISTANCE_WARNING:
            case VsmServiceInterfaceConstants.Kind.SDW_SETTING:
            case VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT:
            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING:
            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH:
            case VsmServiceInterfaceConstants.Kind.SAFETY_CHIME_VOLUME:
            case VsmServiceInterfaceConstants.Kind.SDW_CHIME_VOLUME:
            case VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT:
            case VsmServiceInterfaceConstants.Kind.SAFETY_PADDLE_SHIFTERS:
            case VsmServiceInterfaceConstants.Kind.STEER_FEEL:
            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING:
            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY:
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST:
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING:
            case VsmServiceInterfaceConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER:
            case VsmServiceInterfaceConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER_W_OUT_CONFIRMATION:
            case VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION:
            case Kind.SAFETY_POWER_SIDE_STEP:
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME:
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME:
            case VsmServiceInterfaceConstants.Kind.POWER_LEVEL:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH:
            case VsmServiceInterfaceConstants.Kind.NIGHT_VISION:
            case VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT:
            case VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE:
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT:
            case VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT:
            case VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT_WL23:
                getVehicleSafetyConstantValue(settingId, propertyValue);
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION:
            case Kind.UNITS_EV_CONSUMPTION:
            case VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE:
            case VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE:
            case VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE:
            case VsmServiceInterfaceConstants.Kind.UNITS_SPEED:
            case VsmServiceInterfaceConstants.Kind.TORQUE_UNIT:
            case Kind.HP_UNITS:
                getVehicleUnitConstantValue(settingId, propertyValue);
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY:
            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION:
            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_UNLOCK:
            case VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK:
            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK:
            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START:
            case VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS:
            case VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT:
            case Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK:
            case VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE:
            case VsmServiceInterfaceConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT:
            case VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK:
            case VsmServiceInterfaceConstants.Kind.DOORS_FLASH_LIGHTS_WITH_LOCK:
            case VsmServiceInterfaceConstants.Kind.E_CHARGE_SOC_RANGE:
            case VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_SLIDING_DOOR:
            case VsmServiceInterfaceConstants.Kind.DOORS_SLIDING_DOOR_ALERT:
                getVehicleDoorConstantValue(settingId, propertyValue);
                break;

            case VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR:
            case VsmServiceInterfaceConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE:
            case VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD:
                getVehicleMirrorsConstantValue(settingId, propertyValue);
                break;
            case VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT:
            case VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT:
                getSeatsComfortConstantValue(settingId, propertyValue);
                break;

            case Kind.SUSPENSION_SOUND_HORN_WITH_LOWER:
            case Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES:
            case Kind.SUSPENSION_AERO_MODE:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_AUXILIARY_MODE:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_TIRE_JACK_MODE:
            case Kind.SUSPENSION_TRANSPORT_MODE:
            case Kind.SUSPENSION_WHEEL_ALIGNMENT:
            case Kind.SUSPENSION_DEFAULT_RIDE_HEIGHT:
                getVehicleSuspensionConstantValue(settingId, propertyValue);
                break;

            case VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24:
            case VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE:
            case VsmServiceInterfaceConstants.Kind.SAFETY_HILL_START_ASSIST:
            case Kind.TIRE_FILL_ALERT:
            case VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_ACCENT_LIGHTING:
            case Kind.DISPLAY_PHONE_REPETITION:
            case Kind.NAVIGATION_REPETITION:
            case Kind.CAMERA_DYNAMIC_GRID:
            case Kind.BACKUP_CAMERA_DELAY:
            case Kind.E_SAVE:
            case Kind.STEERING_WHEEL_VIBRATION:
            case Kind.SVC_DELAY:
            case Kind.SVC_GUIDELINES:
            case Kind.SAFETY_TRAFFIC_SIGN_INFORMATION:
            case Kind.BRAKES_HOLD_N_GO:
            case Kind.READY_TO_DRIVE_POP_UP:
            case Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB:
            case Kind.VIRTUAL_WALL:
            case Kind.FORWARD_CAMERA_GUIDELINES:

                mPropertyValueMap.put(settingId, (int) propertyValue);
                break;
            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY:
            case Kind.EASY_EXIT_D:
                getVehicleKeyOffOptionsConstantValue(settingId, propertyValue);
                break;
            case Kind.DISPLAY_AUTOSHOW_OFF_ROAD:
            case Kind.UNIT_SET:
                getDisplayConstantValue(settingId, propertyValue);
                break;
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE:
                setPamAlertVolume(settingId, propertyValue);
                break;
            case Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY:
            case Kind.KEYSENSE_FORWARD_COLLISION_WARNING:
            case Kind.KEYSENSE_BLIND_SPOT_ALERT:
            case Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED:
            case Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT:
            case Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE:
                getVehicleKeySenseConstantValue(settingId, propertyValue);
                break;

            case Kind.AUX_ONE_TYPE:
            case Kind.AUX_ONE_POWER_SOURCE:
            case Kind.AUX_ONE_RECALL_LAST_STATE:
            case Kind.AUX_TWO_TYPE:
            case Kind.AUX_TWO_POWER_SOURCE:
            case Kind.AUX_TWO_RECALL_LAST_STATE:
            case Kind.AUX_THREE_TYPE:
            case Kind.AUX_THREE_POWER_SOURCE:
            case Kind.AUX_THREE_RECALL_LAST_STATE:
            case Kind.AUX_FOUR_TYPE:
            case Kind.AUX_FOUR_POWER_SOURCE:
            case Kind.AUX_FOUR_RECALL_LAST_STATE:
            case Kind.AUX_FIVE_TYPE:
            case Kind.AUX_FIVE_POWER_SOURCE:
            case Kind.AUX_FIVE_RECALL_LAST_STATE:
            case Kind.AUX_SIX_TYPE:
            case Kind.AUX_SIX_POWER_SOURCE:
            case Kind.AUX_SIX_RECALL_LAST_STATE:
                getAuxSwitchesConstantValue(settingId, propertyValue);
                break;

            default:
                break;
        }
    }

    /**
     * @param settingId    : setting id
     * @param settingValue : setting value
     * @brief Method to set Pam alert volume
     */
    public void setPamAlertVolume(int settingId, int settingValue) {
        if (getVehicleModel() == VehicleModel.G_CHEROKEE) {
            if (settingValue == CpuComServiceConstants.PamAlertMode.SOUND) {
                mPropertyValueMap.put(settingId, VehicleServiceConstants.PamAlertModeWl.WARNING_BRAKE);
            } else if (settingValue == CpuComServiceConstants.PamAlertMode.OFF) {
                mPropertyValueMap.put(settingId, VehicleServiceConstants.PamAlertModeWl.WARNING);
            } else {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                    "setPamAlertVolume, G_CHEROKEE  settingValue: " + settingValue);
            }
        } else {
            if (settingValue == CpuComServiceConstants.PamAlertMode.SOUND) {
                mPropertyValueMap.put(settingId, VehicleServiceConstants.PamAlertMode.SOUND);
            } else if (settingValue == CpuComServiceConstants.PamAlertMode.SOUND_DISPLAY) {
                mPropertyValueMap.put(settingId, VehicleServiceConstants.PamAlertMode.SOUND_DISPLAY);
            } else {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                    "setPamAlertVolume, settingValue: " + settingValue);
            }
        }
    }

    /**
     * @return HashMap : set of property values
     * @brief Method to get the property value constant
     */
    public HashMap<Integer, Integer> getPropertyValueMap() {
        return mPropertyValueMap;
    }

    /**
     * @brief Method to reset the distance unit value while clear personal data
     */
    public void setPropertyValueMap(HashMap<Integer, Integer> settingData) {
        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE,
            settingData.get(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE));
    }

    /**
     * @param settingId    : setting ID
     * @param settingValue : settingValue
     * @brief Method to reset the distance unit value while clear personal data
     */
    public void setPropertyValueMap(int settingId, int settingValue) {
        TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
            "setStatus PropertyValueMap settingId : " + settingId + " VALUE :"
                + settingValue);
        mPropertyValueMap.put(settingId, settingValue);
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

            case Kind.KEY_SENSE:

                propertyValueConstant = getCpuComKeysenseConstantValue(settingId, settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHTS:

                propertyValueConstant = getCpuComLightConstantValue(settingId, settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS:

                propertyValueConstant = getCpuComUnitConstantValue(settingId, settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.MIRRORS:

                propertyValueConstant = getCpuComMirrorConstantValue(settingId, settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK:

                propertyValueConstant = getCpuComDoorConstantValue(settingId, settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE:
                propertyValueConstant = getCpuComSafetyConstantValue(settingId, settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.AUDIO:

                propertyValueConstant = getCpuComAudioConstantValue(settingId, settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.CLOCK_AND_DATE:

                propertyValueConstant = getCpuComClockAndDateConstantValue(settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.CAMERA:

                propertyValueConstant = getCpuComCameraConstantValue(settingId, settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.LANGUAGE:

                propertyValueConstant = getCpuComLanguageConstantValue(settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.BRAKES:

                propertyValueConstant = getCpuComBrakeConstantValue(settingId, settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.SEATS_COMFORT:

                propertyValueConstant = getCpuComSeatsComfortConstantValue(settingId, settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS:

                propertyValueConstant = getCpuComKeyOffConstantValue(settingId, settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.SUSPENSION:

                propertyValueConstant = getCpuComSuspensionConstantValue(settingId, settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.DISPLAY:

                propertyValueConstant = getCpuComDisplayConstantValue(settingId, settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME:

                propertyValueConstant = getCpuPamAlertFrontConstantValue(settingId, settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME:

                propertyValueConstant = getCpuPamAlertRearConstantValue(settingId, settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.TRAILER_MAIN_SETTING:

                propertyValueConstant = getCpuComTrailerNameConstantValue(settingId, settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS:

                propertyValueConstant = getCpuComEcMirrorConstantValue(settingId, settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE:

                propertyValueConstant = getCpuComEcMirrorConstantValue(settingId, settingValue);
                break;


            case VsmServiceInterfaceConstants.Kind.AUX_SWITCHES:
                propertyValueConstant = getCpuComAuxSwitchesValue(settingId, settingValue);
                break;


            default:
                propertyValueConstant = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
                break;
        }
        exitLog();
        return propertyValueConstant;
    }

    /**
     * @param settingId : property type.
     * @return byte : byte value
     * @brief Method to get the display service property constant.
     */
    private byte getCpuComDisplayConstantValue(int settingId, int settingValue) {
        entryLog();
        byte value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
        switch (settingId) {

            case VsmServiceInterfaceConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD:
                if (settingValue == CpuComServiceConstants.AutoShowOff.OFF) {
                    value = VsmServiceConstants.DisplayAutoShowOff.OFF;
                } else if (settingValue == CpuComServiceConstants.AutoShowOff.FORWARD_FACING_CAM) {
                    value = VsmServiceConstants.DisplayAutoShowOff.FORWARD_FACING_CAM;
                } else if (settingValue == CpuComServiceConstants.AutoShowOff.NONE) {
                    value = VsmServiceConstants.DisplayAutoShowOff.NONE;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            case VsmServiceInterfaceConstants.Kind.UNIT_SET:

                if (getVehicleModel() == VehicleModel.DS) {

                    TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                        "UnitSet settingValue : " + settingValue);

                    if (settingValue == VsmServiceConstants.UnitSet.METRIC) {
                        value = CpuComServiceConstants.UnitSet.METRIC;
                    } else if (settingValue == VsmServiceConstants.UnitSet.US) {
                        value = CpuComServiceConstants.UnitSet.US;
                    } else {
                        TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                    }
                }
                break;

            default:
                value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
                break;
        }
        exitLog();
        return value;
    }


    /**
     * @param settingId     : setting id.
     * @param propertyValue : property value.
     * @brief Method to get the vehicle service property constant for keysense feature.
     */
    private void getVehicleKeySenseConstantValue(int settingId, byte propertyValue) {
        entryLog();
        int teenKeyPresent = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.KEY_SENSE_TEEN_KEY_PRESENCE);
        TraceLog.log(Log.WARN, "Util:", "getVehicleKeySenseConstantValue() Setting Id"
                + settingId + "Value:" + propertyValue + "Teen Key:getVehicleKeySenseConstantValue-" + teenKeyPresent);
        switch (settingId) {
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY:
                if (isPNetArchitecture()) {
                    if (propertyValue == CpuComServiceConstants.ForwardCollisionSensitivityPNetRu.NEAR) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY,
                            VehicleServiceConstants.ForwardCollisionSensitivityRuId.NEAR);
                        if (teenKeyPresent == VehicleServiceConstants.DEFAULT_SETTING_VALUE_TRUE) {
                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                                VehicleServiceConstants.ForwardCollisionSensitivityId.NEAR);
                            TraceLog.log(Log.WARN, "Key_sense", "Teen Key:ForwardCollisionSensitivityId.NEAR");
                        }
                    } else if (propertyValue == CpuComServiceConstants.ForwardCollisionSensitivityPNetRu.FAR) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .KEYSENSE_FORWARD_COLLISION_SENSITIVITY,
                            VehicleServiceConstants.ForwardCollisionSensitivityRuId.MED);
                        if (teenKeyPresent == VehicleServiceConstants.DEFAULT_SETTING_VALUE_TRUE) {
                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                                VehicleServiceConstants.ForwardCollisionSensitivityId.FAR);
                            TraceLog.log(Log.WARN, "Key_sense", "Teen Key:ForwardCollisionSensitivityId.FAR");
                        }
                    } else if (propertyValue == CpuComServiceConstants.ForwardCollisionSensitivityPNetRu.MED) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .KEYSENSE_FORWARD_COLLISION_SENSITIVITY,
                            VehicleServiceConstants.ForwardCollisionSensitivityRuId.FAR);
                        if (teenKeyPresent == VehicleServiceConstants.DEFAULT_SETTING_VALUE_TRUE) {
                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                                VehicleServiceConstants.ForwardCollisionSensitivityId.MED);
                            TraceLog.log(Log.WARN, "Key_sense", "Teen Key:ForwardCollisionSensitivityId.MED");
                        }
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET RU FORWARD_COLLISION_SENSITIVITY, VALUE :" + propertyValue);
                    }
                }
                break;
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_WARNING:
                if (isPNetArchitecture()) {
                    if (propertyValue == CpuComServiceConstants.ForwardCollisionWarningPNetRu.OFF) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .KEYSENSE_FORWARD_COLLISION_WARNING,
                            VehicleServiceConstants.ForwardCollisionWarningRuId.OFF);
                        if (teenKeyPresent == VehicleServiceConstants.DEFAULT_SETTING_VALUE_TRUE) {
                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                    .FORWARD_COLLISION_WARNING,
                                VehicleServiceConstants.ForwardCollisionWarningId.AUDIO_OR_BREAK);
                            TraceLog.log(Log.WARN, "Key_sense", "ForwardCollisionWarningId.AUDIO_OR_BREAK");
                        }
                    } else if (propertyValue == CpuComServiceConstants.ForwardCollisionWarningPNetRu.ON) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .KEYSENSE_FORWARD_COLLISION_WARNING,
                            VehicleServiceConstants.ForwardCollisionWarningRuId.ON);
                        if (teenKeyPresent == VehicleServiceConstants.DEFAULT_SETTING_VALUE_TRUE) {
                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                    .FORWARD_COLLISION_WARNING,
                                VehicleServiceConstants.ForwardCollisionWarningId.AUDIO_AND_BREAK);
                            TraceLog.log(Log.WARN, "Key_sense", "ForwardCollisionWarningId.AUDIO_AND_BREAK");

                        }
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET RU FORWARD_COLLISION_SENSITIVITY, VALUE :" + propertyValue);
                    }
                }
                break;
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE:
                if (propertyValue == CpuComServiceConstants.KeySenseFuelPopup.ON) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE, (int) VehicleServiceConstants
                        .KeySenseFuelPopup.ON);
                } else if (propertyValue == CpuComServiceConstants.KeySenseFuelPopup.OFF) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE, (int) VehicleServiceConstants.KeySenseFuelPopup
                        .OFF);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE, VALUE :" + propertyValue);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT:
                if (propertyValue == CpuComServiceConstants.KeySenseEarlyFuelWarning.ON) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .KEYSENSE_EARLIER_LOW_FUEL_ALERT, (int) VehicleServiceConstants
                        .KeySenseEarlyFuelWarning.ON);
                } else if (propertyValue == CpuComServiceConstants.KeySenseEarlyFuelWarning.OFF) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .KEYSENSE_EARLIER_LOW_FUEL_ALERT, (int) VehicleServiceConstants.KeySenseEarlyFuelWarning
                        .OFF);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "KEYSENSE_EARLIER_LOW_FUEL_ALERT, VALUE :" + propertyValue);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_BLIND_SPOT_ALERT:
                if (isPNetArchitecture()) {
                    if (propertyValue == CpuComServiceConstants.BlindSpotAlertPNetRu.ENB_LED) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .KEYSENSE_BLIND_SPOT_ALERT,
                            VehicleServiceConstants.BlindSpotAlertRuId.NT_ENB);
                        if (teenKeyPresent == VehicleServiceConstants.DEFAULT_SETTING_VALUE_TRUE) {
                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                    .SAFETY_BLIND_SPOT_ALERT,
                                VehicleServiceConstants.BlindSpotAlertRuId.ENB_LED);
                            TraceLog.log(Log.INFO, "Key_sense",
                                    "ehicleServiceConstants.BlindSpotAlertRuId.ENB_LED");

                        }
                    } else if (propertyValue == CpuComServiceConstants.BlindSpotAlertPNetRu.ENB_LED_CHM) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .KEYSENSE_BLIND_SPOT_ALERT,
                            VehicleServiceConstants.BlindSpotAlertRuId.ENB_LED);

                        if (teenKeyPresent == VehicleServiceConstants.DEFAULT_SETTING_VALUE_TRUE) {
                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                    .SAFETY_BLIND_SPOT_ALERT,
                                VehicleServiceConstants.BlindSpotAlertRuId.ENB_LED_CHM);
                            TraceLog.log(Log.INFO, "Key_sense",
                                "ehicleServiceConstants.BlindSpotAlertRuId.ENB_LED_CHM");

                        }
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET RU BLIND_SPOT_ALERT, VALUE :" + propertyValue);
                    }
                }
                break;
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED:
                if (isPNetArchitecture()) {
                    if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.COUNTRY_CODE_PNET_VEHICLE)
                        == VsmServiceInterfaceConstants.CountryCode.UNITED_STATES_OF_AMERICA) {
                        TraceLog.log(Log.WARN, "Util:", "getVehicleKeySenseConstantValue():USA");
                        if (propertyValue == CpuComServiceConstants.SpeedLimitterPNetRu.OPT1) {

                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                    .KEYSENSE_MAXIMUM_VEHICLE_SPEED,
                                VehicleServiceConstants.SpeedLimiterUsARuId.OPT1);
                        } else if (propertyValue == CpuComServiceConstants.SpeedLimitterPNetRu.OPT2) {

                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                    .KEYSENSE_MAXIMUM_VEHICLE_SPEED,
                                VehicleServiceConstants.SpeedLimiterUsARuId.OPT2);
                        } else if (propertyValue == CpuComServiceConstants.SpeedLimitterPNetRu.OPT3) {

                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                    .KEYSENSE_MAXIMUM_VEHICLE_SPEED,
                                VehicleServiceConstants.SpeedLimiterUsARuId.OPT3);
                        } else if (propertyValue == CpuComServiceConstants.SpeedLimitterPNetRu.OPT4) {

                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                    .KEYSENSE_MAXIMUM_VEHICLE_SPEED,
                                VehicleServiceConstants.SpeedLimiterUsARuId.OPT4);
                        } else if (propertyValue == CpuComServiceConstants.SpeedLimitterPNetRu.OPT5) {

                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                    .KEYSENSE_MAXIMUM_VEHICLE_SPEED,
                                VehicleServiceConstants.SpeedLimiterUsARuId.OPT5);
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "PNET RU Max Vehicle Speed Value :" + propertyValue);
                        }
                    } else {
                        TraceLog.log(Log.WARN, "Util:", "getVehicleKeySenseConstantValue():Other than USA");
                        if (propertyValue == CpuComServiceConstants.SpeedLimitterPNetRu.OPT1) {

                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                    .KEYSENSE_MAXIMUM_VEHICLE_SPEED,
                                VehicleServiceConstants.SpeedLimiterRuId.OPT1);
                        } else if (propertyValue == CpuComServiceConstants.SpeedLimitterPNetRu.OPT2) {

                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                    .KEYSENSE_MAXIMUM_VEHICLE_SPEED,
                                VehicleServiceConstants.SpeedLimiterRuId.OPT2);
                        } else if (propertyValue == CpuComServiceConstants.SpeedLimitterPNetRu.OPT3) {

                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                    .KEYSENSE_MAXIMUM_VEHICLE_SPEED,
                                VehicleServiceConstants.SpeedLimiterRuId.OPT3);
                        } else if (propertyValue == CpuComServiceConstants.SpeedLimitterPNetRu.OPT4) {

                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                    .KEYSENSE_MAXIMUM_VEHICLE_SPEED,
                                VehicleServiceConstants.SpeedLimiterRuId.OPT4);
                        } else if (propertyValue == CpuComServiceConstants.SpeedLimitterPNetRu.OPT5) {

                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                    .KEYSENSE_MAXIMUM_VEHICLE_SPEED,
                                VehicleServiceConstants.SpeedLimiterRuId.OPT5);
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "PNET RU Max Vehicle Speed Value  :" + propertyValue);
                        }
                    }

                }
                break;
            default:
                break;
        }
    }

    /**
     * @param settingId : property type.
     * @return byte : byte value
     * @brief Method to get the display service property constant.
     */
    private byte getCpuComTrailerNameConstantValue(int settingId, int settingValue) {
        entryLog();
        byte value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
        switch (settingId) {
            case Kind.TRAILER_SETTING_CURRENT_TRAILER:
                if (isDT25()) {
                    value = (byte) settingValue;
                } else {
                    if (settingValue == VsmServiceConstants.TrailerSettingsCurrentTrailer.T1) {
                        value = CpuComServiceConstants.TrailerSettingsCurrentTrailer.T1;

                    } else if (settingValue == VsmServiceConstants.TrailerSettingsCurrentTrailer.T2) {
                        value = CpuComServiceConstants.TrailerSettingsCurrentTrailer.T2;
                    } else if (settingValue == VsmServiceConstants.TrailerSettingsCurrentTrailer.T3) {
                        value = CpuComServiceConstants.TrailerSettingsCurrentTrailer.T3;
                    } else if (settingValue == VsmServiceConstants.TrailerSettingsCurrentTrailer.T4) {
                        value = CpuComServiceConstants.TrailerSettingsCurrentTrailer.T4;
                    } else {
                        TraceLog.log(Log.INFO, "TRAILER_SETTING_CURRENT_TRAILER", "NOT EXPECTED VALUE");
                    }
                }
                break;

            case Kind.TRAILER_SETTING_TRAILER_NAME:
                if (isDT25()) {
                    if (settingValue >= VsmServiceConstants.TrailerSettingsTrailerNameDT25.GOOSE) {
                        value = (byte) (settingValue + 1);
                    } else {
                        value = (byte) settingValue;
                    }
                } else {
                    if (settingValue == VsmServiceConstants.TrailerSettingsTrailerName.JETSKI + 1) {
                        value = CpuComServiceConstants.TrailerSettingsTrailerName.JETSKI;
                    } else if (settingValue == VsmServiceConstants.TrailerSettingsTrailerName.LIVESTOCK + 1) {
                        value = CpuComServiceConstants.TrailerSettingsTrailerName.LIVESTOCK;
                    } else {
                        value = (byte) settingValue;
                    }
                }
                break;

            case Kind.NUMBER_OF_TIRES:
                if (settingValue == VsmServiceConstants.NumberOfTires.TWO_TIRES) {
                    value = CpuComServiceConstants.NumberOfTires.TWO_TIRES;
                } else if (settingValue == VsmServiceConstants.NumberOfTires.FOUR_TIRES) {
                    value = CpuComServiceConstants.NumberOfTires.FOUR_TIRES;
                } else if (settingValue == VsmServiceConstants.NumberOfTires.SIX_TIRES) {
                    value = CpuComServiceConstants.NumberOfTires.SIX_TIRES;
                } else if (settingValue == VsmServiceConstants.NumberOfTires.EIGHT_TIRES) {
                    value = CpuComServiceConstants.NumberOfTires.EIGHT_TIRES;
                } else if (settingValue == VsmServiceConstants.NumberOfTires.TWELVE_TIRES) {
                    value = CpuComServiceConstants.NumberOfTires.TWELVE_TIRES;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            default:
                value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
                break;
        }
        exitLog();
        return value;
    }

    /**
     * @param settingId : property type.
     * @return byte : byte value
     * @brief Method to get the Ec Mirror property constant.
     */
    private byte getCpuComEcMirrorConstantValue(int settingId, int settingValue) {
        entryLog();
        byte value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
        TraceLog.log("getCpuComEcMirrorConstantValue", "settingId" + settingId + "settingValue" + settingValue);
        switch (settingId) {

            case VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS:
                if (settingValue == VehicleControlServiceConstants.EcMirrorDim.ENABLE) {
                    value = CpuComServiceConstants.EcMirrorDim.ENABLE;
                } else if (settingValue == VehicleControlServiceConstants.EcMirrorDim.DISABLE) {
                    value = CpuComServiceConstants.EcMirrorDim.DISABLE;
                } else if (settingValue == VehicleControlServiceConstants.EcMirrorDim.DEFAULT) {
                    value = CpuComServiceConstants.EcMirrorDim.DEFAULT;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE:
                if (settingValue == VehicleControlServiceConstants.BedLoweringModeStatus.ON) {
                    value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                } else if (settingValue == VehicleControlServiceConstants.BedLoweringModeStatus.OFF) {
                    value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            default:
                value = CpuComServiceConstants.EcMirrorDim.DEFAULT;
                break;
        }
        exitLog();
        return value;
    }

    /**
     * @brief Method to get the Aux switch constant.
     * @param settingId : property type.
     * @return byte : byte value
     */
    private byte getCpuComAuxSwitchesValue(int settingId, int settingValue) {
        entryLog();
        byte value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
        switch (settingId) {

            case Kind.AUX_ONE_TYPE:
            case Kind.AUX_TWO_TYPE:
            case Kind.AUX_THREE_TYPE:
            case Kind.AUX_FOUR_TYPE:
            case Kind.AUX_FIVE_TYPE:
            case Kind.AUX_SIX_TYPE:
                if (settingValue == VehicleServiceConstants.AuxSwitchesType.MOMENTARY) {
                    value = CpuComServiceConstants.AuxSwitchesType.MOMENTARY;
                } else if (settingValue == VehicleServiceConstants.AuxSwitchesType.LATCHING) {
                    value = CpuComServiceConstants.AuxSwitchesType.LATCHING;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            case Kind.AUX_ONE_POWER_SOURCE:
            case Kind.AUX_TWO_POWER_SOURCE:
            case Kind.AUX_THREE_POWER_SOURCE:
            case Kind.AUX_FOUR_POWER_SOURCE:
            case Kind.AUX_FIVE_POWER_SOURCE:
            case Kind.AUX_SIX_POWER_SOURCE:
                if (settingValue == VehicleServiceConstants.AuxSwitchesPowerSource.IGNITION) {
                    value = CpuComServiceConstants.AuxSwitchesPowerSource.IGNITION;
                } else if (settingValue == VehicleServiceConstants.AuxSwitchesPowerSource.BATTERY) {
                    value = CpuComServiceConstants.AuxSwitchesPowerSource.BATTERY;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            case Kind.AUX_ONE_RECALL_LAST_STATE:
            case Kind.AUX_TWO_RECALL_LAST_STATE:
            case Kind.AUX_THREE_RECALL_LAST_STATE:
            case Kind.AUX_FOUR_RECALL_LAST_STATE:
            case Kind.AUX_FIVE_RECALL_LAST_STATE:
            case Kind.AUX_SIX_RECALL_LAST_STATE:
                if (settingValue == VehicleServiceConstants.AuxSwitchesRecallLastState.OFF) {
                    value = CpuComServiceConstants.AuxSwitchesRecallLastState.OFF;
                } else if (settingValue == VehicleServiceConstants.AuxSwitchesRecallLastState.ON) {
                    value = CpuComServiceConstants.AuxSwitchesRecallLastState.ON;
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            default:
                value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
                break;
        }
        exitLog();
        return value;
    }

    /**
     * @param settingId : property type.
     * @return byte : byte value
     * @brief Method to get the display service property constant.
     */
    private byte getCpuPamAlertFrontConstantValue(int settingId, int settingValue) {
        entryLog();
        int screenSize = ScreenResolution.getInstance(mContext).getScreenSize();
        byte value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
        if (screenSize == CommonControlConstants.ScreenSize.TEN_INCH) {
            switch (settingId) {

                case VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME:
                    if (settingValue == CpuComServiceConstants.PamAlertVolumeFront.LOW) {
                        value = VsmServiceConstants.PamAlertVolumeFrontId.LOW;
                    } else if (settingValue == CpuComServiceConstants.PamAlertVolumeFront.MED) {
                        value = VsmServiceConstants.PamAlertVolumeFrontId.MED;
                    } else if (settingValue == CpuComServiceConstants.PamAlertVolumeFront.HIGH) {
                        value = VsmServiceConstants.PamAlertVolumeFrontId.HIGH;
                    } else {
                        TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                    }
                    break;


                default:
                    value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
                    break;
            }
        }
        exitLog();
        return value;
    }

    /**
     * @param settingId : property type.
     * @return byte : byte value
     * @brief Method to get the display service property constant.
     */
    private byte getCpuPamAlertRearConstantValue(int settingId, int settingValue) {
        entryLog();
        int screenSize = ScreenResolution.getInstance(mContext).getScreenSize();
        byte value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
        if (screenSize == CommonControlConstants.ScreenSize.TEN_INCH) {
            switch (settingId) {

                case VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME:
                    if (settingValue == CpuComServiceConstants.PamAlertVolumeRear.LOW) {
                        value = VsmServiceConstants.PamAlertVolumeRearId.LOW;
                    } else if (settingValue == CpuComServiceConstants.PamAlertVolumeRear.MED) {
                        value = VsmServiceConstants.PamAlertVolumeRearId.MED;
                    } else if (settingValue == CpuComServiceConstants.PamAlertVolumeRear.HIGH) {
                        value = VsmServiceConstants.PamAlertVolumeRearId.HIGH;
                    } else {
                        TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                    }
                    break;


                default:
                    value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
                    break;
            }
        }
        exitLog();
        return value;
    }

    /**
     * @param settingId    : setting id.
     * @param settingValue : property value.
     * @return byte : byte value as per setting id
     * @brief Method to get the cpucom service property constant for keysense feature.
     */
    private byte getCpuComKeysenseConstantValue(int settingId, int settingValue) {
        entryLog();
        TraceLog.log(Log.WARN, "Util", "getCpuComKeysenseConstantValue() SettingId:"
                + settingId + "SettingValue:" + settingValue);
        byte value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
        switch (settingId) {
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY:

                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.ForwardCollisionSensitivityRuId.NEAR) {
                        value = CpuComServiceConstants.ForwardCollisionSensitivityPNetRu.OFF;
                    } else if (settingValue == VehicleServiceConstants.ForwardCollisionSensitivityRuId
                        .MED) {
                        value = CpuComServiceConstants.ForwardCollisionSensitivityPNetRu.NEAR;
                    } else if (settingValue == VehicleServiceConstants.ForwardCollisionSensitivityRuId
                        .FAR) {
                        value = CpuComServiceConstants.ForwardCollisionSensitivityPNetRu.MED;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "FORWARD_COLLISION_SENSITIVITY VALUE :" + settingValue);
                    }
                }
                break;
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_WARNING:
                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.ForwardCollisionWarningRuId.OFF) {
                        value = CpuComServiceConstants.ForwardCollisionWarningPNetRu.OFF;
                    } else if (settingValue == VehicleServiceConstants.ForwardCollisionWarningRuId.ON) {
                        value = CpuComServiceConstants.ForwardCollisionWarningPNetRu.ON;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "FORWARD_COLLISION_WARNING VALUE :" + settingValue);
                    }
                }
                break;
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_BLIND_SPOT_ALERT:

                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.BlindSpotAlertRuId.NT_ENB) {
                        value = CpuComServiceConstants.BlindSpotAlertPNetRu.ENB_LED;
                    } else if (settingValue == VehicleServiceConstants.BlindSpotAlertRuId.ENB_LED) {
                        value = CpuComServiceConstants.BlindSpotAlertPNetRu.ENB_LED_CHM;
                    } else if (settingValue == VehicleServiceConstants.BlindSpotAlertRuId.ENB_LED_CHM) {
                        value = CpuComServiceConstants.BlindSpotAlertPNetRu.ENB_LED_CHM;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "BLIND_SPOT_ALERT VALUE :" + settingValue);
                    }
                }
                break;
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE:
                if (settingValue == VehicleServiceConstants.KeySenseFuelPopup.OFF) {
                    value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                } else if (settingValue == VehicleServiceConstants.KeySenseFuelPopup.ON) {
                    value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE, VALUE :"
                            + settingValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT:
                if (settingValue == VehicleServiceConstants.KeySenseEarlyFuelWarning.OFF) {
                    value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                } else if (settingValue == VehicleServiceConstants.KeySenseEarlyFuelWarning.ON) {
                    value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "KEYSENSE_EARLIER_LOW_FUEL_ALERT, VALUE :"
                            + settingValue);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED:
                if (isPNetArchitecture()) {
                    if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.COUNTRY_CODE_PNET_VEHICLE)
                        == VsmServiceInterfaceConstants.CountryCode.UNITED_STATES_OF_AMERICA) {

                        if (settingValue == VehicleServiceConstants.SpeedLimiterUsARuId.NT_OPT) {
                            value = CpuComServiceConstants.SpeedLimitterPNetRu.NT_OPT;
                        } else if (settingValue == VehicleServiceConstants.SpeedLimiterUsARuId.OPT1) {
                            value = CpuComServiceConstants.SpeedLimitterPNetRu.OPT1;
                        } else if (settingValue == VehicleServiceConstants.SpeedLimiterUsARuId.OPT2) {
                            value = CpuComServiceConstants.SpeedLimitterPNetRu.OPT2;
                        } else if (settingValue == VehicleServiceConstants.SpeedLimiterUsARuId.OPT3) {
                            value = CpuComServiceConstants.SpeedLimitterPNetRu.OPT3;
                        } else if (settingValue == VehicleServiceConstants.SpeedLimiterUsARuId.OPT4) {
                            value = CpuComServiceConstants.SpeedLimitterPNetRu.OPT4;
                        } else if (settingValue == VehicleServiceConstants.SpeedLimiterUsARuId.OPT5) {
                            value = CpuComServiceConstants.SpeedLimitterPNetRu.OPT5;
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "Speed Limiter Value :" + settingValue);
                        }
                    } else {
                        if (settingValue == VehicleServiceConstants.SpeedLimiterRuId.NT_OPT) {
                            value = CpuComServiceConstants.SpeedLimitterPNetRu.NT_OPT;
                        } else if (settingValue == VehicleServiceConstants.SpeedLimiterRuId.OPT1) {
                            value = CpuComServiceConstants.SpeedLimitterPNetRu.OPT1;
                        } else if (settingValue == VehicleServiceConstants.SpeedLimiterRuId.OPT2) {
                            value = CpuComServiceConstants.SpeedLimitterPNetRu.OPT2;
                        } else if (settingValue == VehicleServiceConstants.SpeedLimiterRuId.OPT3) {
                            value = CpuComServiceConstants.SpeedLimitterPNetRu.OPT3;
                        } else if (settingValue == VehicleServiceConstants.SpeedLimiterRuId.OPT4) {
                            value = CpuComServiceConstants.SpeedLimitterPNetRu.OPT4;
                        } else if (settingValue == VehicleServiceConstants.SpeedLimiterRuId.OPT5) {
                            value = CpuComServiceConstants.SpeedLimitterPNetRu.OPT5;
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "Speed Limiter Value :" + settingValue);
                        }
                    }

                }
                break;
            default:
                value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
                break;
        }
        exitLog();
        TraceLog.log(Log.WARN, "Util", "getCpuComKeysenseConstantValue():Changed Value:" + value);
        return value;
    }

    /**
     * @param propertyType : property type.
     * @return byte : byte value
     * @brief Method to get the controls service property constant.
     */
    @Override
    public byte getControlsServicePropertyConstant(int propertyType) {
        entryLog();

        int propertyValueConstant = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
        switch (propertyType) {

            case VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_FILL_ALERT:
                if (mVehicleControlsPropertyValueMap.containsKey(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_FILL_ALERT)) {
                    propertyValueConstant = mVehicleControlsPropertyValueMap.get(propertyType);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_FRONT_AXLE:
                if (mVehicleControlsPropertyValueMap.containsKey(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_FRONT_AXLE)) {
                    propertyValueConstant = mVehicleControlsPropertyValueMap.get(propertyType);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_REAR_AXLE:
                if (mVehicleControlsPropertyValueMap.containsKey(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_REAR_AXLE)) {
                    propertyValueConstant = mVehicleControlsPropertyValueMap.get(propertyType);
                }
                break;
            case Kind.TIRE_PRESSURE_FRONT_AXLE_1:
                if (mVehicleControlsPropertyValueMap.containsKey(Kind.TIRE_PRESSURE_FRONT_AXLE_1)) {
                    propertyValueConstant = mVehicleControlsPropertyValueMap.get(propertyType);
                }
                break;
            case Kind.TIRE_PRESSURE_REAR_AXLE_1:
                if (mVehicleControlsPropertyValueMap.containsKey(Kind.TIRE_PRESSURE_REAR_AXLE_1)) {
                    propertyValueConstant = mVehicleControlsPropertyValueMap.get(propertyType);
                }
                break;
            case Kind.TIRE_PRESSURE_FRONT_AXLE_2:
                if (mVehicleControlsPropertyValueMap.containsKey(Kind.TIRE_PRESSURE_FRONT_AXLE_2)) {
                    propertyValueConstant = mVehicleControlsPropertyValueMap.get(propertyType);
                }
                break;
            case Kind.TIRE_PRESSURE_REAR_AXLE_2:
                if (mVehicleControlsPropertyValueMap.containsKey(Kind.TIRE_PRESSURE_REAR_AXLE_2)) {
                    propertyValueConstant = mVehicleControlsPropertyValueMap.get(propertyType);
                }
                break;
            default:
                propertyValueConstant = VehicleControlServiceInterfaceConstants.INVALID_VALUE;
                break;
        }
        exitLog();
        return (byte) propertyValueConstant;
    }

    /**
     * @param settingId     : setting id.
     * @param propertyValue : property value.
     * @brief Method to get the vehicle service property constant for light feature.
     */
    private void getVehicleLightConstantValue(int settingId, byte propertyValue) {
        entryLog();

        switch (settingId) {

            case VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS:

                if (propertyValue == CpuComServiceConstants.CorneringEnable.TRUE) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_CORNERING_LIGHTS, VehicleServiceConstants
                        .CorneringEnableId.TRUE);
                } else if (propertyValue == CpuComServiceConstants.CorneringEnable.FALSE) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_CORNERING_LIGHTS, VehicleServiceConstants.CorneringEnableId
                        .FALSE);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "LIGHT_CORNERING_LIGHTS, VALUE : " + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR:
                if (propertyValue == CpuComServiceConstants.FlashLightWithSlidingDoor.OFF) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR, VehicleServiceConstants.FlashLightWithSlidingDoor.OFF);
                } else if (propertyValue == CpuComServiceConstants.FlashLightWithSlidingDoor.ON) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR, VehicleServiceConstants.FlashLightWithSlidingDoor.ON);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS:

                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                    "LIGHT_HEADLIGHTS_WITH_WIPERS propertyValue :" + propertyValue);
                if (propertyValue == CpuComServiceConstants.HeadlightWithWipers.ON) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_HEADLIGHTS_WITH_WIPERS, VehicleServiceConstants
                        .HeadlightWithWipers.ON);
                } else if (propertyValue == CpuComServiceConstants.HeadlightWithWipers.OFF) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_HEADLIGHTS_WITH_WIPERS, VehicleServiceConstants.HeadlightWithWipers
                        .OFF);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "LIGHT_HEADLIGHTS_WITH_WIPERS, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY:

                if (propertyValue == CpuComServiceConstants.ExternalLightSensorLevel.LEVEL_3) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_HEADLIGHT_SENSITIVITY, VehicleServiceConstants
                        .ExternalLightSensorLevelId.LEVEL_3);
                } else if (propertyValue == CpuComServiceConstants
                    .ExternalLightSensorLevel.LEVEL_2) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_HEADLIGHT_SENSITIVITY, VehicleServiceConstants
                        .ExternalLightSensorLevelId.LEVEL_2);
                } else if (propertyValue == CpuComServiceConstants.ExternalLightSensorLevel
                    .LEVEL_1) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_HEADLIGHT_SENSITIVITY, VehicleServiceConstants
                        .ExternalLightSensorLevelId.LEVEL_1);
                } else if (propertyValue == CpuComServiceConstants.ExternalLightSensorLevel
                    .LEVEL_0) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_HEADLIGHT_SENSITIVITY, VehicleServiceConstants
                        .ExternalLightSensorLevelId.LEVEL_0);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "LIGHT_HEADLIGHT_SENSITIVITY, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY:

                if (isPNetArchitecture()) {
                    if (propertyValue == CpuComServiceConstants.HeadlightsOffDelayPNet.ZERO_SEC) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .LIGHT_HEADLIGHT_OFF_DELAY, VehicleServiceConstants.HeadlightsOffDelayId
                            .ZERO_SEC);
                    } else if (propertyValue == CpuComServiceConstants.HeadlightsOffDelayPNet.THIRTY_SEC) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .LIGHT_HEADLIGHT_OFF_DELAY, VehicleServiceConstants.HeadlightsOffDelayId
                            .THIRTY_SEC);
                    } else if (propertyValue == CpuComServiceConstants.HeadlightsOffDelayPNet.SIXTY_SEC) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .LIGHT_HEADLIGHT_OFF_DELAY, VehicleServiceConstants.HeadlightsOffDelayId
                            .SIXTY_SEC);
                    } else if (propertyValue == CpuComServiceConstants.HeadlightsOffDelayPNet.NINTY_SEC) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .LIGHT_HEADLIGHT_OFF_DELAY, VehicleServiceConstants.HeadlightsOffDelayId
                            .NINTY_SEC);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET LIGHT_HEADLIGHT_OFF_DELAY, VALUE :" + propertyValue);
                    }
                } else {

                    if (propertyValue == CpuComServiceConstants.HeadlightsOffDelay.ZERO_SEC) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .LIGHT_HEADLIGHT_OFF_DELAY, VehicleServiceConstants.HeadlightsOffDelayId
                            .ZERO_SEC);
                    } else if (propertyValue == CpuComServiceConstants.HeadlightsOffDelay.THIRTY_SEC) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .LIGHT_HEADLIGHT_OFF_DELAY, VehicleServiceConstants.HeadlightsOffDelayId
                            .THIRTY_SEC);
                    } else if (propertyValue == CpuComServiceConstants.HeadlightsOffDelay.SIXTY_SEC) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .LIGHT_HEADLIGHT_OFF_DELAY, VehicleServiceConstants.HeadlightsOffDelayId
                            .SIXTY_SEC);
                    } else if (propertyValue == CpuComServiceConstants.HeadlightsOffDelay.NINTY_SEC) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .LIGHT_HEADLIGHT_OFF_DELAY, VehicleServiceConstants.HeadlightsOffDelayId
                            .NINTY_SEC);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "LIGHT_HEADLIGHT_OFF_DELAY, VALUE :" + propertyValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH:

                if (isPNetArchitecture()) {
                    if (propertyValue == CpuComServiceConstants.HeadlightIlluminationPNet.ZERO_SEC) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH, VehicleServiceConstants.HeadlightIllumination
                            .ZERO_SEC);
                    } else if (propertyValue == CpuComServiceConstants.HeadlightIlluminationPNet.THIRTY_SEC) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH, VehicleServiceConstants.HeadlightIllumination
                            .THIRTY_SEC);
                    } else if (propertyValue == CpuComServiceConstants.HeadlightIlluminationPNet.SIXTY_SEC) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH, VehicleServiceConstants.HeadlightIllumination
                            .SIXTY_SEC);
                    } else if (propertyValue == CpuComServiceConstants.HeadlightIlluminationPNet.NINTY_SEC) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH, VehicleServiceConstants.HeadlightIllumination
                            .NINTY_SEC);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH, VALUE :"
                                + propertyValue);
                    }
                } else {
                    if (propertyValue == CpuComServiceConstants.HeadlightIllumination.ZERO_SEC) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH, VehicleServiceConstants.HeadlightIllumination
                            .ZERO_SEC);
                    } else if (propertyValue == CpuComServiceConstants.HeadlightIllumination.THIRTY_SEC) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH, VehicleServiceConstants.HeadlightIllumination
                            .THIRTY_SEC);
                    } else if (propertyValue == CpuComServiceConstants.HeadlightIllumination.SIXTY_SEC) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH, VehicleServiceConstants.HeadlightIllumination
                            .SIXTY_SEC);
                    } else if (propertyValue == CpuComServiceConstants.HeadlightIllumination.NINTY_SEC) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH, VehicleServiceConstants.HeadlightIllumination
                            .NINTY_SEC);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH, VALUE :"
                                + propertyValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS:

                if (propertyValue == CpuComServiceConstants.GreetingLightsEnable.FALSE) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_GREETING_LIGHTS, VehicleServiceConstants.GreetingLightsEnableId
                        .FALSE);
                } else if (propertyValue == CpuComServiceConstants.GreetingLightsEnable.TRUE) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_GREETING_LIGHTS, VehicleServiceConstants.GreetingLightsEnableId
                        .TRUE);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "LIGHT_GREETING_LIGHTS, VALUE :" + propertyValue);
                }
                break;

            case Kind.LIGHT_GREETING_LIGHTS_LEVEL:
                if (propertyValue == CpuComServiceConstants.GreetingLightsLevel.LEVEL_0) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_GREETING_LIGHTS_LEVEL, VehicleServiceConstants.GreetingLightsLevelId
                        .LEVEL_0);
                } else if (propertyValue == CpuComServiceConstants.GreetingLightsLevel.LEVEL_30) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_GREETING_LIGHTS_LEVEL, VehicleServiceConstants.GreetingLightLevelId.THIRTY_SEC);
                } else if (propertyValue == CpuComServiceConstants.GreetingLightsLevel.LEVEL_60) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_GREETING_LIGHTS_LEVEL, VehicleServiceConstants.GreetingLightLevelId.SIXTY_SEC);
                } else if (propertyValue == CpuComServiceConstants.GreetingLightsLevel.LEVEL_90) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_GREETING_LIGHTS_LEVEL, VehicleServiceConstants.GreetingLightLevelId.NINTY_SEC);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "LIGHT_GREETING_LIGHTS_LEVEL, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS:

                if (propertyValue == CpuComServiceConstants.AutoHighBeamEnable.ENABLE) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_AUTO_DIM_HIGH_BEAMS, VehicleServiceConstants.AutoHighBeamEnableId
                        .ENABLE);
                } else if (propertyValue == CpuComServiceConstants.AutoHighBeamEnable.NOT_ENABLE) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_AUTO_DIM_HIGH_BEAMS, VehicleServiceConstants.AutoHighBeamEnableId
                        .NOT_ENABLE);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "LIGHT_AUTO_DIM_HIGH_BEAMS, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_ADAPTIVE_FRONT_LIGHTS:

                if (propertyValue == CpuComServiceConstants.AdaptiveFrontLight.NOT_ENABLE) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_ADAPTIVE_FRONT_LIGHTS, VehicleServiceConstants.AflEnableId.OFF);
                } else if (propertyValue == CpuComServiceConstants.AdaptiveFrontLight.ENABLE) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_ADAPTIVE_FRONT_LIGHTS, VehicleServiceConstants.AflEnableId.ON);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "LIGHT_ADAPTIVE_FRONT_LIGHTS, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS:
                if (isPNetArchitecture()) {

                    if (propertyValue == CpuComServiceConstants.DrlEnable.FALSE) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .LIGHT_DAYTIME_RUNNING_LIGHTS, VehicleServiceConstants.DrlEnableId
                            .FALSE);
                    } else if (propertyValue == CpuComServiceConstants.DrlEnable.TRUE) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .LIGHT_DAYTIME_RUNNING_LIGHTS, VehicleServiceConstants.DrlEnableId
                            .TRUE);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "LIGHT_DAYTIME_RUNNING_LIGHTS, VALUE :" + propertyValue);
                    }
                } else {

                    if (propertyValue == CpuComServiceConstants.DrlEnableNotPnet.FALSE) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .LIGHT_DAYTIME_RUNNING_LIGHTS, VehicleServiceConstants.DrlEnableId
                            .FALSE);
                    } else if (propertyValue == CpuComServiceConstants.DrlEnableNotPnet.TRUE) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .LIGHT_DAYTIME_RUNNING_LIGHTS, VehicleServiceConstants.DrlEnableId
                            .TRUE);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "LIGHT_DAYTIME_RUNNING_LIGHTS, VALUE :" + propertyValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING:

                if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_1) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_INTERIOR_AMBIENT_LIGHTING, VehicleServiceConstants
                        .AmbientLightingLevelId.LEVEL_1);
                } else if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_2) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_INTERIOR_AMBIENT_LIGHTING, VehicleServiceConstants
                        .AmbientLightingLevelId.LEVEL_2);
                } else if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_3) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_INTERIOR_AMBIENT_LIGHTING, VehicleServiceConstants
                        .AmbientLightingLevelId.LEVEL_3);
                } else if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_4) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_INTERIOR_AMBIENT_LIGHTING, VehicleServiceConstants
                        .AmbientLightingLevelId.LEVEL_4);
                } else if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_5) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_INTERIOR_AMBIENT_LIGHTING, VehicleServiceConstants
                        .AmbientLightingLevelId.LEVEL_5);
                } else if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_6) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_INTERIOR_AMBIENT_LIGHTING, VehicleServiceConstants
                        .AmbientLightingLevelId.LEVEL_6);
                } else if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_7) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_INTERIOR_AMBIENT_LIGHTING, VehicleServiceConstants
                        .AmbientLightingLevelId.LEVEL_7);
                } else if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_8) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_INTERIOR_AMBIENT_LIGHTING, VehicleServiceConstants
                        .AmbientLightingLevelId.LEVEL_8);
                } else if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_9) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_INTERIOR_AMBIENT_LIGHTING, VehicleServiceConstants
                        .AmbientLightingLevelId.LEVEL_9);
                } else if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_10) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_INTERIOR_AMBIENT_LIGHTING, VehicleServiceConstants
                        .AmbientLightingLevelId.LEVEL_10);
                } else if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_11) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_INTERIOR_AMBIENT_LIGHTING, VehicleServiceConstants
                        .AmbientLightingLevelId.LEVEL_11);
                } else if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_12) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_INTERIOR_AMBIENT_LIGHTING, VehicleServiceConstants
                        .AmbientLightingLevelId.LEVEL_12);
                } else if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_13) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_INTERIOR_AMBIENT_LIGHTING, VehicleServiceConstants
                        .AmbientLightingLevelId.LEVEL_13);
                } else if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_14) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_INTERIOR_AMBIENT_LIGHTING, VehicleServiceConstants
                        .AmbientLightingLevelId.LEVEL_14);
                } else if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_15) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_INTERIOR_AMBIENT_LIGHTING, VehicleServiceConstants
                        .AmbientLightingLevelId.LEVEL_15);
                } else if (propertyValue == CpuComServiceConstants.AmbientLightingLevel.LEVEL_16) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_INTERIOR_AMBIENT_LIGHTING, VehicleServiceConstants
                        .AmbientLightingLevelId.LEVEL_16);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "LIGHT_INTERIOR_AMBIENT_LIGHTING, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.PROXIMITY_WU:

                if (propertyValue == VehicleServiceConstants.ProximityWakeUpEnableId.FALSE) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .PROXIMITY_WU, VehicleServiceConstants
                        .ProximityWakeUpEnableId.FALSE);
                } else if (propertyValue == VehicleServiceConstants.ProximityWakeUpEnableId.TRUE) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .PROXIMITY_WU, VehicleServiceConstants
                        .ProximityWakeUpEnableId.TRUE);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "PROXIMITY_WU, VALUE :" + propertyValue);
                }
                break;

            case Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS:

                if (propertyValue == CpuComServiceConstants.RearGuidanceCargoLight.NOT_ENABLE) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_REAR_GUIDANCE_CARGO_LIGHTS, VehicleServiceConstants.RearCargoLight.OFF);
                } else if (propertyValue == CpuComServiceConstants.RearGuidanceCargoLight.ENABLE) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_REAR_GUIDANCE_CARGO_LIGHTS, VehicleServiceConstants.RearCargoLight.ON);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "LIGHT_REAR_GUIDANCE_CARGO_LIGHTS, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_SIGNATURE_LIGHTING:

                if (propertyValue == CpuComServiceConstants.SignatureLightingResponse.NOT_ENABLE) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .LIGHT_SIGNATURE_LIGHTING, VehicleServiceConstants.SignatureLighting.OFF);
                } else if (propertyValue == CpuComServiceConstants.SignatureLightingResponse.ENABLE) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .LIGHT_SIGNATURE_LIGHTING, VehicleServiceConstants.SignatureLighting.ON);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "LIGHT_SIGNATURE_LIGHTING, VALUE :" + propertyValue);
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
            case VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE:
                if (propertyValue == CpuComServiceConstants.DistanceUnit.KM) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE,
                        VehicleServiceConstants.DistanceUnitId.KM);
                } else if (propertyValue == CpuComServiceConstants.DistanceUnit.MILES) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE,
                        VehicleServiceConstants.DistanceUnitId.MILES);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "UNITS_DISTANCE, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE:
                if (propertyValue == CpuComServiceConstants.TemperatureUnit.CELSIUS) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE,
                        VehicleServiceConstants.TemperatureUnitId.CELSIUS);

                } else if (propertyValue == CpuComServiceConstants.TemperatureUnit.FAHRENHEIT) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE,
                        VehicleServiceConstants.TemperatureUnitId.FAHRENHEIT);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "UNITS_TEMPERATURE, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE:
                if (isPNetArchitecture()) {
                    if (propertyValue == CpuComServiceConstants.PressureUnit.KPA) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                            VehicleServiceConstants.PressureUnitId.KPA);
                    } else if (propertyValue == CpuComServiceConstants.PressureUnit.BAR) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                            VehicleServiceConstants.PressureUnitId.BAR);
                    } else if (propertyValue == CpuComServiceConstants.PressureUnit.PSI) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                            VehicleServiceConstants.PressureUnitId.PSI);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "UNITS_PRESSURE, VALUE : " + propertyValue);
                    }
                } else {
                    if (propertyValue == CpuComServiceConstants.TyrePressureUnit.KPA) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                            VehicleServiceConstants.TyrePressureUnitId.KPA);
                    } else if (propertyValue == CpuComServiceConstants.TyrePressureUnit.BAR) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                            VehicleServiceConstants.TyrePressureUnitId.BAR);
                    } else if (propertyValue == CpuComServiceConstants.TyrePressureUnit.PSI) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                            VehicleServiceConstants.TyrePressureUnitId.PSI);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "UNITS_PRESSURE, VALUE : " + propertyValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION:

                int vehicleModel = getVehicleModel();
                int countryCode = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE);
                if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.COMPASS
                    || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.TIPO) {
                    if (isCountryCodeAvaliable(countryCode)) {
                        if (propertyValue == CpuComServiceConstants.ConsumptionUnit.KM_PER_LITRE) {
                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .UNITS_FUEL_CONSUMPTION, VehicleServiceConstants.ConsumptionUnitId
                                .LITRES_PER_100KM);
                        } else if (propertyValue == CpuComServiceConstants.ConsumptionUnit
                            .LITRES_PER_100KM) {
                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .UNITS_FUEL_CONSUMPTION, VehicleServiceConstants.ConsumptionUnitId
                                .KM_PER_LITRE);
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "VALUE :" + propertyValue);
                        }
                    } else {
                        if (propertyValue == CpuComServiceConstants.ConsumptionUnit.KM_PER_LITRE) {
                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .UNITS_FUEL_CONSUMPTION, VehicleServiceConstants.ConsumptionUnitId
                                .MILES_PER_GALLON_US);
                        } else if (propertyValue == CpuComServiceConstants.ConsumptionUnit.LITRES_PER_100KM) {
                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .UNITS_FUEL_CONSUMPTION, VehicleServiceConstants.ConsumptionUnitId
                                .MILES_PER_GALLON);
                        } else if (propertyValue == CpuComServiceConstants.ConsumptionUnit.MILES_PER_GALLON_UK) {
                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .UNITS_FUEL_CONSUMPTION, VehicleServiceConstants.ConsumptionUnitId
                                .LITRES_PER_100KM);

                        } else if (propertyValue == CpuComServiceConstants.ConsumptionUnit.MILES_PER_GALLON_US) {
                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .UNITS_FUEL_CONSUMPTION, VehicleServiceConstants.ConsumptionUnitId
                                .KM_PER_LITRE);
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "VALUE :" + propertyValue);
                        }
                    }
                } else if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                    || isPNetArchitecture()
                    || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.PROMASTER
                    || isDT25()) {
                    if (propertyValue == CpuComServiceConstants.ConsumptionUnit.KM_PER_LITRE) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .UNITS_FUEL_CONSUMPTION, VehicleServiceConstants.ConsumptionUnitId
                            .MILES_PER_GALLON_US);
                    } else if (propertyValue == CpuComServiceConstants.ConsumptionUnit
                        .LITRES_PER_100KM) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .UNITS_FUEL_CONSUMPTION, VehicleServiceConstants.ConsumptionUnitId
                            .MILES_PER_GALLON);
                    } else if (propertyValue == CpuComServiceConstants.ConsumptionUnit.MILES_PER_GALLON_UK) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .UNITS_FUEL_CONSUMPTION, VehicleServiceConstants.ConsumptionUnitId
                            .LITRES_PER_100KM);
                    } else if (propertyValue == CpuComServiceConstants.ConsumptionUnit.MILES_PER_GALLON_US) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .UNITS_FUEL_CONSUMPTION, VehicleServiceConstants.ConsumptionUnitId
                            .KM_PER_LITRE);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            " VALUE :" + propertyValue);
                    }
                } else if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.DUCATO) {
                    if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE)
                        == VsmServiceInterfaceConstants.ZERO_INDEX) {
                        if (propertyValue == CpuComServiceConstants.ConsumptionUnit.KM_PER_LITRE) {
                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .UNITS_FUEL_CONSUMPTION, VehicleServiceConstants.ConsumptionUnitId
                                .LITRES_PER_100KM);
                        } else if (propertyValue == CpuComServiceConstants.ConsumptionUnit
                            .LITRES_PER_100KM) {
                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .UNITS_FUEL_CONSUMPTION, VehicleServiceConstants.ConsumptionUnitId
                                .KM_PER_LITRE);

                        }
                    } else {
                        if (propertyValue == CpuComServiceConstants.ConsumptionUnit.MILES_PER_GALLON_UK) {
                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .UNITS_FUEL_CONSUMPTION, VehicleServiceConstants.ConsumptionUnitId
                                .LITRES_PER_100KM);
                        } else if (propertyValue == CpuComServiceConstants.ConsumptionUnit.MILES_PER_GALLON_US) {
                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .UNITS_FUEL_CONSUMPTION, VehicleServiceConstants.ConsumptionUnitId
                                .KM_PER_LITRE);
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "VALUE :" + propertyValue);
                        }
                    }
                } else {
                    if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE)
                        == VsmServiceInterfaceConstants.ZERO_INDEX) {
                        if (propertyValue == CpuComServiceConstants.ConsumptionUnit.KM_PER_LITRE) {

                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .UNITS_FUEL_CONSUMPTION, VehicleServiceConstants.ConsumptionUnitId
                                .LITRES_PER_100KM);
                        } else if (propertyValue == CpuComServiceConstants.ConsumptionUnit
                            .LITRES_PER_100KM) {

                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .UNITS_FUEL_CONSUMPTION, VehicleServiceConstants.ConsumptionUnitId
                                .KM_PER_LITRE);
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "VALUE :" + propertyValue);
                        }
                    } else {
                        if (propertyValue == CpuComServiceConstants.ConsumptionUnit.MILES_PER_GALLON_UK
                            || propertyValue == CpuComServiceConstants.ConsumptionUnit.MILES_PER_GALLON_US) {
                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .UNITS_FUEL_CONSUMPTION, VehicleServiceConstants.ConsumptionUnitMpgValue
                                .MILES_PER_GALLON_VALUE);
                        }
                    }

                }
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_SPEED:
                if (isPNetArchitecture()) {
                    if (propertyValue == CpuComServiceConstants.SpeedUnitPNetId.KPH) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.UNITS_SPEED,
                            VehicleServiceConstants.SpeedId.KPH);
                    } else if (propertyValue == CpuComServiceConstants.SpeedUnitPNetId.MPH) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.UNITS_SPEED,
                            VehicleServiceConstants.SpeedId.MPH);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "UNITS_SPEED PNET, VALUE :" + propertyValue);
                    }
                } else {
                    int vehicleModelValue = getVehicleModel();
                    if (vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.BEV
                        || vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.DUCATO
                        || vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.TIPO
                        || vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.PROMASTER) {

                        TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                            "SPEEDUNIT - Util propertyValue: " + propertyValue);

                        if (propertyValue == CpuComServiceConstants.SpeedUnit500BevId.KPH) {

                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.UNITS_SPEED,
                                VehicleServiceConstants.SpeedUnit500BevId.KPH);
                        } else if (propertyValue == CpuComServiceConstants.SpeedUnit500BevId.MPH) {

                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.UNITS_SPEED,
                                VehicleServiceConstants.SpeedUnit500BevId.MPH);
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "UNITS_SPEED BEV, VALUE :" + propertyValue);
                        }
                    } else if (vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                            || isDT25()) {
                        if (propertyValue == CpuComServiceConstants.SpeedUnitWlId.KPH) {

                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.UNITS_SPEED,
                                VehicleServiceConstants.SpeedUnitWlId.KPH);
                        } else if (propertyValue == CpuComServiceConstants.SpeedUnitWlId.MPH) {

                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.UNITS_SPEED,
                                VehicleServiceConstants.SpeedUnitWlId.MPH);
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "UNITS_SPEED G_CHEROKEE, VALUE :" + propertyValue);
                        }
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "VEHICLE_MODEL, VALUE :" + vehicleModelValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION:

                if (propertyValue == CpuComServiceConstants.UnitsEvConsumption.FUEL_KM_PER_KWH) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION,
                        VehicleServiceConstants.UnitsEvConsumption.FUEL_KM_PER_KWH);
                } else if (propertyValue == CpuComServiceConstants.UnitsEvConsumption.FUEL_KWH_PER_HUNDRED_KM) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION,
                        VehicleServiceConstants.UnitsEvConsumption.FUEL_KWH_PER_HUNDRED_KM);
                } else if (propertyValue == CpuComServiceConstants.UnitsEvConsumption.FUEL_MILES_PER_KWH) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION,
                        VehicleServiceConstants.UnitsEvConsumption.FUEL_MILES_PER_KWH);
                } else if (propertyValue == CpuComServiceConstants.UnitsEvConsumption.FUEL_KWH_PER_MILES) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION,
                        VehicleServiceConstants.UnitsEvConsumption.FUEL_KWH_PER_MILES);
                } else if (propertyValue == CpuComServiceConstants.UnitsEvConsumption.FUEL_MPGE) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION,
                        VehicleServiceConstants.UnitsEvConsumption.FUEL_MPGE);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "UNITS_EV_CONSUMPTION, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.TORQUE_UNIT:
                if (isDT25()) {
                    if (propertyValue == CpuComServiceConstants.TorqueUnit.NM) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TORQUE_UNIT,
                                VehicleServiceConstants.TorqueUnit.NM);
                    } else if (propertyValue == CpuComServiceConstants.TorqueUnit.LB_FT) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TORQUE_UNIT,
                                VehicleServiceConstants.TorqueUnit.LB_FT);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "TORQUE_UNIT, VALUE : " + propertyValue);
                    }
                } else {
                    if (propertyValue == CpuComServiceConstants.TorqueUnit.NM) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TORQUE_UNIT,
                                VehicleServiceConstants.TorqueUnit.LB_FT);
                    } else if (propertyValue == CpuComServiceConstants.TorqueUnit.LB_FT) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TORQUE_UNIT,
                                VehicleServiceConstants.TorqueUnit.NM);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "TORQUE_UNIT, VALUE : " + propertyValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.HP_UNITS:

                if (isPNetArchitecture()) {
                    if (propertyValue == CpuComServiceConstants.PowerUnit.KW) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.HP_UNITS,
                            VehicleServiceConstants.PnetPowerUnit.HP_US);
                    } else if (propertyValue == CpuComServiceConstants.PowerUnit.HP_UK) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.HP_UNITS,
                            VehicleServiceConstants.PnetPowerUnit.HP_UK);
                    } else if (propertyValue == CpuComServiceConstants.PowerUnit.HP_US) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.HP_UNITS,
                            VehicleServiceConstants.PnetPowerUnit.KW);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "HP_UNITS, VALUE :" + propertyValue);
                    }
                } else {

                    if (propertyValue == CpuComServiceConstants.PowerCpuComUnit.HP) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.HP_UNITS,
                            VehicleServiceConstants.PowerUnit.HP);
                    } else if (propertyValue == CpuComServiceConstants.PowerCpuComUnit.KW) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.HP_UNITS,
                            VehicleServiceConstants.PowerUnit.KW);
                    } else if (propertyValue == CpuComServiceConstants.PowerCpuComUnit.PS) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.HP_UNITS,
                            VehicleServiceConstants.PowerUnit.PS);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "HP_UNITS, VALUE :" + propertyValue);
                    }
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
        int vehicleModel = getVehicleModel();
        int modelYear = getModelYear();


        entryLog();
        switch (settingId) {

            case VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR:

                if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.B_UV
                    || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.FASTBACK) {
                    if (propertyValue == CpuComServiceConstants.RainSensorSensibility.MANUAL) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .MIRROR_RAIN_SENSOR, VehicleServiceConstants.RainSensorSensibilityId
                            .MANUAL);
                    } else if (propertyValue == CpuComServiceConstants.RainSensorSensibility.AUTO_1) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .MIRROR_RAIN_SENSOR, VehicleServiceConstants.RainSensorSensibilityId
                            .AUTO_1);
                    } else if (propertyValue == CpuComServiceConstants.RainSensorSensibility.AUTO_2) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .MIRROR_RAIN_SENSOR, VehicleServiceConstants.RainSensorSensibilityId
                            .AUTO_2);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "B_UV and FASTBACK MIRROR_RAIN_SENSOR, VALUE :" + propertyValue);
                    }
                } else {
                    if (propertyValue == CpuComServiceConstants.RainSensorLevel.ENABLE) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .MIRROR_RAIN_SENSOR, VehicleServiceConstants.RainSensorLevelId
                            .ENABLE);

                    } else if (propertyValue == CpuComServiceConstants.RainSensorLevel.NOT_ENABLE) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .MIRROR_RAIN_SENSOR, VehicleServiceConstants.RainSensorLevelId
                            .NOT_ENABLE);

                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "MIRROR_RAIN_SENSOR, VALUE :" + propertyValue);
                    }
                }

                break;
            case VsmServiceInterfaceConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE:

                if (propertyValue == CpuComServiceConstants.TiltMirrorReverse.OFF) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE, VehicleServiceConstants.TiltMirrorReverse
                        .OFF);

                } else if (propertyValue == CpuComServiceConstants.TiltMirrorReverse.ON) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE, VehicleServiceConstants.TiltMirrorReverse
                        .ON);

                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD:

                if ((vehicleModel == VsmServiceInterfaceConstants.VehicleModel.COMPASS
                    || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.D_UV)
                    || (modelYear >= VsmServiceInterfaceConstants.ModelYear.TWENTYTWO
                    && vehicleModel == VsmServiceInterfaceConstants.VehicleModel.RENEGADE)) {
                    if (propertyValue == CpuComServiceConstants.AutoFoldMirrorJCompass.MANUAL) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .MIRROR_AUTO_FOLD, VehicleServiceConstants.AutoFoldMirror
                            .OFF);
                    } else if (propertyValue == CpuComServiceConstants.AutoFoldMirrorJCompass.FULL_AUTOMATED) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .MIRROR_AUTO_FOLD, VehicleServiceConstants.AutoFoldMirror
                            .ON);
                    } else {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .MIRROR_AUTO_FOLD, VehicleServiceConstants.AutoFoldMirrorJCompass
                            .NOT_USED);
                    }
                } else {
                    if (propertyValue == CpuComServiceConstants.AutoFoldMirror.OFF) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .MIRROR_AUTO_FOLD, VehicleServiceConstants.AutoFoldMirror
                            .OFF);
                    } else {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .MIRROR_AUTO_FOLD, VehicleServiceConstants.AutoFoldMirror
                            .ON);
                    }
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
     * @brief Method to get the vehicle service property constant for Brakes.
     */

    private void getVehicleBrakesConstantValue(int settingId, byte propertyValue) {

        entryLog();
        switch (settingId) {

            case VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE:

                if (isPNetArchitecture()) {
                    TraceLog.log(Log.WARN, "HDCC", "brakes propertyValue " + propertyValue);
                    if (propertyValue == CpuComServiceConstants.AutoParkBrakePNet.FALSE) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .BRAKES_AUTO_PARK_BRAKE, VehicleServiceConstants.AutoParkBrakePNet.OFF);

                    } else if (propertyValue == CpuComServiceConstants.AutoParkBrakePNet.TRUE) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .BRAKES_AUTO_PARK_BRAKE, VehicleServiceConstants.AutoParkBrakePNet.ON);

                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET BRAKES_AUTO_PARK_BRAKE, VALUE :" + propertyValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.BRAKES_HOLD_N_GO:

                if (propertyValue == CpuComServiceConstants.AutoHold.OFF) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .BRAKES_HOLD_N_GO, VehicleServiceConstants.AutoHold.OFF);

                } else if (propertyValue == CpuComServiceConstants.AutoHold.ON) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .BRAKES_HOLD_N_GO, VehicleServiceConstants.AutoHold.ON);

                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "BRAKES_HOLD_N_GO, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_STATUS:

                if (propertyValue == CpuComServiceConstants.EpbServiceMode.OFF) {
                    mPropertyValueMap.put(Kind.EPB_MAINTENANCE_MODE_STATUS, VehicleServiceConstants.EpbServiceMode.OFF);
                } else if (propertyValue == CpuComServiceConstants.EpbServiceMode.ON) {
                    mPropertyValueMap.put(Kind.EPB_MAINTENANCE_MODE_STATUS, VehicleServiceConstants.EpbServiceMode.ON);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "EPB_MAINTENANCE_MODE_STATUS, VALUE :" + propertyValue);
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
     * @brief Method to get the vehicle service property constant for Key Off options.
     */

    private void getVehicleKeyOffOptionsConstantValue(int settingId, byte propertyValue) {

        entryLog();
        switch (settingId) {

            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY:

                if (isPNetArchitecture()) {
                    if (propertyValue == CpuComServiceConstants.KeyOffPowerDelayPNet.ZERO_SEC) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants
                                .Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                            VehicleServiceConstants.KeyOffPowerDelay.ZERO_SEC);
                    } else if (propertyValue == CpuComServiceConstants.KeyOffPowerDelayPNet.FORTY_FIVE_SEC) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants
                                .Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                            VehicleServiceConstants.KeyOffPowerDelay.FORTY_FIVE_SEC);
                    } else if (propertyValue == CpuComServiceConstants.KeyOffPowerDelayPNet.FIVE_MIN) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants
                                .Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                            VehicleServiceConstants.KeyOffPowerDelay.FIVE_MIN);
                    } else if (propertyValue == CpuComServiceConstants.KeyOffPowerDelayPNet.TEN_MIN) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants
                                .Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                            VehicleServiceConstants.KeyOffPowerDelay.TEN_MIN);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY, VALUE :"
                                + propertyValue);
                    }
                } else {
                    if (propertyValue == CpuComServiceConstants.KeyOffPowerDelay.ZERO_SEC) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants
                                .Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                            VehicleServiceConstants.KeyOffPowerDelay.ZERO_SEC);
                    } else if (propertyValue == CpuComServiceConstants.KeyOffPowerDelay.FORTY_FIVE_SEC) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants
                                .Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                            VehicleServiceConstants.KeyOffPowerDelay.FORTY_FIVE_SEC);
                    } else if (propertyValue == CpuComServiceConstants.KeyOffPowerDelay.FIVE_MIN) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants
                                .Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                            VehicleServiceConstants.KeyOffPowerDelay.FIVE_MIN);
                    } else if (propertyValue == CpuComServiceConstants.KeyOffPowerDelay.TEN_MIN) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants
                                .Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                            VehicleServiceConstants.KeyOffPowerDelay.TEN_MIN);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY, VALUE :"
                                + propertyValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.EASY_EXIT_D:

                if (isPNetArchitecture()) {
                    if (propertyValue == CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL) {
                        mPropertyValueMap.put(settingId, VehicleServiceConstants.EasyDriverExitSeat.OFF);
                    } else if (propertyValue == CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL) {
                        mPropertyValueMap.put(settingId, VehicleServiceConstants.EasyDriverExitSeat.ON);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET EASY_EXIT_D, VALUE :" + propertyValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB:

                if (propertyValue == CpuComServiceConstants.WindowsKeyFob.OFF) {
                    mPropertyValueMap.put(settingId, VehicleServiceConstants.WindowsKeyFob.OFF);
                } else if (propertyValue == CpuComServiceConstants.WindowsKeyFob.ON) {
                    mPropertyValueMap.put(settingId, VehicleServiceConstants.WindowsKeyFob.ON);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB, VALUE :"
                            + propertyValue);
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

            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK:

                if (isPNetArchitecture()) {
                    if (propertyValue == CpuComServiceConstants.SoundHornLock.OFF) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .DOORS_SOUND_HORN_WITH_LOCK, VehicleServiceConstants.SoundHornLockId
                            .OFF);
                    } else if (propertyValue == CpuComServiceConstants.SoundHornLock.FIRST_PRESS) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .DOORS_SOUND_HORN_WITH_LOCK, VehicleServiceConstants.SoundHornLockId
                            .FIRST_PRESS);
                    } else if (propertyValue == CpuComServiceConstants.SoundHornLock.SECOND_PRESS) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .DOORS_SOUND_HORN_WITH_LOCK, VehicleServiceConstants.SoundHornLockId
                            .SECOND_PRESS);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "DOORS_SOUND_HORN_WITH_LOCK, VALUE :" + propertyValue);
                    }

                } else {
                    if (propertyValue == CpuComServiceConstants.SoundHornLock.OFF) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .DOORS_SOUND_HORN_WITH_LOCK, VehicleServiceConstants.SoundHornLockId
                            .OFF);
                    } else if (propertyValue == CpuComServiceConstants.SoundHornLock.FIRST_PRESS) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .DOORS_SOUND_HORN_WITH_LOCK, VehicleServiceConstants.SoundHornLockId
                            .FIRST_PRESS);
                    } else if (propertyValue == CpuComServiceConstants.SoundHornLock.SECOND_PRESS) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .DOORS_SOUND_HORN_WITH_LOCK, VehicleServiceConstants.SoundHornLockId
                            .SECOND_PRESS);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "DOORS_SOUND_HORN_WITH_LOCK, VALUE :" + propertyValue);
                    }
                }

                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT:

                if (propertyValue == CpuComServiceConstants.AutoUnlockDoorExit.ENABLE) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .DOORS_AUTO_UNLOCK_ON_EXIT, VehicleServiceConstants.AutoUnlockDoorExitId
                        .ENABLE);
                } else if (propertyValue == CpuComServiceConstants.AutoUnlockDoorExit.NOT_ENABLE) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .DOORS_AUTO_UNLOCK_ON_EXIT, VehicleServiceConstants
                        .AutoUnlockDoorExitId.NOT_ENABLE);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "DOORS_AUTO_UNLOCK_ON_EXIT, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS:

                if (propertyValue == CpuComServiceConstants.SpeedLockDoorEnable.ENABLE) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .DOORS_AUTO_DOOR_LOCKS, VehicleServiceConstants.SpeedLockDoorEnableId
                        .ENABLE);
                } else if (propertyValue == CpuComServiceConstants.AutoUnlockDoorExit.NOT_ENABLE) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .DOORS_AUTO_DOOR_LOCKS, VehicleServiceConstants.SpeedLockDoorEnableId
                        .NOT_ENABLE);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "DOORS_AUTO_DOOR_LOCKS, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK:
            case VsmServiceInterfaceConstants.Kind.DOORS_FLASH_LIGHTS_WITH_LOCK:

                if (propertyValue == CpuComServiceConstants.FlashLightWLock.OFF) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_FLASH_LIGHTS_WITH_LOCK, VehicleServiceConstants.FlashLightWLockId
                        .OFF);
                } else if (propertyValue == CpuComServiceConstants.FlashLightWLock.ON) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .LIGHT_FLASH_LIGHTS_WITH_LOCK, VehicleServiceConstants.FlashLightWLockId
                        .ON);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "FLASH_LIGHTS_WITH_LOCK, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START:
                if (isPNetArchitecture()) {
                    TraceLog.log(Log.WARN, "HDCC", "doors propertyValue " + propertyValue);
                    if (propertyValue == CpuComServiceConstants.SoundHornRemoteStartPNet.OFF) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .DOORS_SOUND_HORN_WITH_REMOTE_START, VehicleServiceConstants
                            .SoundHornRemoteStartIdPNet.OFF);
                    } else if (propertyValue == CpuComServiceConstants.SoundHornRemoteStartPNet.ON) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .DOORS_SOUND_HORN_WITH_REMOTE_START, VehicleServiceConstants
                            .SoundHornRemoteStartIdPNet.ON);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET DOORS_SOUND_HORN_WITH_REMOTE_START, VALUE :" + propertyValue);
                    }
                } else {

                    if (propertyValue == CpuComServiceConstants.SoundHornRemoteStart.OFF) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .DOORS_SOUND_HORN_WITH_REMOTE_START, VehicleServiceConstants
                            .SoundHornRemoteStartId.OFF);
                    } else if (propertyValue == CpuComServiceConstants.SoundHornRemoteStart.ON) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .DOORS_SOUND_HORN_WITH_REMOTE_START, VehicleServiceConstants
                            .SoundHornRemoteStartId.ON);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "DOORS_SOUND_HORN_WITH_REMOTE_START, VALUE :" + propertyValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY:
                if (isPNetArchitecture()) {
                    TraceLog.log(Log.WARN, "HDCC", "doors PE propertyValue " + propertyValue);
                    if (propertyValue == CpuComServiceConstants.PassiveEntryPNet.OFF) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .DOORS_PASSIVE_ENTRY, VehicleServiceConstants.PassiveEntryIdPNet.OFF);
                    } else if (propertyValue == CpuComServiceConstants.PassiveEntryPNet.ON) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .DOORS_PASSIVE_ENTRY, VehicleServiceConstants.PassiveEntryIdPNet.ON);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET DOORS_PASSIVE_ENTRY, VALUE :" + propertyValue);
                    }
                } else {
                    if (propertyValue == CpuComServiceConstants.PassiveEntry.OFF) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .DOORS_PASSIVE_ENTRY, VehicleServiceConstants.PassiveEntryId.OFF);
                    } else if (propertyValue == CpuComServiceConstants.PassiveEntry.ON) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .DOORS_PASSIVE_ENTRY, VehicleServiceConstants.PassiveEntryId.ON);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "DOORS_PASSIVE_ENTRY, VALUE :" + propertyValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION:

                if (propertyValue == CpuComServiceConstants.PassiveEntrySelection.OFF) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .DOORS_PASSIVE_ENTRY_SELECTION, VehicleServiceConstants.PassiveEntrySelection.OFF);
                } else if (propertyValue == CpuComServiceConstants.PassiveEntrySelection.APPROACH_DOOR) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .DOORS_PASSIVE_ENTRY_SELECTION, VehicleServiceConstants.PassiveEntrySelection.APPROACH_DOOR);
                } else if (propertyValue == CpuComServiceConstants.PassiveEntrySelection.ALL_DOORS) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .DOORS_PASSIVE_ENTRY_SELECTION, VehicleServiceConstants.PassiveEntrySelection.ALL_DOORS);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "DOORS_PASSIVE_ENTRY SELECTION, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_UNLOCK:

                if (propertyValue == CpuComServiceConstants.PassiveEntryUnlock.DRIVER) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .DOORS_PASSIVE_ENTRY_UNLOCK, VehicleServiceConstants.PassiveEntryUnlockId.DRIVER);
                } else if (propertyValue == CpuComServiceConstants.PassiveEntryUnlock.ALL) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .DOORS_PASSIVE_ENTRY_UNLOCK, VehicleServiceConstants.PassiveEntryUnlockId.ALL);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "DOORS_PASSIVE_ENTRY UNLOCK, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK:
                if (isPNetArchitecture()) {
                    if (propertyValue == CpuComServiceConstants.RemoteDoorUnlockPNet.ALL) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .DOORS_REMOTE_DOOR_UNLOCK, VehicleServiceConstants.RemoteDoorUnlockId
                            .ALL);
                    } else if (propertyValue == CpuComServiceConstants.RemoteDoorUnlockPNet.DRIVER) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .DOORS_REMOTE_DOOR_UNLOCK, VehicleServiceConstants.RemoteDoorUnlockId
                            .DRIVER);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET DOORS_REMOTE_DOOR_UNLOCK, VALUE :" + propertyValue);
                    }
                } else {
                    if (propertyValue == CpuComServiceConstants.RemoteDoorUnlock.ALL) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .DOORS_REMOTE_DOOR_UNLOCK, VehicleServiceConstants.RemoteDoorUnlockId
                            .ALL);
                    } else if (propertyValue == CpuComServiceConstants.RemoteDoorUnlock.DRIVER) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .DOORS_REMOTE_DOOR_UNLOCK, VehicleServiceConstants.RemoteDoorUnlockId
                            .DRIVER);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "DOORS_REMOTE_DOOR_UNLOCK, VALUE :" + propertyValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK:

                if (propertyValue == CpuComServiceConstants.SoundHorn.OFF) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .DOORS_SOUND_HORN_WITH_LOCK_UNLOCK, VehicleServiceConstants.SoundHorn.OFF);
                } else if (propertyValue == CpuComServiceConstants.SoundHorn.ON) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .DOORS_SOUND_HORN_WITH_LOCK_UNLOCK, VehicleServiceConstants.SoundHorn.ON);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "DOORS_SOUND_HORN_WITH_LOCK_UNLOCK, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE:

                if (propertyValue == CpuComServiceConstants.HandsFreeLiftGate.OFF) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .DOORS_HANDS_FREE_POWER_LIFT_GATE, VehicleServiceConstants.HandsFreeLiftGate.OFF);
                } else if (propertyValue == CpuComServiceConstants.HandsFreeLiftGate.ON) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .DOORS_HANDS_FREE_POWER_LIFT_GATE, VehicleServiceConstants.HandsFreeLiftGate.ON);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "DOORS_HANDS_FREE_POWER_LIFT_GATE, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT:

                if (propertyValue == CpuComServiceConstants.PowerLiftGateAlert.OFF) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .DOORS_POWER_LIFT_GATE_ALERT, VehicleServiceConstants.PowerLiftGateAlert.OFF);
                } else if (propertyValue == CpuComServiceConstants.PowerLiftGateAlert.ON) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .DOORS_POWER_LIFT_GATE_ALERT, VehicleServiceConstants.PowerLiftGateAlert.ON);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "DOORS_POWER_LIFT_GATE_ALERT, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_SLIDING_DOOR:

                if (propertyValue == CpuComServiceConstants.HandsFreePowerSlidingDoor.OFF) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .DOORS_HANDS_FREE_POWER_SLIDING_DOOR, VehicleServiceConstants.HandsFreePowerSlidingDoor.OFF);
                } else if (propertyValue == CpuComServiceConstants.HandsFreePowerSlidingDoor.ON) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .DOORS_HANDS_FREE_POWER_SLIDING_DOOR, VehicleServiceConstants.HandsFreePowerSlidingDoor.ON);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "DOORS_HANDS_FREE_POWER_SLIDING_DOOR, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_SLIDING_DOOR_ALERT:

                if (propertyValue == CpuComServiceConstants.SlidingDoorAlert.OFF) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .DOORS_SLIDING_DOOR_ALERT, VehicleServiceConstants.SlidingDoorAlert.OFF);
                } else if (propertyValue == CpuComServiceConstants.SlidingDoorAlert.ON) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .DOORS_SLIDING_DOOR_ALERT, VehicleServiceConstants.SlidingDoorAlert.ON);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "DOORS_SLIDING_DOOR_ALERT, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.E_CHARGE_SOC_RANGE:

                if ((int) propertyValue == CpuComServiceConstants.TargetBatteryLevel.FORTY) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .E_CHARGE_SOC_RANGE, VehicleServiceConstants.TargetBatteryLevel.FORTY);
                } else if ((int) propertyValue == CpuComServiceConstants.TargetBatteryLevel.SIXTY) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .E_CHARGE_SOC_RANGE, VehicleServiceConstants.TargetBatteryLevel.SIXTY);
                } else if ((int) propertyValue == CpuComServiceConstants.TargetBatteryLevel.EIGHTY) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .E_CHARGE_SOC_RANGE, VehicleServiceConstants.TargetBatteryLevel.EIGHTY);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "E_CHARGE_SOC_RANGE, VALUE :" + propertyValue);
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
        int screenSize = ScreenResolution.getInstance(mContext).getScreenSize();
        switch (settingId) {

            case VsmServiceInterfaceConstants.Kind.SAFETY_SIDE_DISTANCE_WARNING:

                if (propertyValue == CpuComServiceConstants.Sdw.OFF) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SAFETY_SIDE_DISTANCE_WARNING, VehicleServiceConstants.SdwId.OFF);
                } else if (propertyValue == CpuComServiceConstants.Sdw.SOUND) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SAFETY_SIDE_DISTANCE_WARNING, VehicleServiceConstants.SdwId.SOUND);
                } else if (propertyValue == CpuComServiceConstants.Sdw.SOUND_DSPLAY) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SAFETY_SIDE_DISTANCE_WARNING, VehicleServiceConstants.SdwId
                        .SOUND_DSPLAY);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SAFETY_SIDE_DISTANCE_WARNING, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.SDW_SETTING:

                if (propertyValue == CpuComServiceConstants.Sdw.OFF) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SDW_SETTING, VehicleServiceConstants.SdwId.OFF);
                } else if (propertyValue == CpuComServiceConstants.Sdw.SOUND) {
                    if (getVehicleModel() == VehicleModel.COMPASS) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .SDW_SETTING, VehicleServiceConstants.SdwId.SOUND);
                    }
                } else if (propertyValue == CpuComServiceConstants.Sdw.SOUND_DSPLAY) {
                    if (getVehicleModel() != VehicleModel.COMPASS) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .SDW_SETTING, VehicleServiceConstants.SdwId.SOUND);
                    }
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SDW_SETTING, VALUE:" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT:

                if (propertyValue == CpuComServiceConstants.BsdEnable.NOT_ENABLE) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SAFETY_BLIND_SPOT_ALERT, VehicleServiceConstants.BsdEnableId
                        .NOT_ENABLE);
                } else if (propertyValue == CpuComServiceConstants.BsdEnable.ENABLE_LED_CHIME) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SAFETY_BLIND_SPOT_ALERT, VehicleServiceConstants.BsdEnableId
                        .ENABLE_LED_CHIME);
                } else if (propertyValue == CpuComServiceConstants.BsdEnable.ENABLE_LED) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SAFETY_BLIND_SPOT_ALERT, VehicleServiceConstants.BsdEnableId
                        .ENABLE_LED);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SAFETY_BLIND_SPOT_ALERT, VALUE :" + propertyValue);
                }
                break;


            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING:
                int laneSenseWarningValue = FeatureSetServiceManager.getInstance()
                    .getVsmIntFeature(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING);
                TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                    "SAFETY_LANE_SENSE_WARNING, laneSenseWarningValue :" + laneSenseWarningValue
                            + "propertyValue :" + propertyValue);

                if (getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.RU) {
                    getRuVehicleLdwSensibility(propertyValue);
                } else {
                    getVehicleLdwSensibility(propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY:
                int laneSenseWarning = FeatureSetServiceManager.getInstance()
                    .getVsmIntFeature(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING);
                TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                    "ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY, laneSenseWarning :" + laneSenseWarning
                                                + ", propertyValue :" + propertyValue);

                if (propertyValue == CpuComServiceConstants.LdwSensibility.EARLY) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY, VehicleServiceConstants
                        .LdwSensibilityId.EARLY);
                } else if (propertyValue == CpuComServiceConstants.LdwSensibility.MEDIUM) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY, VehicleServiceConstants
                        .LdwSensibilityId.MEDIUM);
                } else if (propertyValue == CpuComServiceConstants.LdwSensibility.LATE) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY, VehicleServiceConstants
                        .LdwSensibilityId.LATE);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY, VALUE :" + propertyValue);
                }

                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH:
                int laneSenseStrengthValue = FeatureSetServiceManager.getInstance().getVsmIntFeature(
                    VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH);
                TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                    "SAFETY_LANE_SENSE_STRENGTH, laneSenseWarningValue :" + laneSenseStrengthValue
                                                  + " , propertyValue :" + propertyValue);

                if (propertyValue == CpuComServiceConstants.LdwIntensity.HIGH) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SAFETY_LANE_SENSE_STRENGTH, VehicleServiceConstants.LdwIntensityId
                        .HIGH);
                } else if (propertyValue == CpuComServiceConstants.LdwIntensity.MEDIUM) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SAFETY_LANE_SENSE_STRENGTH, VehicleServiceConstants.LdwIntensityId
                        .MEDIUM);
                } else if (propertyValue == CpuComServiceConstants.LdwIntensity.LOW) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SAFETY_LANE_SENSE_STRENGTH, VehicleServiceConstants.LdwIntensityId
                        .LOW);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SAFETY_LANE_SENSE_STRENGTH, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_CHIME_VOLUME:

                if (propertyValue == CpuComServiceConstants.SdwChimeVolume.MEDIUM) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SAFETY_CHIME_VOLUME, VehicleServiceConstants.SdwChimeVolumeId.MEDIUM);
                } else if (propertyValue == CpuComServiceConstants.SdwChimeVolume.HIGH) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SAFETY_CHIME_VOLUME, VehicleServiceConstants.SdwChimeVolumeId.HIGH);
                } else if (propertyValue == CpuComServiceConstants.SdwChimeVolume.LOW) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SAFETY_CHIME_VOLUME, VehicleServiceConstants.SdwChimeVolumeId.LOW);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SAFETY_CHIME_VOLUME, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.SDW_CHIME_VOLUME:

                if (propertyValue == CpuComServiceConstants.SdwChimeVolume.MEDIUM) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SDW_CHIME_VOLUME, VehicleServiceConstants.SdwChimeVolumeId.MEDIUM);
                } else if (propertyValue == CpuComServiceConstants.SdwChimeVolume.HIGH) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SDW_CHIME_VOLUME, VehicleServiceConstants.SdwChimeVolumeId.HIGH);
                } else if (propertyValue == CpuComServiceConstants.SdwChimeVolume.LOW) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SDW_CHIME_VOLUME, VehicleServiceConstants.SdwChimeVolumeId.LOW);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SDW_CHIME_VOLUME, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT:

                if (propertyValue == CpuComServiceConstants.DrowsyAlert.ON) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .DROWSY_DRIVER_ALERT, VehicleServiceConstants.DrowsyAlert.ON);
                } else if (propertyValue == CpuComServiceConstants.DrowsyAlert.OFF) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .DROWSY_DRIVER_ALERT, VehicleServiceConstants.DrowsyAlert.OFF);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "DROWSY_DRIVER_ALERT, VALUE :" + propertyValue);
                }
                break;

            case Kind.SAFETY_PADDLE_SHIFTERS:

                if (isPNetArchitecture()) {
                    if (propertyValue == CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .SAFETY_PADDLE_SHIFTERS, VehicleServiceConstants.PaddleShifter.OFF);
                    } else if (propertyValue == CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .SAFETY_PADDLE_SHIFTERS, VehicleServiceConstants.PaddleShifter.ON);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "SAFETY_PADDLE_SHIFTERS_PNET, VALUE :" + propertyValue);
                    }
                } else {
                    if (propertyValue == CpuComServiceConstants.PaddleShifter.ON) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .SAFETY_PADDLE_SHIFTERS, VehicleServiceConstants.PaddleShifter.ON);
                    } else if (propertyValue == CpuComServiceConstants.PaddleShifter.OFF) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .SAFETY_PADDLE_SHIFTERS, VehicleServiceConstants.PaddleShifter.OFF);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "SAFETY_PADDLE_SHIFTERS, VALUE :" + propertyValue);
                    }
                }
                break;

            case Kind.SAFETY_POWER_SIDE_STEP:

                if (propertyValue == CpuComServiceConstants.PowerSideStep.AUTO) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SAFETY_POWER_SIDE_STEP, VehicleServiceConstants.PowerSideStep.AUTO);
                } else if (propertyValue == CpuComServiceConstants.PowerSideStep.STORE) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SAFETY_POWER_SIDE_STEP, VehicleServiceConstants.PowerSideStep.STORE);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SAFETY_POWER_SIDE_STEP, VALUE :" + propertyValue);
                }
                break;

            case Kind.STEERING_WHEEL_VIBRATION:

                if (propertyValue == CpuComServiceConstants.SteeringWheel.ON) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .STEERING_WHEEL_VIBRATION, VehicleServiceConstants.SteeringWheel.ON);
                } else if (propertyValue == CpuComServiceConstants.SteeringWheel.OFF) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .STEERING_WHEEL_VIBRATION, VehicleServiceConstants.SteeringWheel.OFF);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "STEERING_WHEEL_VIBRATION, VALUE :" + propertyValue);
                }
                break;


            case Kind.STEER_FEEL:

                if (propertyValue == CpuComServiceConstants.SteeringFeel.NORMAL) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .STEER_FEEL, VehicleServiceConstants.SteeringFeel.NORMAL);
                } else if (propertyValue == CpuComServiceConstants.SteeringFeel.SPORT) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .STEER_FEEL, VehicleServiceConstants.SteeringFeel.SPORT);
                } else if (propertyValue == CpuComServiceConstants.SteeringFeel.COMFORT) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .STEER_FEEL, VehicleServiceConstants.SteeringFeel.COMFORT);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "STEER_FEEL, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING:
                if (isPNetArchitecture()) {
                    int fcwState = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.FCW_STATE);
                    if (fcwState == CpuComServiceConstants.ForwardCollisionWarningState.OFF) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .FORWARD_COLLISION_WARNING,
                            VehicleServiceConstants.ForwardCollisionWarningId.OFF);
                    } else if (fcwState == CpuComServiceConstants.ForwardCollisionWarningState.ON) {
                        int fcwBrkOn = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.FCW_BRK_ON);
                        if (fcwBrkOn == CpuComServiceConstants.ForwardCollisionWarningBrkOn.FALSE) {
                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                    .FORWARD_COLLISION_WARNING,
                                VehicleServiceConstants.ForwardCollisionWarningId.AUDIO_OR_BREAK);
                        } else if (fcwBrkOn == CpuComServiceConstants.ForwardCollisionWarningBrkOn.TRUE) {
                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                    .FORWARD_COLLISION_WARNING,
                                VehicleServiceConstants.ForwardCollisionWarningId.AUDIO_AND_BREAK);
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "FCW BREAK ON, VALUE :" + fcwBrkOn);
                        }
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "FCW STATE, VALUE :" + fcwState);
                    }
                } else {
                    if (isPNetArchitecture()) {
                        if (propertyValue == CpuComServiceConstants.ForwardCollisionWarning.OFF) {

                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                    .FORWARD_COLLISION_WARNING,
                                VehicleServiceConstants.ForwardCollisionWarningId.OFF);
                        } else if (propertyValue == CpuComServiceConstants.ForwardCollisionWarning.AUDIO
                            || propertyValue == CpuComServiceConstants.ForwardCollisionWarning.BRAKE) {

                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                    .FORWARD_COLLISION_WARNING,
                                VehicleServiceConstants.ForwardCollisionWarningId.AUDIO_OR_BREAK);
                        } else if (propertyValue == CpuComServiceConstants.ForwardCollisionWarning.AUDIO_BRAKE) {

                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                    .FORWARD_COLLISION_WARNING,
                                VehicleServiceConstants.ForwardCollisionWarningId.AUDIO_AND_BREAK);
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "FORWARD_COLLISION_WARNING, VALUE :" + propertyValue);
                        }
                    } else {
                        if (propertyValue == CpuComServiceConstants.ForwardCollisionWarning.OFF) {

                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                    .FORWARD_COLLISION_WARNING,
                                VehicleServiceConstants.ForwardCollisionWarningId.OFF);
                        } else if (propertyValue == CpuComServiceConstants.ForwardCollisionWarning.AUDIO
                            || propertyValue == CpuComServiceConstants.ForwardCollisionWarning.BRAKE) {
                            if (getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.DUCATO
                                && mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_MARKET_AREA)
                                != VsmServiceInterfaceConstants.MarketAreaProxy.NAFTA) {
                                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                    "FORWARD_COLLISION_WARNING, No Audio/Brake for Ducato & Non-Nafta :"
                                        + propertyValue);
                            } else {
                                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                        .FORWARD_COLLISION_WARNING,
                                    VehicleServiceConstants.ForwardCollisionWarningId.AUDIO_OR_BREAK);
                            }
                        } else if (propertyValue == CpuComServiceConstants.ForwardCollisionWarning.AUDIO_BRAKE) {
                            if (getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.DUCATO
                                && mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_MARKET_AREA)
                                != VsmServiceInterfaceConstants.MarketAreaProxy.NAFTA) {
                                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                        .FORWARD_COLLISION_WARNING,
                                    VehicleServiceConstants.ForwardCollisionWarningId.AUDIO_OR_BREAK);
                            } else {
                                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                        .FORWARD_COLLISION_WARNING,
                                    VehicleServiceConstants.ForwardCollisionWarningId.AUDIO_AND_BREAK);
                            }
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "FORWARD_COLLISION_WARNING, VALUE :" + propertyValue);
                        }
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY:

                if (isPNetArchitecture()) {
                    if (propertyValue == CpuComServiceConstants.ForwardCollisionSensitivityPNet.NEAR) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .FORWARD_COLLISION_SENSITIVITY,
                            VehicleServiceConstants.ForwardCollisionSensitivityId.NEAR);
                    } else if (propertyValue == CpuComServiceConstants.ForwardCollisionSensitivityPNet.MED) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .FORWARD_COLLISION_SENSITIVITY,
                            VehicleServiceConstants.ForwardCollisionSensitivityId.MED);
                    } else if (propertyValue == CpuComServiceConstants.ForwardCollisionSensitivityPNet.FAR) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .FORWARD_COLLISION_SENSITIVITY,
                            VehicleServiceConstants.ForwardCollisionSensitivityId.FAR);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET FORWARD_COLLISION_SENSITIVITY, VALUE :" + propertyValue);
                    }
                } else {
                    if (propertyValue == CpuComServiceConstants.ForwardCollisionSensitivity.NEAR) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .FORWARD_COLLISION_SENSITIVITY,
                            VehicleServiceConstants.ForwardCollisionSensitivityId.NEAR);
                    } else if (propertyValue == CpuComServiceConstants.ForwardCollisionSensitivity.MED) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .FORWARD_COLLISION_SENSITIVITY,
                            VehicleServiceConstants.ForwardCollisionSensitivityId.MED);
                    } else if (propertyValue == CpuComServiceConstants.ForwardCollisionSensitivity.FAR) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .FORWARD_COLLISION_SENSITIVITY,
                            VehicleServiceConstants.ForwardCollisionSensitivityId.FAR);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "FORWARD_COLLISION_SENSITIVITY, VALUE :" + propertyValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME:
                if (screenSize == CommonControlConstants.ScreenSize.TEN_INCH) {
                    if (propertyValue == CpuComServiceConstants.PamAlertVolumeFront.LOW) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .PAM_ALERT_FRONT_VOLUME,
                            VehicleServiceConstants.PamAlertVolumeFrontId.LOW);
                    } else if (propertyValue == CpuComServiceConstants.PamAlertVolumeFront.MED) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .PAM_ALERT_FRONT_VOLUME,
                            VehicleServiceConstants.PamAlertVolumeFrontId.MED);
                    } else if (propertyValue == CpuComServiceConstants.PamAlertVolumeFront.HIGH) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .PAM_ALERT_FRONT_VOLUME,
                            VehicleServiceConstants.PamAlertVolumeFrontId.HIGH);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PAM_ALERT_FRONT_VOLUME, VALUE :" + propertyValue);
                    }
                } else {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .PAM_ALERT_FRONT_VOLUME, (int) propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME:
                if (screenSize == CommonControlConstants.ScreenSize.TEN_INCH) {
                    if (propertyValue == CpuComServiceConstants.PamAlertVolumeRear.LOW) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .PAM_ALERT_REAR_VOLUME,
                            VehicleServiceConstants.PamAlertVolumeRearId.LOW);
                    } else if (propertyValue == CpuComServiceConstants.PamAlertVolumeRear.MED) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .PAM_ALERT_REAR_VOLUME,
                            VehicleServiceConstants.PamAlertVolumeRearId.MED);
                    } else if (propertyValue == CpuComServiceConstants.PamAlertVolumeRear.HIGH) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .PAM_ALERT_REAR_VOLUME,
                            VehicleServiceConstants.PamAlertVolumeRearId.HIGH);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PAM_ALERT_REAR_VOLUME, VALUE :" + propertyValue);
                    }
                } else {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .PAM_ALERT_REAR_VOLUME, (int) propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST:

                if (propertyValue == CpuComServiceConstants.TrafficSignAssist.OFF) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .SAFETY_TRAFFIC_SIGN_ASSIST,
                        VehicleServiceConstants.TrafficSignAssistId.OFF);
                } else if (propertyValue == CpuComServiceConstants.TrafficSignAssist.ON) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .SAFETY_TRAFFIC_SIGN_ASSIST,
                        VehicleServiceConstants.TrafficSignAssistId.ON);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SAFETY_TRAFFIC_SIGN_ASSIST, VALUE :" + propertyValue);
                }
                break;

            case Kind.SAFETY_TRAFFIC_SIGN_INFORMATION:

                if (propertyValue == CpuComServiceConstants.TrafficSignAssist.OFF) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .SAFETY_TRAFFIC_SIGN_INFORMATION,
                        VehicleServiceConstants.TrafficSignAssistId.OFF);
                } else if (propertyValue == CpuComServiceConstants.TrafficSignAssist.ON) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .SAFETY_TRAFFIC_SIGN_INFORMATION,
                        VehicleServiceConstants.TrafficSignAssistId.ON);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SAFETY_TRAFFIC_SIGN_INFORMATION, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING:

                if (propertyValue == CpuComServiceConstants.TrafficSignWarn.OFF) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SAFETY_TRAFFIC_SIGN_ASSIST_WARNING, VehicleServiceConstants.TrafficSignWarn.OFF);
                } else if (propertyValue == CpuComServiceConstants.TrafficSignWarn.VISUAL) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SAFETY_TRAFFIC_SIGN_ASSIST_WARNING, VehicleServiceConstants.TrafficSignWarn.VISUAL);
                } else if (propertyValue == CpuComServiceConstants.TrafficSignWarn.VISUAL_CHIME) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SAFETY_TRAFFIC_SIGN_ASSIST_WARNING, VehicleServiceConstants.TrafficSignWarn.VISUAL_CHIME);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SAFETY_TRAFFIC_SIGN_ASSIST_WARNING, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER:

                if (propertyValue == CpuComServiceConstants.SignCaptureMode.AUTOMATIC) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .SAFETY_INTELLIGENT_SPEED_LIMITER,
                        VehicleServiceConstants.SignCaptureMode.AUTOMATIC);
                } else if (propertyValue == CpuComServiceConstants.SignCaptureMode.CONFIRMATION) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .SAFETY_INTELLIGENT_SPEED_LIMITER,
                        VehicleServiceConstants.SignCaptureMode.CONFIRMATION);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SAFETY_INTELLIGENT_SPEED_LIMITER, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER_W_OUT_CONFIRMATION:

                if (propertyValue == CpuComServiceConstants.IntelligentSpeed.OFF) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .SAFETY_INTELLIGENT_SPEED_LIMITER_W_OUT_CONFIRMATION,
                        VehicleServiceConstants.IntelligentSpeed.OFF);
                } else if (propertyValue == CpuComServiceConstants.IntelligentSpeed.ON) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .SAFETY_INTELLIGENT_SPEED_LIMITER_W_OUT_CONFIRMATION,
                        VehicleServiceConstants.IntelligentSpeed.ON);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SAFETY_INTELLIGENT_SPEED_LIMITER_W_OUT_CONFIRMATION, VALUE :"
                            + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION:

                if (propertyValue == CpuComServiceConstants.NewSpeedIndication.OFF) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SAFETY_NEW_SPEED_ZONE_INDICATION, VehicleServiceConstants.NewSpeedIndication.OFF);
                } else if (propertyValue == CpuComServiceConstants.NewSpeedIndication.VISUAL) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SAFETY_NEW_SPEED_ZONE_INDICATION, VehicleServiceConstants.NewSpeedIndication.VISUAL);
                } else if (propertyValue == CpuComServiceConstants.NewSpeedIndication.CHIME) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SAFETY_NEW_SPEED_ZONE_INDICATION, VehicleServiceConstants.NewSpeedIndication.CHIME);
                } else if (propertyValue == CpuComServiceConstants.NewSpeedIndication.VISUAL_CHIME) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SAFETY_NEW_SPEED_ZONE_INDICATION, VehicleServiceConstants.NewSpeedIndication.VISUAL_CHIME);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SAFETY_NEW_SPEED_ZONE_INDICATION, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT_WL23:
                if (isWL23() || isDT25()) {
                    if (propertyValue == CpuComServiceConstants.RearSeatAlert.OFF) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .REAR_SEAT_ALERT_WL23, VehicleServiceConstants.RearSeatAlert.OFF);
                    } else if (propertyValue == CpuComServiceConstants.RearSeatAlert.ON) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .REAR_SEAT_ALERT_WL23, VehicleServiceConstants.RearSeatAlert.ON);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "Rear Seat Alert, VALUE :" + propertyValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.POWER_LEVEL:

                if (propertyValue == CpuComServiceConstants.PowerLevel.LEVEL_ONE) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .POWER_LEVEL, VehicleServiceConstants.PowerLevel.LEVEL_ONE);

                } else if (propertyValue == CpuComServiceConstants.PowerLevel.LEVEL_TWO) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .POWER_LEVEL, VehicleServiceConstants.PowerLevel.LEVEL_TWO);

                } else if (propertyValue == CpuComServiceConstants.PowerLevel.LEVEL_THREE) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .POWER_LEVEL, VehicleServiceConstants.PowerLevel.LEVEL_THREE);

                } else if (propertyValue == CpuComServiceConstants.PowerLevel.LEVEL_FOUR) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .POWER_LEVEL, VehicleServiceConstants.PowerLevel.LEVEL_FOUR);

                } else if (propertyValue == CpuComServiceConstants.PowerLevel.LEVEL_FIVE) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .POWER_LEVEL, VehicleServiceConstants.PowerLevel.LEVEL_FIVE);

                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "POWER_LEVEL, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT:

                if (propertyValue == CpuComServiceConstants.LaneManagement.VIB_ONLY) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT, VehicleServiceConstants.LaneManagement.VIB_ONLY);
                } else if (propertyValue == CpuComServiceConstants.LaneManagement.STEER_ASST_ONLY) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT, VehicleServiceConstants.LaneManagement
                        .STEER_ASST_ONLY);
                } else if (propertyValue == CpuComServiceConstants.LaneManagement.VIB_STEER_ASST) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT, VehicleServiceConstants
                        .LaneManagement.VIB_STEER_ASST);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT, VALUE :"
                            + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH:

                if (propertyValue == CpuComServiceConstants.LaneManagementStrength.LOW) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH, VehicleServiceConstants
                        .LaneManagementStrength.LOW);
                } else if (propertyValue == CpuComServiceConstants.LaneManagementStrength.MEDIUM) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH, VehicleServiceConstants
                        .LaneManagementStrength.MEDIUM);
                } else if (propertyValue == CpuComServiceConstants.LaneManagementStrength.HIGH) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH, VehicleServiceConstants
                        .LaneManagementStrength.HIGH);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH, VALUE :"
                            + propertyValue);
                }
                break;


            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH:

                if (propertyValue == CpuComServiceConstants.LaneManagementStrength.LOW) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH, VehicleServiceConstants
                        .LaneManagementStrength.LOW);
                } else if (propertyValue == CpuComServiceConstants.LaneManagementStrength.MEDIUM) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH, VehicleServiceConstants
                        .LaneManagementStrength.MEDIUM);
                } else if (propertyValue == CpuComServiceConstants.LaneManagementStrength.HIGH) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH, VehicleServiceConstants
                        .LaneManagementStrength.HIGH);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH, VALUE :"
                            + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT:

                if (isPNetArchitecture()) {
                    if (propertyValue == CpuComServiceConstants.TrailerLengthforBlindSpotAlertPNet.AUTO) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT, VehicleServiceConstants
                            .TrailerLengthforBlindSpotAlert.AUTO);
                    } else if (propertyValue == CpuComServiceConstants.TrailerLengthforBlindSpotAlertPNet.MAX) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT, VehicleServiceConstants
                            .TrailerLengthforBlindSpotAlert.MAX);
                    } else {
                        TraceLog.log(Log.INFO, "PNET TRAILER_LENGTH", "Invalid Status " + propertyValue);
                    }
                } else if (isDT25()) {
                    if (propertyValue == CpuComServiceConstants.TrailerLengthforBlindSpotAlertDT25.AUTO) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT, VehicleServiceConstants
                                .TrailerLengthforBlindSpotAlert.AUTO);
                    } else if (propertyValue == CpuComServiceConstants.TrailerLengthforBlindSpotAlertDT25.MAX) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT, VehicleServiceConstants
                                .TrailerLengthforBlindSpotAlert.MAX);
                    } else {
                        TraceLog.log(Log.INFO, "DT25 TRAILER_LENGTH", "Invalid Status " + propertyValue);
                    }
                } else {
                    if (propertyValue == CpuComServiceConstants.TrailerLengthforBlindSpotAlert.AUTO) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT, VehicleServiceConstants
                            .TrailerLengthforBlindSpotAlert.AUTO);
                    } else if (propertyValue == CpuComServiceConstants.TrailerLengthforBlindSpotAlert.MAX) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT, VehicleServiceConstants
                            .TrailerLengthforBlindSpotAlert.MAX);
                    } else {
                        TraceLog.log(Log.INFO, "TRAILER_LENGTH", "Invalid Status " + propertyValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.NIGHT_VISION:

                if (propertyValue == CpuComServiceConstants.NightVision.OFF) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .NIGHT_VISION, VehicleServiceConstants.NightVision.OFF);
                } else if (propertyValue == CpuComServiceConstants.NightVision.ON) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .NIGHT_VISION, VehicleServiceConstants.NightVision.ON);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "NIGHT_VISION, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT:
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                    "PNET PED_EM_BREAK_WARN_OFF :" + propertyValue);

                if (propertyValue == CpuComServiceConstants.PedestrianEmgBreaking.OFF) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .PED_EM_BREAK_WARN_ACT, VehicleServiceConstants.PedestrianEmgBreaking.OFF);
                } else if (propertyValue == CpuComServiceConstants.PedestrianEmgBreaking.ON) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .PED_EM_BREAK_WARN_ACT, VehicleServiceConstants.PedestrianEmgBreaking.ON);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "PED_EM_BREAK_WARN_ACT, VALUE :" + propertyValue);
                }
                break;

            case Kind.RKE_MEMORY_LINK_ENABLE:

                if (propertyValue == CpuComServiceConstants.RkeLinkedMemory.OFF) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .RKE_MEMORY_LINK_ENABLE, VehicleServiceConstants.RkeLinkedMemory.OFF);
                } else if (propertyValue == CpuComServiceConstants.RkeLinkedMemory.ON) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .RKE_MEMORY_LINK_ENABLE, VehicleServiceConstants.RkeLinkedMemory.ON);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "RKE_MEMORY_LINK_ENABLE, VALUE :" + propertyValue);
                }
                break;

            case Kind.SAFETY_HILL_START_ASSIST:

                if (propertyValue == CpuComServiceConstants.HillStartAssist.OFF) {

                    mPropertyValueMap.put(Kind
                        .SAFETY_HILL_START_ASSIST, VehicleServiceConstants.HillStart.OFF);
                } else if (propertyValue == CpuComServiceConstants.HillStartAssist.ON) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SAFETY_HILL_START_ASSIST, VehicleServiceConstants.HillStart.ON);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SAFETY_HILL_START_ASSIST, VALUE :" + propertyValue);
                }
                break;

            case Kind.TIRE_FILL_ALERT:
                if (isPNetArchitecture()) {
                    if (propertyValue == CpuComServiceConstants.TireFillAssist.OFF) {
                        mPropertyValueMap.put(Kind
                                .TIRE_FILL_ALERT, VehicleServiceConstants.TireFillAlert.CFG_DSBL);
                    } else if (propertyValue == CpuComServiceConstants.TireFillAssist.ON) {
                        mPropertyValueMap.put(Kind
                                .TIRE_FILL_ALERT, VehicleServiceConstants.TireFillAlert.CFG_ENBL);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "TIRE_FILL_ALERT, VALUE :" + propertyValue);
                    }
                } else {
                    if (propertyValue == CpuComServiceConstants.TireFillAssist.OFF) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TIRE_FILL_ALERT, VehicleServiceConstants.TireFillAssist.OFF);
                    } else if (propertyValue == CpuComServiceConstants.TireFillAssist.ON) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TIRE_FILL_ALERT, VehicleServiceConstants.TireFillAssist.ON);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "TIRE_FILL_ALERT, VALUE :" + propertyValue);
                    }
                }
                break;

            case Kind.REAR_SEAT_ALERT:
                if (propertyValue == CpuComServiceConstants.RearSeatAlert.OFF) {
                    mPropertyValueMap.put(Kind
                        .REAR_SEAT_ALERT, VehicleServiceConstants.RearSeatAlert.OFF);
                } else if (propertyValue == CpuComServiceConstants.RearSeatAlert.ON) {
                    mPropertyValueMap.put(Kind
                        .REAR_SEAT_ALERT, VehicleServiceConstants.RearSeatAlert.ON);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "Rear Seat Alert, VALUE :" + propertyValue);
                }
                break;

            default:
                break;


        }
        exitLog();
    }

    /**
     * @param propertyValue : property value.
     * @brief Method to get the vehicle service property constant for Lane sense warning for RU.
     */
    private void getRuVehicleLdwSensibility(byte propertyValue) {
        if (propertyValue == CpuComServiceConstants.LdwSensibilityPnetForRu.EARLY) {

            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                .SAFETY_LANE_SENSE_WARNING, VehicleServiceConstants.LdwSensibilityId
                .EARLY);
        } else if (propertyValue == CpuComServiceConstants.LdwSensibilityPnetForRu.MEDIUM) {

            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                .SAFETY_LANE_SENSE_WARNING, VehicleServiceConstants.LdwSensibilityId
                .MEDIUM);
        } else if (propertyValue == CpuComServiceConstants.LdwSensibilityPnetForRu.LATE) {

            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                .SAFETY_LANE_SENSE_WARNING, VehicleServiceConstants.LdwSensibilityId
                .LATE);
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "SAFETY_LANE_SENSE_WARNING, VALUE :" + propertyValue);

        }

    }

    /**
     * @param propertyValue : property value.
     * @brief Method to get the vehicle service property constant for Lane sense warning for Car models except RU.
     */
    private void getVehicleLdwSensibility(byte propertyValue) {
        if (propertyValue == CpuComServiceConstants.LdwSensibility.EARLY) {

            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                .SAFETY_LANE_SENSE_WARNING, VehicleServiceConstants.LdwSensibilityId
                .EARLY);
        } else if (propertyValue == CpuComServiceConstants.LdwSensibility.MEDIUM) {

            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                .SAFETY_LANE_SENSE_WARNING, VehicleServiceConstants.LdwSensibilityId
                .MEDIUM);
        } else if (propertyValue == CpuComServiceConstants.LdwSensibility.LATE) {

            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                .SAFETY_LANE_SENSE_WARNING, VehicleServiceConstants.LdwSensibilityId
                .LATE);
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "SAFETY_LANE_SENSE_WARNING, VALUE :" + propertyValue);
        }
    }


    /**
     * @param settingId     : setting id.
     * @param propertyValue : property value.
     * @brief Method to get the vehicle service property constant for Suspension feature.
     */

    private void getVehicleSuspensionConstantValue(int settingId, byte propertyValue) {

        entryLog();
        switch (settingId) {

            case Kind.SUSPENSION_SOUND_HORN_WITH_LOWER:

                if (propertyValue == CpuComServiceConstants.SuspensionSoundHorn.DISABLE) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SUSPENSION_SOUND_HORN_WITH_LOWER, VehicleServiceConstants.SuspensionSoundHornLower.OFF);
                } else if (propertyValue == CpuComServiceConstants.SuspensionSoundHorn.ENABLE) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SUSPENSION_SOUND_HORN_WITH_LOWER, VehicleServiceConstants.SuspensionSoundHornLower.ON);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SUSPENSION_SOUND_HORN_WITH_LOWER, VALUE :" + propertyValue);
                }
                break;

            case Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER:

                if (propertyValue == CpuComServiceConstants.SuspensionFlashLights.DISABLE) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SUSPENSION_FLASH_LIGHTS_WITH_LOWER, VehicleServiceConstants.FlashLightsLower.OFF);
                } else if (propertyValue == CpuComServiceConstants.SuspensionFlashLights.ENABLE) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SUSPENSION_FLASH_LIGHTS_WITH_LOWER, VehicleServiceConstants.FlashLightsLower.ON);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SUSPENSION_FLASH_LIGHTS_WITH_LOWER, VALUE :" + propertyValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION:

                if (propertyValue == CpuComServiceConstants.SuspensionAutoEntryExit.OFF) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION, VehicleServiceConstants.SuspensionAutoEntry.OFF);
                } else if (propertyValue == CpuComServiceConstants.SuspensionAutoEntryExit.ON) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION, VehicleServiceConstants.SuspensionAutoEntry.ON);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION, VALUE :"
                            + propertyValue);
                }
                break;


            case VsmServiceInterfaceConstants.Kind.SUSPENSION_AUXILIARY_MODE:
                if (propertyValue == CpuComServiceConstants.SuspensionAuxillary.OFF) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SUSPENSION_AUXILIARY_MODE, VehicleServiceConstants.SuspensionAuxillary
                        .OFF);
                } else if (propertyValue == CpuComServiceConstants.SuspensionAuxillary.TRANSPORT) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SUSPENSION_AUXILIARY_MODE, VehicleServiceConstants.SuspensionAuxillary
                        .TRANSPORT);
                } else if (propertyValue == CpuComServiceConstants.SuspensionAuxillary.WHEEL_ALIGNMENT) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SUSPENSION_AUXILIARY_MODE, VehicleServiceConstants.SuspensionAuxillary
                        .WHEEL_ALIGNMENT);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SUSPENSION_AUXILIARY_MODE, VALUE :" + propertyValue);
                }
                break;


            case VsmServiceInterfaceConstants.Kind.SUSPENSION_TIRE_JACK_MODE:

                if (propertyValue == CpuComServiceConstants.SuspensionTireJack.OFF) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SUSPENSION_TIRE_JACK_MODE, VehicleServiceConstants.SuspensionTireJack.OFF);
                } else if (propertyValue == CpuComServiceConstants.SuspensionTireJack.ON) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SUSPENSION_TIRE_JACK_MODE, VehicleServiceConstants.SuspensionTireJack.ON);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SUSPENSION_TIRE_JACK_MODE, VALUE :" + propertyValue);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES:

                if (propertyValue == CpuComServiceConstants.SuspensionDisplayMsg.ALL) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SUSPENSION_DISPLAY_SUSPENSION_MESSAGES, VehicleServiceConstants.SuspensionDisplayMsg.ALL);
                } else if (propertyValue == CpuComServiceConstants.SuspensionDisplayMsg.WARNINGS_ONLY) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SUSPENSION_DISPLAY_SUSPENSION_MESSAGES, VehicleServiceConstants.SuspensionDisplayMsg
                        .WARNINGS_ONLY);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SUSPENSION_DISPLAY_SUSPENSION_MESSAGES, VALUE :"
                            + propertyValue);
                }
                break;

            case Kind.SUSPENSION_AERO_MODE:

                if (propertyValue == CpuComServiceConstants.SuspensionAeroMode.OFF) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SUSPENSION_AERO_MODE, VehicleServiceConstants.SuspensionAeroMode.OFF);
                } else if (propertyValue == CpuComServiceConstants.SuspensionAeroMode.ON) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SUSPENSION_AERO_MODE, VehicleServiceConstants.SuspensionAeroMode.ON);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SUSPENSION_AERO_MODE, VALUE :" + propertyValue);
                }
                break;

            case Kind.SUSPENSION_TRANSPORT_MODE:

                if (propertyValue == CpuComServiceConstants.SuspensionTransportMode.OFF) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SUSPENSION_TRANSPORT_MODE, VehicleServiceConstants.SuspensionTransportMode.OFF);
                } else if (propertyValue == CpuComServiceConstants.SuspensionTransportMode.ON) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SUSPENSION_TRANSPORT_MODE, VehicleServiceConstants.SuspensionTransportMode.ON);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SUSPENSION_TRANSPORT_MODE, VALUE :" + propertyValue);
                }
                break;

            case Kind.SUSPENSION_WHEEL_ALIGNMENT:

                if (propertyValue == CpuComServiceConstants.SuspensionWheelAlignmentMode.OFF) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SUSPENSION_WHEEL_ALIGNMENT, VehicleServiceConstants.SuspensionWheelAlignmentMode.OFF);
                } else if (propertyValue == CpuComServiceConstants.SuspensionWheelAlignmentMode.ON) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .SUSPENSION_WHEEL_ALIGNMENT, VehicleServiceConstants.SuspensionWheelAlignmentMode.ON);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SUSPENSION_WHEEL_ALIGNMENT, VALUE :" + propertyValue);
                }
                break;

            case Kind.SUSPENSION_DEFAULT_RIDE_HEIGHT:

                if (propertyValue == CpuComServiceConstants.SuspensionDefaultRideHeight.NORMAL) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .SUSPENSION_DEFAULT_RIDE_HEIGHT, VehicleServiceConstants
                            .SuspensionDefaultRideHeight.NORMAL);
                } else if (propertyValue == CpuComServiceConstants.SuspensionDefaultRideHeight.AERO) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .SUSPENSION_DEFAULT_RIDE_HEIGHT, VehicleServiceConstants
                            .SuspensionDefaultRideHeight.AERO);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "SUSPENSION_DEFAULT_RIDE_HEIGHT, VALUE :" + propertyValue);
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
     * @brief Method to get the cpu com service property constant for Key Off options feature.
     */

    private byte getCpuComSuspensionConstantValue(int settingId, int settingValue) {

        entryLog();
        byte value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
        switch (settingId) {
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_SOUND_HORN_WITH_LOWER:
                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.SuspensionSoundHornLower.OFF) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                    } else if (settingValue == VehicleServiceConstants.SuspensionSoundHornLower.ON) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "PNET SUSPENSION_SOUND_HORN_WITH_LOWER, VALUE :"
                                        + settingValue);
                    }
                } else {
                    if (isDT25()) {
                        if (settingValue == VehicleServiceConstants.SuspensionSoundHornLower.OFF) {
                            value = CpuComServiceConstants.SuspensionSoundHorn.DISABLE;
                        } else if (settingValue == VehicleServiceConstants.SuspensionSoundHornLower.ON) {
                            value = CpuComServiceConstants.SuspensionSoundHorn.ENABLE;
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                    "PNET SUSPENSION_SOUND_HORN_WITH_LOWER, VALUE :"
                                            + settingValue);
                        }
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER:
                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.FlashLightsLower.OFF) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                    } else if (settingValue == VehicleServiceConstants.FlashLightsLower.ON) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "PNET SUSPENSION_FLASH_LIGHTS_WITH_LOWER, VALUE :"
                                        + settingValue);
                    }
                } else {
                    if (isDT25()) {
                        if (settingValue == VehicleServiceConstants.FlashLightsLower.OFF) {
                            value = CpuComServiceConstants.SuspensionFlashLights.DISABLE;
                        } else if (settingValue == VehicleServiceConstants.FlashLightsLower.ON) {
                            value = CpuComServiceConstants.SuspensionFlashLights.ENABLE;
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                    "PNET SUSPENSION_FLASH_LIGHTS_WITH_LOWER, VALUE :"
                                            + settingValue);
                        }
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION:

                if (settingValue == VehicleServiceConstants.SuspensionAutoEntry.OFF) {

                    value = CpuComServiceConstants.SuspensionAutoEntryExit.OFF;
                } else if (settingValue == VehicleServiceConstants.SuspensionAutoEntry
                    .ON) {
                    value = CpuComServiceConstants.SuspensionAutoEntryExit.ON;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION, VALUE :"
                            + settingValue);
                }

                break;

            case Kind.SUSPENSION_AERO_MODE:

                if (settingValue == VehicleServiceConstants.SuspensionAeroMode.OFF) {
                    value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                } else if (settingValue == VehicleServiceConstants.SuspensionAeroMode.ON) {
                    value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "PNET SUSPENSION_TIRE_JACK_MODE, VALUE :" + settingValue);
                }

                break;

            case VsmServiceInterfaceConstants.Kind.SUSPENSION_TIRE_JACK_MODE:

                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.SuspensionTireJack.OFF) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                    } else if (settingValue == VehicleServiceConstants.SuspensionTireJack.ON) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET SUSPENSION_TIRE_JACK_MODE, VALUE :" + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.SuspensionTireJack.OFF) {
                        value = CpuComServiceConstants.SuspensionTireJack.OFF;
                    } else if (settingValue == VehicleServiceConstants.SuspensionTireJack.ON) {
                        value = CpuComServiceConstants.SuspensionTireJack.ON;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "SUSPENSION_TIRE_JACK_MODE, VALUE :" + settingValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.SUSPENSION_AUXILIARY_MODE:

                if (settingValue == VehicleServiceConstants.SuspensionAuxillary.OFF) {
                    value = CpuComServiceConstants.SuspensionAuxillary.OFF;
                } else if (settingValue == VehicleServiceConstants.SuspensionAuxillary.TRANSPORT) {
                    value = CpuComServiceConstants.SuspensionAuxillary.TRANSPORT;
                } else if (settingValue == VehicleServiceConstants.SuspensionAuxillary.WHEEL_ALIGNMENT) {
                    value = CpuComServiceConstants.SuspensionAuxillary.WHEEL_ALIGNMENT;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SUSPENSION_AUXILIARY_MODE, VALUE :" + settingValue);
                }

                break;

            case VsmServiceInterfaceConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES:

                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.SuspensionDisplayMsg.ALL) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                    } else if (settingValue == VehicleServiceConstants.SuspensionDisplayMsg.WARNINGS_ONLY) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET SUSPENSION_DISPLAY_SUSPENSION_MESSAGES, VALUE :"
                                + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.SuspensionDisplayMsg.ALL) {
                        value = CpuComServiceConstants.SuspensionDisplayMsg.ALL;
                    } else if (settingValue == VehicleServiceConstants.SuspensionDisplayMsg.WARNINGS_ONLY) {
                        value = CpuComServiceConstants.SuspensionDisplayMsg.WARNINGS_ONLY;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "SUSPENSION_DISPLAY_SUSPENSION_MESSAGES, VALUE :"
                                + settingValue);
                    }
                }
                break;

            case Kind.SUSPENSION_TRANSPORT_MODE:

                if (settingValue == VehicleServiceConstants.SuspensionTransportMode.OFF) {
                    value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                } else if (settingValue == VehicleServiceConstants.SuspensionTransportMode.ON) {
                    value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "PNET SuspensionTransportMode, VALUE :" + settingValue);
                }

                break;

            case Kind.SUSPENSION_WHEEL_ALIGNMENT:

                if (settingValue == VehicleServiceConstants.SuspensionWheelAlignmentMode.OFF) {
                    value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                } else if (settingValue == VehicleServiceConstants.SuspensionWheelAlignmentMode.ON) {
                    value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "PNET SUSPENSION_WHEEL_ALIGNMENT, VALUE :" + settingValue);
                }
                break;

            case Kind.SUSPENSION_DEFAULT_RIDE_HEIGHT:
                if (settingValue == VehicleServiceConstants.SuspensionDefaultRideHeight.NORMAL) {
                    value = CpuComServiceConstants.SuspensionDefaultRideHeight.NORMAL;
                } else if (settingValue == VehicleServiceConstants.SuspensionDefaultRideHeight.AERO) {
                    value = CpuComServiceConstants.SuspensionDefaultRideHeight.AERO;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "SUSPENSION_DEFAULT_RIDE_HEIGHT, VALUE :" + settingValue);
                }
                break;

            default:
                break;
        }
        exitLog();
        return value;
    }


    /**
     * @param settingId     : setting id.
     * @param settingsValue : settings value.
     * @brief Method to get the vehicle service property constant for audio feature.
     */

    private byte getAudioConstantValue(int settingId, int settingsValue) {

        entryLog();
        byte value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
        switch (settingId) {

            case VsmServiceInterfaceConstants.Kind.AUTO_ON_RADIO:

                if (settingsValue == VehicleServiceConstants.AudioAutoOnRadioId.ACTIVE) {
                    value = CpuComServiceConstants.AudioAutoOnRadio.ACTIVE;

                } else if (settingsValue == VehicleServiceConstants.AudioAutoOnRadioId.NOT_ACTIVE) {
                    value = CpuComServiceConstants.AudioAutoOnRadio.NOT_ACTIVE;

                } else if (settingsValue == VehicleServiceConstants.AudioAutoOnRadioId.RECALL) {
                    value = CpuComServiceConstants.AudioAutoOnRadio.RECALL;

                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "AUTO_ON_RADIO, VALUE :" + settingsValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.RADIO_OFF_WITH_DOOR:

                if (settingsValue == VehicleServiceConstants.RadioOffWithDoorId.OFF) {
                    value = CpuComServiceConstants.RadioOffWithDoorId.OFF;

                } else if (settingsValue == VehicleServiceConstants.RadioOffWithDoorId.ON) {
                    value = CpuComServiceConstants.RadioOffWithDoorId.ON;

                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "RADIO_OFF_WITH_DOOR, VALUE :" + settingsValue);
                }
                break;


            default:
                value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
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
        byte value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;

        switch (settingId) {

            case VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS:

                if (settingValue == VehicleServiceConstants.CorneringEnableId.TRUE) {

                    value = CpuComServiceConstants.CorneringEnable.TRUE;
                } else if (settingValue == VehicleServiceConstants.CorneringEnableId.FALSE) {
                    value = CpuComServiceConstants.CorneringEnable.FALSE;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "LIGHT_CORNERING_LIGHTS, VALUE :" + settingValue);
                }
                break;


            case VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR:

                if (settingValue == VehicleServiceConstants.FlashLightWithSlidingDoor.OFF) {

                    value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                } else if (settingValue == VehicleServiceConstants.FlashLightWithSlidingDoor.ON) {

                    value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "PNET FLASH_LIGHT_WITH_SLIDING_DOOR_VALUE :" + settingValue);
                }

                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS:
                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.RearCargoLight.OFF) {

                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                    } else if (settingValue == VehicleServiceConstants.RearCargoLight.ON) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "LIGHT_REAR_GUIDANCE_CARGO_LIGHTS, VALUE :" + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.RearCargoLight.OFF) {
                        value = CpuComServiceConstants.RearGuidanceLightWithCargoLight.OFF;
                    } else if (settingValue == VehicleServiceConstants.RearCargoLight.ON) {
                        value = CpuComServiceConstants.RearGuidanceLightWithCargoLight.ON;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "LIGHT_REAR_GUIDANCE_CARGO_LIGHTS, VALUE :" + settingValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS:

                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.HeadlightWithWipers.ON) {

                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                    } else if (settingValue == VehicleServiceConstants.HeadlightWithWipers.OFF) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "LIGHT_HEADLIGHTS_WITH_WIPERS, VALUE :" + settingValue);
                    }
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "LIGHT_HEADLIGHTS_WITH_WIPERS settingValue :" + settingValue);
                    if (settingValue == VehicleServiceConstants.HeadlightWithWipers.ON) {

                        value = CpuComServiceConstants.HeadlightWithWipers.ON;
                    } else if (settingValue == VehicleServiceConstants.HeadlightWithWipers.OFF) {
                        value = CpuComServiceConstants.HeadlightWithWipers.OFF;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "LIGHT_HEADLIGHTS_WITH_WIPERS, VALUE :" + settingValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY:

                if (settingValue == VehicleServiceConstants.ExternalLightSensorLevelId.LEVEL_0) {

                    value = CpuComServiceConstants.ExternalLightSensorLevel.LEVEL_0;
                } else if (settingValue == VehicleServiceConstants.ExternalLightSensorLevelId
                    .LEVEL_1) {

                    value = CpuComServiceConstants.ExternalLightSensorLevel.LEVEL_1;
                } else if (settingValue == VehicleServiceConstants.ExternalLightSensorLevelId
                    .LEVEL_2) {

                    value = CpuComServiceConstants.ExternalLightSensorLevel.LEVEL_2;
                } else if (settingValue == VehicleServiceConstants.ExternalLightSensorLevelId
                    .LEVEL_3) {

                    value = CpuComServiceConstants.ExternalLightSensorLevel.LEVEL_3;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "LIGHT_HEADLIGHT_SENSITIVITY, VALUE :" + settingValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY:

                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.HeadlightsOffDelayId.ZERO_SEC) {

                        value = CpuComServiceConstants.HeadlightsOffDelayPNet.ZERO_SEC;
                    } else if (settingValue == VehicleServiceConstants.HeadlightsOffDelayId
                        .THIRTY_SEC) {
                        value = CpuComServiceConstants.HeadlightsOffDelayPNet.THIRTY_SEC;
                    } else if (settingValue == VehicleServiceConstants.HeadlightsOffDelayId
                        .SIXTY_SEC) {

                        value = CpuComServiceConstants.HeadlightsOffDelayPNet.SIXTY_SEC;
                    } else if (settingValue == VehicleServiceConstants.HeadlightsOffDelayId
                        .NINTY_SEC) {

                        value = CpuComServiceConstants.HeadlightsOffDelayPNet.NINTY_SEC;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET LIGHT_HEADLIGHT_OFF_DELAY, VALUE :" + settingValue);
                    }
                } else {
                    if (!isDT25()) {
                        setPropertyValueMap(settingId, settingValue);
                    }

                    if (settingValue == VehicleServiceConstants.HeadlightsOffDelayId.ZERO_SEC) {

                        value = CpuComServiceConstants.HeadlightsOffDelay.ZERO_SEC;
                    } else if (settingValue == VehicleServiceConstants.HeadlightsOffDelayId
                        .THIRTY_SEC) {
                        value = CpuComServiceConstants.HeadlightsOffDelay.THIRTY_SEC;
                    } else if (settingValue == VehicleServiceConstants.HeadlightsOffDelayId
                        .SIXTY_SEC) {

                        value = CpuComServiceConstants.HeadlightsOffDelay.SIXTY_SEC;
                    } else if (settingValue == VehicleServiceConstants.HeadlightsOffDelayId
                        .NINTY_SEC) {

                        value = CpuComServiceConstants.HeadlightsOffDelay.NINTY_SEC;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "LIGHT_HEADLIGHT_OFF_DELAY, VALUE :" + settingValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH:

                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.HeadlightIllumination.ZERO_SEC) {

                        value = CpuComServiceConstants.HeadlightIlluminationPNet.ZERO_SEC;
                    } else if (settingValue == VehicleServiceConstants.HeadlightIllumination
                        .THIRTY_SEC) {
                        value = CpuComServiceConstants.HeadlightIlluminationPNet.THIRTY_SEC;
                    } else if (settingValue == VehicleServiceConstants.HeadlightIllumination
                        .SIXTY_SEC) {

                        value = CpuComServiceConstants.HeadlightIlluminationPNet.SIXTY_SEC;
                    } else if (settingValue == VehicleServiceConstants.HeadlightIllumination
                        .NINTY_SEC) {

                        value = CpuComServiceConstants.HeadlightIlluminationPNet.NINTY_SEC;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH, VALUE :"
                                + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.HeadlightIllumination.ZERO_SEC) {

                        value = CpuComServiceConstants.HeadlightIllumination.ZERO_SEC;
                    } else if (settingValue == VehicleServiceConstants.HeadlightIllumination
                        .THIRTY_SEC) {
                        value = CpuComServiceConstants.HeadlightIllumination.THIRTY_SEC;
                    } else if (settingValue == VehicleServiceConstants.HeadlightIllumination
                        .SIXTY_SEC) {

                        value = CpuComServiceConstants.HeadlightIllumination.SIXTY_SEC;
                    } else if (settingValue == VehicleServiceConstants.HeadlightIllumination
                        .NINTY_SEC) {

                        value = CpuComServiceConstants.HeadlightIllumination.NINTY_SEC;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH, VALUE :"
                                + settingValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS:

                if (settingValue == VehicleServiceConstants.GreetingLightsEnableId.FALSE) {
                    value = CpuComServiceConstants.GreetingLightsEnable.FALSE;
                } else if (settingValue == VehicleServiceConstants.GreetingLightsEnableId.TRUE) {
                    value = CpuComServiceConstants.GreetingLightsEnable.TRUE;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "LIGHT_GREETING_LIGHTS, VALUE :" + settingValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL:

                if (settingValue == VehicleServiceConstants.GreetingLightsLevelId.LEVEL_0) {
                    value = CpuComServiceConstants.GreetingLightsLevel.LEVEL_0;
                } else if (settingValue == VehicleServiceConstants.GreetingLightLevelId.THIRTY_SEC) {
                    value = CpuComServiceConstants.GreetingLightsLevel.LEVEL_30;
                } else if (settingValue == VehicleServiceConstants.GreetingLightLevelId.SIXTY_SEC) {
                    value = CpuComServiceConstants.GreetingLightsLevel.LEVEL_60;
                } else if (settingValue == VehicleServiceConstants.GreetingLightLevelId.NINTY_SEC) {
                    value = CpuComServiceConstants.GreetingLightsLevel.LEVEL_90;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "LIGHT_GREETING_LIGHTS_LEVEL, VALUE :" + settingValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS:

                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.AutoHighBeamEnableId.ENABLE) {

                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                    } else if (settingValue == VehicleServiceConstants.AutoHighBeamEnableId
                        .NOT_ENABLE) {

                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET LIGHT_AUTO_DIM_HIGH_BEAMS, VALUE :" + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.AutoHighBeamEnableId.ENABLE) {

                        value = CpuComServiceConstants.AutoHighBeamEnable.ENABLE;
                    } else if (settingValue == VehicleServiceConstants.AutoHighBeamEnableId
                        .NOT_ENABLE) {

                        value = CpuComServiceConstants.AutoHighBeamEnable.NOT_ENABLE;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "LIGHT_AUTO_DIM_HIGH_BEAMS, VALUE :" + settingValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_ADAPTIVE_FRONT_LIGHTS:

                if (settingValue == VehicleServiceConstants.AflEnableId.OFF) {

                    value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                } else if (settingValue == VehicleServiceConstants.AflEnableId.ON) {

                    value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "PNET LIGHT_ADAPTIVE_FRONT_LIGHTS, VALUE :" + settingValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS:

                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.DrlEnableIdPNet.OFF) {

                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                    } else if (settingValue == VehicleServiceConstants.DrlEnableIdPNet.ON) {

                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "LIGHT_DAYTIME_RUNNING_LIGHTS, VALUE :" + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.DrlEnableId.FALSE) {

                        value = CpuComServiceConstants.DrlEnableNotPnet.FALSE;
                    } else if (settingValue == VehicleServiceConstants.DrlEnableId.TRUE) {

                        value = CpuComServiceConstants.DrlEnableNotPnet.TRUE;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "LIGHT_DAYTIME_RUNNING_LIGHTS, VALUE :" + settingValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING:

                if (settingValue == VehicleServiceConstants.AmbientLightingLevelId.LEVEL_1) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_1;
                } else if (settingValue == VehicleServiceConstants.AmbientLightingLevelId.LEVEL_2) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_2;
                } else if (settingValue == VehicleServiceConstants.AmbientLightingLevelId.LEVEL_3) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_3;
                } else if (settingValue == VehicleServiceConstants.AmbientLightingLevelId.LEVEL_4) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_4;
                } else if (settingValue == VehicleServiceConstants.AmbientLightingLevelId.LEVEL_5) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_5;
                } else if (settingValue == VehicleServiceConstants.AmbientLightingLevelId.LEVEL_6) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_6;
                } else if (settingValue == VehicleServiceConstants.AmbientLightingLevelId.LEVEL_7) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_7;
                } else if (settingValue == VehicleServiceConstants.AmbientLightingLevelId.LEVEL_8) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_8;
                } else if (settingValue == VehicleServiceConstants.AmbientLightingLevelId.LEVEL_9) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_9;
                } else if (settingValue == VehicleServiceConstants.AmbientLightingLevelId
                    .LEVEL_10) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_10;
                } else if (settingValue == VehicleServiceConstants.AmbientLightingLevelId
                    .LEVEL_11) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_11;
                } else if (settingValue == VehicleServiceConstants.AmbientLightingLevelId
                    .LEVEL_12) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_12;
                } else if (settingValue == VehicleServiceConstants.AmbientLightingLevelId
                    .LEVEL_13) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_13;
                } else if (settingValue == VehicleServiceConstants.AmbientLightingLevelId
                    .LEVEL_14) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_14;
                } else if (settingValue == VehicleServiceConstants.AmbientLightingLevelId
                    .LEVEL_15) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_15;
                } else if (settingValue == VehicleServiceConstants.AmbientLightingLevelId
                    .LEVEL_16) {

                    value = CpuComServiceConstants.AmbientLightingLevel.LEVEL_16;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "LIGHT_INTERIOR_AMBIENT_LIGHTING, VALUE :" + settingValue);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.PROXIMITY_WU:

                if (settingValue == VehicleServiceConstants.ProximityWakeUpEnableId.FALSE) {

                    value = CpuComServiceConstants.ProximityWakeUpEnable.FALSE;
                } else if (settingValue == VehicleServiceConstants.ProximityWakeUpEnableId.TRUE) {

                    value = CpuComServiceConstants.ProximityWakeUpEnable.TRUE;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "PROXIMITY_WU, VALUE :" + settingValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_SIGNATURE_LIGHTING:

                if (settingValue == VehicleServiceConstants.SignatureLighting.OFF) {

                    value = CpuComServiceConstants.SignatureLighting.NOT_ENABLE;
                } else if (settingValue == VehicleServiceConstants.SignatureLighting.ON) {

                    value = CpuComServiceConstants.SignatureLighting.ENABLE;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "LIGHT_SIGNATURE_LIGHTING, VALUE :" + settingValue);
                }
                break;

            default:
                value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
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
        byte value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
        switch (settingId) {

            case VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE:
                if (!isPNetArchitecture()) {
                    setPropertyValueMap(settingId, settingValue);
                }
                if (settingValue == VehicleServiceConstants.DistanceUnitId.KM) {

                    value = CpuComServiceConstants.DistanceUnit.KM;
                } else if (settingValue == VehicleServiceConstants.DistanceUnitId.MILES) {

                    value = CpuComServiceConstants.DistanceUnit.MILES;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "UNITS_DISTANCE, VALUE :" + settingValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_SPEED:
                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.SpeedId.KPH) {
                        value = CpuComServiceConstants.SpeedUnitPNetId.KPH;
                    } else if (settingValue == VehicleServiceConstants.SpeedId.MPH) {
                        value = CpuComServiceConstants.SpeedUnitPNetId.MPH;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "UNITS_SPEED PNET, VALUE :" + settingValue);
                    }
                } else {
                    int vehicleModel = getVehicleModel();
                    if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.BEV
                        || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.DUCATO
                        || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.TIPO
                        || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.PROMASTER) {

                        TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                            "SPEEDUNIT - Util settingValue: " + settingValue);

                        if (settingValue == VehicleServiceConstants.SpeedUnit500BevId.KPH) {

                            value = CpuComServiceConstants.SpeedUnit500BevId.KPH;
                        } else if (settingValue == VehicleServiceConstants.SpeedUnit500BevId.MPH) {

                            value = CpuComServiceConstants.SpeedUnit500BevId.MPH;
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "UNITS_SPEED BEV, VALUE :" + settingValue);
                        }
                    } else if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                            || isDT25()) {
                        if (settingValue == VehicleServiceConstants.SpeedUnitWlId.KPH) {
                            value = CpuComServiceConstants.SpeedUnitWlId.KPH;
                        } else if (settingValue == VehicleServiceConstants.SpeedUnitWlId.MPH) {
                            value = CpuComServiceConstants.SpeedUnitWlId.MPH;
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "UNITS_SPEED G_CHEROKEE, VALUE :" + settingValue);
                        }
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "UNITS_SPEED vehicleModel: " + vehicleModel);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE:

                if (settingValue == VehicleServiceConstants.TemperatureUnitId.CELSIUS) {

                    value = CpuComServiceConstants.TemperatureUnit.CELSIUS;
                } else if (settingValue == VehicleServiceConstants.TemperatureUnitId.FAHRENHEIT) {

                    value = CpuComServiceConstants.TemperatureUnit.FAHRENHEIT;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "UNITS_TEMPERATURE, VALUE :" + settingValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE:
                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.PressureUnitId.PSI) {
                        value = CpuComServiceConstants.PressureUnit.PSI;
                    } else if (settingValue == VehicleServiceConstants.PressureUnitId.KPA) {
                        value = CpuComServiceConstants.PressureUnit.KPA;
                    } else if (settingValue == VehicleServiceConstants.PressureUnitId.BAR) {
                        value = CpuComServiceConstants.PressureUnit.BAR;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "UNITS_PRESSURE, VALUE :" + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.TyrePressureUnitId.KPA) {

                        value = CpuComServiceConstants.TyrePressureUnit.KPA;
                    } else if (settingValue == VehicleServiceConstants.TyrePressureUnitId.BAR) {

                        value = CpuComServiceConstants.TyrePressureUnit.BAR;
                    } else if (settingValue == VehicleServiceConstants.TyrePressureUnitId.PSI) {

                        value = CpuComServiceConstants.TyrePressureUnit.PSI;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "UNITS_PRESSURE, VALUE :" + settingValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.HP_UNITS:
                TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                    "HP_UNITS, settingValue  :" + settingValue
                        + " settingID : " + settingId + " pNetArchitecture : " + isPNetArchitecture());
                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.PnetPowerUnit.KW) {
                        value = CpuComServiceConstants.PowerUnit.HP_US;
                    } else if (settingValue == VehicleServiceConstants.PnetPowerUnit.HP_UK) {
                        value = CpuComServiceConstants.PowerUnit.HP_UK;
                    } else if (settingValue == VehicleServiceConstants.PnetPowerUnit.HP_US) {
                        value = CpuComServiceConstants.PowerUnit.KW;
                    } else {
                        TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                            "HP_UNITS, VALUE :" + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.PowerUnit.HP) {
                        value = CpuComServiceConstants.PowerCpuComUnit.HP;
                    } else if (settingValue == VehicleServiceConstants.PowerUnit.KW) {
                        value = CpuComServiceConstants.PowerCpuComUnit.KW;
                    } else if (settingValue == VehicleServiceConstants.PowerUnit.PS) {
                        value = CpuComServiceConstants.PowerCpuComUnit.PS;
                    } else {
                        TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                            "HP_UNITS, VALUE  settingId :" + settingId
                                + " settingValue : " + settingValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION:

                int countryCode = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE);
                if (getVehicleModel() == VehicleModel.COMPASS || getVehicleModel() == VehicleModel.TIPO) {
                    if (isCountryCodeAvaliable(countryCode)) {
                        if (settingValue == VehicleServiceConstants.ConsumptionUnitId.KM_PER_LITRE) {
                            value = CpuComServiceConstants.ConsumptionUnit.LITRES_PER_100KM;
                        } else if (settingValue == VehicleServiceConstants.ConsumptionUnitId
                            .LITRES_PER_100KM) {
                            value = CpuComServiceConstants.ConsumptionUnit.KM_PER_LITRE;
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "VALUE :" + settingValue);
                        }
                    } else {
                        if (settingValue == VehicleServiceConstants.ConsumptionUnitId.KM_PER_LITRE) {
                            value = CpuComServiceConstants.ConsumptionUnit.MILES_PER_GALLON_US;
                        } else if (settingValue == VehicleServiceConstants.ConsumptionUnitId
                            .LITRES_PER_100KM) {
                            value = CpuComServiceConstants.ConsumptionUnit.MILES_PER_GALLON_UK;
                        } else if (settingValue == VehicleServiceConstants.ConsumptionUnitId
                            .MILES_PER_GALLON) {

                            value = CpuComServiceConstants.ConsumptionUnit.LITRES_PER_100KM;
                        } else if (settingValue == VehicleServiceConstants.ConsumptionUnitId
                            .MILES_PER_GALLON_US) {

                            value = CpuComServiceConstants.ConsumptionUnit.KM_PER_LITRE;
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "VALUE :" + settingValue);
                        }
                    }


                } else if (getVehicleModel() == VehicleModel.G_CHEROKEE || isPNetArchitecture()
                    || getVehicleModel() == VehicleModel.PROMASTER
                    || isDT25()) {
                    if (settingValue == VehicleServiceConstants.ConsumptionUnitId.KM_PER_LITRE) {
                        value = CpuComServiceConstants.ConsumptionUnit.MILES_PER_GALLON_US;
                    } else if (settingValue == VehicleServiceConstants.ConsumptionUnitId
                        .LITRES_PER_100KM) {
                        value = CpuComServiceConstants.ConsumptionUnit.MILES_PER_GALLON_UK;
                    } else if (settingValue == VehicleServiceConstants.ConsumptionUnitId
                        .MILES_PER_GALLON) {

                        value = CpuComServiceConstants.ConsumptionUnit.LITRES_PER_100KM;
                    } else if (settingValue == VehicleServiceConstants.ConsumptionUnitId
                        .MILES_PER_GALLON_US) {

                        value = CpuComServiceConstants.ConsumptionUnit.KM_PER_LITRE;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "VALUE :" + settingValue);
                    }

                } else if (getVehicleModel() == VehicleModel.DUCATO) {
                    if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE)
                        == VsmServiceInterfaceConstants.ZERO_INDEX) {
                        if (settingValue == VehicleServiceConstants.ConsumptionUnitId.KM_PER_LITRE) {
                            value = CpuComServiceConstants.ConsumptionUnit.LITRES_PER_100KM;
                        } else if (settingValue == VehicleServiceConstants.ConsumptionUnitId
                            .LITRES_PER_100KM) {
                            value = CpuComServiceConstants.ConsumptionUnit.KM_PER_LITRE;
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "VALUE :" + settingValue);
                        }
                    } else {
                        if (settingValue == VehicleServiceConstants.ConsumptionUnitId
                            .LITRES_PER_100KM) {
                            value = CpuComServiceConstants.ConsumptionUnit.MILES_PER_GALLON_UK;
                        } else if (settingValue == VehicleServiceConstants.ConsumptionUnitId
                            .KM_PER_LITRE) {
                            value = CpuComServiceConstants.ConsumptionUnit.MILES_PER_GALLON_US;
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "VALUE :" + settingValue);
                        }
                    }
                } else {
                    if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE)
                        == VsmServiceInterfaceConstants.ZERO_INDEX) {
                        if (settingValue == VehicleServiceConstants.ConsumptionUnitId.KM_PER_LITRE) {

                            value = CpuComServiceConstants.ConsumptionUnit.LITRES_PER_100KM;
                        } else if (settingValue == VehicleServiceConstants.ConsumptionUnitId
                            .LITRES_PER_100KM) {
                            value = CpuComServiceConstants.ConsumptionUnit.KM_PER_LITRE;
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "VALUE :" + settingValue);
                        }
                    } else {
                        if (checkCountryCode(countryCode)) {
                            value = CpuComServiceConstants.ConsumptionUnit.MILES_PER_GALLON_US;
                        } else {
                            value = CpuComServiceConstants.ConsumptionUnit.MILES_PER_GALLON_UK;
                        }
                    }
                }

                if (value == VsmServiceInterfaceConstants.Kind.SETTINGS_SNA) {
                    if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE)
                        == VsmServiceInterfaceConstants.ZERO_INDEX) {
                        value = CpuComServiceConstants.ConsumptionUnit.KM_PER_LITRE;
                    } else {
                        if (checkCountryCode(countryCode)) {
                            value = CpuComServiceConstants.ConsumptionUnit.MILES_PER_GALLON_US;
                        } else {
                            value = CpuComServiceConstants.ConsumptionUnit.MILES_PER_GALLON_UK;
                        }
                    }
                }

                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION:

                if (settingValue == VehicleServiceConstants.UnitsEvConsumption.FUEL_KM_PER_KWH) {

                    value = CpuComServiceConstants.UnitsEvConsumption.FUEL_KM_PER_KWH;
                } else if (settingValue == VehicleServiceConstants.UnitsEvConsumption
                    .FUEL_KWH_PER_HUNDRED_KM) {

                    value = CpuComServiceConstants.UnitsEvConsumption.FUEL_KWH_PER_HUNDRED_KM;
                } else if (settingValue == VehicleServiceConstants.UnitsEvConsumption
                    .FUEL_MILES_PER_KWH) {

                    value = CpuComServiceConstants.UnitsEvConsumption.FUEL_MILES_PER_KWH;
                } else if (settingValue == VehicleServiceConstants.UnitsEvConsumption
                    .FUEL_KWH_PER_MILES) {

                    value = CpuComServiceConstants.UnitsEvConsumption.FUEL_KWH_PER_MILES;
                } else if (settingValue == VehicleServiceConstants.UnitsEvConsumption
                    .FUEL_MPGE) {

                    value = CpuComServiceConstants.UnitsEvConsumption.FUEL_MPGE;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "UNITS_EV_CONSUMPTION, VALUE :" + settingValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.TORQUE_UNIT:

                if (isDT25()) {
                    if (settingValue == VehicleServiceConstants.TorqueUnit.NM) {

                        value = CpuComServiceConstants.TorqueUnit.NM;
                    } else if (settingValue == VehicleServiceConstants.TorqueUnit.LB_FT) {

                        value = CpuComServiceConstants.TorqueUnit.LB_FT;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "TORQUE_UNIT, VALUE :" + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.TorqueUnit.NM) {

                        value = CpuComServiceConstants.TorqueUnit.LB_FT;
                    } else if (settingValue == VehicleServiceConstants.TorqueUnit.LB_FT) {

                        value = CpuComServiceConstants.TorqueUnit.NM;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "TORQUE_UNIT, VALUE :" + settingValue);
                    }
                }
                break;

            default:
                value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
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
        byte value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
        int vehicleModel = VsmServiceInterfaceConstants.VehicleModel.TORO;
        int modelYear = getModelYear();
        if (mPropertyValueMap.containsKey(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)) {
            vehicleModel = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
        }
        switch (settingId) {

            case VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR:
                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.RainSensorLevelId.ENABLE) {

                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                    } else if (settingValue == VehicleServiceConstants.RainSensorLevelId.NOT_ENABLE) {

                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "MIRROR_RAIN_SENSOR, VALUE :" + settingValue);
                    }
                } else {
                    if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.B_UV
                        || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.FASTBACK) {
                        if (settingValue == VehicleServiceConstants.RainSensorSensibilityId.MANUAL) {

                            value = CpuComServiceConstants.RainSensorSensibility.MANUAL;
                        } else if (settingValue == VehicleServiceConstants.RainSensorSensibilityId.AUTO_1) {

                            value = CpuComServiceConstants.RainSensorSensibility.AUTO_1;
                        } else if (settingValue == VehicleServiceConstants.RainSensorSensibilityId.AUTO_2) {

                            value = CpuComServiceConstants.RainSensorSensibility.AUTO_2;
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "B_UV and FASTBACK MIRROR_RAIN_SENSOR, VALUE :" + settingValue);
                        }
                    } else {
                        if (settingValue == VehicleServiceConstants.RainSensorLevelId.ENABLE) {

                            value = CpuComServiceConstants.RainSensorLevel.ENABLE;
                        } else if (settingValue == VehicleServiceConstants.RainSensorLevelId.NOT_ENABLE) {

                            value = CpuComServiceConstants.RainSensorLevel.NOT_ENABLE;
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "MIRROR_RAIN_SENSOR, VALUE :" + settingValue);
                        }
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD:
                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.AutoFoldMirror.OFF) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                    } else if (settingValue == VehicleServiceConstants.AutoFoldMirror.ON) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET MIRROR_AUTO_FOLD VALUE :" + settingValue);
                    }
                } else if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.COMPASS
                    || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.D_UV
                    || (modelYear >= VsmServiceInterfaceConstants.ModelYear.TWENTYTWO
                    && vehicleModel == VsmServiceInterfaceConstants.VehicleModel.RENEGADE)) {
                    if (settingValue == VehicleServiceConstants.AutoFoldMirror.OFF) {
                        value = CpuComServiceConstants.AutoFoldMirrorJCompass.MANUAL;
                    } else if (settingValue == VehicleServiceConstants.AutoFoldMirror.ON) {
                        value = CpuComServiceConstants.AutoFoldMirrorJCompass.FULL_AUTOMATED;
                    } else {
                        value = CpuComServiceConstants.AutoFoldMirrorJCompass.NOT_USED;
                    }

                } else {
                    if (settingValue == VehicleServiceConstants.AutoFoldMirror.OFF) {
                        value = CpuComServiceConstants.AutoFoldMirror.OFF;
                    } else if (settingValue == VehicleServiceConstants.AutoFoldMirror.ON) {
                        value = CpuComServiceConstants.AutoFoldMirror.ON;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "MIRROR_AUTO_FOLD, VALUE :" + settingValue);
                    }
                }


                break;

            case VsmServiceInterfaceConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE:
                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.AutoFoldMirror.OFF) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                    } else if (settingValue == VehicleServiceConstants.AutoFoldMirror.ON) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE VALUE :" + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.AutoFoldMirror.OFF) {

                        value = CpuComServiceConstants.AutoFoldMirror.OFF;
                    } else if (settingValue == VehicleServiceConstants.AutoFoldMirror.ON) {

                        value = CpuComServiceConstants.AutoFoldMirror.ON;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE VALUE :" + settingValue);
                    }
                }
                break;

            default:
                value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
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
        byte value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
        switch (settingId) {
            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK:
                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.SoundHornLockId.OFF) {

                        value = CpuComServiceConstants.SoundHornLock.OFF;
                    } else if (settingValue == VehicleServiceConstants.SoundHornLockId.FIRST_PRESS) {

                        value = CpuComServiceConstants.SoundHornLock.FIRST_PRESS;
                    } else if (settingValue == VehicleServiceConstants.SoundHornLockId.SECOND_PRESS) {

                        value = CpuComServiceConstants.SoundHornLock.SECOND_PRESS;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "DOORS_SOUND_HORN_WITH_LOCK VALUE :" + settingValue);
                    }
                } else {

                    if (settingValue == VehicleServiceConstants.SoundHornLockId.OFF) {

                        value = CpuComServiceConstants.SoundHornLock.OFF;
                    } else if (settingValue == VehicleServiceConstants.SoundHornLockId.FIRST_PRESS) {

                        value = CpuComServiceConstants.SoundHornLock.FIRST_PRESS;
                    } else if (settingValue == VehicleServiceConstants.SoundHornLockId.SECOND_PRESS) {

                        value = CpuComServiceConstants.SoundHornLock.SECOND_PRESS;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "DOORS_SOUND_HORN_WITH_LOCK VALUE :" + settingValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT:

                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.AutoUnlockDoorExitId.NOT_ENABLE) {

                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                    } else if (settingValue == VehicleServiceConstants.AutoUnlockDoorExitId.ENABLE) {

                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET DOORS_AUTO_DOOR_LOCKS VALUE :" + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.AutoUnlockDoorExitId.ENABLE) {

                        value = CpuComServiceConstants.AutoUnlockDoorExit.ENABLE;
                    } else if (settingValue == VehicleServiceConstants.AutoUnlockDoorExitId
                        .NOT_ENABLE) {

                        value = CpuComServiceConstants.AutoUnlockDoorExit.NOT_ENABLE;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "DOORS_AUTO_UNLOCK_ON_EXIT VALUE :" + settingValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS:

                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.SpeedLockDoorEnableId.NOT_ENABLE) {

                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                    } else if (settingValue == VehicleServiceConstants.SpeedLockDoorEnableId.ENABLE) {

                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET DOORS_AUTO_DOOR_LOCKS VALUE :" + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.SpeedLockDoorEnableId.ENABLE) {

                        value = CpuComServiceConstants.SpeedLockDoorEnable.ENABLE;
                    } else if (settingValue == VehicleServiceConstants.SpeedLockDoorEnableId
                        .NOT_ENABLE) {

                        value = CpuComServiceConstants.SpeedLockDoorEnable.NOT_ENABLE;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "DOORS_AUTO_DOOR_LOCKS VALUE :" + settingValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK:

                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.FlashLightWLockId.OFF) {

                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                    } else if (settingValue == VehicleServiceConstants.FlashLightWLockId.ON) {

                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET LIGHT_FLASH_LIGHTS_WITH_LOCK VALUE :" + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.FlashLightWLockId.OFF) {

                        value = CpuComServiceConstants.FlashLightWLock.OFF;
                    } else if (settingValue == VehicleServiceConstants.FlashLightWLockId.ON) {

                        value = CpuComServiceConstants.FlashLightWLock.ON;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "LIGHT_FLASH_LIGHTS_WITH_LOCK VALUE :" + settingValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START:

                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.SoundHornRemoteStartIdPNet.OFF) {

                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                    } else if (settingValue == VehicleServiceConstants.SoundHornRemoteStartIdPNet.ON) {

                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET DOORS_SOUND_HORN_WITH_REMOTE_START VALUE :" + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.SoundHornRemoteStartId.OFF) {

                        value = CpuComServiceConstants.SoundHornRemoteStart.OFF;
                    } else if (settingValue == VehicleServiceConstants.SoundHornRemoteStartId.ON) {

                        value = CpuComServiceConstants.SoundHornRemoteStart.ON;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "DOORS_SOUND_HORN_WITH_REMOTE_START VALUE :" + settingValue);
                    }
                }
                break;

            case Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK:

                if (settingValue == VehicleServiceConstants.SoundHornLockUnlockId.OFF) {

                    value = CpuComServiceConstants.SoundHornLockUnlock.OFF;
                } else if (settingValue == VehicleServiceConstants.SoundHornLockUnlockId.ON) {

                    value = CpuComServiceConstants.SoundHornLockUnlock.ON;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "DOORS_SOUND_HORN_WITH_LOCK_UNLOCK VALUE :" + settingValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY:

                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.PassiveEntryIdPNet.OFF) {

                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                    } else if (settingValue == VehicleServiceConstants.PassiveEntryIdPNet.ON) {

                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET DOORS_PASSIVE_ENTRY VALUE :" + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.PassiveEntryId.OFF) {

                        value = CpuComServiceConstants.PassiveEntry.OFF;
                    } else if (settingValue == VehicleServiceConstants.PassiveEntryId.ON) {

                        value = CpuComServiceConstants.PassiveEntry.ON;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "DOORS_PASSIVE_ENTRY VALUE :" + settingValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION:

                if (settingValue == VehicleServiceConstants.PassiveEntrySelection.OFF) {

                    value = CpuComServiceConstants.PassiveEntrySelection.OFF;
                } else if (settingValue == VehicleServiceConstants.PassiveEntrySelection.APPROACH_DOOR) {

                    value = CpuComServiceConstants.PassiveEntrySelection.APPROACH_DOOR;
                } else if (settingValue == VehicleServiceConstants.PassiveEntrySelection.ALL_DOORS) {

                    value = CpuComServiceConstants.PassiveEntrySelection.ALL_DOORS;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "DOORS_PASSIVE_ENTRY SELECTION VALUE :" + settingValue);
                }

                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_UNLOCK:

                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.PassiveEntryIdPNet.OFF) {

                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                    } else if (settingValue == VehicleServiceConstants.PassiveEntryIdPNet.ON) {

                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET DOORS_PASSIVE_ENTRY VALUE :" + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.PassiveEntryUnlockId.DRIVER) {

                        value = CpuComServiceConstants.PassiveEntryUnlock.DRIVER;
                    } else if (settingValue == VehicleServiceConstants.PassiveEntryUnlockId.ALL) {

                        value = CpuComServiceConstants.PassiveEntryUnlock.ALL;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "DOORS_PASSIVE_ENTRY UNLOCK VALUE :" + settingValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK:

                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.RemoteDoorUnlockId.ALL) {

                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                    } else if (settingValue == VehicleServiceConstants.RemoteDoorUnlockId.DRIVER) {

                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET DOORS_REMOTE_DOOR_UNLOCK VALUE :" + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.RemoteDoorUnlockId.ALL) {

                        value = CpuComServiceConstants.RemoteDoorUnlock.ALL;
                    } else if (settingValue == VehicleServiceConstants.RemoteDoorUnlockId.DRIVER) {

                        value = CpuComServiceConstants.RemoteDoorUnlock.DRIVER;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "DOORS_REMOTE_DOOR_UNLOCK VALUE :" + settingValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE:
                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.HandsFreeLiftGate.OFF) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                    } else if (settingValue == VehicleServiceConstants.HandsFreeLiftGate.ON) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "DOORS_HANDS_FREE_POWER_LIFT_GATE VALUE :" + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.HandsFreeLiftGate.OFF) {
                        value = CpuComServiceConstants.HandsFreeLiftGate.OFF;
                    } else if (settingValue == VehicleServiceConstants.HandsFreeLiftGate.ON) {
                        value = CpuComServiceConstants.HandsFreeLiftGate.ON;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "DOORS_HANDS_FREE_POWER_LIFT_GATE VALUE :" + settingValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT:
                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.PowerLiftGateAlert.OFF) {

                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                    } else if (settingValue == VehicleServiceConstants.PowerLiftGateAlert.ON) {

                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "DOORS_POWER_LIFT_GATE_ALERT VALUE :" + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.PowerLiftGateAlert.OFF) {
                        value = CpuComServiceConstants.PowerLiftGateAlert.OFF;
                    } else if (settingValue == VehicleServiceConstants.PowerLiftGateAlert.ON) {
                        value = CpuComServiceConstants.PowerLiftGateAlert.ON;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "DOORS_POWER_LIFT_GATE_ALERT VALUE :" + settingValue);
                    }
                }

                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_SLIDING_DOOR:

                if (settingValue == VehicleServiceConstants.HandsFreePowerSlidingDoor.OFF) {

                    value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                } else if (settingValue == VehicleServiceConstants.HandsFreePowerSlidingDoor.ON) {

                    value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "DOORS_HANDS_FREE_POWER_SLIDING VALUE :" + settingValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_SLIDING_DOOR_ALERT:

                if (settingValue == VehicleServiceConstants.SlidingDoorAlert.OFF) {

                    value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                } else if (settingValue == VehicleServiceConstants.SlidingDoorAlert.ON) {

                    value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "DOORS_SLIDING_DOOR_ALERT VALUE :" + settingValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.E_CHARGE_SOC_RANGE:

                if (settingValue == VehicleServiceConstants.TargetBatteryLevel.FORTY) {

                    value = CpuComServiceConstants.TargetBatteryLevel.FORTY;
                } else if (settingValue == VehicleServiceConstants.TargetBatteryLevel.SIXTY) {

                    value = CpuComServiceConstants.TargetBatteryLevel.SIXTY;
                } else if (settingValue == VehicleServiceConstants.TargetBatteryLevel.EIGHTY) {

                    value = CpuComServiceConstants.TargetBatteryLevel.EIGHTY;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "E_CHARGE_SOC_RANGE VALUE :" + settingValue);
                }
                break;

            default:
                value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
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
        byte value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
        switch (settingId) {

            case VsmServiceInterfaceConstants.Kind.SAFETY_SIDE_DISTANCE_WARNING:
                if (settingValue == VehicleServiceConstants.SdwId.OFF) {

                    value = CpuComServiceConstants.Sdw.OFF;
                } else if (settingValue == VehicleServiceConstants.SdwId.SOUND) {

                    value = CpuComServiceConstants.Sdw.SOUND;
                } else if (settingValue == VehicleServiceConstants.SdwId.SOUND_DSPLAY) {

                    value = CpuComServiceConstants.Sdw.SOUND_DSPLAY;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SAFETY_SIDE_DISTANCE_WARNING VALUE :" + settingValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT:

                if (settingValue == VehicleServiceConstants.LaneManagement.VIB_ONLY) {

                    value = CpuComServiceConstants.LaneManagement.VIB_ONLY;
                } else if (settingValue == VehicleServiceConstants.LaneManagement.STEER_ASST_ONLY) {

                    value = CpuComServiceConstants.LaneManagement.STEER_ASST_ONLY;
                } else if (settingValue == VehicleServiceConstants.LaneManagement.VIB_STEER_ASST) {

                    value = CpuComServiceConstants.LaneManagement.VIB_STEER_ASST;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT VALUE :"
                            + settingValue);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH:

                if (settingValue == VehicleServiceConstants.LaneManagementStrength.LOW) {

                    value = CpuComServiceConstants.LaneManagementStrength.LOW;
                } else if (settingValue == VehicleServiceConstants.LaneManagementStrength.MEDIUM) {

                    value = CpuComServiceConstants.LaneManagementStrength.MEDIUM;
                } else if (settingValue == VehicleServiceConstants.LaneManagementStrength.HIGH) {

                    value = CpuComServiceConstants.LaneManagementStrength.HIGH;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH VALUE :"
                            + settingValue);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH:

                if (settingValue == VehicleServiceConstants.LaneManagementStrength.LOW) {

                    value = CpuComServiceConstants.LaneManagementStrength.LOW;
                } else if (settingValue == VehicleServiceConstants.LaneManagementStrength.MEDIUM) {

                    value = CpuComServiceConstants.LaneManagementStrength.MEDIUM;
                } else if (settingValue == VehicleServiceConstants.LaneManagementStrength.HIGH) {

                    value = CpuComServiceConstants.LaneManagementStrength.HIGH;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH VALUE :"
                            + settingValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY:

                if (settingValue == VehicleServiceConstants.LdwSensibilityId.EARLY) {

                    value = CpuComServiceConstants.LdwSensibility.EARLY;

                } else if (settingValue == VehicleServiceConstants.LdwSensibilityId.MEDIUM) {

                    value = CpuComServiceConstants.LdwSensibility.MEDIUM;

                } else if (settingValue == VehicleServiceConstants.LdwSensibilityId.LATE) {

                    value = CpuComServiceConstants.LdwSensibility.LATE;

                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY VALUE :" + settingValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.NIGHT_VISION:

                if (settingValue == VehicleServiceConstants.NightVision.OFF) {

                    value = CpuComServiceConstants.NightVision.OFF;
                } else if (settingValue == VehicleServiceConstants.NightVision.ON) {

                    value = CpuComServiceConstants.NightVision.ON;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "NIGHT_VISION VALUE :" + settingValue);
                }
                break;


            case VsmServiceInterfaceConstants.Kind.SDW_SETTING:
                if (settingValue == VehicleServiceConstants.SdwId.OFF) {
                    value = CpuComServiceConstants.Sdw.OFF;
                } else if (settingValue == VehicleServiceConstants.SdwId.SOUND) {
                    if (getVehicleModel() == VehicleModel.COMPASS) {
                        value = CpuComServiceConstants.Sdw.SOUND;
                    } else {
                        value = CpuComServiceConstants.Sdw.SOUND_DSPLAY;
                    }
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SDW_SETTING VALUE :" + settingValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT:

                if (settingValue == VehicleServiceConstants.BsdEnableId.NOT_ENABLE) {

                    value = CpuComServiceConstants.BsdEnable.NOT_ENABLE;
                } else if (settingValue == VehicleServiceConstants.BsdEnableId.ENABLE_LED) {

                    value = CpuComServiceConstants.BsdEnable.ENABLE_LED;
                } else if (settingValue == VehicleServiceConstants.BsdEnableId.ENABLE_LED_CHIME) {

                    value = CpuComServiceConstants.BsdEnable.ENABLE_LED_CHIME;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SAFETY_BLIND_SPOT_ALERT VALUE :" + settingValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_MODE:

                if (settingValue == VehicleServiceConstants.ActiveParkSenseMode.FULL_AUTO) {

                    value = CpuComServiceConstants.ActiveParkSenseMode.FULL_AUTO;
                } else if (settingValue == VehicleServiceConstants.ActiveParkSenseMode.STEERING_ONLY) {

                    value = CpuComServiceConstants.ActiveParkSenseMode.STEERING_ONLY;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "ACTIVE_PARKSENSE_MODE  :" + settingValue);
                }
                break;

            case Kind.ACTIVE_PARK_PROX_CHIME:

                if (settingValue == VehicleServiceConstants.ActiveParkModeChimeId.OFF) {

                    value = CpuComServiceConstants.ActiveParkModeChimeId.OFF;
                } else if (settingValue == VehicleServiceConstants.ActiveParkModeChimeId.ON) {

                    value = CpuComServiceConstants.ActiveParkModeChimeId.ON;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "ACTIVE_PARK_PROX_CHIME VALUE :" + settingValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING:
                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.LdwSensibilityId.EARLY) {
                        value = CpuComServiceConstants.LdwSensibilityPNet.EARLY;
                    } else if (settingValue == VehicleServiceConstants.LdwSensibilityId.MEDIUM) {
                        value = CpuComServiceConstants.LdwSensibilityPNet.MEDIUM;
                    } else if (settingValue == VehicleServiceConstants.LdwSensibilityId.LATE) {
                        value = CpuComServiceConstants.LdwSensibilityPNet.LATE;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET SAFETY_LANE_SENSE_WARNING VALUE :" + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.LdwSensibilityId.EARLY) {
                        value = CpuComServiceConstants.LdwSensibility.EARLY;
                    } else if (settingValue == VehicleServiceConstants.LdwSensibilityId.MEDIUM) {
                        value = CpuComServiceConstants.LdwSensibility.MEDIUM;
                    } else if (settingValue == VehicleServiceConstants.LdwSensibilityId.LATE) {
                        value = CpuComServiceConstants.LdwSensibility.LATE;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "SAFETY_LANE_SENSE_WARNING VALUE :" + settingValue);
                    }
                }
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH:
                if (settingValue == VehicleServiceConstants.LdwIntensityId.LOW) {
                    value = CpuComServiceConstants.LdwIntensity.LOW;
                } else if (settingValue == VehicleServiceConstants.LdwIntensityId.MEDIUM) {
                    value = CpuComServiceConstants.LdwIntensity.MEDIUM;
                } else if (settingValue == VehicleServiceConstants.LdwIntensityId.HIGH) {
                    value = CpuComServiceConstants.LdwIntensity.HIGH;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SAFETY_LANE_SENSE_STRENGTH VALUE :" + settingValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_CHIME_VOLUME:

                if (settingValue == VehicleServiceConstants.SdwChimeVolumeId.LOW) {

                    value = CpuComServiceConstants.SdwChimeVolume.LOW;
                } else if (settingValue == VehicleServiceConstants.SdwChimeVolumeId.MEDIUM) {

                    value = CpuComServiceConstants.SdwChimeVolume.MEDIUM;
                } else if (settingValue == VehicleServiceConstants.SdwChimeVolumeId.HIGH) {

                    value = CpuComServiceConstants.SdwChimeVolume.HIGH;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SAFETY_CHIME_VOLUME VALUE :" + settingValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.SDW_CHIME_VOLUME:

                if (settingValue == VehicleServiceConstants.SdwChimeVolumeId.LOW) {

                    value = CpuComServiceConstants.SdwChimeVolume.LOW;
                } else if (settingValue == VehicleServiceConstants.SdwChimeVolumeId.MEDIUM) {

                    value = CpuComServiceConstants.SdwChimeVolume.MEDIUM;
                } else if (settingValue == VehicleServiceConstants.SdwChimeVolumeId.HIGH) {

                    value = CpuComServiceConstants.SdwChimeVolume.HIGH;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SDW_CHIME_VOLUME VALUE :" + settingValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST:

                if (settingValue == VehicleServiceConstants.TrafficSignAssistId.OFF) {
                    value = CpuComServiceConstants.TrafficSignAssist.OFF;
                } else if (settingValue == VehicleServiceConstants.TrafficSignAssistId.ON) {
                    value = CpuComServiceConstants.TrafficSignAssist.ON;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SAFETY_TRAFFIC_SIGN_ASSIST VALUE :" + settingValue);
                }
                break;

            case Kind.SAFETY_TRAFFIC_SIGN_INFORMATION:

                if (settingValue == VehicleServiceConstants.TrafficSignAssistId.OFF) {
                    value = CpuComServiceConstants.TrafficSignAssist.OFF;
                } else if (settingValue == VehicleServiceConstants.TrafficSignAssistId.ON) {
                    value = CpuComServiceConstants.TrafficSignAssist.ON;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SAFETY_TRAFFIC_SIGN_INFORMATION VALUE :" + settingValue);
                }
                break;

            case Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING:

                if (settingValue == VehicleServiceConstants.TrafficSignWarn.OFF) {
                    value = CpuComServiceConstants.TrafficSignWarn.OFF;
                } else if (settingValue == VehicleServiceConstants.TrafficSignWarn.VISUAL) {
                    value = CpuComServiceConstants.TrafficSignWarn.VISUAL;
                } else if (settingValue == VehicleServiceConstants.TrafficSignWarn.VISUAL_CHIME) {
                    value = CpuComServiceConstants.TrafficSignWarn.VISUAL_CHIME;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SAFETY_TRAFFIC_SIGN_ASSIST_WARNING VALUE :" + settingValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING:
                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.ForwardCollisionWarningId.OFF) {
                        value = CpuComServiceConstants.ForwardCollisionWarningPNet.OFF;
                    } else if (settingValue == VehicleServiceConstants.ForwardCollisionWarningId.AUDIO_OR_BREAK) {
                        value = CpuComServiceConstants.ForwardCollisionWarningPNet.AUDIO;
                    } else if (settingValue == VehicleServiceConstants.ForwardCollisionWarningId.AUDIO_AND_BREAK) {
                        value = CpuComServiceConstants.ForwardCollisionWarningPNet.AUDIO_BRAKE;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET FORWARD_COLLISION_WARNING VALUE :" + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.ForwardCollisionWarningId.OFF) {
                        value = CpuComServiceConstants.ForwardCollisionWarning.OFF;
                    } else if (settingValue == VehicleServiceConstants.ForwardCollisionWarningId.AUDIO_OR_BREAK) {
                        if (getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.DUCATO
                            && mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_MARKET_AREA)
                            != VsmServiceInterfaceConstants.MarketAreaProxy.NAFTA) {
                            value = CpuComServiceConstants.ForwardCollisionWarning.AUDIO_BRAKE;
                        } else if (getVehicleModel() == VehicleModel.G_CHEROKEE
                            || getVehicleModel() == VehicleModel.COMPASS
                            || isDT25()
                            || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_MARKET_AREA)
                            == VsmServiceInterfaceConstants.MarketAreaProxy.NAFTA
                            || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_MARKET_AREA)
                            == VsmServiceInterfaceConstants.MarketAreaProxy.LATAM) {
                            value = CpuComServiceConstants.ForwardCollisionWarning.AUDIO;
                        } else {
                            value = CpuComServiceConstants.ForwardCollisionWarning.BRAKE;
                        }
                    } else if (settingValue == VehicleServiceConstants.ForwardCollisionWarningId.AUDIO_AND_BREAK) {
                        value = CpuComServiceConstants.ForwardCollisionWarning.AUDIO_BRAKE;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "FORWARD_COLLISION_WARNING VALUE :" + settingValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY:

                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.ForwardCollisionSensitivityId.NEAR) {
                        value = CpuComServiceConstants.ForwardCollisionSensitivity.NEAR;
                    } else if (settingValue == VehicleServiceConstants.ForwardCollisionSensitivityId.MED) {
                        value = CpuComServiceConstants.ForwardCollisionSensitivity.FAR;
                    } else if (settingValue == VehicleServiceConstants.ForwardCollisionSensitivityId
                        .FAR) {
                        value = CpuComServiceConstants.ForwardCollisionSensitivity.MED;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "FORWARD_COLLISION_SENSITIVITY VALUE :" + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.ForwardCollisionSensitivityId.NEAR) {
                        value = CpuComServiceConstants.ForwardCollisionSensitivity.NEAR;
                    } else if (settingValue == VehicleServiceConstants.ForwardCollisionSensitivityId
                        .MED) {
                        value = CpuComServiceConstants.ForwardCollisionSensitivity.MED;
                    } else if (settingValue == VehicleServiceConstants.ForwardCollisionSensitivityId
                        .FAR) {
                        value = CpuComServiceConstants.ForwardCollisionSensitivity.FAR;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "FORWARD_COLLISION_SENSITIVITY VALUE :" + settingValue);
                    }
                }
                break;
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME:

                if (settingValue == VehicleServiceConstants.PamAlertVolumeFrontId.LOW) {
                    value = CpuComServiceConstants.PamAlertVolumeFront.LOW;
                } else if (settingValue == VehicleServiceConstants.PamAlertVolumeFrontId
                    .MED) {
                    value = CpuComServiceConstants.PamAlertVolumeFront.MED;
                } else if (settingValue == VehicleServiceConstants.PamAlertVolumeFrontId
                    .HIGH) {
                    value = CpuComServiceConstants.PamAlertVolumeFront.HIGH;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "PAM_ALERT_FRONT_VOLUME VALUE :" + settingValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME:

                if (settingValue == VehicleServiceConstants.PamAlertVolumeRearId.LOW) {
                    value = CpuComServiceConstants.PamAlertVolumeRear.LOW;
                } else if (settingValue == VehicleServiceConstants.PamAlertVolumeRearId
                    .MED) {
                    value = CpuComServiceConstants.PamAlertVolumeRear.MED;
                } else if (settingValue == VehicleServiceConstants.PamAlertVolumeRearId
                    .HIGH) {
                    value = CpuComServiceConstants.PamAlertVolumeRear.HIGH;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "PAM_ALERT_REAR_VOLUME VALUE :" + settingValue);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.TIRE_FILL_ALERT:
                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.TireFillAssist.OFF) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                    } else if (settingValue == VehicleServiceConstants.TireFillAssist.ON) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET TIRE_FILL_ALERT VALUE :" + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.TireFillAssist.OFF) {
                        value = CpuComServiceConstants.TireFillAssist.OFF;
                    } else if (settingValue == VehicleServiceConstants.TireFillAssist.ON) {
                        value = CpuComServiceConstants.TireFillAssist.ON;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "TIRE_FILL_ALERT VALUE :" + settingValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT:
                if (settingValue == VehicleServiceConstants.RearSeatAlert.OFF) {
                    value = VehicleServiceConstants.CfgStatRqRearSeatAlert.CFG_DSBL;
                } else if (settingValue == VehicleServiceConstants.RearSeatAlert.ON) {
                    value = VehicleServiceConstants.CfgStatRqRearSeatAlert.CFG_ENBL;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "REAR_SEAT_ALERT VALUE :" + settingValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT_WL23:
                if (isWL23() || isDT25()) {
                    if (settingValue == VehicleServiceConstants.RearSeatAlert.OFF) {
                        value = CpuComServiceConstants.RearSeatAlert.OFF;
                    } else if (settingValue == VehicleServiceConstants.RearSeatAlert.ON) {
                        value = CpuComServiceConstants.RearSeatAlert.ON;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "PED_EM_BREAK_WARN_ACT VALUE :" + settingValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT:
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                    "PNET PED_EM_BREAK_WARN_ACT :" + settingValue);

                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.PedestrianEmgBreaking.OFF) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;

                    } else if (settingValue == VehicleServiceConstants.PedestrianEmgBreaking.ON) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET PED_EM_BREAK_WARN_ACT VALUE :" + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.PedestrianEmgBreaking.OFF) {
                        value = CpuComServiceConstants.PedestrianEmgBreaking.OFF;
                    } else if (settingValue == VehicleServiceConstants.PedestrianEmgBreaking.ON) {
                        value = CpuComServiceConstants.PedestrianEmgBreaking.ON;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PED_EM_BREAK_WARN_ACT VALUE :" + settingValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE:

                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.RkeLinkedMemory.OFF) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                    } else if (settingValue == VehicleServiceConstants.RkeLinkedMemory.ON) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET RKE_MEMORY_LINK_ENABLE VALUE :" + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.RkeLinkedMemory.OFF) {
                        value = CpuComServiceConstants.RkeLinkedMemory.OFF;
                    } else if (settingValue == VehicleServiceConstants.RkeLinkedMemory.ON) {
                        value = CpuComServiceConstants.RkeLinkedMemory.ON;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "RKE_MEMORY_LINK_ENABLE VALUE :" + settingValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.POWER_LEVEL:

                if (settingValue == VehicleServiceConstants.PowerLevel.LEVEL_ONE) {
                    value = CpuComServiceConstants.PowerLevel.LEVEL_ONE;
                } else if (settingValue == VehicleServiceConstants.PowerLevel
                    .LEVEL_TWO) {
                    value = CpuComServiceConstants.PowerLevel.LEVEL_TWO;
                } else if (settingValue == VehicleServiceConstants.PowerLevel
                    .LEVEL_THREE) {
                    value = CpuComServiceConstants.PowerLevel.LEVEL_THREE;
                } else if (settingValue == VehicleServiceConstants.PowerLevel
                    .LEVEL_FOUR) {
                    value = CpuComServiceConstants.PowerLevel.LEVEL_FOUR;
                } else if (settingValue == VehicleServiceConstants.PowerLevel
                    .LEVEL_FIVE) {
                    value = CpuComServiceConstants.PowerLevel.LEVEL_FIVE;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "POWER_LEVEL VALUE :" + settingValue);
                }
                break;

            case Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT:

                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.TrailerLengthforBlindSpotAlert.AUTO) {
                        value = CpuComServiceConstants.TrailerLengthforBlindSpotAlertPNet.AUTO;
                    } else if (settingValue == VehicleServiceConstants.TrailerLengthforBlindSpotAlert.MAX) {
                        value = CpuComServiceConstants.TrailerLengthforBlindSpotAlertPNet.MAX;
                    } else {
                        TraceLog.log(Log.INFO, "PNET TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT",
                                "Invalid Status " + settingValue);
                    }
                } else if (isDT25()) {
                    if (settingValue == VehicleServiceConstants.TrailerLengthforBlindSpotAlert.AUTO) {
                        value = CpuComServiceConstants.TrailerLengthforBlindSpotAlertDT25.AUTO;
                    } else if (settingValue == VehicleServiceConstants.TrailerLengthforBlindSpotAlert.MAX) {
                        value = CpuComServiceConstants.TrailerLengthforBlindSpotAlertDT25.MAX;
                    } else {
                        TraceLog.log(Log.INFO, "DT25 TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT",
                            "Invalid Status " + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.TrailerLengthforBlindSpotAlert.AUTO) {
                        value = CpuComServiceConstants.TrailerLengthforBlindSpotAlert.AUTO;
                    } else if (settingValue == VehicleServiceConstants.TrailerLengthforBlindSpotAlert.MAX) {
                        value = CpuComServiceConstants.TrailerLengthforBlindSpotAlert.MAX;
                    } else {
                        TraceLog.log(Log.INFO, "TRAILER_LENGTH", "Invalid Status " + settingValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT:

                if (settingValue == VehicleServiceConstants.DrowsyAlert.ON) {
                    value = CpuComServiceConstants.DrowsyAlert.ON;
                } else if (settingValue == VehicleServiceConstants.DrowsyAlert.OFF) {
                    value = CpuComServiceConstants.DrowsyAlert.OFF;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "DROWSY_DRIVER_ALERT VALUE :" + settingValue);
                }
                break;

            case Kind.STEER_FEEL:

                if (settingValue == VehicleServiceConstants.SteeringFeel.NORMAL) {
                    value = CpuComServiceConstants.SteeringFeel.NORMAL;
                } else if (settingValue == VehicleServiceConstants.SteeringFeel.SPORT) {
                    value = CpuComServiceConstants.SteeringFeel.SPORT;
                } else if (settingValue == VehicleServiceConstants.SteeringFeel.COMFORT) {
                    value = CpuComServiceConstants.SteeringFeel.COMFORT;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "STEER_FEEL VALUE :" + settingValue);
                }
                break;

            case Kind.SAFETY_PADDLE_SHIFTERS:

                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.PaddleShifter.OFF) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                    } else if (settingValue == VehicleServiceConstants.PaddleShifter.ON) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET SAFETY_PADDLE_SHIFTERS VALUE :" + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.PaddleShifter.ON) {
                        value = CpuComServiceConstants.PaddleShifter.ON;
                    } else if (settingValue == VehicleServiceConstants.PaddleShifter.OFF) {
                        value = CpuComServiceConstants.PaddleShifter.OFF;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "SAFETY_PADDLE_SHIFTERS VALUE :" + settingValue);
                    }
                }
                break;

            case Kind.SAFETY_POWER_SIDE_STEP:

                if (settingValue == VehicleServiceConstants.PowerSideStep.AUTO) {
                    value = CpuComServiceConstants.PowerSideStep.AUTO;
                } else if (settingValue == VehicleServiceConstants.PowerSideStep.STORE) {
                    value = CpuComServiceConstants.PowerSideStep.STORE;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SAFETY_POWER_SIDE_STEP VALUE :" + settingValue);
                }
                break;

            case Kind.SAFETY_HILL_START_ASSIST:

                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.HillStart.OFF) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                    } else if (settingValue == VehicleServiceConstants.HillStart.ON) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            " PNET SAFETY_HILL_START VALUE :" + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.HillStart.OFF) {
                        value = CpuComServiceConstants.HillStartAssist.OFF;
                    } else if (settingValue == VehicleServiceConstants.HillStart.ON) {
                        value = CpuComServiceConstants.HillStartAssist.ON;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            " SAFETY_HILL_START VALUE :" + settingValue);
                    }

                }
                break;

            case Kind.STEERING_WHEEL_VIBRATION:

                if (settingValue == VehicleServiceConstants.SteeringWheel.ON) {
                    value = CpuComServiceConstants.SteeringWheel.ON;
                } else if (settingValue == VehicleServiceConstants.SteeringWheel.OFF) {
                    value = CpuComServiceConstants.SteeringWheel.OFF;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "STEERING_WHEEL_VIBRATION VALUE :" + settingValue);
                }
                break;

            case Kind.SAFETY_NEW_SPEED_ZONE_INDICATION:
                if (settingValue == VehicleServiceConstants.NewSpeedIndication.OFF) {
                    value = CpuComServiceConstants.NewSpeedIndication.OFF;
                } else if (settingValue == VehicleServiceConstants.NewSpeedIndication.VISUAL) {
                    value = CpuComServiceConstants.NewSpeedIndication.VISUAL;
                } else if (settingValue == VehicleServiceConstants.NewSpeedIndication.VISUAL_CHIME) {
                    value = CpuComServiceConstants.NewSpeedIndication.VISUAL_CHIME;
                } else if (settingValue == VehicleServiceConstants.NewSpeedIndication.CHIME) {
                    value = CpuComServiceConstants.NewSpeedIndication.CHIME;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SAFETY_NEW_SPEED_ZONE_INDICATION VALUE :" + settingValue);
                }
                break;

            default:
                value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
                break;

        }
        exitLog();
        return value;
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
     * @brief Method to return model year.
     */
    public int getModelYear() {
        int modelYear = VsmServiceInterfaceConstants.ModelYear.TWENTYONE;
        if (getPropertyValueMap() != null && getPropertyValueMap()
            .containsKey(VsmServiceInterfaceConstants.Kind.PROXI_MODEL_YEAR)) {
            modelYear = getPropertyValueMap()
                .get(VsmServiceInterfaceConstants.Kind.PROXI_MODEL_YEAR);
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
        TraceLog.log(Log.INFO, "VehicleModel",
                "Util : isDT25 :: " + isDT25);
        return isDT25;
    }

    /**
     * @return int : vehicle market area
     * @brief Method to return vehicle market area.
     */
    public int getVehicleMarketArea() {
        int marketArea = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
        if (getPropertyValueMap() != null && getPropertyValueMap()
            .containsKey(VsmServiceInterfaceConstants.Kind.PROXI_MARKET_AREA)) {
            marketArea = getPropertyValueMap()
                .get(VsmServiceInterfaceConstants.Kind.PROXI_MARKET_AREA);
        }
        return marketArea;
    }

    /**
     * @brief Method to return true if Wl23.
     */
    public boolean isWL23() {
        boolean isWl23 = false;
        if (getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                && getModelYear() >= VsmServiceInterfaceConstants.ModelYear.TWENTYTHREE) {
            isWl23 = true;
        }
        return isWl23;
    }

    /**
     * @brief Method to return country code.
     */
    public int getCountry() {
        int countryCode = -1;
        if (getPropertyValueMap() != null && getPropertyValueMap()
            .containsKey(VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE)) {
            countryCode = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE);
        }
        return countryCode;
    }

    /**
     * @return int : present or absent
     * @brief Method to return odo unit changes availability.
     */
    public int getOdoUnitChanges() {
        int available = VsmServiceInterfaceConstants.CommonProxy.ABSENT;
        if (getPropertyValueMap() != null && getPropertyValueMap()
            .containsKey(VsmServiceInterfaceConstants.Kind.PROXI_ODO_UNITS_CHANGE)) {
            available = getPropertyValueMap()
                .get(VsmServiceInterfaceConstants.Kind.PROXI_ODO_UNITS_CHANGE);
        }
        return available;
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
        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
            "VSM getCanArchitecture " + canArchitecture);
        return canArchitecture;
    }

    /**
     * @param settingId    : setting id.
     * @param settingValue : property value.
     * @return byte : byte value as per setting id
     * @brief Method to get the cpucom service property constant for audio feature.
     */

    private byte getCpuComAudioConstantValue(int settingId, int settingValue) {

        entryLog();
        byte value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
        switch (settingId) {

            case VsmServiceInterfaceConstants.Kind.AUTO_ON_RADIO:
                if (settingValue == CpuComServiceConstants.AudioAutoOnRadio.RECALL) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .AUTO_ON_RADIO, VehicleServiceConstants.AudioAutoOnRadioId.RECALL);

                } else if (settingValue == CpuComServiceConstants.AudioAutoOnRadio.NOT_ACTIVE) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .AUTO_ON_RADIO, VehicleServiceConstants.AudioAutoOnRadioId.NOT_ACTIVE);

                } else if (settingValue == CpuComServiceConstants.AudioAutoOnRadio.ACTIVE) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .AUTO_ON_RADIO, VehicleServiceConstants.AudioAutoOnRadioId.ACTIVE);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "SETTINGS_SNA, VALUE :" + settingValue);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.RADIO_OFF_WITH_DOOR:
                if (settingValue == CpuComServiceConstants.RadioOffWithDoorId.OFF) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .RADIO_OFF_WITH_DOOR, VehicleServiceConstants
                        .RadioOffWithDoorId.OFF);

                } else if (settingValue == VehicleServiceConstants.RadioOffWithDoorId.ON) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .RADIO_OFF_WITH_DOOR, VehicleServiceConstants
                        .RadioOffWithDoorId.ON);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "RADIO_OFF_WITH_DOOR, VALUE :" + settingValue);
                }
                break;

            default:
                value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
                break;
        }
        exitLog();
        return value;
    }

    /**
     * @param settingValue : property value.
     * @return byte : byte value as per setting id
     * @brief Method to get the cpucom service property constant for Clock and date feature.
     */
    public byte getCpuComClockAndDateConstantValue(int settingValue) {

        entryLog();
        byte value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
        if (settingValue == VehicleServiceConstants.HourModeId.HOUR_12) {

            value = CpuComServiceConstants.HourMode.HOUR_12;
        } else if (settingValue == VehicleServiceConstants.HourModeId.HOUR_24) {

            value = CpuComServiceConstants.HourMode.HOUR_24;
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "SETTINGS_SNA, VALUE :" + settingValue);
        }
        exitLog();
        return value;
    }

    /**
     * @param settingId    : setting id.
     * @param settingValue : property value.
     * @return byte : byte value as per setting id
     * @brief Method to get the cpucom service property constant for Camera Features.
     */

    private byte getCpuComCameraConstantValue(int settingId, int settingValue) {

        entryLog();
        byte value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;

        switch (settingId) {

            case VsmServiceInterfaceConstants.Kind.CAMERA_DYNAMIC_GRID:
                if (settingValue == VehicleServiceConstants.DynamicGridId.ON) {
                    value = CpuComServiceConstants.DynamicGrid.ON;
                } else if (settingValue == VehicleServiceConstants.DynamicGridId.OFF) {
                    value = CpuComServiceConstants.DynamicGrid.OFF;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "CAMERA_DYNAMIC_GRID VALUE :" + settingValue);
                }
                break;

            default:
                value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
                break;
        }
        exitLog();
        return value;
    }

    /**
     * @param settingId    : setting id.
     * @param settingValue : property value.
     * @return byte : byte value as per setting id
     * @brief Method to get the cpucom service property constant for Auto Park Brake Features.
     */

    private byte getCpuComBrakeConstantValue(int settingId, int settingValue) {

        entryLog();
        byte value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;

        switch (settingId) {

            case VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE:
                if (isPNetArchitecture()) {
                    TraceLog.log(Log.WARN, "HDCC", "brakes settingValue " + settingValue);
                    if (settingValue == VehicleServiceConstants.AutoParkBrakePNet.ON) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                    } else if (settingValue == VehicleServiceConstants.AutoParkBrakePNet.OFF) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET BRAKES_AUTO_PARK_BRAKE VALUE :" + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.AutoParkBrake.ON) {
                        value = CpuComServiceConstants.AutoParkBrake.ON;
                    } else if (settingValue == VehicleServiceConstants.AutoParkBrake.OFF) {
                        value = CpuComServiceConstants.AutoParkBrake.OFF;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "BRAKES_AUTO_PARK_BRAKE VALUE :" + settingValue);
                    }
                }
                break;

            case Kind.BRAKES_BRAKE_SERVICE:
                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.EpbServiceMode.ON) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                    } else if (settingValue == VehicleServiceConstants.EpbServiceMode.OFF) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET EPB_MAINTENANCE_MODE_STATUS VALUE :" + settingValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_STATUS:
                if (settingValue == VehicleServiceConstants.EpbServiceMode.ON) {
                    value = CpuComServiceConstants.EpbServiceMode.ON;
                } else if (settingValue == VehicleServiceConstants.EpbServiceMode.OFF) {
                    value = CpuComServiceConstants.EpbServiceMode.OFF;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "EPB_MAINTENANCE_MODE_STATUS VALUE :" + settingValue);
                }
                break;
            default:
                value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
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
        byte value;

        if (isPNetArchitecture()) {
            value = getPnetActualLanguageValue(settingValue);
        } else {
            switch (settingValue) {

                case VsmServiceInterfaceConstants.LanguageId.ENGLISH:
                    value = CpuComServiceConstants.Language.ENGLISH;
                    break;

                case VsmServiceInterfaceConstants.LanguageId.ITALIAN:
                    value = CpuComServiceConstants.Language.ITALIAN;
                    break;

                case VsmServiceInterfaceConstants.LanguageId.DEUTSCH:

                    value = CpuComServiceConstants.Language.DEUTSCH;
                    break;

                case VsmServiceInterfaceConstants.LanguageId.ESPANOL:

                    value = CpuComServiceConstants.Language.ESPANOL;
                    break;

                case VsmServiceInterfaceConstants.LanguageId.FRANCAIS:

                    value = CpuComServiceConstants.Language.FRANCAIS;
                    break;

                case VsmServiceInterfaceConstants.LanguageId.PORTUGUES:

                    value = CpuComServiceConstants.Language.PORTUGUES;
                    break;

                case VsmServiceInterfaceConstants.LanguageId.POLISH:

                    value = CpuComServiceConstants.Language.POLISH;
                    break;

                case VsmServiceInterfaceConstants.LanguageId.DUTCH:

                    value = CpuComServiceConstants.Language.DUTCH;
                    break;

                case VsmServiceInterfaceConstants.LanguageId.BRAZILIAN:

                    value = CpuComServiceConstants.Language.BRAZILIAN;
                    break;

                case VsmServiceInterfaceConstants.LanguageId.TURKISH:

                    value = CpuComServiceConstants.Language.TURKISH;
                    break;

                case VsmServiceInterfaceConstants.LanguageId.MEXICAN:

                    value = CpuComServiceConstants.Language.MEXICAN;
                    break;

                case VsmServiceInterfaceConstants.LanguageId.ENGLISH_US:

                    value = CpuComServiceConstants.Language.ENGLISH_US;
                    break;

                case VsmServiceInterfaceConstants.LanguageId.CANADIAN:

                    value = CpuComServiceConstants.Language.CANADIAN;
                    break;

                case VsmServiceInterfaceConstants.LanguageId.RUSSIAN:

                    value = CpuComServiceConstants.Language.RUSSIAN;
                    break;

                case VsmServiceInterfaceConstants.LanguageId.CHINESE:

                    value = CpuComServiceConstants.Language.CHINESE;
                    break;

                case VsmServiceInterfaceConstants.LanguageId.JAPANESE:

                    value = CpuComServiceConstants.Language.JAPANESE;
                    break;

                case VsmServiceInterfaceConstants.LanguageId.KOREAN:

                    value = CpuComServiceConstants.Language.KOREAN;
                    break;

                case VsmServiceInterfaceConstants.LanguageId.ARABIC:

                    value = CpuComServiceConstants.Language.ARABIC;
                    break;
                case VsmServiceInterfaceConstants.LanguageId.CZECH:
                    value = CpuComServiceConstants.Language.CZECH;
                    break;
                case VsmServiceInterfaceConstants.LanguageId.SLOVAK:
                    value = CpuComServiceConstants.Language.SLOVAK;
                    break;
                case VsmServiceInterfaceConstants.LanguageId.HUNGARIAN:
                    value = CpuComServiceConstants.Language.HUNGARIAN;
                    break;

                default:
                    value = (byte) settingValue;
                    break;

            }
        }
        exitLog();

        return value;
    }

    private byte getPnetActualLanguageValue(int settingValue) {
        byte value;
        TraceLog.log(Log.WARN, VehicleServiceConstants.TAG, "getPnetActualLanguageValue VALUE :" + settingValue);
        switch (settingValue) {

            case VsmServiceInterfaceConstants.LanguageId.ITALIAN:
                value = CpuComServiceConstants.LanguagePnet.ITALIAN;
                break;

            case VsmServiceInterfaceConstants.LanguageId.DEUTSCH:

                value = CpuComServiceConstants.LanguagePnet.DEUTSCH;
                break;

            case VsmServiceInterfaceConstants.LanguageId.ESPANOL:

                value = CpuComServiceConstants.LanguagePnet.ESPANOL;
                break;

            case VsmServiceInterfaceConstants.LanguageId.FRANCAIS:

                value = CpuComServiceConstants.LanguagePnet.FRANCAIS;
                break;

            case VsmServiceInterfaceConstants.LanguageId.PORTUGUES:

                value = CpuComServiceConstants.LanguagePnet.PORTUGUES;
                break;

            case VsmServiceInterfaceConstants.LanguageId.POLISH:

                value = CpuComServiceConstants.LanguagePnet.POLISH;
                break;

            case VsmServiceInterfaceConstants.LanguageId.DUTCH:

                value = CpuComServiceConstants.LanguagePnet.DUTCH;
                break;

            case VsmServiceInterfaceConstants.LanguageId.BRAZILIAN:

                value = CpuComServiceConstants.LanguagePnet.BRAZILIAN;
                break;

            case VsmServiceInterfaceConstants.LanguageId.TURKISH:

                value = CpuComServiceConstants.LanguagePnet.TURKISH;
                break;

            case VsmServiceInterfaceConstants.LanguageId.MEXICAN:

                value = CpuComServiceConstants.LanguagePnet.MEXICAN;
                break;

            case VsmServiceInterfaceConstants.LanguageId.ENGLISH_US:

                value = CpuComServiceConstants.LanguagePnet.ENGLISH_US;
                break;

            case VsmServiceInterfaceConstants.LanguageId.CANADIAN:

                value = CpuComServiceConstants.LanguagePnet.CANADIAN;
                break;

            case VsmServiceInterfaceConstants.LanguageId.RUSSIAN:

                value = CpuComServiceConstants.LanguagePnet.RUSSIAN;
                break;

            case VsmServiceInterfaceConstants.LanguageId.CHINESE:

                value = CpuComServiceConstants.LanguagePnet.CHINESE;
                break;

            case VsmServiceInterfaceConstants.LanguageId.JAPANESE:

                value = CpuComServiceConstants.LanguagePnet.JAPANESE;
                break;

            case VsmServiceInterfaceConstants.LanguageId.KOREAN:

                value = CpuComServiceConstants.LanguagePnet.KOREAN;
                break;

            case VsmServiceInterfaceConstants.LanguageId.ARABIC:

                value = CpuComServiceConstants.LanguagePnet.ARABIC;
                break;
            case VsmServiceInterfaceConstants.LanguageId.CZECH:
                value = CpuComServiceConstants.LanguagePnet.CZECH;
                break;
            case VsmServiceInterfaceConstants.LanguageId.SLOVAK:
                value = CpuComServiceConstants.LanguagePnet.SLOVAK;
                break;
            case VsmServiceInterfaceConstants.LanguageId.HUNGARIAN:
                value = CpuComServiceConstants.LanguagePnet.HUNGARIAN;
                break;

            default:
                value = (byte) settingValue;
                break;

        }
        return value;
    }

    /**
     * @param countryCode : proxi selected country code.
     * @brief Method to set market area proxi based on country code.
     */
    public void setMarketAreaProxiBasedOnCountryCode(int countryCode) {
        entryLog();
        int value;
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
                value = VsmServiceInterfaceConstants.MarketAreaProxy.LATAM;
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
                value = VsmServiceInterfaceConstants.MarketAreaProxy.NAFTA;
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
                value = VsmServiceInterfaceConstants.MarketAreaProxy.APAC;
                break;
            default:
                value = VsmServiceInterfaceConstants.MarketAreaProxy.EMEA;
                break;

        }
        PropertyValueConstant.getInstance().setDefaultMarketArea(value);
        PropertyValueConstant.getInstance().setDefaultCountryCode(countryCode);
        setDefaultBsdValue();
        exitLog();
    }

    /**
     * @param countryCode : proxi selected country code.
     * @brief Method to set market area proxi based on country code.
     */
    public void setDefaultCountryCodeForKeysenseMaxVehicleSpeed(int countryCode) {
        entryLog();
        PropertyValueConstant.getInstance().setDefaultCountryCodeForKeysenseMaximumVehicleSpeed(countryCode);
        exitLog();
    }

    /**
     * @brief Method to set default unit value based on country code
     */
    public void setDefaultUnitValue() {
        entryLog();
        int unit;
        int temperature;
        int unitSet;

        int countryCode = mPropertyValueMap.get(
            VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE);
        switch (countryCode) {
            case VsmServiceInterfaceConstants.CountryCode.ANGUILLA:
            case VsmServiceInterfaceConstants.CountryCode.ANTIGUA:
            case VsmServiceInterfaceConstants.CountryCode.BAHAMAS:
            case VsmServiceInterfaceConstants.CountryCode.BERMUDA:
            case VsmServiceInterfaceConstants.CountryCode.BRITISH_VIRGIN_ISLANDS:
            case VsmServiceInterfaceConstants.CountryCode.GIBRALTAR:
                unit = VsmServiceConstants.DisplayUnitsType.IMPERIAL;
                temperature = VsmServiceConstants.TemperatureUnitId.FAHRENHEIT;
                unitSet = VsmServiceConstants.UnitSet.METRIC;

                break;
            case VsmServiceInterfaceConstants.CountryCode.GUAM:
            case VsmServiceInterfaceConstants.CountryCode.PUERTO_RICO:
            case VsmServiceInterfaceConstants.CountryCode.ST_THOMAS_US_VIRGIN_ISLANDS:
            case VsmServiceInterfaceConstants.CountryCode.UNITED_STATES_OF_AMERICA:
                unit = VsmServiceConstants.DisplayUnitsType.US;
                temperature = VsmServiceConstants.TemperatureUnitId.FAHRENHEIT;
                unitSet = VsmServiceConstants.UnitSet.US;
                break;

            case VsmServiceInterfaceConstants.CountryCode.ARGENTINA:
            case VsmServiceInterfaceConstants.CountryCode.BELIZE:
            case VsmServiceInterfaceConstants.CountryCode.BOLIVIA:
            case VsmServiceInterfaceConstants.CountryCode.BRAZIL:
            case VsmServiceInterfaceConstants.CountryCode.CHILE:
            case VsmServiceInterfaceConstants.CountryCode.COLOMBIA:
            case VsmServiceInterfaceConstants.CountryCode.COSTA_RICA:
            case VsmServiceInterfaceConstants.CountryCode.CUBA:
            case VsmServiceInterfaceConstants.CountryCode.DOMINICAN_REPUBLIC:
            case VsmServiceInterfaceConstants.CountryCode.ECUADOR:
            case VsmServiceInterfaceConstants.CountryCode.EL_SALVADOR:
            case VsmServiceInterfaceConstants.CountryCode.EQUATORIAL_GUINEA:
            case VsmServiceInterfaceConstants.CountryCode.FALKLAND_ISLANDS:
            case VsmServiceInterfaceConstants.CountryCode.FRENCH_GUIANA:
            case VsmServiceInterfaceConstants.CountryCode.FRENCH_POLYNESIA_TAHITI:
            case VsmServiceInterfaceConstants.CountryCode.GUADELOUPE:
            case VsmServiceInterfaceConstants.CountryCode.GUATEMALA:
            case VsmServiceInterfaceConstants.CountryCode.GUINEA:
            case VsmServiceInterfaceConstants.CountryCode.GUYANA:
            case VsmServiceInterfaceConstants.CountryCode.HAITI:
            case VsmServiceInterfaceConstants.CountryCode.HONDURAS:
            case VsmServiceInterfaceConstants.CountryCode.INDIA:
            case VsmServiceInterfaceConstants.CountryCode.JAMACIA:
            case VsmServiceInterfaceConstants.CountryCode.NICARAGUA:
            case VsmServiceInterfaceConstants.CountryCode.PANAMA:
            case VsmServiceInterfaceConstants.CountryCode.PARAGUAY:
            case VsmServiceInterfaceConstants.CountryCode.PERU:
            case VsmServiceInterfaceConstants.CountryCode.SURINAME:
            case VsmServiceInterfaceConstants.CountryCode.TRINIDAD_TOBAGO:
            case VsmServiceInterfaceConstants.CountryCode.URUGUAY:
            case VsmServiceInterfaceConstants.CountryCode.VENEZUELA:
                unit = VsmServiceConstants.DisplayUnitsType.METRIC_B;
                temperature = VsmServiceConstants.TemperatureUnitId.FAHRENHEIT;
                unitSet = VsmServiceConstants.UnitSet.METRIC;
                break;

            case VsmServiceInterfaceConstants.CountryCode.UNITED_KINGDOM:
                unit = VsmServiceConstants.DisplayUnitsType.IMPERIAL;
                temperature = VsmServiceConstants.TemperatureUnitId.CELSIUS;
                unitSet = VsmServiceConstants.UnitSet.METRIC;
                break;

            default:
                unit = VsmServiceConstants.DisplayUnitsType.METRIC_A;
                temperature = VsmServiceConstants.TemperatureUnitId.FAHRENHEIT;
                unitSet = VsmServiceConstants.UnitSet.METRIC;
                break;
        }
        PropertyValueConstant.getInstance().setVehicleModel(getVehicleModel());
        PropertyValueConstant.getInstance().setDefaultDisplayUnits(unit);
        PropertyValueConstant.getInstance().setDefaultTemperatureUnit(temperature);
        PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
            .UNIT_SET, unitSet);

        exitLog();
    }

    /**
     * @brief Method to set default unit value based on country code
     */
    public void setDefaultTimeFormatValue() {
        entryLog();
        int value;
        int countryCode = mPropertyValueMap.get(
            VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE);
        TraceLog.log(Log.WARN, "TIMERESET", "countryCode " + countryCode);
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
            case VsmServiceInterfaceConstants.CountryCode.KENYA:
            case VsmServiceInterfaceConstants.CountryCode.ZAMBIA:
            case VsmServiceInterfaceConstants.CountryCode.ZIMBABWE:
                value = VsmServiceInterfaceConstants.TimeFormat.HOUR_12;
                break;
            default:
                value = VsmServiceInterfaceConstants.TimeFormat.HOUR_24;
                break;
        }
        TraceLog.log(Log.WARN, "TIMERESET", "PVC value " + value);
        if (isPNetArchitecture()) {
            PropertyValueConstant.getInstance()
                .setDefaultTimeFormat(VsmServiceInterfaceConstants.INITIAL_VALUE);
        } else {
            PropertyValueConstant.getInstance().setDefaultTimeFormat(value);
        }
        exitLog();
    }

    private void setDefaultBsdValue() {
        entryLog();
        int marketValue = mPropertyValueMap.get(VsmServiceInterfaceConstants
            .Kind.PROXI_MARKET_AREA);
        int countryCode = mPropertyValueMap.get(
            VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE);
        int bsdValue;

        switch (marketValue) {
            case VsmServiceInterfaceConstants.MarketAreaProxy.EMEA:
            case VsmServiceInterfaceConstants.MarketAreaProxy.LATAM:
                bsdValue = VehicleServiceConstants.INITIAL_VALUE_TWO;
                break;
            case VsmServiceInterfaceConstants.MarketAreaProxy.NAFTA:
                if (countryCode == VsmServiceInterfaceConstants.CountryCode.UNITED_STATES_OF_AMERICA
                    || countryCode == VsmServiceInterfaceConstants.CountryCode.CANADA
                    || countryCode == VsmServiceInterfaceConstants.CountryCode.MEXICO) {
                    bsdValue = VehicleServiceConstants.INITIAL_VALUE_ONE;
                } else {
                    bsdValue = VsmServiceInterfaceConstants.INVALID_VALUE;
                }
                break;
            default:
                bsdValue = VsmServiceInterfaceConstants.INVALID_VALUE;
                break;
        }
        PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
            .SAFETY_BLIND_SPOT_ALERT, bsdValue);
        exitLog();
    }


    /**
     * @param value : Data which needs to be converted.
     * @return String : Converted data.
     * @brief Method to convert the data to string.
     */
    @Override
    public String convertToString(int value) {
        entryLog();
        exitLog();
        return new BigDecimal(value).toString();
    }

    /**
     * @param bsm : BSM byte value
     * @param lsm : LSM byte value
     * @return int : converted value
     * @brief Method to get converted byte value from BSM and LSM bytes.
     */
    public int getConvertedByteValue(byte bsm, byte lsm) {
        entryLog();
        int value;
        try {
            value = (bsm << 8) | lsm & 0xFF;
        } catch (NumberFormatException exception) {
            value = VehicleControlServiceInterfaceConstants.INVALID_VALUE;
        }
        exitLog();
        return value;
    }

    /**
     * @param settingValue : property value.
     * @return int : int value as per setting id
     * @brief Method to get the language Id based on the CpuComService Language value
     */
    public int getLanguageConstantValue(int settingValue) {

        entryLog();
        int value;
        switch (settingValue) {

            case CpuComServiceConstants.Language.ENGLISH:

                value = VsmServiceInterfaceConstants.LanguageId.ENGLISH;
                break;

            case CpuComServiceConstants.Language.ITALIAN:

                value = VsmServiceInterfaceConstants.LanguageId.ITALIAN;
                break;

            case CpuComServiceConstants.Language.DEUTSCH:

                value = VsmServiceInterfaceConstants.LanguageId.DEUTSCH;
                break;

            case CpuComServiceConstants.Language.ESPANOL:

                value = VsmServiceInterfaceConstants.LanguageId.ESPANOL;
                break;

            case CpuComServiceConstants.Language.FRANCAIS:

                value = VsmServiceInterfaceConstants.LanguageId.FRANCAIS;
                break;

            case CpuComServiceConstants.Language.PORTUGUES:

                value = VsmServiceInterfaceConstants.LanguageId.PORTUGUES;
                break;

            case CpuComServiceConstants.Language.POLISH:

                value = VsmServiceInterfaceConstants.LanguageId.POLISH;
                break;

            case CpuComServiceConstants.Language.DUTCH:

                value = VsmServiceInterfaceConstants.LanguageId.DUTCH;
                break;

            case CpuComServiceConstants.Language.BRAZILIAN:

                value = VsmServiceInterfaceConstants.LanguageId.BRAZILIAN;
                break;

            case CpuComServiceConstants.Language.TURKISH:

                value = VsmServiceInterfaceConstants.LanguageId.TURKISH;
                break;

            case CpuComServiceConstants.Language.MEXICAN:

                value = VsmServiceInterfaceConstants.LanguageId.MEXICAN;
                break;

            case CpuComServiceConstants.Language.ENGLISH_US:

                value = VsmServiceInterfaceConstants.LanguageId.ENGLISH_US;
                break;

            case CpuComServiceConstants.Language.CANADIAN:

                value = VsmServiceInterfaceConstants.LanguageId.CANADIAN;
                break;

            case CpuComServiceConstants.Language.RUSSIAN:

                value = VsmServiceInterfaceConstants.LanguageId.RUSSIAN;
                break;

            case CpuComServiceConstants.Language.CHINESE:

                value = VsmServiceInterfaceConstants.LanguageId.CHINESE;
                break;

            case CpuComServiceConstants.Language.JAPANESE:

                value = VsmServiceInterfaceConstants.LanguageId.JAPANESE;
                break;

            case CpuComServiceConstants.Language.KOREAN:

                value = VsmServiceInterfaceConstants.LanguageId.KOREAN;
                break;

            case CpuComServiceConstants.Language.ARABIC:

                value = VsmServiceInterfaceConstants.LanguageId.ARABIC;
                break;
            case CpuComServiceConstants.Language.CZECH:
                value = VsmServiceInterfaceConstants.LanguageId.CZECH;
                break;
            case CpuComServiceConstants.Language.SLOVAK:

                value = VsmServiceInterfaceConstants.LanguageId.SLOVAK;
                break;
            case CpuComServiceConstants.Language.HUNGARIAN:
                value = VsmServiceInterfaceConstants.LanguageId.HUNGARIAN;
                break;

            default:
                value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
                break;

        }
        exitLog();

        return value;
    }

    /**
     * @param settingId    : setting id.
     * @param settingValue : property value.
     * @return byte:byte value as per setting id
     * @brief Method to get the cpucom service property constant for seats & comfort feature.
     */

    private byte getCpuComSeatsComfortConstantValue(int settingId, int settingValue) {

        entryLog();
        byte value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
        switch (settingId) {

            case VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT:

                if (isPNetArchitecture()) {
                    int isAvailable = mPropertyValueMap.get(
                        VsmServiceInterfaceConstants.Kind.PROXI_AUTO_ON_DRIVER_COMFORT_MENU);
                    if (isAvailable == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
                        if (settingValue == CpuComServiceConstants.AutoOnComfort.OFF) {
                            value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                        } else if (settingValue == VehicleServiceConstants.AutoOnComfortId.REMOTE_START
                            || settingValue == VehicleServiceConstants.AutoOnComfortId.REMOTE_NORMAL_START) {
                            value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "PNET AUTO_ON_DRIVER_COMFORT VALUE :" + settingValue);
                        }

                    } else {
                        if (settingValue == CpuComServiceConstants.AutoOnComfort.OFF) {
                            value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                        } else if (settingValue == VehicleServiceConstants.AutoOnComfortId.REMOTE_START) {
                            value = CpuComServiceConstants.CfgStatReqStatus.CFG_SPEC;
                        } else if (settingValue == VehicleServiceConstants.AutoOnComfortId.REMOTE_NORMAL_START) {
                            value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "PNET AUTO_ON_DRIVER_COMFORT AVAIL PROXY, VALUE :"
                                    + settingValue);
                        }

                    }
                } else {
                    int isAvailable = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_REMOTE_START);
                    if (isAvailable == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
                        if (settingValue == CpuComServiceConstants.AutoOnComfort.OFF) {
                            value = VehicleServiceConstants.AutoOnComfortId.OFF;
                        } else if (settingValue == VehicleServiceConstants.AutoOnComfortId.REMOTE_START) {
                            value = CpuComServiceConstants.AutoOnComfort.REMOTE_START;
                        } else if (settingValue == VehicleServiceConstants.AutoOnComfortId.REMOTE_NORMAL_START) {
                            value = CpuComServiceConstants.AutoOnComfort.REMOTE_NORMAL_START;
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "AUTO_ON_DRIVER_COMFORT AVAIL PROXY, VALUE :"
                                    + settingValue);
                        }
                    } else {
                        if (settingValue == CpuComServiceConstants.AutoOnComfort.OFF) {
                            value = VehicleServiceConstants.AutoOnComfortId.OFF;
                        } else if (settingValue == VehicleServiceConstants.AutoOnComfortId.REMOTE_START
                            || settingValue == VehicleServiceConstants.AutoOnComfortId.REMOTE_NORMAL_START
                            || settingValue == VehicleServiceConstants.AutoOnComfortId.NORMAL_START) {
                            value = CpuComServiceConstants.AutoOnComfort.NORMAL_START;
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "AUTO_ON_DRIVER_COMFORT VALUE :" + settingValue);
                        }

                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.EASY_EXIT_D:

                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.EasyDriverExitSeat.ON) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                    } else if (settingValue == VehicleServiceConstants.EasyDriverExitSeat.OFF) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET EASY_EXIT_D VALUE :" + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.EasyDriverExitSeat.ON) {
                        value = CpuComServiceConstants.EasyDriverExitSeat.ON;
                    } else if (settingValue == VehicleServiceConstants.EasyDriverExitSeat.OFF) {
                        value = CpuComServiceConstants.EasyDriverExitSeat.OFF;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "EASY_EXIT_D VALUE :" + settingValue);
                    }
                }
                break;
            case VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT:

                if (settingValue == VehicleServiceConstants.ThirdRowPowerLockoutId.OFF) {
                    value = CpuComServiceConstants.ThirdRowPowerLockout.OFF;
                } else if (settingValue == VehicleServiceConstants.ThirdRowPowerLockoutId.LOCK_ON_IGN) {
                    value = CpuComServiceConstants.ThirdRowPowerLockout.LOCK_ON_IGN;
                } else if (settingValue == VehicleServiceConstants.ThirdRowPowerLockoutId.ALWAYS_LOCKED) {
                    value = CpuComServiceConstants.ThirdRowPowerLockout.ALWAYS_LOCKED;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "THIRD_ROW_POWER_LKT VALUE :" + settingValue);
                }
                break;
            default:
                break;
        }
        exitLog();
        return value;
    }

    /**
     * @param settingId    : setting id.
     * @param settingValue : property value.
     * @return byte:byte value as per setting id
     * @brief Method to get the cpu com service property constant for Key Off options feature.
     */

    private byte getCpuComKeyOffConstantValue(int settingId, int settingValue) {

        entryLog();
        byte value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
        switch (settingId) {

            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY:

                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.KeyOffPowerDelay.ZERO_SEC) {

                        value = CpuComServiceConstants.KeyOffPowerDelayPNet.ZERO_SEC;
                    } else if (settingValue == VehicleServiceConstants.KeyOffPowerDelay
                        .FORTY_FIVE_SEC) {

                        value = CpuComServiceConstants.KeyOffPowerDelayPNet.FORTY_FIVE_SEC;
                    } else if (settingValue == VehicleServiceConstants.KeyOffPowerDelay
                        .FIVE_MIN) {

                        value = CpuComServiceConstants.KeyOffPowerDelayPNet.FIVE_MIN;
                    } else if (settingValue == VehicleServiceConstants.KeyOffPowerDelay
                        .TEN_MIN) {

                        value = CpuComServiceConstants.KeyOffPowerDelayPNet.TEN_MIN;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "PNET KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY VALUE :" + settingValue);
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.KeyOffPowerDelay.ZERO_SEC) {

                        value = CpuComServiceConstants.KeyOffPowerDelay.ZERO_SEC;
                    } else if (settingValue == VehicleServiceConstants.KeyOffPowerDelay
                        .FORTY_FIVE_SEC) {

                        value = CpuComServiceConstants.KeyOffPowerDelay.FORTY_FIVE_SEC;
                    } else if (settingValue == VehicleServiceConstants.KeyOffPowerDelay
                        .FIVE_MIN) {

                        value = CpuComServiceConstants.KeyOffPowerDelay.FIVE_MIN;
                    } else if (settingValue == VehicleServiceConstants.KeyOffPowerDelay
                        .TEN_MIN) {

                        value = CpuComServiceConstants.KeyOffPowerDelay.TEN_MIN;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY VALUE :" + settingValue);
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB:

                if (settingValue == VehicleServiceConstants.WindowsKeyFob.ON) {
                    value = CpuComServiceConstants.WindowsKeyFob.ON;
                } else if (settingValue == VehicleServiceConstants.WindowsKeyFob.OFF) {
                    value = CpuComServiceConstants.WindowsKeyFob.OFF;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB VALUE :" + settingValue);
                }

                break;

            case VsmServiceInterfaceConstants.Kind.EASY_EXIT_D:

                if (isPNetArchitecture()) {
                    if (settingValue == VehicleServiceConstants.EasyExitDriver.ON) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_ENBL;
                    } else if (settingValue == VehicleServiceConstants.EasyExitDriver.OFF) {
                        value = CpuComServiceConstants.CfgStatReqStatus.CFG_DSBL;
                    } else {
                        TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                            "PNET EASY_EXIT_D, VALUE :"
                                + value);
                    }
                }
                break;


            default:
                break;
        }
        exitLog();
        return value;
    }


    /**
     * @param settingId     : setting id.
     * @param settingsValue : settings value.
     * @brief Method to get the vehicle service property constant for Seats & Comfort feature.
     */
    private int getSeatsComfortConstantValue(int settingId, int settingsValue) {

        entryLog();
        int value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
        switch (settingId) {

            case VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT:
                if (isPNetArchitecture()) {
                    int isAvailable = mPropertyValueMap.get(
                        VsmServiceInterfaceConstants.Kind.PROXI_AUTO_ON_DRIVER_COMFORT_MENU);
                    if (isAvailable == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
                        if (settingsValue == CpuComServiceConstants.AutoOnComfort.OFF) {
                            value = VehicleServiceConstants.AutoOnComfortId.OFF;
                        } else if (settingsValue == CpuComServiceConstants.AutoOnComfort.REMOTE_START) {
                            value = VehicleServiceConstants.AutoOnComfortId.REMOTE_START;
                        } else if (settingsValue == CpuComServiceConstants.AutoOnComfort.REMOTE_NORMAL_START) {
                            value = VehicleServiceConstants.AutoOnComfortId.REMOTE_NORMAL_START;
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "PNET AUTO_ON_DRIVER_COMFORT AVAIL PROXY, VALUE :"
                                    + settingsValue);
                        }
                    } else {
                        if (settingsValue == CpuComServiceConstants.AutoOnComfort.OFF) {
                            value = VehicleServiceConstants.AutoOnComfortId.OFF;
                        } else if (settingsValue == CpuComServiceConstants.AutoOnComfort.REMOTE_START
                            || settingsValue == CpuComServiceConstants.AutoOnComfort.REMOTE_NORMAL_START) {
                            value = VehicleServiceConstants.AutoOnComfortId.REMOTE_START;
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "PNET AUTO_ON_DRIVER_COMFORT VALUE :" + settingsValue);
                        }

                    }
                } else {
                    if (mPropertyValueMap.containsKey(VsmServiceInterfaceConstants.Kind.PROXI_REMOTE_START)) {
                        int isAvailabile = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_REMOTE_START);

                        if (isAvailabile == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
                            if (settingsValue == CpuComServiceConstants.AutoOnComfort.OFF) {
                                value = VehicleServiceConstants.AutoOnComfortId.OFF;

                            } else if (settingsValue == CpuComServiceConstants.AutoOnComfort.REMOTE_START) {
                                value = VehicleServiceConstants.AutoOnComfortId.REMOTE_START;

                            } else if (settingsValue == CpuComServiceConstants.AutoOnComfort.REMOTE_NORMAL_START) {
                                value = VehicleServiceConstants.AutoOnComfortId.REMOTE_NORMAL_START;

                            } else {
                                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                    "AUTO_ON_DRIVER_COMFORT VALUE :" + settingsValue);
                            }
                        } else {
                            if (getVehicleModel() == VehicleModel.BEV
                                || getVehicleModel() == VehicleModel.COMPASS) {
                                if (settingsValue == CpuComServiceConstants.AutoOnComfort.OFF) {
                                    value = VehicleServiceConstants.AutoOnComfortId.OFF;
                                } else if (settingsValue == CpuComServiceConstants.AutoOnComfort.REMOTE_NORMAL_START) {
                                    value = VehicleServiceConstants.AutoOnComfortId.REMOTE_START;
                                } else {
                                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                        "VEHICLE MODEL BEV, VALUE :" + settingsValue);
                                }
                            } else {
                                if (settingsValue == CpuComServiceConstants.AutoOnComfort.OFF) {
                                    value = VehicleServiceConstants.AutoOnComfortId.OFF;
                                } else if (settingsValue == CpuComServiceConstants.AutoOnComfort.REMOTE_START
                                    || settingsValue == CpuComServiceConstants.AutoOnComfort.REMOTE_NORMAL_START
                                    || settingsValue == CpuComServiceConstants.AutoOnComfort.NORMAL_START) {
                                    value = VehicleServiceConstants.AutoOnComfortId.REMOTE_START;
                                } else {
                                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                        "OTHER VEHICLE MODEL VALUE :" + settingsValue);
                                }
                            }
                        }
                    }

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .AUTO_ON_DRIVER_COMFORT, value);
                }
                break;

            case Kind.EASY_EXIT_D:

                if (settingsValue == CpuComServiceConstants.EasyExitDriver.OFF) {
                    value = VehicleServiceConstants.EasyExitDriver.OFF;

                } else if (settingsValue == CpuComServiceConstants.EasyExitDriver.ON) {
                    value = VehicleServiceConstants.EasyExitDriver.ON;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "EASY_EXIT_D VALUE :" + settingsValue);
                }

                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                    .EASY_EXIT_D, value);
                break;

            case VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT:

                if (settingsValue == CpuComServiceConstants.ThirdRowPowerLockout.OFF) {

                    value = VehicleServiceConstants.ThirdRowPowerLockoutId.OFF;
                } else if (settingsValue == CpuComServiceConstants.ThirdRowPowerLockout.LOCK_ON_IGN) {

                    value = VehicleServiceConstants.ThirdRowPowerLockoutId.LOCK_ON_IGN;
                } else if (settingsValue == CpuComServiceConstants.ThirdRowPowerLockout.ALWAYS_LOCKED) {
                    value = VehicleServiceConstants.ThirdRowPowerLockoutId.ALWAYS_LOCKED;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "THIRD_ROW_POWER_LKT, VALUE :"
                        + value);
                }
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                    .THIRD_ROW_POWER_LKT, value);
                break;
            default:
                value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
                break;

        }
        exitLog();
        return value;


    }

    /**
     * @param kind : Kind constant
     * @return boolean : True if kind is of Telematic type
     * @brief This method is to check that if the kind is of Telematic type
     */
    public boolean isTelematicRequest(int kind) {
        entryLog();
        boolean isTelematic = false;
        switch (kind) {
            case VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING:
            case VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS:
            case VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT:
            case VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION:
            case VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS:
            case VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE:
            case VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS:
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY:
            case VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS:
            case VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL:
            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY:
            case VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR:
            case VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK:
            case VsmServiceInterfaceConstants.Kind.RESET_TRIP_A:
            case VsmServiceInterfaceConstants.Kind.RESET_TRIP_B:
            case VsmServiceInterfaceConstants.Kind.SDW_SETTING:
            case VsmServiceInterfaceConstants.Kind.SDW_CHIME_VOLUME:
            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK:
            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START:
            case VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS:
            case VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE:
            case VsmServiceInterfaceConstants.Kind.LANGUAGE:
            case VsmServiceInterfaceConstants.Kind.LANGUAGE_HMI:
            case VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24:
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE:
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME:
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME:
            case VsmServiceInterfaceConstants.Kind.CAMERA_DYNAMIC_GRID:
            case VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_PROX_CHIME:
                isTelematic = true;
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT:
            case VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK:
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY:
            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING:
            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH:
            case VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE:
            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING:
            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY:
            case VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT:
            case VsmServiceInterfaceConstants.Kind.TSR_ENABLE:
            case VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_STATUS:
            case VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION:
            case VsmServiceInterfaceConstants.Kind.POWER_LEVEL:
            case VsmServiceInterfaceConstants.Kind.PROFILE_NUMBER:
            case VsmServiceInterfaceConstants.Kind.PROFILE_SAVE_RECALL:
            case VsmServiceInterfaceConstants.Kind.E_SAVE:
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT:
            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION:
                isTelematic = true;
                break;

            case VsmServiceInterfaceConstants.Kind.ACT_LANE_MGT:
            case VsmServiceInterfaceConstants.Kind.ACT_LANE_MGT_STRENGTH:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH:
            case VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD:
            case VsmServiceInterfaceConstants.Kind.AUTO_SHOW_OFF_ROAD:
            case VsmServiceInterfaceConstants.Kind.BACKUP_CAMERA_DELAY:
            case VsmServiceInterfaceConstants.Kind.CALL_ACTION:
            case VsmServiceInterfaceConstants.Kind.CALL_REQUEST:
            case VsmServiceInterfaceConstants.Kind.CLEAR_PERSONAL_DATA:
            case VsmServiceInterfaceConstants.Kind.EASY_EXIT_D:
            case VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS:
            case VsmServiceInterfaceConstants.Kind.ENG_OFF_PWR_DELAY:
            case VsmServiceInterfaceConstants.Kind.FL_HS_TLM:
            case VsmServiceInterfaceConstants.Kind.FL_VS_TLM:
            case VsmServiceInterfaceConstants.Kind.FR_HS_TLM:
            case VsmServiceInterfaceConstants.Kind.FR_VS_TLM:
            case VsmServiceInterfaceConstants.Kind.FORWARD_CAMERA_GUIDELINES:
            case VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE:
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_DIP:
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS:
            case VsmServiceInterfaceConstants.Kind.SAFETY_HILL_START_ASSIST:
            case VsmServiceInterfaceConstants.Kind.HOUR_MODE:
            case VsmServiceInterfaceConstants.Kind.HP_UNITS:
            case VsmServiceInterfaceConstants.Kind.HSW_TLM:
            case VsmServiceInterfaceConstants.Kind.STEERING_WHEEL_VIBRATION:
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH:
            case VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_ACCENT_LIGHTING:
            case VsmServiceInterfaceConstants.Kind.MOTORIZED_BELT:
            case VsmServiceInterfaceConstants.Kind.NIGHT_VISION:
            case VsmServiceInterfaceConstants.Kind.SAFETY_PADDLE_SHIFTERS:
            case VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT:
            case VsmServiceInterfaceConstants.Kind.PHONE_REPETITION:
            case VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION:
            case VsmServiceInterfaceConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT:
            case VsmServiceInterfaceConstants.Kind.PRIVACY_MODE:
            case VsmServiceInterfaceConstants.Kind.PROXIMITY_WU:
            case VsmServiceInterfaceConstants.Kind.READY_TO_DRIVE_POP_UP:
            case VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS:
            case VsmServiceInterfaceConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT:
            case VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE:
            case VsmServiceInterfaceConstants.Kind.SAFETY_SIDE_DISTANCE_WARNING:
            case VsmServiceInterfaceConstants.Kind.UNITS_SPEED:
            case VsmServiceInterfaceConstants.Kind.LIGHT_STEERING_DIRECTED_LIGHTS:
            case VsmServiceInterfaceConstants.Kind.STEER_FEEL:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_AUXILIARY_MODE:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_TIRE_JACK_MODE:
            case VsmServiceInterfaceConstants.Kind.SVC_DELAY:
            case VsmServiceInterfaceConstants.Kind.SVC_GUIDELINES:
            case VsmServiceInterfaceConstants.Kind.THEFT_ALARM_NOTIFICATION:
            case VsmServiceInterfaceConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE:
            case VsmServiceInterfaceConstants.Kind.TIRE_FILL_ALERT:
            case VsmServiceInterfaceConstants.Kind.TORQUE_UNIT:
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST:
            case VsmServiceInterfaceConstants.Kind.TRAIL_NAME:
            case VsmServiceInterfaceConstants.Kind.VIRTUAL_WALL:
            case VsmServiceInterfaceConstants.Kind.WIFI:
            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_NAV_TURN_BY_TURN:
            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_MODE:
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_DEFAULT_RIDE_HEIGHT:
                isTelematic = true;
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK:
            case VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT:
            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_UNLOCK:
            case VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_SLIDING_DOOR:
            case VsmServiceInterfaceConstants.Kind.DOORS_SLIDING_DOOR_ALERT:
            case VsmServiceInterfaceConstants.Kind.HEATED_SEAT_FL_STATUS:
            case VsmServiceInterfaceConstants.Kind.HEATED_SEAT_FR_STATUS:
            case VsmServiceInterfaceConstants.Kind.VENTED_SEAT_FL_STATUS:
            case VsmServiceInterfaceConstants.Kind.VENTED_SEAT_FR_STATUS:
            case VsmServiceInterfaceConstants.Kind.HEATED_STEERING_WHEEL_STATUS:
            case VsmServiceInterfaceConstants.Kind.BRAKES_HOLD_N_GO:
                isTelematic = true;
                break;
            case Kind.AUX_ONE_TYPE:
            case Kind.AUX_ONE_POWER_SOURCE:
            case Kind.AUX_ONE_RECALL_LAST_STATE:
            case Kind.AUX_TWO_TYPE:
            case Kind.AUX_TWO_POWER_SOURCE:
            case Kind.AUX_TWO_RECALL_LAST_STATE:
            case Kind.AUX_THREE_TYPE:
            case Kind.AUX_THREE_POWER_SOURCE:
            case Kind.AUX_THREE_RECALL_LAST_STATE:
            case Kind.AUX_FOUR_TYPE:
            case Kind.AUX_FOUR_POWER_SOURCE:
            case Kind.AUX_FOUR_RECALL_LAST_STATE:
            case Kind.AUX_FIVE_TYPE:
            case Kind.AUX_FIVE_POWER_SOURCE:
            case Kind.AUX_FIVE_RECALL_LAST_STATE:
            case Kind.AUX_SIX_TYPE:
            case Kind.AUX_SIX_POWER_SOURCE:
            case Kind.AUX_SIX_RECALL_LAST_STATE:
                isTelematic = true;
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING:
            case VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION:
            case VsmServiceInterfaceConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER:
            case VsmServiceInterfaceConstants.Kind.E_CHARGE_SOC_RANGE:
                isTelematic = true;
                break;
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME:
            case VsmServiceInterfaceConstants.Kind.SAFETY_POWER_SIDE_STEP:
            case VsmServiceInterfaceConstants.Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_SOUND_HORN_WITH_LOWER:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER:
                if (isDT25()) {
                    isTelematic = true;
                } else {
                    isTelematic = false;
                }
                break;
            default:
                isTelematic = false;
                break;
        }

        if (getVehicleModel() == VehicleModel.G_CHEROKEE || isDT25()) {
            boolean value;
            switch (kind) {
                case VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT:
                case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING:
                case VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION:
                    value = true;
                    break;
                case VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT_WL23 :
                case VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_MPH_WL23:
                case VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_KPH_WL23:

                    if (isWL23() || isDT25()) {
                        value = true;
                    } else {
                        value = false;
                    }
                    break;
                default:
                    value = isTelematic;
                    break;
            }
            isTelematic = value;
        }

        exitLog();
        return isTelematic;
    }

    /**
     * @param kind : Kind constant
     * @return boolean : True if kind is of Telematic type 1
     * @brief This method is to check that if the kind of response is of Telematic type 1
     */
    public boolean isTelematicResponse(int kind) {
        boolean isTelematicResponse = false;
        switch (kind) {
            case VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING:
            case VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS:
            case VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT:
            case VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION:
            case VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS:
            case VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE:
            case VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS:
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY:
            case VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS:
            case VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK:
            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY:
            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_UNLOCK:
            case VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK:
            case VsmServiceInterfaceConstants.Kind.SDW_SETTING:
            case VsmServiceInterfaceConstants.Kind.SDW_CHIME_VOLUME:
            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK:
            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START:
            case VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS:
            case VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE:
            case VsmServiceInterfaceConstants.Kind.LANGUAGE:
            case VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24:
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE:
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME:
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION:
            case VsmServiceInterfaceConstants.Kind.AUDIO_REPETITION:
            case VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE:
            case VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION:
            case VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE:
            case VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_SLIDING_DOOR:
            case VsmServiceInterfaceConstants.Kind.DOORS_SLIDING_DOOR_ALERT:
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_DIP:
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_PARK_SENSE:
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_FRONT_PARKSENSE_VOLUME:
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_REAR_PARKSENSE_VOLUME:
            case VsmServiceInterfaceConstants.Kind.PHONE_REPETITION:
            case VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT:
            case VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT:
            case VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE:
            case VsmServiceInterfaceConstants.Kind.CAMERA_DYNAMIC_GRID:

                isTelematicResponse = true;
                break;

            case VsmServiceInterfaceConstants.Kind.ACT_LANE_MGT:
            case VsmServiceInterfaceConstants.Kind.ACT_LANE_MGT_STRENGTH:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH:
            case VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD:
            case VsmServiceInterfaceConstants.Kind.AUTO_SHOW_OFF_ROAD:
            case VsmServiceInterfaceConstants.Kind.BACKUP_CAMERA_DELAY:
            case VsmServiceInterfaceConstants.Kind.CALL_ACTION:
            case VsmServiceInterfaceConstants.Kind.CALL_REQUEST:
            case VsmServiceInterfaceConstants.Kind.CLEAR_PERSONAL_DATA:
            case VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT:
            case VsmServiceInterfaceConstants.Kind.UNITS_SPEED:
            case VsmServiceInterfaceConstants.Kind.EASY_EXIT_D:
            case VsmServiceInterfaceConstants.Kind.ENG_OFF_PWR_DELAY:
            case VsmServiceInterfaceConstants.Kind.FL_HS_TLM:
            case VsmServiceInterfaceConstants.Kind.FL_VS_TLM:
            case VsmServiceInterfaceConstants.Kind.FR_HS_TLM:
            case VsmServiceInterfaceConstants.Kind.FR_VS_TLM:
            case VsmServiceInterfaceConstants.Kind.FORWARD_CAMERA_GUIDELINES:
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS:
            case VsmServiceInterfaceConstants.Kind.SAFETY_HILL_START_ASSIST:
            case VsmServiceInterfaceConstants.Kind.HOUR_MODE:
            case VsmServiceInterfaceConstants.Kind.HP_UNITS:
            case VsmServiceInterfaceConstants.Kind.HSW_TLM:
            case VsmServiceInterfaceConstants.Kind.STEERING_WHEEL_VIBRATION:
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH:
            case VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_ACCENT_LIGHTING:
            case VsmServiceInterfaceConstants.Kind.MOTORIZED_BELT:
            case VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION:
            case VsmServiceInterfaceConstants.Kind.NIGHT_VISION:
            case VsmServiceInterfaceConstants.Kind.SAFETY_PADDLE_SHIFTERS:
            case VsmServiceInterfaceConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT:
            case VsmServiceInterfaceConstants.Kind.PRIVACY_MODE:
            case VsmServiceInterfaceConstants.Kind.PROXIMITY_WU:
            case VsmServiceInterfaceConstants.Kind.READY_TO_DRIVE_POP_UP:
            case VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS:
            case VsmServiceInterfaceConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT:
            case VsmServiceInterfaceConstants.Kind.SAFETY_SIDE_DISTANCE_WARNING:
            case VsmServiceInterfaceConstants.Kind.LIGHT_STEERING_DIRECTED_LIGHTS:
            case VsmServiceInterfaceConstants.Kind.STEER_FEEL:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_AUXILIARY_MODE:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_TIRE_JACK_MODE:
            case VsmServiceInterfaceConstants.Kind.SVC_DELAY:
            case VsmServiceInterfaceConstants.Kind.SVC_GUIDELINES:
            case VsmServiceInterfaceConstants.Kind.THEFT_ALARM_NOTIFICATION:
            case VsmServiceInterfaceConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE:
            case VsmServiceInterfaceConstants.Kind.TIRE_FILL_ALERT:
            case VsmServiceInterfaceConstants.Kind.TORQUE_UNIT:
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST:
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING:
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION:
            case VsmServiceInterfaceConstants.Kind.TRAIL_NAME:
            case VsmServiceInterfaceConstants.Kind.VIRTUAL_WALL:
            case VsmServiceInterfaceConstants.Kind.WIFI:
            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB:
            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_DEFAULT_RIDE_HEIGHT:
                isTelematicResponse = true;
                break;
            case Kind.AUX_ONE_TYPE:
            case Kind.AUX_ONE_POWER_SOURCE:
            case Kind.AUX_ONE_RECALL_LAST_STATE:
            case Kind.AUX_TWO_TYPE:
            case Kind.AUX_TWO_POWER_SOURCE:
            case Kind.AUX_TWO_RECALL_LAST_STATE:
            case Kind.AUX_THREE_TYPE:
            case Kind.AUX_THREE_POWER_SOURCE:
            case Kind.AUX_THREE_RECALL_LAST_STATE:
            case Kind.AUX_FOUR_TYPE:
            case Kind.AUX_FOUR_POWER_SOURCE:
            case Kind.AUX_FOUR_RECALL_LAST_STATE:
            case Kind.AUX_FIVE_TYPE:
            case Kind.AUX_FIVE_POWER_SOURCE:
            case Kind.AUX_FIVE_RECALL_LAST_STATE:
            case Kind.AUX_SIX_TYPE:
            case Kind.AUX_SIX_POWER_SOURCE:
            case Kind.AUX_SIX_RECALL_LAST_STATE:
                isTelematicResponse = true;
                break;
            case VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT_WL23 :
            case VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_MPH_WL23:
            case VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_KPH_WL23:
                if (isWL23()) {
                    isTelematicResponse = true;
                } else {
                    isTelematicResponse = false;
                }
                break;
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME:
            case VsmServiceInterfaceConstants.Kind.SAFETY_POWER_SIDE_STEP:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_SOUND_HORN_WITH_LOWER:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER:
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_MODE:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_PROX_CHIME:
                if (isDT25()) {
                    isTelematicResponse = true;
                } else {
                    isTelematicResponse = false;
                }
                break;
            default:
                break;
        }
        return isTelematicResponse;
    }

    /**
     * @param kind : Kind constant
     * @return boolean : True if kind is of Telematic type 2
     * @brief This method is to check that if the kind of response is of Telematic type 2
     */
    public boolean isTelematicResponse2(int kind) {
        boolean isTelematicResponse2 = false;
        switch (kind) {
            case VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT:
            case VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK:
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY:
            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING:
            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH:
            case VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE:
            case VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE:
            case VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_FDBK:
            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING:
            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY:
            case VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT:
            case VsmServiceInterfaceConstants.Kind.TSR_ENABLE:
            case VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_STATUS:
            case VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION:
            case VsmServiceInterfaceConstants.Kind.MY_PROFILE_ACK:
            case VsmServiceInterfaceConstants.Kind.POWER_LEVEL:
            case VsmServiceInterfaceConstants.Kind.BACKUP_CAMERA_DELAY:
            case VsmServiceInterfaceConstants.Kind.E_SAVE:
            case VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT:
            case VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE:
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT:
            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION:

                isTelematicResponse2 = true;
                break;
            default:
                break;
        }
        return isTelematicResponse2;
    }

    /**
     * @param kind : Kind constant
     * @return boolean : True if kind is of Telematic type 2
     * @brief This method is to check that if the kind of response is of Telematic type 3
     */
    public boolean isTelematicResponse3(int kind) {
        boolean isTelematicResponse3 = false;
        switch (kind) {
            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK:
            case VsmServiceInterfaceConstants.Kind.UNITS_SPEED:
            case VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT:
            case VsmServiceInterfaceConstants.Kind.BRAKES_HOLD_N_GO:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH:
            case VsmServiceInterfaceConstants.Kind.STEERING_WHEEL_VIBRATION:
            case VsmServiceInterfaceConstants.Kind.SVC_DELAY:
            case VsmServiceInterfaceConstants.Kind.SVC_GUIDELINES:
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION:

                isTelematicResponse3 = true;
                break;
            default:
                break;
        }
        return isTelematicResponse3;
    }


    /**
     * @param kind : Kind constant
     * @return boolean : True if kind is of Telematic type 2
     * @brief This method is to check that if the kind of response is of Telematic type 3
     */
    public boolean isTelematicResponse4(int kind) {
        boolean isTelematicResponse4 = false;
        switch (kind) {
            case Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING:
            case Kind.SAFETY_NEW_SPEED_ZONE_INDICATION:
            case Kind.SAFETY_INTELLIGENT_SPEED_LIMITER:
            case Kind.E_CHARGE_SOC_RANGE:
            case Kind.LIGHT_GREETING_LIGHTS_LEVEL:
            case Kind.LIGHT_HEADLIGHTS_WITH_WIPERS:
                isTelematicResponse4 = true;
                break;
            default:
                break;
        }
        return isTelematicResponse4;
    }

    /**
     * @param kind : Kind constant
     * @return boolean : True if kind is of type Radio_A4.
     * @brief This method is to check that if the kind is of type Radio_A4.
     */
    public boolean isRadioA4(int kind) {
        TraceLog.entryLog();
        boolean isRadioA4 = false;
        switch (kind) {
            case Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE:
            case Kind.CLEAR_TRLR_TPM_SETTINGS:
            case Kind.PROGRAM_SINGLE_TPM:
            case Kind.START_TPM_PROGRAMMING:
            case Kind.STOP_TPM_PROGRAMMING:
            case Kind.SET_TRLR_TPM_PRESS:
            case Kind.PROGRAM_SINGLE_TPM_RESET:
                isRadioA4 = true;
                break;
            default:
                break;
        }
        TraceLog.exitLog();
        return isRadioA4;
    }

    /**
     * @param speed : speed value in Mph
     * @return int : converted vehicle speed value in Kph
     * @brief This method is to convert speed in Mph to Kph
     */
    public static int speedToKph(int speed) {
        return (int) (speed * VsmServiceConstants.SPEED_FACTOR_MPH_TO_KPH);
    }


    /**
     * @param settingId    : Setting Id.
     * @param settingValue : Setting value.
     * @return int : actual value for setting value.
     * @brief Method to return actual data.
     */
    public int getActualValue(int settingId, int settingValue) {
        entryLog();
        int screenSize = VsmServiceManager.getInstance().screenSize();
        int actualValue;
        switch (settingId) {
            case VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING:
                actualValue = getCpuComServicePropertyConstant(settingId, settingValue,
                    VsmServiceInterfaceConstants.Kind.LIGHTS);
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.LIGHTS);
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_ADAPTIVE_FRONT_LIGHTS:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.LIGHTS);
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .SAFETY_AND_ASSISTANCE);
                break;

            case VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_MODE:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .SAFETY_AND_ASSISTANCE);
                break;

            case Kind.ACTIVE_PARK_PROX_CHIME:

                actualValue = getCpuComServicePropertyConstant(
                   settingId, settingValue, VsmServiceInterfaceConstants.Kind
                                .SAFETY_AND_ASSISTANCE);
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.UNITS);
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.LIGHTS);
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.UNITS);
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.LIGHTS);
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .LIGHTS);
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.LIGHTS);
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.LIGHTS);
                break;


            case VsmServiceInterfaceConstants.Kind.PROXIMITY_WU:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.LIGHTS);
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .DOORS_AND_LOCK);
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .DOORS_AND_LOCK);
                break;

            case VsmServiceInterfaceConstants.Kind.UNIT_SET:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.DISPLAY);
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_UNLOCK:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .DOORS_AND_LOCK);
                break;

            case Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .DOORS_AND_LOCK);
                break;

            case VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.MIRRORS);
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .DOORS_AND_LOCK);
                break;

            case VsmServiceInterfaceConstants.Kind.SDW_SETTING:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .SAFETY_AND_ASSISTANCE);
                break;

            case VsmServiceInterfaceConstants.Kind.SDW_CHIME_VOLUME:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .SAFETY_AND_ASSISTANCE);
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .DOORS_AND_LOCK);
                break;

            case VsmServiceInterfaceConstants.Kind.RESET_TRIP_A:

                actualValue = settingValue;
                break;

            case VsmServiceInterfaceConstants.Kind.RESET_TRIP_B:

                actualValue = settingValue;
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .DOORS_AND_LOCK);
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind
                        .DOORS_AND_LOCK);
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.UNITS);
                break;

            case VsmServiceInterfaceConstants.Kind.LANGUAGE:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.LANGUAGE);
                break;

            case VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24:

                TraceLog.log(Log.WARN, "TIMERESET", "settingValue " + settingValue);
                if (!isPNetArchitecture()) {
                    actualValue = getCpuComServicePropertyConstant(
                        settingId, settingValue, VsmServiceInterfaceConstants.Kind.CLOCK_AND_DATE);
                } else {
                    actualValue = settingValue;
                }
                break;

            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE:
                if ((getVehicleModel() == VehicleModel.G_CHEROKEE) || isDT25()) {
                    if (settingValue == VehicleServiceConstants.PamAlertModeWl.WARNING_BRAKE) {
                        actualValue = CpuComServiceConstants.PamAlertMode.SOUND;
                    } else {
                        actualValue = CpuComServiceConstants.PamAlertMode.OFF;
                    }
                } else {
                    if (settingValue == VehicleServiceConstants.PamAlertMode.SOUND) {
                        actualValue = CpuComServiceConstants.PamAlertMode.SOUND;
                    } else {
                        actualValue = CpuComServiceConstants.PamAlertMode.SOUND_DISPLAY;
                    }
                }
                break;

            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME:
                if (screenSize == CommonControlConstants.ScreenSize.TEN_INCH) {
                    actualValue = getCpuComServicePropertyConstant(
                        settingId, settingValue, Kind.PAM_ALERT_FRONT_VOLUME);
                } else {
                    actualValue = settingValue;
                }
                break;

            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME:
                if (screenSize == CommonControlConstants.ScreenSize.TEN_INCH) {
                    actualValue = getCpuComServicePropertyConstant(
                        settingId, settingValue, Kind.PAM_ALERT_REAR_VOLUME);
                } else {
                    actualValue = settingValue;
                }
                break;

            case VsmServiceInterfaceConstants.Kind.CAMERA_DYNAMIC_GRID:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.CAMERA);
                break;

            case VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS:

                actualValue = getCpuComServicePropertyConstant(settingId,
                    settingValue, Kind.EC_MIRROR_STATUS);
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE:

                actualValue = getCpuComServicePropertyConstant(settingId,
                    settingValue, Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE);
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_FILL_ALERT:

                actualValue = getControlsServicePropertyConstant(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_FILL_ALERT);
                break;

            case VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants.Kind.BRAKES);
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants
                        .Kind.DOORS_AND_LOCK);
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants
                        .Kind.DOORS_AND_LOCK);
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants
                        .Kind.LIGHTS);
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants
                        .Kind.LIGHTS);
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_SIGNATURE_LIGHTING:

                actualValue = getCpuComServicePropertyConstant(
                        settingId, settingValue, VsmServiceInterfaceConstants
                                .Kind.LIGHTS);
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH:
                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants
                        .Kind.SAFETY_AND_ASSISTANCE);
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING:
                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants
                        .Kind.SAFETY_AND_ASSISTANCE);
                break;

            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants
                        .Kind.ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY);
                break;


            case VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants
                        .Kind.UNITS);
                break;

            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants
                        .Kind.SAFETY_AND_ASSISTANCE);
                break;

            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants
                        .Kind.SAFETY_AND_ASSISTANCE);
                break;

            case VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT:
                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants
                        .Kind.SEATS_COMFORT);
                break;

            case VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants
                        .Kind.SEATS_COMFORT);
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants
                        .Kind.SAFETY_AND_ASSISTANCE);
                break;

            case Kind.SAFETY_TRAFFIC_SIGN_INFORMATION:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants
                        .Kind.SAFETY_AND_ASSISTANCE);
                break;

            case Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants
                        .Kind.SAFETY_AND_ASSISTANCE);
                break;

            case Kind.BRAKES_BRAKE_SERVICE:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants
                        .Kind.BRAKES);
                break;

            case VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_STATUS:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants
                        .Kind.BRAKES);
                break;

            case VsmServiceInterfaceConstants.Kind.AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_WARNING:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants
                        .Kind.AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_WARNING);
                break;

            case VsmServiceInterfaceConstants.Kind.AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants
                        .Kind.AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY);
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants
                        .Kind.LIGHTS);
                break;

            case Kind.SUSPENSION_SOUND_HORN_WITH_LOWER:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.SUSPENSION);
                break;

            case Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.SUSPENSION);
                break;

            case VsmServiceInterfaceConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.SUSPENSION);
                break;
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_AUXILIARY_MODE:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants
                        .Kind.SUSPENSION);
                break;
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants
                        .Kind.SUSPENSION);
                break;

            case Kind.SUSPENSION_AERO_MODE:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.SUSPENSION);
                break;

            case VsmServiceInterfaceConstants.Kind.SUSPENSION_TIRE_JACK_MODE:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants
                        .Kind.SUSPENSION);
                break;

            case Kind.SUSPENSION_TRANSPORT_MODE:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.SUSPENSION);
                break;

            case Kind.SUSPENSION_WHEEL_ALIGNMENT:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.SUSPENSION);
                break;

            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.SAFETY_AND_ASSISTANCE);
                break;
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants
                        .Kind.SAFETY_AND_ASSISTANCE);
                break;
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants
                        .Kind.SAFETY_AND_ASSISTANCE);
                break;
            case VsmServiceInterfaceConstants.Kind.NIGHT_VISION:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants
                        .Kind.SAFETY_AND_ASSISTANCE);
                break;

            case Kind.LIGHT_HEADLIGHTS_WITH_WIPERS:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.LIGHTS);
                break;

            case Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.KEY_OFF_OPTIONS);
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.DOORS_AND_LOCK);
                break;

            case Kind.DOORS_HANDS_FREE_POWER_SLIDING_DOOR:
            case Kind.DOORS_SLIDING_DOOR_ALERT:

            case VsmServiceInterfaceConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT:
                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.DOORS_AND_LOCK);
                break;

            case Kind.TORQUE_UNIT:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.UNITS);
                break;
            case Kind.HP_UNITS:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.UNITS);
                break;
            case Kind.UNITS_SPEED:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.UNITS);
                break;

            case Kind.RKE_MEMORY_LINK_ENABLE:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.SAFETY_AND_ASSISTANCE);
                break;

            case Kind.PEDESTRIAN_EMERGENCY_BRAKING:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.SAFETY_AND_ASSISTANCE);
                break;

            case Kind.STEER_FEEL:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.SAFETY_AND_ASSISTANCE);
                break;

            case Kind.SAFETY_PADDLE_SHIFTERS:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.SAFETY_AND_ASSISTANCE);
                break;

            case Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.SAFETY_AND_ASSISTANCE);
                break;

            case Kind.SAFETY_POWER_SIDE_STEP:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.SAFETY_AND_ASSISTANCE);
                break;

            case Kind.MIRROR_AUTO_FOLD:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.MIRRORS);
                break;

            case Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.MIRRORS);
                break;

            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.KEY_OFF_OPTIONS);
                break;
            case Kind.EASY_EXIT_D:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.SEATS_COMFORT);
                break;

            case Kind.POWER_LEVEL:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.SAFETY_AND_ASSISTANCE);
                break;

            case Kind.E_CHARGE_SOC_RANGE:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.DOORS_AND_LOCK);
                break;

            case Kind.LIGHT_GREETING_LIGHTS_LEVEL:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.LIGHTS);
                break;

            case Kind.UNITS_EV_CONSUMPTION:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.UNITS);
                break;

            case Kind.STEERING_WHEEL_VIBRATION:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.SAFETY_AND_ASSISTANCE);
                break;

            case Kind.SAFETY_NEW_SPEED_ZONE_INDICATION:
                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.SAFETY_AND_ASSISTANCE);
                break;
            case Kind.DISPLAY_PHONE_REPETITION:
                actualValue = getCpuComPhoneRepetitionValue(settingId, settingValue);
                break;
            case Kind.NAVIGATION_REPETITION:
                actualValue = getCpuComNavRepetitionValue(settingId, settingValue);
                break;
            case Kind.DISPLAY_AUTOSHOW_OFF_ROAD:
                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.DISPLAY);
                break;

            case Kind.TRAILER_SETTING_CURRENT_TRAILER:
                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.TRAILER_MAIN_SETTING);
                break;

            case Kind.TRAILER_SETTING_TRAILER_NAME:
                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.TRAILER_MAIN_SETTING);
                break;

            case Kind.NUMBER_OF_TIRES:
                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.TRAILER_MAIN_SETTING);
                break;

            case Kind.SAFETY_HILL_START_ASSIST:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants
                        .Kind.SAFETY_AND_ASSISTANCE);
                break;


            case Kind.TIRE_FILL_ALERT:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.SAFETY_AND_ASSISTANCE);
                break;

            case VsmServiceInterfaceConstants.Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.KEY_SENSE);
                break;

            case VsmServiceInterfaceConstants.Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, Kind.KEY_SENSE);
                break;

            case VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue,
                    Kind.KEY_SENSE);
                break;

            case VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_WARNING:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue,
                    Kind.KEY_SENSE);
                break;

            case VsmServiceInterfaceConstants.Kind.KEYSENSE_BLIND_SPOT_ALERT:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue,
                    Kind.KEY_SENSE);
                break;
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue,
                    Kind.KEY_SENSE);
                break;
            case VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT:

                actualValue = getCpuComServicePropertyConstant(settingId, settingValue,
                    Kind.SAFETY_AND_ASSISTANCE);
                break;
            case Kind.REAR_SEAT_ALERT:

                actualValue = getCpuComServicePropertyConstant(
                    settingId, settingValue, VsmServiceInterfaceConstants
                        .Kind.SAFETY_AND_ASSISTANCE);
                break;
            case Kind.REAR_SEAT_ALERT_WL23:
                actualValue = getCpuComServicePropertyConstant(
                        settingId, settingValue, VsmServiceInterfaceConstants
                                .Kind.SAFETY_AND_ASSISTANCE);
                break;

            case Kind.SUSPENSION_DEFAULT_RIDE_HEIGHT:
                actualValue = getCpuComServicePropertyConstant(
                        settingId, settingValue, Kind.SUSPENSION);
                break;

            case Kind.AUX_ONE_TYPE:
            case Kind.AUX_ONE_POWER_SOURCE:
            case Kind.AUX_ONE_RECALL_LAST_STATE:
            case Kind.AUX_TWO_TYPE:
            case Kind.AUX_TWO_POWER_SOURCE:
            case Kind.AUX_TWO_RECALL_LAST_STATE:
            case Kind.AUX_THREE_TYPE:
            case Kind.AUX_THREE_POWER_SOURCE:
            case Kind.AUX_THREE_RECALL_LAST_STATE:
            case Kind.AUX_FOUR_TYPE:
            case Kind.AUX_FOUR_POWER_SOURCE:
            case Kind.AUX_FOUR_RECALL_LAST_STATE:
            case Kind.AUX_FIVE_TYPE:
            case Kind.AUX_FIVE_POWER_SOURCE:
            case Kind.AUX_FIVE_RECALL_LAST_STATE:
            case Kind.AUX_SIX_TYPE:
            case Kind.AUX_SIX_POWER_SOURCE:
            case Kind.AUX_SIX_RECALL_LAST_STATE:
                actualValue = getCpuComServicePropertyConstant(
                        settingId, settingValue, Kind.AUX_SWITCHES);
                break;

            default:
                actualValue = settingValue;
                break;

        }

        exitLog();
        return actualValue;
    }

    /**
     * @param settingId    : setting id.
     * @param settingValue : property value.
     * @return byte : byte value as per setting id
     * @brief Method to get the cpucom service property constant for PhoneRepetition  feature.
     */
    private byte getCpuComPhoneRepetitionValue(int settingId, int settingValue) {

        entryLog();
        byte value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
        switch (settingId) {
            case VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION:
                if (settingValue == VsmServiceConstants.INITIAL_VALUE_ONE) {
                    value = CpuComServiceConstants.PhoneRepetition.ON;
                } else if (settingValue == VsmServiceConstants.INITIAL_VALUE) {
                    value = CpuComServiceConstants.PhoneRepetition.OFF;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "DISPLAY_PHONE_REPETITION VALUE :" + settingValue);
                }
                break;
            default:
                value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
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
        byte value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
        switch (settingId) {
            case VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION:
                if (settingValue == VsmServiceConstants.INITIAL_VALUE_ONE) {
                    value = CpuComServiceConstants.NavRepetition.ON;
                } else if (settingValue == VsmServiceConstants.INITIAL_VALUE) {
                    value = CpuComServiceConstants.NavRepetition.OFF;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "NAVIGATION_REPETITION VALUE :" + settingValue);
                }
                break;
            default:
                value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
                break;
        }
        exitLog();
        return value;
    }


    /**
     * @return : featureMap.
     * @brief Method to get map with all features associate with available vehicle models.
     */
    public HashMap<Integer, ArrayList<Integer>> featuresMapWithVehicleModels() {
        HashMap<Integer, ArrayList<Integer>> featuresMap = new HashMap<>();
        featuresMap.put(Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED, new ArrayList<>());
        featuresMap.put(Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE, new ArrayList<>());
        featuresMap.put(Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT, new ArrayList<>());
        featuresMap.put(Kind.SAFETY_INTELLIGENT_SPEED_LIMITER,
                new ArrayList<>(Arrays.asList(VehicleModel.G_CHEROKEE)));
        featuresMap.put(Kind.SDW_CHIME_VOLUME, new ArrayList<>());
        featuresMap.put(Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT, new ArrayList<>());
        featuresMap.put(Kind.SAFETY_ELECTRIC_POWER_STEERING_DEFAULT, new ArrayList<>());
        featuresMap.put(Kind.SAFETY_POWER_SIDE_STEP, new ArrayList<>());
        featuresMap.put(Kind.KEY_SENSE,
                new ArrayList<>(Arrays.asList(VehicleModel.RU)));
        featuresMap.put(Kind.PROXIMITY_WU, new ArrayList<>(Arrays.asList(VehicleModel.G_CHEROKEE)));
        featuresMap.put(Kind.LIGHT_GREETING_LIGHTS, new ArrayList<>());
        featuresMap.put(Kind.LIGHT_STEERING_DIRECTED_LIGHTS, new ArrayList<>());
        featuresMap.put(Kind.LIGHT_HEADLIGHT_DIP, new ArrayList<>());
        featuresMap.put(Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR, new ArrayList<>());
        featuresMap.put(Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS, new ArrayList<>());
        featuresMap.put(Kind.LIGHT_SIGNATURE_LIGHTING,
                new ArrayList<>(Arrays.asList(VehicleModel.RU)));
        featuresMap.put(Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK, new ArrayList<>());
        featuresMap.put(Kind.DOORS_FIRST_PRESS_OF_KEY_FOB_UNLOCKS, new ArrayList<>());
        featuresMap.put(Kind.DOORS_PERSONAL_SETTINGS_LINKED_TO_KEY_FOB, new ArrayList<>());
        featuresMap.put(Kind.DOORS_SLIDING_DOOR_ALERT, new ArrayList<>());
        featuresMap.put(Kind.DOORS_FLASH_LIGHTS_WITH_SLIDING_DOOR, new ArrayList<>());
        featuresMap.put(Kind.DOORS_HANDS_FREE_POWER_SLIDING_DOOR, new ArrayList<>());

        featuresMap.put(Kind.DOORS_PASSIVE_ENTRY_UNLOCK, new ArrayList<>(VehicleModel.D_UV));
        featuresMap.put(Kind.KEY_OFF_OPTIONS_DOORS_ON_KEY_OFF_POWER_DELAY,
                new ArrayList<>());
        featuresMap.put(Kind.KEY_OFF_OPTIONS_DOORS_OFF_KEY_OFF_POWER_DELAY,
                new ArrayList<>());
        featuresMap.put(Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY,
                new ArrayList<>(Arrays.asList(VehicleModel.BEV, VehicleModel.COMPASS,
                        VehicleModel.DUCATO, VehicleModel.RENEGADE,
                        VehicleModel.TIPO, VehicleModel.TORO_MCA, VehicleModel.D_UV,
                        VehicleModel.B_UV, VehicleModel.PROMASTER, VehicleModel.FASTBACK)));
        featuresMap.put(Kind.KEY_OFF_OPTIONS_AUTO_ENTRY_EXIT_SUSPENSION,
                new ArrayList<>(Arrays.asList(VehicleModel.G_CHEROKEE, VehicleModel.DT)));
        featuresMap.put(Kind.SUSPENSION_SOUND_HORN_WITH_LOWER, new ArrayList<>());
        featuresMap.put(Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER, new ArrayList<>());
        featuresMap.put(Kind.SUSPENSION_TRANSPORT_MODE, new ArrayList<>());
        featuresMap.put(Kind.SUSPENSION_WHEEL_ALIGNMENT, new ArrayList<>());
        featuresMap.put(Kind.SUSPENSION_AERO_MODE, new ArrayList<>());
        featuresMap.put(Kind.AUTOMATIC_EMERGENCY_BRAKING_ACTIVE_BRAKING,
                new ArrayList<>(Arrays.asList(VehicleModel.G_CHEROKEE, VehicleModel.DT)));
        featuresMap.put(Kind.AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_WARNING, new ArrayList<>());
        featuresMap.put(Kind.AUTOMATIC_EMERGENCY_FORWORD_COLLISION_WARNING_ACTIVE_BREAKING, new ArrayList<>());
        featuresMap.put(Kind.SEAT_BELT_PULL, new ArrayList<>());
        featuresMap.put(Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
                new ArrayList<>(Arrays.asList(VehicleModel.G_CHEROKEE, VehicleModel.D_UV,
                        VehicleModel.DT)));
        featuresMap.put(Kind.ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY,
                new ArrayList<>(Arrays.asList(VehicleModel.G_CHEROKEE, VehicleModel.DT)));
        featuresMap.put(Kind.STEERING_WHEEL_VIBRATION,
                new ArrayList<>(Arrays.asList(VehicleModel.G_CHEROKEE)));
        featuresMap.put(Kind.DNA_MESSAGE, new ArrayList<>());
        featuresMap.put(Kind.VIDEO_BUTTON_PLAYBACK, new ArrayList<>());
        featuresMap.put(Kind.UNITS,
                new ArrayList<>(Arrays.asList(VehicleModel.G_CHEROKEE, VehicleModel.COMPASS,
                        VehicleModel.BEV, VehicleModel.TIPO, VehicleModel.PROMASTER, VehicleModel.TORO_MCA,
                        VehicleModel.RENEGADE, VehicleModel.D_UV, VehicleModel.B_UV,
                        VehicleModel.FASTBACK, VehicleModel.DUCATO, VehicleModel.DT)));
        featuresMap.put(Kind.MY_PROFILE_MORE_OPTIONS,
                new ArrayList<>(Arrays.asList(VehicleModel.G_CHEROKEE, VehicleModel.BEV,
                        VehicleModel.DT)));
        featuresMap.put(Kind.SAFETY_AUTOMATIC_EMERGENCY_BRAKING,
                new ArrayList<>(Arrays.asList(VehicleModel.G_CHEROKEE, VehicleModel.BEV,
                        VehicleModel.RENEGADE, VehicleModel.TORO_MCA, VehicleModel.COMPASS)));
        featuresMap.put(Kind.HIGHWAY_ASSIST,
                new ArrayList<>(Arrays.asList(VehicleModel.G_CHEROKEE, VehicleModel.COMPASS)));
        featuresMap.put(Kind.SAFETY_LANE_SENSE,
                new ArrayList<>(Arrays.asList(VehicleModel.G_CHEROKEE, VehicleModel.BEV, VehicleModel.DT)));
        featuresMap.put(Kind.KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING, new ArrayList<>());
        featuresMap.put(Kind.BRAKES_BRAKE_SERVICE,
                new ArrayList<>(Arrays.asList(VehicleModel.G_CHEROKEE, VehicleModel.D_UV, VehicleModel.BEV,
                        VehicleModel.DT)));
        featuresMap.put(Kind.TRAILER_MAIN_SETTING,
                new ArrayList<>(Arrays.asList(VehicleModel.HDCC, VehicleModel.DT, VehicleModel.DS)));
        featuresMap.put(Kind.SAFETY_POST_COLLISION_BRAKING, new ArrayList<>());
        featuresMap.put(Kind.PEDESTRIAN_EMERGENCY_BRAKING, new ArrayList<>());
        featuresMap.put(Kind.REAR_SEAT_ALERT, new ArrayList<>(Arrays.asList(VehicleModel.DT,
                VehicleModel.HDCC)));
        int modelYear = getModelYear();
        if (modelYear >= VsmServiceInterfaceConstants.ModelYear.TWENTYTHREE) {
            featuresMap.put(Kind.REAR_SEAT_ALERT_WL23, new ArrayList<>(Arrays.asList(VehicleModel.G_CHEROKEE)));
            featuresMap.put(Kind.TRAFFIC_SIGN_ASSIST_OFFSET_WL23,
                    new ArrayList<>(Arrays.asList(VehicleModel.G_CHEROKEE)));
        }
        return featuresMap;
    }


    /**
     * @param countryCode : Current Selected Country code.
     * @return boolean : status of country matched.
     * @brief Method to identify the current selected country is matched in list.
     */
    public boolean checkCountryCode(int countryCode) {
        boolean isMatched;
        switch (countryCode) {
            case VsmServiceInterfaceConstants.CountryCode.UNITED_STATES_OF_AMERICA:
                isMatched = true;
                break;
            case VsmServiceInterfaceConstants.CountryCode.GRENADA:
                isMatched = true;
                break;
            case VsmServiceInterfaceConstants.CountryCode.BURMA:
                isMatched = true;
                break;
            case VsmServiceInterfaceConstants.CountryCode.MEXICO:
                isMatched = true;
                break;
            case VsmServiceInterfaceConstants.CountryCode.CANADA:
                isMatched = true;
                break;
            case VsmServiceInterfaceConstants.CountryCode.PUERTO_RICO:
                isMatched = true;
                break;
            case VsmServiceInterfaceConstants.CountryCode.LIBERIA:
                isMatched = true;
                break;
            default:
                isMatched = false;
                break;
        }
        return isMatched;
    }

    /**
     * @brief Method to get th country code for Fuel consumption
     */
    public boolean isCountryCodeAvaliable() {
        boolean isCountryCodeAvailable = false;
        int countryCodeValue = mPropertyValueMap.get(
            VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE);
        if (countryCodeValue == VsmServiceInterfaceConstants.CountryCode.ARGENTINA
            || countryCodeValue == VsmServiceInterfaceConstants.CountryCode.BOLIVIA
            || countryCodeValue == VsmServiceInterfaceConstants.CountryCode.BRAZIL
            || countryCodeValue == VsmServiceInterfaceConstants.CountryCode.CHILE
            || countryCodeValue == VsmServiceInterfaceConstants.CountryCode.COLOMBIA
            || countryCodeValue == VsmServiceInterfaceConstants.CountryCode.COSTA_RICA
            || countryCodeValue == VsmServiceInterfaceConstants.CountryCode.DOMINICAN_REPUBLIC
            || countryCodeValue == VsmServiceInterfaceConstants.CountryCode.ECUADOR
            || countryCodeValue == VsmServiceInterfaceConstants.CountryCode.EL_SALVADOR
            || countryCodeValue == VsmServiceInterfaceConstants.CountryCode.GUATEMALA
            || countryCodeValue == VsmServiceInterfaceConstants.CountryCode.HAITI
            || countryCodeValue == VsmServiceInterfaceConstants.CountryCode.HONDURAS
            || countryCodeValue == VsmServiceInterfaceConstants.CountryCode.NICARAGUA
            || countryCodeValue == VsmServiceInterfaceConstants.CountryCode.PANAMA
            || countryCodeValue == VsmServiceInterfaceConstants.CountryCode.PARAGUAY
            || countryCodeValue == VsmServiceInterfaceConstants.CountryCode.PERU
            || countryCodeValue == VsmServiceInterfaceConstants.CountryCode.URUGUAY
            || countryCodeValue == VsmServiceInterfaceConstants.CountryCode.VENEZUELA) {
            isCountryCodeAvailable = true;

        } else {
            isCountryCodeAvailable = false;
        }
        return isCountryCodeAvailable;
    }

    /**
     * @brief Method to get th country code for Fuel consumption
     */
    public boolean isCountryCodeAvaliable(int countrycode) {
        boolean isCountryCodeAvailable = false;

        if (countrycode == VsmServiceInterfaceConstants.CountryCode.ARGENTINA
            || countrycode == VsmServiceInterfaceConstants.CountryCode.BOLIVIA
            || countrycode == VsmServiceInterfaceConstants.CountryCode.BRAZIL
            || countrycode == VsmServiceInterfaceConstants.CountryCode.CHILE
            || countrycode == VsmServiceInterfaceConstants.CountryCode.COLOMBIA
            || countrycode == VsmServiceInterfaceConstants.CountryCode.COSTA_RICA
            || countrycode == VsmServiceInterfaceConstants.CountryCode.DOMINICAN_REPUBLIC
            || countrycode == VsmServiceInterfaceConstants.CountryCode.ECUADOR
            || countrycode == VsmServiceInterfaceConstants.CountryCode.EL_SALVADOR
            || countrycode == VsmServiceInterfaceConstants.CountryCode.GUATEMALA
            || countrycode == VsmServiceInterfaceConstants.CountryCode.HAITI
            || countrycode == VsmServiceInterfaceConstants.CountryCode.HONDURAS
            || countrycode == VsmServiceInterfaceConstants.CountryCode.NICARAGUA
            || countrycode == VsmServiceInterfaceConstants.CountryCode.PANAMA
            || countrycode == VsmServiceInterfaceConstants.CountryCode.PARAGUAY
            || countrycode == VsmServiceInterfaceConstants.CountryCode.PERU
            || countrycode == VsmServiceInterfaceConstants.CountryCode.URUGUAY
            || countrycode == VsmServiceInterfaceConstants.CountryCode.VENEZUELA) {
            isCountryCodeAvailable = true;

        } else {
            isCountryCodeAvailable = false;
        }
        return isCountryCodeAvailable;
    }


    /**
     * @brief Method to set default based on market Area and vehicle Model
     */
    public void setDefaultValue() {
        mMarketValue = mPropertyValueMap.get(VsmServiceInterfaceConstants
            .Kind.PROXI_MARKET_AREA);
        int laneSenseWarningValue = mPropertyValueMap.get(
            VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING);
        int laneSenseStrengthValue = mPropertyValueMap.get(
            VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH);
        setMarketDefaultValues(); //will set default values based on market
        setPoliceDefaultValue();
        int vehicleModel = getVehicleModel();
        int modelYear = getModelYear();
        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
            "MARKET_VALUE :" + mMarketValue);
        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
            "VEHICLE_MODEL :" + vehicleModel);

        switch (vehicleModel) {
            case VehicleModel.RENEGADE:
                if (modelYear >= VsmServiceInterfaceConstants.ModelYear.TWENTYTWO) {
                    PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                        .SDW_SETTING, VehicleServiceConstants.SdwId.OFF);
                    PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                        .Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING, VehicleServiceConstants
                        .AmbientLightingLevelId.LEVEL_4);
                    PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                        .Kind.BRAKES_AUTO_PARK_BRAKE, VehicleServiceConstants.AutoParkBrake.ON);
                    PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                        .MIRROR_AUTO_FOLD, VehicleServiceConstants.AutoFoldMirrorJCompass
                        .FULL_AUTOMATED);
                    PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                        .SAFETY_TRAFFIC_SIGN_ASSIST_WARNING, VehicleServiceConstants
                        .TrafficSignWarn.VISUAL_CHIME);
                    PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                            .SAFETY_TRAFFIC_SIGN_INFORMATION,
                        VehicleServiceConstants.TrafficSignAssistId.ON);
                    PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                        .DROWSY_DRIVER_ALERT, VehicleServiceConstants.DrowsyAlert.ON);
                    PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                        .BRAKES_BRAKE_SERVICE, VehicleServiceConstants
                        .INITIAL_VALUE_ONE);
                    switch (laneSenseWarningValue) {
                        case VsmServiceInterfaceConstants.HalfTorqueSensibility.LEVEL_THREE:
                            PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                                .SAFETY_LANE_SENSE_WARNING, VehicleServiceConstants.LdwSensibilityId.EARLY);
                            break;
                        case VsmServiceInterfaceConstants.HalfTorqueSensibility.LEVEL_TWO:
                            PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                                .SAFETY_LANE_SENSE_WARNING, VehicleServiceConstants.LdwSensibilityId.MEDIUM);
                            break;
                        default:
                            break;
                    }
                    switch (laneSenseStrengthValue) {
                        case VsmServiceInterfaceConstants.HalfHmiSensibility.LEVEL_THREE:
                            PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                                .SAFETY_LANE_SENSE_STRENGTH, VehicleServiceConstants.LdwIntensityId.HIGH);
                            break;
                        case VsmServiceInterfaceConstants.HalfHmiSensibility.LEVEL_TWO:
                            PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                                .SAFETY_LANE_SENSE_STRENGTH, VehicleServiceConstants.LdwIntensityId.MEDIUM);
                            break;
                        default:
                            break;
                    }
                    if (isPoliceVehicle()) {
                        PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                            .Kind.LIGHT_HEADLIGHT_OFF_DELAY, VehicleServiceConstants.HeadlightsOffDelayId
                            .ZERO_SEC);
                        PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                            .Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK, VehicleServiceConstants
                            .SoundHornLockUnlockId.OFF);

                    } else {
                        PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                            .Kind.LIGHT_HEADLIGHT_OFF_DELAY, VehicleServiceConstants.HeadlightsOffDelayId
                            .SIXTY_SEC);
                        PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                            .Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK, VehicleServiceConstants
                            .SoundHornLockUnlockId.ON);

                    }
                    switch (mMarketValue) {
                        case VsmServiceInterfaceConstants.MarketAreaProxy.EMEA:
                        case VsmServiceInterfaceConstants.MarketAreaProxy.LATAM:
                        case VsmServiceInterfaceConstants.MarketAreaProxy.APAC:
                            PropertyValueConstant.getInstance().setDefaultValue(
                                Kind.SAFETY_BLIND_SPOT_ALERT, VehicleServiceConstants.BsdEnableId
                                    .ENABLE_LED_CHIME);
                            break;
                        case VsmServiceInterfaceConstants.MarketAreaProxy.NAFTA:
                            PropertyValueConstant.getInstance().setDefaultValue(
                                Kind.SAFETY_BLIND_SPOT_ALERT, VehicleServiceConstants.BsdEnableId
                                    .ENABLE_LED);
                            break;
                        default:
                            break;
                    }


                } else {
                    PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                        .Kind.LIGHT_AUTO_DIM_HIGH_BEAMS, VehicleServiceConstants
                        .AutoHighBeamEnableId.ENABLE);
                    if (isPoliceVehicle()) {
                        PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                            .Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK, VehicleServiceConstants
                            .SoundHornLockUnlockId.OFF);
                        PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                            .Kind.DOORS_SOUND_HORN_WITH_REMOTE_START, VehicleServiceConstants
                            .SoundHornRemoteStartId.OFF);
                    } else {
                        PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                            .Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK, VehicleServiceConstants
                            .SoundHornLockUnlockId.ON);
                        PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                            .Kind.DOORS_SOUND_HORN_WITH_REMOTE_START, VehicleServiceConstants
                            .SoundHornRemoteStartId.ON);
                    }
                    PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                        .Kind.DOORS_REMOTE_DOOR_UNLOCK, VehicleServiceConstants
                        .RemoteDoorUnlockId.ALL);
                    PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                        .Kind.DOORS_AUTO_DOOR_LOCKS, VehicleServiceConstants.INITIAL_VALUE_ONE);
                    PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                        .Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING, VehicleServiceConstants
                        .AmbientLightingLevelId.LEVEL_4);
                    PropertyValueConstant.getInstance().setDefaultValue(Kind
                        .SAFETY_CHIME_VOLUME, VehicleServiceConstants.SdwChimeVolumeId.MEDIUM);
                    switch (mMarketValue) {
                        case VsmServiceInterfaceConstants.MarketAreaProxy.EMEA:
                            PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                                .SAFETY_LANE_SENSE_WARNING, VehicleServiceConstants.LdwSensibilityId.LATE);
                            PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                                .SAFETY_LANE_SENSE_STRENGTH, VehicleServiceConstants.LdwIntensityId.LOW);
                            break;
                        case VsmServiceInterfaceConstants.MarketAreaProxy.NAFTA:
                        case VsmServiceInterfaceConstants.MarketAreaProxy.LATAM:
                        case VsmServiceInterfaceConstants.MarketAreaProxy.APAC:
                            PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                                .SAFETY_LANE_SENSE_WARNING, VehicleServiceConstants.LdwSensibilityId.MEDIUM);
                            PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                                .SAFETY_LANE_SENSE_STRENGTH, VehicleServiceConstants.LdwIntensityId.MEDIUM);
                            break;
                        default:
                            break;
                    }
                }
                break;
            case VehicleModel.BEV:
                if (isPoliceVehicle()) {
                    PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                        .Kind.DOORS_SOUND_HORN_WITH_REMOTE_START, VehicleServiceConstants
                        .SoundHornRemoteStartId.OFF);
                } else {
                    PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                        .Kind.DOORS_SOUND_HORN_WITH_REMOTE_START, VehicleServiceConstants
                        .SoundHornRemoteStartId.ON);
                }
                switch (mMarketValue) {
                    case VsmServiceInterfaceConstants.MarketAreaProxy.EMEA:
                    case VsmServiceInterfaceConstants.MarketAreaProxy.APAC:
                    case VsmServiceInterfaceConstants.MarketAreaProxy.LATAM:
                        PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                            .SAFETY_LANE_SENSE_WARNING, VehicleServiceConstants.LdwSensibilityId.LATE);
                        PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                            .SAFETY_LANE_SENSE_STRENGTH, VehicleServiceConstants.LdwIntensityId.LOW);
                        break;
                    case VsmServiceInterfaceConstants.MarketAreaProxy.NAFTA:
                        PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                            .SAFETY_LANE_SENSE_WARNING, VehicleServiceConstants.LdwSensibilityId.MEDIUM);
                        PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                            .SAFETY_LANE_SENSE_STRENGTH, VehicleServiceConstants.LdwIntensityId.MEDIUM);
                        break;
                    default:
                        break;
                }
                break;
            case VehicleModel.DUCATO:
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                    .SDW_SETTING, VehicleServiceConstants.SdwId.OFF);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.LIGHT_AUTO_DIM_HIGH_BEAMS, VehicleServiceConstants
                    .AutoHighBeamEnableId.NOT_ENABLE);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT, VehicleServiceConstants
                    .TrailerLengthforBlindSpotAlert.AUTO);
                switch (mMarketValue) {
                    case VsmServiceInterfaceConstants.MarketAreaProxy.EMEA:
                    case VsmServiceInterfaceConstants.MarketAreaProxy.APAC:
                    case VsmServiceInterfaceConstants.MarketAreaProxy.LATAM:
                        PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                            .SAFETY_LANE_SENSE_WARNING, VehicleServiceConstants.LdwSensibilityId.LATE);
                        PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                            .SAFETY_LANE_SENSE_STRENGTH, VehicleServiceConstants.LdwIntensityId.LOW);
                        //for ducato and non nafta set default value as 1 means warning&brake
                        PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                                .FORWARD_COLLISION_WARNING,
                            VehicleServiceConstants.ForwardCollisionWarningId.AUDIO_OR_BREAK);
                        break;
                    case VsmServiceInterfaceConstants.MarketAreaProxy.NAFTA:
                        PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                            .SAFETY_LANE_SENSE_WARNING, VehicleServiceConstants.LdwSensibilityId.MEDIUM);
                        PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                            .SAFETY_LANE_SENSE_STRENGTH, VehicleServiceConstants.LdwIntensityId.MEDIUM);
                        break;
                    default:
                        break;
                }
                break;
            case VehicleModel.TORO_MCA:
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.LIGHT_AUTO_DIM_HIGH_BEAMS, VehicleServiceConstants
                    .AutoHighBeamEnableId.ENABLE);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                        .Kind.WELCOME_ONBOARD_SOUND, VehicleServiceConstants.INITIAL_VALUE);
                break;
            case VehicleModel.TIPO:
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                    .LIGHT_GREETING_LIGHTS, VehicleServiceConstants.GreetingLightsEnableId
                    .TRUE);
                switch (mMarketValue) {
                    case VsmServiceInterfaceConstants.MarketAreaProxy.EMEA:
                        PropertyValueConstant.getInstance().setDefaultValue(
                            Kind.SAFETY_BLIND_SPOT_ALERT, VehicleServiceConstants.BsdEnableId
                                .ENABLE_LED_CHIME);
                        break;
                    default:
                        break;
                }
                break;
            case VehicleModel.B_UV:
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                        .Kind.WELCOME_ONBOARD_SOUND, VehicleServiceConstants.INITIAL_VALUE);
                PropertyValueConstant.getInstance().setDefaultValue(Kind.MIRROR_RAIN_SENSOR, CpuComServiceConstants
                        .RainSensorSensibility.AUTO_1);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                        .Kind.LIGHT_AUTO_DIM_HIGH_BEAMS, VehicleServiceConstants
                        .AutoHighBeamEnableId.ENABLE);
                PropertyValueConstant.getInstance().setDefaultValue(Kind.GEOLOCATION, VehicleServiceConstants
                        .Geolocation.ON);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                        .Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING, VehicleServiceConstants
                        .AmbientLightingLevelId.LEVEL_4);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                        .SAFETY_LANE_SENSE_WARNING, VehicleServiceConstants.LdwSensibilityId.MEDIUM);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                        .Kind.DOORS_REMOTE_DOOR_UNLOCK, VehicleServiceConstants
                        .RemoteDoorUnlockId.ALL);
                break;
            case VehicleModel.FASTBACK:
                PropertyValueConstant.getInstance().setDefaultValue(Kind.MIRROR_RAIN_SENSOR, CpuComServiceConstants
                    .RainSensorSensibility.AUTO_1);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.LIGHT_AUTO_DIM_HIGH_BEAMS, VehicleServiceConstants
                    .AutoHighBeamEnableId.ENABLE);
                PropertyValueConstant.getInstance().setDefaultValue(Kind.GEOLOCATION, VehicleServiceConstants
                    .Geolocation.ON);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING, VehicleServiceConstants
                    .AmbientLightingLevelId.LEVEL_4);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                    .SAFETY_LANE_SENSE_WARNING, VehicleServiceConstants.LdwSensibilityId.MEDIUM);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.DOORS_REMOTE_DOOR_UNLOCK, VehicleServiceConstants
                    .RemoteDoorUnlockId.ALL);
                break;

            case VehicleModel.D_UV:
                int countryCode1 = mPropertyValueMap.get(
                    VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE);
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                    "MARKET_VALUE : " + mMarketValue + " COUNTRY_CODE : " + countryCode1
                        + " VEHICLE_MODEL : " + vehicleModel);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.NAVIGATION_REPETITION, VehicleServiceConstants.INITIAL_VALUE_ONE);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE, VehicleServiceConstants
                    .HandsFreeLiftGate.ON);
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                    "DOORS_HANDS_FREE_POWER_LIFT_GATE_UTIL : ");
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.DOORS_AUTO_DOOR_LOCKS, VehicleServiceConstants.INITIAL_VALUE_ONE);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.BRAKES_AUTO_PARK_BRAKE, VehicleServiceConstants.AutoParkBrake.ON);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.LIGHT_AUTO_DIM_HIGH_BEAMS, VehicleServiceConstants
                    .AutoHighBeamEnableId.ENABLE);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING, VehicleServiceConstants
                    .AmbientLightingLevelId.LEVEL_4);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK, VehicleServiceConstants
                    .SoundHornLockUnlockId.ON);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                    .MIRROR_AUTO_FOLD, VehicleServiceConstants.AutoFoldMirrorJCompass
                    .FULL_AUTOMATED);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                    .ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT, VehicleServiceConstants
                    .LaneManagement.VIB_STEER_ASST);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                    .ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH, VehicleServiceConstants
                    .LaneManagementStrength.MEDIUM);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                    .SAFETY_NEW_SPEED_ZONE_INDICATION, VehicleServiceConstants
                    .NewSpeedIndication.VISUAL_CHIME);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                    .SAFETY_TRAFFIC_SIGN_ASSIST_WARNING, VehicleServiceConstants
                    .TrafficSignWarn.VISUAL_CHIME);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                    .BRAKES_BRAKE_SERVICE, VehicleServiceConstants
                    .INITIAL_VALUE_ONE);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                    .MIRROR_RAIN_SENSOR, VehicleServiceConstants.RainSensorLevelId
                    .ENABLE);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                    .SDW_SETTING, VehicleServiceConstants.SdwId.OFF);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                    .DROWSY_DRIVER_ALERT, VehicleServiceConstants.DrowsyAlert.ON);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                    .PED_EM_BREAK_WARN_ACT, VehicleServiceConstants.PedestrianEmgBreaking.ON);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                        .SAFETY_TRAFFIC_SIGN_INFORMATION,
                    VehicleServiceConstants.TrafficSignAssistId.ON);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.DOORS_REMOTE_DOOR_UNLOCK, VehicleServiceConstants
                    .RemoteDoorUnlockId.ALL);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                    .SAFETY_SIDE_DISTANCE_WARNING, VehicleServiceConstants.SdwId.OFF);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                    .SDW_CHIME_VOLUME, VehicleServiceConstants.SdwChimeVolumeId.MEDIUM);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                    .LIGHT_HEADLIGHT_SENSITIVITY, VehicleServiceConstants
                    .ExternalLightSensorLevelId.LEVEL_2);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING, VehicleServiceConstants
                    .AmbientLightingLevelId.LEVEL_4);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                    .SAFETY_LANE_SENSE_WARNING, VehicleServiceConstants.LdwSensibilityId.MEDIUM);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                    .SAFETY_LANE_SENSE_STRENGTH, VehicleServiceConstants.LdwIntensityId.MEDIUM);

                if (isPoliceVehicle()) {
                    PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                        .Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK, VehicleServiceConstants
                        .SoundHornLockUnlockId.OFF);
                    PropertyValueConstant.getInstance().setDefaultValue(
                        Kind.LIGHT_HEADLIGHT_OFF_DELAY, VehicleServiceConstants.HeadlightIllumination
                            .ZERO_SEC);
                } else {
                    PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                        .Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK, VehicleServiceConstants
                        .SoundHornLockUnlockId.ON);
                    PropertyValueConstant.getInstance().setDefaultValue(
                        Kind.LIGHT_HEADLIGHT_OFF_DELAY, VehicleServiceConstants.HeadlightIllumination
                            .THIRTY_SEC);
                }

                switch (mMarketValue) {
                    case VsmServiceInterfaceConstants.MarketAreaProxy.EMEA:
                        PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                            .Kind.DOORS_AUTO_DOOR_LOCKS, VehicleServiceConstants.INITIAL_VALUE_ONE);
                        break;
                    case VsmServiceInterfaceConstants.MarketAreaProxy.LATAM:
                        PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                            .Kind.DOORS_AUTO_DOOR_LOCKS, VehicleServiceConstants.INITIAL_VALUE_ONE);
                        break;
                    case VsmServiceInterfaceConstants.MarketAreaProxy.APAC:
                        PropertyValueConstant.getInstance().setDefaultValue(
                            Kind.SAFETY_BLIND_SPOT_ALERT, VehicleServiceConstants.BsdEnableId
                                .ENABLE_LED_CHIME);
                        PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                            .Kind.DOORS_AUTO_DOOR_LOCKS, VehicleServiceConstants.INITIAL_VALUE_ONE);
                        break;

                    case VsmServiceInterfaceConstants.MarketAreaProxy.NAFTA:
                        PropertyValueConstant.getInstance().setDefaultValue(
                            Kind.SAFETY_BLIND_SPOT_ALERT, VehicleServiceConstants.BsdEnableId
                                .ENABLE_LED);
                        PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                            .Kind.DOORS_AUTO_DOOR_LOCKS, VehicleServiceConstants.INITIAL_VALUE_ONE);
                        break;
                    default:
                        break;
                }
                break;
            case VehicleModel.COMPASS:
                int countryCode = mPropertyValueMap.get(
                    VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE);
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                    "MARKET_VALUE : " + mMarketValue + " COUNTRY_CODE : " + countryCode
                        + " VEHICLE_MODEL : " + vehicleModel);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.DISPLAY_PHONE_REPETITION, VehicleServiceConstants
                    .INITIAL_VALUE_ONE);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.SAFETY_LANE_SENSE_STRENGTH, VehicleServiceConstants
                    .LdwIntensityId.MEDIUM);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                        .FORWARD_COLLISION_WARNING,
                    VehicleServiceConstants.ForwardCollisionWarningId.AUDIO_AND_BREAK);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.AUTO_ON_DRIVER_COMFORT, VehicleServiceConstants
                    .AutoOnComfortId.REMOTE_NORMAL_START);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                        .FORWARD_COLLISION_SENSITIVITY,
                    VehicleServiceConstants.ForwardCollisionSensitivityId.MED);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.NAVIGATION_REPETITION, VehicleServiceConstants.INITIAL_VALUE);

                switch (mMarketValue) {
                    case VsmServiceInterfaceConstants.MarketAreaProxy.EMEA:
                    case VsmServiceInterfaceConstants.MarketAreaProxy.LATAM:
                    case VsmServiceInterfaceConstants.MarketAreaProxy.APAC:
                        if (countryCode == VsmServiceInterfaceConstants.CountryCode.CHINA) {
                            PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                                .Kind.DOORS_AUTO_DOOR_LOCKS, VehicleServiceConstants.INITIAL_VALUE_ONE);
                        } else {
                            PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                                .Kind.DOORS_AUTO_DOOR_LOCKS, VehicleServiceConstants.INITIAL_VALUE);
                        }
                        break;

                    case VsmServiceInterfaceConstants.MarketAreaProxy.NAFTA:
                        PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                            .Kind.DOORS_AUTO_DOOR_LOCKS, VehicleServiceConstants.INITIAL_VALUE_ONE);
                        break;
                    default:
                        break;
                }
                break;
            case VehicleModel.RU:
            case VehicleModel.HDCC:
                int country = mPropertyValueMap.get(
                    VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE);
                //COUNTRY_CODE_PNET_VEHICLE is exclusively for Teen key presence.
                // For other settings please use PROXI_COUNTRY_CODE.
                int countryForTeenKey = mPropertyValueMap.get(
                        VsmServiceInterfaceConstants.Kind.COUNTRY_CODE_PNET_VEHICLE);
                PropertyValueConstant.getInstance().setDefaultValue(
                    Kind.SAFETY_LANE_SENSE_WARNING, VehicleServiceConstants.INITIAL_VALUE_TWO);
                if (countryForTeenKey == VsmServiceInterfaceConstants.CountryCode.UNITED_STATES_OF_AMERICA) {
                    PropertyValueConstant.getInstance().setDefaultValue(
                        Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED,
                        VehicleServiceConstants.KEYSENSE_MAXIMUM_VEHICLE_SPEED_INITIAL_VALUE);
                } else {
                    TraceLog.log(Log.WARN, "Util:", "DefaultValue: in else"
                        + VehicleServiceConstants.KEYSENSE_MAXIMUM_VEHICLE_SPEED_INITIAL_VALUE_OTHER_THAN_USA);
                    PropertyValueConstant.getInstance().setDefaultValue(
                        Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED,
                        VehicleServiceConstants.KEYSENSE_MAXIMUM_VEHICLE_SPEED_INITIAL_VALUE_OTHER_THAN_USA);
                }
                break;
            case VehicleModel.PROMASTER:
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                    .SDW_SETTING, VehicleServiceConstants.SdwId.OFF);
                PropertyValueConstant.getInstance().setDefaultValue(Kind
                    .LIGHT_HEADLIGHTS_WITH_WIPERS, VehicleServiceConstants.HeadlightWithWipers.ON);
                break;

            case VehicleModel.DT:
                if (isDT25()) {
                    PropertyValueConstant.getInstance().setDefaultValue(Kind
                            .LIGHT_REAR_GUIDANCE_CARGO_LIGHTS, VehicleServiceConstants
                            .RearCargoLight.ON);
                    PropertyValueConstant.getInstance().setDefaultValue(Kind
                            .DISPLAY_BRIGHTNESS_HEADLIGHTS_ON, VehicleServiceConstants.INITIAL_VALUE_SIX);
                    PropertyValueConstant.getInstance().setDefaultValue(Kind
                            .DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF, VehicleServiceConstants.INITIAL_VALUE_SIX);
                } else {
                    PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants.Kind
                            .LIGHT_REAR_GUIDANCE_CARGO_LIGHTS, VehicleServiceConstants
                            .RearCargoLight.OFF);
                    PropertyValueConstant.getInstance().setDefaultValue(Kind
                            .DISPLAY_BRIGHTNESS_HEADLIGHTS_ON, VehicleServiceConstants.INITIAL_VALUE_FOUR);
                    PropertyValueConstant.getInstance().setDefaultValue(Kind
                            .DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF, VehicleServiceConstants.INITIAL_VALUE_EIGHT);
                }
                break;

            default:
                break;
        }
    }

    /**
     * @brief Method to get police vehicle
     */
    private boolean isPoliceVehicle() {
        return VehicleServiceConstants.DEFAULT_BOOLEAN_FALSE;
    }

    /**
     * @brief Method to set  default values for BEV/Ducato/Renegade based on market
     */
    public void setMarketDefaultValues() {
        switch (mMarketValue) {
            case VsmServiceInterfaceConstants.MarketAreaProxy.EMEA:
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.DOORS_AUTO_DOOR_LOCKS, VehicleServiceConstants.INITIAL_VALUE);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.FORWARD_COLLISION_SENSITIVITY, VehicleServiceConstants
                    .ForwardCollisionSensitivityId.NEAR);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.SAFETY_LANE_SENSE_WARNING, VehicleServiceConstants
                    .LdwSensibilityId.LATE);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.SAFETY_LANE_SENSE_STRENGTH, VehicleServiceConstants
                    .LdwIntensityId.LOW);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.DOORS_REMOTE_DOOR_UNLOCK, VehicleServiceConstants
                    .RemoteDoorUnlockId.ALL);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.SAFETY_BLIND_SPOT_ALERT, VehicleServiceConstants
                    .BsdEnableId.ENABLE_LED_CHIME);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.SAFETY_INTELLIGENT_SPEED_LIMITER, VehicleServiceConstants
                    .IntelligentSpeed.ON);
                break;
            case VsmServiceInterfaceConstants.MarketAreaProxy.LATAM:
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.DOORS_AUTO_DOOR_LOCKS, VehicleServiceConstants.INITIAL_VALUE);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.FORWARD_COLLISION_SENSITIVITY, VehicleServiceConstants
                    .ForwardCollisionSensitivityId.MED);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.SAFETY_LANE_SENSE_WARNING, VehicleServiceConstants
                    .LdwSensibilityId.LATE);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.SAFETY_LANE_SENSE_STRENGTH, VehicleServiceConstants
                    .LdwIntensityId.LOW);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.DOORS_REMOTE_DOOR_UNLOCK, VehicleServiceConstants
                    .RemoteDoorUnlockId.DRIVER);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.SAFETY_BLIND_SPOT_ALERT, VehicleServiceConstants
                    .BsdEnableId.ENABLE_LED_CHIME);
                break;
            case VsmServiceInterfaceConstants.MarketAreaProxy.NAFTA:
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.DOORS_AUTO_DOOR_LOCKS, VehicleServiceConstants.INITIAL_VALUE_ONE);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.FORWARD_COLLISION_SENSITIVITY, VehicleServiceConstants
                    .ForwardCollisionSensitivityId.MED);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.SAFETY_LANE_SENSE_WARNING, VehicleServiceConstants
                    .LdwSensibilityId.MEDIUM);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.SAFETY_LANE_SENSE_STRENGTH, VehicleServiceConstants
                    .LdwIntensityId.MEDIUM);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.DOORS_REMOTE_DOOR_UNLOCK, VehicleServiceConstants
                    .RemoteDoorUnlockId.DRIVER);
                if (isDT25()) {
                    int isAvailable = mPropertyValueMap.get(
                            VsmServiceInterfaceConstants.Kind.PROXI_REMOTE_START);
                    if (isAvailable == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
                        PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                                .Kind.AUTO_ON_DRIVER_COMFORT, VehicleServiceConstants
                                .AutoOnComfortId.REMOTE_NORMAL_START);
                    } else {
                        PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                                .Kind.AUTO_ON_DRIVER_COMFORT, VehicleServiceConstants
                                .AutoOnComfortId.NORMAL_START);
                    }
                } else {
                    PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                            .Kind.AUTO_ON_DRIVER_COMFORT, VehicleServiceConstants
                            .AutoOnComfortId.REMOTE_START);
                }
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.SAFETY_BLIND_SPOT_ALERT, VehicleServiceConstants
                    .BsdEnableId.ENABLE_LED);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.SAFETY_INTELLIGENT_SPEED_LIMITER, VehicleServiceConstants
                    .IntelligentSpeed.ON);
                break;
            case VsmServiceInterfaceConstants.MarketAreaProxy.APAC:
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.DOORS_AUTO_DOOR_LOCKS, VehicleServiceConstants.INITIAL_VALUE);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.FORWARD_COLLISION_SENSITIVITY, VehicleServiceConstants
                    .ForwardCollisionSensitivityId.MED);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.SAFETY_LANE_SENSE_WARNING, VehicleServiceConstants
                    .LdwSensibilityId.LATE);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.SAFETY_LANE_SENSE_STRENGTH, VehicleServiceConstants
                    .LdwIntensityId.LOW);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.DOORS_REMOTE_DOOR_UNLOCK, VehicleServiceConstants
                    .RemoteDoorUnlockId.ALL);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.SAFETY_BLIND_SPOT_ALERT, VehicleServiceConstants
                    .BsdEnableId.ENABLE_LED_CHIME);
                break;
            default:
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.DOORS_AUTO_DOOR_LOCKS, VehicleServiceConstants.INITIAL_VALUE);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.FORWARD_COLLISION_SENSITIVITY, VehicleServiceConstants
                    .ForwardCollisionSensitivityId.MED);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.SAFETY_LANE_SENSE_WARNING, VehicleServiceConstants
                    .LdwSensibilityId.LATE);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.SAFETY_LANE_SENSE_STRENGTH, VehicleServiceConstants
                    .LdwIntensityId.LOW);
                PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                    .Kind.DOORS_REMOTE_DOOR_UNLOCK, VehicleServiceConstants
                    .RemoteDoorUnlockId.ALL);
                break;
        }
    }

    /**
     * @brief Method to set Police vehicle Default values
     */
    public void setPoliceDefaultValue() {
        if (isPoliceVehicle()) {
            PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                .Kind.DOORS_AUTO_UNLOCK_ON_EXIT, VehicleServiceConstants.INITIAL_VALUE);
            PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                .Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK, VehicleServiceConstants.INITIAL_VALUE);
            PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                .Kind.DOORS_SOUND_HORN_WITH_LOCK, VehicleServiceConstants
                .SoundHornLockId.OFF);
            PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                .Kind.DOORS_SOUND_HORN_WITH_REMOTE_START, VehicleServiceConstants
                .SoundHornRemoteStartId.OFF);

        } else {
            PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                .Kind.DOORS_AUTO_UNLOCK_ON_EXIT, VehicleServiceConstants.INITIAL_VALUE_ONE);
            PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                .Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK, VehicleServiceConstants
                .INITIAL_VALUE_ONE);
            PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                .Kind.DOORS_SOUND_HORN_WITH_LOCK, VehicleServiceConstants
                .SoundHornLockId.FIRST_PRESS);
            PropertyValueConstant.getInstance().setDefaultValue(VsmServiceInterfaceConstants
                .Kind.DOORS_SOUND_HORN_WITH_REMOTE_START, VehicleServiceConstants
                .SoundHornRemoteStartId.ON);
        }
    }

    /**
     * @param settingId     : setting id.
     * @param propertyValue : property value.
     * @brief Method to get the vehicle service property constant for autoshow off feature.
     */

    public void getDisplayConstantValue(int settingId, byte propertyValue) {
        entryLog();
        switch (settingId) {

            case VsmServiceInterfaceConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD:

                if (propertyValue == CpuComServiceConstants.AutoShowOff.OFF) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .DISPLAY_AUTOSHOW_OFF_ROAD, VsmServiceConstants.DisplayAutoShowOff
                        .OFF);
                } else if (propertyValue == CpuComServiceConstants.AutoShowOff.FORWARD_FACING_CAM) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .DISPLAY_AUTOSHOW_OFF_ROAD, VsmServiceConstants.DisplayAutoShowOff
                        .FORWARD_FACING_CAM);
                } else if (propertyValue == CpuComServiceConstants.AutoShowOff.NONE) {

                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .DISPLAY_AUTOSHOW_OFF_ROAD, VsmServiceConstants.DisplayAutoShowOff
                        .NONE);
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }

                break;

            case VsmServiceInterfaceConstants.Kind.UNIT_SET:

                if (getVehicleModel() == VehicleModel.DS) {

                    TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                        "UnitSet propertyValue : " + propertyValue);

                    if (propertyValue == CpuComServiceConstants.UnitSet.US) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .UNIT_SET, VsmServiceConstants.UnitSet.US);

                    } else if (propertyValue == CpuComServiceConstants.UnitSet.METRIC) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .UNIT_SET, VsmServiceConstants.UnitSet.METRIC);
                    } else {
                        TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                    }
                }

                break;

            default:
                break;

        }
        exitLog();
    }

    /**
     * @brief Method to get the vehicle service property constant for aux switches settings.
     * @param settingId     : setting id.
     * @param propertyValue : property value.
     */
    public void getAuxSwitchesConstantValue(int settingId, byte propertyValue) {
        entryLog();

        switch (settingId) {
            case Kind.AUX_ONE_TYPE:
            case Kind.AUX_TWO_TYPE:
            case Kind.AUX_THREE_TYPE:
            case Kind.AUX_FOUR_TYPE:
            case Kind.AUX_FIVE_TYPE:
            case Kind.AUX_SIX_TYPE:

                if (propertyValue == CpuComServiceConstants.AuxSwitchesType.LATCHING) {
                    mPropertyValueMap.put(settingId, VehicleServiceConstants
                            .AuxSwitchesType.LATCHING);
                } else if (propertyValue == CpuComServiceConstants.AuxSwitchesType.MOMENTARY) {
                    mPropertyValueMap.put(settingId, VehicleServiceConstants
                            .AuxSwitchesType.MOMENTARY);
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }

                break;

            case Kind.AUX_ONE_POWER_SOURCE:
            case Kind.AUX_TWO_POWER_SOURCE:
            case Kind.AUX_THREE_POWER_SOURCE:
            case Kind.AUX_FOUR_POWER_SOURCE:
            case Kind.AUX_FIVE_POWER_SOURCE:
            case Kind.AUX_SIX_POWER_SOURCE:

                if (propertyValue == CpuComServiceConstants.AuxSwitchesPowerSource.IGNITION) {
                    mPropertyValueMap.put(settingId, VehicleServiceConstants
                            .AuxSwitchesPowerSource.IGNITION);

                } else if (propertyValue == CpuComServiceConstants.AuxSwitchesPowerSource.BATTERY) {
                    mPropertyValueMap.put(settingId, VehicleServiceConstants
                            .AuxSwitchesPowerSource.BATTERY);
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            case Kind.AUX_ONE_RECALL_LAST_STATE:
            case Kind.AUX_TWO_RECALL_LAST_STATE:
            case Kind.AUX_THREE_RECALL_LAST_STATE:
            case Kind.AUX_FOUR_RECALL_LAST_STATE:
            case Kind.AUX_FIVE_RECALL_LAST_STATE:
            case Kind.AUX_SIX_RECALL_LAST_STATE:

                if (propertyValue == CpuComServiceConstants.AuxSwitchesRecallLastState
                        .OFF) {
                    mPropertyValueMap.put(settingId, VehicleServiceConstants
                            .AuxSwitchesRecallLastState.OFF);

                } else if (propertyValue == CpuComServiceConstants.AuxSwitchesRecallLastState
                        .ON) {
                    mPropertyValueMap.put(settingId, VehicleServiceConstants
                            .AuxSwitchesRecallLastState.ON);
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
     * @brief Method to get the vehicle service property constant for autoshow off feature.
     */

    public void getTrailerConstantValues(int settingId, byte propertyValue) {
        entryLog();
        switch (settingId) {
            case Kind.TRAILER_SETTING_CURRENT_TRAILER:
                if (isDT25()) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                            .TRAILER_SETTING_CURRENT_TRAILER, (int) propertyValue);
                    if (propertyValue == CpuComServiceConstants.TrailerSettingsCurrentTrailerDT25.NONE) {
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsCurrentTrailerDT25.T1) {
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T2);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsCurrentTrailerDT25.T2) {
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T2);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsCurrentTrailerDT25.T3) {
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T2);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsCurrentTrailerDT25.T4) {
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T2);
                    } else {
                        TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                    }

                } else {
                    if (propertyValue == CpuComServiceConstants.TrailerSettingsCurrentTrailer.NONE) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.NONE);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsCurrentTrailer.T1) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T2);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                        // set current trailer value to trailer 1
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_ONE, mPropertyValueMap.get(
                                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME));
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsCurrentTrailer.T2) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T2);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T2);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                        // set current trailer value to trailer 2
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_TWO, mPropertyValueMap.get(
                                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME));
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsCurrentTrailer.T3) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_CURRENT_TRAILER, VsmServiceConstants.TrailerSettingsCurrentTrailer
                                .T3);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T2);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                        // set current trailer value to trailer 3
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_THREE, mPropertyValueMap.get(
                                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME));
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsCurrentTrailer.T4) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T4);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T1);
                        mPropertyValueMap.put(Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4,
                                VsmServiceConstants.TrailerSettingsCurrentTrailer.T2);
                        // set current trailer value to trailer 4
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_FOUR, mPropertyValueMap.get(
                                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME));
                    } else {
                        TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                    }
                }

                break;
            case Kind.TRAILER_SETTING_TRAILER_NAME:
                if (isDT25()) {
                    if (propertyValue == CpuComServiceConstants.TrailerSettingsTrailerNameDT25.TRAILER) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME,
                                VsmServiceConstants.TrailerSettingsTrailerNameDT25.TRAILER);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsTrailerNameDT25.BOAT) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_NAME, VsmServiceConstants.TrailerSettingsTrailerNameDT25.BOAT);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsTrailerNameDT25.CAR) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_NAME, VsmServiceConstants.TrailerSettingsTrailerNameDT25
                                .CAR);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsTrailerNameDT25.CARGO) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_NAME, VsmServiceConstants.TrailerSettingsTrailerNameDT25
                                .CARGO);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsTrailerNameDT25.DUMP) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_NAME, VsmServiceConstants.TrailerSettingsTrailerNameDT25
                                .DUMP);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsTrailerNameDT25.EQUIPMENT) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_NAME, VsmServiceConstants.TrailerSettingsTrailerNameDT25
                                .EQUIPMENT);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsTrailerNameDT25.FLAT) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_NAME, VsmServiceConstants.TrailerSettingsTrailerNameDT25
                                .FLAT);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsTrailerNameDT25.HORSE) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_NAME, VsmServiceConstants.TrailerSettingsTrailerNameDT25
                                .HORSE - VehicleServiceConstants.INITIAL_VALUE_ONE);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsTrailerNameDT25.LIVESTOCK) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_NAME, VsmServiceConstants.TrailerSettingsTrailerNameDT25
                                .LIVESTOCK - VehicleServiceConstants.INITIAL_VALUE_ONE);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsTrailerNameDT25.MOTORCYCLE) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_NAME, VsmServiceConstants.TrailerSettingsTrailerNameDT25
                                .MOTORCYCLE - VehicleServiceConstants.INITIAL_VALUE_ONE);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsTrailerNameDT25.SNOWMOBILE) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_NAME, VsmServiceConstants.TrailerSettingsTrailerNameDT25
                                .SNOWMOBILE - VehicleServiceConstants.INITIAL_VALUE_ONE);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsTrailerNameDT25.TRAVEL) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_NAME, VsmServiceConstants.TrailerSettingsTrailerNameDT25
                                .TRAVEL - VehicleServiceConstants.INITIAL_VALUE_ONE);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsTrailerNameDT25.UTILITY) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_NAME, VsmServiceConstants.TrailerSettingsTrailerNameDT25
                                .UTILITY - VehicleServiceConstants.INITIAL_VALUE_ONE);
                    } else {
                        TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                    }
                } else {
                    if (propertyValue == CpuComServiceConstants.TrailerSettingsTrailerName.NONE) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_NAME, VsmServiceConstants.TrailerSettingsTrailerName
                                .NONE);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsTrailerName.TRAILER) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_NAME, VsmServiceConstants.TrailerSettingsTrailerName.TRAILER);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsTrailerName.BOAT) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_NAME, VsmServiceConstants.TrailerSettingsTrailerName.BOAT);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsTrailerName.CAR) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_NAME, VsmServiceConstants.TrailerSettingsTrailerName
                                .CAR);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsTrailerName.CARGO) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_NAME, VsmServiceConstants.TrailerSettingsTrailerName
                                .CARGO);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsTrailerName.DUMP) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_NAME, VsmServiceConstants.TrailerSettingsTrailerName
                                .DUMP);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsTrailerName.EQUIPMENT) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_NAME, VsmServiceConstants.TrailerSettingsTrailerName
                                .EQUIPMENT);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsTrailerName.FLAT) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_NAME, VsmServiceConstants.TrailerSettingsTrailerName
                                .FLAT);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsTrailerName.GOOSE) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_NAME, VsmServiceConstants.TrailerSettingsTrailerName
                                .GOOSE);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsTrailerName.LIVESTOCK) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_NAME, VsmServiceConstants.TrailerSettingsTrailerName
                                .LIVESTOCK);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsTrailerName.JETSKI) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_NAME, VsmServiceConstants.TrailerSettingsTrailerName
                                .JETSKI);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsTrailerName.MOTORCYCLE) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_NAME, VsmServiceConstants.TrailerSettingsTrailerName
                                .MOTORCYCLE);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsTrailerName.SNOWMOBILE) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_NAME, VsmServiceConstants.TrailerSettingsTrailerName
                                .SNOWMOBILE);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsTrailerName.TRAVEL) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_NAME, VsmServiceConstants.TrailerSettingsTrailerName
                                .TRAVEL);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsTrailerName.UTILITY) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_NAME, VsmServiceConstants.TrailerSettingsTrailerName
                                .UTILITY);
                    } else if (propertyValue == CpuComServiceConstants.TrailerSettingsTrailerName.FIFTH) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_NAME, VsmServiceConstants.TrailerSettingsTrailerName
                                .FIFTH);
                    } else {
                        TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                    }
                }

                setTrailerNameToCurrentTrailer();
                break;

            case Kind.TRAILER_SETTING_BRAKING:
                if (propertyValue == CpuComServiceConstants.TrailerSettingsBraking.LT_ELECT) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .TRAILER_SETTING_BRAKING, VsmServiceConstants.TrailerSettingsBraking
                        .LT_ELECT);
                } else if (propertyValue == CpuComServiceConstants.TrailerSettingsBraking.HV_ELECT) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .TRAILER_SETTING_BRAKING, VsmServiceConstants.TrailerSettingsBraking
                        .HV_ELECT);
                } else if (propertyValue == CpuComServiceConstants.TrailerSettingsBraking.LT_EOH) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .TRAILER_SETTING_BRAKING, VsmServiceConstants.TrailerSettingsBraking
                        .LT_EOH);
                } else if (propertyValue == CpuComServiceConstants.TrailerSettingsBraking.HV_EOH) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .TRAILER_SETTING_BRAKING, VsmServiceConstants.TrailerSettingsBraking
                        .HV_EOH);
                } else {
                    TraceLog.log(Log.INFO, "", "NOT EXPECTED VALUE");
                }
                break;

            case Kind.NUMBER_OF_TIRES:
                if (propertyValue == CpuComServiceConstants.NumberOfTires.TWO_TIRES) {
                    mPropertyValueMap.put(Kind.NUMBER_OF_TIRES, VsmServiceConstants.NumberOfTires.TWO_TIRES);
                } else if (propertyValue == CpuComServiceConstants.NumberOfTires.FOUR_TIRES) {
                    mPropertyValueMap.put(Kind.NUMBER_OF_TIRES, VsmServiceConstants.NumberOfTires.FOUR_TIRES);
                } else if (propertyValue == CpuComServiceConstants.NumberOfTires.SIX_TIRES) {
                    mPropertyValueMap.put(Kind.NUMBER_OF_TIRES, VsmServiceConstants.NumberOfTires.SIX_TIRES);
                } else if (propertyValue == CpuComServiceConstants.NumberOfTires.EIGHT_TIRES) {
                    mPropertyValueMap.put(Kind.NUMBER_OF_TIRES, VsmServiceConstants.NumberOfTires.EIGHT_TIRES);
                } else if (propertyValue == CpuComServiceConstants.NumberOfTires.TWELVE_TIRES) {
                    mPropertyValueMap.put(Kind.NUMBER_OF_TIRES, VsmServiceConstants.NumberOfTires.TWELVE_TIRES);
                } else {
                    TraceLog.log(Log.INFO, "NUMBER_OF_TIRES ", "NOT EXPECTED VALUE");
                }
                break;
            case Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE:
                if (propertyValue == CpuComServiceConstants.TrailerSettingsCurrentTrailer.NONE) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .TRAILER_SETTING_TRAILER_TYRE_PRESSURE, VsmServiceConstants.TrailerSettingsCurrentTrailer
                        .NONE);
                } else if (propertyValue == CpuComServiceConstants.TrailerSettingsCurrentTrailer.T1) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .TRAILER_SETTING_TRAILER_TYRE_PRESSURE, VsmServiceConstants.TrailerSettingsCurrentTrailer
                        .T1);
                } else if (propertyValue == CpuComServiceConstants.TrailerSettingsCurrentTrailer.T2) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .TRAILER_SETTING_TRAILER_TYRE_PRESSURE, VsmServiceConstants.TrailerSettingsCurrentTrailer
                        .T2);
                } else if (propertyValue == CpuComServiceConstants.TrailerSettingsCurrentTrailer.T3) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .TRAILER_SETTING_TRAILER_TYRE_PRESSURE, VsmServiceConstants.TrailerSettingsCurrentTrailer
                        .T3);
                } else if (propertyValue == CpuComServiceConstants.TrailerSettingsCurrentTrailer.T4) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .TRAILER_SETTING_TRAILER_TYRE_PRESSURE, VsmServiceConstants.TrailerSettingsCurrentTrailer
                        .T4);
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
     * @brief : This method is used to set the trailer name to current trailer.
     */
    public void setTrailerNameToCurrentTrailer() {
        TraceLog.log(Log.WARN, "Util:", "setTrailerNameToCurrentTrailer() : "
            + "Current Trailer:" + mPropertyValueMap.get(Kind.TRAILER_SETTING_CURRENT_TRAILER));
        switch (mPropertyValueMap.get(Kind.TRAILER_SETTING_CURRENT_TRAILER)) {
            case VsmServiceConstants.TrailerSettingsCurrentTrailer.T1:
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TRAILER_ONE, getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME));
                break;
            case VsmServiceConstants.TrailerSettingsCurrentTrailer.T2:
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TRAILER_TWO, getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME));
                break;
            case VsmServiceConstants.TrailerSettingsCurrentTrailer.T3:
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TRAILER_THREE, getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME));
                break;
            case VsmServiceConstants.TrailerSettingsCurrentTrailer.T4:
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TRAILER_FOUR, getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME));
                break;
            default:
                break;

        }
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
            //ToDo Add all settings kind having settings request as CFG over here
            case VsmServiceInterfaceConstants.Kind.LANGUAGE:
            case Kind.UNITS_SPEED:
            case Kind.UNITS_DISTANCE:
            case Kind.UNITS_FUEL_CONSUMPTION:
            case Kind.UNITS_PRESSURE:
            case Kind.UNITS_TEMPERATURE:
            case Kind.HP_UNITS:
            case Kind.TORQUE_UNIT:
            case Kind.UNIT_SET:
            case Kind.FORWARD_COLLISION_WARNING:
            case Kind.FORWARD_COLLISION_SENSITIVITY:
            case Kind.PED_EM_BREAK_WARN_ACT:
            case Kind.SAFETY_LANE_SENSE_WARNING:
            case Kind.SAFETY_LANE_SENSE_STRENGTH:
            case Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT:
            case Kind.SAFETY_BLIND_SPOT_ALERT:
            case Kind.SAFETY_POWER_SIDE_STEP:
            case Kind.SAFETY_HILL_START_ASSIST:
            case Kind.TIRE_FILL_ALERT:
            case Kind.TRAILER_SETTING_BRAKING:
            case Kind.TRAILER_SETTING_TRAILER_NAME:
            case Kind.TRAILER_SETTING_CURRENT_TRAILER:
            case Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE:
            case Kind.MIRROR_AUTO_FOLD:
            case Kind.MIRROR_RAIN_SENSOR:
            case Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH:
            case Kind.LIGHT_HEADLIGHT_OFF_DELAY:
            case Kind.LIGHT_AUTO_DIM_HIGH_BEAMS:
            case Kind.LIGHT_ADAPTIVE_FRONT_LIGHTS:
            case Kind.LIGHT_DAYTIME_RUNNING_LIGHTS:
            case Kind.LIGHT_HEADLIGHTS_WITH_WIPERS:
            case Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK:
            case Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS:
            case Kind.BRAKES_AUTO_PARK_BRAKE:
            case Kind.BRAKES_BRAKE_SERVICE:
            case Kind.DOORS_AUTO_DOOR_LOCKS:
            case Kind.DOORS_AUTO_UNLOCK_ON_EXIT:
            case Kind.DOORS_SOUND_HORN_WITH_LOCK:
            case Kind.DOORS_SOUND_HORN_WITH_REMOTE_START:
            case Kind.DOORS_PASSIVE_ENTRY:
            case Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE:
            case Kind.DOORS_HANDS_FREE_POWER_SLIDING_DOOR:
            case Kind.DOORS_SLIDING_DOOR_ALERT:
            case Kind.RKE_MEMORY_LINK_ENABLE:
            case Kind.DOORS_REMOTE_DOOR_UNLOCK:
            case Kind.EASY_EXIT_D:
            case Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY:
            case Kind.SUSPENSION_SOUND_HORN_WITH_LOWER:
            case Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER:
            case Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES:
            case Kind.SUSPENSION_AERO_MODE:
            case Kind.SUSPENSION_TIRE_JACK_MODE:
            case Kind.SUSPENSION_TRANSPORT_MODE:
            case Kind.SUSPENSION_WHEEL_ALIGNMENT:
            case Kind.AUTO_ON_DRIVER_COMFORT:
            case Kind.THIRD_ROW_POWER_LKT:
            case Kind.EC_MIRROR_STATUS:
            case Kind.DOORS_POWER_LIFT_GATE_ALERT:
            case Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR:
            case Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY:
            case Kind.KEYSENSE_FORWARD_COLLISION_WARNING:
            case Kind.KEYSENSE_BLIND_SPOT_ALERT:
            case Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED:
            case Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE:
            case Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT:
            case Kind.LANGUAGE_HMI:
            case Kind.REAR_SEAT_ALERT:
            case Kind.SAFETY_PADDLE_SHIFTERS:
            case Kind.LIGHT_SIGNATURE_LIGHTING:
                isCfgRequest = true;
                break;
            default:
                isCfgRequest = false;
                break;
        }
        exitLog();
        return isCfgRequest;
    }

    /**
     * @return true -if CFG_SET needs to be set, false otherwise
     * @brieg Method to check if CFG_SET needs to be set
     */
    public boolean isCfgSetRequired(int kind) {
        entryLog();
        boolean isCfgSet = false;
        switch (kind) {
            //ToDo Add all settings kind for which CFG_SET needs to be set here
            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING:
            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH:
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT:
            case VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT:
            case VsmServiceInterfaceConstants.Kind.SAFETY_POWER_SIDE_STEP:
            case VsmServiceInterfaceConstants.Kind.UNITS_SPEED:
            case VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION:
            case VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE:
            case VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE:
            case VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE:
            case VsmServiceInterfaceConstants.Kind.HP_UNITS:
            case VsmServiceInterfaceConstants.Kind.TORQUE_UNIT:
            case VsmServiceInterfaceConstants.Kind.UNIT_SET:
            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY:
            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING:
            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY:
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH:
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY:
            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER:
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY:
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_WARNING:
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_BLIND_SPOT_ALERT:
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED:
            case VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT:
            case Kind.LANGUAGE:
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
     * Get current trailer string
     *
     * @param context              - application context
     * @param currentSelectedValue settings position
     * @return
     */
    public String getCurrentTrailerString(Context context, int currentSelectedValue, int trailerNameValue) {
        TraceLog.entryLog();
        String currentTrailer = "";
        switch (trailerNameValue) {
            case VsmServiceConstants.INVALID_INDEX:
            case VsmServiceConstants.ZERO_INDEX:
                currentTrailer = getTrailerName(context, currentSelectedValue);
                break;
            case VsmServiceConstants.FIRST_INDEX:
                currentTrailer = Utils.getStringResource(context,
                    UiResourceConstants.TRAILER_SETTING_TRAILER_NAME_BOAT);
                break;
            case VsmServiceConstants.SECOND_INDEX:
                currentTrailer = Utils.getStringResource(context,
                    UiResourceConstants.TRAILER_SETTING_TRAILER_NAME_CAR);
                break;
            case VsmServiceConstants.THIRD_INDEX:
                currentTrailer = Utils.getStringResource(context,
                    UiResourceConstants.TRAILER_SETTING_TRAILER_NAME_CARGO);
                break;
            case VsmServiceConstants.FOUR_INDEX:
                currentTrailer = Utils.getStringResource(context,
                    UiResourceConstants.TRAILER_SETTING_TRAILER_NAME_DUMP);
                break;
            case VsmServiceConstants.FIVE_INDEX:
                currentTrailer = Utils.getStringResource(context,
                    UiResourceConstants.TRAILER_SETTING_TRAILER_NAME_EQUIP);
                break;
            case VsmServiceConstants.SIX_INDEX:
                currentTrailer = Utils.getStringResource(context,
                    UiResourceConstants.TRAILER_SETTING_TRAILER_NAME_FLATBED);
                break;
            case VsmServiceConstants.SEVEN_INDEX:
                currentTrailer = Utils.getStringResource(context,
                    UiResourceConstants.TRAILER_SETTING_TRAILER_NAME_GOOSENECK);
                break;
            case VsmServiceConstants.EIGHT_INDEX:
                currentTrailer = Utils.getStringResource(context,
                    UiResourceConstants.TRAILER_SETTING_TRAILER_NAME_HORSE);
                break;
            case VsmServiceConstants.NINE_INDEX:
                currentTrailer = Utils.getStringResource(context,
                    UiResourceConstants.TRAILER_SETTING_TRAILER_NAME_LIVESTOCK);
                break;
            case VsmServiceConstants.TEN_INDEX:
                currentTrailer = Utils.getStringResource(context,
                    UiResourceConstants.TRAILER_SETTING_TRAILER_NAME_MOTORCYCLE);
                break;
            case VsmServiceConstants.ELEVEN_INDEX:
                currentTrailer = Utils.getStringResource(context,
                    UiResourceConstants.TRAILER_SETTING_TRAILER_NAME_SNOWMOBILE);
                break;
            case VsmServiceConstants.TWELVEINDEX:
                currentTrailer = Utils.getStringResource(context,
                    UiResourceConstants.TRAILER_SETTING_TRAILER_NAME_TRAVEL);
                break;
            case VsmServiceConstants.THIRTEEN_INDEX:
                currentTrailer = Utils.getStringResource(context,
                    UiResourceConstants.TRAILER_SETTING_TRAILER_NAME_UTILITY);
                break;
            case VsmServiceConstants.FOURTEEN_INDEX:
                currentTrailer = Utils.getStringResource(context,
                    UiResourceConstants.TRAILER_SETTING_TRAILER_NAME_5TH_WHEEL);
                break;
            default:
                currentTrailer = Utils.getStringResource(context, UiResourceConstants.TRAILER_SETTING);
                break;
        }

        if (trailerNameValue != VsmServiceConstants.ZERO_INDEX
            && trailerNameValue != VsmServiceConstants.INVALID_INDEX) {
            if (null != currentTrailer && !currentTrailer.isEmpty()) {
                for (int i = 0; i <= 3; i++) {
                    if (i != currentSelectedValue && getTrailerValue(i) == trailerNameValue) {
                        currentTrailer = currentTrailer + VsmServiceConstants.EMPTY_SPACE
                            + (currentSelectedValue + VsmServiceConstants.FIRST_INDEX);
                        break;
                    }

                }
            }
        }
        TraceLog.exitLog();
        return currentTrailer;
    }

    /**
     * @return return integer value.
     * @brief Method to get the Trailer name Value.
     */
    public int getTrailerValue(int position) {
        entryLog();
        int trailerValue = VehicleServiceConstants.INVALID_RECEIPT_NUMBER;
        switch (position) {
            case VsmServiceConstants.ZERO_INDEX:
                trailerValue = PropertyValueConstant.getInstance()
                    .getProprtyValue().get(
                        VsmServiceInterfaceConstants.Kind.TRAILER_ONE);
                break;
            case VsmServiceConstants.FIRST_INDEX:
                trailerValue = PropertyValueConstant.getInstance()
                    .getProprtyValue().get(
                        VsmServiceInterfaceConstants.Kind.TRAILER_TWO);
                break;
            case VsmServiceConstants.SECOND_INDEX:
                trailerValue = PropertyValueConstant.getInstance()
                    .getProprtyValue().get(
                        VsmServiceInterfaceConstants.Kind.TRAILER_THREE);
                break;
            case VsmServiceConstants.THIRD_INDEX:
                trailerValue = PropertyValueConstant.getInstance()
                    .getProprtyValue().get(
                        VsmServiceInterfaceConstants.Kind.TRAILER_FOUR);
                break;
            default:
                break;

        }
        TraceLog.log(Log.WARN, "Util:", "getTrailerValue() :: trailer value:" + trailerValue);
        exitLog();
        return trailerValue;
    }

    /**
     * Get Trailer name with index text
     *
     * @param context         - application context
     * @param currentPosition settings position
     * @return String : Trailer name with index
     */
    public static String getTrailerName(Context context, int currentPosition) {
        entryLog();
        String currentTrailer = "";
        switch (currentPosition) {
            case VsmServiceConstants.ZERO_INDEX:
                currentTrailer = Utils.getStringResource(context,
                    UiResourceConstants.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1);
                break;
            case VsmServiceConstants.FIRST_INDEX:
                currentTrailer = Utils.getStringResource(context,
                    UiResourceConstants.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2);
                break;
            case VsmServiceConstants.SECOND_INDEX:
                currentTrailer = Utils.getStringResource(context,
                    UiResourceConstants.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3);
                break;
            case VsmServiceConstants.THIRD_INDEX:
                currentTrailer = Utils.getStringResource(context,
                    UiResourceConstants.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4);
                break;
            default:
                currentTrailer = Utils.getStringResource(context, UiResourceConstants.TRAILER_SETTING);
                break;
        }
        exitLog();
        return currentTrailer;
    }

    /**
     * @param context :context
     * @param key     : key
     * @param value   :value
     * @brief This method is used to save trailer name value.
     */
    public static void saveTrailerNameValueToSharedPref(Context context, String key, int value) {
        SharedPreferences pref = context.getSharedPreferences(
            VehicleControlServiceConstants.VEHICLE_SERVICE_PREFS_FILE, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();
        editor.putInt(key, value);
        editor.commit();
    }

    /**
     * @param odoUnitChanges : Present or absent
     * @brief Method to get the odo unit changes feature availaibility .
     */
    public void setOdoUnitChanges(int odoUnitChanges) {
        TraceLog.log(Log.WARN, "VS", "setOdoUnitChanges: " + odoUnitChanges);
        PropertyValueConstant.getInstance().setOdoUnitChangeValue(odoUnitChanges);
    }

    /**
     * @param key   : key used to store the value
     * @param value : value to be stored
     * @brief Method to save the value to sharedpreference .
     */
    public static void saveValueToSharedPreference(Context context, String key, int value) {
        SharedPreferences pref = context.getSharedPreferences(
            VehicleControlServiceConstants.VEHICLE_SERVICE_PREFS_FILE, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();
        editor.putInt(key, value);
        editor.apply();
    }

    /**
     * @param key   : key used to store the value
     * @param value : value to be stored
     * @brief Method to save the long value to sharedpreference .
     */
    public static void saveValueToSharedPreference(Context context, String key, long value) {
        SharedPreferences pref = context.getSharedPreferences(
            VehicleControlServiceConstants.VEHICLE_SERVICE_PREFS_FILE, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();
        editor.putLong(key, value);
        editor.commit();
    }

    /**
     * @param key   : key used to store the value
     * @param value : value to be stored
     * @brief Method to save the long value to sharedpreference .
     */
    public static void saveBooleanValueToSharedPreference(Context context, String key, boolean value) {
        SharedPreferences pref = context.getSharedPreferences(
            VehicleControlServiceConstants.VEHICLE_SERVICE_PREFS_FILE, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();
        editor.putBoolean(key, value);
        editor.commit();
    }


    /**
     * @param context :context
     * @param key     :key
     * @param value   : value
     * @brief This method is used to save trailer one value.
     */
    public static void saveTrailerOneValueToSharedPreference(Context context, String key, int value) {
        SharedPreferences pref = context.getSharedPreferences(
            VehicleControlServiceConstants.VEHICLE_SERVICE_PREFS_FILE, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();
        editor.putInt(key, value);
        editor.commit();
    }

    /**
     * @param context :context
     * @param key     :key
     * @param value   : value
     * @brief This method is used to save trailer two value.
     */
    public static void saveTrailerTwoValueToSharedPreference(Context context, String key, int value) {
        SharedPreferences pref = context.getSharedPreferences(
            VehicleControlServiceConstants.VEHICLE_SERVICE_PREFS_FILE, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();
        editor.putInt(key, value);
        editor.commit();
    }

    /**
     * @param context :context
     * @param key     :key
     * @param value   : value
     * @brief This method is used to save trailer three value.
     */
    public static void saveTrailerThreeValueToSharedPreference(Context context, String key, int value) {
        SharedPreferences pref = context.getSharedPreferences(
            VehicleControlServiceConstants.VEHICLE_SERVICE_PREFS_FILE, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();
        editor.putInt(key, value);
        editor.commit();
    }

    /**
     * @param context :context
     * @param key     :key
     * @param value   : value
     * @brief This method is used to save trailer four value.
     */
    public static void saveTrailerFourValueToSharedPreference(Context context, String key, int value) {
        SharedPreferences pref = context.getSharedPreferences(
            VehicleControlServiceConstants.VEHICLE_SERVICE_PREFS_FILE, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();
        editor.putInt(key, value);
        editor.commit();
    }

    /**
     * @param context :context
     * @param key     :key
     * @param value   : value
     * @brief This method is used to save trailer current value.
     */
    public static void saveTrailerCurrentValueToSharedPreference(Context context, String key, int value) {
        SharedPreferences pref = context.getSharedPreferences(
            VehicleControlServiceConstants.VEHICLE_SERVICE_PREFS_FILE, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();
        editor.putInt(key, value);
        editor.commit();
    }

    /**
     * @param context :context
     * @param key     :key
     * @param value   : value
     * @brief This method is used to save trailer name value.
     */
    public static void saveTrailerNameValueToSharedPreference(Context context, String key, int value) {
        SharedPreferences pref = context.getSharedPreferences(
            VehicleControlServiceConstants.VEHICLE_SERVICE_PREFS_FILE, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();
        editor.putInt(key, value);
        editor.commit();
    }

    /**
     * @param context :context
     * @param key     :key
     * @param value   : value
     * @brief This method is used to save Last Mode value.
     */
    public static void saveLastModeValueToSharedPreference(Context context, String key, int value) {
        SharedPreferences pref = context.getSharedPreferences(
                VehicleControlServiceConstants.VEHICLE_SERVICE_PREFS_FILE, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();
        editor.putInt(key, value);
        editor.commit();
    }

    /**
     * @param context : current context
     * @param key     : key used to store the value
     * @brief Method to get the Last mode value.
     */
    public static int getLastModeValueFromSharedPreference(Context context, String key) {
        int value = 0;
        SharedPreferences pref = context.getSharedPreferences(
                VehicleControlServiceConstants.VEHICLE_SERVICE_PREFS_FILE, Context.MODE_PRIVATE);
        value = pref.getInt(key, 0);
        return value;
    }

    /**
     * @param context : current context
     * @param key     : key used to store the value
     * @brief Method to get the trailer value.
     */
    public static int getTrailerValueFromSharedPreference(Context context, String key) {
        int value = 0;
        SharedPreferences pref = context.getSharedPreferences(
            VehicleControlServiceConstants.VEHICLE_SERVICE_PREFS_FILE, Context.MODE_PRIVATE);
        value = pref.getInt(key, -1);
        return value;
    }

    /**
     * @param context : current context
     * @param key     : key used to store the value
     * @brief Method to get the trailer value for DT25.
     */
    public static int getTrailerValueFromSharedPreferenceDT25(Context context, String key, int defValue) {
        int value = 0;
        SharedPreferences pref = context.getSharedPreferences(
                VehicleControlServiceConstants.VEHICLE_SERVICE_PREFS_FILE, Context.MODE_PRIVATE);
        value = pref.getInt(key, defValue);
        return value;
    }

    /**
     * @param context : current context
     * @param key     : key used to store the value
     * @brief Method to get the trailer braking value from shared preference.
     */
    public static int getTrailerBrakingValueFromSharedPreference(Context context, String key) {
        int value = 0;
        SharedPreferences pref = context.getSharedPreferences(
            VehicleControlServiceConstants.VEHICLE_SERVICE_PREFS_FILE, Context.MODE_PRIVATE);
        value = pref.getInt(key, -1);
        return value;
    }

    /**
     * @param context :context
     * @param key     :key
     * @param value   : value
     * @brief This method is used to save trailer braking current value to shared preference.
     */
    public static void saveTrailerBrakingCurrentValueToSharedPreference(Context context, String key, int value) {
        SharedPreferences pref = context.getSharedPreferences(
            VehicleControlServiceConstants.VEHICLE_SERVICE_PREFS_FILE, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();
        editor.putInt(key, value);
        editor.commit();
    }

    /**
     * @param context : current context
     * @param key     : key used to store the value
     * @brief Method to get the value to sharedpreference .
     */
    public static boolean getBooleanValueFromSharedPreference(Context context, String key) {
        boolean status = false;
        SharedPreferences pref = context.getSharedPreferences(
            VehicleControlServiceConstants.VEHICLE_SERVICE_PREFS_FILE, Context.MODE_PRIVATE);
        status = pref.getBoolean(key, false);
        return status;
    }

    /**
     * @param context : current context
     * @param key     : key used to store the value
     * @brief Method to get the value to sharedpreference .
     */
    public static int getValueFromSharedPreference(Context context, String key) {
        int value = 0;
        SharedPreferences pref = context.getSharedPreferences(
            VehicleControlServiceConstants.VEHICLE_SERVICE_PREFS_FILE, Context.MODE_PRIVATE);
        value = pref.getInt(key, 0);
        return value;
    }

    /**
     * @param context : current context
     * @param key     : key used to store the value
     * @brief Method to get the value to sharedpreference .
     */
    public static long getLongValueFromSharedPreference(Context context, String key) {
        long value = 0;
        SharedPreferences pref = context.getSharedPreferences(
            VehicleControlServiceConstants.VEHICLE_SERVICE_PREFS_FILE, Context.MODE_PRIVATE);
        value = pref.getLong(key, 0);
        return value;
    }

    /**
     * @param context : current context
     * @param key     : key used to store the value
     * @brief Method to get the value to sharedpreference .
     */
    public static long getLongValueFromSharedPreference(Context context, String key, int defaultValue) {
        long value = 0;
        SharedPreferences pref = context.getSharedPreferences(
            VehicleControlServiceConstants.VEHICLE_SERVICE_PREFS_FILE, Context.MODE_PRIVATE);
        pref.getLong(key, defaultValue);
        return value;
    }

    /**
     * @return sDefaultYear returns the default year value in int
     * @brief method to fetch the assgined default year
     */
    public static int getDefaultYear() {
        return sDefaultYear;
    }

    /**
     * @param defaultYear : value to set default year
     * @brief Method to set the default year
     */
    public static void setDefaultYear(int defaultYear) {
        sDefaultYear = defaultYear;
    }

    /**
     * @return int : Radio Off Delay value
     * @brief Method to get Radio Off Delay Value value as per the value.
     */
    public int getRadioOffDelayValue() {
        entryLog();
        int settingValue = mPropertyValueMap.get(
            VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY);
        int value;
        switch (settingValue) {
            case VsmServiceInterfaceConstants.RadioOffDelayOptions.RADIO_OFF_DELAY_ZERO_MIN:
                value = VehicleServiceConstants.RadioOffDelayId.ZERO_MIN;
                break;
            case VsmServiceInterfaceConstants.RadioOffDelayOptions.RADIO_OFF_DELAY_FOURTY_FIVE_SEC:
                value = VehicleServiceConstants.RadioOffDelayId.FOURTY_FIVE_SEC;
                break;
            case VsmServiceInterfaceConstants.RadioOffDelayOptions.RADIO_OFF_DELAY_FIVE_MIN:
                value = VehicleServiceConstants.RadioOffDelayId.FIVE_MIN;
                break;
            case VsmServiceInterfaceConstants.RadioOffDelayOptions.RADIO_OFF_DELAY_TEN_MIN:
                value = VehicleServiceConstants.RadioOffDelayId.TEN_MIN;
                break;
            default:
                value = VehicleServiceConstants.RadioOffDelayId.ZERO_MIN;
                break;
        }
        exitLog();
        return value;
    }

    /**
     * @param settingId : camera ID
     * @return String : Camera Package name
     * @brief Method to the Camera Package name
     */
    public String getCameraPackageName(int settingId) {
        entryLog();
        String packageId;
        switch (settingId) {
            case VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA:
                packageId = ApplicationSupport.PACKAGE_CAMERA_BACKUPCAM;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA:
                packageId = ApplicationSupport.PACKAGE_CAMERA_SURROUND;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA:
                packageId = ApplicationSupport.PACKAGE_CAMERA_FORWARD;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA:
                packageId = ApplicationSupport.PACKAGE_CAMERA_TRG;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA:
                packageId = ApplicationSupport.PACKAGE_CAMERA_CARGO;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA:
                packageId = ApplicationSupport.PACKAGE_CAMERA_TRAILER_SURROUND;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1:
                packageId = ApplicationSupport.PACKAGE_CAMERA_AUX_1;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2:
                packageId = ApplicationSupport.PACKAGE_CAMERA_AUX_2;
                break;
            default:
                packageId = null;
                break;
        }
        TraceLog.log(Log.INFO, VehicleControlServiceConstants.TAG,
            "getCameraPackageName settingId : " + settingId + ", packageId : "
                + packageId);
        exitLog();
        return packageId;
    }

    /**
     * @brief Method to get the DdPopupShowing status.
     */
    public boolean getmShortcutDdPopup() {
        return mDdPopupDisplaying;
    }

    /**
     * @brief Method to set the Dd popup status.
     * @param  mDdPopupDisplaying : value of status
     */
    public void setmShortcutDdPopup(boolean mDdPopupDisplaying) {
        this.mDdPopupDisplaying = mDdPopupDisplaying;
    }

    /**
     * @brief Method to get the IgnitionPopupShowing status.
     */
    public int getmIsIgnitionPopupShowing() {
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_GET_IGNITION_POPUP_STATUS,
                "mIsIgnitionPopupShowing:" + mIsIgnitionPopupShowing);
        return mIsIgnitionPopupShowing;
    }

    /**
     * @brief Method to set the ignition popup status.
     * @param  mIsIgnitionPopupShowing : value of status
     */
    public void setmIsIgnitionPopupShowing(int mIsIgnitionPopupShowing) {
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_SET_IGNITION_POPUP_STATUS,
                "mIsIgnitionPopupShowing:" + mIsIgnitionPopupShowing);
        this.mIsIgnitionPopupShowing = mIsIgnitionPopupShowing;
    }

    /**
     * @brief Method to check IPC vehicle setup2 kind.
     * @return boolean : Return true if it is IPC vehicle setup2 kind.
     */
    public boolean isIpcVehicleSetup2Kind(int kind) {
        boolean isIpcVehicleSetup2Kind;
        switch (kind) {
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_DEFAULT_RIDE_HEIGHT:
            case VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT_WL23:
            case VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_MPH_WL23:
            case VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_KPH_WL23:
            case VsmServiceInterfaceConstants.Kind.AUX_ONE_TYPE:
            case VsmServiceInterfaceConstants.Kind.AUX_ONE_POWER_SOURCE:
            case VsmServiceInterfaceConstants.Kind.AUX_ONE_RECALL_LAST_STATE:
            case VsmServiceInterfaceConstants.Kind.AUX_TWO_TYPE:
            case VsmServiceInterfaceConstants.Kind.AUX_TWO_POWER_SOURCE:
            case VsmServiceInterfaceConstants.Kind.AUX_TWO_RECALL_LAST_STATE:
            case VsmServiceInterfaceConstants.Kind.AUX_THREE_TYPE:
            case VsmServiceInterfaceConstants.Kind.AUX_THREE_POWER_SOURCE:
            case VsmServiceInterfaceConstants.Kind.AUX_THREE_RECALL_LAST_STATE:
            case VsmServiceInterfaceConstants.Kind.AUX_FOUR_TYPE:
            case VsmServiceInterfaceConstants.Kind.AUX_FOUR_POWER_SOURCE:
            case VsmServiceInterfaceConstants.Kind.AUX_FOUR_RECALL_LAST_STATE:
            case VsmServiceInterfaceConstants.Kind.AUX_FIVE_TYPE:
            case VsmServiceInterfaceConstants.Kind.AUX_FIVE_POWER_SOURCE:
            case VsmServiceInterfaceConstants.Kind.AUX_FIVE_RECALL_LAST_STATE:
            case VsmServiceInterfaceConstants.Kind.AUX_SIX_TYPE:
            case VsmServiceInterfaceConstants.Kind.AUX_SIX_POWER_SOURCE:
            case VsmServiceInterfaceConstants.Kind.AUX_SIX_RECALL_LAST_STATE:
            case VsmServiceInterfaceConstants.Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS:
                isIpcVehicleSetup2Kind = true;
                break;

            default:
                isIpcVehicleSetup2Kind = false;
                break;
        }
        return isIpcVehicleSetup2Kind;
    }

    /**
     * @return int : Actual Trailer Name Hmi Value
     * @brief Method to get Actual Trailer Name as per the value.
     */
    public int getActualTrailerNameHmiValue(int currentTrailerName) {
        int value = VsmServiceConstants.INVALID_INDEX;
        if (isDT25()) {
            switch (currentTrailerName) {
                case VsmServiceConstants.TrailerSettingsTrailerNameDT25.HORSE:
                    value = VsmServiceConstants.TrailerSettingsTrailerNameDT25.HORSE
                            - VehicleServiceConstants.INITIAL_VALUE_ONE;
                    break;
                case VsmServiceConstants.TrailerSettingsTrailerNameDT25.LIVESTOCK:
                    value = VsmServiceConstants.TrailerSettingsTrailerNameDT25.LIVESTOCK
                            - VehicleServiceConstants.INITIAL_VALUE_ONE;
                    break;
                case VsmServiceConstants.TrailerSettingsTrailerNameDT25.MOTORCYCLE:
                    value = VsmServiceConstants.TrailerSettingsTrailerNameDT25.MOTORCYCLE
                            - VehicleServiceConstants.INITIAL_VALUE_ONE;
                    break;
                case VsmServiceConstants.TrailerSettingsTrailerNameDT25.SNOWMOBILE:
                    value = VsmServiceConstants.TrailerSettingsTrailerNameDT25.SNOWMOBILE
                            - VehicleServiceConstants.INITIAL_VALUE_ONE;
                    break;
                case VsmServiceConstants.TrailerSettingsTrailerNameDT25.TRAVEL:
                    value = VsmServiceConstants.TrailerSettingsTrailerNameDT25.TRAVEL
                            - VehicleServiceConstants.INITIAL_VALUE_ONE;
                    break;
                case VsmServiceConstants.TrailerSettingsTrailerNameDT25.UTILITY:
                    value = VsmServiceConstants.TrailerSettingsTrailerNameDT25.UTILITY
                            - VehicleServiceConstants.INITIAL_VALUE_ONE;
                    break;
                default:
                    value = currentTrailerName;
            }
        }
        return value;
    }

    /**
     * @brief Method to get Current Trailer Num for TTPM.
     * @param  settingValue : value of trailer num
     * @return byte : Return byte value of trailer num for TTPM.
     */
    public byte getTrailerNumForTtpm(int settingValue) {
        byte value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
        if (settingValue == VsmServiceConstants.TrailerSettingsCurrentTrailer.T1) {
            value = CpuComServiceConstants.TrailerSettingsCurrentTrailer.T1;
        } else if (settingValue == VsmServiceConstants.TrailerSettingsCurrentTrailer.T2) {
            value = CpuComServiceConstants.TrailerSettingsCurrentTrailer.T2;
        } else if (settingValue == VsmServiceConstants.TrailerSettingsCurrentTrailer.T3) {
            value = CpuComServiceConstants.TrailerSettingsCurrentTrailer.T3;
        } else if (settingValue == VsmServiceConstants.TrailerSettingsCurrentTrailer.T4) {
            value = CpuComServiceConstants.TrailerSettingsCurrentTrailer.T4;
        } else {
            TraceLog.log(Log.INFO, "TRAILER_SETTING_CURRENT_TRAILER", "NOT EXPECTED VALUE");
        }
        return value;
    }

    /**
     * @brief Method to get Trailer speed Constant.
     * @return byte : ReturnTrailer speed Constant.
     */
    public double getTrailerSpeedConst() {
        double vehicleSpeedConst;
        if (isDT25()) {
            vehicleSpeedConst = VehicleServiceConstants.VEHICLE_SPEED_THREE_MPH_TO_KMPH_DT25;
        } else {
            vehicleSpeedConst = VehicleServiceConstants.VEHICLE_SPEED_THREE_MPH_TO_KMPH;
        }
        return vehicleSpeedConst;
    }

    /**
     * @brief Method to check SSS kinds for connected profile.
     * @return boolean : Return true if it is System Settings kind.
     */
    public boolean isSystemSettingsKindForConnectedProfile(int kind) {
        boolean isSystemSettingKind;
        switch (kind) {
            case VsmServiceInterfaceConstants.Kind.LANGUAGE:
            case VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24:
            case VsmServiceInterfaceConstants.Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER:
            case VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER:
                isSystemSettingKind = true;
                break;

            default:
                isSystemSettingKind = false;
                break;
        }
        return isSystemSettingKind;
    }

}
