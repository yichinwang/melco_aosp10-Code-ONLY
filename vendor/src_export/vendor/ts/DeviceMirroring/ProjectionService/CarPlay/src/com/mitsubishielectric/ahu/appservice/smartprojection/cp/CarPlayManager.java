/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayManager.java
/// @brief    CarPlayManager.
/// @details  CarPlayManager.
/// @version 1.0
/// @author  chaoyankai
/// @date    2018-06-13
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-13               chaoyankai         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp;

import android.content.Context;
import android.location.GpsStatus;
import android.location.GpsSatellite;
import android.location.Location;
import android.content.Intent;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.Surface;
import android.bluetooth.BluetoothSocket;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothAdapter;
import java.util.Arrays;
import java.util.Iterator;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.BroadcastReceiver;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.net.wifi.WifiInfo;
import android.text.format.Formatter;
import android.net.DhcpInfo;
import android.net.NetworkInfo;
import android.net.ConnectivityManager;
import android.widget.Toast;
import android.view.Gravity;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemProperties;
import android.os.Message;
import android.os.ParcelUuid;

import java.util.Timer;
import java.util.TimerTask;
import java.util.List;

import com.mitsubishielectric.ahu.appservice.smartprojection.ipod.IapController;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.IpodIapConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.ipod.IapDeviceConfig;
import com.mitsubishielectric.ahu.appservice.smartprojection.ipod.CarPlayStartSessionInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.StatusConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone.PhoneManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.BluetoothController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.BluetoothConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.ProjectionMediaMetadata;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.WifiConnectInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.SurfaceData;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.IpodIapConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CarPlayStack;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CpStackConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CarPlayStackCmdHandler;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.connect.CarPlayConnect;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.resourcemanager.CarPlayResourceManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.resourcemanager.CarPlayLastUserMode;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.resourcemanager.CpAppStateManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.resourcemanager.CarPlayNaviFocusManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.resourcemanager.CarPlayNaviVrManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.resourcemanager.AudioResourceManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.resourcemanager.CpAudioFocusManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.resourcemanager.ScreenResourceManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.resourcemanager.CpWindowManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.iap2manager.CarPlayIap2Manager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CarPlayAccessoryInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CarPlayAppStateChange;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CpConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleAccelerometerData;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleFuelData;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleGear;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleGyroscopeData;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceChangeNotify;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleDataListener;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleDataProvider;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst.VehicleDrivingStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.ProjectionProperties;
import com.mitsubishielectric.ahu.efw.lib.cms.BluetoothOobInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.hardkey.HardKeyManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.transport.CarPlayTransport;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.RecentListItem;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.FavoriteListItem;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.iap2manager.CarPlayCallStateManager;

import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;

import com.mitsubishielectric.ahu.android.carplay.CarPlay;
import com.mitsubishielectric.ahu.android.carplay.CarPlayPlayKey;
import com.mitsubishielectric.ahu.android.carplay.CarPlayTelephoneKey;
import com.mitsubishielectric.ahu.android.carplay.CarPlayKnob;




/**
 * The Manager of CarPlay module, and be called by LinkController.
 */

