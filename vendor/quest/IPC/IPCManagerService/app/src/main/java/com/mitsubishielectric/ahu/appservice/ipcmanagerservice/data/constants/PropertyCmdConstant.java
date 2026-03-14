/**
 * @file      PropertyCmdConstant.java
 * @brief     Contains property name corresponding with sub command .
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sarita
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 * @brief  Contains property name corresponding with sub command
 */
public class PropertyCmdConstant implements IPropertyCmdConstant {

    /**
     * Member variable to hold the static instance of PropertyValueConstant.
     */
    private static PropertyCmdConstant sPropertyCmdConstant;

    /**
     * Member variable to hold the instance of hash map containing kind and value
     */
    private HashMap<Integer, Integer> mPropertyValue;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * @brief Default Constructor
     */
    private PropertyCmdConstant() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
        mPropertyValue = propertyCmdMapConstant();
    }

    /**
     * @brief Method to get property value
     * @return HashMap : Instance of hash map containing kind and value
     */
    public HashMap<Integer, Integer> getPropertyValue() {
        return mPropertyValue;
    }


    /**
     * @brief Method to return static instance of PropertyValueConstant.
     * @return PropertyValueConstant : Static instance of PropertyValueConstant.
     */
    public static PropertyCmdConstant getInstance() {
        entryLog();
        if (sPropertyCmdConstant == null) {
            sPropertyCmdConstant = new PropertyCmdConstant();
        }
        exitLog();
        return sPropertyCmdConstant;
    }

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
        map.put(IpcManagerConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING,
                VCpuCommands.SUBCMD_TELEMATICS_SETTING_REQ);
        map.put(IpcManagerConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
            VCpuCommands.SUBCMD_TELEMATICS_SETTING_REQ);
        map.put(IpcManagerConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
            VCpuCommands.SUBCMD_TELEMATICS_SETTING_REQ);
        map.put(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION,
                VCpuCommands.SUBCMD_TELEMATICS_SETTING_REQ);
        map.put(IpcManagerConstants.Kind.LIGHT_CORNERING_LIGHTS,
                VCpuCommands.SUBCMD_TELEMATICS_SETTING_REQ);
        map.put(IpcManagerConstants.Kind.UNITS_DISTANCE, VCpuCommands
                .SUBCMD_TELEMATICS_SETTING_REQ);
        map.put(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS, VCpuCommands
                .SUBCMD_TELEMATICS_SETTING_REQ);
        map.put(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY, VCpuCommands
                .SUBCMD_TELEMATICS_SETTING_REQ);
        map.put(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS, VCpuCommands
                .SUBCMD_TELEMATICS_SETTING_REQ);
        map.put(IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY, VCpuCommands
                .SUBCMD_TELEMATICS_SETTING_REQ);
        map.put(IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK, VCpuCommands
                .SUBCMD_TELEMATICS_SETTING_REQ);
        map.put(IpcManagerConstants.Kind.RESET_TRIP_A, VCpuCommands
                .SUBCMD_TELEMATICS_SETTING_REQ);
        map.put(IpcManagerConstants.Kind.RESET_TRIP_B, VCpuCommands
                .SUBCMD_TELEMATICS_SETTING_REQ);
        map.put(IpcManagerConstants.Kind.SDW_SETTING,
                VCpuCommands.SUBCMD_TELEMATICS_SETTING_REQ);
        map.put(IpcManagerConstants.Kind.SDW_CHIME_VOLUME,
                VCpuCommands.SUBCMD_TELEMATICS_SETTING_REQ);
        map.put(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK, VCpuCommands
                .SUBCMD_TELEMATICS_SETTING_REQ);
        map.put(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
                VCpuCommands.SUBCMD_TELEMATICS_SETTING_REQ);
        map.put(IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS,
                VCpuCommands.SUBCMD_TELEMATICS_SETTING_REQ);
        map.put(IpcManagerConstants.Kind.UNITS_TEMPERATURE,
                VCpuCommands.SUBCMD_TELEMATICS_SETTING_REQ);
        map.put(IpcManagerConstants.Kind.LANGUAGE, VCpuCommands
                .SUBCMD_TELEMATICS_SETTING_REQ);
        map.put(IpcManagerConstants.Kind.TIME_FORMAT_12_24, VCpuCommands
                .SUBCMD_TELEMATICS_SETTING_REQ);
        map.put(IpcManagerConstants.Kind.PAM_ALERT_MODE, VCpuCommands
                .SUBCMD_TELEMATICS_SETTING_REQ);
        map.put(IpcManagerConstants.Kind.PAM_ALERT_FRONT_VOLUME, VCpuCommands
                .SUBCMD_TELEMATICS_SETTING_REQ);
        map.put(IpcManagerConstants.Kind.PAM_ALERT_REAR_VOLUME, VCpuCommands
                .SUBCMD_TELEMATICS_SETTING_REQ);
        map.put(IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID, VCpuCommands
                .SUBCMD_TELEMATICS_SETTING_REQ);
        map.put(IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE, VCpuCommands
                .SUBCMD_TELEMATICS_SETTING_REQ);
        map.put(IpcManagerConstants.Kind.FL_HS_TLM, VCpuCommands
                .SUBCMD_TELEMATICS_SETTING_REQ);
        map.put(IpcManagerConstants.Kind.FR_HS_TLM, VCpuCommands
                .SUBCMD_TELEMATICS_SETTING_REQ);
        map.put(IpcManagerConstants.Kind.HSW_TLM, VCpuCommands
                .SUBCMD_TELEMATICS_SETTING_REQ);
        map.put(IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION, VCpuCommands
                .SUBCMD_TELEMATICS_SETTING_REQ);
        map.put(IpcManagerConstants.Kind.NAVIGATION_REPETITION, VCpuCommands
                .SUBCMD_TELEMATICS_SETTING_REQ);


        map.put(IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT,
            VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ);
        map.put(IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,
            VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ);
        map.put(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
            VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ);
        map.put(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
            VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ);
        map.put(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING,
            VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ);
        map.put(IpcManagerConstants.Kind.UNITS_PRESSURE,
                VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ);
        map.put(IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING,
                VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ);
        map.put(IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ);
        map.put(IpcManagerConstants.Kind.AUTO_ON_COMFORT,
                VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ);
        map.put(IpcManagerConstants.Kind.EPB_MAINTENANCE_MODE,
                VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ);
        map.put(IpcManagerConstants.Kind.UNITS_EV_CONSUMPTION,
                VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ);
        map.put(IpcManagerConstants.Kind.POWER_LEVEL,
                VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ);
        map.put(IpcManagerConstants.Kind.PROFILE_NUMBER,
                VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ);
        map.put(IpcManagerConstants.Kind.PROFILE_SAVE_RECALL,
                VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ);
        map.put(IpcManagerConstants.Kind.FL_VS_TLM,
                VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ);
        map.put(IpcManagerConstants.Kind.FR_VS_TLM,
                VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ);
        map.put(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST,
                VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ);
        map.put(IpcManagerConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ);
        map.put(IpcManagerConstants.Kind.PASSIVE_ENTRY_SELECTION,
                VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ);

        map.put(IpcManagerConstants.Kind.MIRROR_AUTO_FOLD,
                VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ);
        map.put(IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY,
                VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ);
        map.put(IpcManagerConstants.Kind.E_SAVE,
                VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ);
        map.put(IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT,
                VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ);
        map.put(IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE,
                VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ);
        map.put(IpcManagerConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE,
                VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ);



        map.put(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ);
        map.put(IpcManagerConstants.Kind.HEATED_SEAT_FL_STATUS,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ);
        map.put(IpcManagerConstants.Kind.HEATED_SEAT_FR_STATUS,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ);
        map.put(IpcManagerConstants.Kind.VENTED_SEAT_FL_STATUS,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ);
        map.put(IpcManagerConstants.Kind.VENTED_SEAT_FR_STATUS,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ);
        map.put(IpcManagerConstants.Kind.HEATED_STEERING_WHEEL_STATUS,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ);
        map.put(IpcManagerConstants.Kind.UNITS_SPEED,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ);
        map.put(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ);
        map.put(IpcManagerConstants.Kind.BRAKES_HOLD_N_GO,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ);

        map.put(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ);
        map.put(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ);
        map.put(IpcManagerConstants.Kind.HWA_WHL_VIB,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ);
        map.put(IpcManagerConstants.Kind.SVC_DELAY,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ);
        map.put(IpcManagerConstants.Kind.SVC_GUIDELINES,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ);
        map.put(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ);

        map.put(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING4_REQ);
        map.put(IpcManagerConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING4_REQ);
        map.put(IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING4_REQ);
        map.put(IpcManagerConstants.Kind.E_CHARGE_SOC_RANGE,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING4_REQ);
        map.put(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL, VCpuCommands
                .SUB_CMD_TELEMATIC_VEHICLE_SETTING4_REQ);
        exitLog();
        return map;
    }

    /**
     * @brief  Method to update Rain Sensor sub command type based on vehicleModel
     * @param vehicleModelName : vehicleModel.
     */
    public void addRainSenVehicleType(String vehicleModelName) {

        if (vehicleModelName.equals(IpcServiceManagerConstants.VehicleModel.VEHICLE_363)
                || vehicleModelName.equals(IpcServiceManagerConstants.VehicleModel.VEHICLE_376)) {
            mPropertyValue.put(IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR, VCpuCommands
                    .SUBCMD_TELEMATICS_SETTING2_REQ);
            mLoggerInstance.info(IpcServiceManagerConstants.RAIN_SENSOR_ADDED_IN_TELEMATIC_2);
        } else {
            mPropertyValue.put(IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR, VCpuCommands
                    .SUBCMD_TELEMATICS_SETTING_REQ);
            mLoggerInstance.info(IpcServiceManagerConstants.RAIN_SENSOR_ADDED_IN_TELEMATIC_1);
        }
    }

}
