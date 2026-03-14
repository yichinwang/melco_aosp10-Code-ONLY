/**
 * @file        NormalRvcAppServiceLoggerConstants.java
 * @brief       Constant class for define LogDog id's.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Suhail KK
 */

package com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants;

import android.util.Log;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.TAG;

/**
 * @brief Constant class for define LogDog id's.
 */
public class NormalRvcAppServiceInterfaceLoggerConstants {

    /**
     * @Brief : Constructor for NormalRvcAppServiceInterfaceLoggerConstants
     */
    private NormalRvcAppServiceInterfaceLoggerConstants() {
        TraceLog.log(Log.INFO, TAG, "NormalRvcAppServiceInterfaceLoggerConstants");
    }

    /**
     * Header id start from 10001.id 0-1000 reserved for common control.
     */
    public static final int HEADER_ID_START = 1000;

    /**
     * Normal RVC app service - Register async connection.
     */
    public static final int NORMAL_RVC_APP_SERVICE_MANAGER_REGISTER_ASYNC_CONNECTION = HEADER_ID_START + 1;
    /**
     * Normal RVC app service - binding service.
     */
    public static final int NORMAL_RVC_APP_SERVICE_BIND_SERVICE = HEADER_ID_START + 2;
    /**
     * Normal RVC app service- Bind deamon service exception.
     */
    public static final int NORMAL_RVC_APP_SERVICE_EXCEPTION = HEADER_ID_START + 3;
    /**
     * Normal RVC app service- Remote exception.
     */
    public static final int NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION = HEADER_ID_START + 4;
    /**
     * Variable to indicate Camera Daemon service interface is null.
     */
    public static final int NORMAL_RVC_APP_SERVICE_CAMERA_DAEMON_INTERFACE_NULL = HEADER_ID_START + 5;
    /**
     * Variable to indicate Illegal state exception.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ILLEGAL_STATE_EXCEPTION = HEADER_ID_START + 6;
    /**
     * Variable to indicate Null pointer exception.
     */
    public static final int NORMAL_RVC_APP_SERVICE_NULL_POINTER_EXCEPTION = HEADER_ID_START + 7;
    /**
     * Variable to indicate handle message is not recognised.
     */
    public static final int NORMAL_RVC_APP_SERVICE_HANDLE_MESSAGE_NOT_RECOGNISED = HEADER_ID_START + 8;
    /**
     * Variable to store broadcast count.
     */
    public static final int NORMAL_RVC_APP_SERVICE_BROADCAST_COUNT = HEADER_ID_START + 9;
    /**
     * Variable to indicate service is ready.
     */
    public static final int NORMAL_RVC_APP_SERVICE_HANDLE_MESSAGE_SERVICE_READY = HEADER_ID_START + 10;
    /**
     * Variable to store camera status on getCameraStatus.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GETCAMERASTATUS = HEADER_ID_START + 11;
    /**
     * Variable to indicate binder received.
     */
    public static final int NORMAL_RVC_APP_SERVICE_BINDER_RECEIVED = HEADER_ID_START + 12;
    /**
     * Variable to indicate can't get binder object.
     */
    public static final int NORMAL_RVC_APP_SERVICE_NO_BINDER_OBJECT = HEADER_ID_START + 13;
    /**
     * Variable to indicate getService method is null.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GETSERVICE_NULL = HEADER_ID_START + 14;
    /**
     * Variable to indicate binder is accepted.
     */
    public static final int NORMAL_RVC_APP_SERVICE_BINDER_ACCEPTED = HEADER_ID_START + 15;
    /**
     * Variable to indicate mRvcAppServiceBaseAidl is Null.
     */
    public static final int NORMAL_RVC_APP_SERVICE_INTERFACE_MRVCAPPSERVICEBASEAIDL_NULL =
            HEADER_ID_START + 16;
    /**
     * Variable to indicate Remote exception.
     */
    public static final int NORMAL_RVC_APP_SERVICE_INTERFACE_REMOTE_EXCEPTION = HEADER_ID_START + 17;
    /**
     * Variable to notify camera status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_HANDLE_MESSAGE_CAMERA_STATUS =
            HEADER_ID_START + 18;
    /**
     * Variable to indicate Vehicle service binding successful.
     */
    public static final int VEHICLE_SERVICE_BIND_SUCCESS = HEADER_ID_START + 19;
    /**
     * Variable to indicate Vehicle service binding failed.
     */
    public static final int VEHICLE_SERVICE_BIND_FAIL = HEADER_ID_START + 20;
    /**
     * Variable to indicate Vehicle service disconnected.
     */
    public static final int VEHICLE_SERVICE_DISCONNECTED = HEADER_ID_START + 21;
    /**
     * Variable to indicate Vehicle service connected.
     */
    public static final int VEHICLE_SERVICE_CONNECTED = HEADER_ID_START + 22;
    /**
     * Variable to indicate vehicle binder received.
     */
    public static final int VEHICLE_SERVICE_BINDER_RECEIVED = HEADER_ID_START + 23;
    /**
     * Variable to indicate Vehicle service interface is null.
     */
    public static final int VEHICLE_SERVICE_INTERFACE_NULL = HEADER_ID_START + 24;
    /**
     * Variable to indicate normal rvc binder object is null.
     */
    public static final int NORMAL_RVC_APP_SERVICE_BINDER_NULL = HEADER_ID_START + 25;
    /**
     * Variable to indicate status not handled.
     */
    public static final int NORMAL_RVC_APP_SERVICE_STATUS_NOT_HANDLED = HEADER_ID_START + 26;
    /**
     * Variable to indicate personal account service connection exception.
     */
    public static final int NORMAL_RVC_SRV_PA_MGR_SRV_CONN_EXCEPTN = HEADER_ID_START + 27;
    /**
     * Variable to indicate personal account service disconnection exception.
     */
    public static final int NORMAL_RVC_SRV_PA_MGR_SRV_DISCONN_EXCEPTN = HEADER_ID_START + 28;
    /**
     * Variable to indicate personal account service bind success.
     */
    public static final int NORMAL_RVC_SRV_PA_MGR_BIND_SUCCESS = HEADER_ID_START + 29;
    /**
     * Variable to indicate personal account service bind failed.
     */
    public static final int NORMAL_RVC_SRV_PA_MGR_BIND_FAIL = HEADER_ID_START + 30;
    /**
     * Variable to indicate set delay status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_SET_DELAY_STATUS = HEADER_ID_START + 31;
    /**
     * Variable to indicate set guideline status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_SET_GUIDELINE_STATUS = HEADER_ID_START + 32;
    /**
     * Variable to indicate camera status received from deamon.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_CAMERA_STATUS_SET = HEADER_ID_START + 33;
    /**
     * Variable to indicate camera status notified to hmi.
     */
    public static final int NORMAL_RVC_APP_SERVICE_MAP_CAMERA_STATUS = HEADER_ID_START + 34;
    /**
     * Variable to indicate vehicle power service is initialized.
     */
    public static final int NORMAL_RVC_SRV_PWR_MGR_INIT = HEADER_ID_START + 35;
    /**
     * Variable to indicate vehicle power service subscribe success.
     */
    public static final int NORMAL_RVC_SRV_PWR_MGR_SUBSCRIBE_SUCCESS = HEADER_ID_START + 36;
    /**
     * Variable to indicate vehicle power service stop complete.
     */
    public static final int NORMAL_RVC_SRV_PWR_MGR_STP_PROCESS_CMPLTE = HEADER_ID_START + 37;
    /**
     * Variable to indicate vehicle power service start complete.
     */
    public static final int NORMAL_RVC_SRV_PWR_MGR_NOTIFY_START_CMPLTE = HEADER_ID_START + 38;
    /**
     * Variable to indicate context is null.
     */
    public static final int NORMAL_RVC_APP_SERVICE_MGR_SEND_BROADCAST_CONTEXT_NULL = HEADER_ID_START + 39;
    /**
     * Variable to indicate ipc set status kind.
     */
    public static final int NORMAL_RVC_SRV_IPC_SET_STAUS_KIND = HEADER_ID_START + 40;
    /**
     * Variable to indicate ipc set status value.
     */
    public static final int NORMAL_RVC_SRV_IPC_SET_STATUS = HEADER_ID_START + 41;
    /**
     * Variable to indicate notify guideline status
     */
    public static final int NORMAL_RVC_APP_SERVICE_NOTIFY_GUIDELINE_STATUS = HEADER_ID_START + 42;
    /**
     * Variable to indicate Runtime exception.
     */
    public static final int NORMAL_RVC_APP_SERVICE_RUNTIME_EXCEPTION = HEADER_ID_START + 43;
    /**
     * Variable to indicate hatch status change.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_HATCH_STATUS_CHANGED = HEADER_ID_START + 44;
    /**
     * Variable to indicate zoom status change.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_ZOOM_STATUS_CHANGED = HEADER_ID_START + 45;
    /**
     * Normal RVC app service - Register async connection for hatch.
     */
    public static final int NORMAL_RVC_APP_SERVICE_MANAGER_REGISTER_ASYNC_CONNECTION_HATCH = HEADER_ID_START + 46;
    /**
     * Normal RVC app service - Register async connection for zoom.
     */
    public static final int NORMAL_RVC_APP_SERVICE_MANAGER_REGISTER_ASYNC_CONNECTION_ZOOM = HEADER_ID_START + 47;
    /**
     * Variable to indicate zoom button status change.
     */
    public static final int CAMERA_ZOOM_MANAGER_GET_ZOOM_STATUS_ZOOM_BUTTON_STATUS = HEADER_ID_START + 48;
    /**
     * Variable to indicate vehicle config mgr not null.
     */
    public static final int NORMAL_RVC_SERVICE_VEHICLE_CONFIG_MNGR_NOT_NULL = HEADER_ID_START + 49;
    /**
     * Variable to indicate vehicle config binding success.
     */
    public static final int NORMAL_RVC_CONNECT_TO_VEHICLE_CONFIG_BINDING_SUCCESS = HEADER_ID_START + 50;
    /**
     * Variable to indicate vehicle config mgr illegal exception.
     */
    public static final int NORMAL_RVC_SERVICE_VEHICLE_CONFIG_MNGR_ILLEGAL_EXCEPTION = HEADER_ID_START + 51;
    /**
     * Variable to indicate vehicle congig mgr null.
     */
    public static final int NORMAL_RVC_SERVICE_VEHICLE_CONFIG_MNGR_NULL = HEADER_ID_START + 52;
    /**
     * Variable to indicate vehicle model vcs string value before.
     */
    public static final int NORMAL_RVC_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_VCS_STRING_VALUE_BEFORE = HEADER_ID_START + 53;
    /**
     * Variable to indicate vehicle model vcs string value after.
     */
    public static final int NORMAL_RVC_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_VCS_STRING_VALUE_AFTER = HEADER_ID_START + 54;
    /**
     * Variable to indicate vehicle model.
     */
    public static final int NORMAL_RVC_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL = HEADER_ID_START + 55;
    /**
     * Variable to indicate set zoom button press.
     */
    public static final int CAMERA_ZOOM_MANAGER_SET_ZOOM_PRESS_STATE = HEADER_ID_START + 56;
    /**
     * Variable to indicate zoom manager is null.
     */
    public static final int CAMERA_ZOOM_MANAGER_GET_ZOOM_MGR_NULL = HEADER_ID_START + 57;
    /**
     * Variable to indicate inormalrvc is null.
     */
    public static final int CAMERA_ZOOM_MANAGER_INORMAL_RVC_SRV_NULL = HEADER_ID_START + 58;
    /**
     * Variable to indicate touch button status change.
     */
    public static final int CAMERA_TOUCH_MANAGER_ON_TOUCH_EVENT_BUTTON_STATE = HEADER_ID_START + 59;
    /**
     * Normal RVC app service- Launch Mode Camera View.
     */
    public static final int NORMAL_RVC_APP_SERVICE_LAUNCH_MODE_CAMERA_VIEW = HEADER_ID_START + 60;
    /**
     * Variable to indicate extra value received.
     */
    public static final int NORMAL_SRV_FW_SRV_CRASH_RCVD_INTENT_EXTRA = HEADER_ID_START + 61;
    /**
     * Variable to indicate bundle is null.
     */
    public static final int NORMAL_SRV_FW_SRV_CRASH_RCVD_BUNDLE_NULL = HEADER_ID_START + 62;
    /**
     * Variable to indicate intent is null.
     */
    public static final int NORMAL_SRV_FW_SRV_CRASH_RCVD_INTENT_NULL = HEADER_ID_START + 63;
    /**
     * Variable to indicate ipc service bind success.
     */
    public static final int NORMAL_RVC_SRV_IPC_MGR_BIND_SUCCESS = HEADER_ID_START + 64;
    /**
     * Variable to indicate ipc service bind failed.
     */
    public static final int NORMAL_RVC_SRV_IPC_MGR_BIND_FAIL = HEADER_ID_START + 65;
    /**
     * Variable to indicate ipc service callback is null.
     */
    public static final int IPC_INTERFACE_MGR_MIPCSRVCALLBACK_NULL = HEADER_ID_START + 66;
    /**
     * Variable to indicate set svc delay status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_SET_SVC_DELAY_STATUS = HEADER_ID_START + 67;
    /**
     * Variable to indicate set svc guideline status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_SET_SVC_GUIDELINE_STATUS = HEADER_ID_START + 68;
    /**
     * Variable to indicate set svc virtual wall status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_SET_VITUAL_WALL_STATUS = HEADER_ID_START + 69;
    /**
     * Variable to indicate set ffc guideline status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_SET_FRONT_GUIDELINE_STATUS = HEADER_ID_START + 70;
    /**
     * Variable to indicate all settings values.
     */
    public static final int CAMERA_SETTINGS_MGR_GETSETTINGS = HEADER_ID_START + 71;
    /**
     * Variable to indicate vehicle model.
     */
    public static final int NORMAL_RVC_APP_SERVICE_NOTIFY_DATA_REQUEST_TYPE_VALUE = HEADER_ID_START + 72;
    /**
     * Variable to indicate ipc kind value.
     */
    public static final int NORMAL_RVC_APP_SERVICE_NOTIFY_DATA_KIND = HEADER_ID_START + 73;
    /**
     * Variable to indicate ipc notified backup delay value.
     */
    public static final int NORMAL_RVC_APP_SERVICE_NOTIFY_DATA_BACKUP_DELAY = HEADER_ID_START + 74;
    /**
     * Variable to indicate ipc notified backup guideline value.
     */
    public static final int NORMAL_RVC_APP_SERVICE_NOTIFY_DATA_BACKUP_GUIDELINE = HEADER_ID_START + 75;
    /**
     * Variable to indicate ipc notified virtual wall value.
     */
    public static final int NORMAL_RVC_APP_SERVICE_NOTIFY_DATA_VIRTUAL_WALL = HEADER_ID_START + 76;
    /**
     * Variable to ipc notified svc delay value.
     */
    public static final int NORMAL_RVC_APP_SERVICE_NOTIFY_DATA_SVC_DELAY = HEADER_ID_START + 77;
    /**
     * Variable to indicate ipc notified scv guideline value.
     */
    public static final int NORMAL_RVC_APP_SERVICE_NOTIFY_DATA_SVC_GUIDELINE = HEADER_ID_START + 78;
    /**
     * Variable to indicate kind not handled.
     */
    public static final int NORMAL_RVC_APP_SERVICE_KIND_NOT_HANDLED = HEADER_ID_START + 79;
    /**
     * Variable to indicate ipc notified ffc guideline value.
     */
    public static final int NORMAL_RVC_APP_SERVICE_NOTIFY_DATA_FFC_GUIDELINE = HEADER_ID_START + 80;
    /**
     * Variable to indicate ipc notified value.
     */
    public static final int NORMAL_RVC_APP_SERVICE_NOTIFY_DATA_VALUE = HEADER_ID_START + 81;
    /**
     * Variable to indicate get ffc guideline value.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_FFC_GUIDELINE_STATUS = HEADER_ID_START + 82;
    /**
     * Variable to indicate get ffc virtual wall value.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_VIRTUAL_WALL_STATUS = HEADER_ID_START + 83;
    /**
     * Variable to indicate get svc guideline value.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_SVC_GUIDELINE_STATUS = HEADER_ID_START + 84;
    /**
     * Variable to indicate get svc delay value.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_SVC_DELAY_STATUS = HEADER_ID_START + 85;
    /**
     * Variable to indicate get guideline value.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_GUIDELINE_STATUS = HEADER_ID_START + 86;
    /**
     * Variable to indicate get delay value.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_DELAY_STATUS = HEADER_ID_START + 87;
    /**
     * Variable to indicate touch info status change.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_ROLE_STATUS_CHANGED = HEADER_ID_START + 88;
    /**
     * Normal RVC app service - Register async connection for touch Control.
     */
    public static final int NORMAL_RVC_APP_SERVICE_MANAGER_REGISTER_ASYNC_CONNECTION_TOUCH_CONTROL = HEADER_ID_START + 89;
    /**
     * Variable to indicate touchControl status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_TOUCH_CONTROL_STATUS = HEADER_ID_START + 90;
    /**
     * Normal RVC app service - Register async connection for camera icon state.
     */
    public static final int NORMAL_RVC_APP_SERVICE_MANAGER_REGISTER_ASYNC_CONNECTION_ICON_STATE = HEADER_ID_START + 91;
    /**
     * Variable to indicate camera icon status change.
     */
    public static final int CAMERA_ICON_MANAGER_GET_ICON_STATUS_ICON_STATUS = HEADER_ID_START + 92;
    /**
     * Variable to indicate icon manager is null.
     */
    public static final int CAMERA_ICON_MANAGER_GET_ICON_MGR_NULL = HEADER_ID_START + 93;
    /**
     * Variable to indicate inormal rvc manager is null.
     */
    public static final int CAMERA_ICON_MANAGER_INORMAL_RVC_SRV_NULL = HEADER_ID_START + 94;
    /**
     * Variable to indicate vehicle control service binding success.
     */
    public static final int NORMAL_RVC_CONNECT_TO_VEHICLE_CONTROL_BINDING_SUCCESS = HEADER_ID_START + 95;
    /**
     * Variable to indicate camera type not handled for icon enable.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ICON_ENABLE_CAMERA_TYPE_NOT_HANDLED = HEADER_ID_START + 96;
    /**
     * Variable to indicate icon status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ICON_STATUS = HEADER_ID_START + 97;
    /**
     * Variable to indicate icon status in appdrawer.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ICON_APPDRAWER = HEADER_ID_START + 98;
    /**
     * Variable to indicate svc icon status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_SVC_ICON_STATUS = HEADER_ID_START + 99;
    /**
     * Variable to indicate svc icon status in appdrawer.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ICON_SVC_APPDRAWER = HEADER_ID_START + 100;
    /**
     * Variable to indicate ffc icon status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_FFC_ICON_STATUS = HEADER_ID_START + 101;
    /**
     * Variable to indicate ffc icon status in appdrawer.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ICON_FFC_APPDRAWER = HEADER_ID_START + 102;
    /**
     * Variable to indicate setting icon enable/disable status to vehicle controls.
     */
    public static final int NORMAL_RVC_APP_SERVICE_SET_VEHICLE_CAM_ICON_STATUS = HEADER_ID_START + 103;
    /**
     * Variable to indicate icon status on receiving onCameraIconStatusChanged notification.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_CAMERA_ICON_STATUS_CHANGED = HEADER_ID_START + 104;
    /**
     * Variable to indicate get camera icon state.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_CAMERA_ICON_STATE = HEADER_ID_START + 105;
    /**
     * Variable to indicate status bar camera icon state.
     */
    public static final int NORMAL_RVC_APP_SERVICE_STATUS_BAR_ICON_STATUS = HEADER_ID_START + 106;
    /**
     * Variable to indicate status bar instance is null.
     */
    public static final int NORMAL_RVC_APP_SERVICE_STATUS_BAR_OBJ_IS_NULL = HEADER_ID_START + 107;
    /**
     * Variable to indicate shortcut icon status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_SHORTCUT_ICON_STATUS = HEADER_ID_START + 108;
    /**
     * Variable to indicate shortcut icon name.
     */
    public static final int NORMAL_RVC_APP_SERVICE_SHORTCUT_ICON_NAME = HEADER_ID_START + 109;
    /**
     * Variable to indicate home support instance is null.
     */
    public static final int NORMAL_RVC_APP_SERVICE_HOME_SUPPORT_OBJ_IS_NULL = HEADER_ID_START + 110;
    /**
     * Variable to indicate park assist async connection.
     */
    public static final int NORMAL_RVC_APP_SERVICE_MANAGER_REGISTER_ASYNC_CONNECTION_PARK_ASSIST = HEADER_ID_START + 111;
    /**
     * Variable to indicate onParkInfo.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_PARK_INFO = HEADER_ID_START + 112;
    /**
     * Variable to indicate onStatusPam.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_STATUS_PAM = HEADER_ID_START + 113;
    /**
     * Variable to indicate onStatusPam.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_PARK_ASSIST_MANAGER_NULL = HEADER_ID_START + 114;
    /**
     * Variable to indicate onParkInfo before post.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_PARK_INFO_BEFORE_POST = HEADER_ID_START + 115;
    /**
     * Variable to indicate onStatusPam before post.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_STATUS_PAM_BEFORE_POST = HEADER_ID_START + 116;
    /**
     * Variable to indicate request type not handled.
     */
    public static final int NORMAL_RVC_APP_SERVICE_REQUEST_TYPE_NOT_HANDLED = HEADER_ID_START + 117;
    /**
     * Variable to indicate ipc request type value.
     */
    public static final int NORMAL_RVC_APP_SERVICE_NOTIFY_DATA_REQUEST_TYPE = HEADER_ID_START + 118;
    /**
     * Variable to indicate onSettingSet settings value.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_SETTING_SET_SETTING = HEADER_ID_START + 119;
    /**
     * Variable to indicate onSettingSet status value.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_SETTING_SET_STATUS = HEADER_ID_START + 120;
    /**
     * Variable to indicate ipc interface manager instance is null.
     */
    public static final int NORMAL_RVC_APP_SERVICE_IPCINTERFACEMGR_NULL = HEADER_ID_START + 121;
    /**
     * Variable to indicate set swing door status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_SET_SWING_DOOR_STATUS = HEADER_ID_START + 122;
    /**
     * Variable to indicate Camera Daemon service interface is null for swing door.
     */
    public static final int NORMAL_RVC_APP_SERVICE_CAMERA_SET_SWING_DOOR_STATUS_DAEMON_INTERFACE_NULL = HEADER_ID_START + 123;
    /**
     * Variable to indicate Camera Daemon service interface is null for get swing door.
     */
    public static final int NORMAL_RVC_APP_SERVICE_CAMERA_GET_SWING_DOOR_STATUS_DAEMON_INTERFACE_NULL = HEADER_ID_START + 124;
    /**
     * Variable to store broadcast count message details.
     */
    public static final int NORMAL_RVC_APP_SERVICE_BROADCAST_COUNT_MSG_WHAT = HEADER_ID_START + 125;
    /**
     * Variable to indicate get swing door value.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_SWING_DOOR_STATUS = HEADER_ID_START + 126;
    /**
     * Normal RVC app service- Swing door Remote exception.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_SWING_DOOR_REMOTE_EXCEPTION = HEADER_ID_START + 127;
    /**
     * Variable to indicate pNet Vehicle Model vcs string value.
     */
    public static final int NORMAL_RVC_VEHICLE_CONFIG_MANAGER_GET_PNET_VEHICLE_MODEL_VCS_STRING_VALUE = HEADER_ID_START + 128;

