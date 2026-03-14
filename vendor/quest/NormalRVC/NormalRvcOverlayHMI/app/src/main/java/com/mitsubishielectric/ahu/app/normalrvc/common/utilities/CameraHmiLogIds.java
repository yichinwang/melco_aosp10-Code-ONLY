/**
 * @file        CameraHmiLogIds.java
 * @brief       This class is for saving Log IDs for NormalRvcOverlayHmi
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy S Surendran
 */

package com.mitsubishielectric.ahu.app.normalrvc.common.utilities;

/**
 * @brief This class is for saving Log IDs for NormalRvcOverlayHmi
 */
public class CameraHmiLogIds {
    /**
     * Log dog id for Camera Hmi ranges from 3000.
     */
    private static final int NORMALRVC_HMI_HEADER_ID_START = 3000;
    /**
     * Variable to represent savedInstanceState object is null.
     */
    public static final int CAMERA_MAIN_ACTIVITY_SAVEDINSTANCESTATE_NULL = NORMALRVC_HMI_HEADER_ID_START + 1;
    /**
     * Variable to represent savedInstanceState object is not null.
     */
    public static final int CAMERA_MAIN_ACTIVITY_SAVEDINSTANCESTATE_NOT_NULL = NORMALRVC_HMI_HEADER_ID_START + 2;
    /**
     * Variable to represent camera status from getCameraStatus() api.
     */
    public static final int CAMERA_RVC_FRAGMENT_GET_CAMERA_STATUS = NORMALRVC_HMI_HEADER_ID_START + 3;
    /**
     * Variable to represent camera status from notifyCameraStatus().
     */
    public static final int CAMERA_RVC_FRAGMENT_NOTIFY_CAMERA_STATUS = NORMALRVC_HMI_HEADER_ID_START + 4;
    /**
     * Variable to represent camera video input status.
     */
    public static final int CAMERA_RVC_FRAGMENT_GET_VIDEO_INPUT_STATUS = NORMALRVC_HMI_HEADER_ID_START + 5;
    /**
     * Variable to represent remote exception.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_REMOTE_EXCEPTION = NORMALRVC_HMI_HEADER_ID_START + 6;
    /**
     * Variable to represent service connection success.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_SERVICE_CONNECTED = NORMALRVC_HMI_HEADER_ID_START + 7;
    /**
     * Variable to represent service disconnected.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_SERVICE_DISCONNECTED = NORMALRVC_HMI_HEADER_ID_START + 8;
    /**
     * Variable to represent camera status set.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_CAMERA_STATUS_SET = NORMALRVC_HMI_HEADER_ID_START + 9;
    /**
     * Variable to represent camera hatch open status.
     */
    public static final int CAMERA_RVC_FRAGMENT_GET_HATCH_OPEN_STATUS = NORMALRVC_HMI_HEADER_ID_START + 10;
    /**
     * Variable to represent default case.
     */
    public static final int CAMERA_RVC_FRAGMENT_STATUS_NOT_HANDLED = NORMALRVC_HMI_HEADER_ID_START + 11;
    /**
     * Variable to represent camera unavailable.
     */
    public static final int CAMERA_RVC_FRAGMENT_CAMERA_UNAVAILABLE = NORMALRVC_HMI_HEADER_ID_START + 12;
    /**
     * Variable to represent camera text added.
     */
    public static final int CAMERA_RVC_FRAGMENT_INSIDE_TEXT_IN_CANVAS = NORMALRVC_HMI_HEADER_ID_START + 13;
    /**
     * Variable to represent camera touch button added.
     */
    public static final int CAMERA_RVC_FRAGMENT_INSIDE_ADD_TOUCH_BUTTON = NORMALRVC_HMI_HEADER_ID_START + 14;
    /**
     * Variable to represent camera touch button removed.
     */
    public static final int CAMERA_RVC_FRAGMENT_INSIDE_REMOVE_TOUCH_BUTTON = NORMALRVC_HMI_HEADER_ID_START + 15;
    /**
     * Variable to represent camera canvas cleared.
     */
    public static final int CAMERA_RVC_FRAGMENT_INSIDE_REDRAW = NORMALRVC_HMI_HEADER_ID_START + 16;
    /**
     * Variable to represent camera video input status missing.
     */
    public static final int CAMERA_RVC_FRAGMENT_NOTIFY_VIDEO_MISSING_MISS_VALUE = NORMALRVC_HMI_HEADER_ID_START + 17;
    /**
     * Variable to represent camera video input status not missing.
     */
    public static final int CAMERA_RVC_FRAGMENT_NOTIFY_VIDEO_NOT_MISSING = NORMALRVC_HMI_HEADER_ID_START + 18;
    /**
     * Variable to indicate surface is released.
     */
    public static final int CAMERA_RVC_FRAGMENT_SURFACE_RELEASED = NORMALRVC_HMI_HEADER_ID_START + 19;
    /**
     * Variable to indicate video input missing status.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_VIDEO_INPUT_MISS = NORMALRVC_HMI_HEADER_ID_START + 20;
    /**
     * Variable to indicate camera hmi application is finished.
     */
    public static final int CAMERA_RVC_HMI_APP_CLOSED = NORMALRVC_HMI_HEADER_ID_START + 21;
    /**
     * Variable to indicate camera hmi application called start camera() api.
     */
    public static final int CAMERA_RVC_FRAGMENT_START_CAMERA_API_CALL = NORMALRVC_HMI_HEADER_ID_START + 22;
    /**
     * Variable to indicate camera hmi application activation mode.
     */
    public static final int CAMERA_RVC_FRAGMENT_ACTIVATION_MODE = NORMALRVC_HMI_HEADER_ID_START + 23;
    /**
     * Variable to indicate camera hmi surface handler message not recognised.
     */
    public static final int NORMAL_RVC_SURFACE_HANDLER_HANDLE_MESSAGE_NOT_RECOGNISED = NORMALRVC_HMI_HEADER_ID_START
            + 24;
    /**
     * Variable to indicate camera surface is null.
     */
    public static final int CAMERA_RVC_SURFACE_HANDLER_HANDLE_MSG_SURFACE_NULL = NORMALRVC_HMI_HEADER_ID_START + 25;
    /**
     * Variable to indicate camera handler message value.
     */
    public static final int CAMERA_RVC_SURFACE_HANDLER_HANDLE_MSG_MESSAGE_VAL = NORMALRVC_HMI_HEADER_ID_START + 26;
    /**
     * Variable to indicate draw close button.
     */
    public static final int CAMERA_RVC_FRAGMENT_DRAW_CLOSE_BUTTON = NORMALRVC_HMI_HEADER_ID_START + 27;
    /**
     * Variable to indicate surface is locked.
     */
    public static final int NORMAL_RVC_SURFACE_HANDLER_SURFACE_LOCKED = NORMALRVC_HMI_HEADER_ID_START + 28;
    /**
     * Variable to indicate surface is unlocked.
     */
    public static final int NORMAL_RVC_SURFACE_HANDLER_SURFACE_UNLOCKED = NORMALRVC_HMI_HEADER_ID_START + 29;
    /**
     * Variable to check surface is valid or not.
     */
    public static final int CAMERA_RVC_SURFACE_HANDLER_HANDLE_MSG_SURFACE_IS_VALID = NORMALRVC_HMI_HEADER_ID_START
            + 30;
    /**
     * Variable to indicate onDestroyView.
     */
    public static final int CAMERA_RVC_FRAGMENT_INSIDE_ON_DESTROY_VIEW = NORMALRVC_HMI_HEADER_ID_START + 31;
    /**
     * Variable to indicate surface is null in onDestroy().
     */
    public static final int CAMERA_RVC_FRAGMENT_RELEASE_SURFACE_SURFACE_NULL = NORMALRVC_HMI_HEADER_ID_START + 32;
    /**
     * Variable to indicate stop camera is called.
     */
    public static final int CAMERA_RVC_FRAGMENT_ON_CLICK_STOP_API_CALLED = NORMALRVC_HMI_HEADER_ID_START + 33;
    /**
     * Variable to indicate hatch status change is notified.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_ON_HATCH_STATUS_CHANGED = NORMALRVC_HMI_HEADER_ID_START + 34;
    /**
     * Variable to indicate hatch status notified value in CameraRvcFragment.
     */
    public static final int CAMERA_RVC_FRAGMENT_NOTIFY_HATCH_STATUS_VALUE = NORMALRVC_HMI_HEADER_ID_START + 35;
    /**
     * Variable to indicate onResume().
     */
    public static final int CAMERA_RVC_FRAGMENT_INSIDE_ONRESUME = NORMALRVC_HMI_HEADER_ID_START + 36;
    /**
     * Variable to indicate onPause().
     */
    public static final int CAMERA_RVC_FRAGMENT_INSIDE_ONPAUSE = NORMALRVC_HMI_HEADER_ID_START + 37;
    /**
     * Variable to indicate camera availability.
     */
    public static final int CAMERA_RVC_SURFACE_HANDLER_IS_CAMERA_UNAVAILABLE = NORMALRVC_HMI_HEADER_ID_START + 38;
    /**
     * Variable to indicate camera zoom button status update.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_ON_ZOOM_BUTTON_STATUS_UPDATE = NORMALRVC_HMI_HEADER_ID_START + 39;
    /**
     * Variable to indicate camera zoom button drawn.
     */
    public static final int CAMERA_RVC_FRAGMENT_DRAW_ZOOM_BUTTON = NORMALRVC_HMI_HEADER_ID_START + 40;
    /**
     * Variable to indicate camera zoom button touch action.
     */
    public static final int CAMERA_RVC_FRAGMENT_ON_TOUCH_GET_ACTION = NORMALRVC_HMI_HEADER_ID_START + 41;
    /**
     * Variable to indicate camera status.
     */
    public static final int CAMERA_RVC_FRAGMENT_CAMERA_STATUS = NORMALRVC_HMI_HEADER_ID_START + 42;
    /**
     * Variable to indicate camera type.
     */
    public static final int CAMERA_RVC_FRAGMENT_GET_CAMERA_TYPE = NORMALRVC_HMI_HEADER_ID_START + 43;
    /**
     * Variable to indicate touch is enabled.
     */
    public static final int CAMERA_RVC_FRAGMENT_ADD_TOUCH_ZOOM_BUTTON_ENABLED = NORMALRVC_HMI_HEADER_ID_START + 44;
    /**
     * Variable to indicate grey zoom button displayed.
     */
    public static final int CAMERA_RVC_FRAGMENT_ON_TOUCH_ZOOM_BUTTON_GREY_OUT = NORMALRVC_HMI_HEADER_ID_START + 45;
    /**
     * Variable to indicate zoom button state.
     */
    public static final int CAMERA_RVC_FRAGMENT_NOTIFY_ZOOM_BUTTON_STATE = NORMALRVC_HMI_HEADER_ID_START + 46;
    /**
     * Variable to indicate remote exception in camera status.
     */
    public static final int CAMERA_RVC_FRAGMENT_CAMERA_STATUS_REMOTE_EXCEPTION = NORMALRVC_HMI_HEADER_ID_START + 47;
    /**
     * Variable to indicate the zoom button status from model.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_GET_ZOOM_BUTTON_STATUS = NORMALRVC_HMI_HEADER_ID_START + 48;
    /**
     * Variable to indicate that zoom button status is false.
     */
    public static final int CAMERA_RVC_FRAGMENT_ZOOM_BUTTON_ON_TOUCH_SET_ZOOM_STATUS_FALSE
            = NORMALRVC_HMI_HEADER_ID_START + 49;
    /**
     * Variable to indicate that zoom button status is true.
     */
    public static final int CAMERA_RVC_FRAGMENT_ZOOM_BUTTON_ON_TOUCH_SET_ZOOM_STATUS_TRUE
            = NORMALRVC_HMI_HEADER_ID_START + 50;
    /**
     * Variable to indicate onStop.
     */
    public static final int CAMERA_RVC_FRAGMENT_INSIDE_ONSTOP = NORMALRVC_HMI_HEADER_ID_START + 51;
    /**
     * Variable to indicate onStop is executed.
     */
    public static final int CAMERA_RVC_FRAGMENT_INSIDE_ON_STOP_TRUE = NORMALRVC_HMI_HEADER_ID_START + 52;
    /**
     * Variable to indicate vehicle model.
     */
    public static final int CAMERA_RVC_FRAGMENT_GET_VEHICLE_MODEL = NORMALRVC_HMI_HEADER_ID_START + 53;
    /**
     * Variable to indicate remote exception in onTouch().
     */
    public static final int CAMERA_RVC_FRAGMENT_ON_TOUCH_REMOTE_EXCEPTION = NORMALRVC_HMI_HEADER_ID_START + 54;
    /**
     * Variable to indicate zoom button status.
     */
    public static final int CAMERA_RVC_FRAGMENT_GET_ZOOM_BUTTON_STATE = NORMALRVC_HMI_HEADER_ID_START + 55;
    /**
     * Variable to denote bundle is null.
     */
    public static final int CAMERA_RVC_FRAGMENT_BUNDLE_NULL = NORMALRVC_HMI_HEADER_ID_START + 56;
    /**
     * Variable to indicate broadcast onReceive.
     */
    public static final int NORMALRVC_BROADCAST_RECEIVER_ON_RECEIVE = NORMALRVC_HMI_HEADER_ID_START + 57;
    /**
     * Variable to indicate popup handling receiver onReceive.
     */
    public static final int NOTIFICATION_POPUP_HANDLING_RCVR_ON_RECEIVE = NORMALRVC_HMI_HEADER_ID_START + 58;
    /**
     * Variable to indicate popup handling receiver onReceive popup close button action.
     */
    public static final int NOTIFICATION_POPUP_HANDLING_RCVR_ON_RECEIVE_ACTION_POPUP_CLOSE_BTN =
            NORMALRVC_HMI_HEADER_ID_START + 59;
    /**
     * Variable to indicate popup listener on state changed.
     */
    public static final int NORMAL_RVC_POPUP_LISTENER_ON_STATE_CHANGED_DISPLAY_STATUS =
            NORMALRVC_HMI_HEADER_ID_START + 60;
    /**
     * Variable to indicate popup view show popup.
     */
    public static final int CAMERA_RVC_POPUP_VIEW_SHOW_POPUP = NORMALRVC_HMI_HEADER_ID_START + 61;
    /**
     * Variable to indicate popup view dismiss popup.
     */
    public static final int CAMERA_RVC_POPUP_VIEW_DISMISS_POPUP_RECEIPT_NUMBER =
            NORMALRVC_HMI_HEADER_ID_START + 62;
    /**
     * Variable to indicate popup displayed.
     */
    public static final int NORMAL_RVC_MODEL_POPUP_DISPLAYED = NORMALRVC_HMI_HEADER_ID_START + 63;
    /**
     * Variable to indicate remote exception in pop up model.
     */
    public static final int NORMAL_RVC_POPUP_MODEL_REMOTE_EXCEPTION = NORMALRVC_HMI_HEADER_ID_START + 64;
    /**
     * Variable to indicate popup view removed.
     */
    public static final int NORMAL_RVC_MODEL_POPUP_REMOVED = NORMALRVC_HMI_HEADER_ID_START + 65;
    /**
     * Variable to indicate popup service bind success.
     */
    public static final int NORMAL_RVC_POPUP_MODEL_BIND_POPUP_SUCCESS = NORMALRVC_HMI_HEADER_ID_START + 66;
    /**
     * Variable to indicate popup service bind failed.
     */
    public static final int NORMAL_RVC_POPUP_MODEL_BIND_POPUP_FAILED = NORMALRVC_HMI_HEADER_ID_START + 67;
    /**
     * Variable to indicate popup model receipt number.
     */
    public static final int NORMAL_RVC_POPUP_MODEL_SHOW_RECEIPT_NUM = NORMALRVC_HMI_HEADER_ID_START + 68;
    /**
     * Variable to indicate popup service connected.
     */
    public static final int NORMAL_RVC_POPUP_MODEL_POPUP_SERVICE_CONNECTED =
            NORMALRVC_HMI_HEADER_ID_START + 69;
    /**
     * Variable to indicate popup service disconnected.
     */
    public static final int NORMAL_RVC_POPUP_MODEL_POPUP_SERVICE_DISCONNECTED = NORMALRVC_HMI_HEADER_ID_START + 70;
    /**
     * Variable to indicate binder instance is null.
     */
    public static final int NORMAL_RVC_POPUP_MODEL_IBINDER_NULL = NORMALRVC_HMI_HEADER_ID_START + 71;
    /**
     * Variable to indicate poup is not dismissed.
     */
    public static final int NORMAL_RVC_MODEL_DISMISS_POPUP_INVALID_RECEIPT_NUMBER = NORMALRVC_HMI_HEADER_ID_START + 72;
    /**
     * Variable to indicate intent is null in popup handling receiver.
     */
    public static final int NOTIFICATION_POPUP_HANDLING_RCVR_ON_RECEIVE_INTENT_NULL = NORMALRVC_HMI_HEADER_ID_START
            + 73;
    /**
     * Variable to indicate intent action is null in popup handling receiver.
     */
    public static final int NOTIFICATION_POPUP_HANDLING_RCVR_ON_RECEIVE_ACTION_NULL = NORMALRVC_HMI_HEADER_ID_START
            + 74;
    /**
     * Variable to indicate camera hmi application launch mode.
     */
    public static final int CAMERA_RVC_FRAGMENT_LAUNCH_MODE = NORMALRVC_HMI_HEADER_ID_START + 75;
    /**
     * Variable to indicate on role changed.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_ON_ROLE_CHANGED = NORMALRVC_HMI_HEADER_ID_START + 76;
    /**
     * Variable to indicate remote exception in camera  role changed status.
     */
    public static final int CAMERA_RVC_FRAGMENT_CAMERA_GET_TOUCH_CONTROL_STATUS_REMOTE_EXCEPTION
            = NORMALRVC_HMI_HEADER_ID_START + 77;
    /**
     * Variable to indicate camera hmi  receiver restart intent.
     */
    public static final int CAMERA_RVC_RECEIVER_ON_FW_RESTART_INTENT = NORMALRVC_HMI_HEADER_ID_START + 78;
    /**
     * Variable to indicate camera hmi rebind restart context null.
     */
    public static final int CAMERA_RVC_REBIND_UNREGISTER_FW_RESTART_CONTEXT_NULL = NORMALRVC_HMI_HEADER_ID_START + 79;
    /**
     * Variable to indicate camera hmi register intent null.
     */
    public static final int CAMERA_RVC_REBIND_REGISTER_FW_RESTART_CONTEXT_NULL = NORMALRVC_HMI_HEADER_ID_START + 80;
    /**
     * Variable to indicate camera hmi rebind fw restart intent notnull.
     */
    public static final int CAMERA_RVC_REBIND_FW_RESTART_INTENT_IS_NOT_NUL = NORMALRVC_HMI_HEADER_ID_START + 81;
    /**
     * Variable to indicate camera hmi restart popup binder not null.
     */
    public static final int CAMERA_RVC_REBIND_FW_RESTART_POP_UP_BINDER_NOT_NULL = NORMALRVC_HMI_HEADER_ID_START + 82;
    /**
     * Variable to indicate camera hmi restart intent  null.
     */
    public static final int CAMERA_RVC_REBIND_FW_RESTART_INTENT_IS_NUL = NORMALRVC_HMI_HEADER_ID_START + 83;
    /**
     * Variable to indicate method get string resources
     */
    public static final int CAMERA_UTILS_GET_STRING_RESOURCES = NORMALRVC_HMI_HEADER_ID_START + 84;
    /**
     * Variable to indicate close button is displayed.
     */
    public static final int CAMERA_RVC_FRAGMENT_CLOSE_BTN_AVAILABILITY = NORMALRVC_HMI_HEADER_ID_START + 85;
    /**
     * Variable to indicate touch coordinates are passed.
     */
    public static final int CAMERA_RVC_FRAGMENT_ACTIVATE_TOUCH_COORDS = NORMALRVC_HMI_HEADER_ID_START + 86;
    /**
     * Variable to represent camera parkview added.
     */
    public static final int CAMERA_RVC_FRAGMENT_INSIDE_PARK_VIEW_IN_CANVAS = NORMALRVC_HMI_HEADER_ID_START + 87;
    /**
     * Variable to represent IParkAssistanceListener.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_ON_PARK_INFO = NORMALRVC_HMI_HEADER_ID_START + 88;
    /**
     * Variable to represent onStatusPam.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_ON_STATUS_PAM = NORMALRVC_HMI_HEADER_ID_START + 89;
    /**
     * Variable to represent touched x coordinate.
     */
    public static final int CAMERA_RVC_FRAGMENT_ON_TOUCH_GET_X = NORMALRVC_HMI_HEADER_ID_START + 90;
    /**
     * Variable to represent touched y coordinate.
     */
    public static final int CAMERA_RVC_FRAGMENT_ON_TOUCH_GET_Y = NORMALRVC_HMI_HEADER_ID_START + 91;
    /**
     * Variable to represent camera options.
     */
    public static final int CAMERA_RVC_FRAGMENT_GET_CAM_OPTIONS = NORMALRVC_HMI_HEADER_ID_START + 92;
    /**
     * Variable to represent status inside onCameraStatusSet.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_ON_CAMERA_STATUS_SET_STATUS = NORMALRVC_HMI_HEADER_ID_START + 93;
    /**
     * Variable to represent camera inside onCameraStatusSet.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_ON_CAMERA_STATUS_SET_CAMERA = NORMALRVC_HMI_HEADER_ID_START + 94;
    /**
     * Variable to represent status inside onCameraStatusSet.
     */
    public static final int CAMERA_RVC_FRAGMENT_NOTIFY_OPT_CAM_STATUS = NORMALRVC_HMI_HEADER_ID_START + 95;
    /**
     * Variable to represent camera inside onCameraStatusSet.
     */
    public static final int CAMERA_RVC_FRAGMENT_NOTIFY_OPT_CAM_CAMTYPE = NORMALRVC_HMI_HEADER_ID_START + 96;
    /**
     * Variable to indicate camera  buttons to drawn.
     */
    public static final int CAMERA_RVC_FRAGMENT_DRAW_OM_SCREEN_BUTTON = NORMALRVC_HMI_HEADER_ID_START + 97;
    /**
     * Variable to indicate launch mode for CHMSL.
     */
    public static final int CAMERA_RVC_FRAGMENT_LAUNCHMODE_CHMSL = NORMALRVC_HMI_HEADER_ID_START + 98;
    /**
     * Variable to indicate launch mode for AUX.
     */
    public static final int CAMERA_RVC_FRAGMENT_LAUNCHMODE_AUX = NORMALRVC_HMI_HEADER_ID_START + 99;
    /**
     * Variable to indicate surface is null.
     */
    public static final int CAMERA_RVC_OPT_SURFACE_HANDLER_HANDLE_MSG_SURFACE_NULL =
            NORMALRVC_HMI_HEADER_ID_START + 100;
    /**
     * Variable to indicate message inside handler class.
     */
    public static final int CAMERA_RVC_OPT_SURFACE_HANDLER_HANDLE_MSG_MESSAGE_VAL = NORMALRVC_HMI_HEADER_ID_START + 101;
    /**
     * Variable to indicate surface is valid.
     */
    public static final int CAMERA_RVC_OPT_SURFACE_HANDLER_HANDLE_MSG_SURFACE_IS_VALID =
            NORMALRVC_HMI_HEADER_ID_START + 102;
    /**
     * Variable to indicate surface is locked.
     */
    public static final int NORMAL_RVC_OPT_SURFACE_HANDLER_SURFACE_LOCKED = NORMALRVC_HMI_HEADER_ID_START + 103;
    /**
     * Variable to indicate surface is unlocked.
     */
    public static final int NORMAL_RVC_OPT_SURFACE_HANDLER_SURFACE_UNLOCKED = NORMALRVC_HMI_HEADER_ID_START + 104;
    /**
     * Variable to indicate message is not recognised.
     */
    public static final int NORMAL_RVC_OPT_SURFACE_HANDLER_HANDLE_MESSAGE_NOT_RECOGNISED =
            NORMALRVC_HMI_HEADER_ID_START + 105;
    /**
     * Variable to indicate video is not missing.
     */
    public static final int NORMAL_RVC_OPT_SURFACE_HANDLER_NOTIFY_VIDEO_NOT_MISSING =
            NORMALRVC_HMI_HEADER_ID_START + 106;
    /**
     * Variable to check if camera is unavailable.
     */
    public static final int NORMAL_RVC_OPT_SURFACE_HANDLER_IS_CAMERA_UNAVAILABLE = NORMALRVC_HMI_HEADER_ID_START + 107;
    /**
     * Variable to indicate camera is unavailable.
     */
    public static final int NORMAL_RVC_OPT_SURFACE_HANDLER_CAMERA_UNAVAILABLE = NORMALRVC_HMI_HEADER_ID_START + 108;
    /**
     * Variable to indicate canvas is null.
     */
    public static final int CAMERA_RVC_OPT_SURFACE_HANDLER_HANDLE_MSG_CANVAS_NULL = NORMALRVC_HMI_HEADER_ID_START + 109;
    /**
     * Variable to indicate if optional camera is active.
     */
    public static final int CAMERA_RVC_FRAGMENT_IS_OPT_CAM_ACTIVE = NORMALRVC_HMI_HEADER_ID_START + 110;
    /**
     * Variable to indicate if optional camera is active.
     */
    public static final int CAMERA_RVC_FRAGMENT_OPT_CAMTYPE_NOT_HANDLED = NORMALRVC_HMI_HEADER_ID_START + 111;
    /**
     * Variable to indicate launch mode of aux1.
     */
    public static final int CAMERA_RVC_FRAGMENT_MAP_LAUNCH_MODE_AUX1 = NORMALRVC_HMI_HEADER_ID_START + 112;
    /**
     * Variable to indicate launch mode of chmsl.
     */
    public static final int CAMERA_RVC_FRAGMENT_MAP_LAUNCH_MODE_CHMSL = NORMALRVC_HMI_HEADER_ID_START + 113;
    /**
     * Variable to indicate launch mode of camera.
     */
    public static final int CAMERA_RVC_FRAGMENT_MAP_LAUNCH_MODE_CAMERA_INDEX = NORMALRVC_HMI_HEADER_ID_START + 114;
    /**
     * Variable to indicate launch mode of camera.
     */
    public static final int CAMERA_RVC_FRAGMENT_MAP_LAUNCH_MODE_CAMERA = NORMALRVC_HMI_HEADER_ID_START + 115;
    /**
     * Variable to indicate filter button type.
     */
    public static final int CAMERA_RVC_FRAGMENT_FILTER_BUTTON = NORMALRVC_HMI_HEADER_ID_START + 116;
    /**
     * Variable to represent camera options null.
     */
    public static final int CAMERA_RVC_FRAGMENT_GET_CAM_OPTIONS_NULL = NORMALRVC_HMI_HEADER_ID_START + 117;
    /**
     * Variable to represent camera button null.
     */
    public static final int CAMERA_RVC_FRAGMENT_FILTER_AUX_CAM_BUTTONS_NULL = NORMALRVC_HMI_HEADER_ID_START + 118;
    /**
     * Variable to represent overlay surface.
     */
    public static final int CAMERA_RVC_FRAGMENT_GET_OVERLAY_SURFACE = NORMALRVC_HMI_HEADER_ID_START + 119;
    /**
     * Variable to represent touch control state
     */
    public static final int CAMERA_RVC_FRAGMENT_GET_TOUCH_CONTROL_STATE = NORMALRVC_HMI_HEADER_ID_START + 120;
    /**
     * Variable to represent park info.
     */
    public static final int CAMERA_RVC_FRAGMENT_REQUEST_PARK_INFO = NORMALRVC_HMI_HEADER_ID_START + 121;
    /**
     * Variable to represent touch cargo button.
     */
    public static final int CAMERA_RVC_FRAGMENT_ON_TOUCH_CARGO_BUTTON = NORMALRVC_HMI_HEADER_ID_START + 122;
    /**
     * Variable to represent touch backup button.
     */
    public static final int CAMERA_RVC_FRAGMENT_ON_TOUCH_BACKUP_BUTTON = NORMALRVC_HMI_HEADER_ID_START + 123;
    /**
     * Variable to represent touch aux one button.
     */
    public static final int CAMERA_RVC_FRAGMENT_ON_TOUCH_AUX_ONE_BUTTON = NORMALRVC_HMI_HEADER_ID_START + 124;
    /**
     * Variable to represent touch aux two button.
     */
    public static final int CAMERA_RVC_FRAGMENT_ON_TOUCH_AUX_TWO_BUTTON = NORMALRVC_HMI_HEADER_ID_START + 125;
    /**
     * Variable to represent touch aux button.
     */
    public static final int CAMERA_RVC_FRAGMENT_ON_TOUCH_AUX_BUTTON = NORMALRVC_HMI_HEADER_ID_START + 126;
    /**
     * Variable to represent set on touch.
     */
    public static final int CAMERA_RVC_FRAGMENT_SET_ON_TOUCH_FOR_SCREEN_BUTTONS = NORMALRVC_HMI_HEADER_ID_START + 127;
    /**
     * Variable to indicate camera  buttons to drawn.
     */
    public static final int CAMERA_RVC_FRAGMENT_FILTER_SCREEN_BUTTON = NORMALRVC_HMI_HEADER_ID_START + 128;
    /**
     * Variable to indicate aux camera availability.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_GET_AUX_CAMERA_AVAILABILITY = NORMALRVC_HMI_HEADER_ID_START + 129;
    /**
     * Variable to indicate get touch control status.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_GET_TOUCH_CONTROL_STATUS = NORMALRVC_HMI_HEADER_ID_START + 130;
    /**
     * Variable to indicate the AUX camera type started.
     */
    public static final int CAMERA_RVC_FRAGMENT_START_AUX_CAM_TYPE = NORMALRVC_HMI_HEADER_ID_START + 131;
    /**
     * Variable to indicate launch mode of aux2.
     */
    public static final int CAMERA_RVC_FRAGMENT_MAP_LAUNCH_MODE_AUX2 = NORMALRVC_HMI_HEADER_ID_START + 132;
    /**
     * Variable to indicate aux1 buttons is drawn.
     */
    public static final int CAMERA_RVC_FRAGMENT_FILTER_AUX_SCREEN_AUX1_BUTTON = NORMALRVC_HMI_HEADER_ID_START + 133;
    /**
     * Variable to indicate aux2 buttons is drawn.
     */
    public static final int CAMERA_RVC_FRAGMENT_FILTER_AUX_SCREEN_AUX2_BUTTON = NORMALRVC_HMI_HEADER_ID_START + 134;
    /**
     * Variable to indicate get pnet vehicle model.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_GET_PNET_VEHICLE_MODEL = NORMALRVC_HMI_HEADER_ID_START + 135;
    /**
     * Variable to indicate get pnet vehicle model exception.
     */
    public static final int CAMERA_RVC_FRAGMENT_CAMERA_GET_PNET_VEHICLE_MODEL_REMOTE_EXCEPTION
            = NORMALRVC_HMI_HEADER_ID_START + 136;
    /**
     * Variable to indicate pnet vehicle model.
     */
    public static final int CAMERA_RVC_FRAGMENT_GET_PNET_VEHICLE_MODEL = NORMALRVC_HMI_HEADER_ID_START + 137;
    /**
     * Variable to indicate camera not handled.
     */
    public static final int CAMERA_RVC_FRAGMENT_CAMERA_NOT_HANDLED = NORMALRVC_HMI_HEADER_ID_START + 138;
    /**
     * Variable to indicate optional camera type mapped to launch mode.
     */
    public static final int CAMERA_RVC_FRAGMENT_MAP_TO_LAUNCHMODE = NORMALRVC_HMI_HEADER_ID_START + 139;
    /**
     * Variable to indicate button colour  changed.
     */
    public static final int CAMERA_RVC_FRAGMENT_SHOW_BUTTON_SELECTION = NORMALRVC_HMI_HEADER_ID_START + 140;
    /**
     * Variable to represent camera not in position.
     */
    public static final int CAMERA_RVC_FRAGMENT_DRAW_CAMERA_UNAVAILABLE = NORMALRVC_HMI_HEADER_ID_START + 141;
    /**
     * Variable to represent camera started by user.
     */
    public static final int CAMERA_RVC_FRAGMENT_STARTED_BY_USER = NORMALRVC_HMI_HEADER_ID_START + 142;
    /**
     * Variable to represent get touch control status value.
     */
    public static final int CAMERA_RVC_FRAGMENT_GET_TOUCH_CONTROL_STATUS = NORMALRVC_HMI_HEADER_ID_START + 143;
    /**
     * Variable to indicate launch mode of aux1.
     */
    public static final int CAMERA_RVC_FRAGMENT_MAP_LAUNCH_MODE_TRAILER = NORMALRVC_HMI_HEADER_ID_START + 144;
    /**
     * Variable to indicate hatch status notified value in CameraRvcFragment.
     */
    public static final int CAMERA_RVC_FRAGMENT_NOTIFY_TRIALER_VIEW_CHANGE = NORMALRVC_HMI_HEADER_ID_START + 145;
    /**
     * Variable to represent vehicle configuration mismatch.
     */
    public static final int CAMERA_RVC_FRAGMENT_VEHICLE_CONFIGURATION_MATCH_STATUS
            = NORMALRVC_HMI_HEADER_ID_START + 146;
    /**
     * Variable to indicate which buttons are enabled.
     */
    public static final int CAMERA_RVC_FRAGMENT_FILTER_BUTTON_CARGO_ENABLED = NORMALRVC_HMI_HEADER_ID_START + 147;
    /**
     * Variable to indicate which buttons are enabled.
     */
    public static final int CAMERA_RVC_FRAGMENT_FILTER_BUTTON_BACKUP_ENABLED = NORMALRVC_HMI_HEADER_ID_START + 148;
    /**
     * Variable to indicate which buttons are enabled.
     */
    public static final int CAMERA_RVC_FRAGMENT_FILTER_BUTTON_AUX_ENABLED = NORMALRVC_HMI_HEADER_ID_START + 149;
    /**
     * Variable to indicate which buttons are enabled.
     */
    public static final int CAMERA_RVC_FRAGMENT_FILTER_BUTTON_ZOOM_ENABLED = NORMALRVC_HMI_HEADER_ID_START + 150;
    /**
     * Variable to represent camera options.
     */
    public static final int CAMERA_RVC_FRAGMENT_IS_DIGIATL_CHMSL_CAMERA_AVAILABLE = NORMALRVC_HMI_HEADER_ID_START + 151;
    /**
     * Variable to indicate current camera screen.
     */
    public static final int CAMERA_RVC_FRAGMENT_CURRENT_CAMERA_SCREEN = NORMALRVC_HMI_HEADER_ID_START + 152;
    /**
     * Variable to indicate current camera screen rvc or cargo.
     */
    public static final int CAMERA_RVC_FRAGMENT_SHOW_SELECTION_FOR_RVC_CARGO = NORMALRVC_HMI_HEADER_ID_START + 153;
    /**
     * Variable to indicate cargo cam started.
     */
    public static final int CAMERA_RVC_FRAGMENT_IS_CARGO_STARTED = NORMALRVC_HMI_HEADER_ID_START + 154;
    /**
     * Variable to indicate rvc cam started.
     */
    public static final int CAMERA_RVC_FRAGMENT_IS_RVC_STARTED = NORMALRVC_HMI_HEADER_ID_START + 155;
    /**
     * Variable to represent camera options.
     */
    public static final int CAMERA_RVC_FRAGMENT_FIND_TRAILER_SVC_VIEW = NORMALRVC_HMI_HEADER_ID_START + 156;
    /**
     * Variable to represent trailer setting program status.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_GET_TRAILER_SETTING_PROGRAM_STATUS
            = NORMALRVC_HMI_HEADER_ID_START + 157;
    /**
     * Variable to represent trailer setting program status.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_GET_TRAILER_SETTING_PROGRAM_STATUS_EXCEPTION
            = NORMALRVC_HMI_HEADER_ID_START + 158;

    /**
     * Variable to indicate camera hmi application launched VH HMI application.
     */
    public static final int CAMERA_RVC_FRAGMENT_START_TRAILER_SETTINGS_SCREEN
            = NORMALRVC_HMI_HEADER_ID_START + 159;
    /**
     * Variable to indicate camera hmi application need to launch VH HMI application.
     */
    public static final int CAMERA_RVC_FRAGMENT_TRAILER_SETTINGS_NOT_PROGRAMMED
            = NORMALRVC_HMI_HEADER_ID_START + 160;
    /**
     * Variable to represent camera parkview added.
     */
    public static final int CAMERA_RVC_FRAGMENT_ADD_MORE_CAMS_RECYCLER_TO_CANVAS = NORMALRVC_HMI_HEADER_ID_START + 161;
    /**
     * Variable to represent camera onclick added.
     */
    public static final int CAMERA_RVC_FRAGMENT_ON_CLICK = NORMALRVC_HMI_HEADER_ID_START + 162;
    /**
     * Variable to represent camera button
     */
    public static final int CAMERA_RVC_FRAGMENT_ON_CLICK_FAVOURITES_BUTTON = NORMALRVC_HMI_HEADER_ID_START + 163;
    /**
     * Variable to represent camera button.
     */
    public static final int CAMERA_RVC_FRAGMENT_ON_CLICK_VEHICLE_BUTTON = NORMALRVC_HMI_HEADER_ID_START + 164;
    /**
     * Variable to represent camera button
     */
    public static final int CAMERA_RVC_FRAGMENT_ON_CLICK_TRAILER_BUTTON = NORMALRVC_HMI_HEADER_ID_START + 165;
    /**
     * Variable to represent camera button.
     */
    public static final int CAMERA_RVC_FRAGMENT_ON_CLICK_AUX_BUTTON = NORMALRVC_HMI_HEADER_ID_START + 166;
    /**
     * Variable to represent camera button.
     */
    public static final int CAMERA_RVC_FRAGMENT_ON_CLICK_MORE_CAM_CLOSE_BUTTON = NORMALRVC_HMI_HEADER_ID_START + 167;
    /**
     * Variable to represent camera inside getFavCamType.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_GET_FAV_CAM_TYPE = NORMALRVC_HMI_HEADER_ID_START + 168;
    /**
     * Variable to represent camera inside getFavCamType.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_GET_FAV_CAM_TYPE_VALUE = NORMALRVC_HMI_HEADER_ID_START + 169;
    /**
     * Variable to represent camera inside getFavCamType.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_GET_FAV_CAM_TYPE_EXCEPTION = NORMALRVC_HMI_HEADER_ID_START + 170;
    /**
     * Variable to represent camera inside notifyMoreCamsStatusChanged.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_NOTIFY_MORE_CAM_STATUS_CHANGED_STATUS
            = NORMALRVC_HMI_HEADER_ID_START + 171;
    /**
     * Variable to represent camera inside notifyMoreCamsStatusChanged.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_NOTIFY_MORE_CAM_STATUS_CHANGED_CAMERA
            = NORMALRVC_HMI_HEADER_ID_START + 172;
    /**
     * Variable to represent camera inside getFavCamType.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_NOTIFY_IMAGE_DEFEAT_STATUS
            = NORMALRVC_HMI_HEADER_ID_START + 173;
    /**
     * Variable to represent camera inside getFavCamType.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_NOTIFY_IMAGE_DEFEAT_STATUS_CAMERA
            = NORMALRVC_HMI_HEADER_ID_START + 174;
    /**
     * Variable to represent camera inside getOptionalCamera.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_GET_OPTIONAL_CAMERAS
            = NORMALRVC_HMI_HEADER_ID_START + 175;
    /**
     * Variable to represent camera inside getOptionalCamera.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_GET_OPTIONAL_CAMERAS_EXCEPTION
            = NORMALRVC_HMI_HEADER_ID_START + 176;
    /**
     * Variable to represent camera inside getOptionalCamera.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_GET_OPTIONAL_CAMERAS_INTERFACE_NULL
            = NORMALRVC_HMI_HEADER_ID_START + 177;
    /**
     * Variable to indicate the backup cam availability  .
     */
    public static final int CAMERA_RVC_FRAGMENT_IS_BACKUP_CAM_AVAILABLE
            = NORMALRVC_HMI_HEADER_ID_START + 178;
    /**
     * Variable to indicate the svc cam availability  .
     */
    public static final int CAMERA_RVC_FRAGMENT_IS_SVC_CAM_AVAILABLE
            = NORMALRVC_HMI_HEADER_ID_START + 179;
    /**
     * Variable to indicate the cargo cam availability  .
     */
    public static final int CAMERA_RVC_FRAGMENT_IS_CARGO_CAM_AVAILABLE
            = NORMALRVC_HMI_HEADER_ID_START + 180;
    /**
     * Variable to indicate the trg cam availability  .
     */
    public static final int CAMERA_RVC_FRAGMENT_IS_TRG_CAM_AVAILABLE
            = NORMALRVC_HMI_HEADER_ID_START + 181;
    /**
     * Variable to indicate the trailer svc cam availability  .
     */
    public static final int CAMERA_RVC_FRAGMENT_IS_TRAILER_SVC_CAM_AVAILABLE
            = NORMALRVC_HMI_HEADER_ID_START + 182;
    /**
     * Variable to indicate getAuxCameraList
     */
    public static final int CAMERA_RVC_FRAGMENT_GET_AUX_CAMERA_LIST
            = NORMALRVC_HMI_HEADER_ID_START + 183;
    /**
     * Variable to indicate getVehicleCameraList
     */
    public static final int CAMERA_RVC_FRAGMENT_GET_VEHICLE_CAMERA_LIST
            = NORMALRVC_HMI_HEADER_ID_START + 184;
    /**
     * Variable to indicate getTrailerCameraList
     */
    public static final int CAMERA_RVC_FRAGMENT_GET_TRAILER_CAMERA_LIST
            = NORMALRVC_HMI_HEADER_ID_START + 185;
    /**
     * Variable to indicate getCameraButtonImage
     */
    public static final int CAMERA_RVC_FRAGMENT_GET_CAM_BUTTON_IMAGE
            = NORMALRVC_HMI_HEADER_ID_START + 186;
    /**
     * Variable to indicate onItemClick
     */
    public static final int CAMERA_RVC_FRAGMENT_ON_ITEM_CLICK
            = NORMALRVC_HMI_HEADER_ID_START + 187;
    /**
     * Variable to indicate onItemClick
     */
    public static final int CAMERA_RVC_FRAGMENT_ADD_MORE_CAM_BUTTON_DATA
            = NORMALRVC_HMI_HEADER_ID_START + 188;
    /**
     * Variable to indicate the trg cam availability  .
     */
    public static final int CAMERA_RVC_FRAGMENT_IS_MIRROR_VIEW_AVAILABLE
            = NORMALRVC_HMI_HEADER_ID_START + 189;
    /**
     * Variable to indicate the more cams  .
     */
    public static final int CAMERA_RVC_FRAGMENT_IS_MORE_CAMS_VISIBLE
            = NORMALRVC_HMI_HEADER_ID_START + 190;
    /**
     * Variable to represent trailer setting program status.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_GET_TRAILER_SVC_CON_STATUS
            = NORMALRVC_HMI_HEADER_ID_START + 191;
    /**
     * Variable to represent trailer setting program status.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_GET_TRAILER_SVC_CON_STATUS_EXCEPTION
            = NORMALRVC_HMI_HEADER_ID_START + 192;
    /**
     * Variable to indicate rvc cam started.
     */
    public static final int CAMERA_RVC_MORECAMS_TOUCH_BUTTONS_NOT_ADDED = NORMALRVC_HMI_HEADER_ID_START + 193;
    /**
     * Variable to represent trailer setting program status.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_SEND_MORE_CAMS_CLOSE_BUTTON_PRESS_TO_NCD
            = NORMALRVC_HMI_HEADER_ID_START + 194;
    /**
     * Variable to represent more cams popup close button press status.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_SEND_MORE_CAMS_CLOSE_BUTTON_PRESS_EXCEPTION
            = NORMALRVC_HMI_HEADER_ID_START + 195;
    /**
     * Variable to indicate updateMainCamSurface method called.
     */
    public static final int CAMERA_RVC_FRAGMENT_UPDATE_MAIN_CAM_SURFACE
            = NORMALRVC_HMI_HEADER_ID_START + 196;
    /**
     * Variable to indicate isOptCamLaunched method called.
     */
    public static final int CAMERA_RVC_FRAGMENT_IS_OPT_CAM_LAUNCHED
            = NORMALRVC_HMI_HEADER_ID_START + 197;
    /**
     * Variable to indicate resetOptCameraButtons method called.
     */
    public static final int CAMERA_RVC_FRAGMENT_RESET_OPT_CAM_TOUCH_BTNS
            = NORMALRVC_HMI_HEADER_ID_START + 198;
    /**
     * Variable to indicate resetOptCameraButtons method called.
     */
    public static final int CAMERA_RVC_FRAGMENT_RESET_OPT_CAM_SURFACE_BTNS
            = NORMALRVC_HMI_HEADER_ID_START + 199;
    /**
     * Variable to indicate main camera stop conditions.
     */
    public static final int CAMERA_RVC_HMI_MAIN_CAMERA_STOP_ENVIRONMENT
            = NORMALRVC_HMI_HEADER_ID_START + 200;

