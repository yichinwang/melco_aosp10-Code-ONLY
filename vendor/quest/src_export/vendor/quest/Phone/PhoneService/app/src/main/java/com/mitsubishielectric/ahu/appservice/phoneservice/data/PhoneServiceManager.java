/**
 * @file       PhoneServiceManager.java
 * @brief      This file handles all contacts and call related functionality.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Keerthy. S
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import static com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants.EMPTY_STRING;
import static com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants.MARKET_TYPE_APAC;

import android.app.PendingIntent;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.media.AudioManager;
import android.os.BadParcelableException;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Process;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.os.UserHandle;
import android.telecom.Call;
import android.telecom.TelecomManager;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPowerOffState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.phoneservice.IDeviceManagerServiceStatus;
import com.mitsubishielectric.ahu.appservice.phoneservice.cansignal.cpucom.CanSignalCpuComManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.BluetoothHeadsetManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.CallStateManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.IAudioManagerInterface;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.PhoneAudioManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceUtilities;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts.ContactsManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts.ContactsSortingManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.recents.RecentCallsManager;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerMediaCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerVehicleCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IProjectionDeviceManagerCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.ITbmDeviceManagerCallBacks;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.CallListItem;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.DisplayInformation;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneStatus;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.INotifyCallStatus;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.INotifyHMI;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.INotifyMedia;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.INotifyVehicle;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.IPhoneService;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.RecentData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @brief This class performs all contacts and call related functionality.
 */
public class PhoneServiceManager extends IPhoneService.Stub implements IDeviceManagerServiceStatus,
        DriverDistractionManager.IDdListener, PhoneExternalInputKeyManager.IHardKeyListener, IPersonalAccountCallBacks,
        IPhoneServiceManager, IIpcPhoneServiceNotifications, IAudioStateListener, IAudioManagerInterface,
        IPhoneBookDbDecryptionListener, ISystemSettingsServiceNotifications,
        PhoneFeatureSetServiceManager.IFeatureSetServiceListener, AppRestoreManager.IRestoreCallback {

    /**
     * String for printing log message.
     */
    private static final String LOG_MSG_EXCEPTION = "";

    /**
     * Constants for comparing in conditions
     */
    private static final int CONST_VAL_TEN = 10;

    /**
     * Constant for getting zeroth item
     */
    private static final int CONSTANT_VALUE_ZERO = 0;

    /**
     * Constant for getting first item
     */
    private static final int CONSTANT_VALUE_ONE = 1;

    /**
     * Constant for getting second item
     */
    private static final int CONSTANT_VALUE_TWO = 2;

    /**
     * Call list type in DisplayInformation
     */
    private static final int LIST_TYPE_LAST_CALL = 2;

    /**
     * Favorite list type in DisplayInformation
     */
    private static final int LIST_TYPE_FAVORITE = 4;

    /**
     * Constant for list size 0
     */
    private static final int LIST_SIZE_ZERO = 0;

    /**
     * Constant for list size 1
     */
    private static final int LIST_SIZE_ONE = 1;

    /**
     * Constant for invalid profile
     */
    private static final int INVALID_PROFILE = -1;

    /**
     * Instance of Cyclic Log
     * Regex string for replacing special characters
     */
    private static final String REGEX_STRING = "[\\D]";

    /**
     * Constant value for Tracelog.
     */
    private static final String NO_RECEIVER_FOUND = "No Receivers found";

    /**
     * Constant value for Tracelog.
     */
    private static final String PACKAGE_MANAGER_NULL = "PackageManager is null";

    /**
     * Constant value for Tracelog.
     */
    private static final String  DEVICELIST = "deviceList ";


    /**
     * Constant value for Tracelog.
     */
    private static final String NULL_CALLDATA = "callData is null";

    /**
     * Constant value for Tracelog.
     */
    private static final String PHONESERVICE_MANAGER = "PhoneServiceManager ";

    /**
     * Constant value for Tracelog.
     */
    private static final String FAILURE_OCCURED = "Failure occured";

    /**
     * Constant value for Tracelog.
     */
    private static final String ILLEGAL_ARGUMENT_EXCEPTION = "IllegalArgumentException";

    /**
     * Constant value for Tracelog.
     */
    private static final String EXCEPTION_OCCURED = "Exception occured";

    /**
     * Constant value for Tracelog.
     */
    private static final String PHONESERVICE_MANAGER_RINGTONE =
            "PhoneServiceManager setRingtoneMuteStatus phoneAudioManager instance is null";

    /**
     * Constant value for Tracelog.
     */
    private static final String DEVICE_ID = "deviceId : ";

    /**
     * Constant value for Tracelog.
     */
    private static final String DEVICEID = "deviceId ";

    /**
     * Constant value for Tracelog.
     */
    private static final String DEVICESERVICE_NULL = "mDeviceService is null";

    /**
     * Constant value for Tracelog.
     */
    private static final String PAIRED_DEVICE_LISTMAP = "mPairedDeviceListMap : ";

    /**
     * Constant value for Tracelog.
     */
    private static final String NULL_PAIREDDEVICE_LISTMAP = "mPairedDeviceListMap is null";

    /**
     * Constant value for Tracelog.
     */
    private static final String DEVICE_SERVICE_NULL = "mDeviceService is null.";

    /**
     * Constant value for Tracelog.
     */
    private static final String NOTIFY_DIALNUMBER_RECENT = "PhoneServiceManager >> notifyDialNumberFromRecent ";

    /**
     * Constant value for Tracelog.
     */
    private static final String CALL_LIST_ITEM = " callListItems.size() ";

    /**
     * Constant value for Tracelog.
     */
    private static final String VEHICLE_CONFIGMANAGER = ">> VehicleConfigManager.getInstance() is null";

    /**
     * Constant value for Tracelog.
     */
    private static final String NOTIFY_RESTRICTION_CHANGED = "notifyERestrictionStateChanged - Type : ";

    /**
     * Constant value for Tracelog.
     */
    private static final String CALL_LIST_EMPTY = "callList is null or empty";

    /**
     * Constant value for Tracelog.
     */
    private static final String JSONEXCEPTION = "jsonExceptionObj : ";

    /**
     * Constant value for Tracelog.
     */
    private static final String  IPC_PHONE_SERVICE_MANAGER_NULL = "mIpcPhoneServiceManager is null ";

    /**
     * Constant value for Tracelog.
     */
    private static final String NULL_IPC_PHONE_SERVICE_MANAGER = " mIpcPhoneServiceManager is null ";

    /**
     * Constant value for Tracelog.
     */
    private static final  String DISPLAY_INFO_NULL = "displayInformation is null or type of list is invalid";

    /**
     * Constant value for Tracelog.
     */
    private static final String VEHICLE_NOT_SUPPORTED = "Vehicle model not supported";

    /**
     * Constant value for Tracelog.
     */
    private static final String DEVICE_DATA = "deviceData : ";

    /**
     * Constant value for Tracelog.
     */
    private static final String BROADCAST_CALLBACK = "broadCastCallbacks broadcastCount = ";

    /**
     * Constant value for Tracelog.
     */
    private static final String NOTIFICATION_TYPE = "notificationType = ";

    /**
     * Constant value for Tracelog.
     */
    private static final String NOTIFY_CALL_STATUS = "NOTIFY_CALL_STATUS";

    /**
     * Constant value for Tracelog.
     */
    private static final String LOG_PHONE_SERVICE_MANAGER = "PhoneServiceManage";

    /**
     * Constant value for Tracelog.
     */
    private static final String BROADCAST_NO_VHICLE_SUPPORT = " broadCastCallbacks No vehicle support";

    /**
     * Constant value for Tracelog.
     */
    private static final String UNHANDLED_NOTIFICATION = "Unhandled notificationType";

    /**
     * Constant value for Tracelog.
     */
    private static final String ANDROID_AUTO_CONNECTION = "mAndroidAutoConnectionMap : ";

    /**
     * Constant value for Tracelog.
     */

    private static final String LOG_DEVICE_IPS_MANAGER_NULL = ">> device/mIpcPhoneServiceManager is null";

    /**
     * Constant String for RemoteException.
     */

    private static final String LOG_REMOTE_EXCEPTION = "RemoteException has occurred";

    /*
    * Initialize the broadcast coount to zero
    */
    private static final int INIT_BROADCAST_COUNT = 0;

    /**
     *  Static instance of BluetoothHeadsetManager
     */
    private static PhoneServiceManager sInstance;

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogerInstance
            = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);

    /**
     * Variable to store last disconnected Device's id
     */
    private int mLastDisconnectedDeviceId = 0;

    /**
     * Variable to store short key press and long key press events
     */
    private int mKeyAction = PhoneServiceConstants.INVALID_KEY_ACTION;

    /**
     * Variable to store driver distraction state
     */
    private int mDriverDistractionSate;

    /**
     * Variable to store vehicle model
     */
    private String mVehicleModel = null;

    /**
     * Variable to store the value of voice recognition status.
     */
    private int mVoiceRecognitionStatus = PhoneServiceConstants.VOICE_RECOGNITION_DISCONNECTED;

    /**
     * Variable to store object of Iipcmanagerserviceinterface.
     */
    private IpcPhoneServiceManager mIpcPhoneServiceManager = null;

    /**
     * Saves the list of callbacks to send notifications to HMI.
     */
    private final RemoteCallbackList<INotifyHMI> mCallbacks = new RemoteCallbackList<>();


    /**
     * Saves the list of callbacks to send notifications to Vehicle.
     */
    private final RemoteCallbackList<INotifyVehicle> mVehicleCallbacks = new RemoteCallbackList<>();

    /**
     * Saves the list of callbacks to send notifications to IUserDataManager.
     */
    private final RemoteCallbackList<INotifyCallStatus> mSecondPartyAdapterCallbacks = new RemoteCallbackList<>();

    /**
     * Saves the Context.
     */
    private Context mContext = null;

    /**
     * Instance of CallStateManager to handle the call operations
     */
    private CallStateManager mCallStateManager;

    /**
     * DeviceManagerServiceConnection instance to manage service connection
     */
    private DeviceManagerServiceConnection mDeviceManagerServiceConnection;

    /**
     * IDeviceNotifyHMi class instance to manage callbacks
     */
    private DeviceServiceEventListener mDeviceServiceEventListener;

    /**
     * IProjectionDeviceManagerCallbacks class instance to manage callbacks
     */
    private DeviceServiceProjectionEventListener mDeviceServiceProjectionEventListener;

    /**
     * IDeviceNotifyHMi class instance to manage Media callbacks
     */
    private DeviceServiceMediaEventListener mDeviceServiceMediaEventListener;

    /**
     * IDeviceNotifyHMi class instance to manage Vehicle callbacks
     */
    private DeviceServiceVehicleEventListener mDeviceServiceVehicleEventListener;

    /**
     * ITbmDeviceManagerCallBacks class instance to manage DeviceManager Tbm callbacks
     */
    private DeviceTbmCallStateEventListener mDeviceTbmCallStateEventListener;

    /**
     * Instance of FavoriteContactManager to handle the contacts favorite operations
     */
    private FavoriteContactManager mFavoriteContactManager;

    /**
     * Instance of IDeviceService to handle Device service mNotificationCenterManager
     */
    private IDeviceManagerService mDeviceService;

    /**
     * Instance of ContactsManager.
     */
    private ContactsManager mContactsManager;

    /**
     * Instance of RecentCallsManager.
     */
    private RecentCallsManager mRecentsManager;

    /**
     * Instance of BluetoothHeadsetManager
     */
    private BluetoothHeadsetManager mBluetoothHeadsetManager;

    /**
     * Instance that returns the market type.
     */
    private Integer mMarketType = null;

    /**
     * Instance that store the actual siri status.
     */
    private boolean mActualSiriStatus = false;

    /**
     * Instance that store the active siri device.
     */
    private String mActiveSiriDevice = null;

    /**
     * Instance that store the last active package name
     */
    private String mLastActivePackageName = null;

    /**
     * variable to  keeps the country code.
     */
    private Integer mCountryCode = null;

    /**
     * variable to  keeps the ecall proxi value.
     */
    private Integer mEcallProxy = null;

    /**
     * variable to  keep the Phone information on cluster proxi value.
     */
    private Integer mProxyPhoneInformationOnCluster = null;

    /**
     * list to store emergency and towing numbers;
     */
    private List<String> mEmergencyNumbers =
            ECallAssistant.getECallEmergencyNumbers(PhoneServiceConstants.DEFAULT_COUNTRY_CODE);

    /**
     * Instance of Personal Account Manager class
     */
    private PersonalAccountManager mPersonalAccountManager;

    /**
     * Instance of PhoneDbHandler
     */
    private PhoneDbHandler mPhoneDbHandler;

    /**
     * Instance of CallDbHandler
     */
    private CallDbHandler mCallDbHandler;

    /**
     * Instance of IBinder
     */
    private IBinder mVehicleConfigReaderService;

    /**
     * Instance of Driver Distraction Manager
     */
    private DriverDistractionManager mDriverDistractionManager;

    /**
     * Instance of PhoneExternalInputKeyManager.
     */
    private PhoneExternalInputKeyManager mPhoneExternalInputKeyManager;


    /**
     * Instance of PhoneInfotainmentStateManager.
     */
    private PhoneInfotainmentStateManager mInfotainmentStateManager;

    /**
     * Instance of AppRestoreManager.
     */
    private AppRestoreManager mAppRestoreManager;

    /**
     * Saves the list of callbacks to send notifications to Media.
     */
    private final RemoteCallbackList<INotifyMedia> mMediaCallbacks = new RemoteCallbackList<>();

    /**
     * Variable to store user selected device id
     */
    private CopyOnWriteArrayList<String> mUserSelectedDevices = new CopyOnWriteArrayList<>();

    /**
     * default audio state
     */
    private int mAudioState = PhoneServiceConstants.DEFAULT_AUDIO_STATE;


    /**
     * variable for storing  whether towing assistance is enabled or not.
     */
    private boolean mTowingAssistEnabled;

    /**
     * Current screen in hmi.
     */
    private int mCurrentHmiScreen;

    /**
     * Instance of phone service handler
     */
    private PhoneServiceManagerEventHandler mPhoneServiceManagerEventHandler;

    /**
     * variable to keep the device id of active phone.
     */
    private String mActivePhone = null;

    /**
     * Stores list of paired devices.
     */
    private Map<String, DeviceData> mPairedDeviceListMap = null;

    /**
     * Stores device id of connected devices.
     */
    private Map<String, Integer> mConnectedDeviceListMap = null;

    /**
     * Stores the profile connected for each device.
     */
    private Map<String, Integer> mDeviceProfileMap = new ConcurrentHashMap<>();

    /**
     * Stores the latest available favourite list in phoneservice.
     */
    private ArrayList<String> mIpcLastAvailableFavorite = new ArrayList<>();

    /**
     * App stop status.
     */
    private boolean mAppStopStatus = false;

    /**
     * Back button subscribe status.
     */
    private boolean mIsBackButtonSubscribe = false;

    /**
     * Back button subscribe depending on screen off status.
     */
    private boolean mIsBackButtonScreenOff = false;
    /**
     * Pending broadcast item Map.
     */
    private Map<Integer, Bundle> mPendingBroadcastMap = new ConcurrentHashMap<>();

    /**
     * Variable to denote SystemSettingsInterfaceManager.
     */
    private SystemSettingsInterfaceManager mSystemSettingsInterfaceManager;

    /**
     * PhoneServiceUtilities instance.
     */
    private PhoneServiceUtilities mPhoneServiceUtilities;

    /**
     * Android auto device Connection map.
     */
    private ConcurrentHashMap<String, Long> mAndroidAutoConnectionMap = new ConcurrentHashMap<>();

    /**
     * Car play device Connection map.
     */
    private ConcurrentHashMap<String, Long> mCarPlayConnectionMap = new ConcurrentHashMap<>();

    /**
     * Car life device Connection map.
     */
    private ConcurrentHashMap<String, Long> mCarLifeConnectionMap = new ConcurrentHashMap<>();

    /**
     * PhoneServiceUtilities instance.
     */
    private ConcurrentHashMap<String, String> mHashMapNumber = new ConcurrentHashMap<>();

    /**
     * HashMap for storing previously send device data to Ipc.
     */
    private ConcurrentHashMap<String, DeviceData> mIpcPreviousDeviceDataMap = new ConcurrentHashMap<>();

    /**
     * HashMap to store the deviceId with call status
     */
    private Map<String, String> mPhoneCallDataMap = new ConcurrentHashMap<>();

    /**
     * Variable to denote DeviceMirroringServiceManager.
     */
    private DeviceMirroringServiceManager mDeviceMirroringServiceManager;

    /*
     * Last Vr state send to vcpu
     */
    private int mLastVrstate;

    /**
     * Last Call state state send to vcpu
     */
    private int mLastCallstate;

    /**
     * Variable to store TBM connection status.
     */
    private Integer mTbmStatus = null;

    /**
     * variable to get keep the status of Tbm calls.
     */
    private int mIsECallInProgress = DeviceConstants.EPhoneCallStatus.TERMINATED;

    /**
     * variable to store the feature set service bind status.
     */
    private boolean mIsFeatureSetServiceBonded = false;

    /**
     * Instance of CanSignalCpuComManager
     */
    private CanSignalCpuComManager mCanSignalCpucomManager;
    /**
     * variable used to keep device Id
     */
    private String mDeviceId;

    /**
     * Instance of PhoneFeatureSetServiceManager to communicate with FeatureSetService.
     */
    private PhoneFeatureSetServiceManager mPhoneFeatureSetServiceManager;

    /**
     * Variable to store exception Message.
     */
    private String mExceptionMessage;

    /**
     * Variable to store enable multi phone support setting status.
     */
    private boolean mIsMultiPhoneSupportEnabled = false;

    /**
     * Variable to store dial status.
     */
    private boolean mIsDialCallAvailable = false;

    /**
     * Variable to store dial status.
     */
    private boolean mIsCallActive = false;

    /**
     * Variable used to store last device connected status.
     */
    private boolean mLastDeviceConnectedStatus = false;

    /**
     * Variable used to store audio source id.
     */
    private int mAudioSourceIdForTomTomVr = PhoneServiceConstants.INVALID_VALUE;

    /**
     * Variable used to store alexa audio source id.
     */
    private int mAudioSourceIdForAlexaVr = PhoneServiceConstants.INVALID_VALUE;

    /**
     * @brief Default constructor of PhoneServiceManager.
     */
    private PhoneServiceManager() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PhoneServiceManager : constructor");
        TraceLog.exitLog();
    }

    /**
     * @brief Constructor performs initialisation and registers intent filter.
     * @param context : Service context.
     */
    private PhoneServiceManager(Context context) {
        TraceLog.entryLog();
        sLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);
        if (context != null) {
            mContext = context;
            mDeviceMirroringServiceManager = new DeviceMirroringServiceManager(mContext, this);
            mCallStateManager = new CallStateManager(mContext, mCallbacks, this, this);
            mPhoneServiceManagerEventHandler = new PhoneServiceManagerEventHandler(this);
            mDeviceManagerServiceConnection = new DeviceManagerServiceConnection();
            mDeviceServiceEventListener = new DeviceServiceEventListener();
            mDeviceServiceMediaEventListener = new DeviceServiceMediaEventListener();
            mDeviceServiceProjectionEventListener = new DeviceServiceProjectionEventListener();
            mDeviceServiceVehicleEventListener = new DeviceServiceVehicleEventListener();
            mDeviceTbmCallStateEventListener = new DeviceTbmCallStateEventListener();
            mContactsManager = new ContactsManager(mContext, this, this);
            mContactsManager.setPhoneBookDbInstanceRefreshListener(this);
            mRecentsManager = new RecentCallsManager(mContext, this);
            mFavoriteContactManager = new FavoriteContactManager(mContext, this);
            mBluetoothHeadsetManager
                    = BluetoothHeadsetManager.getInstance(mContext, this);
            mPhoneDbHandler = PhoneDbHandler.getInstance(mContext);
            mCallDbHandler = CallDbHandler.getInstance(mContext);
            mPersonalAccountManager = new PersonalAccountManager(mContext, this);
            mSystemSettingsInterfaceManager = SystemSettingsInterfaceManager.getInstance();
            mCanSignalCpucomManager = CanSignalCpuComManager.getInstance();
            mSystemSettingsInterfaceManager.setListener(this);
            mPhoneServiceUtilities = new PhoneServiceUtilities(context);
            sendBroadcastForPhoneBgListener();
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_CONSTRUCTOR_CONTEXT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get singleton instance of BluetoothHeadsetManager
     * @param context : Instance of context
     * @return BluetoothHeadsetManager : instance of BluetoothHeadsetManager
     */
    public static synchronized PhoneServiceManager getInstance(Context context) {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new PhoneServiceManager(context);
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * Method to connect with Services after ExtSrv Connection
     */
    public void connectToServicesAfterExtSrvConnection() {
        TraceLog.entryLog();
        mDeviceMirroringServiceManager.bindDeviceMirroringService(mContext);
        mPersonalAccountManager.bindPersonalAccountService(mContext);
        bindDeviceService();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set instance of mic mute state change listener.
     */
    public void setListenerForMicMuteStateChange() {
        if (mCallStateManager != null) {
            mCallStateManager.setListenerForMicMuteStateChange();
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "mCallStateManager is null");

        }
    }

    /**
     * @brief Method to set AudioManagerEventListener.
     */
    public void setAudioManagerInterfaceListener() {
        TraceLog.entryLog();
        PhoneAudioManager phoneAudioManager = PhoneAudioManager.getInstance();
        if (phoneAudioManager != null) {
            phoneAudioManager.setRingtoneMicMuteListener(this);
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_PHONE_AUDIO_MANAGER_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "phoneAudioManager is null");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify binded app/service about ignition status
     * @param ignitionState Ignition state
     */
    public void notifyVehiclePowerStatus(int ignitionState) {
        TraceLog.entryLog();
        mContactsManager.notifyVehiclePowerStatus(ignitionState);
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IGNITION_STATUS, ignitionState,
                "Ignition status:" + ignitionState);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Ignition status:" + ignitionState);
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneServiceConstants.KeyType.KEY_VEHICLE_POWER_STATUS, ignitionState);
        broadCastCallbacks(PhoneServiceConstants.NotificationType.NOTIFY_VEHICLE_POWER_STATUS, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to check if Dial is available
     * @return boolean : true if dialling can be started
     */
    public boolean isDialFeatureAvailable() {
        boolean isDialFeatureAvailable = false;
        if (mCallStateManager != null) {
            isDialFeatureAvailable = mCallStateManager.isDialFeatureAvailable();
        }
        sLogerInstance.info(PhoneServiceLogIds.PSM_IS_DIAL_FEATURE_AVAILABLE, isDialFeatureAvailable);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PSM isDialFeatureAvailable=" + isDialFeatureAvailable);
        return isDialFeatureAvailable;
    }

    /**
     * @brief Checks whether E-Call is active
     * @return boolean true if E-Call is active
     */
    public boolean isEcallInProgress() {
        boolean status = mIsECallInProgress == DeviceConstants.EPhoneCallStatus.STARTED;
        sLogerInstance.info(PhoneServiceLogIds.PSM_IS_ECALL_IN_PROGRESS, status);
        return status;
    }

    /**
     * @brief Method to send broadcast to invoke phone background listener.
     */
    private void sendBroadcastForPhoneBgListener() {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putString(PhoneConstants.SHORTCUTLISTENER.KEY_SHORTCUT_LISTENER,
                PhoneConstants.SHORTCUTLISTENER.VALUE_SHORTCUT_LISTENER);
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        intent.putExtras(bundle);
        createIntentForPhoneBgListener(intent, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to create intent to invoke phone BG listener
     * @param implicitIntent : implicit intent for broad cast receiver
     * @param bundle : bundle for broad cast receiver
     */
    private void createIntentForPhoneBgListener(Intent implicitIntent, Bundle bundle) {
        TraceLog.entryLog();
        // Retrieve all Receivers that can match the given intent

        PackageManager pm = mContext.getPackageManager();
        if (pm != null) {
            List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(implicitIntent,
                    PhoneConstants.DEFAULT_INDEX_ZERO);
            if (resolveInfoList == null || resolveInfoList.size() != PhoneConstants.DEFAULT_VALUE_ONE) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, NO_RECEIVER_FOUND);
                sLogerInstance.warn(PhoneServiceLogIds.PSM_CIFPBL_NO_RECEIVER_FOUND);
            } else {
                Intent explicitIntent;
                for (ResolveInfo resolveInfo : resolveInfoList) {
                    explicitIntent = new Intent();
                    ComponentName componentName = new
                            ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                            resolveInfo.activityInfo.name);
                    explicitIntent.setComponent(componentName);
                    explicitIntent.putExtras(bundle);
                    explicitIntent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
                    mContext.sendBroadcast(explicitIntent, PhoneServiceConstants
                            .BROADCAST_PERMISSION_PHONE_SERVICE);
                    sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_SHORTCUT_LISTENER_BROADCAST_SUCCESSFUL,
                            "Successful shortcut listener broadcast",
                            "Successful shortcut listener broadcast");
                }
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PSM_CIFPBL_PACKAGE_MANAGER_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, PACKAGE_MANAGER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     *@brief This method using for setting the IIpcPhoneServiceNotifications.
     *@param iIpcPhoneServiceNotifications : passing the iIpcPhoneServiceNotifications instance..
     */
    public void setIpcPhoneServiceNotifications(IIpcPhoneServiceNotifications iIpcPhoneServiceNotifications) {
        if (iIpcPhoneServiceNotifications != null) {
            //Do nothing.
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_MIPC_PHONE_SERVICE_MANAGER_NULL,
                    "setIpcPhoneServiceNotifications iIpcPhoneServiceNotifications is null",
                    "setIpcPhoneServiceNotifications iIpcPhoneServiceNotifications is null");
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "iIpcPhoneServiceNotifications is null");
        }
    }

    /**
     * @brief To start dialing a number.
     * @param number : Number to be dialed.
     * @param deviceId : Device address.
     */
    @Override
    public void dial(String number, String deviceId) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_DIAL_CALLED_ON, deviceId,
                "Dial() called on " + deviceId);
        PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PHONE_SERVICE_NUMBER,
                " number " + number, Log.INFO);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Dial() called on " + deviceId
                + " number " + number);
        if (mDeviceService != null && (deviceId == null || deviceId.isEmpty())) {
            try {
                deviceId = mDeviceService.getActivePhone();
            } catch (RemoteException exception) {
                sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_DIAL_REMOTE_EXCEPTION,
                        exception.getMessage(), "PhoneServiceManager dial" + exception);
            }
        }
        List<DeviceData> deviceList = getConnectedDeviceList(
                PhoneServiceConstants.ProfileType.KEY_HFP_PROFILE);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, DEVICELIST + deviceList);
        if (deviceList != null && !deviceList.isEmpty()) {
            mCallStateManager.dial(number, deviceId);
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_DIAL_CONNECTED_DEVICES_LIST_SIZE,
                    deviceList.size());
        } else {
            dialToDmm(number);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Invoke dial API to DMM
     * @param phoneNumber : Phone number to dial with
     */
    public void dialToDmm(String phoneNumber) {
        if (mDeviceMirroringServiceManager != null) {
            mDeviceMirroringServiceManager.dial(phoneNumber);
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mDeviceMirroringServiceManager is null");
        }
    }

    /**
     * @brief To initialise ExternalInputKeyManager.
     */
    public void initialiseExternalInputKeyManager() {
        TraceLog.entryLog();
        mPhoneExternalInputKeyManager = PhoneExternalInputKeyManager.getInstance(mContext);
        mPhoneExternalInputKeyManager.setHardKeyListener(this);
        try {
            registerHardKeys();
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(PhoneServiceConstants.TAG, remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To initialise ExternalInputKeyManager.
     */
    public void initialiseDriverDistractionManager() {
        TraceLog.entryLog();
        mDriverDistractionManager = DriverDistractionManager.getInstance(
                getJudgementType(), getCountryCode());
        mDriverDistractionManager.setDdListener(this);
        try {
            mDriverDistractionManager.registerDdListener();
        } catch (RemoteException | IllegalStateException exception) {
            TraceLog.exceptionLog(PhoneServiceConstants.TAG, exception);
            sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_INITIALIZE_DD_MANANGER_REMOTE_EXCEPTION,
                    exception.getMessage(), "Remote/illegalStateException " + exception);
        }

        TraceLog.exitLog();
    }


    /**
     * @brief To initialise Ism Manager.
     */
    public void initialiseIsmManager() {
        TraceLog.entryLog();
        mInfotainmentStateManager = PhoneInfotainmentStateManager.getInstance(mContext);
        mInfotainmentStateManager.setAudioStateListener(this);
        mInfotainmentStateManager.setPhoneServiceManager(this);
        TraceLog.exitLog();
    }

    /**
     * @brief To initialise Feature Set Service Manager.
     */

    public void initialiseFeatureSetServiceManager() {
        TraceLog.entryLog();
        mPhoneFeatureSetServiceManager = PhoneFeatureSetServiceManager.getInstance(mContext);
        mPhoneFeatureSetServiceManager.setFeatureSetServiceListener(this);
        TraceLog.exitLog();
    }

    /**
     * @brief To get  PhoneInfotainmentStateManager.
     */
    public PhoneInfotainmentStateManager getIsmManager() {
        TraceLog.entryLog();

        TraceLog.exitLog();
        return mInfotainmentStateManager;
    }

    /**
     * @brief Method get initial value of Proxy repetition value
     */
    public void initializePhoneRepetitionStatus() {
        TraceLog.entryLog();
        mIpcPhoneServiceManager = IpcPhoneServiceManager.getInstance(mContext, this);
        mIpcPhoneServiceManager.getPhoneProxyRepetitionStatus();
        mIpcPhoneServiceManager.getPhoneBrowsingEnableStatus();
        TraceLog.exitLog();
    }

    /**
     * @brief To send Dtmf tone to the specified call for the digit.
     * @param callData : CallData object instance.
     * @param digit : The digit for which to play a DTMF tone.
     */
    @Override
    public void playDtmfTone(CallData callData, char digit) {
        TraceLog.entryLog();
        byte digitByte = (byte) (digit & PhoneServiceConstants.HEX_MASK);
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_DIGIT, digitByte, "digit " + digitByte);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "digit " + digitByte);
        if (callData != null) {
            String deviceId = callData.getDeviceId();
            if (deviceId != null) {
                BluetoothDevice bluetoothDevice = getDeviceFromId(deviceId);
                // CACDF-9108 -  BluetoothHeadsetClient.sendDTMF() is used to play dtmf tone.
                if (bluetoothDevice != null) {
                    mBluetoothHeadsetManager.sendDtmf(bluetoothDevice, digitByte);
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds.PSM_PDT_BLUETOOTH_DEVICE_NULL);
                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PSM_PDT_DEVICE_ID_NULL);
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PSM_PDT_CALL_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method request to Emergency number.
     * @return List&lt;String&gt; Returns list of strings .
     */
    @Override
    public List<String> getEmergencyNumbers() {
        TraceLog.entryLog();
        int countryCode = getCountryCode();
        getEmergencyNumbersForCountryCode(countryCode);
        List<String> emergencyNumbers = new ArrayList<>();
        String emergencyNumber = PhoneServiceConstants.STRING_EMPTY;
        String towingNumber = PhoneServiceConstants.STRING_EMPTY;
        if (countryCode > PhoneServiceConstants.INVALID_COUNTRY_CODE && mEmergencyNumbers != null) {
            emergencyNumber = mEmergencyNumbers.get(PhoneServiceConstants.EMERGENCY_NUMBER_INDEX);
            towingNumber = mEmergencyNumbers.get(PhoneServiceConstants.TOWING_NUMBER_INDEX);
        }
        if (emergencyNumber.isEmpty()) {
            emergencyNumber = PhoneServiceConstants.DEFAULT_EMERGENCY_NUMBER;
        }
        emergencyNumbers.add(emergencyNumber);
        PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_PSM_GET_EMERGENCY_NUMBER,
                "EMERGENCY NUMBER " + emergencyNumber, Log.INFO);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "EMERGENCY NUMBER " + emergencyNumber);
        emergencyNumbers.add(towingNumber);
        PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PHONE_SERVICE_TOWING_NUMBER,
                "TOWING NUMBER " + towingNumber, Log.INFO);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "TOWING NUMBER " + towingNumber);
        TraceLog.exitLog();
        return emergencyNumbers;
    }

    /**
     * @breif Method used to update personal DB for user defined emergency numbers
     * @param type :  index position of emergency number.
     * @param changeNumber : represents the changed value;
     * @throws RemoteException : throws  RemoteException
     */
    @Override
    public void setEmergencyNumbers(int type, String changeNumber) throws RemoteException {
        TraceLog.entryLog();
        HashMap<String, PhoneHandlerData> hashMap = new HashMap<>();
        PhoneHandlerData phoneHandlerData = new PhoneHandlerData();
        phoneHandlerData.setEmergencyNumbersData(type, changeNumber);
        hashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData.PHONE_SERVICE_SET_EMERGENCY_NUM,
                phoneHandlerData);
        mPhoneServiceManagerEventHandler.sendMessage(mPhoneServiceManagerEventHandler
                .obtainMessage(PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_SET_EMERGENCY_NUMS,
                        hashMap));
        TraceLog.exitLog();

    }

    /**
     * @breif Method used to reset the emergency number based to index  position.
     * @param resetPosition : 0 for emergency_number and 1 for towing number.
     * @throws RemoteException : throws RemoteException.
     */
    @Override
    public void resetEmergencyNumber(int resetPosition) throws RemoteException {
        TraceLog.entryLog();

        HashMap<String, Integer> hashMap = new HashMap<>();
        hashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData.PHONE_SERVICE_RESET_EMERGENCY_NUM,
                resetPosition);
        mPhoneServiceManagerEventHandler.sendMessage(mPhoneServiceManagerEventHandler
                .obtainMessage(PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_RESET_EMERGENCY_NUMS,
                        hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get the download status.
     * @param deviceId : Represents the device id.
     * @return int : Returns the download status.
     *               Returns 0xF1, if download starts.else returns 0xF2.
     */
    @Override
    public int getPhoneDataDownloadStatus(String deviceId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mContactsManager.getPhoneDataDownloadStatus(deviceId);
    }

    /**
     * @brief Method used to get the recents download status.
     * @param deviceId : Represents the device id.
     * @return int : Returns the download status.
     *               Returns 0xF1, if download starts.else returns 0xFA.
     */
    @Override
    public int getRecentsDataDownloadStatus(String deviceId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRecentsManager.getRecentsDownloadStatus(deviceId);
    }

    /**
     * @brief Method used to register callback method of media.
     * @param mediaCallback : Instance of INotifyMedia.
     */
    @Override
    public void registerMediaCallbacks(INotifyMedia mediaCallback) {
        TraceLog.entryLog();
        mMediaCallbacks.register(mediaCallback);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister callback method of media.
     * @param mediaCallback : Instance of INotifyMedia.
     */
    @Override
    public void unregisterMediaCallbacks(INotifyMedia mediaCallback) {
        TraceLog.entryLog();
        mMediaCallbacks.unregister(mediaCallback);
        TraceLog.exitLog();
    }

    /**
     *  @brief To terminate an active call.
     *  @param callData : object of CallData class for the call.
     */
    @Override
    public void terminateCall(CallData callData) {
        TraceLog.entryLog();
        if (callData != null) {
            mCallStateManager.terminateCall(callData);
            sLogerInstance.info(PhoneServiceLogIds.TELECOM_CALL_ID, callData.getTelecomCallId());
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PSM_TC_PHN_SRVC_MNGR_HOLDCALL_CALL_DATA_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, NULL_CALLDATA);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for terminating car play call.
     * @param motionEvent : touch event.
     */
    @Override
    public void terminateCarPlayCall(int motionEvent) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "touchEvent : " + motionEvent);
        sLogerInstance.info(PhoneServiceLogIds.PSM_TERMINATE_CALL_IS_CARPLAY_DATA, motionEvent);
        mDeviceMirroringServiceManager.endPhone(motionEvent);

        TraceLog.exitLog();
    }

    /**
     * @brief Method for set mic mute for car play call.
     * @param touchEvent : touch event.
     */
    @Override
    public void muteCarPlayCall(int touchEvent) throws RemoteException {
        TraceLog.entryLog();
        boolean muteStatus = getMuteStatus();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "touchEvent : " + touchEvent
                + "muteStatus" + muteStatus);
        sLogerInstance.info(PhoneServiceLogIds.PSM_MUTE_CALL_IS_CARPLAY_EVENT, touchEvent);
        sLogerInstance.info(PhoneServiceLogIds.PSM_MUTE_CALL_IS_CARPLAY_MUTE_STATUS, muteStatus);
        mDeviceMirroringServiceManager.setPhoneMuteStatus(muteStatus ? PhoneServiceConstants
                .DmmCallMuteStatus.MUTE : PhoneServiceConstants.DmmCallMuteStatus.UNMUTE, touchEvent);
        TraceLog.exitLog();
    }



    /**
     *  @brief Function to get the active calls.
     *  @return List&lt;CallData&gt;: List of calls.
     */
    @Override
    public List<CallData> getCurrentCalls() {
        TraceLog.entryLog();
        mPhoneServiceUtilities.enforcePersonalInfoPermission("PSM getCurrentCalls");
        List<DeviceData> deviceList = getConnectedDeviceList(
                PhoneServiceConstants.ProfileType.KEY_HFP_PROFILE);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, DEVICELIST + deviceList);
        List<CallData> list;
        if (deviceList != null && !deviceList.isEmpty()) {
            list = mCallStateManager.getNotifiedCallList();
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_DIAL_CONNECTED_DEVICES_LIST_SIZE,
                    deviceList.size());
        } else {
            list = mDeviceMirroringServiceManager.getCallDataListToNotify();
        }

        if (list != null) {
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CALL_LIST_SIZE, list.size(),
                    "Call list " + list.size());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Call list " + list.size());
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_GET_CURRENT_CALL_LIST_IS_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "list is null");
        }
        TraceLog.exitLog();
        return list;
    }

    /**
     * @brief Method to get vehicle model
     * @return int : Vehicle model will be returned.
     */
    @Override
    public int getVehicleModelVariant() {
        TraceLog.entryLog();
        int vehicleModel = PhoneServiceConstants.INVALID_VEHICLE_CONFIGURATION;
        switch (notifyVehicleInfo()) {
            case PhoneServiceConstants.VehicleModel.TORO:
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Vehicle model is TORO");
                vehicleModel = PhoneServiceConstants.VehicleLineConfiguration.TORO;
                break;
            case PhoneServiceConstants.VehicleModel.STRADA:
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Vehicle model is Strada");
                vehicleModel = PhoneServiceConstants.VehicleLineConfiguration.STRADA;
                break;
            case PhoneServiceConstants.VehicleModel.WL:
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Vehicle model is WL");
                vehicleModel = PhoneServiceConstants.VehicleLineConfiguration.WL;
                break;
            case PhoneServiceConstants.VehicleModel.BEV:
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Vehicle model is BEV");
                vehicleModel = PhoneServiceConstants.VehicleLineConfiguration.BEV;
                break;
            case PhoneServiceConstants.VehicleModel.TORO_MCA:
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Vehicle model is Toro MCA");
                vehicleModel = PhoneServiceConstants.VehicleLineConfiguration.TORO_MCA;
                break;
            case PhoneServiceConstants.VehicleModel.COMPASS:
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Vehicle model is Compass");
                vehicleModel = PhoneServiceConstants.VehicleLineConfiguration.COMPASS;
                break;
            case PhoneServiceConstants.VehicleModel.RENEGADE:
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Vehicle model is Renegade");
                vehicleModel = PhoneServiceConstants.VehicleLineConfiguration.RENEGADE;
                break;
            default:
                TraceLog.log(Log.WARN, PhoneServiceConstants.TAG,
                        "getVehicleModelVariant:Vehicle model is invalid");
                break;
        }
        TraceLog.exitLog();
        return vehicleModel;
    }

    @Override
    /**
     * @brief Method to get vehicle variant
     * @return int : Returns value Nafta/Non-Nafta
     */
    public int getVehicleVariant() {
        TraceLog.entryLog();
        int vehicleModel;
        String vehicleInfo = notifyVehicleInfo();
        //CACDF-90309/CACAQ-17270: Gen3 NAFTA vehicle models
        if (vehicleInfo.equals(PhoneServiceConstants.VehicleModel.DS)
                || vehicleInfo.equals(PhoneServiceConstants.VehicleModel.DT)
                || vehicleInfo.equals(PhoneServiceConstants.VehicleModel.DT25)
                || vehicleInfo.equals(PhoneServiceConstants.VehicleModel.HDCC)
                || vehicleInfo.equals(PhoneServiceConstants.VehicleModel.RU)
                || vehicleInfo.equals(PhoneServiceConstants.VehicleModel.PROMASTER)) {
            vehicleModel = PhoneConstants.NAFTA;
        } else {
            vehicleModel = PhoneConstants.NON_NAFTA;
        }
        TraceLog.exitLog();
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_VEHICLE_MODEL, vehicleModel);
        return vehicleModel;
    }

    /**
     * @brief Method for accept incoming call.
     * @param callData : CallData instance of current call.
     */
    @Override
    public void acceptIncomingCall(CallData callData) {
        TraceLog.entryLog();
        mCallStateManager.acceptIncomingCall(callData);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for reject incoming call.
     * @param callData : CallData instance of current call.
     */
    @Override
    public void rejectIncomingCall(CallData callData) {
        TraceLog.entryLog();
        mCallStateManager.rejectIncomingCall(callData);
        TraceLog.exitLog();
    }

    /**
     *  @brief To hold an active call.
     *  @param callData : object of CallData class for the call.
     */
    @Override
    public void holdCall(CallData callData) {
        TraceLog.entryLog();
        if (callData != null) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callData : " + callData);
            sLogerInstance.info(PhoneServiceLogIds.PSM_HOLD_CALL_IS_CARPLAY_DATA,
                    callData.getIsCarPlayCall());
            if (!callData.getIsCarPlayCall()) {
                mCallStateManager.holdCall(callData);
            } else {
                //Do nothing.
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PSM_HC_PHN_SRVC_MNGR_HOLDCALL_CALL_DATA_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, NULL_CALLDATA);
        }
        TraceLog.exitLog();
    }

    /**
     *  @brief To unhold an active call.
     *  @param callData : object of CallData class for the call.
     */
    @Override
    public void unHoldCall(CallData callData) {
        TraceLog.entryLog();
        if (callData != null) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callData : " + callData);
            sLogerInstance.info(PhoneServiceLogIds.PSM_UNHOLD_CALL_IS_CARPLAY_DATA,
                    callData.getIsCarPlayCall());
            if (!callData.getIsCarPlayCall()) {
                mCallStateManager.unHoldCall(callData);
            } else {
                //Do nothing.
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PSM_UHC_HOLDCALL_CALL_DATA_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, NULL_CALLDATA);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unhold carplay call.
     * @param callData : call details.
     * @param touchEvent : touch event.
     */
    @Override
    public void unHoldCarPlayCall(CallData callData, int touchEvent) throws RemoteException {
        TraceLog.entryLog();
        if (mDeviceMirroringServiceManager != null) {
            mDeviceMirroringServiceManager.setPhoneHoldStatus(PhoneServiceConstants.DmmCallHoldStatus.UNHOLD,
                    touchEvent);
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_UNHOLD_CP_CALL_DEVICE_MIRROR_SERVICE_MANAGER_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "DeviceMirroringServiceManager is null");
        }

        TraceLog.exitLog();

    }

    /**
     * @brief Method to hold carplay call.
     * @param callData : call details.
     * @param touchEvent : touch event.
     */
    @Override
    public void holdCarPlayCall(CallData callData, int touchEvent) throws RemoteException {
        TraceLog.entryLog();
        if (mDeviceMirroringServiceManager != null) {
            mDeviceMirroringServiceManager.setPhoneHoldStatus(PhoneServiceConstants.DmmCallHoldStatus.HOLD,
                    touchEvent);
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_HOLD_CP_CALL_DEVICE_MIRROR_SERVICE_MANAGER_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "DeviceMirroringServiceManager is null");
        }
        TraceLog.exitLog();

    }

    /**
     * @brief sets incoming call open status
     * @param isIncomingOpen : incoming call open status
     */
    @Override
    public void setIsIncomingCallOpen(boolean isIncomingOpen) throws RemoteException {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_SET_IS_INCOMING_CALL_OPEN_STATUS, isIncomingOpen);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Is incoming call status " + isIncomingOpen);
        mCallStateManager.setIsIncomingCallOpen(isIncomingOpen);
        TraceLog.exitLog();
    }

    /**
     *  @brief To get system settings status of a given type
     *  @param type : represents the kind of settings
     *  @return boolean : returns TRUE, if system settings is enabled.
     */
    @Override
    public boolean getSystemSettingsValue(int type) throws RemoteException {
        boolean systemSettingsValue = false;
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_GET_SYSTEM_SETTINGS_FOR_TYPE, type);
        if (mSystemSettingsInterfaceManager != null) {
            systemSettingsValue = mSystemSettingsInterfaceManager.getSystemStatus(type);
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_SYS_SETTING_VAL_DEVICE_MIRROR_SERVICE_MANAGER_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "SystemSettingsInterfaceManager is null");
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_GET_SYSTEM_SETTINGS_VALUE, systemSettingsValue);
        return systemSettingsValue;
    }

    /**
     * @brief Function used to check cached contact availability
     * @param deviceId : Device address
     * @return boolean : TRUE if contacts are available else FALSE
     */
    @Override
    public boolean getCacheContactsAvailability(String deviceId) {
        return mContactsManager.checkCachedContactAvailability(deviceId);
    }

    /*
     * @brief This method request to Ecall emergency and towing number.
     * @return List&lt;String&gt; Returns List of strings.[0] - Emergency number ; [1] Towing number
     */
    @Override
    public List<String> getECallNumber() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return ECallAssistant.getECallEmergencyNumbers(getCountryCode());
    }

    /**
     *  @brief To merge two calls to make a conference.
     *  @param parentCall : object of CallData class of the parent call.
     *  @param childCall : object of CallData class of the child call.
     */
    @Override
    public void makeConference(CallData parentCall, CallData childCall) {
        TraceLog.entryLog();
        mCallStateManager.makeConference(parentCall, childCall);
        TraceLog.exitLog();
    }

    /**
     *  @brief To get the current mute status.
     *  @return boolean: Status true or false.
     */
    @Override
    public boolean getMuteStatus() {
        boolean status;
        if (mCallStateManager.connectedDeviceListSize() > PhoneServiceConstants.COUNT_ZERO) {
            status = mCallStateManager.getMuteStatus();
        } else {
            status = mDeviceMirroringServiceManager.getMuteStatus();
        }

        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_STATUS, status);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "status " + status);
        return status;
    }

    /**
     * @brief To set the mic mute status.
     * @param status : Status true or false.
     */
    @Override
    public void setMuteStatus(boolean status) {
        TraceLog.entryLog();
        List<DeviceData> deviceList = getConnectedDeviceList(
                PhoneServiceConstants.ProfileType.KEY_HFP_PROFILE);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, DEVICELIST + deviceList);
        if (deviceList != null && !deviceList.isEmpty()) {
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_DIAL_CONNECTED_DEVICES_LIST_SIZE,
                    deviceList.size());
            mCallStateManager.setMuteStatus(status);
        } else {
            //Do nothing.
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to add favorite contact to the device.
     * @param favoriteContactData : Details of the contact.
     * @return boolean : TRUE if add favorite possible, FALSE if max count reached
     */
    @Override
    public boolean addFavoriteContact(FavoriteContactData favoriteContactData)
            throws RemoteException {
        TraceLog.entryLog();
        boolean addFavStatus = mFavoriteContactManager.addFavoriteContact(favoriteContactData);
        if (addFavStatus) {
            mContactsManager.updateFavouriteContactData(favoriteContactData);
        }
        TraceLog.exitLog();
        return addFavStatus;
    }


    /**
     * @brief Method used to sync profile shortcuts to local db.
     * @param  shortcutDatas : represents shortcut ids from db insertion
     */
    public void addShortcuts(List<FavoriteContactData> shortcutDatas)
            throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mFavoriteContactManager.addShortcuts(shortcutDatas);
    }

    /**
     * @brief Method to remove favorite contact of the device.
     * @param favoriteContactData : Details of the contact.
     */
    @Override
    public void removeFavoriteContact(FavoriteContactData favoriteContactData)
            throws RemoteException {
        TraceLog.entryLog();
        mFavoriteContactManager.removeFavoriteContact(favoriteContactData);
        mContactsManager.updateFavouriteContactData(favoriteContactData);
        TraceLog.exitLog();
    }

    /**
     * @breif Method used to update DB  when favorite list is changed.
     * @param newPosition : new position of favorite item.
     * @param favoriteContactData : FavoriteContactData of corresponding favorite list.
     */
    @Override
    public void changeFavoriteContactListPosition(int newPosition,
                                                  FavoriteContactData favoriteContactData) throws RemoteException {
        TraceLog.entryLog();
        mFavoriteContactManager.changeFavoriteContactListPosition(newPosition, favoriteContactData);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to fetch all favorite contacts saved for the given device.
     * @param deviceId : Device id of the connected phone.
     * @param profileId : User profile id on the connected phone.
     * @return List&lt;FavoriteContactData&gt; : List of Favorite Contacts.
     */
    @Override
    public List<FavoriteContactData> getFavoriteContacts(String deviceId, String profileId)
            throws RemoteException {
        TraceLog.entryLog();
        mPhoneServiceUtilities.enforcePersonalInfoPermission("PSM getFavoriteContacts");
        TraceLog.exitLog();
        return mFavoriteContactManager.getFavoriteContacts(deviceId, profileId);

    }

    /**
     * @brief Method to fetch all shortcut contacts saved for the given device.
     * @param deviceId : Device id of the connected phone.
     * @return List&lt;FavoriteContactData&gt; : List of shortcut Contacts.
     */
    @Override
    public List<FavoriteContactData> getShortcutContacts(String deviceId)
            throws RemoteException {
        TraceLog.entryLog();
        mPhoneServiceUtilities.enforcePersonalInfoPermission("PSM getShortcutContacts");
        TraceLog.exitLog();
        return mFavoriteContactManager.getShortCutContacts(deviceId);

    }

    /**
     * @brief Method to set current hmi screen for status display.
     * @param screenId : Current screen id.
     */
    @Override
    public void setCurrentHmiScreen(int screenId) {
        mCurrentHmiScreen = screenId;
    }

    /**
     * @brief Method to get current hmi screen for status display.
     * @return int : Current screen id.
     */
    @Override
    public int getCurrentHmiScreen() {
        return mCurrentHmiScreen;
    }

    /**
     * @brief Method used for searching the contacts from contacts list.
     * @param deviceId : Represents the device id.
     * @param searchText : Represents the search text.
     * @param searchType : Represents the search type.
     *                    1 for keypad search and 2 for keyboard search.
     */
    @Override
    public void requestSearch(String deviceId, String searchText, int searchType) {
        TraceLog.entryLog();
        HashMap<String, PhoneHandlerData> hashMap = new HashMap<>();
        PhoneHandlerData phoneHandlerData = new PhoneHandlerData();
        phoneHandlerData.setRequestSearchData(deviceId, searchText, searchType);
        hashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData.PHONE_SERVICE_REQUEST_SEARCH,
                phoneHandlerData);
        mPhoneServiceManagerEventHandler.sendMessage(mPhoneServiceManagerEventHandler
                .obtainMessage(PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_REQUEST_SEARCH,
                        hashMap));

        TraceLog.exitLog();
    }

    /**
     * @brief Method used for getting contact data using phone number
     * @param deviceId : Represents the device id.
     * @param number : Represents the phone number.
     * @return ContactEntry : Instance of ContactEntry.
     */
    @Override
    public ContactEntry getContactDataFromNumber(@Nullable String deviceId, @Nullable String number) {
        mPhoneServiceUtilities.enforcePersonalInfoPermission("PSM getContactDataFromNumber");
        return mContactsManager.getContactDataFromNumber(deviceId, number, false);
    }

    /**
     * @brief Method used for getting contact data using phone number to show make a call short cut edit
     * @param deviceId : Represents the device id.
     * @param number : Represents the phone number.
     * @return ContactEntry : Instance of ContactEntry.
     */
    @Override
    public ContactEntry getContactDataFromNumberForShortcut(@Nullable String deviceId, @Nullable String number) {
        mPhoneServiceUtilities.enforcePersonalInfoPermission("PSM getContactDataFromNumberForShortcut");
        return mContactsManager.getContactDataFromNumber(deviceId, number, true);
    }

    /**
     * @brief Method used for getting pbap connection status
     * @param deviceId : Represents the device id.
     * @return boolean: returns true if pbap connected otherwise false.
     */
    public boolean getPbapConnectionStatus(@Nullable String deviceId) {
        return mContactsManager.getPbapConnectionStatus(deviceId);
    }

    /**
     * @brief Method used for getting the search list based on search text.
     * @param deviceId : Represents the device id.
     * @param searchText : Represents the search text.
     * @param searchType : Represents the type of search.
     * @param startIndex : Represents the start index.
     * @param count : Represents the count.
     * @return List&lt;ContactEntry&gt;: List of ContactEntry.
     */
    @Override
    public List<ContactEntry> getSearchList(String deviceId, String searchText, int searchType, int startIndex,
                                            int count) {
        TraceLog.entryLog();
        mPhoneServiceUtilities.enforcePersonalInfoPermission("PSM getSearchList");
        List<ContactEntry> searchResultList = mContactsManager
                .getSearchResult(deviceId, searchText, searchType, startIndex, count);
        int marketArea = PhoneServiceUtilities.getMarketArea();
        int countryCode = PhoneServiceUtilities.getCountryCode();
        ContactsSortingManager contactsSortingManager = ContactsSortingManager.getInstance();
        contactsSortingManager.init(marketArea, countryCode);
        if (marketArea == MARKET_TYPE_APAC) {
            // To sort contacts according to different countries in APAC market.
            contactsSortingManager.sortContactList(searchResultList);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "searchResultList :" + searchResultList.size());
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_MANAGER_GET_SEARCH_LIST_SIZE,
                    searchResultList.size());
        }
        contactsSortingManager.sortContactNumbersByType(searchResultList);
        TraceLog.exitLog();
        return searchResultList;
    }

    /**
     *  @brief To get the recents list based on device id.
     *  @param deviceId : Represents the device id.
     *  @param startIndex : Represents the start index.
     *  @param count : Represents the count.
     *  @return List&lt;RecentData&gt;: List of RecentData
     */
    @Override
    public List<RecentData> getRecentsList(String deviceId, int startIndex, int count) {
        mPhoneServiceUtilities.enforcePersonalInfoPermission("PSM getRecentsList");
        return mRecentsManager.getRecentsList(deviceId, startIndex, count);
    }

    /**
     *  @brief To get the recent list based on device id and Call type.
     *  @param deviceId : Represents the device id.
     *  @param startIndex : Represents the start index.
     *  @param count : Represents the count.
     *  @param callType : Call type (Incoming, Outgoing or Missed.)
     *  @return  List&lt;RecentData&gt;: List of RecentData
     */
    @Override
    public List<RecentData> getRecentListByCallType(String deviceId, int startIndex, int count, int callType) {
        TraceLog.entryLog();
        mPhoneServiceUtilities.enforcePersonalInfoPermission("PSM getRecentListByCallType");
        TraceLog.exitLog();
        return mRecentsManager.getRecentListByType(deviceId, startIndex, count, callType);
    }

    /**
     *  @brief To get the contacts list based on device id.
     *  @param deviceId : Represents the device id.
     *  @param startIndex : Represents the start index.
     *  @param count : Represents the count.
     *  @return List&lt;ContactEntry&gt; : List of ContactEntry.
     */
    @Override
    public List<ContactEntry> getContactsList(String deviceId, int startIndex, int count) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mContactsManager.getContactsList(deviceId, startIndex, count);
    }

    /**
     * @brief Method used for getting contact list count.
     * @param deviceId : Represents the device id.
     * @return int: Returns the contact list count.
     */
    @Override
    public int getContactsListCount(String deviceId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mContactsManager.getContactsListCount(deviceId);
    }

    /**
     * @brief Method used for getting recents list count.
     * @param deviceId : Represents the device id.
     * @return int: Returns the recents list count.
     */
    @Override
    public int getRecentsListCount(String deviceId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRecentsManager.getRecentsListCount(deviceId);
    }

    /**
     * @brief Method used for getting recents list count.
     * @param deviceId : Represents the device id.
     * @param callType : Represents the callType.
     * @return int: Returns the recents list count.
     */
    @Override
    public int getRecentsListCountByType(String deviceId, int callType) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRecentsManager.getRecentTypeListCount(deviceId, callType);
    }

    /**
     * @brief Method used for deleting the contact data.
     * @param deviceId : Represents deviceid.
     */
    @Override
    public void deleteContactsData(String deviceId) {
        TraceLog.entryLog();
        HashMap<String, String> hashMap = new HashMap<>();
        hashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData.PHONE_SERVICE_DELETE_CONTACT_DATA,
                deviceId);
        mPhoneServiceManagerEventHandler.sendMessage(mPhoneServiceManagerEventHandler
                .obtainMessage(PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_DELETE_CONTACT_DATA,
                        hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for deleting the recent data.
     * @param deviceId : Represents deviceId.
     */
    @Override
    public void deleteRecentsData(String deviceId) {
        TraceLog.entryLog();

        HashMap<String, String> hashMap = new HashMap<>();
        hashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData.PHONE_SERVICE_DELETE_RECENT_DATA,
                deviceId);
        mPhoneServiceManagerEventHandler.sendMessage(mPhoneServiceManagerEventHandler
                .obtainMessage(PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_DELETE_RECENT_DATA,
                        hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for fetching the contact name from number.
     * @param deviceId : Represents the Id of device
     * @param  number : Represents the recent call number.
     * @return RecentData: Returns the RecentData.
     */
    @Override
    public RecentData getContactDetailsFromNumber(String deviceId, String number) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRecentsManager.getContactDetailsFromNumber(deviceId, number);
    }

    /**
     * @brief Method used for getting the market Type.
     * @return int: Returns the type of market.
     */
    @Override
    public int getMarketArea() {
        TraceLog.entryLog();
        int marketType = PhoneServiceConstants.DEFAULT_MARKET_TYPE;
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_GET_MARKET_AREA_FSS_BOND_STATUS,
                mIsFeatureSetServiceBonded);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "feature set service bond status:"
                + mIsFeatureSetServiceBonded);
        if (mPhoneFeatureSetServiceManager != null && mIsFeatureSetServiceBonded) {
            if (mMarketType == null) {
                marketType = mPhoneFeatureSetServiceManager.getMarketArea();
                if (marketType != PhoneServiceConstants.INVALID_VALUE) {
                    mMarketType = marketType;
                    onMarketTypeChanged(marketType);
                }
            } else {
                marketType = mMarketType;
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_FSS_MANAGER_IS_NULL);
        }
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_PROXY_MARKET_AREA, marketType);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Proxi market area:"
                + marketType);
        PhoneServiceUtilities.setMarketArea(marketType);
        TraceLog.exitLog();
        return marketType;
    }

    /**
     * @brief Method used to notify market type changed to HMI.
     * @param marketType : Represents the market type.
     */
    public void onMarketTypeChanged(int marketType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "onMarketTypeChanged :" + marketType);
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_ON_MARKET_TYPE_CHANGE_TYPE,
                marketType);
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneServiceConstants.MarketType.KEY_MARKET_TYPE, marketType);
        broadCastCallbacks(PhoneServiceConstants.NotificationType.NOTIFY_MARKET_TYPE_CHANGE, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief This method returns the total number of calls
     * @return int: Returns the total number of calls.
     */
    @Override
    public int getTotalNumberOfCalls() throws RemoteException {
        TraceLog.entryLog();
        int totalNumberOfCalls = mCallDbHandler.getCallCount();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "totalNumberOfCalls : "
                + totalNumberOfCalls);
        sLogerInstance.info(PhoneServiceLogIds.PSM_GET_TOTAL_CALL_COUNT,
                totalNumberOfCalls, "totalNumberOfCalls" + totalNumberOfCalls);
        TraceLog.exitLog();
        return totalNumberOfCalls;
    }

    /**
     * @brief This method returns the total number of contacts downloaded.
     * @return int: Returns the total number of contacts downloaded.
     */
    @Override
    public int getTotalNumberOfContactsDownloaded() throws RemoteException {
        return mContactsManager.getTotalDownloadedContacts();
    }

    /**
     * @brief This method returns the historic data of downloaded contacts size.
     * @return int[]: Index 0 - Total contacts downloaded for the last connected phone
     *                  Index 1 -  Total contacts downloaded for the  second last connected phone
     *                  Index 2 -  Total contacts downloaded for the  third last connected phone
     *                  Index 3 - Total contacts downloaded for the  fourth last connected phone
     */
    @Override
    public int[] getDownloadedPhoneBooksSize() throws RemoteException {
        //CACDF-2140- delete phoneBook data from the DB
        int[] downLoadedPhoneBookSize = mPhoneDbHandler.getPhoneBookCountFromDb();
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_GET_DOWNLOADED_BOOKS_SIZE,
                Arrays.toString(downLoadedPhoneBookSize), "PhoneBookCount" + downLoadedPhoneBookSize);
        return downLoadedPhoneBookSize;
    }

    /**
     * @brief This method returns the current state of Driver Distraction.
     */
    @Override
    public int getJudgementState() throws RemoteException {
        int state = PhoneConstants.JudgmentState.NOT_RESTRICTED;
        ERestrictionState restrictionState;
        if (mDriverDistractionManager != null) {
            restrictionState = mDriverDistractionManager.getJudgementState(getJudgementType());
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_RESTRICTION_STATE, restrictionState.toString());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "  " + restrictionState);
            if (ERestrictionState.RESTRICTED.equals(restrictionState)) {
                state = PhoneConstants.JudgmentState.RESTRICTED;
            } else if (ERestrictionState.NOT_RESTRICTED.equals(restrictionState)) {
                state = PhoneConstants.JudgmentState.NOT_RESTRICTED;
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_GET_JUDGEMENT_STATE_IS_INVALID);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "getJudgementState is invalid");
            }
        }
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_RESTRICTION_STATE_VALUE, state);
        return state;
    }

    /**
     * @brief This method returns the call is active or not.
     * @return boolean : call active or not (True/ false).
     */
    @Override
    public boolean isActiveCallAvailable() {
        TraceLog.entryLog();
        boolean isActive = PhoneConstants.FALSE;
        try {
            List<CallData> callList = mCallStateManager.getNotifiedCallList();
            if (callList != null && callList.size() > PhoneServiceConstants.COUNT_ZERO) {
                sLogerInstance.info(PhoneServiceLogIds.PS_PSM_IS_ACTIVE_CALL_AVAILABLE_CALL_LIST_SIZE,
                        callList.size());
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callList.size() " + callList.size());
                for (CallData callData : callList) {
                    if (callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                            || callData.getCallStatus() == CallData.CALL_STATE_DIALING
                            || callData.getCallStatus() == CallData.CALL_STATE_HOLD
                            || callData.getCallStatus() == CallData.CALL_STATE_TERMINATED) {
                        isActive = PhoneConstants.TRUE;
                        break;
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "callList.size() " + callList.size());
                    }
                }
            } else {
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CALL_LIST_NULL,
                        "PhoneServiceManager holdActiveCallIfAvailable callList is null ");
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "PhoneServiceManager holdActiveCallIfAvailable callList is null ");
            }
        } catch (IllegalArgumentException exception) {

            TraceLog.exceptionLog(PhoneServiceConstants.TAG, exception);
            sLogerInstance.error(PhoneServiceLogIds.PS_PSM_IS_ACTIVE_CALL_AVAILABLE_ILLEGAL_ARGU_EXCEPTION,
                    exception.getMessage(), ILLEGAL_ARGUMENT_EXCEPTION + exception);
        }
        TraceLog.exitLog();

        return isActive;
    }

    /**
     * @brief Method to get call list without terminated call.
     * @return List&lt;CallData&gt; : callData list
     */
    public List<CallData> getActiveCallListWithoutTerminatedCall() {
        TraceLog.entryLog();
        List<CallData> callList = mCallStateManager.getNotifiedCallList();
        List<CallData> activeCallList = new ArrayList<>();
        for (CallData callData : callList) {
            if (callData.getCallStatus() != CallData.CALL_STATE_TERMINATED) {
                activeCallList.add(callData);
            }
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callList size:"
                + callList.size());
        TraceLog.exitLog();
        return activeCallList;
    }

    /**
     * @brief This method returns the three way call is active or not.
     * @return boolean : three way call active or not (True/ false).
     */
    @Override
    public boolean isthreeWayCallAvailable() {
        TraceLog.entryLog();
        boolean isActive = PhoneConstants.FALSE;
        try {
            isActive = mCallStateManager.threeWayCallAvailability();
        } catch (IllegalArgumentException exception) {
            TraceLog.exceptionLog(PhoneServiceConstants.TAG, exception);
            sLogerInstance.error(PhoneServiceLogIds.PS_PSM_IS_ACTIVE_CALL_AVAILABLE_ILLEGAL_ARGU_EXCEPTION,
                    exception.getMessage(), ILLEGAL_ARGUMENT_EXCEPTION + exception);
        }
        TraceLog.exitLog();

        return isActive;
    }

    /**
     * @brief Method for register the external input keys.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void registerTuneKnobScrollKey() throws RemoteException {
        TraceLog.entryLog();
        if (mPhoneExternalInputKeyManager != null) {
            mPhoneExternalInputKeyManager.registerTuneKnobScroll(PhoneServiceConstants.TUNE_KNOB_PHONE_PRIORITY);
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_REGISTERING_EXTERNAL_INPUT_KEY);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "Registering externalInputKey");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for unregister the external input keys.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void unregisterTuneKnobScrollKey() throws RemoteException {
        TraceLog.entryLog();
        if (mPhoneExternalInputKeyManager != null) {
            mPhoneExternalInputKeyManager.unregisterTuneKnobScroll(PhoneServiceConstants.TUNE_KNOB_PHONE_PRIORITY);
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_UNREGISTERING_EXTERNAL_INPUT_KEY);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "unregistering externalInputKey");
        }
    }

    /**
     * @brief This method is used to subscribe back button
     */
    @Override
    public void subscribeBackButton() throws RemoteException {
        TraceLog.entryLog();
        if (mPhoneExternalInputKeyManager != null
                && notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DS)) {
            mPhoneExternalInputKeyManager.subscribeBackButtonHk();
            mIsBackButtonSubscribe = true;
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_SUBSCRIBE_BACK_BUTTON,
                    "PhoneServiceManager Subscribe back button hard Key");
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "PhoneServiceManager subscribeBackButton");
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "vehicle model not DS");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to Un subscribe back button
     */
    @Override
    public void unSubscribeBackButton() throws RemoteException {
        TraceLog.entryLog();
        if (mPhoneExternalInputKeyManager != null
                && notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DS)) {
            mPhoneExternalInputKeyManager.unSubscribeButtonHk();
            mIsBackButtonSubscribe = false;
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_UNSUBSCRIBE_BACK_BUTTON,
                    "PhoneServiceManager Unsubscribe back button hard Key");
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "PhoneServiceManager unSubscribeBackButton");
        }
        TraceLog.exitLog();

    }

    /**
     * @brief This method is used to stop voice recognition
     */
    @Override
    public void cancelVoiceRecognition() {
        TraceLog.entryLog();
        try {
            stopVoiceRecognition();
        } catch (RemoteException exception) {
            TraceLog.exceptionLog(EXCEPTION_OCCURED, exception);
            sLogerInstance.warn(PhoneServiceLogIds
                            .PS_PSM_ON_VOICE_RECOGNITION_STATUS_CHANGED_ACTION_REMOTE_EXCEPTION,
                    exception.getMessage(), EXCEPTION_OCCURED + exception);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for getting search result count.
     * @param searchText : Represents the search text.
     * @return int : Returns the search result count.
     */
    @Override
    public int getSearchResultCount(String searchText) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mContactsManager.getSearchResultCount(searchText);
    }

    /**
     * @brief This method request to play bonk tone.
     */
    @Override
    public void playBonkTone() {
        TraceLog.entryLog();
        mContactsManager.playBonkTone();
        TraceLog.exitLog();

    }

    /**
     * @brief Method used for fetching contacts count from provider.
     * @param deviceId : Represents the device id.
     * @return int : Returns the contacts count from provider.
     */
    @Override
    public int getContactsCountFromProvider(String deviceId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mContactsManager.getContactsCountFromProvider(deviceId);
    }

    /**
     * @brief Method used for get ringtone mute status.
     * @return boolean : Returns STATUS mute or un mute.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public boolean getRingtoneMuteStatus() throws RemoteException {
        TraceLog.entryLog();
        boolean muteStatus = false;
        PhoneAudioManager phoneAudioManager = PhoneAudioManager.getInstance();
        if (phoneAudioManager != null) {
            muteStatus = phoneAudioManager.getMuteStatus();
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_AUDIO_MANAGER_INSTANCE_IS_NULL,
                    "PhoneServiceManager getRingtoneMuteStatus phoneAudioManager instance is null",
                    "PhoneServiceManager getRingtoneMuteStatus phoneAudioManager instance is null");
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "phoneAudioManager instance is null");
        }
        TraceLog.exitLog();
        return muteStatus;
    }

    /**
     * @brief Method used for set ringtone mute status.
     * @param muteStatus : Status true or false
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void setRingtoneMuteStatus(boolean muteStatus) throws RemoteException {
        TraceLog.entryLog();
        PhoneAudioManager phoneAudioManager = PhoneAudioManager.getInstance();
        if (phoneAudioManager != null) {
            phoneAudioManager.setMuteStatus(muteStatus);
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_SET_RINGTONE_MUTE_STATUS_AUDIO_MANAGER_INSTANCE_IS_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, PHONESERVICE_MANAGER_RINGTONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get shortcut contact.
     * @param hashCode : HashCode of object.
     * @return FavoriteContactData : Shortcut data.
     */
    @Override
    public FavoriteContactData getShortcut(String hashCode) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mFavoriteContactManager.getShortcut(hashCode);
    }


    /**
     * @brief This method used to set user connected devices
     * @param deviceId : Represents the device id.
     * @param status : Represents the status.
     */
    @Override
    public void userConnectedDevices(String deviceId, boolean status) {
        TraceLog.entryLog();
        String logParam = PhoneServiceConstants.USER_DEVICE_ID + deviceId
                + PhoneServiceConstants.USER_DEVICE_STATUS + status;
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "PSM userConnectedDevices " + logParam);
        sLogerInstance.info(PhoneServiceLogIds.PSM_USER_CONNECTED_DEVICES_PARAM, logParam);
        HashMap<String, PhoneHandlerData> hashMap = new HashMap<>();
        PhoneHandlerData phoneHandlerData = new PhoneHandlerData();
        phoneHandlerData.setUserConnectedDevicesData(deviceId, status);
        hashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData.PHONE_SERVICE_PERFORM_USER_CONNECTION,
                phoneHandlerData);
        mPhoneServiceManagerEventHandler.sendMessage(mPhoneServiceManagerEventHandler
                .obtainMessage(PhoneServiceConstants
                                .PhoneServiceManagerHandlerCallback.BROADCAST_PERFORM_USER_CONNECTION,
                        hashMap));

        TraceLog.exitLog();
    }

    /**
     * @brief Method to get next available characters of contact names based on the search text
     * @param deviceId : Device address of connected device
     * @param searchText : The search text
     * @return char[] : an array of characters
     */
    @Override
    public char[] getNextAvailableKeys(String deviceId, String searchText) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mPhoneServiceUtilities.enforcePersonalInfoPermission("PSM getNextAvailableKeys");
        return mContactsManager.getNextAvailableKeysOfContactNames(deviceId, searchText, getMarketArea());
    }

    /**
     * @brief Method to set power off state to ISM
     * @param powerOffState : Power off state
     * @throws RemoteException Exception thrown
     */
    @Override
    public void setPowerOffStateToIsm(int powerOffState) throws RemoteException {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds
                .PS_PSMNGR_NOTIFY_PWR_OFF_STATE, powerOffState);
        EPowerOffState state = EPowerOffState.UNKNOWN;
        if (mInfotainmentStateManager != null) {
            if (powerOffState == PhoneConstants.PowerOffState.POWER_OFF) {
                state = EPowerOffState.POWEROFF;
            } else if (powerOffState == PhoneConstants.PowerOffState.NOT_POWER_OFF) {
                state = EPowerOffState.NOT_POWER_OFF;
            } else {
                //Do nothing.
            }
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "setPowerOffStateToIsm - "
                    + state.toString());
            mInfotainmentStateManager.setSystemPowerOffStateChange(state);
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PhoneServiceManager setPowerOffStateToIsm "
                    + "mInfotainmentStateManager == null");
            sLogerInstance.warn(PhoneServiceLogIds.PSM_SPOSTI_MINFTMNT_STATE_MNGR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set display state of phone screen to ISM
     * @param displayState : display state of phone screen
     * @throws RemoteException Exception thrown
     */
    @Override
    public void setPhoneDisplayStateToIsm(int displayState) throws RemoteException {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds
                .PS_PSMNGR_NOTIFY_PHONE_DISPLAY_STATE, displayState);
        EPhoneDisplayState state = EPhoneDisplayState.UNKNOWN;
        if (mInfotainmentStateManager != null) {
            if (displayState == PhoneConstants.PhoneDisplayState.SHOW) {
                state = EPhoneDisplayState.SHOW;
            } else if (displayState == PhoneConstants.PhoneDisplayState.HIDE) {
                state = EPhoneDisplayState.HIDE;
            } else {
                //Do nothing.
            }
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "setPhoneDisplayStateToIsm - "
                    + state.toString());
            mInfotainmentStateManager.setPhoneDisplayStateToIsm(state);
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PhoneServiceManager setPhoneDisplayStateToIsm"
                    + " mInfotainmentStateManager == null");
            sLogerInstance.warn(PhoneServiceLogIds.PSM_SPDSTI_MINFTMNT_STATE_MNGR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To get the list position for contact id.
     * @return int  : contact position in list.
     */
    @Override
    public int getContactListPosition(int contactId) {
        return mContactsManager.getContactListPosition(contactId);
    }

    /**
     * @brief To get the  position list for contact id.
     * @return int []  : array of contact positions.
     */
    @Override
    public int[] getRecentPositionList(int contactId) {
        return mRecentsManager.getRecentPositionList(contactId);
    }

    /**
     * @brief Method to get the characters which can be applied for abc jump
     * @param  deviceId : represents the device Id.
     * @return {@List 0f SectionIndex}: List of SectionIndex
     */
    @Override
    public List<AbcSectionIndex> getAvailableCharacters(String deviceId) throws RemoteException {
        List<AbcSectionIndex> indexList = new ArrayList<>();
        if (deviceId != null && mContactsManager != null) {
            indexList = mContactsManager.getAvailableCharacters(deviceId);
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PSM_GAC_DEVICE_ID_NULL);
        }
        return indexList;
    }


    /**
     * @brief Method to add or remove user connected devices ids
     * @param deviceId : Represents the device id.
     * @param status : Represents the status.
     */
    private void notifyOnUserConnectAction(String deviceId, boolean status) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_PERFORM_ON_USER_CONNECT_ACTION_DEVICE_ID, deviceId,
                DEVICE_ID + deviceId);
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_PERFORM_ON_USER_CONNECT_ACTION_STATUS,
                status, "status :" + status);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, DEVICE_ID + deviceId
                + "status :" + status);
        if (status) {
            boolean isCheckDeviceId = false;
            for (String deviceIdValue : mUserSelectedDevices) {
                if (deviceIdValue != null && deviceIdValue.equals(deviceId)) {
                    isCheckDeviceId = true;
                    break;
                } else {
                    sLogerInstance.info(PhoneServiceLogIds.PS_PSM_PERFORM_ON_USER_CONNECT_ACTION_INVALID_DEVICE_ID,
                            " deviceIdValue = null or deviceIdValue != deviceId");
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deviceIdValue = null or "
                            + "deviceIdValue != deviceId");
                }
            }
            if (!isCheckDeviceId) {
                if (deviceId != null) {
                    mUserSelectedDevices.add(deviceId);
                } else {
                    sLogerInstance.info(PhoneServiceLogIds.PS_PSM_PERFORM_ON_USER_CONNECT_ACTION_DEVICE_ID_NULL,
                            "deviceId = null");
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deviceId = null");
                }
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_PERFORM_ON_USER_CONNECT_ACTION_DEVICE_ID,
                        mUserSelectedDevices.toString(),
                        "notifyOnUserConnectAction deviceId : "
                                + mUserSelectedDevices.toString());
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "notifyOnUserConnectAction deviceId : "
                        + mUserSelectedDevices.toString());
            } else {
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IS_CHECK_DEVICE_ID_FALSE,
                        "PhoneServiceManager notifyOnUserConnectAction isCheckDeviceId false :",
                        "PhoneServiceManager notifyOnUserConnectAction isCheckDeviceId false :");
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "isCheckDeviceId false :");
            }
        } else {
            mUserSelectedDevices.remove(deviceId);
        }
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_M_USER_SELECTED_DEVICES,
                mUserSelectedDevices.toString(),
                "mUserSelectedDevices :" + mUserSelectedDevices.toString());
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mUserSelectedDevices :" + mUserSelectedDevices.toString());
        TraceLog.exitLog();
    }


    /**
     * @brief Registers callbacks from HMI.
     *        Using this object, the service can send notifications to HMI.
     */
    @Override
    public CopyOnWriteArrayList<String> getUserConnectedDevices() {
        TraceLog.entryLog();
        if (mUserSelectedDevices != null) {
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_GET_USER_CONNECTED_DEVICE_M_USER_SELECTED_DEVICES,
                    mUserSelectedDevices.toString());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mUserSelectedDevices : "
                    + mUserSelectedDevices.toString());
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PSM_USERCONNECTED_DEVICE_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "mUserSelectedDevices is null");
        }
        TraceLog.exitLog();
        return new CopyOnWriteArrayList<>(mUserSelectedDevices);
    }

    /**
     * @brief Registers callbacks from HMI.
     *        Using this object, the service can send notifications to HMI.
     */
    @Override
    public void setUserConnectedDevices(String deviceId, boolean status) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_SET_USER_CONNECTED_DEVICE_ID,  deviceId);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "setUserConnectedDevices device id : "
                + deviceId + "Status : " + status);
        HashMap<String, PhoneHandlerData> hashMap = new HashMap<>();
        PhoneHandlerData phoneHandlerData = new PhoneHandlerData();
        phoneHandlerData.setUserConnectedDevicesData(deviceId, status);
        hashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData.PHONE_SERVICE_SET_USER_CONNECTED_DEVICES,
                phoneHandlerData);
        mPhoneServiceManagerEventHandler.sendMessage(mPhoneServiceManagerEventHandler
                .obtainMessage(PhoneServiceConstants
                                .PhoneServiceManagerHandlerCallback.BROADCAST_SET_USER_CONNECTED_DEVICES,
                        hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set paired device id
     * @param deviceId : Represents the device id.
     */
    @Override
    public void setPairedDeviceId(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "setPairedDeviceId" + deviceId);
        sLogerInstance.info(PhoneServiceLogIds.PSM_SET_PAIRED_DEVICEID, deviceId);
        notifyOnUserConnectAction(deviceId, true);
        TraceLog.exitLog();
    }

    /**
     * @breif Method to play rejection sound for driver distraction.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void playRejectionTone() throws RemoteException {
        TraceLog.entryLog();
        AudioManager audioManager = mContext.getSystemService(AudioManager.class);
        if (audioManager != null) {
            audioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "audioManager is null");
            sLogerInstance.warn(PhoneServiceLogIds.PSM_PRT_AUDIO_MANAGER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the DB decryption completetion status
     * @return boolean : return true if DB decryption completed
     */
    @Override
    public boolean getDbDecryptionStatus() {
        TraceLog.entryLog();
        boolean isDecryptionCompleted = false;
        if (mContactsManager != null) {
            isDecryptionCompleted = mContactsManager.getDbDecryptionStatus();
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.DB_DECRYPTION_CONTACTS_MANAGER_NULL);
        }
        TraceLog.exitLog();
        return isDecryptionCompleted;
    }

    /**
     * @brief Registers callbacks from HMI.
     *        Using this object, the service can send notifications to HMI.
     * @param callback : callback object to send notification to HMI.
     */
    @Override
    public void registerCallbacks(INotifyHMI callback) throws RemoteException {
        TraceLog.entryLog();
        mPhoneServiceUtilities.enforcePersonalInfoPermission("PSM registerCallbacks");
        mCallbacks.register(callback);
        TraceLog.exitLog();
    }

    /**
     * @brief unregisters callbacks.
     * @param callback : callback object to send notification to HMI.
     */
    @Override
    public void unregisterCallbacks(INotifyHMI callback) {
        mCallbacks.unregister(callback);
    }

    /**
     * @brief Registers callbacks from Vehicle.
     *        Using this object, the service can send notifications to Vehicle.
     * @param callback : callback object to send notification to Vehicle.
     */
    @Override
    public void registerVehicleCallbacks(INotifyVehicle callback) throws RemoteException {
        TraceLog.entryLog();
        mVehicleCallbacks.register(callback);
        TraceLog.exitLog();
    }

    /**
     * @brief unregisters callbacks.
     * @param callback : callback object to send notification to Vehicle.
     */
    @Override
    public void unregisterVehicleCallbacks(INotifyVehicle callback) throws RemoteException {
        TraceLog.entryLog();
        mVehicleCallbacks.unregister(callback);
        TraceLog.exitLog();
    }

    /**
     * @brief Registers callbacks from IUserDataManager.
     *        Using this object, the service can send notifications to IUserDataManager.
     * @param callback : callback object to send notification to IUserDataManager.
     */
    @Override
    public void registerCallStatusCallbacks(INotifyCallStatus callback) throws RemoteException {
        TraceLog.entryLog();
        if (callback != null) {
            mSecondPartyAdapterCallbacks.register(callback);
        } else {
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_REGISTER_ADAPTER_CALL_BACK_NULL);
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "registerCallStatusCallbacks");
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_REGISTER_CALL_STATUS_CALL_BACK);
        TraceLog.exitLog();
    }

    /**
     * @brief unregisters callbacks from IUserDataManager.
     * @param callback : callback object to send notification to IUserDataManager.
     */
    @Override
    public void unregisterCallStatusCallbacks(INotifyCallStatus callback) throws RemoteException {
        TraceLog.entryLog();
        if (callback != null) {
            mSecondPartyAdapterCallbacks.unregister(callback);
        } else {
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_UNREGISTER_ADAPTER_CALL_BACK_NULL);
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "unregisterCallStatusCallbacks");
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_UNREGISTER_CALL_STATUS_CALL_BACK);
        TraceLog.exitLog();
    }

    /**
     * @brief Changes the phone number as favourite/not favourite.
     * @param number : phone number to be added as favourite.
     * @param value : true : favourite.
     *              false : not favourite.
     */
    @Override
    public void setFavourite(int number, boolean value) {
        //Do nothing
    }

    /**
     * @brief Perform call related specific action(Call/hold/mute etc) on the specified number.
     * @param number : The phone number on which the action has to be performed.
     * @param action : The action to be performed.
     */
    @Override
    public void callRequest(int number, int action) {
        //Do nothing
    }

    /**
     * @brief Perform message related specific action(message/reply etc) on the specified number.
     * @param number : The phone number on which the action has to be performed.
     * @param action : The action to be performed.
     */
    @Override
    public void messageRequest(int number, int action) {
        //Do nothing
    }

    /**
     * @brief Overridden method to getDeviceData from service.
     * @param deviceId : String - The device Id of the connected device.
     * @return DeviceData: The deviceData object instance.
     * @exception RemoteException : to catch remote exception.
     */
    @Override
    public DeviceData getDeviceData(String deviceId) throws RemoteException {
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_GET_DEVICE_DATA_DEVICE_ID, deviceId,
                DEVICEID + deviceId);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, DEVICEID + deviceId);
        DeviceData deviceData = null;
        if (mDeviceService != null) {
            deviceData = mDeviceService.getDeviceData(deviceId);
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, DEVICESERVICE_NULL);
        }
        return deviceData;
    }

    /**
     * @brief Overridden method to getHfpConnectionStatus from service.
     * @param deviceId : String - The device Id of the connected device.
     * @return int : HFP Connection status.
     * @exception RemoteException : to catch remote exception.
     */
    @Override
    public int getHfpConnectionStatus(String deviceId) throws RemoteException {
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_GET_HFP_CONN_STATUS_DEVICE_ID, deviceId,
                DEVICEID + deviceId);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, DEVICEID + deviceId);
        int hfpConnectionStatus = -1;
        if (mDeviceService != null) {
            hfpConnectionStatus = mDeviceService.getHfpConnectionStatus(deviceId);
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, DEVICESERVICE_NULL);
        }
        return hfpConnectionStatus;
    }

    /**
     * @brief  Method To get audio status.
     * @param deviceId Device address of selected device
     * @return int : returns audio connected state.
     */
    @Override
    public int getAudioStateOfPhone(String deviceId) {
        return getAudioState(deviceId);
    }

    /**
     * @brief  Method To get active phone id.
     * @return String : return active phone id.
     */
    @Override
    public String getActivePhoneId() {
        TraceLog.entryLog();
        if (mActivePhone == null || mActivePhone.isEmpty()) {
            getActivePhone();
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "mActivePhone : " + mActivePhone);
        sLogerInstance.info(PhoneServiceLogIds
                .PS_GET_ACTIVE_PHONE_ID, "mActivePhone : " + mActivePhone);
        TraceLog.exitLog();
        return mActivePhone;
    }

    /**
     * @brief  Method To clear active phone id.
     */
    @Override
    public void clearActivePhoneId() {
        TraceLog.entryLog();
        mActivePhone = null;
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "mActivePhone cleared ");
        TraceLog.exitLog();
    }

    /**
     * @brief Function to check whether multi phone support enabled
     * @return boolean : Status of whether multi phone support enabled
     */
    @Override
    public boolean getMultiPhoneSupport() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "getMultiPhoneSupport mIsMultiPhoneSupportEnabled : " + mIsMultiPhoneSupportEnabled);
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_MULTI_PHONE_SUPPORT_STATUS, mIsMultiPhoneSupportEnabled);
        TraceLog.exitLog();
        return mIsMultiPhoneSupportEnabled;
    }

    /**
     * @brief Method get device id of HFP Connected device
     * @return String : Returns device id of HFP connected device
     */
    @Nullable
    @Override
    public String getConnectedDeviceId() {
        TraceLog.entryLog();
        String connectedDeviceId = null;
        if (mCallStateManager != null) {
            connectedDeviceId = mCallStateManager.getConnectedDeviceId();
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_CONNECTED_DEVICE_ID, connectedDeviceId);
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "getConnectedDeviceId connectedDeviceId: " + connectedDeviceId);
        TraceLog.exitLog();
        return connectedDeviceId;
    }

    /**
     * @brief Overridden function used to get the audio state
     * @param deviceId : Contains the bluetooth device address
     * @return int : Status TRANSFER_SPEAKER or TRANSFER_PHONE
     */
    public int getAudioState(String deviceId) {
        int audioStatus = PhoneServiceConstants.DEFAULT_AUDIO_STATE;
        TraceLog.entryLog();
        if (mDeviceService != null) {
            try {
                sLogerInstance.info(PhoneServiceLogIds.PS_PSM_GET_AUDIO_STATE_PARAMS, "deviceId = " + deviceId
                        + ", mAudioState = " + mAudioState);
                if (mAudioState == PhoneServiceConstants.DEFAULT_AUDIO_STATE) {
                    mAudioState = mDeviceService.getAudioState(deviceId);
                }
                audioStatus = mAudioState;
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Audio state : " + audioStatus);
                sLogerInstance.info(PhoneServiceLogIds.PS_PSM_GET_AUDIO_STATE, audioStatus);

            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                sLogerInstance.warn(PhoneServiceLogIds
                        .PS_PSM_GET_AUDIO_STATE_REMOTE_EXCEPTION, exception.getMessage());
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, DEVICESERVICE_NULL);
            sLogerInstance.warn(PhoneServiceLogIds.PSM_GAS_MDVC_SRVC_NULL);
        }
        TraceLog.exitLog();
        return audioStatus;
    }

    /**
     * @brief Method for notifying contacts save completed to db.
     * @param deviceId : Represents the device id.
     */
    @Override
    public void notifyContactsSavedToDb(String deviceId) {
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_NOTIFY_CONTACTS_SAVED_TO_DB_DEVICE_ID, deviceId);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "notifyContactsSavedToDb deviceId" + deviceId);
        mRecentsManager.setContactCompletionStatus(deviceId, true);
        mRecentsManager.updateRecentsList();
    }

    /**
     * @brief Returns the list of paired device list.
     * @return Map&lt;String, DeviceData&gt; : List of paired device
     */
    @Override
    public Map<String, DeviceData> getPairedDeviceList() {
        TraceLog.entryLog();
        if (mPairedDeviceListMap != null) {
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_GET_PAIRED_DEVICE_LIST_DEVICE_MAP,
                    mPairedDeviceListMap.toString());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    PAIRED_DEVICE_LISTMAP + mPairedDeviceListMap);
        } else {
            sLogerInstance.warn(
                    PhoneServiceLogIds.PS_PSM_GET_PAIRED_DEVICE_LIST_DEVICE_MAP_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    NULL_PAIREDDEVICE_LISTMAP);
        }
        TraceLog.exitLog();
        return mPairedDeviceListMap;
    }

    /**
     * @brief Overridden function used to disconnect audio
     * @param deviceId : Contains the bluetooth device address
     */
    @Override
    public void disconnectAudio(String deviceId) {
        TraceLog.entryLog();
        HashMap<String, String> hashMap = new HashMap<>();
        hashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData.PHONE_SERVICE_DISCONNECT_AUDIO,
                deviceId);
        mPhoneServiceManagerEventHandler.sendMessage(mPhoneServiceManagerEventHandler
                .obtainMessage(PhoneServiceConstants
                                .PhoneServiceManagerHandlerCallback.BROADCAST_DISCONNECT_AUDIO,
                        hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to connect audio
     * @param deviceId : Contains the bluetooth device address
     */
    @Override
    public void connectAudio(String deviceId) {
        TraceLog.entryLog();
        HashMap<String, String> hashMap = new HashMap<>();
        hashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData.PHONE_SERVICE_CONNECT_AUDIO,
                deviceId);
        mPhoneServiceManagerEventHandler.sendMessage(mPhoneServiceManagerEventHandler
                .obtainMessage(PhoneServiceConstants
                                .PhoneServiceManagerHandlerCallback.BROADCAST_CONNECT_AUDIO,
                        hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to broadCastCallback.
     * @param notificationType : int - Notification as integer.
     * @param bundle : Instance of Bundle.
     */
    @Override
    public synchronized void broadCastCallbacks(int notificationType, Bundle bundle) {
        TraceLog.entryLog();
        HashMap<String, PhoneHandlerData> hashMap = new HashMap<>();
        PhoneHandlerData phoneHandlerData = new PhoneHandlerData();
        phoneHandlerData.setCallbackDatas(notificationType, bundle);
        hashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData.PHONE_SERVICE_BROADCAST_CALLBACKS,
                phoneHandlerData);
        mPhoneServiceManagerEventHandler.sendMessage(mPhoneServiceManagerEventHandler.obtainMessage(
                PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_CALLBACKS, hashMap));

        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to get default emergency number
     * @return String : Returns default emergency number.
     */
    @Override
    public String getDefaultEmergencyNumber() {
        TraceLog.entryLog();
        String emergencyNumber = ECallAssistant.getECallEmergencyNumbers(getCountryCode())
                .get(PhoneServiceConstants.EMERGENCY_NUMBER_INDEX);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "getDefaultEmergencyNumber:"
                + emergencyNumber);
        PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                .PS_PSMNGR_GET_DEFAULT_EMERGENCY_NUMBER, emergencyNumber, Log.INFO);
        TraceLog.exitLog();
        return emergencyNumber;
    }

    /**
     * @brief Overridden function used to get default towing number
     * @return String : Returns default towing number.
     */
    @Nullable
    @Override
    public String getDefaultTowingAssistanceNumber() {
        TraceLog.entryLog();
        String towingNumber = null;
        List<String> emergencyNumbers = ECallAssistant.getECallEmergencyNumbers(getCountryCode());
        if (emergencyNumbers != null && emergencyNumbers.size() > PhoneServiceConstants.DEFAULT_VALUE_ONE) {
            towingNumber = ECallAssistant.getECallEmergencyNumbers(getCountryCode())
                    .get(PhoneServiceConstants.TOWING_NUMBER_INDEX);
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "getDefaultTowingAssistanceNumber:"
                + towingNumber);
        PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_PSMNGR_GET_DEFAULT_TOWING_NUMBER,
                EMPTY_STRING + towingNumber, Log.INFO);
        TraceLog.exitLog();
        return towingNumber;
    }

    /**
     * @brief Method to set call status to ISM
     * @param callDataList : list of active calls
     */
    private void setPhoneCallStatusToIsm(List<CallData> callDataList) {
        TraceLog.entryLog();
        EPhoneCallState phoneCallState = EPhoneCallState.ACTIVE;
        boolean isCallStatusTerminated = false;
        if (callDataList != null && callDataList.size() > PhoneServiceConstants.CALL_LIST_COUNT_ZERO) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "callDataList.size() " + callDataList.size());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "callDataList " + callDataList);
            if (mInfotainmentStateManager != null) {
                sLogerInstance.info(PhoneServiceLogIds
                        .PS_PSMNGR_NOTIFY_CALL_STATUS_CALL_DATA_SIZE, callDataList.size());
                if (callDataList.size() == PhoneServiceConstants.COUNT_ONE) {
                    CallData callData = callDataList.get(PhoneServiceConstants.ARRAY_INDEX_ZERO);
                    if (callData != null) {
                        if (callData.getCallStatus() == CallData.CALL_STATE_TERMINATED) {
                            phoneCallState = EPhoneCallState.NOT_ACTIVE;
                            isCallStatusTerminated = true;
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Phone Call State NOT_ACTIVE");
                        } else if (callData.getCallStatus() == CallData.CALL_STATE_INCOMING) {
                            phoneCallState = EPhoneCallState.ACTIVE;
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Phone Call State ACTIVE");
                        } else {
                            int audioState = getAudioState(callData.getDeviceId());
                            sLogerInstance.info(PhoneServiceLogIds.PS_PSMNGR_PHONE_CALL_STATUS_TO_ISM_AUDIO_STATE,
                                    audioState, "audioState " + audioState);
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                    "audioState " + audioState);
                            if (audioState == PhoneServiceConstants.STATE_AUDIO_DISCONNECTED) {
                                phoneCallState = EPhoneCallState.NOT_ACTIVE;
                            } else if (audioState == PhoneServiceConstants.STATE_AUDIO_CONNECTED) {
                                phoneCallState = EPhoneCallState.ACTIVE;
                            } else {
                                //Do nothing.
                            }
                        }
                    } else {
                        sLogerInstance.warn(PhoneServiceLogIds.PSM_SPCSTI_CALL_DATA_NULL);
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callData == null");
                    }
                } else {
                    if (isAnyIncomingCallAvailable(callDataList)) {
                        // if there is any incoming call available, then phone call state is set as active
                        phoneCallState = EPhoneCallState.ACTIVE;
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Else case callData == null");
                    } else {
                        boolean audioConnectedInHeadUnit = mCallStateManager.isAudioConnectedInHeadUnit();
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "audioConnectedInHeadUnit - " + audioConnectedInHeadUnit);
                        if (!audioConnectedInHeadUnit) {
                            phoneCallState = EPhoneCallState.NOT_ACTIVE;
                        } else {
                            phoneCallState = EPhoneCallState.ACTIVE;
                        }
                    }
                }
                boolean screenStatus = mInfotainmentStateManager.getCurrentScreenStatus();
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Call State - " + phoneCallState.toString());
                sLogerInstance.info(PhoneServiceLogIds
                        .PS_PSMNGR_NOTIFY_PHN_CALL_STATE_TO_IMS, "Call state - " + phoneCallState.toString());
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "screenStatus : "
                        + screenStatus);
                sLogerInstance.info(PhoneServiceLogIds
                        .PS_PSMNGR_NOTIFY_PHN_SCREEN_STATUS_TO_IMS, "screenStatus : "
                        + screenStatus);
                mInfotainmentStateManager.setPhoneCallStateToIsm(phoneCallState, isCallStatusTerminated);
                if (phoneCallState == EPhoneCallState.ACTIVE
                        && (mInfotainmentStateManager.getCurrentSystemState() == ESystemState.IDLE
                        || !screenStatus)) {
                    // notify phone hmi to show phone screen only if projection is not active.
                    // CACDF-66491 : If screen turned off and incoming call received while CL Projection
                    // screen is in foreground do not show phoneHMi screen, instead of this incoming call
                    // should display on CL Projection screen.
                    if (!(isCarPlayProjectionActive()
                            || isAndroidAutoProjectionActive()
                            || (isCarLifeProjectionActive() && isProjectionScreenOnTop()))) {
                        //To show phoneHMi screen when screen turned off and call active
                        showPhoneHmiScreen(PhoneServiceConstants.INVALID_VALUE,
                                PhoneServiceConstants.SCREEN_ID_CALL_IN_PROGRESS,
                                PhoneConstants.EXTRA_CALL_AT_IDLE_STATE);
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "setPhoneCallStatusToIsm "
                                + "Projection is active");
                        sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_CAR_PLAY_PROJECTION_ACTIVE,
                                isCarPlayProjectionActive());
                        sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_ANDROID_AUTO_PROJECTION_ACTIVE,
                                isAndroidAutoProjectionActive());
                        sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_CAR_LIFE_PROJECTION_ACTIVE,
                                isCarLifeProjectionActive());
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Call Not Active or Screen is On");
                    sLogerInstance.warn(PhoneServiceLogIds.PSM_SPCSTI_MINFTMNT_STATE_MNGR_ELSE);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PhoneServiceManager setPhoneCallStatusToIsm"
                        + " mInfotainmentStateManager == null");
                sLogerInstance.warn(PhoneServiceLogIds.PSM_SPCSTI_MINFTMNT_STATE_MNGR_NULL);
            }
        } else {
            sLogerInstance.info(PhoneServiceLogIds
                    .PS_PSMNGR_SET_PHONE_CALL_STATUS_INVALID_CALLDATA);
            phoneCallState = EPhoneCallState.NOT_ACTIVE;
            if (mInfotainmentStateManager != null) {
                mInfotainmentStateManager.setPhoneCallStateToIsm(phoneCallState, isCallStatusTerminated);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying the siri status to media
     * @param siriStatus : Represents the siri status.
     * @param deviceId : Represents the device id.
     */
    public void notifySiriStatusToMedia(String siriStatus, String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "siriStatus " + siriStatus + " deviceId: " + deviceId);
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_NOTIFY_SIRI_MEDIA,
                "Status: " + siriStatus + " Id : " + deviceId);
        //Fix for CACDF-77398
        notifySiriStatusToMediaWithoutHandler(siriStatus, deviceId);
        /*Bundle bundle = new Bundle();
        bundle.putString(PhoneServiceConstants.KEY_SIRI_STATUS, siriStatus);
        bundle.putString(PhoneServiceConstants.KEY_DEVICE_ID, deviceId);
        broadCastMediaCallbacks(PhoneServiceConstants.NotificationType.NOTIFY_SIRI_STATUS_TO_MEDIA,
                bundle);*/
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying the siri status to media without Handler concept
     * @param siriStatus : Represents the siri status.
     * @param deviceId : Represents the device id.
     */
    private synchronized void notifySiriStatusToMediaWithoutHandler(
            String siriStatus, String deviceId) {
        int broadcastCount = mMediaCallbacks.beginBroadcast();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "broadcastCount = " + broadcastCount);
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_NOTIFY_SIRI_MEDIA_WITHOUT_BROADCAST,
                broadcastCount);
        for (int i = PhoneServiceConstants.DEFAULT_INDEX_ZERO; i < broadcastCount; i++) {
            try {
                mMediaCallbacks.getBroadcastItem(i)
                        .notifySiriStatusToMedia(siriStatus, deviceId);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                sLogerInstance.warn(
                        PhoneServiceLogIds.PS_PSM_BROADCAST_MEDIA_CALL_BACKS_REMOTE_EXCEPTION,
                        exception.getMessage());
            }
        }
        mMediaCallbacks.finishBroadcast();
    }

    /**
     * @brief Method used for notifying the call status
     */
    public void notifyPhoneCallStatus() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PSM_notifyPhoneCallStatus");
        Bundle bundle = new Bundle();
        broadcastPhoneCallStatus(PhoneServiceConstants.NotificationType.NOTIFY_PHONE_CALL_STATUS,
                bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying the call status
     * @param notificationType : int - Notification as integer.
     * @param bundle : Instance of Bundle.
     */
    public synchronized void broadcastPhoneCallStatus(int notificationType, Bundle bundle) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_BROADCAST_PHONE_CALL_STATUS);
        HashMap<String, PhoneHandlerData> hashMap = new HashMap<>();
        PhoneHandlerData phoneHandlerData = new PhoneHandlerData();
        phoneHandlerData.setCallbackDatas(notificationType, bundle);
        hashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData.PHONE_SERVICE_BROADCAST_CALL_STATUS,
                phoneHandlerData);
        mPhoneServiceManagerEventHandler.sendMessage(mPhoneServiceManagerEventHandler.obtainMessage(
                PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_CALL_STATUS, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Method which notifies call status related callbacks
     */
    private synchronized void notifyCallStatusBroadcasts() {
        TraceLog.entryLog();
        Map<String, String> callStatus = getDevicePhoneCallStatus();
        int broadcastCount = mSecondPartyAdapterCallbacks.beginBroadcast();
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_NOTIFY_PHONE_CALL_STATUS_BROADCAST_COUNT,
                broadcastCount);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "broadcastCount = " + broadcastCount);
        for (int i = PhoneServiceConstants.DEFAULT_INDEX_ZERO; i < broadcastCount; i++) {
            try {
                mSecondPartyAdapterCallbacks.getBroadcastItem(i).onPhoneCallStatusChange(callStatus);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "onPhoneCallStatusChange: " + callStatus.toString());
                sLogerInstance.info(PhoneServiceLogIds.PS_PSM_NOTIFY_PHONE_CALL_STATUS, callStatus.toString());
            } catch (RemoteException exception) {
                sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_NOTIFY_PHONE_CALL_STATUS_REMOTE_EXCEPTION,
                        exception.getMessage());
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            } catch (BadParcelableException e) {
                sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_NOTIFY_PHONE_CALL_STATUS_BAD_PARCELABLE_EXCEPTION,
                        e.getMessage());
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, e);
            }
        }
        mSecondPartyAdapterCallbacks.finishBroadcast();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for set the call status
     * @param callStatus : Map of call Status
     */
    @Override
    public synchronized void setDevicePhoneCallStatusMap(Map<String, String> callStatus) {
        TraceLog.entryLog();
        mPhoneCallDataMap.clear();
        mPhoneCallDataMap = callStatus;
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_SET_DEVICE_PHONE_CALL_STATUS_MAP,
                mPhoneCallDataMap.toString());
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for get the call status
     * @return Map : call data map
     */
    @Override
    public synchronized Map<String, String> getDevicePhoneCallStatus() {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_GET_DEVICE_PHONE_CALL_STATUS,
                mPhoneCallDataMap.toString());
        TraceLog.exitLog();
        return mPhoneCallDataMap;
    }

    /**
     * @brief Method used for get the connected device map
     * @return Map : device map
     */
    @Override
    public Map<String, Integer> getDeviceProfileMap() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "getDeviceProfileMap");
        TraceLog.exitLog();
        return mDeviceProfileMap;
    }

    /**
     * @brief Method to check if there is any incoming call
     * @param callDataList : List of call data
     */
    private boolean isAnyIncomingCallAvailable(List<CallData> callDataList) {
        boolean result = false;
        if (callDataList != null && callDataList.size() > PhoneServiceConstants.CALL_LIST_COUNT_ZERO) {
            for (CallData callData : callDataList) {
                if (callData.getCallStatus() == CallData.CALL_STATE_INCOMING) {
                    result = true;
                    break;
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CALL_STATE,
                            callData.getCallStatus(), "Call "
                            + "state : " + callData.getCallStatus());
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Call state : "
                            + callData.getCallStatus());
                }
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds
                            .PS_PSM_NO_INCOMING_CALL_AVAILABLE_CALL_DATA_LIST_NULL);
        }
        return result;
    }

    /**
     * @brief Method to notify miss call alert.
     * @param bundle : Instance of bundle.
     */
    @Override
    public void notifyMissCallAlert(Bundle bundle) {
        TraceLog.entryLog();
        if (bundle != null) {
            sLogerInstance.info(PhoneServiceLogIds.PS_NOTIFY_MISS_CALL_ALERT,
                    "notify miss call alert is invoked");
            final String callerNumber = bundle.getString(PhoneServiceConstants.CONST_CALLER_NUMBER);
            final String deviceId = bundle.getString(PhoneServiceConstants.CONST_DEVICE_ID);
            TraceLog.log(PhoneServiceConstants.TAG, "missCall - callerNumber"
                    + callerNumber);
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                    .PHONE_SERVICE_NUMBER, "callerNumber " + callerNumber, Log.INFO);
            String callerNameFromRecentData = PhoneServiceConstants.EMPTY_CONTACT_NAME;
            //CACDF-9078 - Private number check
            if (callerNumber != null && !(callerNumber.isEmpty())) {
                ContactEntry missedCallContactData = getContactDataFromNumber(deviceId, callerNumber);
                if (missedCallContactData != null) {
                    callerNameFromRecentData = missedCallContactData.getContactName().getDisplayName();
                }
                if (callerNameFromRecentData == null || callerNameFromRecentData.isEmpty()) {
                    callerNameFromRecentData = callerNumber;
                }
            }
            TraceLog.log(PhoneServiceConstants.TAG, "Showing notification");
            Bundle notificationData = new Bundle();
            notificationData.putString(PhoneConstants.MissedCallNotification.KEY_DEVICE_ID, deviceId);
            notificationData.putString(PhoneConstants.MissedCallNotification.KEY_DISPLAY_NAME,
                    callerNameFromRecentData);
            sendMissedCallNotificationToHmi(notificationData);
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PSM_NMCA_BUNDLE_NULL);
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Overridden method to broadCastVehicleCallbacks.
     * @param notificationType : int - Notification as integer.
     * @param bundle : Instance of Bundle.
     */
    @Override
    public synchronized void broadCastVehicleCallbacks(int notificationType, Bundle bundle) {
        TraceLog.entryLog();
        HashMap<String, PhoneHandlerData> hashMap = new HashMap<>();
        PhoneHandlerData phoneHandlerData = new PhoneHandlerData();
        phoneHandlerData.setCallbackDatas(notificationType, bundle);
        hashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData.PHONE_SERVICE_BROADCAST_VEHICLE_CALLBACKS,
                phoneHandlerData);
        mPhoneServiceManagerEventHandler.sendMessage(mPhoneServiceManagerEventHandler.obtainMessage(
                PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_VEHICLE_CALLBACKS, hashMap));

        TraceLog.exitLog();
    }

    /**
     * @brief To get connected device list.
     * @param profile : Bluetooth profile constant.
     * @return List&lt;DeviceData&gt;: List of DeviceData.
     */
    public List<DeviceData> getConnectedList(int profile) {
        return getConnectedDeviceList(profile);
    }

    /**
     * @brief Method to notify screen off status changed.
     * @param screenOffStatus : screen off status.
     */
    @Override
    public void notifyScreenOffStatus(int screenOffStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "screenOffStatus: " + screenOffStatus);
        sLogerInstance.info(PhoneServiceLogIds.PS_NOTIFY_SCREEN_OFF_STATUS, screenOffStatus);
        try {
            subscribeForScreenOffStatus(screenOffStatus);
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(PhoneServiceConstants.TAG, remoteException);
        }
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneServiceConstants.ScrollType.KEY_SCREEN_OFF_STATUS, screenOffStatus);
        broadCastCallbacks(PhoneServiceConstants.NotificationType.NOTIFY_SCREEN_OFF_STATUS, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to subscribe and unubscribe when screen off status changed.
     * @param screenOffStatus : screen off status.
     */
    public void subscribeForScreenOffStatus(int screenOffStatus) throws RemoteException {
        TraceLog.entryLog();
        if (screenOffStatus == PhoneServiceConstants.SCREEN_STATUS_OFF) {
            if (mIsBackButtonSubscribe) {
                mIsBackButtonScreenOff = true;
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "subscribeForScreenOffStatus mIsBackButtonSubscribe: " + mIsBackButtonSubscribe);
                unSubscribeBackButton();
            }
        } else if (screenOffStatus == PhoneServiceConstants.SCREEN_STATUS_ON) {
            if (mIsBackButtonScreenOff == true) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "subscribeForScreenOffStatus mIsBackButtonSubscribe: " + mIsBackButtonSubscribe);
                subscribeBackButton();
                mIsBackButtonScreenOff = false;
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "screenOffStatus : "
                    + screenOffStatus);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to get DeviceData.
     * @param deviceId : String - The device Id of the connected device.
     * @return DeviceData: The deviceData object instance.
     */
    @Override
    public DeviceData getDeviceDataforHfpEnabled(String deviceId) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PSM_GET_DEVICE_DATA_DEVICE_ID, DEVICEID + deviceId);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, DEVICEID + deviceId);
        DeviceData deviceData = null;
        if (mPairedDeviceListMap != null) {
            deviceData = mPairedDeviceListMap.get(deviceId);
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Paired list map null");
            sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_PAIRED_DEVICE_LIST_MAP_NULL);
        }
        TraceLog.exitLog();
        return deviceData;
    }

    /**
     * @brief To get connected device list.
     * @param profile : Bluetooth profile constant.
     * @return List&lt;DeviceData&gt;: List of DeviceData.
     */
    @NonNull
    @Override
    public List<DeviceData> getConnectedDeviceList(int profile) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "profile=>" + profile);
        List<DeviceData> connectedDeviceList = new ArrayList<>();
        if (mDeviceService != null) {
            try {
                connectedDeviceList = mDeviceService.getConnectedDeviceList(profile);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_GET_CONNECTED_DEVICE_REMOTE_EXCEPTION,
                        exception.getMessage());
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_M_DEVICE_SERVICE_NULL,
                    "PhoneServiceManager getConnectedDeviceList mDeviceService is null.");
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    DEVICE_SERVICE_NULL);
        }
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_PROFILE, new Integer[]{profile,
                connectedDeviceList.size()});
        TraceLog.exitLog();
        return connectedDeviceList;
    }

    /**
     * @brief Method for notifying voice recognition state
     * @param vrStatus : Voice recognition status
     */
    @Override
    public void notifyVoiceRecognitionStatusChange(int vrStatus) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneServiceConstants.KeyType.KEY_VOICE_RECOGNITION, vrStatus);
        broadCastCallbacks(PhoneServiceConstants.NotificationType.NOTIFY_VOICE_RECOGNITION_CHANGE,
                bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notifying Voice Recognition change to Media
     * @param intent : Intent being received
     * @param vrStatus : Voice recognition status
     */
    @Override
    public void notifyVoiceRecognitionStatusToMedia(Intent intent, int vrStatus) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_VR_STATUS + vrStatus);
        if (intent != null) {
            BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
            if (device != null) {
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_NOTIFY_DEVICE,
                        "Device : " + device.toString());
                String deviceId = device.getAddress();
                Map<String, DeviceData> pairedDeviceListMap = getPairedDeviceList();
                if (pairedDeviceListMap != null && !pairedDeviceListMap.isEmpty()) {
                    DeviceData deviceData = pairedDeviceListMap.get(deviceId);
                    if (deviceData != null) {
                        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_NOTIFY_DEVICE_DATA,
                                "DeviceData : " + deviceData.toString());
                        boolean appleOrNot = deviceData.isAppleorNot();
                        if (appleOrNot) {
                            if (vrStatus == PhoneServiceConstants.VOICE_RECOGNITION_CONNECTED) {
                                mActualSiriStatus = true;
                                mActiveSiriDevice = deviceId;
                                notifySiriStatusToMedia(PhoneConstants.SIRI_STARTED, deviceId);
                            } else if (vrStatus == PhoneServiceConstants.VOICE_RECOGNITION_DISCONNECTED) {
                                mActualSiriStatus = false;
                                mActiveSiriDevice = null;
                                notifySiriStatusToMedia(PhoneConstants.SIRI_ENDED, deviceId);
                            } else {
                                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Invalid vr status");
                                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_INVALID_VR_STATUS);
                            }
                        } else {
                            //Do nothing
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Its Android Device");
                            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_ITS_ANDROID_DEVICE);
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Device Data is null");
                        sLogerInstance.warn(PhoneServiceLogIds.PSM_NVRSTM_DEVICE_DATA_NULL);
                    }
                }
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Device null");
                sLogerInstance.warn(PhoneServiceLogIds.PSM_NVRSTM_DEVICE_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Intent null");
            sLogerInstance.warn(PhoneServiceLogIds.PSM_NVRSTM_INTENT_NULL);
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "SiriStatus: " + mActualSiriStatus + " DeviceId : " + mActiveSiriDevice);
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_ACTUAL_VR_STATUS, mActualSiriStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notifying Voice Recognition enable disable
     * @param vrStatus : Voice recognition status
     */
    @Override
    public void notifyVoiceRecognitionEnableDisable(int vrStatus) {
        TraceLog.entryLog();
        mVoiceRecognitionStatus = vrStatus;
        sLogerInstance.info(PhoneServiceLogIds.PSM_VR_STATUS, "vrStatus -: " + vrStatus);
        if (vrStatus == PhoneServiceConstants.VOICE_RECOGNITION_CONNECTED) {
            // Notify exit browsing when VR is connected
            notifyExitBrowsing();
        } else if (vrStatus == PhoneServiceConstants.VOICE_RECOGNITION_DISCONNECTED) {
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_VOICE_RECOGNIZATION,
                    "PSM BTVR disconnected");
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "PSM BTVR disconnected");
        } else {
            //Do nothing.
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to broadcast ringtone mute status.
     * @param muteStatus : True if muted.
     */
    @Override
    public void notifyRingtoneMuteStatusChange(boolean muteStatus) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putBoolean(PhoneServiceConstants.KeyType.KEY_RINGTONE_MUTE_STATUS, muteStatus);
        broadCastCallbacks(PhoneServiceConstants.NotificationType.NOTIFY_RINGTONE_MUTE_CHANGE,
                bundle);
        TraceLog.exitLog();

    }

    /**
     * @brief Method to broadcast media call back.
     * @param notificationType : Represents notificationType.
     * @param bundle : Instance of bundle.
     */
    @Override
    public synchronized void broadCastMediaCallbacks(int notificationType, Bundle bundle) {
        TraceLog.entryLog();

        HashMap<String, PhoneHandlerData> hashMap = new HashMap<>();
        PhoneHandlerData phoneHandlerData = new PhoneHandlerData();
        phoneHandlerData.setCallbackDatas(notificationType, bundle);
        hashMap.put(PhoneServiceConstants.PhoneServiceHandlerKeyData.PHONE_SERVICE_BROADCAST_MEDIA_CALLBACKS,
                phoneHandlerData);
        mPhoneServiceManagerEventHandler.sendMessage(mPhoneServiceManagerEventHandler.obtainMessage(
                PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_MEDIA_CALLBACKS, hashMap));

        TraceLog.exitLog();
    }

    /**
     * @breif Function is invoked when a hard key is pressed
     * @param key : key pressed
     * @param action : action performed
     * @param isShortPressSubscribed : true if shortpress subscribed else false
     */
    @Override
    public void onHardKeyPress(int key, int action, boolean isShortPressSubscribed) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_ON_HARDKEY_PRESS_KEY,
                "Key: " + key + " action: " + action + " isSrtPressSub: " + isShortPressSubscribed);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "PSM_onHardKeyPress: Key " + key + " action: " + action + " isSrtPressSub: " + isShortPressSubscribed);
        //CACAQ-8989 - if TBM call in progress all the hard button clicks should be ignored
        //Matrix id : 57663 - Hard button Behavior during e-call/assist call
        sLogerInstance.info(PhoneServiceLogIds.PS_GET_E_CALL_STATUS, mIsECallInProgress);
        if (mIsECallInProgress != DeviceConstants.EPhoneCallStatus.STARTED) {
            switch (key) {
                case EKey.PHONE_ANSWER:
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PSM_onHardKeyPress_PHONE_ANSWER");
                    if (!isAlexaActive(EKey.PHONE_ANSWER, action)) {
                        onAnswerHardKeyPress(action, isShortPressSubscribed);
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PSM_onHardKeyPress_PHONE_ANSWER");
                        handleShowBrowsingOnCallPickup(action);
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "PHONE_ANSWER_LONG_PRESS_NOT_AVAILABLE:" + key + "action:" + action);
                    }

                    break;
                case EKey.PHONE_HANGUP:
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PSM_onHardKeyPress_PHONE_HANGUP");
                    if (!isAlexaActive(EKey.PHONE_HANGUP, action)) {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PSM_onHardKeyPress_PHONE_HANGUP");
                        onHangupHardKeyPress(action);
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "PHONE_HANGUP_LONG_PRESS_NOT_AVAILABLE:" + key + "action:" + action);
                    }
                    break;
                case EKey.VOICE_RECOGNITION:
                    /*CACSS-10277:Hybrid button for HDCC & DT in Gen4*/
                    //CACAQ-16896:[598/MX] Hybrid button with TomTom Navi behavior
                    if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DUV)
                            || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.COMPASS)
                            || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RENEGADE_MCA)) {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "VR onAnswerhardkeypress" + key);
                        onAnswerHardKeyPress(action, isShortPressSubscribed);
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "PSM_onHardKeyPress_VOICE_RECOGNITION");
                        if (!isAlexaActive(EKey.VOICE_RECOGNITION, action)) {
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PSM_onHardKeyPress_VOICE_RECOGNITION");
                            onVoiceRecognitionStatusChanged(action);
                        } else {
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                    "VOICE_RECOGNITION_LONG_PRESS_NOT_AVAILABLE:" + key + "action:" + action);
                        }
                    }
                    break;
                case EKey.OK:
                    onOkHardKeyPressed(action);
                    break;
                case EKey.BACK:
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Key back pressed" + key);
                    onBackHardKeyPressed(action);
                    break;
                case EKey.PHONE:
                    onPhoneHardKeyPressed(action);
                    break;
                default:
                    sLogerInstance.info(PhoneServiceLogIds.PS_PSM_ON_HARDKEY_PRESS_INVALID_KEY,
                            "PhoneServiceManager onHardKeyPress Invalid key");
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "Invalid key");
                    break;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle back hard key press
     * @param action : button press action
     */
    private void onBackHardKeyPressed(int action) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "onBackHardKeyPressed");
        List<CallData> callDataList = new ArrayList<>();
        if (mCallStateManager != null) {
            callDataList = mCallStateManager.getNotifiedCallList();
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_ON_BACK_HARD_KEY_PRESS, "onBackHardKeyPressed");
        if (action == EKeyAction.SHORT_PRESS || action == EKeyAction.LONG_PRESS) {
            //Back key should be inactive when incoming call is available
            if (!isAnyIncomingCallAvailable(callDataList)) {
                sendBroadcastOnBackHardKeyPress();
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Incoming call exist");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to send back Button Click trigger to HMI
     */
    private void sendBroadcastOnBackHardKeyPress() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "sendBroadcastOnBackHardKeyPress");
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_SEND_BROADCAST_ON_BACK_HARD_KEY_PRESS,
                "sendBroadcastOnBackHardKeyPress");
        Bundle bundle = new Bundle();
        bundle.putBoolean(DeviceConstants.BACK_KEY_ACTION, true);
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        intent.putExtras(bundle);
        sendIntentToHmi(intent, bundle, PhoneConstants.EXTRA_BACK_BUTTON_PRESS);
        TraceLog.exitLog();
    }

    /**
     * @brief Function is used to accept and transfer the incoming call when OK hard key is pressed
     * @param action : Button click action.
     */
    private void onPhoneHardKeyPressed(int action) {
        TraceLog.entryLog();
        if ((action == EKeyAction.SHORT_PRESS) || (action == EKeyAction.LONG_PRESS)) {
            try {
                if (mDeviceService != null) {
                    List<DeviceData> connectedDeviceList = mDeviceService
                            .getConnectedDeviceList(PhoneServiceConstants.HFP_PROFILE);
                    if (!connectedDeviceList.isEmpty() || isAndroidAutoOrCarlifeActive()) {
                        List<CallData> callList = getActiveCallListWithoutTerminatedCall();
                        if (!callList.isEmpty()) {
                            if (mCallStateManager != null) {
                                //Handling phone key button behaviours on single call scenarios
                                if (callList.size() == PhoneServiceConstants.CALL_LIST_COUNT_ONE) {
                                    CallData callData = callList.get(PhoneServiceConstants.CALL_LIST_INDEX_ZERO);
                                    sLogerInstance.info(PhoneServiceLogIds.PS_PSM_ON_HARDKEY_CALL_DATA,
                                            callData.toString());
                                    PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_PSM_ON_HARDKEY_CALL_DATA,
                                            "callNum and callName: " + callData.callDataValues(), Log.INFO);
                                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Single call data:"
                                            + callData.toString());
                                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callNum and callName :"
                                            + callData.callDataValues());
                                    if (callData != null && callData.getCallStatus() == CallData.CALL_STATE_INCOMING) {
                                        mCallStateManager.acceptIncomingCall(callData);
                                    } else if (callData != null && callData.getCallStatus()
                                            == CallData.CALL_STATE_DIALING) {
                                        mCallStateManager.terminateCall(callData);
                                    } else {
                                        if (callData != null && (callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                                                || callData.getCallStatus() == CallData.CALL_STATE_HOLD)) {
                                            int audioState = getAudioState(callData.getDeviceId());
                                            if (audioState == PhoneServiceConstants.STATE_AUDIO_CONNECTED) {
                                                mCallStateManager.terminateCall(callData);
                                            } else {
                                             //Do nothing
                                            }
                                        }
                                    }
                                } else if (callList.size() > PhoneServiceConstants.CALL_LIST_COUNT_ONE) {
                                    CallData activeCallData = new CallData();
                                    for (CallData callData : callList) {
                                        if (callData.getCallStatus() == CallData.CALL_STATE_HOLD
                                                || callData.getCallStatus() == CallData.CALL_STATE_ACTIVE) {
                                            activeCallData = callData;
                                            break;
                                        }
                                    }
                                    if (activeCallData.getDeviceId() != null) {
                                        int audioState = getAudioState(activeCallData.getDeviceId());
                                        if (audioState == PhoneServiceConstants.STATE_AUDIO_CONNECTED) {
                                            CallData incomingCallData = getCallDataStatus(callList,
                                                    CallData.CALL_STATE_INCOMING);
                                            CallData dialingCallData = getCallDataStatus(callList,
                                                    CallData.CALL_STATE_DIALING);
                                            sLogerInstance.info(PhoneServiceLogIds
                                                    .PS_PSM_ON_HARDKEY_INCOMING_CALL_DATA, incomingCallData.toString());
                                            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                                                            .PS_PSM_ON_HARDKEY_INCOMING_CALL_DATA,
                                                    "callNum and callName: "
                                                            + incomingCallData.callDataValues(), Log.INFO);
                                            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_ON_HARDKEY_DIALING_CALL_DATA,
                                                    dialingCallData.toString());
                                            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                                                            .PS_PSM_ON_HARDKEY_DIALING_CALL_DATA,
                                                    "callNum and callName: "
                                                            + dialingCallData.callDataValues(), Log.INFO);
                                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                                    "callNum and callName :"
                                                            + incomingCallData.callDataValues() + ":"
                                                            + dialingCallData.callDataValues());
                                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Incoming "
                                                    + "& dialing calldata"
                                                    + incomingCallData.toString() + ":" + dialingCallData.toString());
                                            if (incomingCallData.getCallStatus() == CallData.CALL_STATE_INCOMING) {
                                                /*CACSS-6448:Broadcast sending to HMI to handle incoming call*/
                                                sendBroadCastToAcceptIncomingCall();
                                            } else if (dialingCallData.getCallStatus() == CallData.CALL_STATE_DIALING) {
                                                mCallStateManager.terminateCall(dialingCallData);

                                            } else {
                                                /*Active CallData for swaping call is retrieved from the call list*/
                                                for (CallData callData : callList) {
                                                    if (callData.getCallStatus() != CallData.CALL_STATE_HOLD) {
                                                        mCallStateManager.holdCall(callData);
                                                        sLogerInstance.info(PhoneServiceLogIds
                                                                .PS_PSM_ON_HARDKEY_SWAP_CALL_DATA, callData.toString());
                                                        PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                                                                        .PS_PSM_ON_HARDKEY_SWAP_CALL_DATA,
                                                                "callNum and callName: "
                                                                        + callData.callDataValues(), Log.INFO);
                                                        break;
                                                    }
                                                }
                                            }
                                        } else if (audioState == PhoneServiceConstants.STATE_AUDIO_DISCONNECTED
                                                || audioState == PhoneServiceConstants.STATE_AUDIO_CONNECTING) {
                                            return;
                                        } else {
                                            //Do nothing
                                        }
                                    } else {
                                        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_ON_ACTIVE_DEV_ID_NULL);
                                    }
                                } else {
                                    //Do Nothing
                                }
                            } else {
                                sLogerInstance.warn(
                                        PhoneServiceLogIds.PS_PSM_ON_PHONE_HARD_KEY_CALL_STATE_MANAGER_NULL);
                            }
                        } else {
                            boolean vrStatus = mBluetoothHeadsetManager.getVrStatus();
                            /*If connected phone is Iphone and VR is Active,show phone last active screen on
                            long press of phone key else no action*/
                            if (((vrStatus && action == EKeyAction.LONG_PRESS) || (!vrStatus))
                                    && !isAndroidAutoOrCarlifeActive()) {
                                /*Display phone last active screen when VR is not active and also
                                if long pressed on phone key when VR is active,No action needed when
                                 AA is active and no all is available*/
                                showPhoneHmiScreen(PhoneServiceConstants.DEFAULT_TAB_POSITION,
                                        PhoneServiceConstants.DEFAULT_PHONE_SCREEN,
                                        PhoneServiceConstants.EXTRA_PHONE_SERVICE);
                            }
                        }
                    } else {
                        showNoPhoneConnectedPopupOnPickupCall(true);
                    }
                }
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("mDeviceService exception", remoteException);
                sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_ON_PHONE_KEY_PRESS_DS_EXCEPTION,
                        remoteException.getMessage());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function is used to get call data status.
     * @param callList : Call list.
     * @param callDataStatus : call data status.
     */
    private CallData getCallDataStatus(List<CallData> callList, int callDataStatus) {
        TraceLog.entryLog();
        CallData newCallData = new CallData();
        for (CallData callData : callList) {
            if (callData.getCallStatus() == callDataStatus) {
                newCallData = callData;
                break;
            }
        }
        TraceLog.exitLog();
        return newCallData;
    }

    /**
     * @brief Function is used to send broadcast to accept incoming call in HMI
     */
    private void sendBroadCastToAcceptIncomingCall() {
        TraceLog.entryLog();
        if (mCallStateManager != null) {
            mCallStateManager.sendBroadCastOnPhoneKeyAcceptIncomingCall();
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_ON_SENDBROADCAST_CSM_NULL);
        }
    }

    /**
     * @brief Function is used to for VR hard key pressed.
     * @param action : Button click action.
     * @param isShortPressSubscribed : true if short press subscribed else false
     */
    private void onVrHardKeyPressforDuvAndMx(int action, boolean isShortPressSubscribed) {
        TraceLog.entryLog();
        boolean isHfpConnectedListEmpty = getConnectedDeviceList(PhoneServiceConstants.ProfileType.KEY_HFP_PROFILE)
                .isEmpty();
        int callCount = PhoneServiceConstants.COUNT_ZERO;
        if (mCallStateManager.getNotifiedCallList() != null) {
            callCount = mCallStateManager.getNotifiedCallList().size();
        }
        String logParams = "callCount = " + callCount + ",  AudioSourceID_TomTomVR = "
                + mAudioSourceIdForTomTomVr + "isHfpConnectedListEmpty" + isHfpConnectedListEmpty;
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "onVrHardKeyPressforDuvAndMx callcount"
                + logParams);
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_ON_VR_HARD_KEY_PRESS_CALLCOUNT, logParams);
        //CACAQ-17112 if audio source id is 105 and audio state is play then no action for long press
        if (!isHfpConnectedListEmpty && callCount == PhoneServiceConstants.COUNT_ZERO
                && mAudioSourceIdForTomTomVr
                == PhoneServiceConstants.TOMTOM_VR_AUDIOSOURCE_ID
                && action == EKeyAction.LONG_PRESS) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "Event ignored...");
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_ON_VR_HARD_KEY_PRESS_EVENT_IGNORED);
        } else {
            onAnswerHardKeyPress(action, isShortPressSubscribed);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function is used to accept and transfer the incoming call when OK hard key is pressed
     * @param action : Button click action.
     */
    private void onOkHardKeyPressed(int action) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "onOkHardKeyPressed");
        // Handle the OK button press only for the WL and MX carline.
        if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.WL)
                || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.COMPASS)
                || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DT25)) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "WL or COMPASS");
            // CACDF-34565 - Ignored accept click for third incoming call on same device.
            if (mCallStateManager != null && !mCallStateManager.isIncomingInSameDevice()) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "one call");
                //CACDF-31279 - Handled Press actions
                if (action == EKeyAction.SHORT_PRESS || action == EKeyAction.LONG_PRESS) {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Press excecuted");
                    mCallStateManager.sendBroadcastOnOkPress();
                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_ON_OK_HARD_KEY_CALL_LIST_SAME_DEVICE);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "isIncomingInSameDevice");
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_ON_OK_HARD_KEY_NOT_WL_OR_MX);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Carline is not WL or MX");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notifying tune knob scrolling
     * @param key : Tune knob key type
     * @param value : key value  right or left
     */
    @Override
    public void onTuneKnobScroll(int key, int value) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        if (mCallStateManager != null) {
            List<CallData> callDataList = mCallStateManager.getNotifiedCallList();
            // CACDF-121948 : Checking if any incoming call active to restrict tune knob
            if (!isAnyIncomingCallAvailable(callDataList)) {
                if (key == EKey.TUNE_SCROLL) {
                    if (value < PhoneServiceConstants.DEFAULT_SCROLL) {
                        bundle.putInt(PhoneServiceConstants.ScrollType.KEY_TUNE_KNOB_SCROLL_LEFT, value);
                        broadCastCallbacks(PhoneServiceConstants.NotificationType.NOTIFY_TUNE_KNOB_SCROLL_LEFT, bundle);
                        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_ONSCROLL_LEFT, value,
                                "onScrollLeft: " + value);
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "onScrollLeft: " + value);
                    } else if (value > PhoneServiceConstants.DEFAULT_SCROLL) {
                        bundle.putInt(PhoneServiceConstants.ScrollType.KEY_TUNE_KNOB_SCROLL_RIGHT, value);
                        broadCastCallbacks(PhoneServiceConstants
                                .NotificationType.NOTIFY_TUNE_KNOB_SCROLL_RIGHT, bundle);
                        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_ONSCROLL_RIGHT, value);
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "onScrollRight: " + value);
                    } else {
                        sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_ON_TUNE_KNOB_SCROLL_INVALID_SCROLL);
                    }
                } else {
                    sLogerInstance.info(PhoneServiceLogIds.PS_PSM_ON_TUNE_KNOB_SCROLL_INVALID_KEY,
                            "PhoneServiceManager onTuneKnobScroll Invalid key");
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "Invalid key");
                }
            } else {
                sLogerInstance.info(PhoneServiceLogIds.PS_PSM_ON_TUNE_KNOB_SCROLL_INCOMMING_CALL_ACTIVE,
                        "Incoming call active");
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_ON_TUNE_KNOB_SCROLL_CALL_STATE_MANAGER_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method for notifying tune knob browse enter press.
     * @param key : key pressed
     */
    @Override
    public void onTuneKnobBrowseEnter(int key) {
        TraceLog.entryLog();
        if (mCallStateManager != null) {
            List<CallData> callDataList = mCallStateManager.getNotifiedCallList();
            // CACDF-121948 : Checking if any incoming call active to restrict tune knob
            if (!isAnyIncomingCallAvailable(callDataList)) {
                Bundle bundle = new Bundle();
                bundle.putInt(PhoneServiceConstants.ScrollType.KEY_TUNE_KNOB_BROWSE_ENTER, key);
                broadCastCallbacks(PhoneServiceConstants.NotificationType.NOTIFY_TUNE_KNOB_BROWSE_ENTER, bundle);
            } else {
                sLogerInstance.info(PhoneServiceLogIds.PS_PSM_ON_TUNE_KNOB_BROWSE_ENTER_INCOMMING_CALL_ACTIVE,
                        "In coming call active");
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_ON_TUNE_KNOB_BROWSE_ENTER_CALL_STATE_MANAGER_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Call dial method from recent call list
     * @param selectedPhoneId Represents the device id
     * @param focus Represents selected position
     */
    private void notifyDialNumberFromRecent(int selectedPhoneId, int focus) {
        TraceLog.entryLog();
        String deviceId = null;
        boolean isCarlineTipo = checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_MAKE_CALL_TIPO);
        if (mConnectedDeviceListMap != null && mConnectedDeviceListMap.size() > CONSTANT_VALUE_ZERO
                && mConnectedDeviceListMap.entrySet() != null
                && (mConnectedDeviceListMap.containsValue(selectedPhoneId) || isCarlineTipo)) {
            //SelectedPhoneId will not be correct in case of Tipo as no selectedPhoneId support
            for (Map.Entry<String, Integer> entry :
                    mConnectedDeviceListMap.entrySet()) {
                if (selectedPhoneId == entry.getValue()) {
                    deviceId = entry.getKey();
                    break;
                }
            }
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_DIAL_FROM_RECENT_DEVICE_ID, deviceId);
            TraceLog.log(PhoneServiceConstants.TAG, "Dial number from recent deviceId : " + deviceId);
            getActivePhone();
            if (isCarlineTipo) {
                //Selected phone will be active phone in case of Tipo
                deviceId = mActivePhone;
            }
            if (deviceId != null && mRecentsManager != null) {
                List<RecentData> callListItems = mRecentsManager.getRecentsList(deviceId,
                        CONSTANT_VALUE_ZERO, CONST_VAL_TEN);
                if (callListItems != null && callListItems.size() >= focus + CONSTANT_VALUE_ONE) {
                    dial(callListItems.get(focus).getRecentContactNumber(), deviceId);
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_IPC_MANAGER_GET_RECENT_CALL_LIST,
                            NOTIFY_DIALNUMBER_RECENT
                                    + ">> recent call list does not have expected items");
                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PSM_NDNFR_MRCNTS_MNGR_NULL_OR_DVCID_WRONG);
            }
        } else {
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IPC_MANAGER_GET_RECENT_CALL_LIST,
                    NOTIFY_DIALNUMBER_RECENT
                            + ">> selectedPhoneId not present in mConnectedDeviceListMap");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Call dial method from favorite list
     * @param selectedPhoneId Device id of selected phone
     * @param focus : represents the selected osition
     */
    private void notifyDialNumberFromFavorite(int selectedPhoneId, int focus) {
        TraceLog.entryLog();
        String deviceId = null;
        boolean isCarlineTipo = checkVehicleSupportToNotifyIpc(
                PhoneServiceConstants.IpcDataType.IPC_MAKE_CALL_TIPO);
        if (mConnectedDeviceListMap != null && mConnectedDeviceListMap.size() > CONSTANT_VALUE_ZERO
                && mConnectedDeviceListMap.entrySet() != null
                && (mConnectedDeviceListMap.containsValue(selectedPhoneId) || isCarlineTipo)) {
            //SelectedPhoneId will not be correct in case of Tipo as no selectedPhoneId support
            for (Map.Entry<String, Integer> entry :
                    mConnectedDeviceListMap.entrySet()) {
                if (entry != null && selectedPhoneId == entry.getValue()) {
                    deviceId = entry.getKey();
                    break;
                }
            }
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_DIAL_FROM_FAVORITE_DEVICE_ID, deviceId);
            TraceLog.log(PhoneServiceConstants.TAG, "Dial number from favorite deviceId : " + deviceId);
            getActivePhone();
            if (isCarlineTipo) {
                //Selected phone will be active phone in case of Tipo
                deviceId = mActivePhone;
            }
            if (deviceId != null && mFavoriteContactManager != null) {
                List<FavoriteContactData> favoriteContacts = null;
                try {
                    favoriteContacts = getFavoriteContacts(deviceId, PhoneServiceConstants.DEFAULT_PROFILE_ID);
                } catch (RemoteException exception) {
                    sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_IPC_MANAGER_GET_FAVORITE_LIST,
                            "PSMgetFavContacts" + exception);
                }
                if (favoriteContacts != null && favoriteContacts.size() >= focus + CONSTANT_VALUE_ONE) {
                    dial(favoriteContacts.get(focus).getContactNumber(), deviceId);
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_IPC_MANAGER_GET_FAVORITE_LIST,
                            "PhoneServiceManager >> notifyDialNumberFromFavorite "
                                    + ">> favorite list does not have expected items");
                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PSM_NDNFF_MFVRT_MNGR_NULL_OR_DVCID_WRONG);
            }
        } else {
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IPC_MANAGER_GET_FAVORITE_LIST,
                    NOTIFY_DIALNUMBER_RECENT
                            + ">> selectedPhoneId not present in mConnectedDeviceListMap");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify when recent list download is completed.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyIpcFullListLastCallDetails(String deviceId) {
        TraceLog.entryLog();
        if (checkVehicleSupportToNotifyIpc(PhoneServiceConstants.IpcDataType.CALL_LIST)) {
            getActivePhone();
            if (deviceId != null && !deviceId.isEmpty()
                    && deviceId.equals(mActivePhone) && mRecentsManager != null
                    && mIpcPhoneServiceManager != null) {
                List<CallListItem> callListItems = mRecentsManager.getLatestCallDetails(deviceId);
                if (callListItems != null && !callListItems.isEmpty()) {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "notifyIpcFullListLastCallDetails "
                            + DEVICEID + deviceId + CALL_LIST_ITEM + callListItems);
                    mIpcPhoneServiceManager.notifyPhoneBrowsingStatus(PhoneServiceConstants
                            .PhoneBrowsingInfoCode.FULL_LIST_LAST_CALL, callListItems, deviceId);
                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PSM_NIFLLCD_DVC_OR_MIPC_PHN_SRVC_MNGR_NULL);
            }
        } else {
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_BROWSING_VEHICLE_MODEL_ERROR_STATUS,
                    "PhoneServiceManager broadCastCallbacks No vehicle support",
                    "PhoneServiceManage broadCastCallbacks No vehicle support");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify Show Browsing infocode.
     * @param deviceId : represents the device id.
     */
    private void notifyShowBrowsing(String deviceId) {
        TraceLog.entryLog();
        if (checkVehicleSupportToNotifyIpc(PhoneServiceConstants.IpcDataType.BROWSING_LIST)) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "notifyShowBrowsing "
                    + DEVICEID + deviceId);
            if (deviceId != null && !deviceId.isEmpty()
                    && mIpcPhoneServiceManager != null) {
                List<CallListItem> callListItems = new ArrayList<>();
                mIpcPhoneServiceManager.notifyPhoneBrowsingStatus(PhoneServiceConstants
                            .PhoneBrowsingInfoCode.SHOW_BROWSING, callListItems, deviceId);
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PSM_NOTIFY_SHW_BROWSING_DEVICE_ID_IS_NULL,
                        "PhoneServiceManager >> notifyShowBrowsing "
                                + LOG_DEVICE_IPS_MANAGER_NULL);
            }
        } else {
            sLogerInstance.info(PhoneServiceLogIds.PSM_NOTIFY_SHW_BROWSING_VEHICLE_MODEL_ERROR_STATUS,
                    "PhoneServiceManager notifyShowBrowsing broadCastCallbacks No vehicle support",
                    "PhoneServiceManager notifyShowBrowsing broadCastCallbacks No vehicle support");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify Show Browsing infocode.
     */
    private void notifyExitBrowsing() {
        TraceLog.entryLog();
        if (mIpcPhoneServiceManager != null) {
            mIpcPhoneServiceManager.notifyExitBrowsing();
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PSM_NOTIFY_EXIT_BROWSING_DEVICE_ID_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to find if projection is active
     * @param deviceId : DeviceId
     * @return  boolean : True if projection is active else false
     */
    @Override
    public boolean isProjectionActive(String deviceId) {
        boolean isProjectionActive = false;
        if (mDeviceService != null) {
            try {
                isProjectionActive = mDeviceService.isProjectionActive(deviceId);
                sLogerInstance.info(PhoneServiceLogIds.PS_PSM_PROJECTION_ACTIVE, isProjectionActive);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(PhoneServiceConstants.TAG, exception);
                sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_PROJECTION_ACTIVE_EXCEPTION,
                        exception.getMessage(), ILLEGAL_ARGUMENT_EXCEPTION + exception);
            }
        }
        return isProjectionActive;
    }

    /**
     * @brief Method to find if projection request is ongoing
     * @param deviceId : DeviceId
     * @return  boolean : True if projection request is ongoing else false
     */
    @Override
    public boolean isProjectionRequestOngoing(String deviceId) {
        boolean isProjectionActive = false;
        if (mDeviceService != null) {
            try {
                isProjectionActive = mDeviceService.isProjectionRequestOngoingForDevice(deviceId);
                sLogerInstance.info(PhoneServiceLogIds.PS_PSM_PROJECTION_REQUEST_ONGOING, isProjectionActive);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(PhoneServiceConstants.TAG, exception);
                sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_PROJECTION_REQUEST_ONGOING_EXCEPTION,
                        exception.getMessage(), ILLEGAL_ARGUMENT_EXCEPTION + exception);
            }
        }
        return isProjectionActive;
    }

    /**
     * @brief Method to notify when recent list last entry.
     * @param deviceId : represents the device id.
     */
    private void notifyIpcLastRowEntry(String deviceId) {
        TraceLog.entryLog();
        getActivePhone();
        if (deviceId != null && !deviceId.isEmpty()
                && deviceId.equals(mActivePhone) && mRecentsManager != null
                && mIpcPhoneServiceManager != null) {
            List<CallListItem> callListItems = mRecentsManager.getLastRecentCallEntry(deviceId);
            if (callListItems != null && !callListItems.isEmpty()) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "notifyIpcLastRowEntry "
                        + DEVICEID + deviceId + CALL_LIST_ITEM + callListItems);
                mIpcPhoneServiceManager.notifyPhoneBrowsingStatus(PhoneServiceConstants
                        .PhoneBrowsingInfoCode.UPDATE_ROW_LAST_CALL, callListItems, deviceId);
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PSM_NILRE_DVC_OR_MIPC_PHN_SRVC_MNGR_NULL);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to remove the shortcut contacts from table when device or contacts are deleted.
     * @param deviceId : device address.
     */
    private void removeShortcutsOnContactsDelete(String deviceId) {
        if (deviceId != null) {
            sLogerInstance.info(PhoneServiceLogIds.PS_PHONE_SERVICE_MANAGER_REMOVE_SHORTCUT_DEVICE_ID,
                    deviceId);
            ArrayList<String> shortcutIds = new ArrayList<>();

            List<FavoriteContactData> shortcutList = null;
            try {
                shortcutList = getShortcutContacts(deviceId);
                if (shortcutList != null && !shortcutList.isEmpty() && mContext != null) {
                    for (FavoriteContactData favoriteContactData : shortcutList) {
                        shortcutIds.add(favoriteContactData.getShortcutId());
                    }
                    sLogerInstance.info(PhoneServiceLogIds.PS_PHONE_SERVICE_MANAGER_SHORTCUT_CONTACTS_SIZE,
                            shortcutIds.size());


                } else {
                    sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_REMOVE_SHORTCUTS_DEVICE_ID_NULL,
                            "PS PhSrvcMgr removeShortcutsOnContactsDelete shortcutList is null/empty, "
                                    + "context is null: " + String.valueOf(mContext == null));
                }
                // sending shortcut ids to HMI to delete
                broadcastRemoveShortcutsOnDeviceDeletion(shortcutIds);
            } catch (RemoteException exception) {
                mExceptionMessage = LOG_REMOTE_EXCEPTION + exception;
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_REMOVE_SHORTCUTS_EXCEPTION,
                        mExceptionMessage);
            }

        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_REMOVE_SHORTCUTS_DEVICE_ID_NULL);
        }

    }

    /**
     * @brief This method is used to get Can Architecture.
     * @return int : returns integer value the Can Architecture.
     */
    public int getCanArchitecture() {
        TraceLog.entryLog();
        VCByte canArchitecture = new VCByte();
        if (VehicleConfigManager.getInstance() != null) {
            int status =  VehicleConfigManager.getInstance().getByte(PhoneServiceConstants.PROXY_CAN_ARCHITECTURE,
                    canArchitecture);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "CAN Architecture status" + status);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "CAN Architecture value" + canArchitecture.value);
            sLogerInstance.info(PhoneServiceLogIds.PSM_GCA_CAN_ARCHITECTURE_VALUE, canArchitecture.value);
            sLogerInstance.info(PhoneServiceLogIds.PSM_GCA_CAN_ARCHITECTURE_STATUS, status);
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PSM_GCA_VHCL_CNFG_MNGR_GET_INSTNC_NULL);
        }
        TraceLog.exitLog();
        return canArchitecture.value;
    }


    /**
     * @brief This method is used to get country code.
     * @return int : returns integer value the country code.
     */
    @Override
    public int getCountryCode() {
        VCByte vcCountryCode = new VCByte();
        int countryCode = PhoneServiceConstants.DEFAULT_COUNTRY_CODE;
        if (mVehicleConfigReaderService != null) {
            if (mCountryCode == null) {
                int canArchitecture = getCanArchitecture();
                String proxyCountryCode;
                //Condition handled to set PNet proxy or Not based on Can Architecture
                if (canArchitecture == PhoneServiceConstants.CanArchitecture.P_NET) {
                    proxyCountryCode = PhoneServiceConstants.PROXY_PNET_COUNTRY_CODE;
                } else {
                    proxyCountryCode = PhoneServiceConstants.PROXY_COUNTRY_CODE;
                }
                if (VehicleConfigManager.getInstance() != null) {
                    int errorStatus = VehicleConfigManager.getInstance().getByte(
                            proxyCountryCode, vcCountryCode);
                    if (errorStatus != Error.ERR_SUCCESS) {
                        sLogerInstance.warn(
                                PhoneServiceLogIds.PS_PSM_GET_COUNTRY_CODE_FAILURE_OCCURED,
                                "PhoneServiceManager getCountryCode Failure occured",
                                "PhoneServiceManager getCountryCode Failure occured");
                        TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, FAILURE_OCCURED);
                    } else {
                        countryCode = PhoneServiceUtilities.getByteConversion(vcCountryCode);
                        mCountryCode = countryCode;
                    }
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds.PSM_GCC_VHCL_CNFG_MNGR_GET_INSTNC_NULL);
                }
            } else {
                countryCode = mCountryCode;
                sLogerInstance.warn(PhoneServiceLogIds.PSM_GCC_VEHCL_CNFG_MNGR_GET_INSTNC_NULL);
            }
        }
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_PROXY_COUNTRY_CODE, countryCode,
                "Proxi country code:" + countryCode);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Proxi country code:"
                + countryCode);
        return countryCode;
    }

    /**
     * @brief This method is used to get TBM connection status.
     * @return int : returns integer value  0 : Absent | 1: Present.
     */
    @Override
    public int getTbmConnectionStatus() {
        TraceLog.entryLog();
        int tbmStatus = PhoneServiceConstants.DEFAULT_VALUE_ZERO;
        if (mTbmStatus == null) {
            if (mPhoneFeatureSetServiceManager != null) {
                if (mPhoneFeatureSetServiceManager.getProxyTbmPresenceStatus()) {
                    tbmStatus = PhoneServiceConstants.DEFAULT_VALUE_ONE;
                } else {
                    tbmStatus = PhoneServiceConstants.DEFAULT_VALUE_ZERO;
                }
                mTbmStatus = tbmStatus;
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_GET_TBM_STATUS_PHONE_FSS_MANAGER_NULL);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, PHONESERVICE_MANAGER
                        + ">> getTbmConnectionStatus PhoneFeatureServiceManger");
            }
        } else {
            tbmStatus = mTbmStatus;
        }
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_PROXY_TBM_STATUS, tbmStatus,
                "Proxi TBM status:" + tbmStatus);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "TBM status:"
                + tbmStatus);
        TraceLog.exitLog();
        return tbmStatus;
    }

    /**
     * @brief This method is used to get notified when recent list is changed.
     * @throws RemoteException : RemoteException
     */
    @Override
    public void notifyCpRecentListChanged() throws RemoteException {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PSM_NOTIFY_RECENT_LIST_CHANGED);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PSM notifyCpRecentListChanged");
        broadCastCallbacks(PhoneServiceConstants
                .NotificationType.NOTIFY_CP_RECENTS_CHANGED, new Bundle());
        TraceLog.exitLog();

    }

    /**
     * @brief This method is used to get notified when favorite list is changed.
     * @throws RemoteException : RemoteException
     */
    @Override
    public void notifyCpFavoriteListChanged() throws RemoteException {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PSM_NOTIFY_FAVORITE_LIST_CHANGED);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PSM notifyCpFavoriteListChanged");
        broadCastCallbacks(PhoneServiceConstants
                .NotificationType.NOTIFY_CP_FAV_CHANGED, new Bundle());
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set vehicle config reader service object.
     * @param vehicleConfigReaderService : IBinder object.
     */
    public void setVehicleConfigReaderService(IBinder vehicleConfigReaderService) {
        mVehicleConfigReaderService = vehicleConfigReaderService;
    }

    /**
     * @brief Method to get the characters which can be applied for abc jump
     * @param  deviceId : represents the device Id.
     * @return {@List 0f String}: List of characters
     */

    @Override
    public List<String> getAvailableCharactersList(String deviceId) throws RemoteException {
        TraceLog.entryLog();
        List<String> abcCharactersList = null;
        if (mContactsManager != null) {
            abcCharactersList = mContactsManager.getAbcJumpCharactersList(deviceId);
        }
        TraceLog.exitLog();
        sLogerInstance.info(PhoneServiceLogIds.PS_DBHELPER_ABC_CHARACTER_LIST,
                "abcCharList" + abcCharactersList);
        return abcCharactersList;
    }


    /**
     * @brief Method to remove the shortcut contact from table.
     * @param shortcutId : Id of shortcut data
     */
    public void removeShortcut(String shortcutId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mFavoriteContactManager.removeShortcut(shortcutId);
    }

    /**
     * @brief Method to remove the all shortcuts from db.
     */
    public void removeAllShortcuts() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mFavoriteContactManager.removeAllShortcuts();
    }

    /**
     * @brief Method used to validate shortcut's parent contact availablity.
     * @return boolean : return true if specific contact is available
     */
    public boolean isValidShortcut(String deviceId, int contactId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mFavoriteContactManager.isValidShortcut(deviceId, contactId);
    }

    /**
     * @brief Method to find whether towing assistance is enabled or not.
     */
    private void checkTowingEnabledStatus() {
        TraceLog.entryLog();
        if (mEmergencyNumbers != null && mEmergencyNumbers.get(PhoneServiceConstants
                .TOWING_NUMBER_INDEX) != null
                && mEmergencyNumbers.get(PhoneServiceConstants.TOWING_NUMBER_INDEX).isEmpty()) {
            mTowingAssistEnabled = false;
        } else {
            mTowingAssistEnabled = true;
        }
        TraceLog.log(Log.INFO, PhoneConstants.TAG, "Towing enabled status");
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_TOWING_NUMBER_ENABLED_STATUS,
                mTowingAssistEnabled);
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked to show Phone Hmi screen
     * @param tabPosition : Position of tab to be shown
     * @param screenId : Id of screen to be shown
     * @param extras : Extras to identify the action
     */
    public void showPhoneHmiScreen(int tabPosition, int screenId, String extras) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PSM_SHOW_PHONE_HMI_SCREEN, new Integer[] {tabPosition, screenId});
        Bundle bundle = new Bundle();
        /*CACSS-6448 DT,boolean status is set true for showing call tab when current tab
         is any phone module screen */
        setCallTabShowStatus(screenId, bundle);
        bundle.putInt(PhoneServiceConstants.BUNDLE_TAB_POSITION, tabPosition);
        bundle.putInt(PhoneServiceConstants.KEY_SCREEN_ID, screenId);
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        sendIntentToHmi(intent, bundle, extras);
        launchPhoneActivity();
        TraceLog.exitLog();
    }

    /**
     * @brief Method show set status for showing call tab if present screen is any other screen of phone screen
     * @param screenId : Id of screen to be shown
     * @param bundle : budle contains
     */
    private void setCallTabShowStatus(int screenId, Bundle bundle) {
        TraceLog.entryLog();
        if (screenId == PhoneServiceConstants.SCREEN_ID_CALL_SCREEN) {
            bundle.putBoolean(PhoneServiceConstants.KEY_SHOW_CALL_TAB_STATUS,
                    PhoneServiceConstants.SWITCH_TO_CALL_TAB);
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_SHOW_CALL_TAB_STATUS_SET);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to send VR Button Click trigger to HMI
     */
    private void sendBroadcastToShowPU0540Popup() {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_VR_NPCP_BROADCAST);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Send broadcast for PU0540");
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_POPUP_TYPE, DeviceConstants.PopupType.VR_NO_PHONE_CONNECTED);
        bundle.putBoolean(PhoneServiceConstants.BUNDLE_FROM_SWC_KEY_EVENT, true);
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        intent.putExtras(bundle);
        sendIntentToHmi(intent, bundle, PhoneConstants.EXTRA_PHONE_SERVICE_PU0540_VR_POPUP);
        launchPhoneActivity();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to launch phone application
     */
    private void launchPhoneActivity() {
        TraceLog.entryLog();
        if (mContext != null && mContext.getPackageManager() != null
                && mContext.getApplicationContext() != null) {
            //No need to launch Phone application again if it is already shown.
            if ((mLastActivePackageName == null) || (mLastActivePackageName != null
                    && (!mLastActivePackageName.equals(PhoneServiceConstants.TAG_PHONE_INTENT_ACTION)))) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PHONE_ACTIVITY_INVOKED");
                Intent activityIntent = mContext.getPackageManager()
                        .getLaunchIntentForPackage(PhoneServiceConstants.SET_ACTION_INTENT);
                mContext.getApplicationContext().startActivity(activityIntent);
            } else {
                sLogerInstance.info(PhoneServiceLogIds.ALREADY_PHONE_ACTIVITY_LAUNCHED);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Already phone activity launched");
            }
        } else {
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_SPHS_CONTEXT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check conditions to show PU0540
     * @param connectedDeviceList : connectedDeviceList
     * @return boolean: show popup status
     */
    private boolean checkToShowPU0540Popup(List<DeviceData> connectedDeviceList) {
        TraceLog.entryLog();
        boolean showPopup = false;
        if (mDeviceService != null) {
            //show PU0540 for all vehicle models
            if (connectedDeviceList != null && connectedDeviceList.isEmpty()) {
                //show PU0540 when no device is connected
                sLogerInstance.info(PhoneServiceLogIds.PS_PSM_VR_NPCP_BROADCAST_CONNECTED_DEVICE_LIST,
                        connectedDeviceList.size());
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "check to show PU0540 Connect device list size" + connectedDeviceList.size());
                if (!isAnyProjectionActive()) {
                    //show PU0540 if no Projection is active
                    showPopup = true;
                } else {
                    sLogerInstance.info(PhoneServiceLogIds.PS_PSM_VR_NPCP_BROADCAST_PROJECTION_ACTIVE);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Projection is Active");

                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_VR_NPCP_BROADCAST_CONNECTED_DEVICE_LIST_NULL);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "check to show PU0540 Connect device list is null");
            }
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_VR_NPCP_BROADCAST_CHECK_SHOW_POPUP, showPopup);
        TraceLog.exitLog();
        return showPopup;
    }

    /**
     * @brief Method to check for showing No Phone connected popup.
     * @return boolean : btsa only status.
     */
    public boolean isBtsaProfileConnected() throws RemoteException {
        TraceLog.entryLog();
        boolean onlyBtsa = false;
        if (mDeviceService != null) {
            List<DeviceData> pairedDeviceList = mDeviceService
                    .getPairedDeviceList();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "connectedDeviceList : " + pairedDeviceList);
            if (pairedDeviceList != null
                    && pairedDeviceList.size() > PhoneServiceConstants.EMERGENCY_NUMBER_INDEX) {
                List<DeviceData> hfpConnetedDevices
                        = mDeviceService.getConnectedDeviceList(DeviceConstants.PROFILE_HFP);
                List<DeviceData> andridAutoConnectedDevices
                        = mDeviceService.getConnectedDeviceList(DeviceConstants.PROFILE_ANDROID_AUTO);
                List<DeviceData> carPlayConnectedDevices
                        = mDeviceService.getConnectedDeviceList(DeviceConstants.PROFILE_CAR_PLAY);
                List<DeviceData> avrcpConnectedDevices
                        = mDeviceService.getConnectedDeviceList(DeviceConstants.PROFILE_AVRCP);
                List<DeviceData> a2dpConnectedDevices
                        = mDeviceService.getConnectedDeviceList(DeviceConstants.PROFILE_A2DP);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " hfp: " + hfpConnetedDevices.size()
                        + " aa: " + andridAutoConnectedDevices.size()
                        + " cp: " + carPlayConnectedDevices.size()
                        + " avrcp: " + avrcpConnectedDevices.size()
                        + " a2dp: " + a2dpConnectedDevices.size());
                sLogerInstance.info(PhoneServiceLogIds.PS_PSM_BTSA_ONLYCHECK,
                        new Integer[]{hfpConnetedDevices.size(), andridAutoConnectedDevices.size(),
                                carPlayConnectedDevices.size(),
                                avrcpConnectedDevices.size(), a2dpConnectedDevices.size()});

                //check if any other profiles are connected other than a2dp and avrcp.
                if (hfpConnetedDevices.size() > PhoneServiceConstants.DEFAULT_INDEX_ZERO
                        || andridAutoConnectedDevices.size() > PhoneServiceConstants.DEFAULT_INDEX_ZERO
                        || carPlayConnectedDevices.size() > PhoneServiceConstants.DEFAULT_INDEX_ZERO) {
                    TraceLog.log(Log.INFO, PhoneConstants.TAG, "only BTSA false");


                } else if (avrcpConnectedDevices.size() > PhoneServiceConstants.DEFAULT_INDEX_ZERO
                        || a2dpConnectedDevices.size() > PhoneServiceConstants.DEFAULT_INDEX_ZERO) {
                    TraceLog.log(Log.INFO, PhoneConstants.TAG, "only BTSA true");
                    onlyBtsa = true;

                } else {
                    //Do nothing.
                }
            }

        }
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_BTSA_ONLYCHECK_STATUS, onlyBtsa);
        TraceLog.exitLog();
        return onlyBtsa;
    }


    /**
     * @brief Method to send steeringWheelClick trigger to HMI
     */
    private void steeringWheelButtonClick() {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_ENTERED_STEERING_WHEEL_CLICK);
        boolean notifyHmiToShowPopup = false;
        try {
            // Show popup only if BTSA is connected
            notifyHmiToShowPopup = isBtsaProfileConnected();
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(PhoneServiceConstants.TAG, remoteException);
        }
        if (notifyHmiToShowPopup) {
            /*CACSS-10277:Hybrid button for HDCC & DT in Gen4*/
            /*CACSS-16723: Hybrid button for DT25 in Gen5*/
            if (PhoneServiceUtilities.isDtOrHdccVariant(mContext)
                    || PhoneServiceUtilities.isDt25Variant(mContext)) {
                handleNoPhoneConnectedCaseOnVr();
            } else {
                showNoPhoneConnectedPopupOnPickupCall(false);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Notify HMI to show no phone connected popup
     * @params ignoreA2dp : true if A2DP connection status should be ignored
     */
    public void showNoPhoneConnectedPopup(boolean ignoreA2dp) {
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_POPUP_TYPE, PhoneConstants.PopupType.NO_PHONE_CONNECTED);
        bundle.putBoolean(DeviceConstants.BUNDLE_POPUP_IGNORE_A2DP, ignoreA2dp);
        bundle.putBoolean(PhoneServiceConstants.BUNDLE_FROM_SWC_KEY_EVENT, true);
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        intent.putExtras(bundle);
        mPhoneServiceUtilities.sendIntentToHmi(intent, bundle);
    }

    /**
     * @brief Method notifies power state changes
     * @param eSystemState : system state
     */
    @Override
    public void systemPowerStateChanged(ESystemState eSystemState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Previous state:" + eSystemState.toString()
                + ", New State:" + eSystemState.toString());
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_SYS_PWR_STS_CHANGED_PRVS_STATE, eSystemState.toString());
        mIpcPhoneServiceManager.setSystemState(eSystemState);
        if (eSystemState == ESystemState.SLEEP || eSystemState == ESystemState.STANDBY) {
            // If previous state was SLEEP/STANDBY and current state is not SLEEP/STANDBY,
            // start ON_APP_START operations.
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "onAppStartOperations called");
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_SYS_PWR_STS_CHANGED_APP_START);
            clearUserConnectedDevices();
        } else {
            //CACDF-68506
            //If call is active at time of ignition off and on
            //Call status need to be send after ignition on
            //callDataList empty case is handled inside notifyIpcCallStatus() method.
            List<CallData> callDataList = getCurrentCalls();
            if (checkVehicleSupportToNotifyIpc(PhoneServiceConstants
                    .IpcDataType.IGNITION_ON_ACTIVE_CALL_INFO)
                    && eSystemState == ESystemState.FULL && callDataList != null) {
                sLogerInstance.info(PhoneServiceLogIds.PS_NOTIFY_IPC_CALL_TRIGGERED);
                mIpcPhoneServiceManager.notifyIpcCallStatus(callDataList);
            }
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "onAppStopOperations called");
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_SYS_PWR_STS_CHANGED_APP_STOP);
        }

        TraceLog.exitLog();
    }


    /**
     * @brief Method invoked when voice key is pressed.
     */
    private void onVoiceRecognitionStatusChanged(int action) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "PSM_onVoiceRecognitionStatusChanged_action" + action);
        try {
            if (mDeviceService != null) {
                mDeviceId = mDeviceService.getActivePhone();
            }
        } catch (RemoteException exception) {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SRV_GET_ACTIVE_PHONE_EXECEPTION,
                    exception.getMessage(),
                    "PhoneServiceManager get active phone exception" + exception);
        }
        boolean appleorNot = false;
        int siristatus = PhoneServiceConstants.SIRI_STATUS_NOT_SUPPORTED;
        if (mDeviceId != null) {
            DeviceData deviceData = mPairedDeviceListMap.get(mDeviceId);
            if (deviceData != null) {
                appleorNot = deviceData.isAppleorNot();
                siristatus = deviceData.isSiriAvailableOrNot();
            } else {
                TraceLog.log(Log.WARN, PhoneServiceConstants.TAG,
                        "onVoiceRecognitionStatusChanged:DeviceData is null");
            }
        } else {
            TraceLog.log(Log.WARN, PhoneServiceConstants.TAG,
                    "onVoiceRecognitionStatusChanged:Active phone  is null");
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "check_device" + appleorNot);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "check_siri_status" + siristatus);
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SRV_PHONE_STATUS, appleorNot);
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SRV_SIRI_STATUS, siristatus);
        if (appleorNot) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Siri_PhoneService_ios");
            if (siristatus == PhoneServiceConstants.SIRI_STATUS_TRUE) {
                handleVoiceKeyPressEvents(appleorNot, action);
            } else if (siristatus == PhoneServiceConstants.SIRI_STATUS_FALSE
                    || siristatus == PhoneServiceConstants.SIRI_STATUS_NOT_SUPPORTED) {
                if (action == EKeyAction.SHORT_PRESS || action == EKeyAction.LONG_PRESS) {
                    mCallStateManager.notifySiriNotAvailablePopUp();
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Siri_not_available");
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_OVRSC_ACTION_INVALID_ACTION);
                }
            } else {
                //Some times we get siristatus as -1 so to handle that when VR key is pressed.
                if (siristatus == PhoneServiceConstants.SIRI_STATUS_DEFAULT) {
                    if (action == EKeyAction.SHORT_PRESS || action == EKeyAction.LONG_PRESS) {
                        try {
                            if (mDeviceService != null) {
                                List<DeviceData> hfpConnectedDeviceList = mDeviceService
                                        .getConnectedDeviceList(PhoneServiceConstants.ProfileType.KEY_HFP_PROFILE);
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                        "Connected device size " + hfpConnectedDeviceList.size());
                                sLogerInstance.info(PhoneServiceLogIds.PS_PSM_HFP_CONN_DEV_SIZE,
                                        hfpConnectedDeviceList.size());
                                //If Siri status -1 and HFP device not available
                                if (hfpConnectedDeviceList.isEmpty()) {
                                    handleNoPhoneConnectedCaseOnVr();
                                    //Need clarification on else case of this mehthod
                                } else {
                                    //If HFP connected and Siri status -1 show SiriNotAvailablePopup.
                                    if (mCallStateManager != null) {
                                        mCallStateManager.notifySiriNotAvailablePopUp();
                                    }
                                }
                            }
                        } catch (RemoteException remoteException) {
                            TraceLog.exceptionLog("resetAutoConnection exception", remoteException);
                            sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_ON_VR_KEY_PRESS_DS_EXCEPTION,
                                    remoteException.getMessage());
                        }
                    } else {
                        sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_OVRSC_ACTION_INVALID);
                    }
                }
            }
        } else {
            handleVoiceKeyPressEvents(appleorNot, action);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked when voice key is pressed.
     */
    private void handleVoiceKeyPressEvents(boolean iphoneOrAndroid, int action) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PHONE_STATUS, "phone status - " + iphoneOrAndroid
                + " and action - " + action);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Phone_status:" + iphoneOrAndroid);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "keyaction:" + action);
        boolean vrStatus = mBluetoothHeadsetManager.getVrStatus();
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SRV_VR_STATUS, vrStatus);
        if (action == EKeyAction.SHORT_PRESS) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "short press event is called");
            try {
                if (mDeviceService != null) {
                    List<DeviceData> connectedDeviceList = mDeviceService
                            .getConnectedDeviceList(PhoneServiceConstants.HFP_PROFILE);
                    List<DeviceData> pairedDeviceList = mDeviceService.getPairedDeviceList();
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "PSM PU0540 Paired devicelist" + pairedDeviceList);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "PSM PU0540 Connected devicelist" + connectedDeviceList);
                    sLogerInstance.info(PhoneServiceLogIds.PSM_HVKPE_DEVICE_LIST_SIZE,
                            "Connected Device list SIZE - " + connectedDeviceList.size()
                            + " paired device list - " + pairedDeviceList.size());
                    if (!pairedDeviceList.isEmpty()) {
                        if (!connectedDeviceList.isEmpty()) {
                            if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RENEGADE)
                                    || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.TORO_MCA)
                                    || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.ARGOX)) {
                                //For vr disconnected case, for these carmodels, short press action is not applicable
                                if (vrStatus) {
                                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "short_stop_vr");
                                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SRV_STOP_SHORT_PRESS);
                                    stopVoiceRecognition();
                                } else {
                                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SRV_INVALID_SP_VR_STATUS);
                                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Invalid sp_VR status:"
                                            + vrStatus);
                                }
                            } else {
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                        "short_start_VR_other_carlines");
                                sLogerInstance.info(PhoneServiceLogIds.PHONE_SRV_START_SHORT_PRESS_OTHER_CARLINES);
                                startVoiceRecognition();
                            }
                        } else {
                            handleNoPhoneConnectedCaseOnVr();
                        }
                    } else {
                        handleNoPhoneConnectedCaseOnVr();
                    }
                }
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(EXCEPTION_OCCURED, exception);
                sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_ON_VOICE_RECOGNITION_STATUS_CHANGED_REMOTE_EXCEPTION,
                        exception.getMessage());
            }
        } else if (action == EKeyAction.LONG_PRESS) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "long press event is called");
            try {
                if (mDeviceService != null) {
                    List<DeviceData> connectedDeviceList = mDeviceService
                            .getConnectedDeviceList(PhoneServiceConstants.HFP_PROFILE);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "vrStatus " + vrStatus);
                    List<DeviceData> pairedDeviceList = mDeviceService.getPairedDeviceList();
                    if (pairedDeviceList != null && !pairedDeviceList.isEmpty()) {
                        if (connectedDeviceList != null && !connectedDeviceList.isEmpty()) {
                            if (!vrStatus) {
                                startVoiceRecognition();
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "long_start_vr");
                                sLogerInstance.info(PhoneServiceLogIds.PHONE_SRV_STRT_LONG_PRESS);
                            } else {
                                stopVoiceRecognition();
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "long_stop_vr");
                                sLogerInstance.info(PhoneServiceLogIds.PHONE_SRV_STOP_LONG_PRESS);
                            }
                        } else {
                            handleNoPhoneConnectedCaseOnVr();
                        }
                    } else {
                        handleNoPhoneConnectedCaseOnVr();
                    }
                }
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(EXCEPTION_OCCURED, exception);
                sLogerInstance.warn(PhoneServiceLogIds
                                .PS_PSM_ON_VOICE_RECOGNITION_STATUS_CHANGED_ACTION_REMOTE_EXCEPTION,
                        exception.getMessage());
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds
                            .PS_PSM_ON_VOICE_RECOGNITION_STATUS_CHANGED_ACTION_INVALID_ACTION,
                    "Invalid Action", "Invalid Action");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To show PU0540Popup/Device manager in no phone connected case of VR
     */
    private void handleNoPhoneConnectedCaseOnVr() {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_VR_HANDLE_NO_PHONE_CASE_ENTERED);
        if (mDriverDistractionSate == PhoneConstants.JudgmentState.RESTRICTED) {
            showDriverDistractionPopup();
        } else {
            /*As per CACAQ-17598,show PU0540 popup only if there are any hfp profile supporting devices
            available, else show device discovery screen*/
            if (isAnyHfpSupportedDeviceAvailable()) {
                sendBroadcastToShowPU0540Popup();
            } else {
                //Show device discovery
                showPhoneHmiScreen(PhoneServiceConstants.DEVICES_TAB,
                        PhoneServiceConstants.SCREEN_ID_DISCOVERY_PAGE,
                        PhoneServiceConstants.EXTRA_PHONE_SERVICE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to find any device supports hfp in the paired list
     * @return boolean : return true if any device supports hfp profile else return false
     */
    private boolean isAnyHfpSupportedDeviceAvailable() {
        TraceLog.entryLog();
        boolean hfpSupportedStatus = false;
        Map<String, DeviceData> pairedDeviceList = getPairedDeviceList();
        if (pairedDeviceList != null && !pairedDeviceList.isEmpty()) {
            for (DeviceData deviceData : pairedDeviceList.values()) {
                if (deviceData != null && (deviceData.getSupportingProfiles() != null)
                        && (deviceData.getSupportingProfiles().contains(DeviceConstants.PROFILE_HFP))) {
                    hfpSupportedStatus = true;
                    break;
                }
            }
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "hfpSupportedStatus" + hfpSupportedStatus);
        sLogerInstance.info(PhoneServiceLogIds.PSM_HFP_SUPPORTED_DEVICE_AVAILABLE_FLAG, hfpSupportedStatus);
        TraceLog.exitLog();
        return hfpSupportedStatus;
    }

    /**
     * @brief To send broadcast intent to phone hmi.
     * @param implicitIntent : object of Intent
     * @param bundle : object of Bundle
     */
    private void sendIntentToHmi(Intent implicitIntent, Bundle bundle, String extras) {
        TraceLog.entryLog();
        // Retrieve all Receivers that can match the given intent
        Intent explicitIntent;
        PackageManager pm = mContext.getPackageManager();
        List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(implicitIntent,
                PhoneServiceConstants.COUNT_ZERO);

        if (resolveInfoList == null || resolveInfoList.size() != PhoneServiceConstants.COUNT_ONE) {
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_NO_RECEIVER_FOUND,
                    "PhoneServiceManager sendIntentToHmi No Receivers found");
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, NO_RECEIVER_FOUND);
        } else {
            for (ResolveInfo resolveInfo : resolveInfoList) {
                explicitIntent = new Intent();
                ComponentName componentName = new
                        ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                        resolveInfo.activityInfo.name);
                explicitIntent.setComponent(componentName);
                explicitIntent.putExtra(extras, bundle);
                explicitIntent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
                mContext.sendBroadcast(explicitIntent, PhoneServiceConstants
                        .BROADCAST_PERMISSION_PHONE_SERVICE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function is used to accept the incoming call when answer hard key is pressed
     * @param action : Button click action.
     * @param isShortPressSubscribed : true if shortpress subscribed else false
     */
    private void onAnswerHardKeyPress(int action, boolean isShortPressSubscribed) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "On_answerhardkeypress enter");
        if (action == EKeyAction.RELEASE) {
            // CACAQ-11299 - TomTom-VR cancelation by Phone ON button on Steering wheel
            // Send broadcast to TomTom App
            sendBroadcastToTomTom();
        }
        if (action == EKeyAction.RELEASE || !isShortPressSubscribed) {
            steeringWheelButtonClick();
        }
        if (action == EKeyAction.SHORT_PRESS || action == EKeyAction.LONG_PRESS) {
            if (PhoneServiceUtilities.isDtOrHdccOrRuVariant(mContext)) {
                sendBroadcastToDmm();
                sLogerInstance.info(PhoneServiceLogIds.PSM_OAHKP_SBTDMM_TRIGGERED);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "sendBroadcastToDmm triggered");
            }
            // CACAQ-21655 - send broadcast to close Alexa session
            if (PhoneServiceUtilities.isDtOrHdccVehicleModel(mContext)) {
                sendBroadcastToCloseAlexaSession();
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "sendBroadcastToCloseAlexaSession triggered");
            }
        }
        // CACDF-34565 - Ignored accept click for third incoming call on same device.
        if (!mCallStateManager.isIncomingInSameDevice()) {
            //CACDF-31279 - Handled Press actions
            if (action == EKeyAction.SHORT_PRESS || action == EKeyAction.LONG_PRESS) {
                try {
                    if (mDeviceService != null) {
                        mDeviceService.resetAutoConnection();
                    } else {
                        sLogerInstance.warn(PhoneServiceLogIds.PSM_OAHKP_MDVC_SRVC_NULL);
                        TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, DEVICESERVICE_NULL);
                    }

                } catch (RemoteException remoteException) {
                    TraceLog.exceptionLog("resetAutoConnection exception", remoteException);
                    sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_ON_ANSWER_KEY_PRESS_DS_EXCEPTION,
                            remoteException.getMessage());
                }
                if (mDeviceService != null) {
                    int actionToPerform = mCallStateManager.handlePickUpActions(action);
                    CallData callData = mCallStateManager.getPickUpActionCallData();
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "actionToPerform:"
                            + actionToPerform);
                    sLogerInstance.info(PhoneServiceLogIds.PS_PSM_ANSWER_KEY_PERFORM_ACTION_VALUE,
                            actionToPerform);
                    switch (actionToPerform) {

                        case PhoneServiceConstants.ACTION_ACCEPT_INCOMING_CALL:
                            mCallStateManager.acceptIncomingCall(callData);
                            break;

                        case PhoneServiceConstants.ACTION_ACCEPT_INCOMING_CALL_AND_MOVE_TO_PHONE_SCREEN:
                            mCallStateManager.acceptIncomingCall(callData);
                            if (!isAndroidAutoOrCarlifeActive()) {
                                showPhoneHmiScreen(PhoneServiceConstants.DEFAULT_TAB_POSITION,
                                        PhoneServiceConstants.SCREEN_ID_CALL_SCREEN,
                                        PhoneServiceConstants.EXTRA_PHONE_SERVICE);
                            }
                            break;

                        case PhoneServiceConstants.ACTION_MOVE_TO_DEFUALT_PHN_SCREEN:
                            if (!isAndroidAutoOrCarlifeActive()) {
                                showPhoneHmiScreen(PhoneServiceConstants.DEFAULT_TAB_POSITION,
                                        PhoneServiceConstants.SCREEN_ID_CALL_SCREEN,
                                        PhoneServiceConstants.EXTRA_PHONE_SERVICE);
                            }
                            break;

                        case PhoneServiceConstants.ACTION_ON_VOICE_RECOGNITION_STATUS_CHANGED:
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                    "On_answerhardkeypress VOICE_RECOGNITION_STATUS_CHANGED enter");
                            onVoiceRecognitionStatusChanged(action);
                            break;

                        case PhoneServiceConstants.ACTION_SEND_BROADCAST_TO_ACCEPT_INCOMING_CALL:
                            sendBroadCastToAcceptIncomingCall();
                            if (!isAndroidAutoOrCarlifeActive()) {
                                showPhoneHmiScreen(PhoneServiceConstants.DEFAULT_TAB_POSITION,
                                        PhoneServiceConstants.SCREEN_ID_CALL_SCREEN,
                                        PhoneServiceConstants.EXTRA_PHONE_SERVICE);
                            }
                            break;

                        case PhoneServiceConstants.ACTION_MOVE_TO_DEFUALT_PHN_SCREEN_AND_TRANSFER_CALL:
                            connectAudio(callData.getDeviceId());
                            if (!isAndroidAutoOrCarlifeActive()) {
                                showPhoneHmiScreen(PhoneServiceConstants.DEFAULT_TAB_POSITION,
                                        PhoneServiceConstants.SCREEN_ID_CALL_SCREEN,
                                        PhoneServiceConstants.EXTRA_PHONE_SERVICE);
                            }
                            break;

                        case PhoneServiceConstants.ACTION_SHOW_NO_PHONE_CONNECTED_POPUP:
                            /*CACSS-16723: Hybrid button for DT25 in Gen5*/
                            if (PhoneServiceUtilities.isDtOrHdccVariant(mContext)
                                    || PhoneServiceUtilities.isDt25Variant(mContext)) {
                                handleNoPhoneConnectedCaseOnVr();
                            } else {
                                showNoPhoneConnectedPopupOnPickupCall(true);
                            }
                            break;

                        default:
                            //No action
                            break;
                    }
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds.PSM_ANSWER_KEY_DEVICE_SERV_NULL);
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "onAnswerHardKeyPress mDeviceService null");
                }
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_ON_ANSWER_HARD_KEY_CALL_LIST_SAME_DEVICE,
                    "isIncomingInSameDevice");
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "isIncomingInSameDevice");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To send pickup broadcast to DMM
     */
    private void sendBroadcastToDmm() {
        TraceLog.entryLog();
        try {
            if (mContext != null) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "sendBroadcastToDmm entry");
                String intentAction = PhoneServiceConstants.PHONE_CLICK_HOOK_BUTTON_ACTION;
                Intent intent = createExplicitIntentForBroadcast(intentAction);
                intent.setPackage(PhoneServiceConstants.DEVICE_MIRROR_PACKAGE_NAME);
                mContext.sendBroadcast(intent, PhoneServiceConstants
                        .BROADCAST_PERMISSION_PHONE_SERVICE);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "sendBroadcastToDmm sendBroadcast");
                sLogerInstance.info(PhoneServiceLogIds.PSM_BROADCAST_SEND_TO_DMM);
            }
        } catch (Exception exc) {
            TraceLog.exceptionLog(PhoneServiceConstants.TAG, exc);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "sendBroadcastToDmm catch exception");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to send pickup broadcast to Alexa
     */
    private void sendBroadcastToCloseAlexaSession() {
        TraceLog.entryLog();
        if (mContext != null) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "sendBroadcastToCloseAlexaSession entry");
            String intentAction = PhoneServiceConstants.CLOSE_ALEXA_SESSION;
            Intent intent = createExplicitIntentForBroadcast(intentAction);
            intent.setPackage(PhoneServiceConstants.ALEXA_ADAPTER_PACKAGE_NAME);
            mContext.sendBroadcast(intent, PhoneServiceConstants
                    .BROADCAST_PERMISSION_PHONE_SERVICE);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "sendBroadcastToCloseAlexaSession sendBroadcast");
            sLogerInstance.info(PhoneServiceLogIds.PSM_BROADCAST_SEND_TO_CLOSE_ALEXA_SESSION);
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "sendBroadcastToCloseAlexaSession context null");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to create explicit intent for the given implicit intent.
     */
    private Intent createExplicitIntentForBroadcast(String intentAction) {
        TraceLog.entryLog();
        // Retrieve all Receivers that can match the given intent
        Intent intent = new Intent();
        intent.setAction(intentAction);
        PackageManager pm = mContext.getPackageManager();
        List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(intent,
                PhoneConstants.PopupFlags.FLAG_ZERO);
        if (resolveInfoList == null || resolveInfoList.size() != PhoneServiceConstants.INDEX_ONE) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "sendBroadcast resolveInfoList");
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_NO_RECEIVER_FOUND, NO_RECEIVER_FOUND,
                    NO_RECEIVER_FOUND);
        } else {
            for (ResolveInfo resolveInfo : resolveInfoList) {
                intent = new Intent();
                ComponentName componentName = new
                        ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                        resolveInfo.activityInfo.name);
                intent.setComponent(componentName);
                intent.setAction(intentAction);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "broadcast send from PhoneService");
            }
        }
        TraceLog.exitLog();
        return intent;
    }

    /**
     * @brief To show no phone connected popup on no phone connected scenarios
     * @param ignoreA2dp : ignoreA2dp status.
     */
    private void showNoPhoneConnectedPopupOnPickupCall(boolean ignoreA2dp) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_PICKUP_HANDLE_NO_PHONE_CASE_ENTERED);
        if (mDriverDistractionSate == PhoneConstants.JudgmentState.RESTRICTED) {
            showDriverDistractionPopup();
        } else {
            /*As per CACAQ-17598,show PU0065 popup only if there are any hfp profile supporting devices
             available, else show device discovery screen*/
            if (isAnyHfpSupportedDeviceAvailable()) {
                showNoPhoneConnectedPopup(ignoreA2dp);
            } else {
                //Show device discovery
                showPhoneHmiScreen(PhoneServiceConstants.DEVICES_TAB,
                        PhoneServiceConstants.SCREEN_ID_DISCOVERY_PAGE,
                        PhoneServiceConstants.EXTRA_PHONE_SERVICE);
            }
        }
        TraceLog.exitLog();
    }


    /**
     * @brief To show DD pop-up in no phone connected scenarios
     */
    private void showDriverDistractionPopup() {
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_DRIVER_DISTRACTION_NO_PHONE_CASE_ENTERED);
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_POPUP_TYPE, PhoneConstants.PopupType.DD_POPUP);
        bundle.putBoolean(PhoneServiceConstants.BUNDLE_FROM_SWC_KEY_EVENT, true);
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        intent.putExtras(bundle);
        mPhoneServiceUtilities.sendIntentToHmi(intent, bundle);
        showPhoneHmiScreen(PhoneServiceConstants.DEVICES_TAB,
                PhoneServiceConstants.SCREEN_ID_DEVICE_LIST,
                PhoneServiceConstants.EXTRA_PHONE_SERVICE);
    }

    /**
     * @brief This method is used to send broadcast to TomTom for VR.
     */
    private void sendBroadcastToTomTom() {
        TraceLog.entryLog();
        String vehicleInfo = notifyVehicleInfo();
        /*broadcast send to tom-tom only if the vehicle model is  TORO_MCA/RENEGADE */
        if (vehicleInfo.equals(PhoneServiceConstants.VehicleModel.TORO_MCA)
                || vehicleInfo.equals(PhoneServiceConstants.VehicleModel.RENEGADE)) {
            sendBroadcastToTomTomNavi();
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_FSS_MANAGER_TOMTOM_NOT_SUPPORTED_VEHICLE_MODEL, vehicleInfo);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Not TORO_MCA/RENEGADE");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to send broadcast to TomTom for VR.
     */
    private void sendBroadcastToTomTomNavi() {
        TraceLog.entryLog();
        if (mPhoneFeatureSetServiceManager != null) {
            if (mIsFeatureSetServiceBonded) {
                boolean proxyNavPresenceStatus = mPhoneFeatureSetServiceManager.isProxiNaviPresenceEnabled();
                if (proxyNavPresenceStatus) {
                    String deviceId = getDeviceId();
                    boolean currentVrStatus = PhoneServiceConstants.VR_STATUS_NOT_SUPPORTED;
                    int siriStatus = PhoneServiceConstants.SIRI_STATUS_NOT_SUPPORTED;
                    if (deviceId != null) {
                        currentVrStatus = mBluetoothHeadsetManager.checkVrActiveStatus(deviceId);
                        siriStatus = getSiriStatus(deviceId);
                    }
                    //Do not send broadcast to TomTom if carplay and VR/SiriEyesFree is active.
                    sendBroadcastAsUserTomTom(siriStatus, currentVrStatus);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "proxyNavPresenceStatus:"
                            + proxyNavPresenceStatus + "currentVrStatus:");
                } else {
                    sLogerInstance.info(PhoneServiceLogIds.PS_FSS_KEY_PROXY_NAV_STATUS_FALSE,
                            proxyNavPresenceStatus);
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                            "proxyNavPresenceStatus absent" + proxyNavPresenceStatus);
                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_FSS_MANAGER_SERVICE_BONDED_FALSE,
                        mIsFeatureSetServiceBonded);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "mIsFeatureSetServiceBonded "
                        + mIsFeatureSetServiceBonded);
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_FSS_MANAGER_FOR_PROXY_NAV_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "mPhoneFeatureSetServiceManager " + "null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To get the projection active status of Android Auto or Carlife.
     * @return boolean: returns true if carplay or carlife is active
     */
    private boolean isAndroidAutoOrCarlifeActive() {
        TraceLog.entryLog();
        boolean projecionActiveStatus = false;
        if (isAndroidAutoProjectionActive() || isCarLifeProjectionActive()) {
            projecionActiveStatus = true;
        }
        TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "projecionActiveStatus :"
                + projecionActiveStatus);
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_AA_CARLIFE_ACTIVE_STATUS, projecionActiveStatus);
        TraceLog.exitLog();
        return projecionActiveStatus;
    }

    /**
     * @brief Method used to get hfp connected device List
     * @return List : connected device list.
     */
    @Nullable
    public List<DeviceData> getHfpConnectedDeviceList() {
        List<DeviceData> connectedDeviceList = null;
        if (mDeviceService != null) {
            try {
                connectedDeviceList = mDeviceService.getConnectedDeviceList(PhoneServiceConstants.HFP_PROFILE);
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("resetAutoConnection exception", remoteException);
                sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_DEV_SRV_HFP_CONN_LIST_REMOTE_EXCEPTON,
                        remoteException.toString());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "getHFPConnectedDeviceList"
                    + " mDeviceService null");
            sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_HFP_CONNECTED_DEVICE_LIST_DEV_SERVICE_NULL);
        }
        return connectedDeviceList;
    }

    /**
     * @brief Method used to get paired device List
     * @return list of paired device list
     */
    public List<DeviceData> getPairedList() {
        List<DeviceData> pairedDeviceList = null;
        if (mDeviceService != null) {
            try {
                pairedDeviceList = mDeviceService.getPairedDeviceList();
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("resetAutoConnection exception", remoteException);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneServiceConstants.TAG, "getPairedList mDeviceService null");
        }
        return pairedDeviceList;
    }

    /**
     * @brief Function to sendBroadcastAsUser to tom-tom
     * @param siriStatus : siri active status
     * @param currentVrStatus : vr active status
     */
    private void sendBroadcastAsUserTomTom(int siriStatus, boolean currentVrStatus) {
        if ((mContext != null) && !isCarPlayProjectionActive()
                && !currentVrStatus && (siriStatus != PhoneServiceConstants.SIRI_STATUS_TRUE)) {
            Intent intent = new Intent();
            intent.setAction(PhoneServiceConstants.PHONE_TOM_TOM_VR_CLOSE_ACTION);
            UserHandle userHandle = Process.myUserHandle();
            mContext.sendBroadcastAsUser(intent, userHandle,
                    PhoneServiceConstants.BROADCAST_PERMISSION_PHONE_SERVICE_MELCO_APPS);
            sLogerInstance.info(PhoneServiceLogIds.PS_FSS_MANAGER_BROADCAST_SENT);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Tom-Tom Broadcast sent");
        } else {
            sLogerInstance.info(PhoneServiceLogIds.PS_FSS_MANAGER_BROADCAST_NOT_SENT);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Tom-Tom Broadcast not sent");
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_TOM_TOM_SIRI_STATUS, siriStatus);
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_TOM_TOM_VR_STATUS, currentVrStatus);
        TraceLog.log(Log.WARN, PhoneServiceConstants.TAG, "currentVrStatus:"
                + currentVrStatus + "siriStatus:" + siriStatus);
    }

    /**
     * @brief Function to return deviceId
     * @return String : returns deviceId from DeviceService.
     */
    private String getDeviceId() {
        String deviceId = null;
        if (mDeviceService != null) {
            try {
                deviceId = mDeviceService.getActivePhone();
            } catch (RemoteException exception) {
                sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_DEV_SRV_REMOTE_EXCEPTON,
                        exception.toString());
                TraceLog.exceptionLog("sendBroadCastToTomTom PhoneServiceManager", exception);
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_TOM_TOM_DEV_SRV_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "sendBroadcastToTomTom " + "mDeviceService null");
        }
        return deviceId;
    }

    /**
     * @brief Function to return siri status is enable or not
     * @param deviceId : device id.
     * @return  int : returns 1 if siri is active ,0 not active
     */
    private int getSiriStatus(String deviceId) {
        int siriStatus = PhoneServiceConstants.SIRI_STATUS_NOT_SUPPORTED;
        if (mPairedDeviceListMap != null) {
            DeviceData deviceData = mPairedDeviceListMap.get(deviceId);
            if (deviceData != null) {
                siriStatus = deviceData.isSiriAvailableOrNot();
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_TOM_TOM_DEV_DATA_NULL);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "deviceData null");
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_PAIRED_DEV_LISTMAP_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "mPairedDeviceListMap null");
        }
        return siriStatus;
    }

    /**
     * @brief Function is used to reject the incoming call when hangup hard key is pressed
     * @param action : Button click action.
     */
    private void onHangupHardKeyPress(int action) {
        TraceLog.entryLog();
        //CACDF-31279 - Handled Press actions
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PSM_onHangupHardKeyPress_action" + action);
        if (action == EKeyAction.SHORT_PRESS || action == EKeyAction.LONG_PRESS) {
            List<CallData> callList = mCallStateManager.getNotifiedCallList();
            int vrStatus;
            boolean vrConnectStatus = mBluetoothHeadsetManager.getVrStatus();
            if (vrConnectStatus) {
                vrStatus = PhoneServiceConstants.VOICE_RECOGNITION_CONNECTED;
            } else {
                vrStatus = PhoneServiceConstants.VOICE_RECOGNITION_DISCONNECTED;
            }
            String vehicleModel = notifyVehicleInfo();
            if (callList != null && !callList.isEmpty()) {
                sLogerInstance.info(PhoneServiceLogIds.PS_PSM_ON_HANGUP_KEY_PRESS_CALL_LIST_SIZE, callList.size());
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callList.size()" + callList.size());
                if (callList.size() == PhoneServiceConstants.COUNT_ONE) {
                    CallData callData = callList.get(PhoneServiceConstants.DEFAULT_INDEX_ZERO);
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_PSM_ON_HANGUP_HKP_CALL_DATA,
                            callData.toString());
                    PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PHONE_SERVICE_PSM_ON_HANGUP_HKP_CALL_DATA,
                            "callNum and callName: " + callData.callDataValues(), Log.INFO);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callNum and callName :"
                            + callData.callDataValues());
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callData " + callData.toString());
                    if (callData.getCallStatus() == CallData.CALL_STATE_INCOMING) {
                        mCallStateManager.rejectIncomingCall(callData);
                    } else {
                        mCallStateManager.terminateCall(callData);
                    }
                } else {
                    boolean hasIncomingCall = false;
                    for (CallData callData : callList) {
                        if (callData.getCallStatus() == CallData.CALL_STATE_INCOMING) {
                            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_REJECTED_CALL_VIA_HARD_BUTTON_PRESS,
                                    callData.toString());
                            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                                            .PHONE_SERVICE_REJECTED_CALL_VIA_HARD_BUTTON_PRESS,
                                    "callNum and callName: " + callData.callDataValues(), Log.INFO);
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                    "Rejected call via Hard Button Press " + callData.toString());
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callNum and callName :"
                                    + callData.callDataValues());
                            mCallStateManager.rejectIncomingCall(callData);
                            hasIncomingCall = true;
                            break;
                        }
                    }
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_HAS_INCOMING_CALL, hasIncomingCall);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "hasIncomingCall " + hasIncomingCall);
                    if (!hasIncomingCall) {
                        for (CallData callData : callList) {
                            if (callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                                    || callData.getCallStatus() == CallData.CALL_STATE_DIALING) {
                                sLogerInstance.info(PhoneServiceLogIds
                                                .PS_PSM_ON_HANGUP_HARDKEY_PRESS_REJECTED_CALL_VIA_HARD_BUTTON_PRESS,
                                        callData.toString());
                                PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                                                .PS_PSM_ON_HANGUP_HARDKEY_PRESS_REJECTED_CALL_VIA_HARD_BUTTON_PRESS,
                                        "callNum and callName: " + callData.callDataValues(), Log.INFO);
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                        "Rejected call via Hard Button Press " + callData.toString());
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callNum and callName :"
                                        + callData.callDataValues());
                                //terminate call when hangup pressed when call in dialing or active state
                                mCallStateManager.terminateCall(callData);
                                break;
                            } else {
                                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CALL_STATE,
                                        callData.getCallStatus(), "Call "
                                        + "state : " + callData.getCallStatus());
                                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                                        "Call state : " + callData.getCallStatus());
                            }
                        }
                    }
                }
            } else {
                if ((vehicleModel.equals(PhoneServiceConstants.VehicleModel.DUV)
                        || vehicleModel.equals(PhoneServiceConstants.VehicleModel.COMPASS)
                        || vehicleModel.equals(PhoneServiceConstants.VehicleModel.RENEGADE_MCA))
                        && vrStatus == PhoneServiceConstants.VOICE_RECOGNITION_DISCONNECTED) {
                    sendBroadcastToTomTomNavi();
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "PSM onhardkeypress sendBroadcastToTomTomNavi");
                    sLogerInstance.info(PhoneServiceLogIds.PS_PSM_ON_HANGUP_HARD_KEY_SEND_BROADCAST_TO_TOMTOM);
                }
                sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_ON_HANGUP_HARD_KEY_CALL_LIST_NULL);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, CALL_LIST_EMPTY);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to invoke voice recognition
     */
    private void startVoiceRecognition() throws RemoteException {
        TraceLog.entryLog();
        float activeCallCount = mCallStateManager.activeCallAvailableCount();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Call available, skip VR start"
                + activeCallCount);
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_VR_CALL_COUNT, (int) activeCallCount);
        if (activeCallCount > PhoneServiceConstants.DEFAULT_INT_VALUE) {
            return;
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_START_VOICE_RECOGNITION,
                "PhoneServiceManager startVoiceRecognition",
                "PhoneServiceManager startVoiceRecognition");
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "startVoiceRecognition");
        String deviceId = null;
        if (mDeviceService != null) {
            deviceId = mDeviceService.getActivePhone();
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, DEVICESERVICE_NULL);
        }
        if (deviceId != null) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    " Vr active Phone " + deviceId);
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_VR_ACTIVE_PHONE, deviceId);
            boolean currentVrStatus = mBluetoothHeadsetManager.getVrStatus();
            BluetoothDevice bluetoothDevice = getDeviceFromId(deviceId);
            if (bluetoothDevice != null) {
                boolean status = mBluetoothHeadsetManager
                        .startVoiceRecognition(bluetoothDevice);
                sLogerInstance.warn(PhoneServiceLogIds.PS_START_VOICE_RECOGNITION_STATUS, status);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "BTVR startVoiceRecognition status" + status);
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_BLUETOOTH_DEVICE_NULL,
                        "Bluetooth device is null.");
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                        "Bluetooth device is null.");
            }
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "startVoiceRecognition:Current Vr status " + currentVrStatus);

        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_START_VOICE_RECOGNITION_DEVICE_ID_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "device id is null.");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to stop voice recognition
     */
    public void stopVoiceRecognition() throws RemoteException {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_STOP_VOICE_RECOGNITION);
        boolean status = mBluetoothHeadsetManager.stopVoiceRecognition();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "BTVR stopVoiceRecognition status:"
                + status);
        sLogerInstance.info(PhoneServiceLogIds.PS_STOP_VOICE_RECOGNITION_STATUS, status);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "status" + status);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get device object from device id
     * @param deviceId : Bluetooth device ID
     * @return BluetoothDevice: Instance of BluetoothDevice
     */
    @Nullable
    private BluetoothDevice getDeviceFromId(String deviceId) {
        TraceLog.entryLog();
        BluetoothDevice device = null;
        BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (bluetoothAdapter != null) {
            device = bluetoothAdapter.getRemoteDevice(deviceId);
        }
        TraceLog.exitLog();
        return device;
    }

    /**
     * @brief This method is used to bind the Device service with phone service
     */
    private void bindDeviceService() {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_BIND_DMSERVICE_INVOKED);
        ComponentName componentName = new ComponentName(PhoneServiceConstants.DEVICE_SERVICE_PACKAGE,
                PhoneServiceConstants.DEVICE_SERVICE_CLASS);
        Intent intent = new Intent().setComponent(componentName);
        mContext.bindService(intent, mDeviceManagerServiceConnection, Context.BIND_AUTO_CREATE);
        TraceLog.exitLog();
    }

    /**
     * @breif Function is invoked when Driver Distraction restriction state changed
     * @param judgementType : judgement Type
     * @param restrictionState : State of Driver Distraction restricted/ non restricted
     *
     */
    @Override
    public void notifyERestrictionStateChanged(int judgementType, int restrictionState) {
        TraceLog.entryLog();
        mDriverDistractionSate = restrictionState;
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneServiceConstants.DdType.KEY_JUDGEMENT_TYPE, judgementType);
        bundle.putInt(PhoneServiceConstants.DdType.KEY_RESTRICTION_STATE, restrictionState);
        broadCastCallbacks(PhoneServiceConstants.NotificationType.NOTIFY_DD_ERESTRICTION, bundle);
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_NOTIFY_RESTRICTION_STATE_CHANGED, judgementType,
                NOTIFY_RESTRICTION_CHANGED + judgementType);
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_NOTIFY_ERESTRICTION_STATUS_RESTRICTION_STATE, restrictionState,
                "restrictionState: " + restrictionState);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                NOTIFY_RESTRICTION_CHANGED + judgementType
                        + " restrictionState: " + restrictionState);
        TraceLog.exitLog();
    }

    /**
     * @breif Method invoked when user switches profile.
     */
    @Override
    public void notifyPersonalAccountChanged() {
        TraceLog.entryLog();
        List<String> emergencyNumbers = null;
        try {
            emergencyNumbers = mPersonalAccountManager.getEmergencyNumbers();
        } catch (JSONException jsonExceptionObj) {
            TraceLog.exceptionLog(JSONEXCEPTION, jsonExceptionObj);
            sLogerInstance.error(PhoneServiceLogIds.PS_PSM_NOTIFY_PERSONAL_ACCOUNT_CHANGED_JSON_EXCEPTION_OBJ,
                    jsonExceptionObj.getMessage());
        }
        if (emergencyNumbers != null && !emergencyNumbers.isEmpty()) {
            String emergencyNumber = emergencyNumbers.get(PhoneServiceConstants
                    .EMERGENCY_NUMBER_INDEX);
            if (emergencyNumber != null && emergencyNumber.isEmpty()) {
                emergencyNumbers.add(PhoneServiceConstants.EMERGENCY_NUMBER_INDEX,
                        PhoneServiceConstants.DEFAULT_EMERGENCY_NUMBER);
            }
            mEmergencyNumbers = emergencyNumbers;
        } else {
            mEmergencyNumbers = ECallAssistant.getECallEmergencyNumbers(getCountryCode());
        }
        // CACDF-108084 : Re-Checking whether towing assistance number is available or not
        checkTowingEnabledStatus();
        if (mEmergencyNumbers != null) {
            if (!mTowingAssistEnabled) {
                mEmergencyNumbers.set(PhoneServiceConstants.TOWING_NUMBER_INDEX,
                        PhoneConstants.EMPTY_STRING);
            }
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                    .PS_PSM_NOTIFY_PERSONAL_ACCOUNT_CHANGED_EMERGENCY_NUMBERS, mEmergencyNumbers.toString(), Log.INFO);
        }
        Bundle bundle = new Bundle();
        ArrayList<String> emergency = new ArrayList<>(mEmergencyNumbers);
        bundle.putStringArrayList(PhoneServiceConstants.KEY_FOR_EMGNCY_DATA, emergency);
        broadCastCallbacks(PhoneServiceConstants.NotificationType.NOTIFY_EMERGENCY_NUMBER_CHANGED, bundle);
        TraceLog.exitLog();
    }


    /**
     * @brief Method to notify the call status  change to IpcManager.
     * @param callList : List of CallData instance.
     */
    @Override
    public void notifyIpcCallStatus(List<CallData> callList) {
        TraceLog.entryLog();
        //CACDF-27473 - IPC is not notified with call details when car play is activated.
        if (mIpcPhoneServiceManager != null) {
            mIpcPhoneServiceManager.notifyIpcCallStatus(callList);
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_NOTIFY_IPC_CALL_STATUS_MIPC_PHONE_SERVICE_MANAGER_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    IPC_PHONE_SERVICE_MANAGER_NULL);
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Method to notify favorite list change to IpcManager
     * @param deviceId : Contains the connected device Id.
     * @param favoriteContactData : Latest available contact list
     */
    public void notifyIpcChangedFavoriteDetails(String deviceId, ArrayList<FavoriteContactData> favoriteContactData) {
        TraceLog.entryLog();
        getActivePhone();
        List<FavoriteContactData> favList = null;
        if (favoriteContactData != null && !favoriteContactData.isEmpty()) {
            favList = new ArrayList<>();
            //Updated item in the favourite list is kept at last position
            //So get the item in last position of list as updated item
            int updatedPosition = favoriteContactData.size() - PhoneServiceConstants.COUNT_ONE;
            favList.add(favoriteContactData.get(updatedPosition));
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_NOTIFY_FAVORITE_LIST_CHANGED,
                    favList.toString());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "favEntry : " + favList.toString());
            if (mIpcPhoneServiceManager != null) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "notifyIpcChangedFavoriteDetails "
                        + DEVICEID + deviceId + CALL_LIST_ITEM + favList);
                mIpcPhoneServiceManager.notifyPhoneBrowsingStatus(PhoneServiceConstants
                                .FavoriteContactsInfoCode.UPDATED_FAVORITE_LIST,
                        convertFavoriteListToCallListItem(favList), deviceId);
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_NOTIFY_IPC_CALL_STATUS_MIPC_PHONE_SERVICE_MANAGER_NULL,
                        "PhoneServiceManager notifyIpcChangedFavoriteDetails "
                                + IPC_PHONE_SERVICE_MANAGER_NULL,
                        "PhoneServiceManager notifyIpcChangedFavoriteDetails"
                                + NULL_IPC_PHONE_SERVICE_MANAGER);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        IPC_PHONE_SERVICE_MANAGER_NULL);
            }
        } else {
            if (mIpcPhoneServiceManager != null) {
                mIpcPhoneServiceManager.notifyPhoneBrowsingStatus(PhoneServiceConstants
                                .FavoriteContactsInfoCode.EMPTY_FAVORITE_LIST,
                        new ArrayList<>(), deviceId);
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_NOTIFY_IPC_CALL_STATUS_MIPC_PHONE_SERVICE_MANAGER_NULL,
                        "PhoneServiceManager notifyIpcChangedFavoriteDetails "
                                + IPC_PHONE_SERVICE_MANAGER_NULL,
                        "PhoneServiceManager notifyIpcChangedFavoriteDetails"
                                + NULL_IPC_PHONE_SERVICE_MANAGER);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        IPC_PHONE_SERVICE_MANAGER_NULL);
            }
        }
        TraceLog.exitLog();

    }

    /**
     * Method to notify downloaded favorite list to IpcManager
     * @param deviceId : Contains the connected device Id.
     */
    @Override
    public void notifyIpcDownloadedFavoriteDetails(String deviceId) {
        TraceLog.entryLog();
        if (checkVehicleSupportToNotifyIpc(PhoneServiceConstants.IpcDataType.FAV_LIST)) {
            getActivePhone();
            List<FavoriteContactData> favList = null;
            try {
                favList = getFavoriteContacts(deviceId, PhoneServiceConstants.DEFAULT_PROFILE_ID);

            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("resetAutoConnection exception", remoteException);
                sLogerInstance.warn(PhoneServiceLogIds.PS_GET_FAVORITE_CONTACT_REMOTE_EXCEPTION,
                        remoteException.getMessage());
            }
            if (favList != null && !favList.isEmpty()) {
                if (mIpcPhoneServiceManager != null) {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "notifyIpcDownloadedFavoriteDetails "
                            + DEVICEID + deviceId + CALL_LIST_ITEM + favList);
                    if (favList.size() >= CONST_VAL_TEN) {
                        mIpcPhoneServiceManager.notifyPhoneBrowsingStatus(PhoneServiceConstants
                                        .FavoriteContactsInfoCode.FULL_FAVORITE_LIST,
                                convertFavoriteListToCallListItem(favList.subList(CONSTANT_VALUE_ZERO,
                                        CONST_VAL_TEN)), deviceId);
                    } else {
                        mIpcPhoneServiceManager.notifyPhoneBrowsingStatus(PhoneServiceConstants
                                        .FavoriteContactsInfoCode.FULL_FAVORITE_LIST,
                                convertFavoriteListToCallListItem(favList), deviceId);
                    }
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds
                                    .PS_PSM_NOTIFY_IPC_CALL_STATUS_MIPC_PHONE_SERVICE_MANAGER_NULL,
                            "PhoneServiceManager notifyIpcDownloadedFavoriteDetails "
                                    + IPC_PHONE_SERVICE_MANAGER_NULL,
                            "PhoneServiceManager notifyIpcDownloadedFavoriteDetails"
                                    + NULL_IPC_PHONE_SERVICE_MANAGER);
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                            IPC_PHONE_SERVICE_MANAGER_NULL);
                }
            } else {
                if (mIpcPhoneServiceManager != null) {
                    mIpcPhoneServiceManager.notifyPhoneBrowsingStatus(PhoneServiceConstants
                                    .FavoriteContactsInfoCode.EMPTY_FAVORITE_LIST,
                            new ArrayList<>(), deviceId);
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds
                                    .PS_PSM_NOTIFY_IPC_CALL_STATUS_MIPC_PHONE_SERVICE_MANAGER_NULL,
                            "PhoneServiceManager notifyIpcDownloadedFavoriteDetails "
                                    + IPC_PHONE_SERVICE_MANAGER_NULL,
                            "PhoneServiceManager notifyIpcDownloadedFavoriteDetails"
                                    + NULL_IPC_PHONE_SERVICE_MANAGER);
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                            IPC_PHONE_SERVICE_MANAGER_NULL);
                }
            }
        } else {
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_BROWSING_FAV_LIST_VEHICLE_MODEL_ERROR_STATUS,
                    "PhoneServiceManager broadCastCallbacks No vehicle support to sent Favorite list",
                    "PhoneServiceManage broadCastCallbacks No vehicle support to sent Favorite list");
        }
        TraceLog.exitLog();

    }

    /**
     * @brief : Convert FavoriteContactData list into CallListItem list
     * @param favList : List of FavoriteContactData
     * @return  callListItems : List of CallListItem
     */
    private List<CallListItem> convertFavoriteListToCallListItem(List<FavoriteContactData> favList) {
        TraceLog.entryLog();
        List<CallListItem> callListItems = new ArrayList<>();
        CallListItem callListItem = null;
        for (FavoriteContactData favItem :
                favList) {
            callListItem = new CallListItem();
            if (favItem.getDisplayName() != null && !favItem.getDisplayName().isEmpty()) {
                callListItem.setCallerId(favItem.getDisplayName());
            } else {
                callListItem.setCallerId(favItem.getContactNumber());
            }
            callListItem.setCallType(favItem.getContactType());
            callListItems.add(callListItem);
        }
        TraceLog.exitLog();
        return callListItems;
    }

    /**
     * @brief Method to notify the connection status  change to IpcManager.
     * @param profile : connected / disconnected profile
     * @param status : represents the  connection status.
     * @param deviceId : device id of connected / disconnected device
     */
    @Override
    public void notifyIpcPhoneConnectionStatus(int profile, int status, String deviceId) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds
                .PS_PSM_NOTIFY_IPC_PHONE_CONNECTION_STATUS_MIPC_PHONE_SERVICE_MANAGER_STATUS,
                new Integer[]{status, profile});
        if (mIpcPhoneServiceManager != null) {
            mIpcPhoneServiceManager.notifyIpcPhoneConnectionStatus(status, deviceId);
        } else {
            sLogerInstance.warn(PhoneServiceLogIds
                    .PS_PSM_NOTIFY_IPC_PHONE_CONNECTION_STATUS_MIPC_PHONE_SERVICE_MANAGER_NULL);
        }
        TraceLog.exitLog();

    }



    /**
     * @brief Method to notify the display information to IpcManager (For making call).
     * @param displayInformation : Object of DisplayInformation.
     */
    @Override
    public void notifyDisplayInfo(DisplayInformation displayInformation) {
        TraceLog.entryLog();
        if (checkVehicleSupportToNotifyIpc(PhoneServiceConstants.IpcDataType.MAKE_CALL)) {
            if (displayInformation != null && displayInformation.getList() == LIST_TYPE_LAST_CALL) {
                sLogerInstance.info(PhoneServiceLogIds
                                .PHONE_SERVICE_IPC_MANAGER_NOTIFY_DISPLAY_INFO,
                        "Focus " + displayInformation.getFocus(),
                        "notifyDisplayInfo is running");
                PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                                .PHONE_SERVICE_IPC_MANAGER_NOTIFY_DISPLAY_INFO,
                        "PHONE_SERVICE_IPC_MANAGER_NOTIFY_DISPLAY_INFO notifyDisplayInfo Type "
                                + displayInformation.getList(), Log.INFO);
                notifyDialNumberFromRecent(displayInformation.getSelectedPhoneId(), displayInformation.getFocus());
            } else if (displayInformation != null && displayInformation.getList() == LIST_TYPE_FAVORITE) {
                sLogerInstance.info(PhoneServiceLogIds
                                .PHONE_SERVICE_IPC_MANAGER_NOTIFY_DISPLAY_INFO,
                         "Focus " + displayInformation.getFocus(),
                        "notifyDisplayInfo is running");
                PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                                .PHONE_SERVICE_IPC_MANAGER_NOTIFY_DISPLAY_INFO,
                        "PHONE_SERVICE_IPC_MANAGER_NOTIFY_DISPLAY_INFO notifyDisplayInfo Type "
                                + displayInformation.getList(), Log.INFO);
                notifyDialNumberFromFavorite(displayInformation.getSelectedPhoneId(),
                        displayInformation.getFocus());
            } else {
                sLogerInstance.warn(PhoneServiceLogIds
                                .PHONE_SERVICE_IPC_MANAGER_NOTIFY_DISPLAY_INFO,
                        DISPLAY_INFO_NULL,
                        DISPLAY_INFO_NULL);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                        DISPLAY_INFO_NULL);
            }
        } else {
            sLogerInstance.info(PhoneServiceLogIds
                            .PHONE_SERVICE_IPC_MANAGER_NOTIFY_DISPLAY_INFO,
                    VEHICLE_NOT_SUPPORTED,
                    VEHICLE_NOT_SUPPORTED);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    VEHICLE_NOT_SUPPORTED);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief  Method To get Car play active status.
     * @return boolean : returns true if car play is active.
     */
    @Override
    public boolean getCarPlayActiveStatus() {
        return isCarPlayProjectionActive();
    }

    /**
     * @brief Function to get the size of connected device list
     * @return int : size of connected device list
     */
    @Override
    public int connectedDeviceListSize() {
        TraceLog.entryLog();
        int connectedDeviceListSize = CONSTANT_VALUE_ZERO;
        if (mCallStateManager != null) {
            connectedDeviceListSize = mCallStateManager.connectedDeviceListSize();
        } else {
            //Do nothing
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_CONNECTED_DEVICE_LIST_SIZE,
                connectedDeviceListSize);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "connectedDeviceListSize : " + connectedDeviceListSize);
        TraceLog.exitLog();
        return connectedDeviceListSize;
    }

    /**
     * @brief Method to invoke missed call notification
     * @param bundle : represents the call details
     */
    private void sendMissedCallNotificationToHmi(Bundle bundle) {
        TraceLog.entryLog();
        if (bundle != null && mContext != null) {
            Intent intent = new Intent();
            intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
            PackageManager pm = mContext.getPackageManager();
            List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(intent,
                    PhoneConstants.PopupFlags.FLAG_ZERO);
            if (resolveInfoList == null || resolveInfoList.size() != PhoneConstants.PopupFlags.FLAG_ONE) {
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_NO_RECEIVER_FOUND, NO_RECEIVER_FOUND,
                        NO_RECEIVER_FOUND);
            } else {
                for (ResolveInfo resolveInfo : resolveInfoList) {
                    Intent explicitIntent = new Intent();
                    ComponentName componentName = new
                            ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                            resolveInfo.activityInfo.name);
                    explicitIntent.setComponent(componentName);
                    explicitIntent.putExtra(PhoneConstants.CONST_MISSED_CALL_NOTIFICATION_EXTRA, bundle);
                    explicitIntent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
                    mContext.sendBroadcast(explicitIntent, PhoneServiceConstants
                            .BROADCAST_PERMISSION_PHONE_SERVICE);
                }
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PSM_SMCNTH_MCONTEXT_OR_BUNDLE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get active phone's device id.
     */
    private void getActivePhone() {
        try {
            if (mDeviceService != null) {
                mActivePhone = mDeviceService.getActivePhone();
                if (mActivePhone != null) {
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_ACTIVE_PHONE, mActivePhone);
                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_DISCONNECTAUDIO_DEVICESERVICE_NULL,
                        DEVICE_SERVICE_NULL, DEVICE_SERVICE_NULL);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, DEVICESERVICE_NULL);
            }
        } catch (RemoteException exception) {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_DISCONNECTAUDIO_REMOTE_EXCEPTION,
                    exception.getMessage(),
                    "Exception in getActivePhone" + exception);
            TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
        }
    }

    /**
     * @brief  Method To check  Connected phone id required.
     * @return boolean : Connected phone id required for particular vehicle
     */
    private boolean isConnectedPhoneIdRequired() {
        TraceLog.entryLog();
        boolean status = true;
        // Connected phone id is not required if vehicle model is TIPO
        if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.TIPO)) {
            status = false;
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "isConnectedPhoneIdRequired " + status);
        sLogerInstance.info(PhoneServiceLogIds.PS_IPC_IS_CONNECTED_PHONE_ID_REQUIRED,
                "isConnectedPhoneIdRequired " + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This interface used to get the phone status.
     * @param deviceId : bluetooth device address
     * @return PhoneStatus : Returns the PhoneStatus object
     */
    @Override
    public PhoneStatus getPhoneBrowsingStatus(String deviceId) {
        TraceLog.entryLog();
        PhoneStatus phoneStatus = null;
        try {
            phoneStatus = new PhoneStatus();
            phoneStatus.setPowerSignal(PhoneServiceConstants.RETURN_VALUE_NEGATIVE_ONE);
            //Settings power signal to invalid for checking later whether devicedata was available or not
            int isFavorite = PhoneServiceConstants.DEFAULT_VALUE_ZERO;
            int signalStrength;
            int batteryLevel;
            if (mDeviceService != null && deviceId != null) {
                sLogerInstance.info(PhoneServiceLogIds
                        .PS_PSM_GET_PHONE_BROWSING_STATUS_DEVICE_ID, deviceId);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "getPhoneBrowsingStatus log deviceId"
                        + deviceId);
                List<String> favoriteListIds = mDeviceService.getFavoriteList();
                if (favoriteListIds != null && favoriteListIds.contains(deviceId)) {
                    isFavorite = PhoneServiceConstants.DEFAULT_VALUE_ONE;
                }
                DeviceData deviceData = mDeviceService.getConnectedDeviceDetails(deviceId);
                if (deviceData != null) {
                    signalStrength = deviceData.getSignalStrength();
                    batteryLevel = deviceData.getBatteryLevel();
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "getPhoneBrowsingStatus log deviceId"
                            + deviceId + " signalStrength " + signalStrength + " batteryLevel " + batteryLevel);
                    //Set network signal strength percentage
                    phoneStatus.setPowerSignal(signalStrength * PhoneServiceConstants.DEFAULT_VALUE_TWENTY);
                    //Set battery level percentage
                    phoneStatus.setBatteryLevel(batteryLevel * PhoneServiceConstants.DEFAULT_VALUE_TWENTY);
                    //Set whether the phone is favorite or not
                    phoneStatus.setFavourite(isFavorite);
                    //Type of network
                    phoneStatus.setNetworkId(PhoneServiceConstants.DEFAULT_VALUE_ZERO);
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_GET_PHONE_BROWSING_STATUS_DEVICE_DATA_NULL);
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "getPhoneBrowsingStatus log deviceData is null");
                }
                if (mConnectedDeviceListMap != null && mConnectedDeviceListMap.size() > CONSTANT_VALUE_ZERO
                        && mConnectedDeviceListMap.containsKey(deviceId)
                        && mConnectedDeviceListMap.get(deviceId) != null && isConnectedPhoneIdRequired()) {
                    phoneStatus.setConnectedPhoneId(mConnectedDeviceListMap.get(deviceId));
                }
            } else if (mDeviceService == null) {
                TraceLog.log(Log.WARN, PhoneServiceConstants.TAG,
                        "getPhoneBrowsingStatus log mDeviceService is null");
            } else {
                //Do Nothing
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "getPhoneBrowsingStatus log Do nothing or deviceId is null");
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog(LOG_REMOTE_EXCEPTION, exception);
            sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_BROWSING_STATUS_REMOTE_EXCEPTION,
                    exception.getMessage(), LOG_REMOTE_EXCEPTION + exception);
        }
        TraceLog.exitLog();
        return phoneStatus;
    }

    /**
     * @brief Method to get the contact name for given callData.
     * @param callData : represents the callData.
     * @return String : Returns Contact name of saved contact
     */
    @Override
    public String getContactNameForNumber(CallData callData) {
        TraceLog.entryLog();
        String contactName = PhoneServiceConstants.EMPTY_CONTACT_NAME;
        if (callData != null && mContext != null) {
            sLogerInstance.info(PhoneServiceLogIds.PSM_GET_CONTACT_NAME_FOR_NUMBER,
                    " getIsConference " + callData.getIsConference()
                            + " getIsCarPlayCall " + callData.getIsCarPlayCall());
            if (!callData.getIsConference() && !callData.getIsCarPlayCall()) {
                String emergencyNumber = null;
                String towingNumber = null;
                if (mEmergencyNumbers != null && !mEmergencyNumbers.isEmpty()) {
                    emergencyNumber = mEmergencyNumbers.get(PhoneConstants.EMERGENCY_NUMBER_INDEX);
                    if (mEmergencyNumbers.size() > PhoneConstants.TOWING_NUMBER_INDEX) {
                        towingNumber = mEmergencyNumbers.get(PhoneConstants.TOWING_NUMBER_INDEX);
                    }
                    sLogerInstance.info(PhoneServiceLogIds.PSM_TOWING_NUMBER_INDEX);
                }
                ContactEntry contactEntry = getContactDataFromNumber(callData.getDeviceId(), callData
                        .getCallNumber());
                if (contactEntry != null) {
                    contactName = contactEntry.getContactName().getDisplayName();
                    contactName = PhoneServiceUtilities.formatContactNameForRegion(getMarketArea(),
                            contactName);
                }
                if (emergencyNumber != null && !emergencyNumber.isEmpty()
                        && emergencyNumber.equals(callData.getCallNumber())) {
                    contactName = PhoneServiceUtilities.getResourceString(mContext,
                            PhoneServiceConstants.CONTACT_NAME_EMERGENCY_NUMBER);
                    sLogerInstance.info(PhoneServiceLogIds.PSM_CONTACT_NAME_EMERGENCY_NUMBER);
                } else if (towingNumber != null && !towingNumber.isEmpty()
                        && towingNumber.equals(callData.getCallNumber())) {
                    contactName = PhoneServiceUtilities.getResourceString(mContext,
                            PhoneServiceConstants.CONTACT_NAME_TOWING_NUMBER);
                    sLogerInstance.info(PhoneServiceLogIds.PSM_CONTACT_NAME_TOWING_NUMBER);
                } else {
                    //Do nothing.
                }
            }
            if (callData.getIsConference()) {
                contactName = PhoneServiceUtilities.getResourceString(mContext,
                        PhoneServiceConstants.CONTACT_NAME_CONFERENCE_CALL);
            } else if (!callData.getIsCarPlayCall()) {
                if (callData.getCallNumber() != null && callData.getCallNumber().isEmpty()) {
                    contactName = PhoneServiceUtilities.getResourceString(mContext,
                            PhoneServiceConstants.CONTACT_NAME_PRIVATE_NUMBER);
                    sLogerInstance.info(PhoneServiceLogIds.PSM_PRIVATE_NUMBER,
                            "contactName : " + contactName);
                }
            } else {
                // Do nothing
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PSM_GCNFN_CALL_DATA_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "PSM getContactNameForNumber callData null");
        }
        TraceLog.exitLog();
        return contactName;
    }

    /**
     * @brief Overridden method to getDeviceData from service.
     * @param deviceId : String - The device Id of the connected device.
     * @return DeviceData: The deviceData object instance..
     */
    @Override
    public DeviceData getDeviceDataForIpc(String deviceId) {
        DeviceData deviceData = null;
        try {
            deviceData = getDeviceData(deviceId);
        } catch (RemoteException exception) {
            sLogerInstance.warn(PhoneServiceLogIds
                            .PS_PSM_GET_DEVICE_DATA_FOR_IPC_REMOTE_EXCEPTION,
                    exception.getMessage(), EXCEPTION_OCCURED + exception);
        }
        return deviceData;
    }

    /**
     * @brief Audio state change listener for audio callbacks
     * @param mode : audio mode received
     */
    @Override
    public void audioStateChangeListener(EAudioMode mode) {
        PhoneAudioManager phoneAudioManager = PhoneAudioManager.getInstance();
        int sourceId = phoneAudioManager.getLatestInterruptSourceId();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "mCallStateManager.getLastestInterruptSourceId()" + sourceId);
        if ((mode == EAudioMode.On || mode == EAudioMode.OnExEnt) && sourceId != PhoneServiceConstants.INVALID_VALUE) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "mCallStateManager.switchAudioFocus(sourceId);");
            mCallStateManager.switchAudioFocus(sourceId);
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "sourceId or mode not available");
            sLogerInstance.warn(PhoneServiceLogIds.PSM_ASCL_AUDIO_STATE_CHNG_LSTNR_NULL);
        }
    }

    /**
     * @brief Method callback to notify to refresh DBInstance
     */
    @Override
    public void onPhoneBookDbDecryptionCompleted() {
        TraceLog.entryLog();
        if (mFavoriteContactManager != null) {
            mFavoriteContactManager.setContactsDbHelper();
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_PHONE_BOOK_DB_REFRESH_FAVORITECONTACT_MANAGER_IS_NULL);
        }
        int marketArea = getMarketArea();
        // Fix for CACDF-63150, Auto download for EMEA market only available once phonebook cache is available.
        // But as per the issue, cache was not available at startup due to decryption ongoing.
        // So fix only consider for EMEA market
        if (marketArea == PhoneServiceConstants.MARKET_TYPE_EMEA) {
            if (mDeviceService != null) {
                try {
                    // Get HFP connected devices from DeviceManager
                    List<DeviceData> list = mDeviceService.getConnectedDeviceList(PhoneServiceConstants.HFP_PROFILE);
                    if (list != null && !list.isEmpty()) {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "HFP Connected device list = " + list.toString());
                        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_DB_DECRYPT_COMPLETED_HFP_CONNECTED_DEV_DATA,
                                list.toString());
                        for (DeviceData deviceData : list) {
                            if (deviceData != null && deviceData.getProfileMap() != null) {
                                String deviceId = deviceData.getDeviceId();
                                int pbapConStatus = deviceData.getProfileMap().get(PhoneServiceConstants.PBAP_PROFILE);
                                if (pbapConStatus == BluetoothProfile.STATE_DISCONNECTED
                                        && mContactsManager.checkCachedContactAvailability(deviceId)) {
                                    mDeviceService.requestPbapConnectionChange(deviceId, true);
                                    sLogerInstance.info(PhoneServiceLogIds
                                            .PS_PSM_DB_DECRYPT_COMPLETED_PBAP_CON_REQUESTED);
                                }
                            }
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "onPhoneBookDbDecryptionCompleted HFP list is null or empty");
                        sLogerInstance.info(PhoneServiceLogIds
                                .PS_PSM_DB_DECRYPT_COMPLETED_HFP_CONNECTED_LIST_SIZE_EMPTY);
                    }
                } catch (RemoteException remoteException) {
                    TraceLog.exceptionLog("PSM onPhoneBookDbDecryptionCompleted Remote Exception",
                            remoteException);
                    sLogerInstance.warn(PhoneServiceLogIds
                                    .PS_PSM_DB_DECRYPT_COMPLETED_HFP_CONNECTED_LIST_REM_EXCEPTION,
                            remoteException.getMessage());
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                        "onPhoneBookDbDecryptionCompleted mDeviceService is null");
                sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_DB_DECRYPT_COMPLETED_DEV_MGR_SERVICE_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method callback to notify system settings change.
     */
    @Override
    public void notifySystemSettingsStateChanged() {
        try {
            if (mDeviceService != null) {
                String deviceId = mDeviceService.getActivePhone();
                notifyIpcFullListLastCallDetails(deviceId);
            }
        } catch (RemoteException exception) {
            sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_NOTIFY_SYSTEM_SETTINGS_STATE_CHANGED_REMOTE_EXCEPTION,
                    exception.getMessage());
            TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
        }
    }

    /**
     * @brief This method is used to notify the missed call notification status.
     * @param value : represents the status of missed call notification
     */
    @Override
    public void notifyMissedCallsMessageStatus(boolean value) {
        Bundle bundle = new Bundle();
        bundle.putBoolean(PhoneServiceConstants.KeyType.KEY_MISSED_CALL_MESSAGE, value);
        broadCastCallbacks(PhoneServiceConstants.NotificationType.NOTIFY_MISSED_CALL_MESSAGE_STATUS, bundle);
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_NOTIFY_MISSED_CALL_MESSAGE_STATUS, value);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "notifyMissedCallsMessageStatus : " + value);
    }

    /**
     * @brief This method is used to notify the phone popup display in cluster status.
     * @param status : represents the status of phone popup display in cluster
     */
    @Override
    public void notifyPhonePopupDisplayInCluster(boolean status) {
        TraceLog.entryLog();
        if (checkVehicleSupportToNotifyIpc(PhoneServiceConstants.IpcDataType.IPC_PHONE_POPUP_CLUSTER_SETTING)) {
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_PHONE_POPUP_DISPLAY_IN_CLUSTER, status);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "notifyPhonePopupDisplayInCluster : " + status);
            if (mIpcPhoneServiceManager != null) {
                mIpcPhoneServiceManager.notifyPhonePopupDisplayInCluster(status);
            } else {
                //Do nothing
            }
        } else {
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_CLUSTER_SETTING_NO_VEHICLE_SUPPORT);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Phone popup cluster setting no support");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set whether feature set service is bonded or not.
     */
    @Override
    public void setFeatureSetServiceBondedStatus() {
        TraceLog.entryLog();
        //Market area is set when feature set service is bounded for first time.
        mIsFeatureSetServiceBonded =  true;
        getMarketArea();
        getUniqueCoreSwc();
        getProxyPhoneInformationOnCluster();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "PhoneServiceManager setFeatureSetServiceBondedStatus");
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_SET_FSS_BOND_STATUS,
                mIsFeatureSetServiceBonded);
        TraceLog.exitLog();
    }

    /**
     * @breif Function to get the value of phone information on cluster Proxi.
     * @return proxyPhoneInformationOnCluster : Status of proxi Phone information on cluster
     */
    @Override
    public int getProxyPhoneInformationOnCluster() {
        TraceLog.entryLog();
        int proxyPhoneInformationOnCluster = PhoneServiceConstants.DEFAULT_PHONE_INFORMATION_ON_CLUSTER;
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_GET_PROXY_PHONE_INFORMATION_FSS_BOND_STATUS,
                mIsFeatureSetServiceBonded);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "feature set service bond status:"
                + mIsFeatureSetServiceBonded);
        if (mPhoneFeatureSetServiceManager != null && mIsFeatureSetServiceBonded) {
            if (mProxyPhoneInformationOnCluster == null) {
                proxyPhoneInformationOnCluster
                        = mPhoneFeatureSetServiceManager.getProxyPhoneInformationOnCluster();
                if (proxyPhoneInformationOnCluster != PhoneServiceConstants.INVALID_VALUE) {
                    mProxyPhoneInformationOnCluster = proxyPhoneInformationOnCluster;
                }
            } else {
                proxyPhoneInformationOnCluster = mProxyPhoneInformationOnCluster;
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_FSS_MANAGER_IS_NULL);
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PhoneServiceManager "
                + "notifyProxyPhoneInformationOnCluster status : " + proxyPhoneInformationOnCluster);
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_NOTIFY_PHONE_INFORMATION_CLUSTER_PROXY,
                proxyPhoneInformationOnCluster);
        TraceLog.exitLog();
        return proxyPhoneInformationOnCluster;
    }

    /**
     * @brief Method used to set audio source id.
     * @param audioSourceId : audio source id.
     */
    public void updateAudioSourceIdForTomTomVr(int audioSourceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "audioSourceId " + audioSourceId);
        mAudioSourceIdForTomTomVr = audioSourceId;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set audio source id.
     * @param audioSourceId : audio source id.
     */
    public void updateAudioSourceIdForAlexa(int audioSourceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "audioSourceId Alexa " + audioSourceId);
        mAudioSourceIdForAlexaVr = audioSourceId;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check alexa active for DT/ HDCC/ RU
     * @param key    : key.
     * @param action : action.
     * @return true if alexa active for DT/ HDCC/ RU
     */
    private boolean isAlexaActive(int key, int action) {
        TraceLog.entryLog();
        boolean isAlexaActive = false;
        /*
        CACAQ-23313:If Alexa session active, discard long press key event for below cases.
        For Normal SWC (Separate keys),discard VR key and HangUp key.
        For Hybrid SWC (Single key for Pickup & VR), discard PhoneAnswer key (in Hybrid-mode) and HangUp key.
        CACSS-16723: Hybrid button for DT25 in Gen5*/
        if (mAudioSourceIdForAlexaVr == PhoneServiceConstants.ALEXA_VR_AUDIOSOURCE_ID
                && action == EKeyAction.LONG_PRESS && ((PhoneServiceUtilities.isDtOrHdccOrRuVariant(mContext)
                && (key == EKey.VOICE_RECOGNITION || key == EKey.PHONE_HANGUP))
                || ((PhoneServiceUtilities.isDtOrHdccVariant(mContext)
                || PhoneServiceUtilities.isDt25Variant(mContext))
                && (key == EKey.PHONE_ANSWER || key == EKey.PHONE_HANGUP)))) {
            isAlexaActive = true;
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "isAlexaActiveValue:" + isAlexaActive);
        sLogerInstance.info(PhoneServiceLogIds.IS_ALEXA_ACTIVE, isAlexaActive);
        TraceLog.exitLog();
        return isAlexaActive;
    }

    /**
     * @brief Method used to broadcast config changes to HMI.
     */
    public void broadcastConfigChanges() {
        TraceLog.entryLog();
        Intent intent = createExplicitIntent();
        intent.putExtra(DeviceConstants.BUNDLE_POPUP_TYPE,
                DeviceConstants.PopupType.CONFIG_CHANGES);
        mContext.sendBroadcast(intent, PhoneServiceConstants
                .BROADCAST_PERMISSION_PHONE_SERVICE);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "broadcastConfigChanges triggered ");
        sLogerInstance.info(PhoneServiceLogIds.PS_CONFIG_CHANGE_TRIGGERED);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to handle restore complete status.
     * @param status : restore complete status.
     */
    @Override
    public void onAppManagerRestoreComplete(boolean status) {
        // if restore success, can check Alexa installed or not
        boolean isAlexaAppInstalledStatus = false;
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "PSM_onAppManagerRestoreComplete_status:" + status);
        if (status) {
            isAlexaAppInstalledStatus = isAppInstalled(PhoneServiceConstants.ALEXA_APP_PACKAGE_NAME)
                    || isAppInstalled(PhoneServiceConstants.TEST_APP_PACKAGE_NAME);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "onAppManagerRestoreComplete " + isAlexaAppInstalledStatus);
        }
        PhoneServiceUtilities.setAlexaInstalledStatus(isAlexaAppInstalledStatus);
        reSubscribeSwc();
    }

    /**
     * @brief Method to used to handle resubscription of swc keys .
     */
    private void reSubscribeSwc()  {
        if (PhoneServiceUtilities.getAlexaInstalledStatus()) {
            unSubscribeSwcKey();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "unSubscribeSwcKey during AlexaInstalled");
            try {
                registerHardKeys();
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "registerHardKeys during AlexaInstalled");
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog(PhoneServiceConstants.TAG, remoteException);
            }
            boolean isVrConnected = mBluetoothHeadsetManager.getVrStatus();
            if (mCallStateManager != null
                    && ((mCallStateManager.getNotifiedCallList() != null
                    && !mCallStateManager.getNotifiedCallList().isEmpty())
                    || isVrConnected)) {
                setCallStatusToExternalInputKey(mCallStateManager.getNotifiedCallList());
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mCallStateManager is null");
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Alexa not installed");
        }
    }

    /**
     * @brief Method to Unsubscribe swc keys.
     */
    private void unSubscribeSwcKey() {
        if (PhoneServiceUtilities.isDtOrHdccOrRuVariant(mContext)) {
            PhoneExternalInputKeyManager.getInstance(mContext).unSubscribeVrKey();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "unSubscribeVrKey if DtOrHdccOrRuVariant");
        } else if (PhoneServiceUtilities.isDtOrHdccVariant(mContext)
                || PhoneServiceUtilities.isDt25Variant(mContext)) {
            PhoneExternalInputKeyManager.getInstance(mContext).unSubscribePickUpKey();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "unSubscribePickUpKey if DtOrHdccVariant or Dt25Variant");
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Different CarLine");
        }
    }

    /**
     * @brief Method to check application for the given package exists or not.
     * @param packageName : package name.
     * @return true if package name exists else false.
     */
    private boolean isAppInstalled(String packageName) {
        boolean isAlexaAppInstalled;
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "isAppInstalled");
        try {
            PackageManager packageManager = mContext.getPackageManager();
            PackageInfo info = packageManager.getPackageInfo(packageName, PhoneServiceConstants.DEFAULT_VALUE);
            isAlexaAppInstalled = info != null;
        } catch (PackageManager.NameNotFoundException e) {
            isAlexaAppInstalled = false;
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "isAppInstalled value:" + isAlexaAppInstalled);
        return isAlexaAppInstalled;
    }

    /**
     * @brief Method to register app manager callback.
     */
    public void registerAppRestoreCallback() {
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "registerAppRestoreCallback");
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_REGISTER_APP_RESTORE_CALL_BACK);
        mAppRestoreManager = AppRestoreManager.getInstance();
        mAppRestoreManager.init(mContext, this);
        mAppRestoreManager.registerRestoreCallback();
    }

    /**
     * DeviceServiceEventListener call for device service callbacks
     */
    private class DeviceServiceEventListener extends IDeviceManagerCallbacks.Stub {
        /**
         * @brief Overridden function called when device paired status is changed
         * @param profile : bluetooth connectivity profile.
         * @param status : bluetooth connectivity status.
         */
        @Override
        public void bluetoothConnectivityStatus(int profile, int status) {
            // Do nothing
        }

        /**
         * @brief pairingStatus of bluetooth device
         * @param status : status of bluetooth connectivity.
         * @param deviceData : paired device data.
         */
        @Override
        public void pairingStatus(int status, DeviceData deviceData) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "pairingStatus log Status " + status);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "pairingStatus log before " + DEVICE_DATA
                    + deviceData);
            mCallStateManager.setPairingStatus(status, deviceData);
            TraceLog.exitLog();
        }

        /**
         * @brief pairRequest of SSP pairing
         * @param pairCode : pairCode of SSP pairing.
         * @param deviceData : paired device data.
         */
        @Override
        public void pairRequest(int pairCode, DeviceData deviceData) {
            // Do nothing
        }

        /**
         * @brief Overridden method received when device data status is changed.
         * @param deviceData : Instance of DeviceData.
         */
        @Override
        public void notifyDeviceDataStatusChanged(DeviceData deviceData) {
            TraceLog.entryLog();
            updateDeviceListMap(deviceData);
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to update the device list map with new device data.
         * @param deviceData : Instance of DeviceData.
         */
        private void updateDeviceListMap(@Nullable DeviceData deviceData) {
            TraceLog.entryLog();
            if (deviceData != null) {
                sLogerInstance.info(PhoneServiceLogIds.PS_PSM_NOTIFY_DEVICE_DATA_CHANGED_DEVICE_DATA,
                        deviceData.toString());
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, DEVICE_DATA
                        + deviceData);
                if (mPairedDeviceListMap != null) {
                    sLogerInstance.info(
                            PhoneServiceLogIds.PS_PSM_NOTIFY_DEVICE_DATA_CHANGED_DEVICE_MAP,
                            mPairedDeviceListMap.toString());
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            PAIRED_DEVICE_LISTMAP + mPairedDeviceListMap);
                    if (deviceData.getDeviceId() != null
                            && mPairedDeviceListMap.containsKey(deviceData.getDeviceId())) {
                        mPairedDeviceListMap.put(deviceData.getDeviceId(), deviceData);
                    }
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds
                            .PS_PSM_NOTIFY_DEVICE_DATA_CHANGED_DEVICE_MAP_NULL);
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                            NULL_PAIREDDEVICE_LISTMAP);
                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_NOTIFY_DEVICE_DATA_CHANGED_DEVICE_DATA_NULL);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deviceData is null");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Overridden function called when call audio state is changed.
         * @param deviceId : Contains the connected device Id.
         * @param state : Contains the audio state. If 0 Audio disconnected,
         *              1 Audio connecting, 2 Audio connected.
         * @throws RemoteException : AIDL Method throws RemoteException.
         */
        @Override
        public void notifyAudioStateChanged(String deviceId, int state) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Inside notifyAudioStateChanged");
            sLogerInstance.info(
                    PhoneServiceLogIds.PS_PSM_NOTIFY_AUDIO_STATE_CHANGE, state);
            mAudioState = state;
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "notifyAudioStateChanged mAudioState = " + mAudioState);
            mCallStateManager.audioStateChanged(deviceId, state);
            mCallStateManager.broadcastCallStatusChanged();
            List<CallData> callDataList = getCurrentCalls();
            setPhoneCallStatusToIsm(callDataList);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "After setPhoneCallStatusToIsm mAudioState = " + mAudioState);
            if (checkVehicleSupportToNotifyIpc(PhoneServiceConstants.IpcDataType.PRIVATE_CALL)) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "Vehicle BEV - inside notifyAudioStateChanged");
                if (state == PhoneServiceConstants.STATE_AUDIO_DISCONNECTED) {
                    //Send clear phone
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "clearPhone notifyAudioStateChanged mAudioState = " + mAudioState);
                    //COMMENTED TO AVOID CLEAR PHONE FOR R25 AS PER COMMENT IN CACDF-61250
                    //mIpcPhoneServiceManager. notifyClearPhone();
                } else if (state == PhoneServiceConstants.STATE_AUDIO_CONNECTED) {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "callStatus notifyAudioStateChanged mAudioState = " + mAudioState);
                    mIpcPhoneServiceManager.notifyIpcCallStatus(callDataList);
                } else {
                    //do nothing.
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "Do nothing notifyAudioStateChanged mAudioState = " + mAudioState);
                }
            } else {
                sLogerInstance.info(PhoneServiceLogIds.PS_PSM_NOTIFY_AUDIO_STATE_CHANGE,
                        "notifyAudioStateChanged - vehicle not BEV");
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "Vehicle not BEV - inside notifyAudioStateChanged");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Overridden function called when details of connected device is changed.
         * @param deviceDetails : Connected device details.
         */
        @Override
        public void notifyDeviceDetailsChange(DeviceData deviceDetails) {
            if (deviceDetails != null) {
                int agEventType = deviceDetails.getAgEventType();
                sLogerInstance.info(PhoneServiceLogIds.PS_PSM_NOTIFY_DEVICE_DETAILS_CHANGE_AG_EVENT_TYPE, agEventType);
                String deviceId = deviceDetails.getDeviceId();
                boolean isDeviceAlreadyInMap = isDeviceIdPresentInMap(deviceId);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "agEventType : " + agEventType);
                if ((agEventType == DeviceConstants.AgEventType.BATTERY_LEVEL_CHANGE
                        || agEventType == DeviceConstants.AgEventType.SIGNAL_STRENGTH_CHANGE)
                        && (mIpcPhoneServiceManager != null)) {
                    if (!isDeviceAlreadyInMap) {
                        //Do not send notification
                    } else {
                        notifyDeviceDetails(deviceId, deviceDetails, agEventType);
                    }
                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PSM_NDDC_DEVICE_DETAILS_NULL);
            }
        }

        /**
         * @brief Check whether deviceId present in mConnectedDeviceListMap
         * @param deviceId : Device id
         * @return boolean : True if present and false if not present
         */
        private boolean isDeviceIdPresentInMap(String deviceId) {
            TraceLog.entryLog();
            boolean isDeviceAlreadyInMap = false;
            if (deviceId != null) {
                //Check whether the deviceId is present in the mConnectedDeviceListMap
                //We send Device details only if the deviceId is present in hashmap
                //and hfp of that device is connected
                //The mConnectedDeviceListMap used to map Connected phone id of each device for IPC use only
                if (mDeviceServiceMediaEventListener != null
                        && mDeviceServiceMediaEventListener.isDeviceIdPresentInMap(deviceId)
                        && mDeviceServiceMediaEventListener.isHfpConnected(deviceId)) {
                    isDeviceAlreadyInMap = true;
                } else {
                    isDeviceAlreadyInMap = false;
                }
            } else {
                //Do nothing
            }
            TraceLog.exitLog();
            return isDeviceAlreadyInMap;
        }

        /**
         * @brief Notify device details
         * @param deviceId : Device id
         * @param deviceDetails : Device details
         * @param agEventType : Type of change event
         */
        private void notifyDeviceDetails(String deviceId, DeviceData deviceDetails, int agEventType) {
            TraceLog.entryLog();
            if (mIpcPhoneServiceManager != null) {
                //Send device details as phone is already connected
                //Check whether the DeviceData is same as previously sent DeviceData
                if (!isDeviceDetailsRepeated(deviceDetails)) {
                    mIpcPhoneServiceManager.notifyIpcDeviceDetailsStatusChange(deviceId);
                } else {
                    //DeviceData same as last notification
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_DEVICE_DETAILS_REPEAT_NOTIFICATION,
                            agEventType);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "PHONE_SERVICE_DEVICE_DETAILS_REPEAT_NOTIFICATION");
                }
            } else {
                //Do nothing
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Overridden method is invoked when paired device list is changed,
         */
        @Override
        public void notifyPairedDeviceListChanged() {
            TraceLog.entryLog();
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_NOTIFY_PAIRED_DEVICE_LIST_CHANGED);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "notifyPairedDeviceListChanged");
            getPairedListFromService();
            updateConnectionMapBasedPairedDevices();
            TraceLog.exitLog();
        }

        /**
         * @brief Method is used to get paired device list from device manager service.
         */
        private void getPairedListFromService() {
            TraceLog.entryLog();
            try {
                if (mDeviceService != null) {
                    mPairedDeviceListMap = mDeviceService.getAllDeviceList();
                    if (mPairedDeviceListMap != null) {
                        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_NOTIFY_PAIRED_DEVICE_CHANGED_DEVICE_MAP,
                                mPairedDeviceListMap.toString());
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, PAIRED_DEVICE_LISTMAP
                                + mPairedDeviceListMap);
                    } else {
                        sLogerInstance.warn(PhoneServiceLogIds
                                .PS_PSM_NOTIFY_PAIRED_DEVICE_CHANGED_DEVICE_MAP_NULL);
                        TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                                NULL_PAIREDDEVICE_LISTMAP);
                    }
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds
                                    .PS_PSM_NOTIFY_PAIRED_DEVICE_CHANGED_DEVICE_SERVICE_NULL,
                            DEVICESERVICE_NULL);
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                            DEVICESERVICE_NULL);
                }
            } catch (RemoteException exception) {
                sLogerInstance.warn(PhoneServiceLogIds
                                .PS_PSM_NOTIFY_PAIRED_DEVICE_CHANGED_DEVICE_SERVICE_REMOTE_EXCEPTION,
                        exception.getMessage());
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief notifySortedDeviceListChanged to HMI.
         * @param: List - List with DeviceId.
         */
        @Override
        public void notifySortedDeviceListChanged(List<String> allDeviceList) {
            // Do nothing
        }

        /**
         * @brief Method for notifying Active Phone change.
         * @param deviceId : Contains the connected device Id.
         */
        @Override
        public void notifyActivePhoneChanged(String deviceId) {
            TraceLog.entryLog();
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_MANAGER_ACTIVE_PHONE_CHANGE_RECEIVED, deviceId);
            if (deviceId != null && !deviceId.isEmpty()) {
                //CACDF-114844:Update active phone even if the device is not present in map
                mActivePhone = deviceId;
                sLogerInstance.info(PhoneServiceLogIds
                        .PHONE_SERVICE_MANAGER_ACTIVE_PHONE_CHANGED, mActivePhone);
                if (mDeviceServiceMediaEventListener != null
                        && mDeviceServiceMediaEventListener.isDeviceIdPresentInMap(deviceId)) {
                    if (mIpcPhoneServiceManager != null) {
                        // CACDF-133174 : For Tipo, phone service need to notify
                        // 'Phone Ready' info code when active phone changed
                        if (checkVehicleSupportToNotifyIpc(
                                PhoneServiceConstants.IpcDataType.DEVICE_DATA_TIPO)) {
                            mIpcPhoneServiceManager.notifyIpcPhoneConnectionStatus(BluetoothProfile.STATE_CONNECTED,
                                    deviceId);
                        } else {
                            mIpcPhoneServiceManager.notifyIpcDeviceDetailsStatusChange(deviceId);
                        }
                    }
                    // CACDF-133174 : Notify recent list and favorite list when active phone changed
                    notifyIpcFullListLastCallDetails(deviceId);
                    notifyIpcDownloadedFavoriteDetails(deviceId);
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Notify favorite device list change to HMI
         * @param favouriteList : Represents list with favorite device ids.
         */
        @Override
        public void notifyFavoriteDeviceListChanged(List<String> favouriteList) {
            TraceLog.entryLog();
            if (mIpcLastAvailableFavorite != null) {
                int size = favouriteList.size();
                int previousSize = mIpcLastAvailableFavorite.size();
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_NOTIFY_FAVORITE_LIST_SIZE, size);
                TraceLog.log(PhoneServiceConstants.TAG, "Favorite device list size : " + size);
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_NOTIFY_FAVORITE_LIST_PREVIOUS_SIZE, previousSize);
                TraceLog.log(PhoneServiceConstants.TAG, "Previous Favorite device list size : " + previousSize);
                if (mIpcPhoneServiceManager != null) {
                    String changedFavoriteDevice = null;
                    //Conmpare the favouriteList with mIpcLastAvailableFavorite and decide add/remove favorite
                    switch (size) {
                        case PhoneServiceConstants.COUNT_ZERO:
                            //Only remove favorite possible in this case
                            if (previousSize > LIST_SIZE_ZERO) {
                                changedFavoriteDevice = mIpcLastAvailableFavorite.get(CONSTANT_VALUE_ZERO);
                            }
                            break;
                        case PhoneServiceConstants.COUNT_ONE:
                            //Both add and remove favorite possible in this case
                            if (previousSize == PhoneServiceConstants.COUNT_ZERO) {
                                //Favourite added
                                changedFavoriteDevice = favouriteList.get(CONSTANT_VALUE_ZERO);
                            } else if (previousSize == PhoneServiceConstants.COUNT_TWO) {
                                //Favourite removed
                                String lastAvailableZeroIndexItem = mIpcLastAvailableFavorite.get(CONSTANT_VALUE_ZERO);
                                String lastAvailableOneIndexItem = mIpcLastAvailableFavorite.get(CONSTANT_VALUE_ONE);
                                if (!favouriteList.contains(lastAvailableZeroIndexItem)) {
                                    //Removed item position in list 0
                                    changedFavoriteDevice = lastAvailableZeroIndexItem;
                                } else if (!favouriteList.contains(lastAvailableOneIndexItem)) {
                                    //Removed item position in list 1
                                    changedFavoriteDevice = lastAvailableOneIndexItem;
                                } else {
                                    //Do nothing
                                }
                            } else if (previousSize == PhoneServiceConstants.COUNT_ONE) {
                                //Replaced favorite1 with new device
                                //Removed device id has to be notified.
                                //Added device will be notified automatically since active phone changed
                                changedFavoriteDevice = mIpcLastAvailableFavorite.get(CONSTANT_VALUE_ZERO);
                            } else {
                                //Do nothing
                            }
                            break;
                        case PhoneServiceConstants.COUNT_TWO:
                            //Only add to favorite possible in this case
                            if (previousSize > CONSTANT_VALUE_ZERO) {
                                String favouriteZeroIndexItem = favouriteList.get(CONSTANT_VALUE_ZERO);
                                String favouriteOneIndexItem = favouriteList.get(CONSTANT_VALUE_ONE);
                                if (!mIpcLastAvailableFavorite.contains(favouriteZeroIndexItem)) {
                                    //Zeroth item in favouiteList is the added favourite device
                                    changedFavoriteDevice = favouriteZeroIndexItem;
                                } else if (!mIpcLastAvailableFavorite.contains(favouriteOneIndexItem)) {
                                    //Item in index 1 of favouiteList is the added favourite device
                                    changedFavoriteDevice = favouriteOneIndexItem;
                                } else {
                                    //Do nothing
                                }
                            }
                            break;
                        default:
                            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_NOTIFY_FAVORITE_LIST_INVALID_SIZE);
                            TraceLog.log(PhoneServiceConstants.TAG, "Favorite device list size invalid");
                            break;
                    }
                    mIpcLastAvailableFavorite.clear();
                    if (!favouriteList.isEmpty()) {
                        mIpcLastAvailableFavorite.addAll(favouriteList);
                    }
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_NOTIFY_FAVORITE_LIST_ADDED_OR_REMOVED, size);
                    TraceLog.log(PhoneServiceConstants.TAG, "Favorite device list changedFavoriteDevice : "
                            + changedFavoriteDevice);
                    if (changedFavoriteDevice != null && mDeviceServiceMediaEventListener != null
                            && mDeviceServiceMediaEventListener.isDeviceIdPresentInMap(changedFavoriteDevice)) {
                        mIpcPhoneServiceManager.notifyIpcDeviceDetailsStatusChange(changedFavoriteDevice);
                    }
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds.PSM_NFDLC_MIPC_PHN_SRVC_MNGR_NULL);
                }
            } else {
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_NOTIFY_FAVORITE_LIST_IS_NULL);
                TraceLog.log(PhoneServiceConstants.TAG, "Favorite list is null");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method for notify USB device is attached.
         * @param deviceData : Device information
         * @throws RemoteException : To catch RemoteException.
         */
        @Override
        public void notifyUsbDeviceAttached(DeviceData deviceData) throws RemoteException {
            // Do nothing
        }

        /**
         * @brief Method for notify USB device is detached.
         * @param deviceData : Device information.
         * @throws RemoteException : To catch RemoteException.
         */
        @Override
        public void notifyUsbDeviceDetached(DeviceData deviceData) throws RemoteException {
            // Do nothing
        }

        /**
         * @brief Method for notifying supporting profiles changed.
         * @param deviceDetails : Supported device details
         * @throws RemoteException : To catch RemoteException.
         */
        @Override
        public void notifySupportedProfilesChanged(DeviceData deviceDetails) throws
                RemoteException {
            // Do nothing
        }

        /**
         * @brief This method will be notified if max count reached device is
         *        deleted from the service.
         * @param deviceId : The deleted device id
         * @param isLeastUsedDevice : True if deleted device is least used device otherwise false.
         * @param deviceData : The deleted device data
         */
        @Override
        public void notifyDeviceDeletion(String deviceId, boolean isLeastUsedDevice, DeviceData deviceData)
                throws RemoteException {
            TraceLog.entryLog();

            mCallStateManager.notifyDeviceDeletion(deviceId);
            //Fetching shortcut ids
            //remove shortcuts when a device is deleted
            removeShortcutsOnContactsDelete(deviceId);
            mContactsManager.deleteContactsData(deviceId);
            //CACDF-2140- delete phoneBook data from the DB
            mPhoneDbHandler.deletePhoneData(deviceId);
            TraceLog.exitLog();
        }


        /**
         * @brief Method will trigger when new nearby device is found
         * @param foundDeviceList : DeviceData list with all nearby devices
         */
        @Override
        public void notifyBluetoothDeviceFound(List<DeviceData> foundDeviceList) throws RemoteException {
            TraceLog.entryLog();
            // Do nothing
            TraceLog.exitLog();
        }

        /**
         * @brief Method will trigger when nearby device discovery finished
         * @param foundDeviceList : DeviceData list with all nearby devices
         */
        @Override
        public void notifyBluetoothDiscoveryFinished(List<DeviceData> foundDeviceList) throws RemoteException {
            // Do nothing

        }

        /**
         * @brief Method will notify the contact sizes
         * @param deviceId - device id
         * @param path - path of contact
         * @param size - size of contact
         */
        @Override
        public void notifyDownloadPhoneBookSize(String deviceId, String path, int size) throws RemoteException {
            TraceLog.entryLog();
            sLogerInstance.info(PhoneServiceLogIds.PS_PSC_NOTIFY_PB_SIZE_PATH,
                    " Device id: " + deviceId + " Path: " + path + " Size: " + size);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " Device id " + deviceId
                    + " Path " + path + " Size " + size);
            mContactsManager.notifyDownloadPhoneBookSize(deviceId, path, size);
            TraceLog.exitLog();
        }

        /**
         * @brief Method used for notifying download state change.
         * @param deviceId : Represents the device id.
         * @param downloadState : Represents the download state.
         */
        @Override
        public void notifyDownloadStateChanged(String deviceId, int downloadState) {
            TraceLog.entryLog();
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_DOWNLOAD_STATE, downloadState,
                    "downloadState_" + downloadState);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "downloadState_" + downloadState);
            switch (downloadState) {
                case DeviceConstants.PbapDownloadState.PH_BOOK_DOWNLOAD_START:
                case DeviceConstants.PbapDownloadState.PH_BOOK_DOWNLOAD_END:
                    mContactsManager.notifyDownloadStateChanged(deviceId, downloadState);
                    break;

                case DeviceConstants.PbapDownloadState.MISSED_CALL_DOWNLOAD_START:
                case DeviceConstants.PbapDownloadState.MISSED_CALL_DOWNLOAD_END:
                case DeviceConstants.PbapDownloadState.INCOMING_CALL_DOWNLOAD_START:
                case DeviceConstants.PbapDownloadState.INCOMING_CALL_DOWNLOAD_END:
                case DeviceConstants.PbapDownloadState.OUTGOING_CALL_DOWNLOAD_START:
                case DeviceConstants.PbapDownloadState.OUTGOING_CALL_DOWNLOAD_END:
                    mRecentsManager.notifyDownloadStateChanged(deviceId, downloadState);
                    break;

                default:
                    sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_INVALID_DOWNLOAD_STATE, downloadState,
                            "PhoneServiceManager invalid downloadState" + downloadState);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "invalid downloadState" + downloadState);
                    break;
            }


            TraceLog.exitLog();
        }

        /**
         * @brief Function to notify Bluetooth device capabilities changed
         * @param deviceId : Device Address as String
         */
        @Override
        public void notifyBtDeviceCapabilitiesChanged(String deviceId) throws RemoteException {
            // Do nothing
        }

        /**
         * @brief Function to notify "Add Device" button state to HMI
         * @param enableStatus : If button state is true then enable "Add device" button otherwise disable.
         */
        @Override
        public void notifyAddDeviceButtonStateChanged(boolean enableStatus) throws RemoteException {
            TraceLog.entryLog();
            // Do nothing
            TraceLog.exitLog();
        }

        /**
         * @brief Function to notify application stop status to HMI
         * @param stopStatus : Represents the application stop status.
         */
        @Override
        public void notifyOnAppStopStatus(boolean stopStatus) throws RemoteException {
            // Do nothing
        }

        /**
         * @brief Method used to notify when phone number is received
         * @param deviceId : Id of device
         * @param phoneNumber : phone number of device
         */
        @Override
        public void notifyDevicePhoneNumber(String deviceId, String phoneNumber) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    DEVICE_ID + deviceId + " phoneNumber : " + phoneNumber);
            sLogerInstance.info(PhoneServiceLogIds
                    .PSM_NOTIFY_DEVICE_PHONENUMBER_DEVICEID, deviceId);
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                    .PSM_NOTIFY_DEVICE_PHONENUMBER, phoneNumber, Log.INFO);
            String phoneNumberFormatted = formatPhoneNumber(phoneNumber);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " phoneNumber : " + phoneNumberFormatted);
            PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds
                    .PSM_NOTIFY_DEVICE_PHONENUMBER_FORMATTED, phoneNumberFormatted, Log.INFO);
            mHashMapNumber.put(deviceId, phoneNumberFormatted);
            TraceLog.exitLog();
        }

        /**
         * @brief Method used notify HMI when projection screen showing
         * @param isShowing : true if projection screen is in foreground
         * @throws RemoteException : Exception
         */
        @Override
        public void notifyProjectionScreenShowing(boolean isShowing) throws RemoteException {
            // Do nothing
        }

        /**
         * @brief Method to notify siri eyes free modr to hmi
         * @param isIphoneOrAndroid : true if device is iPhoneOrAndroid.
         * @throws RemoteException :Exception
         */
        @Override
        public void notifySiriStatusChange(boolean isIphoneOrAndroid) throws RemoteException {
            // Do nothing
        }

        /**
         * @brief Method to notify the package name of Top activity
         * @param packageName : package name of top activity
         * @throws RemoteException :Exception
         */
        @Override
        public void notifyPackageNameOnTopActivityChange(String packageName) throws RemoteException {
            TraceLog.entryLog();
            if (packageName != null) {
                mLastActivePackageName = packageName;
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " Last active package name : "
                        + mLastActivePackageName);
                sLogerInstance.info(PhoneServiceLogIds
                        .PSM_NOTIFY_LAST_ACTIVE_PACKAGE_NAME, mLastActivePackageName);
            } else {
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, " package is null.. ");
                sLogerInstance.warn(PhoneServiceLogIds.PSM_PACKAGE_NAME_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to notify when the carlife connecting screen showing.
         * @param isShowing : true if carlife connecting screen is in foreground
         * @throws RemoteException :Exception
         */
        @Override
        public void notifyCarLifeConnectingScreenShowing(boolean isShowing) throws RemoteException {
            // Do nothing
        }

        /**
         * @brief Method to notify is call active or not
         * @throws RemoteException :Exception
         */
        @Override
        public void notifyActiveCallInProgress() throws RemoteException {
            TraceLog.entryLog();
            if (mCallStateManager != null) {
                mCallStateManager.holdActiveCallIfAvailable();
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_NOTIFY_ACTIVE_CALL_IN_PROGRESS_CALLSTATE_MGR_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to notify bond state changed as Bond bonded
         * @param deviceId : Device Id of bond bonded device
         * @throws RemoteException : Exception
         */
        @Override
        public void notifyBondBondedToHmi(String deviceId) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "notifyBondBondedToService deviceId :"
                    + deviceId);
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_NOTIFY_BOND_BONDED_TO_SERVICE_DEVICEID, deviceId);
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to notify HU Name
         * @param huName : represents the HU Name
         * @throws RemoteException : Exception
         */
        @Override
        public void notifyHeadUnitName(String huName) throws RemoteException {
            // Do nothing
        }

        /**
         * @brief Function used to notify Menubar icon highlight package name
         * @param packageName : indicates the package name
         * @throws RemoteException : Exception
         */
        @Override
        public void notifyMenuBarHighlight(String packageName) throws RemoteException {
            // Do nothing
        }

        /**
         * @brief Function used to set Global DND status upon per device dnd changes
         * @throws RemoteException : Exception
         */
        @Override
        public void notifyGlobalDndUponPerDeviceChange() throws RemoteException {
            // Do nothing
        }
    }

    /**
     * @brief Method to store dial call status
     * @return boolean : true dial call available
     */
    public boolean isDialCallAvailable() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "PSM isDialCallAvailable " + mIsDialCallAvailable);
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_DIAL_AVAILABILITY, mIsDialCallAvailable);
        TraceLog.exitLog();
        return mIsDialCallAvailable;
    }

    /**
     * @brief Method to store dial call status
     * @return boolean : true dial call available
     */
    public boolean isCallAvailable() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "PSM isDialCallAvailable " + mIsCallActive);
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_DIAL_AVAILABILITY, mIsCallActive);
        TraceLog.exitLog();
        return mIsCallActive;
    }


    /**
     * @brief Method to check Proxi Navi Presence Enabled
     * @return boolean : true if proxy navi presence
     */
    public boolean isProxiNaviPresenceEnabled() {
        TraceLog.entryLog();
        boolean isProxiNaviStatus = false;
        if (mPhoneFeatureSetServiceManager != null) {
            isProxiNaviStatus = mPhoneFeatureSetServiceManager.isProxiNaviPresenceEnabled();
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "mPhoneFeatureSetServiceManager null");
            sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_PHONE_FEATURE_SET_SERVICE_MANAGER_NULL);
        }
        TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                " PSM isProxiNaviStatus : " + isProxiNaviStatus);
        sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_IS_PROXY_NAVI_PRESENCE_ENABLED, isProxiNaviStatus);
        TraceLog.exitLog();
        mPhoneExternalInputKeyManager.setProxiNaviPresenceEnabled(isProxiNaviStatus);
        return isProxiNaviStatus;
    }

    /**
     * @brief Method to set call status to register hard keys
     * @param callDataList : list of active calls
     */
    private void setCallStatusToExternalInputKey(List<CallData> callDataList) {
        TraceLog.entryLog();
        mIsCallActive = false;
        boolean isIncomingCallAvailable = false;
        mIsDialCallAvailable = false;
        boolean vrStatus = mBluetoothHeadsetManager.getVrStatus();
        isProxiNaviPresenceEnabled();
        if (callDataList.size() > PhoneServiceConstants.COUNT_ZERO) {
            for (CallData callData : callDataList) {
                if (callData.getCallStatus() != CallData.CALL_STATE_TERMINATED) {
                    mIsCallActive = true;
                }
                if (callData.getCallStatus() == CallData.CALL_STATE_INCOMING) {
                    isIncomingCallAvailable = true;
                }
                if (callData.getCallStatus() == CallData.CALL_STATE_DIALING) {
                    mIsDialCallAvailable = true;
                    break;
                }
            }
        }

        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PSM VR status:"
                + vrStatus);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "PSM setCallStatusToExternalInputKey call active status:" + mIsCallActive);
        sLogerInstance.info(PhoneServiceLogIds.PSM_SET_CALL_STATUS_TO_EIKM_CALL_ACTIVE_STATUS, mIsCallActive);

        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "PSM setCallStatusToExternalInputKey call incoming status:" + isIncomingCallAvailable);
        sLogerInstance.info(PhoneServiceLogIds.PSM_SET_CALL_STATUS_TO_EIKM_CALL_INCOMING_STATUS,
                isIncomingCallAvailable);
        if (mBluetoothHeadsetManager != null) {
            boolean isVrConnected = mBluetoothHeadsetManager.getVrStatus();
            mBluetoothHeadsetManager.setCallActive(mIsCallActive);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PSM VR status:"
                    + isVrConnected);
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_VR_CONNECTION_STATUS, isVrConnected);
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_ACTIVE_CALL_STATUS, mIsCallActive);
            mPhoneExternalInputKeyManager.setCallVrActiveStatus(mIsCallActive || isVrConnected);
            // CACDF-102562 fix for preset up can be performed during VR
            if (mIsCallActive || isVrConnected) {
                mPhoneExternalInputKeyManager.registerMediaHardKeyInputs();
                mPhoneExternalInputKeyManager.subscribeMediaSwcKeys();
                mPhoneExternalInputKeyManager.registerTuneKnobScroll(PhoneServiceConstants.TUNE_KNOB_CALL_PRIORITY);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PSM subscribeMediaSwcKeys");
                sLogerInstance.info(PhoneServiceLogIds.PS_PSM_SUBSCRIBE_MEDIA_SWC_KEY);
            } else {
                mPhoneExternalInputKeyManager.unregisterMediaHardKeyInputs();
                mPhoneExternalInputKeyManager.unsubscribeMediaSwcKeys();
                mPhoneExternalInputKeyManager.unregisterTuneKnobScroll(PhoneServiceConstants.TUNE_KNOB_CALL_PRIORITY);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PSM unsubscribeMediaSwcKeys");
                sLogerInstance.info(PhoneServiceLogIds.PS_PSM_UNSUBSCRIBE_MEDIA_SWC_KEY);
            }
        }
        /*
        If vehicle model is WL or MX if incoming call available ,
        we have to subscribe answer key with a priority of 120.
        Else we have to subscribe with a priority of 100.
         */
        // CACSS-12329:DT/HDCC Subscribe phone answer here
        //CACAQ-21444- Alexa installed needs to sub at 120
        /*CACSS-16723: Hybrid button for DT25 in Gen5*/
        if ((notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.WL)
                || (PhoneServiceUtilities.isDtOrHdccVariant(mContext)
                || PhoneServiceUtilities.isDt25Variant(mContext)))
                && !(PhoneServiceUtilities.isDtOrHdccHybridAlexaVariant(mContext)
                || PhoneServiceUtilities.isDt25AlexaVariant(mContext))) {
            if (isIncomingCallAvailable) {
                mPhoneExternalInputKeyManager.unsubscribeKey(EKey.PHONE_ANSWER);
                mPhoneExternalInputKeyManager.subscribeKey(EKey.PHONE_ANSWER,
                        PhoneServiceConstants.PRIORITY_WHEN_CALL_INCOMING);
            } else {
                mPhoneExternalInputKeyManager.unsubscribeKey(EKey.PHONE_ANSWER);
                mPhoneExternalInputKeyManager.subscribeKey(EKey.PHONE_ANSWER,
                        PhoneServiceConstants.PRIORITY_WHEN_BT_CONNECTED);
            }
        }

        //if vehicle is DUV or Compass with Navi then subscribe VR for incoming call
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "EIKM subscribe Dialing or vr disconnect"
                + mIsDialCallAvailable + vrStatus);
        String param = "isDialingCallAvailable " + mIsDialCallAvailable + "vrStatus "
                + vrStatus;
        sLogerInstance.info(PhoneServiceLogIds.PSM_SET_CALL_STATUS_TO_EIKM_DIAL_VR_STATUS,
                param);
        if ((notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DUV))
                || (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RENEGADE_MCA))
                || (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.COMPASS)
                && mPhoneExternalInputKeyManager.isProxiNaviPresenceEnabled())
                || (PhoneServiceUtilities.isDtOrHdccOrRuAlexaVariant(mContext))) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "PSM setCallStatusToExternalInputKey DUV :" + isIncomingCallAvailable);
            sLogerInstance.info(PhoneServiceLogIds.PSM_SET_CALL_STATUS_TO_EIKM_INCOMING_STATUS_DUV_DT_HDCC_RU_ALEXA,
                    isIncomingCallAvailable);
            if (isIncomingCallAvailable) {
                //VR subscription while incoming call
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "EIKM subscribe incoming DUV/DT/HDCC/RU :");
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "PSM_setCallStatusToExternalInputKey_subscribeSharedKey_vr_callIncoming");
                mPhoneExternalInputKeyManager.subscribeSharedKey(PhoneServiceConstants.KEY_TYPE_VR,
                        PhoneServiceConstants.PRIORITY_WHEN_CALL_INCOMING);
            } else if (mIsDialCallAvailable || vrStatus) {
                //VR subscription while dial or VR connected
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "EIKM dial or vr available :");
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "PSM_setCallStatusToExternalInputKey_subscribeSharedKey_vr_vrKeyPressed");
                mPhoneExternalInputKeyManager.subscribeSharedKey(PhoneServiceConstants.KEY_TYPE_VR,
                        PhoneServiceConstants.PRIORITY_WHEN_VR_KEY_PRESSED);
            } else if (PhoneServiceUtilities.isDtOrHdccOrRuAlexaVariant(mContext)
                    && mIsCallActive) {
                //VR subscription while call active or VR connected
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "EIKM call active or vr available :");
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "PSM_setCallStatusToExternalInputKey_subscribeSharedKey_tel_callActive");
                mPhoneExternalInputKeyManager.subscribeSharedKey(PhoneServiceConstants.KEY_TYPE_VR,
                        PhoneServiceConstants.PRIORITY_WHEN_VR_KEY_PRESSED);
            } else {
                //VR subscription when device connected
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "EIKM subscribe BT DUV/DT/HDCC/RU :");
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "PSM_setCallStatusToExternalInputKey_subscribeSharedKey_vr_hybridKeyDefault");
                mPhoneExternalInputKeyManager.subscribeSharedKey(PhoneServiceConstants.KEY_TYPE_VR,
                        PhoneServiceConstants.PRIORITY_FOR_HYBRID_KEY_DEFAULT);
            }
        } else if ((PhoneServiceUtilities.isDtOrHdccHybridAlexaVariant(mContext))
                || (PhoneServiceUtilities.isDt25AlexaVariant(mContext))) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "PSM setCallStatusToExternalInputKey DUV :" + isIncomingCallAvailable);
            sLogerInstance.info(PhoneServiceLogIds.PSM_SET_CALL_STATUS_TO_EIKM_INCOMING_STATUS_DT_HDCC_RU_HYBRID_ALEXA,
                    isIncomingCallAvailable);
            if (isIncomingCallAvailable) {
                //Voice/off-hook subscription while incoming call
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "EIKM subscribe incoming DT/HDCC/RU hybrid alexa :");
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "PSM_setCallStatusToExternalInputKey_subscribeSharedKey_tel_callIncoming");
                mPhoneExternalInputKeyManager.subscribeSharedKey(PhoneServiceConstants.KEY_TYPE_TEL,
                        PhoneServiceConstants.PRIORITY_WHEN_CALL_INCOMING);
            } else if (mIsCallActive || vrStatus) {
                //Voice/off-hook subscription while call active or VR connected
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "EIKM call or vr available :");
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "PSM_setCallStatusToExternalInputKey_subscribeSharedKey_tel_callActive");
                mPhoneExternalInputKeyManager.subscribeSharedKey(PhoneServiceConstants.KEY_TYPE_TEL,
                        PhoneServiceConstants.PRIORITY_WHEN_CALL_ACTIVE);
            } else {
                //Voice/off-hook subscription when device connected
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "EIKM subscribe BT DT/HDCC/RU hybrid alexa :");
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "PSM_setCallStatusToExternalInputKey_subscribeSharedKey_tel_hybridKeyDefault");
                mPhoneExternalInputKeyManager.subscribeSharedKey(PhoneServiceConstants.KEY_TYPE_TEL,
                        PhoneServiceConstants.PRIORITY_FOR_HYBRID_KEY_DEFAULT);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Different CarLine");
        }
        if ((notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.COMPASS)
                && !mPhoneExternalInputKeyManager.isProxiNaviPresenceEnabled())) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "PSM setCallStatusToExternalInputKey COMPASS :" + isIncomingCallAvailable);
            sLogerInstance.info(PhoneServiceLogIds.PSM_SET_CALL_STATUS_TO_EIKM_INCOMING_STATUS_COMPASS,
                    isIncomingCallAvailable);
            if (isIncomingCallAvailable) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "PSM setCallStatusToExternalInputKey COMPASS VR subscription incoming");
                sLogerInstance.info(PhoneServiceLogIds
                        .PSM_SET_CALL_STATUS_TO_EIKM_CALL_COMPASS_VR_SUBSCRIPTION_INCOMING);
                mPhoneExternalInputKeyManager
                        .mPhoneHardkeySubscribeManager.subscribe(PhoneServiceConstants.KEY_TYPE_VR,
                        PhoneServiceConstants.PRIORITY_WHEN_CALL_INCOMING);
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "PSM setCallStatusToExternalInputKey COMPASS VR subscription BT");
                sLogerInstance.info(PhoneServiceLogIds
                        .PSM_SET_CALL_STATUS_TO_EIKM_CALL_COMPASS_BT_SUBSCRIPTION_BT);
                mPhoneExternalInputKeyManager
                        .mPhoneHardkeySubscribeManager.subscribe(PhoneServiceConstants.KEY_TYPE_VR,
                        PhoneServiceConstants.PRIORITY_WHEN_BT_CONNECTED);

            }
        }
        TraceLog.exitLog();
    }

    /*
     * DeviceServiceMediaEventListener call for device Media service callbacks
     */
    private class DeviceServiceMediaEventListener extends IDeviceManagerMediaCallbacks.Stub {

        /**
         * @brief Notify Profile status changed
         * @param profileType : Integer - profile type
         * @param deviceId : device id of the changed device
         * @param profileStatus : Integer - profile status value
         * @throws RemoteException : AIDL Method throws RemoteException.
         */
        @Override
        public void notifyProfileStatusChanged(String deviceId, int profileType,
                                               int profileStatus) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "notifyProfileStatusChanged profileType : " + profileType
                            + " profileStatus : " + profileStatus
                            + " deviceId : " + deviceId);
            sLogerInstance.info(PhoneServiceLogIds
                    .PSM_NOTIFY_PROFILE_STATUS_CHANGED_DEVICE_ID, deviceId);
            sLogerInstance.info(PhoneServiceLogIds.PSM_NOTIFY_PROFILE_STATUS_CHANGED_PROFIL_TYPE,
                    new Integer[]{profileType, profileStatus});
            switch (profileType) {
                case PhoneServiceConstants.ProfileType.KEY_HFP_PROFILE:
                    //CACDF-132377-Fix for not request registerHardKeys if vehicle is DUV or Renegade compass etc
                    if (!(notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DUV)
                            || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RENEGADE_MCA)
                            || (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.COMPASS)
                            && mPhoneExternalInputKeyManager.isProxiNaviPresenceEnabled())
                            || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RENEGADE)
                            || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.TORO_MCA)
                            || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.ARGOX))) {
                        //CACDF-170913: Pick-Up/VR key unsubscribed when device disconnect received
                        if (PhoneServiceUtilities.isDt25AlexaVariant(mContext)
                                || PhoneServiceUtilities.isDtOrHdccHybridAlexaVariant(mContext)
                                || PhoneServiceUtilities.isDtOrHdccOrRuAlexaVariant(mContext)) {
                            boolean isAnyDeviceConnected = !(getConnectedDeviceList(PhoneServiceConstants.HFP_PROFILE).isEmpty());
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                    "Last connected device status : " + mLastDeviceConnectedStatus
                                            + " isAnyDeviceConnected : " + isAnyDeviceConnected);
                            sLogerInstance.info(PhoneServiceLogIds
                                    .PSM_NOTIFY_PROFILE_STATUS_LAST_DEVICE_CONNECTION_STATUS, mLastDeviceConnectedStatus);
                            sLogerInstance.info(PhoneServiceLogIds
                                    .PSM_NOTIFY_PROFILE_STATUS_IS_ANY_DEVICE_CONNECTED, isAnyDeviceConnected);
                            if (mLastDeviceConnectedStatus != isAnyDeviceConnected) {
                                registerHardKeys();
                            } else {
                             //do nothing
                            }
                            mLastDeviceConnectedStatus = isAnyDeviceConnected;
                        } else {
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                    "registerHardKeys not request for DUV COMPASS Navi VR subscribe");
                            registerHardKeys();
                            sLogerInstance.info(PhoneServiceLogIds.PS_NOT_REQUEST_REGISTER_HARD_KEY_DUV_VR_SUBSCRIBE);
                        }
                    } else {
                        //duv models covered in Wake up or projection active cases.
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "Vehicle DUV Renegade Compass Torr MCA Argox");
                        sLogerInstance.info(PhoneServiceLogIds.PS_VEHICLE_IS_DUV_RENEGADE_COMPASS_TORO_ARGOX);
                    }
                    mCallStateManager.connectionStateChanged(deviceId, profileStatus);
                    boolean isHfpPresentInConnectedMap = isHfpConnected(deviceId);
                    updateConnectedDeviceMap(deviceId, profileStatus, profileType);
                    clearPhoneNumberOnDisconnection(deviceId, profileStatus);
                    if (profileStatus == BluetoothProfile.STATE_CONNECTED) {
                        //CACWF-303(CACSS-12960): To log product enable status on hfp connect.
                        sLogerInstance.info(PhoneServiceLogIds.PS_GET_PRODUCT_ENABLED_STATUS_PSM_PROF_STATUS_CHANGE,
                                PhoneServiceUtilities.getProductEnabledStatus());
                        if (!isHfpPresentInConnectedMap) {
                            //If state is connected and deviceid was not present in the map before this event
                            //If deviceid was already present, it is a repeated notification. So do not send
                            notifyConnectionStatusToIpc(PhoneServiceConstants.ProfileType.KEY_HFP_PROFILE,
                                    profileStatus, deviceId);
                        }
                    } else if (profileStatus == BluetoothProfile.STATE_DISCONNECTED) {
                        if (isHfpPresentInConnectedMap) {
                            //CACDF-96117 - Notified phone disconnected for wrong device
                            //To ensure disconnected phone was connected to HU
                            notifyConnectionStatusToIpc(PhoneServiceConstants.ProfileType.KEY_HFP_PROFILE,
                                    profileStatus, deviceId);
                        }
                        //CACDF-156753 : Fix for carplay call not displayed in widget
                        if (isCarPlayProjectionActive() && mDeviceMirroringServiceManager != null) {
                            mDeviceMirroringServiceManager.notifyCpCall();
                        } else {
                            sLogerInstance.warn(PhoneServiceLogIds.PS_CARPLAY_NOT_ACTIVE_OR_DMS_NULL);
                        }
                    } else {
                        //Do nothing
                    }
                    break;

                case PhoneServiceConstants.ProfileType.KEY_PBAP_PROFILE:
                    mContactsManager.notifyPbapProfileStatusChanged(deviceId, profileStatus);
                    mRecentsManager.notifyPbapProfileStatusChanged(deviceId, profileStatus);
                    if (profileStatus == BluetoothProfile.STATE_DISCONNECTED) {
                        //Information not available will be notified to IPCMS to display until
                        // call list / favorite list become available in Phoneservice
                        notifyInformationNotAvailable(deviceId);
                    } else {
                        //Do nothing
                    }
                    break;
                case PhoneServiceConstants.ProfileType.KEY_ANDROID_AUTO_PROFILE:
                    //CACDF-61247 changed notifyBroadcastCallback to broadCastCallbacks for avoid crash
                    broadCastCallbacks(PhoneServiceConstants.NotificationType
                            .NOTIFY_CALL_STATUS, new Bundle());
                    projectionConnectionStatusChanged(PhoneServiceConstants
                            .ProfileType.KEY_ANDROID_AUTO_PROFILE, deviceId, profileStatus);
                    updateConnectedDeviceMap(deviceId, profileStatus, profileType);
                    mPhoneExternalInputKeyManager.setActiveProjectionStatus(isAnyProjectionActive());
                    mPhoneExternalInputKeyManager.updateVrLongPressSubscription();
                    break;

                case PhoneServiceConstants.ProfileType.KEY_CAR_PLAY_PROFILE:
                    projectionConnectionStatusChanged(PhoneServiceConstants
                                    .ProfileType.KEY_CAR_PLAY_PROFILE, deviceId, profileStatus);
                    if (profileStatus == DeviceConstants.ConnectionState.DISCONNECTED) {
                        mDeviceMirroringServiceManager.resetCallDetails();
                        if (!mCallStateManager.isAnyDeviceConnected() && !mCallStateManager.isCallAvailable()) {
                            broadCastCallbacks(PhoneServiceConstants.NotificationType
                                    .NOTIFY_CALL_STATUS_CP, new Bundle());
                        }
                    }
                    updateConnectedDeviceMap(deviceId, profileStatus, profileType);
                    mPhoneExternalInputKeyManager.setActiveProjectionStatus(isAnyProjectionActive());
                    mPhoneExternalInputKeyManager.updateVrLongPressSubscription();
                    break;

                default:
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_INVALID_PROFILE_TYPE);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "invalid profileType");
                    break;
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Setup the mConnectedDeviceMap for IPC usage
         * @param deviceId Represent the device id (String)
         * @param status Connected / Disconnected status
         * @param profile Connected / Disconnected  profile type
         */
        private void updateConnectedDeviceMap(String deviceId, int status, int profile) {
            TraceLog.entryLog();
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_UPDATE_CONNECTED_DEVICE_MAP_DEVICE_ID, deviceId);
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_UPDATE_CONNECTED_DEVICE_MAP,
                    new Integer[]{profile, status});
            if (deviceId != null) {
                if (mConnectedDeviceListMap != null) {
                    if (status == BluetoothProfile.STATE_CONNECTED) {
                        if (!mConnectedDeviceListMap.containsKey(deviceId)) {
                            // CACDF-137597:Connected Phone Id updated wrongly if
                            // mConnectedDeviceListMap contains a device
                            mConnectedDeviceListMap.put(deviceId,
                                    (mConnectedDeviceListMap.size() == CONSTANT_VALUE_ZERO
                                            || !mConnectedDeviceListMap.containsValue(CONSTANT_VALUE_ONE))
                                            ? CONSTANT_VALUE_ONE : CONSTANT_VALUE_TWO);
                            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_IS_DEVICE_CONNECTED_DEVICE_ID,
                                    "status device connected",
                                    "mConnectedDeviceListMap Updated : " + deviceId);
                        } else {
                            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_IS_DEVICE_CONNECTED_DEVICE_ID,
                                    "Device Id already present : " + deviceId,
                                    "mConnectedDeviceListMap not Updated");
                        }
                        if (profile != INVALID_PROFILE) {
                            //Add to mDeviceProfileMap only if profile data is available
                            if (mDeviceProfileMap == null) {
                                mDeviceProfileMap = new ConcurrentHashMap<>();
                            }
                            if (!mDeviceProfileMap.containsKey(deviceId)) {
                                mDeviceProfileMap.put(deviceId, profile);
                                sLogerInstance.info(PhoneServiceLogIds.PS_PSM_CONNECTED_PROFILE, profile);
                            } else {
                                //Do nothing
                            }
                        } else {
                            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_CONNECTED_PROFILE_INVALID);
                        }
                        TraceLog.log(PhoneServiceConstants.TAG, "Connected profile : " + profile);

                    } else if (status == BluetoothProfile.STATE_DISCONNECTED) {
                        int connectedProfile = INVALID_PROFILE;
                        if (mDeviceProfileMap != null && mDeviceProfileMap.containsKey(deviceId)) {
                            connectedProfile = mDeviceProfileMap.get(deviceId);
                        }
                        if (mConnectedDeviceListMap.size() > CONSTANT_VALUE_ZERO
                                && profile == connectedProfile && mDeviceProfileMap != null) {
                            if (isSwitchedToHfpFromAndroidAuto(profile, deviceId)) {
                                //Update profile type as HFP if AA disconnected
                                mDeviceProfileMap.put(deviceId,
                                        PhoneServiceConstants.ProfileType.KEY_HFP_PROFILE);
                            } else {
                                mLastDisconnectedDeviceId = mConnectedDeviceListMap.get(deviceId);
                                mConnectedDeviceListMap.remove(deviceId);
                                mDeviceProfileMap.remove(deviceId);
                            }
                        }
                        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_IS_DEVICE_CONNECTED_DEVICE_ID,
                                "status device disconnected",
                                "mConnectedDeviceListMap removed : " + deviceId);
                    } else {
                        //Do nothing.
                    }
                } else {
                    if (status == BluetoothProfile.STATE_CONNECTED) {
                        mConnectedDeviceListMap = new ConcurrentHashMap<>();
                        mConnectedDeviceListMap.put(deviceId, CONSTANT_VALUE_ONE);
                        mDeviceProfileMap = new ConcurrentHashMap<>();
                        if (profile != INVALID_PROFILE) {
                            mDeviceProfileMap.put(deviceId, profile);
                        } else {
                            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_CONNECTED_PROFILE_INVALID);
                        }
                    }
                }
            } else {
                sLogerInstance.info(PhoneServiceLogIds.PS_CSM_IS_DEVICE_CONNECTED_DEVICE_ID,
                        "deviceId null",
                        "deviceId null");
            }
            //CACSS-12104 :Updating Map for API IUserDataManager,mDeviceProfileMap is Empty
            // when devices are disconnected
            if (mDeviceProfileMap != null && mDeviceProfileMap.isEmpty()
                    && !mPhoneCallDataMap.isEmpty() && !isCarPlayProjectionActive()) {
                mPhoneCallDataMap.clear();
                notifyPhoneCallStatus();
                TraceLog.log(PhoneServiceConstants.TAG, "Device DisConnected : "
                        + mPhoneCallDataMap.toString());
            }
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_UPDATED_CONNECTED_DEVICE_MAP,
                    "mConnectedDeviceListMap : " + mConnectedDeviceListMap);
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_UPDATED_CONNECTED_PROFILE_MAP,
                    "mDeviceProfileMap : " + mDeviceProfileMap);
            TraceLog.exitLog();
        }

        /**
         * @brief Method to check whether HFP is connected when AA disconnected
         * @param profile : Disconnected profile
         * @param deviceId : Device id of disconnected device
         * @return isSwitchedToHfpFromAndroidAuto : Whether switched from AA to HFP
         */
        private boolean isSwitchedToHfpFromAndroidAuto(int profile, String deviceId) {
            TraceLog.entryLog();
            boolean isSwitchedToHfpFromAndroidAuto = false;
            if (profile == PhoneServiceConstants.ProfileType.KEY_ANDROID_AUTO_PROFILE) {
                List<DeviceData> hfpDevices = getConnectedDeviceList(PhoneServiceConstants
                        .ProfileType.KEY_HFP_PROFILE);
                if (hfpDevices != null && !hfpDevices.isEmpty()) {
                    for (DeviceData device : hfpDevices) {
                        if (device != null && device.getDeviceId() != null
                                && device.getDeviceId().equalsIgnoreCase(deviceId)) {
                            isSwitchedToHfpFromAndroidAuto = true;
                            break;
                        }
                    }
                }
            } else {
                //Do nothing
            }
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "isSwitchedToHfpFromAndroidAuto  isSwitchedToHfpFromAA : "
                            + isSwitchedToHfpFromAndroidAuto);
            sLogerInstance.info(PhoneServiceLogIds.PSM_SWITCHED_TO_HFP_FROM_AA, isSwitchedToHfpFromAndroidAuto);
            TraceLog.exitLog();
            return isSwitchedToHfpFromAndroidAuto;
        }

        /**
         * @brief Methd to check whether deviceId already present in map
         * @param deviceId : deviceId to be checked
         * @return boolean : is device present or not
         */
        private boolean isDeviceIdPresentInMap(String deviceId) {
            boolean isDeviceIdPresent = false;
            TraceLog.entryLog();
            if (mConnectedDeviceListMap != null && mConnectedDeviceListMap.containsKey(deviceId)) {
                isDeviceIdPresent = true;
            }
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "isDeviceIdPresentInMap  isDeviceIdPresent : " + isDeviceIdPresent);
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_IS_DEVICE_ID_PRESENT_IN_MAP, isDeviceIdPresent);
            TraceLog.exitLog();
            return isDeviceIdPresent;
        }

        /**
         * @brief Method to check whether hfp of the device is connected
         * @param deviceId : deviceId to be checked
         * @return boolean : will return true if hfp is connected otherwise false
         */
        private boolean isHfpConnected(String deviceId) {
            TraceLog.entryLog();
            boolean isHfpConnected = false;
            if (mDeviceProfileMap != null && mDeviceProfileMap.containsKey(deviceId)
                    && mDeviceProfileMap.get(deviceId) == PhoneServiceConstants
                    .ProfileType.KEY_HFP_PROFILE) {
                isHfpConnected = true;
            }
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "isHfpConnected : " + isHfpConnected);
            sLogerInstance.info(PhoneServiceLogIds.PS_IS_HFP_CONNECTED, isHfpConnected);
            TraceLog.exitLog();
            return isHfpConnected;
        }

        /**
         * @brief Method to clear phone number when the device is disconnected
         * @param deviceId : Id of device
         * @param connectionState : status of connection
         */
        private void clearPhoneNumberOnDisconnection(String deviceId, int connectionState) {
            TraceLog.entryLog();
            if ((connectionState == BluetoothProfile.STATE_DISCONNECTED)
                    && (mHashMapNumber != null && mHashMapNumber.get(deviceId) != null)) {
                mHashMapNumber.remove(deviceId);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "removed phone number of device : " + deviceId);
                sLogerInstance.info(PhoneServiceLogIds
                        .PSM_REMOVED_PHONENUMBER_ON_DISCONNECT, deviceId);

            }
            TraceLog.exitLog();
        }


        /**
         * @brief Method to notify the connection status to IPC manager service.
         * @param profile : profile type
         * @param status : profile status
         * @param deviceId : device id of connected device
         */
        private void notifyConnectionStatusToIpc(int profile, int status, String deviceId) {
            sLogerInstance.info(PhoneServiceLogIds.PSM_NOTIFY_CONNECTION_STATUS_TO_IPC, new Integer[]{profile, status});
            if (status == BluetoothProfile.STATE_CONNECTED
                    && mCallStateManager.connectedDeviceListSize() > PhoneServiceConstants.COUNT_ZERO) {
                notifyIpcPhoneConnectionStatus(profile, status, deviceId);
            } else if (status == BluetoothProfile.STATE_DISCONNECTED) {
                notifyIpcPhoneConnectionStatus(profile, status, deviceId);
            } else {
                sLogerInstance.info(PhoneServiceLogIds.PS_PSM_NOTIFY_IPC_CONNECTION_STATUS_ALREADY_DONE);

            }
        }

        /**
         * @brief Notify information not available infocode to IPCMS
         * @param deviceId : Device id
         */
        private void notifyInformationNotAvailable(String deviceId) {
            TraceLog.entryLog();
            if (deviceId != null && !deviceId.isEmpty()) {
                sLogerInstance.info(PhoneServiceLogIds
                        .PS_PSM_NOTIFY_IPC_NOTIFY_INFORMATION_NOT_AVAILABLE);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "notifyInformationNotAvailable ");
                int isHfpConnected = BluetoothProfile.STATE_DISCONNECTED;
                try {
                    isHfpConnected = getHfpConnectionStatus(deviceId);
                } catch (RemoteException e) {
                    TraceLog.exceptionLog(LOG_MSG_EXCEPTION, e);
                    sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_GET_HFP_CONNECTION_STATUS_REMOTE_EXCEPTION,
                            e.getMessage());
                }
                sLogerInstance.info(PhoneServiceLogIds.PS_PSM_GET_HFP_CONNECTION_STATUS, isHfpConnected);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "getHfpConnectionStatus : " + isHfpConnected);

                //Additionally check whether cached contacts available in db
                boolean isCachedContactsAvailable = getCacheContactsAvailability(deviceId);
                sLogerInstance.info(PhoneServiceLogIds.PS_PSM_IS_CACHED_CONTACT_AVAILABLE, isCachedContactsAvailable);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "isCachedContactsAvailable : " + isCachedContactsAvailable);

                if (checkVehicleSupportToNotifyIpc(PhoneServiceConstants.IpcDataType.IPC_INFORMATION_NOT_AVAILABLE)
                        && isHfpConnected == BluetoothProfile.STATE_CONNECTED && !isCachedContactsAvailable) {
                    //Information not available will be send to IPCMS as soon as HFP connected for
                    //car models that support browsing.
                    if (mIpcPhoneServiceManager != null) {
                        mIpcPhoneServiceManager.notifyInformationNotAvailable(deviceId);
                    } else {
                        sLogerInstance.warn(PhoneServiceLogIds
                                .PS_PSM_NOTIFY_IPC_INFORMATION_NOT_AVAILABLE_MIPCPSM_NULL);
                    }
                } else {
                    sLogerInstance.info(PhoneServiceLogIds.PS_PSM_BROWSING_VEHICLE_MODEL_ERROR_STATUS);
                }
            }
            TraceLog.exitLog();
        }
    }

    /*
     * DeviceServiceProjectionEventListener call for device projection service callbacks
     */
    private class DeviceServiceProjectionEventListener extends IProjectionDeviceManagerCallbacks.Stub {

        /**
         * @brief Device manager notification for projection device status changed
         * @param deviceData : projection device data
         * @param connectionStatus : projection connection status
         */
        @Override
        public void onProjectionDeviceStatusChanged(
                DeviceData deviceData, int connectionStatus) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "onProjectionDeviceUpdate status " + connectionStatus);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, DEVICE_DATA
                    + deviceData);
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_PROJ_LISTNR_DEV_STATUS, connectionStatus);
            if (deviceData != null) {
                sLogerInstance.info(PhoneServiceLogIds.PS_PSM_PROJ_LISTNR_DEV_STATUS_DATA,
                        deviceData.toString());
            }
            onPhoneProjectionDeviceStatusChanged(deviceData, connectionStatus);
            TraceLog.exitLog();
        }

        /**
         * @brief Device manager notification for projection device status changed
         * @param addedDeviceData : added projection device data
         * @param removedDeviceData : removed projection device data
         */
        @Override
        public void onProjectionDeviceChanged(DeviceData addedDeviceData, DeviceData removedDeviceData) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "addedDeviceData " + addedDeviceData);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "removedDeviceData "
                    + removedDeviceData);
            if (addedDeviceData != null) {
                sLogerInstance.info(PhoneServiceLogIds.PS_PSM_PROJ_LISTNR_DEV_CHANGE_ADDED_DATA,
                        addedDeviceData.toString());
            }
            if (removedDeviceData != null) {
                sLogerInstance.info(PhoneServiceLogIds.PS_PSM_PROJ_LISTNR_DEV_CHANGE_REMOVED_DATA,
                        removedDeviceData.toString());
            }
            onPhoneProjectionDeviceChanged(addedDeviceData, removedDeviceData);
            TraceLog.exitLog();
        }
    }

    /**
     * DeviceServiceVehicleEventListener call for device Vehicle service callbacks
     */
    private class DeviceServiceVehicleEventListener extends IDeviceManagerVehicleCallbacks.Stub {

        /**
         * @brief Overridden function called when global DND status is changed
         * @param status : Contains the global DND status
         * @throws RemoteException : AIDL Method throws RemoteException
         */
        @Override
        public void notifyGlobalDndStatusChanged(boolean status) throws RemoteException {
            // Do nothing
        }

        /**
         * @brief Method for notifying ActivePhone DND status change
         * @param status : DND status
         */
        @Override
        public void notifyActivePhoneDndStatusChanged(boolean status) throws RemoteException {
            //Do nothing.
        }

        /**
         * @brief Method for notifying MultiPhone support change
         * @param status : True if MultiPhone support enable otherwise false
         */
        @Override
        public void notifyMultiPhoneSupportChanged(boolean status) {
            TraceLog.entryLog();
            // Enable two phone setting changed
            mIsMultiPhoneSupportEnabled = status;
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Two phone support : " + status);
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_TWQ_PHONE_SUPPORT_STATUS, status);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief DeviceManagerServiceConnection class for connection callback implementation
     */
    private class DeviceManagerServiceConnection implements ServiceConnection {

        /**
         * @brief This function is called when a connection to the Service has been established,
         *        with the of the communication channel to the Service.
         * @param name : The concrete component name of the service that has been connected
         * @param service : The IBinder of the Service's communication channel,
         *                 which you can now make calls on.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            if (service != null) {
                mDeviceService = IDeviceManagerService.Stub.asInterface(service);
                TraceLog.log("mDeviceService value :" + mDeviceService);
                TraceLog.log("onServiceConnected - DeviceManagerServiceConnection");
                try {
                    mDeviceService.registerCallbacks(mDeviceServiceEventListener);
                    mDeviceService.registerMediaCallbacks(mDeviceServiceMediaEventListener);
                    mDeviceService.registerVehicleCallbacks(mDeviceServiceVehicleEventListener);
                    mDeviceService.registerProjectionCallbacks(mDeviceServiceProjectionEventListener);
                    mDeviceService.registerTbmDeviceManagerCallbacks(mDeviceTbmCallStateEventListener);
                    getFavoriteDeviceList();
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_DM_SERVICE_CONN_CALLBACK_REGISTERED);
                    mPairedDeviceListMap = mDeviceService.getAllDeviceList();
                    if (mCallStateManager != null) {
                        mCallStateManager.populateConnectionMap();
                    }
                    sLogerInstance.info(PhoneServiceLogIds.PS_REGISTER_DM_LISTENERS);
                    populateAndroidAutoList();
                    populateCarplayList();
                    populateCarlifeList();
                    registerHardKeys();
                    getMultiPhoneSupportEnabledStatus();
                    mIsECallInProgress = mDeviceService.getECallStatus();
                } catch (RemoteException exception) {
                    sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_EMPTY_STRING,
                            exception.getMessage(),
                            " DeviceManagerServiceConnection onServiceConnected Remote exception "
                                    + exception);
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "DeviceManagerServiceConnection rem Exception:"
                            + exception.getMessage());
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, DEVICESERVICE_NULL);
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_DM_SERVICE_CONN_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief This function is called when a connection to the Service has been lost.
         * @param name : The concrete component name of the service
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            // CACDF-61948 - Crash in DM
            // When Service is disconnected, all the registered listeners should be unregistered.
            try {
                if (mDeviceService != null) {
                    mDeviceService.unregisterCallbacks(mDeviceServiceEventListener);
                    mDeviceService.unregisterMediaCallbacks(mDeviceServiceMediaEventListener);
                    mDeviceService.unregisterProjectionCallbacks(mDeviceServiceProjectionEventListener);
                    mDeviceService.unregisterVehicleCallbacks(mDeviceServiceVehicleEventListener);
                    mDeviceService.unregisterTbmDeviceManagerCallbacks(mDeviceTbmCallStateEventListener);
                    sLogerInstance.info(PhoneServiceLogIds.PS_UN_REGISTER_DM_LISTENERS);
                }
            } catch (RemoteException exception) {
                mExceptionMessage = LOG_REMOTE_EXCEPTION + exception;
                sLogerInstance.warn(PhoneServiceLogIds.PS_SERVICE_DISCONNECTED_EXCEPTION,
                        exception.getMessage(), mExceptionMessage);
            }
            mDeviceService = null;
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_DM_SERVICE_DISCONNECTED);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "DeviceManagerServiceConnection disconnected");
            TraceLog.exitLog();
        }
    }

    /**
     * @brief This function is used to register hard keys based on the device pair status.
     */
    private void registerHardKeys() throws RemoteException {
        TraceLog.entryLog();
        //register restore callback for alexa install
        boolean isAlexaAppInstalledStatus = isAppInstalled(PhoneServiceConstants.ALEXA_APP_PACKAGE_NAME)
                || isAppInstalled(PhoneServiceConstants.TEST_APP_PACKAGE_NAME);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "registerHardKeys " + isAlexaAppInstalledStatus);
        PhoneServiceUtilities.setAlexaInstalledStatus(isAlexaAppInstalledStatus);
        if (mDeviceService != null) {
            List<DeviceData> connectedDeviceList = mDeviceService
                    .getConnectedDeviceList(PhoneServiceConstants.HFP_PROFILE);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "connectedDeviceList size :" + connectedDeviceList.size());
            sLogerInstance.info(PhoneServiceLogIds.REGISTER_HARD_KEYS_CONN_DEV_LIST, connectedDeviceList.size());
            TraceLog.log("mPhoneExternalInputKeyManager value :" + mPhoneExternalInputKeyManager);
            if (mPhoneExternalInputKeyManager != null) {
                mPhoneExternalInputKeyManager.setConnectedDeviceList(connectedDeviceList);
                mPhoneExternalInputKeyManager.setProxiNaviPresenceEnabled(isProxiNaviPresenceEnabled());
                mPhoneExternalInputKeyManager.setActiveProjectionStatus(isAnyProjectionActive());
                if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DUV)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RENEGADE_MCA)
                        || (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.COMPASS)
                        && mPhoneExternalInputKeyManager.isProxiNaviPresenceEnabled())
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RENEGADE)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.TORO_MCA)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.ARGOX)
                        || PhoneServiceUtilities.isDtOrHdccHybridAlexaVariant(mContext)
                        || PhoneServiceUtilities.isDt25AlexaVariant(mContext)
                        || PhoneServiceUtilities.isDtOrHdccOrRuAlexaVariant(mContext)) {
                    mPhoneExternalInputKeyManager.registerHardKeyInputs();
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PSM registerHardKeyInputs :");
                    sLogerInstance.info(PhoneServiceLogIds.REGISTER_HARD_KEYS_DUV);
                } else {
                    if (!connectedDeviceList.isEmpty()) {
                        mPhoneExternalInputKeyManager.registerHardKeyInputs();
                    } else {
                        TraceLog.log("registerHardKeys : Unregister triggered");
                        mPhoneExternalInputKeyManager.unregisterHardKeyInputs();
                    }
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "registerHardKeys mDeviceService null");
            sLogerInstance.warn(PhoneServiceLogIds.REGISTER_HARD_KEYS_DEV_SERVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is used to get favorite device list when service connects.
     * @throws RemoteException : throws  RemoteException
     */
    private void getFavoriteDeviceList() throws RemoteException {
        TraceLog.entryLog();
        if (mDeviceService != null) {
            List<String> favDeviceList = mDeviceService.getFavoriteList();
            if (favDeviceList != null && mIpcLastAvailableFavorite != null) {
                mIpcLastAvailableFavorite.addAll(favDeviceList);
            }
            int size = mIpcLastAvailableFavorite != null ? mIpcLastAvailableFavorite.size() : CONSTANT_VALUE_ZERO;
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "Favorite device list size :" + size);
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_GET_FAVORITE_LIST, size);
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "getFavoriteDeviceList mDeviceService null");
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_GET_FAVORITE_LIST_DEVMGR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Emergency number for a given country code.
     * @param countryCode : represents the country code.
     */
    private void getEmergencyNumbersForCountryCode(int countryCode) {
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_GET_EMERGENCY_FOR_COUNTRY_CODE_IS, countryCode);
        mEmergencyNumbers = ECallAssistant.getECallEmergencyNumbers(PhoneServiceConstants.DEFAULT_COUNTRY_CODE);
        if (countryCode > PhoneServiceConstants.INVALID_COUNTRY_CODE) {
            List<String> emergencyNumbers = null;
            mEmergencyNumbers = ECallAssistant.getECallEmergencyNumbers(countryCode);
            checkTowingEnabledStatus();
            try {
                emergencyNumbers = mPersonalAccountManager.getEmergencyNumbers();
            } catch (JSONException jsonExceptionObj) {
                TraceLog.exceptionLog(JSONEXCEPTION, jsonExceptionObj);
                sLogerInstance.error(PhoneServiceLogIds.PS_PSM_GET_COUNTRY_CODE_JSON_EXCEPTION,
                        jsonExceptionObj.getMessage(), JSONEXCEPTION + jsonExceptionObj);
            }
            if (emergencyNumbers != null && !emergencyNumbers.isEmpty()) {
                mEmergencyNumbers = emergencyNumbers;
                if (!mTowingAssistEnabled) {
                    mEmergencyNumbers.set(PhoneServiceConstants.TOWING_NUMBER_INDEX,
                            PhoneConstants.EMPTY_STRING);
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "emergencyNumbers is null");
                sLogerInstance.warn(PhoneServiceLogIds
                                .PHONE_SERVICE_GET_EMERGENCY_DATA_FROM_PROFILE_DB_IS_NULL,
                        "PhoneServiceManger >> getEmergencyNumbersForCountryCode >>DB null");
            }
        }
    }

    /**
     * @brief Method used to get multi phone support status.
     */
    private void getMultiPhoneSupportEnabledStatus() {
        TraceLog.entryLog();
        //Fetch the value of "Enable multi phone" setting for the first time from DeviceManagerService
        if (mDeviceService != null) {
            try {
                mIsMultiPhoneSupportEnabled = mDeviceService.isMultiPhoneSupportEnabled();
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_TWQ_PHONE_SUPPORT_STATUS_EXCEPTION,
                        exception.getMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "mDeviceService is null");
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_DEVICE_SERVICE_NULL);
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "mIsMultiPhoneSupportEnabled : " + mIsMultiPhoneSupportEnabled);
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_GET_MULTI_PHONE_SUPPORT, mIsMultiPhoneSupportEnabled);
        TraceLog.exitLog();
    }

    /**
     * Class used to receive system missed calls notification broadcasts.
     */
    public static class MissedCallsBroadcastReceiver extends BroadcastReceiver {

        /**
         * @brief Overridden method invoked when new broadcast is received.
         * @param context : Context of the using class.
         * @param intent : Intent received from the broadcast.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (context != null && intent != null) {
                int count = intent.getIntExtra(TelecomManager.EXTRA_NOTIFICATION_COUNT,
                        PhoneServiceConstants.COUNT_ZERO);
                sLogerInstance.info(PhoneServiceLogIds
                        .PS_PSM_ON_RECEIVE_BROADCAST_RECEIVED, "broadcast on received");
                String phoneNumber = intent.getStringExtra(TelecomManager.EXTRA_NOTIFICATION_PHONE_NUMBER);
                PendingIntent pendingAction = intent.getParcelableExtra(PhoneServiceConstants
                        .EXTRA_CLEAR_MISSED_CALLS_INTENT);
                if (count > PhoneServiceConstants.CONST_MISSED_CALLS_COUNT_ZERO
                        && phoneNumber != null && !phoneNumber.isEmpty() && pendingAction != null) {
                    Bundle bundle = new Bundle();
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "NOTIFICATION COUNT :  " + count
                            + " PHONE NUMBER : " + phoneNumber + "CLEAR ACTION : " + pendingAction);
                    bundle.putString(TelecomManager.EXTRA_NOTIFICATION_PHONE_NUMBER, phoneNumber);
                    bundle.putInt(TelecomManager.EXTRA_NOTIFICATION_COUNT, count);
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "missed call notification details is null or empty");
                }
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method which notifies phone related callbacks to HMI
     * @param notificationType notification type of callbacks
     * @param bundle bundle extras for callbacks
     */
    private synchronized void notifyBroadcastCallback(int notificationType, Bundle bundle) {
        TraceLog.entryLog();
        if (!mAppStopStatus) {
            if (mCallbacks != null) {
                int broadcastCount = mCallbacks.beginBroadcast();
                int stepSize;
                boolean status;
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_BROADCAST_COUNT, broadcastCount,
                        BROADCAST_CALLBACK + broadcastCount);
                sLogerInstance.info(PhoneServiceLogIds.PS_PSM_BROADCAST_CALLBACKS_NOTIFICATION_COUNT, notificationType,
                        NOTIFICATION_TYPE + notificationType);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        BROADCAST_CALLBACK
                                + broadcastCount + NOTIFICATION_TYPE + notificationType);
                for (int iBroadCastCount = 0; iBroadCastCount < broadcastCount; iBroadCastCount++) {
                    try {
                        mPendingBroadcastMap.remove(notificationType);
                        switch (notificationType) {

                            case PhoneServiceConstants.NotificationType.NOTIFY_CALL_STATUS:
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                        NOTIFY_CALL_STATUS);

                                //updated CallData list to notify
                                List<CallData> callDataList = mCallStateManager.getCallDataListToNotify();

                                // CACDF-150267 : Fetch dial call list and update in sTelecomIdMap
                                // to avoid exit browsing when call changed to active from Dialing.
                                if (callDataList != null && !callDataList.isEmpty()) {
                                    List<CallData> dialCallDataList = mCallStateManager.checkAndGetDialCallList();
                                    if (dialCallDataList != null && !dialCallDataList.isEmpty()
                                            && mIpcPhoneServiceManager != null) {
                                        mIpcPhoneServiceManager.notifyIpcDialState(dialCallDataList);
                                    } else {
                                        sLogerInstance.warn(PhoneServiceLogIds.PSM_NBC_NCS_PHN_SRVC_MNGR_NULL);
                                    }
                                }

                                //update phone call state to ISM Service, handled below.
                                //setPhoneCallStatusToIsm(callDataList);
                                mCallbacks.getBroadcastItem(iBroadCastCount)
                                        .notifyCallStatusChanged(callDataList);
                                /*if (!mCallStateManager.isAndroidAutoProjectionActive()) {
                                    mCallbacks.getBroadcastItem(i)
                                            .notifyCallStatusChanged(callDataList);
                                } else {
                                    List<CallData> callDataEmptyList = new ArrayList<>();
                                    mCallbacks.getBroadcastItem(i)
                                            .notifyCallStatusChanged(callDataEmptyList);
                                }*/
                                if (iBroadCastCount == INIT_BROADCAST_COUNT) {
                                    setPhoneCallStatusToIsm(callDataList);
                                    setCallStatusToExternalInputKey(callDataList);
                                    notifyCallStateToVcpu(callDataList);
                                    notifyIpcCallStatus(callDataList);
                                    notifyPhoneCallStatus();
                                }
                                break;
                            case PhoneServiceConstants.NotificationType.NOTIFY_CALL_STATUS_APP_RESTART:
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                        "NOTIFY_CALL_STATUS_APP_RESTART");
                                List<CallData> callDataLists = mCallStateManager.getCallDataListToNotify();
                                mCallbacks.getBroadcastItem(iBroadCastCount)
                                        .notifyCallStatusAppRestarted(callDataLists);
                                break;

                            case PhoneServiceConstants.NotificationType.NOTIFY_CALL_STATUS_CP:
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                        "NOTIFY_CALL_STATUS_CP");
                                List<CallData> callDataListCp = mDeviceMirroringServiceManager
                                        .getCallDataListToNotify();
                                updateCpCallStatusMap(callDataListCp);
                                mCallbacks.getBroadcastItem(iBroadCastCount)
                                        .notifyCallStatusChanged(callDataListCp);
                                if (iBroadCastCount == PhoneServiceConstants.COUNT_ZERO) {
                                    notifyPhoneCallStatus();
                                }
                                break;

                            case PhoneServiceConstants.NotificationType.NOTIFY_CALL_DURATION:
                                mCallbacks.getBroadcastItem(iBroadCastCount)
                                        .notifyCallDurationChanged(mCallStateManager
                                                        .getCurrentActiveCallId(),
                                                mCallStateManager.getCallDuration());
                                break;

                            case PhoneServiceConstants.NotificationType.NOTIFY_CALL_DURATION_CP:
                                mCallbacks.getBroadcastItem(iBroadCastCount)
                                        .notifyCallDurationChanged(mDeviceMirroringServiceManager
                                                        .getCurrentActiveCallId(),
                                                mDeviceMirroringServiceManager.getCallDuration());
                                break;


                            case PhoneServiceConstants.NotificationType.NOTIFY_MUTE_STATUS:
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                        "NOTIFY_MUTE_STATUS");
                                mCallbacks.getBroadcastItem(iBroadCastCount).notifyMuteStatusChanged();
                                break;

                            case PhoneServiceConstants.NotificationType.NOTIFY_MIC_MUTE_STATUS:
                                int micMuteStatus = bundle.getInt(PhoneServiceConstants.BUNDLE_INT_MICMUTE_STATUS);
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                        "NOTIFY_MIC_MUTE_STATUS" + micMuteStatus);
                                mCallbacks.getBroadcastItem(iBroadCastCount).notifyMicMuteStatusChanged(micMuteStatus);
                                break;

                            case PhoneServiceConstants.NotificationType.NOTIFY_CONTACTS_LIST_CHANGED:
                                String deviceId
                                        = bundle.getString(PhoneServiceConstants.KeyType.KEY_DEVICE_ID);
                                int contactCount
                                        = bundle.getInt(PhoneServiceConstants.KeyType.KEY_CONTACTS_COUNT);
                                mCallbacks.getBroadcastItem(iBroadCastCount).notifyContactsListSizeChanged(deviceId,
                                        contactCount);
                                // CACDF-71162 - When contact list change, need to update calllist
                                //and notify the list to HMI
                                if (iBroadCastCount == PhoneServiceConstants.COUNT_ZERO) {
                                    refreshCalllistAndNotifyToHmi(deviceId);
                                    if (checkVehicleSupportToNotifyIpc(
                                            PhoneServiceConstants.IpcDataType.BROWSING_LIST)) {
                                        notifyIpcDownloadedFavoriteDetails(deviceId);
                                    } else {
                                        sLogerInstance.info(PhoneServiceLogIds
                                                        .PS_PSM_BROWSING_VEHICLE_MODEL_ERROR_STATUS,
                                                "PhoneServiceManager broadCastCallbacks No "
                                                        + "vehicle support", LOG_PHONE_SERVICE_MANAGER
                                                        + BROADCAST_NO_VHICLE_SUPPORT);
                                    }
                                }
                                break;

                            case PhoneServiceConstants.NotificationType.NOTIFY_RECENTS_LIST_CHANGED:
                                deviceId = bundle.getString(PhoneServiceConstants.KeyType.KEY_DEVICE_ID);
                                int recentsCount
                                        = bundle.getInt(PhoneServiceConstants.KeyType.KEY_RECENTS_COUNT);
                                mCallbacks.getBroadcastItem(iBroadCastCount).notifyRecentsListSizeChanged(
                                        deviceId, recentsCount);
                                break;

                            case PhoneServiceConstants.NotificationType.NOTIFY_VOICE_RECOGNITION_CHANGE:
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                        "NOTIFY_VOICE_RECOGNITION_CHANGE");
                                int vrStatus = bundle
                                        .getInt(PhoneServiceConstants.KeyType.KEY_VOICE_RECOGNITION);
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                        "vr value" + vrStatus);
                                mCallbacks.getBroadcastItem(iBroadCastCount)
                                        .notifyVoiceRecognitionStatusChange(vrStatus);
                                break;

                            case PhoneServiceConstants.NotificationType.NOTIFY_FAVORITE_CONTACTS_CHANGED:
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                        "NOTIFY_FAVORITE_CONTACTS_CHANGED");
                                deviceId = bundle.getString(PhoneServiceConstants.KeyType.KEY_DEVICE_ID);
                                ArrayList<FavoriteContactData> favoriteContactData = bundle
                                        .getParcelableArrayList(PhoneServiceConstants.KeyType
                                                .KEY_FAVORITES_CONTACTS_LIST);
                                mCallbacks.getBroadcastItem(iBroadCastCount)
                                        .notifyFavoriteUpdated(deviceId, favoriteContactData);
                                if (iBroadCastCount == PhoneServiceConstants.COUNT_ZERO) {
                                    if (checkVehicleSupportToNotifyIpc(
                                            PhoneServiceConstants.IpcDataType.BROWSING_LIST)) {
                                        notifyIpcChangedFavoriteDetails(deviceId, favoriteContactData);
                                    } else {
                                        sLogerInstance.info(PhoneServiceLogIds
                                                        .PS_PSM_BROWSING_VEHICLE_MODEL_ERROR_STATUS,
                                                "PhoneServiceManager broadCastCallbacks"
                                                        + " No vehicle support", LOG_PHONE_SERVICE_MANAGER
                                                        + BROADCAST_NO_VHICLE_SUPPORT);
                                    }
                                }
                                break;

                            case PhoneServiceConstants.NotificationType.NOTIFY_SEARCH_FINISHED:
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                        "NOTIFY_SEARCH_FINISHED");
                                deviceId = bundle.getString(PhoneServiceConstants.KeyType.KEY_DEVICE_ID);
                                String searchText = bundle.getString(
                                        PhoneServiceConstants.KeyType.KEY_SEARCH_TEXT);
                                int searchType = bundle.getInt(
                                        PhoneServiceConstants.KeyType.KEY_SEARCH_TYPE);
                                int searchResultCount = bundle.getInt(
                                        PhoneServiceConstants.KeyType.KEY_SEARCH_RESULT_COUNT);
                                mCallbacks.getBroadcastItem(iBroadCastCount).notifySearchFinished(deviceId,
                                        searchText, searchResultCount, searchType);
                                break;

                            case PhoneServiceConstants.NotificationType.NOTIFY_DD_ERESTRICTION:
                                int judgementType
                                        = bundle.getInt(PhoneServiceConstants.DdType.KEY_JUDGEMENT_TYPE);
                                int restrictionState
                                        = bundle.getInt(PhoneServiceConstants.DdType.KEY_RESTRICTION_STATE);
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                        NOTIFY_RESTRICTION_CHANGED + judgementType
                                                + " restrictionState: " + restrictionState);
                                mCallbacks.getBroadcastItem(iBroadCastCount).notifyERestrictionStateChanged(
                                        judgementType, restrictionState);
                                break;

                            case PhoneServiceConstants.NotificationType.NOTIFY_TUNE_KNOB_SCROLL_RIGHT:
                                stepSize = bundle.getInt(PhoneServiceConstants.ScrollType.KEY_TUNE_KNOB_SCROLL_RIGHT);
                                mCallbacks.getBroadcastItem(iBroadCastCount).notifyTuneKnobScrollRight(stepSize);
                                break;

                            case PhoneServiceConstants.NotificationType.NOTIFY_TUNE_KNOB_SCROLL_LEFT:
                                stepSize = bundle.getInt(PhoneServiceConstants.ScrollType.KEY_TUNE_KNOB_SCROLL_LEFT);
                                mCallbacks.getBroadcastItem(iBroadCastCount).notifyTuneKnobScrollLeft(
                                        Math.abs(stepSize));
                                break;

                            case PhoneServiceConstants.NotificationType.NOTIFY_TUNE_KNOB_BROWSE_ENTER:
                                mCallbacks.getBroadcastItem(iBroadCastCount).notifyTuneKnobBrowseEnter();
                                break;

                            case PhoneServiceConstants.NotificationType.NOTIFY_VEHICLE_POWER_STATUS:
                                int vehiclePowerStatus
                                        = bundle.getInt(PhoneServiceConstants.KeyType.KEY_VEHICLE_POWER_STATUS);
                                mCallbacks.getBroadcastItem(iBroadCastCount).notifyVehiclePowerStatus(
                                        vehiclePowerStatus);
                                break;

                            case PhoneServiceConstants.NotificationType.NOTIFY_ZERO_RECENT_LIST_COUNT:
                                deviceId = bundle.getString(PhoneServiceConstants.KeyType.KEY_DEVICE_ID);
                                mCallbacks.getBroadcastItem(iBroadCastCount).notifyZeroRecentList(deviceId);
                                if (mIpcPhoneServiceManager != null) {
                                    if (iBroadCastCount == PhoneServiceConstants.COUNT_ZERO) {
                                        mIpcPhoneServiceManager.notifyPhoneBrowsingStatus(
                                                    PhoneServiceConstants.PhoneBrowsingInfoCode.EMPTY_CALL_LIST,
                                                    null, deviceId);
                                    }
                                } else {
                                    sLogerInstance.warn(PhoneServiceLogIds.PSM_NBC_MIPC_PHN_SRVC_MNGR_NULL);
                                }

                                break;

                            case PhoneServiceConstants.NotificationType.NOTIFY_EMERGENCY_NUMBER_CHANGED:
                                List<String> stringList =
                                        bundle.getStringArrayList(PhoneServiceConstants.KEY_FOR_EMGNCY_DATA);
                                mCallbacks.getBroadcastItem(iBroadCastCount).notifyEmergencyNumberChanged(stringList);
                                break;

                            case PhoneServiceConstants.NotificationType.NOTIFY_RECENT_LIST_DOWNLOAD_COMPLETE:
                                if (iBroadCastCount == PhoneServiceConstants.COUNT_ZERO) {
                                    deviceId = bundle.getString(PhoneServiceConstants.KeyType
                                            .KEY_DEVICE_ID);
                                    if (checkVehicleSupportToNotifyIpc(
                                            PhoneServiceConstants.IpcDataType.BROWSING_LIST)) {
                                        notifyIpcFullListLastCallDetails(deviceId);
                                    } else {
                                        sLogerInstance.info(PhoneServiceLogIds
                                                        .PS_PSM_BROWSING_VEHICLE_MODEL_ERROR_STATUS,
                                                "PhoneServiceManager broadCastCallbacks No"
                                                        + " vehicle support", LOG_PHONE_SERVICE_MANAGER
                                                        + BROADCAST_NO_VHICLE_SUPPORT);
                                    }
                                }
                                break;

                            case PhoneServiceConstants.NotificationType.NOTIFY_RINGTONE_MUTE_CHANGE:
                                if (iBroadCastCount == PhoneServiceConstants.COUNT_ZERO) {
                                    sendRingtoneMuteStatusToHmi(bundle);
                                }
                                break;

                            case PhoneServiceConstants.NotificationType.NOTIFY_MISSED_CALL_MESSAGE_STATUS:
                                status = bundle.getBoolean(PhoneServiceConstants.KeyType.KEY_MISSED_CALL_MESSAGE);
                                mCallbacks.getBroadcastItem(iBroadCastCount).notifyMissedCallsMessageStatus(status);
                                break;
                            case PhoneServiceConstants.NotificationType.NOTIFY_MARKET_TYPE_CHANGE:
                                int marketType = bundle.getInt(PhoneServiceConstants.MarketType.KEY_MARKET_TYPE);
                                mCallbacks.getBroadcastItem(iBroadCastCount).notifyMarketTypeChanged(marketType);
                                break;
                            case PhoneServiceConstants.NotificationType.NOTIFY_CP_FAV_CHANGED:
                                mCallbacks.getBroadcastItem(iBroadCastCount).notifyCpFavoriteListChanged();
                                break;

                            case PhoneServiceConstants.NotificationType.NOTIFY_CP_RECENTS_CHANGED:
                                mCallbacks.getBroadcastItem(iBroadCastCount).notifyCpRecentListChanged();
                                break;

                            case PhoneServiceConstants.NotificationType.NOTIFY_SCREEN_OFF_STATUS:
                                int screenOffStatus = bundle.getInt(PhoneServiceConstants.ScrollType
                                        .KEY_SCREEN_OFF_STATUS);
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "screenOffStatus :"
                                        + screenOffStatus);
                                mCallbacks.getBroadcastItem(iBroadCastCount).notifyScreenOffStatus(screenOffStatus);
                                break;

                            default:
                                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_UNHANDLED_NOTIFICATION_TYPE,
                                        "PhoneServiceManager broadCastCallbacks Unhandled notificationType",
                                        "PhoneServiceManage broadCastCallbacks Unhandled notificationType");
                                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                                        UNHANDLED_NOTIFICATION);
                                break;
                        }
                    } catch (RemoteException exception) {
                        TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                        sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_BROADCAST_CALL_BACKS_REMOTE_EXCEPTION,
                                exception.getMessage(),
                                "PhoneServiceManager broadCastCallbacks" + exception);
                    }
                }
                mCallbacks.finishBroadcast();
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_M_CALLBACK_NULL,
                        "PhoneServiceManager broadCastCallbacks mCallbacks is null",
                        "PhoneServiceManager broadCastCallbacks mCallbacks is null");
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mCallbacks is null");
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "onAppStopStatus true");
            mPendingBroadcastMap.put(notificationType, bundle);
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Method which re-notifies broadcast to HMI when app resumes or restarts.
     * @param appStopStatus : AppStop status.
     */
    private void reNotifyBroadcastCallback(boolean appStopStatus) {
        TraceLog.entryLog();
        if (!appStopStatus && mPendingBroadcastMap != null && !mPendingBroadcastMap.isEmpty()) {
            mPendingBroadcastMap.forEach(this::broadCastCallbacks);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "Send reNotifyBroadcastCallback");
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_SEND_RENOTIFY_BROADCASTCALLBACK);
            //Renotifying call status to hmi after app restart
            broadCastCallbacks(PhoneServiceConstants.NotificationType
                    .NOTIFY_CALL_STATUS_APP_RESTART, new Bundle());
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Method to refresh call list and notify to hmi after pbap download completed.
     * @param pbapDeviceId : represents the device ID
     */
    private void refreshCalllistAndNotifyToHmi(String pbapDeviceId) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PHONE_PSM_REFRESH_AND_NOTIFY_ENTRY);
        if (mCallStateManager != null
                && mCallStateManager.setCallContactNameForPbapDevice(pbapDeviceId)) {
            broadCastCallbacks(PhoneServiceConstants.NotificationType
                    .NOTIFY_CALL_STATUS, new Bundle());
        } else {
            sLogerInstance.info(PhoneServiceLogIds.PHONE_PSM_REFRESH_AND_NOTIFY_BROADCAST_FAILED);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "getNotifiedCallList() empty");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to invoke missed call notification
     * @param bundle : represents the call details
     */
    private void sendRingtoneMuteStatusToHmi(Bundle bundle) {
        TraceLog.entryLog();
        if (bundle != null && mContext != null) {
            Intent intent = new Intent();
            intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
            PackageManager pm = mContext.getPackageManager();
            List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(intent,
                    PhoneConstants.PopupFlags.FLAG_ZERO);
            if (resolveInfoList == null || resolveInfoList.size() != PhoneConstants.PopupFlags.FLAG_ONE) {
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_NO_RECEIVER_FOUND, NO_RECEIVER_FOUND,
                        NO_RECEIVER_FOUND);
            } else {
                for (ResolveInfo resolveInfo : resolveInfoList) {
                    Intent explicitIntent = new Intent();
                    ComponentName componentName = new
                            ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                            resolveInfo.activityInfo.name);
                    explicitIntent.setComponent(componentName);
                    explicitIntent.putExtra(PhoneConstants.CONST_RINGTONE_MUTE_STATUS, bundle);
                    explicitIntent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
                    mContext.sendBroadcast(explicitIntent, PhoneServiceConstants
                            .BROADCAST_PERMISSION_PHONE_SERVICE);
                }
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PSM_SRMSTH_MCONTEXT_OR_BUNDLE_NULL);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method which notifies vehicle related callbacks
     * @param notificationType notification type of callbacks
     */
    private synchronized void notifyVehicleBroadcasts(int notificationType) {
        int vehicleBroadcastCount = mVehicleCallbacks.beginBroadcast();
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_VEHICLE_BROADCAST_COUNT, vehicleBroadcastCount,
                BROADCAST_CALLBACK + vehicleBroadcastCount);
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_BROADCAST_VEHICLE_CALLBACKS_NOTIFICATION_COUNT,
                notificationType,
                NOTIFICATION_TYPE + notificationType);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "broadCastVehicleCallbacks vehicleBroadcastCount = "
                        + vehicleBroadcastCount + NOTIFICATION_TYPE + notificationType);
        for (int i = 0; i < vehicleBroadcastCount; i++) {
            try {
                switch (notificationType) {
                    case PhoneServiceConstants.NotificationType.NOTIFY_THREE_CALL_AVAILABILITY_CHANGED:
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "NOTIFY_THREE_CALL_STATUS");
                        mVehicleCallbacks.getBroadcastItem(i)
                                .activeThreeWayCallAvailabilityChanged(isthreeWayCallAvailable());
                        break;
                    default:
                        sLogerInstance.warn(PhoneServiceLogIds
                                        .PS_PSM_BROADCAST_VEHICLE_CALLBACK_UNHANDLED_NOTIFICATION_TYPE);
                        TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                                UNHANDLED_NOTIFICATION);
                        break;
                }
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_BROADCAST_VEHICLE_CALL_BACKS_REMOTE_EXCEPTION,
                        exception.getMessage(),
                        "PhoneServiceManager broadCastVehicleCallbacks" + exception);
            }
        }
        mVehicleCallbacks.finishBroadcast();
    }

    /**
     * @brief Method which notifies media related callbacks
     * @param notificationType notification type of callbacks
     * @param bundle bundle extras for callbacks
     */
    private synchronized void notifyMediaCallbacks(int notificationType, Bundle bundle) {
        if (mMediaCallbacks != null) {
            int broadcastCount = mMediaCallbacks.beginBroadcast();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "broadcastCount = " + broadcastCount + NOTIFICATION_TYPE + notificationType);
            for (int i = PhoneServiceConstants.DEFAULT_INDEX_ZERO; i < broadcastCount; i++) {
                try {
                    if (notificationType == PhoneServiceConstants.NotificationType
                            .NOTIFY_PHONE_DATA_DOWNLOAD_STATE_CHANGED) {
                        String deviceId
                                = bundle.getString(PhoneServiceConstants.KeyType.KEY_DEVICE_ID);
                        int contactCount
                                = bundle.getInt(PhoneServiceConstants.KeyType.KEY_CONTACTS_COUNT);
                        mMediaCallbacks.getBroadcastItem(i)
                                .notifyPhoneDataDownloadStateChanged(deviceId, contactCount);
                    } else if (notificationType == PhoneServiceConstants.NotificationType
                            .NOTIFY_SIRI_STATUS_TO_MEDIA) {
                        String siriStatus
                                = bundle.getString(PhoneServiceConstants.KEY_SIRI_STATUS);
                        String deviceId
                                = bundle.getString(PhoneServiceConstants.KEY_DEVICE_ID);
                        mMediaCallbacks.getBroadcastItem(i)
                                .notifySiriStatusToMedia(siriStatus, deviceId);
                    } else {
                        sLogerInstance.warn(PhoneServiceLogIds
                                        .PS_PSM_BROADCAST_MEDIA_CALLBACK_UNHANDLED_NOTIFICATION_TYPE,
                                "PhoneServiceManager broadCastMediaCallbacks Unhandled notificationType",
                                "PhoneServiceManager broadCastMediaCallbacks Unhandled notificationType");
                        TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, UNHANDLED_NOTIFICATION);

                    }
                } catch (RemoteException exception) {
                    TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                    sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_BROADCAST_MEDIA_CALL_BACKS_REMOTE_EXCEPTION,
                            exception.getMessage(),
                            "PhoneServiceManager broadCastMediaCallbacks" + exception);
                }
            }
            mMediaCallbacks.finishBroadcast();
        }
    }

    /**
     * @brief Method to set new emergency number based on index
     * @param type index of emergency number to be changed
     * @param changeNumber new emergency number
     */
    private void notifySetEmergencyNumber(int type, String changeNumber) {
        boolean isUpdateNeeded = true;
        boolean isSuccessful = false;
        List<String> emergencyNumbers = new ArrayList<>();
        String emergencyNumber = PhoneServiceConstants.STRING_EMPTY;
        String towingNumber = PhoneServiceConstants.STRING_EMPTY;
        if (PhoneConstants.EMERGENCY_NUMBER_INDEX == type && changeNumber != null
                && !changeNumber.isEmpty() && mEmergencyNumbers != null) {
            towingNumber = mEmergencyNumbers.get(PhoneServiceConstants.TOWING_NUMBER_INDEX);
            emergencyNumber = changeNumber;

        } else if (PhoneConstants.TOWING_NUMBER_INDEX == type && changeNumber != null
                && !changeNumber.isEmpty() && mEmergencyNumbers != null) {
            emergencyNumber = mEmergencyNumbers.get(PhoneServiceConstants.EMERGENCY_NUMBER_INDEX);
            towingNumber = changeNumber;

        } else {
            isUpdateNeeded = false;
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_UPDATE_NOT_NEEDED,
                    "PhoneServiceManager setEmergencyNumbers Update not needed",
                    "PhoneServiceManager setEmergencyNumbers Update not needed");
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Update not needed");
        }
        emergencyNumbers.add(emergencyNumber);
        emergencyNumbers.add(towingNumber);
        if (isUpdateNeeded) {
            try {
                isSuccessful = mPersonalAccountManager.setEmergencyNumbers(emergencyNumbers);
            } catch (JSONException jsonExceptionObj) {
                TraceLog.exceptionLog(JSONEXCEPTION, jsonExceptionObj);
                sLogerInstance.error(PhoneServiceLogIds.PS_PSM_SET_EMERGENCY_NUMBERS_JSON_EXCEPTION_OBJ,
                        jsonExceptionObj.getMessage(), JSONEXCEPTION + jsonExceptionObj);
            }
        }
        if (isSuccessful) {
            notifyPersonalAccountChanged();
        }
    }

    /**
     * @brief Method to reset emergency number based on index
     * @param resetPosition index of emergency number
     */
    private void notifyResetEmergencyNumber(int resetPosition) {
        boolean isUpdateNeeded = true;
        boolean isSuccessful = false;
        List<String> emergencyNumbers = new ArrayList<>();
        String emergencyNumber = PhoneServiceConstants.STRING_EMPTY;
        String towingNumber = PhoneServiceConstants.STRING_EMPTY;
        if (PhoneConstants.EMERGENCY_NUMBER_INDEX == resetPosition && mEmergencyNumbers != null) {
            towingNumber = mEmergencyNumbers.get(PhoneServiceConstants.TOWING_NUMBER_INDEX);
            emergencyNumber = ECallAssistant.getECallEmergencyNumbers(getCountryCode())
                    .get(PhoneServiceConstants.EMERGENCY_NUMBER_INDEX);
        } else if (PhoneConstants.TOWING_NUMBER_INDEX == resetPosition && mEmergencyNumbers != null) {
            emergencyNumber = mEmergencyNumbers.get(PhoneServiceConstants.EMERGENCY_NUMBER_INDEX);
            towingNumber = ECallAssistant.getECallEmergencyNumbers(getCountryCode())
                    .get(PhoneServiceConstants.TOWING_NUMBER_INDEX);
        } else {
            isUpdateNeeded = false;
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_RESET_EMERGENCY_NUMBER_UPDATE_NOT_NEEDED,
                    "PhoneServiceManager resetEmergencyNumber Update not needed",
                    "PhoneServiceManager resetEmergencyNumber Update not needed");
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Update not needed");
        }
        emergencyNumbers.add(emergencyNumber);
        emergencyNumbers.add(towingNumber);
        if (isUpdateNeeded) {
            try {
                isSuccessful = mPersonalAccountManager.setEmergencyNumbers(emergencyNumbers);
            } catch (JSONException jsonExceptionObj) {
                TraceLog.exceptionLog(JSONEXCEPTION, jsonExceptionObj);
                sLogerInstance.error(PhoneServiceLogIds.PS_PSM_RESET_EMERGENCY_NUMBERS_JSON_EXCEPTION_OBJ,
                        jsonExceptionObj.getMessage(), JSONEXCEPTION + jsonExceptionObj);
            }
        }
        if (isSuccessful) {
            notifyPersonalAccountChanged();
        }
    }

    /**
     * @brief Method to notify search request
     * @param deviceId bluetooth device id
     * @param searchText search text
     * @param searchType search type
     */
    private void notifyRequestSearch(String deviceId, String searchText, int searchType) {
        mContactsManager.requestSearch(deviceId, searchText, searchType, getMarketArea());
    }

    /**
     * @brief Method to delete contact data
     * @param deviceId bluetooth device id
     */
    private void notifyDeleteContactData(String deviceId) {
        //remove shortcuts when user has deleted downloaded contacts
        removeShortcutsOnContactsDelete(deviceId);
        mContactsManager.deleteContactsData(deviceId);
    }

    /**
     * @brief Method to delete recent contacts
     * @param deviceId bluetooth device id
     */
    private void notifyDeleteRecentData(String deviceId) {
        TraceLog.entryLog();
        mRecentsManager.deleteRecentsData(deviceId);
        // Information not available will be notified to IPCMS
        // If user has deleted phoneData Recent/Contacts
        if (mDeviceServiceMediaEventListener != null) {
            mDeviceServiceMediaEventListener.notifyInformationNotAvailable(deviceId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set user connected devices
     * @param deviceId bluetooth device id
     */
    private void notifySetUserConnectedDevices(String deviceId) {
        TraceLog.entryLog();
        if (mUserSelectedDevices != null) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "notifySetUserConnectedDevices device id : "
                    + deviceId);
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_M_AUTOCONNECTED_DEVICE_ID, "mUserSelectedDevices");
            for (String checkDeviceId : mUserSelectedDevices) {
                if (checkDeviceId != null && checkDeviceId.equals(deviceId)) {
                    mUserSelectedDevices.remove(deviceId);
                }
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PSM_NSUCD_PS_PSM_NTFY_USR_CNCTD_DVCS_MUSR_SLCTD_DVCS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to clear user connected devices
     */
    private void clearUserConnectedDevices() {
        TraceLog.entryLog();
        if (mUserSelectedDevices != null) {
            mUserSelectedDevices.clear();
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PSM_CUCD_PS_PSM_NTFY_USR_CNCTD_DVCS_MUSR_SLCTD_DVCS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to disconnect audio
     * @param deviceId Contains the device Id.
     */
    private void notifyDisconnectAudio(String deviceId) {
        try {
            if (mDeviceService != null) {
                mDeviceService.disconnectAudio(deviceId);
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_DISCONNECTAUDIO_DEVICESERVICE_NULL,
                        DEVICE_SERVICE_NULL, DEVICE_SERVICE_NULL);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, DEVICESERVICE_NULL);
            }
        } catch (RemoteException exception) {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_DISCONNECTAUDIO_REMOTE_EXCEPTION,
                    exception.getMessage());
            TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
        }
    }

    /**
     * @brief Method to connect audio
     * @param deviceId connected device id
     */
    private void notifyConnectAudio(String deviceId) {
        TraceLog.exitLog();
        try {
            if (mDeviceService != null) {
                mDeviceService.connectAudio(deviceId);
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CONNECTAUDIO_DEVICESERVICE_NULL);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, DEVICESERVICE_NULL);
            }
        } catch (RemoteException exception) {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CONNECTAUDIO_REMOTE_EXCEPTION,
                    exception.getMessage());
            TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method handles events from handler
     * @param type event type
     * @param hashMap hashmap value
     */
    public void notifyPhoneServiceHandler(int type, HashMap hashMap) {
        if (hashMap != null) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "call status Handler type:" + type
                    + ",hashmap:" + hashMap.toString());
            PhoneHandlerData phoneHandlerData;
            switch (type) {
                case PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_SET_EMERGENCY_NUMS:
                    phoneHandlerData = (PhoneHandlerData) hashMap.get(PhoneServiceConstants
                            .PhoneServiceHandlerKeyData.PHONE_SERVICE_SET_EMERGENCY_NUM);
                    notifySetEmergencyNumber(phoneHandlerData.getEmergencyType(),
                            phoneHandlerData.getNewEmergencyNumber());
                    break;
                case PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_RESET_EMERGENCY_NUMS:
                    int index = (int) hashMap.get(PhoneServiceConstants
                            .PhoneServiceHandlerKeyData.PHONE_SERVICE_RESET_EMERGENCY_NUM);
                    notifyResetEmergencyNumber(index);
                    break;
                case PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_REQUEST_SEARCH:
                    phoneHandlerData = (PhoneHandlerData) hashMap.get(PhoneServiceConstants
                            .PhoneServiceHandlerKeyData.PHONE_SERVICE_REQUEST_SEARCH);
                    notifyRequestSearch(phoneHandlerData.getDeviceId(),
                            phoneHandlerData.getSearchText(), phoneHandlerData.getSearchType());
                    break;
                case PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_DELETE_CONTACT_DATA:
                    String deviceId = (String) hashMap.get(PhoneServiceConstants
                            .PhoneServiceHandlerKeyData.PHONE_SERVICE_DELETE_CONTACT_DATA);
                    notifyDeleteContactData(deviceId);
                    break;
                case PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_DELETE_RECENT_DATA:
                    String deviceIdRecent = (String) hashMap.get(PhoneServiceConstants
                            .PhoneServiceHandlerKeyData.PHONE_SERVICE_DELETE_RECENT_DATA);
                    notifyDeleteRecentData(deviceIdRecent);
                    break;
                case PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_DISCONNECT_AUDIO:
                    String deviceIdAudio = (String) hashMap.get(PhoneServiceConstants
                            .PhoneServiceHandlerKeyData.PHONE_SERVICE_DISCONNECT_AUDIO);
                    notifyDisconnectAudio(deviceIdAudio);
                    break;
                case PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_CONNECT_AUDIO:
                    String deviceIdForAudio = (String) hashMap.get(PhoneServiceConstants
                            .PhoneServiceHandlerKeyData.PHONE_SERVICE_CONNECT_AUDIO);
                    notifyConnectAudio(deviceIdForAudio);
                    break;
                case PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_PERFORM_USER_CONNECTION:
                    phoneHandlerData = (PhoneHandlerData) hashMap.get(PhoneServiceConstants
                            .PhoneServiceHandlerKeyData.PHONE_SERVICE_PERFORM_USER_CONNECTION);
                    notifyOnUserConnectAction(phoneHandlerData.getDeviceId(),
                            phoneHandlerData.getConnectedDevicesStatus());
                    break;
                case PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_SET_USER_CONNECTED_DEVICES:
                    phoneHandlerData = (PhoneHandlerData) hashMap.get(PhoneServiceConstants
                            .PhoneServiceHandlerKeyData.PHONE_SERVICE_SET_USER_CONNECTED_DEVICES);
                    notifySetUserConnectedDevices(phoneHandlerData.getDeviceId());
                    break;

                case PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_CALLBACKS:
                    phoneHandlerData = (PhoneHandlerData) hashMap.get(PhoneServiceConstants
                            .PhoneServiceHandlerKeyData.PHONE_SERVICE_BROADCAST_CALLBACKS);
                    notifyBroadcastCallback(phoneHandlerData.getNotificationType(),
                            phoneHandlerData.getNotificationBundle());
                    break;

                case PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_MEDIA_CALLBACKS:
                    phoneHandlerData = (PhoneHandlerData) hashMap.get(PhoneServiceConstants
                            .PhoneServiceHandlerKeyData.PHONE_SERVICE_BROADCAST_MEDIA_CALLBACKS);
                    notifyMediaCallbacks(phoneHandlerData.getNotificationType(),
                            phoneHandlerData.getNotificationBundle());
                    break;

                case PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_VEHICLE_CALLBACKS:
                    phoneHandlerData = (PhoneHandlerData) hashMap.get(PhoneServiceConstants
                            .PhoneServiceHandlerKeyData.PHONE_SERVICE_BROADCAST_VEHICLE_CALLBACKS);
                    notifyVehicleBroadcasts(phoneHandlerData.getNotificationType());
                    break;

                case PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_CALL_STATUS:
                    notifyCallStatusBroadcasts();
                    break;

                default:
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "notifyPhoneServiceHandler:Invalid Event Type");
                    break;
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "hashMap value is null");
            sLogerInstance.warn(PhoneServiceLogIds.PSM_NPSH_PS_PSM_NTFY_PHN_SRVC_HNDLR_HSHMP_VALUE_NULL);
        }
    }

    /**
     * @brief Method to send broadcast to HMI to remove shortcuts
     * @param shortcutIds : shortcut ids to delete
     */
    private void broadcastRemoveShortcutsOnDeviceDeletion(ArrayList<String> shortcutIds) {
        TraceLog.entryLog();
        Intent intent = createExplicitIntent();
        intent.putExtra(PhoneConstants.BUNDLE_DEVICE_DELETE_SHORTCUT_IDS, shortcutIds);
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        mContext.sendBroadcast(intent, PhoneServiceConstants.BROADCAST_PERMISSION_PHONE_SERVICE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to create explicit intent for Phone HMI.
     * @return explicit intent for phone HMI
     */
    private Intent createExplicitIntent() {
        TraceLog.entryLog();
        // Retrieve all Receivers that can match the given intent
        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        PackageManager pm = mContext.getPackageManager();
        List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(intent,
                PhoneServiceConstants.COUNT_ZERO);
        if (resolveInfoList == null || resolveInfoList.size() != PhoneServiceConstants.COUNT_ONE) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, NO_RECEIVER_FOUND);
            sLogerInstance.info(PhoneServiceLogIds
                            .PHONE_SERVICE_NO_RECEIVER_FOUND,
                    NO_RECEIVER_FOUND, NO_RECEIVER_FOUND);
        } else {
            for (ResolveInfo resolveInfo : resolveInfoList) {
                intent = new Intent();
                ComponentName componentName = new
                        ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                        resolveInfo.activityInfo.name);
                intent.setComponent(componentName);
                intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
            }
        }
        TraceLog.exitLog();
        return intent;
    }

    /**
     * @brief Method to save onAppStop status.
     * @param status : true if onAppStop received.
     */
    public void onAppStopStatus(boolean status) {
        TraceLog.entryLog();
        mAppStopStatus = status;
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "onAppStopStatus " + mAppStopStatus);
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_ONAPP_STATUS, status);
        reNotifyBroadcastCallback(mAppStopStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get number from deviceId.
     * @param call : call
     * @return phone number of connected device id.
     */
    public boolean getOwnPhoneNumber(Call call) {
        TraceLog.entryLog();
        boolean isCallFromOwnNumber = false;
        String deviceId = EMPTY_STRING;
        String callDataCallNumber = EMPTY_STRING;
        if (call != null) {
            if (call.getDetails() != null && call.getDetails().getAccountHandle() != null) {
                deviceId = call.getDetails().getAccountHandle().getId();
                callDataCallNumber = formatPhoneNumber(mCallStateManager.getNumberFromCallObject(call));
            } else {
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "call details null");
                sLogerInstance.warn(PhoneServiceLogIds.PSM_GET_OWN_PHONENUMBER_CALL_DETAILS_NULL);
            }
            if (deviceId != null && !deviceId.equals(EMPTY_STRING)) {
                String notifiedNumber = mHashMapNumber.get(deviceId);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "phone number :" + notifiedNumber);
                PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PSM_GET_OWN_PHONENUMBER_NOTIFIED_PHONENUMBER,
                        notifiedNumber, Log.INFO);
                PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PSM_GET_OWN_PHONENUMBER_CALLDATA_PHONENUMBER,
                        callDataCallNumber, Log.INFO);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "calldata number :" + callDataCallNumber);
                if (notifiedNumber != null && notifiedNumber.equals(callDataCallNumber)) {
                    isCallFromOwnNumber = true;
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "phone number not same");
                }
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_CSM_IS_DEVICE_ENABLED_CALL_DATA_IS_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, NULL_CALLDATA);
        }
        sLogerInstance.info(PhoneServiceLogIds
                .PSM_GET_OWN_PHONE_NUMBER_IS_CALL_FROM_OWN_NUMBER, isCallFromOwnNumber);
        TraceLog.exitLog();
        return isCallFromOwnNumber;
    }

    /**
     * @brief Method to broadcast Vr for fake call
     * @param call : call
     */
    public void broadCastVrStatus(Call call) {
        TraceLog.entryLog();
        if (call != null) {
            int callstatus = mCallStateManager.getCallStatusForCallData(call.getState());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "callData.getCallStatus() "
                    + callstatus);
            if (call.getDetails() != null && call.getDetails().getAccountHandle() != null) {
                String deviceId = call.getDetails().getAccountHandle().getId();
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "call_deviceId: " + deviceId);
                if (callstatus == CallData.CALL_STATE_ACTIVE) {
                    mBluetoothHeadsetManager.broadCastVrStatus(true, deviceId);
                } else if (callstatus == CallData.CALL_STATE_TERMINATED) {
                    mBluetoothHeadsetManager.broadCastVrStatus(false, deviceId);
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "else case no status");
                }
            } else {
                TraceLog.log(Log.WARN, PhoneServiceConstants.TAG,
                        "broadCastVrStatus:call.getDetails is null");
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "call is null");
            sLogerInstance.warn(PhoneServiceLogIds.PSM_BROADCAST_VR_STATUS_CALL_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to broadcast Vr for fake call
     * @param call : call
     */
    public void clearFakeCallStatus(Call call) {
        TraceLog.entryLog();
        if (call.getDetails() != null && call.getDetails().getAccountHandle() != null) {
            String deviceId = call.getDetails().getAccountHandle().getId();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "CFCS_call_deviceId: " + deviceId);
            mBluetoothHeadsetManager.broadCastVrStatus(false, deviceId);
        } else {
            TraceLog.log(Log.WARN, PhoneServiceConstants.TAG,
                    "clearFakeCallStatus:call.getDetails is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Notify call State to DMM
     * @param isCallActive : Represents call active state
     */
    public void notifyCallStateToDmm(boolean isCallActive) {
        TraceLog.entryLog();
        if (mDeviceService != null) {
            try {
                mDeviceService.notifyCallStateToDMM(isCallActive);
                sLogerInstance.info(PhoneServiceLogIds.PS_SEND_PHONECALLSTATE_TO_DMM, isCallActive);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PS send phonecallState to DMM"
                        + isCallActive);
            } catch (RemoteException exception) {
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_NOTIFYCALLSTATETODMM_EXCEPTION,
                        exception.getMessage());
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Function used to format the phone number.
     * @param number : Represents phone number
     * @return String : Formatted number
     */
    private String formatPhoneNumber(String number) {
        TraceLog.entryLog();
        String formattedNumber = EMPTY_STRING;
        if (number != null) {
            String digitsOnly = number.replaceAll(REGEX_STRING, EMPTY_STRING);
            if (digitsOnly != null) {
                if (digitsOnly.length() > PhoneServiceConstants.DEFAULT_SIZE_EIGHT) {
                    formattedNumber = digitsOnly.substring(digitsOnly.length() - PhoneServiceConstants
                            .DEFAULT_SIZE_EIGHT);
                } else {
                    formattedNumber = digitsOnly;
                }
            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_FORMAT_PHN_NUMBER_DIGITS_ONLY_IS_NULL);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "formatPhoneNumber -> digitsOnly is null");
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_FORMAT_PHN_NUMBER_IS_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "formatPhoneNumber -> number is null");
        }
        PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PS_CNTCT_DB_HLPR_FORMATTED_PH_NUM,
                formattedNumber, Log.INFO);
        TraceLog.exitLog();
        return formattedNumber;
    }

    /**
     * @brief Function to get vehicle model
     * @return String : Vehicle code
     */
    public String notifyVehicleInfo() {
        TraceLog.entryLog();
        String vehicleModelInfo = EMPTY_STRING;
        if (mVehicleModel == null || mVehicleModel.length() == CONSTANT_VALUE_ZERO) {
            VCString vehicleModelValue = new VCString();
            int status = VehicleConfigManager.getInstance().getString(PhoneServiceConstants.PROXY_VEHICLE_MODEL,
                    vehicleModelValue);
            if (vehicleModelValue.value != null) {
                vehicleModelInfo = checkForVehicleModel(vehicleModelValue.value);
            } else {
                //Do nothing
            }
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "PhoneServiceManager  Error Status" + status);
            sLogerInstance.info(PhoneServiceLogIds.PS_VEHICLE_CONFIG_MANAGER_ERROR_STATUS, status);
            if (vehicleModelInfo != null) {
                mVehicleModel = vehicleModelInfo;
            }
        } else {
            vehicleModelInfo = mVehicleModel;
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "notifyVehicleInfo vehicleModelInfo = " + vehicleModelInfo);
        sLogerInstance.info(PhoneServiceLogIds.PS_VEHICLE_CONFIG_MANAGER_VEH_MODEL_INFO, vehicleModelInfo);
        TraceLog.exitLog();
        return vehicleModelInfo;
    }

    /**
     * @brief Method used to check whether vehicle model is 5211 using model year.
     * @param vehicleModelInfo : vehicle model
     * @return String: updated vehicleModelInfo.
     */
    private String checkForVehicleModel(String vehicleModelInfo) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "vehicle model:: " + vehicleModelInfo);
        sLogerInstance.info(PhoneServiceLogIds.PS_VEHICLE_INITIAL_MODEL, vehicleModelInfo);
        if ((PhoneServiceConstants.VehicleModel.RENEGADE).equals(vehicleModelInfo)) {
            VCByte modelYear = new VCByte();
            int vehicleModelYear = PhoneServiceConstants.VEHICLE_MODEL_YEAR_DEFAULT;
            if (VehicleConfigManager.getInstance() != null) {
                int proxyStatus = VehicleConfigManager.getInstance()
                        .getByte(PhoneServiceConstants.PROXI_MODEL_YEAR, modelYear);
                if (proxyStatus != Error.ERR_SUCCESS) {
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                            "Failure occured while fetching vehicle model");
                    sLogerInstance.warn(PhoneServiceLogIds.PS_PROXY_ERR);
                } else {
                    vehicleModelYear = (int) modelYear.value;
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "Vehicle model year::" + vehicleModelYear);
                    sLogerInstance.info(PhoneServiceLogIds.PS_VEHICLE_MODEL_YEAR, vehicleModelYear);
                }
                //If vehicle model is RENEGADE and model year is 22, then we need to consider
                //it as RENEGADE_MCA.
                if (vehicleModelYear >= PhoneServiceConstants.VEHICLE_MODEL_YEAR_FOR_5211) {
                    vehicleModelInfo = PhoneServiceConstants.VehicleModel.RENEGADE_MCA;
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                        "VehicleConfigManager null");
                sLogerInstance.warn(PhoneServiceLogIds.PS_VEHICLE_VEHICLE_CONFIG_MNGR_NULL);
            }
        } else if ((PhoneServiceConstants.VehicleModel.DT).equals(vehicleModelInfo)) {
            //CACSS-15393: Check Vehicle Model is "DT" AND PROXI_MODEL_YEAR >= 25
            VCByte modelYear = new VCByte();
            int vehicleModelYear = PhoneServiceConstants.VEHICLE_MODEL_YEAR_DEFAULT;
            if (VehicleConfigManager.getInstance() != null) {
                int proxyStatus = VehicleConfigManager.getInstance()
                        .getByte(PhoneServiceConstants.PROXI_MODEL_YEAR, modelYear);
                if (proxyStatus != Error.ERR_SUCCESS) {
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                            "Failure occured while fetching vehicle model DT25");
                    sLogerInstance.warn(PhoneServiceLogIds.PS_PROXY_ERR_DT);
                } else {
                    vehicleModelYear = (int) modelYear.value;
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "Vehicle model year::" + vehicleModelYear);
                    sLogerInstance.info(PhoneServiceLogIds.PS_VEHICLE_MODEL_YEAR_DT, vehicleModelYear);
                }
                //If vehicle model is DT and model year is 25, then we need to consider
                //it as DT25.
                if (vehicleModelYear >= PhoneServiceConstants.VEHICLE_MODEL_YEAR_FOR_DT25) {
                    vehicleModelInfo = PhoneServiceConstants.VehicleModel.DT25;
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                        "VehicleConfigManager null for DT25");
                sLogerInstance.warn(PhoneServiceLogIds.PS_VEHICLE_VEHICLE_CONFIG_MNGR_NULL_DT);
            }
        } else {
            //do nothing
        }

        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "vehicle model checkForVehicleModelYear:: " + vehicleModelInfo);
        sLogerInstance.info(PhoneServiceLogIds.PS_VEHICLE_FINAL_MODEL, vehicleModelInfo);
        TraceLog.exitLog();
        return vehicleModelInfo;
    }

    /**
     * @brief Method used for getting the Ecall proxy value.
     * @return int: Returns the proxy value of Ecall.
     */
    @Override
    public int getSosStatus() {
        TraceLog.entryLog();
        int ecallProxyValue = PhoneServiceConstants.DEFAULT_VALUE;
        VCByte vcEcallProxy = new VCByte();
        if (mVehicleConfigReaderService != null) {
            if (mEcallProxy == null) {
                if (VehicleConfigManager.getInstance() != null) {
                    int canArchitecture = getCanArchitecture();
                    int errorStatus;
                    //Condition to check whether the architecture is PNet or not.
                    if (canArchitecture == PhoneServiceConstants.CanArchitecture.P_NET) {
                        errorStatus = VehicleConfigManager.getInstance().getByte(
                                PhoneServiceConstants.PNET_PROXY_ECALL, vcEcallProxy);
                    } else {
                        errorStatus = VehicleConfigManager.getInstance().getByte(
                                PhoneServiceConstants.PROXY_ECALL, vcEcallProxy);
                    }
                    sLogerInstance.info(PhoneServiceLogIds.PSM_GSS_ERROR_STATUS, errorStatus);
                    // Only if error status is success then only proxy value will be obtained
                    if (errorStatus != Error.ERR_SUCCESS) {
                        sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_GET_SOS_PROXI_FAILURE_OCCURED);
                        TraceLog.log(Log.WARN, PhoneServiceConstants.TAG, "getsosstatus error failure");
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "getsosstatus ERROR SUCCESS");
                        ecallProxyValue = PhoneServiceUtilities.getByteConversion(vcEcallProxy);
                        mEcallProxy = ecallProxyValue;
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Proxi ecall:"
                                + mEcallProxy);
                    }
                } else {
                    sLogerInstance.warn(PhoneServiceLogIds.PSM_GSS_VHCL_CNFG_MNGR_GET_INSTNC_NULL);
                }
            } else {
                ecallProxyValue = mEcallProxy;
                sLogerInstance.warn(PhoneServiceLogIds.PSM_GSS_VEHCL_CNFG_MNGR_GET_INSTNC_NULL);
            }
        }
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_PROXY_SOS_PROXI, ecallProxyValue);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Proxi ecall value:"
                + ecallProxyValue);
        TraceLog.exitLog();
        return ecallProxyValue;
    }

    /**
     * @brief Used to check vehicle model prior to sending data to IPC.
     * @param type : Type of action for IPC
     * @return  boolean : Vehicle model supported for the type or not
     */
    @Override
    public boolean checkVehicleSupportToNotifyIpc(int type) {
        TraceLog.entryLog();
        boolean status = false;
        //Return true if the vehicle supports the IPC operation
        //R1L_Telephony(TEL)_Standard_Functional_Specification_F section TEL8
        switch (type) {
            case PhoneServiceConstants.IpcDataType.MULTICALL:
            case PhoneServiceConstants.IpcDataType.SINGLE_CALL_WL_OR_MX:
            case PhoneServiceConstants.IpcDataType.DOUBLE_CALL_WL_OR_MX:
            case PhoneServiceConstants.IpcDataType.MULTI_PHONE_WL_OR_MX:
            case PhoneServiceConstants.IpcDataType.PHONE_CONNECTED_DISCONNECTED_WL_OR_MX:
            case PhoneServiceConstants.IpcDataType.NO_CLEAR_PHONE_SUPPORT:
                if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.WL)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.COMPASS)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DUV)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.HDCC)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DT)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RU)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DS)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DT25)) {
                    status = true;
                }
                break;
            case PhoneServiceConstants.IpcDataType.IPC_PHONE_INFORMATION_PROXY:
                if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.HDCC)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DT)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RU)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DS)) {
                    status = true;
                }
                break;
            case PhoneServiceConstants.IpcDataType.IPC_PHONE_POPUP_CLUSTER_SETTING:
                if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.HDCC)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DT)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RU)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DS)) {
                    status = true;
                }
                break;
            case PhoneServiceConstants.IpcDataType.MULTI_PHONE_BEV:
                if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.BEV)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DUCATO_MCA)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.PROMASTER)) {
                    status = true;
                }
                break;
            case PhoneServiceConstants.IpcDataType.DEVICE_DATA:
                if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.BEV)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DUCATO_MCA)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.PROMASTER)) {
                    status = true;
                }
                break;
            case PhoneServiceConstants.IpcDataType.DEVICE_DATA_TIPO:
            case PhoneServiceConstants.IpcDataType.IPC_MAKE_CALL_TIPO:
                if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.TIPO)) {
                    status = true;
                }
                break;
            case PhoneServiceConstants.IpcDataType.PHONE_CONNECTED_DISCONNECTED:
                if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.TORO)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.STRADA)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RENEGADE)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RENEGADE_MCA)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.TORO_MCA)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.ARGOX)) {
                    status = true;
                }
                break;
            case PhoneServiceConstants.IpcDataType.BROWSING_LIST:
            case PhoneServiceConstants.IpcDataType.IPC_EXIT_BROWSING:
            case PhoneServiceConstants.IpcDataType.IPC_ACK_PHONE_BROWSING_SUPPORT:
                if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.BEV)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.TORO_MCA)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RENEGADE)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RENEGADE_MCA)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DUCATO_MCA)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.TIPO)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.PROMASTER)) {
                    status = true;
                }
                break;
            case PhoneServiceConstants.IpcDataType.MAKE_CALL:
                if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.BEV)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.TORO_MCA)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DUCATO_MCA)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.TIPO)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.PROMASTER)) {
                    status = true;
                }
                break;
            case PhoneServiceConstants.IpcDataType.BT_VR:
                if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.BEV)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RENEGADE)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RENEGADE_MCA)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.TORO_MCA)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DUCATO_MCA)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.TIPO)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.PROMASTER)) {
                    status = true;
                }
                break;

            case PhoneServiceConstants.IpcDataType.PRIVATE_CALL:
                if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.BEV)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DUCATO_MCA)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.TIPO)) {
                    status = true;
                }
                break;

            case PhoneServiceConstants.IpcDataType.PHONE_REPETITION_MANDATORY:
                if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.BEV)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.STRADA)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.TORO)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.TORO_MCA)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RENEGADE)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RENEGADE_MCA)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.ARGOX)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DUCATO_MCA)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.TIPO)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.PROMASTER)) {
                    status = true;
                }
                break;

            case PhoneServiceConstants.IpcDataType.CALL_LIST:
                if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.BEV)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RENEGADE)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RENEGADE_MCA)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.TORO_MCA)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DUCATO_MCA)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.TIPO)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.PROMASTER)) {
                    status = true;
                }
                break;

            case PhoneServiceConstants.IpcDataType.FAV_LIST:
            case PhoneServiceConstants.IpcDataType.IGNITION_ON_ACTIVE_CALL_INFO:
            case PhoneServiceConstants.IpcDataType.IPC_ACK_PHONE_AND_PHONE_STATUS_SUPPORT:
                //Favorite List notification to IPC is not required for Renegade and ToroMCA.
                if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.BEV)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DUCATO_MCA)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.TIPO)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.PROMASTER)) {
                    status = true;
                }
                break;

            case PhoneServiceConstants.IpcDataType.IPC_INFORMATION_NOT_AVAILABLE:
                if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.BEV)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.TORO_MCA)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RENEGADE)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.RENEGADE_MCA)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.TIPO)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DUCATO_MCA)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.PROMASTER)) {
                    status = true;
                }
                break;

            case PhoneServiceConstants.IpcDataType.IPC_NOTIFY_TELEMATIC_SETTING_CHANGE_WITH_RESULT:
                if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.PROMASTER)) {
                    status = true;
                }
                break;

            case PhoneServiceConstants.IpcDataType.IPC_MULTI_PHONE_ENABLE_SPECIFIC:
                if (notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.WL)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.COMPASS)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DUV)
                        || notifyVehicleInfo().equals(PhoneServiceConstants.VehicleModel.DT25)) {

                    status = true;
                }
                break;

            default:
                //Do nothing.
                break;

        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "vehicle support for IPC " + status);
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_VEHICLE_MODEL_SUPPORT_FOR_IPC, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method To get any projection is active or connecting.
     * @return boolean : returns the connection status of AA/CP.
     */
    @Override
    public boolean checkAnyProjectionActiveOrConnectingStatus() {
        TraceLog.entryLog();
        boolean isAnyProjectionConnectedOrConnecting = false;
        try {
            if (mDeviceService != null && mDeviceService.isProjectionActiveOrRequestOngoingForAnyDevice()) {
                isAnyProjectionConnectedOrConnecting = true;
            } else {
                //Do nothing
            }
        } catch (RemoteException remoteException) {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_IS_PROJECTION_REQUEST_ONGOING_REMOTE_EXCEPTION,
                    remoteException.getMessage());
            TraceLog.exceptionLog(PhoneServiceConstants.TAG, remoteException);
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "getCarPlayConnectionStatus isAnyProjectionConnectedOrConnecting : "
                        + isAnyProjectionConnectedOrConnecting);
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_ANY_PROJECTION_ACTIVE_OR_COONECTING_STTUS,
                isAnyProjectionConnectedOrConnecting);
        TraceLog.exitLog();
        return isAnyProjectionConnectedOrConnecting;
    }

    /**
     * @brief Function to get the last disconnected device id
     * @return int : Device id for last disconnected device
     */
    @Override
    public int getLastDisconnectedDeviceId() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "mLastDisconnectedDeviceId " + mLastDisconnectedDeviceId);
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_LAST_DISCONNECTED_DEVICE,
                mLastDisconnectedDeviceId);
        TraceLog.exitLog();
        return mLastDisconnectedDeviceId;
    }

    /**
     * @brief Method to update projection profile map.
     * @param projectionProfileType : projection type.
     * @param deviceId : Device id of the projection device.
     * @param profileStatus : profile connection status
     */
    public void projectionConnectionStatusChanged(int projectionProfileType,
                                                  String deviceId, int profileStatus) {
        TraceLog.entryLog();
        if (deviceId != null && !deviceId.isEmpty()) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "projectionProfileType" + projectionProfileType + "deviceId" + deviceId);
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_PROJECTION_CONNECTION_STATUS_CHANGE,
                    new Integer[]{projectionProfileType, profileStatus});
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_PROJECTION_CONNECTION_STATUS_CHANGE_DEVICE, deviceId);
            switch (projectionProfileType) {
                case PhoneServiceConstants.ProfileType.KEY_ANDROID_AUTO_PROFILE:
                    projectionConnectionStatus(PhoneServiceConstants.ProfileType.KEY_ANDROID_AUTO_PROFILE, deviceId,
                            profileStatus);
                    break;
                case PhoneServiceConstants.ProfileType.KEY_CAR_PLAY_PROFILE:
                    projectionConnectionStatus(PhoneServiceConstants.ProfileType.KEY_CAR_PLAY_PROFILE, deviceId,
                            profileStatus);
                    break;
                default:
                    break;
            }
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, ANDROID_AUTO_CONNECTION
                    + mAndroidAutoConnectionMap);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mCarPlayConnectionMap : "
                    + mCarPlayConnectionMap);
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_PROJ_CONN_STATUS_CHANGED_AA_CONN_MAP,
                    mAndroidAutoConnectionMap.toString());
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_PROJ_CONN_STATUS_CHANGED_CP_CONN_MAP,
                    mCarPlayConnectionMap.toString());
        } else {
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_PROJ_CONN_STATUS_CHANGED_DEVICE_ID_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update projection profile map.
     * @param projectionProfileType : projection type.
     * @param deviceId : Device id of the projection device.
     * @param profileStatus : profile connection status
     */
    private void projectionConnectionStatus(int projectionProfileType, String deviceId, int profileStatus) {
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "projectionProfileType "
                + projectionProfileType + "profileStatus " + profileStatus);

        if (projectionProfileType == PhoneServiceConstants.ProfileType.KEY_ANDROID_AUTO_PROFILE) {
            if (profileStatus == PhoneServiceConstants.PROJECTION_CONNECTED) {
                mAndroidAutoConnectionMap.clear();
                mAndroidAutoConnectionMap.put(idOfConnectedDevice(deviceId), System.currentTimeMillis());
            } else if (profileStatus == PhoneServiceConstants.PROJECTION_NOT_CONNECTED) {
                mAndroidAutoConnectionMap.remove(deviceId);
            } else {
                //Do nothing.
            }
        } else if (projectionProfileType == PhoneServiceConstants.ProfileType.KEY_CAR_PLAY_PROFILE) {
            if (profileStatus == PhoneServiceConstants.PROJECTION_CONNECTED) {
                mCarPlayConnectionMap.clear();
                mCarPlayConnectionMap.put(idOfConnectedDevice(deviceId), System.currentTimeMillis());
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "notifyCpCall");
                //CACDF-148724 : Fix for notifying carplay call when carplay connected
                if (mDeviceMirroringServiceManager != null) {
                    mDeviceMirroringServiceManager.notifyCpCall();
                }
            } else if (profileStatus == PhoneServiceConstants.PROJECTION_NOT_CONNECTED) {
                mCarPlayConnectionMap.remove(deviceId);
            } else {
                //Do nothing.
            }

        } else if (projectionProfileType == PhoneServiceConstants.ProfileType.KEY_CAR_LIFE_PROFILE) {
            if (profileStatus == PhoneServiceConstants.PROJECTION_CONNECTED) {
                mCarLifeConnectionMap.clear();
                mCarLifeConnectionMap.put(idOfConnectedDevice(deviceId), System.currentTimeMillis());
            } else if (profileStatus == PhoneServiceConstants.PROJECTION_NOT_CONNECTED) {
                mCarLifeConnectionMap.remove(deviceId);
            } else {
                //Do nothing.
            }

        } else {
            //Do nothing.
        }
    }


    /**
     * @brief Function to check if the Car play projection is active for the device
     * @return boolean : True if Car play projection is active, False otherwise
     */
    public boolean isCarPlayProjectionActive() {
        TraceLog.entryLog();
        boolean isActive = false;
        if (mCarPlayConnectionMap != null) {
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CSM_CAR_PLAY_DEVICE_LIST,
                    mCarPlayConnectionMap.size());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deviceList.size() "
                    + mCarPlayConnectionMap.size());
            isActive = mCarPlayConnectionMap.size() > PhoneServiceConstants.DEFAULT_DEVICE_INDEX;
        } else {
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CSM_CAR_PLAY_DEVICE_LIST_EMPTY);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deviceList is null or empty");
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "isActive " + isActive);
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CSM_CAR_PLAY_ACTIVE, isActive);
        TraceLog.exitLog();
        return isActive;
    }

    /**
     * @brief Function to check if the Car life projection is active for the device
     * @return boolean : True if Car life projection is active, False otherwise
     */
    public boolean isCarLifeProjectionActive() {
        TraceLog.entryLog();
        boolean isCarLifeActive = !mCarLifeConnectionMap.isEmpty();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "isCarLifeActive " + isCarLifeActive);
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CSM_CAR_LIFE_ACTIVE, isCarLifeActive);
        TraceLog.exitLog();
        return isCarLifeActive;
    }

    /**
     * @brief Function to check if the Android Auto projection is active for the device
     * @return boolean : True if Android Auto projection is active, False otherwise
     */
    public boolean isAndroidAutoProjectionActive() {
        TraceLog.entryLog();
        boolean isActive = false;
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, ANDROID_AUTO_CONNECTION
                + mAndroidAutoConnectionMap);
        if (mAndroidAutoConnectionMap != null) {
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_ISANDROID_PROJ_ACTIVE_AA_CONN_MAP,
                    mAndroidAutoConnectionMap.toString());
        }
        if (mAndroidAutoConnectionMap != null) {
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CSM_ANDROID_AUTO_DEVICE_LIST,
                    mAndroidAutoConnectionMap.size());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deviceList.size() "
                    + mAndroidAutoConnectionMap.size());
            isActive = mAndroidAutoConnectionMap.size() > PhoneServiceConstants.DEFAULT_DEVICE_INDEX;
        } else {
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CSM_ANDROID_AUTO_DEVICE_LIST_EMPTY);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deviceList is null or empty");
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "isActive " + isActive);
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CSM_ANDROID_AUTO_ACTIVE, isActive);
        TraceLog.exitLog();
        return isActive;
    }

    /**
     * @brief Method to populate car play connection map.
     */
    private void populateCarplayList() {
        List<DeviceData> appleCarplayDeviceList
                =  getConnectedDeviceList(PhoneServiceConstants.ProfileType.KEY_CAR_PLAY_PROFILE);
        mCarPlayConnectionMap.clear();
        if (appleCarplayDeviceList != null && !appleCarplayDeviceList.isEmpty()) {
            for (DeviceData deviceData : appleCarplayDeviceList) {
                String deviceId = deviceData.getDeviceId();
                mCarPlayConnectionMap.put(deviceId, System.currentTimeMillis());
            }
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mCarPlayConnectionMap : "
                + mCarPlayConnectionMap);
        sLogerInstance.info(PhoneServiceLogIds.PS_CALL_STATE_MNGR_CP_CONNECTION_MAP_SIZE,
                mCarPlayConnectionMap.size());
    }

    /**
     * @brief Method to populate car life connection map.
     */
    private void populateCarlifeList() {
        List<DeviceData> carLifeDeviceList
                =  getConnectedDeviceList(PhoneServiceConstants.ProfileType.KEY_CAR_LIFE_PROFILE);
        mCarLifeConnectionMap.clear();
        if (carLifeDeviceList != null && !carLifeDeviceList.isEmpty()) {
            for (DeviceData deviceData : carLifeDeviceList) {
                String deviceId = deviceData.getDeviceId();
                mCarLifeConnectionMap.put(deviceId, System.currentTimeMillis());
            }
        }
        TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "mCarLifeConnectionMap : "
                + mCarLifeConnectionMap);
        sLogerInstance.info(PhoneServiceLogIds.PS_CALL_STATE_MNGR_CL_CONNECTION_MAP_SIZE,
                mCarLifeConnectionMap.size());
    }

    /**
     * @brief Method to get active projection
     * @return int : Projection profile
     */
    public int getActiveProjectionProfile() {
        TraceLog.entryLog();
        int profile = PhoneServiceConstants.KEY_PROJECTION_INVALID;
        try {
            if (mDeviceService != null) {
                profile = mDeviceService.getActiveProjectionProfile();
            } else {
                TraceLog.log(Log.WARN, PhoneServiceConstants.TAG, "mDeviceService is null");
            }
        } catch (RemoteException remoteException) {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_MANAGER_REMOTE_EXCEPTION,
                    remoteException.toString());
            TraceLog.exceptionLog(PhoneServiceConstants.TAG, remoteException);
        }
        TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "mDeviceService projection profile "
                + profile);
        sLogerInstance.info(PhoneServiceLogIds.PSM_DEVICE_SERVICE_INTERFACE_PROJ_PROFILE, profile);
        TraceLog.exitLog();
        return profile;
    }


    /**
     * @brief Method to populate android auto connection map.
     */
    private void populateAndroidAutoList() {
        List<DeviceData> androidAutoDeviceList
                = getConnectedDeviceList(PhoneServiceConstants.ProfileType.KEY_ANDROID_AUTO_PROFILE);
        mAndroidAutoConnectionMap.clear();
        if (androidAutoDeviceList != null && !androidAutoDeviceList.isEmpty()) {
            for (DeviceData deviceData : androidAutoDeviceList) {
                String deviceId = deviceData.getDeviceId();
                mAndroidAutoConnectionMap.put(deviceId, System.currentTimeMillis());
            }
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, ANDROID_AUTO_CONNECTION
                + mAndroidAutoConnectionMap);
        if (!mAndroidAutoConnectionMap.isEmpty()) {
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_POPULATE_CONN_MAP_AA_CONN_MAP,
                    mAndroidAutoConnectionMap.toString());
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_CALL_STATE_MNGR_AA_CONNECTION_MAP_SIZE,
                mAndroidAutoConnectionMap.size());
    }

    /**
     * @brief Device manager notification for projection device status changed
     * @param deviceData : projection device data
     * @param connectionStatus : projection connection status
     */
    private void onPhoneProjectionDeviceStatusChanged(DeviceData deviceData, int connectionStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "onProjectionDeviceUpdate status " + connectionStatus);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, DEVICE_DATA
                + deviceData);
        sLogerInstance.info(PhoneServiceLogIds.PS_CSM_PROJ_LISTNR_DEV_STATUS, connectionStatus);
        if (deviceData != null && connectionStatus == PhoneServiceConstants.PROJECTION_CONNECTED) {
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_PROJ_LISTNR_DEV_STATUS_DATA,
                    deviceData.toString());
            /**
             * CACDF -27473 : Fake id should added to connection list and should be updated with
             *                actual value after the background pairing.
             */
            populateAndroidAutoList();
            populateCarplayList();
            populateCarlifeList();
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Device manager notification for projection device status changed
     * @param addedDeviceData : added projection device data
     * @param removedDeviceData : removed projection device data
     */
    private void onPhoneProjectionDeviceChanged(DeviceData addedDeviceData, DeviceData
            removedDeviceData) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "addedDeviceData : "
                + addedDeviceData);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "removedDeviceData : "
                + removedDeviceData);
        if (addedDeviceData != null) {
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_PROJ_LISTNR_DEV_CHANGE_ADDED_DATA,
                    addedDeviceData.toString());
        }
        if (removedDeviceData != null) {
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_PROJ_LISTNR_DEV_CHANGE_REMOVED_DATA,
                    removedDeviceData.toString());
        }
        /**
         * CACDF -27473 : Fake id should added to connection list and should be updated with
         *                actual value after the background pairing.
         */
        populateAndroidAutoList();
        populateCarplayList();
        populateCarlifeList();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update connection maps.
     */
    public void updateConnectionMapBasedPairedDevices() {
        TraceLog.entryLog();
        Map<String, DeviceData> pairedDeviceListMap = getPairedDeviceList();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "pairedDeviceListMap : "
                + pairedDeviceListMap);
        if (pairedDeviceListMap != null) {
            List<String> pairedDeviceIdList = new ArrayList<>(pairedDeviceListMap.keySet());
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_UPDATE_CONN_MAP_DEVICES_DEVICE_LIST_MAP,
                    pairedDeviceIdList.toString());
            /**
             * CACDF -27473 : Fake id should added to connection list and should be updated with
             *                actual value after the background pairing.
             */
            populateAndroidAutoList();
            populateCarplayList();
            populateCarlifeList();
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "pairedDeviceListMap is null");
            sLogerInstance.warn(PhoneServiceLogIds.PSM_UCMBPD_PAIRED_DVC_LIST_MAP_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update actual device id.
     * @param deviceId : represents the device id.
     * @return String : returns the actual device (ie.bluetooth address)
     */
    private String idOfConnectedDevice(String deviceId) {
        String actualId = deviceId;
        sLogerInstance.info(PhoneServiceLogIds.PS_CALL_STATE_MANAGER_CHECK_DEVICE_ID, deviceId);
        Map<String, DeviceData> pairedDeviceListMap = getPairedDeviceList();
        if (pairedDeviceListMap != null && !pairedDeviceListMap.isEmpty()) {
            DeviceData deviceData = pairedDeviceListMap.get(deviceId);
            //if list doesn't contain device id, then  is considered as fake id
            if (deviceData == null) {
                for (DeviceData data : pairedDeviceListMap.values()) {
                    if (data != null && deviceId != null && deviceId.equals(data.getUsbSerialNumber())) {
                        actualId = data.getDeviceId();
                        sLogerInstance.info(PhoneServiceLogIds.PS_CALL_STATE_MNGR_FAKE_ID_UPDATED);
                        break;
                    }
                }
            } else {
                sLogerInstance.info(PhoneServiceLogIds.PS_CALL_STATE_MNGR_NOT_FAKE_ID);
            }
        } else {
            sLogerInstance.info(PhoneServiceLogIds.PS_CALL_STATE_MNGR_PAIRED_LIST_EMPTY);
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_CALL_STATE_MANAGER_ACTUAL_DEVICE_ID, actualId);
        return actualId;
    }

    /**
     * @brief Function to check if the Android Auto or Carplay projection is active
     * @return boolean : True if projection is active, False otherwise
     */
    @Override
    public boolean isAnyProjectionActive() {
        TraceLog.entryLog();
        boolean projectionActiveStatus = false;
        if (isCarPlayProjectionActive() || isAndroidAutoProjectionActive()) {
            projectionActiveStatus = true;
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "isAnyProjectionActive " + projectionActiveStatus);
        TraceLog.exitLog();
        return projectionActiveStatus;
    }

    /**
     * @brief Overridden function used to get current product enabled Status     *
     * @return boolean : Returns product enabled Status
     */
    @Override
    public boolean getProductEnabledStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return PhoneServiceUtilities.getProductEnabledStatus();
    }

    /**
     * @brief Funtion to initialize the Call and VR status for CAN Signal
     */
    public void setInitialCallVrState() {
        mLastCallstate = CONSTANT_VALUE_ZERO;
        mLastVrstate = CONSTANT_VALUE_ZERO;
    }

    /**
     * @brief Method to set call status to VCPU
     * @param callDataList : list of active calls
     */
    private void notifyCallStateToVcpu(List<CallData> callDataList) {
        TraceLog.entryLog();
        if (callDataList != null && callDataList.size() > PhoneServiceConstants.CALL_LIST_COUNT_ZERO) {
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CALLSTATE_VCPU);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "callDataList.size() " + callDataList.size());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "callDataList " + callDataList);
            int callState;
            int terminateCallCount = PhoneServiceConstants.COUNT_ZERO;
            if (callDataList.size() >= PhoneServiceConstants.COUNT_ONE) {
                for (CallData callData : callDataList) {
                    if (callData != null) {
                        if (callData.getCallStatus() == CallData.CALL_STATE_TERMINATED) {
                            terminateCallCount++;
                        }
                    } else {
                        sLogerInstance.warn(PhoneServiceLogIds
                                .PS_PSM_NOTIFY_CALL_STATE_TO_VCPU_CALL_DATA_IS_NULL);
                    }
                }
                if (callDataList.size() == terminateCallCount) {
                    callState = PhoneServiceConstants.CALL_NOT_ACTIVE;
                } else {
                    callState = PhoneServiceConstants.CALL_ACTIVE;
                }
            } else {
                callState = PhoneServiceConstants.CALL_NOT_ACTIVE;
            }
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "call state - " + callState + "last call state - " + mLastCallstate);
            if (mLastCallstate != callState) {
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CALLSTATE_VCPU, callState);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "inside if loop call state" + callState);
                //fire listener
                mCanSignalCpucomManager.onCanSignalStateReceived(callState, mLastVrstate);
                mLastCallstate = callState;
            }

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set vr status to VCPU
     * @param state : list of active calls
     */
    public void setVrState(int state) {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_VR_STATE_VCPU, state);
        if (mLastVrstate != state) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "call state" + mLastCallstate);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "VR state" + state);
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CALLSTATE_VCPU, state);
            //fire listener
            mCanSignalCpucomManager.onCanSignalStateReceived(mLastCallstate, state);
            mLastVrstate = state;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This class is used to handle TBM call status via Device manager service.
     */
    private class DeviceTbmCallStateEventListener extends ITbmDeviceManagerCallBacks.Stub {

        /**
         * @brief Method used for notifying tbm call state change.
         * @param eCallStatus : Represents the E call status.
         */
        @Override
        public void notifyTbmCallStateChanged(int eCallStatus) throws RemoteException {
            sLogerInstance.info(PhoneServiceLogIds.PS_DM_TBM_CALL_STATE_CHANGED, eCallStatus);
            mIsECallInProgress = eCallStatus;
        }
    }

    /**
     * @brief Method used to get judgement type.
     * @return EJudgmentType : judgement type.
     */
    private EJudgmentType getJudgementType() {
        TraceLog.entryLog();
        EJudgmentType eJudgmentType = EJudgmentType.Type4;
        int countryCode = getCountryCode();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "countryCode:" + countryCode);
        if (countryCode == ECallEmergencyConstants.COUNTRY_CODE_HONG_KONG) {
            eJudgmentType = EJudgmentType.Type1;
        } else {
            //Do nothing
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "eJudgmentType:" + eJudgmentType.ordinal());
        sLogerInstance.info(PhoneServiceLogIds.PSM_JUDGEMENT_TYPE, eJudgmentType.ordinal());
        TraceLog.exitLog();
        return eJudgmentType;
    }

    /**
     * @param action : type of action on call pickup hard key
     * @brief Method to trigger show browsing to IPC on call pickup hard key press
     */
    private void handleShowBrowsingOnCallPickup(int action) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "handleShowBrowsingOnCallPickup : "
                + "action = " + action + ", mVoiceRecognitionStatus = " + mVoiceRecognitionStatus);
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_HNDL_SHW_BROW_ON_CALL_PICKUP_ACTION, action);
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_HNDL_SHW_BROW_ON_CALL_PICKUP_VR_STATUS,
                mVoiceRecognitionStatus);
        if (action == EKeyAction.SHORT_PRESS || action == EKeyAction.LONG_PRESS) {
            if (checkVehicleSupportToNotifyIpc(PhoneServiceConstants.IpcDataType.BROWSING_LIST)) {
                if (mIpcPhoneServiceManager != null & mIpcPhoneServiceManager.isPhoneBrowsingEnabled()) {
                    List<CallData> callDataList = mCallStateManager.getNotifiedCallList();
                    if ((callDataList == null || callDataList.isEmpty())
                            && mVoiceRecognitionStatus == PhoneServiceConstants.VOICE_RECOGNITION_DISCONNECTED) {
                        // If no active call and voice recognition is not active
                        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_HNDL_SHW_BROW_VR_AND_CALL_NOT_ACTIVE);
                        String deviceId = null;
                        // Show browsing infocode is sent to IPC  only for active phone.
                        getActivePhone();
                        deviceId = mActivePhone;
                        notifyShowBrowsing(deviceId);
                        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_HNDL_SHW_BROW_NOTIFY_SHW_BROWSING_DEV_ID,
                                        deviceId);
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                        "handleShowBrowsingOnCallPickup -> send show browsing to IPC");
                    } else {
                        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_HNDL_SHW_BROW_ACTIVE_CALL,
                                "PSM Browsing enabled- call already active - no data send to ipc");
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                "PSM Browsing enabled - call already active - no data send to ipc");
                    }
                } else {
                    sLogerInstance.info(PhoneServiceLogIds.PS_PSM_HNDL_SHW_BROW_NOT_ENABLED,
                            "PSM Browsing enabled");
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mIpcPhoneServiceManager is null or "
                            + "Phone Browsing is not enabled");
                }

            } else {
                sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_HNDL_SHW_BROW_VEHICLE_MODEL_NOT_SUPPORTED,
                        "Vehicle model is not is not supported for Browsing");
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                        "Vehicle model is not is not supported for Browsing");
            }
        } else {
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_HNDL_SHW_BROW_INVALID_ACTION, action);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Invalid action : " + action);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get cp favorite list
     * @return List&lt;FavoriteContactData &gt : Carplay favorite list
     */
    public List<FavoriteContactData> getCpFavoriteList() {
        TraceLog.entryLog();
        mPhoneServiceUtilities.enforcePersonalInfoPermission("PSM getCpFavoriteList");
        List<FavoriteContactData> favoriteContactDataList = new ArrayList<>();
        if (mDeviceMirroringServiceManager != null) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "favoriteListItems ");
            favoriteContactDataList = mDeviceMirroringServiceManager.getCpFavoriteList();
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "favoriteListItems Size = " + favoriteContactDataList.size());
        PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PSM_CP_FAVORITE_LIST,
                favoriteContactDataList.toString(), Log.INFO);
        TraceLog.exitLog();
        return favoriteContactDataList;
    }

    /**
     * @brief Method to get cp recent list
     * @return List&lt;RecentData &gt : Carplay recent list
     */
    public List<RecentData> getCpRecentList() {
        TraceLog.entryLog();
        mPhoneServiceUtilities.enforcePersonalInfoPermission("PSM getCpRecentList");
        List<RecentData> recentDataList = new ArrayList<>();
        if (mDeviceMirroringServiceManager != null) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "recentListItems ");
            recentDataList = mDeviceMirroringServiceManager.getCpRecentList();
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "recentListItems Size = " + recentDataList.size());
        PhoneServiceUtilities.logPrivateData(PhoneServiceLogIds.PSM_CP_RECENT_LIST,
                recentDataList.toString(), Log.INFO);
        TraceLog.exitLog();
        return recentDataList;
    }

    /**
     * @brief method to start cp widget call
     * @param type :0/1 to represent call from favorite/recent
     * @param row : item position
     */
    public void startCpPhoneCallFromWidget(int type, int row) {
        TraceLog.entryLog();
        if (mDeviceMirroringServiceManager != null) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "startCpPhoneCallFromWidget ");
            mDeviceMirroringServiceManager.startCpPhoneCallFromWidget(type, row);
        }
        sLogerInstance.info(PhoneServiceLogIds.PSM_CP_CALL,
                "type " + type + "row " + row);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify the denial of contact sharing
     * @param activeDeviceId : Active device id
     */
    public void notifyContactAccessDenied(String activeDeviceId) {
        TraceLog.entryLog();
        // Information not available will be notified to IPCMS
        // If user has denied phonebook download popup
        if (mDeviceServiceMediaEventListener != null) {
            mDeviceServiceMediaEventListener.notifyInformationNotAvailable(activeDeviceId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to get siri status list
     * @return List&lt;String&gt; Returns List of strings.[0] - Siri Status ; [1] Device Id
     */
    @Override
    public List<String> getSiriActiveStatus() throws RemoteException {
        TraceLog.entryLog();
        List<String> siriDetails = new ArrayList<>();
        if (mActualSiriStatus) {
            siriDetails.add(PhoneConstants.SIRI_STARTED);
            siriDetails.add(mActiveSiriDevice);
        } else {
            siriDetails.add(PhoneConstants.SIRI_ENDED);
            siriDetails.add(mActiveSiriDevice);
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "siriDetails = " + siriDetails.toString());
        sLogerInstance.info(PhoneServiceLogIds.PS_PSM_GET_SIRI_DETAILS_FROM_MEDIA,
                siriDetails.toString());
        TraceLog.exitLog();
        return siriDetails;
    }

    /**
     * @brief Method to check whether the device details received is same
     * @param deviceDetails : DeviceDetails in notification
     * @return boolean : whether device details repeated or not
     */
    private boolean isDeviceDetailsRepeated(DeviceData deviceDetails) {
        TraceLog.entryLog();
        boolean isDeviceDetailsRepeated = true;
        if (deviceDetails != null && deviceDetails.getDeviceId() != null) {
            String deviceId = deviceDetails.getDeviceId();
            if (mIpcPreviousDeviceDataMap.containsKey(deviceId)) {
                DeviceData previousData = mIpcPreviousDeviceDataMap.get(deviceId);
                if (previousData != null) {
                    if ((deviceDetails.getBatteryLevel() != previousData.getBatteryLevel())
                            || (deviceDetails.getSignalStrength() != previousData.getSignalStrength())) {
                        mIpcPreviousDeviceDataMap.put(deviceId, deviceDetails);
                        isDeviceDetailsRepeated = false;
                    } else {
                        isDeviceDetailsRepeated = true;
                    }
                } else {
                    //Do nothing
                }
            } else {
                isDeviceDetailsRepeated = false;
                mIpcPreviousDeviceDataMap.put(deviceId, deviceDetails);
            }
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "isDeviceDetailsRepeated DeviceData = " + deviceDetails.toString());
        } else {
            //Do nothing
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_ISREPEAT_INVALID_DEVICE_DATA);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "PHONE_SERVICE_ISREPEAT_INVALID_DEVICE_DATA");
        }
        sLogerInstance.info(
                PhoneServiceLogIds.PHONE_SERVICE_ISREPEAT_DEVICE_DATA_RETURN, isDeviceDetailsRepeated);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "PHONE_SERVICE_ISREPEAT_DEVICE_DATA_RETURN " + isDeviceDetailsRepeated);
        TraceLog.exitLog();
        return isDeviceDetailsRepeated;
    }

    /**
     * @brief Method to resubscribe to ISM
     */
    public void reSubscribeIsm() {
        TraceLog.entryLog();
        if (mInfotainmentStateManager != null) {
            mInfotainmentStateManager.reSubscribe();
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PSM_INFOTAINMENT_MNGR_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "mInfotainmentStateManager is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check whether projection is top screen or not
     * @return boolean : true if projection is currently shown
     */
    private boolean isProjectionScreenOnTop() {
        TraceLog.entryLog();
        boolean isProjectionScreenOnTop = false;
        try {
            if (mDeviceService != null) {
                isProjectionScreenOnTop = mDeviceService.isProjectionScreenOnTop();
            } else {
                TraceLog.log(Log.WARN, PhoneServiceConstants.TAG, DEVICESERVICE_NULL);
            }
        } catch (RemoteException remoteException) {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_MANAGER_REMOTE_EXCEPTION,
                    remoteException.toString());
            TraceLog.exceptionLog(PhoneServiceConstants.TAG, remoteException);
        }
        sLogerInstance.info(
                PhoneServiceLogIds.PHONE_SERVICE_MANAGER_IS_PROJECTION_SCREEN_SHOWING, isProjectionScreenOnTop);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "PHONE_SERVICE_MANAGER_IS_PROJECTION_SCREEN_SHOWING " + isProjectionScreenOnTop);
        TraceLog.exitLog();
        return isProjectionScreenOnTop;
    }

    /**
     * @brief Method to get  projection DeviceID
     * @return String : deviceId
     */
    private String getActiveProjectionDeviceId() {
        TraceLog.entryLog();
        String deviceId = PhoneServiceConstants.STRING_EMPTY;
        //CACDF-162932 - To avoid the crash occuring due to null value inside hashmap.
        Map<String, Long> carPlayConnectionMap = mCarPlayConnectionMap;
        if (carPlayConnectionMap != null
                && carPlayConnectionMap.size() > PhoneServiceConstants.SIZE_ZERO) {
            if (carPlayConnectionMap.entrySet().iterator().hasNext()) {
                deviceId = carPlayConnectionMap.entrySet().iterator().next().getKey();
                sLogerInstance.info(PhoneServiceLogIds.PS_PSM_CARPLAY_CONNECTED_DEVICE_ID, deviceId);
            }
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "getActiveProjectionDeviceId " + deviceId);
        TraceLog.exitLog();
        return deviceId;
    }

    /**
     *  @brief Function to get the call data list from map.
     *  @return List&lt;CallData&gt;: List of calls.
     */
    @Override
    @Nullable
    public List<CallData> getCurrentCallsFromMap() {
        mPhoneServiceUtilities.enforcePersonalInfoPermission("PSM getCurrentCallsFromMap");
        TraceLog.entryLog();
        List<DeviceData> deviceList = getConnectedDeviceList(
                PhoneServiceConstants.ProfileType.KEY_HFP_PROFILE);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, DEVICELIST + deviceList);
        List<CallData> list = null;
        if (mCallStateManager != null && deviceList != null && !deviceList.isEmpty()) {
            list = mCallStateManager.getCallDataListFromMap();
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_DIAL_CONNECTED_DEVICES_LIST_SIZE_FROM_MAP,
                    deviceList.size());
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_DEVICE_LIST_SIZE_FROM_MAP,
                    deviceList.toString());
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CALL_LIST_SIZE, "DeviceList is null");
        }
        if (list != null) {
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CALL_LIST_SIZE_FROM_MAP, list.size());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Call list " + list.size());
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_PSM_GET_CURRENT_CALL_LIST_IS_NULL_FROM_MAP);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "list is null");
        }
        TraceLog.exitLog();
        return list;
    }

    /**
     * @brief Method used for getting the UniqueCoreSteeringWheel.
     * @return boolean : return UniqueCoreSWC based on feature Id.
     */
    public boolean getUniqueCoreSwc() {
        TraceLog.entryLog();
        boolean uniqueCoreSwc = false;
        if (mPhoneFeatureSetServiceManager != null
                && mPhoneFeatureSetServiceManager.getUniqueCoreSteeringWheel()
                == PhoneServiceConstants.DEFAULT_VALUE_ONE) {
            uniqueCoreSwc = true;
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PhoneServiceManager uniqueSWC :"
                + uniqueCoreSwc);
        PhoneServiceUtilities.setUniqueCoreSteeringWheel(uniqueCoreSwc);
        TraceLog.exitLog();
        return uniqueCoreSwc;
    }

    /**
     * @brief Function to set deviceId and call status to a map For Carplay
     * @param callDataList : Current calls list.
     */
    private void updateCpCallStatusMap(List<CallData> callDataList) {
        TraceLog.entryLog();
        if (isCarPlayProjectionActive()) {
            Map<String, String> callStatus = new ConcurrentHashMap<>();
            String deviceId = getActiveProjectionDeviceId();
            String status = PhoneServiceConstants.CALL_STATUS_IDLE;
            if (callDataList != null && callDataList.size() > PhoneServiceConstants.COUNT_ZERO) {
                int callStatusCp = callDataList.get(PhoneServiceConstants.CALL_LIST_INDEX_ZERO).getCallStatus();
                if (mCallStateManager != null) {
                    status = mCallStateManager.convertCallStatusToString(callStatusCp);
                }
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "updateCpCallStatusMap not null" + status);
            }
            if (!deviceId.isEmpty()) {
                callStatus.put(deviceId, status);
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deviceID is empty" + deviceId);
            }
            setDevicePhoneCallStatusMap(callStatus);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "updateCpCallStatusMap_final" + deviceId + " ::" + status);
            sLogerInstance.info(PhoneServiceLogIds.PS_PSM_CARPLAY_CONNECTED_STATUS, callStatus.toString());
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Carplay Projection Not active");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to manage call audio when siri deactivated..
     */
    public void manageFakeCallAudioInCallActive() {
        if (mCallStateManager != null) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Manage call audio in call active");
            sLogerInstance.info(PhoneServiceLogIds.PS_MANAGE_FAKE_CALL_STATUS_WHEN_CALL_ACTIVE);
            mCallStateManager.manageFakeCallAudioInCallActive();
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mCallStateManager is null");
        }
    }

}