    /**
     * Variable to indicate pNet Vehicle Model.
     */
    public static final int NORMAL_RVC_VEHICLE_CONFIG_MANAGER_GET_PNET_VEHICLE_MODEL = HEADER_ID_START + 129;
    /**
     * Variable to store broadcast count for svc.
     */
    public static final int NORMAL_RVC_APP_SERVICE_BROADCAST_COUNT_SVC = HEADER_ID_START + 130;
    /**
     * Variable to indicate screen x coordinate.
     */
    public static final int CAMERA_TOUCH_MANAGER_ON_TOUCH_EVENT_SCREEN_COORD_X = HEADER_ID_START + 131;
    /**
     * Variable to indicate screen y coordinate.
     */
    public static final int CAMERA_TOUCH_MANAGER_ON_TOUCH_EVENT_SCREEN_COORD_Y = HEADER_ID_START + 132;
    /**
     * Variable to indicate point x coordinate.
     */
    public static final int CAMERA_TOUCH_MANAGER_ON_TOUCH_EVENT_POINT_X = HEADER_ID_START + 133;
    /**
     * Variable to indicate point y coordinate.
     */
    public static final int CAMERA_TOUCH_MANAGER_ON_TOUCH_EVENT_POINT_Y = HEADER_ID_START + 134;
    /**
     * Variable to indicate coordinates are passed to NCD.
     */
    public static final int CAMERA_TOUCH_MANAGER_PASSED_COORDS_TO_NCD = HEADER_ID_START + 135;
    /**
     * Variable to indicate camera already running.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_CAMERA_STATUS_SET_ALREADY_RUNNING = HEADER_ID_START + 136;
    /**
     * Variable to indicate onCameraStatusSet before post status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_CAMERA_STATUS_SET_BEFORE_POST_STATUS = HEADER_ID_START + 137;
    /**
     * Variable to indicate onCameraStatusSet before post camera.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_CAMERA_STATUS_SET_BEFORE_POST_CAMERA = HEADER_ID_START + 138;
    /**
     * Normal RVC app service - Register async connection for camera option.
     */
    public static final int NORMAL_RVC_APP_SERVICE_MANAGER_REGISTER_ASYNC_CONNECTION_CAMERA_OPTION = HEADER_ID_START + 139;
    /**
     * Variable to indicate optional camera start
     */
    public static final int NORMAL_RVC_APP_SERVICE_CAMERA_OPTIONS_MANAGER_START_CAMERA = HEADER_ID_START + 140;
    /**
     * Variable to indicate optional get camera option
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_CAMERA_OPTION = HEADER_ID_START + 141;
    /**
     * Variable to indicate INormalRvcService is null.
     */
    public static final int CAMERA_OPTIONS_MANAGER_INORMAL_RVC_SRV_NULL = HEADER_ID_START + 142;
    /**
     * Variable to indicate optional get camera option null.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_CAMERA_OPTION_NULL = HEADER_ID_START + 143;
    /**
     * Variable to indicate feature set service bind success.
     */
    public static final int FEATURE_SET_SERVICE_BIND_SUCCESS = HEADER_ID_START + 144;
    /**
     * Variable to indicate invalid camera launch mode.
     */
    public static final int NORMAL_RVC_APP_SERVICE_INVALID_CAMERA_LAUNCH_MODE = HEADER_ID_START + 145;
    /**
     * Variable to indicate feature set service bind failed.
     */
    public static final int FEATURE_SET_SERVICE_BIND_FAILED = HEADER_ID_START + 146;
    /**
     * Variable to indicate feature set service already connected.
     */
    public static final int FEATURE_SET_SERVICE_ALREADY_CONNECTED = HEADER_ID_START + 147;
    /**
     * Variable to indicate feature set service interface is null.
     */
    public static final int FEATURE_SET_SERVICE_INTERFACE_NULL = HEADER_ID_START + 148;
    /**
     * Variable to indicate aux camera availability.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_AUX_CAMERA_AVAILABILITY = HEADER_ID_START + 149;
    /**
     * Variable to indicate trailer view changed status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_TRAILER_VIEW_CHANGED = HEADER_ID_START + 150;
    /**
     * Variable to indicate trailer settings changed status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_TRAILER_SETTINGS_CHANGED = HEADER_ID_START + 151;
    /**
     * Variable to indicate trailer settings changed status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_TRAILER_SETTINGS_CHANGED_NULL = HEADER_ID_START + 152;
    /**
     * Variable to indicate trailer settings connection status changed status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_TRAILER_CONNECTION_STATUS = HEADER_ID_START + 153;
    /**
     * Variable to indicate trailer settings changed status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_SET_TRAILER_SETTINGS_CHANGED_NULL = HEADER_ID_START + 154;
    /**
     * Variable to indicate trailer settings changed status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_SET_TRAILER_SETTINGS_DATA = HEADER_ID_START + 155;
    /**
     * Variable to indicate camera option manager is null.
     */
    public static final int NORMAL_RVC_APP_SERVICE_NRML_RVC_GET_OPT_MGR_NULL = HEADER_ID_START + 156;
    /**
     * Variable to indicate ipc interface manager instance is null.
     */
    public static final int NORMAL_RVC_APP_SERVICE_NRML_RVC_GET_TRLR_MGR_NULL = HEADER_ID_START + 157;
    /**
     * Variable to indicate trailer surround view camera availability.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_TRAILER_SVC_AVAILABILITY = HEADER_ID_START + 158;
    /**
     * Variable to indicate trailer surround view camera availability.
     */
    public static final int NORMAL_RVC_APP_SERVICE_TRAILER_SETTINGS_UPDATE_STATUS = HEADER_ID_START + 159;
    /**
     * Variable to indicate vehicle configuration mismatch.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_VEHICLE_CONFIGURATION_STATUS = HEADER_ID_START + 160;
    /**
     * Variable to indicate optional camera icon status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_OPT_CAM_ICON_STATUS = HEADER_ID_START + 161;
    /**
     * Variable to indicate trailer surround view camera availability.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_SURROUND_CAM_AVAILABILITY = HEADER_ID_START + 162;
    /**
     * Variable to indicate trailer surround view camera availability.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_CHMSL_CAM_AVAILABILITY = HEADER_ID_START + 163;
    /**
     * Variable to indicate trailer svc connection status to VF.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_TRAILER_CONNECTION_STATUS_TO_VF = HEADER_ID_START + 164;
    /**
     * Variable to indicate trailer svc program status to VF.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_TRAILER_PROGRAM_STATUS_TO_VF = HEADER_ID_START + 165;
    /**
     * Variable to indicate trailer svc program data to VF.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_TRAILER_SETTINGS_DATA_TO_VF = HEADER_ID_START + 166;
    /**
     * Variable to indicate trailer svc program data to VF.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_TRAILER_SETTINGS_DATA_TO_NCD = HEADER_ID_START + 167;
    /**
     * Variable to indicate trailer svc connection status to VF.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_TRAILER_CONNECTION_STATUS_FROM_NCD = HEADER_ID_START + 168;
    /**
     * Variable to indicate request result from ipc.
     */
    public static final int NORMAL_RVC_APP_SERVICE_NOTIFY_DATA_REQUEST_RESULT = HEADER_ID_START + 169;
    /**
     * Variable to indicate notify ipc svc guideline status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_NOTIFY_DATA_SVC_GUIDELINE_STATUS = HEADER_ID_START + 170;
    /**
     * Variable to indicate previous boolean ipc svc guideline status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_NOTIFY_DATA_SVC_GUIDELINE_MSTATUS = HEADER_ID_START + 171;
    /**
     * Variable to indicate previous ipc svc guideline status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_NOTIFY_DATA_SVC_GUIDELINE_ISTATUS = HEADER_ID_START + 172;
    /**
     * Variable to indicate interface manger is null.
     */
    public static final int NORMAL_RVC_SRV_IPC_INTERFACE_MANAGER_LISTENER_IS_NULL = HEADER_ID_START + 173;
    /**
     * Variable to indicate front camera is started.
     */
    public static final int NORMAL_RVC_APP_SERVICE_FRONT_CAM_START_CALLED = HEADER_ID_START + 174;
    /**
     * Variable to indicate subscribed for front camera status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_MANAGER_SUBSCRIBE_CAMERA_STATUS = HEADER_ID_START + 175;
    /**
     * Variable to indicate unsubscribed for front camera status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_MANAGER_UNSUBSCRIBE_CAMERA_STATUS = HEADER_ID_START + 176;
    /**
     * Variable to indicate ffc manager is null.
     */
    public static final int NORMAL_RVC_APP_SERVICE_FFC_MGR_NULL = HEADER_ID_START + 177;
    /**
     * Variable to indicate ffc manager status notifications.
     */
    public static final int NORMAL_RVC_APP_SERVICE_NOTIFY_FFC_STATUS = HEADER_ID_START + 178;
    /**
     * Variable to indicate get surround view guideline call.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_SURROUND_GUIDELINE_STATUS = HEADER_ID_START + 179;
    /**
     * Variable to indicate get surround view guideline normal rvc service is null.
     */
    public static final int NORMAL_RVC_APP_SERVICE_MNORMAL_RVC_SERVICE_NULL = HEADER_ID_START + 180;
    /**
     * Variable to indicate set surround view guideline call.
     */
    public static final int NORMAL_RVC_APP_SERVICE_SET_SURROUND_GUIDELINE_STATUS = HEADER_ID_START + 181;
    /**
     * Variable to indicate get surround view delay call.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_SURROUND_DELAY_STATUS = HEADER_ID_START + 182;
    /**
     * Variable to indicate set surround view delay call.
     */
    public static final int NORMAL_RVC_APP_SERVICE_SET_SURROUND_DELAY_STATUS = HEADER_ID_START + 183;
    /**
     * Variable to indicate trg camera availability.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_TRG_AVAILABILITY = HEADER_ID_START + 184;

    /**
     * Variable to indicate icon status for TRG and Mirror Views.
     */
    public static final int NORMAL_RVC_APP_SERVICE_SET_CAMERA_ICON_STATUS_TRG = HEADER_ID_START + 185;

