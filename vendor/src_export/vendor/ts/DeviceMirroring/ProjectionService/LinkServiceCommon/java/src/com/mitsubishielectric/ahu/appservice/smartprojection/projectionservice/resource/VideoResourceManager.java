/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    VideoResourceManager.java
/// @brief   VideoResourceManager.
/// @details VideoResourceManager.
/// @version 1.0
/// @author  fengdening
/// @date    2018-06-13
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-10-09               fengdening         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource;

import android.app.WindowConfiguration;
import android.content.res.Configuration;
import android.app.ActivityManager;
import android.app.ActivityManager.TaskSnapshot;
import android.app.IProcessObserver;
import android.app.IActivityManager;
import android.app.ActivityManager.StackInfo;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ActivityNotFoundException;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;
import android.view.View;
import android.widget.RemoteViews;
import android.graphics.Rect;
import android.graphics.Point;
import android.util.DisplayMetrics;
import android.view.WindowManager;
import android.view.Display;
import android.text.TextUtils;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISStateChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IRearCameraDisplayStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupObserver;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.hardkey.HardKeyManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleDataProvider;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Vector;
import java.util.Timer;
import java.util.TimerTask;

// import static android.app.ActivityManager.StackId.PINNED_STACK_ID; todo
// import static android.app.ActivityManager.StackId.RECENTS_STACK_ID; todo

/**
 * Projection application call ResourceManager to communicate with
 * audio system and video system.
 */
public class VideoResourceManager {
    private static final String TAG = VideoResourceManager.class.getSimpleName();

    /**
     * The max counts of recent tasks we need.
     */
    private static final int MAX_TASK_NUM = 10;

    /**
     * The number retry to get audio mode biner.
     */
    private static final int RETRY_TIME = 100;

    /**
     * The sharedPreferences file name.
     */
    private static final String RESOURCE_MANAGER = "resource_manager";
    /**
     * Showing flag key in SharedPreferences.
     */
    private static final String PROJECTION_SHOW_KEY = "projection_show_key";
    /**
     * Current popupId key in SharedPreferences.
     */
    private static final String CURRENT_POPUP_ID_KEY = "current_popupid_key";
    /**
     * The projection activity name.
     */
    public static final String PROJECTION_ACTIVITY_NAME
            = "com.mitsubishielectric.ahu.appservice.showprojection";
    /**
     * The native launcher activity name.
     */
    private static final String NATIVE_LAUNCHER_ACTIVITY
            = "com.mitsubishielectric.ahu.launcher";
    /**
     * The native phone call activity name.
     */
    private static final String NATIVE_PHONE_CALL
            = "com.native.phonecall.activity";
    /**
     * The rear camera activity name.
     */
    private static final String REAR_CAMERA_ACTIVITY
            = "";
    /**
     * The native media activity summarize name.
     */
    private static final String NATIVE_MEDIA_ACTIVITY
            = "com.mitsubishielectric.ahu.app.media";
    /**
     * The native vehicle activity summarize name.
     */
    private static final String NATIVE_VEHICLE_ACTIVITY
            = "com.mitsubishielectric.ahu.app.vehicle";
    /**
     * The native normal activity summarize name.
     */
    private static final String NATIVE_NORMAL_ACTIVITY
            = "com.native.normal.activity";
    /**
     * The native backcamera activity summarize name.
     */
    private static final String NATIVE_BACKCAMERA_ACTIVITY
            = "com.mitsubishielectric.ahu.app.normalrvc";
    /**
     * The native backcamera activity summarize name.
     */
    private static final String NATIVE_ECALL_ACTIVITY
            = "com.fca.uconnect.sos";
    /**
     * The aosp usb resolver activity summarize name.
     */
    private static final String NATIVE_AOSP_USB_RESOLVER_ACTIVITY
            = "com.android.systemui.usb";
    /**
     * The allgo handler mtpdevice mtpusbhandler activity summarize name.
     */
    private static final String NATIVE_ALLGO_MTPDEVICE_MTPUSBHANDLER_ACTIVITY
            = "com.allgo.handler.mtpdevice";
    /**
     * The qualcomm location xt activity summarize name.
     */
    private static final String NATIVE_QUALCOMM_LOCATION_XT_ACTIVITY
            = "com.qualcomm.location.XT";
    /**
     * The qualcomm statusbar notification activity summarize name.
     */
    private static final String NATIVE_STATUSBAR_NOTIFICATION_ACTIVITY
            = "com.android.systemui.service.statusbar.notification.MeaaNotificationActivity";
    /**
     * The native phone main activity summarize name.
     */
    private static final String NATIVE_PHONE_MAIN_ACTIVITY
            = "com.mitsubishielectric.ahu.app.phone.PhoneMainActivity";
    /**
     * The native phone favorite add activity summarize name.
     */
    private static final String NATIVE_PHONE_FAVORITE_ADD_ACTIVITY
            = "com.mitsubishielectric.ahu.app.phone.CreateShortcutActivity";

    // the following defines is for CACDF-30617, cp 500ms issue.
    private static final int NATIVE_MAIN_ACTIVITY_TYPE_NONE      = 0;
    private static final int NATIVE_MAIN_ACTIVITY_TYPE_LAUNCHER  = 1;
    private static final int NATIVE_MAIN_ACTIVITY_TYPE_MEDIA     = 2;
    private static final int NATIVE_MAIN_ACTIVITY_TYPE_PHONE     = 3;
    private static final int NATIVE_MAIN_ACTIVITY_TYPE_VEHICLE   = 4;
    private static final int NATIVE_MAIN_ACTIVITY_TYPE_APPDRAWER = 5;
    // the following two is adding in gen2.
    private static final int NATIVE_MAIN_ACTIVITY_TYPE_CLIMATE   = 6;
    private static final int NATIVE_MAIN_ACTIVITY_TYPE_NAVI      = 7;
    private static final int NATIVE_MAIN_ACTIVITY_TYPE_PERSONAL_ACCOUNT = 8;

    private int mLastNativeMainActivityType = NATIVE_MAIN_ACTIVITY_TYPE_NONE;

    // native launcher package, already define

    // native media package, already define.

    // native phone package.
    private static final String NATIVE_PHONE_ACTIVITY
            = "com.mitsubishielectric.ahu.app.phone";

    // native vehicle package, already define.

    // native appdrawer package.
    private static final String NATIVE_APPDRAWER_ACTIVITY
            = "com.mitsubishielectric.ahu.appdrawer";

    // native climate package.
    private static final String NATIVE_CLIMATE_ACTIVITY
            = "com.mitsubishielectric.ahu.app.climate";

    // native navi package.
    private static final String NATIVE_NAVI_ACTIVITY
            = "com.tomtom.r1navapp";


    private static final String BUNDLE_TAB_POSITION = "BUNDLE_TAB_POSITION";

    private static final String EXTRA_MEDIA = "EXTRA_MEDIA";

    private static final int PHONE_ITEM_POSITION = 3;
    // the above defines is for CACDF-30671, cp 500ms issue.

    /**
     * Unknown activity name.
     */
    private static final String UNKNOWN_ACTIVITY_NAME = "unknown";

    /**
     * InfotainmentStateService package name.
     */
    private static final String IMS_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.appservice.infotainmentstatemanager";
    /**
     * InfotainmentStateService service name.
     */
    private static final String IMS_SERVICE_NAME
            = "com.mitsubishielectric.ahu.appservice"
            + ".infotainmentstatemanager.InfotainmentStateService";

    /**
     * CarLife package name.
     *
     */
    private static final String CARLIFE_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.appservice.showprojection";

    /**
     * CarLife activity name.
     *
     */
    private static final String CARLIFE_CLASS_NAME
            = "com.mitsubishielectric.ahu.appservice.showprojection.CarLifeActivity";

    /**
     * Android Auto loading String of popup up.
     */
    private static final String POPUP_AAP_LOADING
            = "smartprojection_textview_popup_aa_loading";

    /**
     * CarPlay loading String of popup up.
     */
    private static final String POPUP_CP_LOADING
            = "smartprojection_textview_popup_cp_loading";

    /**
     * AA Frx String of popup up.
     */
    private static final String POPUP_AAP_FRX
            = "smartprojection_textview_popup_aa_frx";
    /**
     * CarPlay Frx String of popup up.
     */
    private static final String POPUP_CP_FRX
            = "smartprojection_textview_popup_cp_frx";

    /**
     * Connect Android auto time out status of popup up.
     */
    private static final String POPUP_AAP_TIME_OUT
            = "smartprojection_textview_popup_aa_timeout";

    /**
     * Connect Apple Carplay time out status of popup up.
     */
    private static final String POPUP_CP_TIME_OUT
            = "smartprojection_textview_popup_cp_timeout";

    /**
     * Connect Carlife time out status of popup up.
     */
    private static final String POPUP_CL_TIME_OUT
             = "smartprojection_textview_popup_cl_timeout";

    /**
     * Connect Android auto failure text.
     */
    private static final String POPUP_AAP_CONNECT_FAILURE
            = "smartprojection_textview_popup_aa_connect_failure";

    /**
     * Connect Android auto ssl failure text.
     */
    private static final String POPUP_AAP_CONNECT_SSL_FAILURE
            = "smartprojection_textview_popup_aa_connect_ssl_failure";

    /**
     * Connect Android auto ssl failure text.
     */
    private static final String POPUP_AAP_CONNECT_SSL_FAILURE_TITTLE
            = "smartprojection_textview_popup_aa_connect_ssl_failure_tittle";

    /**
     * Connect Apple Carplay failure text.
     */
    private static final String POPUP_CP_CONNECT_FAILURE
            = "smartprojection_textview_popup_cp_connect_failure";

    /**
     * Connect CarLife failure text.
     */
    private static final String POPUP_CL_CONNECT_FAILURE
             = "smartprojection_textview_popup_cl_connect_failure";

    /**
     * Connect device failure text.
     */
    private static final String POPUP_AAP_USER_REFUSE
            = "smartprojection_textview_popup_aa_user_refuse";

    /**
     * The device is in low battery.
     */
    public static final String POPUP_LOW_BATTERY
            = "smartprojection_textview_popup_aa_low_battery";

    /**
     * The poor wireless network.
     */
    public static final String POPUP_POOR_WIRELESS_NETWORK
            = "smartprojection_textview_popup_aa_poor_wireless_network";

    /**
     * User switch can not started.
     */
    public static final String POPUP_USER_SWITCH_CAN_NOT_STARTED
            = "smartprojection_textview_popup_aa_switch_can_not_started";

    /**
     * User switch to second device failed.
     */
    public static final String POPUP_USER_SWITCH_SECOND_FAILED
            = "smartprojection_textview_popup_aa_switch_can_not_started";

    /**
     * Bt md auth failed.
     */
    public static final String POPUP_BT_MD_AUTH_FAILED
            = "smartprojection_textview_popup_aa_md_auth_failed";

    /**
     * Button text of one button layout.
     */
    public static final String POPUP_BUTTON_TEXT_OK
            = "smartprojection_button_text_ok";

    /**
     * Button text of two button layout.
     */
    public static final String POPUP_BUTTON_TEXT_YES
            = "smartprojection_button_text_yes";

    /**
     * Button text of two button layout.
     */
    public static final String POPUP_BUTTON_TEXT_NO
            = "smartprojection_button_text_no";

    /**
     * IPC NO DEVICE text.
     */
    public static final String IPC_NO_DEVICE_INDEX
            = "cluster_no_device_text";

    /**
     * Popup layout without button.
     */
    private static final String POPUP_LAYOUT_NO_BUTTON = "no_button_popup";

    /**
     * Popup layout with one button.
     */
    private static final String POPUP_LAYOUT_ONE_BUTTON = "dmm_one_button_popup";

    /**
     * Popup layout with one button for vertial screen display.
     */
    private static final String POPUP_LAYOUT_ONE_BUTTON_VERTICAL_SCREEN
            = "dmm_one_button_vertical_screen_popup";

    /**
     * Popup layout with two buttons.
     */
    private static final String POPUP_LAYOUT_TWO_BUTTON = "two_button_popup";

    /**
     * Popup layout of request_bt_pair_popup.
     */
    private static final String POPUP_LAYOUT_REQ_BT_PAIR = "request_bt_pair_popup";

    /**
     * Popup layout with request_bt_pair_popup for vertial screen display.
     */
    private static final String POPUP_LAYOUT_REQ_BT_PAIR_VERTICAL_SCREEN
            = "request_bt_pair_vertical_screen_popup";

    /**
     * Popup layout with blank view.
     */
    private static final String POPUP_LAYOUT_BLANK_VIEW = "dmm_blank_popup";

    /**
     * Popup layout of dmm_secandary_popup.
     */
    private static final String POPUP_LAYOUT_SECANDARY = "dmm_secandary_popup";

    /**
     * Popup layout of dmm_secandary_popup.
     */
    private static final String POPUP_LAYOUT_SECANDARY_WITHPOUTHFP
            = "dmm_secandary_popup_without_hfp";

    private static final int POPUP_PRIORITY_DEFAULT = 3;
    private static final int POPUP_PRIORITY_BLANK_VIEW = 4;

    /**
     * Popup no button message control id.
     */
    private static final String POPUP_NO_BUTTON_MESSAGE = "no_btn_message";

    /**
     * Popup no button close button control id.
     */
    private static final String POPUP_NO_BUTTON_CLOSE_BUTTON = "close_button";

    /**
     * Popup one button message control id.
     */
    private static final String POPUP_ONE_BUTTON_MESSAGE = "one_btn_message";

    /**
     * Popup one button button control id.
     */
    private static final String POPUP_ONE_BUTTON_BUTTON = "one_btn_button";

    /**
     * Popup two button title control id.
     */
    private static final String POPUP_TWO_BUTTON_TITLE = "two_btn_title";

    /**
     * Popup one button title control id.
     */
    private static final String POPUP_ONE_BUTTON_TITLE = "one_button_text_view_title";

    /**
     * Popup two button message control id.
     */
    private static final String POPUP_TWO_BUTTON_MESSAGE = "two_btn_message";

    /**
     * Popup request bt title text control id.
     */
    private static final String POPUP_REQ_BT_TITLE = "request_bt_title";

    /**
     * Popup request bt device name text control id.
     */
    private static final String POPUP_REQ_BT_DEVICE_NAME = "request_bt_device_name";

    /**
     * Popup request bt pin code text control id.
     */
    private static final String POPUP_REQ_BT_PIN_CODE = "request_bt_pin_code";

    /**
     * Popup request bt detail text control id.
     */
    private static final String POPUP_REQ_BT_DETAIL = "request_bt_detail";

    /**
     * Popup two button button control id.
     */
    private static final String POPUP_TWO_BUTTON_BUTTON_ONE = "two_btn_button1";

    /**
     * Popup two button button control id.
     */
    private static final String POPUP_TWO_BUTTON_BUTTON_TWO = "two_btn_button2";

    /**
     * Popup no button close button control id.
     */
    private static final String POPUP_DEVICEMANAGER_BUTTON = "source_popup_linear_layout_two";

    /**
     * Popup no button close button control id.
     */
    private static final String POPUP_PROJECTION_BUTTON = "source_popup_linear_layout_one";

    /**
     * Popup secandary text devicemanager id.
     */
    private static final String POPUP_SECANDARY_DEVICEMANAGER = "source_popup_device_manager_tv";

    /**
     * Popup secandary text projection id.
     */
    private static final String POPUP_SECANDARY_PROJECTION = "source_popup_projection_tv";

    /**
     * Broadcast receiver action name.
     */
    private static final String RECEIVER_CLICK_ACTION
            = "com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.RECEIVER_CLICK_ACTION";

    /**
     * Test Broadcast receiver for carplay resource manager.
     * This will be deleted later.
     */
    private static final String CARPLAY_TEST_INTENT
            = "com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.CARPLAY_TEST_INTENT";

    /**
     * The showprojection activity name.
     */
    private static final String HMI_ACTIVITY_NAME
            = "com.mitsubishielectric.ahu.appservice.showprojection.DisplayActivity";

    /**
     * The native personalaccount name.
     */
    private static final String NATIVE_PERSONALACCOUNT_ACTIVITY
            = "com.mitsubishielectric.ahu.app.personalaccount";

    /**
     * The native systemui name.
     */
    private static final String NATIVE_SYSTEMUI_NAME
            = "com.android.systemui";

    /**
     * The native app compass name.
     */
    private static final String NATIVE_COMPASS_NAME
            = "com.mitsubishielectric.ahu.app.compass";

    /**
     * String constant for empty string.
     */
    public static final String STRING_EMPTY = "";

    private static final long REQUEST_WAIT_TIME_MS = 200;
    private static final long RETRY_GET_MANAGER_MAX_TIME = 50;

    private static final int PHONE_CALL_STATUS_ON = 0;
    private static final int PHONE_CALL_STATUS_OFF = 1;

    private static final int CP_RESOURCE_MANAGER_TEST_CAMERA_ON = 11;
    private static final int CP_RESOURCE_MANAGER_TEST_CAMERA_OFF = 12;
    private static final int CP_RESOURCE_MANAGER_TEST_POWER_OFF = 13;
    private static final int CP_RESOURCE_MANAGER_TEST_POWER_ON = 14;
    private static final int CP_RESOURCE_MANAGER_TEST_SCREEN_OFF = 15;
    private static final int CP_RESOURCE_MANAGER_TEST_SCREEN_ON = 16;

