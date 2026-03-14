/**
 * @file      PropertyValueConstant.java
 * @brief     Contains property name corresponding with property value .
 * @copyright COPYRIGHT (C) 2VsmServiceConstants.INITIAL_VALUE18 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sarita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.constant.VsmServiceConstants;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.Calendar;
import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 * Contains property name corresponding with property value
 */

public class PropertyValueConstant {

    /**
     * Member variable to hold the static instance of PropertyValueConstant.
     */
    public static final PropertyValueConstant PROPERTY_VALUE_CONSTANT = new PropertyValueConstant();

    /**
     * Member variable to hold the instance of hash map containing kind and value
     */
    private HashMap<Integer, Integer> mProprtyValue;

    /**
     * Member variable to hold the value of default Geo location
     */
    private int mDefaultGeoLocation = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default Phone repetition
     */
    private int mDefaultPhoneRepetition = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default country code
     */
    private int mProxiCountryCode = VsmServiceInterfaceConstants.INITIAL_VALUE;

    /**
     * Member variable to hold the value of default Phone repetition
     */
    private int mDefaultNavRepetition = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of date_time_offset
     */
    private int mDateTimeOffset = SystemSettingServiceConstant.INITIAL_VALUE;

    /**
     * Member variable to hold the value of default time format
     */
    private int mDefaultTimeFormat = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default DisplayBrightnessOn
     */
    private int mDefaultDisplayBrightnessOn = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default DisplayBrightnessOFF
     */
    private int mDefaultDisplayBrightnessOff = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default Fuel saver display
     */
    private int mDefaultFuelSaverDisplay = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the instance of hash map containing kind and value for MelcoId
     */
    private HashMap<String, Integer> mAccessoryMelcoIdMap;

    /**
     * Member variable to hold the instance of hash map containing kind and value for MelcoId Fcc Map
     */
    private HashMap<Integer, String> mMelcoIdFccMap;