    /**
     * Variable to indicate icon status for TRG and Mirror Views.
     */
    public static final int NORMAL_RVC_APP_SERVICE_SET_CAMERA_ICON_STATUS_MIRROR_VIEWS = HEADER_ID_START + 186;

    /**
     * Variable to indicate icon status for TRG and Mirror Views.
     */
    public static final int NORMAL_RVC_APP_SERVICE_SET_CAMERA_ICON_STATUS_TRAILER_SVC = HEADER_ID_START + 187;

    /**
     * Variable to indicate trailer settings connection status changed status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_TRAILER_CONNECTION_STATUS = HEADER_ID_START + 188;
    /**
     * Variable to indicate ffc manager status notifications.
     */
    public static final int NORMAL_RVC_APP_SERVICE_TRAILER_SETTINGS_DATA = HEADER_ID_START + 189;
    /**
     * Variable to indicate camera settings manager init.
     */
    public static final int NORMAL_RVC_APP_SERVICE_CAM_SET_INIT = HEADER_ID_START + 190;
    /**
     * Variable to indicate surround camera availability.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_BACKUP_CAM_AVAILABILITY = HEADER_ID_START + 191;
    /**
     * Variable to indicate forward camera availability.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_FORWARD_CAM_AVAILABILITY = HEADER_ID_START + 192;
    /**
     * Variable to store more cams button press status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_MORE_CAMS_STATUS_CHANGE = HEADER_ID_START + 193;
    /**
     * Variable to indicate more cams status change async connection.
     */
    public static final int NORMAL_RVC_APP_SERVICE_REGISTER_ASYNC_CONNECTION_MORE_CAMSSTATUS = HEADER_ID_START + 194;
    /**
     * Variable to store image defeat status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_IMG_DEFEAT_STATUS_CHANGE = HEADER_ID_START + 195;
    /**
     * Variable to indicate trailer settings connection status from NCD.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_TRAILER_GET_CONNECTION_STATUS = HEADER_ID_START + 196;
    /**
     * Variable to indicate can't get binder object.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ADD_MORE_CAMS_STATUS_LITENER = HEADER_ID_START + 197;
    /**
     * Variable to indicate more cams status change async connection.
     */
    public static final int NORMAL_RVC_APP_SERVICE_MORE_CAMS_CLOSE_BUTTON_PRESSED = HEADER_ID_START + 198;
    /**
     * Variable to indicate get static guideline status
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_STATIC_GUIDELINE_SETTING_STATUS = HEADER_ID_START + 199;
    /**
     * Variable to indicate set static guideline status
     */
    public static final int NORMAL_RVC_APP_SERVICE_SET_STATIC_GUIDELINE_SETTING_STATUS = HEADER_ID_START + 200;
    /**
     * Variable to indicate setting icon enable/disable status to vehicle controls.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_VEHICLE_CAM_FAVORITE_KIND = HEADER_ID_START + 201;
    /**
     * Variable to indicate setting icon enable/disable status to vehicle controls.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_VEHICLE_CAM_FAVORITE_STATUS = HEADER_ID_START + 202;
    /**
     * Variable to indicate chmsl guideline settings.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_CHMSL_GUIDELINE_STATUS = HEADER_ID_START + 203;
    /**
     * Variable to indicate dynamic chmsl center line settings.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_DYNAMIC_CHMSL_CENTERLINE_STATUS = HEADER_ID_START + 204;

    /**
     * Variable to indicate set chmsl guideline status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_SET_CHMSL_GUIDELINE_STATUS = HEADER_ID_START + 205;
    /**
     * Variable to indicate set dynamic chmsl centerline status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_SET_DYNAMIC_CHMSL_CENTERLINE_STATUS = HEADER_ID_START + 206;
    /**
     * Variable to indicate main camera status subscribe.
     */
    public static final int NORMAL_RVC_APP_SERVICE_MANAGER_SUBSCRIBE_MAIN_CAMERA_STATUS = HEADER_ID_START + 207;
    /**
     * Variable to indicate optional camera status subscribe.
     */
    public static final int NORMAL_RVC_APP_SERVICE_MANAGER_SUBSCRIBE_OPTIONAL_CAMERA_STATUS = HEADER_ID_START + 208;
    /**
     * Variable to indicate shift lever position status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_SHIFT_LEVER_POS = HEADER_ID_START + 209;
    /**
     * Variable to indicate trsc status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_TRSC_STATUS = HEADER_ID_START + 210;
    /**
     * Variable to indicate reverse gear status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_REVERSE_GEAR_STATUS = HEADER_ID_START + 211;
    /**
     * Variable to indicate aux camera availability message.
     */
    public static final int NORMAL_RVC_APP_SERVICE_AUX_CAMERA_AVAILABILITY = HEADER_ID_START + 212;
    /**
     * Variable to notify aux camera status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_NTFY_AUX_CAMERA_BTN_STATUS = HEADER_ID_START + 213;
    /**
     * Variable to indicate trsc listener registered.
     */
    public static final int NORMAL_RVC_APP_SERVICE_TRSC_LSNR_REG = HEADER_ID_START + 214;
    /**
     * Variable to indicate get aux camera button status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_AUX_CAMERA_BTN_STATUS
            = HEADER_ID_START + 215;
    /**
     * Variable to indicate broadcast received for appdrawer.
     */
    public static final int NORMAL_SRV_APP_DRAWER_CAMERA_SELECT
            = HEADER_ID_START + 216;
    /**
     * Variable to indicate received bundle is null.
     */
    public static final int NORMAL_RVC_APP_SERVICE_DRAWER_CAMERA_BUNDLE_NULL
            = HEADER_ID_START + 217;
    /**
     * Variable to indicate received intent is null.
     */
    public static final int NORMAL_RVC_APP_SERVICE_DRAWER_CAMERA_INTENT_NULL
            = HEADER_ID_START + 218;
    /**
     * Variable to indicate received intent is null.
     */
    public static final int NORMAL_RVC_APP_SERVICE_SHOW_TRAILER_SVM_POPUP
            = HEADER_ID_START + 219;
    /**
     * Variable to indicate enable or disable trailer svc icons.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ENABLE_DISABLE_TRAILER_SVC = HEADER_ID_START + 220;
    /**
     * Variable to indicate enable or disable trailer svc icons status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ENABLE_DISABLE_TRAILER_SVC_APP = HEADER_ID_START + 221;
    /**
     * Variable to indicate broadcast receiver registered for appdrawer.
     */
    public static final int NORMAL_SRV_APP_DRAWER_BROADCAST_REGSTR
            = HEADER_ID_START + 222;
    /**
     * Variable to indicate application support.
     */
    public static final int NORMAL_RVC_APP_SERVICE_APPLICATION_SUPPORT_ON_READY = HEADER_ID_START + 223;
    /**
     * Variable to indicate  icon status in appdrawer null.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ICON_APPDRAWER_NULL = HEADER_ID_START + 224;
    /**
     * Variable to indicate initialize context.
     */
    public static final int NORMAL_RVC_APP_SERVICE_INIT_CONTEXT = HEADER_ID_START + 225;
    /**
     * Variable to indicate initialize context.
     */
    public static final int NORMAL_RVC_APP_INIT_APPLICATION_SUPPORT = HEADER_ID_START + 226;
    /**
     * Variable to indicate initialize context.
     */
    public static final int NORMAL_RVC_APP_INIT_APPLICATION_SUPPORT_NULL = HEADER_ID_START + 227;
    /**
     * Variable to indicate initialize context.
     */
    public static final int NORMAL_RVC_APP_SERVICE_INIT_CONTEXT_NULL = HEADER_ID_START + 228;
    /**
     * Variable to indicate initialize context.
     */
    public static final int NORMAL_RVC_APP_INIT_APPLICATION_SUPPORT_NOT_NULL = HEADER_ID_START + 229;
    /**
     * Variable to indicate initialize context.
     */
    public static final int NORMAL_RVC_APP_SET_CAMERA_ICON_CAMERA_TYPE = HEADER_ID_START + 230;

