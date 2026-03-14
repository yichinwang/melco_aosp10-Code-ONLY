/**
 * @file PropertyValueConstant.java
 * @brief Contains property name corresponding with property value.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED.
 * @author Sarita
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.common;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.UnitsCpuComConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 * Contains property name corresponding with property value
 */

public class PropertyValueConstant implements IPropertyValueConstant {

    /**
     * Member variable to hold the static instance of PropertyValueConstant.
     */
    public static final PropertyValueConstant PROPERTY_VALUE_CONSTANT = new PropertyValueConstant();

    /**
     * Member variable to hold the instance of hash map containing kind and value
     */
    private HashMap<Integer, Integer> mProprtyValue;

    /**
     * Member variable to hold the value of default language
     */
    private int mDefaultLanguage = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default display units
     */
    private int mDefaultDisplayUnits = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default market area
     */
    private int mDefaultMarketArea = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default country code
     */
    private int mDefaultCountryCode = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default odo unit
     */
    private int mDefaultOdoUnit = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default time format
     */
    private int mDefaultTimeFormat = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default Distance Unit
     */
    private int mDefaultDistanceUnit = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default Consumption Unit
     */
    private int mDefaultConsumptionUnit = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default Temperature Unit
     */
    private int mDefaultTemperatureUnit = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default Pressure Unit
     */
    private int mDefaultPressureUnit = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default Speed Unit
     */
    private int mDefaultSpeedUnit = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default Ev Consumption Unit
     */
    private int mDefaultEvConsumptionUnit = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default DoorAutoUnlockOnExit
     */
    private int mDefaultDoorAutoUnlockOnExit = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default DoorAutoDoorLocks
     */
    private int mDefaultDoorAutoDoorLocks = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default ForwardCollisionWarning
     */
    private int mDefaultForwardCollisionWarning = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default FlashLightsWithLock
     */
    private int mDefaultLightFlashLightsWithLock = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default ForwardCollisionSensitivity
     */
    private int mDefaultForwardCollisionSensitivity = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default ForwardCollisionSensitivity
     */
    private int mThirdRowPowerLockout = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default Unitset menu
     */
    private int mUnitSet = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the default value of Rear Guidance Cargo Light.
     */
    private int mRearGuidanceCargoLight = VsmServiceInterfaceConstants.INVALID_VALUE;


    /**
     * Member variable to hold the value of default LightGreenLightsLevel
     */
    private int mDefaultLightGreenLightsLevel = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default LightHeadLightOffDelay
     */
    private int mDefaultLightHeadLightOffDelay = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default SafetyLaneSenseWarning
     */
    private int mDefaultSafetyLaneSenseWarning = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default SafetyLaneSenseStrength
     */
    private int mDefaultSafetyLaneSenseStrength = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default DoorsRemoteDoorUnlock
     */
    private int mDefaultDoorsRemoteDoorUnlock = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default SwdSetting
     */
    private int mDefaultSwdSetting = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default DoorsSoundHornWithLockUnlock
     */
    private int mDefaultDoorsSoundHornWithLockUnlock = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default SafetyTrafficSignAssist
     */
    private int mDefaultSafetyTrafficSignAssist = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default SafetyTrafficSignAssistWarning
     */
    private int mDefaultSafetyTrafficSignAssistWarning = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default SafetyIntelligentSpeedLimiter
     */
    private int mDefaultSafetyIntelligentSpeedLimiter = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default SafetyNewSpeedZoneIndication
     */
    private int mDefaultSafetyNewSpeedZoneIndication = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default DrowsyDriverAlert
     */
    private int mDefaultDrowsyDriverAlert = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default DoorsSoundHornWithRemoteStart
     */
    private int mDefaultDoorsSoundHornWithRemoteStart = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default AutoOnDriverComfort
     */
    private int mDefaultAutoOnDriverComfort = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default AutoHighBeam
     */
    private int mDefaultLightAutoHighBeam = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default InteriorAmbientLight
     */
    private int mDefaultLightInteriorAmbientLight = VsmServiceInterfaceConstants.INITIAL_VALUE;

    /**
     * Member variable to hold the value of default SdwChimeVolume
     */
    private int mDefaultSdwChimeVolume = VsmServiceInterfaceConstants.INITIAL_VALUE;

    /**
     * Member variable to hold the value of default PassiveEntry
     */
    private int mDefaultDoorPassiveEntry = VsmServiceInterfaceConstants.INITIAL_VALUE;

    /**
     * Member variable to hold the value of default RainSensor
     */
    private int mDefaultMirrorRainSensor = VsmServiceInterfaceConstants.INITIAL_VALUE;

    /**
     * Member variable to hold the value of default HeadlightSensitivity
     */
    private int mDefaultLightHeadlightSensitivity = VsmServiceInterfaceConstants.INITIAL_VALUE;

    /**
     * Member variable to hold the value of default DaytimeRunningLights
     */
    private int mDefaultLightDrl = VsmServiceInterfaceConstants.INITIAL_VALUE;

    /**
     * Member variable to hold the value of default GreetingLight
     */
    private int mDefaultLightGreetingLight = VsmServiceInterfaceConstants.INITIAL_VALUE;

    /**
     * Member variable to hold the value of default CorneringLight
     */
    private int mDefaultLightCorneringLight = VsmServiceInterfaceConstants.INITIAL_VALUE;

    /**
     * Member variable to hold the value of default AutoParkBrake
     */
    private int mDefaultBrakeAutoParkBrake = VsmServiceInterfaceConstants.INITIAL_VALUE;

    /**
     * Member variable to hold the value of default EPBMaintananceMode
     */
    private int mDefaultEpbMaintananceMode = VsmServiceInterfaceConstants.INITIAL_VALUE;

    /**
     * Member variable to hold the value of default CameraBackupDelay
     */
    private int mDefaultCameraBackupDelay = VsmServiceInterfaceConstants.INITIAL_VALUE;

    /**
     * Member variable to hold the value of default CameraBackupGuideLines
     */
    private int mDefaultCameraBackupGuideLines = VsmServiceInterfaceConstants.INITIAL_VALUE;

    /**
     * Member variable to hold the value of default BlindSpotAlert
     */
    private int mDefaultBlindSpotAlert = VsmServiceInterfaceConstants.INITIAL_VALUE;

