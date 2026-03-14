/**
 * @file        RvcAppServiceInterface.java
 * @brief       Rvc app service constants class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Zubair KK
 */

package com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief Rvc app service constants class.
 */
public final class NormalRvcAppServiceConstants {

    public static final String TAG = "NormalRvcAppService";
    /**
     * Static variable to store camera status available
     */
    public static final int CAMERA_STATUS_AVAILABLE = 1;
    /**
     * Static variable to store key for camera launch mode
     */
    public static final String CAMERA_LAUNCH_MODE = "EXTRA_CAMERA_LAUNCH_MODE";
    /**
     * Static variable to store key for camera activation mode
     */
    public static final String CAMERA_ACTIVATION_MODE = "EXTRA_CAMERA_ACTIVATION_MODE";
    /**
     * Default index one
     */
    public static final int DEFAULT_INDEX_ONE = 1;
    /**
     * Constant to indicate service class name
     */
    public static final String CLASS_NAME = "com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppService";
    /**
     * Constant to indicate invalid vehicle configuration
     */
    public static final int INVALID_VEHICLE_CONFIGURATION = 0;
    /**
     * Constant to indicate invalid vehicle model year
     */
    public static final int INVALID_VEHICLE_MODEL_YEAR = 0;
    /**
     * Constant to indicate invalid vehicle setting value
     */
    public static final int INVALID_VEHICLE_SETTINGS = -1;
    /**
     * Constant to indicate invalid ipc settings
     */
    public static final int IPC_INVALID_VALUE = -1;
    /**
     * Constant value zero
     */
    public static final int DEFAULT_INT_VALUE = 0;
    /**
     * Variable for denoting constant value Zero.
     */
    public static final int CONST_ZERO = 0;
    /**
     * Variable for denoting constant value One.
     */
    public static final int CONST_ONE = 1;
    /**
     * Variable for denoting constant value Two.
     */
    public static final int CONST_TWO = 2;
    /**
     * Variable for denoting constant value Three.
     */
    public static final int CONST_THREE = 3;
    /**
     * Constant to indicate return type as success
     */
    public static final int IPC_RETURN_TYPE_SUCCESS = 3;
    /**
     * Constant to indicate return type as failure
     */
    public static final int IPC_RETURN_TYPE_FAILURE = 4;
    /**
     * Constant to indicate return type as return
     */
    public static final int IPC_RETURN_TYPE_REJECTION = 5;
    /**
     * Constant to indicate return type as first
     */
    public static final int IPC_RETURN_TYPE_INITIAL_UPDATE = 1;
    /**
     * Constant to indicate default trailer value
     */
    public static final int DEFAULT_TRAILER_VALUE = 65535;
    /**
     * Static variable to store trailer svc popup display interval.
     */
    public static final int TRAILER_CONNECTION_POPUP_DISPLAY_INTERVAL = 1000;
    /**
     * Static variable to store optional camera status.
     */
    public static final int OPT_CAMERA_STATUS = 11;
    /**
     * Static variable to store optional camera.
     */
    public static final int OPT_CAMERA = 12;

    /**
     * Static variable to store max number of tries to bind to NCD.
     */
    public static final int MAX_NUM_OF_TRIES_TO_BIND_TO_NCD = 20;

    /**
     * Static variable to store delay for next bind call to NCD.
     */
    public static final int DELAY_NEXT_BIND_TO_NCD = 100;

    /**
     * Static variable to store delay to launch hmi.
     */
    public static final int DELAY_TO_LAUNCH_HMI = 200;

    /**
     * Static variable to store delay for svc subicons.
     */
    public static final int DEALAY_SVC_SUB_ICON_STATUS = 10000;

    /**
     * Static variable to store delay for guideline setting send to ipc.
     */
    public static final int IPC_REQUEST_RETRY_DELAY = 1000;

