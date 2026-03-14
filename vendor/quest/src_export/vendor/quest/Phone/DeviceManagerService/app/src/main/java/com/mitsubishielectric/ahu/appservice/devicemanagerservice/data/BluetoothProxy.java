/**
 * @file        BluetoothProxy.java
 * @brief       This file handles the Bluetooth connections.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.app.ActivityManager;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.IBluetooth;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelUuid;
import android.os.RemoteException;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.A2dpConnectionManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.AvrcpConnectionManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.BluetoothManagerCallback;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.BtAvrcpController;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.ConnectionManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.HfpConnectionManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.IConnectionServiceManagerCallbacks;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.IDeviceConnectionStatus;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.IProfileConnectionStatus;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.MapConnectionManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.PbapConnectionManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.PreviousConnectionData;

import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IAvrcpController;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief This file handles the Bluetooth connections.
 */
public class BluetoothProxy {

    /**
     * String constants to indicate Bluetooth UUID
     */
    public static final ParcelUuid UUID_IAP2 = ParcelUuid.fromString(
            "fecacade-afde-cade-defa-cade00000000");
    private static final ParcelUuid UUID_MESSAGE_ACCESS_SERVER = ParcelUuid.fromString(
            "00001132-0000-1000-8000-00805F9B34FB");
    private static final ParcelUuid UUID_MESSAGE_ACCESS_PROFILE = ParcelUuid.fromString(
            "00001134-0000-1000-8000-00805F9B34FB");
    private static final ParcelUuid UUID_PHONE_BOOK_ACCESS_PROFILE = ParcelUuid.fromString(
            "0000112F-0000-1000-8000-00805F9B34FB");
    private static final ParcelUuid UUID_HANDS_FREE_PROFILE = ParcelUuid.fromString(
            "0000111F-0000-1000-8000-00805F9B34FB");
    private static final ParcelUuid UUID_A2DP_PROFILE = ParcelUuid.fromString(
            "0000110A-0000-1000-8000-00805F9B34FB");

    /**
     * Constant for repeating literal 'deviceId = ['.
     */
    private static final String BT_PROXY_DEV_ID = "deviceId = [";

    /**
     * Constant for repeating literal 'deviceId'.
     */
    private static final String BT_PROXY_AUDIO_DEVICE_ID = "deviceId ";

    /**
     * Constant for repeating literal 'Disconnect audio ret '.
     */
    private static final String BT_PRXY_DISCONN_AUDIO_RET = "Disconnect audio ret ";

    /**
     * Constant for repeating literal 'deviceData is null'.
     */
    private static final String BT_PRXY_DEV_DATA_NULL = "deviceData is null";

    /**
     * Constant for repeating literal ' isMaximumHfpConnected - '.
     */
    private static final String BT_PRXY_IS_MAX_HFP_CONN = " isMaximumHfpConnected - ";

    /**
     * Constant for repeating literal 'Bluetooth device is null'.
     */
    private static final String BT_PRXY_BT_DEV_NULL = "Bluetooth device is null";

    /**
     * Constant for literal 'addDisconnectHfpToQueue_'.
     */
    private static final String BTP_ADHTQ = "addDisconnectHfpToQueue_";

    /**
     * Constant for literal ' isMaximumHfpConnectedExcludedDeviceId()_ '.
     */
    private static final String BTP_IMHCED = " isMaximumHfpConnectedExcludedDeviceId()_ ";

    /**
     * Constant for literal 'removeBtSupportingProfiles_'.
     */
    private static final String BTP_RBTSP = "removeBtSupportingProfiles_";

    /**
     * Constant to indicate CTS secure server activity.
     */
    private static final String CTS_ACTIVITY_1 =
            "com.android.cts.verifier.bluetooth.SecureServerActivity";