public class CarPlayManager extends PhoneManager
    implements ResourceChangeNotify, VehicleDataListener {
    private static final String TAG = "CarPlayManager";

    /**
     * User touch device list icon, need notify to cp to do special process.
     */
    private static final String TOUCH_DEVICE_LIST_ACTION
        = "com.mitsubishielectric.ahu.appservice.smartprojection.cp.carplaymanager.RECEIVER_TOUCH_DEVICE_LIST_ACTION";

    /**
     * Finish Show Activity Broadcast Action Name.
     */
    private static final String FINISH_SHOW_ACTIVITY_ACTION
            = "com.mitsubishielectric.ahu.appservice.smartprojection.showprojection.displayactivity.RECEIVER_FINISH_ACTION";

    /**
     * Touch cp icon action Broadcast Action Name.
     */
    private static final String TOUCH_CP_ICON_ACTION
            = "com.mitsubishielectric.ahu.appservice.smartprojection.showprojection.TOUCH_CP_ICON_ACTION";

    // Vehicle type
    private static final String DEBUG_VEHICLE_TYPE = "debug.vehicle.type";

    /**
     * steering wheel command type config.
     */
    private static final String DEBUG_STEERING_WHEEL_COMMAND_TYPE
                                    = "debug.steering_wheel_command.type";

    private final CarPlayStack mCarPlayStack;
    private final CarPlayStackCmdHandler mCarPlayStackCmdHandler;
    private final CarPlayConnect mCarPlayConnect;
    private CarPlayIap2Manager mCarPlayIap2Manager;
    private final CarPlayResourceManager mCarPlayResourceManager;
    private InnerEventHandler mInnerEventHandler;
    private final CarPlayAccessoryInfo mCarPlayAccessoryInfo;
    private CarPlayStartSessionInfo mStartSessionInfo;
    private ResourceManager mResourceManager;
    private VehicleDataProvider mVehicleDataProvider;
    private CarPlayAppStateChange mCarPlayAppStateChange;
    private IapController mIapController;
    private CpAppStateManager mCpAppStateManager;
    private AudioResourceManager mAudioResourceManager;
    private CpAudioFocusManager mCpAudioFocusManager;
    private CpWindowManager mCpWindowManager;

    private DeviceHandle mWifiDeviceHandle = null;
    private Timer mSiriWaitEndTimer = new Timer();
    private TimerTask mSiriWaitEndTask;
    // surface from displayactivity, carplay does not use.
    // record this surface to release the surface mem when surface destory.
    private Surface mSurfaceFromActivity = null;
    private Object mSurfaceLock = new Object();


    private static final int TEST_DEVICE_CLASS = 0x340408;

    private static final int BIT_MASK_0XFF = 0xFF;

    private static final int RETRY_GET_AUDIO_FOCUS = 1;
    private static final int RETRY_GET_AUDIO_FOCUS_TIME = 100;

    // Following state defined in AudioModeManager.
    // Audio source is playing audio.
    public static final int AUDIOSOURCE_STATE_PLAY = 0;

    // Audio source is paused
    public static final int AUDIOSOURCE_STATE_PAUSE = 1;

    // Audio source is waiting for higher priority source to stop playing
    public static final int AUDIOSOURCE_STATE_WAIT = 2;

    private static final int TETHERING_WIFI = 0;

    private static final int HARDKEY_GAP = 200;
    private static final int SIRI_START_WAIT_TIME = 500;

    private boolean mIsSiriStart = true;

    // there is no surface req from stack.
    private static final int SURFACE_REQ_STATE_IDLE        = 0;
    // there is surface req from stack.
    private static final int SURFACE_REQ_STATE_REQED       = 1;
    // there is no surface req from stack, request ui already called.
    private static final int SURFACE_REQ_STATE_APPLAUNCHED = 2;

    private int mIsSurfaceReqed;
    private DeviceMirrorConst.HmiLastMode mShowAppReqed;

    private static final int VEHICLE_INFO_STATE_IDLE   = 0;
    private static final int VEHICLE_INFO_STATE_INFO   = 1;
    private static final int VEHICLE_INFO_STATE_SERIAL = 2;
    private static final int VEHICLE_INFO_STATE_ALL    = 3;
    private static final int VEHICLE_INFO_STATE_OVER   = 4;

    private int mVehicleInfoState = VEHICLE_INFO_STATE_IDLE;

    private static final String CARPLAY_PLAY_INTENT
            = "com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.CARPLAY_PLAY_INTENT";

    private static final int CARPLAY_PLAY_INTENT_TEST_VALUE_PLAY         = 1;
    private static final int CARPLAY_PLAY_INTENT_TEST_VALUE_PAUSE        = 2;
    private static final int CARPLAY_PLAY_INTENT_TEST_VALUE_NEXT         = 3;
    private static final int CARPLAY_PLAY_INTENT_TEST_VALUE_PREVIOUS     = 4;
    private static final int CARPLAY_PLAY_INTENT_TEST_VALUE_FF           = 5;
    private static final int CARPLAY_PLAY_INTENT_TEST_VALUE_FR           = 6;
    private static final int CARPLAY_PLAY_INTENT_TEST_VALUE_STOPFFFR     = 7;
    private static final int CARPLAY_PLAY_INTENT_TEST_VALUE_SHUFFLE      = 8;
    private static final int CARPLAY_PLAY_INTENT_TEST_VALUE_REPEAT       = 9;
    private static final int CARPLAY_PLAY_INTENT_TEST_VALUE_GET_METADATA = 10;
    private static final int CARPLAY_PLAY_INTENT_TEST_VALUE_GET_11       = 11;
    private static final int CARPLAY_PLAY_INTENT_TEST_VALUE_GET_12       = 12;
    private static final int CARPLAY_PLAY_INTENT_TEST_VALUE_GET_13       = 13;
    private static final int CARPLAY_PLAY_INTENT_TEST_VALUE_GET_14       = 14;
    private static final int CARPLAY_PLAY_INTENT_TEST_VALUE_GET_15       = 15;
    private static final int CARPLAY_PLAY_INTENT_TEST_VALUE_GET_16       = 16;
    private static final int CARPLAY_PLAY_INTENT_TEST_VALUE_GET_17       = 17;
    private static final int CARPLAY_PLAY_INTENT_TEST_VALUE_GET_18       = 18;
    private static final int CARPLAY_PLAY_INTENT_TEST_VALUE_GET_19       = 19;
    private static final int CARPLAY_PLAY_INTENT_TEST_VALUE_GET_20       = 20;

    private boolean mIsCpShowing = false;

    private boolean mIsVehicleStatusStartUpdate = false;

    private boolean mIsShowActivityStarted = false;

    private static final int GET_ACCESSORY_BT_ADDR_TIME   = 100;
    private static final int GET_ACCESSORY_BT_ADDR_TIMES   = 100;

    // CACAQ-12948
    private static final int CALL_END_ACT_END_OR_DECLINE  = 0x00;
    private static final int CALL_END_ACT_END_ALL         = 0x01;

    private static final int WIRELESS_CARPLAY_SESSION = 0;
    private static final int WIRED_CARPLAY_SESSION = 1;

    // CACDF-92554
    private static final int VEHICLE_LOW_FUEL_STATUS  = 0x01;

    // CACAQ-9254
    // judge is support wifi 5g in CarPlayManager
    private boolean mIsWifiChannel5g = false;

    // CACDF-34754.
    // Record if the connection is first one after ign on or cold started.
    private boolean mIsFirstConnection = true;

    // CACAQ-9630 show toast
    private boolean mIsUserDebug = false;

    private String mAccessoryBtAddr = null;

    // CACDF-52187.
    // will receive HwKey mute notify by vcpu when phone hook.
    // so, ignore receive released status continue.
    private boolean mIsMuteHwKeyReleased = false;

    private boolean mIsVoiceRecognitionReleased = false;

    private boolean mIsPhoneAnswerReleased = false;
    private static final boolean HARDKEY_PRESS = true;
    private static final boolean HARDKEY_RELEASE = false;
    private CpConst.CarPlayStartActivity mStartActivity = CpConst
            .CarPlayStartActivity.CARPLAY_DEFAULT_STARTACTIVITY;

    private Context mContext = null;

    private int mRetryCount = 0;

    // video solution config
    private static final String DEBUG_HU_CONFIGURATION = "debug.hu.configurarion";
    // TORO 1200
    private static final String TORO_1200 = "TORO_1200";
    // TORO 1280
    private static final String TORO_1280 = "TORO_1280";

    private static final int VEHICLE_YEAR_2022 = 2022;
    // PORT NUMBER 0
    private static final int PORT_NUMBER0 = 0;
    private String mWifissid;
    private String mApPasswd;
    private int mChannel = 0;
    private String mCarplayVersion;
    private String mPublicKey;
    private boolean mNeedSendStartSession = false;
    private boolean mIsNeedCallStartSession = false;
    private int mRangeWarningValid = 0;
    private int mRangeTypeValid = 0;

    /**
     * The construct of the class.
     */
    public CarPlayManager() {

        mInnerEventHandler = new InnerEventHandler(this);

        mCarPlayStack = new CarPlayStack(this);
        mCarPlayConnect = new CarPlayConnect(this);
        mCarPlayResourceManager = new CarPlayResourceManager(this);
        mCarPlayAccessoryInfo = new CarPlayAccessoryInfo();
        mCarPlayAppStateChange = new CarPlayAppStateChange(this, mCarPlayResourceManager);

        mCarPlayStackCmdHandler = new CarPlayStackCmdHandler(mCarPlayStack);
        mStartSessionInfo = new CarPlayStartSessionInfo();
        setCpAppStateManager();

        String buildType = android.os.Build.TYPE;
        LogUtil.info(TAG, "CarPlayManager buildType:" + buildType);
        if (buildType != null && buildType.equals("userdebug")) {
            mIsUserDebug = true;
        }
    }

    /**
     * init resource manager and vehicle data provider.
     */
    @Override
    public void init(Context context) {
        super.init(context);

        mContext = context;
        mResourceManager = getResourceManager();
        if (mResourceManager != null) {
            mResourceManager.registerResourceNotify(this);
        }
        if (mCarPlayAccessoryInfo != null) {
            mCarPlayAccessoryInfo.init(context);
        }
        CarPlayLastUserMode.getInstance().initLastMode(context);
        CarPlayNaviFocusManager.getInstance().initNaviFocus(context);
        CarPlayNaviVrManager.getInstance().initNaviVr(context);
        CarPlayConnect.getInstance().init(context);

        mCarPlayIap2Manager = new CarPlayIap2Manager(context, this);
        mVehicleDataProvider = getVehicleDataProvider();
        if (mVehicleDataProvider != null) {
            mVehicleDataProvider.addVehicleDataListener(this);
        }

        mIapController = IapController.getInstance();

        IntentFilter onTouchDevListIntentFilter = new IntentFilter(TOUCH_DEVICE_LIST_ACTION);
        mContext.registerReceiver(mBroadcastReceiver, onTouchDevListIntentFilter);

        mIsSurfaceReqed = SURFACE_REQ_STATE_IDLE;
        mShowAppReqed = DeviceMirrorConst.HmiLastMode.MIRROR_DEFAULT;

        // This carplay test intent will deleted later.
        IntentFilter onCpTestIntentFilter = new IntentFilter(CARPLAY_PLAY_INTENT);
        context.registerReceiver(mCpTestBroadcastReceiver, onCpTestIntentFilter);

        // CarplayStack init
        mCarPlayStack.init(context);

        mCpWindowManager = CpWindowManager.getInstance(context, this);
        // init windowmanager and bind service.
        mCpWindowManager.init();
    }

    /**
     * Stops tethering.  This also switches the WiFi back into station mode.
     * @return true if successful; false if there was a reflection error
     */
    public boolean stopTethering() {
        try {
            WifiManager wifiManager = (WifiManager)
                mContext.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            return (Boolean) wifiManager.getClass().getDeclaredMethod("stopSoftAp")
                .invoke(wifiManager);
        } catch (NoSuchMethodException nsme) {
            try {
                ConnectivityManager connectivityManager =
                     (ConnectivityManager) mContext.getSystemService(Context.CONNECTIVITY_SERVICE);
                if (connectivityManager != null) {
                    connectivityManager.getClass().getDeclaredMethod("stopTethering", Integer.TYPE)
                        .invoke(connectivityManager, TETHERING_WIFI);
                }
                return true;
            } catch (Exception exception) {
                LogUtil.info(TAG, "Failed to disable AP mode", exception);
                return false;
            }
        } catch (Exception exception) {
            LogUtil.info(TAG, "Failed to disable AP mode", exception);
            return false;
        }
    }

    /**
     *  Broadcast receiver.
     */
    private final BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            LogUtil.debug(TAG, "onReceive --- intent: " + intent);
            if (TOUCH_DEVICE_LIST_ACTION.equals(intent.getAction())) {
                mCarPlayResourceManager.deviceListTouched();
            }
        }
    };


    /**
     * Check if wifi connected to a AP.
     * @return true if connected; false if not connected.
     */
    public int isWiFiConnected() {
        WifiManager wifiManager = (WifiManager)
                mContext.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        ConnectivityManager connectivityManager = (ConnectivityManager)
                mContext.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (wifiManager.getWifiState() == WifiManager.WIFI_STATE_ENABLED) {
            NetworkInfo wifiInfo = connectivityManager
                    .getNetworkInfo(connectivityManager.TYPE_WIFI);
            if (wifiInfo != null) {
                LogUtil.info(TAG, "WiFi connect status " + wifiInfo.isConnected());
                if (wifiInfo.isConnected()) {
                    return 1;
                }
            } else {
                LogUtil.info(TAG, "isWiFiConnected error wifiInfo is null ");
            }
        }
        return 0;
    }

    /**
     * As projection requirement, disconnect other bt before conneting.
     *
     * @param device linkDevice
     * @return true:connection success, false:connection fail.
     */
    public void disconnectBtBeforeConnect(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "Disconnect other bt connection before cp connecting");

        if ((device.getBluetoothDevice() == null) || (device.getBluetoothDevice().getAddress() == null)) {
            return;
        }

        LogUtil.info(TAG, "disableBluetooth btMacStr = "
            + device.getBluetoothDevice().getAddress().toUpperCase());

        // CACAQ-9254
        // disconnect other all profile when wifi is 2.4g
        // disconnect other htp profile except self when wifi si 5g
        if (mIsWifiChannel5g) {
            disconnectBtDevicesByQuery(
                DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber(),
                device.getBluetoothDevice().getAddress().toUpperCase(),
                BluetoothController.DISCONNECT_BT_TYPE_HFP_NOT_SEFT);
        } else {
            disconnectBtDevicesByQuery(
                DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber(),
                device.getBluetoothDevice().getAddress().toUpperCase(),
                BluetoothController.DISCONNECT_BT_TYPE_NOT_SEFT);
        }
    }

    /**
     * As projection requirement, disconnect all bt before conneting.
     *
     */
    public void disconnectAllBtProfiles() {
        LogUtil.info(TAG, "Disconnect other bt connection according to bt connection update");

        disconnectBtDevicesByQuery(
            DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber(),
            null, BluetoothController.DISCONNECT_BT_TYPE_ALL);
    }

    /**
     * CACAQ-9254
     * disconnect other htp profile except self before wired cp connect
     * As projection requirement, disconnect other hfp profile (except itself) .
     */
    public void disconnectHfpProfilesExceptSelf(String btMac) {
        LogUtil.info(TAG, "Disconnect other hfp profiles except self before wired cp connect");

        disconnectBtDevicesByQuery(
            DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber(),
            btMac, BluetoothController.DISCONNECT_BT_TYPE_HFP_NOT_SEFT);
    }

    /**
     * CACAQ-9254
     * disconnect all htp profile before wired cp connect
     * As projection requirement, disconnect other hfp profile.
     */
    public void disconnectAllHfpProfiles() {
        LogUtil.info(TAG, "Disconnect all hfp profiles before wired cp connect");

        disconnectBtDevicesByQuery(
            DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber(),
            null, BluetoothController.DISCONNECT_BT_TYPE_ALL_HFP);
    }

    /**
     * CACAQ-18354
     * Add route when connect wireless Carplay.
     */
    public void addRouteForWirrelessCarPlay() {
        if (mIapController != null) {
            // current did not use devicehandle, set it into 0
            mIapController.iap_AddRouteForWirrelessCarPlay(0);
        }
        if (mStartSessionInfo != null) {
            mStartSessionInfo.getIpV6Address(false, 0);
        }
    }

    /**
     * CACAQ-18354
     * Delete route when disconnect wireless Carplay.
     */
    public void deleteRouteForWirrelessCarPlay() {
        if (mIapController != null) {
            // current did not use devicehandle, set it into 0
            mIapController.iap_DeleteRouteForWirrelessCarPlay(0);
        }
    }

    /**
     * As projection requirement, disconnect hfp profile.
     */
    public void disconnectHfpProfiles(String btMac) {
        LogUtil.info(TAG, "Disconnect bt hfp connection as wired cp already connected");

        disconnectBtDevicesByQuery(
            DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber(),
            btMac, BluetoothController.DISCONNECT_BT_TYPE_HFP_SEFT);
    }

    /**
     * The method of connect device,we can call it when connect devce.
     *
     * @param device linkDevice
     * @return true:connection success, false:connection fail.
     */
    @Override
    public DeviceMirrorConst.DeviceMirrorStatus connecting(DeviceMirrorDevice device) {

        if (device.getLinkType() == DeviceMirrorConst.DeviceMirrorType
            .DEVICE_MIRROR_TYPE_WIRELESS.ordinal() && device.getBluetoothDevice() == null) {
            return DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED;
        }

        mIsCpShowing = false;
        mStartActivity = CpConst.CarPlayStartActivity
                .CARPLAY_DEFAULT_STARTACTIVITY;

        // Adding for WindowManager Solution.
        // recording show activity life state.
        // using to power off function.
        mIsShowActivityStarted = false;

        // Fix bug CACDF-63336, Do not call getBluetoothOobInfo if have got BT address
        if (!mCarPlayStack.checkBtAddrAvailable()) {
            LogUtil.info(TAG, "Has not got bt address, call setAccessoryBtAddr.");
            setAccessoryBtAddr();
        }

        if (device.getLinkType() == DeviceMirrorConst.DeviceMirrorType
            .DEVICE_MIRROR_TYPE_WIRELESS.ordinal()) {
            mCarPlayAppStateChange.btCarPlayAddrUpdated(DeviceMirrorConst.DeviceMirrorType
                .DEVICE_MIRROR_TYPE_WIRELESS,
                device.getBluetoothDevice().getAddress());
        } else {
            if (device.getBluetoothDevice() != null) {
                mCarPlayAppStateChange.btCarPlayAddrUpdated(DeviceMirrorConst.DeviceMirrorType
                    .DEVICE_MIRROR_TYPE_WIRE,
                    device.getBluetoothDevice().getAddress());
            } else {
                mCarPlayAppStateChange.btCarPlayAddrUpdated(DeviceMirrorConst.DeviceMirrorType
                    .DEVICE_MIRROR_TYPE_WIRE,
                    null);
            }
        }

        // CACDF-35442, ignore for first(default) mode changed(Accessory) after connected.
        mCarPlayResourceManager.clearLocalStatus();

        mCarPlayIap2Manager.clearLocalMediaStatus();
        // true means the timing is connecting starting.
        mCarPlayAppStateChange.clearLocalFlag(true);
        // CACDF-71593 get available carline.
        CarPlayNaviFocusManager.getInstance().initHasNativeNavi();
        mCarPlayIap2Manager.checkVehicleModel();

        // CACDF-113248 , Clear flage of isReleaseMedia in case did not receive mode
        // change when last connection disconnected.
        if (mCpAudioFocusManager != null) {
            mCpAudioFocusManager.clearFlageofReleaseMedia();
        }

        int result = mCarPlayConnect.connect(device);
        switch (result) {
            case 0: {
                // CACDF-34754.
                // For first connection after ign on or cold started,
                // local state need be synced with vcpu,
                // need to subsribe hardkey and sync with local status.
                if (mIsFirstConnection) {
                    LogUtil.info(TAG, "This is first connection after ign on or cold started");
                    mResourceManager.requestCpLastAudio();
                    mIsFirstConnection = false;
                }

                if (device.isWireLessLink(device.getLinkType())) {
                    ParcelUuid[] uuids = device.getBluetoothDevice().getUuids();
                    if (uuids != null) {
                        // notify up layer activating:
                        onCarPlayDeviceStatusChanged(device,
                                DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATING,
                                DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
                    } else {
                        //CACDF-171212
                        // If UUID is empty, the status LINK_STATUS_ACTIVATING will not be updated
                        LogUtil.info(TAG, "getbluetoothdeviceuuid  uuids=null");
                        return DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED;
                    }
                } else {
                    // notify up layer activating:
                    onCarPlayDeviceStatusChanged(device,
                            DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATING,
                            DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
                }
                return DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATING;
            }
            default:
                return DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED;
        }
    }

    /**
     * CarPlayManager cancelconnect operation.
     *
     * @param device the connected device.
     */
    @Override
    public void cancelConnect(DeviceMirrorDevice device) {
        mCarPlayConnect.cancelConnect(device);
    }

    /*
    @Override
    public int connect(DeviceMirrorDevice device) {

        LogUtil.info(TAG, "connect ");

//        onSessionEstablished(device);

        int result = mCarPlayConnect.connect(device);
        switch (result) {
            case 0:
                return DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATING.ordinal();
            default:
                return DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED.ordinal();
        }
    }
    */
    /**
     * The method of disconnect device,we can call it when disconnect devce.
     *
     * @param device linkDevice
     * @return true:disconnection success, false:disconnection fail.
     */
    @Override
    public DeviceMirrorConst.DeviceMirrorStatus disconnecting(DeviceMirrorDevice device,
            StatusConst.ConnectErrorCode connectErrorCode) {
        // For wired carplay show activity quit quickly,
        // notify ScreenResourceManager disconnect event.
        // avoid screen TAKE in carplay state.
        // For ign off ,notify AudioResourceManager disconnect event,
        // avoid audio borrow command for next power off.
        if (mCarPlayConnect.isUsbConnected() || mCarPlayConnect.isWiFiConnected()) {
            mCarPlayResourceManager.sessionDisconnected(device);
        }

        int result = mCarPlayConnect.disconnect(device, connectErrorCode);
        switch (result) {
            case 0:
                return DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_INIT;
            default:
                return DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED;
        }
    }

    /**
     * iPhone device supported CarPlay DeAttach.
     * CarPlay module may need process this deattach event.
     *
     * @param linkDevice device deattached
     */
    @Override
    public void onAppleDeviceDeAttach(DeviceMirrorDevice linkDevice) {
        LogUtil.info(TAG, "onAppleDeviceDeAttach");
        mCarPlayConnect.onAppleDeviceDeAttach(linkDevice);
    }

    /**
     * Notify< Wi-Fi is connected with iPhone or Android Phone>
     * Wi-Fi is connected/disconnected with iPhone or Android Phone.
     *
     * @param mac    The mac address of the connected/disconnected WiFi device.
     * @param status 1 - connected, 0 - disconnected.
     * @param txMac  can be HU's MAC or telephone's MAC.
     * @param reason of disconnecting from a local hotspot. The values can be
     * {@link Constants.DISCONNECT_REASON_OOR} or {@link Constants.DISCONNECT_REASON_DISASSOCIATION}
     */
    @Override
    public void notifyWifiConnectStatus(String mac, int status, String txMac, int reason) {
        mCarPlayConnect.notifyWifiConnectStatus(mac, status, txMac, reason);
    }


    /**
     * iPhone device supported CarPlay Attach.
     * CarPlay module may need transfor from wireless to wired.
     *
     * @param linkDevice device attached
     */
    @Override
    public void onAppleDeviceAttach(DeviceMirrorDevice linkDevice) {
        mCarPlayConnect.onAppleDeviceAttach(linkDevice);
    }

    /**
     * Get CarPlay Connect Type.
     *
     * @return current carplay connect type.
     */
    @Override
    public int getCarPlayConnectType() {
        if (mCarPlayConnect.isUsbActived()) {
            return DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE
                .ordinal();
        } else if (mCarPlayConnect.isWiFiActived()) {
            return DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRELESS
                .ordinal();
        } else {
            return DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_NULL
                .ordinal();
        }
    }

    /**
     * The method will be called when Iap2 Auth Completed.
     *
     * @param result
     *         result .
     */
    @Override
    public void notifyIap2Result(int transportMode, int event, int result) {
        if (mCarPlayConnect.getWiFiConnectLinkDevice() != null) {
            // super.setupWiFiAp(mCarPlayConnect.getLinkDevice(), transportMode, event, result);
        }
        mCarPlayConnect.iap2AuthResult(transportMode, event, result);
    }

    /**
     * This method is used to notify that rfcomm is connected.
     *
     * @param bluetoothSocket The remote bluetooth socket.
     */
    public void updateWirelessSocket(BluetoothSocket bluetoothSocket) {
        LogUtil.info(TAG, "updateWirelessSocket");

        mCarPlayConnect.updateWirelessSocket(bluetoothSocket);
    }

    /**
     * This method is used to get whether wireless bluetoothsocket is null.
     *
     * @return result.
     */
    public boolean checkCpRfcommActive() {
        LogUtil.info(TAG, "checkCpRfcommActive");
        return CarPlayTransport.getInstance().checkCpRfcommActive();
    }

    /**
     *  This method is used to notify that Ap is started.
     *
     * @param wifiConnectInfo The WifiConnectInfo object.
     */
    public void notifiWifiChannelSetupFinish(WifiConnectInfo wifiConnectInfo,
        boolean isSuccess) {
        LogUtil.info(TAG, "notifiWifiChannelSetupFinish and do nothing");
    }

    /**
     * This method is used to notify that Ap is started.
     * @param wifiConnectInfo [description]
     */
    public void notifiCarPlayWifiChannelSetupFinish(WifiConfiguration wifiConnectInfo) {
        LogUtil.info(TAG, "notifiCarPlayWifiChannelSetupFinish");
        mCarPlayIap2Manager.setWifiConfiguration(wifiConnectInfo);
        // CACDF-132615 Clear wifi info when wifi disable
        if (null == wifiConnectInfo) {
            LogUtil.info(TAG, "notifiCarPlayWifiChannelSetupFinish Clear wifi info");
            mWifissid = null;
            mApPasswd = null;
            mChannel = 0;
        } else {
            LogUtil.info(TAG, "notifiCarPlayWifiChannelSetupFinish get wifi info");
            try {
                mWifissid = wifiConnectInfo.SSID;;
                mApPasswd= wifiConnectInfo.preSharedKey;
                mChannel = wifiConnectInfo.apChannel;
                if (mNeedSendStartSession) {
                    carPlayStartSession();
                }
            } catch (Exception ex) {
                LogUtil.info(TAG, "getWifiConnectInfo Exception");
            }
        }
    }

    /**
     * Update wifi AP info when it's changed.
     */
    @Override
    public void updateWifiApInfo(WifiConnectInfo wifiConnectInfo) {

    }

    /**
     * quit ShowProjection.
     */
    public void quitCarPlayDisplayActivity(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "quitCarPlayDisplayActivity");

        mCarPlayResourceManager.wiredCpScreenDestoryed(device);

        // Adding in WindowManager Solution.
        // Using to hide Cp SurfaceView.
        hideWinMgrSurface();

        Intent finishShowActivityIntent = new Intent();
        finishShowActivityIntent.setAction(FINISH_SHOW_ACTIVITY_ACTION);
        mContext.sendBroadcast(finishShowActivityIntent);
    }

    /**
     *  This method is used to notify start oob start.
     *
     */
    public void notifyOobStart(int deviceHandle) {
        LogUtil.info(TAG, "notifyOobStart");

        // CACDF-28049.
        super.notifyWirelessCarPlayCapabilityForceUpdated(
            mCarPlayConnect.getUsbConnectLinkDevice(), 1);

        BluetoothOobInfo oobInfo = super.getBluetoothOobInfo();
        // BluetoothOobInfo oobInfo = null;

        mergeDevice(deviceHandle);

        if (oobInfo != null) {
            mCarPlayIap2Manager.setOobAccessoryBtDevClass(oobInfo.getDeviceClass());
        } else {
            LogUtil.info(TAG, "notifyOobStart can not get BluetoothOobInfo");
            mCarPlayIap2Manager.setOobAccessoryBtDevClass(TEST_DEVICE_CLASS);
        }
    }

    /**
     *  This method is used to notify start oob pairing.
     *
     */
    public void notifyStartOobPairing() {
        LogUtil.info(TAG, "notifyStartOobPairing");
        if (mCarPlayConnect.getUsbConnectLinkDevice() != null) {
            super.notifyStartOobPairing(mCarPlayConnect.getUsbConnectLinkDevice().getDeviceId());
        }
    }

    /**
     *  This method is used to notify continue oob start.
     *
     */
    @Override
    public void sendContinueOobPairing(boolean continueOobPairing, int deviceId) {
        LogUtil.info(TAG, "sendContinueOobPairing " + continueOobPairing + ",deviceId " + deviceId);
        if ((mCarPlayConnect.getUsbConnectLinkDevice() != null)
            && (deviceId == mCarPlayConnect.getUsbConnectLinkDevice().getDeviceId())) {
            mCarPlayIap2Manager.sendContinueOobPairing(continueOobPairing, deviceId);
        } else {
            LogUtil.info(TAG, "the deviceid is not the currently connected device");
        }
    }

    /**
     * This method is used to notify wireless capability force updated.
     *
     * @param wirelessCap wireless carplay status.
     */
    public void notifyWirelessCarPlayCapabilityForceUpdated(
        DeviceMirrorDevice device, int wirelessCap) {
        super.notifyWirelessCarPlayCapabilityForceUpdated(
            device, wirelessCap);
    }

    /**
     *  This method is used to get HeadUnit Bluetooth address.
     *
     */
    public void updateConnectDevice(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "updateConnectDevice for wireless cp");

        if (device.getBluetoothDevice() == null) {
            return;
        }

        String cpBtAddr = device.getBluetoothDevice().getAddress();
        LogUtil.info(TAG, "bt addr of connecting device is = " + cpBtAddr);
        if (mCarPlayConnect != null) {
            mCarPlayConnect.btCarPlayAddrUpdated(cpBtAddr);
        }
    }

    /**
     *  This method is used to get HeadUnit Bluetooth address.
     *
     */
    public void setAccessoryBtAddr() {
        LogUtil.info(TAG, "setAccessoryBtAddr");
        BluetoothOobInfo oobInfo = super.getBluetoothOobInfo();

        if (oobInfo != null) {
            mCarPlayStack.setAccessoryBtAddr(oobInfo.getMacAddress());
        } else {
            LogUtil.info(TAG, "setAccessoryBtAddr can not get BluetoothOobInfo");
        }
    }

    /**
     *  This method is used to get Accessory Bluetooth address.
     *
     */
    public void getAccessoryBtAddr() {
        LogUtil.info(TAG, "getAccessoryBtAddr");
        try {
            int times = 0;
            do {
                LogUtil.info(TAG, "start getAccessoryBtAddr");
                BluetoothOobInfo oobInfo = super.getBluetoothOobInfo();

                if ((oobInfo != null) && (oobInfo.getMacAddress() != null)) {
                    LogUtil.info(TAG, "getAccessoryBtAddr oobInfo.getMacAddress(): " + oobInfo.getMacAddress()
                        + "length =" + oobInfo.getMacAddress().length());
                    if (oobInfo.getMacAddress().length() > 0) {
                        mCarPlayStack.setAccessoryBtAddr(oobInfo.getMacAddress());
                        break;
                    }
                } else {
                    LogUtil.info(TAG, "setAccessoryBtAddr can not get BluetoothOobInfo");
                }
                Thread.sleep(GET_ACCESSORY_BT_ADDR_TIME);
                times++;
            } while (times < GET_ACCESSORY_BT_ADDR_TIMES);

            mCarPlayStack.startCarPlayService();
            if (mIsNeedCallStartSession) {
                carPlayStartSession();
            }
        } catch (Exception ex) {
            LogUtil.info(TAG, "getAccessoryBtAddr Exception");
        }
    }

    /**
     *  This method is used to set oob info.
     *
     */
    public void setBluetoothOobInfo(String name, String linkKey, String mac, int linkKeyType) {
        LogUtil.info(TAG, "setBluetoothOobInfo");

        super.setBluetoothOobInfo(name, linkKey, mac, linkKeyType);


        // CACDF-100347 solve frx popup maybe show for a moment.
        // In special timing:
        // step1: The first wired carplay connect, and oob has been done.
        // step2: Start a wireless carplay connect by touching the carplay icon in device list.
        // step3: Check whether usb serial number already received in previous wireless cp connect.
        // step4: The usb serial number isn't received, we will start a 2s timer to show frx popup.
        // step5: 2s timer end, we also check the rfcomm connected, then show the frx popup.
        // step6: The serial number is received immediately, then we cancel the frx popup display.
        //           so the frx popup will display for a moment.
        //Solution:
        // DMM will save the wireless cp connect to CMS when oob completed
        // during first wired cp connect.
        DeviceMirrorDevice linkDevice = mCarPlayConnect.getConnectedDevice();
        if (linkDevice != null) {
            saveFirstConnectVauleForWirelessCp(linkDevice.getDeviceId());
        }


        // test
        mCarPlayIap2Manager.setOobPairComplete(0);
    }

    /**
     * notify bluetooth should disconnect
     */
    public void disableBluetooth(byte[] btAddr) {
        LogUtil.info(TAG, "disableBluetooth");

        if (mCarPlayConnect.isWiFiActived()) {
            mCarPlayConnect.disableBluetooth(btAddr);
        } else {
            notifyDisableBluetooth(btAddr);
        }
    }

    public boolean isConnected() {
        return mCarPlayConnect.isConnected();
    }

    public boolean isUsbActived() {
        return mCarPlayConnect.isUsbActived();
    }

    public boolean isUsbConnected() {
        return mCarPlayConnect.isUsbConnected();
    }

    public boolean isIapBtAuthing(DeviceMirrorDevice device) {
        return mCarPlayConnect.isIapBtAuthing(device);
    }

    /**
     * notify bluetooth should disconnect to common module.
     */
    public void notifyDisableBluetooth(byte[] deviceId) {
//        StringBuffer btMacStr = new StringBuffer("");
        String btaddr = new String(deviceId);

        LogUtil.info(TAG, "disableBluetooth btAddr = " + btaddr);
/*
        for (int i = 0; i < deviceId.length; i++) {
            String strTemp = Integer.toHexString(deviceId[i] & BIT_MASK_0XFF);
            if (strTemp.length() < 2) {
                btMacStr.append(0);
            }
            btMacStr.append(strTemp);
            if (i != deviceId.length - 1) {
                btMacStr.append(":");
            }
        }*/
        LogUtil.info(TAG, "disableBluetooth btMacStr = " + btaddr.toUpperCase());
        disconnectBtDevicesByQuery(
            DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber(),
            btaddr.toUpperCase(), BluetoothController.DISCONNECT_BT_TYPE_SEFT);
    }

    /**
     * OOBParing complete
     * Notify DeviceMirrorManager that the Bluetooth OOB pair is completed.
     *
     * @param device The BluetoothDevice class of AOSP
     * @param status 0 - success, -1 - failure
     */
    @Override
    public void notifyOobPairComplete(BluetoothDevice device, int status) {
        LogUtil.info(TAG, "notifyOobPairComplete status : " + status);

        mCarPlayIap2Manager.setOobPairComplete(status);
    }

    /**
     * set surface when surface create.
     * The method is from show activity, need be ignored for WindowManager Solution.
     * @param surface [description]
     */
    @Override
    public void carPlayInitSurface(Surface surface) {
        LogUtil.info(TAG, "carPlayInitSurface, do nothing");
    }

    /**
     * notify carplay surface destoryed.
     * The method is from show activity, need be ignored for WindowManager Solution.
     * And, for WindowManager Solution, the surface not paired(showing with Stack using) will not occur.
     */
    @Override
    public void notifySurfaceDestoryed() {
        LogUtil.info(TAG, "notifySurfaceDestoryed from ShowProjection surface: "
            + mSurfaceFromActivity);
        synchronized (mSurfaceLock) {
            if (mSurfaceFromActivity != null) {
                mSurfaceFromActivity.release();
                mSurfaceFromActivity = null;
                LogUtil.info(TAG, "notifySurfaceDestoryed release activity surface");
            }
        }
    }

    /**
     * The method of show video.
     * The method is from show activity, do nothing, as using surface from window manager.
     *
     * @param linkDevice  The device of show projection .
     * @param showMode    Show Mode ,refer to LinkConst.ShowMode.
     * @param surfaceData The SurfaceData object.
     * @return true: shown success, false:shown fail.
     */
    @Override
    public int show(DeviceMirrorDevice linkDevice, DeviceMirrorConst.ShowMode showMode,
                             SurfaceData surfaceData) {
        // recording show activity life state.
        // using to power off function.
        mIsShowActivityStarted = true;
        int curMode = linkDevice.getCurrentMode();
        LogUtil.info(TAG, "show curMode:" + curMode);
        if (curMode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
            synchronized (mSurfaceLock) {
                if (surfaceData != null) {
                    mSurfaceFromActivity = surfaceData.getSurface();
                    LogUtil.info(TAG, "show in carplaymanager record surface to release:"
                            + mSurfaceFromActivity);
                }
            }
        }
        //CACDF-158264
        //When DisplayActivity restarts, reset mIsCpShowing to true
        mIsCpShowing = true;
        // process for avoid black screen.
        mCarPlayStack.showActivityStarted();

        LogUtil.info(TAG, "surface show from ShowProjection, ignore the surface");
        return 0;
    }

    /**
     * The method of show video.
     * Direct from surfaceWinMgrShown calling.
     *
     * @param surfaceData The SurfaceData object.
     * @return true: shown success, false:shown fail.
     */
    public int show(SurfaceData surfaceData) {
        if (mCarPlayConnect.isConnected() || mCarPlayConnect.isSessionEstablished()) {
            LogUtil.info(TAG, "show: mIsSurfaceReqed 1111= " + mIsSurfaceReqed
                + " mShowAppReqed = " + mShowAppReqed);

            // CACDF-29507.
            // work around for no disablebt for bt phone -> carplay phone.
            if (mCarPlayStack.getIsScreenInBorrowNever()) {
                LogUtil.info(TAG, "the show is not allowed, display activity need be released");

                // Adding for WindowManger Solution.
                mCpWindowManager.hideWinMgrSurfaceView();

                super.requestVideoFocus(ResourceConst.VideoFocusRequest
                    .VIDEOFOCUS_REQUEST_NATIVE_FOR_CP);
                return -1;
            }

            // CACDF-53990, the flag need be samed with actual showing.
            mIsCpShowing = true;

            if (!mCarPlayResourceManager.isScreenShowAllow()) {
                LogUtil.info(TAG, "isScreenShowAllow carPlayShow1234");
                mIsSurfaceReqed = SURFACE_REQ_STATE_IDLE;
                mCarPlayStack.carPlayShow(surfaceData);
                return -1;
            }

            if ((mIsSurfaceReqed == SURFACE_REQ_STATE_IDLE)
                && !mCarPlayResourceManager.isCarPlayShown()) {
                mCarPlayResourceManager.resetConfirmTimer();

                if (mShowAppReqed == DeviceMirrorConst.HmiLastMode.MIRROR_MEDIA) {
                    mCarPlayStackCmdHandler.requestMusic();
                    mCarPlayResourceManager.carPlayStatusChangedTo(CpStackConst.STACK_APP_MUSIC);
                } else if (mShowAppReqed == DeviceMirrorConst.HmiLastMode.MIRROR_PHONE) {
                    mCarPlayStack.appLaunch(CpStackConst.STACK_APP_PHONE);
                    mCarPlayResourceManager.carPlayStatusChangedTo(CpStackConst.STACK_APP_PHONE);
                } else {
                    mCarPlayStack.appLaunch(CpStackConst.STACK_APP_DEFAULT);
                    mCarPlayResourceManager.carPlayStatusChangedTo(CpStackConst.STACK_APP_DEFAULT);
                }
            }

            // For entering carplay case: touch into carplay or siri started during native ui,
            // change state of ScreenResourceManager to InCarPlay at this timing.
            mCarPlayResourceManager.screenChangedToCarPlay(mIsSurfaceReqed == SURFACE_REQ_STATE_REQED);

            super.makeTopActivityChanged();

        } else {
            LogUtil.info(TAG, "show: carplay is not connected");
        }

        // CACDF-28891.
        // add reset timing.
        mIsSurfaceReqed = SURFACE_REQ_STATE_IDLE;
        mCarPlayStack.carPlayShow(surfaceData);
        return 0;
    }

    /**
     * The method of hide video.
     * Triggerred by ShowProjection DisplayActivity paused.
     * Should be ingored in WindowManager Solution.
     *
     * @param linkDevice The device of hide projection .
     * @return true: hiden success, false:hiden fail.
     */
    @Override
    public int hide(DeviceMirrorDevice linkDevice) {
        LogUtil.info(TAG, "surface hide from ShowProjection");

        // recording show activity life state.
        // using to power off function.
        mIsShowActivityStarted = false;

        // Using for check if CarPlay Showing for knob process.
        // Need not changed, as show activity is sync with WinMgrSurface.
        mIsCpShowing = false;

        //Clear status when screen change to Native.
        mIsSurfaceReqed = SURFACE_REQ_STATE_IDLE;

        // release surface in stack.
        if (mCarPlayStack != null) {
            mCarPlayStack.screenHide();
        }

        mShowAppReqed = DeviceMirrorConst.HmiLastMode.MIRROR_DEFAULT;
        return 0;
    }

    /**
     * The method of set TouchEvent for Android Auto ,CarPlay.
     *
     * @param event MotionEvent object.
     */
    @Override
    public void screenTouchEvent(MotionEvent event) {
        if (mCarPlayConnect.isConnected()) {
            mCarPlayStack.screenTouchEvent(event);
        } else {
            LogUtil.info(TAG, "screenTouchEvent: carplay is not connected");
        }
    }

    /**
     * The method of set hardKeyEvent for Android Auto ,CarPlay.
     *
     * @param event KeyEvent object
     */
    @Override
    public void hardKeyEvent(KeyEvent event) {
        //mCarPlayStack.hardKeyEvent(event);
    }

    /**
     * The method of getting metadata from Android Auto or CarPlay.
     *
     * @return ProjectionMediaMetadata metadata of Android Auto, CarPlay.
     */
    @Override
    public ProjectionMediaMetadata getMediaMetadata() {
        return mCarPlayIap2Manager.getMediaMetadata();
    }

    /**
     * The method of update media meta data.
     *
     */
    @Override
    public void updateMediaMetaData() {
        if (mCarPlayIap2Manager != null) {
            mCarPlayIap2Manager.updateMediaMetaData();
        }
    }

    @Override
    public void updatePhoneDataInFull() {
        LogUtil.info(TAG, "updatePhoneDataInFull");
        if (mCarPlayIap2Manager != null) {
            mCarPlayIap2Manager.updatePhoneDataInFull();
        }
    }

    @Override
    public void audioSourceStateChanged(
        ResourceConst.AudioId sourceId, int audioSourceState, boolean isTaAudio) {
        LogUtil.info(TAG, "audioSourceStateChanged screenId=" + sourceId
            + " audioSourceState = " + audioSourceState
            + " isTaAudio = " + isTaAudio);
        if (audioSourceState == AUDIOSOURCE_STATE_PLAY) {
            if (ResourceConst.AudioId.NATIVE_INFO_AUDIO == sourceId
                || ResourceConst.AudioId.NATIVE_TOMTOM_VR == sourceId
                || ResourceConst.AudioId.NATIVE_ALEXA_VR == sourceId
                || (sourceId.ordinal() >= ResourceConst.AudioId
                    .PROJECTION_3RD_ENT_TRANSIENT.ordinal()
                    && sourceId.ordinal() <= ResourceConst.AudioId
                    .PROJECTION_ALEXA_OUTGOING_TONE.ordinal())) {
                // This is from Features.. onAudioSourceStateChanged second part process.
                mCarPlayResourceManager.audioFocusChangedTo(sourceId,
                    ResourceConst.AudioFocusNotify.AUDIOFOCUS_GAIN);
            } else {
                // This is from Features.. onAudioSourceStateChanged first part process.
                // For some TA audio, it is entertainment type.
                // Can not send TAKE cmd to iPhone.
                if (!isTaAudio) {
                    mCarPlayResourceManager.audioFocusChangedTo(sourceId,
                        ResourceConst.AudioFocusNotify.AUDIOFOCUS_GAIN);
                }
            }
        } else {
            LogUtil.info(TAG, "send unborrow start");
            if (sourceId == ResourceConst.AudioId.NATIVE_INFO_AUDIO
                || sourceId == ResourceConst.AudioId.NATIVE_TOMTOM_VR
                || sourceId == ResourceConst.AudioId.NATIVE_ALEXA_VR
                || (sourceId.ordinal() >= ResourceConst.AudioId.PROJECTION_3RD_ENT_TRANSIENT.ordinal()
                    && sourceId.ordinal() <= ResourceConst.AudioId.PROJECTION_ALEXA_OUTGOING_TONE.ordinal())) {
                LogUtil.info(TAG, "ta/vr/high send unborrow ");
                // temporary audio priority need to be released.
                mCarPlayResourceManager.audioFocusChangedTo(sourceId,
                    ResourceConst.AudioFocusNotify.AUDIOFOCUS_LOSS);
            }
        }

        // CACDF-26126.
        // send media info to ipc after audio focus gained.
        // CACAQ-15498, set CarPlay device Handle to Ipod if Source chagned.
        if (sourceId == ResourceConst.AudioId.PROJECTION_CARPLAY_MEDIA) {
            mCarPlayIap2Manager.updateMediaMetaData();
            setDeviceHandleToIpod(true);
        } else {
            setDeviceHandleToIpod(false);
        }
    }

    @Override
    public void initLocalLastAudioSource(ResourceConst.AudioId audioId, boolean isForConnect) {
        mCarPlayResourceManager.initLocalLastAudioSource(audioId, isForConnect);

        CarPlayLastUserMode.getInstance().initLocalLastAudioSource(audioId);

        // CACDF-26126.
        // send media info to ipc after hu start or ign on when last audio source is cp media.
        if (audioId == ResourceConst.AudioId.PROJECTION_CARPLAY_MEDIA) {
            mCarPlayIap2Manager.updateMediaMetaData();
        }
    }

    @Override
    public void entertainmentMuteStateChangedTo(int state) {
        mAudioResourceManager.entertainmentMuteStateChangedTo(state);
    }

    @Override
    public void lastAudioBta() {
        // For AA.
    }

    @Override
    public void cpAudioFocusGained(ResourceConst.AudioId causeAudioId) {
        mCarPlayResourceManager.cpAudioFocusGained(causeAudioId);

        // CACDF-29622.
        // send media info to ipc after cp audio focus gained.
        if (causeAudioId == ResourceConst.AudioId.PROJECTION_CARPLAY_MEDIA) {
            mCarPlayIap2Manager.updateMediaMetaData();
        }
    }

    @Override
    public void screenFocusChangedTo(ResourceConst.ScreenPriorityId
                screenPriorityId, boolean isUserInitiated) {
        LogUtil.info(TAG, "screenFocusChangedTo screenId="
            + screenPriorityId.ordinal()
            + " isUserInitiated=" + isUserInitiated);

        mCarPlayResourceManager.screenFocusChangedTo(screenPriorityId, isUserInitiated);
    }

    @Override
    public void uiScreenChanged(boolean isChanged) {
    }

    @Override
    public void audioFocusChangedTo(ResourceConst.AudioId selfAudioId,
            ResourceConst.AudioId causeAudioId,
            ResourceConst.AudioFocusNotify focusChange, boolean isHfpCall) {

        LogUtil.info(TAG, "audioFocusChangedTo"
            + " selfAudioId = " + selfAudioId
            + " causeAudioId = " + causeAudioId
            + " focusChange= " + focusChange);

        // add temporary code for svn:cyk/fca_log/audio/audio_log_cp_phone.txt
        // ignore audio focus changed event from cp selfAudioId
        // temporary add PROJECTION_CARPLAY_ALERT
        if (selfAudioId == ResourceConst.AudioId.PROJECTION_CARPLAY_ALERT) {
            LogUtil.info(TAG, "Temporary ignore focus changed by self alert");
            return;
        }

        // causeAudioId is reasonInfo.activeEntertainment.
        // current active Entertainment.
        // It is native media for switching from cp media to FM.
        // It is cp media for switching from FM to cp media.
        // It is cp media for switching from cp media to TA or siri.
        mCarPlayResourceManager.audioFocusChangedTo(causeAudioId, focusChange);
    }

    /**
     * request media again.
     *
     */
    @Override
    public void onDenyStateChange() {
        LogUtil.debug(TAG, "onDenyStateChange mRetryCount" + mRetryCount);
        if (mRetryCount == 0) {
            LogUtil.debug(TAG, "send message RETRY_GET_AUDIO_FOCUS");
            removeMessage(RETRY_GET_AUDIO_FOCUS);
            Message message = new Message();
            message.what = RETRY_GET_AUDIO_FOCUS;
            sendMessageDelayed(message, RETRY_GET_AUDIO_FOCUS_TIME);
            mRetryCount ++;
        }
    }

    /**
     * This method is only used by Aap.
     * Bt Phone status change.
     *
     * @param status Bt phone status.
     */
    @Override
    public void onPhoneStatusChange(String address,
                BluetoothConst.BtPhoneStatus status) {
        mCarPlayAppStateChange.onPhoneStatusChange(address, status);
    }

    /**
     * This method is used to notify Bt profile change.
     *
     * @param address bt address.
     * @param profile bt profile.
     * @param status  connect state.
     */
    @Override
    public void onProfileChange(String address,
                                String profile, BluetoothConst.ProfileStatus status) {
        mCarPlayAppStateChange.onProfileChange(address, profile, status);
    }

    @Override
    public void onConfigurationChanged() {
        if (mCarPlayStack != null) {
            mCarPlayStack.onConfigurationChanged();
        }
    }

    @Override
    public void appStateChangedTo(ResourceConst.AppType appType,
                ResourceConst.AppState appState, int appValue) {
        if (appType == ResourceConst.AppType.REAR_CAMERA) {
            if (appState == ResourceConst.AppState.APP_ON) {
                mCarPlayStack.backCameraOn();
            }
        }
        mCarPlayAppStateChange.appStateChangedTo(appType, appState, appValue);
        mCarPlayIap2Manager.appStateChangedTo(appType);
    }

    @Override
    public void screenStatusChangedTo(
            ResourceConst.ScreenStatus screenStatus) {
        LogUtil.info(TAG, "screenStatusChangedTo"
            + " screenStatus = " + screenStatus);
        mCarPlayResourceManager.screenStatusChangedTo(screenStatus);
    }

    @Override
    public void powerStatusChangedTo(ResourceConst.PowerStatus powerStatus) {
        LogUtil.info(TAG, "powerStatusChangedTo"
            + " powerStatus = " + powerStatus);
        mCarPlayResourceManager.powerStatusChangedTo(powerStatus);
    }

    @Override
    public void vehiclePowerModeChangedTo(boolean powerMode) {
        if (powerMode) {
            LogUtil.info(TAG, "vehiclePowerModeChangedTo ign off");
            mIsFirstConnection = true;
            // Adding for WindowManger Solution.
            mCpWindowManager.hideWinMgrSurfaceView();
            // CACDF-77374 this is recovery method to avoid that
            // state not to idle after bt disconnet during iap over bt.
            // when ign off, it will be recovery if state machine transition error.
            mCarPlayConnect.vehicleIgnOff();
            unsubscribeCarPlayOkKey();
        }
        mCarPlayResourceManager.vehiclePowerModeChangedTo(powerMode);
    }

    @Override
    public void powerOffConfirmChangedTo(
        ResourceConst.PowerOffConfirmStatus status) {
        mCarPlayResourceManager.popupStatusChangedTo(status);
    }

    @Override
    public void alexaDisplayCardStatusChangedTo(boolean displayCardStatus) {
        mCarPlayResourceManager.alexaDisplayCardStatusChangedTo(displayCardStatus);
    }

    @Override
    public void micFocusChangedTo(ResourceConst.MicChangeEvent event) {

    }

    @Override
    public void cpMicFocusChangedTo(ResourceConst.MicChangeEvent event,
        ResourceConst.MicFocusRequest micId) {
        mCpAudioFocusManager.cpMicFocusChangedTo(event, micId);
    }

    @Override
    public void onVehicleGearChanged(VehicleGear gear) {

    }

    @Override
    public void onVehicleNightModeChanged(boolean nightMode) {
        mCarPlayIap2Manager.nightModeChanged(nightMode);
    }

    @Override
    public void onMicMuteHwKeyChanged(boolean status) {
        // CACDF-52187.
        // will notify status = false when phone hook.
        // ignore notification when receive same status continuly.
        if (mIsMuteHwKeyReleased == status) {
            return;
        }
        mIsMuteHwKeyReleased = status;
        // CACAQ-10426.
        // notify by vcpu.
        // Mic mute by pressing Mute HK.
        // status = true pressed.
        // status = false release.
        if ((mCpAppStateManager != null) && mCpAppStateManager.isPhoneCallAlertState()) {
            mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_MUTE, status);
        }
    }

    @Override
    public void onPickUpHwKeyChanged(boolean pressed) {
        LogUtil.info(TAG, "onPickUpHwKeyChanged: pressed=" + pressed);
        if (mIsVoiceRecognitionReleased == pressed) {
            return;
        }
        mIsVoiceRecognitionReleased = pressed;

        String vehicleMode = "";
        // get Vehicle Mode
        vehicleMode = mVehicleDataProvider.getVehicleMode();
        if ((vehicleMode != null) && (vehicleMode.equals(VehicleConst.DJ)
                || vehicleMode.equals(VehicleConst.D2)
                || vehicleMode.equals(VehicleConst.DD)
                || vehicleMode.equals(VehicleConst.DP)
                || vehicleMode.equals(VehicleConst.DF)
                || vehicleMode.equals(VehicleConst.DT))
                && checkIsHasNativeVr()) {
            if (getProxiOfUniqueCoreSteeringWheel(vehicleMode) == VehicleConst.PRESENT) {
                handlePickUp(pressed);
            } else {
                LogUtil.info(TAG, "not present");
            }
        } else if ((vehicleMode != null) && vehicleMode.equals(VehicleConst.DT25)
            && checkIsHasNativeVr()) {
            handlePickUp(pressed);
        }
    }

    private void handlePickUp(boolean pressed) {
        if (mCarPlayIap2Manager.isCallStateActived()) {
            LogUtil.info(TAG, "PhoneCall is actived, answer the phone");
            if (pressed == HARDKEY_PRESS
                    || pressed == HARDKEY_RELEASE) {
                LogUtil.info(TAG, "isPressed = " + pressed);
                mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_HOOKSWITCH, pressed);
            }
        } else {
            // phone is not comming and not actived, start siri
            LogUtil.info(TAG, "present Phone is not actived, start siri");
            if (mCarPlayConnect.isConnected()) {
                CarPlayNaviVrManager.getInstance().onPickUpHwKeyChanged(pressed);
            }
        }

    }

    @Override
    public void onVrHwKeyChanged(boolean pressed) {
        LogUtil.info(TAG, "onVrHwKeyChanged： pressed=" + pressed);
        if (mIsVoiceRecognitionReleased == pressed) {
            return;
        }
        mIsVoiceRecognitionReleased = pressed;

        String vehicleMode = "";
        // get Vehicle Mode
        vehicleMode = mVehicleDataProvider.getVehicleMode();
        String vehicleYear = mVehicleDataProvider.getYear();
        if (vehicleMode != null && (vehicleMode.equals("598") || vehicleMode.equals("MX")
                || (vehicleMode.equals("521")
                && (Integer.parseInt(vehicleYear) >= VEHICLE_YEAR_2022)))
                && (checkIsHasNativeVr())) {
            // pickup vr one key
            if (mCarPlayIap2Manager.isCallStateActived()) {
                LogUtil.info(TAG, "PhoneCall is actived, answer the phone");
                if (pressed == HARDKEY_PRESS
                        || pressed == HARDKEY_RELEASE) {
                    LogUtil.info(TAG, "isPressed = " + pressed);
                    mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_HOOKSWITCH, pressed);
                }
            } else {
                // phone is not comming and not actived, start siri
                LogUtil.info(TAG, "Phone is not actived, start siri");
                if (mCarPlayConnect.isConnected()) {
                    CarPlayNaviVrManager.getInstance().onVrHwKeyChanged(pressed);
                }
            }
        } else {
            if (mCarPlayConnect.isConnected()
                    && (checkIsHasNativeVr())) {
                    CarPlayNaviVrManager.getInstance().onVrHwKeyChanged(pressed);
            }
        }
    }

    /*
    @Override
    public void onPhoneAnswerKeyChanged(boolean pressed) {
        String vehicleMode = "";
        // get Vehicle Mode
        vehicleMode = mVehicleDataProvider.getVehicleMode();
        if (vehicleMode != null && vehicleMode.equals("598")) {
            if (mIsPhoneAnswerReleased == pressed) {
                return;
            }
            mIsPhoneAnswerReleased = pressed;

            // pickup vr one key
            if (mCarPlayIap2Manager.isRingingCallState()) {
                LogUtil.info(TAG, "PhoneCall Alert is actived, answer the phone");
                if (pressed == HARDKEY_PRESS
                    || pressed == HARDKEY_RELEASE) {
                    LogUtil.info(TAG, "isPressed = " + pressed);
                    mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_HOOKSWITCH, pressed);
                }
            } else if (mCarPlayIap2Manager.isCallStateActived()) {
                // phone is actived, do nothing
                LogUtil.info(TAG, "Phone is actived, do nothing");
            } else {
                // phone is not comming and not actived, start siri
                LogUtil.info(TAG, "Phone is not actived, start siri");
                if (mCarPlayConnect.isConnected()
                    && (CarPlayNaviVrManager.getInstance().checkIsHasNativeVr())) {
                    CarPlayNaviVrManager.getInstance().onVrHwKeyChanged(pressed);
                }
            }
        }
    }*/

    @Override
    public void onReverseChanged(Boolean isReverse) {
    }

    @Override
    public void onIpcPhoneRepetitionChanged(boolean status){
        mCarPlayIap2Manager.onIpcPhoneRepetitionChanged(status);
    }

    @Override
    public void onVehicleInfoReceived(boolean info, boolean serialNum) {
        LogUtil.info(TAG, "onVehicleInfoReceived vehicle state = " + mVehicleInfoState);

        if (mVehicleInfoState == VEHICLE_INFO_STATE_OVER) {
            return;
        }

        if (info) {
            mVehicleInfoState |= VEHICLE_INFO_STATE_INFO;
        }
        if (serialNum) {
            mVehicleInfoState |= VEHICLE_INFO_STATE_SERIAL;
        }

        LogUtil.info(TAG, "onVehicleInfoReceived end vehicle state = " + mVehicleInfoState);

        if (mVehicleInfoState == VEHICLE_INFO_STATE_ALL) {
            mVehicleInfoState = VEHICLE_INFO_STATE_OVER;

            //  try to get hu bt address
            new Thread(new Runnable() {
                    @Override
                    public void run() {
                        getAccessoryBtAddr();
                    }
                }).start();
        }

        if (mIapController != null) {
            mIapController.setIsSupportCarPlayUseIpod(
                mVehicleDataProvider.checkIsSupportCarPlayUseiPod());
        }
    }

    @Override
    public void onVehicleParkingBreakChanged(boolean parking) {

    }

    @Override
    public void onVehicleDrivingStatusChanged(VehicleDrivingStatus status) {

    }

    @Override
    public void onVehicleOdometerChanged(int meter) {

    }

    @Override
    public void onVehicleFuelStatusChanged(VehicleFuelData fuelData) {
        LogUtil.info(TAG, "onVehicleFuelStatusChanged");
        vehicleStatusUpdate();
    }

    @Override
    public void onDoorStatusChanged(boolean[] doorStatus) {
    }

    @Override
    public void onTyreStatusChanged(float[] tyreStatus) {
    }

    /**
     * Adding in WindowManager Solution.
     * surfaceWinMgrShown.
     *
     * @param surface surface.
     * @param width surface width.
     * @param height surface height.
     */
    public void surfaceWinMgrShown(Surface surface, int width, int height) {
        LogUtil.info(TAG, "surfaceWinMgrShown");

        // direct to local show.
        SurfaceData data = new SurfaceData();
        data.setSurface(surface);
        show(data);
    }

    /**
     * Adding in WindowManager Solution.
     * Using to hide Cp SurfaceView.
     * Trigger is screen tear down.
     */
    public void hideWinMgrSurface() {
        LogUtil.info(TAG, "hideWinMgrSurface");

        // Using to hide Cp SurfaceView
        mCpWindowManager.hideWinMgrSurfaceView();
    }

    /**
     * Adding in WindowManager Solution.
     * Using to mean Cp SurfaceView hided.
     * release surface in stack.
     */
    public void surfaceWinMgrHided() {
        LogUtil.info(TAG, "surfaceWinMgrHided");

        // release surface in stack.
        if (mCarPlayStack != null) {
            mCarPlayStack.screenHide();
        }
    }

    /**
     * Followig call is about resource manager.
     *
     * @param linkDevice target device.
     */
    public void reqUpdateWirelessCapability(DeviceMirrorDevice linkDevice, boolean isAutoReConnect) {
        // Fix bug CACDF-63336, Do not call getBluetoothOobInfo if have got BT address
        if (!mCarPlayStack.checkBtAddrAvailable()) {
            LogUtil.info(TAG, "Has not got bt address, call setAccessoryBtAddr.");
            setAccessoryBtAddr();
        }

        mCarPlayConnect.reqUpdateWirelessCapability(linkDevice, isAutoReConnect);
        // CACAQ-18354, route add for wireless CarPlay
        addRouteForWirrelessCarPlay();
    }

    public boolean setupIap2(DeviceMirrorDevice linkDevice, DeviceMirrorConst.DeviceMirrorMode
            linkMode, boolean isAutoReConnect) {
        LogUtil.info(TAG, "setupIap2 ");
        return super.onVehicleReqSetupIap2(linkDevice, linkMode, isAutoReConnect);
    }

    /**
     * Callback when the roleSwitch failed.
     *
     * @param linkDevice link device
     */
    public void onRoleSwitchFailed(DeviceMirrorDevice linkDevice) {
        LogUtil.info(TAG, "onRoleSwitchFailed ");
        mCarPlayConnect.onRoleSwitchFailed(linkDevice);
    }

    /**
     * getInitHandle.
     */
    public int getInitHandle(int transportMode) {
        return mCarPlayConnect.getInitHandle(transportMode);
    }

    /**
     * setUsbInitHandle.
     * @param usbHandle [description]
     */
    public void setUsbInitHandle(int usbHandle) {
        setDeviceHandle(usbHandle);
        LogUtil.info(TAG, "setupIap2 : " + usbHandle);
        mCarPlayConnect.setUsbInitHandle(usbHandle);
    }

    /**
     * Followig call is about resource manager.
     */
    public int requestVideoFocus(boolean autoShow) {
        LogUtil.info(TAG, "requestVideoFocus autoShow: " + autoShow
            + " mIsSurfaceReqed: " + mIsSurfaceReqed
            + " mIsShowActivityStarted: " + mIsShowActivityStarted
            + " mStartActivity" + mStartActivity.ordinal());
        // Adding for WindowManager Solution.
        // prepare surface for screen request.
        mCpWindowManager.showWinMgrSurfaceView();

        if (autoShow) {
            // this branch's req is from connection statemachine.
            // request ui cannot called.
            mIsSurfaceReqed = SURFACE_REQ_STATE_REQED;
        } else {
            // this branch's req is from iPhone when siri or phone started.
            if (mIsSurfaceReqed == SURFACE_REQ_STATE_APPLAUNCHED) {
                // this req is triggerred by request ui, surface is preparing.
                return 0;
            }
        }

        // The calling may from CarPlayStack when power on or siri starting.
        // For power on timing, winMgrSurface in CarPlayStack will be release during power off.
        // So, when power on, the method will be called.
        // But, during "cp showing -> power off", show activity keep started.
        // so, show activity need not be relaunched when power on.
        if (mIsShowActivityStarted || mStartActivity ==  CpConst
                .CarPlayStartActivity.CARPLAY_RESUME_STARTACTIVITY) {
            LogUtil.info(TAG, "requestVideoFocus reset mStartActivity");
            mStartActivity = CpConst
                    .CarPlayStartActivity.CARPLAY_DEFAULT_STARTACTIVITY;
            return 0;
        }
        mStartActivity = CpConst
                .CarPlayStartActivity.CARPLAY_DEFAULT_STARTACTIVITY;
        ResourceConst.VideoFocusReqResult result =  super.requestVideoFocus(
                    ResourceConst.VideoFocusRequest.VIDEOFOCUS_REQUEST_PROJECTED);
        return result != null ? result.ordinal() : 0;
    }

    public void forceChangeToTakeState() {
        mIsSurfaceReqed = SURFACE_REQ_STATE_IDLE;

        // Adding for WindowManger Solution.
        mCpWindowManager.hideWinMgrSurfaceView();
    }

    @Override
    public void activityResume() {
        if (mStartActivity == CpConst.CarPlayStartActivity
                .CARPLAY_TOUCHICON_STARTACTIVITY) {
            mStartActivity = CpConst.CarPlayStartActivity
                    .CARPLAY_RESUME_STARTACTIVITY;
        }
    }

    /**
     * native ui launch notification.
     */
    public void nativeUiLaunch() {
        LogUtil.info(TAG, "nativeUiLaunch");

        // Adding for WindowManger Solution.
        mCpWindowManager.hideWinMgrSurfaceView();

        // For the launch native UI case, create a normalScreenChanged actively,
        // to avoid backcamera activity not quit problem.
        mCarPlayResourceManager.screenFocusChangedTo(
            ResourceConst.ScreenPriorityId.PRIORITY_LEVEL_FOUR, false);

        super.requestVideoFocus(ResourceConst.VideoFocusRequest
                .VIDEOFOCUS_REQUEST_NATIVE_FOR_CP);
    }

    /**
     * Followig call is about resource manager.
     */
    public int releaseScreen() {
        LogUtil.info(TAG, "releaseScreen");

        // Adding for WindowManger Solution.
        mCpWindowManager.hideWinMgrSurfaceView();

        mCarPlayStack.screenStartRelease();

        super.requestVideoFocus(ResourceConst.VideoFocusRequest
                .VIDEOFOCUS_REQUEST_NATIVE_FOR_CP);
        return 0;
    }

    /**
     * Followig call is about resource manager.
     */
    public int releaseScreenDirectly() {
        LogUtil.info(TAG, "releaseScreenDirectly");

        // Adding for WindowManger Solution.
        mCpWindowManager.hideWinMgrSurfaceView();

        super.requestVideoFocus(ResourceConst.VideoFocusRequest
                .VIDEOFOCUS_REQUEST_NATIVE_FOR_CP);
        return 0;
    }

    /**
     * clear local ipc media information and update media info.
     */
    public void clearAndUpdateLocalIpcMediaInfor() {
        clearLocalIpcMediaInfor();
        updateMediaMetaData();
    }

    /**
     * Followig call is about resource manager.
     */
    public int requestAudioFocus(ResourceConst.AudioFocusRequest requestType) {
        if (mResourceManager != null) {
            // CACDF-110630 clear media information when audio type is media.
            if (requestType == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_MEDIA) {
                mRetryCount = 0;
                clearLocalIpcMediaInfor();
            }

            //CACDF-145934 clearFlageofReleaseMedia when audio tye is phone/siri.
            if ((requestType == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_TELEPHONY)
                    || (requestType == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_TELEPHONY_NB)
                    || (requestType == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_FACETIME)
                    || (requestType == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_ALERT)
                    || (requestType == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_SPEECHRECOGNITION)) {
                mCpAudioFocusManager.clearFlageofReleaseMedia();
            }

            int result = mResourceManager.requestAudioFocus(requestType);

            if ((requestType == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_MEDIA)
                && (result == ResourceConst.AudioFocusReqResult
                .AUDIOFOCUS_REQUEST_GRANTED.ordinal())) {
                // audio focus is hold before request audio focus.
                // for example:cp music playing -> cp re-connect -> cp music auto playback.
                // CACDF-29622 need notify to ipc cp audio source on.
                mCarPlayIap2Manager.updateMediaMetaData();
            }
            return result;
        }
        return 0;
    }

    /**
     * Followig call is by Audio ResourceManager and ScreenResourceManager.
     */
    public int releaseAudioFocus(ResourceConst.AudioFocusRequest requestType) {
        if (mResourceManager != null) {
            mResourceManager.requestAudioFocus(requestType);
        }
        return 0;
    }

    /**
     * Followig call is about resource manager.
     */
    public int requestMicFocus(ResourceConst.MicFocusRequest micId) {
        if (mResourceManager != null) {
            return mResourceManager.requestMicFocus(micId);
        }
        return 0;
    }

    /**
     * Check if Mic ready.
     *
     */
    public boolean checkMicReady() {
        LogUtil.debug(TAG, "checkMicReady is invoke!");
        if (mResourceManager != null) {
            return mResourceManager.inputStreamCheck();
        }
        return false;
    }

    /**
     * Followig call is about resource manager.
     */
    public int requestMicFocus(ResourceConst.MicFocusRequest micId , int phoneType) {
        if (mResourceManager != null) {
            return mResourceManager.requestMicFocus(micId , phoneType);
        }
        return 0;
    }

    /**
     * Mute on/off.
     */
    public void requestChangeEntertainmentMute(int muteState) {
        if (mResourceManager != null) {
            mResourceManager.requestChangeEntertainmentMute(muteState);
        }
    }

    /**
     * Merge of two identical devices into one.
     *
     * @param devName
     *            paired device name
     * @param devMac
     *            paired device MAC address
     */
    public void mergeDevice(int deviceHandle) {
        String deviceName = mIapController.iap_getDeviceName(deviceHandle);
        String btAddr = mCarPlayAppStateChange.getDeviceBtAddress();
        LogUtil.info(TAG, "getDeviceName deviceName " + deviceName
            + " btAddr: " + btAddr);
        if (deviceName != null && btAddr != null) {
            mCarPlayIap2Manager.setOobPairName(deviceName);
            super.mergeDevice(deviceName, btAddr);
        } else if (deviceName != null) {
            mCarPlayIap2Manager.setOobPairName(deviceName);
        }
    }

    /**
     * Temp: get device id of connecting device.
     */
    public int getConnectingDeviceId() {
        if (mCarPlayConnect.getLinkDevice() != null) {
            return mCarPlayConnect.getLinkDevice().getDeviceId();
        }
        return -1;
    }

    /**
     * Check the connecting cp device is first connect or not.
     */
    public boolean checkIsFirstConnCp() {
        DeviceMirrorDevice linkDevice = mCarPlayConnect.getLinkDevice();
        if (linkDevice != null) {
            return super.checkIsFirstConnCp(linkDevice.getDeviceId());
        }
        return false;
    }

    /**
     * Check the connecting cp device is first connect or not.
     */
    public boolean checkIsFirstConnectCp(DeviceMirrorDevice dev) {
        if (dev != null) {
            return super.checkIsFirstConnCp(dev.getDeviceId());
        }
        return false;
    }

    /**
     * Save connected flag of the connected cp device.
     */
    public void saveConnCpValue() {
        if (mCarPlayConnect.getLinkDevice() != null) {
            super.saveConnCpValue(mCarPlayConnect.getLinkDevice().getDeviceId());
        }
    }

    /**
     * Force reset ap for wireless cp connection workaround.
     *
     * @param linkDevice
     *            DeviceMirrorDevice dev
     */
    public void forceResetAp(DeviceMirrorDevice linkDevice) {
        super.forceResetAp(linkDevice);
    }

    /**
     * CACDF-147915.
     * After wireless CP disconnection,force reset ap.
     * but have 1 sec delay between "WiFi OFF" to "WiFi ON".
     *
     * @param linkDevice
     *            DeviceMirrorDevice dev
     */
    public void delayForceResetAp(DeviceMirrorDevice linkDevice) {
        super.delayForceResetAp(linkDevice);
    }

    public void notifyMissedCall(String displayName) {
        super.notifyMissedCall(displayName);
    }

    /**
     * Above call is about resource manager.
     */



    /**
     * Following call is from Native Module.
     */
    public void duckAudio(int durationMsec, int volumedB) {
        if (mResourceManager != null) {
            mResourceManager.duckAudio(
                ResourceManager.DUCK_AUDIO_MODE_CP, durationMsec, volumedB);
        }
        // mCarPlayResourceManager.duckAudio(durationMsec, volumedB);
    }

    /**
     * Following call is from Native Module.
     */
    public void unduckAudio(int durationMsec) {
        if (mResourceManager != null) {
            mResourceManager.unDuckAudio(ResourceManager.DUCK_AUDIO_MODE_CP, durationMsec);
        }
        // mCarPlayResourceManager.unduckAudio(durationMsec);
    }

    /**
     * CP support features update.
     */
    public void onSupportFeaturesUpdate(int supportFeatures) {
        LogUtil.info(TAG, "onSupportFeaturesUpdate");
        mCpWindowManager.onSupportFeaturesUpdate(supportFeatures);
    }

    /**
     * CarPlay Client Mac Addr Recv.
     */
    public void onCpClientMacAddrRecv(byte[] clientMac) {
        LogUtil.info(TAG, "onCpClientMacAddrRecv");
        mCarPlayConnect.onCpClientMacAddrRecv(clientMac);
        if (mCarPlayConnect.getLinkDevice() != null) {
            super.saveCpClientMacAddrRecv(clientMac, mCarPlayConnect.getLinkDevice().getDeviceId());
        }
    }


    /**
     * Get last audio from AMM.
     */
    public boolean checkCarPlayLastAudioMode() {
        if (mResourceManager != null) {
            LogUtil.info(TAG, "checkCarPlayLastAudioMode");
            return mResourceManager.checkCarPlayLastAudioMode();
        }
        return false;
    }

    /**
     * Following event is from Apple device.
     */
    public void requestSurface() {
        LogUtil.info(TAG, "requestSurface mIsSurfaceReqed = " + mIsSurfaceReqed);
        if (mIsSurfaceReqed == SURFACE_REQ_STATE_APPLAUNCHED) {
            // this req is triggerred by request ui, surface is preparing.
            return;
        }

        // check surface state.
        if (mCpWindowManager.isSurfaceShown()) {
            return;
        }

        mIsSurfaceReqed = SURFACE_REQ_STATE_REQED;
    }

    /**
     * The method of device status changed.
     *
     * @param linkDevice The device which is status changed.
     * @param linkStatus The link status of device.
     * @param errorCode  no error code.
     */
    public void onCarPlayDeviceStatusChanged(DeviceMirrorDevice linkDevice,
                                            DeviceMirrorConst.DeviceMirrorStatus linkStatus,
                                            DeviceMirrorConst.LinkErrorCode errorCode) {
        LogUtil.info(TAG, "onCarPlayDeviceStatusChanged hander " + linkDevice.getDeviceHandle());
        super.onPhoneManagerStatusChanged(linkDevice, linkStatus, errorCode);
    }

    /**
     * The method will be called when CarPlay connect success.
     * Following call is from Connect Module.
     *
     * @param device The device connected.
     */
    public void onSessionEstablished(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "onSessionEstablished");
        //CACDF-161097, registerReceiver when the session is established.
        IntentFilter onTouchCpIconIntentFilter = new IntentFilter(TOUCH_CP_ICON_ACTION);
        mContext.registerReceiver(mTouchCpIconBroadcastReceiver, onTouchCpIconIntentFilter);
        // CACDF-35466, launch cp show activity early for wired cp.
        // add reset timing.
        // mIsSurfaceReqed = SURFACE_REQ_STATE_IDLE;

        super.notifyConnectResult(DEVICE_CONNECTED_SUCCESS);

        // CACDF-29622.
        // send media info to ipc after connected when last audio source is cp media.
        if (mResourceManager.getCpLastAudioFocusState()) {
            mCarPlayIap2Manager.updateMediaMetaData();
        }

        // notify to CarPlaySameDevConnect wireless cp connected.
        mCarPlayConnect.onConnectionStarted(device);
        mIapController = IapController.getInstance();
        int currentDeviceHandle = device.getDeviceHandle();
        mIapController.startInfoUpdate(currentDeviceHandle);
    }

    /**
     * get vehicle data.
     * @param dataConfig out config.
     */
    public void getVehicleDataConfig(IapDeviceConfig dataConfig) {
        VehicleDataProvider vehicle = VehicleDataProvider.getInstance(mContext);
        dataConfig.setAccessoryName("Uconnect");
        dataConfig.setAccessoryModel(vehicle.getCpMode());
        dataConfig.setAccessoryManufacturer(vehicle.getHuMake());
        String accessorySerialNumber = vehicle.getSerialNumber();
        if (accessorySerialNumber == null) {
            accessorySerialNumber = "910H0001";
        }
        dataConfig.setAccessorySerialNumber(accessorySerialNumber);
        dataConfig.setAccessotyVid(vehicle.getVendorId());
        dataConfig.setAccessoryPid(vehicle.getProductId());
        String swVersion = vehicle.getHuSoftwareVersion();
        if (swVersion == null) {
            swVersion = "12.1.1";
        }
        dataConfig.setAccessoryFwVersion(swVersion);
        String hwVersion = vehicle.getHuHardwareVersion();
        if (hwVersion == null) {
            hwVersion = "22.2.2";
        }
        dataConfig.setAccessoryHwVersion(hwVersion);
        dataConfig.setVehicleEngineType(vehicle.getVehicleEngineType());
        dataConfig.setVehicleDisplayName(vehicle.getDisPlayName());
        LogUtil.info(TAG, "getVehicleDataConfig: dataConfig: AccessoryName = "
                    + dataConfig.getAccessoryName() + " AccessoryModel = "
                    + dataConfig.getAccessoryModel() + " Manufacturer = "
                    + dataConfig.getAccessoryManufacturer() + " AccessorySerialNumber = "
                    + dataConfig.getAccessorySerialNumber() + " AccessoryVid = "
                    + dataConfig.getAccessoryVid() + " AccessoryPid = "
                    + dataConfig.getAccessoryPid() + " FwVersion = "
                    + dataConfig.getAccessoryFwVersion() + " HwVersion = "
                    + dataConfig.getAccessoryHwVersion() + " EngineType = "
                    + dataConfig.getVehicleEngineType() + " DisplayName = "
                    + dataConfig.getVehicleDisplayName());
    }

    /**
     * The method will be called when CarPlay connect failed,
     * failed reason may be iap2 auth failed or session established failed.
     * Inner modules ignore the connect failed event.
     * Following call is from Connect Module.
     *
     * @param device The device connected.
     */
    public void onSessionEstablishFailed(DeviceMirrorDevice device) {

        //super.onVehicleReqCloseIap2(device,
        //        DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY);

        // clear SystemProperties connect mode.
        SystemProperties.set(CarPlayConnect.DEBUG_DMM_CONNECT_MODE,
            CarPlayConnect.DMM_CONNECT_MODE_NONE);

        // same with super.notifyConnectResult(device, DEVICE_CONNECTED_FAIL).
        super.notifyConnectResult(device, DEVICE_CONNECTED_FAIL,
            DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
    }

    /**
     * The method will be called when CarPlay connect failed,
     * failed reason may be iap2 auth failed or session established failed.
     * Inner modules ignore the connect failed event.
     * Following call is from Connect Module.
     *
     * @param device The device connected.
     * @param errorCode The error type.
     */
    public void onSessionEstablishFailed(DeviceMirrorDevice device, DeviceMirrorConst
                                            .LinkErrorCode errorCode) {
        LogUtil.info(TAG,"onSessionEstablishFailed errorCode " + errorCode);

        // clear SystemProperties connect mode.
        SystemProperties.set(CarPlayConnect.DEBUG_DMM_CONNECT_MODE,
            CarPlayConnect.DMM_CONNECT_MODE_NONE);

        // true means clearing record setting in connection starting.
        mCarPlayAppStateChange.clearLocalFlag(true);
        super.notifyConnectResult(device, DEVICE_CONNECTED_FAIL, errorCode);
    }

    /**
     * The method will be called when CarPlay session destoryed,
     * destoryed reason may be normal disconnect or abnormal abort.
     * Following call is from Connect Module.
     *
     * @param device The device connected.
     */
    public void onSessionDestoryed(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "onSessionDestoryed hander " + device.getDeviceHandle());
        super.cancelShowMissedCall();

        // clear SystemProperties connect mode.
        SystemProperties.set(CarPlayConnect.DEBUG_DMM_CONNECT_MODE,
            CarPlayConnect.DMM_CONNECT_MODE_NONE);

        //super.onVehicleReqCloseIap2(device,
        //        DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY);
        mIsCpShowing = false;
        mStartActivity = CpConst.CarPlayStartActivity
                .CARPLAY_DEFAULT_STARTACTIVITY;

        //CACDF-65991.
        //There is a flag(mBtPhoneActive) in CarPlayAppStateChange to record HU bt phone state.
        //If bt phone state changed event from system missing, the flag will be fixed.
        //Then in next connections, HU will send borrow never to iPhone in start info.
        //will letting to carplay view cannot enter.
        //so, add the workaround to clear the flag in cp session destoryed.
        //In cp session connection, for same iPhone, bt phone will switch to cp phone,
        //When cp session destoryed, the cp phone will surely ended.
        mCarPlayAppStateChange.clearLocalFlag(false);

        mIsSurfaceReqed = SURFACE_REQ_STATE_IDLE;
        mRangeWarningValid = 0;
        mRangeTypeValid = 0;

        // Adding for WindowManger Solution.
        mCpWindowManager.hideWinMgrSurfaceView();

        // CACDF-68252
        // when wired cp iap deinit and reset usb completed,
        // Then we invoke notifyExceptionDisconnected to update the LinkStatus to CMS.
        // notify CarPlaySameDevConnect wireless cp disconnected.
        mCarPlayConnect.onConnectionDestoryed(device);

        // CACDF-147915 reset wifi AP.
        delayForceResetAp(device);

        // this method will send a roleswitch command
        super.notifyExceptionDisconnected(device);
    }

    /**
     * while same device wired cp is actived, the wireless cp disconnect.
     * the wired cp should change status.
     */
    public void notifySameDevStatusChange() {
        LogUtil.info(TAG, "notifySameDevStatusChange");
        mCarPlayConnect.notifySameDevStatusChange();
    }

    /**
     * same device disconnect.
     * @param device The device connected.
     */
    public void sameDevDisconnect(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "sameDevDisconnect hander " + device.getDeviceHandle());
        // super.onVehicleReqCloseIap2(device,
        //        DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY);
        if (!mCarPlayConnect.isWiFiActived()) {
            LogUtil.info(TAG, "wireless cp is disconnected and same device disconnect");
            this.onCarPlayDeviceStatusChanged(device,
                DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATED,
                DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
        }
    }

    /**
     * This method is used to notify wireless capability updated.
     *
     * @param wirelessCap wireless carplay status.
     */
    public void notifyWirelessCarPlayCapabilityUpdated(int wirelessCap) {
        super.notifyWirelessCarPlayCapabilityUpdated(wirelessCap);
        if (wirelessCap == 0) {
            // CACAQ-18354, if CarPlay Capability is 0, delete route
            deleteRouteForWirrelessCarPlay();
        }
    }

    public void onSessionEstablishedInner(DeviceMirrorDevice device) {
        mCarPlayResourceManager.onSessionEstablished(device);
    }

    // CACDF-28039.
    public void onSessionDestoryedInner(DeviceMirrorDevice device) {
        mCarPlayIap2Manager.onSessionDestoryed(device);
    }

    // CACDF-28039.
    public void onSessionDestoryedInnerForCancel(DeviceMirrorDevice device) {
        mCarPlayResourceManager.onSessionDestoryed(device);

        mIsCpShowing = false;
        mStartActivity = CpConst.CarPlayStartActivity
                .CARPLAY_DEFAULT_STARTACTIVITY;
        mCarPlayAppStateChange.clearLocalFlag(false);
        mIsSurfaceReqed = SURFACE_REQ_STATE_IDLE;
        mCpWindowManager.hideWinMgrSurfaceView();
    }

    public InnerEventHandler getInnerEventHandler() {
        return mInnerEventHandler;
    }

    public class InnerEventHandler implements EventListener {

        private CarPlayManager mManager = null;

        public InnerEventHandler(CarPlayManager manager) {
            mManager = manager;
        }

        @Override
        public void onConnected(DeviceMirrorDevice device) {
        }

        @Override
        public void onDisconnected(DeviceMirrorDevice device) {
        }

        @Override
        public void onSessionEstablished(DeviceMirrorDevice device) {
            // the link status enum need be adjusted.

            // notify to interval modules
            mCarPlayIap2Manager.onSessionEstablished(device);
            registerHardKeyListener();

        }

        @Override
        public void onSessionDestoryed(DeviceMirrorDevice device) {
            // the link status enum need be adjusted.

            // notify to interval modules
            mCarPlayResourceManager.onSessionDestoryed(device);

            mContext.unregisterReceiver(mTouchCpIconBroadcastReceiver);
            LogUtil.info(TAG, "unregisterReceiver touch cp icon.");
            // notify to external modules
            mManager.onSessionDestoryed(device);
            unregisterHardKeyListener();

            if (mResourceManager != null) {
                mResourceManager.audioSignalServiceStop();
            }
        }
    }

    /*
     *   some global events, link connect/disconnect event, need to broadcast to some modules
     */
    public interface EventListener {

        public void onConnected(DeviceMirrorDevice device);

        public void onDisconnected(DeviceMirrorDevice device);

        public void onSessionEstablished(DeviceMirrorDevice device);

        public void onSessionDestoryed(DeviceMirrorDevice device);

    }

    @Override
    public void showMirrorHmi(DeviceMirrorConst.HmiLastMode mode) {
        mShowAppReqed = mode;
        LogUtil.info(TAG, "showMirrorHmi, mIsSurfaceReqed = " + mIsSurfaceReqed);

        // CACDF-28891.
        // When aap, the api will be called.
        if (mCarPlayConnect.isConnected() || mCarPlayConnect.isSessionEstablished()) {

            // CACDF-30318.
            // After device switch popup dismissed by touching cp icon.
            // only state changed to mInCarPlay without no unborrow.
            // If press cp icon, unborrow need be sent.
            if (mCarPlayResourceManager.checkIphoneInBorrowState()) {
                return;
            }

            if ((mIsSurfaceReqed == SURFACE_REQ_STATE_IDLE)
                && !mCarPlayResourceManager.isCarPlayShown()) {

                // CACDF-29507.
                // work around for no disablebt for bt phone -> carplay phone.
                if (mCarPlayStack.getIsScreenInBorrowNever()) {
                    LogUtil.info(TAG, "showMirrorHmi, the appLaunch is not allowed");
                    return;
                }

                // Adding in WindowManager Solution.
                // prepare surface for request ui.
                mCpWindowManager.showWinMgrSurfaceView();

                mCarPlayResourceManager.resetConfirmTimer();

                // CACDF-125043
                // modify the timing of the mIsSurfaceReqed variable change
                mIsSurfaceReqed = SURFACE_REQ_STATE_APPLAUNCHED;

                if (mShowAppReqed == DeviceMirrorConst.HmiLastMode.MIRROR_MEDIA) {
                    mCarPlayStackCmdHandler.requestMusic();
                    mCarPlayResourceManager.carPlayStatusChangedTo(CpStackConst.STACK_APP_MUSIC);
                } else if (mShowAppReqed == DeviceMirrorConst.HmiLastMode.MIRROR_PHONE) {
                    mCarPlayStack.appLaunch(CpStackConst.STACK_APP_PHONE);
                    mCarPlayResourceManager.carPlayStatusChangedTo(CpStackConst.STACK_APP_PHONE);
                } else {
                    mCarPlayStack.appLaunch(CpStackConst.STACK_APP_DEFAULT);
                    mCarPlayResourceManager.carPlayStatusChangedTo(CpStackConst.STACK_APP_DEFAULT);
                }

            }
        }
    }

    /**
     * check Surface Request.
     */
    public  boolean checkSurfaceRequestStatus() {
        LogUtil.info(TAG, "checkSurfaceRequestStatus  mIsSurfaceReqed = " + mIsSurfaceReqed);
        if (mIsSurfaceReqed == SURFACE_REQ_STATE_APPLAUNCHED || mIsCpShowing) {
            return true;
        } else {
            return false;
        }
    }

    private final HardKeyManager.HardKeyListener mHardKeyListener
        = new HardKeyManager.HardKeyListener() {
            @Override
        public void onHardKeyEvent(int key, int value, int priority) {
                LogUtil.info(TAG, "onHardKeyEvent key: " + key + " value: " + value
                    + " priority: " + priority);
                handleHardKey(key, value, priority);
            }
        };

    /**
     * register HardKey Listener.
     */
    private void registerHardKeyListener() {
        LogUtil.verbose(TAG, "registerHardKeyListener is invoke~");
        if (mHardKeyManager != null) {
            mHardKeyManager.registerHardKeyListener(mHardKeyListener);
        }
    }

    /**
     * unregister HardKey Listener.
     */
    private void unregisterHardKeyListener() {
        LogUtil.verbose(TAG, "unregisterHardKeyListener is invoke~");
        if (mHardKeyManager != null) {
            mHardKeyManager.unregisterHardKeyListener(mHardKeyListener);
        }
    }

    /**
     * subscribe carplay vr key.
     */
    public void subscribeCarPlayVrKey() {
        if (mHardKeyManager != null) {
            mHardKeyManager.subscribeCarPlayVrKey();
        }
    }

    /**
     * unsubscribe carplay vr key.
     */
    public void unsubscribeCarPlayVrKey() {
        if (mHardKeyManager != null) {
            mHardKeyManager.unsubscribeCarPlayVrKey();
        }
    }

    /**
     * subscribe HDCC/Dt absent key.
     */
    public void subscribeVoiceKey() {
        if (mHardKeyManager != null) {
            mHardKeyManager.subscribeVoiceKey();
        }
    }

    /**
     * unsubscribe HDCC/Dt absent key.
     */
    public void unsubscribeVoiceKey() {
        if (mHardKeyManager != null) {
            mHardKeyManager.unsubscribeVoiceKey();
        }
    }

    /**
     * subscribe HDCC/Dt parent key.
     */
    public void subscribePhoneAnswerKey() {
        if (mHardKeyManager != null) {
            mHardKeyManager.subscribePhoneAnswerKey();
        }
    }

    /**
     * unsubscribe HDCC/Dt parent key.
     */
    public void unsubscribePhoneAnswerKey() {
        if (mHardKeyManager != null) {
            mHardKeyManager.unsubscribePhoneAnswerKey();
        }
    }

    /**
     * subscribe carplay ok key.
     */
    public void subscribeCarPlayOkKey() {
        if (mHardKeyManager != null) {
            mHardKeyManager.subscribeCarPlayOkKey();
        }
    }

    /**
     * unsubscribe carplay ok key.
     */
    public void unsubscribeCarPlayOkKey() {
        if (mHardKeyManager != null) {
            mHardKeyManager.unsubscribeCarPlayOkKey();
        }
    }


    /**
     * kandle HardKey.
     */
    public boolean handleHardKey(int key, int value, int priority) {
        boolean handled = false;
        String vehicleMode = "";
        String vehicleYear = "";
        boolean isPressed = translateKeyAction(value);
        int siriAction = 0;
        if (mCpAppStateManager == null) {
            setCpAppStateManager();
        }
        LogUtil.info(TAG, "handleHardKey---------test: key" + key);
        switch(key) {
            case EKey.BROWSE_ENTER:
                LogUtil.info(TAG, "EKey.BROWSE_ENTER = " + key + "value = " + value);
                //press 1 short_press 2 long_press 3 release 0
                if (value == 1) {
                    mCarPlayStack.carPlayKnobSelectEvent(true);
                } else if (value == 0) {
                    mCarPlayStack.carPlayKnobSelectEvent(false);
                }
                handled = true;

                break;
            case EKey.SCREEN_OFF:
                // mCarPlayStack.hardKeyEvent();
                LogUtil.info(TAG, "EKey.SCREEN_OFF = " + key);
                break;
            case EKey.TUNE_SCROLL:
                LogUtil.info(TAG, "EKey.TUNE_SCROLL = " + key + ", value:" + value);
                if (isInCarPlayScreen()) {
                    LogUtil.info(TAG, "In CarPlay Screen");

                    if (value > 0) {
                        int turnCnt = 0;
                        for (;turnCnt < value; turnCnt++) {
                            mCarPlayStack.carPlayKnobRightEvent();
                        }
                    } else if (value < 0) {
                        int turnCnt = 0;
                        for (;turnCnt < (-value); turnCnt++) {
                            mCarPlayStack.carPlayKnobLeftEvent();
                        }
                    } else { // value = 0
                        // Nothing to do
                    }
                } else {
                    LogUtil.info(TAG, "Not in CarPlay Screen");
                    if (isPlayingMusic()) {
                        LogUtil.info(TAG, "CarPlay Music is playing");

                        if (value > 0) {
                            mCarPlayStack
                               .hardKeyEvent(CarPlayPlayKey.KEY_NEXTTRACK, true);

                            try {
                                Thread.sleep(HARDKEY_GAP);
                            } catch (Exception exx) {
                                LogUtil.info(TAG, "wait Exception");
                            }

                            mCarPlayStack
                               .hardKeyEvent(CarPlayPlayKey.KEY_NEXTTRACK, false);
                        } else if (value < 0) {
                            mCarPlayStack
                               .hardKeyEvent(CarPlayPlayKey.KEY_PREVTRACK, true);

                            try {
                                Thread.sleep(HARDKEY_GAP);
                            } catch (Exception exx) {
                                LogUtil.info(TAG, "wait Exception");
                            }

                            mCarPlayStack
                               .hardKeyEvent(CarPlayPlayKey.KEY_PREVTRACK, false);
                        } else { // value = 0
                            // Nothing to do
                        }
                    }
                }
                handled = true;
                break;
            case EKey.SEEK_UP:
            case EKey.RIGHT:
                if (value == EKeyAction.PRESS || value == EKeyAction.RELEASE) {
                    LogUtil.info(TAG, "next track key = " + key + "isPressed = " + isPressed);
                    mCarPlayStack.hardKeyEvent(CarPlayPlayKey.KEY_NEXTTRACK, isPressed);
                    handled = true;
                }

                break;
            case EKey.SEEK_DOWN:
            case EKey.LEFT:
                if (value == EKeyAction.PRESS || value == EKeyAction.RELEASE) {
                    LogUtil.info(TAG, "previous track key = " + key + "isPressed = " + isPressed);
                    mCarPlayStack.hardKeyEvent(CarPlayPlayKey.KEY_PREVTRACK, isPressed);
                    handled = true;
                }

                break;
            case EKey.PHONE_ANSWER:
                // get Vehicle Mode
                vehicleMode = mVehicleDataProvider.getVehicleMode();
                LogUtil.info(TAG, "vehicleMode = " + vehicleMode
                        + "IsHasNativeVr=" + checkIsHasNativeVr());
                /*
                * CACDF-160805
                * The following is handled by hardkey:
                * 1.not have alexa
                * 2.have alex && vehicle is DJ/DT/D2/DP/DF/DD && absent
                * 3.have alexa && vehicle is not DJ/DT/D2/DP/DF/DD/DT25
                * */
                if (!checkIsHasNativeVr()
                        || (checkIsHasNativeVr()
                        && (getProxiOfUniqueCoreSteeringWheel(vehicleMode) == VehicleConst.ABSENT))
                        || (checkIsHasNativeVr()
                        && !(vehicleMode.equals(VehicleConst.DJ)
                        || vehicleMode.equals(VehicleConst.D2)
                        || vehicleMode.equals(VehicleConst.DD)
                        || vehicleMode.equals(VehicleConst.DP)
                        || vehicleMode.equals(VehicleConst.DF)
                        || vehicleMode.equals(VehicleConst.DT)
                        || vehicleMode.equals(VehicleConst.DT25)))) {
                    if (vehicleMode.equals("WL") || vehicleMode.equals("DT25")
                            || (getProxiOfUniqueCoreSteeringWheel(vehicleMode)
                            == VehicleConst.PRESENT)) {
                        // pickup vr one key
                        LogUtil.info(TAG, "EKey.PRESET = " + key);
                        if (mCarPlayIap2Manager.isCallStateActived()) {
                            LogUtil.info(TAG, "PhoneCall is actived, answer the phone");
                            if (value == EKeyAction.PRESS
                                    || value == EKeyAction.RELEASE) {
                                LogUtil.info(TAG, "phone answer key = " + key
                                        + " value = " + value + "isPressed = " + isPressed);
                                mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_HOOKSWITCH,
                                        isPressed);
                                handled = true;
                            }
                        } else {
                            // phone is not comming and not actived, start siri
                            LogUtil.info(TAG, "Phone is not actived, start siri");
                            launchSiri(value);
                        }
                    } else {
                        if (value == EKeyAction.PRESS
                                || value == EKeyAction.RELEASE) {
                            LogUtil.info(TAG, "phone answer key = " + key
                                    + " value = " + value + "isPressed = " + isPressed);
                            mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_HOOKSWITCH, isPressed);
                            handled = true;
                        }
                    }
                }
                break;
            case EKey.PHONE_HANGUP:
                if (value == EKeyAction.PRESS
                    || value == EKeyAction.RELEASE) {
                    LogUtil.info(TAG, "phone end/reject key = " + key
                        + "value = " + value + "isPressed = " + isPressed);
                    mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_DROP, isPressed);
                    handled = true;
                }
                break;
            case EKey.MODE_ADVANCE:
                // mCarPlayStack.hardKeyEvent();
                LogUtil.info(TAG, "EKey.MODE_ADVANCE = " + key);
                break;
            case EKey.VOICE_RECOGNITION:
                // get Vehicle Mode
                vehicleMode = mVehicleDataProvider.getVehicleMode();
                vehicleYear = mVehicleDataProvider.getYear();
                LogUtil.info(TAG, "vehicleMode = " + vehicleMode
                    + " vehicleYear " + vehicleYear);

                // CACAQ-16898 for MX/598 model, there is only single Hybrid
                // button for phone accept and voice recognition. if Hybrid button is pressed,
                // only the voice recognition key event will be notified.
                // CACAQ-17763 for renegade 5211 model, there is only single hybrid button
                // for phone answer and vr.
                if (!checkIsHasNativeVr()) {
                    if (vehicleMode.equals("MX") || vehicleMode.equals("598")
                        || (vehicleMode.equals("521")
                        && (Integer.parseInt(vehicleYear) >= VEHICLE_YEAR_2022))) {
                        // pickup vr one key
                        LogUtil.info(TAG, "EKey.PRESET = " + key);
                        if (mCarPlayIap2Manager.isCallStateActived()) {
                            LogUtil.info(TAG, "PhoneCall is actived, answer the phone");
                            if (value == EKeyAction.PRESS
                                || value == EKeyAction.RELEASE) {
                                LogUtil.info(TAG, "voice recognition key = " + key
                                    + " value = " + value + "isPressed = " + isPressed);
                                mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_HOOKSWITCH, isPressed);
                                handled = true;
                            }
                        } else {
                            // phone is not comming and not actived, start siri
                            LogUtil.info(TAG, "Phone is not actived, start siri");
                            launchSiri(value);
                        }
                    } else {
                        launchSiri(value);
                    }
                }
                break;
            case EKey.PRESET:
                // mCarPlayStack.hardKeyEvent();
                LogUtil.info(TAG, "EKey.PRESET = " + key);
                break;
            case EKey.OK:
                if (value == EKeyAction.PRESS || value == EKeyAction.RELEASE) {
                    LogUtil.info(TAG, "mute key = " + key + "isPressed = " + isPressed);
                    if ((mCpAppStateManager != null) && mCpAppStateManager.isPhoneCallAlertState()) {
                        mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_MUTE, isPressed);
                    }
                    handled = true;
                }
                break;
            case EKey.PHONE:
                if ((value == EKeyAction.PRESS) || (value == EKeyAction.RELEASE)) {
                    LogUtil.info(TAG, "phone key = " + key
                            + "value = " + value + "isPressed = " + isPressed);
                    handled = true;
                    mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_FLASH, isPressed);
                    LogUtil.info(TAG, "Callstate is " + mCarPlayIap2Manager.getCurrentPhoneStatus());
                    break;

                    /*
                    switch (mCarPlayIap2Manager.getCurrentPhoneStatus()) {
                        case CarPlayCallStateManager.IAP_CALL_STATUS_SENDING :
                            mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_DROP, isPressed);
                            break;
                        case CarPlayCallStateManager.IAP_CALL_STATUS_RINGING :
                            mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_HOOKSWITCH, isPressed);
                            break;
                        case CarPlayCallStateManager.IAP_CALL_STATUS_ACTIVE :
                            mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_DROP, isPressed);
                            break;
                        case CarPlayCallStateManager.IAP_CALL_STATUS_HELD :
                            mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_HOOKSWITCH, isPressed);
                            break;
                        default:
                            mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_DROP, isPressed);
                            LogUtil.info(TAG, "Callstate is " + mCarPlayIap2Manager.getCurrentPhoneStatus());
                            break;
                    }
                     */
                }
                break;
            case EKey.BACK:
                if((value == EKeyAction.PRESS) || (value == EKeyAction.RELEASE)) {
                    LogUtil.info(TAG, "Back key = " + key
                        + "value = " + value + "isPressed = " + isPressed);
                    mCarPlayStack.hardKeyEvent(CarPlayPlayKey.KEY_ACBACK, isPressed);
                    //mCarPlayStack.hardKeyEvent(CarPlayPlayKey.KEY_BACK, isPressed);
                    handled = true;
                }
                break;
            default:
                LogUtil.info(TAG, "the hardkey can not handle hardkey: " + key);
                break;
        }
        return handled;
    }

    private boolean translateKeyAction(int value) {
        switch (value) {
            case EKeyAction.PRESS:
                return true;
            case EKeyAction.RELEASE:
                return false;
            case EKeyAction.SHORT_PRESS:
                break;
            case EKeyAction.LONG_PRESS:
                return true;
                // break;
            default:
                LogUtil.info(TAG, "Got unknown keyAction: " + value);
                break;
        }
        return false;
    }

    private void launchSiri(int value) {

        switch (value) {
            case EKeyAction.PRESS:
                /*if (mCpAppStateManager.isVrState()) {
                    mCarPlayStack.siriLaunch(CarPlay.SIRI_BTNDOWN);
                } else {
                     mCarPlayStack.siriLaunch(CarPlay.SIRI_PREWARM);
                }*/
                LogUtil.info(TAG, "launchSiri mIsSiriStart : " + mIsSiriStart);
                if (mIsSiriStart) {
                    mCarPlayStack.siriLaunch(CarPlay.SIRI_BTNDOWN);
                }
                startSiriStartTimer();
                break;

            case EKeyAction.SHORT_PRESS:
                /*if (!mCpAppStateManager.isVrState()) {
                    mCarPlayStack.siriLaunch(CarPlay.SIRI_BTNDOWN);
                }*/
                break;

            case EKeyAction.LONG_PRESS:
                // mCarPlayStack.siriLaunch(CarPlay.SIRI_BTNDOWN);
                break;

            case EKeyAction.RELEASE:
                mCarPlayStack.siriLaunch(CarPlay.SIRI_BTNUP);
                break;

            default:
                LogUtil.info(TAG, "Got unknown keyAction: " + value);
                break;
        }

    }

    private void startSiriStartTimer() {
        LogUtil.info(TAG, "startSiriStartTimer");
        onSiriWaitHandler();
        mIsSiriStart = false;
        mSiriWaitEndTimer.schedule(mSiriWaitEndTask, SIRI_START_WAIT_TIME);
    }

    private void stopSiriStartTimer() {
        LogUtil.info(TAG, "stopSiriStartTimer");
        mIsSiriStart = true;
        mSiriWaitEndTask.cancel();
    }

    private void onSiriWaitHandler() {
        mSiriWaitEndTask = new TimerTask() {
            @Override
            public void run() {
                LogUtil.info(TAG, "onSiriWaitHandler");
                stopSiriStartTimer();
            }
        };
    }

    private Handler mHander = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            if (msg != null) {
                int what = msg.what;
                LogUtil.info(TAG,"requestLastAudio retry mIsForConnect:"
                        + " what:" + what);
                if (what == RETRY_GET_AUDIO_FOCUS) {
                    mResourceManager.requestAudioFocus(ResourceConst
                            .AudioFocusRequest.AUDIOFOCUS_CARPLAY_MEDIA);
                }
            }
        }
    };

    private void sendMessageDelayed(Message message, long delayTime) {
        if (mHander != null && message != null) {
            mHander.sendMessageDelayed(message, delayTime);
        }
    }

    private void removeMessage(int what) {
        LogUtil.info(TAG,"removeMessage what:" + what);
        if (mHander != null) {
            if (mHander.hasMessages(what)) {
                mHander.removeMessages(what);
            }
        }
    }

    /**
     * Command to set phone hook status.
     *
     * @param status hook device
     */
    @Override
    public void setPhoneHookStatus(int status) {
        LogUtil.info(TAG, "setPhoneMuteStatus status: " + status);
        if (status == 0) {
            mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_HOOKSWITCH, true);
            mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_HOOKSWITCH, false);
        } else if (status == 1) {
            mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_DROP, true);
            mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_DROP, false);
        }
    }

    /**
     * Command to set phone hook status.
     *
     * @param status hook device
     * @param press press or release.
     */
    @Override
    public void setPhoneCallHookStatus(int status, int press) {
        LogUtil.info(TAG, "setPhoneCallHookStatus status: " + status);
        if (status == 0) {
            if (press == 1) {
                mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_HOOKSWITCH, true);
            } else {
                mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_HOOKSWITCH, false);
            }
        } else if (status == 1) {
            if (press == 1) {
                mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_DROP, true);
            } else {
                mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_DROP, false);
            }
        }
    }

    /**
     * Command to set phone hold status.
     *
     * @param status hold device
     */
    @Override
    public void setPhoneHoldStatus(int status) {
        LogUtil.info(TAG, "setPhoneHoldStatus status: " + status);
        mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_HOOKSWITCH, true);
        mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_HOOKSWITCH, false);
    }

    /**
     * Command to set phone hold status.
     *
     * @param status hold device
     * @param press press or release.
     */
    @Override
    public void setPhoneCallHoldStatus(int status, int press) {
        LogUtil.info(TAG, "setPhoneHoldStatus status: " + status);
        if (press == 1) {
            mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_HOOKSWITCH, true);
        } else {
            mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_HOOKSWITCH, false);
        }
    }

    /**
     * Command to set phone mute status.
     *
     * @param status mute device
     */
    @Override
    public void setPhoneMuteStatus(int status) {
        LogUtil.info(TAG, "setPhoneMuteStatus status: " + status);
        mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_MUTE, true);
        mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_MUTE, false);
    }

    /**
     * Command to set phone mute status.
     *
     * @param status mute device
     * @param press press or release.
     */
    @Override
    public void setPhoneCallMuteStatus(int status, int press) {
        LogUtil.info(TAG, "setPhoneCallMuteStatus status: " + status
            + " press = " + press);
        if (!mCarPlayConnect.checkIsIapSessionAvailable()) {
            return;
        }

        DeviceMirrorDevice linkDevice = mCarPlayConnect.getConnectedDevice();
        int currentDeviceHandle = linkDevice.getDeviceHandle();

        if (press == 1) {
            if (status == 1) {
                mIapController.iap_Call_MuteStatusUpdate(currentDeviceHandle, 0);

            } else {
                mIapController.iap_Call_MuteStatusUpdate(currentDeviceHandle, 1);
            }
        }
    }

    /**
     * Command to end phone.
     */
    @Override
    public void endPhone() {
        LogUtil.info(TAG, "endPhone");
        mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_DROP, true);
        mCarPlayStack.phoneKeyEvent(CarPlayTelephoneKey.KEY_DROP, false);
    }

    /**
     * Command to swap phone.
     */
    @Override
    public void swapPhone() {
        LogUtil.info(TAG, "swapPhone");
        mCarPlayIap2Manager.swapCpPhoneCallFromWidget();
    }

    /**
     * Command to merge phone.
     */
    @Override
    public void mergePhone() {
        LogUtil.info(TAG, "mergePhone");
        mCarPlayIap2Manager.mergeCpPhoneCallFromWidget();
    }

    /**
     * Command to dialTo.
     * @param num phone num.
     */
    @Override
     public void dialTo(String num) {
        LogUtil.info(TAG, "dialTo");
        mCarPlayIap2Manager.startCpPhoneCallFromDailTo(num);
    }

    /**
     * CACAQ-12948
     * end phone from widget.
     * @param press press or release.
     */
    @Override
    public void endPhoneCall(int press) {
        if (press == 1) {
            LogUtil.info(TAG, "endPhoneCall");
            int acceptAction = CALL_END_ACT_END_ALL;
            byte[] callUuid = new byte[0];
            mCarPlayIap2Manager.endCpPhoneCallFromWidget(acceptAction, callUuid);
        }
    }

    @Override
    public void switchDevPopupAction(int press) {
        mCarPlayResourceManager.switchDevPopupAction(press);
    }

    @Override
    public void changeFavorite() {
        LogUtil.info(TAG, "changeFavorite");
        mCarPlayIap2Manager.changeFavorite();
    }

    @Override
    public void startCpPhoneCallFromIpc(int id, int type, int row) {
        LogUtil.info(TAG, "startCpPhoneCallFromIpc row = " + row);
        mCarPlayIap2Manager.startCpPhoneCallFromIpc(id, type, row);
    }

    @Override
    public List<RecentListItem> getCpRecentList() {
        LogUtil.info(TAG, "getCpRecentList");
        return mCarPlayIap2Manager.getCpRecentList();
    }

    @Override
    public List<FavoriteListItem> getCpFavoriteList() {
        LogUtil.info(TAG, "getCpRecentList");
        return mCarPlayIap2Manager.getCpFavoriteList();
    }

    @Override
    public void startCpPhoneCallFromWidget(int type, int row) {
        LogUtil.info(TAG, "startCpPhoneCallFromWidget  type = "
                     + type + " row = " + row);
        mCarPlayIap2Manager.startCpPhoneCallFromWidget(type, row);
    }

    /**
     * judge whether is in carplay screen.
     */
    private boolean isInCarPlayScreen() {
        if (!mIsCpShowing) {
            return false;
        }

        // Power off or screen off started during cp showing.
        // cp is still in foreground(isCpShowing == true).
        // but knob should not be used to adjust focus.
        if (mCarPlayResourceManager.isInPowerOffScreenOffState()) {
            return false;
        }

        return true;
    }

    /**
     * isScreenInBorrowState.
     */
    public boolean isScreenInBorrowState() {
        return mCarPlayResourceManager.isScreenInBorrowState();
    }

    /**
     * judge whether is playing music.
     */
    private boolean isPlayingMusic() {
        return mCarPlayIap2Manager.isCarPlayMusicPlaying();
    }

    /**
     * set CpAppStateManager instance.
     */
    public void setCpAppStateManager() {
        mAudioResourceManager = mCarPlayResourceManager.getAudioResourceManager();
        mCpAudioFocusManager = mAudioResourceManager.getAudioFocusManager();
        mCpAppStateManager = mCpAudioFocusManager.getCpAppStateManager();
    }

    public void updateSerialNumberExternal(String serialNumber, DeviceMirrorDevice device) {
        super.updateSerialNumberByBtRequest(serialNumber, device);
    }

    public void updateSerialNumber(int devHandle, String serialNumber) {
        mCarPlayConnect.updateSerialNumber(devHandle, serialNumber);
        super.saveDeviceSerialNumber(serialNumber, mCarPlayConnect.getConnectedDevice());
    }

    class DeviceHandle {
        private DeviceMirrorDevice device;
        private int handle;

        public DeviceHandle(DeviceMirrorDevice device, int handle) {
            this.device = device;
            this.handle = handle;
        }

        public DeviceMirrorDevice getDevice() {
            return this.device;
        }

        public void setDevice(DeviceMirrorDevice device) {
            this.device = device;
        }

        public int getHandle() {
            return this.handle;
        }

        public void setHandle(int handle) {
            this.handle = handle;
        }
    }

    @Override
    public void next() {
        LogUtil.info(TAG, "next");
        if (!mCarPlayConnect.checkIsIapSessionAvailable()) {
            return;
        }

        DeviceMirrorDevice linkDevice = mCarPlayConnect.getConnectedDevice();
        int currentDeviceHandle = linkDevice.getDeviceHandle();
        mIapController.iap_playControl(currentDeviceHandle, IpodIapConst
                .IpodIapKeyTypeEnum.IPOD_KEY_NEXT_TRACK.getVal());
        mIapController.iap_playControl(currentDeviceHandle, IpodIapConst
                .IpodIapKeyTypeEnum.IPOD_KEY_RELEASE.getVal());
    }

    @Override
    public void nextCarPlay(int press) {
        LogUtil.info(TAG, "nextCarPlay press = " + press);
        if (!mCarPlayConnect.checkIsIapSessionAvailable()) {
            return;
        }

        DeviceMirrorDevice linkDevice = mCarPlayConnect.getConnectedDevice();
        int currentDeviceHandle = linkDevice.getDeviceHandle();

        if (press == 1) {
            mIapController.iap_playControl(currentDeviceHandle, IpodIapConst
                .IpodIapKeyTypeEnum.IPOD_KEY_NEXT_TRACK.getVal());
        } else {
            mIapController.iap_playControl(currentDeviceHandle, IpodIapConst
                .IpodIapKeyTypeEnum.IPOD_KEY_RELEASE.getVal());
        }
    }

    @Override
    public void previous() {
        LogUtil.info(TAG, "previous");
        if (!mCarPlayConnect.checkIsIapSessionAvailable()) {
            return;
        }

        DeviceMirrorDevice linkDevice = mCarPlayConnect.getConnectedDevice();
        int currentDeviceHandle = linkDevice.getDeviceHandle();
        mIapController.iap_playControl(currentDeviceHandle, IpodIapConst
                .IpodIapKeyTypeEnum.IPOD_KEY_PREV_TRACK.getVal());
        mIapController.iap_playControl(currentDeviceHandle, IpodIapConst
                .IpodIapKeyTypeEnum.IPOD_KEY_RELEASE.getVal());
    }

    @Override
    public void previousCarPlay(int press) {
        LogUtil.info(TAG, "previousCarPlay press = " + press);
        if (!mCarPlayConnect.checkIsIapSessionAvailable()) {
            return;
        }

        DeviceMirrorDevice linkDevice = mCarPlayConnect.getConnectedDevice();
        int currentDeviceHandle = linkDevice.getDeviceHandle();

        if (press == 1) {
            mIapController.iap_playControl(currentDeviceHandle, IpodIapConst
                .IpodIapKeyTypeEnum.IPOD_KEY_PREV_TRACK.getVal());
        } else {
            mIapController.iap_playControl(currentDeviceHandle, IpodIapConst
                .IpodIapKeyTypeEnum.IPOD_KEY_RELEASE.getVal());
        }
    }

    @Override
    public void playOrPause() {
        LogUtil.info(TAG, "playOrPause");
        if (!mCarPlayConnect.checkIsIapSessionAvailable()) {
            return;
        }

        DeviceMirrorDevice linkDevice = mCarPlayConnect.getConnectedDevice();
        int currentDeviceHandle = linkDevice.getDeviceHandle();
        //mIapController.iap_playControl(currentDeviceHandle, IpodIapConst
        //        .IpodIapKeyTypeEnum.IPOD_KEY_PLAY_PAUSE.getVal());
    }

    @Override
    public int getMusicStatus() {
        if (!mCarPlayConnect.checkIsIapSessionAvailable()) {
            return 0;
        }

        DeviceMirrorDevice linkDevice = mCarPlayConnect.getConnectedDevice();
        int currentDeviceHandle = linkDevice.getDeviceHandle();
        int musicStatus = mIapController.iap_getPlayStatus(currentDeviceHandle);
        LogUtil.info(TAG, "getMusicStatus musicStatus : " + musicStatus);
        if (musicStatus == DeviceMirrorConst.MusicStatus
            .MUSIC_STATUS_NOT_START.ordinal()) {
            return DeviceMirrorConst.MusicStatus.MUSIC_STATUS_NOT_START.ordinal();
        } else if (musicStatus == DeviceMirrorConst
            .MusicStatus.MUSIC_STATUS_PAUSED.ordinal()) {
            return DeviceMirrorConst.MusicStatus.MUSIC_STATUS_PAUSED.ordinal();
        } else {
            return DeviceMirrorConst.MusicStatus.MUSIC_STATUS_PLAYING.ordinal();
        }
    }

    public void forceExitProcess() {
        LogUtil.debug(TAG, "forceExitProcess");
        super.forceExitProcess();
    }

    /**
     *  This is for Touch Cp Icon Action.
     */
    private final BroadcastReceiver mTouchCpIconBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            LogUtil.debug(TAG, "mTouchCpIconBroadcastReceiver --- intent: " + intent);
            if (mCarPlayConnect.isConnected() || mCarPlayConnect.isSessionEstablished()) {
                mStartActivity = CpConst
                        .CarPlayStartActivity.CARPLAY_TOUCHICON_STARTACTIVITY;
                if (mIsSurfaceReqed == SURFACE_REQ_STATE_IDLE && !mCarPlayResourceManager.isCarPlayShown()) {
                    mCpWindowManager.showWinMgrSurfaceView();
                    mIsSurfaceReqed = SURFACE_REQ_STATE_APPLAUNCHED;
                }
                mCarPlayStack.appLaunch(CpStackConst.STACK_APP_DEFAULT);
                mCarPlayResourceManager.carPlayStatusChangedTo(CpStackConst.STACK_APP_DEFAULT);
            }
        }
    };

    public void resetStartActivityTag() {
        mStartActivity = CpConst
                .CarPlayStartActivity.CARPLAY_DEFAULT_STARTACTIVITY;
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

            if (type == CARPLAY_PLAY_INTENT_TEST_VALUE_PLAY) {
                LogUtil.info(TAG, "onReceive mBroadcastReceiver test accept");
                playCarPlay(1);
            } else if (type == CARPLAY_PLAY_INTENT_TEST_VALUE_PAUSE) {
                LogUtil.info(TAG, "onReceive mBroadcastReceiver test reject");
                playCarPlay(0);
            } else if (type == CARPLAY_PLAY_INTENT_TEST_VALUE_NEXT) {
                LogUtil.info(TAG, "onReceive mBroadcastReceiver test hold");
                // test in release image, need deleted in next release.
                // forceExitProcess();
            } else if (type == CARPLAY_PLAY_INTENT_TEST_VALUE_PREVIOUS) {
                LogUtil.info(TAG, "onReceive mBroadcastReceiver test mute");
                pauseCarPlay(0);
            } else if (type == CARPLAY_PLAY_INTENT_TEST_VALUE_FF) {
                LogUtil.info(TAG, "onReceive mBroadcastReceiver test end");
                nextCarPlay(1);
            } else if (type == CARPLAY_PLAY_INTENT_TEST_VALUE_FR) {
                LogUtil.info(TAG, "onReceive mBroadcastReceiver test fastRewind");
                nextCarPlay(0);
            } else if (type == CARPLAY_PLAY_INTENT_TEST_VALUE_STOPFFFR) {
                LogUtil.info(TAG, "onReceive mBroadcastReceiver test stopFastForwardOrRewind");
                previousCarPlay(1);
            } else if (type == CARPLAY_PLAY_INTENT_TEST_VALUE_SHUFFLE) {
                LogUtil.info(TAG, "onReceive mBroadcastReceiver test changeShuffle");
                previousCarPlay(0);
            } else if (type == CARPLAY_PLAY_INTENT_TEST_VALUE_REPEAT) {
                LogUtil.info(TAG, "onReceive mBroadcastReceiver test changeRepeat");
                changeRepeatCarPlay(1);
            } else if (type == CARPLAY_PLAY_INTENT_TEST_VALUE_GET_METADATA) {
                LogUtil.info(TAG, "onReceive mBroadcastReceiver test getMediaMetadata");
                changeRepeatCarPlay(0);
            } else if (type == CARPLAY_PLAY_INTENT_TEST_VALUE_GET_11) {
                LogUtil.info(TAG, "onReceive mBroadcastReceiver test changeRepeat");
                changeShuffleCarPlay(1);
            } else if (type == CARPLAY_PLAY_INTENT_TEST_VALUE_GET_12) {
                LogUtil.info(TAG, "onReceive mBroadcastReceiver test getMediaMetadata");
                changeShuffleCarPlay(0);
            } else if (type == CARPLAY_PLAY_INTENT_TEST_VALUE_GET_13) {
                LogUtil.info(TAG, "onReceive mBroadcastReceiver test native vr started");
                if (mCarPlayResourceManager != null) {
                    mCarPlayResourceManager.audioFocusChangedTo(ResourceConst.AudioId.NATIVE_TOMTOM_VR,
                        ResourceConst.AudioFocusNotify.AUDIOFOCUS_GAIN);
                }
            } else if (type == CARPLAY_PLAY_INTENT_TEST_VALUE_GET_14) {
                LogUtil.info(TAG, "onReceive mBroadcastReceiver test native vr stopped");
                if (mCarPlayResourceManager != null) {
                    mCarPlayResourceManager.audioFocusChangedTo(ResourceConst.AudioId.NATIVE_TOMTOM_VR,
                        ResourceConst.AudioFocusNotify.AUDIOFOCUS_LOSS);
                }
            } else if (type == CARPLAY_PLAY_INTENT_TEST_VALUE_GET_15) {
                LogUtil.info(TAG, "onReceive mBroadcastReceiver test native navi started");
                if (mCarPlayResourceManager != null) {
                    mCarPlayResourceManager.audioFocusChangedTo(ResourceConst.AudioId.NATIVE_INFO_AUDIO,
                        ResourceConst.AudioFocusNotify.AUDIOFOCUS_GAIN);
                }
            } else if (type == CARPLAY_PLAY_INTENT_TEST_VALUE_GET_16) {
                LogUtil.info(TAG, "onReceive mBroadcastReceiver test native navi stopped");
                if (mCarPlayResourceManager != null) {
                    mCarPlayResourceManager.audioFocusChangedTo(ResourceConst.AudioId.NATIVE_INFO_AUDIO,
                        ResourceConst.AudioFocusNotify.AUDIOFOCUS_LOSS);
                }
            } else if (type == CARPLAY_PLAY_INTENT_TEST_VALUE_GET_17) {
                LogUtil.info(TAG, "onReceive mBroadcastReceiver test low fuelData");
                testLowFuelData();
            } else if (type == CARPLAY_PLAY_INTENT_TEST_VALUE_GET_18) {
                LogUtil.info(TAG, "onReceive mBroadcastReceiver test no low fuelData");
                testNoLowFuelData();
            } else if (type == CARPLAY_PLAY_INTENT_TEST_VALUE_GET_19) {
                LogUtil.info(TAG, "onReceive mBroadcastReceiver test native vr alexa started");
                if (mCarPlayResourceManager != null) {
                    mCarPlayResourceManager.audioFocusChangedTo(ResourceConst.AudioId.NATIVE_ALEXA_VR,
                            ResourceConst.AudioFocusNotify.AUDIOFOCUS_GAIN);
                }
            } else if (type == CARPLAY_PLAY_INTENT_TEST_VALUE_GET_20) {
                LogUtil.info(TAG, "onReceive mBroadcastReceiver test native vr alexa stopped");
                if (mCarPlayResourceManager != null) {
                    mCarPlayResourceManager.audioFocusChangedTo(ResourceConst.AudioId.NATIVE_ALEXA_VR,
                            ResourceConst.AudioFocusNotify.AUDIOFOCUS_LOSS);
                }
            }
        }
    };

    @Override
    public void hidPlay() {
        LogUtil.info(TAG, "hidPlay");
        // CACDF-30130.
        mCarPlayStackCmdHandler.requestHidPlay(CarPlayPlayKey.KEY_PLAY);
    }

    @Override
    public void play() {
        LogUtil.info(TAG, "play");
        if (!mCarPlayConnect.checkIsIapSessionAvailable()) {
            return;
        }

        DeviceMirrorDevice linkDevice = mCarPlayConnect.getConnectedDevice();
        int currentDeviceHandle = linkDevice.getDeviceHandle();
        mIapController.iap_playControl(currentDeviceHandle, IpodIapConst
                .IpodIapKeyTypeEnum.IPOD_KEY_PLAY.getVal());
        mIapController.iap_playControl(currentDeviceHandle, IpodIapConst
                .IpodIapKeyTypeEnum.IPOD_KEY_RELEASE.getVal());
    }

    @Override
    public void playCarPlay(int press) {
        LogUtil.info(TAG, "playCarPlay press = " + press);
        if (!mCarPlayConnect.checkIsIapSessionAvailable()) {
            return;
        }

        DeviceMirrorDevice linkDevice = mCarPlayConnect.getConnectedDevice();
        int currentDeviceHandle = linkDevice.getDeviceHandle();

        if (press == 1) {
            mIapController.iap_playControl(currentDeviceHandle, IpodIapConst
                .IpodIapKeyTypeEnum.IPOD_KEY_PLAY.getVal());
        } else {
            mIapController.iap_playControl(currentDeviceHandle, IpodIapConst
                .IpodIapKeyTypeEnum.IPOD_KEY_RELEASE.getVal());
        }
    }

    @Override
    public void pause() {
        LogUtil.info(TAG, "pause");
        if (!mCarPlayConnect.checkIsIapSessionAvailable()) {
            return;
        }

        DeviceMirrorDevice linkDevice = mCarPlayConnect.getConnectedDevice();
        int currentDeviceHandle = linkDevice.getDeviceHandle();
        mIapController.iap_playControl(currentDeviceHandle, IpodIapConst
                .IpodIapKeyTypeEnum.IPOD_KEY_PAUSE.getVal());
        mIapController.iap_playControl(currentDeviceHandle, IpodIapConst
                .IpodIapKeyTypeEnum.IPOD_KEY_RELEASE.getVal());
    }

    @Override
    public void pauseCarPlay(int press) {
        LogUtil.info(TAG, "pauseCarPlay press = " + press);
        if (!mCarPlayConnect.checkIsIapSessionAvailable()) {
            return;
        }

        DeviceMirrorDevice linkDevice = mCarPlayConnect.getConnectedDevice();
        int currentDeviceHandle = linkDevice.getDeviceHandle();

        if (press == 1) {
            mIapController.iap_playControl(currentDeviceHandle, IpodIapConst
                .IpodIapKeyTypeEnum.IPOD_KEY_PAUSE.getVal());
        } else {
            mIapController.iap_playControl(currentDeviceHandle, IpodIapConst
                .IpodIapKeyTypeEnum.IPOD_KEY_RELEASE.getVal());
        }
    }

    @Override
    public void fastForward() {
        LogUtil.info(TAG, "fastForward");
        if (!mCarPlayConnect.checkIsIapSessionAvailable()) {
            return;
        }

        DeviceMirrorDevice linkDevice = mCarPlayConnect.getConnectedDevice();
        int currentDeviceHandle = linkDevice.getDeviceHandle();
        mIapController.iap_playControl(currentDeviceHandle, IpodIapConst
                .IpodIapKeyTypeEnum.IPOD_KEY_FF.getVal());
    }

    @Override
    public void fastRewind() {
        LogUtil.info(TAG, "fastRewind");
        if (!mCarPlayConnect.checkIsIapSessionAvailable()) {
            return;
        }

        DeviceMirrorDevice linkDevice = mCarPlayConnect.getConnectedDevice();
        int currentDeviceHandle = linkDevice.getDeviceHandle();
        mIapController.iap_playControl(currentDeviceHandle, IpodIapConst
                .IpodIapKeyTypeEnum.IPOD_KEY_REW.getVal());
    }

    /**
     *  stopFastForwardOrRewind.
     *  Using to stop ff and fr.
     */
    @Override
    public void stopFastForwardOrRewind() {
        LogUtil.info(TAG, "stopFastForwardOrRewind");
        if (!mCarPlayConnect.checkIsIapSessionAvailable()) {
            return;
        }

        DeviceMirrorDevice linkDevice = mCarPlayConnect.getConnectedDevice();
        int currentDeviceHandle = linkDevice.getDeviceHandle();
        mIapController.iap_playControl(currentDeviceHandle, IpodIapConst
                .IpodIapKeyTypeEnum.IPOD_KEY_END_FF_REW.getVal());
        mIapController.iap_playControl(currentDeviceHandle, IpodIapConst
                .IpodIapKeyTypeEnum.IPOD_KEY_RELEASE.getVal());
    }

    @Override
    public void changeShuffle() {
        if (!mCarPlayConnect.checkIsIapSessionAvailable()) {
            return;
        }

        int curMode = getShuffleMode();
        LogUtil.info(TAG, "changeShuffle");
        DeviceMirrorDevice linkDevice = mCarPlayConnect.getConnectedDevice();
        int currentDeviceHandle = linkDevice.getDeviceHandle();
        if (curMode == IpodIapConst.ShuffleMode.SHUFFLE_OFF) {
            mIapController.iap_setShuffle(currentDeviceHandle, IpodIapConst
                .IPodIapPlayModeShuffleEnum.IPOD_PLAY_MODE_SHUFFLE_TRACKS.getVal());
            mIapController.iap_playControl(currentDeviceHandle, IpodIapConst
                .IpodIapKeyTypeEnum.IPOD_KEY_RELEASE.getVal());

        } else if (curMode == IpodIapConst.ShuffleMode.SHUFFLE_TRACK) {
            mIapController.iap_setShuffle(currentDeviceHandle, IpodIapConst
                .IPodIapPlayModeShuffleEnum.IPOD_PLAY_MODE_SHUFFLE_OFF.getVal());
            mIapController.iap_playControl(currentDeviceHandle, IpodIapConst
                .IpodIapKeyTypeEnum.IPOD_KEY_RELEASE.getVal());

        }
    }

    @Override
    public void changeShuffleCarPlay(int press) {
        if (!mCarPlayConnect.checkIsIapSessionAvailable()) {
            return;
        }

        int curMode = getShuffleMode();

        LogUtil.info(TAG, "changeShuffleCarPlay press = " + press);
        DeviceMirrorDevice linkDevice = mCarPlayConnect.getConnectedDevice();
        int currentDeviceHandle = linkDevice.getDeviceHandle();

        if (press == 1) {
            if (curMode == IpodIapConst.ShuffleMode.SHUFFLE_OFF) {
                mIapController.iap_setShuffle(currentDeviceHandle, IpodIapConst
                    .IPodIapPlayModeShuffleEnum.IPOD_PLAY_MODE_SHUFFLE_TRACKS.getVal());

            } else if (curMode == IpodIapConst.ShuffleMode.SHUFFLE_TRACK) {
                mIapController.iap_setShuffle(currentDeviceHandle, IpodIapConst
                    .IPodIapPlayModeShuffleEnum.IPOD_PLAY_MODE_SHUFFLE_OFF.getVal());

            }

        } else {
            mIapController.iap_playControl(currentDeviceHandle, IpodIapConst
                .IpodIapKeyTypeEnum.IPOD_KEY_RELEASE.getVal());
        }
    }

    /**
     *  getShuffleMode.
     */
    @Override
    public int getShuffleMode() {
        if (!mCarPlayConnect.checkIsIapSessionAvailable()) {
            return 0;
        }

        DeviceMirrorDevice linkDevice = mCarPlayConnect.getConnectedDevice();
        int currentDeviceHandle = linkDevice.getDeviceHandle();
        int mode = mIapController.iap_getShuffle(currentDeviceHandle);
        LogUtil.info(TAG, "getShuffleMode state = " + mode);
        return mode;
    }

    @Override
    public void changeRepeat() {
        if (!mCarPlayConnect.checkIsIapSessionAvailable()) {
            return;
        }

        int curMode = getRepeatMode();

        LogUtil.info(TAG, "changeRepeat");
        DeviceMirrorDevice linkDevice = mCarPlayConnect.getConnectedDevice();
        int currentDeviceHandle = linkDevice.getDeviceHandle();
        if (curMode == IpodIapConst.RepeatMode.REPEAT_OFF) {
            mIapController.iap_setRepeat(currentDeviceHandle, IpodIapConst
                .IpodIapPlayModeRepeatEnum.IPOD_PLAY_MODE_REPEAT_ONE_TRACK.getVal());
            mIapController.iap_playControl(currentDeviceHandle, IpodIapConst
                .IpodIapKeyTypeEnum.IPOD_KEY_RELEASE.getVal());

        } else if (curMode == IpodIapConst.RepeatMode.REPEAT_ONETRACK) {
            mIapController.iap_setRepeat(currentDeviceHandle, IpodIapConst
                .IpodIapPlayModeRepeatEnum.IPOD_PLAY_MODE_REPEAT_ALL_TRACKS.getVal());
            mIapController.iap_playControl(currentDeviceHandle, IpodIapConst
                .IpodIapKeyTypeEnum.IPOD_KEY_RELEASE.getVal());

        } else {
            mIapController.iap_setRepeat(currentDeviceHandle, IpodIapConst
                .IpodIapPlayModeRepeatEnum.IPOD_PLAY_MODE_REPEAT_OFF.getVal());
            mIapController.iap_playControl(currentDeviceHandle, IpodIapConst
                .IpodIapKeyTypeEnum.IPOD_KEY_RELEASE.getVal());
        }
    }

    @Override
    public void changeRepeatCarPlay(int press) {
        if (!mCarPlayConnect.checkIsIapSessionAvailable()) {
            return;
        }

        int curMode = getRepeatMode();

        LogUtil.info(TAG, "changeRepeatCarPlay press = " + press);
        DeviceMirrorDevice linkDevice = mCarPlayConnect.getConnectedDevice();
        int currentDeviceHandle = linkDevice.getDeviceHandle();

        if (press == 1) {
            if (curMode == IpodIapConst.RepeatMode.REPEAT_OFF) {
                mIapController.iap_setRepeat(currentDeviceHandle, IpodIapConst
                    .IpodIapPlayModeRepeatEnum.IPOD_PLAY_MODE_REPEAT_ONE_TRACK.getVal());

            } else if (curMode == IpodIapConst.RepeatMode.REPEAT_ONETRACK) {
                mIapController.iap_setRepeat(currentDeviceHandle, IpodIapConst
                    .IpodIapPlayModeRepeatEnum.IPOD_PLAY_MODE_REPEAT_ALL_TRACKS.getVal());

            } else {
                mIapController.iap_setRepeat(currentDeviceHandle, IpodIapConst
                    .IpodIapPlayModeRepeatEnum.IPOD_PLAY_MODE_REPEAT_OFF.getVal());
            }

        } else {
            mIapController.iap_playControl(currentDeviceHandle, IpodIapConst
                .IpodIapKeyTypeEnum.IPOD_KEY_RELEASE.getVal());
        }
    }

    /**
     *  getRepeatMode.
     */
    @Override
    public int getRepeatMode() {
        if (!mCarPlayConnect.checkIsIapSessionAvailable()) {
            return 0;
        }

        DeviceMirrorDevice linkDevice = mCarPlayConnect.getConnectedDevice();
        int currentDeviceHandle = linkDevice.getDeviceHandle();
        int mode = mIapController.iap_getRepeat(currentDeviceHandle);
        LogUtil.info(TAG, "getRepeatMode state = " + mode);
        return mode;
    }

    /**
     * Get the Wi-Fi mac address of MD.
     */
    @Override
    public byte[] getWifiMacOfMd() {
        if (mCarPlayConnect != null) {
            return mCarPlayConnect.getWifiMacOfMd();
        } else {
            return null;
        }
    }

    /**
     * Check if cp session established failed.
     */
    @Override
    public boolean checkCpSessionFailed() {
        return mCarPlayConnect.checkCpSessionFailed();
    }

    /**
     * Test for low fuel data.
     */
    public void testLowFuelData() {
        LogUtil.info(TAG, "testLowFuelData");
        VehicleFuelData vehicleFuelData =
            VehicleDataProvider.getInstance(mContext).getVehicleFuelData();
        if (vehicleFuelData != null) {
            vehicleFuelData.setLowFuelStatus(true);
            vehicleStatusUpdate();
        }
    }

    /**
     * Test for no low fuel data.
     */
    public void testNoLowFuelData() {
        LogUtil.info(TAG, "testNoLowFuelData");
        VehicleFuelData vehicleFuelData =
            VehicleDataProvider.getInstance(mContext).getVehicleFuelData();
        if (vehicleFuelData != null) {
            vehicleFuelData.setLowFuelStatus(false);
            vehicleStatusUpdate();
        }
    }


    /**
     * The phone call state changed event will be notified to IMS.
     */
    public void phoneCallStateChanged(ResourceConst.PhoneStatus phoneCallState) {
        if (mResourceManager != null) {
            mResourceManager.phoneCallStateChanged(phoneCallState);
        }
    }

    /**
     * The phone display state changed event will be notified to IMS.
     */
    public void phoneDisplayStateChanged(
        ResourceConst.PhoneDisplayStatus phoneDisplayState) {
        if (mResourceManager != null) {
            mResourceManager.phoneDisplayStateChanged(phoneDisplayState);
        }
    }

    /**
     * The siri display state changed event will be notified to IMS.
     */
    public void setDeviceMirroringRunning(boolean isRunning) {
        if (mResourceManager != null) {
            mResourceManager.setDeviceMirroringRunning(isRunning);
        }
    }

    /**
     * The request of reset usb device.
     *
     * @param linkDevice The device which is status changed.
     * @param linkMode The mode of connection.
     */
    public void onVehicleReqResetUsb(DeviceMirrorDevice linkDevice,
        DeviceMirrorConst.DeviceMirrorMode linkMode) {
        LogUtil.info(TAG, "onVehicleReqResetUsb hander " + linkDevice.getDeviceHandle());
        super.onVehicleReqResetUsb(linkDevice, linkMode);
    }

    /**
     * Set WifiChannel5g.
     */
    @Override
    public void setWifiChannel5g(boolean isSupport5g) {
        LogUtil.info(TAG, "setWifiChannel5g isSupport5g = " + isSupport5g);
        mIsWifiChannel5g = isSupport5g;
    }

    @Override
    public void resetStartTag() {
        resetStartActivityTag();
    }

    /**
     * The request of set usb mode to host.
     *
     * @param linkDevice The device which is status changed.
     * @param linkMode The mode of connection.
     */
    public void onVehicleReqRoleUsbToHost(DeviceMirrorDevice linkDevice,
        DeviceMirrorConst.DeviceMirrorMode linkMode) {
        LogUtil.info(TAG, "onVehicleReqRoleUsbToHost hander " + linkDevice.getDeviceHandle());
        super.onVehicleRoleUsbToHost(linkDevice, linkMode);
    }

    /**
     * Show toast in userdebug version only.
     * param text: toast content.
     * param gravity: toast gravity.
     *
     */
    public void showToast(String text) {
        LogUtil.error(TAG, "showToast() text ='" + text + "', mIsUserDebug=" + mIsUserDebug);
        if (!mIsUserDebug) {
            return;
        }
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                int duration = Toast.LENGTH_SHORT;
                Toast popup = Toast.makeText(mContext, text, duration); // Toast needs context.
                popup.setGravity(Gravity.BOTTOM, 0, 0);
                popup.show();
            }
        });
    }

    /**
     * CACDF-43596.
     * upCarPlayNetInf.
     */
    public void upCarPlayNetInf(int usbPort) {
        mCarPlayConnect.upCarPlayNetInf(usbPort);
        if (mStartSessionInfo != null) {
            mStartSessionInfo.getIpV6Address(true, usbPort);
        }
    }

    /**
     * CACDF-55754.
     * Request audio focus may fail, when receive poweron notification.
     * So, use this notification when start siri in power off.
     */
    public void onPhoneCallStateChanged(ResourceConst.PowerStatus powerStatus) {
        LogUtil.info(TAG, "onPhoneCallStateChanged powerStatus " + powerStatus);
        if (powerStatus == ResourceConst.PowerStatus.STATUS_ON) {
            mCpAppStateManager.isPowerOn();
        }
    }

    /**
     * CACDF-68252.
     * notify when setSwitchModeFlag changed.
     */
    public void notifySwitchModeFlagChange() {
        LogUtil.info(TAG, "notifySwitchModeFlagChange");
        mCarPlayConnect.notifyUsbResetStarted();
    }

    /**
     * CACDF-75970.
     * need disconnect iap over bt before ipod connection..
     */
    public void ipodConnectStarted() {
        mCarPlayConnect.ipodConnectStarted();
    }

    /**
     * CACDF-56911.
     * cp show -> disconnect -> native show  extent 500ms issue.
     * Because it's too late start release screen when receive notification=2 from Stack.
     * So, release screen when Notify wired cp disconnect when receive usb poll error.
     */
    public void notifyWiredCpDisconnectFromPollError() {
        LogUtil.info(TAG, "notifyWiredCpDisconnectFromPollError");
        if (isInCarPlayScreen() && mCarPlayConnect.isUsbConnected()) {
            releaseScreen();
            // CACDF-106428
            // 1.Issue:
            // In this ticket, there is special timing when wired cp disconnect:
            // screen teardown --> session destory --> top activity changed
            // the screen state machine transition:
            // InCarPlay --> InTake -->InCarPlayDisconnect-->InTake.
            // In the end, we will clear the last screen mode flag wrongly.
            // it lead the last screen is hu screen.
            // 2.Solution:
            // we start a 1s timer when wired cp disconnect.
            // ignore the teardown and normal screen changed during the 1s timer.
            releaseScreenWiredCpDisconnect();
        }
    }

    /**
     * check support eap or not.
     */
    public boolean checkIsSupportEap() {
        return VehicleDataProvider.getInstance(mContext).checkIsSupportEap();
    }

    /**
     * CACDF-83719.
     * If it is wired connection, and iap deinit block,
     * call reset usb to release block.
     */
    public void notifyIapDeinitBlock() {
        LogUtil.info(TAG, "notifyIapDeinitBlock");
        if (mCarPlayConnect != null) {
            mCarPlayConnect.notifyIapDeinitBlock();
        }
    }

    /**
     * check and send device handle to ipod.
     */
    public void checkAndSendDeviceHandleToIpod() {
        LogUtil.info(TAG, "checkAndSendDeviceHandleToIpod ");
        if (mResourceManager != null) {
            setDeviceHandleToIpod(mResourceManager.getCpLastAudioFocusState());
        }
    }

    /**
     * CACAQ-15498, Only TOROMCA with 10.1 inch support MediLib
     * If source is CarPlay, set current device handle to Ipod,
     * Otherwise set -1 to Ipod
     */
    public void setDeviceHandleToIpod(boolean isCpActive) {
        LogUtil.info(TAG, "setDeviceHandleToIpod isCpActive: " + isCpActive);
        if (mVehicleDataProvider != null && mVehicleDataProvider.checkIsSupportCarPlayUseiPod()) {
            int handle = -1;
            handle = mIapController.getCarPlayDeviceHandle();
            mIapController.setCurrentCpDeviceHandle(handle);
        }

        mIapController.setCpActiveStatus(isCpActive);
    }

    /**
     * release screen when wired cp disconnect.
     */
    public void releaseScreenWiredCpDisconnect() {
        mCarPlayResourceManager.releaseScreenWiredCpDisconnect();
    }

    /**
     * Check if wireless CP in idle.
     */
    public boolean isCpWifiConnectActive() {
        return mCarPlayConnect.isWiFiActived();
    }

    /**
     * CACSS-11809
     * When CarLine is one of HDCC(DJ/D2/(DD/DP/DF)), DT", applying different
     * button action according to the return value "PNET_PROXI_UNIQUE_CORE_STEERING_WHEEL".
     */
    public int getProxiOfUniqueCoreSteeringWheel(String vehicleMode) {
        int uniqueCoreSteeringWheel =
            VehicleDataProvider.getInstance(mContext).getUniqueCoreSteeringWheelStatus();
        LogUtil.info(TAG, "getProxiOfUniqueCoreSteeringWheel /*Absent : 0x00, Present : 0x01*/: "
            + uniqueCoreSteeringWheel);
        if (VehicleConst.D2.equals(vehicleMode) || VehicleConst.DD.equals(vehicleMode)
            || VehicleConst.DJ.equals(vehicleMode) || VehicleConst.DP.equals(vehicleMode)
            || VehicleConst.DF.equals(vehicleMode) || VehicleConst.DT.equals(vehicleMode)) {
            return uniqueCoreSteeringWheel;
        }
        return -1;
    }

    /**
     * CarPlay Start Session.
     */
    public void carPlayStartSession() {
        LogUtil.info(TAG, "carPlayStartSession");
        mIsNeedCallStartSession = false;
        int port = PORT_NUMBER0;
        while (port <= PORT_NUMBER0) {
            port = mCarPlayStack.getListenPort();
            if (port <= PORT_NUMBER0) {
                LogUtil.info(TAG, "Did not get listen port, try again");
                try {
                    Thread.sleep(GET_ACCESSORY_BT_ADDR_TIME);
                } catch (Exception exx) {
                    LogUtil.info(TAG, "wait Exception");
                }
                continue;
            }
            LogUtil.info(TAG, "Get listen port: " + port);
            break;
        }
        boolean isUsbActived = mCarPlayConnect.isUsbActived();
        if (mChannel == 0) {
            if (!isUsbActived) {
                mNeedSendStartSession = true;
                return;
            } else {
                mChannel = 0;
                mWifissid = "test";
                mApPasswd = "test";
            }
        }
        mPublicKey = mCarPlayStack.getPairingIdentity();
        mAccessoryBtAddr = mCarPlayStack.getAccessoryBtAddr();
        DeviceMirrorDevice linkDevice = mCarPlayConnect.getConnectedDevice();
        mCarplayVersion = mCarPlayStack.getCarplayStackVersion();
        if (mCarplayVersion == null) {
            LogUtil.info(TAG, "mCarplayVersion is null");
            return;
        }
        if (mStartSessionInfo == null) {
            LogUtil.info(TAG, "mStartSessionInfo is null");
            return;
        }
        int currentDeviceHandle = -1;

        if (isUsbActived) {
            // CACDF-132144, get device handle via CarPlayIapSessionManager
            // In case switch from wireless CarPlay to wired CarPlay with same device,
            // the device handle may be get wifi not usb
            currentDeviceHandle = getInitHandle(IpodIapConst.TransportMode.TRANSPORT_MODE_USB_CP);
            mStartSessionInfo.setUsbConnected(WIRED_CARPLAY_SESSION);
        } else {
            // CACDF-132603, get device handle via CarPlayIapSessionManager
            // In case the first time connected wireless CarPlay,
            // the device handle may be -1 if get from device
            currentDeviceHandle = getInitHandle(IpodIapConst.TransportMode.TRANSPORT_MODE_BT);
            mStartSessionInfo.setUsbConnected(WIRELESS_CARPLAY_SESSION);
        }
        if (currentDeviceHandle == -1) {
            LogUtil.info(TAG, " error current DeviceHandle " + currentDeviceHandle);
            currentDeviceHandle  = linkDevice.getDeviceHandle();
            // CACDF-131339 Set SecurityType to WPA3 Personal Transition Mode.
            mStartSessionInfo.setSecurityType(
                CarPlayStartSessionInfo.CARPLAY_WIRELESS_WPA3_PERSIONAL_TRANSITION_MODE);
        }
        LogUtil.info(TAG, " carPlayStartSession mPublicKey: " + mPublicKey);
        LogUtil.info(TAG, " carPlayStartSession mAccessoryBtAddr: " + mAccessoryBtAddr);
        LogUtil.info(TAG, " carPlayStartSession isUsbActived: " + isUsbActived);
        LogUtil.info(TAG, " carPlayStartSession port: " + port);
        LogUtil.info(TAG, " carPlayStartSession currentDeviceHandle: " + currentDeviceHandle);
        LogUtil.info(TAG, " carPlayStartSession ipAddress: " + mStartSessionInfo.getIpAddress());

        mStartSessionInfo.setListenPort(port);
        mStartSessionInfo.setPublicKey(mPublicKey);
        mStartSessionInfo.setAccessoryBtAddr(mAccessoryBtAddr);
        mStartSessionInfo.setWifissid(mWifissid);
        mStartSessionInfo.setApPasswd(mApPasswd);
        mStartSessionInfo.setChannel(mChannel);
        mStartSessionInfo.setCarplayStackVersion(mCarplayVersion);
        mIapController.iap_CarPlayStartSession(currentDeviceHandle, mStartSessionInfo);
        mNeedSendStartSession = false;
    }

    /**
     * CarPlay Availabilty Updated.
     */
    public void carPlayAvailabiltyUpdated(boolean isUsbCapabilty) {
        LogUtil.info(TAG, "carPlayAvailabiltyUpdated isUsbCapabilty: " + isUsbCapabilty);
        LogUtil.info(TAG, " isUsbActived: " + mCarPlayConnect.isUsbActived()
            + " isWiFiActived: " + mCarPlayConnect.isWiFiActived());
        if ((mCarPlayConnect.isUsbActived() && isUsbCapabilty)
            || (mCarPlayConnect.isWiFiActived() && !isUsbCapabilty)) {
            int ret = mCarPlayStack.createCarPlay();
            if (ret == 0) {
                carPlayStartSession();
            } else {
                mIsNeedCallStartSession = true;
            }
        }
    }

    /**
     * Check if support UiMode Change.
     */
    public boolean supportUiModeChange() {
        boolean ret = false;
        if (mVehicleDataProvider != null) {
            ret = mVehicleDataProvider.checkSupportUiMode();
        }
        return ret;
    }

    /**
     * get user operation popup flag.
     * @return True : user operation popup, false : not user operation popup.
     */
    public boolean isUserOperation() {
        if (mResourceManager != null) {
            return mResourceManager.isUserOperation();
        }
        return false;
    }

    /**
     * Sync Connection Idle Status.
     */
    public void syncConnectionIdleStatus(int linkType, DeviceMirrorDevice device) {
        if (mCarPlayConnect != null) {
            mCarPlayConnect.syncConnectionIdleStatus(linkType, device);
        }
    }

    /**
     * Get Ui mode from system setting.
     */
    public int getUiModeFromSetting() {
        int ret = super.getUiModeFromSetting();
        return ret;
    }

    /**
     * resource change notification.
     */
    public void resourceChanged(int screenEntity, int audioEntity) {
        mCpAppStateManager.resourceChanged(screenEntity, audioEntity);
    }

    /**
     * CACDF-92554.
     */
    public void notifyStartVehicleStatus(int rangeWarningValid, int rangeTypeValid) {
        LogUtil.info(TAG, "notifyStartVehicleStatus");
        mIsVehicleStatusStartUpdate = true;
        mRangeWarningValid = rangeWarningValid;
        mRangeTypeValid = rangeTypeValid;
        vehicleStatusUpdate();
    }

    public void notifyStopVehicleStatus() {
        mIsVehicleStatusStartUpdate = false;
    }

    private void vehicleStatusUpdate() {
        LogUtil.info(TAG, "vehicleStatusUpdate mIsVehicleStatusStartUpdate: " + mIsVehicleStatusStartUpdate);
        if (mIsVehicleStatusStartUpdate && isSupportVehicleStatus()) {
            VehicleDataProvider vehicle = VehicleDataProvider.getInstance(mContext);
            int engineType = vehicle.getVehicleEngineType();
            LogUtil.info(TAG, "vehicleStatusUpdate engineType: " + engineType);
            VehicleFuelData vehicleFuelData =
                    VehicleDataProvider.getInstance(mContext).getVehicleFuelData();
            int isLowFuelWarning = 0;
            if ((vehicleFuelData != null) && vehicleFuelData.getLowFuelStatus()) {
                isLowFuelWarning = VEHICLE_LOW_FUEL_STATUS;
            }
            DeviceMirrorDevice linkDevice = mCarPlayConnect.getConnectedDevice();
            int currentDeviceHandle = linkDevice.getDeviceHandle();
            mIapController.iap_startVehicleStatus(currentDeviceHandle, engineType, isLowFuelWarning,
                mRangeWarningValid, mRangeTypeValid);
        }
    }

    private boolean isSupportVehicleStatus() {
        String vehicleType = ProjectionProperties.getInstance().get(VehicleConst.DEBUG_VEHICLE_TYPE, "CompassMX");
        LogUtil.info(TAG, "isSupportVehicleStatus vehicleType: " + vehicleType);
        if (vehicleType.equals("CompassMX") || vehicleType.equals("GCherokee")) {
            return true;
        }
        return false;
    }

    public boolean checkIsHasNativeVr() {
        return CarPlayNaviVrManager.getInstance().checkIsHasNativeVr();
    }
}

