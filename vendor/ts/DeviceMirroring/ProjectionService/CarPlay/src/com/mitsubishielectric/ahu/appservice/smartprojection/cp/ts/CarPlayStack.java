/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayStack.java
/// @brief    CarPlayStack.
/// @details  CarPlayStack.
/// @version 1.0
/// @author  chengjie
/// @date    2018-09-23
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-09-23               chengjie      Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts;

import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.Surface;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.media.MediaPlayer;
import android.content.res.Resources;
import android.os.SystemProperties;
import android.util.DisplayMetrics;
import android.view.WindowManager;
import android.view.Display;
import android.content.Context;

import android.net.wifi.WifiManager;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;

import com.mitsubishielectric.ahu.android.carplay.CarPlayPlayKey;
import com.mitsubishielectric.ahu.android.carplay.CarPlayKnob;
import com.mitsubishielectric.ahu.android.carplay.CarPlay;
import com.mitsubishielectric.ahu.android.carplay.CarPlay.ViewArea;
import com.mitsubishielectric.ahu.android.carplay.CarPlayClient;
import com.mitsubishielectric.ahu.android.carplay.CarPlayAudioDeviceInfo;
import com.mitsubishielectric.ahu.android.carplay.CarPlayResourceManager;
import com.mitsubishielectric.ahu.android.carplay.ScreenResource;
import com.mitsubishielectric.ahu.android.carplay.AudioResource;
import com.mitsubishielectric.ahu.android.carplay.PhoneCallFocus;
import com.mitsubishielectric.ahu.android.carplay.NavigationFocus;
import com.mitsubishielectric.ahu.android.carplay.VoiceFocus;
import com.mitsubishielectric.ahu.android.carplay.CarPlayInputManager;
import com.mitsubishielectric.ahu.android.carplay.CarPlayDelegate;
import com.mitsubishielectric.ahu.android.carplay.CarPlayTouchScreen;
import com.mitsubishielectric.ahu.android.carplay.CarPlayTelephoneKey;
import com.mitsubishielectric.ahu.android.carplay.CommandCompletionCallback;
import com.mitsubishielectric.ahu.android.carplay.InfoMsgId;

import android.media.AudioManager;
import android.media.AudioDeviceInfo;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.SurfaceData;

import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CarPlayResourceStateChange;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CarPlayAppStateChange;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CpConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CarPlayAccessoryInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CarPlayStartInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.CarPlayManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.connect.CarPlayConnect;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.transport.CarPlayTransport;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.iap2manager.CarPlayVehicleConfigData;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.resourcemanager.CarPlayNaviFocusManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.resourcemanager.CarPlayNaviVrManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.resourcemanager.CarPlayLastUserMode;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleDataProvider;

import java.lang.ref.WeakReference;
import java.nio.ByteOrder;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.io.File;
import java.io.FileReader;
import java.io.BufferedReader;
import java.util.HashMap;
import java.util.Iterator;

import java.util.Timer;
import java.util.TimerTask;
import java.util.UUID;

/**
 * TS Stack module of CarPlay.
 */

public class CarPlayStack {

    private static final String TAG = "CarPlayStack";
    static CarPlayStack sCarPlayStack = null;

    private static final int ERROR_CODE_2 = -2;

    private static final int BUTTON_LOCATION_STEERINGWHEEL = 0;
    private static final int BUTTON_LOCATION_CENTERCONSOLE = 1;
    private static final int BUTTON_LOCATION_OTHER = 2;

    private static final int BUTTON_PRESS_DURATION_SHORT = 0;
    private static final int BUTTON_PRESS_DURATION_LONG = 1;

    private static final int UI_MODE_AUTO = 0;
    private static final int UI_MODE_DARK = 1;
    private static final int UI_MODE_LIGHT = 2;


    /**
     * Supported device.
     */
    // public static final int DEVICE_MASK = CarPlay.BIT(CarPlay.CLIENTTYPE_USB)
    //     | CarPlay.BIT(CarPlay.CLIENTTYPE_WIFI);

    /**
     * Bluetooth Mac of accessory.
     */
    protected byte [] mAccBluetoothMac = null;

    /**
     * Wifi SSID of accessory.
     */
    protected String mAccWifiSsid = null;

    /**
     * Wifi macAddress  of accessory.
     */
    protected String mAccWifiPasswd = null;

    /**
     * Wifi Password of accessory.
     */
    protected String mUniqueId = null;

    /**
     * Context(Android App object).
     */
    private Context mContext;

    /**
     * one second delay.
     */
    private static final int CARPLAY_TIMEOUT = 1000;

    /**
     * two second delay.
     */
    private static final int CARPLAY_CHECK_RECEIVE_START = 2000;

    /**
     * milli sec delay.
     */
    private static final int WAIT_TIMEOUT = 100;

    /**
     * wifi transport type.
     */
    public static final int CARPLAY_TRANSPORT_WIFI = 2;

    /**
     * mac address length.
     */
    private static final int MAC_ADDRESS_LEN = 6;

    /**
     * number of retries.
     */
    private static final int NUM_OF_RETRY = 10;

    /**
     * Screen height.
     */
    private static final int SCREEN_HEIGHT = 640;

    /**
     * Screen width.
     */
    // private static final int SCREEN_WIDTH = 1140;
    private static final int SCREEN_WIDTH = 1280;

    /**
     * Screen physical height.
     */
    // private static final int SCREEN_HEIGHT_PHYSICAL = 245;
    private static final int SCREEN_HEIGHT_PHYSICAL = 76;//should be 76.224

    /**
     * Screen physical width.
     */
    // private static final int SCREEN_WIDTH_PHYSICAL = 472;
    private static final int SCREEN_WIDTH_PHYSICAL = 152;//should be 152.448

    // MP 8.4
    private static final double MP_DIAGONAL_SIZE_8_4 = 8.4;
    private static final int MP_SCREEN_WIDTH_8_4 = 1024;
    // CACSS-11594 Change size to 566.
    private static final int MP_SCREEN_HEIGHT_8_4 = 566;
    private static final int MP_SCREEN_PHYSICAL_WIDTH_8_4 = 170; // should be 170.5
    private static final int MP_SCREEN_PHYSICAL_HEIGHT_8_4 = 94; //should be 94.4

    // MP 10.1
    private static final double MP_DIAGONAL_SIZE_MP_10_1 = 10.1;
    private static final int MP_SCREEN_WIDTH_MP_10_1 = 1920;
    private static final int MP_SCREEN_HEIGHT_MP_10_1 = 894;
    private static final int MP_SCREEN_PHYSICAL_WIDTH_MP_10_1 = 217; // should be 217.4
    private static final int MP_SCREEN_PHYSICAL_HEIGHT_MP_10_1 = 101; //should be 101.2

    // 500BEV_1280 and TORO_1280 view area
    private static final double BEV_DIAGONAL_SIZE_7_0 = 7.0;
    private static final int BEV_SCREEN_WIDTH_7_0 = 1280;
    private static final int BEV_SCREEN_HEIGHT_7_0 = 768;
    private static final int BEV_SCREEN_PHYSICAL_WIDTH_7_0 = 152;
    private static final int BEV_SCREEN_PHYSICAL_HEIGHT_7_0 = 91;

    // 500BEV_1280 and TORO_1280 not support view area
    private static final int BEV_SCREEN_NOVIEW_AREA_HEIGHT_7_0 = 640;
    private static final int BEV_SCREEN_NOVIEW_AREA_PHYSICAL_HEIGHT_7_0 = 76;

    // TORO_1200 10.1 inch
    private static final double BEV_DIAGONAL_SIZE_TORO_10_1 = 10.10;
    private static final int BEV_SCREEN_WIDTH_TORO_10_1 = 1200;
    private static final int BEV_SCREEN_HEIGHT_TORO_10_1 = 1641;
    private static final int BEV_SCREEN_PHYSICAL_WIDTH_TORO_10_1 = 136; // should be 135.9
    private static final int BEV_SCREEN_PHYSICAL_HEIGHT_TORO_10_1 = 186; // should be 185.8

    // 500BEV_1920
    private static final double BEV_DIAGONAL_SIZE_10_25 = 10.25;
    private static final int BEV_SCREEN_WIDTH_10_25 = 1724;
    private static final int BEV_SCREEN_HEIGHT_10_25 = 630;
    private static final int BEV_SCREEN_PHYSICAL_WIDTH_10_25 = 219; // should be 218.8
    private static final int BEV_SCREEN_PHYSICAL_HEIGHT_10_25 = 80; // should be 79.9

    //GEN3 8.4 view area
    private static final double GEN3_DIAGONAL_SIZE_8_4 = 8.4;
    private static final int GEN3_SCREEN_WIDTH_8_4 = 1024;
    private static final int GEN3_SCREEN_HEIGHT_8_4 = 768;
    private static final int GEN3_SCREEN_PHYSICAL_WIDTH_8_4 = 170; // should be 170.5
    private static final int GEN3_SCREEN_PHYSICAL_HEIGHT_8_4 = 128;

    // GEN3 8.4 not support view area
    private static final int GEN3_SCREEN_NOVIEW_AREA_HEIGHT_8_4 = 566;
    private static final int GEN3_SCREEN_NOVIEW_AREA_PHYSICAL_HEIGHT_8_4 = 94; //should be 94.4

    // video solution config
    private static final String DEBUG_HU_CONFIGURATION = "debug.hu.configurarion";
    // Vehicle type
    private static final String DEBUG_VEHICLE_TYPE = "debug.vehicle.type";
    // steering wheel command type config.
    private static final String DEBUG_STEERING_WHEEL_COMMAND_TYPE
                                    = "debug.steering_wheel_command.type";

    private static final String DEBUG_GEN3_CP_8_4_INCH_CONFIG = "debug.gen3.cp.84.config";
    private static final String DEBUG_GEN3_CP_8_4_INCH_ENABLE = "1";

    // Compass MP 1024
    private static final String MP_1024 = "MP_1024";

    // Compass MP 1920
    private static final String MP_1920 = "MP_1920";

    // TORO 1280
    private static final String TORO_1280 = "TORO_1280";

    // TORO 1200
    private static final String TORO_1200 = "TORO_1200";

    // BEV 1920
    private static final String BEV_1920 = "500BEV_1920";

    /**
     * Screen width.
     */
    private int mScreenWidth = SCREEN_WIDTH;

    /**
     * Screen height.
     */
    private int mScreenHeight = SCREEN_HEIGHT;

    /**
     * Screen physical width.
     */
    private int mScreenPhysicalWidth = SCREEN_WIDTH_PHYSICAL;

    /**
     * Screen physical height.
     */
    private int mScreenPhysicalHeight = SCREEN_HEIGHT_PHYSICAL;

    /**
     * Screen UUID.
     */
    private static String mUuid = null;

    /**
     * Screen frams per sec (fps).
     */
    // private static final int FRAMES_PER_SEC = 30;
    private static final int FRAMES_PER_SEC = 60;

    /**
     * OEM icon height and width.
     */
    private static final int OEM_ICON_104_SIZE = 104;

    /**
     * OEM icon height and width.
     */
    private static final int OEM_ICON_120_SIZE = 120;

    /**
     * OEM icon height and width.
     */
    private static final int OEM_ICON_156_SIZE = 156;

    /**
     * OEM icon height and width.
     */
    private static final int OEM_ICON_180_SIZE = 180;

    /**
     * OEM icon height and width.
     */
    private static final int OEM_ICON_256_SIZE = 256;

    /**
     * Input type is touch.
     */
    private static final int INPUT_DEVICE_TYPE = CarPlayInputManager.TOUCHSCREEN;

    /**
     * Touch input info
     * min X Co-ordinate.
     */
    private static int sLogicalXMin = 0;

    /**
     * Touch input info
     * max X Co-ordinate.
     */
    private static int sLogicalXMax = 0;

    /**
     * Touch input info
     * min Y Co-ordinate.
     */
    private static int sLogicalYMin = 0;

    /**
     * Touch input info
     * max Y Co-ordinate.
     */
    private static int sLogicalYMax = 0;

    /**
     * Hexa decimal number.
     */
    private static final int HEXA_BASE = 16;

    /**
     * OEM icon height and width.
     */
    private static final int OEM_ICON_SIZE = 104;

    /**
     * Country code.
     */
    private static final int COUNTRY_CODE = 33;

    /**
     * Vendor id.
     */
    private static final int VENDOR_ID = 0X08;

    /**
     * product id.
     */
    private static final int PRODUCT_ID = 0X02;

    /**
     *  Min X/Y.
     */
    private static final int  MIN_XY_DEFINE_FOR_KNOB = -127;

    /**
     *  Max X/Y.
     */
    private static final int  MAX_XY_DEFINE_FOR_KNOB = 127;

    /**
     * Surface.
     */
    private Surface mSurface = null;

    /**
     * mSurfaceEnable.
     */
    private boolean mSurfaceEnable = false;

    // CACDF-20101, fast start siri
    // screen request may received before view released completed.
    private static final int SURFACE_STATE_SHOW = 1;
    private static final int SURFACE_STATE_START_RELEASE = 2;
    private static final int SURFACE_STATE_HIDE = 3;
    private static final int SURFACE_STATE_NEED_RELAUNCH = 4;

    // CACDF-57386.
    // Screen fail status.
    private static final int SCREEN_FAIL_STATUE_1 = -1;

    // CACDF-55041.
    // Screen fail status.
    private static final int SCREEN_FAIL_STATUE_7 = -7;

    /**
     * mSurfaceState.
     */
    private int mSurfaceState = SURFACE_STATE_HIDE;

    private boolean mIsStackWaitingSurface = false;

    /**
     * mStopCarPlaySession.
     */
    private boolean mStartCarPlaySession = false;

    /**
     * mStopCarPlaySession.
     */
    private boolean mStopCarPlaySession = false;

    /**
     * Surface Lock.
     */
    private Object  mSurfaceLock = new Object();

    /**
     * Surface Waiting Lock.
     */
    private Object  mIsWaitingSurfaceLock = new Object();

    private ViewArea[] mViewArea = new ViewArea[]{new ViewArea()};

    /**
     * CarPlay devices.
     */
    private HashMap<Integer, CarPlayClient> mCarPlayClients = new HashMap<Integer, CarPlayClient>();

    /**
     * Input Manager.
     */
    private CarPlayInputManager mInputManager = null;

    /**
     * Resource Manager.
     */
    private CarPlayResourceManager mResourceManager = null;

    /**
     * Main Manager.
     */
    private CarPlayManager mCarPlayManager = null;

    /**
     * Touch screen object.
     */
    private CarPlayTouchScreen mTouchScreen = null;

    /**
     * Get PlayKey input.
     */
    private CarPlayPlayKey mPlayKey = null;

    /**
     * Get CarPlay Telephone Key input.
     */
    private CarPlayTelephoneKey mTelKey = null;

    /**
     * Get knob input.
     */
    private CarPlayKnob mCarPlayKnob = null;

    /**
     * Navigation Focus.
     */
    private NavigationFocus mNavigationFocus = null;

    /**
     * The lock is used to protect mCarPlayClient.
     */
    private Object mCarPlayClientLock = new Object();

    /**
     * The lock is used to protect CarPlayClientMap.
     */
    private Object mCarPlayClientMapLock = new Object();

    /**
     * The lock is used to protect call available after return busy to stack.
     */
    private Object mCallAvaliableLock = new Object();

    /**
     * CarPlay object.
     */
    private CarPlay mCarPlay = null;

    private CarPlayClient mCarPlayClient = null;

    private boolean mIsInDuck = false;
    private int mDurationMsec = 0;

    private CarPlayClient mCarPlayClientTemp = null;

    private CarPlayStackEventHandler mStackEventHandler;

    private CarPlayClient mCarPlayConnectedClient = null;

    private boolean isStarted = false;
    private String mBtCarPlayAddr = null;
    private boolean mIsSupportViewArea = false;

    private static final int MSG_NUMBER = 3;
    private static final int BIT_MASK_0XFF = 0xFF;

    private boolean screenInTaken = false;
    private  int stopreturn = 0;
    private static final int SLEEP_TIME_200 = 200;
    private static final int SLEEP_TIME_300 = 300;
    private static final int SLEEP_TIME_800 = 800;
    private static final int SLEEP_TIME_1500 = 1500;

    //BEV view area.
    private static final int BEV_VIEW_AREA_WIDTH_7_0 = 1280;
    private static final int BEV_VIEW_AREA_HEIGHT_7_0 = 640;
    private static final int BEV_SCREEN_ORIGIN_YPIXELS_7_0 = 128;
    private static final int BEV_SCREEN_ORIGIN_XPIXELS_7_0 = 0;

    //GEN3 view area.
    private static final int GEN3_VIEW_AREA_WIDTH_8_4 = 1024;
    private static final int GEN3_VIEW_AREA_HEIGHT_8_4 = 566;
    private static final int GEN3_SCREEN_ORIGIN_YPIXELS_8_4 = 80;
    private static final int GEN3_SCREEN_ORIGIN_XPIXELS_8_4 = 0;

    // Only limit softKeypad/nonMusicLists/musicLists.
    private static final int LIMITED_UI_INFO_D =
            CarPlay.BIT(CarPlayInputManager.LIMITEDUI_SOFTKEYBOARD)
            | CarPlay.BIT(CarPlayInputManager.LIMITEDUI_NONMUSICLISTS)
            | CarPlay.BIT(CarPlayInputManager.LIMITEDUI_MUSICLISTS);

    // CACDF-27078.
    // Only limit softKeypad/nonMusicLists.
    private static final int LIMITED_UI_INFO_5 =
        CarPlay.BIT(CarPlayInputManager.LIMITEDUI_SOFTKEYBOARD)
                | CarPlay.BIT(CarPlayInputManager.LIMITEDUI_NONMUSICLISTS);