    private static final int PROJECTION_SWITCH_NOTIFICATION_PRIORITY = 3;
    private static final int POPUP_TIMEOUT_VALUE = 10;

    // video solution config
    private static final String DEBUG_HU_CONFIGURATION = "debug.hu.configurarion";

    // Compass MP 1024
    private static final String MP_1024 = "MP_1024";

    // TORO 1200
    private static final String TORO_1200 = "TORO_1200";

    /**
     * Intent key of HMI Activity.
     */
    private static final String PROJECTION_APPLICATION_KEY = "application";
    private static final String SCREEN_WIDTH_KEY = "width";
    private static final String SCREEN_HEIGHT_KEY = "height";

    /**
     * Intent key of popup type.
     */
    public static final String POPUP_TYPE_KEY = "popup_type";
    /**
     * Intent key of popup button id.
     */
    public static final String POPUP_BUTTON_ID_KEY = "popup_button_id";

    /**
     * Default BT pair code and device name.
     */
    private static final String DEFAULT_BT_PAIR_CODE = "000000";
    private static final String DEFAULT_BT_DEVICE_NAME = "DEFAULT_BT_DEVICE_NAME";
    /**
     * SSP pairing pass code length.
     */
    private static final int SSP_PASS_CODE_LENGTH = 6;
    /**
     * Used for SSP pair code format.
     */
    private static final String SSP_PAIR_FORMAT_STRING = "%1$";

    /**
     * Used for SSP pair code format - space.
     */
    private static final String SSP_PAIR_FORMAT_SPACE = "s";
    /**
     * String constants to indicate single space.
     */
    private static final String SINGLE_SPACE = " ";
    /**
     * Key for storing zero value.
     */
    private static final String SSP_ZERO_VALUE = "0";
    /**
     * String of pairing column.
     */
    private static final String SSP_PAIRING_COLUMN = ": ";
    /**
     * Constant to denote all string resource for SSP pairing screen.
     */
    private static final String SSP_PAIRING_HEADER_TEXT
            = "phone_textview_ssp_pairing_header_text";
    private static final String SSP_PAIRING_VEHICLE_DEVICE_NAME_LABEL_TEXT
            = "phone_textview_ssp_pairing_vehicle_device_name_label_text";
    private static final String SSP_PAIRING_PIN_TEXT
            = "phone_textview_ssp_pairing_pin_text";
    private static final String SSP_PAIRING_MSG_TEXT
            = "phone_textview_ssp_pairing_msg_text";
    private static final String SSP_PAIRING_YES = "phone_button_ssp_pairing_yes";
    private static final String SSP_PAIRING_NO = "phone_button_ssp_pairing_no";
    private static final String LAUNCH_UCONNECT_PHONE = "smartprojection_textview_popup_launch_uconnect_phone";
    private static final String DEVICE_MANAGER = "vf_text_device_manager";
    public static final int REQ_BT_PAIR_POPUP_TYPE = 3;
    public static final int REQ_BT_PAIR_POPUP_BUTTON_CLOSE = 4;
    public static final int REQ_BT_PAIR_POPUP_BUTTON_Y = 5;
    public static final int REQ_BT_PAIR_POPUP_BUTTON_N = 6;
    public static final int POOR_WIRELESS_CONNECT_POPUP_TYPE = 7;
    public static final int BT_MD_AUTH_FAILED_POPUP_TYPE = 8;
    public static final int SECANDARY_POPUP_TYPE = 9;
    public static final int SECANDARY_POPUP_DEVICEMANAGER_BUTTON = 10;
    public static final int SECANDARY_POPUP_PHONE_BUTTON = 11;
    public static final int SECANDARY_POPUP_TIMEOUT = 12;
    public static final int SECANDARY_TOUCH_OUTSIDE = 13;

    public static final int SCREEN_WIDTH_1024 = 1024;
    public static final int SCREEN_WIDTH_1920 = 1920;


    /**
     * Variable for storing click event time delay in menu bar.
     */
    public static final int MENU_BAR_CLICK_TIMER_DELAY = 150;

    /**
     * Constant for source popup position x 8.4
     */
    private static final int POSITION_X_EPF = 0;

    /**
     * Constant for source popup position y 8.4
     */
    private static final int POSITION_Y_EPF = 562;

    /**
     * Constant for source popup position x 10.1
     */
    private static final int POSITION_X_TPO = 0;

    /**
     * Constant for source popup position y 10.1
     */
    private static final int POSITION_Y_TPO = 880;

    // CACDF-53577.
    // See AndrodAuto_VideoConfig_200220.xlsx.
    // 8.4 inch screen is 1024 * 567,
    // Dispaly content area is smallest than other vehicle types.
    // So modify confirm popup size = 580608 (8.4 confirm inch popup size = 580608).
    public static final int SWITCH_DEVICE_CONFIRM_POPUP_SIZE = 580608;

    /**
     * Width and height of projection Screen.
     */
    private int mScreenWidth = -1;
    private int mScreenHeight = -1;

    protected Context mContext;
    private int mSecandaryPopupId = -1;
    private int mDisplayStatus = PopupConstants.DISPLAY_STATUS_DISPOSE;
    private boolean mCancelPopupFlag = false;
    private IActivityManager mIam;
    private PhoneState mPhoneState;
    private ResourceListener mResourceListener;
    private AvailabilityChangeListener mAvailabilityChangeListener;
    private List<ResourceChangeNotify> mResourceChangeNotifyList
            = new Vector<ResourceChangeNotify>();
    private String mCurTopScreen = DeviceMirrorConst.DEFAULT_SCREEN_NAME;
    private String mLastTopScreen = DeviceMirrorConst.DEFAULT_SCREEN_NAME;
    private int mRetryCount = 0;

    private DeviceMirrorDevice mLinkDevice;
    private String mBtPairCode = DEFAULT_BT_PAIR_CODE;
    private String mBtDeviceName = DEFAULT_BT_DEVICE_NAME;
    private PopupData mPopupData;

    private IInfotainmentStateManagerService mInfotainmentStateManagerService;

    private PopupManager mPopupManager;

    private String mPkgName;

    /**
     * can show error popup flag.
     */
    private boolean mIsCouldShowPopup = false;

    /**
     * is user operation popup flag.
     */
    private boolean mIsUserOperation = false;

    /**
     * Show Projection screen flag used for last mode.
     */
    private boolean mIsShowing = false;

    /**
     * State of rear camera.
     */
    private boolean mCameraRearState = false;

    /**
     * State of show before rear camera.
     */
    private boolean mIsShowBeforeCameraRear = false;

    /**
     * State of rear screen.
     */
    private boolean mIsScreenOff = false;

    /**
     * State of rear power.
     */
    private boolean mIsPowerOff = false;

    /**
     * State of power off confirm.
     */
    private boolean mIsPowerOffConfirm = false;

    /**
     * State of switch device confirm.
     */
    private boolean mIsSwitchDeviceConfirm = false;

    /**
     * The vehicle power start flag.
     */
    private boolean mIsSleepOrStandby = true;

    /**
     * If Current activity is projection activity.
     */
    private boolean mIsProjectionActivity = false;

    /**
     * The UI screen changed.
     */
    private boolean mIsScreenChanged = false;

    /**
     * The phone screen changed.
     */
    private boolean mIsStartCheck = false;

    /**
     * The flag of native screen before power.
     */
    private boolean mIsNativeBeforePower = false;

    /**
     * The lock is used to protect mIsSleepOrStandby.
     */
    private Object mIsSleepOrStandbyLock = new Object();

    /**
     * The native media activity name list.
     */
    private List<String> mNativeMediaScreenList = new ArrayList<String>();
    /**
     * The native normal activity name list.
     */
    private List<String> mNativeNormalScreenList = new ArrayList<String>();
    /**
     * The native normal activity name list.
     */
    private List<String> mNativeScreenList = new ArrayList<String>();

    private byte[] mLock = new byte[0];

    private VideoResourceManager() {
    }

    /**
     * Register notification for projection application.
     *
     * @param notify
     *         notification sent to projection application.
     */
    public void registerResourceNotify(ResourceChangeNotify notify) {
        LogUtil.debug(TAG, "Register ResourceNotify start");
        synchronized (mLock) {
            if (mResourceChangeNotifyList != null && notify != null) {
                mResourceChangeNotifyList.add(notify);
            }
        }
        LogUtil.debug(TAG, "Register ResourceNotify end");
    }

    /**
     * Unregister notification for projection application.
     *
     * @param notify
     *         notification sent to projection application.
     */
    public void unregisterResourceNotify(ResourceChangeNotify notify) {
        LogUtil.debug(TAG, "Unregister ResourceNotify");
        synchronized (mLock) {
            if (mResourceChangeNotifyList != null && notify != null && mResourceChangeNotifyList
                    .contains(notify)) {
                mResourceChangeNotifyList.remove(notify);
            }
        }
    }

    private static class VideoResourceManagerHolder {
        private static final VideoResourceManager INSTANCE = new VideoResourceManager();
    }

    public static final VideoResourceManager getInstance() {
        return VideoResourceManagerHolder.INSTANCE;
    }