    /**
     * Member variable to hold the value of default break service
     */
    private int mDefaultBreakService = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default Geo location
     */
    private int mDefaultGeolocation = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default active lane management
     */
    private int mDefaultActiveLaneManagement = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default active lane management strength
     */
    private int mDefaultActiveLaneManagementStrength = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default mirror auto fold
     */
    private int mDefaultMirrorAutoFold = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default Phone Repetition
     */
    private int mDefaultPhoneRepetition = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default Phone Repetition
     */
    private int mDefaultNavRepetition = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default brake serice
     */
    private int mDefaultBrakeService = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default pedestrian emergency brake
     */
    private int mDefaultPeBrake = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default traffic sign information
     */
    private int mDefaultTrafficSignInfo = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default frwd collision sensitivity.
     */
    private int mDefaultKeysenseFrwdClnSensitvty = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default frwd collision sensitivity.
     */
    private int mDefaultKeysenseFrwdClnWarning = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default keysense maximum speed limit
     */
    private int mDefaultKeysenseMaxVehicleSpeed = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of Headlight with Wipers
     */
    private int mDefaultHeadlightsWithWipers = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default DisplayBrightnessOn
     */
    private int mDefaultDisplayBrightnessOn = VsmServiceInterfaceConstants.INVALID_VALUE;
    /**
     * Member variable to hold the value of default DisplayBrightnessOFF
     */
    private int mDefaultDisplayBrightnessOff = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default  pam alert mode
     */
    private int mPamAlertMode = VsmServiceInterfaceConstants.INVALID_VALUE;
    /**
     * Member variable to hold the value of default pam alert sound mode
     */
    private int mPamalertSoundMode = VsmServiceInterfaceConstants.INVALID_VALUE;
    /**
     * Member variable to hold the value of default Rear volume
     */
    private int mPamRearVol = VsmServiceInterfaceConstants.INVALID_VALUE;
    /**
     * Member variable to hold the value of default front volume
     */
    private int mPamAlertFrontVol = VsmServiceInterfaceConstants.INVALID_VALUE;


    /**
     * Member variable to hold the value of default keysense maximum speed limit
     */
    private int mKeySensePamAlertMode = VsmServiceInterfaceConstants.INVALID_VALUE;
    /**
     * Member variable to hold the value of default keysense maximum speed limit
     */
    private int mKeySensePamalertSoundMode = VsmServiceInterfaceConstants.INVALID_VALUE;
    /**
     * Member variable to hold the value of default keysense maximum speed limit
     */
    private int mKeySensePamRearVol = VsmServiceInterfaceConstants.INVALID_VALUE;
    /**
     * Member variable to hold the value of default keysense maximum speed limit
     */
    private int mKeySensePamAlertFrontVol = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default hand free power lift gage
     */
    private int mDefaultHandFreePowerLiftGage = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default chime volume
     */
    private int mDefaultChimeVolume = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of vehicle model
     */
    private int mVehicleModel = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default Welcome onboard
     */
    private int mDefaultWelcomeOnBoard = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default Rear Seat Alert
     */
    private int mDefaultRearSeatAlert = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Default Constructor
     */
    private PropertyValueConstant() {
        //Default Constructor
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        mProprtyValue = propertyValueMapConstant();
    }

    /**
     * @brief Method to get property value
     * @return HashMap : Instance of hash map containing kind and value
     */
    public HashMap<Integer, Integer> getProprtyValue() {
        return mProprtyValue;
    }

    /**
     * @brief Method to return static instance of PropertyValueConstant.
     * @return PropertyValueConstant : Static instance of PropertyValueConstant.
     */
    public static PropertyValueConstant getInstance() {
        entryLog();
        exitLog();
        return PROPERTY_VALUE_CONSTANT;
    }