    /**
     * Constant to indicate CTS secure client activity.
     */
    private static final String CTS_ACTIVITY_2 =
            "com.android.cts.verifier.bluetooth.SecureClientActivity";

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);

    /**
     * Hash map instance of paired BluetoothDevice list
     */
    private static HashMap<String, BluetoothDevice> sBluetoothDeviceListMap = new HashMap<>();

    /**
     * taskinfo size count one.
     */
    private static final int COUNT_ONE = 1;

    /**
     * Hash map instance of searched bluetooth device list map
     */
    private HashMap<String, BluetoothDevice> mFoundBluetoothDeviceListMap = new HashMap<>();

    /**
     * DeviceDataMap(Extended HashMap) instance of paired device list
     */
    private DeviceDataMap mPairedDeviceListMap;

    /**
     * Stores BT address of OOB set device
     */
    private String mOobSetDeviceAddress = DeviceServiceConstants.STRING_EMPTY;

    /**
     * Bluetooth adapter to handle the bluetooth of HU.
     */
    private BluetoothAdapter mBluetoothAdapter;

    /**
     * DeviceId which needs to be connected.
     */
    private String mDeviceNeedToConnectPbap = null;

    /**
     * Authentication wait handler instance
     */
    private Handler mAuthenticationWaitHandler;

    /**
     * Re-authentication handler instance
     */
    private Timer mReauthenticationTimer = null;

    /**
     * Device id of the Current Bonding Device
     */
    private String mCurrentBondingDevice;

    /**
     * String varibale used for storing the connection progress for disconnection called device.
     */
    private String mLostPopupDisconnectionProgress;

    /**
     * Bonding started timer instance
     */
    private Timer mBondingStartedTimer;

    /**
     * Bonded started timer instance
     */
    private Timer mBondedStartedTimer;

    /**
     * Instance for pairing success timer
     */
    private Timer mPairingSuccessTimer;

    /**
     * Instance of PbapConnectionManager to handle all PBAP connection
     */
    private PbapConnectionManager mPbapConnectionManager;

    /**
     * Instance of HfpConnectionManager to handle all HFP connection
     */
    private HfpConnectionManager mHfpConnectionManager;

    /**
     * Instance of MapConnectionManager to handle all MAP connection
     */
    private MapConnectionManager mMapConnectionManager;

    /**
     * Instance of A2dpConnectionManager to handle all A2dp connection
     */
    private A2dpConnectionManager mA2dpConnectionManager;

    /**
     * Instance of AvrcpConnectionManager to handle all AVRCP connection
     */
    private AvrcpConnectionManager mAvrcpConnectionManager;

    /**
     * Instance of BluetoothManagerCallback
     */
    private BluetoothManagerCallback mBluetoothCallbackManager = null;

    /**
     * Holds the device id's of Bluetooth Found Device List
     */
    private ArrayList<DeviceData> mBluetoothFoundDeviceList = new ArrayList<>();

    /**
     * Instance of ConnectionManager
     */
    private ConnectionManager mConnectionManager = null;

    /**
     * Instance of QueueHandler to handle all profile connection
     */
    private BtProfileQueueHandler mBtProfileQueueHandler;

    /**
     * Instance to keep Last Disconnected HFP data
     */
    private PreviousConnectionData mLastDisconnectedHfpData = null;

    /**
     * Map to keep all connection requests but the HMI. The request will be cleared from the map
     * once the response for the request received.
     * key: device profile name
     * value: state DeviceConstants.ConnectionState.CONNECTED and other.
     */
    private Map<String, Integer> mConnectionRequestMap = new ConcurrentHashMap<>();

    /**
     * ArrayList used to save devices in HFP connected map
     */
    private ArrayList<String> mHfpConnectionMapTriggeredFromDm = new ArrayList<>();

    /**
     * Instance of IConnectionServiceManagerCallbacks.
     */
    private IConnectionServiceManagerCallbacks mConnectionServiceManagerCallbacks;

    /**
     * Variable to denote the Bt on status.
     */
    private boolean mBtOnStatus = false;

    /**
     * Variable denotes the HU Name to notify to HMI
     */
    private String mHeadUnitName = DeviceConstants.STRING_EMPTY;

    /**
     * Variable denotes the HU Serial number
     */
    private String mHuSerialNumber = DeviceConstants.STRING_EMPTY;

    /**
     * Variable to check whether device disconnection is by Platform or DM
     */
    private boolean mIsPlatformRequested = false;

    /**
     * Variable to store the device Id of DM requested disconnected device
     */
    private String mDeviceIdDisconnected = DeviceConstants.STRING_EMPTY;

    /**
     * boolean instance to store Contact download data status.
     * true: Downloading with PBAP profile
     */
    private boolean mDownloadData = DeviceConstants.FALSE;

    /**
     * boolean instance to store whether last active details of  projection.
     *
     */
    private boolean mLastProjectionActive = DeviceConstants.FALSE;
    private int mLastProjectionConnectionManagerId = DeviceConstants.INVALID_CONNECTION_TYPE;
    private int mLastProjectionActiveProfile = DeviceConstants.DEFAULT_PROFILE_TYPE;
    private boolean mTbmFailed = false;

    /**
     * Used to keep list ACL connected devices.
     */
    private List<String> mAclConnectedList = new ArrayList<>();

    /**
     * Event Producer object
     */
    private EventProducer mEventProducer;

    /**
     * Time handler for Discovery Mode
     */
    private Handler mDiscoveryModeTimeHandler;

    /**
     * Runnable instance to implement the discovery mode time using handler
     */
    private Runnable mRunnable;

    /**
     * Instance for BT HU name timer
     */
    private Timer mBtHuNameTimer = null;

    /**
     *Variable to denote the Current Discovery Mode status
     */
    private boolean mCurrentDiscoveryModeStatus;

    /**
     * Variable to denote the Tbm Call status.
     */
    private int mTbmCallStatus = DeviceConstants.EPhoneCallStatus.TERMINATED;

    /**
     * Variable to denote the Emergency or Assist call type.
     */
    private int mEcallType = DeviceConstants.EPhoneCallType.NO_CALL;

    /**
     * Variable to keep wired information during eCall.
     */
    private DeviceInformation mECallWiredDeviceInfo;

    /**
     * Variable used to denote pairing progress status.
     */
    private boolean mIsPairingInProgress = false;

    /**
     * Intent that stores the intent received when BOND_NONE notified after re-authentication
     */
    private Intent mReAuthenticateIntent;

    /**
     * Device data of the device whose BOND_NONE notified after re-authentication
     */
    private DeviceData mReAuthenticateDeviceData;

    /**
     * Device id of the device whose BOND_NONE notified after re-authentication
     */
    private String mReAuthenticateDeviceId;

    /**
     * BluetoothDevice whose BOND_NONE notified after re-authentication
     */
    private BluetoothDevice mReAuthenticateDevice;

    /**
     * BluetoothDevice whose BOND_BONDED notified
     */
    private BluetoothDevice mBondedDevice = null;

    /**
     * String to store Bluetooth device id.
     */
    private String mBluetoothAddress;

    /**
     * @brief Constructor for Bluetooth proxy
     */
    public BluetoothProxy(Context context, DeviceDataMap pairedDeviceListMap,
                          BtProfileQueueHandler btProfileQueueHandler, IDeviceConnectionStatus deviceConnectionStatus,
                          IProfileConnectionStatus profileConnectionStatus,
                          IConnectionServiceManagerCallbacks connectionServiceManagerCallbacks,
                          EventProducer eventProducer) {
        mPairedDeviceListMap = pairedDeviceListMap;
        this.mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        this.mA2dpConnectionManager = new A2dpConnectionManager(context, deviceConnectionStatus,
                profileConnectionStatus);
        this.mAvrcpConnectionManager = new AvrcpConnectionManager(context,
                deviceConnectionStatus, profileConnectionStatus);
        this.mPbapConnectionManager = new PbapConnectionManager(context, deviceConnectionStatus,
                profileConnectionStatus);
        this.mHfpConnectionManager = new HfpConnectionManager(context, deviceConnectionStatus,
                profileConnectionStatus);
        this.mMapConnectionManager = new MapConnectionManager(context, deviceConnectionStatus,
                profileConnectionStatus);
        this.mBtProfileQueueHandler = btProfileQueueHandler;
        this.mConnectionServiceManagerCallbacks = connectionServiceManagerCallbacks;
        mEventProducer = eventProducer;
    }

    /**
     * @brief Fetch UUID from BluetoothDevice
     * @param bluetoothDevice : Instance of {@link BluetoothDevice}
     */
    public void fetchUuidsWithSdp(BluetoothDevice bluetoothDevice) {
        if (bluetoothDevice != null) {
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_FETCH_UUIDS_WITH_SDP, bluetoothDevice.getAddress());
            bluetoothDevice.fetchUuidsWithSdp();
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "bluetoothDevice is null");
        }
    }

    /**
     * @brief Method to check whether to broadcast download status.
     * @param deviceId : deviceId of the connecting device.
     * @param marketArea : market area.
     * @param cacheStatus : Cached phonebook status.
     * @return boolean : True for initiate broadcast.
     */
    public boolean checkPbapConnectionValidity(String deviceId, int marketArea,
                                               boolean cacheStatus) {
        return mPbapConnectionManager
                .checkPbapConnectionValidity(deviceId, marketArea, cacheStatus);
    }

    /**
     * @brief initialize method to start device manger sequence.
     */
    public void initializeDeviceManager() {
        TraceLog.entryLog();
        if (mBluetoothCallbackManager == null) {
            mBluetoothCallbackManager = new BluetoothManagerCallback();
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "mBluetoothCallbackManager is not null");
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_BLUETOOTH_CALL_BACK_MANAGER_NOT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set ECU serial number
     */
    public void getEcuSerialNumber() {
        TraceLog.entryLog();
        // Compare HU name from platform and DM database
        if (mBluetoothAdapter != null && mBluetoothAdapter.getName() != null
                && !mBluetoothAdapter.getName().equals(mConnectionServiceManagerCallbacks.getHuName())) {
            fetchEcuSerialNumber();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to fetch ECU serial number from vehicle config service
     */
    public void fetchEcuSerialNumber() {
        TraceLog.entryLog();
        if (mHuSerialNumber.isEmpty()) {
            VCString ecuSerialNumber = new VCString();
            int status = VehicleConfigManager.getInstance().getString(DeviceServiceConstants.ECU_SERIAL_NUMBER,
                    ecuSerialNumber);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "BP Error Status" + status);
            sLogUtility.info(DeviceManagerServiceLogIds.BP_HU_SERIAL_NUMBER_ERROR_STATUS, status);
            if (ecuSerialNumber.value != null) {
                mHuSerialNumber = ecuSerialNumber.value;
            }
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "BP_ECU_Serial_Number" + mHuSerialNumber);
        sLogUtility.info(DeviceManagerServiceLogIds.BP_HU_SERIAL_NUMBER, mHuSerialNumber);
        /*Checks whether the last character of ECU serial number is a digit or not. This is done
        to distinguish if serial number written in HU or not as per the confirmation from Sanda
        team in CACWF-186.*/
        int huSerialNumberLength = mHuSerialNumber.length();
        if (huSerialNumberLength > DeviceServiceConstants.DEFAULT_VALUE
                && Character.isDigit(mHuSerialNumber
                .charAt(huSerialNumberLength - DeviceServiceConstants.DEFAULT_VALUE_ONE))) {
            setHeadUnitName(mHuSerialNumber);
        } else {
            sLogUtility.info(DeviceManagerServiceLogIds.BP_HU_SERIAL_NUMBER_NOT_AVAILABLE);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "PSM_ECU_Serial_Number_Not_Available");
            mHeadUnitName = mBluetoothAdapter.getName();
            mEventProducer.notifyHeadUnitName(mHeadUnitName);
            mHuSerialNumber = DeviceConstants.STRING_EMPTY;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set HeadUnitName
     * @param huSerialNumber : ECU serial number
     */
    private void setHeadUnitName(String huSerialNumber) {
        TraceLog.entryLog();
        String huName = DeviceServiceConstants.STRING_EMPTY;
        if (mBluetoothAdapter != null) {
            huName = mBluetoothAdapter.getName();
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "BP_HUName_AOSP: " + huName + " BP_HUName_DM: " + mHeadUnitName);
        sLogUtility.info(DeviceManagerServiceLogIds.BP_HU_NAME_AOSP,
                "BP_HUName_AOSP: " + huName + " BP_HUName_DM: " + mHeadUnitName);
        String lastSixDigits;
        //HU name should be Uconnect-XXXXXX, where XXXXXX is the last six digits of ECU serial number
        if (huSerialNumber.length() > DeviceServiceConstants.DEFAULT_VALUE_SIX) {
            lastSixDigits = huSerialNumber
                    .substring(huSerialNumber.length() - DeviceServiceConstants.DEFAULT_VALUE_SIX);
        } else {
            lastSixDigits = huSerialNumber;
        }
        String updatedHuName;
        if (!huName.contains(lastSixDigits)) {
            if (!lastSixDigits.isEmpty()) {
                updatedHuName = huName + DeviceServiceConstants.HYPHEN_SYMBOL + lastSixDigits;
            } else {
                updatedHuName = huName;
            }
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "BP_Updated_HU_Name" + updatedHuName);
            sLogUtility.info(DeviceManagerServiceLogIds.BP_HU_UPDATED_NAME, updatedHuName);
            if (mBluetoothAdapter != null) {
                //Set HU name to DM Database
                mConnectionServiceManagerCallbacks.setHuName(updatedHuName);
                mBluetoothAdapter.setName(updatedHuName);
                if (!updatedHuName.equals(mBluetoothAdapter.getName())) {
                    sLogUtility.info(DeviceManagerServiceLogIds.BP_ADAPTER_NAME_AND_DM_HU_NAME_NOT_EQUAL);
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "BT Adapter and HU name not equal");
                    cancelBtHuNameTimer();
                    startBtHuNameTimer();
                } else {
                    mHeadUnitName = mBluetoothAdapter.getName();
                    sLogUtility.info(DeviceManagerServiceLogIds.BP_HU_NAME_TO_HMI,
                            "Not_from_Timer_HUName: " + mHeadUnitName);
                    mEventProducer.notifyHeadUnitName(mHeadUnitName);
                }
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "HU Name Contains Six digits");
            sLogUtility.info(DeviceManagerServiceLogIds.BP_HU_NAME_CONTAINS_SN_SIX_DIGITS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to start HU name timer
     */
    public void startBtHuNameTimer() {
        TraceLog.entryLog();
        //100ms Timer
        mBtHuNameTimer = new Timer();
        mBtHuNameTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                mHeadUnitName = mBluetoothAdapter.getName();
                sLogUtility.info(DeviceManagerServiceLogIds.BP_HU_NAME_TO_HMI,
                        "From_Timer: " + mHeadUnitName);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "Timer_Notify_HU_Name: " + mHeadUnitName);
                mEventProducer.notifyHeadUnitName(mHeadUnitName);
                cancelBtHuNameTimer();
            }
        }, DeviceServiceConstants.CONST_BT_HU_NAME_TIMEOUT);
        TraceLog.exitLog();
    }

    /**
     * @brief Cancel HU name timer
     */
    public void cancelBtHuNameTimer() {
        TraceLog.entryLog();
        if (mBtHuNameTimer != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mBtHuNameTimer_Cancelled");
            sLogUtility.info(DeviceManagerServiceLogIds.BP_HU_NAME_TIMER_CANCELLED);
            mBtHuNameTimer.cancel();
            mBtHuNameTimer.purge();
            mBtHuNameTimer = null;
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mBtHuNameTimer_Null");
            sLogUtility.info(DeviceManagerServiceLogIds.BP_HU_NAME_TIMER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to fetch ECU serial number when ISM full state notified
     */
    public void fetchEcuSerialNumberIfEmpty() {
        TraceLog.entryLog();
        if (mBluetoothAdapter != null && mBluetoothAdapter.getName() != null
                && !mBluetoothAdapter.getName().contains(DeviceServiceConstants.HYPHEN_SYMBOL)) {
            fetchEcuSerialNumber();
        } else {
            sLogUtility.info(DeviceManagerServiceLogIds.BP_HU_NAME_CONTAINS_SERIAL_NUMBER);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "HU Name already Contains ECU Serial Number");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set PBAP download status.
     * @param status : Download status
     */
    public void setPbapDownloadStatus(boolean status) {
        this.mDownloadData = status;
    }

    /**
     * Return whether while downloading data with PBAP profile.
     * @return true: while downloading
     */
    public boolean isPbapDownloading() {
        return this.mDownloadData;
    }

    /**
     * Return found Bluetooth device list.
     * @return Found Bluetooth device list.
     */
    public  ArrayList<DeviceData> getBluetoothFoundDeviceList() {
        return new ArrayList<>(this.mBluetoothFoundDeviceList);
    }

    /**
     * @brief Method used to set the connection manager object.
     * @param connectionManager : Instance of Connection manager
     */
    public void setConnectionManager(ConnectionManager connectionManager) {
        this.mConnectionManager = connectionManager;
    }

    /**
     * @brief Function to get the connection status of a particular device
     * @param  deviceId : deviceId of the device
     * @return int : Connection status
     */
    private int getConnectionStatus(String deviceId, int profileType) {
        return DeviceUtility.getConnectionStatus(mPairedDeviceListMap.getDeviceData(deviceId), profileType);
    }

    /**
     * @brief Method used to check and return the device details from connection request MAP
     * @param deviceIdProfileName : Device details
     * @return String : device details.
     */
    public String getContainsConnectionRequestKey(String deviceIdProfileName) {
        String deviceProfileName = null;
        for (String entry : mConnectionRequestMap.keySet()) {
            if (entry.contains(deviceIdProfileName)) {
                deviceProfileName = entry;
                break;
            }
        }
        return deviceProfileName;
    }

    /**
     * @brief Method used to check and return the device details from connection request MAP.
     * @param profile  : Device Connection profile.
     * @param deviceId : DeviceId of the device.
     * @return String : device details.
     */
    public String getContainsConnectionRequestKey(int profile, String deviceId) {
        String profileName = DeviceUtility.getProfileTypeId(profile);
        String deviceIdProfileNameAllParams = concatDeviceIdProfileName(deviceId, profileName, false,
                DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL,
                false, false, DeviceServiceConstants.STRING_EMPTY);
        String deviceIdProfileName = getDeviceIdProfileNameConcatinated(deviceIdProfileNameAllParams);
        return getContainsConnectionRequestKey(deviceIdProfileName);
    }

    /**
     * @brief Method used to remove a data from connection request MAP
     * @param deviceProfileName : device details
     */
    public void removeConnectionRequest(String deviceProfileName) {
        if (mConnectionRequestMap.containsKey(deviceProfileName)) {
            this.mConnectionRequestMap.remove(deviceProfileName);
        }
    }

    /**
     * @brief Method used to add bluetooth device to paired device list MAP
     * @param deviceAddress : key
     * @param bluetoothDevice : value
     */
    public void addBluetoothDevice(String deviceAddress, BluetoothDevice bluetoothDevice) {
        sBluetoothDeviceListMap.put(deviceAddress, bluetoothDevice);
    }

    /**
     * @brief Function used to get device object from device id
     * @param deviceId : Bluetooth device ID
     * @return BluetoothDevice : Instance of BluetoothDevice
     */
    public BluetoothDevice getDeviceFromId(String deviceId) {
        TraceLog.entryLog();
        BluetoothDevice device = sBluetoothDeviceListMap.get(deviceId);
        if (device == null && mBluetoothAdapter != null && BluetoothAdapter.checkBluetoothAddress(deviceId)) {
            device = mBluetoothAdapter.getRemoteDevice(deviceId);
        }
        TraceLog.exitLog();
        return device;
    }

    /**
     * @brief Method used to remove a BT device from paired device list MAP.
     * @param deviceAddress : key
     * @return boolean : Status for the same.
     */
    public boolean removeBluetoothDevice(String deviceAddress) {
        boolean result = false;
        if (sBluetoothDeviceListMap.containsKey(deviceAddress)) {
            sBluetoothDeviceListMap.remove(deviceAddress);
            result = true;
        }
        return result;
    }

    /**
     * @brief Method used to remove the connected device details from pending MAP
     */
    public void removeAllDevicesConnectedStatusFromProfileMap() {
        mBtProfileQueueHandler.removeAllDevicesConnectedStatusFromProfileMap();
    }

    /**
     * @brief Method used tocheck if user requested action.
     * @param deviceIdProfileName : Device details
     * @return boolean : Status
     */
    public boolean getIsUserRequest(String deviceIdProfileName) {
        return mBtProfileQueueHandler.getIsUserRequest(deviceIdProfileName);
    }

    /**
     * @brief Method to process map on onprofileStatusChanged method
     * @param deviceId : Address of a device
     * @param profileName : Profile name
     */
    public void processMapOnStatusChange(String deviceId, String profileName, boolean isNotInProgressConfirmed) {
        mBtProfileQueueHandler.processMapOnStatusChange(deviceId, profileName, isNotInProgressConfirmed);
    }

    /**
     * @brief Method to get currently processing item from queue
     * @return String :  current processing item
     */
    public String getConnectionProgress() {
        return mBtProfileQueueHandler.getConnectionProgress();
    }

    public String getDeviceIdProfileNameConcatinated(String deviceIdProfileNameRequestType) {
        return mBtProfileQueueHandler.getDeviceIdProfileNameConcatinated(deviceIdProfileNameRequestType);
    }

    /**
     * @brief  This method will concat device id, profile name and is projection auto connection
     *          and return merged string
     * @param  deviceId : Address of a device
     * @param  profileName :  Profile name
     * @param isProjectionAutoConnection : true if projection auto connection request else false
     * @param projectionRequestType : Request type selected
     * @param isUserRequested : true if the request is initiated by the user, else false
     * @param lastModeRequest : boolean denote if the request is from last mode or not
     * @param lastActiveCapability : String denotes last active capability
     * @return String : It will return concat of device id and profile name
     */
    public String concatDeviceIdProfileName(String deviceId, String profileName, boolean
            isProjectionAutoConnection, String projectionRequestType, boolean isUserRequested, boolean
            lastModeRequest, String lastActiveCapability) {
        return mBtProfileQueueHandler.concatDeviceIdProfileName(deviceId, profileName,
                isProjectionAutoConnection, projectionRequestType, isUserRequested, lastModeRequest,
                lastActiveCapability);
    }

    /**
     * @brief Method to check pending items available in the queue.
     * @return boolean : true - If pending items available, false if no pending items available.
     */
    public boolean isPendingQueueItems() {
        return mBtProfileQueueHandler.isPendingQueueItems();
    }

    /**
     * @brief Method to get AutoConnection
     * @return boolean :  AutoConnection status
     */
    public boolean isAutoConnection() {
        return mBtProfileQueueHandler.isAutoConnection();
    }

    /**
     * @brief Method to set mAutoConnection
     * @param  autoConnection : Boolean -  AutoConnection status
     */
    public void setAutoConnection(boolean autoConnection) {
        mBtProfileQueueHandler.setAutoConnection(autoConnection);
    }

    /**
     * @brief This method will remove devices from queue
     * @param deviceId : Address of a device
     */
    public void removeDevicesFromMap(String deviceId, int connectionManagerId) {
        mBtProfileQueueHandler.removeDevicesFromMap(deviceId, connectionManagerId);
    }

    /**
     * @brief  This method will return device Id.
     * @param  deviceIdProfileName : Concat string contains device id and profile name.
     * @return String : Address of the device
     */
    public String getDeviceId(String deviceIdProfileName) {
        return mBtProfileQueueHandler.getDeviceId(deviceIdProfileName);
    }

    /**
     * @brief Check the BT ON/OFF status and BT connection request to queue.
     * @param deviceId : Device ID of device
     * @param profile : BT profile for connection
     * @param connectionStatus : Connect/Disconnect request
     * @param isUserRequested : true if requested from user
     * @return true if request is called
     */
    private boolean checkBtAndAddToQueue(String deviceId, String profile, int connectionStatus,
                                         boolean isUserRequested) {
        boolean isRequestCalled = false;
        if (getBtOnStatus()) {
            addConnectionRequestToQueue(deviceId, profile, connectionStatus, false,
                    DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL, isUserRequested,
                    false, DeviceServiceConstants.CONST_EMPTY);
            isRequestCalled = true;
        }
        return isRequestCalled;
    }

    /**
     * @brief Method to connect A2dp profile of a device
     * @param deviceId : address of a device
     * @param isUserRequested : true if request is user requested, else false
     * @return boolean : Bt-ON status.
     */
    public boolean addConnectA2dpToQueue(String deviceId, boolean isUserRequested) {
        return checkBtAndAddToQueue(deviceId, DeviceServiceConstants.PROFILE_TYPE_A2DP,
                DeviceConstants.ConnectionState.CONNECTED, isUserRequested);
    }

    /**
     * @brief Method to connect Avrcp profile of a device
     * @param deviceId : address of a device
     * @param isUserRequested : true if request is user requested, else false
     * @return boolean : Bt-ON status.
     */
    public boolean addConnectAvrcpToQueue(String deviceId, boolean isUserRequested) {
        return checkBtAndAddToQueue(deviceId, DeviceServiceConstants.PROFILE_TYPE_AVRCP,
                DeviceConstants.ConnectionState.CONNECTED, isUserRequested);
    }

    /**
     * @brief Method to connect Hfp profile of a device
     * @param deviceId : address of a device
     * @param isUserRequested : true if request is user requested, else false
     * @return boolean : Bt-ON status.
     */
    public boolean addConnectHfpToQueue(String deviceId, boolean isUserRequested) {

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "addConnectHfpToQueue_" + BT_PROXY_DEV_ID + deviceId + "], isUserRequested = ["
                + isUserRequested + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_ADD_CONNECT_HFP_TO_QUEUE,
                deviceId + " " + isUserRequested);
        return checkBtAndAddToQueue(deviceId, DeviceServiceConstants.PROFILE_TYPE_HFP,
                DeviceConstants.ConnectionState.CONNECTED, isUserRequested);
    }

    /**
     * @brief : Method to add a connection request to Bt queue handler
     * @param profileName : Profile name to be connected
     * @param finalStatus : Final status
     * @param deviceId : Device id as string
     * @param isProjectionAutoConnection : true is request is projection autoconnection else false.
     * @param connectionRequestType : connection request type as string
     * @param isUserRequested : true if request is user requested, else false
     */
    public void addConnectionRequestToQueue(String deviceId, String profileName,
                                             int finalStatus, boolean isProjectionAutoConnection,
                                             String connectionRequestType, boolean isUserRequested,
                                             boolean isLastModeRequest, String lastActiveCapability) {

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "addConnectionRequestToQueue_" + BT_PROXY_DEV_ID + deviceId

                + "], profileName = [" + profileName + "], finalStatus = [" + finalStatus
                + "], isProjectionAutoConnection = [" + isProjectionAutoConnection
                + "], connectionRequestType = [" + connectionRequestType + "], isUserRequested = ["
                + isUserRequested + "], isLastModeRequest = [" + isLastModeRequest + "], lastActiveCapability = ["
                + lastActiveCapability + "]");
        mBtProfileQueueHandler.addToQueue(deviceId, profileName,
                finalStatus, isProjectionAutoConnection, connectionRequestType, isUserRequested,
                isLastModeRequest, lastActiveCapability);
    }

    /**
     * @brief Method to connect Map profile of a device
     * @param deviceId : address of a device
     * @param isUserRequested : true if request is user requested, else false
     * @return boolean : Bt-ON status.
     */
    public boolean addConnectMapToQueue(String deviceId, boolean isUserRequested) {
        return checkBtAndAddToQueue(deviceId, DeviceServiceConstants.PROFILE_TYPE_MAP,
                DeviceConstants.ConnectionState.CONNECTED, isUserRequested);
    }

    /**
     * @brief Method to connect Pbap profile of a device
     * @param deviceId : address of a device
     * @param isUserRequested : true if request is user requested, else false
     * @return boolean : Bt-ON status.
     */
    public boolean addConnectPbapToQueue(String deviceId, boolean isUserRequested) {
        return checkBtAndAddToQueue(deviceId, DeviceServiceConstants.PROFILE_TYPE_PBAP,
                DeviceConstants.ConnectionState.CONNECTED, isUserRequested);
    }

    /**
     * @brief Method to disconnect A2dp profile of a device
     * @param deviceId : address of a device
     * @return boolean : Bt-ON status.
     */
    public boolean addDisconnectA2dpToQueue(String deviceId) {
        return checkBtAndAddToQueue(deviceId, DeviceServiceConstants.PROFILE_TYPE_A2DP,
                DeviceConstants.ConnectionState.DISCONNECTED, false);
    }

    /**
     * @brief Method to disconnect Avrcp profile of a device
     * @param deviceId : address of a device
     * @return boolean : Bt-ON status.
     */
    public boolean addDisconnectAvrcpToQueue(String deviceId) {
        return checkBtAndAddToQueue(deviceId, DeviceServiceConstants.PROFILE_TYPE_AVRCP,
                DeviceConstants.ConnectionState.DISCONNECTED, false);
    }

    /**
     * @brief Method to disconnect Hfp profile of a device
     *  @param deviceId : address of a device
     * @return boolean : Bt-ON status.
     */
    public boolean addDisconnectHfpToQueue(String deviceId) {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,  BTP_ADHTQ + BT_PROXY_DEV_ID + deviceId + "]");

        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_ADD_DISCONNECT_HFP_TO_QUEUE, deviceId);
        return checkBtAndAddToQueue(deviceId, DeviceServiceConstants.PROFILE_TYPE_HFP,
                DeviceConstants.ConnectionState.DISCONNECTED, false);
    }

    /**
     * @brief Method to disconnect Pbap profile of a device
     * @param deviceId : address of a device
     * @return boolean : Bt-ON status.
     */
    public boolean addDisconnectPbapToQueue(String deviceId) {
        return checkBtAndAddToQueue(deviceId, DeviceServiceConstants.PROFILE_TYPE_PBAP,
                DeviceConstants.ConnectionState.DISCONNECTED, false);
    }

    /**
     * @brief Method to disconnect Map profile of a device
     * @return boolean : Bt-ON status.
     */
    public boolean checkPbapConnectionRequired() {
        boolean status = false;
        if (!(mHfpConnectionManager.getHfpConnectionMap().size()
                > DeviceServiceConstants.ARRAY_INDEX_TWO
                && mConnectionServiceManagerCallbacks.isMultiPhoneSupportEnabled())) {
            status = true;
        }
        return status;
    }

    /**
     * @brief Method used to remove pending messages from mPendingMessageMap
     * @param device : BluetoothDevice
     */
    public void removePendingMessagesFromMap(BluetoothDevice device) {
        mMapConnectionManager.removePendingMessagesFromMap(device);
    }

    /**
     * @brief Method used to notify when the A2dp connection triggered.
     * @param deviceId : DeviceId of the current device.
     */
    public void notifyA2dpConnectionCalled(String deviceId) {
        TraceLog.entryLog();
        //CACDF- 45067 - Need to check whether a2dp is in connected state.
        if (mAvrcpConnectionManager != null && mA2dpConnectionManager != null
                && deviceId != null
                && mA2dpConnectionManager.getA2dpConnectionMap() != null
                && mA2dpConnectionManager.getA2dpConnectionMap().containsKey(deviceId)
                && mAvrcpConnectionManager.getAvrcpConnectionMap() != null
                && !mAvrcpConnectionManager.getAvrcpConnectionMap().containsKey(deviceId)) {
            //Cancel Timer and clear connection progress to process next connection request
            clearConnectionProgress();
            addDisconnectA2dpToQueue(deviceId);
            if (!isLastDisconnectedHfpDataNull()) {
                getLastDisconnectedHfpAndA2dpData().setA2dpConnected(false);
                getLastDisconnectedHfpAndA2dpData().setA2dpDeviceId(null);
            }
        } else {
            //Do Nothing.
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check whether A2dp and Avrcp is connected for the deviceId.
     * @param deviceId : DeviceId of the current device.
     * @return boolean : true if both A2dp and Avrcp connected for the deviceId else false
     */
    public boolean isBtsaConnected(String deviceId) {
        TraceLog.entryLog();
        boolean isConnected = false;
        if (mAvrcpConnectionManager != null && mA2dpConnectionManager != null
                && deviceId != null
                && mA2dpConnectionManager.getA2dpConnectionMap() != null
                && mA2dpConnectionManager.getA2dpConnectionMap().containsKey(deviceId)
                && mAvrcpConnectionManager.getAvrcpConnectionMap() != null
                && mAvrcpConnectionManager.getAvrcpConnectionMap().containsKey(deviceId)) {
            isConnected = true;
        }
        TraceLog.log(DeviceServiceConstants.TAG, "Is_Btsa_Connected : " + isConnected);
        sLogUtility.info(DeviceManagerServiceLogIds.BP_IS_BTSA_CONNECTED, isConnected);
        TraceLog.exitLog();
        return isConnected;
    }

    /**
     * @brief Method to disconnect Map profile of a device
     * @param deviceId : address of a device
     * @return boolean : Bt-ON status.
     */
    public boolean addDisconnectMapToQueue(String deviceId) {
        return checkBtAndAddToQueue(deviceId, DeviceServiceConstants.PROFILE_TYPE_MAP,
                DeviceConstants.ConnectionState.DISCONNECTED, false);
    }

    /**
     * @brief : This method will called when a bluetooth device is found
     * @param bluetoothDevice : Instance of BluetoothDevice
     * @return true:added false:not added
     */
    public boolean notifyFoundBluetoothDevice(BluetoothDevice bluetoothDevice) {
        TraceLog.entryLog();
        boolean added = false;
        if (bluetoothDevice != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "Bluetooth_Device_Type" + bluetoothDevice.getType()
                            + "Bluetooth_Device_Name" + bluetoothDevice.getName());
            sLogUtility.info(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_DEVICE_START_ACTION_DEVICE_FOUND_DEVICE_TYPE, bluetoothDevice.getType());
            // CACAQ-10634 : Removal of Low energy devices from device inquiry list
            // CACDF-70078 : if device is paired and doesn't support HFP & BTSA, then device can be
            // listed in inquiry list.
            if (bluetoothDevice.getType() != DeviceServiceConstants.LOW_ENERGY_DEVICE) {
                if (!mFoundBluetoothDeviceListMap.containsKey(bluetoothDevice.getAddress())
                        && (!mPairedDeviceListMap.containsKey(bluetoothDevice.getAddress())
                        || isProjectionOnlySupport(bluetoothDevice.getAddress()))) {
                    mFoundBluetoothDeviceListMap.put(bluetoothDevice.getAddress(), bluetoothDevice);
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "ACTION_FOUND - Device Name: "
                            + bluetoothDevice.getName() + " Device Address:" + bluetoothDevice.getAddress());
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .CONNECTION_POLICY_MANAGER_DEVICE_START_ACTION_DEVICE_FOUND_DEVICE_NAME,
                            bluetoothDevice.getName(), "ACTION_FOUND - Device Name: "
                                    + bluetoothDevice.getName());
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .CONNECTION_POLICY_MANAGER_DEVICE_START_ACTION_DEVICE_FOUND_DEVICE_ADDRESS,
                            bluetoothDevice.getName(), "ACTION_FOUND -  Device Address:"
                                    + bluetoothDevice.getAddress());
                    DeviceData deviceData = new DeviceData();
                    deviceData.setDeviceName(bluetoothDevice.getName());
                    deviceData.setDeviceId(bluetoothDevice.getAddress());
                    deviceData.setBluetoothAddress(bluetoothDevice.getAddress());
                    //#BT16-4-2 - When the system receives the inquiry data and the inquired devices
                    //            reached the value of  MaxNumInquiredDevices,
                    //            the system must stop the Inquiry process.
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "mBluetoothFoundDeviceList size" + " - "
                                    + mBluetoothFoundDeviceList.size());
                    if (mBluetoothFoundDeviceList.size() >= DeviceServiceConstants
                            .DEVICE_INQUIRY_MAXIMUM_DEVICE_SIZE) {
                        setDiscoveryMode(false);
                    } else {
                        mBluetoothFoundDeviceList.add(deviceData);
                        added = true;
                    }
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "Low Energy device");
                sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_DEVICE_LOW_ENERGY_DEVICE);
            }

        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_DEVICE_START_ACTION_DEVICE_FOUND_BT_DEVICE_NULL);
        }
        TraceLog.exitLog();
        return added;
    }

    /**
     * @brief Method to check whether device supports only projection and not HFP and BTSA profiles
     * @param deviceId : represents the device address
     * @return boolean : returns true if it supports only projection and not HFP and A2DP profiles
     */
    private boolean isProjectionOnlySupport(String deviceId) {
        boolean isProjectionOnlySupported = false;
        if (mPairedDeviceListMap.containsKey(deviceId)) {
            DeviceData deviceData = mPairedDeviceListMap.getDeviceData(deviceId);
            if (deviceData != null) {
                List<Integer> supportingProfiles = deviceData.getSupportingProfiles();
                sLogUtility.info(DeviceManagerServiceLogIds.BP_IS_PRJN_ONLY_SUPPORT_DEV_DATA,
                        deviceData.toString());
                if ((supportingProfiles.contains(DeviceConstants.PROFILE_CAR_PLAY)
                        || supportingProfiles.contains(DeviceConstants.PROFILE_ANDROID_AUTO))
                        && !(supportingProfiles.contains(DeviceConstants.PROFILE_HFP)
                        || supportingProfiles.contains(DeviceConstants.PROFILE_A2DP))) {
                    isProjectionOnlySupported = true;
                }
            }
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "pairedDeviceSupportOnlyProjection" + isProjectionOnlySupported);
        sLogUtility.info(DeviceManagerServiceLogIds.BP_IS_DEVICE_ONLY_SUPPORT_PROJECTION, isProjectionOnlySupported);
        return isProjectionOnlySupported;
    }

    /**
     * @brief Function used to add the DeviceData to the Device list Map.
     * @param deviceData : instance of DeviceData
     */
    public DeviceData addDeviceToDeviceListMapWithLog(DeviceData deviceData) {
        TraceLog.entryLog();
        if (deviceData != null) {
            //CACDF-147404,FRCR-1424:check paired list map with cp projection requested flag is true
            if (mPairedDeviceListMap != null) {
                if (mPairedDeviceListMap.containsKey(deviceData.getDeviceId())) {
                    DeviceData pairedListMapDevData = mPairedDeviceListMap.getDeviceData(deviceData.getDeviceId());
                    if (pairedListMapDevData != null) {
                        boolean isCpProjectionRequested = pairedListMapDevData.getCpProjectionRequestCalledMaxDevice();
                        //check isCpProjectionRequested flag to identify CP
                        // requested for device during max device case
                        if (isCpProjectionRequested) {
                            deviceData.setCpProjectionRequestCalledMaxDevice(true);
                        } else {
                            sLogUtility.info(DeviceManagerServiceLogIds.BP_CP_REQUESTED_FLAG_FALSE);
                        }
                    } else {
                        sLogUtility.warn(DeviceManagerServiceLogIds.BP_DEV_LIST_MAP_DEV_DATA_NULL);
                    }
                } else {
                    sLogUtility.info(DeviceManagerServiceLogIds.BP_DEV_NOT_IN_DEV_LIST_MAP);
                }
                mPairedDeviceListMap.put(deviceData.getDeviceId(), deviceData);
            } else {
                sLogUtility.warn(DeviceManagerServiceLogIds.BP_DEV_LIST_MAP_NULL);
            }
            sLogUtility.info(DeviceManagerServiceLogIds.BP_CP_REQUESTED_FLAG,
                    deviceData.getCpProjectionRequestCalledMaxDevice());
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceData : "
                    + deviceData.toString());
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_ADDDEVTODEVLISTMAP_ARG_DEVICE_DATA,
                    deviceData.toString(),
                    "DevConnMgrService ConnPolicyMgr addDeviceToDeviceListMapWithLog deviceData : "
                            + deviceData.toString());
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "DeviceData null");
            sLogUtility.warn(DeviceManagerServiceLogIds.CONN_POLICY_MGR_ADD_DEVICE_TO_DEVICE_LIST_DEVICE_DATA_IS_NULL);
        }
        TraceLog.exitLog();
        return deviceData;
    }

    /**
     * Method to update BT profiles connection status on deviceData.
     * @param deviceData : Instance of DeviceData
     */
    public void updateProfilesConnectionStatus(DeviceData deviceData) {
        if (deviceData == null) {
            return;
        }
        if (mHfpConnectionManager.getHfpConnectionMap().containsKey(
                deviceData.getDeviceId())) {
            updateProfileMapForDevice(deviceData, DeviceConstants.ConnectionState.CONNECTED,
                    DeviceConstants.PROFILE_HFP);
        }
        if (mMapConnectionManager.getMapConnectionMap().containsKey(
                deviceData.getDeviceId())) {
            updateProfileMapForDevice(deviceData, DeviceConstants.ConnectionState.CONNECTED,
                    DeviceConstants.PROFILE_MAP);
        }
        if (mPbapConnectionManager.getPbapConnectionMap().containsKey(
                deviceData.getDeviceId())) {
            updateProfileMapForDevice(deviceData, DeviceConstants.ConnectionState.CONNECTED,
                    DeviceConstants.PROFILE_PBAP);
        }
        if (mA2dpConnectionManager.getA2dpConnectionMap().containsKey(
                deviceData.getDeviceId())) {
            updateProfileMapForDevice(deviceData, DeviceConstants.ConnectionState.CONNECTED,
                    DeviceConstants.PROFILE_A2DP);
        }
    }

    /**
     * @brief Function used to update HFP profile connection state change
     * @param deviceData : Instance of DeviceData info
     * @param status : Current HFP status
     */
    public void updateProfileMapForDevice(DeviceData deviceData, int status, int profileType) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_UPDATED_HFP_PROFILE_MAP_HFP_STATUS, status);

        if (deviceData != null) {
            HashMap<Integer, Integer> profileMap = deviceData.getProfileMap();
            profileMap.put(profileType, status);
            deviceData.setProfileMap(profileMap);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "DeviceData : " + deviceData.toString());
            mPairedDeviceListMap.put(deviceData.getDeviceId(), deviceData);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_UPDATED_HFP_PROFILE_MAP_DEVICE_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to cancel Legacy Pairing
     * @param intent : Received intent
     * @param bluetoothDevice : BluetoothDevice instance
     */
    public void cancelLegacyPairing(Intent intent, BluetoothDevice bluetoothDevice) {
        TraceLog.entryLog();
        int extraPairingVariant = intent.getIntExtra(BluetoothDevice.EXTRA_PAIRING_VARIANT,
                DeviceServiceConstants.CONST_EXTRA_PIN_DEFAULT_VALUE);
        TraceLog.log(DeviceServiceConstants.TAG, "EXTRA_PAIRING_VARIANT : " + extraPairingVariant);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_DEVICE_EXTRA_PAIRING_VARIANT,
                extraPairingVariant,  "EXTRA_PAIRING_VARIANT : " + extraPairingVariant);
        if (extraPairingVariant == BluetoothDevice.PAIRING_VARIANT_PIN) {
            BluetoothReflectionsHandler bluetoothReflectionsHandler =
                    new BluetoothReflectionsHandler(this.mConnectionServiceManagerCallbacks);
            bluetoothReflectionsHandler.cancelBondProcess(bluetoothDevice);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to clear previous connection data.
     * @param status : Connection status
     */
    public void checkAndClearPreviousConnectionData(int status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "checkAndClearPreviousConnectionData status= [" + status + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_CHK_AND_CLR_LAST_DATA_STATUS, status);
        if (status == DeviceConstants.ConnectionState.CONNECTED) {
            clearLastDisconnectionData();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle BT connecting status
     */
    public void checkBtConnectingStatus() {
        if (mBtProfileQueueHandler != null) {
            String progressDevice = mBtProfileQueueHandler.getConnectionProgress();
            if (progressDevice != null) {
                String progressDeviceId = mBtProfileQueueHandler.getDeviceId(progressDevice);
                String progressProfile = mBtProfileQueueHandler.getProfileName(progressDevice);
                if (progressDeviceId != null && progressProfile != null
                        && !progressProfile.equals(DeviceServiceConstants.PROFILE_TYPE_PBAP)
                        && !progressProfile.equals(DeviceServiceConstants.PROFILE_TYPE_MAP)) {
                    sLogUtility.info(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_CHK_BT_DISCNT_DEVICE_ID, progressDeviceId);
                    // CACDF-45067 - paging is correct during module switch.
                    // since the disconnection is sent to handler, disconnection is processed later
                    // after auto connection sequences.
                    forceDisconnectProfile(progressDeviceId, progressProfile);
                }
            } else {
                sLogUtility.warn(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_CHK_BT_STATUS_PROFILE_QUEUE_DEVICE_ID_NULL);
            }
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_CHK_BT_STATUS_PROFILE_QUEUE_HANDLER_NULL);
        }
    }

    /**
     * @brief Method used to get the bonded device from BT adapter.
     * @return Set
     */
    public Set<BluetoothDevice> getBondedDevices() {
        return mBluetoothAdapter.getBondedDevices();
    }

    /**
     * @brief Method to check whether a device is available in android FW or not
     * @param deviceId : id of the device need to look for
     * @return boolean : true if device present, else false.
     */
    public boolean checkDeviceInAndroidFw(@NonNull String deviceId) {
        boolean isDeviceInAndroidFw = false;
        if (mBluetoothAdapter != null) {
            Set<BluetoothDevice> bluetoothDeviceSet = mBluetoothAdapter.getBondedDevices();
            if (bluetoothDeviceSet != null) {
                sLogUtility.info(DeviceManagerServiceLogIds.CPM_DEVICE_CHECK_DEVICE_IN_FW_BONDED,
                        bluetoothDeviceSet.toString());
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Bonded devices - "
                        + bluetoothDeviceSet.toString());

                for (BluetoothDevice bluetoothDevice : bluetoothDeviceSet) {
                    if (bluetoothDevice != null && bluetoothDevice.getAddress() != null
                            && bluetoothDevice.getAddress().equals(deviceId)) {
                        isDeviceInAndroidFw = true;
                        break;
                    } else {
                        TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "checkDeviceInAndroidFw "
                                + "- bluetoothDevice is null");
                    }
                }
            }

        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "checkDeviceInAndroidFw "
                    + "- mBluetoothAdapter is null");
        }
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_IS_DEVICE_ANDROID_FW, isDeviceInAndroidFw);

        return isDeviceInAndroidFw;
    }

    /**
     * @brief Check if {@link BluetoothDevice} is bonded by setting OOB
     * @param bluetoothDevice : Bonded {@link BluetoothDevice}
     */
    public void checkIfOobSetDevice(BluetoothDevice bluetoothDevice) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "bluetoothDevice = ["
                + bluetoothDevice + "]");
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mOobSetDeviceAddress = ["
                + mOobSetDeviceAddress + "]");
        if (bluetoothDevice != null && bluetoothDevice.getAddress() != null) {
            if (bluetoothDevice.getAddress().equals(mOobSetDeviceAddress)) {
                fetchUuidsWithSdp(bluetoothDevice);
                mOobSetDeviceAddress = DeviceServiceConstants.STRING_EMPTY;
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "bluetoothDevice.fetchUuidsWithSdp() called");
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "bluetoothDevice or "
                    + "bluetoothDevice.getAddress is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to clear connection progress value.
     * @param deviceId  : Device Id from device data.
     * @param connectionManagerId : connection manager ID.
     */
    public void clearConnectionProgressValue(@Nullable String deviceId, int connectionManagerId) {
        TraceLog.entryLog();
        // Avoid deviceId null check. Null case is handled inside queue handler
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_CLEAR_CONN_PROGRESS_DEV_ID,
                deviceId + DeviceServiceConstants.STRING_EMPTY);
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_CLEAR_CONN_PROGRESS_CONN_MNGR_ID, connectionManagerId);
        mBtProfileQueueHandler.clearConnectionProgressValue(deviceId, connectionManagerId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to clear last hfp disconnected data.
     */
    public void clearLastDisconnectionData() {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_CLEAR_LAST_HFP_DISCONNECTED_DATA);
        mLastDisconnectedHfpData = null;
        TraceLog.entryLog();
    }

    /**
     * @brief Method to get the current audio state of Audio Gateway
     * @param deviceId : Device address
     * @return int : Current audio state of device
     */
    @NonNull
    public int getAudioState(String deviceId) {
        TraceLog.entryLog();

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "getAudioState_" + BT_PROXY_AUDIO_DEVICE_ID + deviceId);

        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_GET_AUDIO_STATE_DEVICE_ID,
                deviceId, "device Id: " + deviceId);
        int state = DeviceServiceConstants.DEFAULT_AUDIO_STATE;
        BluetoothDevice bluetoothDevice = getDeviceFromId(deviceId);
        if (bluetoothDevice != null) {
            state = mHfpConnectionManager.getAudioState(bluetoothDevice);
        }

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Get audio state" + state);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_GET_AUDIO_STATE_STATE,
                state, "Get audio state: " + state);
        TraceLog.exitLog();
        return state;
    }

    /**
     * @brief Method to transfer the audio from HU to connected phone
     * @param deviceId : Device address
     * @return boolean : True if the operation was success otherwise false
     */
    public boolean disconnectAudio(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, BT_PROXY_AUDIO_DEVICE_ID + deviceId);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_DISCONNECT_AUDIO_DEVICE_ID,
                deviceId, "disconnectAudio_deviceId: " + deviceId);
        BluetoothDevice bluetoothDevice = getDeviceFromId(deviceId);
        boolean ret = false;
        if (bluetoothDevice != null) {
            ret = mHfpConnectionManager.disconnectAudio(bluetoothDevice);
        }

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "disconnectAudio_" + BT_PRXY_DISCONN_AUDIO_RET + ret);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_DISCONNECT_AUDIO_RECT,
                ret, BT_PRXY_DISCONN_AUDIO_RET + " :" + ret);


        TraceLog.exitLog();
        return ret;
    }

    /**
     * @brief Method for transfer back the audio from connected phone to HU
     * @param deviceId : Device address
     * @return boolean : True if the operation was success otherwise false
     */
    public boolean connectAudio(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, BT_PROXY_AUDIO_DEVICE_ID + deviceId);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_CONNECT_AUDIO_DEVICE_ID,
                deviceId, "connectAudio_deviceId: " + deviceId);
        BluetoothDevice bluetoothDevice = getDeviceFromId(deviceId);
        boolean ret = false;
        if (bluetoothDevice != null) {
            ret = mHfpConnectionManager.connectAudio(bluetoothDevice);
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Connect audio ret " + ret);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_CONNECT_AUDIO_RECT,
                ret, "connnectAudio_" + BT_PRXY_DISCONN_AUDIO_RET + " :" + ret);

        TraceLog.exitLog();
        return ret;
    }

    /**
     * @brief Method to disable phone profiles
     * @param deviceId : address of a device
     * @param isFromSettings : true is it is called from settings screen
     * @param profileType : Profile type of Device
     */
    public void disablePhoneProfiles(String deviceId, boolean isFromSettings, int profileType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "dis_Phn_Pro" + BT_PROXY_DEV_ID + "[" + deviceId + "], is_Frm_Set = ["
                        + isFromSettings + "]" + " pro_Typ = " + profileType);
        sLogUtility.info(DeviceManagerServiceLogIds.BP_DPP_DEV_ID, deviceId);
        sLogUtility.info(DeviceManagerServiceLogIds.BP_DPP_IS_FROM_SETTINGS, isFromSettings);
        sLogUtility.info(DeviceManagerServiceLogIds.BP_DPP_PROFILE_TYPE, profileType);
        DeviceData deviceData = mPairedDeviceListMap.getDeviceData(deviceId);
        if (deviceData != null) {
            if (isFromSettings || profileType == DeviceConstants.PROFILE_CAR_PLAY) {
                //If change profile enable status is called from device settings screen of HMI,
                // Then HFP and PBAP should be disconnected.
                int hfpStatus = getConnectionStatus(deviceId,
                        DeviceConstants.PROFILE_HFP);
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "disablePhoneProfiles "
                        + "hfpStatus : " + hfpStatus);
                sLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_CONN_POLICY_MGR_DISABLE_PHONE_PROFILES_HFP_STATUS,
                        hfpStatus);
                //Disconnect HFP profile only if the connection status is connected
                if (hfpStatus == DeviceConstants.ConnectionState.CONNECTED) {
                    stopAutoConnectionAfterValidation();
                    addDisconnectPbapToQueue(deviceId);
                    addDisconnectHfpToQueue(deviceId);
                }
            }
            deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_HFP, false);
            TraceLog.log("setProfileEnableStatus - HFP - " + false);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_CONN_POLICY_MGR_DISABLE_PHONE_PROFILES_HFP_STS_FALSE,
                    "DevConnMgrService ConnPolicyMgr disablePhoneProfiles "
                            + "setProfileEnableStatus - HFP false");

            int a2dpStatus = getConnectionStatus(deviceId,
                    DeviceConstants.PROFILE_A2DP);
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "disablePhoneProfiles "
                    + "a2dpStatus : " + a2dpStatus);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_CONN_POLICY_MGR_DISABLE_PHONE_PROFILES_A2DP_STATUS,
                    a2dpStatus);
            //Disconnect A2DP profile only if the connection status is connected
            // A2DP should not be disconnected when CarPlay/AndroidAuto icon is tapped
            if (isFromSettings && a2dpStatus == DeviceConstants.ConnectionState.CONNECTED) {
                stopAutoConnectionAfterValidation();
                //Disconnect A2DP and AVRCP.
                addDisconnectA2dpToQueue(deviceId);
                addDisconnectAvrcpToQueue(deviceId);
            } else {
                // Do not disconnect A2DP if settings change is not from settings screen.
            }
            deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_A2DP, false);
            TraceLog.log("setProfileEnableStatus - A2DP - " + false);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_CONN_POLICY_MGR_DISABLE_PHONE_PROFILES_A2DP_STS_FALSE,
                    "DevConnMgrService ConnPolicyMgr disablePhoneProfiles "
                            + "setProfileEnableStatus - A2DP false");

            mConnectionServiceManagerCallbacks.setProfileEnableStatusToDlm(deviceData.getDeviceId(),
                    deviceData.getProfileEnableStatus());
            mPairedDeviceListMap.put(deviceId, deviceData);
            TraceLog.exitLog();

        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.BP_DPP_DEVICE_DATA_NULL);
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "disablePhoneProfiles()_" + BT_PRXY_DEV_DATA_NULL);

            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "CPM disablePhoneProfiles deviceData is null");
        }
    }

    /**
     * @brief Disconnects HFP if HFP and Projection disabled
     * @param deviceId : BT address of the device
     * @param deviceData : Device Data of the device
     */
    public void disconnectHfp(String deviceId, DeviceData deviceData) {
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANGER_HFP_DISCONNECTION_CHECKING, deviceId);
        if (deviceData != null && !deviceData.getProfileEnableStatus().get(DeviceConstants.PROFILE_HFP)
                && mHfpConnectionManager != null
                && mHfpConnectionManager.getHfpConnectionMap().containsKey(deviceData.getDeviceId())) {
            addDisconnectHfpToQueue(deviceId);
            sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANGER_HFP_DISCONNECTION_CALLED, deviceId);
        } else {

            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "disconnectHfp()_" + BT_PRXY_DEV_DATA_NULL);

        }
    }

    /**
     * @brief Method to force update capabilities when hfp is connected
     * @param profile : Connection type
     * @param status : Connection status
     * @param deviceData : DeviceData of respective device
     */
    public void forceUpdateCapabilitiesOnHfpConnection(int profile, int status, DeviceData
            deviceData) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Profile : " + profile + " , status : "
                + status);
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_FORCE_UPDATE_CAPABILITIES, new Integer[]{profile, status});
        if (deviceData != null && profile == DeviceConstants.PROFILE_HFP && status == DeviceConstants
                    .ConnectionState.CONNECTED) {
            if (mConnectionManager != null) {
                String deviceId = deviceData.getDeviceId();
                BluetoothDevice device = getBluetoothDeviceFromId(deviceId);
                if (device != null) {
                    // CACDF-30164: Do not check if HFP connection was user requested.
                    if (mConnectionManager.isIap2Supported(device)) {
                        mConnectionManager.requestForceCapabilitiesUpdate(deviceId,
                                    deviceData.getConnectionManagerDevId(), false);
                        sLogUtility.info(DeviceManagerServiceLogIds
                                    .CONNECTION_POLICY_MANAGER_FORCE_UPDATE_CAPABILITIES_REQUESTED);
                        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "requested to "
                                    + "force update Capabilities");
                    } else {
                        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "IAP2 not "
                                    + "supported");
                        sLogUtility.info(DeviceManagerServiceLogIds
                                    .CONNECTION_POLICY_MANAGER_FORCE_UPDATE_CAPABILITIES_IAP2_NOT_SUPPORTED);
                    }
                } else {
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "device is null");
                    sLogUtility.info(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_FORCE_UPDATE_CAPABILITIES_DEVICE_NULL, "device"
                                + " is null ");
                }

            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "mConnectionManager is "
                            + "null");
                sLogUtility.info(DeviceManagerServiceLogIds
                                    .CONNECTION_POLICY_MANAGER_FORCE_UPDATE_CAPABILITIES_CM_NULL,
                            "mConnectionManager is null ");
            }
        } else {

            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "forceUpdateCapabilitiesOnHfpConnection()_" + BT_PRXY_DEV_DATA_NULL);

            sLogUtility.info(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_FORCE_UPDATE_CAPABILITIES_DEVICE_DATA_NULL,
                    "deviceData is null ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Returns BT address of device
     * @param deviceInfo : Instance of {@link DeviceInformation}
     * @return
     */
    public String getBluetoothAddress(DeviceInformation deviceInfo) {
        TraceLog.entryLog();
        String btAddress = DeviceServiceConstants.STRING_EMPTY;
        if (deviceInfo != null) {
            btAddress = deviceInfo.getExtraData(DeviceServiceConstants.DeviceInfo.BT_ADDRESS);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_GET_BLUETOOTH_ADDRESS_DEVICE_INFO_NULL);
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "deviceInfo is null");
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "btAddress = [" + btAddress + "]");
        TraceLog.exitLog();
        return btAddress;
    }

    /**
     * @brief Function used to get Bluetooth device from device id
     * @param deviceId : Bluetooth device ID
     * @return BluetoothDevice : Instance of BluetoothDevice
     */
    public BluetoothDevice getBluetoothDeviceFromId(String deviceId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getDeviceFromId(deviceId);
    }

    /**
     * @brief This method returns the host address of the BluetoothAdapter.
     * @return String: The BT host address returned by BTAdapter
     */
    public String getBtMacAddress() {
        TraceLog.entryLog();
        String name = "";
        if (mBluetoothAdapter != null) {
            name = mBluetoothAdapter.getAddress();
        }
        TraceLog.exitLog();
        return name;
    }

    /**
     * @brief Method used to get Bt-ON status.
     * @return boolean : Status for Bt-ON state.
     */
    public boolean getBtOnStatus() {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mBtOnStatus = [" + mBtOnStatus + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_GET_BT_ON_STATUS, mBtOnStatus);
        return mBtOnStatus;
    }

    /**
     * @brief Method used to get Bt-ON status.
     * @return boolean : Status for Bt-ON state.
     */
    public boolean isBtOnInFw() {
        boolean status = false;
        //related to CACDF-5882
        if (mBluetoothAdapter != null) {
            boolean btAdapterEnabledStatus = mBluetoothAdapter.isEnabled();
            int btAdapterState = mBluetoothAdapter.getState();
            sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_BT_ADAPTER_STATUS,
                    new Integer[]{btAdapterEnabledStatus ? DeviceServiceConstants
                            .INTEGER_TRUE : DeviceServiceConstants.INTEGER_FALSE, btAdapterState});
            if (btAdapterEnabledStatus && btAdapterState == BluetoothAdapter.STATE_ON) {
                status = true;
                setBtOnStatus(true);
            }
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_IS_BT_ON_IN_FW_ADAPTER_NULL);
        }
        return status;
    }

    /**
     * @brief Method to get the connected device details
     * @param deviceId : Device address
     * @return DeviceData : Instance of DeviceData contains connected device details.
     */
    @NonNull
    public DeviceData getConnectedDeviceDetails(String deviceId) {
        TraceLog.entryLog();
        DeviceData deviceDetails = mHfpConnectionManager.getConnectedDeviceDetails(deviceId);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Get connected device status"
                + deviceDetails);
        if (deviceDetails != null) {
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_GET_CONN_DEV_DETAILS,
                    deviceDetails.toString());
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_GET_CONN_DEV_DETAILS_DEVICE_DATA_NULL);
        }
        TraceLog.exitLog();
        return deviceDetails;
    }

    /**
     * @brief Method to get the device data and settings from device DB
     */
    public void getDeviceInfoFromDb() {
        TraceLog.entryLog();
        ArrayList<DeviceData> deviceDataList = mConnectionServiceManagerCallbacks.getAllDeviceSettings();
        // Adding the device data to the array list
        for (DeviceData deviceData : deviceDataList) {
            if (deviceData != null) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceName = "
                        + deviceData.getDeviceName());
                sLogUtility.info(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_DEVICE_GET_DEVICE_FROM_DB_DEVICE_NAME,
                        deviceData.getDeviceName(), "deviceName = " + deviceData.getDeviceName());
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceID = "
                        + deviceData.getDeviceId());
                sLogUtility.info(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_DEVICE_GET_DEVICE_FROM_DB_DEVICE_ID,
                        deviceData.getDeviceId(), "deviceID = " + deviceData.getDeviceId());
                boolean status = mConnectionServiceManagerCallbacks.getGlobalDndStatusForDevice();
                deviceData.setDndStatus(status);
                updateProfilesConnectionStatus(deviceData);
                addDeviceToDeviceListMapWithLog(deviceData);
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "bluetoothDevice null");
                sLogUtility.warn(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_GET_DEVICE_INFO_FROM_DB_DEVICE_DATA_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Returns the head unit device name.
     * @return String : head unit device name.
     */
    public String getHeadUnitDeviceName() {
        TraceLog.entryLog();
        String name;
        if (mHeadUnitName.isEmpty() && mBluetoothAdapter != null) {
            name = mBluetoothAdapter.getName();
        } else {
            name = mHeadUnitName;
        }
        TraceLog.exitLog();
        return name;
    }

    /**
     * @brief Method used to get supported profiles of the device
     * @param bluetoothDevice : BluetoohDevice
     * @return List&lt;Integer&gt; : List of supported profiles
     */
    public List<Integer> getSupportingProfiles(BluetoothDevice bluetoothDevice) {
        TraceLog.entryLog();
        List<Integer> supportingProfilesList = new ArrayList<>();
        if (bluetoothDevice != null) {
            DeviceData deviceData = mPairedDeviceListMap.getDeviceData(bluetoothDevice.getAddress());
            if (deviceData != null && deviceData.getSupportingProfiles() != null) {
                supportingProfilesList = deviceData.getSupportingProfiles();
            }
            ParcelUuid[] uuidArray = bluetoothDevice.getUuids();
            if (uuidArray != null && uuidArray.length > DeviceServiceConstants.DEFAULT_ARRAY_INDEX) {

                List<ParcelUuid> uuidList = Arrays.asList(uuidArray);
                if (uuidList.contains(UUID_HANDS_FREE_PROFILE) && !supportingProfilesList.contains(
                        DeviceConstants.PROFILE_HFP)) {
                    supportingProfilesList.add(DeviceConstants.PROFILE_HFP);
                }
                if (uuidList.contains(UUID_A2DP_PROFILE) && !supportingProfilesList.contains(
                        DeviceConstants.PROFILE_A2DP)) {
                    supportingProfilesList.add(DeviceConstants.PROFILE_A2DP);
                }
                if (((uuidList.contains(UUID_MESSAGE_ACCESS_PROFILE))
                        || (uuidList.contains(UUID_MESSAGE_ACCESS_SERVER))) && (!supportingProfilesList.contains(
                        DeviceConstants.PROFILE_MAP))) {
                    supportingProfilesList.add(DeviceConstants.PROFILE_MAP);
                }
                if (uuidList.contains(UUID_PHONE_BOOK_ACCESS_PROFILE) && !supportingProfilesList.contains(
                        DeviceConstants.PROFILE_PBAP)) {
                    supportingProfilesList.add(DeviceConstants.PROFILE_PBAP);
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "BluetoothDevice is null :");
            sLogUtility.warn(DeviceManagerServiceLogIds.CONN_POLICY_MGR_GET_SUPPORTING_PROFILES_BT_DEVICE_IS_NULL);
        }
        TraceLog.exitLog();
        return supportingProfilesList;
    }

    /**
     * @brief Function to get the connection status of a particular device
     * @param  deviceId : deviceId of the device
     * @return int : Connection status
     */
    public int getHfpConnectionStatus(String deviceId) {
        TraceLog.entryLog();
        int status = DeviceConstants.ConnectionState.DISCONNECTED;
        DeviceData deviceData = mPairedDeviceListMap.getDeviceData(deviceId);
        if (deviceData != null) {
            HashMap<Integer, Integer> map = deviceData.getProfileMap();
            status = map.get(DeviceConstants.PROFILE_HFP);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.CONN_POLICY_MGR_GET_HFP_CONN_STATUS_DEVICE_DATA_NULL);
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "HFP status : " + status);
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_GET_HFP_CONN_STATUS,
                status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This method is to get IAvrcpController object
     * @return IAvrcpController: Avrcp controller object
     */
    public IAvrcpController getIAvrcpController() {
        TraceLog.entryLog();
        BtAvrcpController btAvrcpController =
                new BtAvrcpController(mAvrcpConnectionManager.getAvrcpProfileProxy());
        TraceLog.exitLog();
        return btAvrcpController;
    }

    /**
     *  @brief To get phone number of requested device
     *  @param deviceId : Device id of requested device
     *  @return string : Phone number of requested device
     */
    public String getOwnPhoneNumber(String deviceId) {
        String phoneNumber = DeviceConstants.STRING_EMPTY;
        TraceLog.entryLog();
        if (deviceId != null) {
            DeviceData deviceData = getConnectedDeviceDetails(deviceId);
            if (deviceData != null) {
                phoneNumber = deviceData.getOwnPhoneNumber();
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "getOwnPhoneNumber : " + phoneNumber);
                sLogUtility.info(DeviceManagerServiceLogIds.CPM_GET_OWN_PHONE_NUMBER, "getOwnPhoneNumber");
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "getOwnPhoneNumber -> deviceData is null");
                sLogUtility.info(DeviceManagerServiceLogIds.CPM_GET_OWN_PHONE_NUMBER_DEVICE_DATA_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "getOwnPhoneNumber -> deviceId is null");
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_GET_OWN_PHONE_NUMBER_DEVICE_ID_NULL);
        }
        TraceLog.exitLog();
        return phoneNumber;
    }

    /**
     * @brief Function used to validate profile connection change
     * @return boolean :  true if any hfp connected else false
     */
    public boolean isAnyHfpConnected() {
        TraceLog.entryLog();
        boolean isAnyHfpConnected = !mHfpConnectionManager.getHfpConnectionMap().isEmpty();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                " isAnyHfpConnected - " + isAnyHfpConnected);
        TraceLog.exitLog();
        return isAnyHfpConnected;
    }

    /**
     * @brief Method to check whether any profile for the same device is connected or not.
     * @param deviceId : Device id for the device.
     * @param profile : represents the profile.
     * @return boolean : true if any profile for the device is connected else false.
     */
    public boolean isAnyOtherProfileConnectedForDevice(String deviceId, int profile) {
        TraceLog.entryLog();
        boolean isAnyOtherProfileConnected = false;
        Map<String, BluetoothDevice> connectionMap = null;

        if (profile == DeviceConstants.PROFILE_HFP) {
            connectionMap = mA2dpConnectionManager.getA2dpConnectionMap();
        } else if (profile == DeviceConstants.PROFILE_A2DP) {
            connectionMap = mHfpConnectionManager.getHfpConnectionMap();
        } else {
            //do nothing
        }
        if (connectionMap != null) {
            List<BluetoothDevice> connectedDeviceList = new ArrayList<>(connectionMap.values());
            for (BluetoothDevice device : connectedDeviceList) {
                if (device.getAddress().equals(deviceId)) {
                    isAnyOtherProfileConnected = true;
                    break;
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "connectionMap is null");
            sLogUtility.info(DeviceManagerServiceLogIds.BT_CONNECTION_MAP_IS_NULL);
        }
        TraceLog.log(DeviceServiceConstants.TAG, "isAnyOtherProfileConnectedForDevice - "
                + isAnyOtherProfileConnected);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_IS_ANY_OTHER_PROFILE_ACTIVE,
                isAnyOtherProfileConnected);
        TraceLog.exitLog();
        return isAnyOtherProfileConnected;
    }

    /**
     * @brief Method to handle if the device was already connected in HFP profile
     * @param deviceId : represents the device id.
     * @return boolean : return true if the device connected in any profile
     */
    public boolean isDeviceProfileConnected(String deviceId, int profileType) {
        boolean status = false;
        switch (profileType) {
            case DeviceConstants.PROFILE_HFP:
                if (mHfpConnectionManager.getHfpConnectionMap().containsKey(deviceId)) {
                    status = true;
                }
                break;
            case DeviceConstants.PROFILE_A2DP:
                if (mA2dpConnectionManager.getA2dpConnectionMap().containsKey(deviceId)) {
                    status = true;
                }
                break;
            case DeviceConstants.PROFILE_AVRCP:
                if (mAvrcpConnectionManager.getAvrcpConnectionMap().containsKey(deviceId)) {
                    status = true;
                }
                break;

            case DeviceConstants.PROFILE_PBAP:
                if (mPbapConnectionManager.getPbapConnectionMap().containsKey(deviceId)) {
                    status = true;
                }
                break;
            case DeviceConstants.PROFILE_MAP:
                if (mMapConnectionManager.getMapConnectionMap().containsKey(deviceId)) {
                    status = true;
                }
                break;
            default:
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Invalid Profile : " + profileType);
                break;
        }
        return status;
    }

    /**
     * @brief Method to handle if the device was already connected in HFP profile
     * @param deviceId : represents the device id.
     * @return boolean : return true if the device connected in any profile
     */
    public boolean isDeviceHfpPreviouslyConnected(String deviceId) {
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_IS_HFP_CONNECTED_TO_HU_DEVICE_ID, deviceId);
        boolean isConnected = false;
        if (deviceId != null && mPairedDeviceListMap.containsKey(deviceId)) {
            DeviceData deviceData = mPairedDeviceListMap.getDeviceData(deviceId);
            HashMap<Integer, Integer> connectedProfileMap = deviceData.getProfileMap();
            if (connectedProfileMap.get(DeviceConstants.PROFILE_HFP) == DeviceConstants.ConnectionState.CONNECTED) {
                isConnected = true;
            }
        }
        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "isDeviceAlreadyConnected" + isConnected);
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_IS_HFP_CONNECTED_TO_HU, isConnected);
        return isConnected;
    }


    /**
     * @brief Method to handle if the device was already connected in A2dp profile
     * @param deviceId : represents the device id.
     * @return boolean : return true if device previously connected for BTSA(A2DP) profile
     */
    public boolean isDeviceA2dpPreviouslyConnected(String deviceId) {
        boolean isConnected = false;
        if (mPairedDeviceListMap != null && deviceId != null) {
            DeviceData deviceData = mPairedDeviceListMap.getDeviceData(deviceId);
            if (deviceData != null) {
                sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_DEVICEDATA_A2DP_PREVIOUS_CHECK, deviceData.toString());
                if (mPairedDeviceListMap.containsKey(deviceId)) {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Device Data : " + deviceData.toString());
                    sLogUtility.info(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_IS_HFP_CONNECTED_TO_HU_DEVICE_ID, deviceId);
                    HashMap<Integer, Integer> connectedProfileMap = deviceData.getProfileMap();
                    if (connectedProfileMap.get(DeviceConstants.PROFILE_A2DP) == DeviceConstants
                            .ConnectionState.CONNECTED || connectedProfileMap.get(
                            DeviceConstants.PROFILE_A2DP) == DeviceConstants.ConnectionState.DISCONNECTING) {
                        isConnected = true;
                    }
                }
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "DeviceData null");
                sLogUtility.warn(DeviceManagerServiceLogIds
                        .CONN_POLICY_MGR_A2DP_PREV_CONNECTION_DEVICE_DATA_NULL);
            }
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isDeviceAlreadyConnected" + isConnected);
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_IS_HFP_CONNECTED_TO_HU, isConnected);
        return isConnected;
    }

    /**
     * @brief Function used to validate profile connection change
     * @return boolean :  If maximum Btsa devices (1)
     *                     connected true will return , else false
     */
    public boolean isMaximumBtsaConnected() {
        TraceLog.entryLog();
        boolean isMaximumBtsaConnected = mA2dpConnectionManager
                .getA2dpConnectionMap().size() > DeviceServiceConstants.ARRAY_INDEX_ZERO;

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                " isMaximumBtsaConnected - " + isMaximumBtsaConnected);
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_IS_MAX_BTSA_CONNECTED,
                isMaximumBtsaConnected,
                "DevConnMgrService ConnPolicyMgr isMaximumBtsaConnected : " + isMaximumBtsaConnected);
        TraceLog.exitLog();
        return isMaximumBtsaConnected;
    }

    /**
     * @brief Function used to check is maximum device for a profile is connected or not
     * @param profile : represents the profile type
     * @param deviceId : represents the bluetooth address
     * @return boolean :  If maximum profile connected then return true,
     *                    else false will be returned.
     */
    public boolean isMaximumDeviceConnectedExcludedDeviceId(int profile, String deviceId) {
        TraceLog.entryLog();
        boolean isMaximumConnected = false;
        switch (profile) {
            case DeviceConstants.PROFILE_HFP:
                isMaximumConnected = isMaximumHfpConnectedExcludedDeviceId(deviceId);
                break;
            case DeviceConstants.PROFILE_A2DP:
            case DeviceConstants.PROFILE_AVRCP:
                isMaximumConnected = isMaximumBtsaConnectedExcludedDeviceId(deviceId);
                break;
            default:
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Invalid Profile : "
                        + profile);
                break;
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isMaximumConnected: "
                + isMaximumConnected);
        return isMaximumConnected;
    }

    /**
     * @brief Function used to check the max HFP connected status excluding a given device.
     * @param deviceId : represents the bluetooth address
     * @return boolean :  If maximum Hfp devices (2 if multiphone enabled else 1)
     *                     connected true will return , else false
     */
    private boolean isMaximumHfpConnectedExcludedDeviceId(String deviceId) {
        TraceLog.entryLog();
        boolean isMaximumHfpConnected = false;
        sLogUtility.info(DeviceManagerServiceLogIds
                .DEV_MGR_CONN_POLICY_MGR_IS_MAX_HFP_CONNECTED_EXCLUDED_DEVICEID, deviceId);
        HashMap<String, BluetoothDevice> connectedDeviceMap = new HashMap<>(mHfpConnectionManager
                .getHfpConnectionMap());
        //exclude the connected device from connection map and check whether max HFP count is
        // reached?
        if (connectedDeviceMap.containsKey(deviceId)) {
            connectedDeviceMap.remove(deviceId);
        }
        int connectedHfpDevicesCount = connectedDeviceMap.size();
        isMaximumHfpConnected = mConnectionServiceManagerCallbacks
                .isMultiPhoneSupportEnabled() ? (connectedHfpDevicesCount > DeviceServiceConstants
                .ARRAY_INDEX_ONE) :
                (connectedHfpDevicesCount > DeviceServiceConstants.ARRAY_INDEX_ZERO);

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, BTP_IMHCED + BT_PRXY_IS_MAX_HFP_CONN

                + isMaximumHfpConnected);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_CONN_POLICY_MGR_IS_MAX_HFP_CONNECTED_EXCLUDED, isMaximumHfpConnected,
                "DevConnMgrService ConnPolicyMgr isMaximumHfpConnected : " + isMaximumHfpConnected);
        TraceLog.exitLog();
        return isMaximumHfpConnected;
    }


    /**
     * @brief Function used to check the max BTSA connected status excluding a given device id.
     * @param deviceId : represents the bluetooth address
     * @return boolean :  If maximum Btsa devices (1)
     *                     connected true will return , else false
     */
    private boolean isMaximumBtsaConnectedExcludedDeviceId(String deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds
                .DEV_MGR_CONN_POLICY_MGR_IS_MAX_BTSA_CONNECTED_EXCLUDED_DEVICEID, deviceId);
        Map<String, BluetoothDevice> connectedDeviceMap = new HashMap<>(mA2dpConnectionManager
                .getA2dpConnectionMap());
        // exclude the connected device from connection map and check whether max BTSA count is
        // reached?
        if (connectedDeviceMap.containsKey(deviceId)) {
            connectedDeviceMap.remove(deviceId);
        }
        boolean isMaximumBtsaConnected = connectedDeviceMap.size() > DeviceServiceConstants.ARRAY_INDEX_ZERO;
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                " isMaximumBtsaConnectedExcludedDeviceId()_" + BT_PRXY_IS_MAX_HFP_CONN + isMaximumBtsaConnected);

        sLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_CONN_POLICY_MGR_IS_MAX_BTSA_CONNECTED_EXCLUDED,
                isMaximumBtsaConnected,
                "DevConnMgrService ConnPolicyMgr isMaximumBtsaConnected : "
                        + isMaximumBtsaConnected);
        TraceLog.exitLog();
        return isMaximumBtsaConnected;
    }

    /**
     * @brief Function used to validate profile connection change
     * @return boolean :  If maximum Hfp devices (2 if multiphone enabled else 1)
     *                     connected true will return , else false
     */
    public boolean isMaximumHfpConnected() {
        TraceLog.entryLog();
        boolean isMaximumHfpConnected = false;

        int connectedHfpDevicesCount = mHfpConnectionManager.getHfpConnectionMap().size();
        isMaximumHfpConnected = mConnectionServiceManagerCallbacks.isMultiPhoneSupportEnabled()
                ? (connectedHfpDevicesCount > DeviceServiceConstants.ARRAY_INDEX_ONE) :
                (connectedHfpDevicesCount > DeviceServiceConstants.ARRAY_INDEX_ZERO);

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                BT_PRXY_IS_MAX_HFP_CONN + isMaximumHfpConnected);
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_IS_MAX_HFP_CONNECTED,
                isMaximumHfpConnected,
                "DevConnMgrService ConnPolicyMgr isMaximumHfpConnected : " + isMaximumHfpConnected);
        TraceLog.exitLog();
        return isMaximumHfpConnected;
    }

    /**
     * @brief Function used to check and update the current HFP status from
     *        BluetoothHeadsetClient service.
     */
    public void updateHfpProfilesCurrentStatus() {
        mHfpConnectionManager.updateHfpProfilesCurrentStatus();
    }

    /**
     * @brief Function used to check and update the current HFP status from
     *        BluetoothHeadsetClient service.
     */
    public void updatePbapProfilesCurrentStatus() {
        mPbapConnectionManager.updatePbapProfilesCurrentStatus();
    }

    /**
     * @brief Function used to check and update the current HFP status from
     *        BluetoothHeadsetClient service.
     */
    public void updateA2dpProfilesCurrentStatus() {
        mA2dpConnectionManager.updateA2dpProfilesCurrentStatus();
    }

    /**
     * @brief Function used to check and update the current HFP status from
     *        BluetoothHeadsetClient service.
     */
    public void updateAvrcpProfilesCurrentStatus() {
        mAvrcpConnectionManager.updateAvrcpProfilesCurrentStatus();
    }

    /**
     * @brief Method used to update the pairing connection status
     * @param deviceAddress : BT address
     */
    public void updatePairingConnectionStatus(String deviceAddress) {
        String deviceIdProfileNameHfp = mBtProfileQueueHandler
                .concatDeviceIdProfileName(deviceAddress, DeviceServiceConstants.PROFILE_TYPE_HFP,
                        false,
                        DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL, false, false,
                        DeviceServiceConstants.STRING_EMPTY);
        String deviceIdProfileNameForA2dp = mBtProfileQueueHandler
                .concatDeviceIdProfileName(deviceAddress, DeviceServiceConstants.PROFILE_TYPE_A2DP,
                        false,
                        DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL, false, false,
                        DeviceServiceConstants.STRING_EMPTY);
        mConnectionRequestMap.put(deviceIdProfileNameHfp, DeviceConstants.ConnectionState
                .CONNECTED);
        mConnectionRequestMap.put(deviceIdProfileNameForA2dp, DeviceConstants.ConnectionState
                .CONNECTED);
        //CACDF-46837 - Both HFP and BTSA is not getting connected after pairing and connecting a phone
        //Updated HFP map during pairing
        addDeviceFromHfpMap(deviceAddress);
    }

    /**
     * @brief Function to perform disconnect device from a profile
     * @param deviceId : Device Address
     * @param profile : Profile type
     */
    public void performDisconnectDevice(String deviceId, int profile) {
        if (deviceId != null) {
            sLogUtility.info(DeviceManagerServiceLogIds.BT_PROXY_PERFORM_DISCONNECT_DEVICE_ID, deviceId);
            sLogUtility.info(DeviceManagerServiceLogIds.BT_PROXY_PERFORM_DISCONNECT_PROFILE_ID, profile);
            switch (profile) {
                case DeviceConstants.PROFILE_HFP:
                    addDisconnectHfpToQueue(deviceId);
                    break;

                case DeviceConstants.PROFILE_PBAP:
                    addDisconnectPbapToQueue(deviceId);
                    break;

                case  DeviceConstants.PROFILE_A2DP:
                    addDisconnectA2dpToQueue(deviceId);
                    break;

                default:
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Unknown profile");
                    sLogUtility.warn(DeviceManagerServiceLogIds
                                    .DEV_MGR_CONN_POLICY_MGR_PERF_DISCONN_DEV_INVALID_PROF_TYPE,
                            "DevConnMgrService ConnPolicyMgr performDisconnectDevice invalid profile type",
                            "DevConnMgrService ConnPolicyMgr performDisconnectDevice invalid profile type");
                    break;
            }
        }
    }

    /**
     * @brief Method to perform request to change Pbap connection of a device
     *  @param deviceId : Device address
     */
    public boolean isOtherHfpConnected(String deviceId) {
        boolean status = false;
        if (mHfpConnectionManager != null
                && (mHfpConnectionManager.getHfpConnectionMap().size() > 1
                || (mHfpConnectionManager.getHfpConnectionMap().size() == 1
                && !mHfpConnectionManager.getHfpConnectionMap()
                .containsKey(deviceId)))) {
            status = true;
        }
        return status;
    }

    /**
     * @brief Method to perform request to change Pbap connection of a device
     *  @param deviceId : Device address
     *  @param connectionStatus : Pbap connection status
     */
    public void performRequestPbapConnectionChange(String deviceId, boolean connectionStatus) {
        if (deviceId != null) {
            if (connectionStatus) {
                mDownloadData = DeviceConstants.TRUE;
                mPbapConnectionManager.setPbapUserConnetRequestMap(deviceId);
                addConnectPbapToQueue(deviceId, true);
            } else {
                addDisconnectPbapToQueue(deviceId);
                //Jira Bug Fix CACDF-2849
                mDownloadData = DeviceConstants.FALSE;
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "DeviceData null");
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONN_POLICY_MGR_PERFORM_REQUEST_PBAP_CONNECTION_DEVICE_DATA_NULL);
        }
    }

    /**
     * @brief Method to process process Profile Type A2dp
     * @param finalStatus : Final status (Connect/Disconnect)
     * @param device : Bluetooth device instance
     * @param isAutoconnection : true if the request is HFP or A2DP auto connection otherwise false
     */
    public void processProfileTypeA2dp(int finalStatus, BluetoothDevice device, boolean isAutoconnection) {
        TraceLog.entryLog();

        if (device != null) {
            int a2dpStatus = getConnectionStatus(device.getAddress(),
                    DeviceConstants.PROFILE_A2DP);
            // Check current and new status are different and new status is connected
            if ((a2dpStatus != finalStatus && finalStatus
                    == DeviceConstants.ConnectionState.CONNECTED) && !isMaximumBtsaConnected()) {
                setLostPopupDisconnectionProgress(null);
                setDmDisconnectedDevice(null);
                setPlatformRequested(false);
                // Connect A2DP if previous status is not connected
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Connect profile type A2DP, "
                        + "DeviceId: " + device.getAddress() + "isAutoconnection: " + isAutoconnection);
                sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_A2DP_CONNECTED,
                        device.getAddress() + " isAutoconnection " + isAutoconnection);
                String deviceIdProfileName = mBtProfileQueueHandler
                        .concatDeviceIdProfileName(device.getAddress(), DeviceServiceConstants.PROFILE_TYPE_A2DP,
                                false,
                                DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL, false, false,
                                DeviceServiceConstants.STRING_EMPTY);
                mConnectionRequestMap.put(deviceIdProfileName, finalStatus);
                if (!isAutoconnection) {
                    mBtProfileQueueHandler.setUserReauthenticateDevice(device.getAddress());
                }
                TraceLog.log("adding to request queue - " + mConnectionRequestMap.toString());
                mBtProfileQueueHandler.clearBtsaStatusVariables();
                mConnectionServiceManagerCallbacks.setIsHfpOrA2dpAutoConnection(isAutoconnection);
                mA2dpConnectionManager.connect(device);
            } else if (a2dpStatus != finalStatus && finalStatus
                    == DeviceConstants.ConnectionState.DISCONNECTED) {
                setLostPopupDisconnectionProgress(mBtProfileQueueHandler.getConnectionProgress());
                setDmDisconnectedDevice(device.getAddress());
                //if the connection is requested from platform, then reset the variables
                if (getPlatformRequested()) {
                    sLogUtility.info(DeviceManagerServiceLogIds.CPM_PLATFORM_RQSTD_DISCONNECTION);
                    setLostPopupDisconnectionProgress(null);
                    setPlatformRequested(false);
                }
                mBtProfileQueueHandler.clearBtsaStatusVariables();
                // Disconnect A2DP if previous status is not disconnected
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "Disconnect profile type A2DP");
                sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_A2DP_DISCONNECTED, device.getAddress());
                mA2dpConnectionManager.disconnect(device);
            } else {
                mBtProfileQueueHandler.processMapOnStatusChange(device.getAddress(),
                        DeviceServiceConstants.PROFILE_TYPE_A2DP, false);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, BT_PRXY_BT_DEV_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_A2DP_BT_DEVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the value to check whether connection is requested by DM or platform
     * @param isPlatformRequested : true if connection requested by platform else false
     */
    public void setPlatformRequested(boolean isPlatformRequested) {
        mIsPlatformRequested = isPlatformRequested;
    }

    /**
     * @brief Method to get the value to check if DM requested or platform requested
     * @return boolean: True if platform requested else false
     */
    public boolean getPlatformRequested() {
        return mIsPlatformRequested;
    }

    /**
     * @brief Method to store the device Id of DM disconnected device
     * @param deviceId : device address of DM disconnected device
     */
    public void setDmDisconnectedDevice(String deviceId) {
        mDeviceIdDisconnected = deviceId;
    }

    /**
     * @brief Method to get the device Id of DM disconnected device
     * @return String: device Id of DM disconnected device
     */
    public String getDmDisconnectedDevice() {
        return mDeviceIdDisconnected;
    }

    /**
     * @brief Method to process process Profile Type Avrcp
     * @param finalStatus : Final status (Connect/Disconnect)
     * @param device : Bluetooth device instance
     */
    public void processProfileTypeAvrcp(int finalStatus, BluetoothDevice device) {
        TraceLog.entryLog();
        if (device != null) {
            int avrcpStatus = getConnectionStatus(device.getAddress(),
                    DeviceConstants.PROFILE_AVRCP);
            // Check current and new status are different and new status is connected
            if (avrcpStatus != finalStatus && finalStatus
                    == DeviceConstants.ConnectionState.CONNECTED) {
                // Connect AVRCP if previous status is not connected
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "Connect profile type AVRCP");
                sLogUtility.info(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_AVRCP_CONNECTED,
                        "AVRCP_Connected", "Connect profile type AVRCP");
            } else if (avrcpStatus != finalStatus && finalStatus
                    == DeviceConstants.ConnectionState.DISCONNECTED) {
                // Disconnect AVRCP if previous status is not disconnected
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "Disconnect profile type AVRCP");
                sLogUtility.info(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_AVRCP_DISCONNECTED,
                        "AVRCP_Disconnect");
                mAvrcpConnectionManager.disconnect(device);
            } else {
                mBtProfileQueueHandler.processMapOnStatusChange(device.getAddress(),
                        DeviceServiceConstants.PROFILE_TYPE_AVRCP, false);
            }
        } else {

            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "processProfileTypeAvrcp()_" + BT_PRXY_BT_DEV_NULL);

            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_AVRCP_DEVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to process processProfileTypeHfp
     * @param finalStatus : Final status (Connect/Disconnect)
     * @param device : Bluetooth device instance
     * @param isAutoconnection : true if the request is HFP or A2DP auto connection otherwise false
     */
    public void processProfileTypeHfp(int finalStatus, BluetoothDevice device, boolean isAutoconnection) {
        TraceLog.entryLog();

        if (device != null) {
            int hfpStatus = getConnectionStatus(device.getAddress(), DeviceConstants.PROFILE_HFP);
            // Check current and new status are different and new status is connected
            if ((hfpStatus != finalStatus && finalStatus
                    == DeviceConstants.ConnectionState.CONNECTED) && !isMaximumHfpConnected()) {
                setLostPopupDisconnectionProgress(null);
                // Connect Hfp if previous status is not connected
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Connect profile type HFP, "
                        + "DeviceId: " + device.getAddress() + "isAutoconnection: " + isAutoconnection);
                sLogUtility.info(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_HFP_CONNECTED,
                        device.getAddress() + " isAutoconnection " + isAutoconnection);
                String deviceIdProfileName = mBtProfileQueueHandler
                        .concatDeviceIdProfileName(device.getAddress(), DeviceServiceConstants.PROFILE_TYPE_HFP,
                                false,
                                DeviceServiceConstants.ConnectionRequestType.REQUEST_TYPE_NORMAL, false, false,
                                DeviceServiceConstants.STRING_EMPTY);
                addDeviceFromHfpMap(device.getAddress());
                mConnectionRequestMap.put(deviceIdProfileName, finalStatus);
                if (!isAutoconnection) {
                    mBtProfileQueueHandler.setUserReauthenticateDevice(device.getAddress());
                }
                TraceLog.log("adding to request queue - " + mConnectionRequestMap.toString());
                mConnectionServiceManagerCallbacks.setIsHfpOrA2dpAutoConnection(isAutoconnection);
                mHfpConnectionManager.connect(device);
            } else if (hfpStatus != finalStatus && finalStatus
                    == DeviceConstants.ConnectionState.DISCONNECTED) {
                setLostPopupDisconnectionProgress(mBtProfileQueueHandler.getConnectionProgress());
                // Disconnect Hfp if previous status is not Disconnected
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Disconnect profile type HFP");
                sLogUtility.info(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_HFP_DISCONNECTED,
                        device.getAddress());
                removeDeviceFromHfpMap(device.getAddress());
                mHfpConnectionManager.disconnect(device);
            } else {
                mBtProfileQueueHandler.processMapOnStatusChange(device.getAddress(),
                        DeviceServiceConstants.PROFILE_TYPE_HFP, false);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "processProfileTypeHfp()_" + BT_PRXY_BT_DEV_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_HFP_BT_DEVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to process process Profile Type Map
     * @param finalStatus : Final status (Connect/Disconnect)
     * @param device : Bluetooth device instance
     */
    public void processProfileTypeMap(int finalStatus, BluetoothDevice device) {
        TraceLog.entryLog();

        if (device != null) {
            int mapStatus = getConnectionStatus(device.getAddress(), DeviceConstants.PROFILE_MAP);
            // Check current and new status are different and new status is connected
            if (mapStatus != finalStatus && finalStatus
                    == DeviceConstants.ConnectionState.CONNECTED) {
                // Connect Map if previous status is not connected
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Connect profile type MAP");
                sLogUtility.info(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_MAP_CONNECTED,
                        "MAPConnected", "Connect profile type MAP");
                mMapConnectionManager.connect(device);
            } else if (mapStatus != finalStatus && finalStatus
                    == DeviceConstants.ConnectionState.DISCONNECTED) {
                // Disconnect Map if previous status is not disconnected
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Disconnect profile type MAP");
                sLogUtility.info(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_MAP_DISCONNECTED,
                        "MAPDisconnect", "Disconnect profile type MAP");
                mMapConnectionManager.disconnect(device);
            } else {
                mBtProfileQueueHandler.processMapOnStatusChange(device.getAddress(),
                        DeviceServiceConstants.PROFILE_TYPE_MAP, false);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "processProfileTypeMap()_" + BT_PRXY_BT_DEV_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_MAP_BT_DEVICE_NULL);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to process process Profile Type Pbap
     * @param finalStatus : Final status (Connect/Disconnect)
     * @param device : Bluetooth device instance
     */
    public void processProfileTypePbap(int finalStatus, BluetoothDevice device) {
        TraceLog.entryLog();

        if (device != null) {
            int pbapStatus = getConnectionStatus(device.getAddress(), DeviceConstants.PROFILE_PBAP);
            // Check current and new status are different and new status is connected
            if (pbapStatus != finalStatus && finalStatus
                    == DeviceConstants.ConnectionState.CONNECTED) {
                // Connect Pbap if previous status is not connected
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Connect profile type PBAP");
                sLogUtility.info(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_PBAP_CONNECTED,
                        device.getAddress());
                mPbapConnectionManager.connect(device);
            } else if (pbapStatus != finalStatus && finalStatus
                    == DeviceConstants.ConnectionState.DISCONNECTED) {
                // Disconnect Pbap if previous status is not disconnected
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "Disconnect profile type PBAP");
                sLogUtility.info(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_PBAP_DISCONNECTED,
                        device.getAddress());
                mPbapConnectionManager.disconnect(device);
            } else {
                mBtProfileQueueHandler.processMapOnStatusChange(device.getAddress(),
                        DeviceServiceConstants.PROFILE_TYPE_PBAP, false);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "processProfileTypePbap()_" + BT_PRXY_BT_DEV_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_PBAP_BT_DEVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Removes BT supporting profiles from DeviceData
     * @param deviceId : Device Id
     * @return boolean : true if HFP supporting profile is removed
     */
    public boolean removeBtSupportingProfiles(String deviceId) {
        TraceLog.entryLog();
        boolean isSupportChanged = false;
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, BTP_RBTSP + BT_PROXY_DEV_ID + deviceId + "]");

        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_REMOVE_BT_SUPPORTING_PROFILES, deviceId);
        DeviceData deviceData = mPairedDeviceListMap.getDeviceData(deviceId);
        if (deviceData != null) {
            List<Integer> supportingProfiles = deviceData.getSupportingProfiles();
            if (supportingProfiles != null) {
                // This is to notify method invoker if there is actual change in support
                if (supportingProfiles.contains(DeviceConstants.PROFILE_HFP)) {
                    isSupportChanged = true;
                }
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceData before updating = ["
                        + deviceData + "]");
                supportingProfiles.remove(Integer.valueOf(DeviceConstants.PROFILE_HFP));
                supportingProfiles.remove(Integer.valueOf(DeviceConstants.PROFILE_A2DP));
                supportingProfiles.remove(Integer.valueOf(DeviceConstants.PROFILE_AVRCP));
                supportingProfiles.remove(Integer.valueOf(DeviceConstants.PROFILE_PBAP));
                supportingProfiles.remove(Integer.valueOf(DeviceConstants.PROFILE_MAP));
                deviceData.setSupportingProfiles(supportingProfiles);
                deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_HFP, false);
                deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_A2DP, false);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceData after updating = ["
                        + deviceData + "]");
                mPairedDeviceListMap.put(deviceId, deviceData);
                mConnectionServiceManagerCallbacks.setSupportedProfilesToDlm(deviceId, supportingProfiles);
                mConnectionServiceManagerCallbacks
                        .setProfileEnableStatusToDlm(deviceId, deviceData.getProfileEnableStatus());
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "supportingProfiles is null");
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "removeBtSupportingProfiles()_" + BT_PRXY_DEV_DATA_NULL);
        }
        String params = "removeBtSupportingProfiles deviceId=" + deviceId + ", isSupportChanged=" + isSupportChanged;
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, params);
        TraceLog.exitLog();
        return isSupportChanged;
    }

    /**
     * @brief Function used to provide Phonebook access permission to our application
     * @param device : Bluetooth device object, which needs Phonebook access permission
     * @return boolean : True if setPhonebookAccessPermission is success, else false
     */
    public boolean setPhonebookAccessPermission(BluetoothDevice device) {
        return mPbapConnectionManager.setPhonebookAccessPermission(device);
    }

    /**
     * @brief Method to remove connection status from all profiles
     * @param device : Bluetooth device instance
     */
    public void removeConnectionStatusFromAllProfiles(BluetoothDevice device) {
        TraceLog.entryLog();
        if (mHfpConnectionManager != null) {
            mHfpConnectionManager.removeDeviceFromMap(device);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONN_POLICY_MGR_REMOVE_CONN_STATUS_FROM_ALL_PROFILES_HFP_NULL);
        }

        if (mPbapConnectionManager != null) {
            mPbapConnectionManager.removeDeviceFromMap(device);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONN_POLICY_MGR_REMOVE_CONN_STATUS_FROM_ALL_PROFILES_PBAP_NULL);
        }

        if (mMapConnectionManager != null) {
            mMapConnectionManager.removeDeviceFromMap(device);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONN_POLICY_MGR_REMOVE_CONN_STATUS_FROM_ALL_PROFILES_MAP_NULL);
        }

        if (mA2dpConnectionManager != null) {
            mA2dpConnectionManager.removeDeviceFromMap(device);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONN_POLICY_MGR_REMOVE_CONN_STATUS_FROM_ALL_PROFILES_A2DP_NULL);
        }

        if (mAvrcpConnectionManager != null) {
            mAvrcpConnectionManager.removeDeviceFromMap(device);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONN_POLICY_MGR_REMOVE_CONN_STATUS_FROM_ALL_PROFILES_AVRCP_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to replace connected device during pairing or function icon press.
     * @param deviceIdToDisconnect : Device id which needs to be disconnected
     * @param deviceIdToConnect : Device id which needs to be connected
     */
    public void replaceA2dpConnectedDevice(String deviceIdToDisconnect, String deviceIdToConnect) {
        TraceLog.entryLog();
        if (deviceIdToDisconnect != null && !deviceIdToDisconnect.isEmpty()) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "deviceIdToDisconnect : " + deviceIdToDisconnect);
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_REP_A2DP_CONN_DEVICE_DEVID_TO_DISCONN,
                    deviceIdToDisconnect);
            addConnectA2dpToQueue(deviceIdToDisconnect, false);
            addDisconnectAvrcpToQueue(deviceIdToDisconnect);
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "deviceId To Disconnect is null or empty");
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .DEV_MGR_CONN_POLICY_MGR_REP_A2DP_CONN_DEVICE_DEVID_TO_DISCONNECT_NULL_OR_EMPTY);
        }
        if (deviceIdToConnect != null && !deviceIdToConnect.isEmpty()) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "deviceIdToConnect : " + deviceIdToConnect);
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_REP_A2DP_CONN_DEVICE_DEVID_TO_CONN,
                    deviceIdToConnect);
            addConnectA2dpToQueue(deviceIdToConnect, false);
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "deviceId To Connect is null or empty");
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .DEV_MGR_CONN_POLICY_MGR_REP_A2DP_CONN_DEVICE_DEVID_TO_CONNECT_NULL_OR_EMPTY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Set current information into bluetooth adapter.
     * @param name : BluetoothOobInfo name.
     * @param linkKey : Link key.
     * @param mac : Mac address.
     * @param linkKeyType : Link key type.
     * @return True: Set BluetoothOobInfo is success.
     *         False: Set BluetoothOobInfo failed.
     */
    public boolean setBluetoothOobInfo(String name, String mac, String linkKey, int linkKeyType) {
        TraceLog.entryLog();
        boolean returnVal = false;
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "BluetoothOobInfo Name : "
                + name + "LinkKey : " + linkKey + "Mac : " + mac + "linkKeyType : " + linkKeyType);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_SET_BT_INFO_NAME, name,
                "BluetoothOobInfo Name : " + name);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_SET_BT_INFO_LINK_KEY, linkKey,
                "BluetoothOobInfo linkKey : " + linkKey);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_SET_BT_INFO_MAC, mac,
                "BluetoothOobInfo mac : " + mac);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_SET_BT_INFO_LINK_KEY_TYPE,
                linkKeyType, "BluetoothOobInfo linkKeyType : " + linkKeyType);
        mOobSetDeviceAddress = mac;
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mOobSetDeviceAddress = ["
                + mOobSetDeviceAddress + "]");
        if (mBluetoothCallbackManager != null) {
            IBluetooth iBluetooth = mBluetoothCallbackManager.getIBluetooth();
            if (iBluetooth != null) {
                try {
                    returnVal = iBluetooth.setBluetoothOobInfo(name, mac, linkKey, linkKeyType);
                } catch (RemoteException remoteException) {
                    TraceLog.exceptionLog("Exception in setMultiPhoneSupport ",
                            remoteException);
                }
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "iBluetooth is null");
                sLogUtility.warn(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_SET_BT_INFO_BT_NULL);
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "mBluetoothCallbackManager is null");
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Return val = " + returnVal);
        TraceLog.exitLog();
        return returnVal;
    }

    /**
     * @brief method used to get the last disconnected HFP data
     * @return PreviousConnectionData info about previous disconnected hfp and a2dp data
     */
    public PreviousConnectionData getLastDisconnectedHfpAndA2dpData() {
        if (mLastDisconnectedHfpData != null) {
            sLogUtility.info(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_LAST_DISCONNECTED_HFP_DATA, "data - "
                    + mLastDisconnectedHfpData);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "data" + mLastDisconnectedHfpData);
        } else {
            mLastDisconnectedHfpData = new PreviousConnectionData();
        }
        return mLastDisconnectedHfpData;
    }

    /**
     * @brief Checks if mLastDisconnectedHfpData is null
     * @return boolean : true if mLastDisconnectedHfpData is null
     */
    public boolean isLastDisconnectedHfpDataNull() {
        boolean value = (mLastDisconnectedHfpData == null);
        sLogUtility.info(DeviceManagerServiceLogIds.BP_IS_LAST_DISCONNECTED_HFP_DATA_NULL, value);
        return value;
    }

    /**
     * @brief Method used to initialize the last disconnect data
     */
    public void initializeLastDisconnectedHfpData() {
        if (mLastDisconnectedHfpData == null) {
            mLastDisconnectedHfpData = new PreviousConnectionData();
        }
    }

    /**
     * @brief Method to set Last Disconnected HFP data
     * @param profile : Profile type as integer
     * @param status : connection status
     * @param deviceId : Device id as string
     */
    public void setLastDisconnectedHfpData(int profile, int status, String deviceId) {
        TraceLog.entryLog();
        if (mLastDisconnectedHfpData == null) {
            mLastDisconnectedHfpData = new PreviousConnectionData();
        }
        mLastDisconnectedHfpData.setPreviousHfpDeviceId(deviceId);
        mLastDisconnectedHfpData.setPreviousProfile(profile);
        mLastDisconnectedHfpData.setPreviousStatus(status);
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_SET_PREVIOUS_DISCONNECT_PROFILE, "profile - "
                + profile);
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_SET_PREVIOUS_DISCONNECT_STATUS, "status - "
                + status);
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_SET_PREVIOUS_DISCONNECTED_DEVICE_ID, deviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Last Disconnected HFP data
     * @param profile : Profile type as integer
     * @param status : connection status
     * @param deviceId : Device id as string
     */
    public void setLastDisconnectedA2dpData(int profile, int status, String deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_SET_PREVIOUS_DISCONNECT_PROFILE, new Integer[] {profile, status});
        if (deviceId != null) {
            sLogUtility.info(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_SET_PREVIOUS_DISCONNECTED_DEVICE_ID, deviceId);
            if (mLastDisconnectedHfpData == null) {
                mLastDisconnectedHfpData = new PreviousConnectionData();
            }
            mLastDisconnectedHfpData.setPreviousA2dpDeviceId(deviceId);
            mLastDisconnectedHfpData.setPreviousA2dpProfile(profile);
            mLastDisconnectedHfpData.setPreviousStatus(status);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "deviceId is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to stop AutoConnection After Validation
     */
    public void stopAutoConnectionAfterValidation() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "stopping auto connection");
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_STOP_AUTO_CONNECTION_AFTER_VALIDATION);
        if (mBtProfileQueueHandler.isAutoConnection()) {
            mBtProfileQueueHandler.setAutoConnection(false);
            mBtProfileQueueHandler.removeAllItemsFromQueue();
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "No auto connection");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to stop AutoConnection
     */
    public void stopAutoConnection() {
        TraceLog.entryLog();
        mBtProfileQueueHandler.setAutoConnection(false);
        mBtProfileQueueHandler.removeAllItemsFromQueue();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to stop AutoConnection
     *
     */
    public void stopAutoConnectionFromHmi() {
        TraceLog.entryLog();
        if (mBtProfileQueueHandler.isAutoConnection()) {
            mBtProfileQueueHandler.setAutoConnection(false);
            mBtProfileQueueHandler.removeAllDevicesConnectedStatusFromProfileMap();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set BT on status
     * @param btOnStatus : Status for the same.
     */
    public void setBtOnStatus(boolean btOnStatus) {
        this.mBtOnStatus = btOnStatus;
    }

    /**
     * @brief Method used to get the Bt connected device list.
     * @param profile : profile
     * @return List
     */
    public List<BluetoothDevice> getBtConnectedDeviceList(int profile) {
        List<BluetoothDevice> deviceList = null;
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_GET_CONN_DEV_LIST_ARG_PROFILE,
                profile);
        switch (profile) {
            case DeviceConstants.PROFILE_HFP:
                deviceList = mHfpConnectionManager.getConnectedDeviceList();
                break;
            case DeviceConstants.PROFILE_PBAP:
                deviceList = mPbapConnectionManager.getConnectedDeviceList();
                break;
            case DeviceConstants.PROFILE_MAP:
                deviceList = mMapConnectionManager.getConnectedDeviceList();
                break;
            case DeviceConstants.PROFILE_A2DP:
                deviceList = mA2dpConnectionManager.getConnectedDeviceList();
                break;
            case DeviceConstants.PROFILE_AVRCP:
                deviceList = mAvrcpConnectionManager.getConnectedDeviceList();
                break;
            default:
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "profile null");
                break;
        }
        return deviceList;
    }

    /**
     * @brief Method used to create bond for search function.
     * @param deviceId : device address
     * @return boolean : Status
     */
    public boolean createBond(String deviceId) {
        boolean status = false;
        BluetoothDevice bluetoothDevice = mFoundBluetoothDeviceListMap.get(deviceId);
        if (bluetoothDevice != null) {
            status = bluetoothDevice.createBond();
            setCurrentBondingDevice(bluetoothDevice.getAddress());
            startBondingStartedTimer();
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "bluetoothDevice is null");
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Setter method for mCurrentBondingDevice. Do not use this method to clear this variable.
     *        Use the unset method for clearing
     * @param btAddress : Bluetooth address of device
     */
    public void setCurrentBondingDevice(String btAddress) {
        sLogUtility.info(DeviceManagerServiceLogIds.BP_SET_CURRENT_BONDING_DEVICE, "" + btAddress);
        mCurrentBondingDevice = btAddress;
        mConnectionServiceManagerCallbacks.setCurrentBondingDevice(mCurrentBondingDevice);
    }

    /**
     * @brief Method to safely clear mCurrentBondingDevice when bond state changes
     * @param btAddress : Bluetooth address of device
     */
    public void unsetCurrentBondingDevice(String btAddress) {
        String logParams = "btAddress=" + btAddress + ", mCurrentBondingDevice=" + mCurrentBondingDevice;
        sLogUtility.info(DeviceManagerServiceLogIds.BP_UNSET_CURRENT_BONDING_DEVICE, logParams);
        if (btAddress != null && btAddress.equals(mCurrentBondingDevice)) {
            mCurrentBondingDevice = DeviceServiceConstants.STRING_EMPTY;
            mConnectionServiceManagerCallbacks.setCurrentBondingDevice(mCurrentBondingDevice);
        } else {
            // Do not unset for other devices' bond state changes
        }
    }

    /**
     * @brief Method to start bonding started timer
     */
    private void startBondingStartedTimer() {
        TraceLog.entryLog();
        if (mBondingStartedTimer != null) {
            mBondingStartedTimer.cancel();
        }
        BondingTimerTask bondingTimerTask = new BondingTimerTask();
        mBondingStartedTimer = new Timer();
        mBondingStartedTimer.schedule(bondingTimerTask,
                DeviceServiceConstants.CREATE_BOND_TIMEOUT);
        TraceLog.exitLog();
    }

    /**
     * @brief This timer should start once the ssp pairing screen is notified to the user.
     * @param deviceData : Instance of DeviceData
     */
    public void startAuthenticationWaitTimer(DeviceData deviceData) {
        TraceLog.entryLog();
        cancelAuthenticationWaitTimer();
        mAuthenticationWaitHandler = new Handler();
        mAuthenticationWaitHandler.postDelayed(() -> {
            sLogUtility.info(DeviceManagerServiceLogIds.BP_START_AUTHENTICATION_TIMER);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Timeout occurred!"
                    + " notifying  Pairing failure to HMI");
            mConnectionServiceManagerCallbacks.notifyPairingFailureStatus(DeviceConstants.FAILURE, deviceData);
        }, DeviceServiceConstants.AUTHENTICATION_WAIT_TIMEOUT);

        TraceLog.exitLog();
    }

    /**
     * @brief Method to cancel ongoing authentication wait timer
     */
    public void cancelAuthenticationWaitTimer() {
        TraceLog.entryLog();
        //Pairing request accepted, cancelling SSp pairing failure timeout.
        if (mAuthenticationWaitHandler != null) {
            mAuthenticationWaitHandler.removeCallbacksAndMessages(null);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set discovery status
     * @param discoveryStatus : status
     * @return boolean : status
     */
    public boolean setDiscoveryMode(boolean discoveryStatus) {
        TraceLog.entryLog();
        boolean status = false;
        mCurrentDiscoveryModeStatus = discoveryStatus;
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "setDiscoveryMode discoveryStatus : " + discoveryStatus);
        sLogUtility.info(DeviceManagerServiceLogIds.DM_BP_DISCOVERY_MODE, discoveryStatus);
        if (mBluetoothAdapter.isDiscovering()) {
            // Bluetooth is already in modo discovery mode, we cancel to restart it again
            status = mBluetoothAdapter.cancelDiscovery();
        }
        if (discoveryStatus) {
            //clear old items from mfoundBluetoothDeviceListMap and mBluetoothFoundDeviceList
            mFoundBluetoothDeviceListMap.clear();
            mBluetoothFoundDeviceList.clear();
            //RACDF-1207: need to enable LOCATION_MODE before starting discovery mode.
            mConnectionServiceManagerCallbacks.turnOnLocationMode();

            status = mBluetoothAdapter.startDiscovery();
            //CACDF-40756 - Searching for devices may take 12 seconds or more - Added Timer (12 sec)
            if (mDiscoveryModeTimeHandler != null) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "mDiscoveryModeTimeHandler not null");
                sLogUtility.info(DeviceManagerServiceLogIds.DM_BP_DISCOVERY_MODE_HANDLER_NOT_NULL);
                mDiscoveryModeTimeHandler.removeCallbacks(mRunnable);
                mRunnable = new DiscoveryModeTimeout();
                mDiscoveryModeTimeHandler.postDelayed(mRunnable,
                        DeviceServiceConstants.DISCOVERY_MODE_TIMEOUT);
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "mDiscoveryModeTimeHandler instance null");
                sLogUtility.info(DeviceManagerServiceLogIds.DM_BP_DISCOVERY_MODE_HANDLER_NULL);
                mDiscoveryModeTimeHandler = new Handler(Looper.getMainLooper());
                mRunnable = new DiscoveryModeTimeout();
                mDiscoveryModeTimeHandler.postDelayed(mRunnable,
                        DeviceServiceConstants.DISCOVERY_MODE_TIMEOUT);
            }
        } else {
            if (mDiscoveryModeTimeHandler != null) {
                mDiscoveryModeTimeHandler.removeCallbacks(mRunnable);
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                        "mDiscoveryModeTimeHandler is null");
                sLogUtility.warn(
                        DeviceManagerServiceLogIds.DM_BP_DISCOVERY_MODE_HANDLER_NULL_MODE_FALSE);
            }
        }

        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method used to check and disconnect BT profiles when projection request triggers
     * @param deviceId : DeviceId for the device
     * @param profileType : Profile type which needs to be disconnected.
     */
    public void forceDisconnectProfile(@NonNull String deviceId, @NonNull String profileType) {
        TraceLog.entryLog();
        int profile = DeviceUtility.getProfileIdByName(profileType);
        sLogUtility.info(DeviceManagerServiceLogIds
                .BP_FORCE_DISCONNECT_PROFILE, profileType);
        DeviceData deviceData = mConnectionServiceManagerCallbacks.getDeviceData(deviceId);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "forceDisconnectProfile deviceIdProcessing=" + deviceId
                + ", profileType=" + profileType + ", profile=" + profile);
        sLogUtility.info(DeviceManagerServiceLogIds
                .BP_FORCE_DISCONNECT_DEVICE_ID, deviceId);
        if (deviceData != null) {
            HashMap<Integer, Integer> connectionMap = deviceData.getProfileMap();
            if (connectionMap != null && connectionMap.get(profile) != DeviceConstants
                    .ConnectionState.DISCONNECTING) {
                BluetoothDevice device = getBluetoothDeviceFromId(deviceId);
                switch (profileType) {
                    case DeviceServiceConstants.PROFILE_TYPE_HFP:
                        mHfpConnectionManager.disconnect(device);
                        break;

                    case DeviceServiceConstants.PROFILE_TYPE_A2DP:
                        mA2dpConnectionManager.disconnect(device);
                        break;

                    case DeviceServiceConstants.PROFILE_TYPE_MAP:
                        mMapConnectionManager.disconnect(device);
                        break;

                    case DeviceServiceConstants.PROFILE_TYPE_AVRCP:
                        mAvrcpConnectionManager.disconnect(device);
                        break;

                    case DeviceServiceConstants.PROFILE_TYPE_PBAP:
                        mPbapConnectionManager.disconnect(device);
                        break;

                    default:
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "invalid profile: "
                                + profileType);
                        break;
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "deviceData null");
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_DEVICE_DATA_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to cancel timer
     * @param bluetoothDevice : Instance of BluetoothDevice
     */
    public void cancelTimer(BluetoothDevice bluetoothDevice) {
        if (bluetoothDevice.getAddress().equals(mCurrentBondingDevice)) {
            if (mBondingStartedTimer != null) {
                sLogUtility.info(DeviceManagerServiceLogIds.BP_CANCEL_TIMER, bluetoothDevice.getAddress());
                mBondingStartedTimer.cancel();
            } else {
                sLogUtility.info(DeviceManagerServiceLogIds.BP_CANCEL_TIMER_NULL, bluetoothDevice.getAddress());
            }
        }
    }

    /**
     * @brief Method used to cancel timer for queue processing
     * @param deviceData : Instance of DeviceData.
     * @param profileType : Profile for the device.
     */
    public void cancelTimer(DeviceData deviceData, int profileType) {
        TraceLog.entryLog();
        String profile = DeviceUtility.getProfileTypeId(profileType);
        String deviceId = deviceData.getDeviceId();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "profile: " + profile + "deviceId:"
                + deviceId);
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_CANCEL_TIMER_PROFILE, profile);
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_CANCEL_TIMER_DEVICE_ID, deviceId);
        String connectionProgress = mBtProfileQueueHandler.getConnectionProgress();
        if (connectionProgress != null) {
            String devIdProcessing = mBtProfileQueueHandler.getDeviceId(connectionProgress);
            String profileProcessing = mBtProfileQueueHandler.getProfileName(connectionProgress);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "devIdProcessing: "
                    + devIdProcessing + "profileProcessing:" + profileProcessing);
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_CANCEL_TIMER_PROFILE_PROCESSING,
                    profileProcessing);
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_CANCEL_TIMER_DEVICE_ID_PROCESSING,
                    devIdProcessing);
            if (deviceId.equalsIgnoreCase(devIdProcessing) && profile
                    .equalsIgnoreCase(profileProcessing)) {
                mBtProfileQueueHandler.cancelTimer();
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "No need to cancel timer");
                sLogUtility.info(DeviceManagerServiceLogIds.CPM_CANCEL_TIMER_NOT_TRIGGERED);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "connection progress null");
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_CANCEL_TIMER_CONN_PROGRESS_NULL);
        }
    }

    /**
     * @brief Method used to update pbap status
     * @param address : BT address
     * @param autoDownloadStatus : PBAP download status
     */
    public void checkAndUpdatePbapStatus(String address, boolean autoDownloadStatus) {
        TraceLog.entryLog();
        int hfpConnectionCount = mHfpConnectionManager.getHfpConnectionMap().size();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "hfpConnectionCount : "
                + hfpConnectionCount + " mPbapStatusNeedToUpdate : " + mDeviceNeedToConnectPbap
                + " " + "deviceId : " + address);
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_CONN_POLICY_MGR_CHECK_UPDATE_PBAP_STATUS_HFP_COUNT,
                hfpConnectionCount);
        if (mDeviceNeedToConnectPbap != null) {
            sLogUtility.info(DeviceManagerServiceLogIds
                    .DEV_MGR_CPM_CHECK_UPDATE_PBAP_STATUS_DEVICE, mDeviceNeedToConnectPbap);
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "mPbapStatusNeedToUpdate is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.BP_CAUPS_MPBAP_STATUS_NEED_TO_UPDATE_NULL);
        }
        if (mDeviceNeedToConnectPbap != null && (hfpConnectionCount <= DeviceServiceConstants
                .ARRAY_INDEX_TWO)) {
            if (isDeviceHfpPreviouslyConnected(mDeviceNeedToConnectPbap)) {
                handlePbapConnect(mDeviceNeedToConnectPbap, autoDownloadStatus);
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                        "HFP Profile is not connected");
            }
            mDeviceNeedToConnectPbap = null;
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                    "mDeviceNeedToConnectPbap is null or hfpConnectionCount > 2");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set PBAP connected device
     * @param address : BT address
     */
    public void setPbapConnectedDevice(String address) {
        mDeviceNeedToConnectPbap = address;
    }

    /**
     * @breif Method to invoke PBAP connection on device replacement.
     * @param deviceId : represents the device id.
     * @param autoDownloadStatus : PBAP download status
     */
    public void handlePbapConnect(String deviceId, boolean autoDownloadStatus) {
        if (deviceId != null) {
            sLogUtility.info(DeviceManagerServiceLogIds.CON_POLICY_MNGR_HANDLE_PBAP_CONNECT,
                    deviceId);
            sLogUtility.info(DeviceManagerServiceLogIds.CON_POLICY_MNGR_AUTO_DOWNLOAD_STATE,
                    autoDownloadStatus);
            sLogUtility.info(DeviceManagerServiceLogIds.CON_POLICY_MNGR_DOWNLOAD_STATE,
                    isPbapDownloading());
            int pbapStatus = getConnectionStatus(deviceId, DeviceConstants.PROFILE_PBAP);
            if (autoDownloadStatus || isPbapDownloading()) {
                if (pbapStatus == DeviceConstants.ConnectionState.CONNECTED) {
                    mConnectionServiceManagerCallbacks.updatePbapProfileStatus(DeviceConstants
                            .ConnectionState.CONNECTED, deviceId);
                    setPbapDownloadStatus(false);
                } else {
                    addConnectPbapToQueue(deviceId, false);
                }
            } else {
                addDisconnectPbapToQueue(deviceId);
            }
        } else {
            sLogUtility.info(DeviceManagerServiceLogIds
                    .CON_POLICY_MNGR_HANDLE_PBAP_CONNECT_DEVICE_ID_NULL);
        }
    }

    /**
     * @brief Checks if given integer list contains BT profiles
     * @param supportingProfiles : List of Supporting Profiles
     * @return true if list contains any BT profiles
     */
    public boolean isBtProfilesSupported(List<Integer> supportingProfiles) {
        boolean isBtProfilesSupported = false;
        if (supportingProfiles != null) {
            isBtProfilesSupported = supportingProfiles.contains(DeviceConstants.PROFILE_HFP)
                    || supportingProfiles.contains(DeviceConstants.PROFILE_A2DP)
                    || supportingProfiles.contains(DeviceConstants.PROFILE_AVRCP)
                    || supportingProfiles.contains(DeviceConstants.PROFILE_PBAP)
                    || supportingProfiles.contains(DeviceConstants.PROFILE_MAP);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "supportingProfiles is null");
        }
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_IS_BT_PROFILES_SUPPORTED, isBtProfilesSupported);
        return isBtProfilesSupported;
    }

    /**
     * @brief Method used to clear connection progress.
     */
    public void clearConnectionProgress() {
        TraceLog.entryLog();
        mBtProfileQueueHandler.clearConnectionProgress();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get the connection lost popup progress
     * @return String : device details
     */
    public String getLostPopupConnectionProgress() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtProfileQueueHandler.getLostPopupConnectionProgress();
    }

    /**
     * @brief Method used to get the connection lost popup disconnection device details
     * @return String : device details
     */
    public String getLostPopupDisconnectionProgress() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mLostPopupDisconnectionProgress;
    }

    /**
     * @brief Method used to set the connection lost popup disconnection device details
     * @param disconnectionProgress : device details
     */
    public void setLostPopupDisconnectionProgress(String disconnectionProgress) {
        TraceLog.entryLog();
        mLostPopupDisconnectionProgress = disconnectionProgress;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update connection progress
     * @param deviceIdToRemove : device id
     * @param btAddress : device address
     */
    public void updateConnectionProgress(String deviceIdToRemove, String btAddress) {
        TraceLog.entryLog();
        mBtProfileQueueHandler.updateConnectionProgress(deviceIdToRemove, btAddress);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to handle ACL state change.
     * @param action : ACL actions.
     * @param address : Bluetooth address
     */
    public void handleAclStateChange(String action, String address) {
        TraceLog.entryLog();
        // fix for CACDF-34274 : DeviceUnAvailable popup need to show in case
        // of  BT off or device out of range
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "handleAclStateChange action" + action
                + " address" + address);
        if (address != null) {
            if (action.equals(BluetoothDevice.ACTION_ACL_CONNECTED)) {
                mAclConnectedList.add(address);
            } else if (action.equals(BluetoothDevice.ACTION_ACL_DISCONNECTED)) {
                if (mAclConnectedList.contains(address)) {
                    sLogUtility.info(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_ACL_DISCONNECTED_ON, address);
                    mAclConnectedList.remove(address);
                }
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "Invalid case");
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "BT address null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used check if ACL list contains the device.
     * @param deviceId : device id
     * @return boolean: status
     */
    public boolean isAclListContainsDeviceId(String deviceId) {
        TraceLog.entryLog();
        boolean status = false;
        if (mAclConnectedList.contains(deviceId)) {
            status = true;
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method used to remove device from HFP connected Map.
     * @param address : device address
     */
    public void removeDeviceFromHfpMap(String address) {
        TraceLog.entryLog();
        // CACDF-79693 : Remove user trigger map,once device is deleted/ HFP is disconnected.
        if (mPbapConnectionManager != null) {
            mPbapConnectionManager.removeDeviceFromPbapMap(address);
        }
        if (!address.isEmpty() && mHfpConnectionMapTriggeredFromDm.contains(address)) {
            mHfpConnectionMapTriggeredFromDm.remove(address);
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "Device not removed from hfp map");
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CPM_IS_DEVICE_NOT_REMOVED_FROM_HFP_MAP);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to add device into HFP connected Map.
     * @param address : device address
     */
    private void addDeviceFromHfpMap(String address) {
        TraceLog.entryLog();
        if (!address.isEmpty() && !mHfpConnectionMapTriggeredFromDm.contains(address)) {
            mHfpConnectionMapTriggeredFromDm.add(address);
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "Device not added to hfp map");
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CPM_IS_DEVICE_NOT_ADDED_TO_HFP_MAP);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check whether the incoming will exceed the max limit.
     * @param deviceId : represents the device address
     * @param profile : represents the profile.
     * @return Boolean : returns true, if max limit is reached.
     */
    public boolean isMaxLimitReachedOnThisConnection(String deviceId, int profile) {
        TraceLog.entryLog();
        boolean isMaxLimitReached = false;
        //As of now, handled only for HFP profile
        if (profile == DeviceConstants.PROFILE_HFP) {
            ArrayList<String> hfpConnectedList = new ArrayList<>(mHfpConnectionManager.getHfpConnectionMap().keySet());
            //remove device, if current device is already added.
            int hfpCount = hfpConnectedList.size();
            if (hfpConnectedList.contains(deviceId)) {
                hfpCount--;
            }

            // if this request is not DM request and already a request in progress,
            // then priority will be for requested profile.
            if (!isDevicePresentInHfpConnectedMap(deviceId)
                    && !mHfpConnectionMapTriggeredFromDm.isEmpty()) {
                hfpCount++;
            }

            isMaxLimitReached = (hfpCount > getMaxHfpCount());
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "isMaxLimitReachedOnThisConnection : " + isMaxLimitReached);
        sLogUtility.info(DeviceManagerServiceLogIds.BP_IS_MAX_CONNECTED, isMaxLimitReached);
        TraceLog.exitLog();
        return isMaxLimitReached;
    }

    /**
     * @brief Method to get Maximum HFP connection
     * @return Integer : Returns 1 when Multiphone is enabled, else zero.
     */
    private int getMaxHfpCount() {
        return  mConnectionServiceManagerCallbacks.isMultiPhoneSupportEnabled()
                ? DeviceServiceConstants.ARRAY_INDEX_ONE : DeviceServiceConstants.ARRAY_INDEX_ZERO;
    }


    /**
     * @brief Method used check if the device is present in HFP connected Map.
     * @param deviceId : device id of the device
     * @return boolean: status value used to check whether the device is present in Hfp map.
     *                   true if device present in map else return false.
     */
    public boolean isDevicePresentInHfpConnectedMap(String deviceId) {
        TraceLog.entryLog();
        boolean status = false;
        if (deviceId != null && !deviceId.isEmpty()
                && mHfpConnectionMapTriggeredFromDm.contains(deviceId)) {
            status = true;
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "Status:" + status);
        TraceLog.exitLog();
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_IS_DEVICE_PRESENT_IN_HFP_MAP_STATUS, status);
        return status;
    }

    /**
     * @brief Method used to clear list of devices for which DM requested HFP connection
     */
    public void clearHfpConnectionMapTriggeredFromDm() {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.BP_CLEAR_HFP_CONN_MAP_ON_BT_OFF);
        mHfpConnectionMapTriggeredFromDm.clear();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get E call type
     * @return Integer : returns the current Emergency Call type
     */
    public int getECallStatus() {
        TraceLog.entryLog();
        sLogUtility.warn(DeviceManagerServiceLogIds.DMS_BLUETOOTH_PROXY_GET_ECALL_STATUS);
        TraceLog.exitLog();
        return mEcallType;
    }

    /**
     * @brief Method used to handle E call status changes
     * @param callType : represents the call_type
     * @param callStatus : represents the call_state
     */
    public void handleTbmCallStatusChanged(int callType, int callStatus) {
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_HANDLE_TBM_CALL_STATUS_CHANGED, new
                Integer[]{callType, callStatus, mTbmCallStatus});
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "TBM E Call: Type -> " + callType
                + "  Status -> " + callStatus);
        mEcallType = callType;
        if (mTbmCallStatus != callStatus) {
            switch (callStatus) {
                case DeviceConstants.EPhoneCallStatus.FAILED:
                    handleTbmFailed(callType);
                    break;

                case DeviceConstants.EPhoneCallStatus.STARTED:
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "E call started");
                    //handle Call scenario when Ecall starts
                    handleCallAtTbmStart();
                    disconnectAllProfilesIfEcallActive();
                    break;

                case DeviceConstants.EPhoneCallStatus.TERMINATED:
                    handleTbmTerminated();
                    break;

                default:
                    break;
            }
            mTbmCallStatus = callStatus;
            //failed status is also considered as terminate status.
            if (mEventProducer != null) {
                mEventProducer.notifyTbmCallStatusChanged((callStatus == DeviceConstants
                        .EPhoneCallStatus.STARTED
                        || callStatus == DeviceConstants.EPhoneCallStatus.BLUETOOTH_SUPPRESSION)
                        ? DeviceConstants.EPhoneCallStatus.STARTED : DeviceConstants.EPhoneCallStatus.TERMINATED);
            }
        }
    }

    /**
     * @brief Method used to handle Call scenario when Ecall starts
     */
    private void handleCallAtTbmStart() {
        TraceLog.entryLog();
        if (mConnectionServiceManagerCallbacks != null) {
            List<CallData> callDataList = mConnectionServiceManagerCallbacks.getCurrentCallList();
            if (callDataList != null && !callDataList.isEmpty()) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Size:" + callDataList.size());
                sLogUtility.info(DeviceManagerServiceLogIds.DMS_BLUETOOTH_PROXY_CALL_DATA_LIST_SIZE,
                        callDataList.size());
                if (mEventProducer != null) {
                    mEventProducer.notifyActiveCallInProgress();
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mEventProducer is null");
                    sLogUtility.warn(DeviceManagerServiceLogIds.DMS_BLUETOOTH_PROXY_EVENT_PRODUCER_NULL);
                }
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "mConnectionServiceManagerCallbacks is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.DMS_BLUETOOTH_PROXY_EVENT_CNNPOLICY_MGR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to disconnect profiles when E call
     */
    private void disconnectAllProfilesIfEcallActive() {
        TraceLog.entryLog();
        sLogUtility.warn(DeviceManagerServiceLogIds.DMS_BLUETOOTH_PROXY_DISSCONNECT_ALL_PROFILES);
        clearLastActiveProjectionDetails();
        mConnectionServiceManagerCallbacks.setECallIsInProgress(true);
        // Stop pairing and disconnect all connected profiles.
        stopAutoConnection();
        // if any projection request is ongoing, request cancel  projection
        if (mConnectionManager != null && mConnectionManager.isAnyProjectionRequestOngoing()) {
            mConnectionManager.cancelProjectionRequest(
                    DeviceConstants.DEFAULT_ECALL_STRING, DeviceConstants.DEFAULT_ECALL_STRING);
        }
        disconnectAllConnectedDevices();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to handle Tbm Call failed use case.
     * @param callType : represents the call_type
     */
    private void handleTbmFailed(int callType) {
        if (mConnectionServiceManagerCallbacks != null) {
            mConnectionServiceManagerCallbacks.setECallIsInProgress(false);
            //For APAC market, on failed status , reconnection is not required.
            if (callType == DeviceConstants.EPhoneCallType.E_CALL
                    && mConnectionServiceManagerCallbacks.getMarketType()
                    != DeviceServiceConstants.MARKET_TYPE_APAC) {
                //Disconnect projection during TBM fail
                mTbmFailed = true;
                disconnectProjectionTbmFailed();
                if ((mConnectionServiceManagerCallbacks.getConnectedDeviceList(DeviceConstants
                        .PROFILE_HFP) != null) && (mConnectionServiceManagerCallbacks
                        .getConnectedDeviceList(DeviceConstants.PROFILE_HFP).isEmpty())) {
                    //Clear excluded to auto connect all paired devices.
                    mConnectionServiceManagerCallbacks.clearExcludedList();
                    //Set HFP enable status TRUE of all paired devices.
                    updateHfpProfileEnableStatusTrue();
                    mConnectionServiceManagerCallbacks.startAutoConnection(DeviceConstants.PROFILE_HFP, DeviceConstants
                            .ConnectionState.DISCONNECTED);
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "HFP connection list not emply : no_start_autoConnection");
                    sLogUtility.warn(DeviceManagerServiceLogIds.DMS_BLUETOOTH_PROXY_HFP_NOT_EMPTY);
                }
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "mConnectionServiceManagerCallbacks is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.DMS_BLUETOOTH_PROXY_EVENT_CNNPOLICY_MGR_NULL);
        }
    }

    /**
     * @brief Method used to handle Tbm Call terminated use case.
     */
    private void handleTbmTerminated() {
        if (mConnectionServiceManagerCallbacks != null) {
            mConnectionServiceManagerCallbacks.setECallIsInProgress(false);
            //if last active profile is projection, then Projection should be requested.
            // As per CACAQ-8644, reconnection priority order as below.
            // last active projection >> wired during active call >> normal auto connection.
            // As per CACAQ-14894, during TBM Call End, if active call available, no need to reconnect Projection.
            if (mConnectionServiceManagerCallbacks.getCurrentCallList() != null
                    && mConnectionServiceManagerCallbacks.getCurrentCallList().isEmpty()) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "Last active projection status : -> " + mLastProjectionActive);
                sLogUtility.info(DeviceManagerServiceLogIds.BT_LAST_ACTIVE_PROJECTION_STATUS, mLastProjectionActive);
                if (mLastProjectionActive) {
                    //Force enable projection profile, to reconnect projection.
                    if (mTbmFailed) {
                        DeviceData deviceData = mConnectionServiceManagerCallbacks
                                .getDeviceDataFromDevId(mLastProjectionConnectionManagerId);
                        if (deviceData != null) {
                            mConnectionServiceManagerCallbacks.changeProfileEnableStatus(
                                    deviceData.getDeviceId(), mLastProjectionActiveProfile,
                                    true, false);
                        }
                    }
                    mConnectionServiceManagerCallbacks.startProjectionWithId(
                            mLastProjectionConnectionManagerId, mLastProjectionActiveProfile);
                    sLogUtility.info(DeviceManagerServiceLogIds.BT_DPAS_LAST_PROJ_CONN_MANGR_ID,
                            mLastProjectionConnectionManagerId);
                } else if (mECallWiredDeviceInfo != null) {
                    mConnectionServiceManagerCallbacks.requestProjectionDirectly(mECallWiredDeviceInfo);
                } else {
                    mConnectionServiceManagerCallbacks.startAutoConnection(DeviceConstants
                            .PROFILE_HFP, DeviceConstants.ConnectionState.DISCONNECTED);
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "No need to reconnect Projection profiles");
            }
            clearLastActiveProjectionDetails();
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "mConnectionServiceManagerCallbacks is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.DMS_BLUETOOTH_PROXY_EVENT_CNNPOLICY_MGR_NULL);
        }
    }

    /**
     * @brief Method used to Disconnect projection during TBM fail
     */
    private void disconnectProjectionTbmFailed() {
        TraceLog.entryLog();
        if (mConnectionManager != null
                && (mConnectionManager.getActiveProjectionList() != null)
                && (!mConnectionManager.getActiveProjectionList().isEmpty())) {
            int activeProjProfile = mConnectionManager.getActiveProjectionProfile();
            String activeProjDeviceId = mConnectionManager.getActiveProjectionDeviceId();
            DeviceData deviceData = mPairedDeviceListMap.getDeviceData(activeProjDeviceId);
            //In AA case, to prevent from auto connection during ecall end, add in excluded list.
            if (activeProjDeviceId != null && activeProjProfile == DeviceConstants.PROFILE_ANDROID_AUTO) {
                mConnectionServiceManagerCallbacks.addToExcludedList(activeProjDeviceId,
                        DeviceConstants.ConnectionState.DISCONNECTED);
            }
            // Disconnect and store the last active Projection details
            disconnectProjectionAndStore(deviceData, activeProjProfile);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "Active projection list is empty");
            sLogUtility.warn(DeviceManagerServiceLogIds.DMS_BLUETOOTH_PROXY_ACTIVE_PROJ_LIST_EMPTY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Disconnect and store last projection details
     * @param deviceData : Store the device Data
     * @param projProfile : Argument to store projection profile type
     */
    private void disconnectProjectionAndStore(DeviceData deviceData, int projProfile) {
        TraceLog.entryLog();
        if (deviceData != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "DPAS_DEVICE_DATA : -> " + deviceData + " Projection profile: " + projProfile);
            sLogUtility.info(DeviceManagerServiceLogIds.BT_DPAS_DEVICE_DATA_DETAILS, deviceData.toString());
            sLogUtility.info(DeviceManagerServiceLogIds.BT_DPAS_PROJECTION_PROFILE_TYPE, projProfile);
            mConnectionServiceManagerCallbacks.stopProjection(deviceData, projProfile);
            storeTbmProjectionDetails(deviceData.getConnectionManagerDevId(), projProfile);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "Bt_proxy_deviceData_null");
            sLogUtility.warn(DeviceManagerServiceLogIds.DMS_BLUETOOTH_PROXY_DEVICE_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to store last projection details
     * @param connectionManagerId : Store the connectionManagerId
     * @param projProfile : Argument to store projection profile type
     */
    public void storeTbmProjectionDetails(int connectionManagerId, int projProfile) {
        TraceLog.entryLog();
        if (projProfile != DeviceConstants.PROFILE_CAR_LIFE) {
            mLastProjectionActive = true;
            mLastProjectionConnectionManagerId = connectionManagerId;
            mLastProjectionActiveProfile = projProfile;
            sLogUtility.info(DeviceManagerServiceLogIds
                    .BP_E_CALL_DISCONNECT_PROJECTION_AND_STORE, new Integer[]
                    {mLastProjectionConnectionManagerId, mLastProjectionActiveProfile});
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "No_Auto_connection_for_Carlife");
            sLogUtility.warn(DeviceManagerServiceLogIds.BTP_NO_AUTOCONNECTION_FOR_CARLIFE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to clear last active projection details.
     */
    public void clearLastActiveProjectionDetails() {
        sLogUtility.info(DeviceManagerServiceLogIds.BP_CLEAR_LAST_ACTIVE_PROJECTION_DETAILS);
        mLastProjectionActive = false;
        mLastProjectionConnectionManagerId = DeviceConstants.INVALID_CONNECTION_TYPE;
        mLastProjectionActiveProfile = DeviceConstants.DEFAULT_PROFILE_TYPE;
        mECallWiredDeviceInfo = null;
        mTbmFailed = false;
    }

    /**
     * @brief Method to enable the HFP profile of all paired devices.
     */
    private void updateHfpProfileEnableStatusTrue() {
        for (DeviceData deviceData : mPairedDeviceListMap.values()) {
            if (deviceData != null && deviceData.getProfileEnableStatus() != null
                    && !deviceData.getProfileEnableStatus().get(DeviceConstants.PROFILE_HFP)) {
                sLogUtility.info(DeviceManagerServiceLogIds.CPM_ENABLE_HFP_PROFILE, deviceData
                        .getDeviceId());
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "TBM E Call Enable HFP : -> "
                        + deviceData.getDeviceName());

                mConnectionServiceManagerCallbacks.changeProfileEnableStatus(deviceData
                                .getDeviceId(), DeviceConstants.PROFILE_HFP,
                        true, false);
            }
        }
    }

    /**
     * @brief Method to disconnect all connected profiles
     */
    public void disconnectAllConnectedDevices() {
        TraceLog.entryLog();
        for (int profile : DeviceServiceConstants.PROFILE_DISCONNECTED) {
            List<DeviceData> connectedList = mConnectionServiceManagerCallbacks
                    .getConnectedDeviceList(profile);
            if (connectedList != null && connectedList.size() > DeviceServiceConstants
                    .ARRAY_DEFAULT_SIZE) {
                sLogUtility.info(DeviceManagerServiceLogIds.CPM_HANDLE_TBM_CALL_STARTED_DISCONNECT,
                        new Integer[] {profile, connectedList.size()});
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "TBM disconnectAllConnectedDevices-> " + connectedList.size());
                switch (profile) {
                    case DeviceConstants.PROFILE_HFP:
                    case DeviceConstants.PROFILE_A2DP:
                        for (DeviceData deviceData : connectedList) {
                            if (deviceData != null && deviceData.getDeviceId() != null) {
                                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                        "TBM E Call Disconnect : -> " + deviceData.getDeviceId()
                                                + "\n Profile :: " + profile + " \n  Device name ::"
                                                + deviceData.getDeviceName());
                                mConnectionServiceManagerCallbacks.performChangeProfileConnectionState(deviceData
                                                .getDeviceId(), profile,
                                        DeviceConstants.ConnectionState.DISCONNECTED, false);
                            }
                        }
                        break;

                    case DeviceConstants.PROFILE_ANDROID_AUTO:
                    case DeviceConstants.PROFILE_CAR_LIFE:
                    case DeviceConstants.PROFILE_CAR_PLAY:
                        for (DeviceData deviceData : connectedList) {
                            if (deviceData != null && deviceData.getDeviceId() != null) {
                                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                        "TBM E Call Disconnect : -> " + deviceData.getDeviceId());
                                mConnectionServiceManagerCallbacks.stopProjection(deviceData, profile);
                                mLastProjectionActive = true;
                                mLastProjectionConnectionManagerId = deviceData.getConnectionManagerDevId();
                                mLastProjectionActiveProfile = profile;
                                sLogUtility.info(DeviceManagerServiceLogIds
                                        .BP_E_CALL_DISCONNECT_PROJECTION, new Integer[]
                                        {mLastProjectionConnectionManagerId,
                                            mLastProjectionActiveProfile});
                            }
                        }
                        break;

                    default:
                        //Add logs
                        break;
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get Vendor AT commands for siri eyes free
     * @param device : connected bluetooth device
     * @return  boolean:result of AT commands
     */
    public boolean getVendorStatusInfo(BluetoothDevice device, String command) {
        return mHfpConnectionManager.sendSiriEyesFreeAtCommands(device, command);
    }

    /**
     * @brief Method used to do sdp search for identifying devices
     * @param device : bluetooth device
     */
    public void sdpSearch(BluetoothDevice device) {
        try {
            Method sdpSearch = null;
            if (device != null && device.getClass() != null) {
                sdpSearch = device.getClass().getDeclaredMethod(DeviceConstants.SDP_SEARCH, ParcelUuid.class);
                Object invoke;
                invoke = sdpSearch.invoke(device, new ParcelUuid(UUID.fromString(DeviceConstants.SDP_SEARCH_UUID)));
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mConnectionManager Sdp " + invoke);
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                        "sdp not invoked mdevice null");
            }
        } catch (IllegalAccessException e) {
            sLogUtility.error(DeviceManagerServiceLogIds.DEV_MGR_SRV_SDP_ILLEGALACCES_EXCEPTION,
                    e.getMessage());
            TraceLog.exceptionLog("Illegal access exept", e);
        } catch (InvocationTargetException e) {
            sLogUtility.error(DeviceManagerServiceLogIds.DEV_MGR_SRV_SDP_INVOCATION_EXCEPTION,
                    e.getMessage());
            TraceLog.exceptionLog("Innvocation exept", e);
        } catch (NoSuchMethodException e) {
            sLogUtility.error(DeviceManagerServiceLogIds.DEV_MGR_SRV_SDP_METHOD_EXCEPTION,
                    e.getMessage());
        }
    }

    /**
     * @brief Method used to check if projection auto-connection trying for same device
     *        which have HFP connected
     * @param deviceId : DeviceId
     * @param profileType : Projection profile
     * @return boolean : Status for the same.
     */
    public boolean isProjectionAutoConnectionForSameDevice(String deviceId, int profileType) {
        TraceLog.entryLog();
        boolean status = false;
        int connectionStatusForHfp = getHfpConnectionStatus(deviceId);
        List<DeviceData> hfpConnectedDeviceList  = mConnectionServiceManagerCallbacks
                .getConnectedDeviceList(DeviceConstants.PROFILE_HFP);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,  "isProjectionAutoConnectionForSameDevice"
                + " deviceId: " + deviceId + " profile: " + profileType + " connectionStatusForHfp: "
                + connectionStatusForHfp + "hfpConnectedDeviceCount: " + hfpConnectedDeviceList.size());
        if (profileType == DeviceConstants.PROFILE_ANDROID_AUTO
                && connectionStatusForHfp == DeviceConstants.ConnectionState.CONNECTED
                && hfpConnectedDeviceList.size() == DeviceServiceConstants.ARRAY_INDEX_ONE) {
            status = true;
        }
        sLogUtility.info(DeviceManagerServiceLogIds.BP_IS_PROJECTION_AUTO_CONN_FOR_SAME_DEV_ID, deviceId);
        sLogUtility.info(DeviceManagerServiceLogIds.BP_IS_PROJECTION_AUTO_CONN_FOR_SAME_PROFILE, profileType);
        sLogUtility.info(DeviceManagerServiceLogIds
                .BP_IS_PROJECTION_AUTO_CONN_FOR_SAME_HFP_STATUS, connectionStatusForHfp);
        sLogUtility.info(DeviceManagerServiceLogIds.BP_IS_PROJECTION_AUTO_CONN_FOR_SAME_STATUS, status);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,  "isProjectionAutoConnectionForSameDevice"
                + " status: " + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to check if previous connection lost and send new connection notification
     * @param deviceId            : Device id of the connected device
     * @param profile             : represents the profile type.
     * @param connectedDeviceName : Connected device name
     */
    public void checkConnectionLostForHfp(String deviceId, int profile, String connectedDeviceName) {
        TraceLog.entryLog();
        boolean isAnyRequestPending = mBtProfileQueueHandler.isAnyRequestPendingForDeviceId(deviceId, profile);
        PreviousConnectionData previousConnectionData = getLastDisconnectedHfpAndA2dpData();
        //update whether A2DP request is pending in queue.
        previousConnectionData.setIsA2dpInQueue(isAnyRequestPending);

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "checkConnectionLostForHfp "
                + previousConnectionData.printData());
        sLogUtility.info(DeviceManagerServiceLogIds.BP_CK_CNTN_LOST_HFP, previousConnectionData.printData());

        // check if any connection request pending, if true -wait ,false - check previous a2dp
        // Wait if request is pending,
        // Also, if previously disconnected BTSA device same as HFP, then no need to wait.
        if (!isAnyRequestPending || deviceId.equals(previousConnectionData.getPreviousA2dpDeviceId())) {
            // check whether both profiles are connected in same device.
            if (connLostCheckA2dpForHfpProfile(deviceId)) {
                //show phone and audio connected
                mConnectionServiceManagerCallbacks.notifyConnLostPopup(DeviceConstants.PHONEANDAUDIO,
                        true, connectedDeviceName, getPreviousConnectedName(
                                previousConnectionData, DeviceConstants.PROFILE_HFP));
            } else {
                // handle if both profiles were disconnected previously.
                if (isBothProfilesDisconnected()) {
                    //clear data if A2DP is already connected.
                    mConnectionServiceManagerCallbacks.notifyConnLostPopup(DeviceConstants.PHONE,
                            getLastDisconnectedHfpAndA2dpData().isA2dpConnected(),
                            connectedDeviceName, getPreviousConnectedName(
                                    previousConnectionData, DeviceConstants.PROFILE_HFP));
                } else {
                    mConnectionServiceManagerCallbacks.notifyConnLostPopup(DeviceConstants.PHONE,
                            true, connectedDeviceName, getPreviousConnectedName(
                                    previousConnectionData, DeviceConstants.PROFILE_HFP));
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if previous connection lost and send new connection notification
     * @param deviceId            : Device id of the connected device
     * @param profile             : represents the profile type.
     * @param connectedDeviceName : Connected device name
     */
    public void checkConnectionLostForA2dp(String deviceId, int profile, String connectedDeviceName) {
        TraceLog.entryLog();
        boolean isAnyRequestPending = mBtProfileQueueHandler.isAnyRequestPendingForDeviceId(deviceId, profile);
        PreviousConnectionData previousConnectionData = getLastDisconnectedHfpAndA2dpData();
        previousConnectionData.setIsHfpInQueue(isAnyRequestPending);

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "checkConnectionLostForA2dp"
                + previousConnectionData.printData());
        sLogUtility.info(DeviceManagerServiceLogIds.BP_CK_CNTN_LOST_A2DP, previousConnectionData
                .printData());
        // Wait if request is pending,
        // Also, if previously disconnected HFP device same as BTSA, then no need to wait.
        if (!isAnyRequestPending || deviceId.equals(previousConnectionData.getPreviousHfpDeviceId())) {
            //if both profiles are connected in same profile
            if (connLostCheckHfpForA2dpProfile(deviceId)) {
                //show phone and audio connected
                mConnectionServiceManagerCallbacks.notifyConnLostPopup(DeviceConstants.PHONEANDAUDIO,
                        true, connectedDeviceName, getPreviousConnectedName(
                                previousConnectionData, DeviceConstants.PROFILE_HFP));
            } else {
                // handle if both profiles were disconnected previously.
                if (isBothProfilesDisconnected()) {
                    mConnectionServiceManagerCallbacks.notifyConnLostPopup(DeviceConstants.AUDIO,
                            getLastDisconnectedHfpAndA2dpData().isHfpConnected(),
                            connectedDeviceName, getPreviousConnectedName(previousConnectionData,
                                    DeviceConstants.PROFILE_A2DP));
                } else {
                    mConnectionServiceManagerCallbacks.notifyConnLostPopup(DeviceConstants.AUDIO,
                            true, connectedDeviceName, getPreviousConnectedName(previousConnectionData,
                                    DeviceConstants.PROFILE_A2DP));
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to fetch the previous Disconnection name.
     * @param previousConnectionData : represents the previous disconnection data
     * @param profile : represents the profile.
     */
    private String getPreviousConnectedName(PreviousConnectionData previousConnectionData, int profile) {
        TraceLog.entryLog();
        String deviceName = DeviceConstants.STRING_EMPTY;
        if (previousConnectionData != null) {
            String deviceId = previousConnectionData.getPrvDisconnectedId(profile);
            if (deviceId != null && !deviceId.isEmpty()) {
                DeviceData deviceData = mPairedDeviceListMap.getDeviceData(deviceId);
                if (deviceData != null) {
                    deviceName = deviceData.getDeviceName();
                }
            }
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Previously_DisConnected :: " + deviceName);
        TraceLog.exitLog();
        return deviceName;
    }

    /**
     * @brief Method used to check the HFP profile connection when A2dp Autoconnects during conn Lost
     * @param deviceId : device id of the connected device
     * @return boolean : true if hfp connected
     */
    private boolean connLostCheckHfpForA2dpProfile(String deviceId) {

        //Check whether DM waited for profile to connect in same device.
        DeviceData deviceData = mConnectionServiceManagerCallbacks.getDeviceData(deviceId);
        boolean hfpConnectionStatus = isDeviceProfileConnected(deviceId, DeviceConstants.PROFILE_HFP);
        String  hfpDeviceId =  getLastDisconnectedHfpAndA2dpData().getHfpDeviceId();
        int previousHfp = getLastDisconnectedHfpAndA2dpData().getPreviousProfile();
        boolean hfpEnableStatus = deviceData.getProfileEnableStatus().get(DeviceConstants.PROFILE_HFP);
        boolean isA2dpAddedInQueue = getLastDisconnectedHfpAndA2dpData().isA2dpInQueue();

        sLogUtility.info(DeviceManagerServiceLogIds
                .DEV_MGR_SRV_CHECK_HFP_AFTER_DISCONNECTION_HFP_STATUS, getLastDisconnectedHfpAndA2dpData().printData());
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "connLostCheckHfpForA2dpProfile"
                + getLastDisconnectedHfpAndA2dpData().printData());

        boolean status = false;
        if (hfpConnectionStatus
                && previousHfp == DeviceConstants.PROFILE_HFP
                && hfpEnableStatus
                && isA2dpAddedInQueue
                && hfpDeviceId.equals(deviceId)) {
            status = true;
        }
        sLogUtility.info(DeviceManagerServiceLogIds
                .DEV_MGR_SRV_CHECK_HFP_AFTER_DISCONNECTION_FINAL_STATUS, "status - "
                + status);
        return status;
    }

    /**
     * @brief Method used to check the A2DP profile connection when HFP Autoconnects during conn Lost
     * @param deviceId : deviceid of the connected device
     * @return boolean : true if a2dp is connected
     */
    private boolean connLostCheckA2dpForHfpProfile(String deviceId) {
        TraceLog.entryLog();
        DeviceData deviceData = mConnectionServiceManagerCallbacks.getDeviceData(deviceId);
        int previousA2dp = getLastDisconnectedHfpAndA2dpData().getPreviousA2dpProfile();
        String a2dpDeviceId = getLastDisconnectedHfpAndA2dpData().getA2dpDeviceId();
        boolean isA2dpEnabled = deviceData.getProfileEnableStatus().get(DeviceConstants.PROFILE_A2DP);
        boolean isHfpInQueue = getLastDisconnectedHfpAndA2dpData().isHfpInQueue();

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "connLostCheckA2dpForHfpProfile" + getLastDisconnectedHfpAndA2dpData().printData());
        sLogUtility.info(DeviceManagerServiceLogIds
                .DEV_MGR_SRV_CHECK_A2DP_AFTER_DISCONNECTION_PREV_A2DP, getLastDisconnectedHfpAndA2dpData().printData());

        boolean status = false;

        // BTSA connection status should be checked along with A2dp profile enable status for
        // showing popup with text Phone and audio.
        if (isBtsaConnected(deviceId)
                && previousA2dp == DeviceConstants.PROFILE_A2DP
                && isA2dpEnabled
                && isHfpInQueue
                && a2dpDeviceId.equals(deviceId)) {
            status = true;
        }
        sLogUtility.info(DeviceManagerServiceLogIds
                .DEV_MGR_SRV_CHECK_A2DP_AFTER_DISCONNECTION_FINAL_STATUS, "status - "
                + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method used to check previous device hfp and a2dp disconnection status
     * @return boolean : true if both profiles disconnected previously, else false
     */
    private boolean isBothProfilesDisconnected() {
        boolean status = false;
        if (getLastDisconnectedHfpAndA2dpData().getPreviousA2dpProfile()
                == DeviceConstants.PROFILE_A2DP
                && getLastDisconnectedHfpAndA2dpData().getPreviousProfile() == DeviceConstants.PROFILE_HFP) {
            status = true;
        }
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_BOTH_PROFILE_DISCONNECTED, "isBothProfilesDisconnected() "
                + status);
        return status;
    }

    /**
     * @brief Method used to check if Pairing requested device and connection
     *        requested are same or not.
     * @param deviceId : Pairing requested deviceId.
     * @return boolean : Status for the same.
     */
    public boolean isConnectionRequestedForSameDevice(String deviceId) {
        TraceLog.entryLog();
        boolean status = false;
        String connectionProgress = getConnectionProgress();
        boolean isUserRequested = getIsUserRequest(connectionProgress);
        String processingDeviceId = getDeviceId(connectionProgress);
        sLogUtility.info(DeviceManagerServiceLogIds.BP_IS_CONN_REQ_DEV_ID,
                processingDeviceId);
        sLogUtility.info(DeviceManagerServiceLogIds.BP_IS_CONN_REQ_BT_DEV_ID,
                deviceId);
        sLogUtility.info(DeviceManagerServiceLogIds.BP_IS_CONN_REQ_USER_REQUESTED,
                isUserRequested);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "isConnectionRequestedForSameDevice-> connectionProgress::  "
                        + connectionProgress + "isUserRequested :: "
                        + "processingDeviceId :: " + processingDeviceId
                        + "BT address ::" + deviceId);
        if (isUserRequested && deviceId != null && deviceId.equals(processingDeviceId)) {
            status = true;
        }
        sLogUtility.info(DeviceManagerServiceLogIds.BP_IS_CONN_REQ_STATUS,
                status);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "isConnectionRequestedForSameDevice-> status::  "
                        + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to handle device disconnection if DM waited for this connect request
     * @param deviceId : Represents device id
     * @param profile : Represents profile
     */
    public void checkPendingOnDeviceDisconnection(String deviceId, int profile) {
        TraceLog.entryLog();
        DeviceData deviceData = mConnectionServiceManagerCallbacks.getDeviceData(deviceId);
        if (!isLastDisconnectedHfpDataNull()) {
            PreviousConnectionData previousConnectionData = getLastDisconnectedHfpAndA2dpData();
            TraceLog.log(Log.INFO, "checkPendingConnectionRequest :: ", previousConnectionData.printData());
            sLogUtility.info(DeviceManagerServiceLogIds.BP_CHK_PENDING_ON_DISCONNECTION,
                    previousConnectionData.printData());
            // Handled only for HFP use case,
            // if BTSA is disabled in MD side, on BTSA disconnection , HFP popup should be displayed.
            if (profile == DeviceConstants.PROFILE_A2DP
                    && previousConnectionData.isA2dpInQueue()
                    && deviceId.equals(previousConnectionData.getHfpDeviceId())
                    && deviceData != null) {
                mConnectionServiceManagerCallbacks.notifyConnLostPopup(DeviceConstants.PHONE,
                        true, deviceData.getDeviceName(), getPreviousConnectedName(
                                previousConnectionData, DeviceConstants.PROFILE_HFP));
            }
        } else {
            // Ignore if mLastDisconnectedHfpData is null
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used check if the device is present in PBAP connected Map.
     * @param deviceId : device id of the device
     * @return boolean: status value used to check whether the device is present in PBAP map.
     *                   true if device present in map else return false.
     */
    public boolean isPbapRequestedFromDm(String deviceId) {
        boolean isRequested = false;
        if (mPbapConnectionManager != null) {
            isRequested = mPbapConnectionManager.isDevicePresentInPbapConnectedMap(deviceId);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.BP_IS_PBAP_REQ_FRM_DM_MGR_NULL);
        }
        sLogUtility.info(DeviceManagerServiceLogIds.BP_IS_PBAP_REQ_FRM_DM, isRequested);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "isPbapRequestedFromDM:" + isRequested);
        return isRequested;
    }

    /**
     * @brief Method used to set Wired info data during eCall.
     * @param deviceInfo : Instance of DeviceInformation.
     */
    public void setWiredDeviceInfoEcall(DeviceInformation deviceInfo) {
        //This data will be used to start wired projection after eCall/Assist Call is ended
        mECallWiredDeviceInfo = deviceInfo;
    }

    /**
     * @brief Method used to set pairing progress status.
     * @param pairingProgressStatus : pairing progress status.
     */
    public void setPairingProgressStatus(boolean pairingProgressStatus) {
        TraceLog.entryLog();
        mIsPairingInProgress = pairingProgressStatus;
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "setPairingProgressStatus" + mIsPairingInProgress);
        sLogUtility.info(DeviceManagerServiceLogIds.BP_SET_PAIRING_PRGRSS,
                mIsPairingInProgress);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get pairing progress status.
     * @return boolean : pairing progress status.
     */
    public boolean getPairingProgressStatus() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "getPairingProgressStatus" + mIsPairingInProgress);
        sLogUtility.info(DeviceManagerServiceLogIds.BP_GET_PAIRING_PRGRSS,
                mIsPairingInProgress);
        TraceLog.exitLog();
        return mIsPairingInProgress;
    }

    /**
     * @brief Returns true if current ongoing request was requested by user
     * @return boolean : user requested or not
     */
    public boolean isUserRequestedConnection() {
        return mBtProfileQueueHandler.isUserRequestedConnection();
    }

    /**
     * @brief Method to check and disconnect any HFP request in progress.
     */
    public void checkAndDisconnectIfAnyHfpRequest() {
        TraceLog.entryLog();
        Map<String, Integer> lastConnectMap = mBtProfileQueueHandler.getLastConnectionMap();
        // check whether HFP request in progress or NOT
        // if yes, force disconnect HFP
        if (lastConnectMap != null && !lastConnectMap.isEmpty()) {
            for (HashMap.Entry<String, Integer> entryItem : lastConnectMap.entrySet()) {
                String profileName = mBtProfileQueueHandler.getProfileName(entryItem.getKey());
                if (DeviceServiceConstants.PROFILE_TYPE_HFP.equals(profileName)
                        && entryItem.getValue() == DeviceConstants.ConnectionState.CONNECTED) {
                    String deviceId = mBtProfileQueueHandler.getDeviceId(entryItem.getKey());
                    forceDisconnectProfile(deviceId, profileName);
                }
            }
        }
    }

    /**
     * @brief Clear the corresponding details from Data
     * @param value : represents the profile
     */
    public void clearPreviousDetails(String value) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "clearPreviousDetails :: " + value);
        if (!isLastDisconnectedHfpDataNull()) {
            PreviousConnectionData previousConnectionData = getLastDisconnectedHfpAndA2dpData();
            if (value.equals(DeviceConstants.PHONE)) {
                //clear HFP details
                previousConnectionData.setPreviousHfpDeviceId(DeviceConstants.STRING_EMPTY);
                previousConnectionData.setHfpConnectedId(DeviceConstants.STRING_EMPTY);
                previousConnectionData.setHfpConnected(false);
                previousConnectionData.setIsHfpInQueue(false);
            } else if (value.equals(DeviceConstants.AUDIO)) {
                //clear Audio details
                previousConnectionData.setPreviousA2dpDeviceId(DeviceConstants.STRING_EMPTY);
                previousConnectionData.setA2dpDeviceId(DeviceConstants.STRING_EMPTY);
                previousConnectionData.setIsA2dpInQueue(false);
                previousConnectionData.setA2dpConnected(false);
            } else {
                //Do Nothing
            }
        } else {
            // Ignore if mLastDisconnectedHfpData is null
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to clear the previous connected data on device connection/ disconnection
     * @param deviceId : Represents the device id.
     * @param status : Represents the connection status
     * @param profile : Represents the profile
     */
    public void checkAndClearPreviousConnectionDetails(String deviceId, int status, int profile) {
        TraceLog.entryLog();
        // clear the values, on device disconnection / connected status.
        // on disconnection status, clear currently connected state
        // on connected status, clear the previously disconnected state
        if (!isLastDisconnectedHfpDataNull() && deviceId != null) {
            PreviousConnectionData previousConnectionData = getLastDisconnectedHfpAndA2dpData();
            if (profile == DeviceConstants.PROFILE_HFP
                    && ((status == DeviceConstants.ConnectionState.DISCONNECTED
                    && deviceId.equals(previousConnectionData.getHfpDeviceId()))
                    || (status == DeviceConstants.ConnectionState.CONNECTED
                    && deviceId.equals(previousConnectionData.getPreviousHfpDeviceId())))) {
                clearPreviousDetails(DeviceConstants.PHONE);
            } else if (profile == DeviceConstants.PROFILE_A2DP
                    && ((status == DeviceConstants.ConnectionState.DISCONNECTED
                    && deviceId.equals(previousConnectionData.getA2dpDeviceId()))
                    || (status == DeviceConstants.ConnectionState.CONNECTED
                    && deviceId.equals(previousConnectionData.getPreviousA2dpDeviceId())))) {
                clearPreviousDetails(DeviceConstants.AUDIO);
            } else {
                //Do Nothing
            }
        } else {
            // Ignore if mLastDisconnectedHfpData is null
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check and update support profiles if the corresponding profiles are connected
     * @param profile : Profile type
     * @param deviceId : Device Id
     * @param deviceData : DeviceData of respective device
     */
    public void checkAndUpdateSupportingProfiles(int profile, String deviceId, DeviceData deviceData) {
        TraceLog.entryLog();
        boolean isSupportProfileUpdated = false;
        if (deviceData != null) {
            List<Integer> supportingProfiles = deviceData.getSupportingProfiles();
            sLogUtility.info(DeviceManagerServiceLogIds
                    .BP_UPDATE_SUPPORT_PROFILES, deviceId + "," + supportingProfiles.toString());
            //supporting profiles are not added for AVRCP profile. Same as that when UUID received
            if (profile != DeviceConstants.PROFILE_AVRCP && !supportingProfiles.contains(profile)) {
                supportingProfiles.add(profile);
                isSupportProfileUpdated = true;
            }
            sLogUtility.info(DeviceManagerServiceLogIds
                    .BP_IS_SUPPORT_PROFILES_UPDATED, isSupportProfileUpdated);
            if (isSupportProfileUpdated) {
                deviceData.setSupportingProfiles(supportingProfiles);
                mConnectionServiceManagerCallbacks.setSupportedProfilesToDlm(deviceId, supportingProfiles);
                //CACDF-159052: Both profiles HFP & CarPlay should not be enabled at the same time.
                if (profile == DeviceConstants.PROFILE_HFP
                        && !mConnectionServiceManagerCallbacks.isProjectionEnabled(deviceData)) {
                    deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_HFP, true);
                    mConnectionServiceManagerCallbacks.setProfileEnableStatusToDlm(deviceData.getDeviceId(),
                            deviceData.getProfileEnableStatus());
                } else if (profile == DeviceConstants.PROFILE_A2DP
                        && !mConnectionServiceManagerCallbacks.isProjectionEnabled(deviceData)) {
                    deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_A2DP, true);
                    mConnectionServiceManagerCallbacks.setProfileEnableStatusToDlm(deviceData.getDeviceId(),
                            deviceData.getProfileEnableStatus());
                } else {
                    //Do Nothing
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Bt_Proxy_deviceData_Null");
            sLogUtility.warn(DeviceManagerServiceLogIds.DMS_BLUETOOTH_PROXY_DEVICE_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the HU name timer instance
     * @return Timer : HU name timer instance
     */
    public Timer getHuNameTimerInstance() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtHuNameTimer;
    }

    /**
     * @brief Method to check if device needs to be deleted
     * @param deviceId : Device Id
     * @return boolean: true if device needs to be deleted else false
     */
    public boolean checkIfDeletionRequired(String deviceId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtProfileQueueHandler.checkIfDeletionRequired(deviceId);
    }

    /**
     * @brief Method to start Re-authentication Timer
     */
    public void startReauthenticationTimer() {
        TraceLog.entryLog();
        cancelReauthenticationTimer();
        mReauthenticationTimer = new Timer();
        mReauthenticationTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                sLogUtility.info(DeviceManagerServiceLogIds.BP_REAUTHENTICATION_TIMEOUT);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Re-authentication Timeout occurred!");
                if (mReAuthenticateDeviceId != null && mReAuthenticateDeviceData != null
                        && mReAuthenticateDevice != null && mReAuthenticateIntent != null) {
                    sLogUtility.info(DeviceManagerServiceLogIds.BP_REAUTH_TIMEOUT_DEV_DETAILS,
                            mReAuthenticateDeviceId + DeviceServiceConstants.COMMA
                                    + mReAuthenticateDevice.toString() + DeviceServiceConstants.COMMA
                                    + mReAuthenticateDeviceData.toString());
                    sLogUtility.info(DeviceManagerServiceLogIds.BP_REAUTH_TIMEOUT_INTENT,
                            mReAuthenticateIntent.toString());
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Timeout DeviceId: "
                            + mReAuthenticateDeviceId + " Device: " + mReAuthenticateDevice.toString()
                            + " DeviceData: " + mReAuthenticateDeviceData.toString() + " Intent: "
                            + mReAuthenticateIntent.toString());
                    mConnectionServiceManagerCallbacks.executeForStateBondNone(mReAuthenticateDevice,
                            mReAuthenticateDeviceData, mReAuthenticateDeviceId, mReAuthenticateIntent);
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds.BP_REAUTHENTICATION_DEV_DETAILS_NULL);
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Re-auth Timeout Dev Details Null!");
                }
                cancelReauthenticationTimer();
            }
        }, DeviceServiceConstants.REAUTHENTICATION_WAIT_TIMEOUT);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to cancel Re-authentication Timer
     */
    public void cancelReauthenticationTimer() {
        TraceLog.entryLog();
        if (mReauthenticationTimer != null) {
            mReauthenticationTimer.cancel();
            mReauthenticationTimer.purge();
            mReauthenticationTimer = null;
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mReauthenticationTimer_Null");
            sLogUtility.info(DeviceManagerServiceLogIds.BP_REAUTHENTICATION_TIMER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the intent received when BOND_NONE notified after re-authentication
     * @param intent : intent received when BOND_NONE notified after re-authentication
     */
    public void setReAuthenticateIntent(Intent intent) {
        TraceLog.entryLog();
        mReAuthenticateIntent = intent;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the deviceData of the device whose BOND_NONE notified after re-authentication
     * @param deviceData : deviceData of the device whose BOND_NONE notified after re-authentication
     */
    public void setReAuthenticateDeviceData(DeviceData deviceData) {
        TraceLog.entryLog();
        mReAuthenticateDeviceData = deviceData;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the deviceId of the device whose BOND_NONE notified after re-authentication
     * @param deviceId : deviceId of the device whose BOND_NONE notified after re-authentication
     */
    public void setReAuthenticateDeviceId(String deviceId) {
        TraceLog.entryLog();
        mReAuthenticateDeviceId = deviceId;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the device whose BOND_NONE notified after re-authentication
     * @param device : device whose BOND_NONE notified after re-authentication
     */
    public void setReAuthenticateDevice(BluetoothDevice device) {
        TraceLog.entryLog();
        mReAuthenticateDevice = device;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check whether HFP and A2DP profile info. are present in UUID array list
     * @param bluetoothDevice : device whose UUID profile info needs to be checked
     */
    public boolean checkIfUuidsPresent(BluetoothDevice bluetoothDevice) {
        TraceLog.entryLog();
        boolean isUuidsPresent = false;
        ParcelUuid[] uuidArray = bluetoothDevice.getUuids();
        if (uuidArray != null && uuidArray.length > DeviceServiceConstants.DEFAULT_ARRAY_INDEX) {
            List<ParcelUuid> uuidList = Arrays.asList(uuidArray);
            if (uuidList.contains(UUID_HANDS_FREE_PROFILE) || uuidList.contains(UUID_A2DP_PROFILE)) {
                isUuidsPresent = true;
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "UUID Array Empty");
            sLogUtility.info(DeviceManagerServiceLogIds.BP_UUID_ARRAY_EMPTY);
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "BP_isUuidsPresent: " + isUuidsPresent);
        sLogUtility.info(DeviceManagerServiceLogIds.BP_IS_UUID_PRESENT, isUuidsPresent);
        TraceLog.exitLog();
        return isUuidsPresent;
    }

    /**
     * @brief Callback for Bonding Timer Task
     */
    private class BondingTimerTask extends TimerTask {

        /**
         * @brief Overriden method that runs after a time delay.
         */
        @Override
        public void run() {
            BluetoothDevice bluetoothDevice = getBluetoothDeviceFromId(mCurrentBondingDevice);
            DeviceData deviceData = null;
            if (bluetoothDevice != null) {
                BluetoothReflectionsHandler bluetoothReflectionsHandler
                        = new BluetoothReflectionsHandler(mConnectionServiceManagerCallbacks);
                bluetoothReflectionsHandler.cancelBondProcess(bluetoothDevice);
                deviceData = mConnectionServiceManagerCallbacks.getDeviceData(bluetoothDevice.getAddress());
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                        "BondingTimerTask bluetoothDevice null");
                sLogUtility.info(DeviceManagerServiceLogIds.BP_BONDING_TIMER_BT_DEVICE_NULL);
            }
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "notifying  HMI from Timer");
            sLogUtility.info(DeviceManagerServiceLogIds.BP_NOTIFY_HMI_FROM_TIMER);

            mConnectionServiceManagerCallbacks.notifyPairingFailureStatus(DeviceConstants.FAILURE, deviceData);
            unsetCurrentBondingDevice(mCurrentBondingDevice);
        }
    }

    /**
     * @brief method used to cancel bonding process
     * @param currentBondingDevice : current bonding device
     */
    public void cancelBond(String currentBondingDevice) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "cancelBond BT address :: " + currentBondingDevice);
        sLogUtility.info(DeviceManagerServiceLogIds.BP_CANCEL_BOND_DEVICE_ID, currentBondingDevice);
        if (!currentBondingDevice.equals(DeviceServiceConstants.CONST_EMPTY)) {
            sLogUtility.info(DeviceManagerServiceLogIds.BP_CANCEL_BOND_DEVICE, currentBondingDevice);
            BluetoothDevice bluetoothDevice = getBluetoothDeviceFromId(currentBondingDevice);
            if (bluetoothDevice != null) {
                BluetoothReflectionsHandler bluetoothReflectionsHandler
                        = new BluetoothReflectionsHandler(this.mConnectionServiceManagerCallbacks);
                bluetoothReflectionsHandler.cancelBondProcess(bluetoothDevice);
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                        "cancelBond BT address null:: ");
                sLogUtility.info(DeviceManagerServiceLogIds.BP_CANCEL_BOND_DEVICE_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "cancelBond BT address empty:: ");
            sLogUtility.info(DeviceManagerServiceLogIds.BP_CANCEL_BOND_DEVICE_EMPTY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Class implements the Runnable interface for discovery mode
     */
    private class DiscoveryModeTimeout implements Runnable {
        /**
         * @brief Override method to execute cancel discovery mode task on time delay
         */
        @Override
        public void run() {
            if (mBluetoothAdapter != null) {
                boolean isDiscovering = mBluetoothAdapter.isDiscovering();
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "DiscoveryModeTimeout isDiscovering : " + isDiscovering
                                + " mCurrentDiscoveryModeStatus : " + mCurrentDiscoveryModeStatus);
                sLogUtility.info(DeviceManagerServiceLogIds.DM_BP_DISCOVERY_MODE_TIMEOUT_IS_DISCOVERY,
                        isDiscovering);
                sLogUtility.info(DeviceManagerServiceLogIds
                                .DM_BP_DISCOVERY_MODE_TIMEOUT_IS_DISCOVERY_CURRENT_STATUS,
                        mCurrentDiscoveryModeStatus);
                //CACDF-79759 : Fix to show No device found screen if discovery not active
                if (!isDiscovering) {
                    mEventProducer.notifyBluetoothDiscoveryFinished(mBluetoothFoundDeviceList);
                }
                if (mCurrentDiscoveryModeStatus) {
                    mBluetoothAdapter.cancelDiscovery();
                } else {
                    //Do Nothing
                }
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                        "Discovery_Timeout_Adapter_Null");
                sLogUtility.warn(DeviceManagerServiceLogIds.BP_DISCOVERY_TIMEOUT_BT_ADAPTER_NULL);
            }
        }
    }

    /**
     * @brief Method to remove device entry from device status map
     * @param deviceId DeviceId
     */
    public void removeDeviceStatusEntry(String deviceId) {
        TraceLog.entryLog();
        mHfpConnectionManager.removeDeviceStatusMapEntry(deviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief After pairing is completed, if HFP is not connected by MD, then DM should connect HFP. This is necessary
     *        to obtain AndroidAuto capability.
     * @param deviceId : BT Address of device
     */
    public void checkAndConnectHfpAfterPairing(String deviceId) {
        sLogUtility.info(DeviceManagerServiceLogIds.BP_CHECK_AND_CONNECT_HFP_AFTER_PAIRING, deviceId);
        if (deviceId != null && mPairedDeviceListMap.getDeviceData(deviceId) != null) {
            DeviceData deviceData = mPairedDeviceListMap.getDeviceData(deviceId);
            List<Integer> supportingProfiles = deviceData.getSupportingProfiles();
            boolean isHfpSupported = supportingProfiles.contains(DeviceConstants.PROFILE_HFP);
            boolean isHfpConnected = isDeviceProfileConnected(deviceId, DeviceConstants.PROFILE_HFP);
            String logParams = "isHfpSupported=" + isHfpSupported +  ", isHfpConnected=" + isHfpConnected
                    + ", mCurrentBondingDevice=" + mCurrentBondingDevice;
            sLogUtility.info(DeviceManagerServiceLogIds.BP_CHECK_AND_CONNECT_HFP_AFTER_PAIRING_PARAMS, logParams);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "checkAndConnectHfpAfterPairing" +  logParams);
            if (deviceId.equals(mCurrentBondingDevice) && isHfpSupported && !isHfpConnected) {
                BluetoothDevice bluetoothDevice = getBluetoothDeviceFromId(deviceId);
                // Connect HFP without checking max count for getting Wifi_AA capability
                mHfpConnectionManager.connect(bluetoothDevice);
            } else {
                // Do nothing
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "deviceId or deviceData is null");
        }
    }

    /**
     * @brief Method to check whether CTS application is top or not
     * @param context : context
     */
    public boolean isCtsOnTop(Context context) {
        boolean result = false;
        if (context != null) {
            final ActivityManager activityManager =
                    (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
            List<ActivityManager.RunningTaskInfo> taskInfos
                    = activityManager.getRunningTasks(DeviceConstants.CONST_MAX_RUNNING_TASK);
            if (taskInfos != null && !taskInfos.isEmpty() && taskInfos.get(0) != null) {
                final String topActivityName = taskInfos.get(0).topActivity.getClassName();
                String secondActivityName = DeviceConstants.DEFAULT_STRING;
                if (taskInfos.size() > COUNT_ONE && taskInfos.get(1) != null) {
                    secondActivityName = taskInfos.get(1).topActivity.getClassName();
                }
                result = topActivityName.equalsIgnoreCase(CTS_ACTIVITY_1)
                        || topActivityName.equalsIgnoreCase(CTS_ACTIVITY_2)
                        || secondActivityName.equalsIgnoreCase(CTS_ACTIVITY_1)
                        || secondActivityName.equalsIgnoreCase(CTS_ACTIVITY_2);
                if (result) {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "PairingRequest pairing handling!!!");
                    sLogUtility.info(DeviceManagerServiceLogIds.BP_PAIRING_HANDLING);
                }
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                        "PairingRequest can't get running tasks");
                sLogUtility.warn(DeviceManagerServiceLogIds.BP_PAIRING_TASK_NULL);
            }
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.BP_PAIRING_CTS_ON_TOP_CONTEXT_NULL);
        }
        sLogUtility.info(DeviceManagerServiceLogIds.DM_BP_IS_CTS_ON_TOP, result);
        return result;
    }

    /**
     * @brief Method used to re-get all the profile proxy
     */
    public void getProfileProxyWhenBtOn() {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds
                .BP_GET_PROFILE_PROXY_CALLED);
        this.mA2dpConnectionManager.getProfileProxyWhenBtOn();
        this.mAvrcpConnectionManager.getProfileProxyWhenBtOn();
        this.mPbapConnectionManager.getProfileProxyWhenBtOn();
        this.mHfpConnectionManager.getProfileProxyWhenBtOn();
        this.mMapConnectionManager.getProfileProxyWhenBtOn();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to close all the profile proxy.
     */
    public void closeProfileProxy() {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds
                .BP_CLOSE_PROFILE_PROXY_CALLED);
        this.mA2dpConnectionManager.closeProfileProxy();
        this.mAvrcpConnectionManager.closeProfileProxy();
        this.mPbapConnectionManager.closeProfileProxy();
        this.mHfpConnectionManager.closeProfileProxy();
        this.mMapConnectionManager.closeProfileProxy();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start bonded timer for fetching UUID
     * @param device : Bluetooth device
     */
    public void startBondedUuidTimer(BluetoothDevice device) {
        TraceLog.entryLog();
        if (device != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "Started Bonded Timer for fetch UUID - " + device.getAddress());
            sLogUtility.info(DeviceManagerServiceLogIds.BP_TIMER_FOR_FETCH_UUID_STARTED,
                    " Bonded for device - " + device.getAddress());
            cancelStartBondedUuidTimer();
            mBondedDevice = device;
            BondedUuidTimerTask bondedTimerTask = new BondedUuidTimerTask();
            mBondedStartedTimer = new Timer();
            mBondedStartedTimer.schedule(bondedTimerTask,
                    DeviceServiceConstants.BONDED_FETCH_UUID_TIMEOUT);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "Bonded fetch UUID timer started device null !!!");
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .BP_TIMER_FOR_FETCH_UUID_STARTED_DEVICE_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Cancel start bonded timer
     */
    public void cancelStartBondedUuidTimer() {
        TraceLog.entryLog();
        if (mBondedStartedTimer != null) {
            mBondedDevice = null;
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mBondedStartedTimer_Cancelled");
            sLogUtility.info(DeviceManagerServiceLogIds.BP_TIMER_FOR_FETCH_UUID_STARTED_CANCELLED);
            mBondedStartedTimer.cancel();
            mBondedStartedTimer.purge();
            mBondedStartedTimer = null;
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mBondedStartedTimer_Null");
            sLogUtility.warn(DeviceManagerServiceLogIds.BP_BONDED_UUID_TIMER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Callback for Bonded Timer Task
     */
    private class BondedUuidTimerTask extends TimerTask {

        /**
         * @brief Overriden method that runs after a time delay.
         */
        @Override
        public void run() {
            TraceLog.entryLog();
            if (mBondedDevice != null) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "Bonded fetch UUID timer finished - " + mBondedDevice.getAddress());
                sLogUtility.info(DeviceManagerServiceLogIds.BP_BONDED_TIMER_FINISHED,
                        "Bonded Device - " + mBondedDevice.getAddress());
                fetchUuidsWithSdp(mBondedDevice);
                cancelStartBondedUuidTimer();
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "Bonded fetch UUID timer finished device null !!!");
                sLogUtility.warn(DeviceManagerServiceLogIds
                        .BP_TIMER_FOR_FETCH_UUID_FINISHED_DEVICE_NULL);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method used to start timer for notifying Pairing success status to HMI
     * @param device : Bluetooth device
     */
    public void startPairingSuccessTimer(BluetoothDevice device) {
        TraceLog.entryLog();
        if (device != null) {
            String btAddress = device.getAddress();
            sLogUtility.info(DeviceManagerServiceLogIds
                            .BP_PAIRING_SUCCESS_TIMER_STARTED,
                    "BtAddress : " + btAddress);
            // CACDF-155211:start timer only if ACTION_UUID not received from platform.
            cancelPairingSuccessTimer(btAddress);
            mBluetoothAddress = btAddress;
            PairingSuccessTimerTask pairingSuccessTimerTask = new PairingSuccessTimerTask(btAddress);
            mPairingSuccessTimer = new Timer();
            mPairingSuccessTimer.schedule(pairingSuccessTimerTask,
                        DeviceServiceConstants.PAIRING_SUCCESS_TIMEOUT);

        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "BluetoothDevice null...");
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .BP_PAIRING_SUCCESS_DEVICE_NULL);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to cancel PairingSuccessTimer
     * @param btAddress : Bluetooth device id.
     */
    public void cancelPairingSuccessTimer(String btAddress) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds
                        .BP_PAIRING_SUCCESS_TIMER_CANCELLED,
                "BtAddress : " + btAddress);
        if (mPairingSuccessTimer != null
                && (mBluetoothAddress != null
                && mBluetoothAddress.equals(btAddress))) {
            mPairingSuccessTimer.cancel();
            mPairingSuccessTimer = null;
            mBluetoothAddress = DeviceConstants.STRING_EMPTY;
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "mPairingSuccessTimer Null");
            sLogUtility.warn(DeviceManagerServiceLogIds.BP_PAIRING_SUCCESS_TIMER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * TimerTask to notify pairing success status to PhoneHMI.
     */
    private class PairingSuccessTimerTask extends TimerTask {

        /**
         * String to store Bluetooth Device Id.
         */
        private String mBtAddress;

        /**
         * @brief Constructor for PairingSuccessTimerTask
         * @param btAddress : Bluetooth device id.
         */
        public PairingSuccessTimerTask(String btAddress) {
            mBtAddress = btAddress;
        }

        /**
         * @brief Notify pairing success to PhoneHMI, if
         *        ACTION_UUID not received from platform.
         */
        @Override
        public void run() {
            sLogUtility.info(DeviceManagerServiceLogIds
                            .BP_PAIRING_SUCCESS_TIMEOUT,
                    " BtAddress : " + mBtAddress);
            mBluetoothAddress = DeviceConstants.STRING_EMPTY;
            cancelPairingSuccessTimer(mBtAddress);
            mConnectionServiceManagerCallbacks.notifyPairingSuccessAfterTimeout(mBtAddress);
        }
    }
}