    /**
     * Variable to indicate main camera stop conditions.
     */
    public static final int CAMERA_RVC_HMI_MAIN_CAMERA_STOP_INHIBIT_STATUS_SET
            = NORMALRVC_HMI_HEADER_ID_START + 201;
    /**
     * Variable to represent camera video input status.
     */
    public static final int CAMERA_RVC_OPT_SURFACE_HANDLER_CAMERA_TYPE = NORMALRVC_HMI_HEADER_ID_START + 202;
    /**
     * Variable to represent set camera type info.
     */
    public static final int CAMERA_RVC_OPT_SURFACE_HANDLER_SET_CAMERA = NORMALRVC_HMI_HEADER_ID_START + 203;
    /**
     * Variable to indicate RVC button status.
     */
    public static final int CAMERA_RVC_FRAGMENT_DRAW_ON_SCREEN_BUTTON_RVC = NORMALRVC_HMI_HEADER_ID_START + 204;
    /**
     * Variable to represent aux button status.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_AUX_CAM_BTN_STATUS = NORMALRVC_HMI_HEADER_ID_START + 205;
    /**
     * Variable to represent aux camera button status from notifyAuxCameraButtonStatus().
     */
    public static final int CAMERA_RVC_FRAGMENT_NOTIFY_AUX_BTN_STATUS = NORMALRVC_HMI_HEADER_ID_START + 206;
    /**
     * Variable to represent update aux visibility method invoked
     */
    public static final int CAMERA_RVC_FRAGMENT_UPDT_AUX_BTN_VISIBILITY = NORMALRVC_HMI_HEADER_ID_START + 207;
    /**
     * Variable to indicate aux camera button status.
     */
    public static final int CAMERA_RVC_FRAGMENT_AUX_CAMERA_BTN_STATUS = NORMALRVC_HMI_HEADER_ID_START + 208;
    /**
     * Variable to indicate methodcanvas api called.
     */
    public static final int NORMAL_RVC_SURFACE_HANDLER_METHOD_CANVAS = NORMALRVC_HMI_HEADER_ID_START + 209;
    /**
     * Variable to indicate canvas redrawn on aux button change.
     */
    public static final int NORMAL_RVC_SURFACE_HANDLER_AUX_BTN_CANVAS_DRAW = NORMALRVC_HMI_HEADER_ID_START + 210;
    /**
     * Variable to represent camera inside manual selection of aux camera.
     */
    public static final int CAMERA_RVC_FRAGMENT_NOTIFY_OPT_CAM_AUX = NORMALRVC_HMI_HEADER_ID_START + 211;
    /**
     * Variable to indicate popup view show popup type info.
     */
    public static final int CAMERA_RVC_POPUP_VIEW_SHOW_POPUP_TYPE = NORMALRVC_HMI_HEADER_ID_START + 212;
    /**
     * Variable to indicate trailer svc popup view show popup.
     */
    public static final int CAMERA_RVC_POPUP_VIEW_SHOW_TRAILER_SVC_POPUP = NORMALRVC_HMI_HEADER_ID_START + 213;
    /**
     * Variable to indicate popup handling receiver onReceive action.
     */
    public static final int NOTIFICATION_POPUP_HANDLING_RCVR_ON_RECEIVE_ACTION = NORMALRVC_HMI_HEADER_ID_START + 214;
    /**
     * Variable to indicate trailer svc popup view show popup receipt
     */
    public static final int CAMERA_RVC_POPUP_VIEW_SHOW_TRAILER_SVC_POPUP_RECEIPT = NORMALRVC_HMI_HEADER_ID_START + 215;
    /**
     * Variable to represent set Camera Stop Chatting Activated status
     */
    public static final int CAMERA_RVC_OPT_SURFACE_HANDLER_SET_CHATRNG_ACT = NORMALRVC_HMI_HEADER_ID_START + 216;
    /**
     * Variable to represent display close button
     */
    public static final int CAMERA_RVC_OPT_SURFACE_HANDLER_DISP_CLOSE_BTN = NORMALRVC_HMI_HEADER_ID_START + 217;
    /**
     * Variable to represent park info status changed
     */
    public static final int CAMERA_RVC_FRAGMENT_PARK_INFO_STATUS_CHANGED = NORMALRVC_HMI_HEADER_ID_START + 218;
    /**
     * Variable to represent started camera
     */
    public static final int CAMERA_RVC_FRAGMENT_STARTED_CAMERA = NORMALRVC_HMI_HEADER_ID_START + 219;
    /**
     * Variable to represent started camera
     */
    public static final int CAMERA_RVC_FRAGMENT_UPDATE_BIND_STARTED_CAMERA = NORMALRVC_HMI_HEADER_ID_START + 220;
    /**
     * Variable to represent started camera
     */
    public static final int CAMERA_RVC_FRAGMENT_DRAW_CANVAS_STARTED_CAMERA = NORMALRVC_HMI_HEADER_ID_START + 221;
    /**
     * Variable to represent started camera
     */
    public static final int CAMERA_RVC_FRAGMENT_OPTIONAL_STATUS_STARTED_CAMERA = NORMALRVC_HMI_HEADER_ID_START + 222;
    /**
     * Variable to represent started camera
     */
    public static final int CAMERA_RVC_FRAGMENT_DELAY_EXPIRED_STARTED_CAMERA = NORMALRVC_HMI_HEADER_ID_START + 223;
    /**
     * Variable to represent delay
     */
    public static final int CAMERA_RVC_FRAGMENT_DELAY_EXPIRED = NORMALRVC_HMI_HEADER_ID_START + 224;
    /**
     * Variable to represent trailer button status.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_TRAILER_CAM_BTN_STATUS = NORMALRVC_HMI_HEADER_ID_START + 225;

    /**
     * Variable to represent trailer svc connection status
     */
    public static final int CAMERA_RVC_FRAGMENT_TRAILER_CONNECTION_STATUS_CHANGED = NORMALRVC_HMI_HEADER_ID_START + 226;
    /**
     * Variable to represent camera morecams added.
     */
    public static final int CAMERA_RVC_FRAGMENT_INSIDE_ADD_MORE_CAM_VIEW_IN_CANVAS
            = NORMALRVC_HMI_HEADER_ID_START + 227;
    /**
     * Variable to represent more-cams scroll update.
     */
    public static final int CAMERA_RVC_FRAGMENT_UPDATE_MORE_CAMS_AFTER_SCROLL
            = NORMALRVC_HMI_HEADER_ID_START + 228;