    private String mAccessoryBtAddr = null;

    // CACDF-29507.
    // workaround for no disableBluetooth for bt phone -> carplay phone.
    private int mIsBtPhoneCalling = 0;

    private boolean mIsNativeVrActived = false;

    private int mStartRetureValue = -1;

    private int mPrevUiModeValue = UI_MODE_LIGHT;

    CpConst.ResourceStatus mLastAudioStatus = CpConst.ResourceStatus.RESOURCE_IN_TAKE;

    // CACDF-134607
    private boolean mIgnoreResourceReq = false;

    private static final int SCREEN_NOT_AUTOMATIC_SHOW = 0;
    private static final int SCREEN_AUTOMATIC_SHOW     = 1;

    private static final int SCREEN_RESOURCE_TYPE = 1;
    private static final int AUDIO_RESOURCE_TYPE = 2;
    private static final int AUDIO_RESOURCE_UNKNOWN = 3;

    // the following is for CACDF-32456.
    // force reset ap when bonjourA timeout.
    public static final int BONJOUR_AVAILABEL_CONFIRM_WAIT_TIME  = 10000;

    // the following is for workaround of QA1.
    // force reset ap when bonjourA no coming.
    public static final int BONJOUR_COMING_CONFIRM_WAIT_TIME  = 20000;

    private Object mBonjourComingConfirmTimerLock = new Object();

    private Timer mBonjourComingConfirmTimer = new Timer();
    private TimerTask mBonjourComingConfirmTask;
    private boolean mBonjourComingConfirmedTimerActivated = false;
    // the above is for reset ap workaround of QA1.

    private static final int TIME_GAP_RESOURCE_REQ_RESP = 30;

    private static final int SAMPLE_RATE_48K = 48000;

    // CACDF-43023, Stack may blocked during session stopped.
    // In order to recovery Stack, destory/create need be called
    // if session start exception continuous 5 times.
    private static final int SESSION_START_EXCEPTION_MAX_CNT = 5;

    // CACDF-93337, Bonjour may not send package contains 7000 port to iPhone.
    // In order to recovery Stack, destory/create need be called.
    // if session start successfully but not received session start from iPhone continuous 5 times.
    private static final int UNRECEIVE_SESSION_START_MAX_CNT = 5;

    // record of session start exception.
    // record when session start exception occur.
    // and clear when session established.
    private int mSessionStartExceptionCnt = 0;

    // CACDF-93337 record of did not received session start from iPhone.
    // record when session start successfully but not received session start from iPhone.
    // and clear when received session start from iPhone.
    private int mUnReceiveSessionStartCount = 0;

    // CACDF-52349.
    // send limitedUi = false repeatly when other driving status chnaged.
    private boolean mSetLimitedUiStatus = false;

    // Native show -> start siri.
    // cp show may not showing.
    private int mStartReleaseScreenCount = 0;
    private static final int NATIVE_UI_START_SIRI_COUNT = 2;
    private int mIsScreenWillShow = SCREEN_NOT_AUTOMATIC_SHOW;
    private static final byte BYTE_0X05 = (byte)0x05;
    private static final byte BYTE_0X01 = (byte)0x01;
    private static final byte BYTE_0X09 = (byte)0x09;
    private static final byte BYTE_0XA1 = (byte)0xA1;
    private static final byte BYTE_0X15 = (byte)0x15;
    private static final byte BYTE_0X25 = (byte)0x25;
    private static final byte BYTE_0X75 = (byte)0x75;
    private static final byte BYTE_0X95 = (byte)0x95;
    private static final byte BYTE_0X08 = (byte)0x08;
    private static final byte BYTE_0X02 = (byte)0x02;
    private static final byte BYTE_0X00 = (byte)0x00;
    private static final byte BYTE_0X81 = (byte)0x81;
    private static final byte BYTE_0X06 = (byte)0x06;
    private static final byte BYTE_0X7F = (byte)0x7f;
    private static final byte BYTE_0XC0 = (byte)0xC0;
    private static final byte BYTE_0X38 = (byte)0x38;

    protected byte [] mDescriptorTemplate = new byte [] {
        BYTE_0X05, BYTE_0X01, /* Usage Page (Generic Desktop) */
        BYTE_0X09, BYTE_0X08, /* Usage (MultiAxisController) */
        BYTE_0XA1, BYTE_0X01, /* Collection (Application) */
        /*+         * Button+         */
        BYTE_0X05, BYTE_0X09, /* Usage Page (Button) select */
        BYTE_0X09, BYTE_0X01, /* Usage 1 (0x1) */
        BYTE_0X15, BYTE_0X00, /* Logical Minimum (0) */
        BYTE_0X25, BYTE_0X01, /* Logical Maximum (1) */
        BYTE_0X75, BYTE_0X08, /* Report Size (1) */
        BYTE_0X95, BYTE_0X01, /* Report Count (1)  */
        BYTE_0X81, BYTE_0X02, /* Input(Data, Variable, Absolute) */
        /*+         * Wheel Padding+         */
        BYTE_0X05, BYTE_0X01, /* Usage Page (Generic Desktop) */
        BYTE_0X09, BYTE_0X38, /* Usage (Wheel) */
        BYTE_0X15, BYTE_0X81, /* Logical Minimum (-127) */
        BYTE_0X25, BYTE_0X7F, /* Logical Maximum (127) */
        BYTE_0X75, BYTE_0X08, /* report size */
        BYTE_0X95, BYTE_0X01, /* report count(1) */
        BYTE_0X81, BYTE_0X06, /* Input(Data, Variable, Absolute) */
        BYTE_0XC0              /* end collection */
    };

    protected byte [] knobRight = new byte [] { (byte)0, (byte)1, };
    protected byte [] knobLeft = new byte [] { (byte)0, (byte)-1, };
    protected byte [] knobSelectDown = new byte [] { (byte)1, (byte)0, };
    protected byte [] knobSelectUp = new byte [] { (byte)0, (byte)0, };

    private byte[] getCarPlayClientBtMacString(CarPlayClient client) {
        byte[] btMacStr = null;
        if (client != null) {
            btMacStr = client.getBluetoothMac();
        }
        LogUtil.info(TAG, "btMacStr :" + Arrays.toString(btMacStr));
        return btMacStr;
    }

    /**
     * The construct of the class.
     */
    public CarPlayStack(CarPlayManager manager) {
        if (sCarPlayStack != null) {
            LogUtil.info(TAG, "sCarPlayStack was already created, use getInstance instead.");
            return;
        }

        mAccessoryBtAddr = "11:22:33:44:55:66";

        sCarPlayStack = this;

        mCarPlayManager = manager;

        mUuid = null;

        mStackEventHandler = new CarPlayStackEventHandler(manager);

        LogUtil.info(TAG, "onCreate, Starting CarPlay Service");

        // modify by ykchao, to avoid mfi access conflict.
        // initializeSession();
    }

    /*
     * Context init
     */
    public void init(Context context) {
        mContext = context;
    }

    /**
     * Get current CarPlayClient.
     * @return current CarPlayClient
     */
    public CarPlayClient getCarPlayClient() {
        return mCarPlayClient;
    }

    private void setIsStackWaitingSurface(boolean isWaiting) {
        synchronized (mIsWaitingSurfaceLock) {
            mIsStackWaitingSurface = isWaiting;
        }
    }

    private Boolean getIsStackWaitingSurface() {
        synchronized (mIsWaitingSurfaceLock) {
            return mIsStackWaitingSurface;
        }
    }

    /**
     * Get CarPlay ClientTemp.
     */
    public CarPlayClient getCarPlayClientTemp() {
        return mCarPlayClientTemp;
    }

    /**
     * The screenTouchEvent of the class.
     */
    public void screenTouchEvent(MotionEvent event) {
        int xx = (int)event.getX();
        int yy = (int)event.getY();
        LogUtil.info(TAG, "screenTouchEvent onTouch x[%d]" + xx + ":y[%d]" + yy);

        try {
            mInputManager.getTouchScreen().sendInput((int) event.getX(), (int) event.getY(),
                    (event.getAction() != MotionEvent.ACTION_UP));
        } catch (Exception ex) {
            LogUtil.info(TAG, "screenTouchEvent setInput " + ex.toString());
        }
    }

    /**
     * Obtain an instance of the CarPlayStack class.
     * This is the generic method to get an instance of the class. The first instance should be
     * retrieved using the getInstanceWithContext method.
     */
    public static CarPlayStack getInstance() {
        if (sCarPlayStack == null) {
            throw new IllegalStateException(
                    "Attempted to retrieve a CarPlayStack before constructor was called.");
        }
        return sCarPlayStack;
    }

    /**
     * Call only when the CarPlayStack is constructed,
     *  so that the uuid is unique each cold start.
     */
    private void generateUuid() {
        mUuid = UUID.randomUUID().toString();
        LogUtil.info(TAG, "CarPlayStack onCreate, generateUuid ： " + mUuid);
    }

    /**
     *  @return UUID Generated when CarPlayStack is constructed.
     */
    public String getUuid() {
        return mUuid;
    }

    /**
     * CarPlay Handlers.
     */
    private WorkerThread mHandlerThread = new WorkerThread("CarPlayHandlerThread");

    /**
     * Handlers.
     */
    private Handler mHandler = new Handler(mHandlerThread.getLooper()) {
        @Override
        public void handleMessage(Message msg) {
            LogUtil.info(TAG, "Handler processing Message ..");
        }
    };

    /**
     * The method is used to start a session.
     */
    public int createCarPlay() {
        CarPlayClient client = new CarPlayClient();
        return startSession(client, true);
    }

    /**
     * The method is used to stop a connecting session.
     */
    public void iphoneDeattach() {
        LogUtil.info(TAG, "iphoneDeattach enter");

        if (mCarPlayClientTemp != null) {
            try {
                stopreturn = mCarPlayClientTemp.stop();
            } catch (Exception ex) {
                LogUtil.info(TAG, "iPhoneDeattach Exception");
            }
        }
        LogUtil.info(TAG, "iphoneDeattach exist");
    }

    /**
     * The method is used to stop a session.
     * only be called once.
     */
    public void carPlayStop() {
        LogUtil.info(TAG, "carPlayStop enter");
        //mCarPlayClient
        /*  if (mCarPlayClient != null ) {
            mCarPlayClient.stop();
            mCarPlayClient = null;
        }*/
        stopCarplayClient();
        //closeCarPlayService();

        // CACDF-53802.
        // Before process onClientConnected, DMM will check if mCarPlayClient is null,
        // the mCarPlayClient will be set to null when session stoppped event,
        // But the session stopped event may be missing in previous session disconnection.
        // (stack blocked)
        // In order to process onClientConnected in new connection, add the new clear timing.
        mCarPlayClient = null;

        stopBonjourComingConfirmTimer();

        mBtCarPlayAddr = null;
        mStartCarPlaySession = false;
        LogUtil.info(TAG, "carPlayStop exist");
    }

    /**
     * The startCarPlayService of the class.
     */
    public synchronized void startCarPlayService() {
        // Dispatch initialize Call to Handler
        /*
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                initializeSession();
            }
        };
        mHandler.post(runnable);*/
        LogUtil.info(TAG, "startCarPlayService");
        if (mCarPlay == null) {
            initializeSession();
            generateUuid();
        }
    }

    /**
     * Adding in CACDF-52207.
     * After wired cp connection(failed) stopped, after usb vbus reseted,
     * Stack will notify onClientUpdated(once or twice) to DMM.
     * DMM will calling start() again, this calling is unexpected.
     * For wireless cp connection, the issue may also occur.
     */
    public void serviceConnectionStopped() {
        LogUtil.info(TAG, "serviceConnectionStopped");
        mStartCarPlaySession = false;
    }

    /**
     * Bt CarPlay Addr Updated.
     */
    public void btCarPlayAddrUpdated(String btAddr) {
        LogUtil.info(TAG, "btCarPlayAddrUpdated btAddr = " + btAddr);
        mBtCarPlayAddr = btAddr;
        mStartCarPlaySession = true;
        mStopCarPlaySession = false;

        if (null == mBtCarPlayAddr) {
            for (Iterator iter = mCarPlayClients.keySet().iterator(); iter.hasNext();) {
                Object key = iter.next();
                //LogUtil.info(TAG, "btCarPlayAddrUpdated key = " + key);
                CarPlayClient tmpClient =  mCarPlayClients.get(key);
                LogUtil.info(TAG, "btCarPlayAddrUpdated mType = " + tmpClient.mType);
                if ((tmpClient.mType == CarPlay.CLIENTTYPE_USB)
                        || (tmpClient.mType == CarPlay.CLIENTTYPE_USB_WIFI)) {
                    startSession(tmpClient, false);
                    return;
                }
            }
        } else {
            for (Iterator iter = mCarPlayClients.keySet().iterator(); iter.hasNext();) {
                Object key = iter.next();
                //LogUtil.info(TAG, "btCarPlayAddrUpdated key = " + key);
                CarPlayClient tmpClient =  mCarPlayClients.get(key);
                LogUtil.info(TAG, "btCarPlayAddrUpdated mType = " + tmpClient.mType);
                //LogUtil.info(TAG, "btCarPlayAddrUpdated tmpClient = " + tmpClient);
                if ((tmpClient.mType == CarPlay.CLIENTTYPE_WIFI)
                        || (tmpClient.mType == CarPlay.CLIENTTYPE_USB_WIFI)) {
                    LogUtil.info(TAG, "btCarPlayAddrUpdated mBtCarPlayAddr = " + mBtCarPlayAddr);
                    if ((mBtCarPlayAddr != null)
                        && isSameBtAddr(mBtCarPlayAddr, tmpClient)) {
                        // CACDF-68615.
                        // for wireless cp, let startSession be called in same thread.
                        // then second start() of new onClientConnected can be called
                        // after first start() returned.
                        Runnable clientHandler = new Runnable() {
                            @Override
                            public void run() {
                                startSession(tmpClient, false);
                            }
                        };
                        mHandler.post(clientHandler);
                        return;
                    }
                }
            }
            if (CarPlayConnect.getInstance().isWirelessCpConnecting()) {
                LogUtil.info(TAG, "btCarPlayAddrUpdated no bonjourA for wireless cp connection");
                startBonjourComingConfirmTimer();
            }
        }
    }

    /**
     * start bonjour coming confirm timer.
     */
    public void startBonjourComingConfirmTimer() {
        synchronized (mBonjourComingConfirmTimerLock) {
            LogUtil.info(TAG, "startBonjourComingConfirmTimer is started = "
                + mBonjourComingConfirmedTimerActivated);

            if (mBonjourComingConfirmedTimerActivated) {
                return;
            }

            onBonjourComingConfirmTimerHandler();
            mBonjourComingConfirmTimer.schedule(mBonjourComingConfirmTask,
                BONJOUR_COMING_CONFIRM_WAIT_TIME);
            mBonjourComingConfirmedTimerActivated = true;
        }
    }

    /**
     * stop bonjour coming confirm timer.
     */
    public void stopBonjourComingConfirmTimer() {
        synchronized (mBonjourComingConfirmTimerLock) {
            LogUtil.info(TAG, "stopBonjourComingConfirmTimer is started = "
                + mBonjourComingConfirmedTimerActivated);

            if (!mBonjourComingConfirmedTimerActivated) {
                return;
            }
            mBonjourComingConfirmedTimerActivated = false;

            mBonjourComingConfirmTask.cancel();
        }
    }

    /**
     * If session connecting not started in 10s after iap over bt, meaning bonjourA not comming.
     * need reset ap forcely.
     */
    public void onBonjourComingConfirmTimerHandler() {
        mBonjourComingConfirmTask = new TimerTask() {
            @Override
            public void run() {
                stopBonjourComingConfirmTimer();
                LogUtil.info(TAG, "onBonjourComingConfirmTimerHandler mCarPlayClientTemp:"
                    + mCarPlayClientTemp);

                if (mCarPlayClientTemp == null) {
                    LogUtil.info(TAG, "onBonjourComingConfirmTimerHandler");
                    CarPlayConnect.getInstance().onSessionBonjourTimeout();
                }
            }
        };
    }

    /**
     * Check if bt address same as giving CarPlayClient.
     * Call this function:
     * 1) In case received client notification from Stack to check if notification
     *        is from connecting device.
     * 2) In case iap over bt has established, to check if has received client connected before.
     */
    public boolean isSameBtAddr(String btAddress, CarPlayClient client) {
        if (btAddress != null) {
            String [] bluetoothMacAddrSlices = btAddress.split(":");
            byte[] connectedClientBtAddr = new byte[MAC_ADDRESS_LEN];
            byte[] clientBtAddr = getCarPlayClientBtMacString(client);
            for (int i = 0; i < bluetoothMacAddrSlices.length; i++) {
                Integer hexByte = Integer.parseInt(bluetoothMacAddrSlices[i], HEXA_BASE);
                connectedClientBtAddr[i] = hexByte.byteValue();
            }

            LogUtil.info(TAG, "isSameBtAddr clientBtAddr: " + Arrays.toString(clientBtAddr)
                + "connectedClientBtAddr: " + Arrays.toString(connectedClientBtAddr));
            if (clientBtAddr != null && connectedClientBtAddr != null) {
                for (int i = 0; i < MAC_ADDRESS_LEN; i++) {
                    if (clientBtAddr[i] != connectedClientBtAddr[i]) {
                        return false;
                    }
                }
                return true;
            }
        }
        return false;
    }

