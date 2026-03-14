/**
 * @file      PropertyConstantPNet.java
 * @brief     Contains Mapping of property name with Cfg Feature Id and sub command for PNet Architecture.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Swarna
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.common;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.CfgFeatureConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.HashMap;
import java.util.LinkedHashMap;

public class PropertyConstantPNet implements IPropertyConstantPNet {

    /**
     * @brief Contains property name corresponding to Cfg Feature Id
     * @return HashMap: map list of property Cfg Feature Id.
     */
    @Override
    public HashMap<Integer, Integer> propertyCfgMapConstant() {
        entryLog();

        /**
         * @brief Member variable holds list of mapping data between property name and
         *        corresponding Cfg Feature Id
         */
        LinkedHashMap<Integer, Integer> map = new LinkedHashMap<>();

        map.put(VsmServiceInterfaceConstants.Kind.LANGUAGE,
                CfgFeatureConstants.CfgFeatureId.CFG_LANG);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_SPEED,
                CfgFeatureConstants.CfgFeatureId.CFG_SPEED_UNIT);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE,
                CfgFeatureConstants.CfgFeatureId.CFG_DISTANCE_UNIT);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION,
                CfgFeatureConstants.CfgFeatureId.CFG_CONSUMPTION_UNIT);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                CfgFeatureConstants.CfgFeatureId.CFG_PRESSURE_UNIT);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE,
                CfgFeatureConstants.CfgFeatureId.CFG_TEMPERATURE_UNIT);
        map.put(VsmServiceInterfaceConstants.Kind.HP_UNITS,
                CfgFeatureConstants.CfgFeatureId.CFG_POWER_UNIT);
        map.put(VsmServiceInterfaceConstants.Kind.TORQUE_UNIT,
                CfgFeatureConstants.CfgFeatureId.CFG_TORQUE_UNIT);
        map.put(VsmServiceInterfaceConstants.Kind.UNIT_SET,
                CfgFeatureConstants.CfgFeatureId.CFG_US_METRIC);

        map.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                CfgFeatureConstants.CfgFeatureId.CFG_FCW);
        map.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                CfgFeatureConstants.CfgFeatureId.CFG_FCW_SENS);
        map.put(VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT,
                CfgFeatureConstants.CfgFeatureId.CFG_PEB);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                CfgFeatureConstants.CfgFeatureId.CFG_LDW);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                CfgFeatureConstants.CfgFeatureId.CFG_LDWTRQ);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                CfgFeatureConstants.CfgFeatureId.CFG_BSM_TRLR);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                CfgFeatureConstants.CfgFeatureId.CFG_BSD);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_POWER_SIDE_STEP,
                CfgFeatureConstants.CfgFeatureId.CFG_POWER_SIDE_STEP);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_HILL_START_ASSIST,
                CfgFeatureConstants.CfgFeatureId.CFG_HILL_ST);
        map.put(VsmServiceInterfaceConstants.Kind.TIRE_FILL_ALERT,
                CfgFeatureConstants.CfgFeatureId.CFG_TIRE_FILL_ALERT);

        map.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING,
                CfgFeatureConstants.CfgFeatureId.CFG_TRLR_TYP);
        map.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME,
                CfgFeatureConstants.CfgFeatureId.CFG_TRLR_NAME);
        map.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                CfgFeatureConstants.CfgFeatureId.CFG_TRLR);

        map.put(VsmServiceInterfaceConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE,
                CfgFeatureConstants.CfgFeatureId.CFG_TILT_IN_REV);

        map.put(VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD,
                CfgFeatureConstants.CfgFeatureId.PWR_FLD_MRR);

        map.put(VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR,
                CfgFeatureConstants.CfgFeatureId.CFG_AUTO_WPR);

        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH,
                CfgFeatureConstants.CfgFeatureId.CFG_ILL_APRCH);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
                CfgFeatureConstants.CfgFeatureId.CFG_HL_DLY);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
                CfgFeatureConstants.CfgFeatureId.CFG_AHB);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_ADAPTIVE_FRONT_LIGHTS,
                CfgFeatureConstants.CfgFeatureId.CFG_AFS);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                CfgFeatureConstants.CfgFeatureId.CFG_DRL_ON);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,
                CfgFeatureConstants.CfgFeatureId.CFG_HL_WPR);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,
                CfgFeatureConstants.CfgFeatureId.CFG_FLASH_LK);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS,
                CfgFeatureConstants.CfgFeatureId.CFG_RR_CARGO_GUIDE_LGT);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_SIGNATURE_LIGHTING,
                CfgFeatureConstants.CfgFeatureId.CFG_SIGNATURE_ON);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_PADDLE_SHIFTERS,
                CfgFeatureConstants.CfgFeatureId.CFG_PADDLE_SHIFT);

        map.put(VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE,
                CfgFeatureConstants.CfgFeatureId.EPB_AUTO_PRK);
        map.put(VsmServiceInterfaceConstants.Kind.BRAKES_BRAKE_SERVICE,
                CfgFeatureConstants.CfgFeatureId.EPB_SERVICE);

        map.put(VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS,
                CfgFeatureConstants.CfgFeatureId.CFG_AUTO_LK);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT,
                CfgFeatureConstants.CfgFeatureId.CFG_AUTO_UNLK);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK,
                CfgFeatureConstants.CfgFeatureId.CFG_SOUND_LK);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
                CfgFeatureConstants.CfgFeatureId.CFG_SOUND_RS);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY,
                CfgFeatureConstants.CfgFeatureId.CFG_PE);
        map.put(VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE,
                CfgFeatureConstants.CfgFeatureId.CFG_REM_MEM);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK,
                CfgFeatureConstants.CfgFeatureId.CFG_DRV_FST);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_SLIDING_DOOR,
                CfgFeatureConstants.CfgFeatureId.HANDS_FREE_SLDR);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_SLIDING_DOOR_ALERT,
                CfgFeatureConstants.CfgFeatureId.SLD_DR_ALRT);

        map.put(VsmServiceInterfaceConstants.Kind.EASY_EXIT_D,
                CfgFeatureConstants.CfgFeatureId.CFG_EASY_EXIT);
        map.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                CfgFeatureConstants.CfgFeatureId.CFG_ACC_DLY);

        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_SOUND_HORN_WITH_LOWER,
                CfgFeatureConstants.CfgFeatureId.RLE_HORN);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER,
                CfgFeatureConstants.CfgFeatureId.RLE_LIGHT);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES,
                CfgFeatureConstants.CfgFeatureId.CFG_ASCM_WMO);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_AERO_MODE,
                CfgFeatureConstants.CfgFeatureId.AERO);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_TIRE_JACK_MODE,
                CfgFeatureConstants.CfgFeatureId.JACK);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_TRANSPORT_MODE,
                CfgFeatureConstants.CfgFeatureId.CFG_TRANSPORT);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_WHEEL_ALIGNMENT,
                CfgFeatureConstants.CfgFeatureId.CFG_ALIGNMENT);

        map.put(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                CfgFeatureConstants.CfgFeatureId.CFG_DCS);
        map.put(VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT,
                CfgFeatureConstants.CfgFeatureId.CFG_3RD_ROW_LOCK);
        map.put(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS,
                CfgFeatureConstants.CfgFeatureId.CFG_ECMM);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR,
                CfgFeatureConstants.CfgFeatureId.CFG_DR_ALR);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT,
                CfgFeatureConstants.CfgFeatureId.CFG_PLG);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE,
                CfgFeatureConstants.CfgFeatureId.HANDS_FREE_LFT);
        map.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_WARNING,
                CfgFeatureConstants.CfgFeatureId.TEEN_FCW_BRK);
        map.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY,
                CfgFeatureConstants.CfgFeatureId.TEEN_FCW_SENS);
        map.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_BLIND_SPOT_ALERT,
                CfgFeatureConstants.CfgFeatureId.TEEN_BLIND_SPOT);
        map.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED,
                CfgFeatureConstants.CfgFeatureId.TEEN_MAX_SPEED);
        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE,
                CfgFeatureConstants.CfgFeatureId.CFG_BED_LOWER);
        map.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE,
                CfgFeatureConstants.CfgFeatureId.TEEN_FUEL_POPUP);
        map.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT,
                CfgFeatureConstants.CfgFeatureId.TEEN_FUEL_WRN);
        map.put(VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT,
                CfgFeatureConstants.CfgFeatureId.FOA_ALERT_SETTINGS_FOA_ON_OFF_REQ);
        exitLog();

        return map;

    }

    /**
     * @brief Contains property name corresponding with sub command
     * @return HashMap: map list od property command.
     */
    @Override
    public HashMap<Integer, Integer> propertyCmdMapConstantPNet() {

        entryLog();

        /**
         * @brief Member variable holds list of mapping data between property name and
         *        corresponding subcommand value for Pnet Architecture
         */
        LinkedHashMap<Integer, Integer> map = new LinkedHashMap<>();

        // Todo :-Add Sub command list over here for PNET

        map.put(VsmServiceInterfaceConstants.Kind.LANGUAGE,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_SPEED,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.HP_UNITS,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.TORQUE_UNIT,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.UNIT_SET,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);

        map.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_POWER_SIDE_STEP,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_HILL_START_ASSIST,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.TIRE_FILL_ALERT,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);

        map.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);

        map.put(VsmServiceInterfaceConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);

        map.put(VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);

        map.put(VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);

        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_ADAPTIVE_FRONT_LIGHTS,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_SIGNATURE_LIGHTING,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.SAFETY_PADDLE_SHIFTERS,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);

        map.put(VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.BRAKES_BRAKE_SERVICE,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);

        map.put(VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_FLASH_LIGHTS_WITH_LOCK,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_SLIDING_DOOR,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_SLIDING_DOOR_ALERT,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);


        map.put(VsmServiceInterfaceConstants.Kind.EASY_EXIT_D, VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);

        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_SOUND_HORN_WITH_LOWER,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_AERO_MODE,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_TIRE_JACK_MODE,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_TRANSPORT_MODE,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_WHEEL_ALIGNMENT,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);

        map.put(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);


        map.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_WARNING,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);

        map.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);

        map.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        exitLog();

        map.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_BLIND_SPOT_ALERT,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);

        map.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);

        map.put(VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);

        return map;

    }

    /**
     * @brief Contains Profile related property name corresponding with sub command
     * @return HashMap: map list of property command.
     */
    @Override
    public HashMap<Integer, Integer> propertyProfileCmdMapConstantPNet() {

        entryLog();

        /**
         * @brief Member variable holds list of Profile related mapping data between property name and
           corresponding sub-command value for PNet Architecture
         */
        LinkedHashMap<Integer, Integer> map = new LinkedHashMap<>();

        map.put(VsmServiceInterfaceConstants.Kind.LANGUAGE,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_SPEED,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.HP_UNITS,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.TORQUE_UNIT,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.UNIT_SET,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        map.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                VCpuCommands.SUB_CMD_CFG_RQ_SETTING_REQ);
        exitLog();

        return map;

    }

    @Override
    public HashMap<Integer, Integer> propertyCfgMapUnitConstant() {

        LinkedHashMap<Integer, Integer> map = new LinkedHashMap<>();

        map.put(VsmServiceInterfaceConstants.Kind.UNITS_SPEED,
                CfgFeatureConstants.CfgFeatureId.CFG_UNIT_SET);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE,
                CfgFeatureConstants.CfgFeatureId.CFG_UNIT_SET);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION,
                CfgFeatureConstants.CfgFeatureId.CFG_UNIT_SET);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                CfgFeatureConstants.CfgFeatureId.CFG_UNIT_SET);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE,
                CfgFeatureConstants.CfgFeatureId.CFG_UNIT_SET);
        map.put(VsmServiceInterfaceConstants.Kind.HP_UNITS,
                CfgFeatureConstants.CfgFeatureId.CFG_UNIT_SET);
        map.put(VsmServiceInterfaceConstants.Kind.TORQUE_UNIT,
                CfgFeatureConstants.CfgFeatureId.CFG_UNIT_SET);
        return map;
    }

    /**
     * @brief Method to get the cfg featureId corresponding to property name for cloud settings.
     * @return HashMap:maplist
     */
    @Override
    public HashMap<Integer, Integer> propertyCfgMapCloudSettings() {
        TraceLog.entryLog();
        LinkedHashMap<Integer, Integer> map = new LinkedHashMap<>();
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_SPEED,
                CfgFeatureConstants.CfgFeatureId.CFG_SPEED_UNIT);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE,
                CfgFeatureConstants.CfgFeatureId.CFG_DISTANCE_UNIT);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION,
                CfgFeatureConstants.CfgFeatureId.CFG_CONSUMPTION_UNIT);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                CfgFeatureConstants.CfgFeatureId.CFG_PRESSURE_UNIT);
        map.put(VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE,
                CfgFeatureConstants.CfgFeatureId.CFG_TEMPERATURE_UNIT);
        map.put(VsmServiceInterfaceConstants.Kind.HP_UNITS,
                CfgFeatureConstants.CfgFeatureId.CFG_POWER_UNIT);
        map.put(VsmServiceInterfaceConstants.Kind.TORQUE_UNIT,
                CfgFeatureConstants.CfgFeatureId.CFG_TORQUE_UNIT);
        map.put(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                CfgFeatureConstants.CfgFeatureId.CFG_DCS);
        TraceLog.exitLog();
        return map;
    }

}
