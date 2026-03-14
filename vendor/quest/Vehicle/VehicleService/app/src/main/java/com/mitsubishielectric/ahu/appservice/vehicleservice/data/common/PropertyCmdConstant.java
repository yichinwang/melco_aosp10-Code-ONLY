/**
 * @file      PropertyCmdConstant.java
 * @brief     Contains property name corresponding with sub command .
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sarita
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.common;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.text.format.DateFormat;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.Calendar;
import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 * @brief  Contains property name corresponding with sub command
 */
public class PropertyCmdConstant implements IPropertyCmdConstant {

    /**
     * @brief Contains property name corresponding with sub command
     * @return HashMap: map list od property command.
     */
    @Override
    public HashMap<Integer, Integer> propertyCmdMapConstant() {

        entryLog();

        /**
         * @brief Member variable holds list of mapping data between property name and
         *        corresponding subcommand value
         */
        LinkedHashMap<Integer, Integer> map = new LinkedHashMap<>();


        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE, VCpuCommands
                .SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS, VCpuCommands
                .SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY, VCpuCommands
                .SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.PROXIMITY_WU, VCpuCommands
                .SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS, VCpuCommands
                .SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL, VCpuCommands
                .SUB_CMD_TELEMATIC_VEHICLE_SETTING4_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY, VCpuCommands
                .SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR, VCpuCommands
                .SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK, VCpuCommands
                .SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_SIDE_DISTANCE_WARNING,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.SDW_SETTING,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.SDW_CHIME_VOLUME,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_CHIME_VOLUME, VCpuCommands
                .SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK, VCpuCommands
                .SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS, VCpuCommands
                .SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE, VCpuCommands
                .SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.LANGUAGE, VCpuCommands
                .SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.RESET_TRIP_A, VCpuCommands
                .SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.RESET_TRIP_B, VCpuCommands
                .SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE, VCpuCommands
                .SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME, VCpuCommands
                .SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME, VCpuCommands
                .SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.CAMERA_DYNAMIC_GRID, VCpuCommands
                .SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE, VCpuCommands
                .SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE, VCpuCommands
                .SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB, VCpuCommands
                .SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY, VCpuCommands
                .SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);

        map.put(VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING2_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_FLASH_LIGHTS_WITH_LOCK,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING2_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING2_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING2_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING2_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING2_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING2_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING2_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.AUTOMATIC_EMERGENCY_FORWORD_COLLISION_WARNING_ACTIVE_BREAKING,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING2_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_WARNING,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING2_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING2_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING2_REQ);

        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.POWER_LEVEL,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING2_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING2_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING2_REQ);

        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_MODE,
                VCpuCommands.SUBCMD_DISPLAY_MODE_SET_REQUEST);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON,
                VCpuCommands.SUBCMD_MANUAL_DISPLAY_BRIGHTNESS_SET_REQUEST);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF,
                VCpuCommands.SUBCMD_MANUAL_DISPLAY_BRIGHTNESS_SET_REQUEST);


        map.put(VsmServiceInterfaceConstants.Kind.AUTO_ON_RADIO,
                VCpuCommands.SUBCMD_MAIN_STATUS_CHANGE_NOTIFICATION);
        map.put(VsmServiceInterfaceConstants.Kind.RADIO_OFF_WITH_DOOR,
                VCpuCommands.SUBCMD_MAIN_STATUS_CHANGE_NOTIFICATION);
        map.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY,
                VCpuCommands.SUBCMD_MAIN_STATUS_CHANGE_NOTIFICATION);

        map.put(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_SPEED,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.BRAKES_HOLD_N_GO,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.STEERING_WHEEL_VIBRATION,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ);


        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING4_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING4_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING4_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.E_CHARGE_SOC_RANGE,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING4_REQ);

        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO,
                VCpuCommands.SUBCMD_VEHICLE_SPEED_NOTIFICATION);


        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);

        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_TIRE_JACK_MODE,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_AUXILIARY_MODE,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);

        map.put(VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ);

        map.put(VsmServiceInterfaceConstants.Kind.NIGHT_VISION,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING2_REQ);


        map.put(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.BACKUP_CAMERA_DELAY,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.EASY_EXIT_D,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING2_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING2_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.FORWARD_CAMERA_GUIDELINES,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_DIP,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING4_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_HILL_START_ASSIST,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.HP_UNITS,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.HWA_WHL_VIB,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_ACCENT_LIGHTING,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.MOTORIZED_BELT,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_PADDLE_SHIFTERS,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.PRIVACY_MODE,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.READY_TO_DRIVE_POP_UP,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.AUTO_ON_COMFORT,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.STEER_DIRECT_LIGHTS,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.STEER_FEEL,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.SVC_DELAY,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.SVC_GUIDELINES,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.THEFT_ALARM_NOTIFICATION,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.TIRE_FILL_ALERT,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.TORQUE_UNIT,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.TRAIL_NAME,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.VIRTUAL_WALL,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.E_SAVE,
                VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ);

        exitLog();
        return map;
    }


    /**
     * @brief Method to set the current time and hours to map with properties.
     * @param context : Reference to context.
     * @return dateTimeMap : Reference to Date and time map.
     */
    @Override
    public HashMap<Integer, Integer> dateAndTimeListConstant(Context context) {
        entryLog();

        HashMap<Integer, Integer> mDateTimeMap = new HashMap();

        Calendar calendar = Calendar.getInstance();
        mDateTimeMap.put(VsmServiceInterfaceConstants.Kind.SET_TIME_MINUTES,
                calendar.get(Calendar.MINUTE));
        mDateTimeMap.put(VsmServiceInterfaceConstants.Kind.SET_DATE_DAY,
                calendar.get(Calendar.DATE));
        mDateTimeMap.put(VsmServiceInterfaceConstants.Kind.SET_DATE_MONTH,
                calendar.get(Calendar.MONTH));
        mDateTimeMap.put(VsmServiceInterfaceConstants.Kind.SET_DATE_YEAR,
                calendar.get(Calendar.YEAR));
        if (DateFormat.is24HourFormat(context)) {
            mDateTimeMap.put(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24,
                    VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_INDEX_SECOND);
            mDateTimeMap.put(VsmServiceInterfaceConstants.Kind.SET_TIME_HOURS,
                    calendar.get(Calendar.HOUR_OF_DAY));
        } else {
            mDateTimeMap.put(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24,
                    VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_INDEX_FIRST);
            if (calendar.get(Calendar.HOUR) == VsmServiceInterfaceConstants.INITIAL_VALUE) {
                mDateTimeMap.put(VsmServiceInterfaceConstants.Kind.SET_TIME_HOURS,
                        VsmServiceInterfaceConstants.TWELVE_HOURS_VALUE);
            } else {
                mDateTimeMap.put(VsmServiceInterfaceConstants.Kind.SET_TIME_HOURS,
                        calendar.get(Calendar.HOUR));
            }
        }
        mDateTimeMap.put(VsmServiceInterfaceConstants.Kind.TIME_CONVERSION,
                calendar.get(Calendar.AM_PM));
        exitLog();
        return mDateTimeMap;
    }
}
