/**
 * @file        CameraConstants.java
 * @brief       This file contains the constants used for normal rvc overlay hmi
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy Surendran
 */

package com.mitsubishielectric.ahu.app.normalrvc.common.utilities;

/**
 * @brief  This class defines the constants used in UI.
 */

public final class CameraConstants {
    /**
     * Normal rvc HMI trace log tag.
     */
    public static final String TAG = "NormalRvcOverlayHmi";
    /**
     * Integer value for bind success.
     */
    public static final int BIND_SUCCESS = 1;
    /**
     * Integer value for bind not success.
     */
    public static final int BIND_NOT_SUCCESS = -1;
    /**
     * variable to store camera video input missing.
     */
    public static final int CAMERA_VIDEO_INPUT_MISSING = 31;
    /**
     * variable to draw canvas.
     */
    public static final int DRAW_CANVAS = 9;
    /**
     * variable to draw canvas after caution message delay.
     */
    public static final int DRAW_CANVAS_AFTER_CAUTION_MSG_DELAY = 10;
    /**
     * variable to draw canvas for zoom button.
     */
    public static final int CANVAS_ZOOM_BUTTON_DRAW = 11;
    /**
     * variable to draw canvas on hatch status change.
     */
    public static final int HATCH_STATUS_CHANGED = 12;
    /**
     * variable to refresh.
     */
    public static final int CAMERA_REFRESH_RECYCLER = 17;
    /**
     * variable for trailer connected state.
     */
    public static final int CAMERA_TRAILER_SVC_CONNECTED = 19;
    /**
     * variable to refresh aux camera button view.
     */
    public static final int AUX_CAMERA_VISIBILITY_UPDATE = 18;
    /**
     * variable to close morecams.
     */
    public static final int CAMERA_CLOSE_MORE_CAMS = 22;
    /**
     * variable to refresh.
     */
    public static final int CAMERA_REFRESH_RECYCLER_ON_SCROLL = 25;
    /**
     * variable to show no message.
     */
    public static final int DRAW_CANVAS_AFTER_NO_DELAY = 26;
    /**
     * Variable for denoting constant value Zero.
     */
    public static final int CONST_ZERO = 0;
    /**
     * Variable for denoting constant value One.
     */
    public static final int CONST_ONE = 1;
    /**
     * Variable for denoting constant value four.
     */
    public static final int CONST_FOUR = 4;
    /**
     * Variable for denoting constant value five.
     */
    public static final int CONST_FIVE = 5;
    /**
     * Variable for denoting constant value six.
     */
    public static final int CONST_SIX = 6;
    /**
     * Variable for denoting constant value minus one.
     */
    public static final int CONST_MINUS_ONE = -1;
    /**
     * Variable for denoting constant value two.
     */
    public static final int CONST_TWO = 2;

    /**
     * Variable for denoting constant value four.
     */
    public static final int CONST_THREE = 3;

    /**
     * Static variable to store camera status unavailable
     */
    public static final int CAMERA_STATUS_UNAVAILABLE = 2;
    /**
     * Static variable to store camera zoom invalid status
     */
    public static final int ZOOM_BUTTON_STATUS_INVALID = -1;

