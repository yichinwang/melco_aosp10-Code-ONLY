/**
 * @file VehicleControlsValue.java
 * @brief Contains property name corresponding with property value of all Controls Features.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED.
 * @author Merlin Thomas
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.constant;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Contains property name corresponding with property value of Control Functions
 */
public class VehicleControlsValue {

    /**
     * Member variable to hold the static instance of VehicleControlsValue.
     */
    private static VehicleControlsValue sVehicleControlValue;

    /**
     * Member variable to hold the instance of Hvac Features values.
     */
    private ConcurrentHashMap<Integer, Integer> mControlValueConstantMap;

    /**
     * Default Constructor
     */
    private VehicleControlsValue() {
        entryLog();
        setControlValue(controlFunctionMapConstant());
        exitLog();
    }

    /**
     * @return PropertyValueConstant : Static instance of PropertyValueConstant.
     * @brief Method to return static instance of PropertyValueConstant.
     */
    public static VehicleControlsValue getInstance() {
        synchronized (VehicleControlsValue.class) {
            if (sVehicleControlValue == null) {
                sVehicleControlValue = new VehicleControlsValue();
            }
        }
        return sVehicleControlValue;
    }

    /**
     * @return HashMap : map list of property value.
     * @brief Contains property name corresponding with property value for Hvac Features.
     */
    public final ConcurrentHashMap<Integer, Integer> controlFunctionMapConstant() {
        entryLog();
        ConcurrentHashMap<Integer, Integer> mFunctionMap = new ConcurrentHashMap<>();
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS,
            VehicleControlServiceInterfaceConstants.INITIAL_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_FILL_ALERT,
            VehicleControlServiceInterfaceConstants.INITIAL_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_WORKING_CONDITION,
            VehicleControlServiceInterfaceConstants.INITIAL_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.PROXI_DUAL_REAR_WHEEL,
            VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_FRONT_AXLE,
            VehicleServiceConstants.TIRE_INFLATE_INITIAL_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_REAR_AXLE,
            VehicleServiceConstants.TIRE_INFLATE_INITIAL_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_1,
            VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_1,
            VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_2,
            VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_2,
                VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.SAVED_TIRE_PRESSURE_FRONT_AXLE,
                VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.SAVED_TIRE_PRESSURE_REAR_AXLE,
                VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_EC_MIRROR_WORKING_CONDITION,
            VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP,
            VehicleControlServiceInterfaceConstants.INITIAL_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_WORKING_CONDITION,
            VehicleControlServiceInterfaceConstants.INITIAL_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
            VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CAMERA_WORKING_CONDITION,
            VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST,
            VehicleControlServiceInterfaceConstants.INITIAL_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION,
            VehicleControlServiceInterfaceConstants.INITIAL_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_ACC_DELAY,
            VehicleControlServiceInterfaceConstants.INITIAL_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE,
            VehicleControlServiceInterfaceConstants.INITIAL_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEAD_REST,
            VehicleControlServiceInterfaceConstants.INITIAL_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEAD_REST_WORKING_CONDITION,
            VehicleControlServiceInterfaceConstants.INITIAL_VALUE);

        //For holding camera working condition initial values
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA_WORKING_CONDITION,
            VehicleControlServiceInterfaceConstants.INITIAL_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA_WORKING_CONDITION,
            VehicleControlServiceInterfaceConstants.INITIAL_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA_WORKING_CONDITION,
            VehicleControlServiceInterfaceConstants.INITIAL_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1_WORKING_CONDITION,
            VehicleControlServiceInterfaceConstants.INITIAL_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2_WORKING_CONDITION,
            VehicleControlServiceInterfaceConstants.INITIAL_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA_WORKING_CONDITION,
            VehicleControlServiceInterfaceConstants.INITIAL_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA_WORKING_CONDITION,
            VehicleControlServiceInterfaceConstants.INITIAL_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW_CAMERA_WORKING_CONDITION,
            VehicleControlServiceInterfaceConstants.INITIAL_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW_CAMERA_WORKING_CONDITION,
            VehicleControlServiceInterfaceConstants.INITIAL_VALUE);

        //CACSS11006
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA_WORKING_CONDITION,
            VehicleControlServiceInterfaceConstants.INITIAL_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA_WORKING_CONDITION,
            VehicleControlServiceInterfaceConstants.INITIAL_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA_WORKING_CONDITION,
            VehicleControlServiceInterfaceConstants.INITIAL_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA_WORKING_CONDITION,
            VehicleControlServiceInterfaceConstants.INITIAL_VALUE);

        //for holding Camera shortcut widget Id
        setDefaultValueForCustomShortcuts(mFunctionMap);

        mFunctionMap.put(VsmServiceInterfaceConstants
                .Kind.TRAILER_360_SURROUND_VIEW_CAMERA_WORKING_CONDITION,
            VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants
                .Kind.TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW_WORKING_CONDITION,
            VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants
                .Kind.TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW_WORKING_CONDITION,
            VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants
                .Kind.TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW_WORKING_CONDITION,
            VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants
                .Kind.TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW_WORKING_CONDITION,
            VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE,
            VsmServiceInterfaceConstants.CanArchitecture.P_NET);

        //CACSS11006
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA,
            VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA,
            VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA,
            VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA,
            VehicleControlServiceInterfaceConstants.INVALID_VALUE);

        // DD popup status
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.DD_POPUP_STATUS,
                VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        exitLog();
        return mFunctionMap;
    }

    /**
     * @breif Method to set default value for custom shortcuts.
     * @param mFunctionMap : Instance of hash map.
     * @return ConcurrentHashMap: Returns hash map value.
     */
    public ConcurrentHashMap<Integer, Integer> setDefaultValueForCustomShortcuts(
            ConcurrentHashMap<Integer, Integer> mFunctionMap) {
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA,
                VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA,
                VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA,
                VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA,
                VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA,
                VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW,
                VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW,
                VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW,
                VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW,
                VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1,
                VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2,
                VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW,
                VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW,
                VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_SCREEN_OFF,
                VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CAMERA_TAB,
                VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS_SHORTCUT,
                VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants
                        .Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_SHORTCUT,
                VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants
                        .Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT,
                VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants
                        .Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE_SHORTCUT,
                VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA,
                VehicleControlServiceInterfaceConstants.INVALID_VALUE);

        // DD popup status
        mFunctionMap.put(VsmServiceInterfaceConstants.Kind.DD_POPUP_STATUS,
                VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        return mFunctionMap;
    }

    /**
     * @brief method for getting Hvac Features values
     */
    public ConcurrentHashMap<Integer, Integer> getControlValue() {
        return mControlValueConstantMap;
    }

    /**
     * method for setting Hvac Features values
     *
     * @param value : Hvac Features values
     */
    public final void setControlValue(ConcurrentHashMap<Integer, Integer> value) {
        mControlValueConstantMap = value;
    }
}