    /**
     * Variable to indicate status bar support null.
     */
    public static final int NORMAL_RVC_SERVICE_STATUS_BAR_SUPPORT_NULL = HEADER_ID_START + 231;
    /**
     * Variable to indicate status bar support is ready.
     */
    public static final int NORMAL_RVC_SERVICE_STATUS_BAR_SUPPORT_READY = HEADER_ID_START + 232;

    /**
     * Variable to indicate program status
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_TRAILER_VIEW_CHANGED_PROGRAM_STATUS = HEADER_ID_START + 233;
    /**
     * variable to indicate trailer svc program status
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_TRAILER_PROGRAM_STATUS = HEADER_ID_START + 234;

    /**
     * Normal RVC app service -un Register async connection for camera option.
     */
    public static final int NORMAL_RVC_APP_SERVICE_MANAGER_UN_REGISTER_ASYNC_CONNECTION_CAMERA_OPTION = HEADER_ID_START + 235;

    /*
     * Variable to init status bar support not null.
     */
    public static final int NORMAL_RVC_APP_INIT_STATUS_BAR_SUPPORT_NOT_NULL = HEADER_ID_START + 236;

    /**
     * Variable to indicate set all vehicle camera icon.
     */
    public static final int NORMAL_RVC_APP_SERVICE_MANAGER_SET_ALL_VEHICLE_CAMERA_ICON = HEADER_ID_START + 237;
    /**
     * Variable to indicate optional camera status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GETOPTIONALCAMERASTATUS = HEADER_ID_START + 238;
    /**
     * Variable to indicate optional camera.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GETOPTIONALCAMERA = HEADER_ID_START + 239;
    /**
     * Variable to notify aux camera status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_NTFY_AUX_BROAD_COUNT = HEADER_ID_START + 240;

    /**
     * Variable to indicate trg lock out status change.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_TRG_LOCK_OUT_POPUP_STATUS_CHANGE = HEADER_ID_START + 241;
    /**
     * Variable to indicate register trg lock out status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_REGISTER_ASYNC_CONNECTION_TRG_LOCK_OUT_STATUS
            = HEADER_ID_START + 242;
    /**
     * Variable to indicate broadcast count trg lock out status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_TRG_LOCK_OUT_BROADCAST_COUNT = HEADER_ID_START + 243;
    /**
     * Variable to indicate notify trg lock out popup
     */
    public static final int NORMAL_RVC_APP_SERVICE_NOTIFY_TRG_LOCK_OUT_POPUP = HEADER_ID_START + 244;
    /**
     * Variable to indicate add lock out listner.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ADD_TRG_LOCK_OUT_EVENT_LISTNER = HEADER_ID_START + 245;
    /**
     * Variable to indicate not svc or trg
     */
    public static final int NORMAL_RVC_APP_SERVICE_NOT_SVC_OR_TRG = HEADER_ID_START + 246;
    /**
     * Variable to indicate feature set onservice connected.
     */
    public static final int NORMAL_RVC_APP_SERVICE_FEATURE_SET_ON_SERVICE_CONNECTED = HEADER_ID_START + 247;
    /**
     * Variable to indicate feature set onservice disconnected.
     */
    public static final int NORMAL_RVC_APP_SERVICE_FEATURE_SET_ON_SERVICE_DISCONNECTED = HEADER_ID_START + 248;
    /**
     * Variable to indicate unregister trg lock out status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_REGISTER_ASYNC_CONNECTION_UNREGISTER_TRG_LOCK_OUT_STATUS = HEADER_ID_START + 249;
    /**
     * Variable to indicate remove popup listner.
     */
    public static final int NORMAL_RVC_APP_REMOVE_TRG_POPUP_LISTNER = HEADER_ID_START + 250;