    /**
     * @brief Contains property name corresponding with property value
     * @return HashMap : map list of property value.
     */
    public HashMap<Integer, Integer> propertyValueMapConstant() {
        entryLog();

        /**
         * @brief Member variable holds list of mapping data between property name and
         *        corresponding subcommand value
         */
        LinkedHashMap<Integer, Integer> map = new LinkedHashMap<>();

        map.put(VsmServiceInterfaceConstants.Kind.MAIN_SETTINGS, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.UNIT_SET,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_SPEED, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.TORQUE_UNIT, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.HP_UNITS, VehicleServiceConstants
            .INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.LIGHTS, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY,
            VehicleServiceConstants.ExternalLightSensorLevelId.LEVEL_1);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
            VehicleServiceConstants.HeadlightsOffDelayId.ZERO_SEC);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_ADAPTIVE_FRONT_LIGHTS,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING,
            VehicleServiceConstants.INITIAL_VALUE_THREE);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH,
            VehicleServiceConstants.DEFAULT_LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,
            VehicleServiceConstants.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_STEERING_DIRECTED_LIGHTS,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_DIP,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS,
                VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_SIGNATURE_LIGHTING,
                VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE,
            VsmServiceInterfaceConstants.CanArchitecture.P_NET);


        map.put(VsmServiceInterfaceConstants.Kind.MIRRORS, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR,
            VehicleServiceConstants.RainSensorLevelId.ENABLE);
        map.put(VsmServiceInterfaceConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE,
            VehicleServiceConstants.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.MIRROR_HEADLIGHTS_WITH_WIPERS,
            VehicleServiceConstants.INITIAL_VALUE_ONE);

        map.put(VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK,
            VehicleServiceConstants.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_FLASH_LIGHTS_WITH_LOCK,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY,
            VehicleServiceConstants.PassiveEntryIdPNet.ON);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION,
            VehicleServiceConstants.PassiveEntrySelection.APPROACH_DOOR);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK,
            VehicleServiceConstants.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_FIRST_PRESS_OF_KEY_FOB_UNLOCKS,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_UNLOCK,
            VehicleServiceConstants.PassiveEntryUnlockId.ALL);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_PERSONAL_SETTINGS_LINKED_TO_KEY_FOB,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_SLIDING_DOOR_ALERT,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_FLASH_LIGHTS_WITH_SLIDING_DOOR,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_SLIDING_DOOR,
            VehicleServiceConstants.INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_SOUND_HORN_WITH_LOWER,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_AERO_MODE,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_TIRE_JACK_MODE,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_AUXILIARY_MODE,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_TRANSPORT_MODE,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_WHEEL_ALIGNMENT,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_DEFAULT_RIDE_HEIGHT,
                VehicleServiceConstants.INITIAL_VALUE_ONE);

        map.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_EASY_EXIT_SEAT,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind
            .KEY_OFF_OPTIONS_DOORS_ON_KEY_OFF_POWER_DELAY, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind
            .KEY_OFF_OPTIONS_DOORS_OFF_KEY_OFF_POWER_DELAY, VehicleServiceConstants
            .INITIAL_VALUE);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_RADIO_OFF_DELAY_SET_DEFAULT);
        map.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_HEAD_LIGHT_OFF_DELAY,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_AUTO_ENTRY_EXIT_SUSPENSION,
            VehicleServiceConstants.INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.DNA_MESSAGE_MAIN, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DNA_MESSAGE, VehicleServiceConstants
            .INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_SIDE_DISTANCE_WARNING,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_CHIME_VOLUME,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_AUTOMATIC_EMERGENCY_BRAKING,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST,
            VehicleServiceConstants.TrafficSignAssistId.ON);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
            VehicleServiceConstants.TrafficSignWarn.VISUAL);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
            VehicleServiceConstants.NewSpeedIndication.VISUAL);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER_W_OUT_CONFIRMATION,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_ACTIVE_LANE_MANAGEMENT,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.TRAILER_LENGTH_STATUS,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_POST_COLLISION_BRAKING,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_ELECTRIC_POWER_STEERING_DEFAULT,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_PADDLE_SHIFTERS,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_POWER_SIDE_STEP,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_HILL_START_ASSIST,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT,
            VehicleServiceConstants.DrowsyAlert.ON);
        map.put(VsmServiceInterfaceConstants.Kind.SEAT_BELT_PULL,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.STEERING_WHEEL_VIBRATION,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE,
                VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT,
                VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT_WL23,
                VehicleServiceConstants.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.BLIND_SPOT_ALERT_WARNING_POPUP,
                VsmServiceInterfaceConstants.INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.RESET, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.RESET_APP_DRAWER_TO_DEFAULT_ORDER,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.RESET_CLEAR_PERSONAL_DATA,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.RESET_MODEM_RESET, VehicleServiceConstants
            .INITIAL_VALUE);


        map.put(VsmServiceInterfaceConstants.Kind.KEY_SENSE, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.TRAILER_MAIN_SETTING, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING, VehicleServiceConstants
            .INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV, VehicleServiceConstants
            .INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_BLIND_SPOT_ALERT,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED,
            VehicleServiceConstants.KEYSENSE_MAXIMUM_VEHICLE_SPEED_INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
            VehicleServiceConstants.ForwardCollisionWarningId.AUDIO_AND_BREAK);
        map.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
            VehicleServiceConstants.ForwardCollisionSensitivityId.MED);
        map.put(VsmServiceInterfaceConstants.Kind
            .KEYSENSE_FORWARD_COLLISION_WARNING_ACTIVE_BREAKING, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind
            .KEYSENSE_FORWARD_COLLISION_SENSITIVITY, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind
            .KEYSENSE_FORWARD_COLLISION_WARNING, VehicleServiceConstants
            .INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.REPLACE_SINGLE_TIRE, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SET_TARGET_TIRE_PRESSURE, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DELETE_TIRE_SETTINGS, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.CLEAR_TRLR_TPM_SETTINGS, VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.NUMBER_OF_AXLES, VehicleServiceConstants.INITIAL_VALUE_TWO);
        map.put(VsmServiceInterfaceConstants.Kind.NUMBER_OF_TIRES, VehicleServiceConstants.INITIAL_VALUE_FOUR);
        map.put(VsmServiceInterfaceConstants.Kind.SET_NUMBER_OF_AXLES, VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SET_NUMBER_OF_TIRES, VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.PROGRAM_SINGLE_TPM, VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.START_TPM_PROGRAMMING, VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.STOP_TPM_PROGRAMMING, VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SET_TRLR_TPM_PRESS_BSM, VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SET_TRLR_TPM_PRESS_LSM, VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.PNET_PROXI_TRAILER_TPM, VehicleServiceConstants.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.PNET_PROXI_ITBM, VehicleServiceConstants.INITIAL_VALUE_ONE);

        map.put(VsmServiceInterfaceConstants.Kind.SET_TRLR_TPM_PRESS,
            VehicleServiceConstants.TARGET_TIRE_PRESSURE_INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.LanguageId.ITALIAN, VehicleServiceConstants
            .LanguageId.ITALIAN);
        map.put(VsmServiceInterfaceConstants.LanguageId.DEUTSCH, VehicleServiceConstants
            .LanguageId.DEUTSCH);
        map.put(VsmServiceInterfaceConstants.LanguageId.ENGLISH, VehicleServiceConstants
            .LanguageId.ENGLISH);
        map.put(VsmServiceInterfaceConstants.LanguageId.ESPANOL, VehicleServiceConstants
            .LanguageId.ESPANOL);
        map.put(VsmServiceInterfaceConstants.LanguageId.FRANCAIS, VehicleServiceConstants
            .LanguageId.FRANCAIS);
        map.put(VsmServiceInterfaceConstants.LanguageId.PORTUGUES, VehicleServiceConstants
            .LanguageId.PORTUGUES);
        map.put(VsmServiceInterfaceConstants.LanguageId.POLISH, VehicleServiceConstants
            .LanguageId.POLISH);
        map.put(VsmServiceInterfaceConstants.LanguageId.DUTCH, VehicleServiceConstants
            .LanguageId.DUTCH);
        map.put(VsmServiceInterfaceConstants.LanguageId.BRAZILIAN, VehicleServiceConstants
            .LanguageId.BRAZILIAN);
        map.put(VsmServiceInterfaceConstants.LanguageId.TURKISH, VehicleServiceConstants
            .LanguageId.TURKISH);
        map.put(VsmServiceInterfaceConstants.LanguageId.MEXICAN, VehicleServiceConstants
            .LanguageId.MEXICAN);
        map.put(VsmServiceInterfaceConstants.LanguageId.ENGLISH_US, VehicleServiceConstants
            .LanguageId.ENGLISH_US);
        map.put(VsmServiceInterfaceConstants.LanguageId.CANADIAN, VehicleServiceConstants
            .LanguageId.CANADIAN);
        map.put(VsmServiceInterfaceConstants.LanguageId.RUSSIAN, VehicleServiceConstants
            .LanguageId.RUSSIAN);
        map.put(VsmServiceInterfaceConstants.LanguageId.CHINESE, VehicleServiceConstants
            .LanguageId.CHINESE);
        map.put(VsmServiceInterfaceConstants.LanguageId.JAPANESE, VehicleServiceConstants
            .LanguageId.JAPANESE);
        map.put(VsmServiceInterfaceConstants.LanguageId.KOREAN, VehicleServiceConstants
            .LanguageId.KOREAN);
        map.put(VsmServiceInterfaceConstants.LanguageId.ARABIC, VehicleServiceConstants
            .LanguageId.ARABIC);
        map.put(VsmServiceInterfaceConstants.LanguageId.CZECH, VehicleServiceConstants
            .LanguageId.CZECH);
        map.put(VsmServiceInterfaceConstants.LanguageId.SLOVAK, VehicleServiceConstants
            .LanguageId.SLOVAK);
        map.put(VsmServiceInterfaceConstants.LanguageId.HUNGARIAN, VehicleServiceConstants
            .LanguageId.HUNGARIAN);


        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_MODE, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON,
            VehicleServiceConstants.INITIAL_VALUE_FOUR);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF,
            VehicleServiceConstants.INITIAL_VALUE_EIGHT);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.THEME_MODE, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.TOUCH_SCREEN_BEEP, VehicleServiceConstants
            .INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SHOW_MAIN_CATEGORY_BAR_LABELS,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SYSTEM_TEXT_SIZE, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.READY_TO_DRIVE_POP_UP,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_SELEC_TERRAIN_THEME,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_SELEC_TRACK_THEME,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_JEEP_1, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_JEEP_2, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_JEEP_3, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_JEEP_4, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_FIAT_1, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_FIAT_2, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_FIAT_3, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_FIAT_4, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION, VehicleServiceConstants
            .INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_NAV_TURN_BY_TURN, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS,
            VehicleServiceConstants.INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.PHONE_REPETITION,
                VehicleServiceConstants.INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.CLOCK_AND_DATE, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SYNC_TIME_WITH_GPS, VehicleServiceConstants
            .INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.SET_TIME_HOURS, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SET_TIME_MINUTES, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SHOW_TIME_IN_STATUS_BAR,
            VehicleServiceConstants.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.SET_DATE, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SET_DATE_DAY, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SET_DATE_MONTH, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SET_DATE_YEAR, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DATE_DD_MM_YY, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DATE_MM_DD_YY, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DATE_YY_MM_DD, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.TIME_CONVERSION, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.ACCESSIBILITY_SETTINGS,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VIDEO_BUTTON_PLAYBACK,
            VehicleServiceConstants.INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.GEOLOCATION, VehicleServiceConstants
            .INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.SOFTWARE_UPDATES, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SOFTWARE_DOWNLOADS_OVER_WIFI,
            VehicleServiceConstants.INITIAL_VALUE);


        map.put(VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind
            .ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH, VehicleServiceConstants
            .INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind
            .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_WARNING, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind
            .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind
                .AUTOMATIC_EMERGENCY_FORWORD_COLLISION_WARNING_ACTIVE_BREAKING,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.AUTOMATIC_EMERGENCY_BRAKING_ACTIVE_BRAKING,
            VehicleServiceConstants.INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.BRAKES, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.BRAKES_HOLD_N_GO, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE,
            VehicleServiceConstants.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_STATUS,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_HMI_INDICATION,
            VehicleServiceConstants.INITIAL_VALUE);


        map.put(VsmServiceInterfaceConstants.Kind.NOTIFICATION, VehicleServiceConstants
            .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.NOTIFICATION_NEW_TEXT_MSG_POPUP,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.NOTIFICATION_MISSED_CALLS_MESSAGE,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.NOTIFICATION_NAVIGATION_POPUP,
            VehicleServiceConstants.INITIAL_VALUE);


        map.put(VsmServiceInterfaceConstants.Kind.SDW_SETTING,
            VehicleServiceConstants.SdwId.SOUND);
        map.put(VsmServiceInterfaceConstants.Kind.SDW_CHIME_VOLUME,
            VehicleServiceConstants.INITIAL_VALUE_ONE);

        map.put(VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3,
            VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED);
        map.put(VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4,
            VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED);

        map.put(VsmServiceInterfaceConstants.Kind.PHONE_POPUPS_DISPLAYED_IN_CLUSTER,
            VsmServiceInterfaceConstants.INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.AUTO_ON_RADIO,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.RADIO_OFF_WITH_DOOR,
            VehicleServiceConstants.INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.HOUR_MODE,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,
            VehicleServiceConstants.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
            VehicleServiceConstants.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.LAST_MODE,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME,
            VehicleServiceConstants.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME,
            VehicleServiceConstants.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE,
            VehicleServiceConstants.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND,
            VehicleServiceConstants.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_SOUND_DISPLAY_MODE,
            VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK,
            VehicleServiceConstants.INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.CAMERA_DYNAMIC_GRID,
            VehicleServiceConstants.INITIAL_VALUE_ONE);

        map.put(VsmServiceInterfaceConstants.Kind.LANGUAGE,
            VehicleServiceConstants.INITIAL_VALUE_TWO);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_UNITS,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.PROXI_MARKET_AREA,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
            VsmServiceInterfaceConstants.INVALID_VALUE);


        map.put(VsmServiceInterfaceConstants.Kind.ACT_LANE_MGT,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.ACT_LANE_MGT_STRENGTH,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.AUTO_SHOW_OFF_ROAD,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.BACKUP_CAMERA_DELAY,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES,
            VehicleServiceConstants.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.CALL_ACTION,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.CALL_REQUEST,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.CLEAR_PERSONAL_DATA,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.EASY_EXIT_D,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.ENG_OFF_PWR_DELAY,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.FL_VS_TLM,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.FL_HS_TLM,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.FR_HS_TLM,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.FR_VS_TLM,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.FORWARD_CAMERA_GUIDELINES,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.HP_UNITS,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.HSW_TLM,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.STEERING_WHEEL_VIBRATION,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_ACCENT_LIGHTING,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.MOTORIZED_BELT,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.NIGHT_VISION,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.PRIVACY_MODE,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.PROXIMITY_WU,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.READY_TO_DRIVE_POP_UP,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.STEER_FEEL,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SVC_DELAY,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SVC_GUIDELINES,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.THEFT_ALARM_NOTIFICATION,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.TIRE_FILL_ALERT,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.TORQUE_UNIT,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.TRAIL_NAME,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VIRTUAL_WALL,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.WIFI,
            VsmServiceInterfaceConstants.INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.TSR_ENABLE,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.POWER_LEVEL,
            VehicleServiceConstants.INITIAL_VALUE_THREE);
        map.put(VsmServiceInterfaceConstants.Kind.PROFILE_NUMBER,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.PROFILE_SAVE_RECALL,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.AUDIO_REPETITION,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.RESTORE_APP_WL,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.RESTORE_DEFAULT_SETTINGS_WL,
            VsmServiceInterfaceConstants.INITIAL_VALUE);


        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO,
            VsmServiceInterfaceConstants.INVALID_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_FDBK,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_MODE,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.BACK_LIGHT_LEVEL,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_PROX_CHIME,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.STEER_DIRECT_LIGHTS,
            VsmServiceInterfaceConstants.INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_FRONT_AXLE,
            VehicleServiceConstants.TIRE_INFLATE_INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_REAR_AXLE,
            VehicleServiceConstants.TIRE_INFLATE_INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_1,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_1,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_2,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_2,
                VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SAVED_TIRE_PRESSURE_FRONT_AXLE,
                VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SAVED_TIRE_PRESSURE_REAR_AXLE,
                VsmServiceInterfaceConstants.INVALID_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.HEATED_SEAT_FL_STATUS,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.HEATED_SEAT_FR_STATUS,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VENTED_SEAT_FL_STATUS,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VENTED_SEAT_FR_STATUS,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.HEATED_STEERING_WHEEL_STATUS,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.E_SAVE,
            VsmServiceInterfaceConstants.INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.E_CHARGE_SOC_RANGE,
            VehicleServiceConstants.TargetBatteryLevel.FORTY);
        map.put(VsmServiceInterfaceConstants.Kind.BRAKES_SETTINGS_ENTERED,
            VsmServiceInterfaceConstants.INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.RESET_TRIP_A,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.RESET_TRIP_B,
            VsmServiceInterfaceConstants.INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.BRAKES_BRAKE_SERVICE,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.PROXI_ODO_UNITS_CHANGE,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.FCW_STATE,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.FCW_BRK_ON,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.KEY_SENSE_TEEN_KEY_PRESENCE,
            VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.PRNDL_DISP,
            VsmServiceInterfaceConstants.PRNDL_DISP_SNA);
        map.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_SCREEN_OFF,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CAMERA_TAB,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS_SHORTCUT,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_SHORTCUT,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE_SHORTCUT,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.TRAILER_ONE,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.TRAILER_TWO,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.TRAILER_THREE,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.TRAILER_FOUR,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT_WL23,
                VehicleServiceConstants.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_MPH_WL23,
                VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_KPH_WL23,
                VehicleServiceConstants.INITIAL_VALUE);

        //CACSS11006
        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA,
            VsmServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.AUX_SWITCHES, VehicleServiceConstants
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.AUX_ONE, VehicleServiceConstants
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.AUX_TWO, VehicleServiceConstants
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.AUX_THREE, VehicleServiceConstants
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.AUX_FOUR, VehicleServiceConstants
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.AUX_FIVE, VehicleServiceConstants
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.AUX_SIX, VehicleServiceConstants
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.AUX_ONE_TYPE, VehicleServiceConstants
                .INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.AUX_TWO_TYPE, VehicleServiceConstants
                .INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.AUX_THREE_TYPE, VehicleServiceConstants
                .INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.AUX_FOUR_TYPE, VehicleServiceConstants
                .INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.AUX_FIVE_TYPE, VehicleServiceConstants
                .INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.AUX_SIX_TYPE, VehicleServiceConstants
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.AUX_ONE_POWER_SOURCE, VehicleServiceConstants
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.AUX_TWO_POWER_SOURCE, VehicleServiceConstants
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.AUX_THREE_POWER_SOURCE, VehicleServiceConstants
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.AUX_FOUR_POWER_SOURCE, VehicleServiceConstants
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.AUX_FIVE_POWER_SOURCE, VehicleServiceConstants
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.AUX_SIX_POWER_SOURCE, VehicleServiceConstants
                .INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.AUX_ONE_RECALL_LAST_STATE,
                VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.AUX_TWO_RECALL_LAST_STATE,
                VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.AUX_THREE_RECALL_LAST_STATE,
                VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.AUX_FOUR_RECALL_LAST_STATE,
                VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.AUX_FIVE_RECALL_LAST_STATE,
                VehicleServiceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.AUX_SIX_RECALL_LAST_STATE,
                VehicleServiceConstants.INITIAL_VALUE);

        if (mDefaultBrakeService != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.BRAKES_BRAKE_SERVICE, mDefaultBrakeService);
        }

        if (mDefaultTrafficSignInfo != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION, mDefaultTrafficSignInfo);
        }

        if (mDefaultPeBrake != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT, mDefaultPeBrake);
        }

        if (mDefaultLanguage != VsmServiceInterfaceConstants.INVALID_VALUE) {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "mDefaultLanguage Map" + mDefaultLanguage);
            map.put(VsmServiceInterfaceConstants.Kind.LANGUAGE, mDefaultLanguage);
        }

        if (mDefaultDisplayUnits != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_UNITS, mDefaultDisplayUnits);
        }

        if (mDefaultMarketArea != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.PROXI_MARKET_AREA, mDefaultMarketArea);
        }

        if (mDefaultTimeFormat != VsmServiceInterfaceConstants.INVALID_VALUE) {
            TraceLog.log(Log.WARN, "TIMERESET", "mDefaultTimeFormat " + mDefaultTimeFormat);
            map.put(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24, mDefaultTimeFormat);
        }

        if (mUnitSet != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.UNIT_SET, mUnitSet);
        }

        if (mRearGuidanceCargoLight != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS,
                    mRearGuidanceCargoLight);
        }

        if (mDefaultDistanceUnit != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE, mDefaultDistanceUnit);
        }

        if (mDefaultConsumptionUnit != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION, mDefaultConsumptionUnit);
        }

        if (mDefaultTemperatureUnit != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE, mDefaultTemperatureUnit);
        }

        if (mDefaultPressureUnit != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE, mDefaultPressureUnit);
        }

        if (mDefaultSpeedUnit != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.UNITS_SPEED, mDefaultSpeedUnit);
        }

        if (mDefaultEvConsumptionUnit != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION, mDefaultEvConsumptionUnit);
        }

        if (mDefaultDoorAutoUnlockOnExit != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT, mDefaultDoorAutoUnlockOnExit);
        }

        if (mDefaultDoorAutoDoorLocks != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS, mDefaultDoorAutoDoorLocks);
        }

        if (mDefaultForwardCollisionWarning != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING, mDefaultForwardCollisionWarning);
        }

        if (mDefaultLightFlashLightsWithLock != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK, mDefaultLightFlashLightsWithLock);
        }

        if (mDefaultForwardCollisionSensitivity != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                mDefaultForwardCollisionSensitivity);
        }

        if (mDefaultKeysenseFrwdClnSensitvty != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY,
                mDefaultKeysenseFrwdClnSensitvty);
        }

        if (mDefaultKeysenseFrwdClnWarning != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_WARNING,
                mDefaultKeysenseFrwdClnWarning);
        }

        if (mDefaultKeysenseMaxVehicleSpeed != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind
                .KEYSENSE_MAXIMUM_VEHICLE_SPEED, mDefaultKeysenseMaxVehicleSpeed);
        }

        if (mDefaultHeadlightsWithWipers != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind
                .LIGHT_HEADLIGHTS_WITH_WIPERS, mDefaultHeadlightsWithWipers);
        }

        if (mPamAlertMode != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind
                .PAM_ALERT_MODE, mPamAlertMode);
        }
        if (mPamalertSoundMode != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind
                .PAM_ALERT_SOUND_DISPLAY_MODE, mPamalertSoundMode);
        }
        if (mPamAlertFrontVol != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind
                .PAM_ALERT_FRONT_VOLUME, mPamAlertFrontVol);
        }
        if (mPamRearVol != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind
                .PAM_ALERT_REAR_VOLUME, mPamRearVol);
        }
        if (mKeySensePamAlertMode != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind
                .KEY_SENSE_PAM_ALERT_MODE, mKeySensePamAlertMode);
        }
        if (mKeySensePamalertSoundMode != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind
                .PAM_ALERT_SOUND_DISPLAY_MODE, mKeySensePamalertSoundMode);
        }
        if (mKeySensePamAlertFrontVol != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind
                .KEY_SENSE_PAM_ALERT_FRONT_VOLUME, mKeySensePamAlertFrontVol);
        }
        if (mKeySensePamRearVol != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind
                .KEY_SENSE_PAM_ALERT_REAR_VOLUME, mKeySensePamRearVol);
        }

        if (mDefaultLightGreenLightsLevel != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL, mDefaultLightGreenLightsLevel);
        }

        if (mDefaultLightHeadLightOffDelay != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY, mDefaultLightHeadLightOffDelay);
        }

        if (mDefaultSafetyLaneSenseWarning != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING, mDefaultSafetyLaneSenseWarning);
        }

        if (mDefaultSafetyLaneSenseStrength != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH, mDefaultSafetyLaneSenseStrength);
        }

        if (mDefaultDoorsRemoteDoorUnlock != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK, mDefaultDoorsRemoteDoorUnlock);
        }

        if (mDefaultSwdSetting != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.SDW_SETTING, mDefaultSwdSetting);
        }

        if (mDefaultDoorsSoundHornWithLockUnlock != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK,
                mDefaultDoorsSoundHornWithLockUnlock);
        }

        if (mDefaultSafetyTrafficSignAssist != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST, mDefaultSafetyTrafficSignAssist);
        }

        if (mDefaultSafetyTrafficSignAssistWarning != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                mDefaultSafetyTrafficSignAssistWarning);
        }

        if (mDefaultSafetyIntelligentSpeedLimiter != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER_W_OUT_CONFIRMATION,
                mDefaultSafetyIntelligentSpeedLimiter);
        }

        if (mDefaultSafetyNewSpeedZoneIndication != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
                mDefaultSafetyNewSpeedZoneIndication);
        }

        if (mDefaultDrowsyDriverAlert != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT, mDefaultDrowsyDriverAlert);
        }

        if (mDefaultDoorsSoundHornWithRemoteStart != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
                mDefaultDoorsSoundHornWithRemoteStart);
        }

        if (mDefaultAutoOnDriverComfort != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT, mDefaultAutoOnDriverComfort);
        }

        if (mThirdRowPowerLockout != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT, mThirdRowPowerLockout);
        }

        if (mDefaultLightAutoHighBeam != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS, mDefaultLightAutoHighBeam);
        }

        if (mDefaultLightInteriorAmbientLight != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind
                .LIGHT_INTERIOR_AMBIENT_LIGHTING, mDefaultLightInteriorAmbientLight);
        }

        if (mDefaultSdwChimeVolume != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.SAFETY_CHIME_VOLUME, mDefaultSdwChimeVolume);
        }

        if (mDefaultDoorPassiveEntry != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY, mDefaultDoorPassiveEntry);
        }

        if (mDefaultMirrorRainSensor != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR, mDefaultMirrorRainSensor);
        }

        if (mDefaultLightHeadlightSensitivity != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY, mDefaultLightHeadlightSensitivity);
        }

        if (mDefaultLightDrl != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS, mDefaultLightDrl);
        }

        if (mDefaultLightGreetingLight != VsmServiceInterfaceConstants.INITIAL_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS, mDefaultLightGreetingLight);
        }

        if (mDefaultLightCorneringLight != VsmServiceInterfaceConstants.INITIAL_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS, mDefaultLightCorneringLight);
        }

        if (mDefaultBrakeAutoParkBrake != VsmServiceInterfaceConstants.INITIAL_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE, mDefaultBrakeAutoParkBrake);
        }

        if (mDefaultEpbMaintananceMode != VsmServiceInterfaceConstants.INITIAL_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE, mDefaultEpbMaintananceMode);
        }

        if (mDefaultCameraBackupDelay != VsmServiceInterfaceConstants.INITIAL_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.BACKUP_CAMERA_DELAY, mDefaultCameraBackupDelay);
        }

        if (mDefaultCameraBackupGuideLines != VsmServiceInterfaceConstants.INITIAL_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind
                .PARK_VIEW_CAMERA_ACTIVE_GUIDELINES, mDefaultCameraBackupGuideLines);
        }

        if (mDefaultBlindSpotAlert != VsmServiceInterfaceConstants.INITIAL_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT, mDefaultBlindSpotAlert);
        }

        if (mDefaultGeolocation != VsmServiceInterfaceConstants.INITIAL_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.GEOLOCATION, mDefaultGeolocation);
        }

        if (mDefaultActiveLaneManagement != VsmServiceInterfaceConstants.INITIAL_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind
                .ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT, mDefaultActiveLaneManagement);
        }

        if (mDefaultActiveLaneManagementStrength != VsmServiceInterfaceConstants.INITIAL_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind
                .ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH, mDefaultActiveLaneManagementStrength);
        }

        if (mDefaultMirrorAutoFold != VsmServiceInterfaceConstants.INITIAL_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind
                .MIRROR_AUTO_FOLD, mDefaultMirrorAutoFold);
        }

        if (mDefaultPhoneRepetition != VsmServiceInterfaceConstants.INITIAL_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind
                .DISPLAY_PHONE_REPETITION, mDefaultPhoneRepetition);
        }

        if (mDefaultNavRepetition != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind
                .NAVIGATION_REPETITION, mDefaultNavRepetition);
        }

        if (mDefaultOdoUnit != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.PROXI_ODO_UNITS_CHANGE, mDefaultOdoUnit);
        }

        if (mDefaultHandFreePowerLiftGage != VsmServiceInterfaceConstants.INITIAL_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind
                .DOORS_HANDS_FREE_POWER_LIFT_GATE, mDefaultHandFreePowerLiftGage);
        }

        if (mDefaultChimeVolume != VsmServiceInterfaceConstants.INITIAL_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.SDW_CHIME_VOLUME, mDefaultChimeVolume);
        }

        if (mDefaultWelcomeOnBoard != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND, mDefaultWelcomeOnBoard);
        }

        if (mDefaultDisplayBrightnessOff != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF, mDefaultDisplayBrightnessOff);
        }
        if (mDefaultDisplayBrightnessOn != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON, mDefaultDisplayBrightnessOn);
        }

        exitLog();
        return map;
    }

    /**
     * @brief Setter method for language
     * @param language : Default language value
     */
    public void setDefaultLanguage(int language) {
        entryLog();
        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "setDefaultLanguage PVC" + language);
        if (!new Util().isPNetArchitecture()) {
            mDefaultLanguage = language;
            mProprtyValue.put(VsmServiceInterfaceConstants.Kind.LANGUAGE, language);
        }
        exitLog();
    }

    /**
     * @brief Setter method for Display Unit
     * @param displayUnits : Default display unit value
     */
    public void setDefaultDisplayUnits(int displayUnits) {
        entryLog();
        mDefaultDisplayUnits = displayUnits;
        mProprtyValue.put(VsmServiceInterfaceConstants.Kind.DISPLAY_UNITS, displayUnits);
        setDefaultUnitValue();
        exitLog();
    }

    /**
     * @brief Setter method for Vehicle model
     * @param vehicleModel : current vehilce modle
     */
    public void setVehicleModel(int vehicleModel) {
        entryLog();
        mVehicleModel = vehicleModel;
        exitLog();
    }


    /**
     * @brief Setter method for Market Area
     * @param marketArea : Default Market Area value
     */
    public void setDefaultMarketArea(int marketArea) {
        entryLog();
        mDefaultMarketArea = marketArea;
        mProprtyValue.put(VsmServiceInterfaceConstants.Kind.PROXI_MARKET_AREA, marketArea);
        exitLog();
    }

    /**
     * @brief Setter method for Market Area
     * @param countryCode : Default country code value
     */
    public void setDefaultCountryCode(int countryCode) {
        entryLog();
        mDefaultCountryCode = countryCode;
        mProprtyValue.put(VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE, countryCode);
        exitLog();
    }

    /**
     * @brief Setter method for Market Area
     * @param countryCode : Default country code value
     */
    public void setDefaultCountryCodeForKeysenseMaximumVehicleSpeed(int countryCode) {
        entryLog();
        mProprtyValue.put(VsmServiceInterfaceConstants.Kind.COUNTRY_CODE_PNET_VEHICLE, countryCode);
        exitLog();
    }

    /**
     * @brief Setter method for odo unit changes availability
     * @param odoUnitChangeValue : present or absent value
     */
    public void setOdoUnitChangeValue(int odoUnitChangeValue) {
        entryLog();
        mDefaultOdoUnit = odoUnitChangeValue;
        mProprtyValue.put(VsmServiceInterfaceConstants.Kind.PROXI_ODO_UNITS_CHANGE, odoUnitChangeValue);
        exitLog();
    }

    /**
     * @brief Method to get default unit value
     */
    private void setDefaultUnitValue() {
        entryLog();
        int displayUnit = mProprtyValue.get(VsmServiceInterfaceConstants.Kind.DISPLAY_UNITS);

        UnitsCpuComConstants unitsConstants = new UnitsCpuComConstants();

        switch (displayUnit) {
            case VsmServiceInterfaceConstants.DisplayUntisUnit.METRIC_A:

                if ((mVehicleModel == VsmServiceInterfaceConstants.VehicleModel.BEV
                    || mVehicleModel == VsmServiceInterfaceConstants.VehicleModel.DUCATO)
                    && mDefaultMarketArea == VsmServiceInterfaceConstants.MarketAreaProxy.EMEA) {
                    setDefaultConsumptionUnit(VehicleServiceConstants.UnitFuelConsumption.MILES_PER_GALLON_US);
                } else {
                    setDefaultConsumptionUnit(VehicleServiceConstants.UnitFuelConsumption.LITRES_PER_100KM);
                }
                setDefaultDistanceUnit(unitsConstants.getDistanceValue(VsmServiceInterfaceConstants
                    .Units.DISTANCE_KM));
                setDefaultTemperatureUnit(unitsConstants.getTemperatureValue(
                    VsmServiceInterfaceConstants.Units.TEMPERATURE_CELSIUS));
                if (new Util().isPNetArchitecture()) {
                    setDefaultPressureUnit(unitsConstants.getPressurePnetValue(
                            VsmServiceInterfaceConstants.Units.PRESSURE_BAR));
                } else {
                    setDefaultPressureUnit(unitsConstants.getPressureValue(
                            VsmServiceInterfaceConstants.Units.PRESSURE_BAR));
                }
                setDefaultSpeedUnit(VsmServiceConstants.INITIAL_VALUE);
                setDefaultEvConsumptionUnit(VsmServiceConstants.INITIAL_VALUE_ONE);
                break;
            case VsmServiceInterfaceConstants.DisplayUntisUnit.METRIC_B:
                // As per the CACAQ-11427 If it's LATAM region - Fuel Consumption options
                // display not depend to Distance_Unit value.
                if ((mVehicleModel == VsmServiceInterfaceConstants.VehicleModel.COMPASS
                    || mVehicleModel == VsmServiceInterfaceConstants.VehicleModel.D_UV
                    || mVehicleModel == VsmServiceInterfaceConstants.VehicleModel.B_UV
                    || mVehicleModel == VsmServiceInterfaceConstants.VehicleModel.FASTBACK
                    || mVehicleModel == VsmServiceInterfaceConstants.VehicleModel.TORO_MCA
                    || mVehicleModel == VsmServiceInterfaceConstants.VehicleModel.RENEGADE)
                    && mDefaultMarketArea == VsmServiceInterfaceConstants.MarketAreaProxy.LATAM) {
                    setDefaultConsumptionUnit(VehicleServiceConstants.UnitFuelConsumption.MILES_PER_GALLON);
                } else {
                    setDefaultConsumptionUnit(VehicleServiceConstants.UnitFuelConsumption.KM_PER_LITRE);
                }
                setDefaultDistanceUnit(unitsConstants.getDistanceValue(VsmServiceInterfaceConstants
                    .Units.DISTANCE_KM));
                setDefaultTemperatureUnit(unitsConstants.getTemperatureValue(
                    VsmServiceInterfaceConstants.Units.TEMPERATURE_CELSIUS));
                if (new Util().isPNetArchitecture()) {
                    setDefaultPressureUnit(unitsConstants.getPressurePnetValue(
                            VsmServiceInterfaceConstants.Units.PRESSURE_PSI));
                } else {
                    setDefaultPressureUnit(unitsConstants.getPressureValue(
                            VsmServiceInterfaceConstants.Units.PRESSURE_PSI));
                }
                setDefaultSpeedUnit(VsmServiceConstants.INITIAL_VALUE);
                setDefaultEvConsumptionUnit(VsmServiceConstants.INITIAL_VALUE);
                break;
            case VsmServiceInterfaceConstants.DisplayUntisUnit.IMPERIAL:
                setDefaultConsumptionUnit(VehicleServiceConstants.UnitFuelConsumption.MILES_PER_GALLON);
                setDefaultDistanceUnit(unitsConstants.getDistanceValue(
                    VsmServiceInterfaceConstants.Units.DISTANCE_MI));
                setDefaultTemperatureUnit(unitsConstants.getTemperatureValue(
                    VsmServiceInterfaceConstants.Units.TEMPERATURE_CELSIUS));
                if (new Util().isPNetArchitecture()) {
                    setDefaultPressureUnit(unitsConstants.getPressurePnetValue(
                            VsmServiceInterfaceConstants.Units.PRESSURE_BAR));
                } else {
                    setDefaultPressureUnit(unitsConstants.getPressureValue(
                            VsmServiceInterfaceConstants.Units.PRESSURE_BAR));
                }
                setDefaultSpeedUnit(VsmServiceConstants.INITIAL_VALUE_ONE);
                setDefaultEvConsumptionUnit(VsmServiceConstants.DEFAULT_SETTING_VALUE_INDEX_THIRD);
                break;
            case VsmServiceInterfaceConstants.DisplayUntisUnit.US:
                setDefaultConsumptionUnit(VehicleServiceConstants.UnitFuelConsumption.MILES_PER_GALLON_US);
                setDefaultDistanceUnit(unitsConstants.getDistanceValue(
                    VsmServiceInterfaceConstants.Units.DISTANCE_MI));
                setDefaultTemperatureUnit(unitsConstants.getTemperatureValue(
                    VsmServiceInterfaceConstants.Units.TEMPERATURE_FAHRENHEIT));
                if (new Util().isPNetArchitecture()) {
                    setDefaultPressureUnit(unitsConstants.getPressurePnetValue(
                            VsmServiceInterfaceConstants.Units.PRESSURE_PSI));
                } else {
                    setDefaultPressureUnit(unitsConstants.getPressureValue(
                            VsmServiceInterfaceConstants.Units.PRESSURE_PSI));
                }
                setDefaultSpeedUnit(VsmServiceConstants.INITIAL_VALUE_ONE);
                setDefaultEvConsumptionUnit(VsmServiceConstants.DEFAULT_SETTING_VALUE_INDEX_FIFTH);
                break;
            default:
                break;

        }
        exitLog();
    }

    /**
     * @brief Setter method for Time format
     * @param timeFormat : Default Time format value
     */
    public void setDefaultTimeFormat(int timeFormat) {
        entryLog();
        mDefaultTimeFormat = timeFormat;
        if (!new Util().isPNetArchitecture()) {
            mProprtyValue.put(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24, timeFormat);
        }
        exitLog();
    }

    /**
     * @brief Setter method for Distance Unit
     * @param distanceUnit : Default Distance Unit value
     */
    public void setDefaultDistanceUnit(int distanceUnit) {
        entryLog();
        mDefaultDistanceUnit = distanceUnit;
        if (!new Util().isPNetArchitecture()) {
            mProprtyValue.put(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE, distanceUnit);
        }
        exitLog();
    }

    /**
     * @brief Setter method for Consumption Unit
     * @param consumptionUnit : Default Consumption Unit value
     */
    public void setDefaultConsumptionUnit(int consumptionUnit) {
        entryLog();
        mDefaultConsumptionUnit = consumptionUnit;
        if (!new Util().isPNetArchitecture()) {
            mProprtyValue.put(VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION, consumptionUnit);
        }
        exitLog();
    }

    /**
     * @brief Setter method for Temperature Unit
     * @param temperatureUnit : Default Temperature Unit value
     */
    public void setDefaultTemperatureUnit(int temperatureUnit) {
        entryLog();
        mDefaultTemperatureUnit = temperatureUnit;
        if (!new Util().isPNetArchitecture()) {
            mProprtyValue.put(VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE, temperatureUnit);
        }
        exitLog();
    }

    /**
     * @brief Setter method for Pressure Unit
     * @param pressureUnit : Default Pressure Unit value
     */
    public void setDefaultPressureUnit(int pressureUnit) {
        entryLog();
        mDefaultPressureUnit = pressureUnit;
        if (!new Util().isPNetArchitecture()) {
            mProprtyValue.put(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE, pressureUnit);
        }
        exitLog();
    }

    /**
     * @brief Setter method for Speed Unit
     * @param speedUnit : Default Speed Unit value
     */
    public void setDefaultSpeedUnit(int speedUnit) {
        entryLog();

        mDefaultSpeedUnit = speedUnit;
        if (!new Util().isPNetArchitecture()) {
            mProprtyValue.put(VsmServiceInterfaceConstants.Kind.UNITS_SPEED, speedUnit);
        }
        exitLog();
    }

    /**
     * @brief Setter method for Ev Consumption Unit
     * @param evConsumptionUnitUnit : Default Ev Consumption Unit value
     */
    public void setDefaultEvConsumptionUnit(int evConsumptionUnitUnit) {
        entryLog();
        mDefaultEvConsumptionUnit = evConsumptionUnitUnit;
        if (!new Util().isPNetArchitecture()) {
            mProprtyValue.put(VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION, evConsumptionUnitUnit);
        }
        exitLog();
    }

    /**
     * @brief Method to get Default Unit value
     */
    public int getDefaultDisplayUnitValue() {
        entryLog();
        exitLog();
        return mDefaultDisplayUnits;
    }

    /**
     * @brief Method to get Time Format default value
     * @return int : Time Format default value.
     */
    @Override
    public int getTimeFormatDefaultValue() {
        int timeFormat = VehicleServiceConstants.INITIAL_VALUE;
        if (mDefaultTimeFormat != VsmServiceInterfaceConstants.INVALID_VALUE) {
            timeFormat = mDefaultTimeFormat;
        }
        return timeFormat;
    }

    /**
     * @brief Setter method set default value based on Vehicle model
     * @param kind : kind
     * @param value : value
     */
    public void setDefaultValue(int kind, int value) {
        entryLog();
        mProprtyValue.put(kind, value);

        switch (kind) {
            case VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT:
                mDefaultDoorAutoUnlockOnExit = value;
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS:
                mDefaultDoorAutoDoorLocks = value;
                break;
            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING:
                mDefaultForwardCollisionWarning = value;
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK:
                mDefaultLightFlashLightsWithLock = value;
                break;
            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY:
                mDefaultForwardCollisionSensitivity = value;
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL:
                mDefaultLightGreenLightsLevel = value;
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY:
                mDefaultLightHeadLightOffDelay = value;
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING:
                mDefaultSafetyLaneSenseWarning = value;
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH:
                mDefaultSafetyLaneSenseStrength = value;
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK:
                mDefaultDoorsRemoteDoorUnlock = value;
                break;
            case VsmServiceInterfaceConstants.Kind.SDW_SETTING:
                mDefaultSwdSetting = value;
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK:
                mDefaultDoorsSoundHornWithLockUnlock = value;
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST:
                mDefaultSafetyTrafficSignAssist = value;
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING:
                mDefaultSafetyTrafficSignAssistWarning = value;
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER_W_OUT_CONFIRMATION:
                mDefaultSafetyIntelligentSpeedLimiter = value;
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION:
                mDefaultSafetyNewSpeedZoneIndication = value;
                break;
            case VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT:
                mDefaultDrowsyDriverAlert = value;
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START:
                mDefaultDoorsSoundHornWithRemoteStart = value;
                break;
            case VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT:
                mDefaultAutoOnDriverComfort = value;
                break;
            case VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT:
                mThirdRowPowerLockout = value;
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS:
                mDefaultLightAutoHighBeam = value;
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING:
                mDefaultLightInteriorAmbientLight = value;
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_CHIME_VOLUME:
                mDefaultSdwChimeVolume = value;
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY:
                mDefaultDoorPassiveEntry = value;
                break;
            case VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR:
                mDefaultMirrorRainSensor = value;
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY:
                mDefaultLightHeadlightSensitivity = value;
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS:
                mDefaultLightDrl = value;
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS:
                mDefaultLightGreetingLight = value;
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS:
                mDefaultLightCorneringLight = value;
                break;
            case VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE:
                mDefaultBrakeAutoParkBrake = value;
                break;
            case VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE:
                mDefaultEpbMaintananceMode = value;
                break;
            case VsmServiceInterfaceConstants.Kind.BACKUP_CAMERA_DELAY:
                mDefaultCameraBackupDelay = value;
                break;
            case VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES:
                mDefaultCameraBackupGuideLines = value;
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT:
                mDefaultBlindSpotAlert = value;
                break;
            case VsmServiceInterfaceConstants.Kind.GEOLOCATION:
                mDefaultGeolocation = value;
                break;
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH:
                mDefaultActiveLaneManagementStrength = value;
                break;
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT:
                mDefaultActiveLaneManagement = value;
                break;
            case VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD:
                mDefaultMirrorAutoFold = value;
                break;
            case VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION:
                mDefaultPhoneRepetition = value;
                break;
            case VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION:
                mDefaultNavRepetition = value;
                break;
            case VsmServiceInterfaceConstants.Kind.BRAKES_BRAKE_SERVICE:
                mDefaultBrakeService = value;
                break;
            case VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT:
                mDefaultPeBrake = value;
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION:
                mDefaultTrafficSignInfo = value;
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE:
                mDefaultHandFreePowerLiftGage = value;
                break;
            case VsmServiceInterfaceConstants.Kind.SDW_CHIME_VOLUME:
                mDefaultChimeVolume = value;
                break;
            case VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND:
                mDefaultWelcomeOnBoard = value;
                break;
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY:
                mDefaultKeysenseFrwdClnSensitvty = value;
                break;
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_WARNING:
                mDefaultKeysenseFrwdClnWarning = value;
                break;
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED:
                mDefaultKeysenseMaxVehicleSpeed = value;
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS:
                mDefaultHeadlightsWithWipers = value;
                break;
            case VsmServiceInterfaceConstants.Kind.UNIT_SET:
                mUnitSet = value;
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS:
                mRearGuidanceCargoLight = value;
                break;
            case VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF:
                mDefaultDisplayBrightnessOff = value;
                break;
            case VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON:
                mDefaultDisplayBrightnessOn = value;
                break;
            default:
                break;
        }
        exitLog();
    }
}