    /**
     * Variable to indicate camera hmi surface handler message not recognised.
     */
    public static final int NORMAL_RVC_SURFACE_HANDLER_HANDLE_MORE_CAMS_MESSAGE_NOT_RECOGNISED
            = NORMALRVC_HMI_HEADER_ID_START + 229;

    /**
     * Variable to represent trailer svc connection status
     */
    public static final int CAMERA_RVC_FRAGMENT_TRAILER_CONNECTION_STATUS_CHANGED_FROM_NCD
            = NORMALRVC_HMI_HEADER_ID_START + 230;
    /**
     * Variable to represent started camera
     */
    public static final int CAMERA_RVC_FRAGMENT_MSTARTED_CAMERA = NORMALRVC_HMI_HEADER_ID_START + 231;
    /**
     * Variable to represent camera type
     */
    public static final int CAMERA_RVC_FRAGMENT_MCAMERA_TYPE = NORMALRVC_HMI_HEADER_ID_START + 232;
    /**
     * Variable to represent optional camera status
     */
    public static final int CAMERA_RVC_FRAGMENT_OPTIONAL_CAMERA_STATUS = NORMALRVC_HMI_HEADER_ID_START + 233;
    /**
     * Variable to represent optional camera
     */
    public static final int CAMERA_RVC_FRAGMENT_OPTIONAL_CAMERA = NORMALRVC_HMI_HEADER_ID_START + 234;
    /*
     * Variable to indicate resetZoomCameraButtons method called.
     */
    public static final int CAMERA_RVC_FRAGMENT_RESET_ZOOM_CAM_SURFACE_BTNS
            = NORMALRVC_HMI_HEADER_ID_START + 235;
    /**
     * Variable to indicate more cams status change notified value in CameraRvcFragment.
     */
    public static final int CAMERA_RVC_FRAGMENT_NOTIFY_MORE_CAM_STS_CHANGE = NORMALRVC_HMI_HEADER_ID_START + 236;

