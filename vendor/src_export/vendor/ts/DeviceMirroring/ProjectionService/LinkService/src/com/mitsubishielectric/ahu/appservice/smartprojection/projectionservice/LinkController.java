///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    LinkController.java
/// @brief   The controller class
/// @details The controller class of all service java class ,call other classess
///           and receive callback of other classess
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-01
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-01                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////


package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.BroadcastReceiver;
import android.content.IntentFilter;
import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.ComponentName;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.hardware.usb.UsbConfiguration;
import android.hardware.usb.UsbInterface;
import android.net.wifi.WifiConfiguration;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.HandlerThread;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.Surface;
import android.os.SystemClock;
import android.os.RemoteException;
import android.net.wifi.WifiManager;
import android.net.wifi.WifiInfo;
import com.mitsubishielectric.ahu.efw.lib.cms.BluetoothOobInfo;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants.WifiModes;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceQuery;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.IUsbModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.AddBtDeviceResult;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceEvent;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeRequest;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerService;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.IpodIapConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.SurfaceData;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.RecentListItem;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.FavoriteListItem;
import com.mitsubishielectric.ahu.appservice.smartprojection.ipod.IapController;
import com.mitsubishielectric.ahu.appservice.smartprojection.ipod.IapListener;
import com.mitsubishielectric.ahu.appservice.smartprojection.ipod.IapDeviceConfig;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.BluetoothConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.BluetoothController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.BluetoothListener;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.RfCommConnectionListener;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.RfCommController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.Const;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.DatabaseOpenHelper;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.DeviceStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.MobileDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.StatusConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.ProjectionProperties;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.device.DeviceManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.device.DeviceMonitor;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone.AapWireController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone.AapWirelessController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone.CarPlayWireController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone.CarPlayWirelessController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone.ClAndroidWireController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone.CliPhoneWireController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone.IpodWireController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone.PhoneController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone.PhoneManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone.PhoneManagerFactory;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone.PhoneManagerListener;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone.ModeController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone.VehicleController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone.WireLessPhoneController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone.WirePhoneController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceListener;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.PopupData;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.VideoResourceManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.LastAudioNotify;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.ProjectionMediaMetadata;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.SubDisplayCallback;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.SubDisplayManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.ProjectionMediaStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.WifiConnectInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.wifi.WifiAccessPoint;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.wifi.WifiAccessPointListener;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.hardkey.HardKeyManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.NotificationController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleDataProvider;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.NotificationManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.PopupWindowManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.PopupWindowCallback;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.data.PopupWindowData;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.PopupWindowConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.PopupWindowConst.PopupWindowType;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.decrypt.DecryptKeyManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.decrypt.DecryptKeyManager.DecryptKeyListener;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.tcp.TcpServer;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.CarPlayManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.ProjectionAvailableManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.ProjectionAvailableManager.ConfigUpdateListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcManagerTelematicRequestInterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcMangerServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.Iipcmanagerserviceinterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneStatus;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneData;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.CallListItem;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.MetaDataInformation;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TelematicSettingRequest;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TurnByTurnInformation;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IStartOobPairingCallback;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.IPhoneService;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IPhoneCallStateListener;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CpConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.resourcemanager.CarPlayLastUserMode;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Collection;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.io.IOException;

import static com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.hardkey.HardKeyManager.KEYS_LISTEN_TO_VR_OR_CALL;
import static com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.hardkey.HardKeyManager.PRIORITYS_LISTEN_TO_VR_OR_CALL;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.AUDIO_MODE_MANAGER;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.CPU_COM_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_CONFIG_READER_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.POPUP_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.KEYINSTALLDIAG_SERVICE;


/**
 * The controller class of all service java class ,call other classess
 * and receive callback of other classess.
 */
public class LinkController {

    //For Unit test only start
    public static boolean UNITTEST = false;
    public boolean mConnect = false;
    public boolean mDisconnect = false;
    public boolean mShow = false;
    public boolean mHide = false;
    public boolean mGetLinkStatus = false;
    public boolean mScreenTouchEvent = false;
    public boolean mGetDeviceList = false;
    public boolean mGetCurrLinkMode = false;
    public boolean mOnUsbDeviceAttach = false;
    public boolean mOnUsbDeviceDetach = false;
    public boolean mOnBluetoothDeviceAttach = false;
    public boolean mOnBluetoothDeviceDetach = false;
    public boolean mNotifyFirewallSettingFinished = false;
    public boolean mListenForWirelessDevice = false;
    public boolean mNotifyWifiConnectStatus = false;
    public boolean mNotifyOtherBtDevicesStatus = false;
    public boolean mNotifyBtDeviceDeleted = false;
    public boolean mNotifyBtVisibleStatus = false;
    public boolean mNotifyBluetoothPairingRequest = false;
    public boolean mNotifyBluetoothHfpConnected = false;
    public boolean mNotifyBtDiscoveryFinished = false;
    public boolean mNotifyBtDisconnected = false;
    public boolean mGetSoftwareVersion = false;
    public boolean mGetConnectedDevice = false;
    public boolean mGetMemoryDeviceList = false;
    public boolean mNotifyOobPairComplete = false;
    public boolean mNotifyWifiApInfo = false;
    public boolean mNotifyBtDevicesDisconnected = false;
    public boolean mIsReqCreateWiFiAp = false;
    public boolean mIsMdReqConnectWirelessAa = false;
    public boolean mIsAaWaitWifiApInfo = false;
    public boolean mIsShowMirrorHmiByCall = false;
    //For Unit test only end

    /**
     * TAG.
     */
    private static final String TAG = "LinkController";

    /**
     * Last connect device bt addr.
     */
    private String mLastAaBtMac = null;

    /**
     * Start Wi-Fi hotspot point: 5G wifi.
     */
    public static final int WIFI_5GHZ_BAND = 0;
    public static final int WIFI_2GHZ_BAND = 1;

    /**
     * //CACAQ-19055.
     * wifi connect status.
     */
    public static final int WIFI_DISCONNECTED = 0;
    public static final int WIFI_CONNECTED    = 1;
    /**
     * wifi connected,no reason parameter.
     */
    public static final int CONNECT_NO_REASON = -1;

    // CACAQ-19055.
    // Disconnect by iPhone.
    private boolean mWifiDisconnectByiPhone = false;

    /**
     * The timeout of waiting RFCOMM connection before calling connectHfpDevice.
     */
    private static final long WAIT_RFCOMM_CONNECTION_TIMEOUT_LESS = 2000;
    private static final long WAIT_RFCOMM_CONNECTION_TIMEOUT_LONG = 5000;
    private static final int CARET_NONE = 0;
    private static final int CARET_UP = 201;
    private static final int CARET_DOWN = 202;
    private static final int PROFILE_HFP_CAP = 0;
    private int mCurrentCaretStatus = -1;
    private boolean mCaretState = false;
    private static final int MISSED_CALL_ENABLE = 1;
    private static final int SYSSETTING_NIGHT_MODE = 1;

    private static final String PHONE_ITEM = "com.mitsubishielectric.ahu.app.phone";

    private static final String BUNDLE_TAB_POSITION = "BUNDLE_TAB_POSITION";

    private static final String EXTRA_MEDIA = "EXTRA_MEDIA";

    private static final int WAIT_TIME_BEFORE_RESTART_WIFI_AP = 10;

    private static final int MAX_WAIT_RECONNECT_HFP_TIME = 10 * 1000;

    private static final int WAIT_HFP_RECONNECT_TIME_COUNT = 10;

    private static final int WAIT_IAP_DEINIT_SLEEP_1000 = 1000;

    private static final int WAIT_BTRFCOMM_STOP_SLEEP_20 = 20;

    private static final int MIN_WIFI_5G_AP_CHANNEL = 36;

    // add for CACDF-102100,if duration time >= 255min,send 254min59sec to IPC.
    private static final int IPC_MAX_MEDIA_DURATION_SEC = 15300;

    private static final int NOTIFY_IPX_MAX_DURATION_MIN = 254;

    private static final int NOTIFY_IPX_MAX_DURATION_SEC = 59;

    /**
     * InfotainmentStateService service name.
     */
    private static final String IMS_SERVICE_NAME
            = "com.mitsubishielectric.ahu.appservice"
            + ".infotainmentstatemanager.InfotainmentStateService";

    /**
     * InfotainmentStateService package name.
     */
    private static final String IMS_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.appservice.infotainmentstatemanager";

    /**
     * Media service name.
     */
    private static final String MS_SERVICE_NAME
            = "com.mitsubishielectric.ahu.appservice.mediaservice.MediaService";

    /**
     * Finish Show Activity Broadcast Action Name.
     */
    private static final String FINISH_SHOW_ACTIVITY_ACTION
            = "com.mitsubishielectric.ahu.appservice.showprojection.displayactivity.RECEIVER_FINISH_ACTION";

    /**
     * IDeviceManagerService package name.
     */
    private static final String IDMS_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.appservice.devicemanagerservice";

    /**
     * IDeviceManagerService service name.
     */
    private static final String IDMS_SERVICE_NAME
            = "com.mitsubishielectric.ahu.appservice.devicemanagerservice.DeviceManagerService";

    /**
     * IPhoneService package name.
     */
    private static final String IPHONE_SERVICE_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.appservice.phoneservice";

    /**
     * ISystemSetting service name.
     */
    private static final String ISYSTEMSETTING_SERVICE_NAME
            = "com.mitsubishielectric.ahu.appservice.systemsettingservice.SystemSettingService";

    /**
     * IPhoneService service name.
     */
    private static final String IPHONE_SERVICE_NAME
            = "com.mitsubishielectric.ahu.appservice.phoneservice.PhoneService";

    /**
     * FeasureSet service name.
     */
    private static final String FEATURE_SET_SERVICE_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.appservice.featuresetservice";

    /**
     * FeasureSet class name for FeatureSetService.
     */
    public static final String FEATURE_SET_SERVICE_SERVICE_NAME
            = "com.mitsubishielectric.ahu.appservice.featuresetservice.FeatureSetService";

    private static final String IPC_NO_DEVICE_INDEX = "cluster_no_device_text";

    private long mLastHfpDisconnectTime = -1;
    private long mWaitHfpReconnectTime = -1;

    private String mDeviceNode = "";
    private static final String USB_NCM_IFNAME = "USB_NCM_IFNAME";

    /**
     * The vehicle power start flag.
     */
    private boolean mIsVehiclePowerStart = false;

    /**
     * The vehicle power start flag.
     */
    private boolean mIsSleepOrStandby = false;

    /**
     * The could show pair flag.
     */
    public boolean mIsNeedShowPair = false;

    /**
     * The refuse Pair flag.
     */
    public boolean mIsStartReconnectRfp = false;

    /**
     * The Ism service binder.
     */
    private IInfotainmentStateManagerService mIsmService;

    /**
     * The Idms service binder.
     */
    private IDeviceManagerService mIDeviceManagerService;

    /**
     * Variable to store object of IPhoneService.
     */
    private IPhoneService mIPhoneService;

    /**
     * Member variable to hold the instance on IipcManagerTelematicRequestInterface.
     */
    private IipcManagerTelematicRequestInterface mIipcManagerTelematicRequestInterface = null;

    /**
     * Instance of ISystemSettingServiceInterface.
     */
    private ISystemSettingServiceInterface mSystemSettingServiceInterface = null;

    /**
     * System Setting Listener.
     */
    private SystemSettingsServiceListener mSystemSettingServiceListener = null;

    /**
     * Variable to store value of VehicleSetupAudioRepetition.
     */
    private int mVehicleSetupAudioRepetition = IPC_AUDIO_REPETITION_OFF;

    /**
     * Variable to store value of VehicleSetupPhoneRepetition.
     */
    private int mVehicleSetupPhoneRepetition = IPC_PHONE_REPETITION_ABSENT;

    /**
     * Variable to store value of VehicleSetupNaviRepetition.
     */
    private int mVehicleSetupNaviRepetition = IPC_NAVI_REPETITION_ABSENT;

    /**
     * The Conext object.
     */
    private Context mContext;
    /**
     * The LinkController object.
     */
    private static LinkController mLinkController = new LinkController();
    /**
     * The class of device monitor.
     */
    private DeviceMonitor mDeviceMonitor;
    /**
     * The class of device manager.
     */
    private DeviceManager mDeviceManager;
    /**
     * Android Auto manager.
     */
    private PhoneManager mAndroidAutoManager;
    /**
     * CarPlay manager.
     */
    private PhoneManager mCarPlayManager;
    /**
     * CarLife manager.
     */
    private PhoneManager mCarLifeManager;
    /**
     * The Android auto wire controller.
     */
    private AapWireController mAapWireController;
    /**
     * The carPlay wire controller.
     */
    private CarPlayWireController mCpWireController;

    /**
     * The Android auto wireless controller.
     */
    private AapWirelessController mAapWirelessController;
    /**
     * The CarPlay wireless controller.
     */
    private CarPlayWirelessController mCpWirelessController;
    /**
     * The Ipod wire controller.
     */
    private IpodWireController mIpodWireController;
    /**
     * The Android CarLife wire controller.
     */
    private ClAndroidWireController mClAndroidWireController;
    /**
     * The iPhone CarLife wire controller.
     */
    private CliPhoneWireController mCliPhoneWireController;

    /**
     * The callback of HmiListener.
     */
    private HmiListener mServiceHmiCallback;

    /**
     * Iap Controller For the operation of iap authentication.
     */
    private IapController mIapController;

    private ConnectionManagementServiceManager mConnectionManagementServiceManager = null;

    private NotificationController mNotificationController;

    private RfCommController mRfCommController;

    private TcpServer mTcpServer;

    private Map<Integer, Set> mInvalidVidPidMap = new HashMap<Integer, Set>();

    private boolean mIsNeedConnectWirelessDevice = false;

    /**
     * The HFP connect failed notify CMS status.
     */
    private boolean mIsHfpReconnect = false;

    private DeviceMirrorDevice mNeedConnectDevice;

    private DeviceMirrorDevice mCancelDevice = null;

    private DeviceMirrorDevice mListenDevice = null;
    private boolean mIsListenForWirelessReceive = false;
    private boolean mIsBtTurnOn = false;
    private int mCapabilitiesDeviceId = -1;

    private int mNeedToConnectDeviceId = -1;
    /**
     * The id of pupup window.
     */
    private volatile int mPopupId = -1;

    /**
     * The id of pupup window.
     */
    private volatile int mSecandaryPopupId = -1;

    /**
     * The id of loading pupup window.
     */
    private volatile int mLoadingPopupId = -1;

    /**
     * The usb point need to reset flag.
     */
    private boolean mIsResetVbusFlg = false;

    /**
     * The usb point is Apple device Real Attached.
     */
    private boolean mIsAppleAttached = false;

    /**
     * The wait reset usb flag.
     */
    public boolean mIsWaitResetUsbFlg = false;

    /**
     * The need init system start flag.
     */
    private boolean mIsInitSystemStart = false;

    /**
     * The wifi info return flag.
     */
    private boolean mIsNotifyWifiInfo = false;

    /**
     * The vehicle data start flag.
     */
    private boolean mIsVehicleDataStart = false;

    /**
     * Need request Device information.
     */
    private boolean mIsNeedRequestDeviceInfo = false;

    private HandlerThread mHandlerThread;
    private Handler mChildHandler;
    private static final int ID_REQUEST_DEVICE_INFO = 1;

    private int mNeedUpdateCapabilityDev = -1;

    /**
     * The reset usb device.
     */
    private DeviceMirrorDevice mResetUsbDevice = null;

    /**
     * The device wait wifi info to connect.
     */
    private DeviceMirrorDevice mWaitWifiInfoAaDevice = null;

    /**
     * The wait connect device in reset usb.
     */
    private DeviceMirrorDevice mCallConnectInUsbResetDevice = null;
    /**
     * Carlife reconnect device.
     */
    private DeviceMirrorDevice mCarlifeReconnectDevice = null;
    /**
     * Switch Carlife connect device.
     */
    public UsbDevice mSwitchSameDevice = null;

    private boolean mIsMdWifiStartTimeout = false;

    public static final int WIFI_AP_MODE_CP_5G = 0;
    public static final int WIFI_AP_MODE_CP_2G = 1;
    public static final int WIFI_AP_MODE_AA_5G = 2;
    private int[] mAaWifiChannels5g = null;
    private int[] mCpWifiChannels5g = null;
    private int[] mCpWifiChannels2g = null;
    private boolean mIsCpWifiChannels5g = true;

    /**
     * Width and height of projection Screen.
     * Set by Android Auto and send them by ResourceManager.setScreenSpec.
     */
    private int mScreenWidth = -1;
    private int mScreenHeight = -1;
    /**
     * Frx popup id.
     */
    private int mFrxPopupId = -1;

    /**
     * Whether cp is in roleswitch.
     */
    private boolean mIsRoleSwitch;

    /**
     * Whether rfcomm already connected.
     */
    private boolean mHasRfcommConnected;

    /**
     * Whether call connecte method during reset usb.
     */
    private boolean mCallConnectInUsbReset = false;
    /**
     * Whether conect wired AA.
     */
    public boolean mLastConnectWiredAa = false;
    /**
     * Whether CP is in delay show FRX.
     */
    public boolean mCpInDelayShowFrx = false;
    /**
     * Receive finish show activity or not.
     */
    public boolean mIsRecFinishActivity = false;
    /**
     * Need show after switch popup.
     */
    public boolean mIsNeedShowAfterSwitch = false;
    /**
     * Whether Rfcom server start or not.
     */
    public boolean mIsRfcomServerStart = false;
    /**
     * Whether Send ipc info after ign on.
     */
    public boolean mIsSendIpcAfterIgn = false;

    private Object mReconnectingLock = new Object();

    private static final int WIFI_MAC_ADDR_BYTE_LEN = 6;
    private static final int WIFI_MAC_ADDR_STR_LEN = 16;

    // MediaHub front port number.
    public static final int MEDIAHUB_PROT_NUMBER_0 = 0;
    public static final int MEDIAHUB_PROT_NUMBER_1 = 1;
    public static final int MEDIAHUB_PROT_NUMBER_2 = 2;
    public static final int MEDIAHUB_PROT_NUMBER_3 = 3;
    public static final int MEDIAHUB_PROT_NUMBER_4 = 4;

    // Audio Repetition from IPC.
    public static final int IPC_AUDIO_REPETITION_ON = 0;
    public static final int IPC_AUDIO_REPETITION_OFF = 1;

    // Phone Repetition from IPC.
    public static final int IPC_PHONE_REPETITION_ABSENT = 0;
    public static final int IPC_PHONE_REPETITION_PRESENT = 1;

    //Navi Repetition from IPC.
    public static final int IPC_NAVI_REPETITION_ABSENT = 0;
    public static final int IPC_NAVI_REPETITION_PRESENT = 1;

    public static final int SWITCH_POPUP_SHOW = 0;
    public static final int SWITCH_POPUP_X = 1;
    public static final int SWITCH_POPUP_NO = 2;

    // Request action to CMS,such as aoa.
    public static final int SWITCH_MODE_INIT = -1;
    public static final int SWITCH_MODE_AOA = 0;
    public static final int SWITCH_MODE_ROLESWITCH = 1;
    public static final int SWITCH_MODE_RESET_USB = 2;
    public static final int SWITCH_MODE_HOST_GENERAL = 3;
    private int mSwitchMode = -1;

    // media information.
    private String mMediaSong = null;
    private String mArtistName = null;
    private String mAlbumName = null;

    private boolean mIsForce = false;
    private boolean mIsChgLanguageUpdate = false;
    private boolean mNeedCheckAaDevice = false;

    private ESystemState mEsystemState = ESystemState.IDLE;
    private BluetoothConst.BtPhoneStatus mBtPhoneStatus = BluetoothConst
        .BtPhoneStatus.PHONE_STATUS_IDLE;

    private WifiConnectInfo mWifiConnectInfo = null;
    private class LastDeviceInfo {
        public int deviceId = -1;
        public byte[] wifiMac = null;
        public boolean isWifiConnected = false;
    }

    private Object mLastDeviceLock = new Object();
    private LastDeviceInfo mCpLastDevice = null;
    private byte[] mMacBuffer = new byte[WIFI_MAC_ADDR_BYTE_LEN];

    /**
     * Member variable to hold the instance on IFeatureSetService.
     */
    private IFeatureSetService mFeatureSetService = null;


    /**
     * Whether call ipc manager service play .
     */
    private AtomicBoolean mInIpcAudioPlayStatus = new AtomicBoolean(false);

    private Handler mHander = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            onReceiveMessage(msg);
        }
    };

    private void setupWifiApForce(DeviceMirrorDevice linkDevice) {
        LogUtil.info(TAG, "setupWifiApForce " + (linkDevice != null)
            + " " + (mConnectionManagementServiceManager != null)
            + " " + mIsVehiclePowerStart
            + " " + mIsSleepOrStandby);
        if (mConnectionManagementServiceManager != null && linkDevice != null
            && mIsVehiclePowerStart
            && !mIsSleepOrStandby) {
            LogUtil.debug(TAG, "setupWifiApForce mIsReqCreateWiFiAp: " + mIsReqCreateWiFiAp
                + " AA " + (mAaWifiChannels5g != null ? mAaWifiChannels5g.length : "null")
                + " CP " + (mCpWifiChannels5g != null ? mCpWifiChannels5g.length : "null")
                + " " + (mCpWifiChannels2g != null ? mCpWifiChannels2g.length : "null"));
            LogUtil.debug(TAG, "setupWifiApForce isAapMode: " + linkDevice.isAapMode()
                + " isCarPlayMode: " + linkDevice.isCarPlayMode());
            LogUtil.info(TAG,"setupWifiApForce mIsCpWifiChannels5g: " + mIsCpWifiChannels5g);
            if (linkDevice.isCarPlayMode()) {
                // CACDF-111511, if the list of wifi channels is empty, reget support wifi channels again
                if ((mIsCpWifiChannels5g && (mCpWifiChannels5g == null || mCpWifiChannels5g.length <= 0))
                    || (!mIsCpWifiChannels5g && (mCpWifiChannels2g == null || mCpWifiChannels2g.length <= 0))) {
                    LogUtil.info(TAG,"The list of wifi channels is empty, reget support wifi channels again");
                    refreshSupportedWiFiChannels();
                }
                if (mIsCpWifiChannels5g && mCpWifiChannels5g != null && mCpWifiChannels5g.length > 0) {
                    mConnectionManagementServiceManager.setupWifiApWithMode(WIFI_5GHZ_BAND,
                        DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY);
                } else if (!mIsCpWifiChannels5g && mCpWifiChannels2g != null && mCpWifiChannels2g.length > 0) {
                    mConnectionManagementServiceManager.setupWifiApWithMode(WIFI_2GHZ_BAND,
                        DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY);
                } else {
                    LogUtil.info(TAG,"setupWifiApForce error!");
                }
            } else {
                // CACDF-111511, if the list of wifi channels is empty, reget support wifi channels again
                if (mAaWifiChannels5g == null || mAaWifiChannels5g.length <= 0) {
                    mAaWifiChannels5g = mConnectionManagementServiceManager.getSupportedWiFiChannels(
                        WifiModes.WIFI_ANDROID_AUTO_5GHZ, true);
                    if (mAaWifiChannels5g != null) {
                        LogUtil.debug(TAG, "Get supported AA wifi channels: "
                            + Arrays.toString(mAaWifiChannels5g));
                        toStartRfcommServer();
                    } else {
                        LogUtil.debug(TAG, "The HU doesn't support AA wifi channel");
                    }
                }
                mConnectionManagementServiceManager.setupWifiApWithMode(WIFI_5GHZ_BAND,
                    DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO);
            }
        }
    }

    private void refreshSupportedWiFiChannels() {
        mCpWifiChannels5g = mConnectionManagementServiceManager.getSupportedWiFiChannels(
            WifiModes.WIFI_CARPLAY_5GHZ, true);
        if (mCpWifiChannels5g != null) {
            LogUtil.debug(TAG, "Get supported CP 5G wifi channels: "
                + Arrays.toString(mCpWifiChannels5g));
            // CACDF-61268, need check autual channel number.
            if ((mCpWifiChannels5g.length > 0) && (mCarPlayManager != null)) {
                mCarPlayManager.setWifiChannel5g(true);
            }
            toStartCarPlayRfcommServer();
        } else {
            mIsCpWifiChannels5g = false;
            LogUtil.debug(TAG, "The HU doesn't support CP 5G wifi channel");
        }
        mCpWifiChannels2g = mConnectionManagementServiceManager.getSupportedWiFiChannels(
            WifiModes.WIFI_CARPLAY_2_4GHZ, true);
        if (mCpWifiChannels2g != null) {
            LogUtil.debug(TAG, "Get supported CP 2G wifi channels: "
                + Arrays.toString(mCpWifiChannels2g));
            toStartCarPlayRfcommServer();
        } else {
            LogUtil.debug(TAG, "The HU doesn't support CP 2G wifi channel");
        }
    }

    /**
     * The callback of phoneManager and it callback LinkService.
     */
    private PhoneManagerListener mPhoneManagerListener = new PhoneManagerListener() {
        @Override
        public void onAppForeground() {
            cancelPopup(PopupWindowType.CL_PHONE_BACKGROUND);
            ResourceManager.getInstance().showProjectionScreen(true, mScreenWidth, mScreenHeight);
        }

        @Override
        public void onAppBackground() {
            showPopup(PopupWindowType.CL_PHONE_BACKGROUND);
        }

        @Override
        public void onStatusChanged(DeviceMirrorDevice linkDevice,
                                    DeviceMirrorConst.DeviceMirrorStatus linkStatus,
                                    DeviceMirrorConst.LinkErrorCode errorCode) {
            LogUtil.info(TAG, "onStatusChanged linkStatus:" + linkStatus
                    + " errorCode:" + errorCode
                    + " linkDevice:" + linkDevice);
            if (linkDevice != null) {
                linkDevice.setErrorCode(errorCode.ordinal());
            }
            onCallbackStatusChanged(linkDevice, linkStatus, errorCode);
            ResourceManager.getInstance().setLinkDevice(linkDevice);
        }

        @Override
        public void notifySupportAapWireless(DeviceMirrorDevice linkDevice, boolean isSupport,
                                             String seriNum) {
            //Whether support wireless Aap.
            if (isSupport) {
                if (linkDevice != null && linkDevice.getBluetoothDevice() != null) {
                    int deviceId = getDeviceIdByMac(linkDevice.getBluetoothDevice().getAddress());
                    linkDevice.setDeviceId(deviceId);
                    LinkController.this.mergeDevice(deviceId, linkDevice
                            .getBluetoothDevice().getName(), linkDevice.getBluetoothDevice()
                            .getAddress(), seriNum);
                    // Update device id after merging device
                    deviceId = getDeviceIdByMac(linkDevice.getBluetoothDevice().getAddress());
                    LogUtil.debug(TAG, "Get device id after merging: " + deviceId);
                    linkDevice.setDeviceId(deviceId);
                    setCapability(deviceId,
                                DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO);
                }
                DeviceMirrorDevice currDevice = getCurrentDevice();
                if (currDevice != null && currDevice.equals(linkDevice)) {
                    LogUtil.info(TAG, "notifySupportAapWireless mNeedToConnectDeviceId: "
                            + mNeedToConnectDeviceId);
                    return;
                }
                if (linkDevice != null) {
                    DeviceMirrorConst.DeviceMirrorStatus curStatus = DeviceMirrorConst
                            .DeviceMirrorStatus.values()[linkDevice.getStatus()];
                    LogUtil.info(TAG, "notifySupportAapWireless linkDevice curStatus : "
                            + curStatus);
                    switch (curStatus) {
                        case LINK_STATUS_INIT:
                        case LINK_STATUS_AVAILABLE:
                        case LINK_STATUS_CONNECT_FAILED:
                        case LINK_STATUS_CONNECT_ERROR:
                            onCallbackStatusChanged(linkDevice,
                                    DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_AVAILABLE,
                                    null);
                            break;
                        default:
                            break;
                    }
                }
                if (mAapWirelessController != null && linkDevice != null) {
                    ((AapWirelessController) mAapWirelessController)
                            .addSupportAppWireLessDevice(linkDevice);
                    linkDevice.setSupportMode(DeviceMirrorConst
                            .DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber());
                }
            } else {
                if (linkDevice != null && linkDevice.getBluetoothDevice() != null) {
                    int deviceId = getDeviceIdByMac(linkDevice.getBluetoothDevice().getAddress());
                    LogUtil.info(TAG, "notifySupportAapWireless not suppurt deviceId : "
                            + deviceId);
                    unsetCapability(deviceId,
                            DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO);
                }
            }
        }

        @Override
        public void nofityCreateWifiAp(DeviceMirrorDevice linkDevice, boolean isMdRequest) {
            LogUtil.debug(TAG, "nofityCreateWifiAp isMdRequest:" + isMdRequest
                + " mIsNotifyWifiInfo:" + mIsNotifyWifiInfo);
            if (isMdRequest && linkDevice != null) {
                PhoneManager phoneManager = getCurrPhoneManager();
                LogUtil.info(TAG, "nofityCreateWifiAp phoneManager is null:" + (phoneManager == null));
                if (phoneManager != null) {
                    LogUtil.info(TAG, "nofityCreateWifiAp updateWirelessDevice :" + linkDevice);
                    phoneManager.updateWirelessDevice(linkDevice);
                }
                // add for CACAQ-15745,DMM need call setupWifiApForce when MD request wifi request.
                setupWifiApForce(linkDevice);
            }
            LogUtil.info(TAG, "nofityCreateWifiAp CMS manager is null:"
                + (mConnectionManagementServiceManager == null));
            if (mConnectionManagementServiceManager == null) {
                PhoneManager phoneManager = getCurrPhoneManager();
                if (phoneManager != null) {
                    LogUtil.info(TAG, "nofityCreateWifiAp CMS managerfailed");
                    phoneManager.notifiWifiChannelSetupFinish(null, false);
                    return;
                }
            }
            if (mWifiConnectInfo != null && mIsNotifyWifiInfo) {
                PhoneManager phoneManager = getCurrPhoneManager();
                if (phoneManager != null) {
                    phoneManager.notifiWifiChannelSetupFinish(mWifiConnectInfo, true);
                }
            } else {
                LogUtil.info(TAG, "nofityCreateWifiAp wifi info is not notify");
                mIsReqCreateWiFiAp = true;
            }
        }

        @Override
        public void setBluetoothOobInfo(String name, String linkKey, String mac, int linkKeyType) {
            if (mConnectionManagementServiceManager != null) {
                mConnectionManagementServiceManager.setBluetoothOobInfo(name, linkKey, mac,
                        linkKeyType);
            }
        }

        @Override
        public BluetoothOobInfo getBluetoothOobInfo() {
            BluetoothOobInfo oob = null;
            if (mConnectionManagementServiceManager != null) {
                oob = mConnectionManagementServiceManager.getBluetoothOobInfo();
            }
            return oob;
        }

        @Override
        public void mergeDevice(String devName, String devMac) {
            LinkController.this.mergeDevice(devName, devMac, DeviceMirrorConst.DeviceMirrorMode
                .DEVICE_MIRROR_MODE_CARPLAY.toNumber());
        }

        @Override
        public void disconnectBtDevicesByQuery(int currentMode, String mac, int type) {
            BluetoothController.getInstance().disconnectBtDevicesByQuery(currentMode, mac, type);
        }

        @Override
        public void disconnectBtDevicesByQueryId(int currentMode, int id, int type) {
            BluetoothController.getInstance().disconnectBtDevicesByQueryId(currentMode, id, type);
        }

        @Override
        public void updateSerialNumberByBtRequest(String serialNumber,
                DeviceMirrorDevice linkDevice) {
            LogUtil.info(TAG, "updateSerialNumberByBtRequest serialNumber : " + serialNumber
                    + " linkDevice : " + linkDevice);
            if (linkDevice != null && linkDevice.getBluetoothDevice() != null) {
                // TODO wait for GL interface to support.
                LinkController.this.mergeDevice(linkDevice.getDeviceId(), linkDevice
                        .getBluetoothDevice().getName(), linkDevice.getBluetoothDevice()
                        .getAddress(), serialNumber);
            }
        }

        @Override
        public void saveDeviceSerialNumber(String serialNumber,
                DeviceMirrorDevice linkDevice) {
            LogUtil.info(TAG, "saveDeviceSerialNumber serialNumber : " + serialNumber
                    + " linkDevice : " + linkDevice);
            if (linkDevice != null) {
                LinkController.this.saveDeviceSerialNumber(serialNumber, linkDevice);
            }
        }

        @Override
        public void notifyWirelessCarPlayCapabilityForceUpdated(DeviceMirrorDevice dev,
            int wirelessCap) {
            LogUtil.info(TAG, "notifyWirelessCarPlayCapabilityForceUpdated wirelessCap : "
                + wirelessCap);

            if (dev != null) {
                if (wirelessCap == 1 && isCpWifiChannelAvailable()) {
                    setCapability(dev.getDeviceId(), DeviceInformation.DeviceCapability
                        .CAP_WIFI_CARPLAY);
                } else {
                    unsetCapability(dev.getDeviceId(), DeviceInformation.DeviceCapability
                        .CAP_WIFI_CARPLAY);
                }
            }
        }

        @Override
        public void notifyStartOobPairing(int deviceId) {
            LogUtil.info(TAG, "notifyStartOobPairing deviceId : " + deviceId);
            int lastUserModeState = CarPlayLastUserMode.getInstance()
                    .getLastUserModeState(CpConst.CarPlayResource.CARPLAY_RESOURCE_SCREEN);
            Message message = new Message();
            message.what = Const.MESSAGE_SEND_DM_OOB_START;
            message.arg1 = deviceId;
            LogUtil.info(TAG, "notifyStartOobPairing lastUserModeState : " + lastUserModeState);
            if (CarPlayLastUserMode.LAST_USER_MODE_STATE_ENABLED == lastUserModeState) {
                if ((VideoResourceManager.PROJECTION_ACTIVITY_NAME).equals(
                        ResourceManager.getInstance().getCurTopScreen())) {
                    LogUtil.info(TAG, "notifyStartOobPairing current top activity is cp");
                    sendMessageDelayed(message, Const.TIME_DELAY_ONE_SECOND_NOTIFY_OOB_START);
                } else {
                    LogUtil.info(TAG, "notifyStartOobPairing current top activity is not cp");
                    sendMessageDelayed(message, Const.TIME_DELAY_FIVE_SECOND_NOTIFY_OOB_START);
                }
            } else {
                LogUtil.info(TAG, "notifyStartOobPairing last user mode is not carplay");
                sendMessageDelayed(message, Const.TIME_DELAY_ONE_SECOND_NOTIFY_OOB_START);
            }
        }

        @Override
        public void notifyWirelessCarPlayCapabilityUpdated(int wirelessCap) {
            LogUtil.info(TAG, "notifyWirelessCarPlayCapabilityUpdated wirelessCap : " + wirelessCap
                    + " mNeedUpdateCapabilityDev : " + mNeedUpdateCapabilityDev);
            if (wirelessCap == 1 && mNeedUpdateCapabilityDev >= 0 && isCpWifiChannelAvailable()) {
                setCapability(mNeedUpdateCapabilityDev, DeviceInformation.DeviceCapability
                        .CAP_WIFI_CARPLAY);
                mNeedUpdateCapabilityDev = -1;
                notifyrequestCapabilitiesUpdateResult(Constants.SUCCESS_STATUS);
            } else if (mNeedUpdateCapabilityDev >= 0) {
                unsetCapability(mNeedUpdateCapabilityDev, DeviceInformation.DeviceCapability
                        .CAP_WIFI_CARPLAY);
                mNeedUpdateCapabilityDev = -1;
                notifyrequestCapabilitiesUpdateResult(Constants.SUCCESS_STATUS);
            }
        }

        /**
         * Check the connecting cp device is first connect or not.
         *
         * @param deviceId
         *            device id
         */
        @Override
        public boolean checkIsFirstConnCp(int deviceId) {
            LogUtil.info(TAG, "checkIsFirstConnCp deviceId : " + deviceId);

            return LinkController.this.checkIsFirstConnCp(deviceId);
        }

        /**
         * Save connected flag of the connected cp device.
         *
         * @param deviceId
         *            device id
         */
        @Override
        public void saveConnCpValue(int deviceId) {
            LogUtil.info(TAG, "saveConnCpValue deviceId : " + deviceId);

            LinkController.this.saveConnCpValue(deviceId);
        }

        /**
         * Save first wirless cp connecting.
         *
         * @param deviceId
         *            device id
         */
        @Override
        public void saveFirstConnectVauleForWirelessCp(int deviceId) {
            LinkController.this.saveFirstConnectVauleForWirelessCp(deviceId);
        }

        @Override
        public void forceResetAp(DeviceMirrorDevice dev) {
            LinkController.this.forceResetAp(dev);
        }

        @Override
        public void delayForceResetAp(DeviceMirrorDevice dev) {
            LinkController.this.delayForceResetAp(dev);
        }

        @Override
        public void notifyMissedCall(String displayName) {
            LinkController.this.notifyMissedCall(displayName);
        }

        @Override
        public void saveCpClientMacAddrRecv(byte[] clientMac, int deviceId) {
            LinkController.this.saveCpClientMacAddrRecv(clientMac, deviceId);
        }

        @Override
        public void cancelShowMissedCall() {
            LinkController.this.cancelShowMissedCall();
        }

        @Override
        public void clearLocalIpcMediaInfor() {
            LinkController.this.clearLocalIpcMediaInfor();
        }

        @Override
        public void onBatteryStatusNotification(int batteryLevel,
                                                int timeRemainingS, boolean batteryCritical) {
            LogUtil.info(TAG,"onBatteryStatusNotification batteryLevel:" + batteryLevel
                    + " timeRemainingS:" + timeRemainingS + " batteryCritical:" + batteryCritical);
            boolean isProjectionScreen = ResourceManager.getInstance().getShowingFlag();
            LogUtil.info(TAG,"isProjectionScreen :" + isProjectionScreen);
            if (batteryCritical && !isProjectionScreen) {
                DeviceMirrorDevice currDevice = getCurrentDevice();
                removePopupWindow(mPopupId);
                if (currDevice != null) {
                    currDevice.setBatteryVol(batteryLevel);
                }
                mPopupId = showOneButtonPopup(VideoResourceManager.POPUP_LOW_BATTERY,
                    mContext.getString(hmi.common.resources.R.string.smartprojection_textview_popup_aa_low_battery));
            }
        }

        @Override
        public void onPoorWirelessNetworkConnectivity() {
            LogUtil.info(TAG, "onPoorWirelessNetworkConnectivity");
            quitAapDisplayActivity();
            showOneButtonPopup(VideoResourceManager.POPUP_POOR_WIRELESS_NETWORK,
                mContext.getString(
                    hmi.common.resources.R.string.smartprojection_textview_popup_aa_poor_wireless_network));
        }

        @Override
        public int[] getSupportedWiFiChannels(int mode) {
            switch (mode) {
                case WIFI_AP_MODE_CP_5G:
                    return mCpWifiChannels5g;
                case WIFI_AP_MODE_CP_2G:
                    return mCpWifiChannels2g;
                case WIFI_AP_MODE_AA_5G:
                    return mAaWifiChannels5g;
                default:
                    break;
            }
            return null;
        }

        @Override
        public boolean isHuBusy() {
            boolean isHuBusy = false;
            List<DeviceMirrorDevice>  currDeviceList = null;
            if (mDeviceManager != null) {
                currDeviceList = mDeviceManager.getCurrDeviceList();
            }
            if (currDeviceList != null && !currDeviceList.isEmpty()) {
                for (DeviceMirrorDevice device:currDeviceList) {
                    if (device != null) {
                        int state = device.getStatus();
                        if (state == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATING.ordinal()
                                || state == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATED.ordinal()
                                || state == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_AAP_FRX.ordinal()
                                || state == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATING.ordinal()) {
                            isHuBusy = true;
                            break;
                        }
                    }
                }
            }
            LogUtil.info(TAG, "isHuBusy:" + isHuBusy);
            return isHuBusy;
        }

        @Override
        public void onNotSupportAa(DeviceMirrorDevice linkDevice) {
            LogUtil.info(TAG, "onNotSupportAa linkDevice: " + linkDevice);
            if (linkDevice != null) {
                int deviceId = linkDevice.getDeviceId();
                LogUtil.info(TAG, "onNotSupportAa not support deviceId : "
                        + deviceId);
                String strUnsetCapability = DeviceInformation.DeviceCapability
                    .CAP_ANDROIDAUTO + " " + DeviceInformation.DeviceCapability
                    .CAP_WIFI_ANDROIDAUTO;
                unsetCapability(deviceId, strUnsetCapability);
            }
        }

        @Override
        public void notifyPhoneStatus(int infoCode,String utfText1, String utfText2 ,
                                      String utfText3) {
            // false meaning mVehicleSetupPhoneRepetition will be checked.
            LinkController.this.notifyPhoneStatus(infoCode,utfText1,utfText2,utfText3,false);
        }

        @Override
        public void notifyPhoneStatus(int callId, DeviceMirrorConst.PhoneStatus status) {
            LogUtil.info(TAG,"notifyPhoneStatus PhoneStatus: " + status);
            LinkController.this.notifyPhoneStatus(callId, status);
        }

        @Override
        public void notifyPhoneInformation(PhoneData data1, PhoneData data2, PhoneData data3) {
            LinkController.this.notifyPhoneInformation(data1, data2, data3);
        }

        @Override
        public void notifyPhoneStatusInformation(PhoneStatus phoneStatus, int infoCode,
                                                 String utfText) {
            LinkController.this.notifyPhoneStatusInformation(phoneStatus,infoCode,utfText);
        }

        @Override
        public void notifyNavigationTurnByTurn(int infoCode, String textInformation,
                                           TurnByTurnInformation turnByTurnInformation) {
            LinkController.this.notifyNavigationTurnByTurn(infoCode,textInformation,turnByTurnInformation);
        }

        @Override
        public void notifyAaNavigationTurnByTurn(int infoCode, String textInformation,
                                                 int[] turnByTurnInformationArray) {
            switch (VehicleDataProvider.getInstance(mContext).getVehicleMode()) {
                case VehicleConst.ARGOX_363:
                case VehicleConst.BUV_376:
                case VehicleConst.DUV_598:
                    int index = 0;
                    if (turnByTurnInformationArray != null) {
                        int pictogramId = turnByTurnInformationArray[index++];
                        int distance = turnByTurnInformationArray[index++];
                        int unit = turnByTurnInformationArray[index++];
                        int resolution = turnByTurnInformationArray[index++];
                        int lastAnnouncement = turnByTurnInformationArray[index++];
                        LogUtil.info(TAG, " pictogramId: " + pictogramId + " distance: " + distance + " unit: " + unit
                                + " resolution: " + resolution + " lastAnnouncement: " + lastAnnouncement);
                        TurnByTurnInformation turnByTurnInformation = new TurnByTurnInformation(pictogramId,
                                distance, unit, resolution, lastAnnouncement);
                        LinkController.this.notifyNavigationTurnByTurn(infoCode, textInformation,
                                turnByTurnInformation);
                    } else {
                        LinkController.this.notifyNavigationTurnByTurn(infoCode, null, null);
                    }
                    break;
                default:
                    break;
            }
        }

        @Override
        public void notifyMdRequestWifiStart(DeviceMirrorDevice mirrorDevice, boolean isTimeout) {
            LogUtil.info(TAG, "notifyMdRequestWifiStart isTimeout:" + isTimeout);
            mIsMdWifiStartTimeout = isTimeout;
            if (!isTimeout) {
                // add for CACAQ-15745,DMM notify CMS MD request wifi request,then CMS will call connect.
                if (mIDeviceManagerService != null && mirrorDevice != null) {
                    LogUtil.debug(TAG, "notifyMdRequestWifiStart call startWifiAaFromMd deviceId:"
                            + mirrorDevice.getDeviceId());
                    try {
                        mIDeviceManagerService.startWifiAaFromMd(mirrorDevice.getDeviceId());
                    } catch (RemoteException ex) {
                        LogUtil.info(TAG, "notifyMdRequestWifiStart RemoteException:");
                        ex.printStackTrace();
                    }
                } else {
                    LogUtil.info(TAG, "notifyMdRequestWifiStart mIDeviceManagerService is null");
                }

            } else {
                mIsMdReqConnectWirelessAa = false;
                mIsListenForWirelessReceive = false;
            }
        }

        @Override
        public void forceExitProcess() {
            LinkController.this.forceExitProcess();
        }

        @Override
        public int getUiModeFromSetting() {
            return LinkController.this.getUiModeFromSetting();
        }

        @Override
        public int getCarplayFavortieStatus() {
            return LinkController.this.getCarplayFavortieStatus();
        }

        @Override
        public void notifyPhoneBrowsingStatusInformation(PhoneStatus status,
            int infoCode, List<CallListItem> callList) {
            LinkController.this.notifyPhoneBrowsingStatusInformation(status, infoCode, callList);
        }

        @Override
        public void notifyCarLifeProgressChange(int progress) {
            LogUtil.info(TAG,"notifyCarLifeProgressChange:" + progress);
            Message message = new Message();
            message.arg1 = progress;
            message.what = Const.MESSAGE_CL_SET_PROGRESS_BAR;
            if (mHander != null) {
                mHander.sendMessage(message);
            }
        }

        @Override
        public void notifyPhoneName(int callId, String name) {
            LinkController.this.notifyPhoneName(callId, name);
        }

        @Override
        public void notifyPhoneNumber(int callId, String number) {
            LinkController.this.notifyPhoneNumber(callId, number);
        }

        @Override
        public void notifyPhoneCallTime(int callId, long time) {
            LinkController.this.notifyPhoneCallTime(callId, time);
        }

        @Override
        public void notifyPhoneMuteStatus(int status) {
            LinkController.this.notifyPhoneMuteStatus(status);
        }

        @Override
        public String getBluetoothMacByDeviceId(int deviceId) {
            return LinkController.this.getBluetoothMacByDeviceId(deviceId);
        }

        @Override
        public void notifyPopupCpSessionStarting() {
            LinkController.this.notifyPopupCpSessionStarting();
        }

        @Override
        public String getStartRequestReason(int deviceId) {
            return LinkController.this.getStartRequestReason(deviceId);
        }

        @Override
        public boolean getSensorIsAvailable(int sensorFeatureId) {
            return LinkController.this.getSensorIsAvailable(sensorFeatureId);
        }
    };

    /**
     * The method of back to device list.
     */
    public void backToDeviceList() {
        LogUtil.info(TAG, "backToDeviceList is invoke");
        Bundle deviceBundle = new Bundle();
        //set screen id of device list = 1 with Key as "KEY_SCREEN_ID"
        deviceBundle.putInt("KEY_SCREEN_ID", 1);
        // Key identifier = "EXTRA_SECONDARY_POPUP";
        launchActivity(mContext.getApplicationContext(), "EXTRA_SECONDARY_POPUP", deviceBundle);
    }

    /**
     * @brief Method to launch Phone MainActivity.
     * @param extra : Flag to identify source of intent
     * @param bundle : bundle instance
     */
    public void launchActivity(Context context, String extra, Bundle bundle) {
        //create intent to send broadcast
        Intent intent = new Intent();
        intent.setAction("com.mitsubishielectric.ahu.app.phone");
        intent.putExtra(extra, bundle);
        createExplicitFromImplicitIntent(context, intent, bundle);

        //launch activity
        Intent activityIntent =  context.getPackageManager()
                .getLaunchIntentForPackage("com.mitsubishielectric.ahu.app.phone");
        context.startActivity(activityIntent);
    }

    /**
     * @brief Method to create explicit intent for the given implicit intent.
     * @param context : Context instance
     * @param implicitIntent : implicit intent to be converted
     * @param bundle : Instance of bundle
     */
    public void createExplicitFromImplicitIntent(Context context, Intent implicitIntent, Bundle bundle) {
        Intent explicitIntent;
        PackageManager pm = context.getPackageManager();
        List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(implicitIntent, 0);
        if (resolveInfoList == null || resolveInfoList.size() != 1) {
            //do nothing
        } else {
            for (ResolveInfo resolveInfo : resolveInfoList) {
                explicitIntent = new Intent();
                ComponentName componentName = new
                        ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                        resolveInfo.activityInfo.name);
                explicitIntent.setComponent(componentName);
                explicitIntent.putExtra("EXTRA_SECONDARY_POPUP", bundle);
                context.sendBroadcast(explicitIntent);
            }
        }
    }

    private final BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            LogUtil.debug(TAG, "onReceive --- intent: " + intent);
            if (FINISH_SHOW_ACTIVITY_ACTION.equals(intent.getAction())) {
                LogUtil.debug(TAG, "onReceive --- RECEIVER_FINISH_ACTION");
                mIsRecFinishActivity = true;
            }
        }
    };

    /**
     * The receiver for bt on/off.
     */
    private final BroadcastReceiver connectionReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context arg0, Intent intent) {
            if (intent.getAction().equals(BluetoothAdapter.ACTION_STATE_CHANGED)) {
                int state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR);
                LogUtil.info(TAG, "bt ACTION_STATE_CHANGED onReceive state =" + state
                    + " mIsListenForWirelessReceive:" + mIsListenForWirelessReceive
                    + " mIsNotifyWifiInfo:" + mIsNotifyWifiInfo);
                if (state == BluetoothAdapter.STATE_TURNING_ON || state == BluetoothAdapter.STATE_ON) {
                    LogUtil.info(TAG, "bt ACTION_STATE_CHANGED mIsBtTurnOn turn on");
                    mIsBtTurnOn = true;
                } else if (state == BluetoothAdapter.STATE_TURNING_OFF || state == BluetoothAdapter.STATE_OFF) {
                    mIsBtTurnOn = false;
                }

                if (mIsListenForWirelessReceive && mIsNotifyWifiInfo && mIsBtTurnOn) {
                    connectAfterListenForWirelessDevice();
                }

                if (state == BluetoothAdapter.STATE_ON && mCapabilitiesDeviceId != -1) {
                    LogUtil.info(TAG, "BT is enabled, request mCapabilitiesDeviceId: " + mCapabilitiesDeviceId);
                    LinkController.this.requestCapabilitiesUpdate(mCapabilitiesDeviceId);
                }
            }
        }
    };

    /**
     * The request of PhoneManager object.
     */
    private DecryptKeyListener mDecryptKeyListener = new DecryptKeyListener() {
        @Override
        public void decryptKeySuccess() {
            LogUtil.info(TAG, "decryptKeySuccess mNeedCheckAaDevice:" + mNeedCheckAaDevice);
            toStartRfcommServer();
            if (mNeedCheckAaDevice) {
                requestAaDeviceInformation();
            }
        }
    };

    /**
     * switch Aoa Mode.
     */
    private void switchAoaMode(DeviceMirrorDevice linkDevice, int linkMode) {
        LogUtil.info(TAG, "switchAoaMode start linkMode:" + linkMode);
        UsbModeRequest request = null;
        mIsRoleSwitch = true;
        updateDeviceStatus(linkDevice, null, StatusConst.AoaStatus.AOA_STATUS_SWITCHING);
        if (linkMode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
            request = new UsbModeRequest(
                linkDevice.getPortNo(), UsbModeRequest.AOAP_SWITCH, UsbModeRequest.FLAG_WAIT_RECONNECTING);
        } else {
            request = new UsbModeRequest(
                linkDevice.getPortNo(), UsbModeRequest.AOAP_CARLIFE, UsbModeRequest.FLAG_WAIT_RECONNECTING);
        }
        if (mConnectionManagementServiceManager != null) {
            mConnectionManagementServiceManager.requestUsbMode(request, mUsbModeCallback);
        }
        LogUtil.info(TAG, "switchAoaMode end linkMode:" + linkMode);
    }

    /**
     * switch role switch Mode.
     */
    private void switchRoleSwitchMode(DeviceMirrorDevice linkDevice, int linkMode) {
        LogUtil.info(TAG, "switchRoleSwitchMode start linkMode:" + linkMode);
        UsbModeRequest request = null;
        if (mIpodWireController != null) {
            mIpodWireController.disConnect(linkDevice, StatusConst.ConnectErrorCode.INVALID_CODE);
        }
        mIsRoleSwitch = true;
        mIsAppleAttached = true;
        if (linkMode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
            request = new UsbModeRequest(
                linkDevice.getPortNo(), UsbModeRequest.PERIPHERAL_CARPLAY, UsbModeRequest.FLAG_WAIT_RECONNECTING);
            if (mCarPlayManager != null) {
                mCarPlayManager.notifySwitchModeFlagChange();
            }
        } else {
            request = new UsbModeRequest(
                linkDevice.getPortNo(), UsbModeRequest.PERIPHERAL_CARLIFE, UsbModeRequest.FLAG_WAIT_RECONNECTING);
        }
        if (mConnectionManagementServiceManager != null) {
            mConnectionManagementServiceManager.requestUsbMode(request, mUsbModeCallback);
        }
        saveUsbPortNum(linkDevice.getPortNo());
        LogUtil.info(TAG, "switchRoleSwitchMode end linkMode:" + linkMode);
    }

    /**
     * request host general Usb.
     */
    public void requestHostGeneralUsb(DeviceMirrorDevice linkDevice) {
        LogUtil.info(TAG, "requestHostGeneralUsb start");
        // CACDF-123749 tmp use 0 param
        UsbModeRequest request = new UsbModeRequest(
            linkDevice.getPortNo(), UsbModeRequest.HOST_GENERAL, 0);
        if (mConnectionManagementServiceManager != null) {
            mConnectionManagementServiceManager.requestUsbMode(request, mUsbModeCallback);
        }
        LogUtil.info(TAG, "requestHostGeneralUsb end");
    }

    /**
     * request Reset Usb.
     */
    public void requestResetUsb(DeviceMirrorDevice linkDevice) {
        LogUtil.info(TAG, "requestResetUsb start");
        UsbModeRequest request = new UsbModeRequest(
            linkDevice.getPortNo(), UsbModeRequest.VBUS_RESET, UsbModeRequest.FLAG_WAIT_RECONNECTING);
        mResetUsbDevice = linkDevice;
        mIsWaitResetUsbFlg = true;
        if (mConnectionManagementServiceManager != null) {
            mConnectionManagementServiceManager.requestUsbMode(request, mUsbModeCallback);
        }
        LogUtil.info(TAG, "requestResetUsb end");
    }

    /**
     * Request USB action to CMS,such as AoaSwitch,RoleSwitch etc.
     */
    private synchronized void requestActionToCms(DeviceMirrorDevice linkDevice, int linkMode, int switchMode) {
        LogUtil.info(TAG, "requestActionToCms linkMode:" + linkMode + " switchMode:" + switchMode);
        mSwitchMode = switchMode;
        switch (mSwitchMode) {
            case SWITCH_MODE_AOA:
                switchAoaMode(linkDevice, linkMode);
                break;
            case SWITCH_MODE_ROLESWITCH:
                switchRoleSwitchMode(linkDevice, linkMode);
                break;
            case SWITCH_MODE_HOST_GENERAL:
                requestHostGeneralUsb(linkDevice);
                break;
            case SWITCH_MODE_RESET_USB:
                requestResetUsb(linkDevice);
                break;
            default:
                LogUtil.info(TAG, "requestActionToCms invalid switchMode:" + switchMode);
                break;
        }
    }

    /**
     * IUsbModeCallback.
     */
    private IUsbModeCallback.Stub mUsbModeCallback = new IUsbModeCallback.Stub() {
        @Override
        public void onFinish(UsbModeResponse response) {
            if (null == response) {
                LogUtil.info(TAG, "response is null");
                return;
            }
            UsbDevice device = response.getUsbDevice();
            int devId = response.getDeviceId();
            int portNo = getPortNoViaDeviceId(devId);
            DeviceMirrorDevice linkDevice = new DeviceMirrorDevice();
            linkDevice.setDeviceId(devId);
            linkDevice.setUsbDevice(device);
            linkDevice.setPortNo(portNo);
            updateSwitchingDeviceInfo(linkDevice);

            LogUtil.info(TAG, "onFinish result: " + response.getStatus()
                + " mSwitchMode: " + mSwitchMode
                + " linkDevice: " + linkDevice);
            LogUtil.info(TAG, "onFinish usbDevice: " + device);
            if (SWITCH_MODE_AOA == mSwitchMode) {
                handleAoaResponse(linkDevice, response.getStatus());
            } else if (SWITCH_MODE_ROLESWITCH == mSwitchMode) {
                handleRoleSwitchResponse(linkDevice, response.getStatus(), response.getUsbPath());
            } else if (SWITCH_MODE_RESET_USB == mSwitchMode) {
                handleResetUsbResponse(linkDevice, response.getStatus());
            }
        }
    };

    /**
     * IStartOobPairingCallback.
     */
    private IStartOobPairingCallback mIStartOobPairingCallback = new IStartOobPairingCallback.Stub() {
        @Override
        public void callback(boolean continueOobPairing, int deviceId) {
            LogUtil.info(TAG, "whether oob pairing should continue :" + continueOobPairing);
            if (mCarPlayManager != null) {
                mCarPlayManager.sendContinueOobPairing(continueOobPairing, deviceId);
            }
        }
    };

    /**
     * handleAoaResponse.
     */
    private void handleAoaResponse(DeviceMirrorDevice linkDevice, int status) {
        LogUtil.info(TAG, "handleAoaResponse status:" + status);
        if (UsbModeResponse.SUCCEED == status) {
            notifyAoaSwitchResult(linkDevice, StatusConst.AoaStatus.AOA_STATUS_SUCCESS);
        } else if (UsbModeResponse.CMS_TIMEOUT == status) {
            notifyAoaSwitchResult(linkDevice, StatusConst.AoaStatus.AOA_STATUS_TIMEOUT);
            PhoneController currentController = getCurrentPhoneController(linkDevice);
            if (currentController != null) {
                if (currentController instanceof AapWireController) {
                    LogUtil.info(TAG, "swithch AOA timeout currentController:"
                        + (currentController == null));
                    onCallbackStatusChanged(linkDevice, DeviceMirrorConst.DeviceMirrorStatus
                            .LINK_STATUS_CONNECT_ERROR, DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
                } else if (currentController instanceof ClAndroidWireController) {
                    if (isDeviceConnectUsb(linkDevice)) {
                        disConnect(linkDevice, StatusConst.ConnectErrorCode.AOA_TIMEOUT_WITH_USB);
                    } else {
                        startClDeviceListActivity();
                        disConnect(linkDevice, StatusConst.ConnectErrorCode.AOA_TIMEOUT_WITHOUT_USB);
                    }
                }
            }
        } else {
            LogUtil.info(TAG, "Aoa failed call status changed!");
            notifyAoaSwitchResult(linkDevice, StatusConst.AoaStatus.AOA_STATUS_FAIL);
            onCallbackStatusChanged(linkDevice, DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_ERROR,
                    DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
        }
        mIsRoleSwitch = false;
    }

    /**
     * handleRoleSwitchResponse.
     */
    private void handleRoleSwitchResponse(DeviceMirrorDevice linkDevice, int status, String deviceNode) {
        LogUtil.info(TAG, "handleRoleSwitchResponse status:" + status + " ,deviceNode:" + deviceNode);
        if (UsbModeResponse.SUCCEED == status) {
            if (deviceNode != null) {
                mDeviceNode = deviceNode;
                mIapController.setDeviceNode(mDeviceNode);
            }
            onRoleSwitchEnd(linkDevice);
            if (linkDevice != null && linkDevice.isCarPlayMode()) {
                ModeController.getInstance(mContext).switchUsbxIsGot(linkDevice);
            }
        } else if (UsbModeResponse.CMS_TIMEOUT == status) {
            onRoleSwitchTimeOut(linkDevice);
        }
        mIsRoleSwitch = false;
    }

    /**
     * handleResetUsbResponse.
     */
    private void handleResetUsbResponse(DeviceMirrorDevice linkDevice, int status) {
        LogUtil.info(TAG, "handleResetUsbResponse status:" + status);
        resetUsbFinished(linkDevice);
        cleanResetUsbFlg();
        mResetUsbDevice = null;
        if (!mIsInitSystemStart && mEsystemState == ESystemState.FULL) {
            initSystemStart(false);
        }
    }

    /**
     * saveUsbPortNum.
     */
    private void saveUsbPortNum(int portNo) {
        LogUtil.info(TAG, "saveUsbPortNum portNo:" + portNo);
        SharedPreferences sharedPreferences = mContext.getSharedPreferences(
                Const.DEVICE_INFO, Context.MODE_PRIVATE);
        Editor editor = sharedPreferences.edit();
        editor.putInt(Const.PORT_NUM_KEY, portNo);
        editor.commit();
    }

    /**
     * clearUsbPortNum.
     */
    private void clearUsbPortNum() {
        LogUtil.info(TAG, "clearUsbPortNum!");
        SharedPreferences sharedPreferences = mContext.getSharedPreferences(
                Const.DEVICE_INFO, Context.MODE_PRIVATE);
        Editor editor = sharedPreferences.edit();
        editor.putInt(Const.PORT_NUM_KEY, -1);
        editor.commit();
    }

    /**
     * getUsbPortNum.
     */
    private int getUsbPortNum() {
        int portNum = -1;
        SharedPreferences sharedPreferences = mContext.getSharedPreferences(
                Const.DEVICE_INFO, Context.MODE_PRIVATE);
        portNum = sharedPreferences.getInt(Const.PORT_NUM_KEY, -1);
        LogUtil.info(TAG, "getUsbPortNum portNum:" + portNum);
        return portNum;
    }

    /**
     * The request of PhoneManager object.
     */
    private VehicleController mVehicleController = new VehicleController() {
        @Override
        public boolean reqAoaMode(DeviceMirrorDevice linkDevice, DeviceMirrorConst
                .DeviceMirrorMode linkMode) {
            LogUtil.info(TAG, "reqAoaMode linkMode:" + linkMode + " linkDevice: " + linkDevice);
            if (linkDevice == null) {
                LogUtil.info(TAG, "reqAoaMode linkDevice is null");
                return false;
            }
            requestActionToCms(linkDevice, linkMode.toNumber(), SWITCH_MODE_AOA);
            return true;
        }

        @Override
        public boolean reqSetupIap2(DeviceMirrorDevice linkDevice, DeviceMirrorConst
                .DeviceMirrorMode linkMode, boolean isAutoReConnect) {
            // When the connection is Carplay, PhoneManager calls back to the main service to
            // create iap.
            if (linkMode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY
                    && linkDevice != null) {
                // When the device is a USB connection, you need to switch the USB mode first.
                if (linkDevice.isWireLink(linkDevice.getLinkType())) {
                    LogUtil.info(TAG, "isWireLink reqSetupIap2 doUsbRoleSwitch");
                    requestActionToCms(linkDevice, linkMode.toNumber(), SWITCH_MODE_ROLESWITCH);
                } else if (linkDevice.isWireLessLink(linkDevice.getLinkType())) {
                    LogUtil.info(TAG, "isWireLessLink reqSetupIap2");
                    if (cancelCheck()) {
                        LogUtil.info(TAG, "reqSetupIap2 cancel ");
                        onCallbackStatusChanged(mCancelDevice, DeviceMirrorConst.DeviceMirrorStatus
                            .LINK_STATUS_DEACTIVATED , null);
                        removeMessage(Const.MESSAGE_CONNECT_WIRELESS_DEIVCE_TIMEOUT);
                        mCancelDevice = null;
                        return false;
                    }
                    return requestSetupIapAuthenticate(linkDevice, isAutoReConnect);
                }
            } else if (linkMode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE
                    && linkDevice != null) {
                LogUtil.info(TAG, "CarLife isWireLink reqSetupIap2 doUsbRoleSwitch");
                requestActionToCms(linkDevice, linkMode.toNumber(), SWITCH_MODE_ROLESWITCH);
            }
            return true;
        }

        @Override
        public boolean reqCloseIap2(DeviceMirrorDevice linkDevice, DeviceMirrorConst
                .DeviceMirrorMode linkMode) {
            if ((linkMode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY
                || linkMode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE)
                    && linkDevice != null) {
                LogUtil.info(TAG, "isWireLink or isWireLessLink  reqCloseIap2");
                requestCloseIapAuthenticate(linkDevice);
            }
            return true;
        }

        @Override
        public boolean reqResetUsb(DeviceMirrorDevice linkDevice, DeviceMirrorConst
            .DeviceMirrorMode linkMode) {
            requestActionToCms(linkDevice, linkDevice.getCurrentMode(), SWITCH_MODE_RESET_USB);
            return true;
        }

        @Override
        public boolean reqRoleUsbToHost(DeviceMirrorDevice linkDevice, DeviceMirrorConst
                .DeviceMirrorMode linkMode) {
            roleUsbToHost(linkDevice,linkMode);
            return true;
        }

        @Override
        public void reqRfcommDisconnect(DeviceMirrorDevice linkDevice) {
            LogUtil.info(TAG, "reqRfcommDisconnect is invoke linkDevice:"
                + linkDevice);
            if (linkDevice != null) {
                LogUtil.info(TAG, "reqRfcommDisconnect ilinkDevice.getBluetoothDevice():"
                    + linkDevice.getBluetoothDevice());
            }
            if (mRfCommController != null
                && linkDevice != null
                && linkDevice.getBluetoothDevice() != null) {
                LogUtil.debug(TAG, "rfcomm disconnect remove rfcomm from map");
                mRfCommController.removeRfcommMap(linkDevice.getBluetoothDevice());
            }
        }
    };

    /**
     * The callback method of BluetoothController.
     */
    private BluetoothListener mBluetoothListener = new BluetoothListener() {
        @Override
        public List<DeviceMirrorDevice> getDeviceList() {
            if (mDeviceManager != null) {
                return mDeviceManager.getDeviceList();
            }
            return null;
        }

        @Override
        public boolean onPairRequest(String address, String pinCode) {
            LogUtil.info(TAG, "onPairRequest address:" + address + " pinCode:"
                    + pinCode + "," + (mAndroidAutoManager == null));
            if (mAndroidAutoManager != null) {
                return mAndroidAutoManager.onPairRequest(address, pinCode);
            }
            return false;
        }

        @Override
        public void onPhoneStatusChange(String address,
                                        BluetoothConst.BtPhoneStatus status) {
            LogUtil.info(TAG, "onPhoneStatusChange address:" + address + " status:"
                    + status + "," + (mAndroidAutoManager == null));
            ResourceManager.getInstance().setBtPhoneStatus(status);
            mBtPhoneStatus = status;
            if (mAndroidAutoManager != null) {
                mAndroidAutoManager.onPhoneStatusChange(address, status);
            }
            if (mCarPlayManager != null) {
                mCarPlayManager.onPhoneStatusChange(address, status);
            }
            if (mCarLifeManager != null) {
                mCarLifeManager.onPhoneStatusChange(address, status);
            }
        }

        @Override
        public void onProfileChange(String address,
                                    String profile, BluetoothConst.ProfileStatus status) {
            LogUtil.info(TAG, "onProfileChange address:" + address + " status:"
                    + status + "," + (mAndroidAutoManager == null) + " mLastAaBtMac:" + mLastAaBtMac
                    + " profile:" + profile);
            if (address != null && profile != null
                    && profile.equals(BluetoothConst.BT_HFP_PROFILE_STR)) {
                if (address.equals(mLastAaBtMac)
                    && status == BluetoothConst.ProfileStatus.PROFILE_STATUS_DISCONNECTED) {
                    mLastHfpDisconnectTime = SystemClock.elapsedRealtime();
                    LogUtil.debug(TAG, "Change HFP disconnect time to " + mLastHfpDisconnectTime);
                }
                LogUtil.info(TAG, "onProfileChange mNeedConnectDevice:" + mNeedConnectDevice);
                //CACAQ-22681 when HFP connect failed,notify CMS connect status.
                DeviceMirrorDevice currDevice = getCurrentDevice();
                if (currDevice != null) {
                    int state = currDevice.getStatus();
                    if (currDevice.isWireLessLink()
                        && mNeedConnectDevice != null
                        && mNeedConnectDevice.getBluetoothDevice() != null
                        && address.equals(mNeedConnectDevice.getBluetoothDevice().getAddress())) {
                        if (mIsHfpReconnect && status == BluetoothConst.ProfileStatus.PROFILE_STATUS_DISCONNECTED
                            && state == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATING.ordinal()) {
                            LogUtil.info(TAG, "state：" + state + " mIsHfpReconnect:" + mIsHfpReconnect);
                            mIsHfpReconnect = false;
                            mIsNeedConnectWirelessDevice = false;
                            mNeedConnectDevice = null;
                            onCallbackStatusChanged(currDevice,DeviceMirrorConst
                                .DeviceMirrorStatus.LINK_STATUS_CONNECT_ERROR,null);
                        } else if (status == BluetoothConst.ProfileStatus.PROFILE_STATUS_CONNECTED) {
                            LogUtil.info(TAG," mIsHfpReconnect:" + mIsHfpReconnect);
                            mIsHfpReconnect = false;
                        }
                    }
                }
            }
            if (mAndroidAutoManager != null) {
                mAndroidAutoManager.onProfileChange(address, profile, status);
            }
            if (mCarPlayManager != null) {
                mCarPlayManager.onProfileChange(address, profile, status);
            }
        }


        @Override
        public void onMergeDevice(String devName, String devMac) {
            LogUtil.info(TAG, "onMergeDevice devName: " + devName
                + " devMac" + devMac);
            DeviceMirrorDevice currentDevice = getCurrentDevice();
            if (currentDevice != null) {
                if (currentDevice.getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
                        .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
                    mergeDevice(devName, devMac, DeviceMirrorConst.DeviceMirrorMode
                        .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber());
                } else if (currentDevice.getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
                        .DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
                    mergeDevice(devName, devMac, DeviceMirrorConst.DeviceMirrorMode
                        .DEVICE_MIRROR_MODE_CARLIFE.toNumber());
                }
            } else {
                LogUtil.info(TAG, "onMergeDevice currentDevice is null!");
            }
        }

        @Override
        public void onUpdateBtDevice(String devName, String devMac) {
            LogUtil.info(TAG, "onUpdateBtDevice devName: " + devName
                + " devMac" + devMac);
            updateBtDevice(devName, devMac);
        }

        @Override
        public int getDeviceIdByBluetoothMac(String mac) {
            LogUtil.info(TAG,"getDeviceIdByBluetoothMac mac : " + mac);
            return LinkController.this.getDeviceIdByBluetoothMac(mac);
        }

        @Override
        public List<DeviceMirrorDevice> getCurrConnectedDevice() {
            return LinkController.this.getCurrConnectedDevice();
        }

        @Override
        public void onMdAuthFailed() {
            LogUtil.info(TAG,"onMdAuthFailed");
            quitAapDisplayActivity();
            showOneButtonPopup(VideoResourceManager.POPUP_BT_MD_AUTH_FAILED,
                mContext.getString(hmi.common.resources.R.string.smartprojection_textview_popup_aa_md_auth_failed));
        }
    };

    /**
     * The callback of SubDisplay.
     */
    private SubDisplayCallback mSubDisplayCallback = new SubDisplayCallback() {
        @Override
        public ProjectionMediaMetadata getMediaMetadata() {
            return LinkController.this.getMediaMetadata();
        }

        @Override
        public void notifyMediaStatusChange(ProjectionMediaStatus mediaStatus) {
            if (mServiceHmiCallback != null && mediaStatus != null) {
                // LogUtil.debug(TAG, "notifyMediaStatusChange mediaStatus" + mediaStatus);
                mServiceHmiCallback.notifyMediaStatusChange(mediaStatus);
            }
        }

        @Override
        public void notifyMediaMetadataChange(ProjectionMediaMetadata mediaMetadata) {
            if (mServiceHmiCallback != null && mediaMetadata != null) {
                // LogUtil.debug(TAG, "notifyMediaStatusChange mediaMetadata" + mediaMetadata);
                mServiceHmiCallback.notifyMediaMetadataChange(mediaMetadata);
            }
        }

        @Override
        public void notifyMediaProgressChange(int progress) {
            // LogUtil.debug(TAG, "notifyMediaProgressChange progress:" + progress);
            if (mServiceHmiCallback != null) {
                mServiceHmiCallback.notifyMediaProgressChange(progress);
            }
        }
    };

    /**
     * The callback of PopupWindowCallback.
     */
    private PopupWindowCallback mPopupWindowCallback = new PopupWindowCallback() {
        @Override
        public void reconnect() {
            LogUtil.debug(TAG, "click carlife reconnect");
            if (mCarlifeReconnectDevice != null) {
                if (mConnectionManagementServiceManager != null) {
                    LogUtil.info(TAG, "Call CMS requestProjection deviceID:"
                        + mCarlifeReconnectDevice.getDeviceId());
                    IConnectionManagementServiceCallback callback = new IConnectionManagementServiceCallback.Stub() {
                        @Override
                        public void onFinish(int status) {
                            LogUtil.info(TAG, "IConnectionManagementServiceCallback::onFinish status:" + status);
                        }
                    };
                    mConnectionManagementServiceManager.requestProjection(mCarlifeReconnectDevice.getDeviceId(),
                        Constants.Events.EV_START_CARLIFE_FORCE, callback);
                }
            } else {
                LogUtil.debug(TAG, "click carlife reconnect,mCarlifeReconnectDevice is null!");
            }
        }

        @Override
        public void reqGoToForeground() {
            LogUtil.info(TAG,"PopupWindowCallback reqGoToForeground");
            PhoneManager phoneManager = getCurrPhoneManager();
            if (phoneManager != null) {
                phoneManager.launchApp();
            }
        }

        @Override
        public void showProjection() {

        }

        @Override
        public void pairBtPhone(PopupWindowData data) {

        }
    };

    /**
     * The listener of RFCOMM .
     */
    private RfCommConnectionListener mRfCommConnectionListener = new RfCommConnectionListener() {
        @Override
        public void onConnectedTo(BluetoothSocket bluetoothSocket) {
            //Notifi device monitor bluetooth socket connect.
            if (mDeviceMonitor != null && bluetoothSocket != null) {
                LogUtil.debug(TAG, "onConnectedTo --- mIsNeedConnectWirelessDevice: "
                    + mIsNeedConnectWirelessDevice);
                BluetoothDevice remoteDevice = bluetoothSocket.getRemoteDevice();
                if (cancelCheck()) {
                    LogUtil.info(TAG,"onConnectedTo need cancel");
                    if (mRfCommController != null
                        && remoteDevice != null) {
                        LogUtil.debug(TAG, "onConnectedTo cancel connect, remove rfcomm from map");
                        mRfCommController.removeRfcommMap(remoteDevice);
                    }
                    onCallbackStatusChanged(mCancelDevice, DeviceMirrorConst.DeviceMirrorStatus
                        .LINK_STATUS_DEACTIVATED , null);
                    removeMessage(Const.MESSAGE_CONNECT_WIRELESS_DEIVCE_TIMEOUT);
                    mIsNeedConnectWirelessDevice = false;
                    mNeedConnectDevice = null;
                    mCancelDevice = null;
                    return;
                }
                mIsHfpReconnect = false;
                mHasRfcommConnected = true;
                if (mServiceHmiCallback != null && remoteDevice != null) {
                    mServiceHmiCallback.notifyShowToast(null, remoteDevice.getName()
                        + "\n" + "RFCOMM Connection Complete");
                }
                String connectAddress = null;
                if (remoteDevice != null) {
                    connectAddress = remoteDevice.getAddress();
                }
                LogUtil.info(TAG, "mNeedConnectDevice:" + mNeedConnectDevice);
                LogUtil.info(TAG, "onConnectedTo connectAddress:" + connectAddress);
                if (mIsNeedConnectWirelessDevice
                    && mNeedConnectDevice != null
                    && mNeedConnectDevice.getBluetoothDevice() != null
                    && connectAddress != null
                    && connectAddress.equals(mNeedConnectDevice.getBluetoothDevice().getAddress())) {
                    LogUtil.debug(TAG, "onConnectedTo ---  connect in wireless type");
                    //remove reconnect hfp time out message
                    LogUtil.info(TAG,"Remove reconnect hfp timeout in delay connect.");
                    removeMessage(Const.MESSAGE_RECONNECT_HFP_TIMEOUT_RFCOMM_NOTCONNECT);
                    if (mAndroidAutoManager != null) {
                        DeviceMirrorConst.DeviceMirrorStatus status = DeviceMirrorConst
                                .DeviceMirrorStatus.LINK_STATUS_ACTIVATING ;
                        if (mNeedConnectDevice != null) {
                            //add 20190213 Show loading popup when autoconnect is true
                            // rfcomm connected.
                            //CACAQ-4835 Not show loading popup in autoconnect mode.
                            LogUtil.info(TAG,"onConnectedTo isAutoConnect:"
                                    + mNeedConnectDevice.isAutoConnect());
                            if (!mNeedConnectDevice.isAutoConnect()) {
                                showLoadingPopup(mNeedConnectDevice);
                            }
                            mNeedConnectDevice.setStatus(status.ordinal());
                            updateDeviceStatus(mNeedConnectDevice,status,null);
                            mAndroidAutoManager.connectWirelessDelay(bluetoothSocket,
                                    mNeedConnectDevice);
                            mNeedToConnectDeviceId = mNeedConnectDevice.getDeviceId();
                        }
                        mNeedConnectDevice = null;
                        LogUtil.debug(TAG, "connectWirelessDelay --- mNeedToConnectDeviceId:"
                                + mNeedToConnectDeviceId);
                    }
                    mIsNeedConnectWirelessDevice = false;
                } else {
                    mDeviceMonitor.onBluetoothDeviceAttached(bluetoothSocket,
                            bluetoothSocket.getRemoteDevice());
                }
            }
        }

        @Override
        public void onConnectedTo(UsbDevice device) {

        }

        @Override
        public void onDisconnectedFrom(BluetoothSocket bluetoothSocket) {
            //Notifi device monitor bluetooth socket disconnect.
            if (mDeviceMonitor != null && bluetoothSocket != null) {
                mDeviceMonitor.onBluetoothDeviceDetached(bluetoothSocket.getRemoteDevice());
            }
        }

        @Override
        public void onDisconnectedFrom(UsbDevice device) {

        }

        @Override
        public void launchProjection(BluetoothDevice device) {
        }

        @Override
        public void updateRfcommSocket(BluetoothDevice device, BluetoothSocket bluetoothSocket) {
            LogUtil.debug(TAG, "updateRfcommSocket --- mIsNeedConnectWirelessDevice: "
                + mIsNeedConnectWirelessDevice);
            if (mAndroidAutoManager != null) {
                mAndroidAutoManager.updateWirelessSocket(bluetoothSocket);
            }
        }
    };

    private WifiAccessPointListener mWifiApListener = new WifiAccessPointListener() {
        @Override
        public void onTetheringStarted(WifiConnectInfo wifiConnectInfo) {
            //Notifi AAP Manager wifi ap started.
            if (mAndroidAutoManager != null) {
                mAndroidAutoManager.notifiWifiChannelSetupFinish(wifiConnectInfo, true);
            }

        }

        @Override
        public void onTetheringFailed() {

        }
    };

    /**
     * The callback method of ResourceListener.
     */
    private ResourceListener mResourceListener = new ResourceListener() {
        @Override
        public int getCurrLinkMode() {
            int curLinkMode = LinkController.this.getCurrLinkMode();
            LogUtil.debug(TAG, "ResourceListener --- getCurrLinkMode: " + curLinkMode);
            return curLinkMode;
        }

        @Override
        public void onVideoFocusStatusChanged(int requestType) {
            LogUtil.debug(TAG, "onVideoFocusStatusChanged --- requestType: " + requestType);
            if (mServiceHmiCallback != null) {
                mServiceHmiCallback.onVideoFocusStatusChanged(requestType);
            }
        }

        @Override
        public void onPhoneCallStateChanged(int state) {
            switch (state) {
                case TelephonyManager.CALL_STATE_RINGING:
                case TelephonyManager.CALL_STATE_OFFHOOK:
                    LogUtil.info(TAG, "TelephonyManager onCallStateChanged"
                            + " CALL_STATE_OFFHOOK or RINGING " + state);
                    LogUtil.info(TAG, "TelephonyManager onCallStateChanged"
                            + " mIsShowMirrorHmiByCall:" + mIsShowMirrorHmiByCall
                            + " isShow:" + ResourceManager.getInstance().getShowingFlag());
                    boolean isNeedShowProjection = false;
                    if (state == TelephonyManager.CALL_STATE_RINGING) {
                        isNeedShowProjection = true;
                    } else {
                        isNeedShowProjection = false;
                    }
                    /**
                     * If Android Auto connect, its screen will be showed when
                     * phone call is not idle.
                     */
                    DeviceMirrorDevice currDevice = getActivitedDeviceExceptIpod();
                    if (currDevice != null && currDevice.getCurrentMode()
                            == DeviceMirrorConst.DeviceMirrorMode
                            .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
                        PhoneManager phoneManager = getCurrPhoneManager();
                        if ((!mIsShowMirrorHmiByCall || isNeedShowProjection)
                                && !ResourceManager.getInstance().getShowingFlag()
                                && !(checkDeviceDndStatus(currDevice.getDeviceId())
                                    && state == TelephonyManager.CALL_STATE_RINGING)) {
                            if (phoneManager != null) {
                                phoneManager.showMirrorHmi(DeviceMirrorConst
                                        .HmiLastMode.MIRROR_PHONE);
                            }
                            mIsShowMirrorHmiByCall = true;
                        }
                        if (VehicleDataProvider.getInstance(mContext).checkIsNotSubscribeTuneScrollKey()) {
                            HardKeyManager.getInstance(mContext).subscribeKeys(
                                    HardKeyManager.KEYS_LISTEN_TO_VR_OR_CALL_WITHOUT_TUNESCROLL,
                                    HardKeyManager.PRIORITYS_LISTEN_TO_VR_OR_CALL_WITHOUE_TUNESCROLL);
                        } else {
                            HardKeyManager.getInstance(mContext).subscribeKeys(
                                    HardKeyManager.KEYS_LISTEN_TO_VR_OR_CALL,
                                    HardKeyManager.PRIORITYS_LISTEN_TO_VR_OR_CALL);
                        }
                    } else {
                        LogUtil.info(TAG, "Current device is not Android Auto, so do nothing");
                    }
                    break;
                case TelephonyManager.CALL_STATE_IDLE:
                    LogUtil.info(TAG, "TelephonyManager onCallStateChanged"
                            + " CALL_STATE_IDLE");
                    mIsShowMirrorHmiByCall = false;
                    if (VehicleDataProvider.getInstance(mContext).checkIsNotSubscribeTuneScrollKey()) {
                        HardKeyManager.getInstance(mContext).unsubscribeKeys(
                                HardKeyManager.KEYS_LISTEN_TO_VR_OR_CALL_WITHOUT_TUNESCROLL);
                    } else {
                        HardKeyManager.getInstance(mContext).unsubscribeKeys(
                                HardKeyManager.KEYS_LISTEN_TO_VR_OR_CALL);
                    }
                    break;
                default:
                    break;
            }
        }

        @Override
        public void onPopupButtonClick(int popupType, int btnId, PopupData popupData) {
            LogUtil.debug(TAG, "onPopupButtonClick --- popupType: " + popupType);
            LogUtil.debug(TAG, "onPopupButtonClick --- btnId: " + btnId);
            if (popupType == VideoResourceManager.REQ_BT_PAIR_POPUP_TYPE) {
                BluetoothDevice btDevice = null;
                if (popupData != null) {
                    btDevice = popupData.getBtDevice();
                }
                if (btnId == VideoResourceManager.REQ_BT_PAIR_POPUP_BUTTON_Y) {
                    pairingComfirm(btDevice);
                } else if (btnId == VideoResourceManager.REQ_BT_PAIR_POPUP_BUTTON_N
                              || btnId == VideoResourceManager.REQ_BT_PAIR_POPUP_BUTTON_CLOSE) {
                    pairingRefuse(btDevice);
                }
            } else if (popupType == VideoResourceManager.POOR_WIRELESS_CONNECT_POPUP_TYPE
                            || popupType == VideoResourceManager.BT_MD_AUTH_FAILED_POPUP_TYPE) {
                ResourceManager.getInstance()
                    .showProjectionScreen(true, mScreenWidth, mScreenHeight);
            } else if (popupType == VideoResourceManager.SECANDARY_POPUP_TYPE) {
                if (btnId == VideoResourceManager.SECANDARY_POPUP_DEVICEMANAGER_BUTTON) {
                    backToDeviceList();
                } else if (btnId == VideoResourceManager.SECANDARY_POPUP_PHONE_BUTTON) {
                    if (mIDeviceManagerService != null) {
                        try {
                            DeviceMirrorDevice currentDevice = getCurrentDevice();
                            if (currentDevice != null) {
                                boolean hasHfpCap
                                        = checkCurrentDeviceHasHfpCapByDeviceId(
                                                currentDevice.getDeviceId());
                                LogUtil.debug(TAG, "onPopupButtonClick --- switchToHfp deviceId: "
                                        + currentDevice.getDeviceId() + " hasHfpCap:" + hasHfpCap);
                                if (!hasHfpCap) {
                                    ResourceManager.getInstance().playConfirmationTone();
                                    boolean isProjectionScreen = ResourceManager.getInstance().getShowingFlag();
                                    LogUtil.info(TAG, "onPopupButtonClick mCurrentCaretStatus:" + mCurrentCaretStatus
                                            + " isProjectionScreen:" + isProjectionScreen);
                                    if (isProjectionScreen) {
                                        if (mCurrentCaretStatus == CARET_DOWN) {
                                            setCpAaCaretState(CARET_UP, false);
                                        }
                                    }
                                    return;
                                }
                                mIDeviceManagerService.switchToHfp(currentDevice.getDeviceId());
                            } else {
                                LogUtil.debug(TAG, "onPopupButtonClick --- currentDevice is null");
                            }
                        } catch (RemoteException ex) {
                            LogUtil.info(TAG, "switchToHfp RemoteException:");
                            ex.printStackTrace();
                        }
                    } else {
                        LogUtil.info(TAG, "mIDeviceManagerService is null");
                    }
                } else if (btnId == VideoResourceManager.SECANDARY_POPUP_TIMEOUT
                        || btnId == VideoResourceManager.SECANDARY_TOUCH_OUTSIDE) {
                    boolean isProjectionScreen = ResourceManager.getInstance().getShowingFlag();
                    LogUtil.info(TAG, "onPopupButtonClick mCurrentCaretStatus:" + mCurrentCaretStatus
                        + " isProjectionScreen:" + isProjectionScreen);
                    if (isProjectionScreen) {
                        if (mCurrentCaretStatus == CARET_DOWN) {
                            setCpAaCaretState(CARET_UP, false);
                        }
                    } else {
                        setCpAaCaretState(CARET_NONE, false);
                    }
                }
            }
        }

        @Override
        public void resetTagReturnNative() {
            mCarPlayManager.resetStartTag();
        }
    };

    /**
     * The construction method.
     */
    private LinkController() {

    }

    /**
     * Single instance method.
     *
     * @return LinkController object.
     */
    public static LinkController getInstance() {
        return mLinkController;
    }

    /**
     * The init method .
     *
     * @param context Context object.
     */
    public void init(Context context) {
        // SmartProjection version number.
        LogUtil.info(TAG, "SmartProjection versoin number: DMM_v2.0");

        this.mContext = context;
        mIapController = IapController.getInstance();
        initThread();
        ProjectionAvailableManager.getInstance();
        ProjectionAvailableManager.getInstance().addListener(new ConfigUpdateListener() {
            public void onConfigChanged() {
                toStartRfcommServer();
                toStartCarPlayRfcommServer();
            }

            public void onUpdateConfigFinish() {
                addApplictionSupportIcon();
                mIsVehicleDataStart = true;
                if (mIsNeedRequestDeviceInfo) {
                    mIsNeedRequestDeviceInfo = false;
                    mChildHandler.sendEmptyMessage(ID_REQUEST_DEVICE_INFO);
                }
            }
        });

        ResourceManager.getInstance().init(context);
        ResourceManager.getInstance().setLastAudioNotify(mLastAudioNotify);
        HardKeyManager.getInstance(context);
        initDataBase(context);
        initDeviceMonitor(context);
        initDeviceManager(context);
        initPhoneManager(context);
        initBluetooth(context);
        initSubDisplayManager(context);
        registResourceListener(mResourceListener);
        requestIpcBinder();
        requestImsBinder();
        requestMediaBinder();
        requestIdmsBinder();
        requestPhoneServiceBinder();
        requestSystemSettingServiceBinder();
        requestFeatureSetServiceBinder();

        PopupWindowManager.getInstance().init(context);
        PopupWindowManager.getInstance().addPopupWindowCallback(mPopupWindowCallback);
        initInvalidVidAndPid();
        IntentFilter onFinishIntentFilter = new IntentFilter(FINISH_SHOW_ACTIVITY_ACTION);
        mContext.registerReceiver(mBroadcastReceiver, onFinishIntentFilter);

        registerConnectionReceiver(context);
        LogUtil.info(TAG, "linkcontroller init end");
        new Thread() {
            public void run() {
                LogUtil.info(TAG, "init thread start");
                initNotificationController(context);
                NotificationManager.getInstance(context).initControllers();
                initPhoneController(context);
                initRfCommm(context);
                mIapController.setIapListener(TAG, mIapListener);
            }
        }.start();
    }

    private void initThread() {
        mHandlerThread = new HandlerThread("LinkController");
        mHandlerThread.start();
        mChildHandler = new Handler(mHandlerThread.getLooper()) {
            @Override
            public void handleMessage(Message msg) {
                childHandleMessage(msg);
            }
        };
    }

    private void childHandleMessage(Message msg) {
        int id = msg.what;
        switch (id) {
            case ID_REQUEST_DEVICE_INFO:
                requestDeviceInformation();
                break;
            default:
                break;
        }
    }



    /**
     * init the invalid pid and vid map.
     *
     */
    private void initInvalidVidAndPid() {
        LogUtil.debug(TAG, "initInvalidVidAndPid is invoke");
        if (mInvalidVidPidMap != null) {
            Set<Integer> invalidPidSet1 = new HashSet<Integer>();
            invalidPidSet1.add(Const.INVALID_PID_272);
            mInvalidVidPidMap.put(Const.INVALID_VID_11241, invalidPidSet1);
            Set<Integer> invalidPidSet2 = new HashSet<Integer>();
            invalidPidSet2.add(Const.INVALID_PID_30496);
            invalidPidSet2.add(Const.INVALID_PID_6016);
            mInvalidVidPidMap.put(Const.INVALID_VID_2965, invalidPidSet2);
        }
    }

    /**
     * init string of device node via check vehicle mode.
     * if you want add some logic for vehicle, just add code in this function.
     */
    private void initDeviceModeInfo() {
        String strVehicleMode = VehicleDataProvider.getInstance(mContext).getVehicleMode();
        LogUtil.info(TAG, "initDeviceModeInfo strVehicleMode" + strVehicleMode);
        // retry if cannot get available Vehicle mode.
        if (strVehicleMode != null && strVehicleMode.equals(VehicleConst.OTHERS)) {
            LogUtil.info(TAG, "Try again after 500ms to get available vehicle mode");
            sendEmptyMessageDelayed(Const.MESSAGE_RETRY_GET_VEHICLE_MODE,
                Const.TIMEOUT_GET_VEHICLE_MODE);
            return;
        }
        // CACDF-93576 The usb hub of Gen3 Mode of DT / DJ / D2 / DS / RU is same as 500Bev
        boolean is500Bev = false;
        if (strVehicleMode != null
            && (strVehicleMode.equals(VehicleConst.BEV_332)
            || strVehicleMode.equals(VehicleConst.WL)
            || strVehicleMode.equals(VehicleConst.TIPO_356)
            || strVehicleMode.equals(VehicleConst.DUCATE_250)
            || strVehicleMode.equals(VehicleConst.DT)
            || strVehicleMode.equals(VehicleConst.DJ)
            || strVehicleMode.equals(VehicleConst.D2)
            || strVehicleMode.equals(VehicleConst.RU)
            || strVehicleMode.equals(VehicleConst.DD)
            || strVehicleMode.equals(VehicleConst.DP)
            || strVehicleMode.equals(VehicleConst.DF)
            || strVehicleMode.equals(VehicleConst.DT25))) {
            mDeviceNode = "/dev/usb491x";
            is500Bev = true;
        } else {
            mDeviceNode = "/dev/bulkgout0";
        }
        LogUtil.info(TAG, "initDeviceModeInfo Vehicle Mode:"
            + strVehicleMode + " DeviceNode:" + mDeviceNode
            + " is500BEV:" + is500Bev);
        mIapController.setDeviceNode(mDeviceNode);
    }

    /**
     * notify system language changed.
     */
    public void notifySystemLanguageChanged(String language) {
        if (mIapController == null) {
            mIapController = IapController.getInstance();
        }
        mIapController.notifyIapServiceSystemLanguageChanged(language);

        //  for modify CACAQ-16995
        //  Change Request of modifying change timing of Media source name for Baidu CarLife on IPC
        boolean isCarLifeConnected = isCarifeConnected();
        boolean hasFocus = ResourceManager.getInstance().getClLastAudioFocusState();
        ProjectionMediaMetadata metadata = getMediaMetadata();
        LogUtil.info(TAG, "notifySystemLanguageChanged language: " + language
            + " isCarLifeConnected: " + isCarLifeConnected
            + " hasFocus: " + hasFocus
            + " mIsForce: " + mIsForce
            + " metadata: " + metadata);

        if (isCarLifeConnected && hasFocus) {
            mIsChgLanguageUpdate = true;
            if (null != metadata) {
                notifyAudioStatus(
                    IpcManagerConstants.MediaInfoCode.BAIDU_CAR_LIFE,
                    metadata,
                    mIsForce,
                    DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber());
            } else {
                //  if metadata is null ,it will go to case:
                //  notifyAudioStatus mediametadata is null return
                //  and call notifyAudioStatus(sourceInfo, "", null, null); clean ipc info
                if ((mIpcManagerServiceInterface != null) && (mContext != null)) {
                    try {
                        mIpcManagerServiceInterface.notifyAudioStatus(
                            IpcManagerConstants.MediaInfoCode.BAIDU_CAR_LIFE,
                            mContext.getString(hmi.common.resources.R.string.cluster_carlife_text),
                            mContext.getString(hmi.common.resources.R.string.cluster_unknown_text),
                            mContext.getString(hmi.common.resources.R.string.cluster_unknown_text));
                    }  catch (RemoteException ex) {
                        LogUtil.info(TAG, "notifyClearAudio RemoteException");
                    }
                }
            }
        }
    }

    private boolean isCarifeConnected() {
        DeviceMirrorDevice currentDevice = getActivitedDeviceExceptIpod();
        if (currentDevice != null) {
            if (currentDevice.isCarLifeMode()) {
                return true;
            }
        }
        return false;
    }

    private synchronized void toStartRfcommServer() {
        LogUtil.info(TAG, "toStartRfcommServer mIsRfcomServerStart : " + mIsRfcomServerStart);
        if (mRfCommController != null && mTcpServer != null) {
            boolean isAapWirelessEnable = ProjectionAvailableManager.getInstance()
                    .isAapWirelessEnable();
            boolean isHasClientCert = DecryptKeyManager.getInstance(mContext)
                .getClientCert() != null ? true : false;
            boolean isHasRootCert = DecryptKeyManager.getInstance(mContext)
                .getRootCert() != null ? true : false;
            boolean isHasPrivateKey = DecryptKeyManager.getInstance(mContext)
                .getPrivateKey() != null ? true : false;
            LogUtil.info(TAG, "toStartRfcommServer isAapWirelessEnable : " + isAapWirelessEnable);
            LogUtil.info(TAG, "toStartRfcommServer mAaWifiChannels5g : " + Arrays.toString(mAaWifiChannels5g));
            LogUtil.info(TAG, "toStartRfcommServer mIsVehiclePowerStart : "
                + mIsVehiclePowerStart);
            LogUtil.info(TAG, "toStartRfcommServer "
                + " isHasClientCert: " + isHasClientCert
                + " isHasRootCert:" + isHasRootCert
                + " isHasPrivateKey:" + isHasPrivateKey);
            if (isAapWirelessEnable && mAaWifiChannels5g != null
                && mAaWifiChannels5g.length > 0 && mIsVehiclePowerStart
                && isHasPrivateKey && isHasRootCert && isHasClientCert && !mIsRfcomServerStart) {
                mIsRfcomServerStart = true;
                mRfCommController.startRfcommServerThread();
                mTcpServer.startTcpServerThread();
            } else {
                mIsRfcomServerStart = false;
                mRfCommController.stopRfcommServerThread();
                mTcpServer.stopTcpServerThread();
            }
        }
    }

    private void toStartCarPlayRfcommServer() {
        if (mRfCommController != null) {
            boolean isCarPlayWirelessEnable = ProjectionAvailableManager.getInstance()
                    .isCpWirelessEnable();
            LogUtil.info(TAG, "toStartCarPlayRfcommServer isCarPlayWirelessEnable : " + isCarPlayWirelessEnable);
            LogUtil.info(TAG, "toStartCarPlayRfcommServer mCpWifiChannels5g: " + Arrays.toString(mCpWifiChannels5g));
            LogUtil.info(TAG, "toStartCarPlayRfcommServer mCpWifiChannels2g: " + Arrays.toString(mCpWifiChannels2g));
            LogUtil.info(TAG, "toStartCarPlayRfcommServer mIsVehiclePowerStart : "
                + mIsVehiclePowerStart);
            if (isCarPlayWirelessEnable && mIsVehiclePowerStart
                && ((mCpWifiChannels5g != null && mCpWifiChannels5g.length > 0)
                || (mCpWifiChannels2g != null && mCpWifiChannels2g.length > 0))) {
                mRfCommController.startCarPlayRfcommServerThread();
            } else {
                mRfCommController.stopCarPlayRfcommServerThread();
            }
        }
    }

    /**
     * The method of regist HMIListener object.
     *
     * @param hmiListener The interface of HmiListener.
     */
    public void registServiceHmiCallback(HmiListener hmiListener) {
        this.mServiceHmiCallback = hmiListener;
    }

    /**
     * The method of unregist HmiListener object.
     */
    public void unRegistServiceHmiCallback() {
        this.mServiceHmiCallback = null;
    }

    /**
     * The method of received onConfigurationChanged.
     */
    public void onConfigurationChanged() {
        if (mCarPlayManager != null) {
            mCarPlayManager.onConfigurationChanged();
        }
    }

    /**
     * The method of init database.
     *
     * @param context Context object.
     */
    private void initDataBase(Context context) {
        DatabaseOpenHelper databaseOpenHelper = DatabaseOpenHelper.getInstance(context);
    }

    /**
     * The method of init device monitor.
     */
    private void initDeviceMonitor(Context context) {
        mDeviceMonitor = DeviceMonitor.getInstance();
        mDeviceMonitor.init(context);
    }

    /**
     * The method of init device manager.
     */
    private void initDeviceManager(Context context) {
        mDeviceManager = DeviceManager.getInstance();
        mDeviceManager.init(context, this);
        //for test
        mDeviceManager.addPhoneListener(mPhoneManagerListener);
    }

    /**
     * The method of init PhoneManager.
     */
    private void initPhoneManager(Context context) {
        LogUtil.info(TAG, "Phone Manager AndroidAuto init Start");
        mAndroidAutoManager = PhoneManagerFactory.getPhoneManager(
                DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO);
        if (null != mAndroidAutoManager) {
            mAndroidAutoManager.createParamInstance(context);
        } else {
            LogUtil.info(TAG, "create aapManager failed");
        }

        LogUtil.info(TAG, "Phone Manager CarPlay init Start");
        mCarPlayManager = PhoneManagerFactory.getPhoneManager(
                DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY);
        if (null != mCarPlayManager) {
            mCarPlayManager.createParamInstance(context);
        } else {
            LogUtil.info(TAG, "create CPManager failed");
        }

        LogUtil.info(TAG, "Phone Manager CarLife init Start");
        mCarLifeManager = PhoneManagerFactory.getPhoneManager(
                DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE);
        if (null != mCarLifeManager) {
            mCarLifeManager.createParamInstance(context);
        } else {
            LogUtil.info(TAG, "create CLManager failed");
        }

        // create ModeController
        ModeController.getInstance(context);
        mCpWireController = new CarPlayWireController();
        mCpWirelessController = new CarPlayWirelessController();
        mIpodWireController = new IpodWireController();
        mClAndroidWireController = new ClAndroidWireController();
        mAapWirelessController = new AapWirelessController();
        mAapWireController = new AapWireController();
        mCliPhoneWireController = new CliPhoneWireController();
        LogUtil.info(TAG, "Phone Manager init End");
    }

    private void deInitPhoneManager() {
        if (mAndroidAutoManager != null) {
            mAndroidAutoManager.removePhoneManagerListener(mPhoneManagerListener);
            mAndroidAutoManager.removeVehileControllerListener(mVehicleController);
            mAndroidAutoManager.deInit();
        }
        if (mCarPlayManager != null) {
            mCarPlayManager.removePhoneManagerListener(mPhoneManagerListener);
            mCarPlayManager.removeVehileControllerListener(mVehicleController);
            mCarPlayManager.deInit();
        }
        if (mCarLifeManager != null) {
            mCarLifeManager.removePhoneManagerListener(mPhoneManagerListener);
            mCarLifeManager.removeVehileControllerListener(mVehicleController);
            mCarLifeManager.deInit();
        }
        DecryptKeyManager.getInstance(mContext).removeDecryptKeyListener();
    }

    private void initPhoneController(Context context) {
        LogUtil.info(TAG, "init thread start");
        mAndroidAutoManager.init(context);
        mAndroidAutoManager.addPhoneManagerListener(mPhoneManagerListener);
        mAndroidAutoManager.addVehileControllerListener(mVehicleController);

        if (mCarPlayManager != null) {
            mCarPlayManager.init(context);
            mCarPlayManager.addPhoneManagerListener(mPhoneManagerListener);
            mCarPlayManager.addVehileControllerListener(mVehicleController);
        }

        mCarLifeManager.init(context);
        mCarLifeManager.addPhoneManagerListener(mPhoneManagerListener);
        mCarLifeManager.addVehileControllerListener(mVehicleController);
        LogUtil.info(TAG, "init thread end");

        DecryptKeyManager.getInstance(context).addDecryptKeyListener(mDecryptKeyListener);

        //init CarPlay wire controller.
        mCpWireController.init(context, this);
        mCpWireController.initPhoneManager(mCarPlayManager);

        //init Android Auto wire controller.
        mAapWireController.init(context, this);
        mAapWireController.initPhoneManager(mAndroidAutoManager);
        mAapWireController.setCarPlayWireController(mCpWireController);

        //init CarPlay wireless controller.
        mCpWirelessController.init(context, mLinkController);
        mCpWirelessController.initPhoneManager(mCarPlayManager);

        //init Android Auto wireless controller.
        mAapWirelessController.init(context, mLinkController);
        mAapWirelessController.initPhoneManager(mAndroidAutoManager);

        // init Ipod wire Controller.
        mIpodWireController.init(context, mLinkController);
        mIpodWireController.setIapController(mIapController);

        //init Android CarLife
        mClAndroidWireController.init(context,mLinkController);
        mClAndroidWireController.initPhoneManager(mCarLifeManager);
        mClAndroidWireController.setCarPlayWireController(mCpWireController);

        //init iPhone CarLife
        mCliPhoneWireController.init(context,mLinkController);
        mCliPhoneWireController.initPhoneManager(mCarLifeManager);
    }

    private void initBluetooth(Context context) {
        BluetoothController.getInstance().init(context);
        BluetoothController.getInstance().registBluetoothListener(mBluetoothListener);
    }

    private void initRfCommm(Context context) {
        LogUtil.info(TAG, "initRfCommm");
        mRfCommController = RfCommController.getInstance();
        mRfCommController.init(context);
        mRfCommController.registRfCommListener(mRfCommConnectionListener);
        mTcpServer = TcpServer.getInstance();
        toStartRfcommServer();
        toStartCarPlayRfcommServer();
    }

    private void deinitRfCommm() {
        if (mRfCommController != null) {
            mRfCommController.unRegistRfCommListener();
            mRfCommController.stopRfcommServerThread();
            mRfCommController.stopCarPlayRfcommServerThread();
        }
        if (mTcpServer != null) {
            mTcpServer.stopTcpServerThread();
        }
    }

    /**
     * The method of init SubDisplay Manager.
     */
    private void initSubDisplayManager(Context context) {
        SubDisplayManager.getInstance().registSubDisplayCallback(mSubDisplayCallback);
    }

    /**
     * The method of regist ResourceListener.
     *
     * @param resourceListener ResourceListener object.
     */
    private void registResourceListener(ResourceListener resourceListener) {
        ResourceManager.getInstance().registResourceListener(resourceListener);
    }

    /**
     * Returns current PhoneController object.
     *
     * @param linkDevice The LinkDevice object.
     * @return Current PhoneController object.
     */
    public PhoneController getCurrentPhoneController(DeviceMirrorDevice linkDevice) {
        PhoneController controller = null;
        if (linkDevice != null) {
            // LogUtil.info(TAG, "get Controller linkType.isAapMode:" + linkDevice.isAapMode());
            if (linkDevice.isCarPlayMode()) {
                // LogUtil.info(TAG, "get CarPlay Controller linkType:" + linkDevice.getLinkType());
                if (linkDevice.isWireLink()) {
                    controller = mCpWireController;
                } else {
                    controller = mCpWirelessController;
                }
            } else if (linkDevice.getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
                    .DEVICE_MIRROR_MODE_IPOD.toNumber()) {
                LogUtil.info(TAG, "get ipod Controller linkType:"
                        + linkDevice.getLinkType());
                controller = mIpodWireController;
            } else if (linkDevice.isAapMode()) {
                // LogUtil.info(TAG, "get AndroidAuto Controller linkType:"
                //        + linkDevice.getLinkType());
                if (linkDevice.isWireLink()) {
                    controller = mAapWireController;
                } else if (linkDevice.isWireLessLink()) {
                    controller = mAapWirelessController;
                }
            } else if (linkDevice.getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
                    .DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
                if (linkDevice.isWireLink()) {
                    if (ModeController.getInstance(mContext).checkAppleDevice(linkDevice)) {
                        controller = mCliPhoneWireController;
                    } else {
                        controller = mClAndroidWireController;
                    }
                }
            }
        }
        return controller;
    }

    private boolean isInAoaSwitchingMode(DeviceMirrorDevice linkDevice) {
        if (linkDevice != null
            && linkDevice.getCurrentMode() != DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_IPOD.toNumber()) {
            int aoaSwitchMode = -1;
            DeviceMirrorDevice aoaSwitchingDevice = getCurrentDevice();
            if (aoaSwitchingDevice != null) {
                aoaSwitchMode = aoaSwitchingDevice.getCurrentMode();
                LogUtil.info(TAG, "aoaSwitchingDevice current mode is" + aoaSwitchMode);
            } else {
                LogUtil.info(TAG, "aoaSwitchingDevice is null");
            }
            if (aoaSwitchMode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
                linkDevice.setCurrentMode(DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber());
                LogUtil.info(TAG, "aoaSwitchMode DEVICE_MIRROR_MODE_ANDROIDAUTO setCurrentMode");
            } else if (aoaSwitchMode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
                linkDevice.setCurrentMode(DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber());
                LogUtil.info(TAG, "aoaSwitchMode DEVICE_MIRROR_MODE_CARLIFE setCurrentMode");
            }
            linkDevice.setLinkType(DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE.ordinal());
            if (aoaSwitchMode == -1) {
                LogUtil.info(TAG, "aoaSwitchMode is -1 isInAoaSwitchingMode return false");
                return false;
            }

        }
        boolean isInAoaSwitching = false;
        if (mDeviceManager != null) {
            isInAoaSwitching = mDeviceManager.isInAoaSwitchingMode(linkDevice);
        }
        return isInAoaSwitching;
    }

    private void updateSwitchingDeviceInfo(DeviceMirrorDevice linkDevice) {
        if (linkDevice != null
            && linkDevice.getCurrentMode() != DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_IPOD.toNumber()) {
            int switchMode = -1;
            DeviceMirrorDevice switchingDevice = getCurrentDevice();
            if (switchingDevice != null) {
                switchMode = switchingDevice.getCurrentMode();
                LogUtil.info(TAG, "updateSwitchingDeviceInfo current mode is " + switchMode);
            } else {
                LogUtil.info(TAG, "updateSwitchingDeviceInfo is null return");
                return;
            }
            if (linkDevice.getUsbDevice() == null) {
                LogUtil.info(TAG, "updateSwitchingDeviceInfo is UsbDevice is null");
                LogUtil.info(TAG, "updateSwitchingDeviceInfo switchingDevice.usbdevice:"
                        + switchingDevice.getUsbDevice());
                linkDevice.setUsbDevice(switchingDevice.getUsbDevice());
            }
            if (switchMode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
                linkDevice.setCurrentMode(DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber());
                LogUtil.info(TAG, "updateSwitchingDeviceInfo ANDROIDAUTO");
            } else if (switchMode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
                linkDevice.setCurrentMode(DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber());
                LogUtil.info(TAG, "updateSwitchingDeviceInfo CARPLAY");
            } else if (switchMode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
                linkDevice.setCurrentMode(DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber());
                LogUtil.info(TAG, "updateSwitchingDeviceInfo CARLIFE");
            }
            linkDevice.setLinkType(DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE.ordinal());
            linkDevice.setBluetoothDevice(switchingDevice.getBluetoothDevice());
        }
    }

    private boolean isMtpType(int mainClass, int subClass, int protocol) {
        if (mainClass == Const.MTP_VALUE_6 && subClass
                    == Const.MTP_VALUE_1 && protocol == Const.MTP_VALUE_1) {
            return true;
        }
        return false;
    }

    private boolean isMtpMode(DeviceMirrorDevice device) {
        boolean isMtp = false;
        if (device != null) {
            UsbDevice usbDevice = device.getUsbDevice();
            if (usbDevice != null) {
                int configCount = usbDevice.getConfigurationCount();
                for (int index = 0; index < configCount; index++) {
                    UsbConfiguration config = usbDevice.getConfiguration(index);
                    int interfaceCount = config.getInterfaceCount();
                    for (int inter = 0; inter < interfaceCount; inter++) {
                        UsbInterface iface = config.getInterface(inter);
                        int interClass = iface.getInterfaceClass();
                        int interSubClass = iface.getInterfaceSubclass();
                        int interProtocol = iface.getInterfaceProtocol();
                        LogUtil.debug(TAG, "isMtpMode interface(" + interClass
                            + " " + interSubClass + " " + interProtocol + ")");
                        isMtp = isMtpType(interClass, interSubClass, interProtocol);
                        if (isMtp) {
                            break;
                        }
                    }
                    if (isMtp) {
                        break;
                    }
                }
            }
        }
        return isMtp;
    }

    /**
     * To add wireless device.
     *
     * @param bluetoothSocket The remote bluetooth socket.
     * @param linkDevice      The LinkDevice object.
     */
    public void addWirelessDevice(BluetoothSocket bluetoothSocket, DeviceMirrorDevice linkDevice) {
        LogUtil.verbose(TAG, "addWirelessDevice socket: " + bluetoothSocket
                + " linkDevice: " + linkDevice);
        if (mAapWirelessController != null) {
            //The result refer to mPhoneManagerListener.notifySupportAapWireless
            boolean result = mAapWirelessController.checkSupportDevice(bluetoothSocket, linkDevice);
            LogUtil.verbose(TAG, "addWirelessDevice checkSupportDevice result: " + result);
            if (!result) {
                if (mRfCommController != null && bluetoothSocket != null) {
                    mRfCommController.removeRfcommMap(bluetoothSocket.getRemoteDevice());
                }
            }
        }
    }

    /**
     * Callback LinkService .
     *
     * @param linkDevice LinkDevice object.
     * @param linkStatus LinkConst.LinkStatus object.
     */
    private void onCallbackStatusChanged(DeviceMirrorDevice linkDevice,
                                         DeviceMirrorConst.DeviceMirrorStatus linkStatus,
                                         DeviceMirrorConst.LinkErrorCode errorCode) {
        DeviceMirrorDevice currentDevice = getCurrentDevice();
        LogUtil.info(TAG, "onCallbackStatusChanged linkStatus: " + linkStatus);
        LogUtil.info(TAG, "onCallbackStatusChanged device: " + linkDevice);
        LogUtil.info(TAG, "onCallbackStatusChanged current: " + currentDevice);
        // Stop updating calltimer information when the disconnection process is started.
        if (linkStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATING) {
            NotificationManager.getInstance(mContext).updateDeviceLinkStatus(true);
        }
        //  add for mark if need show launch page screen CACAQ-14227
        if (linkStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATED) {
            ProjectionProperties.getInstance().set(
                DeviceMirrorConst.DEBUG_LAUNCH_PAGE_STATUS, DeviceMirrorConst.LAUNCH_PAGE_SHOW);
        } else {
            ProjectionProperties.getInstance().set(
                DeviceMirrorConst.DEBUG_LAUNCH_PAGE_STATUS, DeviceMirrorConst.LAUNCH_PAGE_HIDE);
        }
        //Whether the linkDevice is currentDevice.
        boolean isCurrentDevice = false;
        if (currentDevice == null) {
            isCurrentDevice = true;
        } else if (currentDevice != null && currentDevice.equals(linkDevice)) {
            isCurrentDevice = true;
        }
        LogUtil.info(TAG,"onCallbackStatusChanged isCurrentDevice:" + isCurrentDevice);
        //If Status of device is connecting,connected,disconnecting and
        // the device is not same with the linkDevice then return .
        if (!isCurrentDevice) {
            //If linkDevice is iPod then update status and callback HMI.
            if (linkDevice != null && linkDevice.getCurrentMode() == DeviceMirrorConst
                    .DeviceMirrorMode.DEVICE_MIRROR_MODE_IPOD.toNumber()) {
                LogUtil.info(TAG,"iPod updateDeviceStatus and callback HMI.");
                if (linkStatus != null) {
                    linkDevice.setStatus(linkStatus.ordinal());
                }
                updateDeviceStatus(linkDevice, linkStatus, null);
                if (errorCode == null) {
                    errorCode = DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE;
                }
                if (mServiceHmiCallback != null) {
                    mServiceHmiCallback.onStatusChanged(linkDevice, linkStatus, errorCode);
                }
            }
            return;
        }

        DeviceMirrorConst.DeviceMirrorStatus oldStatus = null ;
        if (mDeviceManager != null) {
            oldStatus = mDeviceManager.getDeviceMirrorStatus(linkDevice);
            boolean isLegalStatus = mDeviceManager.isLegalStatus(oldStatus,linkStatus);
            LogUtil.info(TAG,"onCallbackStatusChanged isLegalStatus:" + isLegalStatus);
            if (!isLegalStatus) {
                return;
            }
        }

        List<DeviceMirrorDevice> connectingDeviceList = getCurrConnectingDevice();
        if (mLoadingPopupId == -1 && connectingDeviceList != null && !connectingDeviceList.isEmpty()
                && linkStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATING) {
            if (linkDevice != null && !linkDevice.isAutoConnect()) {
                LogUtil.info(TAG,"show popup while not show connecting popup.");
                if (linkDevice != null && linkDevice
                        .getCurrentMode() != DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
                    LogUtil.info(TAG, "onCallbackStatusChanged showLoadingPopup");
                    showLoadingPopup(linkDevice);
                }
            }
        }

        if (errorCode == null) {
            errorCode = DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE;
        }

        if (linkDevice != null && linkStatus != null) {
            linkDevice.setStatus(linkStatus.ordinal());
        }
        showConnectionErrorPopup(linkDevice,linkStatus,errorCode);

        //Remove connection timeout message.
        if (linkStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_AAP_FRX
                || linkStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATED
                || linkStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED
                || linkStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_ERROR) {
            mIsMdReqConnectWirelessAa = false;
            mIsListenForWirelessReceive = false;
            if (linkDevice != null) {
                if (linkDevice.isWireLink()) {
                    removeMessage(Const.MESSAGE_CONNECT_DEIVCE_TIMEOUT);
                } else if (linkDevice.isWireLessLink()) {
                    removeMessage(Const.MESSAGE_CONNECT_WIRELESS_DEIVCE_TIMEOUT);
                    removeMessage(Const.MESSAGE_RECONNECT_HFP_TIMEOUT_RFCOMM_NOTCONNECT);
                }
            }
        }

        if (linkStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATED
                && linkDevice != null && linkDevice.isWireLink()) {
            //New requirment,remove frx popup when pull device out.
            LogUtil.info(TAG, "onDeviceDetached  mFrxPopupId:" + mFrxPopupId);
            if (mFrxPopupId != -1) {
                removePopupWindow(mFrxPopupId);
                mFrxPopupId = -1;
            }
        }

        if (linkStatus != null) {
            LogUtil.debug(TAG, "Link status of HMI callback is " + linkStatus);
            switch (linkStatus) {
                case LINK_STATUS_ACTIVATED:
                    setConnectMode(linkDevice);
                    updateDeviceStatus(linkDevice, linkStatus, null);
                    ResourceConst.LastVideoMode lastVideoMode =
                            ResourceManager.getInstance().getLastVideoMode();
                    LogUtil.debug(TAG, "Show last video mode: " + lastVideoMode
                        + " connect mode: " + (linkDevice != null ? linkDevice.getConnMode() : "null"));
                    if (linkDevice != null && linkDevice.getCurrentMode()
                                != DeviceMirrorConst.DeviceMirrorMode
                                .DEVICE_MIRROR_MODE_IPOD.toNumber()) {
                        showLastVideo(linkDevice);
                        if (!mCaretState) {
                            mSecandaryPopupId = -1;
                            NotificationManager.getInstance(mContext).setCpAaCaretState(CARET_NONE);
                            mCurrentCaretStatus = CARET_NONE;
                            boolean isProjectionScreen = ResourceManager.getInstance().getShowingFlag();
                            LogUtil.info(TAG, "onCallbackStatusChanged isProjectionScreen: " + isProjectionScreen);
                            if (isProjectionScreen) {
                                setCpAaCaretState(CARET_UP, false);
                            }
                        }
                        HardKeyManager.getInstance(mContext)
                                .subscribeSmartProjectionKeys(linkDevice);
                        removePopupWindow(mPopupId);
                    } else {
                        LogUtil.info(TAG, "Device mode is iPod, so not show projection screen");
                    }
                    //CACDF-16458
                    if (linkDevice != null && linkDevice.isWireLessLink()
                        && linkDevice.isAutoConnect()) {
                        linkDevice.setConnMode(DeviceMirrorConst
                            .ConnMode.MODE_DEFAULT_CONN.ordinal());
                        if (mDeviceManager != null) {
                            DeviceMirrorDevice targetDevice = mDeviceManager.getTargetDevice(
                                linkDevice);
                            if (targetDevice != null) {
                                targetDevice.setConnMode(
                                    DeviceMirrorConst.ConnMode.MODE_DEFAULT_CONN.ordinal());
                            }
                        }
                    }
                    mFrxPopupId = -1;
                    if (linkDevice != null && linkDevice.isWireLessLink()) {
                        if (linkDevice.isCarPlayMode()) {
                            removeCpFrxPopup();
                            // CACAQ-4714 Save last wireless CP device
                            LogUtil.info(TAG, "Last CP: " + linkDevice);
                            synchronized (mLastDeviceLock) {
                                if (mCpLastDevice == null) {
                                    mCpLastDevice = new LastDeviceInfo();
                                }
                                if (mCpLastDevice != null) {
                                    mCpLastDevice.deviceId = linkDevice.getDeviceId();
                                    byte[] wifiMac = null;
                                    if (mCarPlayManager != null) {
                                        wifiMac = mCarPlayManager.getWifiMacOfMd();
                                    }
                                    if (wifiMac != null) {
                                        mCpLastDevice.wifiMac = Arrays.copyOf(wifiMac,
                                            wifiMac.length);
                                    } else {
                                        mCpLastDevice.wifiMac = null;
                                    }
                                    mCpLastDevice.isWifiConnected = true;
                                    LogUtil.info(TAG, "Save last CP: " + mCpLastDevice.deviceId
                                        + " " + (mCpLastDevice.wifiMac != null ? Arrays.toString(
                                        mCpLastDevice.wifiMac) : "null"));
                                }
                            }
                        } else if (linkDevice.isAapMode()) {
                            mLastAaBtMac = linkDevice.getBluetoothDevice().getAddress();
                            LogUtil.info(TAG, "Last AA BT mac is " + mLastAaBtMac);
                        }
                    }
                    ResourceManager.getInstance().setCouldShowPopupFlag(true);
                    if (linkDevice != null) {
                        ResourceManager.getInstance().setModeAndConnectState(
                            linkDevice.getCurrentMode(),
                            DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATED.ordinal());
                    }
                    mSwitchSameDevice = null;
                    break;
                case LINK_STATUS_AAP_FRX:
                    updateDeviceStatus(linkDevice, linkStatus, null);
                    boolean isIpodMode = (linkDevice.getCurrentMode() == DeviceMirrorConst
                            .DeviceMirrorMode.DEVICE_MIRROR_MODE_IPOD.toNumber());
                    if (!isIpodMode) {
                        removePopupWindow(mPopupId);
                        mPopupId = showPopupWindow(linkDevice);
                        mFrxPopupId = mPopupId;
                        LogUtil.info(TAG,"show frx popup id:" + mFrxPopupId);
                    }
                    ResourceManager.getInstance().setCouldShowPopupFlag(true);
                    break;
                case LINK_STATUS_DEACTIVATED:
                case LINK_STATUS_CONNECT_FAILED:
                case LINK_STATUS_CONNECT_ERROR:
                    //  clear background flg when launch cl form background screen
                    setConnectMode(null);
                    mIsShowMirrorHmiByCall = false;
                    // clear the media information when connect disconnected.
                    mMediaSong = null;
                    mAlbumName = null;
                    mArtistName = null;
                    // remove rolw switch check message when connect failed
                    ModeController.getInstance(mContext).removeRoleSwitchCheckMsg();
                    LogUtil.info(TAG, "LINK_STATUS_DEACTIVATED mIsWaitResetUsbFlg :"
                        + mIsWaitResetUsbFlg
                        + " mIsResetVbusFlg:" + mIsResetVbusFlg);
                    setCpAaCaretState(CARET_NONE, false);
                    ResourceManager.getInstance().setShowingFlag(false);

                    if (linkDevice != null) {
                        //add 20190520 Notify ipc manager service when aa or cp disconnected.
                        notifyAudioStatus(IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO,
                            null, false, linkDevice.getCurrentMode());
                        // CACDF-12826 Close Wi-Fi AP when wireless projection disconnected
                        ResourceManager.getInstance().setModeAndConnectState(
                            linkDevice.getCurrentMode(),
                            DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATED.ordinal());
                        if (linkDevice.isWireLessLink()) {
                            if (linkDevice.isCarPlayMode()) {
                                removeCpFrxPopup();
                            }
                            LogUtil.info(TAG, "Check Wi-Fi AP when disconnected "
                                + (mConnectionManagementServiceManager != null)
                                + " mIsSleepOrStandby:" + mIsSleepOrStandby);
                            //CACAQ-5803 Remove WiFi AP Workaround
                            if (mIsSleepOrStandby) {
                                if (mConnectionManagementServiceManager != null) {
                                    LogUtil.info(TAG, "stopWifiAp in standby");
                                    mConnectionManagementServiceManager.stopWifiAp();
                                    // SystemClock.sleep(WAIT_TIME_BEFORE_RESTART_WIFI_AP);
                                    // setupWifiApForce(linkDevice);
                                }
                            }
                        }
                        if (linkDevice.isCarPlayMode()) {
                            doCarPlayDisconnectProcess(linkDevice, linkStatus);
                            // start WiFi AP when Wired CarPlay is Deactived / failed / error.
                            if (linkDevice.isWireLink() && (mWifiConnectInfo == null)) {
                                setupWifiApForce(linkDevice);
                            }
                        } else if (linkDevice.isAapMode()) {
                            doAndroidAutoDisconnectProcess(linkDevice, linkStatus);
                        } else if (linkDevice.isCarLifeMode()) {
                            doCarLifeDisconnectProcess(linkDevice, linkStatus, errorCode);
                        }
                        mIsResetVbusFlg = false;
                        if (linkDevice.getCurrentMode()
                                    != DeviceMirrorConst.DeviceMirrorMode
                                    .DEVICE_MIRROR_MODE_IPOD.toNumber()) {
                            HardKeyManager.getInstance(mContext)
                                .unsubscribeSmartProjectionKeys(linkDevice);
                        } else {
                            LogUtil.info(TAG, "Device mode is iPod, so do not unsubscribeKeys");
                            removeMessage(Const.MESSAGE_CONNECT_IPOD_TIMEOUT);
                        }
                    }
                    updateDeviceStatus(linkDevice, linkStatus, null);
                    break;
                default:
                    updateDeviceStatus(linkDevice, linkStatus, null);
                    break;
            }
            if (mServiceHmiCallback != null) {
                // CACAQ-19055.
                // receive wifi disconnect by iphone,will send ERROR_USER_SELECT_DISCONNECT,
                // DMM does not reconnect cp.
                /*DeviceMirrorDevice currDevice = getCurrentDevice();
                if ((linkStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED
                    || linkStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATING)
                        && (mWifiDisconnectByiPhone == true)
                        && (currDevice != null)
                        && currDevice.isCarPlayMode()
                        && currDevice.isWireLessLink()) {
                    LogUtil.info(TAG, "User close wifi from iPhone,not reconnect carplay");
                    LogUtil.info(TAG, "carplay send status change is linkStatus :"
                        + linkStatus + " errorCode :"
                        + DeviceMirrorConst.LinkErrorCode.ERROR_USER_SELECT_DISCONNECT);
                    mServiceHmiCallback.onStatusChanged(linkDevice, linkStatus,
                        DeviceMirrorConst.LinkErrorCode.ERROR_USER_SELECT_DISCONNECT);

                } else {
                    mServiceHmiCallback.onStatusChanged(linkDevice, linkStatus, errorCode);
                }*/
                // CACDF-146704 This is temporary solution，not to set "ERROR_USER_SELECT_DISCONNECT".
                mServiceHmiCallback.onStatusChanged(linkDevice, linkStatus, errorCode);
            }
        }
    }

    /**
     * DoCarPlayDisconnectProcess.
     *
     * @param linkDevice LinkDevice object.
     * @param linkStatus LinkConst.LinkStatus object.
     */
    private void doCarPlayDisconnectProcess(DeviceMirrorDevice linkDevice,
                                         DeviceMirrorConst.DeviceMirrorStatus linkStatus) {
        LogUtil.info(TAG, "doCarPlayDisconnectProcess linkStatus：" + linkStatus);
        if (linkStatus == DeviceMirrorConst.DeviceMirrorStatus
                .LINK_STATUS_CONNECT_ERROR
                || linkStatus == DeviceMirrorConst.DeviceMirrorStatus
                    .LINK_STATUS_CONNECT_FAILED) {
            mIsResetVbusFlg = true;
            LogUtil.info(TAG, "CONNECT ERROR mIsResetVbusFlg to true !");
        }
        if (linkDevice.isWireLink()) {
            // CACDF-56811.
            // check if usb still attach after wired cp deactivated.
            // if usb still attachd, the deactivated is abnormal
            // for 500BEV, need extend gap of set/unset flag, to avoid reconnect.
            // related case: if disconnect from device list,
            // the mIsResetVbusFlg will set to true before here.
            if (mIsAppleAttached && (linkStatus == DeviceMirrorConst.DeviceMirrorStatus
                .LINK_STATUS_DEACTIVATED)) {
                String vehicleType =
                    ProjectionProperties.getInstance()
                        .get(VehicleConst.DEBUG_VEHICLE_TYPE, "CompassMX");
                if (vehicleType.equals("500BEV")) {
                    LogUtil.info(TAG, "iPhone usb still attached after cp disconneted of 500BEV");
                    mIsResetVbusFlg = true;
                }
            }

            //  for call cms's HOST_GENERAL when disconnecting wired carplay device from USB
            if (linkStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATED) {
                if (!mIsAppleAttached) {
                    requestActionToCms(linkDevice,
                        linkDevice.getCurrentMode(), SWITCH_MODE_HOST_GENERAL);
                } else {
                    requestActionToCms(linkDevice,
                        linkDevice.getCurrentMode(), SWITCH_MODE_RESET_USB);
                }
            } else {
                requestActionToCms(linkDevice,
                    linkDevice.getCurrentMode(), SWITCH_MODE_RESET_USB);
            }
            clearUsbPortNum();
        }
        boolean isRfcommStartConnect = RfCommController.getInstance()
            .isCarPlayBluetoothConnect();
        LogUtil.info(TAG, "cancel CP isRfcommStartConnect:" + isRfcommStartConnect);
        if (isRfcommStartConnect) {
            RfCommController.getInstance().setCancelCarplayRfcomm(true);
        }
    }

    /**
     * doAndroidAutoDisconnectProcess.
     *
     * @param linkDevice LinkDevice object.
     * @param linkStatus LinkConst.LinkStatus object.
     */
    private void doAndroidAutoDisconnectProcess(DeviceMirrorDevice linkDevice,
                                         DeviceMirrorConst.DeviceMirrorStatus linkStatus) {
        LogUtil.info(TAG, "doAndroidAutoDisconnectProcess linkStatus:" + linkStatus);
        if (mIsResetVbusFlg && !mIsWaitResetUsbFlg) {
            LogUtil.info(TAG, "Aap LINK_STATUS_DEACTIVATED reset usb");
            mResetUsbDevice = linkDevice;
            requestActionToCms(linkDevice,
                linkDevice.getCurrentMode(), SWITCH_MODE_RESET_USB);
            LogUtil.info(TAG, "LINK_STATUS_DEACTIVATED mIsInitSystemStart :"
                + mIsInitSystemStart
                + " mEsystemState:" + mEsystemState);
            if (!mIsResetVbusFlg && !mIsWaitResetUsbFlg
                && !mIsInitSystemStart
                && mEsystemState == ESystemState.FULL) {
                initSystemStart(false);
            }
            LogUtil.info(TAG, "cancel AA rfcomm,  mIsNeedConnectWirelessDevice:"
                                + mIsNeedConnectWirelessDevice);
            if (mIsNeedConnectWirelessDevice) {
                BluetoothController.getInstance().setCancelFlag(false);
                mIsNeedConnectWirelessDevice = false;
            }
        }
        // CACSS-11382, start WiFi AP when Wired AndroidAuto is Deactived / failed / error.
        if (linkDevice.isWireLink() && (mWifiConnectInfo == null)) {
            setupWifiApForce(linkDevice);
        }
    }

    /**
     * doCarLifeDisconnectProcess.
     *
     * @param linkDevice LinkDevice object.
     * @param linkStatus LinkConst.LinkStatus object.
     */
    private void doCarLifeDisconnectProcess(DeviceMirrorDevice linkDevice,
                                         DeviceMirrorConst.DeviceMirrorStatus linkStatus,
                                         DeviceMirrorConst.LinkErrorCode errorCode) {
        LogUtil.info(TAG, "doCarLifeDisconnectProcess linkStatus：" + linkStatus + " errorCode:" + errorCode);
        if (linkStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED
                && errorCode
                != DeviceMirrorConst.LinkErrorCode.PROTOCOL_NEGOTIATION_LOWER_THAN_ANDROID_5) {
            LogUtil.info(TAG, "Show connect failed mIsAppleAttached:" + mIsAppleAttached);
            if (ModeController.getInstance(mContext).checkAppleDevice(linkDevice)) {
                if (mIsAppleAttached) {
                    showPopup(PopupWindowType.CL_CONNECT_FAILED);
                } else {
                    startClDeviceListActivity();
                }
            } else {
                if (isDeviceConnectUsb(linkDevice)) {
                    showPopup(PopupWindowType.CL_CONNECT_FAILED);
                }
            }
        }
        if (linkStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_ERROR
                || linkStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED) {
            mIsResetVbusFlg = true;
            LogUtil.info(TAG, "CONNECT ERROR mIsResetVbusFlg to true !");
            mCarlifeReconnectDevice = linkDevice;
        }

        if (ModeController.getInstance(mContext).checkAppleDevice(linkDevice)) {
            //  for call cms's HOST_GENERAL when disconnecting wired carlife device from USB
            if (linkStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATED) {
                if (!mIsAppleAttached) {
                    requestActionToCms(linkDevice,
                        linkDevice.getCurrentMode(), SWITCH_MODE_HOST_GENERAL);
                } else {
                    requestActionToCms(linkDevice,
                        linkDevice.getCurrentMode(), SWITCH_MODE_RESET_USB);
                }
            } else {
                LogUtil.info(TAG, "CarLife reset usb on iPhone device");
                requestActionToCms(linkDevice,
                    linkDevice.getCurrentMode(), SWITCH_MODE_RESET_USB);
            }
            clearUsbPortNum();
        } else {
            LogUtil.info(TAG, "CarLife reset usb on Android device");
            if (mIsResetVbusFlg && !mIsWaitResetUsbFlg) {
                LogUtil.info(TAG, "CarLife LINK_STATUS_DEACTIVATED reset usb");
                mResetUsbDevice = linkDevice;
                requestActionToCms(linkDevice,
                    linkDevice.getCurrentMode(), SWITCH_MODE_RESET_USB);
            }
            LogUtil.info(TAG, "LINK_STATUS_DEACTIVATED CarLife resetUsb : "
                            + mIsResetVbusFlg + " "
                            + mIsWaitResetUsbFlg);
        }

        if (errorCode == DeviceMirrorConst.LinkErrorCode.ERROR_VIDEO_DATA_TIMEOUT) {
            showPopup(PopupWindowType.CL_CONNECT_LOST);
            LogUtil.debug(TAG, "ERROR_VIDEO_DATA_TIMEOUT");
        }

        if (errorCode
            == DeviceMirrorConst.LinkErrorCode.PROTOCOL_NEGOTIATION_LOWER_THAN_ANDROID_5) {
            showPopup(PopupWindowType.CL_CONNECT_HIGHER_SYSTEM);
            LogUtil.debug(TAG, "ERROR_LAUNCH_CARLIFE_APP_FAILURE");
        }
        cancelPopup(PopupWindowType.CL_CONNECTING);
    }

    /**
     * start CL Device List Activity .
     *
     */
    private void startClDeviceListActivity() {
        LogUtil.info(TAG,"startClDeviceListActivity");
        Intent activityIntent = new Intent();
        activityIntent.setPackage(PHONE_ITEM);
        activityIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        activityIntent.setAction("ACTION_ADD_CARLIFE_SHORTCUT");
        try {
            mContext.startActivity(activityIntent);
        } catch (ActivityNotFoundException exception) {
            LogUtil.warning(TAG, "startClDeviceListActivity ActivityNotFound");
        }
    }

    /**
     * The method of connect Android Auto or CarPlay.
     *
     * @param linkDevice The phone device.
     * @return 0:Allow to call the method of connect .
     */
    public int connect(DeviceMirrorDevice linkDevice, boolean isNewDevice) {
        if (UNITTEST) {
            //For Unit test only
            mConnect = true;
            return -1;
        }

        if (linkDevice == null || linkDevice.getUsbDevice() == null || mIsSleepOrStandby) {
            LogUtil.error(TAG, "linkDevice or UsbDevice is null,or mIsSleepOrStandby is true!");
            if (mServiceHmiCallback != null) {
                mServiceHmiCallback.onStatusChanged(linkDevice, DeviceMirrorConst
                    .DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED,
                    DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
            }
            return -1;
        }

        // get usb port number from CMS.
        int portNo = getPortNoViaDeviceId(linkDevice.getDeviceId());
        // set usb port no to device.
        linkDevice.setPortNo(portNo);

        // CACDF-75970, need disconnect iap over bt before ipod connection.
        if (linkDevice.getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
            .DEVICE_MIRROR_MODE_IPOD.toNumber()) {
            mCarPlayManager.ipodConnectStarted();
        }

        mCallConnectInUsbReset = false;
        mIsShowMirrorHmiByCall = false;

        LogUtil.info(TAG, "Wire start device:" + linkDevice);
        LogUtil.info(TAG, "Wire Reset Device:" + mResetUsbDevice);
        LogUtil.info(TAG, "Wire mIsWaitResetUsbFlg:" + mIsWaitResetUsbFlg);
        LogUtil.info(TAG, "Wire connection isAutoConnect:" + linkDevice.isAutoConnect());
        if (mDeviceManager != null) {
            DeviceMirrorDevice targetDevice = mDeviceManager.getTargetDevice(linkDevice);
            if (targetDevice != null) {
                // Update autoconnect state in device manager
                if (linkDevice.isAutoConnect()) {
                    targetDevice.setConnMode(
                        DeviceMirrorConst.ConnMode.MODE_AUTO_CONN.ordinal());
                } else {
                    targetDevice.setConnMode(
                        DeviceMirrorConst.ConnMode.MODE_DEFAULT_CONN.ordinal());
                }
            }
        }
        setConnectMode(linkDevice);
        if (mIsWaitResetUsbFlg && mResetUsbDevice != null) {
            LogUtil.info(TAG,"connect in reset usb");
            synchronized (mReconnectingLock) {
                //show loading popup when call connect method during reset usb.
                mCallConnectInUsbReset = true;
                DeviceMirrorConst.DeviceMirrorStatus status = DeviceMirrorConst
                        .DeviceMirrorStatus.LINK_STATUS_ACTIVATING;
                linkDevice.setStatus(status.ordinal());
                mCallConnectInUsbResetDevice = linkDevice;
                showProjectionAndSetConnTimeout(linkDevice);
                LogUtil.info(TAG,"reset usb not finish, will connect later");
            }
            return -1;
        }

        LogUtil.info(TAG,"Wire connection support");
        int state = 0;
        initLoadingPopupId();
        DeviceMirrorDevice currDevice = getCurrentDevice();
        if (currDevice != null) {
            state = currDevice.getStatus();
            if (currDevice.equals(linkDevice)) {
                LogUtil.info(TAG, "start connect the same device state " + state);
                if (state == DeviceMirrorConst.DeviceMirrorStatus
                    .LINK_STATUS_ACTIVATED.ordinal()
                    || state == DeviceMirrorConst.DeviceMirrorStatus
                    .LINK_STATUS_AAP_FRX.ordinal()) {
                    LogUtil.info(TAG, "try to show mirror hmi");
                    showMirrorHmi(DeviceMirrorConst.HmiLastMode.MIRROR_DEFAULT);
                    return state;
                } else if (state == DeviceMirrorConst.DeviceMirrorStatus
                        .LINK_STATUS_ACTIVATING.ordinal()) {
                    LogUtil.info(TAG,"connect show loading if not show");
                    showLoadingPopup(linkDevice);
                    // CACDF-130144, If current device is activating but CarPlay state machine is not active,
                    // send fail state to recover.
                    if (currDevice.isCarPlayMode() && currDevice.isWireLessLink()) {
                        if ((mCarPlayManager != null) &&  !mCarPlayManager.isCpWifiConnectActive()) {
                            LogUtil.info(TAG, "currDevice force to set failed.");
                            onCallbackStatusChanged(currDevice,DeviceMirrorConst
                                .DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED,null);
                        }
                    }
                    return state;
                }
            } else if (state == DeviceMirrorConst.DeviceMirrorStatus
                .LINK_STATUS_ACTIVATING.ordinal()) {
                LogUtil.warning(TAG, "Can't connect another device while in connecting");
                LogUtil.warning(TAG, "Current " + currDevice);
                LogUtil.warning(TAG, "New " + linkDevice);
                if (mServiceHmiCallback != null) {
                    mServiceHmiCallback.onStatusChanged(linkDevice, DeviceMirrorConst
                        .DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED,
                        DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
                }
                // CACDF-130144, If current device is activating but CarPlay state machine is not active,
                // send fail state to recover.
                if (currDevice.isCarPlayMode() && currDevice.isWireLessLink()) {
                    if ((mCarPlayManager != null) &&  !mCarPlayManager.isCpWifiConnectActive()) {
                        LogUtil.info(TAG, "currDevice force to set failed.");
                        onCallbackStatusChanged(currDevice,DeviceMirrorConst
                            .DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED,null);
                    }
                }
                return -1;
            }
        }
        LogUtil.info(TAG,"Wire connection try to connect: " + (linkDevice != null));
        mIsRecFinishActivity = false;
        ResourceManager.getInstance().setCouldShowPopupFlag(false);
        LogUtil.info(TAG, "start connect wire device " + linkDevice);
        //Set status LINK_STATUS_ACTIVATING.
        DeviceMirrorConst.DeviceMirrorStatus status = DeviceMirrorConst
                .DeviceMirrorStatus.LINK_STATUS_ACTIVATING;
        // CACSS-11382, stop WiFi AP when Wired AndroidAuto is Activating.
        if (linkDevice.isAapMode() && mWifiConnectInfo != null) {
            mConnectionManagementServiceManager.stopWifiAp();
        }
        linkDevice.setStatus(status.ordinal());
        showProjectionAndSetConnTimeout(linkDevice);
        // CACDF-71431 add for highlight Carlife menu bar
        if (linkDevice.getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
                .DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
            NotificationManager.getInstance(mContext).highlightClMenuBar();
        }
        // CACDF-145066 avoid the rfcomm connection retry many times do affect for wired cp connection.
        // also for aap/cl connection.
        RfCommController.getInstance().stopCarplayRfcommRetry();

        PhoneController phoneController = getCurrentPhoneController(linkDevice);
        if (phoneController != null) {
            List<DeviceMirrorDevice> currDeviceList = getCurrDeviceList();
            LogUtil.info(TAG, "phoneController startConnect");
            phoneController.startConnect(linkDevice,currDeviceList);
        }
        return state;
    }

    /**
     * Wire connection for AAP,CP.
     * @param device The remote device.
     * @return Connection state.
     */
    public int connectWire(DeviceMirrorDevice device) {
        int state = 0 ;
        ResourceManager.getInstance().setCouldShowPopupFlag(false);
        PhoneController phoneController = getCurrentPhoneController(device);
        if (phoneController != null) {
            //Set status LINK_STATUS_ACTIVATING.
            DeviceMirrorConst.DeviceMirrorStatus status = DeviceMirrorConst
                    .DeviceMirrorStatus.LINK_STATUS_ACTIVATING;
            device.setStatus(status.ordinal());
            //Update device status is connecting.
            updateDeviceStatus(device, status, null);
            if (phoneController instanceof AapWireController) {
                mLastConnectWiredAa = true;
            }
            state = phoneController.connect(device);
        }
        return state ;
    }

    private void showProjectionAndSetConnTimeout(DeviceMirrorDevice linkDevice) {
        //Send message of connection time out.
        // TODO The iPod connection successfully callback after syncing the
        // data, so temporarily disconnecting the iPod's connection timed out.
        if (linkDevice != null
                && linkDevice.getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
                        .DEVICE_MIRROR_MODE_IPOD.toNumber()) {
            LogUtil.info(TAG, "showProjectionAndSetConnTimeout is ipod mode !!!!");
            removeMessage(Const.MESSAGE_CONNECT_IPOD_TIMEOUT);
            Message message = new Message();
            message.what = Const.MESSAGE_CONNECT_IPOD_TIMEOUT;
            message.obj = linkDevice;
            sendMessageDelayed(message, Const.TIMEOUT_IPOD_CONNECT);
            return;
        }
        List<DeviceMirrorDevice> connectingDeviceList = getCurrConnectingDevice();
        boolean isConnecting = false;
        if (connectingDeviceList != null && !connectingDeviceList.isEmpty()) {
            isConnecting = true;
        }
        //New requirement ,not show popup and set 5s timeout when auto connect.
        long timeout = Const.WIRE_CONNECT_TIMEOUT;
        if (linkDevice != null) {
            LogUtil.info(TAG,"showProjectionAndSetConnTimeout iscarlife:" + linkDevice.isCarLifeMode());
            if (linkDevice.isCarLifeMode()) {
                timeout = Const.WIRE_CL_CONNECT_TIMEOUT;
            }
        }
        boolean isAutoConnect = false;
        if (linkDevice != null) {
            if (linkDevice.isAutoConnect()) {
                isAutoConnect = true;
            }
        }
        LogUtil.info(TAG,"showProjectionAndSetConnTimeout isAutoConnect:"
                + isAutoConnect + " timeout:" + timeout + " isConnecting:" + isConnecting);
        if (!isConnecting) {
            Message message = new Message();
            message.what = Const.MESSAGE_CONNECT_DEIVCE_TIMEOUT;
            message.obj = linkDevice;
            sendMessageDelayed(message,timeout);
        }
        LogUtil.info(TAG, "showProjectionAndSetConnTimeout show loding popup");
        showLoadingPopup(linkDevice);
        LogUtil.info(TAG," showPopupWindow mPopupId :" + mPopupId);
    }

    /**
     * The method of connect wireless device.
     *
     * @param bluetoothSocket The remote bluetooth socket.
     * @param linkDevice      The remote device.
     * @return 0: Allow to call the method of connect .
     */
    public int connect(BluetoothSocket bluetoothSocket, DeviceMirrorDevice linkDevice) {
        int state = 0;
        LogUtil.debug(TAG, "connect in wireless type");
        PhoneController phoneController = getCurrentPhoneController(linkDevice);
        if (phoneController != null && phoneController instanceof AapWirelessController) {
            AapWirelessController aapWirelessController = (AapWirelessController) phoneController;
            aapWirelessController.connectDevice(bluetoothSocket, linkDevice);
        }
        return state;
    }

    /**
     * The method of disconnect Android Auto or CarPlay.
     *
     * @param linkDevice The phone device.
     * @return 0: Allow to call the method of disconnect .
     */
    public int disConnect(DeviceMirrorDevice linkDevice, StatusConst.ConnectErrorCode connectErrorCode) {
        if (UNITTEST) {
            //For Unit test only
            mDisconnect = true;
            return -1;
        }
        LogUtil.info(TAG, "disconnect connectErrorCode:" + connectErrorCode);
        DeviceMirrorDevice targetDevice = mDeviceManager.getTargetDevice(linkDevice);
        PhoneController phoneController = getCurrentPhoneController(linkDevice);
        LogUtil.info(TAG, "disconnect targetDevice:" + targetDevice);
        if (targetDevice != null
            && targetDevice.getStatus() == DeviceMirrorConst.DeviceMirrorStatus
                .LINK_STATUS_DEACTIVATING.ordinal()
            && (phoneController instanceof AapWireController
            || phoneController instanceof AapWirelessController)) {
            LogUtil.info(TAG, "disconnect durring AA disconnecting, does not call disconnect");
            return 0;
        }
        // Call cancelDeviceConnection when wireless is in reconnectHfp to connect rfcom
        // to cancel wireless AA connecting.
        if (targetDevice != null
            && targetDevice.getStatus() == DeviceMirrorConst.DeviceMirrorStatus
                .LINK_STATUS_ACTIVATING.ordinal()
            && phoneController instanceof AapWirelessController
            && (connectErrorCode == StatusConst.ConnectErrorCode.SYSTEM_STATE_CHANGE_SLEEP
                || connectErrorCode == StatusConst.ConnectErrorCode.ON_APP_STOP)
            && mNeedConnectDevice != null) {
            LogUtil.info(TAG, "IGN OFF Call cancelDeviceConnection when wireless connecting");
            cancelDeviceConnection(targetDevice);
            return 0;
        }
        if (targetDevice != null
            && (targetDevice.getStatus() != DeviceMirrorConst.DeviceMirrorStatus
                .LINK_STATUS_ACTIVATING.ordinal()
            && targetDevice.getStatus() != DeviceMirrorConst.DeviceMirrorStatus
                .LINK_STATUS_ACTIVATED.ordinal()
            && targetDevice.getStatus() != DeviceMirrorConst.DeviceMirrorStatus
                .LINK_STATUS_AAP_FRX.ordinal())) {
            if (mServiceHmiCallback != null) {
                mServiceHmiCallback.onStatusChanged(targetDevice,
                    DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATED,
                    DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
            }
            return 0;
        } else if (targetDevice == null) {
            if (mServiceHmiCallback != null) {
                mServiceHmiCallback.onStatusChanged(targetDevice,
                    DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATED,
                    DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
            }
            return 0;
        }

        linkDevice.setPortNo(targetDevice.getPortNo());
        int state = 0;
        mIsNeedConnectWirelessDevice = false;
        if (phoneController != null) {
            if (phoneController instanceof CarPlayWireController
                    || phoneController instanceof AapWireController
                    || phoneController instanceof ClAndroidWireController
                    || phoneController instanceof CliPhoneWireController) {
                List<DeviceMirrorDevice> currList = getCurrConnectedDevice();
                if (currList != null && !currList.isEmpty()) {
                    LogUtil.info(TAG, "request to disconnect, mark to reset usb");
                    mResetUsbDevice = linkDevice;
                    mIsResetVbusFlg = true;
                }
            }
            state = phoneController.disConnect(linkDevice, connectErrorCode);
            if (phoneController instanceof IpodWireController) {
                LogUtil.info(TAG, "IpodWireController disconnect status upload");
                mSwitchSameDevice = linkDevice.getUsbDevice();
                onCallbackStatusChanged(linkDevice,
                        DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATED, null);
            }
        }
        return state;
    }

    private void sendMessage(Message message) {
        if (mHander != null && message != null) {
            mHander.sendMessage(message);
        }
    }

    private void sendEmptyMessage(int what) {
        if (mHander != null) {
            mHander.sendEmptyMessage(what);
        }
    }

    private void sendEmptyMessageDelayed(int what, long delayTime) {
        if (mHander != null) {
            mHander.sendEmptyMessageDelayed(what, delayTime);
        }
    }

    private void sendMessageDelayed(Message message, long delayTime) {
        if (mHander != null && message != null) {
            mHander.sendMessageDelayed(message, delayTime);
        }
    }

    /**
     * Remove mHandler message.
     *
     * @param what message id.
     */
    public void removeMessage(int what) {
        LogUtil.info(TAG,"removeMessage what:" + what);
        if (mHander != null) {
            if (mHander.hasMessages(what)) {
                mHander.removeMessages(what);
            }
        }
    }

    private void onReceiveMessage(Message message) {
        if (message != null) {
            int what = message.what;
            if (what == Const.MESSAGE_CONNECT_DEIVCE_TIMEOUT) {
                if (message.obj != null) {
                    DeviceMirrorDevice device = (DeviceMirrorDevice)message.obj;
                    if (device.getCurrentMode()
                        == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
                        disConnect(device, StatusConst.ConnectErrorCode.INVALID_CODE);
                    } else {
                        disConnect(device, StatusConst.ConnectErrorCode.WIRE_CONNECT_TIMEOUT);
                    }
                    //Reset usb in Aap mode,CarPlay need not reset usb.
                    if (device != null && device.getCurrentMode() == DeviceMirrorConst
                            .DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
                        requestActionToCms(device,
                            device.getCurrentMode(), SWITCH_MODE_RESET_USB);
                    }
                }
            } else if (what == Const.MESSAGE_CONNECT_WIRELESS_DEIVCE_TIMEOUT) {
                if (message.obj != null) {
                    DeviceMirrorDevice device = (DeviceMirrorDevice)message.obj;
                    RfCommController.getInstance().connectTimeOut();
                    if (device.getCurrentMode()
                        == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {

                        boolean needResetWifiAp = false;
                        if ((mCarPlayManager != null) && mCarPlayManager.checkCpSessionFailed()) {
                            needResetWifiAp = true;
                        }

                        disConnect(device, StatusConst.ConnectErrorCode.INVALID_CODE);

                        if (needResetWifiAp) {
                            LogUtil.info(TAG, "Reset wifi ap after wireless cp failed");
                            mConnectionManagementServiceManager.stopWifiAp();
                            SystemClock.sleep(WAIT_TIME_BEFORE_RESTART_WIFI_AP);
                            setupWifiApForce(device);
                        }

                        onCallbackStatusChanged(device,
                                DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_ERROR,null);
                    } else {
                        disConnect(device, StatusConst.ConnectErrorCode.INVALID_CODE);
                        onCallbackStatusChanged(device,
                            DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_ERROR,null);
                    }
                    removeMessage(Const.MESSAGE_RECONNECT_HFP_TIMEOUT_RFCOMM_NOTCONNECT);
                }
            } else if (what == Const.MESSAGE_REMOVE_POPUP) {
                int popupId = message.arg1;
                removePopupWindow(popupId);
                LogUtil.info(TAG,"Connected delay remove popup.");
            } else if (what == Const.MESSAGE_RECONNECT_HFP_TIMEOUT_RFCOMM_NOTCONNECT) {
                mIsNeedConnectWirelessDevice = false;
                if (message.obj != null) {
                    DeviceMirrorDevice device = (DeviceMirrorDevice)message.obj;
                    onCallbackStatusChanged(device,DeviceMirrorConst.DeviceMirrorStatus
                            .LINK_STATUS_CONNECT_ERROR,null);
                    LogUtil.info(TAG,"Rfcomm connect timeout Skip call disconnect.");
                    removeMessage(Const.MESSAGE_CONNECT_WIRELESS_DEIVCE_TIMEOUT);
                }
            } else if (what == Const.MESSAGE_SHOW_POPUP) {
                if (message.obj != null) {
                    DeviceMirrorDevice device = (DeviceMirrorDevice)message.obj;
                    showLoadingPopup(device);
                }
            } else if (what == Const.MESSAGE_CANCEL_CL_CONNECTING_POPUP) {
                LogUtil.info(TAG,"Remove REMOVE_POPUP and CANCEL_CL_CONNECTING_POPUP.");
                removeMessage(Const.MESSAGE_REMOVE_POPUP);
                removeMessage(Const.MESSAGE_CANCEL_CL_CONNECTING_POPUP);
                cancelPopup(PopupWindowType.CL_CONNECTING);
            } else if (what == Const.MESSAGE_CL_SET_PROGRESS_BAR) {
                int progress = message.arg1;
                PopupWindowManager.getInstance().setProgressBar(progress);
            } else if (what == Const.MESSAGE_REQUEST_IPC_SERVICE) {
                requestIpcBinder();
            } else if (what == Const.MESSAGE_REQUEST_IMS_SERVICE) {
                requestImsBinder();
            } else if (what == Const.MESSAGE_REQUEST_DMS_SERVICE) {
                requestIdmsBinder();
            } else if (what == Const.MESSAGE_REQUEST_PHONE_SERVICE) {
                requestPhoneServiceBinder();
            } else if (what == Const.MESSAGE_REQUEST_SYSTEMSETTING_SERVICE) {
                requestSystemSettingServiceBinder();
            } else if (what == Const.MESSAGE_DELAY_SHOW_LOADING_POPUP) {
                if (message.obj != null) {
                    DeviceMirrorDevice device = (DeviceMirrorDevice)message.obj;
                    LogUtil.info(TAG,"Delay show loading popup.");
                    removePopupWindow(mPopupId);
                    mPopupId = showPopupWindow(device);
                    mLoadingPopupId = mPopupId;
                    LogUtil.info(TAG,"showLoadingPopup mLoadingPopupId:"
                        + mLoadingPopupId + " mPopupId:" + mPopupId);
                }
            } else if (what == Const.MESSAGE_CONNECT_IPOD_TIMEOUT) {
                if (message.obj != null) {
                    DeviceMirrorDevice device = (DeviceMirrorDevice)message.obj;
                    LogUtil.info(TAG,"ipod connect timeout need disconnect.");
                    if (mIpodWireController != null) {
                        mIpodWireController.disConnect(device, StatusConst.ConnectErrorCode.INVALID_CODE);
                    }
                    device.setLinkType(DeviceMirrorConst.DeviceMirrorType
                            .DEVICE_MIRROR_TYPE_WIRE.ordinal());
                    device.setStatus(DeviceMirrorConst.DeviceMirrorStatus
                        .LINK_STATUS_CONNECT_FAILED.ordinal());
                    onCallbackStatusChanged(device, DeviceMirrorConst.DeviceMirrorStatus
                        .LINK_STATUS_CONNECT_FAILED, null);
                }
            } else if (what == Const.MESSAGE_REQUEST_MEDIA_SERVICE) {
                // LogUtil.info(TAG, "Retry to bind media service.");
                requestMediaBinder();
            } else if (what == Const.MESSAGE_REQUEST_SHOW_CP_FRX) {
                LogUtil.info(TAG, "Show CP FRX popup mCpInDelayShowFrx:" + mCpInDelayShowFrx);
                removeMessage(Const.MESSAGE_DELAY_SHOW_LOADING_POPUP);
                mCpInDelayShowFrx = false;
                // Fix bug CACDF-61439, Do not showCpFrxPopup if Rfcomm is not active
                // For example, when the phone is out of range after BT pairing before connect CP
                if ((mCarPlayManager != null) && !(mCarPlayManager.checkCpRfcommActive())) {
                    ResourceManager.getInstance().showCpFrxPopup();
                }
            } else if (what == Const.MESSAGE_RETRY_GET_VEHICLE_MODE) {
                LogUtil.info(TAG, "Try to get available vehicle mode again");
                initDeviceModeInfo();
            } else if (what == Const.MESSAGE_IPC_PHONE_REPETITION_CHANGED) {
                // parameter:true will not be used actually.
                mCarPlayManager.onIpcPhoneRepetitionChanged(true);
            } else if (what == Const.MESSAGE_SEND_IPC_CLEAR_AUDIO) {
                // use special api to avoid mVehicleSetupAudioRepetition check.
                notifyClearAudio();
            } else if (what == Const.MESSAGE_SEND_IPC_CLEAR_PHONE) {
                // true meaning mVehicleSetupPhoneRepetition will not be checked.
                notifyPhoneStatus(IpcManagerConstants.PhoneInfoCode.CLEAR_PHONE,
                    "", null, null, true);
            } else if (what == Const.MESSAGE_SEND_IPC_CLEAR_NAVI) {
                notifyNavigationTurnByTurn(
                    IpcManagerConstants.NavigationInfoCode.CLEAR_NAVIGATION,
                    null,null);
            } else if (what == Const.MESSAGE_ADD_APPLICATION_ICON) {
                addApplictionSupportIcon();
            } else if (what == Const.MESSAGE_SEND_DM_OOB_START) {
                LogUtil.info(TAG, "notify Start Oob Pairing to DM,deviceId : " + message.arg1);
                if (mIDeviceManagerService != null) {
                    try {
                        mIDeviceManagerService.startOobPairing(mIStartOobPairingCallback, message.arg1);
                    } catch (Exception ex) {
                        LogUtil.info(TAG, "notifyStartOobPairing fail");
                    }
                } else {
                    LogUtil.info(TAG, "mIdmsService is null");
                }
            } else if (what == Const.MESSAGE_SETUP_WIFI_AP) {
                LogUtil.info(TAG, "notify setup WiFiAP to CMS");
                if (message.obj != null) {
                    DeviceMirrorDevice device = (DeviceMirrorDevice)message.obj;
                    LogUtil.info(TAG, "notify setup WiFiAP to CMS, device: " + device);
                    setupWifiApForce(device);
                }
            } else if (what == Const.MESSAGE_REQUEST_IPC_FEASURESET) {
                requestFeatureSetServiceBinder();
            } else if (what == Const.MESSAGE_WAIT_IPC_START) {
                LogUtil.info(TAG, "notifyAudioStatusStartup message.arg1 :" + message.arg1);
                notifyAudioStatusStartup(message.arg1);
            }
        }
    }

    /**
     * Find the bluetooth device.
     *
     * @param bluetoothDeviceList The bluetooth device list were founded.
     */
    public void onBluetoothDeviceFound(List<BluetoothDevice> bluetoothDeviceList) {
        if (mDeviceManager != null) {
            mDeviceManager.onBluetoothDeviceFound(bluetoothDeviceList);
        }
    }

    /**
     * This method is used to request iap authentication.
     *
     * @param linkDevice link device
     */
    public boolean requestSetupIapAuthenticate(DeviceMirrorDevice linkDevice,
        boolean isAutoReConnect) {
        // There are two calls to this method.
        // 1. Wifi connection directly requests the establishment of iap authentication.
        // 2. When the USB connection needs to wait for the switch mode, then perform the iap
        // authentication.
        if (linkDevice != null) {
            LogUtil.info(TAG, "requestSetupIapAuthenticate linkDevice : "
                + linkDevice.toString());
            if (linkDevice.isWireLessLink()) {
                LogUtil.info(TAG, "requestSetupIapAuthenticate mCpInDelayShowFrx:"
                    + mCpInDelayShowFrx);
                if (mCpInDelayShowFrx) {
                    removeMessage(Const.MESSAGE_REQUEST_SHOW_CP_FRX);
                    sendEmptyMessageDelayed(Const.MESSAGE_REQUEST_SHOW_CP_FRX,
                        Const.TIME_DELAY_SHOW_CP_FRX_POPUP);
                }
                BluetoothSocket bluetoothSocket = RfCommController.getInstance()
                        .getCarPlayBluetoothSocket(linkDevice.getBluetoothDevice(),
                        isAutoReConnect);
                if (cancelCheck()) {
                    LogUtil.info(TAG, "requestSetupIapAuthenticate cancel ");
                    onCallbackStatusChanged(mCancelDevice, DeviceMirrorConst.DeviceMirrorStatus
                        .LINK_STATUS_DEACTIVATED , null);
                    removeMessage(Const.MESSAGE_CONNECT_WIRELESS_DEIVCE_TIMEOUT);
                    if (bluetoothSocket != null) {
                        try {
                            LogUtil.info(TAG, "Close CP RFCOMM socket due to cancel connection");
                            bluetoothSocket.close();
                        } catch (IOException ex) {
                            LogUtil.info(TAG, "Close CP RFCOMM socket Exception");
                            ex.printStackTrace();
                        }
                    }
                    mCancelDevice = null;
                    return false;
                }
                //CACAQ-4835
                LogUtil.info(TAG,"requestSetupIapAuthenticate btSocket:" + (bluetoothSocket == null));
                if (bluetoothSocket == null) {
                    LogUtil.info(TAG,"requestSetupIapAuthenticate bluetoothSocket is null");
                    return false;
                } else {
                    mCarPlayManager.updateWirelessSocket(bluetoothSocket);
                }
                //add 20190213 Show loading popup in autoconnect mode when rfcomm connected.
                LogUtil.info(TAG,"requestSetupIapAuthenticate autoConnected:"
                        + linkDevice.isAutoConnect() + "," + (bluetoothSocket == null));
                if (!linkDevice.isAutoConnect() && bluetoothSocket != null) {
                    LogUtil.info(TAG, "requestSetupIapAuthenticate show loading popup");
                    showLoadingPopup(linkDevice);
                }
            }


            IapDeviceConfig iapDeviceConfig = new IapDeviceConfig();

            if (mLinkController != null) {
                mLinkController.getVehicleDataConfig(iapDeviceConfig);
            }
            String serialNum = "";
            int port = -1;
            int hubPort = -1;
            if (linkDevice != null) {
                if (linkDevice.getUsbDevice() != null) {
                    DeviceMirrorDevice curDevice = mCarPlayManager.getCurLinkDevice();
                    if (curDevice != null && curDevice.isWireLessLink()) {
                        LogUtil.info(TAG, "same device linked");
                        iapDeviceConfig.setWirelessCarPlayActive(1);
                    } else {
                        LogUtil.info(TAG, "same device is not linked");
                        iapDeviceConfig.setWirelessCarPlayActive(0);
                    }
                    serialNum =  linkDevice.getUsbDevice().getSerialNumber();
                } else if (linkDevice.getBluetoothDevice() != null) {
                    serialNum =  linkDevice.getBluetoothDevice().getAddress();
                    serialNum = serialNum.replace(":", "");
                }
                // wire cp's port no just use usbPortNo
                String portStr = ModeController.getInstance(mContext).confirmUsbPort(linkDevice);
                LogUtil.debug(TAG, "ModeController confirmUsbPort port = " + portStr);
                try {
                    port = Integer.parseInt(portStr);
                } catch (NumberFormatException ex) {
                    ex.printStackTrace();
                }
                hubPort = linkDevice.getPortNo();
            }
            int connectmode = 1;
            iapDeviceConfig.setAccessoryName("Uconnect");
            iapDeviceConfig.setSerialNumber(serialNum);
            iapDeviceConfig.setConnectMode(connectmode);
            iapDeviceConfig.setIapPortNum(port);
            iapDeviceConfig.setHubPortNum(hubPort);

            if (linkDevice.getCurrentMode()
                == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
                // add eap info for CarLife begin
                final ArrayList<IapDeviceConfig.EapInfo> eapInfolist = new ArrayList<IapDeviceConfig.EapInfo>();
                IapDeviceConfig.EapInfo eapInfo = iapDeviceConfig.new EapInfo();
                eapInfo.mEapId = 0x00;
                eapInfo.mNativeTransportId = 0x00; // only set for "EAP over native transport"
                eapInfo.mEapMatchAction = 0x01; // NO ACTION
                eapInfo.mEapName = "com.baidu.CarLifeVehicleProtocol";
                eapInfo.mIsIap2ForNative = 1; // EAP over iAP2
                eapInfo.mSupportCarPlay = 0; // match with an app that supports CarPlay

                eapInfolist.add(eapInfo);
                iapDeviceConfig.setEapInfoList(eapInfolist);
                iapDeviceConfig.setEapInfoNum(1);
                LogUtil.info(TAG, "add eap info LinkController.java");
                // add eap info for CarLife end
            } else if (linkDevice.getCurrentMode()
                == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
                boolean isSupportEap = VehicleDataProvider.getInstance(mContext).checkIsSupportEap();
                if (isSupportEap && (iapDeviceConfig.getWirelessCarPlayActive() == 0)) {
                    LogUtil.info(TAG, "add eap info for wired cp");
                    final ArrayList<IapDeviceConfig.EapInfo> eapInfolist = new ArrayList<IapDeviceConfig.EapInfo>();
                    IapDeviceConfig.EapInfo eapInfo = iapDeviceConfig.new EapInfo();
                    eapInfo.mEapId = 0x00;
                    eapInfo.mNativeTransportId = 0x00; // only set for "EAP over native transport"
                    eapInfo.mEapMatchAction = 0x00; // NO ACTION
                    // CACDF-94969, changed Eapname from com.fcagroup.us.uconnect to com.fcagroup.us.nguaa
                    // com.fcagroup.us.uconnect is for AndroidAuto, com.fcagroup.us.nguaa is for Carplay
                    eapInfo.mEapName = "com.fcagroup.us.nguaa";
                    eapInfo.mIsIap2ForNative = 0; // EAP over iAP2
                    eapInfo.mSupportCarPlay = 1; // match with an app that supports CarPlay

                    eapInfolist.add(eapInfo);
                    iapDeviceConfig.setEapInfoList(eapInfolist);
                    iapDeviceConfig.setEapInfoNum(1);
                }
            }

            iapDeviceConfig.setDeviceId(port);
            if (linkDevice.isWireLink()) {
                LogUtil.info(TAG, "setDeviceNode mDeviceNode" + mDeviceNode);
                iapDeviceConfig.setDeviceNode(mDeviceNode);

                if (linkDevice.isCarPlayMode()) {
                    iapDeviceConfig.setTransportMode(IpodIapConst.TransportMode.TRANSPORT_MODE_USB_CP);
                } else if (linkDevice.isCarLifeMode()) {
                    iapDeviceConfig.setTransportMode(IpodIapConst.TransportMode.TRANSPORT_MODE_USB_CL);
                }
            } else if (linkDevice.isWireLessLink()) {
                String devnode = "/dev/bluetooth";
                iapDeviceConfig.setDeviceNode(devnode);
                iapDeviceConfig.setTransportMode(IpodIapConst.TransportMode.TRANSPORT_MODE_BT);
            }

            BluetoothOobInfo oob = null;
            if (mConnectionManagementServiceManager != null) {
                oob = mConnectionManagementServiceManager.getBluetoothOobInfo();
            }
            if (oob != null) {
                iapDeviceConfig.setBtMacAddress(oob.getMacAddress());
            } else {
                LogUtil.info(TAG, "Cannot get BluetoothOobInfo!");
            }
            int handle = mIapController.iap_init(iapDeviceConfig);
            linkDevice.setDeviceHandle(handle);
            // CACDF-61186 iap over bt may started during carlife connected
            // add connect mode check for the following update.
            if ((mCarLifeManager != null)
                && (linkDevice.getCurrentMode()
                == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber())) {
                mCarLifeManager.setDeviceHandle(handle);
            }
            if (linkDevice.isWireLink()) {
                if (linkDevice.isCarPlayMode()) {
                    // CACDF-53979 deinit calling missing in previous wired cp connection.
                    // Add extra deinit for previous connection.
                    // Call init again after 1s.
                    int preWiredCpHandle = mCarPlayManager
                        .getInitHandle(IpodIapConst.TransportMode.TRANSPORT_MODE_USB_CP);
                    LogUtil.info(TAG, "wirelink handle: " + handle + " pre handle"
                        + preWiredCpHandle);
                    if (preWiredCpHandle == handle) {
                        mIapController.iap_deinit(preWiredCpHandle);

                        // sleep 1s.
                        SystemClock.sleep(WAIT_IAP_DEINIT_SLEEP_1000);

                        handle = mIapController.iap_init(iapDeviceConfig);
                        linkDevice.setDeviceHandle(handle);
                    }

                    mCarPlayManager.setUsbInitHandle(handle);
                }
            } else if (linkDevice.isWireLessLink()) {
                if (linkDevice.isCarPlayMode()) {
                    // same with iap over usb process.
                    int preWirelessCpHandle = mCarPlayManager
                        .getInitHandle(IpodIapConst.TransportMode.TRANSPORT_MODE_BT);
                    LogUtil.info(TAG, "wirelesslink handle: " + handle + " pre handle"
                        + preWirelessCpHandle);
                    if (preWirelessCpHandle == handle) {
                        mIapController.iap_deinit(preWirelessCpHandle);

                        // sleep 1s.
                        SystemClock.sleep(WAIT_IAP_DEINIT_SLEEP_1000);

                        handle = mIapController.iap_init(iapDeviceConfig);
                        linkDevice.setDeviceHandle(handle);
                    }
                }
            }
            updateDeviceStatus(linkDevice,null,null);
        }

        return true;
    }

    private boolean isIpodCallback(Message msg) {
        boolean isIpodDevice = false;
        if (msg != null) {
            Bundle bundle = msg.getData();
            if (bundle != null) {
                int deviceHandle = bundle.getInt(IpodIapConst.IAPDEVICE);
                LogUtil.info(TAG,"isIpodCallback deviceHandle:" + deviceHandle);
                DeviceMirrorDevice device = getDeviceByHandle(deviceHandle);
                LogUtil.info(TAG,"isIpodCallback device:" + device);
                if (device != null) {
                    int mode = device.getCurrentMode() ;
                    LogUtil.info(TAG,"isIpodCallback mode:" + mode);
                    if (mode == DeviceMirrorConst.DeviceMirrorMode
                            .DEVICE_MIRROR_MODE_IPOD.toNumber()) {
                        isIpodDevice = true;
                    }
                }

            }
        }
        return isIpodDevice;

    }

    private boolean isCarPlayCallback(Message msg) {
        boolean isCarPlayDevice = false;
        if (msg != null) {
            Bundle bundle = msg.getData();
            if (bundle != null) {
                int deviceHandle = bundle.getInt(IpodIapConst.IAPDEVICE);
                LogUtil.info(TAG,"isCarPlayCallback deviceHandle:" + deviceHandle);
                DeviceMirrorDevice device = getDeviceByHandle(deviceHandle);
                LogUtil.info(TAG,"isCarPlayCallback device:" + device);
                if (device != null) {
                    int mode = device.getCurrentMode() ;
                    LogUtil.info(TAG,"isCarPlayCallback mode:" + mode);
                    if (isCarPlayMode(mode)) {
                        isCarPlayDevice = true;
                    }
                }
            }
        }
        return isCarPlayDevice;
    }

    private boolean isCarLifeCallback(Message msg) {
        boolean isCarLifeDevice = false;
        if (msg != null) {
            Bundle bundle = msg.getData();
            if (bundle != null) {
                int deviceHandle = bundle.getInt(IpodIapConst.IAPDEVICE);
                LogUtil.info(TAG,"isCarLifeCallback deviceHandle:" + deviceHandle);
                DeviceMirrorDevice device = getDeviceByHandle(deviceHandle);
                LogUtil.info(TAG,"isCarLifeCallback device:" + device);
                if (device != null) {
                    int mode = device.getCurrentMode() ;
                    LogUtil.info(TAG,"isCarLifeCallback mode:" + mode);
                    if (isCarLifeMode(mode)) {
                        isCarLifeDevice = true;
                    }
                }
            }
        }
        return isCarLifeDevice;
    }

    private DeviceMirrorDevice getDeviceByHandle(int deviceHandle) {
        DeviceMirrorDevice deviceMirrorDevice = null;
        if (mDeviceManager != null) {
            ConcurrentHashMap<DeviceMirrorDevice, DeviceStatus> deviceList = mDeviceManager
                    .getDeviceStatusList();
            if (deviceList != null && !deviceList.isEmpty()) {
                Iterator<DeviceMirrorDevice> iterator = deviceList.keySet().iterator();
                while (iterator.hasNext()) {
                    DeviceMirrorDevice device = iterator.next();
                    if (device != null) {
                        int handle = device.getDeviceHandle();
                        LogUtil.info(TAG, "deviceHandle :" + deviceHandle + " handle:" + handle);
                        if (handle == deviceHandle) {
                            deviceMirrorDevice = device;
                            break;
                        }
                    }
                }
            }
        }
        return deviceMirrorDevice;
    }

    private IapListener mIapListener = new IapListener() {
        @Override
        public int onIapEvent(int mode, Object data) {
            Message msg = ((Message) data);
            if (msg.what == IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_INIT_STATUS) {
                LogUtil.info(TAG,"onIapEvent IAP_INFO_TYPE_INIT_STATUS");
                callbackCarPlayIapAuthStatus(msg);
                callbackCarLifeIapAuthStatus(msg);
                callbackIpodConnectStatus(mode, msg);
            } else if (msg.what == IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_DEINIT_STATUS) {
                LogUtil.info(TAG,"onIapEvent IAP_INFO_TYPE_DEINIT_STATUS");
                callbackCarPlayIapAuthStatus(msg);
                callbackCarLifeIapAuthStatus(msg);
                callbackIpodConnectStatus(mode, msg);
            }

            return 0;
        }
    };

    private void callbackCarPlayIapAuthStatus(Message msg) {
        if (!isCarPlayCallback(msg)) {
            LogUtil.info(TAG,"callbackCarPlayIapAuthStatus is not CarPlay.");
            return;
        }

        if (msg != null) {
            Bundle bundle = msg.getData();
            if (bundle != null) {
                if ((int)bundle.getLong(IpodIapConst.IAPDATA1) == IpodIapConst.IapInitStatus.IAP_INIT_OK) {
                    if (mServiceHmiCallback != null) {
                        DeviceMirrorDevice device = getCurrentDevice();
                        mServiceHmiCallback.notifyShowToast(device, "iAP2 Session Complete");
                    }
                }
                int deviceHandle = bundle.getInt(IpodIapConst.IAPDEVICE);
                LogUtil.info(TAG,"callbackCarPlayIapAuthStatus deviceHandle:" + deviceHandle);
                int transportMode = mIapController.getTransportModeByHandle(deviceHandle);
                LogUtil.info(TAG,"callbackCarPlayIapAuthStatus transportMode:" + transportMode);
                if (mCarPlayManager != null) {
                    if (mCancelDevice != null && mCancelDevice.isWireLessLink()) {
                        if (cancelCheck()) {
                            onCallbackStatusChanged(mCancelDevice, DeviceMirrorConst.DeviceMirrorStatus
                                .LINK_STATUS_DEACTIVATED , null);
                            LogUtil.info(TAG,"callbackCarPlayIapAuthStatus connection need cancel");
                            mCarPlayManager.notifyIap2Result(transportMode,  msg.what,
                                IpodIapConst.IapInitStatus.IAP_INIT_FAILED);
                            removeMessage(Const.MESSAGE_CONNECT_WIRELESS_DEIVCE_TIMEOUT);
                            mCancelDevice = null;
                            return;
                        } else {
                            mCarPlayManager.notifyIap2Result(transportMode, msg.what,
                                (int)bundle.getLong(IpodIapConst.IAPDATA1));
                        }
                    } else {
                        mCarPlayManager.notifyIap2Result(transportMode, msg.what,
                            (int)bundle.getLong(IpodIapConst.IAPDATA1));
                    }
                }
            }
        }
    }

    private void callbackCarLifeIapAuthStatus(Message msg) {
        if (!isCarLifeCallback(msg)) {
            LogUtil.info(TAG, "callbackCarLifeIapAuthStatus is not CarLife.");
            //TODO
            return;
        }

        if (msg != null) {
            Bundle bundle = msg.getData();
            if (bundle != null) {
                int deviceHandle = bundle.getInt(IpodIapConst.IAPDEVICE);
                LogUtil.info(TAG, "callbackCarLifeIapAuthStatus deviceHandle:" + deviceHandle);
                int transportMode = mIapController.getTransportModeByHandle(deviceHandle);
                LogUtil.info(TAG, "callbackCarLifeIapAuthStatus transportMode:" + transportMode);

                if (mCarLifeManager != null) {
                    mCarLifeManager.setDeviceHandle(deviceHandle);
                    mCarLifeManager.notifyIap2Result(transportMode, msg.what,
                            (int) bundle.getLong(IpodIapConst.IAPDATA1));
                }
            }
        }
    }

    private void callbackIpodConnectStatus(int mode, Message msg) {
        if (!isIpodCallback(msg)) {
            LogUtil.info(TAG,"callbackIpodConnectStatus is not iPod.");
            return;
        }

        if (mIpodWireController != null) {
            Bundle bundle = msg.getData();
            int devHandle = bundle.getInt(IpodIapConst.IAPDEVHANDLE);
            LogUtil.info(TAG, "callbackIpodConnectStatus devHandle : " + devHandle);
            DeviceMirrorDevice device = mIpodWireController.getCuriPodViaHandle(devHandle);
            if (device != null) {
                long res = bundle.getLong(IpodIapConst.IAPDATA1);
                DeviceMirrorConst.DeviceMirrorStatus status = null;
                if (msg.what == IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_INIT_STATUS) {
                    LogUtil.info(TAG, "callbackIpodConnectStatus iPod init status, remove timeout");
                    removeMessage(Const.MESSAGE_CONNECT_IPOD_TIMEOUT);
                    if (res == IpodIapConst.IpodConnectStatus.CONNECTED
                            || res == IpodIapConst.IpodConnectStatus.CONNECTED_DB_EMPTY) {
                        status = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATED;
                        LogUtil.info(TAG, "The iPod is connected success!");
                    } else {
                        status = DeviceMirrorConst.DeviceMirrorStatus
                                .LINK_STATUS_CONNECT_FAILED;
                        new Thread() {
                            public void run() {
                                LogUtil.info(TAG, "iPod iAPInit failed, disconnect in a thread");
                                mIpodWireController.disConnect(device, StatusConst.ConnectErrorCode.INVALID_CODE);
                            }
                        }.start();
                        LogUtil.info(TAG, "The iPod is connected fail!");
                    }
                } else if (msg.what == IpodIapConst.IpodIapNotifyInfoType
                            .IAP_INFO_TYPE_DEINIT_STATUS) {
                    LogUtil.info(TAG, "The iPod is disconnected");
                }
                if (status != null) {
                    device.setLinkType(DeviceMirrorConst.DeviceMirrorType
                            .DEVICE_MIRROR_TYPE_WIRE.ordinal());
                    device.setStatus(status.ordinal());
                    onCallbackStatusChanged(device, status, null);
                }
                if (mIapController != null && msg.what != IpodIapConst.IpodIapNotifyInfoType
                        .IAP_INFO_TYPE_DEINIT_STATUS) {
                    int id = mIpodWireController.getIpodAudioCardId(device.getUsbDevice().getDeviceName());
                    LogUtil.info(TAG, "callbackIpodConnectStatus audioCardId : " + id);
                    msg.arg1 = id;
                    IpodDevice ipodDevice = createiPodDevice(device);
                    mIapController.setIapConnectStatus(mode, msg, ipodDevice);
                }
            }
        }
    }

    /**
     * Ipod connect fail callback.
     *
     * @param device
     *            ipod device.
     */
    public void onIpodConnectFail(DeviceMirrorDevice device) {
        if (device != null) {
            LogUtil.info(TAG, "onIpodConnectFail : " + device.toString());
            if (mIapController != null) {
                int id = mIpodWireController.getIpodAudioCardId(device.getUsbDevice().getDeviceName());
                LogUtil.info(TAG, "onIpodConnectFail audioCardId : " + id);
                int deviceHandle = device.getDeviceHandle();
                Message msg = Message.obtain();
                msg.what = IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_DEINIT_STATUS;
                Bundle bundle = new Bundle();
                bundle.putLong(IpodIapConst.IAPDATA1, IpodIapConst.IpodConnectStatus.CONNECT_FAIL);
                bundle.putInt(IpodIapConst.IAPDEVICE, deviceHandle);
                msg.setData(bundle);
                msg.arg1 = id;
                IpodDevice ipodDevice = createiPodDevice(device);
                mIapController.setIapConnectStatus(IpodIapConst.IPODMODE, msg, ipodDevice);
            }
            removeMessage(Const.MESSAGE_CONNECT_IPOD_TIMEOUT);
            DeviceMirrorConst.DeviceMirrorStatus status = DeviceMirrorConst.DeviceMirrorStatus
                    .LINK_STATUS_CONNECT_FAILED;
            device.setLinkType(DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE
                    .ordinal());
            device.setStatus(status.ordinal());
            onCallbackStatusChanged(device, status, null);
        }
    }

    /**
     * Ipod disconnected callback.
     *
     * @param device
     *            ipod device.
     */
    public void onIpodDisconnected(DeviceMirrorDevice device) {
        if (device != null) {
            LogUtil.info(TAG, "onIpodDisconnected : " + device.toString());
            if (mIapController != null && mIpodWireController != null) {
                int id = mIpodWireController.getIpodAudioCardId(device.getUsbDevice().getDeviceName());
                DeviceMirrorDevice curIpodDevice = mIpodWireController.getCurIpodDevice(
                    device.getUsbDevice().getSerialNumber());
                LogUtil.info(TAG, "onIpodDisconnected curIpodDevice : " + curIpodDevice);
                int deviceHandle = -1;
                if (curIpodDevice != null) {
                    deviceHandle = curIpodDevice.getDeviceHandle();
                } else {
                    deviceHandle = device.getDeviceHandle();
                }
                LogUtil.info(TAG, "onIpodDisconnected audioCardId : " + id
                    + "handle:" + deviceHandle);
                Message msg = Message.obtain();
                msg.what = IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_DEINIT_STATUS;
                Bundle bundle = new Bundle();
                bundle.putLong(IpodIapConst.IAPDATA1, 0);
                bundle.putInt(IpodIapConst.IAPDEVICE, deviceHandle);
                msg.setData(bundle);
                msg.arg1 = id;
                IpodDevice ipodDevice = createiPodDevice(device);
                mIapController.setIapConnectStatus(IpodIapConst.IPODMODE, msg, ipodDevice);
            }
            removeMessage(Const.MESSAGE_CONNECT_IPOD_TIMEOUT);
            DeviceMirrorConst.DeviceMirrorStatus status = DeviceMirrorConst.DeviceMirrorStatus
                    .LINK_STATUS_DEACTIVATED;
            device.setLinkType(DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE
                    .ordinal());
            device.setStatus(status.ordinal());
            onCallbackStatusChanged(device, status, null);
        }
    }

    private IpodDevice createiPodDevice(DeviceMirrorDevice device) {
        IpodDevice ipodDev = new IpodDevice();
        UsbDevice usbDevice = device.getUsbDevice();
        LogUtil.info(TAG, "usbDevice:" + usbDevice);
        ipodDev.setUsbDevice(usbDevice);
        if (mIpodWireController.isFrontUsb(usbDevice.getDeviceName())) {
            ipodDev.setUsbPort(IpodDevice.UsbPort.USB0);
            LogUtil.info(TAG, "createiPodDevice IpodDevice.UsbPort.USB0");
        } else {
            ipodDev.setUsbPort(IpodDevice.UsbPort.USB1);
            LogUtil.info(TAG, "createiPodDevice IpodDevice.UsbPort.USB1");
        }
        ipodDev.setPortNo(device.getPortNo());
        LogUtil.info(TAG, "createiPodDevice iPodDevice.PortNo:" + ipodDev.getPortNo());
        return ipodDev;
    }

    /**
     * This method is used to close iap authentication.
     *
     * @param linkDevice link device
     */
    public void requestCloseIapAuthenticate(DeviceMirrorDevice linkDevice) {
        if (linkDevice != null) {
            if (linkDevice.isWireLink()) {
                LogUtil.info(TAG, "requestCloseIapAuthenticate linkDevice : "
                    + linkDevice.toString() + " and is wirelink");
                mIapController.closeIapAuthenticate(linkDevice);
            } else {
                LogUtil.info(TAG, "requestCloseIapAuthenticate linkDevice : "
                    + linkDevice.toString() + " and is wirelesslink");
            }
        }
    }

    /**
     * Callback when the roleSwitch times out.
     *
     * @param linkDevice link device
     */
    public void onRoleSwitchTimeOut(DeviceMirrorDevice linkDevice) {
        // If the roleswitch times out, it prompts the user for a connection failure and stops
        // the connection.
        int currMode = linkDevice.getCurrentMode();
        if (currMode
             == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
            if (mCpWireController != null) {
                mCpWireController.onRoleSwitchTimeOut(linkDevice);
            }
        } else if (currMode
                    == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
            if (mCliPhoneWireController != null) {
                mCliPhoneWireController.onRoleSwitchTimeOut(linkDevice);
            }
        } else {
            LogUtil.info(TAG, "currMode is wrong in onRoleSwitchTimeOut " + currMode);
        }
        //CACDF-17680 Report wire cp connect failed.
        onCallbackStatusChanged(linkDevice,DeviceMirrorConst
                .DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED,null);
    }

    /**
     * After the roleSwitch is successful, the Apple device enumerates the calling methods of the
     * vehicle.
     *
     * @param linkDevice link device
     */
    public void onRoleSwitchEnd(DeviceMirrorDevice linkDevice) {
        LogUtil.info(TAG, "onRoleSwitchEnd means iPhone is attached again");
        mIsAppleAttached = true;
        if (mServiceHmiCallback != null && linkDevice != null && linkDevice.isCarPlayMode()) {
            mServiceHmiCallback.notifyShowToast(linkDevice, "Role Switch Complete");
        }
        requestSetupIapAuthenticate(linkDevice, false);
    }

    /**
     * The method of getting metadata from Android Auto or CarPlay.
     *
     * @return mediaMetadata metadata of Android Auto ,CarPlay.
     */
    public ProjectionMediaMetadata getMediaMetadata() {
        ProjectionMediaMetadata mediaMetadata = null;
        PhoneManager phoneManager = getCurrPhoneManager();
        if (phoneManager != null) {
            mediaMetadata = phoneManager.getMediaMetadata();
        }
        return mediaMetadata;
    }

    /**
     * Send MotionEvent to projection application.
     *
     * @param event send user operation to projection application.
     */
    public void screenTouchEvent(MotionEvent event) {
        if (UNITTEST) {
            //For Unit test only
            mScreenTouchEvent = true;
            return;
        }
        PhoneManager phoneManager = getCurrPhoneManager();
        if (phoneManager != null) {
            phoneManager.screenTouchEvent(event);
            // LogUtil.info(TAG, "hardKeyEvent event : " + event.getAction());
        } else {
            LogUtil.info(TAG, "screenTouchEvent has no phoneManager ! ");
        }
    }


    /**
     * Returns the current device which state is connecting,disconnecting or connected
     * and mode is not iPod.
     *
     * @return The current device.
     */
    public DeviceMirrorDevice getCurrentDevice() {
        DeviceMirrorDevice currentDevice = null ;
        List<DeviceMirrorDevice>  currDeviceList = null;
        if (mDeviceManager != null) {
            currDeviceList = mDeviceManager.getCurrDeviceList();
        }
        if (currDeviceList != null && !currDeviceList.isEmpty()) {
            for (DeviceMirrorDevice device:currDeviceList) {
                if (device != null) {
                    int currMode = device.getCurrentMode();
                    if (currMode == DeviceMirrorConst.DeviceMirrorMode
                            .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()
                            || currMode == DeviceMirrorConst
                            .DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber()
                            || currMode == DeviceMirrorConst
                            .DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
                        currentDevice = device;
                        break;
                    }
                }
            }
        }
        return currentDevice;
    }

    /**
     * Returns the phoneManager of current device.
     *
     * @return The phoneManager of current device.
     */
    private PhoneManager getCurrPhoneManager() {
        PhoneManager phoneManager = null ;
        DeviceMirrorDevice currDevice = getCurrentDevice();
        //LogUtil.info(TAG, "getCurrPhoneManager currDevice:" + currDevice);
        if (currDevice != null) {
            if (currDevice.isAapMode()) {
                phoneManager = mAndroidAutoManager;
            } else if (currDevice.isCarPlayMode()) {
                // LogUtil.info(TAG, "getCurrPhoneManager isCarPlayMode");
                phoneManager = mCarPlayManager;
            } else if (currDevice.isCarLifeMode()) {
                phoneManager = mCarLifeManager;
            }
        } else {
            LogUtil.info(TAG, "DeviceMirrorDevice is null");
        }
        return phoneManager;
    }

    /**
     * Return the connected DeviceMirrorDevice except iPod device.
     * @return The connected DeviceMirrorDevice except iPod device.
     */
    private DeviceMirrorDevice getConnectedDeviceExceptIpod() {
        DeviceMirrorDevice connectedDevice = null;
        List<DeviceMirrorDevice> connectedDeviceList = getCurrConnectedDevice();
        if (connectedDeviceList != null && !connectedDeviceList.isEmpty()) {
            for (DeviceMirrorDevice device:connectedDeviceList) {
                if (device != null) {
                    int currMode = device.getCurrentMode();
                    if (currMode == DeviceMirrorConst.DeviceMirrorMode
                            .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()
                            || currMode == DeviceMirrorConst
                            .DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
                        connectedDevice = device;
                        break;
                    }
                }
            }
        }
        return connectedDevice;
    }

    /**
     * Return the activited DeviceMirrorDevice except iPod device.
     * @return The activited DeviceMirrorDevice except iPod device.
     */
    private DeviceMirrorDevice getActivitedDeviceExceptIpod() {
        DeviceMirrorDevice connectedDevice = null;
        List<DeviceMirrorDevice> connectedDeviceList = null;
        if (mDeviceManager != null) {
            connectedDeviceList = mDeviceManager.getCurrActivitedLinkDevice();
        }
        if (connectedDeviceList != null && !connectedDeviceList.isEmpty()) {
            for (DeviceMirrorDevice device:connectedDeviceList) {
                if (device != null) {
                    int currMode = device.getCurrentMode();
                    if (currMode == DeviceMirrorConst.DeviceMirrorMode
                            .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()
                            || currMode == DeviceMirrorConst
                            .DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber()
                            || currMode == DeviceMirrorConst
                            .DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
                        connectedDevice = device;
                        break;
                    }
                }
            }
        }
        return connectedDevice;
    }

    /**
     * Return the Frx DeviceMirrorDevice for AndroidAuto.
     * @return The Frx DeviceMirrorDevice for AndroidAuto.
     */
    private DeviceMirrorDevice getFrxDevice() {
        DeviceMirrorDevice frxDevice = null;
        List<DeviceMirrorDevice> frxDeviceList = null;
        if (mDeviceManager != null) {
            frxDeviceList = mDeviceManager.getCurrFrxLinkDevice();
        }
        if (frxDeviceList != null && !frxDeviceList.isEmpty()) {
            for (DeviceMirrorDevice device: frxDeviceList) {
                if (device != null) {
                    int currMode = device.getCurrentMode();
                    if (currMode == DeviceMirrorConst.DeviceMirrorMode
                            .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()
                             || currMode == DeviceMirrorConst
                            .DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
                        frxDevice = device;
                        break;
                    }
                }
            }
        }
        return frxDevice;
    }

    /**
     * set surface when surface create.
     * @param surface [description]
     */
    public void carPlayInitSurface(Surface surface) {
        LogUtil.info(TAG, "carPlayInitSurface");
        PhoneManager phoneManager = getCurrPhoneManager();
        if (phoneManager != null) {
            phoneManager.carPlayInitSurface(surface);
        }
    }

    /**
     * notify when carplay surface destoryed.
     */
    public void notifySurfaceDestoryed() {
        boolean isProjectionActivity = ResourceManager.getInstance().isProjectionActivity();
        LogUtil.info(TAG, "notifySurfaceDestoryed isProjectionActivity:" + isProjectionActivity);
        if (!isProjectionActivity) {
            setCpAaCaretState(CARET_NONE, false);
        }
        PhoneManager phoneManager = getCurrPhoneManager();
        if (phoneManager != null) {
            phoneManager.notifySurfaceDestoryed();
        }
    }

    /**
     * Notify projection application to show view.
     *
     * @param surface use for showing the projection screen.
     * @param width   width of Surface.
     * @param height  height of Surface.
     */
    public void show(Surface surface, int width, int height) {
        if (UNITTEST) {
            //For Unit Test only
            mShow = true;
            return;
        }
        LogUtil.info(TAG, " Controller show " + surface + " width:" + width + " height:" + height);
        mIsRecFinishActivity = false;
        PhoneManager phoneManager = getCurrPhoneManager();
        if (phoneManager != null) {
            SurfaceData data = new SurfaceData();
            data.setSurface(surface);
            data.setWidth(width);
            data.setHeight(height);
            DeviceMirrorDevice currLinkDevice = getCurrentDevice();
            if (currLinkDevice == null) {
                LogUtil.info(TAG, "show currLinkDevice is null return");
                return;
            }
            LogUtil.info(TAG, "show currentMode:" + currLinkDevice.getCurrentMode());
            phoneManager.show(currLinkDevice, DeviceMirrorConst.ShowMode.SHOW_MODE_HOME, data);
            LogUtil.info(TAG, "Notify projection application to show view!");
        } else {
            LogUtil.info(TAG, "show has no phoneManager ! ");
        }
        removePopupWindow(mPopupId);
        /**
         * Set projection screen flag.
         */
        ResourceManager.getInstance().setShowingFlag(true);
        ResourceManager.getInstance().setLastVideoMode(false);
        LogUtil.info(TAG, "show mCaretState:" + mCaretState
            + " mCurrentCaretStatus:" + mCurrentCaretStatus);
        if (!mCaretState && mCurrentCaretStatus == CARET_NONE) {
            setCpAaCaretState(CARET_UP, true);
        }
    }

    /**
     * Notify projection application to hide view.
     */
    public void hide() {
        if (UNITTEST) {
            //For Unit Test only
            mHide = true;
            return;
        }
        DeviceMirrorDevice currLinkDevice = getCurrentDevice();
        if (currLinkDevice == null) {
            LogUtil.info(TAG, "hide currLinkDevice is null return");
            return;
        }
        PhoneManager phoneManager = getCurrPhoneManager();
        if (phoneManager != null) {
            phoneManager.hide(currLinkDevice);
        } else {
            LogUtil.info(TAG, "hide has no phoneManager ! ");
        }
        ResourceManager.getInstance().setShowingFlag(false);
        boolean isAaSendFinisBroadcast = false;
        if (currLinkDevice.isAapMode()
            && mAndroidAutoManager != null) {
            isAaSendFinisBroadcast = mAndroidAutoManager.getFinishBroadcastFlag();
        }
        LogUtil.info(TAG, "hide currentMode:" + currLinkDevice.getCurrentMode()
            + " isAaSendFinisBroadcast:" + isAaSendFinisBroadcast);
        /**
         * Set projection screen flag if LINK_STATUS_ACTIVATED.
         */
        if ((currLinkDevice.getStatus() == DeviceMirrorConst.DeviceMirrorStatus
                .LINK_STATUS_ACTIVATED.ordinal()
                || currLinkDevice.getStatus() == DeviceMirrorConst.DeviceMirrorStatus
                .LINK_STATUS_DEACTIVATING.ordinal())
                && isAaSendFinisBroadcast) {
            LogUtil.info(TAG, "hide during disconnecting, force set video mode to true");
            ResourceManager.getInstance().setLastVideoMode(true);
        } else {
            ResourceManager.getInstance().setLastVideoMode(false);
        }
    }

    /**
     * The method of set hardKeyEvent for Android Auto ,CarPlay.
     *
     * @param event KeyEvent object
     */
    public void hardKeyEvent(KeyEvent event) {
        PhoneManager phoneManager = getCurrPhoneManager();
        if (phoneManager != null) {
            phoneManager.hardKeyEvent(event);
            LogUtil.info(TAG, "hardKeyEvent event : " + event.getKeyCode());
        } else {
            LogUtil.info(TAG, "hardKeyEvent has no phoneManager ! ");
        }
    }

    /**
     * Returns the device list.
     *
     * @return The device list.
     */
    public List<DeviceMirrorDevice> getDeviceList() {
        if (UNITTEST) {
            //For Unit test only
            mGetDeviceList = true;
            return null;
        }
        if (mDeviceManager != null) {
            return mDeviceManager.getDeviceList();
        }
        return null;
    }

    /**
     * Returns the list of device status.
     *
     * @return The list of device status.
     */
    public ConcurrentHashMap getDeviceStatusList() {
        if (mDeviceManager != null) {
            return mDeviceManager.getDeviceStatusList();
        }
        return null;
    }


    /**
     * Returns the DeviceStatus object in mDeviceStatusList.
     *
     * @param linkDevice The remote device.
     * @return The DeviceStatus object.
     */
    public DeviceStatus getDeviceStatus(DeviceMirrorDevice linkDevice) {
        DeviceStatus deviceStatus = null;
        if (mDeviceManager != null) {
            deviceStatus = mDeviceManager.getDeviceStatus(linkDevice);
        }
        return deviceStatus;
    }

    /**
     * Update the DeviceStatus into mDeviceStatusList.
     *
     * @param linkDevice   The remote device.
     * @param deviceStatus The status of the remote device.
     */
    public void updateDeviceStatus(DeviceMirrorDevice linkDevice, DeviceStatus deviceStatus) {
        if (mDeviceManager != null) {
            mDeviceManager.updateDeviceStatus(linkDevice, deviceStatus);
        }
    }

    /**
     * Update the LinkStatus and AoaStatus into mDeviceStatusList.
     *
     * @param linkDevice The remote device.
     * @param linkStatus The LinkStatus of remote device.
     * @param aoaStatus  The AoaStatus of remote device.
     */
    public void updateDeviceStatus(DeviceMirrorDevice linkDevice, DeviceMirrorConst
            .DeviceMirrorStatus linkStatus, StatusConst.AoaStatus aoaStatus) {

        if (mDeviceManager != null) {
            if (linkStatus == null) {
                linkStatus = mDeviceManager.getDeviceMirrorStatus(linkDevice);
            }
            LogUtil.info(TAG, "updateDeviceStatus linkStatus:" + linkStatus
                + " aoaStatus:" + aoaStatus);
            mDeviceManager.updateDeviceStatus(linkDevice,linkStatus,aoaStatus);
        }
    }

    /**
     * Returns the current connecting device.
     *
     * @return The current connecting device.
     */
    public List<DeviceMirrorDevice> getCurrConnectingDevice() {
        List<DeviceMirrorDevice> connectingDeviceList = null;
        if (mDeviceManager != null) {
            connectingDeviceList = mDeviceManager.getCurrConnectingLinkDevice();
        }
        return connectingDeviceList;
    }

    /**
     * Returns the current connected device.
     *
     * @return The current connected device.
     */
    public List<DeviceMirrorDevice> getCurrConnectedDevice() {
        List<DeviceMirrorDevice> connectedDeviceList = null;
        if (mDeviceManager != null) {
            connectedDeviceList = mDeviceManager.getCurrConnectedLinkDevice();
        }
        return connectedDeviceList;
    }

    /**
     * Returns the current disconnecting device.
     *
     * @return The current disconnecting device.
     */
    public List<DeviceMirrorDevice> getCurrDisconnectingDevice() {
        List<DeviceMirrorDevice> disconnectingDeviceList = null;
        if (mDeviceManager != null) {
            disconnectingDeviceList = mDeviceManager.getCurrDisConnectingLinkDevice();
        }
        return disconnectingDeviceList;
    }

    /**
     * Returns the current device list.
     *
     * @return The current device list.
     */
    public List<DeviceMirrorDevice> getCurrDeviceList() {
        List<DeviceMirrorDevice> currDeviceList = null;
        if (mDeviceManager != null) {
            currDeviceList = mDeviceManager.getCurrDeviceList();
        }
        return currDeviceList;
    }

    /**
     * Returns the linkMode of current connecting device.
     *
     * @return The linkMode of current connecting device.
     */
    public int getCurrLinkMode() {
        if (UNITTEST) {
            //For Unit test only
            mGetCurrLinkMode = true;
            return -1;
        }
        int linkMode = DeviceMirrorConst.DEFAULT_LINK_MODE;
        DeviceMirrorDevice currDevice = getCurrentDevice();
        if (currDevice != null) {
            linkMode = currDevice.getCurrentMode();
        }
        return linkMode;
    }

    /**
     * Returns the link status of current connecting device.
     *
     * @return int link status of current connecting device.
     */
    public int getLinkStatus() {
        if (UNITTEST) {
            //For Unit test only
            mGetLinkStatus = true;
            return -1;
        }
        int linkStatus = DeviceMirrorConst.DEFAULT_LINK_STATUS;
        DeviceMirrorDevice currDevice = getCurrentDevice();
        if (currDevice != null && mDeviceManager != null) {
            DeviceMirrorConst.DeviceMirrorStatus status = mDeviceManager
                        .getDeviceMirrorStatus(currDevice);
            if (status != null) {
                linkStatus = status.ordinal();
            }
        }
        return linkStatus;
    }

    /**
     * Notify AA/CL aoa switch result.
     */
    private void notifyAoaSwitchResult(DeviceMirrorDevice linkDevice, StatusConst.AoaStatus status) {
        LogUtil.info(TAG, "AA isAoaMode: " + mAapWireController.checkDeviceIsAoaMode(linkDevice)
                + " carlife isAoaMode: " + mClAndroidWireController.checkDeviceIsAoaMode(linkDevice));
        if (StatusConst.AoaStatus.AOA_STATUS_SUCCESS == status) {
            LogUtil.info(TAG, "Aoa success does not need retry");
            if (mServiceHmiCallback != null && linkDevice != null && linkDevice.isAapMode()) {
                mServiceHmiCallback.notifyShowToast(linkDevice, "AOA Switch Complete");
            }
        }
        LogUtil.info(TAG, "notifyAoaSwitchResult status:" + status);
        updateDeviceStatus(linkDevice, null, status);
        int currentMode = DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_NULL.toNumber();
        if (linkDevice != null) {
            currentMode = linkDevice.getCurrentMode();
        }
        LogUtil.debug(TAG, "notifyAoaSwitchResult " + currentMode);
        if (currentMode
             == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
            if (mAndroidAutoManager != null) {
                mAndroidAutoManager.notifyAoaSwitchResult(status, linkDevice);
            }
        } else if (currentMode
                     == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
            if (mCarLifeManager != null) {
                mCarLifeManager.notifyAoaSwitchResult(status, linkDevice);
            }
        } else {
            LogUtil.debug(TAG, "wrong currentMode " + currentMode);
        }
    }

    /**
     * iPhone device supported CarPlay Attach.
     * CarPlay module may need process this attach event.
     *
     * @param linkDevice device attached
     */
    public void onAppleDeviceAttach(DeviceMirrorDevice linkDevice) {
        LogUtil.info(TAG,"onAppleDeviceAttach devId:" + linkDevice.getDeviceId());

        // check the device is active or not, using active info of DeviceManager device list.
        mCarPlayManager.onAppleDeviceAttach(linkDevice);
        String serial = linkDevice.getUsbDevice().getSerialNumber();
        saveDeviceSerialNumber(serial, linkDevice);
    }

    /**
     * Event< Attached Usb device >
     * USB attached event and the USB information (UsbDevice) which is defined in the AOSP class.
     *
     * @param device UsbDevice
     */
    public void onUsbDeviceAttach(int devId, UsbDevice device, boolean isRoleSwitch, int portNo) {
        if (UNITTEST) {
            //For Unit test only
            mOnUsbDeviceAttach = true;
            return;
        }
        if (mIsSleepOrStandby) {
            LogUtil.error(TAG, "SleepOrStandby mode, ignore usb attach");
            return;
        }
        LogUtil.info(TAG,"onUsbDeviceAttach devId:" + devId);
        if (device == null) {
            LogUtil.error(TAG, "UsbDevice is null !");
            return;
        }

        // CACDF-20564
        // Add pid 30496 by CACDF-23697
        LogUtil.info(TAG, "onUsbDeviceAttach pid:" + device.getProductId()
            + " vid:" + device.getVendorId());
        if (mInvalidVidPidMap != null
            && mInvalidVidPidMap.containsKey(device.getVendorId())) {
            Set<Integer> invalidPidSet = mInvalidVidPidMap.get(device.getVendorId());
            if (invalidPidSet != null
                && invalidPidSet.contains(device.getProductId())) {
                LogUtil.info(TAG, "onUsbDeviceAttach device is invalid PID & VID!");
                return;
            }
        }

        DeviceMirrorDevice linkDevice = new DeviceMirrorDevice();
        linkDevice.setDeviceId(devId);
        linkDevice.setUsbDevice(device);
        linkDevice.setPortNo(portNo);
        LogUtil.debug(TAG, "onUsbDeviceAttach start !" + device.getSerialNumber()
            + " mIsWaitResetUsbFlg:" + mIsWaitResetUsbFlg
            + " mResetUsbDevice:" + mResetUsbDevice);

        // if (ModeController.getInstance(mContext).checkResetUsb(linkDevice)) {
        //     mSwitchSameDevice = device;
        //     if (mCallConnectInUsbReset && isSameUsbDevice(device, mCallConnectInUsbResetDevice.getUsbDevice())) {
        //         mCallConnectInUsbResetDevice.setUsbDevice(device);
        //     }
        //     LogUtil.error(TAG, "this device need send reset Over !");

        //     // 1, For same device case: wireless cp connected.
        //     // when usb cable of same iPhone attached, iap over usb will started.
        //     // when wireless cp disconnected, DMM will do usb vbus reset.
        //     // After usb vbus reset, usb will attached again.
        //     // the usb attached will be notified to Cp same device module.
        //     // After wireless cp connected again, iap over usb will started again.
        //     // 2, And only front port will be processed.
        //     if (mCpWireController.checkAppleDevice(linkDevice) && (isMediaHubFrontPort(portNo))) {
        //         linkDevice.setLinkType(DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE
        //             .ordinal());
        //         onAppleDeviceAttach(linkDevice);
        //     }
        //     return;
        // }

        if (mIsWaitResetUsbFlg
            && mResetUsbDevice != null
                && isSameUsbDevice(device,mResetUsbDevice.getUsbDevice())) {
            LogUtil.error(TAG, "reset usb is not finish, do not handle usb attach!");
            LogUtil.error(TAG, "reset usb attached, finish reset usb thread!");
            mSwitchSameDevice = device;
            if (mCallConnectInUsbReset && isSameUsbDevice(device, mCallConnectInUsbResetDevice.getUsbDevice())) {
                mCallConnectInUsbResetDevice.setUsbDevice(device);
            }
            if (isSameUsbDevice(device, mResetUsbDevice.getUsbDevice())) {
                LogUtil.error(TAG, "update reset device!");
                mResetUsbDevice.setUsbDevice(device);
            }
            updateDeviceStatus(linkDevice, null, null);
            cleanResetUsbFlg();
            return;
        }

        //check whether is in aoa switching.
        boolean isAoaSwitchingInDevice = isInAoaSwitchingMode(linkDevice);
        LogUtil.info(TAG,"onUsbDeviceAttach isAoaSwitchingInDevice->:" + isAoaSwitchingInDevice
            + " linkDevice: " + linkDevice);
        // check attach when roleswitching
        if (isRoleSwitch
            && !isAoaSwitchingInDevice) {
            LogUtil.info(TAG, "A apple device attach when role switch, so do nothing");
            mIsRoleSwitch = false;
            mIsAppleAttached = true;
            return;
        }

        if (isRoleSwitch) {
            LogUtil.info(TAG, "onUsbDeviceAttach is RoleSwitch Or Reset, so do nothing!");
            return;
        }

        boolean isAapMode = (mAapWireController != null
                            && mAapWireController.checkSupportDevice(linkDevice));
        boolean isClMode = (mClAndroidWireController != null
                            && mClAndroidWireController.checkAndroidDevice(linkDevice));
        LogUtil.info(TAG,"onUsbDeviceAttach isAapMode " + isAapMode + " isClMode " + isClMode);
        if (isAapMode || isClMode) {
            String cap = "";
            onCallbackStatusChanged(linkDevice, DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_INIT, null);
            onCallbackStatusChanged(linkDevice, DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_AVAILABLE, null);
            LogUtil.info(TAG, "addWireDevice onCallbackStatusChanged:");

            boolean isMtp = isMtpMode(linkDevice);
            LogUtil.info(TAG, "isMtpMode isMtp:" + isMtp);
            if (isMtp) {
                cap += Const.MTP;
            }

            if (isAapMode) {
                cap += " " + DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO;
            }

            if (isClMode) {
                cap += " " + DeviceInformation.DeviceCapability.CAP_CARLIFE;
            }
            setCapability(linkDevice.getDeviceId(), cap);
        } else {
            if (mCpWireController.checkAppleDevice(linkDevice)) {
                linkDevice.setStatus(DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_AVAILABLE
                        .ordinal());
                linkDevice.setLinkType(DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE
                        .ordinal());
                linkDevice.setUsbDevice(device);
                int mode = 0;
                String cap = "";
                boolean supportiPod = ProjectionAvailableManager.getInstance().isIpodEnable();
                boolean supportCarLife = ProjectionAvailableManager.getInstance().isClWireEnable();
                boolean deviceSupportCarPlay
                    = ModeController.getInstance(mContext).checkSupportCarPlay(linkDevice.getUsbDevice());
                LogUtil.debug(TAG, "deviceSupportCarPlay " + deviceSupportCarPlay);
                boolean supportCarPlay = false;
                if (deviceSupportCarPlay) {
                    supportCarPlay = ProjectionAvailableManager.getInstance().isCpWireEnable();
                }

                LogUtil.debug(TAG, "supportCarPlay: " + supportCarPlay
                                  + " supportCarLife: " + supportCarLife
                                  + " supportiPod: " + supportiPod);

                if (supportiPod) {
                    mode |= DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_IPOD.toNumber();
                    cap = DeviceInformation.DeviceCapability.CAP_USB_IPOD;
                }

                if (supportCarPlay) {
                    mode |= DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber();
                    cap = cap + " " + DeviceInformation.DeviceCapability.CAP_CARPLAY;
                }

                if (supportCarLife) {
                    mode |= DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber();
                    cap = cap + " " + DeviceInformation.DeviceCapability.CAP_CARLIFE;
                }

                linkDevice.setCurrentMode(mode);
                linkDevice.setSupportMode(mode);
                LogUtil.info(TAG, "onusbdeviceattch setCurrentMode:" + mode);
                onCallbackStatusChanged(linkDevice,
                                        DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_AVAILABLE,
                                        null);
                // CACDF-88665 modify the timing of apple device attach,
                // 1.there is a special case,
                // wireless carplay connected-->connect the same apple device via usb.
                // then iap init is not invoked when the same wired carplay connect.
                // 2.Reason is that a thread that wired carplay device enter IapAuthingState state
                // and will set the currentmode to DeviceMirrorConst.DeviceMirrorMode.
                // DEVICE_MIRROR_MODE_CARPLAY.)
                // the another thread will also set currentmode flag.
                // 3.Solution: adjust the timing of apple device attach after another thread set
                // currentmode flag.
                if (supportCarPlay) {
                    // 1, For case: wireless cp connected.
                    // after usb cable of same iPhone attached, iap over usb will started.
                    // so the usb attached will be notified to Cp same device module.
                    // 2, And only front port will be processed.
                    if (isMediaHubFrontPort(portNo)) {
                        onAppleDeviceAttach(linkDevice);
                    }
                }

                LogUtil.info(TAG, "onUsbDeviceAttach supoortMode:" + mode + " cap:" + cap);
                if (cap.equals("")) {
                    unsetCapability(linkDevice.getDeviceId(), DeviceInformation.DeviceCapability
                        .CAP_USB_IPOD + " " + DeviceInformation.DeviceCapability
                        .CAP_CARPLAY);
                } else {
                    setCapability(linkDevice.getDeviceId(), cap);
                }
            } else {
                boolean isMtp = isMtpMode(linkDevice);
                LogUtil.info(TAG, "onUsbDeviceAttach isMtp:" + isMtp);
                if (isMtp) {
                    setCapability(linkDevice.getDeviceId(), Const.MTP);
                } else {
                    LogUtil.debug(TAG, "onUsbDeviceAttach device support nothing !");
                }
            }
        }

    }

    /**
     * Event< Detached Usb device >
     * USB Detached event and the USB information (UsbDevice) which is defined in the AOSP class.
     *
     * @param device UsbDevice
     */
    public void onUsbDeviceDetach(int devId, UsbDevice device, boolean isRoleSwitchOrReset, int portNum) {
        if (UNITTEST) {
            //For Unit test only
            mOnUsbDeviceDetach = true;
            return;
        }
        LogUtil.info(TAG, "onUsbDeviceDetach devId:" + devId);
        if (device == null) {
            return;
        }

        DeviceMirrorDevice linkDevice = null;
        LogUtil.info(TAG, "onUsbDeviceDetach device:" + device.getSerialNumber());
        if (mDeviceManager != null) {
            linkDevice = mDeviceManager.getDeviceByUsbDevice(device);
        }
        LogUtil.info(TAG, "onUsbDeviceDetach current device:" + getCurrentDevice());
        if (mCpWireController.checkAppleDevice(linkDevice)
            && (getCurrentDevice() == null
            || (linkDevice != null && linkDevice.equals(getCurrentDevice())))) {
            mIsAppleAttached = false;
        }
        if (isRoleSwitchOrReset) {
            LogUtil.debug(TAG, "onUsbDeviceDetach skip this device");
            return;
        }
        mSwitchMode = SWITCH_MODE_INIT;

        LogUtil.info(TAG, "onUsbDeviceDetach memory device:" + linkDevice);
        if (linkDevice == null) {
            linkDevice = new DeviceMirrorDevice();
        }
        linkDevice.setDeviceId(devId);
        linkDevice.setUsbDevice(device);

        if (mIsResetVbusFlg
            && mResetUsbDevice != null
            && isSameUsbDevice(device, mResetUsbDevice.getUsbDevice())) {
            LogUtil.error(TAG, "reset usb detach, set ResetVbusFlg false");
            mIsResetVbusFlg = false;
        }

        PopupWindowType currentPopupType = PopupWindowManager.getInstance().getCurrentPopupType();
        if (currentPopupType == PopupWindowType.CL_CONNECT_FAILED
            || currentPopupType == PopupWindowType.CL_CONNECT_LOST) {
            cancelPopup(currentPopupType);
        }

        LogUtil.info(TAG, "onUsbDeviceDetach mCallConnectInUsbResetDevice:"
            + mCallConnectInUsbResetDevice);
        LogUtil.info(TAG, "onUsbDeviceDetach mCallConnectInUsbReset:"
            + mCallConnectInUsbReset + " mIsWaitResetUsbFlg:" + mIsWaitResetUsbFlg);
        if (mCallConnectInUsbReset
            && mIsWaitResetUsbFlg
            && mCallConnectInUsbResetDevice != null
            && isSameUsbDevice(device, mCallConnectInUsbResetDevice.getUsbDevice())) {
            mCallConnectInUsbResetDevice = null;
            mCallConnectInUsbReset = false;
            LogUtil.error(TAG, "reset wait connect, do not connect if dettached");
            if (mServiceHmiCallback != null) {
                LogUtil.error(TAG, "reset wait connect, notify HMI dettached");
                mServiceHmiCallback.onStatusChanged(linkDevice, DeviceMirrorConst
                    .DeviceMirrorStatus.LINK_STATUS_DEACTIVATED,
                    DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
            }
        }
        LogUtil.info(TAG, "onUsbDeviceDetach mCarlifeReconnectDevice:"
                    + mCarlifeReconnectDevice);
        if (mCarlifeReconnectDevice != null && isSameUsbDevice(device, mCarlifeReconnectDevice.getUsbDevice())) {
            LogUtil.error(TAG, "delete carlife reconnect device if dettached");
            mCarlifeReconnectDevice = null;
        }
        boolean isAndroidDevice = false;
        if (linkDevice != null) {
            isAndroidDevice = linkDevice.isAapMode();
        }
        LogUtil.info(TAG, "onUsbDeviceDetach isAndroidDevice:" + isAndroidDevice);

        LogUtil.info(TAG, "onUsbDeviceDetach current mode:" + linkDevice.getCurrentMode());
        LogUtil.info(TAG, "onUsbDeviceDetach connect status:" + linkDevice.getStatus());
        if (linkDevice.getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber()
            && (linkDevice.getStatus() == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATING.ordinal()
            || linkDevice.getStatus() == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATED.ordinal()
            || linkDevice.getStatus() == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_SHOW_VIDEO.ordinal())) {
            LogUtil.info(TAG, "onUsbDeviceDetach link mode is CarLife mIsRoleSwitch: " + mIsRoleSwitch);
            if (linkDevice.getStatus() == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATING.ordinal()) {
                if (!mIsRoleSwitch) {
                    LogUtil.info(TAG, "onUsbDeviceDetach carlife connecting call CLDeviceList");
                    Intent activityIntent = new Intent();
                    activityIntent.setPackage(PHONE_ITEM);
                    activityIntent.setAction("ACTION_ADD_CARLIFE_SHORTCUT");
                    try {
                        mContext.startActivity(activityIntent);
                    } catch (ActivityNotFoundException exception) {
                        LogUtil.warning(TAG, "handleCarlifeIconPress ActivityNotFound");
                    }
                } else {
                    LogUtil.info(TAG, "onUsbDeviceDetach mIsRoleSwitch is true");
                }
            } else {
                showPopup(PopupWindowType.CL_UNPLUG);
            }
            linkDevice.setLinkType(DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE.ordinal());
            linkDevice.setCurrentMode(DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber());
            LogUtil.info(TAG, "DEVICE_MIRROR_MODE_CARLIFE setCurrentMode");
            linkDevice.setStatus(DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATED.ordinal());
            if (ModeController.getInstance(mContext).checkAppleDevice(linkDevice)) {
                LogUtil.info(TAG, "onUsbDeviceDetach usb mIsRoleSwitch:" + mIsRoleSwitch);
                if (!mIsRoleSwitch) {
                    mCliPhoneWireController.disConnect(linkDevice, StatusConst.ConnectErrorCode.USB_DETACH);
                }
            } else {
                boolean isAoaSwitching = isInAoaSwitchingMode(linkDevice);
                LogUtil.info(TAG, "onUsbDeviceDetach usb isAoaSwitching:" + isAoaSwitching);
                if (!isAoaSwitching) {
                    mClAndroidWireController.disConnect(linkDevice, StatusConst.ConnectErrorCode.USB_DETACH);
                }
            }
        } else if (mAapWireController != null && isAndroidDevice) {
            linkDevice.setLinkType(
                    DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE.ordinal());
            linkDevice.setCurrentMode(
                    DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber());
            LogUtil.info(TAG, "isAndroidDevice setCurrentMode");
            boolean isAoaSwitching = isInAoaSwitchingMode(linkDevice);
            LogUtil.info(TAG, "onDeviceDetached usb isAoaSwitching:" + isAoaSwitching
                + " status:" + linkDevice.getStatus());
            if (!isAoaSwitching && !mIsWaitResetUsbFlg
                && linkDevice.getStatus() == DeviceMirrorConst.DeviceMirrorStatus
                .LINK_STATUS_ACTIVATING.ordinal()) {
                LogUtil.info(TAG, "onDeviceDetached usb disconnect and update status");
                disConnect(linkDevice, StatusConst.ConnectErrorCode.INVALID_CODE);
                linkDevice.setStatus(
                        DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATED.ordinal());
                onCallbackStatusChanged(linkDevice, DeviceMirrorConst.DeviceMirrorStatus
                        .LINK_STATUS_DEACTIVATED, null);
            }
            linkDevice.setStatus(
                    DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATED.ordinal());
        } else if (mCpWireController.checkAppleDevice(linkDevice)) {
            DeviceMirrorDevice curDev = mIpodWireController.getCurIpodDevice(linkDevice
                .getUsbDevice().getSerialNumber());
            if (curDev != null && curDev.getUsbDevice().getSerialNumber().equals(device
                    .getSerialNumber())) {
                LogUtil.info(TAG, "onDeviceDetached usb iPod disconnect!");
                mIpodWireController.disConnect(curDev, StatusConst.ConnectErrorCode.INVALID_CODE);
            } else if (mCarPlayManager.getCurLinkDevice() == null) {
                LogUtil.info(TAG, "onDeviceDetached no device,do nothing!");
                //Nofity CP OnUsbDeviceDeAttach.
                LogUtil.info(TAG, "mIsRoleSwitch:" + mIsRoleSwitch);
                linkDevice.setLinkType(
                        DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE.ordinal());
                linkDevice.setCurrentMode(
                        DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber());
                DeviceMirrorConst.DeviceMirrorStatus status = DeviceMirrorConst
                    .DeviceMirrorStatus.LINK_STATUS_DEACTIVATED;

                mIsAppleAttached = false;

                // this process is for carplay same device case.
                // so only front port need be processed.
                if (isMediaHubFrontPort(portNum)) {
                    mCarPlayManager.onAppleDeviceDeAttach(linkDevice);
                }
            } else {
                LogUtil.info(TAG, "isCarPlay setCurrentMode");
                linkDevice.setLinkType(
                        DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE.ordinal());
                linkDevice.setCurrentMode(
                        DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber());
                DeviceMirrorDevice connDev = mCarPlayManager.getCurLinkDevice();
                LogUtil.info(TAG, "onDeviceDetached usb Carplay disconnect! "
                        + "connDev : " + connDev);
                //Wireless CP connected,do not disconnect connection when plug in the same device .
                if (connDev != null && connDev.equals(linkDevice)) {

                    int type = mCarPlayManager.getCarPlayConnectType();
                    LogUtil.info(TAG, "CarPlay Current Connect Type:" + type);

                    if (type == DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE
                        .ordinal()) {

                        Intent finishShowActivityIntent = new Intent();
                        finishShowActivityIntent.setAction(FINISH_SHOW_ACTIVITY_ACTION);
                        mContext.sendBroadcast(finishShowActivityIntent);

                        mCarPlayManager.disConnect(linkDevice, StatusConst.ConnectErrorCode.INVALID_CODE);
                    }
                } else {
                    LogUtil.info(TAG, "Connected mIsRoleSwitch:" + mIsRoleSwitch);
                    //Nofity CP OnUsbDeviceDeAttach.
                    if (!mIsRoleSwitch) {
                        DeviceMirrorConst.DeviceMirrorStatus status = DeviceMirrorConst.DeviceMirrorStatus
                            .LINK_STATUS_DEACTIVATED;
                        linkDevice.setStatus(status.ordinal());
                        //call updateDeviceStatus method to update device status.
                        updateDeviceStatus(linkDevice,status,null);
                        mCarPlayManager.onAppleDeviceDeAttach(linkDevice);
                    }
                }

            }
        }
    }

    /**
     * Notify< Connect VS-SPP device successful>.
     * As the Android Specification, the HFP must be connected before RFCOMM connection.
     * (Assumption) the HFP connection is the trigger of the RFCOMM connection from Android device.
     * The VS-SPP connected of the Bluetooth device.
     *
     * @param device BluetoothDevice
     */
    public void onBluetoothDeviceAttach(BluetoothDevice device) {
        if (UNITTEST) {
            //For Unit test only
            mOnBluetoothDeviceAttach = true;
            return;
        }
        if (device == null) {
            LogUtil.error(TAG, "BluetoothDevice is null !");
        }
        DeviceMirrorDevice linkDevice = new DeviceMirrorDevice();
        linkDevice.setBluetoothDevice(device);
        // check Bluetooth device supports Carplay by wireless.
        if (mCpWirelessController.checkSupportDevice(linkDevice)) {
            linkDevice.setSupportMode(DeviceMirrorConst
                    .DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber());
            mDeviceManager.addDevice(linkDevice);
            onCallbackStatusChanged(linkDevice, DeviceMirrorConst.DeviceMirrorStatus
                    .LINK_STATUS_INIT, null);
        }
    }

    /**
     * Notification of ConnectionManager when Bluetooth RFCOMM is disconnected with a device.
     *
     * @param device BluetoothDevice
     */
    public void onBluetoothDeviceDetach(BluetoothDevice device) {
        if (UNITTEST) {
            //For Unit test only
            mOnBluetoothDeviceDetach = true;
            return;
        }
        if (device == null) {
            LogUtil.error(TAG, "BluetoothDevice is null !");
        }
    }

    /**
     * Notify < Firewall setting finished>
     * The Role Switch for Dev is the trigger for the firewall setting. Notify
     * DeviceMirrorManager when Firewall is set.
     */
    public void notifyFirewallSettingFinished() {
        if (UNITTEST) {
            //For Unit test only
            mNotifyFirewallSettingFinished = true;
            return;
        }
    }

    private void sendWirelessTimeout(DeviceMirrorDevice device,long timeout) {
        // CACDF-106659, Remove message when start connection
        removeMessage(Const.MESSAGE_CONNECT_WIRELESS_DEIVCE_TIMEOUT);
        Message message = new Message();
        message.what = Const.MESSAGE_CONNECT_WIRELESS_DEIVCE_TIMEOUT;
        message.obj = device;
        sendMessageDelayed(message,timeout);
    }

    // =========================================================
    // As follow =================================================
    // add for RACSW-1157,  requestprojection need judge wifiAp and bt status, to start connect.
    /**
     * Request < waiting for Wireeless Android Auto or CarPlay [Dev:A] >
     * Start connect Wireeless Android Auto or CarPlay, after bt&wifiAP avaliable.
     *
     */
    private void connectAfterListenForWirelessDevice() {
        mIsListenForWirelessReceive = false;
        setConnectMode(mListenDevice);
        mIsShowMirrorHmiByCall = false;
        mWifiDisconnectByiPhone = false;
        LogUtil.info(TAG, "connectAfterListenForWirelessDevice device :" + mListenDevice);
        if (mListenDevice != null) {
            LogUtil.info(TAG, "connectAfterListenForWirelessDevice isAutoConnect :"
                + mListenDevice.isAutoConnect());
            if (mDeviceManager != null) {
                DeviceMirrorDevice targetDevice = mDeviceManager.getTargetDevice(mListenDevice);
                if (targetDevice != null) {
                    // Update autoconnect state in device manager
                    if (mListenDevice.isAutoConnect()) {
                        targetDevice.setConnMode(
                            DeviceMirrorConst.ConnMode.MODE_AUTO_CONN.ordinal());
                    } else {
                        targetDevice.setConnMode(
                            DeviceMirrorConst.ConnMode.MODE_DEFAULT_CONN.ordinal());
                    }
                }
            }
        }
        PhoneController phoneController = getCurrentPhoneController(mListenDevice);
        DeviceMirrorDevice currDevice = getCurrentDevice();
        initLoadingPopupId();
        int state = 0;
        if (mListenDevice != null && mListenDevice.isWireLessLink()) {
            if (currDevice != null) {
                state = currDevice.getStatus();
                if (currDevice.equals(mListenDevice)) {
                    LogUtil.info(TAG, "connectAfterListenForWirelessDevice start connect state " + state);
                    if (state == DeviceMirrorConst.DeviceMirrorStatus
                            .LINK_STATUS_ACTIVATED.ordinal()
                            || state == DeviceMirrorConst.DeviceMirrorStatus
                            .LINK_STATUS_AAP_FRX.ordinal()) {
                        LogUtil.info(TAG, "connectAfterListenForWirelessDevice try to show mirror hmi");
                        showMirrorHmi(DeviceMirrorConst.HmiLastMode.MIRROR_DEFAULT);
                        return;
                    } else if (state == DeviceMirrorConst.DeviceMirrorStatus
                            .LINK_STATUS_ACTIVATING.ordinal()) {
                        //CACAQ-4835 Not show loading popup in autoconnect mode.
                        boolean isAutoConnect = mListenDevice.isAutoConnect();
                        if (!isAutoConnect) {
                            LogUtil.info(TAG, "wireless in activiting show loading popup");
                            showLoadingPopup(mListenDevice);
                        }
                        // CACDF-130144, If current device is activating but CarPlay state machine is not active,
                        // send fail state to recover.
                        if (currDevice.isCarPlayMode() && currDevice.isWireLessLink()) {
                            if ((mCarPlayManager != null) &&  !mCarPlayManager.isCpWifiConnectActive()) {
                                LogUtil.info(TAG, "currDevice force to set failed.");
                                onCallbackStatusChanged(currDevice,DeviceMirrorConst
                                    .DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED,null);
                            }
                        }
                        return;
                    }
                } else if (state == DeviceMirrorConst.DeviceMirrorStatus
                    .LINK_STATUS_ACTIVATING.ordinal()) {
                    LogUtil.warning(TAG, "Can't connect another device while in connecting");
                    LogUtil.warning(TAG, "Current " + currDevice);
                    LogUtil.warning(TAG, "New " + mListenDevice);
                    if (mServiceHmiCallback != null) {
                        mServiceHmiCallback.onStatusChanged(mListenDevice, DeviceMirrorConst
                            .DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED,
                            DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
                    }
                    // CACDF-130144, If current device is activating but CarPlay state machine is not active,
                    // send fail state to recover.
                    if (currDevice.isCarPlayMode() && currDevice.isWireLessLink()) {
                        if ((mCarPlayManager != null) &&  !mCarPlayManager.isCpWifiConnectActive()) {
                            LogUtil.info(TAG, "currDevice force to set failed.");
                            onCallbackStatusChanged(currDevice,DeviceMirrorConst
                                .DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED,null);
                        }
                    }
                    return;
                }
            }
            //New requirement ,not show popup and set 5s timeout when auto connect.
            boolean isAutoConnect = mListenDevice.isAutoConnect();
            // CACAQ-4714 Only connect wirless CP automatically after Wi-Fi connected
            synchronized (mLastDeviceLock) {
                if (mCpLastDevice != null && mCpLastDevice.deviceId == mListenDevice.getDeviceId()
                    && isAutoConnect) {
                    LogUtil.info(TAG, "Try to connect wireless CP auto: "
                        + mCpLastDevice.isWifiConnected);
                    if (!mCpLastDevice.isWifiConnected) {
                        if (mServiceHmiCallback != null) {
                            // CACDF-57240.
                            // DMM will request iap over bt after notify CMS error.
                            // but in actual log, the iap over bt not started.
                            // So, request iap over bt before notify CMS.
                            ((CarPlayManager) mCarPlayManager).reqUpdateWirelessCapability(
                                mListenDevice, true);

                            mServiceHmiCallback.onStatusChanged(mListenDevice, DeviceMirrorConst
                                .DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED,
                                DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
                        }
                        return;
                    }
                }
            }
            long timeout = Const.WIRELESS_CONNECT_TIMEOUT;
            //Modify timeout of wireless cp .
            if (mListenDevice != null && isCarPlayMode(mListenDevice.getCurrentMode())
                && mListenDevice.isWireLessLink()) {
                timeout = isAutoConnect ? Const.WIRELESS_CARPLAY_AUTO_CONNECT_TIMEOUT :
                    Const.WIRELESS_CARPLAY_MANUAL_CONNECT_TIMEOUT;
                // CACDF-69519 add manual condition for FRX.
                if (checkIsFirstWirelessCpConn(mListenDevice.getDeviceId()) && !isAutoConnect) {
                    LogUtil.info(TAG, "CP is first and maunal connect, delay show FRX ");
                    mCpInDelayShowFrx = true;
                    sendEmptyMessageDelayed(Const.MESSAGE_REQUEST_SHOW_CP_FRX,
                        Const.TIME_DELAY_SHOW_CP_FRX_POPUP);
                } else {
                    mCpInDelayShowFrx = false;
                }
            }
            List<DeviceMirrorDevice> connectingDeviceList = getCurrConnectingDevice();
            boolean isConnecting = false;
            if (connectingDeviceList != null && !connectingDeviceList.isEmpty()) {
                isConnecting = true;
            }
            LogUtil.info(TAG,"connectAfterListenForWirelessDevice isAutoConnect:"
                    + isAutoConnect + " timeout:" + timeout + " isConnecting:" + isConnecting);
            if (!isConnecting) {
                //send message of wireless connection timeout.
                sendWirelessTimeout(mListenDevice,timeout);
            }
            DeviceMirrorConst.DeviceMirrorStatus status = DeviceMirrorConst
                    .DeviceMirrorStatus.LINK_STATUS_ACTIVATING ;
            mListenDevice.setStatus(status.ordinal());
            boolean isRfcommConnected = false;
            if (mRfCommController != null && mListenDevice != null) {
                isRfcommConnected = mRfCommController
                        .isRfcommConnected(mListenDevice.getBluetoothDevice());
            }
            LogUtil.info(TAG,"isRfcommConnected:" + isRfcommConnected);
            if (isRfcommConnected) {
                //CACAQ-4835 Not show loading popup in autoconnect mode.
                if (!isAutoConnect) {
                    LogUtil.info(TAG, "Wireless has rfcomm show loading popup");
                    showLoadingPopup(mListenDevice);
                }
                mHasRfcommConnected = true;
            } else {
                mHasRfcommConnected = false;
                if (!isAutoConnect) {
                    LogUtil.info(TAG, "Wireless has not rfcomm show loading popup");
                    showLoadingPopup(mListenDevice);
                }
            }

            LogUtil.info(TAG,"connectAfterListenForWirelessDevice show popupId:" + mPopupId
                + " mIsNeedShowPair:" + mIsNeedShowPair);
            ResourceManager.getInstance().setCouldShowPopupFlag(false);
            mIsNeedShowPair = true;
            if (phoneController != null) {
                List<DeviceMirrorDevice> currDeviceList = getCurrDeviceList();
                LogUtil.info(TAG, "connectAfterListenForWirelessDevice phoneController startConnect");
                phoneController.startConnect(mListenDevice,currDeviceList);
            }
        }
    }

    /**
     * register bt call and connection receiver.
     *
     * @param context context object.
     */
    public void registerConnectionReceiver(Context context) {
        LogUtil.info(TAG,"registerConnectionReceiver is invoke");
        IntentFilter filter = new IntentFilter();
        filter.addAction(BluetoothAdapter.ACTION_STATE_CHANGED);
        context.registerReceiver(connectionReceiver, filter);
    }

    // As above =================================================
    // =========================================================

    /**
     * Request < waiting for Wireeless Android Auto or CarPlay [Dev:A] >
     * Start to connect Wireeless Android Auto or CarPlay.
     *
     * @param device LinkDevice
     * @param isNewDevice
     *         The device is new device flag, true :is new , false : not.
     */
    public void listenForWirelessDevice(DeviceMirrorDevice device, boolean isNewDevice) {
        if (UNITTEST) {
            //For Unit test only
            mListenForWirelessDevice = true;
            return;
        }

        // need clear effect of last cancel process.
        mCancelDevice = null;

        if (device == null || device.getBluetoothDevice() == null || mIsSleepOrStandby) {
            LogUtil.error(TAG, "listenForWirelessDevice LinkDevice or bluetooth device is null !");
            LogUtil.error(TAG, "listenForWirelessDevice mIsSleepOrStandby:" + mIsSleepOrStandby);
            if (mServiceHmiCallback != null) {
                mServiceHmiCallback.onStatusChanged(device, DeviceMirrorConst
                    .DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED,
                    DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
            }
            return;
        }

        // add for RACSW-1157,  requestprojection need judge wifiAp and bt status, to start connect.
        mListenDevice = device;
        boolean isBtEnabled = false;
        BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
        if (adapter != null) {
            isBtEnabled = adapter.isEnabled();
        }
        LogUtil.info(TAG, "listenForWirelessDevice mIsNotifyWifiInfo:" + mIsNotifyWifiInfo
            + " mIsBtTurnOn:" + mIsBtTurnOn
            + " isBtEnabled:" + isBtEnabled);
        if (isBtEnabled) {
            if (mIsNotifyWifiInfo) {
                connectAfterListenForWirelessDevice();
            } else {
                mIsListenForWirelessReceive = true;
            }
        } else {
            if (mIsNotifyWifiInfo &&  mIsBtTurnOn) {
                connectAfterListenForWirelessDevice();
            } else {
                mIsListenForWirelessReceive = true;
            }
        }
        // Add workaround if wifi AP is not enable when user start wireless connection,
        // enable wifi AP.
        if (mIsListenForWirelessReceive && (mWifiConnectInfo == null)) {
            setupWifiApForce(device);
        }
    }

    /**
     * Request < waiting for Wireeless Android Auto [Dev:A] >
     * MD request start to connect Wireeless Android Auto.
     *
     * @param device LinkDevice
     */
    public void listenForWirelessDeviceMdReq(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "listenForWirelessDeviceMdReq mIsMdWifiStartTimeout:" + mIsMdWifiStartTimeout
            + " device:" + device);
        LogUtil.info(TAG, "listenForWirelessDeviceMdReq mWifiConnectInfo:" + mWifiConnectInfo);
        mWaitWifiInfoAaDevice = null;
        if (mAndroidAutoManager != null && !mIsMdWifiStartTimeout) {
            mIsMdReqConnectWirelessAa = true;
            if (mWifiConnectInfo != null) {
                mAndroidAutoManager.notifyMdWirelessAaStart(device);
            } else {
                mIsAaWaitWifiApInfo = true;
                mWaitWifiInfoAaDevice = device;
                return;
            }
        }
        // add for CACAQ-15745,If already have wifiInfo and MD wifi start do not timeout,
        // call listenForWirelessDevice with mIsMdReqConnectWirelessAa = true.
        // If already have wifiInfo and MD wifi start timeout,call with mIsMdReqConnectWirelessAa = false.
        listenForWirelessDevice(device, true);
    }

    private void sendMessageDelayShowLoadingPopup(DeviceMirrorDevice device) {
        if (mHander != null) {
            if (!mHander.hasMessages(Const.MESSAGE_DELAY_SHOW_LOADING_POPUP)) {
                LogUtil.info(TAG, "sendMessageDelayShowLoadingPopup show loding popup");
                Message message = new Message();
                message.what = Const.MESSAGE_DELAY_SHOW_LOADING_POPUP;
                message.obj = device;
                sendMessageDelayed(message,Const.TIME_DELAY_SHOW_LOADING_POPUP);
            }
        }
    }

    private void showLoadingPopup(DeviceMirrorDevice device) {
        //CACDF-25932 Prevent Show loading popup twice times.
        LogUtil.info(TAG,"showLoadingPopup delay: start mLoadingPopupId:"
                + mLoadingPopupId + " mPopupId:" + mPopupId);
        if (device != null && device.getCurrentMode() == DeviceMirrorConst
                .DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
            LogUtil.info(TAG,"show CarLife connecting Screen");
            showPopup(PopupWindowType.CL_CONNECTING);
        } else {
            if (mLoadingPopupId == -1 && device != null && device.getStatus() == DeviceMirrorConst
                .DeviceMirrorStatus.LINK_STATUS_ACTIVATING.ordinal()) {
                sendMessageDelayShowLoadingPopup(device);
            }
        }
        LogUtil.info(TAG,"showLoadingPopup delay: end mLoadingPopupId:"
            + mLoadingPopupId + " mPopupId:" + mPopupId);
    }

    private static final int MAX_WAIT_HFP_DISCONNECTION_TIME_MS = 5000;

    /**
     * Connect wireless connection.
     * @param device The remote device.
     * @return The state of connection.
     */
    public int connectWireless(DeviceMirrorDevice device) {
        ResourceManager.getInstance().setCouldShowPopupFlag(false);
        int state = -1;
        mIsHfpReconnect = false;
        if (mRfCommController != null
                && device != null
                && device.getBluetoothDevice() != null
                && mConnectionManagementServiceManager != null)  {
            LogUtil.debug(TAG, "connect in wireless linkDevice.getBluetoothDevice():"
                    + device.getBluetoothDevice());
            if (device.isAapMode()) {
                if (BluetoothController.getInstance().isA2dpConnected(
                    device.getBluetoothDevice())) {
                    LogUtil.debug(TAG, "connect in wireless set self a2dp connected true");
                    BluetoothController.getInstance().setSelfA2dpConnected(true);
                }
                String connectDeviceAddress = device.getBluetoothDevice().getAddress();
                if (connectDeviceAddress != null) {
                    LogUtil.debug(TAG, "connect in wireless requestDisconnectOtherDevice");
                    BluetoothController.getInstance().requestDisconnectOtherDevice(
                        connectDeviceAddress);
                }
                if (mTcpServer != null) {
                    mTcpServer.clearSocketConnection();
                }
            }
            // add for CACAQ-15745,if mIsMdReqConnectWirelessAa = true,
            // This time connection is started by MD and does not need to call setupWifiApForce.
            LogUtil.debug(TAG, "connectWireless mIsMdReqConnectWirelessAa:" + mIsMdReqConnectWirelessAa);
            if (!mIsMdReqConnectWirelessAa) {
                mIsNotifyWifiInfo = false;
                setupWifiApForce(device);
            }
            if (!mRfCommController.isRfcommConnected(device.getBluetoothDevice())
                    && device.isAapMode()) {
                //add 20190104 15s timeout reconnect hfp when rfcomm not connect.
                Message message = new Message();
                message.what = Const.MESSAGE_RECONNECT_HFP_TIMEOUT_RFCOMM_NOTCONNECT;
                message.obj = device;
                mWaitHfpReconnectTime = 0;
                if (mLastAaBtMac != null && mLastAaBtMac.equals(
                    device.getBluetoothDevice().getAddress())) {
                    long currentTime = SystemClock.elapsedRealtime();
                    mWaitHfpReconnectTime = currentTime - mLastHfpDisconnectTime;
                    if (mWaitHfpReconnectTime < MAX_WAIT_RECONNECT_HFP_TIME) {
                        mWaitHfpReconnectTime = MAX_WAIT_RECONNECT_HFP_TIME
                            - mWaitHfpReconnectTime;
                    } else {
                        mWaitHfpReconnectTime = 0;
                    }
                    LogUtil.info(TAG, "Need to wait " + mWaitHfpReconnectTime + " to connect");
                }
                sendMessageDelayed(message,
                        Const.TIMEOUT_RECONNECT_HFP_WHEN_RFCOMM_NOT_CONNECT
                        + mWaitHfpReconnectTime);
                LogUtil.debug(TAG, "rfcomm is not connected, wait for connecting it");
                mIsNeedConnectWirelessDevice = true;
                mNeedConnectDevice = device;
                LogUtil.info(TAG, "listenForWirelessDevice connect mNeedConnectDevice :"
                        + mNeedConnectDevice);
                updateDeviceStatus(device,
                        DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATING,
                        null);
                onCallbackStatusChanged(device,
                    DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATING, null);
                if (cancelWirelessAap()) {
                    LogUtil.info(TAG,"connectWireless AA connection need cancel");
                    return 0;
                }
                new Thread() {
                    public void run() {
                        DeviceMirrorDevice checkDevice = mNeedConnectDevice;
                        if (checkDevice != null) {
                            if (BluetoothController.getInstance().isHfpConnected(
                                checkDevice.getBluetoothDevice())) {
                                LogUtil.debug(TAG, "HFP is connected, wait some time ("
                                    + WAIT_RFCOMM_CONNECTION_TIMEOUT_LESS
                                    + ")ms for RFCOMM connection");
                                SystemClock.sleep(WAIT_RFCOMM_CONNECTION_TIMEOUT_LESS);
                            }
                            if (cancelWirelessAap()) {
                                LogUtil.info(TAG,
                                    "connectWireless cancel before WaitHfpReconnectTime:"
                                    + mWaitHfpReconnectTime);
                                return;
                            }
                            if (mWaitHfpReconnectTime > 0) {
                                for (int count = 0;
                                    count <= WAIT_HFP_RECONNECT_TIME_COUNT; count++) {
                                    if (cancelWirelessAap()) {
                                        LogUtil.info(TAG,
                                            "connectWireless cancel in wait reconnect");
                                        return;
                                    }
                                    SystemClock.sleep(
                                        mWaitHfpReconnectTime / WAIT_HFP_RECONNECT_TIME_COUNT);
                                }
                            }
                            if (cancelWirelessAap()) {
                                LogUtil.info(TAG,"connectWireless cancel before reconnect");
                                return;
                            }
                            if (!mRfCommController
                                    .isRfcommConnected(checkDevice.getBluetoothDevice())) {
                                BluetoothDevice btDevice = checkDevice.getBluetoothDevice();
                                if (btDevice != null) {
                                    mIsHfpReconnect = true;
                                    LogUtil.info(TAG, "reconnect HFP to " + checkDevice + " mIsHfpReconnect:"
                                        + mIsHfpReconnect);
                                    mIsStartReconnectRfp = true;
                                    BluetoothController.getInstance().reconnectHfpAndBlock(
                                        checkDevice.getDeviceId(), btDevice,
                                        MAX_WAIT_HFP_DISCONNECTION_TIME_MS);
                                    mIsStartReconnectRfp = false;
                                } else {
                                    LogUtil.error(TAG, "Invalide device to reconnect HFP");
                                }
                                if (cancelWirelessAap()) {
                                    LogUtil.info(TAG, "cancel reconnect HFP");
                                }
                            }

                        }
                    }
                }.start();
                state = 0;
            } else {
                LogUtil.debug(TAG, "listenForWirelessDevice connect in wireless type");
                PhoneController phoneController = getCurrentPhoneController(device);
                if (phoneController != null) {
                    DeviceMirrorConst.DeviceMirrorStatus status = DeviceMirrorConst
                            .DeviceMirrorStatus.LINK_STATUS_ACTIVATING ;
                    device.setStatus(status.ordinal());
                    updateDeviceStatus(device,status,null);
                    // CACDF-145066 cancel pending carplay rfcomm connection retry again.
                    // In order to avoid rfcomm retry of CapabilityUpdate blocking cp wireless cp connection.
                    // Need cancel rfcomm.
                    // also for aap/cl connection.
                    if (mCarPlayManager != null && !mCarPlayManager.isIapBtAuthing(device)) {
                        RfCommController.getInstance().stopCarplayRfcommRetry();
                        if (device.isCarPlayMode()) {
                            SystemClock.sleep(WAIT_BTRFCOMM_STOP_SLEEP_20);
                        }
                    }
                    state = phoneController.connect(device);
                    LogUtil.info(TAG, "PhoneController toConnect for Wireless!");
                }
            }
        }
        return state;
    }

    /**
     * Notify about connected/disconnected device from a local hotspot.
     * Wi-Fi is connected/disconnected with iPhone.
     *
     * @param mac    The mac address of the connected/disconnected WiFi device.
     * @param status 1 - connected, 0 - disconnected.
     * @param txMac  can be HU's MAC or telephone's MAC.
     * @param reason of disconnecting from a local hotspot. The values can be
     * {@link Constants.DISCONNECT_REASON_OOR} or {@link Constants.DISCONNECT_REASON_DISASSOCIATION}
     */
    public void notifyWifiConnectStatus(String mac, int status, String txMac, int reason) {
        if (UNITTEST) {
            //For Unit test only
            mNotifyWifiConnectStatus = true;
            return;
        }
        LogUtil.info(TAG, "notifyWifiConnectStatus --- mac: " + mac + " status :" + status
                     + " txMac : " + txMac + " reason " + reason);
        if (mac != null && mMacBuffer != null) {
            String [] strArr = mac.split(":");
            for (int index = 0; index < strArr.length; index++) {
                int value = Integer.parseInt(strArr[index], WIFI_MAC_ADDR_STR_LEN);
                mMacBuffer[index] = (byte)value;
            }
        } else {
            LogUtil.error(TAG, "notifyWifiConnectStatus mac or mMacBuffer is null");
        }
        if ((status == WIFI_DISCONNECTED)
            && ((mac != null) && (mac.equals(txMac)))) {
            LogUtil.info(TAG, "wifi disconnected by iPhone");
            DeviceMirrorDevice currDevice = getCurrentDevice();
            String cpWifiMacAddress = null;
            if (currDevice != null
                && (currDevice.getStatus() == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATING.ordinal()
                || currDevice.getStatus() == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATED.ordinal())) {
                cpWifiMacAddress = getCpClientMacAddr(currDevice.getDeviceId());
            }
            if ((mMacBuffer != null) && (cpWifiMacAddress != null)) {
                if (cpWifiMacAddress.equals(Arrays.toString(mMacBuffer))) {
                    LogUtil.info(TAG, "Receive the wifi disconnect message of the currently connect cp device");
                    mWifiDisconnectByiPhone = true;
                } else {
                    LogUtil.info(TAG, "Received wifi disconnect,but it is not from the currently connected device");
                    mWifiDisconnectByiPhone = false;
                }
            } else {
                LogUtil.info(TAG, "get carplay client wifi mac address is null");
            }
        } else {
            mWifiDisconnectByiPhone = false;
        }
        synchronized (mLastDeviceLock) {
            if (mCpLastDevice != null) {
                // Update wifi connect status of last CP device
                if (mac != null && mMacBuffer != null) {
                    if (Arrays.equals(mMacBuffer, mCpLastDevice.wifiMac)) {
                        mCpLastDevice.isWifiConnected = (status != 0);
                        LogUtil.info(TAG, "Last CP wifi status changed to "
                            + mCpLastDevice.isWifiConnected);
                        if (mCpLastDevice.isWifiConnected) {
                            onWifiTurnedOn(mCpLastDevice.deviceId);
                        }
                    }
                } else {
                    LogUtil.error(TAG, "notifyWifiConnectStatus mac or mMacBuffer is null");
                }
            }
        }
        if (mServiceHmiCallback != null) {
            DeviceMirrorDevice device = getCurrentDevice();
            mServiceHmiCallback.notifyShowToast(device, "Wi-Fi Connection Start");
        }
        PhoneManager phoneManager = getCurrPhoneManager();
        if (phoneManager != null) {
            phoneManager.notifyWifiConnectStatus(mac, status, txMac, reason);
        }
    }

    /**
     * Notify< Bluetooth with other devices disconnected >
     * Notify DeviceMirrorManager that a Bluetooth device is disconnected.
     *
     * @param device The BluetoothDevice class of AOSP
     * @param status 1 - connected, 2 - disconnected
     */
    public void notifyOtherBtDevicesStatus(BluetoothDevice device, int status) {
        if (UNITTEST) {
            //For Unit test only
            mNotifyOtherBtDevicesStatus = true;
            return;
        }
        if (device == null) {
            LogUtil.error(TAG, "BluetoothDevice is null !");
        }
    }

    /**
     * Notify< The device with lowest priority is deleted >
     * Notify DeviceMirrorManager that a Bluetooth paired device is deleted.
     *
     * @param device The BluetoothDevice class of AOSP
     */
    public void notifyBtDeviceDeleted(BluetoothDevice device) {
        if (UNITTEST) {
            //For Unit test only
            mNotifyBtDeviceDeleted = true;
            return;
        }
        if (device == null) {
            LogUtil.error(TAG, "BluetoothDevice is null !");
        }
    }

    /**
     * Notify< Bluetooth visible for pairing & connecting>
     * Notify DeviceMirrorManager that Bluetooth of HU is ready to be paired and connected.
     *
     * @param scanMode BluetoothAdapter.
     *                 int SCAN_MODE_NONE =20;
     *                 int SCAN_MODE_CONNECTABLE=21;
     *                 int SCAN_MODE_CONNECTABLE_DISCOVERABLE=22;
     */
    public void notifyBtVisibleStatus(int scanMode) {
        if (UNITTEST) {
            //For Unit test only
            mNotifyBtVisibleStatus = true;
            return;
        }
    }

    /**
     * Notify< Phone state change>
     * Notify DeviceMirrorManager that phone call state changes.
     *
     * @param callstate
     *         true: Phone is active;
     *         false: Phone is idle;
     */
    public void notifyPhoneCallState(boolean callstate) {
        if (mAndroidAutoManager != null) {
            mAndroidAutoManager.notifyPhoneCallState(callstate);
        }
    }

    /**
     * Notify< Bluetooth pairing request (MAC) >
     * Notfy DeviceMirrorManager when there is a Bluetooth device requests to pair with HU.
     *
     * @param mac     The MAC address of device which requests to pair with HU
     * @param passKey The passkey used to authenticate with device
     */
    public void notifyBluetoothPairingRequest(String mac, String passKey) {
        if (UNITTEST) {
            //For Unit test only
            mNotifyBluetoothPairingRequest = true;
            return;
        }
    }

    /**
     * Notify< Bluetooth HFP is connected (MAC) >
     * Notify DeviceMirrorManager that Bluetooth HFP is connected with a device.
     *
     * @param device The BluetoothDevice class of AOSP
     */
    public void notifiyBluetoothHfpConnected(BluetoothDevice device) {
        if (UNITTEST) {
            //For Unit test only
            mNotifyBluetoothHfpConnected = true;
            return;
        }
        if (device == null) {
            LogUtil.error(TAG, "BluetoothDevice is null !");
        }
    }

    /**
     * Notify< Bluetooth service discovery (Inquiry) done >
     * Notify the DeviceMirrorManager that the discovery of Bluetooth device is finished.
     */
    public void notifyBtDiscoveryFinished() {
        if (mAndroidAutoManager != null) {
            mAndroidAutoManager.notifyBtDiscoveryFinished();
        }
        if (UNITTEST) {
            //For Unit test only
            mNotifyBtDiscoveryFinished = true;
            return;
        }
    }

    /**
     * Notify< Bluetooth disconnected >
     * Notify DeviceMirrorManager that the Bluetooth is disconnected or not after CarPlay
     * requests disableBluetooth.
     *
     * @param device The BluetoothDevice class of AOSP
     * @param status 0 - success, -1 - failure
     */
    public void notifyBtDisconnected(BluetoothDevice device, int status) {
        if (UNITTEST) {
            //For Unit test only
            mNotifyBtDisconnected = true;
            return;
        }
        if (device == null) {
            LogUtil.error(TAG, "BluetoothDevice is null !");
        }

        PhoneManager phoneManager = getCurrPhoneManager();
        if (phoneManager != null) {
            phoneManager.notifyBtDisconnected(device, status);
        }
    }

    /**
     * The method of init Notification Controller.
     */
    private void initNotificationController(Context context) {
        mNotificationController = NotificationController.getInstance();
        mNotificationController.init(context);
    }

    /**
     * Requirement from Diag  (1) Device SW Version
     * Get the SW version of the connected device which is currently active (the session is
     * established) as CarPlay, AndroidAuto or CarLife.
     *
     * @return null : No connected device, not null : the SW version of the connected device
     */
    public String getSoftwareVersion() {
        if (UNITTEST) {
            //For Unit test only
            mGetSoftwareVersion = true;
            return null;
        }
        DeviceMirrorDevice connectedDevice = getConnectedDevice();
        String version = "" ;
        if (connectedDevice != null) {
            if (connectedDevice.isAapMode()) {
                version = Const.VERSION_AAP;
            } else if (connectedDevice.isCarPlayMode())  {
                version = Const.VERSION_CP;
            } else if (connectedDevice.isCarLifeMode()) {
                version = Const.VERSION_CL;
            }
        }
        LogUtil.info(TAG,"getSoftwareVersion version :" + version);
        return version;
    }

    /**
     * Requirement from Diag  (2) Connection Status
     * Get the current active status of CarPlay, AndroidAuto or CarLife. (the session is
     * established or not).
     *
     * @return null : No connected device, not null : the current active device
     */
    public DeviceMirrorDevice getConnectedDevice() {
        if (UNITTEST) {
            //For Unit test only
            mGetConnectedDevice = true;
            return null;
        }
        DeviceMirrorDevice connectedDevice = getActivitedDeviceExceptIpod();
        LogUtil.info(TAG, "getConnectedDevice connectedDevice:" + connectedDevice);
        return connectedDevice;
    }

    /**
     * Requirement from Diag  (2) Connection Status
     * Get the current active status of CarPlay, AndroidAuto or CarLife. (the session is
     * established or not).
     *
     * @return null : No connected device, not null : the current active device
     */
    public DeviceMirrorDevice getConnectedDeviceDmmInner() {
        if (UNITTEST) {
            //For Unit test only
            mGetConnectedDevice = true;
            return null;
        }
        DeviceMirrorDevice connectedDevice = getActivitedDeviceExceptIpod();

        if (connectedDevice == null) {
            if ((getCurrentDevice() != null) && (getCurrentDevice()
                .getCurrentMode() == DeviceMirrorConst
                .DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber())) {

                connectedDevice = getCurrentDevice();

            }
        }

        LogUtil.info(TAG, "getConnectedDeviceDmmInner connectedDevice:" + connectedDevice);
        return connectedDevice;
    }

    /**
     * OOBParing complete
     * Notify DeviceMirrorManager that the Bluetooth OOB pair is completed.
     *
     * @param device The BluetoothDevice class of AOSP
     * @param status 0 - success, -1 - failure
     */
    public void notifyOobPairComplete(BluetoothDevice device, int status) {
        PhoneManager phoneManager = getCurrPhoneManager();
        if (phoneManager != null) {
            phoneManager.notifyOobPairComplete(device, status);
        }

        if (UNITTEST) {
            //For Unit test only
            mNotifyOobPairComplete = true;
            return;
        }
        if (device == null) {
            LogUtil.error(TAG, "BluetoothDevice is null !");
        }
    }

    /**
     * Notify< Wi-Fi AP is setup (SSID, Password)>
     * Wi-Fi AP is setup (SSID, Password).
     *
     * @param wifiAp Wifi AP info
     */
    public void notifyWifiApInfo(WifiConfiguration wifiAp) {
        LogUtil.error(TAG, "notifyWifiApInfo mIsReqCreateWiFiAp is:"
            + mIsReqCreateWiFiAp);
        if (UNITTEST) {
            //For Unit test only
            mNotifyWifiApInfo = true;
            return;
        }
        if (wifiAp == null) {
            LogUtil.error(TAG, "wifiAp is null !");
            return;
        }

        LogUtil.info(TAG, "WifiAP SSID : " + wifiAp.SSID
            + " apChannel: " + wifiAp.apChannel);
        mIsNotifyWifiInfo = true;
        if (wifiAp.apChannel < MIN_WIFI_5G_AP_CHANNEL) {
            mIsCpWifiChannels5g = false;
            if (mCarPlayManager != null) {
                mCarPlayManager.setWifiChannel5g(false);
            }
        } else {
            mIsCpWifiChannels5g = true;
            if (mCarPlayManager != null) {
                mCarPlayManager.setWifiChannel5g(true);
            }
        }

        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "wifiAp phoneManager:" + phoneManager);
        WifiAccessPoint wifiAccessPoint = new WifiAccessPoint(mContext);
        mWifiConnectInfo = wifiAccessPoint.createWifiConnectInfo(wifiAp);

        if (mCarPlayManager != null) {
            mCarPlayManager.notifiCarPlayWifiChannelSetupFinish(wifiAp);
        }
        if (mIsReqCreateWiFiAp) {
            mIsReqCreateWiFiAp = false;
            if (phoneManager != null) {
                phoneManager.notifiWifiChannelSetupFinish(mWifiConnectInfo, true);
            }
        } else {
            if (phoneManager != null) {
                phoneManager.updateWifiApInfo(mWifiConnectInfo);
            }
        }

        boolean isBtEnabled = false;
        BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
        if (adapter != null) {
            isBtEnabled = adapter.isEnabled();
        }
        LogUtil.info(TAG, "notifyWifiApInfo mIsCpWifiChannels5g is:" + mIsCpWifiChannels5g
            + " mIsListenForWirelessReceive:" + mIsListenForWirelessReceive
            + " mIsBtTurnOn:" + mIsBtTurnOn
            + " isBtEnabled:" + isBtEnabled);
        if (mIsListenForWirelessReceive && (mIsBtTurnOn || isBtEnabled)) {
            connectAfterListenForWirelessDevice();
        }
        LogUtil.info(TAG, "notifyWifiApInfo mIsMdReqConnectWirelessAa:" + mIsMdReqConnectWirelessAa
                + " mIsMdWifiStartTimeout:" + mIsMdWifiStartTimeout
                + " mIsAaWaitWifiApInfo:" + mIsAaWaitWifiApInfo);
        if (mIsMdReqConnectWirelessAa && !mIsMdWifiStartTimeout
                && mIsAaWaitWifiApInfo) {
            mIsAaWaitWifiApInfo = false;
            if (mAndroidAutoManager != null) {
                mAndroidAutoManager.notifyMdWirelessAaStart(mWaitWifiInfoAaDevice);
            }
            if (mWaitWifiInfoAaDevice != null) {
                // add for CACAQ-15745,CMS already call listenForWirelessDeviceMdReq,
                // but DMM do not get wifiInfo,So DMM wait wifiInfo,now DMM get wifiInfo,
                // and MD request do not timeout,DMM call listenForWirelessDevice to start connect.
                listenForWirelessDevice(mWaitWifiInfoAaDevice, true);
            } else {
                mIsMdReqConnectWirelessAa = false;
                LogUtil.info(TAG, "notifyWifiApInfo mWaitWifiInfoAaDevice is null");
            }
        }
    }

    /**
     * Returns the device list in memory.
     *
     * @return The device list in memory.
     */
    public List<DeviceMirrorDevice> getMemoryDeviceList() {
        if (UNITTEST) {
            //For Unit test only
            mGetMemoryDeviceList = true;
            return null;
        }
        List<DeviceMirrorDevice> deviceList = null;
        if (mDeviceManager != null) {
            deviceList = new ArrayList<DeviceMirrorDevice>();
            ConcurrentHashMap deviceMap = mDeviceManager.getDeviceStatusList();
            if (deviceMap != null) {
                Iterator<DeviceMirrorDevice> iterator = deviceMap.keySet().iterator();
                while (iterator.hasNext()) {
                    DeviceMirrorDevice linkDevice = iterator.next();
                    deviceList.add(linkDevice);
                }
            }
        }
        return deviceList;
    }


    /**
     * Returns the device whether in local database.
     *
     * @param linkDevice The Usb Device.
     * @return true:in local database,false:not.
     */
    public boolean checkDeviceInDeviceList(DeviceMirrorDevice linkDevice) {
        boolean isInDeviceList = false;
        if (mDeviceManager != null) {
            isInDeviceList = mDeviceManager.checkDeviceInDeviceList(linkDevice);
        }
        return isInDeviceList;
    }


    public DeviceMonitor getDeviceMonitor() {
        return mDeviceMonitor;
    }

    public DeviceManager getDeviceManager() {
        return mDeviceManager;
    }

    public PhoneManager getCarPlayManager() {
        return mCarPlayManager;
    }

    public AapWireController getAapWireController() {
        return mAapWireController;
    }


    public CarPlayWireController getCpWireController() {
        return mCpWireController;
    }

    public AapWirelessController getAapWirelessController() {
        return mAapWirelessController;
    }

    public CarPlayWirelessController getCpWirelessController() {
        return mCpWirelessController;
    }

    public IpodWireController getIpodWireController() {
        return mIpodWireController;
    }

    public IapController getIapController() {
        return mIapController;
    }

    /**
     * Notify< Bluetooth with other devices disconnected >
     * Notify DeviceMirrorManager that other Bluetooth devices are disconnected by
     * disconnectOtherBtDevices function.
     *
     * @param disconnectDevices The list of Bluetooth MAC address
     *                          disconnected by disconnectOtherBtDevices function.
     */
    public void notifyBtDevicesDisconnected(String[] disconnectDevices) {
        if (UNITTEST) {
            //For Unit test only
            mNotifyBtDevicesDisconnected = true;
            return;
        }
        // TODO
    }

    /**
     * Notify to get usb ncm port name form ModeController.
     *
     * @param device The current device. See [DeviceMirrorDevice] sheet for details.
     */
    public String getNcmIfname(int deviceId) {
        String usbNcmIfname = null;

        usbNcmIfname = getUsbNcmIfname(deviceId);
        // LogUtil.debug(TAG, "getNcmIfname usbNcmIfname = " + usbNcmIfname
        //    + " deviceId = " + deviceId);
        if (usbNcmIfname != null) {
            // ncmIfname = "1:usb0"
            // ncmIfname split.
            String[] sourceStrArray = usbNcmIfname.split("usb");
            if (sourceStrArray.length >= 2) {
                try {
                    int usbPort = Integer.parseInt(sourceStrArray[1]);
                    mCarPlayManager.upCarPlayNetInf(usbPort);
                } catch (NumberFormatException exception) {
                    LogUtil.debug(TAG, "getNcmIfname format is wrong");
                }
            } else {
                LogUtil.debug(TAG, "getNcmIfname format length is wrong");
            }
        }

        return usbNcmIfname;
    }

    /**
     * Notify < Finish reseting USB bus ( Dev:A) >
     * Notify the ConnectionManager that the resetting of USB bus is finished.
     *
     * @param device The current device. See [DeviceMirrorDevice] sheet for details.
     */
    public void resetUsbFinished(DeviceMirrorDevice device) {
        LogUtil.debug(TAG, "resetUsbFinished unset: " + device);
        synchronized (mReconnectingLock) {
            LogUtil.info(TAG,"resetUsbFinished mCallConnectInUsbReset:" + mCallConnectInUsbReset);
            LogUtil.info(TAG,"resetUsbFinished :" + mCallConnectInUsbResetDevice);
            if (mCallConnectInUsbReset
                && mCallConnectInUsbResetDevice != null) {
                PhoneController phoneController = getCurrentPhoneController(mCallConnectInUsbResetDevice);
                if (phoneController != null) {
                    List<DeviceMirrorDevice> currDeviceList = getCurrDeviceList();
                    LogUtil.info(TAG, "phoneController startConnect after reset USB finished");
                    phoneController.startConnect(mCallConnectInUsbResetDevice, currDeviceList);
                }
                mCallConnectInUsbResetDevice = null;
                mCallConnectInUsbReset = false;
            }
        }
        //  for modify unplug usb when reset usb
        if (null != device) {
            if (device.isCarLifeMode()) {
                boolean isConnect = isDeviceConnectUsb(device);
                LogUtil.info(TAG, "resetUsbFinished isConnect: " + isConnect);
                if (!isConnect) {
                    cancelPopup(PopupWindowType.CL_CONNECT_FAILED);
                    cancelPopup(PopupWindowType.CL_CONNECT_LOST);
                }
            } else {
                LogUtil.info(TAG, "resetUsbFinished current mode is not carlife");
            }
        }
    }

    /**
     * getDeviceInfoByDeviceId.
     */
    public DeviceMirrorDevice getDeviceInfoByDeviceId(int deviceId) {
        DeviceMirrorDevice linkDevice = new DeviceMirrorDevice();
        if (mConnectionManagementServiceManager != null) {
            List<DeviceInformation> deviceInformationList = mConnectionManagementServiceManager
                .getDevicesByQuery(new DeviceQuery().fromId(deviceId));
            for (DeviceInformation device : deviceInformationList) {
                if (device != null) {
                    if (device.getId() == deviceId) {
                        UsbDevice usbDevice = mConnectionManagementServiceManager.getUsbDeviceById(deviceId);
                        linkDevice.setDeviceId(deviceId);
                        linkDevice.setUsbDevice(usbDevice);
                        // linkDevice.setPortNo(portNo);
                        return linkDevice;
                    }
                }
            }
        }

        return null;
    }

    /**
     * IConnectionManagementServiceListener.
     */
    private IConnectionManagementServiceListener.Stub mCmsListener =
        new IConnectionManagementServiceListener.Stub() {
        @Override
        public void onUsbDeviceAttach(int devId, UsbDevice device,
            boolean isRoleSwitchOrReset,
            int portNum) {
            LogUtil.info(TAG, "onUsbDeviceAttach --- devId: " + devId
                + ", device: " + (device != null ? device.getSerialNumber() : "null")
                + ", isRoleSwitchOrReset: " + isRoleSwitchOrReset
                + ", portNum: " + portNum);
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            LogUtil.info(TAG, "onUsbDeviceAttach --- UsbDevice: " + device);

            LinkController.this.onUsbDeviceAttach(devId, device, isRoleSwitchOrReset, portNum);
        }

        @Override
        public void onUsbDeviceDetach(int devId, UsbDevice device,
            boolean isRoleSwitchOrReset,
            int portNum) {
            LogUtil.info(TAG, "onUsbDeviceDetach --- devId: " + devId
                + ", device: " + (device != null ? device.getSerialNumber() : "null")
                + ", isRoleSwitchOrReset: " + isRoleSwitchOrReset
                + ", portNum: " + portNum);
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            LinkController.this.onUsbDeviceDetach(devId, device, isRoleSwitchOrReset, portNum);
        }

        @Override
        public void onBluetoothDeviceAttach(int devId, BluetoothDevice device) {
            LogUtil.info(TAG, "onBluetoothDeviceAttach --- device: " + device);
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            LinkController.this.onBluetoothDeviceAttach(device);
        }

        @Override
        public void onBluetoothDeviceDetach(int devId, BluetoothDevice device) {

        }


        @Override
        public void notifyWifiApInfo(WifiConfiguration config, int status) {
            LogUtil.info(TAG, "notifyWifiApInfo --- status: " + status);
            if (status == Constants.WIFI_AP_STATE_DISABLED) {
                mWifiConnectInfo = null;
                if (mCarPlayManager != null) {
                    mCarPlayManager.notifiCarPlayWifiChannelSetupFinish(null);
                }
                return;
            }

            if (status != Constants.WIFI_AP_STATE_ENABLED) {
                mWifiConnectInfo = null;
                LogUtil.info(TAG, "Wifi AP is not enabled, ignore the notify");
                return;
            }

            LogUtil.info(TAG, "notifyWifiApInfo --- config: " + config);
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            LinkController.this.notifyWifiApInfo(config);
        }

        /**
         * use {@link #notifyWifiApClientConnected} and
         * {@link #notifyWifiApClientDisconnected} instead.
         */
        @Override
        @Deprecated
        public void notifyWifiConnectStatus(String mac, int status) {
            LogUtil.info(TAG, "notifyWifiConnectStatus --- mac: " + mac + " status : " + status);
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
        }

        /**
         * Notify about connected device to local hotspot.
         *
         * @param mac of device
         * @param txMac can be HU's MAC or telephone's MAC
         */
        @Override
        public void notifyWifiApClientConnected(String mac, String txMac) {
            LogUtil.info(TAG, "notifyWifiApClientConnected --- mac: " + mac + " txMac:" + txMac);
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            LinkController.this.notifyWifiConnectStatus(mac, WIFI_CONNECTED, txMac, CONNECT_NO_REASON);
        }

        /**
         * Notify about disconnected device from a local hotspot
         *
         * @param mac of device
         * @param txMac can be HU's MAC or telephone's MAC
         * @param reason of disconnecting from a local hotspot. The values can be
         * {@link Constants.DISCONNECT_REASON_OOR} or {@link Constants.DISCONNECT_REASON_DISASSOCIATION}
         */
        @Override
        public void notifyWifiApClientDisconnected(String mac, String txMac, int reason) {
            LogUtil.info(TAG, "notifyWifiApClientDisconnected --- mac: " + mac
                + " txMac : " + txMac + " reason " + reason);
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            LinkController.this.notifyWifiConnectStatus(mac, WIFI_DISCONNECTED, txMac, reason);

        }

        @Override
        public void notifyOtherBtDevicesStatus(String devices) {

        }

        @Override
        public void changedDeviceList(DeviceEvent event) {
        }

        @Override
        public void notifyBtDeviceDeleted(BluetoothDevice device) {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            BluetoothController.getInstance().notifyBtDeviceDeleted(device);
        }

        @Override
        public void notifyBtVisibleStatus(int scanMode) {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            BluetoothController.getInstance().notifyBtVisibleStatus(scanMode);
        }

        @Override
        public void notifyBluetoothPairingRequest(String mac, String passKey) {
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            BluetoothController.getInstance()
                    .notifyBluetoothPairingRequest(mac, passKey);
        }

        @Override
        public void notifyBluetoothHfpConnected(BluetoothDevice device) {

        }

        @Override
        public void notifyDiscoveryFinished() {
            LogUtil.info(TAG, "notifyDiscoveryFinished is invoke ");
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            notifyBtDiscoveryFinished();
        }

        @Override
        public void notifyBtDisconnected(BluetoothDevice device, int status) {
            LogUtil.info(TAG, "notifyBtDisconnected device: " + device.getName() + " status : "
                    + status);
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            LinkController.this.notifyBtDisconnected(device, status);
        }

        @Override
        public void notifyOobPairComplete(BluetoothDevice device, int status) {
            LogUtil.info(TAG, "notifyOobPairComplete device: " + device.getName() + " status : "
                    + status);
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            LinkController.this.notifyOobPairComplete(device, status);
        }

        @Override
        public void notifyOtherBtDevicesDisconnected() {
            LogUtil.info(TAG,"notifyOtherBtDevicesDisconnected");
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            BluetoothController.getInstance().notifyOtherBtDevicesDisconnected();
        }

        @Override
        public void changedDeviceStatus(int deviceId, int reason, DeviceInformation info) {

        }

        @Override
        public void notifyProjectionDone() {

        }

        @Override
        public void notifyActFail(int deviceId) {
            LogUtil.info(TAG, "notifyActDeviceFailed deviceId: " + deviceId);
        }

        @Override
        public void notifyAboutSuccessfulBluetoothPairingRequest(String mac) {
            LogUtil.info(TAG, "notifyAboutSuccessfulBluetoothPairingRequest mac: " + mac);
        }

        @Override
        public void requestCapabilitiesUpdate(int deviceId,
                IConnectionManagementServiceCallback callback) {
            LogUtil.info(TAG, "requestCapabilitiesUpdate deviceId: " + deviceId
                    + ", callback: " + callback);
            if (!mIsVehiclePowerStart) {
                LogUtil.info(TAG, "vehicle power not start, so do nothing!");
                return;
            }
            if (callback != null) {
                mCmsCallback = callback;

                if (BluetoothAdapter.getDefaultAdapter().isEnabled()) {
                    LinkController.this.requestCapabilitiesUpdate(deviceId);
                } else {
                    LogUtil.info(TAG, "BT has not enabled yet, wait for BT enable.");
                    mCapabilitiesDeviceId = deviceId;
                }
            }
        }

        @Override
        public void notifyRequestCapabilitiesUpdateDone(int deviceId, int status) {
            LogUtil.info(TAG, "notifyRequestCapabilitiesUpdateDone deviceId: " + deviceId
                    + ", status: " + status);
        }
    };

    private IConnectionManagementServiceCallback mCmsCallback;

    public void initConnectionManagementManager(ConnectionManagementServiceManager cmm) {
        mConnectionManagementServiceManager = cmm;
        mConnectionManagementServiceManager.registerListener(mCmsListener);
        // Get supported wifi ap channels
        mAaWifiChannels5g = mConnectionManagementServiceManager.getSupportedWiFiChannels(
            WifiModes.WIFI_ANDROID_AUTO_5GHZ, true);
        if (mAaWifiChannels5g != null) {
            LogUtil.debug(TAG, "Get supported AA wifi channels: "
                + Arrays.toString(mAaWifiChannels5g));
            toStartRfcommServer();
        } else {
            LogUtil.debug(TAG, "The HU doesn't support AA wifi channel");
        }
        mCpWifiChannels5g = mConnectionManagementServiceManager.getSupportedWiFiChannels(
            WifiModes.WIFI_CARPLAY_5GHZ, true);
        if (mCpWifiChannels5g != null) {
            LogUtil.debug(TAG, "Get supported CP 5G wifi channels: "
                + Arrays.toString(mCpWifiChannels5g));
            // CACDF-61268, need check autual channel number.
            if ((mCpWifiChannels5g.length > 0) && (mCarPlayManager != null)) {
                mCarPlayManager.setWifiChannel5g(true);
            }
            toStartCarPlayRfcommServer();
        } else {
            mIsCpWifiChannels5g = false;
            LogUtil.debug(TAG, "The HU doesn't support CP 5G wifi channel");
        }
        mCpWifiChannels2g = mConnectionManagementServiceManager.getSupportedWiFiChannels(
            WifiModes.WIFI_CARPLAY_2_4GHZ, true);
        if (mCpWifiChannels2g != null) {
            LogUtil.debug(TAG, "Get supported CP 2G wifi channels: "
                + Arrays.toString(mCpWifiChannels2g));
            toStartCarPlayRfcommServer();
        } else {
            LogUtil.debug(TAG, "The HU doesn't support CP 2G wifi channel");
        }
    }

    /**
     * show mirror hmi.
     *
     * @param mode
     *         the last mode.{@link DeviceMirrorMode.HmiLastMode}
     */
    public void showMirrorHmi(DeviceMirrorConst.HmiLastMode mode) {
        PhoneManager phoneManager = getCurrPhoneManager();
        if (phoneManager != null) {
            LogUtil.info(TAG, "showMirrorHMI mode : " + mode);
            phoneManager.showMirrorHmi(mode);

            DeviceMirrorDevice connectedDevice = getActivitedDeviceExceptIpod() ;
            if (connectedDevice != null) {
                LogUtil.info(TAG, "showMirrorHMI connectedDevice : " + connectedDevice);
                if (connectedDevice.getCurrentMode()
                    == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
                    ResourceManager.getInstance().showCarLifeProjectionScreen(true);
                } else if (connectedDevice.isCarPlayMode()) {
                    ResourceManager.getInstance()
                    .showProjectionScreen(true, mScreenWidth, mScreenHeight);
                }
                // Don't show projection screen for AA since AA will show it by itself.
            } else {
                DeviceMirrorDevice frxDevice = getFrxDevice();
                if (frxDevice != null) {
                    LogUtil.info(TAG, "showMirrorHMI show Frx popup window: " + frxDevice);
                    removePopupWindow(mPopupId);
                    mPopupId = showPopupWindow(frxDevice);
                }
            }
        }
    }

    private boolean isFirstConnAap(int deviceId) {
        boolean isFirst = true;
        LogUtil.info(TAG, "isFirstConnAap deviceId:" + deviceId);
        if (mConnectionManagementServiceManager != null) {
            DeviceInformation deviceInformation = mConnectionManagementServiceManager
                    .getDeviceInformation(deviceId);
            if (deviceInformation != null) {
                String extraData = deviceInformation
                        .getExtraData(Const.NAME_AAP_CONNECT);
                LogUtil.info(TAG, "isFirstConnAap deviceId:"
                        + deviceId + " extraData:" + extraData);
                if (Const.VALUE_AAP_CONNECT.equals(extraData)) {
                    isFirst = false;
                }
            }
        }
        return isFirst;
    }

    /**
     * CACDF-43596.
     * get ncm usb name.
     */
    private String getUsbNcmIfname(int deviceId) {
        String usbNcmIfname = null;
        if (mConnectionManagementServiceManager != null) {
            DeviceInformation deviceInformation = mConnectionManagementServiceManager
                    .getDeviceInformation(deviceId);
            if (deviceInformation != null) {
                usbNcmIfname = deviceInformation
                        .getExtraData(USB_NCM_IFNAME);
                LogUtil.info(TAG, "getUsbNcmIfname deviceId:"
                        + deviceId + " getUsbNcmIfname:" + usbNcmIfname);
            }
        }
        return usbNcmIfname;
    }

    /**
     * CACAQ-19055.
     * get the wifi mac address of the save cp device.
     */
    private String getCpClientMacAddr(int deviceId) {
        String saveCpWifiMacAddr = null;
        if (mConnectionManagementServiceManager != null) {
            DeviceInformation deviceInformation = mConnectionManagementServiceManager
                    .getDeviceInformation(deviceId);
            if (deviceInformation != null) {
                saveCpWifiMacAddr = deviceInformation
                        .getExtraData(Const.WIFI_MAC_ADDR_CP_CONNETED);
                LogUtil.info(TAG, "getCpClientMacAddr deviceId:"
                        + deviceId + " getCpClientMacAddr:" + saveCpWifiMacAddr);
            }
        }
        return saveCpWifiMacAddr;
    }

    private void forceResetAp(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "forceResetAp");

        mConnectionManagementServiceManager.stopWifiAp();
        SystemClock.sleep(WAIT_TIME_BEFORE_RESTART_WIFI_AP);
        setupWifiApForce(device);
    }

    /**
     * CACDF-147915.
     * After wireless CP disconnection,force reset ap.
     * but have 1 sec delay between "WiFi OFF" to "WiFi ON".
     */
    private void delayForceResetAp(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "delayForceResetAp");

        mConnectionManagementServiceManager.stopWifiAp();
        Message message = new Message();
        message.what = Const.MESSAGE_SETUP_WIFI_AP;
        message.obj = device;
        sendMessageDelayed(message, Const.TIME_DELAY_ONE_SECOND_SETUP_WIFI_AP);
    }

    private void notifyMissedCall(String displayName) {
        LogUtil.info(TAG, "notifyMissedCall");
        if (isMissedCallEnable()) {
            PopupWindowManager.getInstance().notifyMissedCall(displayName);
        }
    }

    /**
     * CACAQ-19055.
     * Save the wifi mac address of the cp device being connected.
     */
    public void saveCpClientMacAddrRecv(byte[] clientMac, int deviceId) {
        LogUtil.info(TAG, "saveCpClientMacAddrRecv" + Arrays.toString(clientMac));
        LogUtil.info(TAG, "saveCpClientMacAddrRecv deviceId:" + deviceId);
        if (mConnectionManagementServiceManager != null) {
            mConnectionManagementServiceManager.setDeviceExtraData(
                    deviceId, Const.WIFI_MAC_ADDR_CP_CONNETED, Arrays.toString(clientMac));
        }
    }

    private void cancelShowMissedCall() {
        LogUtil.info(TAG, "cancelShowMissedCall");
        PopupWindowManager.getInstance().cancelShowMissedCall();
    }

    private void saveConnAapValue(int deviceId) {
        LogUtil.info(TAG, "setFirstConnAap deviceId:" + deviceId);
        if (mConnectionManagementServiceManager != null) {
            mConnectionManagementServiceManager.setDeviceExtraData(
                    deviceId, Const.NAME_AAP_CONNECT, Const.VALUE_AAP_CONNECT);
        }
    }

    private boolean checkIsFirstConnCp(int deviceId) {
        boolean isFirst = true;
        LogUtil.info(TAG, "isFirstConnCp deviceId:" + deviceId);
        if (mConnectionManagementServiceManager != null) {
            DeviceInformation deviceInformation = mConnectionManagementServiceManager
                    .getDeviceInformation(deviceId);
            if (deviceInformation != null) {
                String extraData = deviceInformation
                        .getExtraData(Const.NAME_CP_CONNECT);
                LogUtil.info(TAG, "isFirstConnCp deviceId:"
                        + deviceId + " extraData:" + extraData);
                if (Const.VALUE_CP_CONNECT.equals(extraData)) {
                    isFirst = false;
                }
            }
        }
        return isFirst;
    }

    private boolean checkIsFirstWirelessCpConn(int deviceId) {
        boolean isFirst = true;
        LogUtil.info(TAG, "checkIsFirstWirelessCpConn deviceId:" + deviceId);
        if (mConnectionManagementServiceManager != null) {
            DeviceInformation deviceInformation = mConnectionManagementServiceManager
                    .getDeviceInformation(deviceId);
            if (deviceInformation != null) {
                String extraData = deviceInformation
                        .getExtraData(Const.NAME_WIRELESS_CP_CONNECT);
                LogUtil.info(TAG, "checkIsFirstWirelessCpConn deviceId:"
                        + deviceId + " extraData:" + extraData);
                if (Const.VALUE_WIRELESS_CP_CONNECT.equals(extraData)) {
                    isFirst = false;
                }
            }
        }
        return isFirst;
    }

    private void saveDeviceSerialNumber(String serialNumber,
                DeviceMirrorDevice linkDevice) {
        if (null != linkDevice) {
            int deviceId = linkDevice.getDeviceId();
            LogUtil.info(TAG, "saveDeviceSerialNumber deviceId:" + deviceId);
            if (mConnectionManagementServiceManager != null) {
                LogUtil.info(TAG, "saveDeviceSerialNumber setDeviceExtraData serialNumber:"
                    + serialNumber);
                mConnectionManagementServiceManager.setDeviceExtraData(deviceId,
                        Constants.DeviceInfoKey.USB_ID, serialNumber);

                // CACDF-139055
                // when mergeDevice called, but current connect device is not carplay, it won't to mergeDevice acturally.
                // So call mergeDevice again here, because saveDeviceSerialNumber maybe called later than mergeDevice.
                if (linkDevice.getBluetoothDevice() != null) {
                    List<DeviceInformation> deviceInformations = mConnectionManagementServiceManager
                            .getDevicesByQuery(new DeviceQuery()
                                    .isConnected(Constants.ConnectionMethodKey.CONN_USB));
                    for (DeviceInformation information : deviceInformations) {
                        String usbSerialNum = information.getExtraData(Constants.DeviceInfoKey.USB_ID);
                        if (!TextUtils.isEmpty(usbSerialNum) && usbSerialNum.equals(serialNumber)) {
                            String btName = linkDevice.getBluetoothDevice().getName();
                            String mac = linkDevice.getBluetoothDevice().getAddress();
                            LogUtil.info(TAG, "device usb(" + information.getId() + ") already connected, try to mergeDevice "
                                    + btName + " (" + mac + ")");
                            mergeDevice(information.getId(), btName, mac, null);
                            break;
                        }
                    }
                }
            }
        }
    }

    private String getDeviceSerialNumber(int deviceId) {
        LogUtil.info(TAG, "getDeviceSerialNumber deviceId: " + deviceId);
        String extraData = null;
        if (mConnectionManagementServiceManager != null) {
            DeviceInformation deviceInformation = mConnectionManagementServiceManager
                    .getDeviceInformation(deviceId);
            if (deviceInformation != null) {
                extraData = deviceInformation
                        .getExtraData(Constants.DeviceInfoKey.USB_ID);
                LogUtil.info(TAG, "getDeviceSerialNumber extraData:" + extraData);
            }
        }
        return extraData;
    }

    /**
     * CACDF-77340 / CACDF-77426
     * Add to judge need to disconnect when connect new device.
     * @param newDevice
     *     device of the connecting new device
     * @param oldDevice
     *     device of the connected device
     * @return true : Disconnect old device, false : not disconnect old device.
     */
    public boolean isNeedDisconnectWhenConnectNew(DeviceMirrorDevice newDevice,
            DeviceMirrorDevice oldDevice) {
        boolean ret = true;
        String currentDeviceSerialNumber = null;
        String connectingDeviceserialNumber = null;
        if (newDevice == null) {
            LogUtil.info(TAG, "isNeedDisconnectWhenConnectNew newDevice is null");
            return false;
        }

        connectingDeviceserialNumber = getDeviceSerialNumber(newDevice.getDeviceId());
        if (connectingDeviceserialNumber == null && newDevice.isWireLink()) {
            if (newDevice.getUsbDevice() != null) {
                connectingDeviceserialNumber = newDevice.getUsbDevice().getSerialNumber();
            }
        }
        if (connectingDeviceserialNumber == null) {
            LogUtil.info(TAG, "isNeedDisconnectWhenConnectNew connectingDeviceserialNumber is null diconnect ipod");
            return ret;
        } else {
            if (oldDevice != null) {
                if (oldDevice.getUsbDevice() != null) {
                    currentDeviceSerialNumber = oldDevice.getUsbDevice().getSerialNumber();
                }
                if (currentDeviceSerialNumber != null && connectingDeviceserialNumber != null
                    && currentDeviceSerialNumber.equals(connectingDeviceserialNumber)) {
                    LogUtil.info(TAG, "isNeedDisconnectWhenConnectNew check same device");
                    ret = true;
                } else {
                    LogUtil.info(TAG, "isNeedDisconnectWhenConnectNew do not have same device");
                    ret = false;
                }
            }
            LogUtil.info(TAG, "isNeedDisconnectWhenConnectNew connecting new device ret:" + ret);
            return ret;
        }
    }

    private void saveConnCpValue(int deviceId) {
        LogUtil.info(TAG, "setFirstConnCp deviceId:" + deviceId);
        if (mConnectionManagementServiceManager != null) {
            mConnectionManagementServiceManager.setDeviceExtraData(
                    deviceId, Const.NAME_CP_CONNECT, Const.VALUE_CP_CONNECT);
        }
    }

    private void saveFirstConnectVauleForWirelessCp(int deviceId) {
        LogUtil.info(TAG, "saveFirstConnectVauleForWirelessCp deviceId : " + deviceId);
        if (mConnectionManagementServiceManager != null) {
            mConnectionManagementServiceManager.setDeviceExtraData(
                    deviceId, Const.NAME_WIRELESS_CP_CONNECT, Const.VALUE_WIRELESS_CP_CONNECT);
        }
    }

    private boolean isLastVideoMode(DeviceMirrorDevice device) {
        boolean isLastVideo = false;
        if (device != null && device.isAapMode()) {
            ResourceConst.LastVideoMode lastVideoMode
                    = ResourceManager.getInstance().getLastVideoMode();
            LogUtil.info(TAG, "isLastVideoMode lastVideoMode:" + lastVideoMode);
            if (lastVideoMode == ResourceConst.LastVideoMode.PROJECTION_MODE) {
                isLastVideo = true;
            }
        }
        return isLastVideo;
    }

    private void showLastVideo(DeviceMirrorDevice device) {
        if (device != null) {
            if (mPopupId != -1) {
                removePopupWindowDelay(mPopupId,Const.REMOVE_POPUP_TIMEOUT);
            }
            if (device.isCarPlayMode()) {
                LogUtil.info(TAG, "Not launch CarPlay HMI automatically");
                return;
            }

            if (device.getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE
                        .toNumber()) {
                LogUtil.info(TAG, "showLastVideo show carlife");
                ResourceManager.getInstance().showCarLifeProjectionScreen(true);
                return;
            }
            boolean autoConnect = device.isAutoConnect();
            boolean isWirelessConnect = device.isWireLessLink();
            LogUtil.info(TAG, "showLastVideo auto connect: " + autoConnect
                + " Last wire:" + mLastConnectWiredAa
                + " curr wireless:" + isWirelessConnect);
            if (mLastConnectWiredAa && isWirelessConnect) {
                mLastConnectWiredAa = false;
                if (autoConnect && isLastVideoMode(device) && device.isAapMode()) {
                    LogUtil.info(TAG, "showLastVideo wireless AA show in background");
                    return;
                }
            }
            if (isFirstConnAap(device.getDeviceId())) {
                LogUtil.info(TAG, "First connect Aap show Hmi");
                // CACAQ-5668 modify do not show Hmi
                // CACDF-22362 show hmi on first connect
                ResourceManager.getInstance()
                    .showProjectionScreen(true, mScreenWidth, mScreenHeight);
                saveConnAapValue(device.getDeviceId());
            } else if (isLastVideoMode(device)) {
                LogUtil.info(TAG, "Show Last Video mode");
                ResourceManager.getInstance()
                    .showProjectionScreen(true, mScreenWidth, mScreenHeight);
            }
        }
    }

    /**
     * get vehicle data.
     * @param dataConfig out config.
     */
    public void getVehicleDataConfig(IapDeviceConfig dataConfig) {
        VehicleDataProvider vehicle = VehicleDataProvider.getInstance(mContext);
        dataConfig.setAccessoryName(vehicle.getAccessoryName());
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
     * Merge of two identical devices into one.
     *
     * @param devName
     *            paired device name
     * @param devMac
     *            paired device MAC address
     * @param mode
     *            merge device mode: enum DeviceMirrorMode
     */
    public void mergeDevice(String devName, String devMac, int mode) {
        DeviceMirrorDevice connectedDevice = getCurrentDevice();
        LogUtil.info(TAG,"mergeDevice getCurrentDevice() : " + connectedDevice);
        if (connectedDevice != null) {
            String mac = null;
            if (devMac != null) {
                mac = devMac.toUpperCase();
            }
            if ((connectedDevice.getBluetoothDevice() == null
                    || connectedDevice.getBluetoothDevice().getAddress().toUpperCase()
                            .equals(mac))
                            && (connectedDevice.getCurrentMode() == mode
                            || (connectedDevice.getSupportMode() & mode) == mode)) {
                mergeDevice(connectedDevice.getDeviceId(), devName, mac, null);
            } else {
                LogUtil.info(TAG, "mergeDevice is not the same devices ! ");
            }
            if (connectedDevice.isAapMode()) {
                mLastAaBtMac = devMac;
                LogUtil.info(TAG, "Last AA BT mac changed to (on merge) " + mLastAaBtMac);
            }
        }
    }

    /**
     * update bt device name.
     *
     * @param devName
     *            paired device name
     * @param devMac
     *            paired device MAC address
     */
    public void updateBtDevice(String devName, String devMac) {
        LogUtil.info(TAG,"updateBtdevice devName : " + devName + "devMac : " + devMac);
        String mac = null;
        if (devMac != null) {
            mac = devMac.toUpperCase();
        }
        if (mConnectionManagementServiceManager != null) {
            AddBtDeviceResult result = mConnectionManagementServiceManager
                    .addBtDevice(devName,mac);
            if (result == null) {
                LogUtil.info(TAG, "the updateBtdevice AddBtDeviceResult is null! ");
                return;
            }
        }
    }

    /**
     * Merge of two identical devices into one.
     *
    * @param deviceId
     *            connected deviceId
     * @param devName
     *            paired device name
     * @param devMac
     *            paired device MAC address
     * @param serialNumber
     *            the serialNumber of the device
     */
    private void mergeDevice(int deviceId, String devName, String devMac, String serialNumber) {
        String mac = null;
        if (devMac != null) {
            mac = devMac.toUpperCase();
        }
        if (serialNumber == null) {
            if (mConnectionManagementServiceManager != null) {
                int addDeviceId = getDeviceIdByBluetoothMac(mac);
                if (addDeviceId < 0) {
                    AddBtDeviceResult result = mConnectionManagementServiceManager
                            .addBtDevice(devName,mac);
                    if (result == null) {
                        LogUtil.info(TAG, "the mergeDevice AddBtDeviceResult is null! ");
                        return;
                    }
                    addDeviceId = result.getDeviceId();
                }
                LogUtil.info(TAG, "BT device devName : " + devName + " devMac : " + mac);
                LogUtil.info(TAG, "addDeviceId : " + addDeviceId + " deviceId : " + deviceId);
                if (addDeviceId != deviceId) {
                    boolean resultb = mConnectionManagementServiceManager.mergeDevices(mac,
                            deviceId);
                    LogUtil.info(TAG, "mergeDevice devMac : " + mac + " deviceId : " + deviceId
                            + " result : " + resultb);
                } else {
                    LogUtil.info(TAG, "the devices is merged: " + devName + " devMac : " + mac);
                }
            }
        } else {
            if (mConnectionManagementServiceManager != null) {
                List<DeviceInformation> list = mConnectionManagementServiceManager
                        .getDevicesByQuery(new DeviceQuery());
                for (DeviceInformation device : list) {
                    if (device != null) {
                        String tempSerial = device.getExtraData(Constants.DeviceInfoKey.USB_ID);
                        if (serialNumber.equals(tempSerial)) {
                            LogUtil.info(TAG, "has this device : " + serialNumber
                                    + " usb deviceId : " + device.getId());
                            if (device.getId() != deviceId) {
                                boolean resultb = mConnectionManagementServiceManager.mergeDevices(
                                        mac, device.getId());
                                //add 181228 Using DeviceList of DeviceManager
                                DeviceMirrorDevice connectedDevice = getCurrentDevice();
                                if (connectedDevice != null) {
                                    connectedDevice.setDeviceId(device.getId());
                                    updateDeviceStatus(connectedDevice, null, null);
                                    //CACDF-14507 CarPlay Wireless connection may not be possible.
                                    PhoneManager currPhoneManager = getCurrPhoneManager();
                                    if (currPhoneManager != null) {
                                        currPhoneManager.updateDeviceId(device.getId());
                                    }
                                }
                                LogUtil.info(TAG, "mergeDevice devMac : " + mac
                                        + " usb deviceId : " + device.getId() + " result : "
                                        + resultb);
                            } else {
                                LogUtil.info(TAG, "the devices is merged: " + serialNumber
                                        + " devMac : " + mac);
                            }
                            return;
                        }
                    }
                }
                if (serialNumber.equalsIgnoreCase("unknown")) {
                    LogUtil.info(TAG, "Unusual serial return, devName : " + devName
                        + " deviceId : " + deviceId + " serialNumber : " + serialNumber);
                    return;
                }
                mConnectionManagementServiceManager.setDeviceExtraData(deviceId,
                        Constants.DeviceInfoKey.USB_ID, serialNumber);
                LogUtil.info(TAG, "setDeviceExtraData devName : " + devName + " deviceId : "
                        + deviceId + " serialNumber : " + serialNumber);
            }
        }
    }

    /**
     * Set device capability.
     *
     * @param deviceId
     *            is a device id
     * @param capability
     *            is a capability key
     */
    public void setCapability(int deviceId, String capability) {
        if (capability == null) {
            LogUtil.warning(TAG, "setCapability with null");
            return;
        }
        String strUnsetCapability = "";
        if (capability.indexOf(DeviceInformation.DeviceCapability.CAP_CARPLAY) >= 0
                || capability.indexOf(DeviceInformation.DeviceCapability.CAP_USB_IPOD) >= 0
                || capability.indexOf(DeviceInformation.DeviceCapability.CAP_CARLIFE) >= 0
                || capability.indexOf(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO) >= 0
                || capability.indexOf(Const.MTP) >= 0) {
            // Clear previous capabilities if any
            strUnsetCapability = DeviceInformation.DeviceCapability
                .CAP_USB_IPOD + " " + DeviceInformation.DeviceCapability
                .CAP_CARPLAY + " " + DeviceInformation.DeviceCapability.CAP_CARLIFE + " "
                + DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO + " "
                + Const.MTP;
        } else if (DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO.equals(capability)
            || DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY.equals(capability)) {
            if (mConnectionManagementServiceManager != null) {
                if (!capability.isEmpty()) {
                    mConnectionManagementServiceManager.setCapability(deviceId, capability);
                    LogUtil.info(TAG, "setCapability deviceId:" + deviceId + " capability: " + capability);
                    return;
                }
            }
        } else {
            strUnsetCapability = capability;
        }
        if (mConnectionManagementServiceManager != null) {
            if (!capability.isEmpty()) {
                mConnectionManagementServiceManager.changeCapability(deviceId, capability, strUnsetCapability);
                LogUtil.info(TAG, "changeCapability deviceId:" + deviceId + " capability: " + capability
                    + " uncapability:" + strUnsetCapability);
            } else {
                unsetCapability(deviceId, strUnsetCapability);
            }
        }
    }

    /**
     * UnSet device capability.
     *
     * @param deviceId
     *            is a device id
     * @param capability
     *            is a capability key
     */
    public void unsetCapability(int deviceId, String capability) {
        if (mConnectionManagementServiceManager != null) {
            mConnectionManagementServiceManager.unsetCapability(deviceId, capability);
            LogUtil.info(TAG, "unsetCapability deviceId:" + deviceId + " unsetCapability " + capability);
        }
    }

    private int showPopupWindow(DeviceMirrorDevice device) {
        return ResourceManager.getInstance().showPopupWindow(device);
    }

    private void removePopupWindow(int popupId) {
        DeviceMirrorDevice linkDevice = getConnectedDevice();
        LogUtil.info(TAG, "in removePopupWindow is " + linkDevice
            + " popupId:" + popupId);
        if (linkDevice != null && linkDevice.getCurrentMode()
                == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
            Message message = new Message();
            message.what = Const.MESSAGE_CANCEL_CL_CONNECTING_POPUP;
            if (mHander != null) {
                mHander.sendMessageDelayed(message, Const.SHOW_CL_CONNECT_SUCCESS_DURATION);
            }
        } else {
            LogUtil.info(TAG, "removePopupWindow remove delay show loading message:" + popupId + " mLoadingPopupId:"
                    + mLoadingPopupId);
            removeMessage(Const.MESSAGE_DELAY_SHOW_LOADING_POPUP);
        }

        ResourceManager.getInstance().cancelCurrentPopupWindow();
        mPopupId = -1;
        mLoadingPopupId = -1;
    }

    private void removePopupWindowDelay(int popupId,long timeMillions) {
        Message message = Message.obtain();
        message.what = Const.MESSAGE_REMOVE_POPUP;
        message.arg1 = popupId;
        if (mHander != null) {
            mHander.sendMessageDelayed(message,timeMillions);
        }
    }

    /**
     * Show one button message.
     * @param message Popup message.
     * @return popupId.
     */
    private int showOneButtonPopup(String msgResId, String msgStr) {
        LogUtil.info(TAG, "showOneButtonPopup remove delay show loading message");
        removeMessage(Const.MESSAGE_DELAY_SHOW_LOADING_POPUP);
        return ResourceManager.getInstance().showOneButtonPopup(msgResId, msgStr);
    }

    /**
     * Initialize the launch of SmartProjection.
     */
    public void initSystemStart(boolean isAppRestart) {
        mIsInitSystemStart = true;
        if (mIsWaitResetUsbFlg && isAppRestart) {
            LogUtil.error(TAG, "on app restart, finish reset usb thread!");
            cleanResetUsbFlg();
        }
        VehicleDataProvider.getInstance(mContext).reInitVcpu();
        // set device mode for iAP
        initDeviceModeInfo();
        checkUsbHostMode();
        /**
            CACDF-135657 The configuration of vehicle data provider is not completed after the vehicle started
         */
        if (mIsVehicleDataStart) {
            requestDeviceInformation();
        } else {
            mIsNeedRequestDeviceInfo = true;
            LogUtil.info(TAG, "Vehicle Data not start");
        }
    }

    private void checkUsbHostMode() {
        int storePortNum = getUsbPortNum();
        LogUtil.info(TAG, "checkUsbHostMode storePortNum: " + storePortNum);
        if (storePortNum != -1) {
            if (mConnectionManagementServiceManager != null) {
                List<DeviceInformation> deviceInformationList = mConnectionManagementServiceManager
                        .getDevicesByQuery(new DeviceQuery()
                                .isConnected(Constants.ConnectionMethodKey.CONN_USB));
                LogUtil.info(TAG,
                        "checkUsbHostMode getDevicesByQuery size : " + deviceInformationList.size());
                try {
                    for (DeviceInformation deviceInfo : deviceInformationList) {
                        if (deviceInfo != null) {
                            int deviceId = deviceInfo.getId();
                            int portNo = getPortNoViaDeviceId(deviceId);
                            LogUtil.info(TAG, "checkUsbHostMode portNo: " + portNo);
                            if (portNo == storePortNum) {
                                return;
                            }
                        }
                    }
                } catch (Exception ex) {
                    LogUtil.error(TAG, "checkUsbHostMode fail :" + ex);
                }
            } else {
                LogUtil.info(TAG, "checkUsbHostMode init mConnectionManagementServiceManager failed!");
            }
            DeviceMirrorDevice linkDevice = new DeviceMirrorDevice();
            linkDevice.setPortNo(storePortNum);
            requestActionToCms(linkDevice, 0, SWITCH_MODE_HOST_GENERAL);
            clearUsbPortNum();
        }
    }

    private void requestDeviceInformation() {
        if (mConnectionManagementServiceManager != null) {
            List<DeviceInformation> deviceInformationList = mConnectionManagementServiceManager
                    .getDevicesByQuery(new DeviceQuery()
                            .isConnected(Constants.ConnectionMethodKey.CONN_USB));
            LogUtil.info(TAG,
                    "requestDeviceInformation getDevicesByQuery size : " + deviceInformationList.size());
            try {
                for (DeviceInformation device : deviceInformationList) {
                    if (device != null) {
                        int deviceId = device.getId();
                        UsbDevice usbDevice = mConnectionManagementServiceManager
                                .getUsbDeviceById(deviceId);
                        DeviceMirrorDevice linkDevice = new DeviceMirrorDevice();
                        linkDevice.setUsbDevice(usbDevice);
                        if (mAapWireController != null
                            && mAapWireController.checkAndroidDevice(linkDevice)) {
                            if (!mAapWireController.checkAaKeyAndCapability()) {
                                LogUtil.info(TAG, "requestDeviceInformation AA key is not install");
                                mNeedCheckAaDevice = true;
                                continue;
                            }
                        }
                        // get device port No
                        // use new interface to get port number;
                        int portNo = getPortNoViaDeviceId(deviceId);
                        onUsbDeviceAttach(deviceId, usbDevice, false, portNo);
                    }
                }
            } catch (Exception ex) {
                LogUtil.error(TAG, "requestDeviceInformation fail :" + ex);
            }
        } else {
            LogUtil.info(TAG, "requestDeviceInformation init mConnectionManagementServiceManager is null!");
        }
    }

    private void requestAaDeviceInformation() {
        mNeedCheckAaDevice = false;
        if (mConnectionManagementServiceManager != null) {
            List<DeviceInformation> deviceInformationList = mConnectionManagementServiceManager
                    .getDevicesByQuery(new DeviceQuery()
                            .isConnected(Constants.ConnectionMethodKey.CONN_USB));
            LogUtil.info(TAG,
                    "requestAaDeviceInformation getDevicesByQuery size : " + deviceInformationList.size());
            try {
                for (DeviceInformation device : deviceInformationList) {
                    if (device != null) {
                        int deviceId = device.getId();
                        UsbDevice usbDevice = mConnectionManagementServiceManager
                                .getUsbDeviceById(deviceId);
                        DeviceMirrorDevice linkDevice = new DeviceMirrorDevice();
                        linkDevice.setUsbDevice(usbDevice);
                        if (mAapWireController != null
                            && mAapWireController.checkAndroidDevice(linkDevice)) {
                            if (mAapWireController.checkAaKeyAndCapability()) {
                                // get device port No
                                // use new interface to get port number;
                                int portNo = getPortNoViaDeviceId(deviceId);
                                onUsbDeviceAttach(deviceId, usbDevice, false, portNo);
                            }
                        }
                    }
                }
            } catch (Exception ex) {
                LogUtil.error(TAG, "requestAaDeviceInformation fail :" + ex);
            }
        } else {
            LogUtil.info(TAG, "requestAaDeviceInformation init mConnectionManagementServiceManager is null!");
        }
    }

    /**
     * Request Update device capability.
     *
     * @param deviceId
     *            is a device id
     */
    public void requestCapabilitiesUpdate(int deviceId) {
        mCapabilitiesDeviceId = -1;
        if (mConnectionManagementServiceManager != null) {
            DeviceInformation device = mConnectionManagementServiceManager
                    .getDeviceInformation(deviceId);
            LogUtil.info(TAG, "requestCapabilitiesUpdate getDeviceInformation : " + device);
            if (device != null) {
                String mac = device.getExtraData(Constants.DeviceInfoKey.BT_ADDRESS);
                BluetoothDevice btDevice = null;
                try {
                    btDevice = BluetoothAdapter.getDefaultAdapter()
                            .getRemoteDevice(mac);
                } catch (IllegalArgumentException exception) {
                    LogUtil.warning(TAG, "requestCapabilitiesUpdate IllegalArgumentException");
                }
                if (btDevice != null) {
                    DeviceMirrorDevice linkDevice = new DeviceMirrorDevice();
                    linkDevice.setDeviceId(deviceId);
                    linkDevice.setBluetoothDevice(btDevice);
                    linkDevice.setCurrentMode(DeviceMirrorConst.DeviceMirrorMode
                            .DEVICE_MIRROR_MODE_CARPLAY.toNumber());
                    linkDevice.setStatus(DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_INIT
                            .ordinal());
                    linkDevice.setLinkType(DeviceMirrorConst.DeviceMirrorType
                            .DEVICE_MIRROR_TYPE_WIRELESS.ordinal());
                    if (mCpWirelessController.checkSupportDevice(linkDevice)) {
                        mNeedUpdateCapabilityDev = linkDevice.getDeviceId();
                        ((CarPlayManager) mCarPlayManager).reqUpdateWirelessCapability(linkDevice,
                            false);
                        LogUtil.info(TAG, "reqUpdateWirelessCapability linkDevice : " + linkDevice);
                    } else {
                        LogUtil.info(TAG,
                                "reqUpdateWirelessCapability checkSupportDevice not support : "
                                        + linkDevice);
                        notifyrequestCapabilitiesUpdateResult(Constants.SUCCESS_STATUS);
                    }
                } else {
                    LogUtil.info(TAG, "requestCapabilitiesUpdate has not this btDevice : "
                            + deviceId);
                    notifyrequestCapabilitiesUpdateResult(Constants.FAILURE_STATUS);
                }
            } else {
                LogUtil.info(TAG, "requestCapabilitiesUpdate has not this decive : " + deviceId);
                notifyrequestCapabilitiesUpdateResult(Constants.FAILURE_STATUS);
            }
        }
    }

    private void notifyrequestCapabilitiesUpdateResult(int result) {
        if (mCmsCallback != null) {
            LogUtil.info(TAG, "notifyrequestCapabilitiesUpdateResult result : " + result);
            try {
                mCmsCallback.onFinish(result);
            } catch (RemoteException ex) {
                LogUtil.error(TAG, "#onFinish remote exception "
                    + ex.getMessage());
            }
        }
    }

    private int getDeviceIdByMac(String mac) {
        if (mConnectionManagementServiceManager != null && mac != null) {
            List<DeviceInformation> list = mConnectionManagementServiceManager
                    .getDevicesByQuery(new DeviceQuery().eqBTMac(mac));
            for (DeviceInformation device : list) {
                String tempMac = device.getExtraData(Constants.DeviceInfoKey.BT_ADDRESS);
                if (mac.equals(tempMac)) {
                    int deviceId = device.getId();
                    LogUtil.info(TAG, "getDeviceIdByMac deviceId:" + deviceId + " mac: " + mac);
                    return deviceId;
                }
            }
            AddBtDeviceResult result = mConnectionManagementServiceManager.addBtDevice("", mac);
            if (result != null) {
                int addDeviceId = result.getDeviceId();
                LogUtil.info(TAG, "getDeviceIdByMac addDeviceId deviceId:" + addDeviceId
                     + " mac: " + mac);
                return addDeviceId;
            }
        }
        return -1;
    }


    /**
     * clean Reset Usb Flg.
     *
     */
    private void cleanResetUsbFlg() {
        LogUtil.info(TAG,"cleanResetUsbFlg");
        mIsWaitResetUsbFlg = false;
    }


    /**
     * Favorite changed for CarPlay Device.
     *
     */
    public void changeFavorite() {
        PhoneManager phoneManager = getCurrPhoneManager();
        if (phoneManager != null) {
            phoneManager.changeFavorite();
        }
    }

    /**
     * Start Carplay PhoneCall from Ipc.
     *
     */
    public void startCpPhoneCallFromIpc(int id, int type, int row) {
        PhoneManager phoneManager = getCurrPhoneManager();
        if (phoneManager != null) {
            phoneManager.startCpPhoneCallFromIpc(id, type, row);
        }
    }

    /**
     * get recent list for phone widget.
     *
     */
    public List<RecentListItem> getCpRecentList() {
        PhoneManager phoneManager = getCurrPhoneManager();
        if (phoneManager != null) {
            return phoneManager.getCpRecentList();
        }
        return null;
    }

    /**
     * get favorite list for phone widget.
     *
     */
    public List<FavoriteListItem> getCpFavoriteList() {
        PhoneManager phoneManager = getCurrPhoneManager();
        if (phoneManager != null) {
            return phoneManager.getCpFavoriteList();
        }
        return null;
    }

    /**
     * start phone call when touched in widget.
     * @param type call type.
     * @param row touched row in widget.
     */
    public void startCpPhoneCallFromWidget(int type, int row) {
        PhoneManager phoneManager = getCurrPhoneManager();
        if (phoneManager != null) {
            phoneManager.startCpPhoneCallFromWidget(type, row);
        }
    }

    /**
     * CMS notify DMM bt support change.
     * @param deviceId Device ID.
     * @param profileArray  BT support profile.
     */
    public void notifyBtSupportChange(int deviceId, int[] profileArray) {
        /* LogUtil.info(TAG, "notifyBtSupportChange deviceId: " + deviceId);
        DeviceMirrorDevice currentDevice = getConnectedDeviceExceptIpod();
        boolean isProjectionScreen = ResourceManager.getInstance().getShowingFlag();
        LogUtil.info(TAG, "notifyBtSupportChange currentDevice: " + currentDevice
                    + " isProjectionScreen: " + isProjectionScreen);
        if (currentDevice != null && deviceId == currentDevice.getDeviceId()) {
            if (profileArray != null && profileArray.length > 0) {
                for (int profile : profileArray) {
                    if (profile == PROFILE_HFP_CAP) {
                        LogUtil.info(TAG, "notifyBtSupportChange profile: " + profile);
                        if (!mCaretState && isProjectionScreen) {
                            setCpAaCaretState(CARET_UP, false);
                        }
                        break;
                    }
                }
            }
        }*/
    }

    /**
     * Show or close Carlife loading popup.
     * @param show Show or Close Carlife loading popup.
     */
    public void controlClLoadingPopup(boolean show) {
        LogUtil.info(TAG, "controlClLoadingPopup show: " + show);
        if (show) {
            showPopup(PopupWindowType.CL_CONNECTING);
        } else {
            cancelPopup(PopupWindowType.CL_CONNECTING);
        }
    }

    /**
     * User click seconadry popup.
     */
    public void clickSecondaryPopup() {
        boolean isProjectionScreen = ResourceManager.getInstance().getShowingFlag();
        LogUtil.info(TAG, "clickSecondaryPopup isProjectionScreen: " + isProjectionScreen
                        + " mCaretState: " + mCaretState);
        if (isProjectionScreen && mCaretState) {
            if (mCurrentCaretStatus == CARET_UP) {
                setCpAaCaretState(CARET_DOWN, false);
            } else if (mCurrentCaretStatus == CARET_DOWN) {
                setCpAaCaretState(CARET_UP, false);
            }
        }
    }

    /**
     * Play next SmartProjection music.
     */
    public void next() {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "next phoneManager : " + phoneManager);
        if (phoneManager != null) {
            phoneManager.next();
        }
    }

    /**
     * Play previous SmartProjection music.
     */
    public void previous() {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "previous phoneManager : " + phoneManager);
        if (phoneManager != null) {
            phoneManager.previous();
        }
    }

    /**
     * Play or pause SmartProjection music.
     */
    public void playOrPause() {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "playOrPause phoneManager : " + phoneManager);
        if (phoneManager != null) {
            phoneManager.playOrPause();
        }
    }

    /**
     * Get SmartProjection music static.
     *
     * @returnSmartProjection music static.
     */
    public int getMusicStatus() {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "getMusicStatus phoneManager : " + phoneManager);
        if (phoneManager != null) {
            return phoneManager.getMusicStatus();
        }
        return DeviceMirrorConst.MusicStatus.MUSIC_STATUS_NOT_START.ordinal();
    }

    /**
     * Play SmartProjection music through CarPlay HID.
     */
    public void hidPlay() {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "hidPlay phoneManager");
        if (phoneManager != null) {
            phoneManager.hidPlay();
        }
    }

    /**
     * Play SmartProjection music.
     */
    public void play() {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "play phoneManager : " + phoneManager);
        if (phoneManager != null) {
            phoneManager.play();
        }
    }

    /**
     * Pause SmartProjection music.
     */
    public void pause() {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "pause phoneManager : " + phoneManager);
        if (phoneManager != null) {
            phoneManager.pause();
        }
    }

    /**
     * Fast forward music.
     */
    public void fastForward() {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "fastForward phoneManager : " + phoneManager);
        if (phoneManager != null) {
            phoneManager.fastForward();
        }
    }

    /**
     * Fast forward music.
     */
    public void fastRewind() {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "fastRewind phoneManager : " + phoneManager);
        if (phoneManager != null) {
            phoneManager.fastRewind();
        }
    }

    /**
     * Stop FF or FR.
     */
    public void stopFastForwardOrRewind() {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "stopFastForwardOrRewind phoneManager : " + phoneManager);
        if (phoneManager != null) {
            phoneManager.stopFastForwardOrRewind();
        }
    }

    /**
     * Change shuffle mode.
     */
    public void changeShuffle() {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "changeShuffle phoneManager : " + phoneManager);
        if (phoneManager != null) {
            phoneManager.changeShuffle();
        }
    }

    /**
     * Get shuffle mode.
     */
    public int getShuffleMode() {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "getShuffleMode phoneManager : " + phoneManager);
        if (phoneManager != null) {
            return phoneManager.getShuffleMode();
        }
        return -1;
    }

    /**
     * Change repeate mode.
     */
    public void changeRepeat() {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "changeRepeat phoneManager : " + phoneManager);
        if (phoneManager != null) {
            phoneManager.changeRepeat();
        }
    }

    /**
     * Get repeate mode.
     */
    public int getRepeatMode() {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "getRepeatMode phoneManager : " + phoneManager);
        if (phoneManager != null) {
            return phoneManager.getRepeatMode();
        }
        return -1;
    }

    /**
     * Switch Projection Popup is shown.
     *
     * @param press
     *     0: shown
     *     1: dismiss because of x
     *     2: dismiss because of No
     *     3: dismiss because of Yes
     *     4: dismiss because of other reasons
     */
    public void switchDevPopupAction(int press) {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "switchDevPopupAction phoneManager : " + phoneManager);
        if (phoneManager != null) {
            phoneManager.switchDevPopupAction(press);
        }

        LogUtil.info(TAG, "switchDevPopupAction mIsRecFinishActivity : " + mIsRecFinishActivity
                           + " press : " + press);
        boolean isShowing = ResourceManager.getInstance().getShowingFlag();
        LogUtil.info(TAG, "switchDevPopupAction isShowing : " + isShowing
                           + " mIsNeedShowAfterSwitch : " + mIsNeedShowAfterSwitch);
        if (press == SWITCH_POPUP_SHOW && isShowing) {
            mIsNeedShowAfterSwitch = true;
            return;
        }
        if (mIsRecFinishActivity
            && (press == SWITCH_POPUP_X || press == SWITCH_POPUP_NO)
            && mIsNeedShowAfterSwitch) {
            DeviceMirrorDevice device = getCurrentDevice();
            if (device != null) {
                int currentMode = device.getCurrentMode();
                LogUtil.info(TAG, "switchDevPopupAction currentMode : " + currentMode);
                if (currentMode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()
                    || currentMode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
                    showMirrorHmi(DeviceMirrorConst.HmiLastMode.MIRROR_DEFAULT);
                }
            }
        }
        mIsNeedShowAfterSwitch = false;
    }

    /**
     * Play next SmartProjection music.
     *
     * param press:
     *     0: release
     *     1: press
     */
    public void nextCarPlay(int press) {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "nextCarPlay phoneManager : " + phoneManager);
        if (phoneManager != null) {
            phoneManager.nextCarPlay(press);
        }
    }

    /**
     * Play previous SmartProjection music.
     *
     * param press:
     *     0: release
     *     1: press
     */
    public void previousCarPlay(int press) {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "previousCarPlay phoneManager : " + phoneManager);
        if (phoneManager != null) {
            phoneManager.previousCarPlay(press);
        }
    }

    /**
     * Play SmartProjection music.
     *
     * param press:
     *     0: release
     *     1: press
     */
    public void playCarPlay(int press) {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "playCarPlay phoneManager : " + phoneManager);
        if (phoneManager != null) {
            phoneManager.playCarPlay(press);
        }
    }

    /**
     * Pause SmartProjection music.
     *
     * param press:
     *     0: release
     *     1: press
     */
    public void pauseCarPlay(int press) {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "pauseCarPlay phoneManager : " + phoneManager);
        if (phoneManager != null) {
            phoneManager.pauseCarPlay(press);
        }
    }

    /**
     * Change shuffle mode.
     *
     * param press:
     *     0: release
     *     1: press
     */
    public void changeShuffleCarPlay(int press) {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "changeShuffleCarPlay phoneManager : " + phoneManager);
        if (phoneManager != null) {
            phoneManager.changeShuffleCarPlay(press);
        }
    }

    /**
     * Change repeate mode.
     *
     * param press:
     *     0: release
     *     1: press
     */
    public void changeRepeatCarPlay(int press) {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "changeRepeatCarPlay phoneManager : " + phoneManager);
        if (phoneManager != null) {
            phoneManager.changeRepeatCarPlay(press);
        }
    }

    /**
     * Show connection error popup .
     * @param device The remote device .
     * @param errorCode Error code refer to DeviceMirrorConst.LinkErrorCode.
     */
    private void showConnectionErrorPopup(DeviceMirrorDevice device,DeviceMirrorConst
            .DeviceMirrorStatus linkStatus,DeviceMirrorConst
                                                  .LinkErrorCode errorCode) {
        LogUtil.info(TAG,"showConnectionErrorPopup mPopupId:" + mPopupId
                + " errorCode:" + errorCode + " device:" + device);
        //Show popup when status of device is LINK_STATUS_CONNECT_ERROR
        // or LINK_STATUS_CONNECT_FAILED.
        if (device != null) {
            //CACDF-10172 Not show error popup in wireless auto connection
            //before rfcomm connected.
            LogUtil.info(TAG,"wirelessa:" + device.isWireLessLink() + " autoconnect:"
                            + device.isAutoConnect() + " mHasRfcommConnected:" + mHasRfcommConnected);
            //CACDF-16458
            boolean isAutoConnect = device.isAutoConnect();
            if (mDeviceManager != null && device.isWireLessLink()) {
                DeviceMirrorDevice targetDevice = mDeviceManager.getTargetDevice(device);
                LogUtil.info(TAG,"showConnectionErrorPopup targetDevice:" + targetDevice);
                if (targetDevice != null) {
                    isAutoConnect = targetDevice.isAutoConnect();
                }
            }
            LogUtil.info(TAG,"showConnectionErrorPopup isAutoConnect:" + isAutoConnect);
            //CACAQ-4835 Not show error or timeout popup in autoconnect mode.
            if (device.isWireLessLink() && isAutoConnect) {
                LogUtil.info(TAG,"Not show error or timeout popup in autoconnect mode");
            } else {
                if (linkStatus == DeviceMirrorConst.DeviceMirrorStatus
                        .LINK_STATUS_CONNECT_ERROR || linkStatus == DeviceMirrorConst
                        .DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED) {
                    if (linkStatus != null) {
                        device.setStatus(linkStatus.ordinal());
                    }

                    if (!device.isCarLifeMode()) {
                        removePopupWindow(mPopupId);
                        mPopupId = showPopupWindow(device);
                    }
                }
            }
        }
    }

    /**
     * Set the vehicle power start flag.
     *
     * @param isVehiclePowerStart
     *            The vehicle power start flag.
     */
    public void setVehiclePowerStart(boolean isVehiclePowerStart) {
        if (!isVehiclePowerStart) {
            LogUtil.info(TAG, "reset call state when onAppStop ! ");
            BluetoothController.getInstance().resetCallState();
        }
        mIsVehiclePowerStart = isVehiclePowerStart;
        toStartRfcommServer();
        toStartCarPlayRfcommServer();
        synchronized (mLastDeviceLock) {
            mCpLastDevice = null;
        }
    }

    /**
     * relsase SmartProjection.
     */
    public void release() {
        LogUtil.info(TAG, "VehiclePowerServiceManager onAppStop release ! ");
        // Disconnect the current SmartProjection connection.
        DeviceMirrorDevice device = getActivitedDeviceExceptIpod();
        if (device != null) {
            LogUtil.info(TAG, "SmartProjection has connected device need to disconnect : "
                    + device);
            disConnect(device, StatusConst.ConnectErrorCode.RELEASE_APP);
        }
    }

    private boolean isCarPlayMode(int mode) {
        boolean isCarPlay = false;
        int carPlayMode = DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber();
        if ((mode & carPlayMode) == carPlayMode) {
            isCarPlay = true;
        }
        return isCarPlay;
    }

    private boolean isCarLifeMode(int mode) {
        boolean isCarLifeMode = false;
        int carLifeMode = DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber();
        if ((mode & carLifeMode) == carLifeMode) {
            isCarLifeMode = true;
        }
        return isCarLifeMode;
    }

    /**
     * Jude current device if is disconnected.
     *
     */
    private boolean isCurrDeviceDisconnect() {
        boolean isDisconnect = false;
        DeviceMirrorDevice device = getCurrentDevice();
        LogUtil.info(TAG, "isCurrDeviceDisconnect : " + device);
        if (device != null) {
            int currStatus = device.getStatus();
            if (currStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_ERROR.ordinal()
                || currStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED.ordinal()
                || currStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATED.ordinal()
                || currStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATING.ordinal()) {
                isDisconnect = true;
            }
        }
        return isDisconnect;
    }

    /**
     * Reset mfi.
     *
     * @param type
     *            type
     */
    public void resetMfi(String type) {
        /*
         * Don't reset MFI chip temporarily
        if (mIapController != null) {
            try {
                LogUtil.info(TAG, "resetMfi cmd : " + type);
                mIapController.execShellCmd(type);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        */
        LogUtil.info(TAG, "Skip resetMfi cmd : " + type);
    }

    /**
     * Unsubscribe HMI Keys.
     */
    public void unsubscribeHmiKeys() {
        boolean isDisconnect = isCurrDeviceDisconnect();
        LogUtil.info(TAG, "UpdateProjectionResume false isDisconnect:" + isDisconnect);
        HardKeyManager.getInstance(mContext).updateProjectionResume(false);
        NotificationManager.getInstance(mContext).updateScreenFocusState(false, isDisconnect);
        DeviceMirrorDevice currLinkDevice = getCurrentDevice();
        if (currLinkDevice != null && currLinkDevice.getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
                .DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
            NotificationManager.getInstance(mContext).removeClMenuBarHighlighting();
        }
        if (currLinkDevice != null && (currLinkDevice.getCurrentMode()
                == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber()
                || currLinkDevice.getCurrentMode()
                == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber())
                && mCaretState) {
            setCpAaCaretState(CARET_NONE, false);
        }
    }

    /**
     * Subscribe HMI Keys.
     */
    public void subscribeHmiKeys() {
        boolean isDisconnect = isCurrDeviceDisconnect();
        LogUtil.info(TAG, "UpdateProjectionResume true isDisconnect:" + isDisconnect);
        HardKeyManager.getInstance(mContext).updateProjectionResume(true);
        NotificationManager.getInstance(mContext).updateScreenFocusState(true, isDisconnect);
        DeviceMirrorDevice currLinkDevice = getCurrentDevice();
        if (currLinkDevice != null && currLinkDevice.getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
                .DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
            NotificationManager.getInstance(mContext).highlightClMenuBar();
        }
        if (currLinkDevice != null && (currLinkDevice.getCurrentMode()
                == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber()
                || currLinkDevice.getCurrentMode()
                == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber())) {
            setCpAaCaretState(CARET_UP, true);
        }
        if (currLinkDevice != null && (currLinkDevice.getCurrentMode()
                == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber())) {
            mCarPlayManager.activityResume();
        }

    }

    /**
     * change audio source to AA/CP/CL.
     * @param mode projection mode.
     * @return change mode result.
     */
    public int changeAudioSourceTo(int mode) {
        LogUtil.info(TAG, "changeAudioSourceTo mode:" + mode);
        int ret = ResourceConst.AudioFocusReqResult
            .AUDIOFOCUS_REQUEST_FAILED.ordinal();
        ret = requestFocusbyMode(mode);
        DeviceMirrorDevice device = getActivitedDeviceExceptIpod();
        LogUtil.info(TAG, "changeAudioSourceTo device:" + device);
        if (device != null) {
            if (ret == ResourceConst.AudioFocusReqResult.AUDIOFOCUS_REQUEST_GRANTED.ordinal()
                || ret == ResourceConst.AudioFocusReqResult.AUDIOFOCUS_REQUEST_DELAYED.ordinal()) {
                if (device.getCurrentMode() == mode) {
                    return DeviceMirrorConst.RESULT_PROJECTION_CONNECTED_REQUEST_FOCUS_SUCCESS;
                } else {
                    LogUtil.info(TAG, "changeAudioSourceTo has connected device clear audio mode:"
                        + mode);
                    notifyAudioStatus(IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO,
                        null, true, mode);
                    return DeviceMirrorConst.RESULT_PROJECTION_NOT_CONNECTED_REQUEST_FOCUS_SUCCESS;
                }
            } else {
                if (device.getCurrentMode() == mode) {
                    return DeviceMirrorConst.RESULT_PROJECTION_CONNECTED_REQUEST_FOCUS_FAILED;
                } else {
                    return DeviceMirrorConst.RESULT_PROJECTION_NOT_CONNECTED_REQUEST_FOCUS_FAILED;
                }
            }
        } else {
            if (ret == ResourceConst.AudioFocusReqResult.AUDIOFOCUS_REQUEST_GRANTED.ordinal()
                || ret == ResourceConst.AudioFocusReqResult.AUDIOFOCUS_REQUEST_DELAYED.ordinal()) {
                LogUtil.info(TAG, "changeAudioSourceTo no connected device clear audio mode:"
                    + mode);
                notifyAudioStatus(IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO,
                    null, true, mode);
                return DeviceMirrorConst.RESULT_PROJECTION_NOT_CONNECTED_REQUEST_FOCUS_SUCCESS;
            } else {
                return DeviceMirrorConst.RESULT_PROJECTION_NOT_CONNECTED_REQUEST_FOCUS_FAILED;
            }
        }
    }

    /**
     * request media focus by mode.
     * @param mode projection mode.
     * @return request focus result.
     */
    private int requestFocusbyMode(int mode) {
        int ret = ResourceConst.AudioFocusReqResult
            .AUDIOFOCUS_REQUEST_FAILED.ordinal();
        if (mode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
            ret = ResourceManager.getInstance().requestAudioFocus(
                ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_MEDIA);
            LogUtil.info(TAG, "requestFocusbyMode request CP ret:" + ret);
        } else if (mode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
            ret = ResourceManager.getInstance().requestAudioFocus(
                ResourceConst.AudioFocusRequest.AUDIOFOCUS_MEDIA_GAIN);
            LogUtil.info(TAG, "requestFocusbyMode request AA ret:" + ret);
        } else if (mode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
            ret = ResourceManager.getInstance().requestAudioFocus(
                ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARLIFE_MEDIA_GAIN);
            LogUtil.info(TAG, "requestFocusbyMode request CL ret:" + ret);
        }
        return ret;
    }

    /**
     * Return deviceId of remote device.
     * @param mac The bluetooth address of remote device.
     * @return DeviceId of remote device.
     */
    public int getDeviceIdByBluetoothMac(String mac) {
        if (mConnectionManagementServiceManager != null && mac != null) {
            List<DeviceInformation> list = mConnectionManagementServiceManager
                    .getDevicesByQuery(new DeviceQuery().eqBTMac(mac));
            for (DeviceInformation device : list) {
                String tempMac = device.getExtraData(Constants.DeviceInfoKey.BT_ADDRESS);
                if (mac.equals(tempMac)) {
                    int deviceId = device.getId();
                    LogUtil.info(TAG, "getDeviceIdByMac deviceId:" + deviceId + " mac: " + mac);
                    return deviceId;
                }
            }
        }
        return -1;
    }

    /**
     * The bond state of bluetooth changed.
     * @param state bond state.
     */
    public void onBluetoothBondStateChanged(int state,BluetoothDevice device) {
        if (mAndroidAutoManager != null) {
            mAndroidAutoManager.onBluetoothBondStateChanged(state,device);
        }
    }

    /**
     * Variable to store object of Iipcmanagerserviceinterface.
     */
    private Iipcmanagerserviceinterface mIpcManagerServiceInterface;

    private ServiceConnection mServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName componentName, IBinder service) {
            LogUtil.info(TAG,"Iipcmanagerserviceinterface onServiceConnected componentName:"
                    + componentName + " service:" + (service == null));
            if (service != null) {
                mIpcManagerServiceInterface = Iipcmanagerserviceinterface.Stub.asInterface(service);
                try {
                    if (mIpcManagerServiceInterface != null) {
                        mIipcManagerTelematicRequestInterface = mIpcManagerServiceInterface
                            .getBinderForTelematicRequest();
                        if (mIipcManagerTelematicRequestInterface != null) {
                            mVehicleSetupAudioRepetition = mIipcManagerTelematicRequestInterface
                                .getStatus(IpcManagerConstants.Kind.AUDIO_REPETITION);
                            mIipcManagerTelematicRequestInterface.subscribeIpcServiceListener(
                                IpcManagerConstants.Kind.AUDIO_REPETITION,
                                mIpcMangerServiceListener);

                            mVehicleSetupPhoneRepetition = mIipcManagerTelematicRequestInterface
                                .getStatus(IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION);
                            mIipcManagerTelematicRequestInterface.subscribeIpcServiceListener(
                                IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION,
                                mIpcMangerServiceListener);

                            mVehicleSetupNaviRepetition = mIipcManagerTelematicRequestInterface
                                    .getStatus(IpcManagerConstants.Kind.NAVIGATION_REPETITION);
                            mIipcManagerTelematicRequestInterface.subscribeIpcServiceListener(
                                    IpcManagerConstants.Kind.NAVIGATION_REPETITION,
                                    mIpcMangerServiceListener);

                            LogUtil.info(TAG, "mServiceConnection"
                                    + " mVehicleSetupAudioRepetition:"
                                    + mVehicleSetupAudioRepetition
                                    + " mVehicleSetupPhoneRepetition:"
                                    + mVehicleSetupPhoneRepetition
                                    + " mVehicleSetupNaviRepetition:"
                                    + mVehicleSetupNaviRepetition);
                        }
                    }
                } catch (RemoteException remoteException) {
                    LogUtil.info(TAG,"subscribeIpcServiceListener RemoteException ");
                }
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            LogUtil.info(TAG,"Iipcmanagerserviceinterface onServiceDisconnected");
            try {
                if (mIipcManagerTelematicRequestInterface != null) {
                    mIipcManagerTelematicRequestInterface.unsubscribeIpcServiceListener(
                        IpcManagerConstants.Kind.AUDIO_REPETITION,
                        mIpcMangerServiceListener);

                    mIipcManagerTelematicRequestInterface.unsubscribeIpcServiceListener(
                        IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION,
                        mIpcMangerServiceListener);

                    mIipcManagerTelematicRequestInterface = null;
                }
            } catch (RemoteException remoteException) {
                LogUtil.info(TAG,"unsubscribeIpcServiceListener RemoteException");
            }
            mIpcManagerServiceInterface = null;
        }
    };

    /**
     * Member variable to hold the instance on IipcMangerServiceListener.
     */
    private IipcMangerServiceListener.Stub mIpcMangerServiceListener = new IipcMangerServiceListener.Stub() {
        /**
         * @brief Interface to notify data.
         * @param kind : Kind Constant
         * @param value : Telematic data.
         * @throws RemoteException : Handles remote exception
         */
        @Override
        public void notifyStatus(int kind, int value) throws RemoteException {
            LogUtil.info(TAG, "Ipc Listener notify status kind:" + kind + " value:" + value
                + " " + mVehicleSetupAudioRepetition + " " + mVehicleSetupPhoneRepetition);
            if (kind == IpcManagerConstants.Kind.AUDIO_REPETITION) {
                updateVehicleSetupRepetition(kind, value);
            }

            if (kind == IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION) {
                updateVehicleSetupRepetition(kind, value);

            }

            if (kind == IpcManagerConstants.Kind.NAVIGATION_REPETITION) {
                updateVehicleSetupRepetition(kind, value);
            }
        }

        /**
         * @brief Interface to notify data.
         * @param telematicSettingRequest : Telematic data
         * @throws RemoteException : Handles remote exception
         */
        @Override
        public void notifyAllStatus(TelematicSettingRequest telematicSettingRequest) throws RemoteException {
            LogUtil.info(TAG, "mIpcMangerServiceListener notifyAllStatus");
        }

        /**
         * @brief Telematic VehicleSetup change notify with result.
         * @param kind : Kind of Settings
         * @param value : Updated value of settings after change
         * @param requestResult : Request result
         */
        @Override
        public void notifyStatusWithRequestRes(int kind, int value, int requestResult) {
            LogUtil.info(TAG, "notifyStatusWithRequestRes kind:" + kind + " value:"
                + value + " requestResult:" + requestResult);
            if (requestResult == IpcManagerConstants.IpcRequestResult.SUCCESS
                || requestResult == IpcManagerConstants.IpcRequestResult.INITIAL_UPDATE
                || requestResult == IpcManagerConstants.IpcRequestResult.UI_UPDATE) {
                LogUtil.info(TAG, "mIpcMangerServiceListener notifyStatusWithRequestRes SUCCESS");
                updateVehicleSetupRepetition(kind, value);
            } else if (requestResult == IpcManagerConstants.IpcRequestResult.FAILURE) {
                LogUtil.info(TAG, "mIpcMangerServiceListener notifyStatusWithRequestRes FAILURE");
            } else if (requestResult == IpcManagerConstants.IpcRequestResult.REJECTION) {
                LogUtil.info(TAG, "mIpcMangerServiceListener notifyStatusWithRequestRes REJECTION");
            } else {
                LogUtil.info(TAG, "mIpcMangerServiceListener notifyStatusWithRequestRes value"
                        + requestResult);
            }
        }
    };

    private void bindIpcManagerService() {
        Intent intentIpcService = new Intent(IpcManagerConstants.ServiceInfo.PACKAGE_NAME);
        intentIpcService.setClassName(IpcManagerConstants.ServiceInfo.PACKAGE_NAME,
                IpcManagerConstants.ServiceInfo.CLASS_NAME);
        if (mContext != null) {
            mContext.bindService(intentIpcService, mServiceConnection, Context.BIND_AUTO_CREATE);
        }
    }

    private void unBindIpcManagerService() {
        if (mContext != null) {
            mContext.unbindService(mServiceConnection);
        }
    }

    private ServiceConnection mPhoneServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName componentName, IBinder service) {
            LogUtil.info(TAG,"IPhoneService onServiceConnected componentName:"
                    + componentName + " service:" + (service == null));
            if (service != null) {
                mIPhoneService = IPhoneService.Stub.asInterface(service);
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            LogUtil.info(TAG,"IPhoneService onServiceDisconnected ");
            mIPhoneService = null;
        }
    };

    private void bindPhoneService() {
        Intent intentPhoneService = new Intent(IPHONE_SERVICE_PACKAGE_NAME);
        intentPhoneService.setClassName(IPHONE_SERVICE_PACKAGE_NAME,
                IPHONE_SERVICE_NAME);
        if (mContext != null) {
            mContext.bindService(intentPhoneService, mPhoneServiceConnection, Context.BIND_AUTO_CREATE);
        }
    }

    private void unBindPhoneService() {
        if (mContext != null) {
            mContext.unbindService(mPhoneServiceConnection);
        }
    }

    private ServiceConnection mFeasureSetServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName componentName, IBinder service) {
            LogUtil.info(TAG,"mFeasureSetServiceConnection onServiceConnected componentName:"
                    + componentName + " service:" + (service == null));
            if (service != null) {
                mFeatureSetService = IFeatureSetService.Stub.asInterface(service);
            }
            LogUtil.info(TAG,"mFeatureSetService：" + mFeatureSetService);
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            LogUtil.info(TAG,"mFeatureSetService onServiceDisconnected ");
            mFeatureSetService = null;
        }
    };

    private void bindFeatureSetService() {
        Intent intentFeatureSetService = new Intent(FEATURE_SET_SERVICE_PACKAGE_NAME);
        intentFeatureSetService.setClassName(FEATURE_SET_SERVICE_PACKAGE_NAME,
            FEATURE_SET_SERVICE_SERVICE_NAME);
        if (mContext != null) {
            mContext.bindService(intentFeatureSetService, mFeasureSetServiceConnection, Context.BIND_AUTO_CREATE);
        }
    }

    private void unBindFeatureSetService() {
        if (mContext != null) {
            mContext.unbindService(mFeasureSetServiceConnection);
        }
    }

    private void unBindCmsService() {
        if (mConnectionManagementServiceManager != null) {
            LogUtil.info(TAG, "deinit mConnectionManagementServiceManager.unregisterListener !");
            mConnectionManagementServiceManager.unregisterListener(mCmsListener);
        }
    }

    private ServiceConnection mSystemSettingServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName componentName, IBinder service) {
            LogUtil.info(TAG,"ISystemSettingService onServiceConnected componentName:"
                    + componentName + " service:" + (service == null));
            try {
                if (service != null) {
                    mSystemSettingServiceInterface = ISystemSettingServiceInterface.Stub.asInterface(service);

                    if (mSystemSettingServiceListener == null) {
                        mSystemSettingServiceListener = new SystemSettingsServiceListener();
                    }
                    mSystemSettingServiceInterface.subscribeSystemSettingsListener(
                            VsmServiceInterfaceConstants.Kind.THEME_MODE, mSystemSettingServiceListener);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            LogUtil.info(TAG,"ISystemSettingService onServiceDisconnected ");
            if (mSystemSettingServiceInterface != null) {
                try {
                    mSystemSettingServiceInterface.unsubscribeSystemSettingsListener(
                            VsmServiceInterfaceConstants.Kind.THEME_MODE, mSystemSettingServiceListener);
                    mSystemSettingServiceListener = null;
                } catch (RemoteException ex) {
                    ex.printStackTrace();
                }
            }

            mSystemSettingServiceInterface = null;
        }
    };

    private void bindSystemSettingService() {
        Intent intentSystemSettingService = new Intent();
        intentSystemSettingService.setClassName(SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_PACKAGE_NAME,
                SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_PACKAGE_NAME
                        + SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_CLASS_NAME);
        if (mContext.bindService(intentSystemSettingService, mSystemSettingServiceConnection, Context
                .BIND_AUTO_CREATE)) {
            LogUtil.info(TAG,"SystemSettingService binding successful");
        } else {
            LogUtil.info(TAG,"SystemSettingService binding failed");
        }
    }

    private void unBindSystemSettingService() {
        if (mContext != null) {
            mContext.unbindService(mSystemSettingServiceConnection);
        }
    }

    private class SystemSettingsServiceListener extends ISystemSettingServiceListener.Stub {
        @Override
        public void notifyStatus(int kind, int value) {
            if (kind == VsmServiceInterfaceConstants.Kind.THEME_MODE) {
                LogUtil.info(TAG, "notifyStatus THEME_MODE kind: " + kind + " value: " + value);
                if (mCarPlayManager != null) {
                    mCarPlayManager.onConfigurationChanged();
                }
            }
        }
    }

    /**
     * get MissedCallEnable status.
     */
    public boolean isMissedCallEnable() {
        boolean isEnable = false;
        if (mSystemSettingServiceInterface != null) {
            try {
                int ret = mSystemSettingServiceInterface.getStatus(
                    SysInterfaceConstant.Kind.NOTIFICATION_MISSED_CALLS_MESSAGE);
                LogUtil.info(TAG,"isMissedCallEnable ret: " + ret);
                if (ret == MISSED_CALL_ENABLE) {
                    isEnable = true;
                }
            } catch (RemoteException remoteException) {
                LogUtil.info(TAG, "isMissedCallEnable RemoteException");
            }
        }
        LogUtil.info(TAG,"isMissedCallEnable isEnable: " + isEnable);
        return isEnable;
    }

    /**
     * @brief VehicleSetup change notification result.
     * @param kind : Kind of IpcManagerConstants
     * @param value : Notify the changed value
     */
    private void updateVehicleSetupRepetition(int kind, int value) {
        LogUtil.info(TAG, "updateVehicleSetupRepetition kind:" + kind + " value:" + value);
        if (kind == IpcManagerConstants.Kind.AUDIO_REPETITION) {
            if ((value == IPC_AUDIO_REPETITION_OFF)
                && (mVehicleSetupAudioRepetition == IPC_AUDIO_REPETITION_ON)) {
                // 7.10.4.2.1.3.2
                // For 332/250, the last service that was playing Audio before switching from "Active"
                // to "Not_Active". (332/250 will be maked sure in notityClearAudio())
                // need send ClearAudio.
                sendEmptyMessage(Const.MESSAGE_SEND_IPC_CLEAR_AUDIO);
            }
            mVehicleSetupAudioRepetition = value;
            LogUtil.info(TAG, "updateVehicleSetupRepetition mVehicleSetupAudioRepetition:"
                + mVehicleSetupAudioRepetition);
        }
        if (kind == IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION) {
            if ((value == IPC_PHONE_REPETITION_ABSENT)
                && (mVehicleSetupPhoneRepetition == IPC_PHONE_REPETITION_PRESENT)
                && VehicleDataProvider.getInstance(mContext).isPhoneInfoRepetitionBevDucatoTipoPromaster()) {
                // 7.10.6.2.1.3.1.1
                // For 332/250/356/637, when IPC_VEHICLE_SETUP.PhoneRepetition transitions from "Present"
                // to "Absent" and "Phone_Repetition" Proxi is "Present".
                // send ClearPhone for Phone Information.
                sendEmptyMessage(Const.MESSAGE_SEND_IPC_CLEAR_PHONE);
            }

            if ((value == IPC_PHONE_REPETITION_PRESENT)
                && (mVehicleSetupPhoneRepetition == IPC_PHONE_REPETITION_ABSENT)
                && VehicleDataProvider.getInstance(mContext).isPhoneBrowsingRepetition(true)) {
                // above true meaning skip mVehicleSetupPhoneRepetition check, only check other conditions.
                // 7.10.7.2.1.1
                // For 332/250/356/637, when IPC_VEHICLE_SETUP.PhoneRepetition changed from "Absent"
                // to "Preset"
                // send local phone browing list to IPC.
                mVehicleSetupPhoneRepetition = value;
                sendEmptyMessage(Const.MESSAGE_IPC_PHONE_REPETITION_CHANGED);
            }

            mVehicleSetupPhoneRepetition = value;
            LogUtil.info(TAG, "updateVehicleSetupRepetition mVehicleSetupPhoneRepetition:"
                + mVehicleSetupPhoneRepetition);

        }

        if (kind == IpcManagerConstants.Kind.NAVIGATION_REPETITION) {
            if ((value == IPC_PHONE_REPETITION_ABSENT)
                && (mVehicleSetupNaviRepetition == IPC_NAVI_REPETITION_PRESENT)
                && VehicleDataProvider.getInstance(mContext).isClearNavigationRepetition()) {
                mVehicleSetupNaviRepetition = value;
                sendEmptyMessage(Const.MESSAGE_SEND_IPC_CLEAR_NAVI);
            }
        }
    }

    private LastAudioNotify mLastAudioNotify = new LastAudioNotify() {
        @Override
        public void lastAudioMirrorId(ResourceConst.AudioId sourceId) {
            LogUtil.info(TAG, "lastAudioMirrorId sourceId: " + sourceId);
            if (sourceId == ResourceConst.AudioId.PROJECTION_CARLIFE_MEDIA) {
                notifyAudioStatusStartup(DeviceMirrorConst.DeviceMirrorMode
                    .DEVICE_MIRROR_MODE_CARLIFE.toNumber());
            } else if (sourceId == ResourceConst.AudioId.PROJECTION_CARPLAY_MEDIA) {
                notifyAudioStatusStartup(DeviceMirrorConst.DeviceMirrorMode
                    .DEVICE_MIRROR_MODE_CARPLAY.toNumber());
            } else if (sourceId == ResourceConst.AudioId.PROJECTION_AAP_MEDIA) {
                notifyAudioStatusStartup(DeviceMirrorConst.DeviceMirrorMode
                    .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber());
            }
        }
    };

    /**
     * Notify clear audio status.
     * 7.10.4.2.1.3.2
     * For 332/250, the last service that was playing Audio before switching from "Active"
     * to "Not_Active".
     * need send ClearAudio.
     */
    public void notifyClearAudio() {
        boolean hasFocus = ResourceManager.getInstance().getLastAudioFocusState();
        // true meaning skip mVehicleSetupAudioRepetition check.(actual value is OFF)
        boolean isAudioRepetition = isAudioRepetition(true);
        boolean isClearAudioRepetition = VehicleDataProvider.getInstance(mContext).isClearAudioRepetition();
        boolean isSend = isInIpcAudioPlayStatus();
        LogUtil.info(TAG, "notifyClearAudio "
            + " manager:" + (mIpcManagerServiceInterface != null)
            + " hasFocus:" + hasFocus
            + " isSend:" + isSend
            + " isAudioRepetition:" + isAudioRepetition
            + "  " + isClearAudioRepetition);
        if (isSend && hasFocus) {
            setIpcAudioPlayStatus(false);

            if ((mIpcManagerServiceInterface != null) && isAudioRepetition && isClearAudioRepetition) {
                try {
                    mIpcManagerServiceInterface.notifyAudioStatus(
                        IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO,
                        "", null, null);
                }  catch (RemoteException ex) {
                    LogUtil.info(TAG, "notifyClearAudio RemoteException");
                }
            }
        }
    }

    /**
     * Notify audio status.
     * @param sourceInfo source info.
     * @param mediaMetadata Media meta data.
     */
    public void notifyAudioStatus(int sourceInfo, ProjectionMediaMetadata mediaMetadata,
        boolean force, int mode) {
        removeMessage(Const.MESSAGE_WAIT_IPC_START);
        LogUtil.info(TAG, "notifyAudioStatus " + sourceInfo
                + " manager:" + (mIpcManagerServiceInterface != null)
                + " mode:" + mode
                + " mediaMetadata:" + (mediaMetadata == null));
        mIsForce = force;
        boolean isSend = false;
        boolean isForceClear = false;
        boolean hasFocus = ResourceManager.getInstance().getLastAudioFocusState(mode);
        if (sourceInfo == IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO) {
            isSend = isInIpcAudioPlayStatus();
            boolean isSourceChange = ResourceManager.getInstance().isAudioSourceStateChange();
            LogUtil.info(TAG,"notifyAudioStatus mBtPhoneStatus:" + mBtPhoneStatus
                + " isSend:" + isSend
                + " isChange:" + isSourceChange);
            if (isSend) {
                setIpcAudioPlayStatus(false);
                if (!isSourceChange && mBtPhoneStatus == BluetoothConst.BtPhoneStatus
                    .PHONE_STATUS_ACTIVE) {
                    isForceClear = true;
                }
            }
            if (force) {
                LogUtil.info(TAG, "notifyAudioStatus force clear, send no device");
                isSend = true;
            }
        } else if (hasFocus || force) {
            isSend = true;
            setIpcAudioPlayStatus(true);
        }
        LogUtil.info(TAG, "isSend:" + isSend + " hasFocus: " + hasFocus + " force: " + force
            + " isForceClear: " + isForceClear);
        // check according to different carlines.
        boolean isAudioRepetition = isAudioRepetition(
            mVehicleSetupAudioRepetition == IPC_AUDIO_REPETITION_ON);
        LogUtil.info(TAG, "isAudioRepetition:" + isAudioRepetition + " " + mVehicleSetupAudioRepetition
            + " name: " + (mediaMetadata != null ? mediaMetadata.getSong() : "null"));
        if (isSend && (hasFocus || force || isForceClear)) {
            if (mIpcManagerServiceInterface != null && isAudioRepetition) {
                try {
                    if (mediaMetadata == null) {
                        if (sourceInfo == IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO) {
                            int currentSource = IpcManagerConstants.MediaInfoCode.ANDROID_AUTO;
                            if (mode == DeviceMirrorConst.DeviceMirrorMode
                                .DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
                                currentSource = IpcManagerConstants.MediaInfoCode.CAR_PLAY;
                            } else if (mode == DeviceMirrorConst.DeviceMirrorMode
                                .DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
                                currentSource = IpcManagerConstants.MediaInfoCode.BAIDU_CAR_LIFE;
                            }
                            LogUtil.info(TAG, "notifyAudioStatus DEBUG_BLOCK -0");
                            // CACDF-83392 send "NO DEVICE" after disconnected only for WL/MX/598.
                            // CACDF-156150/CACDF-156164 add send "NO DEVICE" after disconnected for DT/D2/DJ/DS/RU
                            if (isNotifyIpcAudioNoDeviceInfo()) {
                                // CACDF-73257 Send "NO DEVICE" after disconnected
                                String messageStr = null;
                                messageStr = ResourceManager.getInstance().getCommonString(IPC_NO_DEVICE_INDEX);
                                String vehicleMode = VehicleDataProvider.getInstance(mContext).getVehicleMode();
                                LogUtil.info(TAG,"notifyAudioStatus messageStr:" + messageStr
                                        + " vehicleMode:" + vehicleMode);
                                if (messageStr == null) {
                                    messageStr = "NO DEVICE";
                                }
                                mIpcManagerServiceInterface.notifyAudioStatus(currentSource,
                                    messageStr, null, null);
                                LogUtil.info(TAG,"notifyAudioStatus NO DEVICE " + currentSource);
                            } else {
                                mIpcManagerServiceInterface.notifyAudioStatus(currentSource,
                                    null, null, null);
                                LogUtil.info(TAG,"notifyAudioStatus " + currentSource);
                            }
                        } else {
                            mIpcManagerServiceInterface.notifyAudioStatus(sourceInfo, "",
                                null, null);
                            LogUtil.info(TAG,"notifyAudioStatus mediametadata is null return");
                        }
                        LogUtil.info(TAG, "notifyAudioStatus DEBUG_BLOCK -0 return");
                        return;
                    }
                    LogUtil.info(TAG, "notifyAudioStatus DEBUG_BLOCK -1");
                    // LogUtil.info(TAG, "Send IPC meta data: " + mediaMetadata.toString());
                    String unKnownTranslated = "";
                    if (mContext != null) {
                        unKnownTranslated = mContext.getString(hmi.common.resources.R.string.cluster_unknown_text);
                    }

                    String artistName = mediaMetadata.getArtist();
                    String artistNameTranslated = artistName;
                    if (artistName == null || artistName.isEmpty()) {
                        artistName = "Unknown";
                        artistNameTranslated = unKnownTranslated;
                    }

                    String albumName = mediaMetadata.getAlbum();
                    if (albumName == null || albumName.isEmpty()) {
                        albumName = "Unknown";
                    }

                    String songName = mediaMetadata.getSong();
                    String songNameTranslated = songName;
                    if (songName == null || songName.isEmpty()) {
                        songName = "Unknown";
                        songNameTranslated = unKnownTranslated;
                    }

                    // LogUtil.info(TAG, "Send IPC meta data, artist:" + artistName + " album:" + albumName);
                    MetaDataInformation metaDataInfo = new MetaDataInformation();
                    metaDataInfo.setCurrentTimeMin(mediaMetadata.getCurrentTimeMin());
                    metaDataInfo.setCurrentTimeSec(mediaMetadata.getCurrentTimeSec());
                    if (mediaMetadata.getDurationSeconds() >= IPC_MAX_MEDIA_DURATION_SEC) {
                        LogUtil.info(TAG, "notifyAudioStatus DurationSeconds >= 255min, DurationSeconds:"
                                + mediaMetadata.getDurationSeconds());
                        metaDataInfo.setTotalDurMin(NOTIFY_IPX_MAX_DURATION_MIN);
                        metaDataInfo.setTotalDurSec(NOTIFY_IPX_MAX_DURATION_SEC);
                    } else {
                        metaDataInfo.setTotalDurMin(mediaMetadata.getTotalDurationMin());
                        metaDataInfo.setTotalDurSec(mediaMetadata.getTotalDurationSec());
                    }
                    metaDataInfo.setProgressBarPerc(mediaMetadata.getProgressBarPerc());
                    // CACDF-102057
                    // according to Sys3_ProSys_SoftwareSystem-Architecture_Specification_SystemFeature,
                    // notify to IPC-Manager at below condition.for different vehicle because the ipc screen
                    // or only show song tile and artist or show song tile, artist, album informaion.
                    // 226/281/521/226MCA/363/376 are in case of changed song title .
                    // 332/250/356/637 are in case of song title, artist or album changed.
                    // WL/MX/598/DT/D2/DJ/DS/RU/DT25 are in case of song title or artist changed.
                    LogUtil.info(TAG, "notifyAudioStatus DEBUG_BLOCK -2");
                    //CACSS-13458,according FeasureSet replace the Vehicle code
                    int featureId = FeatureSet.FEATURE_IPC_TYPE.getFeatureId();
                    int ipcType = 0;
                    if (mFeatureSetService != null) {
                        try {
                            ipcType = mFeatureSetService.getIntFeature(featureId);
                            LogUtil.info(TAG, "ipcType:" + ipcType);
                        } catch (RemoteException ex) {
                            LogUtil.info(TAG, "mFeatureSetService RemoteException:");
                            ex.printStackTrace();
                        }
                    }
                    LogUtil.info(TAG, "according FeasureSet to judge the audio send");
                    if (sourceInfo == IpcManagerConstants.MediaInfoCode.CAR_PLAY) {
                        LogUtil.info(TAG, "CAR_PLAY__ipcType:" + ipcType);
                        //CACSS-13458 500BEV/Tipo/Ducato/Promaster
                        if (ipcType == Const.IPC_FEASURESET_VALUE_8 || ipcType == Const.IPC_FEASURESET_VALUE_5) {
                            if (!songName.equals(mMediaSong) || !artistName.equals(mArtistName)
                                    || !albumName.equals(mAlbumName)) {
                                mMediaSong = songName;
                                mArtistName = artistName;
                                mAlbumName = albumName;
                                LogUtil.info(TAG, "notifyAudioStatus songName: " + songName
                                        + " artistName: " + artistName + "albumName:" + albumName);
                                mIpcManagerServiceInterface.notifyMetaDataInformation(sourceInfo,
                                        mediaMetadata.getSong(),
                                        artistName, albumName, metaDataInfo);
                            }
                            //CompassMX/GCherokee/598/RAM1500/RAM2500/RAM3500/HDCC/RAM-Classic/Voyage
                        } else if (ipcType == Const.IPC_FEASURESET_VALUE_2 || ipcType == Const.IPC_FEASURESET_VALUE_3
                                || ipcType == Const.IPC_FEASURESET_VALUE_7 || ipcType == Const.IPC_FEASURESET_VALUE_9) {
                            if  (!songName.equals(mMediaSong) || !artistName.equals(mArtistName)) {
                                mMediaSong = songName;
                                mArtistName = artistName;
                                String text = "";
                                if (mContext != null) {
                                    text = mContext.getString(hmi.common.resources.R.string.cluster_carplay_text);
                                }
                                // CACDF-59879 for MX/WL, metaDataInfo should not be sent.
                                // CACAQ-12894 add 598, and add translate for 2/3/4 parameter.
                                LogUtil.info(TAG, "notifyAudioStatus songName: " + songName
                                        + " artistName: " + artistName);
                                mIpcManagerServiceInterface.notifyAudioStatus(sourceInfo,
                                        text,
                                        artistNameTranslated,
                                        songNameTranslated);
                            }
                            //TOROMCA/Strada/Renegade/ArgoX/376
                        } else if (ipcType == Const.IPC_FEASURESET_VALUE_1 || ipcType == Const.IPC_FEASURESET_VALUE_4
                                || ipcType == Const.IPC_FEASURESET_VALUE_6) {
                            if (!songName.equals(mMediaSong)) {
                                mMediaSong = songName;
                                LogUtil.info(TAG, "notifyAudioStatus songName: " + songName);
                                mIpcManagerServiceInterface.notifyAudioStatus(sourceInfo, mediaMetadata.getSong(),
                                        null, null);
                            }
                        } else {
                            mIpcManagerServiceInterface.notifyAudioStatus(sourceInfo, mediaMetadata.getSong(),
                                    null, null);
                            LogUtil.info(TAG, "notifyAudioStatus DEBUG_BLOCK -3");
                        }
                    } else if (sourceInfo == IpcManagerConstants.MediaInfoCode.ANDROID_AUTO) {
                        LogUtil.info(TAG, "ANDROID_AUTO__ipcType:" + ipcType);
                        //CACSS-13458 500BEV/Tipo/Ducato/Promaster
                        if (ipcType == Const.IPC_FEASURESET_VALUE_8 || ipcType == Const.IPC_FEASURESET_VALUE_5) {
                            if (!songName.equals(mMediaSong) || !artistName.equals(mArtistName)
                                    || !albumName.equals(mAlbumName)) {
                                mMediaSong = songName;
                                mArtistName = artistName;
                                mAlbumName = albumName;
                                LogUtil.info(TAG, "notifyAudioStatus songName: " + songName
                                        + " artistName: " + artistName + "albumName:" + albumName);
                                mIpcManagerServiceInterface.notifyMetaDataInformation(sourceInfo,
                                        mediaMetadata.getSong(), artistName, albumName, metaDataInfo);
                            }
                            //CompassMX/GCherokee/598/RAM1500/RAM2500/RAM3500/HDCC/RAM-Classic/Voyage
                        } else if (ipcType == Const.IPC_FEASURESET_VALUE_2 || ipcType == Const.IPC_FEASURESET_VALUE_3
                                || ipcType == Const.IPC_FEASURESET_VALUE_7 || ipcType == Const.IPC_FEASURESET_VALUE_9) {
                            if (!songName.equals(mMediaSong) || !artistName.equals(mArtistName)) {
                                mMediaSong = songName;
                                mArtistName = artistName;
                                String text = "";
                                if (mContext != null) {
                                    text = mContext.getString(hmi.common.resources.R.string.cluster_androidauto_text);
                                }
                                LogUtil.info(TAG, "notifyAudioStatus songName: " + songName
                                        + " artistName: " + artistName);
                                mIpcManagerServiceInterface.notifyAudioStatus(sourceInfo,
                                        text,
                                        artistNameTranslated,
                                        songNameTranslated);
                            }
                            //TOROMCA/Strada/Renegade/ArgoX/376
                        } else if (ipcType == Const.IPC_FEASURESET_VALUE_1 || ipcType == Const.IPC_FEASURESET_VALUE_4
                                || ipcType == Const.IPC_FEASURESET_VALUE_6) {
                            if (!songName.equals(mMediaSong)) {
                                mMediaSong = songName;
                                LogUtil.info(TAG, "notifyAudioStatus songName: " + songName);
                                mIpcManagerServiceInterface.notifyAudioStatus(sourceInfo, mediaMetadata.getSong(),
                                        null, null);
                            }
                        } else {
                            mIpcManagerServiceInterface.notifyAudioStatus(sourceInfo, mediaMetadata.getSong(),
                                    null, null);
                            LogUtil.info(TAG, "notifyAudioStatus DEBUG_BLOCK -4");
                        }
                    } else if (sourceInfo == IpcManagerConstants.MediaInfoCode.BAIDU_CAR_LIFE) {
                        LogUtil.info(TAG, "BAIDU_CAR_LIFE__ipcType:" + ipcType);
                        //CompassMX/GCherokee/598/RAM1500/RAM2500/HDCC/RAM3500/RAM-Classic/Voyage
                        if (ipcType == Const.IPC_FEASURESET_VALUE_2 || ipcType == Const.IPC_FEASURESET_VALUE_3
                                || ipcType == Const.IPC_FEASURESET_VALUE_7 || ipcType == Const.IPC_FEASURESET_VALUE_9) {
                            if ((!songName.equals(mMediaSong)
                                || !artistName.equals(mArtistName))
                                || mIsChgLanguageUpdate) {
                                mMediaSong = songName;
                                mArtistName = artistName;
                                mIsChgLanguageUpdate = false;
                                String text = "";
                                if (mContext != null) {
                                    text = mContext.getString(hmi.common.resources.R.string.cluster_carlife_text);
                                }
                                LogUtil.info(TAG, "notifyAudioStatus songName: " + songName
                                        + " artistName: " + artistName);
                                mIpcManagerServiceInterface.notifyAudioStatus(sourceInfo,
                                        text,
                                        artistNameTranslated,
                                        songNameTranslated);
                            }
                        } else {
                            mIpcManagerServiceInterface.notifyAudioStatus(sourceInfo, mediaMetadata.getSong(),
                                null, null);
                            LogUtil.info(TAG, "notifyAudioStatus DEBUG_BLOCK -5");
                        }
                    } else {
                        mIpcManagerServiceInterface.notifyAudioStatus(sourceInfo, "", null, null);
                        LogUtil.info(TAG, "notifyAudioStatus DEBUG_BLOCK -6");
                    }
                } catch (RemoteException ex) {
                    LogUtil.info(TAG, "notifyAudioStatus RemoteException:");
                    ex.printStackTrace();
                }
                LogUtil.info(TAG, "notifyAudioStatus DEBUG_BLOCK end");
            }
        }
    }

    /**
     * Notify ipc current time.
     * @param mediaMetadata Media meta data.
     */
    public void notifyIpcCurrentTime(ProjectionMediaMetadata mediaMetadata) {
        if (mediaMetadata == null) {
            LogUtil.info(TAG, "notifyIpcCurrentTime mediametadata is null return");
            return;
        }
        // check according to different carlines.
        boolean isAudioRepetition = isAudioRepetition(
            mVehicleSetupAudioRepetition == IPC_AUDIO_REPETITION_ON);
        if (mIpcManagerServiceInterface != null && isAudioRepetition) {
            try {
                MetaDataInformation metaDataInfo = new MetaDataInformation();
                metaDataInfo.setCurrentTimeMin(mediaMetadata.getCurrentTimeMin());
                metaDataInfo.setCurrentTimeSec(mediaMetadata.getCurrentTimeSec());
                if (mediaMetadata.getDurationSeconds() >= IPC_MAX_MEDIA_DURATION_SEC) {
                    metaDataInfo.setTotalDurMin(NOTIFY_IPX_MAX_DURATION_MIN);
                    metaDataInfo.setTotalDurSec(NOTIFY_IPX_MAX_DURATION_SEC);
                } else {
                    metaDataInfo.setTotalDurMin(mediaMetadata.getTotalDurationMin());
                    metaDataInfo.setTotalDurSec(mediaMetadata.getTotalDurationSec());
                }
                metaDataInfo.setProgressBarPerc(mediaMetadata.getProgressBarPerc());
                mIpcManagerServiceInterface.notifyCurrentTimeMetaData(metaDataInfo);
            } catch (RemoteException ex) {
                LogUtil.info(TAG, "notifyIpcCurrentTime RemoteException:");
                ex.printStackTrace();
            }
        }
    }
    private void notifyPhoneStatus(int infoCode,
                                   String utfText1, String utfText2, String utfText3, boolean force) {
        // check according to different carlines.
        boolean isPhoneInfoRepetition
            = VehicleDataProvider.getInstance(mContext).isPhoneInfoRepetition(
            mVehicleSetupPhoneRepetition == IPC_PHONE_REPETITION_PRESENT);
        LogUtil.info(TAG,"notifyPhoneStatus infoCode: " + infoCode + " utfText1 :" + utfText1
            + " " + isPhoneInfoRepetition + " " + force);
        if (mIpcManagerServiceInterface != null && (isPhoneInfoRepetition || force)) {
            try {
                mIpcManagerServiceInterface.notifyPhoneStatus(infoCode,utfText1,utfText2,utfText3);
            } catch (RemoteException ex) {
                LogUtil.info(TAG, "notifyPhoneStatus RemoteException:");
                ex.printStackTrace();
            }
        }
    }

    private void notifyPhoneStatus(int callId, DeviceMirrorConst.PhoneStatus status) {
        LogUtil.info(TAG,"notifyPhoneStatus id: " + callId + ",status: " + status);
        if (null != mServiceHmiCallback) {
            mServiceHmiCallback.notifyPhoneStatusChanged(callId, status);
        }
    }

    private void notifyPhoneInformation(PhoneData data1, PhoneData data2, PhoneData data3) {
        // check according to different carlines.
        boolean isPhoneInfoRepetition
            = VehicleDataProvider.getInstance(mContext).isPhoneInfoRepetition(
            mVehicleSetupPhoneRepetition == IPC_PHONE_REPETITION_PRESENT);
        LogUtil.info(TAG,"notifyPhoneInformation data1: " + data1 + " data2 :" + data2
            + " data3: " + data3 + " isPhoneInfoRepetition: " + isPhoneInfoRepetition);
        if ((mIpcManagerServiceInterface !=  null) && isPhoneInfoRepetition) {
            try {
                mIpcManagerServiceInterface.notifyPhoneInformation(data1, data2, data3);
            } catch (RemoteException ex) {
                LogUtil.info(TAG, "notifyPhoneInformation RemoteException:");
                ex.printStackTrace();
            }
        }
    }

    private void notifyPhoneStatusInformation(PhoneStatus phoneStatus, int infoCode,
                                                 String utfText) {
        boolean isPhoneStatusInfoRepetition
            = VehicleDataProvider.getInstance(mContext).isPhoneStatusInfoRepetition();
        LogUtil.info(TAG,"notifyPhoneStatusInformation infoCode: " + infoCode + " utfText :" + utfText
            + " isRepetition " + isPhoneStatusInfoRepetition);
        if (mIpcManagerServiceInterface != null && isPhoneStatusInfoRepetition) {
            try {
                mIpcManagerServiceInterface.notifyPhoneStatusInformation(phoneStatus, infoCode, utfText);
            } catch (RemoteException ex) {
                LogUtil.info(TAG, "notifyPhoneStatusInformation RemoteException:");
                ex.printStackTrace();
            }
        }
    }

    private void notifyNavigationTurnByTurn(int infoCode, String textInformation,
                                           TurnByTurnInformation turnByTurnInformation) {
        LogUtil.info(TAG, "start notifyNavigationTurnByTurn infoCode: " + infoCode
            + "textInformation :" + textInformation);
        if (mIpcManagerServiceInterface != null) {
            try {
                mIpcManagerServiceInterface.notifyNavigationTurnByTurn(
                    infoCode, textInformation,turnByTurnInformation);
            } catch (RemoteException ex) {
                LogUtil.info(TAG, "notifyNavigationTurnByTurn RemoteException:");
                ex.printStackTrace();
            }

        }
    }

    private void notifyPhoneBrowsingStatusInformation(PhoneStatus phoneStatus, int infoCode,
                                                 List<CallListItem> callList) {
        // check according to different carlines.
        boolean isPhoneBrowsingRepetition
            = VehicleDataProvider.getInstance(mContext).isPhoneBrowsingRepetition(
                mVehicleSetupPhoneRepetition == IPC_PHONE_REPETITION_PRESENT);
        LogUtil.info(TAG,"notifyPhoneBrowsingStatusInformation infoCode: " + infoCode
            + "isBrowsing status:" + isPhoneBrowsingRepetition + " size: " + callList.size());
        if (mIpcManagerServiceInterface != null && isPhoneBrowsingRepetition) {
            try {
                mIpcManagerServiceInterface.notifyPhoneBrowsingStatusInformation(phoneStatus,
                    infoCode, callList);
            } catch (RemoteException ex) {
                LogUtil.info(TAG, "notifyPhoneBrowsingStatusInformation RemoteException:");
                ex.printStackTrace();
            }
        }

        if (mIPhoneService != null) {
            try {
                if (infoCode == IpcManagerConstants.PhoneBrowsingInfoCode.FULL_LIST_LAST_CALL) {
                    LogUtil.info(TAG, "notify PhoneService RecentList changed");
                    mIPhoneService.notifyCpRecentListChanged();
                } else if (infoCode == IpcManagerConstants.PhoneBrowsingInfoCode.FULL_LIST_FAVOURITE) {
                    LogUtil.info(TAG, "notify PhoneService FavortieList changed");
                    mIPhoneService.notifyCpFavoriteListChanged();
                }
            } catch (RemoteException ex) {
                LogUtil.info(TAG, "notify PhoneService RemoteException:");
                ex.printStackTrace();
            }
        }
    }

    private void notifyPhoneName(int callId, String name) {
        LogUtil.info(TAG,"notifyPhoneName id: " + callId + ",name: " + name);
        VehicleDataProvider.getInstance(mContext).setIphoneName(name);
        if (null != mServiceHmiCallback) {
            mServiceHmiCallback.notifyPhoneName(callId, name);
        }
    }

    private void notifyPhoneNumber(int callId, String number) {
        LogUtil.info(TAG,"notifyPhoneNumber id: " + callId + ",number: " + number);
        if (null != mServiceHmiCallback) {
            mServiceHmiCallback.notifyPhoneNumber(callId, number);
        }
    }

    private void notifyPhoneCallTime(int callId, long time) {
        LogUtil.info(TAG,"notifyPhoneCallTime id: " + callId + ",time: " + time);
        if (null != mServiceHmiCallback) {
            mServiceHmiCallback.notifyPhoneCallTime(callId, time);
        }
    }

    private void notifyPhoneMuteStatus(int status) {
        LogUtil.info(TAG,"notifyPhoneMuteStatus status: " + status);
        if (null != mServiceHmiCallback) {
            mServiceHmiCallback.notifyPhoneMuteStatus(status);
        }
    }

    private synchronized void roleUsbToHost(DeviceMirrorDevice linkDevice, DeviceMirrorConst
                .DeviceMirrorMode linkMode) {
        if (linkMode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY
                    && linkDevice != null && linkDevice.isWireLink(linkDevice.getLinkType())) {
            LogUtil.info(TAG, "mCpWireController roleUsbToHost");
            requestActionToCms(linkDevice,
                linkDevice.getCurrentMode(), SWITCH_MODE_RESET_USB);
        }
    }

    private boolean isSameUsbDevice(UsbDevice usbDevice1,UsbDevice usbDevice2) {
        boolean isSame = false;
        if (usbDevice1 != null && usbDevice2 != null) {
            if (usbDevice1.getSerialNumber().equals(usbDevice2.getSerialNumber())) {
                isSame = true;
            }
        }
        return isSame;
    }

    private IVehiclePowerService mVehiclePowerService = null ;

    /**
     * Set Method of IVehiclePowerService .
     * @param vehiclePowerService IVehiclePowerService object.
     */
    public void setVechilePowerService(IVehiclePowerService vehiclePowerService) {
        mVehiclePowerService = vehiclePowerService;
    }

    private boolean isServiceStarted(String serviceName) {
        boolean started = false;
        if (mVehiclePowerService != null) {
            try {
                started = mVehiclePowerService
                        .isServiceStarted(serviceName);
            } catch (RemoteException ex) {
                LogUtil.info(TAG, "isIpcServiceStarted RemoteException:");
                ex.printStackTrace();
            }
        } else {
            LogUtil.info(TAG,"isServiceStarted mVehiclePowerService is null");
        }
        return started;
    }

    private void requestIpcBinder() {
        boolean isIpcServiceStarted = isServiceStarted(IpcManagerConstants.ServiceInfo.CLASS_NAME);
        LogUtil.info(TAG,"requestIpcBinder isIpcServiceStarted:" + isIpcServiceStarted);
        if (isIpcServiceStarted) {
            LogUtil.info(TAG,"requestIpcBinder bindIpcManagerService");
            bindIpcManagerService();
            removeMessage(Const.MESSAGE_REQUEST_IPC_SERVICE);
        } else {
            sendEmptyMessageDelayed(Const.MESSAGE_REQUEST_IPC_SERVICE,
                    Const.TIME_DELAY_REQUEST_IPC_SERVICE);
        }
    }

    private void requestPhoneServiceBinder() {
        boolean isPhoneServiceStarted = isServiceStarted(IPHONE_SERVICE_NAME);
        LogUtil.info(TAG,"requestPhoneServiceBinder isPhoneServiceStarted:" + isPhoneServiceStarted);
        if (isPhoneServiceStarted) {
            LogUtil.info(TAG,"requestPhoneServiceBinder bindPhoneManagerService");
            bindPhoneService();
            removeMessage(Const.MESSAGE_REQUEST_PHONE_SERVICE);
        } else {
            sendEmptyMessageDelayed(Const.MESSAGE_REQUEST_PHONE_SERVICE,
                    Const.TIME_DELAY_REQUEST_IPC_SERVICE);
        }
    }

    /**
     * request to bind FeasureSet service.
     */
    private void requestFeatureSetServiceBinder() {
        boolean isFeasureSet = isServiceStarted(FEATURE_SET_SERVICE_SERVICE_NAME);
        LogUtil.info(TAG,"requestFeatureSetServiceBinder isFeasureSet:" + isFeasureSet);
        if (isFeasureSet) {
            LogUtil.info(TAG,"requestFeatureSetServiceBinder bindFeatureSetService");
            bindFeatureSetService();
            removeMessage(Const.MESSAGE_REQUEST_IPC_FEASURESET);
        } else {
            sendEmptyMessageDelayed(Const.MESSAGE_REQUEST_IPC_FEASURESET,
                    Const.TIME_DELAY_REQUEST_IPC_SERVICE);
        }
    }

    /**
     * request to bind Media service.
     */
    private void requestMediaBinder() {
        boolean isMediaServiceStart = isServiceStarted(MS_SERVICE_NAME);
        LogUtil.info(TAG,"requestMediaBinder isMediaServiceStart:" + isMediaServiceStart);
        if (isMediaServiceStart) {
            LogUtil.info(TAG,"requestMediaBinder media sevice");
            ResourceManager.getInstance().bindMediaService();
            removeMessage(Const.MESSAGE_REQUEST_MEDIA_SERVICE);
        } else {
            sendEmptyMessageDelayed(Const.MESSAGE_REQUEST_MEDIA_SERVICE,
                    Const.TIME_DELAY_REQUEST_MEDIA_SERVICE);
        }
    }

    /**
     * request to bind SystemSettingService service.
     */
    private void requestSystemSettingServiceBinder() {
        boolean isSystemSettingServiceStart = isServiceStarted(ISYSTEMSETTING_SERVICE_NAME);
        LogUtil.info(TAG,"requestSystemSettingServiceBinder isSystemSettingServiceStart:"
            + isSystemSettingServiceStart);
        if (isSystemSettingServiceStart) {
            LogUtil.info(TAG,"requestSystemSettingServiceBinder SystemSetting sevice");
            bindSystemSettingService();
            removeMessage(Const.MESSAGE_REQUEST_SYSTEMSETTING_SERVICE);
        } else {
            sendEmptyMessageDelayed(Const.MESSAGE_REQUEST_SYSTEMSETTING_SERVICE,
                    Const.TIME_DELAY_REQUEST_IPC_SERVICE);
        }
    }

    /**
     * Add application icon.
     */
    private void addApplictionSupportIcon() {
        LogUtil.info(TAG, "addApplictionSupportIcon is invoke");
        if (ProjectionAvailableManager.getInstance().isAapWireEnable()
                || ProjectionAvailableManager.getInstance().isAapWirelessEnable()) {
            if (NotificationManager.getInstance(mContext).isApplicationSupportReady()) {
                LogUtil.info(TAG, "Support AA. add application to App Drawer");
                NotificationManager.getInstance(mContext).addApplication(NotificationManager.PACKAGE_ANDROID_AUTO);
                NotificationManager.getInstance(mContext).setApplicationEnabled(
                        NotificationManager.PACKAGE_ANDROID_AUTO,false);
                removeMessage(Const.MESSAGE_ADD_APPLICATION_ICON);
            } else {
                LogUtil.info(TAG, "ApplicationSupport is not Ready, delay " + Const.TIME_DELAY_ADD_APPLICATION_ICON);
                sendEmptyMessageDelayed(Const.MESSAGE_ADD_APPLICATION_ICON,
                        Const.TIME_DELAY_ADD_APPLICATION_ICON);
            }
        } else {
            LogUtil.info(TAG, "This Hu mode does not support AA, so do not add appliction support icon");
        }
    }

    /**
     * check click AA appdrawer and shortcut icon.
     */
    public void clickAaIcon(String icon) {
        DeviceMirrorDevice device = getConnectedDevice();
        if (device != null) {
            if (!device.isAapMode()) {
                sendIconBroadcast(icon);
            } else {
                LogUtil.info(TAG, "AA is connect showMirror Hmi icon:" + icon);
                showMirrorHmi(DeviceMirrorConst.HmiLastMode.MIRROR_DEFAULT);
            }
        } else {
            sendIconBroadcast(icon);
        }
    }

    /**
     * check click shortcut icon.
     */
    public void clickCpIcon(String icon) {
        DeviceMirrorDevice device = getConnectedDevice();
        if (device != null) {
            if (!device.isCarPlayMode()) {
                sendIconBroadcast(icon);
            } else {
                LogUtil.info(TAG, "CP is connect showMirror Hmi icon:" + icon);
                showMirrorHmi(DeviceMirrorConst.HmiLastMode.MIRROR_DEFAULT);
            }
        } else {
            sendIconBroadcast(icon);
        }
    }

    /**
     * send icon broadcast to DM team.
     */
    private void sendIconBroadcast(String icon) {
        LogUtil.info(TAG, "sendIconBroadcast icon:" + icon);
        Intent intent = new Intent();
        intent.setAction("com.mitsubishielectric.ahu.app.phone");
        intent.putExtra("BUNDLE_PROJECTION_PROFILE_TYPE", icon);
        mContext.sendBroadcast(intent, "com.mitsubishielectric.ahu.appservice.phone.ACCESS_PHONE_BROADCAST");
    }

    /**
     * Switch user account.
     */
    public void switchUserAccount() {
        LogUtil.info(TAG, "switchUserAccount");
        BluetoothController.getInstance().reGetProfileProxy();
    }

    /**
     * deinit.
     */
    public void deinit() {
        LogUtil.info(TAG, "deinit start !");
        unRegistServiceHmiCallback();
        if (mConnectionManagementServiceManager != null) {
            LogUtil.info(TAG, "deinit mConnectionManagementServiceManager.unregisterListener !");
            mConnectionManagementServiceManager.unregisterListener(mCmsListener);
        }
        unBindIpcManagerService();
        removeMessage(Const.MESSAGE_REQUEST_IPC_SERVICE);
        deInitPhoneManager();
        deinitRfCommm();
        ResourceManager.getInstance().deinit();
        unBindImsService();
        unBindIdmsService();
        removeMessage(Const.MESSAGE_REQUEST_DMS_SERVICE);;
        unBindPhoneService();
        removeMessage(Const.MESSAGE_REQUEST_PHONE_SERVICE);
        unBindSystemSettingService();
        removeMessage(Const.MESSAGE_REQUEST_SYSTEMSETTING_SERVICE);
        unBindFeatureSetService();
        removeMessage(Const.MESSAGE_REQUEST_IPC_FEASURESET);
        removeMessage(Const.MESSAGE_WAIT_IPC_START);
        // TODO other deinit.

    }

    private void forceExitProcess() {
        LogUtil.info(TAG, "forceExitProcess");
        DeviceMirrorDevice currDevice = getCurrentDevice();
        if (currDevice != null && (currDevice.getStatus() == DeviceMirrorConst.DeviceMirrorStatus
            .LINK_STATUS_ACTIVATING.ordinal()
            || currDevice.getStatus() == DeviceMirrorConst.DeviceMirrorStatus
            .LINK_STATUS_ACTIVATED.ordinal())) {
            disConnect(currDevice, StatusConst.ConnectErrorCode.INVALID_CODE);
        }
        onCallbackStatusChanged(currDevice,
                DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_ERROR, null);
        if (mConnectionManagementServiceManager != null) {
            mConnectionManagementServiceManager.stopWifiAp();
        }
        // release showprojection.
        Intent finishShowActivityIntent = new Intent();
        finishShowActivityIntent.setAction(FINISH_SHOW_ACTIVITY_ACTION);
        mContext.sendBroadcast(finishShowActivityIntent);

        // disconnect bind with extend modules.
        ResourceManager.getInstance().deinit();
        VehicleDataProvider.getInstance(mContext).deinit();

        unRegistServiceHmiCallback();
        unBindCmsService();
        unBindIpcManagerService();
        unBindImsService();
        unBindIdmsService();
        unBindPhoneService();
        unBindSystemSettingService();
        unBindFeatureSetService();

        LogUtil.info(TAG, "forceExitProcess call System.exit(0)");
        System.exit(0);
    }

    private int getUiModeFromSetting() {
        int uiMode = -1; // CACAQ-19857, changed default THEME_MODE to Dark value.
        if (mSystemSettingServiceInterface != null) {
            try {
                uiMode = mSystemSettingServiceInterface.getStatus(
                    VsmServiceInterfaceConstants.Kind.THEME_MODE);
                LogUtil.info(TAG,"getUiModeFromSetting uiMode: " + uiMode);
            } catch (RemoteException remoteException) {
                LogUtil.info(TAG, "getUiModeFromSetting RemoteException");
            }
        }
        return uiMode;
    }

    /**
     * Get the reason for sending WifiStartRequest.
     */
    public String getStartRequestReason(int deviceId) {
        String extraData = "default_reason";
        LogUtil.info(TAG, "getStartRequestReason deviceId:" + deviceId);
        if (mConnectionManagementServiceManager != null) {
            DeviceInformation deviceInformation = mConnectionManagementServiceManager
                    .getDeviceInformation(deviceId);
            if (deviceInformation != null) {
                extraData = deviceInformation
                        .getExtraData(Const.WIFI_START_REQUEST_REASON);
                LogUtil.info(TAG, "getStartRequestReason extraData:" + extraData);
            }
        }
        return extraData;
    }

    /**
     * Get the sensor isavailable through the sensorType CACSS-13458.
     */
    public boolean getSensorIsAvailable(int sensorFeatureId) {
        boolean featureIdAvailable = false;
        if (mFeatureSetService != null) {
            try {
                featureIdAvailable = mFeatureSetService.isAvailable(sensorFeatureId);
            } catch (RemoteException ex) {
                LogUtil.info(TAG, "mFeatureSetService getSensorIsAvailable:");
                ex.printStackTrace();
            }
        }
        return featureIdAvailable;
    }

    private void requestImsBinder() {
        boolean isIpcServiceStarted = isServiceStarted(IMS_SERVICE_NAME);
        LogUtil.info(TAG,"requestImsBinder isImsServiceStarted:" + isIpcServiceStarted);
        if (isIpcServiceStarted) {
            LogUtil.info(TAG,"requestImsBinder bindImsService");
            ResourceManager.getInstance().bindImsService();
            bindImsService();
            removeMessage(Const.MESSAGE_REQUEST_IMS_SERVICE);
        } else {
            sendEmptyMessageDelayed(Const.MESSAGE_REQUEST_IMS_SERVICE,
                    Const.TIME_DELAY_REQUEST_IPC_SERVICE);
        }
    }

    /**
     * Return status of DeviceMirrorConst.DeviceMirrorStatus.
     */
    public DeviceMirrorConst.DeviceMirrorStatus getDeviceMirrorStatus(DeviceMirrorDevice device) {
        DeviceMirrorConst.DeviceMirrorStatus status = null;
        if (mDeviceManager != null) {
            status = mDeviceManager.getDeviceMirrorStatus(device);
        }
        return status ;
    }

    /**
     * Whether call ipc manager service play .
     */
    public boolean isInIpcAudioPlayStatus() {
        return mInIpcAudioPlayStatus.get();
    }

    /**
     * Set ipc audio play status.
     */
    public void setIpcAudioPlayStatus(boolean inIpcAudioPlayStatus) {
        mInIpcAudioPlayStatus.set(inIpcAudioPlayStatus);
    }

    private void initLoadingPopupId() {
        mLoadingPopupId = -1;
    }

    /**
     * Return the DeviceMirrorDevice object in memory .
     *
     * @param btDevice BluetoothDevice object.
     * @return DeviceMirrorDevice object .
     */
    private DeviceMirrorDevice getDeviceByBluetoothDevice(BluetoothDevice btDevice) {
        DeviceMirrorDevice device = null ;
        if (mDeviceManager != null) {
            device = mDeviceManager.getDeviceByBluetoothDevice(btDevice);
        }
        return device;
    }

    /**
     * onPairingRequest callback.
     */
    public void onPairingRequest(Intent intent) {
        if (intent != null) {
            BluetoothDevice btDevice = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
            int paringKey = intent.getIntExtra(BluetoothDevice.EXTRA_PAIRING_KEY, BluetoothDevice.ERROR);
            int type = intent.getIntExtra(BluetoothDevice.EXTRA_PAIRING_VARIANT, BluetoothDevice.ERROR);
            String btName = "";
            BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
            if (bluetoothAdapter != null) {
                btName = bluetoothAdapter.getName();
            }
            LogUtil.info(TAG,"onPairingRequest btName:" + btName);
            DeviceMirrorDevice device = getDeviceByBluetoothDevice(btDevice);
            boolean autoConnect = false;
            int currentMode = DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_NULL.toNumber();
            int status = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_INIT.ordinal();
            boolean isWireless = false;
            if (device != null) {
                autoConnect = device.isAutoConnect();
                status = device.getStatus();
                currentMode = device.getCurrentMode();
                isWireless = device.isWireLessLink();
            }
            LogUtil.info(TAG,"onPairingRequest paringKey:" + paringKey + " type:" + type
                        + " btName:" + btName);
            LogUtil.info(TAG,"onPairingRequest autoConnect:" + autoConnect + " status:"
                        + status + " isWireless:" + isWireless);
            LogUtil.info(TAG,"onPairingRequest device:" + device);
            LogUtil.info(TAG,"onPairingRequest mIsNeedShowPair:" + mIsNeedShowPair);
            if (isWireless && status == DeviceMirrorConst.DeviceMirrorStatus
                    .LINK_STATUS_ACTIVATING.ordinal()) {
                if (mIsNeedShowPair) {
                    if (autoConnect) {
                        pairingRefuse(btDevice);
                    } else {
                        showAutoPairing(paringKey,btName,btDevice);
                        mIsNeedShowPair = false;
                    }
                } else {
                    // CACDF-24887 Refuse the second pairing request
                    pairingRefuse(btDevice);
                }
            }
        }
    }

    private void showAutoPairing(int paringKey,String deviceName,BluetoothDevice btDevice) {
        PopupData popupData = new PopupData();
        popupData.setBtDeviceName(deviceName);
        popupData.setBtPairCode(paringKey);
        popupData.setBtDevice(btDevice);
        ResourceManager resMgr = ResourceManager.getInstance();
        resMgr.setPopupData(popupData);
        removePopupWindow(mPopupId);
        mPopupId = resMgr.showReqPairBtPopup();
        LogUtil.info(TAG,"showAutoPairing mPopupId:" + mPopupId);
    }

    private void pairingComfirm(BluetoothDevice btDevice) {
        LogUtil.info(TAG,"pairingComfirm");
        setPairingConfirmation(btDevice,true);
        DeviceMirrorDevice device = getDeviceByBluetoothDevice(btDevice);
        if (device != null && device.isWireLessLink() && device.getStatus() == DeviceMirrorConst
            .DeviceMirrorStatus.LINK_STATUS_ACTIVATING.ordinal()) {
            LogUtil.debug(TAG, "pairingComfirm show loading popup again");
            showLoadingPopup(device);
        }
    }

    private void pairingRefuse(BluetoothDevice btDevice) {
        LogUtil.info(TAG, "pairingRefuse is in delay connect wireless AA:"
            + mIsNeedConnectWirelessDevice);
        RfCommController.getInstance().connectTimeOut();
        setPairingConfirmation(btDevice,false);
        DeviceMirrorDevice device = getDeviceByBluetoothDevice(btDevice);

        if ((device != null)
            && (device.getCurrentMode()
            == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber())
            && (device.getStatus()
            == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATING.ordinal())) {
            disConnect(device, StatusConst.ConnectErrorCode.INVALID_CODE);
        }
        if (mIsNeedConnectWirelessDevice) {
            removeMessage(Const.MESSAGE_CONNECT_WIRELESS_DEIVCE_TIMEOUT);
            mIsNeedConnectWirelessDevice = false;
            mNeedConnectDevice = null;
        }

        onCallbackStatusChanged(device,DeviceMirrorConst
                .DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED,null);
    }

    private void setPairingConfirmation(BluetoothDevice btDevice,boolean confirm) {
        if (btDevice != null) {
            btDevice.setPairingConfirmation(confirm);
        }
    }

    /**
    * Bind InfotainmentStateService.
    */
    private void bindImsService() {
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
        LogUtil.info(TAG, "unBindImsService --- unbind IMS");
        if (mContext != null) {
            mContext.unbindService(mImsConnection);
        }
    }

    private ServiceConnection mImsConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            mIsmService = IInfotainmentStateManagerService
                       .Stub.asInterface(service);
            LogUtil.info(TAG, "onServiceConnected mIsmService is null: "
                + (mIsmService == null));
            if (mIsmService != null) {
                try {
                    LogUtil.info(TAG, "Ims Service subscribeSystemState");
                    mIsmService.subscribeSystemState(mISystemStateListener);
                } catch (RemoteException ex) {
                    ex.printStackTrace();
                }
                try {
                    LogUtil.info(TAG, "Ims Service subscribePhoneCallState");
                    mIsmService.subscribePhoneCallState(mIPhoneCallStateListener);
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

    /**
    * get Carplay Favortie Status From DMS.
    */
    private int getCarplayFavortieStatus() {
        int ret = 0;
        if (mIDeviceManagerService != null) {
            try {
                LogUtil.info(TAG, "getCarplayFavortieStatus");
                ret = mIDeviceManagerService.getCarplayFavortieStatus();
            } catch (RemoteException ex) {
                LogUtil.info(TAG, "getCarplayFavortieStatus RemoteException:");
                ex.printStackTrace();
            }
        } else {
            LogUtil.info(TAG, "mIdmsService is null");
        }
        return ret;
    }

    private void onWifiTurnedOn(int deviceId) {
        if (mIDeviceManagerService != null) {
            try {
                LogUtil.info(TAG, "onWifiTurnedOn mIDeviceManagerService start deviceID : " + deviceId);
                mIDeviceManagerService.onWifiTurnedOn(deviceId);
            } catch (Exception ex) {
                LogUtil.info(TAG, "onWifiTurnedOn fail");
            }
        } else {
            LogUtil.info(TAG, "mIdmsService is null");
        }
    }

    private boolean isIdmsServiceStarted() {
        boolean started = false;
        if (mVehiclePowerService != null) {
            try {
                started = mVehiclePowerService
                        .isServiceStarted(IDMS_SERVICE_NAME);
            } catch (RemoteException ex) {
                LogUtil.info(TAG, "isDmsServiceStarted RemoteException:");
                ex.printStackTrace();
            }
        }
        return started;
    }

    /**
    * request bind DeviceManagerService.
    */
    private void requestIdmsBinder() {
        boolean isIdmsServiceStarted = isIdmsServiceStarted();
        LogUtil.info(TAG,"requestIdmsBinder isIdmsServiceStarted:" + isIdmsServiceStarted);
        if (isIdmsServiceStarted) {
            bindIdmsService();
            removeMessage(Const.MESSAGE_REQUEST_DMS_SERVICE);
        } else {
            sendEmptyMessageDelayed(Const.MESSAGE_REQUEST_DMS_SERVICE,
                    Const.TIME_DELAY_REQUEST_IPC_SERVICE);
        }
    }

    /**
    * Bind InfotainmentStateService.
    */
    private void bindIdmsService() {
        LogUtil.info(TAG, "bindIdmsService --- bind IDMS");
        if (mContext != null) {
            Intent intent = new Intent();
            intent.setClassName(IDMS_PACKAGE_NAME, IDMS_SERVICE_NAME);
            mContext.bindService(intent, mIdmsConnection, Context.BIND_AUTO_CREATE);
        }
    }

    /**
    * Unbind InfotainmentStateService.
    */
    private void unBindIdmsService() {
        LogUtil.info(TAG, "unBindImsService --- unbind IDMS");
        if (mContext != null) {
            mContext.unbindService(mIdmsConnection);
        }
    }

    private ServiceConnection mIdmsConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            mIDeviceManagerService = IDeviceManagerService.Stub.asInterface(service);
            LogUtil.info(TAG, "onServiceConnected mIDeviceManagerService is : "
                + mIDeviceManagerService);
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            LogUtil.info(TAG, "onServiceDisconnected after bind IDMS");
        }
    };

    private final ISystemStateListener.Stub mISystemStateListener
        = new ISystemStateListener.Stub() {
            @Override
            public void onSystemStateChange(ESystemState state) throws RemoteException {
                // CACDF-80863
                // Record last SystemState to make sure CP/AAP/CL do not start,
                // when the SystemState changed from idle to full.
                ESystemState lastEsystemState = mEsystemState;
                LogUtil.info(TAG, "onSystemStateChange --- state: " + state);
                LogUtil.info(TAG, "onSystemStateChange --- lastEsystemState: " + lastEsystemState);
                LogUtil.info(TAG, "onSystemStateChange --- mIsSleepOrStandby: " + mIsSleepOrStandby);
                LogUtil.info(TAG, "onSystemStateChange --- mIsInitSystemStart: " + mIsInitSystemStart);
                mEsystemState = state;
                switch (state) {
                    case STANDBY:
                    case SLEEP:
                        mCapabilitiesDeviceId = -1;
                        mIsSendIpcAfterIgn = false;
                        if (!mIsSleepOrStandby) {
                            mIsInitSystemStart = false;
                            LogUtil.info(TAG, "sleep or standby disconnect connection");
                            mIsSleepOrStandby = true;

                            // CACDF-53843 clear mCpLastDevice when ign off.
                            // As onAppStop() may not be called when ign off.
                            synchronized (mLastDeviceLock) {
                                mCpLastDevice = null;
                            }

                            // CACDF-110630 clear media information when ign off.
                            clearLocalIpcMediaInfor();

                            ResourceManager.getInstance().vehiclePowerModeChanged(true);

                            // CACDF-65132.
                            // Sometimes onAppStop() will not be called when IGN OFF.
                            // In that case, connecting need be terminated.
                            List<DeviceMirrorDevice> deviceList = getCurrDeviceList();
                            if (deviceList != null && !deviceList.isEmpty()) {
                                LogUtil.info(TAG,"disConnectDevice size:" + deviceList.size());
                                for (DeviceMirrorDevice device : deviceList) {
                                    int status = device.getStatus();
                                    if (status == DeviceMirrorConst.DeviceMirrorStatus
                                        .LINK_STATUS_ACTIVATING.ordinal()
                                        || status == DeviceMirrorConst.DeviceMirrorStatus
                                        .LINK_STATUS_ACTIVATED.ordinal()
                                        || status == DeviceMirrorConst.DeviceMirrorStatus
                                        .LINK_STATUS_AAP_FRX.ordinal()) {
                                        if (device.isWireLink()
                                            && (device.isAapMode() || device.isCarPlayMode())) {
                                            LogUtil.info(TAG,
                                                "sleep or standby, wire link stopWifiAp cms:"
                                                + (mConnectionManagementServiceManager == null));
                                            if (mConnectionManagementServiceManager != null) {
                                                mConnectionManagementServiceManager.stopWifiAp();
                                            }
                                        }
                                        int currMode = device.getCurrentMode();
                                        LogUtil.info(TAG,"currMode :" + currMode);
                                        if (currMode != DeviceMirrorConst.DeviceMirrorMode
                                            .DEVICE_MIRROR_MODE_IPOD.toNumber()) {
                                            disConnect(device,StatusConst.ConnectErrorCode
                                                .SYSTEM_STATE_CHANGE_SLEEP);
                                        }
                                    }
                                }
                            } else {
                                LogUtil.info(TAG, "sleep or standby, stopWifiAp cms:"
                                    + (mConnectionManagementServiceManager == null));
                                if (mConnectionManagementServiceManager != null) {
                                    mConnectionManagementServiceManager.stopWifiAp();
                                }
                            }
                        }
                        break;
                    case FULL:
                        exitStandbyState();
                        LogUtil.info(TAG, "state full mIsWaitResetUsbFlg:" + mIsWaitResetUsbFlg);
                        DeviceMirrorDevice device = getCurrentDevice();
                        LogUtil.info(TAG, "state full device:" + device);
                        if (!mIsWaitResetUsbFlg
                            && (device == null || (device != null && ((device.getStatus()
                            == DeviceMirrorConst.DeviceMirrorStatus
                                .LINK_STATUS_DEACTIVATED.ordinal()) || (device.getStatus()
                            == DeviceMirrorConst.DeviceMirrorStatus
                                .LINK_STATUS_CONNECT_FAILED.ordinal()) || (device.getStatus()
                            == DeviceMirrorConst.DeviceMirrorStatus
                                .LINK_STATUS_CONNECT_ERROR.ordinal()))))
                            && (lastEsystemState != ESystemState.IDLE)) {
                            initSystemStart(false);
                        }
                        updatePowerModeChangeInFull();
                        if (lastEsystemState != ESystemState.STANDBY
                                && lastEsystemState != ESystemState.SLEEP) {
                            LogUtil.info(TAG, "except standby/sleep-full");
                            clearLocalIpcMediaInfor();
                            updatePhoneDataInFull();
                        } else {
                            LogUtil.info(TAG, "standby/sleep-full");
                        }
                        updateMediaDataInFull();
                        break;
                    case BENCH:
                        exitStandbyState();
                        updatePowerModeChangeInFull();
                        break;
                    default:
                        exitStandbyState();
                        break;
                }
            }
        };

    private void exitStandbyState() {
        if (mIsSleepOrStandby) {
            LogUtil.info(TAG, "Except sleep and standby state");
            ResourceManager.getInstance().vehiclePowerModeChanged(false);
            mIsSleepOrStandby = false;
        }
    }

    private void updateMediaDataInFull() {
        DeviceMirrorDevice device = getActivitedDeviceExceptIpod();
        if (device != null && device.getStatus()
                == DeviceMirrorConst.DeviceMirrorStatus
                .LINK_STATUS_ACTIVATED.ordinal()) {
            PhoneManager phoneManager = getCurrPhoneManager();
            LogUtil.info(TAG, "state full updateMediaMetaData");
            if (phoneManager != null) {
                phoneManager.updateMediaMetaData();
            }
        }
    }

    private void updatePhoneDataInFull() {
        DeviceMirrorDevice device = getActivitedDeviceExceptIpod();
        if (device != null && device.getStatus()
                == DeviceMirrorConst.DeviceMirrorStatus
                .LINK_STATUS_ACTIVATED.ordinal()) {
            PhoneManager phoneManager = getCurrPhoneManager();
            LogUtil.info(TAG, "state full updatePhoneDataInFull");
            if (phoneManager != null) {
                phoneManager.updatePhoneDataInFull();
            }
        }
    }

    private void updatePowerModeChangeInFull() {
        // CACDF-30091.
        // During HU cool starting,
        // (1)if cantool connected, ISM will notify UNKOWN->STANDBY->SLEEP->FULL state.
        // (UNKNOWN/STANDBY/SLEEP may missing).
        // (2)if cantool not connected, ISM will only notify BENCH state.
        // DMM will receive power off(screen off or other external event)
        // before FULL/BENCH state.
        // DMM should ignore the external event before received FULL/BENCH state.
        LogUtil.info(TAG, "cool start completed.");
        ResourceManager.getInstance().vehiclePowerModeChanged(false);
    }

    private final IPhoneCallStateListener.Stub mIPhoneCallStateListener
        = new IPhoneCallStateListener.Stub() {
            @Override
            public void onPhoneCallStateChanged(EPhoneCallState phoneCallState)
                throws RemoteException {
                LogUtil.info(TAG, "onPhoneCallStateChanged --- state: " + phoneCallState);
                switch (phoneCallState) {
                    case NOT_ACTIVE:
                        if (mAndroidAutoManager != null) {
                            mAndroidAutoManager.onImsPhoneCallState(
                                BluetoothConst.BtPhoneStatus.PHONE_STATUS_IDLE);
                        }
                        break;
                    case ACTIVE:
                        if (mAndroidAutoManager != null) {
                            mAndroidAutoManager.onImsPhoneCallState(
                                BluetoothConst.BtPhoneStatus.PHONE_STATUS_ACTIVE);
                            // CACDF-55754.
                            // Notify power on by onPhoneCallStateChanged method.
                            mCarPlayManager.onPhoneCallStateChanged(
                                ResourceConst.PowerStatus.STATUS_ON);
                        }
                        break;
                    default:
                        break;
                }
            }
        };

    /**
     * set hook status to iPhone .
     * param status:
     *     0: accept
     *     1: reject
     */
    public void setPhoneHookStatus(int status) {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "setPhoneHookStatus phoneManager : " + phoneManager);
        if (phoneManager != null) {
            phoneManager.setPhoneHookStatus(status);
        }
    }

    /**
     * set hook status to iPhone .
     * param status:
     *     0: accept
     *     1: reject
     * param press:
     *     0: release
     *     1: press
     */
    public void setPhoneCallHookStatus(int status, int press) {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "setPhoneCallHookStatus phoneManager : " + phoneManager);
        if (phoneManager != null) {
            phoneManager.setPhoneCallHookStatus(status, press);
        }
    }

    /**
     * set hold status to iPhone .
     * param status:
     *     0: un-hold
     *     1: hold
     */
    public void setPhoneHoldStatus(int status) {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "setPhoneHoldStatus phoneManager : " + phoneManager);
        if (phoneManager != null) {
            phoneManager.setPhoneHoldStatus(status);
        }
    }

    /**
     * set hold status to iPhone .
     * param status:
     *     0: un-hold
     *     1: hold
     * param press:
     *     0: release
     *     1: press
     */
    public void setPhoneCallHoldStatus(int status, int press) {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "setPhoneCallHoldStatus phoneManager : " + phoneManager);
        if (phoneManager != null) {
            phoneManager.setPhoneCallHoldStatus(status, press);
        }
    }

    /**
     * set mute status to iPhone .
     * param status:
     *     0: un-mute
     *     1: mute
     */
    public void setPhoneMuteStatus(int status) {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "setPhoneMuteStatus phoneManager : " + phoneManager);
        if (phoneManager != null) {
            phoneManager.setPhoneMuteStatus(status);
        }
    }

    /**
     * set mute status to iPhone .
     * param status:
     *     0: un-mute
     *     1: mute
     * param press:
     *     0: release
     *     1: press
     */
    public void setPhoneCallMuteStatus(int status, int press) {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "setPhoneCallMuteStatus phoneManager : " + phoneManager);
        if (phoneManager != null) {
            phoneManager.setPhoneCallMuteStatus(status, press);
        }
    }

    /**
     * dial To.
     *
     */
    public void dialTo(String num) {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "dialTo");
        if (phoneManager != null) {
            phoneManager.dialTo(num);
        }
    }
    /**
     * set Phone end.
     *
     */
    public void endPhone() {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "endPhone");
        if (phoneManager != null) {
            phoneManager.endPhone();
        }
    }

    /**
     * set Phone end.
     * param press:
     *     0: release
     *     1: press
     */
    public void endPhoneCall(int press) {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "endPhoneCall");
        if (phoneManager != null) {
            phoneManager.endPhoneCall(press);
        }
    }

    /**
     * swap the phone.
     *
     */
    public void swapPhone() {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "swapPhone");
        if (phoneManager != null) {
            phoneManager.swapPhone();
        }
    }

    /**
     * merge the phone.
     *
     */
    public void mergePhone() {
        PhoneManager phoneManager = getCurrPhoneManager();
        LogUtil.info(TAG, "mergePhone");
        if (phoneManager != null) {
            phoneManager.mergePhone();
        }
    }

    /**
     * cancel device connection.
     *
     */
    public void cancelDeviceConnection(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "cancelDeviceConnection: " + device);
        LogUtil.info(TAG, "cancelDeviceConnection mHasRfcommConnected: "
            + mHasRfcommConnected + " mIsNeedConnectWirelessDevice:"
            + mIsNeedConnectWirelessDevice);
        if (device == null) {
            return;
        }
        if (device.isWireLink()) {
            LogUtil.info(TAG, "Doesn't support cancelling wired connection");
            return;
        }
        mCancelDevice = device;
        if (device.isAapMode()) {
            if (mHasRfcommConnected) {
                LogUtil.info(TAG, "cancelDeviceConnection rfcomm connected ");
                BluetoothController.getInstance().setCancelFlag(false);
                if (cancelCheck()) {
                    if (mAndroidAutoManager != null) {
                        LogUtil.info(TAG, "cancel aap when has rfcomm");
                        mAndroidAutoManager.cancelConnect(device);
                        mCancelDevice = null;
                    }
                }
            } else {
                LogUtil.info(TAG, "cancelDeviceConnection rfcomm is not connected ");
                if (mIsNeedConnectWirelessDevice) {
                    LogUtil.info(TAG, "cancel aap mIsStartReconnectRfp:" + mIsStartReconnectRfp);
                    if (!mIsStartReconnectRfp) {
                        if (cancelWirelessAap()) {
                            LogUtil.info(TAG, "cancel aap HFP connect ,but rfcomm is not connect");
                        }
                    } else {
                        BluetoothController.getInstance().setCancelFlag(true);
                    }
                }
            }
        } else if (device.isCarPlayMode()) {
            boolean isRfcommStartConnect = RfCommController.getInstance()
                .isCarPlayBluetoothConnect();
            LogUtil.info(TAG, "cancel CP isRfcommStartConnect:" + isRfcommStartConnect);
            mCarPlayManager.cancelConnect(device);
            if (isRfcommStartConnect) {
                RfCommController.getInstance().setCancelCarplayRfcomm(true);
            }
        }
    }

    /**
     * check if need cancel in every process of connection.
     *
     */
    public boolean cancelCheck() {
        boolean ret = false;
        List<DeviceMirrorDevice> connectingDeviceList = getCurrConnectingDevice();
        // LogUtil.info(TAG, "cancelCheck : " + mCancelDevice);
        if (connectingDeviceList != null && mCancelDevice != null
            && connectingDeviceList.contains(mCancelDevice)) {
            ret = true;
        }
        LogUtil.info(TAG, "cancelCheck ret: " + ret);
        return ret;
    }

    /**
     * cancel wireless AA connection.
     *
     */
    private boolean cancelWirelessAap() {
        boolean isNeedCancel = cancelCheck();
        // LogUtil.info(TAG, "cancelWirelessAap isNeedCancel:" + isNeedCancel);
        if (isNeedCancel) {
            removeMessage(Const.MESSAGE_CONNECT_WIRELESS_DEIVCE_TIMEOUT);
            removeMessage(Const.MESSAGE_RECONNECT_HFP_TIMEOUT_RFCOMM_NOTCONNECT);
            onCallbackStatusChanged(mCancelDevice, DeviceMirrorConst.DeviceMirrorStatus
                .LINK_STATUS_DEACTIVATED , null);
            mIsNeedConnectWirelessDevice = false;
            mNeedConnectDevice = null;
            mCancelDevice = null;
        }
        return isNeedCancel;
    }

    /**
     * quit ShowProjection.
     */
    public void quitAapDisplayActivity() {
        LogUtil.info(TAG, "When Bt or wifi failed poppup showing, finish DisplayActivity");
        Intent finishShowActivityIntent = new Intent();
        finishShowActivityIntent.setAction(FINISH_SHOW_ACTIVITY_ACTION);
        mContext.sendBroadcast(finishShowActivityIntent);
    }

    /**
     * Show popup window.
     */
    public void showPopup(PopupWindowType popupType) {
        LogUtil.info(TAG, "showPopup popupType" + popupType);
        PopupWindowManager.getInstance().showPopupWindow(popupType);
    }

    /**
     * Cancle popup window.
     */
    public void cancelPopup(PopupWindowType popupType) {
        LogUtil.info(TAG, "cancelPopup popupType " + popupType);
        PopupWindowManager.getInstance().cancelPopupWindow(popupType);
    }

    /**
     * Is device connect USB.
     */
    public boolean isDeviceConnectUsb(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "isDeviceConnectUsb device" + device);
        boolean isDeviceConnect = false;
        if (mConnectionManagementServiceManager != null) {
            List<DeviceInformation> deviceInformationList = mConnectionManagementServiceManager
                    .getDevicesByQuery(new DeviceQuery()
                            .isConnected(Constants.ConnectionMethodKey.CONN_USB));
            LogUtil.info(TAG,
                    "isDeviceConnectUsb getDevicesByQuery size : " + deviceInformationList.size());
            try {
                for (DeviceInformation deviceInfo : deviceInformationList) {
                    if (deviceInfo != null) {
                        int deviceId = deviceInfo.getId();
                        UsbDevice usbDevice = mConnectionManagementServiceManager
                                .getUsbDeviceById(deviceId);
                        if (isSameUsbDevice(usbDevice, device.getUsbDevice())) {
                            LogUtil.info(TAG, "isDeviceConnectUsb has connect device");
                            isDeviceConnect = true;
                            break;
                        }
                    }
                }
            } catch (Exception ex) {
                LogUtil.error(TAG, "isDeviceConnectUsb fail :" + ex);
            }
        } else {
            LogUtil.info(TAG, "isDeviceConnectUsb init mConnectionManagementServiceManager fial!");
        }
        return isDeviceConnect;
    }

    /**
     * Return btAddr of remote device.
     * @param deviceId Device ID.
     * @return btAddr of remote device.
     */
    public String getBluetoothMacByDeviceId(int deviceId) {
        String btAddr = "";
        if (mConnectionManagementServiceManager != null) {
            List<DeviceInformation> list = mConnectionManagementServiceManager
                    .getDevicesByQuery(new DeviceQuery()
                                .hasCapability(DeviceInformation.DeviceCapability.CAP_CARLIFE));
            for (DeviceInformation device : list) {
                if (device.getId() == deviceId) {
                    LogUtil.info(TAG, "found connected CAP_CARLIFE device id is " + device.getId());
                    btAddr = device.getExtraData(Constants.DeviceInfoKey.BT_ADDRESS);
                    break;
                }
            }
        }
        return btAddr;
    }

    /**
     * Check current device has hfp cap or not.
     * @param deviceId Device ID.
     * @return Has hfp cap or not.
     */
    public boolean checkCurrentDeviceHasHfpCapByDeviceId(int deviceId) {
        LogUtil.info(TAG, "checkCurrentDeviceHasHfpCapByDeviceId deviceId: " + deviceId);
        boolean hasHfpCap = false;
        int[] profileArray = null;
        if (mIDeviceManagerService != null) {
            try {
                profileArray = mIDeviceManagerService.getSupportedProfiles(deviceId);
            } catch (RemoteException ex) {
                LogUtil.info(TAG, "checkCurrentDeviceHasHfpCapByDeviceId RemoteException:");
                ex.printStackTrace();
            }
        }
        if (profileArray != null && profileArray.length > 0) {
            for (int profile : profileArray) {
                if (profile == PROFILE_HFP_CAP) {
                    LogUtil.info(TAG, "checkCurrentDeviceHasHfpCapByDeviceId profile: " + profile);
                    hasHfpCap = true;
                    break;
                }
            }
        }
        LogUtil.info(TAG, "checkCurrentDeviceHasHfpCapByDeviceId hasHfpCap: " + hasHfpCap);
        return hasHfpCap;
    }

    /**
     * Check current device Do not disturb(DND) status.
     * @param deviceId Device ID.
     * @return Returns true if DND is ON else false.
     */
    public boolean checkDeviceDndStatus(int deviceId) {
        LogUtil.info(TAG, "checkDeviceDndStatus deviceId: " + deviceId);
        boolean dndStatus = false;
        if (mIDeviceManagerService != null) {
            try {
                dndStatus = mIDeviceManagerService.getDeviceDndStatus(deviceId);
            } catch (RemoteException ex) {
                LogUtil.info(TAG, "checkDeviceDndStatus RemoteException:");
                ex.printStackTrace();
            }
        }
        LogUtil.info(TAG, "checkDeviceDndStatus dndStatus: " + dndStatus);
        return dndStatus;
    }

    /**
     * Notify cp session starting.
     */
    public void notifyPopupCpSessionStarting() {
        LogUtil.info(TAG, "notifyPopupCpSessionStarting");
        removeCpFrxPopup();
    }

    /**
     * Remove cp Frx popup.
     */
    private void removeCpFrxPopup() {
        LogUtil.info(TAG, "removeCpFrxPopup mCpInDelayShowFrx:" + mCpInDelayShowFrx);
        mCpInDelayShowFrx = false;
        removeMessage(Const.MESSAGE_REQUEST_SHOW_CP_FRX);
        ResourceManager.getInstance().cancelCurrentPopupWindow();
    }

    /**
     * Set CarPlay/AndroidAuto caretState.
     * @param caretState Caret state.
     * @param setCaretUpForCp Set caretUp for CP.
     */
    private synchronized void setCpAaCaretState(int caretState, boolean setCaretUpForCp) {
        LogUtil.info(TAG, "setCpAaCaretState caretState:" + caretState + " setCaretUpForCp:" + setCaretUpForCp);
        DeviceMirrorDevice currentDevice = getConnectedDeviceExceptIpod();
        LogUtil.info(TAG, "setCpAaCaretState mSecandaryPopupId:" + mSecandaryPopupId);
        if (currentDevice != null && checkIsNeedCallCaret()) {
            if (caretState == CARET_UP || setCaretUpForCp) {
                if (mSecandaryPopupId != -1) {
                    ResourceManager.getInstance().cancelPopupWindow(mSecandaryPopupId);
                    mSecandaryPopupId = -1;
                }
                mCaretState = true;
                mCurrentCaretStatus = CARET_UP;
                NotificationManager.getInstance(mContext).setCpAaCaretState(CARET_UP);
            } else if (caretState == CARET_DOWN) {
                mCurrentCaretStatus = CARET_DOWN;
                boolean hasHfpCap = checkCurrentDeviceHasHfpCapByDeviceId(currentDevice.getDeviceId());
                mSecandaryPopupId = ResourceManager.getInstance().showSecandaryPopup(
                    currentDevice.getCurrentMode(), hasHfpCap);
                NotificationManager.getInstance(mContext).setCpAaCaretState(CARET_DOWN);
            } else {
                if (mCaretState) {
                    mCaretState = false;
                    mCurrentCaretStatus = CARET_NONE;
                    NotificationManager.getInstance(mContext).setCpAaCaretState(CARET_NONE);
                    if (mSecandaryPopupId != -1) {
                        ResourceManager.getInstance().cancelPopupWindow(mSecandaryPopupId);
                        mSecandaryPopupId = -1;
                    }
                } else {
                    LogUtil.info(TAG, "setCpAaCaretState mCaretState is already false!");
                }
            }
        } else {
            if (mCaretState) {
                mCaretState = false;
                mCurrentCaretStatus = CARET_NONE;
                NotificationManager.getInstance(mContext).setCpAaCaretState(CARET_NONE);
                if (mSecandaryPopupId != -1) {
                    ResourceManager.getInstance().cancelPopupWindow(mSecandaryPopupId);
                    mSecandaryPopupId = -1;
                }
            }
            LogUtil.info(TAG, "setCpAaCaretState currentDevice is null or not need show caret!");
        }
    }

    /**
     * Check need call caret or not.
     * @return Need call caret or not.
     */
    public boolean checkIsNeedCallCaret() {
        String huConfiguration = ProjectionProperties.getInstance()
                .get(VehicleConst.DEBUG_HU_CONFIGURATION, "MP_1024");
        LogUtil.info(TAG, "checkIsNeedCallCaret huConfiguration:" + huConfiguration);
        if (huConfiguration.equals("MP_1024") || huConfiguration.equals("MP_1920")) {
            return true;
        }
        return false;
    }

    /**
     * set connect mode.
     */
    public void setConnectMode(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "setConnectMode start");
        if (device != null) {
            if (device.isCarPlayMode()) {
                LogUtil.info(TAG, "Set connect mode CarPlay");
                ProjectionProperties.getInstance().set(
                    DeviceMirrorConst.DEBUG_CONNECT_TYPE, DeviceMirrorConst.CARPLAY_MODE);
            } else if (device.isAapMode()) {
                LogUtil.info(TAG, "Set connect mode AndroidAuto");
                ProjectionProperties.getInstance().set(
                    DeviceMirrorConst.DEBUG_CONNECT_TYPE, DeviceMirrorConst.ANDROIDAUTO_MODE);
            } else if (device.getCurrentMode()
                == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
                LogUtil.info(TAG, "Set connect mode Carlife");
                ProjectionProperties.getInstance().set(
                    DeviceMirrorConst.DEBUG_CONNECT_TYPE, DeviceMirrorConst.CARLIFE_MODE);
            } else if (device.getCurrentMode()
                == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_IPOD.toNumber()) {
                LogUtil.info(TAG, "Connect mode is ipod dose nothing!");
            } else {
                LogUtil.info(TAG, "Connect mode is invalid");
                ProjectionProperties.getInstance().set(
                    DeviceMirrorConst.DEBUG_CONNECT_TYPE, DeviceMirrorConst.INVALID_MODE);
            }
        } else {
            LogUtil.info(TAG, "Set connect mode invalid");
            ProjectionProperties.getInstance().set(
                DeviceMirrorConst.DEBUG_CONNECT_TYPE, DeviceMirrorConst.INVALID_MODE);
        }
    }

    /**
     * get usb port number via device id.
     */
    public int getPortNoViaDeviceId(int deviceId) {
        // get device port No
        // use new interface to get port number;
        int portNo = -1;
        if (null == mConnectionManagementServiceManager) {
            LogUtil.info(TAG, "CMSService is null");
            return portNo;
        }
        DeviceInformation deviceInformation = mConnectionManagementServiceManager
            .getDeviceInformation(deviceId);
        if (deviceInformation != null) {
            String strPortNo = deviceInformation.getExtraData(Constants.DeviceInfoKey.USB_HUBPORTNUM);
            if (strPortNo != null) {
                try {
                    portNo = Integer.parseInt(strPortNo);
                    LogUtil.info(TAG, "getPortNo deviceID:" + deviceId
                        + " PortNo:" + strPortNo + " iPortNo" + portNo);
                } catch (NumberFormatException ex) {
                    LogUtil.info(TAG, "getPortNo not a valid port num: " + strPortNo);
                }
            }
        }
        return portNo;
    }

    /**
     * clear local ipc media information when audio source changed or ign off.
     */
    public void clearLocalIpcMediaInfor() {
        LogUtil.info(TAG, "clearLocalIpcMediaInfor");
        mMediaSong = null;
        mArtistName = null;
        mAlbumName = null;
    }

    /**
     * notify audio source when IGN ON.
     */
    public void notifyAudioStatusStartup(int mode) {
        boolean isIpcServiceStarted = isServiceStarted(
            IpcManagerConstants.ServiceInfo.CLASS_NAME);
        boolean isFeasureSetStarted = isServiceStarted(
            FEATURE_SET_SERVICE_SERVICE_NAME);
        LogUtil.info(TAG, "notifyAudioStatusStartup mode:" + mode
            + " mIsSendIpcAfterIgn:" + mIsSendIpcAfterIgn
            + " isIpcServiceStarted:" + isIpcServiceStarted
            + " isFeasureSetStarted:" + isFeasureSetStarted);
        LogUtil.info(TAG, "notifyAudioStatusStartup "
            + " mIpcManagerServiceInterface is null:"
            + (mIpcManagerServiceInterface == null)
            + " mFeatureSetService is null:"
            + (mFeatureSetService == null));
        if (mIsSendIpcAfterIgn) {
            LogUtil.info(TAG, "notifyAudioStatusStartup already sent return");
            return;
        }
        if (mIpcManagerServiceInterface != null && mFeatureSetService != null
            && isIpcServiceStarted && isFeasureSetStarted) {
            removeMessage(Const.MESSAGE_WAIT_IPC_START);
            mIsSendIpcAfterIgn = true;
            DeviceMirrorDevice device = getConnectedDevice();
            if (device != null) {
                LogUtil.info(TAG, "notifyAudioStatusStartup already connected,"
                    + "does not send no device to IPC");
                return;
            } else {
                notifyAudioStatus(IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO,
                    null, true, mode);
            }
        } else {
            LogUtil.info(TAG, "notifyAudioStatusStartup retry :" + mode);
            Message message = new Message();
            message.what = Const.MESSAGE_WAIT_IPC_START;
            message.arg1 = mode;
            sendMessageDelayed(message, Const.TIME_DELAY_WAIT_IPC_START);
        }
    }

    /**
     * charge is mediahub's front port.
     * MediaHub portNum infomation in next web:
     * https://600.sandamelco.jp/Wiki2/display/CACPJ/MediaHub
     */
    private boolean isMediaHubFrontPort(int portNo) {
        String vehicleType = ProjectionProperties.getInstance().get(VehicleConst.DEBUG_VEHICLE_TYPE, "CompassMX");
        LogUtil.info(TAG, "vehicleType: " + vehicleType
                        + " portNo = " + portNo);
        if (vehicleType.equals("CompassMX")) {
            LogUtil.info(TAG, "Hu is CompassMx");
            return (portNo == MEDIAHUB_PROT_NUMBER_3
                    || portNo == MEDIAHUB_PROT_NUMBER_4);
        } else if (vehicleType.equals("TOROMCA")) {
            LogUtil.info(TAG, "Hu is TOROMCA");

            // TOROMCA MediaHub infomation is not clear.
            // so return true
            return true;
        } else if (vehicleType.equals("Renegade")) {
            LogUtil.info(TAG, "Hu is Renegade");

            // Renegade MediaHub infomation is not clear.
            // so return true
            return true;
        } else if (vehicleType.equals("Tipo")) {
            LogUtil.info(TAG, "Hu is Tipo");

            // Tipo MediaHub infomation is not clear.
            // so return true
            return true;
        } else if (vehicleType.equals("Mobi")) {
            LogUtil.info(TAG, "Hu is Mobi");

            // Mobi MediaHub infomation is not clear.
            // so return true
            return true;
        } else if (vehicleType.equals("500BEV")) {
            LogUtil.info(TAG, "Hu is 500BEV");
            return portNo == MEDIAHUB_PROT_NUMBER_1;
        } else if (vehicleType.equals("GCherokee")) {
            return (portNo == MEDIAHUB_PROT_NUMBER_1
                    || portNo == MEDIAHUB_PROT_NUMBER_2
                    || portNo == MEDIAHUB_PROT_NUMBER_3
                    || portNo == MEDIAHUB_PROT_NUMBER_4);
        } else if (vehicleType.equals("Strada")) {
            return portNo == MEDIAHUB_PROT_NUMBER_3;
        } else {
            LogUtil.info(TAG, "Hu has no this vehicle type.");
            return true;
        }
    }

    /**
     * get Ap interface name.
     */
    public String getApInterfaceName() {
        String result = null;
        if (mConnectionManagementServiceManager != null) {
            result = mConnectionManagementServiceManager.getApInterfaceName();
        }
        LogUtil.info(TAG, "getApInterfaceName is :" + result);
        return result;
    }

    /**
     * fwServiceReboot, reset ibinder.
     */
    public void fwServiceReboot(Intent intent) {
        LogUtil.info(TAG, "fwServiceReboot");
        if (intent != null) {
            IBinder binder;
            // Check AudioModeManager
            binder = intent.getExtras().getBinder(AUDIO_MODE_MANAGER);
            if (binder != null) {
                LogUtil.info(TAG, "AudioModeManager is disconnected. Recoonection");
                // AudioModeManager.setBinder(binder);
                // TODO:
            }

            // Check CPUComManager(VCPU)
            binder = intent.getExtras().getBinder(CPU_COM_SERVICE);
            if (binder != null) {
                LogUtil.info(TAG, "CPUComManager is disconnected. Recoonection");
                // TODO:
            }

            // Check VehicleConfigManager(Read)
            binder = intent.getExtras().getBinder(VEHICLE_CONFIG_READER_SERVICE);
            if (binder != null) {
                LogUtil.info(TAG, "VehicleConfigManager is disconnected. Recoonection");
                // VehicleConfigManager.setReaderBinder(binder);
                // TODO
            }

            // Check PopupService
            binder = intent.getExtras().getBinder(POPUP_SERVICE);
            if (binder != null) {
                LogUtil.info(TAG, "PopupService is disconnected. Recoonection");
                // PopupManager.setBinder(binder);
                ResourceManager.getInstance().reSetPopupbinder(binder);
            }

            // Check KeyInstallDiagService
            binder = intent.getExtras().getBinder(KEYINSTALLDIAG_SERVICE);
            if (binder != null) {
                LogUtil.info(TAG, "PopupService is disconnected. Recoonection");
                //KeyInstallDiagServiceManager.setBinder(binder);
            }
        }
    }

    private boolean isCpWifiChannelAvailable() {
        if (mConnectionManagementServiceManager == null) {
            LogUtil.info(TAG, "mConnectionManagementServiceManager is null");
        }
        if (mCpWifiChannels5g != null && mCpWifiChannels5g.length > 0) {
            return true;
        }
        if (mCpWifiChannels2g != null && mCpWifiChannels2g.length > 0) {
            return true;
        }
        LogUtil.info(TAG, "isCpWifiChannelAvailable: false");
        return false;
    }

    /**
     * Get audio repetition.
     *
     * @return isAudioRepetion true:could send data to IPC false: could not send data to IPC.
     */
    public boolean isAudioRepetition(boolean isVehicleIpcSetupAudioRepetition) {
        int featureId = FeatureSet.FEATURE_IPC_TYPE.getFeatureId();
        int ipcType = 0;
        boolean isAudioRepetion = VehicleDataProvider.getInstance(mContext).getIsAudioRepetion();
        if (mFeatureSetService != null) {
            try {
                ipcType = mFeatureSetService.getIntFeature(featureId);
                // LogUtil.info(TAG, "isAudioRepetion ipcType:" + ipcType);
            } catch (RemoteException ex) {
                LogUtil.info(TAG, "mFeatureSetService RemoteException:");
                ex.printStackTrace();
            }
        }
        if (ipcType == Const.IPC_FEASURESET_VALUE_8) {
            // CACDF-69143, add Ipc Audio Repetition check for 332 and 250.
            if (isAudioRepetion && isVehicleIpcSetupAudioRepetition) {
                return true;
            } else {
                return false;
            }
        }
        if (ipcType == Const.IPC_FEASURESET_VALUE_9) {
            return true;
        }
        return isAudioRepetion;
    }

    /**
     * according to vehicle model to decide whether send ipc audio status including no device.
     */
    public boolean isNotifyIpcAudioNoDeviceInfo() {
        int featureId = FeatureSet.FEATURE_IPC_TYPE.getFeatureId();
        int ipcType = 0;
        if (mFeatureSetService != null) {
            try {
                ipcType = mFeatureSetService.getIntFeature(featureId);
                // LogUtil.info(TAG, "isNotifyIpcAudioNoDeviceInfo ipcType:" + ipcType);
            } catch (RemoteException ex) {
                LogUtil.info(TAG, "mFeatureSetService RemoteException:");
                ex.printStackTrace();
            }
        }
        if (ipcType == Const.IPC_FEASURESET_VALUE_2
            || ipcType == Const.IPC_FEASURESET_VALUE_3
            || ipcType == Const.IPC_FEASURESET_VALUE_7
            || ipcType == Const.IPC_FEASURESET_VALUE_9) {
            return true;
        }
        return false;
    }

}