    /**
     * Static variable to store exception on display change.
     */
    public static final int DISPLAY_CHANGE_INVALID = -1;
    /**
     * Popup constants.
     */
    public static final String ACTION_CAMERA_NOT_IN_POSITION_POPUP = "com.mitsubishielectric.ahu.appservice.normalrvcappservice.action.CAMERA_NOT_IN_POSITION_POPUP";
    public static final String ACTION_CAMERA_REMOVE_POPUP = "com.mitsubishielectric.ahu.appservice.normalrvcappservice.action.CAMERA_REMOVE_POPUP";

    /**
     * Constants to keep camera selection action from appdrawer
     */
    public static final String ACTION_APP_DRAWER_CAMERA_SELECT
            = "com.mitsubishielectric.ahu.appservice.normalrvcappservice.action.APP_DRAWER_CAMERA_SELECT";
    /**
     * Constant represents bundle key of camera data
     */
    public static final String CAMERA_TYPE_BUNDLE_KEY = "NCS_CAMERA_DATA";
    /**
     * Constants to keep show trailer svc action to camera hmi
     */
    public static final String ACTION_SHOW_TRAILER_SVC_POPUP
            = "com.mitsubishielectric.ahu.appservice.normalrvcappservice.action.SHOW_TRAILER_SVC_POPUP";

    /**
     * @brief Default private constructor
     */
    private NormalRvcAppServiceConstants() {
    }

    /**
     * @brief All aidl notification constants are added here
     */
    @IntDef({IAidlNotificationConstants.NOTIFY_CAMERA_STATUS})
    @Retention(RetentionPolicy.SOURCE)
    public @interface IAidlNotificationConstants {
        int NOTIFY_SERVICE_READY = 1;
        int NOTIFY_CAMERA_STATUS = 2;
        int NOTIFY_DELAY_SETTING = 3;
        int NOTIFY_GUIDELINE_SETTING = 4;
        int NOTIFY_SWING_DOOR_SETTING = 6;
        int NOTIFY_SVC_DELAY_SETTING = 7;
        int NOTIFY_SVC_GUIDELINE_SETTING = 8;
        int NOTIFY_TRAILER_SETTINGS_PROGRAM_STATUS = 9;
        int NOTIFY_TRAILER_SETTINGS_DATA = 10;
        int NOTIFY_TRAILER_SETTINGS_CONNECTION_STATUS = 11;
        int NOTIFY_FFC_GUIDELINE_SETTING = 12;
        int NOTIFY_STATIC_GUIDELINE_SETTING = 13;
        int NOTIFY_CHMSL_GUIDELINE_SETTING = 14;
        int NOTIFY_DYNAMIC_CHMSL_CENTERLINE_SETTING = 15;
    }

    /**
     * @brief All camera status constants are added here
     */
    @IntDef({ICameraStatus.CAMERA_BLOCKED, ICameraStatus.CAMERA_UNAVAILABLE, ICameraStatus.CAMERA_DEFAULT, ICameraStatus.CAMERA_ACTIVATED,
            ICameraStatus.CAMERA_ACTIVATED_MANUALLY, ICameraStatus.CAMERA_STARTED, ICameraStatus
            .CAMERA_DEACTIVATED, ICameraStatus.CAMERA_STOPPED, ICameraStatus.CAMERA_STOP_CHATTERING_ACTIVATED,
            ICameraStatus.CAMERA_SWINGDOORS})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ICameraStatus {
        int CAMERA_BLOCKED = -4;
        int CAMERA_UNAVAILABLE = -1;
        int CAMERA_DEFAULT = 0;
        int CAMERA_ACTIVATED = 1;
        int CAMERA_ACTIVATED_MANUALLY = 2;
        int CAMERA_STARTED = 3;
        int CAMERA_DEACTIVATED = 4;
        int CAMERA_STOPPED = 5;
        int CAMERA_STOP_CHATTERING_ACTIVATED = 6;
        int CAMERA_BEDEXTENDED = 7;
        int CAMERA_SWINGDOORS = 8;

    }