    /**
     * Variable to check status of more-cams popup after stopping TrailerSVC camera
     */
    public static final int CAMERA_RVC_FRAGMENT_MAINTAIN_MORE_CAMS_POPUP_IN_SVC
            = NORMALRVC_HMI_HEADER_ID_START + 237;

    /**
     * Variable to represent reset more cams popup when trailer svc connection status
     */
    public static final int CAMERA_RVC_FRAGMENT_TRAILER_CONNECTION_STATUS_CHANGED_VIDEO_INPUT_STATUS
            = NORMALRVC_HMI_HEADER_ID_START + 238;

    /**
     * Variable to represent camera fragment focus changed eventeed
     */
    public static final int CAMERA_RVC_FRAGMENT_FOCUS_CHANGED
            = NORMALRVC_HMI_HEADER_ID_START + 239;

    /**
     * Variable to represent camera fragment focus changed eventeed
     */
    public static final int CAMERA_RVC_FRAGMENT_RESET_MORE_CAMS_VISIBILITY
            = NORMALRVC_HMI_HEADER_ID_START + 240;
    /**
     * Variable to represent isSvcFfcTrsc
     */
    public static final int CAMERA_RVC_FRAGMENT_IS_SVC_FFC_TRSC = NORMALRVC_HMI_HEADER_ID_START + 241;
    /**
     * Variable to represent notify video caution msg delay
     */
    public static final int CAMERA_RVC_FRAGMENT_NOTIFY_VIDEO_CAUTION_MSG_DELAY = NORMALRVC_HMI_HEADER_ID_START + 242;
    /**
     * Variable to represent draw unavailable camera screen.
     */
    public static final int CAMERA_RVC_FRAGMENT_DRAW_UNAVAILABLE = NORMALRVC_HMI_HEADER_ID_START + 243;