    /**
     * reset popup service binder.
     *
     * @param binder IBinder object.
     */
    public void reSetPopupbinder(IBinder binder) {
        LogUtil.info(TAG, "reset PopupManager iBinder is null: "
            + (binder == null));
        if (binder != null) {
            PopupManager.setBinder(binder);
            mPopupManager = PopupManager.getInstance();

            if (mPopupManager != null) {
                LogUtil.info(TAG, "reset PopupManager addObserver");
                try {
                    mPopupManager.addObserver(mIPopupObserver);
                } catch (RemoteException ex) {
                    ex.printStackTrace();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    private void startRetryThread() {
        //TODO: Get PopupService binder.
        Thread retryThread = new Thread(new Runnable() {
            boolean retryFlag = true;
            @Override
            public void run() {
                while (retryFlag) {
                    if (mPopupManager == null) {
                        SystemClock.sleep(RETRY_TIME);
                        try {
                            if (ExtSrvManager.getInstance() != null) {
                                IBinder binder = ExtSrvManager.getInstance()
                                    .getService(Const.POPUP_SERVICE);
                                LogUtil.info(TAG, "get PopupManager iBinder is null: "
                                    + (binder == null));
                                if (binder != null) {
                                    PopupManager.setBinder(binder);
                                    mPopupManager = PopupManager.getInstance();
                                }
                            }
                        } catch (Exception exception) {
                            LogUtil.info(TAG, "startRetryThread fail"
                                + exception.toString());
                        }

                        if (mPopupManager != null) {
                            LogUtil.info(TAG, "Get PopupManager successfully");
                            try {
                                mPopupManager.addObserver(mIPopupObserver);
                            } catch (RemoteException ex) {
                                ex.printStackTrace();
                            } catch (Exception ex) {
                                ex.printStackTrace();
                            }
                            // mRetryCount = 0;
                            retryFlag = false;
                            break;
                        }
                        // mRetryCount ++;
                    }
                }
            }
        });
        retryThread.start();
    }

    /**
     * Initialization function.
     *
     * @param context Context object.
     */
    public void init(Context context) {
        this.mContext = context;
        mPkgName = context.getPackageName();
        mIam = ActivityManager.getService();
        // After startup, the time to enter the HU native screen is earlier than the init.
        storeLastMainActivity(getAllStackInfos());
        // Register mTaskStackListener to IActivityManager.
        try {
            mIam.registerTaskStackListener(mTaskStackListener);
            mIam.registerProcessObserver(mProcessObserver);
        } catch (Exception exception) {
            LogUtil.warning(TAG, "Failed to call registerTaskStackListener", exception);
        }

        initNativeMediaScreenList();
        initNativeNormalScreenList();
        initNativeScreenList();
        registerPhoneStateListener(context);

        mAvailabilityChangeListener = new AvailabilityChangeListener();
        IntentFilter onClickIntentFilter = new IntentFilter(RECEIVER_CLICK_ACTION);
        context.registerReceiver(mBroadcastReceiver, onClickIntentFilter);

        // This carplay test intent will deleted later.
        IntentFilter onCpTestIntentFilter = new IntentFilter(CARPLAY_TEST_INTENT);
        context.registerReceiver(mCpTestBroadcastReceiver, onCpTestIntentFilter);

        startRetryThread();
        saveCurPopupId(-1);
    }

    /**
     * Bind InfotainmentStateService.
     */
    public void bindImsService() {
        LogUtil.info(TAG, "bindImsService --- bind IMS");
        if (mContext != null) {
            Intent intent = new Intent();
            intent.setClassName(IMS_PACKAGE_NAME, IMS_SERVICE_NAME);
            mContext.bindService(intent, mImsConnection, Context.BIND_AUTO_CREATE);
        }
    }

    /**
     * Unbind InfotainmentStateService.
     */
    private void unBindImsService() {
        if (mContext != null) {
            mContext.unbindService(mImsConnection);
        }
    }

    private ServiceConnection mImsConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            mInfotainmentStateManagerService = IInfotainmentStateManagerService
                        .Stub.asInterface(service);
            LogUtil.info(TAG, "onServiceConnected mInfotainmentService is null: "
                + (mInfotainmentStateManagerService == null));
            if (mInfotainmentStateManagerService != null) {
                try {
                    mInfotainmentStateManagerService.subscribeSMState(mISStateChangeListener);
                } catch (RemoteException ex) {
                    ex.printStackTrace();
                }
                try {
                    mInfotainmentStateManagerService.subscribeRearCameraDisplayState(
                        mIRearCameraDisplayStateListener);
                } catch (RemoteException ex) {
                    ex.printStackTrace();
                }
                try {
                    mInfotainmentStateManagerService.subscribeAvailability(
                        mAvailabilityChangeListener);
                } catch (RemoteException ex) {
                    ex.printStackTrace();
                }
            }
            LogUtil.info(TAG, "onServiceConnected after bind IMS");
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            LogUtil.info(TAG, "onServiceDisconnected after bind IMS");
        }
    };

    private class AvailabilityChangeListener extends IAvailabilityChangeListener.Stub {
        @Override
        public void onAvailabilityChange(EAvailabilityType eAvailabilityType, boolean action)
            throws RemoteException {
            LogUtil.info(TAG,"onAvailabilityChange  eAvailabilityType : " + eAvailabilityType
                + "  action  " + action + " mIsSleepOrStandby:" + mIsSleepOrStandby);
            LogUtil.info(TAG,"onAvailabilityChange  mIsScreenOff : " + mIsScreenOff
                + "  mIsPowerOff  " + mIsPowerOff);
            LogUtil.info(TAG,"onAvailabilityChange mCurTopScreen:" + mCurTopScreen
                + " mIsStartCheck:" + mIsStartCheck);

            // eAvailabilityType may is Unknown/ScreenOnOff/UserOnOff/BtWifiOnOff.
            // DMM only need process Unknown/BtWifiOnOff.
            if (eAvailabilityType == EAvailabilityType.ScreenOnOff) {
                if (action) {
                    if (mIsScreenOff) {
                        mIsScreenOff = false;
                        screenStatusChangedTo(ResourceConst.ScreenStatus.STATUS_ON);
                        HardKeyManager.getInstance(mContext).updateSreenState(true);
                    }
                } else {
                    screenStatusChangedTo(ResourceConst.ScreenStatus.STATUS_OFF);
                    HardKeyManager.getInstance(mContext).updateSreenState(false);
                    mIsScreenOff = true;
                }
            } else if (eAvailabilityType == EAvailabilityType.UserOnOff) {
                if (action) {
                    if (mIsPowerOff) {
                        mIsPowerOff = false;
                        if (mIsStartCheck) {
                            mIsNativeBeforePower = isNotProjectionActivity(mCurTopScreen);
                        }
                        powerStatusChangedTo(ResourceConst.PowerStatus.STATUS_ON);
                    }
                } else {
                    powerStatusChangedTo(ResourceConst.PowerStatus.STATUS_OFF);
                    mIsPowerOff = true;
                }
            }
        }
    }

    private ISStateChangeListener.Stub mISStateChangeListener
                    = new ISStateChangeListener.Stub() {
                        @Override
                        public void onISStateChange(EISState state) throws RemoteException {
                            LogUtil.info(TAG, "onISStateChange --- state: " + state);
                            switch (state) {
                                case Unknown:
                                    break;
                                case Emergency:
                                    break;
                                case Abnormal:
                                    break;
                                case CameraRear:
                                    break;
                                case ScreenOff:
                                    break;
                                case AntiTheft:
                                    break;
                                case MMI_OFF:
                                    break;
                                case LoadShed:
                                    break;
                                case Splash:
                                    break;
                                case Default:
                                    break;
                                default:
                                    break;
                            }
                        }
                    };

    private IRearCameraDisplayStateListener.Stub mIRearCameraDisplayStateListener
                    = new IRearCameraDisplayStateListener.Stub() {
                        @Override
                        public void onRearCameraDisplayStateChanged(
                            ERearCameraDisplayState rearCameraDisplayState) throws RemoteException {
                            LogUtil.info(TAG, "onRearCameraDisplayStateChanged ---"
                                + " rearCameraDisplayState: " + rearCameraDisplayState);
                            LogUtil.info(TAG, "onRearCameraDisplayStateChanged ---"
                                + " mCameraRearState: " + mCameraRearState);
                            LogUtil.info(TAG, "onRearCameraDisplayStateChanged ---"
                                + " mIsShowBeforeCameraRear: " + mIsShowBeforeCameraRear);
                            switch (rearCameraDisplayState) {
                                case REAR_CAMERA_DISPLAYED:
                                    mCameraRearState = true;
                                    appStateChangedTo(ResourceConst.AppType
                                            .REAR_CAMERA, ResourceConst.AppState.APP_ON, -1);
                                    break;
                                case REAR_CAMERA_NOT_DISPLAYED:
                                    if (mCameraRearState) {
                                        appStateChangedTo(ResourceConst.AppType
                                            .REAR_CAMERA, ResourceConst.AppState.APP_OFF, -1);
                                        mCameraRearState = false;
                                        if (mIsShowBeforeCameraRear) {
                                            LogUtil.info(TAG, "skiponRearCameraDisplayStateChanged"
                                                + "---showProjectionScreen");
                                            // showProjectionScreen(true, mScreenWidth,
                                            //     mScreenHeight);
                                            mIsShowBeforeCameraRear = false;
                                        }
                                    }
                                    break;
                                case UNKNOWN:
                                    break;
                                default:
                                    break;
                            }
                        }
                    };
    /**
     * register telephonymanager phone state.
     */
    private void registerPhoneStateListener(Context context) {
        LogUtil.debug(TAG, "registerPhoneStateListener is invoke");
        TelephonyManager telephonyManager = (TelephonyManager)context.getSystemService(
            Context.TELEPHONY_SERVICE);
        mPhoneState = new PhoneState();
        if (telephonyManager != null) {
            telephonyManager.listen(mPhoneState, PhoneStateListener.LISTEN_CALL_STATE);
        }
    }

    /**
     * unregister telephonymanager phone state.
     */
    private void unRegisterPhoneStateListener() {
        LogUtil.debug(TAG, "unregisterPhoneStateListener is invoke");
        TelephonyManager telephonyManager = (TelephonyManager)mContext.getSystemService(
            Context.TELEPHONY_SERVICE);
        if (mPhoneState != null && telephonyManager != null) {
            telephonyManager.listen(mPhoneState, PhoneStateListener.LISTEN_NONE);
            mPhoneState = null;
            telephonyManager = null;
        }
    }

    private class PhoneState extends PhoneStateListener {
        @Override
        public void onCallStateChanged(int state, String incomingNumber) {
            ResourceConst.AppState appState = ResourceConst.AppState.APP_OFF;

            if (mResourceListener != null) {
                mResourceListener.onPhoneCallStateChanged(state);
            } else {
                LogUtil.info(TAG, "ResourceListener is null");
            }
            switch (state) {
                case TelephonyManager.CALL_STATE_RINGING:
                case TelephonyManager.CALL_STATE_OFFHOOK:
                    appState = ResourceConst.AppState.APP_ON;
                    break;
                case TelephonyManager.CALL_STATE_IDLE:
                    appState = ResourceConst.AppState.APP_OFF;
                    break;
                default:
                    break;
            }

            /**
             * Notify the phone call state to CarPlay.
             */
            LogUtil.info(TAG, "TelephonyManager onCallStateChanged"
                + " appState: " + appState);
            appStateChangedTo(ResourceConst.AppType.NATIVE_PHONE, appState, -1);

        }
    }

    private void storeLastMainActivity(String packageName) {
        LogUtil.debug(TAG, "storeLastMainActivity --- packageName: "
            + packageName);

        if (NATIVE_LAUNCHER_ACTIVITY.equals(packageName)) {
            mLastNativeMainActivityType = NATIVE_MAIN_ACTIVITY_TYPE_LAUNCHER;
        } else if (NATIVE_MEDIA_ACTIVITY.equals(packageName)) {
            mLastNativeMainActivityType = NATIVE_MAIN_ACTIVITY_TYPE_MEDIA;
        } else if (NATIVE_PHONE_ACTIVITY.equals(packageName)) {
            mLastNativeMainActivityType = NATIVE_MAIN_ACTIVITY_TYPE_PHONE;
        } else if (NATIVE_VEHICLE_ACTIVITY.equals(packageName)) {
            mLastNativeMainActivityType = NATIVE_MAIN_ACTIVITY_TYPE_VEHICLE;
        } else if (NATIVE_APPDRAWER_ACTIVITY.equals(packageName)) {
            mLastNativeMainActivityType = NATIVE_MAIN_ACTIVITY_TYPE_APPDRAWER;
        } else if (NATIVE_CLIMATE_ACTIVITY.equals(packageName)) {
            mLastNativeMainActivityType = NATIVE_MAIN_ACTIVITY_TYPE_CLIMATE;
        } else if (NATIVE_NAVI_ACTIVITY.equals(packageName)) {
            mLastNativeMainActivityType = NATIVE_MAIN_ACTIVITY_TYPE_NAVI;
        } else if (NATIVE_PERSONALACCOUNT_ACTIVITY.equals(packageName)) {
            mLastNativeMainActivityType = NATIVE_MAIN_ACTIVITY_TYPE_PERSONAL_ACCOUNT;
        } else if (NATIVE_BACKCAMERA_ACTIVITY.equals(packageName)) {
            // The highest priority scene, will not be interrupted,
            // no need to restore, so no need to store.
        } else {
            // for other view, like profiles/notification/compress.
            // back to phone manager.
            mLastNativeMainActivityType = NATIVE_MAIN_ACTIVITY_TYPE_PHONE;
        }
    }


    private void launchLastMainActivity() {
        LogUtil.debug(TAG, "launchLastMainActivity --- mLastNativeMainActivityType: "
            + mLastNativeMainActivityType);

        String nativeMainActivityPackage = null;

        switch (mLastNativeMainActivityType) {
            case NATIVE_MAIN_ACTIVITY_TYPE_LAUNCHER: {
                nativeMainActivityPackage = NATIVE_LAUNCHER_ACTIVITY;
                break;
            }
            case NATIVE_MAIN_ACTIVITY_TYPE_MEDIA: {
                nativeMainActivityPackage = NATIVE_MEDIA_ACTIVITY;
                break;
            }
            case NATIVE_MAIN_ACTIVITY_TYPE_PHONE: {
                nativeMainActivityPackage = NATIVE_PHONE_ACTIVITY;
                break;
            }
            case NATIVE_MAIN_ACTIVITY_TYPE_VEHICLE: {
                nativeMainActivityPackage = NATIVE_VEHICLE_ACTIVITY;
                break;
            }
            case NATIVE_MAIN_ACTIVITY_TYPE_APPDRAWER: {
                nativeMainActivityPackage = NATIVE_APPDRAWER_ACTIVITY;
                break;
            }
            case NATIVE_MAIN_ACTIVITY_TYPE_CLIMATE: {
                nativeMainActivityPackage = NATIVE_CLIMATE_ACTIVITY;
                break;
            }
            case NATIVE_MAIN_ACTIVITY_TYPE_NAVI: {
                nativeMainActivityPackage = NATIVE_NAVI_ACTIVITY;
                break;
            }
            case NATIVE_MAIN_ACTIVITY_TYPE_PERSONAL_ACCOUNT: {
                nativeMainActivityPackage = NATIVE_PERSONALACCOUNT_ACTIVITY;
                break;
            }
            default: {
                // for other view, like profiles/notification/compress.
                // back to phone manager.
                nativeMainActivityPackage = NATIVE_PHONE_ACTIVITY;
            }
        }

        if (nativeMainActivityPackage == NATIVE_PHONE_ACTIVITY) {
            // for device manager, indicate tab position.
            Bundle bundle = new Bundle();
            bundle.putInt(BUNDLE_TAB_POSITION, PHONE_ITEM_POSITION);
            Intent phoneIntent = new Intent(NATIVE_PHONE_ACTIVITY);
            phoneIntent.putExtra(EXTRA_MEDIA, bundle);
            sendBroadcastIntent(phoneIntent, bundle);
        }

        Intent activityIntent = mContext.getPackageManager()
            .getLaunchIntentForPackage(nativeMainActivityPackage);
        try {
            mContext.startActivity(activityIntent);
        } catch (ActivityNotFoundException exception) {
            LogUtil.warning(TAG, "startActivity ActivityNotFound");
        }

    }

    /**
     * Launch Phone Activity.
     */
    public void launchPhoneActivity() {
        LogUtil.debug(TAG, "launchPhoneActivity --- ");
        // for device manager, indicate tab position.
        Bundle bundle = new Bundle();
        bundle.putInt(BUNDLE_TAB_POSITION, PHONE_ITEM_POSITION);
        Intent phoneIntent = new Intent(NATIVE_PHONE_ACTIVITY);
        phoneIntent.putExtra(EXTRA_MEDIA, bundle);
        sendBroadcastIntent(phoneIntent, bundle);

        Intent activityIntent = mContext.getPackageManager()
            .getLaunchIntentForPackage(NATIVE_PHONE_ACTIVITY);
        try {
            mContext.startActivity(activityIntent);
        } catch (ActivityNotFoundException exception) {
            LogUtil.warning(TAG, "startActivity ActivityNotFound");
        }

    }

    /**
     * Send broadcast intent.
     */
    private void sendBroadcastIntent(Intent implicitIntent, Bundle bundle) {
        // Retrieve all Receivers that can match the given intent
        PackageManager pm = mContext.getPackageManager();
        List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(implicitIntent, 0);
        if (resolveInfoList == null || resolveInfoList.size() == 0) {
            LogUtil.info(TAG, "sendBroadcastIntent failed");
        } else {
            for (ResolveInfo resolveInfo : resolveInfoList) {
                Intent explicitIntent = new Intent();
                ComponentName componentName = new
                       ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                       resolveInfo.activityInfo.name);
                explicitIntent.setComponent(componentName);
                mContext.sendBroadcast(explicitIntent);
            }
        }
    }

    /**
     * Called by projection application to request screen focus.
     *
     * @param requestType  VIDEOFOCUS_REQUEST_PROJECTED; VIDEOFOCUS_REQUEST_NATIVE.
     * @return ResourceConst.VideoFocusReqResult
     */
    public synchronized ResourceConst.VideoFocusReqResult requestVideoFocus(
                ResourceConst.VideoFocusRequest requestType) {
        LogUtil.debug(TAG, "requestVideoFocus --- requestType: " + requestType);
        ResourceConst.VideoFocusReqResult result = ResourceConst
                    .VideoFocusReqResult.VIDEOFOCUS_REQUEST_GRANTED;
        switch (requestType) {
            case VIDEOFOCUS_REQUEST_PROJECTED:
                // TODO: Check current screen status later
                if (mCameraRearState) {
                    LogUtil.debug(TAG, "requestVideoFocus --- Rear Camera state is on");
                    return ResourceConst
                            .VideoFocusReqResult.VIDEOFOCUS_REQUEST_FAILED;
                }
                showProjectionScreen(true, mScreenWidth, mScreenHeight);
                break;
            case VIDEOFOCUS_REQUEST_NATIVE:
                break;
            case VIDEOFOCUS_REQUEST_NATIVE_FOR_CP:
                // CACDF-30671, for cp 500ms issue.
                mResourceListener.resetTagReturnNative();
                launchLastMainActivity();
                return result;
            default:
                result = ResourceConst.VideoFocusReqResult
                            .VIDEOFOCUS_REQUEST_FAILED;
                break;
        }
        if (mResourceListener != null) {
            mResourceListener.onVideoFocusStatusChanged(
                    requestType.ordinal());
        }
        return result;
    }

    /**
     * Called by CarPlay to notify system current CarPlay state.
     *
     * @param appType  phone, siri, navigation.
     * @param appState  active, none.
     * @param appValue  speech, recognizing, none.
     * @return int 0,failed; 1, success.
     */
    public int appChangedNotify(int appType, int appState, int appValue) {
        return 0;
    }

    /**
     * Called by linkcontroller to change vehicle power mode.
     *
     * @param powerMode  power mode.
     */
    public void vehiclePowerModeChanged(boolean powerMode) {
        LogUtil.debug(TAG, "vehiclePowerModeChanged mIsSleepOrStandby = " + powerMode);

        synchronized (mIsSleepOrStandbyLock) {
            mIsSleepOrStandby = powerMode;
        }

        if (powerMode) {
            mIsPowerOffConfirm = false;
            mIsSwitchDeviceConfirm = false;
        }

        vehiclePowerModeChangedTo(powerMode);
    }

    /**
     * To judge if in ign off mode.
     *
     * @return boolean 1,ign off; 0, ign on.
     */
    public boolean getSleepOrStandyMode() {
        boolean mode = false;

        synchronized (mIsSleepOrStandbyLock) {
            mode = mIsSleepOrStandby;
        }

        return mode;
    }

    /**
     * Show screen of projection application.
     *
     * @param isProjectionApp  flag of which app start ShowProjection.
     * @param width  width of projection screen.
     * @param height  height of projection screen.
     */
    public void showProjectionScreen(boolean isProjectionApp, int width, int height) {
        LogUtil.debug(TAG, "showProjectionScreen ------ isProjectionApp: " + isProjectionApp
                + ", width: " + width + ", height: " + height);

        ComponentName componentName = new ComponentName(
            DeviceMirrorConst.APPLICATION_PACKAGE_NAME,
            DeviceMirrorConst.APPLICATION_CLASS_NAME);
        Intent intent = new Intent();
        intent.setComponent(componentName);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.putExtra(PROJECTION_APPLICATION_KEY, isProjectionApp);
        Bundle bundle = new Bundle();
        bundle.putInt(SCREEN_WIDTH_KEY, width);
        bundle.putInt(SCREEN_HEIGHT_KEY, height);
        intent.putExtras(bundle);
        mContext.startActivity(intent);
    }

    /**
     * Show screen of CarLife projection application.
     *
     * @param isProjectionApp  flag of which app start ShowProjection.
     */
    public void showCarLifeProjectionScreen(boolean isProjectionApp) {
        LogUtil.debug(TAG, "showCarLifeProjectionScreen ------ isProjectionApp: " + isProjectionApp);
        String topActivityName = getTopStackInfos();
        LogUtil.debug(TAG, "showCarLifeProjectionScreen: " + topActivityName);
        if ((!TextUtils.isEmpty(topActivityName)) && topActivityName.equals(HMI_ACTIVITY_NAME)) {
            return;
        }

        ComponentName componentName = new ComponentName(
            DeviceMirrorConst.APPLICATION_PACKAGE_NAME,
            DeviceMirrorConst.APPLICATION_CLASS_NAME);
        Intent intent = new Intent();
        intent.setComponent(componentName);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.putExtra(PROJECTION_APPLICATION_KEY, isProjectionApp);
        mContext.startActivity(intent);
    }

    /**
     * Actively make top activity changed when CarPlay already show.
     */
    public void makeTopActivityChanged() {
        String topScreen = new String(PROJECTION_ACTIVITY_NAME);

        LogUtil.debug(TAG, "make top: " + topScreen);
        LogUtil.debug(TAG, "make cur: " + mCurTopScreen);
        if (NATIVE_BACKCAMERA_ACTIVITY.equals(topScreen)
            || NATIVE_AOSP_USB_RESOLVER_ACTIVITY.equals(topScreen)
            || NATIVE_ALLGO_MTPDEVICE_MTPUSBHANDLER_ACTIVITY.equals(topScreen)
            || NATIVE_QUALCOMM_LOCATION_XT_ACTIVITY.equals(topScreen)
            || mCurTopScreen.equals(topScreen)) {
            LogUtil.debug(TAG, "Ignore backcamere/usbresolver/allgomtp/same/xtactivity activity change,"
                + " there is special event");
            return;
        }

        mLastTopScreen = mCurTopScreen;
        mCurTopScreen = topScreen;

        LogUtil.debug(TAG, "make new last: " + mLastTopScreen);
        LogUtil.debug(TAG, "make new cur: " + mCurTopScreen);

        ResourceConst.ScreenPriorityId screenPriorityId
            = getScreenPriorityId(mCurTopScreen);

        synchronized (mLock) {
            if (mResourceChangeNotifyList != null && mResourceChangeNotifyList.size() > 0) {
                for (int i = mResourceChangeNotifyList.size() - 1; i >= 0; i--) {
                    mResourceChangeNotifyList.get(i)
                        .screenFocusChangedTo(screenPriorityId, false);
                }
            }
        }
    }

    /**
     * Set the flag to start check screen changed.
     *
     * @param isStartCheck true: start.
     */
    public void setStartCheckScreenChange(boolean isStartCheck) {
        LogUtil.debug(TAG, "setStartCheckScreenChange isStartCheck: " + isStartCheck
            + " mIsScreenChanged:" + mIsScreenChanged);
        mIsScreenChanged = false;
        mIsNativeBeforePower = false;
        mIsStartCheck = isStartCheck;
    }

    /**
     * get the flag of screen changed.
     *
     */
    public boolean getScreenChangeState() {
        return mIsScreenChanged;
    }

    /**
     * check is the natvie phone activity.
     *
     */
    private boolean isPhoneActivity(String topScreen) {
        LogUtil.debug(TAG, "isPhoneActivity: " + topScreen);
        boolean ret = false;
        if (topScreen != null && (topScreen.equals(NATIVE_PHONE_MAIN_ACTIVITY)
            || topScreen.equals(NATIVE_PHONE_FAVORITE_ADD_ACTIVITY)
            || topScreen.equals(NATIVE_PHONE_ACTIVITY)
            || topScreen.equals(PROJECTION_ACTIVITY_NAME))) {
            ret = true;
        }
        return ret;
    }

    /**
     * check is the projection activity.
     *
     */
    private boolean isNotProjectionActivity(String screen) {
        LogUtil.debug(TAG, "isNotProjectionActivity: " + screen);
        boolean ret = false;
        if (screen != null
            && !screen.equals(PROJECTION_ACTIVITY_NAME)) {
            ret = true;
        }
        return ret;
    }

    /**
     * check if the ui is changed.
     *
     */
    private void processUiChanged(String topScreen) {
        boolean isTopPhoneActiviy = isPhoneActivity(topScreen);
        boolean isCurTopPhoneActivity = isPhoneActivity(mCurTopScreen);
        LogUtil.debug(TAG, "process mIsStartCheck: " + mIsStartCheck
            + " mIsScreenChanged:" + mIsScreenChanged
            + " isTopPhoneActiviy:" + isTopPhoneActiviy
            + " mIsNativeBeforePower:" + mIsNativeBeforePower
            + " isCurTopPhoneActivity:" + isCurTopPhoneActivity);
        if (topScreen != null
            && mCurTopScreen != null
            && mIsStartCheck
            && !mCurTopScreen.equals(topScreen)) {
            if (!isTopPhoneActiviy && isCurTopPhoneActivity && mIsNativeBeforePower) {
                LogUtil.debug(TAG, "processUiChanged, reset mIsNativeBeforePower:" + mIsNativeBeforePower);
                mIsNativeBeforePower = false;
            }
            if (!isTopPhoneActiviy && !mIsNativeBeforePower) {
                mIsScreenChanged = true;
                mIsStartCheck = false;
                mIsNativeBeforePower = false;
                synchronized (mResourceChangeNotifyList) {
                    if (mResourceChangeNotifyList != null && mResourceChangeNotifyList.size() > 0) {
                        for (int i = mResourceChangeNotifyList.size() - 1; i >= 0; i--) {
                            mResourceChangeNotifyList.get(i)
                                .uiScreenChanged(true);
                        }
                    }
                }
            }
        }
    }

    /**
     * process top activity changed.
     */
    public void processTopActivityChanged(String topScreen) {
        LogUtil.debug(TAG, "process top: " + topScreen);
        LogUtil.debug(TAG, "process cur:" + mCurTopScreen);
        processUiChanged(topScreen);

        if (mCurTopScreen != null
            && topScreen != null
            && NATIVE_BACKCAMERA_ACTIVITY.equals(topScreen)
            && PROJECTION_ACTIVITY_NAME.equals(mCurTopScreen)) {
            LogUtil.debug(TAG, "process projection is show before camera ");
            mIsShowBeforeCameraRear = true;
        } else if (mIsShowBeforeCameraRear) {
            LogUtil.debug(TAG, "process reset ShowBeforeCameraRear state");
            mIsShowBeforeCameraRear = false;
        }
        if (NATIVE_BACKCAMERA_ACTIVITY.equals(topScreen)
            || NATIVE_AOSP_USB_RESOLVER_ACTIVITY.equals(topScreen)
            || NATIVE_ALLGO_MTPDEVICE_MTPUSBHANDLER_ACTIVITY.equals(topScreen)
            || NATIVE_QUALCOMM_LOCATION_XT_ACTIVITY.equals(topScreen)
            || (mCurTopScreen != null && mCurTopScreen.equals(topScreen))) {
            LogUtil.debug(TAG, "Ignore backcamere/usbresolver/allgomtp/same/xtactivity activity change,"
                 + " there is special event");

            // CACDF-60855.
            // if (NATIVE_BACKCAMERA_ACTIVITY.equals(topScreen)) {
            //     mLastTopScreen = NATIVE_BACKCAMERA_ACTIVITY;
            // }
            return;
        }

        // CACDF-60855.
        // For Compass, for cp showing -> backcamere on -> backcamera off -> cp showing case,
        // after cp showing, when user touch other HU icon, the following ignore will work.
        // letting to cp take cannot sent to iPhone.
        // The following ignore was added in CACDF-21286(2019-7-30).
        // At the timing, showprojection wll be released when screen teardown in borrow never.
        // After backcamera off, the previous native view will shown short time, so it needed.
        // But in CACDF-21599(2019-8-1), showprojection will be not released when screen teardown
        // in borrow never.
        // so, the ignore is not needed.
        // And,the ignore will let to last user mode not right.
        // for example, cp/aap showing -> disconnect -> backcamere on/off
        // -> change to HU other view -> connected again.
        // if (NATIVE_BACKCAMERA_ACTIVITY.equals(mLastTopScreen)) {
        //     LogUtil.debug(TAG, "Ignore the normal activity change after backcamera");
        //     mLastTopScreen = mCurTopScreen;
        //     mCurTopScreen = topScreen;
        //     return;
        // }

        /// Change AA last mode for CACAQ-5608
        if (mCurTopScreen != null && topScreen != null) {
            if (!mCurTopScreen.equals(PROJECTION_ACTIVITY_NAME)
                && !topScreen.equals(PROJECTION_ACTIVITY_NAME)
                && !mCurTopScreen.equals(DeviceMirrorConst.DEFAULT_SCREEN_NAME)) {
                SharedPreferences sharedPreferences = mContext
                        .getSharedPreferences(RESOURCE_MANAGER, Context.MODE_PRIVATE);
                boolean isShowing =
                    sharedPreferences.getBoolean(PROJECTION_SHOW_KEY, false);
                LogUtil.debug(TAG, "Set last mode false when activity changed: " + isShowing);
                if (isShowing) {
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putBoolean(PROJECTION_SHOW_KEY, false);
                    editor.commit();
                }
            }
        }

        mLastTopScreen = mCurTopScreen;
        mCurTopScreen = topScreen;

        LogUtil.debug(TAG, "process new last: " + mLastTopScreen);
        LogUtil.debug(TAG, "process new cur: " + mCurTopScreen);

        ResourceConst.ScreenPriorityId screenPriorityId
            = getScreenPriorityId(mCurTopScreen);

        synchronized (mLock) {
            if (mResourceChangeNotifyList != null && mResourceChangeNotifyList.size() > 0) {
                for (int i = mResourceChangeNotifyList.size() - 1; i >= 0; i--) {
                    mResourceChangeNotifyList.get(i)
                        .screenFocusChangedTo(screenPriorityId, false);
                }
            }
        }
    }

    /**
     * notify top activity changed.
     */
    public void notifyTopActivityChanged(String runningPackageName) {
        // Add for CACDF-30564
        if (!runningPackageName.equals(mCurTopScreen)
            && !PROJECTION_ACTIVITY_NAME.equals(runningPackageName)
            && !PROJECTION_ACTIVITY_NAME.equals(mCurTopScreen)) {
            // Add for CACDF-68676
            LogUtil.debug(TAG, "IProcessObserver currId:" + getCurPopupId());
            if (runningPackageName.equals(NATIVE_BACKCAMERA_ACTIVITY)) {
                LogUtil.debug(TAG, "Don't need to cancel popup during back camera");
            } else {
                removePopupWindow(getCurPopupId());
            }
        }

        // CACDF-30671, for cp 500ms issue.
        if (!PROJECTION_ACTIVITY_NAME.equals(runningPackageName)) {
            storeLastMainActivity(runningPackageName);
        }

        processTopActivityChanged(runningPackageName);
    }

    /**
     * Implementation of new IProcessObserver.Stub() to listen task stack changes from
     * ActivityManagerService.
     *
     */
    private IProcessObserver mProcessObserver = new IProcessObserver.Stub() {
        @Override
        public void onForegroundActivitiesChanged(int pid, int uid, boolean foregroundActivities) {
            String runningPackageName = getAllStackInfos();
            LogUtil.debug(TAG, "IProcessObserver - foregroundActivities: " + foregroundActivities
                        + ", runningPackageName: " + runningPackageName);

            // CACDF-82583 this issue is reproducible with climate widget added to launcher.
            // In this situation, DMM doesn't recv launcher activity changed by IProcessObserver.
            // So only use onTaskStackChanged to identify launcher activity changed.
            // CACDF-80819 DMM identify IProcessObserver slowly when HU screen switch from
            // carplay screen to appdraw acticity by touching appdraw menu button. So we also
            // identify appdrawer activity changed only by onTaskStackChanged.
            if (runningPackageName != null) {
                if (runningPackageName.equals(NATIVE_LAUNCHER_ACTIVITY)
                    || runningPackageName.equals(NATIVE_APPDRAWER_ACTIVITY)) {
                    return;
                }
            }

            notifyTopActivityChanged(runningPackageName);
        }

        @Override
        public void onProcessDied(int pid, int uid) throws RemoteException {
        }

        @Override
        public void onForegroundServicesChanged(int pid, int uid, int serviceTypes){ //todo
        }
    };

    private String getPackageNameByPid(int pid) {
        final ActivityManager manager =
            (ActivityManager) mContext.getSystemService(Context.ACTIVITY_SERVICE);
        if (manager != null) {
            for (ActivityManager.RunningAppProcessInfo processInfo : manager.getRunningAppProcesses()) {
                if (processInfo.pid == pid) {
                    return processInfo.processName;
                }
            }
        }
        return null;
    }

    /**
     * Returns the top running task.
     */
    private String getAllStackInfos() {
        List<StackInfo> stackInfos;
        IActivityManager actMgr = ActivityManager.getService();
        try {
            stackInfos = actMgr.getAllStackInfos();
            LogUtil.info(TAG, "getAllStackInfos : " + stackInfos);
        } catch (RemoteException ex) {
            return null;
        }
        return stackInfos.get(0).topActivity.getPackageName();
    }

    /**
     * Returns if is projection activity show.
     */
    public boolean isProjectionActivity() {
        return mIsProjectionActivity;
    }

    /**
     * Implementation of {@link android.app.ITaskStackListener} to listen task stack changes from
     * ActivityManagerService.
     * This simply passes callbacks to listeners through {@link H}.
     * */
    private android.app.TaskStackListener mTaskStackListener = new android.app.TaskStackListener() {

        @Override
        public void onTaskStackChanged() throws RemoteException {

            String topActivityName = getTopActivityName();
            LogUtil.debug(TAG, "onTaskStackChanged topActivityName : " + topActivityName);
            if (topActivityName.equals(PROJECTION_ACTIVITY_NAME)) {
                mIsProjectionActivity = true;
            } else {
                mIsProjectionActivity = false;
            }
            if (topActivityName.equals(NATIVE_STATUSBAR_NOTIFICATION_ACTIVITY)) {
                processTopActivityChanged(topActivityName);
                return;
            }

            String runningPackageName = getAllStackInfos();
            LogUtil.debug(TAG, "onTaskStackChanged runningPackageName: " + runningPackageName);

            // CACDF-82583 this issue is reproducible with climate widget added to launcher.
            // In this situation, DMM doesn't recv launcher activity changed by IProcessObserver.
            // So only use onTaskStackChanged to identify launcher activity changed.
            // CACDF-80819 DMM identify IProcessObserver slowly when HU screen switch from
            // carplay screen to appdraw acticity by touching appdraw menu button. So we also
            // identify appdrawer activity changed only by onTaskStackChanged.
            if (runningPackageName != null) {
                if (runningPackageName.equals(NATIVE_LAUNCHER_ACTIVITY)
                    || runningPackageName.equals(NATIVE_APPDRAWER_ACTIVITY)) {
                    notifyTopActivityChanged(runningPackageName);
                }
            }
        }

        // @Override
        // public void onActivityPinned(String packageName, int userId, int taskId)
        //         throws RemoteException {
        // }

        @Override
        public void onActivityUnpinned() throws RemoteException {
        }

        @Override
        public void onPinnedActivityRestartAttempt(boolean clearedTask)
                throws RemoteException {
        }

        @Override
        public void onPinnedStackAnimationStarted() throws RemoteException {
        }

        @Override
        public void onPinnedStackAnimationEnded() throws RemoteException {
        }

        @Override
        public void onActivityForcedResizable(String packageName, int taskId, int reason)
                throws RemoteException {
        }

        @Override
        public void onActivityDismissingDockedStack() throws RemoteException {
        }

        @Override
        public void onActivityLaunchOnSecondaryDisplayFailed() throws RemoteException {
        }

        @Override
        public void onTaskProfileLocked(int taskId, int userId) {
        }

        @Override
        public void onTaskSnapshotChanged(int taskId, TaskSnapshot snapshot)
                throws RemoteException {
            //LogUtil.debug(TAG, "TaskStackListener ------ onTaskSnapshotChanged");
        }
    };

    /**
     * Returns the top running task.
     */
    private ActivityManager.RunningTaskInfo getRunningTask() {
        // Note: The set of running tasks from the system is ordered by recency
        ActivityManager activityManager =
            (ActivityManager) mContext.getSystemService(Context.ACTIVITY_SERVICE);
        if (activityManager != null) {
            List<ActivityManager.RunningTaskInfo> tasks = activityManager.getRunningTasks(MAX_TASK_NUM);
            if (tasks != null && !tasks.isEmpty()) {
                // Find the first task in a valid stack, we ignore everything from the Recents and PiP
                // stacks
                for (int i = 0; i < tasks.size(); i++) {
                    ActivityManager.RunningTaskInfo task = tasks.get(i);
                    int activityType = task.configuration.windowConfiguration.getActivityType();
                    int windowingMode = task.configuration.windowConfiguration.getWindowingMode();
                    if (activityType != WindowConfiguration.ACTIVITY_TYPE_RECENTS
                        && windowingMode != WindowConfiguration.WINDOWING_MODE_PINNED) {
                        return task;
                    }
                }
            }
        }
        return null;
    }

    /**
     * Returns the top Activity name.
     */
    public String getTopActivityName() {
        LogUtil.debug(TAG, "getTopActivityName");
        ActivityManager.RunningTaskInfo task = getRunningTask();
        if (task != null) {
            ComponentName topActivity = task.topActivity;
            LogUtil.debug(TAG, "getTopActivityName topActivity.getClassName() = " + topActivity.getClassName());
            return topActivity.getClassName();
        }
        return DeviceMirrorConst.DEFAULT_SCREEN_NAME;
    }

    /**
     * Returns the top running task.
     */
    public String getTopStackInfos() {
        List<StackInfo> stackInfos;
        IActivityManager actMgr = ActivityManager.getService();
        try {
            stackInfos = actMgr.getAllStackInfos();
            LogUtil.info(TAG, "getTopStackInfos : " + stackInfos);
        } catch (RemoteException ex) {
            return null;
        }
        return stackInfos.get(0).topActivity.getClassName();
    }

    /**
     * The method of regist ResourceListener.
     *
     * @param resourceListener ResourceListener object.
     */
    public void registResourceListener(ResourceListener resourceListener) {
        mResourceListener = resourceListener;
    }

    /**
     * Set value of projection screen showing flag.
     *
     */
    public void setShowingFlag(boolean isShowing) {
        LogUtil.debug(TAG, "setShowingFlag --- isShowing: " + isShowing);
        mIsShowing = isShowing;
    }

    /**
     *  Get value of projection screen showing flag.
     * @return True : Projection screen ,false:native screen
     */
    public boolean getShowingFlag() {
        return mIsShowing;
    }

    /**
     * get user operation popup flag.
     * @return True : user operation popup, false : not user operation popup.
     */
    public boolean isUserOperation() {
        return mIsUserOperation;
    }

    /**
     * Set last video mode.
     *
     */
    public void setLastVideoMode(boolean forceTrue) {
        LogUtil.debug(TAG, "setLastVideoMode --- mIsShowing: " + mIsShowing
            + " forceTrue: " + forceTrue);
        if (mLinkDevice == null || mLinkDevice.isCarPlayMode()) {
            LogUtil.debug(TAG, "CarPlay will set last video mode by itself.");
            return;
        }

        SharedPreferences sharedPreferences = mContext
                .getSharedPreferences(RESOURCE_MANAGER, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(PROJECTION_SHOW_KEY, (mIsShowing || forceTrue));
        editor.commit();
    }

    /**
     * Get last video mode.
     *
     * @return last video mode.
     */
    public ResourceConst.LastVideoMode getLastVideoMode() {
        SharedPreferences sharedPreferences = mContext
                .getSharedPreferences(RESOURCE_MANAGER, Context.MODE_PRIVATE);
        boolean isShowing =
                sharedPreferences.getBoolean(PROJECTION_SHOW_KEY, false);
        LogUtil.debug(TAG, "getLastVideoMode --- isShowing: " + isShowing);
        LogUtil.debug(TAG, "getLastVideoMode mCameraRearState:" + mCameraRearState);
        if (isShowing && !mCameraRearState) {
            return ResourceConst.LastVideoMode.PROJECTION_MODE;
        } else {
            return ResourceConst.LastVideoMode.NATIVE_MODE;
        }
    }

    /**
     * Set link device.
     *
     * @param linkDevice  current link device.
     */
    public void setLinkDevice(DeviceMirrorDevice linkDevice) {
        LogUtil.debug(TAG, "setLinkDevice --- linkDevice: " + linkDevice);
        mLinkDevice = linkDevice;
    }

    /**
     * Set popup data.
     *
     * @param popupData  data of popup.
     */
    public void setPopupData(PopupData popupData) {
        mPopupData = popupData;
        int pairCode = popupData.getBtPairCode();
        LogUtil.debug(TAG, "setPopupData --- pairCode: " + pairCode);
        mBtPairCode = Integer.toString(pairCode);
        /**
         * The SSP pass code should be 6 digits.
         */
        if (mBtPairCode.length() < SSP_PASS_CODE_LENGTH) {
            String sspFormat = SSP_PAIR_FORMAT_STRING + SSP_PASS_CODE_LENGTH
                        + SSP_PAIR_FORMAT_SPACE;
            String sspPairCodeValue = String.format(Locale.US, sspFormat, mBtPairCode);
            mBtPairCode = sspPairCodeValue.replace(SINGLE_SPACE, SSP_ZERO_VALUE);
        }

        mBtDeviceName = popupData.getBtDeviceName();
        LogUtil.debug(TAG, "setBtDeviceName --- deviceName: " + mBtDeviceName);
    }

    /**
     * Set projection screen specifications.
     *
     * @param width  width of projection screen.
     * @param height  height of projection screen.
     */
    public void setScreenSpec(int width, int height) {
        LogUtil.debug(TAG, "setScreenSpec --- width: " + width
            + ", height: " + height);
        mScreenWidth = width;
        mScreenHeight = height;
    }

    /**
     * The method of regist ResourceListener.
     *
     * @param pkgName activity name of current screen.
     * @return Priority Id of current screen.
     */
    private ResourceConst.ScreenPriorityId getScreenPriorityId(String screenName) {
        LogUtil.debug(TAG, "getScreenPriorityId --- screenName: " + screenName);
        ResourceConst.ScreenPriorityId screenPriorityId = ResourceConst
                    .ScreenPriorityId.PRIORITY_LEVEL_DEFAULT;
        LogUtil.debug(TAG, "getScreenPriorityId --- screen: " + screenName);

        switch (screenName) {
            case NATIVE_MEDIA_ACTIVITY:
                LogUtil.debug(TAG, "getScreenPriorityId --- NATIVE_MEDIA_ACTIVITY");
                screenPriorityId = ResourceConst.ScreenPriorityId
                            .PRIORITY_LEVEL_ONE;
                break;
            case NATIVE_NORMAL_ACTIVITY:
                LogUtil.debug(TAG, "getScreenPriorityId --- NATIVE_NORMAL_ACTIVITY");
                screenPriorityId = ResourceConst.ScreenPriorityId
                            .PRIORITY_LEVEL_TWO;
                break;
            case NATIVE_LAUNCHER_ACTIVITY:
                LogUtil.debug(TAG, "getScreenPriorityId --- NATIVE_LAUNCHER_ACTIVITY");
                screenPriorityId = ResourceConst.ScreenPriorityId
                            .PRIORITY_LEVEL_THREE;
                break;
            case NATIVE_PHONE_CALL:
                screenPriorityId = ResourceConst.ScreenPriorityId.PRIORITY_LEVEL_DEFAULT;
                break;
            case NATIVE_VEHICLE_ACTIVITY:
                LogUtil.debug(TAG, "getScreenPriorityId --- NATIVE_VEHICLE_ACTIVITY");
                screenPriorityId = ResourceConst.ScreenPriorityId.PRIORITY_LEVEL_FOUR;
                break;
            case PROJECTION_ACTIVITY_NAME:
            case REAR_CAMERA_ACTIVITY:
                LogUtil.debug(TAG, "getScreenPriorityId --- PRIORITY_LEVEL_MAX");
                screenPriorityId = ResourceConst.ScreenPriorityId.PRIORITY_LEVEL_MAX;
                break;
            /**
             * The native app drawer activity summarize name.
             * CACDF-36205.
             * touch app and device icon screenPriorityId are same issue.
             * touch app icon,change PriorityId = PRIORITY_LEVEL_FIVE
             */
            case NATIVE_APPDRAWER_ACTIVITY:
                LogUtil.debug(TAG, "getScreenPriorityId --- PRIORITY_LEVEL_FIVE");
                screenPriorityId = ResourceConst.ScreenPriorityId.PRIORITY_LEVEL_FIVE;
                break;
            case NATIVE_PERSONALACCOUNT_ACTIVITY:
                LogUtil.debug(TAG, "getScreenPriorityId --- PRIORITY_LEVEL_SEVEN");
                screenPriorityId = ResourceConst.ScreenPriorityId.PRIORITY_LEVEL_SEVEN;
                break;
            case NATIVE_SYSTEMUI_NAME:
                LogUtil.debug(TAG, "getScreenPriorityId --- PRIORITY_LEVEL_EIGHT");
                screenPriorityId = ResourceConst.ScreenPriorityId.PRIORITY_LEVEL_EIGHT;
                break;
            case NATIVE_COMPASS_NAME:
                LogUtil.debug(TAG, "getScreenPriorityId --- PRIORITY_LEVEL_NINE");
                screenPriorityId = ResourceConst.ScreenPriorityId.PRIORITY_LEVEL_NINE;
                break;
            case NATIVE_CLIMATE_ACTIVITY:
                LogUtil.debug(TAG, "getScreenPriorityId --- PRIORITY_LEVEL_ELEVEN");
                screenPriorityId = ResourceConst.ScreenPriorityId.PRIORITY_LEVEL_ELEVEN;
                break;
            case NATIVE_NAVI_ACTIVITY:
                LogUtil.debug(TAG, "getScreenPriorityId --- PRIORITY_LEVEL_TWELEV");
                screenPriorityId = ResourceConst.ScreenPriorityId.PRIORITY_LEVEL_TWELEV;
                break;
            // CACDF-112449 Do not clear last user mode in case of Ecall
            case NATIVE_ECALL_ACTIVITY:
                LogUtil.debug(TAG, "getScreenPriorityId --- PRIORITY_LEVEL_THIRTEEN");
                screenPriorityId = ResourceConst.ScreenPriorityId.PRIORITY_LEVEL_THIRTEEN;
                break;
            default:
                LogUtil.debug(TAG, "getScreenPriorityId --- PRIORITY_LEVEL_CUSTOMIZE");
                screenPriorityId = ResourceConst.ScreenPriorityId
                            .PRIORITY_LEVEL_CUSTOMIZE;
                break;
        }
        return screenPriorityId;
    }

    /**
     * Init native media screen list.
     *
     */
    private void initNativeMediaScreenList() {
        mNativeMediaScreenList.add(
            "com.mitsubishielectric.ahu.app.media.MediaMainActivity");
    }

    /**
     * Init native normal screen list.
     *
     */
    private void initNativeNormalScreenList() {
        mNativeNormalScreenList.add(
            "com.mitsubishielectric.ahu.app.phone.PhoneMainActivity");
        mNativeNormalScreenList.add(
            "com.mitsubishielectric.ahu.app.vehicle.VehicleMainActivity");
        mNativeNormalScreenList.add(
            "com.mitsubishielectric.ahu.appdrawer.MainActivity");
        mNativeNormalScreenList.add(
            "com.mea.meaa.settings.Settings");
        mNativeNormalScreenList.add(
            "com.android.settings.Settings");
        mNativeNormalScreenList.add(
            "com.mea.meaa.example.testmediaapplication.MainActivity");
        mNativeNormalScreenList.add(
            "com.android.calendar.AllInOneActivity");
        mNativeNormalScreenList.add(
            "com.mitsubishielectric.ahu.launcherforexamples.MainActivity");
    }

    /**
     * Init native normal screen list.
     *
     */
    private void initNativeScreenList() {
        mNativeScreenList.add(
            "com.mitsubishielectric.ahu.launcher.presentation.Launcher");
        mNativeScreenList.add(
            "com.mitsubishielectric.ahu.app.media.MediaMainActivity");
        mNativeScreenList.add(
            "com.mitsubishielectric.ahu.app.phone.PhoneMainActivity");
        mNativeScreenList.add(
            "com.mitsubishielectric.ahu.app.vehicle.VehicleMainActivity");
        mNativeScreenList.add(
            "com.mitsubishielectric.ahu.appdrawer.MainActivity");
    }

    /**
     * Notify vehicle power mode to cp module.
     * @param powerMode current vehicle power mode.
     */
    private void vehiclePowerModeChangedTo(boolean powerMode) {
        LogUtil.info(TAG, "vehiclePowerModeChangedTo --- powerMode: " + powerMode);
        synchronized (mLock) {
            if (mResourceChangeNotifyList != null && mResourceChangeNotifyList.size() > 0) {
                for (int i = mResourceChangeNotifyList.size() - 1; i >= 0; i--) {
                    mResourceChangeNotifyList.get(i)
                            .vehiclePowerModeChangedTo(powerMode);
                }
            }
        }
    }

    /**
     * Notify projection application screen status has been changed.
     * @param screenStatus current screen status.
     */
    private void screenStatusChangedTo(ResourceConst.ScreenStatus screenStatus) {
        LogUtil.info(TAG, "screenStatusChangedTo --- screenStatus: " + screenStatus);
        if (mIsSleepOrStandby) {
            // CACDF-30091.
            // During cool start and str start.
            // DMM should ignore the external event before received FULL/BENCH state.
            LogUtil.info(TAG, "onAvailabilityChange ScreenOff, ignore external event before ign on");
            return;
        }
        synchronized (mLock) {
            if (mResourceChangeNotifyList != null && mResourceChangeNotifyList.size() > 0) {
                for (int i = mResourceChangeNotifyList.size() - 1; i >= 0; i--) {
                    mResourceChangeNotifyList.get(i)
                            .screenStatusChangedTo(screenStatus);
                }
            }
        }
    }

    /**
     * Notify projection application power off confirm status has been changed.
     * @param status current power off confirm status.
     */
    private void powerOffConfirmStatusChangedTo(ResourceConst.PowerOffConfirmStatus status) {
        LogUtil.info(TAG, "powerOffConfrmStatusChangedTo --- status: " + status);
        synchronized (mLock) {
            if (mResourceChangeNotifyList != null && mResourceChangeNotifyList.size() > 0) {
                for (int i = mResourceChangeNotifyList.size() - 1; i >= 0; i--) {
                    mResourceChangeNotifyList.get(i)
                        .powerOffConfirmChangedTo(status);
                }
            }
        }
    }

    /**
     * Notify projection application power status has been changed.
     * @param powerStatus current screen status.
     */
    private void powerStatusChangedTo(ResourceConst.PowerStatus powerStatus) {
        LogUtil.info(TAG, "powerStatusChangedTo --- powerStatus: " + powerStatus);

        if (getSleepOrStandyMode()) {
            LogUtil.info(TAG, "Vehicle already sleep or standby");
            return;
        }

        synchronized (mLock) {
            if (mResourceChangeNotifyList != null && mResourceChangeNotifyList.size() > 0) {
                for (int i = mResourceChangeNotifyList.size() - 1; i >= 0; i--) {
                    mResourceChangeNotifyList.get(i)
                        .powerStatusChangedTo(powerStatus);
                }
            }
        }
    }

    /**
     * Notify the app's state of HU to CarPlay.
     * @param appType phone, siri, navigation, rear camera.
     * @param appState HU, device, none.
     * @param appValue speech, recognizing, none.
     */
    public void appStateChangedTo(ResourceConst.AppType appType,
            ResourceConst.AppState appState, int appValue) {
        synchronized (mLock) {
            if (mResourceChangeNotifyList != null && mResourceChangeNotifyList.size() > 0) {
                for (int i = mResourceChangeNotifyList.size() - 1; i >= 0; i--) {
                    mResourceChangeNotifyList.get(i)
                            .appStateChangedTo(appType, appState, appValue);
                }
            }
        }
    }

    /**
     * Implementation of ExtPopupNotificationListener.
     */
    private ExtPopupNotificationListener mExtPopupListener = new ExtPopupNotificationListener() {

        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            // Implement the procedure when popup state change notification is received.
            LogUtil.info(TAG, "onStateChanged --- displayStatus: " + displayStatus
                            + ", extInfo: " + extInfo
                            + ", receiptNumber: " + receiptNumber
                            + ", mSecandaryPopupId: " + mSecandaryPopupId);
            mDisplayStatus = displayStatus;
            if ((mDisplayStatus == PopupConstants.DISPLAY_STATUS_SHOW)
                && mCancelPopupFlag) {
                mCancelPopupFlag = false;
                LogUtil.info(TAG, "onStateChanged --- mDisplayStatus: "
                    + mDisplayStatus + " mCancelPopupFlag: "
                    + mCancelPopupFlag);
                cancelCurrentPopupWindow();
            }
            if (mSecandaryPopupId == receiptNumber && displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                if (mResourceListener != null) {
                    if (extInfo == PopupConstants.DISPOSE_EXPIRED) {
                        mResourceListener.onPopupButtonClick(
                            SECANDARY_POPUP_TYPE, SECANDARY_POPUP_TIMEOUT, null);
                        mSecandaryPopupId = -1;
                    } else if (extInfo == PopupConstants.DISPOSE_TOUCH_OUTSIDE) {
                        Timer timer = new Timer();
                        TimerTask task = new TimerTask() {
                            @Override
                            public void run() {
                                mResourceListener.onPopupButtonClick(
                                    SECANDARY_POPUP_TYPE, SECANDARY_TOUCH_OUTSIDE, null);
                                mSecandaryPopupId = -1;
                            }
                        };
                        timer.schedule(task, MENU_BAR_CLICK_TIMER_DELAY);
                    }
                }
            }
        }

        @Override
        public PopupListItemViewInfo onListViewGetView(int position,
                int receiptNumber, int resourceId) {
            //TODO: Do not need this callback now.
            return null;
        }

        @Override
        public void onSeekBarProgressChanged(int progress,
                int receiptNumber, int resourceId) {
            //TODO: Do not need this callback now.
        }
    };

    /**
     * Implementation of IPopupObserver.
     */
    private IPopupObserver mIPopupObserver = new IPopupObserver.Stub() {
        @Override
        public void onChange(PopupStatus popupStatus) throws RemoteException {
            // Implement the procedure when popup display change notification is received.
            int priorityId = -1;
            Rect popupRect = null;
            int popupSize = 0;
            if (popupStatus != null) {
                priorityId = popupStatus.getShowPriority();
                popupRect = popupStatus.getRect();
                mIsUserOperation = popupStatus.isUserOperation();
                LogUtil.debug(TAG, "IPopupObserver --- mIsUserOperation: " + mIsUserOperation);
            }
            LogUtil.debug(TAG, "IPopupObserver --- priorityId: " + priorityId);

            if (popupRect != null) {
                popupSize = popupStatus.getRect().width() * popupStatus.getRect().height();
            }
            LogUtil.debug(TAG, "IPopupObserver --- size: " + popupSize);

            ResourceConst.ScreenPriorityId screenPriorityId;
            if (priorityId < 0 || priorityId > ResourceConst
                    .ScreenPriorityId.values().length) {
                screenPriorityId = ResourceConst
                        .ScreenPriorityId.PRIORITY_LEVEL_DEFAULT;
            } else {
                screenPriorityId = ResourceConst
                        .ScreenPriorityId.values()[priorityId];
            }

            LogUtil.debug(TAG, "IPopupObserver --- ScreenPriorityIdd: " + screenPriorityId);
            if (screenPriorityId == ResourceConst.ScreenPriorityId.PRIORITY_LEVEL_SIX) {
                mIsPowerOffConfirm = true;
                powerOffConfirmStatusChangedTo(ResourceConst.PowerOffConfirmStatus.STATUS_ON);
                return;
            } else if (screenPriorityId != ResourceConst.ScreenPriorityId.PRIORITY_LEVEL_SIX) {
                if (mIsPowerOffConfirm) {
                    powerOffConfirmStatusChangedTo(ResourceConst.PowerOffConfirmStatus.STATUS_OFF);
                }
                mIsPowerOffConfirm = false;
            }

            if (popupSize >= SWITCH_DEVICE_CONFIRM_POPUP_SIZE) {
                mIsSwitchDeviceConfirm = true;
                powerOffConfirmStatusChangedTo(ResourceConst.PowerOffConfirmStatus.STATUS_ON);
                return;
            } else {
                if (mIsSwitchDeviceConfirm) {
                    powerOffConfirmStatusChangedTo(ResourceConst.PowerOffConfirmStatus.STATUS_OFF);
                }
                mIsSwitchDeviceConfirm = false;
            }

        }
    };

    /**
     * set value of could show flag.
     *
     */
    public void setCouldShowPopupFlag(boolean isCouldShowPopup) {
        LogUtil.debug(TAG, "setCouldShowPopupFlag isCouldShowPopup: "
            + isCouldShowPopup);
        mIsCouldShowPopup = isCouldShowPopup;
    }

    /**
     *  Get value of could show flag.
     * @return True : could show,false:could not show
     */
    public boolean getCouldShowPopupFlag() {
        return mIsCouldShowPopup;
    }

    /**
     * Show popup of CP frx.
     *
     * @return receiptNumber popup window id.
     */
    public int showCpFrxPopup() {
        if (mPopupManager == null) {
            LogUtil.info(TAG, "showCpFrxPopup---mPopupManager is null return");
            return -1;
        }
        removePopupWindow(getCurPopupId());
        int popupId = -1 ;
        ResId resId = new ResId();
        List<Intent> intentList = new ArrayList<Intent>();
        final ExtPopupReqInfo popup = new ExtPopupReqInfo();

        // CACDF-87079 check the vehicle model whether is ToroMca,
        // For ToroMca, it is 10.1 inch portrait device. we need to modify the xml of
        // the corresponding popup to match the requestment of portrait screen.
        if (checkVehicleModelScreenSize()) {
            resId.setLayoutId(getResLayoutId(mContext, POPUP_LAYOUT_ONE_BUTTON_VERTICAL_SCREEN));
        } else {
            resId.setLayoutId(getResLayoutId(mContext, POPUP_LAYOUT_ONE_BUTTON));
        }
        resId.setMsgId(getResControlId(mContext, POPUP_ONE_BUTTON_MESSAGE));
        resId.setMsgStrId(POPUP_CP_FRX);
        resId.setMsgStr(mContext.getString(hmi.common.resources.R.string.smartprojection_textview_popup_cp_frx));
        resId.setButtonOneId(getResControlId(mContext, POPUP_ONE_BUTTON_BUTTON));
        resId.setCloseButtonId(getResControlId(mContext, POPUP_NO_BUTTON_CLOSE_BUTTON));
        RemoteViews views = createPopupView(resId, intentList, View.GONE);
        popup.setShowPriority(POPUP_PRIORITY_DEFAULT)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setContent(views)
                .setDisplayTime(PopupConstants.DISPLAY_TIME_MIN)
                .setDisplayPosition(null, false)
                .setUserOperation(true);
        try {
            popupId = mPopupManager.show(popup, mExtPopupListener);
            mPopupManager.registerIntent(intentList, popupId);
            saveCurPopupId(popupId);
            LogUtil.info(TAG,"showCpFrxPopup popupId :" + popupId);
        } catch (RemoteException ex) {
            ex.printStackTrace();
        } catch (IllegalArgumentException ex) {
            ex.printStackTrace();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return popupId;
    }

    /**
     * Show popup of projection application.
     *
     * @param linkDevice current device.
     * @return receiptNumber popup window id.
     */
    public synchronized int showPopupWindow(DeviceMirrorDevice linkDevice) {
        LogUtil.info(TAG, "showPopupWindow --- linkDevice: " + linkDevice);
        if (mPopupManager == null) {
            LogUtil.info(TAG, "showPopupWindow ---mPopupManager is null return");
            return -1;
        }
        removePopupWindow(getCurPopupId());
        if (linkDevice == null) {
            return -1;
        }
        int linkStatus = linkDevice.getStatus();
        int mode = linkDevice.getCurrentMode();
        int receiptNumber = -1;
        ResId resId = new ResId();
        List<Intent> intentList = new ArrayList<Intent>();
        ExtPopupReqInfo popup = new ExtPopupReqInfo();

        boolean needShowPopup = false;

        if (mode == DeviceMirrorConst.DeviceMirrorMode
            .DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
            LogUtil.info(TAG, "Don't show any popup during CP");
            return -1;
        }
        if (linkStatus == DeviceMirrorConst.DeviceMirrorStatus
                    .LINK_STATUS_AAP_FRX.ordinal()) {
            if (mode == DeviceMirrorConst.DeviceMirrorMode
                            .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
                if (checkVehicleModelScreenSize()) {
                    resId.setLayoutId(getResLayoutId(mContext, POPUP_LAYOUT_ONE_BUTTON_VERTICAL_SCREEN));
                } else {
                    resId.setLayoutId(getResLayoutId(mContext, POPUP_LAYOUT_ONE_BUTTON));
                }
                resId.setMsgId(getResControlId(mContext, POPUP_ONE_BUTTON_MESSAGE));
                resId.setMsgStrId(POPUP_AAP_FRX);
                resId.setMsgStr(mContext.getString(
                    hmi.common.resources.R.string.smartprojection_textview_popup_aa_frx));
                resId.setButtonOneId(getResControlId(mContext, POPUP_ONE_BUTTON_BUTTON));
                resId.setCloseButtonId(getResControlId(mContext, POPUP_NO_BUTTON_CLOSE_BUTTON));
                RemoteViews views = createPopupView(resId, intentList, View.GONE);
                popup.setShowPriority(POPUP_PRIORITY_DEFAULT)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                    .setContent(views)
                    .setDisplayTime(PopupConstants.DISPLAY_TIME_MIN)
                    .setDisplayPosition(null, false)
                    .setUserOperation(true);
                needShowPopup = true;
            }
        } else if (linkStatus == DeviceMirrorConst.DeviceMirrorStatus
                    .LINK_STATUS_ACTIVATING.ordinal()) {
            /*
            if (mode == DeviceMirrorConst.DeviceMirrorMode
                            .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
                resId.setMsgStrId(POPUP_AAP_LOADING);
            } else if (mode == DeviceMirrorConst.DeviceMirrorMode
                            .DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
                resId.setMsgStrId(POPUP_CP_LOADING);
            } else {
                LogUtil.info(TAG, "Unknown mode, so not show Popup!");
                return -1;
            }
            resId.setLayoutId(getResLayoutId(mContext, POPUP_LAYOUT_NO_BUTTON));
            resId.setMsgId(getResControlId(mContext, POPUP_NO_BUTTON_MESSAGE));
            resId.setCloseButtonId(getResControlId(mContext, POPUP_NO_BUTTON_CLOSE_BUTTON));
            RemoteViews views = createPopupView(resId, intentList, View.GONE);
            popup.setShowPriority(POPUP_PRIORITY_DEFAULT)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setContent(views)
                .setDisplayTime(PopupConstants.DISPLAY_TIME_MIN)
                .setDisplayPosition(null, true)
                .setUserOperation(false);
            needShowPopup = true;
            */
        } else if (linkStatus == DeviceMirrorConst.DeviceMirrorStatus
                    .LINK_STATUS_CONNECT_FAILED.ordinal()) {
            //TODO: Show connect failed information.
            boolean couldShow = getCouldShowPopupFlag();
            LogUtil.info(TAG, "showPopupWindow connect failed couldShow: " + couldShow);
            if (linkDevice.getErrorCode() == DeviceMirrorConst.LinkErrorCode
                    .ERROR_USER_SELECT_DISCONNECT.ordinal()) {
                // CACAQ-10416
                LogUtil.info(TAG, "showPopupWindow do not show user select: "
                    + linkDevice.getErrorCode());
                couldShow = false;
            } else if (linkDevice.getErrorCode() == DeviceMirrorConst.LinkErrorCode
                    .ERROR_AUTHENTICATION_FAILURE_CERT_NOT_YET_VALID.ordinal()) {
                LogUtil.info(TAG, "showPopupWindow special ErrorCode need show: "
                    + linkDevice.getErrorCode());
                couldShow = true;
            }
            if (couldShow) {
                if (mode == DeviceMirrorConst.DeviceMirrorMode
                                .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
                    if (linkDevice.getErrorCode() == DeviceMirrorConst.LinkErrorCode
                            .ERROR_USER_SELECT_DISCONNECT.ordinal()) {
                        resId.setMsgStrId(POPUP_AAP_CONNECT_FAILURE);
                        resId.setMsgStr(mContext.getString(
                                hmi.common.resources.R.string.smartprojection_textview_popup_aa_connect_failure));
                    } else if (linkDevice.getErrorCode() == DeviceMirrorConst.LinkErrorCode
                            .ERROR_AUTHENTICATION_FAILURE_CERT_NOT_YET_VALID.ordinal()) {
                        resId.setMsgStrId(POPUP_AAP_CONNECT_SSL_FAILURE);
                        resId.setMsgStr(mContext.getString(
                                hmi.common.resources.R.string.smartprojection_textview_popup_aa_connect_ssl_failure));
                        resId.setTitleId(getResControlId(mContext, POPUP_ONE_BUTTON_TITLE));
                        resId.setTitleStrId(POPUP_AAP_CONNECT_SSL_FAILURE_TITTLE);
                        resId.setTitleStr(mContext.getString(
                            hmi.common.resources.R.string
                                .smartprojection_textview_popup_aa_connect_ssl_failure_tittle));
                    } else {
                        resId.setMsgStrId(POPUP_AAP_CONNECT_FAILURE);
                        resId.setMsgStr(mContext.getString(
                                hmi.common.resources.R.string.smartprojection_textview_popup_aa_connect_failure));
                    }
                } else if (mode == DeviceMirrorConst.DeviceMirrorMode
                                .DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
                    resId.setMsgStrId(POPUP_CP_CONNECT_FAILURE);
                    // resId.setMsgStr(mContext.getString(
                    //         hmi.common.resources.R.string.smartprojection_textview_popup_cp_connect_failure));
                } else if (mode == DeviceMirrorConst.DeviceMirrorMode
                                .DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
                    resId.setMsgStrId(POPUP_CL_CONNECT_FAILURE);
                    // resId.setMsgStr(mContext.getString(
                    //         hmi.common.resources.R.string.smartprojection_textview_popup_cl_connect_failure));
                } else {
                    LogUtil.info(TAG, "Unknown mode, so not show Popup!");
                    return -1;
                }
                if (checkVehicleModelScreenSize()) {
                    resId.setLayoutId(getResLayoutId(mContext, POPUP_LAYOUT_ONE_BUTTON_VERTICAL_SCREEN));
                } else {
                    resId.setLayoutId(getResLayoutId(mContext, POPUP_LAYOUT_ONE_BUTTON));
                }
                resId.setMsgId(getResControlId(mContext, POPUP_ONE_BUTTON_MESSAGE));
                resId.setButtonOneId(getResControlId(mContext, POPUP_ONE_BUTTON_BUTTON));
                resId.setCloseButtonId(getResControlId(mContext, POPUP_NO_BUTTON_CLOSE_BUTTON));
                RemoteViews views = createPopupView(resId, intentList, View.GONE);
                popup.setShowPriority(POPUP_PRIORITY_DEFAULT)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                    .setContent(views)
                    .setDisplayTime(PopupConstants.DISPLAY_TIME_MIN)
                    .setDisplayPosition(null, false)
                    .setUserOperation(true);
                needShowPopup = true;
            }
        } else if (linkStatus == DeviceMirrorConst.DeviceMirrorStatus
                    .LINK_STATUS_CONNECT_ERROR.ordinal()) {
            //TODO: Show connect error information.
            boolean couldShow = getCouldShowPopupFlag();
            LogUtil.info(TAG, "Skip showPopupWindow connect error couldShow: " + couldShow);
            /*
            if (couldShow) {
                if (mode == DeviceMirrorConst.DeviceMirrorMode
                                .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
                    resId.setMsgStrId(POPUP_AAP_TIME_OUT);
                } else if (mode == DeviceMirrorConst.DeviceMirrorMode
                                .DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
                    resId.setMsgStrId(POPUP_CP_TIME_OUT);
                } else if (mode == DeviceMirrorConst.DeviceMirrorMode
                               .DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
                    resId.setMsgStrId(POPUP_CL_TIME_OUT);
                } else {
                    LogUtil.info(TAG, "Unknown mode, so not show Popup!");
                    return -1;
                }
                resId.setLayoutId(getResLayoutId(mContext, POPUP_LAYOUT_ONE_BUTTON));
                resId.setMsgId(getResControlId(mContext, POPUP_ONE_BUTTON_MESSAGE));
                resId.setButtonOneId(getResControlId(mContext, POPUP_ONE_BUTTON_BUTTON));
                resId.setCloseButtonId(getResControlId(mContext, POPUP_NO_BUTTON_CLOSE_BUTTON));
                RemoteViews views = createPopupView(resId, intentList, View.GONE);
                popup.setShowPriority(POPUP_PRIORITY_DEFAULT)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                    .setContent(views)
                    .setDisplayTime(PopupConstants.DISPLAY_TIME_MIN)
                    .setDisplayPosition(null, false)
                    .setUserOperation(true);
                needShowPopup = true;
            }
            */
        }

        LogUtil.info(TAG, "showPopupWindow --- intentList: "
                + intentList.size());
        try {
            LogUtil.info(TAG," needShowPopup:" + needShowPopup);
            if (needShowPopup) {
                receiptNumber = mPopupManager
                        .show(popup, mExtPopupListener);
                mPopupManager.registerIntent(intentList, receiptNumber);
                saveCurPopupId(receiptNumber);
            }
        } catch (RemoteException ex) {
            ex.printStackTrace();
        } catch (IllegalArgumentException ex) {
            ex.printStackTrace();
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        LogUtil.info(TAG, "showPopupWindow --- receiptNumber: "
                + receiptNumber);
        return receiptNumber;
    }

    /**
     * Show a blank popup, which has only 1dp size.
     */
    public synchronized int showBlankPopup() {
        if (mPopupManager == null) {
            LogUtil.info(TAG, "showBlankPopup ---mPopupManager is null return");
            return -1;
        }
        if (!PROJECTION_ACTIVITY_NAME.equals(mCurTopScreen)) {
            LogUtil.debug(TAG,"showBlankPopup don't show blank popup in native screen");
            return -1;
        }
        removePopupWindow(getCurPopupId());
        RemoteViews blankView = new RemoteViews(mPkgName,
            getResLayoutId(mContext, POPUP_LAYOUT_BLANK_VIEW));
        final ExtPopupReqInfo popup = new ExtPopupReqInfo();
        int popupId = -1;
        if (blankView != null && popup != null && mPopupManager != null) {
            popup.setShowPriority(POPUP_PRIORITY_BLANK_VIEW)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                    .setContent(blankView)
                    .setDisplayTime(PopupConstants.DISPLAY_TIME_MIN)
                    .setDisplayPosition(new Point(1, 1), false)
                    .setUserOperation(false);
            try {
                popupId = mPopupManager.show(popup, mExtPopupListener);
                saveCurPopupId(popupId);
                LogUtil.info(TAG,"showBlankPopup popupId :" + popupId);
            } catch (RemoteException ex) {
                ex.printStackTrace();
            } catch (IllegalArgumentException ex) {
                ex.printStackTrace();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        } else {
            LogUtil.warning(TAG, "showBlankPopup can't get resource: " + (mPopupManager != null));
        }
        return popupId;
    }

    /**
     * Show one button popup.
     * @return popId.
     */
    public synchronized int showOneButtonPopup(String msgResId, String msgStr) {
        if (mPopupManager == null) {
            LogUtil.info(TAG, "showOneButtonPopup---mPopupManager is null return");
            return -1;
        }
        removePopupWindow(getCurPopupId());
        int popupId = -1 ;
        ResId resId = new ResId();
        List<Intent> intentList = new ArrayList<Intent>();
        final ExtPopupReqInfo popup = new ExtPopupReqInfo();
        if (checkVehicleModelScreenSize()) {
            resId.setLayoutId(getResLayoutId(mContext, POPUP_LAYOUT_ONE_BUTTON_VERTICAL_SCREEN));
        } else {
            resId.setLayoutId(getResLayoutId(mContext, POPUP_LAYOUT_ONE_BUTTON));
        }
        resId.setMsgId(getResControlId(mContext, POPUP_ONE_BUTTON_MESSAGE));
        resId.setMsgStrId(msgResId);
        resId.setMsgStr(msgStr);
        resId.setButtonOneId(getResControlId(mContext, POPUP_ONE_BUTTON_BUTTON));
        resId.setCloseButtonId(getResControlId(mContext, POPUP_NO_BUTTON_CLOSE_BUTTON));
        RemoteViews views = createPopupView(resId, intentList, View.GONE);
        popup.setShowPriority(POPUP_PRIORITY_DEFAULT)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setContent(views)
                .setDisplayTime(PopupConstants.DISPLAY_TIME_MIN)
                .setDisplayPosition(null, false)
                .setUserOperation(true);
        try {
            popupId = mPopupManager.show(popup, mExtPopupListener);
            mPopupManager.registerIntent(intentList, popupId);
            saveCurPopupId(popupId);
            LogUtil.info(TAG,"showOneButtonPopup popupId :" + popupId + " msgResId:" + msgResId);
        } catch (RemoteException ex) {
            ex.printStackTrace();
        } catch (IllegalArgumentException ex) {
            ex.printStackTrace();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return popupId;
    }

    /**
     * Show request pair BT popup.
     * @return popId.
     */
    public synchronized int showReqPairBtPopup() {
        if (mPopupManager == null) {
            LogUtil.info(TAG, "showReqPairBtPopup ---mPopupManager is null return");
            return -1;
        }
        if (mContext == null) {
            LogUtil.info(TAG, "showReqPairBtPopup ---mContext is null return");
            return -1;
        }
        removePopupWindow(getCurPopupId());
        int popupId = -1 ;
        List<Intent> intentList = new ArrayList<Intent>();
        final ExtPopupReqInfo popup = new ExtPopupReqInfo();
        RemoteViews views = null;
        if (checkVehicleModelScreenSize()) {
            views = new RemoteViews(mPkgName, getResLayoutId(mContext, POPUP_LAYOUT_REQ_BT_PAIR_VERTICAL_SCREEN));
        } else {
            views = new RemoteViews(mPkgName, getResLayoutId(mContext, POPUP_LAYOUT_REQ_BT_PAIR));
        }
        //POPUP_REQ_BT_TITLE
        views.setCharSequence(getResControlId(mContext, POPUP_REQ_BT_TITLE), "setText",
            mContext.getString(hmi.common.resources.R.string.phone_textview_ssp_pairing_header_text));
        //POPUP_REQ_BT_DEVICE_NAME
        String deviceNmae = String.format(
            mContext.getString(hmi.common.resources.R.string.phone_textview_ssp_pairing_vehicle_device_name_label_text),
            mBtDeviceName);
        views.setCharSequence(getResControlId(mContext, POPUP_REQ_BT_DEVICE_NAME), "setText",
                deviceNmae);
        //POPUP_REQ_BT_PIN_CODE
        String pinCode = String.format(
            mContext.getString(hmi.common.resources.R.string.phone_textview_ssp_pairing_pin_text), mBtPairCode);
        views.setCharSequence(getResControlId(mContext, POPUP_REQ_BT_PIN_CODE), "setText",
                pinCode);
        //POPUP_REQ_BT_DETAIL
        views.setCharSequence(getResControlId(mContext, POPUP_REQ_BT_DETAIL), "setText",
                mContext.getString(hmi.common.resources.R.string.phone_confirm_display_pin_match));
        //BUTTON YES
        views.setCharSequence(getResControlId(mContext, POPUP_TWO_BUTTON_BUTTON_ONE), "setText",
            mContext.getString(hmi.common.resources.R.string.phone_button_ssp_pairing_yes));
        //BUTTON NO
        views.setCharSequence(getResControlId(mContext, POPUP_TWO_BUTTON_BUTTON_TWO), "setText",
            mContext.getString(hmi.common.resources.R.string.phone_button_ssp_pairing_no));

        int requestFlag = 0;
        Intent onClickIntent0 = mPopupManager.createIntent();
        onClickIntent0.putExtra(POPUP_TYPE_KEY, REQ_BT_PAIR_POPUP_TYPE);
        onClickIntent0.putExtra(POPUP_BUTTON_ID_KEY, REQ_BT_PAIR_POPUP_BUTTON_CLOSE);
        onClickIntent0.setAction(RECEIVER_CLICK_ACTION);
        PendingIntent onClickPendingIntent0 = PendingIntent.getBroadcast(mContext,
                        ++requestFlag, onClickIntent0, PendingIntent.FLAG_UPDATE_CURRENT);
        LogUtil.debug(TAG, "createPopupView --- onClickIntent0: " + onClickIntent0);

        Intent onClickIntent1 = mPopupManager.createIntent();
        onClickIntent1.putExtra(POPUP_TYPE_KEY, REQ_BT_PAIR_POPUP_TYPE);
        onClickIntent1.putExtra(POPUP_BUTTON_ID_KEY, REQ_BT_PAIR_POPUP_BUTTON_Y);
        onClickIntent1.setAction(RECEIVER_CLICK_ACTION);
        PendingIntent onClickPendingIntent1 = PendingIntent.getBroadcast(mContext,
                        ++requestFlag, onClickIntent1, PendingIntent.FLAG_UPDATE_CURRENT);
        LogUtil.debug(TAG, "createPopupView --- onClickIntent1: " + onClickIntent1);

        Intent onClickIntent2 = mPopupManager.createIntent();
        onClickIntent2.putExtra(POPUP_TYPE_KEY, REQ_BT_PAIR_POPUP_TYPE);
        onClickIntent2.putExtra(POPUP_BUTTON_ID_KEY, REQ_BT_PAIR_POPUP_BUTTON_N);
        onClickIntent2.setAction(RECEIVER_CLICK_ACTION);
        PendingIntent onClickPendingIntent2 = PendingIntent.getBroadcast(mContext,
                        ++requestFlag, onClickIntent2, PendingIntent.FLAG_UPDATE_CURRENT);
        LogUtil.debug(TAG, "createPopupView --- onClickIntent2: " + onClickIntent2);

        final int btnCloseId = getResControlId(mContext, POPUP_NO_BUTTON_CLOSE_BUTTON);
        if (btnCloseId != -1) {
            views.setOnClickPendingIntent(btnCloseId, onClickPendingIntent0);
            intentList.add(onClickIntent0);
        }

        final int btnOneId = getResControlId(mContext, POPUP_TWO_BUTTON_BUTTON_ONE);
        if (btnOneId != -1) {
            views.setOnClickPendingIntent(btnOneId, onClickPendingIntent1);
            intentList.add(onClickIntent1);
        }

        final int btnTwoId = getResControlId(mContext, POPUP_TWO_BUTTON_BUTTON_TWO);
        if (btnTwoId != -1) {
            views.setOnClickPendingIntent(btnTwoId, onClickPendingIntent2);
            intentList.add(onClickIntent2);
        }

        popup.setShowPriority(POPUP_PRIORITY_DEFAULT)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setContent(views)
                .setDisplayTime(PopupConstants.DISPLAY_TIME_MIN)
                .setDisplayPosition(null, false)
                .setUserOperation(true);
        try {
            popupId = mPopupManager.show(popup, mExtPopupListener);
            mPopupManager.registerIntent(intentList, popupId);
            saveCurPopupId(popupId);
            LogUtil.info(TAG,"showReqPairBtPopup popupId :" + popupId);
        } catch (RemoteException ex) {
            ex.printStackTrace();
        } catch (IllegalArgumentException ex) {
            ex.printStackTrace();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return popupId;
    }

    /**
     * Get res string.
     *
     * @param context current Context.
     * @param stringName string id name.
     *
     * @return int res String id.
     */
    private int getResStringId(Context context, String stringName) {
        LogUtil.debug(TAG, "getResString --- stringName: " + stringName);
        int stringId = context.getResources().getIdentifier(stringName, "string", mPkgName);
        LogUtil.debug(TAG, "getResString --- stringId: " + stringId);
        return stringId;
    }

    /**
     * Get res layout id.
     *
     * @param context current Context.
     * @param layoutName layout id name.
     *
     * @return int popup window layout id.
     */
    private int getResLayoutId(Context context, String layoutName) {
        LogUtil.debug(TAG, "getResLayout --- layoutName: " + layoutName);
        int layoutId = context.getResources().getIdentifier(layoutName, "layout", mPkgName);
        LogUtil.debug(TAG, "getResLayout --- layoutId: " + layoutId);
        return layoutId;
    }

    /**
     * Get res layout id.
     *
     * @param context current Context.
     * @param controlName control id name.
     *
     * @return int popup window control id.
     */
    private int getResControlId(Context context, String controlName) {
        LogUtil.debug(TAG, "getResControlId --- controlName: " + controlName);
        int controlId = context.getResources().getIdentifier(controlName, "id", mPkgName);
        LogUtil.debug(TAG, "getResControlId --- controlId: " + controlId);
        return controlId;
    }

    /**
     * Create remoteview for popup.
     *
     * @param resId resource id.
     * @param list intent list for button.
     * @param titleVisible title can be visible.
     *
     * @return RemoteViews popup window view.
     */
    private RemoteViews createPopupView(ResId resId, List<Intent> list, int titleVisible) {
        if (mPopupManager == null) {
            LogUtil.info(TAG, "createPopupView ---mPopupManager is null return");
            return null;
        }
        LogUtil.debug(TAG, "createPopupView --- resId: " + resId);
        if (resId == null || resId.getLayoutId() == -1) {
            LogUtil.info(TAG, "Can not get res ID, so return empty view");
            return null;
        }
        if (mContext == null) {
            LogUtil.info(TAG, "createPopupView ---mContext is null return");
            return null;
        }

        final int layoutId = resId.getLayoutId();
        final int titleId = resId.getTitleId();
        final int msgId = resId.getMsgId();
        final String titleStrId = resId.getTitleStrId();
        final String titleStr = resId.getTitleStr();
        final String msgStrId = resId.getMsgStrId();
        final String msgStr = resId.getMsgStr();
        final int btnCloseId = resId.getCloseButtonId();
        final int btnOneId = resId.getButtonOneId();
        final int btnTwoId = resId.getButtonTwoId();
        final String buttonOneStrId = resId.getButtonOneStrId();
        final String buttonTwoStrId = resId.getButtonTwoStrId();
        RemoteViews views = new RemoteViews(mPkgName, layoutId);

        if (titleId != -1) {
            views.setCharSequence(titleId, "setText",  titleStr);
            LogUtil.debug(TAG, "createPopupView title: " + titleStr);
            // views.setInt(titleId, "setVisibility", titleVisible);
        }

        if (msgId != -1) {
            views.setCharSequence(msgId, "setText", msgStr);
            LogUtil.debug(TAG, "createPopupView msg: " + msgStr);
        }

        /**
         * requestFlag is used to make a distinction between PendingIntents.
         * If PendingIntent has the same requestFlag, the intent has same action
         * and use FLAG_UPDATE_CURRENT, the second intent will replace the first
         * one in the PendingIntent.
         */
        int requestFlag = 0;
        int popupType = -1;
        if (POPUP_BT_MD_AUTH_FAILED.equals(msgStrId)) {
            popupType = BT_MD_AUTH_FAILED_POPUP_TYPE;
        } else if (POPUP_POOR_WIRELESS_NETWORK.equals(msgStrId)) {
            popupType = POOR_WIRELESS_CONNECT_POPUP_TYPE;
        }

        Intent onClickIntent0 = mPopupManager.createIntent();
        onClickIntent0.setAction(RECEIVER_CLICK_ACTION);
        onClickIntent0.putExtra(POPUP_TYPE_KEY, popupType);
        PendingIntent onClickPendingIntent0 = PendingIntent.getBroadcast(mContext,
                        ++requestFlag, onClickIntent0, PendingIntent.FLAG_UPDATE_CURRENT);
        LogUtil.debug(TAG, "createPopupView --- onClickIntent0: " + onClickIntent0);

        Intent onClickIntent1 = mPopupManager.createIntent();
        onClickIntent1.setAction(RECEIVER_CLICK_ACTION);
        onClickIntent1.putExtra(POPUP_TYPE_KEY, popupType);
        PendingIntent onClickPendingIntent1 = PendingIntent.getBroadcast(mContext,
                        ++requestFlag, onClickIntent1, PendingIntent.FLAG_UPDATE_CURRENT);
        LogUtil.debug(TAG, "createPopupView --- onClickIntent1: " + onClickIntent1);

        Intent onClickIntent2 = mPopupManager.createIntent();
        onClickIntent2.setAction(RECEIVER_CLICK_ACTION);
        onClickIntent2.putExtra(POPUP_TYPE_KEY, popupType);
        PendingIntent onClickPendingIntent2 = PendingIntent.getBroadcast(mContext,
                        ++requestFlag, onClickIntent2, PendingIntent.FLAG_UPDATE_CURRENT);
        LogUtil.debug(TAG, "createPopupView --- onClickIntent2: " + onClickIntent2);

        if (btnCloseId != -1) {
            views.setOnClickPendingIntent(btnCloseId, onClickPendingIntent0);
            list.add(onClickIntent0);
        }

        if (btnOneId != -1) {
            views.setOnClickPendingIntent(btnOneId, onClickPendingIntent1);
            list.add(onClickIntent1);

            if (btnTwoId != -1) {
                views.setCharSequence(btnOneId, "setText",
                    mContext.getString(hmi.common.resources.R.string.smartprojection_button_text_yes));
                LogUtil.debug(TAG, "createPopupView yes: "
                    + mContext.getString(hmi.common.resources.R.string.smartprojection_button_text_yes));
            } else {
                views.setCharSequence(btnOneId, "setText",
                    mContext.getString(hmi.common.resources.R.string.smartprojection_button_text_ok));
                LogUtil.debug(TAG, "createPopupView ok: "
                    + mContext.getString(hmi.common.resources.R.string.smartprojection_button_text_ok));
            }
        }

        if (btnTwoId != -1) {
            views.setOnClickPendingIntent(btnTwoId, onClickPendingIntent2);
            list.add(onClickIntent2);

            views.setCharSequence(btnTwoId, "setText",
                mContext.getString(hmi.common.resources.R.string.smartprojection_button_text_no));
            LogUtil.debug(TAG, "createPopupView no: "
                + mContext.getString(hmi.common.resources.R.string.smartprojection_button_text_no));
        }

        return views;
    }

    /**
     * Resource ID class.
     */
    private class ResId {
        private int mLayoutId = -1;
        private int mTitleId = -1;
        private int mMsgId = -1;
        private String mTitleStrId = "";
        private String mTitleStr = "";
        private String mMsgStrId = "";
        private String mMsgStr = "";
        private int mCloseButtonId = -1;
        private int mButtonOneId = -1;
        private int mButtonTwoId = -1;
        private String mButtonOneStrId = "";
        private String mButtonTwoStrId = "";

        /**
         * Constructor.
         */
        ResId() {
        }

        public void setLayoutId(int layoutId) {
            mLayoutId = layoutId;
        }

        public void setTitleId(int titleId) {
            mTitleId = titleId;
        }

        public void setTitleStr(String titleStr) {
            mTitleStr = titleStr;
        }

        public void setMsgId(int msgId) {
            mMsgId = msgId;
        }

        public void setMsgStr(String msgStr) {
            mMsgStr = msgStr;
        }

        public void setTitleStrId(String titleStrId) {
            mTitleStrId = titleStrId;
        }

        public void setMsgStrId(String msgStrId) {
            mMsgStrId = msgStrId;
        }

        public void setButtonOneId(int buttonOneId) {
            mButtonOneId = buttonOneId;
        }

        public void setButtonTwoId(int buttonTwoId) {
            mButtonTwoId = buttonTwoId;
        }

        public void setCloseButtonId(int closeButtonId) {
            mCloseButtonId = closeButtonId;
        }

        public void setButtonOneStrId(String strId) {
            mButtonOneStrId = strId;
        }

        public void setButtonTwoStrId(String strId) {
            mButtonTwoStrId = strId;
        }

        public int getLayoutId() {
            return mLayoutId;
        }

        public int getTitleId() {
            return mTitleId;
        }

        public int getMsgId() {
            return mMsgId;
        }

        public String getTitleStrId() {
            return mTitleStrId;
        }

        public String getTitleStr() {
            return mTitleStr;
        }

        public String getMsgStrId() {
            return mMsgStrId;
        }

        public String getMsgStr() {
            return mMsgStr;
        }

        public int getButtonOneId() {
            return mButtonOneId;
        }

        public int getButtonTwoId() {
            return mButtonTwoId;
        }

        public int getCloseButtonId() {
            return mCloseButtonId;
        }

        public String getButtonOneStrId() {
            return mButtonOneStrId;
        }

        public String getButtonTwoStrId() {
            return mButtonTwoStrId;
        }

        @Override
        public String toString() {
            return "ResId --- layoutId: " + mLayoutId + ", titleId: " + mTitleId
                + ", msgId: " + mMsgId + ", titleStrId: " + mTitleStrId
                + ", msgStrId: " + mMsgStrId + ", button1: " + mButtonOneId
                + ", button2: " + mButtonTwoId + ", mCloseButtonId: " + mCloseButtonId
                + ", mButtonOneStrId: " + mButtonOneStrId + ", mButtonTwoStrId: " + mButtonTwoStrId;
        }
    }

    /**
     *  Cancel popup of projection application.
     *
     * @param receiptNumber current popup window id.
     */
    public synchronized void cancelPopupWindow(int receiptNumber) {
        LogUtil.info(TAG, "cancelPopupWindow --- receiptNumber: "
                + receiptNumber);
        if (receiptNumber == -1 || receiptNumber != getCurPopupId()) {
            LogUtil.info(TAG, "The popup id has been canceled, so do nothing!");
        } else {
            removePopupWindow(receiptNumber);
        }
    }

    /**
     * Cancel current popup window.
     */
    public synchronized void cancelCurrentPopupWindow() {
        int currPopupId = getCurPopupId();
        LogUtil.info(TAG, "cancelCurrentPopupWindow --- currPopupId: " + currPopupId);
        if (currPopupId != -1) {
            if (mDisplayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
                removePopupWindow(currPopupId);
            } else {
                mCancelPopupFlag = true;
                LogUtil.info(TAG, "cancelCurrentPopupWindow --- mCancelPopupFlag: "
                    + mCancelPopupFlag);
            }
        }
    }

    /**
     *  Save current popup window id in SharedPreferences.
     *
     * @param receiptNumber current popup window id.
     */
    private void saveCurPopupId(int receiptNumber) {
        LogUtil.info(TAG, "saveCurPopupId --- receiptNumber: "
                + receiptNumber);
        SharedPreferences sharedPreferences = mContext
                .getSharedPreferences(RESOURCE_MANAGER, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt(CURRENT_POPUP_ID_KEY, receiptNumber);
        editor.commit();
    }

    /**
     *  Get current popup window id from SharedPreferences.
     *
     * @return int  current popup window id.
     */
    private int getCurPopupId() {
        SharedPreferences sharedPreferences = mContext
                .getSharedPreferences(RESOURCE_MANAGER, Context.MODE_PRIVATE);
        int receiptNumber = sharedPreferences.getInt(CURRENT_POPUP_ID_KEY, -1);
        LogUtil.info(TAG, "getCurPopupId --- receiptNumber: "
                + receiptNumber);
        return receiptNumber;
    }

    /**
     *  Remove popup of projection application.
     *
     * @param receiptNumber current popup window id.
     */
    private void removePopupWindow(int receiptNumber) {
        LogUtil.info(TAG, "removePopupWindow --- receiptNumber: "
                + receiptNumber);
        if (mPopupManager == null) {
            LogUtil.info(TAG, "removePopupWindow ---mPopupManager is null return");
            return;
        }
        if (receiptNumber != -1) {
            try {
                mPopupManager.cancel(receiptNumber, true);
            } catch (RemoteException ex) {
                ex.printStackTrace();
            }
            /**
             * If the popup window has been canceled, the receiptNumber will
             * be set '-1' and not call PopupManager to cancel again.
             */
            receiptNumber = -1;
            saveCurPopupId(receiptNumber);
        }
    }

    /**
     *  CarPlay Test Broadcast receiver.
     *  This is for CarPlay Screen Resource Debug.
     *  This code will be deleted later.
     */
    private final BroadcastReceiver mCpTestBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            LogUtil.debug(TAG, "mCpTestBroadcastReceiver --- intent: " + intent);

            int type = intent.getIntExtra("type", -1);
            LogUtil.info(TAG, "onReceive mBroadcastReceiver type: " + type);

            if (type == CP_RESOURCE_MANAGER_TEST_CAMERA_ON) {
                LogUtil.info(TAG, "onReceive mBroadcastReceiver test backcamera on");
                appStateChangedTo(ResourceConst.AppType
                    .REAR_CAMERA, ResourceConst.AppState.APP_ON, -1);
            } else if (type == CP_RESOURCE_MANAGER_TEST_CAMERA_OFF) {
                LogUtil.info(TAG, "onReceive mBroadcastReceiver test backcamera off");
                appStateChangedTo(ResourceConst.AppType
                    .REAR_CAMERA, ResourceConst.AppState.APP_OFF, -1);
            } else if (type == CP_RESOURCE_MANAGER_TEST_POWER_OFF) {
                LogUtil.info(TAG, "onReceive mBroadcastReceiver test power off");
                powerStatusChangedTo(ResourceConst.PowerStatus.STATUS_OFF);
            } else if (type == CP_RESOURCE_MANAGER_TEST_POWER_ON) {
                LogUtil.info(TAG, "onReceive mBroadcastReceiver test power on");
                powerStatusChangedTo(ResourceConst.PowerStatus.STATUS_ON);
            } else if (type == CP_RESOURCE_MANAGER_TEST_SCREEN_OFF) {
                LogUtil.info(TAG, "onReceive mBroadcastReceiver test screen off");
                screenStatusChangedTo(ResourceConst.ScreenStatus.STATUS_OFF);
            } else if (type == CP_RESOURCE_MANAGER_TEST_SCREEN_ON) {
                LogUtil.info(TAG, "onReceive mBroadcastReceiver test screen on");
                screenStatusChangedTo(ResourceConst.ScreenStatus.STATUS_ON);
            }
        }
    };

    /**
     *  Broadcast receiver.
     */
    private final BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            LogUtil.debug(TAG, "onReceive --- intent: " + intent);
            if (mPopupManager == null) {
                LogUtil.info(TAG, "onReceive ---mPopupManager is null return");
                return;
            }
            if (RECEIVER_CLICK_ACTION.equals(intent.getAction())) {
                int receiptNumber = mPopupManager.getReceiptNumber(intent);
                cancelPopupWindow(receiptNumber);

                int popupType = intent.getIntExtra(POPUP_TYPE_KEY, -1);
                int btnId = intent.getIntExtra(POPUP_BUTTON_ID_KEY, -1);
                LogUtil.debug(TAG, "onReceive --- popupType: " + popupType);
                LogUtil.debug(TAG, "onReceive --- btnId: " + btnId);
                if (mResourceListener != null) {
                    mResourceListener.onPopupButtonClick(popupType, btnId, mPopupData);
                    mSecandaryPopupId = -1;
                }
                mBtPairCode = DEFAULT_BT_PAIR_CODE;
                mBtDeviceName = DEFAULT_BT_DEVICE_NAME;
                mPopupData = null;
            }
        }
    };

    /**
     *  Unregister broadcast receivers.
     */
    private void unregisterReceivers() {
        LogUtil.debug(TAG, "unregisterReceivers");
        if (mContext != null) {
            if (mBroadcastReceiver != null) {
                mContext.unregisterReceiver(mBroadcastReceiver);
            }
            if (mCpTestBroadcastReceiver != null) {
                mContext.unregisterReceiver(mCpTestBroadcastReceiver);
            }
        }
    }

    /**
     * The phone call state changed event will be notified to IMS.
     */
    public void phoneCallStateChanged(ResourceConst.PhoneStatus phoneCallState) {
        LogUtil.debug(TAG, "phoneCallStateChanged phoneCallState:" + phoneCallState);
        if (mInfotainmentStateManagerService != null) {
            try {
                if (phoneCallState == ResourceConst.PhoneStatus.STATUS_ON) {
                    mInfotainmentStateManagerService.phoneCallStateChanged(EPhoneCallState.ACTIVE);
                } else {
                    mInfotainmentStateManagerService.phoneCallStateChanged(
                        EPhoneCallState.NOT_ACTIVE);
                }
            } catch (RemoteException ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * The phone display state changed event will be notified to IMS.
     */
    public void phoneDisplayStateChanged(ResourceConst.PhoneDisplayStatus phoneDisplayState) {
        LogUtil.debug(TAG, "PhoneDisplayStateChanged phoneDisplayState:" + phoneDisplayState
            + " mIsStartCheck:" + mIsStartCheck);
        if (mInfotainmentStateManagerService != null) {
            try {
                if (phoneDisplayState == ResourceConst.PhoneDisplayStatus.STATUS_ON) {
                    mInfotainmentStateManagerService.phoneDisplayStateChanged(
                        EPhoneDisplayState.SHOW);
                } else {
                    mInfotainmentStateManagerService.phoneDisplayStateChanged(
                        EPhoneDisplayState.HIDE);
                    mIsStartCheck = false;
                }
            } catch (RemoteException ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * Start home activity.
     */
    public void startHomeActivity() {
        LogUtil.debug(TAG, "startHomeActivity --- mLastTopScreen: " + mLastTopScreen);
        /**
         * If the last screen is media screen and it may
         * request audio focus, so Android Auto should go
         * home interface.
         * It is FCA requirement.
         */
        if (NATIVE_MEDIA_ACTIVITY.equals(mLastTopScreen)) {
            Intent homeIntent = new Intent(Intent.ACTION_MAIN);
            homeIntent.addCategory(Intent.CATEGORY_HOME);
            homeIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            mContext.startActivity(homeIntent);
        }
    }

    /**
     * Start CarPlay home activity.
     */
    public void startCarPlayHomeActivity() {
        /**
         * CACDF-159627 CarPlay screen is black after switching to Vehicle screen
         * When click the OK button in the pop-up window,
         * after the DisplayActivity is pulled up, start the timer when the show screen is displayed.
         *  After 4s, the current screen state will be judged.
         * If the state is abnormal, the screen will be jumped to the Home Screen.
         *
         */
        Intent homeIntent = new Intent(Intent.ACTION_MAIN);
        homeIntent.addCategory(Intent.CATEGORY_HOME);
        homeIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        mContext.startActivity(homeIntent);
    }

    /**
     * The siri display state changed event will be notified to IMS.
     */
    public void setDeviceMirroringRunning(boolean isRunning) {
        LogUtil.debug(TAG, "setDeviceMirroringRunning isRunning:" + isRunning);
        if (mInfotainmentStateManagerService != null) {
            try {
                mInfotainmentStateManagerService.setDeviceMirroringRunning(isRunning);
            } catch (RemoteException ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * Get the camera rear state.
     */
    public boolean isInCameraRear() {
        LogUtil.debug(TAG, "isInCameraRear mCameraRearState:" + mCameraRearState);
        return mCameraRearState;
    }

    /**
     * Get the screen off state.
     */
    public boolean isInScreenOff() {
        LogUtil.debug(TAG, "isInScreenOff mIsScreenOff:" + mIsScreenOff);
        return mIsScreenOff;
    }

    /**
     * Get the power off state.
     */
    public boolean isInPowerOff() {
        LogUtil.debug(TAG, "isInPowerOff mIsPowerOff:" + mIsPowerOff);
        return mIsPowerOff;
    }

    /**
     * Get string from CommonResourceManager.
     */
    public String getCommonString(String index) {
        LogUtil.debug(TAG, "getCommonString index:" + index);
        String messageStr = null;
        if (index != null && index.equals(IPC_NO_DEVICE_INDEX)) {
            messageStr =
                mContext.getString(hmi.common.resources.R.string.cluster_no_device_text);
        }
        return messageStr;
    }

    /**
     * Deinit.
     */
    public void deinit() {
        LogUtil.debug(TAG, "unbind service and unregisterReceiver");
        unBindImsService();
        unregisterReceivers();

        if (mPopupManager != null) {
            try {
                mPopupManager.removeObserver(mIPopupObserver);
            } catch (RemoteException ex) {
                ex.printStackTrace();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        if (mIam != null) {
            try {
                mIam.unregisterTaskStackListener(mTaskStackListener);
                mIam.unregisterProcessObserver(mProcessObserver);
            } catch (Exception exception) {
                LogUtil.warning(TAG, "Failed to call unregisterListener", exception);
            }
        }
    }

    /**
     * Show AA/CP secandary popup.
     *
     * @param currentMode current connect mode.
     * @return receiptNumber popup window id.
     */
    public int showSecandaryPopup(int currentMode, boolean hasHfpCap) {
        if (mPopupManager == null) {
            LogUtil.info(TAG, "showSecandaryPopup---mPopupManager is null return");
            return -1;
        }
        if (mContext == null) {
            LogUtil.info(TAG, "showSecandaryPopup ---mContext is null return");
            return -1;
        }
        LogUtil.info(TAG, "showSecandaryPopup---currentMode:" + currentMode + " hasHfpCap:" + hasHfpCap);
        removePopupWindow(getCurPopupId());
        int popupId = -1 ;
        List<Intent> intentList = new ArrayList<Intent>();
        String projectionText = STRING_EMPTY;
        String deviceManagerText = STRING_EMPTY;
        int projectionIcon = 0;
        RemoteViews views;
        if (!hasHfpCap) {
            views = new RemoteViews(mPkgName,
                    getResLayoutId(mContext, POPUP_LAYOUT_SECANDARY_WITHPOUTHFP));
        } else {
            views = new RemoteViews(mPkgName,
                    getResLayoutId(mContext, POPUP_LAYOUT_SECANDARY));
        }
        // set button text.
        deviceManagerText = mContext.getString(hmi.common.resources.R.string.vf_text_device_manager);
        views.setCharSequence(
            getResControlId(mContext, POPUP_SECANDARY_DEVICEMANAGER), "setText", deviceManagerText);

        projectionText = mContext.getString(
            hmi.common.resources.R.string.smartprojection_textview_popup_launch_uconnect_phone);
        views.setCharSequence(
            getResControlId(mContext, POPUP_SECANDARY_PROJECTION), "setText", projectionText);
        if (!hasHfpCap) {
            // set button image.
            LogUtil.debug(TAG, "showSecandaryPopup set phone button disabled");
            projectionIcon = mContext.getResources().getIdentifier("ic_phone_disabled_64",
                    "drawable", "hmi.common.resources");
            views.setImageViewResource(getResControlId(mContext, "source_popup_projection"), projectionIcon);
        }

        int requestFlag = 0;
        Intent onClickIntent0 = mPopupManager.createIntent();
        onClickIntent0.putExtra(POPUP_TYPE_KEY, SECANDARY_POPUP_TYPE);
        onClickIntent0.putExtra(POPUP_BUTTON_ID_KEY, SECANDARY_POPUP_DEVICEMANAGER_BUTTON);
        onClickIntent0.setAction(RECEIVER_CLICK_ACTION);
        PendingIntent onClickPendingIntent0 = PendingIntent.getBroadcast(mContext,
                        ++requestFlag, onClickIntent0, PendingIntent.FLAG_UPDATE_CURRENT);
        LogUtil.debug(TAG, "showSecandaryPopup --- onClickIntent0: " + onClickIntent0);

        Intent onClickIntent1 = mPopupManager.createIntent();
        onClickIntent1.putExtra(POPUP_TYPE_KEY, SECANDARY_POPUP_TYPE);
        onClickIntent1.putExtra(POPUP_BUTTON_ID_KEY, SECANDARY_POPUP_PHONE_BUTTON);
        onClickIntent1.setAction(RECEIVER_CLICK_ACTION);
        PendingIntent onClickPendingIntent1 = PendingIntent.getBroadcast(mContext,
                        ++requestFlag, onClickIntent1, PendingIntent.FLAG_UPDATE_CURRENT);
        LogUtil.debug(TAG, "showSecandaryPopup --- onClickIntent1: " + onClickIntent1);

        final int btnDeviceManagerId = getResControlId(mContext, POPUP_DEVICEMANAGER_BUTTON);
        if (btnDeviceManagerId != -1) {
            views.setOnClickPendingIntent(btnDeviceManagerId, onClickPendingIntent0);
            intentList.add(onClickIntent0);
        }

        final int btnProjectionId = getResControlId(mContext, POPUP_PROJECTION_BUTTON);
        if (btnProjectionId != -1) {
            views.setOnClickPendingIntent(btnProjectionId, onClickPendingIntent1);
            intentList.add(onClickIntent1);
        }

        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        reqInfo.setShowPriority(PROJECTION_SWITCH_NOTIFICATION_PRIORITY)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayTime(POPUP_TIMEOUT_VALUE)
                .setContent(views)
                .setUserOperation(true)
                .setCanceledOnTouchOutside(true);
        if (!hasHfpCap) {
            LogUtil.debug(TAG, "showSecandaryPopup set phone button invalid");
            int[] buttonIds = {btnProjectionId};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
        }

        Point point = new Point();
        WindowManager wm = (WindowManager) mContext.getSystemService(Context.WINDOW_SERVICE);
        Display display = wm.getDefaultDisplay();
        DisplayMetrics dm = new DisplayMetrics();
        display.getRealMetrics(dm);
        int screenHeight = dm.heightPixels;
        int screenWidth = dm.widthPixels;
        LogUtil.debug(TAG, "showSecandaryPopup --- screenWidth: " + screenWidth);
        if (screenWidth == SCREEN_WIDTH_1024) {
            point.x = POSITION_X_EPF;
            point.y = POSITION_Y_EPF;
        } else if (screenWidth == SCREEN_WIDTH_1920) {
            point.x = POSITION_X_TPO;
            point.y = POSITION_Y_TPO;
        } else {
            LogUtil.debug(TAG, "showSecandaryPopup should not show second");
        }
        reqInfo.setDisplayPosition(point, true);

        try {
            popupId = mPopupManager.show(reqInfo, mExtPopupListener);
            mPopupManager.registerIntent(intentList, popupId);
            saveCurPopupId(popupId);
            mSecandaryPopupId = popupId;
            LogUtil.info(TAG,"showCpFrxPopup popupId :" + popupId);
        } catch (RemoteException ex) {
            ex.printStackTrace();
        } catch (IllegalArgumentException ex) {
            ex.printStackTrace();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return popupId;
    }

    /**
     * check Vehicle model and screen size.
     */
    public boolean checkVehicleModelScreenSize() {
        VehicleDataProvider vehicleDataProvider = VehicleDataProvider.getInstance(mContext);
        String huConfiguration = SystemProperties.get(DEBUG_HU_CONFIGURATION, MP_1024);
        if ((vehicleDataProvider != null) && (huConfiguration != null)) {
            String vehicleMode = vehicleDataProvider.getVehicleMode();
            LogUtil.info(TAG, "checkVehicleModel vehicleMode:" + vehicleMode
                + "huConfiguration:" + huConfiguration);
            if (vehicleMode != null) {
                if (vehicleMode.equals(VehicleConst.TORO_226)
                    && huConfiguration.equals(TORO_1200)) {
                    return true;
                } else {
                    return false;
                }
            }
        }
        return false;
    }

    /**
     * get current top screen.
     */
    public String getCurTopScreen() {
        LogUtil.info(TAG,"getCurTopScreen :" + mCurTopScreen);
        return mCurTopScreen;
    }
}