    /**
     * @brief All camera launch modes are added here
     */
    @IntDef({ICameraLaunchModes.CAMERA_VIEW_INVALID, ICameraLaunchModes.CAMERA_VIEW_REAR,
            ICameraLaunchModes.CAMERA_VIEW_FRONT_FACING, ICameraLaunchModes.CAMERA_VIEW_SURROUND,
            ICameraLaunchModes.CAMERA_VIEW_DIGITAL_CHMSL, ICameraLaunchModes.CAMERA_VIEW_TRG,
            ICameraLaunchModes.CAMERA_LEFT_MIRROR_VIEW, ICameraLaunchModes.CAMERA_RIGHT_MIRROR_VIEW,
            ICameraLaunchModes.CAMERA_VIEW_TOP_FRONT, ICameraLaunchModes.CAMERA_VIEW_TOP_REAR,
            ICameraLaunchModes.CAMERA_VIEW_FRONT_CROSS_PATH, ICameraLaunchModes.CAMERA_VIEW_REAR_CROSS_PATH})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ICameraLaunchModes {
        int CAMERA_VIEW_INVALID = -1;
        int CAMERA_VIEW_REAR = 0;
        int CAMERA_VIEW_FRONT_FACING = 1;
        int CAMERA_VIEW_SURROUND = 2;
        int CAMERA_VIEW_DIGITAL_CHMSL = 3;
        int CAMERA_VIEW_TRG = 4;
        int CAMERA_LEFT_MIRROR_VIEW = 5;
        int CAMERA_RIGHT_MIRROR_VIEW = 6;
        int CAMERA_VIEW_TOP_FRONT = 7;
        int CAMERA_VIEW_TOP_REAR = 8;
        int CAMERA_VIEW_FRONT_CROSS_PATH = 9;
        int CAMERA_VIEW_REAR_CROSS_PATH = 10;
    }

    /**
     * @brief All camera type constants are added here
     */
    @IntDef({ICameraTypes.REAR_VIEW_CAMERA_ANALOG, ICameraTypes.REAR_VIEW_CAMERA_DIGITAL, ICameraTypes.SURROUND_VIEW_CAMERA,
            ICameraTypes.FORWARD_FACING_CAMERA, ICameraTypes.TRSC_RVCM, ICameraTypes.TRSC_CVPM})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ICameraTypes {
        int NO_CAMERAS_AVAILABLE = 0;
        int REAR_VIEW_CAMERA_ANALOG = 1;
        int REAR_VIEW_CAMERA_DIGITAL = 2;
        int SURROUND_VIEW_CAMERA = 3;
        int FORWARD_FACING_CAMERA = 4;
        int TRSC_RVCM = 5;
        int TRSC_CVPM = 6;
        int CHMSL = 7;
        int CVADAS = 8;
    }

    /**
     * @brief All camera type constants are added here
     */
    @IntDef({ILaunchCameraType.REAR_VIEW_CAMERA_ANALOG, ILaunchCameraType.REAR_VIEW_CAMERA_DIGITAL,
            ILaunchCameraType.SURROUND_VIEW_CAMERA, ILaunchCameraType.FORWARD_FACING_CAMERA, ILaunchCameraType.CARGO_CAMERA,
            ILaunchCameraType.AUX_CAMERA_1, ILaunchCameraType.AUX_CAMERA_2,
            ILaunchCameraType.FAMCAM, ILaunchCameraType.TOP_FRONT_CAMERA, ILaunchCameraType.TOP_REAR_CAMERA,
            ILaunchCameraType.FRONT_CROSS_PATH_CAMERA, ILaunchCameraType.REAR_CROSS_PATH_CAMERA})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ILaunchCameraType {
        int REAR_VIEW_CAMERA_ANALOG = 1;
        int REAR_VIEW_CAMERA_DIGITAL = 2;
        int SURROUND_VIEW_CAMERA = 3;
        int FORWARD_FACING_CAMERA = 4;
        int CARGO_CAMERA = 5;
        int AUX_CAMERA_1 = 6;
        int AUX_CAMERA_2 = 7;
        int LEFT_MIRROR_CAMERA_VIEW = 8;
        int RIGHT_MIRROR_CAMERA_VIEW = 9;
        int TRAILER_SURROUND_VIEW_CAM = 10;
        int TRAILER_SURROUND_REAR_VIEW = 11;
        int TRAILER_SURROUND_FRONT_VIEW = 12;
        int TRAILER_SURROUND_LEFT_VIEW = 13;
        int TRAILER_SURROUND_RIGHT_VIEW = 14;
        int TRG = 15;
        int FAMCAM = 16;
        int TOP_FRONT_CAMERA = 17;
        int TOP_REAR_CAMERA = 18;
        int FRONT_CROSS_PATH_CAMERA = 19;
        int REAR_CROSS_PATH_CAMERA = 20;
    }