    /**
     * Variable to represent trailer svc connection status
     */
    public static final int CAMERA_RVC_FRAGMENT_LAST_TRAILER_CONNECTION_STATUS
            = NORMALRVC_HMI_HEADER_ID_START + 244;
    /**
     * variable to represent show lock out popup
     */
    public static final int CAMERA_RVC_FRAGMENT_DRAW_LOCK_OUT_POPUP = NORMALRVC_HMI_HEADER_ID_START + 245;
    /**
     * variable to represent show lock out popup
     */
    public static final int CAMERA_RVC_MODEL_IMPL_NOTIFY_LOCK_OUT_STATUS_CHANGED_STATUS
            = NORMALRVC_HMI_HEADER_ID_START + 246;
    /**
     * variable to represent show lock out popup status
     */
    public static final int CAMERA_RVC_FRAGMENT_LOCK_OUT_POPUP_STATUS_CHANGED = NORMALRVC_HMI_HEADER_ID_START + 247;
    /**
     * variable to represent show lock out popup method
     */
    public static final int CAMERA_RVC_FRAGMENT_SHOW_LOCK_OUT_POPUP = NORMALRVC_HMI_HEADER_ID_START + 248;
    /**
     * variable to represent close lock out popup method
     */
    public static final int CAMERA_RVC_FRAGMENT_CLOSE_LOCK_OUT_POPUP = NORMALRVC_HMI_HEADER_ID_START + 249;
    /**
     * variable to represent onservice connected
     */
    public static final int CAMERA_RVC_MODEL_ONSERVICE_CONNECTED = NORMALRVC_HMI_HEADER_ID_START + 250;
    /**
     * variable to represent remove listner
     */
    public static final int CAMERA_RVC_MODEL_REMOVE_TRG_LISTNER = NORMALRVC_HMI_HEADER_ID_START + 251;
    /**
     * variable to represent camera unavailable
     */
    public static final int CAMERA_RVC_FRAGMENT_LOCK_OUT_CAMERA_UNAVAILABLE = NORMALRVC_HMI_HEADER_ID_START + 252;
    /**
     * variable to represent lock popup available
     */
    public static final int CAMERA_RVC_FRAGMENT_MIS_SHOW_LOCKOUT_POPUP = NORMALRVC_HMI_HEADER_ID_START + 253;
    /**
     * variable to represent lock popup available
     */
    public static final int CAMERA_RVC_FRAGMENT_IS_LOCK_OUT_POPUP_VISIBLE = NORMALRVC_HMI_HEADER_ID_START + 254;
    /**
     * variable to represent get lock popup status
     */
    public static final int CAMERA_RVC_MODEL_IMPL_GET_TRG_LOCK_OUT_STATUS = NORMALRVC_HMI_HEADER_ID_START + 255;
    /**
     * variable to represent get lock popup status
     */
    public static final int CAMERA_RVC_FRGAMENT_GET_TRG_LOCKOUT_STATUS = NORMALRVC_HMI_HEADER_ID_START + 256;
    /**
     * Variable to indicate camera hmi surface handler message not recognised.
     */
    public static final int NORMAL_RVC_SURFACE_HANDLER_HANDLE_LOCK_OUT_POPUP_MESSAGE_NOT_RECOGNISED
            = NORMALRVC_HMI_HEADER_ID_START + 257;
    /**
     * Variable to indicate show lock out popup method handler
     */
    public static final int CAMERA_RVC_FRAGMENT_SHOW_LOCK_OUT_POPUP_HANDLER = NORMALRVC_HMI_HEADER_ID_START + 258;
    /**
     * Variable to indicate close button in trg popup
     */
    public static final int CAMERA_RVC_FRAGMENT_ON_CLICK_TRG_POPUP_CLOSE_BUTTON = NORMALRVC_HMI_HEADER_ID_START + 259;
    /**
     * Variable to indicate on focus change in trg popup
     */
    public static final int CAMERA_RVC_FRAGMENT_CLOSE_LOCK_OUT_POPUP_NOT_APPLICABLE
            = NORMALRVC_HMI_HEADER_ID_START + 260;
    /**
     * Variable to indicate on focus change in trg popup
     */
    public static final int CAMERA_RVC_FRAGMENT_FOCUS_CHANGED_NOT_VISIBLE = NORMALRVC_HMI_HEADER_ID_START + 261;
    /**
     * Variable to indicate lock out popup not visible
     */
    public static final int CAMERA_RVC_FRAGMENT_LOCK_OUT_POPUP_NOT_VISIBLE = NORMALRVC_HMI_HEADER_ID_START + 262;
    /**
     * Variable to indicate lock out popup component visibility
     */
    public static final int CAMERA_RVC_FRAGMENT_SHOW_LOCK_OUT_POPUP_COMPONENT = NORMALRVC_HMI_HEADER_ID_START + 263;
    /**
     * Variable to indicate lock out popup component visibility
     */
    public static final int CAMERA_RVC_FRAGMENT_HIDE_LOCK_OUT_POPUP_COMPONENT = NORMALRVC_HMI_HEADER_ID_START + 264;
    /**
     * Variable to represent bind status
     */
    public static final int CAMERA_RVC_FRAGMENT_BIND_STATUS = NORMALRVC_HMI_HEADER_ID_START + 265;
    /**
     * Variable to indicate surface is unlocked.
     */
    public static final int NORMAL_RVC_SURFACE_HANDLER_SURFACE_NOT_VALID_FINISH_ACTIVITY
            = NORMALRVC_HMI_HEADER_ID_START + 266;
    /**
     * Variable to represent optional camera values is null.
     */
    public static final int CAMERA_RVC_FRAGMENT_OPTIONAL_CAMERA_VALUES_NULL = NORMALRVC_HMI_HEADER_ID_START + 267;
    /**
     * Variable to represent more cam hanlder executed.
     */
    public static final int CAMERA_RVC_FRAGMENT_MORECAM_HANDLER = NORMALRVC_HMI_HEADER_ID_START + 268;
    /**
     * Variable to represent show more cam popup method.
     */
    public static final int CAMERA_RVC_FRAGMENT_SHOW_MORECAM = NORMALRVC_HMI_HEADER_ID_START + 269;
    /**
     * Variable to indicate trg popup is visible or not
     */
    public static final int CAMERA_RVC_FRAGMENT_TRG_POPUP_IS_VISIBLE_OR_TRG_NOT_CONNECTED
            = NORMALRVC_HMI_HEADER_ID_START + 270;
    /**
     * Variable to indicate camera launch mode
     */
    public static final int CAMERA_RVC_FRAGMENT_CAMERA_ACTIVATED_LAUNCH_MODE = NORMALRVC_HMI_HEADER_ID_START + 271;
    /**
     * Variable to indicate camera launch mode
     */
    public static final int CAMERA_RVC_FRAGMENT_MORE_CAM_LAUNCH_MODE = NORMALRVC_HMI_HEADER_ID_START + 272;
    /**
     * Variable to check optional camera status while opt cam is active
     */
    public static final int CAMERA_RVC_FRAGMENT_ON_RESUME_WHILE_TRAILER_SVC_CAM_IS_ACTIVE =
            NORMALRVC_HMI_HEADER_ID_START + 273;
    /**
     * Variable to check status of more-cams popup after on-resume
     */
    public static final int CAMERA_RVC_FRAGMENT_MAINTAIN_MORE_CAMS_POPUP_AFTER_ON_RESUME
            = NORMALRVC_HMI_HEADER_ID_START + 274;
    /**
     * Variable to indicate camera hmi application is not finished because main camera is still active.
     */
    public static final int CAMERA_RVC_HMI_APP_NOT_CLOSED_MAIN_CAM_ACTIVATED = NORMALRVC_HMI_HEADER_ID_START + 275;
    /**
     * Variable to indicate if mInsideOnStop is true.
     */
    public static final int CAMERA_RVC_FRAGMENT_INSIDE_MINSIDEONSTOP = NORMALRVC_HMI_HEADER_ID_START + 276;
    /**
     * Variable to indicate if camera is unavailable.
     */
    public static final int CAMERA_RVC_FRAGMENT_IS_CAM_UNAVAILABLE = NORMALRVC_HMI_HEADER_ID_START + 277;
    /**
     * Variable to indicate if added window mgr buttons.
     */
    public static final int CAMERA_RVC_FRAGMENT_ADD_WINDOW_MGR_BUTTONS = NORMALRVC_HMI_HEADER_ID_START + 278;
    /**
     * Variable to indicate camera hmi application is not finished because optional camera is still active.
     */
    public static final int CAMERA_RVC_HMI_APP_NOT_CLOSED_OPT_CAM_ACTIVATED = NORMALRVC_HMI_HEADER_ID_START + 279;
    /**
     * Variable to represent audio manager null status.
     */
    public static final int CAMERA_RVC_FRAGMENT_AUDIO_MANAGER_NULL = NORMALRVC_HMI_HEADER_ID_START + 280;
    /**
     * Variable to represent rejection tone.
     */
    public static final int CAMERA_RVC_FRAGMENT_PLAY_REJECTION_TONE = NORMALRVC_HMI_HEADER_ID_START + 281;
    /**
     * Variable to represent more cam popup item click not handled.
     */
    public static final int CAMERA_RVC_FRAGMENT_MORE_CAMS_POPUP_ITEM_CLICK_NOT_HANDLED
            = NORMALRVC_HMI_HEADER_ID_START + 282;
    /**
     * Variable to indicate trailer svc disabled.
     */
    public static final int CAMERA_RVC_FRAGMENT_ON_TOUCH_TRAILER_SVC_DISABLED = NORMALRVC_HMI_HEADER_ID_START + 283;
    /**
     * Variable to indicate aux camera activation status.
     */
    public static final int CAMERA_RVC_FRAGMENT_AUX_CAMERA_ACTIVATION_STATUS = NORMALRVC_HMI_HEADER_ID_START + 284;