    /**
     * Variable to indicate SVC additional button availability.
     */
    public static final int NORMAL_RVC_APP_SERVICE_MANAGER_IS_SVC_ADDITIONAL_BUTTON_AVAILABLE = 251;

     /**
     * Variable to init status bar support not null.
     */
    public static final int NORMAL_RVC_APP_INIT_STATUSBAR_SUPPORT_NOT_NULL = HEADER_ID_START + 252;
    /**
     * Variable to indicate show settings or popup screen
     */
    public static final int NORMAL_RVC_APP_SERVICE_SHOW_TRAILER_SETTING_OR_POPUP = HEADER_ID_START + 253;
    /**
     * Variable to indicate show settings screen
     */
    public static final int NORMAL_RVC_APP_SERVICE_SHOW_TRAILER_SETTING_SCREEN = HEADER_ID_START + 254;
    /**
     * Variable to indicate show settings screen
     */
    public static final int NORMAL_RVC_APP_SERVICE_LAUNCH_TRAILER_SVC_SETTINGS = HEADER_ID_START + 255;
    /**
     * Variable to indicate show settings screen
     */
    public static final int NORMAL_RVC_APP_SERVICE_LAUNCH_TRAILER_SVC_SETTINGS_START_ACTIVITY = HEADER_ID_START + 256;
    /**
     * Variable to indicate not applicable
     */
    public static final int NORMAL_RVC_APP_SERVICE_NOT_APPLICABLE = HEADER_ID_START + 257;
    /**
     * Variable to indicate ism service is connected
     */
    public static final int NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_ISM_SRV_CONNECTD = HEADER_ID_START + 258;
    /**
     * Variable to indicate NormalRvcInfotainmentStateManager init is called
     */
    public static final int NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_ISM_SRV_INIT = HEADER_ID_START + 259;
    /**
     * Variable to indicate NormalRvcInfotainmentStateManager bind success
     */
    public static final int NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_ISM_SRV_BINDING_SUCCESS = HEADER_ID_START + 260;
    /**
     * Variable to indicate NormalRvcInfotainmentStateManager bind failed
     */
    public static final int NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_ISM_SRV_BINDING_FAILED = HEADER_ID_START + 261;
    /**
     * Variable to indicate activate rvc listener
     */
    public static final int NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_ACTIVATE_RVC_LSTNR = HEADER_ID_START + 262;
    /**
     * Variable to indicate on rvc status change
     */
    public static final int NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_ON_RVC_STATUS_STS = HEADER_ID_START + 263;
    /**
     * Variable to indicate setting rearCameraDisplayStateChanged as rvc displayed to ism.
     */
    public static final int NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_REAR_CAM_DISPLAY_STATE_CHNGD_RVC_DISPLAYD =
            HEADER_ID_START + 264;
    /**
     * Variable to indicate setting rearCameraDisplayStateChanged as rvc not displayed to ism.
     */
    public static final int NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_REAR_CAM_DISPLAY_STATE_CHNGD_RVC_NOT_DISPLAYD =
            HEADER_ID_START + 265;
    /**
     * Variable to indicate onConfiguration change event.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_CONFIG_CHANGE = HEADER_ID_START + 266;
    /**
     * Variable to check more-cams popup status.
     */
    public static final int NORMAL_RVC_APP_IS_MORE_CAMS_POPUP_ACTIVE = HEADER_ID_START + 267;
    /**
     * Variable to check the set status of more-cams popup status.
     */
    public static final int NORMAL_RVC_APP_SET_IS_MORE_CAMS_POPUP_ACTIVE = HEADER_ID_START + 268;
    /**
     * Variable to indicate ism service availability.
     */
    public static final int NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_ON_ISM_SRV_AVAILABILTY_CHNGD = HEADER_ID_START + 269;
    /**
     * Variable to indicate get rvc display state.
     */
    public static final int NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_GET_RVC_DISPLAY_STATE = HEADER_ID_START + 270;
    /**
     * Variable to indicate get rvc display state boolean value.
     */
    public static final int NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_GET_RVC_DISPLAY_STATE_BOOLEAN = HEADER_ID_START + 271;
    /**
     * Variable to indicate camera role is early camera
     */
    public static final int NORMAL_RVC_APP_SERVICE_CAMERA_ROLE_IS_EARLY_CAMERA = HEADER_ID_START + 272;
    /**
     * Variable to indicate camera role changed status
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_ROLE_OF_CAMERA_STATUS = HEADER_ID_START + 273;
    /**
     * variable to indicate the camera role status changed
     */
    public static final int NORMAL_RVC_APP_SERVICE_CAMERA_ROLE_STATUS_CHANGED = HEADER_ID_START + 274;
    /**
     * variable to indicate removal of camera role status listener
     */
    public static final int NORMAL_RVC_APP_SERVICE_REMOVE_CAMERA_ROLE_STATUS_LISTENER = HEADER_ID_START + 275;
    /**
     * Variable to indicate feature set service interface is null.
     */
    public static final int NORMAL_RVC_APP_SERVICE_FEATURE_SET_SERVICE_INTERFACE_NULL = HEADER_ID_START + 276;
    /**
     * Variable to indicate update status of pending camera icon status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_UPDATED_PENDING_CAMERA_ICON_STATUS = HEADER_ID_START + 277;
    /**
     * Variable to indicate update status of pending camera icon status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_BINDER_OBJECT_FOR_NCD_NOT_INITIALIZED = HEADER_ID_START + 278;
    /**
     * Variable to indicate set guideline status for analog camera type.
     */
    public static final int NORMAL_RVC_APP_SERVICE_SET_GUIDELINE_STATUS_CAMERA_ANALOG = HEADER_ID_START + 279;
    /**
     * Variable to indicate status for Guideline support varient.
     */
    public static final int NORMAL_RVC_APP_SERVICE_SUPPORT_GUIDELINE_VARIENT_STATUS = HEADER_ID_START + 280;
    /**
     * Variable to indicate Illegal access exception.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ILLEGAL_ACCESS_EXCEPTION = HEADER_ID_START + 281;
    /**
     * Variable to indicate invocation target exception.
     */
    public static final int NORMAL_RVC_APP_SERVICE_INVOCATION_TARGET_EXCEPTION = HEADER_ID_START + 282;

