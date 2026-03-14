/**
 * @file      PropertyValueConstant.java
 * @brief     Contains property name corresponding with property value.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Sarita
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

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
    private int mDefaultLanguage = IpcManagerConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default display units
     */
    private int mDefaultDisplayUnits = IpcManagerConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default Distance Unit
     */
    private int mDefaultDistanceUnit = IpcManagerConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default Consumption Unit
     */
    private int mDefaultConsumptionUnit = IpcManagerConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default Temperature Unit
     */
    private int mDefaultTemperatureUnit = IpcManagerConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of default Pressure Unit
     */
    private int mDefaultPressureUnit = IpcManagerConstants.INVALID_VALUE;

    /**
     * Instance of LogUtility
     */
    private final LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);

    /**
     * Default Constructor
     */
    private PropertyValueConstant() {
        loadPropertyValue();
    }

    /**
     * @brief Method to load All Property Values
     */
    private void loadPropertyValue() {
        mProprtyValue = propertyValueMapConstant();
    }

    /**
     * @brief Method to set values as per CAN DBC
     */
    public void setCanDbcValues() {
        mLogUtility.info(IpcServiceManagerConstants.SET_CAN_DBC_VALUES);
        //IPC_VEHICLE_SETUP
        mProprtyValue.put(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.MIRROR_AUTO_FOLD,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
                IpcManagerConstants.INITIAL_VALUE_ONE);
        mProprtyValue.put(IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT,
                IpcManagerConstants.INITIAL_VALUE_ONE);
        mProprtyValue.put(IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                IpcManagerConstants.INITIAL_VALUE_TWO);
        mProprtyValue.put(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.LIGHT_CORNERING_LIGHTS,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.UNITS_DISTANCE,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID,
                IpcManagerConstants.INITIAL_VALUE_ONE);
        mProprtyValue.put(IpcManagerConstants.Kind.EASY_EXIT_D,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,
                IpcManagerConstants.INITIAL_VALUE_ONE);
        mProprtyValue.put(IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                IpcManagerConstants.INITIAL_VALUE_ONE);
        mProprtyValue.put(IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING,
                IpcManagerConstants.INITIAL_VALUE_THREE);
        mProprtyValue.put(IpcManagerConstants.Kind.FORWARD_CAMERA_GUIDELINES,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS,
                IpcManagerConstants.INVALID_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,
                IpcManagerConstants.INITIAL_VALUE_ONE);
        mProprtyValue.put(IpcManagerConstants.Kind.SAFETY_HILL_START_ASSIST,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.TIME_FORMAT_12_24,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.HP_UNITS,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.IPCPROGRAMMED,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.LANGUAGE,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                IpcManagerConstants.INITIAL_VALUE_TWO);
        mProprtyValue.put(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                IpcManagerConstants.INITIAL_VALUE_TWO);
        mProprtyValue.put(IpcManagerConstants.Kind.NAVIGATION_REPETITION,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.SAFETY_PADDLE_SHIFTERS,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                IpcManagerConstants.INITIAL_VALUE_ONE);
        mProprtyValue.put(IpcManagerConstants.Kind.PAM_ALERT_REAR_VOLUME,
                IpcManagerConstants.INITIAL_VALUE_ONE);
        mProprtyValue.put(IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT,
                IpcManagerConstants.INITIAL_VALUE_ONE);
        mProprtyValue.put(IpcManagerConstants.Kind.PROXIMITY_WU,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR,
                IpcManagerConstants.INITIAL_VALUE_ONE);
        mProprtyValue.put(IpcManagerConstants.Kind.PAM_ALERT_MODE,
                IpcManagerConstants.INITIAL_VALUE_TWO);
        mProprtyValue.put(IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK,
                IpcManagerConstants.INITIAL_VALUE_ONE);
        mProprtyValue.put(IpcManagerConstants.Kind.AUTO_ON_COMFORT,
                IpcManagerConstants.INITIAL_VALUE_TWO);
        mProprtyValue.put(IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE,
                IpcManagerConstants.INITIAL_VALUE_ONE);
        mProprtyValue.put(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK,
                IpcManagerConstants.INITIAL_VALUE_ONE);
        mProprtyValue.put(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.UNITS_SPEED,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.SUSPENSION_AUXILIARY_MODE,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.SUSPENSION_TIRE_JACK_MODE,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.SVC_DELAY,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.SVC_GUIDELINES,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.UNITS_TEMPERATURE,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.TIRE_FILL_ALERT,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.TORQUE_UNIT,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.UNITS_PRESSURE,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.SPAAK,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.ACTIVE_PARK_MODE,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.ACTIVE_PARK_PROX_CHIME,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.POWER_SIDE_STEP,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.STATIC_GRID,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.SUSP_FLASH_LIGHT_LOW,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.SUSP_SOUND_HORN_LOW,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.TRAILER_BRAKE_TYPE,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.TRAILER_NAME,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.TRAILER_NUMBER,
                IpcManagerConstants.INITIAL_VALUE);



        //IPC_VEHICLE_SETUP2
        mProprtyValue.put(IpcManagerConstants.Kind.FOA_ALERT_TYPE,
                IpcManagerConstants.INITIAL_VALUE_ONE);
        mProprtyValue.put(IpcManagerConstants.Kind.PARK_SENSE_SIGNAL_VIEW,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.TSI_OFFSET_KPH,
                IpcManagerConstants.INITIAL_VALUE_ONE);
        mProprtyValue.put(IpcManagerConstants.Kind.TSI_OFFSET_MPH,
                IpcManagerConstants.INITIAL_VALUE_ONE);
        mProprtyValue.put(IpcManagerConstants.Kind.TRAILER_LIGHT_CHECK,
                IpcManagerConstants.INITIAL_VALUE_ONE);
        mProprtyValue.put(IpcManagerConstants.Kind.AUX_ONE_POWER_SOURCE,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.AUX_TWO_POWER_SOURCE,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.AUX_THREE_POWER_SOURCE,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.AUX_FOUR_POWER_SOURCE,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.AUX_FIVE_POWER_SOURCE,
                IpcManagerConstants.INITIAL_VALUE_ONE);
        mProprtyValue.put(IpcManagerConstants.Kind.AUX_SIX_POWER_SOURCE,
                IpcManagerConstants.INITIAL_VALUE_ONE);
        mProprtyValue.put(IpcManagerConstants.Kind.AUX_ONE_TYPE,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.AUX_TWO_TYPE,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.AUX_THREE_TYPE,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.AUX_FOUR_TYPE,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.AUX_FIVE_TYPE,
                IpcManagerConstants.INITIAL_VALUE_ONE);
        mProprtyValue.put(IpcManagerConstants.Kind.AUX_SIX_TYPE,
                IpcManagerConstants.INITIAL_VALUE_ONE);
        mProprtyValue.put(IpcManagerConstants.Kind.AUX_ONE_RECALL_LAST_STATE,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.AUX_TWO_RECALL_LAST_STATE,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.AUX_THREE_RECALL_LAST_STATE,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.AUX_FOUR_RECALL_LAST_STATE,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.AUX_FIVE_RECALL_LAST_STATE,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.AUX_SIX_RECALL_LAST_STATE,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.REAR_GUIDANCE_LGT_WITH_CARGO_LGT,
                IpcManagerConstants.INITIAL_VALUE_ONE);
        mProprtyValue.put(IpcManagerConstants.Kind.EPB_SERVICE_MODE,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.TURN_SIGNAL_VIEW,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.FUEL_SAVER_DISP,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.SUSP_DFLT_RIDE_HGHT,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.POWER_TAILGATE,
                IpcManagerConstants.INITIAL_VALUE_ONE);
        mProprtyValue.put(IpcManagerConstants.Kind.REAR_GUIDANCE_LIGHT,
                IpcManagerConstants.INITIAL_VALUE);
        mProprtyValue.put(IpcManagerConstants.Kind.BED_LOWERING_MODE,
                IpcManagerConstants.INITIAL_VALUE);

    }


    /**
     * @brief Method to get property value
     * @return Map : Instance of hash map containing kind and value
     */
    public Map<Integer, Integer> getPropertyValue() {
        mLogUtility.info(IpcServiceManagerConstants.GET_PROPERTY_VALUES);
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

        LinkedHashMap<Integer, Integer> map = new LinkedHashMap<>();
        map.put(IpcManagerConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING,
            IpcManagerConstants.INITIAL_VALUE_THREE);
        map.put(IpcManagerConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
            IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.LIGHT_CORNERING_LIGHTS,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.UNITS_DISTANCE,
                IpcManagerConstants.INVALID_VALUE);
        // This LIGHT_DAYTIME_RUNNING_LIGHTS value will be changed based on FSS
        map.put(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK,
                IpcManagerConstants.INITIAL_VALUE_ONE);
        map.put(IpcManagerConstants.Kind.RESET_TRIP_A,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.RESET_TRIP_B,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.SDW_SETTING,
                IpcManagerConstants.INITIAL_VALUE_TWO);
        map.put(IpcManagerConstants.Kind.SDW_CHIME_VOLUME,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK,
                IpcManagerConstants.INITIAL_VALUE_ONE);
        map.put(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.UNITS_TEMPERATURE,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.LANGUAGE,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.TIME_FORMAT_12_24,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.PAM_ALERT_MODE,
                IpcManagerConstants.INITIAL_VALUE_TWO);
        map.put(IpcManagerConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                IpcManagerConstants.INITIAL_VALUE_ONE);
        map.put(IpcManagerConstants.Kind.PAM_ALERT_REAR_VOLUME,
                IpcManagerConstants.INITIAL_VALUE_ONE);
        map.put(IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE,
                IpcManagerConstants.INITIAL_VALUE);

        map.put(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.MIRROR_AUTO_FOLD,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.CALL_ACTION,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.CALL_REQUEST,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.CLEAR_PERSONAL_DATA,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.EASY_EXIT_D,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.EC_MIRROR_STATUS,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.FL_VS_TLM,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.FL_HS_TLM,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.FR_HS_TLM,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.FR_VS_TLM,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.FORWARD_CAMERA_GUIDELINES,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_DIP,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.SAFETY_HILL_START_ASSIST,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.HP_UNITS,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.HSW_TLM,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.HWA_WHL_VIB,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.LIGHT_INTERIOR_ACCENT_LIGHTING,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.MOTORIZED_BELT,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.NAVIGATION_REPETITION,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.NIGHT_VISION,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.SAFETY_PADDLE_SHIFTERS,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.PRIVACY_MODE,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.PROXIMITY_WU,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.READY_TO_DRIVE_POP_UP,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.RESET_RESTORE_APPS,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.UNITS_SPEED,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.STEER_FEEL,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.SUSPENSION_AUXILIARY_MODE,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.SUSPENSION_TIRE_JACK_MODE,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.SVC_DELAY,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.SVC_GUIDELINES,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.THEFT_ALARM_NOTIFICATION,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.THIRD_ROW_POWER_LKT,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.TIRE_FILL_ALERT,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.TORQUE_UNIT,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.TRAIL_NAME,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.VIRTUAL_WALL,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.WIFI,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB,
                IpcManagerConstants.INITIAL_VALUE);


        map.put(IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.UNITS_PRESSURE,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.AUTO_ON_COMFORT,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.EPB_MAINTENANCE_MODE,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.UNITS_EV_CONSUMPTION,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.POWER_LEVEL,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.PROFILE_NUMBER,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.PROFILE_SAVE_RECALL,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.AUDIO_REPETITION,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.EPB_MAINTENANCE_FDBK,
                IpcManagerConstants.INITIAL_VALUE);

        map.put(IpcManagerConstants.Kind.DISPLAY_UNITS,
                IpcManagerConstants.INITIAL_VALUE);

        map.put(IpcManagerConstants.Kind.ACTIVE_PARK_MODE,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.BACK_LIGHT_LEVEL,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.ACTIVE_PARK_PROX_CHIME,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.STEER_DIRECT_LIGHTS,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL,
                IpcManagerConstants.INITIAL_VALUE);

        map.put(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK,
                IpcManagerConstants.INITIAL_VALUE_ONE);

        map.put(IpcManagerConstants.Kind.HEATED_SEAT_FL_STATUS,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.HEATED_SEAT_FR_STATUS,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.VENTED_SEAT_FL_STATUS,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.VENTED_SEAT_FR_STATUS,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.HEATED_STEERING_WHEEL_STATUS,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.BRAKES_HOLD_N_GO,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.E_SAVE,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.E_CHARGE_SOC_RANGE,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.PASSIVE_ENTRY_SELECTION,
                IpcManagerConstants.INITIAL_VALUE);

        //Added as part of WL23
        map.put(IpcManagerConstants.Kind.FOA_ALERT_TYPE,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.IPCPROGRAMMED,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.PWRLEV,
                IpcManagerConstants.INITIAL_VALUE_TWO);
        map.put(IpcManagerConstants.Kind.SPAAK,
                IpcManagerConstants.INITIAL_VALUE);

        //Added as part of DT25
        map.put(IpcManagerConstants.Kind.TRAILER_LIGHT_CHECK,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.POWER_SIDE_STEP,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.STATIC_GRID,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.SUSP_FLASH_LIGHT_LOW,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.SUSP_SOUND_HORN_LOW,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.TRAILER_BRAKE_TYPE,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.TRAILER_NAME,
                IpcManagerConstants.INITIAL_VALUE);
        map.put(IpcManagerConstants.Kind.TRAILER_NUMBER,
                IpcManagerConstants.INITIAL_VALUE);

        //Added as part of WL23
        map.put(IpcManagerConstants.Kind.YEAR1,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.YEAR2,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.YEAR3,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.YEAR4,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.MONTH1,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.MONTH2,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.DAY1,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.DAY2,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.HOUR1,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.HOUR2,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.MINUTE1,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.MINUTE2,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.PARK_SENSE_SIGNAL_VIEW,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.TSI_OFFSET_KPH,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.TSI_OFFSET_MPH,
                IpcManagerConstants.INVALID_VALUE);

        //Added as part of DT25
        map.put(IpcManagerConstants.Kind.AUX_ONE_POWER_SOURCE,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.AUX_TWO_POWER_SOURCE,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.AUX_THREE_POWER_SOURCE,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.AUX_FOUR_POWER_SOURCE,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.AUX_FIVE_POWER_SOURCE,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.AUX_SIX_POWER_SOURCE,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.AUX_ONE_TYPE,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.AUX_TWO_TYPE,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.AUX_THREE_TYPE,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.AUX_FOUR_TYPE,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.AUX_FIVE_TYPE,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.AUX_SIX_TYPE,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.AUX_ONE_RECALL_LAST_STATE,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.AUX_TWO_RECALL_LAST_STATE,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.AUX_THREE_RECALL_LAST_STATE,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.AUX_FOUR_RECALL_LAST_STATE,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.AUX_FIVE_RECALL_LAST_STATE,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.AUX_SIX_RECALL_LAST_STATE,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.REAR_GUIDANCE_LGT_WITH_CARGO_LGT,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.EPB_SERVICE_MODE,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.TURN_SIGNAL_VIEW,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.FUEL_SAVER_DISP,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.SUSP_DFLT_RIDE_HGHT,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.POWER_TAILGATE,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.REAR_GUIDANCE_LIGHT,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.BED_LOWERING_MODE,
                IpcManagerConstants.INVALID_VALUE);

        map.put(IpcManagerConstants.Kind.STFA_FT_ALERT_PRESS,
                IpcManagerConstants.INVALID_VALUE);
        map.put(IpcManagerConstants.Kind.STFA_RR_ALERT_PRESS,
                IpcManagerConstants.INVALID_VALUE);



        if (mDefaultLanguage != IpcManagerConstants.INVALID_VALUE) {
            map.put(IpcManagerConstants.Kind.LANGUAGE, mDefaultLanguage);
        }

        if (mDefaultDisplayUnits != IpcManagerConstants.INVALID_VALUE) {
            map.put(IpcManagerConstants.Kind.DISPLAY_UNITS, mDefaultDisplayUnits);
        }


        if (mDefaultDistanceUnit != IpcManagerConstants.INVALID_VALUE) {
            map.put(IpcManagerConstants.Kind.UNITS_DISTANCE, mDefaultDistanceUnit);
        }

        if (mDefaultConsumptionUnit != IpcManagerConstants.INVALID_VALUE) {
            map.put(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION, mDefaultConsumptionUnit);
        }

        if (mDefaultTemperatureUnit != IpcManagerConstants.INVALID_VALUE) {
            map.put(IpcManagerConstants.Kind.UNITS_TEMPERATURE, mDefaultTemperatureUnit);
        }

        if (mDefaultPressureUnit != IpcManagerConstants.INVALID_VALUE) {
            map.put(IpcManagerConstants.Kind.UNITS_PRESSURE, mDefaultPressureUnit);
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
        mDefaultLanguage = language;
        mProprtyValue.put(IpcManagerConstants.Kind.LANGUAGE, language);
        exitLog();
    }

    /**
     * @brief Setter method for Display Unit
     * @param displayUnits : Default display unit value
     */
    public void setDefaultDisplayUnits(int displayUnits) {
        entryLog();
        mDefaultDisplayUnits = displayUnits;
        mProprtyValue.put(IpcManagerConstants.Kind.DISPLAY_UNITS, displayUnits);
        setDefaultUnitValue();
        exitLog();
    }

    /**
     * @brief Method to get default unit value
     */
    private void setDefaultUnitValue() {
        entryLog();
        int displayUnit = mProprtyValue.get(IpcManagerConstants.Kind.DISPLAY_UNITS);
        UnitsCpuComConstants unitsConstants = new UnitsCpuComConstants();
        switch (displayUnit) {
            case IpcManagerConstants.DisplayUntisUnit.METRIC:
            case IpcManagerConstants.DisplayUntisUnit.METRIC_A:
            case IpcManagerConstants.DisplayUntisUnit.METRIC_B:
                if (displayUnit == IpcManagerConstants.DisplayUntisUnit.METRIC_B) {
                    setDefaultConsumptionUnit(unitsConstants
                            .getConsumptionValue(IpcManagerConstants.Units.FUEL_KM_PER_LITRE));
                } else {
                    setDefaultConsumptionUnit(unitsConstants
                            .getConsumptionValue(IpcManagerConstants.Units.FUEL_LITRE_PER_HUNDRED_KM));
                }
                setDefaultDistanceUnit(unitsConstants.getDistanceValue(IpcManagerConstants
                        .Units.DISTANCE_KM));
                setDefaultTemperatureUnit(unitsConstants.getTemperatureValue(
                        IpcManagerConstants.Units.TEMPERATURE_CELSIUS));
                if (displayUnit == IpcManagerConstants.DisplayUntisUnit.METRIC) {
                    setDefaultPressureUnit(unitsConstants.getPressureValue(
                            IpcManagerConstants.Units.PRESSURE_BAR));
                }
                break;
            case IpcManagerConstants.DisplayUntisUnit.IMPERIAL:
                setDefaultConsumptionUnit(unitsConstants.getConsumptionValue(
                        IpcManagerConstants.Units.FUEL_MPG_UK));
                setDefaultDistanceUnit(unitsConstants.getDistanceValue(
                        IpcManagerConstants.Units.DISTANCE_MI));
                setDefaultTemperatureUnit(unitsConstants.getTemperatureValue(
                        IpcManagerConstants.Units.TEMPERATURE_CELSIUS));

                break;
            case IpcManagerConstants.DisplayUntisUnit.US:
                setDefaultConsumptionUnit(unitsConstants.getConsumptionValue(
                        IpcManagerConstants.Units.FUEL_MPG_US));
                setDefaultDistanceUnit(unitsConstants.getDistanceValue(
                        IpcManagerConstants.Units.DISTANCE_MI));
                setDefaultTemperatureUnit(unitsConstants.getTemperatureValue(
                        IpcManagerConstants.Units.TEMPERATURE_FAHRENHEIT));
                break;
            case IpcManagerConstants.DisplayUntisUnit.STANDARD:
                setDefaultConsumptionUnit(unitsConstants.getConsumptionValue(
                        IpcManagerConstants.Units.FUEL_KM_PER_LITRE));
                setDefaultDistanceUnit(unitsConstants.getDistanceValue(
                        IpcManagerConstants.Units.DISTANCE_KM));
                setDefaultTemperatureUnit(unitsConstants.getTemperatureValue(
                        IpcManagerConstants.Units.TEMPERATURE_CELSIUS));
                setDefaultPressureUnit(unitsConstants.getPressureValue(
                        IpcManagerConstants.Units.PRESSURE_PSI));
                break;
            default:
                break;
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
        mProprtyValue.put(IpcManagerConstants.Kind.UNITS_DISTANCE, distanceUnit);
        exitLog();
    }

    /**
     * @brief Setter method for Consumption Unit
     * @param consumptionUnit : Default Consumption Unit value
     */
    public void setDefaultConsumptionUnit(int consumptionUnit) {
        entryLog();
        mDefaultConsumptionUnit = consumptionUnit;
        mProprtyValue.put(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION, consumptionUnit);
        exitLog();
    }

    /**
     * @brief Setter method for Temperature Unit
     * @param temperatureUnit : Default Temperature Unit value
     */
    public void setDefaultTemperatureUnit(int temperatureUnit) {
        entryLog();
        mDefaultTemperatureUnit = temperatureUnit;
        mProprtyValue.put(IpcManagerConstants.Kind.UNITS_TEMPERATURE, temperatureUnit);
        exitLog();
    }

    /**
     * @brief Setter method for Pressure Unit
     * @param pressureUnit : Default Pressure Unit value
     */
    public void setDefaultPressureUnit(int pressureUnit) {
        entryLog();
        mDefaultPressureUnit = pressureUnit;
        mProprtyValue.put(IpcManagerConstants.Kind.UNITS_PRESSURE, pressureUnit);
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
}