    /**
     * Static variable to store camera zoom not available status
     */
    public static final int GRAY_OUT_ZOOM_BUTTON = 0;
    /**
     * Static variable to store camera zoom in status
     */
    public static final int DISPLAY_ZOOM_BUTTON_PLUS = 1;
    /**
     * Static variable to store camera zoom out status
     */
    public static final int DISPLAY_ZOOM_BUTTON_MINUS = 2;
    /**
     * Static variable to store parksense arc level onestatus
     */
    public static final int ARC_ONE = 1;
    /**
     * Static variable to store parksense arc level two status
     */
    public static final int ARC_TWO = 2;
    /**
     * Static variable to store parksense arc arc level three status
     */
    public static final int ARC_THREE = 3;
    /**
     * Static variable to store parksense arc level four status
     */
    public static final int ARC_FOUR = 4;
    /**
     * Static variable to store parksense arc  level five status
     */
    public static final int ARC_FIVE = 5;
    /**
     * Static variable to store parksense arc level six  status
     */
    public static final int ARC_SIX = 6;
    /**
     * Static variable to store parksense active status
     */
    public static final int PARK_SENSE_ACTIVE = 1;
    /**
     * Static variable to store parksense deactivated status
     */
    public static final int PARK_SENSE_DEACTIVATED = 0;
    /**
     * Static variable to store park sense message
     */
    public static final int CAMERA_SHOW_PARK_SENSE = 20;
    /**
     * Static variable to store park sense message
     */
    public static final int CAMERA_HIDE_PARK_SENSE = 21;
    /**
     * Constant to store POPUP_CLOSE_BUTTON.
     */
    public static final String POPUP_CLOSE_BUTTON = "com.mitsubishielectric.ahu.app.normalrvc.action.CLOSE_BUTTON";
    /**
     * Constant for Set Char Sequence Method name
     */
    public static final String SET_CHAR_SEQ_METHOD_NAME = "setText";
    /**
     * Constant to store Popup Priority for Normal Popups (Default Priority).
     */
    public static final int POPUP_PRIORITY = 3;
    /**
     * Static variable to camera not in position text status
     */
    public static final int CAMERA_NOT_IN_POSITION_TEXT_CLOSE = 13;
    /**
     * Static variable to camera available text status
     */
    public static final int CAMERA_AVAILABLE_MSG_BLUE_SCREEN = 27;
    /**
     * Static variable to camera unavailable text status
     */
    public static final int CAMERA_UNAVAILABLE_MESSAGE = 28;

    /**
     * Constant to store invalid popup receipt number.
     */
    public static final int INVALID_RECEIPT = -1;
    /**
     * Static variable to store parksense pam system status
     */
    public static final int PAM_SYSTEM_STS_OFF = 0;
    /**
     * Static variable to store parksense pam rear sensor status
     */
    public static final int PAM_REAR_SENSOR_STS_NOT_ACTIVE_BLOCKED = 1;
    /**
     * Static variable to store parksense pam rear sensor status
     */
    public static final int PAM_REAR_SENSOR_STS_NOT_ACTIVE_FAILURE = 2;
    /**
     * variable to store maximum no: of tasks.
     */
    public static final int MAX_NUM = 5;
    /**
     * Static variable to store CHMSL camera
     */
    public static final int CHMSL_CAMERA = 1;
    /**
     * Static variable to store AUX camera
     */
    public static final int AUX_CAMERA = 2;
    /**
     * Static variable to store TRAILER camera
     */
    public static final int TRAILER_SURROUND_CAMERA = 4;
    /**
     * variable to store the handler delay.
     */
    public static final int HANDLER_DELAY = 5000;
    /**
     * variable to store the camera button status.
     */
    public static final int CAMERA_BUTTON_DISABLED = 0;
    /**
     * variable to store camera button status.
     */
    public static final int CAMERA_BUTTON_ENABLED = 1;
    /**
     * variable to store button type
     */
    public static final int SURFACE_BUTTON = 1;
    /**
     * variable to store button type
     */
    public static final int TOUCH_BUTTON = 2;
    /**
     * variable to store cargo button type
     */
    public static final int INDEX_CARGO_BUTTON = 0;
    /**
     * variable to store backup button type
     */
    public static final int INDEX_BACKUP_BUTTON = 1;
    /**
     * variable to store aux1 button type
     */
    public static final int INDEX_AUX1_BUTTON = 2;
    /**
     * variable to store aux button type
     */
    public static final int INDEX_AUX_BUTTON = 4;
    /**
     * variable to store aux2 button type
     */
    public static final int INDEX_AUX2_BUTTON = 3;
    /**
     * variable to store zoom button type
     */
    public static final int INDEX_ZOOM_BUTTON = 5;
    /**
     * variable to store invalid value
     */
    public static final int INVALID_VALUE = -2;

    /**
     * Static variable to store VF Hmi Activity package
     */
    public static final String VF_HMI_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.app.vehicle";
    /**
     * Static variable to store VF Hmi Activity name
     */
    public static final String VF_HMI_ACTIVITY_NAME = ".VehicleMainActivity";