    /**
     * Variable to indicate that bind process to NCD completed.
     */
    public static final int NORMAL_RVC_APP_SERVICE_BIND_TO_NCD_COMPLETED = HEADER_ID_START + 283;
    /**
     * Variable to indicate can't get binder object after number of tries.
     */
    public static final int NORMAL_RVC_APP_SERVICE_NO_BINDER_OBJECT_AFTER_TRY = HEADER_ID_START + 284;
    /**
     * Variable to check the set status of hmi termination.
     */
    public static final int NORMAL_RVC_APP_SET_HMI_TERMINATION_STATUS = HEADER_ID_START + 285;
    /**
     * Variable to indicate launch hmi after delay status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_LAUNCH_HMI_AFTER_DELAY_STATUS = HEADER_ID_START + 286;
    /**
     * Variable to indicate delay status for launching hmi.
     */
    public static final int NORMAL_RVC_APP_SERVICE_LAUNCH_HMI_DELAY_EXPIRED = HEADER_ID_START + 287;
    /**
     * Variable to indicate optional camera button press status change.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_OPTIONAL_BUTTON_PRESS_STATUS = HEADER_ID_START + 288;
    /**
     * Variable to indicate add optional camera button press listner.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ADD_OPT_CAM_BTN_PRESS_LISTNER = HEADER_ID_START + 289;
    /**
     * Variable to indicate  aux button 1 pressed status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_AUX_BUTTON1_PRESSED_STATUS = HEADER_ID_START + 290;
    /**
     * Variable to indicate  aux button 2 pressed status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_AUX_BUTTON2_PRESSED_STATUS = HEADER_ID_START + 291;
    /**
     * Variable to indicate  optional camera button is not pressed status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_OPT_CAM_BTN_NOT_PRESSED_STATUS = HEADER_ID_START + 292;
    /**
     * Variable to indicate launch mode of camera.
     */
    public static final int NORMAL_RVC_APP_SERVICE_MAP_LAUNCH_MODE_CAMERA_INDEX = HEADER_ID_START + 293;
    /**
     * Variable to indicate launch mode of camera.
     */
    public static final int NORMAL_RVC_APP_SERVICE_MAP_LAUNCH_MODE_CAMERA = HEADER_ID_START + 294;
    /**
     * Variable to indicate optional camera byte array is null.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_OPTIONAL_CAMERA_IS_NULL = HEADER_ID_START + 295;
    /**
     * Variable to store aux camerea activation status on getAuxcameraActivationStatus.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_AUXCAM_ACTIVATION_STATUS = HEADER_ID_START + 296;
    /**
     * Variable to indicate status for Camera Icon Status change.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ADD_CAMERA_ICON_STATUS_LISTNER = HEADER_ID_START + 297;
    /**
     * Variable to indicate status for Camera Icon Status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_REGISTER_ASYNC_CONNECTION_CAMERA_ICON_STATUS = HEADER_ID_START + 298;
    /**
     * Variable to indicate status for get Camera Icon Status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_CAMERA_ICON_STATUS = HEADER_ID_START + 299;
    /**
     * Variable to indicate status for get Svc manual Icon Status .
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_CAMERA_ICON_STATUS_IN_UPDATE_SVC_MANUAL_ICONS = HEADER_ID_START + 300;
    /**
     * Variable to indicate camera icon status send to camera hmi.
     */
    public static final int NORMAL_RVC_APP_SERVICE_CAMERA_HMI_ICON_STATUS = HEADER_ID_START + 301;
    /**
     * Variable to indicate camera icon group send to camera hmi.
     */
    public static final int NORMAL_RVC_APP_SERVICE_CAMERA_HMI_ICON_GROUP = HEADER_ID_START + 302;
    /**
     * Variable to indicate camera icon group status send to camera hmi.
     */
    public static final int NORMAL_RVC_APP_SERVICE_CAMERA_HMI_ICON_GROUP_STATUS = HEADER_ID_START + 303;
    /**
     * Variable to check the get status of system config change.
     */
    public static final int NORMAL_RVC_APP_GET_SYSTEM_CONFIG_CHANGE_STATUS = HEADER_ID_START + 304;
    /**
     * Variable to check the set status of system config change.
     */
    public static final int NORMAL_RVC_APP_SET_SYSTEM_CONFIG_CHANGE_STATUS = HEADER_ID_START + 305;
    /**
     *  Variable to indicate camera status received from deamon
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_DISPLAY_VIEW_CHANGE = HEADER_ID_START + 306;
    /**
     * Variable to indicate camera status change received from deamon.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_GET_DISPLAY_VIEW = HEADER_ID_START + 307;

    /**
     * Variable to indicate display view change status change async connection.
     */
    public static final int NORMAL_RVC_APP_SERVICE_REGISTER_ON_DISPLAY_VIEW_CHANGE_STATUS = HEADER_ID_START + 308;
    /**
     * Variable to indicate display view change status change async connection.
     */
    public static final int NORMAL_RVC_APP_SERVICE_REGISTER_ON_DISPLAY_VIEW_CHANGE_STATUS_EXCEPTION = HEADER_ID_START + 309;
    /**
     * Variable to indicate display view change status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_DISPLAY_VIEW_CHANGE_STATUS = HEADER_ID_START + 310;
    /**
     * Variable to indicate display view change status on exception.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_DISPLAY_VIEW_CHANGE_EXCEPTION = HEADER_ID_START + 311;
    /**
     * Variable to indicate that trailer svc connection popup display delay expired or not.
     */
    public static final int NORMAL_RVC_APP_SERVICE_SHOW_TRAILER_SVC_POPUP_DELAY_EXPIRED
            = HEADER_ID_START + 312;
    /**
     * Variable to indicate that trailer svc connection popup display delay expired or not.
     */
    public static final int NORMAL_RVC_APP_SERVICE_SHOW_TRAILER_SVC_POPUP_TIME_OUT
            = HEADER_ID_START + 313;
    /**
     * Variable to check reverse gear activation status
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_REV_GEAR_STATUS
            = HEADER_ID_START + 314;
    /**
     * Variable to check all cameras are closed
     */
    public static final int NORMAL_RVC_APP_SERVICE_IS_ALL_CAMERA_CLOSED
            = HEADER_ID_START + 315;