    /**
     * @brief All camera view constants are added here
     */
    @IntDef({ITrailerCameraLaunchViews.DEFAULT_VIEW, ITrailerCameraLaunchViews.TRAILER_VIEW_SURROUND, ITrailerCameraLaunchViews.TRAILER_VIEW_REAR,
            ITrailerCameraLaunchViews.TRAILER_VIEW_FRONT, ITrailerCameraLaunchViews.TRAILER_VIEW_LEFT, ITrailerCameraLaunchViews.TRAILER_VIEW_RIGHT})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ITrailerCameraLaunchViews {
        int DEFAULT_VIEW = 0;
        int TRAILER_VIEW_SURROUND = 1;
        int TRAILER_VIEW_REAR = 2;
        int TRAILER_VIEW_FRONT = 3;
        int TRAILER_VIEW_LEFT = 4;
        int TRAILER_VIEW_RIGHT = 5;
    }

    /**
     * @brief All camera view constants are added here
     */
    @IntDef({IAvailableCameraList.BACKUP_CAM, IAvailableCameraList.SURROUND_VIEW_CAM, IAvailableCameraList.FORWARD_FACING_CAM,
            IAvailableCameraList.CARGO_CAM, IAvailableCameraList.AUX_1_CAM, IAvailableCameraList.AUX_2_CAM,
            IAvailableCameraList.TRAILER_SVC, IAvailableCameraList.TRAILER_REVERSE_GUIDANCE, IAvailableCameraList.TOP_PLUS_FRONT_CAM,
            IAvailableCameraList.TOP_PLUS_REAR_CAM, IAvailableCameraList.FRONT_CROSS_PATH_CAM, IAvailableCameraList.REAR_CROSS_PATH_CAM})
    @Retention(RetentionPolicy.SOURCE)
    public @interface IAvailableCameraList {
        int BACKUP_CAM = 1;
        int SURROUND_VIEW_CAM = 3;
        int FORWARD_FACING_CAM = 4;
        int CARGO_CAM = 5;
        int AUX_1_CAM = 6;
        int AUX_2_CAM = 7;
        int LEFT_MIRROR_VIEW = 8;
        int RIGHT_MIRROR_VIEW = 9;
        int TRAILER_SVC = 10;
        int TRAILER_SVC_REAR_VIEW = 11;
        int TRAILER_SVC_FRONT_VIEW = 12;
        int TRAILER_SVC_LEFT_VIEW = 13;
        int TRAILER_SVC_RIGHT_VIEW = 14;
        int TRAILER_REVERSE_GUIDANCE = 15;
        int TOP_PLUS_FRONT_CAM = 17;
        int TOP_PLUS_REAR_CAM = 18;
        int FRONT_CROSS_PATH_CAM = 19;
        int REAR_CROSS_PATH_CAM = 20;
    }

    /**
     * @brief All Optional camera type constants are added here
     */
    @IntDef({IOptionalCameraTypes.CAMERA_OPTION_MAIN, IOptionalCameraTypes.CAMERA_TARGET_OPTION_SUB1, IOptionalCameraTypes.CAMERA_TARGET_OPTION_SUB2})
    @Retention(RetentionPolicy.SOURCE)
    public @interface IOptionalCameraTypes {
        int CAMERA_OPTION_MAIN = 0;
        int CAMERA_TARGET_OPTION_SUB1 = 1;
        int CAMERA_TARGET_OPTION_SUB2 = 2;
    }