    /**
     * Call by CarPlayConnectManager.java.
     * on Client Connected.
     */
    public void onClientConnected(CarPlayClient client) {
        LogUtil.info(TAG, "onClientConnected ");
        if (!mStartCarPlaySession) {
            LogUtil.info(TAG, "onClientConnected mStartCarPlaySession " + mStartCarPlaySession);
            return;
        }

        if (null != mCarPlayClient) {
            LogUtil.info(TAG, "onClientConnected mCarPlayClient not null ");
            return;
        }
        synchronized (mCarPlayClientMapLock) {
            if (null != client && client != mCarPlayConnectedClient) {
                mCarPlayConnectedClient = client;
            }
            if (mCarPlayConnectedClient == null) {
                LogUtil.info(TAG, "onClientConnected mCarPlayConnectedClient is null ");
                return;
            }
            String btMacStr = getCarPlayClientBtMac();

            if (mCarPlayManager != null) {
                mCarPlayManager.showToast("Discovery of CarPlay-enabled device");
            }
            if ((mCarPlayConnectedClient.mType == CarPlay.CLIENTTYPE_WIFI)
                || (mCarPlayConnectedClient.mType == CarPlay.CLIENTTYPE_USB_WIFI)) {
                startSession(mCarPlayConnectedClient,  false);
            } else if ((mCarPlayConnectedClient.mType == CarPlay.CLIENTTYPE_USB)
                || (mCarPlayConnectedClient.mType == CarPlay.CLIENTTYPE_USB_WIFI)) {
                if (mBtCarPlayAddr == null) {
                    startSession(mCarPlayConnectedClient, false);
                }
            }
        }
    }

    private void saveClientToMap(CarPlayClient client) {

        LogUtil.info(TAG, "client = " + client);
        LogUtil.info(TAG, "clientId = " + client.mClientId);
        synchronized (mCarPlayClientMapLock) {
            mCarPlayConnectedClient = client;
            LogUtil.info(TAG, "mType = " + client.mType);
            mCarPlayClients.put(new Integer(client.mClientId), client);
        }
    }

    private void onClientDisconnected(CarPlayClient client) {
        LogUtil.info(TAG, "onClientDisconnected client = " + client.toString());
        LogUtil.info(TAG, "clientId = " + client.mClientId);
        mCarPlayClients.remove(new Integer(client.mClientId));
        mCarPlayConnectedClient = null;
    }

    /**
     * Get CarPlay Client Bt Mac.
     * @return device bt address.
     */
    public String getCarPlayClientBtMac() {
        String btMacStr = new String("");
        if (mCarPlayConnectedClient != null) {
            byte [] btMac = getCarPlayClientBtMacString(mCarPlayConnectedClient);
            if (btMac != null) {
                btMacStr = new String(btMac);
            }
        }
        return btMacStr;
    }

    /**
     * notify the iphone,  native vr state changed.
     */
    public void nativeVrStateChange(boolean speachModeActive) {
        LogUtil.info(TAG, "nativeVrStateChange speachModeActive = " + speachModeActive);

        mIsNativeVrActived = speachModeActive;

        if (mCarPlayClient == null) {
            LogUtil.info(TAG, "carplay not connected");
            return;
        }

        // fix phone call state to none as bt phone stopped after cp connected.
        boolean phoneCallState = false;

        boolean turnByTurnState = false;
        if (CarPlayNaviFocusManager.getInstance().getNativeNaviStatus()) {
            turnByTurnState = true;
        }

        int speechMode = CarPlayResourceManager.SPEECH_NONE;
        if (speachModeActive) {
            speechMode = CarPlayResourceManager.SPEECH_RECOGNIZING;
        }

        try {
            mResourceManager.changeAppState(
                speechMode, // speechMode
                phoneCallState, // phonecall
                turnByTurnState);//turnbyturn
        } catch (Exception ex) {
            LogUtil.info(TAG, "voiceFocus Exception");
        }
    }

    private void onClientSessionStarted(CarPlayClient client,
        CarPlayInputManager inputManager, CarPlayResourceManager resourceManager) {
        LogUtil.info(TAG, "onClientSessionStarted client = " + client
            + " clientId = " + client.mClientId);
        mCarPlayClient = client;

        stopBonjourComingConfirmTimer();

        mInputManager = inputManager;
        mResourceManager = resourceManager;
        mTouchScreen = mInputManager.getTouchScreen();
        mPlayKey = mInputManager.getPlayKey();
        mTelKey = mInputManager.getTelKey();
        mCarPlayKnob = mInputManager.getKnob();
        LogUtil.info(TAG, "mPlayKey = " + mPlayKey);
        LogUtil.info(TAG, "mTelKey = " + mTelKey);
        LogUtil.info(TAG, "mCarPlayKnob = " + mCarPlayKnob);
        mResourceManager = resourceManager;
        // Get navigation focus object from resource manager.
        mNavigationFocus = mResourceManager.navigationFocus();

        mStartCarPlaySession = false;

        LogUtil.info(TAG, "mSessionStartExceptionCnt = " + mSessionStartExceptionCnt);
        mSessionStartExceptionCnt = 0;
        mUnReceiveSessionStartCount = 0;

        // for black screen failsafe.
        mStackEventHandler.sessionStarted();

        LogUtil.info(TAG, "onClientSessionStarted mIsScreenWillShow = " + mIsScreenWillShow);
        if (mIsScreenWillShow == SCREEN_AUTOMATIC_SHOW) {

            // CACDF-29683.
            // may backcamera/screen/poweroff on during cp connecting.
            // need check if backcamera/screen/poweroff on.
            if ((mCarPlayManager != null) && (mCarPlayManager.isScreenInBorrowState())) {
                //if in borrow state, will not launch activity.
                mIsScreenWillShow = SCREEN_NOT_AUTOMATIC_SHOW;
                CarPlayConnect.getInstance().onSessionEstablished(false, client.mWifiMac);
            } else {
                CarPlayConnect.getInstance().onSessionEstablished(true, client.mWifiMac);
            }
        } else {
            CarPlayConnect.getInstance().onSessionEstablished(false, client.mWifiMac);
        }
    }



    private synchronized void stopCarplayClient() {

        if (mCarPlayClient != null) {
            LogUtil.info(TAG, "stopCarplayClient");
            mStopCarPlaySession = true;

            synchronized (mCarPlayClientLock) {
                if (mCarPlayClient != null) {
                    final CarPlayClient tmpClient = mCarPlayClient;
                    // temporary workaround, in order to avoid stop block.
                    try {
                        stopreturn =  tmpClient.stop();
                    } catch (Exception ex) {
                        LogUtil.info(TAG, "notifyCarPlaySessionDisconnected Exception");
                    }
                }
            }
        }
    }

    private synchronized void closeCarPlayService() {
        LogUtil.info(TAG, "closeCarPlayService");

        // CACDF-57484.
        // Clear CarPlay Client When block in plugin.
        if (mCarPlayClients != null) {
            mCarPlayClients.clear();
        }

        try {
            if ((mCarPlay != null) && (mCarPlay.destroy() == 0)) {
                LogUtil.info(TAG, "closeCarPlayService destroy ");
                mCarPlay = null;
            }
        } catch (Exception ex) {
            LogUtil.info(TAG,"destroy error" + ex.toString());
            mCarPlay = null;
        }
    }

    /**
     * Callback called when a active session stopped.
     */
    private void onClientSessionStopped(CarPlayClient client) {
        LogUtil.info(TAG, "onClientSessionStopped ++ "
            + " clientId = " + client.mClientId);
        //CACDF-132619 Optimize the logic of disconnecting the CP connection
        //from the iphone without executing native_stop
        carPlayStop();
        synchronized (mCarPlayClientLock) {
            mCarPlayClient = null;
        }

        mCarPlayClientTemp = null;

        // mSurface = null;
        mSurfaceState = SURFACE_STATE_HIDE;
        screenInTaken = false;

        // for black screen failsafe.
        mStackEventHandler.sessionStopped();

        mInputManager = null;
        mResourceManager = null;
        mBtCarPlayAddr = null;

        if (CarPlayConnect.getInstance() != null) {
            CarPlayConnect.getInstance().onSessionClosed();
        }
        mTouchScreen = null;
        mPlayKey = null;
        mTelKey = null;
        mCarPlayKnob = null;

        setIsStackWaitingSurface(false);

        // mCarPlay.setRenderingSurface(null);

        if (mIsInDuck) {
            LogUtil.info(TAG, "add onUnDuckAudio mDurationMsec = "
                + mDurationMsec);
            Message msg = mStackEventHandler.getStackEventHandler().obtainMessage(
                CpStackConst.STACK_EVENT_UNDUCK_AUDIO,
                mDurationMsec, 0);
            mStackEventHandler.getStackEventHandler().sendMessage(msg);
        }
        mIsInDuck = false;

        mStackEventHandler.clientDisconnect();
        //stopCarplayClient();
        // startStackRecovery();
    }


    /**
     * Callback called when a active session stopped.
     */
    private void onClientSessionConnectFail(CarPlayClient client) {
        LogUtil.info(TAG, "onClientSessionConnectFail");

        // mCarPlayClient = null;
        // mSurface = null;
        screenInTaken = false;

        mInputManager = null;
        mResourceManager = null;

        CarPlayConnect.getInstance().onSessionEstablishFailed();

        //mCarPlay = null;
        //stopCarplayClient();
        //closeCarPlayService();
        mCarPlayClient = null;
        mCarPlayClientTemp = null;
        mTouchScreen = null;
        mPlayKey = null;
        mTelKey = null;
        mCarPlayKnob = null;
        mBtCarPlayAddr = null;
        mStartCarPlaySession = false;
    }


    /**
     * Callback called when a active session update.
     */
    public void onClientSessionUpdate(CarPlayClient client) {
        LogUtil.info(TAG, "onClientSessionUpdate" + mCarPlayConnectedClient);
        LogUtil.info(TAG, "clientId = " + mCarPlayConnectedClient.mClientId);

        // mCarPlayClient = null;
        // mSurface = null;
        CarPlayClient origClientRef = mCarPlayClients.get(new Integer(mCarPlayConnectedClient.mClientId));
        if (null != client && client != origClientRef) {
            origClientRef = client;
        }
        if (origClientRef == null) {
            return;
        }

        if (mCarPlayConnectedClient.isTypeChanged()) {
            origClientRef.mType = mCarPlayConnectedClient.mType;
        }
        if (mCarPlayConnectedClient.isNameChanged()) {
            origClientRef.mName = mCarPlayConnectedClient.mName;
        }
        if (mCarPlayConnectedClient.isBluetoothMacChanged()) {
            origClientRef.mBluetoothMac = mCarPlayConnectedClient.mBluetoothMac;
        }
        if (mCarPlayConnectedClient.isUsbMacChanged()) {
            origClientRef.mUsbMac = mCarPlayConnectedClient.mUsbMac;
        }
        if (mCarPlayConnectedClient.isWifiMacChanged()) {
            origClientRef.mWifiMac = mCarPlayConnectedClient.mWifiMac;
        }
        LogUtil.info(TAG, "onClientSessionUpdate origClientRef = " + origClientRef);

        if (mStartCarPlaySession) {
            String btMacStr = new String("");
            if (origClientRef.mBluetoothMac != null) {
                byte [] btMac = getCarPlayClientBtMacString(origClientRef);
                if (btMac != null) {
                    btMacStr = new String(btMac);
                }
            }

            if ((origClientRef.mType == CarPlay.CLIENTTYPE_WIFI)
                || (origClientRef.mType == CarPlay.CLIENTTYPE_USB_WIFI)) {
                if (mBtCarPlayAddr != null
                    && mBtCarPlayAddr.toUpperCase().equals(btMacStr.toString().toUpperCase())) {
                    startSession(origClientRef, false);
                } else if (mBtCarPlayAddr == null) {
                    startSession(origClientRef, false);
                }
                LogUtil.info(TAG, "clientUpdated btMacStr = " + btMacStr.toString());

            } else if ((origClientRef.mType == CarPlay.CLIENTTYPE_USB)
                || (origClientRef.mType == CarPlay.CLIENTTYPE_USB_WIFI)) {
                if (mBtCarPlayAddr == null) {
                    startSession(origClientRef, false);
                }
            }
        }
    }

    /**
     * The method of set night mode for CarPlay.
     *
     * @param mode night or day mode.
     */
    public void setNightMode(boolean mode) {
        if (mCarPlayClient != null) {
            mCarPlayClient.setNightMode(mode);
        }
        if (supportUiModeChange()
            && getUiModeFromSetting() == UI_MODE_AUTO) {
            LogUtil.info(TAG, "setNightMode: " + mode);
            int uiMode = CpConst.CarPlayAppearanceMode.APPEARANCEMODE_DARK.ordinal();
            int uiSetting = CpConst.CarPlayAppearanceSetting.APPEARANCESETTING_AUTOMATIC.ordinal();
            if (!mode) {
                uiMode = CpConst.CarPlayAppearanceMode.APPEARANCEMODE_LIGHT.ordinal();
            }
            if (mCarPlayClient != null) {
                mCarPlayClient.setUiAppearanceMode(CarPlay.SCREEN_TYPE_MAIN, uiMode, uiSetting);
            }
        }
    }

    /**
     * The method of set limited UI mode for CarPlay.
     *
     * @param mode limited or not.
     */
    public void setLimitedUi(boolean mode) {
        if (mInputManager != null) {
            // CACDF-52349.
            // ingore same mode status repeatly set Limited UI.
            if (mSetLimitedUiStatus == mode) {
                LogUtil.info(TAG, "setLimitedUi ingore same mode status repeatly");
                return;
            }
            try {
                mInputManager.setLimitedUi(mode);
            } catch (Exception ex) {
                LogUtil.info(TAG, "carPlayShow Exception");
            }
            mSetLimitedUiStatus = mode;
        }
    }

