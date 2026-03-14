/**
 * @file       VehicleControlServiceInterfaceConstants.aidl
 * @brief      VehicleControlServiceInterfaceConstants class holds the constants for ControlService.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Merlin Thomas
 */

package com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief VehicleControlServiceInterfaceConstants.java:
 *        VehicleControlServiceInterfaceConstants contains constants related to ControlsService.
 */
public class VehicleControlServiceInterfaceConstants {

    /**
     * Constant to denote ControlsService package name.
     */
    public static final String CONTROLS_SERVICE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.vehicleservice";

    /**
     * Constant to denote ControlsService class name.
     */
    public static final String CONTROLS_SERVICE_CLASS_NAME = ".vehiclecontrolservice.VehicleControlService";

    /**
     * Constant to denote VehicleService class name.
     */
    public static final String VEHICLE_SERVICE_CLASS_NAME = ".VehicleControlService";

    /**
     * Constant for Rear View Camera package name.
     */
    public static final String REAR_VIEW_CAMERA_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.app.normalrvc";

    /**
     * Constant for Rear View Camera Activity name.
     */
    public static final String REAR_VIEW_CAMERA_ACTIVITY_NAME
            = "com.mitsubishielectric.ahu.app.normalrvc.CameraMainActivity";

    /**
     * Static variable to store key for camera launch mode
     */
    public static final String CAMERA_LAUNCH_MODE = "EXTRA_CAMERA_LAUNCH_MODE";

    /**
     * Constant to check default setting value.
     */
    public static final int DEFAULT_SETTING_VALUE = 0;

    /**
     * Constant to hold zero index value.
     */
    public static final int INDEX_ZERO = 0;

    /**
     * Constant to denote invalid int value.
     */
    public static final int INVALID_VALUE = -1;

    /**
     * Constant to denote initial int value.
     */
    public static final int INITIAL_VALUE = 0;


    public static final int TIRE_INFLATE_INITIAL_VALUE = 15;

    /**
     * Constant to denote boolean false value.
     */
    public static final boolean FALSE = false;

    /**
     * Constant for Mirror status.
     */
    @IntDef({EcMirrorStatus.OFF,
            EcMirrorStatus.LEVEL1})
    @Retention(RetentionPolicy.SOURCE)
    public @interface EcMirrorStatus {
        int OFF = 0;
        int LEVEL1 = 1;
    }

    /**
     * Constant for Mirror status.
     */
    @IntDef({BedLoweringModeStatus.OFF,
            BedLoweringModeStatus.ON})
    @Retention(RetentionPolicy.SOURCE)
    public @interface BedLoweringModeStatus {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Constant for Working condition.
     */
    @IntDef({WorkingConditionStatus.VALID,
            WorkingConditionStatus.INVALID})
    @Retention(RetentionPolicy.SOURCE)
    public @interface WorkingConditionStatus {
        int INVALID = 0;
        int VALID = 1;
    }

    /**
     * Constant for Camera shortcut
     */
    @IntDef({
            CameraType.REAR_VIEW_CAMERA_ANALOG,
            CameraType.REAR_VIEW_CAMERA_DIGITAL,
            CameraType.SURROUND_VIEW_CAMERA,
            CameraType.FORWARD_FACING_CAMERA,
            CameraType.CARGO_CAMERA,
            CameraType.AUX_CAMERA_1,
            CameraType.AUX_CAMERA_2,
            CameraType.FAMCAM

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CameraType {
        int REAR_VIEW_CAMERA_ANALOG = 1;
        int REAR_VIEW_CAMERA_DIGITAL = 2;
        int SURROUND_VIEW_CAMERA = 3;
        int FORWARD_FACING_CAMERA = 4;
        int CARGO_CAMERA = 5;
        int AUX_CAMERA_1 = 6;
        int AUX_CAMERA_2 = 7;
        int FAMCAM = 8;

    }
}