    /**
     * Variable to check all cameras are closed exception
     */
    public static final int NORMAL_RVC_APP_SERVICE_IS_ALL_CAMERA_CLOSED_EXCEPTION
            = HEADER_ID_START + 316;
    /**
     * Variable to indicate broadcast count lever position status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_LEVER_POSITION_BROADCAST_COUNT = HEADER_ID_START + 317;
    /**
     * Variable to indicate unregister lever position status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_REGISTER_ASYNC_CONNECTION_UNREGISTER_LEVER_POSITION_STATUS
            = HEADER_ID_START + 318;
    /**
     * Variable to indicate lever position status change.
     */
    public static final int NORMAL_RVC_APP_SERVICE_RUN_SHIFT_LEVER_POSITION_CHANGED = HEADER_ID_START + 319;
    /**
     * Variable to indicate camera_gridline_status.
     *
     */
    public static final int NORMAL_RVC_APP_SERVICE_NOTIFY_CAMERA_DYNAMIC_GRID_STATUS  = HEADER_ID_START + 320;
    /**
     * Variable to indicate camera_Static_gridline_status.
     *
     */
    public static final int NORMAL_RVC_APP_SERVICE_NOTIFY_CAMERA_STATIC_GRID_STATUS = HEADER_ID_START + 321;
    /**
     * Variable to indicate Backup_camera_delay_status.
     *
     */
    public static final int NORMAL_RVC_APP_SERVICE_NOTIFY_BACKUP_CAMERA_DELAY_STATUS = HEADER_ID_START + 322;
    /**
     * Variable to indicate vehicle model year.
     */
    public static final int NORMAL_RVC_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_YEAR =
            HEADER_ID_START + 323;
    /**
     * Variable to indicate vehicle model year vcs string value before.
     */
    public static final int NORMAL_RVC_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_YEAR_VCS_STRING_VALUE_BEFORE =
            HEADER_ID_START + 324;
    /**
     * Variable to indicate vehicle model year vcs string value after.
     */
    public static final int NORMAL_RVC_VEHICLE_CONFIG_MANAGER_GET_VEHICLE_MODEL_YEAR_VCS_STRING_VALUE_AFTER =
            HEADER_ID_START + 325;
    /**
     * Variable to set guideline status to IPC Manager.
     */
    public static final int NORMAL_RVC_APP_SERVICE_SET_GUIDELINE_STATUS_TO_IPC = HEADER_ID_START + 326;
    /**
     * Variable to set static guideline status to IPC Manager.
     */
    public static final int NORMAL_RVC_APP_SERVICE_SET_STATIC_GUIDELINE_STATUS_TO_IPC = HEADER_ID_START + 327;
    /**
     * Variable to set delay status to IPC Manager.
     */
    public static final int NORMAL_RVC_APP_SERVICE_SET_DELAY_STATUS_TO_IPC = HEADER_ID_START + 328;
    /**
     * Variable to indicate notify static guideline status
     */
    public static final int NORMAL_RVC_APP_SERVICE_NOTIFY_STATIC_GUIDELINE_STATUS = HEADER_ID_START + 329;
    /**
     * Variable to indicate vehicle model supported status
     */
    public static final int NORMAL_RVC_APP_SERVICE_S_VEHICLE_MODEL_SUPPORTED = HEADER_ID_START + 330;