    /**
     * Variable to indicate camera icon status changed for more cams icons
     */
    public static final int CAMERA_RVC_MODEL_IMPL_NOTIFY_CAMERA_ICON_STATUS_CHANGED_STATUS
            = NORMALRVC_HMI_HEADER_ID_START + 285;
    /**
     * Variable to indicate camera icon group
     */
    public static final int CAMERA_RVC_MODEL_IMPL_NOTIFY_CAMERA_ICON_STATUS_CHANGED_CAMERA_GROUP =
            NORMALRVC_HMI_HEADER_ID_START + 286;
    /**
     * Variable to indicate camera icon group
     */
    public static final int CAMERA_RVC_FRAGMENT_NOTIFY_ICON_STATUS_GROUP = NORMALRVC_HMI_HEADER_ID_START + 287;
    /**
     * Variable to indicate camera icon status changed for more cams icons
     */
    public static final int CAMERA_RVC_FRAGMENT_NOTIFY_ICON_STATUS = NORMALRVC_HMI_HEADER_ID_START + 288;
    /**
     * variable to indicate camera ico status for all camera icons
     */
    public static final int CAMERA_RVC_FRAGMENT_GET_CAMERA_ICON_STATUS = NORMALRVC_HMI_HEADER_ID_START + 289;
    /**
     * Variable to store system config change status.
     */
    public static final int CAMERA_RVC_FRAGMENT_UPDATE_HMI_AFTER_SYSTEM_CONFIG_CHANGE
            = NORMALRVC_HMI_HEADER_ID_START + 290;
    /**
     * Variable to store system config change status.
     */
    public static final int CAMERA_RVC_FRAGMENT_GET_LAST_STARTED_OPTIONAL_CAMERA
            = NORMALRVC_HMI_HEADER_ID_START + 291;
    /**
     * Variable to represent optional camera
     */
    public static final int CAMERA_RVC_FRAGMENT_INVALID_CAMERA_LAUNCH_MODE = NORMALRVC_HMI_HEADER_ID_START + 292;
    /**
     * Variable to represent optional camera
     */
    public static final int CAMERA_RVC_FRAGMENT_LAUNCH_MODE_CAMERA_VIEW = NORMALRVC_HMI_HEADER_ID_START + 293;
    /**
     * Variable to store current display view status
     */
    public static final int CAMERA_RVC_MODEL_IMP_GET_DISPLAY_VIEW_CHANGED
            = NORMALRVC_HMI_HEADER_ID_START + 294;
    /**
     * Variable to store current display view status.
     */
    public static final int CAMERA_RVC_MODEL_IMP_GET_DISPLAY_VIEW
            = NORMALRVC_HMI_HEADER_ID_START + 295;
    /**
     * Variable to represent display view from getDisplayView() api.
     */
    public static final int CAMERA_RVC_FRAGMENT_GET_DISPLAY_VIEW = NORMALRVC_HMI_HEADER_ID_START + 296;
    /**
     * Variable to represent not supported vehicle model.
     */
    public static final int CAMERA_RVC_SURFACE_HANDLER_IS_VEHICLE_MODEL_NOT_SUPPORTED
            = NORMALRVC_HMI_HEADER_ID_START + 297;
    /**
     * Variable to store current display view status.
     */
    public static final int CAMERA_RVC_MODEL_IMP_GET_DISPLAY_VIEW_EXCEPTION
            = NORMALRVC_HMI_HEADER_ID_START + 298;
    /**
     * Variable to store get display view change status.
     */
    public static final int CAMERA_RVC_FRAGMENT_DISPLAY_STATUS_CHANGED
            = NORMALRVC_HMI_HEADER_ID_START + 299;
    /**
     * Variable to store get display view change status.
     */
    public static final int CAMERA_RVC_FRAGMENT_DISPLAY_STATUS_CHANGED_DELAY_EXPIRED
            = NORMALRVC_HMI_HEADER_ID_START + 300;
    /**
     * Variable to store get display view change status.
     */
    public static final int CAMERA_RVC_FRAGMENT_GET_DISPLAY_VIEW_ON_NOTIFY
            = NORMALRVC_HMI_HEADER_ID_START + 301;
    /**
     * Variable to store delay expired on hatch change status.
     */
    public static final int NORMAL_RVC_SURFACE_HANDLER_DELAY_EXPIRED_ON_HATCH_CHANGE
            = NORMALRVC_HMI_HEADER_ID_START + 302;
    /**
     * Variable to store presenter value in on display view change.
     */
    public static final int CAMERA_RVC_MODEL_IMP_GET_DISPLAY_VIEW_PRESENTER_NULL
            = NORMALRVC_HMI_HEADER_ID_START + 303;
    /**
     * Variable to store camera type value in on display view change.
     */
    public static final int CAMERA_RVC_FRAGMENT_DRAW_MAIN_INSIDE
            = NORMALRVC_HMI_HEADER_ID_START + 304;
    /**
     * Variable to indicate caution message not completed for svc.
     */
    public static final int CAMERA_RVC_FRAGMENT_CAUION_MESSAGE_NOT_COMPLETED_FOR_SVC
            = NORMALRVC_HMI_HEADER_ID_START + 305;
    /**
     * Variable to indicate caution message not completed for svc.
     */
    public static final int CAMERA_RVC_FRAGMENT_CAUION_MESSAGE_NOT_COMPLETED_FOR_TRAILER
            = NORMALRVC_HMI_HEADER_ID_START + 306;
    /**
     * Variable to indicate show caution message after closing more cams popup for svc.
     */
    public static final int CAMERA_RVC_FRAGMENT_CAUION_MESSAGE_AFTER_CLOSING_MORECAM_POPUP_FOR_SVC
            = NORMALRVC_HMI_HEADER_ID_START + 307;
    /**
     * Variable to indicate show caution message after closing more cams popup for trailer svc.
     */
    public static final int CAMERA_RVC_FRAGMENT_CAUION_MESSAGE_AFTER_CLOSING_MORECAM_POPUP_FOR_TRAILER
            = NORMALRVC_HMI_HEADER_ID_START + 308;
    /**
     * Variable to indicate show caution message after activating another camera for svc
     */
    public static final int CAMERA_RVC_FRAGMENT_CAUION_MESSAGE_AFTER_ACTIVATING_ANOTHER_CAMERA_FOR_SVC
            = NORMALRVC_HMI_HEADER_ID_START + 309;
    /**
     * Variable to indicate show caution message after activating another camera for trailer svc
     */
    public static final int CAMERA_RVC_FRAGMENT_CAUION_MESSAGE_AFTER_ACTIVATING_ANOTHER_CAMERA_FOR_TRAILER
            = NORMALRVC_HMI_HEADER_ID_START + 310;
    /**
     * Variable to indicate more cam popup displayed or not
     */
    public static final int CAMERA_RVC_FRAGMENT_CAUION_MESSAGE_MORE_CAMS_POPUP_SHOWN
            = NORMALRVC_HMI_HEADER_ID_START + 311;
    /**
     * Variable to indicate delay expired for main camera
     */
    public static final int CAMERA_RVC_FRAGMENT_DELAY_EXPIRED_FOR_MAIN_CAMERA
            = NORMALRVC_HMI_HEADER_ID_START + 312;