    /**
     * @brief All aux camera status constants are added here
     */
    @IntDef({IAuxCameraStatus.NOT_AVAILABLE, IAuxCameraStatus.AVAILABLE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface IAuxCameraStatus {
        int NOT_AVAILABLE = 0;
        int AVAILABLE = 1;
    }


    /**
     * @brief All THA status constants are added here
     */
    @IntDef({ITHAStatus.INITIAL, ITHAStatus.IDLE, ITHAStatus.ENABLED, ITHAStatus.ENGAGED, ITHAStatus.COMPLETE, ITHAStatus.FAULTED, ITHAStatus.SNA})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ITHAStatus {
        int INITIAL = 0;
        int IDLE = 1;
        int ENABLED = 2;
        int ENGAGED = 3;
        int COMPLETE = 4;
        int FAULTED = 5;
        int SNA = 7;
    }

    /**
     * @brief Camera icon groups based on icon icon status from NCD
     */
    @IntDef({ICameraIconGroup.ALL_ICONS, ICameraIconGroup.RVC_ICON,
            ICameraIconGroup.SVC_ICON, ICameraIconGroup.SVC_SUB_ICONS})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ICameraIconGroup {
        int ALL_ICONS = 0;
        int RVC_ICON = 1;
        int SVC_ICON = 2;
        int SVC_SUB_ICONS = 3;
    }

    /**
     * @brief All aux camera status constants are added here
     */
    @IntDef({IPopupType.RVC_POPUP, IPopupType.TRAILER_SVC_POPUP})
    @Retention(RetentionPolicy.SOURCE)
    public @interface IPopupType {
        int RVC_POPUP = 1;
        int TRAILER_SVC_POPUP = 2;
    }


    /**
     * @brief All CameraList constants are added here
     */
    @IntDef({ICameraListType.FAVOURITE_CAMERA_LIST, ICameraListType.VEHICLE_CAMERA_LIST, ICameraListType.TRAILER_CAMERA_LIST, ICameraListType.AUX_CAMERA_LIST })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ICameraListType {
        int FAVOURITE_CAMERA_LIST = 0;
        int VEHICLE_CAMERA_LIST = 1;
        int TRAILER_CAMERA_LIST = 2;
        int AUX_CAMERA_LIST = 3;
    }

    /**
     * @brief All Optional camera type constants are added here
     */
    @IntDef({ICameraOptions.OPTION_CAMTYPE_NONE, ICameraOptions.OPTION_CAMTYPE_CHMSL,
            ICameraOptions.OPTION_CAMTYPE_AUX1, ICameraOptions.OPTION_CAMTYPE_AUX2, ICameraOptions.OPTION_CAMTYPE_TRAILER})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ICameraOptions {
    int OPTION_CAMTYPE_NONE = 0;
    int OPTION_CAMTYPE_CHMSL = 1;
    int OPTION_CAMTYPE_AUX1 = 2;
    int OPTION_CAMTYPE_AUX2 = 3;
    int OPTION_CAMTYPE_TRAILER = 4;
    }

    /**
     * @brief Trailer Surround Camera Settings Update status
     */
    @IntDef({ITrailerSettingsStatus.NOT_PROGRAMMED, ITrailerSettingsStatus.PROGRAMMED})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ITrailerSettingsStatus {
        int NOT_PROGRAMMED = 0;
        int PROGRAMMED = 1;
    }

    /**
     * @brief Trailer Surround Camera View Types
     */
    @IntDef({ITrailerCameraViewType.OFF, ITrailerCameraViewType.VIEW_SVC_1,
            ITrailerCameraViewType.VIEW_SVC_2, ITrailerCameraViewType.VIEW_SVC_3,
            ITrailerCameraViewType.VIEW_SVC_4, ITrailerCameraViewType.VIEW_REAR,
            ITrailerCameraViewType.VIEW_FRONT, ITrailerCameraViewType.VIEW_LEFT,
            ITrailerCameraViewType.VIEW_RIGHT})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ITrailerCameraViewType {
        int OFF = 0;
        int VIEW_SVC_1 = 1;
        int VIEW_SVC_2 = 2;
        int VIEW_SVC_3 = 3;
        int VIEW_SVC_4 = 4;
        int VIEW_REAR = 5;
        int VIEW_FRONT = 6;
        int VIEW_LEFT = 7;
        int VIEW_RIGHT = 8;
    }

    /**
     * Constants for vehicle configuration
     */
    @IntDef({IVehicleLineConfiguration.TORO, IVehicleLineConfiguration.STRADA, IVehicleLineConfiguration.WL,
            IVehicleLineConfiguration.BEV,})
    @Retention(RetentionPolicy.SOURCE)
    public @interface IVehicleLineConfiguration {
        int TORO  = 53;
        int STRADA = 102;
        int WL = 101;
        int BEV = 105;
        int MP = 93;
        int RENEGADE = 88;
        int DUCATO = 113;
        int DUV = 110;
        int ARGOX = 103;
        int JUNIORJEEP = 116;
        int TIPO = 90;
        int PROMASTER = 114;
        int FASTBACK = 111;
        int DJ = 34;
        int DS = 29;
        int DT = 53;
        int DT25 = 124;
        int D2 = 31;
        int RU = 45;
        int DT25_MODEL_YEAR = 25;
    }

    /**
     * @brief All camera icon states are added here
     */
    @IntDef({ICameraIconState.DISABLE_CAMERA_ICON, ICameraIconState.ENABLE_CAMERA_ICON, ICameraIconState.GRAY_OUT_CAMERA_ICON,
            ICameraIconState.DEACTIVATE_CAMERA_ICON})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ICameraIconState {
        int DISABLE_CAMERA_ICON = 0;
        int ENABLE_CAMERA_ICON = 1;
        int GRAY_OUT_CAMERA_ICON = 2;
        int DEACTIVATE_CAMERA_ICON = 3;
    }

    /**
     * @brief All camera icon states are added here for vehicle deamon
     */
    @IntDef({IVehicleCameraIconState.VEHICLE_CARGO_CAMERA, IVehicleCameraIconState.VEHICLE_BACKUP_CAMERA, IVehicleCameraIconState.VEHICLE_SURROUND_CAMERA,
            IVehicleCameraIconState.VEHICLE_REAR_VIEW_CAMERA, IVehicleCameraIconState.VEHICLE_FORWARD_FACING_CAMERA, IVehicleCameraIconState.VEHICLE_AUX_CAMERA_1,
            IVehicleCameraIconState.VEHICLE_AUX_CAMERA_2, IVehicleCameraIconState.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA,
            IVehicleCameraIconState.VEHICLE_TRAILER_REVERSE_CAMERA})
    @Retention(RetentionPolicy.SOURCE)
    public @interface IVehicleCameraIconState {
        int VEHICLE_CARGO_CAMERA = 1391;
        int VEHICLE_BACKUP_CAMERA = 1392;
        int VEHICLE_SURROUND_CAMERA = 1393;
        int VEHICLE_REAR_VIEW_CAMERA = 1394;
        int VEHICLE_FORWARD_FACING_CAMERA = 1428;
        int VEHICLE_AUX_CAMERA_1 = 1402;
        int VEHICLE_AUX_CAMERA_2 = 1403;
        int VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA = 3054;
        int VEHICLE_TRAILER_REVERSE_CAMERA = 3053;
        int VEHICLE_LEFT_MIRROR_VIEW = 3107;
        int VEHICLE_RIGHT_MIRROR_VIEW = 3108;
        int VEHICLE_TOP_PLUS_FRONT_CAMERA = 3135;
        int VEHICLE_TOP_PLUS_REAR_CAMERA = 3136;
        int VEHICLE_FRONT_CROSS_PATH_CAMERA = 3137;
        int VEHICLE_REAR_CROSS_PATH_CAMERA = 3138;
        int VEHICLE_TRAILER_SVC_FRONT_VIEW = 3150;
        int VEHICLE_TRAILER_SVC_REAR_VIEW = 3151;
        int VEHICLE_TRAILER_SVC_LEFT_VIEW = 3152;
        int VEHICLE_TRAILER_SVC_RIGHT_VIEW = 3153;
        int NOTIFY_IGN_ALL_CAMERA = 3129;
    }

    /**
     * Constants for screen size
     */
    @IntDef({ScreenSize.SEVEN_INCH, ScreenSize.EIGHT_INCH, ScreenSize.NINE_INCH,
            ScreenSize.TEN_INCH, ScreenSize.TEN_POINT_TWO_FIVE_INCH, ScreenSize.TEN_POINT_ONE_P})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ScreenSize {
        int SEVEN_INCH = 1;
        int EIGHT_INCH = 2;
        int NINE_INCH = 3;
        int TEN_INCH = 4;
        int TEN_POINT_TWO_FIVE_INCH = 5;
        int EIGHT_POINT_FOUR = 6;
        int TEN_POINT_ONE = 7;
        int TEN_POINT_ONE_P = 8;
    }

    /**
     * Constants for more cams button press status
     */
    @IntDef({IMorecamsButtonPressStatus.NOT_PRESSED, IMorecamsButtonPressStatus.PRESSED})
    @Retention(RetentionPolicy.SOURCE)
    public @interface IMorecamsButtonPressStatus {
        int NOT_PRESSED = 0;
        int PRESSED = 1;
    }

    /**
     * Constants for screen size
     */
    @IntDef({ICameraIcon.VEHICLE_CONTROLS, ICameraIcon.APPDRAWER, ICameraIcon.STATUS_BAR,
            ICameraIcon.SHORTCUT, ICameraIcon.ALL})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ICameraIcon {
        int VEHICLE_CONTROLS = 1;
        int APPDRAWER = 2;
        int STATUS_BAR = 3;
        int SHORTCUT = 4;
        int ALL = 5;
    }

    /**
     * @brief All svc camera view constants are added here
     */
    @IntDef({ISvcCameraLaunchViews.SVC_FORWARD_FACING_VIEW})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ISvcCameraLaunchViews {
        int SVC_OFF = 0;
        int SVC_TOP_PLUS_REAR_VIEW = 1;
        int SVC_REAR_CROSS_PATH_VIEW = 2;
        int SVC_FRONT_CROSS_PATH_VIEW = 3;
        int SVC_TOP_PLUS_FRONT_VIEW = 4;
        int SVC_REAR_VIEW_CAMERA = 5;
        int SVC_CARGO_CAMERA_VIEW = 6;
        int SVC_TRAILER_REVERSE_GUIDANCE = 7;
        int SVC_FORWARD_FACING_VIEW = 8;
    }

    /**
     * @brief All Gear Engaged status constants are added here
     */
    @IntDef({IGearEngagedStatus.INITIALIZE, IGearEngagedStatus.GEAR_1, IGearEngagedStatus.GEAR_2,
            IGearEngagedStatus.GEAR_3, IGearEngagedStatus.GEAR_4, IGearEngagedStatus.GEAR_5,
            IGearEngagedStatus.GEAR_6, IGearEngagedStatus.GEAR_7, IGearEngagedStatus.GEAR_8,
            IGearEngagedStatus.GEAR_9, IGearEngagedStatus.P, IGearEngagedStatus.N, IGearEngagedStatus.R,
            IGearEngagedStatus.D, IGearEngagedStatus.L, IGearEngagedStatus.M, IGearEngagedStatus.S, IGearEngagedStatus.SNA})
    @Retention(RetentionPolicy.SOURCE)
    public @interface IGearEngagedStatus {
        int INITIALIZE = 0;
        int GEAR_1 = 1;
        int GEAR_2 = 2;
        int GEAR_3 = 3;
        int GEAR_4 = 4;
        int GEAR_5 = 5;
        int GEAR_6 = 6;
        int GEAR_7 = 7;
        int GEAR_8 = 8;
        int GEAR_9 = 9;
        int P = 12;
        int N = 13;
        int R = 14;
        int D = 15;
        int L = 16;
        int M = 17;
        int S = 18;
        int SNA = 31;
    }
}