    /**
     * Static variable to intent extra for launching trailer svc settings menu
     */
    public static final String TRAILER_SETTINGS_SCREEN_LAUNCH_STRING = "extra_navigate_trailer_360_settings";

    /**
     * variable to store invalid value
     */
    public static final int INVALID_LAUNCH_VALUE = -1;

    /**
     * Variable to store empty string
     */
    public static final String EMPTY_STRING = "";

    /**********************More-Cams Scroll View Constants***************/
    /**
     * variable to store more cams scroll view height
     */
    public static final int MORE_CAMS_SCROLL_VIEW_HEIGHT = 320;

    /**
     * variable to store number of icons in a more cams popup page
     */
    public static final int MORE_CAMS_POPUP_ICONS_IN_PAGE = 6;

    /**
     * variable to store number of icons in a more cams popup row
     */
    public static final int MORE_CAMS_POPUP_ICONS_IN_ROW = 3;

    /**
     * variable to store spacing between more-cams icons
     */
    public static final int MORE_CAMS_POPUP_ICONS_SPACING = 5;

    /**
     * variable to store number of icons icon position two in more cams popup
     */
    public static final int MORE_CAMS_POPUP_ICON_POSITION_TWO = 2;
    /**
     * variable to store number of icons icon position three in more cams popup
     */
    public static final int MORE_CAMS_POPUP_ICON_POSITION_THREE = 3;
    /**
     * variable to store number of icons icon position five in more cams popup
     */
    public static final int MORE_CAMS_POPUP_ICON_POSITION_FIVE = 5;
    /**
     * variable to store number of icons icon position six in more cams popup
     */
    public static final int MORE_CAMS_POPUP_ICON_POSITION_SIX = 6;
    /**
     * variable to store number of icons icon position eight in more cams popup
     */
    public static final int MORE_CAMS_POPUP_ICON_POSITION_EIGHT = 8;
    /**
     * variable to store number of icons icon position nine in more cams popup
     */
    public static final int MORE_CAMS_POPUP_ICON_POSITION_NINE = 9;
    /**
     * variable to store number of icons icon position eleven in more cams popup
     */
    public static final int MORE_CAMS_POPUP_ICON_POSITION_ELEVEN = 11;
    /**
     * variable to store number of icons icon position twelve in more cams popup
     */
    public static final int MORE_CAMS_POPUP_ICON_POSITION_TWELVE = 12;
    /**
     * variable to store number of icons icon position fourteen in more cams popup
     */
    public static final int MORE_CAMS_POPUP_ICON_POSITION_FOURTEEN = 14;
    /**
     * variable to store number of icons icon position fifteen in more cams popup
     */
    public static final int MORE_CAMS_POPUP_ICON_POSITION_FIFTEEN = 15;
    /**
     * variable to store more cams popup activated when SVC camera is activated
     */
    public static final int MORE_CAMS_ACTIVATED_FOR_SVC = 1;
    /**
     * variable to indicate more cams popup activated for trsc-cvpm and trsc is active
     */
    public static final int MORE_CAMS_ACTIVATED_FOR_TRSC_CVPM_AND_TRSC_IS_ACTIVE = 2;

    /**
     * variable to indicate more cams popup activated for trsc-cvpm and trsc is not active
     */
    public static final int MORE_CAMS_ACTIVATED_FOR_TRSC_CVPM_AND_TRSC_IS_NOT_ACTIVE = 3;
    /**
     * variable to store main camera
     */
    public static final int MAIN_CAMERA = -1;
    /**
     * variable to show lock out popup
     */
    public static final int SHOW_LOCK_OUT_POPUP = 29;
    /**
     * variable to close lock out popup
     */
    public static final int CLOSE_LOCK_OUT_POPUP = 30;
    /**
     * variable to store lever position change
     */
    public static final int LEVER_POSITION_CHANGE = 32;
    /**
     * variable to store all cameras closed value.
     */
    public static final boolean ALL_CAMERAS_CLOSED = true;
    /**
     * variable to store camera rvc fragment tag.
     */
    public static final String CAMERA_RVC_FRAGMENT_TAG = "camera_rvc_fragment_tag";

    /**
     * @brief  CameraConstants constructor.
     */
    private CameraConstants() {
    }

}