    /**
     * Variable to indicate delay expired for optional camera
     */
    public static final int CAMERA_RVC_FRAGMENT_DELAY_EXPIRED_FOR_OPTIONAL_CAMERA
            = NORMALRVC_HMI_HEADER_ID_START + 313;
    /**
     * Variable to represent mHatchOpenStatus
     */
    public static final int CAMERA_RVC_FRAGMENT_MHATCH_OPEN_STATUS = NORMALRVC_HMI_HEADER_ID_START + 314;

    /**
     * Variable to indicate onStop.
     */
    public static final int CAMERA_RVC_FRAGMENT_INSIDE_ONSTOP_STOP_API_CALLED
            = NORMALRVC_HMI_HEADER_ID_START + 315;
    /**
     * Variable to indicate set stop camera in on pause status.
     */
    public static final int CAMERA_RVC_FRAGMENT_INSIDE_ONPAUSE_SET_STOP_CAMERA_STATUS
            = NORMALRVC_HMI_HEADER_ID_START + 316;
    /**
     * Variable to indicate onStop.
     */
    public static final int CAMERA_RVC_FRAGMENT_INSIDE_ONSTOP_REV_GEAR_ACTIVE
            = NORMALRVC_HMI_HEADER_ID_START + 317;
    /**
     * Variable to check optional camera status while opt cam is active
     */
    public static final int CAMERA_RVC_FRAGMENT_ON_RESUME_WHILE_OPT_CAM_IS_ACTIVE =
            NORMALRVC_HMI_HEADER_ID_START + 318;
    /**
     * Variable to store reverse gear status.
     */
    public static final int CAMERA_RVC_FRAGMENT_GET_REV_GEAR_ACTIVATION_STATUS
            = NORMALRVC_HMI_HEADER_ID_START + 319;
    /**
     * Variable to indicate delay expired for TRG Camera view
     */
    public static final int CAMERA_RVC_FRAGMENT_CLOSE_LOCK_OUT_POPUP_TRG_CAUTION_MESSAGE_STATUS
            = NORMALRVC_HMI_HEADER_ID_START + 320;
    /**
     * Variable to indicate touch action in main activity.
     */
    public static final int CAMERA_MAIN_ACTIVITY_ON_TOUCH_GET_ACTION
            = NORMALRVC_HMI_HEADER_ID_START + 321;
    /**
     * variable to indicate inside stopOptionalCamera
     */
    public static final int CAMERA_RVC_FRAGMENT_INSIDE_STOP_OPTIONAL_CAMERA = NORMALRVC_HMI_HEADER_ID_START + 322;
    /**
     * variable to indicate isMainCameraStopInhbit status
     */
    public static final int CAMERA_RVC_FRAGMENT_IS_MAIN_CAMERA_STOP_INHIBITED = NORMALRVC_HMI_HEADER_ID_START + 323;
    /**
     * variable to indicate cameraStatus in finishCameraActivity
     */
    public static final int CAMERA_RVC_FRAGMENT_CAMERA_STATUS_IN_FINISH_CAMERA = NORMALRVC_HMI_HEADER_ID_START + 324;
    /**
     * variable to indicate Aux camera activation status
     */

    public static final int CAMERA_RVC_FRAGMENT_AUX_CAMERA_ACTIVATION_STATUS_IN_FINISH_CAMERA
            = NORMALRVC_HMI_HEADER_ID_START + 325;
    /**
     * Variable to store mIsRolechanged status.
     */
    public static final int CAMERA_RVC_FRAGMENT_IS_ROLE_CHANGED
            = NORMALRVC_HMI_HEADER_ID_START + 326;

    /**
     * Vaiable to indicate is all camera closed
      */
    public static final int CAMERA_RVC_MODEL_IMP_IS_ALL_CAMERA_CLOSED
            = NORMALRVC_HMI_HEADER_ID_START + 327;
    /**
     * Variable to indicate is all camera closed exception
     */
    public static final int CAMERA_RVC_MODEL_IMP_IS_ALL_CAMERA_CLOSED_EXCEPTION
            = NORMALRVC_HMI_HEADER_ID_START + 328;
    /**
     * Variable to indicate is all camera closed
     */
    public static final int CAMERA_RVC_FRAGMENT_IS_ALL_CAMERA_CLOSED
            = NORMALRVC_HMI_HEADER_ID_START + 329;
    /**
     * variable to indicate reverse gear status
     */
    public static final int CAMERA_RVC_SURFACE_HANDLER_REVERSE_GEAR_STATUS = NORMALRVC_HMI_HEADER_ID_START + 330;
    /**
     * variable to indicate lever position
     */
    public static final int CAMERA_RVC_FRAGMENT_LEVER_POSITION = NORMALRVC_HMI_HEADER_ID_START + 331;
    /**
     * Variable to indicate hatch status change is notified.
     */
    public static final int CAMERA_RVC_MODEL_IMPL_ON_LEVER_POSITION_STATUS_CHANGED
            = NORMALRVC_HMI_HEADER_ID_START + 332;
    /**
     * variable to indicate drawCloseOnSvcBlueScreen method
     */
    public static final int CAMERA_RVC_SURFACE_HANDLER_CLOSE_BUTTON_IN_BLUE_SCREEN
            = NORMALRVC_HMI_HEADER_ID_START + 333;
    /**
     * variable to indicate touch listener not added.
     */
    public static final int CAMERA_RVC_FRAGMENT_TOUCH_LISTENER_NOT_ADDED = NORMALRVC_HMI_HEADER_ID_START + 334;
    /**
     * Variable to represent display close button should remove or not
     */
    public static final int CAMERA_RVC_OPT_SURFACE_HANDLER_DISP_CLOSE_BTN_TOUCH_BTN_STATUS
            = NORMALRVC_HMI_HEADER_ID_START + 335;
    /**
     * Variable to represent display optional canvas drawn in camera unavailable
     */
    public static final int CAMERA_RVC_OPT_SURFACE_HANDLER_CAMERA_UNAVAILABLE_OPTIONAL_CANVAS_DRAWN
            = NORMALRVC_HMI_HEADER_ID_START + 336;
    /**
     * Variable to represent add Window Manger Buttons
     */
    public static final int CAMERA_RVC_OPT_SURFACE_HANDLER_TO_ADD_WINDOWMGR_BTNS
            = NORMALRVC_HMI_HEADER_ID_START + 337;
    /**
     * Variable to represent camera stop chattering activated status
     */
    public static final int NORMAL_RVC_SURFACE_HANDLER_CAMERA_STOP_CHATTERING_ACTIVATED
            = NORMALRVC_HMI_HEADER_ID_START + 338;
    /**
     * Variable to represent reverse status in delay mode
     */
    public static final int CAMERA_RVC_FRAGMENT_REVERSE_STATUS_IN_DELAY_MODE
            = NORMALRVC_HMI_HEADER_ID_START + 339;
    /**
     * Variable to represent caution message not expired status in Camera activated event
     */
    public static final int CRF_CAUTION_MESSAGE_NOT_EXPIRED_IN_CAMERA_ACTIVATED
            = NORMALRVC_HMI_HEADER_ID_START + 340;
    /**
     * Variable to represent caution message not expired status in Camera stop chattering event
     */
    public static final int CRF_CAUTION_MESSAGE_NOT_EXPIRED_IN_STOP_CHATTERING
            = NORMALRVC_HMI_HEADER_ID_START + 341;
    /**
     * Variable to get vehicle model year
     */
    public static final int CAMERA_RVC_MODEL_IMP_VEHICLE_MODEL_YEAR
            = NORMALRVC_HMI_HEADER_ID_START + 342;