    /**
     * Member variable to hold the value of default Welcome onboard
     */
    private int mDefaultWelcomeOnBoard = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Default Constructor
     */
    private PropertyValueConstant() {
        //Default Constructor
        this.mProprtyValue = propertyValueMapContant();
        this.mAccessoryMelcoIdMap = accessoryMelcoValueMapConstant();
        this.mMelcoIdFccMap = melcoFccValueMapConstant();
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
     * @brief Method to return Property Value
     * @return PropertyValueConstant : Propery Value.
     */
    public HashMap<Integer, Integer> getProprtyValue() {
        return mProprtyValue;
    }

    /**
     * @brief Method to return Accessory MelcoId Value
     * @return HashMap : Accessory MelcoId Map.
     */
    public HashMap<String, Integer> getAccessoryMelcoIdMap() {
        return mAccessoryMelcoIdMap;
    }

    /**
     * @brief Method to return MelcoId Fcc Map Value
     * @return HashMap : MelcoId Fcc Map.
     */
    public HashMap<Integer, String> getMelcoIdFccMap() {
        return mMelcoIdFccMap;
    }


    /**
     * @brief Contains property name corresponding with property value
     * @return HashMap : map list of property value.
     */
    public HashMap<Integer, Integer> propertyValueMapContant() {
        entryLog();

        /**
         * @brief Member variable holds list of mapping data between property name and
         *        corresponding subcommand value
         */
        LinkedHashMap<Integer, Integer> map = new LinkedHashMap<>();

        map.put(VsmServiceInterfaceConstants.Kind.MAIN_SETTINGS, SystemSettingServiceConstant
                .INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME,
                SystemSettingServiceConstant.INVALID_INT_VALUE);
        map.put(SysInterfaceConstant.Kind.THEME_MODE, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_SPEED, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_TORQUE, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_POWER, SystemSettingServiceConstant
                .INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.LIGHTS, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_STEERING_DIRECTED_LIGHTS,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_DIP,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS,
                SystemSettingServiceConstant.INITIAL_VALUE);


        map.put(VsmServiceInterfaceConstants.Kind.MIRRORS, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.MIRROR_HEADLIGHTS_WITH_WIPERS,
                SystemSettingServiceConstant.INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.TRAILER_REVERSE_GUIDANCE,
                SystemSettingServiceConstant.INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_FIRST_PRESS_OF_KEY_FOB_UNLOCKS,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_UNLOCK,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_PERSONAL_SETTINGS_LINKED_TO_KEY_FOB,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_SLIDING_DOOR_ALERT,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_FLASH_LIGHTS_WITH_SLIDING_DOOR,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_SLIDING_DOOR,
                SystemSettingServiceConstant.INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_SOUND_HORN_WITH_LOWER,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_AERO_MODE,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_TIRE_JACK_MODE,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_AUXILIARY_MODE,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_TRANSPORT_MODE,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_WHEEL_ALIGNMENT,
                SystemSettingServiceConstant.INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_EASY_EXIT_SEAT,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind
                .KEY_OFF_OPTIONS_DOORS_ON_KEY_OFF_POWER_DELAY, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind
                .KEY_OFF_OPTIONS_DOORS_OFF_KEY_OFF_POWER_DELAY, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_HEAD_LIGHT_OFF_DELAY,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_AUTO_ENTRY_EXIT_SUSPENSION,
                SystemSettingServiceConstant.INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.DNA_MESSAGE_MAIN, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DNA_MESSAGE, SystemSettingServiceConstant
                .INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_SIDE_DISTANCE_WARNING,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_CHIME_VOLUME, SystemSettingServiceConstant
                .INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.RESET, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.RESET_APP_DRAWER_TO_DEFAULT_ORDER,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_USER_ACTION,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.RESET_CLEAR_PERSONAL_DATA,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.RESET_CLEAR_PERSONAL_DATA_USER_ACTION,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.RESET_MODEM_RESET, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.RESET_WIFI_PASSWORD_PROJECTION,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.RESET_FACTORY_RESET,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.LICENSE_INFO_SYSTEM_WEBVIEW_LICENSES,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DEVELOPER_OPTIONS,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VERSION_BUILD_NUMBER,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SAM_STATUS,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.ENCRYPT_ENCRYPT_DEVICE,
                SystemSettingServiceConstant.INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.KEY_SENSE, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.KEY_SENSE_TEEN_KEY_PRESENCE,
                VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_BLIND_SPOT_ALERT,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind
                .KEYSENSE_FORWARD_COLLISION_WARNING_ACTIVE_BREAKING, SystemSettingServiceConstant
                .INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.LanguageId.ITALIAN, VsmServiceInterfaceConstants
                .LanguageId.ITALIAN);
        map.put(VsmServiceInterfaceConstants.LanguageId.DEUTSCH, VsmServiceInterfaceConstants
                .LanguageId.DEUTSCH);
        map.put(VsmServiceInterfaceConstants.LanguageId.ENGLISH, VsmServiceInterfaceConstants
                .LanguageId.ENGLISH);
        map.put(VsmServiceInterfaceConstants.LanguageId.ESPANOL, VsmServiceInterfaceConstants
                .LanguageId.ESPANOL);
        map.put(VsmServiceInterfaceConstants.LanguageId.FRANCAIS, VsmServiceInterfaceConstants
                .LanguageId.FRANCAIS);
        map.put(VsmServiceInterfaceConstants.LanguageId.PORTUGUES, VsmServiceInterfaceConstants
                .LanguageId.PORTUGUES);
        map.put(VsmServiceInterfaceConstants.LanguageId.POLISH, VsmServiceInterfaceConstants
                .LanguageId.POLISH);
        map.put(VsmServiceInterfaceConstants.LanguageId.DUTCH, VsmServiceInterfaceConstants
                .LanguageId.DUTCH);
        map.put(VsmServiceInterfaceConstants.LanguageId.BRAZILIAN, VsmServiceInterfaceConstants
                .LanguageId.BRAZILIAN);
        map.put(VsmServiceInterfaceConstants.LanguageId.TURKISH, VsmServiceInterfaceConstants
                .LanguageId.TURKISH);
        map.put(VsmServiceInterfaceConstants.LanguageId.MEXICAN, VsmServiceInterfaceConstants
                .LanguageId.MEXICAN);
        map.put(VsmServiceInterfaceConstants.LanguageId.ENGLISH_US, VsmServiceInterfaceConstants
                .LanguageId.ENGLISH_US);
        map.put(VsmServiceInterfaceConstants.LanguageId.CANADIAN, VsmServiceInterfaceConstants
                .LanguageId.CANADIAN);
        map.put(VsmServiceInterfaceConstants.LanguageId.RUSSIAN, VsmServiceInterfaceConstants
                .LanguageId.RUSSIAN);
        map.put(VsmServiceInterfaceConstants.LanguageId.CHINESE, VsmServiceInterfaceConstants
                .LanguageId.CHINESE);
        map.put(VsmServiceInterfaceConstants.LanguageId.JAPANESE, VsmServiceInterfaceConstants
                .LanguageId.JAPANESE);
        map.put(VsmServiceInterfaceConstants.LanguageId.KOREAN, VsmServiceInterfaceConstants
                .LanguageId.KOREAN);
        map.put(VsmServiceInterfaceConstants.LanguageId.ARABIC, VsmServiceInterfaceConstants
                .LanguageId.ARABIC);
        map.put(VsmServiceInterfaceConstants.LanguageId.CZECH, VsmServiceInterfaceConstants
                .LanguageId.CZECH);
        map.put(VsmServiceInterfaceConstants.LanguageId.SLOVAK, VsmServiceInterfaceConstants
                .LanguageId.SLOVAK);
        map.put(VsmServiceInterfaceConstants.LanguageId.HUNGARIAN, VsmServiceInterfaceConstants
                .LanguageId.HUNGARIAN);
        map.put(VsmServiceInterfaceConstants.Kind.LANGUAGE,
                SystemSettingServiceConstant.INITIAL_VALUE_TWO);

        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_MODE, SystemSettingServiceConstant
                .INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON,
                SystemSettingServiceConstant.INITIAL_VALUE_FOUR);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF,
                SystemSettingServiceConstant.INITIAL_VALUE_EIGHT);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_UNITS, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.TOUCH_SCREEN_BEEP, SystemSettingServiceConstant
                .INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SHOW_MAIN_CATEGORY_BAR_LABELS,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SYSTEM_TEXT_SIZE, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.READY_TO_DRIVE_POP_UP,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_SELEC_TERRAIN_THEME,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_SELEC_TRACK_THEME,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_JEEP_1, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_JEEP_2, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_JEEP_3, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_JEEP_4, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_FIAT_1, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_FIAT_2, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_FIAT_3, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_FIAT_4, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.AUDIO_REPETITION, SystemSettingServiceConstant
                .INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_NAV_TURN_BY_TURN, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.CLOCK_AND_DATE, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SYNC_TIME_WITH_GPS, SystemSettingServiceConstant
                .INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.SET_TIME_HOURS, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SET_TIME_MINUTES, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SHOW_TIME_IN_STATUS_BAR,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.SET_DATE, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SET_DATE_DAY, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SET_DATE_MONTH, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SET_DATE_YEAR, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DATE_DD_MM_YY, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DATE_MM_DD_YY, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DATE_YY_MM_DD, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.TIME_CONVERSION, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SHOW_TIME_DURING_SCREEN_OFF,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.SHOW_TIME_AND_DATE_DURING_SCREEN_OFF,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.ACCESSIBILITY_SETTINGS,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VIDEO_BUTTON_PLAYBACK,
                SystemSettingServiceConstant.INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.GEOLOCATION, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SOFTWARE_UPDATES, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SOFTWARE_DOWNLOADS_OVER_WIFI,
                SystemSettingServiceConstant.INITIAL_VALUE);


        map.put(VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind
                .ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH, SystemSettingServiceConstant
                .INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind
                .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_WARNING, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind
                .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind
                        .AUTOMATIC_EMERGENCY_FORWORD_COLLISION_WARNING_ACTIVE_BREAKING,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.AUTOMATIC_EMERGENCY_BRAKING_ACTIVE_BRAKING,
                SystemSettingServiceConstant.INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.BRAKES, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.BRAKES_HOLD_N_GO, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.BRAKES_BRAKE_SERVICE,
                SystemSettingServiceConstant.INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT,
                SystemSettingServiceConstant.INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.NOTIFICATION, SystemSettingServiceConstant
                .INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.NOTIFICATION_SOUND,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.NOTIFICATION_NEW_TEXT_MSG_POPUP,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.NOTIFICATION_MISSED_CALLS_MESSAGE,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.NOTIFICATION_NAVIGATION_POPUP,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.NOTIFICATION_TOUCH_KEY_SCREEN_EVENT,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);


        map.put(VsmServiceInterfaceConstants.Kind.SDW_SETTING,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SDW_CHIME_VOLUME,
                SystemSettingServiceConstant.INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3,
                VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED);
        map.put(VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4,
                VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED);

        map.put(VsmServiceInterfaceConstants.Kind.LOUDNESS,
                VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VOLUME_VOICE,
                VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VOLUME_PHONE,
                VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VOLUME_MEDIA,
                VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VOLUME_NAVIGATION,
                VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VOLUME_RINGTONE,
                VsmServiceInterfaceConstants.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.PHONE_POPUPS_DISPLAYED_IN_CLUSTER,
                VsmServiceInterfaceConstants.INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.AUTO_ON_RADIO,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.RADIO_OFF_WITH_DOOR,
                SystemSettingServiceConstant.INITIAL_VALUE);

        map.put(VsmServiceInterfaceConstants.Kind.SYSTEM_FCC_ID,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.OPENING_LINKS_INSTANT_APPS,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.ENCRYPT_IMPORT_CREDENTIALS,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.OPENING_LINKS_INSTALLED_APPS,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(SysInterfaceConstant.Kind.DEV_OPTION_AVAILABILITY,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.SIRIUS_XM_SETTINGS_AVAILABILITY,
                SystemSettingServiceConstant.INITIAL_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_AVAILABILITY,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_AVAILABILITY,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_AVAILABILITY,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_AVAILABILITY,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(SysInterfaceConstant.Kind.RADIO_REGIONAL_AVAILABILITY,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_AVAILABILITY,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_AVAILABILITY,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_AVAILABILITY,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_AVAILABILITY,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_AVAILABILITY,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_AVAILABILITY,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_AVAILABILITY,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_AVAILABILITY,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_AVAILABILITY,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_AVAILABILITY,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_AVAILABILITY,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_AVAILABILITY,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);

        map.put(SysInterfaceConstant.Kind.PHONE_REPETITION,
                SystemSettingServiceConstant.INITIAL_VALUE);

        map.put(SysInterfaceConstant.Kind.DATE_TIME_OFFSET, mDateTimeOffset);

        map.put(VsmServiceInterfaceConstants.Kind.PROXIMITY_WU,
                SystemSettingServiceConstant.INITIAL_VALUE);
        if (mDefaultGeoLocation != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.GEOLOCATION, mDefaultGeoLocation);
        }

        if (mDefaultPhoneRepetition != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION, mDefaultPhoneRepetition);
        }

        if (mDefaultNavRepetition != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION, mDefaultNavRepetition);
        }

        if (mProxiCountryCode != VsmServiceInterfaceConstants.INITIAL_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE, mProxiCountryCode);
        }

        if (mDefaultTimeFormat != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24, mDefaultTimeFormat);
        }

        if (mDefaultDisplayBrightnessOff != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF, mDefaultDisplayBrightnessOff);
        }

        if (mDefaultDisplayBrightnessOn != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON, mDefaultDisplayBrightnessOn);
        }

        if (mDefaultFuelSaverDisplay != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER, mDefaultFuelSaverDisplay);
        }

        map.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);

        map.put(VsmServiceInterfaceConstants.Kind.LANGUAGE_SET,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);

        map.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_SOUND_DISPLAY_MODE,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_USER_ACTION,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.DATE_TIME_OFFSET_INITIAL,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.FORWARD_CAMERA_GUIDELINES,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.PARK_VIEW_BACKUP_CAMERA_STATIC_GUIDELINES,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.NOTIFY_TIME_SETTING_COMPLETION,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.TBM_GPS_FAIL_STATUS,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.CAMERA_CHMSL_DYNAMIC_CENTERLINE,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.CAMERA_CHMSL_GUIDEANCELINE,
                SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        map.put(VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_MODE,
                SystemSettingServiceConstant.INITIAL_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_PROX_CHIME,
                SystemSettingServiceConstant.INITIAL_VALUE);

        if (mDefaultWelcomeOnBoard != VsmServiceInterfaceConstants.INVALID_VALUE) {
            map.put(VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND, mDefaultWelcomeOnBoard);
        }
        exitLog();
        return map;
    }


    /**
     *  @brief Method to set the current time and hours to map with properties.
     *  @return dateTimeMap : Reference to Date and time map.
     */
    public HashMap<String, Integer> accessoryMelcoValueMapConstant() {
        HashMap<String, Integer> map = new HashMap<>();

        map.put(SystemSettingServiceConstant.AccessoryId.NR_28,
                SystemSettingServiceConstant.MelcoId.WL_28);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_MY24_28,
                SystemSettingServiceConstant.MelcoId.WL_MY24_28);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_13,
                SystemSettingServiceConstant.MelcoId.REN_13);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_38,
                SystemSettingServiceConstant.MelcoId.MV_38);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_35,
                SystemSettingServiceConstant.MelcoId.MP_35);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_36,
                SystemSettingServiceConstant.MelcoId.M1_36);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_14,
                SystemSettingServiceConstant.MelcoId.TORO_14);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_40,
                SystemSettingServiceConstant.MelcoId.TORO_40);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_37,
                SystemSettingServiceConstant.MelcoId.M1_37);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_33,
                SystemSettingServiceConstant.MelcoId.MP_33);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_39,
                SystemSettingServiceConstant.MelcoId.MV_39);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_31,
                SystemSettingServiceConstant.MelcoId.M4_31);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_45,
                SystemSettingServiceConstant.MelcoId.REN_45);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_43,
                SystemSettingServiceConstant.MelcoId.WL_43);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_MY24_43,
                SystemSettingServiceConstant.MelcoId.WL_MY24_43);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_53,
                SystemSettingServiceConstant.MelcoId.ARGOX_53);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_41,
                SystemSettingServiceConstant.MelcoId.TORO_41);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_42,
                SystemSettingServiceConstant.MelcoId.DUCATO_42);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_46,
                SystemSettingServiceConstant.MelcoId.FAST_46);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_48,
                SystemSettingServiceConstant.MelcoId.DUV_48);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_29,
                SystemSettingServiceConstant.MelcoId.TIPO_29);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_50,
                SystemSettingServiceConstant.MelcoId.D2_DJ_50);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_MY23_50,
                SystemSettingServiceConstant.MelcoId.D2_DJ_MY23_50);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_52,
                SystemSettingServiceConstant.MelcoId.D2_DJ_52);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_MY23_52,
                SystemSettingServiceConstant.MelcoId.D2_DJ_MY23_52);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_49,
                SystemSettingServiceConstant.MelcoId.DS_49);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_51,
                SystemSettingServiceConstant.MelcoId.DS_51);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_50,
                SystemSettingServiceConstant.MelcoId.DT_50);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_MY23_50,
                SystemSettingServiceConstant.MelcoId.DT_MY23_50);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_52,
                SystemSettingServiceConstant.MelcoId.DT_52);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_MY23_52,
                SystemSettingServiceConstant.MelcoId.DT_MY23_52);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_54,
                SystemSettingServiceConstant.MelcoId.PROMASTER_54);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_55,
                SystemSettingServiceConstant.MelcoId.PROMASTER_55);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_56,
                SystemSettingServiceConstant.MelcoId.RU_56);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_57,
                SystemSettingServiceConstant.MelcoId.RU_57);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_58,
                SystemSettingServiceConstant.MelcoId.TORO_58);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_59,
                SystemSettingServiceConstant.MelcoId.ARGOX_59);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_61,
                SystemSettingServiceConstant.MelcoId.REN_61);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_62,
                SystemSettingServiceConstant.MelcoId.REN_62);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_66,
                SystemSettingServiceConstant.MelcoId.MP_66);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_MY23_56,
                SystemSettingServiceConstant.MelcoId.RU_MY23_56);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_MY25_79,
                SystemSettingServiceConstant.MelcoId.DT_MY25_79);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_MY25_80,
                SystemSettingServiceConstant.MelcoId.DT_MY25_80);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_MY25_79_T_R,
                SystemSettingServiceConstant.MelcoId.DT_MY25_79);
        map.put(SystemSettingServiceConstant.AccessoryId.NR_MY25_80_T_R,
                SystemSettingServiceConstant.MelcoId.DT_MY25_80);
        return map;
    }

    /**
     *  @brief Method to set the current time and hours to map with properties.
     *  @return dateTimeMap : Reference to Date and time map.
     */
    public HashMap<Integer, String> melcoFccValueMapConstant() {
        HashMap<Integer, String> map = new HashMap<>();

        map.put(SystemSettingServiceConstant.MelcoId.WL_28,
                SystemSettingServiceConstant.FccId.WL_28);
        map.put(SystemSettingServiceConstant.MelcoId.WL_MY24_28,
                SystemSettingServiceConstant.FccId.WL_MY24_28);
        map.put(SystemSettingServiceConstant.MelcoId.REN_13,
                SystemSettingServiceConstant.FccId.REN_13);
        map.put(SystemSettingServiceConstant.MelcoId.MV_38,
                SystemSettingServiceConstant.FccId.MV_38);
        map.put(SystemSettingServiceConstant.MelcoId.MP_35,
                SystemSettingServiceConstant.FccId.MP_35);
        map.put(SystemSettingServiceConstant.MelcoId.M1_36,
                SystemSettingServiceConstant.FccId.M1_36);
        map.put(SystemSettingServiceConstant.MelcoId.TORO_14,
                SystemSettingServiceConstant.FccId.TORO_14);
        map.put(SystemSettingServiceConstant.MelcoId.TORO_40,
                SystemSettingServiceConstant.FccId.TORO_40);
        map.put(SystemSettingServiceConstant.MelcoId.M1_37,
                SystemSettingServiceConstant.FccId.M1_37);
        map.put(SystemSettingServiceConstant.MelcoId.MP_33,
                SystemSettingServiceConstant.FccId.MP_33);
        map.put(SystemSettingServiceConstant.MelcoId.MV_39,
                SystemSettingServiceConstant.FccId.MV_39);
        map.put(SystemSettingServiceConstant.MelcoId.M4_31,
                SystemSettingServiceConstant.FccId.M4_31);
        map.put(SystemSettingServiceConstant.MelcoId.REN_45,
                SystemSettingServiceConstant.FccId.REN_45);
        map.put(SystemSettingServiceConstant.MelcoId.WL_43,
                SystemSettingServiceConstant.FccId.WL_43);
        map.put(SystemSettingServiceConstant.MelcoId.WL_MY24_43,
                SystemSettingServiceConstant.FccId.WL_MY24_43);
        map.put(SystemSettingServiceConstant.MelcoId.ARGOX_53,
                SystemSettingServiceConstant.FccId.ARGOX_53);
        map.put(SystemSettingServiceConstant.MelcoId.TORO_41,
                SystemSettingServiceConstant.FccId.TORO_41);
        map.put(SystemSettingServiceConstant.MelcoId.DUCATO_42,
                SystemSettingServiceConstant.FccId.DUCATO_42);
        map.put(SystemSettingServiceConstant.MelcoId.FAST_46,
                SystemSettingServiceConstant.FccId.FAST_46);
        map.put(SystemSettingServiceConstant.MelcoId.DUV_48,
                SystemSettingServiceConstant.FccId.DUV_48);
        map.put(SystemSettingServiceConstant.MelcoId.TIPO_29,
                SystemSettingServiceConstant.FccId.TIPO_29);
        map.put(SystemSettingServiceConstant.MelcoId.D2_DJ_50,
                SystemSettingServiceConstant.FccId.D2_DJ_50);
        map.put(SystemSettingServiceConstant.MelcoId.D2_DJ_MY23_50,
                SystemSettingServiceConstant.FccId.D2_DJ_MY23_50);
        map.put(SystemSettingServiceConstant.MelcoId.D2_DJ_52,
                SystemSettingServiceConstant.FccId.D2_DJ_52);
        map.put(SystemSettingServiceConstant.MelcoId.D2_DJ_MY23_52,
                SystemSettingServiceConstant.FccId.D2_DJ_MY23_52);
        map.put(SystemSettingServiceConstant.MelcoId.DS_49,
                SystemSettingServiceConstant.FccId.DS_49);
        map.put(SystemSettingServiceConstant.MelcoId.DS_51,
                SystemSettingServiceConstant.FccId.DS_51);
        map.put(SystemSettingServiceConstant.MelcoId.DT_50,
                SystemSettingServiceConstant.FccId.DT_50);
        map.put(SystemSettingServiceConstant.MelcoId.DT_MY23_50,
                SystemSettingServiceConstant.FccId.DT_MY23_50);
        map.put(SystemSettingServiceConstant.MelcoId.DT_52,
                SystemSettingServiceConstant.FccId.DT_52);
        map.put(SystemSettingServiceConstant.MelcoId.DT_MY23_52,
                SystemSettingServiceConstant.FccId.DT_MY23_52);
        map.put(SystemSettingServiceConstant.MelcoId.PROMASTER_54,
                SystemSettingServiceConstant.FccId.PROMASTER_54);
        map.put(SystemSettingServiceConstant.MelcoId.PROMASTER_55,
                SystemSettingServiceConstant.FccId.PROMASTER_55);
        map.put(SystemSettingServiceConstant.MelcoId.RU_56,
                SystemSettingServiceConstant.FccId.RU_56);
        map.put(SystemSettingServiceConstant.MelcoId.RU_57,
                SystemSettingServiceConstant.FccId.RU_57);
        map.put(SystemSettingServiceConstant.MelcoId.TORO_58,
                SystemSettingServiceConstant.FccId.TORO_58);
        map.put(SystemSettingServiceConstant.MelcoId.ARGOX_59,
                SystemSettingServiceConstant.FccId.ARGOX_59);
        map.put(SystemSettingServiceConstant.MelcoId.REN_61,
                SystemSettingServiceConstant.FccId.REN_61);
        map.put(SystemSettingServiceConstant.MelcoId.REN_62,
                SystemSettingServiceConstant.FccId.REN_62);
        map.put(SystemSettingServiceConstant.MelcoId.MP_66,
                SystemSettingServiceConstant.FccId.MP_66);
        map.put(SystemSettingServiceConstant.MelcoId.RU_MY23_56,
                SystemSettingServiceConstant.FccId.RU_MY23_56);
        map.put(SystemSettingServiceConstant.MelcoId.DT_MY25_79,
                SystemSettingServiceConstant.FccId.DT_MY25_79);
        map.put(SystemSettingServiceConstant.MelcoId.DT_MY25_80,
                SystemSettingServiceConstant.FccId.DT_MY25_80);

        return map;
    }

    /**
     * @brief Method to set the current time and hours to map with properties.
     * @param context : Reference to context.
     * @return dateTimeMap : Reference to Date and time map.
     */
    public HashMap<Integer, Integer> dateAndTimeListConstant(Context context) {
        entryLog();

        HashMap<Integer, Integer> mDateTimeMap = new HashMap();

        Calendar calendar = Calendar.getInstance();
        mDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_MINUTES,
                calendar.get(Calendar.MINUTE));
        mDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_DAY,
                calendar.get(Calendar.DATE));
        mDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_MONTH,
                calendar.get(Calendar.MONTH));
        mDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_YEAR,
                calendar.get(Calendar.YEAR));
        if (propertyValueMapContant().get(SysInterfaceConstant.Kind.FORMAT_12_24)
                == VsmServiceConstants.HourModeId.HOUR_24) {
            mDateTimeMap.put(SysInterfaceConstant.Kind.FORMAT_12_24,
                    SysInterfaceConstant.DEFAULT_SETTING_VALUE_INDEX_SECOND);
            mDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_HOURS,
                    calendar.get(Calendar.HOUR_OF_DAY));
        } else {
            mDateTimeMap.put(SysInterfaceConstant.Kind.FORMAT_12_24,
                    SysInterfaceConstant.DEFAULT_SETTING_VALUE_INDEX_FIRST);
            if (calendar.get(Calendar.HOUR) == SysInterfaceConstant.INITIAL_VALUE) {
                mDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_HOURS,
                        SysInterfaceConstant.TWELVE_HOURS_VALUE);
            } else {
                mDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_HOURS,
                        calendar.get(Calendar.HOUR));
            }
        }
        mDateTimeMap.put(SysInterfaceConstant.Kind.TIME_CONVERSION,
                calendar.get(Calendar.AM_PM));
        exitLog();
        return mDateTimeMap;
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
            case VsmServiceInterfaceConstants.Kind.GEOLOCATION:
                mDefaultGeoLocation = value;
                break;
            case VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE:
                mProxiCountryCode = value;
                break;
            case SysInterfaceConstant.Kind.DATE_TIME_OFFSET:
                mDateTimeOffset = value;
                break;
            case SysInterfaceConstant.Kind.DISPLAY_PHONE_REPETITION:
                mDefaultPhoneRepetition = value;
                break;
            case SysInterfaceConstant.Kind.NAVIGATION_REPETITION:
                mDefaultNavRepetition = value;
                break;
            case SysInterfaceConstant.Kind.WELCOME_ONBOARD_SOUND:
                mDefaultWelcomeOnBoard = value;
                break;
            case VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24:
                mDefaultTimeFormat = value;
                break;
            case VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER:
                mDefaultFuelSaverDisplay = value;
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
    }
}