    /**
     * Variable to indicate on service disconnected.
     */
    public static final int NORMAL_RVC_SERVICE_INTERFACE_ON_SERVICE_DISCONNECTED = HEADER_ID_START + 331;
    /**
     * Variable to indicate unbind rvc app service.
     */
    public static final int NORMAL_RVC_SERVICE_INTERFACE_UNBIND_RVC_APP_SERVICE = HEADER_ID_START + 332;
    /**
     * Variable to indicate ipc notified static guideline value.
     */
    public static final int NORMAL_RVC_APP_SERVICE_NOTIFY_DATA_STATIC_GUIDELINE = HEADER_ID_START + 333;
    /**
     * Variable to indicate HMI app current running status.
     */
    public static final int NORMAL_RVC_APP_SERVICE_HMI_APP_RUNNING_STATUS = HEADER_ID_START + 334;
    /**
     * Variable to indicate get THA value.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_THA_STATUS = HEADER_ID_START + 335;
    /**
     * Variable to indicate THA value.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_THA_STATUS = HEADER_ID_START + 336;
    /**
     * Variable to indicate THA notified value.
     */
    public static final int NORMAL_RVC_APP_SERVICE_NTFY_THA_STATUS = HEADER_ID_START + 337;
    /**
     * Variable to indicate GearEngaged  value.
     */
    public static final int NORMAL_RVC_APP_SERVICE_GET_GEAR_ENGAGED_STATUS = HEADER_ID_START + 338;
    /**
     * Variable to indicate GearEngaged value.
     */
    public static final int NORMAL_RVC_APP_SERVICE_ON_GEAR_ENGAGED_STATUS = HEADER_ID_START + 339;
    /**
     * Variable to indicate GearEngaged notified value.
     */
    public static final int NORMAL_RVC_APP_SERVICE_NTFY_GEAR_ENGAGED_STATUS = HEADER_ID_START + 340;
    /**
     * Variable to indicate Vehicle model not supported value.
     */
    public static final int NORMAL_RVC_APP_SERVICE_VEHICLE_MODEL_NOT_SUPPORTED = HEADER_ID_START + 341;
    /**
     * Variable to indicate launch mode value.
     */
    public static final int CAMERA_OPTIONS_MANAGER_GET_CAMERA_LAUNCH_MODE = HEADER_ID_START + 342;
    /**
     * Variable to indicate launch mode value.
     */
    public static final int CAMERA_OPTIONS_MANAGER_SET_CAMERA_LAUNCH_MODE = HEADER_ID_START + 343;
    /**
     * Variable to indicate camera view.
     */
    public static final int NORMAL_RVC_APP_SERVICE_START_CAMERA_CAMERA_VIEW = HEADER_ID_START + 344;

}