    /**
     * Variable to get vehicle model year exception
     */
    public static final int CAMERA_RVC_MODEL_IMP_VEHICLE_MODEL_YEAR_EXCEPTION
            = NORMALRVC_HMI_HEADER_ID_START + 343;

    /**
     * Variable to indicate vehicle model supported status
     */
    public static final int CAMERA_RVC_MODEL_IMP_IS_VEHICLE_MODEL_SUPPORTED = NORMALRVC_HMI_HEADER_ID_START + 344;

    /**
     * Variable to indicate on_create entry
     */
    public static final int CAMERA_RVC_FRAGMENT_ON_CREATE_ENTRY = NORMALRVC_HMI_HEADER_ID_START + 345;

    /**
     * Variable to indicate on_create exit
     */
    public static final int CAMERA_RVC_FRAGMENT_ON_CREATE_EXIT = NORMALRVC_HMI_HEADER_ID_START + 346;

    /**
     * Variable to indicate on_resume handled case
     */
    public static final int CAMERA_RVC_FRAGMENT_INSIDE_ON_RESUME_NEED_TO_STOP_FALSE
            = NORMALRVC_HMI_HEADER_ID_START + 347;

    /**
     * Variable to indicate on_pause handled case
     */
    public static final int CAMERA_RVC_FRAGMENT_INSIDE_ON_PAUSE_NEED_TO_START_FALSE
            = NORMALRVC_HMI_HEADER_ID_START + 348;

    /**
     * Variable to indicate start not handled case on button close
     */
    public static final int CAMERA_RVC_FRAGMENT_INSIDE_BUTTON_CLOSE_START_NOT_CALLED
            = NORMALRVC_HMI_HEADER_ID_START + 349;

    /**
     * Variable to represent presenter is de-initialized
     */
    public static final int CAMERA_RVC_PRESENTER_IMPL_DE_INITIALIZE
            = NORMALRVC_HMI_HEADER_ID_START + 350;

    /**
     * Variable to represent blue screen draw true state
     */
    public static final int CAMERA_RVC_FRAGMENT_BLUE_SCREEN_DRAW_TRUE
            = NORMALRVC_HMI_HEADER_ID_START + 351;

    /**
     * Variable to represent blue screen draw false state
     */
    public static final int CAMERA_RVC_FRAGMENT_BLUE_SCREEN_DRAW_FALSE
            = NORMALRVC_HMI_HEADER_ID_START + 352;

    /**
     * Variable to represent caution message expired
     */
    public static final int CAMERA_RVC_FRAGMENT_CAUTION_MESSAGE_EXPIRED
            = NORMALRVC_HMI_HEADER_ID_START + 353;

    /**
     * Variable to indicate vehicle model supported status false
     */

    public static final int CAMERA_RVC_MODEL_IMP_IS_VEHICLE_MODEL_SUPPORTED_FALSE
            = NORMALRVC_HMI_HEADER_ID_START + 354;

    /**
     * Variable to indicate opt camera status to check the aux camera activation via notification.
     */

    public static final int CRF_NOTIFY_OPT_CAM_ACTIVATE_MANUALLY_AUX_ACTIVATION_STATUS
            = NORMALRVC_HMI_HEADER_ID_START + 355;

    /**
     * Variable to indicate video caution msg delay to check the aux camera activation via notification.
     */

    public static final int CRF_NOTIFY_OPT_CAM_ACTIVATE_MANUALLY_CAUTION_MSG_DELAY_EXPIRED
            = NORMALRVC_HMI_HEADER_ID_START + 356;

    /**
     * Variable to indicate activity onDestroy is triggered.
     */
    public static final int CMA_ACTIVITY_ON_DESTROY = NORMALRVC_HMI_HEADER_ID_START + 357;

    /**
     * Variable to indicate rvc fragment removal status.
     */
    public static final int CAMERA_FRAGMENT_RVC_FRAG_REMOVED_SUCCESSFULLY = NORMALRVC_HMI_HEADER_ID_START + 358;

    /**
     * Variable to indicate rvc fragment removal status.
     */
    public static final int CAMERA_FRAGMENT_RVC_FRAG_REMOVED_UNSUCCESSFULLY = NORMALRVC_HMI_HEADER_ID_START + 359;

    /**
     * Variable to represent THA status
     */
    public static final int CAMERA_RVC_FRAGMENT_THA_STATUS
            = NORMALRVC_HMI_HEADER_ID_START + 360;

    /**
     * Variable to represent THA status
     */
    public static final int CAMERA_RVC_MODEL_IMPL_THA_STATUS
            = NORMALRVC_HMI_HEADER_ID_START + 361;

    /**
     * Variable to represent THA status
     */
    public static final int CAMERA_RVC_FRAGMENT_NOTIFY_THA_STATUS
            = NORMALRVC_HMI_HEADER_ID_START + 362;
    /**
     * Variable to indicate rvc fragment removal status.
     */
    public static final int CAMERA_RVC_FRAGMENT_LOCK_OUT_POPUP_NOT_DRAWN
            = NORMALRVC_HMI_HEADER_ID_START + 363;
    /**
     * Variable to indicate optional camera null.
     */
    public static final int CAMERA_RVC_FRAGMENT_MAP_LAUNCH_MODE_OPTIONAL_CAMERA_NULL
            = NORMALRVC_HMI_HEADER_ID_START + 364;
    /**
     * Variable to represent touched x, y coordinate and action.
     */
    public static final int CAMERA_RVC_FRAGMENT_ON_TOUCH_GET_X_Y_ACTION = NORMALRVC_HMI_HEADER_ID_START + 365;
    /**
     * Variable to represent touched x, y coordinate and istouched.
     */
    public static final int CAMERA_RVC_FRAGMENT_ON_TOUCH_GET_X_Y_ISTOUCHED = NORMALRVC_HMI_HEADER_ID_START + 366;
    /**
     * Variable to indicate parameters of activate touch coordinates.
     */
    public static final int CAMERA_RVC_FRAGMENT_ACTIVATE_TOUCH_COORDINATES_PARAMS
            = NORMALRVC_HMI_HEADER_ID_START + 367;
    /**
     * Variable to represent GearEngaged status
     */
    public static final int CAMERA_RVC_FRAGMENT_GEAR_ENGAGED_STATUS
            = NORMALRVC_HMI_HEADER_ID_START + 368;
    /**
     * Variable to represent GearEngaged status
     */
    public static final int CAMERA_RVC_MODEL_IMPL_GEAR_ENGAGED_STATUS
            = NORMALRVC_HMI_HEADER_ID_START + 369;
    /**
     * Variable to represent GearEngaged status
     */
    public static final int CAMERA_RVC_FRAGMENT_NOTIFY_GEAR_ENGAGED_STATUS
            = NORMALRVC_HMI_HEADER_ID_START + 370;
    /**
     * Variable to indicate is trailer hitch assist function available
     */
    public static final int CAMERA_RVC_MODEL_IMP_IS_TRAILER_HITCH_ASSIST_FUNCTION_AVAILABLE
            = NORMALRVC_HMI_HEADER_ID_START + 371;
    /**
     * Variable to indicate is trailer hitch assist function available
     */
    public static final int CAMERA_RVC_FRAGMENT_IS_TRAILER_HITCH_ASSIST_FUNCTION_AVAILABLE
            = NORMALRVC_HMI_HEADER_ID_START + 372;
    /**
     * Variable to indicate latest more cams category.
     */
    public static final int CAMERA_RVC_FRAGMENT_LATEST_MORE_CAMS_CATEGORY
            = NORMALRVC_HMI_HEADER_ID_START + 373;
    /**
     * Variable to indicate more cam button list
     */
    public static final int CAMERA_RVC_FRAGMENT_MORE_CAM_BUTTON_LIST
            = NORMALRVC_HMI_HEADER_ID_START + 374;
    /**
     * Variable to indicate more cam button property
     */
    public static final int CAMERA_RVC_FRAGMENT_MORE_CAM_BUTTON_PROPERTY
            = NORMALRVC_HMI_HEADER_ID_START + 375;
    /**
     * Variable to indicate trailer svc programmed
     */
    public static final int CAMERA_RVC_FRAGMENT_NOTIFY_TRAILER_VIEW_CHANGE_SVC_PROGRAMMED
            = NORMALRVC_HMI_HEADER_ID_START + 376;
    /**
     * Variable to indicate trailer svc connection status not send
     */
    public static final int CAMERA_RVC_FRAGMENT_TRAILER_CONNECTION_STATUS_NOT_SEND
            = NORMALRVC_HMI_HEADER_ID_START + 377;
    /**
     * Variable to indicate get camera stop chattering activated status.
     */
    public static final int CAMERA_RVC_OPT_SURFACE_HANDLER_GET_CAMERA_STOP_CHATTERING_ACTIVATED
            = NORMALRVC_HMI_HEADER_ID_START + 378;
    /**
     * Variable to indicate get camera activation mode.
     */
    public static final int CAMERA_RVC_OPT_SURFACE_HANDLER_GET_ACTIVATION_MODE
            = NORMALRVC_HMI_HEADER_ID_START + 379;
    /**
     * Variable to indicate get camera type.
     */
    public static final int CAMERA_RVC_OPT_SURFACE_HANDLER_GET_CAMERA_TYPE
            = NORMALRVC_HMI_HEADER_ID_START + 380;
    /**
     * Variable to indicate pressed button id.
     */
    public static final int CAMERA_RVC_FRAGMENT_BUTTON_PRESSED_BUTTON_ID
            = NORMALRVC_HMI_HEADER_ID_START + 381;
    /**
     * Variable to indicate previous chattering status.
     */
    public static final int CAMERA_RVC_FRAGMENT_BUTTON_PRESSED_PREV_CHATTERING_STATUS
            = NORMALRVC_HMI_HEADER_ID_START + 382;
    /**
     * Variable to indicate previous camera type.
     */
    public static final int CAMERA_RVC_FRAGMENT_BUTTON_PRESSED_PREV_CAM_TYP
            = NORMALRVC_HMI_HEADER_ID_START + 383;
    /**
     * Variable to indicate previous activation mode.
     */
    public static final int CAMERA_RVC_FRAGMENT_BUTTON_PRESSED_PREV_ACT_MODE
            = NORMALRVC_HMI_HEADER_ID_START + 384;
    /**
     * Variable to indicate camera blocked status handling.
     */
    public static final int CAMERA_RVC_FRAGMENT_HANDLE_CAM_BLOCKED_STATUS
            = NORMALRVC_HMI_HEADER_ID_START + 385;
    /**
     * Variable to indicate camera launch mode.
     */
    public static final int CAMERA_RVC_FRAGMENT_SET_CAMERA_LAUNCH_MODE
            = NORMALRVC_HMI_HEADER_ID_START + 386;
    /**
     * Variable to indicate camera launch mode.
     */
    public static final int CAMERA_RVC_FRAGMENT_GET_CAMERA_LAUNCH_MODE
            = NORMALRVC_HMI_HEADER_ID_START + 387;
}