    /**
     * The method is solving hardkey event.
     * @param keyEvent  CarPlay Play Key Type
     * @param ispressed true is pressed, false is released
     */
    public void hardKeyEvent(int keyEvent, boolean ispressed) {
        // Once you got playKey object, you can use it to send PlayKey input's.
        LogUtil.info(TAG, "hardKeyEvent mPlayKey = " + mPlayKey
            + " keyEvent = " + keyEvent + " ispressed = " + ispressed);
        if (mPlayKey != null) {
            try {
                mPlayKey.sendInput(keyEvent, ispressed);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * The method is solving CarPlay Telephone Key Type event.
     * @param keyEvent  CarPlay Telephone Key Type
     * @param ispressed true is pressed, false is released
     */
    public void phoneKeyEvent(int keyEvent, boolean ispressed) {
        // Once you got playKey object, you can use it to send PlayKey input's.
        LogUtil.info(TAG, "phoneKeyEvent keyEvent = " + keyEvent
            + " ispressed = " + ispressed + " mTelKey = " + mTelKey);
        if (mTelKey != null) {
            try {
                mTelKey.sendInput(keyEvent, ispressed); //Pressed
                // mPlayKey.sendInput(CarPlayPlayKey.KEY_HOME, false); //Released
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * the method is used for Knob Event.
     * @param knobKey  knob key[KEY_BACK/KEY_HOME/KEY_SELECT]
     * @param positionX X coordinate.
     * @param positionY Y coordinate.
     * @param wheelMovement wheel movement.
     */
    public void carPlayKnobEvent(int knobKey, int positionX, int positionY, int wheelMovement) {
        LogUtil.info(TAG, "carPlayKnobEvent knobKey = " + knobKey
            + " x = " + positionX + " y = " + positionY + " wheelMovement = " + wheelMovement);
        LogUtil.info(TAG, "mCarPlayKnob = " + mCarPlayKnob);
        if (mCarPlayKnob != null) {
            try {
                mCarPlayKnob.sendInput(knobKey, positionX, positionY, wheelMovement);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * the method is used for Knob Event.
     */
    public void carPlayKnobLeftEvent() {
        LogUtil.info(TAG, "carPlayKnobLeftEvent");
        LogUtil.info(TAG, "mCarPlayKnob = " + mCarPlayKnob);
        if (mCarPlayKnob != null) {
            try {
                mCarPlayKnob.knobTurnLeft();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * the method is used for Knob Event.
     */
    public void carPlayKnobRightEvent() {
        LogUtil.info(TAG, "carPlayKnobRightEvent");
        LogUtil.info(TAG, "mCarPlayKnob = " + mCarPlayKnob);
        if (mCarPlayKnob != null) {
            try {
                mCarPlayKnob.knobTurnRight();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * the method is used for Knob Event.
     */
    public void carPlayKnobSelectEvent(boolean pressed) {
        LogUtil.info(TAG, "carPlayKnobSelectEvent pressed=" + pressed);
        LogUtil.info(TAG, "mCarPlayKnob = " + mCarPlayKnob);
        if (mCarPlayKnob != null) {
            try {
                mCarPlayKnob.knobSelect(pressed);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * this function launches Siri application on the CarPlay screen.
     * @param siriAction SIRI_PREWARM is 1, SIRI_BTNUP is 3, SIRI_BTNDOWN is 2
     */
    public void siriLaunch(int siriAction) {
        LogUtil.info(TAG,"siriAction = " + siriAction);
        mStackEventHandler.siriLaunch(siriAction);
        mCarPlayClient.siriLaunch(siriAction);
    }

    /**
     * set surface when surface creat.
     * @param surface [description]
     */
    public void carPlayInitSurface(Surface surface) {
        LogUtil.info(TAG, "carPlayInitSurface");
        if (mCarPlayClient == null && surface == null) {
            LogUtil.info(TAG, "carPlayShow carplay not connected " + surface);
            return;
        }
        mSurface = surface;
        // int returnvalue =  mCarPlay.setRenderingSurface(mSurface);
        LogUtil.info(TAG, "carPlayInitSurface end");
    }

    /**
     * Adding in WindowManager Solution.
     * Only direct to CarPalyStackEvetnHandler, to recording show activity started,
     * to avoid WinMgrSurface not coming letting to black screen.
     */
    public void showActivityStarted() {
        // for black screen failsafe.
        mStackEventHandler.screenShow();
    }

    /**
     * The carPlayShow of the class.
     */
    public void carPlayShow(SurfaceData surfaceData) {
        LogUtil.info(TAG, "carPlayShow");
        if (mCarPlayClient == null || surfaceData == null) {
            LogUtil.info(TAG, "carPlayShow carplay not connected " + surfaceData);
            // CACDF-74273, May connect timeout or session closed immeditately after session established.
            // even we start hide WinMgr surface after connect timeout or session closed,
            // but hide cmd may not be executed before surface created.
            // so we need check if session already closed after surface created.
            if (mCarPlayManager != null) {
                mCarPlayManager.hideWinMgrSurface();
            }
            return;
        }
        LogUtil.info(TAG, "carPlayShow   mIsScreenWillShow=" + mIsScreenWillShow);

        // the screen request may coming at the same time with WinMgerSurface.
        synchronized (mSurfaceLock) {
            // for black screen failsafe.
            mStackEventHandler.screenShow();

            mIsScreenWillShow = SCREEN_NOT_AUTOMATIC_SHOW;

            mSurfaceState = SURFACE_STATE_SHOW;

            // clear failsafe flag.
            mStartReleaseScreenCount = 0;

            mSurface = surfaceData.getSurface();

            LogUtil.info(TAG, "carPlayShow mIsStackWaitingSurface = " + mIsStackWaitingSurface);
            if (!mIsStackWaitingSurface) {
                LogUtil.info(TAG, "carPlayShow end without setsurface");
                // return;
            }

            int returnvalue =  mCarPlayClient.setRenderingSurface(mSurface, CarPlay.SCREEN_TYPE_MAIN);

            setIsStackWaitingSurface(false);

            try {
                mResourceManager.screenResource().available();
            } catch (Exception ex) {
                LogUtil.info(TAG, "carPlayShow Exception");
            }
            LogUtil.info(TAG, "carPlayShow end ");
        }
    }


    /**
     * set surface to stack.
     */
    public void respScreenResRequest() {

        try {
            Thread.currentThread().sleep(TIME_GAP_RESOURCE_REQ_RESP);
        } catch (Exception ex) {
            LogUtil.info(TAG, "sleep Exception");
        }

        LogUtil.info(TAG, "respScreenResRequest");

        if (mCarPlayClient == null) {
            LogUtil.info(TAG, "respScreenResRequest mCarPlayClient is null");
            return;
        }
        int returnvalue =  mCarPlayClient.setRenderingSurface(mSurface, CarPlay.SCREEN_TYPE_MAIN);

        try {
            mResourceManager.screenResource().available();
        } catch (Exception ex) {
            LogUtil.info(TAG, "respScreenResRequest Exception");
        }
        LogUtil.info(TAG, "respScreenResRequest end ");
    }

    /**
     * notify carplay surface destoryed.
     */
    public void carPlaySurfaceDestoryed() {
        mStackEventHandler.surfaceDestoryed();
    }

    /**
     * CACDF-29507.
     * workaround for no disableBluetooth for bt phone -> carplay phone.
     * In the special case, screen will borrow until bt phone end or screen unborrow.
     */
    public boolean getIsScreenInBorrowNever() {
        LogUtil.info(TAG, "getIsScreenInBorrowNever mIsBtPhoneCalling = " + mIsBtPhoneCalling);
        if (mIsBtPhoneCalling == 1) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * The app launch of the class.
     */
    public void appLaunch(int app) {
        if (mCarPlayClient == null) {
            // failsafe for CACDF-25392.
            LogUtil.info(TAG, "appLaunch mCarPlayClient = null");
            CarPlayConnect.getInstance().onSessionAbort();
            return;
        }
        LogUtil.info(TAG, "appLaunch app = " + app);

        // this is for black screen failsafe.
        mStackEventHandler.requestUiCalled();

        // CACDF-27541.
        // the flag only used to block screen request from iPhone when screen nice-to-have.
        // (screen nice-to-have: surface will launch early by DMM) during connecting.
        // so, the flag need clear when applaunch.
        mIsScreenWillShow = SCREEN_NOT_AUTOMATIC_SHOW;

        // CACDF-134607.
        // Set variable to initial value.
        mIgnoreResourceReq = false;

        if (app == CpStackConst.STACK_APP_HOME) {
            int err = mCarPlayClient.appLaunch(CarPlay.APP_HOME, mOnAppLaunched);
            if (err != 0) {
                LogUtil.info(TAG, "launch home fail!");
            }
        } else if (app == CpStackConst.STACK_APP_MUSIC) {
            int err = mCarPlayClient.appLaunch(CarPlay.APP_NOWPLAYING, mOnAppLaunched);
            if (err != 0) {
                LogUtil.info(TAG, "launch music fail!");
            }
        } else if (app == CpStackConst.STACK_APP_NOWPLAING) {
            int err = mCarPlayClient.appLaunch(CarPlay.APP_HOME, mOnAppLaunched);
            if (err != 0) {
                LogUtil.info(TAG, "launch now playing fail!");
            }
        } else if (app == CpStackConst.STACK_APP_PHONE) {
            int err = mCarPlayClient.appLaunch(CarPlay.APP_PHONE, mOnAppLaunched);
            if (err != 0) {
                LogUtil.info(TAG, "launch phone fail!");
            }
        } else if (app == CpStackConst.STACK_APP_DEFAULT) {
            int err = mCarPlayClient.appLaunch(CarPlay.APP_HOME, mOnAppLaunched);
            if (err != 0) {
                LogUtil.info(TAG, "launch default fail!");
            }
        }
    }


    /**
     * The launchHome of the class.
     */
    public void launchHome() {
        LogUtil.info(TAG, "launch Home");

        try {
            int err = mResourceManager.screenResource()
                .release(CarPlayResourceManager.TRANSFER_UNTAKE);
            if (err != 0) {
                LogUtil.info(TAG, "launchApp fail!");
            }
        } catch (Exception ex) {
            LogUtil.info(TAG, "take Exception");
        }

        try {
            Thread.currentThread().sleep(SLEEP_TIME_300);
        } catch (Exception ex) {
            LogUtil.info(TAG, "sleep Exception");
        }

        if (mCarPlayClient != null) {
            int err = mCarPlayClient.appLaunch(CarPlay.APP_HOME, mOnAppLaunched);
            if (err != 0) {
                LogUtil.info(TAG, "launchApp fail!");
            }
        }
    }

    private CommandCompletionCallback mOnAppLaunched = new CommandCompletionCallback() {
        public void onComplete(Object userContext, int status) {
            LogUtil.info(TAG, "AppLauched successfully");
        }
    };

    /**
     * need to set the variable to the initial value after ign off.
     */
    public void vehicleIgnOff() {
        mIgnoreResourceReq = false;
    }

    /**
     * Receive notification of whether ignore screen resource request.
     * reqflag: 1:true , 0:false
     */
    public void setIgnoreResourceReq(boolean reqflag) {
        LogUtil.info(TAG, "get setIgnoreResourceReq :" + reqflag);
        mIgnoreResourceReq = reqflag;
    }

    /**
     * The hide of the class.
     */
    public void screenHide() {
        LogUtil.info(TAG, "screenHide, mSurfaceState = " + mSurfaceState);

        // mCarPlay.setRenderingSurface(null);

        mSurface = null;

        // for black screen failsafe.
        mStackEventHandler.screenHide();

        if (mSurfaceState == SURFACE_STATE_NEED_RELAUNCH) {
            // screen request already received before view release completed.
            Message msg = mStackEventHandler.getStackEventHandler().obtainMessage(
                CpStackConst.STACK_EVENT_RESOURCE_REQUESTED,
                CpStackConst.STACK_EVENT_NOTIFIY_SCREEN_STARTED,
                0);
            mStackEventHandler.getStackEventHandler().sendMessage(msg);

            return;
        }

        mSurfaceState = SURFACE_STATE_HIDE;
    }

    /**
     * The surface start release.
     */
    public void screenStartRelease() {
        LogUtil.info(TAG, "screenStartRelease mSurfaceState = "
            + mSurfaceState);

        if (mSurfaceState == SURFACE_STATE_SHOW) {
            mSurfaceState = SURFACE_STATE_START_RELEASE;
        }
    }

    /**
     * The backcamera on,stop the confirm timer.
     */
    public void backCameraOn() {
        LogUtil.info(TAG, "backCameraOn");
        // fail safe for screen black.
        mStackEventHandler.screenBorrowCalled();
    }

    /**
     * The method of received onConfigurationChanged.
     */
    public void onConfigurationChanged() {
        if (supportUiModeChange()) {
            int uiModeValue = getUiModeFromSetting();
            LogUtil.info(TAG, "onConfigurationChanged uiModeValue: " + uiModeValue
                + " mPrevUiModeValue: " + mPrevUiModeValue);
            if (uiModeValue != mPrevUiModeValue) {
                mPrevUiModeValue = uiModeValue;
                int uiMode = CpConst.CarPlayAppearanceMode.APPEARANCEMODE_DARK.ordinal();
                int uiSetting = CpConst.CarPlayAppearanceSetting.APPEARANCESETTING_ALWAYS.ordinal();
                if (uiModeValue == UI_MODE_AUTO) {
                    if (!CarPlayAccessoryInfo.getInstance().getNightMode()) {
                        uiMode = CpConst.CarPlayAppearanceMode.APPEARANCEMODE_LIGHT.ordinal();
                    }
                    uiSetting = CpConst.CarPlayAppearanceSetting.APPEARANCESETTING_AUTOMATIC.ordinal();
                } else if (uiModeValue == UI_MODE_LIGHT)  {
                    uiMode = CpConst.CarPlayAppearanceMode.APPEARANCEMODE_LIGHT.ordinal();
                    uiSetting = CpConst.CarPlayAppearanceSetting.APPEARANCESETTING_USERCHOICE.ordinal();
                } else if (uiModeValue == UI_MODE_DARK)  {
                    uiMode = CpConst.CarPlayAppearanceMode.APPEARANCEMODE_DARK.ordinal();
                    uiSetting = CpConst.CarPlayAppearanceSetting.APPEARANCESETTING_USERCHOICE.ordinal();
                } else {
                    LogUtil.info(TAG, "config changed, SystemSettingsService is error, set DARK mode ALWAYS.");
                }
                if (mCarPlayClient != null) {
                    mCarPlayClient.setUiAppearanceMode(CarPlay.SCREEN_TYPE_MAIN, uiMode, uiSetting);
                } else if (mCarPlayClientTemp != null) {
                    mCarPlayClientTemp.setUiAppearanceMode(CarPlay.SCREEN_TYPE_MAIN, uiMode, uiSetting);
                }
            }
        }
    }

    /**
     * The take of the class.
     */
    public void take() {
        LogUtil.info(TAG, "take");

        // mSurface = null;

        if (mResourceManager != null) {

            CarPlayResourceManager.ResourceChange screenChange
                = new ScreenResource.Change(
                CarPlayResourceManager.TRANSFER_TAKE,
                CarPlayResourceManager.PRIORITY_USER,
                CarPlayResourceManager.CONSTRAINT_ANYTIME,
                CarPlayResourceManager.CONSTRAINT_ANYTIME,
                CarPlayResourceManager.BorrowID_PhoneCall);

            screenInTaken = true;

            try {
                mResourceManager.screenResource().acquire(screenChange);
            } catch (Exception ex) {
                LogUtil.info(TAG, "take Exception");
            }
        }
    }

    private boolean supportUiModeChange() {
        boolean ret = false;
        if (mCarPlayManager != null) {
            ret = mCarPlayManager.supportUiModeChange();
        }
        return ret;
    }

    private int getUiModeFromSetting() {
        int ret = 0;
        if (mCarPlayManager != null) {
            ret = mCarPlayManager.getUiModeFromSetting();
        }
        return ret;
    }

    /**
     * Start CarPlay session in Async mode.
     */
    private int startSession(CarPlayClient client, boolean isConnectedByIap) {

        if (mCarPlay == null || client == null) {
            LogUtil.info(TAG, "startSession client is not exist");
            return -1;
        }

        stopBonjourComingConfirmTimer();

        // Start CarPlay session for this device.
        mCarPlayClientTemp = client;
        try {

            mStartRetureValue = -1;

            mStartRetureValue = client.start(client.mClientId, isConnectedByIap);
            LogUtil.info(TAG, " session start calling exist, retValue = " + mStartRetureValue
                + " isConnectedByIap = " + isConnectedByIap);

            // CACDF-52207.
            // Firstly, the following Exception will be catched if start() be called overlapped.
            // In current implementation, the overlapped called cannot be avoid.
            // If wireless cp connection continuous failed, the Exception times may reached to 5 times.
            // In order to trigger the Recovery more accurate.
            // The mSessionStartExceptionCnt need be clear in the timing.
            mSessionStartExceptionCnt = 0;

            if (0 == mStartRetureValue) {
                LogUtil.info(TAG, "session start completed mUnReceiveSessionStartCount: "
                    + mUnReceiveSessionStartCount);
                mUnReceiveSessionStartCount++;
                if (mUnReceiveSessionStartCount >= UNRECEIVE_SESSION_START_MAX_CNT) {
                    Message msg = mStackEventHandler.getStackEventHandler().obtainMessage(
                        CpStackConst.STACK_EVENT_CHECK_EXIT_PROCESS);
                    mStackEventHandler.getStackEventHandler().sendMessageDelayed(msg, CARPLAY_CHECK_RECEIVE_START);
                }
                return 0;
            } else {
                // if (isRetry) {
                //    CarPlayConnect.getInstance().onSessionEstablishFailed();
                //    mStartCarPlaySession = false;
                //    mBtCarPlayAddr = null;
                // }

                return -1;
            }
            /*else {
                LogUtil.info(TAG, "CarPlay.FAILURE");

                CarPlayConnect.getInstance().onSessionEstablishFailed();

                return CarPlay.FAILURE;
            }*/
        } catch (Exception ex) {
            LogUtil.info(TAG, ex.toString());

            mSessionStartExceptionCnt++;
            LogUtil.info(TAG, "CarPlay start Exception count = " + mSessionStartExceptionCnt);
            if (mSessionStartExceptionCnt >= SESSION_START_EXCEPTION_MAX_CNT) {
                startStackRecovery();
                mSessionStartExceptionCnt = 0;
            }

            return ERROR_CODE_2;
        }
    }

    /**
     * Check if need exit process.
     */
    public void checkNeedExitProcess() {
        LogUtil.info(TAG, "checkNeedExitProcess  mUnReceiveSessionStartCount= " + mUnReceiveSessionStartCount);
        if (mUnReceiveSessionStartCount >= UNRECEIVE_SESSION_START_MAX_CNT) {
            startStackRecovery();
            mUnReceiveSessionStartCount = 0;
        }
    }

    /**
     * Start Stack Recovery.
     */
    public void startStackRecovery() {
        LogUtil.info(TAG, "startStackRecovery");

        try {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    // kill smartprojection directly.
                    if (mCarPlayManager != null) {
                        mCarPlayManager.forceExitProcess();
                    }
                }
            }).start();
        } catch (Exception ex) {
            LogUtil.info(TAG, "startStackRecovery Exception");
        }
    }

    /**
     *  This method is used to set HeadUnit Bluetooth address.
     *
     */
    public void setAccessoryBtAddr(String btAddr) {
        LogUtil.info(TAG, "setAccessoryBtAddr btAddr " + btAddr);

        mAccessoryBtAddr = btAddr;
    }

    /**
     *  This method is used to get HeadUnit Bluetooth address.
     *
     */
    public String getAccessoryBtAddr() {
        LogUtil.info(TAG, "getAccessoryBtAddr btAddr " + mAccessoryBtAddr);

        return mAccessoryBtAddr;
    }

    /**
     * Get info of whether has get vehicle bt addr.
     * @return true or false
     */
    public boolean checkBtAddrAvailable() {
        return ((mCarPlay != null) || !(mAccessoryBtAddr.equals("11:22:33:44:55:66")));
    }

    /**
     *  This method is used to set HeadUnit Bluetooth address.
     *
     */
    public void nativeBtPhoneStopped() {
        LogUtil.info(TAG, "nativeBtPhoneStopped");

        mIsBtPhoneCalling = 0;

        if (mCarPlayClient == null) {
            LogUtil.info(TAG, "carplay not connected");
            return;
        }

        CpConst.ResourceStatus lastScreenStatus = mStackEventHandler.getCurResourceState(
            CpConst.CarPlayResource.CARPLAY_RESOURCE_SCREEN);;
        if (lastScreenStatus == CpConst.ResourceStatus.RESOURCE_IN_BORROW_NEVER) {
            // do nothing.
        } else if (lastScreenStatus == CpConst.ResourceStatus.RESOURCE_IN_BORROW_USER) {
            releaseResource(CarPlayResourceManager.SCREEN, CarPlayResourceManager.TRANSFER_UNBORROW,
                CpConst.BorrowType.BORROW_TYPE_PHONE.ordinal());
            // borrow user.
        } else if (lastScreenStatus == CpConst.ResourceStatus.RESOURCE_IN_NICE_TO_HAVE) {
            releaseResource(CarPlayResourceManager.SCREEN, CarPlayResourceManager.TRANSFER_UNBORROW,
                CpConst.BorrowType.BORROW_TYPE_PHONE.ordinal());
            // requestUI.
            appLaunch(CpStackConst.STACK_APP_DEFAULT);
        } else {
            releaseResource(CarPlayResourceManager.SCREEN, CarPlayResourceManager.TRANSFER_UNBORROW,
                CpConst.BorrowType.BORROW_TYPE_PHONE.ordinal());
        }

        LogUtil.info(TAG, "mLastAudioStatus : " + mLastAudioStatus);
        releaseResource(CarPlayResourceManager.AUDIO, CarPlayResourceManager.TRANSFER_UNBORROW,
                CpConst.BorrowType.BORROW_TYPE_PHONE.ordinal());
        if (mLastAudioStatus == CpConst.ResourceStatus.RESOURCE_IN_BORROW_USER) {
            // borrow user.
        } else if (mLastAudioStatus == CpConst.ResourceStatus.RESOURCE_IN_NICE_TO_HAVE) {
            // play cmd need be sent after phone ended
            mStackEventHandler.setPlayReSendFlag();
        } else {
            // do nothing.
        }

        boolean turnByTurnState = false;
        if (CarPlayNaviFocusManager.getInstance().getNativeNaviStatus()) {
            turnByTurnState = true;
        }

        int speechMode = CarPlayResourceManager.SPEECH_NONE;
        if (mIsNativeVrActived) {
            speechMode = CarPlayResourceManager.SPEECH_RECOGNIZING;
        }

        try {
            mResourceManager.changeAppState(
                speechMode, // speechMode
                false, // phoneCallState
                turnByTurnState);//turnByTurnState
        } catch (Exception ex) {
            LogUtil.info(TAG, "phoneFocus().release()Exception:" + ex);
            return;
        }
    }

    /*
     * Get Screen Diagonal Size
     */
    private double getScreenDiagonalSize() {
        WindowManager wm = (WindowManager) mContext.getSystemService(Context.WINDOW_SERVICE);
        Display display = wm.getDefaultDisplay();
        DisplayMetrics disPlayMetrics = new DisplayMetrics();
        display.getRealMetrics(disPlayMetrics);

        float xinch = disPlayMetrics.widthPixels / disPlayMetrics.xdpi;
        float yinch = disPlayMetrics.heightPixels / disPlayMetrics.ydpi;
        return Math.sqrt(Math.pow(xinch,2) + Math.pow(yinch,2));
    }

    /**
     * Init video configuration.
     */
    private void initConfiguration() {
        String huConfiguration = SystemProperties.get(DEBUG_HU_CONFIGURATION, MP_1024);
        String huGen3ScreenConfiguration = SystemProperties.get(DEBUG_GEN3_CP_8_4_INCH_CONFIG, "");
        ViewArea viewArea = new ViewArea();
        LogUtil.info(TAG, "init configuration:" + huConfiguration
            + " " + huGen3ScreenConfiguration);
        if (huConfiguration.equals(MP_1024)) {
            LogUtil.info(TAG, "MP SCREEN 8.4");
            mScreenWidth = MP_SCREEN_WIDTH_8_4;
            mScreenHeight = MP_SCREEN_HEIGHT_8_4;
            mScreenPhysicalWidth = MP_SCREEN_PHYSICAL_WIDTH_8_4;
            mScreenPhysicalHeight = MP_SCREEN_PHYSICAL_HEIGHT_8_4;
        } else if (huConfiguration.equals(MP_1920)) {
            LogUtil.info(TAG, "MP SCREEN 10.1");
            mScreenWidth = MP_SCREEN_WIDTH_MP_10_1;
            mScreenHeight = MP_SCREEN_HEIGHT_MP_10_1;
            mScreenPhysicalWidth = MP_SCREEN_PHYSICAL_WIDTH_MP_10_1;
            mScreenPhysicalHeight = MP_SCREEN_PHYSICAL_HEIGHT_MP_10_1;
        } else if (huConfiguration.equals(TORO_1280)) {
            LogUtil.info(TAG, "BEV/TORO SCREEN 7.0");
            mScreenWidth = BEV_SCREEN_WIDTH_7_0;
            mScreenPhysicalWidth = BEV_SCREEN_PHYSICAL_WIDTH_7_0;
            if (mIsSupportViewArea) {
                mScreenHeight = BEV_SCREEN_HEIGHT_7_0;
                mScreenPhysicalHeight = BEV_SCREEN_PHYSICAL_HEIGHT_7_0;
            } else {
                mScreenHeight = BEV_SCREEN_NOVIEW_AREA_HEIGHT_7_0;
                mScreenPhysicalHeight = BEV_SCREEN_NOVIEW_AREA_PHYSICAL_HEIGHT_7_0;
            }
            viewArea.widthPixel = BEV_VIEW_AREA_WIDTH_7_0;
            viewArea.heightPixel = BEV_VIEW_AREA_HEIGHT_7_0;
            viewArea.originX = BEV_SCREEN_ORIGIN_XPIXELS_7_0;
            viewArea.originY = BEV_SCREEN_ORIGIN_YPIXELS_7_0;
        } else if (huConfiguration.equals(TORO_1200)) {
            LogUtil.info(TAG, "BEV SCREEN 10.01");
            mScreenWidth = BEV_SCREEN_WIDTH_TORO_10_1;
            mScreenHeight = BEV_SCREEN_HEIGHT_TORO_10_1;
            mScreenPhysicalWidth = BEV_SCREEN_PHYSICAL_WIDTH_TORO_10_1;
            mScreenPhysicalHeight = BEV_SCREEN_PHYSICAL_HEIGHT_TORO_10_1;
        } else if (huConfiguration.equals(BEV_1920)) {
            LogUtil.info(TAG, "BEV/TORO SCREEN 10.25");
            mScreenWidth = BEV_SCREEN_WIDTH_10_25;
            mScreenHeight = BEV_SCREEN_HEIGHT_10_25;
            mScreenPhysicalWidth = BEV_SCREEN_PHYSICAL_WIDTH_10_25;
            mScreenPhysicalHeight = BEV_SCREEN_PHYSICAL_HEIGHT_10_25;
        }

        if (huGen3ScreenConfiguration.equals(DEBUG_GEN3_CP_8_4_INCH_ENABLE)) {
            LogUtil.info(TAG, "GEN3 HDCC/DT/DS/DJ/D2 SCREEN 8.4");
            mScreenWidth = GEN3_SCREEN_WIDTH_8_4;
            mScreenPhysicalWidth = GEN3_SCREEN_PHYSICAL_WIDTH_8_4;

            if (mIsSupportViewArea) {
                mScreenHeight = GEN3_SCREEN_HEIGHT_8_4;
                mScreenPhysicalHeight = GEN3_SCREEN_PHYSICAL_HEIGHT_8_4;
            } else {
                mScreenHeight = GEN3_SCREEN_NOVIEW_AREA_HEIGHT_8_4;
                mScreenPhysicalHeight = GEN3_SCREEN_NOVIEW_AREA_PHYSICAL_HEIGHT_8_4;
            }
            viewArea.widthPixel = GEN3_VIEW_AREA_WIDTH_8_4;
            viewArea.heightPixel = GEN3_VIEW_AREA_HEIGHT_8_4;
            viewArea.originX = GEN3_SCREEN_ORIGIN_XPIXELS_8_4;
            viewArea.originY = GEN3_SCREEN_ORIGIN_YPIXELS_8_4;
        }
        mViewArea[0] = viewArea;
    }

    /**
     * Initializes CarPlay session.
     * You can start receive DeviceManager and CarPlay events after this.
     */
    public int initializeSession() {
        try {
            int status;
            // Create CarPlay session.s
            mCarPlay = new CarPlay();
            status = mCarPlay.create(mCarPlayDelegate, null);
            if (status != CarPlay.SUCCESS) {
                LogUtil.info(TAG, "CarPlay Service create fail");
                return status;
            }

            setAAudioDeviceId();
            LogUtil.info(TAG, "CarPlay Service create success");
        } catch (Exception ex) {
            LogUtil.info(TAG, "initializeSession CarPlay create " + ex.toString());
            mCarPlay = null;
            return CarPlay.FAILURE;
        }

        return CarPlay.SUCCESS;
    }

    /**
     * set Audio Device Info.
     */
    public void setAAudioDeviceId() {
        LogUtil.info(TAG,"setAAudioDeviceId");
        if (mContext != null) {
            AudioManager audioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
            if (audioManager == null) {
                LogUtil.info(TAG,"setAAudioDeviceId audioManager is null");
                return;
            }
            AudioDeviceInfo[] devices = audioManager.getDevices(AudioManager.GET_DEVICES_ALL);
            CarPlayAudioDeviceInfo audioInfo = new CarPlayAudioDeviceInfo();
            int count = 0;
            for (AudioDeviceInfo device:devices) {
                LogUtil.info(TAG, "setAAudioDeviceId-----initContext-No." + count + "---, id="
                    + device.getId() + ", addr=" + device.getAddress() + ", type=" + device.getType());
                count++;
                if (device.getAddress().equals("BUS05_INFO_TEL_8")) {
                    LogUtil.info(TAG,"setAAudioDeviceId 8k : " + device.getId());
                    audioInfo.setAAudioDeviceId(device.getId(), CarPlayAudioDeviceInfo.TYPE_PHONE_8K);
                } else if (device.getAddress().equals("BUS02_INFO_TEL_16")) {
                    LogUtil.info(TAG,"setAAudioDeviceId 16k : " + device.getId());
                    audioInfo.setAAudioDeviceId(device.getId(), CarPlayAudioDeviceInfo.TYPE_PHONE_16K);
                } else if (device.getAddress().equals("BUS03_INFO_TEL_24")) {
                    LogUtil.info(TAG,"setAAudioDeviceId 24k : " + device.getId());
                    audioInfo.setAAudioDeviceId(device.getId(), CarPlayAudioDeviceInfo.TYPE_PHONE_24K);
                } else if (device.getAddress().equals("BUS07_INFO_TEL_32")) {
                    LogUtil.info(TAG,"setAAudioDeviceId 32k : " + device.getId());
                    audioInfo.setAAudioDeviceId(device.getId(), CarPlayAudioDeviceInfo.TYPE_PHONE_32K);
                } else if (device.getAddress().equals("BUS08_INFO_TEL_48")) {
                    LogUtil.info(TAG,"setAAudioDeviceId 48k : " + device.getId());
                    audioInfo.setAAudioDeviceId(device.getId(), CarPlayAudioDeviceInfo.TYPE_PHONE_48K);
                } else if (device.getAddress().equals("BUS09_INFO_TEL_VR")) {
                    LogUtil.info(TAG,"setAAudioDeviceId siri : " + device.getId());
                    audioInfo.setAAudioDeviceId(device.getId(), CarPlayAudioDeviceInfo.TYPE_SIRI);
                } else if (device.getAddress().equals("BUS04_INFO_VR")) {
                    LogUtil.info(TAG,"setAAudioDeviceId navi : " + device.getId());
                    audioInfo.setAAudioDeviceId(device.getId(), CarPlayAudioDeviceInfo.TYPE_NAVI);
                } else if (device.getAddress().equals("BUS01_INFO_NAVI")) {
                    LogUtil.info(TAG,"setAAudioDeviceId alter : " + device.getId());
                    audioInfo.setAAudioDeviceId(device.getId(), CarPlayAudioDeviceInfo.TYPE_ALERT);
                } else if (device.getAddress().equals("BUS00_ENT")) {
                    LogUtil.info(TAG,"setAAudioDeviceId media : " + device.getId());
                    audioInfo.setAAudioDeviceId(device.getId(), CarPlayAudioDeviceInfo.TYPE_MUSIC);
                } else if (device.getAddress().equals("BUS01_INFO_TEL_REC")
                        && device.getType() == AudioDeviceInfo.TYPE_BUS) {
                    LogUtil.info(TAG,"setAAudioDeviceId phone record : " + device.getId());
                    audioInfo.setAAudioDeviceId(device.getId(), CarPlayAudioDeviceInfo.TYPE_PHONE_REC);
                }
            }
            try {
                if (mCarPlay != null) {
                    mCarPlay.setAAudioDeviceId(audioInfo);
                }
            } catch (Exception ex) {
                LogUtil.info(TAG, "setAAudioDeviceId Exception " + ex.toString());
            }
        }
        LogUtil.info(TAG,"setAAudioDeviceId end");
    }

    /**
     * Get Stack Listen Port.
     */
    public int getListenPort() {
        int port = 0;
        if (mCarPlay == null) {
            return port;
        }
        try {
            port = mCarPlay.getListenPort();
            LogUtil.info(TAG, "getListenPort port: " + port);
        } catch (Exception ex) {
            LogUtil.info(TAG, "invoke available Exception");
        }
        return port;
    }

    /**
     * Get public key.
     */
    public String getPairingIdentity() {
        String publicKey = "/pair-setup";
        if (mCarPlay == null) {
            return publicKey;
        }
        try {
            publicKey = mCarPlay.getPairingIdentity();
            LogUtil.info(TAG, "getPairingIdentity publicKey: " + publicKey);
        } catch (Exception ex) {
            LogUtil.info(TAG, "invoke available Exception");
        }
        return publicKey;
    }


    /**
     * Get CarplayStack version.
     */
    public String getCarplayStackVersion() {
        String version = null;
        if (mCarPlay == null) {
            return version;
        }
        try {
            version = mCarPlay.getSourceVersion();
            LogUtil.info(TAG, "getCarplayStackVersion carplayStack version : " + version);
        } catch (Exception ex) {
            LogUtil.info(TAG, "invoke available Exception");
        }
        return version;
    }

    /**
     * CarPlay delegate Handler.
     */
    private CarPlayDelegate mCarPlayDelegate = new CarPlayDelegate() {
        @Override
        public void onClientNotification(Object userContext, int notification, CarPlayClient client,
                CarPlayInputManager inputManager, CarPlayResourceManager resourceManager) {

            LogUtil.info(TAG, "onClientNotification notification=" + notification);

            final CarPlayClient clientPersist = client;
            final CarPlayInputManager inputManagerPersist = inputManager;
            final CarPlayResourceManager resourceManagerPersist = resourceManager;
            final int notificationPersist = notification;

            Runnable clientNotificationHandler = new Runnable() {
                @Override
                public void run() {
                    switch (notificationPersist) {
                        case CarPlay.CLIENT_CONNECTED://1
                            saveClientToMap(clientPersist);
                            break;
                        case CarPlay.CLIENT_DISCONNECTED://2
                            onClientDisconnected(clientPersist);
                            break;
                        default:
                            break;
                    }
                    CarPlayConnect.getInstance().onClientNotification(notification, client);
                }
            };

            mHandler.post(clientNotificationHandler);

            switch (notificationPersist) {
                case CarPlay.CLIENT_SESSION_STARTED://4
                    onClientSessionStarted(clientPersist, inputManagerPersist, resourceManagerPersist);
                    break;
                case CarPlay.CLIENT_SESSION_STOPPED://5
                    onClientSessionStopped(clientPersist);
                    break;
                default:
                    break;
            }
        }

        @Override
        public void onSetInputMode(Object userContext, int inputMode,
                CarPlayInputManager.InputDevice inputDevice) {
            LogUtil.info(TAG, "onSetInputMode inputMode = " + inputMode);
        }

        @Override
        public void onDisableBluetooth(Object userContext, byte [] macAddress) {
            LogUtil.info(TAG, "onDisableBluetoothh");
            if (mCarPlayClient == null) {
                LogUtil.info(TAG, "CarPlay Session already disconnected");
                return;
            }

            Message msg = mStackEventHandler.getStackEventHandler().obtainMessage(
                CpStackConst.STACK_EVENT_DISABLE_BLUETOOTH,
                mIsBtPhoneCalling,
                0,
                macAddress);
            mStackEventHandler.getStackEventHandler().sendMessage(msg);
        }

        @Override
        public int onResourceRequest(Object userContext, int resource, int requestType,
            int sampleRate, int vocoderInfo) {
            if (mCarPlayClient == null) {
                LogUtil.info(TAG, "CarPlay Session already disconnected");
                return 0;
            }

            final int resourcePersist = resource;


            if (resourcePersist == AUDIO_RESOURCE_TYPE) {
                LogUtil.info(TAG, "onResourceRequest audio requestType = " + requestType
                    + " sampleRate = " + sampleRate + " vocoderInfo = " + vocoderInfo);
                int[] data = new int[MSG_NUMBER];
                data[0] = requestType;
                data[1] = sampleRate;
                data[2] = vocoderInfo;

                Message msg = mStackEventHandler.getStackEventHandler().obtainMessage(
                    CpStackConst.STACK_EVENT_RESOURCE_REQUESTED_VERSION2,
                    resource,
                    0,
                    data);
                mStackEventHandler.getStackEventHandler().sendMessage(msg);

                return CarPlayResourceManager.STATUS_AVAILABLE;

                // return mStackEventHandler.resourceRequest(resourcePersist,
                //      requestType, sampleRate, vocoderInfo);

            } else if (resourcePersist == SCREEN_RESOURCE_TYPE) {

                LogUtil.info(TAG, "onResourceRequest screen resource = "
                    + resourcePersist
                    + " mSurfaceState = "
                    + mSurfaceState);

                //CACDF-134607
                //screen off->backcamera on->backcamera off->screen on,do not send resource request during this process.
                LogUtil.info(TAG, "onResourceRequest need ignore screen resource request = " + mIgnoreResourceReq);
                if (mIgnoreResourceReq == true) {
                    //CACDF-141550.
                    //ignore screen resource request,and clear flag.
                    mIgnoreResourceReq = false;
                    return CarPlayResourceManager.STATUS_BUSY;
                }

                LogUtil.info(TAG, "onResourceRequest screen mIsStackWaitingSurface = "
                    + getIsStackWaitingSurface());

                LogUtil.info(TAG, "onResourceRequest screen mIsScreenWillShow = " + mIsScreenWillShow);
                if (mIsScreenWillShow == SCREEN_AUTOMATIC_SHOW) {
                    // The screen request is triggerred by onClientSessionStarted.
                    // So, ignore the request.
                    LogUtil.info(TAG, "onResourceRequest screen mIsScreenWillShow = " + mIsScreenWillShow);
                    if (mIsScreenWillShow == SCREEN_AUTOMATIC_SHOW) {
                        // The screen request is triggerred by onClientSessionStarted.
                        // So, ignore the request.
                        mStackEventHandler.startWaitingSurface();
                        LogUtil.info(TAG, "return busy status to Apple firstly");
                        mIsStackWaitingSurface = true;
                        mStartReleaseScreenCount = 0;
                        return CarPlayResourceManager.STATUS_BUSY;
                    }
                }

                // the screen request may coming at the same time with WinMgerSurface.
                synchronized (mSurfaceLock) {
                    if (mSurfaceState == SURFACE_STATE_HIDE) {
                        mStackEventHandler.startWaitingSurface();
                        // stop native view confirm timer.
                        // when start request cp screen.
                        mStackEventHandler.stopNativeViewConfirmTimer();
                        Message msg = mStackEventHandler.getStackEventHandler().obtainMessage(
                            CpStackConst.STACK_EVENT_RESOURCE_REQUESTED,
                            resourcePersist,
                            0);
                        mStackEventHandler.getStackEventHandler().sendMessage(msg);

                        LogUtil.info(TAG, "return busy status to Apple firstly");
                        mIsStackWaitingSurface = true;

                        // native ui -> start siri.
                        // receive tear down after release screen when siri end.
                        // mSurfaceState will be set SURFACE_STATE_START_RELEASE.
                        // lead to cp screen can't show when start siri.
                        // so, when can't show cp twice countinuly,
                        // set mSurfaceState = SURFACE_STATE_HIDE.
                        mStartReleaseScreenCount++;
                        if (mStartReleaseScreenCount == NATIVE_UI_START_SIRI_COUNT) {
                            mSurfaceState = SURFACE_STATE_HIDE;
                            mStartReleaseScreenCount = 0;
                            LogUtil.info(TAG, "native ui start siri error");
                        }
                        mStartReleaseScreenCount = 0;
                        return CarPlayResourceManager.STATUS_BUSY;
                    } else {
                        LogUtil.info(TAG, "surface is availeable, but return busy status");
                        if (mSurfaceState == SURFACE_STATE_START_RELEASE) {
                            mStackEventHandler.startWaitingSurface();

                            // the screen request is early before view released completed.
                            mSurfaceState = SURFACE_STATE_NEED_RELAUNCH;
                            LogUtil.info(TAG, "return busy status to Apple firstly");
                            mIsStackWaitingSurface = true;

                            // native ui -> start siri.
                            // receive tear down after release screen when siri end.
                            // mSurfaceState will be set SURFACE_STATE_START_RELEASE.
                            // lead to cp screen can't show when start siri.
                            // so, when can't show cp twice countinuly,
                            // set mSurfaceState = SURFACE_STATE_HIDE.
                            mStartReleaseScreenCount++;
                            if (mStartReleaseScreenCount == NATIVE_UI_START_SIRI_COUNT) {
                                mSurfaceState = SURFACE_STATE_HIDE;
                                mStartReleaseScreenCount = 0;
                                LogUtil.info(TAG, "native ui start siri error");
                            }
                            return CarPlayResourceManager.STATUS_BUSY;
                        }

                        // this is for black screen failsafe.
                        mStackEventHandler.surfaceStartShowing();

                        Message msg = mStackEventHandler.getStackEventHandler().obtainMessage(
                            CpStackConst.STACK_EVENT_RESOURCE_REQUESTED,
                            resourcePersist,
                            1);
                        mStackEventHandler.getStackEventHandler().sendMessage(msg);

                        setIsStackWaitingSurface(false);
                        return CarPlayResourceManager.STATUS_BUSY;
                    }
                }
            }
            return 0;
        }

        @Override
        public void onResourceChange(Object userContext, int screen, int audio, int permScreen, int permAudio) {
            if (mCarPlayClient == null) {
                LogUtil.info(TAG, "CarPlay Session already disconnected");
                return;
            }

            int[] data = new int[CpConst.MSG_RESOURCE_SIZE];
            data[CpConst.MSG_SCREEN_ENTITY_FOOT] = screen;
            data[CpConst.MSG_AUDIO_ENTITY_FOOT] = audio;
            data[CpConst.MSG_PERSCREEN_ENTITY_FOOT] = permScreen;
            data[CpConst.MSG_PERAUDIO_ENTITY_FOOT] = permAudio;

            LogUtil.info(TAG, "iPhone resource Changed: screenEntity = "
                + data[CpConst.MSG_SCREEN_ENTITY_FOOT]
                + " audioEntity = "
                + data[CpConst.MSG_AUDIO_ENTITY_FOOT]
                + " perscreen = "
                + data[CpConst.MSG_PERSCREEN_ENTITY_FOOT]
                + " peraudio = "
                + data[CpConst.MSG_PERAUDIO_ENTITY_FOOT]);

            Message msg = mStackEventHandler.getStackEventHandler().obtainMessage(
                CpStackConst.STACK_EVENT_RESOURCE_CHANGED, data);
            mStackEventHandler.getStackEventHandler().sendMessage(msg);
        }

        @Override
        public void onAppStateChanged(Object userContext, int phoneEntity,
            int tbtEntity, int speechEntity, int speechMode) {
            if (mCarPlayClient == null) {
                LogUtil.info(TAG, "CarPlay Session already disconnected");
                return;
            }

            LogUtil.info(TAG, "AppState changed [ phoneEntity = "
                    + phoneEntity
                    + " tbtEntity = "
                    + tbtEntity
                    + " speechEntity = "
                    + speechEntity
                    + "speechMode"
                    + speechMode
                    + " ]");

            // direct to CpAppStateManager module, not through stack handler.
            mStackEventHandler.appStateChanged(phoneEntity,
                tbtEntity, speechEntity, speechMode);
        }

        @Override
        public void onLauchNativeUI(Object userContext, String requestedUi) {
            if (mCarPlayClient == null) {
                LogUtil.info(TAG, "CarPlay Session already disconnected");
                return;
            }

            LogUtil.info(TAG, "onLauchNativeUI = " + requestedUi);

            Message msg = mStackEventHandler.getStackEventHandler().obtainMessage(
                CpStackConst.STACK_EVENT_NATIVE_UI_LAUNCH);
            mStackEventHandler.getStackEventHandler().sendMessage(msg);
        }

        @Override
        public void onDuckAudio(Object userContext, int durationMsec, int volumedB) {
            if (mCarPlayClient == null) {
                LogUtil.info(TAG, "CarPlay Session already disconnected");
                return;
            }

            final int durationMsecPersist = durationMsec;
            final int volumedBPersist = volumedB;

            LogUtil.info(TAG, "onDuckAudio durationMsec = "
                + durationMsecPersist
                + " volumedB = "
                + volumedBPersist);

            mIsInDuck = true;

            Message msg = mStackEventHandler.getStackEventHandler().obtainMessage(
                CpStackConst.STACK_EVENT_DUCK_AUDIO,
                durationMsecPersist,
                volumedBPersist);
            mStackEventHandler.getStackEventHandler().sendMessage(msg);
        }

        @Override
        public void onUnDuckAudio(Object userContext, int durationMsec) {
            if (mCarPlayClient == null) {
                LogUtil.info(TAG, "CarPlay Session already disconnected");
                return;
            }

            final int durationMsecPersist = durationMsec;
            mDurationMsec = durationMsec;

            LogUtil.info(TAG, "onUnDuckAudio durationMsec = "
                + durationMsecPersist);

            mIsInDuck = false;

            Message msg = mStackEventHandler.getStackEventHandler().obtainMessage(
                CpStackConst.STACK_EVENT_UNDUCK_AUDIO,
                durationMsecPersist, 0);
            mStackEventHandler.getStackEventHandler().sendMessage(msg);
        }

        @Override
        public void onIAP2MessageReceived(Object userContext, byte [] iAP2Data) {
            if (mCarPlayClient == null) {
                LogUtil.info(TAG, "CarPlay Session already disconnected");
                return;
            }

            // LogUtil.info(TAG, "onIAP2MessageReceived iAP2Data : " + Arrays.toString(iAP2Data));
            CarPlayTransport.getInstance().sendMsgToNative(CARPLAY_TRANSPORT_WIFI, iAP2Data);
        }

        @Override
        public void onNotification(Object userContext, int carplayNotification,
            int param1, int param2, int param3) {
            if (mCarPlayClient == null) {
                LogUtil.info(TAG, "CarPlay Session already disconnected");
                return;
            }

            LogUtil.info(TAG, "onNotification Callback received Notification = "
                + carplayNotification
                + " param1 = "
                + param1
                + " param2 = "
                + param2
                + " param3 = "
                + param3);

            // CACDF-26094.
            // screen resource request may received after srceen teardown in only 3ms.
            // we should return busy for the screen resource request.
            // and trigger surface request again after screen hide.
            // isScreenNeedRelease() meaning in CarPlay or TempCarPlay, not borrow.
            if (carplayNotification == CpStackConst.NOTIFY_SCREEN_STOPPED) {
                // CACDF-64607.
                // Add additional conditon: screen state is show.
                // In order to avoid setting when screen state is already hide.
                if (mStackEventHandler.isScreenNeedRelease()
                    && (mSurfaceState == SURFACE_STATE_SHOW)) {
                    mSurfaceState = SURFACE_STATE_START_RELEASE;
                }
            }

            int[] data = new int[MSG_NUMBER];
            data[0] = param1;
            data[1] = param2;
            data[2] = param3;
            Message msg = mStackEventHandler.getStackEventHandler().obtainMessage(
                CpStackConst.STACK_EVENT_NOTIFICATION,
                carplayNotification,
                0,
                data);
            mStackEventHandler.getStackEventHandler().sendMessage(msg);
        }

        @Override
        public void onClientMacAddrRecv(Object userContext, byte[] clientMac) {
            if (clientMac != null) {
                LogUtil.info(TAG, "onClientMacAddrRecv clientMac : " + Arrays.toString(clientMac));
                mStackEventHandler.onCpClientMacAddrRecv(clientMac);
            }
        }

        @Override
        public void onUiContextChanged(Object userContext, int contextUrl) {
        }

        @Override
        public void onSupportFeaturesUpdate(Object userContext, int supportsFeatures) {
            LogUtil.info(TAG,"onSupportFeaturesUpdate supportsFeatures: " + supportsFeatures);
            mIsSupportViewArea = isFeatureSupported(supportsFeatures, CarPlay.FEATURE_VIEWAREAS);
            mStackEventHandler.onSupportFeaturesUpdate(supportsFeatures);
        }

        @Override
        public void onSuggestUi(Object userContext, int inUrl) {
        }

        @Override
        public void onEnhancedSiriParamsUpdate(Object userContext, int inMode, String inLanguage) {
        }

        @Override
        public void onAuxInUpdateState(Object userContext, int state) {
        }

        @Override
        public void onScreenProcessErr(Object userContext) {
        }

        @Override
        public void onRequestViewArea(Object userContext, int viewAreaIndex) {
        }

        @Override
        public CarPlay.InfoMsg onInfoRequest(Object userContext, InfoMsgId msgType) {

            CarPlay.InfoMsg cpInfo = new CarPlay.InfoMsg();
            switch (msgType) {
                case INFOMSG_BLUETOOTHIDS: {
                    cpInfo.mbluetoothId = mAccessoryBtAddr;
                    LogUtil.info(TAG, "onInfoRequest mAccessoryBtAddr " + mAccessoryBtAddr);
                    break;
                }
                case INFOMSG_DEVICEID: {
                    cpInfo.mDeviceId = mAccessoryBtAddr;
                    break;
                }
                case INFOMSG_DISPLAYS: {
                    initConfiguration();
                    LogUtil.info(TAG, "mScreenWidth = " + mScreenWidth
                            + " mScreenHeight = " + mScreenHeight
                            + " mScreenPhysicalWidth = " + mScreenPhysicalWidth
                            + " mScreenPhysicalHeight = " + mScreenPhysicalHeight);

                    int uiMode = CarPlay.APPEARANCEMODE_DARK;
                    int uiSetting = CarPlay.APPEARANCESETTING_ALWAYS;
                    if (supportUiModeChange()) {
                        mPrevUiModeValue = getUiModeFromSetting();
                        boolean nightMode = CarPlayAccessoryInfo.getInstance().getNightMode();
                        LogUtil.info(TAG, "startSession mPrevUiModeValue: " + mPrevUiModeValue
                                + "nightMode: " + nightMode);
                        if (mPrevUiModeValue == UI_MODE_AUTO) {
                            if (!nightMode) {
                                uiMode = CarPlay.APPEARANCEMODE_LIGHT;
                            }
                            uiSetting = CarPlay.APPEARANCESETTING_AUTOMATIC;
                        } else if (mPrevUiModeValue == UI_MODE_LIGHT) {
                            uiMode = CarPlay.APPEARANCEMODE_LIGHT;
                            uiSetting = CarPlay.APPEARANCESETTING_USERCHOICE;
                        } else if (mPrevUiModeValue == UI_MODE_DARK) {
                            uiMode = CarPlay.APPEARANCEMODE_DARK;
                            uiSetting = CarPlay.APPEARANCESETTING_USERCHOICE;
                        } else {
                            // do nothing
                            LogUtil.info(TAG, "INFOMSG_DISPLAYS, SystemSettingsService is error, set DARK mode ALWAYS");
                        }
                    }
                    cpInfo.mDisPlayInfo.mDisplayFeatures = CarPlay.DISPLAYFEATURES_HIGHFIDELITYTOUCH
                                        | CarPlay.DISPLAYFEATURES_KNOBS;
                    cpInfo.mDisPlayInfo.mEnabledFeatures = CarPlay.FEATURE_VIEWAREAS;

                    //TODO if not support UI MODE, need to double check here.
                    // CACAQ-20204 Remove Map Appearance support for HDCC/DT/RU.
                    CarPlay.AppearanceMode appearanceMode =
                            new CarPlay.AppearanceMode(uiMode, uiSetting);
                    String uuid = getUuid();
                    if (uuid == null) {
                        generateUuid();
                        uuid = getUuid();
                    }
                    LogUtil.info(TAG, "startSession uuid: " + uuid);
                    cpInfo.mDisPlayInfo.setScreenInfo(mScreenHeight, mScreenWidth, mScreenPhysicalHeight,
                            mScreenPhysicalWidth, FRAMES_PER_SEC, uuid, appearanceMode);
                    LogUtil.info(TAG, "viewAreas length:" + mViewArea.length);
                    cpInfo.mDisPlayInfo.setViewAreaInfo(mViewArea.length, 0, false, mViewArea, null);
                    break;
                }
                case INFOMSG_EXTENDEDFEATURES: {
                    cpInfo.mExtendedFeature = CarPlay.EXTENDEDFEATURE_VOCODERINFO;
                    LogUtil.info(TAG, "mExtendedFeature = " + cpInfo.mExtendedFeature + ", " + cpInfo);
                    break;
                }
                case INFOMSG_FIRMWAREREVISION: {
                    CarPlayVehicleConfigData data = CarPlayVehicleConfigData.getInstance();
                    cpInfo.mFiremwareRevision = data.getFwRevision();
                    break;
                }
                case INFOMSG_HARDWAREREVISION: {
                    CarPlayVehicleConfigData data = CarPlayVehicleConfigData.getInstance();
                    cpInfo.mHardwareRevision = data.getHwRevision();
                    break;
                }
                case INFOMSG_HIDDEVICES: {
                    String vehicleType = SystemProperties.get(
                        DEBUG_VEHICLE_TYPE, "500BEV");
                    LogUtil.info(TAG, "onInfoRequest vehicleType " + vehicleType);

                    cpInfo.mHidDevicesInfo.keyMask = CarPlay.BIT(CarPlayInputManager.TOUCHSCREEN)
                            | CarPlay.BIT(CarPlayInputManager.TELKEYS)
                            | CarPlay.BIT(CarPlayInputManager.PLAYKEYS)
                            | CarPlay.BIT(CarPlayInputManager.KNOB);

                    sLogicalYMax = Resources.getSystem().getDisplayMetrics().heightPixels;
                    sLogicalXMax = Resources.getSystem().getDisplayMetrics().widthPixels;

                    cpInfo.mHidDevicesInfo.setTouchScreenInfo(COUNTRY_CODE, VENDOR_ID, PRODUCT_ID,
                            sLogicalXMin, SCREEN_WIDTH, sLogicalYMin, SCREEN_HEIGHT);

                    int playKeyMask = CarPlay.BIT(CarPlayPlayKey.KEY_NEXTTRACK)
                            | CarPlay.BIT(CarPlayPlayKey.KEY_PREVTRACK)
                            | CarPlay.BIT(CarPlayPlayKey.KEY_PLAY);
                    cpInfo.mHidDevicesInfo.setPlayKeyInfo(COUNTRY_CODE, VENDOR_ID, PRODUCT_ID, playKeyMask);


                    int telKeyMask = 0;
                    int isUniqueCoreSteeringWheel
                            = VehicleDataProvider.getInstance(mContext).getUniqueCoreSteeringWheelStatus();
                    if (vehicleType.equals("RAM-Classic")
                            || (vehicleType.equals("RAM2500")
                            && isUniqueCoreSteeringWheel == VehicleConst.ABSENT)
                            || (vehicleType.equals("RAM3500")
                            && isUniqueCoreSteeringWheel == VehicleConst.ABSENT) 
                            || (vehicleType.equals("HDCC")
                            && isUniqueCoreSteeringWheel == VehicleConst.ABSENT)) {
                        telKeyMask = CarPlay.BIT(CarPlayTelephoneKey.KEY_FLASH)
                                | CarPlay.BIT(CarPlayTelephoneKey.KEY_MUTE);
                    } else {
                        telKeyMask = CarPlay.BIT(CarPlayTelephoneKey.KEY_DROP)
                                | CarPlay.BIT(CarPlayTelephoneKey.KEY_HOOKSWITCH)
                                | CarPlay.BIT(CarPlayTelephoneKey.KEY_MUTE);
                    }

                    cpInfo.mHidDevicesInfo.setTelephoneKeyInfo(COUNTRY_CODE, VENDOR_ID, PRODUCT_ID,
                            telKeyMask);
                    if (!vehicleType.equals("500BEV") && !vehicleType.equals("Ducato")
                        && !vehicleType.equals("Tipo") && !vehicleType.equals("ArgoX")
                        && !vehicleType.equals("376") && !vehicleType.equals("M189")
                        && !vehicleType.equals("M182") && !vehicleType.equals("M240")
                        && !vehicleType.equals("Giulia") && !vehicleType.equals("Stelvio")
                        && !vehicleType.equals("AR965")) {
                        cpInfo.mHidDevicesInfo.setKnobInfo(COUNTRY_CODE, VENDOR_ID, PRODUCT_ID,0,1);
                    }
                    break;
                }
                case INFOMSG_HIDLANGUAGES: {
                    // CACSS-11594, Add Languages info for GEN4
                    String[] hidLanguages = {"it_IT", "de_DE", "en_GB", "es_ES", "fr_FR", "pt_PT", "pl_PL",
                        "nl_NL", "pt_BR", "tr_TR", "es_MX", "en_US", "en_CA", "ru_RU", "zh_CN", "ja_JP",
                        "ko_KR", "ar_EG", "cs_CZ", "sk_SK", "hu_HU", "hi_IN", "Df_DF", "fr_CA"};
                    cpInfo.setHidLaunguages(hidLanguages);
                    break;
                }
                case INFOMSG_LIMITEDUIELEMENTS: {
                    // CACSS-11594, Gen4 only support LIMITED_UI_INFO_5
                    cpInfo.mLimitedUiElements = LIMITED_UI_INFO_5;
                    break;
                }
                case INFOMSG_LIMITEDUI: {
                    mSetLimitedUiStatus = CarPlayAccessoryInfo.getInstance().getLimitedUi();
                    LogUtil.info(TAG, "limitedUi : " + mSetLimitedUiStatus);
                    cpInfo.mSupportLimitedUi = mSetLimitedUiStatus;
                    break;
                }
                case INFOMSG_MANUFACTURER: {
                    CarPlayVehicleConfigData data = CarPlayVehicleConfigData.getInstance();
                    cpInfo.mManufacturer = data.getManufacturer();
                    break;
                }
                case INFOMSG_MODELNAME: {
                    CarPlayVehicleConfigData data = CarPlayVehicleConfigData.getInstance();
                    cpInfo.mModelName = data.getCpModel();
                    break;
                }
                case INFOMSG_NIGHTMODE: {
                    LogUtil.info(TAG, "night mode : " + CarPlayAccessoryInfo.getInstance().getNightMode());
                    cpInfo.mNightMode = CarPlayAccessoryInfo.getInstance().getNightMode();
                    break;
                }
                case INFOMSG_OEMICONPATH: {
                    String oemIconPath = "/system/etc/devicemirror/ic_oemicon_carplay_";
                    String sizeWithSmall = "_104.png";
                    String vehicleBrand = getVehicleBrand();
                    String oemIconPathWithSmall = oemIconPath + vehicleBrand.toLowerCase() + sizeWithSmall;
                    cpInfo.mOemIconPath = oemIconPathWithSmall;
                    break;
                }
                case INFOMSG_OEMICONS: {
                    String vehicleBrand = getVehicleBrand();

                    String oemIconPath = "/system/etc/devicemirror/ic_oemicon_carplay_";
                    // CACDF-115205 Changed OEM icon size to 120/180/256
                    String sizeWithSmall = "_104.png";
                    String sizeWithSmallLarger = "_120.png";
                    String sizeWithMiddle = "_180.png";
                    String sizeWithLarge = "_256.png";
                    String oemIconPathWithSmall = oemIconPath + vehicleBrand.toLowerCase() + sizeWithSmall;
                    String oemIconPathWithSmallLarger = oemIconPath + vehicleBrand.toLowerCase() + sizeWithSmallLarger;
                    String oemIconPathWithMiddle = oemIconPath + vehicleBrand.toLowerCase() + sizeWithMiddle;
                    String oemIconPathWithLarge = oemIconPath + vehicleBrand.toLowerCase() + sizeWithLarge;

                    CarPlay.OemIcon[] oemIcons = {
                        new CarPlay.OemIcon(OEM_ICON_104_SIZE, OEM_ICON_104_SIZE, true, oemIconPathWithSmall),
                        new CarPlay.OemIcon(OEM_ICON_120_SIZE, OEM_ICON_120_SIZE, true, oemIconPathWithSmallLarger),
                        new CarPlay.OemIcon(OEM_ICON_180_SIZE, OEM_ICON_180_SIZE, true, oemIconPathWithMiddle),
                        new CarPlay.OemIcon(OEM_ICON_256_SIZE, OEM_ICON_256_SIZE, true, oemIconPathWithLarge)
                    };
                    cpInfo.mOemIcons = new CarPlay.OemIcon[oemIcons.length];
                    for (int i = 0; i < oemIcons.length; i++) {
                        cpInfo.mOemIcons[i] = new CarPlay.OemIcon();
                        cpInfo.mOemIcons[i].copyIcon(oemIcons[i]);
                    }
                    break;
                }
                case INFOMSG_OEMICONLABEL: {
                    cpInfo.mOemIconLabel = getVehicleBrand();
                    break;
                }
                case INFOMSG_OEMICONVISIBLE: {
                    cpInfo.mOemIconVisible = true;
                    break;
                }
                case INFOMSG_OSINFO: {
                    cpInfo.mOsInfo = "Android 10.0.1 arm64";
                    break;
                }
                case INFOMSG_RIGHTHANDDRIVE: {
                    cpInfo.mRightHandDrive = false;
                    break;
                }
                case INFOMSG_BUTTONINFO: {
                    int buttonlocation = BUTTON_LOCATION_STEERINGWHEEL;
                    int pressDuration = BUTTON_PRESS_DURATION_SHORT;
                    cpInfo.setButtonInfo(buttonlocation, pressDuration);
                    break;
                }
                case INFOMSG_ACCESSORYENABLEDFEATURES: {
                    cpInfo.mEnabledFeatures = CarPlay.FEATURE_VIEWAREAS;
                    break;
                }
                case INFOMSG_UICONTEXTNOWONDISPLAYURLS: {
                    cpInfo.mNowOnDisPlayUiContextUrls = 0;
                    break;
                }
                case INFOMSG_MODES: {
                    cpInfo.mModesInfo = getModesInfo();
                    break;
                }
                default:
                    // do nothing
                    break;
            }
            return cpInfo;
        }
    };

    private boolean isFeatureSupported(int setFeature, int feature) {
        return (feature & setFeature) == feature;
    }

    /**
     * get modes information.
     */
    public CarPlay.ModesInfo getModesInfo() {
        boolean phoneCallActive = false;
        if (CarPlayAppStateChange.getInstance().getBtPhoneActive()) {
            phoneCallActive = true;
        }

        boolean turnByTurnActive = false;
        if (CarPlayNaviFocusManager.getInstance().getNativeNaviStatus()) {
            turnByTurnActive = true;
        }

        boolean nativeVrActive = false;
        if (CarPlayNaviVrManager.getInstance().getNativeVrStatus()) {
            nativeVrActive = true;
        }
        boolean isTomTomActive = false;
        if (CarPlayNaviVrManager.getInstance().getTomTomStatus()) {
            isTomTomActive = true;
        }

        int speechMode = CarPlayResourceManager.SPEECH_NONE;

        mLastAudioStatus = mStackEventHandler.getCurResourceState(
                CpConst.CarPlayResource.CARPLAY_RESOURCE_AUDIO);

        CarPlayStartInfo audioStartInfo = mStackEventHandler.getLastResourceState(
                CpConst.CarPlayResource.CARPLAY_RESOURCE_AUDIO);

        int audioTransfer;
        int audioTransferPriority;
        int audioTakeConstraint;
        int audioBorrowOrUnborrowConstraint;
        String audioBorrowID = "";

        mIsBtPhoneCalling = 0;

        CarPlayResourceManager.PermanentResource permAudioResource = null;
        CarPlayResourceManager.PermanentResource permScreenResource = null;
        boolean isFirstConnCp = false;
        if (mCarPlayManager != null) {
            isFirstConnCp = mCarPlayManager.checkIsFirstConnCp();
        }
        // if both bt audio and bt phone active, bt phone has high priority.
        if (phoneCallActive) {
            mIsBtPhoneCalling = 1;
            audioTransfer = CarPlayResourceManager.TRANSFER_BORROW;
            audioTransferPriority = CarPlayResourceManager.PRIORITY_USER;
            audioTakeConstraint = CarPlayResourceManager.CONSTRAINT_INVALID;
            audioBorrowOrUnborrowConstraint = CarPlayResourceManager.CONSTRAINT_NEVER;
            permAudioResource = new CarPlayResourceManager.PermanentResource(CarPlayResourceManager.ENTITY_ACCESSORY,
                        CarPlayResourceManager.CONSTRAINT_USER, CarPlayResourceManager.CONSTRAINT_ANYTIME);
            audioBorrowID = CarPlayResourceManager.BorrowID_PhoneCall;
            speechMode = CarPlayResourceManager.SPEECH_SPEAKING;
        } else if (CarPlayAppStateChange.getInstance().getBtAudioActive()) {
            audioTransfer = CarPlayResourceManager.TRANSFER_TAKE;
            audioTransferPriority = CarPlayResourceManager.PRIORITY_NICETOHAVE;
            audioTakeConstraint = CarPlayResourceManager.CONSTRAINT_ANYTIME;
            audioBorrowOrUnborrowConstraint = CarPlayResourceManager.CONSTRAINT_ANYTIME;
            permAudioResource = new CarPlayResourceManager.PermanentResource(CarPlayResourceManager.ENTITY_ACCESSORY,
                        CarPlayResourceManager.CONSTRAINT_ANYTIME, CarPlayResourceManager.CONSTRAINT_ANYTIME);
        } else {
            audioTransfer = audioStartInfo.mainAudioTransfer;
            audioTransferPriority = audioStartInfo.mainAudioTransferInfo.transferPriorityValue;
            audioTakeConstraint = audioStartInfo.mainAudioTransferInfo.takeConstraintValue;
            audioBorrowOrUnborrowConstraint =
                    audioStartInfo.mainAudioTransferInfo.borrowOrUnborrowConstraintValue;

            if (audioTransfer == CarPlayResourceManager.TRANSFER_TAKE) {
                if (audioTransferPriority == CarPlayResourceManager.PRIORITY_NICETOHAVE) {
                    if (isFirstConnCp) {
                        LogUtil.info(TAG, "first connected, permAudioResource set to accessory");
                        permAudioResource = new CarPlayResourceManager.PermanentResource(CarPlayResourceManager.ENTITY_ACCESSORY,
                            CarPlayResourceManager.CONSTRAINT_ANYTIME, CarPlayResourceManager.CONSTRAINT_ANYTIME);
                    } else {
                        LogUtil.info(TAG, "permAudioResource set to controller");
                        permAudioResource = new CarPlayResourceManager.PermanentResource(CarPlayResourceManager.ENTITY_CONTROLLER,
                            CarPlayResourceManager.CONSTRAINT_ANYTIME, CarPlayResourceManager.CONSTRAINT_ANYTIME);
                    }
                } else {
                    LogUtil.info(TAG, "permAudioResource set to accessory");
                    if (audioTakeConstraint == CarPlayResourceManager.CONSTRAINT_INVALID){
                        audioTakeConstraint = CarPlayResourceManager.CONSTRAINT_USER;
                    }
                    permAudioResource = new CarPlayResourceManager.PermanentResource(CarPlayResourceManager.ENTITY_ACCESSORY,
                        audioTakeConstraint, CarPlayResourceManager.CONSTRAINT_ANYTIME);
                }
            } else if (audioTransfer == CarPlayResourceManager.TRANSFER_BORROW) {
                if (nativeVrActive) {
                    speechMode = CarPlayResourceManager.SPEECH_SPEAKING;
                } else {
                    // do nothing.
                }
                if (isTomTomActive) {
                    audioBorrowID = CarPlayResourceManager.BorrowID_NativeVR;
                } else {
                    int borrowType = mStackEventHandler.getCurrrentBorrowType(
                        CpConst.CarPlayResource.CARPLAY_RESOURCE_AUDIO);
                    audioBorrowID = borrowTypeToId(borrowType);
                }

                int lastUserModeState = CarPlayLastUserMode.getInstance()
                    .getLastUserModeState(CpConst.CarPlayResource.CARPLAY_RESOURCE_AUDIO);
                if (CarPlayLastUserMode.LAST_USER_MODE_STATE_ENABLED == lastUserModeState) {
                    permAudioResource = new CarPlayResourceManager.PermanentResource(CarPlayResourceManager.ENTITY_CONTROLLER,
                        audioTakeConstraint, audioBorrowOrUnborrowConstraint);
                } else {
                    permAudioResource = new CarPlayResourceManager.PermanentResource(CarPlayResourceManager.ENTITY_ACCESSORY,
                        CarPlayResourceManager.CONSTRAINT_USER, CarPlayResourceManager.CONSTRAINT_ANYTIME);
                }
                LogUtil.info(TAG, "permAudioResource speechMode: " + speechMode + " audioBorrowID: " + audioBorrowID + " lastUserModeState :" + lastUserModeState);
            }
        }
        if (null == permAudioResource) {
            permAudioResource = new CarPlayResourceManager.PermanentResource(CarPlayResourceManager.ENTITY_ACCESSORY,
                        CarPlayResourceManager.CONSTRAINT_USER, CarPlayResourceManager.CONSTRAINT_ANYTIME);
        }

        LogUtil.info(TAG, "audioStartInfo"
                + " transfer = " + audioTransfer
                + " priority = " + audioTransferPriority
                + " take_constraint = " + audioTakeConstraint
                + " borrow_constraint = " + audioBorrowOrUnborrowConstraint);

        CarPlayStartInfo screenStartInfo = mStackEventHandler.getLastResourceState(
                CpConst.CarPlayResource.CARPLAY_RESOURCE_SCREEN);

        int screenTransfer;
        int screenTransferPriority;
        int screenTakeConstraint;
        int screenBorrowOrUnborrowConstraint;
        String screenBorrowID = "";

        if (phoneCallActive) {
            screenTransfer = CarPlayResourceManager.TRANSFER_BORROW;
            screenTransferPriority = CarPlayResourceManager.PRIORITY_USER;
            screenTakeConstraint = CarPlayResourceManager.CONSTRAINT_INVALID;
            screenBorrowOrUnborrowConstraint = CarPlayResourceManager.CONSTRAINT_NEVER;
            screenBorrowID = CarPlayResourceManager.BorrowID_PhoneCall;
            speechMode = CarPlayResourceManager.SPEECH_SPEAKING;
        } else {
            screenTransfer = screenStartInfo.screenTransfer;
            screenTransferPriority = screenStartInfo.screenTransferInfo.transferPriorityValue;
            screenTakeConstraint = screenStartInfo.screenTransferInfo.takeConstraintValue;
            screenBorrowOrUnborrowConstraint =
                    screenStartInfo.screenTransferInfo.borrowOrUnborrowConstraintValue;
            if (screenTransfer == CarPlayResourceManager.TRANSFER_TAKE) {
                if (screenTransferPriority == CarPlayResourceManager.PRIORITY_NICETOHAVE) {
                    if (isFirstConnCp) {
                        LogUtil.info(TAG, "first connected, permAudioResource set to accessory");
                        permScreenResource = new CarPlayResourceManager.PermanentResource(CarPlayResourceManager.ENTITY_ACCESSORY,
                            CarPlayResourceManager.CONSTRAINT_ANYTIME, CarPlayResourceManager.CONSTRAINT_ANYTIME);
                    } else {
                        LogUtil.info(TAG, "permAudioResource set to controller");
                        permScreenResource = new CarPlayResourceManager.PermanentResource(CarPlayResourceManager.ENTITY_CONTROLLER,
                            CarPlayResourceManager.CONSTRAINT_ANYTIME, CarPlayResourceManager.CONSTRAINT_ANYTIME);
                    }
                } else {
                    LogUtil.info(TAG, "permAudioResource set to accessory");
                    if (screenTakeConstraint == CarPlayResourceManager.CONSTRAINT_INVALID){
                        screenTakeConstraint = CarPlayResourceManager.CONSTRAINT_USER;
                    }
                    permScreenResource = new CarPlayResourceManager.PermanentResource(CarPlayResourceManager.ENTITY_ACCESSORY,
                        screenTakeConstraint, CarPlayResourceManager.CONSTRAINT_ANYTIME);
                }
            } else if (screenTransfer == CarPlayResourceManager.TRANSFER_BORROW) {
                if (nativeVrActive) {
                    speechMode = CarPlayResourceManager.SPEECH_SPEAKING;
                } else {
                    // do nothing.
                }
                if (isTomTomActive) {
                    screenBorrowID = CarPlayResourceManager.BorrowID_NativeVR;
                } else {
                    int borrowType = mStackEventHandler.getCurrrentBorrowType(
                        CpConst.CarPlayResource.CARPLAY_RESOURCE_SCREEN);
                    screenBorrowID = borrowTypeToId(borrowType);
                }

                int lastUserModeState = CarPlayLastUserMode.getInstance()
                    .getLastUserModeState(CpConst.CarPlayResource.CARPLAY_RESOURCE_SCREEN);

                //CACDF-134863 send BorrowConstraint according to isUserOperation
                LogUtil.debug(TAG, "permScreenResource screenBorrowID: " + screenBorrowID);
                if (CarPlayResourceManager.BorrowID_UINotification.equals(screenBorrowID)) {
                    boolean isUserOperation = false;
                    if (mCarPlayManager != null) {
                        isUserOperation = mCarPlayManager.isUserOperation();
                    }
                    LogUtil.debug(TAG, "permScreenResource isUserOperation: " + isUserOperation);
                    // CACDF-143567 If last mode is not CarPlay, send borrow / user to iPhone,
                    // If send borrow / nice_to_have to iPhone, iPhone will request screen resource.
                    if (!isUserOperation && (CarPlayLastUserMode.LAST_USER_MODE_STATE_ENABLED == lastUserModeState)) {
                        screenTransferPriority =
                                CpConst.CarPlayPriority.CARPLAY_PRIORITY_NICETOHAVE.ordinal();
                        screenTakeConstraint = CpConst.CarPlayPriority.CARPLAY_PRIORITY_INVALID.ordinal();
                        screenBorrowOrUnborrowConstraint =
                                CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_ANYTIME.ordinal();
                    } else {
                        screenTransferPriority = CpConst.CarPlayPriority.CARPLAY_PRIORITY_USER.ordinal();
                        screenTakeConstraint = CpConst.CarPlayPriority.CARPLAY_PRIORITY_INVALID.ordinal();
                        screenBorrowOrUnborrowConstraint =
                                CpConst.CarPlayPriority.CARPLAY_PRIORITY_USER.ordinal();
                    }
                }
                if (CarPlayLastUserMode.LAST_USER_MODE_STATE_ENABLED == lastUserModeState) {
                    permScreenResource = new CarPlayResourceManager.PermanentResource(CarPlayResourceManager.ENTITY_CONTROLLER,
                        screenTakeConstraint, screenBorrowOrUnborrowConstraint);
                } else {
                    permScreenResource = new CarPlayResourceManager.PermanentResource(CarPlayResourceManager.ENTITY_ACCESSORY,
                        CarPlayResourceManager.CONSTRAINT_USER, CarPlayResourceManager.CONSTRAINT_ANYTIME);
                }
                LogUtil.info(TAG, "permScreenResource speechMode: " + speechMode
                    + " screenBorrowID: " + screenBorrowID + " lastUserModeState :" + lastUserModeState);
            }
        }
        if (null == permScreenResource) {
            permScreenResource = new CarPlayResourceManager.PermanentResource(CarPlayResourceManager.ENTITY_ACCESSORY,
                        CarPlayResourceManager.CONSTRAINT_USER, CarPlayResourceManager.CONSTRAINT_ANYTIME);
        }

        LogUtil.info(TAG, "screenStartInfo"
                + " transfer = " + screenTransfer
                + " priority = " + screenTransferPriority
                + " take_constraint = " + screenTakeConstraint
                + " borrow_constraint = " + screenBorrowOrUnborrowConstraint);

        if (screenTransferPriority == CpConst.CarPlayPriority.CARPLAY_PRIORITY_NICETOHAVE.ordinal()) {
            mIsScreenWillShow = SCREEN_AUTOMATIC_SHOW;
        } else {
            mIsScreenWillShow = SCREEN_NOT_AUTOMATIC_SHOW;
        }

        CarPlayResourceManager.ResourceChange audioChange = new CarPlayResourceManager.ResourceChange(
                audioTransfer, audioTransferPriority,
                audioTakeConstraint, audioBorrowOrUnborrowConstraint,
                audioBorrowID);

        CarPlayResourceManager.ResourceChange screenChange = new CarPlayResourceManager.ResourceChange(
                screenTransfer, screenTransferPriority, screenTakeConstraint,
                screenBorrowOrUnborrowConstraint, screenBorrowID);
        LogUtil.info(TAG, " phoneCallActive = " + phoneCallActive
                + " turnByTurnActive = " + turnByTurnActive
                + " speechMode = " + speechMode);

        return new CarPlay.ModesInfo(phoneCallActive, turnByTurnActive, speechMode,
        audioChange, screenChange, permAudioResource, permScreenResource);
    }

    /**
     * get Vehicle brand.
     */
    public String getVehicleBrand() {
        // CACDF-109103, Show Oem Icon with vehicle Brand
        CarPlayVehicleConfigData data = CarPlayVehicleConfigData.getInstance();
        // CACDF-112089 Fix text label did not show correct.
        String vehicleBrand = data.getVehicleBrand();
        if (vehicleBrand.toUpperCase().equals(VehicleConst.VEHICLE_BRAND_CHRYSLER.toUpperCase())
                || vehicleBrand.toUpperCase().equals(VehicleConst.VEHICLE_BRAND_DODGE.toUpperCase())
                || vehicleBrand.toUpperCase().equals(VehicleConst.VEHICLE_BRAND_JEEP.toUpperCase())
                || vehicleBrand.toUpperCase().equals(VehicleConst.VEHICLE_BRAND_RAM_TRUNK.toUpperCase())
                || vehicleBrand.toUpperCase().equals(VehicleConst.VEHICLE_BRAND_FIAT.toUpperCase())
                || vehicleBrand.toUpperCase().equals(VehicleConst.VEHICLE_BRAND_RAM.toUpperCase())) {
            // do nothing
        } else {
            vehicleBrand = VehicleConst.VEHICLE_BRAND_SNA;
        }

        LogUtil.info(TAG, "the vehicleBrand is " + vehicleBrand);
        return vehicleBrand;

    }

    /**
     * invoke stack available after return busy.
     */
    public void callAvailableAfterBusy() {
        LogUtil.info(TAG, "callAvailableAfterBusy start...");
        synchronized (mCallAvaliableLock) {
            LogUtil.info(TAG, "callAvailableAfterBusy");
        }
        try {
            mResourceManager.audioResource().available();
        } catch (Exception ex) {
            LogUtil.info(TAG, "invoke available Exception");
        }
    }

    /**
     * send available resource to Apple.
     */
    public void carPlayAvailableResource(CpConst.CarPlayResource inResource, int inRequestType) {
        if (mCarPlayClient == null) {
            LogUtil.info(TAG, "carplay not connected");
            return;
        }

        LogUtil.info(TAG, "carPlayAvailableResource resource = " + inResource + " requestType = " + inRequestType);

        if (inResource == CpConst.CarPlayResource.CARPLAY_RESOURCE_SCREEN) {
            try {
                mResourceManager.screenResource().available();
            } catch (Exception ex) {
                LogUtil.info(TAG, "carPlayShow Exception");
            }
        } else {
            try {
                mResourceManager.audioResource().available(inRequestType);
            } catch (Exception ex) {
                LogUtil.info(TAG, "carPlayShow Exception");
            }
        }
    }

    /**
     * Acquire CarPlay resource.
     * Transfer of resource from Controller to Accessory.
     */
    public int acquireResource(int resource, int transfer,
        CarPlayResourceStateChange stateChange) {
        if (mCarPlayClient == null) {
            LogUtil.info(TAG, "carplay not connected");
            return -1;
        }

        String transferStr = null;
        if (transfer == CpConst.CarPlayTransfer.CARPLAY_TRANSFER_TAKE.ordinal()) {
            transferStr = "TAKE";
        } else if (transfer == CpConst.CarPlayTransfer.CARPLAY_TRANSFER_BORROW.ordinal()) {
            transferStr = "BORROW";
        }

        LogUtil.info(TAG, "acquireResource"
            + " transfer=" + transferStr
            + " transferPriority=" + stateChange.transferPriority
            + " takeConstraint=" + stateChange.takeConstraint
            + " borrowOrUnborrowConstraint=" + stateChange.borrowOrUnborrowConstraint
            + " borrowId=" + borrowTypeToId(stateChange.borrowType.ordinal()));

        if (resource == CarPlayResourceManager.AUDIO) {
            CarPlayResourceManager.ResourceChange audioChange
                = new AudioResource.Change(transfer,
                stateChange.transferPriority.ordinal(),
                stateChange.takeConstraint.ordinal(),
                stateChange.borrowOrUnborrowConstraint.ordinal(),
                borrowTypeToId(stateChange.borrowType.ordinal()));

            try {
                int status = mResourceManager.audioResource().acquire(audioChange);
                if (status != 0) {
                    LogUtil.info(TAG, "acquireResource audio fail status:" + status);
                    return status;
                } else {
                    return 0;
                }
            } catch (Exception ex) {
                LogUtil.info(TAG, "acquireResource audio Exception:" + ex);
                return -1;
            }
        } else if (resource == CarPlayResourceManager.SCREEN) {
            //CACDF-134863 send BorrowConstraint according to isUserOperation
            CarPlayResourceManager.ResourceChange screenChange = null;

            if (CpConst.BorrowType.BORROW_TYPE_UI_NOTIFICATION == stateChange.borrowType) {

                boolean isUserOperation = false;
                if (mCarPlayManager != null) {
                    isUserOperation = mCarPlayManager.isUserOperation();
                }
                LogUtil.debug(TAG, "screenChange isUserOperation: " + isUserOperation);

                if (isUserOperation) {
                    screenChange = new ScreenResource.Change(transfer,
                            CpConst.CarPlayPriority.CARPLAY_PRIORITY_USER.ordinal(),
                            CpConst.CarPlayPriority.CARPLAY_PRIORITY_INVALID.ordinal(),
                            CpConst.CarPlayPriority.CARPLAY_PRIORITY_USER.ordinal(),
                            borrowTypeToId(stateChange.borrowType.ordinal()));
                } else {
                    screenChange = new ScreenResource.Change(transfer,
                            CpConst.CarPlayPriority.CARPLAY_PRIORITY_NICETOHAVE.ordinal(),
                            CpConst.CarPlayPriority.CARPLAY_PRIORITY_INVALID.ordinal(),
                            CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_ANYTIME.ordinal(),
                            borrowTypeToId(stateChange.borrowType.ordinal()));
                }
            } else {
                screenChange = new ScreenResource.Change(transfer,
                        stateChange.transferPriority.ordinal(),
                        stateChange.takeConstraint.ordinal(),
                        stateChange.borrowOrUnborrowConstraint.ordinal(),
                        borrowTypeToId(stateChange.borrowType.ordinal()));
            }

            if (transfer == CpConst.CarPlayTransfer.CARPLAY_TRANSFER_TAKE.ordinal()) {
                // Adding in WindowManager Solution.
                // Using to hide Cp SurfaceView.
                if (mCarPlayManager != null) {
                    mCarPlayManager.hideWinMgrSurface();
                }
                screenInTaken = true;
            } else {
                // CACDF-29683.
                // may backcamera/screen/poweroff on during cp connecting.
                mIsScreenWillShow = SCREEN_NOT_AUTOMATIC_SHOW;

                // CACDF-54688.
                // record surface state start release status when start power off.
                LogUtil.info(TAG, "start screen release when send borrow cmd");
                screenStartRelease();

                // failsafe for screen black.
                mStackEventHandler.screenBorrowCalled();
            }

            try {
                int status = mResourceManager.screenResource().acquire(screenChange);
                if (status != 0) {
                    LogUtil.info(TAG, "acquireResource screen fail status:" + status);
                    if ((status == SCREEN_FAIL_STATUE_7)
                        || (status == SCREEN_FAIL_STATUE_1)) {
                        carPlayStop();
                    }
                    return status;
                } else {
                    return 0;
                }
            } catch (Exception ex) {
                LogUtil.info(TAG, "acquireResource screen Exception:" + ex);
                return -1;
            }
        } else {
            return -1;
        }
    }

    /**
     * Releases CarPlay resource.
     * Transfer of resource from Accessory to Controller.
     */
    public int releaseResource(int resource, int requestType, int borrowType) {
        if (mCarPlayClient == null) {
            LogUtil.info(TAG, "carplay not connected");
            return -1;
        }

        LogUtil.info(TAG, "releaseResource = " + resource
            + " requestType = " + requestType
            + " currentTakeStatus = " + screenInTaken
            + " borrowId = " + borrowTypeToId(borrowType));

        if ((!screenInTaken)
            && (requestType == CpConst.CarPlayTransfer.CARPLAY_TRANSFER_UNTAKE.ordinal())) {
            LogUtil.info(TAG, "ignore the unnecessory take");
            return -1;
        }

        try {
            if (resource == CarPlayResourceManager.SCREEN) {

                if (requestType == CpConst.CarPlayTransfer.CARPLAY_TRANSFER_UNBORROW.ordinal()) {
                    mIsBtPhoneCalling = 0;
                }

                CarPlayResourceManager.ResourceChange audioChange
                    = new AudioResource.Change(requestType,
                    CarPlayResourceManager.PRIORITY_INVALID,
                    CarPlayResourceManager.CONSTRAINT_INVALID,
                    CarPlayResourceManager.CONSTRAINT_INVALID,
                    borrowTypeToId(borrowType));

                return mResourceManager.screenResource().acquire(audioChange);
                // return mResourceManager.screenResource().release(requestType);
            } else if (resource == CarPlayResourceManager.AUDIO) {

                CarPlayResourceManager.ResourceChange screenChange
                    = new ScreenResource.Change(requestType,
                    CarPlayResourceManager.PRIORITY_INVALID,
                    CarPlayResourceManager.CONSTRAINT_INVALID,
                    CarPlayResourceManager.CONSTRAINT_INVALID,
                    borrowTypeToId(borrowType));

                return mResourceManager.audioResource().acquire(screenChange);
                // return mResourceManager.audioResource().release(requestType);
            } else {
                return -1;
            }
        } catch (Exception ex) {
            return CarPlay.FAILURE;
        }
    }

    /**
     * Response AudioFocus request of Stack.
     */
    public void rspAudioFocusReq(int audioType, boolean isSuccess) {
        if (null != mCarPlayClient) {
            mCarPlayClient.rspAudioFocusReq(audioType, isSuccess);
        }
    }

    /**
     * Once you got navigation focus object, you can request for focus.
     * whenever native turn-by-turn to be used.
     */
    public void requestNavigationFocus() {
        LogUtil.info(TAG, "requestNavigationFocus ");
        if (mCarPlayClient == null) {
            LogUtil.info(TAG, "carplay not connected");
            return;
        }

        // fix phone call state to none as bt phone stopped after cp connected.
        boolean phoneCallState = false;

        boolean turnByTurnState = true;

        int speechMode = CarPlayResourceManager.SPEECH_NONE;
        if (CarPlayNaviVrManager.getInstance().getNativeVrStatus()) {
            speechMode = CarPlayResourceManager.SPEECH_RECOGNIZING;
        }

        try {
            mResourceManager.changeAppState(
                speechMode, // speechMode
                phoneCallState, // phoneCallState
                turnByTurnState);//turnByTurnState
        } catch (Exception ex) {
            LogUtil.info(TAG, "request Navi Exception");
        }
    }

    /**
     * Once navigation focus transfer is successful.
     * Suppose you have navigation focus and you no longer require it you can release.
     * focus using release Api.
     */
    public void releaseNavigationFocus() {
        LogUtil.info(TAG, "releaseNavigationFocus ");
        if (mCarPlayClient == null) {
            LogUtil.info(TAG, "carplay not connected");
            return;
        }

        // fix phone call state to none as bt phone stopped after cp connected.
        boolean phoneCallState = false;

        boolean turnByTurnState = false;

        int speechMode = CarPlayResourceManager.SPEECH_NONE;
        if (CarPlayNaviVrManager.getInstance().getNativeVrStatus()) {
            speechMode = CarPlayResourceManager.SPEECH_RECOGNIZING;
        }

        try {
            mResourceManager.changeAppState(
                speechMode, // speechMode
                phoneCallState, // phoneCallState
                turnByTurnState);//turnByTurnState
        } catch (Exception ex) {
            LogUtil.info(TAG, "request Navi Exception");
        }
    }

    /**
     * get Borrow Type Id.
     */
    public String borrowTypeToId(int borrowType) {
        String borrowId = CarPlayResourceManager.BorrowID_Standby;

        if (borrowType == CpConst.BorrowType.BORROW_TYPE_BACKCAMERA.ordinal()) {
            borrowId = CarPlayResourceManager.BorrowID_BackupCamera;
        } else if (borrowType == CpConst.BorrowType.BORROW_TYPE_DISPLAY_OFF.ordinal()) {
            borrowId = CarPlayResourceManager.BorrowID_DisplayOff;
        } else if (borrowType == CpConst.BorrowType.BORROW_TYPE_STANDBY.ordinal()) {
            borrowId = CarPlayResourceManager.BorrowID_Standby;
        } else if (borrowType == CpConst.BorrowType.BORROW_TYPE_PHONE.ordinal()) {
            borrowId = CarPlayResourceManager.BorrowID_PhoneCall;
        } else if (borrowType == CpConst.BorrowType.BORROW_TYPE_NATIVE_VR.ordinal()) {
            borrowId = CarPlayResourceManager.BorrowID_NativeVR;
        } else if (borrowType == CpConst.BorrowType.BORROW_TYPE_UI_NOTIFICATION.ordinal()) {
            borrowId = CarPlayResourceManager.BorrowID_UINotification;
        } else if (borrowType == CpConst.BorrowType.BORROW_TYPE_AUDIO_OFF.ordinal()) {
            borrowId = CarPlayResourceManager.BorrowID_AudioOff;
        } else if (borrowType == CpConst.BorrowType.BORROW_TYPE_3RD_APP.ordinal()) {
            borrowId = CarPlayResourceManager.BORROWID_3RDAPP;
        }
        return borrowId;
    }
}
